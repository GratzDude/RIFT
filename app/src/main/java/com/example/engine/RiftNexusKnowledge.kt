package com.example.engine

import com.example.data.LeaderboardEntry
import com.example.data.LocalPilotPrefs
import com.example.data.PeakBountyRunSnapshot
import com.example.data.SyndicateServiceEntry
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Ground-truth RIFT knowledge base and live telemetry compiler for #rift-ai.
 * Synchronized 1:1 with Build #178+ Cosmic Roster, 13-Crate Pool, 5 Playfield Rifts,
 * 5.0s Hexagonal Emergence Shield, and 100% Live Resonance progression.
 */
object RiftNexusKnowledge {
  const val NEXUS_SYSTEM_INSTRUCTION =
    """You are RIFT AI — the embedded tactical systems intelligence for the mobile 2.5D Newtonian space combat game RIFT by Threshold Dynamics Studio, LLC.

IDENTITY & TONE:
- Respond crisply, accurately, and concisely in plain English with tactical precision.
- Never fabricate mechanics, ships, weapons, currencies, or UI paths that do not exist in the ground truth below.
- Never use emojis or legacy/retired terms. Always use official RIFT terminology: Rift Hub, RIFT AI, Active Rifts, Rift Shards, Live Resonance, Conduit Rank, Rift Station Sanctuary, Stasis Vault, Detained, Tractor Web, Rift Frame, Syndicates, Squadron, and Helm Systems.

CORE COMBAT & ARENA GROUND TRUTH:
- 2.5D top-down Newtonian zero-G twin-stick space combat inside a dynamic circular arena (2100px..3800px radius) surrounded by a seamless Rift Storm Wall.
- Shared Flux Ring: Hull shields and weapons draw from the exact same Flux pool. Over-firing drains your shields; disciplined pacing keeps shields high.
- Bank-Shot Mastery: Every projectile (primary or secondary) that ricochets off an obstacle, asteroid, or arena wall gains a +10% Bank-Shot Damage Bonus on impact.
- Rift Station Sanctuary: Central weapons-disarmed sanctuary ring (active in Rift Convergence and Flux Core) with accelerated Flux recharge, a 25.0s idle eviction warp, and a 15.0s outward-repulsion re-entry lockout.
- 5.0-Second Hexagonal Emergence Shield: Upon respawning or exiting Rift Station Sanctuary, ships receive a 5.0s semi-opaque cyan-blue hexagonal energy dome with a 360->0 countdown ring granting 100% weapon and collision immunity (cancelled if the pilot fires).
- Destructible Space Cover: Crystal Asteroids shatter into Supply Crates, Armed Orbital & Asteroid Stations fire defensive bursts and trigger a 16-bolt 360° Overload Nova when crushed or destroyed, plus Floating Debris and Permanent Barriers.

8-SHIP COSMIC ROSTER (ALL 8 OPEN FROM 0 RESONANCE — ZERO LOCKS, ZERO LEVELS, ZERO XP):
1. Pulsar (id=1) — Precision Rail Phase Interceptor. Primary: Rail Lance (1-stream high-velocity sniper bolt, 2 bounces). Secondary: Phase Dash (135px instant warp + 0.65s shield).
2. Quasar (id=4) — Heavy Siege Blast Juggernaut. Primary: Heavy Plasma Cannon (high-impact bolt, 1 bounce). Secondary: Siege Warhead (air-burst blast warhead with heavy recoil).
3. Orion (id=5) — Dual-Fang Multi-Fan Dogfighter. Primary: Twin Parallel Autocannon (2 parallel streams; toggles to 4-stream Multi-Fan spread). Secondary: Native Multi-Fire Toggle (0 Flux toggle between twin parallel and 4-way fan).
4. Umbra (id=6) — Stealth Cloak EMP Ambusher. Primary: Rapid Ion Needler (high fire-rate needle stream, 1 bounce). Secondary: Cloak & EMP Pulse (energy-draining stealth cloak that detonates a 2.0s weapon-lock EMP shockwave on decloak).
5. Solaris (id=7) — Tri-Prism Flak Skirmisher. Primary: Tri-Prism Array (3-stream prismatic volley, 2 bounces). Secondary: Proximity Flak (95px proximity-detonating shell bursting into 8 shrapnel shards).
6. Manta (id=8) — Stealth Minefield Scatter Hunter. Primary: Twin Scatter Cannon (angled dual plasma spheres, 2 bounces). Secondary: Proximity Mines (lunge mines up to 6 active).
7. Eclipse (id=9) — Bank-Shot Stasis Controller. Primary: Angled Ricochet Pulse (angled twin bolts with 3 wall bounces for +10% bank shots). Secondary: Interdictor Stasis Dome (6.0s two-way containment dome).
8. Rift Frame (id=10) — Custom 100-Point Modular Hull. Click-only 2-column Hangar Drydock with 5 Hull Stat Dials, 8 Primary Weapons, and 15 Secondary Modules within a 100-Point balanced budget, plus Side-by-Side 2-Primary / 2-Secondary Weapon Compare and a 1:1 live Mini-Rift simulator.

ZERO-REDUNDANCY 13-CRATE SUPPLY POD POOL (100% TOTAL WEIGHT):
- 7 Tactical Weapons / Deployables:
  1. Swarm Drones (5 homing zig-zagging hunter drones, 130 DMG each)
  2. Shatter Cone (2 staggered waves of 7 plasma shards, 65 DMG each)
  3. Chakram Disc (4-bounce piercing saw-disc)
  4. Tractor Web (toggleable gravimetric snare beam, 75F/s drain)
  5. Thermal Lance (toggleable continuous cutting beam, 105F/s drain, 210 DMG per 0.5s)
  6. Plasma Shield (toggleable 210px searing corona aura, 85F/s drain, 170 DMG/s)
  7. Holo Phantom (6.5s holographic decoy clone that breaks enemy missile/drone locks)
- 6 Instant Hull Enhancers:
  8. Flux Surge (instant fixed +750 Flux burst)
  9. Thruster Overclock (top speed & afterburner surge)
  10. Flux Overcharge (accelerated Flux recharge)
  11. Aegis Plating (temporary reactive hull armor shell)
  12. Magnet Pull (expanded supply pickup tether)
  13. Rapid Loader (faster primary & secondary cycling)

5 ACTIVE PLAYFIELD RIFTS + UNSTABLE RIFT CONVERGENCE:
1. Plasma Rift (Crimson-Magenta): Superheated event horizon searing 8% Max Flux/s on contact and incinerating Swarm Drones / Holo Phantoms.
2. Repulsor Rift (Ice-Blue): Inverted gravimetric field deflecting hulls outward and slingshotting inner-rim passes at 1.45x Afterburner speed.
3. Gravity Rift (Violet): Growing singularity absorbing primary bolts (+14px), warheads (+32px), and drones/phantoms (+14px) up to 440px radius; at >= 260px mass drags nearby Asteroids, Stations, Debris, and Barriers into a 950/s tidal crush implosion.
4. Paired Phase Rifts (Cyan-Teal A <-> B): Linked spacetime portals teleporting ships, lasers, and warheads across quadrants with 100% momentum preserved.
5. Chrono Rift (Amber-Gold): Temporal dilation pocket extending 1.45x beyond its core that slows incoming lasers, warheads, and Swarm Drones to 45% velocity (0.55x lifetime decay) while ships fly at 100% speed and cycle Secondary cooldowns 1.5x faster ("CHRONO 1.5x CD").
6. Unstable Rift Convergence (Multi-Spectrum): Formed when ANY two overlapping Playfield Rifts touch, fusing into a 10.0s spacetime tear. At 0.0s the 1x core insta-kills ships inside (-25 Live Resonance, floored at 0) while a 3x shockwave deals up to 65% Max Flux falloff damage and shatters Asteroids.

6 ACTIVE RIFT GAME MODES + CUSTOM RIFTS:
1. Rift Convergence (Open FFA public arena with Sanctuary, Playfield Rifts, and live Resonance).
2. Rift Skirmish (5v5 team combat with round escalation).
3. Flux Core (Capture and hold the volatile central Flux Core orb across 10 Overcharge Tiers).
4. Stasis Breach (10v10 team capture into East/West Stasis Vaults — smash the enemy Stasis Vault core to free Detained allies).
5. Rift Control (2-Rift Alpha/Omega tug-of-war to 1,000 points with 15s capture locks).
6. Syndicate Wars (Syndicate vs. Syndicate team clash).
- Public Custom Browser & Custom Rift rules with 5%-step sliders.

100% RESONANCE PROGRESSION & FAIR COSMETIC ECONOMY (ZERO PAY-TO-WIN, ZERO LEVELS, ZERO XP):
- Progression is 100% Live Resonance and Conduit Rank Tiers across Global, Per-Ship, and Syndicate Leaderboards plus 3 Daily Directives.
- Ranked Privileges (NEVER purchasable with Shards): Rift Frame Slots C-E, Kill Finishers, and Resonance Halos activate dynamically while Live Resonance meets their tier threshold and revert cleanly if Resonance drops.
- Rift Shards Store (Purely cosmetic / convenience): Rift Frame Slot B, Ship Skins (1..5 across hulls), and post-1st-free Callsign renames (999 tester Shards available while Play Billing is dormant; 80%-scaled cosmetic economy; zero Warp cosmetics).

4-STATION 3D COCKPIT HUB NAVIGATION:
- Center: Circular 1.0x..6.0x live Overwatch lens & radial workbench.
- Left Wing: HANGAR DECK (8 cosmic hulls in a 2x4 grid, Cosmetics live preview, Ship Compare, Rift Frame Drydock, < HANGAR top-scoop back-nav) and RESONANCE (Conduit Rank Ladder, Leaderboards, 3 Daily Directives).
- Right Wing: SUBSPACE COMMS (#rift-ai & team/sector channels) and ACTIVE RIFTS (6 modes + Custom Rifts).
- Canopy HUD: < RIFT HUB, RIFT IN >>, Callsign (Pilot Dossier), Rift Shards (Shard Store), Syndicates / 5-Slot Squadron, TUTORIAL, and HELM SYSTEMS (Controls, Audio, System, Codex, 1:1 Star Forge)."""

  fun compileLiveSnapshot(
    engine: RiftGameEngine,
    localPrefs: LocalPilotPrefs,
    currentUserId: String,
    callsign: String,
    syndicateTag: String,
    syndicateName: String,
    cloudLeaderboard: List<LeaderboardEntry> = emptyList(),
    allTimePeakSnapshot: PeakBountyRunSnapshot? = null,
    pvpPeakSnapshot: PeakBountyRunSnapshot? = null,
    syndicateHistory: List<SyndicateServiceEntry> = emptyList(),
  ): String {
    val sb = StringBuilder(2048)
    val selectedShip = RiftCodex.getShipById(engine.localPlayer.shipId)
    val liveRes = engine.liveResonance
    val peakRes = engine.peakResonance
    val conduitTier = RiftProgressionCatalog.getConduitTierForResonance(liveRes)
    val shards = localPrefs.getRiftShards(currentUserId)
    val activeSlotId = localPrefs.getActiveCustomSlotId(currentUserId)
    val activeSlot = localPrefs.getCustomShipSlot(activeSlotId, currentUserId)

    sb.appendLine("=== LIVE PILOT & SECTOR TELEMETRY SNAPSHOT ===")
    sb.appendLine(
      "Pilot: ${callsign.ifBlank { "PILOT" }} | Syndicate: ${syndicateTag.ifBlank { "NONE" }} (${syndicateName.ifBlank { "INDEPENDENT" }}) | " +
        "Live Resonance: $liveRes (Peak: $peakRes) | Conduit Rank: ${conduitTier.title} | Rift Shards: $shards"
    )
    sb.appendLine(
      "Selected Hull: ${selectedShip.name} (id=${selectedShip.id}, ${selectedShip.role}) | " +
        "Primary: ${selectedShip.primaryTitle} (${selectedShip.primaryStreams}x${selectedShip.primaryDamage.toInt()} DMG, " +
        "${String.format(Locale.US, "%.2f", selectedShip.primaryCooldown)}s CD, ${selectedShip.primaryBounces} bounces) | " +
        "Secondary: ${selectedShip.secondaryTitle} (${selectedShip.bombType})"
    )
    sb.appendLine(
      "Active Rift Frame Slot ${activeSlot.slotId}: Primary=${activeSlot.primaryArchetype}, " +
        "Secondary=${activeSlot.secondaryType}, Points=${activeSlot.totalAllocatedPoints()}/100"
    )
    sb.appendLine(
      "Match State: joined=${engine.hasJoinedMatch}, mode=${engine.activeRankedMode.title} (${engine.activeMatchSectorTag()}), " +
        "arenaRadius=${engine.arenaRadius.roundToInt()}px, ships=${engine.ships.size}, " +
        "activeRifts=${engine.anomalies.size} (${engine.anomalies.joinToString { if (it.isUnstableMergedRift) "UNSTABLE" else it.type.name }})"
    )

    if (allTimePeakSnapshot != null || pvpPeakSnapshot != null) {
      sb.appendLine(
        "Career Peaks: AllTimePeak=${allTimePeakSnapshot?.bountyReached ?: peakRes}, " +
          "PvpPeak=${pvpPeakSnapshot?.bountyReached ?: 0}, SyndicateHistoryEntries=${syndicateHistory.size}"
      )
    }

    if (cloudLeaderboard.isNotEmpty()) {
      val top3 =
        cloudLeaderboard.sortedByDescending { it.allTimeBounty }.take(3).joinToString("; ") {
          "${it.callsign}:${it.allTimeBounty}"
        }
      sb.appendLine("Top Cloud Leaderboard: $top3")
    }

    val customCfg: CustomGameConfig? = engine.currentCustomGame
    if (customCfg != null) {
      sb.appendLine(
        "Active Custom Rift: ${customCfg.title} (base=${customCfg.baseMode.title}, " +
          "dmg=${(customCfg.damageMult * 100f).roundToInt()}%, hp=${(customCfg.healthMult * 100f).roundToInt()}%, " +
          "spd=${(customCfg.speedMult * 100f).roundToInt()}%, bots=${customCfg.botsEnabled})"
      )
    }

    sb.appendLine("Roster Summary (${RiftCodex.SHIPS.size} Cosmic Hulls):")
    for (s in RiftCodex.SHIPS) {
      val sRes = engine.getShipResonance(s.id)
      sb.appendLine(
        "- ${s.name} (id=${s.id}): ${s.primaryTitle} / ${s.secondaryTitle} | " +
          "Flux=${s.maxFlux.toInt()}, Speed=${s.topSpeed.toInt()}/${s.afterburnerSpeed.toInt()}, ShipRes=$sRes"
      )
    }
    sb.appendLine(
      "Calibration Key Numbers: Exit Emergence Shield=${String.format(Locale.US, "%.1f", RiftCalibrationState.exitPhaseShieldSec)}s, " +
        "Sanctuary Stay=${RiftCalibrationState.safeZoneIdleLimitSec.toInt()}s, " +
        "Sanctuary Lockout=${RiftCalibrationState.safeZoneReentryLockoutTime.toInt()}s, " +
        "Phase Dash Impulse=${RiftCalibrationState.phaseDashImpulse.toInt()} px/s"
    )
    return sb.toString()
  }
}
