package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CloudCustomGameRoom
import com.example.data.CloudSyncHealth
import com.example.data.FriendPilotEntry
import com.example.data.LivePilotState
import com.example.data.LocalPilotPrefs
import com.example.data.RiftAvailableUpdate
import com.example.data.RiftBillingManager
import com.example.data.RiftRepository
import com.example.data.RiftUpdateManager
import com.example.data.SyndicateChatMessage
import com.example.data.UgcModeration
import com.example.engine.BrickWallEntity
import com.example.engine.CustomGameConfig
import com.example.engine.CustomShipLoadoutSlot
import com.example.engine.FluxCoreOrbState
import com.example.engine.GreenCrate
import com.example.engine.InterdictorBubbleEntity
import com.example.engine.KillFeedEntry
import com.example.engine.MusicSynthArchetype
import com.example.engine.RankedGameMode
import com.example.engine.RiftArenaView
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftCodex
import com.example.engine.RiftGameEngine
import com.example.engine.RiftNexusKnowledge
import com.example.engine.RiftProgressionCatalog
import com.example.engine.RiftSoundSynthesizer
import com.example.engine.RiftSpriteBaker
import com.example.engine.RiftVisualForgeState
import com.example.engine.ShipEntity
import com.example.engine.SpatialAnomalyEntity
import com.example.engine.SyndicateCrestRecipe
import com.example.engine.WallRect
import com.example.ui.ArchiveCodexSubDeck
import com.example.ui.AuthScreen
import com.example.ui.CURRENT_RIFT_BUILD_VERSION
import com.example.ui.MatchmakingQueueStatus
import com.example.ui.MatchmakingQueueViewModel
import com.example.ui.NexusAiConsoleModal
import com.example.ui.NexusAiViewModel
import com.example.ui.NexusCoreNode
import com.example.ui.NexusHubLayoutMode
import com.example.ui.NexusStreamState
import com.example.ui.OverwatchRiftInstance
import com.example.ui.ResonanceCrestIcon
import com.example.ui.RiftCalibrationDialog
import com.example.ui.RiftChangelogModal
import com.example.ui.RiftHudOverlay
import com.example.ui.RiftViewModel
import com.example.ui.SyndicateCitadelSubDeck
import com.example.ui.UiState
import com.example.ui.extractCustomRoomCode
import com.example.ui.isPrivateCustomGame
import com.example.ui.onGoogleSignInClicked
import com.example.ui.signOut
import com.example.ui.theme.MyApplicationTheme
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.InstallStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private sealed interface StagedRiftLaunch {
  data class Ranked(
    val mode: RankedGameMode,
    val teamSizeBracket: Int,
    val sectorInstanceOverride: String? = null,
  ) : StagedRiftLaunch

  data class NewCustom(val config: CustomGameConfig) : StagedRiftLaunch

  data class ExistingCustom(val instanceId: String) : StagedRiftLaunch
}

private data class SuspendedActiveMatchSnapshot(
  val sectorTag: String,
  val activeSectorInstanceOverride: String?,
  val selectedShipId: Int,
  val selectedModeId: String,
  val mode: String,
  val activeRankedMode: RankedGameMode,
  val activeTeamSizeBracket: Int,
  val teamSize: Int,
  val isShipLockedForMatch: Boolean,
  val currentCustomGame: CustomGameConfig?,
  val arenaRadius: Float,
  val westBrigReactorX: Float,
  val eastBrigReactorX: Float,
  val westBrigGeneratorHp: Float,
  val eastBrigGeneratorHp: Float,
  val stasisBreachMatchTimerSec: Float,
  val stasisWestCaptures: Int,
  val stasisEastCaptures: Int,
  val localStasisCaptures: Int,
  val riftAlphaX: Float,
  val riftOmegaX: Float,
  val riftAlphaControlSec: Float,
  val riftOmegaControlSec: Float,
  val riftAlphaLockedBy: Int,
  val riftOmegaLockedBy: Int,
  val riftControlWestScore: Float,
  val riftControlEastScore: Float,
  val riftControlMatchTimerSec: Float,
  val skirmishRound: Int,
  val skirmishWestRoundWins: Int,
  val skirmishEastRoundWins: Int,
  val skirmishWestKills: Int,
  val skirmishEastKills: Int,
  val skirmishRoundTimerSec: Float,
  val skirmishIs1v1Escalated: Boolean,
  val skirmishAbyssalBlend: Float,
  val skirmish1v1AlertBanner: String,
  val skirmish1v1AlertTimer: Float,
  val skirmishReadyCountdownSec: Float,
  val spectatingTargetShipId: String,
  val rivalSyndicateWarTag: String,
  val fluxCoreOrbSnapshot: FluxCoreOrbState,
  val fluxCoreCarrierEntityId: String,
  val localPlayerSnapshot: ShipEntity,
  val nonRemoteShipsSnapshot: List<ShipEntity>,
  val wallsSnapshot: List<WallRect>,
  val greensSnapshot: List<GreenCrate>,
  val anomaliesSnapshot: List<SpatialAnomalyEntity>,
  val brickWallsSnapshot: List<BrickWallEntity>,
  val interdictorBubblesSnapshot: List<InterdictorBubbleEntity>,
  val killFeedSnapshot: List<KillFeedEntry>,
)

private fun captureActiveMatchSnapshot(
  engine: RiftGameEngine,
  selectedShipId: Int,
  selectedModeId: String,
): SuspendedActiveMatchSnapshot {
  return SuspendedActiveMatchSnapshot(
    sectorTag = engine.activeMatchSectorTag(),
    activeSectorInstanceOverride = engine.activeSectorInstanceOverride,
    selectedShipId = selectedShipId,
    selectedModeId = selectedModeId,
    mode = engine.mode,
    activeRankedMode = engine.activeRankedMode,
    activeTeamSizeBracket = engine.activeTeamSizeBracket,
    teamSize = engine.teamSize,
    isShipLockedForMatch = engine.isShipLockedForMatch,
    currentCustomGame = engine.currentCustomGame?.copy(),
    arenaRadius = engine.arenaRadius,
    westBrigReactorX = engine.westBrigReactorX,
    eastBrigReactorX = engine.eastBrigReactorX,
    westBrigGeneratorHp = engine.westBrigGeneratorHp,
    eastBrigGeneratorHp = engine.eastBrigGeneratorHp,
    stasisBreachMatchTimerSec = engine.stasisBreachMatchTimerSec,
    stasisWestCaptures = engine.stasisWestCaptures,
    stasisEastCaptures = engine.stasisEastCaptures,
    localStasisCaptures = engine.localStasisCaptures,
    riftAlphaX = engine.riftAlphaX,
    riftOmegaX = engine.riftOmegaX,
    riftAlphaControlSec = engine.riftAlphaControlSec,
    riftOmegaControlSec = engine.riftOmegaControlSec,
    riftAlphaLockedBy = engine.riftAlphaLockedBy,
    riftOmegaLockedBy = engine.riftOmegaLockedBy,
    riftControlWestScore = engine.riftControlWestScore,
    riftControlEastScore = engine.riftControlEastScore,
    riftControlMatchTimerSec = engine.riftControlMatchTimerSec,
    skirmishRound = engine.skirmishRound,
    skirmishWestRoundWins = engine.skirmishWestRoundWins,
    skirmishEastRoundWins = engine.skirmishEastRoundWins,
    skirmishWestKills = engine.skirmishWestKills,
    skirmishEastKills = engine.skirmishEastKills,
    skirmishRoundTimerSec = engine.skirmishRoundTimerSec,
    skirmishIs1v1Escalated = engine.skirmishIs1v1Escalated,
    skirmishAbyssalBlend = engine.skirmishAbyssalBlend,
    skirmish1v1AlertBanner = engine.skirmish1v1AlertBanner,
    skirmish1v1AlertTimer = engine.skirmish1v1AlertTimer,
    skirmishReadyCountdownSec = engine.skirmishReadyCountdownSec,
    spectatingTargetShipId = engine.spectatingTargetShipId,
    rivalSyndicateWarTag = engine.rivalSyndicateWarTag,
    fluxCoreOrbSnapshot = engine.fluxCoreOrb.copy(),
    fluxCoreCarrierEntityId = engine.fluxCoreCarrierEntityId,
    localPlayerSnapshot = engine.localPlayer.copy(),
    nonRemoteShipsSnapshot = engine.ships.filter { !it.isLocalPlayer && !it.isHuman }.map { it.copy() },
    wallsSnapshot = engine.walls.map { it.copy() },
    greensSnapshot = engine.greens.map { it.copy() },
    anomaliesSnapshot = engine.anomalies.map { it.copy() },
    brickWallsSnapshot = engine.brickWalls.map { it.copy() },
    interdictorBubblesSnapshot = engine.interdictorBubbles.map { it.copy() },
    killFeedSnapshot = engine.killFeed.map { it.copy() },
  )
}

private fun restoreActiveMatchSnapshot(
  engine: RiftGameEngine,
  snap: SuspendedActiveMatchSnapshot,
) {
  engine.isHubOverwatchActive = false
  engine.isEphemeralPracticeRift = false
  engine.practiceTutorialActive = false
  engine.practiceTutorialStepIndex = 0
  engine.practiceTutorialStepJumpFlashSec = 0f
  engine.hasJoinedMatch = true
  engine.isInLobbyStaging = true
  engine.activeSectorInstanceOverride = snap.activeSectorInstanceOverride
  engine.mode = snap.mode
  engine.activeRankedMode = snap.activeRankedMode
  engine.activeTeamSizeBracket = snap.activeTeamSizeBracket
  engine.teamSize = snap.teamSize
  engine.currentCustomGame = snap.currentCustomGame?.copy()
  engine.arenaRadius = snap.arenaRadius
  engine.westBrigReactorX = snap.westBrigReactorX
  engine.eastBrigReactorX = snap.eastBrigReactorX
  engine.westBrigRect.set(
    snap.westBrigReactorX - engine.stasisJailRadius,
    engine.westBrigReactorY - engine.stasisJailRadius,
    snap.westBrigReactorX + engine.stasisJailRadius,
    engine.westBrigReactorY + engine.stasisJailRadius,
  )
  engine.eastBrigRect.set(
    snap.eastBrigReactorX - engine.stasisJailRadius,
    engine.eastBrigReactorY - engine.stasisJailRadius,
    snap.eastBrigReactorX + engine.stasisJailRadius,
    engine.eastBrigReactorY + engine.stasisJailRadius,
  )
  engine.westBrigGeneratorHp = snap.westBrigGeneratorHp
  engine.eastBrigGeneratorHp = snap.eastBrigGeneratorHp
  engine.stasisBreachMatchTimerSec = snap.stasisBreachMatchTimerSec
  engine.stasisWestCaptures = snap.stasisWestCaptures
  engine.stasisEastCaptures = snap.stasisEastCaptures
  engine.localStasisCaptures = snap.localStasisCaptures
  engine.riftAlphaX = snap.riftAlphaX
  engine.riftOmegaX = snap.riftOmegaX
  engine.riftAlphaControlSec = snap.riftAlphaControlSec
  engine.riftOmegaControlSec = snap.riftOmegaControlSec
  engine.riftAlphaLockedBy = snap.riftAlphaLockedBy
  engine.riftOmegaLockedBy = snap.riftOmegaLockedBy
  engine.riftControlWestScore = snap.riftControlWestScore
  engine.riftControlEastScore = snap.riftControlEastScore
  engine.riftControlMatchTimerSec = snap.riftControlMatchTimerSec
  engine.skirmishRound = snap.skirmishRound
  engine.skirmishWestRoundWins = snap.skirmishWestRoundWins
  engine.skirmishEastRoundWins = snap.skirmishEastRoundWins
  engine.skirmishWestKills = snap.skirmishWestKills
  engine.skirmishEastKills = snap.skirmishEastKills
  engine.skirmishRoundTimerSec = snap.skirmishRoundTimerSec
  engine.skirmishIs1v1Escalated = snap.skirmishIs1v1Escalated
  engine.skirmishAbyssalBlend = snap.skirmishAbyssalBlend
  engine.skirmish1v1AlertBanner = snap.skirmish1v1AlertBanner
  engine.skirmish1v1AlertTimer = snap.skirmish1v1AlertTimer
  engine.skirmishReadyCountdownSec = snap.skirmishReadyCountdownSec
  engine.spectatingTargetShipId = snap.spectatingTargetShipId
  engine.rivalSyndicateWarTag = snap.rivalSyndicateWarTag
  engine.fluxCoreOrb.x = snap.fluxCoreOrbSnapshot.x
  engine.fluxCoreOrb.y = snap.fluxCoreOrbSnapshot.y
  engine.fluxCoreOrb.vx = snap.fluxCoreOrbSnapshot.vx
  engine.fluxCoreOrb.vy = snap.fluxCoreOrbSnapshot.vy
  engine.fluxCoreOrb.carrierShipId = snap.fluxCoreOrbSnapshot.carrierShipId
  engine.fluxCoreOrb.holdDurationSec = snap.fluxCoreOrbSnapshot.holdDurationSec
  engine.fluxCoreOrb.overchargeTier = snap.fluxCoreOrbSnapshot.overchargeTier
  engine.fluxCoreOrb.ejectDecelTimerSec = snap.fluxCoreOrbSnapshot.ejectDecelTimerSec
  engine.fluxCoreOrb.pickupImmunitySec = snap.fluxCoreOrbSnapshot.pickupImmunitySec
  engine.fluxCoreOrb.pulsePhase = snap.fluxCoreOrbSnapshot.pulsePhase
  engine.fluxCoreCarrierEntityId = snap.fluxCoreCarrierEntityId

  val lp = engine.localPlayer
  val sp = snap.localPlayerSnapshot
  engine.isShipLockedForMatch = false
  engine.switchLocalPlayerShip(sp.shipId, forceFromHangar = true)
  engine.isShipLockedForMatch = snap.isShipLockedForMatch
  lp.callsign = sp.callsign
  lp.syndicateTag = sp.syndicateTag
  lp.armadaName = sp.armadaName
  lp.freq = sp.freq
  lp.x = sp.x
  lp.y = sp.y
  lp.vx = sp.vx
  lp.vy = sp.vy
  lp.angle = sp.angle
  lp.weaponAngle = sp.weaponAngle
  lp.independentAimActive = sp.independentAimActive
  lp.flux = sp.flux
  lp.maxFlux = sp.maxFlux
  lp.bounty = sp.bounty
  lp.kills = sp.kills
  lp.deaths = sp.deaths
  lp.gunTimer = sp.gunTimer
  lp.bombTimer = sp.bombTimer
  lp.empTimer = sp.empTimer
  lp.respawnTimer = sp.respawnTimer
  lp.deathX = sp.deathX
  lp.deathY = sp.deathY
  lp.afterburning = false
  lp.multifireOn = sp.multifireOn
  lp.repels = sp.repels
  lp.specialWeaponType = sp.specialWeaponType
  lp.specialWeaponCharges = sp.specialWeaponCharges
  lp.specialWeaponStacks = sp.specialWeaponStacks
  lp.multiShotCharges = sp.multiShotCharges
  lp.hasBouncingBulletsUpgrade = sp.hasBouncingBulletsUpgrade
  lp.speedOverchargeStacks = sp.speedOverchargeStacks
  lp.thrustOverchargeStacks = sp.thrustOverchargeStacks
  lp.rechargeOverchargeStacks = sp.rechargeOverchargeStacks
  lp.turnOverchargeStacks = sp.turnOverchargeStacks
  lp.maxFluxOverchargeStacks = sp.maxFluxOverchargeStacks
  lp.sniperOverchargeReady = sp.sniperOverchargeReady
  lp.isCloaked = sp.isCloaked
  lp.rocketBoostTimer = sp.rocketBoostTimer
  lp.phaseDashTimer = sp.phaseDashTimer
  lp.wasInSafeZone = sp.wasInSafeZone
  lp.inSafeZone = sp.inSafeZone
  lp.safeZoneLockoutTimer = sp.safeZoneLockoutTimer
  lp.weaponsLocked = sp.weaponsLocked
  lp.phaseShieldTimer = sp.phaseShieldTimer
  lp.canFire = sp.canFire
  lp.weaponState = sp.weaponState
  lp.blackHoleImmunityTimer = sp.blackHoleImmunityTimer
  lp.phaseRiftCooldownTimer = sp.phaseRiftCooldownTimer
  lp.safeZoneStayTimer = 0f
  lp.playfieldIdleTimer = 0f
  lp.isIdleDraining = false
  lp.matchPresenceTimeSec = sp.matchPresenceTimeSec
  lp.isInStasisBrig = sp.isInStasisBrig
  lp.deathLingerTimer = sp.deathLingerTimer
  lp.pendingRespawnBountyPenalty = sp.pendingRespawnBountyPenalty

  engine.ships.clear()
  engine.ships.add(lp)
  engine.ships.addAll(snap.nonRemoteShipsSnapshot.map { it.copy() })
  engine.walls.clear()
  engine.walls.addAll(snap.wallsSnapshot.map { it.copy() })
  engine.greens.clear()
  engine.greens.addAll(snap.greensSnapshot.map { it.copy() })
  engine.anomalies.clear()
  engine.anomalies.addAll(snap.anomaliesSnapshot.map { it.copy() })
  engine.brickWalls.clear()
  engine.brickWalls.addAll(snap.brickWallsSnapshot.map { it.copy() })
  engine.interdictorBubbles.clear()
  engine.interdictorBubbles.addAll(snap.interdictorBubblesSnapshot.map { it.copy() })
  engine.killFeed.clear()
  engine.killFeed.addAll(snap.killFeedSnapshot.map { it.copy() })
  engine.reattachRemotePilotsToRoster()
}

private const val RIFT_STARTUP_LOG_TAG = "RiftStartup"

private fun ensureSafeFirebaseInitialized(context: Context) {
  RiftApplication.installUncaughtExceptionGuard()
  RiftApplication.ensureSafeFirebaseInitialized(context)
}

private fun safeDefaultFirebaseAuth(context: Context? = null): FirebaseAuth {
  RiftApplication.installUncaughtExceptionGuard()
  if (context != null) {
    RiftApplication.ensureSafeFirebaseInitialized(context)
  }
  return try {
    Firebase.auth
  } catch (t: Throwable) {
    val appCtx =
      context?.applicationContext
        ?: context
        ?: runCatching {
            val atClass = Class.forName("android.app.ActivityThread")
            atClass.getMethod("currentApplication").invoke(null) as? Context
          }
          .getOrNull()
    if (appCtx != null) {
      RiftApplication.ensureSafeFirebaseInitialized(appCtx)
    }
    FirebaseAuth.getInstance()
  }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { auth ->
    runCatching { trySend(auth.currentUser) }
  }
  val registered =
    try {
      addAuthStateListener(listener)
      true
    } catch (t: Throwable) {
      Log.w(RIFT_STARTUP_LOG_TAG, "AuthStateListener registration skipped; using local state", t)
      trySend(runCatching { currentUser }.getOrNull())
      false
    }
  awaitClose {
    if (registered) {
      runCatching { removeAuthStateListener(listener) }
    }
  }
}

/**
 * Global 960x540 Virtual Reference Viewport Auto-Scaler:
 * Maps UI layout density to a canonical 960x540 (16:9) logical viewport so Rift Hub, side-bays,
 * modals, and HUD controls maintain identical crisp proportions across compact phones, foldables,
 * and high-res tablets (bypassScaling = true is reserved strictly for full-screen Star Forge).
 */
@Composable
fun DeviceAwareModalAutoScaler(
  bypassScaling: Boolean = false,
  content: @Composable () -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val baseDensity = LocalDensity.current
    val scaledDensity =
      if (bypassScaling) {
        remember(baseDensity.density, baseDensity.fontScale) {
          Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale.coerceAtMost(1.08f),
          )
        }
      } else {
        val widthPx =
          (if (constraints.hasBoundedWidth) constraints.maxWidth.toFloat() else with(baseDensity) { maxWidth.toPx() })
            .coerceAtLeast(1f)
        val heightPx =
          (if (constraints.hasBoundedHeight) constraints.maxHeight.toFloat() else with(baseDensity) { maxHeight.toPx() })
            .coerceAtLeast(1f)
        val virtualDensity = minOf(widthPx / 960f, heightPx / 540f).coerceAtLeast(0.5f)
        remember(virtualDensity) {
          Density(
            density = virtualDensity,
            fontScale = 1f,
          )
        }
      }
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
      content()
    }
  }
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    RiftApplication.installUncaughtExceptionGuard()
    runCatching { enableEdgeToEdge() }
      .onFailure { Log.w(RIFT_STARTUP_LOG_TAG, "enableEdgeToEdge skipped", it) }
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    ensureSafeFirebaseInitialized(this)
    runCatching {
      if (requestedOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
      }
    }.onFailure { Log.w(RIFT_STARTUP_LOG_TAG, "Landscape orientation lock skipped on restricted window", it) }
    runCatching { window?.decorView?.post { hideSystemBars() } }

    try {
      setContent {
        MyApplicationTheme {
          val ctx = LocalContext.current
          var offlineFallbackActive by remember { mutableStateOf(false) }
          val resolvedAuth =
            remember(ctx) {
              runCatching { safeDefaultFirebaseAuth(ctx) }
                .onFailure { RiftApplication.recordNonFatalStartupError("Auth init fallback", it) }
                .getOrNull()
            }
          if (resolvedAuth != null && !offlineFallbackActive) {
            AppNavigation(auth = resolvedAuth)
          } else {
            val fallbackPrefs = remember(ctx) { LocalPilotPrefs(ctx) }
            val fallbackUid =
              remember(fallbackPrefs) {
                runCatching { fallbackPrefs.getOrCreatePermanentDeviceUid() }
                  .getOrElse { "drifter_${System.currentTimeMillis()}" }
              }
            val fallbackCallsign =
              remember(fallbackPrefs) {
                runCatching { fallbackPrefs.getCallsign() }.getOrDefault("DRIFTER")
              }
            RiftArenaScreen(
              currentUserId = fallbackUid,
              initialCallsign = fallbackCallsign,
              isGoogleAuthenticated = false,
              localPrefs = fallbackPrefs,
              onSwitchAccount = { offlineFallbackActive = false },
            )
          }
        }
      }
    } catch (t: Throwable) {
      RiftApplication.recordNonFatalStartupError("MainActivity.setContent failed", t)
    }
  }

  override fun onResume() {
    super.onResume()
    runCatching { RiftSoundSynthesizer.notifyAppForegroundState(true) }
    runCatching { window?.decorView?.post { hideSystemBars() } }
  }

  override fun onPause() {
    runCatching { RiftSoundSynthesizer.notifyAppForegroundState(false) }
    super.onPause()
  }

  override fun onStop() {
    runCatching { RiftSoundSynthesizer.notifyAppForegroundState(false) }
    super.onStop()
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) {
      runCatching { window?.decorView?.post { hideSystemBars() } }
    }
  }

  private fun hideSystemBars() {
    try {
      val decor = window?.decorView ?: return
      val windowInsetsController = WindowCompat.getInsetsController(window, decor)
      windowInsetsController.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
    } catch (t: Throwable) {
      Log.w(RIFT_STARTUP_LOG_TAG, "hideSystemBars skipped", t)
    }
  }
}

@Composable
fun RiftTitleLoadingScreen(
  progress: Float,
  statusLabel: String,
) {
  val clampedProgress = progress.coerceIn(0.05f, 1.0f)
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF060D1A))
        .testTag("rift_startup_loading_screen"),
    contentAlignment = Alignment.Center,
  ) {
    // Full-bleed atmospheric backdrop fill so ultrawide phones & 4:3 tablets never show harsh letterbox bars
    Image(
      painter = painterResource(id = R.drawable.rift_title_loading),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      alpha = 0.36f,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.radialGradient(
              colors = listOf(Color(0x22060D1A), Color(0x99040914), Color(0xE602050B)),
            )
          )
    )
    // Full uncropped RIFT key art centered cleanly across any aspect ratio
    Image(
      painter = painterResource(id = R.drawable.rift_title_loading),
      contentDescription = "RIFT Loading Artwork",
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )

    // Clean plain-English bottom loading status & progress bar
    Column(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 20.dp, vertical = 14.dp)
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xDB060D1A))
          .border(
            1.dp,
            Brush.horizontalGradient(listOf(Color(0xFF00F5D4), Color(0xFFD946EF), Color(0xFF38BDF8))),
            RoundedCornerShape(10.dp),
          )
          .padding(horizontal = 14.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = statusLabel,
          color = Color(0xFFF8FAFC),
          fontSize = 10.5.sp,
          fontWeight = FontWeight.ExtraBold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
        Text(
          text = "v${BuildConfig.VERSION_NAME}",
          color = Color(0xFF00F5D4),
          fontSize = 10.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
      }
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFF0F1E36))
      ) {
        Box(
          modifier =
            Modifier.fillMaxHeight()
              .fillMaxWidth(clampedProgress)
              .clip(RoundedCornerShape(3.dp))
              .background(
                Brush.horizontalGradient(
                  listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFE879F9))
                )
              )
        )
      }
    }
  }
}

@Composable
private fun RiftUpdateAvailableBanner(
  update: RiftAvailableUpdate,
  onApplyOrDownload: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .widthIn(max = 640.dp)
        .fillMaxWidth()
        .border(
          1.2.dp,
          Brush.horizontalGradient(listOf(Color(0xFF00F5D4), Color(0xFFFACC15))),
          RoundedCornerShape(10.dp),
        )
        .testTag("rift_update_available_banner"),
    color = Color(0xF2060D1A),
    shape = RoundedCornerShape(10.dp),
    tonalElevation = 8.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).padding(end = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = "NEW RIFT UPDATE AVAILABLE // ${update.versionLabel.uppercase(Locale.US)}",
          color = Color(0xFF00F5D4),
          fontSize = 10.5.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
        Text(
          text = update.headline,
          color = Color(0xFFE2E8F0),
          fontSize = 9.5.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onApplyOrDownload,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color(0xFF00F5D4),
              contentColor = Color(0xFF030A14),
            ),
          shape = RoundedCornerShape(7.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          modifier = Modifier.height(34.dp).testTag("rift_update_banner_action_btn"),
        ) {
          Text(
            text =
              when {
                update.isPlayUpdateDownloaded -> "RESTART & UPDATE"
                update.isPlayStoreInstall -> "UPDATE ON PLAY"
                else -> "DOWNLOAD UPDATE"
              },
            fontSize = 9.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
          )
        }
        Button(
          onClick = onDismiss,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color(0xFF0E1D33),
              contentColor = Color(0xFFCBD5E1),
            ),
          border = BorderStroke(1.dp, Color(0xFF475569)),
          shape = RoundedCornerShape(7.dp),
          contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
          modifier = Modifier.height(34.dp).testTag("rift_update_banner_dismiss_btn"),
        ) {
          Text(
            text = "LATER",
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun AppNavigation(
  auth: FirebaseAuth = safeDefaultFirebaseAuth(),
) {
  val context = LocalContext.current
  remember(context) {
    ensureSafeFirebaseInitialized(context)
    true
  }
  val navScope = rememberCoroutineScope { RiftApplication.safeCoroutineExceptionHandler }
  val navCredentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }
  val localPrefs = remember(context) { LocalPilotPrefs(context) }
  val permanentDeviceUid =
    remember(localPrefs) {
      runCatching { localPrefs.getOrCreatePermanentDeviceUid() }
        .getOrElse { "drifter_${System.currentTimeMillis()}" }
    }

  val initialAuthUser = remember(auth) { runCatching { auth.currentUser }.getOrNull() }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = initialAuthUser)
  var isGuestMode by remember {
    mutableStateOf(runCatching { localPrefs.isGuestBypassEnabled() }.getOrDefault(false))
  }
  var drifterSessionEpoch by remember { mutableIntStateOf(0) }
  var showPreAuthChangelog by remember { mutableStateOf(false) }
  var isStartupAssetsReady by remember { mutableStateOf(false) }
  var startupProgress by remember { mutableFloatStateOf(0.16f) }
  var startupStatusText by remember { mutableStateOf("Loading RIFT Pilot Profile...") }

  val isPlayStoreInstall =
    remember(context) {
      runCatching { RiftUpdateManager.isInstalledFromGooglePlay(context) }.getOrDefault(false)
    }
  val appUpdateManager =
    remember(context, isPlayStoreInstall) {
      if (isPlayStoreInstall && !RiftUpdateManager.isHeadlessOrTestRuntime()) {
        runCatching { AppUpdateManagerFactory.create(context) }.getOrNull()
      } else {
        null
      }
    }
  var availableUpdate by remember { mutableStateOf<RiftAvailableUpdate?>(null) }
  var updateStatusLabel by remember { mutableStateOf("v${BuildConfig.VERSION_NAME} UP TO DATE") }
  var updateBannerDismissed by remember { mutableStateOf(false) }

  val playUpdateLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { _ -> }

  DisposableEffect(appUpdateManager) {
    if (appUpdateManager == null) {
      onDispose { }
    } else {
      val listener = InstallStateUpdatedListener { state ->
        runCatching {
          if (state.installStatus() == InstallStatus.DOWNLOADED) {
            availableUpdate =
              RiftAvailableUpdate(
                versionLabel = "Google Play Update",
                headline = "Update downloaded. Tap Restart & Update to finish installing.",
                downloadUrl = "",
                isPlayStoreInstall = true,
                isPlayUpdateDownloaded = true,
              )
            updateStatusLabel = "PLAY UPDATE READY TO INSTALL"
            updateBannerDismissed = false
          }
        }
      }
      runCatching { appUpdateManager.registerListener(listener) }
      onDispose { runCatching { appUpdateManager.unregisterListener(listener) } }
    }
  }

  val executeUpdateCheck: (Boolean, Boolean) -> Unit = { autoPromptPlay, resetDismiss ->
    navScope.launch {
      try {
        updateStatusLabel = "CHECKING FOR UPDATES..."
        val (foundUpdate, statusMsg) =
          if (isPlayStoreInstall && appUpdateManager != null) {
            RiftUpdateManager.checkAndPromptPlayStoreUpdate(
              appUpdateManager = appUpdateManager,
              launcher = playUpdateLauncher,
              autoLaunchPrompt = autoPromptPlay,
            )
          } else if (!isPlayStoreInstall) {
            RiftUpdateManager.checkDirectReleaseUpdate()
          } else {
            null to "v${BuildConfig.VERSION_NAME} UP TO DATE"
          }
        availableUpdate = foundUpdate
        updateStatusLabel = statusMsg
        if (foundUpdate != null && resetDismiss) {
          updateBannerDismissed = false
        }
      } catch (t: Throwable) {
        Log.w(RIFT_STARTUP_LOG_TAG, "Startup update check skipped", t)
        updateStatusLabel = "v${BuildConfig.VERSION_NAME} UP TO DATE"
      }
    }
  }

  val applyOrDownloadAvailableUpdate: () -> Unit = {
    val upd = availableUpdate
    when {
      upd == null -> executeUpdateCheck(true, true)
      upd.isPlayUpdateDownloaded && appUpdateManager != null -> {
        runCatching { appUpdateManager.completeUpdate() }
      }
      upd.isPlayStoreInstall && appUpdateManager != null -> {
        executeUpdateCheck(true, true)
      }
      upd.downloadUrl.isNotBlank() -> {
        runCatching { RiftUpdateManager.openExternalUpdateUrl(context, upd.downloadUrl) }
      }
    }
  }

  val handleSwitchAccount: () -> Unit = {
    runCatching {
      localPrefs.clearUnscopedCallsignOnAccountSwitch()
      localPrefs.setGuestBypassEnabled(false)
    }
    isGuestMode = false
    val cm = navCredentialManager
    if (cm != null) {
      signOut(
        credentialManager = cm,
        scope = navScope,
        onSignOutComplete = {
          runCatching {
            localPrefs.clearUnscopedCallsignOnAccountSwitch()
            localPrefs.setGuestBypassEnabled(false)
          }
          isGuestMode = false
        },
      )
    } else {
      runCatching { auth.signOut() }
    }
  }

  val user = currentUser

  LaunchedEffect(Unit) {
    try {
      // Allow ViewRootImpl to immediately commit initial frames to satisfy WMS SurfaceSyncGroup (<30ms)
      runCatching {
        withFrameNanos { }
        withFrameNanos { }
      }
      // Fire non-blocking automatic on-open update check in parallel
      executeUpdateCheck(true, false)

      val isHeadless = runCatching { RiftUpdateManager.isHeadlessOrTestRuntime() }.getOrDefault(false)
      startupProgress = 0.34f
      startupStatusText = "Preparing 2.5D Starfighters & Rift Station..."
      val prewarmUid = runCatching { auth.currentUser?.uid }.getOrNull() ?: permanentDeviceUid
      withContext(Dispatchers.Default) {
        try {
          val preferredShip = localPrefs.getPreferredShipId(prewarmUid).coerceIn(1, 10)
          val equippedTrim = localPrefs.getEquippedCosmeticId("HULL_TRIM", prewarmUid).coerceIn(0, 5)
          val activeSlotId = localPrefs.getActiveCustomSlotId(prewarmUid)
          val loadedSlot = localPrefs.getCustomShipSlot(activeSlotId, prewarmUid)
          val savedTag = localPrefs.getSyndicateTag(prewarmUid)
          RiftSpriteBaker.activeHullTrimStyle = equippedTrim
          RiftCodex.updateActiveCustomShipSlot(loadedSlot)
          RiftSpriteBaker.initHubAssetContext(context)
          RiftSpriteBaker.prewarmStartupAssets(
            activeShipId = preferredShip,
            trimStyle = equippedTrim,
            syndicateTag = savedTag,
          )
        } catch (t: Throwable) {
          Log.e(RIFT_STARTUP_LOG_TAG, "Startup sprite prewarm fallback triggered", t)
        }
      }
      startupProgress = 1.0f
      startupStatusText = "Ready to Enter Rift"
      if (!isHeadless) {
        delay(120L)
      }
    } catch (t: Throwable) {
      Log.e(RIFT_STARTUP_LOG_TAG, "Startup sequence recovered via safe fallback", t)
    } finally {
      isStartupAssetsReady = true
    }
  }

  Box(modifier = Modifier.fillMaxSize().background(Color(0xFF060D1A))) {
    if (!isStartupAssetsReady) {
      DeviceAwareModalAutoScaler(bypassScaling = false) {
        RiftTitleLoadingScreen(
          progress = startupProgress,
          statusLabel = startupStatusText,
        )
      }
      return@Box
    }
    if (user == null && !isGuestMode) {
      DeviceAwareModalAutoScaler(bypassScaling = false) {
        Box(modifier = Modifier.fillMaxSize()) {
          AuthScreen(
            onAuthSuccess = {
              isGuestMode = false
              runCatching {
                localPrefs.setGuestBypassEnabled(false)
                localPrefs.setBootToNexusHub(true)
              }
            },
            onPlayAsGuest = {
              runCatching {
                localPrefs.startFreshDrifterSession()
                localPrefs.setBootToNexusHub(true)
              }
              drifterSessionEpoch++
              isGuestMode = true
            },
            onOpenChangelog = { showPreAuthChangelog = true },
          )
          if (showPreAuthChangelog) {
            RiftChangelogModal(
              lastSeenBuild = runCatching { localPrefs.getLastSeenChangelogBuild() }.getOrDefault(0),
              onAcknowledgeAndContinue = {
                runCatching { localPrefs.setLastSeenChangelogBuild(CURRENT_RIFT_BUILD_VERSION) }
                showPreAuthChangelog = false
              },
            )
          }
        }
      }
    } else {
      LaunchedEffect(user?.uid) {
        if (user != null) {
          isGuestMode = false
          runCatching { localPrefs.setGuestBypassEnabled(false) }
        }
      }
      val uid = user?.uid ?: permanentDeviceUid
      val initialCallsign =
        runCatching {
            if (user != null) localPrefs.getCallsign(user.uid) else localPrefs.getCallsign()
          }
          .getOrDefault("DRIFTER")

      key("$uid-${user != null}-$drifterSessionEpoch") {
        RiftArenaScreen(
          currentUserId = uid,
          initialCallsign = initialCallsign,
          isGoogleAuthenticated = user != null,
          localPrefs = localPrefs,
          onSwitchAccount = handleSwitchAccount,
          updateStatusLabel = updateStatusLabel,
          hasUpdateAvailable = availableUpdate != null,
          onCheckOrApplyUpdate = applyOrDownloadAvailableUpdate,
        )
      }
    }

    val bannerUpdate = availableUpdate
    if (bannerUpdate != null && !updateBannerDismissed) {
      Box(modifier = Modifier.fillMaxSize().zIndex(45f)) {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          Box(modifier = Modifier.fillMaxSize()) {
            RiftUpdateAvailableBanner(
              update = bannerUpdate,
              onApplyOrDownload = applyOrDownloadAvailableUpdate,
              onDismiss = { updateBannerDismissed = true },
              modifier = Modifier.align(Alignment.TopCenter),
            )
          }
        }
      }
    }
  }
}

@Composable
fun RiftArenaScreen(
  currentUserId: String,
  initialCallsign: String,
  isGoogleAuthenticated: Boolean,
  localPrefs: LocalPilotPrefs = LocalPilotPrefs(LocalContext.current),
  onOpenChangelog: () -> Unit = {},
  onSwitchAccount: () -> Unit = {},
  updateStatusLabel: String = "v${BuildConfig.VERSION_NAME} UP TO DATE",
  hasUpdateAvailable: Boolean = false,
  onCheckOrApplyUpdate: () -> Unit = {},
) {
  val context = LocalContext.current
  remember(context) {
    ensureSafeFirebaseInitialized(context)
    true
  }
  val configuration = LocalConfiguration.current
  val scope = rememberCoroutineScope { RiftApplication.safeCoroutineExceptionHandler }
  val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }

  val viewModel: RiftViewModel =
    viewModel(
      key = "${currentUserId}_$isGoogleAuthenticated",
      factory =
        viewModelFactory {
          initializer {
            val repoContext = this[APPLICATION_KEY] ?: context.applicationContext ?: context
            ensureSafeFirebaseInitialized(repoContext)
            RiftViewModel(
              repository = RiftRepository(repoContext),
              currentUserId = currentUserId,
              initialCallsign = initialCallsign,
              isGoogleAuthenticated = isGoogleAuthenticated,
            )
          }
        },
    )

  val dossierState by viewModel.dossierState.collectAsStateWithLifecycle()
  val cloudProgressionJson by viewModel.cloudProgressionState.collectAsStateWithLifecycle()
  val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
  val sectorPilotsState by viewModel.sectorPilotsState.collectAsStateWithLifecycle()
  val allOnlineHumansState by viewModel.allOnlineHumansState.collectAsStateWithLifecycle()
  val sectorCombatEvents by viewModel.sectorCombatEventsState.collectAsStateWithLifecycle()
  val sectorInstanceState by viewModel.sectorInstanceState.collectAsStateWithLifecycle()
  val sectorWorldStateJson by viewModel.sectorWorldStateJson.collectAsStateWithLifecycle()
  val cloudSyncHealth by viewModel.cloudSyncHealth.collectAsStateWithLifecycle()
  val cloudSyndicatesState by viewModel.cloudSyndicatesState.collectAsStateWithLifecycle()
  val sectorCommsState by viewModel.sectorCommsState.collectAsStateWithLifecycle()
  val latestCalibBroadcast by viewModel.latestCalibrationBroadcast.collectAsStateWithLifecycle()
  val publicCustomRoomsState by viewModel.publicCustomGamesState.collectAsStateWithLifecycle()
  val cloudPublicCustomConfigs =
    remember(publicCustomRoomsState) {
      publicCustomRoomsState.mapNotNull { runCatching { it.toCustomGameConfig() }.getOrNull() }
    }

  val nexusViewModel: NexusAiViewModel = viewModel(key = "nexus_$currentUserId")
  val nexusMessages by nexusViewModel.messages.collectAsStateWithLifecycle()
  val nexusStreamState by nexusViewModel.streamState.collectAsStateWithLifecycle()
  val isNexusStreaming =
    nexusStreamState is NexusStreamState.Loading || nexusStreamState is NexusStreamState.Streaming
  val matchmakingQueueViewModel: MatchmakingQueueViewModel =
    viewModel(key = "matchmaking_${currentUserId}_$isGoogleAuthenticated")
  val matchmakingQueueState by matchmakingQueueViewModel.uiState.collectAsStateWithLifecycle()
  val isDeviceOnline by
    remember(context) {
        runCatching { com.example.data.NetworkConnectivityMonitor.observeOnlineState(context) }
          .getOrElse { kotlinx.coroutines.flow.flowOf(true) }
      }
      .collectAsStateWithLifecycle(
        initialValue =
          runCatching { com.example.data.NetworkConnectivityMonitor.isCurrentlyOnline(context) }
            .getOrDefault(true)
      )

  val lifecycleOwner = LocalLifecycleOwner.current
  val sfx = remember {
    RiftSoundSynthesizer(context.cacheDir).apply {
      runCatching {
        enabled = localPrefs.getSfxEnabled()
        setSfxVolumeLive(localPrefs.getSfxVolume())
        setMusicVolumeLive(localPrefs.getMusicVolume())
        val savedBpm = localPrefs.getMusicBpm()
        val savedPrompt = localPrefs.getMusicForgePrompt()
        val savedArchetype = MusicSynthArchetype.fromId(localPrefs.getMusicArchetypeId())
        if (savedPrompt.isNotBlank()) {
          forgeMusicFromPrompt(savedPrompt, savedBpm)
        } else {
          applyMusicArchetype(savedArchetype, overrideBpm = savedBpm)
        }
        setMusicEnabled(localPrefs.getMusicEnabled())
      }.onFailure { Log.w(RIFT_STARTUP_LOG_TAG, "Audio synthesizer startup fallback applied", it) }
    }
  }
  var sfxEnabled by remember { mutableStateOf(localPrefs.getSfxEnabled()) }
  var musicEnabled by remember { mutableStateOf(localPrefs.getMusicEnabled()) }
  var musicBpm by remember { mutableIntStateOf(sfx.musicBpm) }
  var musicVolume by remember { mutableFloatStateOf(sfx.musicVolume) }
  var sfxVolume by remember { mutableFloatStateOf(sfx.sfxVolume) }

  var showStartupWelcomePrompt by remember(currentUserId, isGoogleAuthenticated) {
    val isDrifter = !isGoogleAuthenticated || localPrefs.isGuestBypassEnabled()
    val hasLocalCareerHistory =
      !isDrifter &&
        (localPrefs.getAllTimeKills(currentUserId) > 0L ||
          localPrefs.getPvpKills(currentUserId) > 0L ||
          localPrefs.getConvergencesWon(currentUserId) > 0L ||
          localPrefs.getPeakResonance(currentUserId) > 0)
    if (hasLocalCareerHistory) {
      localPrefs.setCompletedSwornPracticeTutorial(true, currentUserId)
    }
    mutableStateOf(
      isDrifter ||
        (!hasLocalCareerHistory && !localPrefs.hasCompletedSwornPracticeTutorial(currentUserId))
    )
  }

  var currentFps by remember { mutableIntStateOf(60) }
  var frameTick by remember { mutableIntStateOf(0) }
  var toastMessage by remember {
    mutableStateOf<String?>("RIFT HUB ONLINE // SELECT RIFT TO DEPLOY")
  }
  var toastVersion by remember { mutableIntStateOf(0) }
  var unreadCommsCount by remember { mutableIntStateOf(0) }

  var bootToNexusHub by remember { mutableStateOf(true) }
  var isNexusShellOpen by remember { mutableStateOf(true) }
  var activeNexusNode by remember { mutableStateOf(NexusCoreNode.ORBITAL_HUB) }
  var hubRequestedSideBay by remember { mutableStateOf("HUB_MAIN") }
  var hubSideBayRequestNonce by remember { mutableIntStateOf(0) }
  var syndicateSubDeck by remember { mutableStateOf(SyndicateCitadelSubDeck.SYNDICATES_WARS) }
  var archiveSubDeck by remember { mutableStateOf(ArchiveCodexSubDeck.PILOT_DOSSIER) }
  var helmInitialSubDeck by remember { mutableIntStateOf(0) }
  var nexusInitialLayoutMode by remember { mutableStateOf(NexusHubLayoutMode.DECK_ONLY) }
  var showFullChangelogModal by remember { mutableStateOf(false) }
  var showExitTutorialConfirmModal by remember { mutableStateOf(false) }
  var pendingStagedLaunch by remember { mutableStateOf<StagedRiftLaunch?>(null) }
  var suspendedActiveMatch by remember { mutableStateOf<SuspendedActiveMatchSnapshot?>(null) }
  var favoriteOverwatchKey by remember {
    mutableStateOf(localPrefs.getFavoriteOverwatchRiftKey())
  }
  var userSelectedOverwatchKey by remember { mutableStateOf("") }

  var callsign by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(
      if (isGoogleAuthenticated) localPrefs.getCallsign(currentUserId) else localPrefs.getCallsign()
    )
  }
  var renamedCallsignInCurrentSession by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(false)
  }
  var needsInitialSwornCallsign by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(false)
  }
  var initialSwornCallsignDraft by remember(callsign) {
    mutableStateOf(if (callsign.equals("COMMANDER", ignoreCase = true)) "" else callsign)
  }
  var syndicateTag by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(
      if (isGoogleAuthenticated) localPrefs.getSyndicateTag(currentUserId)
      else localPrefs.getSyndicateTag()
    )
  }
  var syndicateName by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(
      if (isGoogleAuthenticated) localPrefs.getSyndicateName(currentUserId)
      else localPrefs.getSyndicateName()
    )
  }
  var selectedShipId by remember(currentUserId) {
    mutableIntStateOf(localPrefs.getBestShipId(currentUserId, 1).coerceIn(1, 10))
  }
  var hasExplicitHangarLock by remember(currentUserId, isGoogleAuthenticated) {
    mutableStateOf(false)
  }
  var selectedMode by remember {
    mutableStateOf(localPrefs.getPreferredMode().ifBlank { "SECTOR_CONVERGENCE" })
  }
  var activeCustomSlotId by remember(currentUserId) {
    mutableStateOf(localPrefs.getActiveCustomSlotId(currentUserId))
  }
  var activeCustomSlot by remember(currentUserId, activeCustomSlotId) {
    val loaded = localPrefs.getCustomShipSlot(activeCustomSlotId, currentUserId)
    RiftCodex.updateActiveCustomShipSlot(loaded)
    mutableStateOf(loaded)
  }
  var slot9BUnlocked by remember(currentUserId) {
    mutableStateOf(localPrefs.isCustomSlotUnlocked("Frame B", currentUserId))
  }
  var slot9CUnlocked by remember(currentUserId) {
    mutableStateOf(localPrefs.isCustomSlotUnlocked("Frame C", currentUserId))
  }
  var slot9DUnlocked by remember(currentUserId) {
    mutableStateOf(localPrefs.isCustomSlotUnlocked("Frame D", currentUserId))
  }
  var slot9EUnlocked by remember(currentUserId) {
    mutableStateOf(localPrefs.isCustomSlotUnlocked("Frame E", currentUserId))
  }
  var cameraZoom by remember { mutableFloatStateOf(localPrefs.getCameraZoom()) }
  var playfieldTextScale by remember {
    mutableFloatStateOf(localPrefs.getPlayfieldTextScale().coerceIn(0.75f, 1.75f))
  }
  var syndicateStatusBanner by remember { mutableStateOf<String?>(null) }
  var friendsRefreshKey by remember { mutableIntStateOf(0) }
  var syndicateChannelsRefreshKey by remember { mutableIntStateOf(0) }
  var hudDragOpenedFromHelm by remember { mutableStateOf(false) }
  var lastAppliedCloudCrestJson by remember { mutableStateOf("") }
  val blockedPilotUids = remember(currentUserId, friendsRefreshKey) {
    localPrefs.getBlockedPilotUids()
  }
  var allTimePeakSnapshot by remember(currentUserId) {
    mutableStateOf(localPrefs.getAllTimePeakBountySnapshot(currentUserId))
  }
  var pvpPeakSnapshot by remember(currentUserId) {
    mutableStateOf(localPrefs.getPvpPeakBountySnapshot(currentUserId))
  }
  var syndicateHistory by remember(currentUserId) {
    mutableStateOf(localPrefs.getSyndicateServiceHistory(currentUserId))
  }
  var shipResonancesState by remember(currentUserId) {
    mutableStateOf(localPrefs.getAllShipResonances(currentUserId))
  }

  val chatMessages = remember { mutableStateListOf<SyndicateChatMessage>() }

  fun isFrameBPurchasedNow(): Boolean =
    localPrefs.isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, currentUserId) ||
      localPrefs.isCustomSlotUnlocked("Frame B", currentUserId)

  fun isPaidSkinOwnedNow(skinId: Int): Boolean =
    skinId <= 0 || localPrefs.isCosmeticUnlocked("HULL_TRIM", skinId, 1, currentUserId)

  fun enforceLiveResonanceFrameSlotFallback(liveRes: Int, targetEngine: RiftGameEngine? = null) {
    val normId = CustomShipLoadoutSlot.normalizeSlotId(activeCustomSlotId)
    if (!RiftProgressionCatalog.isFrameSlotActive(normId, liveRes, isFrameBPurchasedNow())) {
      activeCustomSlotId = "Frame A"
      localPrefs.setActiveCustomSlotId("Frame A", currentUserId)
      val fallbackSlot = localPrefs.getCustomShipSlot("Frame A", currentUserId)
      activeCustomSlot = fallbackSlot
      RiftCodex.updateActiveCustomShipSlot(fallbackSlot)
      targetEngine?.let { eng ->
        eng.spentCustomizationPoints = fallbackSlot.totalAllocatedPoints()
        eng.syncLocalPlayerCustomShipSpec()
      }
    }
  }

  fun syncEquippedCosmeticsToEngine(targetEngine: RiftGameEngine) {
    enforceLiveResonanceFrameSlotFallback(targetEngine.liveResonance, targetEngine)
    val liveRes = targetEngine.liveResonance
    val activeSid = targetEngine.localPlayer.shipId.coerceIn(1, 10)

    val rawKillFin = localPrefs.getEquippedShipCosmeticId("KILL_FINISHER", activeSid, currentUserId).coerceIn(0, 5)
    val killFinItem = RiftProgressionCatalog.getCosmeticItem("KILL_FINISHER", rawKillFin)
    val killFin =
      when {
        rawKillFin <= 0 || killFinItem == null -> 0
        killFinItem.shardCost > 0L ->
          if (localPrefs.isShipCosmeticUnlocked("KILL_FINISHER", rawKillFin, activeSid, currentUserId)) rawKillFin else 0
        else ->
          if (RiftProgressionCatalog.isRankedCosmeticActive(killFinItem, liveRes)) rawKillFin else 0
      }

    val rawHvtHalo = localPrefs.getEquippedShipCosmeticId("HVT_HALO", activeSid, currentUserId).coerceIn(0, 4)
    val hvtHaloItem = RiftProgressionCatalog.getCosmeticItem("HVT_HALO", rawHvtHalo)
    val hvtHalo =
      when {
        rawHvtHalo <= 0 || hvtHaloItem == null -> 0
        hvtHaloItem.shardCost > 0L ->
          if (localPrefs.isShipCosmeticUnlocked("HVT_HALO", rawHvtHalo, activeSid, currentUserId)) rawHvtHalo else 0
        else ->
          if (RiftProgressionCatalog.isRankedCosmeticActive(hvtHaloItem, liveRes)) rawHvtHalo else 0
      }

    val rawHullTrim = localPrefs.getEquippedShipCosmeticId("HULL_TRIM", activeSid, currentUserId).coerceIn(0, 5)
    val hullTrim =
      if (rawHullTrim <= 0 || localPrefs.isShipCosmeticUnlocked("HULL_TRIM", rawHullTrim, activeSid, currentUserId)) {
        rawHullTrim
      } else {
        0
      }

    targetEngine.localPlayer.equippedHullSkin = hullTrim
    targetEngine.localPlayer.equippedKillFinisher = killFin
    targetEngine.localPlayer.equippedWarpStyle = 0
    targetEngine.localPlayer.equippedHvtHaloStyle = hvtHalo
    if (RiftSpriteBaker.activeHullTrimStyle != hullTrim) {
      RiftSpriteBaker.activeHullTrimStyle = hullTrim
      RiftCodex.updateActiveCustomShipSlot(activeCustomSlot)
    }
  }

  fun pushCloudProgressionNow() {
    if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled() && currentUserId.isNotBlank()) {
      val payload = localPrefs.exportCloudProgressionJson(currentUserId)
      if (payload.isNotBlank()) {
        viewModel.syncCloudPilotProgression(payload)
      }
    }
  }

  val engine = remember {
    RiftGameEngine(
      sfx = sfx,
      onStatsUpdated = {},
      onPrizeToast = { msg ->
        toastMessage = msg
        toastVersion++
      },
      onArmadaTierKill = { tierSize, bounty ->
        localPrefs.recordArmadaTierStat(tierSize, 1L, bounty, uid = currentUserId)
      },
    ).apply {
      try {
        pvpKills = localPrefs.getPvpKills(currentUserId)
        pvpDeaths = localPrefs.getPvpDeaths(currentUserId)
        pvpBountyPeak = localPrefs.getPvpBountyPeak(currentUserId)
        allTimeKills = localPrefs.getAllTimeKills(currentUserId)
        allTimeDeaths = localPrefs.getAllTimeDeaths(currentUserId)
        allTimeBountyPeak = localPrefs.getAllTimeBountyPeak(currentUserId)
        convergencesWon = localPrefs.getConvergencesWon(currentUserId)
        hvtEliminations = localPrefs.getHvtEliminations(currentUserId)
        greensCollected = localPrefs.getGreensCollected(currentUserId)
        xpFromBuffs = localPrefs.getXpFromBuffs(currentUserId).toFloat()
        xpFromDamage = localPrefs.getXpFromDamage(currentUserId).toFloat()
        xpFromAccuracy = localPrefs.getXpFromAccuracy(currentUserId).toFloat()
        xpFromBountyEarned = localPrefs.getXpFromBountyEarned(currentUserId).toFloat()
        xpFromBountyKilled = localPrefs.getXpFromBountyKilled(currentUserId).toFloat()
        pilotLevel = localPrefs.getPilotLevel(currentUserId)
        riftShards = RiftBillingManager.effectiveShardBalance(localPrefs.getRiftShards(currentUserId))
        localPrefs.setRiftShards(riftShards, currentUserId)
        liveResonance = localPrefs.getLiveResonance(currentUserId)
        peakResonance = localPrefs.getPeakResonance(currentUserId)
        loadShipResonances(localPrefs.getAllShipResonances(currentUserId), liveResonance)
        highestMilestoneLevelClaimed = localPrefs.getHighestMilestoneLevelClaimed(currentUserId)
        spentCustomizationPoints = localPrefs.getSpentCustomizationPoints(currentUserId)
        unlockedExtraSlots = localPrefs.getUnlockedExtraSlots(currentUserId)
        aiShipDesignTokens = localPrefs.getAiShipDesignTokens(currentUserId)
        this.cameraZoom = localPrefs.getCameraZoom()
        this.playfieldTextScale = localPrefs.getPlayfieldTextScale().coerceIn(0.75f, 1.75f)

        localPlayer.callsign = callsign
        localPlayer.syndicateTag = syndicateTag
        val savedArmada = localPrefs.getActiveArmadaName(currentUserId)
        if (savedArmada.isNotEmpty()) {
          runCatching { formOrJoinArmada(savedArmada, localPrefs.getFriendsList(currentUserId).take(2)) }
        }
        switchLocalPlayerShip(selectedShipId, forceFromHangar = true)
        syncEquippedCosmeticsToEngine(this)
        localPlayer.bounty = getLocalStartingBounty()
        leaveActiveMatchToNexusOrbit()
      } catch (t: Throwable) {
        Log.e(RIFT_STARTUP_LOG_TAG, "Engine startup state hydration fallback triggered", t)
        runCatching {
          switchLocalPlayerShip(1, forceFromHangar = true)
          leaveActiveMatchToNexusOrbit()
        }
      }
    }
  }

  fun openNexusNode(
    node: NexusCoreNode,
    helmSubDeckOverride: Int? = null,
    sideBayOverride: String? = null,
  ) {
    if (engine.isEphemeralPracticeRift) {
      engine.closeEphemeralPracticeRift()
      val snap = suspendedActiveMatch
      if (snap != null) {
        restoreActiveMatchSnapshot(engine, snap)
        selectedShipId = snap.selectedShipId
        selectedMode = snap.selectedModeId
        syncEquippedCosmeticsToEngine(engine)
        suspendedActiveMatch = null
        viewModel.setActiveSector(engine.activeMatchSectorTag())
        frameTick++
      }
    }
    val resolvedNode =
      if (
        node == NexusCoreNode.ARCHIVE_CODEX &&
          archiveSubDeck == ArchiveCodexSubDeck.TACTICAL_CODEX
      ) {
        archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
        NexusCoreNode.HELM_SYSTEMS
      } else {
        node
      }
    if (resolvedNode == NexusCoreNode.HELM_SYSTEMS) {
      helmInitialSubDeck =
        helmSubDeckOverride
          ?: if (node == NexusCoreNode.ARCHIVE_CODEX) 0 else helmInitialSubDeck.takeIf { it in 0..3 } ?: 0
    }
    if (resolvedNode == NexusCoreNode.ARCHIVE_CODEX) {
      archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
    }
    if (resolvedNode == NexusCoreNode.CONVERGENCE_GATE) {
      pendingStagedLaunch = null
    }
    when (resolvedNode) {
      NexusCoreNode.SUBSPACE_COMMS -> {
        unreadCommsCount = 0
        viewModel.setActiveSector(engine.activeMatchSectorTag())
        activeNexusNode = NexusCoreNode.SUBSPACE_COMMS
      }
      NexusCoreNode.STAR_FORGE,
      NexusCoreNode.HELM_SYSTEMS -> {
        hubRequestedSideBay = "HELM_CODEX_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.ORBITAL_HUB -> {
        hubRequestedSideBay = sideBayOverride ?: "HUB_MAIN"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.HANGAR_DECK -> {
        hubRequestedSideBay = sideBayOverride ?: "HANGAR_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.CONVERGENCE_GATE -> {
        hubRequestedSideBay = "GAME_MODES_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.RIFT_CONDUIT -> {
        hubRequestedSideBay = "CONDUIT_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.SYNDICATE_CITADEL -> {
        hubRequestedSideBay =
          if (syndicateSubDeck == SyndicateCitadelSubDeck.STRIKE_WING) "SQUADRON_BAY"
          else "SYNDICATE_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
      NexusCoreNode.ARCHIVE_CODEX -> {
        hubRequestedSideBay = "DOSSIER_BAY"
        hubSideBayRequestNonce++
        activeNexusNode = NexusCoreNode.ORBITAL_HUB
      }
    }
    isNexusShellOpen = true
  }

  var arenaViewRef by remember { mutableStateOf<RiftArenaView?>(null) }

  val drainArenaRsiPerfSnapshotNow: () -> Unit = {
    arenaViewRef?.drainCombatAndPerfSnapshot(engine, context)?.let { snap ->
      localPrefs.mergePerfSnapshotIntoActiveRsiSession(snap)
    }
  }

  var rsiLaunchFlushAttempted by remember(currentUserId) { mutableStateOf(false) }
  LaunchedEffect(currentUserId, isDeviceOnline) {
    if (!isDeviceOnline || rsiLaunchFlushAttempted) return@LaunchedEffect
    rsiLaunchFlushAttempted = true
    viewModel.flushPreviousSessionRsiTelemetryOnLaunch(
      localPrefs = localPrefs,
      uid = currentUserId,
      callsign = callsign,
      buildVersion = CURRENT_RIFT_BUILD_VERSION,
      activeOnlinePilots = allOnlineHumansState.size,
    )
  }

  DisposableEffect(engine, viewModel) {
    syncEquippedCosmeticsToEngine(engine)
    engine.onShipResonanceChanged = { shipId, shipRes, overallRes ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.setShipResonance(shipId, shipRes, currentUserId)
        localPrefs.setLiveResonance(overallRes, currentUserId)
        localPrefs.setPeakResonance(engine.peakResonance, currentUserId)
        shipResonancesState = localPrefs.getAllShipResonances(currentUserId)
        syncEquippedCosmeticsToEngine(engine)
        pushCloudProgressionNow()
      }
    }
    engine.onDailyDirectiveEvent = { metric, amount, isAbsolutePeak ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.recordDailyDirectiveProgress(metric, amount, isAbsolutePeak, currentUserId)
        frameTick++
      }
    }
    engine.onExtraCareerStatsDelta = { matches, losses, assists, fired, hit, captures ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.recordExtraCareerCounters(
          addMatchesPlayed = matches,
          addMatchesLost = losses,
          addAssists = assists,
          addShotsFired = fired,
          addShotsHit = hit,
          addRiftCaptures = captures,
          uid = currentUserId,
        )
      }
    }
    engine.onStatsUpdated = {
      if (engine.isEphemeralPracticeRift) {
        frameTick++
      } else {
      engine.riftShards = RiftBillingManager.effectiveShardBalance(engine.riftShards)
      localPrefs.setActiveArmadaName(engine.activeArmadaName, currentUserId)
      localPrefs.saveCombatStats(
        pvpKills = engine.pvpKills,
        pvpDeaths = engine.pvpDeaths,
        pvpBountyPeak = engine.pvpBountyPeak,
        allTimeKills = engine.allTimeKills,
        allTimeDeaths = engine.allTimeDeaths,
        allTimeBountyPeak = engine.allTimeBountyPeak,
        convergencesWon = engine.convergencesWon,
        hvtEliminations = engine.hvtEliminations,
        greensCollected = engine.greensCollected,
        uid = currentUserId,
      )
      localPrefs.savePilotProgression(
        uid = currentUserId,
        xpFromBuffs = engine.xpFromBuffs.toLong(),
        xpFromDamage = engine.xpFromDamage.toLong(),
        xpFromAccuracy = engine.xpFromAccuracy.toLong(),
        xpFromBountyEarned = engine.xpFromBountyEarned.toLong(),
        xpFromBountyKilled = engine.xpFromBountyKilled.toLong(),
        riftShards = engine.riftShards,
        highestMilestoneLevelClaimed = engine.highestMilestoneLevelClaimed,
      )
      localPrefs.setLiveResonance(engine.liveResonance, currentUserId)
      localPrefs.setPeakResonance(engine.peakResonance, currentUserId)
      engine.peakResonance = localPrefs.getPeakResonance(currentUserId)
      syncEquippedCosmeticsToEngine(engine)
      val bOwned = isFrameBPurchasedNow()
      slot9BUnlocked = bOwned
      slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", engine.liveResonance, bOwned)
      slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", engine.liveResonance, bOwned)
      slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", engine.liveResonance, bOwned)
      localPrefs.setSpentCustomizationPoints(engine.spentCustomizationPoints, currentUserId)
      localPrefs.setUnlockedExtraSlots(engine.unlockedExtraSlots, currentUserId)
      localPrefs.setAiShipDesignTokens(engine.aiShipDesignTokens, currentUserId)
      if (engine.localPlayer.respawnTimer <= 0f) {
        localPrefs.maybeRecordPeakBountySnapshot(
          snapshot = engine.currentLifeStats.toSnapshot(),
          hadPvp = engine.currentLifeHadPvp,
          isFinalizedLifeEnd = false,
          uid = currentUserId,
        )
        allTimePeakSnapshot = localPrefs.getAllTimePeakBountySnapshot(currentUserId)
        pvpPeakSnapshot = localPrefs.getPvpPeakBountySnapshot(currentUserId)
      }
      if (isGoogleAuthenticated && isDeviceOnline) {
        viewModel.syncNativePilotStats(
          callsign = engine.localPlayer.callsign,
          shipId = engine.localPlayer.shipId,
          foundry = engine.localPlayer.spec.role,
          mode = engine.mode,
          pvpKills = engine.pvpKills,
          pvpDeaths = engine.pvpDeaths,
          pvpBountyPeak = engine.pvpBountyPeak,
          allTimeKills = engine.allTimeKills,
          allTimeDeaths = engine.allTimeDeaths,
          allTimeBountyPeak = engine.allTimeBountyPeak,
          convergencesWon = engine.convergencesWon,
          syndicateTag = engine.localPlayer.syndicateTag,
          syndicateName = syndicateName,
          armadaTag = engine.activeArmadaName.ifBlank { "SOLO" },
          armadaTierSize = engine.getCurrentArmadaSize(),
        )
      }
      pushCloudProgressionNow()
      frameTick++
      }
    }
    engine.onLifeRunEnded = { finalizedSnapshot, hadPvp ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.maybeRecordPeakBountySnapshot(
          snapshot = finalizedSnapshot,
          hadPvp = hadPvp,
          isFinalizedLifeEnd = true,
          uid = currentUserId,
        )
        allTimePeakSnapshot = localPrefs.getAllTimePeakBountySnapshot(currentUserId)
        pvpPeakSnapshot = localPrefs.getPvpPeakBountySnapshot(currentUserId)
      }
    }
    engine.onShipLifeCompleted = { completedRecord ->
      drainArenaRsiPerfSnapshotNow()
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.recordCompletedShipLife(
          record = completedRecord,
          uid = if (isGoogleAuthenticated) currentUserId else null,
        )
        pushCloudProgressionNow()
        frameTick++
      }
    }
    engine.onSyndicateContribution = { killsDelta, currentBounty, winsDelta ->
      if (!engine.isEphemeralPracticeRift) {
        localPrefs.recordSyndicateContribution(
          addKills = killsDelta,
          currentBounty = currentBounty,
          addPublicWins = winsDelta,
          uid = currentUserId,
        )
        syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
      }
    }
    engine.onSyndicateWarFinished = { won, delta ->
      localPrefs.recordSyndicateWarOutcome(syndicateTag, won, delta)
      syndicateChannelsRefreshKey++
    }
    engine.onOutboundCombatEvent = { evt ->
      if (isGoogleAuthenticated && isDeviceOnline && !engine.isEphemeralPracticeRift) {
        viewModel.emitCombatEvent(evt)
      }
    }
    onDispose {
      engine.onShipLifeCompleted = {}
      engine.onOutboundCombatEvent = {}
      sfx.release()
    }
  }

  LaunchedEffect(Unit) {
    runCatching { RiftCalibrationState.loadPersistedLayout(context, engine) }
      .onFailure { Log.w(RIFT_STARTUP_LOG_TAG, "Persisted layout load skipped", it) }
    val savedLocalCrest = runCatching { localPrefs.getSyndicateCrestJson(syndicateTag) }.getOrNull().orEmpty()
    if (savedLocalCrest.isNotBlank()) {
      runCatching {
        val parsed = SyndicateCrestRecipe.fromJson(JSONObject(savedLocalCrest))
        RiftVisualForgeState.updateSyndicateCrest(parsed, null)
        lastAppliedCloudCrestJson = savedLocalCrest
      }
    }
    musicBpm = sfx.musicBpm
    runCatching { RiftCalibrationState.applyCalibrationChangesLive(engine, null) }
  }

  LaunchedEffect(toastVersion) {
    if (toastMessage != null) {
      delay(1500L)
      toastMessage = null
    }
  }

  // Observe live Syndicate Crest, custom channels & guest passes from Firestore
  LaunchedEffect(syndicateTag, isGoogleAuthenticated, isDeviceOnline) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return@LaunchedEffect
    val cleanSyn = RiftGameEngine.cleanTag(syndicateTag)
    if (cleanSyn.isEmpty() || cleanSyn in setOf("GUEST", "FREE", "RFT", "BOT", "SOLO")) {
      return@LaunchedEffect
    }
    viewModel.observeSyndicateMeta(cleanSyn).collect { meta ->
      if (meta != null) {
        localPrefs.mergeCloudSyndicateMeta(meta)
        if (meta.crestJson.isNotBlank() && meta.crestJson != lastAppliedCloudCrestJson) {
          runCatching {
            val parsed = SyndicateCrestRecipe.fromJson(JSONObject(meta.crestJson))
            lastAppliedCloudCrestJson = meta.crestJson
            RiftVisualForgeState.updateSyndicateCrest(parsed, context)
          }
        }
        syndicateChannelsRefreshKey++
      }
    }
  }

  // Push local Syndicate Crest, channel list & guest passes to Firestore when updated
  val activeCrestRecipe = RiftVisualForgeState.activeSyndicateCrestRecipe
  LaunchedEffect(
    activeCrestRecipe,
    syndicateChannelsRefreshKey,
    syndicateTag,
    isGoogleAuthenticated,
    isDeviceOnline,
  ) {
    val cleanSyn = RiftGameEngine.cleanTag(syndicateTag)
    if (cleanSyn.isEmpty() || cleanSyn in setOf("GUEST", "FREE", "RFT", "BOT", "SOLO")) {
      return@LaunchedEffect
    }
    val crestJson = activeCrestRecipe.toJson().toString()
    localPrefs.setSyndicateCrestJson(cleanSyn, crestJson)
    if (isGoogleAuthenticated && isDeviceOnline) {
      viewModel.syncSyndicateMetaToCloud(
        tag = cleanSyn,
        crestJson = crestJson,
        channels = localPrefs.getSyndicateCustomChannels(cleanSyn),
        invitedGuests = localPrefs.getSyndicateInvitedGuests(cleanSyn),
        inviteOnly = localPrefs.isSyndicateInviteOnly(cleanSyn),
        officerCallsigns = localPrefs.getSyndicateOfficers(cleanSyn),
      )
    }
  }

  // Monotonic max(local, cloud) merge for Sworn Pilot career stats, callsign & Syndicate tag across devices/updates
  LaunchedEffect(dossierState, currentUserId, isGoogleAuthenticated) {
    fun isValidSwornCallsign(raw: String): Boolean {
      val c = raw.trim().uppercase(Locale.US)
      return c.length >= 3 &&
        c != "COMMANDER" &&
        !c.startsWith("RFT-") &&
        !c.startsWith("#RFT") &&
        !c.contains("[BOT]")
    }

    if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled()) {
      val scrubbedTag = localPrefs.getSyndicateTag(currentUserId)
      val scrubbedName = localPrefs.getSyndicateName(currentUserId)
      if (syndicateTag != scrubbedTag || engine.localPlayer.syndicateTag != scrubbedTag) {
        syndicateTag = scrubbedTag
        syndicateName = scrubbedName
        engine.localPlayer.syndicateTag = scrubbedTag
        engine.syncLocalArmadaSelfSlot()
      }
      if (isValidSwornCallsign(callsign)) {
        localPrefs.setHasChosenInitialCallsign(true, currentUserId)
        needsInitialSwornCallsign = false
      }
    } else {
      needsInitialSwornCallsign = false
    }

    if (dossierState is UiState.Loading) {
      return@LaunchedEffect
    }

    val cloudDossier = (dossierState as? UiState.Success)?.data
    val dossierBelongsToCurrentPilot =
      cloudDossier != null &&
        (cloudDossier.userId.isBlank() || cloudDossier.userId == currentUserId)
    if (cloudDossier != null && dossierBelongsToCurrentPilot) {
      val cloudHasPriorCareer =
        cloudDossier.allTimeKills > 0L ||
          cloudDossier.pvpKills > 0L ||
          cloudDossier.convergencesWon > 0L
      if (
        cloudHasPriorCareer &&
          isGoogleAuthenticated &&
          !localPrefs.isGuestBypassEnabled() &&
          currentUserId.isNotBlank()
      ) {
        localPrefs.setCompletedSwornPracticeTutorial(true, currentUserId)
        showStartupWelcomePrompt = false
      }
      val mergedAllTimeKills = maxOf(engine.allTimeKills, cloudDossier.allTimeKills)
      val mergedAllTimeDeaths = maxOf(engine.allTimeDeaths, cloudDossier.allTimeDeaths)
      val mergedAllTimeBountyPeak = maxOf(engine.allTimeBountyPeak, cloudDossier.allTimeBountyPeak)
      val mergedPvpKills = maxOf(engine.pvpKills, cloudDossier.pvpKills)
      val mergedPvpDeaths = maxOf(engine.pvpDeaths, cloudDossier.pvpDeaths)
      val mergedPvpBountyPeak = maxOf(engine.pvpBountyPeak, cloudDossier.pvpBountyPeak)
      val mergedConvergencesWon = maxOf(engine.convergencesWon, cloudDossier.convergencesWon)

      val anyCareerRaised =
        mergedAllTimeKills > engine.allTimeKills ||
          mergedAllTimeDeaths > engine.allTimeDeaths ||
          mergedAllTimeBountyPeak > engine.allTimeBountyPeak ||
          mergedPvpKills > engine.pvpKills ||
          mergedPvpDeaths > engine.pvpDeaths ||
          mergedPvpBountyPeak > engine.pvpBountyPeak ||
          mergedConvergencesWon > engine.convergencesWon

      engine.allTimeKills = mergedAllTimeKills
      engine.allTimeDeaths = mergedAllTimeDeaths
      engine.allTimeBountyPeak = mergedAllTimeBountyPeak
      engine.pvpKills = mergedPvpKills
      engine.pvpDeaths = mergedPvpDeaths
      engine.pvpBountyPeak = mergedPvpBountyPeak
      engine.convergencesWon = mergedConvergencesWon

      val cloudDerivedPeakResonance =
        ((cloudDossier.pvpBountyPeak - 100L).coerceAtLeast(0L) +
            cloudDossier.pvpKills * 12L +
            cloudDossier.convergencesWon * 35L)
          .coerceIn(0L, 50_000L)
          .toInt()
      if (cloudDerivedPeakResonance > engine.peakResonance) {
        engine.peakResonance = cloudDerivedPeakResonance
        localPrefs.setPeakResonance(cloudDerivedPeakResonance, currentUserId)
        val bOwned = isFrameBPurchasedNow()
        slot9BUnlocked = bOwned
        slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", engine.liveResonance, bOwned)
        slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", engine.liveResonance, bOwned)
        slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", engine.liveResonance, bOwned)
      }

      if (anyCareerRaised) {
        localPrefs.saveCombatStats(
          pvpKills = engine.pvpKills,
          pvpDeaths = engine.pvpDeaths,
          pvpBountyPeak = engine.pvpBountyPeak,
          allTimeKills = engine.allTimeKills,
          allTimeDeaths = engine.allTimeDeaths,
          allTimeBountyPeak = engine.allTimeBountyPeak,
          convergencesWon = engine.convergencesWon,
          hvtEliminations = engine.hvtEliminations,
          greensCollected = engine.greensCollected,
          uid = currentUserId,
        )
      }

      if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled() && currentUserId.isNotBlank()) {
        val cleanedLocalSyn = localPrefs.getSyndicateTag(currentUserId)
        if (syndicateTag != cleanedLocalSyn) {
          syndicateTag = cleanedLocalSyn
          syndicateName = localPrefs.getSyndicateName(currentUserId)
          engine.localPlayer.syndicateTag = syndicateTag
          engine.syncLocalArmadaSelfSlot()
        }
        val cloudSynTag = localPrefs.sanitizeSyndicateTag(cloudDossier.syndicateTag)
        val nonPlayerTags =
          LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS + RiftGameEngine.LEGACY_FOUNDRY_TAGS
        if (
          cloudSynTag.length in 1..3 &&
            cloudSynTag !in nonPlayerTags &&
            !localPrefs.isGhostSyndicateName(cloudDossier.syndicateName) &&
            syndicateTag.isBlank() &&
            !localPrefs.hasExplicitSyndicateDecision(currentUserId) &&
            localPrefs.getRemainingSyndicateLockDays(uid = currentUserId) == 0
        ) {
          val resolvedSynName =
            cloudDossier.syndicateName
              .trim()
              .takeIf { it.isNotBlank() && !localPrefs.isGhostSyndicateName(it) }
              ?: "$cloudSynTag Syndicate"
          localPrefs.joinOfficialSyndicate(
            tag = cloudSynTag,
            name = resolvedSynName,
            apply15DayLock = false,
            uid = currentUserId,
          )
          syndicateTag = localPrefs.getSyndicateTag(currentUserId)
          syndicateName = localPrefs.getSyndicateName(currentUserId)
          engine.localPlayer.syndicateTag = syndicateTag
          engine.syncLocalArmadaSelfSlot()
          syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
        }

        val cloudCallsign = cloudDossier.callsign.trim().uppercase(Locale.US)
        val cloudHasChosenName = isValidSwornCallsign(cloudCallsign)
        val localHasChosenName = isValidSwornCallsign(callsign)

        if (cloudHasChosenName) {
          localPrefs.setHasChosenInitialCallsign(true, currentUserId)
          needsInitialSwornCallsign = false
          if (!renamedCallsignInCurrentSession) {
            val adopted = localPrefs.setCallsign(cloudCallsign, currentUserId)
            if (callsign != adopted || engine.localPlayer.callsign != adopted) {
              callsign = adopted
              initialSwornCallsignDraft = adopted
              engine.localPlayer.callsign = adopted
              engine.syncLocalArmadaSelfSlot()
              if (isDeviceOnline) {
                viewModel.syncNativePilotStats(
                  callsign = adopted,
                  shipId = engine.localPlayer.shipId,
                  foundry = engine.localPlayer.spec.role,
                  mode = engine.mode,
                  pvpKills = engine.pvpKills,
                  pvpDeaths = engine.pvpDeaths,
                  pvpBountyPeak = engine.pvpBountyPeak,
                  allTimeKills = engine.allTimeKills,
                  allTimeDeaths = engine.allTimeDeaths,
                  allTimeBountyPeak = engine.allTimeBountyPeak,
                  convergencesWon = engine.convergencesWon,
                  syndicateTag = engine.localPlayer.syndicateTag,
                  syndicateName = syndicateName,
                  armadaTag = engine.activeArmadaName.ifBlank { "SOLO" },
                  armadaTierSize = engine.getCurrentArmadaSize(),
                )
              }
            }
          }
        } else if (localHasChosenName && cloudCallsign != callsign) {
          val saved = localPrefs.setCallsign(callsign, currentUserId)
          localPrefs.setHasChosenInitialCallsign(true, currentUserId)
          needsInitialSwornCallsign = false
          engine.localPlayer.callsign = saved
          if (isDeviceOnline) {
            viewModel.syncNativePilotStats(
              callsign = saved,
              shipId = engine.localPlayer.shipId,
              foundry = engine.localPlayer.spec.role,
              mode = engine.mode,
              pvpKills = engine.pvpKills,
              pvpDeaths = engine.pvpDeaths,
              pvpBountyPeak = engine.pvpBountyPeak,
              allTimeKills = engine.allTimeKills,
              allTimeDeaths = engine.allTimeDeaths,
              allTimeBountyPeak = engine.allTimeBountyPeak,
              convergencesWon = engine.convergencesWon,
              syndicateTag = engine.localPlayer.syndicateTag,
              syndicateName = syndicateName,
              armadaTag = engine.activeArmadaName.ifBlank { "SOLO" },
              armadaTierSize = engine.getCurrentArmadaSize(),
            )
          }
        }
      }
    }

    if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled() && currentUserId.isNotBlank()) {
      val hasValidNameNow =
        isValidSwornCallsign(callsign) || localPrefs.hasChosenInitialCallsign(currentUserId)
      needsInitialSwornCallsign = !hasValidNameNow
    } else {
      needsInitialSwornCallsign = false
    }
  }

  LaunchedEffect(cloudProgressionJson, currentUserId, isGoogleAuthenticated) {
    val rawJson = cloudProgressionJson
    if (
      !rawJson.isNullOrBlank() &&
        isGoogleAuthenticated &&
        !localPrefs.isGuestBypassEnabled() &&
        currentUserId.isNotBlank() &&
        localPrefs.mergeCloudProgressionJson(currentUserId, rawJson)
    ) {
      val syncedShipResMap = localPrefs.getAllShipResonances(currentUserId)
      val syncedLiveRes = localPrefs.getLiveResonance(currentUserId)
      val syncedPeakRes = localPrefs.getPeakResonance(currentUserId)
      shipResonancesState = syncedShipResMap
      engine.liveResonance = syncedLiveRes
      engine.peakResonance = syncedPeakRes
      engine.loadShipResonances(syncedShipResMap, syncedLiveRes)
      for (id in 1..10) {
        engine.shipResonanceById[id] = syncedShipResMap[id] ?: 0
      }
      engine.localPlayer.liveResonanceRating = engine.getShipResonance(engine.localPlayer.shipId)

      engine.pvpKills = localPrefs.getPvpKills(currentUserId)
      engine.pvpDeaths = localPrefs.getPvpDeaths(currentUserId)
      engine.pvpBountyPeak = localPrefs.getPvpBountyPeak(currentUserId)
      engine.allTimeKills = localPrefs.getAllTimeKills(currentUserId)
      engine.allTimeDeaths = localPrefs.getAllTimeDeaths(currentUserId)
      engine.allTimeBountyPeak = localPrefs.getAllTimeBountyPeak(currentUserId)
      engine.convergencesWon = localPrefs.getConvergencesWon(currentUserId)
      engine.hvtEliminations = localPrefs.getHvtEliminations(currentUserId)
      engine.greensCollected = localPrefs.getGreensCollected(currentUserId)

      val bOwned = isFrameBPurchasedNow()
      slot9BUnlocked = bOwned
      slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", syncedLiveRes, bOwned)
      slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", syncedLiveRes, bOwned)
      slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", syncedLiveRes, bOwned)

      val resolvedSlotId =
        localPrefs.getActiveCustomSlotId(currentUserId).let { cand ->
          if (RiftProgressionCatalog.isFrameSlotActive(cand, syncedLiveRes, bOwned)) cand else "Frame A"
        }
      activeCustomSlotId = resolvedSlotId
      localPrefs.setActiveCustomSlotId(resolvedSlotId, currentUserId)
      val reloadedSlot = localPrefs.getCustomShipSlot(resolvedSlotId, currentUserId)
      activeCustomSlot = reloadedSlot
      RiftCodex.updateActiveCustomShipSlot(reloadedSlot)
      engine.spentCustomizationPoints = reloadedSlot.totalAllocatedPoints()
      engine.syncLocalPlayerCustomShipSpec()

      syndicateTag = localPrefs.getSyndicateTag(currentUserId)
      syndicateName = localPrefs.getSyndicateName(currentUserId)
      engine.localPlayer.syndicateTag = syndicateTag
      engine.syncLocalArmadaSelfSlot()
      syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)

      syncEquippedCosmeticsToEngine(engine)
      frameTick++
    }
  }

  val mergedLivePilots =
    remember(
      sectorPilotsState,
      allOnlineHumansState,
      blockedPilotUids,
      isGoogleAuthenticated,
      currentUserId,
      callsign,
      syndicateTag,
    ) {
      val localAuthenticatedSworn =
        isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled() && currentUserId.isNotBlank()
      val localSafeCallsign =
        callsign.trim().takeIf { it.length >= 2 && !it.equals("GUEST", ignoreCase = true) }
          ?: localPrefs.getCallsign(currentUserId).trim().takeIf {
            it.length >= 2 && !it.equals("GUEST", ignoreCase = true)
          }
          ?: "PILOT"
      val localSafeSynTag =
        localPrefs.sanitizeSyndicateTag(syndicateTag).let { t ->
          if (t.equals("GUEST", ignoreCase = true) || t in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) "" else t
        }
      fun normalizeIncomingPilot(raw: LivePilotState, prev: LivePilotState?): LivePilotState {
        val pUid = raw.userId.trim().ifBlank { raw.id.trim() }
        val normalizedSector =
          raw.sectorId.trim().let { sec ->
            if (sec.isBlank() || sec.equals("NEXUS_LOBBY", ignoreCase = true)) sec.ifBlank { "NEXUS_LOBBY" }
            else engine.normalizeConvergenceSectorKey(sec)
          }
        val rawCall = raw.callsign.trim()
        val rawCallIsGuest = rawCall.isBlank() || rawCall.equals("GUEST", ignoreCase = true)
        val prevCall = prev?.callsign?.trim().orEmpty()
        val prevCallValid = prevCall.isNotBlank() && !prevCall.equals("GUEST", ignoreCase = true)
        val resolvedCall =
          when {
            localAuthenticatedSworn && pUid == currentUserId && rawCallIsGuest -> localSafeCallsign
            rawCallIsGuest && prevCallValid -> prevCall
            rawCallIsGuest -> "PILOT"
            else -> rawCall
          }
        val rawSyn = raw.syndicateTag.trim().uppercase(Locale.US)
        val rawSynIsGuest = rawSyn == "GUEST"
        val cleanSyn =
          localPrefs.sanitizeSyndicateTag(rawSyn).let { t ->
            if (t.equals("GUEST", ignoreCase = true) || t in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) "" else t
          }
        val prevSyn =
          localPrefs.sanitizeSyndicateTag(prev?.syndicateTag.orEmpty()).let { t ->
            if (t.equals("GUEST", ignoreCase = true) || t in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) "" else t
          }
        val resolvedSyn =
          when {
            localAuthenticatedSworn && pUid == currentUserId && rawSynIsGuest -> localSafeSynTag
            rawSynIsGuest && prevSyn.isNotBlank() -> prevSyn
            else -> cleanSyn
          }
        return if (
          normalizedSector == raw.sectorId &&
            resolvedCall == raw.callsign &&
            resolvedSyn == raw.syndicateTag
        ) {
          raw
        } else {
          raw.copy(
            sectorId = normalizedSector,
            callsign = resolvedCall,
            syndicateTag = resolvedSyn,
          )
        }
      }

      val byUid = linkedMapOf<String, LivePilotState>()
      for (pilot in allOnlineHumansState) {
        val pUid = pilot.userId.trim().ifBlank { pilot.id.trim() }
        if (pUid.isBlank() || pUid in blockedPilotUids) continue
        byUid[pUid] = normalizeIncomingPilot(pilot, byUid[pUid])
      }
      val sectorList = (sectorPilotsState as? UiState.Success)?.data.orEmpty()
      for (pilot in sectorList) {
        val pUid = pilot.userId.trim().ifBlank { pilot.id.trim() }
        if (pUid.isBlank() || pUid in blockedPilotUids) continue
        val prev = byUid[pUid]
        if (prev == null) {
          byUid[pUid] = normalizeIncomingPilot(pilot, null)
        } else {
          val prevMs = prev.updatedAt?.toDate()?.time ?: 0L
          val curMs = pilot.updatedAt?.toDate()?.time ?: 0L
          if (curMs >= prevMs) {
            byUid[pUid] = normalizeIncomingPilot(pilot, prev)
          }
        }
      }
      byUid.values.toList()
    }

  val remoteOnlyLivePilots =
    remember(mergedLivePilots, currentUserId) {
      mergedLivePilots.filter { pilot ->
        val pUid = pilot.userId.trim().ifBlank { pilot.id.trim() }
        pUid.isNotBlank() && pUid != currentUserId
      }
    }

  var lastBroadcastSectorSent by remember { mutableStateOf("") }

  fun pushLivePilotHeartbeatNow(sectorOverride: String? = null) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return
    val suspended = suspendedActiveMatch
    if (suspended != null) {
      suspended.localPlayerSnapshot.equippedHullSkin = engine.localPlayer.equippedHullSkin
      suspended.localPlayerSnapshot.equippedKillFinisher = engine.localPlayer.equippedKillFinisher
      suspended.localPlayerSnapshot.equippedWarpStyle = engine.localPlayer.equippedWarpStyle
      suspended.localPlayerSnapshot.equippedHvtHaloStyle = engine.localPlayer.equippedHvtHaloStyle
    }
    val queueTargetSector =
      matchmakingQueueState.targetSectorKey.takeIf { matchmakingQueueState.isQueueActive }
    val p = suspended?.localPlayerSnapshot ?: engine.localPlayer
    val activeLiveMatch =
      suspended != null || (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift)
    val isAuthenticatedSwornPilot = isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled()
    val candidateCallsign =
      if (isAuthenticatedSwornPilot) {
        listOf(
          p.callsign.trim(),
          callsign.trim(),
          if (currentUserId.isNotBlank()) localPrefs.getCallsign(currentUserId).trim() else "",
        ).firstOrNull { it.length >= 2 && !it.equals("GUEST", ignoreCase = true) } ?: "PILOT"
      } else {
        p.callsign.trim().ifBlank { callsign.trim() }.ifBlank { "PILOT" }
      }
    val safeCallsign =
      candidateCallsign.take(24).let {
        if (it.length < 2) "PILOT" else it
      }
    val rawBroadcastSector =
      when {
        !sectorOverride.isNullOrBlank() -> sectorOverride
        !queueTargetSector.isNullOrBlank() -> queueTargetSector
        suspended != null -> suspended.sectorTag
        else -> engine.activeMatchSectorTag()
      }
    val broadcastSector =
      if (rawBroadcastSector.equals("NEXUS_LOBBY", ignoreCase = true) || rawBroadcastSector.equals("HUB", ignoreCase = true)) {
        rawBroadcastSector.uppercase(Locale.US)
      } else {
        engine.normalizeConvergenceSectorKey(rawBroadcastSector)
      }
    if (broadcastSector != lastBroadcastSectorSent) {
      lastBroadcastSectorSent = broadcastSector
      viewModel.setActiveSector(broadcastSector)
    }
    val cleanLiveSynTag =
      localPrefs
        .sanitizeSyndicateTag(p.syndicateTag.ifBlank { syndicateTag })
        .let { tag ->
          if (
            isAuthenticatedSwornPilot &&
              (tag.equals("GUEST", ignoreCase = true) || tag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS)
          ) {
            ""
          } else {
            tag
          }
        }
    val baseBomb =
      p.spec.bombType
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_-]"), "")
        .take(18)
        .ifEmpty { "NONE" }
    val skin = p.equippedHullSkin.coerceIn(0, 5)
    val fin = p.equippedKillFinisher.coerceIn(0, 5)
    val warp = 0
    val halo = p.equippedHvtHaloStyle.coerceIn(0, 4)
    val encodedSecondaryType = "${baseBomb}__C${skin}${fin}${warp}${halo}"
    viewModel.syncNativeLiveState(
      sectorId = broadcastSector,
      callsign = safeCallsign,
      syndicateTag = cleanLiveSynTag,
      armadaName = p.armadaName.take(12),
      shipId = p.shipId.coerceIn(1, 10),
      freq = p.freq.coerceIn(0, 99),
      x = p.x.coerceIn(-99000f, 99000f),
      y = p.y.coerceIn(-99000f, 99000f),
      vx = if (suspended != null) 0f else p.vx.coerceIn(-4900f, 4900f),
      vy = if (suspended != null) 0f else p.vy.coerceIn(-4900f, 4900f),
      angle = p.angle.coerceIn(-99f, 99f),
      weaponAngle = p.weaponAngle.coerceIn(-99f, 99f),
      isFiringPrimary =
        suspended == null &&
          activeLiveMatch &&
          engine.fireStickActive &&
          !engine.isCancelActive &&
          p.canFire &&
          p.respawnTimer <= 0f,
      isAfterburning = suspended == null && activeLiveMatch && p.afterburning && p.respawnTimer <= 0f,
      isCloaked = activeLiveMatch && p.isCloaked,
      isRespawning = activeLiveMatch && p.respawnTimer > 0f,
      isInStasisBrig = activeLiveMatch && p.isInStasisBrig,
      secondarySeq = engine.localSecondaryFireSeq,
      secondaryType = encodedSecondaryType,
      secondaryAim = p.weaponAngle.coerceIn(-99f, 99f),
      flux = p.flux.coerceIn(0f, 10000f),
      maxFlux = p.maxFlux.coerceIn(100f, 10000f),
      bounty = p.bounty.coerceAtLeast(0),
      liveResonance = engine.liveResonance.coerceIn(0, 1000000),
    )
  }

  DisposableEffect(engine, currentUserId, isGoogleAuthenticated, isDeviceOnline) {
    var lastLifecyclePushElapsedMs = 0L
    engine.onLocalLifecycleSyncNeeded = {
      val nowElapsed = android.os.SystemClock.elapsedRealtime()
      if (nowElapsed - lastLifecyclePushElapsedMs >= 30L) {
        lastLifecyclePushElapsedMs = nowElapsed
        pushLivePilotHeartbeatNow()
      }
    }
    onDispose {
      engine.onLocalLifecycleSyncNeeded = {}
    }
  }

  LaunchedEffect(
    currentUserId,
    callsign,
    syndicateTag,
    engine.activeArmadaName,
    selectedShipId,
    engine.liveResonance,
    isDeviceOnline,
    mergedLivePilots,
    matchmakingQueueState.isQueueActive,
  ) {
    matchmakingQueueViewModel.updateLobbySnapshot(
      currentUserId = currentUserId,
      localCallsign = callsign,
      localSyndicateTag = syndicateTag,
      localArmadaName = engine.activeArmadaName,
      localShipId = selectedShipId,
      localLiveResonance = engine.liveResonance,
      isDeviceOnline = isDeviceOnline,
      mergedLivePilots = mergedLivePilots,
    )
  }

  fun enqueueOrExecuteResonanceMatchmaking(
    modeTitle: String,
    riftLabel: String,
    targetSectorKey: String,
    rankedMode: RankedGameMode,
    isCustomInstance: Boolean,
    onExecuteLaunch: () -> Unit,
  ) {
    matchmakingQueueViewModel.updateLobbySnapshot(
      currentUserId = currentUserId,
      localCallsign = callsign,
      localSyndicateTag = syndicateTag,
      localArmadaName = engine.activeArmadaName,
      localShipId = selectedShipId,
      localLiveResonance = engine.liveResonance,
      isDeviceOnline = isDeviceOnline,
      mergedLivePilots = mergedLivePilots,
    )
    matchmakingQueueViewModel.enqueueOrExecute(
      modeTitle = modeTitle,
      riftLabel = riftLabel,
      targetSectorKey = targetSectorKey,
      rankedMode = rankedMode,
      isCustomInstance = isCustomInstance,
      onNoTeamsNotice = { msg ->
        toastMessage = msg
        toastVersion++
      },
      onExecuteLaunch = onExecuteLaunch,
    )
  }

  LaunchedEffect(
    matchmakingQueueState.isQueueActive,
    matchmakingQueueState.targetSectorKey,
    engine.hasJoinedMatch,
    engine.activeMatchSectorTag(),
  ) {
    if (isGoogleAuthenticated && isDeviceOnline) {
      pushLivePilotHeartbeatNow()
    }
  }

  LaunchedEffect(
    remoteOnlyLivePilots,
    suspendedActiveMatch == null,
    engine.isEphemeralPracticeRift,
    engine.hasJoinedMatch,
    engine.activeMatchSectorTag(),
  ) {
    engine.updateRemotePilots(remoteOnlyLivePilots, currentUserId)
  }

  LaunchedEffect(sectorCombatEvents, currentUserId) {
    if (sectorCombatEvents.isNotEmpty() && !engine.isEphemeralPracticeRift) {
      engine.applyIncomingCombatEvents(sectorCombatEvents, currentUserId)
    }
  }

  LaunchedEffect(sectorInstanceState, currentUserId) {
    if (!engine.isEphemeralPracticeRift) {
      engine.applyRemoteSectorInstanceState(sectorInstanceState, currentUserId)
    }
  }

  LaunchedEffect(
    sectorWorldStateJson,
    currentUserId,
    engine.hasJoinedMatch,
    engine.activeMatchSectorTag(),
  ) {
    if (!engine.isEphemeralPracticeRift) {
      engine.applyRemoteSectorWorldStateJson(sectorWorldStateJson, currentUserId)
    }
  }

  LaunchedEffect(cloudPublicCustomConfigs) {
    engine.syncCloudPublicCustomGames(cloudPublicCustomConfigs)
  }

  LaunchedEffect(cloudSyndicatesState) {
    val cloudList = (cloudSyndicatesState as? UiState.Success)?.data ?: return@LaunchedEffect
    localPrefs.mergeCloudSyndicates(cloudList)
  }

  LaunchedEffect(sectorCommsState) {
    val remoteComms = (sectorCommsState as? UiState.Success)?.data ?: return@LaunchedEffect
    val existingIds = chatMessages.map { it.id }.toSet()
    var newIncomingCount = 0
    for (msg in remoteComms) {
      if (msg.id.isNotEmpty() && msg.id !in existingIds) {
        chatMessages.add(msg)
        val isSubspaceOpen = isNexusShellOpen && activeNexusNode == NexusCoreNode.SUBSPACE_COMMS
        if (msg.senderUid != currentUserId && !isSubspaceOpen) {
          newIncomingCount++
        }
      }
    }
    if (newIncomingCount > 0) {
      unreadCommsCount += newIncomingCount
    }
  }

  LaunchedEffect(isNexusShellOpen, matchmakingQueueState.isQueueActive, engine.hasJoinedMatch, frameTick) {
    viewModel.setGlobalDirectoryActive(
      isNexusShellOpen || matchmakingQueueState.isQueueActive || !engine.hasJoinedMatch
    )
    viewModel.setHubMetaStreamsActive(isNexusShellOpen || !engine.hasJoinedMatch)
  }

  val latestRemoteOnlyLivePilots by androidx.compose.runtime.rememberUpdatedState(remoteOnlyLivePilots)
  val hasRemotePilotInCurrentSector =
    remember(remoteOnlyLivePilots, engine.hasJoinedMatch, engine.activeMatchSectorTag(), frameTick) {
      remoteOnlyLivePilots.any { engine.matchesCurrentInstanceSector(it.sectorId) } ||
        engine.hasOtherRealPilotInActiveSector
    }

  LaunchedEffect(currentUserId, isGoogleAuthenticated, isDeviceOnline) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return@LaunchedEffect
    pushLivePilotHeartbeatNow()
    while (true) {
      val inActiveCombatOrQueue =
        matchmakingQueueState.isQueueActive ||
          suspendedActiveMatch != null ||
          (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift)
      val hasRemoteHumansInMatch =
        latestRemoteOnlyLivePilots.any { engine.matchesCurrentInstanceSector(it.sectorId) } ||
          engine.hasOtherRealPilotInActiveSector
      val intervalMs =
        when {
          !inActiveCombatOrQueue -> 2500L
          matchmakingQueueState.isQueueActive || hasRemoteHumansInMatch -> 95L
          else -> 650L
        }
      delay(intervalMs)
      pushLivePilotHeartbeatNow()
    }
  }

  LaunchedEffect(
    hasRemotePilotInCurrentSector,
    currentUserId,
    isGoogleAuthenticated,
    isDeviceOnline,
    engine.hasJoinedMatch,
    engine.activeMatchSectorTag(),
  ) {
    if (
      !isGoogleAuthenticated ||
        !isDeviceOnline ||
        !hasRemotePilotInCurrentSector ||
        !engine.hasJoinedMatch ||
        engine.isEphemeralPracticeRift ||
        suspendedActiveMatch != null
    ) {
      return@LaunchedEffect
    }
    val sectorTag = engine.activeMatchSectorTag()
    if (engine.canPublishSectorWorldState(currentUserId)) {
      viewModel.publishSectorWorldState(
        sectorId = sectorTag,
        payloadJson = engine.exportSectorWorldStateJson(currentUserId),
      )
    }
    if (
      engine.effectiveModeRules() != RankedGameMode.SECTOR_CONVERGENCE &&
        engine.isLocalObjectiveHost(currentUserId)
    ) {
      viewModel.publishSectorInstanceState(engine.exportSectorInstanceState(currentUserId))
    }
  }

  LaunchedEffect(currentUserId, isGoogleAuthenticated, isDeviceOnline) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return@LaunchedEffect
    while (true) {
      delay(350L)
      if (!engine.hasJoinedMatch || engine.isEphemeralPracticeRift) {
        continue
      }
      val sectorTag = engine.activeMatchSectorTag()
      val hasRemotePilotInSector =
        latestRemoteOnlyLivePilots.any { engine.matchesCurrentInstanceSector(it.sectorId) } ||
          engine.hasOtherRealPilotInActiveSector
      if (!hasRemotePilotInSector && !sectorTag.startsWith("CUSTOM_", ignoreCase = true)) {
        continue
      }
      if (
        suspendedActiveMatch == null &&
          engine.effectiveModeRules() != RankedGameMode.SECTOR_CONVERGENCE &&
          engine.isLocalObjectiveHost(currentUserId)
      ) {
        viewModel.publishSectorInstanceState(engine.exportSectorInstanceState(currentUserId))
      }
    }
  }

  LaunchedEffect(currentUserId, isGoogleAuthenticated, isDeviceOnline) {
    if (!isGoogleAuthenticated || !isDeviceOnline) return@LaunchedEffect
    while (true) {
      delay(380L)
      if (!engine.hasJoinedMatch || engine.isEphemeralPracticeRift) {
        continue
      }
      val sectorTag = engine.activeMatchSectorTag()
      val hasRemotePilotInSector =
        latestRemoteOnlyLivePilots.any { engine.matchesCurrentInstanceSector(it.sectorId) } ||
          engine.hasOtherRealPilotInActiveSector
      if (!hasRemotePilotInSector && !sectorTag.startsWith("CUSTOM_", ignoreCase = true)) {
        continue
      }
      if (
        suspendedActiveMatch == null &&
          engine.canPublishSectorWorldState(currentUserId)
      ) {
        viewModel.publishSectorWorldState(
          sectorId = sectorTag,
          payloadJson = engine.exportSectorWorldStateJson(currentUserId),
        )
      }
    }
  }

  val orderedNexusNodes = remember {
    listOf(
      NexusCoreNode.ORBITAL_HUB,
      NexusCoreNode.SUBSPACE_COMMS,
      NexusCoreNode.CONVERGENCE_GATE,
      NexusCoreNode.HANGAR_DECK,
      NexusCoreNode.RIFT_CONDUIT,
      NexusCoreNode.SYNDICATE_CITADEL,
      NexusCoreNode.ARCHIVE_CODEX,
      NexusCoreNode.HELM_SYSTEMS,
    )
  }

  LaunchedEffect(engine.currentCustomGame, engine.activeRankedMode) {
    if (engine.currentCustomGame == null) {
      RiftCalibrationState.enforceRankedFactoryDefaultsIfNeeded(engine)
    }
  }

  LaunchedEffect(latestCalibBroadcast?.updatedAtMs, engine.currentCustomGame) {
    val broadcast = latestCalibBroadcast
    val activeCustom = engine.currentCustomGame
    if (
      activeCustom != null &&
        broadcast != null &&
        (broadcast.customGameId == activeCustom.instanceId ||
          broadcast.customGameId == "global_custom" ||
          broadcast.customGameId == "custom")
    ) {
      RiftCalibrationState.applyRemoteCustomGameSyncPayload(
        broadcast.payloadJson,
        engine,
        context,
      )
      toastMessage = "CALIBRATION SYNCED BY ${broadcast.authorCallsign.uppercase(Locale.US)}"
      toastVersion++
    }
  }

  LaunchedEffect(
    isNexusShellOpen,
    RiftCalibrationState.isCalibrationModalOpen,
    engine.hasJoinedMatch,
    frameTick,
  ) {
    val isInMenu =
      isNexusShellOpen ||
        RiftCalibrationState.isCalibrationModalOpen ||
        !engine.hasJoinedMatch
    engine.isInLobbyStaging = isInMenu
    if (isInMenu) {
      engine.localPlayer.isIdleDraining = false
      engine.localPlayer.playfieldIdleTimer = 0f
      engine.localPlayer.safeZoneStayTimer = 0f
      engine.localPlayer.safeZoneLockoutTimer = 0f
    } else {
      arenaViewRef?.requestFocus()
    }
  }

  BackHandler {
    if (RiftCalibrationState.isUiUnlockedForDragging && RiftCalibrationState.isCalibrationModalOpen) {
      RiftCalibrationState.isUiUnlockedForDragging = false
      RiftCalibrationState.isCalibrationModalOpen = false
      hudDragOpenedFromHelm = false
      openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
    } else if (RiftCalibrationState.isCalibrationModalOpen) {
      RiftCalibrationState.isCalibrationModalOpen = false
    } else if (showFullChangelogModal) {
      showFullChangelogModal = false
    } else if (showExitTutorialConfirmModal) {
      showExitTutorialConfirmModal = false
    } else if (!isNexusShellOpen && engine.isEphemeralPracticeRift) {
      showExitTutorialConfirmModal = true
    } else if (isNexusShellOpen && activeNexusNode != NexusCoreNode.ORBITAL_HUB) {
      activeNexusNode = NexusCoreNode.ORBITAL_HUB
    } else if (isNexusShellOpen && activeNexusNode == NexusCoreNode.ORBITAL_HUB) {
      if (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift) {
        isNexusShellOpen = false
      }
    } else {
      openNexusNode(NexusCoreNode.ORBITAL_HUB)
    }
  }

  val isLiveHudDragPillOpen =
    RiftCalibrationState.isUiUnlockedForDragging && RiftCalibrationState.isCalibrationModalOpen

  val isAnyModalCoveringArena =
    (isNexusShellOpen ||
      showFullChangelogModal ||
      showExitTutorialConfirmModal ||
      needsInitialSwornCallsign) && !isLiveHudDragPillOpen

  val isHubOverwatchVisible =
    isNexusShellOpen &&
      activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
      !showFullChangelogModal &&
      !needsInitialSwornCallsign &&
      !isLiveHudDragPillOpen

  val overwatchInstances =
    remember(
      mergedLivePilots,
      cloudPublicCustomConfigs,
      callsign,
      frameTick,
      engine.hasJoinedMatch,
      engine.isEphemeralPracticeRift,
      engine.activeRankedMode,
      engine.currentCustomGame?.instanceId,
    ) {
      val cleanHumans = mergedLivePilots
      val publicHourResetSec =
        (3600 - ((System.currentTimeMillis() / 1000L) % 3600L).toInt()).coerceIn(1, 3600)

      fun humanStatsForSector(sectorTag: String, fallbackSimResonance: Int): Triple<Int, Int, Int> {
        val matching =
          cleanHumans.filter { p ->
            val pSec = p.sectorId.trim()
            if (sectorTag.equals("SECTOR_CONVERGENCE", ignoreCase = true)) {
              pSec.equals("SECTOR_CONVERGENCE", ignoreCase = true) ||
                pSec.equals("FFA", ignoreCase = true)
            } else {
              pSec.equals(sectorTag, ignoreCase = true)
            }
          }
        if (matching.isEmpty()) {
          val simAvg = (fallbackSimResonance / 6).coerceAtLeast(180)
          return Triple(0, fallbackSimResonance, simAvg)
        }
        val combinedRes =
          matching.sumOf { p ->
            if (p.liveResonance > 0L) p.liveResonance.toInt()
            else (p.bounty.toInt() / 2).coerceAtLeast(180)
          }
        val avgRes = (combinedRes / matching.size).coerceAtLeast(0)
        return Triple(matching.size, combinedRes, avgRes)
      }

      val list = mutableListOf<OverwatchRiftInstance>()

      // 1. Always-running public Sector Convergence (1-hour reset)
      val (pCount1Raw, cRes1, avgRes1) = humanStatsForSector("SECTOR_CONVERGENCE", 1420)
      val pCount1 =
        maxOf(
          pCount1Raw,
          engine.getHumanPilotCountForSectorKey("SECTOR_CONVERGENCE", RankedGameMode.SECTOR_CONVERGENCE),
        )
      list.add(
        OverwatchRiftInstance(
          key = "SECTOR_CONVERGENCE",
          modeTitle = RankedGameMode.SECTOR_CONVERGENCE.title.uppercase(Locale.US),
          riftLabel = "",
          rankedMode = RankedGameMode.SECTOR_CONVERGENCE,
          customConfig = null,
          pilotCount = pCount1,
          combinedResonance = cRes1,
          seedSalt = 101,
          avgResonance = avgRes1,
          remainingSeconds = publicHourResetSec,
        )
      )

      // 2. Always-running public Flux Core (1-hour reset)
      val (pCount3Raw, cRes3, avgRes3) = humanStatsForSector("FLUX_CORE", 1080)
      val pCount3 =
        maxOf(
          pCount3Raw,
          engine.getHumanPilotCountForSectorKey("FLUX_CORE", RankedGameMode.FLUX_CORE),
        )
      list.add(
        OverwatchRiftInstance(
          key = "FLUX_CORE",
          modeTitle = RankedGameMode.FLUX_CORE.title.uppercase(Locale.US),
          riftLabel = "",
          rankedMode = RankedGameMode.FLUX_CORE,
          customConfig = null,
          pilotCount = pCount3,
          combinedResonance = cRes3,
          seedSalt = 202,
          avgResonance = avgRes3,
          remainingSeconds = publicHourResetSec,
        )
      )

      // 3. Strictly your own active Custom Game ONLY if baseMode is SECTOR_CONVERGENCE (FFA) or FLUX_CORE
      val ownEligibleCustoms =
        buildList {
          val seen = hashSetOf<String>()
          val activeJoinedInstanceId =
            if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
              engine.currentCustomGame?.instanceId.orEmpty()
            } else {
              ""
            }
          for (c in cloudPublicCustomConfigs + engine.activeCustomGames) {
            val isAllowedBase =
              c.baseMode == RankedGameMode.SECTOR_CONVERGENCE ||
                c.baseMode == RankedGameMode.FLUX_CORE
            val isOwnCustom =
              (callsign.isNotBlank() && c.hostCallsign.equals(callsign, ignoreCase = true)) ||
                (activeJoinedInstanceId.isNotBlank() &&
                  c.instanceId.equals(activeJoinedInstanceId, ignoreCase = true))
            if (isAllowedBase && isOwnCustom && seen.add(c.instanceId.uppercase(Locale.US))) {
              add(c)
            }
          }
        }
      ownEligibleCustoms.forEach { cfg ->
        val sectorKey = "CUSTOM_${cfg.instanceId}"
        val simFallback = 720 + (kotlin.math.abs(cfg.instanceId.hashCode()) % 420)
        val (pCountRaw, cRes, avgRes) = humanStatsForSector(sectorKey, simFallback)
        val pCount = maxOf(pCountRaw, engine.getHumanPilotCountForSectorKey(sectorKey, cfg.baseMode))
        val customRemSec =
          if (cfg.matchDurationMinutes <= 0) publicHourResetSec
          else (cfg.matchDurationMinutes.coerceIn(1, 120) * 60)
        list.add(
          OverwatchRiftInstance(
            key = sectorKey,
            modeTitle = cfg.title.ifBlank { "CUSTOM • ${cfg.baseMode.title}" }.uppercase(Locale.US),
            riftLabel = "",
            rankedMode = cfg.baseMode,
            customConfig = cfg,
            pilotCount = pCount,
            combinedResonance = cRes,
            seedSalt = cfg.instanceId.hashCode(),
            avgResonance = avgRes,
            remainingSeconds = customRemSec,
          )
        )
      }

      // 4. Active Joined Match Priority: when currently deployed in any real match (including team
      // modes like Fracture / Rift Skirmish / Rift Control / Stasis Breach / Syndicate Wars or any
      // Custom Rift), prepend the player's actual active match so Overwatch mirrors its live title,
      // team bracket, pilot count, Resonance, and timer without allowing unjoined scouting.
      if (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift) {
        val activeSectorKey = engine.activeMatchSectorTag()
        val activeMode = engine.effectiveModeRules()
        val activeCustom = engine.currentCustomGame
        val activePilotCount = maxOf(1, engine.ships.count { it.isHuman })
        val activeCombinedResonance =
          engine.ships
            .filter { it.isHuman }
            .sumOf {
              if (it.isLocalPlayer) engine.liveResonance
              else it.liveResonanceRating.coerceAtLeast(0)
            }
            .coerceAtLeast(engine.liveResonance)
        val activeAvgResonance =
          (activeCombinedResonance / activePilotCount.coerceAtLeast(1)).coerceAtLeast(0)
        val activeRemainingSec =
          when (activeMode) {
            RankedGameMode.FRACTURE -> engine.fractureMatchTimerSec.toInt()
            RankedGameMode.RIFT_CONTROL -> engine.riftControlMatchTimerSec.toInt()
            RankedGameMode.STASIS_BREACH -> engine.stasisBreachMatchTimerSec.toInt()
            RankedGameMode.RIFT_SKIRMISH,
            RankedGameMode.SYNDICATE_WARS -> engine.skirmishRoundTimerSec.toInt()
            else -> (engine.publicMatchCycleLimitSec - engine.publicMatchDurationSec).toInt()
          }.coerceAtLeast(0)
        val activeMatchInstance =
          OverwatchRiftInstance(
            key = activeSectorKey,
            modeTitle =
              (activeCustom?.title?.takeIf { it.isNotBlank() } ?: activeMode.title)
                .uppercase(Locale.US),
            riftLabel =
              if (activeCustom != null) {
                "CUSTOM"
              } else if (engine.isTeamBasedRankedMode()) {
                "${engine.activeTeamSizeBracket}V${engine.activeTeamSizeBracket}"
              } else {
                ""
              },
            rankedMode = activeMode,
            customConfig = activeCustom,
            pilotCount = activePilotCount,
            combinedResonance = activeCombinedResonance,
            seedSalt = engine.currentArenaSeed,
            avgResonance = activeAvgResonance,
            remainingSeconds = activeRemainingSec,
          )
        list.removeAll { it.key.equals(activeSectorKey, ignoreCase = true) }
        list.add(0, activeMatchInstance)
      }

      list.toList()
    }

  val effectiveOverwatchInstance =
    remember(
      overwatchInstances,
      userSelectedOverwatchKey,
      favoriteOverwatchKey,
      engine.hasJoinedMatch,
      engine.isEphemeralPracticeRift,
      engine.activeMatchSectorTag(),
    ) {
      if (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift) {
        val activeSectorKey = engine.activeMatchSectorTag()
        return@remember overwatchInstances.firstOrNull {
          it.key.equals(activeSectorKey, ignoreCase = true)
        } ?: overwatchInstances.first()
      }
      val normUserKey = userSelectedOverwatchKey.removeSuffix("_1")
      val normFavKey = favoriteOverwatchKey.removeSuffix("_1")
      val manualMatch =
        if (userSelectedOverwatchKey.isNotBlank()) {
          overwatchInstances.firstOrNull { it.key == userSelectedOverwatchKey || it.key == normUserKey }
        } else {
          null
        }
      val favMatch =
        if (favoriteOverwatchKey.isNotBlank()) {
          overwatchInstances.firstOrNull { it.key == favoriteOverwatchKey || it.key == normFavKey }
        } else {
          null
        }
      when {
        manualMatch != null -> manualMatch
        favMatch != null -> favMatch
        else -> {
          val humanPopulated = overwatchInstances.filter { it.pilotCount > 0 }
          if (humanPopulated.isNotEmpty()) {
            humanPopulated.maxWithOrNull(
              compareBy<OverwatchRiftInstance> { it.combinedResonance }
                .thenBy { it.pilotCount }
            ) ?: overwatchInstances.first()
          } else {
            overwatchInstances.maxByOrNull { it.combinedResonance } ?: overwatchInstances.first()
          }
        }
      }
    }

  var overwatchZoomUi by remember { mutableFloatStateOf(1.0f) }

  DisposableEffect(lifecycleOwner, sfx) {
    val isCurrentlyResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    RiftSoundSynthesizer.notifyAppForegroundState(isCurrentlyResumed)
    sfx.setAppForeground(isCurrentlyResumed)
    arenaViewRef?.onHostForegroundChanged(isCurrentlyResumed)

    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> {
          RiftSoundSynthesizer.notifyAppForegroundState(true)
          sfx.setAppForeground(true)
          arenaViewRef?.onHostForegroundChanged(true)
        }
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP,
        Lifecycle.Event.ON_DESTROY -> {
          if (event == Lifecycle.Event.ON_PAUSE) {
            drainArenaRsiPerfSnapshotNow()
          }
          RiftSoundSynthesizer.notifyAppForegroundState(false)
          sfx.setAppForeground(false)
          arenaViewRef?.onHostForegroundChanged(false)
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      sfx.setAppForeground(false)
    }
  }

  LaunchedEffect(effectiveOverwatchInstance.key) {
    overwatchZoomUi = 1.0f
    arenaViewRef?.resetOverwatchCamera()
  }

  LaunchedEffect(
    isHubOverwatchVisible,
    effectiveOverwatchInstance.key,
    engine.hasJoinedMatch,
  ) {
    if (isHubOverwatchVisible) {
      drainArenaRsiPerfSnapshotNow()
    }
    arenaViewRef?.isHubOverwatchMode = isHubOverwatchVisible
    if (isHubOverwatchVisible && !engine.hasJoinedMatch) {
      engine.configureHubOverwatchInstance(
        instanceKey = effectiveOverwatchInstance.key,
        rankedMode = effectiveOverwatchInstance.rankedMode,
        customConfig = effectiveOverwatchInstance.customConfig,
        seedSalt = effectiveOverwatchInstance.seedSalt,
      )
      engine.updateRemotePilots(mergedLivePilots, currentUserId)
    } else if (!isHubOverwatchVisible) {
      engine.isHubOverwatchActive = false
      overwatchZoomUi = 1.0f
      arenaViewRef?.resetOverwatchCamera()
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF02050B))
        .onPreviewKeyEvent { keyEvent ->
          val native = keyEvent.nativeKeyEvent
          if (native.action == KeyEvent.ACTION_DOWN && native.repeatCount == 0) {
            when (native.keyCode) {
              KeyEvent.KEYCODE_BUTTON_START -> {
                RiftCalibrationState.gamepadConnected = true
                val isHangarBayOpen =
                  isNexusShellOpen &&
                    activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
                    (hubRequestedSideBay == "HANGAR_BAY" || hubRequestedSideBay == "RIFT_FRAME_BAY")
                if (isHangarBayOpen) {
                  isNexusShellOpen = false
                } else {
                  openNexusNode(NexusCoreNode.HANGAR_DECK)
                }
                sfx.playMutedClick()
                true
              }

              KeyEvent.KEYCODE_BUTTON_SELECT -> {
                RiftCalibrationState.gamepadConnected = true
                if (RiftCalibrationState.isUiUnlockedForDragging) {
                  RiftCalibrationState.isUiUnlockedForDragging = false
                  RiftCalibrationState.isCalibrationModalOpen = false
                  hudDragOpenedFromHelm = false
                  openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                } else {
                  RiftCalibrationState.isCalibrationModalOpen = false
                  val isHelmOpen =
                    isNexusShellOpen &&
                      activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
                      hubRequestedSideBay == "HELM_CODEX_BAY"
                  if (isHelmOpen) {
                    isNexusShellOpen = false
                  } else {
                    openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                  }
                }
                sfx.playMutedClick()
                true
              }

              KeyEvent.KEYCODE_BUTTON_L1 -> {
                if (isNexusShellOpen) {
                  RiftCalibrationState.gamepadConnected = true
                  val curIdx = orderedNexusNodes.indexOf(activeNexusNode)
                  val nextIdx = if (curIdx <= 0) orderedNexusNodes.lastIndex else curIdx - 1
                  openNexusNode(orderedNexusNodes[nextIdx])
                  sfx.playMutedClick()
                  true
                } else {
                  false
                }
              }

              KeyEvent.KEYCODE_BUTTON_R1 -> {
                if (isNexusShellOpen) {
                  RiftCalibrationState.gamepadConnected = true
                  val curIdx = orderedNexusNodes.indexOf(activeNexusNode)
                  val nextIdx =
                    if (curIdx < 0 || curIdx >= orderedNexusNodes.lastIndex) 0 else curIdx + 1
                  openNexusNode(orderedNexusNodes[nextIdx])
                  sfx.playMutedClick()
                  true
                } else {
                  false
                }
              }

              KeyEvent.KEYCODE_BUTTON_B,
              KeyEvent.KEYCODE_ESCAPE -> {
                if (!isNexusShellOpen && engine.isEphemeralPracticeRift) {
                  showExitTutorialConfirmModal = !showExitTutorialConfirmModal
                  sfx.playMutedClick()
                  true
                } else {
                  false
                }
              }

              else -> false
            }
          } else {
            false
          }
        }
        .testTag("rift_arena_native_container")
  ) {
    // 1. High-Performance 120Hz Native Canvas View (Unscaled 1:1 Device Pixels)
    AndroidView(
      modifier = Modifier.fillMaxSize().testTag("rift_arena_canvas_view"),
      factory = { ctx ->
        RiftArenaView(
          context = ctx,
          engine = engine,
          onHudTelemetryTick = { fps ->
            currentFps = fps
            frameTick++
          },
          onGamepadCycleCameraZoom = { deltaSteps ->
            val nextZoom = (cameraZoom + deltaSteps * 0.15f).coerceIn(0.50f, 1.50f)
            cameraZoom = nextZoom
            engine.cameraZoom = nextZoom
            localPrefs.setCameraZoom(nextZoom)
          },
          onGamepadToggleHangar = {
            val isHangarBayOpen =
              isNexusShellOpen &&
                activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
                (hubRequestedSideBay == "HANGAR_BAY" || hubRequestedSideBay == "RIFT_FRAME_BAY")
            if (isHangarBayOpen) {
              isNexusShellOpen = false
            } else {
              openNexusNode(NexusCoreNode.HANGAR_DECK)
            }
            sfx.playMutedClick()
          },
          onGamepadToggleCalibration = {
            if (RiftCalibrationState.isUiUnlockedForDragging) {
              RiftCalibrationState.isUiUnlockedForDragging = false
              RiftCalibrationState.isCalibrationModalOpen = false
              hudDragOpenedFromHelm = false
              openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
            } else {
              RiftCalibrationState.isCalibrationModalOpen = false
              val isHelmOpen =
                isNexusShellOpen &&
                  activeNexusNode == NexusCoreNode.ORBITAL_HUB &&
                  hubRequestedSideBay == "HELM_CODEX_BAY"
              if (isHelmOpen) {
                isNexusShellOpen = false
              } else {
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
              }
            }
            sfx.playMutedClick()
          },
          onGamepadOpenNexus = {
            openNexusNode(NexusCoreNode.ORBITAL_HUB)
            sfx.playMutedClick()
          },
        ).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          isModalOverlayOpen = isAnyModalCoveringArena
          isHubOverwatchMode = isHubOverwatchVisible
          arenaViewRef = this
        }
      },
      update = { view ->
        view.isModalOverlayOpen = isAnyModalCoveringArena
        view.isHubOverwatchMode = isHubOverwatchVisible
      },
    )

    // 2. Fullscreen Combat HUD Overlay Scaled Under the 960x540 Virtual Reference Viewport
    DeviceAwareModalAutoScaler(bypassScaling = false) {
      RiftHudOverlay(
        engine = engine,
        fps = currentFps,
        sfxEnabled = sfxEnabled,
        unreadCommsCount = unreadCommsCount,
        toastMessage = toastMessage,
        frameTick = frameTick,
        cameraZoom = cameraZoom,
        isModalOpen = isAnyModalCoveringArena,
        onOpenHangar = { openNexusNode(NexusCoreNode.HANGAR_DECK) },
        onOpenCodex = {
          openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
        },
        onOpenSyndicateCommand = {
          syndicateStatusBanner = null
          syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
          openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
        },
        onOpenArmadaFleet = {
          syndicateSubDeck = SyndicateCitadelSubDeck.STRIKE_WING
          openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
        },
        onOpenComms = {
          nexusInitialLayoutMode = NexusHubLayoutMode.SPLIT_COMMAND
          openNexusNode(NexusCoreNode.SUBSPACE_COMMS)
        },
        onOpenDossier = {
          archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
          openNexusNode(NexusCoreNode.ARCHIVE_CODEX)
        },
        onOpenProgression = {
          openNexusNode(NexusCoreNode.RIFT_CONDUIT)
        },
        onOpenSettings = { openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0) },
        onCycleCameraZoom = {
          val nextZoom =
            when {
              cameraZoom < 0.70f -> 0.75f
              cameraZoom < 0.95f -> 1.0f
              cameraZoom < 1.20f -> 1.25f
              cameraZoom < 1.45f -> 1.5f
              else -> 0.5f
            }
          cameraZoom = nextZoom
          engine.cameraZoom = nextZoom
          localPrefs.setCameraZoom(nextZoom)
          toastMessage = String.format(Locale.US, "CAMERA FOV SET TO %.2fx", nextZoom)
          toastVersion++
        },
        isNexusStreaming = isNexusStreaming,
        onOpenNexus = {
          nexusInitialLayoutMode = NexusHubLayoutMode.SPLIT_COMMAND
          openNexusNode(NexusCoreNode.ORBITAL_HUB)
        },
        onLeaveRiftToHub = {
          drainArenaRsiPerfSnapshotNow()
          pendingStagedLaunch = null
          suspendedActiveMatch = null
          val penalty = engine.exitActiveMatchToHub()
          if (penalty > 0) {
            localPrefs.setLiveResonance(engine.liveResonance, currentUserId)
          }
          nexusInitialLayoutMode = NexusHubLayoutMode.SPLIT_COMMAND
          openNexusNode(NexusCoreNode.ORBITAL_HUB)
          viewModel.setActiveSector("HUB")
          pushLivePilotHeartbeatNow(sectorOverride = "HUB")
          toastMessage =
            if (penalty > 0) "EXITED RIFT (-$penalty LIVE RESONANCE)"
            else "EXITED RIFT • NO PENALTY"
          toastVersion++
          frameTick++
        },
        onRequestExitTutorial = {
          showExitTutorialConfirmModal = true
          sfx.playMutedClick()
        },
        onOpenModes = {
          nexusInitialLayoutMode = NexusHubLayoutMode.DECK_ONLY
          openNexusNode(NexusCoreNode.CONVERGENCE_GATE)
        },
        onEngageBrake = {
          engine.engageManualBrake()
          frameTick++
        },
        onToggleMultifire = {
          engine.toggleMultifire()
          frameTick++
        },
      )
    }

    // 3. Single Persistent NEXUS CORE Spatial Shell & Overlays Under Global DeviceAwareModalAutoScaler
    val hasAnyModalVisible =
      isNexusShellOpen ||
        showFullChangelogModal ||
        showExitTutorialConfirmModal ||
        isLiveHudDragPillOpen ||
        needsInitialSwornCallsign ||
        matchmakingQueueState.isQueueActive ||
        matchmakingQueueState.noticeMessage != null

    if (hasAnyModalVisible) {
      DeviceAwareModalAutoScaler(bypassScaling = false) {
        Box(modifier = Modifier.fillMaxSize()) {
          if (isNexusShellOpen) {
            val rawCloudLeaderboard =
              (leaderboardState as? UiState.Success)?.data ?: emptyList()
            val realSwornCloudLeaderboard =
              remember(rawCloudLeaderboard) {
                rawCloudLeaderboard.filter { entry ->
                  val cleanSyn = RiftGameEngine.cleanTag(entry.syndicateTag)
                  val cleanName = entry.callsign.trim().uppercase(Locale.US)
                  cleanName.isNotBlank() &&
                    !cleanName.contains("[BOT]") &&
                    !cleanName.startsWith("RFT-") &&
                    cleanName != "COMMANDER" &&
                    cleanSyn != "BOT" &&
                    cleanSyn != "RFT" &&
                    cleanSyn != "GUEST"
                }
              }

            val onlineHumanPilotsList = mergedLivePilots

            val highestBountySummary =
              remember(
                realSwornCloudLeaderboard,
                engine.allTimeBountyPeak,
                isGoogleAuthenticated,
                callsign,
                syndicateTag,
                frameTick,
              ) {
                val topCloudEntry = realSwornCloudLeaderboard.maxByOrNull { it.allTimeBounty }
                val topRemoteHumanShip =
                  engine.ships
                    .filter { s ->
                      s != engine.localPlayer &&
                        s.isHuman &&
                        !s.callsign.contains("[BOT]", ignoreCase = true) &&
                        !s.callsign.startsWith("RFT-", ignoreCase = true) &&
                        RiftGameEngine.cleanTag(s.syndicateTag) !in
                          setOf("BOT", "RFT", "GUEST")
                    }
                    .maxByOrNull { it.bounty }

                val cloudMax = topCloudEntry?.allTimeBounty ?: 0L
                val localIsSworn =
                  isGoogleAuthenticated &&
                    callsign.isNotBlank() &&
                    !callsign.startsWith("RFT-", ignoreCase = true) &&
                    !callsign.contains("[BOT]", ignoreCase = true) &&
                    callsign != "COMMANDER"
                val localMax =
                  if (localIsSworn) {
                    maxOf(
                      engine.allTimeBountyPeak,
                      allTimePeakSnapshot?.bountyReached?.toLong() ?: 0L,
                    )
                  } else {
                    0L
                  }
                val remoteLiveMax = (topRemoteHumanShip?.bounty ?: 0).toLong()

                when {
                  cloudMax >= localMax &&
                    cloudMax >= remoteLiveMax &&
                    cloudMax > 0L &&
                    topCloudEntry != null -> {
                    val tag = RiftGameEngine.cleanTag(topCloudEntry.syndicateTag)
                    val prefix = if (tag.isNotBlank() && tag != "FREE") "[$tag] " else ""
                    "$prefix${topCloudEntry.callsign} (${topCloudEntry.allTimeBounty})"
                  }
                  localIsSworn && localMax >= remoteLiveMax && localMax > 0L -> {
                    val cleanSyn = RiftGameEngine.cleanTag(syndicateTag)
                    val prefix =
                      if (
                        cleanSyn.isNotBlank() &&
                          cleanSyn !in setOf("GUEST", "FREE", "RFT", "BOT")
                      ) {
                        "[$cleanSyn] "
                      } else {
                        ""
                      }
                    "$prefix$callsign ($localMax)"
                  }
                  topRemoteHumanShip != null && remoteLiveMax > 0L -> {
                    val cleanSyn = RiftGameEngine.cleanTag(topRemoteHumanShip.syndicateTag)
                    val prefix =
                      if (
                        cleanSyn.isNotBlank() &&
                          cleanSyn !in setOf("GUEST", "FREE", "RFT", "BOT")
                      ) {
                        "[$cleanSyn] "
                      } else {
                        ""
                      }
                    "$prefix${topRemoteHumanShip.callsign} (${topRemoteHumanShip.bounty})"
                  }
                  else -> "NO SWORN RECORD"
                }
              }

            val activeShipTitle =
              remember(engine.localPlayer.shipId, activeCustomSlot, frameTick) {
                engine.formatShipLabel(engine.localPlayer)
              }

            val buildLiveSnapshot: () -> String = {
              RiftNexusKnowledge.compileLiveSnapshot(
                engine = engine,
                localPrefs = localPrefs,
                currentUserId = currentUserId,
                callsign = callsign,
                syndicateTag = syndicateTag,
                syndicateName = syndicateName,
                cloudLeaderboard = realSwornCloudLeaderboard,
                allTimePeakSnapshot =
                  localPrefs.getAllTimePeakBountySnapshot(currentUserId)
                    ?: allTimePeakSnapshot,
                pvpPeakSnapshot =
                  localPrefs.getPvpPeakBountySnapshot(currentUserId) ?: pvpPeakSnapshot,
                syndicateHistory =
                  localPrefs.getSyndicateServiceHistory(currentUserId)
                    .ifEmpty { syndicateHistory },
              )
            }

            val hasAnyShipResonance =
              remember(shipResonancesState, engine.liveResonance, frameTick) {
                engine.liveResonance > 0 ||
                  (1..10).any { shipIdx ->
                    maxOf(shipResonancesState[shipIdx] ?: 0, engine.getShipResonance(shipIdx)) > 0
                  }
              }
            val bestShipId =
              remember(
                currentUserId,
                selectedShipId,
                allTimePeakSnapshot,
                pvpPeakSnapshot,
                shipResonancesState,
                hasAnyShipResonance,
                frameTick,
              ) {
                if (!hasAnyShipResonance) 0
                else localPrefs.getBestShipId(currentUserId, 1).coerceIn(1, 10)
              }
            LaunchedEffect(
              bestShipId,
              hasExplicitHangarLock,
              currentUserId,
              engine.isShipLockedForMatch,
              engine.hasJoinedMatch,
            ) {
              if (!hasExplicitHangarLock && !engine.isShipLockedForMatch && !engine.hasJoinedMatch) {
                val targetBest = if (bestShipId in 1..10) bestShipId else 1
                if (selectedShipId != targetBest) {
                  selectedShipId = targetBest
                }
                if (engine.localPlayer.shipId != targetBest) {
                  engine.switchLocalPlayerShip(targetBest, forceFromHangar = true)
                  syncEquippedCosmeticsToEngine(engine)
                }
              }
            }
            val hangarCardShipId =
              if (hasExplicitHangarLock || engine.isShipLockedForMatch) {
                selectedShipId.coerceIn(1, 10)
              } else if (bestShipId in 1..10) {
                bestShipId
              } else {
                selectedShipId.coerceIn(1, 10)
              }
            val hangarCardShipSummary =
              remember(
                hangarCardShipId,
                bestShipId,
                hasExplicitHangarLock,
                engine.isShipLockedForMatch,
                activeCustomSlot,
                activeShipTitle,
                frameTick,
              ) {
                val baseTitle =
                  if (hangarCardShipId == 10) {
                    "RIFT FRAME"
                  } else if (hangarCardShipId == engine.localPlayer.shipId) {
                    activeShipTitle
                  } else {
                    RiftCodex.getAllNineShips()
                      .find { it.id == hangarCardShipId }
                      ?.name
                      ?.replace(Regex("^[0-9]+-"), "")
                      ?.uppercase(Locale.US) ?: activeShipTitle
                  }
                val prefix =
                  when {
                    hasExplicitHangarLock || engine.isShipLockedForMatch -> "CHARGED"
                    bestShipId in 1..10 -> "BEST"
                    else -> "CHARGED"
                  }
                "$prefix|$baseTitle"
              }
            val canAccessSyndicate =
              remember(syndicateTag, callsign, syndicateChannelsRefreshKey) {
                localPrefs.canAccessSyndicateChannels(syndicateTag, callsign, syndicateTag)
              }
            val customSyndicateChannels =
              remember(syndicateTag, syndicateChannelsRefreshKey) {
                localPrefs.getSyndicateCustomChannels(syndicateTag)
              }
            val invitedSyndicateGuests =
              remember(syndicateTag, syndicateChannelsRefreshKey) {
                localPrefs.getSyndicateInvitedGuests(syndicateTag)
              }
            val syndicateWarRecord =
              remember(syndicateTag, syndicateChannelsRefreshKey, frameTick) {
                localPrefs.getSyndicateWarRecord(syndicateTag)
              }
            val syndicateFriends =
              remember(syndicateTag, frameTick, friendsRefreshKey, currentUserId) {
                localPrefs.getFriendsList(currentUserId)
              }
            val humanPilotsOnline =
              remember(frameTick, sectorPilotsState, onlineHumanPilotsList, isDeviceOnline, isGoogleAuthenticated) {
                if (!isDeviceOnline) {
                  0
                } else {
                  val remoteDistinct =
                    onlineHumanPilotsList
                      .map { it.userId.ifBlank { it.id } }
                      .filter { it.isNotBlank() && it != currentUserId }
                      .distinct()
                      .size
                  val combinedOnline = if (isGoogleAuthenticated) 1 + remoteDistinct else remoteDistinct.coerceAtLeast(1)
                  maxOf(engine.getTotalHumanPilotsOnline(), combinedOnline)
                }
              }
            val syndicateOnlineCount =
              remember(syndicateTag, frameTick, friendsRefreshKey, sectorPilotsState, onlineHumanPilotsList) {
                val cleanSyn = RiftGameEngine.cleanTag(syndicateTag)
                if (
                  cleanSyn == "GUEST" ||
                    cleanSyn == "FREE" ||
                    cleanSyn == "RFT" ||
                    cleanSyn == "BOT" ||
                    cleanSyn.isEmpty()
                ) {
                  0
                } else {
                  val remoteSynOnline =
                    onlineHumanPilotsList
                      .mapNotNull { st ->
                        val rUid = st.userId.ifEmpty { st.id }
                        if (
                          rUid.isNotBlank() &&
                            rUid != currentUserId &&
                            RiftGameEngine.cleanTag(st.syndicateTag) == cleanSyn
                        ) {
                          rUid
                        } else {
                          null
                        }
                      }
                      .distinct()
                      .size
                  1 + remoteSynOnline
                }
              }
            val strikeWingOnlineCount =
              remember(frameTick, friendsRefreshKey, sectorPilotsState, onlineHumanPilotsList) {
                val activeWing = engine.activeArmadaName.trim()
                if (activeWing.isBlank()) {
                  0
                } else {
                  val slotCallsigns =
                    engine.activeArmadaSlots
                      .filter { !it.isLeader && it.callsign.isNotBlank() }
                      .map { it.callsign.uppercase(Locale.US) }
                      .toSet()
                  val remoteWingUids =
                    onlineHumanPilotsList
                      .mapNotNull { st ->
                        val rUid = st.userId.ifEmpty { st.id }
                        if (
                          rUid.isNotBlank() &&
                            rUid != currentUserId &&
                            (st.armadaName.trim().equals(activeWing, ignoreCase = true) ||
                              st.callsign.trim().uppercase(Locale.US) in slotCallsigns)
                        ) {
                          rUid
                        } else {
                          null
                        }
                      }
                      .toMutableSet()
                  syndicateFriends.forEach { fr ->
                    if (
                      fr.isOnline &&
                        fr.uid.isNotBlank() &&
                        fr.uid != currentUserId &&
                        (fr.currentArmadaName.trim().equals(activeWing, ignoreCase = true) ||
                          fr.callsign.trim().uppercase(Locale.US) in slotCallsigns)
                    ) {
                      remoteWingUids.add(fr.uid)
                    }
                  }
                  (1 + remoteWingUids.size).coerceAtMost(5)
                }
              }
            val presetArmadasReadyCount =
              remember(frameTick, friendsRefreshKey) {
                val activeArmadaCount = if (engine.activeArmadaName.isNotBlank()) 1 else 0
                val friendArmadas =
                  syndicateFriends
                    .filter { it.isOnline && it.currentArmadaName.isNotBlank() }
                    .map { it.currentArmadaName }
                    .distinct()
                    .size
                activeArmadaCount + friendArmadas
              }

            val activeModuleKey =
              when (activeNexusNode) {
                NexusCoreNode.ORBITAL_HUB,
                NexusCoreNode.SUBSPACE_COMMS,
                NexusCoreNode.CONVERGENCE_GATE -> "NEXUS"
                NexusCoreNode.HANGAR_DECK -> "HANGAR"
                NexusCoreNode.RIFT_CONDUIT -> "PROGRESSION"
                NexusCoreNode.SYNDICATE_CITADEL ->
                  if (syndicateSubDeck == SyndicateCitadelSubDeck.STRIKE_WING) "ARMADA"
                  else "SYNDICATES"
                NexusCoreNode.ARCHIVE_CODEX -> "DOSSIER"
                NexusCoreNode.STAR_FORGE,
                NexusCoreNode.HELM_SYSTEMS ->
                  if (helmInitialSubDeck == 3) "CODEX" else "SETTINGS"
              }

            val saveCustomSlotShared: (CustomShipLoadoutSlot) -> Unit = { updatedSlot ->
              activeCustomSlot = updatedSlot
              localPrefs.saveCustomShipSlot(updatedSlot, currentUserId)
              RiftCodex.updateActiveCustomShipSlot(updatedSlot)
              engine.spentCustomizationPoints = updatedSlot.totalAllocatedPoints()
              engine.syncLocalPlayerCustomShipSpec()
              pushCloudProgressionNow()
            }
            val switchCustomSlotShared: (String) -> Unit = { targetSlotId ->
              val normTarget = CustomShipLoadoutSlot.normalizeSlotId(targetSlotId)
              val resolvedTarget =
                if (RiftProgressionCatalog.isFrameSlotActive(normTarget, engine.liveResonance, isFrameBPurchasedNow())) {
                  normTarget
                } else {
                  "Frame A"
                }
              activeCustomSlotId = resolvedTarget
              localPrefs.setActiveCustomSlotId(resolvedTarget, currentUserId)
              val loaded = localPrefs.getCustomShipSlot(resolvedTarget, currentUserId)
              activeCustomSlot = loaded
              RiftCodex.updateActiveCustomShipSlot(loaded)
              engine.spentCustomizationPoints = loaded.totalAllocatedPoints()
              engine.syncLocalPlayerCustomShipSpec()
              sfx.playPrize()
            }
            val unlockCustomSlotShared: (String) -> Boolean = { targetSlotId ->
              val normSlotId = CustomShipLoadoutSlot.normalizeSlotId(targetSlotId)
              val gate = RiftProgressionCatalog.getFrameSlotGate(normSlotId)
              if (normSlotId == "Frame B") {
                val cost = gate.shardCost
                if (isFrameBPurchasedNow() || RiftBillingManager.canAffordShardSpend(engine.riftShards, cost)) {
                  if (!isFrameBPurchasedNow() && cost > 0L) {
                    engine.riftShards = RiftBillingManager.computeBalanceAfterSpend(engine.riftShards, cost)
                    localPrefs.setRiftShards(engine.riftShards, currentUserId)
                    engine.unlockedExtraSlots++
                  }
                  localPrefs.setCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, true, currentUserId)
                  localPrefs.setCustomSlotUnlocked("Frame B", true, currentUserId)
                  slot9BUnlocked = true
                  switchCustomSlotShared("Frame B")
                  pushCloudProgressionNow()
                  engine.onStatsUpdated()
                  true
                } else {
                  false
                }
              } else if (RiftProgressionCatalog.isFrameSlotActive(normSlotId, engine.liveResonance, isFrameBPurchasedNow())) {
                switchCustomSlotShared(normSlotId)
                pushCloudProgressionNow()
                engine.onStatsUpdated()
                true
              } else {
                false
              }
            }
            val toggleSfxShared: () -> Unit = {
              sfxEnabled = !sfxEnabled; sfx.enabled = sfxEnabled; localPrefs.setSfxEnabled(sfxEnabled)
            }
            val toggleMusicShared: () -> Unit = {
              musicEnabled = !musicEnabled; localPrefs.setMusicEnabled(musicEnabled); sfx.setMusicEnabled(musicEnabled)
            }
            val changeMusicBpmShared: (Int) -> Unit = { newBpm ->
              val clamped = newBpm.coerceIn(60, 180)
              musicBpm = clamped; sfx.setMusicBpmLive(clamped)
              localPrefs.setMusicBpm(clamped)
            }
            val changeMusicVolShared: (Float) -> Unit = { newVol ->
              val clamped = newVol.coerceIn(0f, 1f)
              musicVolume = clamped; sfx.setMusicVolumeLive(clamped); localPrefs.setMusicVolume(clamped)
            }
            val changeSfxVolShared: (Float) -> Unit = { newVol ->
              val clamped = newVol.coerceIn(0f, 1f)
              sfxVolume = clamped; sfx.setSfxVolumeLive(clamped); localPrefs.setSfxVolume(clamped)
            }

            val deployDirectlyWithHangarShip: (RankedGameMode, Int, String?) -> Unit =
              { mode, bracket, sectorOverride ->
                if (mode == RankedGameMode.SYNDICATE_WARS) {
                  val (eligible, reason) = engine.canQueueSyndicateWars()
                  if (!eligible) {
                    sfx.playMutedClick()
                    toastMessage = reason
                    toastVersion++
                    syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
                    openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
                  } else {
                    val deployShipId =
                      if (hasExplicitHangarLock || engine.isShipLockedForMatch) {
                        selectedShipId.coerceIn(1, 10)
                      } else {
                        bestShipId.coerceIn(1, 10)
                      }
                    selectedShipId = deployShipId
                    localPrefs.setPreferredShipId(deployShipId, currentUserId)
                    enqueueOrExecuteResonanceMatchmaking(
                      modeTitle = mode.title.uppercase(Locale.US),
                      riftLabel = "${bracket}V${bracket}",
                      targetSectorKey = sectorOverride ?: mode.id,
                      rankedMode = mode,
                      isCustomInstance = false,
                      onExecuteLaunch = {
                        pendingStagedLaunch = null
                        suspendedActiveMatch = null
                        engine.isShipLockedForMatch = false
                        engine.switchLocalPlayerShip(deployShipId, forceFromHangar = true)
                        syncEquippedCosmeticsToEngine(engine)
                        selectedMode = mode.id
                        localPrefs.setPreferredMode(mode.id)
                        viewModel.setActiveSector(
                          engine.normalizeConvergenceSectorKey(sectorOverride?.takeIf { it.isNotBlank() } ?: mode.id)
                        )
                        engine.deployToRankedMode(
                          mode,
                          bracket,
                          sectorInstanceOverride = sectorOverride,
                        )
                        syncEquippedCosmeticsToEngine(engine)
                        engine.onStatsUpdated()
                        viewModel.setActiveSector(engine.activeMatchSectorTag())
                        engine.updateRemotePilots(mergedLivePilots, currentUserId)
                        engine.applyCachedOngoingSectorWorldIfPresent(currentUserId)
                        if (!sectorWorldStateJson.isNullOrBlank()) {
                          engine.applyRemoteSectorWorldStateJson(sectorWorldStateJson, currentUserId)
                        }
                        pushLivePilotHeartbeatNow()
                        isNexusShellOpen = false
                        sfx.playPrize()
                        toastMessage = "RIFTED INTO ${mode.title.uppercase(Locale.US)}"
                        toastVersion++
                        frameTick++
                      },
                    )
                  }
                } else {
                  val deployShipId =
                    if (hasExplicitHangarLock || engine.isShipLockedForMatch) {
                      selectedShipId.coerceIn(1, 10)
                    } else {
                      bestShipId.coerceIn(1, 10)
                    }
                  selectedShipId = deployShipId
                  localPrefs.setPreferredShipId(deployShipId, currentUserId)
                  val formatLabel =
                    when (mode) {
                      RankedGameMode.RIFT_SKIRMISH,
                      RankedGameMode.RIFT_CONTROL,
                      RankedGameMode.SYNDICATE_WARS -> "${bracket}V${bracket}"
                      else -> mode.teamFormatBadge
                    }
                  enqueueOrExecuteResonanceMatchmaking(
                    modeTitle = mode.title.uppercase(Locale.US),
                    riftLabel = formatLabel,
                    targetSectorKey = sectorOverride ?: mode.id,
                    rankedMode = mode,
                    isCustomInstance = false,
                    onExecuteLaunch = {
                      pendingStagedLaunch = null
                      suspendedActiveMatch = null
                      engine.isShipLockedForMatch = false
                      engine.switchLocalPlayerShip(deployShipId, forceFromHangar = true)
                      syncEquippedCosmeticsToEngine(engine)
                      selectedMode = mode.id
                      localPrefs.setPreferredMode(mode.id)
                      viewModel.setActiveSector(
                        engine.normalizeConvergenceSectorKey(sectorOverride?.takeIf { it.isNotBlank() } ?: mode.id)
                      )
                      engine.deployToRankedMode(
                        mode,
                        bracket,
                        sectorInstanceOverride = sectorOverride,
                      )
                      syncEquippedCosmeticsToEngine(engine)
                      engine.onStatsUpdated()
                      viewModel.setActiveSector(engine.activeMatchSectorTag())
                      engine.updateRemotePilots(mergedLivePilots, currentUserId)
                      engine.applyCachedOngoingSectorWorldIfPresent(currentUserId)
                      if (!sectorWorldStateJson.isNullOrBlank()) {
                        engine.applyRemoteSectorWorldStateJson(sectorWorldStateJson, currentUserId)
                      }
                      pushLivePilotHeartbeatNow()
                      isNexusShellOpen = false
                      sfx.playPrize()
                      toastMessage = "RIFTED INTO ${mode.title.uppercase(Locale.US)}"
                      toastVersion++
                      frameTick++
                    },
                  )
                }
              }

            val applyUnifiedCallsignRename: (String) -> Pair<Boolean, String> = { rawRequested ->
              val trimmedReq = rawRequested.trim()
              if (trimmedReq.equals(callsign, ignoreCase = true) && callsign.isNotBlank()) {
                Pair(true, "Callsign already active: $callsign")
              } else if (isGoogleAuthenticated && !localPrefs.isGuestBypassEnabled()) {
                val effectiveBalance = RiftBillingManager.effectiveShardBalance(engine.riftShards)
                val (success, savedOrError, remainingShards) =
                  localPrefs.changeSwornPilotCallsign(trimmedReq, effectiveBalance, currentUserId)
                if (success) {
                  val finalShards = RiftBillingManager.effectiveShardBalance(remainingShards)
                  engine.riftShards = finalShards
                  localPrefs.setRiftShards(finalShards, currentUserId)
                  callsign = savedOrError
                  engine.localPlayer.callsign = savedOrError
                  engine.syncLocalArmadaSelfSlot()
                  renamedCallsignInCurrentSession = true
                  needsInitialSwornCallsign = false
                  frameTick++
                  engine.onStatsUpdated()
                  pushLivePilotHeartbeatNow()
                  toastMessage = "SWORN PILOT CALLSIGN UPDATED TO $savedOrError"
                  toastVersion++
                  Pair(true, "Callsign updated to $savedOrError")
                } else {
                  Pair(false, savedOrError)
                }
              } else {
                val cleanGuest = localPrefs.setCallsign(trimmedReq)
                callsign = cleanGuest
                engine.localPlayer.callsign = cleanGuest
                engine.syncLocalArmadaSelfSlot()
                frameTick++
                engine.onStatsUpdated()
                Pair(true, "Drifter callsign updated to $cleanGuest")
              }
            }

            val renderModuleForNode: @Composable (NexusCoreNode) -> Unit = { targetNode ->
              when (targetNode) {
                NexusCoreNode.ORBITAL_HUB,
                NexusCoreNode.CONVERGENCE_GATE,
                NexusCoreNode.HANGAR_DECK,
                NexusCoreNode.RIFT_CONDUIT,
                NexusCoreNode.SYNDICATE_CITADEL,
                NexusCoreNode.ARCHIVE_CODEX,
                NexusCoreNode.HELM_SYSTEMS -> {
                  LaunchedEffect(targetNode) {
                    openNexusNode(targetNode)
                  }
                }

                NexusCoreNode.STAR_FORGE -> {
                  LaunchedEffect(targetNode) {
                    openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                  }
                }

                NexusCoreNode.SUBSPACE_COMMS -> Unit
              }
            }
            val embeddedModuleContent: (@Composable () -> Unit)? = null

            NexusAiConsoleModal(
              messages = nexusMessages,
              streamState = nexusStreamState,
              lastFailedQuestion = nexusViewModel.lastFailedQuestion,
              activeShipSummary = hangarCardShipSummary,
              pilotLevel = engine.pilotLevel,
              pointBudget = engine.getCustomizationPointsTotal(),
              highestBountySummary = highestBountySummary,
              onSendQuestion = { query ->
                nexusViewModel.askNexus(
                  rawQuestion = query,
                  liveTelemetrySnapshot = buildLiveSnapshot(),
                )
              },
              onRetryLastQuestion = {
                nexusViewModel.retryLastQuestion(
                  liveTelemetrySnapshot = buildLiveSnapshot(),
                )
              },
              onClearHistory = {
                nexusViewModel.clearConversation()
              },
              onCloseModal = {
                engine.isInLobbyStaging = !engine.hasJoinedMatch
                isNexusShellOpen = false
              },
              callsign = callsign,
              syndicateTag = syndicateTag,
              syndicateName = syndicateName,
              isGoogleAuthenticated = isGoogleAuthenticated,
              activeShipId = hangarCardShipId,
              bestShipId = bestShipId,
              riftShards = RiftBillingManager.effectiveShardBalance(engine.riftShards),
              unreadCommsCount = unreadCommsCount,
              currentUserId = currentUserId,
              bootToNexusHub = bootToNexusHub,
              onToggleBootToNexusHub = { _ ->
                bootToNexusHub = true
                localPrefs.setBootToNexusHub(true)
              },
              totalOnlinePilots = humanPilotsOnline,
              isNetworkOnline = isDeviceOnline,
              cloudSyncHealth = cloudSyncHealth,
              syndicateOnlineCount = syndicateOnlineCount,
              strikeWingOnlineCount = strikeWingOnlineCount,
              isInMatch =
                suspendedActiveMatch != null ||
                  (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift),
              onEnterPracticeRift = {
                if (
                  engine.hasJoinedMatch &&
                    !engine.isEphemeralPracticeRift &&
                    suspendedActiveMatch == null
                ) {
                  suspendedActiveMatch =
                    captureActiveMatchSnapshot(engine, hangarCardShipId, selectedMode)
                }
                pendingStagedLaunch = null
                showExitTutorialConfirmModal = false
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(hangarCardShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                engine.enterEphemeralPracticeRift(startTutorial = true)
                isNexusShellOpen = false
                toastMessage = "TUTORIAL INITIALIZED // SOLO FLIGHT BRIEFING"
                toastVersion++
                frameTick++
              },
              onEnterFreePracticeRift = {
                if (
                  engine.hasJoinedMatch &&
                    !engine.isEphemeralPracticeRift &&
                    suspendedActiveMatch == null
                ) {
                  suspendedActiveMatch =
                    captureActiveMatchSnapshot(engine, hangarCardShipId, selectedMode)
                }
                pendingStagedLaunch = null
                showExitTutorialConfirmModal = false
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(hangarCardShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                engine.enterEphemeralPracticeRift(startTutorial = false)
                isNexusShellOpen = false
                toastMessage = "PRACTICE RIFT // TEST RANGE READY (USE PAUSE BOTS TO FREEZE TARGETS)"
                toastVersion++
                frameTick++
              },
              onOpenHowToPlayTutorial = {
                if (
                  engine.hasJoinedMatch &&
                    !engine.isEphemeralPracticeRift &&
                    suspendedActiveMatch == null
                ) {
                  suspendedActiveMatch =
                    captureActiveMatchSnapshot(engine, hangarCardShipId, selectedMode)
                }
                pendingStagedLaunch = null
                showExitTutorialConfirmModal = false
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(hangarCardShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                engine.enterEphemeralPracticeRift(startTutorial = true)
                isNexusShellOpen = false
                toastMessage = "TUTORIAL INITIALIZED // SOLO FLIGHT BRIEFING"
                toastVersion++
                frameTick++
              },
              presetArmadasReadyCount = presetArmadasReadyCount,
              activeArmadaName = engine.activeArmadaName,
              armadaSlots = engine.activeArmadaSlots.toList(),
              onlineHumanPilots = onlineHumanPilotsList,
              onResolvePilotBestShipId = { uid, fallbackShip ->
                if (uid == currentUserId || uid == "local_self") {
                  localPrefs.getBestShipId(currentUserId, fallbackShip)
                } else {
                  localPrefs.getBestShipId(uid, fallbackShip)
                }
              },
              activeRankedMode = engine.activeRankedMode,
              activeTeamSizeBracket = engine.activeTeamSizeBracket,
              humanPilotCountByMode = { mode -> engine.getHumanPilotCountForMode(mode) },
              canQueueSyndicateWars = engine.canQueueSyndicateWars(),
              syndicateWarRecord = syndicateWarRecord,
              onDeployToRankedMode = { mode, bracket ->
                deployDirectlyWithHangarShip(mode, bracket, null)
              },
              onLeaveMatch = {
                drainArenaRsiPerfSnapshotNow()
                pendingStagedLaunch = null
                suspendedActiveMatch = null
                engine.leaveActiveMatchToNexusOrbit()
                viewModel.setActiveSector(engine.activeMatchSectorTag())
                pushLivePilotHeartbeatNow()
                toastMessage = "EXIT RIFT // ORBITING RIFT STATION"
                toastVersion++
                frameTick++
              },
              onOpenArmadaModal = {
                syndicateSubDeck = SyndicateCitadelSubDeck.STRIKE_WING
                openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
              },
              onQuickFormSyndicateArmada = {
                val synMates =
                  syndicateFriends
                    .filter {
                      it.isOnline &&
                        RiftGameEngine.cleanTag(it.syndicateTag) ==
                          RiftGameEngine.cleanTag(syndicateTag)
                    }
                    .take(4)
                val prefix =
                  RiftGameEngine.cleanTag(syndicateTag).let {
                    if (it == "GUEST" || it == "RFT" || it.isEmpty()) callsign.take(6) else it
                  }
                val fleetTag = "${prefix}_SQD".take(14)
                engine.formOrJoinArmada(
                  fleetTag,
                  if (synMates.isNotEmpty()) synMates else syndicateFriends.take(2),
                )
                friendsRefreshKey++
                toastMessage =
                  "SQUADRON [$fleetTag] STAGED (${engine.getCurrentArmadaSize()}/5 PILOTS)"
                toastVersion++
              },
              onOpenSyndicatesModal = {
                syndicateStatusBanner = null
                syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
                openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
              },
              onOpenSyndicateDirectory = {
                syndicateStatusBanner = null
                syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
                openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
              },
              onOpenHangar = { openNexusNode(NexusCoreNode.HANGAR_DECK) },
              onOpenProgression = {
                openNexusNode(NexusCoreNode.RIFT_CONDUIT)
              },
              onOpenDossier = {
                archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
                openNexusNode(NexusCoreNode.ARCHIVE_CODEX)
              },
              onOpenCodex = {
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
              },
              onOpenSettings = { openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0) },
              onOpenForge = {
                RiftCalibrationState.isUiUnlockedForDragging = false
                RiftCalibrationState.isCalibrationModalOpen = false
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
              },
              onOpenCalibration = {
                RiftCalibrationState.isUiUnlockedForDragging = false
                RiftCalibrationState.isCalibrationModalOpen = false
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
              },
              onOpenHangarForShip = { targetShipId ->
                val clamped = targetShipId.coerceIn(1, 10)
                val changedSelection = selectedShipId != clamped || !hasExplicitHangarLock
                selectedShipId = clamped
                hasExplicitHangarLock = true
                localPrefs.setPreferredShipId(clamped, currentUserId)
                if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                  engine.switchLocalPlayerShip(clamped, forceFromHangar = true)
                } else {
                  val chosenSpec = RiftCodex.getShipById(clamped)
                  engine.localPlayer.shipId = clamped
                  engine.localPlayer.spec = chosenSpec
                  engine.localPlayer.liveResonanceRating = engine.getShipResonance(clamped)
                  engine.syncLocalArmadaSelfSlot()
                }
                syncEquippedCosmeticsToEngine(engine)
                engine.onStatsUpdated()
                if (changedSelection) {
                  val shipTitle =
                    RiftCodex.getAllTenShips()
                      .find { it.id == clamped }
                      ?.name
                      ?.replace(Regex("^[0-9]+-"), "")
                      ?.uppercase(Locale.US) ?: "RIFT FRAME"
                  toastMessage = "CHARGED $shipTitle ACROSS ACTIVE RIFTS"
                  toastVersion++
                }
              },
              canAccessSyndicateServer = canAccessSyndicate,
              syndicateCustomChannels = customSyndicateChannels,
              syndicateInvitedGuests = invitedSyndicateGuests,
              onAddSyndicateChannel = { rawChannel ->
                val currentChannels = localPrefs.getSyndicateCustomChannels(syndicateTag)
                if (currentChannels.size >= 5) {
                  toastMessage = "MAXIMUM 5 CHANNELS REACHED FOR [$syndicateTag]"
                  toastVersion++
                } else {
                  localPrefs.setSyndicateCustomChannels(
                    syndicateTag,
                    currentChannels + rawChannel,
                  )
                  syndicateChannelsRefreshKey++
                  toastMessage = "CREATED SYNDICATE CHANNEL IN [$syndicateTag]"
                  toastVersion++
                }
              },
              onDeleteSyndicateChannel = { rawChannel ->
                val currentChannels = localPrefs.getSyndicateCustomChannels(syndicateTag)
                val filtered =
                  currentChannels.filterNot { it.equals(rawChannel, ignoreCase = true) }
                localPrefs.setSyndicateCustomChannels(syndicateTag, filtered)
                syndicateChannelsRefreshKey++
                toastMessage = "REMOVED CHANNEL $rawChannel"
                toastVersion++
              },
              onInviteSyndicateGuest = { guestCallsign ->
                val cleanGuest =
                  guestCallsign
                    .trim()
                    .uppercase(Locale.US)
                    .replace(Regex("[^A-Z0-9_\\-]"), "")
                    .take(14)
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                if (cleanGuest.length >= 2 && cleanSyn.isNotEmpty() && cleanSyn !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
                  localPrefs.inviteGuestToSyndicateChannels(cleanSyn, cleanGuest)
                  syndicateChannelsRefreshKey++
                  val inviteMsg =
                    viewModel.postStructuredChannelMessage(
                      senderCallsign = callsign,
                      senderSyndicateTag = cleanSyn,
                      channelKey = "#syndicate-invites",
                      messageText = "SYNDICATE INVITE: [$cleanSyn] $syndicateName invited $cleanGuest",
                      armadaName = cleanSyn,
                      armadaObjective = "SYNINVITE|$cleanSyn|$cleanGuest|${syndicateName.take(28)}",
                    )
                  if (chatMessages.none { it.id == inviteMsg.id }) {
                    chatMessages.add(inviteMsg)
                  }
                  toastMessage = "SENT [$cleanSyn] SYNDICATE INVITE TO $cleanGuest"
                  toastVersion++
                }
              },
              onRevokeSyndicateGuest = { guestCallsign ->
                localPrefs.revokeGuestFromSyndicateChannels(syndicateTag, guestCallsign)
                syndicateChannelsRefreshKey++
                toastMessage = "REVOKED GUEST PASS FOR $guestCallsign"
                toastVersion++
              },
              blockedPilotUids = blockedPilotUids,
              onToggleBlockPilot = { targetUid, targetCallsign ->
                val cleanUid = targetUid.trim()
                if (cleanUid.isNotEmpty() && cleanUid != currentUserId) {
                  val currentlyBlocked = cleanUid in localPrefs.getBlockedPilotUids()
                  if (currentlyBlocked) {
                    localPrefs.unblockPilot(cleanUid)
                    toastMessage = "UNBLOCKED PILOT ${targetCallsign.uppercase(Locale.US)}"
                  } else {
                    localPrefs.blockPilot(cleanUid)
                    engine.removeMemberFromArmada(cleanUid.ifBlank { targetCallsign })
                    toastMessage = "BLOCKED PILOT ${targetCallsign.uppercase(Locale.US)}"
                  }
                  friendsRefreshKey++
                  toastVersion++
                }
              },
              onReportPilot = { reportedUid, reportedCallsign ->
                val cleanReportedCallsign = reportedCallsign.trim().uppercase(Locale.US).ifEmpty { "PILOT" }
                localPrefs.reportPilot(reportedUid, cleanReportedCallsign, "Pilot Dossier Report")
                viewModel.submitCloudBugReport(
                  reporterCallsign = callsign,
                  syndicateTag = localPrefs.sanitizeSyndicateTag(syndicateTag),
                  category = "PILOT_REPORT",
                  description = "Reported pilot $cleanReportedCallsign ($reportedUid)",
                  buildVersion = CURRENT_RIFT_BUILD_VERSION,
                  activeMode = engine.activeMatchSectorTag(),
                  activeShipId = selectedShipId,
                  screenDpSummary = "${configuration.screenWidthDp}x${configuration.screenHeightDp}dp",
                )
                toastMessage = "REPORTED PILOT $cleanReportedCallsign FOR SAFETY REVIEW"
                toastVersion++
              },
              onEnterHudDragArenaMode = {
                hudDragOpenedFromHelm = true
                isNexusShellOpen = false
                RiftCalibrationState.isCalibrationModalOpen = true
                RiftCalibrationState.isUiUnlockedForDragging = true
              },
              onSyncSyndicateMetaNow = {
                syndicateChannelsRefreshKey++
              },
              lobbyMessages = chatMessages,
              onSendChannelMessage = { channelKey, messageText ->
                val safeText = UgcModeration.sanitizeUgcText(messageText)
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                val posted =
                  viewModel.postStructuredChannelMessage(
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    channelKey = channelKey,
                    messageText = safeText,
                  )
                if (chatMessages.none { it.id == posted.id }) {
                  chatMessages.add(posted)
                }
              },
              onSubmitBugReport = { category, description ->
                val safeDesc = UgcModeration.sanitizeUgcText(description)
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                localPrefs.reportPilot(
                  uid = "BUG_${category.take(10)}",
                  callsign = category,
                  reason = safeDesc,
                )
                viewModel.submitCloudBugReport(
                  reporterCallsign = callsign,
                  syndicateTag = cleanSyn,
                  category = category,
                  description = safeDesc,
                  buildVersion = CURRENT_RIFT_BUILD_VERSION,
                  activeMode = engine.activeMatchSectorTag(),
                  activeShipId = selectedShipId,
                  screenDpSummary = "${configuration.screenWidthDp}x${configuration.screenHeightDp}dp",
                )
                val bugEcho =
                  SyndicateChatMessage(
                    id = "bug_${System.currentTimeMillis()}",
                    senderUid = currentUserId,
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    timestampLabel = "#BUG-REPORTS",
                    messageText = "[$category] $safeDesc",
                    armadaObjective = "BUG|$category|v1.0.$CURRENT_RIFT_BUILD_VERSION",
                  )
                chatMessages.add(bugEcho)
                toastMessage = "ANOMALY LOGGED TO CLOUD TELEMETRY [$category]"
                toastVersion++
              },
              onShareActiveRiftFrameBuild = {
                val frameTitle = activeCustomSlot.customName.take(16)
                val compactRecipe =
                  "BUILD|$frameTitle|" +
                    "${activeCustomSlot.speedPts},${activeCustomSlot.thrustPts},${activeCustomSlot.turnPts},${activeCustomSlot.maxFluxPts},${activeCustomSlot.rechargePts}|" +
                    "${activeCustomSlot.primaryArchetype}|${activeCustomSlot.secondaryType}"
                val summary =
                  "[$frameTitle] ${activeCustomSlot.totalAllocatedPoints()}-PT RIFT FRAME // " +
                    "${activeCustomSlot.primaryArchetype} + ${activeCustomSlot.secondaryType} " +
                    "(SPD ${activeCustomSlot.speedPts} / THR ${activeCustomSlot.thrustPts} / TRN ${activeCustomSlot.turnPts} / FLX ${activeCustomSlot.maxFluxPts} / RCH ${activeCustomSlot.rechargePts})"
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                val buildCard =
                  viewModel.postStructuredChannelMessage(
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    channelKey = "#shipwright-meta",
                    messageText = summary,
                    armadaName = frameTitle.take(12),
                    armadaObjective = compactRecipe.take(120),
                  )
                if (chatMessages.none { it.id == buildCard.id }) {
                  chatMessages.add(buildCard)
                }
                toastMessage = "SHARED RIFT FRAME [$frameTitle] TO #SHIPWRIGHT-META"
                toastVersion++
              },
              onLoadSharedRiftFrameBuild = { recipePayload ->
                val loadedSlot =
                  if (recipePayload.trim().startsWith("{")) {
                    CustomShipLoadoutSlot.fromJsonString(recipePayload, activeCustomSlotId)
                      .copy(slotId = activeCustomSlotId)
                  } else {
                    val stripped = recipePayload.removePrefix("BUILD|").trim()
                    val parts = stripped.split("|")
                    val namePart = parts.getOrNull(0)?.trim()?.take(18)?.ifEmpty { "Shared Frame" } ?: "Shared Frame"
                    val statNums =
                      parts.getOrNull(1)
                        ?.split(",")
                        ?.map { it.trim().toIntOrNull()?.coerceIn(0, 40) ?: 0 }
                        ?: emptyList()
                    val prim = parts.getOrNull(2)?.trim().orEmpty().ifEmpty { activeCustomSlot.primaryArchetype }
                    val sec = parts.getOrNull(3)?.trim().orEmpty().ifEmpty { activeCustomSlot.secondaryType }
                    val maxBudget = engine.getCustomizationPointsTotal()
                    val gearPts =
                      CustomShipLoadoutSlot.getPrimaryPointCost(prim) +
                        CustomShipLoadoutSlot.getSecondaryPointCost(sec)
                    var rem = (maxBudget - gearPts).coerceAtLeast(0)
                    fun takePt(v: Int): Int {
                      val c = v.coerceIn(0, rem)
                      rem -= c
                      return c
                    }
                    val sSpd = takePt(statNums.getOrElse(0) { 0 })
                    val sThr = takePt(statNums.getOrElse(1) { 0 })
                    val sTrn = takePt(statNums.getOrElse(2) { 0 })
                    val sFlx = takePt(statNums.getOrElse(3) { 0 })
                    val sRch = takePt(statNums.getOrElse(4) { 0 })
                    activeCustomSlot.copy(
                      slotId = activeCustomSlotId,
                      customName = namePart,
                      speedPts = sSpd,
                      thrustPts = sThr,
                      turnPts = sTrn,
                      maxFluxPts = sFlx,
                      rechargePts = sRch,
                      primaryArchetype = prim,
                      secondaryType = sec,
                    )
                  }
                val clampedSlot =
                  loadedSlot
                    .copy(slotId = activeCustomSlotId)
                    .clampToPointBudget(100)
                saveCustomSlotShared(clampedSlot)
                selectedShipId = 10
                hasExplicitHangarLock = true
                localPrefs.setPreferredShipId(10, currentUserId)
                val chargedKey = "charged_ship_${currentUserId.trim().ifBlank { "local" }}"
                context
                  .getSharedPreferences("rift_hub_charged_ship_prefs", Context.MODE_PRIVATE)
                  .edit()
                  .putInt(chargedKey, 10)
                  .apply()
                if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                  engine.switchLocalPlayerShip(10, forceFromHangar = true)
                } else {
                  val chosenSpec = RiftCodex.getShipById(10)
                  engine.localPlayer.shipId = 10
                  engine.localPlayer.spec = chosenSpec
                  engine.localPlayer.liveResonanceRating = engine.getShipResonance(10)
                  engine.syncLocalArmadaSelfSlot()
                }
                syncEquippedCosmeticsToEngine(engine)
                engine.onStatsUpdated()
                sfx.playPrize()
                hubRequestedSideBay = "RIFT_FRAME_BAY"
                openNexusNode(NexusCoreNode.ORBITAL_HUB, sideBayOverride = "RIFT_FRAME_BAY")
                toastMessage = "LOADED [${clampedSlot.customName}] INTO $activeCustomSlotId"
                toastVersion++
              },
              onPostStrikeWingInvite = {
                val wingTag =
                  engine.activeArmadaName
                    .ifBlank { "${callsign.take(8)}_SQD" }
                    .uppercase(Locale.US)
                    .take(14)
                if (engine.activeArmadaName.isBlank()) {
                  engine.formOrJoinArmada(wingTag, emptyList())
                }
                val slotsNow = engine.getCurrentArmadaSize()
                val text =
                  "SQUADRON [$wingTag] RECRUITING PILOTS // ${engine.activeRankedMode.title.uppercase(Locale.US)}"
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                val inviteMsg =
                  viewModel.postStructuredChannelMessage(
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    channelKey = "#squadron-lfg",
                    messageText = text,
                    isArmadaRecruitBanner = true,
                    armadaName = wingTag.take(12),
                    armadaCurrentSize = slotsNow.coerceIn(1, 5),
                    armadaMaxSize = 5,
                    armadaObjective = engine.activeRankedMode.title,
                  )
                if (chatMessages.none { it.id == inviteMsg.id }) {
                  chatMessages.add(inviteMsg)
                }
                toastMessage = "POSTED SQUADRON [$wingTag] INVITE TO #SQUADRON-LFG"
                toastVersion++
              },
              onPostPrivateRoomInvite = { roomCode, modeTitle ->
                val cleanCode = roomCode.trim().uppercase(Locale.US).take(6)
                val text = "PRIVATE RIFT [$cleanCode] OPEN // $modeTitle"
                val obj = "ROOM|$cleanCode|$modeTitle".take(120)
                val cleanSyn = localPrefs.sanitizeSyndicateTag(syndicateTag)
                val roomMsg =
                  viewModel.postStructuredChannelMessage(
                    senderCallsign = callsign,
                    senderSyndicateTag = cleanSyn,
                    channelKey = "#squadron-lfg",
                    messageText = text,
                    armadaName = cleanCode,
                    armadaObjective = obj,
                  )
                if (chatMessages.none { it.id == roomMsg.id }) {
                  chatMessages.add(roomMsg)
                }
                toastMessage = "SHARED PRIVATE RIFT [$cleanCode] TO #SQUADRON-LFG"
                toastVersion++
              },
              onJoinSharedStrikeWing = { msg ->
                val targetWing =
                  msg.armadaName
                    .ifBlank { "${msg.senderCallsign.take(8)}_SQD" }
                    .uppercase(Locale.US)
                    .take(14)
                val leaderFriend =
                  if (msg.senderUid.isNotBlank() && msg.senderUid != currentUserId) {
                    FriendPilotEntry(
                      uid = msg.senderUid,
                      callsign = msg.senderCallsign,
                      syndicateTag = msg.senderSyndicateTag.ifBlank { "FREE" },
                      shipId = 1,
                      statusText = "ONLINE // SQUADRON",
                      isOnline = true,
                      currentArmadaName = targetWing,
                      currentArmadaCount = msg.armadaCurrentSize.coerceIn(1, 5),
                      bounty = 100,
                    ).also { localPrefs.saveVerifiedFriendPilot(it, currentUserId) }
                  } else {
                    null
                  }
                engine.formOrJoinArmada(
                  targetWing,
                  if (leaderFriend != null) listOf(leaderFriend) else emptyList(),
                )
                friendsRefreshKey++
                toastMessage = "JOINED SQUADRON [$targetWing]"
                toastVersion++
              },
              onAddOnlinePilotFriend = { targetCallsign ->
                viewModel.lookupAndAddRealFriendByCallsign(
                  rawCallsign = targetCallsign,
                  localPrefs = localPrefs,
                ) { _, statusMsg ->
                  toastMessage = statusMsg
                  toastVersion++
                  friendsRefreshKey++
                }
              },
              onInviteOnlinePilotToWing = { livePilot ->
                val pUid = livePilot.userId.ifEmpty { livePilot.id }
                if (pUid.isNotBlank() && pUid != currentUserId) {
                  val wingTag =
                    engine.activeArmadaName
                      .ifBlank { "${callsign.take(8)}_SQD" }
                      .uppercase(Locale.US)
                      .take(14)
                  val verified =
                    FriendPilotEntry(
                      uid = pUid,
                      callsign = livePilot.callsign,
                      syndicateTag = livePilot.syndicateTag.ifBlank { "FREE" },
                      shipId = livePilot.shipId.toInt().coerceIn(1, 10),
                      statusText = "ONLINE // ${livePilot.sectorId.ifBlank { "SECTOR" }}",
                      isOnline = true,
                      currentArmadaName = wingTag,
                      currentArmadaCount = engine.getCurrentArmadaSize().coerceIn(1, 5),
                      bounty = livePilot.bounty.toInt().coerceAtLeast(100),
                    )
                  localPrefs.saveVerifiedFriendPilot(verified, currentUserId)
                  if (engine.activeArmadaName.isBlank()) {
                    engine.formOrJoinArmada(wingTag, listOf(verified))
                  } else {
                    engine.addMemberToArmada(verified)
                  }
                  friendsRefreshKey++
                  toastMessage = "ADDED ${livePilot.callsign} TO SQUADRON [$wingTag]"
                  toastVersion++
                }
              },
              engine = engine,
              initialLayoutMode = nexusInitialLayoutMode,
              activeModuleKey = activeModuleKey,
              activeNode = activeNexusNode,
              onSelectNode = { nextNode -> openNexusNode(nextNode) },
              syndicateSubDeck = syndicateSubDeck,
              onSelectSyndicateSubDeck = { syndicateSubDeck = it },
              archiveSubDeck = archiveSubDeck,
              onSelectArchiveSubDeck = { sub ->
                if (sub == ArchiveCodexSubDeck.TACTICAL_CODEX) {
                  archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
                  openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                } else {
                  archiveSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER
                }
              },
              onSelectNexusLobby = { openNexusNode(NexusCoreNode.ORBITAL_HUB) },
              isCalibrationLivePeeking = false,
              hideTopHeaderForFullScreenStage = false,
              liveResonance = engine.liveResonance,
              overwatchInstances = overwatchInstances,
              selectedOverwatchKey = effectiveOverwatchInstance.key,
              favoriteOverwatchKey = favoriteOverwatchKey,
              onSelectOverwatchKey = { nextKey ->
                if (engine.hasJoinedMatch && !engine.isEphemeralPracticeRift) {
                  sfx.playMutedClick()
                  toastMessage = "LEAVE ACTIVE MATCH FIRST TO SWITCH OVERWATCH RIFT"
                  toastVersion++
                } else {
                  userSelectedOverwatchKey = nextKey
                  overwatchZoomUi = 1.0f
                  arenaViewRef?.resetOverwatchCamera()
                  sfx.playMutedClick()
                  frameTick++
                }
              },
              onToggleFavoriteOverwatchKey = { targetKey ->
                val updatedFav = if (favoriteOverwatchKey == targetKey) "" else targetKey
                favoriteOverwatchKey = updatedFav
                localPrefs.setFavoriteOverwatchRiftKey(updatedFav)
                if (updatedFav.isNotBlank()) {
                  userSelectedOverwatchKey = updatedFav
                  toastMessage = "PINNED FAVORITE OVERWATCH // ${effectiveOverwatchInstance.riftLabel}"
                } else {
                  toastMessage = "CLEARED FAVORITE OVERWATCH PIN // AUTO HIGHEST RESONANCE"
                }
                sfx.playMutedClick()
                toastVersion++
              },
              onUpdateOverwatchViewport = { cx, cy, r ->
                arenaViewRef?.let { view ->
                  view.overwatchCenterX = cx
                  view.overwatchCenterY = cy
                  view.overwatchRadiusPx = r
                }
              },
              overwatchZoom = overwatchZoomUi,
              onOverwatchTransformGesture = { cx, cy, panDx, panDy, zoomChange ->
                val updatedZoom =
                  arenaViewRef?.applyOverwatchTransformGesture(cx, cy, panDx, panDy, zoomChange) ?: 1.0f
                overwatchZoomUi = updatedZoom
              },
              onResetOverwatchCamera = {
                arenaViewRef?.resetOverwatchCamera()
                overwatchZoomUi = 1.0f
                sfx.playMutedClick()
              },
              onQuickZoneIntoOverwatch = { inst ->
                if (
                  engine.hasJoinedMatch &&
                    !engine.isEphemeralPracticeRift &&
                    inst.key.equals(engine.activeMatchSectorTag(), ignoreCase = true)
                ) {
                  isNexusShellOpen = false
                  sfx.playPrize()
                  toastMessage = "RETURNED TO ACTIVE MATCH // ${inst.modeTitle}"
                  toastVersion++
                  frameTick++
                  return@NexusAiConsoleModal
                }
                val customCfg = inst.customConfig
                val targetMode = customCfg?.baseMode ?: inst.rankedMode
                val targetBracket =
                  customCfg?.teamSizeBracket
                    ?: when (inst.rankedMode) {
                      RankedGameMode.RIFT_SKIRMISH,
                      RankedGameMode.RIFT_CONTROL,
                      RankedGameMode.SYNDICATE_WARS,
                      RankedGameMode.FRACTURE,
                      RankedGameMode.RIFT_IGNITION -> 3
                      RankedGameMode.FLUX_CORE,
                      RankedGameMode.STASIS_BREACH -> 5
                      RankedGameMode.SECTOR_CONVERGENCE -> 20
                    }

                if (customCfg == null && inst.rankedMode == RankedGameMode.SYNDICATE_WARS) {
                  val (eligible, reason) = engine.canQueueSyndicateWars()
                  if (!eligible) {
                    sfx.playMutedClick()
                    toastMessage = reason
                    toastVersion++
                    syndicateSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS
                    openNexusNode(NexusCoreNode.SYNDICATE_CITADEL)
                  } else {
                    deployDirectlyWithHangarShip(inst.rankedMode, targetBracket, null)
                  }
                } else {
                  val deployShipId = hangarCardShipId
                  selectedShipId = deployShipId
                  localPrefs.setPreferredShipId(deployShipId, currentUserId)
                  val executeDirectRiftIn: () -> Unit = {
                    pendingStagedLaunch = null
                    suspendedActiveMatch = null
                    engine.isShipLockedForMatch = false
                    engine.switchLocalPlayerShip(
                      deployShipId,
                      forceFromHangar = true,
                    )
                    syncEquippedCosmeticsToEngine(engine)
                    if (customCfg != null) {
                      viewModel.setActiveSector("CUSTOM_${customCfg.instanceId}")
                      if (engine.activeCustomGames.any { it.instanceId == customCfg.instanceId }) {
                        engine.joinCustomGame(customCfg.instanceId)
                      } else {
                        engine.createAndJoinCustomGame(customCfg)
                      }
                      selectedMode = customCfg.baseMode.id
                      localPrefs.setPreferredMode(customCfg.baseMode.id)
                    } else {
                      selectedMode = inst.rankedMode.id
                      localPrefs.setPreferredMode(inst.rankedMode.id)
                      viewModel.setActiveSector(engine.normalizeConvergenceSectorKey(inst.rankedMode.id))
                      engine.deployToRankedMode(
                        inst.rankedMode,
                        targetBracket,
                        sectorInstanceOverride = null,
                      )
                    }
                    syncEquippedCosmeticsToEngine(engine)
                    engine.onStatsUpdated()
                    viewModel.setActiveSector(engine.activeMatchSectorTag())
                    engine.updateRemotePilots(mergedLivePilots, currentUserId)
                    engine.applyCachedOngoingSectorWorldIfPresent(currentUserId)
                    if (!sectorWorldStateJson.isNullOrBlank()) {
                      engine.applyRemoteSectorWorldStateJson(sectorWorldStateJson, currentUserId)
                    }
                    pushLivePilotHeartbeatNow()
                    isNexusShellOpen = false
                    sfx.playPrize()
                    toastMessage = "RIFTED INTO ${inst.modeTitle}"
                    toastVersion++
                    frameTick++
                  }
                  enqueueOrExecuteResonanceMatchmaking(
                    modeTitle = inst.modeTitle,
                    riftLabel = inst.riftLabel,
                    targetSectorKey = inst.key,
                    rankedMode = targetMode,
                    isCustomInstance = customCfg != null,
                    onExecuteLaunch = executeDirectRiftIn,
                  )
                }
              },
              onStageRankedModeViaHangar = { mode, bracket ->
                deployDirectlyWithHangarShip(mode, bracket, null)
              },
              onStageCustomGameViaHangar = { customCfg ->
                val deployShipId = hangarCardShipId
                selectedShipId = deployShipId
                localPrefs.setPreferredShipId(deployShipId, currentUserId)
                pendingStagedLaunch = null
                suspendedActiveMatch = null
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(deployShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                selectedMode = customCfg.baseMode.id
                localPrefs.setPreferredMode(customCfg.baseMode.id)
                val stampedCfg =
                  if (customCfg.hostUid.isBlank() && currentUserId.isNotBlank()) {
                    customCfg.copy(hostUid = currentUserId)
                  } else {
                    customCfg
                  }
                viewModel.setActiveSector("CUSTOM_${stampedCfg.instanceId}")
                engine.createAndJoinCustomGame(stampedCfg)
                RiftCalibrationState.botsEnabled = stampedCfg.botsEnabled
                RiftCalibrationState.applyCalibrationChangesLive(engine, context)
                if (isGoogleAuthenticated && isDeviceOnline && currentUserId.isNotBlank()) {
                  viewModel.publishCustomGameRoom(
                    stampedCfg.toCloudCustomGameRoom(currentUserId)
                  )
                }
                syncEquippedCosmeticsToEngine(engine)
                engine.onStatsUpdated()
                viewModel.setActiveSector(engine.activeMatchSectorTag())
                engine.updateRemotePilots(mergedLivePilots, currentUserId)
                pushLivePilotHeartbeatNow()
                isNexusShellOpen = false
                sfx.playPrize()
                toastMessage = "RIFTED INTO CUSTOM RIFT [${customCfg.title.uppercase(Locale.US)}]"
                toastVersion++
                frameTick++
              },
              onStageExistingCustomInstanceViaHangar = { instanceId ->
                val deployShipId = hangarCardShipId
                selectedShipId = deployShipId
                localPrefs.setPreferredShipId(deployShipId, currentUserId)
                pendingStagedLaunch = null
                suspendedActiveMatch = null
                engine.isShipLockedForMatch = false
                engine.switchLocalPlayerShip(deployShipId, forceFromHangar = true)
                syncEquippedCosmeticsToEngine(engine)
                val targetCustomInstId =
                  engine.activeCustomGames.firstOrNull {
                    it.instanceId.equals(instanceId, ignoreCase = true) ||
                      (it.roomCode.isNotBlank() &&
                        (it.roomCode.equals(instanceId, ignoreCase = true) ||
                          instanceId.endsWith("_${it.roomCode}", ignoreCase = true)))
                  }?.instanceId ?: instanceId
                viewModel.setActiveSector("CUSTOM_$targetCustomInstId")
                engine.joinCustomGame(instanceId)
                engine.currentCustomGame?.let { joinedCfg ->
                  RiftCalibrationState.botsEnabled = joinedCfg.botsEnabled
                  RiftCalibrationState.applyCalibrationChangesLive(engine, context)
                }
                val resolvedModeId =
                  engine.currentCustomGame?.baseMode?.id ?: engine.activeRankedMode.id
                selectedMode = resolvedModeId
                localPrefs.setPreferredMode(resolvedModeId)
                syncEquippedCosmeticsToEngine(engine)
                engine.onStatsUpdated()
                viewModel.setActiveSector(engine.activeMatchSectorTag())
                engine.updateRemotePilots(mergedLivePilots, currentUserId)
                pushLivePilotHeartbeatNow()
                isNexusShellOpen = false
                sfx.playPrize()
                val joinedTitle = engine.currentCustomGame?.title?.uppercase(Locale.US) ?: instanceId
                toastMessage = "RIFTED INTO CUSTOM RIFT [$joinedTitle]"
                toastVersion++
                frameTick++
              },
              publicCustomGames = cloudPublicCustomConfigs,
              onLookupCustomRoomByCode = { rawCode, onResult ->
                viewModel.lookupCustomGameByCode(rawCode) { cloudRoom, statusMsg ->
                  onResult(cloudRoom?.toCustomGameConfig(), statusMsg)
                }
              },
              onDeleteCustomInstance = { instanceId ->
                engine.deleteCustomGameRoom(instanceId, currentUserId, callsign)
                viewModel.deleteCustomGameRoom(instanceId)
                toastMessage = "CUSTOM RIFT DELETED"
                toastVersion++
                frameTick++
              },
              onSwitchAccount = {
                pendingStagedLaunch = null
                suspendedActiveMatch = null
                matchmakingQueueViewModel.resetForAccountSwitch()
                engine.leaveActiveMatchToNexusOrbit()
                isNexusShellOpen = false
                localPrefs.clearUnscopedCallsignOnAccountSwitch()
                localPrefs.setGuestBypassEnabled(false)
                onSwitchAccount()
                if (isGoogleAuthenticated) {
                  val cm = credentialManager
                  if (cm != null) {
                    signOut(credentialManager = cm, scope = scope)
                  } else {
                    runCatching { safeDefaultFirebaseAuth(context).signOut() }
                  }
                }
              },
              requestedSideBayKey = hubRequestedSideBay,
              requestedSideBayNonce = hubSideBayRequestNonce,
              syndicateDirectory =
                remember(syndicateTag, frameTick, cloudSyndicatesState, syndicateChannelsRefreshKey) {
                  val cloudList = (cloudSyndicatesState as? UiState.Success)?.data ?: emptyList()
                  localPrefs.mergeCloudSyndicates(cloudList)
                  localPrefs.getAllSyndicates()
                },
              syndicateStatusMessage = syndicateStatusBanner,
              onJoinOfficialSyndicate = { info ->
                val joined = localPrefs.joinOfficialSyndicate(info.tag, info.name, uid = currentUserId)
                if (joined) {
                  syndicateTag = localPrefs.getSyndicateTag(currentUserId)
                  syndicateName = localPrefs.getSyndicateName(currentUserId)
                  syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
                  engine.localPlayer.syndicateTag = syndicateTag
                  engine.syncLocalArmadaSelfSlot()
                  syndicateStatusBanner =
                    "JOINED [$syndicateTag] $syndicateName! 15-DAY LOCK COOLDOWN (15d 00h) ACTIVE."
                  engine.onStatsUpdated()
                  pushCloudProgressionNow()
                  if (isGoogleAuthenticated && isDeviceOnline) {
                    pushLivePilotHeartbeatNow()
                  }
                } else {
                  syndicateStatusBanner =
                    "CANNOT SWITCH SYNDICATES YET: ${localPrefs.getRemainingSyndicateLockFormatted(uid = currentUserId)} REMAINING."
                }
              },
              onLeaveCurrentSyndicate = {
                val left = localPrefs.leaveSyndicate(uid = currentUserId)
                if (left) {
                  syndicateTag = localPrefs.getSyndicateTag(currentUserId)
                  syndicateName = localPrefs.getSyndicateName(currentUserId)
                  syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
                  engine.localPlayer.syndicateTag = syndicateTag
                  engine.syncLocalArmadaSelfSlot()
                  syndicateStatusBanner =
                    "LEFT SYNDICATE -> UNAFFILIATED. 15-DAY LOCK COOLDOWN TRIGGERED."
                  engine.onStatsUpdated()
                  pushCloudProgressionNow()
                  if (isGoogleAuthenticated && isDeviceOnline) {
                    pushLivePilotHeartbeatNow()
                  }
                } else {
                  syndicateStatusBanner =
                    "CANNOT LEAVE SYNDICATE YET: ${localPrefs.getRemainingSyndicateLockFormatted(uid = currentUserId)} REMAINING."
                }
              },
              onCharterCustomSyndicate = { rawTag, rawName, rawMotto ->
                val res =
                  localPrefs.createCustomSyndicate(
                    tag = rawTag,
                    name = rawName,
                    motto = rawMotto,
                    ownerUid = currentUserId.ifBlank { "local_founder" },
                  )
                res
                  .onSuccess { created ->
                    syndicateTag = created.tag
                    syndicateName = created.name
                    syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
                    engine.localPlayer.syndicateTag = syndicateTag
                    engine.syncLocalArmadaSelfSlot()
                    if (isGoogleAuthenticated) {
                      viewModel.createCloudSyndicate(created)
                    }
                    syndicateChannelsRefreshKey++
                    syndicateStatusBanner =
                      "CHARTERED [${created.tag}] ${created.name}! LOCKED FOR 15d 00h."
                    engine.onStatsUpdated()
                    pushCloudProgressionNow()
                    if (isGoogleAuthenticated && isDeviceOnline) {
                      pushLivePilotHeartbeatNow()
                    }
                  }
                  .onFailure { err ->
                    syndicateStatusBanner = err.message ?: "INVALID SYNDICATE CHARTER."
                  }
              },
              onClaimDailyDirectiveSlot = { slotIdx ->
                val claimed = localPrefs.claimDailyDirectiveReward(slotIdx, currentUserId)
                if (claimed != null) {
                  engine.riftShards =
                    RiftBillingManager.effectiveShardBalance(engine.riftShards + claimed.first)
                  localPrefs.setRiftShards(engine.riftShards, currentUserId)
                  engine.xpFromAccuracy = localPrefs.getXpFromAccuracy(currentUserId).toFloat()
                  engine.pilotLevel = localPrefs.getPilotLevel(currentUserId)
                  val refreshedShipRes = localPrefs.getAllShipResonances(currentUserId)
                  val refreshedLiveRes = localPrefs.getLiveResonance(currentUserId)
                  shipResonancesState = refreshedShipRes
                  engine.liveResonance = refreshedLiveRes
                  engine.peakResonance = maxOf(engine.peakResonance, localPrefs.getPeakResonance(currentUserId))
                  engine.loadShipResonances(refreshedShipRes, refreshedLiveRes)
                  for (id in 1..10) {
                    engine.shipResonanceById[id] = refreshedShipRes[id] ?: 0
                  }
                  engine.localPlayer.liveResonanceRating = engine.getShipResonance(engine.localPlayer.shipId)
                  val bOwned = isFrameBPurchasedNow()
                  slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", refreshedLiveRes, bOwned)
                  slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", refreshedLiveRes, bOwned)
                  slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", refreshedLiveRes, bOwned)
                  syncEquippedCosmeticsToEngine(engine)
                  if (!engine.hasJoinedMatch) {
                    engine.localPlayer.bounty = engine.getLocalStartingBounty()
                  }
                  frameTick++
                  sfx.playPrize()
                  engine.onStatsUpdated()
                  pushCloudProgressionNow()
                  claimed.first
                } else {
                  0L
                }
              },
              onRerollDailyDirectiveSlot = { slotIdx ->
                val ok = localPrefs.rerollDailyDirective(slotIdx, currentUserId)
                if (ok) {
                  frameTick++
                  sfx.playMutedClick()
                }
                ok
              },
              onClaimDailySweepBonus = {
                val sweep = localPrefs.claimDailySweepBonus(currentUserId)
                if (sweep != null) {
                  engine.riftShards =
                    RiftBillingManager.effectiveShardBalance(engine.riftShards + sweep.first)
                  localPrefs.setRiftShards(engine.riftShards, currentUserId)
                  engine.xpFromAccuracy = localPrefs.getXpFromAccuracy(currentUserId).toFloat()
                  engine.pilotLevel = localPrefs.getPilotLevel(currentUserId)
                  val refreshedShipRes = localPrefs.getAllShipResonances(currentUserId)
                  val refreshedLiveRes = localPrefs.getLiveResonance(currentUserId)
                  shipResonancesState = refreshedShipRes
                  engine.liveResonance = refreshedLiveRes
                  engine.peakResonance = maxOf(engine.peakResonance, localPrefs.getPeakResonance(currentUserId))
                  engine.loadShipResonances(refreshedShipRes, refreshedLiveRes)
                  for (id in 1..10) {
                    engine.shipResonanceById[id] = refreshedShipRes[id] ?: 0
                  }
                  engine.localPlayer.liveResonanceRating = engine.getShipResonance(engine.localPlayer.shipId)
                  val bOwned = isFrameBPurchasedNow()
                  slot9CUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame C", refreshedLiveRes, bOwned)
                  slot9DUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame D", refreshedLiveRes, bOwned)
                  slot9EUnlocked = RiftProgressionCatalog.isFrameSlotActive("Frame E", refreshedLiveRes, bOwned)
                  syncEquippedCosmeticsToEngine(engine)
                  if (!engine.hasJoinedMatch) {
                    engine.localPlayer.bounty = engine.getLocalStartingBounty()
                  }
                  frameTick++
                  sfx.playPrize()
                  engine.onStatsUpdated()
                  pushCloudProgressionNow()
                  sweep.first
                } else {
                  0L
                }
              },
              onUnlockOrEquipCosmeticItem = { _, item ->
                val targetShipId = engine.localPlayer.shipId.coerceIn(1, 10)
                val (ok, msg, updatedShards) =
                  localPrefs.unlockOrEquipShipCosmetic(
                    shipId = targetShipId,
                    item = item,
                    liveResonance = engine.liveResonance,
                    currentShards = engine.riftShards,
                    uid = currentUserId,
                  )
                if (ok) {
                  engine.riftShards = updatedShards
                  syncEquippedCosmeticsToEngine(engine)
                  pushCloudProgressionNow()
                  frameTick++
                  sfx.playPrize()
                  engine.onStatsUpdated()
                }
                ok to msg
              },
              onUnlockOrEquipShipCosmetic = { targetShipId, item ->
                val (ok, msg, updatedShards) =
                  localPrefs.unlockOrEquipShipCosmetic(
                    shipId = targetShipId.coerceIn(1, 10),
                    item = item,
                    liveResonance = engine.liveResonance,
                    currentShards = engine.riftShards,
                    uid = currentUserId,
                  )
                if (ok) {
                  engine.riftShards = updatedShards
                  syncEquippedCosmeticsToEngine(engine)
                  pushCloudProgressionNow()
                  frameTick++
                  sfx.playPrize()
                  engine.onStatsUpdated()
                }
                ok to msg
              },
              onUnlockOrSelectFrameSlotId = { rawSlotId ->
                val normSlotId = CustomShipLoadoutSlot.normalizeSlotId(rawSlotId)
                val gate = RiftProgressionCatalog.getFrameSlotGate(normSlotId)
                val activeNow =
                  RiftProgressionCatalog.isFrameSlotActive(
                    normSlotId,
                    engine.liveResonance,
                    isFrameBPurchasedNow(),
                  )
                if (activeNow) {
                  switchCustomSlotShared(normSlotId)
                  selectedShipId = 10
                  hasExplicitHangarLock = true
                  localPrefs.setPreferredShipId(10, currentUserId)
                  if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                    engine.switchLocalPlayerShip(10, forceFromHangar = true)
                  } else {
                    val chosenSpec = RiftCodex.getShipById(10)
                    engine.localPlayer.shipId = 10
                    engine.localPlayer.spec = chosenSpec
                    engine.localPlayer.liveResonanceRating = engine.getShipResonance(10)
                    engine.syncLocalArmadaSelfSlot()
                  }
                  syncEquippedCosmeticsToEngine(engine)
                  engine.onStatsUpdated()
                  true to "SELECTED ${normSlotId.uppercase(Locale.US)} ON RIFT FRAME"
                } else if (normSlotId == "Frame B" && unlockCustomSlotShared("Frame B")) {
                  selectedShipId = 10
                  hasExplicitHangarLock = true
                  localPrefs.setPreferredShipId(10, currentUserId)
                  if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                    engine.switchLocalPlayerShip(10, forceFromHangar = true)
                  } else {
                    val chosenSpec = RiftCodex.getShipById(10)
                    engine.localPlayer.shipId = 10
                    engine.localPlayer.spec = chosenSpec
                    engine.localPlayer.liveResonanceRating = engine.getShipResonance(10)
                    engine.syncLocalArmadaSelfSlot()
                  }
                  syncEquippedCosmeticsToEngine(engine)
                  engine.onStatsUpdated()
                  val spendNote =
                    if (RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE) {
                      "TESTER 0 SHARDS DEPLETED"
                    } else {
                      "-${gate.shardCost} RIFT SHARDS"
                    }
                  true to "UNLOCKED ${normSlotId.uppercase(Locale.US)} ($spendNote)"
                } else if (normSlotId == "Frame B") {
                  false to "REQUIRES ${gate.shardCost} RIFT SHARDS IN SHARD STORE"
                } else {
                  false to "ACTIVE AT ${gate.freeAtResonance} LIVE RESONANCE"
                }
              },
              activeCustomSlotId = activeCustomSlotId,
              activeCustomSlot = activeCustomSlot,
              onSaveCustomSlot = saveCustomSlotShared,
              updateStatusLabel = updateStatusLabel,
              hasUpdateAvailable = hasUpdateAvailable,
              onCheckOrApplyUpdate = onCheckOrApplyUpdate,
              cloudLeaderboard = realSwornCloudLeaderboard,
              cloudLeaderboardEntries = realSwornCloudLeaderboard,
              onRenamePilotCallsign = applyUnifiedCallsignRename,
              onResetLocalPilotTelemetry = {
                localPrefs.resetAllLocalPilotData(currentUserId)
                callsign = localPrefs.getCallsign(currentUserId)
                syndicateTag = localPrefs.getSyndicateTag(currentUserId)
                syndicateName = localPrefs.getSyndicateName(currentUserId)
                hasExplicitHangarLock = false
                selectedShipId = 1
                activeCustomSlotId = "Frame A"
                activeCustomSlot = localPrefs.getCustomShipSlot("Frame A", currentUserId)
                RiftCodex.updateActiveCustomShipSlot(activeCustomSlot)
                slot9BUnlocked = localPrefs.isCustomSlotUnlocked("Frame B", currentUserId)
                slot9CUnlocked = false
                slot9DUnlocked = false
                slot9EUnlocked = false
                engine.pvpKills = 0L
                engine.pvpDeaths = 0L
                engine.pvpBountyPeak = 100L
                engine.allTimeKills = 0L
                engine.allTimeDeaths = 0L
                engine.allTimeBountyPeak = 100L
                engine.convergencesWon = 0L
                engine.hvtEliminations = 0L
                engine.greensCollected = 0L
                engine.xpFromBuffs = 0f
                engine.xpFromDamage = 0f
                engine.xpFromAccuracy = 0f
                engine.xpFromBountyEarned = 0f
                engine.xpFromBountyKilled = 0f
                engine.pilotLevel = 1
                val effectiveShards = RiftBillingManager.effectiveShardBalance(30L)
                engine.riftShards = effectiveShards
                localPrefs.setRiftShards(effectiveShards, currentUserId)
                engine.liveResonance = 0
                engine.peakResonance = 0
                shipResonancesState = localPrefs.getAllShipResonances(currentUserId)
                engine.loadShipResonances(shipResonancesState, 0)
                engine.highestMilestoneLevelClaimed = 0
                engine.spentCustomizationPoints = 0
                engine.unlockedExtraSlots = 0
                engine.aiShipDesignTokens = 0
                engine.localPlayer.callsign = callsign
                engine.localPlayer.syndicateTag = syndicateTag
                engine.localPlayer.bounty = 100
                engine.leaveArmadaToSolo()
                if (engine.hasJoinedMatch && !engine.isHubOverwatchActive) {
                  engine.switchLocalPlayerShip(1, forceFromHangar = true)
                } else {
                  val resetSpec = RiftCodex.getShipById(1)
                  engine.localPlayer.shipId = 1
                  engine.localPlayer.spec = resetSpec
                  engine.localPlayer.liveResonanceRating = 0
                  engine.syncLocalArmadaSelfSlot()
                }
                syncEquippedCosmeticsToEngine(engine)
                engine.resetCurrentLifeStats()
                engine.sessionPilotLivesCompleted = 0
                engine.sessionPilotTotalAliveSec = 0f
                engine.sessionBotLivesCompleted = 0
                engine.sessionBotTotalAliveSec = 0f
                allTimePeakSnapshot = null
                pvpPeakSnapshot = null
                syndicateHistory = localPrefs.getSyndicateServiceHistory(currentUserId)
                friendsRefreshKey++
                frameTick++
                engine.onStatsUpdated()
                pushCloudProgressionNow()
                toastMessage = "PILOT TELEMETRY RESET TO 0 RESONANCE (CALLSIGN PRESERVED)"
                toastVersion++
              },
              helmInitialSubDeck = helmInitialSubDeck,
              sfxEnabled = sfxEnabled,
              musicEnabled = musicEnabled,
              musicBpm = musicBpm,
              musicVolume = musicVolume,
              sfxVolume = sfxVolume,
              cameraZoom = cameraZoom,
              playfieldTextScale = playfieldTextScale,
              onToggleSfx = toggleSfxShared,
              onToggleMusic = toggleMusicShared,
              onChangeMusicBpm = changeMusicBpmShared,
              onChangeMusicVolume = changeMusicVolShared,
              onChangeSfxVolume = changeSfxVolShared,
              onChangeCameraZoom = { newZoom ->
                val clamped = newZoom.coerceIn(0.5f, 1.5f)
                cameraZoom = clamped
                engine.cameraZoom = clamped
                localPrefs.setCameraZoom(clamped)
              },
              onChangePlayfieldTextScale = { newScale ->
                val clamped = newScale.coerceIn(0.75f, 1.75f)
                playfieldTextScale = clamped
                engine.playfieldTextScale = clamped
                localPrefs.setPlayfieldTextScale(clamped)
                frameTick++
              },
              onOpenChangelogModal = { showFullChangelogModal = true },
              onOpenAudioSynthForge = {
                openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 1)
              },
              showStartupWelcomePrompt =
                showStartupWelcomePrompt && !needsInitialSwornCallsign && !showFullChangelogModal,
              onDismissStartupWelcomePrompt = {
                if (
                  isGoogleAuthenticated &&
                    !localPrefs.isGuestBypassEnabled() &&
                    currentUserId.isNotBlank()
                ) {
                  localPrefs.setCompletedSwornPracticeTutorial(true, currentUserId)
                }
                showStartupWelcomePrompt = false
              },
              renderModuleForNode = renderModuleForNode,
              embeddedModuleContent = embeddedModuleContent,
            )
          }

          if (showFullChangelogModal) {
            Box(modifier = Modifier.fillMaxSize().zIndex(30f)) {
              RiftChangelogModal(
                lastSeenBuild = localPrefs.getLastSeenChangelogBuild(),
                onAcknowledgeAndContinue = {
                  localPrefs.setLastSeenChangelogBuild(CURRENT_RIFT_BUILD_VERSION)
                  showFullChangelogModal = false
                },
              )
            }
          }

          // Floating Live HUD Drag Pill rendered strictly once over the Arena
          if (isLiveHudDragPillOpen) {
            Box(modifier = Modifier.fillMaxSize().zIndex(35f)) {
              RiftCalibrationDialog(
                engine = engine,
                onDismiss = {
                  hudDragOpenedFromHelm = false
                  RiftCalibrationState.isUiUnlockedForDragging = false
                  RiftCalibrationState.isCalibrationModalOpen = false
                },
                onSyncToAllTesters = {
                  val customGameId = engine.currentCustomGame?.instanceId ?: "global_custom"
                  val json = RiftCalibrationState.exportGameplaySyncPayloadJson(engine)
                  viewModel.broadcastCalibrationToCustomGame(customGameId, callsign, json)
                  toastMessage = "CUSTOM GAME CALIBRATION SYNCED TO ALL TESTERS"
                  toastVersion++
                },
                onReturnToNexusCalibration = {
                  RiftCalibrationState.isUiUnlockedForDragging = false
                  RiftCalibrationState.isCalibrationModalOpen = false
                  hudDragOpenedFromHelm = false
                  openNexusNode(NexusCoreNode.HELM_SYSTEMS, helmSubDeckOverride = 0)
                },
              )
            }
          }

          if (needsInitialSwornCallsign) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .zIndex(40f)
                  .background(Color(0xE602050B))
                  .clickable(enabled = false) {}
                  .padding(24.dp)
                  .testTag("sworn_pilot_initial_callsign_modal"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                modifier =
                  Modifier.widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFF00F5D4), RoundedCornerShape(16.dp)),
                color = Color(0xF2060D1A),
                shape = RoundedCornerShape(16.dp),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "CHOOSE YOUR SWORN PILOT CALLSIGN",
                    color = Color(0xFF00F5D4),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Text(
                    text =
                      "Welcome, Sworn Pilot (${localPrefs.getShortPilotTag(currentUserId)}). Choose your permanent arena callsign (3-14 chars). Your first callsign change in Pilot Dossier is also free.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp,
                  )
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF040A14))
                        .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                  ) {
                    BasicTextField(
                      value = initialSwornCallsignDraft,
                      onValueChange = { raw ->
                        initialSwornCallsignDraft =
                          raw
                            .uppercase(Locale.US)
                            .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
                            .take(14)
                      },
                      singleLine = true,
                      cursorBrush = SolidColor(Color(0xFF00F5D4)),
                      textStyle =
                        TextStyle(
                          color = Color.White,
                          fontSize = 14.sp,
                          fontWeight = FontWeight.Bold,
                          fontFamily = FontFamily.Monospace,
                        ),
                      modifier =
                        Modifier.fillMaxWidth().testTag("sworn_pilot_initial_callsign_input"),
                    )
                  }
                  Button(
                    onClick = {
                      renamedCallsignInCurrentSession = true
                      val saved = localPrefs.setCallsign(initialSwornCallsignDraft, currentUserId)
                      localPrefs.setHasChosenInitialCallsign(true, currentUserId)
                      callsign = saved
                      engine.localPlayer.callsign = saved
                      needsInitialSwornCallsign = false
                      engine.onStatsUpdated()
                      toastMessage = "SWORN PILOT [$saved] REGISTERED & SYNCED"
                      toastVersion++
                    },
                    enabled = initialSwornCallsignDraft.trim().length in 3..14,
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0E7490),
                        contentColor = Color.White,
                      ),
                    border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                    shape = RoundedCornerShape(10.dp),
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(42.dp)
                        .testTag("sworn_pilot_initial_callsign_confirm"),
                  ) {
                    Text(
                      text = "CONFIRM SWORN PILOT CALLSIGN",
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }
          }

          if (matchmakingQueueState.isQueueActive) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .zIndex(45f)
                  .background(Color(0xD9030712))
                  .clickable(enabled = false) {}
                  .padding(20.dp)
                  .testTag("resonance_matchmaking_modal"),
              contentAlignment = Alignment.Center,
            ) {
              val isExpanding =
                matchmakingQueueState.status == MatchmakingQueueStatus.EXPANDING_BRACKET
              val statusAccent = if (isExpanding) Color(0xFF38BDF8) else Color(0xFFFFD166)
              Surface(
                modifier =
                  Modifier.widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, statusAccent, RoundedCornerShape(16.dp)),
                color = Color(0xF5060D1A),
                shape = RoundedCornerShape(16.dp),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(9.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "RESONANCE MATCHMAKING // ${matchmakingQueueState.modeTitle}",
                    color = Color(0xFFFFD166),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Box(
                    modifier =
                      Modifier.clip(RoundedCornerShape(8.dp))
                        .background(statusAccent.copy(alpha = 0.14f))
                        .border(1.dp, statusAccent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("matchmaking_status_badge"),
                  ) {
                    Text(
                      text = matchmakingQueueState.statusTransitionLabel,
                      color = statusAccent,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Text(
                      text = "${matchmakingQueueState.riftLabel} • TEAM AVG",
                      color = Color(0xFFE2E8F0),
                      fontSize = 11.0.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                    )
                    ResonanceCrestIcon(sizeDp = 13.dp)
                    Text(
                      text = "${matchmakingQueueState.teamAvgResonance}",
                      color = Color(0xFFFFD700),
                      fontSize = 11.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                  Column(
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF040A14))
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                        .testTag("matchmaking_lobby_roster"),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = "PILOTS IN LOBBY: ${matchmakingQueueState.lobbyPilots.size}",
                        color = Color(0xFF34D399),
                        fontSize = 9.8.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                      Text(
                        text = "OPPONENTS READY: ${matchmakingQueueState.eligibleOpponentCount}",
                        color = Color(0xFF38BDF8),
                        fontSize = 9.8.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      matchmakingQueueState.lobbyPilots.forEach { pilot ->
                        val chipBorder =
                          when {
                            pilot.isLocalPilot -> Color(0xFF00F5D4)
                            pilot.isWingmate -> Color(0xFF34D399)
                            else -> Color(0xFFFFD166)
                          }
                        val synPrefix =
                          if (pilot.syndicateTag.isNotBlank()) "[${pilot.syndicateTag}] " else ""
                        Row(
                          modifier =
                            Modifier.clip(RoundedCornerShape(6.dp))
                              .background(Color(0xFF091426))
                              .border(1.dp, chipBorder.copy(alpha = 0.75f), RoundedCornerShape(6.dp))
                              .padding(horizontal = 8.dp, vertical = 4.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Text(
                            text = "$synPrefix${pilot.callsign} •",
                            color = Color.White,
                            fontSize = 9.2.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                          )
                          ResonanceCrestIcon(sizeDp = 11.dp)
                          Text(
                            text = "${pilot.resonance}",
                            color = Color(0xFFFFD700),
                            fontSize = 9.2.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                          )
                        }
                      }
                    }
                  }
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1E293B)),
                  ) {
                    Box(
                      modifier =
                        Modifier.fillMaxHeight()
                          .fillMaxWidth(matchmakingQueueState.progressFraction)
                          .background(
                            Brush.horizontalGradient(
                              listOf(Color(0xFF00F5D4), statusAccent)
                            )
                          ),
                    )
                  }
                  Text(
                    text =
                      String.format(
                        Locale.US,
                        "QUEUE TIME: %.1fs / %.1fs MAX (%.1fs REMAINING)",
                        matchmakingQueueState.elapsedSec,
                        matchmakingQueueState.maxDurationSec,
                        matchmakingQueueState.remainingSec,
                      ),
                    color = Color(0xFF00F5D4),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    if (!matchmakingQueueState.requiresOpponentTeam) {
                      Button(
                        onClick = { matchmakingQueueViewModel.deployNow() },
                        colors =
                          ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0E7490),
                            contentColor = Color.White,
                          ),
                        border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                        shape = RoundedCornerShape(10.dp),
                        modifier =
                          Modifier.weight(1f)
                            .height(40.dp)
                            .testTag("matchmaking_deploy_now_btn"),
                      ) {
                        Text(
                          text = "ENTER RIFT NOW",
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Black,
                          fontFamily = FontFamily.Monospace,
                        )
                      }
                    }
                    Button(
                      onClick = {
                        matchmakingQueueViewModel.cancelQueue()
                        sfx.playMutedClick()
                      },
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = Color(0xFF1E293B),
                          contentColor = Color(0xFFFCA5A5),
                        ),
                      border = BorderStroke(1.dp, Color(0xFFF87171)),
                      shape = RoundedCornerShape(10.dp),
                      modifier =
                        Modifier.weight(1f)
                          .height(40.dp)
                          .testTag("matchmaking_cancel_btn"),
                    ) {
                      Text(
                        text = "CANCEL QUEUE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                    }
                  }
                }
              }
            }
          }

          val noTeamsMsg = matchmakingQueueState.noticeMessage
          if (noTeamsMsg != null && !matchmakingQueueState.isQueueActive) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .zIndex(46f)
                  .background(Color(0xB802050B))
                  .clickable { matchmakingQueueViewModel.dismissNotice() }
                  .padding(20.dp)
                  .testTag("matchmaking_no_teams_banner"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                modifier =
                  Modifier.widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFFF87171), RoundedCornerShape(14.dp)),
                color = Color(0xF5060D1A),
                shape = RoundedCornerShape(14.dp),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = noTeamsMsg,
                    color = Color(0xFFFCA5A5),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Button(
                    onClick = { matchmakingQueueViewModel.dismissNotice() },
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color.White,
                      ),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                  ) {
                    Text(
                      text = "ACKNOWLEDGE",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }
          }
          if (showExitTutorialConfirmModal) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .zIndex(48f)
                  .background(Color(0xCC02050B))
                  .clickable { showExitTutorialConfirmModal = false }
                  .padding(20.dp)
                  .testTag("exit_tutorial_confirm_modal"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                modifier =
                  Modifier.widthIn(min = 300.dp, max = 440.dp)
                    .fillMaxWidth(0.78f)
                    .clickable(enabled = false) {}
                    .border(
                      1.5.dp,
                      Brush.linearGradient(
                        listOf(Color(0xFFFACC15), Color(0xFF00F5D4), Color(0xFF38BDF8))
                      ),
                      RoundedCornerShape(14.dp),
                    ),
                color = Color(0xF8060D1A),
                shape = RoundedCornerShape(14.dp),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "EXIT TUTORIAL?",
                    color = Color(0xFFFACC15),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                  Text(
                    text =
                      if (suspendedActiveMatch != null)
                        "Leave the solo flight tutorial and return to the Rift Hub? Your active sector match will remain ready."
                      else
                        "Leave the solo flight tutorial and return to the Rift Hub?",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Button(
                      onClick = {
                        showExitTutorialConfirmModal = false
                        sfx.playMutedClick()
                      },
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = Color(0xFF0F1F36),
                          contentColor = Color(0xFF00F5D4),
                        ),
                      border = BorderStroke(1.dp, Color(0xFF00F5D4)),
                      shape = RoundedCornerShape(10.dp),
                      modifier =
                        Modifier.weight(1f)
                          .height(48.dp)
                          .testTag("exit_tutorial_stay_button"),
                    ) {
                      Text(
                        text = "KEEP FLYING",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                    }
                    Button(
                      onClick = {
                        showExitTutorialConfirmModal = false
                        sfx.playMutedClick()
                        openNexusNode(NexusCoreNode.ORBITAL_HUB)
                      },
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = Color(0xFF2B121E),
                          contentColor = Color(0xFFFDA4AF),
                        ),
                      border = BorderStroke(1.dp, Color(0xFFFB7185)),
                      shape = RoundedCornerShape(10.dp),
                      modifier =
                        Modifier.weight(1f)
                          .height(48.dp)
                          .testTag("exit_tutorial_confirm_button"),
                    ) {
                      Text(
                        text = "EXIT TUTORIAL",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun CloudCustomGameRoom.toCustomGameConfig(): CustomGameConfig {
  val cleanCode =
    roomCode
      .ifBlank { id }
      .trim()
      .uppercase(java.util.Locale.US)
      .replace(Regex("[^A-Z0-9]"), "")
      .take(8)
  val isPriv = privateRoom || visibility.equals("private", ignoreCase = true)
  val resolvedInstanceId =
    instanceId
      .trim()
      .replace(Regex("[^A-Za-z0-9_\\-]"), "")
      .take(23)
      .ifBlank { "${if (isPriv) "priv" else "pub"}_$cleanCode" }
  val resolvedMode =
    RankedGameMode.entries.firstOrNull {
      it.id.equals(baseMode, ignoreCase = true) || it.name.equals(baseMode, ignoreCase = true)
    } ?: RankedGameMode.SECTOR_CONVERGENCE
  return CustomGameConfig(
    instanceId = resolvedInstanceId,
    roomCode = cleanCode,
    privateRoom = isPriv,
    title =
      title.ifBlank {
        "${hostCallsign.uppercase(java.util.Locale.US)} ${resolvedMode.title.uppercase(java.util.Locale.US)} [$cleanCode]"
      },
    hostCallsign = hostCallsign.ifBlank { "PILOT" },
    baseMode = resolvedMode,
    teamSizeBracket = teamSizeBracket.coerceIn(2, 20),
    matchDurationMinutes = matchDurationMinutes.coerceIn(0, 60),
    allowArmadasInFfa = allowArmadasInFfa,
    botsEnabled = botsEnabled,
    bulletSizeMult = bulletSizeMult.toFloat().coerceIn(0.4f, 4.0f),
    damageMult = damageMult.toFloat().coerceIn(0.25f, 4.0f),
    speedMult = speedMult.toFloat().coerceIn(0.4f, 3.0f),
    healthMult = healthMult.toFloat().coerceIn(0.5f, 4.0f),
    rechargeMult = rechargeMult.toFloat().coerceIn(0.4f, 4.0f),
    crateSpawnMult = crateSpawnMult.toFloat().coerceIn(0.2f, 4.0f),
    damageTakenScalePct = com.example.data.snapCustomFivePercentScale(damageTakenScalePct),
    weaponFluxCostScalePct = com.example.data.snapCustomFivePercentScale(weaponFluxCostScalePct),
    botCount = if (!botsEnabled) 0 else botCount.coerceIn(0, 19),
    botSkillLevel = botSkillLevel.coerceIn(0, 3),
    scoreCap = scoreCap.coerceIn(5, 500),
    hostUid = hostUid,
  )
}

private fun CustomGameConfig.toCloudCustomGameRoom(hostUid: String): CloudCustomGameRoom {
  val code = extractCustomRoomCode(this)
  val isPriv = isPrivateCustomGame(this)
  val cleanInstanceId =
    instanceId
      .trim()
      .replace(Regex("[^A-Za-z0-9_\\-]"), "")
      .take(23)
      .ifBlank { "${if (isPriv) "priv" else "pub"}_$code" }
  return CloudCustomGameRoom(
    id = code,
    roomCode = code,
    instanceId = cleanInstanceId,
    hostUid = hostUid,
    hostCallsign = hostCallsign.ifBlank { "PILOT" }.take(24),
    title = title.ifBlank { "CUSTOM RIFT [$code]" }.take(48),
    visibility = if (isPriv) "private" else "public",
    privateRoom = isPriv,
    baseMode = baseMode.id,
    teamSizeBracket = teamSizeBracket.coerceIn(2, 20),
    matchDurationMinutes = matchDurationMinutes.coerceIn(0, 60),
    allowArmadasInFfa = allowArmadasInFfa,
    botsEnabled = botsEnabled,
    bulletSizeMult = bulletSizeMult.toDouble(),
    damageMult = damageMult.toDouble(),
    speedMult = speedMult.toDouble(),
    healthMult = healthMult.toDouble(),
    rechargeMult = rechargeMult.toDouble(),
    crateSpawnMult = crateSpawnMult.toDouble(),
    damageTakenScalePct = com.example.data.snapCustomFivePercentScale(damageTakenScalePct),
    weaponFluxCostScalePct = com.example.data.snapCustomFivePercentScale(weaponFluxCostScalePct),
    botCount = if (!botsEnabled) 0 else botCount.coerceIn(0, 19),
    botSkillLevel = botSkillLevel.coerceIn(0, 3),
    scoreCap = scoreCap.coerceIn(5, 500),
    createdAtMs = System.currentTimeMillis(),
  )
}

