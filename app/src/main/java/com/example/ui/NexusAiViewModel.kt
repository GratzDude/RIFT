package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.RiftApplication
import com.example.data.LeaderboardEntry
import com.example.data.LocalPilotPrefs
import com.example.engine.CustomHullVisualRecipe
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftCodex
import com.example.engine.RiftGameEngine
import com.example.engine.RiftNexusKnowledge
import com.example.engine.RiftProgressionCatalog
import com.example.engine.SpecialBuffRegistryEntry
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.max
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "NexusAiViewModel"

enum class NexusRole {
  USER,
  NEXUS,
}

data class NexusChatMessage(
  val id: Long,
  val role: NexusRole,
  val text: String,
  val isStreaming: Boolean = false,
)

sealed interface NexusStreamState {
  data object Idle : NexusStreamState
  data object Loading : NexusStreamState
  data class Streaming(val partialText: String) : NexusStreamState
  data class Success(val text: String) : NexusStreamState
  data class Error(val message: String) : NexusStreamState
}

/**
 * Live Firebase AI Logic (`gemini-4-hydrogen` primary + `gemini-3.8-flash` cloud fallback +
 * offline on-device tactical responder) Tactical Intelligence Engine for `#rift-ai`,
 * backed by App Check attestation and grounded in real-time RIFT sector telemetry.
 */
class NexusAiViewModel : ViewModel() {

  private val primaryModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-hydrogen",
      systemInstruction = content { text(RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION) },
    )
  }

  private val fallbackCloudModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      systemInstruction = content { text(RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION) },
    )
  }

  private val _messages = MutableStateFlow<List<NexusChatMessage>>(emptyList())
  val messages: StateFlow<List<NexusChatMessage>> = _messages.asStateFlow()

  private val _streamState = MutableStateFlow<NexusStreamState>(NexusStreamState.Idle)
  val streamState: StateFlow<NexusStreamState> = _streamState.asStateFlow()

  private var nextMessageId = 1L
  private var activeJob: Job? = null
  var lastFailedQuestion: String? = null
    private set

  private var cachedEngine: RiftGameEngine? = null
  private var cachedPvpLeaderboard: List<LeaderboardEntry> = emptyList()
  private var cachedAllTimeLeaderboard: List<LeaderboardEntry> = emptyList()

  val isBusy: Boolean
    get() =
      _streamState.value is NexusStreamState.Loading ||
        _streamState.value is NexusStreamState.Streaming

  fun askNexus(
    userQuestion: String,
    engine: RiftGameEngine,
    pvpLeaderboard: List<LeaderboardEntry> = emptyList(),
    allTimeLeaderboard: List<LeaderboardEntry> = emptyList(),
    onStatsMutated: () -> Unit = {},
  ) {
    cachedEngine = engine
    cachedPvpLeaderboard = pvpLeaderboard
    cachedAllTimeLeaderboard = allTimeLeaderboard
    val fallbackSnapshot = buildEngineQuickSnapshot(engine, pvpLeaderboard, allTimeLeaderboard)
    streamGeminiResponse(
      rawQuestion = userQuestion,
      liveTelemetrySnapshot = fallbackSnapshot,
      onStatsMutated = onStatsMutated,
    )
  }

  fun askNexus(rawQuestion: String, liveTelemetrySnapshot: String) {
    val effectiveSnapshot =
      liveTelemetrySnapshot.ifBlank {
        cachedEngine?.let { eng ->
          buildEngineQuickSnapshot(eng, cachedPvpLeaderboard, cachedAllTimeLeaderboard)
        }.orEmpty()
      }
    streamGeminiResponse(
      rawQuestion = rawQuestion,
      liveTelemetrySnapshot = effectiveSnapshot,
    )
  }

  private suspend fun collectModelStream(
    targetModel: GenerativeModel,
    historyContents: List<Content>,
    promptWithGroundTruth: String,
    streamingNexusId: Long,
    accumulatedText: StringBuilder,
  ) {
    withTimeout(45_000L) {
      val stream =
        if (historyContents.isEmpty()) {
          targetModel.generateContentStream(promptWithGroundTruth)
        } else {
          val chat = targetModel.startChat(history = historyContents)
          chat.sendMessageStream(promptWithGroundTruth)
        }
      stream.collect { chunk ->
        val chunkText = chunk.text.orEmpty()
        if (chunkText.isNotEmpty()) {
          accumulatedText.append(chunkText)
          val partial = accumulatedText.toString()
          _streamState.value = NexusStreamState.Streaming(partial)
          updateStreamingMessage(streamingNexusId, partial, stillStreaming = true)
        }
      }
    }
  }

  private fun streamGeminiResponse(
    rawQuestion: String,
    liveTelemetrySnapshot: String,
    onStatsMutated: () -> Unit = {},
  ) {
    val question = rawQuestion.trim()
    if (question.isEmpty() || isBusy) return

    lastFailedQuestion = null
    val priorCompletedMessages = _messages.value.filter { !it.isStreaming && it.text.isNotBlank() }

    val userMsg =
      NexusChatMessage(
        id = nextMessageId++,
        role = NexusRole.USER,
        text = question,
        isStreaming = false,
      )
    val streamingNexusId = nextMessageId++
    val placeholderNexusMsg =
      NexusChatMessage(
        id = streamingNexusId,
        role = NexusRole.NEXUS,
        text = "",
        isStreaming = true,
      )
    _messages.value = priorCompletedMessages + userMsg + placeholderNexusMsg
    _streamState.value = NexusStreamState.Loading

    if (RiftApplication.isUsingFallbackFirebase) {
      val offlineReply = buildOfflineTacticalResponse(question, liveTelemetrySnapshot)
      updateStreamingMessage(streamingNexusId, offlineReply, stillStreaming = false)
      _streamState.value = NexusStreamState.Success(offlineReply)
      onStatsMutated()
      return
    }

    activeJob =
      viewModelScope.launch {
        val accumulatedText = StringBuilder()
        val historyContents =
          priorCompletedMessages.takeLast(10).map { msg ->
            content(role = if (msg.role == NexusRole.USER) "user" else "model") {
              text(msg.text)
            }
          }
        val promptWithGroundTruth =
          if (liveTelemetrySnapshot.isNotBlank()) {
            buildString(liveTelemetrySnapshot.length + question.length + 128) {
              appendLine(liveTelemetrySnapshot)
              appendLine()
              appendLine("=== [PILOT QUERY] ===")
              append(question)
            }
          } else {
            question
          }

        var retryWithFallbackCloud = false
        try {
          collectModelStream(
            targetModel = primaryModel,
            historyContents = historyContents,
            promptWithGroundTruth = promptWithGroundTruth,
            streamingNexusId = streamingNexusId,
            accumulatedText = accumulatedText,
          )
        } catch (e: TimeoutCancellationException) {
          Log.w(TAG, "Primary gemini-4-hydrogen stream timed out", e)
          if (accumulatedText.isEmpty()) {
            retryWithFallbackCloud = true
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Primary gemini-4-hydrogen stream failed; retrying gemini-3.8-flash", e)
          if (accumulatedText.isEmpty()) {
            retryWithFallbackCloud = true
          }
        }

        if (retryWithFallbackCloud && accumulatedText.isEmpty()) {
          try {
            collectModelStream(
              targetModel = fallbackCloudModel,
              historyContents = historyContents,
              promptWithGroundTruth = promptWithGroundTruth,
              streamingNexusId = streamingNexusId,
              accumulatedText = accumulatedText,
            )
          } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Fallback gemini-3.8-flash stream timed out; using offline tactical responder", e)
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            Log.w(TAG, "Fallback gemini-3.8-flash stream failed; using offline tactical responder", e)
          }
        }

        val finalText = accumulatedText.toString().trim()
        if (finalText.isNotBlank()) {
          updateStreamingMessage(streamingNexusId, finalText, stillStreaming = false)
          _streamState.value = NexusStreamState.Success(finalText)
          onStatsMutated()
        } else {
          val offlineReply = buildOfflineTacticalResponse(question, liveTelemetrySnapshot)
          updateStreamingMessage(streamingNexusId, offlineReply, stillStreaming = false)
          _streamState.value = NexusStreamState.Success(offlineReply)
          onStatsMutated()
        }
      }
  }

  fun retryLastQuestion(liveTelemetrySnapshot: String = "") {
    val failed = lastFailedQuestion ?: return
    if (liveTelemetrySnapshot.isNotBlank()) {
      askNexus(failed, liveTelemetrySnapshot)
    } else {
      val eng = cachedEngine
      if (eng != null) {
        askNexus(failed, eng, cachedPvpLeaderboard, cachedAllTimeLeaderboard)
      } else {
        askNexus(failed, "")
      }
    }
  }

  fun clearConversation() {
    activeJob?.cancel()
    activeJob = null
    lastFailedQuestion = null
    _messages.value = emptyList()
    _streamState.value = NexusStreamState.Idle
  }

  fun forgeCustomHullRecipe(
    prompt: String,
    variationSalt: Int = 0,
    onResult: ((CustomHullVisualRecipe) -> Unit)? = null,
  ): CustomHullVisualRecipe {
    val recipe = RiftCalibrationState.generateLocalHullRecipe(prompt, variationSalt)
    onResult?.invoke(recipe)
    return recipe
  }

  fun forgeCustomBuffSpec(
    prompt: String,
    onResult: ((SpecialBuffRegistryEntry) -> Unit)? = null,
  ): SpecialBuffRegistryEntry {
    val entry = RiftCalibrationState.forgeBuffFromPrompt(prompt)
    onResult?.invoke(entry)
    return entry
  }

  private fun buildEngineQuickSnapshot(
    engine: RiftGameEngine,
    pvpLeaderboard: List<LeaderboardEntry>,
    allTimeLeaderboard: List<LeaderboardEntry>,
  ): String {
    val p = engine.localPlayer
    val liveRes = engine.liveResonance
    val peakRes = max(liveRes, engine.peakResonance)
    val conduitTier = RiftProgressionCatalog.getConduitTierForResonance(liveRes)
    val nextTier = RiftProgressionCatalog.getNextConduitTierThreshold(liveRes)
    val startRes = engine.getLocalStartingBounty()
    val mergedBoard =
      (allTimeLeaderboard + pvpLeaderboard)
        .distinctBy { "${it.userId}|${it.callsign}" }
        .filter {
          val tag = it.syndicateTag.trim().uppercase(Locale.US)
          tag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS && !it.callsign.contains("[BOT]")
        }
    return buildString {
      appendLine("=== [LIVE RIFT TELEMETRY SUMMARY — BUILD #$CURRENT_RIFT_BUILD_VERSION] ===")
      appendLine(
        "Pilot: [${p.syndicateTag}] ${p.callsign} | Conduit Rank Tier: ${conduitTier.title} (Next: ${if (liveRes >= 1500) "MAX TIER" else "${nextTier.first} -> ${nextTier.second}"}) | Active Hull: ${engine.formatShipLabel(p)} (${p.spec.role}) | Flux: ${p.flux.toInt()}/${p.maxFlux.toInt()} | Live Resonance: $liveRes | Peak Resonance: $peakRes | Starting Match Resonance: $startRes | Rift Shards: ${engine.riftShards}"
      )
      appendLine(
        "Active Mode: ${engine.currentCustomGame?.let { "Custom Rift ${it.title} (${it.baseMode.title})" } ?: engine.activeRankedMode.title} | Rift Station Sanctuary Active: ${engine.hasActiveSafeZone()}"
      )
      if (mergedBoard.isNotEmpty()) {
        appendLine("Top Sworn Pilots:")
        mergedBoard.take(5).forEachIndexed { idx, entry ->
          val tag = if (entry.syndicateTag.isNotBlank()) "[${entry.syndicateTag}] " else ""
          appendLine("  #${idx + 1} $tag${entry.callsign} — ${entry.allTimeBounty} Peak Resonance")
        }
      }
    }
  }

  private fun buildOfflineTacticalResponse(
    question: String,
    liveTelemetrySnapshot: String,
  ): String {
    val q = question.trim().lowercase(Locale.US)
    val eng = cachedEngine
    val allShips = RiftCodex.getAllTenShips()
    fun cleanName(id: Int, raw: String): String =
      if (id == 10) "Rift Frame" else raw.replace(Regex("^#?[0-9]+[-\\s]*"), "").trim()

    fun hasAny(vararg terms: String): Boolean = terms.any { q.contains(it) }

    val sb = StringBuilder()
    sb.appendLine("RIFT AI // LOCAL SECTOR TELEMETRY (BUILD #$CURRENT_RIFT_BUILD_VERSION)")

    // 1. Quasar / Siege Warhead / Detonate air-burst
    if (hasAny("quasar", "siege", "detonate", "air-burst", "airburst", "warhead")) {
      val quasar = RiftCodex.getShipById(4)
      val radiusPx = 24f * RiftCalibrationState.projectileScale
      sb.appendLine()
      sb.appendLine("QUASAR & SIEGE WARHEAD AIR-BURST:")
      sb.appendLine(
        "- Hull: Max Flux ${quasar.maxFlux.toInt()}, Recharge ${quasar.rechargeRate.toInt()} Flux/s, Top Speed ${quasar.topSpeed.toInt()} px/s (Afterburner ${quasar.afterburnerSpeed.toInt()} px/s)."
      )
      sb.appendLine(
        "- Primary: Heavy Twin Plasma (2x124 DMG, 0 bounces). Secondary: Siege Warhead (${quasar.bombCost.toInt()} Flux, ${String.format(Locale.US, "%.2f", quasar.bombCooldown)}s CD, ${quasar.bombDamage.toInt()} DMG, 1 bounce, ${String.format(Locale.US, "%.1f", radiusPx)} world px warhead radius)."
      )
      sb.appendLine(
        "- Instant 0-Flux Mid-Flight Detonation: While your Siege Warhead is airborne (on Quasar or a SIEGE Rift Frame), tapping Secondary again immediately detonates it mid-flight at 0 Flux cost."
      )
      return sb.toString().trim()
    }

    // 2. Orion / Always-On Multi-Fan
    if (hasAny("orion", "multi-fan", "multifan", "multi fan", "5-stream", "overdrive")) {
      val orion = RiftCodex.getShipById(5)
      sb.appendLine()
      sb.appendLine("ORION — ALWAYS-ON 4-BOLT MULTI-FAN:")
      sb.appendLine(
        "- Hull: Max Flux ${orion.maxFlux.toInt()}, Recharge ${orion.rechargeRate.toInt()} Flux/s, Top Speed ${orion.topSpeed.toInt()} px/s."
      )
      sb.appendLine(
        "- Primary: Parallel Autocannon (2x78 DMG). Secondary: Always-On 4-Bolt Multi-Fan passive secondary (0 Flux, permanently active — never turns off; upgrades to 5-stream overdrive whenever carrying Multi-Shot crate ammo)."
      )
      return sb.toString().trim()
    }

    // 3. Umbra / Stealth Cloak / Decloak EMP
    if (hasAny("umbra", "cloak", "emp", "stealth", "decloak")) {
      val umbra = RiftCodex.getShipById(6)
      sb.appendLine()
      sb.appendLine("UMBRA STEALTH CLOAK & 0-FLUX DECLOAK EMP:")
      sb.appendLine(
        "- Hull: Max Flux ${umbra.maxFlux.toInt()}, Recharge ${umbra.rechargeRate.toInt()} Flux/s, Top Speed ${umbra.topSpeed.toInt()} px/s. Primary: Ion Needler (2x68 DMG)."
      )
      sb.appendLine(
        "- Cloak Entry & Drain: 20 Flux entry cost, ${RiftCalibrationState.cloakDrainPerSec.toInt()} Flux/s cloak drain (50% cloaked Afterburner drain), 4.5s cooldown, and a 150 Flux safety floor. Taking fire breaks cloak cleanly without firing EMP."
      )
      sb.appendLine(
        "- Manual Decloak EMP: Re-pressing Secondary while cloaked fires a 0-Flux ${RiftCalibrationState.empPulseRadius.toInt()} world px 360-degree EMP draining 25% Max Flux (capped at 650 Flux) plus a 2.0s recharge lock."
      )
      return sb.toString().trim()
    }

    // 4. Eclipse / Two-Way Stasis Dome
    if (hasAny("eclipse", "stasis dome", "interdictor", "dome", "bubble")) {
      val ecl = RiftCodex.getShipById(9)
      val rad = RiftCalibrationState.interdictorBubbleRadius.toInt()
      sb.appendLine()
      sb.appendLine("ECLIPSE TWO-WAY STASIS DOME:")
      sb.appendLine(
        "- Hull: Max Flux ${ecl.maxFlux.toInt()}, Recharge ${ecl.rechargeRate.toInt()} Flux/s, Top Speed ${ecl.topSpeed.toInt()} px/s. Primary: Ricochet Pulse (2x80 DMG, 1 bounce, +10% bank bonus)."
      )
      sb.appendLine(
        "- Stasis Dome: ${rad} world px radius (${rad * 2} world px diameter) two-way containment dome lasting ${String.format(Locale.US, "%.1f", RiftCalibrationState.interdictorBubbleDuration)}s at ${ecl.bombCost.toInt()} Flux cost (${String.format(Locale.US, "%.1f", RiftCalibrationState.interdictorBubbleCooldown)}s cooldown). Projectiles cannot cross in either direction, isolating duels or shielding your Squadron."
      )
      return sb.toString().trim()
    }

    // 5. 3-Tier Combat Flux Recharge / Flight Controls / Emergence Shield
    if (hasAny("flux", "regen", "recharge", "3-tier", "three-tier", "control", "drift", "brake", "drag-aim", "drag aim", "emergence")) {
      sb.appendLine()
      sb.appendLine("FLIGHT CONTROLS & 3-TIER COMBAT FLUX RECHARGE:")
      sb.appendLine(
        "- Flight & Aim: Zero-gravity drift persists when the left stick is released; push past 80% for Afterburner; tap Retro-Brake to stop. Every Secondary button supports universal drag-to-aim (including live 360-degree Lance Beam and Tractor Web steering), with no standalone Multi button on the HUD."
      )
      sb.appendLine(
        "- 3-Tier Combat Flux Recharge (BASE_RECHARGE = 210 + 7/pt): 100% while idle or inside Rift Station Sanctuary, 50% for 0.85s after primary fire, 25% for 1.50s after taking damage (overrides attack tier), and 0% during EMP lock or active drain toggles."
      )
      sb.appendLine(
        "- Emergence Shield & Bank Bonus: Respawning or exiting Sanctuary grants a Hexagonal Emergence Shield (5.0s for pilots / 2.5s for AI bots; cancelled if you fire). Ricochet bank-shots earn +10% bonus damage."
      )
      return sb.toString().trim()
    }

    // 6. Specific named ship lookup (Pulsar, Solaris, Manta, etc.)
    val matchedShip =
      allShips.firstOrNull { spec ->
        val cname = cleanName(spec.id, spec.name).lowercase(Locale.US)
        spec.id != 10 && q.contains(cname)
      }
    if (matchedShip != null) {
      val cname = cleanName(matchedShip.id, matchedShip.name)
      val shotsPerSec = if (matchedShip.primaryCooldown > 0.001f) 1f / matchedShip.primaryCooldown else 0f
      val volleyDmg = matchedShip.primaryDamage * matchedShip.primaryStreams
      val rawDps = volleyDmg * shotsPerSec
      sb.appendLine()
      sb.appendLine("$cname (${matchedShip.role}) — 100-POINT PARITY SPEC:")
      sb.appendLine(
        "- Allocation: Speed ${matchedShip.speedPts}, Thrust ${matchedShip.thrustPts}, Turn ${matchedShip.turnPts}, Max Flux ${matchedShip.maxFluxPts}, Regen ${matchedShip.rechargePts}, Primary ${matchedShip.primaryPts}, Secondary ${matchedShip.secondaryPts} (${matchedShip.totalAllocatedPoints} Pts)."
      )
      sb.appendLine(
        "- Hull: Max Flux ${matchedShip.maxFlux.toInt()}, Recharge ${matchedShip.rechargeRate.toInt()} Flux/s, Top Speed ${matchedShip.topSpeed.toInt()} px/s (Afterburner ${matchedShip.afterburnerSpeed.toInt()} px/s)."
      )
      sb.appendLine(
        "- Primary [${matchedShip.primaryTitle}]: ${matchedShip.primaryStreams}x${matchedShip.primaryDamage.toInt()} DMG (${volleyDmg.toInt()}/volley), Cost ${matchedShip.primaryCost.toInt()} Flux, CD ${String.format(Locale.US, "%.2f", matchedShip.primaryCooldown)}s, Bounces ${matchedShip.primaryBounces}, Raw DPS ${rawDps.toInt()} Flux/s."
      )
      if (matchedShip.hasBomb) {
        sb.appendLine(
          "- Secondary [${matchedShip.secondaryTitle}]: Cost ${matchedShip.bombCost.toInt()} Flux, CD ${String.format(Locale.US, "%.2f", matchedShip.bombCooldown)}s, Damage ${matchedShip.bombDamage.toInt()} Flux, Bounces ${matchedShip.bombBounces}."
        )
      } else {
        sb.appendLine("- Secondary: None (all 100 points invested into hull and Primary firepower).")
      }
      return sb.toString().trim()
    }

    // 7. Rift Frame / 100-Point Drydock / Frame A-E builds
    if (hasAny("rift frame", "drydock", "frame a", "frame b", "frame c", "frame d", "frame e", "100-point", "100 point", "custom ship", "build")) {
      sb.appendLine()
      sb.appendLine("100-POINT RIFT FRAME DRYDOCK & FRAMES A-E:")
      sb.appendLine(
        "- All 8 cosmic hulls including Rift Frame are open immediately at 0 Resonance with full 100-Point parity."
      )
      sb.appendLine(
        "- Click-Only Drydock: Select from 8 Primaries and 15 Secondaries, dial your 5 hull stats (FLUX, REGEN, SPEED, THRUST, TURN) inside the 100-Point budget, compare loadouts side-by-side, and test live in the 1:1 Mini-Rift preview."
      )
      sb.appendLine(
        "- Slot Economy: Frame A is always open at 0 Resonance; Frame B is a permanent 50 Rift Shard unlock; Frame C (650), Frame D (1,100), and Frame E (1,600) activate strictly while Live Resonance meets their threshold and fall back cleanly to Frame A if Live Resonance drops."
      )
      return sb.toString().trim()
    }

    // 8. Playfield Rifts / Chrono Rift / Gravity Implosion / Unstable Convergence
    if (hasAny("chrono", "gravity", "repulsor", "phase", "unstable", "storm wall", "plasma rift", "implosion", "anomaly", "playfield rift")) {
      sb.appendLine()
      sb.appendLine("5 VOLUMETRIC PLAYFIELD RIFTS & 10.0s UNSTABLE CONVERGENCE:")
      sb.appendLine(
        "- Plasma Rift (Crimson-Magenta): Thermal burn draining ${(RiftCalibrationState.plasmaRiftDamagePct * 100f).toInt()}% Max Flux per 0.6s and incinerating Swarm Drones and Holo Phantoms."
      )
      sb.appendLine(
        "- Repulsor Rift (Ice-Blue): Outward deflection plus inner-rim 1.45x Afterburner supersonic slingshot."
      )
      sb.appendLine(
        "- Gravity Rift (Violet): Absorbs primary bolts (+14px), warheads (+32px), and drones/phantoms (+14px) up to 440px max; at >= 260px mass drags nearby Crystal Asteroids, Orbital Stations, and Debris into a 950/s tidal crush implosion."
      )
      sb.appendLine(
        "- Paired Phase Rifts (Cyan-Teal A <-> B): Instant quadrant portal preserving 100% momentum for ships and projectiles."
      )
      sb.appendLine(
        "- Chrono Rift (Amber-Gold): Slows incoming projectiles and Swarm Drones to 45% velocity while ships fly at 100% speed and cycle Secondary cooldowns 1.5x faster."
      )
      sb.appendLine(
        "- Unstable Rift Convergence (Multi-Spectrum): Any two overlapping Rifts fuse into a 10.0s tear. At 0.0s the 1x core insta-kills ships inside (-25 Live Resonance, floored at 0) while a 3x shockwave deals up to 65% Max Flux falloff damage and shatters nearby Crystal Asteroids."
      )
      return sb.toString().trim()
    }

    // 9. Rift Station Sanctuary / Defense Nova / Crystal Asteroids
    if (hasAny("station", "sanctuary", "safe zone", "nova", "asteroid", "crystal", "backfire")) {
      sb.appendLine()
      sb.appendLine("RIFT STATION SANCTUARY, CRYSTAL ASTEROIDS & 10-HIT DEFENSE NOVAS:")
      sb.appendLine(
        "- Rift Station Sanctuary: Central weapons-disarmed ring active in Rift Convergence and Flux Core (15.0s max stay / eviction warp, 15.0s re-entry lockout, accelerated Flux recharge; disabled in Rift Skirmish, Stasis Breach, Rift Control, and Syndicate Wars)."
      )
      sb.appendLine(
        "- Crystal Asteroids: 1,800 HP integrity; shattering one guarantees a visible Supply Pod drop and queues a 20s respawn."
      )
      sb.appendLine(
        "- 10-Hit Orbital Station Defense Nova: Orbital Stations absorb hits 1-9 and unleash a 16-bolt 360-degree Defense Nova (135 DMG per bolt) on hit 10."
      )
      return sb.toString().trim()
    }

    // 10. Modes / Custom Rifts / Practice Rift
    if (hasAny("mode", "ranked", "convergence", "skirmish", "flux core", "breach", "control", "syndicate war", "custom", "practice")) {
      sb.appendLine()
      sb.appendLine("6 RANKED MODES, CUSTOM RIFTS & PRACTICE RIFT:")
      sb.appendLine("- 1. Rift Convergence: Open FFA public arena with Rift Station Sanctuary, Playfield Rifts, and Live Resonance.")
      sb.appendLine("- 2. Flux Core: Capture and hold the central Flux Core orb (strictly entity-ID tracked) across 10 Overcharge Tiers; core ejects at 1,650 px/s on carrier elimination or Sanctuary entry.")
      sb.appendLine("- 3. Rift Skirmish: 2v2-5v5 Best-of-3 team combat (Ship Lock ON, Sanctuary OFF).")
      sb.appendLine("- 4. Rift Control: 3v3 / 5v5 / 10v10 two-Rift Alpha/Omega tug-of-war to 1,000 points (Sanctuary OFF).")
      sb.appendLine("- 5. Stasis Breach: 10v10 team capture into East/West Stasis Vaults — smash the 6,000 Flux Stasis Vault Core to free Detained allies (Sanctuary OFF).")
      sb.appendLine("- 6. Syndicate Wars: Direct Syndicate-vs-Syndicate team clash (Ship Lock ON, same-Syndicate Squadron).")
      sb.appendLine("- Plus Custom Rifts (Public/Private rooms with 5%-step rules) and Practice Rift (12-crate floor and optional sparring bots).")
      return sb.toString().trim()
    }

    // 11. Closed Crate Economy / 13-Crate Pool / Weapons / Buffs
    if (hasAny("weapon", "dps", "damage", "buff", "crate", "supply", "repel", "swarm", "chakram", "shatter", "tractor", "lance", "phantom", "aegis", "overclock")) {
      sb.appendLine()
      sb.appendLine("CLOSED 2x-SHIPS CRATE ECONOMY & EXACT 13-CRATE POOL:")
      sb.appendLine(
        "- Closed Conservation: Active buffs (playfield + held) are conserved at 2 x active ships (min 6 live / min 12 Practice Rift). Eliminated ships drop a visible crate near wreckage; Crystal Asteroids guarantee a drop; bots skip extra crates once holding 2 buffs unless below 55% Flux."
      )
      sb.appendLine(
        "- Bucket A (7 Tactical Deployables, 50%): Swarm Drones (8%, 5x220 DMG, 620 px/s), Shatter Cone (7%, +2 charges, 2x7x85 DMG), Chakram (8%, +2 charges, 520 DMG, 4 bounces), Tractor Web (7%, 75F/s), Lance Beam (7%, 105F/s, 260 DMG/0.5s), Plasma Shield (7%, 85F/s, 220 DPS), Holo Phantom (6%, 6.5s decoy)."
      )
      sb.appendLine(
        "- Bucket B (6 Instant & Hull Enhancers, 50%): Flux Surge (9%, +750F), Repel (9%, max 4), Multi-Shot (8%), Ricochet (8%, +1 bounce), Thruster Overclock (8%, 3x), Aegis Plating (8%, 8/14/20% DR + 5/10/15% Max Flux)."
      )
      return sb.toString().trim()
    }

    // 12. Hub / Hangar / Dossier / Helm Systems / Codex navigation
    if (hasAny("helm", "codex", "audio", "synth", "graphics", "dossier", "telemetry", "tab", "hub", "settings", "menu", "enter rift", "exit rift", "hangar", "charge")) {
      sb.appendLine()
      sb.appendLine("HUB, HANGAR DECK, 3-TAB PILOT DOSSIER, 3-TAB HELM SYSTEMS & 4-TAB TACTICAL CODEX:")
      sb.appendLine(
        "- Hangar Deck & Compare Workbench: Select any of the 8 cosmic hulls and tap Charge to set it as your Charged active combat hull. Tap the bottom-left Compare pod to open the 3-Tab Overwatch Compare Workbench (Ships | Primary | Secondary), pick any 2 items, and tap the gold-lit top Compare button for side-by-side stats, weapons, and hull ownership — or tap any of the 5 stat tiles to rank all 8 hulls with the 5-stat quick switcher (Flux, Regen, Speed, Thrust, Turn)."
      )
      sb.appendLine(
        "- Deployment & Return: Tap Enter Rift >> from Active Rifts or Overwatch to deploy into a match, and tap Exit Rift to leave an active match cleanly back to Rift Station orbit."
      )
      sb.appendLine(
        "- Pilot Dossier (tap Callsign in Canopy): Left Identity Bay + 3-Tab Right Bay (CAREER | HULLS | TELEMETRY) with career stats, per-ship Resonance progress bars, and the 8-hull Survival Sheet."
      )
      sb.appendLine(
        "- Helm Systems & Tactical Codex: 3-Tab left bay (CONTROLS | AUDIO | SYSTEM) paired with the 4-Tab Tactical Codex (BASICS | MODES | BUFFS | RIFTS)."
      )
      return sb.toString().trim()
    }

    // 13. Economy / Shards / Cosmetics / Conduit Tiers / Leaderboard / My Stats
    if (hasAny("resonance", "conduit", "shard", "store", "cosmetic", "skin", "halo", "finisher", "leaderboard", "top", "accuracy", "directive", "stat", "profile", "my ")) {
      if (eng != null) {
        val p = eng.localPlayer
        val liveRes = eng.liveResonance
        val peakRes = max(liveRes, eng.peakResonance)
        val tier = RiftProgressionCatalog.getConduitTierForResonance(liveRes)
        val next = RiftProgressionCatalog.getNextConduitTierThreshold(liveRes)
        val startRes = eng.getLocalStartingBounty()
        sb.appendLine()
        sb.appendLine("ACTIVE PILOT STATUS:")
        sb.appendLine(
          "- Pilot: ${p.callsign} | Conduit Rank Tier: ${tier.title} (${if (liveRes >= 1500) "MAX TIER" else "Next: ${next.first} Resonance -> ${next.second}"})"
        )
        sb.appendLine(
          "- Resonance: Live $liveRes | Peak $peakRes | Starting Match Resonance $startRes | Active Hull: ${eng.formatShipLabel(p)} (${eng.getShipResonance(p.shipId)} Resonance) | Rift Shards: ${eng.riftShards}"
        )
      }
      val realBoard =
        (cachedAllTimeLeaderboard + cachedPvpLeaderboard)
          .distinctBy { "${it.userId}|${it.callsign}" }
          .filter {
            val tag = it.syndicateTag.trim().uppercase(Locale.US)
            tag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS && !it.callsign.contains("[BOT]")
          }
          .sortedByDescending { it.allTimeBounty }
      if (realBoard.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("TOP SWORN PILOTS:")
        realBoard.take(5).forEachIndexed { idx, entry ->
          val tag = if (entry.syndicateTag.isNotBlank()) "[${entry.syndicateTag}] " else ""
          sb.appendLine("  #${idx + 1} $tag${entry.callsign} — ${entry.allTimeBounty} Peak Resonance (${entry.allTimeKills}K/${entry.allTimeDeaths}D)")
        }
      }
      sb.appendLine()
      sb.appendLine("RESONANCE PROGRESSION & FAIR COSMETIC ECONOMY:")
      sb.appendLine(
        "- Progression is 100% Live Resonance and 3 Daily Directives (8 / 10 / 12 Rift Shards + 20 Shard 3/3 Sweep Bonus; 30 starting Shards; 999 non-depleting tester Shards while Play Billing is dormant)."
      )
      sb.appendLine(
        "- 3 Cosmetic Categories (Skins, Finish, Halos): Every tab follows one consistent order — Standard Issue -> Universal Live Resonance Unlocks (All Ships, reverting cleanly to default if Resonance drops) -> Paid Per-Ship Exclusives (Rift Shards)."
      )
      sb.appendLine(
        "- Frame Slots & Renames: Frame A is open at 0 Resonance; Frame B and 2nd+ Callsign renames cost 50 Rift Shards (1st rename free); Frames C/D/E (650/1,100/1,600) activate strictly via Live Resonance."
      )
      return sb.toString().trim()
    }

    // 14. 8-Ship Cosmic Roster & 3-Tab Overwatch Compare Workbench overview
    if (hasAny("ship", "hull", "roster", "all 8", "best ship", "compare")) {
      sb.appendLine()
      sb.appendLine("8-SHIP COSMIC ROSTER & 3-TAB OVERWATCH COMPARE WORKBENCH:")
      sb.appendLine(
        "- Hangar Deck: Select any hull and tap Charge to set it as your Charged ship. Tap the bottom-left Compare button to open the 3-Tab Overwatch Compare Workbench (Ships | Primary | Secondary), pick any 2 items, and tap the gold-lit top Compare button — or tap any of the 5 stat tiles to switch across Max Flux, Regen, Max Speed, Thrust, and Turn rankings."
      )
      for (spec in allShips) {
        val cname = cleanName(spec.id, spec.name)
        sb.appendLine(
          "- $cname (${spec.role}): Flux ${spec.maxFlux.toInt()}, Speed ${spec.topSpeed.toInt()} px/s, Primary ${spec.primaryTitle}, Secondary ${if (spec.hasBomb) spec.secondaryTitle else "None"}."
        )
      }
      return sb.toString().trim()
    }

    // 15. General RIFT tactical brief (grounded in live snapshot & engine)
    sb.appendLine()
    if (eng != null) {
      val p = eng.localPlayer
      val liveRes = eng.liveResonance
      val peakRes = max(liveRes, eng.peakResonance)
      val tier = RiftProgressionCatalog.getConduitTierForResonance(liveRes)
      sb.appendLine(
        "Active Telemetry: ${p.callsign} flying ${eng.formatShipLabel(p)} | Conduit Tier: ${tier.title} | Live Resonance: $liveRes (Peak $peakRes) | Rift Shards: ${eng.riftShards}."
      )
    } else if (liveTelemetrySnapshot.isNotBlank()) {
      val activeLine =
        liveTelemetrySnapshot
          .lineSequence()
          .firstOrNull { it.contains("Active Pilot:") || it.startsWith("Pilot:") }
      if (!activeLine.isNullOrBlank()) {
        sb.appendLine(activeLine.trim())
      }
    }
    sb.appendLine(
      "Local tactical database online. Ask about the 8-Ship Cosmic Roster (Pulsar through Rift Frame), Orion Always-On Multi-Fan, 3-Tier Combat Flux Recharge, Closed 2x-Ships Supply Crate Economy & 13-Crate Pool, Crystal Asteroids (1,800 HP) & 10-Hit Orbital Stations, 5 Playfield Rifts & 10s Unstable Convergence, 6 Ranked Modes (incl. Stasis Breach 6,000 Flux Vault Core), fair universal vs. per-ship cosmetics, or 3-Tab Dossier / Helm Systems / 4-Tab Codex navigation."
    )
    return sb.toString().trim()
  }

  private fun updateStreamingMessage(targetId: Long, newText: String, stillStreaming: Boolean) {
    _messages.value =
      _messages.value.map { msg ->
        if (msg.id == targetId) {
          msg.copy(text = newText, isStreaming = stillStreaming)
        } else {
          msg
        }
      }
  }
}
