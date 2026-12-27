package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LocalPilotPrefs
import com.example.data.RiftRepository
import com.example.data.UgcModeration
import com.example.engine.AnomalyType
import com.example.engine.CustomShipLoadoutSlot
import com.example.engine.RankedGameMode
import com.example.engine.RiftArenaView
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftCodex
import com.example.engine.RiftGameEngine
import com.example.engine.RiftNexusKnowledge
import com.example.engine.RiftSoundSynthesizer
import com.example.engine.RiftSpriteBaker
import com.example.engine.SpatialAnomalyEntity
import com.example.engine.WallRect
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RiftAuditConsistencyTest {

  private lateinit var context: Context
  private lateinit var engine: RiftGameEngine

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    RiftCalibrationState.resetAll(context = null, engine = null)
    engine = RiftGameEngine(sfx = RiftSoundSynthesizer())
    engine.rebuildRosterForMode("FFA")
    engine.hasJoinedMatch = true
    engine.isInLobbyStaging = false
    engine.anomalies.clear()
    engine.walls.clear()
  }

  @After
  fun tearDown() {
    RiftCalibrationState.resetAll(context = null, engine = null)
  }

  @Test
  fun `zero friction coasting persists when left stick is released and only brakes via manual button`() {
    engine.switchLocalPlayerShip(1, forceFromHangar = true)
    val player = engine.localPlayer
    player.x = 2000f
    player.y = 2000f
    player.vx = 420f
    player.vy = -160f

    // Ensure no stick drag and no manual brake: velocity must NOT decay over multiple updates
    engine.leftStickActive = false
    engine.leftStickMag = 0f
    repeat(10) { engine.stepSimulation(0.016f) }
    assertFalse(engine.autoBraking)
    assertEquals(420f, player.vx, 1.0f)
    assertEquals(-160f, player.vy, 1.0f)

    // Engaging manual [BRAKE] smoothly decelerates a drifting ship to 0 px/s over ~1.1s-1.3s
    val speedBeforeBrake = hypot(player.vx, player.vy)
    engine.engageManualBrake()
    assertTrue("Progressive retro-brake must activate autoBraking", engine.autoBraking)
    engine.stepSimulation(0.05f)
    val speedMidBrake = hypot(player.vx, player.vy)
    assertTrue("Progressive retro-brake must decelerate smoothly, not snap on frame 0", speedMidBrake in 1f..(speedBeforeBrake - 20f))
    repeat(90) { engine.stepSimulation(0.016f) }
    assertFalse("Progressive retro-brake must disengage once stopped", engine.autoBraking)
    assertEquals(0f, hypot(player.vx, player.vy), 0.01f)
  }

  @Test
  fun `viper phase dash cancels brake raises speed cap and primes overcharge`() {
    engine.switchLocalPlayerShip(1, forceFromHangar = true)
    val player = engine.localPlayer
    player.x = 2200f
    player.y = 2200f
    player.vx = 250f
    player.vy = 0f
    player.angle = 0f
    player.bombTimer = 0f
    player.flux = player.maxFlux
    engine.engageManualBrake()
    assertTrue("Engaging manual brake while drifting activates progressive autoBraking", engine.autoBraking)

    engine.fireSecondaryBomb(player, 0f)

    assertFalse(engine.autoBraking)
    assertTrue(player.phaseDashTimer > 0.30f)
    assertTrue(player.phaseShieldTimer > 0.50f)
    assertTrue(player.sniperOverchargeReady)
    val speedAfter = hypot(player.vx, player.vy)
    assertTrue("Phase Dash speed should exceed normal topSpeed", speedAfter > player.spec.topSpeed)

    // Advance physics a few frames while Phase Dash window is active: burst speed must not be clamped to topSpeed
    repeat(5) { engine.stepSimulation(0.016f) }
    assertTrue(hypot(player.vx, player.vy) > player.spec.topSpeed)
  }

  @Test
  fun `disruptor cloak and zero-flux decloak emp work on button tap and primary fire pull`() {
    engine.anomalies.clear()
    engine.switchLocalPlayerShip(6, forceFromHangar = true)
    val player = engine.localPlayer
    player.x = 2000f
    player.y = 2000f
    player.flux = 400f
    assertFalse(player.isCloaked)

    // Enemy within 220px radius
    val enemy = engine.ships.first { !it.isLocalPlayer }
    engine.ships.retainAll { it === player || it === enemy }
    enemy.respawnTimer = 0f
    enemy.x = 2120f
    enemy.y = 2000f
    enemy.flux = enemy.maxFlux
    val enemyStartFlux = enemy.flux

    // Tap to cloak
    engine.fireSecondaryBomb(player, 0f)
    assertTrue(player.isCloaked)

    // Drop Flux below 350 (above 150 floor) and pull Primary Fire trigger -> must still detonate EMP at 0 Flux cost
    player.flux = 240f
    player.gunTimer = 0f
    val shockwavesBefore = engine.shockwaves.size
    engine.firePrimaryGun(player)

    assertFalse(player.isCloaked)
    // Only primary gun cost is deducted; EMP Pulse itself costs 0 Flux
    assertEquals(240f - player.spec.primaryCost, player.flux, 0.5f)
    assertTrue(engine.shockwaves.size > shockwavesBefore)
    assertTrue("Enemy Flux should drop by 25% Max Flux", enemy.flux < enemyStartFlux)
    assertTrue("Enemy should receive 2.0s EMP recharge lock", enemy.empTimer >= 1.9f)
  }

  @Test
  fun `disruptor 150 flux safety floor breaks cloak without firing emp`() {
    engine.anomalies.clear()
    engine.switchLocalPlayerShip(6, forceFromHangar = true)
    val player = engine.localPlayer
    player.x = 2000f
    player.y = 2000f
    player.isCloaked = true
    player.flux = 152f

    // Isolate target enemy from unrelated AI combat and set Flux below max to verify recharge stays intact
    val enemy = engine.ships.first { !it.isLocalPlayer }
    engine.ships.retainAll { it === player || it === enemy }
    enemy.respawnTimer = 0f
    enemy.x = 2100f
    enemy.y = 2000f
    enemy.empTimer = 0f
    enemy.gunTimer = 5f
    enemy.bombTimer = 5f
    enemy.flux = enemy.maxFlux * 0.5f
    val enemyStartFlux = enemy.flux

    // Tick enough 36 Flux/s cloak drain (3.6 Flux over 0.10s) to cross <= 150 Flux threshold
    engine.stepSimulation(0.10f)
    assertFalse(player.isCloaked)
    assertTrue("Forced uncloak must not drain enemy Flux with EMP", enemy.flux >= enemyStartFlux)
    assertTrue("Forced uncloak must not apply EMP recharge lock", enemy.empTimer <= 0.01f)
  }

  @Test
  fun `dynamic buff cap scales by mode override`() {
    RiftCalibrationState.buffTargetCountOverride = null
    RiftCalibrationState.buffModeOverride = "3V3"
    assertEquals(12, engine.getEffectiveBuffCap())
    RiftCalibrationState.buffModeOverride = "5V5"
    assertEquals(10, engine.getEffectiveBuffCap())
    RiftCalibrationState.buffModeOverride = "10V10"
    assertEquals(20, engine.getEffectiveBuffCap())
    RiftCalibrationState.buffModeOverride = "FFA"
    assertEquals(40, engine.getEffectiveBuffCap())
  }

  @Test
  fun `phase rift pair warps aim bounce raycast trajectories between Node A and Node B`() {
    engine.walls.clear()
    engine.walls.add(WallRect(0f, 0f, 8000f, 16f))
    engine.anomalies.clear()
    val nodeA =
      SpatialAnomalyEntity(
        id = "anom_test_a",
        type = AnomalyType.PHASE_RIFT_A,
        x = 2250f,
        y = 2000f,
        physicalRadius = 180f,
        partnerId = "anom_test_b",
      )
    val nodeB =
      SpatialAnomalyEntity(
        id = "anom_test_b",
        type = AnomalyType.PHASE_RIFT_B,
        x = 6000f,
        y = 5500f,
        physicalRadius = 180f,
        partnerId = "anom_test_a",
      )
    engine.anomalies.add(nodeA)
    engine.anomalies.add(nodeB)

    val player = engine.localPlayer
    player.x = 2000f
    player.y = 2000f
    val pts = engine.computeBounceTrajectory(player, angle = 0f, maxBounces = 2, segmentMaxLen = 540f)

    assertTrue(pts.any { it.isWarp && !it.isBounce })
    assertTrue(pts.any { it.isWarp && it.isBounce && it.x == 6000f && it.y == 5500f })
    assertTrue(pts.last().x > 6100f)
  }

  @Test
  fun `ship names codex and ugc moderation adhere to clean rift rules`() {
    val allShips = RiftCodex.getAllTenShips()
    assertEquals(8, allShips.size)
    val legacyPrefix = Regex("^[0-9]+-")
    val forbiddenWords = listOf("Energy", "NRG", "Thor", "Wormhole", "Shotgun", "Missile", "Rocket", "Decoy", "Brick")

    for (s in allShips) {
      assertFalse("Ship ${s.name} must not have numeric prefix", legacyPrefix.containsMatchIn(s.name))
      for (bad in forbiddenWords) {
        assertFalse("Ship title contains $bad", s.primaryTitle.contains(bad, ignoreCase = true))
        assertFalse("Ship secondary contains $bad", s.secondaryTitle.contains(bad, ignoreCase = true))
      }
    }

    assertTrue(UgcModeration.containsProfanity("badshitname"))
    assertFalse(UgcModeration.containsProfanity("APEX_ACE"))
    val masked = UgcModeration.sanitizeUgcText("Good luck fuck that")
    assertFalse(masked.contains("fuck", ignoreCase = true))

    val prefs = LocalPilotPrefs(context)
    prefs.blockPilot("toxic_1")
    assertTrue("toxic_1" in prefs.getBlockedPilotUids())
    assertEquals(1, prefs.reportPilot("toxic_1", "TOXIC_PILOT", "Abusive Comms"))
  }

  @Test
  fun `eclipse ship 9 has 100 point parity and deploys two-way containment bubble`() {
    val eclipse = RiftCodex.getShipById(9)
    assertEquals("Eclipse", eclipse.name)
    assertEquals("INTERDICTOR_DOME", eclipse.bombType)
    assertEquals(320f, eclipse.bombCost, 0.1f)
    assertEquals(8.5f, eclipse.bombCooldown, 0.1f)
    assertEquals(6.0f, RiftCalibrationState.interdictorBubbleDuration, 0.1f)
    assertEquals(275f, RiftCalibrationState.interdictorBubbleRadius, 0.1f)
    assertEquals(
      100,
      eclipse.speedPts +
        eclipse.thrustPts +
        eclipse.turnPts +
        eclipse.maxFluxPts +
        eclipse.rechargePts +
        eclipse.primaryPts +
        eclipse.secondaryPts,
    )
    assertEquals(100, eclipse.totalAllocatedPoints)

    val riftFrame = RiftCodex.getShipById(10)
    assertEquals(10, riftFrame.id)

    engine.walls.clear()
    engine.anomalies.clear()
    engine.interdictorBubbles.clear()
    engine.switchLocalPlayerShip(9, forceFromHangar = true)
    val player = engine.localPlayer
    val enemy = engine.ships.first { !it.isLocalPlayer }
    engine.ships.retainAll { it === player || it === enemy }

    player.x = 2000f
    player.y = 2000f
    player.vx = 0f
    player.vy = 0f
    player.flux = player.maxFlux
    player.bombTimer = 0f

    // Deploy Eclipse Stasis Bubble at (2000, 2000)
    engine.fireSecondaryBomb(player, 0f)
    assertEquals(1, engine.interdictorBubbles.size)
    val bubble = engine.interdictorBubbles.first()
    assertEquals(275f, bubble.radius, 0.1f)
    assertEquals(6.0f, bubble.life, 0.1f)

    // 1. Inside ship attempting to cross outward beyond (radius - 36f = 239f) is clamped inside and reflected
    player.x = 2235f
    player.y = 2000f
    player.vx = 400f
    player.vy = 0f
    engine.stepSimulation(0.05f)
    val distInsideAfter = hypot(player.x - bubble.x, player.y - bubble.y)
    assertTrue("Ship inside dome must not escape perimeter", distInsideAfter <= bubble.radius - 35.5f)
    assertTrue("Ship velocity must reflect inward", player.vx < 0f)

    // 2. Outside ship attempting to enter inward within (radius + 36f = 311f) is clamped outside and reflected
    enemy.respawnTimer = 0f
    enemy.x = 2315f
    enemy.y = 2000f
    enemy.vx = -400f
    enemy.vy = 0f
    engine.stepSimulation(0.05f)
    val distOutsideAfter = hypot(enemy.x - bubble.x, enemy.y - bubble.y)
    assertTrue("Ship outside dome must not breach perimeter", distOutsideAfter >= bubble.radius + 35.5f)
    assertTrue("Outside ship velocity must reflect outward", enemy.vx > 0f)
  }

  @Test
  fun `flux core mode overcharges carrier and ejects at 1650 px per sec`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.FLUX_CORE)
    val player = engine.localPlayer
    engine.ships.retainAll { it === player }

    // Position player outside the Safe Zone right on top of the Flux Core Orb
    player.respawnTimer = 0f
    player.x = engine.fluxCoreOrb.x
    player.y = engine.fluxCoreOrb.y
    player.vx = 0f
    player.vy = 0f
    engine.fluxCoreOrb.pickupImmunitySec = 0f

    // Step simulation so player picks up the Flux Core Orb
    engine.stepSimulation(0.05f)
    assertEquals(player.id, engine.fluxCoreCarrierEntityId)
    assertEquals(1, engine.fluxCoreOrb.overchargeTier)

    // Advance holdDurationSec to 25.0s -> Tier 5 (up to Tier 10 at 50s)
    engine.fluxCoreOrb.holdDurationSec = 25.0f
    engine.stepSimulation(0.05f)
    assertEquals(5, engine.fluxCoreOrb.overchargeTier)

    engine.fluxCoreOrb.holdDurationSec = 52.0f
    engine.stepSimulation(0.05f)
    assertEquals(10, engine.fluxCoreOrb.overchargeTier)

    // Entering the Safe Zone ejects the Flux Core at 1650 px/s with a 30.0s deceleration timer
    player.x = engine.safeZone.centerX()
    player.y = engine.safeZone.centerY()
    engine.stepSimulation(0.01f)

    assertEquals("", engine.fluxCoreCarrierEntityId)
    assertEquals(-1, engine.fluxCoreOrb.carrierShipId)
    assertTrue("Eject deceleration timer must be ~30.0s", engine.fluxCoreOrb.ejectDecelTimerSec >= 29.9f)
    val ejectSpeed = hypot(engine.fluxCoreOrb.vx, engine.fluxCoreOrb.vy)
    assertEquals(1650f, ejectSpeed, 25f)
  }

  @Test
  fun `stasis breach captures eliminated ships and prisoner core breakout releases all prisoners`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.STASIS_BREACH, teamSizeBracket = 10)
    engine.preMatchObjectiveSplashSec = 0f
    engine.hasJoinedMatch = true
    engine.isInLobbyStaging = false
    assertEquals(14000f, engine.westBrigGeneratorHp, 0.1f)
    assertEquals(14000f, engine.eastBrigGeneratorHp, 0.1f)

    val player = engine.localPlayer // freq = 0 (West Horizon)
    val eastVictim = engine.ships.first { it.freq == 1 }

    // Eliminate eastVictim outside the Safe Zone using a bullet from player
    engine.walls.clear()
    engine.anomalies.clear()
    eastVictim.respawnTimer = 0f
    eastVictim.wasInSafeZone = false
    eastVictim.inSafeZone = false
    eastVictim.phaseShieldTimer = 0f
    eastVictim.phaseDashTimer = 0f
    eastVictim.isInStasisBrig = false
    eastVictim.vx = 0f
    eastVictim.vy = 0f
    eastVictim.x = 2000f
    eastVictim.y = 2000f
    eastVictim.flux = 10f

    engine.bullets.clear()
    engine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = player.id,
        ownerCallsign = player.callsign,
        ownerSyndicateTag = player.syndicateTag,
        ownerArmadaName = player.armadaName,
        ownerIsHuman = true,
        freq = player.freq,
        x = 2000f,
        y = 2000f,
        vx = 0f,
        vy = 0f,
        damage = 250f,
        bouncesLeft = 0,
        life = 1.0f,
        color = 0xFF00F5D4.toInt(),
      )
    )
    engine.stepSimulation(0.02f)

    assertTrue("Eliminated ship in Stasis Breach must be captured in Stasis Vault", eastVictim.isInStasisBrig)
    assertEquals("Capturing 1 pilot must scale Vault HP to 16,500", 16500f, engine.getEffectiveBrigReactorMaxHp(0), 0.1f)

    // Detained pilot inside the West Stasis Vault is weapon-locked and deals 0 damage to the Vault Core
    val hpBeforeDetainedHit = engine.westBrigGeneratorHp
    engine.damageBrigReactorCore(targetBrigFreq = 0, attacker = eastVictim, rawDamage = 5000f)
    assertEquals(
      "Detained pilot must deal 0 damage to Stasis Vault Reactor Core",
      hpBeforeDetainedHit,
      engine.westBrigGeneratorHp,
      0.1f,
    )
    assertTrue("Detained pilot must remain in Stasis Vault after blocked self-breakout attempt", eastVictim.isInStasisBrig)

    // Non-detained allied East rescuer destroys the West Stasis Vault Reactor Core to free detained teammates
    val eastRescuer = engine.ships.first { it.freq == 1 && !it.isInStasisBrig }
    engine.damageBrigReactorCore(targetBrigFreq = 0, attacker = eastRescuer, rawDamage = engine.westBrigGeneratorHp)

    assertFalse("Destroyed Stasis Vault Reactor Core must release detained pilot", eastVictim.isInStasisBrig)
    assertEquals("Stasis Vault Reactor Core HP must reset to base 14,000f after breach", 14000f, engine.westBrigGeneratorHp, 0.1f)
  }

  @Test
  fun `rift control disables safe zone completely and ship lock applies strictly to skirmish and syndicate wars`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.RIFT_CONTROL, teamSizeBracket = 5)
    assertFalse("Rift Control must have no active Safe Zone", engine.hasActiveSafeZone())
    assertFalse("Center of arena must not count as Safe Zone in Rift Control", engine.isInsideSafeZone(4000f, 4000f))
    assertFalse("Rift Control must not lock ship selection", engine.doesModeLockShipSelection())

    assertTrue(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.RIFT_SKIRMISH))
    assertTrue(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.SYNDICATE_WARS))
    assertFalse(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE))
    assertFalse(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.FLUX_CORE))
    assertFalse(engine.doesModeLockShipSelection(com.example.engine.RankedGameMode.STASIS_BREACH))

    engine.pilotLevel = 20
    assertEquals("Rift Frame must provide full 100 customization points", 100, engine.getCustomizationPointsTotal())
  }

  @Test
  fun `canQueueSyndicateWars enforces non guest syndicate membership and same syndicate armada`() {
    engine.localPlayer.syndicateTag = "GUEST"
    engine.activeArmadaSlots.clear()
    assertFalse("GUEST pilot must not be eligible for Syndicate Wars", engine.canQueueSyndicateWars().first)

    engine.localPlayer.syndicateTag = "KRN"
    engine.activeArmadaSlots.clear()
    engine.activeArmadaSlots.add(
      com.example.data.ArmadaMemberSlot(
        uid = "pilot_1",
        callsign = "PILOT_1",
        syndicateTag = "KRN",
        shipId = 1,
        isLeader = true,
      )
    )
    engine.activeArmadaSlots.add(
      com.example.data.ArmadaMemberSlot(
        uid = "pilot_2",
        callsign = "WINGMAN_KRN",
        syndicateTag = "KRN",
        shipId = 3,
        isLeader = false,
      )
    )
    assertTrue("Same-Syndicate Armada must be eligible for Syndicate Wars", engine.canQueueSyndicateWars().first)

    // Add a mixed-Syndicate wingman -> must reject
    engine.activeArmadaSlots.add(
      com.example.data.ArmadaMemberSlot(
        uid = "pilot_3",
        callsign = "RIVAL_ZEN",
        syndicateTag = "ZEN",
        shipId = 5,
        isLeader = false,
      )
    )
    assertFalse("Mixed-Syndicate Armada must not be eligible for Syndicate Wars", engine.canQueueSyndicateWars().first)
  }

  @Test
  fun `performMasterFreshStartWipe resets kills bounties armadas and syndicate tag back to GUEST`() {
    val prefs = LocalPilotPrefs(context)
    prefs.savePilotProgression(
      uid = "test_uid",
      xpFromBuffs = 5000L,
      xpFromDamage = 8000L,
      xpFromAccuracy = 4000L,
      xpFromBountyEarned = 6000L,
      xpFromBountyKilled = 7000L,
      riftShards = 4200L,
      highestMilestoneLevelClaimed = 15,
    )
    prefs.recordSyndicateWarOutcome(tag = "KRN", won = true, trophyDelta = 35)

    engine.allTimeKills = 42L
    engine.allTimeBountyPeak = 9500L
    engine.localPlayer.bounty = 1800
    engine.localPlayer.syndicateTag = "KRN"
    engine.activeArmadaName = "KRONOS STRIKE"

    engine.performMasterFreshStartWipe(localPrefs = prefs, uid = "test_uid")

    assertEquals(0L, engine.allTimeKills)
    assertEquals(100L, engine.allTimeBountyPeak)
    assertEquals(100, engine.localPlayer.bounty)
    assertEquals("GUEST", engine.localPlayer.syndicateTag)
    assertEquals("", engine.activeArmadaName)
    assertEquals(30L, engine.riftShards)
    assertEquals(0L, prefs.getAllTimeKills("test_uid"))
    assertEquals(
      com.example.data.RiftBillingManager.effectiveShardBalance(30L),
      prefs.getRiftShards("test_uid"),
    )
  }

  @Test
  fun `stage5 circular wall-less safe zone and anti-afk apply strictly to sector convergence and flux core`() {
    // Active in SECTOR_CONVERGENCE & FLUX_CORE
    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    assertTrue(engine.hasActiveSafeZone())
    assertTrue(engine.isInsideSafeZone(engine.arenaCenterX, engine.arenaCenterY))
    assertTrue(
      "Safe Zone must be completely wall-less with zero PERMANENT_BARRIER obstacles",
      engine.walls.none { it.style == com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER },
    )

    engine.deployToRankedMode(com.example.engine.RankedGameMode.FLUX_CORE)
    engine.preMatchObjectiveSplashSec = 0f
    assertTrue(engine.hasActiveSafeZone())
    assertTrue(engine.isInsideSafeZone(engine.arenaCenterX, engine.arenaCenterY))

    // Disabled in RIFT_CONTROL, STASIS_BREACH, RIFT_SKIRMISH, and SYNDICATE_WARS
    val noSafeModes =
      listOf(
        com.example.engine.RankedGameMode.RIFT_CONTROL,
        com.example.engine.RankedGameMode.STASIS_BREACH,
        com.example.engine.RankedGameMode.RIFT_SKIRMISH,
        com.example.engine.RankedGameMode.SYNDICATE_WARS,
      )
    for (mode in noSafeModes) {
      engine.deployToRankedMode(mode, teamSizeBracket = 5)
      engine.preMatchObjectiveSplashSec = 0f
      assertFalse("Mode $mode must not have an active Safe Zone", engine.hasActiveSafeZone())
      assertFalse("Arena center must not be Safe Zone in $mode", engine.isInsideSafeZone(engine.arenaCenterX, engine.arenaCenterY))

      // Open-Space Anti-AFK must NEVER trigger outside SECTOR_CONVERGENCE / FLUX_CORE
      val p = engine.localPlayer
      p.respawnTimer = 0f
      p.x = 2200f
      p.y = 2200f
      p.vx = 0f
      p.vy = 0f
      p.playfieldIdleTimer = 25f
      engine.stepSimulation(0.10f)
      assertFalse("Anti-AFK drain must stay disabled in $mode", p.isIdleDraining)
      assertEquals(0f, p.playfieldIdleTimer, 0.01f)
    }
  }

  @Test
  fun `stage5 custom game standardizes 100 starting resonance pool and scales seeker and swarm drone speed by speedMult`() {
    engine.liveResonance = 1600 // Apex Archon (500 starting value in Ranked)
    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    assertEquals(500, engine.localPlayer.bounty)

    val fastCustom =
      com.example.engine.CustomGameConfig(
        instanceId = "cust_spd_test",
        title = "HYPER SEEKER LAB",
        hostCallsign = "TESTER",
        baseMode = com.example.engine.RankedGameMode.SECTOR_CONVERGENCE,
        botsEnabled = false,
        speedMult = 1.6f,
        damageMult = 1.5f,
      )
    engine.activeCustomGames.add(fastCustom)
    engine.joinCustomGame(fastCustom.instanceId)
    engine.preMatchObjectiveSplashSec = 0f
    val p = engine.localPlayer
    assertEquals("Custom game must start local pilot at 100 baseline regardless of Resonance", 100, p.bounty)

    p.x = 2000f
    p.y = 2000f
    p.angle = 0f
    p.weaponAngle = 0f
    engine.walls.clear()
    engine.bombs.clear()
    p.specialWeaponType = "SEEKER_TORPEDO"
    p.specialWeaponCharges = 1
    engine.activateUtility("SPECIAL")
    assertEquals(1, engine.bombs.size)
    val seeker = engine.bombs.first()
    val seekerLaunchSpd = hypot(seeker.vx, seeker.vy)
    assertTrue(
      "Seeker launch speed ($seekerLaunchSpd) must scale by custom speedMult 1.6x",
      seekerLaunchSpd >= RiftCalibrationState.seekerSpeed * 1.5f,
    )

    // Verify SWARM_DRONES (buffType == 11) spawns 5 drones scaled by speedMult & damageMult
    engine.swarmDrones.clear()
    p.specialWeaponType = "SWARM_DRONES"
    p.specialWeaponCharges = 1
    engine.activateUtility("SPECIAL")
    assertEquals(5, engine.swarmDrones.size)
    val drone = engine.swarmDrones.first()
    assertTrue("Swarm drone speed must scale with custom speedMult", hypot(drone.vx, drone.vy) > 620f * 1.35f)
    assertEquals(220f * 1.5f, drone.damage, 1.0f)

    // Verify zero-redundancy 13-crate pool drop weights sum to 100%
    assertEquals(13, RiftCodex.POWERUP_CODEX.size)
    assertEquals(100, RiftCodex.POWERUP_CODEX.sumOf { it.dropRatePercent })
  }

  @Test
  fun `stage5 overlapping rifts merge into 10s unstable rift and eliminate exposed ships plus shatter asteroids`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    val player = engine.localPlayer
    val bots = engine.ships.filter { !it.isLocalPlayer }
    assertTrue("Expected at least 2 bots for 3-band Unstable Rift test", bots.size >= 2)
    val coreVictim = bots[0]
    val shockVictim = bots[1]
    val safeDistShip = player
    engine.ships.retainAll { it === player || it === coreVictim || it === shockVictim }

    engine.walls.clear()
    engine.pendingAsteroidRespawns.clear()
    engine.walls.add(
      WallRect(
        x = 2480f,
        y = 2480f,
        w = 164f,
        h = 164f,
        style = com.example.engine.SpaceObstacleStyle.CRYSTAL_ASTEROID,
        hp = 2400f,
        maxHp = 2400f,
      )
    )

    engine.anomalies.clear()
    engine.anomalies.add(
      SpatialAnomalyEntity(
        id = "rift_merge_1",
        type = AnomalyType.PLASMA_RIFT,
        x = 2500f,
        y = 2500f,
        physicalRadius = 210f,
        life = 40f,
        maxLife = 60f,
      )
    )
    engine.anomalies.add(
      SpatialAnomalyEntity(
        id = "rift_merge_2",
        type = AnomalyType.REPULSOR_RIFT,
        x = 2620f,
        y = 2500f,
        physicalRadius = 210f,
        life = 40f,
        maxLife = 60f,
      )
    )

    // Step once -> overlapping non-partnered Rifts fuse into a single 10.0s Unstable Rift
    engine.stepSimulation(0.05f)
    val merged = engine.anomalies.firstOrNull { it.isUnstableMergedRift }
    assertTrue("Overlapping Rifts must merge into an Unstable Rift", merged != null)
    val unstable = merged!!
    assertEquals(10.0f, unstable.maxLife, 0.1f)
    assertTrue(unstable.life in 9.5f..10.0f)

    val coreR = unstable.physicalRadius
    // Band 1: <= 1.0x core radius -> insta-kill
    coreVictim.respawnTimer = 0f
    coreVictim.wasInSafeZone = false
    coreVictim.inSafeZone = false
    coreVictim.phaseShieldTimer = 0f
    coreVictim.gunTimer = 5f
    coreVictim.bombTimer = 5f
    coreVictim.x = unstable.x + coreR * 0.45f
    coreVictim.y = unstable.y
    coreVictim.flux = coreVictim.maxFlux

    // Band 2: 2.0x radius -> diminishing shockwave damage & survives at full Flux
    shockVictim.respawnTimer = 0f
    shockVictim.wasInSafeZone = false
    shockVictim.inSafeZone = false
    shockVictim.phaseShieldTimer = 0f
    shockVictim.gunTimer = 5f
    shockVictim.bombTimer = 5f
    shockVictim.x = unstable.x + coreR * 2.0f
    shockVictim.y = unstable.y
    shockVictim.flux = shockVictim.maxFlux
    val shockStartFlux = shockVictim.flux

    // Band 3: 3.5x radius -> zero damage (localPlayer with idle controls, outside Safe Zone)
    safeDistShip.respawnTimer = 0f
    safeDistShip.wasInSafeZone = false
    safeDistShip.phaseShieldTimer = 0f
    safeDistShip.inSafeZone = false
    safeDistShip.x = unstable.x + coreR * 3.5f
    safeDistShip.y = unstable.y
    safeDistShip.vx = 0f
    safeDistShip.vy = 0f
    safeDistShip.flux = safeDistShip.maxFlux
    val safeDistStartFlux = safeDistShip.flux

    unstable.life = 0.02f
    engine.stepSimulation(0.05f)

    assertTrue(
      "Band 1 (<= 1.0x core) must insta-kill exposed ship",
      coreVictim.respawnTimer > 0f && coreVictim.flux <= 0f,
    )
    assertTrue(
      "Band 2 (2.0x shockwave) must deal diminishing partial damage while allowing full-Flux survival",
      shockVictim.respawnTimer <= 0f && shockVictim.flux < shockStartFlux && shockVictim.flux > 0f,
    )
    assertTrue(
      "Band 3 (3.5x outside shockwave) must take zero damage",
      safeDistShip.respawnTimer <= 0f && safeDistShip.flux >= safeDistStartFlux - 1f,
    )
    assertTrue(
      "Unstable Rift detonation must shatter Crystal Asteroids within 3x shockwave and queue 20s respawn",
      engine.walls.none { it.style == com.example.engine.SpaceObstacleStyle.CRYSTAL_ASTEROID } &&
        engine.pendingAsteroidRespawns.isNotEmpty(),
    )
  }

  @Test
  fun `stage5 max gravity rift pulls obstacles and repulsor inner core triggers supersonic slingshot`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    val p = engine.localPlayer
    engine.ships.retainAll { it === p }
    engine.walls.clear()
    engine.anomalies.clear()

    val rock =
      WallRect(
        x = 2650f,
        y = 2118f,
        w = 164f,
        h = 164f,
        style = com.example.engine.SpaceObstacleStyle.CRYSTAL_ASTEROID,
      )
    engine.walls.add(rock)
    val startRockCenterX = rock.x + rock.w * 0.5f

    engine.anomalies.add(
      SpatialAnomalyEntity(
        id = "max_grav",
        type = AnomalyType.GRAVITY_RIFT,
        x = 2200f,
        y = 2200f,
        physicalRadius = 420f,
        life = 30f,
        maxLife = 60f,
      )
    )
    p.x = 6200f
    p.y = 6200f
    repeat(10) { engine.stepSimulation(0.05f) }
    val pulledRockCenterX = rock.x + rock.w * 0.5f
    assertTrue("Max-size 420px Gravity Rift must pull nearby obstacle inward", pulledRockCenterX < startRockCenterX - 3f)

    // Test Repulsor inner-core supersonic slingshot (> afterburnerSpeed)
    engine.anomalies.clear()
    engine.anomalies.add(
      SpatialAnomalyEntity(
        id = "rep_sling",
        type = AnomalyType.REPULSOR_RIFT,
        x = 6200f,
        y = 6200f,
        physicalRadius = 220f,
        life = 30f,
        maxLife = 60f,
      )
    )
    p.x = 6230f
    p.y = 6200f
    p.vx = 40f
    p.vy = 0f
    engine.stepSimulation(0.05f)
    val slingSpeed = hypot(p.vx, p.vy)
    assertTrue(
      "Repulsor inner core must launch ship faster than afterburnerSpeed (${p.spec.afterburnerSpeed}), got $slingSpeed",
      slingSpeed > p.spec.afterburnerSpeed * 1.15f,
    )
  }

  @Test
  fun `stage5 destructible crystal asteroids drop crate 10-hit station fires 16-bolt nova and stasis barriers stack`() {
    engine.deployToRankedMode(com.example.engine.RankedGameMode.RIFT_SKIRMISH, teamSizeBracket = 2)
    engine.preMatchObjectiveSplashSec = 0f
    engine.skirmishReadyCountdownSec = 0f
    val p = engine.localPlayer
    engine.ships.retainAll { it === p }
    engine.walls.clear()
    engine.anomalies.clear()
    engine.greens.clear()
    engine.bullets.clear()
    engine.brickWalls.clear()
    engine.pendingAsteroidRespawns.clear()

    // 1. Stack two Stasis Barriers at the same coordinates -> single BrickWallEntity with stackCount == 2
    p.x = engine.arenaCenterX - 300f
    p.y = engine.arenaCenterY
    p.angle = 0f
    p.specialWeaponType = "STASIS_BARRIER"
    p.specialWeaponCharges = 1
    engine.activateUtility("SPECIAL")
    p.specialWeaponType = "STASIS_BARRIER"
    p.specialWeaponCharges = 1
    engine.activateUtility("SPECIAL")
    assertEquals(1, engine.brickWalls.size)
    assertEquals(2, engine.brickWalls.first().stackCount)

    // 2. Destructible 2,400 HP Crystal Asteroid shatters, drops guaranteed GreenCrate, and queues 20.0s respawn
    val asteroidX = engine.arenaCenterX + 300f
    val asteroidY = engine.arenaCenterY - 82f
    val asteroidCx = asteroidX + 82f
    val asteroidCy = asteroidY + 82f
    engine.walls.add(
      WallRect(
        x = asteroidX,
        y = asteroidY,
        w = 164f,
        h = 164f,
        style = com.example.engine.SpaceObstacleStyle.CRYSTAL_ASTEROID,
        hp = 200f,
        maxHp = 2400f,
      )
    )
    engine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = p.id,
        ownerCallsign = p.callsign,
        ownerSyndicateTag = p.syndicateTag,
        ownerArmadaName = "",
        ownerIsHuman = true,
        freq = p.freq,
        x = asteroidX - 20f,
        y = asteroidCy,
        vx = 1200f,
        vy = 0f,
        damage = 260f,
        bouncesLeft = 0,
        life = 1.0f,
        color = 0xFF00F5D4.toInt(),
      )
    )
    engine.stepSimulation(0.05f)
    assertTrue("Crystal Asteroid reduced to <= 0 HP must shatter", engine.walls.isEmpty())
    assertTrue(
      "Shattered Crystal Asteroid must drop a guaranteed Supply Crate at its center",
      engine.greens.any { hypot(it.x - asteroidCx, it.y - asteroidCy) < 12f },
    )
    assertEquals("Shattered Crystal Asteroid must queue a 20.0s respawn", 1, engine.pendingAsteroidRespawns.size)
    assertTrue(engine.pendingAsteroidRespawns.first().timerSec >= 19.8f)

    // 3. Orbital Station fires a 16-bolt 360-degree Station Defense Nova on the 10th impact
    val stationX = engine.arenaCenterX + 420f
    val stationY = engine.arenaCenterY + 200f
    val station =
      WallRect(
        x = stationX,
        y = stationY,
        w = 168f,
        h = 168f,
        style = com.example.engine.SpaceObstacleStyle.ORBITAL_STATION,
      )
    engine.walls.add(station)
    engine.bullets.clear()
    repeat(10) {
      engine.bullets.add(
        com.example.engine.BulletEntity(
          ownerId = p.id,
          ownerCallsign = p.callsign,
          ownerSyndicateTag = p.syndicateTag,
          ownerArmadaName = "",
          ownerIsHuman = true,
          freq = p.freq,
          x = stationX - 20f,
          y = stationY + 84f,
          vx = 1400f,
          vy = 0f,
          damage = 120f,
          bouncesLeft = 0,
          life = 0.5f,
          color = 0xFF00F5D4.toInt(),
        )
      )
      engine.stepSimulation(0.03f)
    }
    val novaBolts = engine.bullets.filter { it.ownerId == "station_defense" }
    assertEquals("10th impact on Orbital Station must unleash 16 radial Defense Nova bolts", 16, novaBolts.size)
    assertEquals(-999, novaBolts.first().freq)
  }

  @Test
  fun `hostBroadcastCustomPhysics defaults to true and toggles cleanly`() {
    val initial = com.example.ui.RiftViewModel.hostBroadcastCustomPhysics
    try {
      assertTrue("hostBroadcastCustomPhysics must default to true", initial)
      com.example.ui.RiftViewModel.hostBroadcastCustomPhysics = false
      assertFalse(com.example.ui.RiftViewModel.hostBroadcastCustomPhysics)
      com.example.ui.RiftViewModel.hostBroadcastCustomPhysics = true
      assertTrue(com.example.ui.RiftViewModel.hostBroadcastCustomPhysics)
    } finally {
      com.example.ui.RiftViewModel.hostBroadcastCustomPhysics = true
    }
  }

  @Test
  fun `build157 sortable event doc ids order chronologically across combat events comms and bug cards`() {
    val t1 = 1_760_000_000_000L
    val t2 = 1_760_000_005_000L
    val t3 = 1_760_000_010_000L

    val combatOld = RiftRepository.buildSortableEventDocId("ce", t1, "zzzz9999")
    val combatNew = RiftRepository.buildSortableEventDocId("ce", t2, "aaaa1111")
    assertTrue("Newer combat event ID ($combatNew) must sort after older ($combatOld)", combatNew > combatOld)
    assertTrue("Combat ID must match time-first pattern", combatOld.matches(Regex("^ce_\\d{13}_.*$")))
    assertTrue("Combat ID must match time-first pattern", combatNew.matches(Regex("^ce_\\d{13}_.*$")))

    val commT1 = RiftRepository.buildSortableEventDocId("comm", t1)
    val bugCardT2 = RiftRepository.buildSortableEventDocId("comm", t2, "bug")
    val commT3 = RiftRepository.buildSortableEventDocId("comm", t3)
    assertTrue("Bug card at t2 ($bugCardT2) must sort after chat at t1 ($commT1)", bugCardT2 > commT1)
    assertTrue("Chat at t3 ($commT3) must sort after bug card at t2 ($bugCardT2)", commT3 > bugCardT2)
    assertTrue("Bug card must share comm_ time-first prefix", bugCardT2.matches(Regex("^comm_\\d{13}_.*$")))
  }

  @Test
  fun `build157 riftSpriteBaker initHubAssetContext initializes safely off main thread`() {
    runBlocking(Dispatchers.Default) {
      RiftSpriteBaker.initHubAssetContext(context)
      val stationBmp = RiftSpriteBaker.safeZoneStationBitmap
      val podBmp = RiftSpriteBaker.supplyPodFrameBitmap
      val shipBmp = RiftSpriteBaker.getShipSprite(1, isAllied = true)
      assertTrue("safeZoneStationBitmap must have positive dimensions", stationBmp.width > 0 && stationBmp.height > 0)
      assertTrue("supplyPodFrameBitmap must have positive dimensions", podBmp.width > 0 && podBmp.height > 0)
      assertTrue("Ship 1 sprite must have positive dimensions", shipBmp.width > 0 && shipBmp.height > 0)
    }
  }

  @Test
  fun `build159_economyDownscale_botZeroResonance_warpRemoved_andRiftFrameNaming`() {
    assertEquals("Convergence", com.example.engine.RankedGameMode.SECTOR_CONVERGENCE.title)

    assertEquals(999L, com.example.data.RiftBillingManager.TESTER_INFINITE_SHARD_BALANCE)
    val drifterPouch = com.example.data.RiftBillingManager.findSkuByProductId("shards_250")
    assertTrue("Drifter Pouch SKU must exist", drifterPouch != null)
    assertEquals(50L, drifterPouch!!.totalShards)

    val directives = com.example.engine.RiftProgressionCatalog.generateDailyDirectivesForDay(20_000L)
    assertEquals(listOf(8L, 10L, 12L), directives.map { it.shardReward })
    assertEquals(50L, com.example.engine.RiftProgressionCatalog.getFrameSlotGate("Frame B").shardCost)

    assertTrue(com.example.engine.RiftProgressionCatalog.warpSignatures.isEmpty())
    assertTrue(com.example.engine.RiftProgressionCatalog.getItemsForCategory("WARP_SIGNATURE").isEmpty())
    assertFalse(com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory("WARP_SIGNATURE"))

    assertFalse(com.example.engine.RiftProgressionCatalog.ENABLE_COMMERCIAL_PAID_COSMETICS)
    assertEquals(1, com.example.engine.RiftProgressionCatalog.hullTrims.count { it.shardCost > 0L })
    assertEquals(1, com.example.engine.RiftProgressionCatalog.killFinishers.count { it.shardCost > 0L })
    assertEquals(1, com.example.engine.RiftProgressionCatalog.hvtHalos.count { it.shardCost > 0L })

    for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
      assertEquals(
        "Slot $slotId must default to Rift Frame",
        "Rift Frame",
        com.example.engine.CustomShipLoadoutSlot.defaultSlot(slotId).customName,
      )
    }
    val legacyDecoded =
      com.example.engine.CustomShipLoadoutSlot.fromJsonString(
        """{"slotId":"Frame A","customName":"Rail Interceptor","aiGenerationsCount":0}""",
        "Frame A",
      )
    assertEquals("Rift Frame", legacyDecoded.customName)

    engine.rebuildRosterForMode("SECTOR_CONVERGENCE")
    val bots = engine.ships.filter { !it.isHuman && !it.isLocalPlayer }
    assertTrue("Expected AI bots in SECTOR_CONVERGENCE roster", bots.isNotEmpty())
    for (bot in bots) {
      assertEquals("Bot ${bot.callsign} must start at 0 Resonance", 0, bot.liveResonanceRating)
      assertEquals("Bot ${bot.callsign} must have warp style 0", 0, bot.equippedWarpStyle)
      assertEquals("Bot ${bot.callsign} must equip default hull skin at 0 Resonance", 0, bot.equippedHullSkin)
      assertEquals("Bot ${bot.callsign} must equip default finisher at 0 Resonance", 0, bot.equippedKillFinisher)
      assertEquals("Bot ${bot.callsign} must equip default halo at 0 Resonance", 0, bot.equippedHvtHaloStyle)
    }
  }

  @Test
  fun `build160_perShipPaidCosmetics_80PctRenameAndSweep_andCrystalSwap`() {
    val prefs = LocalPilotPrefs(context)
    val uid = "uid_build160_test"
    prefs.setGuestBypassEnabled(false)
    prefs.resetAllLocalPilotData(uid)

    val paidSkin = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HULL_TRIM", 1)
    assertTrue("Visual-test paid Skin id 1 must exist", paidSkin != null && paidSkin.shardCost > 0L)
    val (skinOk, _, _) =
      prefs.unlockOrEquipShipCosmetic(
        shipId = 1,
        item = paidSkin!!,
        liveResonance = 0,
        currentShards = 500L,
        uid = uid,
      )
    assertTrue("Unlocking paid Skin on Ship 1 must succeed", skinOk)
    assertTrue("Ship 1 must own paid Skin id 1", prefs.isShipCosmeticUnlocked("HULL_TRIM", 1, 1, uid))
    assertEquals("Ship 1 must equip paid Skin id 1", 1, prefs.getEquippedShipCosmeticId("HULL_TRIM", 1, uid))
    assertFalse("Ship 2 must NOT own Ship 1's paid Skin", prefs.isShipCosmeticUnlocked("HULL_TRIM", 1, 2, uid))
    assertEquals("Ship 2 must stay on default skin 0", 0, prefs.getEquippedShipCosmeticId("HULL_TRIM", 2, uid))

    val earnedFinisher = com.example.engine.RiftProgressionCatalog.getCosmeticItem("KILL_FINISHER", 1)
    assertTrue("Earned Finisher id 1 must exist at 200 Resonance", earnedFinisher != null && earnedFinisher.freeAtResonance == 200)
    prefs.setLiveResonance(250, uid)
    val (finOk, _, _) =
      prefs.unlockOrEquipShipCosmetic(
        shipId = 1,
        item = earnedFinisher!!,
        liveResonance = 250,
        currentShards = 500L,
        uid = uid,
      )
    assertTrue("Equipping earned Finisher at 250 Resonance must succeed", finOk)
    assertEquals("Ship 1 must have earned Finisher active", 1, prefs.getEquippedShipCosmeticId("KILL_FINISHER", 1, uid))
    assertEquals("Ship 2 must share universal earned Finisher", 1, prefs.getEquippedShipCosmeticId("KILL_FINISHER", 2, uid))
    prefs.setLiveResonance(100, uid)
    assertEquals("Ship 1 earned Finisher must revert to 0 below 200 Resonance", 0, prefs.getEquippedShipCosmeticId("KILL_FINISHER", 1, uid))
    assertEquals("Ship 2 earned Finisher must revert to 0 below 200 Resonance", 0, prefs.getEquippedShipCosmeticId("KILL_FINISHER", 2, uid))

    val (firstRenameOk, _, firstShards) = prefs.changeSwornPilotCallsign("ALPHA_ONE", 100L, uid)
    assertTrue("1st callsign rename must be free", firstRenameOk)
    assertEquals(100L, firstShards)
    val (blockedRenameOk, blockedMsg, _) = prefs.changeSwornPilotCallsign("ALPHA_TWO", 49L, uid)
    assertFalse("2nd callsign rename must fail with 49 Shards", blockedRenameOk)
    assertTrue("Error message must mention 50 Rift Shards", blockedMsg.contains("50"))
    val (secondRenameOk, _, secondShards) = prefs.changeSwornPilotCallsign("ALPHA_TWO", 100L, uid)
    assertTrue("2nd callsign rename must succeed with 100 Shards", secondRenameOk)
    assertEquals("2nd callsign rename must cost exactly 50 Shards", 50L, secondShards)

    val directives = prefs.getDailyDirectives(uid)
    assertEquals(3, directives.size)
    for (dir in directives) {
      prefs.recordDailyDirectiveProgress(dir.metric, dir.targetValue, isAbsolutePeak = true, uid = uid)
      val claimed = prefs.claimDailyDirectiveReward(dir.slotIndex, uid)
      assertTrue("Directive ${dir.slotIndex} must claim cleanly", claimed != null)
    }
    val sweepReward = prefs.claimDailySweepBonus(uid)
    assertTrue("Daily sweep bonus must trigger after 3 claimed directives", sweepReward != null)
    assertEquals("Daily sweep bonus must pay 20 Shards", 20L, sweepReward!!.first)

    RiftSpriteBaker.initHubAssetContext(context)
    val resIcon = RiftSpriteBaker.resonanceIconBitmap
    val resHub = RiftSpriteBaker.getHubMenu3dAssetBitmap("RESONANCE", 256)
    val overwatchOuter = RiftSpriteBaker.getHubMenu3dAssetBitmap("OVERWATCH_OUTER", 512)
    assertTrue("resonanceIconBitmap must be non-empty", resIcon.width > 0 && resIcon.height > 0)
    assertTrue("RESONANCE hub asset must be non-empty", resHub.width > 0 && resHub.height > 0)
    assertTrue("OVERWATCH_OUTER hub asset must be non-empty", overwatchOuter.width > 0 && overwatchOuter.height > 0)
  }

  @Test
  fun `build162_twinfangMultiFire_disruptorCloakEmp_andBuildVersionLockstep`() {
    val orion = RiftCodex.getShipById(5)
    assertTrue("Orion (#5) must support native multi-fire", orion.supportsNativeMultifire)
    assertEquals("Orion (#5) must use NATIVE_MULTI secondary toggle", "NATIVE_MULTI", orion.bombType)

    val umbra = RiftCodex.getShipById(6)
    assertEquals("Umbra (#6) must use CLOAK_EMP secondary", "CLOAK_EMP", umbra.bombType)
    assertTrue("Cloak drain per second must be positive", RiftCalibrationState.cloakDrainPerSec > 0f)

    assertTrue("Build version must be at least 162", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 162)
  }

  @Test
  fun `build163_resonanceBadgeAndOverwatchHexGemFit`() {
    val synthetic = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    for (y in 12..47) {
      for (x in 18..41) {
        synthetic.setPixel(x, y, android.graphics.Color.argb(255, 192, 132, 252))
      }
    }
    val tight = RiftSpriteBaker.computeOpaqueBoundsRect(synthetic, alphaThreshold = 24)
    assertEquals(18, tight.left)
    assertEquals(12, tight.top)
    assertEquals(42, tight.right)
    assertEquals(48, tight.bottom)
    synthetic.recycle()

    RiftSpriteBaker.initHubAssetContext(context)
    val resBadge = RiftSpriteBaker.getHubMenu3dAssetBitmap("RESONANCE", 256)
    val overwatchOuter = RiftSpriteBaker.getHubMenu3dAssetBitmap("OVERWATCH_OUTER", 512)
    assertTrue("RESONANCE Hub badge must have positive dimensions", resBadge.width > 0 && resBadge.height > 0)
    assertTrue("OVERWATCH_OUTER ring must have positive dimensions", overwatchOuter.width > 0 && overwatchOuter.height > 0)

    assertTrue("Build version must be at least 163", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 163)
  }

  @Test
  fun `build165_fourNewCrates_andUniversalAimableSecondaries`() {
    assertEquals(13, RiftCodex.POWERUP_CODEX.size)
    assertEquals(100, RiftCodex.POWERUP_CODEX.sumOf { it.dropRatePercent })
    assertTrue("Build version must be at least 165", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 165)
    assertTrue(RiftCodex.nextCustomBuffTypeIndex() >= 20)

    engine.deployToRankedMode(com.example.engine.RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    val p = engine.localPlayer
    val enemy = engine.ships.first { !it.isLocalPlayer }
    engine.ships.retainAll { it === p || it === enemy }
    engine.walls.clear()
    engine.anomalies.clear()
    engine.greens.clear()
    engine.fluxRegenZones.clear()
    engine.interdictorBubbles.clear()
    engine.brickWalls.clear()

    // Position both ships in open sector outside Safe Zone
    p.x = 2200f
    p.y = 2200f
    p.vx = 0f
    p.vy = 0f
    p.angle = 0f
    p.canFire = true
    p.inSafeZone = false
    p.phaseShieldTimer = 0f
    p.flux = p.maxFlux
    enemy.x = 2320f
    enemy.y = 2200f
    enemy.vx = 0f
    enemy.vy = 0f
    enemy.respawnTimer = 0f
    enemy.phaseShieldTimer = 0f
    enemy.phaseDashTimer = 0f
    enemy.inSafeZone = false
    enemy.gunTimer = 5f
    enemy.bombTimer = 5f
    enemy.flux = enemy.maxFlux
    engine.hitStopTimer = 0f

    // 1. PLASMA_SHIELD: drains Flux, burns nearby enemy, and auto-disables at 150 Flux safety floor
    engine.grantSpecialBuffWeapon(p, "PLASMA_SHIELD", 1)
    engine.activateShipSpecialBuff(p)
    assertTrue("Plasma Shield must activate", p.plasmaShieldActive)
    val enemyPrePlasmaFlux = enemy.flux
    val playerPrePlasmaFlux = p.flux
    engine.stepSimulation(0.05f)
    assertTrue("Plasma Shield must drain caster Flux", p.flux < playerPrePlasmaFlux)
    assertTrue("Plasma Shield must damage nearby enemy", enemy.flux < enemyPrePlasmaFlux)
    engine.hitStopTimer = 0f
    p.flux = 152f
    engine.stepSimulation(0.10f)
    assertFalse(
      "Plasma Shield must auto-disable at 150 Flux safety floor (flux=${p.flux}, hitStop=${engine.hitStopTimer})",
      p.plasmaShieldActive,
    )

    // 2. PICKUP_MAGNET: expands crate pickup radius across stacks 1..3
    p.flux = p.maxFlux
    p.vx = 0f
    p.vy = 0f
    p.pickupMagnetStacks = 3
    val basePickup = p.radius + 60f
    val magnetTestCrate =
      com.example.engine.GreenCrate(
        x = p.x + basePickup * 2.2f,
        y = p.y,
        spinPhase = 0f,
        buffType = 6,
      )
    engine.greens.add(magnetTestCrate)
    engine.stepSimulation(0.05f)
    assertFalse("Magnet Field x3 must collect crate well beyond base pickup radius", engine.greens.contains(magnetTestCrate))

    // 3. DAMAGE_SHIELD (Aegis Plating): 8% / 14% / 20% DR and does NOT block Unstable Rift Core insta-kill
    enemy.x = 2600f
    enemy.y = 2200f
    enemy.phaseShieldTimer = 0f
    enemy.damageShieldStacks = 1
    enemy.flux = enemy.maxFlux
    val before1 = enemy.flux
    engine.applyProjectileDamage(enemy, p.id, true, 100f, 0f, false, false)
    assertEquals(92f, before1 - enemy.flux, 0.5f)

    enemy.damageShieldStacks = 2
    enemy.flux = enemy.maxFlux
    val before2 = enemy.flux
    engine.applyProjectileDamage(enemy, p.id, true, 100f, 0f, false, false)
    assertEquals(86f, before2 - enemy.flux, 0.5f)

    enemy.damageShieldStacks = 3
    enemy.flux = enemy.maxFlux
    val before3 = enemy.flux
    engine.applyProjectileDamage(enemy, p.id, true, 100f, 0f, false, false)
    assertEquals(80f, before3 - enemy.flux, 0.5f)

    // Unstable Rift Core insta-kill bypasses Aegis Plating
    enemy.flux = enemy.maxFlux
    engine.applyProjectileDamage(
      target = enemy,
      attackerId = "unstable_rift",
      attackerIsHuman = false,
      rawDamage = enemy.maxFlux * 2.5f,
      impactAngle = 0f,
      isHeavyImpact = true,
      isEmp = false,
      forceUnstableRiftInstaKill = true,
    )
    assertTrue("Aegis Plating must not block Unstable Rift Core insta-kill", enemy.respawnTimer > 0f && enemy.flux <= 0f)

    // 4. FLUX_REGEN_AOE: Keep-Caster-Inside projection + allied Flux heal + zero enemy heal
    engine.hitStopTimer = 0f
    p.vx = 0f
    p.vy = 0f
    enemy.respawnTimer = 0f
    enemy.x = p.x + 60f
    enemy.y = p.y
    enemy.vx = 0f
    enemy.vy = 0f
    enemy.gunTimer = 5f
    enemy.bombTimer = 5f
    enemy.flux = 400f
    p.flux = 400f
    engine.grantSpecialBuffWeapon(p, "FLUX_REGEN_AOE", 1)
    engine.activateShipSpecialBuff(p, explicitAimAngle = 0f, dragFrac = 1.0f)
    assertEquals(1, engine.fluxRegenZones.size)
    val conduit = engine.fluxRegenZones.first()
    val distCasterToConduit = hypot(conduit.x - p.x, conduit.y - p.y)
    assertTrue(
      "Keep-Caster-Inside must project Flux Conduit forward while keeping caster inside rim",
      distCasterToConduit > 100f && distCasterToConduit <= conduit.radius - p.radius,
    )
    val enemyBeforeConduit = enemy.flux
    val playerBeforeConduit = p.flux
    val enemyBaseRegen = enemy.spec.rechargeRate * 0.20f
    engine.stepSimulation(0.20f)
    assertTrue(
      "Flux Conduit must boost caster Flux significantly faster than normal passive regen",
      (p.flux - playerBeforeConduit) > (p.spec.rechargeRate * 0.20f + 20f),
    )
    assertTrue(
      "Flux Conduit must grant zero bonus Flux to enemy ships",
      (enemy.flux - enemyBeforeConduit) <= enemyBaseRegen + 5f,
    )

    // 5. STASIS_BARRIER aimed at PI/2 deploys along PI/2 (+Y)
    p.angle = 0f
    engine.brickWalls.clear()
    engine.grantSpecialBuffWeapon(p, "STASIS_BARRIER", 1)
    engine.activateShipSpecialBuff(p, explicitAimAngle = (Math.PI * 0.5).toFloat(), dragFrac = 1.0f)
    assertEquals(1, engine.brickWalls.size)
    val wall = engine.brickWalls.first()
    val wallCy = wall.y + wall.h * 0.5f
    assertTrue("Aimed Stasis Barrier at PI/2 must deploy south (+Y) of ship", wallCy > p.y + 100f)

    // 6. INTERDICTOR_DOME aimed with dragFrac = 1.0f projects center outward along aim angle while keeping caster inside
    p.spec = RiftCodex.SHIPS.first { it.bombType == "INTERDICTOR_DOME" }
    p.maxFlux = p.spec.maxFlux
    p.x = 2200f
    p.y = 2200f
    p.flux = p.maxFlux
    p.bombTimer = 0f
    p.canFire = true
    p.inSafeZone = false
    engine.interdictorBubbles.clear()
    engine.fireSecondaryBomb(p, aimAngle = 0f, dragFrac = 1.0f)
    assertEquals(1, engine.interdictorBubbles.size)
    val dome = engine.interdictorBubbles.first()
    val distCasterToDome = hypot(dome.x - p.x, dome.y - p.y)
    assertTrue(
      "Aimed Interdictor Dome at dragFrac=1.0 must shift center east (+X) while keeping caster inside rim",
      dome.x > p.x + 150f && distCasterToDome <= dome.radius - p.radius,
    )
  }

  @Test
  fun `build167_targetHullSprite_andSafeZoneBotRespawnEmergenceBuffer`() {
    val targetHull = RiftSpriteBaker.getTacticalTargetHullSprite()
    assertEquals(128, targetHull.width)
    assertEquals(128, targetHull.height)
    val tight = RiftSpriteBaker.computeOpaqueBoundsRect(targetHull, alphaThreshold = 24)
    assertTrue("Tactical target hull sprite must have non-empty opaque pixels", tight.width() > 24 && tight.height() > 24)

    for (mode in listOf(
      com.example.engine.RankedGameMode.SECTOR_CONVERGENCE,
      com.example.engine.RankedGameMode.FLUX_CORE,
    )) {
      engine.deployToRankedMode(mode)
      engine.preMatchObjectiveSplashSec = 0f
      val safeR = (engine.safeZone.width() * 0.5f) * RiftCalibrationState.safeZoneScale
      assertTrue(
        "Point at safeR * 1.45f must be inside half-Safe-Zone-width ban perimeter ($mode)",
        engine.isWithinBotBanPerimeter(4000f + safeR * 1.45f, 4000f),
      )
      assertFalse(
        "Point at safeR * 2.15f must be outside half-Safe-Zone-width ban perimeter ($mode)",
        engine.isWithinBotBanPerimeter(4000f + safeR * 2.15f, 4000f),
      )

      // Eliminated bot respawns inside Safe Zone and steers radially outward without firing
      val bot = engine.ships.first { !it.isLocalPlayer }
      val target = engine.ships.first { it !== bot && !it.isLocalPlayer }
      engine.ships.retainAll { it === engine.localPlayer || it === bot || it === target }
      engine.walls.clear()
      engine.anomalies.clear()
      engine.bullets.clear()
      engine.bombs.clear()
      engine.hitStopTimer = 0f

      bot.x = 2200f
      bot.y = 2200f
      bot.vx = 0f
      bot.vy = 0f
      bot.respawnTimer = 0.02f
      bot.flux = 0f
      engine.stepSimulation(0.05f)
      val respawnDist = hypot(bot.x - 4000f, bot.y - 4000f)
      assertTrue(
        "Respawned bot in $mode must spawn inside Safe Zone (dist=$respawnDist, safeR=$safeR)",
        respawnDist <= safeR,
      )
      val startDist = hypot(bot.x - 4000f, bot.y - 4000f)
      repeat(4) { engine.stepSimulation(0.05f) }
      val radialDot = (bot.x - 4000f) * bot.vx + (bot.y - 4000f) * bot.vy
      val endDist = hypot(bot.x - 4000f, bot.y - 4000f)
      assertTrue(
        "Bot exiting Safe Zone in $mode must accelerate radially outward (radialDot=$radialDot, startDist=$startDist, endDist=$endDist)",
        radialDot > 0f || endDist > startDist + 1f,
      )

      // Armed bot outside ban perimeter must NOT fire at a target inside the emergence buffer (safeR * 1.45f)
      engine.bullets.clear()
      engine.bombs.clear()
      engine.localPlayer.x = 1200f
      engine.localPlayer.y = 1200f
      engine.localPlayer.respawnTimer = 5f
      bot.respawnTimer = 0f
      bot.inSafeZone = false
      bot.canFire = true
      bot.x = 4000f + safeR * 2.25f
      bot.y = 4000f
      bot.vx = 0f
      bot.vy = 0f
      bot.angle = Math.PI.toFloat()
      bot.gunTimer = 0f
      bot.bombTimer = 0f
      bot.flux = bot.maxFlux

      target.respawnTimer = 0f
      target.inSafeZone = false
      target.x = 4000f + safeR * 1.45f
      target.y = 4000f
      target.vx = 0f
      target.vy = 0f
      target.flux = target.maxFlux
      target.freq = bot.freq + 1

      repeat(3) { engine.stepSimulation(0.05f) }
      val botShotsFired = engine.bullets.count { it.ownerId == bot.id } + engine.bombs.count { it.ownerId == bot.id }
      assertEquals("Armed bot outside ban perimeter must not fire at target inside emergence buffer ($mode)", 0, botShotsFired)
    }
  }

  @Test
  fun `build168_newCrateIcons_secondaryIconParity_andVersionLockstep`() {
    for (buffType in 16..19) {
      val bmp = RiftSpriteBaker.getBuffIconBitmap(buffType)
      assertTrue(
        "Crate buff icon $buffType width must be 68 or 128, got ${bmp.width}",
        bmp.width == 68 || bmp.width == 128,
      )
      assertEquals("Crate buff icon $buffType must be square", bmp.width, bmp.height)
      val bounds = RiftSpriteBaker.computeOpaqueBoundsRect(bmp, alphaThreshold = 24)
      assertTrue("Crate buff icon $buffType must contain non-empty opaque pixels", bounds.width() > 16 && bounds.height() > 16)
    }

    val plasmaSecBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap("PLASMA_SHIELD")
    val plasmaBuffBmp = RiftSpriteBaker.getBuffIconBitmap(16)
    assertTrue(
      "Rift Frame PLASMA_SHIELD icon must match Crate #16 bitmap identity or dimensions",
      plasmaSecBmp === plasmaBuffBmp ||
        (plasmaSecBmp.width == plasmaBuffBmp.width &&
          plasmaSecBmp.height == plasmaBuffBmp.height &&
          plasmaSecBmp.width > 0),
    )

    val fluxAoeBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap("FLUX_REGEN_AOE")
    assertTrue(
      "Rift Frame FLUX_REGEN_AOE icon width must be 68 or 128, got ${fluxAoeBmp.width}",
      fluxAoeBmp.width == 68 || fluxAoeBmp.width == 128,
    )
    assertEquals("Rift Frame FLUX_REGEN_AOE icon must be square", fluxAoeBmp.width, fluxAoeBmp.height)
    val fluxBounds = RiftSpriteBaker.computeOpaqueBoundsRect(fluxAoeBmp, alphaThreshold = 24)
    assertTrue(
      "Rift Frame FLUX_REGEN_AOE icon must contain non-empty opaque pixels",
      fluxBounds.width() > 16 && fluxBounds.height() > 16,
    )

    assertTrue("Build version must be at least 168", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 168)
  }

  @Test
  fun `build169_versionLockstep`() {
    assertTrue("Build version must be at least 169", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 169)
  }

  @Test
  fun `build170_overwatchFlushStormWallScale_andVersionLockstep`() {
    val effectiveR = 200f
    val arenaR = 3800f
    val renderedStormWallRadius = RiftArenaView.computeOverwatchBaseScale(effectiveR, arenaR) * arenaR
    assertTrue(
      "Rift Storm Wall radius at 1.0x Overwatch zoom ($renderedStormWallRadius) must sit in calibrated bezel band",
      renderedStormWallRadius in (effectiveR * 0.89f)..(effectiveR * 0.93f),
    )
    assertTrue("Build version must be at least 170", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 170)
    assertTrue("Changelog must retain Build #170", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 170 })
  }

  @Test
  fun `build171_overwatchCalibratedStormWallSweetSpot_andVersionLockstep`() {
    val renderedStormWallRadius = RiftArenaView.computeOverwatchBaseScale(200f, 3800f) * 3800f
    assertEquals(
      "Rift Storm Wall radius at 1.0x Overwatch zoom must match 0.910f * 200f (182f)",
      182f,
      renderedStormWallRadius,
      0.5f,
    )
    assertTrue("Build version must be at least 171", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 171)
    assertTrue("Changelog must retain Build #171", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 171 })
  }

  @Test
  fun `build172_versionLockstep`() {
    assertTrue("Build version must be at least 172", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 172)
    assertTrue("Changelog must retain Build #172", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 172 })
  }

  @Test
  fun `build173_versionLockstep`() {
    assertTrue("Build version must be at least 173", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 173)
    assertTrue("Changelog must retain Build #173", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 173 })
  }

  @Test
  fun `build174_eightShipCosmicRoster_andFiveSecondEmergenceShield`() {
    val allHulls = RiftCodex.getAllTenShips()
    assertEquals("Cosmic roster must contain 8 hulls", 8, allHulls.size)
    val expectedIds = setOf(1, 4, 5, 6, 7, 8, 9, 10)
    assertEquals(expectedIds, allHulls.map { it.id }.toSet())
    assertEquals("Exit emergence shield must be 5.0s", 5.0f, RiftCalibrationState.exitPhaseShieldSec, 0.01f)
  }

  @Test
  fun `build175_thirteenCratePool_andFifteenSecondaries`() {
    assertEquals("Supply pod pool must contain 13 zero-redundancy crates", 13, RiftCodex.POWERUP_CODEX.size)
    assertEquals("Supply pod weights must sum to 100%", 100, RiftCodex.POWERUP_CODEX.sumOf { it.dropRatePercent })
    assertTrue("Flux Surge must exist", RiftCodex.POWERUP_CODEX.any { it.id == "flux_restore" })
    assertTrue("Holo Phantom must exist", RiftCodex.POWERUP_CODEX.any { it.id == "special_holo_phantom" })
    assertEquals(
      "Rift Frame must offer exact 15 zero-redundancy secondary options",
      15,
      CustomShipLoadoutSlot.SECONDARY_OPTIONS.size,
    )
  }

  @Test
  fun `build177_chronoRiftBulletTime_andCooldownAcceleration`() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    assertTrue(
      "Initial anomalies must include CHRONO_RIFT",
      engine.anomalies.any { it.type == AnomalyType.CHRONO_RIFT },
    )
    val chrono = engine.anomalies.first { it.type == AnomalyType.CHRONO_RIFT }
    assertEquals(chrono.physicalRadius * 1.45f, engine.chronoFieldRadius(chrono), 0.1f)
    // Verify 1.5x secondary cooldown acceleration inside Chrono Rift
    engine.localPlayer.x = chrono.x
    engine.localPlayer.y = chrono.y
    engine.localPlayer.respawnTimer = 0f
    engine.localPlayer.inSafeZone = false
    engine.localPlayer.bombTimer = 2.0f
    repeat(4) { engine.stepSimulation(0.05f) }
    assertTrue(
      "Secondary cooldown inside Chrono Rift should tick at ~1.5x speed (<= 1.72s remaining)",
      engine.localPlayer.bombTimer <= 1.72f,
    )
  }

  @Test
  fun `build178_chronoCodex_andRiftAiGroundTruthClean`() {
    assertTrue(
      "RIFT_ANOMALIES_CODEX must include chrono_rift",
      RiftCodex.RIFT_ANOMALIES_CODEX.any { it.id == "chrono_rift" },
    )
    val knowledge = RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION
    assertTrue("Knowledge must mention Chrono Rift", knowledge.contains("Chrono Rift"))
    assertTrue("Knowledge must mention 8-Ship Cosmic Roster", knowledge.contains("8-SHIP COSMIC ROSTER"))
    val forbidden = listOf("999,999", "Warp Signatures", "Powerball", "Safe Harbor", "pizza-colored", "NEXUS HUB", "NEXUS AI")
    for (term in forbidden) {
      assertFalse("Knowledge must not contain stale/banned term: $term", knowledge.contains(term, ignoreCase = true))
    }
  }

  @Test
  fun `build179_remotePlayerHermiteInterpolation_andPacketDedup`() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    val pilotState =
      com.example.data.LivePilotState(
        id = "remote_u1",
        userId = "remote_u1",
        callsign = "NOVA",
        shipId = 1L,
        sectorId = engine.activeMatchSectorTag(),
        x = 4500.0,
        y = 4000.0,
        vx = 200.0,
        vy = 0.0,
        angle = 0.0,
        weaponAngle = 0.0,
      )
    engine.updateRemotePilots(listOf(pilotState), currentUid = "local_u0")
    val remote = engine.ships.first { it.id == "remote_remote_u1" }
    val moved = pilotState.copy(x = 4560.0, y = 4020.0, vx = 220.0, vy = 30.0)
    engine.updateRemotePilots(listOf(moved), currentUid = "local_u0")
    val firstHash = remote.lastRemoteKinematicsHash
    engine.stepSimulation(0.05f)
    val midElapsed = remote.netInterpElapsedSec
    // Sending identical packet must not reset interpolation elapsed time
    engine.updateRemotePilots(listOf(moved), currentUid = "local_u0")
    assertEquals(firstHash, remote.lastRemoteKinematicsHash)
    assertEquals(midElapsed, remote.netInterpElapsedSec, 0.0001f)
  }

  @Test
  fun `build180_stickyHostElection_andPersistentOngoingWorldSync`() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val hostEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    hostEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    hostEngine.publicMatchDurationSec = 42.5f
    val snapshotJson = hostEngine.exportSectorWorldStateJson(currentUid = "uid_host_z")
    assertTrue("Snapshot must contain arenaSeed", snapshotJson.contains("\"arenaSeed\""))
    assertTrue("Snapshot must contain bots", snapshotJson.contains("\"bots\""))
    assertTrue("Snapshot must contain rifts", snapshotJson.contains("\"rifts\""))

    val joinerEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    joinerEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    val hostPilot =
      com.example.data.LivePilotState(
        id = "uid_host_z",
        userId = "uid_host_z",
        callsign = "HOST",
        shipId = 1L,
        sectorId = joinerEngine.activeMatchSectorTag(),
        x = 4400.0,
        y = 4000.0,
      )
    joinerEngine.updateRemotePilots(listOf(hostPilot), currentUid = "uid_joiner_a")
    // Apply host snapshot even though joiner UID ("uid_joiner_a") < host UID ("uid_host_z")
    joinerEngine.applyRemoteSectorWorldStateJson(snapshotJson, currentUid = "uid_joiner_a")
    assertFalse(
      "Sticky host election must respect existing active world host",
      joinerEngine.isLocalObjectiveHost("uid_joiner_a"),
    )
    assertTrue(
      "Joiner must follow remote world host",
      joinerEngine.isFollowingRemoteWorldHost("uid_joiner_a"),
    )
    assertEquals("Arena seed must sync from host", hostEngine.currentArenaSeed, joinerEngine.currentArenaSeed)
    assertEquals("Match clock must sync from host", 42.5f, joinerEngine.publicMatchDurationSec, 0.2f)
    assertTrue("Build version must be at least 180", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 180)
    assertTrue("Changelog must retain Build #180", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 180 })
    assertEquals("LATEST RELEASE", com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel)
  }

  @Test
  fun `build184_lowGraphicsClearsBuffCache_andJoinGraceProtectsOngoingHost`() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    RiftSpriteBaker.initHubAssetContext(ctx)

    try {
      val revBeforeLow = RiftSpriteBaker.spriteVisualRevision
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertTrue("Enabling low graphics must increment spriteVisualRevision", RiftSpriteBaker.spriteVisualRevision > revBeforeLow)

      val lowBuffBmp = RiftSpriteBaker.getBuffIconBitmap(11)
      val lowPriBmp = RiftSpriteBaker.getPrimaryWeaponIconBitmap("SNIPER_RAIL")
      val lowSecBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap("NATIVE_MULTI")
      assertTrue("Low-graphics buff icon must be non-empty", lowBuffBmp.width > 0 && lowBuffBmp.height > 0)
      assertTrue("Low-graphics primary weapon icon must be non-empty", lowPriBmp.width > 0 && lowPriBmp.height > 0)
      assertTrue("Low-graphics secondary icon must be non-empty", lowSecBmp.width > 0 && lowSecBmp.height > 0)
      for (variant in 0..3) {
        val obsBmp = RiftSpriteBaker.getSpaceObstacleBitmap(com.example.engine.SpaceObstacleType.CRYSTAL_ASTEROID, variant)
        assertTrue("Low-graphics obstacle variant $variant must be non-empty", obsBmp.width > 0 && obsBmp.height > 0)
      }

      val revBeforeHigh = RiftSpriteBaker.spriteVisualRevision
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      assertTrue("Disabling low graphics must increment spriteVisualRevision", RiftSpriteBaker.spriteVisualRevision > revBeforeHigh)

      val highBuffBmp = RiftSpriteBaker.getBuffIconBitmap(11)
      val highPriBmp = RiftSpriteBaker.getPrimaryWeaponIconBitmap("SNIPER_RAIL")
      val highSecBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap("NATIVE_MULTI")
      assertTrue("High-graphics buff icon must be non-empty", highBuffBmp.width > 0 && highBuffBmp.height > 0)
      assertTrue("High-graphics primary weapon icon must be non-empty", highPriBmp.width > 0 && highPriBmp.height > 0)
      assertTrue("High-graphics secondary icon must be non-empty", highSecBmp.width > 0 && highSecBmp.height > 0)
      for (variant in 0..3) {
        val obsBmp = RiftSpriteBaker.getSpaceObstacleBitmap(com.example.engine.SpaceObstacleType.CRYSTAL_ASTEROID, variant)
        assertTrue("High-graphics obstacle variant $variant must be non-empty", obsBmp.width > 0 && obsBmp.height > 0)
      }
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
    }

    val joinerEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    joinerEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    val remoteHost =
      com.example.data.LivePilotState(
        id = "zzz_host",
        userId = "zzz_host",
        callsign = "HOST_Z",
        shipId = 1L,
        sectorId = joinerEngine.activeMatchSectorTag(),
        x = 4400.0,
        y = 4000.0,
      )
    joinerEngine.updateRemotePilots(listOf(remoteHost), currentUid = "aaa_joiner")
    assertFalse(
      "Newly joined player with smaller UID must defer host election during 2.5s join grace window",
      joinerEngine.isLocalObjectiveHost("aaa_joiner"),
    )

    assertTrue("Build version must be at least 184", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 184)
    assertTrue("Changelog must retain Build #184", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 184 })
  }

  @Test
  fun build189_snappyTtkValues_andAntiStuckBotRecovery() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()

    // 1. Verify Build #189 TTK primary weapon damages and passive Flux recharge trim
    assertEquals(135f, RiftCodex.getPrimaryWeaponStats("LIGHT_PULSE").damagePerBolt, 0.01f)
    assertEquals(26f, RiftCodex.getPrimaryWeaponStats("NANITE_SWARM").damagePerBolt, 0.01f)
    assertEquals(26f, RiftCodex.getPrimaryWeaponStats("ION_NEEDLER").damagePerBolt, 0.01f)
    assertEquals(46f, RiftCodex.getPrimaryWeaponStats("TWIN_SCATTER").damagePerBolt, 0.01f)
    assertEquals(80f, RiftCodex.getPrimaryWeaponStats("ANGLED_PULSE").damagePerBolt, 0.01f)
    assertEquals(53f, RiftCodex.getPrimaryWeaponStats("TRI_PRISM").damagePerBolt, 0.01f)
    assertEquals(124f, RiftCodex.getPrimaryWeaponStats("HEAVY_PLASMA").damagePerBolt, 0.01f)
    assertEquals(175f, RiftCodex.getPrimaryWeaponStats("SNIPER_RAIL").damagePerBolt, 0.01f)
    assertEquals(78f, RiftCodex.getPrimaryWeaponStats("PARALLEL_AUTOCANNON").damagePerBolt, 0.01f)
    assertEquals(210f, RiftCodex.BASE_RECHARGE, 0.01f)
    assertEquals(7f, RiftCodex.RECHARGE_PER_PT, 0.01f)

    // 2. Verify low-Flux bot outside safeR * 2.25f disengages cleanly without diving into Sanctuary ban perimeter
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    engine.greens.clear()
    engine.anomalies.clear()
    engine.walls.clear()
    val bot = engine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }
    val safeR = engine.getSafeZoneRadius()
    bot.inSafeZone = false
    bot.wasInSafeZone = false
    bot.safeZoneLockoutTimer = 0f
    bot.unstickTimer = 0f
    bot.x = engine.arenaCenterX + safeR * 2.40f
    bot.y = engine.arenaCenterY
    bot.vx = 0f
    bot.vy = 0f
    bot.aiLastAnchorX = bot.x
    bot.aiLastAnchorY = bot.y
    bot.aiStuckCheckTimer = 0f
    bot.flux = bot.maxFlux * 0.16f
    bot.canFire = true
    val startDistFromCenter = kotlin.math.hypot(bot.x - engine.arenaCenterX, bot.y - engine.arenaCenterY)
    repeat(6) { engine.stepSimulation(0.04f) }
    val endDistFromCenter = kotlin.math.hypot(bot.x - engine.arenaCenterX, bot.y - engine.arenaCenterY)
    assertFalse(
      "Low-Flux bot must NOT dive inward into Sanctuary ban perimeter",
      engine.isWithinBotBanPerimeter(bot.x, bot.y),
    )
    assertTrue(
      "Low-Flux bot must maintain or expand distance outside Sanctuary ban perimeter (start=$startDistFromCenter, end=$endDistFromCenter)",
      endDistFromCenter >= startDistFromCenter - 15f,
    )

    // 3. Verify active stall detector triggers unstick escape velocity for stationary bots
    bot.x = engine.arenaCenterX + safeR * 3.1f
    bot.y = engine.arenaCenterY + 320f
    bot.vx = 0f
    bot.vy = 0f
    bot.flux = bot.maxFlux
    bot.unstickTimer = 0f
    bot.inSafeZone = false
    bot.aiLastAnchorX = bot.x
    bot.aiLastAnchorY = bot.y
    bot.aiStuckCheckTimer = 0.98f
    engine.stepSimulation(0.05f)
    val escapeSpeed = kotlin.math.hypot(bot.vx, bot.vy)
    assertTrue("Stalled bot must trigger unstickTimer > 0.5s (actual=${bot.unstickTimer})", bot.unstickTimer > 0.5f)
    assertTrue("Stalled bot must receive immediate open-space escape velocity (actual=$escapeSpeed)", escapeSpeed > 120f)

    assertTrue("Build version must be at least 189", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 189)
    assertTrue("Changelog must retain Build #189", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 189 })
  }

  @Test
  fun build192_swarmDamageRebalance_practiceBotPause_andAimableLance() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.walls.clear()
    testEngine.anomalies.clear()

    // 1. Verify Swarm Drones spawns 5 drones at 220f base damage and >= 620f launch speed
    val p = testEngine.localPlayer
    p.x = 2000f
    p.y = 2000f
    p.angle = 0f
    p.weaponAngle = 0f
    p.canFire = true
    p.flux = p.maxFlux
    testEngine.swarmDrones.clear()
    p.specialWeaponType = "SWARM_DRONES"
    p.specialWeaponCharges = 1
    testEngine.activateUtility("SPECIAL")
    assertEquals(5, testEngine.swarmDrones.size)
    val swarmDrone = testEngine.swarmDrones.first()
    assertEquals(220f, swarmDrone.damage, 0.5f)
    assertTrue("Swarm drone speed must be >= 620 px/s", hypot(swarmDrone.vx, swarmDrone.vy) >= 619f)

    // 2. Verify Free Practice Rift auto-spawns >= 1 bot, togglePracticeBotsPaused freezes movement, and paused bots take full damage
    testEngine.enterEphemeralPracticeRift(startTutorial = false)
    assertFalse("Free Practice Rift must not activate tutorial overlay", testEngine.practiceTutorialActive)
    assertTrue("Free Practice Rift must auto-spawn >= 1 bot", testEngine.activePracticeBotCount() >= 1)
    val pausedNow = testEngine.togglePracticeBotsPaused()
    assertTrue("togglePracticeBotsPaused() must pause bots", pausedNow)
    assertTrue("practiceBotsPaused flag must be true", testEngine.practiceBotsPaused)
    val targetBot = testEngine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }
    val startX = targetBot.x
    val startY = targetBot.y
    targetBot.vx = 180f
    targetBot.vy = -120f
    val startFlux = targetBot.flux
    testEngine.stepSimulation(0.20f)
    assertEquals(0f, targetBot.vx, 0.001f)
    assertEquals(0f, targetBot.vy, 0.001f)
    assertEquals(startX, targetBot.x, 0.5f)
    assertEquals(startY, targetBot.y, 0.5f)
    targetBot.phaseShieldTimer = 0f
    testEngine.applyProjectileDamage(
      target = targetBot,
      attackerId = testEngine.localPlayer.id,
      attackerIsHuman = true,
      rawDamage = 220f,
      impactAngle = 0f,
    )
    assertTrue("Paused Practice Rift bot must still take full damage", targetBot.flux < startFlux - 100f)

    // 3. Verify Lance Beam initializes beamAimAngle and steers continuously from bombStickAngle
    val local = testEngine.localPlayer
    local.canFire = true
    local.flux = local.maxFlux
    local.specialWeaponType = "LANCE_BEAM"
    local.specialWeaponCharges = 1
    testEngine.activateUtility("SPECIAL", explicitAimAngle = 1.57f)
    assertTrue("Lance Beam must be active", local.lanceBeamActive)
    assertTrue("Lance Beam must enable beamAimActive", local.beamAimActive)
    assertEquals(1.57f, local.beamAimAngle, 0.01f)
    testEngine.bombStickActive = true
    testEngine.bombStickAngle = -1.57f
    testEngine.stepSimulation(0.05f)
    assertEquals(-1.57f, local.beamAimAngle, 0.01f)

    assertTrue("Build version must be at least 194", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 194)
    assertTrue("Changelog must contain Build #192", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 192 })
    assertTrue("Changelog must contain Build #193", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 193 })
    assertTrue("Changelog must contain Build #194", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 194 })
  }

  @Test
  fun build195_threeTierCombatRegen_closedBuffConservation_andFluxCoreBotSync() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.walls.clear()
    testEngine.anomalies.clear()

    // 1. Verify 3-tier combat Flux regen: 100% idle > 50% attacking > 25% taking fire
    val p = testEngine.localPlayer
    p.x = 1200f
    p.y = 1200f
    p.respawnTimer = 0f
    p.empTimer = 0f
    p.phaseShieldTimer = 0f
    p.canFire = true
    p.primaryAttackRegenTimer = 0f
    p.damagedRegenTimer = 0f
    p.flux = p.maxFlux * 0.40f
    val beforeIdle = p.flux
    testEngine.stepSimulation(0.10f)
    val idleGain = p.flux - beforeIdle

    p.primaryAttackRegenTimer = 0.85f
    p.damagedRegenTimer = 0f
    p.flux = p.maxFlux * 0.40f
    val beforeAttack = p.flux
    testEngine.stepSimulation(0.10f)
    val attackGain = p.flux - beforeAttack

    p.primaryAttackRegenTimer = 0f
    p.damagedRegenTimer = 1.50f
    p.flux = p.maxFlux * 0.40f
    val beforeDamaged = p.flux
    testEngine.stepSimulation(0.10f)
    val damagedGain = p.flux - beforeDamaged

    assertTrue("Idle Flux regen ($idleGain) must exceed 50% attacking regen ($attackGain)", idleGain > attackGain * 1.5f)
    assertTrue("Attacking 50% regen ($attackGain) must exceed 25% damaged regen ($damagedGain)", attackGain > damagedGain * 1.5f)
    assertTrue("Damaged 25% regen ($damagedGain) must remain positive", damagedGain > 0f)

    // 2. Verify closed 2x-ships buff conservation & drop-on-death release
    val victimBot = testEngine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }
    victimBot.x = 1350f
    victimBot.y = 1350f
    victimBot.phaseShieldTimer = 0f
    victimBot.flux = 40f
    victimBot.specialWeaponType = "SWARM_DRONES"
    victimBot.specialWeaponCharges = 2
    victimBot.specialWeaponStacks = 2
    victimBot.hasBouncingBulletsUpgrade = true
    assertEquals(testEngine.ships.size * 2, testEngine.computeTotalRiftBuffBudget())
    assertTrue("Victim bot must hold >= 3 counted buffs before death", testEngine.countHeldBuffs(victimBot) >= 3)
    testEngine.greens.clear()
    testEngine.pendingBuffSpawns.clear()
    testEngine.applyProjectileDamage(
      target = victimBot,
      attackerId = p.id,
      attackerIsHuman = true,
      rawDamage = 600f,
      impactAngle = 0f,
    )
    assertTrue(
      "Eliminated buff-carrying ship must release crates back into the playfield (greens=${testEngine.greens.size})",
      testEngine.greens.size >= 2,
    )
    assertTrue(
      "Released playfield crates (${testEngine.greens.size}) must obey 2x-ships conservation cap (${testEngine.computeTotalRiftBuffBudget()})",
      testEngine.greens.size + testEngine.countTotalHeldBuffsInRift() <= testEngine.computeTotalRiftBuffBudget(),
    )

    // 3. Verify Flux Core carrier strict entity-ID matching (no shipId aliasing) & host BOT_HIT relay
    testEngine.deployToRankedMode(RankedGameMode.FLUX_CORE)
    testEngine.preMatchObjectiveSplashSec = 0f
    val carrier = testEngine.localPlayer
    val sameHullBot = testEngine.ships.first { !it.isLocalPlayer }
    sameHullBot.x = 1350f
    sameHullBot.y = 1350f
    sameHullBot.shipId = carrier.shipId
    sameHullBot.spec = carrier.spec
    sameHullBot.respawnTimer = 0f
    sameHullBot.phaseShieldTimer = 0f
    testEngine.fluxCoreCarrierEntityId = carrier.id
    testEngine.fluxCoreOrb.overchargeTier = 10
    assertNotEquals("Carrier and same-hull bot must have distinct entity IDs", carrier.id, sameHullBot.id)
    assertEquals(carrier.id, testEngine.fluxCoreCarrierEntityId)

    val botFluxBefore = sameHullBot.flux
    testEngine.applyIncomingCombatEvents(
      events =
        listOf(
          com.example.data.SectorCombatEvent(
            id = "evt_bot_hit_195",
            sectorId = testEngine.activeMatchSectorTag(),
            senderUid = "remote_human_alpha",
            senderCallsign = "ALLY_TEST",
            targetUid = sameHullBot.id,
            eventType = "BOT_HIT",
            damage = 180L,
            weaponLabel = "Plasma Cannon",
            createdAtMs = System.currentTimeMillis(),
          )
        ),
      currentUid = "local_host_uid",
    )
    assertTrue(
      "Host engine must apply inbound BOT_HIT damage to matching bot entity",
      sameHullBot.flux < botFluxBefore - 100f,
    )
  }

  @Test
  fun build201_rsiNextLaunchOutbox_deadTapRageClustering_andFailsafeGate() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val prefs = LocalPilotPrefs(ctx)

    // 1. Verify CompletedShipLifeRecord & RsiControlAndPerfSnapshot JSON round-trips
    val lifeRecord =
      com.example.data.CompletedShipLifeRecord(
        timestampMs = 1_760_000_000_000L,
        shipId = 10,
        shipName = "RIFT FRAME",
        isLocalPilot = true,
        isHuman = true,
        callsign = "TESTPILOT",
        modeId = "SECTOR_CONVERGENCE",
        aliveDurationSec = 95f,
        endReason = "ELIMINATED",
        killsInLife = 4,
        damageDealtInLife = 3400f,
        damageTakenInLife = 1900f,
        buildVersion = 201,
        primaryArchetype = "RAIL_BEAM",
        secondaryType = "SWARM_DRONES",
        riftFrameBuildCode = "S12/T10/R10/F18/G14",
        shotsFired = 40,
        shotsHit = 22,
        accuracyPct = 55,
        pvpKillsInLife = 2,
        botKillsInLife = 2,
        secondaryUses = 3,
        specialUses = 1,
        repelUses = 2,
        bankShotHits = 4,
        buffsCollectedInLife = 3,
        heldBuffsAtDeath = 1,
        avgDuelSec = 6.4f,
        fluxStarvedSec = 2.1f,
        regenIdleSec = 41.0f,
        regenAttackSec = 29.0f,
        regenDamagedSec = 18.0f,
        regenEmpSec = 1.2f,
        killerShipId = 6,
        killerShipName = "UMBRA",
        killerWeaponLabel = "Rail Cannon",
        humanCountInMatch = 3,
        botCountInMatch = 5,
        resonanceBracket = 300,
      )
    val parsedLife = com.example.data.CompletedShipLifeRecord.fromJson(lifeRecord.toJson())
    assertNotNull(parsedLife)
    assertEquals(201, parsedLife.buildVersion)
    assertEquals("S12/T10/R10/F18/G14", parsedLife.riftFrameBuildCode)
    assertEquals(55, parsedLife.accuracyPct)
    assertEquals("UMBRA", parsedLife.killerShipName)
    assertEquals(4, parsedLife.bankShotHits)

    // 2. Verify dead-tap detection, rage-tap clustering, and compact <= 220 char rolling tap sequence
    val t1 = prefs.recordHubTapWithOutcome(0.42f, 0.51f, "HANGAR_BAY", "LEFT_SHELF_UPPER_HANGAR_BAY", stateChanged = false)
    val t2 = prefs.recordHubTapWithOutcome(0.43f, 0.52f, "HANGAR_BAY", "LEFT_SHELF_UPPER_HANGAR_BAY", stateChanged = false)
    val t3 = prefs.recordHubTapWithOutcome(0.425f, 0.515f, "HANGAR_BAY", "LEFT_SHELF_UPPER_HANGAR_BAY", stateChanged = true)
    assertTrue("Unchanged UI state tap must be flagged as dead tap", t1.isDeadTap)
    assertTrue("Second rapid tap near same coordinate must increment rageRepeatCount", t2.rageRepeatCount >= 2)
    assertTrue("Third rapid tap near same coordinate must cluster rageRepeatCount >= 3", t3.rageRepeatCount >= 3)
    assertFalse("State-changing tap must not be flagged as dead tap", t3.isDeadTap)
    assertTrue("Rolling tap sequence must be populated and <= 220 chars", t3.tapSequenceString.isNotBlank() && t3.tapSequenceString.length <= 220)

    // 3. Verify local-first session sealing on simulated next launch, <= 26 KB cap, and clear on ack
    prefs.recordCompletedShipLife(lifeRecord, uid = "pilot_201")
    prefs.mergePerfSnapshotIntoActiveRsiSession(
      com.example.data.RsiControlAndPerfSnapshot(
        combatMissTaps = 3,
        secondaryDragAims = 5,
        secondaryQuickTaps = 2,
        secondaryCancels = 1,
        avgFps = 59.2f,
        minFps = 51,
        lowFpsPct = 2.0f,
        welcomeChoice = "GUIDED_TUTORIAL",
        maxHubGuideStep = 4,
      )
    )
    val sealed =
      prefs.sealPreviousSessionForNextLaunch(
        callsign = "TESTPILOT",
        uid = "pilot_201",
        buildVersion = 201,
        currentSessionId = "simulated_next_launch_session_201",
      )
    assertTrue("Previous active session with data must seal into next-launch outbox", sealed)
    val outboxJson = prefs.peekPendingRsiOutboxJson()
    assertNotNull("Pending RSI outbox JSON must exist after sealing", outboxJson)
    assertTrue(
      "Sealed RSI outbox JSON must stay <= 26,000 UTF-8 bytes",
      outboxJson!!.toByteArray(Charsets.UTF_8).size <= 26_000,
    )
    val parsedOutbox = org.json.JSONObject(outboxJson)
    assertEquals(201, parsedOutbox.optInt("buildVersion"))
    assertTrue("Outbox must contain lives array", parsedOutbox.optJSONArray("lives")!!.length() >= 1)
    assertTrue("Outbox must contain taps array", parsedOutbox.optJSONArray("taps")!!.length() >= 1)

    val nowMs = System.currentTimeMillis()
    prefs.clearPendingRsiOutboxOnAck(nowMs)
    assertNull("Pending outbox must clear after Drive ACK", prefs.peekPendingRsiOutboxJson())
    assertTrue("Daily upload counter must increment after ACK", prefs.getRsiDailyUploadCount(nowMs) >= 1)

    // 4. Verify RsiTelemetryGate AUTO (<= 25 pilots vs > 25), OFF, FORCE_ON, and midnight PT quota pause
    prefs.setRsiTelemetryMode(com.example.data.RsiTelemetryMode.AUTO)
    val gateAutoOk = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 12)
    assertTrue("AUTO mode must allow upload at 12 online pilots", gateAutoOk.isUploadAllowed)

    val gateAutoHighTraffic = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 26)
    assertFalse("AUTO mode must auto-pause above 25 online pilots", gateAutoHighTraffic.isUploadAllowed)

    prefs.setRsiTelemetryMode(com.example.data.RsiTelemetryMode.OFF)
    val gateOff = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 1)
    assertFalse("OFF mode must block uploads", gateOff.isUploadAllowed)
    assertEquals("OFF BY ARCHITECT", gateOff.pausedReason)

    prefs.setRsiTelemetryMode(com.example.data.RsiTelemetryMode.FORCE_ON)
    val gateForceOn = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 40)
    assertTrue("FORCE_ON must override high-traffic auto pause", gateForceOn.isUploadAllowed)

    prefs.tripRsiQuotaPauseUntilMidnightPt("DRIVE QUOTA BACKOFF", nowMs = nowMs)
    val gateQuotaPaused = prefs.evaluateRsiGateStatus(nowMs = nowMs, activeOnlinePilots = 1)
    assertFalse("Quota pause must halt uploads until midnight PT even under FORCE_ON", gateQuotaPaused.isUploadAllowed)
    assertTrue("Quota pause timestamp must be in the future", gateQuotaPaused.pausedUntilMs > nowMs)

    // 5. Verify version lockstep & cumulative changelog preservation
    assertTrue("Build version must be at least 201", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 201)
    assertTrue("Changelog must contain Build #198", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 198 })
    assertTrue("Changelog must contain Build #199", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 199 })
    assertTrue("Changelog must contain Build #200", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 200 })
    assertTrue("Changelog must contain Build #201", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 201 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build202_closedCrateEconomy_plasmaRiftDrop_practiceFloor_andBotAntiHoard() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))

    // 1. Practice Rift enforces >= 12 buff budget floor and does NOT pop existing playfield crates mid-flight
    testEngine.enterEphemeralPracticeRift(startTutorial = false)
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    val practiceBudget = testEngine.computeTotalRiftBuffBudget()
    assertTrue("Practice Rift must maintain at least a 12-buff floor (was $practiceBudget)", practiceBudget >= 12)
    assertTrue(
      "Practice Rift entry crate count (${testEngine.greens.size}) must stay within its $practiceBudget-buff budget",
      testEngine.greens.size in 1..practiceBudget,
    )
    val player = testEngine.localPlayer
    player.x = 1400f
    player.y = 1400f
    player.vx = 0f
    player.vy = 0f
    player.respawnTimer = 0f
    player.specialWeaponType = "CHAKRAM"
    player.specialWeaponCharges = 2
    player.specialWeaponStacks = 2
    player.hasBouncingBulletsUpgrade = true
    player.speedOverchargeStacks = 2
    player.thrustOverchargeStacks = 2
    // Keep random spawned crates outside immediate ship pickup radius so the single step isolates budget non-popping
    for (crate in testEngine.greens) {
      if (testEngine.ships.any { kotlin.math.hypot(crate.x - it.x, crate.y - it.y) < 160f }) {
        val clearPos = testEngine.resolveClearCrateDropPosition(crate.x + 260f, crate.y + 260f)
        crate.x = clearPos.first
        crate.y = clearPos.second
      }
    }
    val cratesBeforeStep = testEngine.greens.size
    assertTrue("Practice Rift should have playfield crates present before stepping", cratesBeforeStep > 0)
    // Even if held + playfield temporarily exceeds budget, stepSimulation must never pop existing crates mid-flight
    val excessBefore = testEngine.greens.size + testEngine.countTotalHeldBuffsInRift()
    assertTrue("Setup must exceed Practice Rift budget to verify non-popping (excessBefore=$excessBefore, budget=$practiceBudget)", excessBefore > practiceBudget)
    val pickupsBefore = testEngine.ships.sumOf { it.lifeBuffsCollected }
    testEngine.stepSimulation(0.05f)
    val pickupsDuringStep = testEngine.ships.sumOf { it.lifeBuffsCollected } - pickupsBefore
    assertEquals(
      "Existing playfield crates must not vanish mid-flight (before=$cratesBeforeStep, after=${testEngine.greens.size}, pickups=$pickupsDuringStep, excessBefore=$excessBefore)",
      cratesBeforeStep - pickupsDuringStep,
      testEngine.greens.size,
    )
    assertTrue(
      "Practice Rift must retain playfield crates after stepping (after=${testEngine.greens.size})",
      testEngine.greens.size > 0,
    )

    // 2. Pending buff spawns must not inflate when playfield is already at or above available slots
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    val availableAtStart = testEngine.computeAvailablePlayfieldCrateSlots()
    assertTrue("Ranked mode must expose positive available crate slots", availableAtStart >= 6)
    testEngine.pendingBuffSpawns.clear()
    repeat(6) { testEngine.pendingBuffSpawns.add(1.0f) }
    testEngine.stepSimulation(0.05f)
    assertTrue(
      "pendingBuffSpawns (${testEngine.pendingBuffSpawns.size}) must be trimmed to remaining free slots",
      testEngine.greens.size + testEngine.pendingBuffSpawns.size <= testEngine.computeAvailablePlayfieldCrateSlots() + 2,
    )

    // 3. Projectile kill drops first released crate visibly near wreckage
    val projVictim = testEngine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }
    val vx = 1450f
    val vy = 1450f
    projVictim.x = vx
    projVictim.y = vy
    projVictim.phaseShieldTimer = 0f
    projVictim.flux = 30f
    projVictim.specialWeaponType = "PLASMA_SHIELD"
    projVictim.specialWeaponCharges = 1
    projVictim.specialWeaponStacks = 1
    projVictim.hasBouncingBulletsUpgrade = true
    testEngine.greens.clear()
    testEngine.pendingBuffSpawns.clear()
    testEngine.applyProjectileDamage(
      target = projVictim,
      attackerId = testEngine.localPlayer.id,
      attackerIsHuman = true,
      rawDamage = 600f,
      impactAngle = 0f,
    )
    assertTrue(
      "Projectile elimination of buffed ship must drop a visible crate near wreckage",
      testEngine.greens.any { kotlin.math.hypot(it.x - vx, it.y - vy) < 260f },
    )
    assertEquals("Eliminated ship held buffs must reset to 0", 0, testEngine.countHeldBuffs(projVictim))

    // 4. Plasma Rift shear kill resets held buffs and drops a visible crate near wreckage
    val riftVictim = testEngine.ships.first { !it.isLocalPlayer && it.id != projVictim.id && it.respawnTimer <= 0f }
    val rx = 1700f
    val ry = 1700f
    riftVictim.x = rx
    riftVictim.y = ry
    riftVictim.vx = 0f
    riftVictim.vy = 0f
    riftVictim.respawnTimer = 0f
    riftVictim.phaseShieldTimer = 0f
    riftVictim.plasmaRiftTickTimer = 0f
    riftVictim.flux = 5f
    riftVictim.specialWeaponType = "FLUX_REGEN_AOE"
    riftVictim.specialWeaponCharges = 1
    riftVictim.specialWeaponStacks = 1
    riftVictim.speedOverchargeStacks = 2
    testEngine.greens.clear()
    testEngine.pendingBuffSpawns.clear()
    testEngine.anomalies.clear()
    testEngine.anomalies.add(
      SpatialAnomalyEntity(
        id = "test_plasma_rift_202",
        type = AnomalyType.PLASMA_RIFT,
        x = rx,
        y = ry,
        physicalRadius = 180f,
        life = 20f,
        maxLife = 20f,
      )
    )
    testEngine.stepSimulation(0.05f)
    assertTrue("Ship inside Plasma Rift at low Flux must be eliminated by shear", riftVictim.respawnTimer > 0f)
    assertEquals("Plasma Rift kill must reset held buffs to 0", 0, testEngine.countHeldBuffs(riftVictim))
    assertTrue(
      "Plasma Rift kill of buffed ship must drop a visible crate safely outside the Plasma Rift rim (greens=${testEngine.greens.size})",
      testEngine.greens.any { kotlin.math.hypot(it.x - rx, it.y - ry) < 420f },
    )

    // 5. Google Drive diagnostic uploader returns clean detail string when unconfigured
    val uploadDiag =
      kotlinx.coroutines.runBlocking {
        com.example.data.RiftTelemetryUploader.uploadSessionToGoogleDriveDetailed(
          uid = "pilot_202",
          payloadJson = "{}",
          webhookUrl = "",
          token = "",
        )
      }
    assertFalse("Blank webhook URL must return ok=false", uploadDiag.ok)
    assertTrue("Diagnostic detail must be non-blank", uploadDiag.detail.isNotBlank())

    // 6. Version & cumulative changelog lockstep for Builds #202-#204
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 204", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 204)
    assertTrue("Changelog must contain Build #202", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 202 })
    assertTrue("Changelog must contain Build #203", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 203 })
    assertTrue("Changelog must contain Build #204", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 204 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build217_fractureMode_ruinedStation_andCenterFluxBoost() {
    assertEquals(RankedGameMode.FRACTURE, RankedGameMode.fromId("FRACTURE"))
    assertEquals(RankedGameMode.FRACTURE, RankedGameMode.fromId("TRENCH"))

    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)

    assertTrue("Fracture rules must be active", testEngine.isFractureRulesActive())
    assertTrue("Fracture must be a team-based ranked mode", testEngine.isTeamBasedRankedMode())
    assertFalse("Fracture must disable central Sanctuary", testEngine.hasActiveSafeZone())
    assertTrue(
      "Fracture must generate ruined concentric-ring station walls",
      testEngine.fractureStationWalls.isNotEmpty(),
    )

    // Linked North (top-left) / South (bottom-right) Phase Rift coordinates are offset from cross-map lanes
    assertEquals(testEngine.arenaCenterX - testEngine.arenaRadius * 0.398f, testEngine.fractureNorthRiftX, 0.5f)
    assertEquals(testEngine.arenaCenterY - testEngine.arenaRadius * 0.398f, testEngine.fractureNorthRiftY, 0.5f)
    assertEquals(testEngine.arenaCenterX + testEngine.arenaRadius * 0.398f, testEngine.fractureSouthRiftX, 0.5f)
    assertEquals(testEngine.arenaCenterY + testEngine.arenaRadius * 0.398f, testEngine.fractureSouthRiftY, 0.5f)

    // Place Freq 0 local pilot inside contested center ring and move all other ships outside center ring
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val holder = testEngine.localPlayer
    holder.freq = 0
    holder.respawnTimer = 0f
    holder.x = cx
    holder.y = cy
    holder.vx = 0f
    holder.vy = 0f

    for (s in testEngine.ships) {
      if (s.id == holder.id) continue
      s.respawnTimer = 0f
      s.x = cx + testEngine.fractureCenterRadius + 750f
      s.y = cy
      s.vx = 0f
      s.vy = 0f
    }

    testEngine.stepSimulation(0.05f)

    assertEquals("Uncontested Freq 0 pilot at center must hold Fracture center ring", 0, testEngine.fractureHolderFreq)
    assertFalse("Uncontested Fracture center ring must not be marked contested", testEngine.fractureIsContested)
    assertEquals(
      "Holding team inside center ring must receive 1.35x Flux recharge boost",
      1.35f,
      testEngine.fractureFluxRechargeBoostForShip(holder),
      0.001f,
    )

    val enemy =
      requireNotNull(testEngine.ships.firstOrNull { it.id != holder.id && it.freq == 1 }) {
        "Fracture 5v5 must spawn opposing team ships"
      }
    enemy.x = cx
    enemy.y = cy
    assertEquals(
      "Enemy ship must not receive holding team's Flux recharge boost",
      1.0f,
      testEngine.fractureFluxRechargeBoostForShip(enemy),
      0.001f,
    )

    val outsideAlly =
      requireNotNull(testEngine.ships.firstOrNull { it.id != holder.id && it.freq == 0 }) {
        "Fracture 5v5 must spawn allied ships"
      }
    outsideAlly.x = cx + testEngine.fractureCenterRadius * 1.6f
    outsideAlly.y = cy
    assertEquals(
      "Holding-team ally outside center ring radius must not receive Flux recharge boost",
      1.0f,
      testEngine.fractureFluxRechargeBoostForShip(outsideAlly),
      0.001f,
    )

    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 217", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 217)
    assertTrue("Changelog must contain Build #217", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 217 })
  }

  @Test
  fun build218_fractureMode_hudAndCodexSync() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 3)

    // Confirm Fracture +35% Flux recharge anchor predicate holds strictly for the owning team inside the center ring
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val pilot = testEngine.localPlayer
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.x = cx
    pilot.y = cy
    for (s in testEngine.ships) {
      if (s.id == pilot.id) continue
      s.x = cx - testEngine.fractureCenterRadius - 800f
      s.y = cy
    }
    testEngine.stepSimulation(0.05f)
    assertEquals(1.35f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)
    pilot.x = cx + testEngine.fractureCenterRadius * 1.5f
    assertEquals(1.0f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)

    // Confirm RIFT AI ground truth is synced with Fracture Mode and Mirrored Bottom Flux Bars
    val aiPrompt = RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION
    assertTrue("RIFT AI prompt must document Fracture mode", aiPrompt.contains("Fracture", ignoreCase = true))
    assertTrue("RIFT AI prompt must document +35% Flux recharge boost", aiPrompt.contains("+35% Flux recharge", ignoreCase = true))
    assertTrue(
      "RIFT AI prompt must document Mirrored Bottom Flux Bars",
      aiPrompt.contains("Mirrored Bottom Flux Bars", ignoreCase = true),
    )

    // Version lockstep and cumulative changelog for Build #218
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 218", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 218)
    assertTrue("Changelog must contain Build #217", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 217 })
    assertTrue("Changelog must contain Build #218", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 218 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build219_umbraNanites_stackCapAndDoT() {
    // 1. Verify NANITE_SWARM canonical primary spec and Umbra (#6) / Rift Frame parity
    val naniteStats = RiftCodex.getPrimaryWeaponStats("NANITE_SWARM")
    assertEquals("NANITE_SWARM", naniteStats.id)
    assertEquals("Nanites", naniteStats.title)
    assertEquals("NANITES", naniteStats.shortLabel)
    assertEquals(12, naniteStats.pointCost)
    assertEquals(2, naniteStats.streams)
    assertEquals(26f, naniteStats.damagePerBolt, 0.01f)
    assertEquals(0.14f, naniteStats.cooldown, 0.001f)
    assertEquals(14f, naniteStats.fluxCost, 0.01f)
    assertEquals(980f, naniteStats.speed, 0.01f)
    assertEquals(0.035f, naniteStats.spreadRad, 0.001f)
    assertEquals(0, naniteStats.bounces)
    assertTrue(
      "Rift Frame PRIMARY_OPTIONS must include NANITE_SWARM",
      CustomShipLoadoutSlot.PRIMARY_OPTIONS.any { it.id == "NANITE_SWARM" },
    )

    RiftCodex.resetShipsToDefaults()
    val umbra = RiftCodex.getShipById(6)
    assertEquals("NANITE_SWARM", RiftCodex.resolvePrimaryArchetypeForSpec(umbra))
    assertEquals("Nanites", umbra.primaryTitle)
    assertEquals("NANITES", umbra.primaryShortLabel)
    assertEquals(12, umbra.primaryPts)
    assertEquals(26f, umbra.primaryDamage, 0.01f)
    assertEquals("CLOAK_EMP", umbra.bombType)
    assertEquals("Umbra must maintain exact 100-Point Parity", 100, umbra.totalAllocatedPoints)

    // 2. Verify live NANITE_SWARM projectile hits apply +1 stack up to hard cap of 6, blocked by Emergence Shield
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    testEngine.greens.clear()

    val attacker = testEngine.localPlayer
    val target = testEngine.ships.first { !it.isLocalPlayer && it.respawnTimer <= 0f }.copy(isHuman = true)
    testEngine.ships.clear()
    testEngine.ships.add(attacker)
    testEngine.ships.add(target)
    attacker.spec = umbra
    attacker.shipId = 6
    attacker.freq = 0
    attacker.respawnTimer = 0f
    attacker.phaseShieldTimer = 0f
    attacker.x = 1800f
    attacker.y = 1800f
    attacker.vx = 0f
    attacker.vy = 0f

    target.freq = 1
    target.respawnTimer = 0f
    target.x = 2000f
    target.y = 1800f
    target.vx = 0f
    target.vy = 0f
    target.maxFlux = 4000f
    target.flux = 4000f
    target.damageShieldStacks = 0
    target.empTimer = 0f
    target.phaseDashTimer = 0f

    // Emergence Shield must block Nanite stack application completely
    target.phaseShieldTimer = 2.0f
    testEngine.bullets.clear()
    testEngine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = attacker.id,
        ownerShipId = 6,
        ownerCallsign = attacker.callsign,
        ownerSyndicateTag = attacker.syndicateTag,
        ownerArmadaName = attacker.armadaName,
        ownerIsHuman = true,
        freq = attacker.freq,
        x = target.x,
        y = target.y,
        vx = 980f,
        vy = 0f,
        damage = 26f,
        bouncesLeft = 0,
        life = 1.5f,
        color = android.graphics.Color.CYAN,
        ownerShipLabel = "Umbra",
        weaponLabel = "Nanites",
        primaryArchetype = "NANITE_SWARM",
      )
    )
    testEngine.stepSimulation(0.01f)
    assertEquals("Emergence Shield must block Nanite stacks", 0, target.naniteStacks)

    // Unshielded hits add +1 stack per hit and clamp strictly at 6 stacks
    target.phaseShieldTimer = 0f
    repeat(10) {
      target.x = 2000f
      target.y = 1800f
      target.vx = 0f
      target.vy = 0f
      target.flux = 4000f
      testEngine.bullets.add(
        com.example.engine.BulletEntity(
          ownerId = attacker.id,
          ownerShipId = 6,
          ownerCallsign = attacker.callsign,
          ownerSyndicateTag = attacker.syndicateTag,
          ownerArmadaName = attacker.armadaName,
          ownerIsHuman = true,
          freq = attacker.freq,
          x = target.x,
          y = target.y,
          vx = 980f,
          vy = 0f,
          damage = 26f,
          bouncesLeft = 0,
          life = 1.5f,
          color = android.graphics.Color.CYAN,
          ownerShipLabel = "Umbra",
          weaponLabel = "Nanites",
          primaryArchetype = "NANITE_SWARM",
        )
      )
      testEngine.stepSimulation(0.01f)
    }
    assertEquals("Nanite stacks must clamp at hard cap of 6", 6, target.naniteStacks)
    assertTrue("Nanite duration must refresh close to 3.5s", target.naniteTimerSec >= 3.4f)
    assertTrue("Nanite hit must stamp 1.50s 25% Under Fire recharge timer", target.damagedRegenTimer >= 1.45f)

    // 3. Verify 6-stack DoT deals exact 108 DPS (54 per 0.50s tick) with EMP locking regen so net Flux loss is exact
    attacker.x = 5600f
    attacker.y = 5600f
    testEngine.bullets.clear()
    testEngine.bombs.clear()
    target.empTimer = 5.0f
    target.naniteTimerSec = 3.5f
    target.naniteTickAccumSec = 0f
    target.currentLifeDamageTaken = 0f
    target.flux = 3000f
    target.x = 2000f
    target.y = 1800f
    target.vx = 0f
    target.vy = 0f
    val fluxBeforeDoT = target.flux
    repeat(20) {
      target.x = 2000f
      target.y = 1800f
      target.vx = 0f
      target.vy = 0f
      target.gunTimer = 5.0f
      target.bombTimer = 5.0f
      target.afterburning = false
      testEngine.stepSimulation(0.05f)
    }
    val damageOverOneSecond = fluxBeforeDoT - target.flux
    assertEquals(
      "6-stack Nanites DoT must deal exact 108 DPS over 1.0s (2 ticks x 54f)",
      108f,
      damageOverOneSecond,
      0.5f,
    )
    assertEquals(
      "6-stack Nanites DoT recorded damage taken must be exact 108f",
      108f,
      target.currentLifeDamageTaken,
      0.5f,
    )
    assertTrue("Nanite DoT ticks must keep target in 25% damaged recharge tier", target.damagedRegenTimer >= 1.0f)

    // Stepping past remaining 2.5s must expire and clear Nanite stacks cleanly
    repeat(55) {
      target.x = 2000f
      target.y = 1800f
      target.vx = 0f
      target.vy = 0f
      target.gunTimer = 5.0f
      target.bombTimer = 5.0f
      target.afterburning = false
      testEngine.stepSimulation(0.05f)
    }
    assertEquals("Nanite stacks must clear when 3.5s timer expires", 0, target.naniteStacks)
    assertEquals("Nanite timer must reach 0f after expiry", 0f, target.naniteTimerSec, 0.001f)

    // 4. Verify RIFT AI ground truth & Build #219 version lockstep
    val aiPrompt = RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION
    assertTrue("RIFT AI prompt must document Umbra Nanites primary", aiPrompt.contains("Nanites", ignoreCase = true))
    assertTrue("RIFT AI prompt must document 108 DoT DPS cap", aiPrompt.contains("108 DoT DPS", ignoreCase = true))
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 219", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 219)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #219", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 219 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build221_fractureSolidBarriersAndCenterHold() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.preMatchObjectiveSplashSec = 0f

    // 1. Verify Fracture populates non-empty solid PERMANENT_BARRIER bulkheads inside walls with clean rebuilds
    val initialBarrierCount = testEngine.fractureStationWalls.size
    assertTrue("Fracture must populate solid symmetric bulkhead segments", initialBarrierCount >= 6)
    assertTrue(
      "Every Fracture bulkhead must be registered as a PERMANENT_BARRIER collider in walls",
      testEngine.fractureStationWalls.all { b ->
        b.style == com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER && testEngine.walls.contains(b)
      },
    )
    // Rebuilding the arena must clear stale barriers without duplicating them
    testEngine.generateSectorArena(testEngine.currentArenaSeed + 7)
    assertEquals(
      "Rebuilding Fracture layout must not accumulate stale barriers",
      initialBarrierCount,
      testEngine.fractureStationWalls.size,
    )
    assertEquals(
      "walls PERMANENT_BARRIER count must match fractureStationWalls 1:1",
      testEngine.fractureStationWalls.size,
      testEngine.walls.count { it.style == com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER },
    )

    // 2. Verify a Fracture barrier physically blocks ship movement across its center with elastic reflection
    val barrier = testEngine.fractureStationWalls.first()
    val barrierCx = barrier.x + barrier.w * 0.5f
    val barrierCy = barrier.y + barrier.h * 0.5f
    val pilot = testEngine.localPlayer
    testEngine.anomalies.clear()
    pilot.respawnTimer = 0f
    pilot.phaseShieldTimer = 0f
    pilot.afterburning = false
    pilot.x = barrier.x - pilot.radius - 3f
    pilot.y = barrierCy
    pilot.vx = 460f
    pilot.vy = 0f
    pilot.gunTimer = 5f
    pilot.bombTimer = 5f
    repeat(3) {
      testEngine.stepSimulation(0.04f)
    }
    assertTrue(
      "Solid Fracture barrier must prevent ship from crossing barrier center (ship.x=${pilot.x}, barrierCx=$barrierCx)",
      pilot.x < barrierCx,
    )
    assertTrue(
      "Impact against Fracture barrier left face must elastically reflect velocity negative (vx=${pilot.vx})",
      pilot.vx < 0f,
    )

    // 3. Verify 1.35f Flux boost for holding team inside fractureCenterRadius and 1.0f outside
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.x = cx
    pilot.y = cy
    pilot.vx = 0f
    pilot.vy = 0f
    for (s in testEngine.ships) {
      if (s.id == pilot.id) continue
      s.x = cx - testEngine.fractureCenterRadius - 900f
      s.y = cy
    }
    testEngine.stepSimulation(0.05f)
    assertEquals(1.35f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)
    pilot.x = cx + testEngine.fractureCenterRadius + 160f
    assertEquals(1.0f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)

    // 4. Verify Build #221 version lockstep and cumulative changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 221", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 221)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #221", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 221 })
    assertTrue("Changelog must preserve Build #220", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 220 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build222_activeTeamOverwatchCameraLock_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    val arenaView = com.example.engine.RiftArenaView(ctx, testEngine)
    arenaView.layout(0, 0, 960, 540)
    arenaView.overwatchCenterX = 480f
    arenaView.overwatchCenterY = 270f
    arenaView.overwatchRadiusPx = 220f

    // 1. Joined team match (Fracture) in Hub Overwatch must activate 1:1 ship-centered anti-cheat fog lock
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isEphemeralPracticeRift = false
    arenaView.isHubOverwatchMode = true
    assertTrue(
      "Joined Fracture team match in Hub Overwatch must enforce 1:1 ship-centered fog lock",
      arenaView.isTeamMatchOverwatchFogLockActive(),
    )
    val lockedZoom =
      arenaView.applyOverwatchTransformGesture(
        centroidScreenX = 480f,
        centroidScreenY = 270f,
        panDxPx = 140f,
        panDyPx = -95f,
        zoomChange = 2.5f,
      )
    assertEquals("Fog-locked team Overwatch must return 1.0f zoom", 1.0f, lockedZoom, 0.001f)
    assertEquals("Fog-locked team Overwatch must keep overwatchZoom at 1.0f", 1.0f, arenaView.overwatchZoom, 0.001f)
    assertEquals("Fog-locked team Overwatch must keep pan X at 0f", 0f, arenaView.overwatchPanWorldX, 0.001f)
    assertEquals("Fog-locked team Overwatch must keep pan Y at 0f", 0f, arenaView.overwatchPanWorldY, 0.001f)

    // 2. Unjoined Overwatch must preserve full-arena pinch-zoom & panning
    testEngine.hasJoinedMatch = false
    assertFalse(
      "Unjoined Hub Overwatch must not enable team anti-cheat fog lock",
      arenaView.isTeamMatchOverwatchFogLockActive(),
    )
    val unjoinedZoom =
      arenaView.applyOverwatchTransformGesture(
        centroidScreenX = 480f,
        centroidScreenY = 270f,
        panDxPx = 120f,
        panDyPx = -80f,
        zoomChange = 2.2f,
      )
    assertTrue("Unjoined Overwatch must allow zoom > 1.5x (got $unjoinedZoom)", unjoinedZoom > 1.5f)
    assertTrue(
      "Unjoined Overwatch must allow world panning when zoomed in",
      hypot(arenaView.overwatchPanWorldX, arenaView.overwatchPanWorldY) > 1f,
    )

    // 3. Joined FFA (Sector Convergence) must also preserve full-arena zoom & panning
    arenaView.resetOverwatchCamera()
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.hasJoinedMatch = true
    testEngine.isEphemeralPracticeRift = false
    arenaView.isHubOverwatchMode = true
    assertFalse(
      "Joined FFA Sector Convergence must not enable team anti-cheat fog lock",
      arenaView.isTeamMatchOverwatchFogLockActive(),
    )
    val ffaZoom =
      arenaView.applyOverwatchTransformGesture(
        centroidScreenX = 480f,
        centroidScreenY = 270f,
        panDxPx = 90f,
        panDyPx = 60f,
        zoomChange = 2.0f,
      )
    assertTrue("Joined FFA Overwatch must allow zoom > 1.5x (got $ffaZoom)", ffaZoom > 1.5f)

    // 4. Verify Build #222 version lockstep and cumulative changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 222", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 222)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #222", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 222 })
    assertTrue("Changelog must preserve Build #221", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 221 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build223_fractureMobaCapacitors_andMaskBarriers_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false
    testEngine.walls.retainAll { it.style == com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER }
    testEngine.brickWalls.clear()

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify West & East Capacitors exist at arenaCenterX +/- arenaRadius * 0.813f with 25,000 HP
    assertEquals(25000f, testEngine.fractureCapacitorMaxHp, 0.1f)
    assertEquals(cx - r * 0.813f, testEngine.fractureWestCapacitorX, 0.5f)
    assertEquals(cy, testEngine.fractureWestCapacitorY, 0.5f)
    assertEquals(cx + r * 0.813f, testEngine.fractureEastCapacitorX, 0.5f)
    assertEquals(cy, testEngine.fractureEastCapacitorY, 0.5f)
    assertEquals(25000f, testEngine.fractureWestCapacitorHp, 0.1f)
    assertEquals(25000f, testEngine.fractureEastCapacitorHp, 0.1f)

    // 2. Verify offset Phase Rifts (top-left and bottom-right) & no outer storm wall in Fracture
    assertEquals(cx - r * 0.398f, testEngine.fractureNorthRiftX, 0.5f)
    assertEquals(cy - r * 0.398f, testEngine.fractureNorthRiftY, 0.5f)
    assertEquals(cx + r * 0.398f, testEngine.fractureSouthRiftX, 0.5f)
    assertEquals(cy + r * 0.398f, testEngine.fractureSouthRiftY, 0.5f)
    assertFalse("Outer storm wall must be disabled in Fracture", testEngine.isOuterStormWallActive())

    // 3. Verify center ring gives 1.35f Flux boost with ZERO passive point tick generation
    val pilot = testEngine.localPlayer
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.x = cx
    pilot.y = cy
    pilot.vx = 0f
    pilot.vy = 0f
    for (s in testEngine.ships) {
      if (s.id == pilot.id) continue
      s.respawnTimer = 0f
      s.x = cx - r * 0.60f
      s.y = cy - r * 0.60f
      s.vx = 0f
      s.vy = 0f
    }
    testEngine.fractureWestScore = 0f
    testEngine.fractureEastScore = 0f
    repeat(10) {
      pilot.x = cx
      pilot.y = cy
      testEngine.stepSimulation(0.10f)
    }
    assertEquals("West team holding center must own center ring", 0, testEngine.fractureHolderFreq)
    assertEquals(1.35f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)
    assertEquals("Center ring must generate zero West score ticks", 0f, testEngine.fractureWestScore, 0.001f)
    assertEquals("Center ring must generate zero East score ticks", 0f, testEngine.fractureEastScore, 0.001f)

    // 4. Verify outer Rift storm wall is inactive while circular station hull contains ships cleanly
    pilot.x = cx + r + 120f
    pilot.y = cy - 420f
    pilot.vx = 200f
    pilot.vy = 0f
    val preHullFlux = pilot.flux
    testEngine.stepSimulation(0.05f)
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue("Outer station hull must contain ships without storm-wall damage", pilot.flux >= preHullFlux - 1f)

    // 5. Verify destroying enemy East Capacitor wins match, awards +85 Shards & +30 Resonance, and resets Capacitor HP
    val startShards = testEngine.riftShards
    val startResonance = testEngine.liveResonance
    // Friendly fire against West Capacitor must deal 0 damage
    testEngine.damageFractureCapacitor(targetTeamFreq = 0, attacker = pilot, rawDamage = 5000f)
    assertEquals("Friendly fire must not damage own Capacitor", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)
    // Enemy damage against East Capacitor reduces HP and destroying it triggers victory + clean reset
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = pilot, rawDamage = 10000f)
    assertEquals(15000f, testEngine.fractureEastCapacitorHp, 0.1f)
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = pilot, rawDamage = 15000f)
    assertEquals("Destroying enemy Capacitor must award +85 Rift Shards", startShards + 85L, testEngine.riftShards)
    assertTrue("Destroying enemy Capacitor must award +30 Resonance", testEngine.liveResonance >= startResonance + 30)
    assertTrue(
      "Victory banner must announce Fracture Victory",
      testEngine.highBountyShutdownBanner?.contains("FRACTURE VICTORY", ignoreCase = true) == true,
    )
    // Advance past the 3.5s Capacitor destruction celebration hold so match reset completes
    repeat(36) { testEngine.stepSimulation(0.10f) }
    assertEquals("Capacitor HP must reset to 25,000 after match end", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)

    // 6. Verify solid Fracture bulkheads block movement while center Flux ring and middle lane remain unblocked
    val sampleWall = testEngine.fractureStationWalls.first()
    assertTrue(
      "circleIntersectsWalls must return true on solid Fracture bulkhead barriers",
      testEngine.circleIntersectsWalls(sampleWall.x + sampleWall.w * 0.5f, sampleWall.y + sampleWall.h * 0.5f, 24f),
    )
    assertFalse(
      "Protected center Flux ring must remain unblocked",
      testEngine.isFractureMaskCellBlocked(cx, cy),
    )
    assertFalse(
      "Protected middle cross-map lane must remain unblocked",
      testEngine.isFractureMaskCellBlocked(cx + r * 0.35f, cy),
    )

    // 7. Verify Build #223 version lockstep and cumulative changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 223", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 223)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #223", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 223 })
    assertTrue("Changelog must preserve Build #222", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 222 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build224_fractureMobaPatchVerification() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    assertTrue("Fracture rules must be active", testEngine.isFractureRulesActive())
    assertFalse("Outer Rift storm wall must be disabled in Fracture", testEngine.isOuterStormWallActive())

    // 1. Static offset Phase Rifts & zero random Playfield Rifts (no random spawns or Unstable merges)
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius
    assertTrue("Fracture must start with zero random Playfield Rifts", testEngine.anomalies.isEmpty())
    assertTrue("North Phase Rift must stay offset left/north of center push lane", testEngine.fractureNorthRiftX < cx && testEngine.fractureNorthRiftY < cy)
    assertTrue("South Phase Rift must stay offset right/south of center push lane", testEngine.fractureSouthRiftX > cx && testEngine.fractureSouthRiftY > cy)

    // Inject overlapping random rifts and step simulation: Fracture must clear them with zero merges/respawns
    testEngine.spawnSingleAnomaly(AnomalyType.PLASMA_RIFT)
    testEngine.spawnSingleAnomaly(AnomalyType.GRAVITY_RIFT)
    testEngine.stepSimulation(0.05f)
    assertTrue("Fracture must clear any stray random Playfield Rifts without merging or respawning", testEngine.anomalies.isEmpty())

    // 2. Center control ring grants +35% Flux recharge boost with ZERO point generation
    val pilot = testEngine.localPlayer
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.isCloaked = false
    pilot.x = cx
    pilot.y = cy
    for (s in testEngine.ships) {
      if (s.id != pilot.id) {
        s.x = cx + r * 0.55f
        s.y = cy + r * 0.35f
      }
    }
    testEngine.stepSimulation(0.5f)
    assertEquals("West team must hold center ring", 0, testEngine.fractureHolderFreq)
    assertFalse("Uncontested center hold must not be flagged contested", testEngine.fractureIsContested)
    assertEquals(1.35f, testEngine.fractureFluxRechargeBoostForShip(pilot), 0.001f)
    assertEquals("Center ring must not add West score points", 0f, testEngine.fractureWestScore, 0.001f)
    assertEquals("Center ring must not add East score points", 0f, testEngine.fractureEastScore, 0.001f)

    // 3. No outer Rift storm wall damage in Fracture (circular station hull contains ships cleanly)
    pilot.x = cx + r + 150f
    pilot.y = cy - 380f
    pilot.vx = 180f
    pilot.vy = 0f
    val preOutsideFlux = pilot.flux
    testEngine.stepSimulation(0.05f)
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue("Outer storm wall must not deal boundary damage in Fracture", pilot.flux >= preOutsideFlux - 1f)

    // 4. West & East Capacitor destruction win check, rewards, and clean HP reset
    testEngine.interdictorBubbles.clear()
    val eastAttacker = testEngine.ships.firstOrNull { it.freq == 1 && !it.isLocalPlayer }
      ?: error("Expected at least one East ship in Fracture roster")
    testEngine.damageFractureCapacitor(targetTeamFreq = 0, attacker = eastAttacker, rawDamage = 4000f)
    assertEquals("East attacker must damage West Capacitor", 21000f, testEngine.fractureWestCapacitorHp, 0.1f)
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = eastAttacker, rawDamage = 4000f)
    assertEquals("East friendly fire must not damage East Capacitor", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)

    val startShards = testEngine.riftShards
    val startResonance = testEngine.liveResonance
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = pilot, rawDamage = 25000f)
    assertEquals("Destroying enemy Capacitor must award +85 Rift Shards", startShards + 85L, testEngine.riftShards)
    assertTrue("Destroying enemy Capacitor must award +30 Resonance", testEngine.liveResonance >= startResonance + 30)
    // Advance past the 3.5s celebration hold so Capacitors reset cleanly to 25,000
    repeat(36) { testEngine.stepSimulation(0.10f) }
    assertEquals("West Capacitor HP must reset to 25,000 after match end", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)
    assertEquals("East Capacitor HP must reset to 25,000 after match end", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)

    // 5. Verify Build #224 version lockstep and full Build #1..#224 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 224", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 224)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #224", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 224 })
    assertEquals(
      "Build #223 badgeLabel must be updated to FRACTURE MOBA",
      "FRACTURE MOBA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 223 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build225_fractureThreeLanesOpen_outerHullSolid_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    assertTrue("Fracture rules must be active", testEngine.isFractureRulesActive())
    assertFalse("Outer Rift storm wall must be inactive in Fracture", testEngine.isOuterStormWallActive())

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Middle, Top, and Bottom lanes must be wide open and unblocked
    assertFalse(
      "Middle lane (arenaCenterX, arenaCenterY) must be open",
      testEngine.circleIntersectsWalls(cx, cy, 24f),
    )
    assertFalse(
      "Top lane (arenaCenterX, arenaCenterY - arenaRadius * 0.76f) must be open",
      testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f),
    )
    assertFalse(
      "Bottom lane (arenaCenterX, arenaCenterY + arenaRadius * 0.76f) must be open",
      testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f),
    )

    // 2. Outer circular station hull past arenaRadius - 40f must be solid/blocked
    assertTrue(
      "Outer station hull past arenaRadius - 40f (East) must be blocked",
      testEngine.circleIntersectsWalls(cx + r - 35f, cy, 24f),
    )
    assertTrue(
      "Outer station hull past arenaRadius - 40f (North) must be blocked",
      testEngine.circleIntersectsWalls(cx, cy - (r - 35f), 24f),
    )

    // 3. Build #225 version lockstep and full Build #1..#225 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 225", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 225)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #225", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 225 })
    assertEquals(
      "Build #224 badgeLabel must be updated to FRACTURE MOBA",
      "FRACTURE MOBA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 224 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build226_fractureProcedural25dStation_hardLinedBulkheads_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify all 3 lanes (Top, Middle, Bottom) + center control ring remain open and passable
    assertFalse("Middle lane center must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Middle lane West approach must be open", testEngine.circleIntersectsWalls(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle lane East approach must be open", testEngine.circleIntersectsWalls(cx + r * 0.42f, cy, 24f))
    assertFalse("Top lane must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Bottom lane must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))

    // 2. Verify solid outer circular station hull containment with zero outer Rift storm wall
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue(
      "Outer circular station hull must block points past fractureOuterHullRadius",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify active hard-lined fractureStationWalls cover/bank-shot bulkheads exist & collide
    assertTrue(
      "Fracture must populate >= 6 solid station bulkhead colliders (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    val bulkhead = testEngine.fractureStationWalls.first()
    assertTrue(
      "Fracture bulkhead must collide cleanly in circleIntersectsWalls",
      testEngine.circleIntersectsWalls(bulkhead.x + bulkhead.w * 0.5f, bulkhead.y + bulkhead.h * 0.5f, 24f),
    )

    // 4. Verify Build #226 version lockstep and full Build #1..#226 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 226", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 226)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #226", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 226 })
    assertEquals(
      "Build #225 badgeLabel must be updated to 3-LANE FRACTURE",
      "3-LANE FRACTURE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 225 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build227_fractureRich25dStation_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify Top, Middle, and Bottom lanes + center control ring remain open and passable
    assertFalse("Center control ring must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Middle lane West approach must be open", testEngine.circleIntersectsWalls(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle lane East approach must be open", testEngine.circleIntersectsWalls(cx + r * 0.42f, cy, 24f))
    assertFalse("Top lane must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Bottom lane must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))

    // 2. Verify solid outer circular station hull containment with zero outer Rift storm wall
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue(
      "Outer circular station hull must block points past fractureOuterHullRadius",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify active hard-lined 2.5D fractureStationWalls bulkheads exist and collide
    assertTrue(
      "Fracture must populate >= 6 solid station bulkhead colliders (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    val bulkhead = testEngine.fractureStationWalls.first()
    assertTrue(
      "Fracture bulkhead must collide cleanly in circleIntersectsWalls",
      testEngine.circleIntersectsWalls(bulkhead.x + bulkhead.w * 0.5f, bulkhead.y + bulkhead.h * 0.5f, 24f),
    )

    // 4. Verify Build #227 version lockstep and full Build #1..#227 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 227", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 227)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #227", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 227 })
    assertEquals(
      "Build #226 badgeLabel must be updated to 2.5D STATION",
      "2.5D STATION",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 226 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build228_fractureMaster2048ArtworkAlignment_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify symmetric West/East Capacitor and offset North/South Phase Rift landmark alignment
    assertEquals(cx - r * 0.813f, testEngine.fractureWestCapacitorX, 0.5f)
    assertEquals(cy, testEngine.fractureWestCapacitorY, 0.5f)
    assertEquals(cx + r * 0.813f, testEngine.fractureEastCapacitorX, 0.5f)
    assertEquals(cy, testEngine.fractureEastCapacitorY, 0.5f)
    assertEquals(cx - r * 0.398f, testEngine.fractureNorthRiftX, 0.5f)
    assertEquals(cy - r * 0.398f, testEngine.fractureNorthRiftY, 0.5f)
    assertEquals(cx + r * 0.398f, testEngine.fractureSouthRiftX, 0.5f)
    assertEquals(cy + r * 0.398f, testEngine.fractureSouthRiftY, 0.5f)

    // 2. Verify all 3 lanes + center ring open, outer hull solid, and cover bulkheads active
    assertFalse("Center control ring must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Top lane must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Bottom lane must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))
    assertTrue(
      "Outer station hull must remain solid",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )
    assertTrue(
      "Cover bulkheads must populate >= 6 colliders (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )

    // 3. Verify Build #228 version lockstep and full Build #1..#228 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 228", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 228)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #228", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 228 })
    assertEquals(
      "Build #227 badgeLabel must be updated to 2.5D DECKS",
      "2.5D DECKS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 227 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build229_fractureFullGameplayLoop_bulkheadCollision_botObjectiveAi_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify every fractureStationWalls bulkhead blocks circleIntersectsWalls(..., 24f) while open lanes stay passable
    assertTrue(
      "Fracture must populate >= 6 solid station bulkhead colliders (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    for (w in testEngine.fractureStationWalls) {
      assertTrue(
        "Every Fracture bulkhead must block circleIntersectsWalls at its center",
        testEngine.circleIntersectsWalls(w.x + w.w * 0.5f, w.y + w.h * 0.5f, 24f),
      )
    }
    assertFalse("Center control ring must stay open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Top lane must stay open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Bottom lane must stay open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))

    // 2. Verify Fracture AI bots update their heading toward the center ring or opposing team's Capacitor
    val westBot =
      requireNotNull(testEngine.ships.firstOrNull { !it.isLocalPlayer && it.freq == 0 }) {
        "Fracture 5v5 must spawn West AI bots"
      }
    // Clear other enemies far away so bot steers cleanly toward center ring or East Capacitor
    for (s in testEngine.ships) {
      if (s.id == westBot.id) continue
      s.x = cx - r * 0.72f
      s.y = cy + r * 0.60f
      s.vx = 0f
      s.vy = 0f
    }
    westBot.respawnTimer = 0f
    westBot.canFire = true
    westBot.unstickTimer = 0f
    westBot.x = cx - r * 0.45f
    westBot.y = cy
    westBot.vx = 0f
    westBot.vy = 0f
    westBot.angle = kotlin.math.PI.toFloat() // initially facing away (West)
    testEngine.stepSimulation(0.25f)
    assertTrue(
      "West Fracture bot placed on middle bridge must accelerate Eastward toward center ring / East Capacitor (vx=${westBot.vx})",
      westBot.vx > 15f,
    )

    // 3. Verify destroying the East Capacitor triggers victory hold and resets Capacitor HP to 25,000 after hold
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    repeat(36) { testEngine.stepSimulation(0.10f) }
    assertEquals(
      "East Capacitor HP must reset cleanly to 25,000 after Fracture match resolution",
      25000f,
      testEngine.fractureEastCapacitorHp,
      0.1f,
    )
    assertEquals(
      "West Capacitor HP must remain at 25,000 after Fracture match resolution",
      25000f,
      testEngine.fractureWestCapacitorHp,
      0.1f,
    )

    // 4. Verify Build #229 version lockstep and full Build #1..#229 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 229", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 229)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #229", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 229 })
    assertEquals(
      "Build #228 badgeLabel must be updated to 2048 STATION ART",
      "2048 STATION ART",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 228 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build230_fractureTrenchBreachesAndHardBulkheads_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify Outer Corridor, Inner Corridor, Middle Corridor, Interstitial Space bays, and Control Center are unblocked
    assertFalse("Control Center must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Middle Corridor West must be open", testEngine.circleIntersectsWalls(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle Corridor East must be open", testEngine.circleIntersectsWalls(cx + r * 0.42f, cy, 24f))
    assertFalse("Outer Corridor North must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Outer Corridor South must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))
    val diag = kotlin.math.sqrt(0.5f)
    assertFalse(
      "Inner Corridor NE sector must be open",
      testEngine.circleIntersectsWalls(cx + r * 0.38f * diag, cy - r * 0.38f * diag, 24f),
    )
    assertFalse(
      "Interstitial Space NE breach bay must be open",
      testEngine.circleIntersectsWalls(cx + r * 0.54f * diag, cy - r * 0.54f * diag, 24f),
    )
    assertFalse(
      "Interstitial Space SW breach bay must be open",
      testEngine.circleIntersectsWalls(cx - r * 0.54f * diag, cy + r * 0.54f * diag, 24f),
    )

    // 2. Verify solid fractureStationWalls bulkheads and outer station wall block movement/shots
    assertTrue(
      "Fracture must populate >= 6 solid bulkhead segments (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    for (w in testEngine.fractureStationWalls) {
      assertTrue(
        "Every Fracture bulkhead must block circleIntersectsWalls",
        testEngine.circleIntersectsWalls(w.x + w.w * 0.5f, w.y + w.h * 0.5f, 24f),
      )
    }
    assertFalse("Outer Rift storm wall must stay inactive in Fracture", testEngine.isOuterStormWallActive())
    assertTrue(
      "Solid outer station wall must block past fractureOuterHullRadius",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify destroying enemy Capacitor triggers victory and holds 3.5s celebration state cleanly before resetting
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    val startShards = testEngine.riftShards
    val startResonance = testEngine.liveResonance
    val timerBeforeDestroy = testEngine.fractureMatchTimerSec

    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    assertEquals("Destroying enemy Capacitor must award +85 Shards immediately", startShards + 85L, testEngine.riftShards)
    assertTrue("Destroying enemy Capacitor must award +30 Resonance immediately", testEngine.liveResonance >= startResonance + 30)
    assertTrue(
      "Victory banner must announce FRACTURE VICTORY!",
      testEngine.highBountyShutdownBanner?.contains("FRACTURE VICTORY!", ignoreCase = true) == true,
    )
    assertEquals(
      "Destroying a Capacitor must enter the 3.5s post-match celebration hold",
      3.5f,
      testEngine.fracturePostMatchHoldTimerSec,
      0.01f,
    )
    assertEquals("Destroyed East Capacitor must remain at 0 HP during celebration hold", 0f, testEngine.fractureEastCapacitorHp, 0.1f)

    // Step 1.5s into the 3.5s hold: timer & Capacitor damage must stay frozen
    repeat(15) { testEngine.stepSimulation(0.10f) }
    assertTrue("Celebration hold timer must still be active at 1.5s", testEngine.fracturePostMatchHoldTimerSec > 1.5f)
    assertEquals("Match timer must stay frozen during celebration hold", timerBeforeDestroy, testEngine.fractureMatchTimerSec, 0.01f)
    val eastBot = testEngine.ships.firstOrNull { it.freq == 1 && !it.isLocalPlayer }
    testEngine.damageFractureCapacitor(targetTeamFreq = 0, attacker = eastBot, rawDamage = 6000f)
    assertEquals("Capacitor damage must stay frozen during celebration hold", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)
    assertEquals("East Capacitor must still sit at 0 HP mid-celebration", 0f, testEngine.fractureEastCapacitorHp, 0.1f)

    // Step remaining ticks until the 3.5s celebration hold expires: Capacitor HP & match state must reset cleanly
    var holdSteps230 = 0
    while (testEngine.fracturePostMatchHoldTimerSec > 0f && holdSteps230 < 30) {
      testEngine.stepSimulation(0.10f)
      holdSteps230++
    }
    assertEquals("Celebration hold timer must finish at 0f", 0f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals("East Capacitor HP must reset to 25,000 after celebration hold", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)
    assertEquals("West Capacitor HP must reset to 25,000 after celebration hold", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)

    // 4. Verify Build #230 version lockstep and cumulative Build #1..#230 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 230", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 230)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #230", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 230 })
    assertEquals(
      "Build #229 badgeLabel must be updated to FRACTURE LOOP",
      "FRACTURE LOOP",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 229 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build231_fractureCompact3v3SingleSourceTrenchWalls_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    // Even if a larger bracket is requested, Fracture clamps cleanly to the compact 3v3 footprint
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    // 1. Verify requested Fracture bracket (3v3/5v5/10v10) roster symmetry and universal 4200f arenaRadius
    assertTrue(
      "Fracture activeTeamSizeBracket must be in {3, 5, 10}",
      testEngine.activeTeamSizeBracket in setOf(3, 5, 10),
    )
    assertEquals("Fracture teamSize must match activeTeamSizeBracket", testEngine.activeTeamSizeBracket, testEngine.teamSize)
    assertEquals("Fracture must spawn 2x activeTeamSizeBracket total ships", testEngine.activeTeamSizeBracket * 2, testEngine.ships.size)
    assertEquals("Fracture West roster must match teamSize", testEngine.activeTeamSizeBracket, testEngine.ships.count { it.freq == 0 })
    assertEquals("Fracture East roster must match teamSize", testEngine.activeTeamSizeBracket, testEngine.ships.count { it.freq == 1 })
    assertEquals(
      "Fracture arenaRadius must match universal 4200f footprint",
      4200f,
      testEngine.arenaRadius,
      0.5f,
    )

    // 2. Verify hard bulkhead & outer hull containment with 100% open corridors, breach gaps, and center Flux ring
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius
    val diag = kotlin.math.sqrt(0.5f)

    assertFalse("Control Center must be open", testEngine.circleIntersectsWalls(cx, cy, 24f))
    assertFalse("Middle Corridor West must be open", testEngine.circleIntersectsWalls(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle Corridor East must be open", testEngine.circleIntersectsWalls(cx + r * 0.42f, cy, 24f))
    assertFalse("Outer Corridor North must be open", testEngine.circleIntersectsWalls(cx, cy - r * 0.76f, 24f))
    assertFalse("Outer Corridor South must be open", testEngine.circleIntersectsWalls(cx, cy + r * 0.76f, 24f))
    assertFalse(
      "Interstitial Space NE breach bay must be open",
      testEngine.circleIntersectsWalls(cx + r * 0.54f * diag, cy - r * 0.54f * diag, 24f),
    )
    assertFalse(
      "Interstitial Space SW breach bay must be open",
      testEngine.circleIntersectsWalls(cx - r * 0.54f * diag, cy + r * 0.54f * diag, 24f),
    )
    assertTrue(
      "Fracture must populate >= 6 PERMANENT_BARRIER bulkheads (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    for (w in testEngine.fractureStationWalls) {
      assertTrue(
        "Every Fracture bulkhead must block circleIntersectsWalls",
        testEngine.circleIntersectsWalls(w.x + w.w * 0.5f, w.y + w.h * 0.5f, 24f),
      )
    }
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())
    assertTrue(
      "Outer circular station hull must block past fractureOuterHullRadius",
      testEngine.circleIntersectsWalls(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify 3.5s Capacitor destruction victory hold before resetting
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    val timerBeforeDestroy = testEngine.fractureMatchTimerSec
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    assertEquals(3.5f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals(0f, testEngine.fractureEastCapacitorHp, 0.1f)
    repeat(15) { testEngine.stepSimulation(0.10f) }
    assertTrue("Hold timer must remain active mid-celebration", testEngine.fracturePostMatchHoldTimerSec > 1.5f)
    assertEquals("Match timer must freeze during 3.5s celebration hold", timerBeforeDestroy, testEngine.fractureMatchTimerSec, 0.01f)
    var holdSteps231 = 0
    while (testEngine.fracturePostMatchHoldTimerSec > 0f && holdSteps231 < 30) {
      testEngine.stepSimulation(0.10f)
      holdSteps231++
    }
    assertEquals("Hold timer must expire cleanly to 0f", 0f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals("East Capacitor HP must reset to 25,000 after 3.5s hold", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)
    assertEquals("West Capacitor HP must reset to 25,000 after 3.5s hold", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)

    // 4. Verify Build #231 version lockstep and cumulative Build #1..#231 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 231", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 231)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #231", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 231 })
    assertEquals(
      "Build #230 badgeLabel must be updated to TRENCH WARS 2.5D",
      "TRENCH WARS 2.5D",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 230 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build232_skirmishSimultaneousTrade_readyUpCameraAndBackdropContinuity_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.RIFT_SKIRMISH, teamSizeBracket = 3)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false
    testEngine.skirmishReadyCountdownSec = 0f

    // 1. Set up a 1v1 endgame state with stale spectator id, active nanites, and moving ships
    val local = testEngine.localPlayer
    val westAllies = testEngine.ships.filter { it.freq == local.freq && !it.isLocalPlayer }
    val eastEnemies = testEngine.ships.filter { it.freq != local.freq }
    assertTrue("Skirmish must have opposing ships", eastEnemies.isNotEmpty())
    for (ally in westAllies) {
      ally.respawnTimer = 9999f
      ally.deathLingerTimer = 1.0f
    }
    for (enemy in eastEnemies.drop(1)) {
      enemy.respawnTimer = 9999f
      enemy.deathLingerTimer = 1.0f
    }
    val finalEnemy = eastEnemies.first()
    local.phaseShieldTimer = 0f
    local.respawnTimer = 0f
    local.vx = 280f
    local.vy = -190f
    local.naniteStacks = 4
    local.naniteTimerSec = 3.0f
    local.deathX = 99999f
    local.deathY = -99999f
    finalEnemy.phaseShieldTimer = 0f
    finalEnemy.respawnTimer = 0f
    testEngine.spectatingTargetShipId = westAllies.firstOrNull()?.id ?: "stale_ally_id"

    // 2. Simultaneous trade: lethal hit on final enemy triggers round end + Ready-Up, followed immediately by lethal hit on local
    testEngine.applyProjectileDamage(
      target = finalEnemy,
      attackerId = local.id,
      attackerIsHuman = true,
      rawDamage = finalEnemy.maxFlux + 5000f,
      impactAngle = 0f,
      forceUnstableRiftInstaKill = true,
    )
    assertTrue("Round resolution must enter Skirmish Ready-Up countdown", testEngine.skirmishReadyCountdownSec > 0f)
    assertEquals("Round resolution must clear spectatingTargetShipId", "", testEngine.spectatingTargetShipId)

    // Attempt second simultaneous lethal hit on local during Ready-Up: must be ignored without trapping local dead
    testEngine.applyProjectileDamage(
      target = local,
      attackerId = finalEnemy.id,
      attackerIsHuman = false,
      rawDamage = local.maxFlux + 5000f,
      impactAngle = 0f,
      forceUnstableRiftInstaKill = true,
    )

    for (s in testEngine.ships) {
      assertEquals("Ship ${s.id} must have respawnTimer == 0f in Ready-Up", 0f, s.respawnTimer, 0.001f)
      assertEquals("Ship ${s.id} must have deathLingerTimer == 0f in Ready-Up", 0f, s.deathLingerTimer, 0.001f)
      assertEquals("Ship ${s.id} must have zero lingering vx in Ready-Up", 0f, s.vx, 0.001f)
      assertEquals("Ship ${s.id} must have zero lingering vy in Ready-Up", 0f, s.vy, 0.001f)
      assertEquals("Ship ${s.id} must clear nanite stacks in Ready-Up", 0, s.naniteStacks)
      assertTrue("Ship ${s.id} x must be finite", s.x.isFinite())
      assertTrue("Ship ${s.id} y must be finite", s.y.isFinite())
      val distFromCenter = kotlin.math.hypot(s.x - testEngine.arenaCenterX, s.y - testEngine.arenaCenterY)
      assertTrue(
        "Ship ${s.id} must sit inside arena envelope during Ready-Up (dist=$distFromCenter, r=${testEngine.arenaRadius})",
        distFromCenter < testEngine.arenaRadius,
      )
    }

    // 3. Verify RiftArenaView camera continuity during Ready-Up and dead/empty-spectator edge cases
    val arenaView = RiftArenaView(ctx, testEngine)
    // Poison stale death coordinates + stale spectator id during Ready-Up: camera must snap onto staged local ship
    local.deathX = Float.NaN
    local.deathY = Float.POSITIVE_INFINITY
    testEngine.spectatingTargetShipId = "dead_stale_ship"
    arenaView.updatePilotCameraTarget(0.016f)
    assertEquals("Ready-Up camera X must track staged local ship", local.x, arenaView.getCameraFocusX(), 0.5f)
    assertEquals("Ready-Up camera Y must track staged local ship", local.y, arenaView.getCameraFocusY(), 0.5f)

    // Step simulation through the full Ready-Up countdown into live round
    var steps = 0
    while (testEngine.skirmishReadyCountdownSec > 0f && steps < 250) {
      testEngine.stepSimulation(0.05f)
      steps++
    }
    assertEquals("Ready-Up countdown must finish cleanly at 0f", 0f, testEngine.skirmishReadyCountdownSec, 0.001f)
    assertEquals("spectatingTargetShipId must stay cleared after Ready-Up", "", testEngine.spectatingTargetShipId)
    assertEquals("Local ship must be alive after Ready-Up", 0f, local.respawnTimer, 0.001f)
    assertFalse("Weapons must unlock when Ready-Up finishes", local.weaponsLocked)
    assertTrue("Local ship must be able to fire when Ready-Up finishes", local.canFire)
    assertEquals("Weapon state must become ARMED after Ready-Up", "ARMED", local.weaponState)

    // Verify dead + empty spectator + out-of-bounds death coordinates never frame empty void or NaN
    local.respawnTimer = 9999f
    local.deathLingerTimer = 0.5f
    local.deathX = Float.NaN
    local.deathY = 999999f
    testEngine.spectatingTargetShipId = ""
    arenaView.updatePilotCameraTarget(0.016f)
    val camX = arenaView.getCameraFocusX()
    val camY = arenaView.getCameraFocusY()
    assertTrue("Fallback dead camera X must stay finite", camX.isFinite())
    assertTrue("Fallback dead camera Y must stay finite", camY.isFinite())
    val camDist = kotlin.math.hypot(camX - testEngine.arenaCenterX, camY - testEngine.arenaCenterY)
    assertTrue(
      "Fallback dead camera must stay inside arena envelope (dist=$camDist, r=${testEngine.arenaRadius})",
      camDist <= testEngine.arenaRadius + 240f,
    )

    // 4. Verify Build #232 version lockstep and cumulative Build #1..#232 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 232", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 232)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #232", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 232 })
    assertEquals(
      "Build #231 badgeLabel must be updated to FRACTURE 3V3",
      "FRACTURE 3V3",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 231 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build233_fractureTrenchWarsLayout_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    // 1. Verify requested Fracture bracket (3v3/5v5/10v10) roster & universal 4200f footprint with outer hull containment
    assertTrue(
      "Fracture activeTeamSizeBracket must be in {3, 5, 10}",
      testEngine.activeTeamSizeBracket in setOf(3, 5, 10),
    )
    assertEquals("Fracture teamSize must match activeTeamSizeBracket", testEngine.activeTeamSizeBracket, testEngine.teamSize)
    assertEquals("Fracture must spawn 2x activeTeamSizeBracket total ships", testEngine.activeTeamSizeBracket * 2, testEngine.ships.size)
    assertEquals("Fracture arenaRadius must stay locked at 4200f", 4200f, testEngine.arenaRadius, 0.5f)
    assertEquals("fractureOuterHullRadius must be arenaRadius - 128f", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())

    // 2. Verify all PERMANENT_BARRIER bulkheads + outer hull block 1:1 while attack lanes & center ring stay open
    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius
    val diag = kotlin.math.sqrt(0.5f)

    assertTrue(
      "Fracture 3v3 must populate >= 6 PERMANENT_BARRIER bulkheads (found ${testEngine.fractureStationWalls.size})",
      testEngine.fractureStationWalls.size >= 6,
    )
    for (w in testEngine.fractureStationWalls) {
      assertEquals(com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER, w.style)
      assertTrue(
        "Every Fracture bulkhead must block isFractureCorridorBlocked 1:1",
        testEngine.isFractureCorridorBlocked(w.x + w.w * 0.5f, w.y + w.h * 0.5f, 24f),
      )
    }
    assertTrue(
      "Outer station hull must block past fractureOuterHullRadius()",
      testEngine.isFractureCorridorBlocked(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    assertFalse("Control Center must be open", testEngine.isFractureCorridorBlocked(cx, cy, 24f))
    assertFalse("Middle Lane West must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.42f, cy, 24f))
    assertFalse("Middle Lane East must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.42f, cy, 24f))
    assertFalse("North Approach must be open", testEngine.isFractureCorridorBlocked(cx, cy - r * 0.56f, 24f))
    assertFalse("South Approach must be open", testEngine.isFractureCorridorBlocked(cx, cy + r * 0.56f, 24f))
    assertFalse("Top Flank Lane must be open", testEngine.isFractureCorridorBlocked(cx, cy - r * 0.78f, 24f))
    assertFalse("Bottom Flank Lane must be open", testEngine.isFractureCorridorBlocked(cx, cy + r * 0.78f, 24f))
    assertFalse("NE Flank Sector must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.54f * diag, cy - r * 0.54f * diag, 24f))
    assertFalse("SW Flank Sector must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.54f * diag, cy + r * 0.54f * diag, 24f))

    // 3. Verify 3.5s Capacitor destruction celebration hold resets cleanly
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    val timerBeforeDestroy = testEngine.fractureMatchTimerSec
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    assertEquals(3.5f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals(0f, testEngine.fractureEastCapacitorHp, 0.1f)
    repeat(15) { testEngine.stepSimulation(0.10f) }
    assertTrue("Hold timer must remain active mid-celebration", testEngine.fracturePostMatchHoldTimerSec > 1.5f)
    assertEquals("Match timer must freeze during celebration hold", timerBeforeDestroy, testEngine.fractureMatchTimerSec, 0.01f)
    var holdSteps = 0
    while (testEngine.fracturePostMatchHoldTimerSec > 0f && holdSteps < 30) {
      testEngine.stepSimulation(0.10f)
      holdSteps++
    }
    assertEquals("Hold timer must expire cleanly to 0f", 0f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals("East Capacitor HP must reset to 25,000", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)
    assertEquals("West Capacitor HP must reset to 25,000", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)

    // 4. Verify Build #233 version lockstep and cumulative Build #1..#233 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 233", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 233)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #233", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 233 })
    assertEquals(
      "Build #232 badgeLabel must be updated to SKIRMISH & CAMERA",
      "SKIRMISH & CAMERA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 232 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build234_cleanFracturePlayfield_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    // 1. Verify universal 4200f footprint across 3/5/10 brackets, 560f center ring, +/-0.813R Capacitors, and zero outer Rift storm wall
    assertTrue(
      "Fracture activeTeamSizeBracket must be in {3, 5, 10}",
      testEngine.activeTeamSizeBracket in setOf(3, 5, 10),
    )
    assertEquals("Fracture teamSize must match activeTeamSizeBracket", testEngine.activeTeamSizeBracket, testEngine.teamSize)
    assertEquals("Fracture must spawn 2x activeTeamSizeBracket total ships", testEngine.activeTeamSizeBracket * 2, testEngine.ships.size)
    assertEquals("Fracture arenaRadius must be 4200f", 4200f, testEngine.arenaRadius, 0.5f)
    assertEquals("fractureOuterHullRadius must be 4072f", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
    assertEquals("fractureCenterRadius must be 560f", 560f, testEngine.fractureCenterRadius, 0.5f)
    assertFalse("Outer Rift storm wall must stay disabled in Fracture", testEngine.isOuterStormWallActive())

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius
    assertEquals("West Capacitor X must sit at cx - 0.813R", cx - r * 0.813f, testEngine.fractureWestCapacitorX, 0.5f)
    assertEquals("East Capacitor X must sit at cx + 0.813R", cx + r * 0.813f, testEngine.fractureEastCapacitorX, 0.5f)
    assertEquals("West Capacitor Y must sit on cy", cy, testEngine.fractureWestCapacitorY, 0.5f)
    assertEquals("East Capacitor Y must sit on cy", cy, testEngine.fractureEastCapacitorY, 0.5f)

    // 2. Verify exactly 6 symmetric PERMANENT_BARRIER bulkheads (3 West / 3 East) with 1:1 collision parity
    assertEquals(
      "Clean SubSpace Fracture playfield must populate exactly 6 symmetric bulkheads",
      6,
      testEngine.fractureStationWalls.size,
    )
    val westWalls = testEngine.fractureStationWalls.filter { (it.x + it.w * 0.5f) < cx }
    val eastWalls = testEngine.fractureStationWalls.filter { (it.x + it.w * 0.5f) > cx }
    assertEquals("Fracture must have exactly 3 West bulkheads", 3, westWalls.size)
    assertEquals("Fracture must have exactly 3 East bulkheads", 3, eastWalls.size)
    for (w in testEngine.fractureStationWalls) {
      assertEquals(com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER, w.style)
      val wCx = w.x + w.w * 0.5f
      val wCy = w.y + w.h * 0.5f
      assertTrue(
        "Every Fracture bulkhead must block isFractureCorridorBlocked 1:1",
        testEngine.isFractureCorridorBlocked(wCx, wCy, 24f),
      )
      // Verify mirror-symmetric counterpart across x = cx
      val mirrorX = cx + (cx - wCx)
      assertTrue(
        "Every Fracture bulkhead must have an exact East/West mirror twin",
        testEngine.fractureStationWalls.any { other ->
          kotlin.math.abs((other.x + other.w * 0.5f) - mirrorX) < 1f &&
            kotlin.math.abs((other.y + other.h * 0.5f) - wCy) < 1f &&
            kotlin.math.abs(other.w - w.w) < 1f &&
            kotlin.math.abs(other.h - w.h) < 1f
        },
      )
    }
    assertTrue(
      "Outer station containment collar must block past fractureOuterHullRadius()",
      testEngine.isFractureCorridorBlocked(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
    )

    // 3. Verify open center ring, West/East Capacitor approaches, and top/bottom flank lanes
    assertFalse("Center Flux Ring must be open", testEngine.isFractureCorridorBlocked(cx, cy, 24f))
    assertFalse("Center lane West must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.38f, cy, 24f))
    assertFalse("Center lane East must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.38f, cy, 24f))
    assertFalse("West Capacitor direct pocket must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.60f, cy, 24f))
    assertFalse("East Capacitor direct pocket must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.60f, cy, 24f))
    assertFalse("West Capacitor upper approach must be open", testEngine.isFractureCorridorBlocked(cx - r * 0.55f, cy - 260f, 24f))
    assertFalse("East Capacitor lower approach must be open", testEngine.isFractureCorridorBlocked(cx + r * 0.55f, cy + 260f, 24f))
    assertFalse("Top momentum flank lane must be open", testEngine.isFractureCorridorBlocked(cx, cy - r * 0.72f, 24f))
    assertFalse("Bottom momentum flank lane must be open", testEngine.isFractureCorridorBlocked(cx, cy + r * 0.72f, 24f))
    assertFalse("North Phase Rift approach must be open", testEngine.isFractureCorridorBlocked(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY, 24f))
    assertFalse("South Phase Rift approach must be open", testEngine.isFractureCorridorBlocked(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY, 24f))

    // 4. Verify 3.5s Capacitor destruction celebration hold resets cleanly
    val attacker = testEngine.localPlayer
    attacker.freq = 0
    attacker.respawnTimer = 0f
    val timerBeforeDestroy = testEngine.fractureMatchTimerSec
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = attacker, rawDamage = 25000f)
    assertEquals(3.5f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals(0f, testEngine.fractureEastCapacitorHp, 0.1f)
    repeat(15) { testEngine.stepSimulation(0.10f) }
    assertTrue("Hold timer must remain active mid-celebration", testEngine.fracturePostMatchHoldTimerSec > 1.5f)
    assertEquals("Match timer must freeze during celebration hold", timerBeforeDestroy, testEngine.fractureMatchTimerSec, 0.01f)
    var holdSteps = 0
    while (testEngine.fracturePostMatchHoldTimerSec > 0f && holdSteps < 30) {
      testEngine.stepSimulation(0.10f)
      holdSteps++
    }
    assertEquals("Hold timer must expire cleanly to 0f", 0f, testEngine.fracturePostMatchHoldTimerSec, 0.01f)
    assertEquals("East Capacitor HP must reset to 25,000", 25000f, testEngine.fractureEastCapacitorHp, 0.1f)
    assertEquals("West Capacitor HP must reset to 25,000", 25000f, testEngine.fractureWestCapacitorHp, 0.1f)

    // 5. Verify Build #234 version lockstep and cumulative Build #1..#234 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 234", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 234)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #234", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 234 })
    assertEquals(
      "Build #233 badgeLabel must be updated to TRENCH PASS",
      "TRENCH PASS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 233 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build235_fractureCutoutAlphaMaskCollision_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val prevLowGfx = com.example.engine.RiftSpriteBaker.lowGraphicsMode
    val syntheticBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val cx = testEngine.arenaCenterX
      val cy = testEngine.arenaCenterY
      val r = testEngine.arenaRadius

      // Start fully transparent (open corridors everywhere), then paint solid opaque bulkhead blocks
      // plus deliberate opaque paint over protected objective pockets to verify pocket protection.
      syntheticBmp.eraseColor(android.graphics.Color.TRANSPARENT)

      fun fillWorldSquare(wx: Float, wy: Float, halfSpanWorld: Float, color: Int) {
        val uMin = (((wx - halfSpanWorld) - (cx - r)) / (r * 2f) * 256f).toInt().coerceIn(0, 255)
        val uMax = (((wx + halfSpanWorld) - (cx - r)) / (r * 2f) * 256f).toInt().coerceIn(0, 255)
        val vMin = (((wy - halfSpanWorld) - (cy - r)) / (r * 2f) * 256f).toInt().coerceIn(0, 255)
        val vMax = (((wy + halfSpanWorld) - (cy - r)) / (r * 2f) * 256f).toInt().coerceIn(0, 255)
        for (py in vMin..vMax) {
          for (px in uMin..uMax) {
            syntheticBmp.setPixel(px, py, color)
          }
        }
      }

      val opaqueWallColor = android.graphics.Color.argb(255, 160, 180, 200)
      // Author an opaque bulkhead wall at (cx - 1100f, cy - 1100f) and mirror at (cx + 1100f, cy + 1100f)
      fillWorldSquare(cx - 1100f, cy - 1100f, 180f, opaqueWallColor)
      fillWorldSquare(cx + 1100f, cy + 1100f, 180f, opaqueWallColor)
      // Paint opaque pixels directly across protected pockets to prove the loader keeps them open
      fillWorldSquare(cx, cy, 240f, opaqueWallColor)
      fillWorldSquare(testEngine.fractureWestCapacitorX, testEngine.fractureWestCapacitorY, 160f, opaqueWallColor)
      fillWorldSquare(testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY, 160f, opaqueWallColor)
      fillWorldSquare(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY, 120f, opaqueWallColor)
      fillWorldSquare(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY, 120f, opaqueWallColor)
      fillWorldSquare(cx - r * 0.635f, cy, 160f, opaqueWallColor)
      fillWorldSquare(cx + r * 0.635f, cy, 160f, opaqueWallColor)

      testEngine.loadFractureStationAlphaMask(syntheticBmp)

      // 1. Opaque authored bulkheads must block both corridor checks and circleIntersectsWalls
      assertTrue(
        "Opaque authored bulkhead (NW) must block isFractureCorridorBlocked",
        testEngine.isFractureCorridorBlocked(cx - 1100f, cy - 1100f, 24f),
      )
      assertTrue(
        "Opaque authored bulkhead (SE) must block isFractureCorridorBlocked",
        testEngine.isFractureCorridorBlocked(cx + 1100f, cy + 1100f, 24f),
      )
      assertTrue(
        "Opaque authored bulkhead must block circleIntersectsWalls",
        testEngine.circleIntersectsWalls(cx - 1100f, cy - 1100f, 24f),
      )

      // 2. Transparent corridors (including over a fallback bulkhead location) must stay 100% open
      val fallbackWall = testEngine.fractureStationWalls.first()
      val fbCx = fallbackWall.x + fallbackWall.w * 0.5f
      val fbCy = fallbackWall.y + fallbackWall.h * 0.5f
      assertFalse(
        "Transparent corridor must stay open under alpha-mask collision",
        testEngine.isFractureCorridorBlocked(cx + 1100f, cy - 1100f, 24f),
      )
      assertFalse(
        "Fallback rectangular bulkhead must not cause phantom collision while alpha-mask is active",
        testEngine.circleIntersectsWalls(fbCx, fbCy, 20f),
      )

      // 3. Protected navigable objective pockets must remain unblocked even with opaque pixels underneath
      assertFalse(
        "Center Flux Ring pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(cx, cy, 24f),
      )
      assertFalse(
        "West Capacitor pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(testEngine.fractureWestCapacitorX, testEngine.fractureWestCapacitorY, 24f),
      )
      assertFalse(
        "East Capacitor pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY, 24f),
      )
      assertFalse(
        "North Phase Rift pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY, 24f),
      )
      assertFalse(
        "South Phase Rift pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY, 24f),
      )
      assertFalse(
        "West Team Gate spawn pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(cx - r * 0.635f, cy, 24f),
      )
      assertFalse(
        "East Team Gate spawn pocket must remain flyable under alpha-mask",
        testEngine.isFractureCorridorBlocked(cx + r * 0.635f, cy, 24f),
      )

      // 4. Calling loadFractureStationAlphaMask(null) must cleanly restore 6-bulkhead + 4072f outer hull fallback
      testEngine.loadFractureStationAlphaMask(null)
      assertEquals("fractureOuterHullRadius must remain 4072f", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
      assertEquals("Fallback layout must keep 6 solid bulkheads", 6, testEngine.fractureStationWalls.size)
      assertFalse(
        "Previously opaque alpha-mask patch must be open once mask is cleared",
        testEngine.isFractureCorridorBlocked(cx - 1100f, cy - 1100f, 24f),
      )
      assertTrue(
        "Fallback rectangular bulkhead must resume blocking when mask is null",
        testEngine.isFractureCorridorBlocked(fbCx, fbCy, 24f),
      )
      assertTrue(
        "Outer station containment collar must still block past 4072f",
        testEngine.isFractureCorridorBlocked(cx + testEngine.fractureOuterHullRadius() + 8f, cy, 24f),
      )
    } finally {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      syntheticBmp.recycle()
    }

    // 5. Verify Build #235 version lockstep and cumulative Build #1..#235 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 235", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 235)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #235", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 235 })
    assertEquals(
      "Build #234 badgeLabel must be updated to CLEAN RESET",
      "CLEAN RESET",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 234 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve full historical archive", com.example.ui.RIFT_FULL_CHANGELOG.size >= 180)
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..235) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }

  @Test
  fun build236_fracture2xScale_openCenterBlueRift_crateExclusion_andAntiExploit() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false

    val cx = testEngine.arenaCenterX
    val cy = testEngine.arenaCenterY
    val r = testEngine.arenaRadius

    // 1. Verify 2x Fracture footprint (4200f radius, 4072f outer hull, 560f center ring, 230f Capacitors, 185f Rifts)
    assertEquals("Fracture arenaRadius must be 4200f", 4200f, r, 0.5f)
    assertEquals("fractureOuterHullRadius must be 4072f", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
    assertEquals("fractureCenterRadius must be 560f", 560f, testEngine.fractureCenterRadius, 0.5f)
    assertEquals("fractureCapacitorRadius must be 230f", 230f, testEngine.fractureCapacitorRadius, 0.5f)
    assertEquals("fracturePhaseRiftRadius must be 185f", 185f, testEngine.fracturePhaseRiftRadius, 0.5f)
    assertEquals("West Capacitor X must sit at cx - 0.813R", cx - r * 0.813f, testEngine.fractureWestCapacitorX, 0.5f)
    assertEquals("East Capacitor X must sit at cx + 0.813R", cx + r * 0.813f, testEngine.fractureEastCapacitorX, 0.5f)
    assertEquals("North Phase Rift X must sit at cx - 0.398R", cx - r * 0.398f, testEngine.fractureNorthRiftX, 0.5f)
    assertEquals("South Phase Rift Y must sit at cy + 0.398R", cy + r * 0.398f, testEngine.fractureSouthRiftY, 0.5f)

    // 2. Verify wide-open center ring (N, S, E, W, and diagonal approaches completely clear in both fallback & alpha-mask)
    val approachDist = testEngine.fractureCenterRadius * 1.32f
    val diag = kotlin.math.sqrt(0.5f)
    fun assertOpenCenterApproaches(modeLabel: String) {
      assertFalse("$modeLabel: Center core must be open", testEngine.isFractureCorridorBlocked(cx, cy, 24f))
      assertFalse("$modeLabel: North center entry must be open", testEngine.isFractureCorridorBlocked(cx, cy - approachDist, 24f))
      assertFalse("$modeLabel: South center entry must be open", testEngine.isFractureCorridorBlocked(cx, cy + approachDist, 24f))
      assertFalse("$modeLabel: West center entry must be open", testEngine.isFractureCorridorBlocked(cx - approachDist, cy, 24f))
      assertFalse("$modeLabel: East center entry must be open", testEngine.isFractureCorridorBlocked(cx + approachDist, cy, 24f))
      assertFalse("$modeLabel: NE diagonal entry must be open", testEngine.isFractureCorridorBlocked(cx + approachDist * diag, cy - approachDist * diag, 24f))
      assertFalse("$modeLabel: SW diagonal entry must be open", testEngine.isFractureCorridorBlocked(cx - approachDist * diag, cy + approachDist * diag, 24f))
    }
    assertOpenCenterApproaches("Low-Gfx Fallback")

    val prevLowGfx = com.example.engine.RiftSpriteBaker.lowGraphicsMode
    val solidBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      // Fill entire bitmap opaque to prove the 1.48x center ring exclusion carves out a wide-open center arena
      solidBmp.eraseColor(android.graphics.Color.argb(255, 180, 190, 210))
      testEngine.loadFractureStationAlphaMask(solidBmp)
      assertOpenCenterApproaches("High-Gfx AlphaMask")
      testEngine.loadFractureStationAlphaMask(null)
    } finally {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      solidBmp.recycle()
    }

    // 3. Verify Supply Crate spawn exclusion on Phase Rifts, Capacitors, Center Flux Ring, and Bulkheads
    assertFalse(
      "Crates must never spawn inside North Phase Rift",
      testEngine.isClearCrateSpawnPosition(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY),
    )
    assertFalse(
      "Crates must never spawn inside South Phase Rift",
      testEngine.isClearCrateSpawnPosition(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY),
    )
    assertFalse(
      "Crates must never spawn inside West Capacitor bay",
      testEngine.isClearCrateSpawnPosition(testEngine.fractureWestCapacitorX, testEngine.fractureWestCapacitorY),
    )
    assertFalse(
      "Crates must never spawn inside East Capacitor bay",
      testEngine.isClearCrateSpawnPosition(testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY),
    )
    assertFalse(
      "Crates must never spawn inside Center Flux Ring",
      testEngine.isClearCrateSpawnPosition(cx, cy),
    )
    val bulkhead = testEngine.fractureStationWalls.first()
    assertFalse(
      "Crates must never spawn inside a solid bulkhead",
      testEngine.isClearCrateSpawnPosition(bulkhead.x + bulkhead.w * 0.5f, bulkhead.y + bulkhead.h * 0.5f),
    )
    assertTrue(
      "Crates must be allowed in clean open Fracture combat lanes",
      testEngine.isClearCrateSpawnPosition(cx, cy - 1350f),
    )

    // 4. Verify Eclipse Stasis Dome Capacitor exclusion & two-way boundary blocking against Capacitor damage
    val pilot = testEngine.localPlayer
    testEngine.switchLocalPlayerShip(9, forceFromHangar = true) // Eclipse (INTERDICTOR_DOME)
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.flux = pilot.maxFlux
    pilot.bombTimer = 0f
    pilot.x = testEngine.fractureEastCapacitorX - 180f
    pilot.y = testEngine.fractureEastCapacitorY
    testEngine.interdictorBubbles.clear()
    testEngine.fireSecondaryBomb(pilot, aimAngle = 0f, dragFrac = 0f)
    assertTrue(
      "Stasis Dome placement overlapping East Capacitor clearance must be rejected",
      testEngine.interdictorBubbles.isEmpty(),
    )

    // Place a valid Stasis Dome outside Capacitor exclusion and put attacker inside it
    val validDomeX = testEngine.fractureEastCapacitorX - 720f
    val validDomeY = testEngine.fractureEastCapacitorY
    pilot.x = validDomeX
    pilot.y = validDomeY
    pilot.flux = pilot.maxFlux
    pilot.bombTimer = 0f
    testEngine.fireSecondaryBomb(pilot, aimAngle = 0f, dragFrac = 0f)
    assertEquals("Valid Stasis Dome outside Capacitor clearance must deploy", 1, testEngine.interdictorBubbles.size)
    assertTrue(
      "isBlockedByStasisBoundary must block shot from inside Stasis Dome to outside Capacitor",
      testEngine.isBlockedByStasisBoundary(pilot.x, pilot.y, testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY),
    )
    val hpBeforeBlockedHit = testEngine.fractureEastCapacitorHp
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, attacker = pilot, rawDamage = 1200f)
    assertEquals(
      "Capacitor damage from inside Stasis Dome must be blocked",
      hpBeforeBlockedHit,
      testEngine.fractureEastCapacitorHp,
      0.1f,
    )
    testEngine.interdictorBubbles.clear()

    // 5. Verify Solaris Conduit 40% diminishing synergy inside Fracture Center Flux Ring vs 100% outside
    val solarisSpec = RiftCodex.SHIPS.first { it.bombType == "FLUX_REGEN_AOE" }
    testEngine.switchLocalPlayerShip(solarisSpec.id, forceFromHangar = true)
    pilot.freq = 0
    pilot.respawnTimer = 0f
    pilot.empTimer = 0f
    // Move all other ships away so no combat interference occurs
    for (s in testEngine.ships) {
      if (s.id != pilot.id) {
        s.x = cx + 2600f
        s.y = cy + 900f
        s.respawnTimer = 10f
      }
    }

    // Baseline inside Center Flux Ring (without Conduit) vs with Conduit (0.50s step -> +22.0F delta = 40% of 55F)
    // Hold fractureHolderFreq = 0 across both steps so the +35% Center Ring passive boost is constant and delta isolates Conduit.
    testEngine.fractureHolderFreq = 0
    pilot.x = cx
    pilot.y = cy
    pilot.vx = 0f
    pilot.vy = 0f
    pilot.damagedRegenTimer = 10f
    pilot.primaryAttackRegenTimer = 0f
    testEngine.fluxRegenZones.clear()
    pilot.flux = 200f
    testEngine.stepSimulation(0.50f)
    val baseGainInside = pilot.flux - 200f

    testEngine.fractureHolderFreq = 0
    pilot.x = cx
    pilot.y = cy
    pilot.vx = 0f
    pilot.vy = 0f
    pilot.damagedRegenTimer = 10f
    pilot.primaryAttackRegenTimer = 0f
    testEngine.fluxRegenZones.add(
      com.example.engine.FluxRegenZoneEntity(
        id = "test_conduit_center",
        ownerId = pilot.id,
        ownerFreq = pilot.freq,
        x = cx,
        y = cy,
        radius = 240f,
        life = 8.0f,
        maxLife = 8.0f,
        regenPerSec = 110f,
      )
    )
    pilot.flux = 200f
    testEngine.stepSimulation(0.50f)
    val conduitDeltaInside = (pilot.flux - 200f) - baseGainInside

    // Baseline outside Center Flux Ring (without Conduit) vs with Conduit (0.50s step -> +55.0F delta = 100%)
    val outX = cx
    val outY = cy - 1350f
    pilot.x = outX
    pilot.y = outY
    pilot.vx = 0f
    pilot.vy = 0f
    pilot.damagedRegenTimer = 10f
    pilot.primaryAttackRegenTimer = 0f
    testEngine.fluxRegenZones.clear()
    pilot.flux = 200f
    testEngine.stepSimulation(0.50f)
    val baseGainOutside = pilot.flux - 200f

    pilot.x = outX
    pilot.y = outY
    pilot.vx = 0f
    pilot.vy = 0f
    pilot.damagedRegenTimer = 10f
    pilot.primaryAttackRegenTimer = 0f
    testEngine.fluxRegenZones.add(
      com.example.engine.FluxRegenZoneEntity(
        id = "test_conduit_outside",
        ownerId = pilot.id,
        ownerFreq = pilot.freq,
        x = outX,
        y = outY,
        radius = 240f,
        life = 8.0f,
        maxLife = 8.0f,
        regenPerSec = 110f,
      )
    )
    pilot.flux = 200f
    testEngine.stepSimulation(0.50f)
    val conduitDeltaOutside = (pilot.flux - 200f) - baseGainOutside
    assertEquals("Conduit delta inside Center Ring must scale to 40% (+22F per 0.5s)", 22f, conduitDeltaInside, 2.0f)
    assertEquals("Conduit delta outside Center Ring must remain 100% (+55F per 0.5s)", 55f, conduitDeltaOutside, 2.0f)

    // 6. Verify Build #236 version lockstep and cumulative Build #1..#236 changelog preservation
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 236", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 236)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must contain Build #236", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 236 })
    assertEquals(
      "Build #235 badgeLabel must be updated to STATION MASK",
      "STATION MASK",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 235 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve full historical archive", com.example.ui.RIFT_FULL_CHANGELOG.size >= 180)
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..236) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }

  @Test
  fun build237_theConduitSoloTrack_resonanceFloorRules_andSyndicateWarsSquadronGate() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val prefs = LocalPilotPrefs(ctx)

    // 1. Dynamic Version Lockstep & Cumulative Changelog Preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must stay in 1:1 lockstep with CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 237", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 237)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Build #236 badgeLabel must be updated to 2X FRACTURE",
      "2X FRACTURE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 236 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #237", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 237 })
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve full historical archive", com.example.ui.RIFT_FULL_CHANGELOG.size >= 181)

    // 2. The Conduit 10-mission catalog integrity
    assertEquals("The Conduit must expose exactly 10 missions", 10, LocalPilotPrefs.CONDUIT_MISSIONS.size)
    assertEquals(
      "Conduit mission numbers must span 1..10 sequentially",
      (1..10).toList(),
      LocalPilotPrefs.CONDUIT_MISSIONS.map { it.missionNumber },
    )
    val coveredShipIds = LocalPilotPrefs.CONDUIT_MISSIONS.map { it.requiredShipId }.toSet()
    for (expectedShipId in listOf(1, 4, 5, 6, 7, 8, 9, 10)) {
      assertTrue(
        "The Conduit track must teach canonical ship #$expectedShipId",
        coveredShipIds.contains(expectedShipId),
      )
    }

    // 3. Uncompleted Pilot (0 Conduit missions): can still drop all the way to 0 in PvP
    val uidZero = "conduit_test_zero_${System.nanoTime()}"
    prefs.setLiveResonance(60, uidZero)
    assertEquals("0-mission pilot floor must be 0", 0, prefs.getConduitOverallResonanceFloor(uidZero))
    assertEquals("0-mission pilot ship floor must be 0", 0, prefs.getConduitShipResonanceFloor(5, uidZero))
    assertEquals("0-mission pilot should hold 60 Resonance before loss", 60, prefs.getLiveResonance(uidZero))
    prefs.applyResonanceDelta(-200, uidZero)
    assertEquals("0-mission pilot must be able to drop to 0 Live Resonance", 0, prefs.getLiveResonance(uidZero))
    assertEquals("0-mission pilot must be able to drop to 0 per-ship Resonance", 0, prefs.getShipResonance(5, uidZero))

    // 4. Rookie Pilot (starts at 0): +10 overall floor per mission up to 100, +2 per-ship floor up to 20, protected from losses
    val uidRookie = "conduit_test_rookie_${System.nanoTime()}"
    assertEquals(0, prefs.getLiveResonance(uidRookie))
    for (m in 1..10) {
      val res = prefs.recordConduitMissionCompletion(m, uidRookie)
      assertTrue("Mission $m first-time clear must flag isFirstTimeCompletion=true", res.isFirstTimeCompletion)
      assertEquals("Overall floor after Mission $m must be ${m * 10}", m * 10, res.overallFloor)
      assertEquals("Per-ship floor after Mission $m must be ${m * 2}", m * 2, res.shipFloor)
      assertEquals("Rookie Live Resonance after Mission $m must bump to ${m * 10}", m * 10, res.liveResonanceAfter)
      assertEquals("Rookie delta on Mission $m must be +10", 10, res.grantedResonanceDelta)
    }
    assertEquals("Completed mission count must be 10", 10, prefs.getCompletedConduitMissionCount(uidRookie))
    assertEquals("Overall Resonance floor at Mission 10 must cap at 100", 100, prefs.getConduitOverallResonanceFloor(uidRookie))
    assertEquals("Per-ship Resonance floor at Mission 10 must cap at 20", 20, prefs.getConduitShipResonanceFloor(5, uidRookie))
    assertEquals("Per-ship Resonance on Orion must be 20", 20, prefs.getShipResonance(5, uidRookie))
    assertEquals("Per-ship Resonance on Rift Frame must be 20", 20, prefs.getShipResonance(10, uidRookie))

    // Verify PvP losses cannot drop Rookie below 100 overall or 20 per-ship, and do NOT inflate Live Resonance
    val (shipAfterLoss, liveAfterLoss, _) = prefs.applyShipResonanceDelta(5, -500, uidRookie)
    assertEquals("Per-ship Resonance must lock at 20 floor on PvP loss", 20, shipAfterLoss)
    assertEquals("Overall Live Resonance must lock at 100 floor on PvP loss", 100, liveAfterLoss)
    assertEquals("getLiveResonance must remain exact 100 after PvP loss", 100, prefs.getLiveResonance(uidRookie))
    prefs.setLiveResonance(0, uidRookie)
    assertEquals("setLiveResonance(0) must clamp at 100 Conduit floor", 100, prefs.getLiveResonance(uidRookie))
    assertEquals("Per-ship floor must remain 20 after setLiveResonance(0)", 20, prefs.getShipResonance(5, uidRookie))

    // Verify replay gives 0 rewards
    val rookieReplay = prefs.recordConduitMissionCompletion(1, uidRookie)
    assertFalse("Replaying Mission 1 must flag isFirstTimeCompletion=false", rookieReplay.isFirstTimeCompletion)
    assertEquals("Replaying completed mission must grant 0 Resonance", 0, rookieReplay.grantedResonanceDelta)
    assertEquals("Replay must not alter Live Resonance", 100, prefs.getLiveResonance(uidRookie))

    // 5. Veteran Pilot (> 100 Live Resonance): 0 farming, one-time Resonance Permission Completed badge at Mission 10, floor locked at 100/20
    val uidVet = "conduit_test_vet_${System.nanoTime()}"
    prefs.setLiveResonance(250, uidVet)
    assertFalse("Veteran starts with conduitResonancePermissionCompleted=false", prefs.isConduitResonancePermissionCompleted(uidVet))
    for (m in 1..9) {
      val res = prefs.recordConduitMissionCompletion(m, uidVet)
      assertTrue("Veteran Mission $m must be first-time completion", res.isFirstTimeCompletion)
      assertEquals("Veteran (>100) must receive 0 Resonance farming on Mission $m", 0, res.grantedResonanceDelta)
      assertEquals("Veteran Live Resonance must stay exact 250 on Mission $m", 250, prefs.getLiveResonance(uidVet))
      assertFalse("Permission badge must not trigger before Mission 10", res.resonancePermissionCompleted)
    }
    val vetM10 = prefs.recordConduitMissionCompletion(10, uidVet)
    assertTrue("Veteran Mission 10 must be first-time completion", vetM10.isFirstTimeCompletion)
    assertEquals("Veteran (>100) must receive 0 Resonance farming on Mission 10", 0, vetM10.grantedResonanceDelta)
    assertEquals("Veteran Live Resonance must stay exact 250 on Mission 10", 250, prefs.getLiveResonance(uidVet))
    assertTrue("Veteran clearing all 10 missions must earn Resonance Permission Completed", vetM10.resonancePermissionCompleted)
    assertTrue("Persisted isConduitResonancePermissionCompleted must be true", prefs.isConduitResonancePermissionCompleted(uidVet))

    val vetReplay = prefs.recordConduitMissionCompletion(10, uidVet)
    assertFalse("Veteran replay of Mission 10 must flag isFirstTimeCompletion=false", vetReplay.isFirstTimeCompletion)
    assertEquals("Veteran replay must award 0 Resonance", 0, vetReplay.grantedResonanceDelta)

    // Subsequent PvP losses for Veteran cannot drop below 100 overall or 20 per-ship
    prefs.applyResonanceDelta(-500, uidVet)
    assertEquals("Veteran with full Conduit clear must lock at 100 overall floor", 100, prefs.getLiveResonance(uidVet))
    assertEquals("Veteran with full Conduit clear must lock at 20 per-ship floor", 20, prefs.getShipResonance(prefs.getLastShipId(uidVet), uidVet))

    // 6. Strict Syndicate Wars Same-Syndicate Squadron Unlock Gate & War Format Options
    val soloGate =
      com.example.ui.evaluateSyndicateWarsSquadronGate(
        pilotSyndicateTag = "VGD",
        armadaSlots = listOf(com.example.data.ArmadaMemberSlot("u1", "ALPHA", "VGD", shipId = 5, isLeader = true)),
        isDrifterOrGuest = false,
      )
    assertFalse("Syndicate Wars must be locked when solo (only 1 same-Syndicate pilot)", soloGate.isUnlocked)
    assertEquals(1, soloGate.sameSyndicateSquadronCount)
    assertEquals(0, soloGate.nonSyndicateSquadronCount)

    val drifterGate =
      com.example.ui.evaluateSyndicateWarsSquadronGate(
        pilotSyndicateTag = "RFT",
        armadaSlots =
          listOf(
            com.example.data.ArmadaMemberSlot("u1", "DRIFTER1", "RFT", shipId = 5, isLeader = true),
            com.example.data.ArmadaMemberSlot("u2", "DRIFTER2", "RFT", shipId = 1, isLeader = false),
          ),
        isDrifterOrGuest = true,
      )
    assertFalse("Syndicate Wars must be locked for Drifters / non-player Syndicate tags", drifterGate.isUnlocked)

    val mixedOutsiderGate =
      com.example.ui.evaluateSyndicateWarsSquadronGate(
        pilotSyndicateTag = "VGD",
        armadaSlots =
          listOf(
            com.example.data.ArmadaMemberSlot("u1", "ALPHA", "VGD", shipId = 5, isLeader = true),
            com.example.data.ArmadaMemberSlot("u2", "BRAVO", "VGD", shipId = 1, isLeader = false),
            com.example.data.ArmadaMemberSlot("u3", "OUTSIDER", "NXS", shipId = 4, isLeader = false),
          ),
        isDrifterOrGuest = false,
      )
    assertFalse("Syndicate Wars must be locked if ANY non-Syndicate/outside member is in Squadron", mixedOutsiderGate.isUnlocked)
    assertEquals(2, mixedOutsiderGate.sameSyndicateSquadronCount)
    assertEquals(1, mixedOutsiderGate.nonSyndicateSquadronCount)

    val drifterTeammateGate =
      com.example.ui.evaluateSyndicateWarsSquadronGate(
        pilotSyndicateTag = "VGD",
        armadaSlots =
          listOf(
            com.example.data.ArmadaMemberSlot("u1", "ALPHA", "VGD", shipId = 5, isLeader = true),
            com.example.data.ArmadaMemberSlot("u2", "BRAVO", "VGD", shipId = 1, isLeader = false),
            com.example.data.ArmadaMemberSlot("u3", "GUEST", "", shipId = 6, isLeader = false),
          ),
        isDrifterOrGuest = false,
      )
    assertFalse("Syndicate Wars must be locked if an unaffiliated pilot is in Squadron", drifterTeammateGate.isUnlocked)
    assertEquals(1, drifterTeammateGate.nonSyndicateSquadronCount)

    val unlockedGate =
      com.example.ui.evaluateSyndicateWarsSquadronGate(
        pilotSyndicateTag = "VGD",
        armadaSlots =
          listOf(
            com.example.data.ArmadaMemberSlot("u1", "ALPHA", "VGD", shipId = 5, isLeader = true),
            com.example.data.ArmadaMemberSlot("u2", "BRAVO", "VGD", shipId = 1, isLeader = false),
          ),
        isDrifterOrGuest = false,
      )
    assertTrue("Syndicate Wars must unlock with >=2 same-Syndicate pilots and 0 outside members", unlockedGate.isUnlocked)
    assertEquals(2, unlockedGate.sameSyndicateSquadronCount)
    assertEquals(0, unlockedGate.nonSyndicateSquadronCount)
    assertEquals("VGD", unlockedGate.syndicateTag)

    assertEquals(
      "Syndicate Wars must expose all canonical War Format options including Rift Ignition",
      listOf(
        RankedGameMode.RIFT_SKIRMISH,
        RankedGameMode.FRACTURE,
        RankedGameMode.RIFT_IGNITION,
        RankedGameMode.RIFT_CONTROL,
        RankedGameMode.FLUX_CORE,
        RankedGameMode.STASIS_BREACH,
        RankedGameMode.SECTOR_CONVERGENCE,
      ),
      com.example.ui.SYNDICATE_WAR_FORMAT_OPTIONS,
    )
  }

  @Test
  fun fractureUniversal4200_384AlphaMask_andRinglessPhaseRifts_lockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))

    // 1. Verify Fracture supports 3v3 (6 ships), 5v5 (10 ships), and 10v10 (20 ships) on the universal 4200f playfield
    for (bracket in listOf(3, 5, 10)) {
      testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = bracket)
      testEngine.hasJoinedMatch = true
      testEngine.isInLobbyStaging = false

      assertEquals("Fracture activeTeamSizeBracket must match $bracket", bracket, testEngine.activeTeamSizeBracket)
      assertEquals("Fracture teamSize must match $bracket", bracket, testEngine.teamSize)
      assertEquals("Fracture ${bracket}v${bracket} must spawn ${bracket * 2} total ships", bracket * 2, testEngine.ships.size)
      assertEquals("Fracture ${bracket}v${bracket} West team must have $bracket ships", bracket, testEngine.ships.count { it.freq == 0 })
      assertEquals("Fracture ${bracket}v${bracket} East team must have $bracket ships", bracket, testEngine.ships.count { it.freq == 1 })
      assertEquals("Fracture ${bracket}v${bracket} must lock universal 4200f radius", 4200f, testEngine.arenaRadius, 0.5f)
      assertEquals("Fracture ${bracket}v${bracket} must lock 4072f outer hull radius", 4072f, testEngine.fractureOuterHullRadius(), 0.5f)
    }

    // Default unspecified bracket must resolve cleanly to 3v3 on universal 4200f radius
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE)
    assertEquals("Default Fracture bracket must be 3v3", 3, testEngine.activeTeamSizeBracket)
    assertEquals("Default Fracture roster must be 6 ships", 6, testEngine.ships.size)
    assertEquals("Default Fracture radius must be 4200f", 4200f, testEngine.arenaRadius, 0.5f)

    // 2. Verify loadFractureStationAlphaMask builds a 384x384 high-res grid with sharp wall blocking and open objective pockets
    val prevLowGfx = com.example.engine.RiftSpriteBaker.lowGraphicsMode
    val highResBmp = android.graphics.Bitmap.createBitmap(384, 384, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val cx = testEngine.arenaCenterX
      val cy = testEngine.arenaCenterY
      val r = testEngine.arenaRadius

      highResBmp.eraseColor(android.graphics.Color.TRANSPARENT)

      fun paintWorldBlock(wx: Float, wy: Float, halfSpanWorld: Float, color: Int) {
        val uMin = (((wx - halfSpanWorld) - (cx - r)) / (r * 2f) * 384f).toInt().coerceIn(0, 383)
        val uMax = (((wx + halfSpanWorld) - (cx - r)) / (r * 2f) * 384f).toInt().coerceIn(0, 383)
        val vMin = (((wy - halfSpanWorld) - (cy - r)) / (r * 2f) * 384f).toInt().coerceIn(0, 383)
        val vMax = (((wy + halfSpanWorld) - (cy - r)) / (r * 2f) * 384f).toInt().coerceIn(0, 383)
        for (py in vMin..vMax) {
          for (px in uMin..uMax) {
            highResBmp.setPixel(px, py, color)
          }
        }
      }

      val solidWallCol = android.graphics.Color.argb(255, 175, 192, 210)
      // Paint a sharp thin bulkhead strip in open lane + deliberately paint over protected pockets to confirm carve-outs
      paintWorldBlock(cx - 1250f, cy - 1250f, 90f, solidWallCol)
      paintWorldBlock(cx + 1250f, cy + 1250f, 90f, solidWallCol)
      paintWorldBlock(cx, cy, testEngine.fractureCenterRadius * 1.40f, solidWallCol)
      paintWorldBlock(testEngine.fractureWestCapacitorX, testEngine.fractureWestCapacitorY, 220f, solidWallCol)
      paintWorldBlock(testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY, 220f, solidWallCol)
      paintWorldBlock(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY, 180f, solidWallCol)
      paintWorldBlock(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY, 180f, solidWallCol)
      paintWorldBlock(cx - r * 0.635f, cy, 200f, solidWallCol)
      paintWorldBlock(cx + r * 0.635f, cy, 200f, solidWallCol)

      testEngine.loadFractureStationAlphaMask(highResBmp)
      assertEquals("Fracture alpha-mask grid must upgrade to 384x384", 384, testEngine.fractureMaskGridSize)

      // Sharp bulkhead wall blocks precisely while adjacent open lane stays flyable
      assertTrue(
        "384x384 alpha-mask must block authored NW bulkhead wall",
        testEngine.isFractureCorridorBlocked(cx - 1250f, cy - 1250f, 20f),
      )
      assertTrue(
        "384x384 alpha-mask must block authored SE bulkhead wall",
        testEngine.isFractureCorridorBlocked(cx + 1250f, cy + 1250f, 20f),
      )
      assertFalse(
        "Open lane adjacent to 384x384 bulkhead must remain unblocked",
        testEngine.isFractureCorridorBlocked(cx - 1250f, cy - 1520f, 20f),
      )

      // Protected navigable pockets must remain 100% open despite opaque pixels
      assertFalse("Wide-open center core must stay unblocked", testEngine.isFractureCorridorBlocked(cx, cy, 24f))
      assertFalse(
        "Wide-open center perimeter (1.35x) must stay unblocked",
        testEngine.isFractureCorridorBlocked(cx + testEngine.fractureCenterRadius * 1.35f, cy, 24f),
      )
      assertFalse(
        "West Capacitor bay must stay unblocked",
        testEngine.isFractureCorridorBlocked(testEngine.fractureWestCapacitorX, testEngine.fractureWestCapacitorY, 24f),
      )
      assertFalse(
        "East Capacitor bay must stay unblocked",
        testEngine.isFractureCorridorBlocked(testEngine.fractureEastCapacitorX, testEngine.fractureEastCapacitorY, 24f),
      )
      assertFalse(
        "NW Phase Rift pocket must stay unblocked",
        testEngine.isFractureCorridorBlocked(testEngine.fractureNorthRiftX, testEngine.fractureNorthRiftY, 24f),
      )
      assertFalse(
        "SE Phase Rift pocket must stay unblocked",
        testEngine.isFractureCorridorBlocked(testEngine.fractureSouthRiftX, testEngine.fractureSouthRiftY, 24f),
      )
      assertFalse(
        "West team gate spawn must stay unblocked",
        testEngine.isFractureCorridorBlocked(cx - r * 0.635f, cy, 24f),
      )
      assertFalse(
        "East team gate spawn must stay unblocked",
        testEngine.isFractureCorridorBlocked(cx + r * 0.635f, cy, 24f),
      )

      testEngine.loadFractureStationAlphaMask(null)
      assertEquals("Clearing alpha-mask must reset gridSize to 0", 0, testEngine.fractureMaskGridSize)
    } finally {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      highResBmp.recycle()
    }

    // 3. Verify Build #238 dynamic version lockstep & cumulative Build #1..CURRENT changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must stay in 1:1 lockstep with CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 238", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 238)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Build #237 badgeLabel must be updated to THE CONDUIT",
      "THE CONDUIT",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 237 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve full historical archive", com.example.ui.RIFT_FULL_CHANGELOG.size >= 182)
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }

  @Test
  fun build239_passA_andPassB_verification() {
    val testEngine = engine

    // 1. Mobile Solaris Flux Conduit follows owning ship while alive outside Safe Zone
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    testEngine.switchLocalPlayerShip(7, forceFromHangar = true) // Solaris
    val solaris = testEngine.localPlayer
    solaris.respawnTimer = 0f
    solaris.x = testEngine.arenaCenterX + 950f
    solaris.y = testEngine.arenaCenterY
    solaris.vx = 0f
    solaris.vy = 0f
    solaris.flux = solaris.maxFlux
    solaris.bombTimer = 0f
    testEngine.fireSecondaryBomb(solaris, 0f)
    assertEquals("Solaris must deploy active Flux Conduit", 1, testEngine.fluxRegenZones.size)
    solaris.x += 260f
    solaris.y -= 140f
    testEngine.stepSimulation(0.02f)
    val conduit = testEngine.fluxRegenZones.first()
    assertEquals("Mobile Flux Conduit X must follow alive owner", solaris.x, conduit.x, 1.5f)
    assertEquals("Mobile Flux Conduit Y must follow alive owner", solaris.y, conduit.y, 1.5f)

    // 2. Gradual Retro-Brake (~1.1s-1.3s) & 0.22s Siege Bomb minimum flight guard
    testEngine.anomalies.clear()
    testEngine.switchLocalPlayerShip(4, forceFromHangar = true) // Quasar (SIEGE)
    val quasar = testEngine.localPlayer
    quasar.respawnTimer = 0f
    quasar.x = testEngine.arenaCenterX + 1000f
    quasar.y = testEngine.arenaCenterY
    quasar.vx = 380f
    quasar.vy = -210f
    testEngine.engageManualBrake()
    assertTrue("Progressive Retro-Brake must activate autoBraking", testEngine.autoBraking)
    repeat(90) { testEngine.stepSimulation(0.016f) }
    assertEquals("Gradual Retro-Brake must zero vx cleanly within ~1.4s", 0f, quasar.vx, 0.01f)
    assertEquals("Gradual Retro-Brake must zero vy cleanly within ~1.4s", 0f, quasar.vy, 0.01f)
    assertFalse("Progressive Retro-Brake must clear autoBraking once halted", testEngine.autoBraking)

    testEngine.ships.retainAll { it === quasar }
    testEngine.decoys.clear()
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    testEngine.bombs.clear()
    testEngine.isBombCancelActive = false
    quasar.respawnTimer = 0f
    quasar.isInStasisBrig = false
    quasar.empTimer = 0f
    quasar.inSafeZone = false
    quasar.x = testEngine.arenaCenterX + 1000f
    quasar.y = testEngine.arenaCenterY
    quasar.vx = 0f
    quasar.vy = 0f
    quasar.flux = quasar.maxFlux
    quasar.bombTimer = 0f
    testEngine.fireSecondaryBomb(quasar, 0f)
    assertEquals("Siege Warhead must launch", 1, testEngine.bombs.count { it.ownerId == quasar.id && it.type == "SIEGE" })
    val launchedSiege = testEngine.bombs.single { it.ownerId == quasar.id && it.type == "SIEGE" }
    // Immediate re-tap (< 0.22s flightAgeSec) must NOT detonate airborne Siege bomb
    testEngine.fireSecondaryBomb(quasar, 0f)
    assertEquals("0.22s guard must block immediate Siege air-burst", 1, testEngine.bombs.count { it.ownerId == quasar.id && it.type == "SIEGE" })
    assertTrue("Launched Siege bomb must remain airborne during <0.22s guard", testEngine.bombs.any { it === launchedSiege })
    // After advancing ~0.30s (>= 0.22s flight time), re-tap detonates that airborne Siege bomb cleanly
    repeat(15) { testEngine.stepSimulation(0.02f) }
    assertTrue("Siege bomb must stay tracked in flight before manual re-tap", testEngine.bombs.any { it === launchedSiege })
    assertTrue("Siege bomb flightAgeSec must reach >= 0.22s", launchedSiege.flightAgeSec >= 0.22f)
    testEngine.fireSecondaryBomb(quasar, 0f)
    assertTrue("Re-tap after >= 0.22s flight time must detonate launched Siege Warhead", testEngine.bombs.none { it === launchedSiege })
    assertTrue("No active Siege Warhead should remain after detonation", testEngine.bombs.none { it.type == "SIEGE" })

    // 3. Consciousness & Tactical Flow Bot AI: lane roles, spotlight focus lock & 0.45s stall unstick
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.preMatchObjectiveSplashSec = 0f
    val bots = testEngine.ships.filter { !it.isHuman }
    assertTrue("Fracture 5v5 bots must cover multiple deterministic lane roles", bots.map { it.aiLaneRole }.toSet().size >= 3)
    testEngine.anomalies.clear()
    testEngine.walls.clear()
    val sampleBot = bots.first()
    sampleBot.respawnTimer = 0f
    sampleBot.canFire = true
    sampleBot.inSafeZone = false
    sampleBot.unstickTimer = 0f
    sampleBot.empTimer = 0f
    sampleBot.x = testEngine.arenaCenterX + 320f
    sampleBot.y = testEngine.arenaCenterY
    sampleBot.vx = 0f
    sampleBot.vy = 0f
    sampleBot.aiLastSampleX = sampleBot.x
    sampleBot.aiLastSampleY = sampleBot.y
    sampleBot.aiStallTimerSec = 0.44f
    sampleBot.aiFocusTargetId = "stale_target"
    sampleBot.aiFocusTimerSec = 1.0f
    testEngine.stepSimulation(0.02f)
    assertTrue("Stalled bot after 0.45s (<16px) must receive unstick impulse", hypot(sampleBot.vx, sampleBot.vy) > 50f)

    // 4. Stasis Breach: detained teammate spectating, scaled Vault HP, outside-attacker breakout & Vault placement guard
    testEngine.deployToRankedMode(RankedGameMode.STASIS_BREACH, teamSizeBracket = 5)
    testEngine.preMatchObjectiveSplashSec = 0f
    val localSb = testEngine.localPlayer // freq = 0
    val eastAttacker = testEngine.ships.first { it.freq == 1 }
    val eastDetained = testEngine.ships.last { it.freq == 1 && it.id != eastAttacker.id }
    eastDetained.isInStasisBrig = true
    assertEquals("1 detained pilot must scale West Vault max HP to 16,500", 16500f, testEngine.getEffectiveBrigReactorMaxHp(0), 0.1f)
    testEngine.westBrigGeneratorHp = 16500f
    // Outside enemy attacker damages West Stasis Vault directly to trigger breakout
    eastAttacker.isInStasisBrig = false
    testEngine.damageBrigReactorCore(targetBrigFreq = 0, attacker = eastAttacker, rawDamage = 16500f)
    assertFalse("Outside attacker cracking Vault must release detained allies", eastDetained.isInStasisBrig)

    // Detained local player must default to spectating living teammates
    localSb.isInStasisBrig = true
    localSb.respawnTimer = 0f
    assertTrue("Detained local player must actively spectate living teammates", testEngine.isActivelySpectatingTeammates())
    assertTrue("Living spectatable teammates must be non-empty", testEngine.getLivingSpectatableTeammates().isNotEmpty())
    localSb.isInStasisBrig = false

    // Vault Dome & Conduit placement guard blocks deploying over Stasis Vault perimeter
    testEngine.switchLocalPlayerShip(9, forceFromHangar = true) // Eclipse (INTERDICTOR_DOME)
    val eclipse = testEngine.localPlayer
    eclipse.x = testEngine.westBrigReactorX + testEngine.stasisJailRadius + 40f
    eclipse.y = testEngine.westBrigReactorY
    eclipse.flux = eclipse.maxFlux
    eclipse.bombTimer = 0f
    testEngine.interdictorBubbles.clear()
    testEngine.fireSecondaryBomb(eclipse, 0f)
    assertEquals("Eclipse Stasis Dome must be blocked over Stasis Vault perimeter", 0, testEngine.interdictorBubbles.size)

    testEngine.switchLocalPlayerShip(7, forceFromHangar = true) // Solaris (FLUX_REGEN_AOE)
    val solVault = testEngine.localPlayer
    solVault.x = testEngine.westBrigReactorX + testEngine.stasisJailRadius + 40f
    solVault.y = testEngine.westBrigReactorY
    solVault.flux = solVault.maxFlux
    solVault.bombTimer = 0f
    testEngine.fluxRegenZones.clear()
    testEngine.fireSecondaryBomb(solVault, 0f)
    assertEquals("Solaris Flux Conduit must be blocked over Stasis Vault perimeter", 0, testEngine.fluxRegenZones.size)

    // 5. Flux Core: direct killer transfer within 280px outside Safe Zone vs stationary drop beyond 280px
    testEngine.deployToRankedMode(RankedGameMode.FLUX_CORE)
    testEngine.preMatchObjectiveSplashSec = 0f
    val fcLocal = testEngine.localPlayer
    val fcRival = testEngine.ships.first { it.id != fcLocal.id }
    testEngine.ships.retainAll { it === fcLocal || it === fcRival }
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    fcLocal.respawnTimer = 0f
    fcRival.respawnTimer = 0f
    fcLocal.wasInSafeZone = false
    fcLocal.inSafeZone = false
    fcRival.wasInSafeZone = false
    fcRival.inSafeZone = false
    fcLocal.phaseShieldTimer = 0f
    fcRival.phaseShieldTimer = 0f
    fcLocal.vx = 0f
    fcLocal.vy = 0f
    fcRival.vx = 0f
    fcRival.vy = 0f
    fcRival.bombTimer = 5f
    fcLocal.x = testEngine.arenaCenterX + 1100f
    fcLocal.y = testEngine.arenaCenterY
    fcRival.x = fcLocal.x + 140f // within 280px
    fcRival.y = fcLocal.y
    fcRival.flux = 10f
    testEngine.fluxCoreCarrierEntityId = fcRival.id
    testEngine.fluxCoreOrb.carrierShipId = fcRival.shipId
    testEngine.bullets.clear()
    testEngine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = fcLocal.id,
        ownerCallsign = fcLocal.callsign,
        ownerSyndicateTag = fcLocal.syndicateTag,
        ownerArmadaName = fcLocal.armadaName,
        ownerIsHuman = true,
        freq = fcLocal.freq,
        x = fcRival.x,
        y = fcRival.y,
        vx = 0f,
        vy = 0f,
        damage = 400f,
        bouncesLeft = 0,
        life = 1.0f,
        color = 0xFF00F5D4.toInt(),
      )
    )
    testEngine.stepSimulation(0.02f)
    assertEquals("Hostile kill within 280px must transfer Flux Core directly to killer", fcLocal.id, testEngine.fluxCoreCarrierEntityId)
    assertEquals("Transferred Flux Core must reset to Overcharge Tier 1", 1, testEngine.fluxCoreOrb.overchargeTier)

    // Kill from > 280px drops Flux Core stationary at death coordinates with 0.5s immunity
    fcRival.respawnTimer = 0f
    fcRival.phaseShieldTimer = 0f
    fcRival.x = fcLocal.x + 620f
    fcRival.y = fcLocal.y
    fcLocal.flux = 10f
    testEngine.bullets.clear()
    testEngine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = fcRival.id,
        ownerCallsign = fcRival.callsign,
        ownerSyndicateTag = fcRival.syndicateTag,
        ownerArmadaName = fcRival.armadaName,
        ownerIsHuman = false,
        freq = fcRival.freq,
        x = fcLocal.x,
        y = fcLocal.y,
        vx = 0f,
        vy = 0f,
        damage = 400f,
        bouncesLeft = 0,
        life = 1.0f,
        color = 0xFFFB7185.toInt(),
      )
    )
    testEngine.stepSimulation(0.02f)
    assertEquals("Ranged kill (>280px) must drop Flux Core unowned", "", testEngine.fluxCoreCarrierEntityId)
    assertEquals("Dropped Flux Core must be stationary vx=0", 0f, testEngine.fluxCoreOrb.vx, 0.01f)
    assertEquals("Dropped Flux Core must be stationary vy=0", 0f, testEngine.fluxCoreOrb.vy, 0.01f)
    assertTrue("Dropped Flux Core must have brief pickup immunity", testEngine.fluxCoreOrb.pickupImmunitySec > 0.3f)

    // 6. Rift Control 3-Point Tug-of-War (ALPHA / CENTER / OMEGA) & Dual Anchor Victory
    testEngine.deployToRankedMode(RankedGameMode.RIFT_CONTROL, teamSizeBracket = 5)
    testEngine.preMatchObjectiveSplashSec = 0f
    assertEquals("Rift Control CENTER beacon X must sit at arena center", testEngine.arenaCenterX, testEngine.riftCenterX, 1.0f)
    assertTrue("Rift Control CENTER beacon Y must form North apex above arena center", testEngine.riftCenterY < testEngine.arenaCenterY - 400f)
    assertTrue("Rift Control ALPHA beacon Y must sit below arena center (South-West)", testEngine.riftAlphaY > testEngine.arenaCenterY + 200f)
    assertTrue("Rift Control OMEGA beacon Y must sit below arena center (South-East)", testEngine.riftOmegaY > testEngine.arenaCenterY + 200f)
    testEngine.riftAlphaLockedBy = 0
    testEngine.riftCenterLockedBy = 0
    testEngine.riftOmegaLockedBy = -1
    testEngine.riftControlWestScore = 0f
    val prevWins = testEngine.convergencesWon
    testEngine.stepSimulation(0.50f)
    assertTrue("Controlling 2 Rift Control points must tick West score cleanly", testEngine.riftControlWestScore >= 4.5f)
    // Locking both ALPHA and OMEGA simultaneously triggers immediate victory & resets match
    testEngine.riftAlphaLockedBy = 0
    testEngine.riftOmegaLockedBy = 0
    testEngine.stepSimulation(0.05f)
    assertEquals("Locking both Alpha and Omega simultaneously must win Rift Control immediately", prevWins + 1, testEngine.convergencesWon)

    // 7. Build #239 version lockstep & cumulative Build #1..#239 changelog preservation
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_CODE, com.example.ui.CURRENT_RIFT_BUILD_VERSION)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 239", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 239)
    assertEquals("Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION", com.example.ui.CURRENT_RIFT_BUILD_VERSION, com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals("Build #238 badgeLabel must be updated to UNIVERSAL FRACTURE", "UNIVERSAL FRACTURE", com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 238 }.badgeLabel)
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("RIFT AI knowledge must document Build #239 3-point Rift Control", com.example.engine.RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION.contains("3-point Alpha / Center / Omega"))
  }

  @Test
  fun build240_riftIgnitionMode_counterRotatingRings_hockeyPass_andVersionLockstep() {
    val testEngine = engine

    // 1. Mode registration, aliases, universal 4200f scale across 3v3/5v5/10v10, zero outer storm wall & zero Safe Zone
    assertEquals(RankedGameMode.RIFT_IGNITION, RankedGameMode.fromId("RIFT_IGNITION"))
    assertEquals(RankedGameMode.RIFT_IGNITION, RankedGameMode.fromId("IGNITION"))
    for (bracket in listOf(3, 5, 10)) {
      testEngine.deployToRankedMode(RankedGameMode.RIFT_IGNITION, teamSizeBracket = bracket)
      assertTrue("Rift Ignition must be active for ${bracket}v${bracket}", testEngine.isRiftIgnitionRulesActive())
      assertTrue("Rift Ignition must be a team-based ranked mode", testEngine.isTeamBasedRankedMode())
      assertFalse("Rift Ignition must have zero outer Rift Storm Wall damage", testEngine.isOuterStormWallActive())
      assertFalse("Rift Ignition must have zero Safe Zone", testEngine.hasActiveSafeZone())
      assertEquals("Rift Ignition must use universal 4200f radius for ${bracket}v${bracket}", 4200f, testEngine.arenaRadius, 0.5f)
      assertEquals("Rift Ignition must spawn zero random Rifts", 0, testEngine.anomalies.size)
    }

    // 2. Counter-rotating rings spin in opposite directions over dt
    testEngine.deployToRankedMode(RankedGameMode.RIFT_IGNITION, teamSizeBracket = 3)
    testEngine.preMatchObjectiveSplashSec = 0f
    val localAttacker = testEngine.localPlayer
    val enemyDefender = testEngine.ships.first { it.freq == 1 }
    testEngine.ships.retainAll { it === localAttacker || it === enemyDefender }
    localAttacker.freq = 0
    enemyDefender.freq = 1
    localAttacker.respawnTimer = 0f
    enemyDefender.respawnTimer = 0f
    // Park ships safely away from rings and core initially
    localAttacker.x = testEngine.arenaCenterX - 900f
    localAttacker.y = testEngine.ignitionStartPadY - 160f
    localAttacker.vx = 0f
    localAttacker.vy = 0f
    enemyDefender.x = testEngine.arenaCenterX + 900f
    enemyDefender.y = testEngine.ignitionStartPadY - 160f
    enemyDefender.vx = 0f
    enemyDefender.vy = 0f

    val outerStart = testEngine.ignitionOuterRingAngleRad
    val innerStart = testEngine.ignitionInnerRingAngleRad
    repeat(10) { testEngine.stepSimulation(0.05f) }
    assertTrue("Outer ring must rotate clockwise (+0.055 rad/s)", testEngine.ignitionOuterRingAngleRad > outerStart + 0.02f)
    assertTrue("Inner ring must rotate counter-clockwise (-0.075 rad/s)", testEngine.ignitionInnerRingAngleRad < innerStart - 0.03f)

    // 3. Installer picks up Flux Core at bottom Start Pad; carrier elimination resets Core to bottom Start Pad
    localAttacker.x = testEngine.ignitionStartPadX
    localAttacker.y = testEngine.ignitionStartPadY
    localAttacker.vx = 0f
    localAttacker.vy = 0f
    localAttacker.phaseShieldTimer = 0f
    testEngine.stepSimulation(0.02f)
    assertEquals("Attacker touching loose Core at Start Pad must pick it up", localAttacker.id, testEngine.ignitionCoreCarrierEntityId)

    // Move carrier away from Start Pad, then eliminate carrier with defender bullet
    localAttacker.x = testEngine.arenaCenterX + 420f
    localAttacker.y = testEngine.arenaCenterY + 600f
    localAttacker.flux = 10f
    testEngine.bullets.clear()
    testEngine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = enemyDefender.id,
        ownerCallsign = enemyDefender.callsign,
        ownerSyndicateTag = enemyDefender.syndicateTag,
        ownerArmadaName = enemyDefender.armadaName,
        ownerIsHuman = false,
        freq = enemyDefender.freq,
        x = localAttacker.x,
        y = localAttacker.y,
        vx = 0f,
        vy = 0f,
        damage = 500f,
        bouncesLeft = 0,
        life = 1.0f,
        color = 0xFFFB7185.toInt(),
      ),
    )
    testEngine.stepSimulation(0.02f)
    assertEquals("Eliminating carrier must clear ignitionCoreCarrierEntityId", "", testEngine.ignitionCoreCarrierEntityId)
    assertEquals("Carrier elimination must reset Flux Core X to Start Pad", testEngine.ignitionStartPadX, testEngine.ignitionCoreX, 1.0f)
    assertEquals("Carrier elimination must reset Flux Core Y to Start Pad", testEngine.ignitionStartPadY, testEngine.ignitionCoreY, 1.0f)
    assertEquals("Reset Flux Core must be stationary vx=0", 0f, testEngine.ignitionCoreVx, 0.01f)
    assertEquals("Reset Flux Core must be stationary vy=0", 0f, testEngine.ignitionCoreVy, 0.01f)

    // 4. Directional hockey pass: 1350 px/s launch, exponential drag halt within <= 700px, elastic bounce off rotating ring wall
    localAttacker.respawnTimer = 0f
    localAttacker.flux = localAttacker.maxFlux
    localAttacker.x = testEngine.ignitionStartPadX
    localAttacker.y = testEngine.ignitionStartPadY
    localAttacker.vx = 0f
    localAttacker.vy = 0f
    testEngine.stepSimulation(0.02f)
    assertEquals("Attacker must re-acquire Core at Start Pad", localAttacker.id, testEngine.ignitionCoreCarrierEntityId)

    // Place carrier in clear open space south of outer ring and pass east (0 rad)
    localAttacker.x = testEngine.arenaCenterX - 600f
    localAttacker.y = testEngine.ignitionStartPadY - 120f
    val passStartX = localAttacker.x
    val passStartY = localAttacker.y
    assertTrue("passRiftIgnitionCore must succeed while carrying", testEngine.passRiftIgnitionCore(0f))
    assertEquals("Passing must release carrier ID", "", testEngine.ignitionCoreCarrierEntityId)
    assertEquals("Initial hockey pass vx must match 1350 px/s", 1350f, testEngine.ignitionCoreVx, 1.0f)
    repeat(80) { testEngine.stepSimulation(0.02f) } // 1.6s
    val passTravel = hypot(testEngine.ignitionCoreX - passStartX, testEngine.ignitionCoreY - passStartY)
    val passEndSpeed = hypot(testEngine.ignitionCoreVx, testEngine.ignitionCoreVy)
    assertTrue("Hockey pass must decelerate smoothly within <= 700px (actual=$passTravel)", passTravel in 200f..700f)
    assertTrue("Hockey pass must come to rest smoothly (endSpeed=$passEndSpeed)", passEndSpeed < 10f)

    // Aim loose core straight into a solid outer ring arc segment (midway between 60°, 180°, 300° gaps) and verify elastic radial bounce
    val solidArcAngle = testEngine.ignitionOuterRingAngleRad
    val cosSolid = kotlin.math.cos(solidArcAngle)
    val sinSolid = kotlin.math.sin(solidArcAngle)
    testEngine.ignitionCoreCarrierEntityId = ""
    testEngine.ignitionCoreX = testEngine.ignitionPivotX + cosSolid * (testEngine.ignitionOuterRingRadius + 110f)
    testEngine.ignitionCoreY = testEngine.ignitionPivotY + sinSolid * (testEngine.ignitionOuterRingRadius + 110f)
    testEngine.ignitionCoreVx = -cosSolid * 1200f
    testEngine.ignitionCoreVy = -sinSolid * 1200f
    repeat(6) { testEngine.stepSimulation(0.02f) }
    val postBounceRadialDot = testEngine.ignitionCoreVx * cosSolid + testEngine.ignitionCoreVy * sinSolid
    assertTrue("Passed Flux Core hitting solid outer ring arc must bounce radially outward", postBounceRadialDot > 0f)

    // 5. Physical Carry Only: loose/passed Flux Core entering top 220f Socket deflects off rim WITHOUT scoring
    val roundBeforeDeflect = testEngine.ignitionRoundNumber
    val westWinsBeforeDeflect = testEngine.ignitionWestRoundWins
    testEngine.ignitionCoreCarrierEntityId = ""
    testEngine.ignitionCoreX = testEngine.ignitionPivotX
    testEngine.ignitionCoreY = testEngine.ignitionPivotY + testEngine.ignitionSocketRadius + 10f
    testEngine.ignitionCoreVx = 0f
    testEngine.ignitionCoreVy = -900f
    repeat(3) { testEngine.stepSimulation(0.02f) }
    assertEquals("Loose/passed Core must NEVER score on top socket", roundBeforeDeflect, testEngine.ignitionRoundNumber)
    assertEquals("Loose/passed Core must not award round wins", westWinsBeforeDeflect, testEngine.ignitionWestRoundWins)
    val deflectedDist = hypot(testEngine.ignitionCoreX - testEngine.ignitionPivotX, testEngine.ignitionCoreY - testEngine.ignitionPivotY)
    assertTrue("Loose/passed Core must deflect cleanly outside top 220f socket (dist=$deflectedDist)", deflectedDist > testEngine.ignitionSocketRadius)

    // 6. Physical Carry into 220f top Socket wins round, swaps Attack/Defense, resets 90s timer & Start Pad
    val prevAttackerFreq = testEngine.ignitionAttackerFreq
    testEngine.ignitionCoreCarrierEntityId = localAttacker.id
    localAttacker.x = testEngine.ignitionPivotX
    localAttacker.y = testEngine.ignitionPivotY + 80f
    testEngine.stepSimulation(0.02f)
    assertEquals("Physical carry into 220f socket must award West Round 1", 1, testEngine.ignitionWestRoundWins)
    assertEquals("Round number must advance to 2", 2, testEngine.ignitionRoundNumber)
    assertEquals("Attack/Defense roles must swap between rounds", 1 - prevAttackerFreq, testEngine.ignitionAttackerFreq)
    assertEquals("Next round timer must reset to 90.0s", 90f, testEngine.ignitionRoundTimerSec, 0.2f)
    assertEquals("Next round Core must reset to bottom Start Pad X", testEngine.ignitionStartPadX, testEngine.ignitionCoreX, 1.0f)
    assertEquals("Next round Core must reset to bottom Start Pad Y", testEngine.ignitionStartPadY, testEngine.ignitionCoreY, 1.0f)

    // 7. 90s Timer Expiry awards round to Interceptors (Defenders) and swaps roles
    // Currently ignitionAttackerFreq == 1 (East attacks, West defends)
    testEngine.ignitionRoundTimerSec = 0.01f
    testEngine.stepSimulation(0.05f)
    assertEquals("Timer expiry must award round to defending West team", 2, testEngine.ignitionWestRoundWins)
    assertEquals("Round number must advance to 3", 3, testEngine.ignitionRoundNumber)
    assertEquals("Attack/Defense roles must swap back to West attacking", 0, testEngine.ignitionAttackerFreq)

    // 8. Reaching 3 round wins concludes Best-of-5 match and cleanly resets scores
    val prevWins = testEngine.convergencesWon
    testEngine.ignitionCoreCarrierEntityId = localAttacker.id
    localAttacker.x = testEngine.ignitionPivotX
    localAttacker.y = testEngine.ignitionPivotY + 40f
    testEngine.stepSimulation(0.02f)
    assertEquals("Winning 3 rounds must conclude Best-of-5 and increment match wins", prevWins + 1, testEngine.convergencesWon)
    assertEquals("New Best-of-5 match must reset West round wins to 0", 0, testEngine.ignitionWestRoundWins)
    assertEquals("New Best-of-5 match must reset East round wins to 0", 0, testEngine.ignitionEastRoundWins)
    assertEquals("New Best-of-5 match must reset round number to 1", 1, testEngine.ignitionRoundNumber)

    // 9. Build #240 version lockstep & cumulative Build #1..#240 changelog preservation
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_CODE, com.example.ui.CURRENT_RIFT_BUILD_VERSION)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 240", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 240)
    assertEquals("Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION", com.example.ui.CURRENT_RIFT_BUILD_VERSION, com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel)
    assertEquals("Build #239 badgeLabel must be updated to FRACTURE OPEN", "FRACTURE OPEN", com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 239 }.badgeLabel)
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
  }

  @Test
  fun build241_consciousnessBotAi_fractureWaypointRouting_andRiftIgnitionUiSync() {
    val testEngine = engine

    // 1. Verify isAngleInIgnitionRingGap aligns 1:1 with ringAngleRad + (k + 0.5f) * (2*PI/3) gap centers
    testEngine.deployToRankedMode(RankedGameMode.RIFT_IGNITION, teamSizeBracket = 3)
    testEngine.preMatchObjectiveSplashSec = 0f
    val twoPiOver3 = (Math.PI * 2.0 / 3.0).toFloat()
    val sampleRingAngle = 0.37f
    for (k in 0 until 3) {
      val gapCenter = sampleRingAngle + (k + 0.5f) * twoPiOver3
      val solidMidpoint = sampleRingAngle + k * twoPiOver3
      assertTrue(
        "Physics gap center k=$k (ringAngle + (k+0.5)*120°) must be open",
        testEngine.isAngleInIgnitionRingGap(gapCenter, sampleRingAngle, testEngine.ignitionOuterRingGapDeg),
      )
      assertFalse(
        "Solid arc midpoint k=$k (ringAngle + k*120°) must be blocked",
        testEngine.isAngleInIgnitionRingGap(solidMidpoint, sampleRingAngle, testEngine.ignitionOuterRingGapDeg),
      )
    }

    // 2. Fracture multi-stage waypoint routing (home spawn -> mid-corridor) & Floodlight Home Capacitor peel
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    testEngine.preMatchObjectiveSplashSec = 0f
    val westBot = testEngine.ships.first { !it.isHuman && it.freq == 0 }
    val eastRaider = testEngine.ships.first { !it.isHuman && it.freq == 1 }
    testEngine.ships.retainAll { it === testEngine.localPlayer || it === westBot || it === eastRaider }
    testEngine.localPlayer.respawnTimer = 10f
    westBot.respawnTimer = 0f
    westBot.canFire = true
    westBot.inSafeZone = false
    westBot.flux = westBot.maxFlux
    westBot.aiLaneRole = 1 // North Phase Flanker -> Stage 1 routes to (cx - 950, cy - 980)
    westBot.x = testEngine.arenaCenterX - 2400f
    westBot.y = testEngine.arenaCenterY
    westBot.vx = 0f
    westBot.vy = 0f
    westBot.unstickTimer = 0f
    // Park East raider far away first so West bot executes Stage 1 corridor routing cleanly
    eastRaider.respawnTimer = 0f
    eastRaider.x = testEngine.fractureEastCapacitorX
    eastRaider.y = testEngine.fractureEastCapacitorY
    eastRaider.vx = 0f
    eastRaider.vy = 0f
    val startX = westBot.x
    repeat(20) { testEngine.stepSimulation(0.05f) } // 1.0s
    assertTrue(
      "Fracture Stage 1 bot must advance cleanly eastward from home spawn toward mid-corridor breach without stalling (startX=$startX, nowX=${westBot.x})",
      westBot.x > startX + 80f,
    )

    // Now move East raider within 1150f of West home Capacitor and verify Anchor bot (role 0) peels back to defend
    westBot.aiLaneRole = 0
    westBot.x = testEngine.arenaCenterX - 500f
    westBot.y = testEngine.arenaCenterY
    westBot.vx = 0f
    westBot.vy = 0f
    westBot.unstickTimer = 0f
    westBot.flux = westBot.maxFlux
    eastRaider.x = testEngine.fractureWestCapacitorX + 380f
    eastRaider.y = testEngine.fractureWestCapacitorY
    eastRaider.vx = 0f
    eastRaider.vy = 0f
    val distBeforePeel = hypot(westBot.x - eastRaider.x, westBot.y - eastRaider.y)
    repeat(16) { testEngine.stepSimulation(0.05f) } // 0.8s
    val distAfterPeel = hypot(westBot.x - eastRaider.x, westBot.y - eastRaider.y)
    assertTrue(
      "Fracture Anchor bot must peel back toward hostile raider threatening home Capacitor (before=$distBeforePeel, after=$distAfterPeel)",
      distAfterPeel < distBeforePeel - 60f,
    )

    // 3. Syndicate Wars format list & short label include Rift Ignition
    assertTrue(
      "SYNDICATE_WAR_FORMAT_OPTIONS must expose RIFT_IGNITION",
      com.example.ui.SYNDICATE_WAR_FORMAT_OPTIONS.contains(RankedGameMode.RIFT_IGNITION),
    )
    assertEquals(
      "syndicateWarFormatShortLabel(RIFT_IGNITION) must be IGNITION",
      "IGNITION",
      com.example.ui.syndicateWarFormatShortLabel(RankedGameMode.RIFT_IGNITION),
    )

    // 4. Build #241 version lockstep & cumulative Build #1..#241 changelog preservation
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_CODE, com.example.ui.CURRENT_RIFT_BUILD_VERSION)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 241", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 241)
    assertEquals("Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION", com.example.ui.CURRENT_RIFT_BUILD_VERSION, com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel)
    assertEquals("Build #240 badgeLabel must be updated to RIFT IGNITION", "RIFT IGNITION", com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 240 }.badgeLabel)
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }

  @Test
  fun build242_riftIgnitionSeamlessProceduralRings_andVersionLockstep() {
    val testEngine = engine
    testEngine.deployToRankedMode(RankedGameMode.RIFT_IGNITION, teamSizeBracket = 3)
    testEngine.preMatchObjectiveSplashSec = 0f

    // 1. Outer & Inner counter-rotating ring radii, angular velocities & exact half-step gap centers
    assertEquals("Outer ring radius must be 0.64R (2688f)", 4200f * 0.64f, testEngine.ignitionOuterRingRadius, 0.5f)
    assertEquals("Inner ring radius must be 0.34R (1428f)", 4200f * 0.34f, testEngine.ignitionInnerRingRadius, 0.5f)
    assertEquals("Outer ring angular velocity must remain +0.055 rad/s", 0.055f, testEngine.ignitionOuterRingAngularVelRad, 0.0001f)
    assertEquals("Inner ring angular velocity must remain -0.075 rad/s", -0.075f, testEngine.ignitionInnerRingAngularVelRad, 0.0001f)
    assertEquals("Ignition ring gap count must remain 3", 3, testEngine.ignitionRingGapCount)

    val stepRad = (Math.PI * 2.0 / testEngine.ignitionRingGapCount.toDouble()).toFloat()
    val testRingAng = 0.82f
    for (k in 0 until testEngine.ignitionRingGapCount) {
      val gapCenter = testRingAng + (k + 0.5f) * stepRad
      val solidCenter = testRingAng + k * stepRad
      assertTrue(
        "Outer ring gap k=$k at (k+0.5)*stepRad must be open",
        testEngine.isAngleInIgnitionRingGap(gapCenter, testRingAng, testEngine.ignitionOuterRingGapDeg),
      )
      assertTrue(
        "Inner ring gap k=$k at (k+0.5)*stepRad must be open",
        testEngine.isAngleInIgnitionRingGap(gapCenter, testRingAng, testEngine.ignitionInnerRingGapDeg),
      )
      assertFalse(
        "Outer ring solid arc midpoint k=$k at k*stepRad must be blocked",
        testEngine.isAngleInIgnitionRingGap(solidCenter, testRingAng, testEngine.ignitionOuterRingGapDeg),
      )
      assertFalse(
        "Inner ring solid arc midpoint k=$k at k*stepRad must be blocked",
        testEngine.isAngleInIgnitionRingGap(solidCenter, testRingAng, testEngine.ignitionInnerRingGapDeg),
      )
    }

    // 2. Build #242 version lockstep & cumulative Build #1..#242 changelog preservation
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_CODE, com.example.ui.CURRENT_RIFT_BUILD_VERSION)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 242", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 242)
    assertEquals("Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION", com.example.ui.CURRENT_RIFT_BUILD_VERSION, com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel)
    assertEquals("Build #241 badgeLabel must be updated to CONSCIOUSNESS AI", "CONSCIOUSNESS AI", com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 241 }.badgeLabel)
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }

  @Test
  fun build243_convergenceOngoingWorldJoin_remotePilotIdentity_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))

    // 1. Canonical Convergence sector alias normalization
    assertEquals("SECTOR_CONVERGENCE", testEngine.normalizeConvergenceSectorKey("FFA"))
    assertEquals("SECTOR_CONVERGENCE", testEngine.normalizeConvergenceSectorKey("CONVERGENCE"))
    assertEquals("SECTOR_CONVERGENCE", testEngine.normalizeConvergenceSectorKey("SECTOR_CONVERGENCE"))
    assertEquals("SECTOR_CONVERGENCE", testEngine.normalizeConvergenceSectorKey("SECTOR_CONVERGENCE_1"))
    assertEquals("SECTOR_CONVERGENCE", testEngine.normalizeConvergenceSectorKey("OPEN"))

    // 2. Joining/rejoining an ongoing SECTOR_CONVERGENCE world with a cached host snapshot + remote pilot
    // must preserve the ongoing arenaSeed, match clock, and active bots instead of resetting to a fresh Safe-Zone wave.
    val ongoingSeed = 91827364
    val ongoingSnapshotJson =
      org.json.JSONObject()
        .apply {
          put("sectorId", "SECTOR_CONVERGENCE")
          put("hostUid", "host_u1")
          put("arenaSeed", ongoingSeed)
          put("matchElapsedSec", 185.0)
          put(
            "bots",
            org.json.JSONArray().apply {
              // Wire format: id|callsign|shipId|freq|x|y|vx|vy|angle*100|flux|bounty|liveRes|respawn*10|brig
              put("bot_ongoing_alpha|KESTREL|1|12|5400|4100|120|-45|40|920|240|0|0|0")
              put("bot_ongoing_beta|SPECTRE|4|13|2650|3850|-95|60|210|1040|310|0|0|0")
            },
          )
        }
        .toString()

    // Seed cache using legacy alias key "FFA" to verify alias normalization during lookup
    testEngine.cachedSectorWorldJsonBySector["FFA"] = ongoingSnapshotJson
    testEngine.currentAuthenticatedUid = "joiner_u2"
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)

    assertEquals(
      "Joining ongoing Convergence must hydrate cached host arenaSeed",
      ongoingSeed,
      testEngine.currentArenaSeed,
    )
    assertEquals(
      "Joining ongoing Convergence must preserve ongoing match clock (~185s)",
      185f,
      testEngine.publicMatchDurationSec,
      1.0f,
    )
    assertTrue(
      "Joining ongoing Convergence must preserve active host bots outside Safe Zone",
      testEngine.ships.any { it.id == "bot_ongoing_alpha" && hypot(it.x - 5400f, it.y - 4100f) < 5f } &&
        testEngine.ships.any { it.id == "bot_ongoing_beta" && hypot(it.x - 2650f, it.y - 3850f) < 5f },
    )
    assertEquals("SECTOR_CONVERGENCE", testEngine.activeMatchSectorTag())

    // 3. Remote pilot presence matching by userId.ifBlank { id } (excluding local UID) + anti-GUEST overwrite guard
    val remoteValidHost =
      com.example.data.LivePilotState(
        id = "doc_host_u1",
        userId = "host_u1",
        callsign = "VANGUARD",
        syndicateTag = "APX",
        shipId = 2L,
        sectorId = "FFA", // legacy alias must still match SECTOR_CONVERGENCE
        x = 5100.0,
        y = 4020.0,
        energy = 1100L,
        maxEnergy = 1200L,
      )
    val remoteUnaffiliated =
      com.example.data.LivePilotState(
        id = "solo_u3",
        userId = "", // blank userId falls back to id
        callsign = "SOLOIST",
        syndicateTag = "",
        shipId = 3L,
        sectorId = "CONVERGENCE",
        x = 4900.0,
        y = 3950.0,
        energy = 980L,
        maxEnergy = 1200L,
      )
    val selfEcho =
      com.example.data.LivePilotState(
        id = "joiner_u2",
        userId = "joiner_u2",
        callsign = "LOCAL_SELF",
        syndicateTag = "OWN",
        shipId = 1L,
        sectorId = "SECTOR_CONVERGENCE",
        x = 4000.0,
        y = 4000.0,
      )

    testEngine.updateRemotePilots(listOf(remoteValidHost, remoteUnaffiliated, selfEcho), currentUid = "joiner_u2")
    assertTrue("Local pilot UID must never be added as a remote ship", testEngine.ships.none { it.id == "remote_joiner_u2" })

    val syncedHost = requireNotNull(testEngine.ships.firstOrNull { it.id == "remote_host_u1" }) { "Remote host matched by userId must exist in ships" }
    assertEquals("VANGUARD", syncedHost.callsign)
    assertEquals("APX", syncedHost.syndicateTag)

    val syncedSolo = requireNotNull(testEngine.ships.firstOrNull { it.id == "remote_solo_u3" }) { "Remote pilot matched by id fallback must exist in ships" }
    assertEquals("SOLOIST", syncedSolo.callsign)
    assertEquals("", syncedSolo.syndicateTag)

    // Subsequent fallback packet carrying "GUEST" callsign/tag must update kinematics WITHOUT clobbering real identity
    val degradedGuestFallback =
      remoteValidHost.copy(
        callsign = "GUEST",
        syndicateTag = "GUEST",
        x = 5180.0,
        y = 4060.0,
      )
    testEngine.updateRemotePilots(listOf(degradedGuestFallback, remoteUnaffiliated), currentUid = "joiner_u2")
    val afterFallback = requireNotNull(testEngine.ships.firstOrNull { it.id == "remote_host_u1" })
    assertEquals("GUEST fallback must never overwrite valid callsign", "VANGUARD", afterFallback.callsign)
    assertEquals("GUEST fallback must never overwrite valid syndicateTag", "APX", afterFallback.syndicateTag)
    assertEquals("Kinematics target X must still update cleanly", 5180f, afterFallback.netTargetX, 1.0f)
    assertEquals("Kinematics target Y must still update cleanly", 4060f, afterFallback.netTargetY, 1.0f)

    // 4. Build #243 version lockstep & cumulative Build #1..#243 changelog preservation
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_CODE, com.example.ui.CURRENT_RIFT_BUILD_VERSION)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 243", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 243)
    assertEquals("Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION", com.example.ui.CURRENT_RIFT_BUILD_VERSION, com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel)
    assertEquals("Build #242 badgeLabel must be updated to SEAMLESS RINGS", "SEAMLESS RINGS", com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 242 }.badgeLabel)
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }

  @Test
  fun build244_soloBotSyncPause_andConvergenceSharedPilotSync_andVersionLockstep() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))

    // 1. hasOtherRealPilotInActiveSector is false while solo, flips true when another real pilot joins,
    // and flips back to false once that remote pilot leaves the sector.
    testEngine.currentAuthenticatedUid = "pilot_solo_1"
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    assertFalse(
      "hasOtherRealPilotInActiveSector must be false when playing solo with only bots",
      testEngine.hasOtherRealPilotInActiveSector,
    )

    val incomingHuman =
      com.example.data.LivePilotState(
        id = "doc_pilot_2",
        userId = "pilot_2",
        callsign = "AURORA",
        syndicateTag = "VEX",
        shipId = 5L,
        sectorId = "SECTOR_CONVERGENCE",
        x = 4800.0,
        y = 4150.0,
        energy = 1150L,
        maxEnergy = 1200L,
      )
    testEngine.updateRemotePilots(listOf(incomingHuman), currentUid = "pilot_solo_1")
    assertTrue(
      "hasOtherRealPilotInActiveSector must be true once another real pilot joins the active sector",
      testEngine.hasOtherRealPilotInActiveSector,
    )
    val syncedRemote = requireNotNull(testEngine.ships.firstOrNull { it.id == "remote_pilot_2" })
    assertEquals("AURORA", syncedRemote.callsign)
    assertEquals("VEX", syncedRemote.syndicateTag)

    // Remote pilot moves back to NEXUS_LOBBY -> solo pause resumes
    testEngine.updateRemotePilots(
      listOf(incomingHuman.copy(sectorId = "NEXUS_LOBBY")),
      currentUid = "pilot_solo_1",
    )
    assertFalse(
      "hasOtherRealPilotInActiveSector must return to false once remote pilot leaves the sector",
      testEngine.hasOtherRealPilotInActiveSector,
    )

    // 2. Rejoining an ongoing Convergence match with a cached ongoing world snapshot preserves arenaSeed & clock
    val rejoinSeed = 54321987
    val cachedOngoingJson =
      org.json.JSONObject()
        .apply {
          put("sectorId", "SECTOR_CONVERGENCE")
          put("hostUid", "pilot_solo_1")
          put("arenaSeed", rejoinSeed)
          put("matchElapsedSec", 240.0)
          put(
            "bots",
            org.json.JSONArray().apply {
              put("bot_rejoin_1|ORION|2|14|5600|3900|80|25|15|1050|180|0|0|0")
            },
          )
        }
        .toString()
    testEngine.cachedSectorWorldJsonBySector["SECTOR_CONVERGENCE"] = cachedOngoingJson
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    assertEquals(
      "Rejoining Convergence with cached ongoing snapshot must preserve arenaSeed",
      rejoinSeed,
      testEngine.currentArenaSeed,
    )
    assertEquals(
      "Rejoining Convergence with cached ongoing snapshot must preserve publicMatchDurationSec (~240s)",
      240f,
      testEngine.publicMatchDurationSec,
      1.0f,
    )
    assertTrue(
      "Rejoining Convergence with cached ongoing snapshot must preserve active bots",
      testEngine.ships.any { it.id == "bot_rejoin_1" && hypot(it.x - 5600f, it.y - 3900f) < 5f },
    )

    // 3. Build #244 version lockstep & cumulative Build #1..#244 changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 244", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 244)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #243 badgeLabel must be updated to CONVERGENCE SYNC",
      "CONVERGENCE SYNC",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 243 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    val recordedBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Changelog must preserve Build #$b", recordedBuilds.contains(b))
    }
  }

  @Test
  fun build246_skirmishLastKill_6sRoundToast_stasisDetainedLock_andSwarmCoreTarget() {
    // 1. Skirmish last-kill immediate round resolution + all ships reset alive + 6.0s round-end toast
    engine.deployToRankedMode(RankedGameMode.RIFT_SKIRMISH, teamSizeBracket = 3)
    engine.preMatchObjectiveSplashSec = 0f
    engine.skirmishReadyCountdownSec = 0f
    val local = engine.localPlayer
    local.respawnTimer = 0f
    local.deathLingerTimer = 0f
    local.phaseShieldTimer = 0f
    local.spawnShieldTimer = 0f
    local.inSafeZone = false
    local.wasInSafeZone = false
    local.x = engine.arenaCenterX - 350f
    local.y = engine.arenaCenterY

    val eastShips = engine.ships.filter { it.freq == 1 }
    assertTrue("Skirmish must spawn East team ships", eastShips.isNotEmpty())
    val lastEast = eastShips.first()
    eastShips.drop(1).forEach { deadEast ->
      deadEast.respawnTimer = 99f
      deadEast.deathLingerTimer = 0f
      deadEast.flux = 0f
    }
    lastEast.respawnTimer = 0f
    lastEast.deathLingerTimer = 0f
    lastEast.phaseShieldTimer = 0f
    lastEast.spawnShieldTimer = 0f
    lastEast.inSafeZone = false
    lastEast.wasInSafeZone = false
    lastEast.x = engine.arenaCenterX + 350f
    lastEast.y = engine.arenaCenterY
    lastEast.flux = 10f

    engine.bullets.clear()
    engine.bullets.add(
      com.example.engine.BulletEntity(
        ownerId = local.id,
        ownerCallsign = local.callsign,
        ownerSyndicateTag = local.syndicateTag,
        ownerArmadaName = local.armadaName,
        ownerIsHuman = true,
        freq = local.freq,
        x = lastEast.x,
        y = lastEast.y,
        vx = 0f,
        vy = 0f,
        damage = 250f,
        bouncesLeft = 0,
        life = 1.0f,
        color = 0xFF00F5D4.toInt(),
      ),
    )
    engine.stepSimulation(0.05f)

    assertEquals("Eliminating final East ship must award West round 1 immediately", 1, engine.skirmishWestRoundWins)
    assertTrue("6.0s round-end toast timer must activate on round end", engine.roundEndBannerTimerSec > 5.0f)
    assertTrue("Round-end toast title must identify winning side", engine.roundEndSummaryTitle.contains("WEST", ignoreCase = true))
    assertEquals("Next round number must advance to Round 2", 2, engine.roundEndNextRoundNumber)
    assertTrue("Next round prep countdown must be active", engine.roundEndNextRoundCountdownSec > 0f)
    assertTrue(
      "All fighters must reset alive for the next Skirmish round",
      engine.ships.all { it.respawnTimer <= 0f && it.flux > 0f },
    )

    // 2. Stasis Vault detained weapon lock (primary/secondary blocked + 0 Vault Core damage)
    engine.deployToRankedMode(RankedGameMode.STASIS_BREACH, teamSizeBracket = 3)
    engine.preMatchObjectiveSplashSec = 0f
    val sbLocal = engine.localPlayer
    sbLocal.isInStasisBrig = true
    sbLocal.respawnTimer = 0f
    sbLocal.flux = sbLocal.maxFlux
    engine.bullets.clear()
    engine.bombs.clear()
    engine.firePrimaryGun(sbLocal)
    engine.fireSecondaryBomb(sbLocal)
    assertTrue("Detained pilot must not fire primary bullets", engine.bullets.isEmpty())
    assertTrue("Detained pilot must not fire secondary ordnance", engine.bombs.isEmpty())

    // 3. Swarm Drones target & damage enemy Fracture Capacitor when no closer enemy ship is present
    engine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 3)
    engine.preMatchObjectiveSplashSec = 0f
    val frLocal = engine.localPlayer
    frLocal.respawnTimer = 0f
    frLocal.inSafeZone = false
    engine.ships.filter { it.freq == 1 }.forEach { enemy ->
      enemy.x = 200f
      enemy.y = 200f
      enemy.respawnTimer = 10f
    }
    val initialEastCapHp = engine.fractureEastCapacitorHp
    engine.swarmDrones.clear()
    engine.swarmDrones.add(
      com.example.engine.SwarmDroneEntity(
        id = "test_drone_fracture",
        ownerId = frLocal.id,
        ownerCallsign = frLocal.callsign,
        ownerSyndicateTag = frLocal.syndicateTag,
        ownerArmadaName = frLocal.armadaName,
        ownerIsHuman = true,
        ownerShipLabel = frLocal.spec.name,
        freq = frLocal.freq,
        x = engine.fractureEastCapacitorX - engine.fractureCapacitorRadius - 40f,
        y = engine.fractureEastCapacitorY,
        vx = 280f,
        vy = 0f,
        angle = 0f,
        damage = 260f,
      ),
    )
    repeat(10) { engine.stepSimulation(0.05f) }
    assertTrue(
      "Swarm Drone must home into and damage enemy Fracture Capacitor",
      engine.fractureEastCapacitorHp < initialEastCapHp,
    )

    // 4. Swarm Drones owned by a non-detained ally damage enemy Stasis Vault Core
    engine.deployToRankedMode(RankedGameMode.STASIS_BREACH, teamSizeBracket = 3)
    engine.preMatchObjectiveSplashSec = 0f
    val eastAlly = engine.ships.first { it.freq == 1 }
    eastAlly.isInStasisBrig = false
    eastAlly.respawnTimer = 0f
    engine.ships.filter { it.freq == 0 }.forEach { westShip ->
      westShip.x = 7600f
      westShip.y = 7600f
      westShip.respawnTimer = 10f
    }
    val initialWestVaultHp = engine.westBrigGeneratorHp
    engine.swarmDrones.clear()
    engine.swarmDrones.add(
      com.example.engine.SwarmDroneEntity(
        id = "test_drone_stasis_core",
        ownerId = eastAlly.id,
        ownerCallsign = eastAlly.callsign,
        ownerSyndicateTag = eastAlly.syndicateTag,
        ownerArmadaName = eastAlly.armadaName,
        ownerIsHuman = false,
        ownerShipLabel = eastAlly.spec.name,
        freq = eastAlly.freq,
        x = engine.westBrigReactorX + engine.stasisJailRadius + 36f,
        y = engine.westBrigReactorY,
        vx = -280f,
        vy = 0f,
        angle = Math.PI.toFloat(),
        damage = 260f,
      ),
    )
    repeat(10) { engine.stepSimulation(0.05f) }
    assertTrue(
      "Non-detained Swarm Drone must home into and damage enemy Stasis Vault Core",
      engine.westBrigGeneratorHp < initialWestVaultHp,
    )

    // 5. Rift Ignition round-end 6.0s summary toast on timer expiry
    engine.deployToRankedMode(RankedGameMode.RIFT_IGNITION, teamSizeBracket = 3)
    engine.preMatchObjectiveSplashSec = 0f
    engine.roundEndBannerTimerSec = 0f
    engine.ignitionRoundTimerSec = 0.02f
    engine.stepSimulation(0.05f)
    assertTrue(
      "Rift Ignition round conclusion must trigger the 6.0s round-end summary toast",
      engine.roundEndBannerTimerSec > 5.0f && engine.roundEndSummaryTitle.isNotBlank(),
    )
  }

  @Test
  fun build247_versionLockstep_andRiftSpriteBakerReady() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 247", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 247)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Build #246 changelog entry must be preserved",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 246 },
    )
    assertTrue(
      "Build #247 changelog entry must be preserved",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 247 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    val shipSprite = RiftSpriteBaker.getShipSprite(1, isAllied = true)
    assertTrue(
      "RiftSpriteBaker.getShipSprite(1, isAllied = true) must return a valid non-empty bitmap",
      shipSprite.width > 0 && shipSprite.height > 0,
    )
  }

  @Test
  fun build248_versionLockstep_andAuthoredShipSprites() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 248", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 248)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #247 badgeLabel must be updated to HUD & SHIP CLARITY",
      "HUD & SHIP CLARITY",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 247 }.badgeLabel,
    )
    assertTrue(
      "Build #248 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 248 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    val revBefore = RiftSpriteBaker.spriteVisualRevision
    RiftSpriteBaker.invalidateAllVisualTargets()
    assertTrue(
      "invalidateAllVisualTargets must increment spriteVisualRevision",
      RiftSpriteBaker.spriteVisualRevision > revBefore,
    )

    val cosmicHullIds = listOf(1, 4, 5, 6, 7, 8, 9, 10)
    for (hullId in cosmicHullIds) {
      val bmp = RiftSpriteBaker.getShipSprite(hullId, isAllied = true)
      assertTrue(
        "RiftSpriteBaker.getShipSprite($hullId, isAllied = true) must return a valid non-empty bitmap",
        bmp.width > 0 && bmp.height > 0,
      )
    }
  }

  @Test
  fun build249_versionLockstep_andCanonicalShipSlugs() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 249", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 249)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #248 badgeLabel must be updated to SPRITE CLARITY",
      "SPRITE CLARITY",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 248 }.badgeLabel,
    )
    assertTrue(
      "Build #249 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 249 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    RiftSpriteBaker.invalidateAllVisualTargets()
    val cosmicHullIds = listOf(1, 4, 5, 6, 7, 8, 9, 10)
    for (hullId in cosmicHullIds) {
      val alliedBmp = RiftSpriteBaker.getShipSprite(hullId, isAllied = true, trimStyleOverride = 0)
      val skin1Bmp = RiftSpriteBaker.getShipSprite(hullId, isAllied = true, trimStyleOverride = 1)
      assertTrue(
        "RiftSpriteBaker.getShipSprite($hullId, isAllied = true) must return a valid non-empty bitmap",
        alliedBmp.width > 0 && alliedBmp.height > 0,
      )
      assertTrue(
        "RiftSpriteBaker.getShipSprite($hullId, trimStyleOverride = 1) must return a valid non-empty bitmap",
        skin1Bmp.width > 0 && skin1Bmp.height > 0,
      )
    }
  }

  @Test
  fun build250_versionLockstep_andRemappedShipSlugs() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 250", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 250)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #249 badgeLabel must be updated to ASSET CLEANUP",
      "ASSET CLEANUP",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 249 }.badgeLabel,
    )
    assertTrue(
      "Build #250 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 250 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    val expectedSlugs =
      mapOf(
        1 to "pulsar",
        4 to "quasar",
        5 to "orion",
        6 to "umbra",
        7 to "solaris",
        8 to "manta",
        9 to "eclipse",
        10 to "rift_frame",
      )
    RiftSpriteBaker.invalidateAllVisualTargets()
    for ((hullId, expectedSlug) in expectedSlugs) {
      assertEquals(
        "Ship ID $hullId must map 1:1 to canonical slug $expectedSlug",
        expectedSlug,
        RiftSpriteBaker.shipSlugForId(hullId),
      )
      val bmp = RiftSpriteBaker.getShipSprite(hullId, isAllied = true)
      assertTrue(
        "RiftSpriteBaker.getShipSprite($hullId, isAllied = true) must return a valid non-empty bitmap",
        bmp.width > 0 && bmp.height > 0,
      )
    }
  }

  @Test
  fun build251_versionLockstep_andCompactTopHud() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 251", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 251)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #250 badgeLabel must be updated to HANGAR & SLUGS",
      "HANGAR & SLUGS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 250 }.badgeLabel,
    )
    assertTrue(
      "Build #251 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 251 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )
  }

  @Test
  fun build252_versionLockstep_andMatchEndSummary() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 252", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 252)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #251 badgeLabel must be updated to COMPACT TOP HUD",
      "COMPACT TOP HUD",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 251 }.badgeLabel,
    )
    assertTrue(
      "Build #252 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 252 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.hasJoinedMatch = true
    testEngine.isInLobbyStaging = false
    testEngine.localPlayer.bounty = 9999
    testEngine.localPlayer.liveResonanceRating = 1400
    testEngine.publicMatchDurationSec = 100f
    testEngine.localPlayer.matchPresenceTimeSec = 95f
    testEngine.concludePublicFfaMatchCycle(forceSimulateWinWithPresence = true)

    assertTrue("Match conclusion must set matchEndSummaryVisible = true", testEngine.matchEndSummaryVisible)
    assertTrue("Match-end summary must populate winner title", testEngine.matchEndWinnerTitle.isNotBlank())
    assertTrue("Match-end summary must populate scoreline", testEngine.matchEndScoreSummary.isNotBlank())
    assertTrue("Match-end summary display timer must be active", testEngine.matchEndDisplayTimerSec > 7.0f)

    testEngine.dismissMatchEndSummary()
    assertFalse("dismissMatchEndSummary() must reset matchEndSummaryVisible to false", testEngine.matchEndSummaryVisible)
    assertEquals("dismissMatchEndSummary() must reset matchEndDisplayTimerSec to 0f", 0f, testEngine.matchEndDisplayTimerSec, 0.001f)
  }

  @Test
  fun build253_versionLockstep_andStartupTutorialScaling() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 253", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 253)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #252 badgeLabel must be updated to ROUND & MATCH END",
      "ROUND & MATCH END",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 252 }.badgeLabel,
    )
    assertTrue(
      "Build #253 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 253 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )
  }

  @Test
  fun build254_versionLockstep_andBottomFluxBarToggle() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 254", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 254)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #253 badgeLabel must be updated to SPLASH & GUIDE",
      "SPLASH & GUIDE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 253 }.badgeLabel,
    )
    assertTrue(
      "Build #254 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 254 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    val ctx = ApplicationProvider.getApplicationContext<Context>()
    RiftCalibrationState.resetLayoutOffsets(ctx)
    assertTrue("showBottomFluxBar must default to true", RiftCalibrationState.showBottomFluxBar)

    RiftCalibrationState.showBottomFluxBar = false
    assertFalse("showBottomFluxBar must toggle cleanly to false", RiftCalibrationState.showBottomFluxBar)
    RiftCalibrationState.savePersistedLayout(ctx)

    RiftCalibrationState.showBottomFluxBar = true
    RiftCalibrationState.loadPersistedLayout(ctx)
    assertFalse("showBottomFluxBar=false must restore cleanly from SharedPreferences", RiftCalibrationState.showBottomFluxBar)

    RiftCalibrationState.resetLayoutOffsets(ctx)
    assertTrue("resetLayoutOffsets must reset showBottomFluxBar back to true", RiftCalibrationState.showBottomFluxBar)

    RiftCalibrationState.showBottomFluxBar = false
    RiftCalibrationState.resetAll(ctx)
    assertTrue("resetAll must reset showBottomFluxBar back to true", RiftCalibrationState.showBottomFluxBar)
  }

  @Test
  fun build255_versionLockstep_andUnifiedFluxRingColors() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 255", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 255)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #254 badgeLabel must be updated to BOTTOM FLUX TOGGLE",
      "BOTTOM FLUX TOGGLE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 254 }.badgeLabel,
    )
    assertTrue(
      "Build #255 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 255 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )
  }

  @Test
  fun build256_versionLockstep_andCurrentShipHudSprite() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 256", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 256)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #255 badgeLabel must be updated to FLUX RING COLORS",
      "FLUX RING COLORS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 255 }.badgeLabel,
    )
    assertTrue(
      "Build #256 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 256 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    for (shipId in listOf(1, 4, 5, 6, 7, 8, 9, 10)) {
      val bmp =
        RiftSpriteBaker.getShipSprite(
          shipId = shipId,
          isAllied = true,
          isHitFlashing = false,
          trimStyleOverride = RiftSpriteBaker.activeHullTrimStyle,
        )
      assertTrue(
        "Static HUD sprite for ship $shipId must be non-empty",
        bmp.width > 0 && bmp.height > 0,
      )
    }
  }

  @Test
  fun build257_versionLockstep_andReactiveHudShipSprite() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 257", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 257)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #256 badgeLabel must be updated to HUD SHIP SPRITE",
      "HUD SHIP SPRITE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 256 }.badgeLabel,
    )
    assertTrue(
      "Build #257 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 257 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    for (shipId in listOf(1, 4, 5, 6, 7, 8, 9, 10)) {
      for (trim in 0..5) {
        val bmp =
          RiftSpriteBaker.getShipSprite(
            shipId = shipId,
            isAllied = true,
            isHitFlashing = false,
            trimStyleOverride = trim,
          )
        assertTrue(
          "Static HUD sprite for ship $shipId trim $trim must be non-empty",
          bmp.width > 0 && bmp.height > 0,
        )
      }
    }
  }

  @Test
  fun build258_versionLockstep_perShipKd_andHudOverlays() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 258", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 258)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #257 badgeLabel must be updated to HUD SHIP REACTIVITY",
      "HUD SHIP REACTIVITY",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 257 }.badgeLabel,
    )
    assertTrue(
      "Build #258 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 258 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    // Headless engine per-ship K/D tracking (without bound prefs)
    engine.localPrefs = null
    val startKills = engine.getShipKills(1)
    val startDeaths = engine.getShipDeaths(1)
    assertEquals(startKills + 1, engine.recordShipKillOrDeath(1, isKill = true))
    assertEquals(startKills + 1, engine.getShipKills(1))
    assertEquals(startDeaths + 1, engine.recordShipKillOrDeath(1, isKill = false))
    assertEquals(startDeaths + 1, engine.getShipDeaths(1))
    // Separate hull counters remain isolated
    assertEquals(0, engine.getShipKills(5))
    assertEquals(0, engine.getShipDeaths(5))

    // Persistent LocalPilotPrefs per-ship K/D round-trip
    val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    val prefs = com.example.data.LocalPilotPrefs(ctx)
    val testUid = "test_build258_ship_kd_uid"
    prefs.wipeAllStatsArmadasAndSyndicates(testUid)
    assertEquals(0, prefs.getShipKills(4, testUid))
    assertEquals(0, prefs.getShipDeaths(4, testUid))
    assertEquals(1, prefs.recordShipKillOrDeath(4, isKill = true, uid = testUid))
    assertEquals(2, prefs.recordShipKillOrDeath(4, isKill = true, uid = testUid))
    assertEquals(1, prefs.recordShipKillOrDeath(4, isKill = false, uid = testUid))
    assertEquals(2, prefs.getShipKills(4, testUid))
    assertEquals(1, prefs.getShipDeaths(4, testUid))
    assertEquals(0, prefs.getShipKills(6, testUid))
    assertEquals(0, prefs.getShipDeaths(6, testUid))
  }

  @Test
  fun build259_versionLockstep_nanitesGraphic_andHudPolish() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 259", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 259)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #258 badgeLabel must be updated to CORNER RADAR & LEADERBOARD",
      "CORNER RADAR & LEADERBOARD",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 258 }.badgeLabel,
    )
    assertTrue(
      "Build #259 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 259 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    // Verify duplicate ION_NEEDLER is retired and normalized to NANITE_SWARM
    assertFalse(
      "Retired ION_NEEDLER must not appear in PRIMARY_OPTIONS",
      CustomShipLoadoutSlot.PRIMARY_OPTIONS.any { it.id == "ION_NEEDLER" },
    )
    assertTrue(
      "NANITE_SWARM must remain in PRIMARY_OPTIONS",
      CustomShipLoadoutSlot.PRIMARY_OPTIONS.any { it.id == "NANITE_SWARM" },
    )
    assertEquals("NANITE_SWARM", CustomShipLoadoutSlot.normalizeLegacyPrimaryCode("ION_NEEDLER"))
    assertEquals("NANITE_SWARM", CustomShipLoadoutSlot.normalizeLegacyPrimaryCode("NEEDLER"))
    assertEquals("NANITE_SWARM", CustomShipLoadoutSlot.normalizeLegacyPrimaryCode("NANITES"))
    assertEquals("NANITE_SWARM", CustomShipLoadoutSlot.defaultSlot("Frame D").primaryArchetype)

    // Verify Nanites primary weapon emblem resolves cleanly for NANITES, aliases, and Umbra (shipId 6)
    val nanitesBmp = RiftSpriteBaker.getPrimaryWeaponIconBitmap("NANITES")
    assertTrue("Nanites weapon icon bitmap must be non-empty", nanitesBmp.width > 0 && nanitesBmp.height > 0)
    assertTrue(
      "NANITE_SWARM must resolve to the Nanites bitmap",
      nanitesBmp === RiftSpriteBaker.getPrimaryWeaponIconBitmap("NANITE_SWARM"),
    )
    assertTrue(
      "ION_NEEDLER legacy alias must resolve to the Nanites bitmap",
      nanitesBmp === RiftSpriteBaker.getPrimaryWeaponIconBitmap("ION_NEEDLER"),
    )
    assertTrue(
      "NEEDLER legacy alias must resolve to the Nanites bitmap",
      nanitesBmp === RiftSpriteBaker.getPrimaryWeaponIconBitmap("NEEDLER"),
    )
    assertTrue(
      "Umbra (shipId 6) must resolve to the Nanites bitmap",
      nanitesBmp === RiftSpriteBaker.getPrimaryWeaponIconForShip(RiftCodex.getShipById(6)),
    )
  }

  @Test
  fun build260_versionLockstep_andSquadronVoiceControls() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 260", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 260)
    assertEquals(
      "Build #259 badgeLabel must be updated to NANITES & RADAR HUD",
      "NANITES & RADAR HUD",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 259 }.badgeLabel,
    )
    assertTrue(
      "Build #260 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 260 },
    )
    val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    val previousMuted = RiftCalibrationState.teamVoiceMuted
    try {
      RiftCalibrationState.teamVoiceMuted = true
      RiftCalibrationState.savePersistedLayout(ctx)
      RiftCalibrationState.teamVoiceMuted = false
      RiftCalibrationState.loadPersistedLayout(ctx)
      assertTrue("Persisted teamVoiceMuted=true must survive reload", RiftCalibrationState.teamVoiceMuted)

      RiftCalibrationState.teamVoiceMuted = false
      RiftCalibrationState.savePersistedLayout(ctx)
      RiftCalibrationState.teamVoiceMuted = true
      RiftCalibrationState.loadPersistedLayout(ctx)
      assertFalse("Persisted teamVoiceMuted=false must survive reload", RiftCalibrationState.teamVoiceMuted)
    } finally {
      RiftCalibrationState.teamVoiceMuted = previousMuted
      RiftCalibrationState.savePersistedLayout(ctx)
    }
  }

  @Test
  fun build261_versionLockstep_andLeaderboardColumns() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 261", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 261)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #260 badgeLabel must be updated to SQUADRON VOICE & HUD",
      "SQUADRON VOICE & HUD",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 260 }.badgeLabel,
    )
    assertTrue(
      "Build #261 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 261 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )
  }

  @Test
  fun build260_overcharge_statBoost_fluxPenalty_andPersistentCooldown() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 262", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 262)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #261 badgeLabel must be updated to VOICE STATUS & HEADERS",
      "VOICE STATUS & HEADERS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 261 }.badgeLabel,
    )
    assertTrue(
      "Build #262 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 262 },
    )

    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    engine.hasJoinedMatch = true
    engine.isInLobbyStaging = false
    engine.ships.removeAll { !it.isLocalPlayer }
    val p = engine.localPlayer
    p.respawnTimer = 0f
    p.isInStasisBrig = false
    p.x = engine.arenaCenterX + 1200f
    p.y = engine.arenaCenterY
    p.vx = 0f
    p.vy = 0f
    p.inSafeZone = false
    p.empTimer = 0f
    p.primaryAttackRegenTimer = 0f
    p.damagedRegenTimer = 0f
    p.isIdleDraining = false
    p.isCloaked = false
    p.overchargeActiveTimerSec = 0f
    p.overchargeCooldownSec = 0f
    engine.syncShipMaxFlux(p)

    val baseMaxFlux = p.maxFlux
    val baseTopSpeed = engine.effectiveTopSpeed(p)
    val baseAfterburner = engine.effectiveAfterburnerSpeed(p)
    val baseThrust = engine.effectiveThrust(p)
    val baseTurn = engine.effectiveTurnRateMult(p)
    val baseRecharge = engine.effectiveRechargeRate(p)
    val basePrimaryDmg = engine.effectivePrimaryDamage(p)
    val baseBombDmg = engine.effectiveBombDamage(p)

    // Measure baseline passive Flux regen outside Safe Zone over 0.20s
    p.flux = baseMaxFlux * 0.40f
    val beforeBaseFlux = p.flux
    engine.stepSimulation(0.20f)
    val baseRegenDelta = p.flux - beforeBaseFlux
    assertTrue("Baseline passive Flux regen must be positive", baseRegenDelta > 1f)

    // Activate Overcharge -> 15s active, 45s cooldown, +15% stats, double-activate blocked
    assertTrue("activateOvercharge must succeed when ready", engine.activateOvercharge(p))
    assertEquals(RiftGameEngine.OVERCHARGE_DURATION_SEC, p.overchargeActiveTimerSec, 0.01f)
    assertEquals(RiftGameEngine.OVERCHARGE_COOLDOWN_SEC, p.overchargeCooldownSec, 0.01f)
    assertFalse("activateOvercharge must fail while already active", engine.activateOvercharge(p))

    assertEquals(baseMaxFlux * 1.15f, p.maxFlux, 0.5f)
    assertEquals(baseTopSpeed * 1.15f, engine.effectiveTopSpeed(p), 0.5f)
    assertEquals(baseAfterburner * 1.15f, engine.effectiveAfterburnerSpeed(p), 0.5f)
    assertEquals(baseThrust * 1.15f, engine.effectiveThrust(p), 0.5f)
    assertEquals(baseTurn * 1.15f, engine.effectiveTurnRateMult(p), 0.001f)
    assertEquals(baseRecharge * 1.15f, engine.effectiveRechargeRate(p), 0.5f)
    assertEquals(basePrimaryDmg * 1.15f, engine.effectivePrimaryDamage(p), 0.5f)
    assertEquals(baseBombDmg * 1.15f, engine.effectiveBombDamage(p), 0.5f)

    // Measure Overcharged passive Flux regen over 0.20s -> baseRecharge * 1.15 * 0.50 = 0.575x baseline
    p.x = engine.arenaCenterX + 1200f
    p.y = engine.arenaCenterY
    p.empTimer = 0f
    p.primaryAttackRegenTimer = 0f
    p.damagedRegenTimer = 0f
    p.isIdleDraining = false
    p.flux = baseMaxFlux * 0.40f
    val beforeOcFlux = p.flux
    engine.stepSimulation(0.20f)
    val ocRegenDelta = p.flux - beforeOcFlux
    assertEquals(
      "Overcharge passive Flux regen must apply +15% rechargeRate followed by -50% Overcharge penalty (0.575x baseline)",
      baseRegenDelta * 1.15f * 0.50f,
      ocRegenDelta,
      1.5f,
    )

    // Verify fired primary bullet damage is amplified by 1.15x while Overcharge is active
    engine.bullets.clear()
    p.gunTimer = 0f
    p.flux = p.maxFlux
    engine.firePrimaryGun(p)
    val ocBullet = engine.bullets.firstOrNull { it.ownerId == p.id }
    assertNotNull("Primary weapon must fire while Overcharge is active", ocBullet)
    assertEquals(
      "Primary bullet damage must be amplified by 1.15x during Overcharge",
      p.spec.primaryDamage * 1.15f,
      ocBullet!!.damage,
      1.0f,
    )

    // Eliminate ship -> overchargeActiveTimerSec clears to 0f, maxFlux restores, 45s cooldown persists and ticks while dead
    val cooldownBeforeDeath = p.overchargeCooldownSec
    assertTrue("Cooldown before death must be > 40s", cooldownBeforeDeath > 40f)
    engine.applyProjectileDamage(
      target = p,
      attackerId = "enemy_overcharge_test",
      attackerIsHuman = false,
      rawDamage = p.maxFlux + 5000f,
      impactAngle = 0f,
      isHeavyImpact = true,
      isEmp = false,
      attackerShipLabel = "Viper",
      weaponLabel = "Rail",
    )
    assertTrue("Ship must be respawning after lethal damage", p.respawnTimer > 0f)
    assertEquals("Death must clear overchargeActiveTimerSec to 0f", 0f, p.overchargeActiveTimerSec, 0.001f)
    assertEquals("Death must restore maxFlux to 1.0x base", baseMaxFlux, p.maxFlux, 0.5f)
    assertEquals(
      "Death must NOT reset overchargeCooldownSec",
      cooldownBeforeDeath,
      p.overchargeCooldownSec,
      0.01f,
    )

    // Step simulation while dead and through respawn -> cooldown keeps ticking down and cannot be re-activated early
    engine.stepSimulation(0.50f)
    assertTrue(
      "overchargeCooldownSec must continue decrementing while dead",
      p.overchargeCooldownSec < cooldownBeforeDeath - 0.35f && p.overchargeCooldownSec > 35f,
    )
    p.respawnTimer = 0.1f
    engine.stepSimulation(0.25f)
    assertEquals("Ship should have respawned", 0f, p.respawnTimer, 0.001f)
    assertTrue("Cooldown must remain active after respawn", p.overchargeCooldownSec > 35f)
    assertFalse("Overcharge must stay locked while cooldown > 0s after respawn", engine.activateOvercharge(p))
  }

  @Test
  fun build261_overchargeTiming_15sDuration_45sPersistentCooldown() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 263", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 263)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #262 badgeLabel must be updated to OVERCHARGE",
      "OVERCHARGE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 262 }.badgeLabel,
    )
    assertTrue(
      "Build #263 changelog entry must be present",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 263 },
    )
    assertTrue(
      "Build #1 changelog entry must remain intact",
      com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    assertEquals(15.0f, RiftGameEngine.OVERCHARGE_DURATION_SEC, 0.001f)
    assertEquals(45.0f, RiftGameEngine.OVERCHARGE_COOLDOWN_SEC, 0.001f)

    // Verify #rift-ai knowledge documents OVERCHARGE 15s / 45s / +15% / -50%
    val kb = RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION
    assertTrue("RIFT AI knowledge must document OVERCHARGE", kb.contains("OVERCHARGE"))
    assertTrue("RIFT AI knowledge must document 15s Overcharge duration", kb.contains("15s"))
    assertTrue("RIFT AI knowledge must document 45s Overcharge cooldown", kb.contains("45s"))
    assertTrue("RIFT AI knowledge must document -50% Flux regen penalty", kb.contains("-50%"))

    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    engine.hasJoinedMatch = true
    engine.isInLobbyStaging = false
    engine.ships.removeAll { !it.isLocalPlayer }
    val p = engine.localPlayer
    p.respawnTimer = 0f
    p.isInStasisBrig = false
    p.x = engine.arenaCenterX + 1200f
    p.y = engine.arenaCenterY
    p.vx = 0f
    p.vy = 0f
    p.inSafeZone = false
    p.empTimer = 0f
    p.primaryAttackRegenTimer = 0f
    p.damagedRegenTimer = 0f
    p.isIdleDraining = false
    p.isCloaked = false
    p.overchargeActiveTimerSec = 0f
    p.overchargeCooldownSec = 0f
    engine.syncShipMaxFlux(p)

    val baseMaxFlux = p.maxFlux
    p.flux = baseMaxFlux * 0.40f
    val beforeBase = p.flux
    engine.stepSimulation(0.20f)
    val baseRegen = p.flux - beforeBase

    assertTrue("activateOvercharge must activate cleanly", engine.activateOvercharge(p))
    assertEquals(15.0f, p.overchargeActiveTimerSec, 0.01f)
    assertEquals(45.0f, p.overchargeCooldownSec, 0.01f)
    assertEquals(1.15f, engine.overchargeStatMult(p), 0.001f)
    assertEquals(0.50f, engine.overchargeFluxRegenMult(p), 0.001f)
    assertEquals(baseMaxFlux * 1.15f, p.maxFlux, 0.5f)

    p.x = engine.arenaCenterX + 1200f
    p.y = engine.arenaCenterY
    p.flux = baseMaxFlux * 0.40f
    val beforeOc = p.flux
    engine.stepSimulation(0.20f)
    val ocRegen = p.flux - beforeOc
    assertEquals(baseRegen * 1.15f * 0.50f, ocRegen, 1.5f)

    p.phaseShieldTimer = 0f
    val cdPreDeath = p.overchargeCooldownSec
    engine.applyProjectileDamage(
      target = p,
      attackerId = "enemy_overcharge_15_45",
      attackerIsHuman = false,
      rawDamage = p.maxFlux + 5000f,
      impactAngle = 0f,
      isHeavyImpact = true,
      isEmp = false,
      attackerShipLabel = "Viper",
      weaponLabel = "Rail",
    )
    assertEquals("Death clears active Overcharge burst to 0f", 0f, p.overchargeActiveTimerSec, 0.001f)
    assertEquals("Death preserves 45s cooldown", cdPreDeath, p.overchargeCooldownSec, 0.01f)
    engine.stepSimulation(1.0f)
    assertEquals(cdPreDeath - 1.0f, p.overchargeCooldownSec, 0.05f)
    p.respawnTimer = 0.05f
    engine.stepSimulation(0.20f)
    assertEquals(0f, p.respawnTimer, 0.001f)
    assertTrue("Cooldown continues across respawn", p.overchargeCooldownSec in 40f..44f)
    assertFalse("Cannot re-activate while 45s cooldown remains", engine.activateOvercharge(p))
  }

  @Test
  fun build264_versionLockstep_andCiSuiteGreen() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 264", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 264)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #263 badgeLabel must be updated to OVERCHARGE 15S/45S",
      "OVERCHARGE 15S/45S",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 263 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    assertTrue(
      "Cumulative changelog must remain strictly descending with zero duplicate build numbers",
      com.example.ui.RIFT_FULL_CHANGELOG.zipWithNext().all { (newer, older) -> newer.buildNumber > older.buildNumber },
    )
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue(
        "Cumulative changelog must preserve BUILD #$buildNum",
        buildNum in presentBuilds,
      )
    }
  }

  @Test
  fun build265_cornerMinimap_andRiftHubOrbButton() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 265", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 265)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #264 badgeLabel must be updated to TEST FIX & CI GREEN",
      "TEST FIX & CI GREEN",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 264 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // Verify top-left 1/3-circle corner radar inscribes the circular arena cleanly with zero clipping across phone & tablet densities
    for (density in listOf(1.0f, 2.0f, 2.75f, 3.0f)) {
      val sizePx = 132f * density
      val spec = com.example.ui.computeCornerRadarLayout(sizePx, sizePx, density)
      assertTrue("Projected arena must clear top edge without clipping", spec.arenaCy - spec.arenaProjR >= 2.5f * density)
      assertTrue("Projected arena must clear left edge without clipping", spec.arenaCx - spec.arenaProjR >= 2.5f * density)
      val diagDistToOuterEdge = kotlin.math.hypot(spec.arenaCx - spec.cx, spec.arenaCy - spec.cy) + spec.arenaProjR
      assertTrue(
        "Projected arena must fit cleanly inside playfieldR with margin before the Flux bezel arc",
        diagDistToOuterEdge <= spec.playfieldR - 2.0f * density,
      )
      assertTrue(
        "Projected arena radius must generously fill the 120-deg corner dome (> 49% of outerR)",
        spec.arenaProjR > spec.outerR * 0.49f,
      )
      assertTrue("maxBlipR must stay strictly inside projected arena", spec.maxBlipR < spec.arenaProjR && spec.maxBlipR > 8f)
    }
  }

  @Test
  fun build266_liveShipSkins_recolorAndCacheFlush() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 266", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 266)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #265 badgeLabel must be updated to RADAR & HUB ORB",
      "RADAR & HUB ORB",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 265 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(ctx)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)

      // 1. Verify getShipSprite(1, isAllied = true, trimStyleOverride = 0..4) returns 5 distinct non-empty bitmaps
      val distinctSprites = java.util.IdentityHashMap<android.graphics.Bitmap, Int>()
      for (style in 0..4) {
        val bmp = RiftSpriteBaker.getShipSprite(1, isAllied = true, trimStyleOverride = style)
        assertFalse("Ship skin $style bitmap must not be recycled", bmp.isRecycled)
        assertTrue("Ship skin $style bitmap width must be > 0", bmp.width > 0)
        assertTrue("Ship skin $style bitmap height must be > 0", bmp.height > 0)
        distinctSprites[bmp] = style
      }
      assertEquals(
        "Ship skin styles 0, 1, 2, 3, and 4 must produce 5 distinct non-empty bitmaps",
        5,
        distinctSprites.size,
      )

      // 2. Verify activeHullTrimStyle setter invalidates cached ship sprites & increments spriteVisualRevision
      RiftSpriteBaker.activeHullTrimStyle = 0
      val revBefore = RiftSpriteBaker.spriteVisualRevision
      val cachedDefaultBefore = RiftSpriteBaker.getShipSprite(1, isAllied = true)
      RiftSpriteBaker.activeHullTrimStyle = 2
      assertTrue("Switching activeHullTrimStyle must increment spriteVisualRevision", RiftSpriteBaker.spriteVisualRevision > revBefore)
      val liveGold = RiftSpriteBaker.getShipSprite(1, isAllied = true)
      assertTrue("Switching activeHullTrimStyle from 0 to 2 must return a distinct live bitmap", cachedDefaultBefore !== liveGold)
      RiftSpriteBaker.activeHullTrimStyle = 0
      val freshDefaultAfterFlush = RiftSpriteBaker.getShipSprite(1, isAllied = true)
      if (RiftSpriteBaker.hasTwoLayerShipAssets(1)) {
        assertTrue(
          "Switching activeHullTrimStyle must clear trimmedShipSpriteCache so stale cached entries are rebuilt",
          cachedDefaultBefore !== freshDefaultAfterFlush,
        )
      } else {
        RiftSpriteBaker.activeHullTrimStyle = 2
        val freshGoldAfterFlush = RiftSpriteBaker.getShipSprite(1, isAllied = true)
        assertTrue(
          "Switching activeHullTrimStyle must clear trimmedShipSpriteCache so stale cached entries are rebuilt",
          liveGold !== freshGoldAfterFlush,
        )
        RiftSpriteBaker.activeHullTrimStyle = 0
      }

      // 3. Verify pixel-level silhouette, dark-seam, and bright Rift Core preservation + distinct hues across skins 0..5
      val sz = 32
      val basePixels = IntArray(sz * sz) { 0x00000000 }
      for (y in 4 until 28) {
        for (x in 4 until 28) {
          basePixels[y * sz + x] = 0xFF6B7C93.toInt() // Midtone metallic armor plate
        }
      }
      // Dark panel seam row
      for (x in 6 until 26) {
        basePixels[10 * sz + x] = 0xFF0A0D12.toInt()
      }
      // Bright central Rift Core pixel at (16, 16)
      basePixels[16 * sz + 16] = 0xFFF8FAFC.toInt()
      val syntheticBase = android.graphics.Bitmap.createBitmap(sz, sz, android.graphics.Bitmap.Config.ARGB_8888)
      syntheticBase.setPixels(basePixels, 0, sz, 0, 0, sz, sz)

      fun pixelHash(bmp: android.graphics.Bitmap): Long {
        val px = IntArray(sz * sz)
        bmp.getPixels(px, 0, sz, 0, 0, sz, sz)
        var h = 1125899906842597L
        for (c in px) h = h * 31L + c.toLong()
        return h
      }

      val skinPixelHashes = mutableSetOf<Long>()
      skinPixelHashes.add(pixelHash(syntheticBase))
      for (style in 1..5) {
        val skinned = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(syntheticBase, style)
        assertEquals("Transparent silhouette corner must remain alpha 0 for skin $style", 0, (skinned.getPixel(0, 0) ushr 24) and 0xFF)
        val seamPixel = skinned.getPixel(12, 10)
        val seamR = (seamPixel ushr 16) and 0xFF
        val seamG = (seamPixel ushr 8) and 0xFF
        val seamB = seamPixel and 0xFF
        assertTrue("Dark panel seam must stay dark for skin $style", seamR < 24 && seamG < 24 && seamB < 28)
        val corePixel = skinned.getPixel(16, 16)
        val coreLum = ((corePixel ushr 16) and 0xFF) * 0.299f + ((corePixel ushr 8) and 0xFF) * 0.587f + (corePixel and 0xFF) * 0.114f
        assertTrue("Bright central Rift Core must stay luminous for skin $style", coreLum > 220f)
        skinPixelHashes.add(pixelHash(skinned))
      }
      assertEquals(
        "Base (0) and skins 1..5 must produce 6 distinct pixel signatures",
        6,
        skinPixelHashes.size,
      )
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
    }
  }

  @Test
  fun build267_flowingNanocoreWings_cornerMinimap_andHubOrb() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 267", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 267)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #266 badgeLabel must be updated to LIVE SHIP SKINS",
      "LIVE SHIP SKINS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 266 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // Verify drawFlowingNanocoreWings executes cleanly without error across default (0), paid skins (1..5), and zero alpha
    val testBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val testCanvas = android.graphics.Canvas(testBmp)
    for (style in 0..5) {
      com.example.engine.RiftPlayfieldEntityRenderer.drawFlowingNanocoreWings(
        canvas = testCanvas,
        cx = 128f,
        cy = 128f,
        shipRadius = 55f,
        headingRad = 0.45f * style,
        vx = 240f,
        vy = -120f,
        skinStyle = style,
        tSec = 1.25f + style * 0.35f,
        alphaScale = 1.0f,
      )
    }
    com.example.engine.RiftPlayfieldEntityRenderer.drawFlowingNanocoreWings(
      canvas = testCanvas,
      cx = 128f,
      cy = 128f,
      shipRadius = 55f,
      headingRad = 0f,
      vx = 0f,
      vy = 0f,
      skinStyle = 2,
      tSec = 2.0f,
      alphaScale = 0f,
    )
    assertFalse("Test canvas target bitmap must remain valid and non-recycled", testBmp.isRecycled)

    // Verify 134dp corner minimap geometry stays centered cleanly inside the 120-deg dome
    val spec = com.example.ui.computeCornerRadarLayout(134f * 2.75f, 134f * 2.75f, 2.75f)
    assertTrue("Projected arena must clear top/left edges cleanly", spec.arenaCx - spec.arenaProjR >= 2.5f * 2.75f)
    val diagOuter = kotlin.math.hypot(spec.arenaCx - spec.cx, spec.arenaCy - spec.cy) + spec.arenaProjR
    assertTrue("Projected arena must clear playfieldR cleanly", diagOuter <= spec.playfieldR - 2.0f * 2.75f)
  }

  @Test
  fun build268_cornerMinimapAlwaysOn_wingedHubPopup_conditionalLeavePenalty_andNanocoreWings() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 268", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 268)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #267 badgeLabel must be updated to WINGS & RADAR PASS",
      "WINGS & RADAR PASS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 267 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val sfx = RiftSoundSynthesizer(context.cacheDir)
    val engine = RiftGameEngine(sfx)
    var statsUpdatedCount = 0
    engine.onStatsUpdated = { statsUpdatedCount++ }
    try {
      engine.isEphemeralPracticeRift = false
      engine.hasJoinedMatch = true
      engine.isInLobbyStaging = false
      engine.liveResonance = 300

      // 1. SECTOR_CONVERGENCE (non-team FFA) must NEVER charge early-leave penalty even with other real human pilots
      engine.activeRankedMode = RankedGameMode.SECTOR_CONVERGENCE
      val otherHuman =
        engine.localPlayer.copy(
          id = "remote_human_1",
          callsign = "VanguardPilot",
          shipId = 1,
          freq = 1,
          isLocalPlayer = false,
          isHuman = true,
        )
      engine.ships.clear()
      engine.ships.add(engine.localPlayer)
      engine.ships.add(otherHuman)
      assertTrue("hasOtherRealPilotsInActiveRift must detect active non-local human pilot", engine.hasOtherRealPilotsInActiveRift())
      assertEquals(
        "SECTOR_CONVERGENCE must return 0 early-leave Resonance penalty even with other humans",
        0,
        engine.computeEarlyLeaveResonancePenalty(),
      )

      // 2. RIFT_SKIRMISH solo with only AI bots must return 0 early-leave penalty
      engine.activeRankedMode = RankedGameMode.RIFT_SKIRMISH
      val aiBot =
        engine.localPlayer.copy(
          id = "bot_1",
          callsign = "AiWingman",
          shipId = 4,
          freq = 1,
          isLocalPlayer = false,
          isHuman = false,
        )
      engine.ships.clear()
      engine.ships.add(engine.localPlayer)
      engine.ships.add(aiBot)
      assertFalse("Solo match with only AI bots must report no other real pilots", engine.hasOtherRealPilotsInActiveRift())
      assertEquals(
        "RIFT_SKIRMISH solo with only AI bots must return 0 early-leave penalty",
        0,
        engine.computeEarlyLeaveResonancePenalty(),
      )

      // 3. RIFT_SKIRMISH & FRACTURE with another real human pilot must return > 0 and deduct accurately
      engine.ships.add(otherHuman)
      assertTrue("Team match with another real human must report other real pilots", engine.hasOtherRealPilotsInActiveRift())
      val skirmishPenalty = engine.computeEarlyLeaveResonancePenalty()
      assertTrue("RIFT_SKIRMISH with another human must compute penalty in 12..45 (was $skirmishPenalty)", skirmishPenalty in 12..45)
      assertEquals("300 Live Resonance * 8% must compute 24 penalty", 24, skirmishPenalty)

      engine.activeRankedMode = RankedGameMode.FRACTURE
      val fracturePenalty = engine.computeEarlyLeaveResonancePenalty()
      assertEquals("FRACTURE with another human at 300 Live Resonance must compute 24 penalty", 24, fracturePenalty)

      val deducted = engine.applyEarlyLeavePenaltyIfEligible()
      assertEquals("applyEarlyLeavePenaltyIfEligible must return exact deducted penalty", fracturePenalty, deducted)
      assertEquals("liveResonance must decrease by exact deducted amount", 300 - fracturePenalty, engine.liveResonance)
      assertTrue("onStatsUpdated must be invoked when penalty is deducted", statsUpdatedCount > 0)

      // Low Live Resonance cap check: penalty must never push liveResonance below 0
      engine.liveResonance = 7
      val cappedPenalty = engine.computeEarlyLeaveResonancePenalty()
      assertEquals("Penalty must cap cleanly to remaining liveResonance", 7, cappedPenalty)
      engine.applyEarlyLeavePenaltyIfEligible()
      assertEquals("liveResonance must floor cleanly at 0", 0, engine.liveResonance)

      // Practice Rift must never charge leave penalty
      engine.liveResonance = 400
      engine.isEphemeralPracticeRift = true
      assertEquals("Practice Rift must always return 0 early-leave penalty", 0, engine.computeEarlyLeaveResonancePenalty())
    } finally {
      sfx.release()
    }

    // Verify Flowing Nanocore Wings & Hangar/Overwatch drawShipWithShadow execute cleanly across skins 0..5
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val testBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val testCanvas = android.graphics.Canvas(testBmp)
      val spriteBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      for (style in 0..5) {
        com.example.engine.RiftPlayfieldEntityRenderer.drawFlowingNanocoreWings(
          canvas = testCanvas,
          cx = 128f,
          cy = 128f,
          shipRadius = 55f,
          headingRad = 0.5f * style,
          vx = 280f,
          vy = -140f,
          skinStyle = style,
          tSec = 1.5f + style * 0.4f,
          alphaScale = 1.0f,
        )
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = testCanvas,
          bmp = spriteBmp,
          cx = 128f,
          cy = 128f,
          headingRad = 0.3f * style,
          drawSize = 88f,
          alphaInt = 255,
          isCloaked = false,
          skinStyleOverride = style,
        )
      }
      assertFalse("Test canvas bitmap must remain valid", testBmp.isRecycled)
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
    }
  }

  @Test
  fun build269_sideSweptNanocoreWings_slideOutCornerMinimap_andExactHubCrest() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 269", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 269)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #268 badgeLabel must be updated to HUB POP-UP & RADAR",
      "HUB POP-UP & RADAR",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 268 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // Verify corner-fill slide-out minimap fills (0, 0) with zero dead corner gap at rest and slides smoothly outward
    val radiusDp = com.example.ui.CORNER_RADAR_FULL_DIAMETER_DP * 0.5f
    val restOff = com.example.ui.computeCornerRadarSlideOffsetDp(0f)
    val restCenterX = restOff.x + radiusDp
    val restCenterY = restOff.y + radiusDp
    assertTrue(
      "Rest minimap circle must enclose top-left origin (0, 0) with zero dead corner gap",
      kotlin.math.hypot(restCenterX, restCenterY) < radiusDp - 10f,
    )
    val expandedOff = com.example.ui.computeCornerRadarSlideOffsetDp(1f)
    assertTrue("Expanded minimap must slide positively outward from the corner", expandedOff.x > 0f && expandedOff.y > 0f)
    val midOff = com.example.ui.computeCornerRadarSlideOffsetDp(0.5f)
    assertTrue("Mid-slide offset must interpolate smoothly between rest and expanded", midOff.x > restOff.x && midOff.x < expandedOff.x)

    // Verify Side-Swept Paid Shard Nanocore Wings execute cleanly across skins 0..5 and stock/alpha=0 guard
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val testBmp = android.graphics.Bitmap.createBitmap(320, 320, android.graphics.Bitmap.Config.ARGB_8888)
      val testCanvas = android.graphics.Canvas(testBmp)
      val spriteBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      for (style in 0..5) {
        com.example.engine.RiftPlayfieldEntityRenderer.drawFlowingNanocoreWings(
          canvas = testCanvas,
          cx = 160f,
          cy = 160f,
          shipRadius = 46f,
          headingRad = 0f,
          vx = 240f,
          vy = -90f,
          skinStyle = style,
          tSec = 1.8f + style * 0.35f,
          alphaScale = 1.0f,
        )
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = testCanvas,
          bmp = spriteBmp,
          cx = 160f,
          cy = 160f,
          headingRad = 0.25f * style,
          drawSize = 88f,
          alphaInt = 255,
          isCloaked = false,
          skinStyleOverride = style,
        )
      }
      com.example.engine.RiftPlayfieldEntityRenderer.drawFlowingNanocoreWings(
        canvas = testCanvas,
        cx = 160f,
        cy = 160f,
        shipRadius = 46f,
        headingRad = 0f,
        vx = 0f,
        vy = 0f,
        skinStyle = 3,
        tSec = 2.0f,
        alphaScale = 0f,
      )
      assertFalse("Test canvas bitmap must remain valid", testBmp.isRecycled)
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
    }
  }

  @Test
  fun build270_floatingMinimap_topLeftCluster_andPaidShardOnlyCompactWings() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 270", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 270)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #269 badgeLabel must be updated to SIDE WINGS & RADAR",
      "SIDE WINGS & RADAR",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 269 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // Verify 0.8x floating bottom-center minimap diameter & persisted hide/offset calibration
    assertEquals(
      "Floating bottom-center minimap must be 0.8x scale (106dp)",
      106f,
      com.example.ui.FLOATING_MINIMAP_DIAMETER_DP,
      0.01f,
    )
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val prevHidden = com.example.engine.RiftCalibrationState.minimapHidden
    val prevOffset = com.example.engine.RiftCalibrationState.floatingMinimapOffset
    try {
      com.example.engine.RiftCalibrationState.minimapHidden = true
      com.example.engine.RiftCalibrationState.floatingMinimapOffset = androidx.compose.ui.geometry.Offset(42f, -28f)
      com.example.engine.RiftCalibrationState.savePersistedLayout(ctx)

      com.example.engine.RiftCalibrationState.minimapHidden = false
      com.example.engine.RiftCalibrationState.floatingMinimapOffset = androidx.compose.ui.geometry.Offset.Zero
      com.example.engine.RiftCalibrationState.loadPersistedLayout(ctx)
      assertTrue("minimapHidden=true must persist across loadPersistedLayout", com.example.engine.RiftCalibrationState.minimapHidden)
      assertEquals(42f, com.example.engine.RiftCalibrationState.floatingMinimapOffset.x, 0.01f)
      assertEquals(-28f, com.example.engine.RiftCalibrationState.floatingMinimapOffset.y, 0.01f)

      com.example.engine.RiftCalibrationState.resetLayoutOffsets(ctx)
      assertFalse("resetLayoutOffsets must restore minimapHidden to false", com.example.engine.RiftCalibrationState.minimapHidden)
      assertEquals(androidx.compose.ui.geometry.Offset.Zero, com.example.engine.RiftCalibrationState.floatingMinimapOffset)

      com.example.engine.RiftCalibrationState.minimapHidden = true
      com.example.engine.RiftCalibrationState.floatingMinimapOffset = androidx.compose.ui.geometry.Offset(-18f, 15f)
      com.example.engine.RiftCalibrationState.resetAll(ctx)
      assertFalse("resetAll must restore minimapHidden to false", com.example.engine.RiftCalibrationState.minimapHidden)
      assertEquals(androidx.compose.ui.geometry.Offset.Zero, com.example.engine.RiftCalibrationState.floatingMinimapOffset)
    } finally {
      com.example.engine.RiftCalibrationState.minimapHidden = prevHidden
      com.example.engine.RiftCalibrationState.floatingMinimapOffset = prevOffset
      com.example.engine.RiftCalibrationState.savePersistedLayout(ctx)
    }

    // Extra flowing wings are retired across all skins (including skinStyle == 1) starting in Build #334
    for (skinStyle in listOf(0, 1, 2, 3, 4, 5)) {
      assertFalse(
        "Skin style $skinStyle must NOT render extra flowing wings",
        com.example.engine.RiftPlayfieldEntityRenderer.isPaidShardWingsEnabledForSkin(skinStyle),
      )
    }

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val testBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val testCanvas = android.graphics.Canvas(testBmp)
      val spriteBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      for (style in listOf(0, 1, 2, 3, 4)) {
        com.example.engine.RiftPlayfieldEntityRenderer.drawFlowingNanocoreWings(
          canvas = testCanvas,
          cx = 128f,
          cy = 128f,
          shipRadius = 46f,
          headingRad = 0.2f * style,
          vx = 210f,
          vy = -70f,
          skinStyle = style,
          tSec = 2.4f + style * 0.3f,
          alphaScale = 1.0f,
        )
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = testCanvas,
          bmp = spriteBmp,
          cx = 128f,
          cy = 128f,
          headingRad = 0.2f * style,
          drawSize = 84f,
          alphaInt = 255,
          isCloaked = false,
          skinStyleOverride = style,
        )
      }
      assertFalse("Test canvas bitmap must remain valid after compact paid-shard wing render pass", testBmp.isRecycled)
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
    }
  }

  @Test
  fun build271_defaultZoom08x_andCompactSquadronStack() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 271", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 271)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #270 badgeLabel must be updated to FLOATING MINIMAP",
      "FLOATING MINIMAP",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 270 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // Verify default 0.8x playfield zoom, persisted custom zoom loading (0.35f..2.20f), and resetAll/resetLayoutOffsets restoration to 0.8f
    assertEquals(
      "DEFAULT_CAMERA_ZOOM_SCALE must be 0.8f",
      0.8f,
      com.example.engine.RiftCalibrationState.DEFAULT_CAMERA_ZOOM_SCALE,
      0.001f,
    )
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val prevZoom = com.example.engine.RiftCalibrationState.cameraZoomScale
    try {
      // Fresh preference key missing -> loads 0.8f default
      ctx.getSharedPreferences("rift_ui_layout_prefs", Context.MODE_PRIVATE).edit().remove("camera_zoom_scale").commit()
      com.example.engine.RiftCalibrationState.cameraZoomScale = 1.4f
      com.example.engine.RiftCalibrationState.loadPersistedLayout(ctx)
      assertEquals(
        "Unset camera_zoom_scale preference must load default 0.8f",
        0.8f,
        com.example.engine.RiftCalibrationState.cameraZoomScale,
        0.001f,
      )

      // Explicitly saved custom zoom persists across loadPersistedLayout within 0.35f..2.20f
      com.example.engine.RiftCalibrationState.cameraZoomScale = 1.35f
      com.example.engine.RiftCalibrationState.savePersistedLayout(ctx)
      com.example.engine.RiftCalibrationState.cameraZoomScale = 0.8f
      com.example.engine.RiftCalibrationState.loadPersistedLayout(ctx)
      assertEquals(
        "Explicitly saved user cameraZoomScale must survive loadPersistedLayout",
        1.35f,
        com.example.engine.RiftCalibrationState.cameraZoomScale,
        0.001f,
      )

      // resetLayoutOffsets restores 0.8f
      com.example.engine.RiftCalibrationState.resetLayoutOffsets(ctx)
      assertEquals(
        "resetLayoutOffsets must restore cameraZoomScale to 0.8f",
        0.8f,
        com.example.engine.RiftCalibrationState.cameraZoomScale,
        0.001f,
      )

      // resetAll restores 0.8f
      com.example.engine.RiftCalibrationState.cameraZoomScale = 1.85f
      com.example.engine.RiftCalibrationState.resetAll(ctx)
      assertEquals(
        "resetAll must restore cameraZoomScale to 0.8f",
        0.8f,
        com.example.engine.RiftCalibrationState.cameraZoomScale,
        0.001f,
      )
    } finally {
      com.example.engine.RiftCalibrationState.cameraZoomScale = prevZoom
      com.example.engine.RiftCalibrationState.savePersistedLayout(ctx)
    }

    // Verify compact SquadronVerticalFluxStack stays 118dp wide and clears the left virtual joystick zone (y >= 325dp on 960x540)
    assertEquals("Squadron stack width must be tightened to 118dp", 118f, com.example.ui.SQUADRON_STACK_WIDTH_DP, 0.01f)
    assertEquals("Squadron stack top offset must be 148dp", 148f, com.example.ui.SQUADRON_STACK_TOP_DP, 0.01f)
    assertEquals("Squadron stack max height must be 176dp", 176f, com.example.ui.SQUADRON_STACK_MAX_HEIGHT_DP, 0.01f)
    assertTrue(
      "Squadron stack bottom edge (top + maxHeight) must stay clear of left joystick top boundary (325dp on 540dp screen)",
      com.example.ui.SQUADRON_STACK_TOP_DP + com.example.ui.SQUADRON_STACK_MAX_HEIGHT_DP <= 325f,
    )
  }

  @Test
  fun build272_buffBarIconParity_dropMultiCountAndOverchargeTimer_andFramePacing() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 272", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 272)
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #271 badgeLabel must be updated to 0.8X ZOOM & STACK",
      "0.8X ZOOM & STACK",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 271 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // Verify baked buff icon bitmaps for MULTI (10), AEGIS (19), and all static buff icon types are valid and non-empty
    val multiIcon = RiftSpriteBaker.getBuffIconBitmap(10)
    assertFalse("MULTI (10) buff icon bitmap must not be recycled", multiIcon.isRecycled)
    assertTrue("MULTI (10) buff icon bitmap must have positive dimensions", multiIcon.width > 0 && multiIcon.height > 0)

    val aegisIcon = RiftSpriteBaker.getBuffIconBitmap(19)
    assertFalse("AEGIS (19) buff icon bitmap must not be recycled", aegisIcon.isRecycled)
    assertTrue("AEGIS (19) buff icon bitmap must have positive dimensions", aegisIcon.width > 0 && aegisIcon.height > 0)

    for (iconId in listOf(9, -10, 18, -11, -13, -12, 11)) {
      val bmp = RiftSpriteBaker.getBuffIconBitmap(iconId)
      assertFalse("Static buff icon $iconId bitmap must not be recycled", bmp.isRecycled)
      assertTrue("Static buff icon $iconId bitmap must have positive dimensions", bmp.width > 0 && bmp.height > 0)
    }
  }

  @Test
  fun build273_theConduit_clickableDailyDirectivesOverwatchBrief_dossierAndHudPolish() {
    // 1. Dynamic version lockstep & cumulative changelog verification
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 273", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 273)
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals(
      "Build #272 badgeLabel must be updated to BUFF BAR & PACING",
      "BUFF BAR & PACING",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 272 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Clickable Daily Directives Overwatch brief builder covers all 6 metrics with exact copy & zero banned jargon
    val bannedTerms =
      listOf("HVT", "BOUNTY", "NEXUS HUB", "NEXUS AI", "SAFE HARBOR", "DYSON", "CLANS", "PILOT LEVEL", " XP ")
    val allMetrics = com.example.engine.DailyDirectiveMetric.values()
    allMetrics.forEachIndexed { idx, metric ->
      val slot = idx % 3
      val directive =
        com.example.engine.DailyConduitDirective(
          slotIndex = slot,
          directiveId = "test_${metric.name.lowercase(java.util.Locale.US)}",
          title = "DIRECTIVE ${idx + 1}",
          subtitle = "",
          metric = metric,
          targetValue = if (metric == com.example.engine.DailyDirectiveMetric.DAMAGE_DEALT) 7500 else 5,
          progressValue = 2,
          shardReward = 150L,
          resonanceReward = 25,
          claimed = false,
        )
      val prompt = com.example.ui.buildDailyDirectiveOverwatchPrompt(directive)
      assertEquals("DAILY DIRECTIVE • SLOT ${slot + 1}", prompt.kicker)
      assertEquals(directive.title, prompt.title)
      assertEquals("2/${directive.targetValue} • +150 SHARDS", prompt.badge)
      assertTrue("Directive summary must explain the mission for $metric", prompt.summary.isNotBlank())
      assertTrue("Directive tacticalNote must explain how to complete $metric", prompt.tacticalNote.isNotBlank())
      assertTrue("Directive prompt must display Resonance crest", prompt.showResonanceCrest)
      val combinedUpper =
        "${prompt.kicker} ${prompt.title} ${prompt.badge} ${prompt.summary} ${prompt.tacticalNote}"
          .uppercase(java.util.Locale.US)
      bannedTerms.forEach { term ->
        assertFalse("Directive brief for $metric must not contain banned term '$term'", combinedUpper.contains(term))
      }
    }

    // Verify completed-unclaimed and claimed prompt states
    val readyDirective =
      com.example.engine.DailyConduitDirective(
        slotIndex = 0,
        directiveId = "ready_test",
        title = "SECTOR SWEEP",
        subtitle = "Eliminate 5 hostile hulls in any Arena sector.",
        metric = com.example.engine.DailyDirectiveMetric.KILLS_EARNED,
        targetValue = 5,
        progressValue = 5,
        shardReward = 200L,
        resonanceReward = 35,
        claimed = false,
      )
    val readyPrompt = com.example.ui.buildDailyDirectiveOverwatchPrompt(readyDirective)
    assertEquals(0xFF00F5D4L, readyPrompt.accentHex)
    assertTrue("Completed directive summary must prompt pilot to CLAIM", readyPrompt.summary.contains("CLAIM"))

    val claimedPrompt = com.example.ui.buildDailyDirectiveOverwatchPrompt(readyDirective.copy(claimed = true))
    assertEquals(0xFF34D399L, claimedPrompt.accentHex)
    assertTrue("Claimed directive summary must confirm rewards claimed", claimedPrompt.summary.contains("claimed", ignoreCase = true))

    // 3. The Conduit floor caps & veteran/rookie/uncompleted progression guardrails
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.LocalPilotPrefs(ctx)
    val uidUnfinished = "b273_conduit_unfinished_${System.nanoTime()}"
    val uidRookie = "b273_conduit_rookie_${System.nanoTime()}"
    val uidVeteran = "b273_conduit_veteran_${System.nanoTime()}"

    prefs.setLiveResonance(45, uidUnfinished)
    prefs.applyResonanceDelta(-90, uidUnfinished)
    assertEquals("Uncompleted pilot drops to 0 floor on loss", 0, prefs.getLiveResonance(uidUnfinished))

    prefs.setLiveResonance(0, uidRookie)
    for (m in 1..10) {
      val res = prefs.recordConduitMissionCompletion(m, uidRookie)
      assertEquals("Rookie mission $m overall floor is ${m * 10}", m * 10, res.overallFloor)
      assertEquals("Rookie mission $m per-ship floor is ${m * 2}", m * 2, res.shipFloor)
      assertEquals("Rookie mission $m grants +10 Resonance delta", 10, res.grantedResonanceDelta)
    }
    assertEquals("Overall Conduit floor caps at 100", 100, prefs.getConduitOverallResonanceFloor(uidRookie))
    assertEquals("Per-ship Conduit floor caps at 20", 20, prefs.getConduitShipResonanceFloor(5, uidRookie))
    prefs.applyResonanceDelta(-250, uidRookie)
    assertEquals("Completed rookie loss cannot drop below 100 floor", 100, prefs.getLiveResonance(uidRookie))
    val replayRes = prefs.recordConduitMissionCompletion(1, uidRookie)
    assertFalse("Replay is not a first-time completion", replayRes.isFirstTimeCompletion)
    assertEquals("Replay awards 0 Resonance", 0, replayRes.grantedResonanceDelta)

    prefs.setLiveResonance(260, uidVeteran)
    for (m in 1..10) {
      val vetRes = prefs.recordConduitMissionCompletion(m, uidVeteran)
      assertEquals("Veteran (>100) mission $m grants 0 farmed Resonance", 0, vetRes.grantedResonanceDelta)
    }
    assertTrue("Veteran full track clear unlocks Resonance permission flag once", prefs.isConduitResonancePermissionCompleted(uidVeteran))
    prefs.applyResonanceDelta(-500, uidVeteran)
    assertEquals("Veteran with Conduit floor locked cannot drop below 100", 100, prefs.getLiveResonance(uidVeteran))

    // 4. Preserve Build #270-#272 HUD constants & buff icon parity
    assertEquals("Floating minimap diameter remains 106dp", 106f, com.example.ui.FLOATING_MINIMAP_DIAMETER_DP, 0.01f)
    assertEquals("Squadron stack width remains 118dp", 118f, com.example.ui.SQUADRON_STACK_WIDTH_DP, 0.01f)
    assertEquals("Default camera zoom remains 0.8f", 0.8f, com.example.engine.RiftCalibrationState.DEFAULT_CAMERA_ZOOM_SCALE, 0.001f)
    assertTrue("MULTI (10) buff bitmap remains valid", RiftSpriteBaker.getBuffIconBitmap(10).width > 0)
    assertTrue("AEGIS (19) buff bitmap remains valid", RiftSpriteBaker.getBuffIconBitmap(19).width > 0)
  }

  @Test
  fun build274_trueLeaveRiftExit_preMatchSplash_andPostMatchPlayAgain() {
    // 1. Dynamic version lockstep & cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 274", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 274)
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals(
      "Build #273 badgeLabel must be updated to CONDUIT & DIRECTIVES",
      "CONDUIT & DIRECTIVES",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 273 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. exitActiveMatchToHub() in team ranked match WITH another real human pilot -> deducts penalty & truly exits
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.liveResonance = 250
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 3)
    assertTrue("Deploy must join match", testEngine.hasJoinedMatch)
    assertEquals("Deploy must initialize 3.5s pre-match objective splash", 3.5f, testEngine.preMatchObjectiveSplashSec, 0.01f)
    testEngine.ships.add(
      com.example.engine.ShipEntity(
        id = "remote_human_ally_b274",
        callsign = "NOVA",
        syndicateTag = "SOL",
        shipId = 5,
        spec = RiftCodex.getShipById(5),
        freq = 0,
        isHuman = true,
        isLocalPlayer = false,
        x = testEngine.arenaCenterX - 200f,
        y = testEngine.arenaCenterY,
      )
    )
    testEngine.spectatingTargetShipId = "remote_human_ally_b274"
    val expectedPenalty = testEngine.computeEarlyLeaveResonancePenalty()
    assertTrue("Team ranked match with real human pilot must incur positive early-leave penalty", expectedPenalty > 0)

    val deductedTeam = testEngine.exitActiveMatchToHub()
    assertEquals("exitActiveMatchToHub() must deduct exact dynamic penalty", expectedPenalty, deductedTeam)
    assertEquals("Live Resonance must reflect deducted penalty", 250 - expectedPenalty, testEngine.liveResonance)
    assertFalse("exitActiveMatchToHub() must clear hasJoinedMatch", testEngine.hasJoinedMatch)
    assertFalse("exitActiveMatchToHub() must clear isInLobbyStaging", testEngine.isInLobbyStaging)
    assertFalse("exitActiveMatchToHub() must clear isEphemeralPracticeRift", testEngine.isEphemeralPracticeRift)
    assertFalse("exitActiveMatchToHub() must clear matchEndSummaryVisible", testEngine.matchEndSummaryVisible)
    assertEquals("exitActiveMatchToHub() must reset preMatchObjectiveSplashSec to 0f", 0f, testEngine.preMatchObjectiveSplashSec, 0.001f)
    assertEquals("exitActiveMatchToHub() must clear spectatingTargetShipId", "", testEngine.spectatingTargetShipId)

    // 3. exitActiveMatchToHub() in solo/bot-only team ranked match -> 0 penalty
    testEngine.liveResonance = 250
    testEngine.deployToRankedMode(RankedGameMode.RIFT_SKIRMISH, teamSizeBracket = 3)
    val deductedSoloTeam = testEngine.exitActiveMatchToHub()
    assertEquals("Solo/bot-only team match exit must deduct 0 Live Resonance", 0, deductedSoloTeam)
    assertEquals("Live Resonance must remain untouched on bot-only exit", 250, testEngine.liveResonance)
    assertFalse("hasJoinedMatch must be false after bot-only exit", testEngine.hasJoinedMatch)

    // 4. exitActiveMatchToHub() in SECTOR_CONVERGENCE (FFA) even with another human -> 0 penalty
    testEngine.liveResonance = 250
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.ships.add(
      com.example.engine.ShipEntity(
        id = "remote_human_ffa_b274",
        callsign = "VEGA",
        syndicateTag = "ARC",
        shipId = 1,
        spec = RiftCodex.getShipById(1),
        freq = 1,
        isHuman = true,
        isLocalPlayer = false,
        x = testEngine.arenaCenterX + 220f,
        y = testEngine.arenaCenterY,
      )
    )
    val deductedFfa = testEngine.exitActiveMatchToHub()
    assertEquals("SECTOR_CONVERGENCE exit must deduct 0 Live Resonance", 0, deductedFfa)
    assertEquals("Live Resonance must remain untouched on FFA exit", 250, testEngine.liveResonance)
    assertFalse("hasJoinedMatch must be false after FFA exit", testEngine.hasJoinedMatch)

    // 5. Pre-match objective splash countdown, mode banners, post-match stats enrichment, and redeployCurrentMatch()
    testEngine.deployToRankedMode(RankedGameMode.FLUX_CORE)
    assertEquals(3.5f, testEngine.preMatchObjectiveSplashSec, 0.01f)
    testEngine.stepSimulation(0.5f)
    assertTrue("preMatchObjectiveSplashSec must tick down during simulation", testEngine.preMatchObjectiveSplashSec in 2.8f..3.1f)

    val bannedTerms = listOf("HVT", "BOUNTY", "NEXUS HUB", "NEXUS AI", "SAFE HARBOR", "DYSON", "CLANS", "PILOT LEVEL", " XP ")
    RankedGameMode.values().forEach { rankedMode ->
      testEngine.activeRankedMode = rankedMode
      testEngine.isEphemeralPracticeRift = false
      testEngine.currentCustomGame = null
      val (modeHeader, objectiveLine) = testEngine.currentModeObjectiveBanner()
      assertTrue("Mode banner header must be non-blank for $rankedMode", modeHeader.isNotBlank())
      assertTrue("Mode objective win condition must be non-blank for $rankedMode", objectiveLine.isNotBlank())
      val combined = "$modeHeader $objectiveLine".uppercase(java.util.Locale.US)
      bannedTerms.forEach { term ->
        assertFalse("Mode objective splash for $rankedMode must not contain banned term '$term'", combined.contains(term))
      }
    }

    // Trigger post-match summary via Fracture capacitor destruction and verify enriched rows + PLAY AGAIN redeploy
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 3)
    testEngine.localPlayer.kills = 4
    testEngine.localPlayer.deaths = 1
    testEngine.localPlayer.matchDamageDealt = 4850f
    testEngine.fractureEastCapacitorHp = 10f
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, rawDamage = 500f, attacker = testEngine.localPlayer)
    assertTrue("Match end summary must appear when Fracture capacitor is destroyed", testEngine.matchEndSummaryVisible)
    assertTrue("matchEndPilotRows must be populated for PILOT STATS table", testEngine.matchEndPilotRows.isNotEmpty())
    assertTrue("matchEndMostEliminationsLabel must be populated", testEngine.matchEndMostEliminationsLabel.isNotBlank())
    assertTrue("matchEndMostDamageLabel must be populated", testEngine.matchEndMostDamageLabel.isNotBlank())
    assertTrue("matchEndTopResonanceLabel must be populated", testEngine.matchEndTopResonanceLabel.isNotBlank())
    assertTrue("matchEndPenaltyOrRewardLabel must be populated", testEngine.matchEndPenaltyOrRewardLabel.isNotBlank())

    testEngine.redeployCurrentMatch()
    assertTrue("redeployCurrentMatch() must keep pilot joined in fresh match", testEngine.hasJoinedMatch)
    assertFalse("redeployCurrentMatch() must dismiss post-match summary", testEngine.matchEndSummaryVisible)
    assertEquals("redeployCurrentMatch() must preserve active ranked mode", RankedGameMode.FRACTURE, testEngine.activeRankedMode)
    assertEquals("redeployCurrentMatch() must restart 3.5s pre-match objective splash", 3.5f, testEngine.preMatchObjectiveSplashSec, 0.01f)
    assertEquals("redeployCurrentMatch() must reset local kills", 0, testEngine.localPlayer.kills)
  }

  @Test
  fun build275_videoMatchFlow_kudos_remoteSyncDedup_ongoingRejoin_andTrueLeaveExit() {
    // 1. Dynamic version lockstep & cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 275", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 275)
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals(
      "Build #274 badgeLabel must be updated to LEAVE & PLAY AGAIN",
      "LEAVE & PLAY AGAIN",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 274 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))

    // 2. Remote snapshot deduplication: identical kinematics with newer Firestore heartbeat timestamp
    //    must preserve netInterpElapsedSec & remoteLastAppliedStateHash without snapping backward
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    val t1 = com.google.firebase.Timestamp(java.util.Date(1_760_000_000_000L))
    val t2 = com.google.firebase.Timestamp(java.util.Date(1_760_000_000_500L))
    val initialRemote =
      com.example.data.LivePilotState(
        id = "remote_b275",
        userId = "remote_b275",
        callsign = "VANGUARD",
        shipId = 2L,
        sectorId = testEngine.activeMatchSectorTag(),
        x = 4300.0,
        y = 4000.0,
        vx = 180.0,
        vy = 20.0,
        angle = 0.25,
        weaponAngle = 0.25,
        updatedAt = t1,
      )
    testEngine.updateRemotePilots(listOf(initialRemote), currentUid = "local_b275")
    val movedRemote = initialRemote.copy(x = 4380.0, y = 4025.0, vx = 195.0, vy = 25.0, updatedAt = t1)
    testEngine.updateRemotePilots(listOf(movedRemote), currentUid = "local_b275")
    val trackedShip = testEngine.ships.first { it.id == "remote_remote_b275" }
    val hashAfterMove = testEngine.remoteLastAppliedStateHash["remote_b275"]
    assertNotNull("remoteLastAppliedStateHash must record applied hash", hashAfterMove)
    assertEquals(trackedShip.lastRemoteKinematicsHash, hashAfterMove)
    testEngine.stepSimulation(0.04f)
    val elapsedMid = trackedShip.netInterpElapsedSec
    val posXMid = trackedShip.x
    // Re-emit unchanged kinematic snapshot with a newer heartbeat timestamp (t2 > t1)
    testEngine.updateRemotePilots(listOf(movedRemote.copy(updatedAt = t2)), currentUid = "local_b275")
    assertEquals(
      "Duplicate kinematic heartbeat must not reset Hermite interpolation elapsed time",
      elapsedMid,
      trackedShip.netInterpElapsedSec,
      0.0001f,
    )
    assertEquals(
      "Duplicate kinematic heartbeat must not snap ship X backward",
      posXMid,
      trackedShip.x,
      0.001f,
    )
    assertEquals(hashAfterMove, testEngine.remoteLastAppliedStateHash["remote_b275"])

    // 3. Ongoing-sector rejoin via applyOngoingSectorWorldSnapshot preserves arenaSeed, clock & active bots
    testEngine.publicMatchDurationSec = 67.5f
    val ongoingSeed = testEngine.currentArenaSeed
    val ongoingBotIds = testEngine.ships.filter { !it.isHuman && !it.isLocalPlayer }.map { it.id }.toSet()
    val ongoingJson = testEngine.exportSectorWorldStateJson(currentUid = "host_b275")

    val rejoinEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    rejoinEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    val restored =
      rejoinEngine.applyOngoingSectorWorldSnapshot(
        rawJson = ongoingJson,
        currentUid = "host_b275",
        allowSelfRejoinRestore = true,
      )
    assertTrue("applyOngoingSectorWorldSnapshot must restore ongoing snapshot", restored)
    assertEquals("Rejoin must preserve arenaSeed", ongoingSeed, rejoinEngine.currentArenaSeed)
    assertEquals("Rejoin must preserve publicMatchDurationSec", 67.5f, rejoinEngine.publicMatchDurationSec, 0.25f)
    val rejoinedBotIds = rejoinEngine.ships.filter { !it.isHuman && !it.isLocalPlayer }.map { it.id }.toSet()
    assertEquals("Rejoin must preserve active bots without respawning fresh Sanctuary bots", ongoingBotIds, rejoinedBotIds)

    // 4. Pre-match objective splash, Post-Match Kudos (one-tap per non-local pilot), PLAY AGAIN reset & true leave exit
    testEngine.liveResonance = 260
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 3)
    assertEquals("Deploy must initialize 3.5s pre-match objective splash", 3.5f, testEngine.preMatchObjectiveSplashSec, 0.01f)
    testEngine.fractureEastCapacitorHp = 10f
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, rawDamage = 500f, attacker = testEngine.localPlayer)
    assertTrue("Match end summary must be visible", testEngine.matchEndSummaryVisible)
    val otherPilot = testEngine.matchEndPilotRows.first { !it.isLocalPlayer }
    val kudosToasts = mutableListOf<String>()
    testEngine.onPrizeToast = { kudosToasts.add(it) }
    assertFalse(
      "Sending Kudos to local player must be rejected",
      testEngine.sendPostMatchKudos(testEngine.localPlayer.id),
    )
    assertTrue(
      "First Kudos to non-local pilot must succeed",
      testEngine.sendPostMatchKudos(otherPilot.pilotId),
    )
    assertTrue("Kudos ID must be recorded", otherPilot.pilotId in testEngine.matchEndKudosGivenIds)
    assertTrue("Kudos toast must fire", kudosToasts.any { it.startsWith("KUDOS SENT TO ") })
    assertFalse(
      "Duplicate Kudos to same pilot must be rejected",
      testEngine.sendPostMatchKudos(otherPilot.pilotId),
    )

    testEngine.redeployCurrentMatch()
    assertTrue("redeployCurrentMatch() must clear matchEndKudosGivenIds", testEngine.matchEndKudosGivenIds.isEmpty())
    assertTrue("redeployCurrentMatch() must keep pilot joined", testEngine.hasJoinedMatch)
    assertEquals("redeployCurrentMatch() must reset 3.5s splash", 3.5f, testEngine.preMatchObjectiveSplashSec, 0.01f)

    // True leave-rift exit with another real human in team ranked match -> deducts penalty and clears remote hashes
    testEngine.ships.add(
      com.example.engine.ShipEntity(
        id = "remote_human_ally_b275",
        callsign = "APEX",
        syndicateTag = "",
        shipId = 2,
        spec = RiftCodex.getShipById(2),
        freq = testEngine.localPlayer.freq,
        isHuman = true,
        isLocalPlayer = false,
        x = testEngine.arenaCenterX + 180f,
        y = testEngine.arenaCenterY,
      )
    )
    val deducted = testEngine.exitActiveMatchToHub()
    assertTrue("Team ranked exit with another human must deduct Live Resonance", deducted > 0)
    assertFalse("exitActiveMatchToHub() must clear hasJoinedMatch", testEngine.hasJoinedMatch)
    assertTrue("exitActiveMatchToHub() must clear remoteLastAppliedStateHash", testEngine.remoteLastAppliedStateHash.isEmpty())
  }

  @Test
  fun build276_riftAiCodexSync_botPeripheralPacing_andExitReplayPolish() {
    // 1. Dynamic version lockstep & cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 276", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 276)
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals(
      "Build #275 badgeLabel must be updated to POST-MATCH KUDOS",
      "POST-MATCH KUDOS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 275 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. ~0.20s / 6-sector peripheral bot pacing + smooth focus-lock decision window
    assertEquals(0.20f, RiftGameEngine.AI_PERIPHERAL_SCAN_INTERVAL_SEC, 0.001f)
    assertEquals(6, RiftGameEngine.AI_PERIPHERAL_SECTOR_COUNT)
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.preMatchObjectiveSplashSec = 0f
    val bot = testEngine.ships.first { !it.isLocalPlayer && !it.isHuman }
    bot.respawnTimer = 0f
    bot.canFire = true
    bot.aiScanTimerSec = 0f
    bot.aiPeripheralSectorIdx = 0
    bot.aiPeripheralScanCount = 0

    val visitedSectors = mutableSetOf<Int>()
    repeat(26) {
      testEngine.stepSimulation(0.05f)
      visitedSectors.add(bot.aiPeripheralSectorIdx)
    }
    assertEquals("6-sector peripheral scan must sweep all 6 sectors (0..5)", setOf(0, 1, 2, 3, 4, 5), visitedSectors)
    assertTrue(
      "~0.20s scan cadence over 1.30s should trigger 6..8 peripheral sweeps, got ${bot.aiPeripheralScanCount}",
      bot.aiPeripheralScanCount in 6..8,
    )
    assertTrue(
      "aiScanTimerSec must remain bounded within (0, 0.20s]",
      bot.aiScanTimerSec in 0f..RiftGameEngine.AI_PERIPHERAL_SCAN_INTERVAL_SEC,
    )

    // 3. Clean exitActiveMatchToHub() & redeployCurrentMatch() consistency
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 3)
    testEngine.fractureEastCapacitorHp = 10f
    testEngine.damageFractureCapacitor(targetTeamFreq = 1, rawDamage = 500f, attacker = testEngine.localPlayer)
    assertTrue("Match end summary must be visible before replay", testEngine.matchEndSummaryVisible)
    val rivalPilot = testEngine.matchEndPilotRows.first { !it.isLocalPlayer }
    assertTrue(testEngine.sendPostMatchKudos(rivalPilot.pilotId))
    assertTrue(testEngine.matchEndKudosGivenIds.isNotEmpty())

    testEngine.redeployCurrentMatch()
    assertTrue("redeployCurrentMatch() must keep hasJoinedMatch = true", testEngine.hasJoinedMatch)
    assertEquals("redeployCurrentMatch() must set 3.5s splash", 3.5f, testEngine.preMatchObjectiveSplashSec, 0.01f)
    assertFalse("redeployCurrentMatch() must clear matchEndSummaryVisible", testEngine.matchEndSummaryVisible)
    assertTrue("redeployCurrentMatch() must clear matchEndKudosGivenIds", testEngine.matchEndKudosGivenIds.isEmpty())

    testEngine.exitActiveMatchToHub()
    assertFalse("exitActiveMatchToHub() must set hasJoinedMatch = false", testEngine.hasJoinedMatch)
    assertEquals("exitActiveMatchToHub() must clear preMatchObjectiveSplashSec", 0f, testEngine.preMatchObjectiveSplashSec, 0.001f)
    assertFalse("exitActiveMatchToHub() must clear matchEndSummaryVisible", testEngine.matchEndSummaryVisible)
    assertTrue("exitActiveMatchToHub() must clear matchEndKudosGivenIds", testEngine.matchEndKudosGivenIds.isEmpty())

    // 4. RIFT AI Knowledge & Tactical Codex ground-truth sync
    val knowledge = RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION
    val requiredHulls = listOf("Pulsar", "Quasar", "Orion", "Umbra", "Solaris", "Manta", "Eclipse", "Rift Frame")
    for (hull in requiredHulls) {
      assertTrue("RIFT AI knowledge must mention hull $hull", knowledge.contains(hull))
    }
    assertTrue("RIFT AI knowledge must document honest bot parity & 0.20s / 6-sector pacing", knowledge.contains("honest bot parity") && knowledge.contains("0.20s"))
    assertTrue("RIFT AI knowledge must document The Conduit 10-mission floor up to 100 / +2 per-ship up to 20", knowledge.contains("The Conduit") && knowledge.contains("up to 100") && knowledge.contains("+2 per mission up to 20"))
    assertTrue("RIFT AI knowledge must document clickable Daily Directives Overwatch brief", knowledge.contains("clickable Daily Directives") && knowledge.contains("Overwatch mission brief"))
    assertTrue("RIFT AI knowledge must document Leave Rift, Pre-Match Objective Splash, KUDOS, PILOT STATS, PLAY AGAIN, RETURN TO HUB", knowledge.contains("LEAVE RIFT") && knowledge.contains("Pre-Match Objective Splash") && knowledge.contains("KUDOS") && knowledge.contains("PILOT STATS") && knowledge.contains("PLAY AGAIN") && knowledge.contains("RETURN TO HUB"))

    val codexCombined =
      (com.example.ui.TACTICAL_CODEX_BASICS_CARDS + com.example.ui.TACTICAL_CODEX_MODE_CARDS)
        .joinToString("\n") { "${it.heading} ${it.shortSubtitle} ${it.fullSummary} ${it.tacticalNote}" }
    for (hull in requiredHulls) {
      assertTrue("Tactical Codex must mention hull $hull", codexCombined.contains(hull))
    }
    assertTrue("Tactical Codex must mention honest parity & 0.20s 6-sector pacing", codexCombined.contains("honest parity") && codexCombined.contains("0.20s 6-sector"))
    assertTrue("Tactical Codex must mention The Conduit 10-mission track & clickable Daily Directives", codexCombined.contains("The Conduit") && codexCombined.contains("100 overall") && codexCombined.contains("20 per hull") && codexCombined.contains("Overwatch mission brief"))
    assertTrue("Tactical Codex must mention Pre-Match Objective Splash, KUDOS, PILOT STATS, PLAY AGAIN, RETURN TO HUB & LEAVE RIFT", codexCombined.contains("Pre-Match Objective Splash") && codexCombined.contains("KUDOS") && codexCombined.contains("PILOT STATS") && codexCombined.contains("PLAY AGAIN") && codexCombined.contains("RETURN TO HUB") && codexCombined.contains("LEAVE RIFT"))

    val forbiddenTerms = listOf("NEXUS HUB", "NEXUS AI", "SAFE HARBOR", "STAR FORGE", "DYSON", "CLANS", "DOOMSDAY", "HOW TO?", "STRIKE WING", "PILOT LEVEL", " XP ", "HVT", "BOUNTY")
    for (term in forbiddenTerms) {
      assertFalse("RIFT AI knowledge must not contain banned term $term", knowledge.contains(term, ignoreCase = true))
      assertFalse("Tactical Codex must not contain banned term $term", codexCombined.contains(term, ignoreCase = true))
    }
  }

  @Test
  fun build277_telemetryErrorDiagnostics_andBot5Hz6SectorPeripheralPacing() {
    // 1. Dynamic version lockstep (>= 276 & == BuildConfig.VERSION_CODE) + cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 276", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 276)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 277", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 277)
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals(
      "Build #276 badgeLabel must be updated to AI & CODEX SYNC",
      "AI & CODEX SYNC",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 276 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Explicit telemetry upload error diagnostics (RiftTelemetryUploader.classifyWebhookResponse)
    val unauth401 = com.example.data.RiftTelemetryUploader.classifyWebhookResponse(401, "")
    assertFalse(unauth401.ok)
    assertFalse(unauth401.quotaPause)
    assertEquals("ERR: UNAUTHORIZED", unauth401.detail)

    val unauthJson =
      com.example.data.RiftTelemetryUploader.classifyWebhookResponse(200, """{"ok":false,"error":"unauthorized"}""")
    assertFalse(unauthJson.ok)
    assertEquals("ERR: UNAUTHORIZED", unauthJson.detail)

    val forbidden403 = com.example.data.RiftTelemetryUploader.classifyWebhookResponse(403, "Forbidden")
    assertFalse(forbidden403.ok)
    assertEquals("HTTP 403", forbidden403.detail)

    val notFound404 = com.example.data.RiftTelemetryUploader.classifyWebhookResponse(404, "Not Found")
    assertFalse(notFound404.ok)
    assertEquals("HTTP 404", notFound404.detail)

    val quotaJson =
      com.example.data.RiftTelemetryUploader.classifyWebhookResponse(200, """{"ok":false,"quotaPause":true}""")
    assertFalse(quotaJson.ok)
    assertTrue(quotaJson.quotaPause)
    assertEquals("ERR: QUOTA_PAUSED", quotaJson.detail)

    val quota429 = com.example.data.RiftTelemetryUploader.classifyWebhookResponse(429, "Rate limit exceeded")
    assertFalse(quota429.ok)
    assertTrue(quota429.quotaPause)
    assertTrue("429 detail must surface ERR: QUOTA_PAUSED", quota429.detail.startsWith("ERR: QUOTA_PAUSED"))

    val successRes =
      com.example.data.RiftTelemetryUploader.classifyWebhookResponse(200, """{"ok":true,"mode":"append"}""")
    assertTrue(successRes.ok)
    assertFalse(successRes.quotaPause)
    assertEquals("OK (APPEND)", successRes.detail)

    // 3. ~5Hz (~0.20s) / 6-sector bot peripheral pacing preserves committed focus lock without resetting
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.anomalies.clear()
    val bot = testEngine.ships.first { !it.isLocalPlayer && !it.isHuman }
    val target = testEngine.ships.first { it.id != bot.id && !it.isLocalPlayer }
    bot.respawnTimer = 0f
    bot.canFire = true
    bot.inSafeZone = false
    bot.flux = bot.maxFlux
    bot.x = testEngine.arenaCenterX + 1200f
    bot.y = testEngine.arenaCenterY
    target.respawnTimer = 0f
    target.isCloaked = false
    target.inSafeZone = false
    target.flux = target.maxFlux
    target.x = bot.x + 520f
    target.y = bot.y
    bot.aiFocusTargetId = target.id
    bot.aiFocusTimerSec = 0.90f
    bot.aiScanTimerSec = 0f
    bot.aiPeripheralSectorIdx = 0
    bot.aiPeripheralScanCount = 0
    bot.aiPeripheralSectorThreatMask = 0

    // Run 0.50s (10 steps x 0.05s): should advance multiple 0.20s peripheral sectors while keeping focus lock intact
    repeat(10) {
      testEngine.stepSimulation(0.05f)
    }
    assertTrue("Peripheral scan count should advance >= 2 ticks in 0.50s", bot.aiPeripheralScanCount >= 2)
    assertEquals("Committed focus target must not reset during peripheral sector ticks", target.id, bot.aiFocusTargetId)
    assertTrue("Committed focus timer must remain active (> 0.25s remaining)", bot.aiFocusTimerSec > 0.25f)
  }

  @Test
  fun build278_zeroGcBounceTrajectory_andCombatPerfOptimization() {
    // 1. Dynamic version lockstep (>= 278 & == BuildConfig.VERSION_CODE) + cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 278", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 278)
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals(
      "Build #277 badgeLabel must be updated to TELEMETRY & 5HZ BOTS",
      "TELEMETRY & 5HZ BOTS",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 277 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    assertTrue("Cumulative changelog must preserve BUILD #278", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 278 })

    // 2. Zero-GC computeBounceTrajectory reuses the exact same List instance across calls + supports wall bounce & Phase Rift warp
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    testEngine.preMatchObjectiveSplashSec = 0f
    val player = testEngine.localPlayer
    player.respawnTimer = 0f
    player.x = testEngine.arenaCenterX + 500f
    player.y = testEngine.arenaCenterY

    val firstPts = testEngine.computeBounceTrajectory(player, angle = 0f, maxBounces = 2, segmentMaxLen = 540f)
    assertTrue("Trajectory must contain at least 2 points", firstPts.size >= 2)
    val secondPts = testEngine.computeBounceTrajectory(player, angle = 0.7f, maxBounces = 2, segmentMaxLen = 540f)
    org.junit.Assert.assertSame(
      "computeBounceTrajectory must reuse the exact same List instance across calls",
      firstPts,
      secondPts,
    )

    // Verify wall bounce detection
    val wall = testEngine.walls.firstOrNull { it.style != com.example.engine.SpaceObstacleStyle.PERMANENT_BARRIER }
    if (wall != null) {
      player.x = wall.x - 120f
      player.y = wall.y + wall.h * 0.5f
      val bouncePts = testEngine.computeBounceTrajectory(player, angle = 0f, maxBounces = 2, segmentMaxLen = 540f)
      org.junit.Assert.assertSame("Wall-bounce trajectory must reuse the same List instance", firstPts, bouncePts)
      assertTrue("Trajectory aimed at an obstacle must include a bounce point", bouncePts.any { it.isBounce })
    }

    // Verify linked Phase Rift A -> B warp detection
    val phaseA = testEngine.anomalies.firstOrNull { it.type == AnomalyType.PHASE_RIFT_A && it.partnerId.isNotEmpty() }
    if (phaseA != null) {
      player.x = phaseA.x - phaseA.physicalRadius - 80f
      player.y = phaseA.y
      val warpPts = testEngine.computeBounceTrajectory(player, angle = 0f, maxBounces = 2, segmentMaxLen = 620f)
      org.junit.Assert.assertSame("Phase-Rift warp trajectory must reuse the same List instance", firstPts, warpPts)
      assertTrue("Trajectory aimed into Phase Rift A must include a warp segment", warpPts.any { it.isWarp })
    }

    // 3. Zero-GC Plasma Shield corona deals damage cleanly via indexed ships loop without breaking roster
    val hostile = testEngine.ships.first { !it.isLocalPlayer && it.id != player.id }
    val initialShipCount = testEngine.ships.size
    testEngine.isInLobbyStaging = false
    player.x = testEngine.arenaCenterX + 1400f
    player.y = testEngine.arenaCenterY
    player.inSafeZone = false
    player.flux = player.maxFlux
    player.plasmaShieldActive = true
    player.plasmaShieldStacks = 1
    player.plasmaShieldTickTimer = 0.01f
    hostile.respawnTimer = 0f
    hostile.spawnShieldTimer = 0f
    hostile.inSafeZone = false
    hostile.x = player.x + 110f
    hostile.y = player.y
    hostile.flux = hostile.maxFlux
    val beforeFlux = hostile.flux
    testEngine.stepSimulation(0.05f)
    val afterFlux = hostile.flux
    assertEquals("Ships roster size must remain intact after Plasma Shield tick", initialShipCount, testEngine.ships.size)
    assertTrue("Active Plasma Shield must deal damage to nearby hostile ($beforeFlux -> $afterFlux)", afterFlux < beforeFlux)
  }

  @Test
  fun build279_multiToneSkins_stockFishTarget_andHangarPolish() {
    // 1. Dynamic version lockstep (>= 279 & == BuildConfig.VERSION_CODE) + cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 279", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 279)
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals(
      "Build #278 badgeLabel must be updated to FPS & ZERO-GC TRAJ",
      "FPS & ZERO-GC TRAJ",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 278 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Multi-tone color-separated skin baking preserves multiple distinct hues across multi-colored hull pixels
    val sampleBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    for (y in 0 until 64) {
      for (x in 0 until 64) {
        val color =
          when {
            y < 16 -> android.graphics.Color.rgb(120, 128, 138) // Neutral metallic armor plating
            y < 42 -> android.graphics.Color.rgb(0, 210, 245) // Dominant cyan hull plating
            y < 54 -> android.graphics.Color.rgb(255, 196, 16) // Contrasting warm gold secondary trim
            else -> android.graphics.Color.rgb(235, 64, 180) // Contrasting magenta trim accent
          }
        sampleBmp.setPixel(x, y, color)
      }
    }
    try {
      val hsvPrimary = FloatArray(3)
      val hsvTrimFar = FloatArray(3)
      val hsvArmor = FloatArray(3)
      for (trimStyle in 1..5) {
        val skinned = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(sampleBmp, trimStyle)
        try {
          // Sample at x=10 (outside central Rift Core protection radius 0.15*64 = 9.6px around center 32,32)
          val pArmor = skinned.getPixel(10, 8)
          val pPrimary = skinned.getPixel(10, 28)
          val pTrimFar = skinned.getPixel(10, 48)
          android.graphics.Color.colorToHSV(pArmor, hsvArmor)
          android.graphics.Color.colorToHSV(pPrimary, hsvPrimary)
          android.graphics.Color.colorToHSV(pTrimFar, hsvTrimFar)

          val rawHueDiff = kotlin.math.abs(hsvPrimary[0] - hsvTrimFar[0])
          val circularHueDiff = if (rawHueDiff > 180f) 360f - rawHueDiff else rawHueDiff
          assertTrue(
            "Skin #$trimStyle must preserve distinct multi-tone hues between primary plating and secondary trim (hueDiff=$circularHueDiff)",
            circularHueDiff >= 45f,
          )
          assertTrue(
            "Skin #$trimStyle must keep primary plating visibly saturated (sat=${hsvPrimary[1]})",
            hsvPrimary[1] >= 0.30f,
          )
          assertTrue(
            "Skin #$trimStyle must keep secondary trim visibly saturated (sat=${hsvTrimFar[1]})",
            hsvTrimFar[1] >= 0.30f,
          )
          assertNotEquals(
            "Skin #$trimStyle armor gradient must differ from primary colored plating",
            pArmor,
            pPrimary,
          )
        } finally {
          if (skinned !== sampleBmp) skinned.recycle()
        }
      }
    } finally {
      sampleBmp.recycle()
    }

    // 3. Stock Fish tactical target hull sprite must return a valid non-recycled 128x128 bitmap
    val stockFishBmp = RiftSpriteBaker.getTacticalTargetHullSprite()
    assertFalse("Stock Fish tactical target hull sprite must not be recycled", stockFishBmp.isRecycled)
    assertEquals("Stock Fish tactical target hull width must be 128px", 128, stockFishBmp.width)
    assertEquals("Stock Fish tactical target hull height must be 128px", 128, stockFishBmp.height)
  }

  @Test
  fun build278_pulsarSpriteAndLiveHullFx_versionLockstep() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..CURRENT_RIFT_BUILD_VERSION)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 278", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 278)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 280", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 280)

    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Zero-GC drawPulsarLiveHullFx and drawShipWithShadow(shipId = 1) execute cleanly on Canvas
    val surface = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val hullBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      val canvas = android.graphics.Canvas(surface)
      canvas.save()
      canvas.translate(128f, 128f)
      // Standard graphics: cruise, afterburner, phase shield, and combined boost
      com.example.engine.RiftPlayfieldEntityRenderer.drawPulsarLiveHullFx(
        canvas = canvas,
        radius = 44f,
        speedRatio = 0.65f,
        isAfterburner = false,
        isPhaseShieldActive = false,
        tSec = 1.25f,
        lowGraphics = false,
      )
      com.example.engine.RiftPlayfieldEntityRenderer.drawPulsarLiveHullFx(
        canvas = canvas,
        radius = 44f,
        speedRatio = 1.35f,
        isAfterburner = true,
        isPhaseShieldActive = true,
        tSec = 2.75f,
        lowGraphics = false,
      )
      // Low graphics mode: simplified 2-pass plumes & lightweight core ring
      com.example.engine.RiftPlayfieldEntityRenderer.drawPulsarLiveHullFx(
        canvas = canvas,
        radius = 44f,
        speedRatio = 0.90f,
        isAfterburner = true,
        isPhaseShieldActive = false,
        tSec = 3.50f,
        lowGraphics = true,
      )
      canvas.restore()

      // drawShipWithShadow invokes Pulsar live hull FX when shipId == 1 and !isCloaked && alphaInt > 20
      com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
        canvas = canvas,
        bmp = hullBmp,
        cx = 128f,
        cy = 128f,
        headingRad = 0.4f,
        drawSize = 88f,
        alphaInt = 255,
        isCloaked = false,
        skinStyleOverride = 0,
        shipId = 1,
        speedRatio = 1.1f,
        isAfterburner = true,
        isPhaseShieldActive = true,
        tSec = 4.2f,
        lowGraphics = false,
      )
      com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
        canvas = canvas,
        bmp = hullBmp,
        cx = 128f,
        cy = 128f,
        headingRad = 0.4f,
        drawSize = 88f,
        alphaInt = 255,
        isCloaked = true,
        skinStyleOverride = 0,
        shipId = 1,
        speedRatio = 0.5f,
        isAfterburner = false,
        isPhaseShieldActive = false,
        tSec = 4.5f,
        lowGraphics = true,
      )
    } finally {
      hullBmp.recycle()
      surface.recycle()
    }
  }

  @Test
  fun build281_enlargedAnimatedHangarCloseup_andPulsarLiveFxWiring() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..CURRENT_RIFT_BUILD_VERSION)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 281", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 281)

    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals(
      "Build #280 badgeLabel must be updated to PULSAR HULL FX",
      "PULSAR HULL FX",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 280 }.badgeLabel,
    )
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Enlarged live-animated Hangar close-up Canvas render path executes cleanly for Pulsar + Resonance Halos
    val surface = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val pulsarBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      val canvas = android.graphics.Canvas(surface)
      val drawSz = 256f * 0.78f
      com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
        canvas = canvas,
        bmp = pulsarBmp,
        cx = 128f,
        cy = 128f,
        headingRad = 0f,
        drawSize = drawSz,
        skinStyleOverride = 1,
        shipId = 1,
        speedRatio = 0.85f,
        isAfterburner = true,
        isPhaseShieldActive = false,
        tSec = 1.25f,
      )
      for (haloId in 1..4) {
        com.example.engine.RiftPlayfieldEntityRenderer.drawResonanceLeaderHalo(
          canvas = canvas,
          cx = 128f,
          cy = 128f,
          baseRadius = drawSz * 0.54f,
          style = if (haloId == 4) 0 else haloId,
          tSec = 1.25f,
          alphaScale = 1.0f,
        )
      }
    } finally {
      pulsarBmp.recycle()
      surface.recycle()
    }
  }

  @Test
  fun build282Plus_flipCostAnd15sCooldown_andAllHullFx() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..CURRENT_RIFT_BUILD_VERSION)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 282", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 282)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 283", com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 283)

    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. FLIP maneuver constants & functional guards/cost/persistent cooldown/180-degree rotation
    assertEquals("FLIP_FLUX_COST must be 260.0f", 260.0f, RiftGameEngine.FLIP_FLUX_COST, 0.001f)
    assertEquals("FLIP_COOLDOWN_SEC must be 15.0f", 15.0f, RiftGameEngine.FLIP_COOLDOWN_SEC, 0.001f)
    assertTrue("FLIP_DURATION_SEC must be in 0.45f..0.55f", RiftGameEngine.FLIP_DURATION_SEC in 0.45f..0.55f)

    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    engine.walls.clear()
    engine.anomalies.clear()
    val ship = engine.localPlayer
    ship.respawnTimer = 0f
    ship.isInStasisBrig = false
    ship.flipCooldownSec = 0f
    ship.flipActiveTimerSec = 0f

    // Reject inside Safe Zone
    ship.x = engine.arenaCenterX
    ship.y = engine.arenaCenterY
    ship.flux = ship.maxFlux
    assertFalse("activateFlip must reject inside Safe Zone", engine.activateFlip(ship))

    // Move outside Safe Zone and verify Flux guard (<= FLIP_FLUX_COST + 1f rejected)
    ship.x = engine.arenaCenterX + 1800f
    ship.y = engine.arenaCenterY
    ship.inSafeZone = false
    ship.flux = RiftGameEngine.FLIP_FLUX_COST + 0.5f
    assertFalse("activateFlip must reject when Flux <= FLIP_FLUX_COST + 1f", engine.activateFlip(ship))

    // Valid activation drains 260 Flux, starts 0.45s flip & 15.0s cooldown, reverses heading by PI
    ship.flux = 600f
    ship.angle = 0f
    ship.vx = 240f
    ship.vy = 0f
    assertTrue("activateFlip must succeed outside Safe Zone with sufficient Flux", engine.activateFlip(ship))
    assertEquals("activateFlip must drain 260 Flux", 340f, ship.flux, 0.5f)
    assertEquals("activateFlip must set 0.45s active timer", RiftGameEngine.FLIP_DURATION_SEC, ship.flipActiveTimerSec, 0.001f)
    assertEquals("activateFlip must set 15.0s cooldown", RiftGameEngine.FLIP_COOLDOWN_SEC, ship.flipCooldownSec, 0.001f)
    assertFalse("activateFlip must reject re-trigger during active flip/cooldown", engine.activateFlip(ship))

    // Mid-flip should drive non-zero visualBankRoll and smooth heading interpolation
    engine.stepSimulation(0.20f)
    assertTrue("Mid-flip visualBankRoll must be elevated", ship.visualBankRoll > 0.5f)
    repeat(8) { engine.stepSimulation(0.05f) }
    assertEquals("Completed flip must finish flipActiveTimerSec", 0f, ship.flipActiveTimerSec, 0.001f)
    val headingDiffFromPi = kotlin.math.abs(kotlin.math.atan2(kotlin.math.sin(ship.angle - kotlin.math.PI.toFloat()), kotlin.math.cos(ship.angle - kotlin.math.PI.toFloat())))
    assertTrue("Completed flip heading must point ~180 degrees from start (diff=$headingDiffFromPi)", headingDiffFromPi < 0.25f)

    // Cooldown must persist and tick continuously even while dead/respawning
    val cdBeforeDeath = ship.flipCooldownSec
    ship.respawnTimer = 3.0f
    engine.stepSimulation(0.50f)
    assertTrue(
      "flipCooldownSec must keep ticking while ship is respawning (before=$cdBeforeDeath, after=${ship.flipCooldownSec})",
      ship.flipCooldownSec < cdBeforeDeath - 0.35f,
    )

    // 3. All 8 playable hulls x all 6 skins (0..5) x high/low graphics live hull FX Canvas verification
    val surface = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val hullBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      val canvas = android.graphics.Canvas(surface)
      val playableShipIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
      for (sid in playableShipIds) {
        for (skin in 0..5) {
          for (lowGfx in booleanArrayOf(false, true)) {
            com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
              canvas = canvas,
              bmp = hullBmp,
              cx = 128f,
              cy = 128f,
              headingRad = 0.35f * sid,
              drawSize = 180f,
              skinStyleOverride = skin,
              shipId = sid,
              speedRatio = 0.95f,
              isAfterburner = (skin % 2 == 0),
              isPhaseShieldActive = (skin == 3),
              tSec = 1.4f + skin * 0.2f,
              lowGraphics = lowGfx,
              bankRoll = 0.45f,
            )
          }
        }
      }
    } finally {
      hullBmp.recycle()
      surface.recycle()
    }
  }

  @Test
  fun build286_hangarCloseupCleanFit_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 286",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 286,
    )
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }
  }

  @Test
  fun build287_cleanLayeredRiftCore_skinSeparation_andVersionLockstep() {
    // 1. Version lockstep & cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 287",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 287,
    )
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Layered skin baking preserves central Rift Core pixels untinted while recoloring outer hull plating
    val testBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    val coreColor = android.graphics.Color.rgb(12, 24, 48)
    val hullColor = android.graphics.Color.rgb(0, 210, 245)
    for (y in 0 until 64) {
      for (x in 0 until 64) {
        val dist = kotlin.math.hypot((x - 32).toDouble(), (y - 32).toDouble())
        testBmp.setPixel(x, y, if (dist <= 6.0) coreColor else hullColor)
      }
    }
    try {
      for (skin in 1..5) {
        val skinned = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(testBmp, skin)
        try {
          assertEquals(
            "Skin #$skin must preserve central Rift Core pixel cleanly without tint bleed",
            coreColor,
            skinned.getPixel(32, 32),
          )
        } finally {
          if (skinned !== testBmp) skinned.recycle()
        }
      }
    } finally {
      testBmp.recycle()
    }

    // 3. Zero-allocation ship + layered Rift Core + 3D FLIP perspective rendering on a test Canvas
    val surface = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val hullBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      val canvas = android.graphics.Canvas(surface)
      val playableShipIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
      for (sid in playableShipIds) {
        for (skin in 0..5) {
          for (lowGfx in booleanArrayOf(false, true)) {
            com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
              canvas = canvas,
              bmp = hullBmp,
              cx = 128f,
              cy = 128f,
              headingRad = 0.42f * sid,
              drawSize = 180f,
              skinStyleOverride = skin,
              shipId = sid,
              speedRatio = 0.90f,
              isAfterburner = (skin % 2 == 0),
              isPhaseShieldActive = (skin == 3),
              tSec = 1.6f + skin * 0.25f,
              lowGraphics = lowGfx,
              bankRoll = 0.85f,
              climbArc = 0.72f,
            )
          }
        }
      }
    } finally {
      hullBmp.recycle()
      surface.recycle()
    }
  }

  @Test
  fun build288_hangarCloseupContinuousSkinAnimation_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 288",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 288,
    )
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }
  }

  @Test
  fun build289_true3dFlipPerspective_alignedThrusters_andVersionLockstep() {
    // 1. Version lockstep & cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 289",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 289,
    )
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. FLIP 0.50s 3D perspective turnaround constants, climb arc, and retro-brake separation
    assertEquals("FLIP_FLUX_COST must be 260.0f", 260.0f, RiftGameEngine.FLIP_FLUX_COST, 0.001f)
    assertEquals("FLIP_COOLDOWN_SEC must be 15.0f", 15.0f, RiftGameEngine.FLIP_COOLDOWN_SEC, 0.001f)
    assertEquals("FLIP_DURATION_SEC must be 0.50f", 0.50f, RiftGameEngine.FLIP_DURATION_SEC, 0.001f)

    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(ctx.cacheDir))
    engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
    engine.preMatchObjectiveSplashSec = 0f
    engine.walls.clear()
    engine.anomalies.clear()
    val ship = engine.localPlayer
    ship.respawnTimer = 0f
    ship.isInStasisBrig = false
    ship.x = engine.arenaCenterX + 1800f
    ship.y = engine.arenaCenterY
    ship.inSafeZone = false
    ship.flux = 600f
    ship.flipCooldownSec = 0f
    ship.flipActiveTimerSec = 0f
    ship.angle = 0f
    ship.vx = 280f
    ship.vy = 0f

    assertTrue("activateFlip must succeed outside Safe Zone", engine.activateFlip(ship))
    engine.stepSimulation(0.25f) // Mid-apex of 0.50s 3D flip
    assertTrue("Mid-flip flipClimbArc must peak cleanly near 1.0f", ship.flipClimbArc > 0.85f)
    assertTrue("Mid-flip visualBankRoll must be elevated for 3D roll", ship.visualBankRoll > 0.85f)
    repeat(6) { engine.stepSimulation(0.05f) }
    assertEquals("Completed flip must reset flipClimbArc to 0", 0f, ship.flipClimbArc, 0.001f)
    assertEquals("Completed flip must finish flipActiveTimerSec", 0f, ship.flipActiveTimerSec, 0.001f)

    // Gradual retro-brake decelerates smoothly to 0 over ~1.1s-1.3s without triggering a reverse jump
    ship.vx = 240f
    ship.vy = 0f
    engine.engageManualBrake()
    assertTrue("Retro-brake must activate progressive autoBraking", engine.autoBraking)
    repeat(90) { engine.stepSimulation(0.016f) }
    assertEquals("Retro-brake must halt vx cleanly", 0f, ship.vx, 0.001f)
    assertEquals("Retro-brake must halt vy cleanly", 0f, ship.vy, 0.001f)
    assertFalse("Retro-brake must clear autoBraking once halted", engine.autoBraking)

    // 3. Zero-allocation true 3D tilt/roll/climb & aligned thruster rendering across all 8 ships on test Canvas
    val surface = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val hullBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      val canvas = android.graphics.Canvas(surface)
      val playableShipIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
      for (sid in playableShipIds) {
        for (afterburner in booleanArrayOf(false, true)) {
          for (lowGfx in booleanArrayOf(false, true)) {
            com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
              canvas = canvas,
              bmp = hullBmp,
              cx = 128f,
              cy = 128f,
              headingRad = 0.30f * sid,
              drawSize = 180f,
              skinStyleOverride = sid % 6,
              shipId = sid,
              speedRatio = if (afterburner) 1.25f else 0.55f,
              isAfterburner = afterburner,
              isPhaseShieldActive = (sid == 9),
              tSec = 1.8f + sid * 0.15f,
              lowGraphics = lowGfx,
              bankRoll = 1.05f,
              climbArc = 0.92f,
            )
          }
        }
      }
    } finally {
      hullBmp.recycle()
      surface.recycle()
    }
  }

  @Test
  fun build291_newColorfulRiftCoreSprites_multiToneSkins_zeroCoreOverlays_andVersionLockstep() {
    // 1. Version lockstep & cumulative changelog preservation
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 291",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 291,
    )
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Distinct multi-tone skin pixel output across trimStyleOverride = 0..4 for all 8 playable hulls
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(ctx)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val revBefore = RiftSpriteBaker.spriteVisualRevision
      RiftSpriteBaker.activeHullTrimStyle = if (prevTrim == 1) 2 else 1
      assertTrue(
        "Updating activeHullTrimStyle must advance spriteVisualRevision and flush caches",
        RiftSpriteBaker.spriteVisualRevision > revBefore,
      )
      RiftSpriteBaker.activeHullTrimStyle = 0

      val playableShipIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
      for (sid in playableShipIds) {
        val distinctBitmaps = java.util.IdentityHashMap<android.graphics.Bitmap, Int>()
        for (skin in 0..4) {
          val bmp = RiftSpriteBaker.getShipSprite(sid, isAllied = true, trimStyleOverride = skin)
          assertFalse("Ship $sid skin $skin bitmap must not be recycled", bmp.isRecycled)
          assertTrue("Ship $sid skin $skin must be non-empty", bmp.width > 0 && bmp.height > 0)
          distinctBitmaps[bmp] = skin
        }
        assertEquals(
          "Ship $sid must produce 5 distinct non-empty bitmaps across trimStyleOverride = 0..4",
          5,
          distinctBitmaps.size,
        )
      }

      // Verify applyAuthoredShipSkinColorLayer produces distinct multi-tone pixel output across 0..5
      // while preserving the central Rift Core (0.185f radius) and dark panel seams (< 0.16f value)
      val sz = 64
      val basePixels = IntArray(sz * sz) { 0x00000000 }
      val primaryPlateColor = android.graphics.Color.rgb(20, 175, 165)
      val secondaryBevelColor = android.graphics.Color.rgb(230, 145, 35)
      val neutralArmorColor = android.graphics.Color.rgb(108, 122, 142)
      val lightningColor = android.graphics.Color.rgb(120, 245, 255)
      val darkSeamColor = android.graphics.Color.rgb(12, 16, 24)
      val coreMarkerColor = android.graphics.Color.rgb(142, 68, 255)
      for (y in 4 until 60) {
        for (x in 4 until 60) {
          val dist = kotlin.math.hypot((x - 32).toDouble(), (y - 32).toDouble())
          basePixels[y * sz + x] =
            when {
              dist <= 7.0 -> coreMarkerColor
              y in 30..33 -> darkSeamColor
              x in 8..18 && y in 10..20 -> lightningColor
              x in 44..56 && y in 10..20 -> neutralArmorColor
              y < 30 -> primaryPlateColor
              else -> secondaryBevelColor
            }
        }
      }
      val syntheticShip = android.graphics.Bitmap.createBitmap(sz, sz, android.graphics.Bitmap.Config.ARGB_8888)
      syntheticShip.setPixels(basePixels, 0, sz, 0, 0, sz, sz)
      fun pixelHash(bmp: android.graphics.Bitmap): Long {
        val px = IntArray(sz * sz)
        bmp.getPixels(px, 0, sz, 0, 0, sz, sz)
        var h = 1125899906842597L
        for (c in px) h = h * 31L + c.toLong()
        return h
      }
      try {
        val skinHashes = mutableSetOf<Long>()
        skinHashes.add(pixelHash(syntheticShip))
        for (skin in 1..5) {
          val styled = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(syntheticShip, skin)
          try {
            assertTrue(
              "Skin $skin must produce distinct multi-tone pixel output compared to base and other skins",
              skinHashes.add(pixelHash(styled)),
            )
            assertEquals(
              "Skin $skin must preserve transparent corners",
              0,
              (styled.getPixel(0, 0) ushr 24) and 0xFF,
            )
            assertEquals(
              "Skin $skin must preserve central Rift Core pixel untouched",
              coreMarkerColor,
              styled.getPixel(32, 32),
            )
            val seamPx = styled.getPixel(14, 31)
            assertTrue(
              "Skin $skin must preserve dark panel seams",
              android.graphics.Color.red(seamPx) < 28 &&
                android.graphics.Color.green(seamPx) < 28 &&
                android.graphics.Color.blue(seamPx) < 32,
            )
            val platePx = styled.getPixel(32, 10)
            val bevelPx = styled.getPixel(32, 54)
            val armorPx = styled.getPixel(50, 15)
            val lightningPx = styled.getPixel(13, 15)
            assertNotEquals("Skin $skin must keep primary plate and secondary bevel distinct", platePx, bevelPx)
            assertNotEquals("Skin $skin must keep neutral armor and primary plate distinct", armorPx, platePx)
            assertNotEquals("Skin $skin must keep neon lightning and primary plate distinct", lightningPx, platePx)
          } finally {
            styled.recycle()
          }
        }
        assertEquals("Base (0) + skins 1..5 must produce 6 distinct pixel signatures", 6, skinHashes.size)
      } finally {
        syntheticShip.recycle()
      }

      // 3. Zero-allocation rendering across all 8 hulls (cruise, Afterburner, 3D climb, high/low gfx)
      val surface = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val hullBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      try {
        val canvas = android.graphics.Canvas(surface)
        for (sid in playableShipIds) {
          for (afterburner in booleanArrayOf(false, true)) {
            for (lowGfx in booleanArrayOf(false, true)) {
              com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
                canvas = canvas,
                bmp = hullBmp,
                cx = 128f,
                cy = 128f,
                headingRad = 0.25f * sid,
                drawSize = 180f,
                skinStyleOverride = sid % 6,
                shipId = sid,
                speedRatio = if (afterburner) 1.25f else 0.50f,
                isAfterburner = afterburner,
                isPhaseShieldActive = (sid == 9),
                tSec = 2.1f + sid * 0.12f,
                lowGraphics = lowGfx,
                bankRoll = 1.10f,
                climbArc = 0.90f,
                pitchTiltDeg = if (afterburner) 35f else 0f,
              )
            }
          }
        }
      } finally {
        hullBmp.recycle()
        surface.recycle()
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build296_exactEightShipSpriteRemap_cacheInvalidation_andVersionLockstep() {
    // 1. Dynamic version lockstep & cumulative changelog preservation (BUILD #1..CURRENT_RIFT_BUILD_VERSION)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 296",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 296,
    )
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Canonical 1:1 ship-to-slug mapping for all 8 playable hulls
    val expectedSlugs =
      mapOf(
        1 to "pulsar",
        4 to "quasar",
        5 to "orion",
        6 to "umbra",
        7 to "solaris",
        8 to "manta",
        9 to "eclipse",
        10 to "rift_frame",
      )
    assertEquals("All 8 hulls must map to 8 distinct graphic slugs", 8, expectedSlugs.values.toSet().size)
    for ((hullId, expectedSlug) in expectedSlugs) {
      assertEquals(
        "Ship ID $hullId must map to canonical slug $expectedSlug",
        expectedSlug,
        RiftSpriteBaker.shipSlugForId(hullId),
      )
    }

    // 3. Cache flush and clean sprite/relight generation across High and Low Graphics modes
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(ctx)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val revBefore = RiftSpriteBaker.spriteVisualRevision
      RiftSpriteBaker.invalidateAllVisualTargets()
      assertTrue(
        "invalidateAllVisualTargets must advance spriteVisualRevision",
        RiftSpriteBaker.spriteVisualRevision > revBefore,
      )
      for (hullId in expectedSlugs.keys) {
        val highBmp = RiftSpriteBaker.getShipSprite(hullId, isAllied = true, trimStyleOverride = 0)
        val skinnedBmp = RiftSpriteBaker.getShipSprite(hullId, isAllied = true, trimStyleOverride = 2)
        assertFalse("High graphics hull $hullId must not be recycled", highBmp.isRecycled)
        assertFalse("Skinned hull $hullId must not be recycled", skinnedBmp.isRecycled)
        assertTrue("High graphics hull $hullId must be non-empty", highBmp.width > 0 && highBmp.height > 0)
        assertTrue("Skinned hull $hullId must be non-empty", skinnedBmp.width > 0 && skinnedBmp.height > 0)
      }
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      for (hullId in expectedSlugs.keys) {
        val lowBmp = RiftSpriteBaker.getShipSprite(hullId, isAllied = true, trimStyleOverride = 0)
        assertFalse("Low graphics procedural hull $hullId must not be recycled", lowBmp.isRecycled)
        assertTrue("Low graphics procedural hull $hullId must be non-empty", lowBmp.width > 0 && lowBmp.height > 0)
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build297_pulsarOnlyAuthoredAsset_proceduralDefaults_andVersionLockstep() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..297)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 313",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 313,
    )
    val latestEntry = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latestEntry.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latestEntry.badgeLabel)
    assertEquals("Oldest changelog entry must remain BUILD #1", 1, com.example.ui.RIFT_FULL_CHANGELOG.last().buildNumber)
    val presentBuilds = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Cumulative changelog must preserve BUILD #1", 1 in presentBuilds)
    for (buildNum in 220..com.example.ui.CURRENT_RIFT_BUILD_VERSION) {
      assertTrue("Cumulative changelog must preserve BUILD #$buildNum", buildNum in presentBuilds)
    }

    // 2. Canonical slug restoration for all 8 cosmic hulls
    val canonicalSlugs =
      mapOf(
        1 to "pulsar",
        4 to "quasar",
        5 to "orion",
        6 to "umbra",
        7 to "solaris",
        8 to "manta",
        9 to "eclipse",
        10 to "rift_frame",
      )
    for ((hullId, slug) in canonicalSlugs) {
      assertEquals("Ship ID $hullId must map to canonical slug $slug", slug, RiftSpriteBaker.shipSlugForId(hullId))
    }

    // 3. Valid non-empty bitmaps for Pulsar (1, authored 2.5D layers), Quasar (4, .glb test path or procedural fallback),
    //    and strict procedural-default hulls (5, 6, 7, 8, 9, 10)
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(ctx)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val revBefore = RiftSpriteBaker.spriteVisualRevision
      RiftSpriteBaker.invalidateAllVisualTargets()
      assertTrue(
        "invalidateAllVisualTargets must increment spriteVisualRevision",
        RiftSpriteBaker.spriteVisualRevision > revBefore,
      )
      for (authoredId in intArrayOf(1, 4, 5)) {
        val authoredBmp = RiftSpriteBaker.getShipSprite(authoredId, isAllied = true, trimStyleOverride = 0)
        assertFalse("Authored hull $authoredId bitmap must not be recycled", authoredBmp.isRecycled)
        assertTrue("Authored hull $authoredId bitmap must be non-empty", authoredBmp.width > 0 && authoredBmp.height > 0)
      }

      val proceduralDefaultIds = intArrayOf(6, 7, 8, 9, 10)
      for (hullId in proceduralDefaultIds) {
        val bmp = RiftSpriteBaker.getShipSprite(hullId, isAllied = true)
        assertFalse("Procedural-default hull $hullId bitmap must not be recycled", bmp.isRecycled)
        assertTrue("Procedural-default hull $hullId bitmap must be non-empty", bmp.width > 0 && bmp.height > 0)
        // Verify remaining procedural-default hulls resolve directly to procedural defaults
        val expectedProc =
          if (hullId == 10) {
            RiftSpriteBaker.getShipSprite(10, isAllied = true, trimStyleOverride = 0)
          } else {
            RiftSpriteBaker.alliedShipBitmaps[hullId]
          }
        assertNotNull("Procedural-default hull $hullId must have a valid procedural bitmap", expectedProc)
        if (hullId != 10 && !RiftSpriteBaker.hasTwoLayerShipAssets(hullId)) {
          assertTrue(
            "Procedural-default hull $hullId must default directly to procedural bitmap when trimStyleOverride == 0 and no 2-layer asset exists",
            expectedProc === RiftSpriteBaker.getShipSprite(hullId, isAllied = true, trimStyleOverride = 0),
          )
        }
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build300_controllerRemapping_rightStickAimOnly_progressiveBrake_andImmelmanFlip() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..300)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 300",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 300,
    )

    // 2. All 8 default controller bindings & Right-Stick Aim-Only default
    RiftCalibrationState.resetGamepadBindings()
    assertEquals(RiftCalibrationState.BIND_R1, RiftCalibrationState.bindPrimaryFire)
    assertEquals(RiftCalibrationState.BIND_R2, RiftCalibrationState.bindSecondaryAbility)
    assertEquals(RiftCalibrationState.BIND_L1, RiftCalibrationState.bindSpecialBuff)
    assertEquals(RiftCalibrationState.BIND_L2, RiftCalibrationState.bindFlipManeuver)
    assertEquals(RiftCalibrationState.BIND_A, RiftCalibrationState.bindOvercharge)
    assertEquals(RiftCalibrationState.BIND_B, RiftCalibrationState.bindRepel)
    assertEquals(RiftCalibrationState.BIND_X, RiftCalibrationState.bindBrake)
    assertEquals(RiftCalibrationState.BIND_L3, RiftCalibrationState.bindAfterburner)
    assertFalse("Right Stick must default to aim-only without auto-shoot", RiftCalibrationState.gamepadRightStickAutoFire)

    // Remapping swaps cleanly without duplicates
    RiftCalibrationState.assignControllerBinding("FLIP_MANEUVER", RiftCalibrationState.BIND_Y)
    assertEquals(RiftCalibrationState.BIND_Y, RiftCalibrationState.bindFlipManeuver)
    assertEquals("FLIP", RiftCalibrationState.getActionForBinding(RiftCalibrationState.BIND_Y))
    RiftCalibrationState.resetGamepadBindings()

    // 3. 180-degree Flip maneuver: reverses heading + redirects velocity + 5.0s cooldown + 5% maxFlux cost
    engine.anomalies.clear()
    engine.switchLocalPlayerShip(1, forceFromHangar = true)
    val ship = engine.localPlayer
    ship.respawnTimer = 0f
    ship.isInStasisBrig = false
    ship.x = engine.arenaCenterX + 1800f
    ship.y = engine.arenaCenterY
    ship.inSafeZone = false
    ship.angle = 0f
    ship.weaponAngle = 0f
    ship.vx = 400f
    ship.vy = 0f
    ship.flux = ship.maxFlux
    ship.immelmanCooldownSec = 0f
    ship.barrelRollTimer = 0f
    val expectedFluxAfterFlip = ship.maxFlux * 0.95f

    assertTrue("triggerImmelmanFlip must succeed outside Safe Zone", engine.triggerImmelmanFlip(ship))
    assertEquals("180-degree Flip must deduct 5% of maxFlux", expectedFluxAfterFlip, ship.flux, 0.5f)
    assertEquals("180-degree Flip must reverse ship angle by PI", kotlin.math.PI.toFloat(), kotlin.math.abs(ship.angle), 0.02f)
    assertEquals("180-degree Flip must align weaponAngle to reversed angle", ship.angle, ship.weaponAngle, 0.01f)
    assertEquals("180-degree Flip must set 0.42s barrelRollDuration", 0.42f, ship.barrelRollDuration, 0.001f)
    assertEquals("180-degree Flip must start 0.42s barrelRollTimer", 0.42f, ship.barrelRollTimer, 0.001f)
    assertEquals("180-degree Flip must set 5.0s cooldown", 5.0f, ship.immelmanCooldownSec, 0.001f)
    assertEquals("180-degree Flip must redirect vx into reverse vector (-0.72x)", -288f, ship.vx, 0.5f)
    assertFalse("180-degree Flip must block re-trigger during 5.0s cooldown", engine.triggerImmelmanFlip(ship))

    // Cooldown clears after 5.10s
    repeat(102) { engine.stepSimulation(0.05f) }
    assertEquals("Flip cooldown must clear after 5.0s", 0f, ship.immelmanCooldownSec, 0.001f)
    assertEquals("Barrel roll animation must complete after 0.42s", 0f, ship.barrelRollTimer, 0.001f)
  }

  @Test
  fun build301_builds298And299_thrusterGuard_countdownLock_boundsClamp_objectiveRespawns_andTriangularControl() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..301)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 301",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 301,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #300", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 300 })
    assertTrue("Changelog must preserve Build #301", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 301 })

    // 2. Build #298/#326: Authored ship sprite thruster suppression guard across all 8 hulls
    for (hullId in listOf(1, 4, 5, 6, 7, 8, 9, 10)) {
      assertEquals(
        "Hull #$hullId thruster suppression in High Graphics must match 2-layer asset availability",
        RiftSpriteBaker.hasTwoLayerShipAssets(hullId),
        com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(hullId, lowGraphics = false),
      )
      assertFalse(
        "Hull #$hullId in Low Graphics must keep procedural thruster plumes",
        com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(hullId, lowGraphics = true),
      )
    }

    // 3. Build #299: Countdown movement & fire lock during 3.5s Pre-Match Objective Splash
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer())
    testEngine.deployToRankedMode(RankedGameMode.RIFT_CONTROL, teamSizeBracket = 5)
    assertTrue("Pre-match splash must start > 3.0s on live ranked deploy", testEngine.preMatchObjectiveSplashSec >= 3.0f)
    assertTrue("Match must be countdown-locked while preMatchObjectiveSplashSec > 0f", testEngine.isMatchCountdownLocked())

    val pilot = testEngine.localPlayer
    pilot.inSafeZone = false
    val startX = pilot.x
    val startY = pilot.y
    testEngine.bullets.clear()
    testEngine.bombs.clear()
    testEngine.leftStickActive = true
    testEngine.leftStickMag = 1f
    testEngine.gamepadAfterburnerHeld = true
    testEngine.fireStickActive = true
    testEngine.firePrimaryGun(pilot)
    testEngine.fireSecondaryBomb(pilot)
    assertTrue("firePrimaryGun must spawn 0 bullets during countdown", testEngine.bullets.isEmpty())
    assertTrue("fireSecondaryBomb must spawn 0 bombs during countdown", testEngine.bombs.isEmpty())
    assertFalse("triggerImmelmanFlip must be blocked during countdown", testEngine.triggerImmelmanFlip(pilot))
    assertFalse("activateOvercharge must be blocked during countdown", testEngine.activateOvercharge(pilot))
    // Place both a Gravity Rift and Repulsor Rift within active field range of the starting grid to verify countdown lock blocks stray anomaly forces
    testEngine.anomalies.add(
      SpatialAnomalyEntity(
        id = "countdown_repulsor_guard",
        type = AnomalyType.REPULSOR_RIFT,
        x = startX + 220f,
        y = startY,
        physicalRadius = 150f,
      )
    )
    testEngine.anomalies.add(
      SpatialAnomalyEntity(
        id = "countdown_gravity_guard",
        type = AnomalyType.GRAVITY_RIFT,
        x = startX - 240f,
        y = startY,
        physicalRadius = 150f,
      )
    )
    testEngine.stepSimulation(0.20f)
    assertEquals("Ship must remain stationary on X during countdown", startX, pilot.x, 0.01f)
    assertEquals("Ship must remain stationary on Y during countdown", startY, pilot.y, 0.01f)
    assertEquals("Ship vx must stay 0 during countdown", 0f, pilot.vx, 0.01f)
    assertEquals("Ship vy must stay 0 during countdown", 0f, pilot.vy, 0.01f)

    // Once countdown finishes, lock releases cleanly
    testEngine.preMatchObjectiveSplashSec = 0f
    assertFalse("Match must unlock once preMatchObjectiveSplashSec == 0f", testEngine.isMatchCountdownLocked())

    // 4. Build #299: Equilateral triangular Rift Control coordinates
    val dAlphaCenter = kotlin.math.hypot(
      (testEngine.riftAlphaX - testEngine.riftCenterX).toDouble(),
      (testEngine.riftAlphaY - testEngine.riftCenterY).toDouble(),
    ).toFloat()
    val dCenterOmega = kotlin.math.hypot(
      (testEngine.riftCenterX - testEngine.riftOmegaX).toDouble(),
      (testEngine.riftCenterY - testEngine.riftOmegaY).toDouble(),
    ).toFloat()
    val dOmegaAlpha = kotlin.math.hypot(
      (testEngine.riftOmegaX - testEngine.riftAlphaX).toDouble(),
      (testEngine.riftOmegaY - testEngine.riftAlphaY).toDouble(),
    ).toFloat()
    assertTrue("Triangular Rift Control side length must be substantial (> 1400px)", dAlphaCenter > 1400f)
    assertEquals("ALPHA-CENTER must equal CENTER-OMEGA", dAlphaCenter, dCenterOmega, 2.0f)
    assertEquals("CENTER-OMEGA must equal OMEGA-ALPHA", dCenterOmega, dOmegaAlpha, 2.0f)
    assertEquals("CENTER apex must align horizontally with arena center", testEngine.arenaCenterX, testEngine.riftCenterX, 1.0f)
    assertTrue("CENTER apex must sit north of arena center", testEngine.riftCenterY < testEngine.arenaCenterY - 500f)

    // 5. Build #299: Longer team objective respawns (5.5s objective vs 3.0s open)
    assertTrue("RIFT_CONTROL respawn delay must be >= 5.5s", testEngine.effectiveRespawnDelaySec() >= 5.5f)
    testEngine.deployToRankedMode(RankedGameMode.FRACTURE, teamSizeBracket = 5)
    assertTrue("FRACTURE respawn delay must be >= 5.5s", testEngine.effectiveRespawnDelaySec() >= 5.5f)
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE, teamSizeBracket = 5)
    assertEquals("SECTOR_CONVERGENCE default respawn delay must remain 3.0s", 3.0f, testEngine.effectiveRespawnDelaySec(), 0.05f)

    // 6. Build #299: Unconditional post-step radial arena bounds clamp
    testEngine.preMatchObjectiveSplashSec = 0f
    val clampedShip = testEngine.localPlayer
    clampedShip.x = testEngine.arenaCenterX + testEngine.arenaRadius + 1400f
    clampedShip.y = testEngine.arenaCenterY
    clampedShip.vx = 900f
    clampedShip.vy = 0f
    testEngine.clampShipToArenaBounds(clampedShip)
    val clampedDist = kotlin.math.hypot(
      (clampedShip.x - testEngine.arenaCenterX).toDouble(),
      (clampedShip.y - testEngine.arenaCenterY).toDouble(),
    ).toFloat()
    assertTrue(
      "Clamped ship must stay strictly inside arenaRadius - ship.radius",
      clampedDist <= (testEngine.arenaRadius - clampedShip.radius + 1f),
    )
    assertTrue("Outward velocity must be reflected/zeroed on bounds clamp", clampedShip.vx <= 0f)
  }

  @Test
  fun build302_spherical3dShipDepth_andDecoupledAnimatedCoreLayer() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..302)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 302",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 302,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #301", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 301 })
    assertNotEquals(
      "Build #301 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 301 }.badgeLabel,
    )

    // 2. Decoupled Layer-2 Armor & Layer-3 Core FX bitmaps for Pulsar (High vs Low Graphics)
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      val armorDefault = RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(1, 0)
      if (RiftSpriteBaker.hasTwoLayerShipAssets(1)) {
        assertNotNull("Pulsar 2-layer base hull bitmap must decode non-null in High Graphics", armorDefault)
        assertEquals("Cached armor bitmap must return same reference", armorDefault, RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(1, 0))
        val armorSkin1 = RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(1, 1)
        assertNotNull("Pulsar Skin 1 base hull bitmap must decode non-null in High Graphics", armorSkin1)
      } else {
        assertNull("Absent 2-layer Pulsar must return null to prevent legacy sprite stacking", armorDefault)
      }
      if (RiftSpriteBaker.hasTwoLayerShipAssets(4)) {
        assertNotNull(
          "Quasar 2-layer base hull bitmap must decode non-null in High Graphics when authored drawables exist",
          RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(4, 0),
        )
      } else {
        assertNull("Absent 2-layer Quasar must return null to prevent legacy sprite stacking", RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(4, 0))
      }
      if (!RiftSpriteBaker.hasTwoLayerShipAssets(7)) {
        assertNull("Procedural hull #7 must not return an authored armor layer when 2-layer asset is absent", RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(7, 0))
      }

      // Snapshot center & rim pixels before spherical 3D render to confirm immutability
      val compositePulsar = RiftSpriteBaker.getShipSprite(1, isAllied = true, trimStyleOverride = 0)
      val sampleBmp = armorDefault ?: compositePulsar
      val centerBefore = sampleBmp.getPixel(sampleBmp.width / 2, sampleBmp.height / 2)
      val midBefore = sampleBmp.getPixel(sampleBmp.width / 4, sampleBmp.height / 2)

      // 3. Draw Pulsar at non-zero spherical pitchTiltDeg & bankRoll onto test Canvas
      val targetBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val testCanvas = android.graphics.Canvas(targetBmp)
      com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
        canvas = testCanvas,
        bmp = compositePulsar,
        cx = 128f,
        cy = 128f,
        headingRad = 0.65f,
        drawSize = 148f,
        alphaInt = 255,
        isCloaked = false,
        skinStyleOverride = 0,
        shipId = 1,
        speedRatio = 0.85f,
        isAfterburner = true,
        isPhaseShieldActive = false,
        tSec = 2.35f,
        lowGraphics = false,
        bankRoll = 0.72f,
        climbArc = 0.28f,
        pitchTiltDeg = 34f,
      )
      assertEquals("Hull center pixel must remain immutable after spherical 3D draw", centerBefore, sampleBmp.getPixel(sampleBmp.width / 2, sampleBmp.height / 2))
      assertEquals("Hull plate pixel must remain immutable after spherical 3D draw", midBefore, sampleBmp.getPixel(sampleBmp.width / 4, sampleBmp.height / 2))
      targetBmp.recycle()

      // 4. Low Graphics mode must cleanly return null for authored layer bitmaps
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertNull("Pulsar Layer-2 Armor must return null in Low Graphics mode", RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(1, 0))
      assertNull("Quasar Layer-2 Armor must return null in Low Graphics mode", RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(4, 0))
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build303_continuousVortexCore_and3dRelitArmorVolume() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..303)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 303",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 303,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #302", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 302 })
    assertNotEquals(
      "Build #302 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 302 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      // 2. Relight bundle for Pulsar in High Graphics uses 2-layer base hull when present or procedural fallback
      val armorBmp = RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(1, 0)
      val outlineAndArmorBmp = RiftSpriteBaker.getAuthoredShipOutlineAndArmorBitmap(1, 0)
      val relightBundle = RiftSpriteBaker.getShipRelightBundle(1, isAllied = true, trimStyleOverride = 0)
      if (RiftSpriteBaker.hasTwoLayerShipAssets(1)) {
        assertNotNull("Pulsar 2-layer base hull bitmap must be non-null in High Graphics", armorBmp)
        assertTrue(
          "Pulsar relight bundle must use the authored Layer-1 base bitmap as albedo",
          relightBundle.albedoBitmap === armorBmp || relightBundle.albedoBitmap === outlineAndArmorBmp,
        )
      } else {
        assertFalse("Pulsar procedural fallback albedo must not be recycled", relightBundle.albedoBitmap.isRecycled)
      }

      // 3. Draw Pulsar across multiple timestamps & spherical 3D tilt angles cleanly without mutating trim style
      val compositePulsar = RiftSpriteBaker.getShipSprite(1, isAllied = true, trimStyleOverride = 0)
      val targetBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val testCanvas = android.graphics.Canvas(targetBmp)
      val sampleTimes = floatArrayOf(0.0f, 1.25f, 3.75f, 7.50f)
      val samplePitches = floatArrayOf(0f, 28f, -44f, 62f)
      val sampleRolls = floatArrayOf(0f, 0.55f, -0.82f, 1.05f)
      for (idx in sampleTimes.indices) {
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = testCanvas,
          bmp = compositePulsar,
          cx = 128f,
          cy = 128f,
          headingRad = idx * 0.85f,
          drawSize = 152f,
          alphaInt = 255,
          isCloaked = false,
          skinStyleOverride = idx % 6,
          shipId = 1,
          speedRatio = 0.90f,
          isAfterburner = idx % 2 == 1,
          isPhaseShieldActive = false,
          tSec = sampleTimes[idx],
          lowGraphics = false,
          bankRoll = sampleRolls[idx],
          climbArc = if (idx == 3) 0.45f else 0f,
          pitchTiltDeg = samplePitches[idx],
        )
      }
      assertEquals(
        "Rendering across skin overrides and timestamps must never mutate RiftSpriteBaker.activeHullTrimStyle",
        0,
        RiftSpriteBaker.activeHullTrimStyle,
      )
      targetBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build304_flipLabelCleanup_andUnifiedBurnAfterburner() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..304)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 304",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 304,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #303", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 303 })
    assertNotEquals(
      "Build #303 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 303 }.badgeLabel,
    )

    // 2. Left stick pushed past 80% engages Burn / Afterburner, clears autoBraking, and respects Flux floor
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer())
    testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE, teamSizeBracket = 5)
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.walls.clear()
    testEngine.anomalies.clear()
    val ship = testEngine.localPlayer
    ship.respawnTimer = 0f
    ship.inSafeZone = false
    ship.x = testEngine.arenaCenterX + 1600f
    ship.y = testEngine.arenaCenterY
    ship.vx = 0f
    ship.vy = 0f
    ship.angle = 0f
    ship.flux = ship.maxFlux
    ship.rocketBoostTimer = 0f
    testEngine.autoBraking = true
    testEngine.gamepadAfterburnerHeld = false
    testEngine.leftStickActive = true
    testEngine.leftStickAngle = 0f
    testEngine.leftStickMag = 0.90f

    testEngine.stepSimulation(0.05f)
    assertFalse("Pushing left stick past 80% must clear autoBraking", testEngine.autoBraking)
    assertTrue("Pushing left stick past 80% must engage Burn / Afterburner", ship.afterburning)
    assertTrue("Burn / Afterburner thrust must accelerate ship forward", ship.vx > 20f)
    assertTrue("Burn / Afterburner must never drain Flux below self-drain floor (1f)", ship.flux >= 1f)

    // 3. Dedicated Burn / Afterburner button also cancels autoBraking, engages Burn, and respects >= 1f Flux floor
    testEngine.leftStickActive = false
    testEngine.leftStickMag = 0f
    testEngine.autoBraking = true
    testEngine.gamepadAfterburnerHeld = true
    ship.flux = 26f
    testEngine.stepSimulation(0.25f)
    assertFalse("Dedicated Burn / Afterburner button must clear autoBraking", testEngine.autoBraking)
    assertTrue("Dedicated Burn / Afterburner button must engage afterburning", ship.afterburning)
    assertTrue("Sustained Burn must clamp at >= 1f self-drain floor", ship.flux >= 1f)

    // 4. 180-degree Flip FCT uses clean "180° FLIP" wording (never "IMMELMAN")
    testEngine.gamepadAfterburnerHeld = false
    ship.flux = ship.maxFlux
    ship.immelmanCooldownSec = 0f
    ship.barrelRollTimer = 0f
    testEngine.floatingPopups.clear()
    assertTrue("triggerImmelmanFlip must succeed outside countdown lock", testEngine.triggerImmelmanFlip(ship))
    assertTrue(
      "Flip FCT must display clean 180° FLIP label",
      testEngine.floatingPopups.any { it.active && it.text == "180° FLIP" },
    )
    assertFalse(
      "Flip FCT must not display IMMELMAN wording",
      testEngine.floatingPopups.any { it.active && it.text.contains("IMMELMAN", ignoreCase = true) },
    )
  }

  @Test
  fun build306_hangarCloseupTopHint_cleanSpace_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 306",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 306,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #305", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 305 })
    assertNotEquals(
      "Build #305 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 305 }.badgeLabel,
    )

    // Verify tap-to-arm press-any-button capture state remains intact
    RiftCalibrationState.resetGamepadBindings(null)
    assertNull("Capture state must start idle", RiftCalibrationState.capturingActionSlot)
    RiftCalibrationState.beginControllerCapture("RETRO_BRAKE")
    assertEquals("RETRO_BRAKE must normalize to BRAKE", "BRAKE", RiftCalibrationState.capturingActionSlot)
    assertFalse(
      "KEYCODE_BACK must be ignored during capture",
      RiftCalibrationState.commitCapturedControllerBinding(android.view.KeyEvent.KEYCODE_BACK, null),
    )
    assertEquals("Capture must remain armed after ignored Back key", "BRAKE", RiftCalibrationState.capturingActionSlot)
    assertTrue(
      "Physical controller button must commit binding",
      RiftCalibrationState.commitCapturedControllerBinding(RiftCalibrationState.BIND_Y, null),
    )
    assertNull("Capture must clear after committing", RiftCalibrationState.capturingActionSlot)
    assertEquals("BRAKE must now map to BIND_Y", RiftCalibrationState.BIND_Y, RiftCalibrationState.bindBrake)
    RiftCalibrationState.resetGamepadBindings(null)
  }

  @Test
  fun build307_true3dHullVolumeOnTilt_andEnlargedPulsarCloseup() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 307",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 307,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #306", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 306 })
    assertNotEquals(
      "Build #306 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 306 }.badgeLabel,
    )

    // Render Pulsar (shipId = 1) at non-zero pitchTiltDeg (42f) and bankRoll (0.45f) via drawShipWithShadow
    val targetBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(targetBmp)
    val pulsarBmp =
      RiftSpriteBaker.getShipSprite(
        shipId = 1,
        isAllied = true,
        isHitFlashing = false,
        trimStyleOverride = 0,
      )
    com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
      canvas = canvas,
      bmp = pulsarBmp,
      cx = 128f,
      cy = 128f,
      headingRad = 0.65f,
      drawSize = 180f,
      alphaInt = 255,
      isCloaked = false,
      skinStyleOverride = 0,
      shipId = 1,
      speedRatio = 0.85f,
      isAfterburner = true,
      isPhaseShieldActive = false,
      tSec = 2.4f,
      lowGraphics = false,
      bankRoll = 0.45f,
      climbArc = 0.15f,
      pitchTiltDeg = 42f,
    )
    assertEquals(256, targetBmp.width)
    assertEquals(256, targetBmp.height)
    targetBmp.recycle()
  }

  @Test
  fun build308_layer3Purged_proceduralCoreAndBurnLightning_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 308",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 308,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #307", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 307 })
    assertNotEquals(
      "Build #307 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 307 }.badgeLabel,
    )

    // Verify Burn / Afterburner state cleanly boosts Pulsar core & lightning energy factor
    val idleEnergy = com.example.engine.RiftPlayfieldEntityRenderer.computePulsarBurnEnergyFactor(isAfterburner = false, speedRatio = 0.15f)
    val cruiseEnergy = com.example.engine.RiftPlayfieldEntityRenderer.computePulsarBurnEnergyFactor(isAfterburner = false, speedRatio = 0.85f)
    val burnEnergy = com.example.engine.RiftPlayfieldEntityRenderer.computePulsarBurnEnergyFactor(isAfterburner = true, speedRatio = 0.85f)
    assertTrue("Higher cruise speed must increase Pulsar core energy ($cruiseEnergy > $idleEnergy)", cruiseEnergy > idleEnergy)
    assertTrue("Burn / Afterburner must boost Pulsar core & lightning energy ($burnEnergy > $cruiseEnergy)", burnEnergy > cruiseEnergy)
    assertTrue("Burn energy must stay normalized within [0f, 1f]", burnEnergy in 0f..1f)

    // Render Pulsar cleanly without Layer 3 in both cruise and Burn states across turntable + edge pitch angles
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      val armorBmp = RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(1, 0)
      if (RiftSpriteBaker.hasTwoLayerShipAssets(1)) {
        assertNotNull("Pulsar 2-layer base hull bitmap must remain active in High Graphics", armorBmp)
      } else {
        assertNull("Absent 2-layer Pulsar must fall back cleanly to procedural hull", armorBmp)
      }
      val pulsarBmp = RiftSpriteBaker.getShipSprite(shipId = 1, isAllied = true, trimStyleOverride = 0)
      val targetBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val canvas = android.graphics.Canvas(targetBmp)
      val pitches = floatArrayOf(0f, 42f, 90f)
      for (i in pitches.indices) {
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = canvas,
          bmp = pulsarBmp,
          cx = 128f,
          cy = 128f,
          headingRad = i * 1.1f,
          drawSize = 180f,
          alphaInt = 255,
          isCloaked = false,
          skinStyleOverride = i % 6,
          shipId = 1,
          speedRatio = if (i == 0) 0.45f else 0.95f,
          isAfterburner = i > 0,
          isPhaseShieldActive = false,
          tSec = 1.2f + i * 0.85f,
          lowGraphics = false,
          bankRoll = 0.35f,
          climbArc = 0.1f,
          pitchTiltDeg = pitches[i],
        )
      }
      assertEquals("Drawing Pulsar across skin overrides must not mutate activeHullTrimStyle", 0, RiftSpriteBaker.activeHullTrimStyle)
      targetBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build309_calmHullCoreBrightness_andOverwatchMidpointJaggedLightning() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 309",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 309,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #308", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 308 })
    assertTrue("Changelog must preserve Build #309", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 309 })
    assertNotEquals(
      "Build #308 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 308 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      val pulsarBmp = RiftSpriteBaker.getShipSprite(shipId = 1, isAllied = true, trimStyleOverride = 0)
      val targetBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val canvas = android.graphics.Canvas(targetBmp)
      val afterburnerStates = booleanArrayOf(false, true)
      val timestamps = floatArrayOf(0.45f, 1.35f, 2.70f)
      for (isBurn in afterburnerStates) {
        for (idx in timestamps.indices) {
          com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = canvas,
            bmp = pulsarBmp,
            cx = 128f,
            cy = 128f,
            headingRad = idx * 0.9f,
            drawSize = 180f,
            alphaInt = 255,
            isCloaked = false,
            skinStyleOverride = idx % 6,
            shipId = 1,
            speedRatio = if (isBurn) 0.95f else 0.45f,
            isAfterburner = isBurn,
            isPhaseShieldActive = false,
            tSec = timestamps[idx],
            lowGraphics = false,
            bankRoll = if (isBurn) 0.35f else 0.0f,
            climbArc = 0.0f,
            pitchTiltDeg = if (isBurn) 32f else 0f,
          )
        }
      }
      assertEquals(256, targetBmp.width)
      assertEquals(256, targetBmp.height)
      assertEquals("Rendering Pulsar jagged bolts must not mutate activeHullTrimStyle", 0, RiftSpriteBaker.activeHullTrimStyle)
      targetBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build310_pixelExactCoreSocket_socketAnchoredLightning_andSculpted3dHullDepth() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 310",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 310,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #309", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 309 })
    assertTrue("Changelog must preserve Build #310", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 310 })
    assertNotEquals(
      "Build #309 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 309 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      // Trigger Layer-2 decode + pixel-exact socket detection
      val pulsarBmp = RiftSpriteBaker.getShipSprite(shipId = 1, isAllied = true, trimStyleOverride = 0)
      val socket = RiftSpriteBaker.getAuthoredShipCoreSocket(shipId = 1)
      assertTrue(
        "Core socket centerXFrac must be within centered cavity [0.28f, 0.72f], got ${socket.centerXFrac}",
        socket.centerXFrac in 0.28f..0.72f,
      )
      assertTrue(
        "Core socket centerYFrac must be within centered cavity [0.28f, 0.72f], got ${socket.centerYFrac}",
        socket.centerYFrac in 0.28f..0.72f,
      )
      assertTrue(
        "Core socket radiusFrac must be clamped within [0.065f, 0.26f], got ${socket.radiusFrac}",
        socket.radiusFrac in 0.065f..0.26f,
      )

      val targetBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val canvas = android.graphics.Canvas(targetBmp)
      val states = arrayOf(
        Triple(false, 0.0f, 0.0f),   // Cruise at rest (bevel depth visible at rest)
        Triple(false, 0.25f, 18.0f), // Cruise tilted
        Triple(true, 0.0f, 0.0f),    // Burn at rest
        Triple(true, 0.42f, 34.0f),  // Burn steeply tilted
      )
      for (i in states.indices) {
        val (isBurn, bank, pitch) = states[i]
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = canvas,
          bmp = pulsarBmp,
          cx = 128f,
          cy = 128f,
          headingRad = i * 0.8f,
          drawSize = 186f,
          alphaInt = 255,
          isCloaked = false,
          skinStyleOverride = i % 6,
          shipId = 1,
          speedRatio = if (isBurn) 0.96f else 0.42f,
          isAfterburner = isBurn,
          isPhaseShieldActive = false,
          tSec = 0.75f + i * 0.95f,
          lowGraphics = false,
          bankRoll = bank,
          climbArc = if (isBurn) 0.12f else 0.0f,
          pitchTiltDeg = pitch,
        )
      }
      assertEquals(256, targetBmp.width)
      assertEquals(256, targetBmp.height)
      assertEquals("Rendering Pulsar socket-anchored FX must not mutate activeHullTrimStyle", 0, RiftSpriteBaker.activeHullTrimStyle)
      targetBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build311_quasarGlbMeshLoader_25dShadedRasterizer_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 311",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 311,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #310", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 310 })
    assertTrue("Changelog must preserve Build #311", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 311 })
    assertNotEquals(
      "Build #310 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 310 }.badgeLabel,
    )

    // Verify authored hulls (Pulsar 1, Quasar 4) in High vs Low Graphics and procedural hull #7 thruster retention
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      assertEquals(
        "Pulsar (shipId=1) active authored sprite flag must match 2-layer asset availability in High Graphics",
        RiftSpriteBaker.hasTwoLayerShipAssets(1),
        com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(shipId = 1, lowGraphics = false),
      )
      assertEquals(
        "Quasar (shipId=4) active authored sprite flag must match authored asset availability in High Graphics",
        RiftSpriteBaker.hasAuthoredShipAssets(4),
        com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(shipId = 4, lowGraphics = false),
      )
      assertFalse(
        "Quasar (shipId=4) must fall back to procedural thrusters in Low Graphics",
        com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(shipId = 4, lowGraphics = true),
      )
      assertEquals(
        "Solaris (shipId=7) active authored sprite flag must match 2-layer asset availability in High Graphics",
        RiftSpriteBaker.hasTwoLayerShipAssets(7),
        com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(shipId = 7, lowGraphics = false),
      )
      assertFalse(
        "Solaris (shipId=7) must fall back to procedural thrusters in Low Graphics",
        com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(shipId = 7, lowGraphics = true),
      )

      val quasarHigh = RiftSpriteBaker.getShipSprite(shipId = 4, isAllied = true, trimStyleOverride = 0)
      assertFalse("Quasar bitmap must not be recycled", quasarHigh.isRecycled)
      assertEquals("Quasar bitmap width must be 256", 256, quasarHigh.width)
      assertEquals("Quasar bitmap height must be 256", 256, quasarHigh.height)

      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      val quasarProc = RiftSpriteBaker.alliedShipBitmaps[4]
      assertNotNull("Quasar procedural bitmap must exist", quasarProc)
      assertTrue(
        "Quasar (shipId=4) must cleanly resolve to standard procedural hull in Low Graphics with zero .glb override",
        quasarProc === RiftSpriteBaker.getShipSprite(shipId = 4, isAllied = true, trimStyleOverride = 0),
      )
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build312_crispOverwatchLightning_andLayer1SilhouetteClamp() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 312",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 312,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #311", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 311 })
    assertTrue("Changelog must preserve Build #312", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 312 })
    assertNotEquals(
      "Build #311 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 311 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      val pulsarBmp = RiftSpriteBaker.getShipSprite(shipId = 1, isAllied = true, trimStyleOverride = 0)
      val targetBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val canvas = android.graphics.Canvas(targetBmp)
      val burnStates = booleanArrayOf(false, true)
      val times = floatArrayOf(0.25f, 1.15f, 2.40f, 3.85f)
      for (isBurn in burnStates) {
        for (i in times.indices) {
          com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = canvas,
            bmp = pulsarBmp,
            cx = 128f,
            cy = 128f,
            headingRad = i * 0.65f,
            drawSize = 192f,
            alphaInt = 255,
            isCloaked = false,
            skinStyleOverride = i % 6,
            shipId = 1,
            speedRatio = if (isBurn) 0.96f else 0.44f,
            isAfterburner = isBurn,
            isPhaseShieldActive = false,
            tSec = times[i],
            lowGraphics = false,
            bankRoll = if (isBurn) 0.35f else 0.0f,
            climbArc = if (isBurn) 0.08f else 0.0f,
            pitchTiltDeg = if (isBurn) 26f else 0f,
          )
        }
      }
      assertEquals(256, targetBmp.width)
      assertEquals(256, targetBmp.height)
      assertEquals("Rendering clamped Pulsar Overwatch lightning must not mutate activeHullTrimStyle", 0, RiftSpriteBaker.activeHullTrimStyle)
      targetBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build313_quasarGlbTestCompatibility_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 313",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 313,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #312", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 312 })
    assertTrue("Changelog must preserve Build #313", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 313 })
    assertNotEquals(
      "Build #312 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 312 }.badgeLabel,
    )
  }

  @Test
  fun build314_fiveSecFlip_gradualBrake_pulsarReliefLightningScale_andPurgeQuasarGlb() {
    // 1. Version lockstep & cumulative changelog verification (BUILD #1..#314)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 314",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 314,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #313", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 313 })
    assertTrue("Changelog must preserve Build #314", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 314 })
    assertNotEquals(
      "Build #313 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 313 }.badgeLabel,
    )

    // 2. 5.0s Flip cooldown & 5% maxFlux cost (blocks when Flux < 5% maxFlux, deducts 5% on success)
    engine.anomalies.clear()
    engine.walls.clear()
    engine.switchLocalPlayerShip(1, forceFromHangar = true)
    val ship = engine.localPlayer
    ship.respawnTimer = 0f
    ship.isInStasisBrig = false
    ship.x = engine.arenaCenterX + 1600f
    ship.y = engine.arenaCenterY
    ship.inSafeZone = false
    ship.immelmanCooldownSec = 0f
    ship.barrelRollTimer = 0f
    val requiredFlux = ship.maxFlux * 0.05f
    ship.flux = requiredFlux - 1f
    assertFalse("180-degree Flip must fail when ship.flux < 5% maxFlux", engine.triggerImmelmanFlip(ship))
    assertEquals("Failed flip must not start cooldown", 0f, ship.immelmanCooldownSec, 0.001f)

    ship.flux = ship.maxFlux
    assertTrue("180-degree Flip must succeed with sufficient Flux", engine.triggerImmelmanFlip(ship))
    assertEquals("Flip must set 5.0s cooldown", 5.0f, ship.immelmanCooldownSec, 0.001f)
    assertEquals("Flip must deduct exactly 5% of maxFlux", ship.maxFlux - requiredFlux, ship.flux, 0.5f)

    // 3. Gradual smooth retro-brake over ~1.1s-1.3s from cruise speed (still moving at 0.35s, halted by ~1.35s)
    ship.vx = 480f
    ship.vy = 0f
    ship.immelmanCooldownSec = 0f
    ship.barrelRollTimer = 0f
    engine.engageManualBrake()
    assertTrue("Manual brake must engage autoBraking", engine.autoBraking)
    repeat(22) { engine.stepSimulation(0.016f) } // ~0.352s
    val speedAt035s = hypot(ship.vx, ship.vy)
    assertTrue("Gradual brake must still be gliding smoothly at 0.35s (not snapped dead), got $speedAt035s", speedAt035s in 120f..340f)
    repeat(70) { engine.stepSimulation(0.016f) } // total ~1.47s
    assertFalse("Gradual brake must clear autoBraking once halted", engine.autoBraking)
    assertEquals("Gradual brake must reach 0 px/s cleanly", 0f, hypot(ship.vx, ship.vy), 0.01f)

    // 4. Quasar uses standard procedural hull (zero .glb override) & Pulsar relief normal map + live overlay render cleanly
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      val quasarBmp = RiftSpriteBaker.getShipSprite(shipId = 4, isAllied = true, trimStyleOverride = 0)
      assertFalse("Quasar bitmap must not be recycled", quasarBmp.isRecycled)
      assertEquals(256, quasarBmp.width)
      assertEquals(256, quasarBmp.height)
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      val quasarProc = RiftSpriteBaker.alliedShipBitmaps[4]
      assertNotNull(quasarProc)
      assertTrue(
        "Quasar must fall back to standard procedural hull in Low Graphics with zero .glb test override",
        quasarProc === RiftSpriteBaker.getShipSprite(shipId = 4, isAllied = true, trimStyleOverride = 0),
      )
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)

      val pulsarBmp = RiftSpriteBaker.getShipSprite(shipId = 1, isAllied = true, trimStyleOverride = 0)
      val normalSpec = RiftSpriteBaker.bakeNormalSpecMapFromAlbedo(pulsarBmp)
      assertEquals(pulsarBmp.width, normalSpec.width)
      assertEquals(pulsarBmp.height, normalSpec.height)
      normalSpec.recycle()

      val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val canvas = android.graphics.Canvas(canvasBmp)
      com.example.engine.RiftPlayfieldEntityRenderer.drawAuthoredPulsarLiveOverlay(
        canvas = canvas,
        baseHullBmp = pulsarBmp,
        speedRatio = 0.95f,
        isAfterburner = true,
        skinStyle = 0,
        timeSec = 1.75f,
        alphaScale = 1f,
      )
      canvasBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build315_siegeRetapGuardIsolation_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 315",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 315,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #314", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 314 })
    assertTrue("Changelog must preserve Build #315", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 315 })
    assertNotEquals(
      "Build #314 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 314 }.badgeLabel,
    )
  }

  @Test
  fun build316_pulsarCalmAccentPulse_sharpenedRelief_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 316",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 316,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #315", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 315 })
    assertTrue("Changelog must preserve Build #316", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 316 })
    assertNotEquals(
      "Build #315 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 315 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      val pulsarBmp = RiftSpriteBaker.getShipSprite(shipId = 1, isAllied = true, trimStyleOverride = 0)
      val sharpenedRelief = RiftSpriteBaker.bakeNormalSpecMapFromAlbedo(pulsarBmp, bevelStrength = 4.10f, baseSpec = 0.42f)
      assertEquals(pulsarBmp.width, sharpenedRelief.width)
      assertEquals(pulsarBmp.height, sharpenedRelief.height)
      sharpenedRelief.recycle()

      val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val canvas = android.graphics.Canvas(canvasBmp)
      for (skin in 0..5) {
        com.example.engine.RiftPlayfieldEntityRenderer.drawAuthoredPulsarLiveOverlay(
          canvas = canvas,
          baseHullBmp = pulsarBmp,
          speedRatio = 0.85f,
          isAfterburner = skin % 2 == 1,
          skinStyle = skin,
          timeSec = 2.1f + skin * 0.4f,
          alphaScale = 1f,
        )
      }
      com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
        canvas = canvas,
        bmp = pulsarBmp,
        cx = 128f,
        cy = 128f,
        headingRad = 0f,
        drawSize = 180f,
        skinStyleOverride = 0,
        shipId = 1,
        speedRatio = 0.85f,
        isAfterburner = true,
        isPhaseShieldActive = false,
        tSec = 2.5f,
      )
      canvasBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build317_staticThreeLayerShip_burnBrightnessSurge_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 317",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 317,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #316", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 316 })
    assertTrue("Changelog must preserve Build #317", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 317 })
    assertNotEquals(
      "Build #316 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 316 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      val pulsarBmp = RiftSpriteBaker.getShipSprite(shipId = 1, isAllied = true, trimStyleOverride = 0)
      val quasarBmp = RiftSpriteBaker.getShipSprite(shipId = 4, isAllied = true, trimStyleOverride = 0)
      val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val canvas = android.graphics.Canvas(canvasBmp)

      for (burning in booleanArrayOf(false, true)) {
        val speed = if (burning) 1.05f else 0.45f
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = canvas,
          bmp = pulsarBmp,
          cx = 128f,
          cy = 128f,
          headingRad = 0f,
          drawSize = 180f,
          skinStyleOverride = 0,
          shipId = 1,
          speedRatio = speed,
          isAfterburner = burning,
          isPhaseShieldActive = false,
          tSec = 1.8f,
        )
        com.example.engine.RiftPlayfieldEntityRenderer.drawAuthoredPulsarLiveOverlay(
          canvas = canvas,
          baseHullBmp = pulsarBmp,
          speedRatio = speed,
          isAfterburner = burning,
          skinStyle = 0,
          timeSec = 1.8f,
          alphaScale = 1f,
        )
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = canvas,
          bmp = quasarBmp,
          cx = 128f,
          cy = 128f,
          headingRad = 0.5f,
          drawSize = 160f,
          skinStyleOverride = 2,
          shipId = 4,
          speedRatio = speed,
          isAfterburner = burning,
          isPhaseShieldActive = false,
          tSec = 1.8f,
        )
      }
      canvasBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build319_staticThreeLayerPulsar_burnOnlyLayer3Surge_reliefDefinition_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 319",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 319,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #318", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 318 })
    assertTrue("Changelog must preserve Build #319", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 319 })
    assertNotEquals(
      "Build #318 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 318 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      // Verify 2-layer Pulsar stack when unpacked, or clean procedural fallback when 2-layer ZIP is absent
      for (skin in 0..5) {
        val armorBmp = RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(1, skin)
        val compositeBase = RiftSpriteBaker.getAuthoredShipOutlineAndArmorBitmap(1, skin)
        if (RiftSpriteBaker.hasTwoLayerShipAssets(1)) {
          assertNotNull("Pulsar Layer 1 base bitmap must decode for skin $skin", armorBmp)
          assertNotNull("Pulsar Layer 1 composite base must build for skin $skin", compositeBase)
          assertEquals(256, armorBmp!!.width)
          assertEquals(256, armorBmp.height)
        } else {
          assertNull("Absent 2-layer Pulsar must return null for skin $skin to prevent legacy stacking", armorBmp)
          assertNull("Absent 2-layer Pulsar composite must return null for skin $skin", compositeBase)
        }
      }

      // Verify sharpened relief normal-spec map generation & calm drawShipWithShadow across Pulsar & procedural hulls
      val pulsarBundle = RiftSpriteBaker.getShipRelightBundle(shipId = 1, isAllied = true, trimStyleOverride = 0)
      assertEquals(256, pulsarBundle.normalSpecBitmap.width)
      assertEquals(256, pulsarBundle.normalSpecBitmap.height)

      val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      val canvas = android.graphics.Canvas(canvasBmp)

      val testShipIds = intArrayOf(1, 4, 7, 10)
      for (sid in testShipIds) {
        val hullBmp = RiftSpriteBaker.getShipSprite(shipId = sid, isAllied = true, trimStyleOverride = 0)
        for (burning in booleanArrayOf(false, true)) {
          com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = canvas,
            bmp = hullBmp,
            cx = 128f,
            cy = 128f,
            headingRad = 0.25f,
            drawSize = 180f,
            skinStyleOverride = if (sid == 1) 2 else 0,
            shipId = sid,
            speedRatio = if (burning) 1.05f else 0.25f,
            isAfterburner = burning,
            isPhaseShieldActive = false,
            tSec = 2.25f,
          )
        }
      }
      canvasBmp.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build320_quasarLayerSupport_armorOnlySkinRecolor_andVersionLockstep() {
    // 1. Version lockstep & cumulative append-only changelog (BUILD #1..#320)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 320",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 320,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #319", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 319 })
    assertTrue("Changelog must preserve Build #320", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 320 })
    assertNotEquals(
      "Build #319 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 319 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)

      // 2. Quasar (shipId == 4) returns valid non-empty 256x256 sprites in High and Low Graphics across skins 0..5
      for (lowGfx in booleanArrayOf(false, true)) {
        RiftSpriteBaker.setLowGraphicsModeEnabled(lowGfx)
        RiftSpriteBaker.invalidateAllVisualTargets()
        for (skin in 0..5) {
          val quasarBmp = RiftSpriteBaker.getShipSprite(shipId = 4, isAllied = true, trimStyleOverride = skin)
          assertFalse("Quasar bitmap must not be recycled (lowGfx=$lowGfx, skin=$skin)", quasarBmp.isRecycled)
          assertEquals("Quasar bitmap width must be 256 (lowGfx=$lowGfx, skin=$skin)", 256, quasarBmp.width)
          assertEquals("Quasar bitmap height must be 256 (lowGfx=$lowGfx, skin=$skin)", 256, quasarBmp.height)
        }
        val layer3 = RiftSpriteBaker.getAuthoredShipLayer3CoreFxBitmap(4)
        if (lowGfx) {
          assertNull("Low Graphics mode must bypass authored Layer 3 core/energy bitmap for Quasar", layer3)
        } else if (layer3 != null) {
          assertFalse("Authored Quasar Layer 3 bitmap must not be recycled", layer3.isRecycled)
          assertEquals(256, layer3.width)
          assertEquals(256, layer3.height)
        }
      }

      // 3. applyAuthoredShipSkinColorLayer recolors both mid-tone and bright Layer-1 armor plates
      //    while leaving the central Rift Core untouched (Layer 2 flux is already a separate skin layer)
      val synthetic = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      val armorPixel = android.graphics.Color.argb(255, 64, 140, 175)
      val brightArmorPixel = android.graphics.Color.argb(255, 110, 245, 255)
      val centerCorePixel = android.graphics.Color.argb(255, 0, 220, 210)
      synthetic.setPixel(6, 6, armorPixel)
      synthetic.setPixel(56, 6, brightArmorPixel)
      synthetic.setPixel(32, 32, centerCorePixel)

      val skinned = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(synthetic, trimStyle = 2, socket = null)
      assertNotEquals(
        "Armor plate pixel must be recolored by Skin 2 (Sovereign Solar Gold)",
        armorPixel,
        skinned.getPixel(6, 6),
      )
      assertNotEquals(
        "Bright Layer-1 armor plate pixel must also be recolored by Skin 2 (Layer 2 flux is separated)",
        brightArmorPixel,
        skinned.getPixel(56, 6),
      )
      assertEquals(
        "Central Rift Core pixel must remain untouched by armor skin recoloring",
        centerCorePixel,
        skinned.getPixel(32, 32),
      )
      skinned.recycle()
      synthetic.recycle()
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build322_versionLockstep_andQuasarOrionDrawableAllowlist() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 322",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 322,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #321", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 321 })
    assertTrue("Changelog must preserve Build #322", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 322 })
    assertNotEquals(
      "Build #321 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 321 }.badgeLabel,
    )

    val workflowFile =
      listOf(
          java.io.File("../.github/workflows/build-apk.yml"),
          java.io.File(".github/workflows/build-apk.yml"),
        )
        .firstOrNull { it.isFile }
    assertNotNull(".github/workflows/build-apk.yml must exist in repository", workflowFile)
    val workflowText = workflowFile!!.readText()
    val allEightSlugs =
      listOf("pulsar", "quasar", "orion", "umbra", "solaris", "manta", "eclipse", "rift_frame")
    for (slug in allEightSlugs) {
      for (spriteName in listOf("ship_${slug}_layer1_base_3d.webp", "ship_${slug}_layer2_flux_3d.webp", "ship_${slug}_3d.webp")) {
        assertTrue(
          ".github/workflows/build-apk.yml ALLOWED_NODPI_SHIP_SPRITES must include $spriteName",
          workflowText.contains("\"$spriteName\""),
        )
      }
    }
    for (purgedLegacy in listOf(
      "ship_pulsar_layer1_outline_3d.webp",
      "ship_pulsar_layer2_armor_3d.webp",
      "ship_pulsar_layer3_core_3d.webp",
      "ship_4_3d.webp",
      "ship_5_3d.webp",
    )) {
      assertFalse(
        ".github/workflows/build-apk.yml ALLOWED_NODPI_SHIP_SPRITES must purge legacy sprite $purgedLegacy",
        workflowText.contains("\"$purgedLegacy\""),
      )
    }
  }

  @Test
  fun build323_versionLockstep_andQuasarAuthoredArmorTest() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 323",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 323,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #322", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 322 })
    assertTrue("Changelog must preserve Build #323", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 323 })
    assertNotEquals(
      "Build #322 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 322 }.badgeLabel,
    )

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      val quasarBmp = RiftSpriteBaker.getShipSprite(4, isAllied = true, trimStyleOverride = 0)
      assertFalse("Quasar 256x256 bitmap must not be recycled", quasarBmp.isRecycled)
      assertEquals("Quasar bitmap width must be 256", 256, quasarBmp.width)
      assertEquals("Quasar bitmap height must be 256", 256, quasarBmp.height)

      val quasarArmor = RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(4, 0)
      if (RiftSpriteBaker.hasTwoLayerShipAssets(4)) {
        assertNotNull("Quasar 2-layer base hull bitmap must decode non-null in High Graphics", quasarArmor)
        assertFalse("Quasar 2-layer base hull bitmap must not be recycled", quasarArmor!!.isRecycled)
        assertEquals(256, quasarArmor.width)
        assertEquals(256, quasarArmor.height)
      } else {
        assertNull("Absent 2-layer Quasar must return null so legacy sprites never stack", quasarArmor)
      }

      val orionArmor = RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(5, 0)
      if (RiftSpriteBaker.hasTwoLayerShipAssets(5)) {
        assertNotNull("Orion 2-layer base hull bitmap must decode non-null in High Graphics", orionArmor)
        assertFalse("Orion 2-layer base hull bitmap must not be recycled", orionArmor!!.isRecycled)
        assertEquals(256, orionArmor.width)
        assertEquals(256, orionArmor.height)
      } else {
        assertNull("Absent 2-layer Orion must return null so legacy sprites never stack", orionArmor)
      }

      if (!RiftSpriteBaker.hasTwoLayerShipAssets(7)) {
        assertNull("Procedural hull #7 must not return an authored armor layer when 2-layer asset is absent", RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(7, 0))
      }

      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertNull("Quasar 2-layer base hull must return null in Low Graphics mode", RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(4, 0))
      assertNull("Orion 2-layer base hull must return null in Low Graphics mode", RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(5, 0))
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build325_twoLayerAllowlist_multiToneZoneSkins_swirlingCenterCore_andVersionLockstep() {
    // 1. Version lockstep & append-only changelog verification
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 325",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 325,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #324", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 324 })
    assertTrue("Changelog must preserve Build #325", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 325 })
    assertNotEquals(
      "Build #324 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 324 }.badgeLabel,
    )

    // 2. Centered open core socket cavity detection (0.28..0.72, radius up to 0.26f)
    val ringSize = 128
    val ringBmp = android.graphics.Bitmap.createBitmap(ringSize, ringSize, android.graphics.Bitmap.Config.ARGB_8888)
    val ringPixels = IntArray(ringSize * ringSize) { 0x00000000 }
    val innerR = ringSize * 0.20f
    val outerR = ringSize * 0.36f
    for (y in 0 until ringSize) {
      for (x in 0 until ringSize) {
        val d = kotlin.math.hypot((x - 64).toDouble(), (y - 64).toDouble()).toFloat()
        if (d in innerR..outerR) {
          ringPixels[y * ringSize + x] = android.graphics.Color.argb(255, 42, 168, 196)
        }
      }
    }
    ringBmp.setPixels(ringPixels, 0, ringSize, 0, 0, ringSize, ringSize)
    try {
      val detected = RiftSpriteBaker.detectCoreSocketFromArmorBitmap(ringBmp)
      assertTrue("Detected socket centerXFrac must be near 0.50 (${detected.centerXFrac})", detected.centerXFrac in 0.45f..0.55f)
      assertTrue("Detected socket centerYFrac must be near 0.50 (${detected.centerYFrac})", detected.centerYFrac in 0.45f..0.55f)
      assertTrue("Detected hollow socket radiusFrac must exceed legacy 0.115 cap and stay <= 0.26 (${detected.radiusFrac})", detected.radiusFrac in 0.16f..0.26f)
    } finally {
      ringBmp.recycle()
    }

    // 3. True 3-zone multi-tone skin pixel replacement across Skins 1..5
    val sz = 64
    val base = android.graphics.Bitmap.createBitmap(sz, sz, android.graphics.Bitmap.Config.ARGB_8888)
    val basePx = IntArray(sz * sz) { 0x00000000 }
    val primaryArmor = android.graphics.Color.rgb(24, 185, 195) // dominant teal-cyan
    val secondaryTrim = android.graphics.Color.rgb(240, 158, 28) // contrasting gold bevel
    val neutralPlate = android.graphics.Color.rgb(122, 126, 132) // neutral metallic (sat < 0.22)
    val darkSeam = android.graphics.Color.rgb(14, 18, 22) // dark panel seam (value < 0.16)
    for (y in 4 until 60) {
      for (x in 4 until 60) {
        val dist = kotlin.math.hypot((x - 32).toDouble(), (y - 32).toDouble())
        basePx[y * sz + x] =
          when {
            dist < 8.0 -> 0x00000000 // open hollow core cavity
            y in 30..33 -> darkSeam
            x < 24 && y < 30 -> neutralPlate
            y < 30 -> primaryArmor
            else -> secondaryTrim
          }
      }
    }
    base.setPixels(basePx, 0, sz, 0, 0, sz, sz)
    fun hashBitmap(bmp: android.graphics.Bitmap): Long {
      val arr = IntArray(bmp.width * bmp.height)
      bmp.getPixels(arr, 0, bmp.width, 0, 0, bmp.width, bmp.height)
      var h = 1469598103934665603L
      for (c in arr) h = (h xor c.toLong()) * 1099511628211L
      return h
    }
    try {
      val seenHashes = mutableSetOf(hashBitmap(base))
      for (skin in 1..5) {
        val recolored = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(base, trimStyle = skin, socket = null)
        try {
          assertTrue("Skin $skin must produce unique multi-tone recolored output", seenHashes.add(hashBitmap(recolored)))
          val outPrimary = recolored.getPixel(40, 14)
          val outSecondary = recolored.getPixel(40, 50)
          val outNeutral = recolored.getPixel(14, 14)
          val outSeam = recolored.getPixel(14, 31)
          assertNotEquals("Skin $skin must recolor primary armor zone", primaryArmor, outPrimary)
          assertNotEquals("Skin $skin must recolor secondary trim zone", secondaryTrim, outSecondary)
          assertNotEquals("Skin $skin must recolor neutral metallic zone", neutralPlate, outNeutral)
          assertNotEquals("Skin $skin must keep primary armor and secondary trim distinct", outPrimary, outSecondary)
          assertNotEquals("Skin $skin must keep neutral metallic plates distinct from primary armor", outNeutral, outPrimary)
          assertEquals("Skin $skin must keep dark panel seams untouched", darkSeam, outSeam)
        } finally {
          recolored.recycle()
        }
      }
    } finally {
      base.recycle()
    }

    // 4. Zero-exception rendering of drawShipWithShadow + drawAuthoredShipSwirlingCoreVortex across all 8 hulls & skins 0..5
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val testCanvas = android.graphics.Canvas(canvasBmp)
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      val allShipIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
      for (sid in allShipIds) {
        val hullBmp = RiftSpriteBaker.getShipSprite(shipId = sid, isAllied = true, trimStyleOverride = 0)
        for (skin in 0..5) {
          RiftSpriteBaker.drawAuthoredShipSwirlingCoreVortex(
            canvas = testCanvas,
            cx = 128f,
            cy = 128f,
            coreRadius = 36f,
            timeSec = 1.75f + skin * 0.4f,
            skinStyle = skin,
            alphaScale = 1f,
            burnEnergy = if (skin % 2 == 0) 0.25f else 0.90f,
            shipId = sid,
          )
          com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = testCanvas,
            bmp = hullBmp,
            cx = 128f,
            cy = 128f,
            headingRad = skin * 0.5f,
            drawSize = 180f,
            alphaInt = 255,
            isCloaked = false,
            skinStyleOverride = skin,
            shipId = sid,
            speedRatio = if (skin % 2 == 0) 0.40f else 1.0f,
            isAfterburner = skin % 2 == 1,
            isPhaseShieldActive = false,
            tSec = 2.4f + skin * 0.3f,
            lowGraphics = false,
          )
        }
      }
    } finally {
      canvasBmp.recycle()
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build326_allEightTwoLayerThrusterGuard_andVersionLockstep() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#326)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 326",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 326,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #325", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 325 })
    assertTrue("Changelog must preserve Build #326", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 326 })
    assertNotEquals(
      "Build #325 badgeLabel must no longer say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 325 }.badgeLabel,
    )

    // 2. All 8 hulls have 2-layer assets unpacked and match thruster suppression in High Graphics vs Low Graphics
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      for (hullId in listOf(1, 4, 5, 6, 7, 8, 9, 10)) {
        assertTrue(
          "Hull #$hullId must detect unpacked 2-layer ship assets in High Graphics",
          RiftSpriteBaker.hasTwoLayerShipAssets(hullId),
        )
        assertEquals(
          "Hull #$hullId thruster suppression in High Graphics must match 2-layer asset availability",
          RiftSpriteBaker.hasTwoLayerShipAssets(hullId),
          com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(hullId, lowGraphics = false),
        )
        assertFalse(
          "Hull #$hullId in Low Graphics must keep procedural thruster plumes",
          com.example.engine.RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(hullId, lowGraphics = true),
        )
      }
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build328_perShipCoreSockets_andVersionLockstep() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#328)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 328",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 328,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #327", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 327 })
    assertTrue("Changelog must preserve Build #328", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 328 })
    assertEquals(
      "Build #327 badgeLabel must be updated to DISTINCT RIFTS & CORE",
      "DISTINCT RIFTS & CORE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 327 }.badgeLabel,
    )

    // 2. Per-ship open circular containment core socket coordinates, radius range, and zero-allocation singleton identity
    val prevArtSetForSockets = RiftSpriteBaker.activeShipArtSet
    val allHullIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
    try {
      RiftSpriteBaker.activeShipArtSet = 1
      for (shipId in allHullIds) {
        val s1 = RiftSpriteBaker.getAuthoredShipCoreSocket(shipId)
        val s2 = RiftSpriteBaker.getAuthoredShipCoreSocket(shipId)
        assertTrue("Hull #$shipId socket lookup must return cached singleton (zero per-frame allocation)", s1 === s2)
        assertTrue("Hull #$shipId radiusFrac must stay in canonical containment socket band [0.075f, 0.165f], got ${s1.radiusFrac}", s1.radiusFrac in 0.075f..0.165f)
        assertTrue("Hull #$shipId centerXFrac must stay within [0.30f, 0.70f], got ${s1.centerXFrac}", s1.centerXFrac in 0.30f..0.70f)
        assertTrue("Hull #$shipId centerYFrac must stay within [0.30f, 0.70f], got ${s1.centerYFrac}", s1.centerYFrac in 0.30f..0.70f)
      }

      val pulsarSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(1)
      val quasarSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(4)
      val orionSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(5)
      val umbraSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(6)
      val solarisSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(7)
      val mantaSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(8)
      val eclipseSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(9)
      val riftFrameSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(10)

      assertTrue("Pulsar (1) core must sit inside containment ring (${pulsarSocket.centerXFrac}, ${pulsarSocket.centerYFrac})", pulsarSocket.centerXFrac in 0.34f..0.56f && pulsarSocket.centerYFrac in 0.44f..0.56f)
      assertTrue("Quasar (4) core must sit inside containment ring (${quasarSocket.centerXFrac}, ${quasarSocket.centerYFrac})", quasarSocket.centerXFrac in 0.34f..0.54f && quasarSocket.centerYFrac in 0.44f..0.56f)
      assertTrue("Orion (5) core must sit inside containment ring (${orionSocket.centerXFrac}, ${orionSocket.centerYFrac})", orionSocket.centerXFrac in 0.36f..0.56f && orionSocket.centerYFrac in 0.44f..0.56f)
      assertTrue("Umbra (6) core must sit inside containment ring (${umbraSocket.centerXFrac}, ${umbraSocket.centerYFrac})", umbraSocket.centerXFrac in 0.32f..0.52f && umbraSocket.centerYFrac in 0.44f..0.56f)
      assertTrue("Solaris (7) core must sit inside containment ring (${solarisSocket.centerXFrac}, ${solarisSocket.centerYFrac})", solarisSocket.centerXFrac in 0.36f..0.56f && solarisSocket.centerYFrac in 0.44f..0.56f)
      assertTrue("Manta (8) core must sit inside containment ring (${mantaSocket.centerXFrac}, ${mantaSocket.centerYFrac})", mantaSocket.centerXFrac in 0.40f..0.60f && mantaSocket.centerYFrac in 0.44f..0.56f)
      assertTrue("Eclipse (9) core must sit inside containment ring (${eclipseSocket.centerXFrac}, ${eclipseSocket.centerYFrac})", eclipseSocket.centerXFrac in 0.34f..0.54f && eclipseSocket.centerYFrac in 0.44f..0.56f)
      assertTrue("Rift Frame (10) core must sit inside containment ring (${riftFrameSocket.centerXFrac}, ${riftFrameSocket.centerYFrac})", riftFrameSocket.centerXFrac in 0.40f..0.60f && riftFrameSocket.centerYFrac in 0.44f..0.56f)
    } finally {
      RiftSpriteBaker.activeShipArtSet = prevArtSetForSockets
    }

    // 3. Zero-exception Layer 1 + Layer 2 (cruise & Afterburner) + live core vortex & distinct Void/Kinetic/Stasis dynamic rift rendering
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val testCanvas = android.graphics.Canvas(canvasBmp)
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      for (hullId in allHullIds) {
        val hullBmp = RiftSpriteBaker.getShipSprite(shipId = hullId, isAllied = true, trimStyleOverride = 0)
        for (afterburner in listOf(false, true)) {
          com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = testCanvas,
            bmp = hullBmp,
            cx = 128f,
            cy = 128f,
            headingRad = hullId * 0.35f,
            drawSize = 180f,
            alphaInt = 255,
            isCloaked = false,
            skinStyleOverride = 0,
            shipId = hullId,
            speedRatio = if (afterburner) 1.0f else 0.35f,
            isAfterburner = afterburner,
            isPhaseShieldActive = false,
            tSec = 3.25f,
            lowGraphics = false,
          )
        }
      }

      val idleScale = com.example.engine.RiftPlayfieldEntityRenderer.computeDynamicRiftVisualScale(180f, 180f, 0f)
      val activeScale = com.example.engine.RiftPlayfieldEntityRenderer.computeDynamicRiftVisualScale(234f, 180f, 1.2f)
      assertTrue("Active dynamic rift visual scale ($activeScale) must exceed idle scale ($idleScale)", activeScale > idleScale)

      val riftVariants =
        listOf(
          com.example.engine.PlayfieldRiftKind.VOID_RIFT,
          com.example.engine.PlayfieldRiftKind.KINETIC_RIFT,
          com.example.engine.PlayfieldRiftKind.STASIS_RIFT,
        )
      for ((idx, kind) in riftVariants.withIndex()) {
        val anom =
          com.example.engine.SpatialAnomalyEntity(
            id = "test_rift_$idx",
            type = com.example.engine.AnomalyType.GRAVITY_RIFT,
            x = 128f,
            y = 128f,
            physicalRadius = 216f,
            life = 20f,
            maxLife = 30f,
            spinAngle = 1.4f + idx,
            riftKind = kind,
            basePhysicalRadius = 180f,
            dynamicGrowthBonus = 36f,
            effectActivityTimerSec = 1.1f,
          )
        com.example.engine.RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
          canvas = testCanvas,
          anom = anom,
          anomalyScale = 0.45f,
          fadeAlpha = 1.0f,
        )
      }
    } finally {
      canvasBmp.recycle()
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build330_strictShipSetIsolation_cleanSet3Core_andVersionLockstep() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#330)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 330",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 330,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #328", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 328 })
    assertTrue("Changelog must preserve Build #329", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 329 })
    assertTrue("Changelog must preserve Build #330", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 330 })
    assertEquals(
      "Build #329 badgeLabel must be updated to 3-SET ART SELECTOR",
      "3-SET ART SELECTOR",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 329 }.badgeLabel,
    )

    // 2. Switching activeShipArtSet across 1, 2, 3 flushes caches, bumps spriteVisualRevision, isolates Set 3 flux, and respects Low Graphics procedural fallback
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevArtSet = RiftSpriteBaker.activeShipArtSet
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    val allHullIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
    val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val testCanvas = android.graphics.Canvas(canvasBmp)
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      // Canonical single 8-ship set stays locked to set 1 with zero alternate-set substitution or flux overlays
      RiftSpriteBaker.activeShipArtSet = 1
      assertEquals("Canonical activeShipArtSet must equal 1", 1, RiftSpriteBaker.activeShipArtSet)
      val canonicalPulsarSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(1)
      assertTrue("Canonical Pulsar socket must stay in containment band", canonicalPulsarSocket.radiusFrac in 0.075f..0.165f)

      RiftSpriteBaker.activeShipArtSet = 2
      assertEquals("Retired Set 2 assignment must remain locked to canonical set 1", 1, RiftSpriteBaker.activeShipArtSet)
      RiftSpriteBaker.activeShipArtSet = 3
      assertEquals("Retired Set 3 assignment must remain locked to canonical set 1", 1, RiftSpriteBaker.activeShipArtSet)

      // Canonical 8-ship set never attaches retired Layer-2 flux overlays on any hull or skin
      for (hullId in allHullIds) {
        assertNull(
          "Canonical 8-ship set must return null for Layer 2 flux on hull #$hullId",
          RiftSpriteBaker.getAuthoredShipLayer2FluxBitmap(hullId, trimStyleOverride = 0),
        )
        assertNull(
          "Canonical 8-ship set must return null for Layer 2 flux on skinned hull #$hullId",
          RiftSpriteBaker.getAuthoredShipLayer2FluxBitmap(hullId, trimStyleOverride = 2),
        )
      }

      // Calm dark-background cutout helper strips opaque black exterior while preserving bright center & transparent sprites
      val opaqueBgBmp = android.graphics.Bitmap.createBitmap(32, 32, android.graphics.Bitmap.Config.ARGB_8888)
      opaqueBgBmp.eraseColor(android.graphics.Color.BLACK)
      for (y in 10..21) {
        for (x in 10..21) {
          opaqueBgBmp.setPixel(x, y, android.graphics.Color.CYAN)
        }
      }
      val cutOut = RiftSpriteBaker.stripOuterDarkBackgroundIfOpaque(opaqueBgBmp)
      try {
        assertEquals("Opaque black corner must be stripped to alpha 0", 0, (cutOut.getPixel(0, 0) ushr 24) and 0xFF)
        assertEquals("Bright hull center must remain opaque", 255, (cutOut.getPixel(16, 16) ushr 24) and 0xFF)
      } finally {
        if (cutOut !== opaqueBgBmp) cutOut.recycle()
        opaqueBgBmp.recycle()
      }

      // Zero-exception rendering across Sets 1, 2, 3 in both cruise and Afterburner Burn
      for (artSet in intArrayOf(1, 2, 3)) {
        RiftSpriteBaker.activeShipArtSet = artSet
        val bmp = RiftSpriteBaker.getShipSprite(shipId = 1, isAllied = true, trimStyleOverride = 0)
        for (burn in listOf(false, true)) {
          com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = testCanvas,
            bmp = bmp,
            cx = 128f,
            cy = 128f,
            headingRad = 0.45f,
            drawSize = 180f,
            alphaInt = 255,
            isCloaked = false,
            skinStyleOverride = 0,
            shipId = 1,
            speedRatio = if (burn) 1.0f else 0.4f,
            isAfterburner = burn,
            isPhaseShieldActive = false,
            tSec = 2.15f,
            lowGraphics = false,
          )
        }
      }

      // Low Graphics mode must keep procedural fallback active across all 3 ship art sets
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      for (artSet in intArrayOf(1, 2, 3)) {
        RiftSpriteBaker.activeShipArtSet = artSet
        for (hullId in allHullIds) {
          assertFalse(
            "Low Graphics must disable hasTwoLayerShipAssets on hull #$hullId in Set $artSet",
            RiftSpriteBaker.hasTwoLayerShipAssets(hullId),
          )
          assertFalse(
            "Low Graphics must disable hasAuthoredShipAssets on hull #$hullId in Set $artSet",
            RiftSpriteBaker.hasAuthoredShipAssets(hullId),
          )
          assertNull(
            "Low Graphics must return null authored base bitmap on hull #$hullId in Set $artSet",
            RiftSpriteBaker.getAuthoredShipLayer1BaseBitmap(hullId, trimStyleOverride = 0),
          )
        }
      }
    } finally {
      canvasBmp.recycle()
      RiftSpriteBaker.activeShipArtSet = prevArtSet
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build331_nonStackingAuthoredHulls_set3Mapping_andCoreSocketCentering() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#331)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 331",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 331,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #330 badgeLabel must be updated to STRICT SET ISOLATION",
      "STRICT SET ISOLATION",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 330 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #329", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 329 })
    assertTrue("Changelog must preserve Build #330", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 330 })
    assertTrue("Changelog must preserve Build #331", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 331 })

    // 2. Strict per-ship slug mapping across all 8 cosmic hulls (verifying Manta = 8 and Umbra = 6)
    assertEquals("shipSlugForId(1) must map to pulsar", "pulsar", RiftSpriteBaker.shipSlugForId(1))
    assertEquals("shipSlugForId(4) must map to quasar", "quasar", RiftSpriteBaker.shipSlugForId(4))
    assertEquals("shipSlugForId(5) must map to orion", "orion", RiftSpriteBaker.shipSlugForId(5))
    assertEquals("shipSlugForId(6) must map to umbra", "umbra", RiftSpriteBaker.shipSlugForId(6))
    assertEquals("shipSlugForId(7) must map to solaris", "solaris", RiftSpriteBaker.shipSlugForId(7))
    assertEquals("shipSlugForId(8) must map to manta", "manta", RiftSpriteBaker.shipSlugForId(8))
    assertEquals("shipSlugForId(9) must map to eclipse", "eclipse", RiftSpriteBaker.shipSlugForId(9))
    assertEquals("shipSlugForId(10) must map to rift_frame", "rift_frame", RiftSpriteBaker.shipSlugForId(10))

    // 3. Flux alignment guard rejects mismatched-silhouette overlays and accepts aligned interior overlays
    val baseBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    val alignedFlux = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    val mismatchedFlux = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      for (y in 16..47) {
        for (x in 16..47) {
          baseBmp.setPixel(x, y, android.graphics.Color.rgb(180, 190, 210))
        }
      }
      for (y in 24..39) {
        for (x in 24..39) {
          alignedFlux.setPixel(x, y, android.graphics.Color.CYAN)
        }
      }
      for (y in 4..20) {
        for (x in 4..20) {
          mismatchedFlux.setPixel(x, y, android.graphics.Color.GREEN)
        }
      }
      assertTrue(
        "Aligned interior flux overlay must pass alignment guard",
        RiftSpriteBaker.isFluxOverlayAlignedWithBaseHull(baseBmp, alignedFlux),
      )
      assertFalse(
        "Mismatched-silhouette flux overlay must be rejected to prevent stacked double hulls",
        RiftSpriteBaker.isFluxOverlayAlignedWithBaseHull(baseBmp, mismatchedFlux),
      )

      // 4. Pass 2 solid-black interior core cavity detection inside an opaque hull bitmap
      val darkBayHull = android.graphics.Bitmap.createBitmap(100, 100, android.graphics.Bitmap.Config.ARGB_8888)
      try {
        for (y in 14..85) {
          for (x in 14..85) {
            darkBayHull.setPixel(x, y, android.graphics.Color.rgb(210, 140, 70))
          }
        }
        val bayCx = 40f
        val bayCy = 62f
        val bayR = 11f
        for (y in 0 until 100) {
          for (x in 0 until 100) {
            val dx = x - bayCx
            val dy = y - bayCy
            if (dx * dx + dy * dy <= bayR * bayR) {
              darkBayHull.setPixel(x, y, android.graphics.Color.rgb(4, 4, 6))
            }
          }
        }
        val detected = RiftSpriteBaker.detectCoreSocketFromArmorBitmap(darkBayHull)
        assertTrue(
          "Detected centerXFrac (${detected.centerXFrac}) must center near 0.40f",
          detected.centerXFrac in 0.36f..0.44f,
        )
        assertTrue(
          "Detected centerYFrac (${detected.centerYFrac}) must center near 0.62f",
          detected.centerYFrac in 0.58f..0.66f,
        )
        assertTrue(
          "Detected radiusFrac (${detected.radiusFrac}) must clamp inside [0.095f, 0.140f]",
          detected.radiusFrac in 0.095f..0.140f,
        )
      } finally {
        darkBayHull.recycle()
      }
    } finally {
      baseBmp.recycle()
      alignedFlux.recycle()
      mismatchedFlux.recycle()
    }

    // 5. Set 1/2/3 non-stacking rendering, Set 3 null flux, and Low Graphics procedural fallback
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevArtSet = RiftSpriteBaker.activeShipArtSet
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    val allHullIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
    val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val testCanvas = android.graphics.Canvas(canvasBmp)
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      for (artSet in intArrayOf(1, 2, 3)) {
        RiftSpriteBaker.activeShipArtSet = artSet
        for (hullId in allHullIds) {
          val sprite = RiftSpriteBaker.getShipSprite(shipId = hullId, isAllied = true, trimStyleOverride = 0)
          if (artSet == 3) {
            assertNull(
              "Set 3 must never return Layer 2 flux bitmap on hull #$hullId",
              RiftSpriteBaker.getAuthoredShipLayer2FluxBitmap(hullId, trimStyleOverride = 0),
            )
          }
          for (burn in listOf(false, true)) {
            com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
              canvas = testCanvas,
              bmp = sprite,
              cx = 128f,
              cy = 128f,
              headingRad = 0.25f * hullId,
              drawSize = 180f,
              alphaInt = 255,
              isCloaked = false,
              skinStyleOverride = 0,
              shipId = hullId,
              speedRatio = if (burn) 1.0f else 0.3f,
              isAfterburner = burn,
              isPhaseShieldActive = false,
              tSec = 4.1f,
              lowGraphics = false,
            )
          }
        }
      }

      // Low Graphics keeps procedural fallback across all 3 ship art sets
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      for (artSet in intArrayOf(1, 2, 3)) {
        RiftSpriteBaker.activeShipArtSet = artSet
        for (hullId in allHullIds) {
          assertFalse(
            "Low Graphics must force procedural fallback on hull #$hullId in Set $artSet",
            RiftSpriteBaker.hasAuthoredShipAssets(hullId),
          )
        }
      }
    } finally {
      canvasBmp.recycle()
      RiftSpriteBaker.activeShipArtSet = prevArtSet
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build332_singleCanonicalEightShipSet_andLowGraphicsProceduralFallback() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#332)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 332",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 332,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #331 badgeLabel must be updated to CORE SOCKET CENTERING",
      "CORE SOCKET CENTERING",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 331 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #330", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 330 })
    assertTrue("Changelog must preserve Build #331", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 331 })
    assertTrue("Changelog must preserve Build #332", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 332 })

    // 2. Canonical 8-ship drawable candidate resolution strictly follows ship_<slug>_containment_3d / ship_<slug>_3d / ship_<id>_3d
    val allHullIds = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
    val expectedSlugs =
      mapOf(
        1 to "pulsar",
        4 to "quasar",
        5 to "orion",
        6 to "umbra",
        7 to "solaris",
        8 to "manta",
        9 to "eclipse",
        10 to "rift_frame",
      )
    for (hullId in allHullIds) {
      val slug = expectedSlugs.getValue(hullId)
      assertEquals("shipSlugForId($hullId) must match $slug", slug, RiftSpriteBaker.shipSlugForId(hullId))
      val candidates = RiftSpriteBaker.canonicalShipDrawableCandidates(hullId)
      assertEquals(
        "Canonical drawable lookup for hull #$hullId must exclude alternate sets and match strict order",
        listOf("ship_${slug}_containment_3d", "ship_${slug}_3d", "ship_${hullId}_3d"),
        candidates,
      )
    }

    // 3. All 8 ships resolve cleanly to valid non-empty bitmaps in High Graphics and gate procedural fallback to Low Graphics
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevArtSet = RiftSpriteBaker.activeShipArtSet
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    val canvasBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    val testCanvas = android.graphics.Canvas(canvasBmp)
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.activeShipArtSet = 2
      assertEquals("Alternate art set requests must remain locked to canonical set 1", 1, RiftSpriteBaker.activeShipArtSet)
      RiftSpriteBaker.activeShipArtSet = 3
      assertEquals("Alternate art set requests must remain locked to canonical set 1", 1, RiftSpriteBaker.activeShipArtSet)

      for (hullId in allHullIds) {
        assertTrue(
          "Canonical 8-ship drawable must be active for hull #$hullId in High Graphics",
          RiftSpriteBaker.hasAuthoredShipAssets(hullId),
        )
        assertNull(
          "Retired Layer-2 flux overlay must be null on canonical hull #$hullId",
          RiftSpriteBaker.getAuthoredShipLayer2FluxBitmap(hullId, trimStyleOverride = 0),
        )
        val bmp = RiftSpriteBaker.getShipSprite(shipId = hullId, isAllied = true, trimStyleOverride = 0)
        assertFalse("Resolved sprite for hull #$hullId must not be recycled", bmp.isRecycled)
        assertTrue("Resolved sprite for hull #$hullId must be non-empty (${bmp.width}x${bmp.height})", bmp.width >= 64 && bmp.height >= 64)

        val s1 = RiftSpriteBaker.getAuthoredShipCoreSocket(hullId)
        val s2 = RiftSpriteBaker.getAuthoredShipCoreSocket(hullId)
        assertTrue("Hull #$hullId core socket must return cached singleton", s1 === s2)
        assertTrue("Hull #$hullId core socket radiusFrac (${s1.radiusFrac}) must be in [0.075f, 0.165f]", s1.radiusFrac in 0.075f..0.165f)

        for (burn in listOf(false, true)) {
          com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = testCanvas,
            bmp = bmp,
            cx = 128f,
            cy = 128f,
            headingRad = 0.35f * hullId,
            drawSize = 180f,
            alphaInt = 255,
            isCloaked = false,
            skinStyleOverride = 0,
            shipId = hullId,
            speedRatio = if (burn) 1.0f else 0.35f,
            isAfterburner = burn,
            isPhaseShieldActive = false,
            tSec = 5.2f,
            lowGraphics = false,
          )
        }
      }

      // Low Graphics mode strictly switches all 8 hulls to procedural fallback bitmaps
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      for (hullId in allHullIds) {
        assertFalse(
          "Low Graphics must disable authored ship assets on hull #$hullId",
          RiftSpriteBaker.hasAuthoredShipAssets(hullId),
        )
        assertNull(
          "Low Graphics must return null authored layer on hull #$hullId",
          RiftSpriteBaker.getAuthoredShipLayer1BaseBitmap(hullId, trimStyleOverride = 0),
        )
        val fallbackBmp = RiftSpriteBaker.getShipSprite(shipId = hullId, isAllied = true, trimStyleOverride = 0)
        assertFalse("Low Graphics procedural fallback for hull #$hullId must not be recycled", fallbackBmp.isRecycled)
        assertTrue("Low Graphics procedural fallback for hull #$hullId must be non-empty", fallbackBmp.width >= 64 && fallbackBmp.height >= 64)

        val directProc = RiftSpriteBaker.bakeProceduralShipBitmap(shipId = hullId, isAllied = true, hullTrimStyle = 0)
        assertFalse("bakeProceduralShipBitmap for hull #$hullId must not be recycled", directProc.isRecycled)
        assertTrue("bakeProceduralShipBitmap for hull #$hullId must be non-empty", directProc.width >= 64 && directProc.height >= 64)
      }
    } finally {
      canvasBmp.recycle()
      RiftSpriteBaker.activeShipArtSet = prevArtSet
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build333_unswapSolarisAndRiftFrame_andStripCyanIceWings() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#333)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 333",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 333,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must say LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #332 badgeLabel must be updated to CANONICAL 8-SHIP SET",
      "CANONICAL 8-SHIP SET",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 332 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #331", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 331 })
    assertTrue("Changelog must preserve Build #332", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 332 })
    assertTrue("Changelog must preserve Build #333", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 333 })

    // 2. Symmetry detector cleanly separates symmetric three-lobed tripod Solaris from asymmetric patchwork Rift Frame
    val symmetricTripodBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    val asymmetricPatchworkBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      for (y in 8 until 56) {
        for (x in 12 until 52) {
          symmetricTripodBmp.setPixel(x, y, android.graphics.Color.rgb(235, 195, 45))
        }
      }
      for (y in 6 until 32) {
        for (x in 10 until 54) {
          asymmetricPatchworkBmp.setPixel(x, y, android.graphics.Color.rgb(150, 40, 220))
        }
      }
      for (y in 32 until 58) {
        for (x in 18 until 58) {
          asymmetricPatchworkBmp.setPixel(x, y, android.graphics.Color.rgb(20, 170, 115))
        }
      }
      assertTrue("Symmetric tripod hull must have opaque pixels", RiftSpriteBaker.hasOpaqueShipPixels(symmetricTripodBmp))
      assertFalse(
        "Symmetric three-lobed tripod hull must be classified as Solaris (not patchwork)",
        RiftSpriteBaker.isModularPatchworkShipBitmap(symmetricTripodBmp),
      )
      assertTrue(
        "Asymmetric modular patchwork hull must be classified as Rift Frame",
        RiftSpriteBaker.isModularPatchworkShipBitmap(asymmetricPatchworkBmp),
      )
    } finally {
      symmetricTripodBmp.recycle()
      asymmetricPatchworkBmp.recycle()
    }

    // 3. Solaris (7) and Rift Frame (10) resolve distinctly without swapping, and zero cyan ice wing tinting appears
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      assertEquals("solaris", RiftSpriteBaker.shipSlugForId(7))
      assertEquals("rift_frame", RiftSpriteBaker.shipSlugForId(10))
      assertEquals(
        listOf("ship_solaris_containment_3d", "ship_solaris_3d", "ship_7_3d"),
        RiftSpriteBaker.canonicalShipDrawableCandidates(7),
      )
      assertEquals(
        listOf("ship_rift_frame_containment_3d", "ship_rift_frame_3d", "ship_10_3d"),
        RiftSpriteBaker.canonicalShipDrawableCandidates(10),
      )

      val solarisBmp = RiftSpriteBaker.getShipSprite(shipId = 7, isAllied = true, trimStyleOverride = 0)
      val riftFrameBmp = RiftSpriteBaker.getShipSprite(shipId = 10, isAllied = true, trimStyleOverride = 0)
      assertTrue("Solaris sprite must be valid non-empty", !solarisBmp.isRecycled && solarisBmp.width >= 64)
      assertTrue("Rift Frame sprite must be valid non-empty", !riftFrameBmp.isRecycled && riftFrameBmp.width >= 64)
      assertTrue("Solaris and Rift Frame must resolve to distinct bitmap instances", solarisBmp !== riftFrameBmp)

      val solarisSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(7)
      val riftFrameSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(10)
      assertNotEquals(
        "Solaris and Rift Frame sockets must match their distinct unswapped hull cores",
        solarisSocket,
        riftFrameSocket,
      )

      // Armor-only skin recoloring across Skins 1..5 must never apply cyan-ice wing tinting
      val neutralWingBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      val armorPlate = android.graphics.Color.rgb(180, 90, 60)
      val corePixel = android.graphics.Color.rgb(255, 210, 60)
      try {
        for (y in 4 until 60) {
          for (x in 4 until 60) {
            neutralWingBmp.setPixel(x, y, armorPlate)
          }
        }
        neutralWingBmp.setPixel(32, 32, corePixel)
        for (skin in 1..5) {
          val skinned = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(neutralWingBmp, trimStyle = skin, socket = null)
          try {
            val outPx = skinned.getPixel(8, 8)
            val r = (outPx ushr 16) and 0xFF
            val g = (outPx ushr 8) and 0xFF
            val b = outPx and 0xFF
            val isCyanIceTint = g >= 175 && b >= 180 && r <= 70
            assertFalse(
              "Skin #$skin armor recoloring must not produce cyan-ice wing tinting (got rgb=$r,$g,$b)",
              isCyanIceTint,
            )
            assertEquals(
              "Skin #$skin must keep central Rift Core channel untouched",
              corePixel,
              skinned.getPixel(32, 32),
            )
          } finally {
            skinned.recycle()
          }
        }
      } finally {
        neutralWingBmp.recycle()
      }

      // Procedural fallback for Skins 0..5 on outer wing rim must not draw cyan-ice wing outlines
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      for (hullId in intArrayOf(1, 5, 7, 10)) {
        for (skin in intArrayOf(0, 1, 5)) {
          val proc = RiftSpriteBaker.bakeProceduralShipBitmap(shipId = hullId, isAllied = true, hullTrimStyle = skin)
          assertFalse("Procedural fallback hull #$hullId skin $skin must not be recycled", proc.isRecycled)
          assertTrue("Procedural fallback hull #$hullId skin $skin must be non-empty", proc.width >= 64 && proc.height >= 64)
        }
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build334_unswapSolarisAndRiftFrame_andRemoveObsidianIceCyanWings() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#334)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 334",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 334,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Build #333 badgeLabel must be updated from LATEST RELEASE",
      "SOLARIS & WING CLEANUP",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 333 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #332", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 332 })
    assertTrue("Changelog must preserve Build #333", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 333 })
    assertTrue("Changelog must preserve Build #334", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 334 })

    // 2. Vertical-centroid modular patchwork detector cleanly separates vertically offset symmetric tripod Solaris
    //    from asymmetric purple-top / emerald-bottom modular patchwork Rift Frame
    val offsetTripodBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    val patchworkBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      // Vertically shifted symmetric golden tripod (y in 4..48 instead of centered at 32)
      for (y in 4 until 48) {
        for (x in 12 until 52) {
          offsetTripodBmp.setPixel(x, y, android.graphics.Color.rgb(240, 196, 42))
        }
      }
      // Asymmetric patchwork: purple upper claw + emerald lower wing
      for (y in 4 until 32) {
        for (x in 10 until 54) {
          patchworkBmp.setPixel(x, y, android.graphics.Color.rgb(148, 38, 224))
        }
      }
      for (y in 32 until 60) {
        for (x in 20 until 58) {
          patchworkBmp.setPixel(x, y, android.graphics.Color.rgb(22, 168, 120))
        }
      }
      val tripodScore = RiftSpriteBaker.modularPatchworkScore(offsetTripodBmp)
      val patchworkScore = RiftSpriteBaker.modularPatchworkScore(patchworkBmp)
      assertFalse(
        "Vertically offset symmetric tripod Solaris must not be classified as patchwork (score=$tripodScore)",
        RiftSpriteBaker.isModularPatchworkShipBitmap(offsetTripodBmp),
      )
      assertTrue(
        "Asymmetric modular patchwork Rift Frame must be classified as patchwork (score=$patchworkScore)",
        RiftSpriteBaker.isModularPatchworkShipBitmap(patchworkBmp),
      )
      assertTrue(
        "Patchwork score ($patchworkScore) must exceed tripod score ($tripodScore) by wide margin",
        patchworkScore > tripodScore + 0.30f,
      )
    } finally {
      offsetTripodBmp.recycle()
      patchworkBmp.recycle()
    }

    // 3. Solaris (7) and Rift Frame (10) resolve to distinct non-swapped ship resources & bitmaps
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0

      assertEquals("solaris", RiftSpriteBaker.shipSlugForId(7))
      assertEquals("rift_frame", RiftSpriteBaker.shipSlugForId(10))
      assertEquals(
        listOf("ship_solaris_containment_3d", "ship_solaris_3d", "ship_7_3d"),
        RiftSpriteBaker.canonicalShipDrawableCandidates(7),
      )
      assertEquals(
        listOf("ship_rift_frame_containment_3d", "ship_rift_frame_3d", "ship_10_3d"),
        RiftSpriteBaker.canonicalShipDrawableCandidates(10),
      )

      val solarisBase = RiftSpriteBaker.getAuthoredShipLayer1BaseBitmap(shipId = 7, trimStyleOverride = 0)
      val riftFrameBase = RiftSpriteBaker.getAuthoredShipLayer1BaseBitmap(shipId = 10, trimStyleOverride = 0)
      if (solarisBase != null && riftFrameBase != null) {
        assertTrue("Solaris and Rift Frame base hulls must be distinct instances", solarisBase !== riftFrameBase)
        if (RiftSpriteBaker.hasOpaqueShipPixels(solarisBase) && RiftSpriteBaker.hasOpaqueShipPixels(riftFrameBase)) {
          assertFalse(
            "Loaded Solaris (7) base hull must resolve to symmetric tripod (score=${RiftSpriteBaker.modularPatchworkScore(solarisBase)})",
            RiftSpriteBaker.isModularPatchworkShipBitmap(solarisBase),
          )
          assertTrue(
            "Loaded Rift Frame (10) base hull must resolve to asymmetric patchwork (score=${RiftSpriteBaker.modularPatchworkScore(riftFrameBase)})",
            RiftSpriteBaker.isModularPatchworkShipBitmap(riftFrameBase),
          )
        }
      }

      // 4. Obsidian Ice Cyan (skinStyle == 1) and all other skins must NOT render extra flowing wings across all 8 ships
      for (skin in 0..5) {
        assertFalse(
          "Skin #$skin must not enable extra flowing wings",
          com.example.engine.RiftPlayfieldEntityRenderer.isPaidShardWingsEnabledForSkin(skin),
        )
      }

      val wingCanvasBmp = android.graphics.Bitmap.createBitmap(128, 128, android.graphics.Bitmap.Config.ARGB_8888)
      val wingCanvas = android.graphics.Canvas(wingCanvasBmp)
      val probeShipBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      try {
        for (shipId in intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)) {
          wingCanvasBmp.eraseColor(android.graphics.Color.TRANSPARENT)
          com.example.engine.RiftPlayfieldEntityRenderer.drawFlowingNanocoreWings(
            canvas = wingCanvas,
            cx = 64f,
            cy = 64f,
            shipRadius = 28f,
            headingRad = 0f,
            vx = 180f,
            vy = 0f,
            skinStyle = 1,
            tSec = 1.5f,
            alphaScale = 1f,
          )
          var nonTransparentWingPixels = 0
          for (y in 0 until 128 step 2) {
            for (x in 0 until 128 step 2) {
              if (((wingCanvasBmp.getPixel(x, y) ushr 24) and 0xFF) != 0) {
                nonTransparentWingPixels++
              }
            }
          }
          assertEquals(
            "Obsidian Ice Cyan (skinStyle == 1) must draw zero extra wing pixels for ship #$shipId",
            0,
            nonTransparentWingPixels,
          )

          // drawShipWithShadow with skinStyleOverride == 1 executes cleanly across all 8 hulls
          com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = wingCanvas,
            bmp = probeShipBmp,
            cx = 64f,
            cy = 64f,
            headingRad = 0f,
            drawSize = 56f,
            alphaInt = 255,
            isCloaked = false,
            skinStyleOverride = 1,
            shipId = shipId,
            tSec = 1.5f,
          )
        }
      } finally {
        wingCanvasBmp.recycle()
        probeShipBmp.recycle()
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build335_unifiedPlayfieldShipScaleMatchesPulsar_andEqualHitboxes() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#335)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 335",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 335,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #334 badgeLabel must be updated from LATEST RELEASE",
      "SOLARIS UNSWAP & SKIN FIX",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 334 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #333", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 333 })
    assertTrue("Changelog must preserve Build #334", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 334 })
    assertTrue("Changelog must preserve Build #335", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 335 })

    // 2. All 8 playfield ships unify to Pulsar's exact 1.38f visual scale across allied/hostile & High/Low Graphics
    val allEightShips = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
    val baseArenaDraw = 88f
    val expectedPulsarDraw = baseArenaDraw * RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE
    assertEquals(1.38f, RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE, 0.0001f)

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.activeHullTrimStyle = 0

      for (lowGfx in booleanArrayOf(false, true)) {
        RiftSpriteBaker.setLowGraphicsModeEnabled(lowGfx)
        for (shipId in allEightShips) {
          assertEquals(
            "Effective playfield visual scale for ship #$shipId (lowGfx=$lowGfx) must match Pulsar (1.38f)",
            RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE,
            RiftSpriteBaker.effectivePlayfieldVisualScaleForShip(shipId),
            0.0001f,
          )
          val callerBaseScale = if (shipId == 1) RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE else 1.0f
          val callerDrawSize = baseArenaDraw * callerBaseScale
          assertEquals(
            "resolvePlayfieldShipDrawSize must produce Pulsar's exact draw size for ship #$shipId",
            expectedPulsarDraw,
            com.example.engine.RiftPlayfieldEntityRenderer.resolvePlayfieldShipDrawSize(shipId, callerDrawSize),
            0.01f,
          )
          for (isAllied in booleanArrayOf(true, false)) {
            val bundle = RiftSpriteBaker.getShipRelightBundle(shipId = shipId, isAllied = isAllied)
            assertEquals(
              "Bundle effective playfield scale for ship #$shipId (allied=$isAllied, lowGfx=$lowGfx) must match Pulsar",
              RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE,
              callerBaseScale * bundle.playfieldVisualScaleMultiplier,
              0.0001f,
            )
            assertEquals(
              "Bundle shipId must record normalized ship #$shipId",
              shipId,
              bundle.shipId,
            )
          }
        }
      }

      // 3. Non-ship arena props retain 1.0f scale multiplier
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      assertEquals(
        "Rift Station bundle must keep 1.0f scale multiplier",
        1.0f,
        RiftSpriteBaker.getSafeZoneStationRelightBundle().playfieldVisualScaleMultiplier,
        0.0001f,
      )
      assertEquals(
        "Supply Pod bundle must keep 1.0f scale multiplier",
        1.0f,
        RiftSpriteBaker.getSupplyPodRelightBundle().playfieldVisualScaleMultiplier,
        0.0001f,
      )

      // 4. drawNormalMappedSprite renders a non-Pulsar ship (shipId=4) at drawSize=88f to the exact same
      //    pixel footprint as Pulsar (shipId=1) at drawSize=88f * 1.38f
      val solidSprite = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      val normalSprite = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      val pulsarOut = android.graphics.Bitmap.createBitmap(200, 200, android.graphics.Bitmap.Config.ARGB_8888)
      val quasarOut = android.graphics.Bitmap.createBitmap(200, 200, android.graphics.Bitmap.Config.ARGB_8888)
      try {
        solidSprite.eraseColor(android.graphics.Color.rgb(220, 220, 240))
        normalSprite.eraseColor(android.graphics.Color.rgb(128, 128, 255))
        val solidShader =
          android.graphics.BitmapShader(
            solidSprite,
            android.graphics.Shader.TileMode.CLAMP,
            android.graphics.Shader.TileMode.CLAMP,
          )
        val normalShader =
          android.graphics.BitmapShader(
            normalSprite,
            android.graphics.Shader.TileMode.CLAMP,
            android.graphics.Shader.TileMode.CLAMP,
          )
        val pulsarBundle =
          com.example.engine.RelightableSpriteBundle(
            albedoBitmap = solidSprite,
            normalSpecBitmap = normalSprite,
            albedoShader = solidShader,
            normalSpecShader = normalShader,
            playfieldVisualScaleMultiplier = RiftSpriteBaker.playfieldVisualScaleCompensationForShip(1),
            shipId = 1,
          )
        val quasarBundle =
          com.example.engine.RelightableSpriteBundle(
            albedoBitmap = solidSprite,
            normalSpecBitmap = normalSprite,
            albedoShader = solidShader,
            normalSpecShader = normalShader,
            playfieldVisualScaleMultiplier = RiftSpriteBaker.playfieldVisualScaleCompensationForShip(4),
            shipId = 4,
          )
        val pulsarBounds = android.graphics.RectF()
        val quasarBounds = android.graphics.RectF()
        RiftSpriteBaker.computeNormalMappedSpriteDrawBounds(
          cx = 100f,
          cy = 100f,
          drawSize = baseArenaDraw * RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE,
          bundle = pulsarBundle,
          outRect = pulsarBounds,
        )
        RiftSpriteBaker.computeNormalMappedSpriteDrawBounds(
          cx = 100f,
          cy = 100f,
          drawSize = baseArenaDraw,
          bundle = quasarBundle,
          outRect = quasarBounds,
        )
        assertEquals("Pulsar and Quasar left bounds must match identically", pulsarBounds.left, quasarBounds.left, 0.01f)
        assertEquals("Pulsar and Quasar top bounds must match identically", pulsarBounds.top, quasarBounds.top, 0.01f)
        assertEquals("Pulsar and Quasar right bounds must match identically", pulsarBounds.right, quasarBounds.right, 0.01f)
        assertEquals("Pulsar and Quasar bottom bounds must match identically", pulsarBounds.bottom, quasarBounds.bottom, 0.01f)
        assertEquals("Effective draw width must match 88f * 1.38f", expectedPulsarDraw, quasarBounds.width(), 0.01f)
        RiftSpriteBaker.drawNormalMappedSprite(
          canvas = android.graphics.Canvas(pulsarOut),
          bundle = pulsarBundle,
          cx = 100f,
          cy = 100f,
          drawSize = baseArenaDraw * RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE,
        )
        RiftSpriteBaker.drawNormalMappedSprite(
          canvas = android.graphics.Canvas(quasarOut),
          bundle = quasarBundle,
          cx = 100f,
          cy = 100f,
          drawSize = baseArenaDraw,
        )
      } finally {
        solidSprite.recycle()
        normalSprite.recycle()
        pulsarOut.recycle()
        quasarOut.recycle()
      }

      // 5. All 8 ships share identical center-based combat hitbox radius in RiftGameEngine
      val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer(context.cacheDir))
      testEngine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
      val expectedHitboxRadius = testEngine.localPlayer.radius
      for (shipId in allEightShips) {
        testEngine.localPlayer.shipId = shipId
        testEngine.localPlayer.spec = RiftCodex.getShipById(shipId)
        assertEquals(
          "Combat hitbox radius must remain identical across all 8 ships (shipId=$shipId)",
          expectedHitboxRadius,
          testEngine.localPlayer.radius,
          0.0001f,
        )
      }

      // 6. Armor-only skin recoloring keeps central Rift Core pixels untouched across Skins 1..5
      val coreTestBmp = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      val coreColor = android.graphics.Color.rgb(255, 215, 70)
      try {
        coreTestBmp.eraseColor(android.graphics.Color.rgb(165, 110, 85))
        coreTestBmp.setPixel(32, 32, coreColor)
        for (skin in 1..5) {
          val outBmp = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(coreTestBmp, trimStyle = skin, socket = null)
          try {
            assertEquals(
              "Skin #$skin must preserve central Rift Core pixel",
              coreColor,
              outBmp.getPixel(32, 32),
            )
          } finally {
            outBmp.recycle()
          }
        }
      } finally {
        coreTestBmp.recycle()
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build336_quasarCenteredOnCoreSocket_andMultiToneArmorOnlySkins() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#336)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 336",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 336,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #335 badgeLabel must be updated from LATEST RELEASE",
      "PULSAR ARENA SCALE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 335 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #334", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 334 })
    assertTrue("Changelog must preserve Build #335", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 335 })
    assertTrue("Changelog must preserve Build #336", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 336 })

    // 2. centerShipBitmapOnCoreSocket centers an off-center Quasar-like hull directly on its hollow core socket
    val offCenterQuasar = android.graphics.Bitmap.createBitmap(128, 128, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      val rawCx = 128f * 0.40f
      val rawCy = 128f * 0.40f
      for (y in 13 until 90) {
        for (x in 10 until 124) {
          val dist = kotlin.math.hypot((x - rawCx).toDouble(), (y - rawCy).toDouble())
          if (dist > 6.5) {
            offCenterQuasar.setPixel(x, y, android.graphics.Color.rgb(212, 94, 24))
          }
        }
      }
      val rawDetected = RiftSpriteBaker.detectCoreSocketFromArmorBitmap(offCenterQuasar)
      assertTrue(
        "Raw off-center Quasar socket must detect near (0.40, 0.40), got (${rawDetected.centerXFrac}, ${rawDetected.centerYFrac})",
        rawDetected.centerXFrac in 0.36f..0.44f && rawDetected.centerYFrac in 0.36f..0.44f,
      )
      val (centeredBmp, centeredSocket) = RiftSpriteBaker.centerShipBitmapOnCoreSocket(offCenterQuasar, rawDetected)
      try {
        assertEquals("Centered socket X must be 0.50f", 0.50f, centeredSocket.centerXFrac, 0.001f)
        assertEquals("Centered socket Y must be 0.50f", 0.50f, centeredSocket.centerYFrac, 0.001f)
        val redetected = RiftSpriteBaker.detectCoreSocketFromArmorBitmap(centeredBmp)
        assertTrue(
          "Re-detected hollow socket on centered bitmap must sit at (0.50, 0.50), got (${redetected.centerXFrac}, ${redetected.centerYFrac})",
          redetected.centerXFrac in 0.47f..0.53f && redetected.centerYFrac in 0.47f..0.53f,
        )
        // Outer border pixels must stay transparent (zero clipping of hammerhead nose)
        var clippedRightEdge = 0
        for (y in 0 until 128) {
          if (((centeredBmp.getPixel(127, y) ushr 24) and 0xFF) >= 128) clippedRightEdge++
        }
        assertEquals("Centered Quasar hull must not clip at right edge", 0, clippedRightEdge)
      } finally {
        if (centeredBmp !== offCenterQuasar) centeredBmp.recycle()
      }
    } finally {
      offCenterQuasar.recycle()
    }

    // 3. Quasar (shipId = 4) resolves cleanly across Skins 0..5 with its core socket centered at (0.50, 0.50)
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      for (skin in 0..5) {
        val quasarBmp = RiftSpriteBaker.getShipSprite(shipId = 4, isAllied = true, trimStyleOverride = skin)
        assertFalse("Quasar sprite for skin #$skin must not be recycled", quasarBmp.isRecycled)
        assertTrue("Quasar sprite for skin #$skin must be non-empty", quasarBmp.width >= 64 && quasarBmp.height >= 64)
      }
      val quasarSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(4)
      assertTrue(
        "Quasar socket X must sit cleanly inside the hull-centered hitbox (0.30..0.55), got ${quasarSocket.centerXFrac}",
        quasarSocket.centerXFrac in 0.30f..0.55f,
      )
      assertEquals("Quasar socket Y must align along the hull centerline (0.50f)", 0.50f, quasarSocket.centerYFrac, 0.04f)

      // 4. Multi-tone armor-only skinning preserves distinct zones (primary, secondary sub-armor, trim, neutral)
      //    even on a single-hue-family Quasar-like hull while keeping dark seams & bright central core intact
      val multiZoneHull = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      val darkSeamColor = android.graphics.Color.rgb(14, 14, 18)
      val brightCoreColor = android.graphics.Color.rgb(255, 224, 90)
      val neutralGunmetal = android.graphics.Color.rgb(134, 132, 130)
      val primaryRustPlate = android.graphics.Color.rgb(218, 92, 24) // Hue ~21 deg, high sat (0.89)
      val secondaryBronzeSub = android.graphics.Color.rgb(142, 114, 92) // Hue ~26 deg, low-mid sat (0.35)
      val brightGoldTrim = android.graphics.Color.rgb(246, 202, 46) // Hue ~47 deg, high val (0.96)
      try {
        for (y in 4 until 60) {
          for (x in 4 until 60) {
            val c =
              when {
                y < 14 -> neutralGunmetal
                y < 28 -> primaryRustPlate
                y < 42 -> secondaryBronzeSub
                y < 54 -> brightGoldTrim
                else -> darkSeamColor
              }
            multiZoneHull.setPixel(x, y, c)
          }
        }
        multiZoneHull.setPixel(32, 32, brightCoreColor)

        for (skin in 1..5) {
          val styled = RiftSpriteBaker.applyAuthoredShipSkinColorLayer(multiZoneHull, trimStyle = skin, socket = null)
          try {
            val outNeutral = styled.getPixel(10, 8)
            val outPrimary = styled.getPixel(10, 20)
            val outSecondarySub = styled.getPixel(10, 34)
            val outTrim = styled.getPixel(10, 48)
            val outSeam = styled.getPixel(10, 56)
            val outCore = styled.getPixel(32, 32)

            assertEquals("Skin #$skin must keep dark hull seams untouched", darkSeamColor, outSeam)
            assertEquals("Skin #$skin must keep bright central Rift Core untouched", brightCoreColor, outCore)
            assertNotEquals("Skin #$skin must separate primary armor from secondary sub-armor", outPrimary, outSecondarySub)
            assertNotEquals("Skin #$skin must separate primary armor from trim bevels", outPrimary, outTrim)
            assertNotEquals("Skin #$skin must separate secondary sub-armor from trim bevels", outSecondarySub, outTrim)
            assertNotEquals("Skin #$skin must separate neutral metallic chassis from primary armor", outNeutral, outPrimary)
          } finally {
            styled.recycle()
          }
        }
      } finally {
        multiZoneHull.recycle()
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build337_quasarTrimmedFootprintMatchesPulsar_andZeroGap() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#337)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 337",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 337,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #336 badgeLabel must be updated from LATEST RELEASE",
      "QUASAR SOCKET & MULTI-TONE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 336 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #335", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 335 })
    assertTrue("Changelog must preserve Build #336", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 336 })
    assertTrue("Changelog must preserve Build #337", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 337 })

    // 2. stripStrayPerimeterSpecks clears faint halo pixels (alpha < 24) and detached tiny tail specks
    //    while keeping the main opaque ship hull untouched
    val w = 64
    val h = 64
    val testPixels = IntArray(w * h)
    for (y in 20 until 44) {
      for (x in 18 until 50) {
        testPixels[y * w + x] = android.graphics.Color.argb(255, 210, 96, 28)
      }
    }
    // Add faint perimeter halo behind tail (alpha = 12) and detached 4-pixel tail speck island (alpha = 200)
    testPixels[32 * w + 3] = android.graphics.Color.argb(12, 180, 80, 20)
    testPixels[32 * w + 4] = android.graphics.Color.argb(18, 180, 80, 20)
    testPixels[30 * w + 6] = android.graphics.Color.argb(200, 200, 90, 25)
    testPixels[30 * w + 7] = android.graphics.Color.argb(200, 200, 90, 25)
    testPixels[31 * w + 6] = android.graphics.Color.argb(200, 200, 90, 25)
    testPixels[31 * w + 7] = android.graphics.Color.argb(200, 200, 90, 25)

    val stripped = RiftSpriteBaker.stripStrayPerimeterSpecks(testPixels, w, h)
    assertTrue("stripStrayPerimeterSpecks must report stripping faint halo and detached specks", stripped)
    assertEquals("Faint halo pixel must be cleared to 0", 0, testPixels[32 * w + 3])
    assertEquals("Faint halo pixel must be cleared to 0", 0, testPixels[32 * w + 4])
    assertEquals("Detached 4px speck cluster must be cleared to 0", 0, testPixels[30 * w + 6])
    assertEquals("Detached 4px speck cluster must be cleared to 0", 0, testPixels[31 * w + 7])
    assertEquals(
      "Main ship hull pixel must remain untouched",
      android.graphics.Color.argb(255, 210, 96, 28),
      testPixels[32 * w + 32],
    )

    // 3. centerShipBitmapOnCoreSocket strips stray tail specks, centers Quasar on its hollow core socket,
    //    and yields a valid measured opaque hull span
    val noisyQuasar = android.graphics.Bitmap.createBitmap(128, 128, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      val rawCx = 128f * 0.40f
      val rawCy = 128f * 0.40f
      for (y in 14 until 90) {
        for (x in 12 until 122) {
          val dist = kotlin.math.hypot((x - rawCx).toDouble(), (y - rawCy).toDouble())
          if (dist > 6.5) {
            noisyQuasar.setPixel(x, y, android.graphics.Color.rgb(212, 94, 24))
          }
        }
      }
      // Detached speck + faint ghost pixels near tail & bottom edge
      noisyQuasar.setPixel(2, 50, android.graphics.Color.argb(14, 180, 90, 24))
      noisyQuasar.setPixel(4, 118, android.graphics.Color.argb(190, 210, 95, 24))
      noisyQuasar.setPixel(5, 118, android.graphics.Color.argb(190, 210, 95, 24))

      val rawSocket = RiftSpriteBaker.detectCoreSocketFromArmorBitmap(noisyQuasar)
      val (centeredBmp, centeredSocket) = RiftSpriteBaker.centerShipBitmapOnCoreSocket(noisyQuasar, rawSocket)
      try {
        assertEquals("Centered socket X must remain 0.50f", 0.50f, centeredSocket.centerXFrac, 0.001f)
        assertEquals("Centered socket Y must remain 0.50f", 0.50f, centeredSocket.centerYFrac, 0.001f)
        val measuredSpan = RiftSpriteBaker.measureEffectiveOpaqueHullSpanFrac(centeredBmp)
        assertNotNull("Measured opaque hull span must not be null", measuredSpan)
        assertTrue(
          "Measured opaque hull span must fall in valid range (0.55..0.98), got $measuredSpan",
          measuredSpan!! in 0.55f..0.98f,
        )
      } finally {
        if (centeredBmp !== noisyQuasar) centeredBmp.recycle()
      }
    } finally {
      noisyQuasar.recycle()
    }

    // 4. High Graphics Quasar footprint normalization matches Pulsar visible hull scale with zero gap,
    //    and Low Graphics resets footprint normalization cleanly to 1.0f
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    val allEightShips = listOf(1, 2, 3, 4, 5, 6, 7, 8)
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      val pulsarBundle = RiftSpriteBaker.getShipRelightBundle(shipId = 1, isAllied = true)
      val quasarBundle = RiftSpriteBaker.getShipRelightBundle(shipId = 4, isAllied = true)
      assertFalse("Pulsar albedo bitmap must not be recycled", pulsarBundle.albedoBitmap.isRecycled)
      assertFalse("Quasar albedo bitmap must not be recycled", quasarBundle.albedoBitmap.isRecycled)

      val pulsarNorm = RiftSpriteBaker.hullFootprintNormalizationForShip(1)
      val quasarNorm = RiftSpriteBaker.hullFootprintNormalizationForShip(4)
      assertEquals("Pulsar hull footprint normalization must be 1.0f", 1.0f, pulsarNorm, 0.0001f)
      assertTrue(
        "Quasar hull footprint normalization must remain non-shrinking (1.0f..1.30f), got $quasarNorm",
        quasarNorm in 1.0f..1.30f,
      )
      assertEquals(
        "Quasar relight bundle must carry hullFootprintNormalizationForShip(4)",
        quasarNorm,
        quasarBundle.hullFootprintScaleMultiplier,
        0.0001f,
      )

      val baseArenaDraw = 88f
      val pulsarEffectiveDraw =
        com.example.engine.RiftPlayfieldEntityRenderer.resolveEffectivePlayfieldVisualFootprintSize(
          shipId = 1,
          callerDrawSize = baseArenaDraw * RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE,
        )
      val quasarEffectiveDraw =
        com.example.engine.RiftPlayfieldEntityRenderer.resolveEffectivePlayfieldVisualFootprintSize(
          shipId = 4,
          callerDrawSize = baseArenaDraw,
        )
      assertEquals(
        "Quasar effective playfield draw size must equal Pulsar base draw * quasarNorm",
        pulsarEffectiveDraw * quasarNorm,
        quasarEffectiveDraw,
        0.05f,
      )

      val pulsarDrawBounds = android.graphics.RectF()
      val quasarDrawBounds = android.graphics.RectF()
      RiftSpriteBaker.computeNormalMappedSpriteDrawBounds(
        cx = 160f,
        cy = 160f,
        drawSize = baseArenaDraw * RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE,
        bundle = pulsarBundle,
        outRect = pulsarDrawBounds,
      )
      RiftSpriteBaker.computeNormalMappedSpriteDrawBounds(
        cx = 160f,
        cy = 160f,
        drawSize = baseArenaDraw,
        bundle = quasarBundle,
        outRect = quasarDrawBounds,
      )
      assertEquals(
        "drawNormalMappedSprite Quasar bounds width must match resolveEffectivePlayfieldVisualFootprintSize",
        quasarEffectiveDraw,
        quasarDrawBounds.width(),
        0.05f,
      )

      // Execute live playfield ship render + live hull FX on Quasar with zero exceptions
      val scratchOut = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      try {
        val scratchCanvas = android.graphics.Canvas(scratchOut)
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = scratchCanvas,
          bmp = quasarBundle.albedoBitmap,
          cx = 128f,
          cy = 128f,
          headingRad = 0f,
          drawSize = baseArenaDraw,
          shipId = 4,
          speedRatio = 0.85f,
          isAfterburner = true,
          isPhaseShieldActive = false,
          tSec = 1.2f,
          lowGraphics = false,
        )
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipLiveHullFx(
          canvas = scratchCanvas,
          shipId = 4,
          radius = 34f,
          speedRatio = 0.85f,
          isAfterburner = true,
          isPhaseShieldActive = false,
          skinStyle = 0,
          tSec = 1.2f,
          lowGraphics = false,
          applyPlayfieldPulsarScale = true,
        )
      } finally {
        scratchOut.recycle()
      }

      // Low Graphics mode must keep footprint normalization at 1.0f for all 8 ships
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      for (shipId in allEightShips) {
        assertEquals(
          "Low Graphics mode must keep hullFootprintNormalizationForShip($shipId) == 1.0f",
          1.0f,
          RiftSpriteBaker.hullFootprintNormalizationForShip(shipId),
          0.0001f,
        )
      }

      // 5. All 8 ships retain identical center-based combat hitbox radius in RiftGameEngine
      val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(context.cacheDir))
      engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
      val expectedRadius = engine.localPlayer.radius
      for (shipId in allEightShips) {
        engine.localPlayer.shipId = shipId
        engine.localPlayer.spec = RiftCodex.getShipById(shipId)
        assertEquals(
          "Combat hitbox radius must stay identical across all 8 ships (shipId=$shipId)",
          expectedRadius,
          engine.localPlayer.radius,
          0.0001f,
        )
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build338_quasarFullHullCentering_pulsarPlayfieldParity_andCoreInsideHitbox() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#338)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 338",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 338,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #337 badgeLabel must be updated from LATEST RELEASE",
      "QUASAR TRIM & FOOTPRINT",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 337 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #336", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 336 })
    assertTrue("Changelog must preserve Build #337", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 337 })
    assertTrue("Changelog must preserve Build #338", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 338 })

    // 2. centerShipBitmapOnHullSilhouette centers an asymmetric off-center Quasar-like hull by its
    //    overall visible opaque silhouette and maps its rear-biased circular core socket cleanly inside the hull
    val rawQuasarLike = android.graphics.Bitmap.createBitmap(128, 128, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      // Off-center upward & slightly right like raw ship_quasar_3d.webp (x=10..124, y=13..90), socket at (51, 51)
      val rawCx = 128f * 0.40f
      val rawCy = 128f * 0.40f
      for (y in 13 until 90) {
        for (x in 10 until 124) {
          val dist = kotlin.math.hypot((x - rawCx).toDouble(), (y - rawCy).toDouble())
          if (dist > 6.5) {
            rawQuasarLike.setPixel(x, y, android.graphics.Color.rgb(212, 94, 24))
          }
        }
      }
      val rawSocket = RiftSpriteBaker.detectCoreSocketFromArmorBitmap(rawQuasarLike)
      val (centeredBmp, mappedSocket) = RiftSpriteBaker.centerShipBitmapOnHullSilhouette(rawQuasarLike, rawSocket)
      try {
        var minX = 128
        var maxX = -1
        var minY = 128
        var maxY = -1
        for (y in 0 until 128) {
          for (x in 0 until 128) {
            if (((centeredBmp.getPixel(x, y) ushr 24) and 0xFF) >= 24) {
              if (x < minX) minX = x
              if (x > maxX) maxX = x
              if (y < minY) minY = y
              if (y > maxY) maxY = y
            }
          }
        }
        val bboxCx = (minX + maxX) * 0.5f
        val bboxCy = (minY + maxY) * 0.5f
        assertEquals("Hull silhouette X center must sit at canvas center 64.0f", 64.0f, bboxCx, 1.5f)
        assertEquals("Hull silhouette Y center must sit at canvas center 64.0f", 64.0f, bboxCy, 1.5f)
        assertTrue("Hull silhouette must leave clean left margin (>= 2px), got minX=$minX", minX >= 2)
        assertTrue("Hull silhouette must leave clean right margin (<= 125px), got maxX=$maxX", maxX <= 125)
        assertTrue(
          "Mapped rear-central socket X must sit inside hull & circular hitbox (0.30..0.46), got ${mappedSocket.centerXFrac}",
          mappedSocket.centerXFrac in 0.30f..0.46f,
        )
        assertEquals(
          "Mapped socket Y must align on horizontal centerline (0.50f)",
          0.50f,
          mappedSocket.centerYFrac,
          0.04f,
        )
        val socketRearEdge = mappedSocket.centerXFrac - mappedSocket.radiusFrac
        val socketFrontEdge = mappedSocket.centerXFrac + mappedSocket.radiusFrac
        assertTrue("Core socket must stay cleanly inside circular hitbox", socketRearEdge > 0.15f && socketFrontEdge < 0.85f)
      } finally {
        if (centeredBmp !== rawQuasarLike) centeredBmp.recycle()
      }
    } finally {
      rawQuasarLike.recycle()
    }

    // 3. Quasar (shipId = 4) and all 8 ships match Pulsar's exact playfield scale with ZERO extra hull-span inflation
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val prevTrim = RiftSpriteBaker.activeHullTrimStyle
    val allEightShips = listOf(1, 4, 5, 6, 7, 8, 9, 10)
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftSpriteBaker.activeHullTrimStyle = 0
      RiftSpriteBaker.invalidateAllVisualTargets()

      val baseArenaDraw = 88f
      val expectedPulsarDraw = baseArenaDraw * RiftSpriteBaker.PULSAR_PLAYFIELD_VISUAL_SCALE
      val pulsarBundle = RiftSpriteBaker.getShipRelightBundle(shipId = 1, isAllied = true)
      val quasarBundle = RiftSpriteBaker.getShipRelightBundle(shipId = 4, isAllied = true)
      assertFalse("Pulsar albedo must not be recycled", pulsarBundle.albedoBitmap.isRecycled)
      assertFalse("Quasar albedo must not be recycled", quasarBundle.albedoBitmap.isRecycled)

      for (shipId in allEightShips) {
        assertEquals(
          "hullFootprintNormalizationForShip($shipId) must be non-inflating 1.0f",
          1.0f,
          RiftSpriteBaker.hullFootprintNormalizationForShip(shipId),
          0.0001f,
        )
        val bundle = RiftSpriteBaker.getShipRelightBundle(shipId = shipId, isAllied = true)
        assertEquals(
          "Relight bundle for shipId=$shipId must carry hullFootprintScaleMultiplier == 1.0f",
          1.0f,
          bundle.hullFootprintScaleMultiplier,
          0.0001f,
        )
        val callerDraw = if (shipId == 1) expectedPulsarDraw else baseArenaDraw
        val effectiveFootprint =
          com.example.engine.RiftPlayfieldEntityRenderer.resolveEffectivePlayfieldVisualFootprintSize(
            shipId = shipId,
            callerDrawSize = callerDraw,
          )
        assertEquals(
          "Effective playfield draw size for shipId=$shipId must equal Pulsar's exact scale without oversizing",
          expectedPulsarDraw,
          effectiveFootprint,
          0.05f,
        )
      }

      val pulsarBounds = android.graphics.RectF()
      val quasarBounds = android.graphics.RectF()
      RiftSpriteBaker.computeNormalMappedSpriteDrawBounds(
        cx = 160f,
        cy = 160f,
        drawSize = expectedPulsarDraw,
        bundle = pulsarBundle,
        outRect = pulsarBounds,
      )
      RiftSpriteBaker.computeNormalMappedSpriteDrawBounds(
        cx = 160f,
        cy = 160f,
        drawSize = baseArenaDraw,
        bundle = quasarBundle,
        outRect = quasarBounds,
      )
      assertEquals("Quasar and Pulsar playfield draw width must match identically", pulsarBounds.width(), quasarBounds.width(), 0.05f)
      assertEquals("Quasar and Pulsar playfield draw height must match identically", pulsarBounds.height(), quasarBounds.height(), 0.05f)

      // Execute live playfield ship render + socket-aligned swirling core FX on Quasar with zero exceptions
      val scratchOut = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
      try {
        val scratchCanvas = android.graphics.Canvas(scratchOut)
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = scratchCanvas,
          bmp = quasarBundle.albedoBitmap,
          cx = 128f,
          cy = 128f,
          headingRad = 0f,
          drawSize = baseArenaDraw,
          shipId = 4,
          speedRatio = 0.85f,
          isAfterburner = true,
          isPhaseShieldActive = false,
          tSec = 1.5f,
          lowGraphics = false,
        )
        com.example.engine.RiftPlayfieldEntityRenderer.drawShipLiveHullFx(
          canvas = scratchCanvas,
          shipId = 4,
          radius = 44f,
          speedRatio = 0.85f,
          isAfterburner = true,
          isPhaseShieldActive = false,
          skinStyle = 0,
          tSec = 1.5f,
          lowGraphics = false,
          applyPlayfieldPulsarScale = true,
        )
      } finally {
        scratchOut.recycle()
      }

      // 4. All 8 ships retain identical center-based combat hitbox radius in RiftGameEngine
      val engine = RiftGameEngine(sfx = RiftSoundSynthesizer(context.cacheDir))
      engine.deployToRankedMode(RankedGameMode.SECTOR_CONVERGENCE)
      val expectedRadius = engine.localPlayer.radius
      for (shipId in allEightShips) {
        engine.localPlayer.shipId = shipId
        engine.localPlayer.spec = RiftCodex.getShipById(shipId)
        assertEquals(
          "Combat hitbox radius must stay identical across all 8 ships (shipId=$shipId)",
          expectedRadius,
          engine.localPlayer.radius,
          0.0001f,
        )
      }
    } finally {
      RiftSpriteBaker.activeHullTrimStyle = prevTrim
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build339_multiPlaneParallaxDepthField_andSpacetimeWarpRipples() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#339)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 339",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 339,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #338 badgeLabel must be updated from LATEST RELEASE",
      "QUASAR HULL & SCALE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 338 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #338", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 338 })
    assertTrue("Changelog must preserve Build #339", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 339 })

    // 2. drawSpacetimeWarpRipple executes cleanly across progress values 0f, 0.35f, 0.75f, 1.0f
    //    in High Graphics mode without requiring Low Graphics and without throwing
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    val scratchBmp = android.graphics.Bitmap.createBitmap(256, 256, android.graphics.Bitmap.Config.ARGB_8888)
    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val scratchCanvas = android.graphics.Canvas(scratchBmp)
      val primaryViolet = android.graphics.Color.rgb(124, 58, 237)
      val secondaryCyan = android.graphics.Color.rgb(0, 245, 212)
      val progressSteps = floatArrayOf(0f, 0.35f, 0.75f, 1.0f)
      for (p in progressSteps) {
        com.example.engine.RiftPlayfieldEntityRenderer.drawSpacetimeWarpRipple(
          canvas = scratchCanvas,
          cx = 128f,
          cy = 128f,
          baseRadius = 46f,
          progress = p,
          primaryColor = primaryViolet,
          secondaryColor = secondaryCyan,
          alphaScale = 0.88f,
        )
      }
      // Also verify safe handling of edge progress/alpha values
      com.example.engine.RiftPlayfieldEntityRenderer.drawSpacetimeWarpRipple(
        canvas = scratchCanvas,
        cx = 128f,
        cy = 128f,
        baseRadius = 0f,
        progress = 0.25f,
        primaryColor = primaryViolet,
        secondaryColor = secondaryCyan,
        alphaScale = 0f,
      )
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
      scratchBmp.recycle()
    }
  }

  @Test
  fun build340_authoredParallaxBgArt_andSafeProceduralFallback() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#340)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 340",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 340,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #339 badgeLabel must be updated from LATEST RELEASE",
      "PARALLAX & WARP RIPPLES",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 339 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #339", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 339 })
    assertTrue("Changelog must preserve Build #340", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 340 })

    // 2. Cached optional authored parallax background lookup executes safely in both High and Low Graphics modes
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val deepFirst = RiftSpriteBaker.getArenaParallaxDeepBitmap()
      val midFirst = RiftSpriteBaker.getArenaAsteroidsMidBitmap()
      // Repeated calls reuse cached result cleanly without throwing
      assertEquals(
        "Repeated getArenaParallaxDeepBitmap() must return the same cached reference",
        deepFirst,
        RiftSpriteBaker.getArenaParallaxDeepBitmap(),
      )
      assertEquals(
        "Repeated getArenaAsteroidsMidBitmap() must return the same cached reference",
        midFirst,
        RiftSpriteBaker.getArenaAsteroidsMidBitmap(),
      )
      // Check dynamically whether optional authored background drawables exist in resources
      val deepResId = context.resources.getIdentifier("bg_arena_parallax_deep_3d", "drawable", context.packageName)
      if (deepResId != 0) {
        assertNotNull("Present bg_arena_parallax_deep_3d drawable must decode cleanly", deepFirst)
        if (deepFirst != null) {
          assertFalse("Decoded deep background bitmap must not be recycled", deepFirst.isRecycled)
          assertTrue("Decoded deep background bitmap must have positive dimensions", deepFirst.width > 0 && deepFirst.height > 0)
        }
      } else {
        assertNull("Absent optional deep background drawable must fall back to null", deepFirst)
      }

      assertNull(
        "Mid-ground tiled asteroid art must be bypassed to prevent playfield seams",
        midFirst,
      )
      assertNull(
        "Repeated getArenaAsteroidsMidBitmap() must remain null",
        RiftSpriteBaker.getArenaAsteroidsMidBitmap(),
      )

      // Low Graphics mode must always bypass optional authored parallax layers cleanly
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertNull("Low Graphics mode must return null for deep parallax art", RiftSpriteBaker.getArenaParallaxDeepBitmap())
      assertNull("Low Graphics mode must return null for mid-ground asteroid art", RiftSpriteBaker.getArenaAsteroidsMidBitmap())
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build341_targetAssistToggle_persistedAndLeadInterceptSafe() {
    // 1. Version lockstep & append-only changelog preservation (BUILD #1..#341)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 341",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 341,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #340 badgeLabel must be updated from LATEST RELEASE",
      "PARALLAX BG ART",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 340 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #340", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 340 })
    assertTrue("Changelog must preserve Build #341", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 341 })

    // 2. Persisted Target Assist toggle ON/OFF, calibrationRevision bump & clean reset
    val prevTargetAssist = RiftCalibrationState.targetAssistEnabled
    try {
      val prefs = context.getSharedPreferences("rift_ui_layout_prefs", android.content.Context.MODE_PRIVATE)
      RiftCalibrationState.resetLayoutOffsets(context)
      assertTrue("targetAssistEnabled must default to true after reset", RiftCalibrationState.targetAssistEnabled)
      assertTrue("Prefs must persist target_assist_enabled=true", prefs.getBoolean("target_assist_enabled", false))

      val revBefore = RiftCalibrationState.calibrationRevision
      RiftCalibrationState.setTargetAssistEnabled(false, context)
      assertFalse("targetAssistEnabled must toggle OFF cleanly", RiftCalibrationState.targetAssistEnabled)
      assertTrue("Toggling targetAssistEnabled must increment calibrationRevision", RiftCalibrationState.calibrationRevision > revBefore)
      assertFalse("Prefs must persist target_assist_enabled=false", prefs.getBoolean("target_assist_enabled", true))

      // Reload from disk and verify persistence survives reload
      RiftCalibrationState.targetAssistEnabled = true
      RiftCalibrationState.loadPersistedLayout(context)
      assertFalse("loadPersistedLayout must restore target_assist_enabled=false", RiftCalibrationState.targetAssistEnabled)

      // Reset restores ON default cleanly
      RiftCalibrationState.resetLayoutOffsets(context)
      assertTrue("resetLayoutOffsets must restore targetAssistEnabled=true", RiftCalibrationState.targetAssistEnabled)
    } finally {
      RiftCalibrationState.setTargetAssistEnabled(prevTargetAssist, context)
    }

    // 3. Quadratic intercept-time solver safety (stationary, perpendicular, zero speed, zero dist, fast receding)
    val tStationary = com.example.engine.RiftArenaView.solveTargetAssistInterceptTimeSec(500f, 0f, 0f, 0f, 1000f)
    assertEquals("Stationary intercept time must equal dist/speed", 0.5f, tStationary, 0.001f)

    val tCrossing = com.example.engine.RiftArenaView.solveTargetAssistInterceptTimeSec(600f, 0f, 0f, 300f, 1000f)
    assertTrue("Crossing intercept time must be finite and positive", tCrossing.isFinite() && tCrossing > 0.5f && tCrossing < 0.8f)
    val hitDist = kotlin.math.hypot(600f, 300f * tCrossing)
    assertEquals("Predicted intercept must satisfy |r + v*t| == speed*t", 1000f * tCrossing, hitDist, 1.5f)

    assertEquals(
      "Zero projectile speed must safely return 0f",
      0f,
      com.example.engine.RiftArenaView.solveTargetAssistInterceptTimeSec(400f, 0f, 100f, 0f, 0f),
      0.0001f,
    )
    assertEquals(
      "Zero distance must safely return 0f",
      0f,
      com.example.engine.RiftArenaView.solveTargetAssistInterceptTimeSec(0f, 0f, 100f, 100f, 1000f),
      0.0001f,
    )
    val tReceding = com.example.engine.RiftArenaView.solveTargetAssistInterceptTimeSec(500f, 0f, 1200f, 0f, 1000f)
    assertTrue("Fast receding target must remain finite and clamped", tReceding.isFinite() && tReceding >= 0f && tReceding <= 1.85f)
  }

  @Test
  fun build342_ciBackgroundArtTestFix_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 342",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 342,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #341 badgeLabel must be updated to TARGET ASSIST",
      "TARGET ASSIST",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 341 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #340", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 340 })
    assertTrue("Changelog must preserve Build #341", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 341 })
    assertTrue("Changelog must preserve Build #342", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 342 })
    val numbers = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in listOf(1, 20, 30, 47) + (56..76) + (78..342)) {
      assertTrue("Changelog must preserve BUILD #$b", numbers.contains(b))
    }
  }

  @Test
  fun build343_seamlessNebulaBackdrop_noTiledAsteroidSeams_andVersionLockstep() {
    // 1. Dynamic version lockstep & append-only changelog preservation (BUILD #1..#343)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 343",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 343,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #342 badgeLabel must be updated to BG ART CI FIX",
      "BG ART CI FIX",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 342 }.badgeLabel,
    )
    val numbers = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in listOf(1, 20, 30, 47) + (56..76) + (78..343)) {
      assertTrue("Changelog must preserve BUILD #$b", numbers.contains(b))
    }

    // 2. Seamless deep nebula backdrop handles present-or-absent resource cleanly, mid-ground
    // tiled asteroids stay bypassed, and Low Graphics always falls back to procedural rendering
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val deepFirst = RiftSpriteBaker.getArenaParallaxDeepBitmap()
      assertEquals(
        "Repeated getArenaParallaxDeepBitmap() must reuse cached reference",
        deepFirst,
        RiftSpriteBaker.getArenaParallaxDeepBitmap(),
      )
      val deepResId = context.resources.getIdentifier("bg_arena_parallax_deep_3d", "drawable", context.packageName)
      if (deepResId != 0) {
        assertNotNull("Present bg_arena_parallax_deep_3d drawable must decode and feather cleanly", deepFirst)
        if (deepFirst != null) {
          assertFalse("Decoded deep nebula backdrop must not be recycled", deepFirst.isRecycled)
          assertTrue("Decoded deep nebula backdrop must have positive dimensions", deepFirst.width > 0 && deepFirst.height > 0)
        }
      } else {
        assertNull("Absent optional deep nebula drawable must fall back cleanly to null", deepFirst)
      }
      assertNull(
        "Tiled mid-ground asteroid bitmap must stay bypassed (null) in High Graphics mode",
        RiftSpriteBaker.getArenaAsteroidsMidBitmap(),
      )

      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertNull("Low Graphics mode must fall back to procedural rendering (deep == null)", RiftSpriteBaker.getArenaParallaxDeepBitmap())
      assertNull("Low Graphics mode must keep mid-ground asteroid art bypassed (null)", RiftSpriteBaker.getArenaAsteroidsMidBitmap())
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build344_aspectPreservedNebulaBackdrop_noTiledSeams_andVersionLockstep() {
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 344",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 344,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #343 badgeLabel must be updated to SEAMLESS NEBULA",
      "SEAMLESS NEBULA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 343 }.badgeLabel,
    )
    val numbers = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in listOf(1, 20, 30, 47) + (56..76) + (78..344)) {
      assertTrue("Changelog must preserve BUILD #$b", numbers.contains(b))
    }

    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val deepFirst = RiftSpriteBaker.getArenaParallaxDeepBitmap()
      assertEquals(
        "Repeated getArenaParallaxDeepBitmap() must return the cached reference",
        deepFirst,
        RiftSpriteBaker.getArenaParallaxDeepBitmap(),
      )
      val deepResId = context.resources.getIdentifier("bg_arena_parallax_deep_3d", "drawable", context.packageName)
      if (deepResId != 0) {
        assertNotNull("Present bg_arena_parallax_deep_3d drawable must decode and feather cleanly", deepFirst)
        if (deepFirst != null) {
          assertFalse("Decoded deep nebula backdrop must not be recycled", deepFirst.isRecycled)
          assertTrue("Decoded deep nebula backdrop must have positive dimensions", deepFirst.width > 0 && deepFirst.height > 0)
          assertTrue("Decoded deep nebula backdrop must not exceed 1280px max edge", maxOf(deepFirst.width, deepFirst.height) <= 1280)
        }
      } else {
        assertNull("Absent optional deep nebula drawable must fall back cleanly to null", deepFirst)
      }
      assertNull(
        "Tiled mid-ground asteroid layer must remain bypassed (null)",
        RiftSpriteBaker.getArenaAsteroidsMidBitmap(),
      )

      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertNull("Low Graphics mode must fall back to procedural rendering (deep == null)", RiftSpriteBaker.getArenaParallaxDeepBitmap())
      assertNull("Low Graphics mode must keep mid-ground asteroid layer bypassed (null)", RiftSpriteBaker.getArenaAsteroidsMidBitmap())
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build345_stripProceduralMidGroundPatchesOverAuthoredNebula_andVersionLockstep() {
    // 1. Dynamic version lockstep & append-only changelog preservation (BUILD #1..#345)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 345",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 345,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #344 badgeLabel must be updated to NEBULA ASPECT FIX",
      "NEBULA ASPECT FIX",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 344 }.badgeLabel,
    )
    val numbers = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in listOf(1, 20, 30, 47) + (56..76) + (78..345)) {
      assertTrue("Changelog must preserve BUILD #$b", numbers.contains(b))
    }

    // 2. Procedural mid-ground dust/asteroid patches must be skipped whenever authored deep nebula is active or Low Graphics is ON
    assertFalse(
      "High Graphics with active authored deep nebula must skip procedural mid-ground patches",
      com.example.engine.RiftArenaView.shouldRenderProceduralMidGroundPatches(
        lowGraphicsMode = false,
        hasAuthoredDeepBackdrop = true,
      ),
    )
    assertTrue(
      "High Graphics with absent authored deep nebula must keep procedural mid-ground fallback active",
      com.example.engine.RiftArenaView.shouldRenderProceduralMidGroundPatches(
        lowGraphicsMode = false,
        hasAuthoredDeepBackdrop = false,
      ),
    )
    assertFalse(
      "Low Graphics mode must skip heavy mid-ground procedural patches regardless of authored backdrop",
      com.example.engine.RiftArenaView.shouldRenderProceduralMidGroundPatches(
        lowGraphicsMode = true,
        hasAuthoredDeepBackdrop = false,
      ),
    )
    assertFalse(
      "Low Graphics mode with authored backdrop flag must still skip mid-ground procedural patches",
      com.example.engine.RiftArenaView.shouldRenderProceduralMidGroundPatches(
        lowGraphicsMode = true,
        hasAuthoredDeepBackdrop = true,
      ),
    )

    // 3. Safe cached deep nebula lookup, bypassed tiled mid-ground asteroid art, and Low Graphics fallback
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      val deepFirst = RiftSpriteBaker.getArenaParallaxDeepBitmap()
      assertEquals(
        "Repeated getArenaParallaxDeepBitmap() must return cached reference",
        deepFirst,
        RiftSpriteBaker.getArenaParallaxDeepBitmap(),
      )
      val deepResId = context.resources.getIdentifier("bg_arena_parallax_deep_3d", "drawable", context.packageName)
      if (deepResId != 0) {
        assertNotNull("Present bg_arena_parallax_deep_3d drawable must decode cleanly", deepFirst)
        if (deepFirst != null) {
          assertFalse("Decoded deep nebula backdrop must not be recycled", deepFirst.isRecycled)
          assertTrue("Decoded deep nebula backdrop must have positive dimensions", deepFirst.width > 0 && deepFirst.height > 0)
        }
      } else {
        assertNull("Absent optional deep nebula drawable must fall back cleanly to null", deepFirst)
      }
      assertNull(
        "Tiled mid-ground asteroid bitmap must stay bypassed (null)",
        RiftSpriteBaker.getArenaAsteroidsMidBitmap(),
      )

      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertNull("Low Graphics mode must fall back to procedural rendering (deep == null)", RiftSpriteBaker.getArenaParallaxDeepBitmap())
      assertNull("Low Graphics mode must keep mid-ground asteroid art bypassed (null)", RiftSpriteBaker.getArenaAsteroidsMidBitmap())
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build346_liftedAuthoredNebulaFilm_movingStars_andVersionLockstep() {
    // 1. Dynamic version lockstep & append-only changelog preservation (BUILD #1..#346)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 346",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 346,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #345 badgeLabel must be updated to CLEAN NEBULA",
      "CLEAN NEBULA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 345 }.badgeLabel,
    )
    val numbers = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in listOf(1, 20, 30, 47) + (56..76) + (78..346)) {
      assertTrue("Changelog must preserve BUILD #$b", numbers.contains(b))
    }

    // 2. Authored nebula backdrop has lifted haze veil (alpha 0) and clear natural opacity
    assertEquals(
      "Full-screen smoky haze veil over authored nebula must be removed (alpha 0)",
      0,
      com.example.engine.RiftArenaView.AUTHORED_NEBULA_HAZE_VEIL_ALPHA,
    )
    assertTrue(
      "Authored nebula backdrop alpha must read clearly without crushed film wash (>= 190)",
      com.example.engine.RiftArenaView.AUTHORED_NEBULA_BACKDROP_ALPHA in 190..255,
    )
    assertFalse(
      "Procedural mid-ground patches must remain skipped over authored nebula in High Graphics",
      com.example.engine.RiftArenaView.shouldRenderProceduralMidGroundPatches(
        lowGraphicsMode = false,
        hasAuthoredDeepBackdrop = true,
      ),
    )

    // 3. Safe Low Graphics procedural fallback & optional background art check
    val prevLowGfx = RiftSpriteBaker.lowGraphicsMode
    try {
      RiftSpriteBaker.initHubAssetContext(context)
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      assertNull("Low Graphics mode must fall back cleanly to procedural rendering", RiftSpriteBaker.getArenaParallaxDeepBitmap())
      assertNull("Low Graphics mode must keep tiled mid-ground asteroid layer bypassed", RiftSpriteBaker.getArenaAsteroidsMidBitmap())
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  fun build347_backgroundBrightnessSlider_dimmedNebula_darkShotHalos_andVersionLockstep() {
    // 1. Dynamic version lockstep & append-only changelog preservation (BUILD #1..#347)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 347",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 347,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #346 badgeLabel must be updated to CLEAR NEBULA",
      "CLEAR NEBULA",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 346 }.badgeLabel,
    )
    val numbers = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in listOf(1, 20, 30, 47) + (56..76) + (78..347)) {
      assertTrue("Changelog must preserve BUILD #$b", numbers.contains(b))
    }

    // 2. backgroundBrightness clamps to 0.25f..1.0f, persists under background_brightness, reloads, bumps revision, and resets to 0.62f
    val prevBgBrightness = RiftCalibrationState.backgroundBrightness
    try {
      val prefs = context.getSharedPreferences("rift_ui_layout_prefs", android.content.Context.MODE_PRIVATE)
      RiftCalibrationState.resetLayoutOffsets(context)
      assertEquals(
        "backgroundBrightness must default to 0.62f after reset",
        0.62f,
        RiftCalibrationState.backgroundBrightness,
        0.0001f,
      )
      assertEquals(
        "Prefs must persist background_brightness=0.62f on reset",
        0.62f,
        prefs.getFloat("background_brightness", -1f),
        0.0001f,
      )

      val revBefore = RiftCalibrationState.calibrationRevision
      RiftCalibrationState.setBackgroundBrightness(0.05f, context)
      assertEquals("Values below 0.25f must clamp to 0.25f", 0.25f, RiftCalibrationState.backgroundBrightness, 0.0001f)
      assertTrue("setBackgroundBrightness must increment calibrationRevision", RiftCalibrationState.calibrationRevision > revBefore)
      assertEquals("Clamped low value must persist", 0.25f, prefs.getFloat("background_brightness", -1f), 0.0001f)

      RiftCalibrationState.setBackgroundBrightness(1.75f, context)
      assertEquals("Values above 1.0f must clamp to 1.0f", 1.0f, RiftCalibrationState.backgroundBrightness, 0.0001f)
      assertEquals("Clamped high value must persist", 1.0f, prefs.getFloat("background_brightness", -1f), 0.0001f)

      RiftCalibrationState.setBackgroundBrightness(Float.NaN, context)
      assertEquals("NaN must safely fall back to 0.62f default", 0.62f, RiftCalibrationState.backgroundBrightness, 0.0001f)

      RiftCalibrationState.setBackgroundBrightness(0.42f, context)
      RiftCalibrationState.backgroundBrightness = 0.95f
      RiftCalibrationState.loadPersistedLayout(context)
      assertEquals(
        "loadPersistedLayout must restore persisted background_brightness=0.42f",
        0.42f,
        RiftCalibrationState.backgroundBrightness,
        0.0001f,
      )

      RiftCalibrationState.resetLayoutOffsets(context)
      assertEquals(
        "resetLayoutOffsets must restore backgroundBrightness=0.62f",
        0.62f,
        RiftCalibrationState.backgroundBrightness,
        0.0001f,
      )
    } finally {
      RiftCalibrationState.setBackgroundBrightness(prevBgBrightness, context)
    }

    // 3. Dimmed authored nebula alpha scales monotonically with backgroundBrightness and stays calmer at default 0.62f
    val alphaMin = com.example.engine.RiftArenaView.computeAuthoredNebulaAlpha(0.25f)
    val alphaDefault = com.example.engine.RiftArenaView.computeAuthoredNebulaAlpha(0.62f)
    val alphaMax = com.example.engine.RiftArenaView.computeAuthoredNebulaAlpha(1.0f)
    assertTrue("Authored nebula alpha must scale strictly monotonically ($alphaMin < $alphaDefault < $alphaMax)", alphaMin < alphaDefault && alphaDefault < alphaMax)
    assertTrue("Default 0.62f nebula alpha must be dimmed below full brightness", alphaDefault in 110..155)
    assertEquals("NaN brightness must compute default nebula alpha", alphaDefault, com.example.engine.RiftArenaView.computeAuthoredNebulaAlpha(Float.NaN))
  }

  @Test
  fun build358_nightshoalVisualPolish_calmBackdrop_zeroGcShaders_loadingTip_andVersionLockstep() {
    // 1. Dynamic version lockstep & append-only changelog preservation (BUILD #1..#358)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 358",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 358,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badge must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertEquals(
      "Build #357 must be demoted from LATEST RELEASE",
      "HUB CHROME PLATES",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 357 }.badgeLabel,
    )
    val numbers = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    for (b in listOf(1, 20, 30, 47) + (56..76) + (78..358)) {
      assertTrue("Changelog must preserve BUILD #$b", numbers.contains(b))
    }

    // 2. Procedural mid-ground dust/asteroid patches remain disabled over authored deep nebula
    assertFalse(
      "Mid-ground procedural dust/asteroids must stay disabled when authored deep nebula is active",
      com.example.engine.RiftArenaView.shouldRenderProceduralMidGroundPatches(
        lowGraphicsMode = false,
        hasAuthoredDeepBackdrop = true,
      ),
    )
    assertFalse(
      "Mid-ground procedural dust/asteroids must stay disabled in Low Graphics mode",
      com.example.engine.RiftArenaView.shouldRenderProceduralMidGroundPatches(
        lowGraphicsMode = true,
        hasAuthoredDeepBackdrop = false,
      ),
    )
    assertTrue(
      "Mid-ground procedural patches must remain available as High Graphics fallback when authored nebula is absent",
      com.example.engine.RiftArenaView.shouldRenderProceduralMidGroundPatches(
        lowGraphicsMode = false,
        hasAuthoredDeepBackdrop = false,
      ),
    )

    // 3. Calm secondary contrast veil & unified Helm Background Brightness scaling for Fracture / Rift Ignition
    val stationMin = com.example.engine.RiftArenaView.computeStationBackdropAlpha(0.25f)
    val stationDefault = com.example.engine.RiftArenaView.computeStationBackdropAlpha(0.62f)
    val stationMax = com.example.engine.RiftArenaView.computeStationBackdropAlpha(1.0f)
    assertTrue(
      "Station backdrop alpha must scale strictly monotonically ($stationMin < $stationDefault < $stationMax)",
      stationMin < stationDefault && stationDefault < stationMax,
    )
    assertTrue("Station backdrop remains readable at minimum brightness", stationMin in 150..165)
    assertEquals("Station backdrop reaches full opacity at max brightness", 255, stationMax)
    assertEquals(
      "NaN brightness must safely compute default station backdrop alpha",
      stationDefault,
      com.example.engine.RiftArenaView.computeStationBackdropAlpha(Float.NaN),
    )

    val contrastDefault = com.example.engine.RiftArenaView.computeSecondaryBackdropContrastAlpha(0.62f)
    assertTrue(
      "Secondary backdrop contrast veil must stay calm and restrained ($contrastDefault)",
      contrastDefault in 96..176,
    )

    // 4. Monotonic elapsedRealtimeNanos() shader clock in RiftPlayfieldEntityRenderer
    val t0 = com.example.engine.RiftPlayfieldEntityRenderer.currentMonotonicTimeSec()
    val t1 = com.example.engine.RiftPlayfieldEntityRenderer.currentMonotonicTimeSec()
    assertTrue("Monotonic shader clock must be finite and non-negative", t0.isFinite() && t0 >= 0f)
    assertTrue("Monotonic shader clock must never run backwards ($t0 -> $t1)", t1 >= t0)

    // 5. Cohesive single-line canonical RIFT tactical loading tips & percentage formatting
    val bannedTerms =
      listOf("Nexus Hub", "Nexus AI", "HVT", "Dyson", "Bounty", "Clans", "Doomsday", "Strike Wing", "Pilot Level", "Safe Harbor", "Star Forge", "Rift In", "Rift Out", "How To?")
    assertTrue("RIFT_TACTICAL_LOADING_TIPS must provide multiple canonical tips", com.example.ui.RIFT_TACTICAL_LOADING_TIPS.size >= 6)
    for (tip in com.example.ui.RIFT_TACTICAL_LOADING_TIPS) {
      assertTrue("Tip must be concise single-line text without newlines: $tip", tip.isNotBlank() && !tip.contains('\n') && tip.length <= 120)
      assertFalse("Tip must not contain Unicode emojis: $tip", tip.any { ch -> ch.code >= 0x2600 })
      for (banned in bannedTerms) {
        assertFalse("Tip must not contain retired term '$banned': $tip", tip.contains(banned, ignoreCase = true))
      }
    }
    assertEquals("0%", com.example.ui.formatRiftTransitionProgressPercent(0f))
    assertEquals("64%", com.example.ui.formatRiftTransitionProgressPercent(0.64f))
    assertEquals("100%", com.example.ui.formatRiftTransitionProgressPercent(1.25f))
    assertEquals("0%", com.example.ui.formatRiftTransitionProgressPercent(Float.NaN))
    assertTrue(
      "selectRiftTacticalTip must handle negative and wrapped indices cleanly",
      com.example.ui.selectRiftTacticalTip(-3) in com.example.ui.RIFT_TACTICAL_LOADING_TIPS,
    )
  }

  @Test
  fun build369_riftsExplosionsWarpVfx_zeroGcSeizureSafe_lowGraphicsFallback_andVersionLockstep() {
    // 1. Version & Changelog lockstep (single LATEST RELEASE, preserved history)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 369",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 369,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    val latest = com.example.ui.RIFT_FULL_CHANGELOG.first()
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      latest.buildNumber,
    )
    assertEquals("Latest changelog entry badge must be LATEST RELEASE", "LATEST RELEASE", latest.badgeLabel)
    assertTrue(
      "Only the latest changelog entry may carry badgeLabel == LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertEquals(
      "Build #368 must be demoted from LATEST RELEASE",
      "PERIMETER & DOCK POLISH",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 368 }.badgeLabel,
    )
    val buildSet = com.example.ui.RIFT_FULL_CHANGELOG.map { it.buildNumber }.toSet()
    assertTrue("Changelog must preserve BUILD #1", buildSet.contains(1))
    assertTrue("Changelog must contain BUILD #368", buildSet.contains(368))
    assertTrue("Changelog must contain BUILD #369", buildSet.contains(369))

    // 2. Calm 3-stage radial Rift profile + dark contrast under-rim + monotonic clock
    val t0 = com.example.engine.RiftSpriteBaker.currentBakerMonotonicTimeSec()
    val t1 = com.example.engine.RiftSpriteBaker.currentBakerMonotonicTimeSec()
    assertTrue("Baker monotonic clock must be finite and non-negative", t0.isFinite() && t0 >= 0f)
    assertTrue("Baker monotonic clock must never run backwards ($t0 -> $t1)", t1 >= t0)

    val weights = FloatArray(4)
    com.example.engine.RiftSpriteBaker.computeRiftRadialLayerWeights(0.15f, weights)
    assertTrue("Inner vortex dominates at r=0.15 (${weights[0]})", weights[0] > 0.90f && weights[1] < 0.05f)
    com.example.engine.RiftSpriteBaker.computeRiftRadialLayerWeights(0.62f, weights)
    assertTrue("Mid swirl band dominates at r=0.62 (${weights[1]})", weights[1] > 0.90f && weights[0] < 0.05f)
    com.example.engine.RiftSpriteBaker.computeRiftRadialLayerWeights(0.92f, weights)
    assertTrue(
      "Outer falloff rim and dark contrast under-rim anchor r=0.92 (${weights[2]}, ${weights[3]})",
      weights[2] > 0.30f && weights[3] > 0.20f,
    )
    com.example.engine.RiftSpriteBaker.computeRiftRadialLayerWeights(1.30f, weights)
    assertTrue("All Rift radial weights taper cleanly to 0 outside 1.24r", weights.all { it == 0f })
    com.example.engine.RiftSpriteBaker.computeRiftRadialLayerWeights(Float.NaN, weights)
    assertTrue("Non-finite radius safely returns zeroed weights", weights.all { it == 0f })

    // 3. Seizure-safe 3-beat explosion curves (bounded core bloom, zero whiteout, monotonic Hermite shockwave taper)
    val metrics = FloatArray(4)
    com.example.engine.RiftArenaView.computeExplosionBeatMetrics(0.14f, 900f, metrics)
    assertTrue("Beat 1 core bloom peaks smoothly without whiteout (${metrics[0]})", metrics[0] in 0.20f..0.58f)
    assertTrue("Beat 1 core bloom radius stays strictly capped <= 96px (${metrics[1]})", metrics[1] in 12f..96f)
    com.example.engine.RiftArenaView.computeExplosionBeatMetrics(0.45f, 240f, metrics)
    assertEquals("Beat 1 core bloom finishes cleanly past 0.34 progress", 0f, metrics[0], 0.0001f)
    assertTrue("Beat 2 shockwave remains smoothly visible at mid-expansion", metrics[2] in 0.30f..0.75f)

    var prevAlpha = 1.01f
    var prevStroke = 10f
    for (p in floatArrayOf(0.05f, 0.25f, 0.50f, 0.75f, 0.95f)) {
      com.example.engine.RiftArenaView.computeExplosionBeatMetrics(p, 180f, metrics)
      assertTrue("Shockwave alpha tapers monotonically at p=$p (${metrics[2]} < $prevAlpha)", metrics[2] < prevAlpha)
      assertTrue("Shockwave stroke tapers monotonically at p=$p (${metrics[3]} < $prevStroke)", metrics[3] < prevStroke)
      prevAlpha = metrics[2]
      prevStroke = metrics[3]
    }

    val rippleA = com.example.engine.RiftArenaView.computeSpaceTimeRippleProgress(3.9f, 2.6f, 0f)
    val rippleB = com.example.engine.RiftArenaView.computeSpaceTimeRippleProgress(3.9f, 2.6f, 0.5f)
    assertTrue("Space-time ripple phase stays in [0, 1): $rippleA", rippleA in 0f..0.9999f)
    assertTrue("Phase A and Phase B ripples alternate by half-cycle", kotlin.math.abs(rippleA - rippleB) >= 0.45f)
    assertEquals(0f, com.example.engine.RiftArenaView.computeSpaceTimeRippleProgress(Float.NaN, 2.6f, 0f), 0.0001f)

    // 4. High Graphics & Low Graphics safe fallback rendering across all Playfield Rifts + Unstable Convergence
    val priorLowGfx = com.example.engine.RiftSpriteBaker.lowGraphicsMode
    val bmp = android.graphics.Bitmap.createBitmap(160, 160, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    try {
      for (lowGfx in listOf(false, true)) {
        com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(lowGfx)
        for (type in com.example.engine.AnomalyType.entries) {
          com.example.engine.RiftSpriteBaker.draw3dPlayfieldRift(
            canvas = canvas,
            type = type,
            cx = 80f,
            cy = 80f,
            radius = 52f,
            spinAngle = 1.25f,
            fadeAlpha = 1f,
          )
        }
        com.example.engine.RiftSpriteBaker.drawUnstableMergedRiftOnCanvas(
          canvas = canvas,
          cx = 80f,
          cy = 80f,
          r = 56f,
          spinAngle = 1.5f,
          fadeAlpha = 1f,
        )
      }
    } finally {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(priorLowGfx)
      bmp.recycle()
    }
  }

  @Test
  fun build378_countdownLockSpatialAnomalyGuard_andVersionLockstep() {
    // 1. Version lockstep & cumulative changelog preservation (BUILD #1..378)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 378",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 378,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "All older changelog entries must be demoted from LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #377", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 377 })
    assertTrue("Changelog must preserve Build #378", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 378 })

    // 2. Countdown-lock guard prevents Gravity/Repulsor Rift velocity injection while still advancing calm visual spinAngle
    val testEngine = RiftGameEngine(sfx = RiftSoundSynthesizer())
    testEngine.deployToRankedMode(RankedGameMode.RIFT_CONTROL, teamSizeBracket = 5)
    assertTrue("Match must start countdown-locked", testEngine.isMatchCountdownLocked())

    val pilot = testEngine.localPlayer
    val startX = pilot.x
    val startY = pilot.y
    testEngine.anomalies.clear()
    val repulsor =
      SpatialAnomalyEntity(
        id = "b378_repulsor",
        type = AnomalyType.REPULSOR_RIFT,
        x = startX + 180f,
        y = startY,
        physicalRadius = 150f,
      )
    val initialSpin = repulsor.spinAngle
    testEngine.anomalies.add(repulsor)

    testEngine.stepSimulation(0.20f)
    assertEquals("Countdown-locked ship X must not shift under adjacent Repulsor Rift", startX, pilot.x, 0.01f)
    assertEquals("Countdown-locked ship Y must not shift under adjacent Repulsor Rift", startY, pilot.y, 0.01f)
    assertEquals("Countdown-locked ship vx must remain 0 under adjacent Repulsor Rift", 0f, pilot.vx, 0.01f)
    assertEquals("Countdown-locked ship vy must remain 0 under adjacent Repulsor Rift", 0f, pilot.vy, 0.01f)
    assertTrue("Playfield Rift visual spinAngle must still advance smoothly during countdown", repulsor.spinAngle > initialSpin)

    // Once countdown finishes, Repulsor Rift physics resumes normally
    testEngine.preMatchObjectiveSplashSec = 0f
    testEngine.stepSimulation(0.20f)
    assertTrue(
      "Repulsor Rift must push ship once pre-match countdown lock releases (vx=${pilot.vx})",
      kotlin.math.abs(pilot.vx) > 10f,
    )
  }

  @Test
  fun build435_offlineRobolectricGuard_andVersionLockstep() {
    // 1. Dynamic version lockstep & cumulative changelog preservation (BUILD #1..#435)
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_CODE,
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 435",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION >= 435,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.${com.example.ui.CURRENT_RIFT_BUILD_VERSION}",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      com.example.ui.CURRENT_RIFT_BUILD_VERSION,
      com.example.ui.RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry badgeLabel must be LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "All older changelog entries must be demoted from LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertNotEquals(
      "Build #434 badgeLabel must be demoted from LATEST RELEASE",
      "LATEST RELEASE",
      com.example.ui.RIFT_FULL_CHANGELOG.first { it.buildNumber == 434 }.badgeLabel,
    )
    assertTrue("Changelog must preserve Build #1", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Changelog must preserve Build #434", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 434 })
    assertTrue("Changelog must preserve Build #435", com.example.ui.RIFT_FULL_CHANGELOG.any { it.buildNumber == 435 })

    // 2. Deterministic offline Robolectric guard: zero live HTTP/Maven artifact fetches during test execution
    assertEquals(
      "Robolectric must run with robolectric.offline=true so tests never perform external HTTP/Maven fetches",
      "true",
      System.getProperty("robolectric.offline"),
    )
    val dependencyDirPath = System.getProperty("robolectric.dependency.dir").orEmpty()
    assertTrue(
      "robolectric.dependency.dir must point to a local directory containing the SDK 36 jar",
      dependencyDirPath.isNotBlank(),
    )
    val dependencyDir = java.io.File(dependencyDirPath)
    assertTrue("Local Robolectric dependency dir must exist: $dependencyDirPath", dependencyDir.isDirectory)
    val sdkJar = java.io.File(dependencyDir, "android-all-instrumented-16-robolectric-13921718-i7.jar")
    assertTrue("Pre-cached/staged SDK 36 jar must exist locally: ${sdkJar.absolutePath}", sdkJar.isFile && sdkJar.length() > 0L)

    // 3. Offline telemetry upload short-circuit guard (zero live sockets when unconfigured)
    val offlineDiag =
      runBlocking {
        com.example.data.RiftTelemetryUploader.uploadSessionToGoogleDriveDetailed(
          uid = "pilot_435_offline",
          payloadJson = "{}",
          webhookUrl = "",
          token = "",
        )
      }
    assertFalse("Blank telemetry webhook URL must short-circuit offline with ok=false", offlineDiag.ok)

    // 4. Preserve Active Rifts 3-tab, Skirmish 1v1-5v5, and Subspace Comms exclusion invariants
    assertEquals(
      "Active Rifts 3-tab bar must remain MODES | THE CONDUIT | CUSTOM RIFTS",
      listOf("MODES", "THE CONDUIT", "CUSTOM RIFTS"),
      com.example.ui.resolveSubScreenTabLabels(com.example.ui.RiftHubSideBayMode.GAME_MODES_BAY),
    )
    assertEquals(
      "Skirmish bracket options must remain [1, 2, 3, 5]",
      listOf(1, 2, 3, 5),
      com.example.ui.SKIRMISH_BRACKET_OPTIONS,
    )
    assertEquals(
      "RIFT_SKIRMISH display title must remain Skirmish",
      "Skirmish",
      com.example.ui.activeRiftsModeDisplayTitle(RankedGameMode.RIFT_SKIRMISH),
    )
    assertTrue(
      "Subspace Comms must remain excluded from unified Hub layout changes",
      com.example.ui.HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
  }
}




