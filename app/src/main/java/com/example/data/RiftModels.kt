package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale
import org.json.JSONObject

object RiftCommunityRoles {
  val VERIFIED_DEV_CALLSIGNS: Set<String> = setOf("GRATZ", "GRATZDUDE", "ARCHITECT")
  val VERIFIED_DEV_UIDS: MutableSet<String> = mutableSetOf()

  fun isDeveloperArchitect(uid: String, callsign: String): Boolean {
    val cleanUid = uid.trim()
    if (cleanUid.isNotBlank() && cleanUid in VERIFIED_DEV_UIDS) return true
    val cleanCallsign = callsign.trim().uppercase(Locale.US)
    return cleanCallsign in VERIFIED_DEV_CALLSIGNS
  }
}

@IgnoreExtraProperties
data class PilotDossier(
  @DocumentId val id: String = "",
  val userId: String = "",
  val callsign: String = "COMMANDER",
  val syndicateTag: String = "GUEST",
  val syndicateName: String = "Guest Tracking Framework",
  val preferredShipId: Long = 1L,
  val preferredFoundry: String = "Independent",
  val preferredMode: String = "FFA",
  val pvpKills: Long = 0L,
  val pvpDeaths: Long = 0L,
  val pvpBountyPeak: Long = 100L,
  val allTimeKills: Long = 0L,
  val allTimeDeaths: Long = 0L,
  val allTimeBountyPeak: Long = 100L,
  val convergencesWon: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class LeaderboardEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val visibility: String = "public",
  val callsign: String = "COMMANDER",
  val syndicateTag: String = "GUEST",
  val armadaTag: String = "SOLO",
  val armadaTierSize: Int = 1,
  val shipId: Long = 1L,
  val foundry: String = "Independent",
  val pvpKills: Long = 0L,
  val pvpDeaths: Long = 0L,
  val pvpBounty: Long = 100L,
  val allTimeKills: Long = 0L,
  val allTimeDeaths: Long = 0L,
  val allTimeBounty: Long = 100L,
  val convergencesWon: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LivePilotState(
  @DocumentId val id: String = "",
  val userId: String = "",
  val visibility: String = "public",
  val sectorId: String = "warzone_10v10",
  val callsign: String = "COMMANDER",
  val syndicateTag: String = "",
  val armadaName: String = "",
  val shipId: Long = 1L,
  val freq: Long = 0L,
  val x: Double = 2000.0,
  val y: Double = 2000.0,
  val vx: Double = 0.0,
  val vy: Double = 0.0,
  val angle: Double = 0.0,
  val weaponAngle: Double = 0.0,
  @get:PropertyName("isFiringPrimary") @PropertyName("isFiringPrimary") val isFiringPrimary: Boolean = false,
  @get:PropertyName("isAfterburning") @PropertyName("isAfterburning") val isAfterburning: Boolean = false,
  @get:PropertyName("isCloaked") @PropertyName("isCloaked") val isCloaked: Boolean = false,
  @get:PropertyName("isRespawning") @PropertyName("isRespawning") val isRespawning: Boolean = false,
  @get:PropertyName("isInStasisBrig") @PropertyName("isInStasisBrig") val isInStasisBrig: Boolean = false,
  val secondarySeq: Long = 0L,
  val secondaryType: String = "NONE",
  val secondaryAim: Double = 0.0,
  val energy: Long = 2400L,
  val maxEnergy: Long = 2400L,
  val bounty: Long = 100L,
  val liveResonance: Long = 0L,
  val lastPingType: String = "NONE",
  val lastPingX: Double = 0.0,
  val lastPingY: Double = 0.0,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
  @get:Exclude val localSyncSeq: Long = 0L,
)

data class CloudSyncHealth(
  val isConnected: Boolean = false,
  val lastHeartbeatOkMs: Long = 0L,
  val lastSnapshotOkMs: Long = 0L,
  val statusLabel: String = "STANDBY",
  val lastError: String? = null,
)

@Keep
@IgnoreExtraProperties
data class SectorCombatEvent(
  @DocumentId val id: String = "",
  val senderUid: String = "",
  val targetUid: String = "",
  val sectorId: String = "SECTOR_CONVERGENCE",
  val eventType: String = "HIT",
  val damage: Long = 0L,
  val bountyAward: Long = 0L,
  val weaponLabel: String = "",
  val senderCallsign: String = "PILOT",
  val senderTag: String = "",
  val senderShipId: Long = 1L,
  val createdAtMs: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SectorInstanceState(
  @DocumentId val id: String = "",
  val sectorId: String = "SECTOR_CONVERGENCE",
  val hostUid: String = "",
  val fluxCarrierUid: String = "",
  val fluxOrbX: Double = 4000.0,
  val fluxOrbY: Double = 3680.0,
  val fluxOrbVx: Double = 0.0,
  val fluxOrbVy: Double = 0.0,
  val fluxTier: Long = 0L,
  val fluxHoldSec: Double = 0.0,
  val rcWestScore: Double = 0.0,
  val rcEastScore: Double = 0.0,
  val rcTimerSec: Double = 180.0,
  val rcAlphaCtrl: Double = 0.0,
  val rcAlphaLock: Long = -1L,
  val rcOmegaCtrl: Double = 0.0,
  val rcOmegaLock: Long = -1L,
  val sbTimerSec: Double = 180.0,
  val sbWestCaps: Long = 0L,
  val sbEastCaps: Long = 0L,
  val sbWestCoreHp: Double = 40000.0,
  val sbEastCoreHp: Double = 40000.0,
  val jailedUidsCsv: String = "",
  val updatedAtMs: Long = 0L,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SyndicateInfo(
  @DocumentId val id: String = "",
  val ownerId: String = "",
  val tag: String = "",
  val name: String = "",
  val foundryOrigin: String = "Independent",
  val motto: String = "",
  val memberCount: Int = 1,
  val combinedBounty: Long = 100L,
  @get:PropertyName("isCustom") @PropertyName("isCustom") val isCustom: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun isRealPlayerFoundedSyndicate(): Boolean {
    val cleanId = id.trim().lowercase(Locale.US)
    val cleanTag = tag.trim().uppercase(Locale.US)
    val cleanOwner = ownerId.trim()
    if (!isCustom) return false
    if (cleanId in setOf("syn_aex", "syn_obs", "syn_sol", "syn_vtx", "syn_rft")) return false
    if (
      cleanOwner.isEmpty() ||
        cleanOwner.startsWith("dev_", ignoreCase = true) ||
        cleanOwner.startsWith("drifter_", ignoreCase = true) ||
        cleanOwner.startsWith("guest_", ignoreCase = true) ||
        cleanOwner.startsWith("bot_", ignoreCase = true)
    ) {
      return false
    }
    if (cleanTag.length !in 1..4) return false
    if (
      cleanTag in
        setOf(
          "BOT",
          "RFT",
          "GUEST",
          "GUE",
          "GUES",
          "NOV",
          "NOVA",
          "FREE",
          "SOLO",
          "UNAFFILIATED",
          "NONE",
          "KSTL",
          "AURL",
          "VRTX",
          "RUST",
        )
    ) {
      return false
    }
    return true
  }

  fun isValidRealPlayerSyndicate(): Boolean = isRealPlayerFoundedSyndicate()
}

data class SyndicateMemberEntry(
  val uid: String,
  val callsign: String,
  val tag: String,
  val shipId: Int,
  val shipName: String,
  val role: String,
  val bountyContribution: Long,
  val kills: Long,
  val isOnline: Boolean,
  val isLocalPlayer: Boolean = false,
)

data class PilotAchievement(
  val id: String,
  val title: String,
  val description: String,
  val unlocked: Boolean,
  val progressText: String,
)

data class FriendPilotEntry(
  val uid: String,
  val callsign: String,
  val syndicateTag: String,
  val shipId: Int,
  val statusText: String,
  val isOnline: Boolean,
  val currentArmadaName: String,
  val currentArmadaCount: Int,
  val bounty: Int,
)

data class ArmadaMemberSlot(
  val uid: String,
  val callsign: String,
  val syndicateTag: String,
  val shipId: Int,
  val isLeader: Boolean = false,
  val resonance: Int = 0,
  val isOnline: Boolean = true,
  val activityLabel: String = "ONLINE",
)

@Keep
@IgnoreExtraProperties
data class CloudCustomGameRoom(
  @DocumentId val id: String = "",
  val roomCode: String = "",
  val instanceId: String = "",
  val hostUid: String = "",
  val hostCallsign: String = "PILOT",
  val title: String = "",
  val visibility: String = "public",
  @get:PropertyName("privateRoom") @PropertyName("privateRoom") val privateRoom: Boolean = false,
  val baseMode: String = "SECTOR_CONVERGENCE",
  val teamSizeBracket: Int = 5,
  val matchDurationMinutes: Int = 10,
  val allowArmadasInFfa: Boolean = true,
  val botsEnabled: Boolean = true,
  val bulletSizeMult: Double = 1.0,
  val damageMult: Double = 1.0,
  val speedMult: Double = 1.0,
  val healthMult: Double = 1.0,
  val rechargeMult: Double = 1.0,
  val crateSpawnMult: Double = 1.0,
  val damageTakenScalePct: Int = 100,
  val weaponFluxCostScalePct: Int = 100,
  val botCount: Int = 12,
  val botSkillLevel: Int = 1,
  val scoreCap: Int = 50,
  val createdAtMs: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SyndicateChatMessage(
  @DocumentId val id: String = "",
  val senderUid: String = "",
  val senderCallsign: String = "PILOT",
  val senderSyndicateTag: String = "",
  val timestampLabel: String = "JUST NOW",
  val messageText: String = "",
  @get:PropertyName("isArmadaRecruitBanner") @PropertyName("isArmadaRecruitBanner") val isArmadaRecruitBanner: Boolean = false,
  val armadaName: String = "",
  val armadaCurrentSize: Int = 1,
  val armadaMaxSize: Int = 5,
  val armadaObjective: String = "",
  val requestSent: Boolean = false,
  val createdAtMs: Long = System.currentTimeMillis(),
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun normalizedChannelKey(): String {
    val raw = timestampLabel.trim().uppercase(Locale.US)
    return when {
      raw.isEmpty() || raw == "JUST NOW" || raw == "LIVE" || raw == "#MAIN-LOBBY" || raw == "MAIN-LOBBY" ->
        "#SECTOR-LOUNGE"
      raw == "#CHANGE-LOG" || raw == "CHANGE-LOG" || raw == "#PATCH-LOG" -> "#PATCH-LOG"
      raw == "#BUG-REPORT" || raw == "BUG-REPORT" || raw == "#BUG-REPORTS" -> "#BUG-REPORTS"
      raw == "#ARMADA-CHAT" || raw == "ARMADA-CHAT" ->
        if (armadaName.isNotBlank()) "STRIKE:${armadaName.trim().uppercase(Locale.US)}".take(24)
        else "STRIKE:SQUAD"
      raw.startsWith("SYNDICATE:") -> {
        val sub = raw.removePrefix("SYNDICATE:").trim().let { if (it.startsWith("#")) it else "#$it" }
        val tag = senderSyndicateTag.trim().uppercase(Locale.US).take(4).ifEmpty { "SYN" }
        "SYN:$tag:$sub".take(24)
      }
      raw.startsWith("SYN:") || raw.startsWith("STRIKE:") -> raw.take(24)
      raw.startsWith("#") -> raw.take(24)
      else -> "#$raw".take(24)
    }
  }

  fun resolvedChannelKey(): String = normalizedChannelKey().lowercase(Locale.US)

  fun isBugReportCard(): Boolean =
    resolvedChannelKey() == "#bug-reports" || armadaObjective.startsWith("BUG|", ignoreCase = true)

  fun isBuildShareCard(): Boolean = armadaObjective.startsWith("BUILD|", ignoreCase = true)

  fun isPrivateRoomInviteCard(): Boolean = armadaObjective.startsWith("ROOM|", ignoreCase = true)

  fun parsedBuildShareRecipeJson(): String? {
    if (!isBuildShareCard()) return null
    val fromObjective = armadaObjective.substringAfter("|", "").trim()
    if (fromObjective.startsWith("{") && fromObjective.endsWith("}")) return fromObjective
    val braceStart = messageText.indexOf('{')
    val braceEnd = messageText.lastIndexOf('}')
    if (braceStart >= 0 && braceEnd > braceStart) {
      return messageText.substring(braceStart, braceEnd + 1).trim()
    }
    return fromObjective.takeIf { it.isNotEmpty() }
  }

  fun parsedRoomCode(): String? {
    if (!isPrivateRoomInviteCard()) return null
    val parts = armadaObjective.split("|")
    val fromObj =
      parts
        .getOrNull(1)
        ?.trim()
        ?.uppercase(Locale.US)
        ?.replace(Regex("[^A-Z0-9]"), "")
        ?.take(6)
        .orEmpty()
    if (fromObj.length in 4..6) return fromObj
    val regexMatch = Regex("\\b([A-Z0-9]{6})\\b").find(messageText.uppercase(Locale.US))
    return regexMatch?.groupValues?.getOrNull(1)
  }
}

data class SectorBugReport(
  val id: String = "",
  val reporterUid: String = "",
  val reporterCallsign: String = "",
  val syndicateTag: String = "",
  val category: String = "PHYSICS / COLLISION",
  val description: String = "",
  val buildVersion: Int = 57,
  val activeMode: String = "NEXUS_LOBBY",
  val activeShipId: Int = 1,
  val screenDpSummary: String = "",
  val createdAtMs: Long = System.currentTimeMillis(),
)

data class CloudSyndicateMeta(
  val tag: String = "",
  val ownerId: String = "",
  val crestJson: String = "",
  val customChannels: List<String> = listOf("#general"),
  val invitedGuests: Set<String> = emptySet(),
  val inviteOnly: Boolean = false,
  val officerCallsigns: Set<String> = emptySet(),
  val updatedAtMs: Long = 0L,
)

data class ExecutionerTelemetry(
  val survivedToConvergence: Boolean = false,
  val killerCallsign: String = "",
  val killerSyndicateTag: String = "GUEST",
  val killerShip: String = "",
  val killingWeapon: String = "",
  val killerBountyAtKill: Int = 0,
  val bountyEarnedFromYou: Int = 0,
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("survivedToConvergence", survivedToConvergence)
      put("killerCallsign", killerCallsign)
      put("killerSyndicateTag", killerSyndicateTag)
      put("killerShip", killerShip)
      put("killingWeapon", killingWeapon)
      put("killerBountyAtKill", killerBountyAtKill)
      put("bountyEarnedFromYou", bountyEarnedFromYou)
    }

  companion object {
    fun fromJson(obj: JSONObject?): ExecutionerTelemetry {
      if (obj == null) return ExecutionerTelemetry()
      val rawTag = obj.optString("killerSyndicateTag", "GUEST").uppercase(Locale.US)
      val cleanTag = if (rawTag in setOf("KSTL", "AURL", "VRTX", "RUST", "")) "GUEST" else rawTag
      return ExecutionerTelemetry(
        survivedToConvergence = obj.optBoolean("survivedToConvergence", false),
        killerCallsign = obj.optString("killerCallsign", ""),
        killerSyndicateTag = cleanTag,
        killerShip = stripShipNumberPrefix(obj.optString("killerShip", "")),
        killingWeapon = obj.optString("killingWeapon", ""),
        killerBountyAtKill = obj.optInt("killerBountyAtKill", 0),
        bountyEarnedFromYou = obj.optInt("bountyEarnedFromYou", 0),
      )
    }
  }
}

private fun stripShipNumberPrefix(raw: String): String =
  raw
    .trim()
    .replace(Regex("^\\d+\\s*-\\s*"), "")
    .replace("9A", "Frame A")
    .replace("9B", "Frame B")
    .replace("9C", "Frame C")
    .replace("9D", "Frame D")
    .replace("9E", "Frame E")

data class CurrentLifeStats(
  var bountyReached: Int = 100,
  var shipId: Int = 1,
  var shipFlown: String = "Viper",
  var timeSurvivedSec: Float = 0f,
  var pvpKills: Int = 0,
  var botKills: Int = 0,
  var hvtShutdowns: Int = 0,
  var damageDealt: Float = 0f,
  var damageTaken: Float = 0f,
  var shotsFired: Int = 0,
  var shotsHit: Int = 0,
  var buffsCollected: Int = 0,
) {
  fun accuracyPercent(): Int {
    if (shotsFired <= 0) return 0
    return ((shotsHit.toFloat() / shotsFired.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }

  fun toSnapshot(
    executioner: ExecutionerTelemetry = ExecutionerTelemetry(),
    recordedAtMs: Long = System.currentTimeMillis(),
  ): PeakBountyRunSnapshot =
    PeakBountyRunSnapshot(
      bountyReached = bountyReached,
      shipId = shipId,
      shipFlown = shipFlown,
      timeSurvivedSec = timeSurvivedSec,
      pvpKills = pvpKills,
      botKills = botKills,
      hvtShutdowns = hvtShutdowns,
      damageDealt = damageDealt,
      damageTaken = damageTaken,
      shotsFired = shotsFired,
      shotsHit = shotsHit,
      buffsCollected = buffsCollected,
      recordedAtMs = recordedAtMs,
      executioner = executioner,
    )
}

data class PeakBountyRunSnapshot(
  val bountyReached: Int = 100,
  val shipId: Int = 1,
  val shipFlown: String = "Viper",
  val timeSurvivedSec: Float = 0f,
  val pvpKills: Int = 0,
  val botKills: Int = 0,
  val hvtShutdowns: Int = 0,
  val damageDealt: Float = 0f,
  val damageTaken: Float = 0f,
  val shotsFired: Int = 0,
  val shotsHit: Int = 0,
  val buffsCollected: Int = 0,
  val recordedAtMs: Long = System.currentTimeMillis(),
  val executioner: ExecutionerTelemetry = ExecutionerTelemetry(),
) {
  fun accuracyPercent(): Int {
    if (shotsFired <= 0) return 0
    return ((shotsHit.toFloat() / shotsFired.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }

  fun formattedDuration(): String {
    val totalSec = timeSurvivedSec.toInt().coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format(Locale.US, "%dm %02ds", mins, secs)
  }

  fun toJsonString(): String =
    JSONObject().apply {
      put("bountyReached", bountyReached)
      put("shipId", shipId)
      put("shipFlown", shipFlown)
      put("timeSurvivedSec", timeSurvivedSec.toDouble())
      put("pvpKills", pvpKills)
      put("botKills", botKills)
      put("hvtShutdowns", hvtShutdowns)
      put("damageDealt", damageDealt.toDouble())
      put("damageTaken", damageTaken.toDouble())
      put("shotsFired", shotsFired)
      put("shotsHit", shotsHit)
      put("buffsCollected", buffsCollected)
      put("recordedAtMs", recordedAtMs)
      put("executioner", executioner.toJson())
    }.toString()

  companion object {
    fun fromJsonString(raw: String?): PeakBountyRunSnapshot? {
      if (raw.isNullOrBlank()) return null
      return try {
        val obj = JSONObject(raw)
        PeakBountyRunSnapshot(
          bountyReached = obj.optInt("bountyReached", 100),
          shipId = obj.optInt("shipId", 1),
          shipFlown = stripShipNumberPrefix(obj.optString("shipFlown", "Viper")).ifEmpty { "Viper" },
          timeSurvivedSec = obj.optDouble("timeSurvivedSec", 0.0).toFloat(),
          pvpKills = obj.optInt("pvpKills", 0),
          botKills = obj.optInt("botKills", 0),
          hvtShutdowns = obj.optInt("hvtShutdowns", 0),
          damageDealt = obj.optDouble("damageDealt", 0.0).toFloat(),
          damageTaken = obj.optDouble("damageTaken", 0.0).toFloat(),
          shotsFired = obj.optInt("shotsFired", 0),
          shotsHit = obj.optInt("shotsHit", 0),
          buffsCollected = obj.optInt("buffsCollected", 0),
          recordedAtMs = obj.optLong("recordedAtMs", System.currentTimeMillis()),
          executioner = ExecutionerTelemetry.fromJson(obj.optJSONObject("executioner")),
        )
      } catch (_: Exception) {
        null
      }
    }
  }
}

data class SyndicateServiceEntry(
  val syndicateTag: String,
  val syndicateName: String,
  val role: String = "Pilot",
  val joinedTimestamp: Long,
  val leftTimestamp: Long = 0L,
  val totalKills: Long = 0L,
  val peakBountyAchieved: Long = 100L,
  val publicGameWins: Long = 0L,
) {
  val isActive: Boolean
    get() = leftTimestamp <= 0L

  fun formatTenure(nowMs: Long = System.currentTimeMillis()): String {
    val endMs = if (leftTimestamp > 0L) leftTimestamp else nowMs
    val elapsedMs = (endMs - joinedTimestamp).coerceAtLeast(0L)
    val totalMinutes = elapsedMs / 60_000L
    val days = totalMinutes / (24L * 60L)
    val hours = (totalMinutes / 60L) % 24L
    val mins = totalMinutes % 60L
    return String.format(Locale.US, "%dd %dh %dm", days, hours, mins)
  }

  fun toJson(): JSONObject =
    JSONObject().apply {
      put("syndicateTag", syndicateTag)
      put("syndicateName", syndicateName)
      put("role", role)
      put("joinedTimestamp", joinedTimestamp)
      put("leftTimestamp", leftTimestamp)
      put("totalKills", totalKills)
      put("peakBountyAchieved", peakBountyAchieved)
      put("publicGameWins", publicGameWins)
    }

  companion object {
    fun fromJson(obj: JSONObject): SyndicateServiceEntry {
      val rawTag = obj.optString("syndicateTag", "GUEST").uppercase(Locale.US)
      val cleanTag = if (rawTag in setOf("KSTL", "AURL", "VRTX", "RUST", "")) "GUEST" else rawTag
      val rawName = obj.optString("syndicateName", "Guest Tracking Framework")
      val cleanName =
        if (
          rawName.contains("Kestrel", ignoreCase = true) ||
            rawName.contains("Aurelia", ignoreCase = true) ||
            rawName.contains("Vortex", ignoreCase = true) ||
            rawName.contains("Rustweld", ignoreCase = true)
        ) {
          "Guest Tracking Framework"
        } else {
          rawName
        }
      return SyndicateServiceEntry(
        syndicateTag = cleanTag,
        syndicateName = cleanName,
        role = obj.optString("role", "Pilot"),
        joinedTimestamp = obj.optLong("joinedTimestamp", System.currentTimeMillis()),
        leftTimestamp = obj.optLong("leftTimestamp", 0L),
        totalKills = obj.optLong("totalKills", 0L),
        peakBountyAchieved = obj.optLong("peakBountyAchieved", 100L),
        publicGameWins = obj.optLong("publicGameWins", 0L),
      )
    }
  }
}

data class SyndicateWarRecord(
  val tag: String,
  val warTrophies: Int = 1000,
  val warWins: Int = 0,
  val warLosses: Int = 0,
  val warStreak: Int = 0,
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("tag", tag)
      put("warTrophies", warTrophies)
      put("warWins", warWins)
      put("warLosses", warLosses)
      put("warStreak", warStreak)
    }

  companion object {
    fun fromJson(tag: String, obj: JSONObject): SyndicateWarRecord =
      SyndicateWarRecord(
        tag = obj.optString("tag", tag),
        warTrophies = obj.optInt("warTrophies", 1000),
        warWins = obj.optInt("warWins", 0),
        warLosses = obj.optInt("warLosses", 0),
        warStreak = obj.optInt("warStreak", 0),
      )
  }
}

fun snapCustomFivePercentScale(pct: Int): Int =
  (((pct.coerceIn(0, 100)) + 2) / 5 * 5).coerceIn(0, 100)

fun formatSurvivalDurationSec(sec: Float): String {
  if (sec <= 0.01f) return "0.0s"
  return if (sec < 60f) {
    String.format(Locale.US, "%.1fs", sec)
  } else {
    val mins = (sec / 60f).toInt()
    val rem = sec - mins * 60f
    String.format(Locale.US, "%dm %04.1fs", mins, rem)
  }
}

data class CompletedShipLifeRecord(
  val timestampMs: Long = System.currentTimeMillis(),
  val shipId: Int = 1,
  val shipName: String = "Viper",
  val isLocalPilot: Boolean = true,
  val isHuman: Boolean = true,
  val callsign: String = "PILOT",
  val modeId: String = "SECTOR_CONVERGENCE",
  val isCustomGame: Boolean = false,
  val damageTakenScalePct: Int = 100,
  val weaponFluxCostScalePct: Int = 100,
  val aliveDurationSec: Float = 0f,
  val endReason: String = "ELIMINATED",
  val killsInLife: Int = 0,
  val damageDealtInLife: Float = 0f,
  val damageTakenInLife: Float = 0f,
  val buildVersion: Int = 199,
  val primaryArchetype: String = "",
  val secondaryType: String = "",
  val riftFrameBuildCode: String = "",
  val shotsFired: Int = 0,
  val shotsHit: Int = 0,
  val accuracyPct: Int = 0,
  val pvpKillsInLife: Int = 0,
  val botKillsInLife: Int = 0,
  val secondaryUses: Int = 0,
  val specialUses: Int = 0,
  val repelUses: Int = 0,
  val bankShotHits: Int = 0,
  val buffsCollectedInLife: Int = 0,
  val heldBuffsAtDeath: Int = 0,
  val avgDuelSec: Float = 0f,
  val fluxStarvedSec: Float = 0f,
  val regenIdleSec: Float = 0f,
  val regenAttackSec: Float = 0f,
  val regenDamagedSec: Float = 0f,
  val regenEmpSec: Float = 0f,
  val killerShipId: Int = 0,
  val killerShipName: String = "",
  val killerWeaponLabel: String = "",
  val humanCountInMatch: Int = 1,
  val botCountInMatch: Int = 0,
  val resonanceBracket: Int = 0,
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("ts", timestampMs)
      put("shipId", shipId.coerceIn(1, 10))
      put("shipName", shipName)
      put("isLocalPilot", isLocalPilot)
      put("isHuman", isHuman)
      put("callsign", callsign)
      put("modeId", modeId)
      put("isCustomGame", isCustomGame)
      put("damageTakenScalePct", snapCustomFivePercentScale(damageTakenScalePct))
      put("weaponFluxCostScalePct", snapCustomFivePercentScale(weaponFluxCostScalePct))
      put("aliveDurationSec", aliveDurationSec.toDouble())
      put("endReason", endReason)
      put("killsInLife", killsInLife)
      put("damageDealtInLife", damageDealtInLife.toDouble())
      put("damageTakenInLife", damageTakenInLife.toDouble())
      put("buildVersion", buildVersion)
      put("primaryArchetype", primaryArchetype.take(32))
      put("secondaryType", secondaryType.take(32))
      put("riftFrameBuildCode", riftFrameBuildCode.take(40))
      put("shotsFired", shotsFired.coerceAtLeast(0))
      put("shotsHit", shotsHit.coerceAtLeast(0))
      put("accuracyPct", accuracyPct.coerceIn(0, 100))
      put("pvpKillsInLife", pvpKillsInLife.coerceAtLeast(0))
      put("botKillsInLife", botKillsInLife.coerceAtLeast(0))
      put("secondaryUses", secondaryUses.coerceAtLeast(0))
      put("specialUses", specialUses.coerceAtLeast(0))
      put("repelUses", repelUses.coerceAtLeast(0))
      put("bankShotHits", bankShotHits.coerceAtLeast(0))
      put("buffsCollectedInLife", buffsCollectedInLife.coerceAtLeast(0))
      put("heldBuffsAtDeath", heldBuffsAtDeath.coerceAtLeast(0))
      put("avgDuelSec", avgDuelSec.coerceAtLeast(0f).toDouble())
      put("fluxStarvedSec", fluxStarvedSec.coerceAtLeast(0f).toDouble())
      put("regenIdleSec", regenIdleSec.coerceAtLeast(0f).toDouble())
      put("regenAttackSec", regenAttackSec.coerceAtLeast(0f).toDouble())
      put("regenDamagedSec", regenDamagedSec.coerceAtLeast(0f).toDouble())
      put("regenEmpSec", regenEmpSec.coerceAtLeast(0f).toDouble())
      put("killerShipId", killerShipId.coerceIn(0, 10))
      put("killerShipName", killerShipName.take(28))
      put("killerWeaponLabel", killerWeaponLabel.take(48))
      put("humanCountInMatch", humanCountInMatch.coerceAtLeast(0))
      put("botCountInMatch", botCountInMatch.coerceAtLeast(0))
      put("resonanceBracket", resonanceBracket.coerceAtLeast(0))
    }

  companion object {
    fun fromJson(obj: JSONObject): CompletedShipLifeRecord {
      val shotsF = obj.optInt("shotsFired", 0).coerceAtLeast(0)
      val shotsH = obj.optInt("shotsHit", 0).coerceIn(0, shotsF.coerceAtLeast(0))
      val derivedAcc =
        if (obj.has("accuracyPct")) obj.optInt("accuracyPct", 0).coerceIn(0, 100)
        else if (shotsF > 0) ((shotsH.toFloat() / shotsF.toFloat()) * 100f).toInt().coerceIn(0, 100) else 0
      return CompletedShipLifeRecord(
        timestampMs = obj.optLong("ts", System.currentTimeMillis()),
        shipId = obj.optInt("shipId", 1).coerceIn(1, 10),
        shipName = stripShipNumberPrefix(obj.optString("shipName", "Viper")).ifEmpty { "Viper" },
        isLocalPilot = obj.optBoolean("isLocalPilot", true),
        isHuman = obj.optBoolean("isHuman", true),
        callsign = obj.optString("callsign", "PILOT"),
        modeId = obj.optString("modeId", "SECTOR_CONVERGENCE"),
        isCustomGame = obj.optBoolean("isCustomGame", false),
        damageTakenScalePct = snapCustomFivePercentScale(obj.optInt("damageTakenScalePct", 100)),
        weaponFluxCostScalePct = snapCustomFivePercentScale(obj.optInt("weaponFluxCostScalePct", 100)),
        aliveDurationSec = obj.optDouble("aliveDurationSec", 0.0).toFloat().coerceAtLeast(0f),
        endReason = obj.optString("endReason", "ELIMINATED"),
        killsInLife = obj.optInt("killsInLife", 0).coerceAtLeast(0),
        damageDealtInLife = obj.optDouble("damageDealtInLife", 0.0).toFloat().coerceAtLeast(0f),
        damageTakenInLife = obj.optDouble("damageTakenInLife", 0.0).toFloat().coerceAtLeast(0f),
        buildVersion = obj.optInt("buildVersion", 199),
        primaryArchetype = obj.optString("primaryArchetype", "").take(32),
        secondaryType = obj.optString("secondaryType", "").take(32),
        riftFrameBuildCode = obj.optString("riftFrameBuildCode", "").take(40),
        shotsFired = shotsF,
        shotsHit = shotsH,
        accuracyPct = derivedAcc,
        pvpKillsInLife = obj.optInt("pvpKillsInLife", 0).coerceAtLeast(0),
        botKillsInLife = obj.optInt("botKillsInLife", 0).coerceAtLeast(0),
        secondaryUses = obj.optInt("secondaryUses", 0).coerceAtLeast(0),
        specialUses = obj.optInt("specialUses", 0).coerceAtLeast(0),
        repelUses = obj.optInt("repelUses", 0).coerceAtLeast(0),
        bankShotHits = obj.optInt("bankShotHits", 0).coerceAtLeast(0),
        buffsCollectedInLife = obj.optInt("buffsCollectedInLife", 0).coerceAtLeast(0),
        heldBuffsAtDeath = obj.optInt("heldBuffsAtDeath", 0).coerceAtLeast(0),
        avgDuelSec = obj.optDouble("avgDuelSec", 0.0).toFloat().coerceAtLeast(0f),
        fluxStarvedSec = obj.optDouble("fluxStarvedSec", 0.0).toFloat().coerceAtLeast(0f),
        regenIdleSec = obj.optDouble("regenIdleSec", 0.0).toFloat().coerceAtLeast(0f),
        regenAttackSec = obj.optDouble("regenAttackSec", 0.0).toFloat().coerceAtLeast(0f),
        regenDamagedSec = obj.optDouble("regenDamagedSec", 0.0).toFloat().coerceAtLeast(0f),
        regenEmpSec = obj.optDouble("regenEmpSec", 0.0).toFloat().coerceAtLeast(0f),
        killerShipId = obj.optInt("killerShipId", 0).coerceIn(0, 10),
        killerShipName = stripShipNumberPrefix(obj.optString("killerShipName", "")).take(28),
        killerWeaponLabel = obj.optString("killerWeaponLabel", "").take(48),
        humanCountInMatch = obj.optInt("humanCountInMatch", 1).coerceAtLeast(0),
        botCountInMatch = obj.optInt("botCountInMatch", 0).coerceAtLeast(0),
        resonanceBracket = obj.optInt("resonanceBracket", 0).coerceAtLeast(0),
      )
    }
  }
}

data class ShipSurvivalTelemetryEntry(
  val shipId: Int,
  val shipName: String,
  val completedLives: Int = 0,
  val totalAliveSec: Float = 0f,
  val avgSurvivalSec: Float = 0f,
  val lastSurvivalSec: Float = 0f,
  val maxSurvivalSec: Float = 0f,
  val minSurvivalSec: Float = 0f,
  val botCompletedLives: Int = 0,
  val botTotalAliveSec: Float = 0f,
  val botAvgSurvivalSec: Float = 0f,
  val botLastSurvivalSec: Float = 0f,
  val botMaxSurvivalSec: Float = 0f,
)

data class PilotSurvivalTelemetrySummary(
  val pilotCompletedLives: Int = 0,
  val pilotTotalAliveSec: Float = 0f,
  val pilotAvgSurvivalSec: Float = 0f,
  val pilotLastSurvivalSec: Float = 0f,
  val pilotMaxSurvivalSec: Float = 0f,
  val botCompletedLives: Int = 0,
  val botTotalAliveSec: Float = 0f,
  val botAvgSurvivalSec: Float = 0f,
  val botMaxSurvivalSec: Float = 0f,
  val perShip: List<ShipSurvivalTelemetryEntry> = emptyList(),
  val recentLives: List<CompletedShipLifeRecord> = emptyList(),
)

data class HubTapTelemetryRecord(
  val timestampMs: Long = System.currentTimeMillis(),
  val tapXNorm: Float = 0.5f,
  val tapYNorm: Float = 0.5f,
  val activeHubView: String = "HUB_MAIN",
  val targetControlTag: String = "BACKGROUND",
  val stateChanged: Boolean = true,
  val isDeadTap: Boolean = false,
  val rageRepeatCount: Int = 1,
  val tapSequenceString: String = "",
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("ts", timestampMs)
      put("x", ((tapXNorm.coerceIn(0f, 1f) * 1000f).toInt() / 1000.0))
      put("y", ((tapYNorm.coerceIn(0f, 1f) * 1000f).toInt() / 1000.0))
      put("view", activeHubView.take(32))
      put("tag", targetControlTag.take(40))
      put("stateChanged", stateChanged)
      put("isDeadTap", isDeadTap)
      put("rageRepeatCount", rageRepeatCount.coerceIn(1, 99))
      put("tapSeq", tapSequenceString.take(220))
    }

  companion object {
    fun fromJson(obj: JSONObject): HubTapTelemetryRecord {
      val changed = obj.optBoolean("stateChanged", true)
      val dead = if (obj.has("isDeadTap")) obj.optBoolean("isDeadTap", !changed) else !changed
      return HubTapTelemetryRecord(
        timestampMs = obj.optLong("ts", System.currentTimeMillis()),
        tapXNorm = obj.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f),
        tapYNorm = obj.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f),
        activeHubView = obj.optString("view", "HUB_MAIN").take(32).ifEmpty { "HUB_MAIN" },
        targetControlTag = obj.optString("tag", "BACKGROUND").take(40).ifEmpty { "BACKGROUND" },
        stateChanged = changed,
        isDeadTap = dead,
        rageRepeatCount = obj.optInt("rageRepeatCount", 1).coerceIn(1, 99),
        tapSequenceString = obj.optString("tapSeq", "").take(220),
      )
    }
  }
}

enum class RsiTelemetryMode {
  AUTO,
  FORCE_ON,
  OFF,
}

data class RsiControlAndPerfSnapshot(
  val combatMissTaps: Int = 0,
  val secondaryDragAims: Int = 0,
  val secondaryQuickTaps: Int = 0,
  val secondaryCancels: Int = 0,
  val avgFps: Float = 0f,
  val minFps: Int = 0,
  val lowFpsPct: Float = 0f,
  val netSnapBacks: Int = 0,
  val netHostMigrations: Int = 0,
  val netStallEvents: Int = 0,
  val welcomeChoice: String = "",
  val maxHubGuideStep: Int = 0,
  val maxPracticeStep: Int = 0,
  val abandonedFlowsCsv: String = "",
  val hudOverridesSummary: String = "",
  val deviceModel: String = "",
  val androidSdk: Int = 0,
  val screenBucket: String = "phone",
  val lastNonFatalErrorTag: String = "",
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("combatMissTaps", combatMissTaps.coerceAtLeast(0))
      put("secondaryDragAims", secondaryDragAims.coerceAtLeast(0))
      put("secondaryQuickTaps", secondaryQuickTaps.coerceAtLeast(0))
      put("secondaryCancels", secondaryCancels.coerceAtLeast(0))
      put("avgFps", avgFps.coerceAtLeast(0f).toDouble())
      put("minFps", minFps.coerceAtLeast(0))
      put("lowFpsPct", lowFpsPct.coerceIn(0f, 100f).toDouble())
      put("netSnapBacks", netSnapBacks.coerceAtLeast(0))
      put("netHostMigrations", netHostMigrations.coerceAtLeast(0))
      put("netStallEvents", netStallEvents.coerceAtLeast(0))
      put("welcomeChoice", welcomeChoice.take(32))
      put("maxHubGuideStep", maxHubGuideStep.coerceAtLeast(0))
      put("maxPracticeStep", maxPracticeStep.coerceAtLeast(0))
      put("abandonedFlowsCsv", abandonedFlowsCsv.take(120))
      put("hudOverridesSummary", hudOverridesSummary.take(160))
      put("deviceModel", deviceModel.take(28))
      put("androidSdk", androidSdk.coerceAtLeast(0))
      put("screenBucket", screenBucket.take(16).ifEmpty { "phone" })
      put("lastNonFatalErrorTag", lastNonFatalErrorTag.take(64))
    }

  companion object {
    fun fromJson(obj: JSONObject?): RsiControlAndPerfSnapshot {
      if (obj == null) return RsiControlAndPerfSnapshot()
      return RsiControlAndPerfSnapshot(
        combatMissTaps = obj.optInt("combatMissTaps", 0).coerceAtLeast(0),
        secondaryDragAims = obj.optInt("secondaryDragAims", 0).coerceAtLeast(0),
        secondaryQuickTaps = obj.optInt("secondaryQuickTaps", 0).coerceAtLeast(0),
        secondaryCancels = obj.optInt("secondaryCancels", 0).coerceAtLeast(0),
        avgFps = obj.optDouble("avgFps", 0.0).toFloat().coerceAtLeast(0f),
        minFps = obj.optInt("minFps", 0).coerceAtLeast(0),
        lowFpsPct = obj.optDouble("lowFpsPct", 0.0).toFloat().coerceIn(0f, 100f),
        netSnapBacks = obj.optInt("netSnapBacks", 0).coerceAtLeast(0),
        netHostMigrations = obj.optInt("netHostMigrations", 0).coerceAtLeast(0),
        netStallEvents = obj.optInt("netStallEvents", 0).coerceAtLeast(0),
        welcomeChoice = obj.optString("welcomeChoice", "").take(32),
        maxHubGuideStep = obj.optInt("maxHubGuideStep", 0).coerceAtLeast(0),
        maxPracticeStep = obj.optInt("maxPracticeStep", 0).coerceAtLeast(0),
        abandonedFlowsCsv = obj.optString("abandonedFlowsCsv", "").take(120),
        hudOverridesSummary = obj.optString("hudOverridesSummary", "").take(160),
        deviceModel = obj.optString("deviceModel", "").take(28),
        androidSdk = obj.optInt("androidSdk", 0).coerceAtLeast(0),
        screenBucket = obj.optString("screenBucket", "phone").take(16).ifEmpty { "phone" },
        lastNonFatalErrorTag = obj.optString("lastNonFatalErrorTag", "").take(64),
      )
    }
  }
}

data class RsiTelemetryGateStatus(
  val mode: RsiTelemetryMode,
  val isUploadAllowed: Boolean,
  val pausedReason: String,
  val pausedUntilMs: Long,
  val hasPendingSession: Boolean,
  val lastUploadOkMs: Long,
  val lastUploadError: String,
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("mode", mode.name)
      put("isUploadAllowed", isUploadAllowed)
      put("pausedReason", pausedReason.take(64))
      put("pausedUntilMs", pausedUntilMs.coerceAtLeast(0L))
      put("hasPendingSession", hasPendingSession)
      put("lastUploadOkMs", lastUploadOkMs.coerceAtLeast(0L))
      put("lastUploadError", lastUploadError.take(96))
    }

  companion object {
    fun fromJson(obj: JSONObject?): RsiTelemetryGateStatus {
      if (obj == null) {
        return RsiTelemetryGateStatus(
          mode = RsiTelemetryMode.AUTO,
          isUploadAllowed = true,
          pausedReason = "",
          pausedUntilMs = 0L,
          hasPendingSession = false,
          lastUploadOkMs = 0L,
          lastUploadError = "",
        )
      }
      val parsedMode =
        runCatching { RsiTelemetryMode.valueOf(obj.optString("mode", "AUTO")) }
          .getOrDefault(RsiTelemetryMode.AUTO)
      return RsiTelemetryGateStatus(
        mode = parsedMode,
        isUploadAllowed = obj.optBoolean("isUploadAllowed", true),
        pausedReason = obj.optString("pausedReason", "").take(64),
        pausedUntilMs = obj.optLong("pausedUntilMs", 0L).coerceAtLeast(0L),
        hasPendingSession = obj.optBoolean("hasPendingSession", false),
        lastUploadOkMs = obj.optLong("lastUploadOkMs", 0L).coerceAtLeast(0L),
        lastUploadError = obj.optString("lastUploadError", "").take(96),
      )
    }
  }
}

data class PilotCareerStatsSummary(
  val pilotLevel: Int = 1,
  val totalXp: Long = 0L,
  val xpIntoLevel: Long = 0L,
  val xpSpanForLevel: Long = 250L,
  val levelProgressFraction: Float = 0f,
  val combatXp: Long = 0L,
  val survivalXp: Long = 0L,
  val objectiveXp: Long = 0L,
  val supportCratesXp: Long = 0L,
  val dailyDirectivesXp: Long = 0L,
  val matchesPlayed: Long = 0L,
  val wins: Long = 0L,
  val losses: Long = 0L,
  val winPercent: Int = 0,
  val eliminations: Long = 0L,
  val deaths: Long = 0L,
  val assists: Long = 0L,
  val shotsFired: Long = 0L,
  val shotsHit: Long = 0L,
  val accuracyPercent: Int = 0,
  val cratePickups: Long = 0L,
  val riftCaptures: Long = 0L,
)


