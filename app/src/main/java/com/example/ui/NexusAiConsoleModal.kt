package com.example.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.ArmadaMemberSlot
import com.example.data.CloudSyncHealth
import com.example.data.FriendPilotEntry
import com.example.data.LivePilotState
import com.example.data.LocalPilotPrefs
import androidx.compose.runtime.produceState
import com.example.data.LeaderboardEntry
import com.example.data.RiftBillingManager
import com.example.data.RiftCommunityRoles
import com.example.data.SyndicateChatMessage
import com.example.data.SyndicateInfo
import com.example.data.SyndicateWarRecord
import com.example.data.UgcModeration
import com.example.data.formatSurvivalDurationSec
import com.example.data.snapCustomFivePercentScale
import com.example.engine.AuthoredCoreSocket
import com.example.engine.CosmeticCatalogItem
import com.example.engine.CustomGameConfig
import com.example.engine.CustomShipLoadoutSlot
import com.example.engine.DailyConduitDirective
import com.example.engine.RankedGameMode
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftCodex
import com.example.engine.RiftGameEngine
import com.example.engine.RiftPlayfieldEntityRenderer
import com.example.engine.RiftProgressionCatalog
import com.example.engine.RiftSoundSynthesizer
import com.example.engine.RiftSpriteBaker
import com.example.engine.RiftVisualForgeState
import com.example.engine.ShipSpec
import com.example.engine.SpaceObstacleStyle
import com.example.engine.SyndicateCrestRecipe
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val NEXUS_STARTER_CHIPS =
  listOf(
    "How does Pulsar's 1-Bounce Rail-Laser work?",
    "Who holds the highest Peak Resonance record?",
    "Theorycraft a 100-pt Rift Frame sniper build",
    "Analyze my Peak Resonance Run & Top-Resonance Takedowns",
    "Compare Eclipse Stasis vs Umbra EMP",
    "Explain Flux Core, Stasis Breach & Rift Control",
  )

enum class NexusHubLayoutMode {
  SPLIT_COMMAND,
  CHANNELS_ONLY,
  DECK_ONLY,
}

enum class NexusCoreNode {
  ORBITAL_HUB,
  SUBSPACE_COMMS,
  CONVERGENCE_GATE,
  HANGAR_DECK,
  RIFT_CONDUIT,
  SYNDICATE_CITADEL,
  ARCHIVE_CODEX,
  HELM_SYSTEMS,
  STAR_FORGE,
}

enum class SyndicateCitadelSubDeck {
  SYNDICATES_WARS,
  STRIKE_WING,
}

enum class ArchiveCodexSubDeck {
  PILOT_DOSSIER,
  TACTICAL_CODEX,
}

internal enum class RiftHubSideBayMode {
  HUB_MAIN,
  HANGAR_BAY,
  RIFT_FRAME_BAY,
  SQUADRON_BAY,
  SYNDICATE_BAY,
  GAME_MODES_BAY,
  CONDUIT_BAY,
  SHARD_STORE_BAY,
  DOSSIER_BAY,
  HELM_CODEX_BAY,
  OVERWATCH_INSPECT_BAY,
}

private fun parseSideBayModeKey(rawKey: String): RiftHubSideBayMode =
  when (rawKey.trim().uppercase(Locale.US)) {
    "HANGAR_BAY" -> RiftHubSideBayMode.HANGAR_BAY
    "RIFT_FRAME_BAY" -> RiftHubSideBayMode.RIFT_FRAME_BAY
    "SQUADRON_BAY" -> RiftHubSideBayMode.SQUADRON_BAY
    "SYNDICATE_BAY" -> RiftHubSideBayMode.SYNDICATE_BAY
    "GAME_MODES_BAY", "ACTIVE_RIFTS_BAY" -> RiftHubSideBayMode.GAME_MODES_BAY
    "CONDUIT_BAY" -> RiftHubSideBayMode.CONDUIT_BAY
    "SHARD_STORE_BAY" -> RiftHubSideBayMode.SHARD_STORE_BAY
    "DOSSIER_BAY" -> RiftHubSideBayMode.DOSSIER_BAY
    "HELM_CODEX_BAY" -> RiftHubSideBayMode.HELM_CODEX_BAY
    "OVERWATCH_INSPECT_BAY" -> RiftHubSideBayMode.OVERWATCH_INSPECT_BAY
    else -> RiftHubSideBayMode.HUB_MAIN
  }

internal enum class SquadronPilotFilter {
  ALL,
  SYNDICATE,
  FRIENDS,
}

internal enum class SquadronPilotSort {
  RESONANCE,
  ACTIVITY,
}

internal data class SquadronOnlinePilotItem(
  val uid: String,
  val callsign: String,
  val syndicateTag: String,
  val bestShipId: Int,
  val lockedShipId: Int,
  val resonance: Int,
  val sectorLabel: String,
  val isFriend: Boolean,
  val isInSquadron: Boolean,
  val rawLivePilot: LivePilotState,
)

internal sealed interface OverwatchCircularPrompt {
  data object None : OverwatchCircularPrompt
  data object ResonanceLeaderboard : OverwatchCircularPrompt
  data object RiftFrameDrydock : OverwatchCircularPrompt
  data class FrameSlotRename(val slotId: String, val initialName: String) : OverwatchCircularPrompt
  data class SquadronTagRename(val initialTag: String) : OverwatchCircularPrompt
  data class SliderWorkbench(
    val key: String,
    val title: String,
    val subtitle: String,
    val currentValue: Float,
    val minValue: Float,
    val maxValue: Float,
    val stepSize: Float,
    val defaultValue: Float,
    val unitSuffix: String = "",
    val accentHex: Long = 0xFF00F5D4L,
    val presets: List<Pair<String, Float>> = emptyList(),
    val valueFormatter: ((Float) -> String)? = null,
    val hideInnerDone: Boolean = false,
    val onValueChange: (Float) -> Unit = {},
  ) : OverwatchCircularPrompt
  data class ShipInspect(
    val shipId: Int,
    val hideChargeButton: Boolean = false,
    val previewSkinId: Int? = null,
    val previewFinisherId: Int? = null,
    val previewHaloStyleId: Int? = null,
    val previewFinisherTriggerNonce: Int = 0,
    val cosmeticRevision: Int = 0,
  ) : OverwatchCircularPrompt
  data class SingleStatCompare(
    val statKey: String,
    val focusShipId: Int,
  ) : OverwatchCircularPrompt
  data class ShipCompare(
    val shipIdA: Int,
    val shipIdB: Int,
  ) : OverwatchCircularPrompt
  data class CompareWorkbench(
    val initialTab: Int = 0,
  ) : OverwatchCircularPrompt
  data class WeaponInspect(
    val isPrimary: Boolean,
    val weaponId: String,
    val sourceShipId: Int = 10,
    val allowInstall: Boolean = false,
  ) : OverwatchCircularPrompt
  data class WeaponCompare(
    val isPrimary: Boolean,
    val weaponIdA: String,
    val weaponIdB: String,
  ) : OverwatchCircularPrompt
  data class PilotInspect(val pilot: SquadronOnlinePilotItem) : OverwatchCircularPrompt
  data class ActionConfirm(
    val kicker: String,
    val title: String,
    val subtitle: String,
    val confirmLabel: String,
    val accentHex: Long,
    val onConfirm: () -> Unit = {},
  ) : OverwatchCircularPrompt
  data class CallsignRename(val initialCallsign: String) : OverwatchCircularPrompt
  data class SyndicateCrestBuilder(val syndicateTag: String) : OverwatchCircularPrompt
  data class InfoStageInspect(
    val kicker: String,
    val title: String,
    val badge: String,
    val summary: String,
    val tacticalNote: String = "",
    val accentHex: Long = 0xFF00F5D4L,
    val shipId: Int = 0,
    val buffTypeIndex: Int = Int.MIN_VALUE,
    val riftAnomalyId: String = "",
    val obstacleStyleOrdinal: Int = -1,
    val showStationPreview: Boolean = false,
    val showResonanceCrest: Boolean = false,
    val codexBasicIndex: Int = -1,
    val codexModeIndex: Int = -1,
    val primaryActionLabel: String = "",
    val primaryActionEnabled: Boolean = true,
    val primaryActionTestTag: String = "overwatch_info_primary_button",
    val onPrimaryAction: (() -> Unit)? = null,
    val secondaryActionLabel: String? = null,
    val secondaryActionTestTag: String = "overwatch_info_secondary_action_btn",
    val onSecondaryAction: (() -> Unit)? = null,
    val previewHullSkinId: Int? = null,
    val previewFinisherId: Int? = null,
    val previewWarpStyleId: Int? = null,
    val previewHaloStyleId: Int? = null,
    val modeInspectTarget: RankedGameMode? = null,
    val modeBracketOptions: List<Int> = emptyList(),
    val selectedModeBracket: Int = 0,
    val onSelectModeBracket: ((Int) -> Unit)? = null,
    val warFormatOptions: List<RankedGameMode> = emptyList(),
    val selectedWarFormat: RankedGameMode? = null,
    val onSelectWarFormat: ((RankedGameMode) -> Unit)? = null,
  ) : OverwatchCircularPrompt
  data class ConduitMissionBrief(
    val missionNumber: Int,
    val completionNonce: Int = 0,
  ) : OverwatchCircularPrompt
}

data class OverwatchRiftInstance(
  val key: String,
  val modeTitle: String,
  val riftLabel: String,
  val rankedMode: RankedGameMode,
  val customConfig: CustomGameConfig? = null,
  val pilotCount: Int,
  val combinedResonance: Int,
  val seedSalt: Int,
  val avgResonance: Int = 0,
  val remainingSeconds: Int = 3600,
)

internal fun formatOverwatchResonance(value: Int): String =
  String.format(Locale.US, "%,d", value.coerceAtLeast(0))

internal fun formatOverwatchTimerMmSs(totalSeconds: Int): String {
  val clamped = totalSeconds.coerceAtLeast(0)
  val mins = clamped / 60
  val secs = clamped % 60
  return String.format(Locale.US, "%02d:%02d", mins, secs)
}

internal fun generateSixCharRoomCode(seedSalt: Long = System.currentTimeMillis()): String {
  val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
  var v = abs(seedSalt xor 0x5DEECE66DL)
  val sb = StringBuilder(6)
  repeat(6) { idx ->
    val charIdx = ((v + idx * 17L) % alphabet.length).toInt()
    sb.append(alphabet[charIdx])
    v = (v * 1103515245L + 12345L) and 0x7FFFFFFFL
  }
  return sb.toString()
}

internal fun extractCustomRoomCode(instanceId: String): String {
  val parts = instanceId.split("_")
  val prefix = parts.firstOrNull()?.lowercase(Locale.US)
  if ((prefix == "priv" || prefix == "pub") && parts.size >= 2) {
    val candidate = parts[1].uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(8)
    if (candidate.length in 4..8) return candidate
  }
  return generateSixCharRoomCode(instanceId.hashCode().toLong())
}

internal fun extractCustomRoomCode(config: CustomGameConfig): String =
  config.roomCode
    .trim()
    .uppercase(Locale.US)
    .replace(Regex("[^A-Z0-9]"), "")
    .take(8)
    .takeIf { it.length in 4..8 }
    ?: extractCustomRoomCode(config.instanceId)

internal fun isPrivateCustomGame(config: CustomGameConfig): Boolean =
  config.privateRoom || config.instanceId.startsWith("priv_", ignoreCase = true)

private fun riftHubCardTransitionOrder(node: NexusCoreNode): Int =
  when (node) {
    NexusCoreNode.ORBITAL_HUB -> -1
    NexusCoreNode.HANGAR_DECK -> 0
    NexusCoreNode.STAR_FORGE -> 1
    NexusCoreNode.SUBSPACE_COMMS -> 2
    NexusCoreNode.CONVERGENCE_GATE -> 3
    NexusCoreNode.RIFT_CONDUIT -> 4
    NexusCoreNode.SYNDICATE_CITADEL -> 5
    NexusCoreNode.ARCHIVE_CODEX -> 6
    NexusCoreNode.HELM_SYSTEMS -> 7
  }

private fun isLeftSideHubCard(node: NexusCoreNode): Boolean =
  node == NexusCoreNode.HANGAR_DECK ||
    node == NexusCoreNode.STAR_FORGE ||
    node == NexusCoreNode.SUBSPACE_COMMS

@Composable
fun FluxToroidIcon(sizeDp: Dp = 14.dp, modifier: Modifier = Modifier) {
  val visualRev = RiftVisualForgeState.visualRevision
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val bmp = remember(visualRev, spriteRev) { RiftSpriteBaker.fluxIconBitmap.asImageBitmap() }
  Canvas(modifier = modifier.size(sizeDp)) {
    drawImage(
      bmp,
      dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
    )
  }
}

@Composable
fun ResonanceCrestIcon(sizeDp: Dp = 14.dp, modifier: Modifier = Modifier) {
  val visualRev = RiftVisualForgeState.visualRevision
  val bmp =
    remember(visualRev, RiftSpriteBaker.spriteVisualRevision) {
      RiftSpriteBaker.resonanceIconBitmap.asImageBitmap()
    }
  Canvas(modifier = modifier.size(sizeDp)) {
    drawImage(
      image = bmp,
      dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
      filterQuality = FilterQuality.High,
    )
  }
}

@Composable
fun RiftShardGemIcon(sizeDp: Dp = 14.dp, modifier: Modifier = Modifier) {
  val visualRev = RiftVisualForgeState.visualRevision
  val bmp = remember(visualRev) { RiftSpriteBaker.riftShardIconBitmap.asImageBitmap() }
  Canvas(modifier = modifier.size(sizeDp)) {
    drawImage(
      bmp,
      dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
    )
  }
}

/**
 * Renders an authentic baked 2.5D ship sprite (`RiftSpriteBaker.getShipSprite`) slowly spinning inside a
 * sculpted gunmetal/cyan socket, and—when `isCharged` is true—rings the ship with rotating 3D Flux icons
 * (`fluxIconBitmap`) that carry from the Hangar bay directly into the Rift Hub view.
 */
@Composable
internal fun Spinning25dShipWithOrbitingFlux(
  shipId: Int,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  isCharged: Boolean,
  isBestShip: Boolean = false,
  isSelected: Boolean = false,
  sizeDp: Dp = 54.dp,
  @Suppress("UNUSED_PARAMETER") orbitingFluxCount: Int = 5,
  trimStyleOverride: Int? = null,
  previewFinisherId: Int? = null,
  previewWarpStyleId: Int? = null,
  previewHaloStyleId: Int? = null,
  modifier: Modifier = Modifier,
) {
  val clampedId = shipId.coerceIn(1, 10)
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val customRev = RiftSpriteBaker.customShip9Version
  val effectiveTrim = (trimStyleOverride ?: RiftSpriteBaker.activeHullTrimStyle).coerceIn(0, 5)
  val visualRev = RiftVisualForgeState.visualRevision
  val shipBmp =
    remember(clampedId, spriteRev, customRev, effectiveTrim, visualRev) {
      RiftSpriteBaker.getShipSprite(
        shipId = clampedId,
        isAllied = true,
        isHitFlashing = false,
        trimStyleOverride = effectiveTrim,
      ).asImageBitmap()
    }

  Box(
    modifier = modifier.size(sizeDp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val minDim = size.minDimension
      if (minDim <= 6f) return@Canvas
      val cx = center.x
      val cy = center.y
      val socketR = minDim * 0.45f

      // 1. Sculpted 2.5D Gunmetal/Abyssal Turret Well (#02050B -> #091528 -> #0B192E)
      drawCircle(
        color = Color(0xD9010308),
        radius = socketR,
        center = Offset(cx, cy + 1.4.dp.toPx()),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              when {
                isCharged -> listOf(Color(0xFF102E4A), Color(0xFF060D1A), Color(0xFF02050B))
                isBestShip -> listOf(Color(0xFF241E0A), Color(0xFF091528), Color(0xFF02050B))
                else -> listOf(Color(0xFF0B192E), Color(0xFF060D1A), Color(0xFF02050B))
              },
            center = center,
            radius = socketR,
          ),
        radius = socketR,
        center = center,
      )

      val rimColor =
        when {
          isCharged -> Color(0xFF00F5D4)
          isBestShip -> Color(0xFFFFD700)
          isSelected -> Color(0xFF38BDF8)
          else -> Color(0xFF38BDF8).copy(alpha = 0.52f)
        }
      drawCircle(
        brush =
          Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.42f), rimColor, Color(0xFF02050B))
          ),
        radius = socketR,
        center = center,
        style = Stroke(width = if (isCharged || isBestShip || isSelected) 1.45.dp.toPx() else 1.0.dp.toPx()),
      )

      // Distinct Best-Ship Solar-Gold Crown Notches (differentiating Best Ship vs Charged/Selected Ship)
      if (isBestShip && !isCharged) {
        val crownR = socketR * 0.92f
        for (k in 0 until 4) {
          drawArc(
            color = Color(0xFFFFD700),
            startAngle = k * 90f - 14f,
            sweepAngle = 28f,
            useCenter = false,
            topLeft = Offset(cx - crownR, cy - crownR),
            size = Size(crownR * 2f, crownR * 2f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }
    }

    // 2. Slowly Spinning 2.5D Ship Sprite (with subtle phase offset per ship hull)
    val hasCosmeticFx =
      previewHaloStyleId != null || previewWarpStyleId != null || previewFinisherId != null
    val hullFraction =
      when {
        hasCosmeticFx -> 0.64f
        isCharged -> 0.82f
        else -> 0.85f
      }
    Image(
      bitmap = shipBmp,
      contentDescription = null,
      contentScale = ContentScale.Fit,
      modifier =
        Modifier.fillMaxSize(hullFraction)
          .graphicsLayer {
            rotationZ = (shipSpinDeg + clampedId * 27f) % 360f
          },
    )

    // 4. Live Animated Overwatch Preview FX (Resonance Leader Halos 0..3, Warp Signatures 0..3, Kill Finishers 0..4)
    if (hasCosmeticFx) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val minDim = size.minDimension
        if (minDim <= 10f) return@Canvas
        val cx = center.x
        val cy = center.y
        val baseR = minDim * 0.36f
        val cycleT = ((fluxOrbitRad / (2.0 * PI)).toFloat() % 1f).let { if (it < 0f) it + 1f else it }
        val rotDeg = cycleT * 360f

        previewHaloStyleId?.let { rawStyle ->
          val style = rawStyle.coerceIn(0, 3)
          when (style) {
            0 -> {
              val ringR = baseR * 1.12f
              drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = 0.72f),
                radius = ringR,
                center = center,
                style = Stroke(width = 1.4.dp.toPx()),
              )
              for (i in 0 until 4) {
                val a = ((rotDeg * 0.85f + i * 90f) * PI / 180.0).toFloat()
                drawLine(
                  color = Color(0xFFFDE047),
                  start = Offset(cx + cos(a) * (ringR - 3.dp.toPx()), cy + sin(a) * (ringR - 3.dp.toPx())),
                  end = Offset(cx + cos(a) * (ringR + 3.dp.toPx()), cy + sin(a) * (ringR + 3.dp.toPx())),
                  strokeWidth = 1.6.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
            }
            1 -> {
              val innerR = baseR * 1.04f
              val outerR = baseR * 1.24f
              drawCircle(
                color = Color(0xFFFACC15).copy(alpha = 0.85f),
                radius = innerR,
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
              )
              drawCircle(
                color = Color(0xFFFEF08A).copy(alpha = 0.45f),
                radius = outerR,
                center = center,
                style = Stroke(width = 1.0.dp.toPx()),
              )
              val chevPath = Path()
              for (i in 0 until 6) {
                val a = ((rotDeg + i * 60f) * PI / 180.0).toFloat()
                val ax = cos(a)
                val ay = sin(a)
                val tx = -ay
                val ty = ax
                val tipX = cx + ax * (outerR + 3.2.dp.toPx())
                val tipY = cy + ay * (outerR + 3.2.dp.toPx())
                val b1x = cx + ax * (innerR + 0.8.dp.toPx()) - tx * 2.6.dp.toPx()
                val b1y = cy + ay * (innerR + 0.8.dp.toPx()) - ty * 2.6.dp.toPx()
                val b2x = cx + ax * (innerR + 0.8.dp.toPx()) + tx * 2.6.dp.toPx()
                val b2y = cy + ay * (innerR + 0.8.dp.toPx()) + ty * 2.6.dp.toPx()
                chevPath.reset()
                chevPath.moveTo(tipX, tipY)
                chevPath.lineTo(b1x, b1y)
                chevPath.lineTo(b2x, b2y)
                chevPath.close()
                drawPath(chevPath, color = Color(0xFFFFD700).copy(alpha = 0.90f))
              }
            }
            2 -> {
              val ringR = baseR * 1.15f
              drawCircle(
                color = Color(0xFFA855F7).copy(alpha = 0.55f),
                radius = ringR,
                center = center,
                style = Stroke(width = 1.3.dp.toPx()),
              )
              val dSize = 3.6.dp.toPx()
              val dPath = Path()
              for (i in 0 until 4) {
                val a = ((rotDeg * 1.25f + i * 90f) * PI / 180.0).toFloat()
                val px = cx + cos(a) * ringR
                val py = cy + sin(a) * ringR
                dPath.reset()
                dPath.moveTo(px, py - dSize)
                dPath.lineTo(px + dSize * 0.72f, py)
                dPath.lineTo(px, py + dSize)
                dPath.lineTo(px - dSize * 0.72f, py)
                dPath.close()
                drawPath(dPath, color = Color(0xFFE9D5FF))
                drawPath(dPath, color = Color(0xFFC084FC), style = Stroke(width = 1.0.dp.toPx()))
              }
            }
            else -> {
              val outerR = baseR * 1.20f
              val innerR = baseR * 1.02f
              for (i in 0 until 3) {
                drawArc(
                  color = Color(0xFF00F5D4).copy(alpha = 0.92f),
                  startAngle = rotDeg * 1.3f + i * 120f,
                  sweepAngle = 56f,
                  useCenter = false,
                  topLeft = Offset(cx - outerR, cy - outerR),
                  size = Size(outerR * 2f, outerR * 2f),
                  style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                  color = Color(0xFFFB7185).copy(alpha = 0.88f),
                  startAngle = -rotDeg * 1.55f + i * 120f + 40f,
                  sweepAngle = 48f,
                  useCenter = false,
                  topLeft = Offset(cx - innerR, cy - innerR),
                  size = Size(innerR * 2f, innerR * 2f),
                  style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round),
                )
              }
            }
          }
        }

        previewWarpStyleId?.let { rawStyle ->
          val style = rawStyle.coerceIn(0, 3)
          val p = cycleT
          val fade = (1f - p).coerceIn(0f, 1f)
          when (style) {
            0 -> {
              val rOuter = baseR * (0.45f + p * 0.95f)
              val rInner = baseR * (0.28f + p * 0.62f)
              drawCircle(
                color = Color(0xFF00F5D4).copy(alpha = 0.86f * fade),
                radius = rOuter,
                center = center,
                style = Stroke(width = 2.1.dp.toPx()),
              )
              drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = 0.56f * fade),
                radius = rInner,
                center = center,
                style = Stroke(width = 1.3.dp.toPx()),
              )
            }
            1 -> {
              val rFlare = baseR * (0.55f + p * 0.80f)
              for (k in 0 until 2) {
                drawArc(
                  color = Color(0xFFFACC15).copy(alpha = 0.90f * fade),
                  startAngle = rotDeg * 1.4f + k * 180f,
                  sweepAngle = 115f,
                  useCenter = false,
                  topLeft = Offset(cx - rFlare, cy - rFlare),
                  size = Size(rFlare * 2f, rFlare * 2f),
                  style = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round),
                )
              }
              drawCircle(
                color = Color(0xFFFEF08A).copy(alpha = 0.30f * fade),
                radius = rFlare * 0.72f,
                center = center,
              )
            }
            2 -> {
              val rRing = baseR * (0.50f + p * 0.84f)
              drawCircle(
                color = Color(0xFFA855F7).copy(alpha = 0.82f * fade),
                radius = rRing,
                center = center,
                style = Stroke(width = 1.9.dp.toPx()),
              )
              for (i in 0 until 8) {
                val a = ((i * 45f + rotDeg * 0.9f) * PI / 180.0).toFloat()
                val r1 = baseR * (0.34f + p * 0.48f)
                val r2 = r1 + baseR * 0.34f * fade
                drawLine(
                  color = Color(0xFFE9D5FF).copy(alpha = 0.90f * fade),
                  start = Offset(cx + cos(a) * r1, cy + sin(a) * r1),
                  end = Offset(cx + cos(a) * r2, cy + sin(a) * r2),
                  strokeWidth = 1.6.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
            }
            else -> {
              val rShock = baseR * (0.42f + p * 0.98f)
              drawCircle(
                color = Color(0xFFF43F5E).copy(alpha = 0.92f * fade),
                radius = rShock,
                center = center,
                style = Stroke(width = 2.6.dp.toPx()),
              )
              drawCircle(
                color = Color(0xFFFDA4AF).copy(alpha = 0.65f * fade),
                radius = rShock * 0.68f,
                center = center,
                style = Stroke(width = 1.3.dp.toPx()),
              )
            }
          }
        }

        previewFinisherId?.let { rawStyle ->
          val style = rawStyle.coerceIn(0, 4)
          val p = cycleT
          val fade = (1f - p).coerceIn(0f, 1f)
          when (style) {
            0 -> {
              val rOuter = baseR * (0.36f + p * 1.05f)
              drawCircle(
                color = Color(0xFF00F5D4).copy(alpha = 0.90f * fade),
                radius = rOuter,
                center = center,
                style = Stroke(width = 2.4.dp.toPx()),
              )
              drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = 0.42f * fade),
                radius = rOuter * 0.65f,
                center = center,
              )
            }
            1 -> {
              if (p < 0.50f) {
                val pull = 1f - (p / 0.50f)
                val rIn = baseR * (0.28f + pull * 1.02f)
                drawCircle(
                  color = Color(0xFF6366F1).copy(alpha = 0.86f),
                  radius = rIn,
                  center = center,
                  style = Stroke(width = 2.0.dp.toPx()),
                )
                for (i in 0 until 8) {
                  val a = ((i * 45f + rotDeg) * PI / 180.0).toFloat()
                  drawLine(
                    color = Color(0xFFA5B4FC).copy(alpha = 0.85f),
                    start = Offset(cx + cos(a) * rIn, cy + sin(a) * rIn),
                    end = Offset(cx + cos(a) * (rIn * 0.52f), cy + sin(a) * (rIn * 0.52f)),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round,
                  )
                }
              } else {
                val snapP = (p - 0.50f) / 0.50f
                val snapFade = (1f - snapP).coerceIn(0f, 1f)
                val rSnap = baseR * (0.32f + snapP * 1.08f)
                drawCircle(
                  color = Color(0xFFE0E7FF).copy(alpha = 0.94f * snapFade),
                  radius = rSnap,
                  center = center,
                  style = Stroke(width = 2.6.dp.toPx()),
                )
              }
            }
            2 -> {
              val rCrown = baseR * (0.42f + p * 0.95f)
              drawCircle(
                color = Color(0xFFFFD700).copy(alpha = 0.92f * fade),
                radius = rCrown,
                center = center,
                style = Stroke(width = 2.3.dp.toPx()),
              )
              for (i in 0 until 12) {
                val a = ((i * 30f + rotDeg * 0.5f) * PI / 180.0).toFloat()
                val r1 = rCrown * 0.52f
                val r2 = rCrown * 1.15f
                drawLine(
                  color = Color(0xFFFEF08A).copy(alpha = 0.88f * fade),
                  start = Offset(cx + cos(a) * r1, cy + sin(a) * r1),
                  end = Offset(cx + cos(a) * r2, cy + sin(a) * r2),
                  strokeWidth = 1.5.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
            }
            3 -> {
              val rShatter = baseR * (0.38f + p * 0.96f)
              val shardPath = Path()
              for (i in 0 until 8) {
                val a = ((i * 45f + rotDeg * 0.65f) * PI / 180.0).toFloat()
                val ax = cos(a)
                val ay = sin(a)
                val tx = -ay
                val ty = ax
                val tipR = rShatter * 1.16f
                val baseShardR = rShatter * 0.68f
                shardPath.reset()
                shardPath.moveTo(cx + ax * tipR, cy + ay * tipR)
                shardPath.lineTo(cx + ax * baseShardR - tx * 2.8.dp.toPx(), cy + ay * baseShardR - ty * 2.8.dp.toPx())
                shardPath.lineTo(cx + ax * baseShardR + tx * 2.8.dp.toPx(), cy + ay * baseShardR + ty * 2.8.dp.toPx())
                shardPath.close()
                drawPath(shardPath, color = Color(0xFFC084FC).copy(alpha = 0.88f * fade))
              }
              drawCircle(
                color = Color(0xFFA855F7).copy(alpha = 0.72f * fade),
                radius = rShatter * 0.84f,
                center = center,
                style = Stroke(width = 1.6.dp.toPx()),
              )
            }
            else -> {
              val rApex = baseR * (0.36f + p * 1.04f)
              drawCircle(
                color = Color(0xFFFB7185).copy(alpha = 0.92f * fade),
                radius = rApex,
                center = center,
                style = Stroke(width = 2.4.dp.toPx()),
              )
              for (k in 0 until 3) {
                drawArc(
                  color = Color(0xFF00F5D4).copy(alpha = 0.90f * fade),
                  startAngle = rotDeg * 1.6f + k * 120f,
                  sweepAngle = 72f,
                  useCenter = false,
                  topLeft = Offset(cx - rApex * 0.78f, cy - rApex * 0.78f),
                  size = Size(rApex * 1.56f, rApex * 1.56f),
                  style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round),
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Official 3-Tier Gunmetal & Solar-Gold Winged Vortex Crest (`NEXUS` — Threshold Dynamics Studio, LLC):
 * - Symmetrical 3-tier swept dark-titanium starfighter wings (`#1E293B` / `#334155` / `#475569`)
 *   with `#FACC15` solar-gold & `#38BDF8` sky-cyan bevel highlights, dorsal crown fin, and twin lower fangs.
 * - Circular `#091326` / `#00F5D4` containment collar with 4 solar-gold compass notches cradling
 *   live-spinning `#00F5D4` / `#38BDF8` / `#A855F7` / `#EC4899` Rift vortex ribbons around a `#02040A` throat.
 */
@Composable
fun NexusMergedBrandEmblem(modifier: Modifier = Modifier, isStreaming: Boolean = false) {
  val headless = remember { isHeadlessGlEnvironment() }
  val phaseDeg =
    if (headless) {
      24f
    } else {
      val transition = rememberInfiniteTransition(label = "nexus_winged_vortex_crest")
      val animDeg by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 360f,
          animationSpec =
            infiniteRepeatable(
              tween(if (isStreaming) 1800 else 6200, easing = LinearEasing),
              RepeatMode.Restart,
            ),
          label = "crest_vortex_spin_deg",
        )
      animDeg
    }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return@Canvas
    val cx = w * 0.5f
    val cy = h * 0.5f
    val s = min(w, h) / 68f
    fun px(dx: Float) = cx + dx * s
    fun py(dy: Float) = cy + dy * s
    val center = Offset(cx, cy)

    // Ambient singularity corona behind the 3-tier wing frame
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x4400F5D4), Color(0x30A855F7), Color.Transparent),
          center = center,
          radius = 24f * s,
        ),
      radius = 24f * s,
      center = center,
    )

    val bevelStroke = (0.9f * s).coerceAtLeast(0.8f)

    // Helper for symmetrical left/right wing polygon
    fun drawSymWing(
      pts: FloatArray, // pairs of (dxPositive, dy)
      fill: Color,
      highlightFill: Color?,
      strokeCol: Color,
    ) {
      for (dir in intArrayOf(-1, 1)) {
        val path =
          Path().apply {
            moveTo(px(dir * pts[0]), py(pts[1]))
            var k = 2
            while (k < pts.size) {
              lineTo(px(dir * pts[k]), py(pts[k + 1]))
              k += 2
            }
            close()
          }
        drawPath(path, color = fill)
        if (highlightFill != null) {
          drawPath(path, color = highlightFill.copy(alpha = 0.25f))
        }
        drawPath(
          path,
          color = strokeCol,
          style = Stroke(width = bevelStroke, join = StrokeJoin.Round),
        )
      }
    }

    // TIER 1: Upper Swept Starfighter Wing Blades (Dark Gunmetal + Solar-Gold Bevels)
    drawSymWing(
      pts = floatArrayOf(12.2f, -8.2f, 31.2f, -18.2f, 25.4f, -8.8f, 14.0f, -4.6f),
      fill = Color(0xFF1E293B),
      highlightFill = Color(0xFF334155),
      strokeCol = Color(0xFFFACC15),
    )

    // TIER 2: Mid Primary Heavy Titanium Pinions (Gunmetal + Sky-Cyan Bevels)
    drawSymWing(
      pts = floatArrayOf(14.5f, -3.6f, 29.6f, -6.6f, 25.6f, 0.4f, 14.4f, 0.8f),
      fill = Color(0xFF334155),
      highlightFill = Color(0xFF475569),
      strokeCol = Color(0xFF38BDF8),
    )

    // TIER 3: Lower Swept Stabilizer Blades (Dark Titanium + Slate Trim)
    drawSymWing(
      pts = floatArrayOf(14.0f, 1.8f, 25.2f, 3.0f, 20.2f, 8.6f, 12.0f, 5.6f),
      fill = Color(0xFF1E293B),
      highlightFill = null,
      strokeCol = Color(0xFF94A3B8),
    )

    // Twin Lower Armored Fangs Cradling the Vortex Collar
    drawSymWing(
      pts = floatArrayOf(10.6f, 7.2f, 6.6f, 20.2f, 3.4f, 11.6f, 7.2f, 8.8f),
      fill = Color(0xFF334155),
      highlightFill = null,
      strokeCol = Color(0xFFFACC15),
    )

    // Crown Dorsal Apex Fin
    val crownFin =
      Path().apply {
        moveTo(px(0f), py(-20.8f))
        lineTo(px(3.5f), py(-14.0f))
        lineTo(px(0f), py(-15.4f))
        lineTo(px(-3.5f), py(-14.0f))
        close()
      }
    drawPath(crownFin, color = Color(0xFF1E293B))
    drawPath(crownFin, color = Color(0xFFFACC15), style = Stroke(width = bevelStroke, join = StrokeJoin.Round))

    // Outer Gunmetal & Cyan Containment Collar Ring
    val collarR = 14.4f * s
    drawCircle(color = Color(0xFF091326), radius = collarR, center = center)
    drawCircle(
      color = Color(0xFF475569),
      radius = collarR,
      center = center,
      style = Stroke(width = (1.8f * s).coerceAtLeast(1.0f)),
    )
    drawCircle(
      color = Color(0xFF00F5D4),
      radius = 13.0f * s,
      center = center,
      style = Stroke(width = (1.15f * s).coerceAtLeast(0.85f)),
    )

    // 4 Solar-Gold Compass Notches
    val notchStroke = (1.45f * s).coerceAtLeast(0.95f)
    drawLine(Color(0xFFFACC15), Offset(cx, py(-14.8f)), Offset(cx, py(-11.8f)), strokeWidth = notchStroke, cap = StrokeCap.Round)
    drawLine(Color(0xFFFACC15), Offset(cx, py(11.8f)), Offset(cx, py(14.8f)), strokeWidth = notchStroke, cap = StrokeCap.Round)
    drawLine(Color(0xFFFACC15), Offset(px(-14.8f), cy), Offset(px(-11.8f), cy), strokeWidth = notchStroke, cap = StrokeCap.Round)
    drawLine(Color(0xFFFACC15), Offset(px(11.8f), cy), Offset(px(14.8f), cy), strokeWidth = notchStroke, cap = StrokeCap.Round)

    // Live-Spinning Cyan, Sky, Violet & Magenta Rift Vortex Ribbons
    val ribbonColors =
      listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899))
    val outerRibbonR = 10.2f * s
    val innerRibbonR = 7.8f * s
    val ribbonStroke = (1.95f * s).coerceAtLeast(1.05f)
    for (arm in 0 until 4) {
      val col = ribbonColors[arm]
      drawArc(
        color = col,
        startAngle = phaseDeg + arm * 90f,
        sweepAngle = 64f,
        useCenter = false,
        topLeft = Offset(cx - outerRibbonR, cy - outerRibbonR),
        size = Size(outerRibbonR * 2f, outerRibbonR * 2f),
        style = Stroke(width = ribbonStroke, cap = StrokeCap.Round),
      )
      drawArc(
        color = col.copy(alpha = 0.85f),
        startAngle = phaseDeg * 1.35f + arm * 90f + 34f,
        sweepAngle = 52f,
        useCenter = false,
        topLeft = Offset(cx - innerRibbonR, cy - innerRibbonR),
        size = Size(innerRibbonR * 2f, innerRibbonR * 2f),
        style = Stroke(width = ribbonStroke * 0.78f, cap = StrokeCap.Round),
      )
    }

    // Deep #02040A Singularity Event-Horizon Throat & Specular Photon Arc
    val throatR = 5.8f * s
    drawCircle(color = Color(0xFF02040A), radius = throatR, center = center)
    drawCircle(
      color = Color(0xFF00F5D4),
      radius = throatR,
      center = center,
      style = Stroke(width = (0.9f * s).coerceAtLeast(0.75f)),
    )
    drawArc(
      color = Color.White,
      startAngle = -145f + phaseDeg * 0.35f,
      sweepAngle = 82f,
      useCenter = false,
      topLeft = Offset(cx - throatR * 0.72f, cy - throatR * 0.72f),
      size = Size(throatR * 1.44f, throatR * 1.44f),
      style = Stroke(width = (0.95f * s).coerceAtLeast(0.75f), cap = StrokeCap.Round),
    )
  }
}

@Composable
fun SwirlingRiftVortexGlyph(modifier: Modifier = Modifier, isStreaming: Boolean = false) {
  NexusMergedBrandEmblem(modifier = modifier, isStreaming = isStreaming)
}

@Composable
fun SwirlingRiftHudOrb(
  modifier: Modifier = Modifier,
  isStreaming: Boolean = false,
  onClick: () -> Unit,
) {
  val desc = stringResource(R.string.nexus_orb_content_desc)
  val unlocked = RiftCalibrationState.isUiUnlockedForDragging
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .clip(CircleShape)
        .semantics { contentDescription = desc }
        .clickable(enabled = !unlocked) { onClick() }
        .testTag("hud_btn_nexus_orb"),
    contentAlignment = Alignment.Center,
  ) {
    SwirlingRiftVortexGlyph(modifier = Modifier.size(36.dp), isStreaming = isStreaming)
  }
}

@Composable
fun SwirlingRiftHeaderPill(onClick: () -> Unit, tag: String, isStreaming: Boolean = false) {
  val desc = stringResource(R.string.nexus_orb_content_desc)
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .height(48.dp)
        .semantics { contentDescription = desc }
        .clickable { onClick() }
        .padding(vertical = 6.dp)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier.clip(RoundedCornerShape(8.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF102440), Color(0xFF071326))))
          .border(
            1.1.dp,
            Brush.horizontalGradient(listOf(Color(0xFF00F5D4), Color(0xFFB388FF))),
            RoundedCornerShape(8.dp),
          )
          .padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      SwirlingRiftVortexGlyph(modifier = Modifier.size(19.dp), isStreaming = isStreaming)
      Text(
        "RIFT HUB",
        color = Color(0xFF00F5D4),
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 0.5.sp,
      )
    }
  }
}

@Composable
fun NexusMasterModuleNavigationRibbon(
  activeModuleKey: String,
  onSelectNexusLobby: () -> Unit,
  onOpenHangar: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onOpenForge: () -> Unit = {},
  onOpenProgression: () -> Unit = {},
  onOpenArmadaModal: () -> Unit,
  onOpenSyndicateDirectory: () -> Unit,
  onOpenDossier: () -> Unit,
  onOpenCodex: () -> Unit,
  onOpenSettings: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onOpenCalibration: () -> Unit = onOpenForge,
  showReturnToArenaButton: Boolean = false,
  onReturnToArena: () -> Unit = {},
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(
          Brush.verticalGradient(
            listOf(Color(0xF810203A), Color(0xF5071122), Color(0xFA040A15))
          )
        )
        .border(
          1.2.dp,
          Brush.horizontalGradient(listOf(Color(0xAA00F5D4), Color(0x6638BDF8), Color(0x99FACC15))),
          RoundedCornerShape(10.dp),
        )
        .padding(horizontal = 8.dp)
        .horizontalScroll(rememberScrollState())
        .testTag("nexus_master_module_bar"),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    NexusRibbonPill("RIFT HUB", activeModuleKey == "NEXUS", Color(0xFF00F5D4), "nexus_module_pill_lobby", onSelectNexusLobby)
    NexusRibbonPill("HANGAR DECK", activeModuleKey == "HANGAR", Color(0xFF38BDF8), "nexus_module_pill_hangar", onOpenHangar)
    NexusRibbonPill("RIFT CONDUIT", activeModuleKey == "PROGRESSION", Color(0xFFE879F9), "nexus_module_pill_progression", onOpenProgression)
    NexusRibbonPill("SQUADRON", activeModuleKey == "ARMADA", Color(0xFF60A5FA), "nexus_module_pill_armada", onOpenArmadaModal)
    NexusRibbonPill("SYNDICATES", activeModuleKey == "SYNDICATES", Color(0xFFF59E0B), "nexus_module_pill_syndicates", onOpenSyndicateDirectory)
    NexusRibbonPill("PILOT DOSSIER", activeModuleKey == "DOSSIER", Color(0xFFA78BFA), "nexus_module_pill_dossier", onOpenDossier)
    NexusRibbonPill("TACTICAL CODEX", activeModuleKey == "CODEX", Color(0xFF34D399), "nexus_module_pill_codex", onOpenCodex)
    NexusRibbonPill("HELM SYSTEMS", activeModuleKey == "SETTINGS", Color(0xFF94A3B8), "nexus_module_pill_settings", onOpenSettings)
    if (showReturnToArenaButton) {
      NexusRibbonPill("ENTER RIFT", false, Color(0xFF00F5D4), "nexus_module_pill_return", onReturnToArena)
    }
  }
}

@Composable
private fun NexusRibbonPill(
  label: String,
  selected: Boolean,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .height(48.dp)
        .clickable { onClick() }
        .padding(vertical = 6.dp)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(8.dp))
          .background(
            if (selected) {
              Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.30f), accentColor.copy(alpha = 0.14f)))
            } else {
              Brush.verticalGradient(listOf(Color(0xE6101E36), Color(0xE6071020)))
            }
          )
          .border(
            if (selected) 1.3.dp else 1.dp,
            if (selected) accentColor else accentColor.copy(alpha = 0.55f),
            RoundedCornerShape(8.dp),
          )
          .padding(horizontal = 10.dp, vertical = 5.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        label,
        color = if (selected) Color.White else accentColor,
        fontSize = 8.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun NexusAiConsoleModal(
  messages: List<NexusChatMessage>,
  streamState: NexusStreamState,
  lastFailedQuestion: String?,
  activeShipSummary: String,
  pilotLevel: Int,
  pointBudget: Int,
  highestBountySummary: String,
  onSendQuestion: (String) -> Unit,
  onRetryLastQuestion: () -> Unit,
  onClearHistory: () -> Unit,
  onCloseModal: () -> Unit,
  callsign: String = "COMMANDER",
  syndicateTag: String = "GUEST",
  syndicateName: String = "UNAFFILIATED",
  activeShipId: Int = 1,
  bestShipId: Int = 1,
  riftShards: Long = 0L,
  unreadCommsCount: Int = 0,
  currentUserId: String = "",
  bootToNexusHub: Boolean = true,
  onToggleBootToNexusHub: (Boolean) -> Unit = {},
  totalOnlinePilots: Int = 0,
  syndicateOnlineCount: Int = 0,
  strikeWingOnlineCount: Int = 0,
  presetArmadasReadyCount: Int = 0,
  activeArmadaName: String = "",
  armadaSlots: List<ArmadaMemberSlot> = emptyList(),
  onlineHumanPilots: List<LivePilotState> = emptyList(),
  onResolvePilotBestShipId: (uid: String, fallbackShipId: Int) -> Int = { _, fb -> fb },
  activeRankedMode: RankedGameMode = RankedGameMode.SECTOR_CONVERGENCE,
  activeTeamSizeBracket: Int = 3,
  humanPilotCountByMode: (RankedGameMode) -> Int = { 0 },
  canQueueSyndicateWars: Pair<Boolean, String> = Pair(false, "Requires enlisted Syndicate"),
  syndicateWarRecord: SyndicateWarRecord = SyndicateWarRecord(tag = "GUEST"),
  onDeployToRankedMode: (RankedGameMode, Int) -> Unit = { _, _ -> },
  onLeaveMatch: () -> Unit = {},
  onOpenArmadaModal: () -> Unit = {},
  onQuickFormSyndicateArmada: () -> Unit = {},
  onOpenSyndicatesModal: () -> Unit = {},
  onOpenSyndicateDirectory: () -> Unit = onOpenSyndicatesModal,
  onOpenHangar: () -> Unit = {},
  onOpenDossier: () -> Unit = {},
  onOpenCodex: () -> Unit = {},
  onOpenSettings: () -> Unit = {},
  onOpenCalibration: () -> Unit = {},
  onOpenForge: () -> Unit = onOpenCalibration,
  onOpenHangarForShip: (Int) -> Unit = {},
  canAccessSyndicateServer: Boolean = false,
  syndicateCustomChannels: List<String> = listOf("#general"),
  syndicateInvitedGuests: Set<String> = emptySet(),
  onAddSyndicateChannel: (String) -> Unit = {},
  onDeleteSyndicateChannel: (String) -> Unit = {},
  onInviteSyndicateGuest: (String) -> Unit = {},
  onRevokeSyndicateGuest: (String) -> Unit = {},
  lobbyMessages: List<SyndicateChatMessage> = emptyList(),
  onSendChannelMessage: (channelKey: String, messageText: String) -> Unit = { _, _ -> },
  onSubmitBugReport: (category: String, description: String) -> Unit = { _, _ -> },
  onShareActiveRiftFrameBuild: () -> Unit = {},
  onLoadSharedRiftFrameBuild: (String) -> Unit = {},
  onPostStrikeWingInvite: () -> Unit = {},
  onPostPrivateRoomInvite: (roomCode: String, modeTitle: String) -> Unit = { _, _ -> },
  onJoinSharedStrikeWing: (SyndicateChatMessage) -> Unit = {},
  onAddOnlinePilotFriend: (String) -> Unit = {},
  onInviteOnlinePilotToWing: (LivePilotState) -> Unit = {},
  engine: RiftGameEngine? = null,
  isInMatch: Boolean = engine?.hasJoinedMatch == true && engine?.isEphemeralPracticeRift != true,
  onEnterPracticeRift: () -> Unit = onCloseModal,
  onEnterFreePracticeRift: () -> Unit = onEnterPracticeRift,
  onOpenHowToPlayTutorial: () -> Unit = onEnterPracticeRift,
  initialLayoutMode: NexusHubLayoutMode = NexusHubLayoutMode.DECK_ONLY,
  activeModuleKey: String = "NEXUS",
  activeNode: NexusCoreNode = NexusCoreNode.ORBITAL_HUB,
  onSelectNode: (NexusCoreNode) -> Unit = {},
  syndicateSubDeck: SyndicateCitadelSubDeck = SyndicateCitadelSubDeck.SYNDICATES_WARS,
  onSelectSyndicateSubDeck: (SyndicateCitadelSubDeck) -> Unit = {},
  archiveSubDeck: ArchiveCodexSubDeck = ArchiveCodexSubDeck.PILOT_DOSSIER,
  onSelectArchiveSubDeck: (ArchiveCodexSubDeck) -> Unit = {},
  onSelectNexusLobby: () -> Unit = { onSelectNode(NexusCoreNode.ORBITAL_HUB) },
  onOpenProgression: () -> Unit = {},
  isCalibrationLivePeeking: Boolean = false,
  hideTopHeaderForFullScreenStage: Boolean = false,
  liveResonance: Int = -1,
  isGoogleAuthenticated: Boolean = true,
  overwatchInstances: List<OverwatchRiftInstance> = emptyList(),
  selectedOverwatchKey: String = "",
  favoriteOverwatchKey: String = "",
  onSelectOverwatchKey: (String) -> Unit = {},
  onToggleFavoriteOverwatchKey: (String) -> Unit = {},
  onQuickZoneIntoOverwatch: (OverwatchRiftInstance) -> Unit = {},
  onUpdateOverwatchViewport: (cx: Float, cy: Float, radiusPx: Float) -> Unit = { _, _, _ -> },
  overwatchZoom: Float = 1.0f,
  onOverwatchTransformGesture:
    (centroidRootX: Float, centroidRootY: Float, panDxPx: Float, panDyPx: Float, zoomChange: Float) -> Unit =
    { _, _, _, _, _ -> },
  onResetOverwatchCamera: () -> Unit = {},
  onStageRankedModeViaHangar: ((RankedGameMode, Int) -> Unit)? = null,
  onStageCustomGameViaHangar: ((CustomGameConfig) -> Unit)? = null,
  onStageExistingCustomInstanceViaHangar: ((String) -> Unit)? = null,
  publicCustomGames: List<CustomGameConfig> = emptyList(),
  onLookupCustomRoomByCode: ((String, (CustomGameConfig?, String) -> Unit) -> Unit)? = null,
  onDeleteCustomInstance: (String) -> Unit = {},
  isNetworkOnline: Boolean = true,
  cloudSyncHealth: CloudSyncHealth = CloudSyncHealth(),
  onSwitchAccount: () -> Unit = {},
  requestedSideBayKey: String = "HUB_MAIN",
  requestedSideBayNonce: Int = 0,
  syndicateDirectory: List<SyndicateInfo> = emptyList(),
  syndicateStatusMessage: String? = null,
  onJoinOfficialSyndicate: (SyndicateInfo) -> Unit = {},
  onLeaveCurrentSyndicate: () -> Unit = {},
  onCharterCustomSyndicate: (tag: String, name: String, motto: String) -> Unit = { _, _, _ -> },
  onClaimDailyDirectiveSlot: (Int) -> Long = { 0L },
  onRerollDailyDirectiveSlot: (Int) -> Boolean = { false },
  onClaimDailySweepBonus: () -> Long = { 0L },
  onUnlockOrEquipCosmeticItem: (String, CosmeticCatalogItem) -> Pair<Boolean, String> = { _, _ -> false to "" },
  onUnlockOrEquipShipCosmetic: ((shipId: Int, item: CosmeticCatalogItem) -> Pair<Boolean, String>)? = null,
  onUnlockOrSelectFrameSlotId: (String) -> Pair<Boolean, String> = { false to "" },
  activeCustomSlotId: String = "Frame A",
  activeCustomSlot: CustomShipLoadoutSlot = CustomShipLoadoutSlot(),
  onSaveCustomSlot: (CustomShipLoadoutSlot) -> Unit = {},
  cloudLeaderboard: List<LeaderboardEntry> = emptyList(),
  cloudLeaderboardEntries: List<LeaderboardEntry> = cloudLeaderboard,
  onRenamePilotCallsign: (String) -> Pair<Boolean, String> = { false to "" },
  onResetLocalPilotTelemetry: () -> Unit = {},
  helmInitialSubDeck: Int = 0,
  sfxEnabled: Boolean = true,
  musicEnabled: Boolean = true,
  musicBpm: Int = 118,
  musicVolume: Float = 0.70f,
  sfxVolume: Float = 0.85f,
  cameraZoom: Float = 1.0f,
  playfieldTextScale: Float = 1.0f,
  onToggleSfx: () -> Unit = {},
  onToggleMusic: () -> Unit = {},
  onChangeMusicBpm: (Int) -> Unit = {},
  onChangeMusicVolume: (Float) -> Unit = {},
  onChangeSfxVolume: (Float) -> Unit = {},
  onChangeCameraZoom: (Float) -> Unit = {},
  onChangePlayfieldTextScale: (Float) -> Unit = {},
  onOpenChangelogModal: () -> Unit = {},
  onOpenAudioSynthForge: () -> Unit = {},
  updateStatusLabel: String = "v1.0.$CURRENT_RIFT_BUILD_VERSION UP TO DATE",
  hasUpdateAvailable: Boolean = false,
  onCheckOrApplyUpdate: () -> Unit = {},
  blockedPilotUids: Set<String> = emptySet(),
  onToggleBlockPilot: (String, String) -> Unit = { _, _ -> },
  onReportPilot: (String, String) -> Unit = { _, _ -> },
  onEnterHudDragArenaMode: () -> Unit = {},
  onSyncSyndicateMetaNow: () -> Unit = {},
  showStartupWelcomePrompt: Boolean = false,
  onDismissStartupWelcomePrompt: () -> Unit = {},
  renderModuleForNode: (@Composable (NexusCoreNode) -> Unit)? = null,
  embeddedModuleContent: (@Composable () -> Unit)? = null,
) {
  val params =
    NexusAiConsoleParams(
      messages = messages,
      streamState = streamState,
      lastFailedQuestion = lastFailedQuestion,
      activeShipSummary = activeShipSummary,
      pilotLevel = pilotLevel,
      pointBudget = pointBudget,
      highestBountySummary = highestBountySummary,
      onSendQuestion = onSendQuestion,
      onRetryLastQuestion = onRetryLastQuestion,
      onClearHistory = onClearHistory,
      onCloseModal = onCloseModal,
      callsign = callsign,
      syndicateTag = syndicateTag,
      syndicateName = syndicateName,
      activeShipId = activeShipId,
      bestShipId = bestShipId,
      riftShards = riftShards,
      unreadCommsCount = unreadCommsCount,
      currentUserId = currentUserId,
      bootToNexusHub = bootToNexusHub,
      onToggleBootToNexusHub = onToggleBootToNexusHub,
      totalOnlinePilots = totalOnlinePilots,
      syndicateOnlineCount = syndicateOnlineCount,
      strikeWingOnlineCount = strikeWingOnlineCount,
      presetArmadasReadyCount = presetArmadasReadyCount,
      activeArmadaName = activeArmadaName,
      armadaSlots = armadaSlots,
      onlineHumanPilots = onlineHumanPilots,
      onResolvePilotBestShipId = onResolvePilotBestShipId,
      activeRankedMode = activeRankedMode,
      activeTeamSizeBracket = activeTeamSizeBracket,
      humanPilotCountByMode = humanPilotCountByMode,
      canQueueSyndicateWars = canQueueSyndicateWars,
      syndicateWarRecord = syndicateWarRecord,
      onDeployToRankedMode = onDeployToRankedMode,
      onLeaveMatch = onLeaveMatch,
      onOpenArmadaModal = onOpenArmadaModal,
      onQuickFormSyndicateArmada = onQuickFormSyndicateArmada,
      onOpenSyndicatesModal = onOpenSyndicatesModal,
      onOpenSyndicateDirectory = onOpenSyndicateDirectory,
      onOpenHangar = onOpenHangar,
      onOpenDossier = onOpenDossier,
      onOpenCodex = onOpenCodex,
      onOpenSettings = onOpenSettings,
      onOpenCalibration = onOpenCalibration,
      onOpenForge = onOpenForge,
      onOpenHangarForShip = onOpenHangarForShip,
      canAccessSyndicateServer = canAccessSyndicateServer,
      syndicateCustomChannels = syndicateCustomChannels,
      syndicateInvitedGuests = syndicateInvitedGuests,
      onAddSyndicateChannel = onAddSyndicateChannel,
      onDeleteSyndicateChannel = onDeleteSyndicateChannel,
      onInviteSyndicateGuest = onInviteSyndicateGuest,
      onRevokeSyndicateGuest = onRevokeSyndicateGuest,
      lobbyMessages = lobbyMessages,
      onSendChannelMessage = onSendChannelMessage,
      onSubmitBugReport = onSubmitBugReport,
      onShareActiveRiftFrameBuild = onShareActiveRiftFrameBuild,
      onLoadSharedRiftFrameBuild = onLoadSharedRiftFrameBuild,
      onPostStrikeWingInvite = onPostStrikeWingInvite,
      onPostPrivateRoomInvite = onPostPrivateRoomInvite,
      onJoinSharedStrikeWing = onJoinSharedStrikeWing,
      onAddOnlinePilotFriend = onAddOnlinePilotFriend,
      onInviteOnlinePilotToWing = onInviteOnlinePilotToWing,
      engine = engine,
      isInMatch = isInMatch,
      onEnterPracticeRift = onEnterPracticeRift,
      onEnterFreePracticeRift = onEnterFreePracticeRift,
      onOpenHowToPlayTutorial = onOpenHowToPlayTutorial,
      initialLayoutMode = initialLayoutMode,
      activeModuleKey = activeModuleKey,
      activeNode = activeNode,
      onSelectNode = onSelectNode,
      syndicateSubDeck = syndicateSubDeck,
      onSelectSyndicateSubDeck = onSelectSyndicateSubDeck,
      archiveSubDeck = archiveSubDeck,
      onSelectArchiveSubDeck = onSelectArchiveSubDeck,
      onSelectNexusLobby = onSelectNexusLobby,
      onOpenProgression = onOpenProgression,
      isCalibrationLivePeeking = isCalibrationLivePeeking,
      hideTopHeaderForFullScreenStage = hideTopHeaderForFullScreenStage,
      liveResonance = liveResonance,
      isGoogleAuthenticated = isGoogleAuthenticated,
      overwatchInstances = overwatchInstances,
      selectedOverwatchKey = selectedOverwatchKey,
      favoriteOverwatchKey = favoriteOverwatchKey,
      onSelectOverwatchKey = onSelectOverwatchKey,
      onToggleFavoriteOverwatchKey = onToggleFavoriteOverwatchKey,
      onQuickZoneIntoOverwatch = onQuickZoneIntoOverwatch,
      onUpdateOverwatchViewport = onUpdateOverwatchViewport,
      overwatchZoom = overwatchZoom,
      onOverwatchTransformGesture = onOverwatchTransformGesture,
      onResetOverwatchCamera = onResetOverwatchCamera,
      onStageRankedModeViaHangar = onStageRankedModeViaHangar,
      onStageCustomGameViaHangar = onStageCustomGameViaHangar,
      onStageExistingCustomInstanceViaHangar = onStageExistingCustomInstanceViaHangar,
      publicCustomGames = publicCustomGames,
      onLookupCustomRoomByCode = onLookupCustomRoomByCode,
      onDeleteCustomInstance = onDeleteCustomInstance,
      isNetworkOnline = isNetworkOnline,
      cloudSyncHealth = cloudSyncHealth,
      onSwitchAccount = onSwitchAccount,
      requestedSideBayKey = requestedSideBayKey,
      requestedSideBayNonce = requestedSideBayNonce,
      syndicateDirectory = syndicateDirectory,
      syndicateStatusMessage = syndicateStatusMessage,
      onJoinOfficialSyndicate = onJoinOfficialSyndicate,
      onLeaveCurrentSyndicate = onLeaveCurrentSyndicate,
      onCharterCustomSyndicate = onCharterCustomSyndicate,
      onClaimDailyDirectiveSlot = onClaimDailyDirectiveSlot,
      onRerollDailyDirectiveSlot = onRerollDailyDirectiveSlot,
      onClaimDailySweepBonus = onClaimDailySweepBonus,
      onUnlockOrEquipCosmeticItem = onUnlockOrEquipCosmeticItem,
      onUnlockOrEquipShipCosmetic = onUnlockOrEquipShipCosmetic,
      onUnlockOrSelectFrameSlotId = onUnlockOrSelectFrameSlotId,
      activeCustomSlotId = activeCustomSlotId,
      activeCustomSlot = activeCustomSlot,
      onSaveCustomSlot = onSaveCustomSlot,
      cloudLeaderboardEntries =
        if (cloudLeaderboard.isNotEmpty()) cloudLeaderboard else cloudLeaderboardEntries,
      onRenamePilotCallsign = onRenamePilotCallsign,
      onResetLocalPilotTelemetry = onResetLocalPilotTelemetry,
      helmInitialSubDeck = helmInitialSubDeck,
      sfxEnabled = sfxEnabled,
      musicEnabled = musicEnabled,
      musicBpm = musicBpm,
      musicVolume = musicVolume,
      sfxVolume = sfxVolume,
      cameraZoom = cameraZoom,
      playfieldTextScale = playfieldTextScale,
      onToggleSfx = onToggleSfx,
      onToggleMusic = onToggleMusic,
      onChangeMusicBpm = onChangeMusicBpm,
      onChangeMusicVolume = onChangeMusicVolume,
      onChangeSfxVolume = onChangeSfxVolume,
      onChangeCameraZoom = onChangeCameraZoom,
      onChangePlayfieldTextScale = onChangePlayfieldTextScale,
      onOpenChangelogModal = onOpenChangelogModal,
      onOpenAudioSynthForge = onOpenAudioSynthForge,
      updateStatusLabel = updateStatusLabel,
      hasUpdateAvailable = hasUpdateAvailable,
      onCheckOrApplyUpdate = onCheckOrApplyUpdate,
      blockedPilotUids = blockedPilotUids,
      onToggleBlockPilot = onToggleBlockPilot,
      onReportPilot = onReportPilot,
      onEnterHudDragArenaMode = onEnterHudDragArenaMode,
      onSyncSyndicateMetaNow = onSyncSyndicateMetaNow,
      showStartupWelcomePrompt = showStartupWelcomePrompt,
      onDismissStartupWelcomePrompt = onDismissStartupWelcomePrompt,
      renderModuleForNode = renderModuleForNode,
      embeddedModuleContent = embeddedModuleContent,
    )
  CompositionLocalProvider(LocalIndication provides HubNoFlashIndication) {
    NexusAiConsoleRootContent(params = params)
  }
}

private class NexusAiConsoleParams(
  val messages: List<NexusChatMessage>,
  val streamState: NexusStreamState,
  val lastFailedQuestion: String?,
  val activeShipSummary: String,
  val pilotLevel: Int,
  val pointBudget: Int,
  val highestBountySummary: String,
  val onSendQuestion: (String) -> Unit,
  val onRetryLastQuestion: () -> Unit,
  val onClearHistory: () -> Unit,
  val onCloseModal: () -> Unit,
  val callsign: String,
  val syndicateTag: String,
  val syndicateName: String,
  val activeShipId: Int,
  val bestShipId: Int,
  val riftShards: Long,
  val unreadCommsCount: Int,
  val currentUserId: String,
  val bootToNexusHub: Boolean,
  val onToggleBootToNexusHub: (Boolean) -> Unit,
  val totalOnlinePilots: Int,
  val syndicateOnlineCount: Int,
  val strikeWingOnlineCount: Int,
  val presetArmadasReadyCount: Int,
  val activeArmadaName: String,
  val armadaSlots: List<ArmadaMemberSlot>,
  val onlineHumanPilots: List<LivePilotState>,
  val onResolvePilotBestShipId: (uid: String, fallbackShipId: Int) -> Int,
  val activeRankedMode: RankedGameMode,
  val activeTeamSizeBracket: Int,
  val humanPilotCountByMode: (RankedGameMode) -> Int,
  val canQueueSyndicateWars: Pair<Boolean, String>,
  val syndicateWarRecord: SyndicateWarRecord,
  val onDeployToRankedMode: (RankedGameMode, Int) -> Unit,
  val onLeaveMatch: () -> Unit,
  val onOpenArmadaModal: () -> Unit,
  val onQuickFormSyndicateArmada: () -> Unit,
  val onOpenSyndicatesModal: () -> Unit,
  val onOpenSyndicateDirectory: () -> Unit,
  val onOpenHangar: () -> Unit,
  val onOpenDossier: () -> Unit,
  val onOpenCodex: () -> Unit,
  val onOpenSettings: () -> Unit,
  val onOpenCalibration: () -> Unit,
  val onOpenForge: () -> Unit,
  val onOpenHangarForShip: (Int) -> Unit,
  val canAccessSyndicateServer: Boolean,
  val syndicateCustomChannels: List<String>,
  val syndicateInvitedGuests: Set<String>,
  val onAddSyndicateChannel: (String) -> Unit,
  val onDeleteSyndicateChannel: (String) -> Unit,
  val onInviteSyndicateGuest: (String) -> Unit,
  val onRevokeSyndicateGuest: (String) -> Unit,
  val lobbyMessages: List<SyndicateChatMessage>,
  val onSendChannelMessage: (channelKey: String, messageText: String) -> Unit,
  val onSubmitBugReport: (category: String, description: String) -> Unit,
  val onShareActiveRiftFrameBuild: () -> Unit,
  val onLoadSharedRiftFrameBuild: (String) -> Unit,
  val onPostStrikeWingInvite: () -> Unit,
  val onPostPrivateRoomInvite: (roomCode: String, modeTitle: String) -> Unit,
  val onJoinSharedStrikeWing: (SyndicateChatMessage) -> Unit,
  val onAddOnlinePilotFriend: (String) -> Unit,
  val onInviteOnlinePilotToWing: (LivePilotState) -> Unit,
  val engine: RiftGameEngine?,
  val isInMatch: Boolean,
  val onEnterPracticeRift: () -> Unit,
  val onEnterFreePracticeRift: () -> Unit,
  val onOpenHowToPlayTutorial: () -> Unit,
  val initialLayoutMode: NexusHubLayoutMode,
  val activeModuleKey: String,
  val activeNode: NexusCoreNode,
  val onSelectNode: (NexusCoreNode) -> Unit,
  val syndicateSubDeck: SyndicateCitadelSubDeck,
  val onSelectSyndicateSubDeck: (SyndicateCitadelSubDeck) -> Unit,
  val archiveSubDeck: ArchiveCodexSubDeck,
  val onSelectArchiveSubDeck: (ArchiveCodexSubDeck) -> Unit,
  val onSelectNexusLobby: () -> Unit,
  val onOpenProgression: () -> Unit,
  val isCalibrationLivePeeking: Boolean,
  val hideTopHeaderForFullScreenStage: Boolean,
  val liveResonance: Int,
  val isGoogleAuthenticated: Boolean,
  val overwatchInstances: List<OverwatchRiftInstance>,
  val selectedOverwatchKey: String,
  val favoriteOverwatchKey: String,
  val onSelectOverwatchKey: (String) -> Unit,
  val onToggleFavoriteOverwatchKey: (String) -> Unit,
  val onQuickZoneIntoOverwatch: (OverwatchRiftInstance) -> Unit,
  val onUpdateOverwatchViewport: (cx: Float, cy: Float, radiusPx: Float) -> Unit,
  val overwatchZoom: Float,
  val onOverwatchTransformGesture:
    (centroidRootX: Float, centroidRootY: Float, panDxPx: Float, panDyPx: Float, zoomChange: Float) -> Unit,
  val onResetOverwatchCamera: () -> Unit,
  val onStageRankedModeViaHangar: ((RankedGameMode, Int) -> Unit)?,
  val onStageCustomGameViaHangar: ((CustomGameConfig) -> Unit)?,
  val onStageExistingCustomInstanceViaHangar: ((String) -> Unit)?,
  val publicCustomGames: List<CustomGameConfig>,
  val onLookupCustomRoomByCode: ((String, (CustomGameConfig?, String) -> Unit) -> Unit)?,
  val onDeleteCustomInstance: (String) -> Unit,
  val isNetworkOnline: Boolean,
  val cloudSyncHealth: CloudSyncHealth,
  val onSwitchAccount: () -> Unit,
  val requestedSideBayKey: String,
  val requestedSideBayNonce: Int,
  val syndicateDirectory: List<SyndicateInfo>,
  val syndicateStatusMessage: String?,
  val onJoinOfficialSyndicate: (SyndicateInfo) -> Unit,
  val onLeaveCurrentSyndicate: () -> Unit,
  val onCharterCustomSyndicate: (tag: String, name: String, motto: String) -> Unit,
  val onClaimDailyDirectiveSlot: (Int) -> Long,
  val onRerollDailyDirectiveSlot: (Int) -> Boolean,
  val onClaimDailySweepBonus: () -> Long,
  val onUnlockOrEquipCosmeticItem: (String, CosmeticCatalogItem) -> Pair<Boolean, String>,
  val onUnlockOrEquipShipCosmetic: ((shipId: Int, item: CosmeticCatalogItem) -> Pair<Boolean, String>)?,
  val onUnlockOrSelectFrameSlotId: (String) -> Pair<Boolean, String>,
  val activeCustomSlotId: String,
  val activeCustomSlot: CustomShipLoadoutSlot,
  val onSaveCustomSlot: (CustomShipLoadoutSlot) -> Unit,
  val cloudLeaderboardEntries: List<LeaderboardEntry>,
  val onRenamePilotCallsign: (String) -> Pair<Boolean, String>,
  val onResetLocalPilotTelemetry: () -> Unit,
  val helmInitialSubDeck: Int,
  val sfxEnabled: Boolean,
  val musicEnabled: Boolean,
  val musicBpm: Int,
  val musicVolume: Float,
  val sfxVolume: Float,
  val cameraZoom: Float,
  val playfieldTextScale: Float,
  val onToggleSfx: () -> Unit,
  val onToggleMusic: () -> Unit,
  val onChangeMusicBpm: (Int) -> Unit,
  val onChangeMusicVolume: (Float) -> Unit,
  val onChangeSfxVolume: (Float) -> Unit,
  val onChangeCameraZoom: (Float) -> Unit,
  val onChangePlayfieldTextScale: (Float) -> Unit,
  val onOpenChangelogModal: () -> Unit,
  val onOpenAudioSynthForge: () -> Unit,
  val updateStatusLabel: String,
  val hasUpdateAvailable: Boolean,
  val onCheckOrApplyUpdate: () -> Unit,
  val blockedPilotUids: Set<String>,
  val onToggleBlockPilot: (String, String) -> Unit,
  val onReportPilot: (String, String) -> Unit,
  val onEnterHudDragArenaMode: () -> Unit,
  val onSyncSyndicateMetaNow: () -> Unit,
  val showStartupWelcomePrompt: Boolean,
  val onDismissStartupWelcomePrompt: () -> Unit,
  val renderModuleForNode: (@Composable (NexusCoreNode) -> Unit)?,
  val embeddedModuleContent: (@Composable () -> Unit)?,
) {
  val isStreaming: Boolean
    get() = streamState is NexusStreamState.Loading || streamState is NexusStreamState.Streaming

  val cleanSyndicateTag: String
    get() =
      if (!isGoogleAuthenticated) {
        "RFT"
      } else {
        val upper = syndicateTag.trim().uppercase(Locale.US)
        if (upper.isBlank() || upper in setOf("RFT", "GUEST", "FREE", "SOLO", "UNAFFILIATED", "NONE", "BOT")) {
          ""
        } else {
          upper
        }
      }

  val resolvedLiveResonance: Int
    get() =
      when {
        liveResonance >= 0 -> liveResonance
        engine != null -> engine.liveResonance
        else -> ((pilotLevel - 1).coerceAtLeast(0) * 18)
      }

  val isCalibrationPeekActive: Boolean
    get() = activeModuleKey == "CALIBRATE" && isCalibrationLivePeeking
}

private class NexusConsoleUiState(
  val context: Context,
  val localPrefs: LocalPilotPrefs,
  val chargedPrefs: android.content.SharedPreferences,
  initialChargedPrefsKey: String,
  initialTeamSizeBracket: Int,
  initialCustomGame: CustomGameConfig?,
  initialSideBayKey: String,
) {
  var selectedChannelKey by mutableStateOf("#rift-ai")
  var showOnlineRosterPane by mutableStateOf(true)
  var inputQuery by mutableStateOf("")
  var channelChatInput by mutableStateOf("")

  var skirmishBracket by mutableIntStateOf(initialTeamSizeBracket.coerceIn(2, 5))
  var riftControlBracket by
    mutableIntStateOf(if (initialTeamSizeBracket >= 10) 10 else if (initialTeamSizeBracket >= 5) 5 else 3)
  var syndicateWarBracket by
    mutableIntStateOf(if (initialTeamSizeBracket >= 10) 10 else if (initialTeamSizeBracket >= 5) 5 else 3)

  var customIsPrivateRoom by mutableStateOf(false)
  var generatedRoomCode by mutableStateOf(generateSixCharRoomCode())
  var joinRoomCodeDraft by mutableStateOf("")
  var roomCodeBanner by mutableStateOf<String?>(null)
  val unlockedPrivateCodes = mutableStateListOf<String>()

  var customRoomTitleDraft by mutableStateOf("")
  var customBaseMode by mutableStateOf(RankedGameMode.SECTOR_CONVERGENCE)
  var customResetMinutes by mutableIntStateOf(10)
  var customTeamBracket by mutableIntStateOf(5)
  var customAllowArmadasInFfa by mutableStateOf(true)

  fun selectCustomBaseMode(mode: RankedGameMode) {
    customBaseMode = mode
    customTeamBracket =
      when (mode) {
        RankedGameMode.RIFT_SKIRMISH ->
          if (customTeamBracket in listOf(2, 3, 4, 5)) customTeamBracket else 3
        RankedGameMode.RIFT_CONTROL,
        RankedGameMode.SYNDICATE_WARS,
        RankedGameMode.FRACTURE,
        RankedGameMode.RIFT_IGNITION ->
          if (customTeamBracket in listOf(3, 5, 10)) customTeamBracket else 5
        RankedGameMode.STASIS_BREACH -> 10
        RankedGameMode.SECTOR_CONVERGENCE,
        RankedGameMode.FLUX_CORE -> 20
      }
  }
  var customBotsEnabled by mutableStateOf(true)
  var customBotCount by mutableIntStateOf(initialCustomGame?.botCount ?: 12)
  var customBotSkillLevel by mutableIntStateOf(initialCustomGame?.botSkillLevel ?: 1)
  var customScoreCap by mutableIntStateOf(initialCustomGame?.scoreCap ?: 50)
  var customBulletSizeMult by mutableFloatStateOf(1.0f)
  var customSpeedMult by mutableFloatStateOf(1.0f)
  var customRechargeMult by mutableFloatStateOf(1.0f)
  var customDamageMult by mutableFloatStateOf(1.0f)
  var customCrateSpawnMult by mutableFloatStateOf(1.0f)
  var customDamageTakenScalePct by
    mutableIntStateOf(snapCustomFivePercentScale(initialCustomGame?.damageTakenScalePct ?: 100))
  var customWeaponFluxCostScalePct by
    mutableIntStateOf(snapCustomFivePercentScale(initialCustomGame?.weaponFluxCostScalePct ?: 100))
  var showHubSurvivalSpreadsheetModal by mutableStateOf(false)

  var showChannelManager by mutableStateOf(false)
  var newChannelDraft by mutableStateOf("")
  var showGuestManager by mutableStateOf(false)
  var guestCallsignDraft by mutableStateOf("")

  var bugCategory by mutableStateOf("PHYSICS / COLLISION")
  var bugDescription by mutableStateOf("")
  var bugStatusBanner by mutableStateOf<String?>(null)

  var focusedOrbitalIndex by mutableIntStateOf(0)
  var sideBayMode by mutableStateOf(parseSideBayModeKey(initialSideBayKey))
  var overwatchPrompt by mutableStateOf<OverwatchCircularPrompt>(OverwatchCircularPrompt.None)
  var squadronFilter by mutableStateOf(SquadronPilotFilter.ALL)
  var squadronSort by mutableStateOf(SquadronPilotSort.RESONANCE)
  var selectedSquadronPilotUid by mutableStateOf("")
  var squadronStatusBanner by mutableStateOf<String?>(null)

  var chargedShipId by
    mutableIntStateOf(chargedPrefs.getInt(initialChargedPrefsKey, 0).let { if (it in 1..10) it else 0 })

  var showWarpOffConfirmModal by mutableStateOf(false)
  var showSwitchAccountConfirmModal by mutableStateOf(false)
  val localEchoMessages = mutableStateMapOf<String, MutableList<SyndicateChatMessage>>()

  var glViewRef by mutableStateOf<NexusSpaceGlView?>(null)
  var hubApertureRootBounds by mutableStateOf(Triple(0f, 0f, 0f))
  var modalRootOrigin by mutableStateOf(Offset.Zero)
  var lastCardNodeForSlide by mutableStateOf(NexusCoreNode.HANGAR_DECK)

  fun updateCustomDamageTakenScale(rawPct: Int, engine: RiftGameEngine?) {
    val snapped = snapCustomFivePercentScale(rawPct)
    customDamageTakenScalePct = snapped
    engine?.currentCustomGame?.let { activeCfg ->
      activeCfg.damageTakenScalePct = snapped
    }
  }

  fun updateCustomWeaponFluxCostScale(rawPct: Int, engine: RiftGameEngine?) {
    val snapped = snapCustomFivePercentScale(rawPct)
    customWeaponFluxCostScalePct = snapped
    engine?.currentCustomGame?.let { activeCfg ->
      activeCfg.weaponFluxCostScalePct = snapped
    }
  }

  fun chargeShipAcrossAllModes(
    targetShipId: Int,
    chargedPrefsKey: String,
    params: NexusAiConsoleParams,
  ) {
    val clamped = targetShipId.coerceIn(1, 10)
    chargedShipId = clamped
    chargedPrefs.edit().putInt(chargedPrefsKey, clamped).apply()
    localPrefs.setPreferredShipId(clamped, params.currentUserId.ifBlank { null })
    params.onOpenHangarForShip(clamped)
    params.engine?.let { eng ->
      if (eng.hasJoinedMatch && !eng.isHubOverwatchActive) {
        eng.isShipLockedForMatch = false
        eng.switchLocalPlayerShip(clamped, forceFromHangar = true)
      }
    }
  }

  fun submitNexusAiQuery(
    params: NexusAiConsoleParams,
    keyboardController: androidx.compose.ui.platform.SoftwareKeyboardController?,
  ) {
    val trimmed = inputQuery.trim()
    if (trimmed.isNotEmpty() && !params.isStreaming) {
      inputQuery = ""
      keyboardController?.hide()
      params.onSendQuestion(trimmed)
    }
  }

  fun postToCloudChannel(channelKey: String, rawText: String, params: NexusAiConsoleParams) {
    val clean = rawText.trim()
    if (clean.isEmpty()) return
    val normalizedKey = channelKey.trim().lowercase(Locale.US)
    val echo =
      SyndicateChatMessage(
        id = "local_${System.currentTimeMillis()}",
        senderUid = params.currentUserId,
        senderCallsign = params.callsign,
        senderSyndicateTag = params.cleanSyndicateTag,
        timestampLabel = channelKey.uppercase(Locale.US).take(24),
        messageText = clean,
        createdAtMs = System.currentTimeMillis(),
      )
    localEchoMessages.getOrPut(normalizedKey) { mutableStateListOf() }.add(echo)
    params.onSendChannelMessage(channelKey, clean)
  }

  fun resolveGateDeployShipId(params: NexusAiConsoleParams): Int {
    val uidOrNull = params.currentUserId.ifBlank { null }
    val hasAnyRes =
      params.resolvedLiveResonance > 0 ||
        localPrefs.getAllShipResonances(uidOrNull).values.any { it > 0 }
    val resolvedBestShipForGate = if (hasAnyRes && params.bestShipId in 1..10) params.bestShipId else 0
    val clampedActiveShipForGate = params.activeShipId.coerceIn(1, 10)
    val isGateShipSelected =
      chargedShipId in 1..10 ||
        params.activeShipSummary.startsWith("CHARGED|", ignoreCase = true) ||
        params.activeShipSummary.startsWith("LOCKED|", ignoreCase = true) ||
        params.engine?.isShipLockedForMatch == true ||
        resolvedBestShipForGate == 0 ||
        clampedActiveShipForGate != resolvedBestShipForGate
    return when {
      chargedShipId in 1..10 -> chargedShipId
      isGateShipSelected -> clampedActiveShipForGate
      else -> resolvedBestShipForGate.coerceIn(1, 10)
    }
  }

  fun deployOrStageRankedSelection(mode: RankedGameMode, bracket: Int, params: NexusAiConsoleParams) {
    if (chargedShipId in 1..10) {
      params.onOpenHangarForShip(chargedShipId)
    }
    if (params.onStageRankedModeViaHangar != null) {
      params.onStageRankedModeViaHangar.invoke(mode, bracket)
      return
    }
    params.onDeployToRankedMode(mode, bracket)
  }

  fun deployOrStageExistingCustom(
    instanceId: String,
    gateDeployShipId: Int,
    params: NexusAiConsoleParams,
  ) {
    if (chargedShipId in 1..10) {
      params.onOpenHangarForShip(chargedShipId)
    }
    if (params.onStageExistingCustomInstanceViaHangar != null) {
      params.onStageExistingCustomInstanceViaHangar.invoke(instanceId)
      return
    }
    params.engine?.let { eng ->
      eng.isShipLockedForMatch = false
      eng.switchLocalPlayerShip(gateDeployShipId, forceFromHangar = true)
      eng.joinCustomGame(instanceId)
      RiftCalibrationState.applyCalibrationChangesLive(eng, context)
    }
    params.onCloseModal()
  }

  fun deployOrStageNewCustomConfig(
    cfg: CustomGameConfig,
    gateDeployShipId: Int,
    params: NexusAiConsoleParams,
  ) {
    if (chargedShipId in 1..10) {
      params.onOpenHangarForShip(chargedShipId)
    }
    if (params.onStageCustomGameViaHangar != null) {
      params.onStageCustomGameViaHangar.invoke(cfg)
      return
    }
    params.engine?.let { eng ->
      eng.isShipLockedForMatch = false
      eng.switchLocalPlayerShip(gateDeployShipId, forceFromHangar = true)
      eng.createAndJoinCustomGame(cfg)
      RiftCalibrationState.botsEnabled = cfg.botsEnabled
      RiftCalibrationState.applyCalibrationChangesLive(eng, context)
    }
    params.onCloseModal()
  }

  fun launchCustomGameFromDraft(gateDeployShipId: Int, params: NexusAiConsoleParams) {
    val prefix = if (customIsPrivateRoom) "priv" else "pub"
    val code = generatedRoomCode
    if (code !in unlockedPrivateCodes) {
      unlockedPrivateCodes.add(code)
    }
    val modeShort = customBaseMode.title.uppercase(Locale.US)
    val resolvedBracket =
      when (customBaseMode) {
        RankedGameMode.RIFT_SKIRMISH ->
          if (customTeamBracket in listOf(2, 3, 4, 5)) customTeamBracket else 3
        RankedGameMode.RIFT_CONTROL,
        RankedGameMode.SYNDICATE_WARS,
        RankedGameMode.FRACTURE,
        RankedGameMode.RIFT_IGNITION ->
          if (customTeamBracket in listOf(3, 5, 10)) customTeamBracket else 5
        RankedGameMode.STASIS_BREACH -> 10
        RankedGameMode.SECTOR_CONVERGENCE,
        RankedGameMode.FLUX_CORE -> 20
      }
    val resolvedTitle =
      customRoomTitleDraft
        .trim()
        .take(32)
        .ifBlank { "${params.callsign.uppercase(Locale.US)} $modeShort [$code]" }
    val cfg =
      CustomGameConfig(
        instanceId = "${prefix}_${code}",
        roomCode = code,
        privateRoom = customIsPrivateRoom,
        hostUid = params.currentUserId,
        title = resolvedTitle,
        hostCallsign = params.callsign,
        baseMode = customBaseMode,
        teamSizeBracket = resolvedBracket,
        matchDurationMinutes = customResetMinutes,
        allowArmadasInFfa = customAllowArmadasInFfa,
        botsEnabled = customBotsEnabled,
        bulletSizeMult = customBulletSizeMult,
        damageMult = customDamageMult,
        speedMult = customSpeedMult,
        healthMult = 1.0f,
        rechargeMult = customRechargeMult,
        crateSpawnMult = customCrateSpawnMult,
        damageTakenScalePct = customDamageTakenScalePct,
        weaponFluxCostScalePct = customWeaponFluxCostScalePct,
        botCount = if (customBotsEnabled) customBotCount else 0,
        botSkillLevel = customBotSkillLevel,
        scoreCap = customScoreCap,
      )
    generatedRoomCode = generateSixCharRoomCode(System.currentTimeMillis() + 7919L)
    deployOrStageNewCustomConfig(cfg, gateDeployShipId, params)
  }

  fun joinCustomByRoomCode(
    rawCode: String,
    gateDeployShipId: Int,
    params: NexusAiConsoleParams,
  ) {
    val cleanCode = rawCode.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(8)
    if (cleanCode.length < 4) {
      roomCodeBanner = "ENTER A VALID 6-CHARACTER JOIN CODE."
      return
    }
    if (cleanCode !in unlockedPrivateCodes) unlockedPrivateCodes.add(cleanCode)
    val combinedKnown =
      buildList {
        addAll(params.publicCustomGames)
        addAll(params.engine?.activeCustomGames.orEmpty())
      }
    val matching =
      combinedKnown.firstOrNull { candidate ->
        extractCustomRoomCode(candidate).equals(cleanCode, ignoreCase = true) ||
          candidate.instanceId.equals("priv_$cleanCode", ignoreCase = true) ||
          candidate.instanceId.equals("pub_$cleanCode", ignoreCase = true)
      }
    if (matching != null) {
      params.engine?.let { eng ->
        if (eng.activeCustomGames.none { it.instanceId.equals(matching.instanceId, ignoreCase = true) }) {
          eng.activeCustomGames.add(0, matching)
        }
      }
      roomCodeBanner = "JOINING ROOM [$cleanCode] // ${matching.title}"
      deployOrStageExistingCustom(matching.instanceId, gateDeployShipId, params)
      return
    }
    if (params.onLookupCustomRoomByCode != null) {
      roomCodeBanner = "SEARCHING SECTOR FOR JOIN CODE [$cleanCode]..."
      params.onLookupCustomRoomByCode.invoke(cleanCode) { cloudMatch, statusMsg ->
        if (cloudMatch != null) {
          val resolvedCode = extractCustomRoomCode(cloudMatch)
          if (resolvedCode !in unlockedPrivateCodes) unlockedPrivateCodes.add(resolvedCode)
          params.engine?.let { eng ->
            val existingIdx =
              eng.activeCustomGames.indexOfFirst {
                it.instanceId.equals(cloudMatch.instanceId, ignoreCase = true)
              }
            if (existingIdx >= 0) {
              eng.activeCustomGames[existingIdx] = cloudMatch
            } else {
              eng.activeCustomGames.add(0, cloudMatch)
            }
          }
          roomCodeBanner = "JOINING ROOM [$resolvedCode] // ${cloudMatch.title}"
          deployOrStageExistingCustom(cloudMatch.instanceId, gateDeployShipId, params)
        } else {
          roomCodeBanner = statusMsg.ifBlank { "NO ACTIVE CUSTOM GAME FOUND FOR CODE [$cleanCode]." }
        }
      }
    } else {
      val created =
        CustomGameConfig(
          instanceId = "priv_$cleanCode",
          roomCode = cleanCode,
          privateRoom = true,
          hostUid = params.currentUserId,
          title = "PRIVATE RIFT [$cleanCode]",
          hostCallsign = params.callsign,
          baseMode = customBaseMode,
          teamSizeBracket = customTeamBracket,
          matchDurationMinutes = customResetMinutes,
          allowArmadasInFfa = customAllowArmadasInFfa,
          botsEnabled = customBotsEnabled,
          bulletSizeMult = customBulletSizeMult,
          damageMult = customDamageMult,
          speedMult = customSpeedMult,
          healthMult = 1.0f,
          rechargeMult = customRechargeMult,
          crateSpawnMult = customCrateSpawnMult,
          damageTakenScalePct = customDamageTakenScalePct,
          weaponFluxCostScalePct = customWeaponFluxCostScalePct,
          botCount = if (customBotsEnabled) customBotCount else 0,
          botSkillLevel = customBotSkillLevel,
          scoreCap = customScoreCap,
        )
      roomCodeBanner = "ENTERING PRIVATE RIFT [$cleanCode]"
      deployOrStageNewCustomConfig(created, gateDeployShipId, params)
    }
  }
}

@Composable
private fun NexusConsoleSideEffects(
  params: NexusAiConsoleParams,
  uiState: NexusConsoleUiState,
  listState: LazyListState,
  liveTrafficShipIds: IntArray,
) {
  LaunchedEffect(params.engine?.currentCustomGame?.instanceId) {
    params.engine?.currentCustomGame?.let { activeCfg ->
      uiState.customDamageTakenScalePct = snapCustomFivePercentScale(activeCfg.damageTakenScalePct)
      uiState.customWeaponFluxCostScalePct = snapCustomFivePercentScale(activeCfg.weaponFluxCostScalePct)
      uiState.customBotCount = activeCfg.botCount.coerceIn(0, 19)
      uiState.customBotSkillLevel = activeCfg.botSkillLevel.coerceIn(0, 3)
      uiState.customScoreCap = activeCfg.scoreCap.coerceIn(5, 500)
    }
  }

  LaunchedEffect(params.requestedSideBayNonce, params.requestedSideBayKey) {
    if (params.requestedSideBayNonce > 0) {
      val parsedMode = parseSideBayModeKey(params.requestedSideBayKey)
      uiState.sideBayMode = parsedMode
      uiState.overwatchPrompt =
        if (parsedMode == RiftHubSideBayMode.CONDUIT_BAY) {
          OverwatchCircularPrompt.ResonanceLeaderboard
        } else {
          OverwatchCircularPrompt.None
        }
    }
  }

  // Keep any persisted Charged ship locked across all game modes on mount / user switch (never auto-launching)
  LaunchedEffect(uiState.chargedShipId, params.currentUserId) {
    if (uiState.chargedShipId in 1..10 && params.activeShipId.coerceIn(1, 10) != uiState.chargedShipId) {
      uiState.localPrefs.setPreferredShipId(uiState.chargedShipId, params.currentUserId.ifBlank { null })
      params.onOpenHangarForShip(uiState.chargedShipId)
    }
  }

  // Reset Overwatch circular prompt when leaving ORBITAL_HUB
  LaunchedEffect(params.activeNode) {
    if (params.activeNode != NexusCoreNode.ORBITAL_HUB) {
      uiState.overwatchPrompt = OverwatchCircularPrompt.None
    }
  }

  // Hardware/System Back cleanly dismisses HTML spreadsheet first, circular Overwatch prompt second, then dissolves side-bay back to Rift Hub
  BackHandler(
    enabled =
      uiState.showHubSurvivalSpreadsheetModal ||
        (params.activeNode == NexusCoreNode.ORBITAL_HUB &&
          (uiState.overwatchPrompt != OverwatchCircularPrompt.None ||
            uiState.sideBayMode != RiftHubSideBayMode.HUB_MAIN))
  ) {
    when {
      uiState.showHubSurvivalSpreadsheetModal -> uiState.showHubSurvivalSpreadsheetModal = false
      uiState.overwatchPrompt != OverwatchCircularPrompt.None ->
        uiState.overwatchPrompt = OverwatchCircularPrompt.None
      else -> uiState.sideBayMode = RiftHubSideBayMode.HUB_MAIN
    }
  }

  val lastMsgTextLen = params.messages.lastOrNull()?.text?.length ?: 0
  LaunchedEffect(params.messages.size, lastMsgTextLen, params.streamState, uiState.selectedChannelKey) {
    if (
      uiState.selectedChannelKey.equals("#rift-ai", ignoreCase = true) ||
        uiState.selectedChannelKey.equals("#nexus-ai", ignoreCase = true)
    ) {
      val totalItems = listState.layoutInfo.totalItemsCount
      if (totalItems > 0) listState.animateScrollToItem(totalItems - 1)
    }
  }

  LaunchedEffect(params.activeNode, uiState.focusedOrbitalIndex, uiState.glViewRef, liveTrafficShipIds) {
    val view = uiState.glViewRef ?: return@LaunchedEffect
    view.updateOnlinePilotShips(liveTrafficShipIds)
    view.dimFactor = 0.44f
    view.focusedTearIndex = -1
  }
}

private fun handleNexusOrbitalKeyEvent(
  native: KeyEvent,
  params: NexusAiConsoleParams,
  uiState: NexusConsoleUiState,
  @Suppress("UNUSED_PARAMETER") activeOverwatchInstance: OverwatchRiftInstance,
): Boolean {
  if (params.activeNode != NexusCoreNode.ORBITAL_HUB) return false
  if (native.action != KeyEvent.ACTION_DOWN || native.repeatCount != 0) return false
  val totalTargets = 5
  return when (native.keyCode) {
    KeyEvent.KEYCODE_DPAD_RIGHT,
    KeyEvent.KEYCODE_DPAD_DOWN -> {
      uiState.focusedOrbitalIndex = (uiState.focusedOrbitalIndex + 1) % totalTargets
      true
    }
    KeyEvent.KEYCODE_DPAD_LEFT,
    KeyEvent.KEYCODE_DPAD_UP -> {
      uiState.focusedOrbitalIndex =
        if (uiState.focusedOrbitalIndex <= 0) totalTargets - 1 else uiState.focusedOrbitalIndex - 1
      true
    }
    KeyEvent.KEYCODE_BUTTON_A,
    KeyEvent.KEYCODE_DPAD_CENTER,
    KeyEvent.KEYCODE_ENTER -> {
      when (uiState.focusedOrbitalIndex.coerceIn(0, 4)) {
        0 -> {
          uiState.overwatchPrompt = OverwatchCircularPrompt.None
          uiState.sideBayMode =
            if (uiState.sideBayMode == RiftHubSideBayMode.OVERWATCH_INSPECT_BAY) {
              RiftHubSideBayMode.HUB_MAIN
            } else {
              RiftHubSideBayMode.OVERWATCH_INSPECT_BAY
            }
        }
        1 -> {
          uiState.overwatchPrompt = OverwatchCircularPrompt.None
          uiState.sideBayMode = RiftHubSideBayMode.HANGAR_BAY
        }
        2 -> {
          uiState.sideBayMode = RiftHubSideBayMode.CONDUIT_BAY
          uiState.overwatchPrompt = OverwatchCircularPrompt.ResonanceLeaderboard
        }
        3 -> params.onSelectNode(NexusCoreNode.SUBSPACE_COMMS)
        else -> {
          uiState.overwatchPrompt = OverwatchCircularPrompt.None
          uiState.sideBayMode = RiftHubSideBayMode.GAME_MODES_BAY
        }
      }
      true
    }
    else -> false
  }
}

@Composable
private fun NexusAiConsoleRootContent(params: NexusAiConsoleParams) {
  val context = LocalContext.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val listState = rememberLazyListState()
  val localPrefs = remember(context) { LocalPilotPrefs(context) }
  val chargedPrefs =
    remember(context) {
      context.getSharedPreferences("rift_hub_charged_ship_prefs", Context.MODE_PRIVATE)
    }
  val chargedPrefsKey =
    remember(params.currentUserId) {
      "charged_ship_${params.currentUserId.trim().ifBlank { "local" }}"
    }
  val uiState =
    remember(chargedPrefsKey) {
      NexusConsoleUiState(
        context = context,
        localPrefs = localPrefs,
        chargedPrefs = chargedPrefs,
        initialChargedPrefsKey = chargedPrefsKey,
        initialTeamSizeBracket = params.activeTeamSizeBracket,
        initialCustomGame = params.engine?.currentCustomGame,
        initialSideBayKey = params.requestedSideBayKey,
      )
    }

  val liveTrafficShipIds =
    remember(params.activeShipId, params.onlineHumanPilots, params.currentUserId) {
      val ids = ArrayList<Int>(params.onlineHumanPilots.size + 1)
      ids.add(params.activeShipId.coerceIn(1, 10))
      for (p in params.onlineHumanPilots) {
        val pUid = p.userId.ifBlank { p.id }
        if (pUid != params.currentUserId) {
          ids.add(p.shipId.toInt().coerceIn(1, 10))
        }
      }
      ids.toIntArray()
    }
  val isLocalArchitect =
    remember(params.currentUserId, params.callsign) {
      RiftCommunityRoles.isDeveloperArchitect(params.currentUserId, params.callsign)
    }

  val resolvedOverwatchInstances =
    remember(
      params.overwatchInstances,
      params.callsign,
      params.engine?.currentCustomGame,
      params.engine?.hasJoinedMatch,
    ) {
      val allowedModes =
        setOf(
          RankedGameMode.SECTOR_CONVERGENCE,
          RankedGameMode.FLUX_CORE,
          RankedGameMode.FRACTURE,
          RankedGameMode.RIFT_IGNITION,
        )
      val filtered =
        params.overwatchInstances.filter { inst ->
          val cfg = inst.customConfig
          if (cfg == null) {
            inst.rankedMode in allowedModes
          } else {
            val isOwnCustom =
              cfg.hostCallsign.equals(params.callsign, ignoreCase = true) ||
                (params.engine?.hasJoinedMatch == true &&
                  params.engine.currentCustomGame?.instanceId?.equals(cfg.instanceId, ignoreCase = true) == true)
            isOwnCustom && cfg.baseMode in allowedModes
          }
        }
      val publicHourResetSec =
        (3600 - ((System.currentTimeMillis() / 1000L) % 3600L).toInt()).coerceIn(1, 3600)
      val fracturePilotCount =
        params.engine?.getHumanPilotCountForSectorKey("FRACTURE", RankedGameMode.FRACTURE) ?: 0
      val defaultFractureInstance =
        OverwatchRiftInstance(
          key = "FRACTURE",
          modeTitle = "FRACTURE",
          riftLabel = "",
          rankedMode = RankedGameMode.FRACTURE,
          customConfig = null,
          pilotCount = fracturePilotCount,
          combinedResonance = 980,
          seedSalt = 303,
          avgResonance = 164,
          remainingSeconds = publicHourResetSec,
        )
      val ignitionPilotCount =
        params.engine?.getHumanPilotCountForSectorKey("RIFT_IGNITION", RankedGameMode.RIFT_IGNITION) ?: 0
      val defaultIgnitionInstance =
        OverwatchRiftInstance(
          key = "RIFT_IGNITION",
          modeTitle = "RIFT IGNITION",
          riftLabel = "",
          rankedMode = RankedGameMode.RIFT_IGNITION,
          customConfig = null,
          pilotCount = ignitionPilotCount,
          combinedResonance = 960,
          seedSalt = 404,
          avgResonance = 160,
          remainingSeconds = publicHourResetSec,
        )
      if (filtered.isEmpty()) {
        listOf(
          OverwatchRiftInstance(
            key = "SECTOR_CONVERGENCE",
            modeTitle = "SECTOR CONVERGENCE",
            riftLabel = "",
            rankedMode = RankedGameMode.SECTOR_CONVERGENCE,
            customConfig = null,
            pilotCount = 0,
            combinedResonance = 1040,
            seedSalt = 101,
            avgResonance = 175,
            remainingSeconds = publicHourResetSec,
          ),
          OverwatchRiftInstance(
            key = "FLUX_CORE",
            modeTitle = "FLUX CORE",
            riftLabel = "",
            rankedMode = RankedGameMode.FLUX_CORE,
            customConfig = null,
            pilotCount = 0,
            combinedResonance = 920,
            seedSalt = 202,
            avgResonance = 154,
            remainingSeconds = publicHourResetSec,
          ),
          defaultFractureInstance,
          defaultIgnitionInstance,
        )
      } else {
        val withFracture =
          if (filtered.none { it.customConfig == null && it.rankedMode == RankedGameMode.FRACTURE }) {
            filtered + defaultFractureInstance
          } else {
            filtered
          }
        if (withFracture.none { it.customConfig == null && it.rankedMode == RankedGameMode.RIFT_IGNITION }) {
          withFracture + defaultIgnitionInstance
        } else {
          withFracture
        }
      }
    }
  var localOverwatchKeyOverride by remember { mutableStateOf<String?>(null) }
  LaunchedEffect(params.selectedOverwatchKey) {
    if (params.selectedOverwatchKey.isNotBlank() &&
      params.overwatchInstances.any { it.key.equals(params.selectedOverwatchKey, ignoreCase = true) }
    ) {
      localOverwatchKeyOverride = null
    }
  }
  val effectiveSelectedOverwatchKey = localOverwatchKeyOverride ?: params.selectedOverwatchKey
  var sectorTransitionLabel by remember { mutableStateOf<String?>(null) }
  var sectorTransitionTipIndex by remember { mutableIntStateOf(0) }
  val sectorTransitionProgress = remember { Animatable(1f) }
  LaunchedEffect(sectorTransitionLabel, sectorTransitionTipIndex) {
    if (sectorTransitionLabel != null && !isHeadlessGlEnvironment()) {
      sectorTransitionProgress.snapTo(0.12f)
      sectorTransitionProgress.animateTo(
        targetValue = 1.0f,
        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
      )
      sectorTransitionLabel = null
    } else {
      sectorTransitionLabel = null
    }
  }

  val handleSelectOverwatchKey: (String) -> Unit = { nextKey ->
    val normNext = nextKey.trim()
    if (!normNext.equals(effectiveSelectedOverwatchKey, ignoreCase = true) && !isHeadlessGlEnvironment()) {
      val matchedLabel =
        resolvedOverwatchInstances
          .firstOrNull { it.key.equals(normNext, ignoreCase = true) }
          ?.modeTitle
          ?: normNext.replace('_', ' ').uppercase(Locale.US)
      sectorTransitionTipIndex += 1
      sectorTransitionLabel = matchedLabel
    }
    if (normNext.equals("FRACTURE", ignoreCase = true) ||
      normNext.equals("RIFT_IGNITION", ignoreCase = true) ||
      params.overwatchInstances.none { it.key.equals(normNext, ignoreCase = true) }
    ) {
      localOverwatchKeyOverride = normNext
    } else {
      localOverwatchKeyOverride = null
    }
    params.onSelectOverwatchKey(normNext)
  }
  val activeOverwatchInstance =
    remember(resolvedOverwatchInstances, effectiveSelectedOverwatchKey, params.favoriteOverwatchKey) {
      resolvedOverwatchInstances.firstOrNull { it.key.equals(effectiveSelectedOverwatchKey, ignoreCase = true) }
        ?: params.favoriteOverwatchKey
          .takeIf { it.isNotBlank() }
          ?.let { fav -> resolvedOverwatchInstances.firstOrNull { it.key.equals(fav, ignoreCase = true) } }
        ?: resolvedOverwatchInstances.maxByOrNull { it.combinedResonance }
        ?: resolvedOverwatchInstances.first()
    }
  LaunchedEffect(activeOverwatchInstance.key, params.activeNode, params.engine?.hasJoinedMatch) {
    val eng = params.engine
    if (params.activeNode == NexusCoreNode.ORBITAL_HUB && eng != null && !eng.hasJoinedMatch) {
      if (activeOverwatchInstance.rankedMode == RankedGameMode.FRACTURE ||
        eng.activeRankedMode == RankedGameMode.FRACTURE ||
        activeOverwatchInstance.rankedMode == RankedGameMode.RIFT_IGNITION ||
        eng.activeRankedMode == RankedGameMode.RIFT_IGNITION
      ) {
        eng.configureHubOverwatchInstance(
          instanceKey = activeOverwatchInstance.key,
          rankedMode = activeOverwatchInstance.rankedMode,
          customConfig = activeOverwatchInstance.customConfig,
          seedSalt = activeOverwatchInstance.seedSalt,
        )
      }
    }
  }

  NexusConsoleSideEffects(
    params = params,
    uiState = uiState,
    listState = listState,
    liveTrafficShipIds = liveTrafficShipIds,
  )

  if (params.activeNode != NexusCoreNode.ORBITAL_HUB) {
    uiState.lastCardNodeForSlide = params.activeNode
  }
  val enterDirectionSign = if (isLeftSideHubCard(uiState.lastCardNodeForSlide)) -1f else 1f
  val terminalScale by
    animateFloatAsState(
      targetValue = if (params.activeNode == NexusCoreNode.ORBITAL_HUB) 0.95f else 1.0f,
      animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
      label = "terminal_emerge_scale",
    )
  val terminalAlpha by
    animateFloatAsState(
      targetValue = if (params.activeNode == NexusCoreNode.ORBITAL_HUB) 0.0f else 1.0f,
      animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing),
      label = "terminal_emerge_alpha",
    )
  val terminalSlideFraction by
    animateFloatAsState(
      targetValue = if (params.activeNode == NexusCoreNode.ORBITAL_HUB) 0.08f * enterDirectionSign else 0.0f,
      animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
      label = "terminal_slide_fraction",
    )
  val hubStageAlpha by
    animateFloatAsState(
      targetValue = if (params.activeNode == NexusCoreNode.ORBITAL_HUB) 1.0f else 0.0f,
      animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing),
      label = "hub_stage_alpha",
    )

  val gateDeployShipId = uiState.resolveGateDeployShipId(params)
  val tapScope = androidx.compose.runtime.rememberCoroutineScope()
  val latestParams by androidx.compose.runtime.rememberUpdatedState(params)
  val currentUiStateSignature: () -> String = {
    val pNow = latestParams
    "${pNow.activeNode.name}|${uiState.sideBayMode.name}|${uiState.overwatchPrompt::class.simpleName}|${uiState.selectedChannelKey}|${pNow.activeShipId}|${uiState.chargedShipId}|${uiState.showWarpOffConfirmModal}|${uiState.showHubSurvivalSpreadsheetModal}"
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val w = size.width.toFloat().coerceAtLeast(1f)
            val h = size.height.toFloat().coerceAtLeast(1f)
            val xNorm = (down.position.x / w).coerceIn(0f, 1f)
            val yNorm = (down.position.y / h).coerceIn(0f, 1f)
            val pNow = latestParams
            val activeViewLabel =
              if (pNow.activeNode == NexusCoreNode.ORBITAL_HUB) {
                uiState.sideBayMode.name
              } else {
                "${pNow.activeNode.name}:${uiState.selectedChannelKey.take(20)}"
              }
            val controlTag =
              if (pNow.activeNode == NexusCoreNode.ORBITAL_HUB) {
                resolveHubTapControlTag(xNorm, yNorm, uiState.sideBayMode, uiState.overwatchPrompt)
              } else {
                val band =
                  when {
                    yNorm < 0.16f -> "TOP"
                    yNorm > 0.84f -> "BOTTOM"
                    else -> "BODY"
                  }
                "DECK_${pNow.activeNode.name}_$band"
              }
            val beforeSig = currentUiStateSignature()
            tapScope.launch {
              delay(220L)
              val stateChanged = currentUiStateSignature() != beforeSig
              uiState.localPrefs.recordHubTapWithOutcome(
                tapXNorm = xNorm,
                tapYNorm = yNorm,
                activeHubView = activeViewLabel,
                targetControlTag = controlTag,
                stateChanged = stateChanged,
              )
            }
          }
        }
        .onGloballyPositioned { coords ->
          uiState.modalRootOrigin = coords.positionInRoot()
        }
        .drawBehind {
          when {
            params.isCalibrationPeekActive -> drawRect(Color(0x1802050B))
            params.activeNode == NexusCoreNode.ORBITAL_HUB -> {
              drawNexusOrbitalChassisBackdrop(
                hubApertureRootBounds = uiState.hubApertureRootBounds,
                modalRootOrigin = uiState.modalRootOrigin,
              )
            }
            else -> drawRect(Color(0xFF02050B))
          }
        }
        .onPreviewKeyEvent { keyEvent ->
          handleNexusOrbitalKeyEvent(
            native = keyEvent.nativeKeyEvent,
            params = params,
            uiState = uiState,
            activeOverwatchInstance = activeOverwatchInstance,
          )
        }
        .testTag("nexus_ai_console_modal"),
    contentAlignment = Alignment.Center,
  ) {
    if (
      params.activeNode != NexusCoreNode.ORBITAL_HUB &&
        !params.isCalibrationPeekActive &&
        !isHeadlessGlEnvironment()
    ) {
      AndroidView(
        factory = { ctx ->
          NexusSpaceGlView(ctx).apply {
            isSplashMode = false
            dimFactor = 0.44f
            focusedTearIndex = -1
            updateOnlinePilotShips(liveTrafficShipIds)
            updateStationHologramTelemetry(params.totalOnlinePilots, params.unreadCommsCount)
            uiState.glViewRef = this
          }
        },
        update = { view ->
          uiState.glViewRef = view
          view.isSplashMode = false
          view.dimFactor = 0.44f
          view.updateOnlinePilotShips(liveTrafficShipIds)
          view.updateStationHologramTelemetry(params.totalOnlinePilots, params.unreadCommsCount)
        },
        modifier = Modifier.fillMaxSize().zIndex(0f),
      )
    }

    val isHubMainFullBleed =
      params.activeNode == NexusCoreNode.ORBITAL_HUB &&
        uiState.sideBayMode == RiftHubSideBayMode.HUB_MAIN
    val perimeterFrameState = rememberHubValidatedPerimeterFrameState()
    val showIntegratedPerimeterFrame =
      perimeterFrameState.shouldShowFrame(params.activeNode)
    remember(uiState.context) {
      HubDynamicHudAccentPolicy.ensureLoaded(uiState.context)
      true
    }
    val rootDynamicShipId = gateDeployShipId.coerceIn(1, 10)
    val rootDynamicTrimId =
      remember(rootDynamicShipId, params.currentUserId, HubDynamicHudAccentPolicy.paletteRevision) {
        uiState.localPrefs
          .getEquippedShipCosmeticId("HULL_TRIM", rootDynamicShipId, params.currentUserId.ifBlank { null })
          .coerceIn(0, 5)
      }
    val rootHubAccentPalette =
      remember(
        rootDynamicShipId,
        rootDynamicTrimId,
        HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled,
        RiftCodex.customShip9Spec.accentColorHex,
      ) {
        HubDynamicHudAccentPolicy.resolveHubAccentPalette(
          shipId = rootDynamicShipId,
          trimStyleId = rootDynamicTrimId,
          dynamicEnabled = HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled,
        )
      }

    if (showIntegratedPerimeterFrame) {
      // FULL-BLEED INTEGRATED OVERWATCH PERIMETER FRAME: Single root-validated state rendered edge-to-edge across all 4 edges
      // on Rift Hub and all non-Comms Hub sub-screens (SUBSPACE COMMS suppresses the Overwatch ring for full-width reading and chat space).
      // Drawn directly at full opacity without an extra offscreen graphicsLayer or hubStageAlpha fade-to-0f gate so all 4 edges remain
      // immediately visible above the space backdrop and cleanly below interactive controls (zIndex 0.5f < 1f).
      HubFullPerimeterCockpitFrameOverlay(
        perimeterFrameState = perimeterFrameState,
        accentPalette = rootHubAccentPalette,
        chargedShipId = rootDynamicShipId,
        modifier =
          Modifier.fillMaxSize()
            .zIndex(0.5f),
      )
    }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .zIndex(1f)
          .then(
            if (isHubMainFullBleed) {
              // Keep HUB_MAIN aligned 1:1 with the full-bleed 1344x756 HUD Border bay midpoints (no asymmetric cutout drift on 5 bottom bays or centered RIFT HUB)
              Modifier
            } else {
              Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
            }
          )
          .imePadding(),
      contentAlignment = Alignment.Center,
    ) {
      when {
        params.activeNode == NexusCoreNode.ORBITAL_HUB -> {
          NexusOrbitalHubStageHost(
            params = params,
            uiState = uiState,
            chargedPrefsKey = chargedPrefsKey,
            gateDeployShipId = gateDeployShipId,
            resolvedOverwatchInstances = resolvedOverwatchInstances,
            activeOverwatchInstance = activeOverwatchInstance,
            onSelectOverwatchKey = handleSelectOverwatchKey,
            hubStageAlpha = hubStageAlpha,
            perimeterFrameState = perimeterFrameState,
          )
        }
        else -> {
          NexusGlassTerminalDeckHost(
            params = params,
            uiState = uiState,
            gateDeployShipId = gateDeployShipId,
            isLocalArchitect = isLocalArchitect,
            listState = listState,
            keyboardController = keyboardController,
            terminalScale = terminalScale,
            terminalAlpha = terminalAlpha,
            terminalSlideFraction = terminalSlideFraction,
            perimeterFrameState = perimeterFrameState,
          )
        }
      }

      if (uiState.showWarpOffConfirmModal) {
        NexusWarpOffConfirmationModal(
          onStayInRift = { uiState.showWarpOffConfirmModal = false },
          onConfirmWarpOff = {
            uiState.showWarpOffConfirmModal = false
            params.onLeaveMatch()
          },
        )
      }
      if (uiState.showSwitchAccountConfirmModal) {
        NexusSwitchAccountConfirmationModal(
          onCancel = { uiState.showSwitchAccountConfirmModal = false },
          onConfirmSwitchAccount = {
            uiState.showSwitchAccountConfirmModal = false
            params.onSwitchAccount()
          },
        )
      }
      if (uiState.showHubSurvivalSpreadsheetModal) {
        RiftTelemetryWebSheetModal(
          callsign = params.callsign,
          liveResonance = params.resolvedLiveResonance,
          uidOrNull = params.currentUserId.ifBlank { null },
          localPrefs = localPrefs,
          onClose = { uiState.showHubSurvivalSpreadsheetModal = false },
        )
      }
      val activeTransitionSector = sectorTransitionLabel
      if (activeTransitionSector != null && sectorTransitionProgress.value < 0.995f) {
        RiftSectorTransitionTipOverlay(
          sectorLabel = activeTransitionSector,
          progress = sectorTransitionProgress.value,
          tacticalTip = selectRiftTacticalTip(sectorTransitionTipIndex),
          modifier =
            Modifier.align(Alignment.BottomCenter)
              .padding(horizontal = 18.dp, vertical = 12.dp)
              .zIndex(8f),
        )
      }
    }
  }
}

private fun resolveHubTapControlTag(
  xNorm: Float,
  yNorm: Float,
  sideBayMode: RiftHubSideBayMode,
  overwatchPrompt: OverwatchCircularPrompt,
): String {
  return when {
    xNorm < 0.30f ->
      when {
        yNorm < 0.16f -> "TOP_LEFT_RETURN_OR_DOSSIER"
        yNorm > 0.84f -> "BOTTOM_LEFT_RESONANCE_SHARDS"
        yNorm < 0.50f -> "LEFT_SHELF_UPPER_${sideBayMode.name}"
        else -> "LEFT_SHELF_LOWER_${sideBayMode.name}"
      }
    xNorm > 0.70f ->
      when {
        yNorm < 0.16f -> "TOP_RIGHT_TUTORIAL_OR_HELM"
        yNorm > 0.84f -> "BOTTOM_RIGHT_SYNDICATE_SQUADRON"
        yNorm < 0.50f -> "RIGHT_SHELF_UPPER_${sideBayMode.name}"
        else -> "RIGHT_SHELF_LOWER_${sideBayMode.name}"
      }
    else ->
      when {
        yNorm < 0.18f && xNorm < 0.50f -> "OVERWATCH_SECTOR_SWITCH"
        yNorm < 0.18f && xNorm >= 0.50f -> "TOP_RIGHT_RIFT_IN_TRIGGER"
        yNorm > 0.82f -> "OVERWATCH_BOTTOM_ACTION_BAR"
        overwatchPrompt !is OverwatchCircularPrompt.None ->
          "OVERWATCH_PROMPT_${overwatchPrompt::class.simpleName ?: "ACTIVE"}"
        else -> "OVERWATCH_WORKBENCH_CENTER"
      }
  }
}

@Composable
private fun NexusOrbitalHubStageHost(
  params: NexusAiConsoleParams,
  uiState: NexusConsoleUiState,
  chargedPrefsKey: String,
  gateDeployShipId: Int,
  resolvedOverwatchInstances: List<OverwatchRiftInstance>,
  activeOverwatchInstance: OverwatchRiftInstance,
  onSelectOverwatchKey: (String) -> Unit,
  hubStageAlpha: Float,
  perimeterFrameState: HubValidatedPerimeterFrameState,
) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .graphicsLayer {
          alpha = hubStageAlpha
        }
  ) {
    OrbitalHubSpatialStage(
      callsign = params.callsign,
      syndicateTag = params.cleanSyndicateTag,
      syndicateName = params.syndicateName,
      liveResonance = params.resolvedLiveResonance,
      riftShards = params.riftShards,
      activeShipId = gateDeployShipId,
      bestShipId = params.bestShipId,
      chargedShipId = uiState.chargedShipId,
      onChargeShip = { shipToCharge ->
        uiState.chargeShipAcrossAllModes(shipToCharge, chargedPrefsKey, params)
      },
      activeShipSummary = params.activeShipSummary,
      armadaCount = params.armadaSlots.size.coerceAtLeast(1),
      activeArmadaName = params.activeArmadaName,
      armadaSlots = params.armadaSlots,
      onlineHumanPilots = params.onlineHumanPilots,
      onResolvePilotBestShipId = params.onResolvePilotBestShipId,
      onInviteOnlinePilotToWing = { targetPilot ->
        params.onInviteOnlinePilotToWing(targetPilot)
        uiState.squadronStatusBanner =
          "SQUADRON INVITE SENT TO ${targetPilot.callsign.uppercase(Locale.US)}"
      },
      onAddOnlinePilotFriend = { targetCallsign ->
        params.onAddOnlinePilotFriend(targetCallsign)
        uiState.squadronStatusBanner =
          "FRIEND REQUEST DISPATCHED TO ${targetCallsign.uppercase(Locale.US)}"
      },
      onPostStrikeWingInvite = {
        params.onPostStrikeWingInvite()
        uiState.squadronStatusBanner = "BROADCASTED SQUADRON INVITE TO #SQUADRON-LFG"
      },
      squadronStatusBanner = uiState.squadronStatusBanner,
      onSetSquadronStatusBanner = { uiState.squadronStatusBanner = it },
      lobbyMessages = params.lobbyMessages,
      onInviteSyndicateGuest = params.onInviteSyndicateGuest,
      onSyncSyndicateMetaNow = params.onSyncSyndicateMetaNow,
      onEnterHudDragArenaMode = params.onEnterHudDragArenaMode,
      blockedPilotUids = params.blockedPilotUids,
      onToggleBlockPilot = params.onToggleBlockPilot,
      onReportPilot = params.onReportPilot,
      sideBayMode = uiState.sideBayMode,
      onChangeSideBayMode = { nextBay ->
        uiState.overwatchPrompt = OverwatchCircularPrompt.None
        uiState.sideBayMode = nextBay
      },
      overwatchPrompt = uiState.overwatchPrompt,
      onChangeOverwatchPrompt = { nextPrompt -> uiState.overwatchPrompt = nextPrompt },
      squadronFilter = uiState.squadronFilter,
      onSelectSquadronFilter = { uiState.squadronFilter = it },
      squadronSort = uiState.squadronSort,
      onToggleSquadronSort = {
        uiState.squadronSort =
          if (uiState.squadronSort == SquadronPilotSort.RESONANCE) SquadronPilotSort.ACTIVITY
          else SquadronPilotSort.RESONANCE
      },
      selectedSquadronPilotUid = uiState.selectedSquadronPilotUid,
      onSelectSquadronPilotUid = { uiState.selectedSquadronPilotUid = it },
      activeRankedMode = params.activeRankedMode,
      skirmishBracket = uiState.skirmishBracket,
      onSelectSkirmishBracket = { uiState.skirmishBracket = it.coerceIn(2, 5) },
      riftControlBracket = uiState.riftControlBracket,
      onSelectRiftControlBracket = { uiState.riftControlBracket = it },
      syndicateWarBracket = uiState.syndicateWarBracket,
      onSelectSyndicateWarBracket = { uiState.syndicateWarBracket = it },
      humanPilotCountByMode = params.humanPilotCountByMode,
      canQueueSyndicateWars = params.canQueueSyndicateWars,
      onStageRanked = { mode, bracket ->
        uiState.deployOrStageRankedSelection(mode, bracket, params)
      },
      publicCustomGames = params.publicCustomGames,
      customIsPrivateRoom = uiState.customIsPrivateRoom,
      onTogglePrivateRoom = {
        uiState.customIsPrivateRoom = it
        uiState.generatedRoomCode = generateSixCharRoomCode()
      },
      generatedRoomCode = uiState.generatedRoomCode,
      joinRoomCodeDraft = uiState.joinRoomCodeDraft,
      onJoinRoomCodeDraftChange = { raw ->
        uiState.joinRoomCodeDraft =
          raw.uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(8)
      },
      roomCodeBanner = uiState.roomCodeBanner,
      unlockedPrivateCodes = uiState.unlockedPrivateCodes,
      onJoinByRoomCode = {
        uiState.joinCustomByRoomCode(uiState.joinRoomCodeDraft, gateDeployShipId, params)
      },
      customBaseMode = uiState.customBaseMode,
      customRoomTitleDraft = uiState.customRoomTitleDraft,
      onCustomRoomTitleDraftChange = { uiState.customRoomTitleDraft = it },
      onSelectCustomBaseMode = { uiState.selectCustomBaseMode(it) },
      customTeamBracket = uiState.customTeamBracket,
      onSelectCustomTeamBracket = { uiState.customTeamBracket = it },
      onJoinCustomInstance = { instanceId ->
        val known =
          params.publicCustomGames.firstOrNull {
            it.instanceId.equals(instanceId, ignoreCase = true)
          }
        if (known != null && params.engine != null) {
          if (params.engine.activeCustomGames.none {
              it.instanceId.equals(known.instanceId, ignoreCase = true)
            }
          ) {
            params.engine.activeCustomGames.add(0, known)
          }
        }
        uiState.deployOrStageExistingCustom(instanceId, gateDeployShipId, params)
      },
      onDeleteCustomInstance = params.onDeleteCustomInstance,
      onQuickCreateCustomGame = {
        uiState.launchCustomGameFromDraft(gateDeployShipId, params)
      },
      customDamageTakenScalePct = uiState.customDamageTakenScalePct,
      onSelectCustomDamageTakenScalePct = {
        uiState.updateCustomDamageTakenScale(it, params.engine)
      },
      customWeaponFluxCostScalePct = uiState.customWeaponFluxCostScalePct,
      onSelectCustomWeaponFluxCostScalePct = {
        uiState.updateCustomWeaponFluxCostScale(it, params.engine)
      },
      customBotCount = uiState.customBotCount,
      onSelectCustomBotCount = { count ->
        uiState.customBotCount = count.coerceIn(0, 19)
        uiState.customBotsEnabled = count > 0
      },
      customBotSkillLevel = uiState.customBotSkillLevel,
      onSelectCustomBotSkillLevel = { uiState.customBotSkillLevel = it.coerceIn(0, 3) },
      customResetMinutes = uiState.customResetMinutes,
      onSelectCustomResetMinutes = { uiState.customResetMinutes = it.coerceIn(5, 60) },
      customScoreCap = uiState.customScoreCap,
      onSelectCustomScoreCap = { uiState.customScoreCap = it.coerceIn(10, 200) },
      customBulletSizeMult = uiState.customBulletSizeMult,
      onSelectCustomBulletSizeMult = {
        uiState.customBulletSizeMult = it.coerceIn(0.70f, 1.75f)
      },
      customSpeedMult = uiState.customSpeedMult,
      onSelectCustomSpeedMult = { uiState.customSpeedMult = it },
      customDamageMult = uiState.customDamageMult,
      onSelectCustomDamageMult = { uiState.customDamageMult = it },
      customRechargeMult = uiState.customRechargeMult,
      onSelectCustomRechargeMult = { uiState.customRechargeMult = it },
      customCrateSpawnMult = uiState.customCrateSpawnMult,
      onSelectCustomCrateSpawnMult = { uiState.customCrateSpawnMult = it },
      customAllowArmadasInFfa = uiState.customAllowArmadasInFfa,
      onToggleAllowArmadasInFfa = { uiState.customAllowArmadasInFfa = it },
      onOpenSurvivalSpreadsheet = { uiState.showHubSurvivalSpreadsheetModal = true },
      onOpenShipwrightStudio = {
        uiState.sideBayMode = RiftHubSideBayMode.HELM_CODEX_BAY
        params.onOpenForge()
      },
      onOpenFullSquadronModal = {
        uiState.overwatchPrompt = OverwatchCircularPrompt.None
        uiState.sideBayMode = RiftHubSideBayMode.SQUADRON_BAY
      },
      syndicateWarRecord = params.syndicateWarRecord,
      syndicateDirectory = params.syndicateDirectory,
      syndicateStatusMessage = params.syndicateStatusMessage,
      onJoinOfficialSyndicate = params.onJoinOfficialSyndicate,
      onLeaveCurrentSyndicate = params.onLeaveCurrentSyndicate,
      onCharterCustomSyndicate = params.onCharterCustomSyndicate,
      onClaimDailyDirectiveSlot = { slotIdx -> params.onClaimDailyDirectiveSlot(slotIdx) },
      onRerollDailyDirectiveSlot = { slotIdx -> params.onRerollDailyDirectiveSlot(slotIdx) },
      onClaimDailySweepBonus = { params.onClaimDailySweepBonus() },
      onUnlockOrEquipCosmeticItem = { item ->
        params.onUnlockOrEquipCosmeticItem(item.category, item)
      },
      onUnlockOrEquipShipCosmetic = params.onUnlockOrEquipShipCosmetic,
      onUnlockOrSelectFrameSlotId = { slotId -> params.onUnlockOrSelectFrameSlotId(slotId) },
      activeCustomSlotId = params.activeCustomSlotId,
      activeCustomSlot = params.activeCustomSlot,
      pointBudget = params.pointBudget,
      onSaveCustomSlot = params.onSaveCustomSlot,
      onShareActiveRiftFrameBuild = params.onShareActiveRiftFrameBuild,
      cloudLeaderboardEntries = params.cloudLeaderboardEntries,
      onRenamePilotCallsign = { updated -> params.onRenamePilotCallsign(updated) },
      onResetLocalPilotTelemetry = params.onResetLocalPilotTelemetry,
      helmInitialSubDeck = params.helmInitialSubDeck,
      sfxEnabled = params.sfxEnabled,
      musicEnabled = params.musicEnabled,
      musicBpm = params.musicBpm,
      musicVolume = params.musicVolume,
      sfxVolume = params.sfxVolume,
      cameraZoom = params.cameraZoom,
      playfieldTextScale = params.playfieldTextScale,
      onToggleSfx = { _ -> params.onToggleSfx() },
      onToggleMusic = { _ -> params.onToggleMusic() },
      onChangeMusicBpm = params.onChangeMusicBpm,
      onChangeMusicVolume = params.onChangeMusicVolume,
      onChangeSfxVolume = params.onChangeSfxVolume,
      onChangeCameraZoom = params.onChangeCameraZoom,
      onChangePlayfieldTextScale = params.onChangePlayfieldTextScale,
      onOpenChangelogModal = params.onOpenChangelogModal,
      onOpenAudioSynthForge = {
        uiState.sideBayMode = RiftHubSideBayMode.HELM_CODEX_BAY
        params.onOpenAudioSynthForge()
      },
      updateStatusLabel = params.updateStatusLabel,
      hasUpdateAvailable = params.hasUpdateAvailable,
      onCheckOrApplyUpdate = params.onCheckOrApplyUpdate,
      engine = params.engine,
      currentUserId = params.currentUserId,
      totalOnlinePilots = params.totalOnlinePilots,
      syndicateOnlineCount = params.syndicateOnlineCount,
      strikeWingOnlineCount = params.strikeWingOnlineCount,
      unreadCommsCount = params.unreadCommsCount,
      isNetworkOnline = params.isNetworkOnline,
      isGoogleAuthenticated = params.isGoogleAuthenticated,
      cloudSyncHealth = params.cloudSyncHealth,
      bootToNexusHub = params.bootToNexusHub,
      isInMatch = params.isInMatch,
      isStreaming = params.isStreaming,
      focusedOrbitalIndex = uiState.focusedOrbitalIndex,
      overwatchInstances = resolvedOverwatchInstances,
      activeOverwatchInstance = activeOverwatchInstance,
      favoriteOverwatchKey = params.favoriteOverwatchKey,
      onSelectOverwatchKey = onSelectOverwatchKey,
      onToggleFavoriteOverwatchKey = params.onToggleFavoriteOverwatchKey,
      onQuickZoneIntoOverwatch = { inst ->
        if (uiState.chargedShipId in 1..10) {
          params.onOpenHangarForShip(uiState.chargedShipId)
        }
        params.onQuickZoneIntoOverwatch(inst)
      },
      overwatchZoom = params.overwatchZoom,
      onOverwatchTransformGesture = params.onOverwatchTransformGesture,
      onResetOverwatchCamera = params.onResetOverwatchCamera,
      onApertureRootBoundsChanged = { cx, cy, r ->
        if (
          abs(uiState.hubApertureRootBounds.first - cx) > 0.5f ||
            abs(uiState.hubApertureRootBounds.second - cy) > 0.5f ||
            abs(uiState.hubApertureRootBounds.third - r) > 0.5f
        ) {
          uiState.hubApertureRootBounds = Triple(cx, cy, r)
        }
        params.onUpdateOverwatchViewport(cx, cy, r)
      },
      onToggleBootToNexusHub = params.onToggleBootToNexusHub,
      onLeaveMatch = {
        if (params.isInMatch) {
          uiState.showWarpOffConfirmModal = true
        } else {
          params.onLeaveMatch()
        }
      },
      onEnterPracticeRift = {
        if (uiState.chargedShipId in 1..10) {
          params.onOpenHangarForShip(uiState.chargedShipId)
        }
        params.onEnterPracticeRift()
      },
      onEnterFreePracticeRift = {
        if (uiState.chargedShipId in 1..10) {
          params.onOpenHangarForShip(uiState.chargedShipId)
        }
        params.onEnterFreePracticeRift()
      },
      onOpenHowToPlayTutorial = {
        if (uiState.chargedShipId in 1..10) {
          params.onOpenHangarForShip(uiState.chargedShipId)
        }
        params.onOpenHowToPlayTutorial()
      },
      onCloseModal = params.onCloseModal,
      onClickCallsign = {
        uiState.overwatchPrompt = OverwatchCircularPrompt.None
        uiState.sideBayMode = RiftHubSideBayMode.DOSSIER_BAY
      },
      onClickResonance = {
        uiState.sideBayMode = RiftHubSideBayMode.CONDUIT_BAY
        uiState.overwatchPrompt = OverwatchCircularPrompt.ResonanceLeaderboard
      },
      onClickShards = {
        uiState.overwatchPrompt = OverwatchCircularPrompt.None
        uiState.sideBayMode = RiftHubSideBayMode.SHARD_STORE_BAY
      },
      onClickSyn = {
        uiState.overwatchPrompt = OverwatchCircularPrompt.None
        uiState.sideBayMode = RiftHubSideBayMode.SYNDICATE_BAY
      },
      onClickWing = {
        uiState.overwatchPrompt = OverwatchCircularPrompt.None
        uiState.sideBayMode = RiftHubSideBayMode.SQUADRON_BAY
      },
      onClickOnline = {
        uiState.focusedOrbitalIndex = 3
        params.onSelectNode(NexusCoreNode.SUBSPACE_COMMS)
      },
      onOpenPilotDossier = {
        uiState.focusedOrbitalIndex = 6
        uiState.overwatchPrompt = OverwatchCircularPrompt.None
        uiState.sideBayMode = RiftHubSideBayMode.DOSSIER_BAY
      },
      onSelectNode = { idx, node ->
        uiState.focusedOrbitalIndex = idx
        when (node) {
          NexusCoreNode.HANGAR_DECK -> {
            uiState.overwatchPrompt = OverwatchCircularPrompt.None
            uiState.sideBayMode = RiftHubSideBayMode.HANGAR_BAY
          }
          NexusCoreNode.CONVERGENCE_GATE -> {
            uiState.overwatchPrompt = OverwatchCircularPrompt.None
            uiState.sideBayMode = RiftHubSideBayMode.GAME_MODES_BAY
          }
          NexusCoreNode.RIFT_CONDUIT -> {
            uiState.sideBayMode = RiftHubSideBayMode.CONDUIT_BAY
            uiState.overwatchPrompt = OverwatchCircularPrompt.ResonanceLeaderboard
          }
          NexusCoreNode.SYNDICATE_CITADEL -> {
            uiState.overwatchPrompt = OverwatchCircularPrompt.None
            uiState.sideBayMode =
              if (params.syndicateSubDeck == SyndicateCitadelSubDeck.STRIKE_WING) {
                RiftHubSideBayMode.SQUADRON_BAY
              } else {
                RiftHubSideBayMode.SYNDICATE_BAY
              }
          }
          NexusCoreNode.ARCHIVE_CODEX -> {
            uiState.overwatchPrompt = OverwatchCircularPrompt.None
            uiState.sideBayMode =
              if (params.archiveSubDeck == ArchiveCodexSubDeck.TACTICAL_CODEX) {
                RiftHubSideBayMode.HELM_CODEX_BAY
              } else {
                RiftHubSideBayMode.DOSSIER_BAY
              }
          }
          NexusCoreNode.HELM_SYSTEMS -> {
            uiState.overwatchPrompt = OverwatchCircularPrompt.None
            uiState.sideBayMode = RiftHubSideBayMode.HELM_CODEX_BAY
          }
          else -> params.onSelectNode(node)
        }
      },
      onSwitchAccount = { uiState.showSwitchAccountConfirmModal = true },
      showStartupWelcomePrompt = params.showStartupWelcomePrompt,
      onDismissStartupWelcomePrompt = params.onDismissStartupWelcomePrompt,
      perimeterFrameState = perimeterFrameState,
    )
  }
}

@Composable
private fun NexusGlassTerminalDeckHost(
  params: NexusAiConsoleParams,
  uiState: NexusConsoleUiState,
  gateDeployShipId: Int,
  isLocalArchitect: Boolean,
  listState: LazyListState,
  keyboardController: androidx.compose.ui.platform.SoftwareKeyboardController?,
  terminalScale: Float,
  terminalAlpha: Float,
  terminalSlideFraction: Float,
  perimeterFrameState: HubValidatedPerimeterFrameState,
) {
  NexusGlassTerminalDeckPanel(
    terminalScale = terminalScale,
    terminalAlpha = terminalAlpha,
    terminalSlideFraction = terminalSlideFraction,
    isCalibrationPeekActive = params.isCalibrationPeekActive,
    activeNode = params.activeNode,
    perimeterFrameState = perimeterFrameState,
    syndicateSubDeck = params.syndicateSubDeck,
    onSelectSyndicateSubDeck = params.onSelectSyndicateSubDeck,
    archiveSubDeck = params.archiveSubDeck,
    onSelectArchiveSubDeck = params.onSelectArchiveSubDeck,
    onOpenCodex = params.onOpenCodex,
    armadaSlots = params.armadaSlots,
    selectedChannelKey = uiState.selectedChannelKey,
    onSelectChannel = { uiState.selectedChannelKey = it },
    messages = params.messages,
    isInMatch = params.isInMatch,
    onOpenHangarFromHeader = {
      uiState.overwatchPrompt = OverwatchCircularPrompt.None
      uiState.sideBayMode = RiftHubSideBayMode.HANGAR_BAY
      params.onSelectNode(NexusCoreNode.ORBITAL_HUB)
    },
    onSelectNode = params.onSelectNode,
    onBackToHub = {
      uiState.overwatchPrompt = OverwatchCircularPrompt.None
      uiState.sideBayMode = RiftHubSideBayMode.HUB_MAIN
      params.onSelectNode(NexusCoreNode.ORBITAL_HUB)
    },
    onClearHistory = params.onClearHistory,
    onRequestLeaveMatch = {
      if (params.isInMatch) uiState.showWarpOffConfirmModal = true else params.onLeaveMatch()
    },
    onEnterPracticeRift = params.onEnterPracticeRift,
    onCloseModal = params.onCloseModal,
    activeArmadaName = params.activeArmadaName,
    cleanSyndicateTag = params.cleanSyndicateTag,
    activeRankedMode = params.activeRankedMode,
    engine = params.engine,
    onlineHumanPilots = params.onlineHumanPilots,
    onPostPrivateRoomInvite = params.onPostPrivateRoomInvite,
    streamState = params.streamState,
    isStreaming = params.isStreaming,
    lastFailedQuestion = params.lastFailedQuestion,
    listState = listState,
    inputQuery = uiState.inputQuery,
    onInputQueryChange = { uiState.inputQuery = it },
    onSubmitAiQuery = { uiState.submitNexusAiQuery(params, keyboardController) },
    onSendQuestion = params.onSendQuestion,
    onRetryLastQuestion = params.onRetryLastQuestion,
    callsign = params.callsign,
    syndicateName = params.syndicateName,
    isLocalArchitect = isLocalArchitect,
    canAccessSyndicateServer = params.canAccessSyndicateServer,
    syndicateCustomChannels = params.syndicateCustomChannels,
    syndicateInvitedGuests = params.syndicateInvitedGuests,
    showChannelManager = uiState.showChannelManager,
    onToggleChannelManager = { uiState.showChannelManager = !uiState.showChannelManager },
    newChannelDraft = uiState.newChannelDraft,
    onNewChannelDraftChange = { uiState.newChannelDraft = it },
    onAddSyndicateChannel = {
      if (uiState.newChannelDraft.isNotBlank()) {
        params.onAddSyndicateChannel(uiState.newChannelDraft)
        uiState.newChannelDraft = ""
      }
    },
    onDeleteSyndicateChannel = params.onDeleteSyndicateChannel,
    showGuestManager = uiState.showGuestManager,
    onToggleGuestManager = { uiState.showGuestManager = !uiState.showGuestManager },
    guestCallsignDraft = uiState.guestCallsignDraft,
    onGuestDraftChange = { uiState.guestCallsignDraft = it },
    onInviteGuest = {
      if (uiState.guestCallsignDraft.isNotBlank()) {
        params.onInviteSyndicateGuest(uiState.guestCallsignDraft)
        uiState.guestCallsignDraft = ""
      }
    },
    onRevokeGuest = params.onRevokeSyndicateGuest,
    onOpenSyndicateCitadel = {
      uiState.overwatchPrompt = OverwatchCircularPrompt.None
      uiState.sideBayMode = RiftHubSideBayMode.SYNDICATE_BAY
      params.onSelectNode(NexusCoreNode.ORBITAL_HUB)
    },
    lobbyMessages = params.lobbyMessages,
    localEchoMessages = uiState.localEchoMessages,
    channelChatInput = uiState.channelChatInput,
    onChannelChatInputChange = { uiState.channelChatInput = it },
    onSendToChannel = { key, txt ->
      uiState.postToCloudChannel(key, txt, params)
      uiState.channelChatInput = ""
      keyboardController?.hide()
    },
    onSendVoiceHeartbeat = { voiceKey, payload ->
      params.onSendChannelMessage(voiceKey, payload)
    },
    bugCategory = uiState.bugCategory,
    onSelectBugCategory = { uiState.bugCategory = it },
    bugDescription = uiState.bugDescription,
    onBugDescriptionChange = { uiState.bugDescription = it },
    bugStatusBanner = uiState.bugStatusBanner,
    onSubmitBug = {
      val clean = uiState.bugDescription.trim()
      if (clean.isNotEmpty()) {
        params.onSubmitBugReport(uiState.bugCategory, clean)
        uiState.bugDescription = ""
        uiState.bugStatusBanner =
          "ANOMALY LOGGED TO CLOUD SECTOR TELEMETRY [${uiState.bugCategory}]"
        keyboardController?.hide()
      }
    },
    onShareRiftFrameBuild = params.onShareActiveRiftFrameBuild,
    onLoadSharedBuild = params.onLoadSharedRiftFrameBuild,
    onPostStrikeWingInvite = params.onPostStrikeWingInvite,
    onJoinSharedStrikeWing = params.onJoinSharedStrikeWing,
    onJoinCustomRoomCode = { code ->
      uiState.joinCustomByRoomCode(code, gateDeployShipId, params)
    },
    totalOnlinePilots = params.totalOnlinePilots,
    showOnlineRosterPane = uiState.showOnlineRosterPane,
    onToggleOnlineRosterPane = { uiState.showOnlineRosterPane = !uiState.showOnlineRosterPane },
    onAddOnlinePilotFriend = params.onAddOnlinePilotFriend,
    onInviteOnlinePilotToWing = params.onInviteOnlinePilotToWing,
    blockedPilotUids = params.blockedPilotUids,
    renderModuleForNode = params.renderModuleForNode,
    embeddedModuleContent = params.embeddedModuleContent,
  )
}

private fun DrawScope.drawNexusOrbitalChassisBackdrop(
  hubApertureRootBounds: Triple<Float, Float, Float>,
  modalRootOrigin: Offset,
) {
  val w = size.width
  val h = size.height
  val (acx, acy, ar) = hubApertureRootBounds
  val localCx = if (ar > 8f) acx - modalRootOrigin.x else w * 0.5f
  val localCy = if (ar > 8f) acy - modalRootOrigin.y else h * 0.5f
  val cutR = if (ar > 8f) ar else min(w, h) * 0.34f

  drawContext.canvas.save()
  if (ar > 8f) {
    val maskPath =
      Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(Rect(0f, 0f, w, h))
        addOval(Rect(localCx - cutR, localCy - cutR, localCx + cutR, localCy + cutR))
      }
    drawContext.canvas.clipPath(maskPath)
  }

  // Zero opaque dark backdrop fill and zero visor horizon lines: let the live playfield deep-space
  // starfield, nebulae, crescent moon, and spiral galaxy shine edge-to-edge behind the entire cockpit HUD.
  // Soft corner-only outer canopy vignette (0f alpha across center & wings, <= 0.26f at extreme corners)
  val cornerRadius = maxOf(w, h) * 0.78f
  drawRect(
    brush =
      Brush.radialGradient(
        colorStops =
          arrayOf(
            0.00f to Color.Transparent,
            0.64f to Color.Transparent,
            0.88f to Color(0xFF01040B).copy(alpha = 0.14f),
            1.00f to Color(0xFF01040B).copy(alpha = 0.26f),
          ),
        center = Offset(localCx, localCy),
        radius = cornerRadius,
      ),
    size = size,
  )

  drawContext.canvas.restore()
}

@Composable
private fun NexusGlassTerminalDeckPanel(
  terminalScale: Float,
  terminalAlpha: Float,
  terminalSlideFraction: Float,
  isCalibrationPeekActive: Boolean,
  activeNode: NexusCoreNode,
  perimeterFrameState: HubValidatedPerimeterFrameState,
  syndicateSubDeck: SyndicateCitadelSubDeck,
  onSelectSyndicateSubDeck: (SyndicateCitadelSubDeck) -> Unit,
  archiveSubDeck: ArchiveCodexSubDeck,
  onSelectArchiveSubDeck: (ArchiveCodexSubDeck) -> Unit,
  onOpenCodex: () -> Unit,
  armadaSlots: List<ArmadaMemberSlot>,
  selectedChannelKey: String,
  onSelectChannel: (String) -> Unit,
  messages: List<NexusChatMessage>,
  isInMatch: Boolean,
  onOpenHangarFromHeader: () -> Unit,
  onSelectNode: (NexusCoreNode) -> Unit,
  onBackToHub: () -> Unit,
  onClearHistory: () -> Unit,
  onRequestLeaveMatch: () -> Unit,
  onEnterPracticeRift: () -> Unit,
  onCloseModal: () -> Unit,
  activeArmadaName: String,
  cleanSyndicateTag: String,
  activeRankedMode: RankedGameMode,
  engine: RiftGameEngine?,
  onlineHumanPilots: List<LivePilotState>,
  onPostPrivateRoomInvite: (String, String) -> Unit,
  streamState: NexusStreamState,
  isStreaming: Boolean,
  lastFailedQuestion: String?,
  listState: LazyListState,
  inputQuery: String,
  onInputQueryChange: (String) -> Unit,
  onSubmitAiQuery: () -> Unit,
  onSendQuestion: (String) -> Unit,
  onRetryLastQuestion: () -> Unit,
  callsign: String,
  syndicateName: String,
  isLocalArchitect: Boolean,
  canAccessSyndicateServer: Boolean,
  syndicateCustomChannels: List<String>,
  syndicateInvitedGuests: Set<String>,
  showChannelManager: Boolean,
  onToggleChannelManager: () -> Unit,
  newChannelDraft: String,
  onNewChannelDraftChange: (String) -> Unit,
  onAddSyndicateChannel: () -> Unit,
  onDeleteSyndicateChannel: (String) -> Unit,
  showGuestManager: Boolean,
  onToggleGuestManager: () -> Unit,
  guestCallsignDraft: String,
  onGuestDraftChange: (String) -> Unit,
  onInviteGuest: () -> Unit,
  onRevokeGuest: (String) -> Unit,
  onOpenSyndicateCitadel: () -> Unit,
  lobbyMessages: List<SyndicateChatMessage>,
  localEchoMessages: Map<String, List<SyndicateChatMessage>>,
  channelChatInput: String,
  onChannelChatInputChange: (String) -> Unit,
  onSendToChannel: (String, String) -> Unit,
  onSendVoiceHeartbeat: (String, String) -> Unit,
  bugCategory: String,
  onSelectBugCategory: (String) -> Unit,
  bugDescription: String,
  onBugDescriptionChange: (String) -> Unit,
  bugStatusBanner: String?,
  onSubmitBug: () -> Unit,
  onShareRiftFrameBuild: () -> Unit,
  onLoadSharedBuild: (String) -> Unit,
  onPostStrikeWingInvite: () -> Unit,
  onJoinSharedStrikeWing: (SyndicateChatMessage) -> Unit,
  onJoinCustomRoomCode: (String) -> Unit,
  totalOnlinePilots: Int,
  showOnlineRosterPane: Boolean,
  onToggleOnlineRosterPane: () -> Unit,
  onAddOnlinePilotFriend: (String) -> Unit,
  onInviteOnlinePilotToWing: (LivePilotState) -> Unit,
  blockedPilotUids: Set<String> = emptySet(),
  renderModuleForNode: (@Composable (NexusCoreNode) -> Unit)?,
  embeddedModuleContent: (@Composable () -> Unit)?,
) {
  val hasActiveIntegratedTerminalFrame =
    perimeterFrameState.isIntegratedFrameActive(activeNode)
  val terminalChassisShape =
    CutCornerShape(topStart = 14.dp, topEnd = 8.dp, bottomEnd = 14.dp, bottomStart = 8.dp)
  Surface(
    modifier =
      Modifier.fillMaxSize()
        .then(
          if (hasActiveIntegratedTerminalFrame) {
            Modifier.padding(start = 22.dp, end = 22.dp, top = 54.dp, bottom = 72.dp)
              .testTag("nexus_terminal_integrated_frame_host")
          } else {
            Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
              .testTag("nexus_terminal_legacy_border_host")
          }
        )
        .graphicsLayer {
          scaleX = terminalScale
          scaleY = terminalScale
          alpha = terminalAlpha
          translationX = size.width * terminalSlideFraction
        }
        .then(
          if (hasActiveIntegratedTerminalFrame) {
            Modifier
          } else {
            Modifier.border(
              1.35.dp,
              Brush.linearGradient(
                listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFF1E293B), Color(0xFFFACC15))
              ),
              terminalChassisShape,
            )
          }
        ),
    color = Color.Transparent,
    shape = if (hasActiveIntegratedTerminalFrame) RoundedCornerShape(10.dp) else terminalChassisShape,
    shadowElevation = if (hasActiveIntegratedTerminalFrame) 0.dp else 14.dp,
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(
            when {
              isCalibrationPeekActive ->
                Brush.verticalGradient(listOf(Color(0x48091528), Color(0x3D030711)))
              hasActiveIntegratedTerminalFrame ->
                Brush.verticalGradient(listOf(Color(0xCC091528), Color(0xC6060D1A), Color(0xCE030711)))
              else ->
                Brush.verticalGradient(
                  listOf(Color(0xFA091528), Color(0xF8060D1A), Color(0xFC030711))
                )
            }
          )
          .then(
            if (hasActiveIntegratedTerminalFrame) {
              Modifier
            } else {
              Modifier.drawBehind {
                drawLine(
                  brush =
                    Brush.horizontalGradient(
                      listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color(0xFF00F5D4).copy(alpha = 0.34f),
                        Color.Transparent,
                      )
                    ),
                  start = Offset(16.dp.toPx(), 1.4.dp.toPx()),
                  end = Offset(size.width * 0.62f, 1.4.dp.toPx()),
                  strokeWidth = 1.2.dp.toPx(),
                )
              }
            }
          )
          .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      GlassTerminalTopHeader(
        activeNode = activeNode,
        syndicateSubDeck = syndicateSubDeck,
        onSelectSyndicateSubDeck = onSelectSyndicateSubDeck,
        archiveSubDeck = archiveSubDeck,
        onSelectArchiveSubDeck = onSelectArchiveSubDeck,
        onOpenCodexInHelm = onOpenCodex,
        armadaCount = armadaSlots.size.coerceAtLeast(1),
        showClearAi =
          activeNode == NexusCoreNode.SUBSPACE_COMMS &&
            (selectedChannelKey.equals("#rift-ai", ignoreCase = true) ||
              selectedChannelKey.equals("#nexus-ai", ignoreCase = true)) &&
            messages.isNotEmpty(),
        isInMatch = isInMatch,
        onSelectHubCard = { nextCardNode ->
          when (nextCardNode) {
            NexusCoreNode.HANGAR_DECK -> onOpenHangarFromHeader()
            else -> {
              if (nextCardNode != activeNode) {
                onSelectNode(nextCardNode)
              }
            }
          }
        },
        onBackToHub = onBackToHub,
        onClearAi = onClearHistory,
        onLeaveMatch = onRequestLeaveMatch,
        onEnterPracticeRift = onEnterPracticeRift,
        onCloseToArena = onCloseModal,
      )

      AnimatedContent(
        targetState = activeNode,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        transitionSpec = {
          val fromOrder = riftHubCardTransitionOrder(initialState)
          val toOrder = riftHubCardTransitionOrder(targetState)
          val forward = toOrder >= fromOrder
          (slideInHorizontally(
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
          ) { fullWidth ->
            if (forward) (fullWidth / 5).coerceAtLeast(24) else -(fullWidth / 5).coerceAtLeast(24)
          } + fadeIn(animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)))
            .togetherWith(
              slideOutHorizontally(
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
              ) { fullWidth ->
                if (forward) -(fullWidth / 6).coerceAtLeast(20) else (fullWidth / 6).coerceAtLeast(20)
              } + fadeOut(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing))
            )
            .using(SizeTransform(clip = false))
        },
        label = "rift_hub_card_deck_transition",
      ) { targetCardNode ->
        Box(modifier = Modifier.fillMaxSize()) {
          when (targetCardNode) {
            NexusCoreNode.SUBSPACE_COMMS -> {
              SubspaceCommsDiscordDeck(
                selectedChannelKey = selectedChannelKey,
                onSelectChannel = onSelectChannel,
                messages = messages,
                streamState = streamState,
                isStreaming = isStreaming,
                lastFailedQuestion = lastFailedQuestion,
                listState = listState,
                inputQuery = inputQuery,
                onInputQueryChange = onInputQueryChange,
                onSubmitAiQuery = onSubmitAiQuery,
                onSendStarterQuestion = onSendQuestion,
                onRetryLastQuestion = onRetryLastQuestion,
                callsign = callsign,
                cleanSyndicateTag = cleanSyndicateTag,
                syndicateName = syndicateName,
                isLocalArchitect = isLocalArchitect,
                isInMatch = isInMatch,
                activeRankedModeTitle = activeRankedMode.title,
                activeArmadaName = activeArmadaName,
                armadaSlots = armadaSlots,
                canAccessSyndicateServer = canAccessSyndicateServer,
                syndicateCustomChannels = syndicateCustomChannels,
                syndicateInvitedGuests = syndicateInvitedGuests,
                showChannelManager = showChannelManager,
                onToggleChannelManager = onToggleChannelManager,
                newChannelDraft = newChannelDraft,
                onNewChannelDraftChange = onNewChannelDraftChange,
                onAddSyndicateChannel = onAddSyndicateChannel,
                onDeleteSyndicateChannel = onDeleteSyndicateChannel,
                showGuestManager = showGuestManager,
                onToggleGuestManager = onToggleGuestManager,
                guestCallsignDraft = guestCallsignDraft,
                onGuestDraftChange = onGuestDraftChange,
                onInviteGuest = onInviteGuest,
                onRevokeGuest = onRevokeGuest,
                onOpenSyndicateCitadel = onOpenSyndicateCitadel,
                lobbyMessages = lobbyMessages,
                localEchoMessages = localEchoMessages,
                channelChatInput = channelChatInput,
                onChannelChatInputChange = onChannelChatInputChange,
                onSendToChannel = onSendToChannel,
                onSendVoiceHeartbeat = onSendVoiceHeartbeat,
                bugCategory = bugCategory,
                onSelectBugCategory = onSelectBugCategory,
                bugDescription = bugDescription,
                onBugDescriptionChange = onBugDescriptionChange,
                bugStatusBanner = bugStatusBanner,
                onSubmitBug = onSubmitBug,
                activeCustomRoomCode = engine?.currentCustomGame?.let { extractCustomRoomCode(it) },
                activeCustomModeTitle = engine?.currentCustomGame?.baseMode?.title,
                onShareRiftFrameBuild = onShareRiftFrameBuild,
                onLoadSharedBuild = onLoadSharedBuild,
                onAskAiAboutBuild = { prompt ->
                  onSelectChannel("#rift-ai")
                  onSendQuestion(prompt)
                },
                onPostStrikeWingInvite = onPostStrikeWingInvite,
                onPostPrivateRoomInvite = onPostPrivateRoomInvite,
                onJoinSharedStrikeWing = onJoinSharedStrikeWing,
                onJoinCustomRoomCode = onJoinCustomRoomCode,
                onlineHumanPilots = onlineHumanPilots,
                totalOnlinePilots = totalOnlinePilots,
                showOnlineRosterPane = showOnlineRosterPane,
                onToggleOnlineRosterPane = onToggleOnlineRosterPane,
                onAddOnlinePilotFriend = onAddOnlinePilotFriend,
                onInviteOnlinePilotToWing = onInviteOnlinePilotToWing,
                blockedPilotUids = blockedPilotUids,
              )
            }

            NexusCoreNode.ORBITAL_HUB,
            NexusCoreNode.CONVERGENCE_GATE,
            NexusCoreNode.HANGAR_DECK,
            NexusCoreNode.RIFT_CONDUIT,
            NexusCoreNode.SYNDICATE_CITADEL,
            NexusCoreNode.ARCHIVE_CODEX,
            NexusCoreNode.HELM_SYSTEMS,
            NexusCoreNode.STAR_FORGE -> {
              when {
                renderModuleForNode != null -> {
                  Box(modifier = Modifier.fillMaxSize().testTag("nexus_embedded_module_container")) {
                    renderModuleForNode(targetCardNode)
                  }
                }
                embeddedModuleContent != null -> {
                  Box(modifier = Modifier.fillMaxSize().testTag("nexus_embedded_module_container")) {
                    embeddedModuleContent()
                  }
                }
                else -> {
                  LaunchedEffect(targetCardNode) {
                    onSelectNode(targetCardNode)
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

@Composable
private fun OrbitalHubSpatialStage(
  callsign: String,
  syndicateTag: String,
  syndicateName: String = "UNAFFILIATED",
  liveResonance: Int,
  riftShards: Long,
  activeShipId: Int,
  bestShipId: Int = 1,
  chargedShipId: Int = 0,
  onChargeShip: (Int) -> Unit = {},
  activeShipSummary: String,
  armadaCount: Int,
  activeArmadaName: String,
  armadaSlots: List<ArmadaMemberSlot> = emptyList(),
  onlineHumanPilots: List<LivePilotState> = emptyList(),
  onResolvePilotBestShipId: (uid: String, fallbackShipId: Int) -> Int = { _, fb -> fb },
  onInviteOnlinePilotToWing: (LivePilotState) -> Unit = {},
  onAddOnlinePilotFriend: (String) -> Unit = {},
  onPostStrikeWingInvite: () -> Unit = {},
  squadronStatusBanner: String? = null,
  onSetSquadronStatusBanner: (String) -> Unit = {},
  lobbyMessages: List<SyndicateChatMessage> = emptyList(),
  onInviteSyndicateGuest: (String) -> Unit = {},
  onSyncSyndicateMetaNow: () -> Unit = {},
  onEnterHudDragArenaMode: () -> Unit = {},
  blockedPilotUids: Set<String> = emptySet(),
  onToggleBlockPilot: (String, String) -> Unit = { _, _ -> },
  onReportPilot: (String, String) -> Unit = { _, _ -> },
  sideBayMode: RiftHubSideBayMode = RiftHubSideBayMode.HUB_MAIN,
  onChangeSideBayMode: (RiftHubSideBayMode) -> Unit = {},
  overwatchPrompt: OverwatchCircularPrompt = OverwatchCircularPrompt.None,
  onChangeOverwatchPrompt: (OverwatchCircularPrompt) -> Unit = {},
  squadronFilter: SquadronPilotFilter = SquadronPilotFilter.ALL,
  onSelectSquadronFilter: (SquadronPilotFilter) -> Unit = {},
  squadronSort: SquadronPilotSort = SquadronPilotSort.RESONANCE,
  onToggleSquadronSort: () -> Unit = {},
  selectedSquadronPilotUid: String = "",
  onSelectSquadronPilotUid: (String) -> Unit = {},
  activeRankedMode: RankedGameMode = RankedGameMode.SECTOR_CONVERGENCE,
  skirmishBracket: Int = 3,
  onSelectSkirmishBracket: (Int) -> Unit = {},
  riftControlBracket: Int = 5,
  onSelectRiftControlBracket: (Int) -> Unit = {},
  syndicateWarBracket: Int = 5,
  onSelectSyndicateWarBracket: (Int) -> Unit = {},
  humanPilotCountByMode: (RankedGameMode) -> Int = { 0 },
  canQueueSyndicateWars: Pair<Boolean, String> = Pair(false, "Requires enlisted Syndicate"),
  onStageRanked: (RankedGameMode, Int) -> Unit = { _, _ -> },
  publicCustomGames: List<CustomGameConfig> = emptyList(),
  customIsPrivateRoom: Boolean = false,
  onTogglePrivateRoom: (Boolean) -> Unit = {},
  generatedRoomCode: String = "RFT101",
  joinRoomCodeDraft: String = "",
  onJoinRoomCodeDraftChange: (String) -> Unit = {},
  roomCodeBanner: String? = null,
  unlockedPrivateCodes: List<String> = emptyList(),
  onJoinByRoomCode: () -> Unit = {},
  customRoomTitleDraft: String = "",
  onCustomRoomTitleDraftChange: (String) -> Unit = {},
  customBaseMode: RankedGameMode = RankedGameMode.SECTOR_CONVERGENCE,
  onSelectCustomBaseMode: (RankedGameMode) -> Unit = {},
  customTeamBracket: Int = 5,
  onSelectCustomTeamBracket: (Int) -> Unit = {},
  onJoinCustomInstance: (String) -> Unit = {},
  onDeleteCustomInstance: (String) -> Unit = {},
  onQuickCreateCustomGame: () -> Unit = {},
  customDamageTakenScalePct: Int = 100,
  onSelectCustomDamageTakenScalePct: (Int) -> Unit = {},
  customWeaponFluxCostScalePct: Int = 100,
  onSelectCustomWeaponFluxCostScalePct: (Int) -> Unit = {},
  customBotCount: Int = 12,
  onSelectCustomBotCount: (Int) -> Unit = {},
  customBotSkillLevel: Int = 1,
  onSelectCustomBotSkillLevel: (Int) -> Unit = {},
  customResetMinutes: Int = 10,
  onSelectCustomResetMinutes: (Int) -> Unit = {},
  customScoreCap: Int = 50,
  onSelectCustomScoreCap: (Int) -> Unit = {},
  customBulletSizeMult: Float = 1.0f,
  onSelectCustomBulletSizeMult: (Float) -> Unit = {},
  customSpeedMult: Float = 1.0f,
  onSelectCustomSpeedMult: (Float) -> Unit = {},
  customDamageMult: Float = 1.0f,
  onSelectCustomDamageMult: (Float) -> Unit = {},
  customRechargeMult: Float = 1.0f,
  onSelectCustomRechargeMult: (Float) -> Unit = {},
  customCrateSpawnMult: Float = 1.0f,
  onSelectCustomCrateSpawnMult: (Float) -> Unit = {},
  customAllowArmadasInFfa: Boolean = true,
  onToggleAllowArmadasInFfa: (Boolean) -> Unit = {},
  onOpenSurvivalSpreadsheet: () -> Unit = {},
  onOpenShipwrightStudio: () -> Unit = {},
  onOpenFullSquadronModal: () -> Unit = {},
  @Suppress("UNUSED_PARAMETER") syndicateWarRecord: SyndicateWarRecord,
  syndicateDirectory: List<SyndicateInfo> = emptyList(),
  syndicateStatusMessage: String? = null,
  onJoinOfficialSyndicate: (SyndicateInfo) -> Unit = {},
  onLeaveCurrentSyndicate: () -> Unit = {},
  onCharterCustomSyndicate: (tag: String, name: String, motto: String) -> Unit = { _, _, _ -> },
  onClaimDailyDirectiveSlot: (Int) -> Unit = {},
  onRerollDailyDirectiveSlot: (Int) -> Unit = {},
  onClaimDailySweepBonus: () -> Unit = {},
  onUnlockOrEquipCosmeticItem: (CosmeticCatalogItem) -> Pair<Boolean, String> = { false to "" },
  onUnlockOrEquipShipCosmetic: ((shipId: Int, item: CosmeticCatalogItem) -> Pair<Boolean, String>)? = null,
  onUnlockOrSelectFrameSlotId: (String) -> Pair<Boolean, String> = { false to "" },
  activeCustomSlotId: String = "Frame A",
  activeCustomSlot: CustomShipLoadoutSlot = CustomShipLoadoutSlot(),
  pointBudget: Int = 100,
  onSaveCustomSlot: (CustomShipLoadoutSlot) -> Unit = {},
  onShareActiveRiftFrameBuild: () -> Unit = {},
  cloudLeaderboardEntries: List<LeaderboardEntry> = emptyList(),
  onRenamePilotCallsign: (String) -> Unit = {},
  onResetLocalPilotTelemetry: () -> Unit = {},
  helmInitialSubDeck: Int = 0,
  sfxEnabled: Boolean = true,
  musicEnabled: Boolean = true,
  musicBpm: Int = 128,
  musicVolume: Float = 0.7f,
  sfxVolume: Float = 0.85f,
  cameraZoom: Float = 1.0f,
  playfieldTextScale: Float = 1.0f,
  onToggleSfx: (Boolean) -> Unit = {},
  onToggleMusic: (Boolean) -> Unit = {},
  onChangeMusicBpm: (Int) -> Unit = {},
  onChangeMusicVolume: (Float) -> Unit = {},
  onChangeSfxVolume: (Float) -> Unit = {},
  onChangeCameraZoom: (Float) -> Unit = {},
  onChangePlayfieldTextScale: (Float) -> Unit = {},
  onOpenChangelogModal: () -> Unit = {},
  onOpenAudioSynthForge: () -> Unit = {},
  updateStatusLabel: String = "v1.0.$CURRENT_RIFT_BUILD_VERSION UP TO DATE",
  hasUpdateAvailable: Boolean = false,
  onCheckOrApplyUpdate: () -> Unit = {},
  engine: RiftGameEngine?,
  currentUserId: String,
  totalOnlinePilots: Int,
  syndicateOnlineCount: Int,
  strikeWingOnlineCount: Int,
  unreadCommsCount: Int,
  isNetworkOnline: Boolean = true,
  @Suppress("UNUSED_PARAMETER") bootToNexusHub: Boolean,
  isInMatch: Boolean,
  isStreaming: Boolean,
  focusedOrbitalIndex: Int,
  overwatchInstances: List<OverwatchRiftInstance>,
  activeOverwatchInstance: OverwatchRiftInstance,
  favoriteOverwatchKey: String,
  onSelectOverwatchKey: (String) -> Unit,
  onToggleFavoriteOverwatchKey: (String) -> Unit,
  onQuickZoneIntoOverwatch: (OverwatchRiftInstance) -> Unit,
  overwatchZoom: Float,
  onOverwatchTransformGesture:
    (centroidRootX: Float, centroidRootY: Float, panDxPx: Float, panDyPx: Float, zoomChange: Float) -> Unit,
  onResetOverwatchCamera: () -> Unit,
  onApertureRootBoundsChanged: (cx: Float, cy: Float, radiusPx: Float) -> Unit,
  @Suppress("UNUSED_PARAMETER") onToggleBootToNexusHub: (Boolean) -> Unit,
  onLeaveMatch: () -> Unit,
  onEnterPracticeRift: () -> Unit,
  onEnterFreePracticeRift: () -> Unit = onEnterPracticeRift,
  onOpenHowToPlayTutorial: () -> Unit,
  onCloseModal: () -> Unit,
  onClickCallsign: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onClickResonance: () -> Unit,
  onClickShards: () -> Unit,
  onClickSyn: () -> Unit,
  onClickWing: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onClickOnline: () -> Unit,
  onOpenPilotDossier: () -> Unit,
  onSelectNode: (Int, NexusCoreNode) -> Unit,
  isGoogleAuthenticated: Boolean = true,
  @Suppress("UNUSED_PARAMETER") cloudSyncHealth: CloudSyncHealth = CloudSyncHealth(),
  onSwitchAccount: () -> Unit = {},
  showStartupWelcomePrompt: Boolean = false,
  onDismissStartupWelcomePrompt: () -> Unit = {},
  perimeterFrameState: HubValidatedPerimeterFrameState,
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val headless = remember { isHeadlessGlEnvironment() }
  val localPrefs = remember(context) { LocalPilotPrefs(context) }
  var renameDraftState by remember(callsign) { mutableStateOf(callsign) }
  var storePurchaseBanner by remember { mutableStateOf<String?>(null) }
  var liveShardsBonus by remember(riftShards) { mutableStateOf(0L) }
  var dossierRefreshNonce by remember { mutableIntStateOf(0) }
  var hubTutorialStep by remember { mutableIntStateOf(0) }
  var chargeSurgeRemainingSec by remember { mutableFloatStateOf(0f) }
  val isChargeSurgeActive = chargeSurgeRemainingSec > 0f
  LaunchedEffect(isChargeSurgeActive, headless) {
    if (!isChargeSurgeActive) return@LaunchedEffect
    if (headless) {
      chargeSurgeRemainingSec = 0f
      return@LaunchedEffect
    }
    var prevNs = 0L
    while (chargeSurgeRemainingSec > 0f) {
      withFrameNanos { frameNs ->
        if (prevNs != 0L) {
          val dt = ((frameNs - prevNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
          chargeSurgeRemainingSec = (chargeSurgeRemainingSec - dt).coerceAtLeast(0f)
        }
        prevNs = frameNs
      }
    }
  }
  val triggerChargeShipWithSurge: (Int) -> Unit = { chosenShip ->
    chargeSurgeRemainingSec = 1.15f
    onChargeShip(chosenShip)
  }
  val syncEquippedCosmeticsNow: () -> Unit = {
    val uid = currentUserId.ifBlank { null }
    val activeSid = (engine?.localPlayer?.shipId ?: activeShipId).coerceIn(1, 10)
    val equippedTrim = localPrefs.getEquippedShipCosmeticId("HULL_TRIM", activeSid, uid).coerceIn(0, 5)
    val equippedFinisher = localPrefs.getEquippedShipCosmeticId("KILL_FINISHER", activeSid, uid).coerceIn(0, 5)
    val equippedHalo = localPrefs.getEquippedShipCosmeticId("HVT_HALO", activeSid, uid).coerceIn(0, 4)
    if (RiftSpriteBaker.activeHullTrimStyle != equippedTrim) {
      RiftSpriteBaker.activeHullTrimStyle = equippedTrim
      RiftVisualForgeState.visualRevision++
    }
    engine?.localPlayer?.let { lp ->
      lp.equippedHullSkin = equippedTrim
      lp.equippedKillFinisher = equippedFinisher
      lp.equippedWarpStyle = 0
      lp.equippedHvtHaloStyle = equippedHalo
    }
  }
  LaunchedEffect(currentUserId, activeShipId, chargedShipId) { syncEquippedCosmeticsNow() }
  val handleUnlockOrEquipCosmetic: (CosmeticCatalogItem) -> Pair<Boolean, String> = { item ->
    val res = onUnlockOrEquipCosmeticItem(item)
    syncEquippedCosmeticsNow()
    res
  }
  val triggerHubGuidedTourOrFlight: () -> Unit = {
    if (isInMatch) {
      onOpenHowToPlayTutorial()
    } else {
      hubTutorialStep = 1
    }
  }
  LaunchedEffect(hubTutorialStep) {
    if (hubTutorialStep in 1..6) {
      localPrefs.mergePerfSnapshotIntoActiveRsiSession(
        com.example.data.RsiControlAndPerfSnapshot(maxHubGuideStep = hubTutorialStep)
      )
    }
    when (hubTutorialStep) {
      1 -> {
        onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
        onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
      }
      2 -> {
        onChangeSideBayMode(RiftHubSideBayMode.CONDUIT_BAY)
        onChangeOverwatchPrompt(OverwatchCircularPrompt.ResonanceLeaderboard)
      }
      3 -> {
        onChangeSideBayMode(RiftHubSideBayMode.HANGAR_BAY)
        onChangeOverwatchPrompt(OverwatchCircularPrompt.ShipInspect(activeShipId.coerceIn(1, 10)))
      }
      4 -> {
        onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
        onChangeSideBayMode(RiftHubSideBayMode.RIFT_FRAME_BAY)
      }
      5 -> {
        onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
        onChangeSideBayMode(RiftHubSideBayMode.SQUADRON_BAY)
      }
      6 -> {
        onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
        onChangeSideBayMode(RiftHubSideBayMode.GAME_MODES_BAY)
      }
    }
  }

  // Live 1-second ticker for the 1-hour public match reset / active match countdown
  val nowEpochMs by
    produceState(initialValue = System.currentTimeMillis(), key1 = headless) {
      if (!headless) {
        while (true) {
          kotlinx.coroutines.delay(1000L)
          value = System.currentTimeMillis()
        }
      }
    }

  // Continuous 2.5D ship rotation + orbiting Flux icon phase shared across Hangar Bay, Circular Prompt & Rift Hub
  val shipSpinDeg =
    if (headless) {
      -28f
    } else {
      val transition = rememberInfiniteTransition(label = "hub_25d_ship_spin")
      val deg by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 360f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 14000, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "hub_25d_ship_spin_deg",
        )
      deg
    }
  val fluxOrbitRad =
    if (headless) {
      0.85f
    } else {
      val transition = rememberInfiniteTransition(label = "hub_flux_orbit")
      val rad by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = (2.0 * PI).toFloat(),
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 4800, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "hub_flux_orbit_rad",
        )
      rad
    }

  // Digitizing laser scanline sweep whenever side-bay mode dissolves
  val digitizeScanProgress = remember { Animatable(1f) }
  LaunchedEffect(sideBayMode) {
    if (!headless) {
      digitizeScanProgress.snapTo(0f)
      digitizeScanProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      )
    }
  }

  val shardText =
    if (RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE) {
      String.format(Locale.US, "%,d", RiftBillingManager.TESTER_INFINITE_SHARD_BALANCE)
    } else {
      String.format(Locale.US, "%,d", (riftShards + liveShardsBonus).coerceAtLeast(0L))
    }
  val formattedLiveResonance =
    remember(liveResonance) { String.format(Locale.US, "%,d", liveResonance) }
  val cleanHubSynTag = syndicateTag.trim().uppercase(Locale.US)
  val hasRealHubSyndicate =
    cleanHubSynTag.isNotEmpty() && cleanHubSynTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS
  val persistedHubCallsign =
    remember(currentUserId, callsign) {
      localPrefs.getCallsign(currentUserId.ifBlank { null })
    }
  val unscopedPersistedCallsign =
    remember(currentUserId, callsign) {
      if (currentUserId.isNotBlank()) localPrefs.getCallsign(null) else ""
    }
  val persistedHubSynTag =
    remember(currentUserId, syndicateTag) {
      localPrefs.getSyndicateTag(currentUserId.ifBlank { null })
    }
  val enginePilotCallsign = engine?.localPlayer?.callsign.orEmpty()
  val enginePilotSynTag = engine?.localPlayer?.syndicateTag.orEmpty()
  val leaderSlot = armadaSlots.firstOrNull { it.isLeader }
  val resolvedPilotSynTag =
    remember(cleanHubSynTag, enginePilotSynTag, leaderSlot?.syndicateTag, persistedHubSynTag) {
      listOf(
        cleanHubSynTag,
        enginePilotSynTag,
        leaderSlot?.syndicateTag.orEmpty(),
        persistedHubSynTag,
      )
        .map { it.trim().uppercase(Locale.US) }
        .firstOrNull { it.isNotEmpty() && it !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS }
        .orEmpty()
    }
  val cleanSyndicateDisplayTitle =
    if (!hasRealHubSyndicate) {
      "UNAFFILIATED"
    } else {
      syndicateName.trim().takeIf {
        it.isNotBlank() &&
          !it.equals("GUEST", ignoreCase = true) &&
          !it.equals("NONE", ignoreCase = true) &&
          !it.equals("UNAFFILIATED", ignoreCase = true) &&
          !it.contains("Drifter", ignoreCase = true)
      } ?: "[$cleanHubSynTag]"
    }

  val customShipRev = RiftSpriteBaker.customShip9Version
  val shipResonanceMap =
    remember(currentUserId, liveResonance, chargedShipId, sideBayMode) {
      localPrefs.getAllShipResonances(currentUserId.ifBlank { null })
    }
  fun resolveLocalShipResonance(shipId: Int): Int {
    val clamped = shipId.coerceIn(1, 10)
    val fromMap = shipResonanceMap[clamped] ?: 0
    val fromEngine = engine?.getShipResonance(clamped) ?: 0
    return maxOf(fromMap, fromEngine)
  }

  val hasAnyShipResonance =
    liveResonance > 0 || (1..10).any { resolveLocalShipResonance(it) > 0 }
  val clampedShipId = activeShipId.coerceIn(1, 10)
  val resolvedBestShipId =
    if (!hasAnyShipResonance || bestShipId !in 1..10) 0 else bestShipId
  val hasChargedShip = chargedShipId in 1..10
  val isHangarSelected =
    hasChargedShip ||
      activeShipSummary.startsWith("CHARGED|", ignoreCase = true) ||
      activeShipSummary.startsWith("LOCKED|", ignoreCase = true) ||
      engine?.isShipLockedForMatch == true ||
      resolvedBestShipId == 0 ||
      clampedShipId != resolvedBestShipId
  val hangarIndicatedShipId =
    when {
      hasChargedShip -> chargedShipId
      isHangarSelected -> clampedShipId
      else -> resolvedBestShipId.coerceIn(1, 10)
    }

  val indicatedShipSpec =
    remember(hangarIndicatedShipId, customShipRev) { RiftCodex.getShipById(hangarIndicatedShipId) }
  val hangarPrimaryStat =
    remember(hangarIndicatedShipId, indicatedShipSpec.name) {
      if (hangarIndicatedShipId == 10) {
        "RIFT FRAME"
      } else {
        indicatedShipSpec.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
      }
    }
  val pilotIdentityLabel =
    remember(
      callsign,
      resolvedPilotSynTag,
      hangarPrimaryStat,
      persistedHubCallsign,
      enginePilotCallsign,
      leaderSlot?.callsign,
      unscopedPersistedCallsign,
    ) {
      resolveHubPilotIdentityLabel(
        rawCallsign = callsign,
        rawSyndicateTag = resolvedPilotSynTag,
        activeShipTitle = hangarPrimaryStat,
        persistedFallbackCallsign = persistedHubCallsign,
        secondaryFallbackCallsigns =
          listOf(
            enginePilotCallsign,
            leaderSlot?.callsign.orEmpty(),
            unscopedPersistedCallsign,
          ),
      )
    }
  val hangarBadgeText =
    when {
      hasChargedShip || isHangarSelected || resolvedBestShipId == 0 -> "CHARGED"
      else -> "BEST"
    }

  // Enriched Online Pilot Directory for Squadron Bay (ALL / SYNDICATE / FRIENDS)
  val friendLookupSet =
    remember(sideBayMode, currentUserId, onlineHumanPilots.size) {
      localPrefs
        .getFriendsList(currentUserId.ifBlank { null })
        .flatMap { listOf(it.uid.trim().lowercase(Locale.US), it.callsign.trim().lowercase(Locale.US)) }
        .filter { it.isNotBlank() }
        .toSet()
    }
  val squadronUidSet =
    remember(armadaSlots) {
      armadaSlots
        .flatMap { listOf(it.uid.trim().lowercase(Locale.US), it.callsign.trim().lowercase(Locale.US)) }
        .filter { it.isNotBlank() }
        .toSet()
    }
  val allSquadronOnlinePilots =
    remember(onlineHumanPilots, currentUserId, syndicateTag, friendLookupSet, squadronUidSet, blockedPilotUids) {
      val seen = HashSet<String>()
      val items = ArrayList<SquadronOnlinePilotItem>()
      for (p in onlineHumanPilots) {
        val uid = p.userId.ifBlank { p.id }.trim()
        if (uid.isBlank() || uid == currentUserId) continue
        if (uid in blockedPilotUids || uid.lowercase(Locale.US) in blockedPilotUids) continue
        if (!seen.add(uid.lowercase(Locale.US))) continue
        val lockedHull = p.shipId.toInt().coerceIn(1, 10)
        val bestHull = onResolvePilotBestShipId(uid, lockedHull).coerceIn(1, 10)
        val cleanTag =
          p.syndicateTag
            .trim()
            .uppercase(Locale.US)
            .takeIf { it !in setOf("GUEST", "RFT", "NONE", "SOLO", "UNAFFILIATED", "FREE", "BOT") }
            .orEmpty()
        val pRes = (if (p.liveResonance > 0L) p.liveResonance else p.bounty).toInt().coerceAtLeast(0)
        val normCall = p.callsign.trim().lowercase(Locale.US)
        val isFriend = uid.lowercase(Locale.US) in friendLookupSet || normCall in friendLookupSet
        val isSquad = uid.lowercase(Locale.US) in squadronUidSet || normCall in squadronUidSet
        items.add(
          SquadronOnlinePilotItem(
            uid = uid,
            callsign = p.callsign.ifBlank { "PILOT" },
            syndicateTag = cleanTag,
            bestShipId = bestHull,
            lockedShipId = lockedHull,
            resonance = pRes,
            sectorLabel = p.sectorId.replace("_", " ").uppercase(Locale.US),
            isFriend = isFriend,
            isInSquadron = isSquad,
            rawLivePilot = p,
          )
        )
      }
      items.sortedWith(compareByDescending<SquadronOnlinePilotItem> { it.isInSquadron }.thenByDescending { it.resonance })
    }
  val filteredSquadronPilots =
    remember(allSquadronOnlinePilots, squadronFilter, squadronSort, syndicateTag) {
      val base =
        when (squadronFilter) {
          SquadronPilotFilter.ALL -> allSquadronOnlinePilots
          SquadronPilotFilter.SYNDICATE ->
            if (syndicateTag.isBlank()) emptyList()
            else allSquadronOnlinePilots.filter { it.syndicateTag.equals(syndicateTag, ignoreCase = true) }
          SquadronPilotFilter.FRIENDS -> allSquadronOnlinePilots.filter { it.isFriend }
        }
      when (squadronSort) {
        SquadronPilotSort.RESONANCE ->
          base.sortedWith(
            compareByDescending<SquadronOnlinePilotItem> { it.isInSquadron }
              .thenByDescending { it.resonance }
          )
        SquadronPilotSort.ACTIVITY ->
          base.sortedWith(
            compareByDescending<SquadronOnlinePilotItem> { it.isInSquadron }
              .thenByDescending {
                val sec = it.sectorLabel.trim().uppercase(Locale.US)
                sec.isNotBlank() && sec != "RIFT HUB" && sec != "ORBIT" && sec != "NEXUS ORBIT"
              }
              .thenBy { it.sectorLabel }
              .thenByDescending { it.resonance }
          )
      }
    }
  val overwatchMatchedPilots =
    remember(
      allSquadronOnlinePilots,
      activeOverwatchInstance.key,
      isInMatch,
      engine?.hasJoinedMatch,
      callsign,
      syndicateTag,
      hangarIndicatedShipId,
      resolvedBestShipId,
      liveResonance,
      currentUserId,
    ) {
      val normTarget = activeOverwatchInstance.key.trim().uppercase(Locale.US)
      val normTargetSpaced = normTarget.replace("_", " ")
      val remotes =
        allSquadronOnlinePilots.filter { p ->
          val rawSec = p.rawLivePilot.sectorId.trim().uppercase(Locale.US)
          rawSec == normTarget ||
            p.sectorLabel == normTargetSpaced ||
            (normTarget == "SECTOR_CONVERGENCE" && (rawSec == "SECTOR_CONVERGENCE" || rawSec == "CONVERGENCE"))
        }
      val selfInThisRift =
        engine?.hasJoinedMatch == true &&
          !engine.isEphemeralPracticeRift &&
          engine.activeMatchSectorTag().equals(activeOverwatchInstance.key, ignoreCase = true)
      if (selfInThisRift) {
        val selfEntry =
          SquadronOnlinePilotItem(
            uid = currentUserId.ifBlank { "local_self" },
            callsign = callsign,
            syndicateTag = syndicateTag,
            bestShipId = resolvedBestShipId,
            lockedShipId = hangarIndicatedShipId,
            resonance = liveResonance.coerceAtLeast(0),
            sectorLabel = activeOverwatchInstance.modeTitle.uppercase(Locale.US),
            isFriend = false,
            isInSquadron = true,
            rawLivePilot =
              LivePilotState(
                id = currentUserId.ifBlank { "local_self" },
                userId = currentUserId.ifBlank { "local_self" },
                callsign = callsign,
                syndicateTag = syndicateTag,
                sectorId = activeOverwatchInstance.key,
                shipId = hangarIndicatedShipId.toLong(),
                liveResonance = liveResonance.toLong().coerceAtLeast(0L),
                bounty = liveResonance.toLong().coerceAtLeast(0L),
              ),
          )
        listOf(selfEntry) + remotes
      } else {
        remotes
      }
    }
  val activeInspectedPilot: SquadronOnlinePilotItem? =
    remember(overwatchPrompt, selectedSquadronPilotUid, filteredSquadronPilots, allSquadronOnlinePilots) {
      when (val p = overwatchPrompt) {
        is OverwatchCircularPrompt.PilotInspect -> p.pilot
        else ->
          allSquadronOnlinePilots.firstOrNull { it.uid == selectedSquadronPilotUid }
            ?: filteredSquadronPilots.firstOrNull()
            ?: allSquadronOnlinePilots.firstOrNull()
      }
    }

  val conduitTier =
    remember(liveResonance) { RiftProgressionCatalog.getConduitTierForResonance(liveResonance) }
  val directives =
    remember(localPrefs, currentUserId, liveResonance) {
      localPrefs.getDailyDirectives(currentUserId.ifBlank { null })
    }
  val claimableDirectives = directives.count { it.isComplete && !it.claimed }
  val conduitPrimaryStat = conduitTier.title.uppercase(Locale.US)

  val peakResonance =
    maxOf(liveResonance, localPrefs.getPeakResonance(currentUserId.ifBlank { null }))

  val liveRemainingSec =
    remember(activeOverwatchInstance, nowEpochMs, engine?.hasJoinedMatch, engine?.publicMatchDurationSec) {
      val cfg = activeOverwatchInstance.customConfig
      when {
        engine?.hasJoinedMatch == true &&
          engine.activeMatchSectorTag().equals(activeOverwatchInstance.key, ignoreCase = true) ->
          (engine.publicMatchCycleLimitSec - engine.publicMatchDurationSec).roundToInt().coerceAtLeast(0)
        cfg != null ->
          if (cfg.matchDurationMinutes <= 0) 3600 else cfg.matchDurationMinutes.coerceIn(1, 120) * 60
        activeOverwatchInstance.remainingSeconds in 1..3600 && headless ->
          activeOverwatchInstance.remainingSeconds
        else -> (3600 - ((nowEpochMs / 1000L) % 3600L).toInt()).coerceIn(1, 3600)
      }
    }
  val liveAvgResonance =
    remember(activeOverwatchInstance) {
      when {
        activeOverwatchInstance.avgResonance > 0 -> activeOverwatchInstance.avgResonance
        activeOverwatchInstance.pilotCount > 0 ->
          (activeOverwatchInstance.combinedResonance / activeOverwatchInstance.pilotCount).coerceAtLeast(0)
        else -> activeOverwatchInstance.combinedResonance.coerceAtLeast(0)
      }
    }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize(),
  ) {
    val safeW = maxWidth
    val safeH = maxHeight
    val aspect = safeW.value / safeH.value.coerceAtLeast(1f)
    val isTabletDeck = aspect < 1.76f || safeH >= 560.dp
    val outerPadH = 4.dp
    val wingStackGap = 5.dp
    val bayHeaderHeight = 48.dp

    // Chord-aware 3D Cockpit geometry for sub-bays (3-column Overwatch workbench)
    val minWingReserveTotal = 280.dp
    val overwatchStageDiameterDp =
      minOf(safeH * 0.90f, safeW * 0.49f, (safeW - minWingReserveTotal).coerceAtLeast(180.dp))
        .coerceAtLeast(220.dp)
    val sideSpanEachDp = ((safeW - overwatchStageDiameterDp) * 0.5f - outerPadH).coerceAtLeast(138.dp)
    val wingWidthDp = (sideSpanEachDp + 18.dp).coerceAtLeast(156.dp)
    val openCornerAnchorDp = outerPadH + sideSpanEachDp + 2.dp
    val overwatchRadiusDp = overwatchStageDiameterDp * 0.5f
    val outerR = overwatchRadiusDp * 1.07f
    val topReadoutDy = (safeH * 0.5f - 32.dp).coerceIn(0.dp, outerR * 0.96f)
    val chordDx =
      kotlin.math.sqrt((outerR.value * outerR.value - topReadoutDy.value * topReadoutDy.value).coerceAtLeast(0f)).dp
    val isHubMainBay = sideBayMode == RiftHubSideBayMode.HUB_MAIN
    val hubStageContext = LocalContext.current
    remember(hubStageContext) {
      RiftSpriteBaker.initHubAssetContext(hubStageContext)
      true
    }
    val topLeftCornerMaxWidthDp =
      (safeW * 0.5f - chordDx - openCornerAnchorDp - 4.dp).coerceIn(136.dp, 280.dp)
    val openCornerMaxWidthDp =
      (safeW * 0.5f - chordDx.coerceAtMost(overwatchRadiusDp * 0.34f) - openCornerAnchorDp - 4.dp).coerceIn(124.dp, 240.dp)

    var frameRenameDraft by
      remember(activeCustomSlotId, activeCustomSlot.customName) {
        mutableStateOf(activeCustomSlot.customName.ifBlank { activeCustomSlotId })
      }
    var squadronTagRenameDraft by
      remember(activeArmadaName) {
        mutableStateOf(activeArmadaName)
      }
    val applySquadronTagRename: (String) -> Unit = { rawTag ->
      val cleanTag =
        rawTag.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(12)
      if (cleanTag.length >= 2 && !UgcModeration.containsProfanity(cleanTag)) {
        val existingWingmen =
          armadaSlots
            .filter { !it.isLeader }
            .map { slot ->
              FriendPilotEntry(
                uid = slot.uid,
                callsign = slot.callsign,
                syndicateTag = slot.syndicateTag,
                shipId = slot.shipId,
                statusText = "IN SQUADRON",
                isOnline = slot.isOnline,
                currentArmadaName = cleanTag,
                currentArmadaCount = armadaSlots.size,
                bounty = slot.resonance,
              )
            }
        engine?.formOrJoinArmada(cleanTag, existingWingmen)
        onSetSquadronStatusBanner("SQUADRON TAG UPDATED TO [$cleanTag]")
        onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
      }
    }
    var selectedHangarShipId by remember { mutableIntStateOf(hangarIndicatedShipId.coerceIn(1, 10)) }
    var compareShipIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var hangarCosmeticRefreshNonce by remember { mutableIntStateOf(0) }
    var hangarPreviewSkinId by remember { mutableStateOf<Int?>(null) }
    var hangarPreviewFinisherId by remember { mutableStateOf<Int?>(null) }
    var hangarPreviewHaloId by remember { mutableStateOf<Int?>(null) }
    var hangarPreviewFinisherTriggerNonce by remember { mutableIntStateOf(0) }
    var hangarCosmeticBanner by remember { mutableStateOf<String?>(null) }
    fun toggleCompareShip(sid: Int) {
      val clamped = sid.coerceIn(1, 10)
      compareShipIds =
        if (clamped in compareShipIds) {
          compareShipIds - clamped
        } else {
          (compareShipIds + clamped).takeLast(2)
        }
    }
    fun openCompareInOverwatch(initialTab: Int = 0) {
      onChangeOverwatchPrompt(OverwatchCircularPrompt.CompareWorkbench(initialTab = initialTab.coerceIn(0, 2)))
    }
    var comparePrimaryIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var compareSecondaryIds by remember { mutableStateOf<List<String>>(emptyList()) }
    fun toggleCompareWeapon(isPrimary: Boolean, weaponId: String) {
      val norm = weaponId.trim().uppercase(Locale.US)
      if (isPrimary) {
        comparePrimaryIds =
          if (norm in comparePrimaryIds) comparePrimaryIds - norm
          else (comparePrimaryIds + norm).takeLast(2)
      } else {
        compareSecondaryIds =
          if (norm in compareSecondaryIds) compareSecondaryIds - norm
          else (compareSecondaryIds + norm).takeLast(2)
      }
    }
    fun openWeaponCompareInOverwatch(isPrimary: Boolean, fallbackMountedId: String? = null) {
      val pool =
        if (isPrimary) {
          CustomShipLoadoutSlot.PRIMARY_OPTIONS.map { it.id.uppercase(Locale.US) }
        } else {
          CustomShipLoadoutSlot.getAllAvailableSecondaryOptions().map { it.id.uppercase(Locale.US) }
        }
      val mounted =
        (fallbackMountedId
            ?: if (isPrimary) activeCustomSlot.primaryArchetype else activeCustomSlot.secondaryType)
          .trim()
          .uppercase(Locale.US)
          .ifBlank { pool.firstOrNull().orEmpty() }
      val selected = if (isPrimary) comparePrimaryIds else compareSecondaryIds
      val (idA, idB) =
        when (selected.size) {
          2 -> selected[0] to selected[1]
          1 -> {
            val first = selected[0]
            val second =
              if (!mounted.equals(first, ignoreCase = true) && mounted.isNotBlank()) {
                mounted
              } else {
                pool.firstOrNull { !it.equals(first, ignoreCase = true) } ?: first
              }
            first to second
          }
          else -> {
            val second = pool.firstOrNull { !it.equals(mounted, ignoreCase = true) } ?: mounted
            mounted to second
          }
        }
      onChangeOverwatchPrompt(OverwatchCircularPrompt.WeaponCompare(isPrimary, idA, idB))
    }
    fun installInspectedWeapon(prompt: OverwatchCircularPrompt.WeaponInspect) {
      val budget = pointBudget.coerceAtLeast(100)
      val updated =
        if (prompt.isPrimary) {
          activeCustomSlot.copy(slotId = activeCustomSlotId, primaryArchetype = prompt.weaponId)
        } else {
          activeCustomSlot.copy(slotId = activeCustomSlotId, secondaryType = prompt.weaponId)
        }
      onSaveCustomSlot(updated.clampToPointBudget(budget))
      onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
    }
    fun resolveEffectiveCosmeticId(category: String, shipId: Int): Int {
      val uidOrNull = currentUserId.ifBlank { null }
      val saved = localPrefs.getEquippedShipCosmeticId(category, shipId.coerceIn(1, 10), uidOrNull)
      val savedItem = RiftProgressionCatalog.getCosmeticItem(category, saved)
      return if (saved > 0 && savedItem != null && RiftProgressionCatalog.isRankedCosmeticItem(savedItem)) {
        if (RiftProgressionCatalog.isRankedCosmeticActive(savedItem, liveResonance)) saved else 0
      } else {
        saved
      }
    }
    fun handleEquipOrBuyCosmetic(targetSid: Int, item: CosmeticCatalogItem) {
      val clampedSid = targetSid.coerceIn(1, 10)
      val (ok, msg) =
        if (onUnlockOrEquipShipCosmetic != null) {
          onUnlockOrEquipShipCosmetic(clampedSid, item)
        } else {
          val uidOrNull = currentUserId.ifBlank { null }
          val effectiveShards =
            if (RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE) {
              RiftBillingManager.TESTER_INFINITE_SHARD_BALANCE
            } else {
              (riftShards + liveShardsBonus).coerceAtLeast(0L)
            }
          val (localOk, localMsg, updatedShards) =
            localPrefs.unlockOrEquipShipCosmetic(
              shipId = clampedSid,
              item = item,
              liveResonance = liveResonance,
              currentShards = effectiveShards,
              uid = uidOrNull,
            )
          if (localOk && !RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE) {
            engine?.riftShards = updatedShards
            liveShardsBonus = updatedShards - riftShards
          }
          localOk to localMsg
        }
      hangarCosmeticBanner = msg
      if (ok) {
        when (item.category) {
          "HULL_TRIM" -> hangarPreviewSkinId = item.id.coerceIn(0, 5)
          "KILL_FINISHER" -> {
            hangarPreviewFinisherId = item.id.coerceIn(0, 5)
            hangarPreviewFinisherTriggerNonce++
          }
          "HVT_HALO" -> hangarPreviewHaloId = item.id.coerceIn(0, 4)
        }
        syncEquippedCosmeticsNow()
        hangarCosmeticRefreshNonce++
        HubDynamicHudAccentPolicy.notifyPaletteChanged()
      }
    }
    var selectedActiveRiftsMode by remember { mutableStateOf(activeRankedMode) }
    var isActiveRiftsConduitOpen by remember { mutableStateOf(false) }
    var selectedConduitMissionNumber by remember { mutableIntStateOf(1) }
    var conduitCompletionRefreshNonce by remember { mutableIntStateOf(0) }
    var selectedSyndicateWarFormat by remember { mutableStateOf(RankedGameMode.RIFT_SKIRMISH) }
    val conduitUidOrNull = currentUserId.ifBlank { null }
    val conduitCompletedSet =
      remember(conduitUidOrNull, conduitCompletionRefreshNonce, isInMatch) {
        localPrefs.getCompletedConduitMissionNumbers(conduitUidOrNull)
      }
    val conduitOverallFloor =
      remember(conduitUidOrNull, conduitCompletionRefreshNonce, isInMatch) {
        localPrefs.getConduitOverallResonanceFloor(conduitUidOrNull)
      }
    val conduitShipFloor =
      remember(conduitUidOrNull, conduitCompletionRefreshNonce, isInMatch) {
        localPrefs.getConduitShipResonanceFloor(1, conduitUidOrNull)
      }
    val conduitResonancePermissionCompleted =
      remember(conduitUidOrNull, conduitCompletionRefreshNonce, isInMatch) {
        localPrefs.isConduitResonancePermissionCompleted(conduitUidOrNull)
      }
    val syndicateWarsGate =
      remember(syndicateTag, armadaSlots, isGoogleAuthenticated, syndicateDirectory) {
        evaluateSyndicateWarsSquadronGate(
          pilotSyndicateTag = syndicateTag,
          armadaSlots = armadaSlots,
          isDrifterOrGuest = !isGoogleAuthenticated || localPrefs.isGuestBypassEnabled(),
          foundedSyndicates = syndicateDirectory,
        )
      }

    // Record Conduit solo mission victory automatically when returning to Hub after clearing target count.
    LaunchedEffect(engine, isInMatch, conduitUidOrNull) {
      val activeMissionNum = localPrefs.getActiveConduitMissionNumber(conduitUidOrNull)
      if (activeMissionNum in 1..LocalPilotPrefs.CONDUIT_MISSIONS.size && engine != null) {
        val mission = LocalPilotPrefs.getConduitMission(activeMissionNum)
        val killedTargets = engine.localPlayer.kills
        if (killedTargets >= mission.targetBotCount) {
          val result = localPrefs.recordConduitMissionCompletion(activeMissionNum, conduitUidOrNull)
          localPrefs.setActiveConduitMissionNumber(0, conduitUidOrNull)
          conduitCompletionRefreshNonce++
          val toast =
            when {
              !result.isFirstTimeCompletion ->
                "CONDUIT M${mission.missionNumber} REPLAY COMPLETE // PRACTICE ONLY (0 REWARDS)"
              result.resonancePermissionCompleted ->
                "CONDUIT COMPLETE // RESONANCE PERMISSION COMPLETED (100 FLOOR LOCKED)"
              result.grantedResonanceDelta > 0 ->
                "CONDUIT M${mission.missionNumber} CLEARED // +${result.grantedResonanceDelta} FLOOR (${result.overallFloor}/100 LOCKED)"
              else ->
                "CONDUIT M${mission.missionNumber} CLEARED // FLOOR LOCKED AT ${result.overallFloor}/100"
            }
          engine.onPrizeToast(toast)
        } else if (!isInMatch) {
          localPrefs.setActiveConduitMissionNumber(0, conduitUidOrNull)
        }
      }
    }

    fun launchConduitMission(missionNumber: Int) {
      val mission = LocalPilotPrefs.getConduitMission(missionNumber)
      val alreadyCompleted = localPrefs.isConduitMissionCompleted(mission.missionNumber, conduitUidOrNull)
      localPrefs.setActiveConduitMissionNumber(mission.missionNumber, conduitUidOrNull)
      engine?.let { eng ->
        eng.isShipLockedForMatch = true
        eng.switchLocalPlayerShip(mission.requiredShipId, forceFromHangar = true)
        eng.enterEphemeralPracticeRift(startTutorial = false)
        eng.isShipLockedForMatch = true
        val targetCount = mission.targetBotCount.coerceIn(1, 5)
        repeat(targetCount) { eng.spawnPracticeBot() }
        eng.onPrizeToast(
          if (alreadyCompleted) {
            "CONDUIT M${mission.missionNumber}: ${mission.title} // PRACTICE REPLAY (0 REWARDS)"
          } else {
            "CONDUIT M${mission.missionNumber}: ${mission.title} // ${mission.requiredShipName} LOCKED (0 PVP RISK)"
          }
        )
      }
      onCloseModal()
    }

    LaunchedEffect(sideBayMode) {
      if (sideBayMode == RiftHubSideBayMode.GAME_MODES_BAY) {
        selectedActiveRiftsMode = activeRankedMode
      } else {
        isActiveRiftsConduitOpen = false
      }
      if (sideBayMode == RiftHubSideBayMode.HANGAR_BAY && selectedHangarShipId !in 1..10) {
        selectedHangarShipId = hangarIndicatedShipId.coerceIn(1, 10)
      }
      if (sideBayMode != RiftHubSideBayMode.HANGAR_BAY && sideBayMode != RiftHubSideBayMode.RIFT_FRAME_BAY) {
        hangarPreviewSkinId = null
        hangarPreviewFinisherId = null
        hangarPreviewHaloId = null
        hangarCosmeticBanner = null
      }
    }
    val effectiveOverwatchPrompt =
      when {
        sideBayMode == RiftHubSideBayMode.GAME_MODES_BAY && isActiveRiftsConduitOpen ->
          OverwatchCircularPrompt.ConduitMissionBrief(
            missionNumber = selectedConduitMissionNumber.coerceIn(1, LocalPilotPrefs.CONDUIT_MISSIONS.size),
            completionNonce = conduitCompletionRefreshNonce,
          )
        overwatchPrompt == OverwatchCircularPrompt.None && sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY ->
          OverwatchCircularPrompt.RiftFrameDrydock
        overwatchPrompt == OverwatchCircularPrompt.None && sideBayMode == RiftHubSideBayMode.HANGAR_BAY ->
          OverwatchCircularPrompt.ShipInspect(
            shipId = selectedHangarShipId.coerceIn(1, 10),
            previewSkinId = hangarPreviewSkinId,
            previewFinisherId = hangarPreviewFinisherId,
            previewHaloStyleId = hangarPreviewHaloId,
            previewFinisherTriggerNonce = hangarPreviewFinisherTriggerNonce,
            cosmeticRevision = hangarCosmeticRefreshNonce,
          )
        overwatchPrompt is OverwatchCircularPrompt.ShipInspect && sideBayMode == RiftHubSideBayMode.HANGAR_BAY ->
          overwatchPrompt.copy(
            previewSkinId = hangarPreviewSkinId,
            previewFinisherId = hangarPreviewFinisherId,
            previewHaloStyleId = hangarPreviewHaloId,
            previewFinisherTriggerNonce = hangarPreviewFinisherTriggerNonce,
            cosmeticRevision = hangarCosmeticRefreshNonce,
          )
        else -> overwatchPrompt
      }

    val hubPilotsOnlineCount =
      remember(
        onlineHumanPilots,
        currentUserId,
        blockedPilotUids,
        isNetworkOnline,
        isInMatch,
      ) {
        val seen = HashSet<String>()
        var remoteInHubCount = 0
        for (p in onlineHumanPilots) {
          val uid = p.userId.ifBlank { p.id }.trim()
          if (uid.isBlank() || uid == currentUserId) continue
          if (uid in blockedPilotUids || uid.lowercase(Locale.US) in blockedPilotUids) continue
          if (!seen.add(uid.lowercase(Locale.US))) continue
          val sec = p.sectorId.trim().uppercase(Locale.US)
          val isHubSector =
            sec.isEmpty() ||
              sec == "NEXUS_LOBBY" ||
              sec == "RIFT_HUB" ||
              sec == "ORBIT" ||
              sec == "NEXUS_ORBIT"
          if (isHubSector) {
            remoteInHubCount++
          }
        }
        if (!isNetworkOnline) 0 else (remoteInHubCount + if (!isInMatch) 1 else 0).coerceAtLeast(0)
      }

    val openHangarForChargedHull: () -> Unit = {
      val initialSid = hangarIndicatedShipId.coerceIn(1, 10)
      selectedHangarShipId = initialSid
      hangarPreviewSkinId = null
      hangarPreviewFinisherId = null
      hangarPreviewHaloId = null
      hangarCosmeticBanner = null
      onChangeSideBayMode(RiftHubSideBayMode.HANGAR_BAY)
      onChangeOverwatchPrompt(
        OverwatchCircularPrompt.ShipInspect(
          shipId = initialSid,
          cosmeticRevision = hangarCosmeticRefreshNonce,
        )
      )
    }

    val openPracticeOrGuidePrompt: () -> Unit = {
      if (isInMatch) {
        triggerHubGuidedTourOrFlight()
      } else {
        onChangeOverwatchPrompt(
          OverwatchCircularPrompt.InfoStageInspect(
            kicker = "TRAINING & WEAPONS RANGE",
            title = "PRACTICE RIFT & TUTORIAL",
            badge = "8 HULLS • PAUSE BOTS • LIVE TARGETS",
            summary =
              "Launch straight into the open Practice Rift weapons range with live target bots and instant 8-hull swapping, or start the step-by-step Guided Tutorial.",
            tacticalNote =
              "Use PAUSE BOTS in Practice Rift to freeze target hulls and test exact weapon & secondary damage.",
            accentHex = 0xFF00F5D4L,
            primaryActionLabel = "PRACTICE RIFT >>",
            primaryActionTestTag = "overwatch_open_practice_rift_btn",
            onPrimaryAction = { onEnterFreePracticeRift() },
            secondaryActionLabel = "GUIDED TUTORIAL >>",
            secondaryActionTestTag = "overwatch_open_guided_tutorial_btn",
            onSecondaryAction = { triggerHubGuidedTourOrFlight() },
          ),
        )
      }
    }

    val centerFocused = focusedOrbitalIndex == 0 || hubTutorialStep in listOf(1, 2, 4)
    val tutorialPulseAlpha = 0.55f + 0.45f * (0.5f + 0.5f * kotlin.math.sin(fluxOrbitRad * 2f))
    val hasActiveIntegratedOverwatchFrame =
      perimeterFrameState.isIntegratedFrameActive(NexusCoreNode.ORBITAL_HUB)

    val renderOverwatchAperture: @Composable (Modifier) -> Unit = { apertureModifier ->
      RoundRipplingOverwatchAperture(
        modifier = apertureModifier,
        isFocused = centerFocused,
        isTabletDeck = isTabletDeck,
        drawHeadlessSafeZoneFallback = headless,
        suppressProceduralBezel = hasActiveIntegratedOverwatchFrame,
        showSubBayApertureHairline = !isHubMainBay,
        activeInstance = activeOverwatchInstance,
        overwatchPrompt = effectiveOverwatchPrompt,
        chargedShipId = chargedShipId,
        bestShipId = resolvedBestShipId,
        activeShipId =
          if (sideBayMode == RiftHubSideBayMode.HANGAR_BAY || sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY) {
            selectedHangarShipId.coerceIn(1, 10)
          } else {
            hangarIndicatedShipId
          },
        activeCustomSlot = activeCustomSlot,
        activeCustomSlotId = activeCustomSlotId,
        activeCustomSlotName = activeCustomSlot.customName,
        pointBudget = pointBudget.coerceAtLeast(100),
        frameRenameDraft = frameRenameDraft,
        onFrameRenameDraftChange = { frameRenameDraft = it },
        squadronTagRenameDraft = squadronTagRenameDraft,
        onSquadronTagRenameDraftChange = { squadronTagRenameDraft = it },
        onSaveSquadronTagRename = applySquadronTagRename,
        currentUserId = currentUserId,
        callsign = callsign,
        syndicateTag = syndicateTag,
        liveResonance = liveResonance,
        cloudLeaderboardEntries = cloudLeaderboardEntries,
        onlineHumanPilots = onlineHumanPilots,
        syndicateDirectory = syndicateDirectory,
        blockedPilotUids = blockedPilotUids,
        shipSpinDeg = shipSpinDeg,
        fluxOrbitRad = fluxOrbitRad,
        chargeSurgeRemainingSec = chargeSurgeRemainingSec,
        renameDraft = renameDraftState,
        onRenameDraftChange = { renameDraftState = it },
        resolveShipResonance = { resolveLocalShipResonance(it) },
        resolveShipSkin = { sid -> resolveEffectiveCosmeticId("HULL_TRIM", sid) },
        resolveShipFinisher = { sid -> resolveEffectiveCosmeticId("KILL_FINISHER", sid) },
        resolveShipHalo = { sid -> resolveEffectiveCosmeticId("HVT_HALO", sid) },
        compareShipIds = compareShipIds,
        onToggleCompareShip = { sid -> toggleCompareShip(sid) },
        comparePrimaryIds = comparePrimaryIds,
        compareSecondaryIds = compareSecondaryIds,
        onToggleCompareWeapon = { isPri, wid -> toggleCompareWeapon(isPri, wid) },
        onOpenWeaponInspect = { isPri, wid, sourceSid, allowInstall ->
          onChangeOverwatchPrompt(OverwatchCircularPrompt.WeaponInspect(isPri, wid, sourceSid, allowInstall))
        },
        onOpenWeaponCompare = { isPri, fallbackId -> openWeaponCompareInOverwatch(isPri, fallbackId) },
        onOpenCompareWorkbench = { tab -> openCompareInOverwatch(tab) },
        onLaunchShipCompare = { shipA, shipB ->
          onChangeOverwatchPrompt(OverwatchCircularPrompt.ShipCompare(shipA, shipB))
        },
        onLaunchWeaponCompare = { isPri, idA, idB ->
          onChangeOverwatchPrompt(OverwatchCircularPrompt.WeaponCompare(isPri, idA, idB))
        },
        onOpenSingleStatCompare = { statKey, focusSid ->
          onChangeOverwatchPrompt(OverwatchCircularPrompt.SingleStatCompare(statKey, focusSid))
        },
        onOpenDrydockStatDial = { dialPrompt ->
          onChangeOverwatchPrompt(dialPrompt)
        },
        onChargeShip = { chosenShip ->
          triggerChargeShipWithSurge(chosenShip)
        },
        onCustomizeRiftFrame = {
          selectedHangarShipId = 10
          hangarPreviewSkinId = null
          hangarPreviewFinisherId = null
          hangarPreviewHaloId = null
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          onChangeSideBayMode(RiftHubSideBayMode.RIFT_FRAME_BAY)
        },
        onSaveCustomSlot = onSaveCustomSlot,
        onOpenFrameRenamePrompt = {
          frameRenameDraft = activeCustomSlot.customName.ifBlank { activeCustomSlotId }
          onChangeOverwatchPrompt(OverwatchCircularPrompt.FrameSlotRename(activeCustomSlotId, frameRenameDraft))
        },
        onSaveFrameSlotRename = { rawName ->
          val clean = rawName.trim().take(18)
          if (clean.isNotBlank()) {
            onSaveCustomSlot(
              activeCustomSlot
                .copy(slotId = activeCustomSlotId, customName = clean)
                .clampToPointBudget(pointBudget.coerceAtLeast(100))
            )
            onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          }
        },
        onDismissPrompt = { onChangeOverwatchPrompt(OverwatchCircularPrompt.None) },
        onSquadUpPilot = { pilotItem ->
          onInviteOnlinePilotToWing(pilotItem.rawLivePilot)
        },
        onAddFriendPilot = { pilotItem ->
          onAddOnlinePilotFriend(pilotItem.callsign)
        },
        onToggleBlockPilot = onToggleBlockPilot,
        onReportPilot = onReportPilot,
        onConfirmActionPrompt = { confirmPrompt ->
          confirmPrompt.onConfirm()
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
        },
        onExecuteInfoStageAction = { infoPrompt ->
          if (infoPrompt.primaryActionEnabled && infoPrompt.onPrimaryAction != null) {
            val hasCosmeticPreview =
              infoPrompt.previewHullSkinId != null ||
                infoPrompt.previewFinisherId != null ||
                infoPrompt.previewWarpStyleId != null ||
                infoPrompt.previewHaloStyleId != null
            infoPrompt.onPrimaryAction.invoke()
            if (!hasCosmeticPreview) {
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
          }
        },
        onSaveCallsignRename = { rawDraft ->
          val clean = rawDraft.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
          if (clean.length >= 2) {
            onRenamePilotCallsign(clean)
            onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          }
        },
        onOverwatchTransformGesture = onOverwatchTransformGesture,
        onResetOverwatchCamera = onResetOverwatchCamera,
        onApertureRootBoundsChanged = { cx, cy, rPx ->
          onApertureRootBoundsChanged(cx, cy, rPx)
        },
      )
    }

    Box(
      modifier = Modifier.fillMaxSize(),
    ) {
      if (isHubMainBay) {
        // VARIATION 2: TWIN-STAGE COMMAND BRIDGE
        val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 7f) }
        val equippedChargedTrim =
          remember(hangarIndicatedShipId, currentUserId, hangarCosmeticRefreshNonce) {
            localPrefs.getEquippedShipCosmeticId(
              "HULL_TRIM",
              hangarIndicatedShipId,
              currentUserId.ifBlank { null },
            )
          }
        val hubAccentPalette =
          remember(
            hangarIndicatedShipId,
            equippedChargedTrim,
            HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled,
            RiftCodex.customShip9Spec.accentColorHex,
          ) {
            HubDynamicHudAccentPolicy.resolveHubAccentPalette(
              shipId = hangarIndicatedShipId,
              trimStyleId = equippedChargedTrim,
              dynamicEnabled = HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled,
            )
          }
        val countdownText = remember(liveRemainingSec) { formatOverwatchTimerMmSs(liveRemainingSec) }
        val humanCount = activeOverwatchInstance.pilotCount.coerceAtLeast(0)
        val modeHeaderLine =
          activeOverwatchInstance.modeTitle.trim().let { raw ->
            if (raw.equals("Sector Convergence", ignoreCase = true)) "CONVERGENCE"
            else raw.uppercase(Locale.US)
          }
        val onlineCommsCount = maxOf(totalOnlinePilots, hubPilotsOnlineCount).coerceAtLeast(0)
        val commsStatusSubtitle =
          if (!isNetworkOnline) "OFFLINE" else "$onlineCommsCount ONLINE"

        val uidForHubRatios = currentUserId.ifBlank { null }
        val chargedShipResonance = resolveLocalShipResonance(hangarIndicatedShipId).coerceAtLeast(0)
        val chargedShipResonanceText =
          remember(chargedShipResonance) { String.format(Locale.US, "%,d", chargedShipResonance) }
        val chargedShipKills =
          maxOf(
            engine?.getShipKills(hangarIndicatedShipId) ?: 0,
            localPrefs.getShipKills(hangarIndicatedShipId, uidForHubRatios),
          ).coerceAtLeast(0)
        val chargedShipDeaths =
          maxOf(
            engine?.getShipDeaths(hangarIndicatedShipId) ?: 0,
            localPrefs.getShipDeaths(hangarIndicatedShipId, uidForHubRatios),
          ).coerceAtLeast(0)
        val chargedShipCombatRatioText =
          remember(chargedShipKills, chargedShipDeaths) {
            formatHubKillsDeaths(chargedShipKills.toLong(), chargedShipDeaths.toLong())
          }
        val accountCareerSummary =
          remember(uidForHubRatios, liveResonance, hangarCosmeticRefreshNonce) {
            localPrefs.getPilotCareerStatsSummary(uidForHubRatios)
          }
        val accountCombatKills =
          maxOf(engine?.allTimeKills ?: 0L, accountCareerSummary.eliminations).coerceAtLeast(0L)
        val accountCombatDeaths =
          maxOf(engine?.allTimeDeaths ?: 0L, accountCareerSummary.deaths).coerceAtLeast(0L)
        val accountCombatRatioText =
          remember(accountCombatKills, accountCombatDeaths) {
            formatHubKillsDeaths(accountCombatKills, accountCombatDeaths)
          }
        val inRingPilotCount = maxOf(humanCount, overwatchMatchedPilots.size)
        var showInRingRiftIntel by remember(activeOverwatchInstance.key) { mutableStateOf(false) }
        val shortRiftObjective =
          remember(activeOverwatchInstance.rankedMode, activeOverwatchInstance.customConfig) {
            val customCfg = activeOverwatchInstance.customConfig
            when {
              customCfg != null ->
                "Custom Rift (${customCfg.baseMode.name.replace("_", " ")}). Contest Supply Crates and Playfield Rifts."
              activeOverwatchInstance.rankedMode == RankedGameMode.FLUX_CORE ->
                "Capture and escort the central Flux Core across 10 Overcharge Tiers."
              activeOverwatchInstance.rankedMode == RankedGameMode.FRACTURE ->
                "Destroy the enemy 25,000 HP Capacitor. Hold Center Ring for +35% Flux recharge."
              activeOverwatchInstance.rankedMode == RankedGameMode.RIFT_SKIRMISH ->
                "Best-of-3 team combat with Ship Lock ON and Rift Station Sanctuary OFF."
              activeOverwatchInstance.rankedMode == RankedGameMode.RIFT_CONTROL ->
                "Capture and hold Alpha and Omega Rifts to reach 1,000 points first."
              activeOverwatchInstance.rankedMode == RankedGameMode.STASIS_BREACH ->
                "Detain enemies into Stasis Vaults or smash the 6,000 Flux Vault Core."
              activeOverwatchInstance.rankedMode == RankedGameMode.SYNDICATE_WARS ->
                "Direct Syndicate-vs-Syndicate team clash with Ship Lock ON."
              else ->
                "Open FFA arena around Rift Station Sanctuary. Build Resonance, harvest Supply Crates, and ride Playfield Rifts."
            }
          }

        val hubRootDensity = LocalDensity.current
        val hubRootLayoutDir = androidx.compose.ui.platform.LocalLayoutDirection.current
        val hubCutoutLeftDp =
          with(hubRootDensity) { WindowInsets.displayCutout.getLeft(hubRootDensity, hubRootLayoutDir).toDp() }
        val hubTopBarHeightDp = if (isTabletDeck) 70.dp else 65.dp
        val hubRootShellGeom =
          remember(safeW, safeH) {
            HubResponsiveStageLayout.computeOverwatchShellGeometry(
              rootWidthDp = safeW.value,
              rootHeightDp = safeH.value,
            )
          }
        val topLeftHelmHitbox =
          remember(hubRootShellGeom, hubTopBarHeightDp, hubCutoutLeftDp) {
            HubResponsiveStageLayout.computeTopLeftHelmHitbox(
              shellGeom = hubRootShellGeom,
              topBarHeightDp = hubTopBarHeightDp.value,
              cutoutLeftDp = hubCutoutLeftDp.value,
            )
          }

        Box(modifier = Modifier.fillMaxSize()) {
          Column(
            modifier = Modifier.fillMaxSize().zIndex(1f),
            verticalArrangement = Arrangement.spacedBy(0.dp),
          ) {
            // 1. TOP COMMAND HEADER BAR: Pilot Name + PILOT DOSSIER (Left) | Single Centered RIFT HUB Header (Center -> Rift Modes) | Active Rift Name + Compact Telemetry (Right -> Rift Intel)
            TwinStageTopHeaderBar(
              pilotIdentityLabel = pilotIdentityLabel,
              shardText = shardText,
              activeRiftTitle = modeHeaderLine,
              countdownText = countdownText,
              liveAvgResonance = liveAvgResonance,
              humanCount = humanCount,
              overwatchZoom = overwatchZoom,
              isRiftIntelOpen = showInRingRiftIntel,
              isGoogleAuthenticated = isGoogleAuthenticated,
              isNetworkOnline = isNetworkOnline,
              isStreaming = isStreaming,
              isInMatch = isInMatch,
              isTabletDeck = isTabletDeck,
              stageHeightDp = safeH,
              hasActiveHudBorder = hasActiveIntegratedOverwatchFrame,
              accentPalette = hubAccentPalette,
              onClickCallsign = onClickCallsign,
              onClickShards = onClickShards,
              onClickRiftHubHome = {
                showInRingRiftIntel = false
                isActiveRiftsConduitOpen = false
                onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                if (overwatchZoom > 1.03f) {
                  onResetOverwatchCamera()
                }
                onChangeSideBayMode(RiftHubSideBayMode.GAME_MODES_BAY)
              },
              onOpenHelmSystems = {
                showInRingRiftIntel = false
                onSelectNode(7, NexusCoreNode.HELM_SYSTEMS)
              },
              onToggleRiftIntel = {
                showInRingRiftIntel = !showInRingRiftIntel
              },
              onResetOverwatchCamera = onResetOverwatchCamera,
              onLeaveMatch = onLeaveMatch,
              onReturnToActiveMatch = onCloseModal,
            )

            // 2. RESPONSIVE HUB STAGE BODY:
            // - Integrated bg_hub_overwatch_cockpit_shell_3d right-side Overwatch circular aperture hosts live radar + Intel-gated ENTER RIFT
            // - Widescreen phones (!isTabletDeck): Larger outward-shifted Tap-to-Hangar Ship (Left) | Ship Name & Resonance (Open Middle) | Integrated Overwatch Aperture (Right)
            // - Squarer 8.8-inch tablets (isTabletDeck): Left Open Viewport (Ship Name Above + Larger Outward-Shifted Tap-to-Hangar Ship) | Integrated Overwatch Aperture (Right)
            BoxWithConstraints(
              modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
              val isWidescreenPhoneStage = !isTabletDeck
              val stageBodyMaxWidthDp = maxWidth
              val stageBodyMaxHeightDp = maxHeight
              val integratedOverwatchMetrics =
                remember(
                  hasActiveIntegratedOverwatchFrame,
                  stageBodyMaxWidthDp,
                  safeH,
                  hubTopBarHeightDp,
                  stageBodyMaxHeightDp,
                ) {
                  if (hasActiveIntegratedOverwatchFrame) {
                    HubResponsiveStageLayout.computeIntegratedOverwatchApertureMetrics(
                      rootWidthDp = stageBodyMaxWidthDp.value,
                      rootHeightDp = safeH.value,
                      topBarHeightDp = hubTopBarHeightDp.value,
                      stageBodyHeightDp = stageBodyMaxHeightDp.value,
                    )
                  } else {
                    null
                  }
                }
              val phoneStageMetrics =
                remember(stageBodyMaxWidthDp, stageBodyMaxHeightDp, aspect, integratedOverwatchMetrics) {
                  HubResponsiveStageLayout.computePhoneStageMetrics(
                    stageWidthDp = stageBodyMaxWidthDp.value,
                    stageHeightDp = stageBodyMaxHeightDp.value,
                    screenAspect = aspect,
                    integratedAperture = integratedOverwatchMetrics,
                  )
                }
              val stageControlWidthDp =
                if (isTabletDeck) 192.dp else (phoneStageMetrics.middleColWidthDp - 4f).coerceIn(168f, 196f).dp
              val leftStageTitleSp =
                computeAutoFitMonospaceSp(
                  text = hangarPrimaryStat,
                  availableWidthDp = (stageControlWidthDp.value - 8f).coerceAtLeast(120f),
                  maxByHeightSp = if (isTabletDeck) 24.0f else 21.0f,
                  minSp = 15.0f,
                  maxSp = if (isTabletDeck) 24.0f else 21.0f,
                  letterSpacingSp = 1.0f,
                ).sp
              val shipTelemetryFontSp =
                computeAutoFitMonospaceSp(
                  text = "$chargedShipResonanceText • $chargedShipCombatRatioText",
                  availableWidthDp = (stageControlWidthDp.value - 36f).coerceAtLeast(96f),
                  maxByHeightSp = if (isTabletDeck) 14.2f else 13.2f,
                  minSp = 9.6f,
                  maxSp = if (isTabletDeck) 14.2f else 13.2f,
                  letterSpacingSp = 0.1f,
                ).sp
              val inRingEnterRiftLabelSp =
                computeAutoFitMonospaceSp(
                  text = "ENTER RIFT",
                  availableWidthDp = 128f,
                  maxByHeightSp = if (isTabletDeck) 14.4f else 13.8f,
                  minSp = 11.0f,
                  maxSp = if (isTabletDeck) 14.4f else 13.8f,
                  letterSpacingSp = 0.6f,
                ).sp

              val renderShipNameAndResonanceHeader: @Composable () -> Unit = {
                val shipHeaderInteraction = remember { MutableInteractionSource() }
                Column(
                  modifier =
                    Modifier.widthIn(min = 156.dp, max = stageControlWidthDp + 20.dp)
                      .clickable(interactionSource = shipHeaderInteraction, indication = null) { openHangarForChargedHull() }
                      .testTag("hub_left_flank_ship_panel"),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Text(
                    text = hangarPrimaryStat,
                    color = Color.White,
                    fontSize = leftStageTitleSp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.0.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    modifier = Modifier.testTag("hub_charged_ship_name"),
                  )
                  Row(
                    modifier = Modifier.testTag("hub_charged_ship_telemetry"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                  ) {
                    HubContrastIconBadge(
                      badgeSizeDp = 22.dp,
                      borderColor = Color(0x55FFD700),
                    ) {
                      ResonanceCrestIcon(sizeDp = 18.dp)
                    }
                    Text(
                      text = chargedShipResonanceText,
                      color = Color(0xFFFFD700),
                      fontSize = shipTelemetryFontSp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                      modifier = Modifier.testTag("hub_charged_ship_resonance_text"),
                    )
                    Text(
                      text = "•",
                      color = Color(0x8894A3B8),
                      fontSize = shipTelemetryFontSp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                    Text(
                      text = chargedShipCombatRatioText,
                      color = Color(0xFFE0F2FE),
                      fontSize = shipTelemetryFontSp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                      modifier = Modifier.testTag("hub_charged_ship_combat_ratio_text"),
                    )
                  }
                }
              }

              val renderOverwatchRingWithIntel: @Composable (Dp) -> Unit = { portalDiameterDp ->
                val intelInnerDiameterDp = (portalDiameterDp * 0.86f).coerceIn(264.dp, 312.dp)
                val compactIntelRing = portalDiameterDp < 350.dp
                Box(
                  modifier = Modifier.size(portalDiameterDp).aspectRatio(1f).clip(CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  renderOverwatchAperture(
                    Modifier.matchParentSize()
                      .aspectRatio(1f)
                      .clip(CircleShape)
                      .zIndex(2f)
                      .testTag("hub_overwatch_portal_ring")
                      .then(
                        if (hubTutorialStep in listOf(1, 2, 4)) {
                          Modifier.border(
                            2.dp,
                            Color(0xFFFFD700).copy(alpha = tutorialPulseAlpha),
                            CircleShape,
                          )
                        } else Modifier
                      ),
                  )

                  // In-Ring Rift Intel Overlay + Intel-Gated ENTER RIFT Button (hidden by default; opens on tapping top-right Rift name)
                  androidx.compose.animation.AnimatedVisibility(
                    visible = showInRingRiftIntel,
                    enter = fadeIn(tween(180, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(150, easing = FastOutSlowInEasing)),
                    modifier =
                      Modifier.align(Alignment.Center)
                        .size(intelInnerDiameterDp)
                        .zIndex(3f),
                  ) {
                    Column(
                      modifier =
                        Modifier.fillMaxSize()
                          .clip(CircleShape)
                          .background(Color(0xEB040B16))
                          .border(1.2.dp, Color(0xAA00F5D4), CircleShape)
                          .clickable { showInRingRiftIntel = false }
                          .padding(
                            horizontal = if (compactIntelRing) 26.dp else 30.dp,
                            vertical = if (compactIntelRing) 14.dp else 18.dp,
                          )
                          .testTag("hub_in_ring_rift_intel_overlay"),
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(if (compactIntelRing) 4.dp else 5.dp, Alignment.CenterVertically),
                    ) {
                      Text(
                        text = "RIFT INTEL • $modeHeaderLine",
                        color = Color(0xFF00F5D4),
                        fontSize = if (compactIntelRing) 10.6.sp else 11.8.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                      )
                      Text(
                        text = shortRiftObjective,
                        color = Color(0xFFF1F5F9),
                        fontSize = if (compactIntelRing) 10.2.sp else 11.2.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        lineHeight = if (compactIntelRing) 12.6.sp else 14.0.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                        modifier = Modifier.fillMaxWidth(0.90f).testTag("hub_in_ring_rift_intel_objective"),
                      )

                      Row(
                        modifier = Modifier.fillMaxWidth(0.84f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Column(
                          modifier =
                            Modifier.weight(1f)
                              .clip(RoundedCornerShape(8.dp))
                              .background(Color(0xE00A1525))
                              .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                              .padding(horizontal = 4.dp, vertical = 4.dp)
                              .testTag("hub_in_ring_intel_pilots"),
                          horizontalAlignment = Alignment.CenterHorizontally,
                          verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                          Text(
                            text = "LIVE PILOTS",
                            color = Color(0xFFE2E8F0),
                            fontSize = if (compactIntelRing) 9.2.sp else 10.2.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                          )
                          Text(
                            text = "$inRingPilotCount",
                            color = if (inRingPilotCount > 0) Color(0xFF38BDF8) else Color(0xFFE2E8F0),
                            fontSize = if (compactIntelRing) 12.8.sp else 14.0.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                        Column(
                          modifier =
                            Modifier.weight(1f)
                              .clip(RoundedCornerShape(8.dp))
                              .background(Color(0xE00A1525))
                              .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                              .padding(horizontal = 4.dp, vertical = 4.dp)
                              .testTag("hub_in_ring_intel_ship_res"),
                          horizontalAlignment = Alignment.CenterHorizontally,
                          verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                          Text(
                            text = hangarPrimaryStat,
                            color = Color(0xFFE2E8F0),
                            fontSize = if (compactIntelRing) 9.2.sp else 10.2.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                          )
                          Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                          ) {
                            ResonanceCrestIcon(sizeDp = if (compactIntelRing) 10.dp else 11.dp)
                            Text(
                              text = chargedShipResonanceText,
                              color = Color(0xFFFFD700),
                              fontSize = if (compactIntelRing) 12.6.sp else 13.8.sp,
                              fontWeight = FontWeight.Black,
                              fontFamily = FontFamily.Monospace,
                              maxLines = 1,
                              softWrap = false,
                              overflow = TextOverflow.Ellipsis,
                            )
                          }
                        }
                      }

                      val activePilotRosterPreview =
                        if (overwatchMatchedPilots.isNotEmpty()) {
                          overwatchMatchedPilots.take(3).joinToString(" • ") { it.callsign }
                        } else {
                          "OPEN SECTOR • READY TO DEPLOY"
                        }
                      Text(
                        text = activePilotRosterPreview,
                        color = Color(0xFFCBD5E1),
                        fontSize = if (compactIntelRing) 9.2.sp else 10.2.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(0.84f),
                      )

                      // Intel-Gated ENTER RIFT Button (>= 48dp touch target, surfaced strictly inside Overwatch ring while Intel is open)
                      Box(
                        modifier =
                          Modifier.minimumInteractiveComponentSize()
                            .width(168.dp)
                            .height(48.dp)
                            .clickable {
                              showInRingRiftIntel = false
                              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                              onChangeSideBayMode(RiftHubSideBayMode.GAME_MODES_BAY)
                            }
                            .testTag("nexus_node_convergence_gate"),
                        contentAlignment = Alignment.Center,
                      ) {
                        Row(
                          modifier =
                            Modifier.fillMaxSize()
                              .cockpitReticleSurface(
                                accent = Color(0xFFFFD700),
                                isSelected = true,
                                drawCornerTicks = true,
                                featherAlpha = 0.88f,
                                angleTopCornersInward = true,
                              )
                              .padding(horizontal = 8.dp, vertical = 4.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                        ) {
                          FluxToroidIcon(sizeDp = 15.dp)
                          Text(
                            text = "ENTER RIFT",
                            color = Color.White,
                            fontSize = inRingEnterRiftLabelSp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.6.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                          )
                        }
                      }
                    }
                  }
                }
              }

              val helmClearTopInStageDp =
                (topLeftHelmHitbox.bottomDp - hubTopBarHeightDp.value + 4f).coerceAtLeast(6f)
              val phoneBottomDockClearDp = 22f
              if (isWidescreenPhoneStage) {
                // WIDESCREEN PHONE STAGE: Larger outward-shifted Tap-to-Hangar Ship (Left) | Clean Open Middle Ship Header | Integrated Overwatch Aperture (Right)
                Box(modifier = Modifier.fillMaxSize()) {
                  val maxShipClearHeightDp =
                    (stageBodyMaxHeightDp.value - helmClearTopInStageDp - phoneBottomDockClearDp).coerceAtLeast(192f)
                  val phoneShipSizeDp = minOf(phoneStageMetrics.shipSizeDp, maxShipClearHeightDp)
                  val maxShipTopY =
                    (stageBodyMaxHeightDp.value - phoneShipSizeDp - phoneBottomDockClearDp)
                      .coerceAtLeast(helmClearTopInStageDp)
                  val availableVerticalSpanDp =
                    (stageBodyMaxHeightDp.value - helmClearTopInStageDp - phoneBottomDockClearDp)
                      .coerceAtLeast(phoneShipSizeDp)
                  val centeredInSafeBandY =
                    helmClearTopInStageDp + (availableVerticalSpanDp - phoneShipSizeDp) * 0.5f
                  val shipTopY =
                    centeredInSafeBandY.coerceIn(helmClearTopInStageDp.coerceAtMost(maxShipTopY), maxShipTopY)
                  Box(
                    modifier =
                      Modifier.offset(
                        x = phoneStageMetrics.shipLeftDp.dp,
                        y = shipTopY.dp,
                      )
                        .size(phoneShipSizeDp.dp)
                        .then(
                          if (hubTutorialStep in listOf(2, 3, 4, 6)) {
                            Modifier.cockpitReticleSurface(
                              accent = Color(0xFFFFD700).copy(alpha = tutorialPulseAlpha),
                              isSelected = true,
                              drawCornerTicks = false,
                              featherAlpha = 0.0f,
                            )
                          } else Modifier
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    TwinStageChargedShipShowcaseCard(
                      modifier = Modifier.fillMaxSize(),
                      shipId = hangarIndicatedShipId,
                      trimStyleOverride = equippedChargedTrim,
                      maxShipSizeDp = phoneShipSizeDp.dp,
                      onClickOpenHangar = openHangarForChargedHull,
                    )
                  }

                  // Open Middle Readout Column: Charged Ship Name + Resonance / NNN / NNN cleanly centered (tapping ship or bottom-dock HANGAR opens Hangar)
                  Column(
                    modifier =
                      Modifier.offset(x = phoneStageMetrics.middleColLeftDp.dp)
                        .width(phoneStageMetrics.middleColWidthDp.dp)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp)
                        .testTag("hub_phone_middle_controls_column"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                  ) {
                    renderShipNameAndResonanceHeader()
                  }

                  Box(
                    modifier =
                      Modifier.offset(
                        x = phoneStageMetrics.portalLeftDp.dp,
                        y = phoneStageMetrics.portalTopDp.dp,
                      )
                        .size(phoneStageMetrics.portalDiameterDp.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    renderOverwatchRingWithIntel(phoneStageMetrics.portalDiameterDp.dp)
                  }
                }
              } else {
                // SQUARER 8.8-INCH TABLET STAGE: Clean Left Open Viewport (Ship Name Above + Larger Outward-Shifted Tap-to-Hangar Ship) | Integrated Overwatch Aperture (Right)
                Box(modifier = Modifier.fillMaxSize()) {
                  val fallbackPortalDia =
                    minOf(stageBodyMaxWidthDp.value * 0.44f, stageBodyMaxHeightDp.value - 24f).coerceIn(280f, 360f)
                  val tabletPortalDia = integratedOverwatchMetrics?.portalDiameterDp ?: fallbackPortalDia
                  val tabletPortalLeft =
                    integratedOverwatchMetrics?.portalLeftDp
                      ?: (stageBodyMaxWidthDp.value * 0.50f + (stageBodyMaxWidthDp.value * 0.50f - fallbackPortalDia) * 0.5f)
                  val tabletPortalTop =
                    integratedOverwatchMetrics?.portalTopInStageDp
                      ?: ((stageBodyMaxHeightDp.value - fallbackPortalDia) * 0.5f).coerceAtLeast(8f)
                  val leftViewportStartDp = 16.dp
                  val leftViewportWidthDp =
                    (minOf(
                      integratedOverwatchMetrics?.outerRingLeftDp ?: (stageBodyMaxWidthDp.value * 0.50f),
                      stageBodyMaxWidthDp.value * 0.50f,
                    ) - 20f)
                      .coerceAtLeast(360f)
                      .dp
                  val tabletShipSlotHeightDp = (stageBodyMaxHeightDp - 104.dp).coerceIn(220.dp, 316.dp)

                  Column(
                    modifier =
                      Modifier.offset(x = leftViewportStartDp)
                        .width(leftViewportWidthDp)
                        .fillMaxHeight()
                        .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 18.dp)
                        .then(
                          if (hubTutorialStep in listOf(2, 3, 4, 6)) {
                            Modifier.cockpitReticleSurface(
                              accent = Color(0xFFFFD700).copy(alpha = tutorialPulseAlpha),
                              isSelected = true,
                              drawCornerTicks = false,
                              featherAlpha = 0.0f,
                            )
                          } else Modifier
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                  ) {
                    renderShipNameAndResonanceHeader()
                    BoxWithConstraints(
                      modifier =
                        Modifier.fillMaxWidth()
                          .height(tabletShipSlotHeightDp),
                      contentAlignment = Alignment.Center,
                    ) {
                      val tabletShipMetrics =
                        remember(maxWidth, maxHeight, aspect) {
                          HubResponsiveStageLayout.computeTabletShipMetrics(
                            columnWidthDp = maxWidth.value,
                            slotHeightDp = maxHeight.value,
                            screenAspect = aspect,
                          )
                        }
                      TwinStageChargedShipShowcaseCard(
                        modifier =
                          Modifier.offset(x = (-tabletShipMetrics.outwardShiftDp).dp)
                            .size(tabletShipMetrics.shipSizeDp.dp),
                        shipId = hangarIndicatedShipId,
                        trimStyleOverride = equippedChargedTrim,
                        maxShipSizeDp = tabletShipMetrics.shipSizeDp.dp,
                        onClickOpenHangar = openHangarForChargedHull,
                      )
                    }
                  }

                  Box(
                    modifier =
                      Modifier.offset(
                        x = tabletPortalLeft.dp,
                        y = tabletPortalTop.dp,
                      )
                        .size(tabletPortalDia.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    renderOverwatchRingWithIntel(tabletPortalDia.dp)
                  }
                }
              }
            }

            // 3. EDGE-TO-EDGE UNIFIED 5-BUTTON BOTTOM HUB DOCK: RESONANCE | HANGAR | SQUADRON | SYNDICATES | SUBSPACE COMMS
            HubFiveButtonBottomDock(
              isTabletDeck = isTabletDeck,
              stageHeightDp = safeH,
              useMinimalFallback = !hasActiveIntegratedOverwatchFrame,
              resonanceSubtitle =
                if (claimableDirectives > 0) "$formattedLiveResonance (+$claimableDirectives)"
                else formattedLiveResonance,
              accountCombatRatioText = accountCombatRatioText,
              resonanceHighlighted = focusedOrbitalIndex == 2 || claimableDirectives > 0,
              hangarSubtitle = hangarPrimaryStat,
              hangarHighlighted = focusedOrbitalIndex == 1 || hasChargedShip,
              squadronSubtitle = "${maxOf(strikeWingOnlineCount, armadaCount).coerceIn(1, 5)}/5 PILOTS",
              squadronHighlighted = strikeWingOnlineCount > 1,
              squadronOnline = strikeWingOnlineCount > 0,
              syndicateSubtitle = if (hasRealHubSyndicate) cleanSyndicateDisplayTitle else "JOIN / CREATE",
              syndicateHighlighted = hasRealHubSyndicate && syndicateOnlineCount > 0,
              commsSubtitle = commsStatusSubtitle,
              unreadCommsCount = unreadCommsCount,
              commsHighlighted = focusedOrbitalIndex == 3 || unreadCommsCount > 0,
              onOpenResonance = {
                onChangeSideBayMode(RiftHubSideBayMode.CONDUIT_BAY)
                onChangeOverwatchPrompt(OverwatchCircularPrompt.ResonanceLeaderboard)
              },
              onOpenHangar = openHangarForChargedHull,
              onOpenSquadron = { onChangeSideBayMode(RiftHubSideBayMode.SQUADRON_BAY) },
              onOpenSyndicates = onClickSyn,
              onOpenComms = { onSelectNode(3, NexusCoreNode.SUBSPACE_COMMS) },
            )
          }

          // Top-Left Full-Button Helm Systems Hitbox (mounted at root zIndex(6f) above top bar & stage so the entire
          // visible v5 gear/rift icon — including its lower half below y=86px and outer curved-phone corner — is clickable)
          val helmCornerHitboxShape = remember { RoundedCornerShape(bottomEnd = 24.dp) }
          val helmCornerInteraction = remember { MutableInteractionSource() }
          Box(
            modifier =
              Modifier.offset(x = topLeftHelmHitbox.leftDp.dp, y = topLeftHelmHitbox.topDp.dp)
                .zIndex(6f)
                .minimumInteractiveComponentSize()
                .width(topLeftHelmHitbox.widthDp.dp)
                .height(topLeftHelmHitbox.heightDp.dp)
                .clip(helmCornerHitboxShape)
                .semantics {
                  contentDescription = "Helm Systems"
                  role = Role.Button
                }
                .clickable(interactionSource = helmCornerInteraction, indication = null) {
                  showInRingRiftIntel = false
                  onSelectNode(7, NexusCoreNode.HELM_SYSTEMS)
                }
                .then(
                  if (!hasActiveIntegratedOverwatchFrame) {
                    // Low Graphics procedural fallback: calm circular gear/rift emblem centered on the corner button
                    Modifier.drawWithCache {
                      val cx = topLeftHelmHitbox.iconCenterXDp.dp.toPx()
                      val cy = topLeftHelmHitbox.iconCenterYDp.dp.toPx()
                      val outerR = topLeftHelmHitbox.iconRadiusDp.dp.toPx().coerceAtMost(minOf(size.width, size.height) * 0.42f)
                      val innerR = outerR * 0.44f
                      val toothInnerR = outerR * 0.80f
                      val toothOuterR = outerR * 0.96f
                      val ringColor =
                        if (hubAccentPalette.isDynamicActive) hubAccentPalette.bulkheadSecondaryBevelColor.copy(alpha = 0.84f)
                        else Color(0xCC38BDF8)
                      val fillColor = Color(0xCC091322)
                      val ringStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                      val toothStroke = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round)
                      val toothStarts =
                        Array(8) { idx ->
                          val rad = idx * (kotlin.math.PI / 4.0)
                          Offset(
                            x = cx + (kotlin.math.cos(rad) * toothInnerR).toFloat(),
                            y = cy + (kotlin.math.sin(rad) * toothInnerR).toFloat(),
                          )
                        }
                      val toothEnds =
                        Array(8) { idx ->
                          val rad = idx * (kotlin.math.PI / 4.0)
                          Offset(
                            x = cx + (kotlin.math.cos(rad) * toothOuterR).toFloat(),
                            y = cy + (kotlin.math.sin(rad) * toothOuterR).toFloat(),
                          )
                        }
                      onDrawBehind {
                        drawCircle(color = fillColor, radius = outerR, center = Offset(cx, cy))
                        drawCircle(color = ringColor, radius = outerR, center = Offset(cx, cy), style = ringStroke)
                        drawCircle(color = ringColor.copy(alpha = 0.72f), radius = innerR, center = Offset(cx, cy), style = ringStroke)
                        for (i in 0 until 8) {
                          drawLine(
                            color = ringColor,
                            start = toothStarts[i],
                            end = toothEnds[i],
                            strokeWidth = toothStroke.width,
                            cap = StrokeCap.Round,
                          )
                        }
                      }
                    }
                  } else {
                    Modifier
                  }
                )
                .testTag("nexus_node_helm_systems"),
            contentAlignment = Alignment.Center,
          ) {}
        }
      } else {
      // SUB-BAYS: UNIFIED HUB-MATCHED RAIL, RECESSED STAGE & DOCK LAYOUT WITH LOCKED PRIMARY BUTTON ANCHORS (EXCLUDING SUBSPACE COMMS)
      val subBayEquippedTrim =
        remember(hangarIndicatedShipId, currentUserId, hangarCosmeticRefreshNonce) {
          localPrefs
            .getEquippedShipCosmeticId("HULL_TRIM", hangarIndicatedShipId, currentUserId.ifBlank { null })
            .coerceIn(0, 5)
        }
      val subBayAccentPalette =
        remember(
          hangarIndicatedShipId,
          subBayEquippedTrim,
          HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled,
          RiftCodex.customShip9Spec.accentColorHex,
        ) {
          HubDynamicHudAccentPolicy.resolveHubAccentPalette(
            shipId = hangarIndicatedShipId,
            trimStyleId = subBayEquippedTrim,
            dynamicEnabled = HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled,
          )
        }
      val subBayStageRimColor =
        if (subBayAccentPalette.isDynamicActive) subBayAccentPalette.bulkheadSecondaryBevelColor.copy(alpha = 0.56f)
        else Color(0x66475569)
      val subBayStageShape = remember { RoundedCornerShape(10.dp) }
      val subBayStageBackdropBrush =
        remember {
          Brush.verticalGradient(
            listOf(Color(0xDE07101F), Color(0xE8050B16), Color(0xEE030710))
          )
        }

      // 1. CIRCULAR OVERWATCH CENTERPIECE (Elevated above wing inner chords so touch gestures stay 100% unobstructed)
      renderOverwatchAperture(
        Modifier.align(Alignment.Center)
          .zIndex(2f)
          .size(overwatchStageDiameterDp)
          .then(
            if (hubTutorialStep in listOf(1, 2, 4)) {
              Modifier.border(
                2.dp,
                Color(0xFFFFD700).copy(alpha = tutorialPulseAlpha),
                CircleShape,
              )
            } else Modifier
          ),
      )

      // 2. PORT FLANKING 3D COCKPIT WING (Unified recessed Hub stage container; existing buttons stay locked)
      HubDigitizingScanlineBox(
        modifier =
          Modifier.align(Alignment.CenterStart)
            .zIndex(1f)
            .padding(start = outerPadH)
            .width(wingWidthDp)
            .fillMaxHeight()
            .clip(subBayStageShape)
            .background(subBayStageBackdropBrush, subBayStageShape)
            .border(1.dp, subBayStageRimColor, subBayStageShape)
            .padding(1.dp)
            .testTag("hub_unified_port_wing_stage")
            .then(
              if (hubTutorialStep in listOf(2, 3, 4, 6)) {
                Modifier.cockpitReticleSurface(
                  accent = Color(0xFFFFD700).copy(alpha = tutorialPulseAlpha),
                  isSelected = true,
                  drawCornerTicks = true,
                  featherAlpha = 0.0f,
                )
              } else Modifier
            ),
        scanProgress = digitizeScanProgress.value,
        isRightSide = false,
        isDragging = false,
      ) {
        AnimatedContent(
          targetState = sideBayMode,
          modifier = Modifier.fillMaxSize(),
          transitionSpec = {
            (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                scaleIn(initialScale = 0.95f, animationSpec = tween(220, easing = FastOutSlowInEasing)))
              .togetherWith(
                fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                  scaleOut(targetScale = 0.96f, animationSpec = tween(160, easing = FastOutSlowInEasing))
              )
              .using(SizeTransform(clip = false))
          },
          label = "port_wing_digitize",
        ) { mode ->
          when (mode) {
            RiftHubSideBayMode.HUB_MAIN -> Unit
            RiftHubSideBayMode.HANGAR_BAY -> {
              val activeInspectedShipId =
                when (val ep = effectiveOverwatchPrompt) {
                  is OverwatchCircularPrompt.ShipInspect -> ep.shipId
                  is OverwatchCircularPrompt.SingleStatCompare -> ep.focusShipId
                  else -> selectedHangarShipId
                }.coerceIn(1, 10)
              val uidOrNull = currentUserId.ifBlank { null }
              val skinByShip =
                remember(uidOrNull, hangarCosmeticRefreshNonce) {
                  IntArray(11) { sid ->
                    if (sid in 1..10) localPrefs.getEquippedShipCosmeticId("HULL_TRIM", sid, uidOrNull) else 0
                  }
                }
              HangarLeftRosterBay(
                ships = remember(customShipRev) { RiftCodex.getAllTenShips() },
                isTabletDeck = isTabletDeck,
                wingStackGap = wingStackGap,
                chargedShipId = chargedShipId,
                bestShipId = resolvedBestShipId,
                selectedShipId = activeInspectedShipId,
                activeCustomSlotName = activeCustomSlot.customName,
                shipSpinDeg = shipSpinDeg,
                fluxOrbitRad = fluxOrbitRad,
                shipResonanceFor = { resolveLocalShipResonance(it) },
                skinForShip = { sid -> skinByShip.getOrElse(sid.coerceIn(1, 10)) { 0 } },
                onTapShip = { shipId ->
                  selectedHangarShipId = shipId.coerceIn(1, 10)
                  hangarPreviewSkinId = null
                  hangarPreviewFinisherId = null
                  hangarPreviewHaloId = null
                  hangarCosmeticBanner = null
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.ShipInspect(
                      shipId = shipId.coerceIn(1, 10),
                      cosmeticRevision = hangarCosmeticRefreshNonce,
                    )
                  )
                },
                compareShipIds = compareShipIds,
                onOpenCompare = { openCompareInOverwatch() },
              )
            }
            RiftHubSideBayMode.RIFT_FRAME_BAY -> {
              RiftFrameLoadoutSideBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                activeCustomSlot = activeCustomSlot,
                activeCustomSlotId = activeCustomSlotId,
                liveResonance = liveResonance,
                pointBudget = pointBudget.coerceAtLeast(100),
                localPrefs = localPrefs,
                currentUserId = currentUserId,
                comparePrimaryIds = comparePrimaryIds,
                compareSecondaryIds = compareSecondaryIds,
                onBackToHub = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                },
                onSelectFrameSlot = { slotId -> onUnlockOrSelectFrameSlotId(slotId) },
                onSaveCustomSlot = onSaveCustomSlot,
                onPreviewWeaponStage = { infoPrompt ->
                  onChangeOverwatchPrompt(infoPrompt)
                },
                onInspectWeapon = { isPri, wid ->
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.WeaponInspect(
                      isPrimary = isPri,
                      weaponId = wid,
                      sourceShipId = 10,
                      allowInstall = true,
                    )
                  )
                },
                onOpenWeaponCompare = { isPri ->
                  openWeaponCompareInOverwatch(isPri)
                },
                onOpenFrameRenamePrompt = {
                  frameRenameDraft = activeCustomSlot.customName.ifBlank { activeCustomSlotId }
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.FrameSlotRename(activeCustomSlotId, frameRenameDraft)
                  )
                },
              )
            }
            RiftHubSideBayMode.SQUADRON_BAY -> {
              SquadronLeftPilotListBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                filter = squadronFilter,
                onSelectFilter = onSelectSquadronFilter,
                sortMode = squadronSort,
                onToggleSort = onToggleSquadronSort,
                pilots = filteredSquadronPilots,
                selectedPilotUid = activeInspectedPilot?.uid.orEmpty(),
                squadronStatusBanner = squadronStatusBanner,
                onBackToHub = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                },
                onBroadcastLfg = onPostStrikeWingInvite,
                onAddFriendCallsign = onAddOnlinePilotFriend,
                onTapPilot = { pilotItem ->
                  onSelectSquadronPilotUid(pilotItem.uid)
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.PilotInspect(pilotItem))
                },
              )
            }
            RiftHubSideBayMode.SYNDICATE_BAY -> {
              SyndicateLeftDirectoryBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                currentTag = syndicateTag,
                syndicateDirectory = syndicateDirectory,
                syndicateWarRecord = syndicateWarRecord,
                statusMessage = syndicateStatusMessage,
                callsign = callsign,
                lobbyMessages = lobbyMessages,
                onAcceptSyndicateInvite = { invTag, invName ->
                  val uidOrNull = currentUserId.ifBlank { null }
                  val isDrifter = !isGoogleAuthenticated || localPrefs.isGuestBypassEnabled()
                  val lockDays = localPrefs.getRemainingSyndicateLockDays(uid = uidOrNull)
                  when {
                    isDrifter -> {
                      onChangeOverwatchPrompt(
                        OverwatchCircularPrompt.InfoStageInspect(
                          kicker = "SYNDICATE CITADEL",
                          title = "GOOGLE SIGN-IN REQUIRED",
                          badge = "DRIFTER",
                          summary =
                            "Drifter pilots cannot join or charter Syndicates. Sign in with a verified Google account to accept invitations to [$invTag].",
                          tacticalNote = "Use Switch Account inside Pilot Dossier or Helm Systems to sign in.",
                          accentHex = 0xFFFACC15L,
                          primaryActionLabel = "",
                          onPrimaryAction = null,
                        )
                      )
                    }
                    lockDays > 0 -> {
                      val remainingFmt = localPrefs.getRemainingSyndicateLockFormatted(uid = uidOrNull)
                      onChangeOverwatchPrompt(
                        OverwatchCircularPrompt.InfoStageInspect(
                          kicker = "SYNDICATE ALLEGIANCE LOCK",
                          title = "COOLDOWN ACTIVE",
                          badge = remainingFmt.uppercase(Locale.US),
                          summary =
                            "Your pilot allegiance is currently locked ($remainingFmt remaining) before you can join [$invTag] $invName.",
                          tacticalNote = "The 15-day allegiance lock prevents rapid faction hopping during Syndicate Wars.",
                          accentHex = 0xFFFB7185L,
                          primaryActionLabel = "",
                          onPrimaryAction = null,
                        )
                      )
                    }
                    else -> {
                      val matched =
                        syndicateDirectory.firstOrNull { it.tag.equals(invTag, ignoreCase = true) }
                          ?: SyndicateInfo(
                            id = invTag.lowercase(Locale.US),
                            tag = invTag,
                            name = invName,
                            memberCount = 1,
                            isCustom = true,
                          )
                      onJoinOfficialSyndicate(matched)
                    }
                  }
                },
                onBackToHub = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                },
                onInspectSyndicate = { syn ->
                  val isCurrent = syndicateTag.isNotBlank() && syn.tag.equals(syndicateTag, ignoreCase = true)
                  val uidOrNull = currentUserId.ifBlank { null }
                  val isDrifter = !isGoogleAuthenticated || localPrefs.isGuestBypassEnabled()
                  val lockDays = localPrefs.getRemainingSyndicateLockDays(uid = uidOrNull)
                  when {
                    !isCurrent && isDrifter -> {
                      onChangeOverwatchPrompt(
                        OverwatchCircularPrompt.InfoStageInspect(
                          kicker = "SYNDICATE CITADEL",
                          title = "[${syn.tag.uppercase(Locale.US)}] ${syn.name.uppercase(Locale.US)}",
                          badge = "SIGN-IN REQUIRED",
                          summary =
                            "${syn.memberCount.coerceAtLeast(1)} PILOTS • ${String.format(Locale.US, "%,d", syn.combinedBounty.coerceAtLeast(0L))} RESONANCE. Drifter pilots must sign in with Google to enlist in a Syndicate.",
                          tacticalNote = syn.motto.ifBlank { "Sign in with Google via Pilot Dossier or Helm Systems." },
                          accentHex = 0xFFFACC15L,
                          primaryActionLabel = "",
                          onPrimaryAction = null,
                        )
                      )
                    }
                    !isCurrent && lockDays > 0 -> {
                      val remainingFmt = localPrefs.getRemainingSyndicateLockFormatted(uid = uidOrNull)
                      onChangeOverwatchPrompt(
                        OverwatchCircularPrompt.InfoStageInspect(
                          kicker = "SYNDICATE ALLEGIANCE LOCK",
                          title = "[${syn.tag.uppercase(Locale.US)}] ${syn.name.uppercase(Locale.US)}",
                          badge = remainingFmt.uppercase(Locale.US),
                          summary =
                            "${syn.memberCount.coerceAtLeast(1)} PILOTS • ${String.format(Locale.US, "%,d", syn.combinedBounty.coerceAtLeast(0L))} RESONANCE. Allegiance transfer unlocks in $remainingFmt.",
                          tacticalNote = syn.motto.ifBlank { "15-day allegiance lock active between Syndicate transfers." },
                          accentHex = 0xFFFB7185L,
                          primaryActionLabel = "",
                          onPrimaryAction = null,
                        )
                      )
                    }
                    else -> {
                      onChangeOverwatchPrompt(
                        OverwatchCircularPrompt.ActionConfirm(
                          kicker = "SYNDICATE CITADEL",
                          title = "[${syn.tag.uppercase(Locale.US)}] ${syn.name.uppercase(Locale.US)}",
                          subtitle =
                            "${syn.memberCount.coerceAtLeast(1)} PILOTS • ${String.format(Locale.US, "%,d", syn.combinedBounty.coerceAtLeast(0L))} RESONANCE\n${syn.motto.ifBlank { "Sector Syndicate" }}",
                          confirmLabel = if (isCurrent) "LEAVE" else "JOIN",
                          accentHex = if (isCurrent) 0xFFFB7185L else 0xFFFFD700L,
                          onConfirm = {
                            if (isCurrent) onLeaveCurrentSyndicate() else onJoinOfficialSyndicate(syn)
                          },
                        )
                      )
                    }
                  }
                },
              )
            }
            RiftHubSideBayMode.GAME_MODES_BAY -> {
              fun buildModeInspectPrompt(
                mode: RankedGameMode,
                bracket: Int,
                canDeploy: Boolean,
                warFormat: RankedGameMode = selectedSyndicateWarFormat,
              ): OverwatchCircularPrompt.InfoStageInspect {
                val effectiveCanDeploy =
                  if (mode == RankedGameMode.SYNDICATE_WARS) syndicateWarsGate.isUnlocked else canDeploy
                val bracketOptions =
                  when (mode) {
                    RankedGameMode.RIFT_SKIRMISH -> listOf(2, 3, 4, 5)
                    RankedGameMode.RIFT_CONTROL,
                    RankedGameMode.FRACTURE,
                    RankedGameMode.RIFT_IGNITION -> listOf(3, 5, 10)
                    RankedGameMode.SYNDICATE_WARS ->
                      if (effectiveCanDeploy) listOf(3, 5, 10) else emptyList()
                    else -> emptyList()
                  }
                val resolvedBracket =
                  when {
                    bracketOptions.isNotEmpty() && bracket in bracketOptions -> bracket
                    mode == RankedGameMode.RIFT_SKIRMISH -> 3
                    mode == RankedGameMode.RIFT_CONTROL ||
                      mode == RankedGameMode.SYNDICATE_WARS ||
                      mode == RankedGameMode.FRACTURE ||
                      mode == RankedGameMode.RIFT_IGNITION -> 5
                    else -> bracket
                  }
                val modeSummary =
                  when (mode) {
                    RankedGameMode.SECTOR_CONVERGENCE ->
                      "Open free-for-all sector dogfighting anchored by the central 5x Rift Station Sanctuary. Build per-ship and overall Live Resonance across 60-minute sector cycles."
                    RankedGameMode.FLUX_CORE ->
                      "Capture and hold the golden Flux Core Singularity Orb in the center of the sector to earn continuous Live Resonance while defending against rival pilots and Squadrons."
                    RankedGameMode.RIFT_SKIRMISH ->
                      "${resolvedBracket}v${resolvedBracket} Squadron team battles matched against the closest-Resonance opponent squad within a strict 15-second matchmaking window."
                    RankedGameMode.RIFT_CONTROL ->
                      "${resolvedBracket}v${resolvedBracket} dual-ring territory control over Alpha and Omega beacons. No Sanctuary is active—rotations, Stasis Domes and Repulsor Rifts decide victory."
                    RankedGameMode.STASIS_BREACH ->
                      "Eliminated pilots are detained in the rival Stasis Vault. Crack the enemy Stasis Vault shield to trigger a team-wide breakout or sweep all opposing pilots."
                    RankedGameMode.SYNDICATE_WARS ->
                      if (effectiveCanDeploy) {
                        "${resolvedBracket}v${resolvedBracket} chartered [${syndicateWarsGate.syndicateTag}] Syndicate War (${syndicateWarFormatShortLabel(warFormat)} format) with ${syndicateWarsGate.sameSyndicateSquadronCount} same-Syndicate Squadron pilots ready."
                      } else {
                        "Syndicate Wars requires at least 2 same-Syndicate pilots in your Squadron with zero outside members."
                      }
                    RankedGameMode.FRACTURE ->
                      "${resolvedBracket}v${resolvedBracket} battle across a ruined concentric-ring Rift Station with linked North/South Phase Rifts and a contested center ring granting +35% Flux recharge to the holding team."
                    RankedGameMode.RIFT_IGNITION ->
                      "${resolvedBracket}v${resolvedBracket} Best-of-5 station core assault with 90-second alternating Attack and Defense rounds, counter-rotating ring barriers, and directional Flux Core hockey passes."
                  }
                val modeAccentHex =
                  when (mode) {
                    RankedGameMode.SECTOR_CONVERGENCE -> 0xFF00F5D4L
                    RankedGameMode.FLUX_CORE -> 0xFFFACC15L
                    RankedGameMode.RIFT_SKIRMISH -> 0xFF38BDF8L
                    RankedGameMode.RIFT_CONTROL -> 0xFF34D399L
                    RankedGameMode.STASIS_BREACH -> 0xFFC084FCL
                    RankedGameMode.SYNDICATE_WARS -> 0xFFFB7185L
                    RankedGameMode.FRACTURE -> 0xFF2DD4BFL
                    RankedGameMode.RIFT_IGNITION -> 0xFFF59E0BL
                  }
                return OverwatchCircularPrompt.InfoStageInspect(
                  kicker = if (mode == RankedGameMode.SYNDICATE_WARS) "SYNDICATE WARFARE" else "RANKED GAME MODE",
                  title = mode.title.uppercase(Locale.US),
                  badge =
                    when {
                      mode == RankedGameMode.SYNDICATE_WARS && !effectiveCanDeploy -> "SQUADRON LOCKED"
                      mode == RankedGameMode.SYNDICATE_WARS ->
                        "${syndicateWarFormatShortLabel(warFormat)} • ${resolvedBracket}V${resolvedBracket}"
                      bracketOptions.isNotEmpty() -> "${resolvedBracket}V${resolvedBracket}"
                      else -> "OPEN SECTOR"
                    },
                  summary = modeSummary,
                  tacticalNote =
                    if (!effectiveCanDeploy) syndicateWarsGate.reason
                    else "Tap ENTER RIFT >> below to launch immediately with 100-Point hull parity.",
                  accentHex = modeAccentHex,
                  showStationPreview =
                    mode == RankedGameMode.SECTOR_CONVERGENCE || mode == RankedGameMode.FLUX_CORE,
                  codexModeIndex = rankedModeEmblemIndex(mode),
                  modeInspectTarget = mode,
                  modeBracketOptions = bracketOptions,
                  selectedModeBracket = resolvedBracket,
                  onSelectModeBracket =
                    if (bracketOptions.isNotEmpty()) {
                      { nextSize ->
                        when (mode) {
                          RankedGameMode.RIFT_SKIRMISH -> onSelectSkirmishBracket(nextSize)
                          RankedGameMode.RIFT_CONTROL,
                          RankedGameMode.FRACTURE,
                          RankedGameMode.RIFT_IGNITION -> onSelectRiftControlBracket(nextSize)
                          RankedGameMode.SYNDICATE_WARS -> onSelectSyndicateWarBracket(nextSize)
                          else -> Unit
                        }
                        onChangeOverwatchPrompt(buildModeInspectPrompt(mode, nextSize, effectiveCanDeploy, warFormat))
                      }
                    } else {
                      null
                    },
                  warFormatOptions =
                    if (mode == RankedGameMode.SYNDICATE_WARS && effectiveCanDeploy) {
                      SYNDICATE_WAR_FORMAT_OPTIONS
                    } else {
                      emptyList()
                    },
                  selectedWarFormat = if (mode == RankedGameMode.SYNDICATE_WARS) warFormat else null,
                  onSelectWarFormat =
                    if (mode == RankedGameMode.SYNDICATE_WARS && effectiveCanDeploy) {
                      { nextFormat ->
                        selectedSyndicateWarFormat = nextFormat
                        onChangeOverwatchPrompt(buildModeInspectPrompt(mode, resolvedBracket, true, nextFormat))
                      }
                    } else {
                      null
                    },
                  primaryActionLabel = if (effectiveCanDeploy) "ENTER RIFT >>" else "SQUADRON LOCKED",
                  primaryActionEnabled = effectiveCanDeploy,
                  primaryActionTestTag = "overwatch_mode_rift_in_btn",
                  onPrimaryAction = {
                    if (effectiveCanDeploy) {
                      if (mode == RankedGameMode.SYNDICATE_WARS) {
                        val formatBracket =
                          when (warFormat) {
                            RankedGameMode.RIFT_SKIRMISH -> resolvedBracket.coerceIn(2, 5)
                            RankedGameMode.FRACTURE,
                            RankedGameMode.RIFT_IGNITION,
                            RankedGameMode.RIFT_CONTROL -> resolvedBracket
                            RankedGameMode.STASIS_BREACH -> 10
                            else -> 0
                          }
                        onStageRanked(warFormat, formatBracket)
                      } else {
                        onStageRanked(mode, resolvedBracket)
                      }
                    }
                  },
                )
              }

              GameModesLeftRankedBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                activeRankedMode = activeRankedMode,
                selectedRankedMode = selectedActiveRiftsMode,
                onSelectRankedMode = { mode ->
                  isActiveRiftsConduitOpen = false
                  selectedActiveRiftsMode = mode
                },
                skirmishBracket = skirmishBracket,
                onSelectSkirmishBracket = onSelectSkirmishBracket,
                riftControlBracket = riftControlBracket,
                onSelectRiftControlBracket = onSelectRiftControlBracket,
                syndicateWarBracket = syndicateWarBracket,
                onSelectSyndicateWarBracket = onSelectSyndicateWarBracket,
                selectedSyndicateWarFormat = selectedSyndicateWarFormat,
                onSelectSyndicateWarFormat = { fmt -> selectedSyndicateWarFormat = fmt },
                humanPilotCountByMode = humanPilotCountByMode,
                canQueueSyndicateWars = syndicateWarsGate.isUnlocked to syndicateWarsGate.reason,
                syndicateWarsGate = syndicateWarsGate,
                isConduitOpen = isActiveRiftsConduitOpen,
                conduitCompletedCount = conduitCompletedSet.size,
                conduitOverallFloor = conduitOverallFloor,
                onOpenConduit = {
                  val firstUnfinished =
                    LocalPilotPrefs.CONDUIT_MISSIONS.firstOrNull { it.missionNumber !in conduitCompletedSet }?.missionNumber
                      ?: 1
                  selectedConduitMissionNumber = firstUnfinished
                  isActiveRiftsConduitOpen = true
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.ConduitMissionBrief(
                      missionNumber = firstUnfinished,
                      completionNonce = conduitCompletionRefreshNonce,
                    )
                  )
                },
                overwatchInstances = overwatchInstances,
                onSelectOverwatchKey = onSelectOverwatchKey,
                onBackToHub = {
                  isActiveRiftsConduitOpen = false
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                },
                onInspectMode = { mode, bracket, canDeploy ->
                  isActiveRiftsConduitOpen = false
                  selectedActiveRiftsMode = mode
                  onChangeOverwatchPrompt(
                    buildModeInspectPrompt(mode, bracket, canDeploy, selectedSyndicateWarFormat)
                  )
                },
              )
            }
            RiftHubSideBayMode.CONDUIT_BAY -> {
              ConduitLeftDirectivesBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                liveResonance = liveResonance,
                conduitTier = conduitTier,
                directives = directives,
                isSweepClaimed = localPrefs.isDailySweepBonusClaimed(currentUserId.ifBlank { null }),
                onBackToHub = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                },
                onOpenLeaderboards = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.ResonanceLeaderboard)
                },
                onClaimDirective = onClaimDailyDirectiveSlot,
                onRerollDirective = onRerollDailyDirectiveSlot,
                onClaimSweep = onClaimDailySweepBonus,
                onInspectDirective = { dir ->
                  onChangeOverwatchPrompt(buildDailyDirectiveOverwatchPrompt(dir))
                },
              )
            }
            RiftHubSideBayMode.SHARD_STORE_BAY -> {
              ShardStoreLeftTreasuryBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                shardText = shardText,
                liveResonance = liveResonance,
                activeCustomSlotId = activeCustomSlotId,
                purchaseStatusMessage = storePurchaseBanner,
                localPrefs = localPrefs,
                currentUserId = currentUserId,
                indicatedShipId = hangarIndicatedShipId,
                shipSpinDeg = shipSpinDeg,
                fluxOrbitRad = fluxOrbitRad,
                onBackToHub = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                },
                onInspectFrameB = { gate, isOwned, isSelected ->
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.InfoStageInspect(
                      kicker = "PERMANENT SHARD STORE BAY",
                      title = "${gate.slotId.uppercase(Locale.US)} • ${gate.archetypeTitle.uppercase(Locale.US)}",
                      badge =
                        when {
                          isSelected -> "ACTIVE BAY"
                          isOwned -> "OWNED"
                          else -> "${gate.shardCost} SHARDS"
                        },
                      summary =
                        "Permanent extra 100-Point Rift Frame loadout bay that stays unlocked regardless of Live Resonance fluctuations.",
                      tacticalNote =
                        "Frame C, Frame D, and Frame E are earned exclusively through active Live Resonance.",
                      accentHex = if (isSelected) 0xFF00F5D4L else 0xFFC084FCL,
                      shipId = 10,
                      primaryActionLabel =
                        when {
                          isSelected -> "OPEN RIFT FRAME >"
                          isOwned -> "SELECT BAY"
                          else -> "BUY ${gate.shardCost}"
                        },
                      onPrimaryAction = {
                        if (isSelected) {
                          onChangeSideBayMode(RiftHubSideBayMode.RIFT_FRAME_BAY)
                        } else {
                          val res = onUnlockOrSelectFrameSlotId("Frame B")
                          storePurchaseBanner = res.second
                        }
                      },
                    )
                  )
                },
                onInspectPaidSkin = { skin, isOwned, isEquipped ->
                  val skinStyleId = skin.id.coerceIn(0, 5)
                  val skinNote =
                    if (skin.shardCost <= 0L) "Standard factory equipment"
                    else "Per-ship cosmetic • Equip in Hangar"
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.InfoStageInspect(
                      kicker = "PAID SHIP SKIN",
                      title = skin.name.uppercase(Locale.US),
                      badge =
                        when {
                          isEquipped -> "EQUIPPED"
                          isOwned -> "OWNED"
                          else -> "${skin.shardCost} SHARDS"
                        },
                      summary = skin.summary,
                      tacticalNote = skinNote,
                      accentHex = if (isOwned) 0xFF00F5D4L else 0xFFFACC15L,
                      shipId = hangarIndicatedShipId,
                      previewHullSkinId = skinStyleId,
                      primaryActionLabel =
                        when {
                          isEquipped -> ""
                          isOwned -> "EQUIP"
                          else -> "BUY ${skin.shardCost}"
                        },
                      onPrimaryAction =
                        if (isEquipped) null
                        else ({
                          val res = handleUnlockOrEquipCosmetic(skin)
                          storePurchaseBanner = res.second
                          if (res.first) {
                            onChangeOverwatchPrompt(
                              OverwatchCircularPrompt.InfoStageInspect(
                                kicker = "PAID SHIP SKIN",
                                title = skin.name.uppercase(Locale.US),
                                badge = "EQUIPPED",
                                summary = skin.summary,
                                tacticalNote = skinNote,
                                accentHex = 0xFF00F5D4L,
                                shipId = hangarIndicatedShipId,
                                previewHullSkinId = skinStyleId,
                              )
                            )
                          }
                        }),
                    )
                  )
                },
                onOpenRiftFrameBay = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.RIFT_FRAME_BAY)
                },
                onOpenConduitQuests = {
                  onChangeSideBayMode(RiftHubSideBayMode.CONDUIT_BAY)
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.ResonanceLeaderboard)
                },
              )
            }
            RiftHubSideBayMode.DOSSIER_BAY -> {
              DossierLeftIdentityBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                callsign = callsign,
                syndicateTag = syndicateTag,
                liveResonance = liveResonance,
                peakResonance = peakResonance,
                localPrefs = localPrefs,
                currentUserId = currentUserId,
                dossierRefreshNonce = dossierRefreshNonce,
                onBackToHub = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                },
                onOpenRenamePrompt = {
                  renameDraftState = callsign
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.CallsignRename(callsign))
                },
                onOpenResetPrompt = {
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.ActionConfirm(
                      kicker = "DESTRUCTIVE ACTION",
                      title = "RESET PILOT RECORD?",
                      subtitle = "Clears local match telemetry and career counters on this device.",
                      confirmLabel = "RESET",
                      accentHex = 0xFFFB7185L,
                      onConfirm = {
                        onResetLocalPilotTelemetry()
                        dossierRefreshNonce++
                      },
                    )
                  )
                },
                onOpenSwitchAccountPrompt = {
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.ActionConfirm(
                      kicker = "PILOT ACCOUNT",
                      title = "SWITCH ACCOUNT?",
                      subtitle = "Signs out of your current pilot session and opens the Rift sign-in screen.",
                      confirmLabel = "SWITCH",
                      accentHex = 0xFFFACC15L,
                      onConfirm = onSwitchAccount,
                    )
                  )
                },
                onOpenSurvivalSpreadsheet = onOpenSurvivalSpreadsheet,
              )
            }
            RiftHubSideBayMode.HELM_CODEX_BAY -> {
              val targetAssistActive = RiftCalibrationState.targetAssistEnabled
              val dynamicAccentsActive = HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled
              val helmQuickPalette = subBayAccentPalette
              Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                  HelmLeftSystemsBay(
                    isTabletDeck = isTabletDeck,
                    headerHeight = bayHeaderHeight,
                    wingStackGap = wingStackGap,
                    sfxEnabled = sfxEnabled,
                    musicEnabled = musicEnabled,
                    musicBpm = musicBpm,
                    musicVolume = musicVolume,
                    sfxVolume = sfxVolume,
                    cameraZoom = cameraZoom,
                    playfieldTextScale = playfieldTextScale,
                    onToggleSfx = onToggleSfx,
                    onToggleMusic = onToggleMusic,
                    onChangeMusicBpm = onChangeMusicBpm,
                    onChangeMusicVolume = onChangeMusicVolume,
                    onChangeSfxVolume = onChangeSfxVolume,
                    onChangeCameraZoom = onChangeCameraZoom,
                    onChangePlayfieldTextScale = onChangePlayfieldTextScale,
                    onOpenChangelogModal = onOpenChangelogModal,
                    onOpenAudioSynthForge = onOpenAudioSynthForge,
                    onOpenStarForge = onOpenShipwrightStudio,
                    onStartTutorial = triggerHubGuidedTourOrFlight,
                    isNetworkOnline = isNetworkOnline,
                    isGoogleAuthenticated = isGoogleAuthenticated,
                    cloudSyncHealth = cloudSyncHealth,
                    updateStatusLabel = updateStatusLabel,
                    hasUpdateAvailable = hasUpdateAvailable,
                    onCheckOrApplyUpdate = onCheckOrApplyUpdate,
                    onOpenSwitchAccountPrompt = {
                      onChangeOverwatchPrompt(
                        OverwatchCircularPrompt.ActionConfirm(
                          kicker = "PILOT ACCOUNT",
                          title = "SWITCH ACCOUNT?",
                          subtitle = "Signs out of your current pilot session and opens the Rift sign-in screen.",
                          confirmLabel = "SWITCH",
                          accentHex = 0xFFFACC15L,
                          onConfirm = onSwitchAccount,
                        )
                      )
                    },
                    onBackToHub = {
                      onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                      onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                    },
                    onEnterHudDragArenaMode = onEnterHudDragArenaMode,
                    onOpenSliderWorkbench = { wb ->
                      onChangeOverwatchPrompt(wb)
                    },
                    onDismissSliderWorkbench = {
                      if (overwatchPrompt is OverwatchCircularPrompt.SliderWorkbench) {
                        onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                      }
                    },
                  )
                }

                // Unified recessed Helm dock container holding Practice / Guide + persisted Target Assist & Dynamic HUD Accents toggles (all >= 48dp, locked in place)
                Column(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(9.dp))
                      .background(Color(0xE8060E1C))
                      .border(1.dp, subBayStageRimColor, RoundedCornerShape(9.dp))
                      .padding(3.dp)
                      .testTag("helm_unified_dock_container"),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  // Practice / Guide (Range & Tutorial) entry relocated cleanly inside Helm Systems (>= 48dp touch target)
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xD90A1C2E))
                        .border(1.1.dp, helmQuickPalette.primaryTrim.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                        .semantics {
                          contentDescription = "Practice / Guide"
                          role = Role.Button
                        }
                        .clickable { openPracticeOrGuidePrompt() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("helm_practice_guide_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = "PRACTICE / GUIDE",
                      color = Color(0xFFF8FAFC),
                      fontSize = 10.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      letterSpacing = 0.4.sp,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp),
                    )
                    Text(
                      text = if (isInMatch) "FLIGHT GUIDE" else "RANGE & TUTORIAL",
                      color = Color(0xFF00F5D4),
                      fontSize = 8.6.sp,
                      fontWeight = FontWeight.ExtraBold,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }

                  // Clean >= 48dp quick-toggle bar surfaced in both Helm Systems and the in-Rift playfield settings menu
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(48.dp)
                        .testTag(if (isInMatch) "in_rift_playfield_settings_bar" else "helm_quick_settings_bar"),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    val targetAssistBorder =
                      if (targetAssistActive) helmQuickPalette.primaryTrim else Color(0xFF64748B)
                    Column(
                      modifier =
                        Modifier.weight(1f)
                          .minimumInteractiveComponentSize()
                          .height(48.dp)
                          .clip(RoundedCornerShape(8.dp))
                          .background(if (targetAssistActive) Color(0xD90A1C2E) else Color(0xD90B121F))
                          .border(1.1.dp, targetAssistBorder.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                          .clickable {
                            RiftCalibrationState.setTargetAssistEnabled(!targetAssistActive, hubStageContext)
                          }
                          .padding(horizontal = 6.dp, vertical = 3.dp)
                          .testTag(if (isInMatch) "in_rift_target_assist_toggle" else "helm_quick_target_assist_toggle"),
                      verticalArrangement = Arrangement.Center,
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Text(
                        text = "TARGET ASSIST",
                        color = Color(0xFFE2E8F0),
                        fontSize = 8.4.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = if (targetAssistActive) "ON" else "OFF",
                        color = if (targetAssistActive) Color(0xFF00F5D4) else Color(0xFF94A3B8),
                        fontSize = 9.4.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }

                    val dynamicAccentBorder =
                      if (dynamicAccentsActive) helmQuickPalette.primaryTrim else Color(0xFF64748B)
                    Column(
                      modifier =
                        Modifier.weight(1f)
                          .minimumInteractiveComponentSize()
                          .height(48.dp)
                          .clip(RoundedCornerShape(8.dp))
                          .background(if (dynamicAccentsActive) Color(0xD90A1C2E) else Color(0xD90B121F))
                          .border(1.1.dp, dynamicAccentBorder.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                          .clickable {
                            HubDynamicHudAccentPolicy.setEnabled(!dynamicAccentsActive, hubStageContext)
                          }
                          .padding(horizontal = 4.dp, vertical = 3.dp)
                          .testTag("helm_dynamic_hud_accents_toggle"),
                      verticalArrangement = Arrangement.Center,
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Text(
                        text = "DYNAMIC HUD ACCENTS",
                        color = Color(0xFFE2E8F0),
                        fontSize = 7.6.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = if (dynamicAccentsActive) "ON" else "OFF",
                        color = if (dynamicAccentsActive) Color(0xFF00F5D4) else Color(0xFF94A3B8),
                        fontSize = 9.2.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
            }
            RiftHubSideBayMode.OVERWATCH_INSPECT_BAY -> {
              OverwatchInspectLeftInfoBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                activeInstance = activeOverwatchInstance,
                liveRemainingSec = liveRemainingSec,
                liveAvgResonance = liveAvgResonance,
                realHumanCount = maxOf(activeOverwatchInstance.pilotCount, overwatchMatchedPilots.size),
                onBackToHub = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
                },
                onRiftIn = { onQuickZoneIntoOverwatch(activeOverwatchInstance) },
                onOpenActiveRifts = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.GAME_MODES_BAY)
                },
              )
            }
          }
        }
      }

      // 3. STARBOARD FLANKING 3D COCKPIT WING (Unified recessed Hub stage container; existing buttons stay locked)
      HubDigitizingScanlineBox(
        modifier =
          Modifier.align(Alignment.CenterEnd)
            .zIndex(1f)
            .padding(end = outerPadH)
            .width(wingWidthDp)
            .fillMaxHeight()
            .clip(subBayStageShape)
            .background(subBayStageBackdropBrush, subBayStageShape)
            .border(1.dp, subBayStageRimColor, subBayStageShape)
            .padding(1.dp)
            .testTag("hub_unified_starboard_wing_stage")
            .then(
              if (hubTutorialStep in listOf(3, 4, 5, 6)) {
                Modifier.cockpitReticleSurface(
                  accent = Color(0xFF00F5D4).copy(alpha = tutorialPulseAlpha),
                  isSelected = true,
                  drawCornerTicks = true,
                  featherAlpha = 0.0f,
                )
              } else Modifier
            ),
        scanProgress = digitizeScanProgress.value,
        isRightSide = true,
        isDragging = false,
      ) {
        AnimatedContent(
          targetState = sideBayMode,
          modifier = Modifier.fillMaxSize(),
          transitionSpec = {
            (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                scaleIn(initialScale = 0.95f, animationSpec = tween(220, easing = FastOutSlowInEasing)))
              .togetherWith(
                fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                  scaleOut(targetScale = 0.96f, animationSpec = tween(160, easing = FastOutSlowInEasing))
              )
              .using(SizeTransform(clip = false))
          },
          label = "starboard_wing_digitize",
        ) { mode ->
          when (mode) {
            RiftHubSideBayMode.HUB_MAIN -> Unit
            RiftHubSideBayMode.HANGAR_BAY,
            RiftHubSideBayMode.RIFT_FRAME_BAY -> {
              val isRiftFrameBay = mode == RiftHubSideBayMode.RIFT_FRAME_BAY
              val targetSid =
                if (isRiftFrameBay) 10
                else ((effectiveOverwatchPrompt as? OverwatchCircularPrompt.ShipInspect)?.shipId ?: selectedHangarShipId)
                  .coerceIn(1, 10)
              val targetShipSpec = remember(targetSid, customShipRev) { RiftCodex.getShipById(targetSid) }
              val targetShipTitle =
                remember(targetSid, targetShipSpec.name, activeCustomSlot.customName) {
                  if (targetSid == 10) {
                    activeCustomSlot.customName.trim().takeIf { it.isNotBlank() }?.uppercase(Locale.US) ?: "RIFT FRAME"
                  } else {
                    targetShipSpec.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
                  }
                }
              HangarRightCosmeticsBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                shardText = shardText,
                liveResonance = liveResonance,
                shipSpinDeg = shipSpinDeg,
                fluxOrbitRad = fluxOrbitRad,
                targetShipId = targetSid,
                targetShipName = targetShipTitle,
                isTargetShipCharged = chargedShipId == targetSid,
                cosmeticRefreshNonce = hangarCosmeticRefreshNonce,
                previewSkinId = hangarPreviewSkinId,
                previewFinisherId = hangarPreviewFinisherId,
                previewHaloStyleId = hangarPreviewHaloId,
                localPrefs = localPrefs,
                currentUserId = currentUserId,
                statusBanner = hangarCosmeticBanner,
                showShareBuildAction = isRiftFrameBay,
                onShareBuild = onShareActiveRiftFrameBuild,
                onPreviewCosmetic = { item ->
                  when (item.category) {
                    "HULL_TRIM" -> hangarPreviewSkinId = item.id.coerceIn(0, 5)
                    "KILL_FINISHER" -> {
                      hangarPreviewFinisherId = item.id.coerceIn(0, 5)
                      hangarPreviewFinisherTriggerNonce++
                    }
                    "HVT_HALO" -> hangarPreviewHaloId = item.id.coerceIn(0, 4)
                  }
                  if (!isRiftFrameBay && overwatchPrompt !is OverwatchCircularPrompt.ShipInspect) {
                    onChangeOverwatchPrompt(
                      OverwatchCircularPrompt.ShipInspect(
                        shipId = targetSid,
                        previewSkinId = hangarPreviewSkinId,
                        previewFinisherId = hangarPreviewFinisherId,
                        previewHaloStyleId = hangarPreviewHaloId,
                        previewFinisherTriggerNonce = hangarPreviewFinisherTriggerNonce,
                        cosmeticRevision = hangarCosmeticRefreshNonce,
                      )
                    )
                  }
                },
                onEquipOrBuyCosmetic = { sid, item -> handleEquipOrBuyCosmetic(sid, item) },
              )
            }
            RiftHubSideBayMode.SQUADRON_BAY -> {
              SquadronRightPlayfieldShipBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                localCallsign = callsign,
                localSyndicateTag = syndicateTag,
                localShipId = hangarIndicatedShipId,
                localShipResonance = resolveLocalShipResonance(hangarIndicatedShipId),
                isLocalShipCharged = hasChargedShip,
                inspectedPilot = activeInspectedPilot,
                armadaName = activeArmadaName,
                armadaSlots = armadaSlots,
                shipSpinDeg = shipSpinDeg,
                fluxOrbitRad = fluxOrbitRad,
                onLeaveSquadron = { engine?.leaveArmadaToSolo() },
                onInspectPilotPrompt = { pilotItem ->
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.PilotInspect(pilotItem))
                },
                onOpenFullSquadronModal = onOpenFullSquadronModal,
                onTapLeaderSlot = {
                  squadronTagRenameDraft = activeArmadaName.ifBlank { "${callsign.take(8)}_SQD" }
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.SquadronTagRename(squadronTagRenameDraft))
                },
                onTapMemberSlot = { member ->
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.ActionConfirm(
                      kicker = "SQUADRON FORMATION",
                      title = "REMOVE ${member.callsign.uppercase(Locale.US)}?",
                      subtitle =
                        "Removes this wingmate from Squadron [${activeArmadaName.ifBlank { "SQUADRON" }}].",
                      confirmLabel = "REMOVE",
                      accentHex = 0xFFFB7185L,
                      onConfirm = {
                        engine?.removeMemberFromArmada(member.uid.ifBlank { member.callsign })
                        onSetSquadronStatusBanner("REMOVED ${member.callsign.uppercase(Locale.US)} FROM SQUADRON")
                      },
                    )
                  )
                },
                onTapOpenSlot = {
                  onSetSquadronStatusBanner("SELECT AN ONLINE PILOT ON THE LEFT OR TAP LFG PING TO INVITE WINGMATES")
                },
              )
            }
            RiftHubSideBayMode.SYNDICATE_BAY -> {
              val resolvedCareerElims =
                engine?.allTimeKills
                  ?: localPrefs.getPilotCareerStatsSummary(currentUserId.ifBlank { null }).eliminations
              SyndicateRightCitadelBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                syndicateTag = syndicateTag,
                syndicateName = cleanSyndicateDisplayTitle,
                syndicateOnlineCount = syndicateOnlineCount,
                syndicateWarRecord = syndicateWarRecord,
                currentUserId = currentUserId,
                callsign = callsign,
                localShipId = hangarIndicatedShipId,
                liveResonance = liveResonance.toLong(),
                kills = resolvedCareerElims,
                localPrefs = localPrefs,
                onLeaveCurrentSyndicate = {
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.ActionConfirm(
                      kicker = "SYNDICATE CITADEL",
                      title = "LEAVE [$syndicateTag]?",
                      subtitle = "Returns your pilot identity to unaffiliated status until you join or charter another Syndicate.",
                      confirmLabel = "LEAVE",
                      accentHex = 0xFFFB7185L,
                      onConfirm = onLeaveCurrentSyndicate,
                    )
                  )
                },
                onCharterCustomSyndicate = onCharterCustomSyndicate,
                onOpenCrestBuilder = { tag ->
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.SyndicateCrestBuilder(tag))
                },
                onToggleInviteOnlySynced = onSyncSyndicateMetaNow,
                onInviteSyndicateGuest = onInviteSyndicateGuest,
              )
            }
            RiftHubSideBayMode.GAME_MODES_BAY -> {
              if (isActiveRiftsConduitOpen) {
                ConduitSoloTrackRightBay(
                  isTabletDeck = isTabletDeck,
                  headerHeight = bayHeaderHeight,
                  wingStackGap = wingStackGap,
                  missions = LocalPilotPrefs.CONDUIT_MISSIONS,
                  completedMissionNumbers = conduitCompletedSet,
                  selectedMissionNumber = selectedConduitMissionNumber,
                  overallFloor = conduitOverallFloor,
                  shipFloor = conduitShipFloor,
                  liveResonance = liveResonance,
                  resonancePermissionCompleted = conduitResonancePermissionCompleted,
                  shipSpinDeg = shipSpinDeg,
                  fluxOrbitRad = fluxOrbitRad,
                  onSelectMission = { mission ->
                    selectedConduitMissionNumber = mission.missionNumber
                    onChangeOverwatchPrompt(
                      OverwatchCircularPrompt.ConduitMissionBrief(
                        missionNumber = mission.missionNumber,
                        completionNonce = conduitCompletionRefreshNonce,
                      )
                    )
                  },
                  onBackToActiveRifts = {
                    isActiveRiftsConduitOpen = false
                    onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  },
                )
              } else {
                GameModesRightCustomBay(
                  isTabletDeck = isTabletDeck,
                  headerHeight = bayHeaderHeight,
                  wingStackGap = wingStackGap,
                  publicCustomGames = publicCustomGames,
                  engineCustomGames = engine?.activeCustomGames.orEmpty(),
                  unlockedPrivateCodes = unlockedPrivateCodes,
                  currentUserId = currentUserId,
                  callsign = callsign,
                  customIsPrivateRoom = customIsPrivateRoom,
                  onTogglePrivateRoom = onTogglePrivateRoom,
                  generatedRoomCode = generatedRoomCode,
                  joinRoomCodeDraft = joinRoomCodeDraft,
                  onJoinRoomCodeDraftChange = onJoinRoomCodeDraftChange,
                  roomCodeBanner = roomCodeBanner,
                  onJoinByRoomCode = onJoinByRoomCode,
                  customRoomTitleDraft = customRoomTitleDraft,
                  onCustomRoomTitleDraftChange = onCustomRoomTitleDraftChange,
                  customBaseMode = customBaseMode,
                  onSelectCustomBaseMode = onSelectCustomBaseMode,
                  customTeamBracket = customTeamBracket,
                  onSelectCustomTeamBracket = onSelectCustomTeamBracket,
                  customDamageTakenScalePct = customDamageTakenScalePct,
                  onSelectCustomDamageTakenScalePct = onSelectCustomDamageTakenScalePct,
                  customWeaponFluxCostScalePct = customWeaponFluxCostScalePct,
                  onSelectCustomWeaponFluxCostScalePct = onSelectCustomWeaponFluxCostScalePct,
                  customBotCount = customBotCount,
                  onSelectCustomBotCount = onSelectCustomBotCount,
                  customBotSkillLevel = customBotSkillLevel,
                  onSelectCustomBotSkillLevel = onSelectCustomBotSkillLevel,
                  customResetMinutes = customResetMinutes,
                  onSelectCustomResetMinutes = onSelectCustomResetMinutes,
                  customScoreCap = customScoreCap,
                  onSelectCustomScoreCap = onSelectCustomScoreCap,
                  customBulletSizeMult = customBulletSizeMult,
                  onSelectCustomBulletSizeMult = onSelectCustomBulletSizeMult,
                  customSpeedMult = customSpeedMult,
                  onSelectCustomSpeedMult = onSelectCustomSpeedMult,
                  customDamageMult = customDamageMult,
                  onSelectCustomDamageMult = onSelectCustomDamageMult,
                  customRechargeMult = customRechargeMult,
                  onSelectCustomRechargeMult = onSelectCustomRechargeMult,
                  customCrateSpawnMult = customCrateSpawnMult,
                  onSelectCustomCrateSpawnMult = onSelectCustomCrateSpawnMult,
                  customAllowArmadasInFfa = customAllowArmadasInFfa,
                  onToggleAllowArmadasInFfa = onToggleAllowArmadasInFfa,
                  onJoinCustomInstance = onJoinCustomInstance,
                  onDeleteCustomInstance = onDeleteCustomInstance,
                  onQuickCreateCustomGame = onQuickCreateCustomGame,
                  onOpenSliderWorkbench = { wb ->
                    onChangeOverwatchPrompt(wb)
                  },
                  onOpenDeleteConfirmPrompt = { confirmPrompt ->
                    onChangeOverwatchPrompt(confirmPrompt)
                  },
                  onDismissOverwatchDial = {
                    if (overwatchPrompt is OverwatchCircularPrompt.SliderWorkbench) {
                      onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                    }
                  },
                )
              }
            }
            RiftHubSideBayMode.CONDUIT_BAY -> {
              ConduitRankTrackSideBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                liveResonance = liveResonance,
                onInspectTierStage = { infoPrompt ->
                  onChangeOverwatchPrompt(infoPrompt)
                },
              )
            }
            RiftHubSideBayMode.SHARD_STORE_BAY -> {
              ShardStoreRightPacksBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                currentUserId = currentUserId,
                callsign = callsign,
                onInspectSkuPack = { sku, launchPurchase ->
                  onChangeOverwatchPrompt(
                    OverwatchCircularPrompt.InfoStageInspect(
                      kicker = "SHARD STORE PACK",
                      title = "${sku.title.uppercase(Locale.US)} • ${sku.displayPriceUsd}",
                      badge = sku.badgeLabel,
                      summary =
                        if (sku.bonusShards > 0L)
                          "Includes ${formatOverwatchResonance(sku.shardAmount.toInt())} base Shards plus ${sku.bonusShards} bonus Shards (${formatOverwatchResonance(sku.totalShards.toInt())} total)."
                        else
                          "Includes ${formatOverwatchResonance(sku.totalShards.toInt())} Rift Shards.",
                      tacticalNote =
                        if (RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE)
                          "Tester Treasury active: 999 non-depleting Shards unlocked; billing handled by ${RiftBillingManager.STUDIO_LEGAL_NAME}."
                        else
                          "Processed via Google Play Billing (${RiftBillingManager.STUDIO_LEGAL_NAME}).",
                      accentHex = 0xFFFACC15L,
                      primaryActionLabel = "BUY ${sku.displayPriceUsd}",
                      onPrimaryAction = launchPurchase,
                    )
                  )
                },
                onPurchaseResultBanner = { msg, credited ->
                  storePurchaseBanner = msg
                  if (credited > 0L) {
                    liveShardsBonus += credited
                    val uidOrNull = currentUserId.ifBlank { null }
                    localPrefs.setRiftShards(localPrefs.getRiftShards(uidOrNull) + credited, uidOrNull)
                  }
                },
              )
            }
            RiftHubSideBayMode.DOSSIER_BAY -> {
              DossierRightCareerBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                bestShipId = resolvedBestShipId,
                shipSpinDeg = shipSpinDeg,
                fluxOrbitRad = fluxOrbitRad,
                shipResonanceFor = { resolveLocalShipResonance(it) },
                localPrefs = localPrefs,
                currentUserId = currentUserId,
                liveResonance = liveResonance,
                dossierRefreshNonce = dossierRefreshNonce,
                cloudLeaderboardEntries = cloudLeaderboardEntries,
                onInspectShip = { shipId ->
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.ShipInspect(shipId))
                },
                onOpenSurvivalSpreadsheet = onOpenSurvivalSpreadsheet,
              )
            }
            RiftHubSideBayMode.HELM_CODEX_BAY -> {
              HelmRightCodexBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                initialSubDeck = helmInitialSubDeck,
                shipSpinDeg = shipSpinDeg,
                fluxOrbitRad = fluxOrbitRad,
                onInspectCodexStage = { infoPrompt ->
                  onChangeOverwatchPrompt(infoPrompt)
                },
                onInspectShipStage = { shipId ->
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.ShipInspect(shipId, hideChargeButton = true))
                },
                onDismissCodexInspect = {
                  if (overwatchPrompt is OverwatchCircularPrompt.InfoStageInspect) {
                    onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  }
                },
              )
            }
            RiftHubSideBayMode.OVERWATCH_INSPECT_BAY -> {
              OverwatchInspectRightPilotsBay(
                isTabletDeck = isTabletDeck,
                headerHeight = bayHeaderHeight,
                wingStackGap = wingStackGap,
                pilots = overwatchMatchedPilots,
                selectedPilotUid = activeInspectedPilot?.uid.orEmpty(),
                currentUserId = currentUserId,
                onTapPilot = { pilotItem ->
                  onSelectSquadronPilotUid(pilotItem.uid)
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.PilotInspect(pilotItem))
                },
                onOpenSquadronBay = {
                  onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                  onChangeSideBayMode(RiftHubSideBayMode.SQUADRON_BAY)
                },
              )
            }
          }
        }
      }

      // 4. OPEN-SPACE CORNER CONTROLS OUTSIDE OVERWATCH (Split Top & Bottom Scoop Readouts / Window Identifier)
      OverwatchOpenSpaceCornerOverlays(
        openCornerAnchorDp = openCornerAnchorDp,
        openCornerMaxWidthDp = openCornerMaxWidthDp,
        topLeftCornerMaxWidthDp = topLeftCornerMaxWidthDp,
        overwatchRadiusDp = overwatchRadiusDp,
        stageHeightDp = safeH,
        isTabletDeck = isTabletDeck,
        isFocused = centerFocused,
        overwatchInstances = overwatchInstances,
        activeInstance = activeOverwatchInstance,
        overwatchZoom = overwatchZoom,
        liveRemainingSec = liveRemainingSec,
        liveAvgResonance = liveAvgResonance,
        activeShipTitle = hangarPrimaryStat,
        activeShipState = hangarBadgeText,
        sideBayMode = sideBayMode,
        overwatchPrompt = effectiveOverwatchPrompt,
        isActiveRiftsConduitOpen = isActiveRiftsConduitOpen,
        isSelectedConduitMissionCompleted = selectedConduitMissionNumber in conduitCompletedSet,
        activeCustomSlot = activeCustomSlot,
        chargedShipId = chargedShipId,
        hangarChargeTargetShipId =
          ((effectiveOverwatchPrompt as? OverwatchCircularPrompt.ShipInspect)?.shipId ?: selectedHangarShipId)
            .coerceIn(1, 10),
        renameDraft = renameDraftState,
        density = density,
        onSelectOverwatchKey = onSelectOverwatchKey,
        onResetOverwatchCamera = onResetOverwatchCamera,
        onQuickZoneIntoOverwatch = onQuickZoneIntoOverwatch,
        onReturnToHub = {
          isActiveRiftsConduitOpen = false
          hangarPreviewSkinId = null
          hangarPreviewFinisherId = null
          hangarPreviewHaloId = null
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
        },
        onReturnToActiveRifts = {
          isActiveRiftsConduitOpen = false
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
        },
        onLaunchConduitMission = {
          launchConduitMission(selectedConduitMissionNumber)
        },
        onReturnToHangar = {
          selectedHangarShipId = 10
          hangarPreviewSkinId = null
          hangarPreviewFinisherId = null
          hangarPreviewHaloId = null
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          onChangeSideBayMode(RiftHubSideBayMode.HANGAR_BAY)
        },
        onResetToRiftFrameDrydock = {
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
        },
        onBottomScoopInstallWeapon = { wp -> installInspectedWeapon(wp) },
        onBottomScoopDone = {
          hangarPreviewSkinId = null
          hangarPreviewFinisherId = null
          hangarPreviewHaloId = null
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
        },
        onChargeHangarShip = { sid ->
          triggerChargeShipWithSurge(sid.coerceIn(1, 10))
        },
        onOpenActiveRiftsFromHangar = {
          isActiveRiftsConduitOpen = false
          hangarPreviewSkinId = null
          hangarPreviewFinisherId = null
          hangarPreviewHaloId = null
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          onChangeSideBayMode(RiftHubSideBayMode.GAME_MODES_BAY)
        },
        onToggleOverwatchInspectBay = {
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          if (sideBayMode == RiftHubSideBayMode.OVERWATCH_INSPECT_BAY) {
            onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
          } else {
            onChangeSideBayMode(RiftHubSideBayMode.OVERWATCH_INSPECT_BAY)
          }
        },
        onToggleAllModesBay = {
          onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          if (sideBayMode == RiftHubSideBayMode.GAME_MODES_BAY) {
            onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
          } else {
            onChangeSideBayMode(RiftHubSideBayMode.GAME_MODES_BAY)
          }
        },
        onBottomLeftBackOrCancel = {
          if (isActiveRiftsConduitOpen) {
            isActiveRiftsConduitOpen = false
            onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          } else if (overwatchPrompt != OverwatchCircularPrompt.None) {
            onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
          } else if (sideBayMode != RiftHubSideBayMode.HUB_MAIN) {
            onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
          }
        },
        onBottomRightConfirmOrCharge = {
          when (val p = effectiveOverwatchPrompt) {
            is OverwatchCircularPrompt.ConduitMissionBrief -> {
              launchConduitMission(p.missionNumber)
            }
            is OverwatchCircularPrompt.ShipInspect -> {
              if (!p.hideChargeButton) {
                triggerChargeShipWithSurge(p.shipId)
                onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
                onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
              } else {
                onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
              }
            }
            is OverwatchCircularPrompt.SingleStatCompare,
            is OverwatchCircularPrompt.ShipCompare,
            is OverwatchCircularPrompt.CompareWorkbench,
            is OverwatchCircularPrompt.WeaponCompare -> {
              hangarPreviewSkinId = null
              hangarPreviewFinisherId = null
              hangarPreviewHaloId = null
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
            is OverwatchCircularPrompt.WeaponInspect -> {
              if (p.allowInstall) installInspectedWeapon(p)
              else onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
            is OverwatchCircularPrompt.PilotInspect -> {
              onInviteOnlinePilotToWing(p.pilot.rawLivePilot)
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
            is OverwatchCircularPrompt.ActionConfirm -> {
              p.onConfirm()
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
            is OverwatchCircularPrompt.CallsignRename -> {
              val clean = renameDraftState.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
              if (clean.length >= 2) {
                onRenamePilotCallsign(clean)
                onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
              }
            }
            is OverwatchCircularPrompt.SyndicateCrestBuilder -> {
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
            is OverwatchCircularPrompt.InfoStageInspect -> {
              val hasCosmeticPreview =
                p.previewHullSkinId != null ||
                  p.previewFinisherId != null ||
                  p.previewWarpStyleId != null ||
                  p.previewHaloStyleId != null
              p.onPrimaryAction?.invoke()
              if (!hasCosmeticPreview) {
                onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
              }
            }
            OverwatchCircularPrompt.ResonanceLeaderboard -> {
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
            OverwatchCircularPrompt.RiftFrameDrydock -> {
              triggerChargeShipWithSurge(10)
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
              onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
            }
            is OverwatchCircularPrompt.FrameSlotRename -> {
              val clean = frameRenameDraft.trim().take(18)
              if (clean.isNotBlank()) {
                onSaveCustomSlot(
                  activeCustomSlot
                    .copy(slotId = activeCustomSlotId, customName = clean)
                    .clampToPointBudget(pointBudget.coerceAtLeast(100))
                )
              }
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
            is OverwatchCircularPrompt.SquadronTagRename -> {
              applySquadronTagRename(squadronTagRenameDraft)
            }
            is OverwatchCircularPrompt.SliderWorkbench -> {
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            }
            OverwatchCircularPrompt.None -> {
              if (sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY) {
                triggerChargeShipWithSurge(10)
                onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
              }
            }
          }
        },
      )
      }

      if (hubTutorialStep in 1..6) {
        HubGuidedTutorialCoachmarkCard(
          modifier =
            Modifier.align(Alignment.BottomCenter)
              .zIndex(4f)
              .padding(bottom = 8.dp, start = 12.dp, end = 12.dp)
              .fillMaxWidth(0.84f)
              .widthIn(min = 340.dp, max = 640.dp),
          step = hubTutorialStep,
          isTabletDeck = isTabletDeck,
          pulseAlpha = tutorialPulseAlpha,
          onBack = {
            if (hubTutorialStep > 1) {
              hubTutorialStep--
            } else {
              hubTutorialStep = 0
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
              onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
            }
          },
          onSkipToFlight = {
            localPrefs.mergePerfSnapshotIntoActiveRsiSession(
              com.example.data.RsiControlAndPerfSnapshot(welcomeChoice = "PRACTICE_RIFT")
            )
            hubTutorialStep = 0
            onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
            onEnterPracticeRift()
          },
          onNextOrStartFlight = {
            if (hubTutorialStep < 6) {
              hubTutorialStep++
            } else {
              localPrefs.mergePerfSnapshotIntoActiveRsiSession(
                com.example.data.RsiControlAndPerfSnapshot(
                  welcomeChoice = "PRACTICE_RIFT",
                  maxHubGuideStep = 6,
                )
              )
              hubTutorialStep = 0
              onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
              onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
              onEnterPracticeRift()
            }
          },
          onDismissTour = {
            hubTutorialStep = 0
            onChangeOverwatchPrompt(OverwatchCircularPrompt.None)
            onChangeSideBayMode(RiftHubSideBayMode.HUB_MAIN)
          },
        )
      }

      if (showStartupWelcomePrompt && hubTutorialStep == 0) {
        RiftStartupWelcomeOverlay(
          isTabletDeck = isTabletDeck,
          pulseAlpha = tutorialPulseAlpha,
          onStartTutorial = {
            localPrefs.mergePerfSnapshotIntoActiveRsiSession(
              com.example.data.RsiControlAndPerfSnapshot(welcomeChoice = "GUIDED_TUTORIAL")
            )
            onDismissStartupWelcomePrompt()
            hubTutorialStep = 1
          },
          onSkipWelcome = {
            localPrefs.mergePerfSnapshotIntoActiveRsiSession(
              com.example.data.RsiControlAndPerfSnapshot(welcomeChoice = "DISMISSED")
            )
            onDismissStartupWelcomePrompt()
          },
        )
      }
    }
  }
}

@Composable
private fun HubGuidedTutorialCoachmarkCard(
  modifier: Modifier = Modifier,
  step: Int,
  isTabletDeck: Boolean,
  pulseAlpha: Float,
  onBack: () -> Unit,
  onSkipToFlight: () -> Unit,
  onNextOrStartFlight: () -> Unit,
  onDismissTour: () -> Unit,
) {
  BackHandler(onBack = onDismissTour)
  val (title, summary) =
    when (step) {
      1 ->
        "OVERWATCH & LIVE SECTORS" to
          "Pinch 1.0x to 6.0x inside Overwatch to zoom into live space combat, or tap the top OVERWATCH readout to inspect active pilots, switch live Rifts, or deploy right into a match."
      2 ->
        "RESONANCE & HOW IT WORKS" to
          "Earn per-ship Resonance from eliminations, assists, objectives, and 45%+ accuracy, and lose a share when eliminated. Live Resonance boosts starting match Resonance (100 to 500) and ranked rewards."
      3 ->
        "HANGAR DECK & BALANCED SHIPS" to
          "All 8 starfighters are open from the start and share an equal 100-point weapon and hull budget so skill decides every duel. Tap CHARGE on any ship to set your active fighter."
      4 ->
        "RIFT FRAME CUSTOM BUILDER" to
          "Build your own custom fighter in Rift Frame. Equip Primary Weapons from the left shelf and Secondary modules from the right shelf, then tune all 5 hull stat dials inside 100 points."
      5 ->
        "SYNDICATES, SQUADRON & RIFT AI" to
          "Team up in a 5-pilot Squadron with live team voice, join or charter a Syndicate for Syndicate Wars, or open Subspace Comms for sector chat and tactical Rift AI."
      else ->
        "ACTIVE RIFTS & FLIGHT TRAINING" to
          "Queue into 6 live competitive modes or host Custom Rifts with your own rules. Tap START FLIGHT TRAINING > below to fly a solo practice Rift and master drift flight."
    }
  val isFinalStep = step >= 6

  val textShadow =
    remember {
      Shadow(color = Color(0xF001040B), offset = Offset(0f, 1.2f), blurRadius = 6f)
    }

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xF0060E1E))
        .border(
          width = 1.4.dp,
          color = Color(0xFF00F5D4).copy(alpha = pulseAlpha.coerceIn(0.65f, 1f)),
          shape = RoundedCornerShape(12.dp),
        )
        .drawBehind {
          val w = size.width
          val h = size.height
          if (w <= 8f || h <= 8f) return@drawBehind
          val safePulse = pulseAlpha.coerceIn(0.45f, 1f)

          // Crisp 4-corner solar-gold and cyan targeting reticle accents inside the coachmark frame
          val tick = minOf(10.dp.toPx(), w * 0.12f, h * 0.24f)
          val sw = 1.8.dp.toPx()
          val goldCol = Color(0xFFFACC15).copy(alpha = safePulse)
          val cyanCol = Color(0xFF00F5D4).copy(alpha = safePulse)
          val pad = 2.dp.toPx()
          drawLine(goldCol, Offset(pad, pad + tick), Offset(pad, pad), sw, StrokeCap.Round)
          drawLine(goldCol, Offset(pad, pad), Offset(pad + tick, pad), sw, StrokeCap.Round)
          drawLine(cyanCol, Offset(w - pad - tick, pad), Offset(w - pad, pad), sw, StrokeCap.Round)
          drawLine(cyanCol, Offset(w - pad, pad), Offset(w - pad, pad + tick), sw, StrokeCap.Round)
          drawLine(cyanCol, Offset(pad, h - pad - tick), Offset(pad, h - pad), sw, StrokeCap.Round)
          drawLine(cyanCol, Offset(pad, h - pad), Offset(pad + tick, h - pad), sw, StrokeCap.Round)
          drawLine(goldCol, Offset(w - pad - tick, h - pad), Offset(w - pad, h - pad), sw, StrokeCap.Round)
          drawLine(goldCol, Offset(w - pad, h - pad - tick), Offset(w - pad, h - pad), sw, StrokeCap.Round)
        }
        .testTag("hub_guided_tutorial_card"),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "HUB GUIDE • STEP $step OF 6",
          color = Color(0xFF00F5D4),
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          style = TextStyle(shadow = textShadow),
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          for (i in 1..6) {
            val pipCol =
              when {
                i == step -> Color(0xFFFACC15)
                i < step -> Color(0xFF00F5D4)
                else -> Color(0xFF475569)
              }
            Canvas(modifier = Modifier.size(width = if (i == step) 16.dp else 7.dp, height = 6.dp)) {
              val cy = size.height * 0.5f
              drawLine(
                color = pipCol,
                start = Offset(1.dp.toPx(), cy),
                end = Offset((size.width - 1.dp.toPx()).coerceAtLeast(1.dp.toPx()), cy),
                strokeWidth = if (i == step) 3.4.dp.toPx() else 2.4.dp.toPx(),
                cap = StrokeCap.Round,
              )
            }
          }
        }
      }

      Text(
        text = title,
        color = Color(0xFFFACC15),
        fontSize = if (isTabletDeck) 18.5.sp else 17.5.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(shadow = textShadow),
      )
      Text(
        text = summary,
        color = Color(0xFFF1F5F9),
        fontSize = if (isTabletDeck) 15.0.sp else 14.0.sp,
        lineHeight = if (isTabletDeck) 20.5.sp else 19.0.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.SansSerif,
        maxLines = 5,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(shadow = textShadow),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .cockpitReticleSurface(
                accent = Color(0xFF38BDF8),
                isSelected = true,
                drawCornerTicks = false,
                featherAlpha = 0.36f,
              )
              .clickable { onBack() }
              .padding(horizontal = 12.dp)
              .testTag("hub_tutorial_btn_back"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (step == 1) "CLOSE" else "< BACK",
            color = Color(0xFFE2E8F0),
            fontSize = 12.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            style = TextStyle(shadow = textShadow),
          )
        }

        if (!isFinalStep) {
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.40f,
                )
                .clickable { onSkipToFlight() }
                .padding(horizontal = 12.dp)
                .testTag("hub_tutorial_btn_skip_to_flight"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "SKIP TO FLIGHT >",
              color = Color(0xFF00F5D4),
              fontSize = 12.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              style = TextStyle(shadow = textShadow),
            )
          }
        }

        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .cockpitReticleSurface(
                accent = if (isFinalStep) Color(0xFF00F5D4) else Color(0xFFFACC15),
                isSelected = true,
                drawCornerTicks = true,
                featherAlpha = 0.50f,
              )
              .clickable { onNextOrStartFlight() }
              .padding(horizontal = 14.dp)
              .testTag("hub_tutorial_btn_next"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (isFinalStep) "START FLIGHT TRAINING >" else "NEXT >",
            color = if (isFinalStep) Color(0xFF00F5D4) else Color(0xFFFEF08A),
            fontSize = 12.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            style = TextStyle(shadow = textShadow),
          )
        }
      }
    }
  }
}

@Composable
private fun RiftStartupWelcomeOverlay(
  isTabletDeck: Boolean,
  pulseAlpha: Float,
  onStartTutorial: () -> Unit,
  onSkipWelcome: () -> Unit,
) {
  BackHandler(onBack = onSkipWelcome)
  val textShadow =
    remember {
      Shadow(color = Color(0xF001040B), offset = Offset(0f, 1.5f), blurRadius = 7f)
    }
  val bullets =
    remember {
      listOf(
        "Twin-Stick Drift Flight: " to
          "Left stick thrusts your ship through zero-gravity space; right stick aims and fires primary weapons, secondary abilities, and boosts.",
        "Flux Powers Everything: " to
          "Firing weapons, boosting, and shields all draw from your ship's Flux capacitor — manage your Flux to stay lethal and survive.",
        "Fly the Rifts: " to
          "Space is filled with glowing Rifts (Plasma, Repulsor, Gravity, Phase, and Unstable) that push, pull, damage, warp, or launch your ship and shots.",
        "Build Your Resonance: " to
          "Score eliminations, assists, objectives, and accurate hits to raise your ship's Resonance, unlock stronger starting Resonance (100 to 500), climb the leaderboards, and earn ranked cosmetics.",
      )
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .zIndex(6f)
        .background(Color(0x9C020612))
        .pointerInput(Unit) { detectTapGestures { } }
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .testTag("rift_startup_welcome_prompt"),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth(0.90f)
          .fillMaxHeight(0.88f)
          .drawBehind {
            val w = size.width
            val h = size.height
            if (w <= 8f || h <= 8f) return@drawBehind
            val safePulse = pulseAlpha.coerceIn(0.45f, 1f)
            val sx = if (w >= h) 1f else (w / h).coerceIn(0.35f, 1f)
            val sy = if (w >= h) (h / w).coerceIn(0.35f, 1f) else 1f
            val baseR = maxOf(w, h) * 0.62f
            scale(scaleX = sx, scaleY = sy, pivot = center) {
              drawCircle(
                brush =
                  Brush.radialGradient(
                    colorStops =
                      arrayOf(
                        0.00f to Color(0xF0030A18),
                        0.68f to Color(0xCC040D1E),
                        1.00f to Color.Transparent,
                      ),
                    center = center,
                    radius = baseR,
                  ),
                radius = baseR,
                center = center,
              )
            }

            val tick = minOf(12.dp.toPx(), w * 0.09f, h * 0.16f)
            val sw = 1.6.dp.toPx()
            val goldCol = Color(0xFFFFD700).copy(alpha = safePulse)
            val cyanCol = Color(0xFF00F5D4).copy(alpha = safePulse)
            val pad = 2.dp.toPx()
            drawLine(goldCol, Offset(pad, pad + tick), Offset(pad, pad), sw, StrokeCap.Round)
            drawLine(goldCol, Offset(pad, pad), Offset(pad + tick, pad), sw, StrokeCap.Round)
            drawLine(cyanCol, Offset(w - pad - tick, pad), Offset(w - pad, pad), sw, StrokeCap.Round)
            drawLine(cyanCol, Offset(w - pad, pad), Offset(w - pad, pad + tick), sw, StrokeCap.Round)
            drawLine(cyanCol, Offset(pad, h - pad - tick), Offset(pad, h - pad), sw, StrokeCap.Round)
            drawLine(cyanCol, Offset(pad, h - pad), Offset(pad + tick, h - pad), sw, StrokeCap.Round)
            drawLine(goldCol, Offset(w - pad - tick, h - pad), Offset(w - pad, h - pad), sw, StrokeCap.Round)
            drawLine(goldCol, Offset(w - pad, h - pad - tick), Offset(w - pad, h - pad), sw, StrokeCap.Round)

            val laserStroke = 1.3.dp.toPx()
            drawLine(
              brush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color.Transparent,
                      0.18f to Color(0xFF00F5D4).copy(alpha = 0.86f),
                      0.50f to Color(0xFFFFD700).copy(alpha = safePulse * 0.90f),
                      0.82f to Color(0xFF00F5D4).copy(alpha = 0.86f),
                      1.00f to Color.Transparent,
                    )
                ),
              start = Offset(w * 0.06f, pad),
              end = Offset(w * 0.94f, pad),
              strokeWidth = laserStroke,
              cap = StrokeCap.Round,
            )
            drawLine(
              brush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color.Transparent,
                      0.18f to Color(0xFFFFD700).copy(alpha = safePulse * 0.84f),
                      0.50f to Color(0xFF00F5D4).copy(alpha = 0.90f),
                      0.82f to Color(0xFFFFD700).copy(alpha = safePulse * 0.84f),
                      1.00f to Color.Transparent,
                    )
                ),
              start = Offset(w * 0.06f, h - pad),
              end = Offset(w * 0.94f, h - pad),
              strokeWidth = laserStroke,
              cap = StrokeCap.Round,
            )
          }
          .padding(horizontal = 24.dp, vertical = 18.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 12.dp else 10.dp),
      ) {
        Text(
          text = "QUICK PILOT BRIEFING",
          color = Color(0xFFFACC15),
          fontSize = if (isTabletDeck) 13.5.sp else 12.5.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 1.3.sp,
          style = TextStyle(shadow = textShadow),
        )
        Text(
          text = "WELCOME TO RIFT",
          color = Color(0xFF00F5D4),
          fontSize = if (isTabletDeck) 24.sp else 22.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 1.2.sp,
          style = TextStyle(shadow = textShadow),
        )

        Column(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 10.dp else 8.dp),
        ) {
          bullets.forEach { (lead, body) ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(9.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Text(
                text = "▸",
                color = Color(0xFF38BDF8),
                fontSize = if (isTabletDeck) 15.0.sp else 13.5.sp,
                lineHeight = if (isTabletDeck) 20.5.sp else 18.5.sp,
                fontWeight = FontWeight.Black,
                style = TextStyle(shadow = textShadow),
              )
              Text(
                text =
                  buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFFFEF08A), fontWeight = FontWeight.ExtraBold)) {
                      append(lead)
                    }
                    withStyle(SpanStyle(color = Color(0xFFE2E8F0), fontWeight = FontWeight.Normal)) {
                      append(body)
                    }
                  },
                fontSize = if (isTabletDeck) 15.0.sp else 13.5.sp,
                lineHeight = if (isTabletDeck) 20.5.sp else 18.5.sp,
                fontFamily = FontFamily.SansSerif,
                style = TextStyle(shadow = textShadow),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .cockpitReticleSurface(
                  accent = Color(0xFF38BDF8),
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.42f,
                )
                .clickable { onSkipWelcome() }
                .padding(horizontal = 16.dp)
                .testTag("welcome_btn_skip"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "SKIP",
              color = Color(0xFFCBD5E1),
              fontSize = if (isTabletDeck) 14.0.sp else 13.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              letterSpacing = 1.0.sp,
              style = TextStyle(shadow = textShadow),
            )
          }

          Box(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.56f,
                )
                .clickable { onStartTutorial() }
                .padding(horizontal = 16.dp)
                .testTag("welcome_btn_tutorial"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "TUTORIAL",
              color = Color(0xFF00F5D4),
              fontSize = if (isTabletDeck) 14.0.sp else 13.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              letterSpacing = 1.0.sp,
              style = TextStyle(shadow = textShadow),
            )
          }
        }
      }
    }
  }
}

@Composable
@Suppress("UNUSED_PARAMETER")
private fun HubDigitizingScanlineBox(
  modifier: Modifier,
  scanProgress: Float,
  isRightSide: Boolean,
  isDragging: Boolean = false,
  content: @Composable BoxScope.() -> Unit,
) {
  val targetTiltDeg =
    when {
      isDragging -> 0f
      isRightSide -> -9.5f
      else -> 9.5f
    }
  val animatedTiltDeg by
    animateFloatAsState(
      targetValue = targetTiltDeg,
      animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
      label = "cockpit_wing_tilt",
    )
  Box(
    modifier =
      modifier
        .graphicsLayer {
          rotationY = animatedTiltDeg
          cameraDistance = 16f * density
          clip = false
        },
    content = content,
  )
}

@Composable
private fun DedicatedCompactSplitBay(
  modifier: Modifier,
  title: String,
  primaryStat: String,
  badgeText: String,
  detailCue: String,
  accent: Color,
  secondaryAccent: Color,
  isTabletDeck: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  BoxWithConstraints(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .heightIn(min = 52.dp)
        .chamferedSciFiPodSurface(
          isRightSide = true,
          primaryBorder = accent,
          secondaryBorder = secondaryAccent,
        )
        .clickable { onClick() }
        .padding(horizontal = if (isTabletDeck) 9.dp else 7.dp, vertical = 5.dp)
        .testTag(testTag),
  ) {
    val showDetail = maxHeight >= 76.dp
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Center,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          color = Color.White,
          fontSize = if (isTabletDeck) 10.6.sp else 9.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
          modifier = Modifier.weight(1f, fill = false).padding(end = 3.dp),
        )
        Text(
          text = badgeText,
          color = secondaryAccent,
          fontSize = if (isTabletDeck) 8.0.sp else 7.2.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = primaryStat,
        color = accent,
        fontSize = if (isTabletDeck) 9.4.sp else 8.2.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
      if (showDetail) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = detailCue,
          color = Color(0xFF94A3B8),
          fontSize = if (isTabletDeck) 7.8.sp else 7.0.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }
  }
}

internal fun Modifier.chamferedSciFiPodSurface(
  isRightSide: Boolean,
  @Suppress("UNUSED_PARAMETER") primaryBorder: Color,
  @Suppress("UNUSED_PARAMETER") secondaryBorder: Color,
): Modifier =
  this.drawWithCache {
    val w = size.width
    val h = size.height
    val cx = if (!isRightSide) w * 0.46f else w * 0.54f
    val cy = h * 0.5f
    val featherR = maxOf(w * 0.62f, h * 0.78f).coerceAtLeast(1f)
    val featherBrush =
      Brush.radialGradient(
        colorStops =
          arrayOf(
            0.00f to Color(0x8A020714),
            0.52f to Color(0x42040D1E),
            1.00f to Color.Transparent,
          ),
        center = Offset(cx, cy),
        radius = featherR,
      )
    onDrawBehind {
      if (w <= 8f || h <= 8f) return@onDrawBehind
      // Edge-free radial contrast feather behind floating cockpit HUD telemetry (zero dark slab / zero per-frame allocations)
      drawCircle(
        brush = featherBrush,
        radius = featherR,
        center = Offset(cx, cy),
      )
    }
  }

internal fun Modifier.cockpitReticleSurface(
  accent: Color,
  isSelected: Boolean = true,
  drawCornerTicks: Boolean = isSelected,
  featherAlpha: Float = if (isSelected) 0.52f else 0.24f,
  angleTopCornersInward: Boolean = false,
): Modifier =
  this.drawWithCache {
    val w = size.width
    val h = size.height
    val centerPt = Offset(w * 0.5f, h * 0.5f)
    val featherR = maxOf(w * 0.58f, h * 0.72f).coerceAtLeast(1f)
    val darkFeatherBrush =
      if (featherAlpha > 0.01f) {
        Brush.radialGradient(
          colorStops =
            arrayOf(
              0.00f to Color(0xFF020714).copy(alpha = featherAlpha),
              0.60f to Color(0xFF040D1E).copy(alpha = featherAlpha * 0.45f),
              1.00f to Color.Transparent,
            ),
          center = centerPt,
          radius = featherR,
        )
      } else null
    val selectedGlowBrush =
      if (isSelected) {
        Brush.radialGradient(
          colorStops =
            arrayOf(
              0.00f to accent.copy(alpha = 0.18f),
              0.62f to accent.copy(alpha = 0.05f),
              1.00f to Color.Transparent,
            ),
          center = centerPt,
          radius = (featherR * 0.92f).coerceAtLeast(1f),
        )
      } else null
    val bottomLineBrush =
      if (isSelected) {
        Brush.horizontalGradient(
          colorStops =
            arrayOf(
              0.00f to Color.Transparent,
              0.22f to accent.copy(alpha = 0.82f),
              0.50f to Color.White.copy(alpha = 0.88f),
              0.78f to accent.copy(alpha = 0.82f),
              1.00f to Color.Transparent,
            ),
        )
      } else null
    val inwardTopChamfer = minOf(8.dp.toPx(), w * 0.18f, h * 0.36f)
    val inwardFillPath =
      if (angleTopCornersInward) {
        Path().apply {
          moveTo(inwardTopChamfer, 1f)
          lineTo(w - inwardTopChamfer, 1f)
          lineTo(w - 1f, inwardTopChamfer)
          lineTo(w - 1f, h - 1f)
          lineTo(1f, h - 1f)
          lineTo(1f, inwardTopChamfer)
          close()
        }
      } else null
    val tick = minOf(5.5.dp.toPx(), w * 0.16f, h * 0.30f)
    val sw = 1.15.dp.toPx()
    val bottomLineSw = 1.4.dp.toPx()
    val lineY = (h - 1.dp.toPx()).coerceAtLeast(1f)
    val c = accent.copy(alpha = 0.92f)

    onDrawBehind {
      if (w <= 6f || h <= 6f) return@onDrawBehind
      if (inwardFillPath != null) {
        drawPath(path = inwardFillPath, color = Color(0xFF040D1E).copy(alpha = (featherAlpha * 0.78f).coerceIn(0.25f, 0.82f)))
      } else if (darkFeatherBrush != null) {
        drawCircle(brush = darkFeatherBrush, radius = featherR, center = centerPt)
      }
      if (isSelected) {
        if (selectedGlowBrush != null && inwardFillPath == null) {
          drawCircle(brush = selectedGlowBrush, radius = featherR * 0.92f, center = centerPt)
        }
        if (drawCornerTicks) {
          if (angleTopCornersInward) {
            // Top-left bracket angled inward away from circular ring bezel
            drawLine(c, Offset(1f, inwardTopChamfer + tick * 0.65f), Offset(1f, inwardTopChamfer), sw, StrokeCap.Round)
            drawLine(c, Offset(1f, inwardTopChamfer), Offset(inwardTopChamfer, 1f), sw, StrokeCap.Round)
            drawLine(c, Offset(inwardTopChamfer, 1f), Offset(inwardTopChamfer + tick, 1f), sw, StrokeCap.Round)
            // Top-right bracket angled inward away from circular ring bezel
            drawLine(c, Offset(w - inwardTopChamfer - tick, 1f), Offset(w - inwardTopChamfer, 1f), sw, StrokeCap.Round)
            drawLine(c, Offset(w - inwardTopChamfer, 1f), Offset(w - 1f, inwardTopChamfer), sw, StrokeCap.Round)
            drawLine(c, Offset(w - 1f, inwardTopChamfer), Offset(w - 1f, inwardTopChamfer + tick * 0.65f), sw, StrokeCap.Round)
          } else {
            // Top-left open bracket
            drawLine(c, Offset(1f, tick), Offset(1f, 1f), sw, StrokeCap.Round)
            drawLine(c, Offset(1f, 1f), Offset(tick, 1f), sw, StrokeCap.Round)
            // Top-right open bracket
            drawLine(c, Offset(w - tick, 1f), Offset(w - 1f, 1f), sw, StrokeCap.Round)
            drawLine(c, Offset(w - 1f, 1f), Offset(w - 1f, tick), sw, StrokeCap.Round)
          }
          // Bottom-left open bracket
          drawLine(c, Offset(1f, h - tick), Offset(1f, h - 1f), sw, StrokeCap.Round)
          drawLine(c, Offset(1f, h - 1f), Offset(tick, h - 1f), sw, StrokeCap.Round)
          // Bottom-right open bracket
          drawLine(c, Offset(w - tick, h - 1f), Offset(w - 1f, h - 1f), sw, StrokeCap.Round)
          drawLine(c, Offset(w - 1f, h - tick), Offset(w - 1f, h - 1f), sw, StrokeCap.Round)
        }
        if (bottomLineBrush != null) {
          drawLine(
            brush = bottomLineBrush,
            start = Offset(w * 0.08f, lineY),
            end = Offset(w * 0.92f, lineY),
            strokeWidth = bottomLineSw,
            cap = StrokeCap.Round,
          )
        }
      }
    }
  }

internal fun Modifier.cockpitLaserInputSurface(
  accent: Color = Color(0xFF00F5D4),
): Modifier =
  this.drawBehind {
    val w = size.width
    val h = size.height
    if (w <= 6f || h <= 6f) return@drawBehind
    val centerPt = Offset(w * 0.5f, h * 0.5f)
    val featherR = maxOf(w * 0.58f, h * 0.85f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colorStops =
            arrayOf(
              0.00f to Color(0x78020714),
              0.62f to Color(0x36040D1E),
              1.00f to Color.Transparent,
            ),
          center = centerPt,
          radius = featherR,
        ),
      radius = featherR,
      center = centerPt,
    )
    val tick = minOf(4.5.dp.toPx(), h * 0.28f)
    val sw = 1.15.dp.toPx()
    val yB = (h - 1.dp.toPx()).coerceAtLeast(1f)
    drawLine(accent.copy(alpha = 0.85f), Offset(1f, yB - tick), Offset(1f, yB), sw, StrokeCap.Round)
    drawLine(accent.copy(alpha = 0.85f), Offset(w - 1f, yB - tick), Offset(w - 1f, yB), sw, StrokeCap.Round)
    drawLine(
      brush =
        Brush.horizontalGradient(
          colorStops =
            arrayOf(
              0.00f to accent.copy(alpha = 0.72f),
              0.50f to Color.White.copy(alpha = 0.82f),
              1.00f to accent.copy(alpha = 0.72f),
            ),
        ),
      start = Offset(1f, yB),
      end = Offset(w - 1f, yB),
      strokeWidth = 1.25.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }

/**
 * Pure zero-allocation single-line monospace font-size fitter for Hub dock bays and top-bar bevel pods.
 * Scales typography smoothly up or down to fit real measured inner width and height while honoring readable bounds.
 */
internal fun computeAutoFitMonospaceSp(
  text: String,
  availableWidthDp: Float,
  maxByHeightSp: Float,
  minSp: Float,
  maxSp: Float,
  letterSpacingSp: Float = 0.2f,
  glyphWidthRatio: Float = 0.63f,
): Float {
  val charCount = text.length.coerceAtLeast(1)
  val safeWidth = (availableWidthDp - 3f).coerceAtLeast(20f)
  val fitByWidth = ((safeWidth / charCount) - letterSpacingSp) / glyphWidthRatio
  return minOf(fitByWidth, maxByHeightSp).coerceIn(minSp, maxSp)
}

@Composable
@Suppress("UNUSED_PARAMETER")
private fun TwinStageTopHeaderBar(
  pilotIdentityLabel: String,
  shardText: String,
  activeRiftTitle: String,
  countdownText: String,
  liveAvgResonance: Int,
  humanCount: Int,
  overwatchZoom: Float,
  isRiftIntelOpen: Boolean,
  isGoogleAuthenticated: Boolean,
  isNetworkOnline: Boolean,
  isStreaming: Boolean,
  isInMatch: Boolean,
  isTabletDeck: Boolean,
  stageHeightDp: Dp = if (isTabletDeck) 600.dp else 540.dp,
  hasActiveHudBorder: Boolean,
  accentPalette: HubDynamicAccentPalette = HubDynamicHudAccentPolicy.NEUTRAL_PALETTE,
  onClickCallsign: () -> Unit,
  onClickShards: () -> Unit,
  onClickRiftHubHome: () -> Unit,
  onOpenHelmSystems: () -> Unit,
  onToggleRiftIntel: () -> Unit,
  onResetOverwatchCamera: () -> Unit,
  onLeaveMatch: () -> Unit,
  onReturnToActiveMatch: () -> Unit,
) {
  val hudShadow = remember { Shadow(color = Color(0xE6020611), offset = Offset(0f, 1f), blurRadius = 6f) }
  val density = LocalDensity.current
  val safeFontScale = density.fontScale.coerceAtLeast(1.0f)
  val layoutDir = androidx.compose.ui.platform.LocalLayoutDirection.current
  val cutoutLeftDp = with(density) { WindowInsets.displayCutout.getLeft(density, layoutDir).toDp() }
  val cutoutRightDp = with(density) { WindowInsets.displayCutout.getRight(density, layoutDir).toDp() }
  val topBarHeightDp = if (isTabletDeck) 70.dp else 65.dp
  val headerStatusText =
    remember(isNetworkOnline) {
      formatRiftHubHeaderStatus(
        isNetworkOnline = isNetworkOnline,
        buildVersion = CURRENT_RIFT_BUILD_VERSION,
      )
    }
  val pilotCountLabel = if (humanCount == 1) "1 PILOT" else "$humanCount PILOTS"
  val formattedAvgResonance = remember(liveAvgResonance) { formatOverwatchResonance(liveAvgResonance) }

  // All 3 top pockets sit dead-centered inside the v3 bg_hub_overwatch_cockpit_shell_3d letterboxes (zero legacy box overlays):
  // Top-Left: (21.2% W, 5.7% H) | Top-Center: (50.0% W, 5.7% H) | Top-Right: (78.8% W, 5.7% H, directly above Overwatch ring)
  val telemetrySampleText =
    if (overwatchZoom > 1.03f) {
      "$countdownText • $formattedAvgResonance • $pilotCountLabel • 1x"
    } else {
      "$countdownText • $formattedAvgResonance • $pilotCountLabel"
    }
  BoxWithConstraints(
    modifier =
      Modifier.fillMaxWidth()
        .height(topBarHeightDp)
        .zIndex(2f)
        .testTag("hub_unified_top_plate_container"),
  ) {
    val barWidthDp = maxWidth
    val shellGeom =
      remember(barWidthDp, stageHeightDp) {
        HubResponsiveStageLayout.computeOverwatchShellGeometry(
          rootWidthDp = barWidthDp.value,
          rootHeightDp = stageHeightDp.value,
        )
      }
    val floatingPockets =
      remember(
        shellGeom,
        topBarHeightDp,
        pilotIdentityLabel,
        headerStatusText,
        activeRiftTitle,
        telemetrySampleText,
        safeFontScale,
      ) {
        HubResponsiveStageLayout.computeFloatingTopPocketsLayout(
          shellGeom = shellGeom,
          topBarHeightDp = topBarHeightDp.value,
          pilotIdentityLabel = pilotIdentityLabel,
          headerStatusText = headerStatusText,
          activeRiftTitle = activeRiftTitle,
          telemetrySampleText = telemetrySampleText,
          fontScale = safeFontScale,
        )
      }
    val slotHeightDp = floatingPockets.slotHeightDp.dp
    val leftPocketX = floatingPockets.leftPocketLeftDp.dp
    val leftPocketW = floatingPockets.leftPocketWidthDp.dp
    val centerPocketX = floatingPockets.centerPocketLeftDp.dp
    val centerPocketW = floatingPockets.centerPocketWidthDp.dp
    val rightPocketX = floatingPockets.rightPocketLeftDp.dp
    val rightPocketW = floatingPockets.rightPocketWidthDp.dp
    val rightEdgeInsetDp = (barWidthDp - (rightPocketX + rightPocketW)).coerceAtLeast(0.dp)
    val leftTextCutoutPadDp = (cutoutLeftDp - leftPocketX).coerceAtLeast(0.dp)
    val rightTextCutoutPadDp = (cutoutRightDp - rightEdgeInsetDp).coerceAtLeast(0.dp)
    val sideSlotTopY = floatingPockets.slotTopYDp.dp
    val centerSlotTopY = floatingPockets.slotTopYDp.dp

    Box(
      modifier =
        Modifier.fillMaxSize()
          .testTag("hub_unified_top_plate_row"),
    ) {
      // Top-Left Pocket: Pilot Name + PILOT DOSSIER dead-centered at (21.2% W, 5.7% H)
      if (isInMatch) {
        val inMatchLeftW = (centerPocketX - leftPocketX - 8.dp).coerceAtLeast(220.dp)
        Row(
          modifier =
            Modifier.offset(x = leftPocketX, y = sideSlotTopY)
              .width(inMatchLeftW)
              .height(slotHeightDp)
              .padding(start = leftTextCutoutPadDp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.Start),
        ) {
          BoxWithConstraints(
            modifier =
              Modifier.weight(0.40f)
                .fillMaxHeight()
                .minimumInteractiveComponentSize()
                .then(
                  if (hasActiveHudBorder) {
                    Modifier
                  } else {
                    Modifier.chamferedSciFiPodSurface(
                      isRightSide = false,
                      primaryBorder = accentPalette.secondaryTrim,
                      secondaryBorder = accentPalette.primaryTrim,
                    )
                  }
                )
                .clickable { onClickCallsign() }
                .padding(horizontal = 8.dp, vertical = 2.dp)
                .testTag("nexus_top_callsign"),
            contentAlignment = Alignment.Center,
          ) {
            val dossierTextAvailableWidthDp = ((maxWidth.value - 4f) / safeFontScale).coerceAtLeast(52f)
            val measuredCallsignSp =
              computeAutoFitMonospaceSp(
                text = pilotIdentityLabel,
                availableWidthDp = dossierTextAvailableWidthDp,
                maxByHeightSp = floatingPockets.referenceTitleSp,
                minSp = 8.8f,
                maxSp = floatingPockets.referenceTitleSp,
                letterSpacingSp = 0.12f,
                glyphWidthRatio = 0.68f,
              ).sp
            val measuredDossierSubSp =
              computeAutoFitMonospaceSp(
                text = "PILOT DOSSIER",
                availableWidthDp = dossierTextAvailableWidthDp,
                maxByHeightSp = (floatingPockets.referenceSubtitleSp * 1.06f).coerceIn(8.4f, 11.4f),
                minSp = 8.2f,
                maxSp = (floatingPockets.referenceSubtitleSp * 1.06f).coerceIn(8.4f, 11.4f),
                letterSpacingSp = 0.10f,
                glyphWidthRatio = 0.68f,
              ).sp
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterVertically),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = pilotIdentityLabel,
                color = Color(0xFFF8FAFC),
                fontSize = measuredCallsignSp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                modifier = Modifier.testTag("hub_top_callsign_text"),
              )
              Text(
                text = "PILOT DOSSIER",
                color = Color(0xFF7DD3FC),
                fontSize = measuredDossierSubSp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                modifier = Modifier.testTag("hub_top_callsign_subtitle_text"),
              )
            }
          }

          Column(
            modifier =
              Modifier.weight(0.30f)
                .fillMaxHeight()
                .minimumInteractiveComponentSize()
                .chamferedSciFiPodSurface(
                  isRightSide = false,
                  primaryBorder = Color(0xFF00F5D4),
                  secondaryBorder = Color(0xFFFACC15),
                )
                .clickable { onReturnToActiveMatch() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("nexus_close_button"),
            verticalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "RETURN >",
              color = Color(0xFF00F5D4),
              fontSize = 11.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            Text(
              text = "MATCH",
              color = Color(0xFFE2E8F0),
              fontSize = 9.8.sp,
              fontWeight = FontWeight.ExtraBold,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          }

          Column(
            modifier =
              Modifier.weight(0.30f)
                .fillMaxHeight()
                .minimumInteractiveComponentSize()
                .chamferedSciFiPodSurface(
                  isRightSide = false,
                  primaryBorder = Color(0xFFFB7185),
                  secondaryBorder = Color(0xFF38BDF8),
                )
                .clickable { onLeaveMatch() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("nexus_leave_match_button"),
            verticalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "EXIT RIFT",
              color = Color(0xFFFB7185),
              fontSize = 11.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            Text(
              text = "LEAVE",
              color = Color(0xFFE2E8F0),
              fontSize = 9.8.sp,
              fontWeight = FontWeight.ExtraBold,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          }
        }
      } else {
        BoxWithConstraints(
          modifier =
            Modifier.offset(x = leftPocketX, y = sideSlotTopY)
              .width(leftPocketW)
              .height(slotHeightDp)
              .minimumInteractiveComponentSize()
              .then(
                if (hasActiveHudBorder) {
                  Modifier
                } else {
                  Modifier.chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = accentPalette.secondaryTrim,
                    secondaryBorder = accentPalette.primaryTrim,
                  )
                }
              )
              .clickable { onClickCallsign() }
              .padding(
                start = 10.dp + leftTextCutoutPadDp,
                end = 10.dp,
                top = 2.dp,
                bottom = 2.dp,
              )
              .testTag("nexus_top_callsign"),
          contentAlignment = Alignment.Center,
        ) {
          val dossierTextAvailableWidthDp = ((maxWidth.value - 6f) / safeFontScale).coerceAtLeast(64f)
          val measuredCallsignSp =
            computeAutoFitMonospaceSp(
              text = pilotIdentityLabel,
              availableWidthDp = dossierTextAvailableWidthDp,
              maxByHeightSp = floatingPockets.leftTitleSp,
              minSp = 9.0f,
              maxSp = floatingPockets.leftTitleSp,
              letterSpacingSp = 0.14f,
              glyphWidthRatio = 0.68f,
            ).sp
          val measuredDossierSubSp =
            computeAutoFitMonospaceSp(
              text = "PILOT DOSSIER",
              availableWidthDp = dossierTextAvailableWidthDp,
              maxByHeightSp = floatingPockets.leftSubtitleSp,
              minSp = 8.4f,
              maxSp = floatingPockets.leftSubtitleSp,
              letterSpacingSp = 0.12f,
              glyphWidthRatio = 0.68f,
            ).sp
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = pilotIdentityLabel,
              color = Color(0xFFF8FAFC),
              fontSize = measuredCallsignSp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              modifier = Modifier.testTag("hub_top_callsign_text"),
            )
            Text(
              text = "PILOT DOSSIER",
              color = Color(0xFF7DD3FC),
              fontSize = measuredDossierSubSp,
              fontWeight = FontWeight.ExtraBold,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              modifier = Modifier.testTag("hub_top_callsign_subtitle_text"),
            )
          }
        }
      }

      // Top-Center Pocket: RIFT HUB + live version dead-centered at (50.0% W, 5.7% H)
      BoxWithConstraints(
        modifier =
          Modifier.offset(x = centerPocketX, y = centerSlotTopY)
            .width(centerPocketW)
            .height(slotHeightDp)
            .minimumInteractiveComponentSize()
            .clickable { onClickRiftHubHome() }
            .padding(horizontal = 10.dp, vertical = 2.dp)
            .testTag("nexus_scoop_window_identifier"),
        contentAlignment = Alignment.Center,
      ) {
        val centerTextAvailableWidthDp = ((maxWidth.value - 6f) / safeFontScale).coerceAtLeast(88f)
        val riftHubTitleSp =
          computeAutoFitMonospaceSp(
            text = "RIFT HUB",
            availableWidthDp = centerTextAvailableWidthDp,
            maxByHeightSp = floatingPockets.centerTitleSp,
            minSp = 11.0f,
            maxSp = floatingPockets.centerTitleSp,
            letterSpacingSp = 0.85f,
            glyphWidthRatio = 0.68f,
          ).sp
        val riftHubVersionSp =
          computeAutoFitMonospaceSp(
            text = headerStatusText,
            availableWidthDp = centerTextAvailableWidthDp,
            maxByHeightSp = floatingPockets.centerSubtitleSp,
            minSp = 8.4f,
            maxSp = floatingPockets.centerSubtitleSp,
            letterSpacingSp = 0.35f,
            glyphWidthRatio = 0.66f,
          ).sp

        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "RIFT HUB",
            color = Color.White,
            fontSize = riftHubTitleSp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.85.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            modifier = Modifier.testTag("hub_top_header_title_text"),
          )
          Text(
            text = headerStatusText,
            color = if (isNetworkOnline) Color(0xFF00F5D4) else Color(0xFFFACC15),
            fontSize = riftHubVersionSp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.35.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            modifier = Modifier.testTag("hub_top_header_version_text"),
          )
        }
      }

      // Top-Right Pocket: Active Rift Name (CONVERGENCE) + Compact Telemetry dead-centered at (78.8% W, 5.7% H) directly above Overwatch ring
      BoxWithConstraints(
        modifier =
          Modifier.offset(x = rightPocketX, y = sideSlotTopY)
            .width(rightPocketW)
            .height(slotHeightDp)
            .minimumInteractiveComponentSize()
            .then(
              if (hasActiveHudBorder) {
                Modifier
              } else {
                Modifier.chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = if (isRiftIntelOpen) accentPalette.primaryTrim else accentPalette.secondaryTrim,
                  secondaryBorder = accentPalette.primaryTrim,
                )
              }
            )
            .clickable { onToggleRiftIntel() }
            .padding(
              start = 10.dp,
              end = 10.dp + rightTextCutoutPadDp,
              top = 2.dp,
              bottom = 2.dp,
            )
            .testTag("nexus_overwatch_terminal_readout"),
        contentAlignment = Alignment.Center,
      ) {
        val riftSlotAvailableWidthDp = ((maxWidth.value - 6f) / safeFontScale).coerceAtLeast(64f)
        val riftTitleSp =
          computeAutoFitMonospaceSp(
            text = activeRiftTitle,
            availableWidthDp = riftSlotAvailableWidthDp,
            maxByHeightSp = floatingPockets.referenceTitleSp,
            minSp = 9.0f,
            maxSp = floatingPockets.referenceTitleSp,
            letterSpacingSp = 0.24f,
            glyphWidthRatio = 0.68f,
          ).sp
        val telemetryFontSp =
          computeAutoFitMonospaceSp(
            text = telemetrySampleText,
            availableWidthDp = (riftSlotAvailableWidthDp - 14f).coerceAtLeast(56f),
            maxByHeightSp = floatingPockets.referenceSubtitleSp,
            minSp = 7.6f,
            maxSp = floatingPockets.referenceSubtitleSp,
            letterSpacingSp = 0.05f,
            glyphWidthRatio = 0.65f,
          ).sp

        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterVertically),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = activeRiftTitle,
            color = if (isRiftIntelOpen) Color(0xFF00F5D4) else Color(0xFFF8FAFC),
            fontSize = riftTitleSp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.24.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            modifier = Modifier.testTag("hub_top_rift_name_text"),
          )
          Row(
            modifier = Modifier.testTag("nexus_overwatch_telemetry_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.5.dp, Alignment.CenterHorizontally),
          ) {
            Text(
              text = "$countdownText •",
              color = Color(0xFF00F5D4),
              fontSize = telemetryFontSp,
              fontWeight = FontWeight.ExtraBold,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            ResonanceCrestIcon(sizeDp = 10.dp)
            Text(
              text = "$formattedAvgResonance •",
              color = Color(0xFFFFD700),
              fontSize = telemetryFontSp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            Text(
              text = pilotCountLabel,
              color = if (humanCount > 0) Color(0xFF7DD3FC) else Color(0xFFE2E8F0),
              fontSize = telemetryFontSp,
              fontWeight = FontWeight.ExtraBold,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            if (overwatchZoom > 1.03f) {
              Box(
                modifier =
                  Modifier.clickable { onResetOverwatchCamera() }
                    .padding(horizontal = 2.dp, vertical = 0.dp)
                    .testTag("nexus_overwatch_zoom_reset"),
              ) {
                Text(
                  text = "1x",
                  color = Color(0xFF00F5D4),
                  fontSize = telemetryFontSp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  textAlign = TextAlign.Center,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                  style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Clock-face 3:00 heading for the Rift Hub left-stage Charged Ship preview.
 * All 8 canonical ship sprites (Pulsar=1, Quasar=4, Orion=5, Umbra=6, Solaris=7, Manta=8, Eclipse=9,
 * Rift Frame=10) are pre-baked facing +X (3 o'clock, 0 rad) in screen coordinates (+X right, +Y down),
 * so resolving each hull's native offset to 0f rad aims every hull consistently to 3:00.
 */
internal const val HUB_CHARGED_SHIP_HEADING_RAD: Float = 0f

internal fun resolveHubChargedShipHeadingRad(shipId: Int): Float =
  when (shipId) {
    1, 4, 5, 6, 7, 8, 9, 10 -> HUB_CHARGED_SHIP_HEADING_RAD
    else -> HUB_CHARGED_SHIP_HEADING_RAD
  }

internal const val HUB_BUTTON_FLASH_AND_DRAG_HIGHLIGHT_DISABLED: Boolean = true

internal object HubNoFlashIndication : IndicationNodeFactory {
  override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}

  override fun hashCode(): Int = 0

  override fun equals(other: Any?): Boolean = other === this
}

internal fun formatHubKillsDeaths(eliminations: Long, deaths: Long): String {
  val safeElims = eliminations.coerceAtLeast(0L)
  val safeDeaths = deaths.coerceAtLeast(0L)
  return "$safeElims / $safeDeaths"
}

internal data class HubOverwatchShellGeometry(
  val rootWidthDp: Float,
  val rootHeightDp: Float,
  val scaleY: Float,
  val ringScale: Float,
  val topScale: Float,
  val topRailBottomDp: Float,
  val bottomRailTopDp: Float,
  val bottomDockTopDp: Float,
  val leftPillarRightDp: Float,
  val topLeftBlockRightDp: Float,
  val topCenterBlockLeftDp: Float,
  val topCenterBlockRightDp: Float,
  val topRightBlockLeftDp: Float,
  val ringOuterLeftDp: Float,
  val ringOuterRightDp: Float,
  val ringBodyTopDp: Float,
  val ringBodyBottomDp: Float,
  val ringCleanOuterRadiusDp: Float,
  val ringApertureDiameterDp: Float,
  val ringApertureCenterXDp: Float,
  val ringApertureCenterYDp: Float,
  val topLeftPocketLeftDp: Float,
  val topLeftPocketWidthDp: Float,
  val topLeftPocketCenterXDp: Float,
  val topLeftPocketMidYDp: Float,
  val topCenterPocketLeftDp: Float,
  val topCenterPocketWidthDp: Float,
  val topCenterPocketCenterXDp: Float,
  val topCenterPocketMidYDp: Float,
  val topRightPocketLeftDp: Float,
  val topRightPocketWidthDp: Float,
  val topRightPocketCenterXDp: Float,
  val topRightPocketMidYDp: Float,
)

internal data class HubFloatingTopPocketsLayout(
  val referenceConvergenceWidthDp: Float,
  val referenceConvergenceHeightDp: Float,
  val referenceScale: Float,
  val referenceTitleSp: Float,
  val referenceSubtitleSp: Float,
  val leftPocketLeftDp: Float,
  val leftPocketWidthDp: Float,
  val leftPocketCenterXDp: Float,
  val leftTitleSp: Float,
  val leftSubtitleSp: Float,
  val centerPocketLeftDp: Float,
  val centerPocketWidthDp: Float,
  val centerPocketCenterXDp: Float,
  val centerTitleSp: Float,
  val centerSubtitleSp: Float,
  val rightPocketLeftDp: Float,
  val rightPocketWidthDp: Float,
  val rightPocketCenterXDp: Float,
  val slotTopYDp: Float,
  val slotHeightDp: Float,
  val pocketMidYDp: Float,
)

internal data class HubIntegratedOverwatchApertureMetrics(
  val portalDiameterDp: Float,
  val portalLeftDp: Float,
  val portalTopInStageDp: Float,
  val outerRingLeftDp: Float,
)

internal data class HubPhoneStageMetrics(
  val middleColWidthDp: Float,
  val middleColLeftDp: Float,
  val shipSizeDp: Float,
  val shipLeftDp: Float,
  val shipOutwardShiftDp: Float,
  val portalDiameterDp: Float,
  val portalLeftDp: Float,
  val portalTopDp: Float,
)

internal data class HubTabletShipMetrics(
  val shipSizeDp: Float,
  val outwardShiftDp: Float,
)

internal object HubResponsiveStageLayout {
  fun computeOverwatchShellGeometry(
    rootWidthDp: Float,
    rootHeightDp: Float,
  ): HubOverwatchShellGeometry {
    val safeW = rootWidthDp.coerceAtLeast(640f)
    val safeH = rootHeightDp.coerceAtLeast(360f)
    val scaleY = safeH / HubPerimeterBayAnchors.SHELL_SRC_HEIGHT_PX
    // Expand the 1:1 circular Overwatch ring + Unstable Rift node to fill the full vertical stage height between the top rail
    // and 5-bay dock on 8.8-inch tablets (capping cleanly at 50% width on narrower screens and anchoring flush-right on ultrawide phones)
    val ringScale = minOf(scaleY, (safeW * 0.50f) / HubPerimeterBayAnchors.SHELL_RING_SLICE_WIDTH_PX)
    val topScale = ringScale
    val topRailBottomDp = HubPerimeterBayAnchors.SHELL_TOP_RAIL_BOTTOM_PX * scaleY
    val bottomDockTopDp = HubPerimeterBayAnchors.SHELL_BOTTOM_DOCK_START_Y_PX * scaleY
    val bottomRailTopDp = bottomDockTopDp
    // Match left canopy pillar horizontal scale exactly to Top-Left block (ringScale) for zero horizontal step at y=86 across tablets and phones
    val leftPillarRightDp = HubPerimeterBayAnchors.SHELL_LEFT_PILLAR_WIDTH_PX * ringScale

    // Right-stage Overwatch ring + Unstable Rift node (strict 1:1 uniform scale, expanding down to the 5-bay dock with zero lower-seam gap)
    val ringOuterRightDp = safeW
    val ringOuterWidthDp = HubPerimeterBayAnchors.SHELL_RING_SLICE_WIDTH_PX * ringScale
    val ringOuterLeftDp = (safeW - ringOuterWidthDp).coerceAtLeast(safeW * 0.48f)
    val ringBodyH = HubPerimeterBayAnchors.SHELL_RING_SLICE_HEIGHT_PX * ringScale
    val availableRingBandH = (bottomDockTopDp - topRailBottomDp).coerceAtLeast(ringBodyH)
    val ringBodyTopDp = topRailBottomDp + (availableRingBandH - ringBodyH) * 0.5f
    val ringBodyBottomDp = ringBodyTopDp + ringBodyH
    val ringCleanOuterRadiusDp = HubPerimeterBayAnchors.SHELL_RING_CLEAN_OUTER_RADIUS_PX * ringScale
    val ringApertureDiameterDp = HubPerimeterBayAnchors.SHELL_RING_APERTURE_DIAMETER_PX * ringScale
    val ringApertureCenterXDp =
      ringOuterLeftDp +
        (HubPerimeterBayAnchors.SHELL_RING_APERTURE_CENTER_X_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_START_X_PX) * ringScale
    val ringApertureCenterYDp =
      ringBodyTopDp +
        (HubPerimeterBayAnchors.SHELL_RING_APERTURE_CENTER_Y_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_TOP_PX) * ringScale

    // Top-rail sliced armor blocks (symmetric left/right letterboxes with non-overlapping center bridge across phone, ultrawide, and tablet)
    val topRightBlockW =
      (HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX - HubPerimeterBayAnchors.SHELL_TOP_RIGHT_BLOCK_START_PX) * ringScale
    val topRightBlockLeftDp = (safeW - topRightBlockW).coerceAtLeast(safeW * 0.56f)
    val rawCenterBlockW =
      (HubPerimeterBayAnchors.SHELL_TOP_CENTER_BLOCK_END_PX - HubPerimeterBayAnchors.SHELL_TOP_CENTER_BLOCK_START_PX) * topScale
    val maxNonOverlappingCenterBlockW = ((topRightBlockLeftDp - safeW * 0.5f - 4f).coerceAtLeast(100f)) * 2f
    val topCenterBlockW = minOf(rawCenterBlockW, maxNonOverlappingCenterBlockW)
    val topCenterBlockLeftDp = safeW * 0.5f - topCenterBlockW * 0.5f
    val topCenterBlockRightDp = safeW * 0.5f + topCenterBlockW * 0.5f
    val topLeftBlockRightDp =
      (HubPerimeterBayAnchors.SHELL_TOP_LEFT_BLOCK_END_PX * ringScale)
        .coerceAtMost((topCenterBlockLeftDp - 4f).coerceAtLeast(160f))

    // Compact, unclipped top pockets: Top-Center at 50% W, Top-Right CONVERGENCE dead-centered directly above the Overwatch ring,
    // and Top-Left Pilot Dossier mirrored symmetrically inside the top-left letterbox
    val pocketMidYDp = (safeH * HubPerimeterBayAnchors.TOP_SIDE_MID_Y_FRAC).coerceAtLeast(25f)
    val centerDarkGlassRatio =
      HubPerimeterBayAnchors.SHELL_TOP_CENTER_LETTERBOX_WIDTH_PX /
        (HubPerimeterBayAnchors.SHELL_TOP_CENTER_BLOCK_END_PX - HubPerimeterBayAnchors.SHELL_TOP_CENTER_BLOCK_START_PX)
    val centerPocketCenterXDp = safeW * HubPerimeterBayAnchors.TOP_CENTER_MID_X_FRAC
    val centerPocketMaxW = (safeW * 0.25f).coerceAtLeast(156f)
    val centerPocketMinW = minOf(182f, centerPocketMaxW)
    val centerPocketW =
      (topCenterBlockW * centerDarkGlassRatio)
        .coerceIn(centerPocketMinW, centerPocketMaxW)
    val centerPocketLeftDp = centerPocketCenterXDp - centerPocketW * 0.5f
    val centerPocketRightDp = centerPocketLeftDp + centerPocketW

    val rightPocketRefCapW = minOf((safeW * 0.22f).coerceAtLeast(140f), centerPocketW)
    val rightPocketRefMinW = minOf(180f, rightPocketRefCapW)
    val rightPocketRefW =
      (HubPerimeterBayAnchors.SHELL_TOP_RIGHT_LETTERBOX_WIDTH_PX * ringScale)
        .coerceIn(rightPocketRefMinW, rightPocketRefCapW)

    val rightPocketMaxW = (safeW - centerPocketRightDp - 20f).coerceAtLeast(160f)
    val rightPocketW = rightPocketRefW.coerceAtMost(rightPocketMaxW)
    val rightPocketLeftDp =
      (ringApertureCenterXDp - rightPocketW * 0.5f)
        .coerceIn(
          centerPocketRightDp + 6f,
          (safeW - rightPocketW - 16f).coerceAtLeast(centerPocketRightDp + 6f),
        )
    val rightPocketCenterXDp = rightPocketLeftDp + rightPocketW * 0.5f

    val leftPocketMaxW = (centerPocketLeftDp - 20f).coerceAtLeast(160f)
    val leftPocketW = rightPocketW.coerceAtMost(leftPocketMaxW)
    val desiredLeftCenterX = safeW - rightPocketCenterXDp
    val leftPocketLeftDp =
      (desiredLeftCenterX - leftPocketW * 0.5f)
        .coerceIn(16f, (centerPocketLeftDp - leftPocketW - 6f).coerceAtLeast(16f))
    val leftPocketCenterXDp = leftPocketLeftDp + leftPocketW * 0.5f

    return HubOverwatchShellGeometry(
      rootWidthDp = safeW,
      rootHeightDp = safeH,
      scaleY = scaleY,
      ringScale = ringScale,
      topScale = topScale,
      topRailBottomDp = topRailBottomDp,
      bottomRailTopDp = bottomRailTopDp,
      bottomDockTopDp = bottomDockTopDp,
      leftPillarRightDp = leftPillarRightDp,
      topLeftBlockRightDp = topLeftBlockRightDp,
      topCenterBlockLeftDp = topCenterBlockLeftDp,
      topCenterBlockRightDp = topCenterBlockRightDp,
      topRightBlockLeftDp = topRightBlockLeftDp,
      ringOuterLeftDp = ringOuterLeftDp,
      ringOuterRightDp = ringOuterRightDp,
      ringBodyTopDp = ringBodyTopDp,
      ringBodyBottomDp = ringBodyBottomDp,
      ringCleanOuterRadiusDp = ringCleanOuterRadiusDp,
      ringApertureDiameterDp = ringApertureDiameterDp,
      ringApertureCenterXDp = ringApertureCenterXDp,
      ringApertureCenterYDp = ringApertureCenterYDp,
      topLeftPocketLeftDp = leftPocketLeftDp,
      topLeftPocketWidthDp = leftPocketW,
      topLeftPocketCenterXDp = leftPocketCenterXDp,
      topLeftPocketMidYDp = pocketMidYDp,
      topCenterPocketLeftDp = centerPocketLeftDp,
      topCenterPocketWidthDp = centerPocketW,
      topCenterPocketCenterXDp = centerPocketCenterXDp,
      topCenterPocketMidYDp = pocketMidYDp,
      topRightPocketLeftDp = rightPocketLeftDp,
      topRightPocketWidthDp = rightPocketW,
      topRightPocketCenterXDp = rightPocketCenterXDp,
      topRightPocketMidYDp = pocketMidYDp,
    )
  }

  /**
   * Uses the top-right CONVERGENCE pocket as the measured reference size & typography scale,
   * driving the top-left Pilot Dossier pocket and top-center RIFT HUB pocket from that compact
   * reference so all 3 top pockets stay crisp, centered, and unclipped across stretched phones,
   * Studio previews, and 8.8-inch tablets.
   */
  fun computeFloatingTopPocketsLayout(
    shellGeom: HubOverwatchShellGeometry,
    topBarHeightDp: Float,
    pilotIdentityLabel: String,
    headerStatusText: String,
    activeRiftTitle: String,
    telemetrySampleText: String,
    fontScale: Float = 1.0f,
  ): HubFloatingTopPocketsLayout {
    val safeFontScale = fontScale.coerceAtLeast(1.0f)
    val slotHeightDp = 48f
    val refWidthDp = shellGeom.topRightPocketWidthDp
    val refScale = (refWidthDp / HubPerimeterBayAnchors.SHELL_TOP_RIGHT_LETTERBOX_WIDTH_PX).coerceIn(0.68f, 1.08f)
    val refInnerW = ((refWidthDp - 24f) / safeFontScale).coerceAtLeast(64f)
    val referenceTitleSp =
      computeAutoFitMonospaceSp(
        text = activeRiftTitle,
        availableWidthDp = refInnerW,
        maxByHeightSp = (17.4f * refScale).coerceIn(11.6f, 13.8f),
        minSp = 8.8f,
        maxSp = (17.2f * refScale).coerceIn(11.6f, 13.8f),
        letterSpacingSp = 0.22f,
        glyphWidthRatio = 0.68f,
      )
    val referenceSubtitleSp =
      computeAutoFitMonospaceSp(
        text = telemetrySampleText,
        availableWidthDp = (refInnerW - 14f).coerceAtLeast(56f),
        maxByHeightSp = (12.4f * refScale).coerceIn(8.4f, 9.8f),
        minSp = 7.4f,
        maxSp = (12.2f * refScale).coerceIn(8.4f, 9.8f),
        letterSpacingSp = 0.04f,
        glyphWidthRatio = 0.65f,
      )

    val leftInnerW = ((shellGeom.topLeftPocketWidthDp - 24f) / safeFontScale).coerceAtLeast(64f)
    val leftTitleSp =
      computeAutoFitMonospaceSp(
        text = pilotIdentityLabel,
        availableWidthDp = leftInnerW,
        maxByHeightSp = referenceTitleSp,
        minSp = 8.8f,
        maxSp = referenceTitleSp,
        letterSpacingSp = 0.14f,
        glyphWidthRatio = 0.68f,
      )
    val leftSubtitleSp =
      computeAutoFitMonospaceSp(
        text = "PILOT DOSSIER",
        availableWidthDp = leftInnerW,
        maxByHeightSp = (referenceSubtitleSp * 1.04f).coerceIn(8.2f, 10.4f),
        minSp = 8.2f,
        maxSp = (referenceSubtitleSp * 1.04f).coerceIn(8.2f, 10.4f),
        letterSpacingSp = 0.10f,
        glyphWidthRatio = 0.68f,
      )

    val centerInnerW = ((shellGeom.topCenterPocketWidthDp - 24f) / safeFontScale).coerceAtLeast(84f)
    val centerTitleCap = (referenceTitleSp * 1.12f).coerceIn(12.2f, 15.2f)
    val centerTitleSp =
      computeAutoFitMonospaceSp(
        text = "RIFT HUB",
        availableWidthDp = centerInnerW,
        maxByHeightSp = centerTitleCap,
        minSp = 10.6f,
        maxSp = centerTitleCap,
        letterSpacingSp = 0.75f,
        glyphWidthRatio = 0.68f,
      )
    val centerSubCap = (referenceSubtitleSp * 1.06f).coerceIn(8.4f, 10.4f)
    val centerSubtitleSp =
      computeAutoFitMonospaceSp(
        text = headerStatusText,
        availableWidthDp = centerInnerW,
        maxByHeightSp = centerSubCap,
        minSp = 8.2f,
        maxSp = centerSubCap,
        letterSpacingSp = 0.30f,
        glyphWidthRatio = 0.66f,
      )

    val maxTopY = (topBarHeightDp - slotHeightDp).coerceAtLeast(0f)
    val slotTopYDp = (shellGeom.topLeftPocketMidYDp - slotHeightDp * 0.5f).coerceIn(2f.coerceAtMost(maxTopY), maxTopY)
    val actualMidYDp = slotTopYDp + slotHeightDp * 0.5f

    return HubFloatingTopPocketsLayout(
      referenceConvergenceWidthDp = refWidthDp,
      referenceConvergenceHeightDp = slotHeightDp,
      referenceScale = refScale,
      referenceTitleSp = referenceTitleSp,
      referenceSubtitleSp = referenceSubtitleSp,
      leftPocketLeftDp = shellGeom.topLeftPocketLeftDp,
      leftPocketWidthDp = shellGeom.topLeftPocketWidthDp,
      leftPocketCenterXDp = shellGeom.topLeftPocketCenterXDp,
      leftTitleSp = leftTitleSp,
      leftSubtitleSp = leftSubtitleSp,
      centerPocketLeftDp = shellGeom.topCenterPocketLeftDp,
      centerPocketWidthDp = shellGeom.topCenterPocketWidthDp,
      centerPocketCenterXDp = shellGeom.topCenterPocketCenterXDp,
      centerTitleSp = centerTitleSp,
      centerSubtitleSp = centerSubtitleSp,
      rightPocketLeftDp = shellGeom.topRightPocketLeftDp,
      rightPocketWidthDp = shellGeom.topRightPocketWidthDp,
      rightPocketCenterXDp = shellGeom.topRightPocketCenterXDp,
      slotTopYDp = slotTopYDp,
      slotHeightDp = slotHeightDp,
      pocketMidYDp = actualMidYDp,
    )
  }

  internal data class HubTopLeftHelmHitbox(
    val leftDp: Float,
    val topDp: Float,
    val widthDp: Float,
    val heightDp: Float,
    val iconCenterXDp: Float = leftDp + widthDp * 0.5f,
    val iconCenterYDp: Float = topDp + heightDp * 0.5f,
    val iconRadiusDp: Float = minOf(widthDp, heightDp) * 0.36f,
  ) {
    val sizeDp: Float get() = minOf(widthDp, heightDp)
    val centerXDp: Float get() = leftDp + widthDp * 0.5f
    val centerYDp: Float get() = topDp + heightDp * 0.5f
    val rightDp: Float get() = leftDp + widthDp
    val bottomDp: Float get() = topDp + heightDp
  }

  /**
   * Computes the full-button, unclipped >= 48dp Helm Systems corner hitbox spanning the entire visible
   * top-left gear/rift icon (including its lower half below the y=86px top rail and generous curved-phone
   * outer-edge padding anchored at (0, 0)) while remaining strictly clear of the Pilot Dossier pocket.
   */
  fun computeTopLeftHelmHitbox(
    shellGeom: HubOverwatchShellGeometry,
    @Suppress("UNUSED_PARAMETER") topBarHeightDp: Float = 65f,
    cutoutLeftDp: Float = 0f,
  ): HubTopLeftHelmHitbox {
    val visibleRightDp = HubPerimeterBayAnchors.SHELL_TOP_LEFT_HELM_ICON_RIGHT_PX * shellGeom.ringScale
    val visibleBottomDp = HubPerimeterBayAnchors.SHELL_TOP_LEFT_HELM_ICON_BOTTOM_PX * shellGeom.scaleY
    val safeEdgePadDp = 8f
    val maxRightClearOfDossier = (shellGeom.topLeftPocketLeftDp - 4f).coerceAtLeast(48f)
    val desiredRightDp = maxOf(visibleRightDp + safeEdgePadDp, cutoutLeftDp + 48f, 48f)
    val widthDp = desiredRightDp.coerceAtMost(maxRightClearOfDossier).coerceAtLeast(48f)
    val heightDp = maxOf(visibleBottomDp + safeEdgePadDp, 48f)
    val iconCenterXDp =
      (HubPerimeterBayAnchors.SHELL_TOP_LEFT_HELM_ICON_CENTER_X_PX * shellGeom.ringScale)
        .coerceIn(22f, (widthDp - 16f).coerceAtLeast(22f))
    val iconCenterYDp =
      (HubPerimeterBayAnchors.SHELL_TOP_LEFT_HELM_ICON_CENTER_Y_PX * shellGeom.scaleY)
        .coerceIn(22f, (heightDp - 16f).coerceAtLeast(22f))
    val iconRadiusDp =
      (HubPerimeterBayAnchors.SHELL_TOP_LEFT_HELM_ICON_DIAMETER_PX * 0.36f * minOf(shellGeom.ringScale, shellGeom.scaleY))
        .coerceIn(18f, 34f)
    return HubTopLeftHelmHitbox(
      leftDp = 0f,
      topDp = 0f,
      widthDp = widthDp,
      heightDp = heightDp,
      iconCenterXDp = iconCenterXDp,
      iconCenterYDp = iconCenterYDp,
      iconRadiusDp = iconRadiusDp,
    )
  }

  fun computeIntegratedOverwatchApertureMetrics(
    rootWidthDp: Float,
    rootHeightDp: Float,
    topBarHeightDp: Float,
    stageBodyHeightDp: Float,
  ): HubIntegratedOverwatchApertureMetrics {
    val shell = computeOverwatchShellGeometry(rootWidthDp = rootWidthDp, rootHeightDp = rootHeightDp)
    val safeStageH = stageBodyHeightDp.coerceAtLeast(220f)
    val portalDiameter = minOf(shell.ringApertureDiameterDp, safeStageH - 4f).coerceIn(220f, 440f)
    val minPortalLeft = shell.rootWidthDp * 0.50f
    val maxPortalLeft = (shell.rootWidthDp - portalDiameter - 4f).coerceAtLeast(minPortalLeft)
    val portalLeft = (shell.ringApertureCenterXDp - portalDiameter * 0.5f).coerceIn(minPortalLeft, maxPortalLeft)
    val portalTopInStage =
      (shell.ringApertureCenterYDp - topBarHeightDp - portalDiameter * 0.5f)
        .coerceIn(2f, (safeStageH - portalDiameter - 2f).coerceAtLeast(2f))
    return HubIntegratedOverwatchApertureMetrics(
      portalDiameterDp = portalDiameter,
      portalLeftDp = portalLeft,
      portalTopInStageDp = portalTopInStage,
      outerRingLeftDp = shell.ringOuterLeftDp,
    )
  }

  fun computePhoneStageMetrics(
    stageWidthDp: Float,
    stageHeightDp: Float,
    screenAspect: Float,
    integratedAperture: HubIntegratedOverwatchApertureMetrics? = null,
  ): HubPhoneStageMetrics {
    val safeW = stageWidthDp.coerceAtLeast(640f)
    val safeH = stageHeightDp.coerceAtLeast(240f)
    val edgePadDp = (safeW * 0.014f).coerceIn(10f, 16f)
    val gapDp = (safeW * 0.010f).coerceIn(8f, 14f)

    val middleColW: Float
    val middleColLeft: Float
    val portalDiameter: Float
    val portalLeft: Float
    val portalTop: Float

    if (integratedAperture != null) {
      portalDiameter = integratedAperture.portalDiameterDp
      portalLeft = integratedAperture.portalLeftDp
      portalTop = integratedAperture.portalTopInStageDp
      middleColW = (safeW * 0.190f).coerceIn(172f, 196f)
      val maxMiddleRight = minOf(integratedAperture.outerRingLeftDp - 6f, portalLeft - 8f)
      val desiredMiddleLeft = (safeW - middleColW) * 0.5f
      middleColLeft =
        desiredMiddleLeft.coerceIn(
          edgePadDp + 246f + gapDp,
          (maxMiddleRight - middleColW).coerceAtLeast(edgePadDp + 220f),
        )
    } else {
      middleColW = (safeW * 0.21f).coerceIn(176f, 208f)
      middleColLeft = (safeW - middleColW) * 0.5f
      val middleColRight = middleColLeft + middleColW
      val rightLaneLeft = middleColRight + gapDp
      val rightLaneRight = safeW - edgePadDp
      val rightLaneW = (rightLaneRight - rightLaneLeft).coerceAtLeast(180f)
      portalDiameter = minOf(rightLaneW - 4f, safeH - 16f).coerceIn(240f, 356f)
      portalLeft =
        (rightLaneLeft + (rightLaneW - portalDiameter) * 0.5f)
          .coerceIn(rightLaneLeft, (rightLaneRight - portalDiameter).coerceAtLeast(rightLaneLeft))
      portalTop = ((safeH - portalDiameter) * 0.5f).coerceAtLeast(0f)
    }

    val leftLaneLeft = edgePadDp
    val leftLaneRight = (middleColLeft - gapDp).coerceAtLeast(leftLaneLeft + 180f)
    val leftLaneW = (leftLaneRight - leftLaneLeft).coerceAtLeast(180f)
    val shipSize = minOf(leftLaneW - 14f, safeH - 36f).coerceIn(216f, 308f)
    val leftLaneCenterX = leftLaneLeft + leftLaneW * 0.5f
    val centeredShipLeft = leftLaneCenterX - shipSize * 0.5f
    val desiredOutwardShift =
      ((shipSize - 240f).coerceAtLeast(0f) * 0.09f + (screenAspect - 1.76f).coerceAtLeast(0f) * 14f)
        .coerceIn(4f, 24f)
    val maxShipLeft = (leftLaneRight - shipSize).coerceAtLeast(leftLaneLeft)
    val shipLeft = (centeredShipLeft - desiredOutwardShift).coerceIn(leftLaneLeft, maxShipLeft)
    val actualOutwardShift = (centeredShipLeft - shipLeft).coerceAtLeast(0f)

    return HubPhoneStageMetrics(
      middleColWidthDp = middleColW,
      middleColLeftDp = middleColLeft,
      shipSizeDp = shipSize,
      shipLeftDp = shipLeft,
      shipOutwardShiftDp = actualOutwardShift,
      portalDiameterDp = portalDiameter,
      portalLeftDp = portalLeft,
      portalTopDp = portalTop,
    )
  }

  fun computeTabletShipMetrics(
    columnWidthDp: Float,
    slotHeightDp: Float,
    screenAspect: Float,
  ): HubTabletShipMetrics {
    val safeColW = columnWidthDp.coerceAtLeast(200f)
    val safeSlotH = slotHeightDp.coerceAtLeast(180f)
    val shipSize = minOf(safeColW - 24f, safeSlotH - 14f).coerceIn(200f, 304f)
    val availableSlack = ((safeColW - shipSize) * 0.5f - 8f).coerceAtLeast(0f)
    val desiredShift =
      (8f + (shipSize - 240f).coerceAtLeast(0f) * 0.06f + (screenAspect - 1.50f).coerceAtLeast(0f) * 10f)
        .coerceIn(6f, 20f)
    return HubTabletShipMetrics(
      shipSizeDp = shipSize,
      outwardShiftDp = desiredShift.coerceAtMost(availableSlack),
    )
  }
}

internal object HubStageShipTiltRig {
  const val MAX_TILT_NORM: Float = 1.0f
  const val MAX_YAW_DEG: Float = 20.0f
  const val MAX_PITCH_DEG: Float = 18.0f
  const val MAX_ROLL_DEG: Float = 7.5f
  const val SPRING_STIFFNESS: Float = 72.0f
  const val SPRING_DAMPING: Float = 15.2f
  const val NEUTRAL_EPSILON: Float = 0.002f
  const val VELOCITY_EPSILON: Float = 0.005f
  const val DRAG_SENSITIVITY_SPAN_FRAC: Float = 0.42f

  // Calm 360-degree 2D spin parameters (seizure-safe speed cap, smooth damped coasting, zero circular stage disc)
  const val MAX_SPIN_VEL_DEG_PER_SEC: Float = 360.0f
  const val SPIN_DAMPING_RATE: Float = 4.6f
  const val SPIN_VEL_EPSILON: Float = 0.6f
  const val SPIN_CENTER_DEADZONE_FRAC: Float = 0.08f
  const val SPIN_LINEAR_TORQUE_DEG_PER_SPAN: Float = 240.0f
  const val STAGE_PAD_DISC_ENABLED: Boolean = false

  // Subtle 3-layer parallax offset weights (px at 240px reference draw size):
  // Rear outline silhouette -> recessed swirling Rift Core inside open socket -> foremost calm armor plate
  const val OUTLINE_OFFSET_BASE_PX: Float = -3.8f
  const val CORE_OFFSET_BASE_PX: Float = -0.6f
  const val ARMOR_OFFSET_BASE_PX: Float = 2.2f
  const val SHADOW_OFFSET_X_BASE_PX: Float = -9.5f
  const val SHADOW_OFFSET_Y_BASE_PX: Float = -7.5f
}

internal class HubStageShipTiltState {
  var tiltX: Float = 0f
    private set
  var tiltY: Float = 0f
    private set
  var velX: Float = 0f
    private set
  var velY: Float = 0f
    private set
  var spinDeg: Float = 0f
    private set
  var spinVelDegPerSec: Float = 0f
    private set
  var isDragging: Boolean = false
    private set
  var isSpringActive: Boolean by mutableStateOf(false)
    private set
  var renderTick: Int by mutableIntStateOf(0)
    private set

  private fun wrapAngle360(deg: Float): Float {
    val m = deg % 360f
    return if (m < 0f) m + 360f else m
  }

  fun beginDrag() {
    isDragging = true
    isSpringActive = false
    velX = 0f
    velY = 0f
    spinVelDegPerSec = 0f
    renderTick++
  }

  fun applyDragDelta(dxPx: Float, dyPx: Float, stageSpanPx: Float) {
    if (!dxPx.isFinite() || !dyPx.isFinite()) return
    val denom = (stageSpanPx * HubStageShipTiltRig.DRAG_SENSITIVITY_SPAN_FRAC).coerceAtLeast(36f)
    var nx = (tiltX + dxPx / denom).coerceIn(-HubStageShipTiltRig.MAX_TILT_NORM, HubStageShipTiltRig.MAX_TILT_NORM)
    var ny = (tiltY + dyPx / denom).coerceIn(-HubStageShipTiltRig.MAX_TILT_NORM, HubStageShipTiltRig.MAX_TILT_NORM)
    val mag = hypot(nx, ny)
    if (mag > HubStageShipTiltRig.MAX_TILT_NORM && mag > 0.0001f) {
      val inv = HubStageShipTiltRig.MAX_TILT_NORM / mag
      nx *= inv
      ny *= inv
    }
    tiltX = nx
    tiltY = ny
    velX = 0f
    velY = 0f
    isDragging = true
    isSpringActive = false
    renderTick++
  }

  fun applySpinDeltaDeg(deltaDeg: Float, dtSec: Float = 1f / 60f) {
    if (!deltaDeg.isFinite()) return
    spinDeg = wrapAngle360(spinDeg + deltaDeg)
    val safeDt = dtSec.coerceAtLeast(1f / 120f)
    val instVel =
      (deltaDeg / safeDt).coerceIn(
        -HubStageShipTiltRig.MAX_SPIN_VEL_DEG_PER_SEC,
        HubStageShipTiltRig.MAX_SPIN_VEL_DEG_PER_SEC,
      )
    spinVelDegPerSec = spinVelDegPerSec * 0.45f + instVel * 0.55f
    isDragging = true
    isSpringActive = false
    renderTick++
  }

  fun applySpinAndTiltDrag(
    prevX: Float,
    prevY: Float,
    curX: Float,
    curY: Float,
    centerX: Float,
    centerY: Float,
    stageSpanPx: Float,
    dtSec: Float = 1f / 60f,
  ) {
    if (!prevX.isFinite() || !prevY.isFinite() || !curX.isFinite() || !curY.isFinite()) return
    val dx = curX - prevX
    val dy = curY - prevY
    applyDragDelta(dx, dy, stageSpanPx)
    val safeSpan = stageSpanPx.coerceAtLeast(96f)
    val deadzone = (safeSpan * HubStageShipTiltRig.SPIN_CENTER_DEADZONE_FRAC).coerceAtLeast(10f)
    val rx = (prevX + curX) * 0.5f - centerX
    val ry = (prevY + curY) * 0.5f - centerY
    val rSoftSq = rx * rx + ry * ry + deadzone * deadzone
    val cross = rx * dy - ry * dx
    val polarDeg = (cross / rSoftSq) * (180f / PI.toFloat())
    val centerBlend = (1f - (abs(ry) / (deadzone * 1.8f)).coerceIn(0f, 1f))
    val linearDeg = centerBlend * (dx / safeSpan) * HubStageShipTiltRig.SPIN_LINEAR_TORQUE_DEG_PER_SPAN
    applySpinDeltaDeg(polarDeg + linearDeg, dtSec)
  }

  fun releaseDrag() {
    isDragging = false
    val needsReturn =
      abs(tiltX) > HubStageShipTiltRig.NEUTRAL_EPSILON ||
        abs(tiltY) > HubStageShipTiltRig.NEUTRAL_EPSILON ||
        abs(velX) > HubStageShipTiltRig.VELOCITY_EPSILON ||
        abs(velY) > HubStageShipTiltRig.VELOCITY_EPSILON ||
        abs(spinVelDegPerSec) > HubStageShipTiltRig.SPIN_VEL_EPSILON
    if (!needsReturn) {
      tiltX = 0f
      tiltY = 0f
      velX = 0f
      velY = 0f
      spinVelDegPerSec = 0f
      isSpringActive = false
    } else {
      isSpringActive = true
    }
    renderTick++
  }

  fun stepSpring(dtSec: Float): Boolean {
    if (isDragging) return false
    val dt = dtSec.coerceIn(0f, 0.05f)
    if (dt <= 0f) return isSpringActive
    val ax = -HubStageShipTiltRig.SPRING_STIFFNESS * tiltX - HubStageShipTiltRig.SPRING_DAMPING * velX
    val ay = -HubStageShipTiltRig.SPRING_STIFFNESS * tiltY - HubStageShipTiltRig.SPRING_DAMPING * velY
    velX += ax * dt
    velY += ay * dt
    var nx = (tiltX + velX * dt).coerceIn(-HubStageShipTiltRig.MAX_TILT_NORM, HubStageShipTiltRig.MAX_TILT_NORM)
    var ny = (tiltY + velY * dt).coerceIn(-HubStageShipTiltRig.MAX_TILT_NORM, HubStageShipTiltRig.MAX_TILT_NORM)
    val mag = hypot(nx, ny)
    if (mag > HubStageShipTiltRig.MAX_TILT_NORM && mag > 0.0001f) {
      val inv = HubStageShipTiltRig.MAX_TILT_NORM / mag
      nx *= inv
      ny *= inv
    }
    tiltX = nx
    tiltY = ny

    if (abs(spinVelDegPerSec) > HubStageShipTiltRig.SPIN_VEL_EPSILON) {
      spinDeg = wrapAngle360(spinDeg + spinVelDegPerSec * dt)
      spinVelDegPerSec *= exp(-HubStageShipTiltRig.SPIN_DAMPING_RATE * dt)
      if (abs(spinVelDegPerSec) <= HubStageShipTiltRig.SPIN_VEL_EPSILON) {
        spinVelDegPerSec = 0f
      }
    } else {
      spinVelDegPerSec = 0f
    }

    val settled =
      abs(tiltX) < HubStageShipTiltRig.NEUTRAL_EPSILON &&
        abs(tiltY) < HubStageShipTiltRig.NEUTRAL_EPSILON &&
        abs(velX) < HubStageShipTiltRig.VELOCITY_EPSILON &&
        abs(velY) < HubStageShipTiltRig.VELOCITY_EPSILON &&
        abs(spinVelDegPerSec) <= HubStageShipTiltRig.SPIN_VEL_EPSILON
    if (settled) {
      tiltX = 0f
      tiltY = 0f
      velX = 0f
      velY = 0f
      spinVelDegPerSec = 0f
      isSpringActive = false
    } else {
      isSpringActive = true
    }
    renderTick++
    return isSpringActive
  }

  fun resetNeutral() {
    tiltX = 0f
    tiltY = 0f
    velX = 0f
    velY = 0f
    spinDeg = 0f
    spinVelDegPerSec = 0f
    isDragging = false
    isSpringActive = false
    renderTick++
  }

  fun computeLayerOffsets(
    drawSizePx: Float,
    outOffsets: FloatArray,
    effTiltX: Float = tiltX,
    effTiltY: Float = tiltY,
  ) {
    if (outOffsets.size < 6) return
    val scale = (drawSizePx / 240f).coerceIn(0.45f, 1.85f)
    outOffsets[0] = effTiltX * HubStageShipTiltRig.OUTLINE_OFFSET_BASE_PX * scale
    outOffsets[1] = effTiltY * HubStageShipTiltRig.OUTLINE_OFFSET_BASE_PX * scale
    outOffsets[2] = effTiltX * HubStageShipTiltRig.CORE_OFFSET_BASE_PX * scale
    outOffsets[3] = effTiltY * HubStageShipTiltRig.CORE_OFFSET_BASE_PX * scale
    outOffsets[4] = effTiltX * HubStageShipTiltRig.ARMOR_OFFSET_BASE_PX * scale
    outOffsets[5] = effTiltY * HubStageShipTiltRig.ARMOR_OFFSET_BASE_PX * scale
  }
}

internal object HubStageShipArtworkPolicy {
  const val USE_FULL_UNDOWNSAMPLED_DECODE: Boolean = true
  const val USE_PBR_SOBEL_NORMAL_OVERLAY: Boolean = false
  const val USE_PIXELATED_OUTLINE_FRINGE: Boolean = false
  const val ENABLE_EDGE_PRESERVING_DEGRAIN: Boolean = true
  const val ENABLE_MITCHELL_BICUBIC_UPSCALE: Boolean = true
  const val MIN_STAGE_SUPERSAMPLE_PX: Int = 512
  const val MAX_STAGE_DECODE_PX: Int = 2048
  const val DEGRAIN_COLOR_SIGMA: Float = 16.0f
  val STAGE_FILTER_QUALITY: FilterQuality = FilterQuality.High

  internal val QUASAR_FALLBACK_CORE_SOCKET: AuthoredCoreSocket = AuthoredCoreSocket(0.369f, 0.502f, 0.092f)
  internal val QUASAR_RAW_CORE_SOCKET: AuthoredCoreSocket = AuthoredCoreSocket(0.399f, 0.402f, 0.088f)

  /**
   * Mitchell-Netravali (`B = 1/3, C = 1/3`) cubic reconstruction kernel: minimizes diagonal
   * stair-stepping while avoiding dark/bright edge ringing halos around metallic seams.
   */
  internal fun mitchellNetravaliWeight(distance: Float): Float {
    val t = abs(distance)
    return when {
      t < 1f -> ((21f * t - 36f) * t * t + 16f) / 18f
      t < 2f -> (((-7f * t + 36f) * t - 60f) * t + 32f) / 18f
      else -> 0f
    }
  }

  /**
   * Computes crisp Hub stage target dimensions from decoded native source dimensions.
   * Never downscales native high-resolution drawables (`>= MIN_STAGE_SUPERSAMPLE_PX`), and
   * smoothly upscales compact sources (`< 512px`) to `512px` preserving exact aspect ratio.
   */
  internal fun computeStageTargetDimensions(srcWidth: Int, srcHeight: Int): Pair<Int, Int> {
    val w = srcWidth.coerceAtLeast(1)
    val h = srcHeight.coerceAtLeast(1)
    val maxDim = maxOf(w, h)
    if (!ENABLE_MITCHELL_BICUBIC_UPSCALE || maxDim < 32 || maxDim >= MIN_STAGE_SUPERSAMPLE_PX) {
      return w to h
    }
    val scale = MIN_STAGE_SUPERSAMPLE_PX.toFloat() / maxDim.toFloat()
    val dstW = (w * scale).roundToInt().coerceIn(w, MAX_STAGE_DECODE_PX)
    val dstH = (h * scale).roundToInt().coerceIn(h, MAX_STAGE_DECODE_PX)
    return dstW to dstH
  }
}

internal data class HubStageShipArtworkEntry(
  val shipId: Int,
  val trimStyle: Int,
  val sourceWidth: Int,
  val sourceHeight: Int,
  val stageBitmap: android.graphics.Bitmap,
  val stageImageBitmap: ImageBitmap,
  val coreSocket: AuthoredCoreSocket,
  val deGrained: Boolean,
  val bicubicUpscaled: Boolean,
)

internal object HubStageShipArtworkCache {
  private val cacheLock = Any()
  private val entries = LinkedHashMap<Long, HubStageShipArtworkEntry>(16, 0.75f, true)
  private var cachedSpriteRev: Int = -1
  private var cachedArtSet: Int = -1
  private const val MAX_CACHE_ENTRIES: Int = 24

  internal fun clearForTests() {
    synchronized(cacheLock) {
      entries.clear()
      cachedSpriteRev = -1
      cachedArtSet = -1
    }
  }

  private fun decodeFullResDrawable(
    context: Context,
    candidateNames: List<String>,
  ): android.graphics.Bitmap? {
    var resolvedResId = 0
    for (name in candidateNames) {
      if (name.isEmpty()) continue
      val resId =
        try {
          context.resources.getIdentifier(name, "drawable", context.packageName)
        } catch (_: Throwable) {
          0
        }
      if (resId != 0) {
        resolvedResId = resId
        break
      }
    }
    if (resolvedResId == 0) return null
    val decodeOpts =
      BitmapFactory.Options().apply {
        inScaled = false
        inSampleSize = 1
        inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
        inMutable = false
      }
    val raw =
      runCatching {
        BitmapFactory.decodeResource(context.resources, resolvedResId, decodeOpts)
          ?: context.resources.openRawResource(resolvedResId).use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
          }
      }.getOrNull() ?: return null
    if (raw.width <= 0 || raw.height <= 0) {
      raw.recycle()
      return null
    }
    val argb =
      if (raw.config == android.graphics.Bitmap.Config.ARGB_8888) {
        raw
      } else {
        val copied = raw.copy(android.graphics.Bitmap.Config.ARGB_8888, false)
        if (copied != null) {
          raw.recycle()
          copied
        } else {
          raw
        }
      }
    return argb
  }

  /**
   * Gentle 3x3 edge-preserving bilateral de-grain pass applied strictly inside opaque interior
   * armor pixels (`alpha >= 224` with opaque neighborhood) to smooth micro-speckling and WebP
   * compression grain while preserving dark panel seams, specular highlights, and crisp edges.
   */
  internal fun applyEdgePreservingDeGrain(
    pixels: IntArray,
    w: Int,
    h: Int,
    colorSigma: Float = HubStageShipArtworkPolicy.DEGRAIN_COLOR_SIGMA,
  ): IntArray {
    if (w < 4 || h < 4 || pixels.size < w * h) return pixels.copyOf()
    val out = pixels.copyOf()
    val invTwoSigmaSq = 1f / (2f * colorSigma.coerceAtLeast(4f) * colorSigma.coerceAtLeast(4f))
    val spatialWeights =
      floatArrayOf(
        0.50f, 0.78f, 0.50f,
        0.78f, 1.00f, 0.78f,
        0.50f, 0.78f, 0.50f,
      )
    for (y in 1 until h - 1) {
      val rowOff = y * w
      for (x in 1 until w - 1) {
        val centerIdx = rowOff + x
        val cPx = pixels[centerIdx]
        val cA = (cPx ushr 24) and 0xFF
        if (cA < 224) continue
        val cR = (cPx ushr 16) and 0xFF
        val cG = (cPx ushr 8) and 0xFF
        val cB = cPx and 0xFF

        // Skip perimeter/socket-edge pixels so silhouette & core-socket cutouts stay razor-sharp
        var allNeighborsOpaque = true
        var wSum = 0f
        var rSum = 0f
        var gSum = 0f
        var bSum = 0f
        var kIdx = 0
        for (dy in -1..1) {
          val nRow = (y + dy) * w
          for (dx in -1..1) {
            val nPx = pixels[nRow + x + dx]
            val nA = (nPx ushr 24) and 0xFF
            if (nA < 200) {
              allNeighborsOpaque = false
              break
            }
            val nR = (nPx ushr 16) and 0xFF
            val nG = (nPx ushr 8) and 0xFF
            val nB = nPx and 0xFF
            val dR = (nR - cR).toFloat()
            val dG = (nG - cG).toFloat()
            val dB = (nB - cB).toFloat()
            val colorDistSq = dR * dR + dG * dG + dB * dB
            val weight = spatialWeights[kIdx] * exp(-colorDistSq * invTwoSigmaSq)
            wSum += weight
            rSum += nR * weight
            gSum += nG * weight
            bSum += nB * weight
            kIdx++
          }
          if (!allNeighborsOpaque) break
        }
        if (allNeighborsOpaque && wSum > 0.001f) {
          val outR = (rSum / wSum + 0.5f).toInt().coerceIn(0, 255)
          val outG = (gSum / wSum + 0.5f).toInt().coerceIn(0, 255)
          val outB = (bSum / wSum + 0.5f).toInt().coerceIn(0, 255)
          out[centerIdx] = (cA shl 24) or (outR shl 16) or (outG shl 8) or outB
        }
      }
    }
    return out
  }

  /**
   * Separable 2-pass premultiplied-alpha Mitchell-Netravali (`B = 1/3, C = 1/3`) bicubic scaler.
   * Produces smooth anti-aliased diagonal contours with zero dark alpha fringe and zero ringing.
   */
  internal fun upscaleMitchellBicubicPremultiplied(
    srcPixels: IntArray,
    srcW: Int,
    srcH: Int,
    dstW: Int,
    dstH: Int,
  ): IntArray {
    if (srcW <= 0 || srcH <= 0 || dstW <= 0 || dstH <= 0) return IntArray(0)
    if (srcW == dstW && srcH == dstH) return srcPixels.copyOf()

    val maxSrcX = srcW - 1
    val maxSrcY = srcH - 1
    val xIdxTable = IntArray(dstW * 4)
    val xWeightTable = FloatArray(dstW * 4)
    val xScale = srcW.toFloat() / dstW.toFloat()
    for (dx in 0 until dstW) {
      val srcPos = (dx + 0.5f) * xScale - 0.5f
      val base = kotlin.math.floor(srcPos.toDouble()).toInt()
      val frac = srcPos - base.toFloat()
      val tOff = dx * 4
      var wSum = 0f
      for (k in 0..3) {
        val sx = (base - 1 + k).coerceIn(0, maxSrcX)
        val w = HubStageShipArtworkPolicy.mitchellNetravaliWeight((k - 1).toFloat() - frac)
        xIdxTable[tOff + k] = sx
        xWeightTable[tOff + k] = w
        wSum += w
      }
      if (wSum > 0.0001f) {
        val inv = 1f / wSum
        for (k in 0..3) xWeightTable[tOff + k] *= inv
      }
    }

    val yIdxTable = IntArray(dstH * 4)
    val yWeightTable = FloatArray(dstH * 4)
    val yScale = srcH.toFloat() / dstH.toFloat()
    for (dy in 0 until dstH) {
      val srcPos = (dy + 0.5f) * yScale - 0.5f
      val base = kotlin.math.floor(srcPos.toDouble()).toInt()
      val frac = srcPos - base.toFloat()
      val tOff = dy * 4
      var wSum = 0f
      for (k in 0..3) {
        val sy = (base - 1 + k).coerceIn(0, maxSrcY)
        val w = HubStageShipArtworkPolicy.mitchellNetravaliWeight((k - 1).toFloat() - frac)
        yIdxTable[tOff + k] = sy
        yWeightTable[tOff + k] = w
        wSum += w
      }
      if (wSum > 0.0001f) {
        val inv = 1f / wSum
        for (k in 0..3) yWeightTable[tOff + k] *= inv
      }
    }

    // Horizontal pass into premultiplied float RGBA buffer (srcH x dstW)
    val tmpSize = srcH * dstW
    val tmpA = FloatArray(tmpSize)
    val tmpR = FloatArray(tmpSize)
    val tmpG = FloatArray(tmpSize)
    val tmpB = FloatArray(tmpSize)
    val inv255 = 1f / 255f

    for (sy in 0 until srcH) {
      val srcRow = sy * srcW
      val tmpRow = sy * dstW
      for (dx in 0 until dstW) {
        val tOff = dx * 4
        var accA = 0f
        var accR = 0f
        var accG = 0f
        var accB = 0f
        for (k in 0..3) {
          val px = srcPixels[srcRow + xIdxTable[tOff + k]]
          val a = ((px ushr 24) and 0xFF).toFloat()
          if (a <= 0f) continue
          val w = xWeightTable[tOff + k]
          val aNorm = a * inv255
          accA += a * w
          accR += ((px ushr 16) and 0xFF) * aNorm * w
          accG += ((px ushr 8) and 0xFF) * aNorm * w
          accB += (px and 0xFF) * aNorm * w
        }
        val clampedA = accA.coerceIn(0f, 255f)
        val idx = tmpRow + dx
        tmpA[idx] = clampedA
        tmpR[idx] = accR.coerceIn(0f, clampedA)
        tmpG[idx] = accG.coerceIn(0f, clampedA)
        tmpB[idx] = accB.coerceIn(0f, clampedA)
      }
    }

    // Vertical pass -> un-premultiplied ARGB_8888 output (dstH x dstW)
    val dstPixels = IntArray(dstW * dstH)
    for (dy in 0 until dstH) {
      val tOff = dy * 4
      val y0 = yIdxTable[tOff] * dstW
      val y1 = yIdxTable[tOff + 1] * dstW
      val y2 = yIdxTable[tOff + 2] * dstW
      val y3 = yIdxTable[tOff + 3] * dstW
      val wy0 = yWeightTable[tOff]
      val wy1 = yWeightTable[tOff + 1]
      val wy2 = yWeightTable[tOff + 2]
      val wy3 = yWeightTable[tOff + 3]
      val dstRow = dy * dstW
      for (dx in 0 until dstW) {
        val i0 = y0 + dx
        val i1 = y1 + dx
        val i2 = y2 + dx
        val i3 = y3 + dx
        val outAf = (tmpA[i0] * wy0 + tmpA[i1] * wy1 + tmpA[i2] * wy2 + tmpA[i3] * wy3).coerceIn(0f, 255f)
        val outA = (outAf + 0.5f).toInt().coerceIn(0, 255)
        if (outA < 4) continue
        val pr = (tmpR[i0] * wy0 + tmpR[i1] * wy1 + tmpR[i2] * wy2 + tmpR[i3] * wy3).coerceIn(0f, outAf)
        val pg = (tmpG[i0] * wy0 + tmpG[i1] * wy1 + tmpG[i2] * wy2 + tmpG[i3] * wy3).coerceIn(0f, outAf)
        val pb = (tmpB[i0] * wy0 + tmpB[i1] * wy1 + tmpB[i2] * wy2 + tmpB[i3] * wy3).coerceIn(0f, outAf)
        val invA = 255f / outAf.coerceAtLeast(1f)
        val outR = (pr * invA + 0.5f).toInt().coerceIn(0, 255)
        val outG = (pg * invA + 0.5f).toInt().coerceIn(0, 255)
        val outB = (pb * invA + 0.5f).toInt().coerceIn(0, 255)
        dstPixels[dstRow + dx] = (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
      }
    }
    return dstPixels
  }

  internal fun resolveStageArtwork(
    context: Context,
    shipId: Int,
    trimStyleOverride: Int,
    lowGraphics: Boolean,
  ): HubStageShipArtworkEntry? {
    if (lowGraphics) return null
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    val effectiveTrim = trimStyleOverride.coerceIn(0, 5)
    val spriteRev = RiftSpriteBaker.spriteVisualRevision
    val artSet = RiftSpriteBaker.activeShipArtSet
    val customSalt = if (normalizedShip == 10) (RiftSpriteBaker.customShip9Version and 0xFFF) else 0
    val cacheKey =
      (customSalt.toLong() shl 20) or (normalizedShip.toLong() shl 8) or effectiveTrim.toLong()

    synchronized(cacheLock) {
      if (cachedSpriteRev != spriteRev || cachedArtSet != artSet) {
        entries.clear()
        cachedSpriteRev = spriteRev
        cachedArtSet = artSet
      }
      entries[cacheKey]?.let { existing ->
        if (!existing.stageBitmap.isRecycled) return existing
        entries.remove(cacheKey)
      }
    }

    val rawDecoded =
      decodeFullResDrawable(context, RiftSpriteBaker.canonicalShipDrawableCandidates(normalizedShip))
        ?: return null
    val rawUnaligned =
      when (normalizedShip) {
        7 -> {
          val rawScore = RiftSpriteBaker.modularPatchworkScore(rawDecoded)
          if (rawScore > 0.50f) {
            val tripodCandidate =
              decodeFullResDrawable(context, RiftSpriteBaker.canonicalShipDrawableCandidates(10))
            if (
              tripodCandidate != null &&
                RiftSpriteBaker.hasOpaqueShipPixels(tripodCandidate) &&
                RiftSpriteBaker.modularPatchworkScore(tripodCandidate) < rawScore - 0.12f
            ) {
              rawDecoded.recycle()
              tripodCandidate
            } else {
              tripodCandidate?.recycle()
              rawDecoded
            }
          } else {
            rawDecoded
          }
        }
        10 -> {
          val rawScore = RiftSpriteBaker.modularPatchworkScore(rawDecoded)
          if (RiftSpriteBaker.hasOpaqueShipPixels(rawDecoded) && rawScore <= 0.50f) {
            val patchworkCandidate =
              decodeFullResDrawable(context, RiftSpriteBaker.canonicalShipDrawableCandidates(7))
            if (
              patchworkCandidate != null &&
                RiftSpriteBaker.hasOpaqueShipPixels(patchworkCandidate) &&
                RiftSpriteBaker.modularPatchworkScore(patchworkCandidate) > rawScore + 0.12f
            ) {
              rawDecoded.recycle()
              patchworkCandidate
            } else {
              patchworkCandidate?.recycle()
              rawDecoded
            }
          } else {
            rawDecoded
          }
        }
        else -> rawDecoded
      }

    val srcW = rawUnaligned.width
    val srcH = rawUnaligned.height
    val rawBase: android.graphics.Bitmap
    val activeSocket: AuthoredCoreSocket
    if (normalizedShip == 4) {
      val detectedRawQuasarSocket =
        RiftSpriteBaker.detectCoreSocketFromArmorBitmap(
          rawUnaligned,
          HubStageShipArtworkPolicy.QUASAR_RAW_CORE_SOCKET,
        )
      val (centeredQuasar, centeredQuasarSocket) =
        RiftSpriteBaker.centerShipBitmapOnHullSilhouette(
          source = rawUnaligned,
          rawSocket = detectedRawQuasarSocket,
          fallbackSocket = HubStageShipArtworkPolicy.QUASAR_FALLBACK_CORE_SOCKET,
        )
      if (centeredQuasar !== rawUnaligned) rawUnaligned.recycle()
      rawBase = centeredQuasar
      activeSocket = centeredQuasarSocket
    } else {
      val cleanW = rawUnaligned.width
      val cleanH = rawUnaligned.height
      if (cleanW >= 16 && cleanH >= 16) {
        val cleanPx = IntArray(cleanW * cleanH)
        rawUnaligned.getPixels(cleanPx, 0, cleanW, 0, 0, cleanW, cleanH)
        if (RiftSpriteBaker.stripStrayPerimeterSpecks(cleanPx, cleanW, cleanH)) {
          val cleaned =
            android.graphics.Bitmap.createBitmap(cleanW, cleanH, android.graphics.Bitmap.Config.ARGB_8888)
          cleaned.setPixels(cleanPx, 0, cleanW, 0, 0, cleanW, cleanH)
          rawUnaligned.recycle()
          rawBase = cleaned
        } else {
          rawBase = rawUnaligned
        }
      } else {
        rawBase = rawUnaligned
      }
      val fallbackSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(normalizedShip)
      val detected = RiftSpriteBaker.detectCoreSocketFromArmorBitmap(rawBase, fallbackSocket)
      activeSocket =
        if (detected === fallbackSocket) {
          fallbackSocket
        } else {
          AuthoredCoreSocket(
            centerXFrac = detected.centerXFrac.coerceIn(0.30f, 0.70f),
            centerYFrac = detected.centerYFrac.coerceIn(0.30f, 0.70f),
            radiusFrac = detected.radiusFrac.coerceIn(0.075f, 0.165f),
          )
        }
    }

    val skinned =
      if (effectiveTrim in 1..5) {
        RiftSpriteBaker.applyAuthoredShipSkinColorLayer(rawBase, effectiveTrim, activeSocket)
      } else {
        rawBase
      }
    if (skinned !== rawBase) rawBase.recycle()

    val skinW = skinned.width
    val skinH = skinned.height
    val (targetW, targetH) = HubStageShipArtworkPolicy.computeStageTargetDimensions(skinW, skinH)
    val shouldDeGrain =
      HubStageShipArtworkPolicy.ENABLE_EDGE_PRESERVING_DEGRAIN &&
        skinW in 64..512 &&
        skinH in 64..512
    val shouldUpscale = targetW > skinW || targetH > skinH

    val polishedBitmap =
      if (shouldDeGrain || shouldUpscale) {
        val srcPixels = IntArray(skinW * skinH)
        skinned.getPixels(srcPixels, 0, skinW, 0, 0, skinW, skinH)
        val deGrainedPixels =
          if (shouldDeGrain) {
            applyEdgePreservingDeGrain(srcPixels, skinW, skinH)
          } else {
            srcPixels
          }
        val finalPixels =
          if (shouldUpscale) {
            upscaleMitchellBicubicPremultiplied(deGrainedPixels, skinW, skinH, targetW, targetH)
          } else {
            deGrainedPixels
          }
        val outBmp =
          android.graphics.Bitmap.createBitmap(targetW, targetH, android.graphics.Bitmap.Config.ARGB_8888)
        outBmp.setPixels(finalPixels, 0, targetW, 0, 0, targetW, targetH)
        skinned.recycle()
        outBmp
      } else {
        skinned
      }

    runCatching { polishedBitmap.setHasMipMap(true) }
    val entry =
      HubStageShipArtworkEntry(
        shipId = normalizedShip,
        trimStyle = effectiveTrim,
        sourceWidth = srcW,
        sourceHeight = srcH,
        stageBitmap = polishedBitmap,
        stageImageBitmap = polishedBitmap.asImageBitmap(),
        coreSocket = activeSocket,
        deGrained = shouldDeGrain,
        bicubicUpscaled = shouldUpscale,
      )

    synchronized(cacheLock) {
      if (cachedSpriteRev == spriteRev && cachedArtSet == artSet) {
        entries[cacheKey]?.let { existing ->
          if (!existing.stageBitmap.isRecycled) {
            if (entry.stageBitmap !== existing.stageBitmap) entry.stageBitmap.recycle()
            return existing
          }
        }
        if (entries.size >= MAX_CACHE_ENTRIES) {
          val eldestKey = entries.keys.firstOrNull()
          if (eldestKey != null) {
            entries.remove(eldestKey)
          }
        }
        entries[cacheKey] = entry
      }
      return entry
    }
  }
}

@Composable
private fun HubUpscaledChargedShipVisual(
  modifier: Modifier = Modifier,
  shipId: Int,
  trimStyleOverride: Int,
  tiltState: HubStageShipTiltState = remember { HubStageShipTiltState() },
) {
  val context = LocalContext.current
  remember(context) {
    RiftSpriteBaker.initHubAssetContext(context)
    true
  }
  val isHeadless = remember { isHeadlessGlEnvironment() }
  val animTimeState = remember { mutableFloatStateOf(1.25f) }
  val clampedId = shipId.coerceIn(1, 10)
  LaunchedEffect(clampedId) {
    tiltState.resetNeutral()
  }
  LaunchedEffect(isHeadless) {
    if (!isHeadless) {
      val baseSec = animTimeState.floatValue
      var startNs = 0L
      var prevNs = 0L
      while (true) {
        withFrameNanos { frameNs ->
          if (startNs == 0L) {
            startNs = frameNs
            prevNs = frameNs
          }
          val dtSec = ((frameNs - prevNs) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.05f)
          prevNs = frameNs
          animTimeState.floatValue = baseSec + ((frameNs - startNs) / 1_000_000_000.0).toFloat()
          if (tiltState.isSpringActive && !tiltState.isDragging) {
            tiltState.stepSpring(dtSec)
          }
        }
      }
    }
  }
  LaunchedEffect(isHeadless, tiltState.isSpringActive) {
    if (isHeadless && tiltState.isSpringActive) {
      var steps = 0
      while (tiltState.isSpringActive && steps < 180) {
        withFrameNanos {
          tiltState.stepSpring(1f / 60f)
        }
        steps++
      }
    }
  }

  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val artSet = RiftSpriteBaker.activeShipArtSet
  val customRev = RiftSpriteBaker.customShip9Version
  val visualRev = RiftVisualForgeState.visualRevision
  val lowGraphics = RiftSpriteBaker.lowGraphicsMode
  val effectiveTrim = trimStyleOverride.coerceIn(0, 5)
  val isAuthoredActive =
    remember(clampedId, lowGraphics, spriteRev, artSet) {
      RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(clampedId, lowGraphics)
    }
  // Full un-downsampled drawable-nodpi decode + cached interior de-grain & Mitchell-Netravali bicubic polish
  // (bypasses 256px cap, grainy 4.55x Sobel normal-map shader, and pixelated 1.016x outline fringe)
  val stageArtwork =
    remember(context, clampedId, spriteRev, artSet, customRev, effectiveTrim, visualRev, lowGraphics, isAuthoredActive) {
      if (!lowGraphics && isAuthoredActive) {
        HubStageShipArtworkCache.resolveStageArtwork(
          context = context,
          shipId = clampedId,
          trimStyleOverride = effectiveTrim,
          lowGraphics = false,
        )
      } else {
        null
      }
    }
  val stageSrcSize =
    remember(stageArtwork) {
      if (stageArtwork != null) {
        IntSize(stageArtwork.stageImageBitmap.width, stageArtwork.stageImageBitmap.height)
      } else {
        IntSize.Zero
      }
    }
  val shipRawBmp =
    remember(clampedId, spriteRev, artSet, customRev, effectiveTrim, visualRev, stageArtwork, lowGraphics) {
      if (lowGraphics || stageArtwork == null) {
        RiftSpriteBaker.getShipSprite(
          shipId = clampedId,
          isAllied = true,
          isHitFlashing = false,
          trimStyleOverride = effectiveTrim,
        )
      } else {
        null
      }
    }
  val footprintScale =
    remember(clampedId, lowGraphics) {
      if (!lowGraphics && clampedId in setOf(1, 4, 5, 6, 7, 8, 9, 10)) {
        RiftSpriteBaker.hullFootprintNormalizationForShip(clampedId)
      } else {
        1.0f
      }
    }

  // Pre-allocated Compose & native draw state (zero per-frame heap allocations; zero circular stage/pad drawn beneath hull)
  val layerOffsets = remember { FloatArray(6) }
  val rigCamera = remember { android.graphics.Camera() }
  val rigTiltMatrix = remember { android.graphics.Matrix() }
  val rigShadowMatrix = remember { android.graphics.Matrix() }
  val rigCoreMatrix = remember { android.graphics.Matrix() }
  val rigArmorMatrix = remember { android.graphics.Matrix() }
  val stageArmorPaint =
    remember {
      Paint().apply {
        isAntiAlias = true
        filterQuality = HubStageShipArtworkPolicy.STAGE_FILTER_QUALITY
      }
    }
  val stageShadowPaint =
    remember {
      Paint().apply {
        isAntiAlias = true
        filterQuality = HubStageShipArtworkPolicy.STAGE_FILTER_QUALITY
        colorFilter = ColorFilter.tint(Color(0xFF020610), BlendMode.SrcIn)
      }
    }

  BoxWithConstraints(
    modifier = modifier,
    contentAlignment = Alignment.Center,
  ) {
    val stageSizeDp = minOf(maxWidth, maxHeight).coerceAtLeast(96.dp)
    Canvas(
      modifier =
        Modifier.size(stageSizeDp)
          .pointerInput(clampedId) {
            detectDragGestures(
              onDragStart = { tiltState.beginDrag() },
              onDragEnd = { tiltState.releaseDrag() },
              onDragCancel = { tiltState.releaseDrag() },
              onDrag = { change, _ ->
                change.consume()
                val spanPx = maxOf(size.width, size.height).toFloat().coerceAtLeast(96f)
                val dtSec = ((change.uptimeMillis - change.previousUptimeMillis) / 1000f).coerceIn(1f / 120f, 0.05f)
                tiltState.applySpinAndTiltDrag(
                  prevX = change.previousPosition.x,
                  prevY = change.previousPosition.y,
                  curX = change.position.x,
                  curY = change.position.y,
                  centerX = size.width * 0.5f,
                  centerY = size.height * 0.5f,
                  stageSpanPx = spanPx,
                  dtSec = dtSec,
                )
              },
            )
          }
          .testTag("hub_charged_ship_live_canvas"),
    ) {
      val minDim = size.minDimension
      if (minDim <= 4f) return@Canvas
      // Observe tilt/spin render tick so drags & spring return invalidate smoothly with zero allocations
      val unusedTick = tiltState.renderTick
      val liveSec = animTimeState.floatValue + unusedTick * 0f
      val drawSz = if (isAuthoredActive) minDim * 0.94f else minDim * 0.88f
      val idleBlend = if (tiltState.isDragging) 0f else 1f
      val idleBreathX = if (!isHeadless) sin(liveSec * 0.80f) * 0.032f * idleBlend else 0f
      val idleBreathY = if (!isHeadless) cos(liveSec * 0.62f) * 0.028f * idleBlend else 0f
      val effTiltX = (tiltState.tiltX + idleBreathX).coerceIn(-HubStageShipTiltRig.MAX_TILT_NORM, HubStageShipTiltRig.MAX_TILT_NORM)
      val effTiltY = (tiltState.tiltY + idleBreathY).coerceIn(-HubStageShipTiltRig.MAX_TILT_NORM, HubStageShipTiltRig.MAX_TILT_NORM)
      val tiltMag = hypot(effTiltX, effTiltY).coerceIn(0f, 1f)
      val scaleFactor = (drawSz / 240f).coerceIn(0.45f, 1.85f)
      tiltState.computeLayerOffsets(drawSz, layerOffsets, effTiltX, effTiltY)

      // Full 360-degree 2D rotation offset around the canonical 3:00 heading
      val baseHeadingDeg = resolveHubChargedShipHeadingRad(clampedId) * 180f / PI.toFloat()
      val effectiveHeadingDeg = baseHeadingDeg + tiltState.spinDeg
      val effectiveHeadingRad = effectiveHeadingDeg * PI.toFloat() / 180f

      if (!lowGraphics && stageArtwork != null && !stageArtwork.stageBitmap.isRecycled) {
        val baseW = stageArtwork.stageImageBitmap.width.toFloat()
        val baseH = stageArtwork.stageImageBitmap.height.toFloat()
        val halfBmp = baseW * 0.5f
        if (halfBmp <= 0f) return@Canvas
        val effectiveDrawSize = drawSz * footprintScale
        val drawScale = effectiveDrawSize / baseW
        val yawDeg = effTiltX * HubStageShipTiltRig.MAX_YAW_DEG
        val pitchDeg = -effTiltY * HubStageShipTiltRig.MAX_PITCH_DEG
        val rollDeg = (effTiltX * effTiltY) * HubStageShipTiltRig.MAX_ROLL_DEG

        rigCamera.save()
        rigCamera.setLocation(0f, 0f, -14f)
        rigCamera.rotateX(pitchDeg)
        rigCamera.rotateY(yawDeg)
        rigCamera.rotateZ(rollDeg)
        rigCamera.getMatrix(rigTiltMatrix)
        rigCamera.restore()

        val rearDepthDx = layerOffsets[0] * 0.45f
        val rearDepthDy = layerOffsets[1] * 0.45f
        val coreDx = layerOffsets[2]
        val coreDy = layerOffsets[3]
        val armorDx = layerOffsets[4]
        val armorDy = layerOffsets[5]
        val coreSocket = stageArtwork.coreSocket

        drawIntoCanvas { canvas ->
          val native = canvas.nativeCanvas

          // LAYER 1 — Smooth anti-aliased cast shadow silhouette (FilterQuality.High, zero circular disc or pixelated 1.016x outline fringe)
          val castShadowDx = 5f * scaleFactor + effTiltX * HubStageShipTiltRig.SHADOW_OFFSET_X_BASE_PX * scaleFactor + rearDepthDx
          val castShadowDy = 9f * scaleFactor + effTiltY * HubStageShipTiltRig.SHADOW_OFFSET_Y_BASE_PX * scaleFactor + rearDepthDy
          rigShadowMatrix.reset()
          rigShadowMatrix.postTranslate(-halfBmp, -halfBmp)
          rigShadowMatrix.postScale(drawScale * 0.96f, drawScale * 0.92f)
          rigShadowMatrix.postRotate(effectiveHeadingDeg)
          rigShadowMatrix.postConcat(rigTiltMatrix)
          rigShadowMatrix.postTranslate(center.x + castShadowDx, center.y + castShadowDy)
          stageShadowPaint.alpha = (0.40f - tiltMag * 0.08f).coerceIn(0.26f, 0.44f)
          canvas.save()
          native.concat(rigShadowMatrix)
          canvas.drawImageRect(
            image = stageArtwork.stageImageBitmap,
            srcOffset = IntOffset.Zero,
            srcSize = stageSrcSize,
            dstOffset = IntOffset.Zero,
            dstSize = stageSrcSize,
            paint = stageShadowPaint,
          )
          canvas.restore()

          // LAYER 2 — Recessed swirling Rift Core inside the open circular core socket (calm smooth swirl, zero allocations)
          rigCoreMatrix.reset()
          rigCoreMatrix.postTranslate(-halfBmp, -halfBmp)
          rigCoreMatrix.postScale(drawScale, drawScale)
          rigCoreMatrix.postRotate(effectiveHeadingDeg)
          rigCoreMatrix.postConcat(rigTiltMatrix)
          rigCoreMatrix.postTranslate(center.x + coreDx, center.y + coreDy)
          native.save()
          native.concat(rigCoreMatrix)
          RiftSpriteBaker.drawAuthoredShipSwirlingCoreVortex(
            canvas = native,
            cx = coreSocket.centerXFrac * baseW,
            cy = coreSocket.centerYFrac * baseH,
            coreRadius = baseW * coreSocket.radiusFrac * 1.08f,
            timeSec = liveSec,
            skinStyle = effectiveTrim,
            alphaScale = 1.0f,
            burnEnergy = 0.16f + tiltMag * 0.12f,
            shipId = clampedId,
          )
          native.restore()

          // LAYER 3 — Foremost crisp de-grained armor hull plate (FilterQuality.High + mipmaps, zero Sobel noise or over-sharpening)
          rigArmorMatrix.reset()
          rigArmorMatrix.postTranslate(-halfBmp, -halfBmp)
          rigArmorMatrix.postScale(drawScale, drawScale)
          rigArmorMatrix.postRotate(effectiveHeadingDeg)
          rigArmorMatrix.postConcat(rigTiltMatrix)
          rigArmorMatrix.postTranslate(center.x + armorDx, center.y + armorDy)
          canvas.save()
          native.concat(rigArmorMatrix)
          canvas.drawImageRect(
            image = stageArtwork.stageImageBitmap,
            srcOffset = IntOffset.Zero,
            srcSize = stageSrcSize,
            dstOffset = IntOffset.Zero,
            dstSize = stageSrcSize,
            paint = stageArmorPaint,
          )
          canvas.restore()
        }
      } else if (shipRawBmp != null) {
        drawIntoCanvas { canvas ->
          RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = canvas.nativeCanvas,
            bmp = shipRawBmp,
            cx = center.x + layerOffsets[4],
            cy = center.y + layerOffsets[5],
            headingRad = effectiveHeadingRad,
            drawSize = drawSz,
            skinStyleOverride = effectiveTrim,
            shipId = clampedId,
            speedRatio = 0.30f,
            isAfterburner = false,
            isPhaseShieldActive = false,
            tSec = liveSec,
            lowGraphics = lowGraphics,
            bankRoll = effTiltY * 0.45f,
            pitchTiltDeg = -effTiltY * HubStageShipTiltRig.MAX_PITCH_DEG,
          )
        }
      }
    }
  }
}

@Composable
private fun TwinStageChargedShipShowcaseCard(
  modifier: Modifier = Modifier,
  shipId: Int,
  trimStyleOverride: Int,
  maxShipSizeDp: Dp = 344.dp,
  onClickOpenHangar: () -> Unit,
) {
  val shipTapInteraction = remember { MutableInteractionSource() }
  BoxWithConstraints(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .semantics {
          contentDescription = "Open Hangar"
          role = Role.Button
        }
        .clickable(interactionSource = shipTapInteraction, indication = null) { onClickOpenHangar() }
        .testTag("hub_charged_ship_showcase"),
    contentAlignment = Alignment.Center,
  ) {
    // Floating 3:00 Charged Ship with full 360-degree 2D spin, grab-and-tilt 3-layer depth & calm damped spring return (zero stage disc or press highlight box)
    val shipVisualSizeDp = minOf(maxWidth, maxHeight).coerceIn(192.dp, maxShipSizeDp.coerceAtLeast(192.dp))
    HubUpscaledChargedShipVisual(
      modifier = Modifier.size(shipVisualSizeDp),
      shipId = shipId,
      trimStyleOverride = trimStyleOverride,
    )
  }
}

@Composable
private fun rememberHubChromeDrawableResId(drawableName: String): Int {
  val context = LocalContext.current
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val lowGraphics = RiftSpriteBaker.lowGraphicsMode
  return remember(context, drawableName, lowGraphics, spriteRev) {
    if (lowGraphics) {
      0
    } else if (drawableName == "bg_hub_overwatch_cockpit_shell_3d") {
      com.example.R.drawable.bg_hub_overwatch_cockpit_shell_3d
    } else {
      try {
        context.resources.getIdentifier(drawableName, "drawable", context.packageName)
      } catch (_: Throwable) {
        0
      }
    }
  }
}

@Composable
private fun rememberHubHighQualityBitmapPainter(resId: Int): Painter {
  val context = LocalContext.current
  val highQualityPainter =
    remember(context, resId) {
      runCatching {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()?.let { bmp ->
          BitmapPainter(image = bmp, filterQuality = FilterQuality.High)
        }
      }.getOrNull()
    }
  return highQualityPainter ?: painterResource(id = resId)
}

@Composable
private fun HubContrastIconBadge(
  badgeSizeDp: Dp,
  borderColor: Color,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier =
      modifier
        .size(badgeSizeDp)
        .clip(CircleShape)
        .background(Color(0xAD020814))
        .border(1.dp, borderColor, CircleShape),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

internal object HubPerimeterFrameValidationCache {
  private var cachedResId: Int = -1
  private var cachedCacheKey: String = ""
  private var cachedBitmap: android.graphics.Bitmap? = null
  private var cachedImageBitmap: ImageBitmap? = null
  private var cachedPainter: Painter? = null
  private var cachedStatus: String = "UNINITIALIZED"
  private var cachedRawWidth: Int = 0
  private var cachedRawHeight: Int = 0
  private var cachedDecodedWidth: Int = 0
  private var cachedDecodedHeight: Int = 0
  private var cachedSampleSize: Int = 1
  private var cachedCenterAlpha: Int = -1
  private var cachedLeftMidAlpha: Int = -1
  private var cachedRightMidAlpha: Int = -1
  private var cachedRawBitmapNonNull: Boolean = false
  @Volatile var lastResolutionStatus: String = "UNINITIALIZED"
    private set
  @Volatile var lastRawWidth: Int = 0
    private set
  @Volatile var lastRawHeight: Int = 0
    private set
  @Volatile var lastDecodedWidth: Int = 0
    private set
  @Volatile var lastDecodedHeight: Int = 0
    private set
  @Volatile var lastSampleSize: Int = 1
    private set
  @Volatile var lastCenterAlpha: Int = -1
    private set
  @Volatile var lastLeftMidAlpha: Int = -1
    private set
  @Volatile var lastRightMidAlpha: Int = -1
    private set
  @Volatile var lastDecodedRawBitmapNonNull: Boolean = false
    private set
  @Volatile var lastIsActiveForHud: Boolean = false
    private set
  @Volatile var lastResolvedImageBitmap: ImageBitmap? = null
    private set
  @Volatile var lastResolvedBitmap: android.graphics.Bitmap? = null
    private set

  internal data class WebpHeaderInfo(
    val width: Int,
    val height: Int,
    val hasAlpha: Boolean,
  )

  internal fun shouldUseProceduralFallback(lowGraphics: Boolean, hudBorderPainter: Painter?): Boolean =
    lowGraphics || hudBorderPainter == null

  internal fun parseWebpHeader(bytes: ByteArray, length: Int = bytes.size): WebpHeaderInfo? {
    if (length < 30) return null
    val isRiff =
      bytes[0] == 'R'.code.toByte() &&
        bytes[1] == 'I'.code.toByte() &&
        bytes[2] == 'F'.code.toByte() &&
        bytes[3] == 'F'.code.toByte()
    val isWebp =
      bytes[8] == 'W'.code.toByte() &&
        bytes[9] == 'E'.code.toByte() &&
        bytes[10] == 'B'.code.toByte() &&
        bytes[11] == 'P'.code.toByte()
    if (!isRiff || !isWebp) return null
    val c0 = bytes[12].toInt() and 0xFF
    val c1 = bytes[13].toInt() and 0xFF
    val c2 = bytes[14].toInt() and 0xFF
    val c3 = bytes[15].toInt() and 0xFF
    return when {
      // VP8X (Extended WebP)
      c0 == 'V'.code && c1 == 'P'.code && c2 == '8'.code && c3 == 'X'.code -> {
        val flags = bytes[20].toInt() and 0xFF
        val hasAlpha = (flags and 0x10) != 0
        val w =
          ((bytes[24].toInt() and 0xFF) or
            ((bytes[25].toInt() and 0xFF) shl 8) or
            ((bytes[26].toInt() and 0xFF) shl 16)) + 1
        val h =
          ((bytes[27].toInt() and 0xFF) or
            ((bytes[28].toInt() and 0xFF) shl 8) or
            ((bytes[29].toInt() and 0xFF) shl 16)) + 1
        WebpHeaderInfo(width = w, height = h, hasAlpha = hasAlpha)
      }
      // VP8L (Lossless WebP)
      c0 == 'V'.code && c1 == 'P'.code && c2 == '8'.code && c3 == 'L'.code -> {
        if ((bytes[20].toInt() and 0xFF) != 0x2F) return null
        val bits =
          (bytes[21].toInt() and 0xFF) or
            ((bytes[22].toInt() and 0xFF) shl 8) or
            ((bytes[23].toInt() and 0xFF) shl 16) or
            ((bytes[24].toInt() and 0xFF) shl 24)
        val w = (bits and 0x3FFF) + 1
        val h = ((bits ushr 14) and 0x3FFF) + 1
        val hasAlpha = ((bits ushr 28) and 0x1) != 0
        WebpHeaderInfo(width = w, height = h, hasAlpha = hasAlpha)
      }
      // VP8  (Simple Lossy WebP — no alpha channel)
      c0 == 'V'.code && c1 == 'P'.code && c2 == '8'.code && c3 == ' '.code -> {
        if ((bytes[23].toInt() and 0xFF) != 0x9D ||
          (bytes[24].toInt() and 0xFF) != 0x01 ||
          (bytes[25].toInt() and 0xFF) != 0x2A
        ) {
          return null
        }
        val w = ((bytes[26].toInt() and 0xFF) or ((bytes[27].toInt() and 0xFF) shl 8)) and 0x3FFF
        val h = ((bytes[28].toInt() and 0xFF) or ((bytes[29].toInt() and 0xFF) shl 8)) and 0x3FFF
        WebpHeaderInfo(width = w, height = h, hasAlpha = false)
      }
      else -> null
    }
  }

  private fun readWebpHeader(context: android.content.Context, resId: Int): WebpHeaderInfo? =
    runCatching {
      context.resources.openRawResource(resId).use { input ->
        val buf = ByteArray(32)
        var offset = 0
        while (offset < 30) {
          val n = input.read(buf, offset, 30 - offset)
          if (n <= 0) break
          offset += n
        }
        parseWebpHeader(buf, offset)
      }
    }.getOrNull()

  internal fun computeSafePerimeterSampleSize(outW: Int, outH: Int, maxDimPx: Int = 2048): Int {
    if (outW <= 0 || outH <= 0 || maxDimPx <= 0) return 1
    var sample = 1
    while (outW / sample > maxDimPx || outH / sample > maxDimPx) {
      sample *= 2
    }
    return sample.coerceAtLeast(1)
  }

  internal fun evaluatePerimeterBitmapForHud(
    width: Int,
    height: Int,
    centerAlpha: Int,
    leftMidAlpha: Int,
    rightMidAlpha: Int,
  ): Boolean =
    width > 0 &&
      height > 0 &&
      centerAlpha < 96 &&
      leftMidAlpha < 96 &&
      rightMidAlpha < 96

  @Synchronized
  internal fun invalidateCache() {
    cachedResId = -1
    cachedCacheKey = ""
    cachedBitmap = null
    cachedImageBitmap = null
    cachedPainter = null
    cachedStatus = "UNINITIALIZED"
    lastResolvedImageBitmap = null
    lastResolvedBitmap = null
    HubCockpitShellAccentCache.clearForTests()
  }

  @Synchronized
  fun getOrResolve(
    context: android.content.Context,
    resId: Int,
    lowGraphics: Boolean = RiftSpriteBaker.lowGraphicsMode,
  ): Painter? {
    if (lowGraphics || resId == 0) {
      lastResolutionStatus = "FALLBACK_LOW_GRAPHICS_OR_MISSING_RES"
      lastRawWidth = 0
      lastRawHeight = 0
      lastDecodedWidth = 0
      lastDecodedHeight = 0
      lastSampleSize = 1
      lastCenterAlpha = -1
      lastLeftMidAlpha = -1
      lastRightMidAlpha = -1
      lastDecodedRawBitmapNonNull = false
      lastIsActiveForHud = false
      lastResolvedImageBitmap = null
      lastResolvedBitmap = null
      return null
    }
    val entryName = runCatching { context.resources.getResourceEntryName(resId) }.getOrDefault("res_$resId")
    val cacheKey = "$resId|$entryName|b$CURRENT_RIFT_BUILD_VERSION"
    if (cachedResId == resId && cachedCacheKey == cacheKey && cachedPainter != null && cachedBitmap?.isRecycled == false) {
      lastResolutionStatus = cachedStatus
      lastRawWidth = cachedRawWidth
      lastRawHeight = cachedRawHeight
      lastDecodedWidth = cachedDecodedWidth
      lastDecodedHeight = cachedDecodedHeight
      lastSampleSize = cachedSampleSize
      lastCenterAlpha = cachedCenterAlpha
      lastLeftMidAlpha = cachedLeftMidAlpha
      lastRightMidAlpha = cachedRightMidAlpha
      lastDecodedRawBitmapNonNull = cachedRawBitmapNonNull
      lastIsActiveForHud = true
      lastResolvedImageBitmap = cachedImageBitmap
      lastResolvedBitmap = cachedBitmap
      return cachedPainter
    }
    var resolvedStatus = "FALLBACK_DECODE_ERROR"
    var diagRawW = 0
    var diagRawH = 0
    var diagDecW = 0
    var diagDecH = 0
    var diagSample = 1
    var diagCenterAlpha = -1
    var diagLeftMidAlpha = -1
    var diagRightMidAlpha = -1
    var diagRawBitmapNonNull = false
    var shouldCacheResult = false
    var resolvedBitmapForCache: android.graphics.Bitmap? = null
    var resolvedImageBitmapForCache: ImageBitmap? = null
    val resolved =
      runCatching {
        val webpHeader = readWebpHeader(context, resId)
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
          runCatching {
            context.resources.openRawResource(resId).use { stream ->
              BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
          }
        }
        val decodedBoundsW = boundsOpts.outWidth
        val decodedBoundsH = boundsOpts.outHeight
        // Robolectric JVM ShadowBitmapFactory synthesizes 100x100 for WebP drawables; use true WebP header dimensions when synthetic
        val isSyntheticWebpStub =
          decodedBoundsW == 100 &&
            decodedBoundsH == 100 &&
            webpHeader != null &&
            (webpHeader.width != 100 || webpHeader.height != 100)
        var outW = if (isSyntheticWebpStub) webpHeader!!.width else decodedBoundsW
        var outH = if (isSyntheticWebpStub) webpHeader!!.height else decodedBoundsH
        // Native full-resolution decode up to 2800px (decodes 1344x756 / 2688x1512 HUD Border at inSampleSize=1 cleanly)
        val sample = if (outW > 0 && outH > 0) computeSafePerimeterSampleSize(outW, outH, maxDimPx = 2800) else 1
        diagSample = sample
        val decodeOpts =
          BitmapFactory.Options().apply {
            inScaled = false
            inSampleSize = sample
            inMutable = false
            inPremultiplied = true
            inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
          }
        var ownedBitmap = true
        val rawBmp =
          BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
            ?: runCatching {
              context.resources.openRawResource(resId).use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
              }
            }.getOrNull()
            ?: runCatching {
              val drawable = androidx.core.content.ContextCompat.getDrawable(context, resId)
              val bmpFromDrawable = (drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
              if (bmpFromDrawable != null && !bmpFromDrawable.isRecycled) {
                ownedBitmap = false
                bmpFromDrawable
              } else {
                null
              }
            }.getOrNull()
        if (rawBmp == null || rawBmp.isRecycled) {
          diagRawW = outW
          diagRawH = outH
          resolvedStatus =
            if (outW <= 0 || outH <= 0) {
              "FALLBACK_INVALID_BOUNDS(${outW}x${outH})"
            } else {
              "FALLBACK_DECODE_NULL(raw=${outW}x${outH},sample=$sample)"
            }
          return@runCatching null
        }
        if (outW <= 0 || outH <= 0) {
          outW = rawBmp.width
          outH = rawBmp.height
        }
        diagRawW = outW
        diagRawH = outH
        diagRawBitmapNonNull = true
        val isHardwareBmp =
          android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
            rawBmp.config == android.graphics.Bitmap.Config.HARDWARE
        val sampleableBmp =
          if (isHardwareBmp) {
            rawBmp.copy(android.graphics.Bitmap.Config.ARGB_8888, false) ?: rawBmp
          } else {
            rawBmp
          }
        val safeW = sampleableBmp.width.coerceAtLeast(1)
        val safeH = sampleableBmp.height.coerceAtLeast(1)
        val centerX = (safeW / 2).coerceIn(0, safeW - 1)
        val centerY = (safeH / 2).coerceIn(0, safeH - 1)
        val leftX = (safeW / 4).coerceIn(0, safeW - 1)
        val overwatchCenterX =
          (safeW * HubPerimeterBayAnchors.INTEGRATED_OVERWATCH_CENTER_X_FRAC)
            .toInt()
            .coerceIn(0, safeW - 1)
        val overwatchCenterY =
          (safeH * HubPerimeterBayAnchors.INTEGRATED_OVERWATCH_CENTER_Y_FRAC)
            .toInt()
            .coerceIn(0, safeH - 1)
        val centerAlpha = android.graphics.Color.alpha(sampleableBmp.getPixel(centerX, centerY))
        val leftMidAlpha = android.graphics.Color.alpha(sampleableBmp.getPixel(leftX, centerY))
        val rightMidAlpha = android.graphics.Color.alpha(sampleableBmp.getPixel(overwatchCenterX, overwatchCenterY))
        val renderBmp = if (isHardwareBmp && sampleableBmp !== rawBmp) sampleableBmp else rawBmp
        if (renderBmp !== rawBmp && ownedBitmap) {
          rawBmp.recycle()
        } else if (sampleableBmp !== rawBmp && sampleableBmp !== renderBmp) {
          sampleableBmp.recycle()
        }
        val evalWidth = if (isSyntheticWebpStub) outW / sample else renderBmp.width
        val evalHeight = if (isSyntheticWebpStub) outH / sample else renderBmp.height
        diagDecW = evalWidth
        diagDecH = evalHeight
        diagCenterAlpha = centerAlpha
        diagLeftMidAlpha = leftMidAlpha
        diagRightMidAlpha = rightMidAlpha
        val headerAllowsTransparency = webpHeader?.hasAlpha ?: true
        val isValid =
          headerAllowsTransparency &&
            evaluatePerimeterBitmapForHud(
              width = evalWidth,
              height = evalHeight,
              centerAlpha = centerAlpha,
              leftMidAlpha = leftMidAlpha,
              rightMidAlpha = rightMidAlpha,
            )
        shouldCacheResult = true
        if (!isValid) {
          resolvedStatus =
            "FALLBACK_OPAQUE_CENTER(raw=${outW}x${outH},decoded=${evalWidth}x${evalHeight},sample=$sample,centerAlpha=$centerAlpha,leftAlpha=$leftMidAlpha,rightAlpha=$rightMidAlpha,hasAlpha=$headerAllowsTransparency)"
          if (ownedBitmap || renderBmp !== rawBmp) {
            renderBmp.recycle()
          }
          null
        } else {
          resolvedStatus =
            "DECODED_VALID_PERIMETER_FRAME(raw=${outW}x${outH},decoded=${evalWidth}x${evalHeight},sample=$sample,centerAlpha=$centerAlpha,leftAlpha=$leftMidAlpha,rightAlpha=$rightMidAlpha)"
          resolvedBitmapForCache = renderBmp
          val imgBmp = renderBmp.asImageBitmap()
          resolvedImageBitmapForCache = imgBmp
          BitmapPainter(image = imgBmp, filterQuality = FilterQuality.High)
        }
      }.getOrElse { err ->
        shouldCacheResult = false
        resolvedStatus = "FALLBACK_EXCEPTION(${err.javaClass.simpleName})"
        null
      }
    lastResolutionStatus = resolvedStatus
    lastRawWidth = diagRawW
    lastRawHeight = diagRawH
    lastDecodedWidth = diagDecW
    lastDecodedHeight = diagDecH
    lastSampleSize = diagSample
    lastCenterAlpha = diagCenterAlpha
    lastLeftMidAlpha = diagLeftMidAlpha
    lastRightMidAlpha = diagRightMidAlpha
    lastDecodedRawBitmapNonNull = diagRawBitmapNonNull
    lastIsActiveForHud = resolved != null
    lastResolvedImageBitmap = if (resolved != null) resolvedImageBitmapForCache else null
    lastResolvedBitmap = if (resolved != null) resolvedBitmapForCache else null
    runCatching {
      if (resolved != null) {
        android.util.Log.i("RiftHubPerimeter", "bg_hub_overwatch_cockpit_shell_3d -> $resolvedStatus")
      } else {
        android.util.Log.w("RiftHubPerimeter", "bg_hub_overwatch_cockpit_shell_3d -> $resolvedStatus")
      }
    }
    // Never permanently poison the cache on transient decode nulls, opaque fallbacks, or exceptions;
    // cache strictly verified non-null active perimeter frame bitmaps keyed by resId + resource name + build version.
    if (shouldCacheResult && resolved != null && resolvedBitmapForCache != null) {
      cachedResId = resId
      cachedCacheKey = cacheKey
      cachedBitmap = resolvedBitmapForCache
      cachedImageBitmap = resolvedImageBitmapForCache
      cachedPainter = resolved
      cachedStatus = resolvedStatus
      cachedRawWidth = diagRawW
      cachedRawHeight = diagRawH
      cachedDecodedWidth = diagDecW
      cachedDecodedHeight = diagDecH
      cachedSampleSize = diagSample
      cachedCenterAlpha = diagCenterAlpha
      cachedLeftMidAlpha = diagLeftMidAlpha
      cachedRightMidAlpha = diagRightMidAlpha
      cachedRawBitmapNonNull = diagRawBitmapNonNull
    }
    return resolved
  }
}

internal data class HubValidatedPerimeterFrameState(
  val lowGraphics: Boolean,
  val resId: Int,
  val painter: Painter?,
  val resolutionStatus: String,
  val imageBitmap: ImageBitmap? = null,
  val bitmap: android.graphics.Bitmap? = null,
) {
  val hasValidatedPainter: Boolean
    get() = !HubPerimeterFrameValidationCache.shouldUseProceduralFallback(lowGraphics, painter)

  val useProceduralFallback: Boolean
    get() = !hasValidatedPainter

  fun shouldShowFrame(activeNode: NexusCoreNode): Boolean =
    HubOverwatchFramePolicy.shouldShowIntegratedPerimeterFrame(activeNode)

  fun isIntegratedFrameActive(activeNode: NexusCoreNode): Boolean =
    HubOverwatchFramePolicy.shouldSuppressLegacyOverwatchBezel(
      activeNode = activeNode,
      lowGraphics = lowGraphics,
      hasValidatedPerimeterPainter = hasValidatedPainter,
    )
}

private val CANONICAL_HUB_SHIP_NAMES_FOR_CALLSIGN_GUARD: Set<String> =
  setOf(
    "PULSAR",
    "QUASAR",
    "ORION",
    "UMBRA",
    "SOLARIS",
    "MANTA",
    "ECLIPSE",
    "RIFT FRAME",
  )

private val CANONICAL_HUB_NON_PILOT_CALLSIGN_BLOCKLIST: Set<String> =
  setOf(
    "HORIZON",
    "WEST HORIZON",
    "EAST HORIZON",
    "DRIFTER",
    "COMMANDER",
    "PILOT",
    "PLAYER",
    "UNKNOWN",
    "GUEST",
    "NONE",
    "NULL",
  )

/**
 * Resolves the top-left Pilot Dossier identity label so it always displays the pilot's real callsign
 * (prefixed with a real player Syndicate tag when affiliated) and never defaults to blank, HORIZON,
 * ephemeral Drifter/RFT placeholders, or a ship name such as PULSAR.
 */
internal fun resolveHubPilotIdentityLabel(
  rawCallsign: String,
  rawSyndicateTag: String,
  activeShipTitle: String = "",
  persistedFallbackCallsign: String = "COMMANDER",
  secondaryFallbackCallsigns: List<String> = emptyList(),
): String {
  val activeShipUpper = activeShipTitle.trim().uppercase(Locale.US)
  fun isValidPilotCallsign(candidate: String): Boolean {
    val clean = candidate.trim()
    if (clean.isEmpty()) return false
    val upper = clean.uppercase(Locale.US)
    if (upper in CANONICAL_HUB_SHIP_NAMES_FOR_CALLSIGN_GUARD) return false
    if (upper in CANONICAL_HUB_NON_PILOT_CALLSIGN_BLOCKLIST) return false
    if (upper.startsWith("RFT-") || upper.startsWith("#RFT")) return false
    if (activeShipUpper.isNotEmpty() && upper == activeShipUpper) return false
    return true
  }
  val resolvedCallsign =
    buildList {
      add(rawCallsign)
      addAll(secondaryFallbackCallsigns)
      add(persistedFallbackCallsign)
    }
      .firstOrNull { isValidPilotCallsign(it) }
      ?.trim()
      ?: "COMMANDER"
  val cleanSynTag = rawSyndicateTag.trim().uppercase(Locale.US)
  val hasRealSyndicate =
    cleanSynTag.isNotEmpty() && cleanSynTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS
  return if (hasRealSyndicate) "[$cleanSynTag] $resolvedCallsign" else resolvedCallsign
}

/**
 * Single Hub-root resolver for the full-perimeter cockpit overlay (`bg_hub_overwatch_cockpit_shell_3d`).
 * Ensures `RiftSpriteBaker.initHubAssetContext` is synced before reading `RiftSpriteBaker.lowGraphicsMode`,
 * observes both `RiftSpriteBaker.spriteVisualRevision` and `RiftVisualForgeState.visualRevision`, and
 * never locks a transient `null` painter inside Compose `remember(...)` when Low Graphics is OFF.
 */
@Composable
private fun rememberHubValidatedPerimeterFrameState(): HubValidatedPerimeterFrameState {
  val context = LocalContext.current
  remember(context) {
    RiftSpriteBaker.initHubAssetContext(context)
    true
  }
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val visualRev = RiftVisualForgeState.visualRevision
  val lowGraphics = RiftSpriteBaker.lowGraphicsMode
  val perimeterResId =
    if (lowGraphics) 0 else com.example.R.drawable.bg_hub_overwatch_cockpit_shell_3d
  val memoized =
    remember(context, perimeterResId, lowGraphics, spriteRev, visualRev, CURRENT_RIFT_BUILD_VERSION) {
      val validatedPainter =
        HubPerimeterFrameValidationCache.getOrResolve(context, perimeterResId, lowGraphics)
      HubValidatedPerimeterFrameState(
        lowGraphics = lowGraphics,
        resId = perimeterResId,
        painter = validatedPainter,
        resolutionStatus = HubPerimeterFrameValidationCache.lastResolutionStatus,
        imageBitmap = if (validatedPainter != null) HubPerimeterFrameValidationCache.lastResolvedImageBitmap else null,
        bitmap = if (validatedPainter != null) HubPerimeterFrameValidationCache.lastResolvedBitmap else null,
      )
    }
  if (!lowGraphics && perimeterResId != 0 && memoized.painter == null) {
    val recoveredPainter =
      HubPerimeterFrameValidationCache.getOrResolve(context, perimeterResId, lowGraphics = false)
    if (recoveredPainter != null) {
      return HubValidatedPerimeterFrameState(
        lowGraphics = false,
        resId = perimeterResId,
        painter = recoveredPainter,
        resolutionStatus = HubPerimeterFrameValidationCache.lastResolutionStatus,
        imageBitmap = HubPerimeterFrameValidationCache.lastResolvedImageBitmap,
        bitmap = HubPerimeterFrameValidationCache.lastResolvedBitmap,
      )
    }
  }
  return memoized
}

@Composable
private fun HubFullPerimeterCockpitFrameOverlay(
  perimeterFrameState: HubValidatedPerimeterFrameState,
  accentPalette: HubDynamicAccentPalette = HubDynamicHudAccentPolicy.NEUTRAL_PALETTE,
  chargedShipId: Int = accentPalette.shipId.coerceIn(1, 10),
  isHeadless: Boolean = remember { isHeadlessGlEnvironment() },
  modifier: Modifier = Modifier,
) {
  val validatedPainter = perimeterFrameState.painter
  val validatedImageBitmap = perimeterFrameState.imageBitmap
  val validatedBitmap = perimeterFrameState.bitmap
  val useMinimalFallback = perimeterFrameState.useProceduralFallback
  val activeChargedShipId = chargedShipId.coerceIn(1, 10)
  val activeRiftCoreFluxPalette =
    remember(activeChargedShipId, accentPalette.isDynamicActive, accentPalette.riftCoreFluxPalette) {
      if (accentPalette.shipId == activeChargedShipId && accentPalette.isDynamicActive) {
        accentPalette.riftCoreFluxPalette
      } else {
        HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(
          shipId = activeChargedShipId,
          dynamicEnabled = true,
        )
      }
    }

  // Calm, continuous lifecycle-safe clock for the live corner Rift cutout shader (pauses cleanly when leaving composition,
  // deterministic static frame in headless Robolectric environments; read strictly inside onDrawBehind for zero per-frame allocations).
  var cornerRiftTimeSec by remember(isHeadless) { mutableFloatStateOf(1.25f) }
  LaunchedEffect(isHeadless, useMinimalFallback) {
    if (isHeadless) {
      cornerRiftTimeSec = 1.25f
      return@LaunchedEffect
    }
    var startNs = 0L
    while (true) {
      withFrameNanos { frameNs ->
        if (startNs == 0L) startNs = frameNs
        cornerRiftTimeSec = 1.25f + ((frameNs - startNs) * 1e-9f)
      }
    }
  }

  // Cached pixel-accurate 2-tone bulkhead & Rift-Core flux shell accenting + static corner Rift cutout punch-out
  // (runs once per charged ship/skin change, zero per-frame allocations, returns untouched neutral ImageBitmap when OFF).
  val activeShellImageBitmap =
    remember(
      validatedBitmap,
      validatedImageBitmap,
      accentPalette.isDynamicActive,
      accentPalette.bulkheadPrimaryArmorColor,
      accentPalette.bulkheadSecondaryBevelColor,
      accentPalette.bulkheadEdgeRimColor,
      accentPalette.fluxTubePrimaryColor,
      accentPalette.fluxTubeSecondaryColor,
    ) {
      if (validatedImageBitmap == null) {
        null
      } else {
        HubCockpitShellAccentCache.resolveAccentedShellImageBitmap(
          sourceBitmap = validatedBitmap,
          sourceImageBitmap = validatedImageBitmap,
          accentPalette = accentPalette,
        )
      }
    }

  // Smooth calm multi-tone transitions when switching charged ship or armor skin (zero strobing);
  // turning Dynamic HUD Accents OFF immediately gates dynamic drawing off back to neutral frame lighting.
  val smoothPrimaryArmorColor by
    animateColorAsState(
      targetValue = accentPalette.bulkheadPrimaryArmorColor,
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      label = "hub_bulkhead_primary_armor_color",
    )
  val smoothSecondaryBevelColor by
    animateColorAsState(
      targetValue = accentPalette.bulkheadSecondaryBevelColor,
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      label = "hub_bulkhead_secondary_bevel_color",
    )
  val smoothEdgeRimColor by
    animateColorAsState(
      targetValue = accentPalette.bulkheadEdgeRimColor,
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      label = "hub_bulkhead_edge_rim_color",
    )
  val smoothFluxPrimaryColor by
    animateColorAsState(
      targetValue =
        if (accentPalette.isDynamicActive) accentPalette.riftCoreFluxPalette.fluxTubePrimaryColor
        else HubDynamicHudAccentPolicy.NEUTRAL_PRIMARY,
      animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
      label = "hub_flux_tube_primary",
    )
  val smoothFluxSecondaryColor by
    animateColorAsState(
      targetValue =
        if (accentPalette.isDynamicActive) accentPalette.riftCoreFluxPalette.fluxTubeSecondaryColor
        else HubDynamicHudAccentPolicy.NEUTRAL_SECONDARY,
      animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
      label = "hub_flux_tube_secondary",
    )

  if (!useMinimalFallback && validatedPainter != null) {
    if (activeShellImageBitmap != null) {
      // Aspect-preserving multi-slice cockpit shell render with zero per-frame allocations (drawWithCache),
      // clean circular corner Rift cutout replaced by the charged ship's live swirling Rift Core shader, and zero lower-arc flat clipping.
      BoxWithConstraints(
        modifier = modifier.fillMaxSize().testTag("hub_cockpit_perimeter_frame"),
      ) {
        val rootWidthDp = maxWidth.value.coerceAtLeast(640f)
        val rootHeightDp = maxHeight.value.coerceAtLeast(360f)
        val cornerGeom =
          remember(rootWidthDp, rootHeightDp) {
            HubResponsiveStageLayout.computeOverwatchShellGeometry(
              rootWidthDp = rootWidthDp,
              rootHeightDp = rootHeightDp,
            )
          }
        val ringSliceRefWDp =
          (HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_START_X_PX)
            .coerceAtLeast(1f)
        val ringSliceRefHDp =
          (HubPerimeterBayAnchors.SHELL_RING_SLICE_BOTTOM_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_TOP_PX)
            .coerceAtLeast(1f)
        val ringSliceDstWDp = (rootWidthDp - cornerGeom.ringOuterLeftDp).coerceAtLeast(1f)
        val ringSliceDstHDp = (cornerGeom.ringBodyBottomDp - cornerGeom.ringBodyTopDp).coerceAtLeast(1f)
        val cornerCenterXDp =
          cornerGeom.ringOuterLeftDp +
            ((HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_X_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_START_X_PX) /
              ringSliceRefWDp) * ringSliceDstWDp
        val cornerCenterYDp =
          cornerGeom.ringBodyTopDp +
            ((HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_Y_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_TOP_PX) /
              ringSliceRefHDp) * ringSliceDstHDp
        val cornerRadiusDp =
          ((HubPerimeterBayAnchors.SHELL_CORNER_RIFT_RADIUS_PX / ringSliceRefHDp) * ringSliceDstHDp)
            .coerceAtLeast(8f)
        val cornerDiameterDp = cornerRadiusDp * 2f

        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .drawWithCache {
                val wPx = size.width
                val hPx = size.height
                val srcW = activeShellImageBitmap.width.coerceAtLeast(1)
                val srcH = activeShellImageBitmap.height.coerceAtLeast(1)
                val d = density.coerceAtLeast(0.5f)
                val geom =
                  HubResponsiveStageLayout.computeOverwatchShellGeometry(
                    rootWidthDp = (wPx / d).coerceAtLeast(640f),
                    rootHeightDp = (hPx / d).coerceAtLeast(360f),
                  )
                fun sx(refPx: Float): Int =
                  ((refPx / HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX) * srcW).roundToInt().coerceIn(0, srcW)
                fun sy(refPx: Float): Int =
                  ((refPx / HubPerimeterBayAnchors.SHELL_SRC_HEIGHT_PX) * srcH).roundToInt().coerceIn(0, srcH)

                val topRailBottomPx = geom.topRailBottomDp * d
                val bottomDockTopPx = geom.bottomDockTopDp * d
                val leftPillarRightPx = geom.leftPillarRightDp * d
                val topLeftBlockRightPx = geom.topLeftBlockRightDp * d
                val topCenterBlockLeftPx = geom.topCenterBlockLeftDp * d
                val topCenterBlockRightPx = geom.topCenterBlockRightDp * d
                val topRightBlockLeftPx = geom.topRightBlockLeftDp * d
                val ringOuterLeftPx = geom.ringOuterLeftDp * d
                val ringBodyTopPx = geom.ringBodyTopDp * d
                val ringBodyBottomPx = geom.ringBodyBottomDp * d
                val hasDynamicTrim = accentPalette.isDynamicActive && accentPalette.rimTintAlpha > 0f
                val hasDynamicFluxTubes =
                  accentPalette.isDynamicActive && accentPalette.riftCoreFluxPalette.fluxTubeGlowAlpha > 0f

                // Opaque-frame-only 2-tone bulkhead reinforcement (pixel-accurate top-bay & bottom-dock tinting is handled
                // directly on the opaque cockpit shell bitmap by HubCockpitShellAccentCache, leaving open space backdrop seam-free)
                val secondaryBevelStrokeColor =
                  if (hasDynamicTrim) smoothSecondaryBevelColor.copy(alpha = (accentPalette.rimTintAlpha * 1.18f).coerceAtMost(0.16f))
                  else Color.Transparent
                val edgeRimHairlineColor =
                  if (hasDynamicTrim) smoothEdgeRimColor.copy(alpha = (accentPalette.rimTintAlpha * 1.10f).coerceAtMost(0.15f))
                  else Color.Transparent
                val ringTrimCenter = Offset(geom.ringApertureCenterXDp * d, geom.ringApertureCenterYDp * d)
                val ringTrimRadiusPx = (geom.ringApertureDiameterDp * 0.5f * d + 2.5f * d).coerceAtLeast(12f)
                val ringTrimStroke = Stroke(width = 1.6f * d)
                val cornerBracketStrokePx = 1.9f * d
                val leftRailBracketX = (leftPillarRightPx * 0.16f).coerceAtLeast(2f * d)
                val bracketArmLenPx = (16f * d).coerceAtMost(topRailBottomPx * 0.45f)

                // Pre-allocated Rift-Core-driven Overwatch flux tube conduits, upper-right conduit & lower-right energy cell glow halos
                val fluxTubeRadiusPx = (geom.ringApertureDiameterDp * 0.5f * d * 1.072f).coerceAtLeast(16f)
                val fluxArcTopLeft = Offset(ringTrimCenter.x - fluxTubeRadiusPx, ringTrimCenter.y - fluxTubeRadiusPx)
                val fluxArcSize = Size(fluxTubeRadiusPx * 2f, fluxTubeRadiusPx * 2f)
                val fluxTubeHaloStroke = Stroke(width = 5.0f * d, cap = StrokeCap.Round)
                val fluxTubeCoreStroke = Stroke(width = 2.0f * d, cap = StrokeCap.Round)
                val fluxGlowAlpha = accentPalette.riftCoreFluxPalette.fluxTubeGlowAlpha
                val fluxHaloAlpha = (fluxGlowAlpha * 0.50f).coerceIn(0f, 0.15f)
                val fluxCoreAlpha = (fluxGlowAlpha * 0.92f).coerceIn(0f, 0.25f)
                val fluxTubeHaloBrush =
                  if (hasDynamicFluxTubes) {
                    Brush.sweepGradient(
                      colors =
                        listOf(
                          smoothFluxPrimaryColor.copy(alpha = fluxHaloAlpha),
                          smoothFluxSecondaryColor.copy(alpha = fluxHaloAlpha),
                          smoothFluxPrimaryColor.copy(alpha = fluxHaloAlpha),
                        ),
                      center = ringTrimCenter,
                    )
                  } else null
                val fluxTubeCoreBrush =
                  if (hasDynamicFluxTubes) {
                    Brush.sweepGradient(
                      colors =
                        listOf(
                          smoothFluxPrimaryColor.copy(alpha = fluxCoreAlpha),
                          smoothFluxSecondaryColor.copy(alpha = fluxCoreAlpha),
                          smoothFluxPrimaryColor.copy(alpha = fluxCoreAlpha),
                        ),
                      center = ringTrimCenter,
                    )
                  } else null

                val ringSliceRefW =
                  (HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_START_X_PX)
                    .coerceAtLeast(1f)
                val ringSliceRefH =
                  (HubPerimeterBayAnchors.SHELL_RING_SLICE_BOTTOM_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_TOP_PX)
                    .coerceAtLeast(1f)
                val ringSliceDstW = (wPx - ringOuterLeftPx).coerceAtLeast(1f)
                val ringSliceDstH = (ringBodyBottomPx - ringBodyTopPx).coerceAtLeast(1f)
                val cornerRiftCenterPx =
                  Offset(
                    x =
                      ringOuterLeftPx +
                        ((HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_X_PX -
                          HubPerimeterBayAnchors.SHELL_RING_SLICE_START_X_PX) / ringSliceRefW) * ringSliceDstW,
                    y =
                      ringBodyTopPx +
                        ((HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_Y_PX -
                          HubPerimeterBayAnchors.SHELL_RING_SLICE_TOP_PX) / ringSliceRefH) * ringSliceDstH,
                  )
                val cornerRiftRadiusPx =
                  ((HubPerimeterBayAnchors.SHELL_CORNER_RIFT_RADIUS_PX / ringSliceRefH) * ringSliceDstH)
                    .coerceAtLeast(8f)
                val cornerRiftClipPath =
                  Path().apply {
                    addOval(Rect(center = cornerRiftCenterPx, radius = cornerRiftRadiusPx))
                  }
                val cornerSocketAbyssBrush =
                  Brush.radialGradient(
                    colors = listOf(Color(0xFF040914), Color(0xFF02040A), Color(0xFF010206)),
                    center = cornerRiftCenterPx,
                    radius = cornerRiftRadiusPx.coerceAtLeast(1f),
                  )
                val cornerHousingOuterShadowStroke = Stroke(width = (2.8f * d).coerceAtLeast(1.4f))
                val cornerHousingInnerRimStroke = Stroke(width = (1.4f * d).coerceAtLeast(0.9f))
                val cornerHousingRimColor =
                  if (hasDynamicFluxTubes) smoothFluxPrimaryColor.copy(alpha = 0.44f)
                  else Color(0x5538BDF8)

                val upperRightConduitRadius = (cornerRiftRadiusPx * 1.95f).coerceAtLeast(16f)
                val lowerRightCellCenter =
                  Offset(
                    x = ringOuterLeftPx + ((1234f - HubPerimeterBayAnchors.SHELL_RING_SLICE_START_X_PX) / ringSliceRefW) * ringSliceDstW,
                    y = ringBodyTopPx + ((544f - HubPerimeterBayAnchors.SHELL_RING_SLICE_TOP_PX) / ringSliceRefH) * ringSliceDstH,
                  )
                val lowerRightCellRadius = (ringSliceDstH * 0.15f).coerceAtLeast(14f)
                val upperRightConduitBrush =
                  if (hasDynamicFluxTubes) {
                    Brush.radialGradient(
                      colors =
                        listOf(
                          smoothFluxSecondaryColor.copy(alpha = (fluxGlowAlpha * 0.62f).coerceIn(0f, 0.16f)),
                          smoothFluxPrimaryColor.copy(alpha = (fluxGlowAlpha * 0.26f).coerceIn(0f, 0.08f)),
                          Color.Transparent,
                        ),
                      center = cornerRiftCenterPx,
                      radius = upperRightConduitRadius,
                    )
                  } else null
                val lowerRightCellBrush =
                  if (hasDynamicFluxTubes) {
                    Brush.radialGradient(
                      colors =
                        listOf(
                          smoothFluxPrimaryColor.copy(alpha = (fluxGlowAlpha * 0.64f).coerceIn(0f, 0.17f)),
                          smoothFluxSecondaryColor.copy(alpha = (fluxGlowAlpha * 0.26f).coerceIn(0f, 0.08f)),
                          Color.Transparent,
                        ),
                      center = lowerRightCellCenter,
                      radius = lowerRightCellRadius,
                    )
                  } else null

                onDrawBehind {
                  if (wPx <= 24f || hPx <= 24f) return@onDrawBehind
                  fun drawShellSlice(
                    srcLRef: Float,
                    srcTRef: Float,
                    srcRRef: Float,
                    srcBRef: Float,
                    dstLPx: Float,
                    dstTPx: Float,
                    dstRPx: Float,
                    dstBPx: Float,
                  ) {
                    val sL = sx(srcLRef)
                    val sT = sy(srcTRef)
                    val sR = sx(srcRRef).coerceAtLeast(sL + 1).coerceAtMost(srcW)
                    val sB = sy(srcBRef).coerceAtLeast(sT + 1).coerceAtMost(srcH)
                    val dL = dstLPx.roundToInt()
                    val dT = dstTPx.roundToInt()
                    val dW = (dstRPx.roundToInt() - dL).coerceAtLeast(1)
                    val dH = (dstBPx.roundToInt() - dT).coerceAtLeast(1)
                    drawImage(
                      image = activeShellImageBitmap,
                      srcOffset = IntOffset(sL, sT),
                      srcSize = IntSize(sR - sL, sB - sT),
                      dstOffset = IntOffset(dL, dT),
                      dstSize = IntSize(dW, dH),
                      filterQuality = FilterQuality.High,
                    )
                  }

                  // 1. Top-rail metallic bridges (drawn underneath letterbox housings with 2px overlap for zero seams)
                  if (topCenterBlockLeftPx > topLeftBlockRightPx - 1f) {
                    drawShellSlice(
                      srcLRef = HubPerimeterBayAnchors.SHELL_TOP_LEFT_BLOCK_END_PX,
                      srcTRef = 0f,
                      srcRRef = HubPerimeterBayAnchors.SHELL_TOP_CENTER_BLOCK_START_PX,
                      srcBRef = HubPerimeterBayAnchors.SHELL_TOP_RAIL_BOTTOM_PX,
                      dstLPx = (topLeftBlockRightPx - 2f).coerceAtLeast(0f),
                      dstTPx = 0f,
                      dstRPx = (topCenterBlockLeftPx + 2f).coerceAtMost(wPx),
                      dstBPx = topRailBottomPx,
                    )
                  }
                  if (topRightBlockLeftPx > topCenterBlockRightPx - 1f) {
                    drawShellSlice(
                      srcLRef = HubPerimeterBayAnchors.SHELL_TOP_CENTER_BLOCK_END_PX,
                      srcTRef = 0f,
                      srcRRef = HubPerimeterBayAnchors.SHELL_TOP_RIGHT_BLOCK_START_PX,
                      srcBRef = HubPerimeterBayAnchors.SHELL_TOP_RAIL_BOTTOM_PX,
                      dstLPx = (topCenterBlockRightPx - 2f).coerceAtLeast(0f),
                      dstTPx = 0f,
                      dstRPx = (topRightBlockLeftPx + 2f).coerceAtMost(wPx),
                      dstBPx = topRailBottomPx,
                    )
                  }

                  // 2. Left canopy armor pillar joining top-left shoulder cleanly into the 5-bay bottom dock
                  drawShellSlice(
                    srcLRef = 0f,
                    srcTRef = HubPerimeterBayAnchors.SHELL_TOP_RAIL_BOTTOM_PX,
                    srcRRef = HubPerimeterBayAnchors.SHELL_LEFT_PILLAR_WIDTH_PX,
                    srcBRef = HubPerimeterBayAnchors.SHELL_BOTTOM_DOCK_START_Y_PX,
                    dstLPx = 0f,
                    dstTPx = (topRailBottomPx - 1f).coerceAtLeast(0f),
                    dstRPx = leftPillarRightPx,
                    dstBPx = (bottomDockTopPx + 1f).coerceAtMost(hPx),
                  )

                  // 3. Full uncropped edge-to-edge 5-bay bottom cockpit dock band (y=642..756px, starting cleanly below the ring's curved lower arc at y=640px)
                  drawShellSlice(
                    srcLRef = 0f,
                    srcTRef = HubPerimeterBayAnchors.SHELL_BOTTOM_DOCK_START_Y_PX,
                    srcRRef = HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX,
                    srcBRef = HubPerimeterBayAnchors.SHELL_SRC_HEIGHT_PX,
                    dstLPx = 0f,
                    dstTPx = bottomDockTopPx,
                    dstRPx = wPx,
                    dstBPx = hPx,
                  )

                  // 5. Top-Left armor & letterbox rail (0..86px full bezel preserved)
                  drawShellSlice(
                    srcLRef = 0f,
                    srcTRef = 0f,
                    srcRRef = HubPerimeterBayAnchors.SHELL_TOP_LEFT_BLOCK_END_PX,
                    srcBRef = HubPerimeterBayAnchors.SHELL_TOP_RAIL_BOTTOM_PX,
                    dstLPx = 0f,
                    dstTPx = 0f,
                    dstRPx = topLeftBlockRightPx,
                    dstBPx = topRailBottomPx,
                  )

                  // 6. Top-Center armor & letterbox rail
                  drawShellSlice(
                    srcLRef = HubPerimeterBayAnchors.SHELL_TOP_CENTER_BLOCK_START_PX,
                    srcTRef = 0f,
                    srcRRef = HubPerimeterBayAnchors.SHELL_TOP_CENTER_BLOCK_END_PX,
                    srcBRef = HubPerimeterBayAnchors.SHELL_TOP_RAIL_BOTTOM_PX,
                    dstLPx = topCenterBlockLeftPx,
                    dstTPx = 0f,
                    dstRPx = topCenterBlockRightPx,
                    dstBPx = topRailBottomPx,
                  )

                  // 7. Top-Right armor & letterbox rail (includes full diagonal strut joining 1:1 with circular Overwatch ring at y=86px with zero horizontal step)
                  drawShellSlice(
                    srcLRef = HubPerimeterBayAnchors.SHELL_TOP_RIGHT_BLOCK_START_PX,
                    srcTRef = 0f,
                    srcRRef = HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX,
                    srcBRef = HubPerimeterBayAnchors.SHELL_TOP_RAIL_BOTTOM_PX,
                    dstLPx = topRightBlockLeftPx,
                    dstTPx = 0f,
                    dstRPx = wPx,
                    dstBPx = topRailBottomPx,
                  )

                  // 8. Right-stage Overwatch circular ring (STRICT 1:1 UNIFORM SCALE, zero clipping or lower-seam patch)
                  drawShellSlice(
                    srcLRef = HubPerimeterBayAnchors.SHELL_RING_SLICE_START_X_PX,
                    srcTRef = HubPerimeterBayAnchors.SHELL_RING_SLICE_TOP_PX,
                    srcRRef = HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX,
                    srcBRef = HubPerimeterBayAnchors.SHELL_RING_SLICE_BOTTOM_PX,
                    dstLPx = ringOuterLeftPx,
                    dstTPx = (ringBodyTopPx - 1f).coerceAtLeast(0f),
                    dstRPx = wPx,
                    dstBPx = (ringBodyBottomPx + 1f).coerceAtMost(hPx),
                  )

                  // 9. Calm, low-glare 2-tone skin bulkhead accents strictly on opaque armor structures (left pillar bevel + circular Overwatch collar;
                  // zero horizontal hairlines or rectangular washes across the open upper space backdrop beneath the top bays; suppressed immediately when OFF)
                  if (hasDynamicTrim) {
                    drawLine(
                      color = secondaryBevelStrokeColor,
                      start = Offset(leftRailBracketX, topRailBottomPx),
                      end = Offset(leftRailBracketX, (topRailBottomPx + bracketArmLenPx).coerceAtMost(bottomDockTopPx)),
                      strokeWidth = cornerBracketStrokePx,
                      cap = StrokeCap.Round,
                    )
                    drawCircle(
                      color = edgeRimHairlineColor,
                      radius = ringTrimRadiusPx,
                      center = ringTrimCenter,
                      style = ringTrimStroke,
                    )
                  }

                  // 10. Smooth Rift-Core-driven Overwatch flux tubes (4 segmented conduit arcs, upper-right conduit glow & lower-right energy cell; preserves dark bulkhead seams)
                  if (hasDynamicFluxTubes && fluxTubeHaloBrush != null && fluxTubeCoreBrush != null) {
                    val tubeArcCount = HubDynamicHudAccentPolicy.FLUX_TUBE_ARC_STARTS_DEG.size
                    for (idx in 0 until tubeArcCount) {
                      val startDeg = HubDynamicHudAccentPolicy.FLUX_TUBE_ARC_STARTS_DEG[idx]
                      val sweepDeg = HubDynamicHudAccentPolicy.FLUX_TUBE_ARC_SWEEPS_DEG[idx]
                      drawArc(
                        brush = fluxTubeHaloBrush,
                        startAngle = startDeg,
                        sweepAngle = sweepDeg,
                        useCenter = false,
                        topLeft = fluxArcTopLeft,
                        size = fluxArcSize,
                        style = fluxTubeHaloStroke,
                      )
                      drawArc(
                        brush = fluxTubeCoreBrush,
                        startAngle = startDeg,
                        sweepAngle = sweepDeg,
                        useCenter = false,
                        topLeft = fluxArcTopLeft,
                        size = fluxArcSize,
                        style = fluxTubeCoreStroke,
                      )
                    }
                    if (upperRightConduitBrush != null) {
                      drawCircle(
                        brush = upperRightConduitBrush,
                        radius = upperRightConduitRadius,
                        center = cornerRiftCenterPx,
                      )
                    }
                    if (lowerRightCellBrush != null) {
                      drawCircle(
                        brush = lowerRightCellBrush,
                        radius = lowerRightCellRadius,
                        center = lowerRightCellCenter,
                      )
                    }
                  }

                  // 11. Live Corner Rift View clipped cleanly into the circular upper-right cutout (replaces static baked corner Rift graphic)
                  val liveCornerTimeSec = cornerRiftTimeSec
                  clipPath(cornerRiftClipPath) {
                    drawCircle(
                      brush = cornerSocketAbyssBrush,
                      radius = cornerRiftRadiusPx,
                      center = cornerRiftCenterPx,
                    )
                    drawIntoCanvas { canvas ->
                      RiftSpriteBaker.drawAuthoredShipSwirlingCoreVortex(
                        canvas = canvas.nativeCanvas,
                        cx = cornerRiftCenterPx.x,
                        cy = cornerRiftCenterPx.y,
                        coreRadius = cornerRiftRadiusPx * 0.98f,
                        timeSec = liveCornerTimeSec,
                        skinStyle = 0,
                        alphaScale = 1.0f,
                        burnEnergy = 0.16f,
                        shipId = activeChargedShipId,
                      )
                    }
                  }
                  // Machined metallic collar & calm inner bevel shadow sealing the live corner Rift cleanly into the housing
                  drawCircle(
                    color = Color(0xDC040812),
                    radius = cornerRiftRadiusPx,
                    center = cornerRiftCenterPx,
                    style = cornerHousingOuterShadowStroke,
                  )
                  drawCircle(
                    color = cornerHousingRimColor,
                    radius = (cornerRiftRadiusPx - 1.1f * d).coerceAtLeast(4f),
                    center = cornerRiftCenterPx,
                    style = cornerHousingInnerRimStroke,
                  )
                }
              },
        )

        // Non-interactive 1:1 circular geometry marker for automated verification of the live corner Rift cutout placement
        Box(
          modifier =
            Modifier
              .offset(
                x = (cornerCenterXDp - cornerRadiusDp).coerceIn(0f, (rootWidthDp - cornerDiameterDp).coerceAtLeast(0f)).dp,
                y = (cornerCenterYDp - cornerRadiusDp).coerceIn(0f, (rootHeightDp - cornerDiameterDp).coerceAtLeast(0f)).dp,
              )
              .size(cornerDiameterDp.dp)
              .testTag("hub_overwatch_live_corner_rift"),
        )
      }
    } else {
      Image(
        painter = validatedPainter,
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        alpha = 1f,
        modifier = modifier.fillMaxSize().testTag("hub_cockpit_perimeter_frame"),
      )
    }
  } else {
    // Low Graphics / missing-drawable calm procedural cockpit frame:
    // Clean top brow + tapered left/right pillars flowing straight into the bottom dock with 2-tone bulkhead accents,
    // dark seams, and a calm procedural live corner Rift badge matching the charged ship's harnessed Rift Core.
    BoxWithConstraints(
      modifier = modifier.fillMaxSize().testTag("hub_cockpit_perimeter_frame_fallback"),
    ) {
      val fbRootWidthDp = maxWidth.value.coerceAtLeast(640f)
      val fbRootHeightDp = maxHeight.value.coerceAtLeast(360f)
      val fbCornerRadiusDp = (fbRootHeightDp * 0.042f).coerceIn(14f, 24f)
      val fbCornerDiameterDp = fbCornerRadiusDp * 2f
      val fbCornerCenterXDp = (fbRootWidthDp - fbCornerRadiusDp - 14f).coerceAtLeast(fbCornerRadiusDp)
      val fbCornerCenterYDp = (fbCornerRadiusDp + 52f).coerceAtMost(fbRootHeightDp - fbCornerRadiusDp - 72f)

      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .drawWithCache {
              val w = size.width
              val h = size.height
              val d = density.coerceAtLeast(0.5f)
              val sideTopW = 19.dp.toPx().coerceAtMost(w * 0.026f)
              val sideMidW = 15.dp.toPx().coerceAtMost(w * 0.021f)
              val topBrowH = 18.dp.toPx().coerceAtMost(h * 0.038f)
              val topShoulderDrop = 58.dp.toPx().coerceAtMost(h * 0.125f)
              val topCornerChamfer = 56.dp.toPx().coerceAtMost(w * 0.078f)
              val bottomDockClearY = (h - 68.dp.toPx()).coerceAtLeast(h * 0.80f)

              val topCanopyBridgePath =
                Path().apply {
                  moveTo(0f, 0f)
                  lineTo(w, 0f)
                  lineTo(w, topShoulderDrop)
                  lineTo(w - sideTopW, topShoulderDrop * 0.78f)
                  lineTo(w - topCornerChamfer, topBrowH)
                  lineTo(topCornerChamfer, topBrowH)
                  lineTo(sideTopW, topShoulderDrop * 0.78f)
                  lineTo(0f, topShoulderDrop)
                  close()
                }
              val leftCanopyPillarPath =
                Path().apply {
                  moveTo(0f, 0f)
                  lineTo(sideTopW, topShoulderDrop * 0.78f)
                  lineTo(sideMidW, h * 0.48f)
                  lineTo(sideMidW, bottomDockClearY)
                  lineTo(sideMidW, h)
                  lineTo(0f, h)
                  close()
                }
              val rightCanopyPillarPath =
                Path().apply {
                  moveTo(w, 0f)
                  lineTo(w - sideTopW, topShoulderDrop * 0.78f)
                  lineTo(w - sideMidW, h * 0.48f)
                  lineTo(w - sideMidW, bottomDockClearY)
                  lineTo(w - sideMidW, h)
                  lineTo(w, h)
                  close()
                }
              val innerCanopyBevelPath =
                Path().apply {
                  moveTo(sideMidW, bottomDockClearY)
                  lineTo(sideMidW, h * 0.48f)
                  lineTo(sideTopW, topShoulderDrop * 0.78f)
                  lineTo(topCornerChamfer, topBrowH)
                  lineTo(w - topCornerChamfer, topBrowH)
                  lineTo(w - sideTopW, topShoulderDrop * 0.78f)
                  lineTo(w - sideMidW, h * 0.48f)
                  lineTo(w - sideMidW, bottomDockClearY)
                }
              val topMetalBrush =
                Brush.verticalGradient(
                  listOf(Color(0xF52C3B4E), Color(0xEE182434), Color(0xE80C1420)),
                  startY = 0f,
                  endY = topShoulderDrop,
                )
              val leftSideMetalBrush =
                Brush.horizontalGradient(
                  listOf(Color(0xF52A394C), Color(0xEE162130), Color(0xE60B121D)),
                  startX = 0f,
                  endX = sideTopW,
                )
              val rightSideMetalBrush =
                Brush.horizontalGradient(
                  listOf(Color(0xE60B121D), Color(0xEE162130), Color(0xF52A394C)),
                  startX = w - sideTopW,
                  endX = w,
                )
              val bevelStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
              val highlightStrokePx = 0.95.dp.toPx()
              val seamStrokePx = 1.3.dp.toPx()
              val seamY1 = h * 0.32f
              val seamY2 = h * 0.62f
              val leftRibX = sideMidW * 0.44f
              val rightRibX = w - sideMidW * 0.44f
              val fallbackCornerBevelColor =
                if (accentPalette.isDynamicActive) smoothSecondaryBevelColor.copy(alpha = 0.58f)
                else Color(0x6638BDF8)
              val fallbackRailArmorColor =
                if (accentPalette.isDynamicActive) smoothPrimaryArmorColor.copy(alpha = 0.38f)
                else Color(0x4D94A3B8)
              val fallbackTopEdgeRimColor =
                if (accentPalette.isDynamicActive) smoothEdgeRimColor.copy(alpha = 0.50f)
                else Color(0x7A94A3B8)

              // Calm Low Graphics procedural corner Rift core reflecting the charged ship's harnessed Rift
              val fbCornerCenterPx = Offset(fbCornerCenterXDp * d, fbCornerCenterYDp * d)
              val fbCornerRadiusPx = (fbCornerRadiusDp * d).coerceAtLeast(8f)
              val fbRiftCoreBrush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      Color(0xE6F8FAFC),
                      activeRiftCoreFluxPalette.fluxTubePrimaryColor.copy(alpha = 0.86f),
                      activeRiftCoreFluxPalette.fluxTubeSecondaryColor.copy(alpha = 0.48f),
                      Color(0xFF040914),
                    ),
                  center = fbCornerCenterPx,
                  radius = fbCornerRadiusPx,
                )
              val fbCornerRingStroke = Stroke(width = 1.8.dp.toPx())

              onDrawBehind {
                if (w <= 24f || h <= 24f) return@onDrawBehind
                drawPath(path = topCanopyBridgePath, brush = topMetalBrush)
                drawPath(path = leftCanopyPillarPath, brush = leftSideMetalBrush)
                drawPath(path = rightCanopyPillarPath, brush = rightSideMetalBrush)
                drawPath(path = innerCanopyBevelPath, color = Color(0xCC64748B), style = bevelStroke)
                drawLine(
                  color = fallbackTopEdgeRimColor,
                  start = Offset(topCornerChamfer, topBrowH - 1.2.dp.toPx()),
                  end = Offset(w - topCornerChamfer, topBrowH - 1.2.dp.toPx()),
                  strokeWidth = highlightStrokePx,
                )
                drawLine(
                  color = fallbackRailArmorColor,
                  start = Offset(leftRibX, topShoulderDrop),
                  end = Offset(leftRibX, bottomDockClearY),
                  strokeWidth = highlightStrokePx,
                )
                drawLine(
                  color = fallbackRailArmorColor,
                  start = Offset(rightRibX, topShoulderDrop),
                  end = Offset(rightRibX, bottomDockClearY),
                  strokeWidth = highlightStrokePx,
                )
                drawLine(
                  color = fallbackCornerBevelColor,
                  start = Offset(sideTopW + 3.dp.toPx(), topShoulderDrop * 0.72f),
                  end = Offset(topCornerChamfer - 4.dp.toPx(), topBrowH + 2.dp.toPx()),
                  strokeWidth = highlightStrokePx,
                  cap = StrokeCap.Round,
                )
                drawLine(
                  color = fallbackCornerBevelColor,
                  start = Offset(w - sideTopW - 3.dp.toPx(), topShoulderDrop * 0.72f),
                  end = Offset(w - topCornerChamfer + 4.dp.toPx(), topBrowH + 2.dp.toPx()),
                  strokeWidth = highlightStrokePx,
                  cap = StrokeCap.Round,
                )
                drawLine(
                  color = Color(0xAA020611),
                  start = Offset(2.dp.toPx(), seamY1),
                  end = Offset(sideMidW - 1.dp.toPx(), seamY1),
                  strokeWidth = seamStrokePx,
                )
                drawLine(
                  color = Color(0xAA020611),
                  start = Offset(2.dp.toPx(), seamY2),
                  end = Offset(sideMidW - 1.dp.toPx(), seamY2),
                  strokeWidth = seamStrokePx,
                )
                drawLine(
                  color = Color(0xAA020611),
                  start = Offset(w - sideMidW + 1.dp.toPx(), seamY1),
                  end = Offset(w - 2.dp.toPx(), seamY1),
                  strokeWidth = seamStrokePx,
                )
                drawLine(
                  color = Color(0xAA020611),
                  start = Offset(w - sideMidW + 1.dp.toPx(), seamY2),
                  end = Offset(w - 2.dp.toPx(), seamY2),
                  strokeWidth = seamStrokePx,
                )
                // Low Graphics procedural corner Rift core node
                drawCircle(
                  brush = fbRiftCoreBrush,
                  radius = fbCornerRadiusPx,
                  center = fbCornerCenterPx,
                )
                drawCircle(
                  color = Color(0xCC64748B),
                  radius = fbCornerRadiusPx,
                  center = fbCornerCenterPx,
                  style = fbCornerRingStroke,
                )
              }
            },
      )

      Box(
        modifier =
          Modifier
            .offset(
              x = (fbCornerCenterXDp - fbCornerRadiusDp).coerceIn(0f, (fbRootWidthDp - fbCornerDiameterDp).coerceAtLeast(0f)).dp,
              y = (fbCornerCenterYDp - fbCornerRadiusDp).coerceIn(0f, (fbRootHeightDp - fbCornerDiameterDp).coerceAtLeast(0f)).dp,
            )
            .size(fbCornerDiameterDp.dp)
            .testTag("hub_overwatch_live_corner_rift"),
      )
    }
  }
}

internal object HubOverwatchFramePolicy {
  const val DRAW_UPPER_STAGE_HORIZONTAL_SEAM_HAIRLINE: Boolean = false
  const val MIN_LEFT_STAGE_SHIP_BOTTOM_CLEARANCE_DP: Float = 16f

  fun shouldShowIntegratedPerimeterFrame(activeNode: NexusCoreNode): Boolean =
    activeNode != NexusCoreNode.SUBSPACE_COMMS

  fun shouldSuppressLegacyOverwatchBezel(
    activeNode: NexusCoreNode,
    lowGraphics: Boolean,
    hasValidatedPerimeterPainter: Boolean,
  ): Boolean =
    shouldShowIntegratedPerimeterFrame(activeNode) && !lowGraphics && hasValidatedPerimeterPainter
}

/**
 * Codifies Build #417 unified Hub-matched rail/stage/dock layout and button-position lock across all
 * non-Subspace-Comms screens (Hangar, Rift Frame, Resonance, Squadron, Syndicates, Active Rifts / The Conduit,
 * Helm Systems, Pilot Dossier, Shard Store, Live Sector, Changelog, and in-Rift settings), while explicitly
 * excluding Subspace Comms from layout/button-lock changes.
 */
internal object HubUnifiedLayoutPolicy {
  const val SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT: Boolean = true
  const val LOCK_PRIMARY_BUTTON_ANCHORS: Boolean = true
  const val MIN_INTERACTIVE_TOUCH_TARGET_DP: Float = 48f

  val UNIFIED_SUB_BAYS: Set<RiftHubSideBayMode> =
    setOf(
      RiftHubSideBayMode.HANGAR_BAY,
      RiftHubSideBayMode.RIFT_FRAME_BAY,
      RiftHubSideBayMode.CONDUIT_BAY,
      RiftHubSideBayMode.SQUADRON_BAY,
      RiftHubSideBayMode.SYNDICATE_BAY,
      RiftHubSideBayMode.GAME_MODES_BAY,
      RiftHubSideBayMode.HELM_CODEX_BAY,
      RiftHubSideBayMode.DOSSIER_BAY,
      RiftHubSideBayMode.SHARD_STORE_BAY,
      RiftHubSideBayMode.OVERWATCH_INSPECT_BAY,
    )

  fun isUnifiedHubLayoutActiveForNode(node: NexusCoreNode): Boolean =
    node != NexusCoreNode.SUBSPACE_COMMS

  fun isUnifiedHubLayoutActiveForBay(bay: RiftHubSideBayMode): Boolean =
    bay == RiftHubSideBayMode.HUB_MAIN || bay in UNIFIED_SUB_BAYS
}

internal enum class HubShellAccentPixelZone {
  NONE,
  BULKHEAD_PRIMARY_ARMOR,
  BULKHEAD_SECONDARY_BEVEL,
  BULKHEAD_EDGE_RIM,
  OVERWATCH_FLUX,
  CORNER_RIFT_CUTOUT,
}

internal data class HubShellPixelClassification(
  val zone: HubShellAccentPixelZone,
  val weight: Float,
)

/**
 * Pixel-accurate, zero-per-frame-allocation multi-zone accent renderer & bounded cache for `bg_hub_overwatch_cockpit_shell_3d`.
 * Shifts outer cockpit bulkhead surfaces using the 2 dominant high-contrast colors extracted from the charged ship's equipped skin
 * across primary armor plates, contrasting secondary bevels (top pockets, corner brackets, side rails, 5 bottom dock rims), and edge rims;
 * drives Overwatch flux tubes, conduits, and the lower-right energy cell strictly from the charged ship's harnessed Rift Core;
 * and cleanly punches out the circular upper-right corner Rift socket (`1241, 126`, `r = 31.5px`) so the live Rift shader replaces the static graphic.
 */
internal object HubCockpitShellAccentCache {
  private const val MAX_CACHED_ACCENTED_SHELLS = 2

  private class IndexedShellMask(
    val sourceIdentity: Int,
    val width: Int,
    val height: Int,
    val primaryArmorIndices: IntArray,
    val primaryArmorWeights: ByteArray,
    val secondaryBevelIndices: IntArray,
    val secondaryBevelWeights: ByteArray,
    val edgeRimIndices: IntArray,
    val edgeRimWeights: ByteArray,
    val fluxIndices: IntArray,
    val fluxWeights: ByteArray,
    val fluxDualMix: ByteArray,
    val cornerRiftCutoutIndices: IntArray,
    val cornerRiftCutoutAlphaKeep: ByteArray,
  )

  private var cachedMask: IndexedShellMask? = null
  private val accentedShellCache =
    object : LinkedHashMap<String, ImageBitmap>(4, 0.75f, true) {
      override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?): Boolean =
        size > MAX_CACHED_ACCENTED_SHELLS
    }

  internal fun isOverwatchFluxRegion(normX: Float, normY: Float): Boolean =
    normX >= 0.52f && normY >= 0.062f && normY <= 0.858f

  internal fun cornerRiftCutoutDistancePx(normX: Float, normY: Float): Float {
    val refX = normX * HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX
    val refY = normY * HubPerimeterBayAnchors.SHELL_SRC_HEIGHT_PX
    return hypot(
      refX - HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_X_PX,
      refY - HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_Y_PX,
    )
  }

  internal fun isInsideCornerRiftCutout(normX: Float, normY: Float): Boolean =
    cornerRiftCutoutDistancePx(normX, normY) <= HubPerimeterBayAnchors.SHELL_CORNER_RIFT_RADIUS_PX

  internal fun classifyShellAccentPixel(
    argb: Int,
    normX: Float,
    normY: Float,
  ): HubShellPixelClassification {
    val a = (argb ushr 24) and 0xFF
    if (a < 24) return HubShellPixelClassification(HubShellAccentPixelZone.NONE, 0f)
    val cutoutDist = cornerRiftCutoutDistancePx(normX, normY)
    val cutoutInnerR = (HubPerimeterBayAnchors.SHELL_CORNER_RIFT_RADIUS_PX - 1.0f).coerceAtLeast(1f)
    val cutoutOuterR =
      HubPerimeterBayAnchors.SHELL_CORNER_RIFT_RADIUS_PX + HubPerimeterBayAnchors.SHELL_CORNER_RIFT_FEATHER_PX
    if (cutoutDist <= cutoutOuterR) {
      val cutoutStrength =
        if (cutoutDist <= cutoutInnerR) {
          1f
        } else {
          (1f - ((cutoutDist - cutoutInnerR) / (cutoutOuterR - cutoutInnerR).coerceAtLeast(0.5f))).coerceIn(0f, 1f)
        }
      return HubShellPixelClassification(HubShellAccentPixelZone.CORNER_RIFT_CUTOUT, cutoutStrength)
    }

    val r = (argb ushr 16) and 0xFF
    val g = (argb ushr 8) and 0xFF
    val b = argb and 0xFF
    val maxInt = maxOf(r, maxOf(g, b))
    // Keep deep panel seams, recessed dark gunmetal pockets, and dark glass interiors 100% untouched
    if (maxInt < 56) return HubShellPixelClassification(HubShellAccentPixelZone.NONE, 0f)
    val minInt = minOf(r, minOf(g, b))
    val deltaInt = maxInt - minInt
    val maxC = maxInt / 255f
    val sat = deltaInt.toFloat() / maxInt.toFloat()
    val inOverwatchFlux = isOverwatchFluxRegion(normX, normY)

    // Zone 4 (Core): Bright white-hot plasma energy cores inside Overwatch flux tubes / upper-right conduit / lower-right energy cell
    if (inOverwatchFlux && maxC >= 0.82f && sat in 0.04f..0.24f && b >= r + 6) {
      val coreWeight = (((maxC - 0.80f) / 0.20f) * 0.44f).coerceIn(0f, 0.44f)
      return HubShellPixelClassification(HubShellAccentPixelZone.OVERWATCH_FLUX, coreWeight)
    }

    // Zone 1: Mid-tone brushed titanium/steel outer bulkhead armor plates (gentle anodized highlight, never a flat wash)
    if (deltaInt <= 4 || sat < 0.17f) {
      if (maxC in 0.24f..0.78f) {
        val midCurve = 1f - kotlin.math.abs((maxC - 0.48f) / 0.30f).coerceIn(0f, 1f)
        val plateWeight = (0.14f + midCurve * 0.16f).coerceIn(0.12f, 0.30f)
        return HubShellPixelClassification(HubShellAccentPixelZone.BULKHEAD_PRIMARY_ARMOR, plateWeight)
      }
      return HubShellPixelClassification(HubShellAccentPixelZone.NONE, 0f)
    }

    val deltaF = deltaInt.toFloat()
    var hue =
      when (maxInt) {
        r -> 60f * (((g - b) / deltaF) % 6f)
        g -> 60f * (((b - r) / deltaF) + 2f)
        else -> 60f * (((r - g) / deltaF) + 4f)
      }
    if (hue < 0f) hue += 360f

    // Zone 2: Baked warm gold/amber/bronze metallic bevels (top pockets, side rails, corner brackets, 5 bottom bay rims, top-left gear rim, ring clamps)
    if (hue in 14f..68f && sat >= 0.18f && maxC >= 0.22f) {
      val satW = ((sat - 0.16f) / 0.26f).coerceIn(0f, 1f)
      val valW = ((maxC - 0.20f) / 0.24f).coerceIn(0f, 1f)
      val weight = (satW * valW * 0.86f).coerceIn(0f, 0.86f)
      return if (weight > 0.03f) {
        HubShellPixelClassification(HubShellAccentPixelZone.BULKHEAD_SECONDARY_BEVEL, weight)
      } else {
        HubShellPixelClassification(HubShellAccentPixelZone.NONE, 0f)
      }
    }

    // Zone 3 & Zone 4: Luminous cyan/blue/indigo/violet pixels split strictly between Overwatch Rift-core flux and outer bulkhead edge rims
    if (hue in 158f..295f) {
      if (inOverwatchFlux) {
        if (sat >= 0.24f && maxC >= 0.28f) {
          val satW = ((sat - 0.22f) / 0.28f).coerceIn(0f, 1f)
          val valW = ((maxC - 0.26f) / 0.28f).coerceIn(0f, 1f)
          val weight = (satW * valW * 0.94f).coerceIn(0f, 0.94f)
          return if (weight > 0.03f) {
            HubShellPixelClassification(HubShellAccentPixelZone.OVERWATCH_FLUX, weight)
          } else {
            HubShellPixelClassification(HubShellAccentPixelZone.NONE, 0f)
          }
        }
      } else if (sat >= 0.28f && maxC >= 0.34f) {
        // Outer perimeter cyan/teal edge indicator strips & bottom dock notches -> subtle edge-rim zone
        val satW = ((sat - 0.26f) / 0.30f).coerceIn(0f, 1f)
        val valW = ((maxC - 0.32f) / 0.28f).coerceIn(0f, 1f)
        val weight = (satW * valW * 0.82f).coerceIn(0f, 0.82f)
        return if (weight > 0.03f) {
          HubShellPixelClassification(HubShellAccentPixelZone.BULKHEAD_EDGE_RIM, weight)
        } else {
          HubShellPixelClassification(HubShellAccentPixelZone.NONE, 0f)
        }
      } else if (sat < 0.24f && maxC in 0.24f..0.76f) {
        // Cool gunmetal-blue brushed outer armor plates -> primary bulkhead armor highlight
        val midCurve = 1f - kotlin.math.abs((maxC - 0.48f) / 0.28f).coerceIn(0f, 1f)
        val plateWeight = (0.14f + midCurve * 0.14f).coerceIn(0.12f, 0.28f)
        return HubShellPixelClassification(HubShellAccentPixelZone.BULKHEAD_PRIMARY_ARMOR, plateWeight)
      }
    }

    return HubShellPixelClassification(HubShellAccentPixelZone.NONE, 0f)
  }

  private fun colorToHueSat(color: Color): Pair<Float, Float> {
    val r = color.red.coerceIn(0f, 1f)
    val g = color.green.coerceIn(0f, 1f)
    val b = color.blue.coerceIn(0f, 1f)
    val maxC = maxOf(r, maxOf(g, b))
    val minC = minOf(r, minOf(g, b))
    val delta = maxC - minC
    var hue =
      when {
        delta <= 1e-5f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
      }
    if (hue < 0f) hue += 360f
    val sat = if (maxC <= 1e-5f) 0f else delta / maxC
    return hue to sat
  }

  internal fun recolorShellPixelHsv(
    argb: Int,
    targetHue: Float,
    targetSat: Float,
    blendWeight: Float,
    isLuminousEnergy: Boolean,
    isSubtleArmorPlate: Boolean = false,
  ): Int {
    val w = blendWeight.coerceIn(0f, 1f)
    if (w <= 0.001f) return argb
    val a = (argb ushr 24) and 0xFF
    val rInt = (argb ushr 16) and 0xFF
    val gInt = (argb ushr 8) and 0xFF
    val bInt = argb and 0xFF
    val srcR = rInt / 255f
    val srcG = gInt / 255f
    val srcB = bInt / 255f
    val maxC = maxOf(srcR, maxOf(srcG, srcB))
    val minC = minOf(srcR, minOf(srcG, srcB))
    val srcSat = if (maxC <= 1e-5f) 0f else (maxC - minC) / maxC

    val outSat =
      when {
        isLuminousEnergy ->
          (srcSat * 0.35f + (targetSat * 1.12f).coerceAtMost(0.76f) * 0.65f).coerceIn(0.14f, 0.78f)
        isSubtleArmorPlate ->
          (srcSat * 0.30f + targetSat * 0.56f).coerceIn(0.10f, 0.44f)
        else ->
          (srcSat * 0.25f + targetSat * 0.75f).coerceIn(0.14f, 0.72f)
      }
    val outVal = maxC
    val c = outVal * outSat
    val x = c * (1f - kotlin.math.abs(((targetHue / 60f) % 2f) - 1f))
    val m = outVal - c
    val r1: Float
    val g1: Float
    val b1: Float
    when {
      targetHue < 60f -> {
        r1 = c; g1 = x; b1 = 0f
      }
      targetHue < 120f -> {
        r1 = x; g1 = c; b1 = 0f
      }
      targetHue < 180f -> {
        r1 = 0f; g1 = c; b1 = x
      }
      targetHue < 240f -> {
        r1 = 0f; g1 = x; b1 = c
      }
      targetHue < 300f -> {
        r1 = x; g1 = 0f; b1 = c
      }
      else -> {
        r1 = c; g1 = 0f; b1 = x
      }
    }
    val tr = (r1 + m).coerceIn(0f, 1f)
    val tg = (g1 + m).coerceIn(0f, 1f)
    val tb = (b1 + m).coerceIn(0f, 1f)

    val outR = ((srcR + (tr - srcR) * w) * 255f + 0.5f).toInt().coerceIn(0, 255)
    val outG = ((srcG + (tg - srcG) * w) * 255f + 0.5f).toInt().coerceIn(0, 255)
    val outB = ((srcB + (tb - srcB) * w) * 255f + 0.5f).toInt().coerceIn(0, 255)
    return (a shl 24) or (outR shl 16) or (outG shl 8) or outB
  }

  private fun getOrBuildMask(sourceBitmap: android.graphics.Bitmap, pixels: IntArray): IndexedShellMask {
    val id = System.identityHashCode(sourceBitmap)
    val w = sourceBitmap.width
    val h = sourceBitmap.height
    val existing = cachedMask
    if (existing != null && existing.sourceIdentity == id && existing.width == w && existing.height == h) {
      return existing
    }
    val total = w * h
    var primaryArmorCount = 0
    var secondaryBevelCount = 0
    var edgeRimCount = 0
    var fluxCount = 0
    var cornerCutoutCount = 0
    val zoneBuf = ByteArray(total)
    val weightBuf = ByteArray(total)
    val invW = 1f / w.coerceAtLeast(1).toFloat()
    val invH = 1f / h.coerceAtLeast(1).toFloat()
    val cutoutInnerR = (HubPerimeterBayAnchors.SHELL_CORNER_RIFT_RADIUS_PX - 1.0f).coerceAtLeast(1f)
    val cutoutOuterR =
      HubPerimeterBayAnchors.SHELL_CORNER_RIFT_RADIUS_PX + HubPerimeterBayAnchors.SHELL_CORNER_RIFT_FEATHER_PX
    val cutoutFeatherSpan = (cutoutOuterR - cutoutInnerR).coerceAtLeast(0.5f)
    var idx = 0
    for (y in 0 until h) {
      val normY = (y + 0.5f) * invH
      val refY = normY * HubPerimeterBayAnchors.SHELL_SRC_HEIGHT_PX
      val dyCorner = refY - HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_Y_PX
      val inCornerYBand = kotlin.math.abs(dyCorner) <= cutoutOuterR
      val inOverwatchY = normY >= 0.062f && normY <= 0.858f
      for (x in 0 until w) {
        val argb = pixels[idx]
        val a = (argb ushr 24) and 0xFF
        if (a >= 24) {
          val normX = (x + 0.5f) * invW
          var handledAsCornerCutout = false
          if (inCornerYBand) {
            val dxCorner = normX * HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX - HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_X_PX
            val distSq = dxCorner * dxCorner + dyCorner * dyCorner
            if (distSq <= cutoutOuterR * cutoutOuterR) {
              val dist = sqrt(distSq)
              val alphaKeep =
                if (dist <= cutoutInnerR) {
                  0
                } else {
                  (((dist - cutoutInnerR) / cutoutFeatherSpan).coerceIn(0f, 1f) * 255f + 0.5f)
                    .toInt()
                    .coerceIn(0, 255)
                }
              zoneBuf[idx] = 5
              weightBuf[idx] = alphaKeep.toByte()
              cornerCutoutCount++
              handledAsCornerCutout = true
            }
          }
          if (!handledAsCornerCutout) {
            val r = (argb ushr 16) and 0xFF
            val g = (argb ushr 8) and 0xFF
            val b = argb and 0xFF
            val maxInt = maxOf(r, maxOf(g, b))
            if (maxInt >= 56) {
              val minInt = minOf(r, minOf(g, b))
              val deltaInt = maxInt - minInt
              val maxC = maxInt / 255f
              val sat = deltaInt.toFloat() / maxInt.toFloat()
              val inOverwatch = inOverwatchY && normX >= 0.52f
              if (inOverwatch && maxC >= 0.82f && sat in 0.04f..0.24f && b >= r + 6) {
                val cw = (((maxC - 0.80f) / 0.20f) * 0.44f).coerceIn(0f, 0.44f)
                if (cw > 0.03f) {
                  zoneBuf[idx] = 4
                  weightBuf[idx] = (cw * 255f + 0.5f).toInt().coerceIn(1, 255).toByte()
                  fluxCount++
                }
              } else if (deltaInt <= 4 || sat < 0.17f) {
                if (maxC in 0.24f..0.78f) {
                  val midCurve = 1f - kotlin.math.abs((maxC - 0.48f) / 0.30f).coerceIn(0f, 1f)
                  val pw = (0.14f + midCurve * 0.16f).coerceIn(0.12f, 0.30f)
                  zoneBuf[idx] = 1
                  weightBuf[idx] = (pw * 255f + 0.5f).toInt().coerceIn(1, 255).toByte()
                  primaryArmorCount++
                }
              } else {
                val deltaF = deltaInt.toFloat()
                var hue =
                  when (maxInt) {
                    r -> 60f * (((g - b) / deltaF) % 6f)
                    g -> 60f * (((b - r) / deltaF) + 2f)
                    else -> 60f * (((r - g) / deltaF) + 4f)
                  }
                if (hue < 0f) hue += 360f
                if (hue in 14f..68f && sat >= 0.18f && maxC >= 0.22f) {
                  val satW = ((sat - 0.16f) / 0.26f).coerceIn(0f, 1f)
                  val valW = ((maxC - 0.20f) / 0.24f).coerceIn(0f, 1f)
                  val bw = (satW * valW * 0.86f).coerceIn(0f, 0.86f)
                  if (bw > 0.03f) {
                    zoneBuf[idx] = 2
                    weightBuf[idx] = (bw * 255f + 0.5f).toInt().coerceIn(1, 255).toByte()
                    secondaryBevelCount++
                  }
                } else if (hue in 158f..295f) {
                  if (inOverwatch) {
                    if (sat >= 0.24f && maxC >= 0.28f) {
                      val satW = ((sat - 0.22f) / 0.28f).coerceIn(0f, 1f)
                      val valW = ((maxC - 0.26f) / 0.28f).coerceIn(0f, 1f)
                      val fw = (satW * valW * 0.94f).coerceIn(0f, 0.94f)
                      if (fw > 0.03f) {
                        zoneBuf[idx] = 4
                        weightBuf[idx] = (fw * 255f + 0.5f).toInt().coerceIn(1, 255).toByte()
                        fluxCount++
                      }
                    }
                  } else if (sat >= 0.28f && maxC >= 0.34f) {
                    val satW = ((sat - 0.26f) / 0.30f).coerceIn(0f, 1f)
                    val valW = ((maxC - 0.32f) / 0.28f).coerceIn(0f, 1f)
                    val ew = (satW * valW * 0.82f).coerceIn(0f, 0.82f)
                    if (ew > 0.03f) {
                      zoneBuf[idx] = 3
                      weightBuf[idx] = (ew * 255f + 0.5f).toInt().coerceIn(1, 255).toByte()
                      edgeRimCount++
                    }
                  } else if (sat < 0.24f && maxC in 0.24f..0.76f) {
                    val midCurve = 1f - kotlin.math.abs((maxC - 0.48f) / 0.28f).coerceIn(0f, 1f)
                    val pw = (0.14f + midCurve * 0.14f).coerceIn(0.12f, 0.28f)
                    zoneBuf[idx] = 1
                    weightBuf[idx] = (pw * 255f + 0.5f).toInt().coerceIn(1, 255).toByte()
                    primaryArmorCount++
                  }
                }
              }
            }
          }
        }
        idx++
      }
    }

    val primaryArmorIndices = IntArray(primaryArmorCount)
    val primaryArmorWeights = ByteArray(primaryArmorCount)
    val secondaryBevelIndices = IntArray(secondaryBevelCount)
    val secondaryBevelWeights = ByteArray(secondaryBevelCount)
    val edgeRimIndices = IntArray(edgeRimCount)
    val edgeRimWeights = ByteArray(edgeRimCount)
    val fluxIndices = IntArray(fluxCount)
    val fluxWeights = ByteArray(fluxCount)
    val fluxDualMix = ByteArray(fluxCount)
    val cornerRiftCutoutIndices = IntArray(cornerCutoutCount)
    val cornerRiftCutoutAlphaKeep = ByteArray(cornerCutoutCount)
    var pPos = 0
    var bPos = 0
    var ePos = 0
    var fPos = 0
    var cPos = 0
    for (p in 0 until total) {
      when (zoneBuf[p].toInt()) {
        1 -> {
          primaryArmorIndices[pPos] = p
          primaryArmorWeights[pPos] = weightBuf[p]
          pPos++
        }
        2 -> {
          secondaryBevelIndices[bPos] = p
          secondaryBevelWeights[bPos] = weightBuf[p]
          bPos++
        }
        3 -> {
          edgeRimIndices[ePos] = p
          edgeRimWeights[ePos] = weightBuf[p]
          ePos++
        }
        4 -> {
          fluxIndices[fPos] = p
          fluxWeights[fPos] = weightBuf[p]
          val py = p / w
          val px = p - py * w
          val normY = (py + 0.5f) * invH
          val normX = (px + 0.5f) * invW
          val dualMix = (((0.85f - normY) * 0.72f + (normX - 0.52f) * 0.45f)).coerceIn(0f, 1f)
          fluxDualMix[fPos] = (dualMix * 255f + 0.5f).toInt().coerceIn(0, 255).toByte()
          fPos++
        }
        5 -> {
          cornerRiftCutoutIndices[cPos] = p
          cornerRiftCutoutAlphaKeep[cPos] = weightBuf[p]
          cPos++
        }
      }
    }
    val built =
      IndexedShellMask(
        sourceIdentity = id,
        width = w,
        height = h,
        primaryArmorIndices = primaryArmorIndices,
        primaryArmorWeights = primaryArmorWeights,
        secondaryBevelIndices = secondaryBevelIndices,
        secondaryBevelWeights = secondaryBevelWeights,
        edgeRimIndices = edgeRimIndices,
        edgeRimWeights = edgeRimWeights,
        fluxIndices = fluxIndices,
        fluxWeights = fluxWeights,
        fluxDualMix = fluxDualMix,
        cornerRiftCutoutIndices = cornerRiftCutoutIndices,
        cornerRiftCutoutAlphaKeep = cornerRiftCutoutAlphaKeep,
      )
    cachedMask = built
    return built
  }

  @Synchronized
  fun resolveAccentedShellImageBitmap(
    sourceBitmap: android.graphics.Bitmap?,
    sourceImageBitmap: ImageBitmap,
    accentPalette: HubDynamicAccentPalette,
  ): ImageBitmap {
    if (!accentPalette.isDynamicActive || sourceBitmap == null || sourceBitmap.isRecycled) {
      return sourceImageBitmap
    }
    val w = sourceBitmap.width
    val h = sourceBitmap.height
    if (w <= 1 || h <= 1) return sourceImageBitmap
    val sourceId = System.identityHashCode(sourceBitmap)
    val bulkhead = accentPalette.bulkheadPalette
    val riftFlux = accentPalette.riftCoreFluxPalette
    val primaryArmorArgb = bulkhead.primaryArmorHighlight.toArgb()
    val secondaryBevelArgb = bulkhead.secondaryBevelAccent.toArgb()
    val edgeRimArgb = bulkhead.subtleEdgeRim.toArgb()
    val flux1Argb = riftFlux.fluxTubePrimaryColor.toArgb()
    val flux2Argb = riftFlux.fluxTubeSecondaryColor.toArgb()
    val cacheKey = "$sourceId|${w}x${h}|$primaryArmorArgb|$secondaryBevelArgb|$edgeRimArgb|$flux1Argb|$flux2Argb"
    accentedShellCache[cacheKey]?.let { return it }

    return runCatching {
      val pixels = IntArray(w * h)
      sourceBitmap.getPixels(pixels, 0, w, 0, 0, w, h)
      val mask = getOrBuildMask(sourceBitmap, pixels)
      if (
        mask.primaryArmorIndices.isEmpty() &&
        mask.secondaryBevelIndices.isEmpty() &&
        mask.edgeRimIndices.isEmpty() &&
        mask.fluxIndices.isEmpty() &&
        mask.cornerRiftCutoutIndices.isEmpty()
      ) {
        accentedShellCache[cacheKey] = sourceImageBitmap
        return@runCatching sourceImageBitmap
      }
      val (primaryArmorHue, primaryArmorSat) = colorToHueSat(bulkhead.primaryArmorHighlight)
      val (bevelHue, bevelSat) = colorToHueSat(bulkhead.secondaryBevelAccent)
      val (edgeRimHue, edgeRimSat) = colorToHueSat(bulkhead.subtleEdgeRim)
      val (flux1Hue, flux1Sat) = colorToHueSat(riftFlux.fluxTubePrimaryColor)
      val (flux2Hue, flux2Sat) = colorToHueSat(riftFlux.fluxTubeSecondaryColor)
      val useDualFluxTone = flux1Argb != flux2Argb

      // Zone 1: Subtle anodized primary dominant skin color on brushed armor plates (preserves dark seams & brushed metal grain)
      for (i in mask.primaryArmorIndices.indices) {
        val pixelIdx = mask.primaryArmorIndices[i]
        val weight = (mask.primaryArmorWeights[i].toInt() and 0xFF) / 255f
        pixels[pixelIdx] =
          recolorShellPixelHsv(
            argb = pixels[pixelIdx],
            targetHue = primaryArmorHue,
            targetSat = primaryArmorSat,
            blendWeight = weight,
            isLuminousEnergy = false,
            isSubtleArmorPlate = true,
          )
      }

      // Zone 2: High-contrast secondary dominant skin color on top bays, corner brackets, side rails, 5 bottom dock rims & top-left gear rim
      for (i in mask.secondaryBevelIndices.indices) {
        val pixelIdx = mask.secondaryBevelIndices[i]
        val weight = (mask.secondaryBevelWeights[i].toInt() and 0xFF) / 255f
        pixels[pixelIdx] =
          recolorShellPixelHsv(
            argb = pixels[pixelIdx],
            targetHue = bevelHue,
            targetSat = bevelSat,
            blendWeight = weight,
            isLuminousEnergy = false,
          )
      }

      // Zone 3: Crisp outer bulkhead perimeter edge-rim strips & bottom dock notches harmonized to the 2-tone skin palette
      for (i in mask.edgeRimIndices.indices) {
        val pixelIdx = mask.edgeRimIndices[i]
        val weight = (mask.edgeRimWeights[i].toInt() and 0xFF) / 255f
        pixels[pixelIdx] =
          recolorShellPixelHsv(
            argb = pixels[pixelIdx],
            targetHue = edgeRimHue,
            targetSat = edgeRimSat,
            blendWeight = weight,
            isLuminousEnergy = false,
          )
      }

      // Zone 4: Rift-Core-driven Overwatch flux tubes, upper-right Rift conduit & lower-right energy cell (100% decoupled from armor skin)
      for (i in mask.fluxIndices.indices) {
        val pixelIdx = mask.fluxIndices[i]
        val weight = (mask.fluxWeights[i].toInt() and 0xFF) / 255f
        val hue: Float
        val sat: Float
        if (useDualFluxTone) {
          val mix = (mask.fluxDualMix[i].toInt() and 0xFF) / 255f
          var dh = flux2Hue - flux1Hue
          if (dh > 180f) dh -= 360f
          if (dh < -180f) dh += 360f
          if (kotlin.math.abs(dh) <= 95f) {
            var blendedHue = flux1Hue + dh * mix
            if (blendedHue < 0f) blendedHue += 360f
            if (blendedHue >= 360f) blendedHue -= 360f
            hue = blendedHue
            sat = flux1Sat + (flux2Sat - flux1Sat) * mix
          } else {
            val useSecondary = mix >= 0.52f
            hue = if (useSecondary) flux2Hue else flux1Hue
            sat = if (useSecondary) flux2Sat else flux1Sat
          }
        } else {
          hue = flux1Hue
          sat = flux1Sat
        }
        pixels[pixelIdx] =
          recolorShellPixelHsv(
            argb = pixels[pixelIdx],
            targetHue = hue,
            targetSat = sat,
            blendWeight = weight,
            isLuminousEnergy = true,
          )
      }

      // Zone 5: Circular upper-right corner Rift cutout (punches out static baked Rift swirl with smooth anti-aliased inner bezel feather)
      for (i in mask.cornerRiftCutoutIndices.indices) {
        val pixelIdx = mask.cornerRiftCutoutIndices[i]
        val keepAlpha = mask.cornerRiftCutoutAlphaKeep[i].toInt() and 0xFF
        if (keepAlpha == 0) {
          pixels[pixelIdx] = 0x00000000
        } else {
          val orig = pixels[pixelIdx]
          val origA = (orig ushr 24) and 0xFF
          val newA = ((origA * keepAlpha) / 255).coerceIn(0, 255)
          pixels[pixelIdx] = (newA shl 24) or (orig and 0x00FFFFFF)
        }
      }

      val accentedBmp = android.graphics.Bitmap.createBitmap(pixels, w, h, android.graphics.Bitmap.Config.ARGB_8888)
      val accentedImageBitmap = accentedBmp.asImageBitmap()
      accentedShellCache[cacheKey] = accentedImageBitmap
      accentedImageBitmap
    }.getOrDefault(sourceImageBitmap)
  }

  @Synchronized
  internal fun cachedEntryCountForTests(): Int = accentedShellCache.size

  @Synchronized
  internal fun clearForTests() {
    cachedMask = null
    accentedShellCache.clear()
    HubBulkheadSkinAccentResolver.clearForTests()
  }
}

/**
 * Harnessed Rift Core palette aligned 1:1 with `RiftSpriteBaker.drawAuthoredShipSwirlingCoreVortex(shipId, skinStyle = 0)`
 * so the Overwatch flux tubes, upper-right conduit, lower-right energy cell, and live corner Rift shader match the exact
 * Rift harnessed inside the currently charged ship's core.
 */
internal enum class HubHarnessedRiftType(
  val displayName: String,
  val primaryFluxHex: Long,
  val secondaryFluxHex: Long,
) {
  PHASE_RIFT("Phase Rift", 0xFF00F5D4L, 0xFF0284C7L),
  GRAVITY_RIFT("Gravity Rift", 0xFFF59E0BL, 0xFFEA580CL),
  REPULSOR_RIFT("Repulsor Rift", 0xFFDC2626L, 0xFFFB7185L),
  VOID_RIFT("Void Rift", 0xFFE879F9L, 0xFF7C3AEDL),
  CHRONO_RIFT("Chrono Rift", 0xFF34D399L, 0xFF10B981L),
  KINETIC_RIFT("Kinetic Rift", 0xFF84CC16L, 0xFF14B8A6L),
  STASIS_RIFT("Stasis Rift", 0xFF9333EAL, 0xFF67E8F9L),
  UNSTABLE_RIFT("Unstable Rift", 0xFFFB7185L, 0xFFFDE047L),
}

internal data class ExtractedTwoToneSkinColors(
  val dominantPrimaryColor: Color,
  val dominantSecondaryColor: Color,
  val hueSeparationDeg: Float,
  val extractedFromBitmap: Boolean,
)

/**
 * Decoupled 2-tone dominant skin cockpit bulkhead palette driven strictly by the charged ship and equipped armor skin.
 * Extracts and caches the 2 dominant high-contrast colors from the equipped skin (excluding the central Rift Core socket),
 * splitting them across primary armor plates, contrasting secondary bevels (top bays, corner brackets, side rails,
 * 5 bottom dock rims), and a harmonized edge rim (never a flat wash, never re-tints text colors).
 */
internal data class HubBulkheadMultiTonePalette(
  val isDynamicActive: Boolean,
  val shipId: Int,
  val trimStyleId: Int,
  val primaryArmorHighlight: Color,
  val secondaryBevelAccent: Color,
  val subtleEdgeRim: Color,
  val rimTintAlpha: Float,
  val clampedSaturation: Float,
  val clampedValue: Float,
  val tintsTextColors: Boolean = false,
  val dominantPrimaryColor: Color = primaryArmorHighlight,
  val dominantSecondaryColor: Color = secondaryBevelAccent,
  val dominantHueSeparationDeg: Float = 0f,
)

/**
 * Decoupled Overwatch flux-tube palette driven strictly by the Rift Core harnessed by the locked-in ship.
 * Governs the circular Overwatch ring flux tubes, energy segments, upper-right Rift conduit, and lower-right
 * energy cell without coupling to armor skin or bulkhead plate color.
 */
internal data class HubRiftCoreFluxPalette(
  val isDynamicActive: Boolean,
  val shipId: Int,
  val harnessedRift: HubHarnessedRiftType,
  val fluxTubePrimaryColor: Color,
  val fluxTubeSecondaryColor: Color,
  val fluxTubeGlowAlpha: Float,
  val tintsTextColors: Boolean = false,
)

internal data class HubDynamicAccentPalette(
  val isDynamicActive: Boolean,
  val shipId: Int,
  val trimStyleId: Int,
  val primaryTrim: Color,
  val secondaryTrim: Color,
  val bulkheadPrimaryArmorColor: Color,
  val bulkheadSecondaryBevelColor: Color,
  val bulkheadEdgeRimColor: Color,
  val cockpitFrameTintColor: Color,
  val rimTintAlpha: Float,
  val harnessedRift: HubHarnessedRiftType,
  val fluxTubePrimaryColor: Color,
  val fluxTubeSecondaryColor: Color,
  val fluxTubeGlowAlpha: Float,
  val bulkheadPalette: HubBulkheadMultiTonePalette,
  val riftCoreFluxPalette: HubRiftCoreFluxPalette,
  val clampedSaturation: Float,
  val clampedValue: Float,
  val tintsTextColors: Boolean = false,
)

internal object HubBulkheadSkinAccentResolver {
  internal const val CALM_FRAME_RIM_ALPHA = 0.12f
  internal const val MIN_TWO_TONE_HUE_SEPARATION_DEG = 40f
  private const val MAX_CACHED_SKIN_PAIRS = 16
  private const val HUE_HISTOGRAM_BINS = 36

  private val extractedSkinPairCache =
    object : LinkedHashMap<String, ExtractedTwoToneSkinColors>(16, 0.75f, true) {
      override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ExtractedTwoToneSkinColors>?): Boolean =
        size > MAX_CACHED_SKIN_PAIRS
    }

  internal val NEUTRAL_BULKHEAD_PALETTE: HubBulkheadMultiTonePalette =
    HubBulkheadMultiTonePalette(
      isDynamicActive = false,
      shipId = 0,
      trimStyleId = 0,
      primaryArmorHighlight = Color(0xFF00F5D4),
      secondaryBevelAccent = Color(0xFF38BDF8),
      subtleEdgeRim = Color(0xFF64748B),
      rimTintAlpha = 0f,
      clampedSaturation = 0f,
      clampedValue = 0f,
      tintsTextColors = false,
      dominantPrimaryColor = Color(0xFF00F5D4),
      dominantSecondaryColor = Color(0xFF38BDF8),
      dominantHueSeparationDeg = 0f,
    )

  private data class MultiToneSkinTriad(
    val primaryArmorHex: Long,
    val secondaryBevelHex: Long,
    val subtleEdgeRimHex: Long,
  )

  private fun resolveShipStockTriad(shipId: Int, customFrameAccentHex: Long): MultiToneSkinTriad =
    when (shipId) {
      1 -> MultiToneSkinTriad(0xFF38BDF8L, 0xFFEAB308L, 0xFF2DD4BFL) // Pulsar: Sky-Cyan armor, Gold bevel, Teal rim
      4 -> MultiToneSkinTriad(0xFFFFB300L, 0xFF38BDF8L, 0xFFFB923CL) // Quasar: Amber-Gold armor, Titanium-Sky bevel, Copper rim
      5 -> MultiToneSkinTriad(0xFF00E5FFL, 0xFFF59E0BL, 0xFF60A5FAL) // Orion: Arc-Cyan armor, Strike-Amber bevel, Cobalt rim
      6 -> MultiToneSkinTriad(0xFFB388FFL, 0xFF2DD4BFL, 0xFF818CF8L) // Umbra: Void-Violet armor, Stealth-Teal bevel, Indigo rim
      7 -> MultiToneSkinTriad(0xFF34D399L, 0xFFFACC15L, 0xFF22D3EEL) // Solaris: Solar-Emerald armor, Prism-Gold bevel, Cyan rim
      8 -> MultiToneSkinTriad(0xFF66BB6AL, 0xFFFB923CL, 0xFF2DD4BFL) // Manta: Tactical-Jade armor, Hazard-Amber bevel, Seafoam rim
      9 -> MultiToneSkinTriad(0xFFEC4899L, 0xFF818CF8L, 0xFF38BDF8L) // Eclipse: Stasis-Magenta armor, Interdictor-Indigo bevel, Cryo-Sky rim
      10 -> {
        val base = Color(customFrameAccentHex)
        MultiToneSkinTriad(
          primaryArmorHex = customFrameAccentHex,
          secondaryBevelHex = HubDynamicHudAccentPolicy.rotateColorHueHex(base, +56f),
          subtleEdgeRimHex = HubDynamicHudAccentPolicy.rotateColorHueHex(base, -44f),
        )
      }
      else -> {
        val fallbackHex = RiftCodex.getShipById(shipId).accentColorHex.toLong() and 0xFFFFFFFFL
        val base = Color(fallbackHex)
        MultiToneSkinTriad(
          primaryArmorHex = fallbackHex,
          secondaryBevelHex = HubDynamicHudAccentPolicy.rotateColorHueHex(base, +52f),
          subtleEdgeRimHex = HubDynamicHudAccentPolicy.rotateColorHueHex(base, -40f),
        )
      }
    }

  private fun resolveEquippedSkinTriad(trimStyleId: Int): MultiToneSkinTriad? =
    when (trimStyleId.coerceIn(0, 5)) {
      0 -> null // Standard Foundry uses canonical ship multi-tone triad
      1 -> MultiToneSkinTriad(0xFF2F4FB8L, 0xFFEAB308L, 0xFF00F5D4L) // Obsidian Ice-Cyan: Cobalt armor, Solar-Gold bevel, Ice-Cyan rim
      2 -> MultiToneSkinTriad(0xFFD97706L, 0xFFC026D3L, 0xFF38BDF8L) // Sovereign Solar Gold: Gold armor, Royal-Magenta bevel, Sovereign-Cyan rim
      3 -> MultiToneSkinTriad(0xFF9333EAL, 0xFFF59E0BL, 0xFF22D3EEL) // Rift Singularity Violet: Violet armor, Supernova-Amber bevel, Astral-Cyan rim
      4 -> MultiToneSkinTriad(0xFFE11D48L, 0xFFFACC15L, 0xFF2DD4BFL) // Crimson Forge Anodized: Crimson armor, Forge-Gold bevel, Forged-Teal rim
      5 -> MultiToneSkinTriad(0xFF16A34AL, 0xFFF59E0BL, 0xFF38BDF8L) // Cryo-Titanium Stealth: Emerald-Titanium armor, Sovereign-Bronze bevel, Cryo-Sky rim
      else -> null
    }

  private fun blendColors(a: Color, b: Color, weightB: Float): Color {
    val wb = weightB.coerceIn(0f, 1f)
    val wa = 1f - wb
    return Color(
      red = (a.red * wa + b.red * wb).coerceIn(0f, 1f),
      green = (a.green * wa + b.green * wb).coerceIn(0f, 1f),
      blue = (a.blue * wa + b.blue * wb).coerceIn(0f, 1f),
      alpha = 1f,
    )
  }

  internal fun colorHueDeg(color: Color): Float {
    val r = color.red.coerceIn(0f, 1f)
    val g = color.green.coerceIn(0f, 1f)
    val b = color.blue.coerceIn(0f, 1f)
    val maxC = maxOf(r, maxOf(g, b))
    val minC = minOf(r, minOf(g, b))
    val delta = maxC - minC
    if (delta <= 1e-5f) return 0f
    var hue =
      when {
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
      }
    if (hue < 0f) hue += 360f
    return hue
  }

  internal fun circularHueDistanceDeg(h1: Float, h2: Float): Float {
    val diff = kotlin.math.abs((((h1 - h2) % 360f) + 360f) % 360f)
    return minOf(diff, 360f - diff)
  }

  /**
   * Extracts the 2 dominant high-contrast armor colors from a charged ship's equipped skin bitmap via a 36-bin HSV
   * hue histogram while excluding the central Rift Core socket so harnessed Rift energy never leaks into bulkhead skin tones.
   * Guarantees at least `MIN_TWO_TONE_HUE_SEPARATION_DEG` (40 deg) separation and calm low-glare clamping.
   */
  internal fun extractDominantTwoToneSkinColors(
    bitmap: android.graphics.Bitmap?,
    fallbackPrimaryColor: Color,
    fallbackSecondaryColor: Color,
    coreSocket: AuthoredCoreSocket? = null,
  ): ExtractedTwoToneSkinColors {
    var rawPrimary = fallbackPrimaryColor
    var rawSecondary = fallbackSecondaryColor
    var extractedFromBitmap = false

    if (bitmap != null && !bitmap.isRecycled && bitmap.width >= 4 && bitmap.height >= 4) {
      val w = bitmap.width
      val h = bitmap.height
      val step = (maxOf(w, h) / 64).coerceAtLeast(1)
      val pixels = IntArray(w * h)
      bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

      val binWeight = FloatArray(HUE_HISTOGRAM_BINS)
      val binR = FloatArray(HUE_HISTOGRAM_BINS)
      val binG = FloatArray(HUE_HISTOGRAM_BINS)
      val binB = FloatArray(HUE_HISTOGRAM_BINS)
      var totalWeight = 0f
      val invW = 1f / w.toFloat()
      val invH = 1f / h.toFloat()
      val coreExcludeR = if (coreSocket != null) (coreSocket.radiusFrac * 1.22f).coerceIn(0.08f, 0.24f) else 0f
      val coreExcludeRSq = coreExcludeR * coreExcludeR

      var y = 0
      while (y < h) {
        val normY = (y + 0.5f) * invH
        val dyCore = if (coreSocket != null) normY - coreSocket.centerYFrac else 1f
        val rowOffset = y * w
        var x = 0
        while (x < w) {
          val argb = pixels[rowOffset + x]
          val a = (argb ushr 24) and 0xFF
          if (a >= 140) {
            val insideCore =
              if (coreSocket != null) {
                val dxCore = (x + 0.5f) * invW - coreSocket.centerXFrac
                (dxCore * dxCore + dyCore * dyCore) <= coreExcludeRSq
              } else {
                false
              }
            if (!insideCore) {
              val r = ((argb ushr 16) and 0xFF) / 255f
              val g = ((argb ushr 8) and 0xFF) / 255f
              val b = (argb and 0xFF) / 255f
              val maxC = maxOf(r, maxOf(g, b))
              val minC = minOf(r, minOf(g, b))
              val delta = maxC - minC
              val sat = if (maxC <= 1e-5f) 0f else delta / maxC
              if (maxC >= 0.20f && sat >= 0.16f && delta > 0.03f) {
                var hue =
                  when {
                    maxC == r -> 60f * (((g - b) / delta) % 6f)
                    maxC == g -> 60f * (((b - r) / delta) + 2f)
                    else -> 60f * (((r - g) / delta) + 4f)
                  }
                if (hue < 0f) hue += 360f
                val bin = ((hue / 10f).toInt()).coerceIn(0, HUE_HISTOGRAM_BINS - 1)
                val weight = sat * sat * (0.45f + maxC * 0.55f)
                binWeight[bin] += weight
                binR[bin] += r * weight
                binG[bin] += g * weight
                binB[bin] += b * weight
                totalWeight += weight
              }
            }
          }
          x += step
        }
        y += step
      }

      if (totalWeight > 0.25f) {
        fun sampleClusterColor(centerBin: Int): Color {
          var sw = 0f
          var sr = 0f
          var sg = 0f
          var sb = 0f
          for (offset in -1..1) {
            val bIdx = (centerBin + offset + HUE_HISTOGRAM_BINS) % HUE_HISTOGRAM_BINS
            val wBin = binWeight[bIdx]
            sw += wBin
            sr += binR[bIdx]
            sg += binG[bIdx]
            sb += binB[bIdx]
          }
          if (sw <= 1e-5f) return fallbackPrimaryColor
          return Color(
            red = (sr / sw).coerceIn(0f, 1f),
            green = (sg / sw).coerceIn(0f, 1f),
            blue = (sb / sw).coerceIn(0f, 1f),
            alpha = 1f,
          )
        }

        var bestBin1 = 0
        var bestWeight1 = -1f
        for (i in 0 until HUE_HISTOGRAM_BINS) {
          val clusterW =
            binWeight[(i - 1 + HUE_HISTOGRAM_BINS) % HUE_HISTOGRAM_BINS] * 0.5f +
              binWeight[i] +
              binWeight[(i + 1) % HUE_HISTOGRAM_BINS] * 0.5f
          if (clusterW > bestWeight1) {
            bestWeight1 = clusterW
            bestBin1 = i
          }
        }
        rawPrimary = sampleClusterColor(bestBin1)
        val primaryHue = colorHueDeg(rawPrimary)
        extractedFromBitmap = true

        var bestBin2 = -1
        var bestWeight2 = totalWeight * 0.045f
        for (i in 0 until HUE_HISTOGRAM_BINS) {
          val candidateHue = i * 10f + 5f
          if (circularHueDistanceDeg(primaryHue, candidateHue) >= MIN_TWO_TONE_HUE_SEPARATION_DEG) {
            val clusterW =
              binWeight[(i - 1 + HUE_HISTOGRAM_BINS) % HUE_HISTOGRAM_BINS] * 0.5f +
                binWeight[i] +
                binWeight[(i + 1) % HUE_HISTOGRAM_BINS] * 0.5f
            if (clusterW > bestWeight2) {
              bestWeight2 = clusterW
              bestBin2 = i
            }
          }
        }
        if (bestBin2 >= 0) {
          rawSecondary = sampleClusterColor(bestBin2)
        }
      }
    }

    // Enforce high-contrast hue separation (>= 40 deg) between the 2 dominant tones so bulkheads never collapse into a flat wash
    val h1 = colorHueDeg(rawPrimary)
    val h2 = colorHueDeg(rawSecondary)
    val enforcedSecondary =
      if (circularHueDistanceDeg(h1, h2) >= MIN_TWO_TONE_HUE_SEPARATION_DEG) {
        rawSecondary
      } else {
        val fallbackH2 = colorHueDeg(fallbackSecondaryColor)
        if (circularHueDistanceDeg(h1, fallbackH2) >= MIN_TWO_TONE_HUE_SEPARATION_DEG) {
          fallbackSecondaryColor
        } else {
          Color(HubDynamicHudAccentPolicy.rotateColorHueHex(rawPrimary, +58f))
        }
      }

    val (primaryClamped, _, _) = HubDynamicHudAccentPolicy.clampLowGlareCalmColor(rawPrimary)
    val (secondaryClamped, _, _) = HubDynamicHudAccentPolicy.clampLowGlareCalmColor(enforcedSecondary)
    val finalSepDeg = circularHueDistanceDeg(colorHueDeg(primaryClamped), colorHueDeg(secondaryClamped))
    return ExtractedTwoToneSkinColors(
      dominantPrimaryColor = primaryClamped,
      dominantSecondaryColor = secondaryClamped,
      hueSeparationDeg = finalSepDeg,
      extractedFromBitmap = extractedFromBitmap,
    )
  }

  @Synchronized
  fun resolveBulkheadPalette(
    shipId: Int,
    trimStyleId: Int,
    dynamicEnabled: Boolean,
    customFrameAccentHex: Long = RiftCodex.customShip9Spec.accentColorHex.toLong() and 0xFFFFFFFFL,
  ): HubBulkheadMultiTonePalette {
    val safeShipId = shipId.coerceIn(1, 10)
    val safeTrimId = trimStyleId.coerceIn(0, 5)
    if (!dynamicEnabled) {
      return NEUTRAL_BULKHEAD_PALETTE.copy(shipId = safeShipId, trimStyleId = safeTrimId)
    }

    val shipTriad = resolveShipStockTriad(safeShipId, customFrameAccentHex)
    val skinTriad = resolveEquippedSkinTriad(safeTrimId)

    val shipPrimary = Color(shipTriad.primaryArmorHex)
    val shipBevel = Color(shipTriad.secondaryBevelHex)
    val shipRim = Color(shipTriad.subtleEdgeRimHex)

    val fallbackPrimary =
      if (skinTriad != null) blendColors(shipPrimary, Color(skinTriad.primaryArmorHex), weightB = 0.62f)
      else shipPrimary
    val fallbackSecondary =
      if (skinTriad != null) blendColors(shipBevel, Color(skinTriad.secondaryBevelHex), weightB = 0.78f)
      else shipBevel
    val fallbackRim =
      if (skinTriad != null) blendColors(shipRim, Color(skinTriad.subtleEdgeRimHex), weightB = 0.74f)
      else shipRim

    val skinBitmap = runCatching { RiftSpriteBaker.getAuthoredShipLayer1BaseBitmap(safeShipId, safeTrimId) }.getOrNull()
    val coreSocket = runCatching { RiftSpriteBaker.getAuthoredShipCoreSocket(safeShipId) }.getOrNull()
    val bitmapId = if (skinBitmap != null && !skinBitmap.isRecycled) System.identityHashCode(skinBitmap) else 0
    val cacheKey = "$safeShipId|$safeTrimId|$customFrameAccentHex|$bitmapId"
    val extracted =
      extractedSkinPairCache[cacheKey]
        ?: extractDominantTwoToneSkinColors(
          bitmap = skinBitmap,
          fallbackPrimaryColor = fallbackPrimary,
          fallbackSecondaryColor = fallbackSecondary,
          coreSocket = coreSocket,
        ).also { extractedSkinPairCache[cacheKey] = it }

    val (primaryClamped, clampedSat, clampedVal) =
      HubDynamicHudAccentPolicy.clampLowGlareCalmColor(extracted.dominantPrimaryColor)
    val (bevelClamped, _, _) =
      HubDynamicHudAccentPolicy.clampLowGlareCalmColor(extracted.dominantSecondaryColor)
    val rawEdgeRim =
      if (extracted.extractedFromBitmap) {
        val midHueBridge = blendColors(primaryClamped, bevelClamped, weightB = 0.50f)
        val cand = Color(HubDynamicHudAccentPolicy.rotateColorHueHex(midHueBridge, +34f))
        if (cand == primaryClamped || cand == bevelClamped) fallbackRim else cand
      } else {
        fallbackRim
      }
    var (edgeRimClamped, _, _) = HubDynamicHudAccentPolicy.clampLowGlareCalmColor(rawEdgeRim)
    if (edgeRimClamped == primaryClamped || edgeRimClamped == bevelClamped) {
      edgeRimClamped =
        HubDynamicHudAccentPolicy.clampLowGlareCalmColor(
          Color(HubDynamicHudAccentPolicy.rotateColorHueHex(bevelClamped, +48f)),
        ).first
    }

    return HubBulkheadMultiTonePalette(
      isDynamicActive = true,
      shipId = safeShipId,
      trimStyleId = safeTrimId,
      primaryArmorHighlight = primaryClamped,
      secondaryBevelAccent = bevelClamped,
      subtleEdgeRim = edgeRimClamped,
      rimTintAlpha = CALM_FRAME_RIM_ALPHA,
      clampedSaturation = clampedSat,
      clampedValue = clampedVal,
      tintsTextColors = false,
      dominantPrimaryColor = primaryClamped,
      dominantSecondaryColor = bevelClamped,
      dominantHueSeparationDeg = extracted.hueSeparationDeg,
    )
  }

  @Synchronized
  internal fun cachedPairCountForTests(): Int = extractedSkinPairCache.size

  @Synchronized
  internal fun clearForTests() {
    extractedSkinPairCache.clear()
  }
}

internal object HubRiftCoreFluxResolver {
  internal const val CALM_FLUX_TUBE_GLOW_ALPHA = 0.25f

  internal val NEUTRAL_FLUX_PALETTE: HubRiftCoreFluxPalette =
    HubRiftCoreFluxPalette(
      isDynamicActive = false,
      shipId = 0,
      harnessedRift = HubHarnessedRiftType.PHASE_RIFT,
      fluxTubePrimaryColor = Color.Transparent,
      fluxTubeSecondaryColor = Color.Transparent,
      fluxTubeGlowAlpha = 0f,
      tintsTextColors = false,
    )

  fun resolveHarnessedRiftForShip(shipId: Int): HubHarnessedRiftType =
    when (shipId) {
      1 -> HubHarnessedRiftType.PHASE_RIFT // Pulsar -> Phase Rift
      4 -> HubHarnessedRiftType.GRAVITY_RIFT // Quasar -> Gravity Rift
      5 -> HubHarnessedRiftType.REPULSOR_RIFT // Orion -> Repulsor Rift
      6 -> HubHarnessedRiftType.VOID_RIFT // Umbra -> Void Rift
      7 -> HubHarnessedRiftType.CHRONO_RIFT // Solaris -> Chrono Rift
      8 -> HubHarnessedRiftType.KINETIC_RIFT // Manta -> Kinetic Rift
      9 -> HubHarnessedRiftType.STASIS_RIFT // Eclipse -> Stasis Rift
      10 -> HubHarnessedRiftType.UNSTABLE_RIFT // Rift Frame -> Unstable Rift
      else -> HubHarnessedRiftType.PHASE_RIFT
    }

  fun resolveRiftCoreFluxPalette(
    shipId: Int,
    dynamicEnabled: Boolean,
  ): HubRiftCoreFluxPalette {
    val safeShipId = shipId.coerceIn(1, 10)
    val harnessedRift = resolveHarnessedRiftForShip(safeShipId)
    if (!dynamicEnabled) {
      return NEUTRAL_FLUX_PALETTE.copy(shipId = safeShipId, harnessedRift = harnessedRift)
    }
    val (fluxPrimaryClamped, _, _) = HubDynamicHudAccentPolicy.clampLowGlareCalmColor(Color(harnessedRift.primaryFluxHex))
    val (fluxSecondaryClamped, _, _) = HubDynamicHudAccentPolicy.clampLowGlareCalmColor(Color(harnessedRift.secondaryFluxHex))
    return HubRiftCoreFluxPalette(
      isDynamicActive = true,
      shipId = safeShipId,
      harnessedRift = harnessedRift,
      fluxTubePrimaryColor = fluxPrimaryClamped,
      fluxTubeSecondaryColor = fluxSecondaryClamped,
      fluxTubeGlowAlpha = CALM_FLUX_TUBE_GLOW_ALPHA,
      tintsTextColors = false,
    )
  }
}

internal object HubDynamicHudAccentPolicy {
  private const val PREFS_NAME = "rift_ui_layout_prefs"
  private const val KEY_DYNAMIC_HUD_ACCENTS_ENABLED = "dynamic_hud_accents_enabled"
  private const val MAX_CALM_SATURATION = 0.66f
  private const val MIN_CALM_VALUE = 0.48f
  private const val MAX_CALM_VALUE = 0.78f

  // Segmented concentric flux tube arc layout around the Overwatch ring preserving dark metallic bulkhead seams
  val FLUX_TUBE_ARC_STARTS_DEG: FloatArray = floatArrayOf(-148f, -56f, 32f, 112f)
  val FLUX_TUBE_ARC_SWEEPS_DEG: FloatArray = floatArrayOf(62f, 72f, 54f, 72f)

  val NEUTRAL_PRIMARY: Color = Color(0xFF00F5D4)
  val NEUTRAL_SECONDARY: Color = Color(0xFF38BDF8)

  val NEUTRAL_PALETTE: HubDynamicAccentPalette =
    HubDynamicAccentPalette(
      isDynamicActive = false,
      shipId = 0,
      trimStyleId = 0,
      primaryTrim = NEUTRAL_PRIMARY,
      secondaryTrim = NEUTRAL_SECONDARY,
      bulkheadPrimaryArmorColor = HubBulkheadSkinAccentResolver.NEUTRAL_BULKHEAD_PALETTE.primaryArmorHighlight,
      bulkheadSecondaryBevelColor = HubBulkheadSkinAccentResolver.NEUTRAL_BULKHEAD_PALETTE.secondaryBevelAccent,
      bulkheadEdgeRimColor = HubBulkheadSkinAccentResolver.NEUTRAL_BULKHEAD_PALETTE.subtleEdgeRim,
      cockpitFrameTintColor = Color.Transparent,
      rimTintAlpha = 0f,
      harnessedRift = HubHarnessedRiftType.PHASE_RIFT,
      fluxTubePrimaryColor = Color.Transparent,
      fluxTubeSecondaryColor = Color.Transparent,
      fluxTubeGlowAlpha = 0f,
      bulkheadPalette = HubBulkheadSkinAccentResolver.NEUTRAL_BULKHEAD_PALETTE,
      riftCoreFluxPalette = HubRiftCoreFluxResolver.NEUTRAL_FLUX_PALETTE,
      clampedSaturation = 0f,
      clampedValue = 0f,
      tintsTextColors = false,
    )

  var dynamicHudAccentsEnabled by mutableStateOf(true)
  var paletteRevision by mutableIntStateOf(0)
  private var loadedOnceFromPrefs: Boolean = false

  fun ensureLoaded(context: Context): Boolean {
    if (!loadedOnceFromPrefs) {
      syncFromPrefs(context)
    }
    return dynamicHudAccentsEnabled
  }

  fun syncFromPrefs(context: Context): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val stored = prefs.getBoolean(KEY_DYNAMIC_HUD_ACCENTS_ENABLED, true)
    dynamicHudAccentsEnabled = stored
    loadedOnceFromPrefs = true
    return stored
  }

  fun setEnabled(enabled: Boolean, context: Context? = null) {
    dynamicHudAccentsEnabled = enabled
    loadedOnceFromPrefs = true
    context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      ?.edit()
      ?.putBoolean(KEY_DYNAMIC_HUD_ACCENTS_ENABLED, enabled)
      ?.apply()
  }

  fun resetForTests(context: Context? = null) {
    dynamicHudAccentsEnabled = true
    paletteRevision = 0
    loadedOnceFromPrefs = false
    HubBulkheadSkinAccentResolver.clearForTests()
    context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      ?.edit()
      ?.remove(KEY_DYNAMIC_HUD_ACCENTS_ENABLED)
      ?.apply()
  }

  fun notifyPaletteChanged() {
    paletteRevision++
  }

  fun resolveHarnessedRiftForShip(shipId: Int): HubHarnessedRiftType =
    HubRiftCoreFluxResolver.resolveHarnessedRiftForShip(shipId)

  fun resolveShipBaseHex(
    shipId: Int,
    customFrameAccentHex: Long = RiftCodex.customShip9Spec.accentColorHex.toLong() and 0xFFFFFFFFL,
  ): Long =
    when (shipId) {
      1 -> 0xFF38BDF8L // Pulsar
      4 -> 0xFFFFB300L // Quasar
      5 -> 0xFF00E5FFL // Orion
      6 -> 0xFFB388FFL // Umbra
      7 -> 0xFF34D399L // Solaris
      8 -> 0xFF66BB6AL // Manta
      9 -> 0xFFEC4899L // Eclipse
      10 -> customFrameAccentHex // Rift Frame
      else -> RiftCodex.getShipById(shipId).accentColorHex.toLong() and 0xFFFFFFFFL
    }

  fun resolveArmorSkinHex(trimStyleId: Int): Long? =
    when (trimStyleId.coerceIn(0, 5)) {
      0 -> null // Standard Foundry uses pure ship palette
      1 -> 0xFF00F5D4L // Obsidian Ice-Cyan
      2 -> 0xFFFACC15L // Sovereign Solar Gold
      3 -> 0xFFA855F7L // Rift Singularity Violet
      4 -> 0xFFEF4444L // Crimson Forge Anodized
      5 -> 0xFF38BDF8L // Cryo-Titanium Stealth
      else -> null
    }

  fun resolveHubAccentPalette(
    shipId: Int,
    trimStyleId: Int,
    dynamicEnabled: Boolean = dynamicHudAccentsEnabled,
    customFrameAccentHex: Long = RiftCodex.customShip9Spec.accentColorHex.toLong() and 0xFFFFFFFFL,
  ): HubDynamicAccentPalette {
    val safeShipId = shipId.coerceIn(1, 10)
    val safeTrimId = trimStyleId.coerceIn(0, 5)
    val bulkheadPalette =
      HubBulkheadSkinAccentResolver.resolveBulkheadPalette(
        shipId = safeShipId,
        trimStyleId = safeTrimId,
        dynamicEnabled = dynamicEnabled,
        customFrameAccentHex = customFrameAccentHex,
      )
    val riftCoreFluxPalette =
      HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(
        shipId = safeShipId,
        dynamicEnabled = dynamicEnabled,
      )
    if (!dynamicEnabled) {
      return NEUTRAL_PALETTE.copy(
        shipId = safeShipId,
        trimStyleId = safeTrimId,
        harnessedRift = riftCoreFluxPalette.harnessedRift,
        bulkheadPalette = bulkheadPalette,
        riftCoreFluxPalette = riftCoreFluxPalette,
      )
    }

    return HubDynamicAccentPalette(
      isDynamicActive = true,
      shipId = safeShipId,
      trimStyleId = safeTrimId,
      primaryTrim = bulkheadPalette.primaryArmorHighlight,
      secondaryTrim = bulkheadPalette.secondaryBevelAccent,
      bulkheadPrimaryArmorColor = bulkheadPalette.primaryArmorHighlight,
      bulkheadSecondaryBevelColor = bulkheadPalette.secondaryBevelAccent,
      bulkheadEdgeRimColor = bulkheadPalette.subtleEdgeRim,
      cockpitFrameTintColor = bulkheadPalette.primaryArmorHighlight.copy(alpha = bulkheadPalette.rimTintAlpha),
      rimTintAlpha = bulkheadPalette.rimTintAlpha,
      harnessedRift = riftCoreFluxPalette.harnessedRift,
      fluxTubePrimaryColor = riftCoreFluxPalette.fluxTubePrimaryColor,
      fluxTubeSecondaryColor = riftCoreFluxPalette.fluxTubeSecondaryColor,
      fluxTubeGlowAlpha = riftCoreFluxPalette.fluxTubeGlowAlpha,
      bulkheadPalette = bulkheadPalette,
      riftCoreFluxPalette = riftCoreFluxPalette,
      clampedSaturation = bulkheadPalette.clampedSaturation,
      clampedValue = bulkheadPalette.clampedValue,
      tintsTextColors = false,
    )
  }

  internal fun rotateColorHueHex(color: Color, deltaHueDeg: Float): Long {
    val r = color.red.coerceIn(0f, 1f)
    val g = color.green.coerceIn(0f, 1f)
    val b = color.blue.coerceIn(0f, 1f)
    val maxC = maxOf(r, maxOf(g, b))
    val minC = minOf(r, minOf(g, b))
    val delta = maxC - minC
    var hue =
      when {
        delta <= 1e-5f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
      }
    hue = ((hue + deltaHueDeg) % 360f + 360f) % 360f
    val sat = (if (maxC <= 1e-5f) 0.55f else delta / maxC).coerceIn(0.32f, 0.80f)
    val value = maxC.coerceIn(0.55f, 0.90f)
    val c = value * sat
    val x = c * (1f - kotlin.math.abs(((hue / 60f) % 2f) - 1f))
    val m = value - c
    val (r1, g1, b1) =
      when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
      }
    val outR = ((r1 + m) * 255f + 0.5f).toInt().coerceIn(0, 255)
    val outG = ((g1 + m) * 255f + 0.5f).toInt().coerceIn(0, 255)
    val outB = ((b1 + m) * 255f + 0.5f).toInt().coerceIn(0, 255)
    return (0xFFL shl 24) or (outR.toLong() shl 16) or (outG.toLong() shl 8) or outB.toLong()
  }

  internal fun clampLowGlareCalmColor(color: Color): Triple<Color, Float, Float> {
    val r = color.red.coerceIn(0f, 1f)
    val g = color.green.coerceIn(0f, 1f)
    val b = color.blue.coerceIn(0f, 1f)
    val maxC = maxOf(r, g, b)
    val minC = minOf(r, g, b)
    val delta = maxC - minC

    val hue =
      when {
        delta <= 1e-5f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
      }.let { if (it < 0f) it + 360f else it }

    val sat = if (maxC <= 1e-5f) 0f else delta / maxC
    val clampedSat = sat.coerceIn(0.18f, MAX_CALM_SATURATION)
    val clampedVal = maxC.coerceIn(MIN_CALM_VALUE, MAX_CALM_VALUE)

    val c = clampedVal * clampedSat
    val x = c * (1f - kotlin.math.abs(((hue / 60f) % 2f) - 1f))
    val m = clampedVal - c
    val (r1, g1, b1) =
      when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
      }
    return Triple(
      Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = 1f,
      ),
      clampedSat,
      clampedVal,
    )
  }
}

internal object HubPerimeterBayAnchors {
  // Exact pixel-measured v5 bg_hub_overwatch_cockpit_shell_3d bounds (1344x756 reference coordinates) & locked physical dead-centers
  // Lower seam at y=642px clears the ring's curved lower arc (y=595..640px) completely before the 5-bay dock begins at y=644px.
  const val SHELL_SRC_WIDTH_PX = 1344f
  const val SHELL_SRC_HEIGHT_PX = 756f
  const val SHELL_TOP_RAIL_BOTTOM_PX = 86f
  const val SHELL_RING_SLICE_TOP_PX = 86f
  const val SHELL_RING_SLICE_BOTTOM_PX = 642f
  const val SHELL_BOTTOM_RAIL_TOP_PX = 642f
  const val SHELL_BOTTOM_DOCK_START_Y_PX = 642f
  const val SHELL_LEFT_PILLAR_WIDTH_PX = 192f
  const val SHELL_TOP_LEFT_BLOCK_END_PX = 452f
  const val SHELL_TOP_CENTER_BLOCK_START_PX = 492f
  const val SHELL_TOP_CENTER_BLOCK_END_PX = 850f
  const val SHELL_TOP_RIGHT_BLOCK_START_PX = 892f
  const val SHELL_RING_SLICE_START_X_PX = 764f
  const val SHELL_RING_SLICE_WIDTH_PX = 580f
  const val SHELL_RING_SLICE_HEIGHT_PX = 556f
  const val SHELL_RING_CLEAN_OUTER_RADIUS_PX = 286.5f
  const val SHELL_RING_APERTURE_DIAMETER_PX = 485f
  const val SHELL_RING_APERTURE_CENTER_X_PX = 1055f
  const val SHELL_RING_APERTURE_CENTER_Y_PX = 353.5f
  const val SHELL_CORNER_RIFT_CENTER_X_PX = 1241f
  const val SHELL_CORNER_RIFT_CENTER_Y_PX = 126f
  const val SHELL_CORNER_RIFT_RADIUS_PX = 31.5f
  const val SHELL_CORNER_RIFT_FEATHER_PX = 2.5f
  const val SHELL_TOP_LEFT_HELM_ICON_LEFT_PX = 18f
  const val SHELL_TOP_LEFT_HELM_ICON_RIGHT_PX = 140f
  const val SHELL_TOP_LEFT_HELM_ICON_TOP_PX = 22f
  const val SHELL_TOP_LEFT_HELM_ICON_BOTTOM_PX = 138f
  const val SHELL_TOP_LEFT_HELM_ICON_CENTER_X_PX = 79f
  const val SHELL_TOP_LEFT_HELM_ICON_CENTER_Y_PX = 80f
  const val SHELL_TOP_LEFT_HELM_ICON_DIAMETER_PX = 122f
  const val SHELL_TOP_LEFT_LETTERBOX_CENTER_X_PX = 285f
  const val SHELL_TOP_LEFT_LETTERBOX_WIDTH_PX = 250f
  const val SHELL_TOP_CENTER_LETTERBOX_WIDTH_PX = 282f
  const val SHELL_TOP_RIGHT_LETTERBOX_WIDTH_PX = 251f
  const val SHELL_TOP_LETTERBOX_MID_Y_PX = 43.092f

  const val TOP_LEFT_START_X_FRAC = 165f / 1344f
  const val TOP_LEFT_WIDTH_FRAC = 250f / 1344f
  const val TOP_LEFT_MID_X_FRAC = 0.212f
  const val TOP_CENTER_START_X_FRAC = 531f / 1344f
  const val TOP_CENTER_WIDTH_FRAC = 282f / 1344f
  const val TOP_CENTER_MID_X_FRAC = 0.500f
  const val TOP_RIGHT_START_X_FRAC = 928f / 1344f
  const val TOP_RIGHT_WIDTH_FRAC = 251f / 1344f
  const val TOP_RIGHT_MID_X_FRAC = 0.788f
  const val TOP_SIDE_MID_Y_FRAC = 0.057f
  const val TOP_CENTER_MID_Y_FRAC = 0.057f

  // Exact pixel-measured v4 integrated right-side Overwatch circular ring aperture (1344x756)
  // Inner transparent circle: x = 812..1298 (487px), y = 112..595 (484px), center = (1055, 353.5), outer left rim = 766px, lower gold arc ends at y = 640px
  const val INTEGRATED_OVERWATCH_CENTER_X_FRAC = 1055f / 1344f
  const val INTEGRATED_OVERWATCH_CENTER_Y_FRAC = 353.5f / 756f
  const val INTEGRATED_OVERWATCH_INNER_WIDTH_FRAC = 487f / 1344f
  const val INTEGRATED_OVERWATCH_INNER_HEIGHT_FRAC = 484f / 756f
  const val INTEGRATED_OVERWATCH_OUTER_LEFT_FRAC = 764f / 1344f

  // Exact locked dead-centers for the 5 bottom dock bays: (156, 404, 672, 940, 1188) at y=690 on 1344x756
  val BOTTOM_BAY_MID_X_FRACS = floatArrayOf(0.116f, 0.301f, 0.500f, 0.699f, 0.884f)
  const val BOTTOM_BAY_WIDTH_FRAC = 0.172f
  const val BOTTOM_BAY_PITCH_FRAC = 0.1914f
  const val BOTTOM_BAY_DIVIDER_FRAC = 0.0150f
  const val BOTTOM_BAY_SIDE_ORIGIN_FRAC = 0.0215f
  const val BOTTOM_BAY_MID_Y_FRAC = 0.913f
}

@Composable
private fun HubBottomDockSteppedDivider(
  index: Int,
  suppressSeamVisual: Boolean = false,
  dividerWidthDp: Dp = 5.dp,
  modifier: Modifier = Modifier,
) {
  // Subtle concave top-edge scoop + slim recessed vertical seam keeping the 5-bay dock ONE unified continuous cockpit bar
  Box(
    modifier =
      modifier
        .width(dividerWidthDp)
        .fillMaxHeight()
        .drawWithCache {
          val w = size.width
          val h = size.height
          val scoopDepth = 7.5.dp.toPx().coerceAtMost(h * 0.16f)
          val scoopPath =
            Path().apply {
              moveTo(0f, 0f)
              lineTo(w * 0.25f, scoopDepth)
              lineTo(w * 0.75f, scoopDepth)
              lineTo(w, 0f)
            }
          val rimStroke = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
          val seamStrokePx = 1.05.dp.toPx()
          onDrawBehind {
            if (suppressSeamVisual || w <= 1f || h <= 6f) return@onDrawBehind
            drawPath(path = scoopPath, color = Color(0xFF64748B), style = rimStroke)
            drawLine(
              color = Color(0xAA020611),
              start = Offset(w * 0.5f, scoopDepth + 1.5f),
              end = Offset(w * 0.5f, h - 3.dp.toPx()),
              strokeWidth = seamStrokePx,
            )
            drawLine(
              color = Color(0x3694A3B8),
              start = Offset(w * 0.5f + seamStrokePx, scoopDepth + 2.5f),
              end = Offset(w * 0.5f + seamStrokePx, h - 4.dp.toPx()),
              strokeWidth = 0.7.dp.toPx(),
            )
          }
        }
        .testTag("hub_bottom_dock_divider_$index"),
  )
}

@Composable
private fun HubBottomDockButton(
  modifier: Modifier = Modifier,
  isTabletDeck: Boolean,
  title: String,
  subtitle: String,
  accent: Color,
  showSubtitleResonanceIcon: Boolean = false,
  secondaryRatioText: String? = null,
  unreadBadgeCount: Int = 0,
  testTag: String,
  onClick: () -> Unit,
) {
  val hudShadow = remember { Shadow(color = Color(0xE6020611), offset = Offset(0f, 1f), blurRadius = 5f) }
  val unreadPillShape = remember { RoundedCornerShape(999.dp) }

  // Clean transparent >= 48dp touch target centered inside measured inner bay bounds (zero ripple snow flash, outer glow halos, or legacy fills)
  val dockBayInteraction = remember { MutableInteractionSource() }
  BoxWithConstraints(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .heightIn(min = 52.dp)
        .clickable(interactionSource = dockBayInteraction, indication = null) { onClick() }
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    val innerSideBevelDp = (maxWidth * 0.072f).coerceIn(9.dp, 16.dp)
    val innerVerticalBevelDp = (maxHeight * 0.09f).coerceIn(4.dp, 8.dp)
    val innerWidthDp = (maxWidth - innerSideBevelDp * 2).coerceAtLeast(48.dp)
    val innerHeightDp = (maxHeight - innerVerticalBevelDp * 2).coerceAtLeast(32.dp)

    val dockFontScale = LocalDensity.current.fontScale.coerceAtLeast(1.0f)
    val subtitleIconReserveDp =
      (if (showSubtitleResonanceIcon) 16f else 0f) + (if (secondaryRatioText != null) 8f else 0f)
    val subtitleMeasureText =
      if (secondaryRatioText != null) "$subtitle • $secondaryRatioText" else subtitle
    val unreadTitleReserveDp = if (unreadBadgeCount > 0) 50f else 0f
    val titleMaxSp =
      if (unreadBadgeCount > 0) {
        if (isTabletDeck) 12.0f else 11.2f
      } else {
        if (isTabletDeck) 15.0f else 14.2f
      }
    val titleFontSizeSp =
      computeAutoFitMonospaceSp(
        text = title,
        availableWidthDp = ((innerWidthDp.value - unreadTitleReserveDp) / dockFontScale).coerceAtLeast(36f),
        maxByHeightSp = innerHeightDp.value * 0.34f,
        minSp = 9.0f,
        maxSp = titleMaxSp,
        letterSpacingSp = 0.22f,
        glyphWidthRatio = 0.66f,
      ).sp
    val subtitleFontSizeSp =
      computeAutoFitMonospaceSp(
        text = subtitleMeasureText,
        availableWidthDp = ((innerWidthDp.value - subtitleIconReserveDp) / dockFontScale).coerceAtLeast(36f),
        maxByHeightSp = innerHeightDp.value * 0.27f,
        minSp = 8.4f,
        maxSp = if (isTabletDeck) 12.6f else 11.8f,
        letterSpacingSp = 0.14f,
        glyphWidthRatio = 0.66f,
      ).sp

    Box(
      modifier =
        Modifier.fillMaxSize()
          .padding(
            start = innerSideBevelDp,
            end = innerSideBevelDp,
            top = innerVerticalBevelDp,
            bottom = innerVerticalBevelDp,
          )
          .testTag("${testTag}_inner_bay"),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .testTag("${testTag}_content_stack"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = title,
          color = Color.White,
          fontSize = titleFontSizeSp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 0.25.sp,
          textAlign = TextAlign.Center,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          modifier = Modifier.testTag("${testTag}_title"),
        )
        Spacer(modifier = Modifier.height(2.5.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        ) {
          if (showSubtitleResonanceIcon) {
            ResonanceCrestIcon(sizeDp = 12.dp)
          }
          Text(
            text = subtitle,
            color = accent,
            fontSize = subtitleFontSizeSp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            modifier = Modifier.testTag("${testTag}_subtitle"),
          )
          if (secondaryRatioText != null) {
            Text(
              text = "•",
              color = Color(0x8894A3B8),
              fontSize = subtitleFontSizeSp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            Text(
              text = secondaryRatioText,
              color = Color(0xFFE0F2FE),
              fontSize = subtitleFontSizeSp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              modifier = Modifier.testTag("hub_dock_account_combat_ratio_text"),
            )
          }
        }
      }
    }

    if (unreadBadgeCount > 0) {
      // Inset cleanly inside the upper-right dark glass interior well off the gold bevel seam
      Box(
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(
              top = 8.dp,
              end = 16.dp,
            )
            .clip(unreadPillShape)
            .background(Color(0xFFFB7185))
            .border(1.dp, Color(0xFF020611), unreadPillShape)
            .padding(horizontal = 5.5.dp, vertical = 1.dp)
            .testTag("hub_comms_unread_pill"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (unreadBadgeCount > 99) "99+" else unreadBadgeCount.toString(),
          color = Color(0xFF02040A),
          fontSize = if (isTabletDeck) 10.8.sp else 10.2.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          textAlign = TextAlign.Center,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }
  }
}

@Composable
@Suppress("UNUSED_PARAMETER")
private fun HubFiveButtonBottomDock(
  isTabletDeck: Boolean,
  stageHeightDp: Dp = if (isTabletDeck) 600.dp else 540.dp,
  useMinimalFallback: Boolean,
  resonanceSubtitle: String,
  accountCombatRatioText: String,
  resonanceHighlighted: Boolean,
  hangarSubtitle: String,
  hangarHighlighted: Boolean,
  squadronSubtitle: String,
  squadronHighlighted: Boolean,
  squadronOnline: Boolean,
  syndicateSubtitle: String,
  syndicateHighlighted: Boolean,
  commsSubtitle: String,
  unreadCommsCount: Int,
  commsHighlighted: Boolean,
  onOpenResonance: () -> Unit,
  onOpenHangar: () -> Unit,
  onOpenSquadron: () -> Unit,
  onOpenSyndicates: () -> Unit,
  onOpenComms: () -> Unit,
) {
  val safeStageH = stageHeightDp.coerceAtLeast(360.dp)
  val dockHeightDp =
    if (!useMinimalFallback) {
      (safeStageH * 0.148f).coerceIn(76.dp, 94.dp)
    } else {
      68.dp
    }

  BoxWithConstraints(
    modifier =
      Modifier.fillMaxWidth()
        .height(dockHeightDp)
        .testTag("hub_bottom_utility_dock"),
  ) {
    if (useMinimalFallback) {
      // Calm flush minimal fallback backing (zero double-seam bulkhead strip above the 5 bottom buttons)
      Box(
        modifier =
          Modifier.matchParentSize()
            .drawWithCache {
              val w = size.width
              val h = size.height
              onDrawBehind {
                if (w <= 8f || h <= 8f) return@onDrawBehind
                drawRect(color = Color(0xD80A111D))
              }
            }
            .testTag("hub_bottom_dock_fallback_backing"),
      )
    }

    // Mathematically locks all 5 bottom dock buttons to their exact 1344x756 physical dead-centers:
    // X = (0.116, 0.301, 0.500, 0.699, 0.884), Y = 0.913 relative to full Hub root bounds
    val bayWidthDp = (maxWidth * HubPerimeterBayAnchors.BOTTOM_BAY_WIDTH_FRAC).coerceAtLeast(64.dp)
    val bayHeightDp =
      if (!useMinimalFallback) {
        (safeStageH * 0.106f).coerceIn(56.dp, 64.dp)
      } else {
        (dockHeightDp - 8.dp).coerceAtLeast(56.dp)
      }
    val dockTopInRootDp = safeStageH - dockHeightDp
    val targetCenterYInRootDp = safeStageH * HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC
    val localCenterYDp =
      if (!useMinimalFallback) {
        targetCenterYInRootDp - dockTopInRootDp
      } else {
        dockHeightDp * 0.5f
      }
    val bayTopYDp =
      (localCenterYDp - bayHeightDp * 0.5f)
        .coerceIn(2.dp, (dockHeightDp - bayHeightDp - 2.dp).coerceAtLeast(2.dp))
    val dividerWidthDp = if (!useMinimalFallback) 10.dp else 6.dp
    val bayCenters = HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS

    fun bayLeftDp(index: Int): Dp =
      (maxWidth * bayCenters[index] - bayWidthDp * 0.5f)
        .coerceIn(4.dp, (maxWidth - bayWidthDp - 4.dp).coerceAtLeast(4.dp))

    for (divIdx in 0..3) {
      val divMidFrac = (bayCenters[divIdx] + bayCenters[divIdx + 1]) * 0.5f
      val divLeftDp = (maxWidth * divMidFrac - dividerWidthDp * 0.5f).coerceIn(0.dp, (maxWidth - dividerWidthDp).coerceAtLeast(0.dp))
      HubBottomDockSteppedDivider(
        index = divIdx,
        suppressSeamVisual = !useMinimalFallback,
        dividerWidthDp = dividerWidthDp,
        modifier =
          Modifier.offset(x = divLeftDp, y = bayTopYDp)
            .height(bayHeightDp),
      )
    }

    HubBottomDockButton(
      modifier =
        Modifier.offset(x = bayLeftDp(0), y = bayTopYDp)
          .width(bayWidthDp)
          .height(bayHeightDp),
      isTabletDeck = isTabletDeck,
      title = "RESONANCE",
      subtitle = resonanceSubtitle,
      accent = Color(0xFFFFD700),
      showSubtitleResonanceIcon = true,
      secondaryRatioText = accountCombatRatioText,
      testTag = "nexus_node_resonance",
      onClick = onOpenResonance,
    )
    HubBottomDockButton(
      modifier =
        Modifier.offset(x = bayLeftDp(1), y = bayTopYDp)
          .width(bayWidthDp)
          .height(bayHeightDp),
      isTabletDeck = isTabletDeck,
      title = "HANGAR",
      subtitle = hangarSubtitle,
      accent = Color(0xFF00F5D4),
      testTag = "nexus_node_hangar_deck",
      onClick = onOpenHangar,
    )
    HubBottomDockButton(
      modifier =
        Modifier.offset(x = bayLeftDp(2), y = bayTopYDp)
          .width(bayWidthDp)
          .height(bayHeightDp),
      isTabletDeck = isTabletDeck,
      title = "SQUADRON",
      subtitle = squadronSubtitle,
      accent = Color(0xFF38BDF8),
      testTag = "nexus_top_wing",
      onClick = onOpenSquadron,
    )
    HubBottomDockButton(
      modifier =
        Modifier.offset(x = bayLeftDp(3), y = bayTopYDp)
          .width(bayWidthDp)
          .height(bayHeightDp),
      isTabletDeck = isTabletDeck,
      title = "SYNDICATES",
      subtitle = syndicateSubtitle,
      accent = Color(0xFFFACC15),
      testTag = "nexus_top_syn",
      onClick = onOpenSyndicates,
    )
    HubBottomDockButton(
      modifier =
        Modifier.offset(x = bayLeftDp(4), y = bayTopYDp)
          .width(bayWidthDp)
          .height(bayHeightDp),
      isTabletDeck = isTabletDeck,
      title = "SUBSPACE COMMS",
      subtitle = commsSubtitle,
      accent = if (unreadCommsCount > 0) Color(0xFFFB7185) else Color(0xFF00F5D4),
      unreadBadgeCount = unreadCommsCount,
      testTag = "nexus_node_subspace_comms",
      onClick = onOpenComms,
    )
  }
}

@Composable
internal fun HubDigitizedReturnBar(
  heightDp: Dp,
  @Suppress("UNUSED_PARAMETER") isRightSide: Boolean,
  @Suppress("UNUSED_PARAMETER") isTabletDeck: Boolean,
  sectionTitle: String,
  accent: Color,
  trailingLabel: String? = null,
  trailingTag: String? = null,
  onTrailingClick: (() -> Unit)? = null,
  @Suppress("UNUSED_PARAMETER") onBackToHub: (() -> Unit)? = null,
) {
  val hudShadow = remember { Shadow(color = Color(0xE6020611), offset = Offset(0f, 1f), blurRadius = 6f) }
  val railShape = remember { RoundedCornerShape(8.dp) }
  val railBgBrush =
    remember {
      Brush.verticalGradient(listOf(Color(0xF00B172B), Color(0xEC060E1C)))
    }
  val hasInteractiveAction = trailingLabel != null && onTrailingClick != null
  val resolvedHeightDp = if (hasInteractiveAction) heightDp.coerceAtLeast(48.dp) else heightDp
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .height(resolvedHeightDp)
        .clip(railShape)
        .background(railBgBrush, railShape)
        .border(1.dp, accent.copy(alpha = 0.52f), railShape)
        .padding(horizontal = 6.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    val cleanSectionTitle =
      remember(sectionTitle, trailingLabel != null) {
        if (trailingLabel != null && sectionTitle.startsWith("RIFT FRAME •")) {
          "RIFT FRAME"
        } else {
          sectionTitle
        }
      }
    val titleFontSize =
      when {
        cleanSectionTitle.length > 15 -> 9.6.sp
        cleanSectionTitle.length > 11 -> 10.4.sp
        else -> 11.0.sp
      }

    Text(
      text = cleanSectionTitle,
      color = Color(0xFFF8FAFC),
      fontSize = titleFontSize,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
    )

    if (trailingLabel != null && onTrailingClick != null) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .fillMaxHeight()
            .cockpitReticleSurface(
              accent = Color(0xFFFACC15),
              isSelected = true,
              drawCornerTicks = false,
              featherAlpha = 0.25f,
            )
            .clickable { onTrailingClick() }
            .padding(horizontal = 8.dp)
            .let { mod -> if (trailingTag != null) mod.testTag(trailingTag) else mod },
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = trailingLabel,
          color = Color(0xFFFACC15),
          fontSize = 9.4.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }
  }
}

/**
 * Renders the centered top-of-ring 3-line OVERWATCH crown above the full-height circular Overwatch
 * aperture (opening OVERWATCH_INSPECT_BAY on tap with zero flanking chevrons or top-right badges).
 */
@Composable
private fun BoxScope.OverwatchOpenSpaceCornerOverlays(
  openCornerAnchorDp: Dp,
  @Suppress("UNUSED_PARAMETER") openCornerMaxWidthDp: Dp,
  topLeftCornerMaxWidthDp: Dp = openCornerMaxWidthDp,
  overwatchRadiusDp: Dp = 180.dp,
  stageHeightDp: Dp = 540.dp,
  @Suppress("UNUSED_PARAMETER") isTabletDeck: Boolean,
  @Suppress("UNUSED_PARAMETER") isFocused: Boolean,
  @Suppress("UNUSED_PARAMETER") overwatchInstances: List<OverwatchRiftInstance>,
  activeInstance: OverwatchRiftInstance,
  @Suppress("UNUSED_PARAMETER") favoriteOverwatchKey: String = "",
  overwatchZoom: Float,
  liveRemainingSec: Int,
  liveAvgResonance: Int,
  activeShipTitle: String,
  @Suppress("UNUSED_PARAMETER") activeShipState: String,
  sideBayMode: RiftHubSideBayMode,
  overwatchPrompt: OverwatchCircularPrompt,
  isActiveRiftsConduitOpen: Boolean = false,
  isSelectedConduitMissionCompleted: Boolean = false,
  activeCustomSlot: CustomShipLoadoutSlot = CustomShipLoadoutSlot(),
  chargedShipId: Int,
  hangarChargeTargetShipId: Int = 1,
  @Suppress("UNUSED_PARAMETER") renameDraft: String,
  density: androidx.compose.ui.unit.Density,
  @Suppress("UNUSED_PARAMETER") onSelectOverwatchKey: (String) -> Unit,
  @Suppress("UNUSED_PARAMETER") onToggleFavoriteOverwatchKey: (String) -> Unit = {},
  onResetOverwatchCamera: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onQuickZoneIntoOverwatch: (OverwatchRiftInstance) -> Unit,
  onReturnToHub: () -> Unit = {},
  onReturnToActiveRifts: () -> Unit = {},
  onLaunchConduitMission: () -> Unit = {},
  onReturnToHangar: () -> Unit = {},
  onResetToRiftFrameDrydock: () -> Unit = {},
  onBottomScoopInstallWeapon: (OverwatchCircularPrompt.WeaponInspect) -> Unit = {},
  onBottomScoopDone: () -> Unit = {},
  onChargeHangarShip: (Int) -> Unit = {},
  onOpenActiveRiftsFromHangar: () -> Unit = {},
  @Suppress("UNUSED_PARAMETER") onToggleOverwatchInspectBay: () -> Unit = {},
  @Suppress("UNUSED_PARAMETER") onToggleAllModesBay: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onBottomLeftBackOrCancel: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onBottomRightConfirmOrCharge: () -> Unit,
) {
  val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 7f) }
  val topScoopOffsetY = -(overwatchRadiusDp * 0.917f + 19.dp).coerceAtMost(stageHeightDp * 0.5f - 25.dp)
  val bottomScoopOffsetY = (overwatchRadiusDp * 0.910f + 15.dp).coerceAtMost(stageHeightDp * 0.5f - 25.dp)

  if (sideBayMode != RiftHubSideBayMode.HUB_MAIN) {
    val isConduitTrackScoop =
      sideBayMode == RiftHubSideBayMode.GAME_MODES_BAY && isActiveRiftsConduitOpen
    val isRiftFrameSubPrompt =
      sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY &&
        overwatchPrompt != OverwatchCircularPrompt.None &&
        overwatchPrompt != OverwatchCircularPrompt.RiftFrameDrydock
    val isHangarSubPrompt =
      sideBayMode == RiftHubSideBayMode.HANGAR_BAY &&
        (overwatchPrompt is OverwatchCircularPrompt.WeaponInspect ||
          overwatchPrompt is OverwatchCircularPrompt.WeaponCompare ||
          overwatchPrompt is OverwatchCircularPrompt.ShipCompare ||
          overwatchPrompt is OverwatchCircularPrompt.CompareWorkbench ||
          overwatchPrompt is OverwatchCircularPrompt.SingleStatCompare)
    val windowTitle =
      when {
        isConduitTrackScoop -> "THE CONDUIT"
        isRiftFrameSubPrompt ->
          when (overwatchPrompt) {
            is OverwatchCircularPrompt.WeaponInspect -> "WEAPON INTEL"
            is OverwatchCircularPrompt.WeaponCompare -> "WEAPON COMPARE"
            is OverwatchCircularPrompt.CompareWorkbench -> "COMPARE"
            is OverwatchCircularPrompt.SliderWorkbench -> "STAT DIAL"
            else -> "RIFT FRAME"
          }
        isHangarSubPrompt ->
          when (overwatchPrompt) {
            is OverwatchCircularPrompt.WeaponInspect -> "WEAPON INTEL"
            is OverwatchCircularPrompt.WeaponCompare -> "WEAPON COMPARE"
            is OverwatchCircularPrompt.ShipCompare -> "HULL COMPARE"
            is OverwatchCircularPrompt.CompareWorkbench -> "COMPARE"
            is OverwatchCircularPrompt.SingleStatCompare -> "STAT COMPARE"
            else -> "HANGAR DECK"
          }
        else ->
          when (sideBayMode) {
            RiftHubSideBayMode.HANGAR_BAY -> "HANGAR DECK"
            RiftHubSideBayMode.RIFT_FRAME_BAY -> "RIFT FRAME"
            RiftHubSideBayMode.CONDUIT_BAY -> "RESONANCE"
            RiftHubSideBayMode.SHARD_STORE_BAY -> "SHARD STORE"
            RiftHubSideBayMode.DOSSIER_BAY -> "PILOT DOSSIER"
            RiftHubSideBayMode.SYNDICATE_BAY -> "SYNDICATES"
            RiftHubSideBayMode.SQUADRON_BAY -> "SQUADRON"
            RiftHubSideBayMode.GAME_MODES_BAY -> "ACTIVE RIFTS"
            RiftHubSideBayMode.HELM_CODEX_BAY -> "HELM SYSTEMS"
            RiftHubSideBayMode.OVERWATCH_INSPECT_BAY -> "LIVE SECTOR"
            RiftHubSideBayMode.HUB_MAIN -> "RIFT HUB"
          }
      }
    val topScoopKicker =
      when {
        isConduitTrackScoop -> "< ACTIVE RIFTS"
        isRiftFrameSubPrompt -> "< RIFT FRAME"
        isHangarSubPrompt -> "< HANGAR"
        sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY -> "< HANGAR"
        else -> "< RIFT HUB"
      }
    val showTopHangarActiveRifts =
      sideBayMode == RiftHubSideBayMode.HANGAR_BAY && !isHangarSubPrompt && (chargedShipId in 1..10 || activeShipTitle.isNotBlank())
    val topChargedHullLabel = activeShipTitle.trim().ifBlank { "PULSAR" }.uppercase(Locale.US)

    if (showTopHangarActiveRifts) {
      Box(
        modifier =
          Modifier.align(Alignment.TopStart)
            .padding(start = openCornerAnchorDp, top = 4.dp)
            .zIndex(3f)
            .widthIn(min = 104.dp, max = topLeftCornerMaxWidthDp.coerceAtMost(142.dp))
            .minimumInteractiveComponentSize()
            .sizeIn(minWidth = 104.dp, minHeight = 48.dp)
            .cockpitReticleSurface(
              accent = Color(0xFF00F5D4),
              isSelected = true,
              drawCornerTicks = true,
              featherAlpha = 0.56f,
            )
            .clickable { onOpenActiveRiftsFromHangar() }
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .testTag("hangar_top_active_rifts_btn"),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            FluxToroidIcon(sizeDp = 8.dp)
            Text(
              text = topChargedHullLabel,
              color = Color(0xFFCBD5E1),
              fontSize = 8.2.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              letterSpacing = 0.6.sp,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          }
          Text(
            text = "ACTIVE RIFTS >",
            color = Color(0xFF00F5D4),
            fontSize = 10.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.7.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      }
    }

    Box(
      modifier =
        Modifier.align(Alignment.Center)
          .offset(y = topScoopOffsetY)
          .zIndex(3f)
          .minimumInteractiveComponentSize()
          .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
          .drawBehind {
            val w = size.width
            val h = size.height
            if (w <= 8f || h <= 8f) return@drawBehind
            val sx = if (w >= h) 1f else (w / h).coerceIn(0.4f, 1f)
            val sy = if (w >= h) (h / w).coerceIn(0.4f, 1f) else 1f
            val baseR = maxOf(w, h) * 0.66f
            scale(scaleX = sx, scaleY = sy, pivot = center) {
              drawCircle(
                brush =
                  Brush.radialGradient(
                    colorStops =
                      arrayOf(
                        0.00f to Color(0xCC020816),
                        0.58f to Color(0x6C041022),
                        1.00f to Color.Transparent,
                      ),
                    center = center,
                    radius = baseR,
                  ),
                radius = baseR,
                center = center,
              )
            }
          }
          .clickable {
            when {
              isConduitTrackScoop -> onReturnToActiveRifts()
              isRiftFrameSubPrompt -> onResetToRiftFrameDrydock()
              isHangarSubPrompt -> onBottomScoopDone()
              sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY -> onReturnToHangar()
              else -> onReturnToHub()
            }
          }
          .padding(horizontal = 14.dp, vertical = 2.dp)
          .testTag("nexus_scoop_window_identifier"),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Text(
          text = topScoopKicker,
          color = Color(0xFF38BDF8),
          fontSize = 9.2.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 1.1.sp,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = windowTitle,
          color = Color.White,
          fontSize = 12.2.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 0.8.sp,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }

    if (sideBayMode == RiftHubSideBayMode.HANGAR_BAY || sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY) {
      val installableWeaponPrompt =
        if (sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY &&
          overwatchPrompt is OverwatchCircularPrompt.WeaponInspect &&
          overwatchPrompt.allowInstall
        ) {
          overwatchPrompt
        } else {
          null
        }
      val showBottomScoopDone =
        installableWeaponPrompt == null &&
          (overwatchPrompt is OverwatchCircularPrompt.SingleStatCompare ||
            overwatchPrompt is OverwatchCircularPrompt.ShipCompare ||
            overwatchPrompt is OverwatchCircularPrompt.CompareWorkbench ||
            overwatchPrompt is OverwatchCircularPrompt.SliderWorkbench ||
            overwatchPrompt is OverwatchCircularPrompt.WeaponCompare ||
            overwatchPrompt is OverwatchCircularPrompt.WeaponInspect)
      if (installableWeaponPrompt != null) {
        val isAlreadyInstalled =
          if (installableWeaponPrompt.isPrimary) {
            activeCustomSlot.primaryArchetype.equals(installableWeaponPrompt.weaponId, ignoreCase = true)
          } else {
            activeCustomSlot.secondaryType.equals(installableWeaponPrompt.weaponId, ignoreCase = true)
          }
        val pointCost =
          if (installableWeaponPrompt.isPrimary) {
            CustomShipLoadoutSlot.getPrimaryPointCost(installableWeaponPrompt.weaponId)
          } else {
            CustomShipLoadoutSlot.getSecondaryPointCost(installableWeaponPrompt.weaponId)
          }
        Box(
          modifier =
            Modifier.align(Alignment.Center)
              .offset(y = bottomScoopOffsetY)
              .zIndex(3f)
              .minimumInteractiveComponentSize()
              .sizeIn(minWidth = 88.dp, minHeight = 48.dp)
              .cockpitReticleSurface(
                accent = if (isAlreadyInstalled) Color(0xFF00F5D4) else Color(0xFFFFD700),
                isSelected = true,
                drawCornerTicks = true,
                featherAlpha = 0.58f,
              )
              .clickable { onBottomScoopInstallWeapon(installableWeaponPrompt) }
              .padding(horizontal = 18.dp, vertical = 6.dp)
              .testTag("overwatch_bottom_scoop_install_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (isAlreadyInstalled) "INSTALLED" else "INSTALL (${pointCost}P)",
            color = if (isAlreadyInstalled) Color(0xFF00F5D4) else Color.White,
            fontSize = 11.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.9.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      } else if (showBottomScoopDone) {
        Box(
          modifier =
            Modifier.align(Alignment.Center)
              .offset(y = bottomScoopOffsetY)
              .zIndex(3f)
              .minimumInteractiveComponentSize()
              .sizeIn(minWidth = 72.dp, minHeight = 48.dp)
              .cockpitReticleSurface(
                accent = Color(0xFF00F5D4),
                isSelected = true,
                drawCornerTicks = true,
                featherAlpha = 0.58f,
              )
              .clickable { onBottomScoopDone() }
              .padding(horizontal = 20.dp, vertical = 6.dp)
              .testTag("overwatch_bottom_scoop_done_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "DONE",
            color = Color.White,
            fontSize = 11.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.1.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      } else {
        val chargeTargetSid =
          if (sideBayMode == RiftHubSideBayMode.RIFT_FRAME_BAY) 10
          else hangarChargeTargetShipId.coerceIn(1, 10)
        val isAlreadyCharged = chargedShipId == chargeTargetSid
        val actionFontSp = 10.6.sp
        val fluxExactDp = with(density) { actionFontSp.toDp() }
        Row(
          modifier =
            Modifier.align(Alignment.Center)
              .offset(y = bottomScoopOffsetY)
              .zIndex(3f)
              .minimumInteractiveComponentSize()
              .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
              .cockpitReticleSurface(
                accent = if (isAlreadyCharged) Color(0xFF00F5D4) else Color(0xFFFFD700),
                isSelected = true,
                drawCornerTicks = true,
                featherAlpha = 0.56f,
              )
              .clickable { onChargeHangarShip(chargeTargetSid) }
              .padding(horizontal = 16.dp, vertical = 6.dp)
              .testTag("overwatch_ship_charge_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Text(
            text = if (isAlreadyCharged) "CHARGED" else "CHARGE",
            color = Color.White,
            fontSize = actionFontSp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.9.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          FluxToroidIcon(sizeDp = fluxExactDp)
        }
      }
    } else if (isConduitTrackScoop) {
      val launchAccent = if (isSelectedConduitMissionCompleted) Color(0xFF38BDF8) else Color(0xFF00F5D4)
      Box(
        modifier =
          Modifier.align(Alignment.Center)
            .offset(y = bottomScoopOffsetY)
            .zIndex(3f)
            .minimumInteractiveComponentSize()
            .sizeIn(minWidth = 112.dp, minHeight = 48.dp)
            .cockpitReticleSurface(
              accent = launchAccent,
              isSelected = true,
              drawCornerTicks = true,
              featherAlpha = 0.62f,
            )
            .clickable { onLaunchConduitMission() }
            .padding(horizontal = 18.dp, vertical = 6.dp)
            .testTag("overwatch_conduit_launch_btn"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (isSelectedConduitMissionCompleted) "REPLAY MISSION >>" else "LAUNCH MISSION >>",
          color = Color.White,
          fontSize = 10.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 0.9.sp,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    } else if (sideBayMode == RiftHubSideBayMode.OVERWATCH_INSPECT_BAY && overwatchPrompt == OverwatchCircularPrompt.None) {
      val countdownText = remember(liveRemainingSec) { formatOverwatchTimerMmSs(liveRemainingSec) }
      val humanCount = activeInstance.pilotCount.coerceAtLeast(0)
      Box(
        modifier =
          Modifier.align(Alignment.Center)
            .offset(y = bottomScoopOffsetY)
            .zIndex(3f)
            .minimumInteractiveComponentSize()
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .cockpitReticleSurface(
              accent = Color(0xFF00F5D4),
              isSelected = false,
              drawCornerTicks = false,
              featherAlpha = 0.56f,
            )
            .padding(horizontal = 10.dp, vertical = 2.dp)
            .testTag("nexus_overwatch_bottom_scoop_readout"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = "$countdownText •",
            color = Color(0xFF00F5D4),
            fontSize = 9.2.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          ResonanceCrestIcon(sizeDp = 10.5.dp)
          Text(
            text = "${formatOverwatchResonance(liveAvgResonance)} •",
            color = Color(0xFFFFD700),
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          Text(
            text = if (humanCount == 1) "1 PILOT" else "$humanCount PILOTS",
            color = if (humanCount > 0) Color(0xFF38BDF8) else Color(0xFF94A3B8),
            fontSize = 9.2.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          if (overwatchZoom > 1.03f) {
            Box(
              modifier =
                Modifier.clickable { onResetOverwatchCamera() }
                  .padding(horizontal = 3.dp, vertical = 1.dp)
                  .testTag("nexus_overwatch_zoom_reset"),
            ) {
              Text(
                text = "1x",
                color = Color(0xFF00F5D4),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
            }
          }
        }
      }
    }
    return
  }
}

/**
 * Signature Rift Hub Centerpiece — Circular Overwatch Viewport:
 */
@Composable
private fun RoundRipplingOverwatchAperture(
  modifier: Modifier,
  @Suppress("UNUSED_PARAMETER") isFocused: Boolean,
  isTabletDeck: Boolean = false,
  drawHeadlessSafeZoneFallback: Boolean,
  suppressProceduralBezel: Boolean = false,
  showSubBayApertureHairline: Boolean = false,
  activeInstance: OverwatchRiftInstance,
  overwatchPrompt: OverwatchCircularPrompt = OverwatchCircularPrompt.None,
  chargedShipId: Int = 0,
  bestShipId: Int = 0,
  activeShipId: Int = 1,
  activeCustomSlot: CustomShipLoadoutSlot = CustomShipLoadoutSlot(),
  activeCustomSlotId: String = "Frame A",
  activeCustomSlotName: String = "",
  pointBudget: Int = 100,
  frameRenameDraft: String = "",
  onFrameRenameDraftChange: (String) -> Unit = {},
  squadronTagRenameDraft: String = "",
  onSquadronTagRenameDraftChange: (String) -> Unit = {},
  onSaveSquadronTagRename: (String) -> Unit = {},
  currentUserId: String = "",
  callsign: String = "",
  syndicateTag: String = "",
  liveResonance: Int = 0,
  cloudLeaderboardEntries: List<LeaderboardEntry> = emptyList(),
  onlineHumanPilots: List<LivePilotState> = emptyList(),
  syndicateDirectory: List<SyndicateInfo> = emptyList(),
  blockedPilotUids: Set<String> = emptySet(),
  shipSpinDeg: Float = 0f,
  fluxOrbitRad: Float = 0f,
  chargeSurgeRemainingSec: Float = 0f,
  renameDraft: String = "",
  onRenameDraftChange: (String) -> Unit = {},
  resolveShipResonance: (Int) -> Int = { 0 },
  resolveShipSkin: (Int) -> Int = { 0 },
  resolveShipFinisher: (Int) -> Int = { 0 },
  resolveShipHalo: (Int) -> Int = { 0 },
  compareShipIds: List<Int> = emptyList(),
  onToggleCompareShip: (Int) -> Unit = {},
  comparePrimaryIds: List<String> = emptyList(),
  compareSecondaryIds: List<String> = emptyList(),
  onToggleCompareWeapon: (Boolean, String) -> Unit = { _, _ -> },
  onOpenWeaponInspect: (Boolean, String, Int, Boolean) -> Unit = { _, _, _, _ -> },
  onOpenWeaponCompare: (Boolean, String?) -> Unit = { _, _ -> },
  onOpenCompareWorkbench: (Int) -> Unit = {},
  onLaunchShipCompare: (Int, Int) -> Unit = { _, _ -> },
  onLaunchWeaponCompare: (Boolean, String, String) -> Unit = { _, _, _ -> },
  onOpenSingleStatCompare: (String, Int) -> Unit = { _, _ -> },
  onOpenDrydockStatDial: (OverwatchCircularPrompt.SliderWorkbench) -> Unit = {},
  onChargeShip: (Int) -> Unit = {},
  onCustomizeRiftFrame: () -> Unit = {},
  onSaveCustomSlot: (CustomShipLoadoutSlot) -> Unit = {},
  onOpenFrameRenamePrompt: () -> Unit = {},
  onSaveFrameSlotRename: (String) -> Unit = {},
  onDismissPrompt: () -> Unit = {},
  onSquadUpPilot: (SquadronOnlinePilotItem) -> Unit = {},
  onAddFriendPilot: (SquadronOnlinePilotItem) -> Unit = {},
  onToggleBlockPilot: (String, String) -> Unit = { _, _ -> },
  onReportPilot: (String, String) -> Unit = { _, _ -> },
  onConfirmActionPrompt: (OverwatchCircularPrompt.ActionConfirm) -> Unit = {},
  onExecuteInfoStageAction: (OverwatchCircularPrompt.InfoStageInspect) -> Unit = {},
  onSaveCallsignRename: (String) -> Unit = {},
  onOverwatchTransformGesture:
    (centroidRootX: Float, centroidRootY: Float, panDxPx: Float, panDyPx: Float, zoomChange: Float) -> Unit,
  onResetOverwatchCamera: () -> Unit,
  onApertureRootBoundsChanged: (cx: Float, cy: Float, radiusPx: Float) -> Unit,
) {
  val headless = remember { isHeadlessGlEnvironment() }
  val density = LocalDensity.current
  val apertureContext = LocalContext.current
  remember(apertureContext) {
    RiftSpriteBaker.initHubAssetContext(apertureContext)
    true
  }
  val outerBezelBmp =
    remember(RiftSpriteBaker.spriteVisualRevision, suppressProceduralBezel) {
      if (suppressProceduralBezel) {
        null
      } else {
        RiftSpriteBaker.getHubMenu3dAssetBitmap("OVERWATCH_OUTER", 768).asImageBitmap()
      }
    }
  var bezelTimeSec by remember(headless) { mutableFloatStateOf(if (headless) 1.2f else 0f) }
  LaunchedEffect(headless, suppressProceduralBezel) {
    if (headless || suppressProceduralBezel) return@LaunchedEffect
    var startNs = 0L
    while (true) {
      withFrameNanos { frameNs ->
        if (startNs == 0L) startNs = frameNs
        bezelTimeSec = ((frameNs - startNs) / 1_000_000_000.0).toFloat()
      }
    }
  }

  var lensBoxSize by remember { mutableStateOf(IntSize.Zero) }
  var gestureSurfaceRootOrigin by remember { mutableStateOf(Offset.Zero) }
  val lensRadiusFraction = if (suppressProceduralBezel && !showSubBayApertureHairline) 0.492f else 0.446f
  val gestureCircleDiameterDp =
    with(density) {
      val minDim = min(lensBoxSize.width, lensBoxSize.height).toFloat()
      val rPx = if (minDim > 8f) (minDim * lensRadiusFraction).coerceAtLeast(48f) else 124.dp.toPx()
      (rPx * 2f).toDp()
    }

  Box(
    modifier =
      modifier.onGloballyPositioned { coords ->
        lensBoxSize = coords.size
        val rootPos = coords.positionInRoot()
        val w = coords.size.width.toFloat()
        val h = coords.size.height.toFloat()
        if (w > 8f && h > 8f) {
          val cx = rootPos.x + w * 0.5f
          val cy = rootPos.y + h * 0.5f
          val radius = (min(w, h) * lensRadiusFraction).coerceAtLeast(48f)
          onApertureRootBoundsChanged(cx, cy, radius)
        }
      },
    contentAlignment = Alignment.Center,
  ) {
      Canvas(
        modifier =
          Modifier.fillMaxSize()
            .testTag(
              if (suppressProceduralBezel) {
                "hub_overwatch_integrated_aperture_canvas"
              } else {
                "hub_overwatch_legacy_bezel_canvas"
              }
            ),
      ) {
        val w = size.width
        val h = size.height
        if (w <= 8f || h <= 8f) return@Canvas
        val cx = w * 0.5f
        val cy = h * 0.5f
        val center = Offset(cx, cy)
        val apertureR = (min(w, h) * lensRadiusFraction).coerceAtLeast(48f)

        // Headless JVM / Robolectric Orbital Overwatch Schematic Fallback
        if (drawHeadlessSafeZoneFallback) {
          drawCircle(color = Color(0xFF030711), radius = apertureR, center = center)
          val stormR = apertureR * 0.90f
          drawCircle(
            color = Color(0xFF00F5D4).copy(alpha = 0.52f),
            radius = stormR,
            center = center,
            style = Stroke(width = 2.dp.toPx()),
          )
          val safeR = stormR * 0.16f
          for (b in 0 until 8) {
            val ang = (b * PI * 0.25).toFloat()
            val innerPt = Offset(cx + cos(ang) * (safeR * 0.32f), cy + sin(ang) * (safeR * 0.32f))
            val outerPt = Offset(cx + cos(ang) * safeR, cy + sin(ang) * safeR)
            drawLine(
              brush =
                Brush.linearGradient(
                  listOf(Color(0xFFFFD700), Color(0xFF00F5D4)),
                  start = innerPt,
                  end = outerPt,
                ),
              start = innerPt,
              end = outerPt,
              strokeWidth = 1.6.dp.toPx(),
            )
          }
          drawCircle(color = Color(0xFF091528), radius = safeR * 0.42f, center = center)
          drawCircle(
            color = Color(0xFF00F5D4),
            radius = safeR * 0.20f,
            center = center,
            style = Stroke(width = 1.3.dp.toPx()),
          )
        }

        if (suppressProceduralBezel || outerBezelBmp == null) {
          // Integrated bg_hub_overwatch_cockpit_shell_3d supplies the 3D metallic Overwatch ring housing:
          // suppress duplicate procedural outer bezel completely on Hub Main; keep only a clean hairline on centered sub-bay lenses
          if (showSubBayApertureHairline) {
            drawCircle(
              color = Color(0x8800F5D4),
              radius = apertureR,
              center = center,
              style = Stroke(width = 1.5.dp.toPx()),
            )
          }
          return@Canvas
        }

        // Fallback (Low Graphics / missing perimeter frame): Stationary True 1:1 Un-Warped Scoop 1 Overwatch Bezel
        val bezelDiameterPx = min(w, h).roundToInt().coerceAtLeast(32)
        val bezelHalf = bezelDiameterPx * 0.5f
        val bezelOffset = IntOffset((cx - bezelHalf).roundToInt(), (cy - bezelHalf).roundToInt())
        val bezelSize = IntSize(bezelDiameterPx, bezelDiameterPx)

        drawImage(
          image = outerBezelBmp,
          dstOffset = bezelOffset,
          dstSize = bezelSize,
          filterQuality = FilterQuality.High,
        )

        // Exact 6 slim-channel Resonance crystal coordinates (deg, rFrac = 0.928f) — soft radial glow ONLY
        val surgeNorm = (chargeSurgeRemainingSec / 1.15f).coerceIn(0f, 1f)
        val crystalNodes =
          arrayOf(
            floatArrayOf(0f, 0.928f),
            floatArrayOf(45f, 0.928f),
            floatArrayOf(135f, 0.928f),
            floatArrayOf(180f, 0.928f),
            floatArrayOf(225f, 0.928f),
            floatArrayOf(315f, 0.928f),
          )
        for (idx in crystalNodes.indices) {
          val deg = crystalNodes[idx][0]
          val rFrac = crystalNodes[idx][1]
          val rad = (deg * PI / 180.0).toFloat()
          val nx = cx + cos(rad) * bezelHalf * rFrac
          val ny = cy + sin(rad) * bezelHalf * rFrac
          val breathe = 0.5f + 0.5f * sin(bezelTimeSec * 2.4f + idx * 1.15f)
          val glintR = (bezelHalf * (0.044f + 0.012f * breathe + 0.026f * surgeNorm)).coerceAtLeast(5.dp.toPx())
          val glintAlpha = (0.14f + 0.12f * breathe + 0.45f * surgeNorm).coerceIn(0.10f, 0.72f)
          drawCircle(
            brush =
              Brush.radialGradient(
                colorStops =
                  arrayOf(
                    0.00f to (if (surgeNorm > 0.28f) Color(0xFFFEF9C3) else Color(0xFFE0F2FE)).copy(alpha = glintAlpha * 0.78f),
                    0.34f to (if (surgeNorm > 0.25f) Color(0xFFFACC15) else Color(0xFF00F5D4)).copy(alpha = glintAlpha * 0.62f),
                    0.68f to Color(0xFF38BDF8).copy(alpha = glintAlpha * 0.30f),
                    1.00f to Color.Transparent,
                  ),
                center = Offset(nx, ny),
                radius = glintR,
              ),
            radius = glintR,
            center = Offset(nx, ny),
          )
        }

        // Authentic 16-step midpoint-displaced jagged forked electric filament solver strictly bounded inside [minBoundDeg..maxBoundDeg]
        val conduitTrenchR = bezelHalf * 0.928f
        fun drawConduitLightningArc(
          startDeg: Float,
          startRFrac: Float,
          endDeg: Float,
          endRFrac: Float,
          minBoundDeg: Float,
          maxBoundDeg: Float,
          seed: Int,
          intensity: Float,
          isGoldSurge: Boolean,
        ) {
          if (intensity <= 0.04f) return
          val jitterTick = (bezelTimeSec * (if (isGoldSurge) 26f else 22f)).toInt()
          fun boltNoise(salt: Int): Float {
            var x = (salt * 73856093) xor (seed * 19349663) xor (jitterTick * 83492791)
            x = (x xor (x ushr 13)) * 1274126177
            x = x xor (x ushr 16)
            return ((x and 0xFFFF).toFloat() / 32767.5f) - 1f
          }

          val outerColor =
            (if (isGoldSurge) Color(0xFFD97706) else Color(0xFF0284C7)).copy(
              alpha = (0.32f * intensity).coerceIn(0.05f, 0.68f)
            )
          val midColor =
            (if (isGoldSurge) Color(0xFFFACC15) else Color(0xFF00F5D4)).copy(
              alpha = (0.78f * intensity).coerceIn(0.12f, 0.96f)
            )
          val coreColor =
            (if (isGoldSurge) Color(0xFFFEF9C3) else Color(0xFFF0F9FF)).copy(
              alpha = (0.96f * intensity).coerceIn(0.18f, 1.0f)
            )
          val outerStroke = 2.1.dp.toPx()
          val midStroke = 1.05.dp.toPx()
          val coreStroke = 0.52.dp.toPx()
          val maxRadialJitter = bezelHalf * (if (isGoldSurge) 0.026f else 0.019f)

          fun buildMidpointDisplacedOffsets(strandSalt: Int, jitterScale: Float): FloatArray {
            val offsets = FloatArray(17)
            offsets[0] = 0f
            offsets[16] = 0f
            var step = 8
            var amp = maxRadialJitter * jitterScale
            while (step >= 1) {
              var i = 0
              while (i < 16) {
                val mid = i + step
                val avg = (offsets[i] + offsets[i + step * 2]) * 0.5f
                offsets[mid] = avg + boltNoise(mid * 31 + step * 17 + strandSalt) * amp
                i += step * 2
              }
              amp *= 0.54f
              step /= 2
            }
            offsets[0] = 0f
            offsets[16] = 0f
            return offsets
          }

          fun resolveStrandPoints(strandSalt: Int, jitterScale: Float): Pair<Array<Offset>, FloatArray> {
            val radialOffsets = buildMidpointDisplacedOffsets(strandSalt, jitterScale)
            val degs = FloatArray(17)
            val pts =
              Array(17) { s ->
                val t = s / 16f
                val rawDeg = startDeg + (endDeg - startDeg) * t
                val deg =
                  if (s == 0 || s == 16) {
                    rawDeg
                  } else {
                    val angJitter = boltNoise(s * 53 + strandSalt * 11) * 1.35f * jitterScale
                    (rawDeg + angJitter).coerceIn(minBoundDeg, maxBoundDeg)
                  }
                degs[s] = deg
                val rad = (deg * PI / 180.0).toFloat()
                val envelope = if (s == 0 || s == 16) 0f else sin(t * PI.toFloat()).coerceAtLeast(0.18f)
                val endpointR = bezelHalf * (startRFrac + (endRFrac - startRFrac) * t)
                val baseR = endpointR + (conduitTrenchR - endpointR) * envelope
                val rr = baseR + radialOffsets[s] * envelope
                Offset(cx + cos(rad) * rr, cy + sin(rad) * rr)
              }
            return pts to degs
          }

          val (primaryPts, primaryDegs) = resolveStrandPoints(strandSalt = 13, jitterScale = 1.0f)
          for (s in 1..16) {
            val p0 = primaryPts[s - 1]
            val p1 = primaryPts[s]
            drawLine(outerColor, p0, p1, outerStroke, StrokeCap.Round)
            drawLine(midColor, p0, p1, midStroke, StrokeCap.Round)
            drawLine(coreColor, p0, p1, coreStroke, StrokeCap.Round)
          }

          val (sisterPts, _) = resolveStrandPoints(strandSalt = 97, jitterScale = 0.62f)
          val sisterOuter = outerColor.copy(alpha = outerColor.alpha * 0.65f)
          val sisterMid =
            (if (isGoldSurge) Color(0xFFFDE047) else Color(0xFF38BDF8)).copy(alpha = midColor.alpha * 0.65f)
          val sisterCore = coreColor.copy(alpha = coreColor.alpha * 0.65f)
          for (s in 1..16) {
            val p0 = sisterPts[s - 1]
            val p1 = sisterPts[s]
            drawLine(sisterOuter, p0, p1, outerStroke * 0.68f, StrokeCap.Round)
            drawLine(sisterMid, p0, p1, midStroke * 0.68f, StrokeCap.Round)
            drawLine(sisterCore, p0, p1, coreStroke * 0.68f, StrokeCap.Round)
          }

          val forkMidStroke = 0.75.dp.toPx()
          val forkCoreStroke = 0.40.dp.toPx()
          val forkMidColor =
            (if (isGoldSurge) Color(0xFFFACC15) else Color(0xFF38BDF8)).copy(alpha = (0.76f * intensity).coerceIn(0.10f, 0.92f))
          val forkCoreColor = coreColor.copy(alpha = (0.90f * intensity).coerceIn(0.14f, 0.98f))
          val forkNodes = intArrayOf(4, 8, 12)
          for (nodeIdx in forkNodes) {
            val basePt = primaryPts[nodeIdx]
            val baseDeg = primaryDegs[nodeIdx]
            val dirSweep = if (boltNoise(nodeIdx * 71 + 3) >= 0f) 1f else -1f
            val dirRad = if (boltNoise(nodeIdx * 89 + 7) >= 0f) 1f else -1f
            val forkSweepDeg = 5.5f * dirSweep
            val forkRadialReach = bezelHalf * 0.024f * dirRad
            var prevFork = basePt
            for (segIdx in 1..3) {
              val ft = segIdx / 3f
              val jitterDeg = boltNoise(nodeIdx * 101 + segIdx * 29) * 1.4f
              val fDeg = (baseDeg + forkSweepDeg * ft + jitterDeg).coerceIn(minBoundDeg, maxBoundDeg)
              val fRad = (fDeg * PI / 180.0).toFloat()
              val rJit = boltNoise(nodeIdx * 131 + segIdx * 43) * bezelHalf * 0.008f
              val fR = conduitTrenchR + forkRadialReach * ft + rJit
              val nextFork = Offset(cx + cos(fRad) * fR, cy + sin(fRad) * fR)
              val decay = 1.0f - (segIdx - 1) * 0.22f
              drawLine(forkMidColor.copy(alpha = forkMidColor.alpha * decay), prevFork, nextFork, forkMidStroke * decay, StrokeCap.Round)
              drawLine(forkCoreColor.copy(alpha = forkCoreColor.alpha * decay), prevFork, nextFork, forkCoreStroke * decay, StrokeCap.Round)
              prevFork = nextFork
            }
          }
        }

        val conduitSegments =
          arrayOf(
            floatArrayOf(225f, 0.928f, 180f, 0.928f, 136f, 224f, 2.8f, 0.15f, 0.44f),
            floatArrayOf(180f, 0.928f, 135f, 0.928f, 136f, 224f, 3.1f, 1.35f, 0.42f),
            floatArrayOf(-45f, 0.928f, 0f, 0.928f, -44f, 44f, 2.7f, 0.75f, 0.44f),
            floatArrayOf(0f, 0.928f, 45f, 0.928f, -44f, 44f, 3.0f, 1.95f, 0.40f),
          )
        for (i in conduitSegments.indices) {
          val seg = conduitSegments[i]
          val cyclePos = ((bezelTimeSec + seg[7]) % seg[6]) / seg[6]
          val duty = seg[8]
          val ambientAlpha =
            if (cyclePos < duty) {
              val localT = cyclePos / duty
              val env = sin(localT * PI.toFloat())
              val flicker = 0.68f + 0.32f * sin(bezelTimeSec * 33f + i * 2.3f)
              (env * flicker * 0.94f).coerceIn(0f, 0.95f)
            } else {
              0f
            }
          val combinedIntensity = maxOf(ambientAlpha, surgeNorm)
          if (combinedIntensity > 0.04f) {
            drawConduitLightningArc(
              startDeg = seg[0],
              startRFrac = seg[1],
              endDeg = seg[2],
              endRFrac = seg[3],
              minBoundDeg = seg[4],
              maxBoundDeg = seg[5],
              seed = i + 1,
              intensity = combinedIntensity,
              isGoldSurge = surgeNorm > 0.12f && (i % 2 == 0 || surgeNorm > 0.55f),
            )
          }
        }

        if (surgeNorm > 0.05f) {
          val calmSurgeScale = 0.88f + 0.08f * sin(bezelTimeSec * 2.2f)
          drawConduitLightningArc(225f, 0.928f, 315f, 0.928f, 226f, 314f, seed = 11, intensity = surgeNorm * calmSurgeScale, isGoldSurge = true)
          drawConduitLightningArc(45f, 0.928f, 135f, 0.928f, 46f, 134f, seed = 17, intensity = surgeNorm * calmSurgeScale, isGoldSurge = false)
          drawConduitLightningArc(135f, 0.928f, 225f, 0.928f, 136f, 224f, seed = 23, intensity = surgeNorm * 0.86f, isGoldSurge = false)
          drawConduitLightningArc(-45f, 0.928f, 45f, 0.928f, -44f, 44f, seed = 29, intensity = surgeNorm * 0.86f, isGoldSurge = true)
        }
      }

      // Interactive Circular Overwatch Touch Surface + Confined Circular Glass Prompts
      Box(
        modifier =
          Modifier.size(gestureCircleDiameterDp)
            .clip(CircleShape)
            .onGloballyPositioned { coords ->
              gestureSurfaceRootOrigin = coords.positionInRoot()
            }
            .pointerInput(activeInstance.key, overwatchPrompt) {
              if (overwatchPrompt == OverwatchCircularPrompt.None) {
                detectTapGestures(
                  onDoubleTap = { onResetOverwatchCamera() },
                )
              }
            }
            .pointerInput(activeInstance.key, overwatchPrompt) {
              if (overwatchPrompt == OverwatchCircularPrompt.None) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                  onOverwatchTransformGesture(
                    gestureSurfaceRootOrigin.x + centroid.x,
                    gestureSurfaceRootOrigin.y + centroid.y,
                    pan.x,
                    pan.y,
                    zoom,
                  )
                }
              }
            }
            .testTag("nexus_overwatch_gesture_surface"),
        contentAlignment = Alignment.Center,
      ) {
        if (overwatchPrompt != OverwatchCircularPrompt.None) {
          OverwatchCircularGlassPromptOverlay(
            prompt = overwatchPrompt,
            isTabletDeck = isTabletDeck,
            chargedShipId = chargedShipId,
            bestShipId = bestShipId,
            activeShipId = activeShipId,
            activeCustomSlot = activeCustomSlot,
            activeCustomSlotId = activeCustomSlotId,
            activeCustomSlotName = activeCustomSlotName,
            pointBudget = pointBudget,
            frameRenameDraft = frameRenameDraft,
            onFrameRenameDraftChange = onFrameRenameDraftChange,
            squadronTagRenameDraft = squadronTagRenameDraft,
            onSquadronTagRenameDraftChange = onSquadronTagRenameDraftChange,
            onSaveSquadronTagRename = onSaveSquadronTagRename,
            currentUserId = currentUserId,
            callsign = callsign,
            syndicateTag = syndicateTag,
            liveResonance = liveResonance,
            cloudLeaderboardEntries = cloudLeaderboardEntries,
            onlineHumanPilots = onlineHumanPilots,
            syndicateDirectory = syndicateDirectory,
            blockedPilotUids = blockedPilotUids,
            shipSpinDeg = shipSpinDeg,
            fluxOrbitRad = fluxOrbitRad,
            renameDraft = renameDraft,
            onRenameDraftChange = onRenameDraftChange,
            resolveShipResonance = resolveShipResonance,
            resolveShipSkin = resolveShipSkin,
            resolveShipFinisher = resolveShipFinisher,
            resolveShipHalo = resolveShipHalo,
            compareShipIds = compareShipIds,
            onToggleCompareShip = onToggleCompareShip,
            comparePrimaryIds = comparePrimaryIds,
            compareSecondaryIds = compareSecondaryIds,
            onToggleCompareWeapon = onToggleCompareWeapon,
            onOpenWeaponInspect = onOpenWeaponInspect,
            onOpenWeaponCompare = onOpenWeaponCompare,
            onOpenCompareWorkbench = onOpenCompareWorkbench,
            onLaunchShipCompare = onLaunchShipCompare,
            onLaunchWeaponCompare = onLaunchWeaponCompare,
            onOpenSingleStatCompare = onOpenSingleStatCompare,
            onOpenDrydockStatDial = onOpenDrydockStatDial,
            isHeadless = headless,
            onChargeShip = onChargeShip,
            onCustomizeRiftFrame = onCustomizeRiftFrame,
            onSaveCustomSlot = onSaveCustomSlot,
            onOpenFrameRenamePrompt = onOpenFrameRenamePrompt,
            onSaveFrameSlotRename = onSaveFrameSlotRename,
            onDismissPrompt = onDismissPrompt,
            onSquadUpPilot = onSquadUpPilot,
            onAddFriendPilot = onAddFriendPilot,
            onToggleBlockPilot = onToggleBlockPilot,
            onReportPilot = onReportPilot,
            onConfirmActionPrompt = onConfirmActionPrompt,
            onExecuteInfoStageAction = onExecuteInfoStageAction,
            onSaveCallsignRename = onSaveCallsignRename,
          )
        }
      }
    }
}

@Composable
private fun OverwatchCircularGlassPromptOverlay(
  prompt: OverwatchCircularPrompt,
  isTabletDeck: Boolean,
  chargedShipId: Int,
  bestShipId: Int,
  activeShipId: Int = 1,
  activeCustomSlot: CustomShipLoadoutSlot = CustomShipLoadoutSlot(),
  activeCustomSlotId: String = "Frame A",
  activeCustomSlotName: String = "",
  pointBudget: Int = 100,
  frameRenameDraft: String = "",
  onFrameRenameDraftChange: (String) -> Unit = {},
  squadronTagRenameDraft: String = "",
  onSquadronTagRenameDraftChange: (String) -> Unit = {},
  onSaveSquadronTagRename: (String) -> Unit = {},
  currentUserId: String = "",
  callsign: String = "",
  syndicateTag: String = "",
  liveResonance: Int = 0,
  cloudLeaderboardEntries: List<LeaderboardEntry> = emptyList(),
  onlineHumanPilots: List<LivePilotState> = emptyList(),
  syndicateDirectory: List<SyndicateInfo> = emptyList(),
  blockedPilotUids: Set<String> = emptySet(),
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  renameDraft: String = "",
  onRenameDraftChange: (String) -> Unit = {},
  resolveShipResonance: (Int) -> Int,
  resolveShipSkin: (Int) -> Int = { 0 },
  resolveShipFinisher: (Int) -> Int = { 0 },
  resolveShipHalo: (Int) -> Int = { 0 },
  compareShipIds: List<Int> = emptyList(),
  onToggleCompareShip: (Int) -> Unit = {},
  comparePrimaryIds: List<String> = emptyList(),
  compareSecondaryIds: List<String> = emptyList(),
  onToggleCompareWeapon: (Boolean, String) -> Unit = { _, _ -> },
  onOpenWeaponInspect: (Boolean, String, Int, Boolean) -> Unit = { _, _, _, _ -> },
  onOpenWeaponCompare: (Boolean, String?) -> Unit = { _, _ -> },
  onOpenCompareWorkbench: (Int) -> Unit = {},
  onLaunchShipCompare: (Int, Int) -> Unit = { _, _ -> },
  onLaunchWeaponCompare: (Boolean, String, String) -> Unit = { _, _, _ -> },
  onOpenSingleStatCompare: (String, Int) -> Unit = { _, _ -> },
  onOpenDrydockStatDial: (OverwatchCircularPrompt.SliderWorkbench) -> Unit = {},
  isHeadless: Boolean = false,
  @Suppress("UNUSED_PARAMETER") onChargeShip: (Int) -> Unit,
  onCustomizeRiftFrame: () -> Unit = {},
  onSaveCustomSlot: (CustomShipLoadoutSlot) -> Unit = {},
  onOpenFrameRenamePrompt: () -> Unit = {},
  onSaveFrameSlotRename: (String) -> Unit = {},
  onDismissPrompt: () -> Unit,
  onSquadUpPilot: (SquadronOnlinePilotItem) -> Unit,
  onAddFriendPilot: (SquadronOnlinePilotItem) -> Unit,
  onToggleBlockPilot: (String, String) -> Unit = { _, _ -> },
  onReportPilot: (String, String) -> Unit = { _, _ -> },
  onConfirmActionPrompt: (OverwatchCircularPrompt.ActionConfirm) -> Unit = {},
  onExecuteInfoStageAction: (OverwatchCircularPrompt.InfoStageInspect) -> Unit = {},
  onSaveCallsignRename: (String) -> Unit = {},
) {
  val isFullCircleLiveRiftMode = prompt is OverwatchCircularPrompt.ShipInspect
  Box(
    modifier =
      Modifier.fillMaxSize()
        .clip(CircleShape)
        .drawBehind {
          val r = size.minDimension * 0.5f
          drawCircle(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    Color(0xEB091528),
                    Color(0xF2060D1A),
                    Color(0xFA02050B),
                  ),
                center = center,
                radius = r.coerceAtLeast(12f),
              ),
            radius = r,
            center = center,
          )
          val innerRingR = r * 0.94f
          drawCircle(
            brush =
              Brush.sweepGradient(
                0.00f to Color(0xFF00F5D4).copy(alpha = 0.85f),
                0.35f to Color(0xFF38BDF8).copy(alpha = 0.48f),
                0.65f to Color(0xFFFFD700).copy(alpha = 0.72f),
                1.00f to Color(0xFF00F5D4).copy(alpha = 0.85f),
                center = center,
              ),
            radius = innerRingR,
            center = center,
            style = Stroke(width = 1.35.dp.toPx()),
          )
          drawArc(
            color = Color.White.copy(alpha = 0.65f),
            startAngle = -152f,
            sweepAngle = 64f,
            useCenter = false,
            topLeft = Offset(center.x - innerRingR, center.y - innerRingR),
            size = Size(innerRingR * 2f, innerRingR * 2f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
          )
        }
        .padding(
          horizontal =
            when {
              isFullCircleLiveRiftMode -> 0.dp
              prompt == OverwatchCircularPrompt.RiftFrameDrydock ||
                prompt is OverwatchCircularPrompt.SingleStatCompare ||
                prompt is OverwatchCircularPrompt.ShipCompare ||
                prompt is OverwatchCircularPrompt.CompareWorkbench ||
                prompt is OverwatchCircularPrompt.WeaponInspect ||
                prompt is OverwatchCircularPrompt.WeaponCompare -> 10.dp
              else -> 16.dp
            },
          vertical =
            when {
              isFullCircleLiveRiftMode -> 0.dp
              prompt == OverwatchCircularPrompt.RiftFrameDrydock ||
                prompt is OverwatchCircularPrompt.ConduitMissionBrief ||
                prompt is OverwatchCircularPrompt.SingleStatCompare ||
                prompt is OverwatchCircularPrompt.ShipCompare ||
                prompt is OverwatchCircularPrompt.CompareWorkbench ||
                prompt is OverwatchCircularPrompt.WeaponInspect ||
                prompt is OverwatchCircularPrompt.WeaponCompare ||
                (prompt is OverwatchCircularPrompt.InfoStageInspect &&
                  (prompt.previewHullSkinId != null ||
                    prompt.previewFinisherId != null ||
                    prompt.previewWarpStyleId != null ||
                    prompt.previewHaloStyleId != null)) -> 8.dp
              else -> 16.dp
            },
        )
        .testTag("overwatch_circular_glass_prompt"),
    contentAlignment = Alignment.Center,
  ) {
    when (prompt) {
      OverwatchCircularPrompt.None -> Unit
      OverwatchCircularPrompt.ResonanceLeaderboard -> {
        OverwatchResonanceLeaderboardView(
          currentUserId = currentUserId,
          localCallsign = callsign,
          localSyndicateTag = syndicateTag,
          localLiveResonance = liveResonance,
          localActiveShipId = activeShipId,
          resolveLocalShipResonance = resolveShipResonance,
          cloudLeaderboardEntries = cloudLeaderboardEntries,
          onlineHumanPilots = onlineHumanPilots,
          syndicateDirectory = syndicateDirectory,
          onDismissPrompt = onDismissPrompt,
        )
      }
      is OverwatchCircularPrompt.ShipInspect -> {
        val ship = remember(prompt.shipId, activeCustomSlot, RiftSpriteBaker.customShip9Version) {
          val sid = prompt.shipId.coerceIn(1, 10)
          if (sid == 10) RiftCodex.buildShipSpecFromCustomSlot(activeCustomSlot)
          else RiftCodex.getShipById(sid)
        }
        val cleanName =
          remember(ship.id, ship.name, activeCustomSlotName) {
            if (ship.id == 10) {
              activeCustomSlotName.trim().takeIf { it.isNotBlank() }?.uppercase(Locale.US) ?: "RIFT FRAME"
            } else {
              ship.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
            }
          }
        val shipRes = resolveShipResonance(ship.id)
        val activeSkinId =
          remember(ship.id, prompt.previewSkinId, prompt.cosmeticRevision) {
            (prompt.previewSkinId ?: resolveShipSkin(ship.id)).coerceIn(0, 5)
          }
        val activeFinisherId =
          remember(ship.id, prompt.previewFinisherId, prompt.cosmeticRevision) {
            (prompt.previewFinisherId ?: resolveShipFinisher(ship.id)).coerceIn(0, 5)
          }
        val activeHaloId =
          remember(ship.id, prompt.previewHaloStyleId, prompt.cosmeticRevision) {
            (prompt.previewHaloStyleId ?: resolveShipHalo(ship.id)).coerceIn(0, 4)
          }
        val isRiftFrameWithActions = ship.id == 10 && !prompt.hideChargeButton
        val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 6f) }
        var isStaticHullCloseup by remember(ship.id) { mutableStateOf(true) }
        val closeupAnimTimeState = remember { mutableFloatStateOf(1.25f) }
        LaunchedEffect(isStaticHullCloseup, isHeadless) {
          if (isStaticHullCloseup && !isHeadless) {
            val baseSec = closeupAnimTimeState.floatValue
            var startNs = 0L
            while (true) {
              withFrameNanos { frameNs ->
                if (startNs == 0L) startNs = frameNs
                closeupAnimTimeState.floatValue = baseSec + ((frameNs - startNs) / 1_000_000_000.0).toFloat()
              }
            }
          }
        }
        LaunchedEffect(prompt.previewSkinId, prompt.previewHaloStyleId) {
          if (prompt.previewSkinId != null || prompt.previewHaloStyleId != null) {
            isStaticHullCloseup = true
          }
        }
        LaunchedEffect(prompt.previewFinisherTriggerNonce) {
          if (prompt.previewFinisherTriggerNonce > 0) isStaticHullCloseup = false
        }

        val priIconId = remember(ship.id, activeCustomSlot.primaryArchetype) {
          resolvePrimaryIconIdForShip(ship, activeCustomSlot)
        }
        val secIconId = remember(ship.id, ship.bombType, activeCustomSlot.secondaryType) {
          resolveSecondaryIconIdForShip(ship, activeCustomSlot)
        }
        val primaryIconBmp = remember(priIconId, RiftSpriteBaker.spriteVisualRevision) {
          RiftSpriteBaker.getPrimaryWeaponIconBitmap(priIconId).asImageBitmap()
        }
        val secondaryIconBmp = remember(secIconId, RiftSpriteBaker.spriteVisualRevision) {
          RiftSpriteBaker.getSecondaryAbilityIconBitmap(secIconId).asImageBitmap()
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val compactCircle = maxHeight < 340.dp
          if (!isStaticHullCloseup) {
            // FULL-CIRCLE 1:1 LIVE BOT-VS-BOT BOUNDED MINI-RIFT
            HangarOverwatchLiveMiniRift(
              ship = ship,
              skinId = activeSkinId,
              activeFinisherId = activeFinisherId,
              activeHaloStyleId = activeHaloId,
              primaryArchetypeId = if (ship.id == 10) activeCustomSlot.primaryArchetype else "",
              combatFloorFraction = 0.36f,
              previewFinisherTriggerNonce = prompt.previewFinisherTriggerNonce,
              forceFrequentFinisherDemo = false,
              isHeadless = isHeadless,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            // ENLARGED LIVE-ANIMATED COSMETIC CLOSE-UP STAGE (continuous frame clock across skin & ship changes)
            val closeupShipBmp =
              remember(
                ship.id,
                activeSkinId,
                RiftSpriteBaker.spriteVisualRevision,
                RiftSpriteBaker.customShip9Version,
                RiftVisualForgeState.visualRevision,
              ) {
                RiftSpriteBaker.getShipSprite(
                  shipId = ship.id.coerceIn(1, 10),
                  isAllied = true,
                  isHitFlashing = false,
                  trimStyleOverride = activeSkinId.coerceIn(0, 5),
                )
              }
            val shipAccent = remember(ship.accentColorHex) { Color(ship.accentColorHex) }
            val closeupCanvasSize =
              (maxHeight * if (isTabletDeck) 0.58f else 0.56f).coerceIn(192.dp, if (isTabletDeck) 268.dp else 232.dp)
            val closeupTopPad = if (isTabletDeck) 34.dp else if (compactCircle) 26.dp else 30.dp
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clip(CircleShape)
                  .drawBehind {
                    val r = size.minDimension * 0.5f
                    drawCircle(
                      brush =
                        Brush.radialGradient(
                          colors = listOf(Color(0xFF0D1B33), Color(0xFF050B18), Color(0xFF02040A)),
                          center = Offset(center.x, size.height * 0.28f),
                          radius = r * 1.05f,
                        ),
                      radius = r * 1.05f,
                      center = center,
                    )
                    drawCircle(
                      brush =
                        Brush.radialGradient(
                          colors = listOf(shipAccent.copy(alpha = 0.16f), Color.Transparent),
                          center = Offset(center.x, size.height * 0.27f),
                          radius = r * 0.64f,
                        ),
                      radius = r * 0.64f,
                      center = Offset(center.x, size.height * 0.27f),
                    )
                  }
                  .clickable { isStaticHullCloseup = false },
            ) {
              Canvas(
                modifier =
                  Modifier.fillMaxSize()
                    .testTag("overwatch_closeup_live_canvas"),
              ) {
                val liveAnimSec = closeupAnimTimeState.floatValue
                val isAuthoredCloseUp =
                  RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(ship.id, RiftSpriteBaker.lowGraphicsMode)
                val baseCanvasPx = closeupCanvasSize.toPx()
                val topPadPx = closeupTopPad.toPx()
                val baseDrawSz = baseCanvasPx * 0.89f
                val drawSz = if (isAuthoredCloseUp) baseDrawSz * 1.34f else baseDrawSz
                val baseCenterX = size.width * 0.5f
                val baseCenterY = topPadPx + baseCanvasPx * 0.5f
                drawIntoCanvas { canvas ->
                  val nc = canvas.nativeCanvas
                  RiftPlayfieldEntityRenderer.drawShipWithShadow(
                    canvas = nc,
                    bmp = closeupShipBmp,
                    cx = baseCenterX,
                    cy = baseCenterY,
                    headingRad = 0f,
                    drawSize = drawSz,
                    skinStyleOverride = activeSkinId.coerceIn(0, 5),
                    shipId = ship.id,
                    speedRatio = 0.22f,
                    isAfterburner = false,
                    isPhaseShieldActive = false,
                    tSec = liveAnimSec,
                    bankRoll = 0f,
                    pitchTiltDeg = 0f,
                  )
                }
              }
            }
          }

          // UPPER PREVIEW MODE TOGGLE (Clean single-line stationary close-up <-> live duel toggle, >=48dp touch target)
          Box(
            modifier =
              Modifier.align(Alignment.TopCenter)
                .fillMaxWidth(if (isStaticHullCloseup) 0.72f else 1f)
                .then(
                  if (isStaticHullCloseup) {
                    Modifier.heightIn(min = 48.dp)
                  } else {
                    Modifier.fillMaxHeight(0.44f)
                  }
                )
                .clickable { isStaticHullCloseup = !isStaticHullCloseup }
                .testTag("overwatch_preview_toggle_closeup"),
            contentAlignment = Alignment.TopCenter,
          ) {
            Box(
              modifier =
                Modifier.padding(top = if (compactCircle) 8.dp else 10.dp)
                  .background(Color(0x99020816), RoundedCornerShape(10.dp))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (isStaticHullCloseup) "TAP FOR LIVE DUEL" else "TAP FOR CLOSE-UP",
                color = Color(0xFF00F5D4),
                fontSize = 9.2.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
            }
          }

          // UNIFIED RIFT-FRAME-STYLE LOWER TELEMETRY OVERLAY (Identical across all 8 cosmic hulls, zero clip)
          Column(
            modifier =
              Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                  start = if (compactCircle) 18.dp else 22.dp,
                  end = if (compactCircle) 18.dp else 22.dp,
                  bottom = if (compactCircle) 22.dp else 26.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            // 1. Header Row: Hull Name + CHARGED Badge + Resonance + Compare Toggle + (Ship 10) CUSTOMIZE >
            Row(
              modifier = Modifier.fillMaxWidth(0.92f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
              Text(
                text = cleanName,
                color = Color.White,
                fontSize = if (compactCircle) 11.8.sp else 12.8.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
              if (chargedShipId == ship.id) {
                Text(
                  text = "CHARGED",
                  color = Color(0xFF00F5D4),
                  fontSize = 9.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                  modifier =
                    Modifier.background(Color(0x3300F5D4), RoundedCornerShape(4.dp))
                      .padding(horizontal = 5.dp, vertical = 1.dp)
                      .testTag("overwatch_ship_charged_badge"),
                  style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                ResonanceCrestIcon(sizeDp = 11.dp)
                Text(
                  text = formatOverwatchResonance(shipRes),
                  color = Color(0xFFFFD700),
                  fontSize = 9.8.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                  style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )
              }
              if (isRiftFrameWithActions) {
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .cockpitReticleSurface(
                        accent = Color(0xFFC084FC),
                        isSelected = true,
                        drawCornerTicks = true,
                        featherAlpha = 0.48f,
                      )
                      .clickable { onCustomizeRiftFrame() }
                      .padding(horizontal = 7.dp, vertical = 3.dp)
                      .testTag("overwatch_customize_rift_frame_btn"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "CUSTOMIZE >",
                    color = Color(0xFFE9D5FF),
                    fontSize = 9.0.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                }
              } else if (prompt.hideChargeButton) {
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .cockpitReticleSurface(
                        accent = Color(0xFF94A3B8),
                        isSelected = false,
                        drawCornerTicks = false,
                        featherAlpha = 0.30f,
                      )
                      .clickable { onDismissPrompt() }
                      .padding(horizontal = 10.dp, vertical = 3.dp)
                      .testTag("overwatch_prompt_close_button"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "CLOSE",
                    color = Color(0xFFCBD5E1),
                    fontSize = 9.0.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                }
              }
            }

            // 2. Tappable Primary & Secondary Weapon Sockets Row (Tap for Full Weapon Intel)
            Row(
              modifier = Modifier.fillMaxWidth(0.88f),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                modifier =
                  Modifier.weight(1f)
                    .heightIn(min = 48.dp)
                    .minimumInteractiveComponentSize()
                    .cockpitReticleSurface(
                      accent = Color(0xFF38BDF8),
                      isSelected = true,
                      drawCornerTicks = true,
                      featherAlpha = 0.34f,
                    )
                    .clickable { onOpenWeaponInspect(true, priIconId, ship.id, false) }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
                    .testTag("overwatch_ship_primary_socket"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Image(
                  bitmap = primaryIconBmp,
                  contentDescription = ship.primaryShortLabel,
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                  Text(
                    text = "PRIMARY • ${ship.primaryPts} PTS >",
                    color = Color(0xFF38BDF8),
                    fontSize = 8.8.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                  Text(
                    text = ship.primaryShortLabel.uppercase(Locale.US),
                    color = Color.White,
                    fontSize = 9.4.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                }
              }
              Row(
                modifier =
                  Modifier.weight(1f)
                    .heightIn(min = 48.dp)
                    .minimumInteractiveComponentSize()
                    .cockpitReticleSurface(
                      accent = Color(0xFFC084FC),
                      isSelected = true,
                      drawCornerTicks = true,
                      featherAlpha = 0.34f,
                    )
                    .clickable { onOpenWeaponInspect(false, secIconId, ship.id, false) }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
                    .testTag("overwatch_ship_secondary_socket"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Image(
                  bitmap = secondaryIconBmp,
                  contentDescription = ship.secondaryShortLabel,
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                  Text(
                    text = "SECONDARY • ${ship.secondaryPts} PTS >",
                    color = Color(0xFFC084FC),
                    fontSize = 8.8.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                  Text(
                    text = ship.secondaryShortLabel.uppercase(Locale.US),
                    color = Color.White,
                    fontSize = 9.4.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                }
              }
            }

            // 3. Five Unified Chord-Safe Hull Stat Tiles (3 + 2 Layout matching 100-Pt Rift Frame Budget)
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(modifier = Modifier.fillMaxWidth(0.90f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                HangarStatTileButton(
                  modifier = Modifier.weight(1f),
                  label = "MAX FLUX",
                  value = "${ship.maxFlux.toInt()}",
                  pointsText = "${ship.maxFluxPts} PTS",
                  accent = Color(0xFF00F5D4),
                  testTag = "hangar_stat_btn_max_flux",
                  onClick = { onOpenSingleStatCompare("MAX_FLUX", ship.id) },
                )
                HangarStatTileButton(
                  modifier = Modifier.weight(1f),
                  label = "REGEN",
                  value = "+${ship.rechargeRate.toInt()}/s",
                  pointsText = "${ship.rechargePts} PTS",
                  accent = Color(0xFF38BDF8),
                  testTag = "hangar_stat_btn_regen",
                  onClick = { onOpenSingleStatCompare("REGEN", ship.id) },
                )
                HangarStatTileButton(
                  modifier = Modifier.weight(1f),
                  label = "MAX SPD",
                  value = "${ship.topSpeed.toInt()} px/s",
                  pointsText = "${ship.speedPts} PTS",
                  accent = Color(0xFFFACC15),
                  testTag = "hangar_stat_btn_max_spd",
                  onClick = { onOpenSingleStatCompare("MAX_SPD", ship.id) },
                )
              }
              Row(modifier = Modifier.fillMaxWidth(0.68f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HangarStatTileButton(
                  modifier = Modifier.weight(1f),
                  label = "THRUST",
                  value = "${ship.thrust.toInt()}",
                  pointsText = "${ship.thrustPts} PTS",
                  accent = Color(0xFFC084FC),
                  testTag = "hangar_stat_btn_thrust",
                  onClick = { onOpenSingleStatCompare("THRUST", ship.id) },
                )
                HangarStatTileButton(
                  modifier = Modifier.weight(1f),
                  label = "TURN",
                  value = "${String.format(Locale.US, "%.1f", ship.turnRate)} r/s",
                  pointsText = "${ship.turnPts} PTS",
                  accent = Color(0xFF34D399),
                  testTag = "hangar_stat_btn_turn",
                  onClick = { onOpenSingleStatCompare("TURN", ship.id) },
                )
              }
            }
          }
        }
      }

      is OverwatchCircularPrompt.SingleStatCompare -> {
        OverwatchSingleStatCompareView(
          statKey = prompt.statKey,
          focusShipId = prompt.focusShipId,
          chargedShipId = chargedShipId,
          activeCustomSlotName = activeCustomSlotName,
          onSelectStatKey = { nextKey -> onOpenSingleStatCompare(nextKey, prompt.focusShipId) },
        )
      }

      is OverwatchCircularPrompt.ShipCompare -> {
        OverwatchShipCompareView(
          shipIdA = prompt.shipIdA,
          shipIdB = prompt.shipIdB,
          activeCustomSlotName = activeCustomSlotName,
          shipSpinDeg = shipSpinDeg,
          fluxOrbitRad = fluxOrbitRad,
          resolveShipSkin = resolveShipSkin,
          onPickAgain = { onOpenCompareWorkbench(0) },
        )
      }

      is OverwatchCircularPrompt.CompareWorkbench -> {
        OverwatchCompareWorkbenchView(
          initialTab = prompt.initialTab,
          chargedShipId = chargedShipId,
          activeShipId = activeShipId,
          activeCustomSlotName = activeCustomSlotName,
          compareShipIds = compareShipIds,
          comparePrimaryIds = comparePrimaryIds,
          compareSecondaryIds = compareSecondaryIds,
          resolveShipSkin = resolveShipSkin,
          onToggleCompareShip = onToggleCompareShip,
          onToggleCompareWeapon = onToggleCompareWeapon,
          onLaunchShipCompare = onLaunchShipCompare,
          onLaunchWeaponCompare = onLaunchWeaponCompare,
        )
      }

      is OverwatchCircularPrompt.WeaponInspect -> {
        OverwatchWeaponInspectView(
          prompt = prompt,
          activeCustomSlot = activeCustomSlot,
          comparePrimaryIds = comparePrimaryIds,
          compareSecondaryIds = compareSecondaryIds,
          onToggleCompareWeapon = onToggleCompareWeapon,
          onOpenWeaponCompare = onOpenWeaponCompare,
        )
      }

      is OverwatchCircularPrompt.WeaponCompare -> {
        OverwatchWeaponCompareView(
          isPrimary = prompt.isPrimary,
          weaponIdA = prompt.weaponIdA,
          weaponIdB = prompt.weaponIdB,
          onPickAgain = { onOpenCompareWorkbench(if (prompt.isPrimary) 1 else 2) },
        )
      }

      is OverwatchCircularPrompt.PilotInspect -> {
        val pilot = prompt.pilot
        val tagPrefix = if (pilot.syndicateTag.isNotBlank()) "[${pilot.syndicateTag}] " else ""
        Column(
          modifier = Modifier.fillMaxWidth(0.84f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 5.dp else 3.dp),
        ) {
          Spinning25dShipWithOrbitingFlux(
            shipId = pilot.lockedShipId,
            shipSpinDeg = shipSpinDeg,
            fluxOrbitRad = fluxOrbitRad,
            isCharged = pilot.isInSquadron,
            isBestShip = pilot.bestShipId == pilot.lockedShipId,
            isSelected = true,
            sizeDp = if (isTabletDeck) 64.dp else 46.dp,
          )

          Text(
            text = "$tagPrefix${pilot.callsign}",
            color = Color.White,
            fontSize = if (isTabletDeck) 11.4.sp else 9.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            ResonanceCrestIcon(sizeDp = 12.dp)
            Text(
              text = formatOverwatchResonance(pilot.resonance),
              color = Color(0xFFFFD700),
              fontSize = if (isTabletDeck) 9.6.sp else 8.6.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
            Text("•", color = Color(0xFF64748B), fontSize = 7.6.sp)
            Text(
              text = pilot.sectorLabel.ifBlank { "RIFT HUB" },
              color = Color(0xFF00F5D4),
              fontSize = if (isTabletDeck) 8.4.sp else 7.4.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF00F5D4),
                    isSelected = true,
                    drawCornerTicks = true,
                    featherAlpha = 0.48f,
                  )
                  .clickable { onSquadUpPilot(pilot) }
                  .padding(horizontal = 12.dp)
                  .testTag("overwatch_pilot_squad_up_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (pilot.isInSquadron) "IN SQUADRON" else "SQUAD UP",
                color = Color.White,
                fontSize = if (isTabletDeck) 9.8.sp else 8.6.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }

            if (!pilot.isFriend) {
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .cockpitReticleSurface(
                      accent = Color(0xFFFACC15),
                      isSelected = true,
                      drawCornerTicks = false,
                      featherAlpha = 0.40f,
                    )
                    .clickable { onAddFriendPilot(pilot) }
                    .padding(horizontal = 10.dp)
                    .testTag("overwatch_pilot_add_friend_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "+ FRIEND",
                  color = Color(0xFFFFD700),
                  fontSize = 8.2.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }

            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF94A3B8),
                    isSelected = false,
                    drawCornerTicks = false,
                    featherAlpha = 0.28f,
                  )
                  .clickable { onDismissPrompt() }
                  .padding(horizontal = 10.dp)
                  .testTag("overwatch_pilot_close_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "CLOSE",
                color = Color(0xFFCBD5E1),
                fontSize = 8.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }

          if (pilot.uid.isNotBlank() && pilot.uid != currentUserId && pilot.uid != "local_self") {
            val isBlocked =
              pilot.uid in blockedPilotUids || pilot.uid.lowercase(Locale.US) in blockedPilotUids
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .cockpitReticleSurface(
                      accent = if (isBlocked) Color(0xFF38BDF8) else Color(0xFFFB7185),
                      isSelected = true,
                      drawCornerTicks = false,
                      featherAlpha = 0.34f,
                    )
                    .clickable {
                      onToggleBlockPilot(pilot.uid, pilot.callsign)
                      onDismissPrompt()
                    }
                    .padding(horizontal = 10.dp)
                    .testTag("overwatch_pilot_block_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (isBlocked) "UNBLOCK" else "BLOCK",
                  color = if (isBlocked) Color(0xFF38BDF8) else Color(0xFFFB7185),
                  fontSize = 8.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }

              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .cockpitReticleSurface(
                      accent = Color(0xFFFACC15),
                      isSelected = false,
                      drawCornerTicks = false,
                      featherAlpha = 0.32f,
                    )
                    .clickable {
                      onReportPilot(pilot.uid, pilot.callsign)
                      onDismissPrompt()
                    }
                    .padding(horizontal = 10.dp)
                    .testTag("overwatch_pilot_report_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "REPORT",
                  color = Color(0xFFFACC15),
                  fontSize = 8.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
          }
        }
      }

      is OverwatchCircularPrompt.ActionConfirm -> {
        val accentCol = Color(prompt.accentHex)
        Column(
          modifier = Modifier.fillMaxWidth(0.84f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 6.dp else 4.dp),
        ) {
          Text(
            text = prompt.kicker.uppercase(Locale.US),
            color = accentCol,
            fontSize = if (isTabletDeck) 8.8.sp else 7.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.7.sp,
            maxLines = 1,
          )
          Text(
            text = prompt.title,
            color = Color.White,
            fontSize = if (isTabletDeck) 11.4.sp else 9.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = prompt.subtitle,
            color = Color(0xFFCBD5E1),
            fontSize = if (isTabletDeck) 8.4.sp else 7.4.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.SansSerif,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = accentCol,
                    isSelected = true,
                    drawCornerTicks = true,
                    featherAlpha = 0.48f,
                  )
                  .clickable { onConfirmActionPrompt(prompt) }
                  .padding(horizontal = 14.dp)
                  .testTag("overwatch_action_confirm_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = prompt.confirmLabel,
                color = Color.White,
                fontSize = if (isTabletDeck) 9.8.sp else 8.6.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF94A3B8),
                    isSelected = false,
                    drawCornerTicks = false,
                    featherAlpha = 0.28f,
                  )
                  .clickable { onDismissPrompt() }
                  .padding(horizontal = 12.dp)
                  .testTag("overwatch_action_cancel_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "CANCEL",
                color = Color(0xFFCBD5E1),
                fontSize = 8.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
        }
      }

      is OverwatchCircularPrompt.CallsignRename -> {
        Column(
          modifier = Modifier.fillMaxWidth(0.84f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 6.dp else 4.dp),
        ) {
          Text(
            text = "PILOT CALLSIGN",
            color = Color(0xFF00F5D4),
            fontSize = if (isTabletDeck) 8.8.sp else 7.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
          Box(
            modifier =
              Modifier.fillMaxWidth(0.86f)
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.50f,
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
          ) {
            BasicTextField(
              value = renameDraft,
              onValueChange = { raw ->
                onRenameDraftChange(raw.uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14))
              },
              singleLine = true,
              cursorBrush = SolidColor(Color(0xFF00F5D4)),
              textStyle =
                TextStyle(
                  color = Color.White,
                  fontSize = if (isTabletDeck) 11.2.sp else 9.8.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  textAlign = TextAlign.Center,
                ),
              modifier = Modifier.fillMaxWidth().testTag("overwatch_callsign_rename_input"),
            )
          }
          Text(
            text = "2-14 CHARS • A-Z, 0-9, -, _",
            color = Color(0xFF94A3B8),
            fontSize = 7.2.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF00F5D4),
                    isSelected = true,
                    drawCornerTicks = true,
                    featherAlpha = 0.48f,
                  )
                  .clickable { onSaveCallsignRename(renameDraft) }
                  .padding(horizontal = 14.dp)
                  .testTag("overwatch_callsign_save_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "SAVE NAME",
                color = Color.White,
                fontSize = if (isTabletDeck) 9.6.sp else 8.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF94A3B8),
                    isSelected = false,
                    drawCornerTicks = false,
                    featherAlpha = 0.28f,
                  )
                  .clickable { onDismissPrompt() }
                  .padding(horizontal = 12.dp)
                  .testTag("overwatch_callsign_cancel_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "CANCEL",
                color = Color(0xFFCBD5E1),
                fontSize = 8.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
        }
      }

      is OverwatchCircularPrompt.InfoStageInspect -> {
        val accentCol = Color(prompt.accentHex)
        val hasLiveCosmeticPreview =
          prompt.previewHullSkinId != null ||
            prompt.previewFinisherId != null ||
            prompt.previewWarpStyleId != null ||
            prompt.previewHaloStyleId != null
        var previewShipId by
          remember(
            prompt.title,
            prompt.previewHullSkinId,
            prompt.previewFinisherId,
            prompt.previewWarpStyleId,
            prompt.previewHaloStyleId,
          ) {
            mutableIntStateOf(
              (if (prompt.shipId in 1..10) prompt.shipId else activeShipId).coerceIn(1, 10)
            )
          }
        val previewHullName =
          remember(previewShipId, RiftSpriteBaker.customShip9Version) {
            if (previewShipId == 10) {
              "RIFT FRAME"
            } else {
              RiftCodex.getShipById(previewShipId)
                .name
                .replace(Regex("^[0-9]+-"), "")
                .trim()
                .uppercase(Locale.US)
                .ifEmpty { "SHIP $previewShipId" }
            }
          }
        val stationBmp =
          remember(RiftSpriteBaker.spriteVisualRevision, RiftVisualForgeState.visualRevision) {
            RiftSpriteBaker.safeZoneStationBitmap.asImageBitmap()
          }
        Column(
          modifier =
            Modifier.fillMaxWidth(0.86f)
              .padding(bottom = if (hasLiveCosmeticPreview) 6.dp else 0.dp)
              .testTag("overwatch_info_stage_overlay"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement =
            Arrangement.spacedBy(
              if (hasLiveCosmeticPreview) (if (isTabletDeck) 2.5.dp else 1.5.dp)
              else (if (isTabletDeck) 5.dp else 3.5.dp)
            ),
        ) {
          Text(
            text = prompt.kicker.uppercase(Locale.US),
            color = accentCol,
            fontSize = if (isTabletDeck) 10.0.sp else 9.5.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.7.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )

          when {
            hasLiveCosmeticPreview -> {
              Spinning25dShipWithOrbitingFlux(
                shipId = previewShipId,
                shipSpinDeg = shipSpinDeg,
                fluxOrbitRad = fluxOrbitRad,
                isCharged = chargedShipId == previewShipId,
                isBestShip = bestShipId in 1..10 && bestShipId == previewShipId,
                isSelected = true,
                sizeDp = if (isTabletDeck) 118.dp else 108.dp,
                trimStyleOverride = prompt.previewHullSkinId,
                previewFinisherId = prompt.previewFinisherId,
                previewWarpStyleId = prompt.previewWarpStyleId,
                previewHaloStyleId = prompt.previewHaloStyleId,
              )

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
              ) {
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .size(48.dp)
                      .cockpitReticleSurface(
                        accent = accentCol,
                        isSelected = true,
                        drawCornerTicks = false,
                        featherAlpha = 0.34f,
                      )
                      .clickable {
                        previewShipId = if (previewShipId <= 1) 10 else previewShipId - 1
                      }
                      .testTag("overwatch_cosmetic_prev_ship"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "<",
                    color = accentCol,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                }

                Text(
                  text = previewHullName,
                  color = Color.White,
                  fontSize = if (isTabletDeck) 9.2.sp else 8.4.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  softWrap = false,
                  modifier = Modifier.widthIn(min = 84.dp),
                  textAlign = TextAlign.Center,
                  style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )

                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .size(48.dp)
                      .cockpitReticleSurface(
                        accent = accentCol,
                        isSelected = true,
                        drawCornerTicks = false,
                        featherAlpha = 0.34f,
                      )
                      .clickable {
                        previewShipId = if (previewShipId >= 10) 1 else previewShipId + 1
                      }
                      .testTag("overwatch_cosmetic_next_ship"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = ">",
                    color = accentCol,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                }
              }
            }
            prompt.shipId in 1..10 -> {
              Spinning25dShipWithOrbitingFlux(
                shipId = prompt.shipId,
                shipSpinDeg = shipSpinDeg,
                fluxOrbitRad = fluxOrbitRad,
                isCharged = chargedShipId == prompt.shipId,
                isBestShip = bestShipId in 1..10 && bestShipId == prompt.shipId,
                isSelected = true,
                sizeDp = 52.dp,
              )
            }
            prompt.buffTypeIndex != Int.MIN_VALUE -> {
              BuffIconPreview(
                buffType = prompt.buffTypeIndex,
                sizeDp = 48,
                accentColor = accentCol,
              )
            }
            prompt.riftAnomalyId.isNotBlank() -> {
              val animPhase = ((fluxOrbitRad / (2.0 * PI)).toFloat() % 1f).let { if (it < 0f) it + 1f else it }
              Canvas(modifier = Modifier.size(72.dp)) {
                drawIntoCanvas { canvas ->
                  RiftSpriteBaker.drawAnimatedCodexRiftPreview(
                    canvas = canvas.nativeCanvas,
                    riftId = prompt.riftAnomalyId,
                    cx = size.width * 0.5f,
                    cy = size.height * 0.5f,
                    radiusPx = min(size.width, size.height) * 0.40f,
                    pulsePhase = animPhase,
                    spinAngle = shipSpinDeg * 0.01745f,
                  )
                }
              }
            }
            prompt.obstacleStyleOrdinal in SpaceObstacleStyle.entries.indices -> {
              val obstacleStyle = SpaceObstacleStyle.entries[prompt.obstacleStyleOrdinal]
              val obstacleBmp =
                remember(prompt.obstacleStyleOrdinal, RiftSpriteBaker.spriteVisualRevision, RiftVisualForgeState.visualRevision) {
                  RiftSpriteBaker.getSpaceObstacleBitmap(obstacleStyle, 0).asImageBitmap()
                }
              Image(
                bitmap = obstacleBmp,
                contentDescription = prompt.title,
                contentScale = ContentScale.Fit,
                modifier =
                  Modifier.size(72.dp).graphicsLayer {
                    rotationZ = shipSpinDeg * 0.25f
                  },
              )
            }
            prompt.modeInspectTarget != null -> {
              RankedModeDistinctEmblem(
                modeIndex = rankedModeEmblemIndex(prompt.modeInspectTarget),
                sizeDp = if (prompt.modeBracketOptions.isNotEmpty() && !isTabletDeck) 40.dp else 50.dp,
              )
            }
            prompt.codexModeIndex >= 0 -> {
              RankedModeDistinctEmblem(
                modeIndex = prompt.codexModeIndex,
                sizeDp = 50.dp,
              )
            }
            prompt.showStationPreview -> {
              Image(
                bitmap = stationBmp,
                contentDescription = "Rift Station Safe Harbor",
                contentScale = ContentScale.Fit,
                modifier =
                  Modifier.size(52.dp)
                    .graphicsLayer { rotationZ = shipSpinDeg * 0.25f },
              )
            }
            prompt.codexBasicIndex >= 0 -> {
              CodexBasicEmblem(
                basicIndex = prompt.codexBasicIndex,
                sizeDp = 50.dp,
              )
            }
            prompt.showResonanceCrest -> {
              ResonanceCrestIcon(sizeDp = 44.dp)
            }
          }

          Text(
            text = prompt.title,
            color = Color.White,
            fontSize = if (hasLiveCosmeticPreview) 11.4.sp else 13.5.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            maxLines = if (hasLiveCosmeticPreview) 1 else 2,
            overflow = TextOverflow.Ellipsis,
          )

          if (prompt.badge.isNotBlank()) {
            Row(
              modifier =
                Modifier.cockpitReticleSurface(
                  accent = accentCol,
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.30f,
                )
                  .padding(horizontal = 8.dp, vertical = if (hasLiveCosmeticPreview) 1.5.dp else 2.5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              if (prompt.showResonanceCrest) {
                ResonanceCrestIcon(sizeDp = 12.dp)
              }
              Text(
                text = prompt.badge,
                color = accentCol,
                fontSize = 9.8.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
              )
            }
          }

          if (hasLiveCosmeticPreview) {
            Column(
              modifier = Modifier.fillMaxWidth(0.92f),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = prompt.summary,
                color = Color(0xFFE2E8F0),
                fontSize = if (isTabletDeck) 9.6.sp else 9.0.sp,
                lineHeight = if (isTabletDeck) 12.2.sp else 11.4.sp,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              if (prompt.tacticalNote.isNotBlank()) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                ) {
                  if (prompt.showResonanceCrest && !prompt.tacticalNote.startsWith("Standard")) {
                    ResonanceCrestIcon(sizeDp = 10.dp)
                  }
                  Text(
                    text = prompt.tacticalNote,
                    color = Color(0xFFCBD5E1),
                    fontSize = if (isTabletDeck) 9.4.sp else 8.8.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                }
              }
            }
          } else {
            val hasBracketPills = prompt.modeBracketOptions.isNotEmpty() && prompt.onSelectModeBracket != null
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(
                    max =
                      when {
                        hasBracketPills && isTabletDeck -> 92.dp
                        hasBracketPills -> 56.dp
                        isTabletDeck -> 136.dp
                        else -> 102.dp
                      }
                  )
                  .verticalScroll(rememberScrollState()),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = prompt.summary,
                color = Color(0xFFE2E8F0),
                fontSize = if (isTabletDeck) 11.0.sp else 10.4.sp,
                lineHeight = if (isTabletDeck) 14.6.sp else 13.6.sp,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
              )
              if (prompt.tacticalNote.isNotBlank()) {
                Text(
                  text = prompt.tacticalNote,
                  color = Color(0xFFCBD5E1),
                  fontSize = if (isTabletDeck) 10.4.sp else 9.8.sp,
                  lineHeight = if (isTabletDeck) 13.8.sp else 13.0.sp,
                  fontWeight = FontWeight.SemiBold,
                  fontFamily = FontFamily.Monospace,
                  textAlign = TextAlign.Center,
                )
              }
            }
            if (hasBracketPills) {
              Row(
                modifier = Modifier.fillMaxWidth(0.94f),
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                prompt.modeBracketOptions.forEach { size ->
                  val isSelBracket = prompt.selectedModeBracket == size
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .cockpitReticleSurface(
                          accent = if (isSelBracket) Color(0xFFFFD700) else accentCol,
                          isSelected = isSelBracket,
                          drawCornerTicks = isSelBracket,
                          featherAlpha = if (isSelBracket) 0.50f else 0.18f,
                        )
                        .clickable { prompt.onSelectModeBracket?.invoke(size) }
                        .padding(horizontal = 4.dp)
                        .testTag("overwatch_mode_bracket_$size"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "${size}V${size}",
                      color = if (isSelBracket) Color(0xFFFFD700) else Color.White,
                      fontSize = 9.4.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                    )
                  }
                }
              }
            }
            if (prompt.warFormatOptions.isNotEmpty() && prompt.onSelectWarFormat != null) {
              Row(
                modifier = Modifier.fillMaxWidth(0.96f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                prompt.warFormatOptions.forEach { fmt ->
                  val isSelFmt = prompt.selectedWarFormat == fmt
                  Box(
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .height(48.dp)
                        .cockpitReticleSurface(
                          accent = if (isSelFmt) Color(0xFFFFD700) else accentCol,
                          isSelected = isSelFmt,
                          drawCornerTicks = isSelFmt,
                          featherAlpha = if (isSelFmt) 0.48f else 0.18f,
                        )
                        .clickable { prompt.onSelectWarFormat.invoke(fmt) }
                        .padding(horizontal = 8.dp)
                        .testTag("overwatch_war_format_${fmt.name}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = syndicateWarFormatShortLabel(fmt),
                      color = if (isSelFmt) Color(0xFFFFD700) else Color.White,
                      fontSize = 8.4.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                    )
                  }
                }
              }
            }
          }

          val hasSecondaryAction =
            !prompt.secondaryActionLabel.isNullOrBlank() && prompt.onSecondaryAction != null
          if (hasSecondaryAction) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (prompt.primaryActionLabel.isNotBlank() && (prompt.onPrimaryAction != null || !prompt.primaryActionEnabled)) {
                  val actionAccent = if (!prompt.primaryActionEnabled) Color(0xFF64748B) else accentCol
                  Box(
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .height(48.dp)
                        .cockpitReticleSurface(
                          accent = actionAccent,
                          isSelected = prompt.primaryActionEnabled,
                          drawCornerTicks = prompt.primaryActionEnabled,
                          featherAlpha = if (prompt.primaryActionEnabled) 0.56f else 0.24f,
                        )
                        .clickable(enabled = prompt.primaryActionEnabled && prompt.onPrimaryAction != null) {
                          onExecuteInfoStageAction(prompt)
                        }
                        .padding(horizontal = 10.dp)
                        .testTag(prompt.primaryActionTestTag),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = prompt.primaryActionLabel,
                      color = if (!prompt.primaryActionEnabled) Color(0xFF94A3B8) else Color.White,
                      fontSize = if (isTabletDeck) 9.8.sp else 8.8.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                    )
                  }
                }
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .height(48.dp)
                      .cockpitReticleSurface(
                        accent = Color(0xFFFACC15),
                        isSelected = true,
                        drawCornerTicks = true,
                        featherAlpha = 0.50f,
                      )
                      .clickable {
                        prompt.onSecondaryAction?.invoke()
                        onDismissPrompt()
                      }
                      .padding(horizontal = 10.dp)
                      .testTag(prompt.secondaryActionTestTag),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = prompt.secondaryActionLabel.orEmpty(),
                    color = Color(0xFFFEF08A),
                    fontSize = if (isTabletDeck) 9.8.sp else 8.8.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
              }
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .cockpitReticleSurface(
                      accent = Color(0xFF94A3B8),
                      isSelected = false,
                      drawCornerTicks = false,
                      featherAlpha = 0.28f,
                    )
                    .clickable { onDismissPrompt() }
                    .padding(horizontal = 14.dp)
                    .testTag("overwatch_info_close_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "CLOSE",
                  color = Color(0xFFCBD5E1),
                  fontSize = 10.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
          } else {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              if (prompt.primaryActionLabel.isNotBlank() && (prompt.onPrimaryAction != null || !prompt.primaryActionEnabled)) {
                val isModeRiftCta = prompt.primaryActionTestTag == "overwatch_mode_rift_in_btn"
                val actionAccent =
                  when {
                    !prompt.primaryActionEnabled -> Color(0xFF64748B)
                    isModeRiftCta -> Color(0xFFFACC15)
                    else -> accentCol
                  }
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .height(48.dp)
                      .cockpitReticleSurface(
                        accent = actionAccent,
                        isSelected = prompt.primaryActionEnabled,
                        drawCornerTicks = prompt.primaryActionEnabled,
                        featherAlpha = if (prompt.primaryActionEnabled) 0.56f else 0.24f,
                      )
                      .clickable(enabled = prompt.primaryActionEnabled && prompt.onPrimaryAction != null) {
                        onExecuteInfoStageAction(prompt)
                      }
                      .padding(horizontal = 16.dp)
                      .testTag(prompt.primaryActionTestTag),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = prompt.primaryActionLabel,
                    color =
                      when {
                        !prompt.primaryActionEnabled -> Color(0xFF94A3B8)
                        isModeRiftCta -> Color(0xFFFEF08A)
                        else -> Color.White
                      },
                    fontSize = if (isTabletDeck) 10.6.sp else 9.6.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
              }
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .cockpitReticleSurface(
                      accent = Color(0xFF94A3B8),
                      isSelected = false,
                      drawCornerTicks = false,
                      featherAlpha = 0.28f,
                    )
                    .clickable { onDismissPrompt() }
                    .padding(horizontal = 12.dp)
                    .testTag("overwatch_info_close_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "CLOSE",
                  color = Color(0xFFCBD5E1),
                  fontSize = 10.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
          }
        }
      }

      is OverwatchCircularPrompt.ConduitMissionBrief -> {
        val context = LocalContext.current
        val conduitPrefs = remember(context) { LocalPilotPrefs(context) }
        val uidOrNull = currentUserId.ifBlank { null }
        val mission = remember(prompt.missionNumber) { LocalPilotPrefs.getConduitMission(prompt.missionNumber) }
        val isCompleted =
          remember(prompt.missionNumber, prompt.completionNonce, uidOrNull) {
            conduitPrefs.isConduitMissionCompleted(mission.missionNumber, uidOrNull)
          }
        val completedCount =
          remember(prompt.completionNonce, uidOrNull) {
            conduitPrefs.getCompletedConduitMissionCount(uidOrNull)
          }
        val overallFloor =
          remember(prompt.completionNonce, uidOrNull) {
            conduitPrefs.getConduitOverallResonanceFloor(uidOrNull)
          }
        val permissionDone =
          remember(prompt.completionNonce, uidOrNull) {
            conduitPrefs.isConduitResonancePermissionCompleted(uidOrNull)
          }
        val requiredSpec =
          remember(mission.requiredShipId, activeCustomSlot) {
            if (mission.requiredShipId == 10) RiftCodex.customShip9Spec
            else RiftCodex.getShipById(mission.requiredShipId)
          }
        val accentCol = Color(mission.accentHex)
        val statusBadgeText =
          when {
            isCompleted -> "REPLAY PRACTICE • NO REWARDS"
            permissionDone -> "RESONANCE PERMISSION COMPLETED"
            liveResonance > LocalPilotPrefs.CONDUIT_OVERALL_FLOOR_MAX && completedCount == LocalPilotPrefs.CONDUIT_MISSIONS.size - 1 ->
              "RESONANCE PERMISSION • 100 FLOOR LOCK"
            liveResonance > LocalPilotPrefs.CONDUIT_OVERALL_FLOOR_MAX ->
              "FLOOR LOCKED • ${((completedCount + 1) * LocalPilotPrefs.CONDUIT_OVERALL_FLOOR_PER_MISSION).coerceAtMost(100)}/100"
            else -> "+10 FLOOR • +2 SHIP FLOOR"
          }
        val statusBadgeCol =
          when {
            isCompleted -> Color(0xFF38BDF8)
            permissionDone || liveResonance > LocalPilotPrefs.CONDUIT_OVERALL_FLOOR_MAX -> Color(0xFFFFD700)
            else -> Color(0xFF00F5D4)
          }

        Column(
          modifier =
            Modifier.fillMaxWidth(0.84f)
              .padding(top = 2.dp, bottom = 4.dp)
              .testTag("overwatch_conduit_mission_brief"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 4.dp else 2.dp),
        ) {
          Text(
            text = "CONDUIT M${String.format(Locale.US, "%02d", mission.missionNumber)}/10 • ${mission.requiredShipName}",
            color = accentCol,
            fontSize = if (isTabletDeck) 9.8.sp else 8.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.6.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = mission.title,
            color = Color.White,
            fontSize = if (isTabletDeck) 12.6.sp else 11.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Box(
            modifier =
              Modifier.cockpitReticleSurface(
                accent = statusBadgeCol,
                isSelected = true,
                drawCornerTicks = false,
                featherAlpha = 0.34f,
              )
                .padding(horizontal = 7.dp, vertical = 1.5.dp)
                .testTag("overwatch_conduit_status_badge"),
          ) {
            Text(
              text = statusBadgeText,
              color = statusBadgeCol,
              fontSize = if (isTabletDeck) 8.4.sp else 7.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          // Live 1:1 Weapon & Required Ship Preview inside the Overwatch aperture
          Box(
            modifier =
              Modifier.fillMaxWidth(0.88f)
                .height(if (isTabletDeck) 84.dp else 56.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, accentCol.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                .testTag("overwatch_conduit_live_weapon_preview"),
          ) {
            HangarOverwatchLiveMiniRift(
              ship = requiredSpec,
              skinId = resolveShipSkin(mission.requiredShipId),
              activeFinisherId = 0,
              activeHaloStyleId = 0,
              primaryArchetypeId = RiftCodex.resolvePrimaryArchetypeForSpec(requiredSpec),
              combatFloorFraction = 0.50f,
              isHeadless = isHeadless,
              modifier = Modifier.fillMaxSize(),
            )
            Text(
              text = "LOCKED HULL: ${mission.requiredShipName} • ${requiredSpec.primaryShortLabel} + ${requiredSpec.secondaryShortLabel}",
              color = Color.White,
              fontSize = if (isTabletDeck) 8.0.sp else 7.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier =
                Modifier.align(Alignment.BottomCenter)
                  .background(Color(0xA6020816), RoundedCornerShape(8.dp))
                  .padding(horizontal = 5.dp, vertical = 1.5.dp),
            )
          }

          // Scrollable Plain-English Mission Briefing & Ship Guide (zero clipping on phones/tablets)
          Column(
            modifier =
              Modifier.fillMaxWidth(0.90f)
                .heightIn(max = if (isTabletDeck) 118.dp else 76.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "MISSION BRIEFING",
              color = Color(0xFF00F5D4),
              fontSize = if (isTabletDeck) 8.8.sp else 8.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              letterSpacing = 0.7.sp,
            )
            Text(
              text = mission.missionBriefing,
              color = Color(0xFFE2E8F0),
              fontSize = if (isTabletDeck) 10.0.sp else 9.2.sp,
              lineHeight = if (isTabletDeck) 13.0.sp else 11.8.sp,
              fontFamily = FontFamily.SansSerif,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "SHIP & ATTACK GUIDE",
              color = accentCol,
              fontSize = if (isTabletDeck) 8.8.sp else 8.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              letterSpacing = 0.7.sp,
              modifier = Modifier.padding(top = 2.dp),
            )
            Text(
              text = mission.shipAttackGuide,
              color = Color(0xFFCBD5E1),
              fontSize = if (isTabletDeck) 9.8.sp else 9.0.sp,
              lineHeight = if (isTabletDeck) 12.6.sp else 11.6.sp,
              fontFamily = FontFamily.SansSerif,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "FLUX TIP: ${mission.fluxTip}",
              color = Color(0xFF93C5FD),
              fontSize = if (isTabletDeck) 9.2.sp else 8.4.sp,
              lineHeight = if (isTabletDeck) 12.0.sp else 11.0.sp,
              fontFamily = FontFamily.SansSerif,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "ACTIVE FLOOR: $overallFloor/100 OVERALL • ZERO PVP RESONANCE RISK",
              color = Color(0xFF34D399),
              fontSize = if (isTabletDeck) 8.4.sp else 7.8.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      is OverwatchCircularPrompt.SyndicateCrestBuilder -> {
        val context = LocalContext.current
        val localPrefs = remember(context) { LocalPilotPrefs(context) }
        val palettes = remember {
          listOf(
            Triple("#0B1528", "#FACC15", "#00F5D4"),
            Triple("#1A070C", "#EF4444", "#F59E0B"),
            Triple("#0F0722", "#E879F9", "#00F5D4"),
            Triple("#051914", "#10B981", "#38BDF8"),
            Triple("#061528", "#38BDF8", "#E0F2FE"),
          )
        }
        var crestDraft by
          remember(prompt.syndicateTag) {
            mutableStateOf(
              localPrefs.getSyndicateCrestJson(prompt.syndicateTag)?.let { raw ->
                runCatching { SyndicateCrestRecipe.fromJson(org.json.JSONObject(raw)) }.getOrNull()
              } ?: RiftVisualForgeState.activeSyndicateCrestRecipe
            )
          }
        Column(
          modifier = Modifier.fillMaxWidth(0.86f).testTag("overwatch_syndicate_crest_builder"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 6.dp else 4.dp),
        ) {
          Text(
            text = "[${prompt.syndicateTag}] SYNDICATE CREST",
            color = Color(0xFF00F5D4),
            fontSize = if (isTabletDeck) 9.4.sp else 8.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
          Canvas(modifier = Modifier.size(if (isTabletDeck) 78.dp else 62.dp)) {
            drawIntoCanvas { canvas ->
              RiftSpriteBaker.drawSyndicateCrestOnCanvas(
                c = canvas.nativeCanvas,
                cx = size.width * 0.5f,
                cy = size.height * 0.5f,
                r = min(size.width, size.height) * 0.44f,
                recipe = crestDraft,
                tagText = prompt.syndicateTag,
              )
            }
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF38BDF8),
                    isSelected = true,
                    drawCornerTicks = false,
                    featherAlpha = 0.36f,
                  )
                  .clickable {
                    crestDraft = crestDraft.copy(shieldShape = (crestDraft.shieldShape + 1) % 4)
                  }
                  .padding(horizontal = 9.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "SHAPE: ${crestDraft.shieldShapeLabel.uppercase(Locale.US)}",
                color = Color.White,
                fontSize = 7.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF00F5D4),
                    isSelected = true,
                    drawCornerTicks = false,
                    featherAlpha = 0.36f,
                  )
                  .clickable {
                    crestDraft = crestDraft.copy(emblemGlyph = (crestDraft.emblemGlyph + 1) % 6)
                  }
                  .padding(horizontal = 9.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "GLYPH: ${crestDraft.emblemGlyphLabel.uppercase(Locale.US)}",
                color = Color.White,
                fontSize = 7.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFFFACC15),
                    isSelected = true,
                    drawCornerTicks = false,
                    featherAlpha = 0.36f,
                  )
                  .clickable {
                    val curIdx = palettes.indexOfFirst { it.second == crestDraft.trimHex }
                    val next = palettes[(curIdx + 1) % palettes.size]
                    crestDraft = crestDraft.copy(primaryHex = next.first, trimHex = next.second, glowHex = next.third)
                  }
                  .padding(horizontal = 9.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text("COLORS", color = Color(0xFFFACC15), fontSize = 7.4.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF00F5D4),
                    isSelected = true,
                    drawCornerTicks = true,
                    featherAlpha = 0.48f,
                  )
                  .clickable {
                    RiftVisualForgeState.updateSyndicateCrest(crestDraft, context)
                    localPrefs.setSyndicateCrestJson(prompt.syndicateTag, crestDraft.toJson().toString())
                    onDismissPrompt()
                  }
                  .padding(horizontal = 11.dp)
                  .testTag("overwatch_crest_save_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text("SAVE CREST", color = Color.White, fontSize = 7.8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF94A3B8),
                    isSelected = false,
                    drawCornerTicks = false,
                    featherAlpha = 0.28f,
                  )
                  .clickable { onDismissPrompt() }
                  .padding(horizontal = 9.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text("CLOSE", color = Color(0xFFCBD5E1), fontSize = 7.6.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
          }
        }
      }

      OverwatchCircularPrompt.RiftFrameDrydock -> {
        OverwatchRiftFrameDrydockView(
          isTabletDeck = isTabletDeck,
          activeCustomSlot = activeCustomSlot,
          activeCustomSlotId = activeCustomSlotId,
          pointBudget = pointBudget.coerceAtLeast(100),
          isCharged = chargedShipId == 10,
          shipSpinDeg = shipSpinDeg,
          fluxOrbitRad = fluxOrbitRad,
          onSaveCustomSlot = onSaveCustomSlot,
          onOpenDrydockStatDial = onOpenDrydockStatDial,
          onOpenFrameRenamePrompt = onOpenFrameRenamePrompt,
          onOpenWeaponInspect = onOpenWeaponInspect,
          onChargeRiftFrame = { onChargeShip(10) },
        )
      }

      is OverwatchCircularPrompt.FrameSlotRename -> {
        val keyboardController = LocalSoftwareKeyboardController.current
        Column(
          modifier = Modifier.fillMaxWidth(0.84f).testTag("overwatch_frame_rename_overlay"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 7.dp else 5.dp),
        ) {
          Text(
            text = "RIFT FRAME CALLSIGN // ${prompt.slotId.uppercase(Locale.US)}",
            color = Color(0xFF00F5D4),
            fontSize = if (isTabletDeck) 9.2.sp else 8.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
          )
          Box(
            modifier =
              Modifier.fillMaxWidth(0.88f)
                .height(42.dp)
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.50f,
                )
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (frameRenameDraft.isBlank()) {
              Text(
                text = prompt.slotId.uppercase(Locale.US),
                color = Color(0xFF94A3B8),
                fontSize = 9.8.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
              )
            }
            BasicTextField(
              value = frameRenameDraft,
              onValueChange = { onFrameRenameDraftChange(it.take(18)) },
              singleLine = true,
              cursorBrush = SolidColor(Color(0xFF00F5D4)),
              textStyle =
                TextStyle(
                  color = Color.White,
                  fontSize = 10.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                ),
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
              keyboardActions =
                KeyboardActions(
                  onDone = {
                    keyboardController?.hide()
                    onSaveFrameSlotRename(frameRenameDraft)
                  }
                ),
              modifier = Modifier.fillMaxWidth().testTag("overwatch_frame_rename_input"),
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF00F5D4),
                    isSelected = true,
                    drawCornerTicks = true,
                    featherAlpha = 0.48f,
                  )
                  .clickable {
                    keyboardController?.hide()
                    onSaveFrameSlotRename(frameRenameDraft)
                  }
                  .padding(horizontal = 14.dp)
                  .testTag("overwatch_frame_rename_save"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "SAVE NAME",
                color = Color.White,
                fontSize = 8.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF94A3B8),
                    isSelected = false,
                    drawCornerTicks = false,
                    featherAlpha = 0.28f,
                  )
                  .clickable {
                    keyboardController?.hide()
                    onDismissPrompt()
                  }
                  .padding(horizontal = 12.dp)
                  .testTag("overwatch_frame_rename_cancel"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "CANCEL",
                color = Color(0xFFCBD5E1),
                fontSize = 8.2.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
        }
      }

      is OverwatchCircularPrompt.SquadronTagRename -> {
        val keyboardController = LocalSoftwareKeyboardController.current
        val cleanPreview =
          squadronTagRenameDraft.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(12)
        val isRejected = cleanPreview.isNotBlank() && UgcModeration.containsProfanity(cleanPreview)
        Column(
          modifier = Modifier.fillMaxWidth(0.84f).testTag("overwatch_squadron_rename_overlay"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 7.dp else 5.dp),
        ) {
          Text(
            text = "SQUADRON FORMATION TAG",
            color = Color(0xFFFFD700),
            fontSize = if (isTabletDeck) 9.2.sp else 8.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
          )
          Box(
            modifier =
              Modifier.fillMaxWidth(0.88f)
                .height(48.dp)
                .cockpitReticleSurface(
                  accent = if (isRejected) Color(0xFFFB7185) else Color(0xFFFFD700),
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.50f,
                )
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (squadronTagRenameDraft.isBlank()) {
              Text(
                text = prompt.initialTag.ifBlank { "SQUADRON TAG" },
                color = Color(0xFF94A3B8),
                fontSize = 9.8.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
              )
            }
            BasicTextField(
              value = squadronTagRenameDraft,
              onValueChange = { onSquadronTagRenameDraftChange(it.take(12)) },
              singleLine = true,
              cursorBrush = SolidColor(Color(0xFFFFD700)),
              textStyle =
                TextStyle(
                  color = Color.White,
                  fontSize = 10.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                ),
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
              keyboardActions =
                KeyboardActions(
                  onDone = {
                    keyboardController?.hide()
                    onSaveSquadronTagRename(squadronTagRenameDraft)
                  }
                ),
              modifier = Modifier.fillMaxWidth().testTag("overwatch_squadron_rename_input"),
            )
          }
          if (isRejected) {
            Text(
              text = "TAG REJECTED BY SAFETY FILTER",
              color = Color(0xFFFB7185),
              fontSize = 7.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFFFFD700),
                    isSelected = cleanPreview.length >= 2 && !isRejected,
                    drawCornerTicks = true,
                    featherAlpha = 0.48f,
                  )
                  .clickable(enabled = cleanPreview.length >= 2 && !isRejected) {
                    keyboardController?.hide()
                    onSaveSquadronTagRename(squadronTagRenameDraft)
                  }
                  .padding(horizontal = 14.dp)
                  .testTag("overwatch_squadron_rename_save"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "SAVE TAG",
                color = Color.White,
                fontSize = 8.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = Color(0xFF94A3B8),
                    isSelected = false,
                    drawCornerTicks = false,
                    featherAlpha = 0.28f,
                  )
                  .clickable {
                    keyboardController?.hide()
                    onDismissPrompt()
                  }
                  .padding(horizontal = 12.dp)
                  .testTag("overwatch_squadron_rename_cancel"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "CANCEL",
                color = Color(0xFFCBD5E1),
                fontSize = 8.2.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
        }
      }

      is OverwatchCircularPrompt.SliderWorkbench -> {
        OverwatchSliderWorkbenchView(
          prompt = prompt,
          isTabletDeck = isTabletDeck,
          onDismissPrompt = onDismissPrompt,
        )
      }
    }
  }
}

@Composable
private fun OverwatchRiftFrameDrydockView(
  isTabletDeck: Boolean,
  activeCustomSlot: CustomShipLoadoutSlot,
  activeCustomSlotId: String,
  pointBudget: Int,
  isCharged: Boolean,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  onSaveCustomSlot: (CustomShipLoadoutSlot) -> Unit,
  onOpenDrydockStatDial: (OverwatchCircularPrompt.SliderWorkbench) -> Unit,
  onOpenFrameRenamePrompt: () -> Unit,
  onOpenWeaponInspect: (Boolean, String, Int, Boolean) -> Unit,
  @Suppress("UNUSED_PARAMETER") onChargeRiftFrame: () -> Unit,
) {
  val effectiveBudget = pointBudget.coerceAtLeast(100)
  val usedPoints = activeCustomSlot.totalAllocatedPoints()
  val budgetFrac = (usedPoints.toFloat() / effectiveBudget.toFloat()).coerceIn(0f, 1f)
  val primaryOpt =
    remember(activeCustomSlot.primaryArchetype) {
      CustomShipLoadoutSlot.PRIMARY_OPTIONS.firstOrNull {
        it.id.equals(activeCustomSlot.primaryArchetype, ignoreCase = true)
      } ?: CustomShipLoadoutSlot.PRIMARY_OPTIONS.first()
    }
  val secondaryOpt =
    remember(activeCustomSlot.secondaryType, RiftSpriteBaker.customShip9Version) {
      CustomShipLoadoutSlot.getAllAvailableSecondaryOptions().firstOrNull {
        it.id.equals(activeCustomSlot.secondaryType, ignoreCase = true)
      } ?: CustomShipLoadoutSlot.getAllAvailableSecondaryOptions().first()
    }
  val primaryBmp =
    remember(primaryOpt.id, RiftSpriteBaker.spriteVisualRevision) {
      RiftSpriteBaker.getPrimaryWeaponIconBitmap(primaryOpt.id).asImageBitmap()
    }
  val secondaryBmp =
    remember(secondaryOpt.id, RiftSpriteBaker.spriteVisualRevision) {
      RiftSpriteBaker.getSecondaryAbilityIconBitmap(secondaryOpt.id).asImageBitmap()
    }

  val displayTitle =
    remember(activeCustomSlotId, activeCustomSlot.customName) {
      val cleanCustom = activeCustomSlot.customName.trim()
      if (cleanCustom.isNotBlank() && !cleanCustom.equals(activeCustomSlotId, ignoreCase = true)) {
        "${activeCustomSlotId.uppercase(Locale.US)} • ${cleanCustom.uppercase(Locale.US)}"
      } else {
        activeCustomSlotId.uppercase(Locale.US)
      }
    }

  fun openHullStatDial(
    statKey: String,
    title: String,
    accentHex: Long,
    currentPts: Int,
    otherPts: Int,
    unitFormatter: (Int) -> String,
    applyPts: (Int) -> CustomShipLoadoutSlot,
  ) {
    val maxAllowed = (effectiveBudget - otherPts).coerceIn(0, 30)
    val presets =
      listOf(0, 10, 20, maxAllowed)
        .distinct()
        .filter { it <= maxAllowed }
        .map { p -> (if (p == maxAllowed && p > 0) "MAX ($p)" else "${p}P") to p.toFloat() }
    onOpenDrydockStatDial(
      OverwatchCircularPrompt.SliderWorkbench(
        key = "drydock_$statKey",
        title = title,
        subtitle = "ALLOCATE 0..$maxAllowed PTS (BUDGET $effectiveBudget)",
        currentValue = currentPts.coerceIn(0, maxAllowed).toFloat(),
        minValue = 0f,
        maxValue = maxAllowed.coerceAtLeast(1).toFloat(),
        stepSize = 1f,
        defaultValue = 10f.coerceAtMost(maxAllowed.toFloat()),
        accentHex = accentHex,
        presets = presets,
        hideInnerDone = true,
        valueFormatter = { v ->
          val pts = v.roundToInt().coerceIn(0, maxAllowed)
          "${unitFormatter(pts)} (${pts}P)"
        },
        onValueChange = { v ->
          val nextPts = v.roundToInt().coerceIn(0, maxAllowed)
          onSaveCustomSlot(applyPts(nextPts).clampToPointBudget(effectiveBudget))
        },
      )
    )
  }

  val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 5f) }
  val drydockRingStops =
    remember {
      arrayOf(
        0f to Color(0xFF00F5D4),
        0.5f to Color(0xFF38BDF8),
        1f to Color(0xFFFFD700),
      )
    }
  val socketWidth = if (isTabletDeck) 94.dp else 84.dp

  Column(
    modifier =
      Modifier.fillMaxWidth(0.90f)
        .padding(top = 2.dp, bottom = 6.dp)
        .testTag("overwatch_rift_frame_drydock"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    // 1. Top Slot Identity + 100-Point Budget Readout (>= 48dp touch target, chord-safe)
    Row(
      modifier =
        Modifier.fillMaxWidth(0.84f)
          .heightIn(min = 48.dp)
          .minimumInteractiveComponentSize()
          .cockpitReticleSurface(
            accent = Color(0xFF00F5D4),
            isSelected = true,
            drawCornerTicks = false,
            featherAlpha = 0.34f,
          )
          .clickable { onOpenFrameRenamePrompt() }
          .padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
      Text(
        text = displayTitle,
        color = Color.White,
        fontSize = if (isTabletDeck) 10.6.sp else 9.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
      Text(
        text = "$usedPoints/$effectiveBudget PTS",
        color = if (usedPoints >= effectiveBudget) Color(0xFFFFD700) else Color(0xFF00F5D4),
        fontSize = if (isTabletDeck) 10.4.sp else 9.6.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        softWrap = false,
        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
    }

    // 2. Central Drydock Row: [PRIMARY MOUNT]  (Ship #10 + 100-Pt Ring)  [SECONDARY / BUFF]
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      val priBorderCol = Color(0xFF38BDF8)
      Column(
        modifier =
          Modifier.width(socketWidth)
            .heightIn(min = 48.dp)
            .minimumInteractiveComponentSize()
            .cockpitReticleSurface(
              accent = priBorderCol,
              isSelected = true,
              drawCornerTicks = true,
              featherAlpha = 0.40f,
            )
            .clickable { onOpenWeaponInspect(true, primaryOpt.id, 10, true) }
            .padding(horizontal = 5.dp, vertical = 4.dp)
            .testTag("overwatch_drydock_primary_socket"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.5.dp),
      ) {
        Text(
          text = "PRIMARY >",
          color = priBorderCol,
          fontSize = 8.4.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Image(
          bitmap = primaryBmp,
          contentDescription = primaryOpt.title,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(if (isTabletDeck) 26.dp else 22.dp),
        )
        Text(
          text = primaryOpt.shortLabel.uppercase(Locale.US),
          color = Color.White,
          fontSize = 9.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = "${primaryOpt.pointCost} PTS",
          color = Color(0xFF00F5D4),
          fontSize = 8.4.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }

      Box(
        modifier =
          Modifier.size(if (isTabletDeck) 72.dp else 62.dp)
            .drawBehind {
              val r = size.minDimension * 0.47f
              val arcTopLeft = Offset(center.x - r, center.y - r)
              val arcSize = Size(r * 2f, r * 2f)
              drawArc(
                color = Color(0x441E293B),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 3.0.dp.toPx(), cap = StrokeCap.Round),
              )
              drawArc(
                brush = Brush.sweepGradient(colorStops = drydockRingStops, center = center),
                startAngle = 135f,
                sweepAngle = 270f * budgetFrac,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
              )
            },
        contentAlignment = Alignment.Center,
      ) {
        Spinning25dShipWithOrbitingFlux(
          shipId = 10,
          shipSpinDeg = shipSpinDeg,
          fluxOrbitRad = fluxOrbitRad,
          isCharged = isCharged,
          isBestShip = false,
          isSelected = true,
          sizeDp = if (isTabletDeck) 50.dp else 44.dp,
        )
      }

      val secBorderCol = Color(0xFFC084FC)
      Column(
        modifier =
          Modifier.width(socketWidth)
            .heightIn(min = 48.dp)
            .minimumInteractiveComponentSize()
            .cockpitReticleSurface(
              accent = secBorderCol,
              isSelected = true,
              drawCornerTicks = true,
              featherAlpha = 0.40f,
            )
            .clickable { onOpenWeaponInspect(false, secondaryOpt.id, 10, true) }
            .padding(horizontal = 5.dp, vertical = 4.dp)
            .testTag("overwatch_drydock_secondary_socket"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.5.dp),
      ) {
        Text(
          text = "SECONDARY >",
          color = secBorderCol,
          fontSize = 8.4.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Image(
          bitmap = secondaryBmp,
          contentDescription = secondaryOpt.title,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(if (isTabletDeck) 26.dp else 22.dp),
        )
        Text(
          text = secondaryOpt.shortLabel.uppercase(Locale.US),
          color = Color.White,
          fontSize = 9.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = "${secondaryOpt.pointCost} PTS",
          color = Color(0xFFC084FC),
          fontSize = 8.4.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }

    // 3. Five Large Tappable Stat Allocation Buttons (Open Pure 270-Degree Radial Dial in Overwatch)
    val baseWeaponPts = activeCustomSlot.primaryPointCost() + activeCustomSlot.secondaryPointCost()
    Column(
      modifier = Modifier.fillMaxWidth(0.96f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        HangarStatTileButton(
          modifier = Modifier.weight(1f),
          label = "MAX FLUX",
          value = "${RiftCodex.computeMaxFlux(activeCustomSlot.maxFluxPts).toInt()}",
          pointsText = "${activeCustomSlot.maxFluxPts} PTS",
          accent = Color(0xFF38BDF8),
          testTag = "drydock_stat_btn_flux",
          onClick = {
            openHullStatDial(
              statKey = "flux",
              title = "MAX FLUX",
              accentHex = 0xFF38BDF8L,
              currentPts = activeCustomSlot.maxFluxPts,
              otherPts =
                baseWeaponPts +
                  activeCustomSlot.rechargePts +
                  activeCustomSlot.speedPts +
                  activeCustomSlot.thrustPts +
                  activeCustomSlot.turnPts,
              unitFormatter = { pts -> "${RiftCodex.computeMaxFlux(pts).toInt()}" },
              applyPts = { pts -> activeCustomSlot.copy(slotId = activeCustomSlotId, maxFluxPts = pts) },
            )
          },
        )
        HangarStatTileButton(
          modifier = Modifier.weight(1f),
          label = "REGEN",
          value = "+${RiftCodex.computeRecharge(activeCustomSlot.rechargePts).toInt()}/s",
          pointsText = "${activeCustomSlot.rechargePts} PTS",
          accent = Color(0xFF00F5D4),
          testTag = "drydock_stat_btn_regen",
          onClick = {
            openHullStatDial(
              statKey = "regen",
              title = "FLUX REGEN",
              accentHex = 0xFF00F5D4L,
              currentPts = activeCustomSlot.rechargePts,
              otherPts =
                baseWeaponPts +
                  activeCustomSlot.maxFluxPts +
                  activeCustomSlot.speedPts +
                  activeCustomSlot.thrustPts +
                  activeCustomSlot.turnPts,
              unitFormatter = { pts -> "+${RiftCodex.computeRecharge(pts).toInt()}/s" },
              applyPts = { pts -> activeCustomSlot.copy(slotId = activeCustomSlotId, rechargePts = pts) },
            )
          },
        )
        HangarStatTileButton(
          modifier = Modifier.weight(1f),
          label = "MAX SPD",
          value = "${RiftCodex.computeTopSpeed(activeCustomSlot.speedPts).toInt()} px/s",
          pointsText = "${activeCustomSlot.speedPts} PTS",
          accent = Color(0xFFFFD700),
          testTag = "drydock_stat_btn_speed",
          onClick = {
            openHullStatDial(
              statKey = "speed",
              title = "MAX SPEED",
              accentHex = 0xFFFFD700L,
              currentPts = activeCustomSlot.speedPts,
              otherPts =
                baseWeaponPts +
                  activeCustomSlot.maxFluxPts +
                  activeCustomSlot.rechargePts +
                  activeCustomSlot.thrustPts +
                  activeCustomSlot.turnPts,
              unitFormatter = { pts -> "${RiftCodex.computeTopSpeed(pts).toInt()} px/s" },
              applyPts = { pts -> activeCustomSlot.copy(slotId = activeCustomSlotId, speedPts = pts) },
            )
          },
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(0.76f).align(Alignment.CenterHorizontally),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        HangarStatTileButton(
          modifier = Modifier.weight(1f),
          label = "THRUST",
          value = "${RiftCodex.computeThrust(activeCustomSlot.thrustPts).toInt()}",
          pointsText = "${activeCustomSlot.thrustPts} PTS",
          accent = Color(0xFF34D399),
          testTag = "drydock_stat_btn_thrust",
          onClick = {
            openHullStatDial(
              statKey = "thrust",
              title = "THRUST",
              accentHex = 0xFF34D399L,
              currentPts = activeCustomSlot.thrustPts,
              otherPts =
                baseWeaponPts +
                  activeCustomSlot.maxFluxPts +
                  activeCustomSlot.rechargePts +
                  activeCustomSlot.speedPts +
                  activeCustomSlot.turnPts,
              unitFormatter = { pts -> "${RiftCodex.computeThrust(pts).toInt()}" },
              applyPts = { pts -> activeCustomSlot.copy(slotId = activeCustomSlotId, thrustPts = pts) },
            )
          },
        )
        HangarStatTileButton(
          modifier = Modifier.weight(1f),
          label = "TURN",
          value = "${String.format(Locale.US, "%.1f", RiftCodex.computeTurnRate(activeCustomSlot.turnPts))} r/s",
          pointsText = "${activeCustomSlot.turnPts} PTS",
          accent = Color(0xFFC084FC),
          testTag = "drydock_stat_btn_turn",
          onClick = {
            openHullStatDial(
              statKey = "turn",
              title = "TURN RATE",
              accentHex = 0xFFC084FCL,
              currentPts = activeCustomSlot.turnPts,
              otherPts =
                baseWeaponPts +
                  activeCustomSlot.maxFluxPts +
                  activeCustomSlot.rechargePts +
                  activeCustomSlot.speedPts +
                  activeCustomSlot.thrustPts,
              unitFormatter = { pts -> "${String.format(Locale.US, "%.1f", RiftCodex.computeTurnRate(pts))} r/s" },
              applyPts = { pts -> activeCustomSlot.copy(slotId = activeCustomSlotId, turnPts = pts) },
            )
          },
        )
      }
    }
  }
}

@Composable
private fun OverwatchSliderWorkbenchView(
  prompt: OverwatchCircularPrompt.SliderWorkbench,
  isTabletDeck: Boolean,
  onDismissPrompt: () -> Unit,
) {
  val accent = Color(prompt.accentHex)
  val safeMin = prompt.minValue
  val safeMax = prompt.maxValue.coerceAtLeast(safeMin + 0.0001f)
  val span = safeMax - safeMin
  var liveVal by remember(prompt.key) { mutableFloatStateOf(prompt.currentValue.coerceIn(safeMin, safeMax)) }

  fun snapAndCommit(rawFrac: Float) {
    val clampedFrac = rawFrac.coerceIn(0f, 1f)
    val rawValue = safeMin + clampedFrac * span
    val snapped =
      if (prompt.stepSize > 0.0001f) {
        val steps = ((rawValue - safeMin) / prompt.stepSize).roundToInt()
        (safeMin + steps * prompt.stepSize).coerceIn(safeMin, safeMax)
      } else {
        rawValue.coerceIn(safeMin, safeMax)
      }
    liveVal = snapped
    prompt.onValueChange(snapped)
  }

  fun angleOffsetToFraction(pos: Offset, boxSize: IntSize): Float {
    val cx = boxSize.width * 0.5f
    val cy = boxSize.height * 0.5f
    val deg = Math.toDegrees(atan2((pos.y - cy).toDouble(), (pos.x - cx).toDouble())).toFloat()
    val shifted = ((deg - 135f) % 360f + 360f) % 360f
    return when {
      shifted <= 270f -> (shifted / 270f).coerceIn(0f, 1f)
      shifted < 315f -> 1f
      else -> 0f
    }
  }

  val formattedValue =
    remember(liveVal, prompt.key, prompt.unitSuffix) {
      prompt.valueFormatter?.invoke(liveVal)
        ?: run {
          val isWhole = prompt.stepSize >= 1f && abs(liveVal - liveVal.roundToInt()) < 0.01f
          val numStr =
            if (isWhole) "${liveVal.roundToInt()}"
            else String.format(Locale.US, "%.2f", liveVal)
          if (prompt.unitSuffix.isNotBlank()) "$numStr${prompt.unitSuffix}" else numStr
        }
    }
  val normFrac = ((liveVal - safeMin) / span).coerceIn(0f, 1f)
  var dialBoxSize by remember { mutableStateOf(IntSize.Zero) }

  Column(
    modifier = Modifier.fillMaxWidth(0.88f).testTag("overwatch_slider_workbench"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(if (isTabletDeck) 6.dp else 4.dp),
  ) {
    Text(
      text = prompt.title.uppercase(Locale.US),
      color = accent,
      fontSize = if (isTabletDeck) 10.6.sp else 9.6.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = prompt.subtitle,
      color = Color(0xFFCBD5E1),
      fontSize = if (isTabletDeck) 8.6.sp else 8.0.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )

    // Pure Radial 270-Degree Circular Cockpit Dial (no redundant straight horizontal bar)
    Box(
      modifier =
        Modifier.size(if (isTabletDeck) 136.dp else 118.dp)
          .onGloballyPositioned { dialBoxSize = it.size }
          .pointerInput(prompt.key) {
            detectTapGestures { pos ->
              if (dialBoxSize.width > 8) snapAndCommit(angleOffsetToFraction(pos, dialBoxSize))
            }
          }
          .pointerInput(prompt.key) {
            detectDragGestures { change, _ ->
              change.consume()
              if (dialBoxSize.width > 8) snapAndCommit(angleOffsetToFraction(change.position, dialBoxSize))
            }
          }
          .testTag("overwatch_slider_arc_dial"),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val r = size.minDimension * 0.42f
        val topLeft = Offset(center.x - r, center.y - r)
        val arcSize = Size(r * 2f, r * 2f)
        drawCircle(
          brush =
            Brush.radialGradient(
              colorStops =
                arrayOf(
                  0.00f to accent.copy(alpha = 0.16f),
                  0.65f to Color(0x36020814),
                  1.00f to Color.Transparent,
                ),
              center = center,
              radius = r * 1.18f,
            ),
          radius = r * 1.18f,
          center = center,
        )
        // Radial cockpit tick marks around outer arc
        for (i in 0..12) {
          val frac = i / 12f
          val rad = Math.toRadians(135.0 + 270.0 * frac).toFloat()
          val innerR = r + 5.dp.toPx()
          val outerR = r + (if (i % 3 == 0) 9.5.dp else 7.dp).toPx()
          drawLine(
            color = if (frac <= normFrac + 0.01f) accent.copy(alpha = 0.85f) else Color(0x55475569),
            start = Offset(center.x + cos(rad) * innerR, center.y + sin(rad) * innerR),
            end = Offset(center.x + cos(rad) * outerR, center.y + sin(rad) * outerR),
            strokeWidth = (if (i % 3 == 0) 1.5.dp else 1.0.dp).toPx(),
            cap = StrokeCap.Round,
          )
        }
        drawArc(
          color = Color(0x661E293B),
          startAngle = 135f,
          sweepAngle = 270f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
          brush =
            Brush.sweepGradient(
              0f to accent.copy(alpha = 0.72f),
              0.5f to accent,
              1f to Color(0xFFFFD700),
              center = center,
            ),
          startAngle = 135f,
          sweepAngle = 270f * normFrac,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = 7.2.dp.toPx(), cap = StrokeCap.Round),
        )
        val knobRad = Math.toRadians((135.0 + 270.0 * normFrac)).toFloat()
        val knobCenter = Offset(center.x + cos(knobRad) * r, center.y + sin(knobRad) * r)
        drawCircle(color = accent.copy(alpha = 0.40f), radius = 9.dp.toPx(), center = knobCenter)
        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = knobCenter)
      }
      Text(
        text = formattedValue,
        color = Color.White,
        fontSize = if (isTabletDeck) 16.sp else 14.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
    }

    // Borderless Glowing Reticle Preset Nodes
    if (prompt.presets.isNotEmpty()) {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        prompt.presets.forEach { (presetLabel, presetVal) ->
          val isSelected = abs(liveVal - presetVal) <= (prompt.stepSize * 0.45f).coerceAtLeast(0.01f)
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .height(48.dp)
                .cockpitReticleSurface(
                  accent = accent,
                  isSelected = isSelected,
                  drawCornerTicks = false,
                  featherAlpha = if (isSelected) 0.44f else 0.16f,
                )
                .clickable {
                  liveVal = presetVal.coerceIn(safeMin, safeMax)
                  prompt.onValueChange(liveVal)
                }
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (isSelected) "< $presetLabel >" else presetLabel,
              color = if (isSelected) Color.White else Color(0xFF7C93B0),
              fontSize = 8.6.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }
        }
      }
    }

    // Borderless Reticle Reset Default + Done Actions (>= 48.dp targets)
    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(48.dp)
            .cockpitReticleSurface(
              accent = Color(0xFFFACC15),
              isSelected = true,
              drawCornerTicks = false,
              featherAlpha = 0.36f,
            )
            .clickable {
              liveVal = prompt.defaultValue.coerceIn(safeMin, safeMax)
              prompt.onValueChange(liveVal)
            }
            .padding(horizontal = 10.dp)
            .testTag("overwatch_slider_reset_default"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "RESET DEFAULT",
          color = Color(0xFFFACC15),
          fontSize = 8.4.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
        )
      }
      if (!prompt.hideInnerDone) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(48.dp)
              .cockpitReticleSurface(
                accent = accent,
                isSelected = true,
                drawCornerTicks = true,
                featherAlpha = 0.48f,
              )
              .clickable { onDismissPrompt() }
              .padding(horizontal = 14.dp)
              .testTag("overwatch_slider_done_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "< DONE >",
            color = Color.White,
            fontSize = 8.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
      }
    }
  }
}

@Composable
private fun HangarStatTileButton(
  modifier: Modifier = Modifier,
  label: String,
  value: String,
  pointsText: String? = null,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 5f) }
  Column(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .minimumInteractiveComponentSize()
        .cockpitReticleSurface(
          accent = accent,
          isSelected = true,
          drawCornerTicks = false,
          featherAlpha = 0.28f,
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 5.dp, vertical = 3.dp)
        .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
  ) {
    Text(
      text = "$label >",
      color = Color(0xFFCBD5E1),
      fontSize = 9.0.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
    )
    Text(
      text = value,
      color = accent,
      fontSize = 11.0.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
    )
    if (!pointsText.isNullOrBlank()) {
      Text(
        text = pointsText,
        color = Color(0xFF94A3B8),
        fontSize = 8.8.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
    }
  }
}

private fun resolveWeaponOwnerHullName(isPrimary: Boolean, weaponId: String): String {
  val norm = weaponId.trim().uppercase(Locale.US)
  return if (isPrimary) {
    when (norm) {
      "SNIPER_RAIL" -> "PULSAR"
      "HEAVY_PLASMA" -> "QUASAR"
      "PARALLEL_AUTOCANNON" -> "ORION"
      "NANITE_SWARM", "ION_NEEDLER" -> "UMBRA"
      "TRI_PRISM" -> "SOLARIS"
      "TWIN_SCATTER" -> "MANTA"
      "ANGLED_PULSE" -> "ECLIPSE"
      else -> "RIFT FRAME"
    }
  } else {
    when (norm) {
      "PHASE_DASH" -> "PULSAR"
      "SIEGE" -> "QUASAR"
      "NATIVE_MULTI" -> "ORION"
      "CLOAK_EMP" -> "UMBRA"
      "FLUX_REGEN_AOE" -> "SOLARIS"
      "MINE" -> "MANTA"
      "INTERDICTOR_DOME" -> "ECLIPSE"
      else -> "RIFT FRAME"
    }
  }
}

@Composable
private fun OverwatchCompareWorkbenchView(
  initialTab: Int,
  chargedShipId: Int,
  activeShipId: Int,
  activeCustomSlotName: String,
  compareShipIds: List<Int>,
  comparePrimaryIds: List<String>,
  compareSecondaryIds: List<String>,
  resolveShipSkin: (Int) -> Int,
  onToggleCompareShip: (Int) -> Unit,
  onToggleCompareWeapon: (Boolean, String) -> Unit,
  onLaunchShipCompare: (Int, Int) -> Unit,
  onLaunchWeaponCompare: (Boolean, String, String) -> Unit,
) {
  val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 5f) }
  var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
  val allShips = remember(RiftSpriteBaker.customShip9Version) { RiftCodex.getAllTenShips() }
  val primaryOptions = remember { CustomShipLoadoutSlot.PRIMARY_OPTIONS }
  val secondaryOptions =
    remember(RiftSpriteBaker.customShip9Version) {
      CustomShipLoadoutSlot.getAllAvailableSecondaryOptions()
    }

  val selectedCount =
    when (activeTab) {
      0 -> compareShipIds.size
      1 -> comparePrimaryIds.size
      else -> compareSecondaryIds.size
    }
  val isReady = selectedCount >= 2
  val launchLabel =
    if (isReady) {
      when (activeTab) {
        0 -> "COMPARE SHIPS >>"
        1 -> "COMPARE PRIMARIES >>"
        else -> "COMPARE SECONDARIES >>"
      }
    } else {
      "SELECT 2 TO COMPARE ($selectedCount/2)"
    }
  val quickVsTargetShipId =
    if (compareShipIds.size == 1 && compareShipIds[0] in 1..10 && compareShipIds[0] != chargedShipId) {
      compareShipIds[0]
    } else {
      activeShipId
    }
  val showQuickVsCharged =
    activeTab == 0 &&
      chargedShipId in 1..10 &&
      quickVsTargetShipId in 1..10 &&
      chargedShipId != quickVsTargetShipId

  Column(
    modifier =
      Modifier.fillMaxSize()
        .padding(horizontal = 24.dp, vertical = 22.dp)
        .testTag("overwatch_compare_workbench"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    // 1. Top Compare Launch Bar + 1-Tap VS CHARGED Quick-Compare (ABOVE the 3 tabs, >= 48.dp)
    Row(
      modifier = Modifier.fillMaxWidth(0.92f),
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.weight(1f)
            .height(48.dp)
            .minimumInteractiveComponentSize()
            .cockpitReticleSurface(
              accent = if (isReady) Color(0xFFFFD700) else Color(0xFF38BDF8),
              isSelected = isReady,
              drawCornerTicks = isReady,
              featherAlpha = if (isReady) 0.56f else 0.24f,
            )
            .clickable(enabled = isReady) {
              when (activeTab) {
                0 -> if (compareShipIds.size >= 2) onLaunchShipCompare(compareShipIds[0], compareShipIds[1])
                1 -> if (comparePrimaryIds.size >= 2) onLaunchWeaponCompare(true, comparePrimaryIds[0], comparePrimaryIds[1])
                else ->
                  if (compareSecondaryIds.size >= 2) {
                    onLaunchWeaponCompare(false, compareSecondaryIds[0], compareSecondaryIds[1])
                  }
              }
            }
            .padding(horizontal = 8.dp)
            .testTag("overwatch_compare_launch_btn"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = launchLabel,
          color = if (isReady) Color(0xFFFFD700) else Color(0xFF94A3B8),
          fontSize = 9.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 0.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
      if (showQuickVsCharged) {
        Box(
          modifier =
            Modifier.height(48.dp)
              .minimumInteractiveComponentSize()
              .cockpitReticleSurface(
                accent = Color(0xFF00F5D4),
                isSelected = true,
                drawCornerTicks = true,
                featherAlpha = 0.56f,
              )
              .clickable { onLaunchShipCompare(chargedShipId, quickVsTargetShipId) }
              .padding(horizontal = 10.dp)
              .testTag("overwatch_compare_vs_charged_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "VS CHARGED",
            color = Color(0xFF00F5D4),
            fontSize = 9.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      }
    }

    // 2. 3 Category Tabs (SHIPS / PRIMARY / SECONDARY, >= 48.dp height, 9.4.sp bold monospace)
    val tabs =
      remember {
        listOf(
          Triple(0, "SHIPS", "overwatch_compare_tab_ships"),
          Triple(1, "PRIMARY", "overwatch_compare_tab_primary"),
          Triple(2, "SECONDARY", "overwatch_compare_tab_secondary"),
        )
      }
    Row(
      modifier = Modifier.fillMaxWidth(0.92f),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      tabs.forEach { (tabIdx, label, tag) ->
        val isSel = activeTab == tabIdx
        val tabAccent =
          when (tabIdx) {
            0 -> Color(0xFF00F5D4)
            1 -> Color(0xFF38BDF8)
            else -> Color(0xFFC084FC)
          }
        Box(
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .minimumInteractiveComponentSize()
              .cockpitReticleSurface(
                accent = if (isSel) tabAccent else Color(0xFF64748B),
                isSelected = isSel,
                drawCornerTicks = isSel,
                featherAlpha = if (isSel) 0.44f else 0.12f,
              )
              .clickable { activeTab = tabIdx }
              .testTag(tag),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            color = if (isSel) tabAccent else Color(0xFFCBD5E1),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      }
    }

    // 3. Scrollable 2-Column Visual Picker List (inset inside circular chord with zero bezel clipping)
    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth(0.92f)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      when (activeTab) {
        0 -> {
          val shipRows = remember(allShips) { allShips.chunked(2) }
          shipRows.forEach { rowShips ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              rowShips.forEach { ship ->
                val slotIdx = compareShipIds.indexOf(ship.id)
                val isPicked = slotIdx >= 0
                val skinId = resolveShipSkin(ship.id)
                val shipBmp =
                  remember(ship.id, skinId, RiftSpriteBaker.spriteVisualRevision, RiftSpriteBaker.customShip9Version) {
                    RiftSpriteBaker.getShipSprite(ship.id, isAllied = true, isHitFlashing = false, trimStyleOverride = skinId)
                      .asImageBitmap()
                  }
                val shipTitle =
                  if (ship.id == 10) {
                    activeCustomSlotName.trim().takeIf { it.isNotBlank() }?.uppercase(Locale.US) ?: "RIFT FRAME"
                  } else {
                    ship.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
                  }
                val tileAccent =
                  when (slotIdx) {
                    0 -> Color(0xFF00F5D4)
                    1 -> Color(0xFFFFD700)
                    else -> Color(0xFF64748B)
                  }
                Row(
                  modifier =
                    Modifier.weight(1f)
                      .height(48.dp)
                      .minimumInteractiveComponentSize()
                      .cockpitReticleSurface(
                        accent = tileAccent,
                        isSelected = isPicked,
                        drawCornerTicks = isPicked,
                        featherAlpha = if (isPicked) 0.46f else 0.12f,
                      )
                      .clickable { onToggleCompareShip(ship.id) }
                      .padding(horizontal = 6.dp, vertical = 3.dp)
                      .testTag("overwatch_compare_pick_ship_${ship.id}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Image(
                    bitmap = shipBmp,
                    contentDescription = shipTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp),
                  )
                  Text(
                    text = shipTitle,
                    color = if (isPicked) Color.White else Color(0xFFE2E8F0),
                    fontSize = 9.2.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                  )
                  if (isPicked) {
                    Text(
                      text = "${slotIdx + 1}",
                      color = tileAccent,
                      fontSize = 10.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                  }
                }
              }
              if (rowShips.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
        1 -> {
          val priRows = remember(primaryOptions) { primaryOptions.chunked(2) }
          priRows.forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              rowItems.forEach { pri ->
                val slotIdx = comparePrimaryIds.indexOfFirst { it.equals(pri.id, ignoreCase = true) }
                val isPicked = slotIdx >= 0
                val iconBmp =
                  remember(pri.id, RiftSpriteBaker.spriteVisualRevision) {
                    RiftSpriteBaker.getPrimaryWeaponIconBitmap(pri.id).asImageBitmap()
                  }
                val ownerName = remember(pri.id) { resolveWeaponOwnerHullName(true, pri.id) }
                val tileAccent =
                  when (slotIdx) {
                    0 -> Color(0xFF00F5D4)
                    1 -> Color(0xFFFFD700)
                    else -> Color(0xFF38BDF8)
                  }
                Row(
                  modifier =
                    Modifier.weight(1f)
                      .height(48.dp)
                      .minimumInteractiveComponentSize()
                      .cockpitReticleSurface(
                        accent = tileAccent,
                        isSelected = isPicked,
                        drawCornerTicks = isPicked,
                        featherAlpha = if (isPicked) 0.46f else 0.12f,
                      )
                      .clickable { onToggleCompareWeapon(true, pri.id) }
                      .padding(horizontal = 5.dp, vertical = 3.dp)
                      .testTag("overwatch_compare_pick_pri_${pri.id.lowercase(Locale.US)}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Image(
                    bitmap = iconBmp,
                    contentDescription = pri.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp),
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                      text = pri.shortLabel.uppercase(Locale.US),
                      color = Color.White,
                      fontSize = 8.6.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                    Text(
                      text = "${pri.pointCost}P • $ownerName",
                      color = Color(0xFF38BDF8),
                      fontSize = 7.6.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                  }
                  if (isPicked) {
                    Text(
                      text = "${slotIdx + 1}",
                      color = tileAccent,
                      fontSize = 10.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                    )
                  }
                }
              }
              if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
        else -> {
          val secRows = remember(secondaryOptions) { secondaryOptions.chunked(2) }
          secRows.forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              rowItems.forEach { sec ->
                val slotIdx = compareSecondaryIds.indexOfFirst { it.equals(sec.id, ignoreCase = true) }
                val isPicked = slotIdx >= 0
                val iconBmp =
                  remember(sec.id, RiftSpriteBaker.spriteVisualRevision, RiftSpriteBaker.customShip9Version) {
                    RiftSpriteBaker.getSecondaryAbilityIconBitmap(sec.id).asImageBitmap()
                  }
                val ownerName = remember(sec.id) { resolveWeaponOwnerHullName(false, sec.id) }
                val tileAccent =
                  when (slotIdx) {
                    0 -> Color(0xFF00F5D4)
                    1 -> Color(0xFFFFD700)
                    else -> Color(0xFFC084FC)
                  }
                Row(
                  modifier =
                    Modifier.weight(1f)
                      .height(48.dp)
                      .minimumInteractiveComponentSize()
                      .cockpitReticleSurface(
                        accent = tileAccent,
                        isSelected = isPicked,
                        drawCornerTicks = isPicked,
                        featherAlpha = if (isPicked) 0.46f else 0.12f,
                      )
                      .clickable { onToggleCompareWeapon(false, sec.id) }
                      .padding(horizontal = 5.dp, vertical = 3.dp)
                      .testTag("overwatch_compare_pick_sec_${sec.id.lowercase(Locale.US)}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Image(
                    bitmap = iconBmp,
                    contentDescription = sec.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp),
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                      text = sec.shortLabel.uppercase(Locale.US),
                      color = Color.White,
                      fontSize = 8.6.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                    Text(
                      text = "${sec.pointCost}P • $ownerName",
                      color = Color(0xFFC084FC),
                      fontSize = 7.6.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                  }
                  if (isPicked) {
                    Text(
                      text = "${slotIdx + 1}",
                      color = tileAccent,
                      fontSize = 10.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                    )
                  }
                }
              }
              if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OverwatchSingleStatCompareView(
  statKey: String,
  focusShipId: Int,
  chargedShipId: Int,
  activeCustomSlotName: String,
  onSelectStatKey: (String) -> Unit = {},
) {
  val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 5f) }
  val allShips = remember(RiftSpriteBaker.customShip9Version) { RiftCodex.getAllTenShips() }
  val statSwitcherTabs =
    remember {
      listOf(
        Triple("MAX_FLUX", "FLUX", Color(0xFF00F5D4)),
        Triple("REGEN", "REGEN", Color(0xFF38BDF8)),
        Triple("MAX_SPD", "SPD", Color(0xFFFACC15)),
        Triple("THRUST", "THRUST", Color(0xFFC084FC)),
        Triple("TURN", "TURN", Color(0xFF34D399)),
      )
    }

  val (statTitle, accent, valueOf, formatOf) =
    remember(statKey) {
      when (statKey) {
        "MAX_FLUX" ->
          Quadruple("MAX FLUX // ALL 8 HULLS", Color(0xFF00F5D4), { s: ShipSpec -> s.maxFlux }, { v: Float -> "${v.toInt()}" })
        "REGEN" ->
          Quadruple("FLUX REGEN // ALL 8 HULLS", Color(0xFF38BDF8), { s: ShipSpec -> s.rechargeRate }, { v: Float -> "+${v.toInt()}/s" })
        "BURN" ->
          Quadruple("AFTERBURNER // ALL 8 HULLS", Color(0xFFF59E0B), { s: ShipSpec -> s.afterburnerSpeed }, { v: Float -> "${v.toInt()} px/s" })
        "MAX_SPD" ->
          Quadruple("MAX SPEED // ALL 8 HULLS", Color(0xFFFACC15), { s: ShipSpec -> s.topSpeed }, { v: Float -> "${v.toInt()} px/s" })
        "THRUST" ->
          Quadruple("THRUST // ALL 8 HULLS", Color(0xFFC084FC), { s: ShipSpec -> s.thrust }, { v: Float -> "${v.toInt()}" })
        else ->
          Quadruple("TURN RATE // ALL 8 HULLS", Color(0xFF34D399), { s: ShipSpec -> s.turnRate }, { v: Float -> "${String.format(Locale.US, "%.1f", v)} r/s" })
      }
    }

  val ranked = remember(allShips, statKey) { allShips.sortedByDescending { valueOf(it) } }
  val maxVal = remember(ranked) { ranked.maxOfOrNull { valueOf(it) }?.coerceAtLeast(1f) ?: 1f }

  Column(
    modifier =
      Modifier.fillMaxWidth(0.84f)
        .padding(top = 4.dp, bottom = 4.dp)
        .testTag("overwatch_single_stat_compare"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(1.dp),
  ) {
    Text(
      text = statTitle,
      color = accent,
      fontSize = 10.6.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
    )
    // Compact 5-Stat Switcher Row (FLUX | REGEN | SPD | THRUST | TURN) with >= 48dp touch targets
    Row(
      modifier = Modifier.fillMaxWidth(0.95f),
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      statSwitcherTabs.forEach { (key, label, col) ->
        val isSel = statKey == key
        Box(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .clickable { onSelectStatKey(key) }
              .testTag("overwatch_stat_switch_${key.lowercase(Locale.US)}"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(28.dp)
                .cockpitReticleSurface(
                  accent = if (isSel) col else Color(0xFF64748B),
                  isSelected = isSel,
                  drawCornerTicks = isSel,
                  featherAlpha = if (isSel) 0.44f else 0.10f,
                )
                .padding(horizontal = 2.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              color = if (isSel) col else Color(0xFFCBD5E1),
              fontSize = 8.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          }
        }
      }
    }
    Column(
      modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(1.5.dp),
    ) {
      ranked.forEachIndexed { idx, s ->
        val rawVal = valueOf(s)
        val frac = (rawVal / maxVal).coerceIn(0.08f, 1f)
        val isFocus = s.id == focusShipId
        val isCharged = s.id == chargedShipId
        val rowColor =
          when {
            isFocus -> Color(0xFF00F5D4)
            isCharged -> Color(0xFFFFD700)
            else -> accent
          }
        val barColors = remember(rowColor) { listOf(rowColor.copy(alpha = 0.85f), Color.White) }
        val cleanName =
          if (s.id == 10) {
            activeCustomSlotName.trim().takeIf { it.isNotBlank() }?.uppercase(Locale.US) ?: "RIFT FRAME"
          } else {
            s.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
          }
        val edgeInset = if (idx == 0 || idx == ranked.lastIndex) 8.dp else 2.dp
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = edgeInset, vertical = 0.5.dp)
              .then(
                if (isFocus) {
                  Modifier.cockpitReticleSurface(
                    accent = Color(0xFF00F5D4),
                    isSelected = true,
                    drawCornerTicks = false,
                    featherAlpha = 0.28f,
                  ).padding(horizontal = 3.dp, vertical = 0.5.dp)
                } else {
                  Modifier
                }
              ),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "${idx + 1}.",
            color = if (isFocus || isCharged) rowColor else Color(0xFF94A3B8),
            fontSize = 9.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.width(16.dp),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          Text(
            text = cleanName,
            color = if (isFocus || isCharged) Color.White else Color(0xFFCBD5E1),
            fontSize = 9.2.sp,
            fontWeight = if (isFocus || isCharged) FontWeight.Black else FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(72.dp),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          Box(
            modifier =
              Modifier.weight(1f).height(6.dp).drawBehind {
                val cy = size.height * 0.5f
                drawLine(
                  color = rowColor.copy(alpha = 0.22f),
                  start = Offset(0f, cy),
                  end = Offset(size.width, cy),
                  strokeWidth = 2.4.dp.toPx(),
                  cap = StrokeCap.Round,
                )
                drawLine(
                  brush = Brush.horizontalGradient(barColors),
                  start = Offset(0f, cy),
                  end = Offset(size.width * frac, cy),
                  strokeWidth = 3.4.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              },
          )
          Text(
            text = formatOf(rawVal),
            color = rowColor,
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.width(56.dp),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      }
    }
  }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun OverwatchShipCompareView(
  shipIdA: Int,
  shipIdB: Int,
  activeCustomSlotName: String,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  resolveShipSkin: (Int) -> Int,
  onPickAgain: () -> Unit = {},
) {
  val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 5f) }
  val shipA = remember(shipIdA, RiftSpriteBaker.customShip9Version) { RiftCodex.getShipById(shipIdA.coerceIn(1, 10)) }
  val shipB = remember(shipIdB, RiftSpriteBaker.customShip9Version) { RiftCodex.getShipById(shipIdB.coerceIn(1, 10)) }
  fun shipLabel(s: ShipSpec): String =
    if (s.id == 10) activeCustomSlotName.trim().takeIf { it.isNotBlank() }?.uppercase(Locale.US) ?: "RIFT FRAME"
    else s.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)

  val nameA = remember(shipA, activeCustomSlotName) { shipLabel(shipA) }
  val nameB = remember(shipB, activeCustomSlotName) { shipLabel(shipB) }

  val rows =
    remember(shipA, shipB) {
      listOf(
        Quadruple("MAX FLUX", "${shipA.maxFlux.toInt()}", "${shipB.maxFlux.toInt()}", shipA.maxFlux.compareTo(shipB.maxFlux)),
        Quadruple("REGEN", "+${shipA.rechargeRate.toInt()}/s", "+${shipB.rechargeRate.toInt()}/s", shipA.rechargeRate.compareTo(shipB.rechargeRate)),
        Quadruple("MAX SPD", "${shipA.topSpeed.toInt()} px/s", "${shipB.topSpeed.toInt()} px/s", shipA.topSpeed.compareTo(shipB.topSpeed)),
        Quadruple("THRUST", "${shipA.thrust.toInt()}", "${shipB.thrust.toInt()}", shipA.thrust.compareTo(shipB.thrust)),
        Quadruple(
          "TURN",
          "${String.format(Locale.US, "%.1f", shipA.turnRate)} r/s",
          "${String.format(Locale.US, "%.1f", shipB.turnRate)} r/s",
          shipA.turnRate.compareTo(shipB.turnRate),
        ),
      )
    }

  Column(
    modifier =
      Modifier.fillMaxWidth(0.84f)
        .padding(top = 6.dp, bottom = 6.dp)
        .testTag("overwatch_ship_compare"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(0.78f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .cockpitReticleSurface(
              accent = Color(0xFF38BDF8),
              isSelected = true,
              drawCornerTicks = false,
              featherAlpha = 0.34f,
            )
            .clickable { onPickAgain() }
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .testTag("overwatch_compare_pick_again_btn"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "< PICK AGAIN",
          color = Color(0xFF38BDF8),
          fontSize = 8.8.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
      Text(
        text = "HULL COMPARE",
        color = Color(0xFFFFD700),
        fontSize = 10.0.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 0.6.sp,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1f),
        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Spinning25dShipWithOrbitingFlux(
          shipId = shipA.id,
          shipSpinDeg = shipSpinDeg,
          fluxOrbitRad = fluxOrbitRad,
          isCharged = false,
          isBestShip = false,
          isSelected = true,
          sizeDp = 40.dp,
          trimStyleOverride = resolveShipSkin(shipA.id),
        )
        Text(
          text = nameA,
          color = Color.White,
          fontSize = 10.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = "${shipA.primaryShortLabel} • ${shipA.secondaryShortLabel}",
          color = Color(0xFF38BDF8),
          fontSize = 8.4.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
      Text(
        text = "VS",
        color = Color(0xFFFFD700),
        fontSize = 10.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Spinning25dShipWithOrbitingFlux(
          shipId = shipB.id,
          shipSpinDeg = shipSpinDeg,
          fluxOrbitRad = fluxOrbitRad,
          isCharged = false,
          isBestShip = false,
          isSelected = true,
          sizeDp = 40.dp,
          trimStyleOverride = resolveShipSkin(shipB.id),
        )
        Text(
          text = nameB,
          color = Color.White,
          fontSize = 10.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = "${shipB.primaryShortLabel} • ${shipB.secondaryShortLabel}",
          color = Color(0xFF38BDF8),
          fontSize = 8.4.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth(0.94f),
      verticalArrangement = Arrangement.spacedBy(1.5.dp),
    ) {
      rows.forEach { (label, valA, valB, cmp) ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 0.5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = valA,
            color =
              when {
                cmp > 0 -> Color(0xFF00F5D4)
                cmp == 0 -> Color(0xFFCBD5E1)
                else -> Color(0xFF94A3B8)
              },
            fontSize = 9.8.sp,
            fontWeight = if (cmp > 0) FontWeight.Black else FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 8.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(68.dp),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          Text(
            text = valB,
            color =
              when {
                cmp < 0 -> Color(0xFF00F5D4)
                cmp == 0 -> Color(0xFFCBD5E1)
                else -> Color(0xFF94A3B8)
              },
            fontSize = 9.8.sp,
            fontWeight = if (cmp < 0) FontWeight.Black else FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Start,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      }
    }
  }
}

private fun resolvePrimaryIconIdForShip(ship: ShipSpec, activeCustomSlot: CustomShipLoadoutSlot): String =
  when (ship.id) {
    10 -> activeCustomSlot.primaryArchetype.ifBlank { "SNIPER_RAIL" }
    1 -> "SNIPER_RAIL"
    4 -> "HEAVY_PLASMA"
    5 -> "PARALLEL_AUTOCANNON"
    6 -> "NANITE_SWARM"
    7 -> "TRI_PRISM"
    8 -> "TWIN_SCATTER"
    9 -> "ANGLED_PULSE"
    else -> "LIGHT_PULSE"
  }

private fun resolveSecondaryIconIdForShip(ship: ShipSpec, activeCustomSlot: CustomShipLoadoutSlot): String =
  when (ship.id) {
    10 -> activeCustomSlot.secondaryType.ifBlank { "NONE" }
    5 -> "NATIVE_MULTI"
    else -> ship.bombType.ifBlank { "NONE" }
  }

private data class WeaponTelemetryInfo(
  val isPrimary: Boolean,
  val weaponId: String,
  val iconId: String,
  val title: String,
  val shortLabel: String,
  val pointCost: Int,
  val dpsLabel: String,
  val dpsValue: Float,
  val volleyLabel: String,
  val volleyValue: Float,
  val cooldownLabel: String,
  val cooldownSec: Float,
  val speedLabel: String,
  val speedValue: Float,
  val fluxCostLabel: String,
  val fluxCostValue: Float,
  val fluxPerSecLabel: String,
  val fluxPerSecValue: Float,
  val bouncesLabel: String,
  val bouncesValue: Int,
  val specEffectLabel: String,
  val summary: String,
)

private fun resolveWeaponTelemetry(
  isPrimary: Boolean,
  weaponId: String,
  shipOverride: ShipSpec? = null,
): WeaponTelemetryInfo {
  val normId =
    if (isPrimary) CustomShipLoadoutSlot.normalizeLegacyPrimaryCode(weaponId)
    else weaponId.trim().uppercase(Locale.US)
  if (isPrimary) {
    val opt = CustomShipLoadoutSlot.PRIMARY_OPTIONS.firstOrNull { it.id.equals(normId, ignoreCase = true) }
    if (normId == "NANITE_SWARM") {
      val nanites = RiftCodex.getPrimaryWeaponStats("NANITE_SWARM")
      val pts = shipOverride?.primaryPts ?: opt?.pointCost ?: nanites.pointCost
      val volleyTotal = nanites.streams * nanites.damagePerBolt
      val cd = nanites.cooldown.coerceAtLeast(0.01f)
      val directDps = volleyTotal / cd
      val maxDotDps = 108f
      val fluxPerSec = nanites.fluxCost / cd
      val volleyText = "${nanites.streams}x${nanites.damagePerBolt.toInt()} (${volleyTotal.toInt()})"
      val cleanTitle = (shipOverride?.primaryTitle?.takeIf { it.isNotBlank() } ?: opt?.title ?: nanites.title).trim()
      val cleanShort = (shipOverride?.primaryShortLabel?.takeIf { it.isNotBlank() } ?: opt?.shortLabel ?: nanites.shortLabel).trim()
      return WeaponTelemetryInfo(
        isPrimary = true,
        weaponId = "NANITE_SWARM",
        iconId = "NANITE_SWARM",
        title = cleanTitle,
        shortLabel = cleanShort,
        pointCost = pts,
        dpsLabel = "${directDps.roundToInt()}/s + ${maxDotDps.toInt()}/s DoT",
        dpsValue = directDps + maxDotDps,
        volleyLabel = volleyText,
        volleyValue = volleyTotal,
        cooldownLabel = "${String.format(Locale.US, "%.2f", nanites.cooldown)}s",
        cooldownSec = nanites.cooldown,
        speedLabel = "${nanites.speed.toInt()} px/s",
        speedValue = nanites.speed,
        fluxCostLabel = "${nanites.fluxCost.toInt()}F",
        fluxCostValue = nanites.fluxCost,
        fluxPerSecLabel = "${fluxPerSec.roundToInt()}F/s",
        fluxPerSecValue = fluxPerSec,
        bouncesLabel = "${nanites.bounces}",
        bouncesValue = nanites.bounces,
        specEffectLabel = "6-STACK DOT",
        summary =
          "Twin nanite bolts (2x26 hit) apply stacking damage over time up to 6 stacks (18/s per stack, 108 max DoT DPS over 3.5s) while locking the target in the 25% damaged recharge tier.",
      )
    }
    val spec =
      shipOverride
        ?: RiftCodex.buildShipSpecFromCustomSlot(
          CustomShipLoadoutSlot(primaryArchetype = opt?.id ?: normId, secondaryType = "NONE")
        )
    val pts = shipOverride?.primaryPts ?: opt?.pointCost ?: CustomShipLoadoutSlot.getPrimaryPointCost(normId)
    val volleyTotal = spec.primaryStreams * spec.primaryDamage
    val cd = spec.primaryCooldown.coerceAtLeast(0.01f)
    val dps = volleyTotal / cd
    val fluxPerSec = spec.primaryCost / cd
    val volleyText =
      if (spec.primaryStreams > 1) "${spec.primaryStreams}x${spec.primaryDamage.toInt()} (${volleyTotal.toInt()})"
      else "${spec.primaryDamage.toInt()} DMG"
    val cleanTitle = (shipOverride?.primaryTitle?.takeIf { it.isNotBlank() } ?: opt?.title ?: spec.primaryTitle).trim()
    val cleanShort = (shipOverride?.primaryShortLabel?.takeIf { it.isNotBlank() } ?: opt?.shortLabel ?: spec.primaryShortLabel).trim()
    val summary =
      opt?.summary
        ?: "${spec.primaryStreams}x${spec.primaryDamage.toInt()} DMG • ${spec.primaryCost.toInt()} Flux • ${spec.primaryBounces} Bounces"
    return WeaponTelemetryInfo(
      isPrimary = true,
      weaponId = normId,
      iconId = opt?.id ?: normId,
      title = cleanTitle,
      shortLabel = cleanShort,
      pointCost = pts,
      dpsLabel = "${dps.roundToInt()}/s",
      dpsValue = dps,
      volleyLabel = volleyText,
      volleyValue = volleyTotal,
      cooldownLabel = "${String.format(Locale.US, "%.2f", spec.primaryCooldown)}s",
      cooldownSec = spec.primaryCooldown,
      speedLabel = "${spec.primarySpeed.toInt()} px/s",
      speedValue = spec.primarySpeed,
      fluxCostLabel = "${spec.primaryCost.toInt()}F",
      fluxCostValue = spec.primaryCost,
      fluxPerSecLabel = "${fluxPerSec.roundToInt()}F/s",
      fluxPerSecValue = fluxPerSec,
      bouncesLabel = "${spec.primaryBounces}",
      bouncesValue = spec.primaryBounces,
      specEffectLabel = if (spec.isParallelTwin) "PARALLEL TWIN" else "${spec.primaryStreams}-STREAM",
      summary = summary,
    )
  } else {
    val opt =
      CustomShipLoadoutSlot.getAllAvailableSecondaryOptions().firstOrNull { it.id.equals(normId, ignoreCase = true) }
    val spec =
      shipOverride
        ?: RiftCodex.buildShipSpecFromCustomSlot(
          CustomShipLoadoutSlot(primaryArchetype = "LIGHT_PULSE", secondaryType = opt?.id ?: normId)
        )
    val pts = shipOverride?.secondaryPts ?: opt?.pointCost ?: CustomShipLoadoutSlot.getSecondaryPointCost(normId)
    val fluxCostVal =
      when (normId) {
        "CLOAK_EMP" -> RiftCalibrationState.cloakDrainPerSec
        "TRACTOR_BEAM" -> 75f
        "LANCE_BEAM" -> 105f
        "PLASMA_SHIELD" -> 85f
        else -> spec.bombCost
      }
    val fluxCostText =
      when (normId) {
        "CLOAK_EMP" -> "${RiftCalibrationState.cloakDrainPerSec.toInt()}F/s"
        "TRACTOR_BEAM" -> "75F/s"
        "LANCE_BEAM" -> "105F/s"
        "PLASMA_SHIELD" -> "85F/s"
        "NATIVE_MULTI" -> "0F PASSIVE"
        "NATIVE_RICOCHET" -> "0F PASSIVE"
        "NONE" -> "0F"
        else -> "${spec.bombCost.toInt()}F"
      }
    val cdText =
      when (normId) {
        "NATIVE_MULTI" -> "ALWAYS ON"
        "NATIVE_RICOCHET", "NONE" -> "PASSIVE"
        else -> "${String.format(Locale.US, "%.2f", spec.bombCooldown)}s"
      }
    val dmgVal =
      when (normId) {
        "NOVA_RING" -> spec.bombDamage * 16f
        "SHATTER_CONE" -> spec.bombDamage * 14f
        "SWARM_DRONES" -> spec.bombDamage * 5f
        "LANCE_BEAM" -> spec.bombDamage * 2f
        "PLASMA_SHIELD" -> 220f
        else -> spec.bombDamage
      }
    val dmgText =
      when (normId) {
        "NOVA_RING" -> "16x${spec.bombDamage.toInt()}"
        "SHATTER_CONE" -> "2x7x${spec.bombDamage.toInt()}"
        "SWARM_DRONES" -> "5x${spec.bombDamage.toInt()}"
        "LANCE_BEAM" -> "${spec.bombDamage.toInt()}/0.5s"
        "PLASMA_SHIELD" -> "220/s"
        else -> if (spec.bombDamage > 0f) "${spec.bombDamage.toInt()} DMG" else "UTILITY"
      }
    val bouncesText = if (normId == "PROX_SEEKER") "INF" else "${spec.bombBounces}"
    val specEffect =
      when (normId) {
        "PHASE_DASH" -> "135px WARP + 0.65s SHLD"
        "INTERDICTOR_DOME" -> "${RiftCalibrationState.interdictorBubbleRadius.toInt()}px • 6.0s DOME"
        "CLOAK_EMP" -> "${RiftCalibrationState.empPulseRadius.toInt()}px EMP • 2.0s LOCK"
        "STASIS_BARRIER" -> "${RiftCalibrationState.stasisBarrierLength.toInt()}px • 45s WALL"
        "FLUX_REGEN_AOE" -> "240px • +110F/s 8s"
        "PLASMA_SHIELD" -> "210px CORONA AURA"
        "REPEL_PULSE" -> "250px 360° REPEL"
        "MINE" -> "165px LUNGE • MAX 6"
        "SIEGE" -> "AIR-BURST • ${spec.bombRecoil.toInt()} RCL"
        "PROX" -> "95px PROX • 8 SHRAP"
        "CLUSTER" -> "8 RADIAL SHRAPNEL"
        "BOUNCE" -> "3 WALL BANKS"
        "CHAKRAM" -> "4-BOUNCE SAW-DISC"
        "HOLO_PHANTOM" -> "6.5s DECOY LOCK-BREAK"
        "HYPER_SURGE" -> "3.2s SUPERSONIC"
        "SWARM_DRONES" -> "5 HOMING DRONES"
        "TRACTOR_BEAM" -> "GRAV REEL SNARE"
        "PROX_SEEKER" -> "INF BOUNCE • MAX 2"
        "LANCE_BEAM" -> "THERMAL CUTTING BEAM"
        "NATIVE_MULTI" -> "ALWAYS-ON 4X MULTI-FAN"
        "NATIVE_RICOCHET" -> "+1 PRIMARY BOUNCE"
        "NONE" -> "PURE HULL RESERVE"
        else -> if (spec.bombRecoil > 0f) "${spec.bombRecoil.toInt()} RECOIL" else "TACTICAL MOD"
      }
    val cleanTitle = (shipOverride?.secondaryTitle?.takeIf { it.isNotBlank() } ?: opt?.title ?: spec.secondaryTitle).trim()
    val cleanShort = (shipOverride?.secondaryShortLabel?.takeIf { it.isNotBlank() } ?: opt?.shortLabel ?: spec.secondaryShortLabel).trim()
    val summary = opt?.summary ?: specEffect
    return WeaponTelemetryInfo(
      isPrimary = false,
      weaponId = normId,
      iconId = opt?.id ?: normId,
      title = cleanTitle,
      shortLabel = cleanShort,
      pointCost = pts,
      dpsLabel = dmgText,
      dpsValue = dmgVal,
      volleyLabel = dmgText,
      volleyValue = dmgVal,
      cooldownLabel = cdText,
      cooldownSec = spec.bombCooldown,
      speedLabel = "-",
      speedValue = 0f,
      fluxCostLabel = fluxCostText,
      fluxCostValue = fluxCostVal,
      fluxPerSecLabel = fluxCostText,
      fluxPerSecValue = fluxCostVal,
      bouncesLabel = bouncesText,
      bouncesValue = spec.bombBounces,
      specEffectLabel = specEffect,
      summary = summary,
    )
  }
}

@Composable
private fun OverwatchWeaponInspectView(
  prompt: OverwatchCircularPrompt.WeaponInspect,
  activeCustomSlot: CustomShipLoadoutSlot,
  @Suppress("UNUSED_PARAMETER") comparePrimaryIds: List<String>,
  @Suppress("UNUSED_PARAMETER") compareSecondaryIds: List<String>,
  @Suppress("UNUSED_PARAMETER") onToggleCompareWeapon: (Boolean, String) -> Unit,
  @Suppress("UNUSED_PARAMETER") onOpenWeaponCompare: (Boolean, String?) -> Unit,
) {
  val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 5f) }
  val sourceShip =
    remember(prompt.sourceShipId, prompt.allowInstall, RiftSpriteBaker.customShip9Version) {
      if (!prompt.allowInstall && prompt.sourceShipId in 1..9) RiftCodex.getShipById(prompt.sourceShipId) else null
    }
  val info =
    remember(prompt.isPrimary, prompt.weaponId, sourceShip, RiftCalibrationState.cloakDrainPerSec) {
      resolveWeaponTelemetry(prompt.isPrimary, prompt.weaponId, sourceShip)
    }
  val accent = if (prompt.isPrimary) Color(0xFF38BDF8) else Color(0xFFC084FC)
  val iconBmp =
    remember(prompt.isPrimary, info.iconId, RiftSpriteBaker.spriteVisualRevision) {
      if (prompt.isPrimary) RiftSpriteBaker.getPrimaryWeaponIconBitmap(info.iconId).asImageBitmap()
      else RiftSpriteBaker.getSecondaryAbilityIconBitmap(info.iconId).asImageBitmap()
    }
  val isEquippedOnFrame =
    prompt.allowInstall &&
      (if (prompt.isPrimary) activeCustomSlot.primaryArchetype.equals(info.weaponId, ignoreCase = true)
      else activeCustomSlot.secondaryType.equals(info.weaponId, ignoreCase = true))

  val statPairs =
    remember(info) {
      if (info.isPrimary) {
        listOf(
          Triple("DPS", info.dpsLabel, Color(0xFF00F5D4)),
          Triple("VOLLEY", info.volleyLabel, Color(0xFF38BDF8)),
          Triple("COOLDOWN", info.cooldownLabel, Color(0xFFFACC15)),
          Triple("SPEED", info.speedLabel, Color(0xFF34D399)),
          Triple("FLUX/SHOT", info.fluxCostLabel, Color(0xFFC084FC)),
          Triple("BOUNCES", info.bouncesLabel, Color(0xFFFB7185)),
        )
      } else {
        listOf(
          Triple("FLUX", info.fluxCostLabel, Color(0xFF38BDF8)),
          Triple("COOLDOWN", info.cooldownLabel, Color(0xFFFACC15)),
          Triple("OUTPUT", info.volleyLabel, Color(0xFF00F5D4)),
          Triple("BOUNCES", info.bouncesLabel, Color(0xFF34D399)),
        )
      }
    }

  Column(
    modifier =
      Modifier.fillMaxWidth(0.86f)
        .padding(vertical = 8.dp)
        .testTag("overwatch_weapon_inspect"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(0.86f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
      Image(
        bitmap = iconBmp,
        contentDescription = info.title,
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(38.dp),
      )
      Column(
        modifier = Modifier.weight(1f, fill = false),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Text(
          text =
            (if (prompt.isPrimary) "PRIMARY WEAPON" else "SECONDARY SYSTEM") +
              " • ${info.pointCost} PTS" +
              (if (isEquippedOnFrame) " • INSTALLED" else ""),
          color = accent,
          fontSize = 9.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = info.title.uppercase(Locale.US),
          color = Color.White,
          fontSize = 11.4.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }

    // Real Combat Telemetry Grid (calm read-only telemetry cells without false button underlines)
    val chunkedStats = statPairs.chunked(if (prompt.isPrimary) 3 else 2)
    Column(
      modifier = Modifier.fillMaxWidth(0.92f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      chunkedStats.forEach { rowItems ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          rowItems.forEach { (statLabel, statVal, statCol) ->
            Column(
              modifier =
                Modifier.weight(1f)
                  .cockpitReticleSurface(
                    accent = statCol,
                    isSelected = false,
                    drawCornerTicks = false,
                    featherAlpha = 0.16f,
                  )
                  .padding(horizontal = 5.dp, vertical = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
              Text(
                text = statLabel,
                color = Color(0xFF94A3B8),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
              Text(
                text = statVal,
                color = statCol,
                fontSize = if (statVal.length > 10) 9.4.sp else 10.6.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
            }
          }
        }
      }
    }

    if (!prompt.isPrimary) {
      Text(
        text = "SPEC: ${info.specEffectLabel}",
        color = Color(0xFFFFD700),
        fontSize = 9.6.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
    }

    Text(
      text = info.summary,
      color = Color(0xFFE2E8F0),
      fontSize = 9.6.sp,
      lineHeight = 12.6.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = FontFamily.Monospace,
      textAlign = TextAlign.Center,
      maxLines = 5,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.fillMaxWidth(0.86f),
      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
    )
  }
}

@Composable
private fun OverwatchWeaponCompareView(
  isPrimary: Boolean,
  weaponIdA: String,
  weaponIdB: String,
  onPickAgain: () -> Unit = {},
) {
  val hudShadow = remember { Shadow(color = Color(0xF0020611), offset = Offset(0f, 1f), blurRadius = 5f) }
  val infoA = remember(isPrimary, weaponIdA) { resolveWeaponTelemetry(isPrimary, weaponIdA) }
  val infoB = remember(isPrimary, weaponIdB) { resolveWeaponTelemetry(isPrimary, weaponIdB) }
  val ownerA = remember(isPrimary, infoA.weaponId) { resolveWeaponOwnerHullName(isPrimary, infoA.weaponId) }
  val ownerB = remember(isPrimary, infoB.weaponId) { resolveWeaponOwnerHullName(isPrimary, infoB.weaponId) }
  val iconA =
    remember(isPrimary, infoA.iconId, RiftSpriteBaker.spriteVisualRevision) {
      if (isPrimary) RiftSpriteBaker.getPrimaryWeaponIconBitmap(infoA.iconId).asImageBitmap()
      else RiftSpriteBaker.getSecondaryAbilityIconBitmap(infoA.iconId).asImageBitmap()
    }
  val iconB =
    remember(isPrimary, infoB.iconId, RiftSpriteBaker.spriteVisualRevision) {
      if (isPrimary) RiftSpriteBaker.getPrimaryWeaponIconBitmap(infoB.iconId).asImageBitmap()
      else RiftSpriteBaker.getSecondaryAbilityIconBitmap(infoB.iconId).asImageBitmap()
    }

  val rows =
    remember(infoA, infoB, isPrimary) {
      if (isPrimary) {
        listOf(
          Quadruple("POINTS", "${infoA.pointCost}P", "${infoB.pointCost}P", infoB.pointCost.compareTo(infoA.pointCost)),
          Quadruple("DPS", infoA.dpsLabel, infoB.dpsLabel, infoA.dpsValue.compareTo(infoB.dpsValue)),
          Quadruple("VOLLEY", infoA.volleyLabel, infoB.volleyLabel, infoA.volleyValue.compareTo(infoB.volleyValue)),
          Quadruple("SPEED", infoA.speedLabel, infoB.speedLabel, infoA.speedValue.compareTo(infoB.speedValue)),
          Quadruple("COOLDOWN", infoA.cooldownLabel, infoB.cooldownLabel, infoB.cooldownSec.compareTo(infoA.cooldownSec)),
          Quadruple("FLUX / SHOT", infoA.fluxCostLabel, infoB.fluxCostLabel, infoB.fluxCostValue.compareTo(infoA.fluxCostValue)),
          Quadruple("FLUX / SEC", infoA.fluxPerSecLabel, infoB.fluxPerSecLabel, infoB.fluxPerSecValue.compareTo(infoA.fluxPerSecValue)),
          Quadruple("BOUNCES", infoA.bouncesLabel, infoB.bouncesLabel, infoA.bouncesValue.compareTo(infoB.bouncesValue)),
        )
      } else {
        listOf(
          Quadruple("POINTS", "${infoA.pointCost}P", "${infoB.pointCost}P", infoB.pointCost.compareTo(infoA.pointCost)),
          Quadruple("FLUX COST", infoA.fluxCostLabel, infoB.fluxCostLabel, infoB.fluxCostValue.compareTo(infoA.fluxCostValue)),
          Quadruple("COOLDOWN", infoA.cooldownLabel, infoB.cooldownLabel, infoB.cooldownSec.compareTo(infoA.cooldownSec)),
          Quadruple("DAMAGE", infoA.volleyLabel, infoB.volleyLabel, infoA.volleyValue.compareTo(infoB.volleyValue)),
          Quadruple("BOUNCES", infoA.bouncesLabel, infoB.bouncesLabel, infoA.bouncesValue.compareTo(infoB.bouncesValue)),
          Quadruple("SPEC", infoA.specEffectLabel, infoB.specEffectLabel, 0),
        )
      }
    }

  Column(
    modifier =
      Modifier.fillMaxWidth(0.88f)
        .padding(top = 18.dp, bottom = 14.dp)
        .testTag("overwatch_weapon_compare"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(0.76f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .cockpitReticleSurface(
              accent = Color(0xFF38BDF8),
              isSelected = true,
              drawCornerTicks = false,
              featherAlpha = 0.34f,
            )
            .clickable { onPickAgain() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("overwatch_compare_pick_again_btn"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "< PICK AGAIN",
          color = Color(0xFF38BDF8),
          fontSize = 9.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
      Text(
        text = if (isPrimary) "PRIMARY COMPARE" else "SECONDARY COMPARE",
        color = Color(0xFFFFD700),
        fontSize = 9.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 0.5.sp,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1f),
        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Image(
          bitmap = iconA,
          contentDescription = infoA.title,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(34.dp),
        )
        Text(
          text = infoA.shortLabel.uppercase(Locale.US),
          color = Color.White,
          fontSize = 10.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = ownerA,
          color = Color(0xFF38BDF8),
          fontSize = 8.6.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
      Text(
        text = "VS",
        color = Color(0xFFFFD700),
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
      )
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Image(
          bitmap = iconB,
          contentDescription = infoB.title,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(34.dp),
        )
        Text(
          text = infoB.shortLabel.uppercase(Locale.US),
          color = Color.White,
          fontSize = 10.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = ownerB,
          color = Color(0xFF38BDF8),
          fontSize = 8.6.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth(0.95f),
      verticalArrangement = Arrangement.spacedBy(2.5.dp),
    ) {
      rows.forEach { (label, valA, valB, cmp) ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 0.5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = valA,
            color =
              when {
                cmp > 0 -> Color(0xFF00F5D4)
                cmp == 0 -> Color(0xFFCBD5E1)
                else -> Color(0xFF94A3B8)
              },
            fontSize = if (label == "SPEC") 8.4.sp else 9.8.sp,
            fontWeight = if (cmp > 0) FontWeight.Black else FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 8.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(74.dp),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          Text(
            text = valB,
            color =
              when {
                cmp < 0 -> Color(0xFF00F5D4)
                cmp == 0 -> Color(0xFFCBD5E1)
                else -> Color(0xFF94A3B8)
              },
            fontSize = if (label == "SPEC") 8.4.sp else 9.8.sp,
            fontWeight = if (cmp < 0) FontWeight.Black else FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      }
    }
  }
}

private class MiniRiftBulletSlot {
  var active = false
  var fromPlayer = true
  var isSecondary = false
  var x = 0f
  var y = 0f
  var vx = 0f
  var vy = 0f
  var damage = 0f
  var life = 0f
  var bouncesLeft = 0
  var radius = 2.4f
  var colorArgb: Long = 0xFF00F5D4L
  var visualKind: String = ""
  var isMine: Boolean = false
  var burstOnExpireOrProx: Boolean = false
  var isOvercharged: Boolean = false
  var streamIndex: Int = 0
}

private class MiniRiftDashEchoSlot {
  var x = 0f
  var y = 0f
  var angle = 0f
  var alpha = 0f
}

private class MiniRiftSimState(ship: ShipSpec) {
  var initialized = false
  var elapsed = 0f
  // Selected Ship Bot (World-unit coordinates relative to circle center, scaled 1:1 via worldScale)
  var pX = -115f
  var pY = -110f
  var pVx = 0f
  var pVy = 0f
  var pAng = 0f
  var pFlux = ship.maxFlux
  var pPriCd = 0.25f
  var pSecCd = 1.4f
  var pCloakTimer = 0f
  var pendingDecloakEmp = false
  var pDashTimer = 0f
  var pPhaseOverchargeTimer = 0f
  var pMultiToggle = ship.bombType.equals("NATIVE_MULTI", ignoreCase = true) || ship.supportsNativeMultifire

  // Shatter Cone staggered 2nd wave state
  var shatterWave2Timer = 0f
  var shatterWave2Angle = 0f

  // Holo Phantom translucent decoy state
  var phantomTimer = 0f
  var phantomX = 0f
  var phantomY = 0f
  var phantomAng = 0f

  // Real Hostile Opponent Bot (Live Roster Ship)
  var tX = 115f
  var tY = -105f
  var tVx = 0f
  var tVy = 0f
  var tAng = PI.toFloat()
  var tMaxFlux = 1200f
  var tFlux = 1200f
  var tRespawnTimer = 0f
  var tFireCd = 0.95f
  var tHitFlash = 0f
  var tHitAngle = 0f
  var tEmpTimer = 0f
  var tWanderSeed = 1.37f

  // Active Kill Finisher Explosion
  var finisherTimer = 0f
  var finisherDuration = 0.95f
  var finisherX = 0f
  var finisherY = 0f

  // Active Secondary Field / Beam / Dome visual state
  var fieldTimer = 0f
  var fieldDuration = 2.0f
  var fieldX = 0f
  var fieldY = 0f
  var fieldKind = ""
  var lastDomeIngressAngle = 0f
  var lastDomeIngressTimer = 0f

  // Siege / Mine Air-Burst Shockwave Ring
  var siegeShockTimer: Float = 0f
  var siegeShockX: Float = 0f
  var siegeShockY: Float = 0f

  // Phase Dash 3 Pre-Allocated Afterimage Echo Slots
  val dashEchoes = Array(3) { MiniRiftDashEchoSlot() }

  // Pre-allocated bullet pool (zero per-frame allocations)
  val bullets = Array(64) { MiniRiftBulletSlot() }

  fun triggerPreviewFinisherBurst() {
    finisherX = if (tRespawnTimer <= 0f) tX.coerceIn(-120f, 120f) else 0f
    finisherY = if (tRespawnTimer <= 0f) tY.coerceIn(-165f, -75f) else -118f
    finisherTimer = finisherDuration
    tHitFlash = 1f
  }

  private fun recordTargetHit(fromX: Float, fromY: Float) {
    tHitFlash = 1f
    tHitAngle = atan2(fromY - tY, fromX - tX)
  }

  fun spawnBullet(
    fromPlayer: Boolean,
    isSecondary: Boolean,
    x: Float,
    y: Float,
    vx: Float,
    vy: Float,
    damage: Float,
    life: Float,
    bounces: Int,
    radius: Float,
    colorArgb: Long,
    visualKind: String = "",
    isMine: Boolean = false,
    burstOnExpireOrProx: Boolean = false,
    isOvercharged: Boolean = false,
    streamIndex: Int = 0,
  ) {
    for (b in bullets) {
      if (!b.active) {
        b.active = true
        b.fromPlayer = fromPlayer
        b.isSecondary = isSecondary
        b.x = x
        b.y = y
        b.vx = vx
        b.vy = vy
        b.damage = damage
        b.life = life
        b.bouncesLeft = bounces
        b.radius = radius
        b.colorArgb = colorArgb
        b.visualKind = visualKind
        b.isMine = isMine
        b.burstOnExpireOrProx = burstOnExpireOrProx
        b.isOvercharged = isOvercharged
        b.streamIndex = streamIndex
        return
      }
    }
  }

  private fun spawnShatterConeWave(originX: Float, originY: Float, aimAngle: Float) {
    val count = 7
    for (k in 0 until count) {
      val a = aimAngle + ((k / (count - 1f)) - 0.5f) * 0.56f
      spawnBullet(
        fromPlayer = true,
        isSecondary = true,
        x = originX + cos(a) * 20f,
        y = originY + sin(a) * 20f,
        vx = cos(a) * 560f,
        vy = sin(a) * 560f,
        damage = 85f,
        life = 1.15f,
        bounces = 1,
        radius = 4.2f,
        colorArgb = 0xFFFB7185L,
        visualKind = "SHATTER_SHARD",
        streamIndex = k,
      )
    }
  }

  fun resetForShip(ship: ShipSpec, worldRadius: Float, combatFloorWorldY: Float, fastFinisher: Boolean) {
    initialized = true
    elapsed = 0f
    val spawnR = (worldRadius * 0.42f).coerceAtLeast(70f)
    val midY = (combatFloorWorldY - worldRadius * 0.34f).coerceIn(-worldRadius * 0.56f, combatFloorWorldY - 46f)
    pX = -spawnR
    pY = midY
    pVx = 0f
    pVy = 0f
    pAng = 0f
    pFlux = ship.maxFlux
    pPriCd = 0.22f
    pSecCd = 0.95f
    pCloakTimer = 0f
    pendingDecloakEmp = false
    pDashTimer = 0f
    pPhaseOverchargeTimer = 0f
    pMultiToggle = ship.bombType.equals("NATIVE_MULTI", ignoreCase = true) || ship.supportsNativeMultifire
    shatterWave2Timer = 0f
    shatterWave2Angle = 0f
    phantomTimer = 0f
    phantomX = pX
    phantomY = pY
    phantomAng = pAng
    tX = spawnR
    tY = midY
    tVx = -18f
    tVy = 12f
    tAng = PI.toFloat()
    tMaxFlux = if (fastFinisher) 460f else 1200f
    tFlux = tMaxFlux
    tRespawnTimer = 0f
    tFireCd = 0.90f
    tHitFlash = 0f
    tHitAngle = PI.toFloat()
    tEmpTimer = 0f
    finisherTimer = 0f
    fieldTimer = 0f
    fieldDuration = 2.0f
    fieldKind = ""
    lastDomeIngressAngle = 0f
    lastDomeIngressTimer = 0f
    siegeShockTimer = 0f
    for (e in dashEchoes) e.alpha = 0f
    for (b in bullets) b.active = false
  }

  fun step(
    dt: Float,
    ship: ShipSpec,
    primaryArchetypeId: String,
    worldRadius: Float,
    combatFloorWorldY: Float,
    fastFinisher: Boolean,
  ) {
    if (!initialized) resetForShip(ship, worldRadius, combatFloorWorldY, fastFinisher)
    elapsed += dt
    val maxR = (worldRadius - 32f).coerceAtLeast(60f)
    val ceilingY = -maxR
    val floorY = (combatFloorWorldY - 28f).coerceAtLeast(ceilingY + 56f)
    val bandCenterY = (ceilingY + floorY) * 0.5f
    val rawBombKey = ship.bombType.trim().uppercase(Locale.US)
    val effectiveSecKey =
      when {
        ship.supportsNativeMultifire && (!ship.hasBomb || rawBombKey == "NONE" || rawBombKey == "NATIVE_MULTI") -> "NATIVE_MULTI"
        !ship.hasBomb || rawBombKey == "NONE" -> "NONE"
        else -> CustomShipLoadoutSlot.normalizeLegacySecondaryCode(rawBombKey)
      }
    val hasAlwaysOnMulti =
      effectiveSecKey == "NATIVE_MULTI" ||
        ship.bombType.equals("NATIVE_MULTI", ignoreCase = true) ||
        ship.supportsNativeMultifire
    if (hasAlwaysOnMulti) {
      pMultiToggle = true
    }
    val primaryVisual = RiftPlayfieldEntityRenderer.resolvePrimaryArchetypeForShip(ship.id, primaryArchetypeId)
    val opponentPrimaryVisual = "LIGHT_PULSE"

    // Recharge Selected Ship Flux + decay timers
    pFlux = (pFlux + ship.rechargeRate * dt).coerceAtMost(ship.maxFlux)
    pPriCd = (pPriCd - dt).coerceAtLeast(0f)
    pSecCd = (pSecCd - dt).coerceAtLeast(0f)
    pDashTimer = (pDashTimer - dt).coerceAtLeast(0f)
    pPhaseOverchargeTimer = (pPhaseOverchargeTimer - dt).coerceAtLeast(0f)
    tHitFlash = (tHitFlash - dt * 4.2f).coerceAtLeast(0f)
    if (tEmpTimer > 0f) tEmpTimer = (tEmpTimer - dt).coerceAtLeast(0f)
    if (finisherTimer > 0f) finisherTimer = (finisherTimer - dt).coerceAtLeast(0f)
    if (fieldTimer > 0f) fieldTimer = (fieldTimer - dt).coerceAtLeast(0f)
    if (lastDomeIngressTimer > 0f) lastDomeIngressTimer = (lastDomeIngressTimer - dt).coerceAtLeast(0f)
    if (siegeShockTimer > 0f) siegeShockTimer = (siegeShockTimer - dt).coerceAtLeast(0f)
    for (e in dashEchoes) {
      if (e.alpha > 0f) e.alpha = (e.alpha - dt * 1.85f).coerceAtLeast(0f)
    }

    // Shatter Cone staggered 2nd 7-shard wave
    if (shatterWave2Timer > 0f) {
      shatterWave2Timer -= dt
      if (shatterWave2Timer <= 0f) {
        shatterWave2Timer = 0f
        spawnShatterConeWave(pX, pY, shatterWave2Angle)
      }
    }

    // Holo Phantom synchronized wingman flight
    if (phantomTimer > 0f) {
      phantomTimer = (phantomTimer - dt).coerceAtLeast(0f)
      val perpX = -sin(pAng)
      val perpY = cos(pAng)
      val sideOffset = 58f * sin(elapsed * 2.1f).let { if (it < 0f) -1f else 1f }
      val goalPx = (pX + perpX * sideOffset).coerceIn(-maxR * 0.85f, maxR * 0.85f)
      val goalPy = (pY + perpY * sideOffset).coerceIn(ceilingY + 18f, floorY - 12f)
      phantomX += (goalPx - phantomX) * (6.5f * dt).coerceAtMost(1f)
      phantomY += (goalPy - phantomY) * (6.5f * dt).coerceAtMost(1f)
      phantomAng = atan2(tY - phantomY, tX - phantomX)
    }

    // Umbra Cloak -> Decloak EMP shockwave transition
    if (pCloakTimer > 0f) {
      pCloakTimer = (pCloakTimer - dt).coerceAtLeast(0f)
      if (pCloakTimer <= 0f && pendingDecloakEmp) {
        pendingDecloakEmp = false
        fieldKind = "EMP"
        fieldDuration = 0.70f
        fieldTimer = fieldDuration
        fieldX = pX
        fieldY = pY
        if (tRespawnTimer <= 0f && hypot(tX - pX, tY - pY) < 285f) {
          tFlux -= 220f
          tEmpTimer = 0.90f
          recordTargetHit(pX, pY)
        }
      }
    }

    // Hostile Opponent Bot Respawn + Slow Wandering Drift
    if (tRespawnTimer > 0f) {
      tRespawnTimer -= dt
      if (tRespawnTimer <= 0f) {
        tMaxFlux = if (fastFinisher) 460f else 1200f
        tFlux = tMaxFlux
        val side = if (pX < 0f) 1f else -1f
        tX = side * maxR * 0.46f
        tY = bandCenterY + sin(elapsed * 1.9f) * (floorY - ceilingY) * 0.24f
        tVx = -side * 24f
        tVy = 14f
        tFireCd = 0.85f
        tEmpTimer = 0f
      }
    } else {
      val goalX = cos(elapsed * 0.65f + tWanderSeed) * maxR * 0.52f
      val goalY = bandCenterY + sin(elapsed * 0.92f + tWanderSeed) * (floorY - ceilingY) * 0.30f
      val toGoalAng = atan2(goalY - tY, goalX - tX)
      val empSlow = if (tEmpTimer > 0f) 0.45f else 1.0f
      tVx = tVx * (1f - 1.6f * dt).coerceAtLeast(0.5f) + cos(toGoalAng) * 145f * empSlow * dt
      tVy = tVy * (1f - 1.6f * dt).coerceAtLeast(0.5f) + sin(toGoalAng) * 145f * empSlow * dt

      // Tractor Beam actively pulls the Opponent Bot inward toward caster
      if (fieldTimer > 0f && fieldKind == "TRACTOR_BEAM") {
        val pullAng = atan2(pY - tY, pX - tX)
        tVx += cos(pullAng) * 320f * dt
        tVy += sin(pullAng) * 320f * dt
      }

      val tSpd = hypot(tVx, tVy)
      val maxTSpd = if (fieldTimer > 0f && fieldKind == "TRACTOR_BEAM") 190f else 118f
      if (tSpd > maxTSpd) {
        tVx = (tVx / tSpd) * maxTSpd
        tVy = (tVy / tSpd) * maxTSpd
      }
      tX += tVx * dt
      tY += tVy * dt
      tAng = atan2(pY - tY, pX - tX)
      // Occasional inaccurate return fire from Hostile Opponent Bot (silenced briefly during EMP)
      tFireCd -= dt
      if (tFireCd <= 0f && tEmpTimer <= 0f) {
        tFireCd = 1.45f
        val err = sin(elapsed * 4.3f) * 0.28f
        val fireAng = tAng + err
        spawnBullet(
          fromPlayer = false,
          isSecondary = false,
          x = tX + cos(fireAng) * 28f,
          y = tY + sin(fireAng) * 28f,
          vx = cos(fireAng) * 420f,
          vy = sin(fireAng) * 420f,
          damage = 45f,
          life = 1.25f,
          bounces = 0,
          radius = 3.2f,
          colorArgb = 0xFFFB7185L,
          visualKind = opponentPrimaryVisual,
        )
      }
    }

    // Selected Ship Bot: Real Newtonian physics + mild orbit strafing (stalks closer while cloaked)
    val targetX = if (tRespawnTimer <= 0f) tX else cos(elapsed * 0.9f) * maxR * 0.35f
    val targetY = if (tRespawnTimer <= 0f) tY else bandCenterY
    val dx = targetX - pX
    val dy = targetY - pY
    val dist = hypot(dx, dy).coerceAtLeast(1f)
    val desiredAim = atan2(dy, dx) + sin(elapsed * 3.1f + ship.id) * 0.11f

    var angleDiff = desiredAim - pAng
    while (angleDiff > PI.toFloat()) angleDiff -= 2f * PI.toFloat()
    while (angleDiff < -PI.toFloat()) angleDiff += 2f * PI.toFloat()
    val maxTurnStep = ship.turnRate.coerceIn(2.6f, 9.5f) * dt
    pAng += angleDiff.coerceIn(-maxTurnStep, maxTurnStep)

    val desiredDist =
      if (pCloakTimer > 0f) (maxR * 0.36f).coerceIn(72f, 120f)
      else (maxR * 0.72f).coerceIn(115f, 200f)
    val radialBias = ((dist - desiredDist) / desiredDist).coerceIn(-0.9f, 0.9f)
    val strafeSign = if ((ship.id and 1) == 0) 1f else -1f
    val strafeAng = atan2(dy, dx) + strafeSign * (PI.toFloat() * 0.5f)
    val thrustX = cos(atan2(dy, dx)) * radialBias + cos(strafeAng) * 0.72f
    val thrustY = sin(atan2(dy, dx)) * radialBias + sin(strafeAng) * 0.72f
    val thrustLen = hypot(thrustX, thrustY).coerceAtLeast(0.01f)
    val realThrust = ship.thrust.coerceIn(220f, 760f) * 0.58f
    pVx += (thrustX / thrustLen) * realThrust * dt
    pVy += (thrustY / thrustLen) * realThrust * dt
    val drag = (1f - 0.85f * dt).coerceIn(0.75f, 1f)
    pVx *= drag
    pVy *= drag
    val maxSpd =
      if (pDashTimer > 0f) ship.afterburnerSpeed.coerceIn(320f, 680f) * 0.72f
      else ship.topSpeed.coerceIn(180f, 440f) * 0.62f
    val curSpd = hypot(pVx, pVy)
    if (curSpd > maxSpd) {
      pVx = (pVx / curSpd) * maxSpd
      pVy = (pVy / curSpd) * maxSpd
    }
    pX += pVx * dt
    pY += pVy * dt

    // Elastic containment inside circular Rift rim & above combatFloorWorldY
    fun containShip(isPlayer: Boolean) {
      var sx = if (isPlayer) pX else tX
      var sy = if (isPlayer) pY else tY
      var svx = if (isPlayer) pVx else tVx
      var svy = if (isPlayer) pVy else tVy
      if (sy > floorY) {
        sy = floorY
        if (svy > 0f) svy = -abs(svy) * 0.72f - 28f
      }
      if (sy < ceilingY) {
        sy = ceilingY
        if (svy < 0f) svy = abs(svy) * 0.72f + 22f
      }
      val r = hypot(sx, sy)
      if (r > maxR) {
        val nx = sx / r
        val ny = sy / r
        sx = nx * maxR
        sy = ny * maxR
        val dot = svx * nx + svy * ny
        if (dot > 0f) {
          svx -= 1.68f * dot * nx
          svy -= 1.68f * dot * ny
        }
      }
      if (isPlayer) {
        pX = sx
        pY = sy
        pVx = svx
        pVy = svy
      } else {
        tX = sx
        tY = sy
        tVx = svx
        tVy = svy
      }
    }
    containShip(true)
    if (tRespawnTimer <= 0f) containShip(false)

    // Keep caster-centered fields anchored to caster
    if (fieldTimer > 0f && (fieldKind == "FLUX_REGEN_AOE" || fieldKind == "PLASMA_SHIELD")) {
      fieldX = pX
      fieldY = pY
    }

    // 1:1 Canonical Primary Firing strictly from ShipSpec fields
    if (tRespawnTimer <= 0f && pPriCd <= 0f && pCloakTimer <= 0f && pFlux >= ship.maxFlux * 0.22f) {
      pPriCd = ship.primaryCooldown.coerceIn(0.11f, 0.45f)
      pFlux = (pFlux - ship.primaryCost * 0.60f).coerceAtLeast(ship.maxFlux * 0.16f)
      val baseStreams = ship.primaryStreams.coerceIn(1, 4)
      val multiActive = hasAlwaysOnMulti && pMultiToggle
      val streams = if (multiActive) 4 else baseStreams
      val spreadStep =
        if (multiActive) 0.075f
        else ship.primarySpreadRad.coerceIn(0f, 0.34f)
      val boltSpeed = ship.primarySpeed.coerceIn(720f, 1380f)
      val isOverchargedShot = pPhaseOverchargeTimer > 0f
      if (isOverchargedShot) pPhaseOverchargeTimer = 0f
      val dmgPerBolt = ship.primaryDamage.coerceIn(36f, 240f) * (if (isOverchargedShot) 1.35f else 1.0f)
      val perpX = -sin(pAng)
      val perpY = cos(pAng)
      val useParallel = ship.isParallelTwin && !multiActive && streams == 2
      for (si in 0 until streams) {
        val offsetIdx = si.toFloat() - (streams - 1).toFloat() * 0.5f
        val lat = if (useParallel) (if (si == 0) -12f else 12f) else 0f
        val fireAng = if (useParallel) pAng else pAng + offsetIdx * spreadStep
        spawnBullet(
          fromPlayer = true,
          isSecondary = false,
          x = pX + cos(pAng) * 42f + perpX * lat,
          y = pY + sin(pAng) * 42f + perpY * lat,
          vx = cos(fireAng) * boltSpeed,
          vy = sin(fireAng) * boltSpeed,
          damage = dmgPerBolt,
          life = 1.40f,
          bounces = ship.primaryBounces.coerceIn(0, 2),
          radius = 6.5f,
          colorArgb = ship.accentColorHex.toLong() and 0xFFFFFFFFL,
          visualKind = primaryVisual,
          isOvercharged = isOverchargedShot,
          streamIndex = si,
        )
      }
    }

    // 1:1 Secondary Weapon / Ability Showcase across all 15 canonical options
    if (tRespawnTimer <= 0f && pSecCd <= 0f && effectiveSecKey != "NONE" && pFlux >= ship.maxFlux * 0.28f) {
      pSecCd = ship.bombCooldown.coerceIn(1.65f, 3.0f)
      pFlux = (pFlux - ship.bombCost * 0.42f).coerceAtLeast(ship.maxFlux * 0.20f)
      when (effectiveSecKey) {
        "NATIVE_MULTI" -> {
          pMultiToggle = true
          pSecCd = 1.75f
        }
        "PHASE_DASH" -> {
          val blinkDist = 140f
          val startX = pX
          val startY = pY
          pX += cos(pAng) * blinkDist
          pY += sin(pAng) * blinkDist
          containShip(true)
          for (idx in 0 until 3) {
            val frac = idx / 3f
            dashEchoes[idx].x = startX + (pX - startX) * frac
            dashEchoes[idx].y = startY + (pY - startY) * frac
            dashEchoes[idx].angle = pAng
            dashEchoes[idx].alpha = 0.82f - idx * 0.18f
          }
          pDashTimer = 0.72f
          pPhaseOverchargeTimer = 1.85f
          pVx += cos(pAng) * 260f
          pVy += sin(pAng) * 260f
        }
        "CLOAK_EMP" -> {
          pCloakTimer = 0.88f
          pendingDecloakEmp = true
        }
        "INTERDICTOR_DOME" -> {
          fieldKind = "INTERDICTOR_DOME"
          fieldDuration = 2.6f
          fieldTimer = fieldDuration
          fieldX = ((pX + tX) * 0.5f).coerceIn(-maxR * 0.42f, maxR * 0.42f)
          fieldY = ((pY + tY) * 0.5f).coerceIn(ceilingY + 115f, floorY - 56f)
        }
        "FLUX_REGEN_AOE" -> {
          fieldKind = "FLUX_REGEN_AOE"
          fieldDuration = 2.4f
          fieldTimer = fieldDuration
          fieldX = pX
          fieldY = pY
        }
        "PLASMA_SHIELD" -> {
          fieldKind = "PLASMA_SHIELD"
          fieldDuration = 1.95f
          fieldTimer = fieldDuration
          fieldX = pX
          fieldY = pY
        }
        "HOLO_PHANTOM" -> {
          phantomTimer = 3.2f
          phantomX = pX - sin(pAng) * 44f
          phantomY = pY + cos(pAng) * 44f
          phantomAng = pAng
        }
        "LANCE_BEAM", "TRACTOR_BEAM" -> {
          fieldKind = effectiveSecKey
          fieldDuration = 1.25f
          fieldTimer = fieldDuration
          fieldX = pX
          fieldY = pY
          tFlux -= if (effectiveSecKey == "LANCE_BEAM") 140f else 60f
          recordTargetHit(pX, pY)
        }
        "SIEGE" -> {
          spawnBullet(
            fromPlayer = true,
            isSecondary = true,
            x = pX + cos(pAng) * 24f,
            y = pY + sin(pAng) * 24f,
            vx = cos(pAng) * 355f,
            vy = sin(pAng) * 355f,
            damage = ship.bombDamage.coerceIn(260f, 440f),
            life = 1.35f,
            bounces = 0,
            radius = 24f,
            colorArgb = 0xFFEF4444L,
            visualKind = "SIEGE",
            burstOnExpireOrProx = true,
          )
        }
        "MINE" -> {
          spawnBullet(
            fromPlayer = true,
            isSecondary = true,
            x = pX - cos(pAng) * 16f,
            y = pY - sin(pAng) * 16f,
            vx = 0f,
            vy = 0f,
            damage = 250f,
            life = 5.5f,
            bounces = 0,
            radius = 20f,
            colorArgb = 0xFFEF4444L,
            visualKind = "MINE",
            isMine = true,
          )
        }
        "CHAKRAM" -> {
          spawnBullet(
            fromPlayer = true,
            isSecondary = true,
            x = pX + cos(pAng) * 24f,
            y = pY + sin(pAng) * 24f,
            vx = cos(pAng) * 460f,
            vy = sin(pAng) * 460f,
            damage = 230f,
            life = 2.35f,
            bounces = 4,
            radius = 22f,
            colorArgb = 0xFFF59E0BL,
            visualKind = "CHAKRAM",
          )
        }
        "SWARM_DRONES" -> {
          for (k in 0 until 5) {
            val spreadA = pAng + (k - 2) * 0.28f
            spawnBullet(
              fromPlayer = true,
              isSecondary = true,
              x = pX + cos(spreadA) * 20f,
              y = pY + sin(spreadA) * 20f,
              vx = cos(spreadA) * 360f,
              vy = sin(spreadA) * 360f,
              damage = 80f,
              life = 2.2f,
              bounces = 1,
              radius = 16f,
              colorArgb = 0xFF00F5D4L,
              visualKind = "SWARM_DRONE",
              streamIndex = k,
            )
          }
        }
        "SHATTER_CONE" -> {
          spawnShatterConeWave(pX, pY, pAng)
          shatterWave2Timer = 0.16f
          shatterWave2Angle = pAng
        }
      }
    }

    // Continuous beam / corona effects
    if (fieldTimer > 0f && tRespawnTimer <= 0f) {
      when (fieldKind) {
        "LANCE_BEAM" -> {
          tFlux -= 220f * dt
          recordTargetHit(pX, pY)
        }
        "PLASMA_SHIELD" -> {
          if (hypot(tX - pX, tY - pY) < 215f) {
            tFlux -= 240f * dt
            recordTargetHit(pX, pY)
          }
        }
      }
    }

    val stasisDomeActive = fieldTimer > 0f && fieldKind == "INTERDICTOR_DOME"
    val stasisDomeR = RiftCalibrationState.interdictorBubbleRadius

    // Step Projectiles + Mine Lunge + Swarm Homing + Stasis Dome Two-Way Ricochet + Air-Burst + Hit Detection
    for (b in bullets) {
      if (!b.active) continue
      b.life -= dt
      if (b.life <= 0f) {
        if (b.burstOnExpireOrProx && b.visualKind == "SIEGE") {
          siegeShockX = b.x
          siegeShockY = b.y
          siegeShockTimer = 0.58f
        }
        b.active = false
        continue
      }

      // Mine magnetic lunge when target enters 165px world-unit trigger radius
      if (b.isMine && tRespawnTimer <= 0f) {
        val md = hypot(tX - b.x, tY - b.y)
        if (md in 1f..165f) {
          val ma = atan2(tY - b.y, tX - b.x)
          b.vx += cos(ma) * 680f * dt
          b.vy += sin(ma) * 680f * dt
          val mSpd = hypot(b.vx, b.vy)
          if (mSpd > 400f) {
            b.vx = (b.vx / mSpd) * 400f
            b.vy = (b.vy / mSpd) * 400f
          }
        }
      }

      // Swarm hunter micro-drone zig-zag homing toward target
      if (b.visualKind == "SWARM_DRONE" && tRespawnTimer <= 0f) {
        val zig = sin(elapsed * 12f + b.streamIndex * 1.35f) * 0.34f
        val ha = atan2(tY - b.y, tX - b.x) + zig
        b.vx += cos(ha) * 640f * dt
        b.vy += sin(ha) * 640f * dt
        val hSpd = hypot(b.vx, b.vy).coerceAtLeast(1f)
        if (hSpd > 390f) {
          b.vx = (b.vx / hSpd) * 390f
          b.vy = (b.vy / hSpd) * 390f
        }
      }

      val prevX = b.x
      val prevY = b.y
      b.x += b.vx * dt
      b.y += b.vy * dt

      // Two-way Stasis Dome rim ricochet (both inbound and outbound containment + contact ingress plume!)
      if (stasisDomeActive && !b.isMine) {
        val prevDist = hypot(prevX - fieldX, prevY - fieldY)
        val newDist = hypot(b.x - fieldX, b.y - fieldY)
        val crossedInbound = prevDist >= stasisDomeR && newDist < stasisDomeR
        val crossedOutbound = prevDist <= stasisDomeR && newDist > stasisDomeR
        if (crossedInbound || crossedOutbound) {
          val rx = b.x - fieldX
          val ry = b.y - fieldY
          val d = hypot(rx, ry).coerceAtLeast(1f)
          val nx = rx / d
          val ny = ry / d
          val dot = b.vx * nx + b.vy * ny
          b.vx -= 2f * dot * nx
          b.vy -= 2f * dot * ny
          val pushR = if (crossedInbound) stasisDomeR + 4f else stasisDomeR - 4f
          b.x = fieldX + nx * pushR
          b.y = fieldY + ny * pushR
          lastDomeIngressAngle = atan2(ry, rx)
          lastDomeIngressTimer = 0.58f
        }
      }

      // Proximity air-burst for SIEGE near Hostile Ship
      if (b.fromPlayer && b.burstOnExpireOrProx && b.visualKind == "SIEGE" && tRespawnTimer <= 0f) {
        val td = hypot(b.x - tX, b.y - tY)
        if (td < 74f) {
          b.active = false
          siegeShockX = b.x
          siegeShockY = b.y
          siegeShockTimer = 0.58f
          tFlux -= b.damage
          recordTargetHit(b.x, b.y)
          continue
        }
      }

      // Circular preview rim & floor ricochet
      val r = hypot(b.x, b.y)
      if (!b.isMine && (r > worldRadius - 8f || b.y > floorY + 14f)) {
        if (b.bouncesLeft > 0) {
          b.bouncesLeft--
          if (b.y > floorY + 14f) {
            b.y = floorY + 14f
            b.vy = -abs(b.vy)
          } else {
            val nx = b.x / r
            val ny = b.y / r
            val dot = b.vx * nx + b.vy * ny
            b.vx -= 2f * dot * nx
            b.vy -= 2f * dot * ny
            b.x = nx * (worldRadius - 10f)
            b.y = ny * (worldRadius - 10f)
          }
        } else {
          b.active = false
          continue
        }
      }

      if (b.fromPlayer && tRespawnTimer <= 0f) {
        if (hypot(b.x - tX, b.y - tY) < 44f) {
          b.active = false
          tFlux -= b.damage
          recordTargetHit(b.x, b.y)
          if (b.isMine) {
            siegeShockX = b.x
            siegeShockY = b.y
            siegeShockTimer = 0.45f
          }
          if (tFlux <= 0f) {
            tFlux = 0f
            tRespawnTimer = 0.85f
            finisherX = tX
            finisherY = tY
            finisherTimer = finisherDuration
          }
        }
      } else if (!b.fromPlayer) {
        if (hypot(b.x - pX, b.y - pY) < 42f) {
          b.active = false
          pFlux = (pFlux - b.damage * 0.35f).coerceAtLeast(ship.maxFlux * 0.25f)
        }
      }
    }

    if (tRespawnTimer <= 0f && tFlux <= 0f) {
      tFlux = 0f
      tRespawnTimer = 0.85f
      finisherX = tX
      finisherY = tY
      finisherTimer = finisherDuration
    }
  }
}

@Composable
private fun HangarOverwatchLiveMiniRift(
  ship: ShipSpec,
  skinId: Int,
  activeFinisherId: Int,
  activeHaloStyleId: Int,
  primaryArchetypeId: String = "",
  combatFloorFraction: Float = 0.41f,
  previewFinisherTriggerNonce: Int = 0,
  forceFrequentFinisherDemo: Boolean = false,
  isHeadless: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  remember(context) {
    RiftSpriteBaker.initHubAssetContext(context)
    true
  }
  val shipBmp =
    remember(
      ship.id,
      skinId,
      RiftSpriteBaker.spriteVisualRevision,
      RiftSpriteBaker.customShip9Version,
      RiftVisualForgeState.visualRevision,
    ) {
      RiftSpriteBaker.getShipSprite(
        shipId = ship.id.coerceIn(1, 10),
        isAllied = true,
        isHitFlashing = false,
        trimStyleOverride = skinId.coerceIn(0, 5),
      )
    }
  val opponentBmp =
    remember(RiftSpriteBaker.spriteVisualRevision) {
      RiftSpriteBaker.getTacticalTargetHullSprite()
    }
  val simState = remember(ship.id, forceFrequentFinisherDemo) { MiniRiftSimState(ship) }
  var frameTick by remember(ship.id, forceFrequentFinisherDemo, isHeadless) { mutableIntStateOf(0) }
  var measuredSizePx by remember { mutableStateOf(IntSize.Zero) }
  val fluxBarBgPaint =
    remember {
      android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        style = android.graphics.Paint.Style.STROKE
        strokeCap = android.graphics.Paint.Cap.ROUND
        strokeWidth = 6.5f
        color = 0x661E293B
      }
    }
  val fluxBarFillPaint =
    remember {
      android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        style = android.graphics.Paint.Style.STROKE
        strokeCap = android.graphics.Paint.Cap.ROUND
        strokeWidth = 6.5f
      }
    }

  // Immediately fire the selected Kill Finisher burst on the target hull when tapped in Cosmetics
  LaunchedEffect(previewFinisherTriggerNonce) {
    if (previewFinisherTriggerNonce > 0) {
      simState.triggerPreviewFinisherBurst()
      frameTick++
    }
  }

  LaunchedEffect(
    ship.id,
    primaryArchetypeId,
    ship.bombType,
    ship.primaryStreams,
    ship.supportsNativeMultifire,
    forceFrequentFinisherDemo,
    isHeadless,
    measuredSizePx,
  ) {
    val minDim = min(measuredSizePx.width, measuredSizePx.height).toFloat()
    val worldScale = if (minDim > 32f) (minDim / 1180f) else 0.30f
    val worldRadius = if (minDim > 32f) (minDim * 0.47f) / worldScale else 550f
    val combatFloorWorldY =
      if (measuredSizePx.height > 32) {
        (measuredSizePx.height * (combatFloorFraction - 0.5f)) / worldScale
      } else {
        -80f
      }
    if (isHeadless) {
      simState.resetForShip(ship, worldRadius, combatFloorWorldY, forceFrequentFinisherDemo)
      simState.step(0.045f, ship, primaryArchetypeId, worldRadius, combatFloorWorldY, forceFrequentFinisherDemo)
      frameTick++
      return@LaunchedEffect
    }
    var lastNs = 0L
    while (true) {
      withFrameNanos { frameNs ->
        if (lastNs == 0L) {
          lastNs = frameNs
          simState.resetForShip(ship, worldRadius, combatFloorWorldY, forceFrequentFinisherDemo)
        } else {
          val dt = ((frameNs - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
          lastNs = frameNs
          simState.step(dt, ship, primaryArchetypeId, worldRadius, combatFloorWorldY, forceFrequentFinisherDemo)
          frameTick++
        }
      }
    }
  }

  val shipAccent = remember(ship.accentColorHex) { Color(ship.accentColorHex) }

  Canvas(
    modifier =
      modifier
        .onSizeChanged { measuredSizePx = it }
        .testTag("hangar_overwatch_mini_playfield"),
  ) {
    val tickRead = frameTick
    if (tickRead < 0) return@Canvas
    val w = size.width
    val h = size.height
    if (w < 24f || h < 24f) return@Canvas

    val cx = w * 0.5f
    val cy = h * 0.5f
    val rimR = min(w, h) * 0.485f
    val t = simState.elapsed

    // 1. Clean Deep-Space Starfield Backdrop
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0xFF0A1426), Color(0xFF050A15), Color(0xFF02040A)),
          center = Offset(cx, cy),
          radius = rimR * 1.05f,
        ),
      radius = rimR * 1.05f,
      center = Offset(cx, cy),
    )

    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(shipAccent.copy(alpha = 0.09f), Color.Transparent),
          center = Offset(cx - rimR * 0.34f, cy - rimR * 0.36f),
          radius = rimR * 0.55f,
        ),
      radius = rimR * 0.55f,
      center = Offset(cx - rimR * 0.34f, cy - rimR * 0.36f),
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x16A855F7), Color.Transparent),
          center = Offset(cx + rimR * 0.30f, cy - rimR * 0.20f),
          radius = rimR * 0.50f,
        ),
      radius = rimR * 0.50f,
      center = Offset(cx + rimR * 0.30f, cy - rimR * 0.20f),
    )
    for (s in 0 until 28) {
      val seedA = (s * 47 + ship.id * 13) % 360
      val seedR = (((s * 31 + 17) % 88) / 100f) * rimR * 0.94f
      val rad = Math.toRadians(seedA.toDouble() + t * (1.2 + (s % 3) * 0.4)).toFloat()
      val sx = cx + cos(rad) * seedR
      val sy = cy + sin(rad) * seedR
      val alpha = 0.20f + 0.34f * (0.5f + 0.5f * sin(t * 2.0f + s))
      drawCircle(
        color = if (s % 5 == 0) Color(0xFF38BDF8).copy(alpha = alpha) else Color.White.copy(alpha = alpha),
        radius = if (s % 6 == 0) 1.4.dp.toPx() else 0.85.dp.toPx(),
        center = Offset(sx, sy),
      )
    }

    drawCircle(
      brush =
        Brush.radialGradient(
          colorStops =
            arrayOf(
              0.84f to Color.Transparent,
              0.94f to Color(0x3838BDF8),
              0.98f to Color(0x70A855F7),
              1.00f to Color.Transparent,
            ),
          center = Offset(cx, cy),
          radius = rimR,
        ),
      radius = rimR,
      center = Offset(cx, cy),
    )

    val minDim = min(w, h)
    val worldScale = if (minDim > 32f) (minDim / 1180f) else 0.30f
    val nowSpinRad = t * (PI.toFloat() * 2f / 0.9f)

    // 2. 100% Native World-Space Single-Source Playfield Entity Renderer Pass (1:1 playfield world coordinates)
    drawIntoCanvas { canvas ->
      val nc = canvas.nativeCanvas
      nc.save()
      nc.translate(cx, cy)
      nc.scale(worldScale, worldScale)

      // 2a. Siege / Mine Air-Burst Shockwave Rings
      if (simState.siegeShockTimer > 0f) {
        val prog = (1f - simState.siegeShockTimer / 0.58f).coerceIn(0f, 1f)
        val shockR = 62f + prog * 185f
        RiftPlayfieldEntityRenderer.drawShockwaveRing(nc, simState.siegeShockX, simState.siegeShockY, shockR, 248f, 0xFFEF4444.toInt())
        RiftPlayfieldEntityRenderer.drawShockwaveRing(nc, simState.siegeShockX, simState.siegeShockY, shockR * 0.72f, 248f, 0xFFFACC15.toInt())
      }

      // 2b. Active Secondary Fields, Beams & Volumetric Stasis Dome
      if (simState.fieldTimer > 0f) {
        val lifeFrac = (simState.fieldTimer / simState.fieldDuration.coerceAtLeast(0.5f)).coerceIn(0f, 1f)
        val muzzleX = simState.pX + cos(simState.pAng) * 38f
        val muzzleY = simState.pY + sin(simState.pAng) * 38f
        when (simState.fieldKind) {
          "INTERDICTOR_DOME" -> {
            RiftPlayfieldEntityRenderer.drawStasisContainmentDome(
              canvas = nc,
              cx = simState.fieldX,
              cy = simState.fieldY,
              radius = RiftCalibrationState.interdictorBubbleRadius,
              timeSec = t,
              fadeAlpha = (lifeFrac * 1.4f).coerceIn(0.25f, 1f),
              lastIngressAngle = simState.lastDomeIngressAngle,
              lastIngressTimer = simState.lastDomeIngressTimer,
            )
          }
          "FLUX_REGEN_AOE" -> {
            RiftPlayfieldEntityRenderer.drawFluxConduitField(
              canvas = nc,
              cx = simState.pX,
              cy = simState.pY,
              radius = 240f,
              lifeFrac = lifeFrac,
              timeSec = t,
              isAllied = true,
            )
          }
          "PLASMA_SHIELD" -> {
            RiftPlayfieldEntityRenderer.drawPlasmaShieldCorona(
              canvas = nc,
              cx = simState.pX,
              cy = simState.pY,
              radius = 210f,
              stacks = 1,
              timeSec = t,
            )
          }
          "EMP" -> {
            val prog = (1f - simState.fieldTimer / simState.fieldDuration.coerceAtLeast(0.4f)).coerceIn(0f, 1f)
            val empR = (prog * RiftCalibrationState.empPulseRadius).coerceAtLeast(12f)
            RiftPlayfieldEntityRenderer.drawShockwaveRing(nc, simState.fieldX, simState.fieldY, empR, RiftCalibrationState.empPulseRadius, 0xFFA855F7.toInt())
            RiftPlayfieldEntityRenderer.drawShockwaveRing(nc, simState.fieldX, simState.fieldY, empR * 0.78f, RiftCalibrationState.empPulseRadius, 0xFF00F5D4.toInt())
          }
          "LANCE_BEAM" -> {
            if (simState.tRespawnTimer <= 0f) {
              RiftPlayfieldEntityRenderer.drawLanceBeam(
                canvas = nc,
                muzzleX = muzzleX,
                muzzleY = muzzleY,
                endX = simState.tX,
                endY = simState.tY,
                widthPx = 22f,
                tSec = t,
              )
            }
          }
          "TRACTOR_BEAM" -> {
            if (simState.tRespawnTimer <= 0f) {
              RiftPlayfieldEntityRenderer.drawTractorWeb(
                canvas = nc,
                muzzleX = muzzleX,
                muzzleY = muzzleY,
                targetX = simState.tX,
                targetY = simState.tY,
                targetRadius = 44f,
                tSec = t,
              )
            }
          }
        }
      }

      // 2c. All Primary Bullets & Secondary Ordnance (Mines, Siege, Chakram, Swarm Drones, Shatter Shards)
      for (b in simState.bullets) {
        if (!b.active) continue
        if (b.isSecondary) {
          RiftPlayfieldEntityRenderer.drawSecondaryOrdnance(
            canvas = nc,
            type = b.visualKind,
            x = b.x,
            y = b.y,
            vx = b.vx,
            vy = b.vy,
            radius = b.radius,
            projScale = 1.0f,
            tSec = t,
            nowSpinRad = nowSpinRad,
            isFriendly = true,
            ownerHash = ship.id,
          )
        } else {
          RiftPlayfieldEntityRenderer.drawPrimaryProjectile(
            canvas = nc,
            x = b.x,
            y = b.y,
            vx = b.vx,
            vy = b.vy,
            archetype = b.visualKind,
            colorInt = b.colorArgb.toInt(),
            projScale = 1.0f,
            nowSpinRad = nowSpinRad,
            isOvercharged = b.isOvercharged,
            streamIndex = b.streamIndex,
          )
        }
      }

      // 2d. Real Hostile Opponent Ship + Drop Shadow + Directional Shield Impact Ripple + Flux Bar
      if (simState.tRespawnTimer <= 0f) {
        RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = nc,
          bmp = opponentBmp,
          cx = simState.tX,
          cy = simState.tY,
          headingRad = simState.tAng,
          drawSize = 88f,
          skinStyleOverride = 0,
          shipId = 0,
          tSec = t,
        )
        if (simState.tHitFlash > 0.04f) {
          RiftPlayfieldEntityRenderer.drawShieldImpactRipple(
            canvas = nc,
            cx = simState.tX,
            cy = simState.tY,
            shipRadius = 44f,
            impactAngle = simState.tHitAngle,
            intensity = simState.tHitFlash,
          )
        }
        val tBarW = 72f
        val tBarY = simState.tY - 56f
        val tFrac = (simState.tFlux / simState.tMaxFlux).coerceIn(0f, 1f)
        nc.drawLine(simState.tX - tBarW * 0.5f, tBarY, simState.tX + tBarW * 0.5f, tBarY, fluxBarBgPaint)
        fluxBarFillPaint.color = 0xFFFB7185.toInt()
        nc.drawLine(simState.tX - tBarW * 0.5f, tBarY, simState.tX - tBarW * 0.5f + tBarW * tFrac, tBarY, fluxBarFillPaint)
      }

      // 2e. Holo Phantom Decoy & Phase Dash Afterimages
      if (simState.phantomTimer > 0f) {
        val phAlpha = ((simState.phantomTimer / 0.6f).coerceIn(0.25f, 1f) * 185f).roundToInt()
        RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = nc,
          bmp = shipBmp,
          cx = simState.phantomX,
          cy = simState.phantomY,
          headingRad = simState.phantomAng,
          drawSize = 88f,
          alphaInt = phAlpha,
          shipId = 0,
          tSec = t,
        )
      }
      for (e in simState.dashEchoes) {
        if (e.alpha > 0.03f) {
          RiftPlayfieldEntityRenderer.drawShipWithShadow(
            canvas = nc,
            bmp = shipBmp,
            cx = e.x,
            cy = e.y,
            headingRad = e.angle,
            drawSize = 88f,
            alphaInt = (e.alpha * 175f).roundToInt(),
            shipId = 0,
            tSec = t,
          )
        }
      }

      // 2f. Selected Ship + Drop Shadow + Cloak + Pulsar Live Hull FX + Resonance Leader Halo + Hex Emergence Phase Shield + Flux Bar
      RiftPlayfieldEntityRenderer.drawShipWithShadow(
        canvas = nc,
        bmp = shipBmp,
        cx = simState.pX,
        cy = simState.pY,
        headingRad = simState.pAng,
        drawSize = 88f,
        isCloaked = simState.pCloakTimer > 0f,
        skinStyleOverride = skinId.coerceIn(0, 5),
        shipId = ship.id,
        speedRatio = (hypot(simState.pVx, simState.pVy) / ship.topSpeed.coerceAtLeast(1f)).coerceIn(0f, 1.35f),
        isAfterburner = simState.pDashTimer > 0f,
        isPhaseShieldActive = simState.pDashTimer > 0f,
        tSec = t,
      )
      val haloId = activeHaloStyleId.coerceIn(0, 4)
      if (haloId > 0 && simState.pCloakTimer <= 0f) {
        RiftPlayfieldEntityRenderer.drawResonanceLeaderHalo(
          canvas = nc,
          cx = simState.pX,
          cy = simState.pY,
          baseRadius = 50f,
          style = if (haloId == 4) 0 else haloId,
          tSec = t,
          alphaScale = 1.0f,
        )
      }
      if (simState.pDashTimer > 0f) {
        RiftPlayfieldEntityRenderer.drawEmergenceHexShield(
          canvas = nc,
          cx = simState.pX,
          cy = simState.pY,
          domeR = 49f,
          frac = (simState.pDashTimer / 0.72f).coerceIn(0f, 1f),
          phaseShieldTimer = simState.pDashTimer,
          tSec = t,
        )
      }
      val pBarW = 72f
      val pBarY = simState.pY - 56f
      val pFrac = (simState.pFlux / ship.maxFlux).coerceIn(0f, 1f)
      nc.drawLine(simState.pX - pBarW * 0.5f, pBarY, simState.pX + pBarW * 0.5f, pBarY, fluxBarBgPaint)
      fluxBarFillPaint.color = 0xFF00F5D4.toInt()
      nc.drawLine(simState.pX - pBarW * 0.5f, pBarY, simState.pX - pBarW * 0.5f + pBarW * pFrac, pBarY, fluxBarFillPaint)

      // 2g. Live Kill Finisher Detonation Burst (Styles 0..5)
      if (simState.finisherTimer > 0f) {
        val finProg = (1f - simState.finisherTimer / simState.finisherDuration).coerceIn(0f, 1f)
        RiftPlayfieldEntityRenderer.drawKillFinisherBurst(
          canvas = nc,
          cx = simState.finisherX,
          cy = simState.finisherY,
          style = activeFinisherId.coerceIn(0, 5),
          progress = finProg,
          scale = 0.85f,
        )
      }

      nc.restore()
    }

    // 3. Gentle Radial Bottom Feather for Legible Floating Lower Telemetry
    drawRect(
      brush =
        Brush.verticalGradient(
          colorStops =
            arrayOf(
              0.00f to Color.Transparent,
              (combatFloorFraction - 0.04f).coerceIn(0.25f, 0.55f) to Color.Transparent,
              (combatFloorFraction + 0.14f).coerceIn(0.45f, 0.72f) to Color(0xB8040B18),
              1.00f to Color(0xE8020611),
            ),
          startY = 0f,
          endY = h,
        ),
    )
  }
}

@Composable
internal fun CircularPromptStatBar(
  modifier: Modifier = Modifier,
  label: String,
  fraction: Float,
  color: Color,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Text(
      text = label,
      color = Color(0xFF94A3B8),
      fontSize = 7.6.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
    )
    Canvas(modifier = Modifier.weight(1f).height(6.dp)) {
      val cy = size.height * 0.5f
      val fillX = (size.width * fraction.coerceIn(0.06f, 1f)).coerceAtLeast(3.dp.toPx())
      drawLine(
        color = Color(0x4438BDF8),
        start = Offset(0f, cy),
        end = Offset(size.width, cy),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        brush = Brush.horizontalGradient(listOf(color.copy(alpha = 0.55f), color, Color.White)),
        start = Offset(0f, cy),
        end = Offset(fillX, cy),
        strokeWidth = 2.6.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawCircle(color = Color.White, radius = 2.0.dp.toPx(), center = Offset(fillX, cy))
    }
  }
}



private enum class OverwatchLeaderboardTab {
  GLOBAL_TOP,
  BY_SHIP,
  SYNDICATES,
}

private data class OverwatchPilotStandingRow(
  val uidKey: String,
  val callsign: String,
  val syndicateTag: String,
  val shipId: Int,
  val resonance: Int,
  val isLocalPilot: Boolean,
)

private data class OverwatchSyndicateStandingRow(
  val tag: String,
  val name: String,
  val memberCount: Int,
  val combinedResonance: Long,
  val isLocalSyndicate: Boolean,
)

private fun isHumanPilotEntryValid(uid: String, callsign: String): Boolean {
  val normUid = uid.trim().lowercase(Locale.US)
  val normCall = callsign.trim().uppercase(Locale.US)
  if (normCall.isBlank()) return false
  if (normUid.startsWith("bot_") || normUid.contains("bot_pilot")) return false
  if (normCall.startsWith("[BOT]") || normCall.startsWith("BOT_") || normCall.startsWith("RFT-")) return false
  return true
}

private fun canonicalLeaderboardShipLabel(shipId: Int): String {
  val clamped = shipId.coerceIn(1, 10)
  if (clamped == 10) return "RIFT FRAME"
  return RiftCodex.getShipById(clamped).name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
}

@Composable
private fun OverwatchResonanceLeaderboardView(
  currentUserId: String,
  localCallsign: String,
  localSyndicateTag: String,
  localLiveResonance: Int,
  localActiveShipId: Int,
  resolveLocalShipResonance: (Int) -> Int,
  cloudLeaderboardEntries: List<LeaderboardEntry>,
  onlineHumanPilots: List<LivePilotState>,
  syndicateDirectory: List<SyndicateInfo>,
  onDismissPrompt: () -> Unit,
) {
  var selectedTab by remember { mutableStateOf(OverwatchLeaderboardTab.GLOBAL_TOP) }
  var selectedShipFilter by remember { mutableIntStateOf(localActiveShipId.coerceIn(1, 10)) }

  val cleanLocalTag =
    remember(localSyndicateTag) {
      localSyndicateTag
        .trim()
        .uppercase(Locale.US)
        .takeIf { it !in setOf("GUEST", "RFT", "NONE", "SOLO", "UNAFFILIATED", "FREE", "BOT") }
        .orEmpty()
    }

  val globalStandings =
    remember(
      cloudLeaderboardEntries,
      onlineHumanPilots,
      currentUserId,
      localCallsign,
      cleanLocalTag,
      localLiveResonance,
      localActiveShipId,
    ) {
      val byPilotKey = LinkedHashMap<String, OverwatchPilotStandingRow>()
      val normSelfUid = currentUserId.trim().lowercase(Locale.US)
      val normSelfCall = localCallsign.trim().uppercase(Locale.US)

      for (entry in cloudLeaderboardEntries) {
        val rawUid = entry.userId.ifBlank { entry.id }.trim()
        if (!isHumanPilotEntryValid(rawUid, entry.callsign)) continue
        val key = rawUid.lowercase(Locale.US).ifBlank { entry.callsign.trim().lowercase(Locale.US) }
        val isSelf =
          (normSelfUid.isNotBlank() && key == normSelfUid) ||
            (normSelfCall.isNotBlank() && entry.callsign.trim().equals(normSelfCall, ignoreCase = true))
        val cleanTag =
          entry.syndicateTag
            .trim()
            .uppercase(Locale.US)
            .takeIf { it !in setOf("GUEST", "RFT", "NONE", "SOLO", "UNAFFILIATED", "FREE", "BOT") }
            .orEmpty()
        val score = maxOf(entry.pvpBounty, entry.allTimeBounty).toInt().coerceAtLeast(0)
        val ship = entry.shipId.toInt().coerceIn(1, 10)
        val prev = byPilotKey[key]
        if (prev == null || score > prev.resonance) {
          byPilotKey[key] =
            OverwatchPilotStandingRow(
              uidKey = key,
              callsign = entry.callsign.trim().uppercase(Locale.US),
              syndicateTag = if (isSelf && cleanLocalTag.isNotBlank()) cleanLocalTag else cleanTag,
              shipId = ship,
              resonance = if (isSelf) maxOf(score, localLiveResonance) else score,
              isLocalPilot = isSelf,
            )
        }
      }

      for (live in onlineHumanPilots) {
        val rawUid = live.userId.ifBlank { live.id }.trim()
        if (!isHumanPilotEntryValid(rawUid, live.callsign)) continue
        val key = rawUid.lowercase(Locale.US).ifBlank { live.callsign.trim().lowercase(Locale.US) }
        val isSelf =
          (normSelfUid.isNotBlank() && key == normSelfUid) ||
            (normSelfCall.isNotBlank() && live.callsign.trim().equals(normSelfCall, ignoreCase = true))
        val cleanTag =
          live.syndicateTag
            .trim()
            .uppercase(Locale.US)
            .takeIf { it !in setOf("GUEST", "RFT", "NONE", "SOLO", "UNAFFILIATED", "FREE", "BOT") }
            .orEmpty()
        val score = (if (live.liveResonance > 0L) live.liveResonance else live.bounty).toInt().coerceAtLeast(0)
        val ship = live.shipId.toInt().coerceIn(1, 10)
        val prev = byPilotKey[key]
        if (prev == null || score >= prev.resonance) {
          byPilotKey[key] =
            OverwatchPilotStandingRow(
              uidKey = key,
              callsign = live.callsign.trim().uppercase(Locale.US),
              syndicateTag = if (isSelf && cleanLocalTag.isNotBlank()) cleanLocalTag else cleanTag.ifBlank { prev?.syndicateTag.orEmpty() },
              shipId = ship,
              resonance = if (isSelf) maxOf(score, localLiveResonance) else maxOf(score, prev?.resonance ?: 0),
              isLocalPilot = isSelf || prev?.isLocalPilot == true,
            )
        }
      }

      if (normSelfCall.isNotBlank() && byPilotKey.values.none { it.isLocalPilot }) {
        val selfKey = normSelfUid.ifBlank { "local_self" }
        byPilotKey[selfKey] =
          OverwatchPilotStandingRow(
            uidKey = selfKey,
            callsign = normSelfCall,
            syndicateTag = cleanLocalTag,
            shipId = localActiveShipId.coerceIn(1, 10),
            resonance = localLiveResonance.coerceAtLeast(0),
            isLocalPilot = true,
          )
      }

      byPilotKey.values
        .sortedWith(
          compareByDescending<OverwatchPilotStandingRow> { it.resonance }
            .thenByDescending { it.isLocalPilot }
            .thenBy { it.callsign }
        )
        .take(25)
    }

  val shipStandings =
    remember(
      globalStandings,
      selectedShipFilter,
      localCallsign,
      cleanLocalTag,
      currentUserId,
      localLiveResonance,
    ) {
      val localShipRes = resolveLocalShipResonance(selectedShipFilter).coerceAtLeast(0)
      val filtered =
        globalStandings
          .mapNotNull { row ->
            when {
              row.isLocalPilot ->
                if (localShipRes > 0 || row.shipId == selectedShipFilter) {
                  row.copy(
                    shipId = selectedShipFilter,
                    resonance = if (localShipRes > 0) localShipRes else row.resonance,
                  )
                } else {
                  null
                }
              row.shipId == selectedShipFilter -> row
              else -> null
            }
          }
          .toMutableList()
      if (localCallsign.isNotBlank() && localShipRes > 0 && filtered.none { it.isLocalPilot }) {
        filtered.add(
          OverwatchPilotStandingRow(
            uidKey = currentUserId.ifBlank { "local_self" },
            callsign = localCallsign.trim().uppercase(Locale.US),
            syndicateTag = cleanLocalTag,
            shipId = selectedShipFilter,
            resonance = localShipRes,
            isLocalPilot = true,
          )
        )
      }
      filtered
        .sortedWith(
          compareByDescending<OverwatchPilotStandingRow> { it.resonance }
            .thenByDescending { it.isLocalPilot }
            .thenBy { it.callsign }
        )
        .take(25)
    }

  val syndicateStandings =
    remember(syndicateDirectory, globalStandings, cleanLocalTag) {
      val byTag = LinkedHashMap<String, OverwatchSyndicateStandingRow>()
      for (syn in syndicateDirectory) {
        if (!syn.isRealPlayerFoundedSyndicate()) continue
        val tag = syn.tag.trim().uppercase(Locale.US)
        if (tag.isBlank()) continue
        byTag[tag] =
          OverwatchSyndicateStandingRow(
            tag = tag,
            name = syn.name.trim().ifBlank { "[$tag] SYNDICATE" }.uppercase(Locale.US),
            memberCount = syn.memberCount.coerceAtLeast(1),
            combinedResonance = syn.combinedBounty.coerceAtLeast(0L),
            isLocalSyndicate = cleanLocalTag.isNotBlank() && tag == cleanLocalTag,
          )
      }
      val pilotGrouped = globalStandings.filter { it.syndicateTag.isNotBlank() }.groupBy { it.syndicateTag }
      for ((tag, members) in pilotGrouped) {
        val summed = members.sumOf { it.resonance.toLong().coerceAtLeast(0L) }
        val existing = byTag[tag]
        byTag[tag] =
          if (existing != null) {
            existing.copy(
              memberCount = maxOf(existing.memberCount, members.size),
              combinedResonance = maxOf(existing.combinedResonance, summed),
              isLocalSyndicate = existing.isLocalSyndicate || (cleanLocalTag.isNotBlank() && tag == cleanLocalTag),
            )
          } else {
            OverwatchSyndicateStandingRow(
              tag = tag,
              name = "[$tag] SYNDICATE",
              memberCount = members.size.coerceAtLeast(1),
              combinedResonance = summed,
              isLocalSyndicate = cleanLocalTag.isNotBlank() && tag == cleanLocalTag,
            )
          }
      }
      byTag.values
        .sortedWith(
          compareByDescending<OverwatchSyndicateStandingRow> { it.combinedResonance }
            .thenByDescending { it.memberCount }
            .thenBy { it.tag }
        )
        .take(25)
    }

  Column(
    modifier = Modifier.fillMaxWidth(0.88f).testTag("overwatch_resonance_leaderboard"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      ResonanceCrestIcon(sizeDp = 15.dp)
      Text(
        text = "RESONANCE LEADERBOARDS",
        color = Color(0xFFFFD700),
        fontSize = 10.6.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 0.6.sp,
        maxLines = 1,
      )
    }

    // Borderless Laser-Underlined Filter Tabs (>= 48.dp touch targets): GLOBAL TOP | BY SHIP | SYNDICATES
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val tabs =
        listOf(
          Triple(OverwatchLeaderboardTab.GLOBAL_TOP, "GLOBAL TOP", "overwatch_lb_tab_global"),
          Triple(OverwatchLeaderboardTab.BY_SHIP, "BY SHIP", "overwatch_lb_tab_ship"),
          Triple(OverwatchLeaderboardTab.SYNDICATES, "SYNDICATES", "overwatch_lb_tab_syndicates"),
        )
      tabs.forEach { (tab, label, tag) ->
        val active = selectedTab == tab
        Box(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .cockpitReticleSurface(
                accent = Color(0xFF00F5D4),
                isSelected = active,
                drawCornerTicks = false,
                featherAlpha = if (active) 0.42f else 0.14f,
              )
              .clickable { selectedTab = tab }
              .padding(horizontal = 4.dp)
              .testTag(tag),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            color = if (active) Color.White else Color(0xFF7C93B0),
            fontSize = 8.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    // Borderless Hull Selector Row when BY SHIP is active (>= 48.dp touch targets)
    if (selectedTab == OverwatchLeaderboardTab.BY_SHIP) {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        for (hullId in 1..10) {
          val selectedHull = selectedShipFilter == hullId
          val shortHull = canonicalLeaderboardShipLabel(hullId)
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .height(48.dp)
                .cockpitReticleSurface(
                  accent = Color(0xFFFFD700),
                  isSelected = selectedHull,
                  drawCornerTicks = false,
                  featherAlpha = if (selectedHull) 0.44f else 0.14f,
                )
                .clickable { selectedShipFilter = hullId }
                .padding(horizontal = 7.dp)
                .testTag("overwatch_lb_ship_chip_$hullId"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (selectedHull) "< $shortHull >" else shortHull,
              color = if (selectedHull) Color(0xFFFFD700) else Color(0xFF7C93B0),
              fontSize = 8.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }
        }
      }
    }

    // Scrollable Borderless Tapered Light-Sweep Standings List (#1..#25)
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 68.dp, max = if (selectedTab == OverwatchLeaderboardTab.BY_SHIP) 96.dp else 136.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      when (selectedTab) {
        OverwatchLeaderboardTab.GLOBAL_TOP,
        OverwatchLeaderboardTab.BY_SHIP -> {
          val rows = if (selectedTab == OverwatchLeaderboardTab.GLOBAL_TOP) globalStandings else shipStandings
          if (rows.isEmpty()) {
            Text(
              text = "No pilots logged on ${canonicalLeaderboardShipLabel(selectedShipFilter)} yet.",
              color = Color(0xFF94A3B8),
              fontSize = 8.6.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            )
          } else {
            rows.forEachIndexed { idx, row ->
              val rankNum = idx + 1
              val rowAccent =
                when {
                  rankNum == 1 -> Color(0xFFFACC15)
                  row.isLocalPilot -> Color(0xFF00F5D4)
                  else -> Color(0xFFE2E8F0)
                }
              val sweepTint =
                when {
                  rankNum == 1 -> Color(0x34FACC15)
                  row.isLocalPilot -> Color(0x2C00F5D4)
                  else -> Color(0x5A040C1C)
                }
              val synPrefix = if (row.syndicateTag.isNotBlank()) "[${row.syndicateTag}] " else ""
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .drawBehind {
                      drawRect(
                        brush =
                          Brush.horizontalGradient(
                            colorStops =
                              arrayOf(
                                0.00f to Color.Transparent,
                                0.14f to sweepTint,
                                0.86f to sweepTint,
                                1.00f to Color.Transparent,
                              ),
                          ),
                      )
                      if (rankNum == 1 || row.isLocalPilot) {
                        val yB = size.height - 1.dp.toPx()
                        drawLine(
                          brush =
                            Brush.horizontalGradient(
                              listOf(Color.Transparent, rowAccent.copy(alpha = 0.72f), Color.Transparent),
                            ),
                          start = Offset(0f, yB),
                          end = Offset(size.width, yB),
                          strokeWidth = 1.0.dp.toPx(),
                        )
                      }
                    }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "#$rankNum",
                  color = if (rankNum == 1) Color(0xFFFACC15) else Color(0xFF38BDF8),
                  fontSize = 8.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  modifier = Modifier.width(26.dp),
                )
                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                  Text(
                    text = "$synPrefix${row.callsign}",
                    color = rowAccent,
                    fontSize = 9.0.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = canonicalLeaderboardShipLabel(row.shipId),
                    color = Color(0xFF94A3B8),
                    fontSize = 7.6.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  ResonanceCrestIcon(sizeDp = 11.dp)
                  Text(
                    text = formatOverwatchResonance(row.resonance),
                    color = if (rankNum == 1) Color(0xFFFACC15) else Color(0xFF00F5D4),
                    fontSize = 9.0.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
        OverwatchLeaderboardTab.SYNDICATES -> {
          if (syndicateStandings.isEmpty()) {
            Text(
              text = "No chartered player Syndicates ranked yet.",
              color = Color(0xFF94A3B8),
              fontSize = 8.6.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            )
          } else {
            syndicateStandings.forEachIndexed { idx, syn ->
              val rankNum = idx + 1
              val synAccent =
                when {
                  rankNum == 1 -> Color(0xFFFACC15)
                  syn.isLocalSyndicate -> Color(0xFF00F5D4)
                  else -> Color.White
                }
              val sweepTint =
                when {
                  rankNum == 1 -> Color(0x34FACC15)
                  syn.isLocalSyndicate -> Color(0x2C00F5D4)
                  else -> Color(0x5A040C1C)
                }
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .drawBehind {
                      drawRect(
                        brush =
                          Brush.horizontalGradient(
                            colorStops =
                              arrayOf(
                                0.00f to Color.Transparent,
                                0.14f to sweepTint,
                                0.86f to sweepTint,
                                1.00f to Color.Transparent,
                              ),
                          ),
                      )
                      if (rankNum == 1 || syn.isLocalSyndicate) {
                        val yB = size.height - 1.dp.toPx()
                        drawLine(
                          brush =
                            Brush.horizontalGradient(
                              listOf(Color.Transparent, synAccent.copy(alpha = 0.72f), Color.Transparent),
                            ),
                          start = Offset(0f, yB),
                          end = Offset(size.width, yB),
                          strokeWidth = 1.0.dp.toPx(),
                        )
                      }
                    }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "#$rankNum",
                  color = if (rankNum == 1) Color(0xFFFACC15) else Color(0xFF38BDF8),
                  fontSize = 8.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  modifier = Modifier.width(26.dp),
                )
                Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                  Text(
                    text = "[${syn.tag}] ${syn.name}",
                    color = synAccent,
                    fontSize = 8.8.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = if (syn.memberCount == 1) "1 PILOT" else "${syn.memberCount} PILOTS",
                    color = Color(0xFF94A3B8),
                    fontSize = 7.6.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  ResonanceCrestIcon(sizeDp = 11.dp)
                  Text(
                    text = String.format(Locale.US, "%,d", syn.combinedResonance),
                    color = if (rankNum == 1) Color(0xFFFACC15) else Color(0xFF00F5D4),
                    fontSize = 9.0.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }
    }

    Box(
      modifier =
        Modifier.minimumInteractiveComponentSize()
          .height(48.dp)
          .cockpitReticleSurface(
            accent = Color(0xFF38BDF8),
            isSelected = true,
            drawCornerTicks = false,
            featherAlpha = 0.36f,
          )
          .clickable { onDismissPrompt() }
          .padding(horizontal = 16.dp)
          .testTag("overwatch_leaderboard_close_button"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "< CLOSE >",
        color = Color(0xFFE2E8F0),
        fontSize = 8.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
      )
    }
  }
}

@Composable
private fun ConduitLeftDirectivesBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  liveResonance: Int,
  conduitTier: com.example.engine.ConduitRankTier,
  directives: List<DailyConduitDirective>,
  isSweepClaimed: Boolean,
  onBackToHub: () -> Unit,
  onOpenLeaderboards: () -> Unit = {},
  onClaimDirective: (Int) -> Unit,
  onRerollDirective: (Int) -> Unit,
  onClaimSweep: () -> Unit,
  onInspectDirective: (DailyConduitDirective) -> Unit = {},
) {
  val nextMilestone = remember(liveResonance) { RiftProgressionCatalog.getNextConduitTierThreshold(liveResonance) }
  val tierProgress = remember(liveResonance) { RiftProgressionCatalog.getConduitProgressFraction(liveResonance) }
  val allClaimed = directives.size >= 3 && directives.all { it.claimed }

  Column(
    modifier = Modifier.fillMaxSize().testTag("conduit_left_directives_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = "RIFT CONDUIT",
      accent = Color(0xFFFFD700),
      trailingLabel = "STANDINGS",
      trailingTag = "conduit_open_leaderboards",
      onTrailingClick = onOpenLeaderboards,
      onBackToHub = onBackToHub,
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      // Rank Tier Progress Pod
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .chamferedSciFiPodSurface(
              isRightSide = false,
              primaryBorder = Color(0xFFFFD700),
              secondaryBorder = Color(0xFF00F5D4),
            )
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = conduitTier.title.uppercase(Locale.US),
            color = Color(0xFFF8FAFC),
            fontSize = 10.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 6.dp),
          )
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ResonanceCrestIcon(sizeDp = 12.dp)
            Text(
              text = String.format(Locale.US, "%,d", liveResonance),
              color = Color(0xFFFFD700),
              fontSize = 9.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
            )
          }
        }
        CircularPromptStatBar(
          modifier = Modifier.fillMaxWidth(),
          label = "NEXT",
          fraction = tierProgress,
          color = Color(0xFF00F5D4),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "NEXT TIER: ${nextMilestone.second} @",
            color = Color(0xFF94A3B8),
            fontSize = 8.6.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          ResonanceCrestIcon(sizeDp = 10.5.dp)
          Text(
            text = "${nextMilestone.first}",
            color = Color(0xFFFFD700),
            fontSize = 8.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
          )
        }
      }

      directives.forEach { dir ->
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .chamferedSciFiPodSurface(
                isRightSide = false,
                primaryBorder = if (dir.isComplete && !dir.claimed) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                secondaryBorder = Color(0xFF091528),
              )
              .clickable { onInspectDirective(dir) }
              .padding(horizontal = 8.dp, vertical = 6.dp)
              .testTag("conduit_directive_card_${dir.slotIndex}"),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = dir.title.uppercase(Locale.US),
              color = Color(0xFFF8FAFC),
              fontSize = 10.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).padding(end = 6.dp),
            )
            Text(
              text = "BRIEF >",
              color = Color(0xFF38BDF8),
              fontSize = 8.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "${dir.progressValue}/${dir.targetValue} •",
              color = Color(0xFFCBD5E1),
              fontSize = 8.8.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
            )
            val directiveShardIconResId = rememberHubChromeDrawableResId("ic_hub_rift_shard_3d")
            HubContrastIconBadge(
              badgeSizeDp = 26.dp,
              borderColor = Color(0x55C084FC),
            ) {
              if (directiveShardIconResId != 0) {
                Image(
                  painter = rememberHubHighQualityBitmapPainter(directiveShardIconResId),
                  contentDescription = "Rift Shard reward",
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.size(22.dp),
                )
              } else {
                RiftShardGemIcon(sizeDp = 22.dp)
              }
            }
            Text(
              text = "+${dir.shardReward} •",
              color = Color(0xFF38BDF8),
              fontSize = 8.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
            )
            ResonanceCrestIcon(sizeDp = 14.dp)
            Text(
              text = "+${dir.resonanceReward}",
              color = Color(0xFFFFD700),
              fontSize = 8.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val canClaim = dir.isComplete && !dir.claimed
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .cockpitReticleSurface(
                    accent = if (canClaim) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                    isSelected = canClaim,
                    drawCornerTicks = canClaim,
                    featherAlpha = if (canClaim) 0.48f else 0.16f,
                  )
                  .then(
                    if (canClaim) {
                      Modifier.clickable { onClaimDirective(dir.slotIndex) }
                    } else {
                      Modifier
                    }
                  )
                  .padding(horizontal = 10.dp)
                  .testTag("conduit_claim_slot_${dir.slotIndex}"),
              contentAlignment = Alignment.CenterStart,
            ) {
              Text(
                text = when {
                  dir.claimed -> "CLAIMED"
                  dir.isComplete -> "CLAIM >"
                  else -> "IN PROGRESS"
                },
                color = if (canClaim) Color.White else Color(0xFF7C93B0),
                fontSize = 8.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (!dir.claimed && !dir.isComplete) {
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clickable { onRerollDirective(dir.slotIndex) }
                    .padding(horizontal = 6.dp)
                    .testTag("conduit_reroll_slot_${dir.slotIndex}"),
                contentAlignment = Alignment.CenterEnd,
              ) {
                Text(
                  text = "REROLL",
                  color = Color(0xFFFACC15),
                  fontSize = 8.2.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  softWrap = false,
                )
              }
            }
          }
        }
      }

      if (allClaimed && !isSweepClaimed) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .cockpitReticleSurface(
                accent = Color(0xFFFFD700),
                isSelected = true,
                drawCornerTicks = true,
                featherAlpha = 0.52f,
              )
              .clickable { onClaimSweep() }
              .testTag("conduit_claim_sweep_bonus"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "CLAIM DAILY SWEEP BONUS >>",
            color = Color(0xFFFFD700),
            fontSize = 9.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}



@Composable
private fun OverwatchInspectLeftInfoBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  activeInstance: OverwatchRiftInstance,
  liveRemainingSec: Int,
  liveAvgResonance: Int,
  realHumanCount: Int,
  onBackToHub: () -> Unit,
  onRiftIn: () -> Unit,
  onOpenActiveRifts: () -> Unit,
) {
  val countdownText = remember(liveRemainingSec) { formatOverwatchTimerMmSs(liveRemainingSec) }
  val customCfg = activeInstance.customConfig
  val modeSummary =
    when {
      customCfg != null ->
        "Player-created Custom Rift (${customCfg.baseMode.name.replace("_", " ")}). Damage Taken ${(customCfg.damageTakenScalePct)}% • Weapon Flux Cost ${(customCfg.weaponFluxCostScalePct)}% • Speed ${String.format(Locale.US, "%.2fx", customCfg.speedMult)}."
      activeInstance.rankedMode == RankedGameMode.FLUX_CORE ->
        "Two teams battle around Rift Station Sanctuary to secure and escort the Flux Core while contesting Supply Crates and Playfield Rifts."
      activeInstance.rankedMode == RankedGameMode.FRACTURE ->
        "Team battle across a ruined concentric-ring Rift Station with linked North and South Phase Rifts and a contested center ring granting +35% Flux recharge to the holding team."
      else ->
        "Open free-for-all sector combat around Rift Station Sanctuary. Build Resonance, harvest Supply Crates, and ride Playfield Rifts."
    }

  Column(
    modifier = Modifier.fillMaxSize().testTag("overwatch_inspect_left_info_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = "RIFT INTEL",
      accent = Color(0xFF00F5D4),
      trailingLabel = "ACTIVE RIFTS >",
      trailingTag = "overwatch_inspect_open_modes",
      onTrailingClick = onOpenActiveRifts,
      onBackToHub = onBackToHub,
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .chamferedSciFiPodSurface(
              isRightSide = false,
              primaryBorder = Color(0xFF00F5D4),
              secondaryBorder = Color(0xFFFFD700),
            )
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = activeInstance.modeTitle.uppercase(Locale.US),
          color = Color(0xFFF8FAFC),
          fontSize = if (isTabletDeck) 10.6.sp else 9.4.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Text(
            text = "$countdownText LEFT ·",
            color = Color(0xFF00F5D4),
            fontSize = 8.2.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
          )
          ResonanceCrestIcon(sizeDp = 12.dp)
          Text(
            text = "${formatOverwatchResonance(liveAvgResonance)} AVG",
            color = Color(0xFFFFD700),
            fontSize = 8.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text =
            if (realHumanCount == 1) "1 REAL PILOT ACTIVE IN SECTOR"
            else "$realHumanCount REAL PILOTS ACTIVE IN SECTOR",
          color = if (realHumanCount > 0) Color(0xFF38BDF8) else Color(0xFF94A3B8),
          fontSize = 7.8.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .chamferedSciFiPodSurface(
              isRightSide = false,
              primaryBorder = Color(0xFF38BDF8),
              secondaryBorder = Color(0xFF091528),
            )
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = if (customCfg != null) "CUSTOM SANDBOX PARAMETERS" else "SECTOR OBJECTIVE",
          color = Color(0xFF38BDF8),
          fontSize = 7.8.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = modeSummary,
          color = Color(0xFFCBD5E1),
          fontSize = 7.6.sp,
          lineHeight = 11.0.sp,
          fontFamily = FontFamily.SansSerif,
        )
      }

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .cockpitReticleSurface(
              accent = Color(0xFF00F5D4),
              isSelected = true,
              drawCornerTicks = true,
              featherAlpha = 0.56f,
            )
            .clickable { onRiftIn() }
            .testTag("overwatch_inspect_rift_in"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "ENTER RIFT >>",
          color = Color.White,
          fontSize = if (isTabletDeck) 10.8.sp else 9.8.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          letterSpacing = 0.7.sp,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun OverwatchInspectRightPilotsBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  pilots: List<SquadronOnlinePilotItem>,
  selectedPilotUid: String,
  currentUserId: String,
  onTapPilot: (SquadronOnlinePilotItem) -> Unit,
  onOpenSquadronBay: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().testTag("overwatch_inspect_right_pilots_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = "PILOTS (${pilots.size})",
      accent = Color(0xFF38BDF8),
      trailingLabel = "SQUADRON >",
      trailingTag = "overwatch_inspect_open_squadron",
      onTrailingClick = onOpenSquadronBay,
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      if (pilots.isEmpty()) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .chamferedSciFiPodSurface(
                isRightSide = true,
                primaryBorder = Color(0xFF38BDF8),
                secondaryBorder = Color(0xFF091528),
              )
              .padding(10.dp),
        ) {
          Text(
            text = "NO OTHER HUMAN PILOTS IN THIS RIFT YET. TAP ENTER RIFT TO CLAIM SECTOR CONTROL.",
            color = Color(0xFF94A3B8),
            fontSize = 7.6.sp,
            lineHeight = 10.8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
          )
        }
      } else {
        pilots.forEach { pilot ->
          val isSelected = selectedPilotUid.isNotBlank() && selectedPilotUid == pilot.uid
          val isSelf = currentUserId.isNotBlank() && pilot.uid == currentUserId
          val shipId = (if (pilot.lockedShipId in 1..10) pilot.lockedShipId else pilot.bestShipId).coerceIn(1, 10)
          val shipName =
            remember(shipId) {
              RiftCodex.getShipById(shipId).name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
            }
          val displayCallsign =
            if (pilot.syndicateTag.isNotBlank()) "[${pilot.syndicateTag}] ${pilot.callsign}"
            else pilot.callsign

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = if (isSelected) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                  secondaryBorder = if (pilot.isInSquadron) Color(0xFFFFD700) else Color(0xFF091528),
                )
                .clickable { if (!isSelf) onTapPilot(pilot) }
                .padding(horizontal = 8.dp, vertical = 5.dp)
                .testTag("overwatch_pilot_${pilot.uid}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
          ) {
            Spinning25dShipWithOrbitingFlux(
              shipId = shipId,
              shipSpinDeg = 0f,
              fluxOrbitRad = 0f,
              isCharged = pilot.isInSquadron,
              isBestShip = true,
              isSelected = isSelected,
              sizeDp = if (isTabletDeck) 44.dp else 36.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = if (isSelf) "$displayCallsign (YOU)" else displayCallsign,
                color = Color(0xFFF8FAFC),
                fontSize = if (isTabletDeck) 8.8.sp else 7.8.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                ResonanceCrestIcon(sizeDp = 10.5.dp)
                Text(
                  text = "${formatOverwatchResonance(pilot.resonance)} • $shipName",
                  color = Color(0xFFFFD700),
                  fontSize = 8.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            if (!isSelf) {
              Text(
                text = if (pilot.isInSquadron) "SQUAD" else "INSPECT >",
                color = if (pilot.isInSquadron) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                fontSize = 8.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun HelmStepperControlRow(
  label: String,
  valueText: String,
  onMinus: () -> Unit,
  onPlus: () -> Unit,
  onTapRow: (() -> Unit)? = null,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 48.dp)
        .chamferedSciFiPodSurface(
          isRightSide = false,
          primaryBorder = Color(0xFF00F5D4),
          secondaryBorder = Color(0xFF38BDF8),
        )
        .let { mod -> if (onTapRow != null) mod.clickable { onTapRow() } else mod }
        .padding(horizontal = 6.dp, vertical = 2.dp),
    verticalArrangement = Arrangement.Center,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(48.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).padding(end = 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = label,
          color = Color(0xFFF1F5F9),
          fontSize = 10.8.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Canvas(modifier = Modifier.fillMaxWidth(0.72f).height(2.5.dp)) {
          val cy = size.height * 0.5f
          drawLine(
            brush =
              Brush.horizontalGradient(
                listOf(Color(0xFF00F5D4), Color(0xFF38BDF8).copy(alpha = 0.72f), Color.Transparent),
              ),
            start = Offset(0f, cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(width = 48.dp, height = 48.dp)
              .clickable { onMinus() },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "<",
            color = Color(0xFF38BDF8),
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
        Text(
          text = valueText,
          color = Color(0xFFFFD700),
          fontSize = 12.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          modifier = Modifier.let { mod -> if (onTapRow != null) mod.clickable { onTapRow() } else mod },
        )
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(width = 48.dp, height = 48.dp)
              .clickable { onPlus() },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = ">",
            color = Color(0xFF38BDF8),
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
      }
    }
  }
}



/**
 * Explicit `#060D1A` Sci-Fi Tablet Warp-Off Confirmation Dialog triggered strictly when intentionally
 * tapping `LEAVE MATCH` from an active Rift instance (never shown when browsing Hub modules or `[TUTORIAL]`).
 */
@Composable
private fun NexusWarpOffConfirmationModal(
  onStayInRift: () -> Unit,
  onConfirmWarpOff: () -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xCC02050B))
        .clickable(onClick = onStayInRift)
        .testTag("nexus_warp_off_confirm_modal"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.widthIn(min = 300.dp, max = 460.dp)
          .fillMaxWidth(0.76f)
          .clickable(enabled = false) {}
          .border(
            1.4.dp,
            Brush.linearGradient(listOf(Color(0xFFFB7185), Color(0xFFFACC15), Color(0xFF00F5D4))),
            RoundedCornerShape(14.dp),
          ),
      color = Color(0xF8060D1A),
      shape = RoundedCornerShape(14.dp),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SwirlingRiftVortexGlyph(modifier = Modifier.size(22.dp))
          Text(
            text = "CONFIRM EXIT RIFT // LEAVE ACTIVE RIFT",
            color = Color(0xFFFB7185),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.6.sp,
          )
        }

        Text(
          text = "Sure you want to Exit Rift from your active Rift match and return to peaceful Rift Station orbit?",
          color = Color(0xFFE2E8F0),
          fontSize = 10.5.sp,
          lineHeight = 14.5.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = FontFamily.SansSerif,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0A2438))
                .border(1.dp, Color(0xFF00F5D4), RoundedCornerShape(8.dp))
                .clickable { onStayInRift() }
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("warp_off_stay_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "STAY IN RIFT",
              color = Color(0xFF00F5D4),
              fontSize = 10.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
          }

          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF310E1B))
                .border(1.2.dp, Color(0xFFFB7185), RoundedCornerShape(8.dp))
                .clickable { onConfirmWarpOff() }
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("warp_off_confirm_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "EXIT RIFT",
              color = Color(0xFFFFB4C0),
              fontSize = 10.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun NexusSwitchAccountConfirmationModal(
  onCancel: () -> Unit,
  onConfirmSwitchAccount: () -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xCC02050B))
        .clickable(onClick = onCancel)
        .testTag("nexus_switch_account_confirm_modal"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.widthIn(min = 300.dp, max = 460.dp)
          .fillMaxWidth(0.76f)
          .clickable(enabled = false) {}
          .border(
            1.4.dp,
            Brush.linearGradient(listOf(Color(0xFFFACC15), Color(0xFF00F5D4), Color(0xFF38BDF8))),
            RoundedCornerShape(14.dp),
          ),
      color = Color(0xF8060D1A),
      shape = RoundedCornerShape(14.dp),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SwirlingRiftVortexGlyph(modifier = Modifier.size(22.dp))
          Text(
            text = "CONFIRM ACCOUNT SWITCH",
            color = Color(0xFFFEF08A),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.6.sp,
          )
        }

        Text(
          text =
            "Switch to another Pilot account? Your current cloud progress is saved, and you will return to the Pilot sign-in screen.",
          color = Color(0xFFE2E8F0),
          fontSize = 10.5.sp,
          lineHeight = 14.5.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = FontFamily.SansSerif,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0A2438))
                .border(1.dp, Color(0xFF00F5D4), RoundedCornerShape(8.dp))
                .clickable { onCancel() }
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("switch_account_cancel_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "CANCEL",
              color = Color(0xFF00F5D4),
              fontSize = 10.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
          }

          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF2B2208))
                .border(1.2.dp, Color(0xFFFACC15), RoundedCornerShape(8.dp))
                .clickable { onConfirmSwitchAccount() }
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("switch_account_confirm_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "SWITCH ACCOUNT",
              color = Color(0xFFFEF08A),
              fontSize = 10.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GlassTerminalHeaderGlyph(node: NexusCoreNode, accent: Color, sizeDp: Int = 22) {
  if (node == NexusCoreNode.SUBSPACE_COMMS || node == NexusCoreNode.ORBITAL_HUB) {
    NexusMergedBrandEmblem(modifier = Modifier.size(sizeDp.dp))
    return
  }
  Canvas(modifier = Modifier.size(sizeDp.dp)) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return@Canvas
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = min(w, h) * 0.42f
    for (arm in 0 until 3) {
      drawArc(
        color = accent.copy(alpha = 0.88f),
        startAngle = arm * 120f + 16f,
        sweepAngle = 78f,
        useCenter = false,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = (r * 0.24f).coerceAtLeast(1.4f), cap = StrokeCap.Round),
      )
    }
    drawCircle(Color.Black, radius = r * 0.62f, center = Offset(cx, cy))
    drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.64f, center = Offset(cx, cy), style = Stroke(width = 1.0f))
  }
}

@Composable
private fun GlassTerminalTopHeader(
  activeNode: NexusCoreNode,
  @Suppress("UNUSED_PARAMETER") syndicateSubDeck: SyndicateCitadelSubDeck,
  @Suppress("UNUSED_PARAMETER") onSelectSyndicateSubDeck: (SyndicateCitadelSubDeck) -> Unit,
  @Suppress("UNUSED_PARAMETER") archiveSubDeck: ArchiveCodexSubDeck,
  @Suppress("UNUSED_PARAMETER") onSelectArchiveSubDeck: (ArchiveCodexSubDeck) -> Unit,
  @Suppress("UNUSED_PARAMETER") onOpenCodexInHelm: () -> Unit = {},
  @Suppress("UNUSED_PARAMETER") armadaCount: Int,
  showClearAi: Boolean,
  isInMatch: Boolean,
  @Suppress("UNUSED_PARAMETER") onSelectHubCard: (NexusCoreNode) -> Unit = {},
  onBackToHub: () -> Unit,
  onClearAi: () -> Unit,
  onLeaveMatch: () -> Unit,
  onEnterPracticeRift: () -> Unit,
  onCloseToArena: () -> Unit,
) {
  val (title, accent) =
    when (activeNode) {
      NexusCoreNode.SUBSPACE_COMMS -> "SUBSPACE COMMS" to Color(0xFF00F5D4)
      NexusCoreNode.CONVERGENCE_GATE -> "CONVERGENCE GATE" to Color(0xFF00F5D4)
      NexusCoreNode.HANGAR_DECK -> "HANGAR DECK" to Color(0xFF38BDF8)
      NexusCoreNode.RIFT_CONDUIT -> "RIFT CONDUIT" to Color(0xFFE879F9)
      NexusCoreNode.SYNDICATE_CITADEL -> "SYNDICATE CITADEL" to Color(0xFFFACC15)
      NexusCoreNode.ARCHIVE_CODEX -> "PILOT DOSSIER" to Color(0xFF34D399)
      NexusCoreNode.HELM_SYSTEMS -> "HELM SYSTEMS" to Color(0xFF94A3B8)
      NexusCoreNode.STAR_FORGE -> "HELM SYSTEMS" to Color(0xFF94A3B8)
      NexusCoreNode.ORBITAL_HUB -> "RIFT HUB" to Color(0xFF00F5D4)
    }

  val isUnifiedNonCommsHeader = HubUnifiedLayoutPolicy.isUnifiedHubLayoutActiveForNode(activeNode)
  // Clean, stripped-down full-screen header (zero legacy multi-tab switcher strip; Subspace Comms untouched)
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF10203A), Color(0xFF071122), Color(0xFF040A15))
          )
        )
        .border(
          1.15.dp,
          Brush.horizontalGradient(
            listOf(accent.copy(alpha = 0.80f), Color(0x66475569), Color(0x9900F5D4))
          ),
          RoundedCornerShape(10.dp),
        )
        .padding(horizontal = 8.dp)
        .let { mod -> if (isUnifiedNonCommsHeader) mod.testTag("unified_terminal_top_rail") else mod },
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f).fillMaxHeight(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(48.dp)
            .clickable { onBackToHub() }
            .padding(vertical = 6.dp)
            .testTag("nexus_btn_back_to_hub"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(7.dp))
              .background(Brush.verticalGradient(listOf(Color(0xFF122C47), Color(0xFF08182B))))
              .border(1.dp, Color(0xFF00F5D4), RoundedCornerShape(7.dp))
              .padding(horizontal = 10.dp, vertical = 5.5.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "< RIFT HUB",
            color = Color(0xFF00F5D4),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      GlassTerminalHeaderGlyph(node = activeNode, accent = accent, sizeDp = 22)
      Text(
        text = title,
        color = if (isUnifiedNonCommsHeader) Color(0xFFF8FAFC) else accent,
        fontSize = 11.4.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      if (showClearAi) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(48.dp)
              .clickable { onClearAi() }
              .padding(vertical = 6.dp)
              .testTag("nexus_clear_button"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(7.dp))
                .background(Color(0xFF131F33))
                .border(1.dp, Color(0xFF64748B), RoundedCornerShape(7.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "CLEAR AI",
              color = Color(0xFFCBD5E1),
              fontSize = 8.8.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
            )
          }
        }
      }
      if (isInMatch) {
        val headerCtx = LocalContext.current
        val headerTargetAssistOn = RiftCalibrationState.targetAssistEnabled
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(48.dp)
              .clickable {
                RiftCalibrationState.setTargetAssistEnabled(!headerTargetAssistOn, headerCtx)
              }
              .padding(vertical = 6.dp)
              .testTag("in_rift_header_target_assist_toggle"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(7.dp))
                .background(if (headerTargetAssistOn) Color(0xFF0C2B3D) else Color(0xFF131D2D))
                .border(
                  1.1.dp,
                  if (headerTargetAssistOn) Color(0xFF00F5D4) else Color(0xFF64748B),
                  RoundedCornerShape(7.dp),
                )
                .padding(horizontal = 9.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (headerTargetAssistOn) "ASSIST: ON" else "ASSIST: OFF",
              color = if (headerTargetAssistOn) Color(0xFFECFEFF) else Color(0xFFCBD5E1),
              fontSize = 8.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(48.dp)
              .clickable { onLeaveMatch() }
              .padding(vertical = 6.dp)
              .testTag("nexus_leave_match_button"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(7.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF3B1020), Color(0xFF1E0710))))
                .border(1.1.dp, Color(0xFFFB7185), RoundedCornerShape(7.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "EXIT RIFT",
              color = Color(0xFFFFCDD5),
              fontSize = 8.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(48.dp)
            .clickable {
              if (isInMatch) {
                onCloseToArena()
              } else {
                onEnterPracticeRift()
              }
            }
            .padding(vertical = 6.dp)
            .testTag("nexus_close_button"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(7.dp))
              .background(Brush.verticalGradient(listOf(Color(0xFF0D3349), Color(0xFF061B2B))))
              .border(1.1.dp, Color(0xFF00F5D4), RoundedCornerShape(7.dp))
              .padding(horizontal = 10.dp, vertical = 5.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (isInMatch) "RETURN TO RIFT >" else "TUTORIAL >",
            color = Color(0xFFECFEFF),
            fontSize = 9.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun SubspaceCommsDiscordDeck(
  selectedChannelKey: String,
  onSelectChannel: (String) -> Unit,
  messages: List<NexusChatMessage>,
  streamState: NexusStreamState,
  isStreaming: Boolean,
  lastFailedQuestion: String?,
  listState: androidx.compose.foundation.lazy.LazyListState,
  inputQuery: String,
  onInputQueryChange: (String) -> Unit,
  onSubmitAiQuery: () -> Unit,
  onSendStarterQuestion: (String) -> Unit,
  onRetryLastQuestion: () -> Unit,
  @Suppress("UNUSED_PARAMETER") callsign: String = "COMMANDER",
  cleanSyndicateTag: String,
  syndicateName: String,
  isLocalArchitect: Boolean,
  @Suppress("UNUSED_PARAMETER") isInMatch: Boolean = false,
  @Suppress("UNUSED_PARAMETER") activeRankedModeTitle: String = "Convergence",
  activeArmadaName: String,
  armadaSlots: List<ArmadaMemberSlot>,
  canAccessSyndicateServer: Boolean,
  syndicateCustomChannels: List<String>,
  syndicateInvitedGuests: Set<String>,
  showChannelManager: Boolean,
  onToggleChannelManager: () -> Unit,
  newChannelDraft: String,
  onNewChannelDraftChange: (String) -> Unit,
  onAddSyndicateChannel: () -> Unit,
  onDeleteSyndicateChannel: (String) -> Unit,
  showGuestManager: Boolean,
  onToggleGuestManager: () -> Unit,
  guestCallsignDraft: String,
  onGuestDraftChange: (String) -> Unit,
  onInviteGuest: () -> Unit,
  onRevokeGuest: (String) -> Unit,
  onOpenSyndicateCitadel: () -> Unit,
  lobbyMessages: List<SyndicateChatMessage>,
  localEchoMessages: Map<String, List<SyndicateChatMessage>>,
  channelChatInput: String,
  onChannelChatInputChange: (String) -> Unit,
  onSendToChannel: (String, String) -> Unit,
  @Suppress("UNUSED_PARAMETER") onSendVoiceHeartbeat: (String, String) -> Unit = { _, _ -> },
  bugCategory: String,
  onSelectBugCategory: (String) -> Unit,
  bugDescription: String,
  onBugDescriptionChange: (String) -> Unit,
  bugStatusBanner: String?,
  onSubmitBug: () -> Unit,
  activeCustomRoomCode: String?,
  activeCustomModeTitle: String?,
  onShareRiftFrameBuild: () -> Unit,
  onLoadSharedBuild: (String) -> Unit,
  onAskAiAboutBuild: (String) -> Unit,
  onPostStrikeWingInvite: () -> Unit,
  onPostPrivateRoomInvite: (String, String) -> Unit,
  onJoinSharedStrikeWing: (SyndicateChatMessage) -> Unit,
  onJoinCustomRoomCode: (String) -> Unit,
  onlineHumanPilots: List<LivePilotState>,
  totalOnlinePilots: Int,
  showOnlineRosterPane: Boolean,
  onToggleOnlineRosterPane: () -> Unit,
  onAddOnlinePilotFriend: (String) -> Unit,
  onInviteOnlinePilotToWing: (LivePilotState) -> Unit,
  blockedPilotUids: Set<String> = emptySet(),
) {
  val strikeWingKey = "strike:${activeArmadaName.ifBlank { "WING" }.uppercase(Locale.US)}"

  val commsPaneShape = CutCornerShape(topStart = 12.dp, topEnd = 6.dp, bottomEnd = 12.dp, bottomStart = 6.dp)
  Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    // 1. Left Channel Directory
    Column(
      modifier =
        Modifier.width(192.dp)
          .fillMaxHeight()
          .clip(commsPaneShape)
          .background(
            Brush.verticalGradient(listOf(Color(0xD90A1526), Color(0xD9050B16), Color(0xE6030710)))
          )
          .border(
            1.1.dp,
            Brush.verticalGradient(listOf(Color(0x6638BDF8), Color(0x33475569), Color(0x5500F5D4))),
            commsPaneShape,
          )
          .padding(7.dp)
          .verticalScroll(rememberScrollState())
          .testTag("nexus_channel_directory"),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      ChannelCategoryHeader("// RIFT INTEL")
      val isRiftAiSelected =
        selectedChannelKey.equals("#rift-ai", ignoreCase = true) ||
          selectedChannelKey.equals("#nexus-ai", ignoreCase = true)
      val isLfgSelected =
        selectedChannelKey.equals("#squadron-lfg", ignoreCase = true) ||
          selectedChannelKey.equals("#strike-lfg", ignoreCase = true)
      ChannelNavItem("RIFT AI", "AI", isRiftAiSelected, Color(0xFF00F5D4), { onSelectChannel("#rift-ai") }, "nexus_ch_nexus_ai")
      ChannelNavItem("#announcements", "DEV", selectedChannelKey == "#announcements", Color(0xFFFACC15), { onSelectChannel("#announcements") }, "nexus_ch_announcements")
      ChannelNavItem("#patch-log", "v1.0.$CURRENT_RIFT_BUILD_VERSION", selectedChannelKey == "#patch-log", Color(0xFF38BDF8), { onSelectChannel("#patch-log") }, "nexus_ch_change_log")
      ChannelNavItem("#bug-reports", "CLOUD", selectedChannelKey == "#bug-reports", Color(0xFFFB7185), { onSelectChannel("#bug-reports") }, "nexus_ch_bug_report")
      ChannelNavItem("#rules", "FAIR", selectedChannelKey == "#rules", Color(0xFFA78BFA), { onSelectChannel("#rules") }, "nexus_ch_rules")

      Spacer(modifier = Modifier.height(3.dp))
      ChannelCategoryHeader("// COMMUNITY")
      ChannelNavItem("#sector-lounge", "$totalOnlinePilots", selectedChannelKey == "#sector-lounge", Color(0xFF38BDF8), { onSelectChannel("#sector-lounge") }, "nexus_ch_main_lobby")
      ChannelNavItem("#shipwright-meta", "100PT", selectedChannelKey == "#shipwright-meta", Color(0xFFC084FC), { onSelectChannel("#shipwright-meta") }, "nexus_ch_shipwright_meta")
      ChannelNavItem("#squadron-lfg", "LFG", isLfgSelected, Color(0xFF34D399), { onSelectChannel("#squadron-lfg") }, "nexus_ch_strike_lfg")

      Spacer(modifier = Modifier.height(3.dp))
      ChannelCategoryHeader("// SYNDICATE SERVER")
      if (canAccessSyndicateServer) {
        syndicateCustomChannels.forEachIndexed { idx, chName ->
          val cleanCh = if (chName.startsWith("#")) chName else "#$chName"
          val key = "syn:$cleanSyndicateTag:$cleanCh".lowercase(Locale.US)
          ChannelNavItem(
            label = "[$cleanSyndicateTag] $cleanCh",
            badge = if (idx == 0) "CORE" else "SYN",
            selected = selectedChannelKey.equals(key, ignoreCase = true),
            accent = Color(0xFFF59E0B),
            onClick = { onSelectChannel(key) },
            tag = "nexus_ch_syndicate_$idx",
          )
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Box(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clickable { onToggleChannelManager() }
                .padding(vertical = 4.dp)
                .testTag("nexus_btn_manage_syndicate_channels"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(5.dp))
                  .background(Brush.verticalGradient(listOf(Color(0xFF262010), Color(0xFF141108))))
                  .border(1.dp, Color(0x88F59E0B), RoundedCornerShape(5.dp))
                  .padding(vertical = 4.5.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text("+ CH (${syndicateCustomChannels.size}/5)", color = Color(0xFFFBBF24), fontSize = 7.6.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
          }
          Box(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clickable { onToggleGuestManager() }
                .padding(vertical = 4.dp)
                .testTag("nexus_btn_syndicate_guest_pass"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(5.dp))
                  .background(Brush.verticalGradient(listOf(Color(0xFF102438), Color(0xFF081320))))
                  .border(1.dp, Color(0x8838BDF8), RoundedCornerShape(5.dp))
                  .padding(vertical = 4.5.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text("GUESTS (${syndicateInvitedGuests.size})", color = Color(0xFF38BDF8), fontSize = 7.6.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
          }
        }
      } else {
        ChannelNavItem("Syndicate Locked", "ENLIST", selectedChannelKey == "syndicate:locked", Color(0xFF64748B), { onSelectChannel("syndicate:locked") }, "nexus_ch_syndicate_locked")
      }

      Spacer(modifier = Modifier.height(3.dp))
      ChannelCategoryHeader("// SQUADRON")
      ChannelNavItem(
        label = "#squadron",
        badge = "${armadaSlots.size.coerceAtLeast(1)}/5",
        selected = selectedChannelKey.equals(strikeWingKey, ignoreCase = true),
        accent = Color(0xFF60A5FA),
        onClick = { onSelectChannel(strikeWingKey) },
        tag = "nexus_ch_armada_chat",
      )
    }

    // 2. Center Live Channel Feed & Composer
    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxHeight()
          .clip(commsPaneShape)
          .background(
            Brush.verticalGradient(listOf(Color(0xCC0A1526), Color(0xD9050B16), Color(0xE6030710)))
          )
          .border(
            1.1.dp,
            Brush.verticalGradient(listOf(Color(0x6600F5D4), Color(0x33475569), Color(0x5538BDF8))),
            commsPaneShape,
          )
          .padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (showChannelManager && canAccessSyndicateServer) {
        SyndicateChannelManagerCard(
          syndicateTag = cleanSyndicateTag,
          channels = syndicateCustomChannels,
          newChannelDraft = newChannelDraft,
          onDraftChange = onNewChannelDraftChange,
          onAddChannel = onAddSyndicateChannel,
          onDeleteChannel = onDeleteSyndicateChannel,
          onClose = onToggleChannelManager,
        )
      }
      if (showGuestManager && canAccessSyndicateServer) {
        SyndicateGuestPassManagerCard(
          syndicateTag = cleanSyndicateTag,
          invitedGuests = syndicateInvitedGuests,
          guestDraft = guestCallsignDraft,
          onDraftChange = onGuestDraftChange,
          onInvite = onInviteGuest,
          onRevoke = onRevokeGuest,
          onClose = onToggleGuestManager,
        )
      }

      val normSelected = selectedChannelKey.trim().lowercase(Locale.US)
      val isSelectedLfgChannel = normSelected == "#squadron-lfg" || normSelected == "#strike-lfg"
      val mergedChannelMessages =
        remember(
          lobbyMessages.size,
          normSelected,
          localEchoMessages[normSelected]?.size,
          localEchoMessages["#squadron-lfg"]?.size,
          localEchoMessages["#strike-lfg"]?.size,
          blockedPilotUids,
        ) {
          fun isBlockedSender(msg: SyndicateChatMessage): Boolean =
            msg.senderUid.isNotBlank() &&
              (msg.senderUid in blockedPilotUids || msg.senderUid.lowercase(Locale.US) in blockedPilotUids)
          fun matchesChannel(key: String): Boolean =
            key == normSelected ||
              (isSelectedLfgChannel && (key == "#squadron-lfg" || key == "#strike-lfg"))
          val fromCloud =
            lobbyMessages.filter { matchesChannel(it.resolvedChannelKey()) && !isBlockedSender(it) }
          val cloudTexts = fromCloud.map { "${it.senderCallsign}|${it.messageText}" }.toSet()
          val rawEchoes =
            if (isSelectedLfgChannel) {
              (localEchoMessages["#squadron-lfg"] ?: emptyList()) +
                (localEchoMessages["#strike-lfg"] ?: emptyList())
            } else {
              localEchoMessages[normSelected] ?: emptyList()
            }
          val echoes =
            rawEchoes.filterNot {
              isBlockedSender(it) || "${it.senderCallsign}|${it.messageText}" in cloudTexts
            }
          (fromCloud + echoes).sortedBy { it.createdAtMs }
        }

      when {
        normSelected == "#rift-ai" || normSelected == "#nexus-ai" -> {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.verticalGradient(listOf(Color(0xCC0D1E36), Color(0xCC07101F))))
                .border(1.dp, Color(0x5538BDF8), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "#rift-ai // TACTICAL CONSOLE",
              color = Color(0xFF00F5D4),
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            OnlineRosterToggleButton(onlineHumanPilots.size, showOnlineRosterPane, onToggleOnlineRosterPane)
          }

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            NEXUS_STARTER_CHIPS.forEachIndexed { idx, chipPrompt ->
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clickable(enabled = !isStreaming) { onSendStarterQuestion(chipPrompt) }
                    .padding(vertical = 2.dp)
                    .testTag("nexus_quick_chip_$idx"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(10.dp))
                      .background(Brush.verticalGradient(listOf(Color(0xE6102846), Color(0xE6081529))))
                      .border(1.dp, Color(0x9938BDF8), RoundedCornerShape(10.dp))
                      .padding(horizontal = 11.dp, vertical = 5.dp),
                ) {
                  Text(
                    text = chipPrompt,
                    color = if (isStreaming) Color(0xFF94A3B8) else Color(0xFFF0F9FF),
                    fontSize = 8.8.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                  )
                }
              }
            }
          }

          LazyColumn(
            state = listState,
            modifier =
              Modifier.weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x66030712))
                .border(1.dp, Color(0x3838BDF8), RoundedCornerShape(8.dp))
                .padding(8.dp)
                .testTag("nexus_message_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (messages.isEmpty()) item(key = "nexus_zero_state") { NexusWelcomeTelemetryCard() }
            items(items = messages, key = { it.id }) { msg -> NexusAiMessageCard(message = msg) }
            if (streamState is NexusStreamState.Error) {
              item(key = "nexus_error_card") {
                NexusErrorBanner(streamState.message, !lastFailedQuestion.isNullOrBlank(), onRetryLastQuestion)
              }
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .height(38.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(Brush.verticalGradient(listOf(Color(0xFF061121), Color(0xFF0B192E))))
                  .border(1.dp, if (isStreaming) Color(0x77475569) else Color(0xFF00F5D4), RoundedCornerShape(8.dp))
                  .padding(horizontal = 10.dp)
                  .testTag("nexus_query_input_box"),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (inputQuery.isEmpty()) {
                Text(stringResource(R.string.nexus_input_placeholder), color = Color(0xFFE2E8F0), fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              BasicTextField(
                value = inputQuery,
                onValueChange = onInputQueryChange,
                enabled = !isStreaming,
                singleLine = true,
                cursorBrush = SolidColor(Color(0xFF00F5D4)),
                textStyle = TextStyle(color = Color.White, fontSize = 10.5.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmitAiQuery() }),
                modifier = Modifier.fillMaxWidth().testTag("nexus_query_input"),
              )
            }
            Button(
              onClick = onSubmitAiQuery,
              enabled = inputQuery.isNotBlank() && !isStreaming,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = Color(0xFF0284C7),
                  contentColor = Color.White,
                  disabledContainerColor = Color(0xAA0F243C),
                  disabledContentColor = Color(0xFFE2E8F0),
                ),
              border = BorderStroke(1.2.dp, if (inputQuery.isNotBlank() && !isStreaming) Color(0xFF00F5D4) else Color(0x9938BDF8)),
              shape = CutCornerShape(topStart = 7.dp, topEnd = 3.dp, bottomEnd = 7.dp, bottomStart = 3.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
              modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 38.dp).testTag("nexus_send_button"),
            ) {
              Text(if (isStreaming) "SYNCING…" else stringResource(R.string.nexus_transmit), fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
          }
        }
        normSelected == "#patch-log" -> NexusChangelogChannelView()
        normSelected == "#rules" -> NexusRulesChannelView()
        normSelected == "#bug-reports" -> {
          val bugFeed =
            remember(lobbyMessages.size, localEchoMessages["#bug-reports"]?.size, blockedPilotUids) {
              lobbyMessages.filter { msg ->
                msg.isBugReportCard() &&
                  (msg.senderUid.isBlank() ||
                    (msg.senderUid !in blockedPilotUids && msg.senderUid.lowercase(Locale.US) !in blockedPilotUids))
              }
            }
          NexusBugReportChannelView(
            selectedCategory = bugCategory,
            onSelectCategory = onSelectBugCategory,
            description = bugDescription,
            onDescriptionChange = onBugDescriptionChange,
            statusBanner = bugStatusBanner,
            cloudBugCards = bugFeed,
            onSubmit = onSubmitBug,
          )
        }
        normSelected == "syndicate:locked" -> {
          Column(
            modifier =
              Modifier.fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(Color(0x990D1A30), Color(0xCC060C18))))
                .border(1.1.dp, Color(0x88F59E0B), RoundedCornerShape(10.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text("SYNDICATE LOCKED // ENLIST IN SYNDICATE CITADEL", color = Color(0xFFFACC15), fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              "Enlist in or charter a real-player Syndicate to unlock private [TAG] channels, Syndicate Crests, and Ranked Syndicate Wars.",
              color = Color(0xFFCBD5E1),
              fontSize = 10.sp,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = onOpenSyndicateCitadel,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF78350F), contentColor = Color(0xFFFEF08A)),
              border = BorderStroke(1.1.dp, Color(0xFFF59E0B)),
              shape = CutCornerShape(topStart = 8.dp, topEnd = 4.dp, bottomEnd = 8.dp, bottomStart = 4.dp),
              modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 42.dp),
            ) {
              Text("OPEN SYNDICATE CITADEL", fontSize = 9.5.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
          }
        }
        else -> {
          val isAnnouncements = normSelected == "#announcements"
          val isShipwright = normSelected == "#shipwright-meta"
          val isLfg = normSelected == "#squadron-lfg" || normSelected == "#strike-lfg"
          val isSyndicateCh = normSelected.startsWith("syn:")
          val isStrikeWingCh = normSelected.startsWith("strike:")

          val headerTitle =
            when {
              isAnnouncements -> "#announcements // ARCHITECT & RIFT SECTOR DISPATCH"
              isShipwright -> "#shipwright-meta // 100-PT RIFT FRAME LOADOUT EXCHANGE"
              isLfg -> "#squadron-lfg // SQUADRON & PRIVATE RIFT RECRUITMENT"
              isSyndicateCh -> "[$cleanSyndicateTag] ${selectedChannelKey.substringAfterLast(':')} // $syndicateName"
              isStrikeWingCh -> "#squadron // [${activeArmadaName.ifBlank { "SQUADRON" }}] ENCRYPTED COMMS"
              else -> "#sector-lounge // LIVE CROSS-SECTOR PILOT FEED"
            }

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.verticalGradient(listOf(Color(0xCC0D1E36), Color(0xCC07101F))))
                .border(1.dp, Color(0x5538BDF8), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = headerTitle,
              color = Color(0xFF00F5D4),
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
              if (isShipwright) {
                ActionHeaderChip("SHARE RIFT FRAME BUILD", Color(0xFFC084FC), "nexus_btn_share_build", onShareRiftFrameBuild)
              }
              if (isLfg) {
                ActionHeaderChip("POST SQUADRON INVITE", Color(0xFF34D399), "nexus_btn_post_wing_lfg", onPostStrikeWingInvite)
                if (!activeCustomRoomCode.isNullOrBlank()) {
                  ActionHeaderChip(
                    "POST ROOM [$activeCustomRoomCode]",
                    Color(0xFFFACC15),
                    "nexus_btn_post_room_lfg",
                  ) {
                    onPostPrivateRoomInvite(activeCustomRoomCode, activeCustomModeTitle ?: "Custom Rift")
                  }
                }
              }
              OnlineRosterToggleButton(onlineHumanPilots.size, showOnlineRosterPane, onToggleOnlineRosterPane)
            }
          }

          LazyColumn(
            modifier =
              Modifier.weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x66030712))
                .border(1.dp, Color(0x2838BDF8), RoundedCornerShape(8.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (isAnnouncements) {
              item(key = "pinned_architect_dispatch") {
                Column(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .background(Brush.verticalGradient(listOf(Color(0xD9241D0A), Color(0xD9120E05))))
                      .border(1.dp, Color(0xFFFACC15), RoundedCornerShape(8.dp))
                      .padding(8.dp),
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    DevArchitectBadge()
                    Text("ARCHITECT // BUILD #$CURRENT_RIFT_BUILD_VERSION RIFT DISPATCH", color = Color(0xFFFACC15), fontSize = 9.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                  }
                  Text(
                    "Welcome to RIFT (Threshold Dynamics Studio, LLC). Use the Rift Hub Overwatch radar to inspect active matches and Enter Rift, or open any module deck around the aperture. All 8 ships operate at fair 100-Point Parity from 0 Resonance — share Rift Frame builds in #shipwright-meta, form Squadrons in #squadron-lfg, and post feedback in #bug-reports.",
                    color = Color(0xFFF1F5F9),
                    fontSize = 9.2.sp,
                    lineHeight = 13.sp,
                  )
                }
              }
            }
            if (mergedChannelMessages.isEmpty() && !isAnnouncements) {
              item {
                Text(
                  "Frequency online. Transmit a message or action card to connected Sworn Pilots.",
                  color = Color(0xFFCBD5E1),
                  fontSize = 9.sp,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
            items(mergedChannelMessages, key = { it.id }) { msg ->
              CloudChannelMessageCard(
                msg = msg,
                onLoadSharedBuild = onLoadSharedBuild,
                onAskAiAboutBuild = onAskAiAboutBuild,
                onJoinSharedStrikeWing = onJoinSharedStrikeWing,
                onJoinCustomRoomCode = onJoinCustomRoomCode,
              )
            }
          }

          if (isStrikeWingCh || isSyndicateCh) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              TacticalQuickPingChip("FOCUS RESONANCE LEADER", Color(0xFFFB7185), "nexus_quick_ping_attack_hvt") {
                onSendToChannel(selectedChannelKey, "[TACTICAL PING] CONVERGE ON HIGH-RESONANCE TARGET NOW!")
              }
              TacticalQuickPingChip("FORM ON ME", Color(0xFF38BDF8), "nexus_quick_ping_form_on_me") {
                onSendToChannel(selectedChannelKey, "[TACTICAL PING] FORM UP ON MY SQUADRON!")
              }
              TacticalQuickPingChip("LOW FLUX", Color(0xFFFACC15), "nexus_quick_ping_low_flux") {
                onSendToChannel(selectedChannelKey, "[TACTICAL PING] LOW FLUX — FALLING BACK TO RECHARGE!")
              }
            }
          }

          if (isAnnouncements && !isLocalArchitect) {
            Text(
              "READ-ONLY ARCHITECT DISPATCH // POST FEEDBACK IN #SECTOR-LOUNGE OR #BUG-REPORTS",
              color = Color(0xFF94A3B8),
              fontSize = 8.2.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
            )
          } else {
            val composerChannelTitle =
              when {
                isLfg -> "#squadron-lfg"
                isStrikeWingCh -> "#squadron"
                else -> selectedChannelKey
              }
            ChannelInputComposer(
              placeholder = "Transmit to $composerChannelTitle…",
              value = channelChatInput,
              onValueChange = onChannelChatInputChange,
              onSend = { onSendToChannel(selectedChannelKey, channelChatInput) },
            )
          }
        }
      }
    }

    // 3. Right Collapsible Live Online Pilots Roster
    if (showOnlineRosterPane) {
      Column(
        modifier =
          Modifier.width(188.dp)
            .fillMaxHeight()
            .clip(commsPaneShape)
            .background(
              Brush.verticalGradient(listOf(Color(0xD90A1826), Color(0xD9050C16), Color(0xE6030710)))
            )
            .border(
              1.1.dp,
              Brush.verticalGradient(listOf(Color(0x7710B981), Color(0x33475569), Color(0x5500F5D4))),
              commsPaneShape,
            )
            .padding(7.dp)
            .testTag("nexus_online_pilots_drawer"),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = "ONLINE PILOTS (${onlineHumanPilots.size})",
          color = Color(0xFF34D399),
          fontSize = 8.8.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
        )
        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          if (onlineHumanPilots.isEmpty()) {
            item {
              Text(
                "No other human pilots broadcasting in active sectors right now.",
                color = Color(0xFFCBD5E1),
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
          items(onlineHumanPilots, key = { it.userId.ifBlank { it.id } }) { pilot ->
            val pTag = pilot.syndicateTag.trim().ifBlank { "SOLO" }
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(7.dp))
                  .background(Brush.verticalGradient(listOf(Color(0xD90D1C32), Color(0xD907101E))))
                  .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(7.dp))
                  .padding(6.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = "[$pTag] ${pilot.callsign}",
                color = Color.White,
                fontSize = 8.2.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val pilotRes = if (pilot.liveResonance > 0L) pilot.liveResonance else pilot.bounty
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "${pilot.sectorId} •",
                  color = Color(0xFF94A3B8),
                  fontSize = 8.0.sp,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                )
                ResonanceCrestIcon(sizeDp = 10.dp)
                Text(
                  text = "$pilotRes",
                  color = Color(0xFFFFD700),
                  fontSize = 8.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .clickable { onAddOnlinePilotFriend(pilot.callsign) }
                      .padding(vertical = 3.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF12466B), Color(0xFF09253B))))
                        .border(0.8.dp, Color(0x8838BDF8), RoundedCornerShape(4.dp))
                        .padding(vertical = 3.5.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text("+ FRIEND", color = Color(0xFF7DD3FC), fontSize = 7.2.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                  }
                }
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .clickable { onInviteOnlinePilotToWing(pilot) }
                      .padding(vertical = 3.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF085C46), Color(0xFF043326))))
                        .border(0.8.dp, Color(0x8834D399), RoundedCornerShape(4.dp))
                        .padding(vertical = 3.5.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text("+ SQUADRON", color = Color(0xFF6EE7B7), fontSize = 7.0.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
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

@Composable
private fun OnlineRosterToggleButton(count: Int, expanded: Boolean, onToggle: () -> Unit) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clickable { onToggle() }
        .padding(vertical = 4.dp)
        .testTag("nexus_btn_toggle_online_roster"),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(6.dp))
          .background(
            Brush.verticalGradient(
              if (expanded) listOf(Color(0xFF0A382A), Color(0xFF051F17))
              else listOf(Color(0xFF122036), Color(0xFF091220))
            )
          )
          .border(1.dp, Color(0xFF10B981), RoundedCornerShape(6.dp))
          .padding(horizontal = 8.dp, vertical = 4.5.dp),
    ) {
      Text(
        text = "ONLINE ($count)",
        color = Color(0xFF34D399),
        fontSize = 7.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
      )
    }
  }
}

@Composable
private fun ActionHeaderChip(label: String, accent: Color, tag: String, onClick: () -> Unit) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clickable { onClick() }
        .padding(vertical = 4.dp)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(6.dp))
          .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.28f), Color(0xFF091426))))
          .border(1.dp, accent, RoundedCornerShape(6.dp))
          .padding(horizontal = 8.dp, vertical = 4.5.dp),
    ) {
      Text(label, color = Color.White, fontSize = 7.6.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
    }
  }
}

@Composable
private fun DevArchitectBadge() {
  Box(
    modifier =
      Modifier.clip(RoundedCornerShape(4.dp))
        .background(Color(0xFFFACC15))
        .padding(horizontal = 5.dp, vertical = 1.dp),
  ) {
    Text(
      text = "DEV // ARCHITECT",
      color = Color(0xFF02050B),
      fontSize = 7.2.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
    )
  }
}

@Composable
private fun CloudChannelMessageCard(
  msg: SyndicateChatMessage,
  onLoadSharedBuild: (String) -> Unit,
  onAskAiAboutBuild: (String) -> Unit,
  onJoinSharedStrikeWing: (SyndicateChatMessage) -> Unit,
  onJoinCustomRoomCode: (String) -> Unit,
) {
  val isDev = RiftCommunityRoles.isDeveloperArchitect(msg.senderUid, msg.senderCallsign)
  val tag = msg.senderSyndicateTag.ifBlank { "SOLO" }
  val buildPayload = msg.parsedBuildShareRecipeJson()
  val roomCode = msg.parsedRoomCode()

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(7.dp))
        .background(
          Brush.verticalGradient(
            if (isDev) listOf(Color(0xD9241E0A), Color(0xD9120E05))
            else listOf(Color(0xB30E1C33), Color(0xB3070F1E))
          )
        )
        .border(
          1.dp,
          when {
            isDev -> Color(0xFFFACC15)
            buildPayload != null -> Color(0xFFC084FC)
            msg.isArmadaRecruitBanner || roomCode != null -> Color(0xFF34D399)
            else -> Color(0xFF1E293B)
          },
          RoundedCornerShape(7.dp),
        )
        .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      if (isDev) DevArchitectBadge()
      Text(
        text = "[$tag] ${msg.senderCallsign}",
        color = if (isDev) Color(0xFFFACC15) else Color(0xFF38BDF8),
        fontSize = 8.8.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Monospace,
      )
    }
    Text(text = msg.messageText, color = Color(0xFFF1F5F9), fontSize = 9.5.sp, lineHeight = 13.sp)

    if (buildPayload != null) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ActionHeaderChip("LOAD INTO BAY", Color(0xFFC084FC), "btn_load_build_${msg.id}") {
          onLoadSharedBuild(buildPayload)
        }
        ActionHeaderChip("ANALYZE IN RIFT AI", Color(0xFF00F5D4), "btn_ai_build_${msg.id}") {
          onAskAiAboutBuild("Evaluate this shared 100-Pt Rift Frame loadout and suggest tactical matchups: ${msg.messageText}")
        }
      }
    } else if (roomCode != null) {
      ActionHeaderChip("ENTER PRIVATE RIFT [$roomCode]", Color(0xFFFACC15), "btn_join_room_${msg.id}") {
        onJoinCustomRoomCode(roomCode)
      }
    } else if (msg.isArmadaRecruitBanner && msg.armadaName.isNotBlank()) {
      ActionHeaderChip(
        "JOIN SQUADRON [${msg.armadaName}] (${msg.armadaCurrentSize}/${msg.armadaMaxSize})",
        Color(0xFF34D399),
        "btn_join_wing_${msg.id}",
      ) {
        onJoinSharedStrikeWing(msg)
      }
    }
  }
}

@Composable
private fun ChannelCategoryHeader(title: String) {
  Text(
    title,
    color = Color(0xFF64748B),
    fontSize = 7.8.sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    modifier = Modifier.padding(top = 3.dp, bottom = 1.dp),
  )
}

@Composable
private fun ChannelNavItem(
  label: String,
  badge: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  tag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .heightIn(min = 38.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(
          if (selected) {
            Brush.horizontalGradient(listOf(accent.copy(alpha = 0.28f), Color(0xCC091526)))
          } else {
            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
          }
        )
        .border(1.dp, if (selected) accent else Color.Transparent, RoundedCornerShape(6.dp))
        .clickable { onClick() }
        .padding(horizontal = 7.dp, vertical = 5.dp)
        .testTag(tag),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      label,
      color = if (selected) Color.White else Color(0xFFCBD5E1),
      fontSize = 8.8.sp,
      fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(4.dp))
          .background(accent.copy(alpha = 0.22f))
          .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
      Text(badge, color = accent, fontSize = 7.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
  }
}

@Composable
private fun SyndicateChannelManagerCard(
  syndicateTag: String,
  channels: List<String>,
  newChannelDraft: String,
  onDraftChange: (String) -> Unit,
  onAddChannel: () -> Unit,
  onDeleteChannel: (String) -> Unit,
  onClose: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(Brush.verticalGradient(listOf(Color(0xF0101D34), Color(0xF0081020))))
        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
        .padding(8.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text("[$syndicateTag] CLOUD SYNDICATE CHANNELS (${channels.size}/5)", color = Color(0xFFFACC15), fontSize = 8.8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
      Box(
        modifier = Modifier.minimumInteractiveComponentSize().clickable { onClose() }.padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text("CLOSE", color = Color(0xFFCBD5E1), fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
      }
    }
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      channels.forEachIndexed { idx, ch ->
        Row(
          modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xFF1E293B)).padding(horizontal = 6.dp, vertical = 3.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(ch, color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
          if (idx > 0) {
            Box(
              modifier = Modifier.minimumInteractiveComponentSize().clickable { onDeleteChannel(ch) }.padding(horizontal = 4.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text("X", color = Color(0xFFEF4444), fontSize = 8.2.sp, fontWeight = FontWeight.Black)
            }
          }
        }
      }
    }
    if (channels.size < 5) {
      ChannelInputComposer("New channel (e.g. #war-room)…", newChannelDraft, onDraftChange, onAddChannel)
    }
  }
}

@Composable
private fun SyndicateGuestPassManagerCard(
  syndicateTag: String,
  invitedGuests: Set<String>,
  guestDraft: String,
  onDraftChange: (String) -> Unit,
  onInvite: () -> Unit,
  onRevoke: (String) -> Unit,
  onClose: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(Brush.verticalGradient(listOf(Color(0xF0101D34), Color(0xF0081020))))
        .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(8.dp))
        .padding(8.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text("[$syndicateTag] SYNDICATE GUEST PASSES (${invitedGuests.size})", color = Color(0xFF38BDF8), fontSize = 8.8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
      Box(
        modifier = Modifier.minimumInteractiveComponentSize().clickable { onClose() }.padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text("CLOSE", color = Color(0xFFCBD5E1), fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
      }
    }
    if (invitedGuests.isNotEmpty()) {
      Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        invitedGuests.forEach { guest ->
          Row(
            modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xFF1E293B)).padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(guest, color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            Box(
              modifier = Modifier.minimumInteractiveComponentSize().clickable { onRevoke(guest) }.padding(horizontal = 4.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text("X", color = Color(0xFFEF4444), fontSize = 8.2.sp, fontWeight = FontWeight.Black)
            }
          }
        }
      }
    }
    ChannelInputComposer("Grant [$syndicateTag] guest pass to callsign…", guestDraft, onDraftChange, onInvite)
  }
}

@Composable
private fun TacticalQuickPingChip(label: String, accent: Color, tag: String, onClick: () -> Unit) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clickable { onClick() }
        .padding(vertical = 4.dp)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(6.dp))
          .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.24f), Color(0xFF081222))))
          .border(1.dp, accent.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
          .padding(horizontal = 8.5.dp, vertical = 4.5.dp),
    ) {
      Text(label, color = accent, fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
    }
  }
}

@Composable
private fun ChannelInputComposer(
  placeholder: String,
  value: String,
  onValueChange: (String) -> Unit,
  onSend: () -> Unit,
) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier =
        Modifier.weight(1f)
          .height(38.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF030812), Color(0xFF081324))))
          .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      if (value.isEmpty()) {
        Text(placeholder, color = Color(0xFFCBD5E1), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        cursorBrush = SolidColor(Color(0xFF00F5D4)),
        textStyle = TextStyle(color = Color.White, fontSize = 10.sp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { onSend() }),
        modifier = Modifier.fillMaxWidth(),
      )
    }
    Button(
      onClick = onSend,
      enabled = value.isNotBlank(),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = Color(0xFF0E7490),
          contentColor = Color.White,
          disabledContainerColor = Color(0x661E293B),
          disabledContentColor = Color(0xFFCBD5E1),
        ),
      border = BorderStroke(1.1.dp, if (value.isNotBlank()) Color(0xFF00F5D4) else Color(0x66475569)),
      shape = CutCornerShape(topStart = 7.dp, topEnd = 3.dp, bottomEnd = 7.dp, bottomStart = 3.dp),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
      modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 38.dp),
    ) {
      Text("SEND >", fontSize = 8.8.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
    }
  }
}

@Composable
private fun NexusChangelogChannelView() {
  Column(
    modifier =
      Modifier.fillMaxSize()
        .clip(RoundedCornerShape(8.dp))
        .background(Color(0x66030712))
        .padding(10.dp)
        .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      "#patch-log // RIFT v1.0.$CURRENT_RIFT_BUILD_VERSION (BUILD #$CURRENT_RIFT_BUILD_VERSION)",
      color = Color(0xFFFACC15),
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
    )
    RIFT_FULL_CHANGELOG.first().highlights.forEach { line ->
      Text("> $line", color = Color(0xFFE2E8F0), fontSize = 9.2.sp, lineHeight = 13.5.sp)
    }
  }
}

@Composable
private fun NexusRulesChannelView() {
  Column(
    modifier =
      Modifier.fillMaxSize()
        .clip(RoundedCornerShape(8.dp))
        .background(Color(0x66030712))
        .padding(10.dp)
        .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    Text(
      "#rules // OFFICIAL RIFT SECTOR DIRECTIVES & FAIR-PLAY CODE",
      color = Color(0xFFA78BFA),
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
    )
    listOf(
      "1. HUMAN-ONLY TELEMETRY: Online pilot counters strictly count real human pilots — AI bots carry [BOT] and never inflate counts or leaderboards.",
      "2. 100% NON-PAY-TO-WIN PARITY: All 8 Hulls (including Rift Frame at full 100-Point Budget) are unlocked from 0 Resonance.",
      "3. SYNDICATE WARS ELIGIBILITY: Queuing for Ranked Syndicate Wars requires an enlisted real-player Syndicate and 100% same-Syndicate Squadron.",
      "4. RIFT STATION SANCTUARY & ANTI-AFK: Active strictly in Convergence and Flux Core (disabled in Rift Control and Stasis Breach).",
    ).forEach { rule -> Text(rule, color = Color(0xFFE2E8F0), fontSize = 9.2.sp, lineHeight = 13.5.sp) }
  }
}

@Composable
private fun NexusBugReportChannelView(
  selectedCategory: String,
  onSelectCategory: (String) -> Unit,
  description: String,
  onDescriptionChange: (String) -> Unit,
  statusBanner: String?,
  cloudBugCards: List<SyndicateChatMessage>,
  onSubmit: () -> Unit,
) {
  val categories =
    listOf("PHYSICS / COLLISION", "UI / HUD", "WEAPONS / BALANCE", "MULTIPLAYER / SYNC", "CONTROLS / AUDIO")
  Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      "#bug-reports // CLOUD SECTOR TELEMETRY & LIVE ISSUE TRACKER",
      color = Color(0xFFFB7185),
      fontSize = 10.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
    )
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      categories.forEach { cat ->
        val sel = selectedCategory == cat
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clickable { onSelectCategory(cat) }
              .padding(vertical = 4.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(6.dp))
                .background(
                  Brush.verticalGradient(
                    if (sel) listOf(Color(0xFF5C0A22), Color(0xFF2E0511))
                    else listOf(Color(0xFF132036), Color(0xFF091120))
                  )
                )
                .border(1.dp, if (sel) Color(0xFFFB7185) else Color(0xFF334155), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
          ) {
            Text(cat, color = if (sel) Color.White else Color(0xFF94A3B8), fontSize = 7.6.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
          }
        }
      }
    }
    if (statusBanner != null) {
      Text(statusBanner, color = Color(0xFF34D399), fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
    }
    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0x55030712)).padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (cloudBugCards.isEmpty()) {
        item {
          Text(
            "Submit any physics, HUD, weapon, or sync anomaly below. Reports write structured telemetry to Firestore sector_bug_reports.",
            color = Color(0xFF64748B),
            fontSize = 8.8.sp,
          )
        }
      }
      items(cloudBugCards, key = { it.id }) { card ->
        val meta = card.armadaObjective.removePrefix("BUG|").replace("|", " • ")
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(6.dp))
              .background(Color(0x99190B14))
              .border(1.dp, Color(0x66FB7185), RoundedCornerShape(6.dp))
              .padding(7.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "[${card.senderSyndicateTag.ifBlank { "SOLO" }}] ${card.senderCallsign} • $meta",
            color = Color(0xFFFB7185),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
          )
          Text(text = card.messageText, color = Color(0xFFF1F5F9), fontSize = 9.sp)
        }
      }
    }
    ChannelInputComposer("Describe bug or telemetry anomaly ($selectedCategory)…", description, onDescriptionChange, onSubmit)
  }
}

@Composable
private fun NexusWelcomeTelemetryCard() {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Brush.verticalGradient(listOf(Color(0xD9112440), Color(0xD9081326))))
        .border(1.dp, Color(0x8838BDF8), RoundedCornerShape(10.dp))
        .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text("RIFT AI TELEMETRY LINK ESTABLISHED", color = Color(0xFF00F5D4), fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
    Text(
      "Ask RIFT AI anything — exact weapon dimensions, Newtonian drift & bounce raycasts, 100-point Rift Frame theorycrafting, Eclipse Stasis vs Umbra EMP, Paired Phase Rifts, or Peak Resonance records.",
      color = Color(0xFFF8FAFC),
      fontSize = 10.sp,
      lineHeight = 14.5.sp,
    )
  }
}

@Composable
private fun NexusAiMessageCard(message: NexusChatMessage) {
  val isUser = message.role == NexusRole.USER
  val shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = if (isUser) 12.dp else 3.dp, bottomEnd = if (isUser) 3.dp else 12.dp)
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
    Column(
      modifier =
        Modifier.widthIn(max = 560.dp)
          .clip(shape)
          .background(
            Brush.verticalGradient(
              if (isUser) listOf(Color(0xCC123357), Color(0xCC0A1D36))
              else listOf(Color(0xCC0D1B30), Color(0xCC07101E))
            )
          )
          .border(1.dp, if (isUser) Color(0x8838BDF8) else Color(0x8800F5D4), shape)
          .padding(horizontal = 10.dp, vertical = 7.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          if (isUser) "PILOT QUERY" else "RIFT // TACTICAL AI",
          color = if (isUser) Color(0xFF38BDF8) else Color(0xFF00F5D4),
          fontSize = 8.5.sp,
          fontWeight = FontWeight.ExtraBold,
          fontFamily = FontFamily.Monospace,
        )
        if (message.isStreaming) {
          Text("STREAMING TELEMETRY", color = Color(0xFFD8B4FE), fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
      }
      if (message.text.isEmpty() && message.isStreaming) {
        Text("Scanning RIFT sector physics & records…", color = Color(0xFF94A3B8), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
      } else {
        val formatted = remember(message.text) { formatNexusMarkdown(message.text) }
        Text(formatted, color = Color(0xFFF1F5F9), fontSize = 10.5.sp, lineHeight = 15.sp)
      }
    }
  }
}

@Composable
private fun NexusErrorBanner(errorMessage: String, canRetry: Boolean, onRetry: () -> Unit) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Brush.verticalGradient(listOf(Color(0xD9330D17), Color(0xD91A060B))))
        .border(1.dp, Color(0xFFFF3B4E), RoundedCornerShape(10.dp))
        .padding(horizontal = 10.dp, vertical = 7.dp)
        .testTag("nexus_error_banner"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text("RIFT AI LINK INTERRUPTED", color = Color(0xFFFF3B4E), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
      Text(errorMessage, color = Color(0xFFFECDD3), fontSize = 9.5.sp)
    }
    if (canRetry) {
      Button(
        onClick = onRetry,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C0519), contentColor = Color(0xFFFECDD3)),
        border = BorderStroke(1.dp, Color(0xFFFF3B4E)),
        shape = RoundedCornerShape(7.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 36.dp).testTag("nexus_retry_button"),
      ) {
        Text(stringResource(R.string.nexus_retry), fontSize = 8.8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
      }
    }
  }
}

private fun formatNexusMarkdown(raw: String): AnnotatedString = buildAnnotatedString {
  var i = 0
  val n = raw.length
  while (i < n) {
    if (i + 1 < n && raw[i] == '*' && raw[i + 1] == '*') {
      val close = raw.indexOf("**", i + 2)
      if (close != -1) {
        withStyle(SpanStyle(color = Color(0xFFFFE800), fontWeight = FontWeight.Bold)) {
          append(raw.substring(i + 2, close))
        }
        i = close + 2
        continue
      }
    }
    if (raw[i] == '`') {
      val close = raw.indexOf('`', i + 1)
      if (close != -1 && close > i + 1) {
        withStyle(SpanStyle(color = Color(0xFF00F5D4), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)) {
          append(raw.substring(i + 1, close))
        }
        i = close + 1
        continue
      }
    }
    append(raw[i])
    i++
  }
}

internal val RIFT_TACTICAL_LOADING_TIPS: List<String> =
  listOf(
    "Bank primary or secondary shots off obstacles for a +10% Bank-Shot damage bonus.",
    "Flux recharges at 100% idle, 50% after primary fire, and 25% for 1.50s after taking damage.",
    "Your 5.0s Hexagonal Emergence Shield blocks weapons and collisions until you open fire.",
    "Drag any Secondary button to aim in 360 degrees, including Lance Beam and Tractor Web.",
    "Shatter Crystal Asteroids for a guaranteed Supply Pod drop along the drift lane.",
    "Hold the 560px Center Control Ring in Fracture for +35% team Flux recharge.",
    "Clear Unstable Rift Convergences before 0.0s to avoid the inner core implosion.",
    "Push the left stick past 80% for Afterburner boost and tap Retro-Brake to halt drift.",
  )

internal fun selectRiftTacticalTip(seedIndex: Int): String {
  if (RIFT_TACTICAL_LOADING_TIPS.isEmpty()) return ""
  val idx = ((seedIndex % RIFT_TACTICAL_LOADING_TIPS.size) + RIFT_TACTICAL_LOADING_TIPS.size) % RIFT_TACTICAL_LOADING_TIPS.size
  return RIFT_TACTICAL_LOADING_TIPS[idx]
}

internal fun formatRiftHubHeaderStatus(
  isNetworkOnline: Boolean,
  buildVersion: Int = CURRENT_RIFT_BUILD_VERSION,
): String =
  if (isNetworkOnline) "SYNCED • v1.0.$buildVersion"
  else "OFFLINE • v1.0.$buildVersion"

internal fun formatRiftTransitionProgressPercent(progress: Float): String {
  val clamped = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
  return "${(clamped * 100f).roundToInt().coerceIn(0, 100)}%"
}

/**
 * Calm, non-blocking atmospheric transition progress & tactical tip readout rendered without
 * intercepting touches or delaying match entry.
 */
@Composable
internal fun RiftSectorTransitionTipOverlay(
  sectorLabel: String,
  progress: Float,
  tacticalTip: String,
  modifier: Modifier = Modifier,
) {
  val clampedProgress = if (progress.isFinite()) progress.coerceIn(0.05f, 1f) else 0.05f
  val pctText = formatRiftTransitionProgressPercent(clampedProgress)
  val cleanSector = sectorLabel.trim().ifBlank { "ACTIVE RIFT" }.uppercase(Locale.US)
  Column(
    modifier =
      modifier
        .widthIn(min = 280.dp, max = 520.dp)
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Color(0xDE040A16))
        .border(
          1.dp,
          Brush.horizontalGradient(listOf(Color(0x9900F5D4), Color(0x6638BDF8), Color(0x88FACC15))),
          RoundedCornerShape(10.dp),
        )
        .padding(horizontal = 14.dp, vertical = 8.dp)
        .testTag("rift_transition_tip_overlay"),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "SYNCING SECTOR // $cleanSector",
        color = Color(0xFFE2E8F0),
        fontSize = 9.5.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp),
      )
      Text(
        text = pctText,
        color = Color(0xFF00F5D4),
        fontSize = 10.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        modifier = Modifier.testTag("rift_transition_progress_percent"),
      )
    }
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(4.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(Color(0xFF0F1E36))
    ) {
      Box(
        modifier =
          Modifier.fillMaxHeight()
            .fillMaxWidth(clampedProgress)
            .clip(RoundedCornerShape(2.dp))
            .background(
              Brush.horizontalGradient(
                listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFFACC15))
              )
            )
      )
    }
    if (tacticalTip.isNotBlank()) {
      Text(
        text = "TIP: $tacticalTip",
        color = Color(0xFF94A3B8),
        fontSize = 9.0.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.SansSerif,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.testTag("rift_transition_tactical_tip"),
      )
    }
  }
}


