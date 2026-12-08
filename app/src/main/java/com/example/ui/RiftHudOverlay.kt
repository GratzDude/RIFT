package com.example.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.*
import androidx.compose.ui.zIndex
import com.example.engine.*
import java.util.Locale
import kotlin.math.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CompactCircleTextStyle = TextStyle(
 platformStyle = PlatformTextStyle(includeFontPadding = false),
 lineHeight = 8.5.sp,
 textAlign = TextAlign.Center,
)

private val WingTelemetryTextStyle = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))

private fun Modifier.wysiwygUnlockOutline(enabled: Boolean, isCircle: Boolean = false, cornerRadius: Dp = 10.dp): Modifier {
 if (!enabled) return this
 return this.drawWithContent {
  drawContent()
  val strokePx = 1.6.dp.toPx()
  val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()), 0f)
  val amber = Color(0xFFFACC15)
  if (isCircle) {
   val r = (size.minDimension - strokePx) * 0.5f
   val cx = size.width * 0.5f; val cy = size.height * 0.5f
   drawCircle(amber, r, Offset(cx, cy), style = Stroke(width = strokePx, pathEffect = dash))
   val bx = cx + r * 0.707f; val by = cy - r * 0.707f
   drawCircle(Color(0xEB1E1B08), 5.5.dp.toPx(), Offset(bx, by))
   drawCircle(amber, 5.5.dp.toPx(), Offset(bx, by), style = Stroke(width = 1.2.dp.toPx()))
   drawCircle(amber, 1.8.dp.toPx(), Offset(bx, by))
  } else {
   val cr = cornerRadius.toPx()
   drawRoundRect(
    amber, Offset(strokePx * 0.5f, strokePx * 0.5f),
    Size((size.width - strokePx).coerceAtLeast(1f), (size.height - strokePx).coerceAtLeast(1f)),
    CornerRadius(cr, cr), Stroke(width = strokePx, pathEffect = dash),
   )
  }
 }
}

private fun Modifier.goldenRiftTutorialHighlight(
 active: Boolean,
 phaseRad: Float,
 isCircle: Boolean = false,
 cornerRadius: Dp = 10.dp,
): Modifier {
 if (!active) return this
 return this.drawWithContent {
  drawContent()
  val pulse = 0.5f + 0.5f * sin(phaseRad * 2.2f)
  val goldOuter = Color(0xFFFFD700)
  val goldInner = Color(0xFFFEF08A)
  val goldBracket = Color(0xFFFACC15)
  val pad = (4.5f + 2.0f * pulse).dp.toPx()
  val strokeMain = 2.4.dp.toPx()
  val strokeSub = 1.4.dp.toPx()
  if (isCircle) {
   val cx = size.width * 0.5f
   val cy = size.height * 0.5f
   val r = size.minDimension * 0.5f + pad
   drawCircle(goldBracket.copy(alpha = 0.18f), r + 3.dp.toPx(), Offset(cx, cy))
   val spinDeg = (phaseRad * 57.2958f) % 360f
   val arcTopLeft = Offset(cx - r, cy - r)
   val arcSize = Size(r * 2f, r * 2f)
   for (seg in 0 until 6) {
    drawArc(
     color = goldOuter,
     startAngle = spinDeg + seg * 60f,
     sweepAngle = 38f,
     useCenter = false,
     topLeft = arcTopLeft,
     size = arcSize,
     style = Stroke(width = strokeMain, cap = StrokeCap.Round),
    )
   }
   val innerR = r - 3.2.dp.toPx()
   val innerTopLeft = Offset(cx - innerR, cy - innerR)
   val innerSize = Size(innerR * 2f, innerR * 2f)
   for (seg in 0 until 4) {
    drawArc(
     color = goldInner.copy(alpha = 0.88f),
     startAngle = -spinDeg * 0.8f + seg * 90f,
     sweepAngle = 48f,
     useCenter = false,
     topLeft = innerTopLeft,
     size = innerSize,
     style = Stroke(width = strokeSub, cap = StrokeCap.Round),
    )
   }
  } else {
   val cr = (cornerRadius + 3.dp).toPx()
   val topLeft = Offset(-pad, -pad)
   val boxSize = Size(size.width + pad * 2f, size.height + pad * 2f)
   drawRoundRect(
    color = goldBracket.copy(alpha = 0.20f),
    topLeft = Offset(-pad - 2.dp.toPx(), -pad - 2.dp.toPx()),
    size = Size(boxSize.width + 4.dp.toPx(), boxSize.height + 4.dp.toPx()),
    cornerRadius = CornerRadius(cr + 2.dp.toPx(), cr + 2.dp.toPx()),
   )
   val dash = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 5.dp.toPx()), phaseRad * 18f)
   drawRoundRect(
    color = goldOuter,
    topLeft = topLeft,
    size = boxSize,
    cornerRadius = CornerRadius(cr, cr),
    style = Stroke(width = strokeMain, pathEffect = dash),
   )
   val arm = 8.dp.toPx()
   val x0 = topLeft.x
   val y0 = topLeft.y
   val x1 = topLeft.x + boxSize.width
   val y1 = topLeft.y + boxSize.height
   drawLine(goldInner, Offset(x0, y0), Offset(x0 + arm, y0), strokeMain)
   drawLine(goldInner, Offset(x0, y0), Offset(x0, y0 + arm), strokeMain)
   drawLine(goldInner, Offset(x1 - arm, y0), Offset(x1, y0), strokeMain)
   drawLine(goldInner, Offset(x1, y0), Offset(x1, y0 + arm), strokeMain)
   drawLine(goldInner, Offset(x0, y1 - arm), Offset(x0, y1), strokeMain)
   drawLine(goldInner, Offset(x0, y1), Offset(x0 + arm, y1), strokeMain)
   drawLine(goldInner, Offset(x1 - arm, y1), Offset(x1, y1), strokeMain)
   drawLine(goldInner, Offset(x1, y1 - arm), Offset(x1, y1), strokeMain)
  }
 }
}

private const val MINIMAP_FLUX_PLASMA_AGSL =
 """
 uniform float2 uRes;
 uniform float uTime;
 uniform float uSweepFrac;
 uniform float uRIn;
 uniform float uROut;
 uniform float3 uColA;
 uniform float3 uColB;

 half4 main(float2 fragCoord) {
   float2 p = fragCoord - 0.5 * uRes;
   float r = length(p);
   if (r < uRIn || r > uROut) return half4(0.0);
   float ang = atan(p.y, p.x) + 1.5707963;
   if (ang < 0.0) ang += 6.2831853;
   float normAng = ang / 6.2831853;
   if (normAng > uSweepFrac) return half4(0.0);

   float bandT = clamp((r - uRIn) / max(uROut - uRIn, 0.001), 0.0, 1.0);
   float tube = sin(bandT * 3.1415926);
   float helix1 = 0.5 + 0.5 * sin(ang * 9.0 - uTime * 4.2 + bandT * 4.5);
   float helix2 = 0.5 + 0.5 * cos(ang * 14.0 + uTime * 3.1 - bandT * 3.8);
   float plasma = clamp(0.45 * helix1 + 0.35 * helix2 + 0.35 * tube, 0.0, 1.0);

   half3 baseCol = mix(half3(uColA), half3(uColB), half(plasma));
   float spec = pow(tube, 2.6) * (0.45 + 0.55 * helix1);
   float headGlow = exp(-28.0 * max(uSweepFrac - normAng, 0.0));
   half3 finalCol = baseCol + half3(0.85, 0.98, 1.0) * half(spec * 0.55 + headGlow * 0.65);
   half alpha = half(clamp(tube * (0.78 + 0.22 * plasma), 0.0, 1.0));
   return half4(finalCol * alpha, alpha);
 }
 """

@Composable
fun FluxEmblem(sizeDp: Dp = 13.dp, modifier: Modifier = Modifier) {
 val visualRev = RiftVisualForgeState.visualRevision
 val fluxRec = remember(visualRev) { RiftVisualForgeState.getRecipe(ForgeElementTarget.CURRENCY_FLUX_ICON) }
 val ribbonCol = remember(fluxRec) { if (fluxRec.isFactoryDefault) Color(0xFF38BDF8) else Color(fluxRec.trimColorInt) }
 val deepCol = remember(fluxRec) { if (fluxRec.isFactoryDefault) Color(0xFF0284C7) else Color(fluxRec.primaryColorInt) }
 val coreCol = remember(fluxRec) { if (fluxRec.isFactoryDefault) Color(0xFF00F5D4) else Color(fluxRec.glowColorInt) }
 Canvas(modifier = Modifier.size(sizeDp).then(modifier)) {
  val cx = size.width * 0.5f; val cy = size.height * 0.5f; val r = size.minDimension * 0.46f
  if (r <= 0.5f) return@Canvas
  drawCircle(coreCol.copy(alpha = 0.24f), r * 1.08f, Offset(cx, cy))
  drawCircle(Color(0xFF040D1A), r * 0.94f, Offset(cx, cy))
  drawCircle(deepCol.copy(alpha = 0.65f), r * 0.92f, Offset(cx, cy), style = Stroke(width = (r * 0.14f).coerceAtLeast(0.8f)))

  val outerArcR = r * 0.80f
  val innerArcR = r * 0.58f
  val outerStroke = (r * 0.20f).coerceAtLeast(1.0f)
  val innerStroke = (r * 0.15f).coerceAtLeast(0.85f)
  for (i in 0 until 3) {
   val baseDeg = i * 120f - 25f
   drawArc(
    color = deepCol,
    startAngle = baseDeg,
    sweepAngle = 86f,
    useCenter = false,
    topLeft = Offset(cx - outerArcR, cy - outerArcR),
    size = Size(outerArcR * 2f, outerArcR * 2f),
    style = Stroke(width = outerStroke, cap = StrokeCap.Round),
   )
   drawArc(
    color = ribbonCol,
    startAngle = baseDeg + 8f,
    sweepAngle = 68f,
    useCenter = false,
    topLeft = Offset(cx - outerArcR, cy - outerArcR),
    size = Size(outerArcR * 2f, outerArcR * 2f),
    style = Stroke(width = outerStroke * 0.58f, cap = StrokeCap.Round),
   )
   drawArc(
    color = coreCol.copy(alpha = 0.92f),
    startAngle = baseDeg + 52f,
    sweepAngle = 72f,
    useCenter = false,
    topLeft = Offset(cx - innerArcR, cy - innerArcR),
    size = Size(innerArcR * 2f, innerArcR * 2f),
    style = Stroke(width = innerStroke, cap = StrokeCap.Round),
   )
   val nodeRad = Math.toRadians((baseDeg + 74f).toDouble())
   val nx = cx + cos(nodeRad).toFloat() * outerArcR
   val ny = cy + sin(nodeRad).toFloat() * outerArcR
   drawCircle(Color.White, (r * 0.12f).coerceAtLeast(0.8f), Offset(nx, ny))
  }

  drawCircle(
   brush = Brush.radialGradient(
    colors = listOf(Color.White, coreCol, ribbonCol.copy(alpha = 0.45f), Color.Transparent),
    center = Offset(cx - r * 0.08f, cy - r * 0.08f),
    radius = r * 0.48f,
   ),
   radius = r * 0.46f,
   center = Offset(cx, cy),
  )
 }
}

@Composable
fun FluxCrystalIcon(sizeDp: Dp = 13.dp, modifier: Modifier = Modifier) {
 FluxEmblem(sizeDp = sizeDp, modifier = modifier)
}

@Composable
fun RiftHudOverlay(
 engine: RiftGameEngine,
 fps: Int,
 sfxEnabled: Boolean,
 unreadCommsCount: Int,
 toastMessage: String?,
 frameTick: Int,
 cameraZoom: Float = engine.cameraZoom,
 @Suppress("UNUSED_PARAMETER") onOpenHangar: () -> Unit,
 onOpenCodex: () -> Unit,
 onOpenSyndicateCommand: () -> Unit,
 onOpenArmadaFleet: () -> Unit,
 onOpenComms: () -> Unit,
 onOpenDossier: () -> Unit,
 onOpenProgression: () -> Unit = onOpenDossier,
 onOpenSettings: () -> Unit,
 onCycleCameraZoom: () -> Unit = {},
 @Suppress("UNUSED_PARAMETER") isNexusStreaming: Boolean = false,
 isModalOpen: Boolean = false,
 onOpenNexus: () -> Unit = {},
 onRequestExitTutorial: () -> Unit = onOpenNexus,
 @Suppress("UNUSED_PARAMETER") onOpenModes: () -> Unit = onOpenNexus,
 onEngageBrake: () -> Unit,
 @Suppress("UNUSED_PARAMETER") onToggleMultifire: () -> Unit,
) {
 val uiUnlocked = RiftCalibrationState.isUiUnlockedForDragging
 if (isModalOpen && !uiUnlocked) return
 val context = LocalContext.current
 LaunchedEffect(context, engine) {
  if (engine.localPrefs == null) {
   engine.localPrefs = com.example.data.LocalPilotPrefs(context)
  }
 }
 val player = engine.localPlayer
 val tickRead = frameTick
 val visualRev = RiftVisualForgeState.visualRevision
 val textScale = engine.playfieldTextScale.coerceIn(0.65f, 1.45f)
 val cornerRadarScope = rememberCoroutineScope()
 var isCornerRadarExpanded by remember { mutableStateOf(false) }
 var cornerRadarCollapseJob by remember { mutableStateOf<Job?>(null) }
 val cornerRadarExpandScale by animateFloatAsState(
  targetValue = if (isCornerRadarExpanded) 1.62f else 1.0f,
  animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
  label = "top_left_corner_radar_expand_scale",
 )
 var showQuickShipBar by remember { mutableStateOf(false) }
 var showRiftLeaderboardModal by remember { mutableStateOf(false) }
 val canQuickChangeShip =
  !engine.isShipLockedForMatch && (!engine.isTeamBasedRankedMode() || engine.hasActiveSafeZone())
 LaunchedEffect(canQuickChangeShip, uiUnlocked, engine.isEphemeralPracticeRift) {
  if (!canQuickChangeShip || uiUnlocked || engine.isEphemeralPracticeRift) {
   showQuickShipBar = false
  }
 }
 LaunchedEffect(uiUnlocked) {
  if (uiUnlocked) {
   cornerRadarCollapseJob?.cancel()
   isCornerRadarExpanded = false
   showRiftLeaderboardModal = false
  }
 }
 BackHandler(enabled = showRiftLeaderboardModal) { showRiftLeaderboardModal = false }
 BackHandler(enabled = showQuickShipBar && !showRiftLeaderboardModal) { showQuickShipBar = false }

 val activeConduitTierIndex =
  RiftProgressionCatalog.CONDUIT_RANK_TIERS.indexOfFirst {
   engine.liveResonance in it.minResonance..it.maxResonance
  }.let { if (it < 0) RiftProgressionCatalog.CONDUIT_RANK_TIERS.lastIndex else it }
 var lastObservedTierIndex by remember { mutableIntStateOf(activeConduitTierIndex) }
 var promotedBannerTierIndex by remember { mutableIntStateOf(-1) }
 LaunchedEffect(activeConduitTierIndex, engine.isEphemeralPracticeRift, engine.hasJoinedMatch) {
  if (activeConduitTierIndex > lastObservedTierIndex) {
   lastObservedTierIndex = activeConduitTierIndex
   if (!engine.isEphemeralPracticeRift && engine.hasJoinedMatch) {
    promotedBannerTierIndex = activeConduitTierIndex
    delay(2800L)
    if (promotedBannerTierIndex == activeConduitTierIndex) promotedBannerTierIndex = -1
   }
  } else if (activeConduitTierIndex < lastObservedTierIndex) {
   lastObservedTierIndex = activeConduitTierIndex
   promotedBannerTierIndex = -1
  }
 }

 var rootScreenSize by remember { mutableStateOf(IntSize(1920, 1080)) }
 var bottomConsoleWidthPx by remember { mutableIntStateOf(0) }
 val density = LocalDensity.current
 val bottomRadarConsoleScale =
  if (RiftCalibrationState.minimapHidden && !uiUnlocked) 1.0f
  else RiftCalibrationState.bottomConsoleScale.coerceIn(0.50f, 1.40f)
 val bottomConsoleSpreadDp = remember(bottomConsoleWidthPx, bottomRadarConsoleScale, density) {
  val measuredDp = if (bottomConsoleWidthPx > 0) with(density) { (bottomConsoleWidthPx * bottomRadarConsoleScale).toDp().value } else 0f
  max(480f, measuredDp + 64f).dp
 }

 Box(
  modifier = Modifier.fillMaxSize().onGloballyPositioned { coords ->
   if (coords.size.width > 0 && coords.size.height > 0) rootScreenSize = coords.size
  }
 ) {
  val topBarRec = remember(visualRev) { RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_TOP_BAR) }
  val topBarEffScale = (RiftCalibrationState.topBarScale * topBarRec.pixelScale).coerceIn(0.6f, 1.8f)
  val activeTutorialStep = engine.currentPracticeTutorialStep()
  val showPracticeTutorialPanel =
   engine.isEphemeralPracticeRift && !uiUnlocked && activeTutorialStep != null
  val tutorialPhaseRad =
   ((System.currentTimeMillis() % 6283L) / 1000f) + (tickRead * 0.0001f)

  if (RiftCalibrationState.showScreenEdgeFluxGlow && !uiUnlocked) {
   ScreenEdgeFluxGlowOverlay(
    player = player,
    rootScreenSize = rootScreenSize,
    frameTick = tickRead,
   )
  }

  if (!engine.isEphemeralPracticeRift && !uiUnlocked) {
   TopLeftCornerRadarAndControls(
    engine = engine,
    player = player,
    activeShipId = player.shipId.coerceIn(1, 10),
    activeTrimStyle = RiftSpriteBaker.activeHullTrimStyle,
    visualRev = visualRev,
    frameTick = tickRead,
    textScale = textScale,
    canQuickChangeShip = canQuickChangeShip,
    isQuickShipBarOpen = showQuickShipBar,
    isRadarExpanded = isCornerRadarExpanded,
    radarExpandScale = cornerRadarExpandScale,
    hideRadarBlips = RiftCalibrationState.minimapHidden,
    onToggleRadarExpand = {
     cornerRadarCollapseJob?.cancel()
     if (isCornerRadarExpanded) {
      isCornerRadarExpanded = false
     } else {
      isCornerRadarExpanded = true
      cornerRadarCollapseJob = cornerRadarScope.launch {
       delay(3500L)
       isCornerRadarExpanded = false
      }
     }
    },
    onToggleQuickShipBar = { showQuickShipBar = !showQuickShipBar },
    onOpenHub = onOpenNexus,
    modifier =
     Modifier.align(Alignment.TopStart)
      .zIndex(if (isCornerRadarExpanded || cornerRadarExpandScale > 1.02f) 34f else 18f),
   )

   SquadronVerticalFluxStack(
    engine = engine,
    player = player,
    textScale = textScale,
    visualRev = visualRev,
    frameTick = tickRead,
    modifier =
     Modifier.align(Alignment.TopStart)
      .padding(start = 10.dp, top = 152.dp)
      .zIndex(17f),
   )
  }

  // Stationary, non-jumping Top-Left [+ ADD BOT], [PAUSE BOTS] & [CLEAR BOTS] buttons in Practice Rift
  if (engine.isEphemeralPracticeRift && !uiUnlocked) {
   val botCount = engine.activePracticeBotCount()
   val botsPaused = if (tickRead >= Int.MIN_VALUE) engine.practiceBotsPaused else false
   val highlightAddBot = activeTutorialStep == PracticeTutorialStep.ADD_BOT_AND_NEXUS
   Row(
    modifier =
     Modifier.align(Alignment.TopStart)
      .padding(start = 12.dp, top = 8.dp)
      .zIndex(16f),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
   ) {
     Box(
      modifier =
       Modifier.minimumInteractiveComponentSize()
        .goldenRiftTutorialHighlight(
         active = highlightAddBot,
         phaseRad = tutorialPhaseRad,
         cornerRadius = 10.dp,
        )
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(Color(0xEE060D1A))
        .border(
         width = 1.2.dp,
         color = if (highlightAddBot) Color(0xFFFFD700) else Color(0xFF00F5D4),
         shape = RoundedCornerShape(10.dp),
        )
        .clickable { engine.spawnPracticeBot() }
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .testTag("practice_add_bot_btn"),
      contentAlignment = Alignment.Center,
     ) {
      Text(
       text = if (botCount > 0) "+ ADD BOT ($botCount)" else "+ ADD BOT",
       color = if (highlightAddBot) Color(0xFFFEF08A) else Color(0xFF00F5D4),
       fontSize = (9.2f * textScale).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
      )
     }
     Box(
      modifier =
       Modifier.minimumInteractiveComponentSize()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(if (botsPaused) Color(0xEE2B1E05) else Color(0xEE060D1A))
        .border(
         width = 1.2.dp,
         color = if (botsPaused) Color(0xFFFACC15) else Color(0xFF00F5D4),
         shape = RoundedCornerShape(10.dp),
        )
        .clickable { engine.togglePracticeBotsPaused() }
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .testTag("practice_pause_bots_btn"),
      contentAlignment = Alignment.Center,
     ) {
      Text(
       text = if (botsPaused) "BOTS PAUSED" else "PAUSE BOTS",
       color = if (botsPaused) Color(0xFFFACC15) else Color(0xFF00F5D4),
       fontSize = (9.0f * textScale).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
      )
     }
     if (botCount > 0) {
      Box(
       modifier =
        Modifier.minimumInteractiveComponentSize()
         .heightIn(min = 48.dp)
         .clip(RoundedCornerShape(10.dp))
         .background(Color(0xEE180812))
         .border(
          width = 1.2.dp,
          color = Color(0xFFFB7185),
          shape = RoundedCornerShape(10.dp),
         )
         .clickable { engine.clearPracticeBots() }
         .padding(horizontal = 12.dp, vertical = 8.dp)
         .testTag("practice_clear_bots_btn"),
       contentAlignment = Alignment.Center,
      ) {
       Text(
        text = "- CLEAR BOTS",
        color = Color(0xFFFB7185),
        fontSize = (9.0f * textScale).sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        style = WingTelemetryTextStyle,
       )
      }
     }
    }
   }

   if (engine.isEphemeralPracticeRift && !uiUnlocked) {
    val highlightExitBtn = activeTutorialStep == PracticeTutorialStep.ADD_BOT_AND_NEXUS
    Row(
     modifier =
      Modifier.align(Alignment.TopCenter)
       .padding(top = 0.dp)
       .zIndex(15f)
       .drawBehind {
        val barH = 28.dp.toPx().coerceAtMost(size.height)
        val topY = (size.height - barH) * 0.5f
        val cr = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        drawRoundRect(
         color = Color(0xDD050C1A),
         topLeft = Offset(0f, topY),
         size = Size(size.width, barH),
         cornerRadius = cr,
        )
        drawRoundRect(
         color = Color(0xFF00F5D4).copy(alpha = 0.72f),
         topLeft = Offset(0f, topY),
         size = Size(size.width, barH),
         cornerRadius = cr,
         style = Stroke(width = 1.dp.toPx()),
        )
       }
       .padding(horizontal = 8.dp)
       .testTag("practice_rift_top_bar"),
     verticalAlignment = Alignment.CenterVertically,
     horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
     Text(
      text = if (activeTutorialStep != null) "TUTORIAL" else "RANGE",
      color = Color(0xFF00F5D4),
      fontSize = (9.0f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      modifier = Modifier.padding(end = 3.dp),
     )
     val activeCosmicHulls = remember { RiftCodex.getAllTenShips() }
     activeCosmicHulls.forEach { hullSpec ->
      val hullId = hullSpec.id
      val isActiveHull = player.shipId == hullId
      val hullCode =
       when (hullId) {
        1 -> "PLS"
        4 -> "QSR"
        5 -> "ORI"
        6 -> "UMB"
        7 -> "SOL"
        8 -> "MNT"
        9 -> "ECL"
        else -> "FRM"
       }
      Box(
       modifier =
        Modifier.minimumInteractiveComponentSize()
         .heightIn(min = 48.dp)
         .clickable {
          engine.switchLocalPlayerShip(hullId, forceFromHangar = true)
          engine.localPlayer.flux = engine.localPlayer.maxFlux
         }
         .testTag("practice_rift_hull_$hullId"),
       contentAlignment = Alignment.Center,
      ) {
       Box(
        modifier =
         Modifier.clip(RoundedCornerShape(6.dp))
          .background(if (isActiveHull) Color(0xFF00F5D4).copy(alpha = 0.26f) else Color(0xFF0C182B))
          .border(
           width = 1.dp,
           color = if (isActiveHull) Color(0xFF00F5D4) else Color(0xFF334155),
           shape = RoundedCornerShape(6.dp),
          )
          .padding(horizontal = 5.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
       ) {
        Text(
         text = hullCode,
         color = if (isActiveHull) Color.White else Color(0xFF94A3B8),
         fontSize = (8.0f * textScale).sp,
         fontWeight = FontWeight.Black,
         fontFamily = FontFamily.Monospace,
         maxLines = 1,
         softWrap = false,
        )
       }
      }
     }
     Box(
      modifier =
       Modifier.padding(start = 2.dp)
        .minimumInteractiveComponentSize()
        .heightIn(min = 48.dp)
        .clickable { onRequestExitTutorial() }
        .testTag("practice_rift_exit_btn"),
      contentAlignment = Alignment.Center,
     ) {
      Box(
       modifier =
        Modifier.goldenRiftTutorialHighlight(
         active = highlightExitBtn,
         phaseRad = tutorialPhaseRad,
         cornerRadius = 6.dp,
        )
         .clip(RoundedCornerShape(6.dp))
         .background(Color(0xFF0D253B))
         .border(
          1.dp,
          if (highlightExitBtn) Color(0xFFFFD700) else Color(0xFF38BDF8),
          RoundedCornerShape(6.dp),
         )
         .padding(horizontal = 8.dp, vertical = 3.dp),
       contentAlignment = Alignment.Center,
      ) {
       Text(
        text = if (activeTutorialStep != null) "EXIT TUTORIAL" else "EXIT RIFT",
        color = if (highlightExitBtn) Color(0xFFFEF08A) else Color(0xFF38BDF8),
        fontSize = (8.4f * textScale).sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        softWrap = false,
       )
      }
     }
    }

    if (activeTutorialStep != null) {
     val totalSteps = PracticeTutorialStep.entries.size
     val isFinalStep = activeTutorialStep.stepNumber >= totalSteps
     Column(
      modifier =
       Modifier.align(Alignment.TopStart)
        .padding(start = 12.dp, top = 62.dp)
        .zIndex(15f)
        .widthIn(min = 240.dp, max = 336.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xF0060D1A))
        .border(1.3.dp, Color(0xFFFACC15).copy(alpha = 0.88f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 9.dp)
        .testTag("practice_tutorial_panel"),
      verticalArrangement = Arrangement.spacedBy(5.dp),
     ) {
      Row(
       modifier = Modifier.fillMaxWidth(),
       verticalAlignment = Alignment.CenterVertically,
       horizontalArrangement = Arrangement.SpaceBetween,
      ) {
       Text(
        text = "FLIGHT BRIEFING // STEP ${activeTutorialStep.stepNumber}/$totalSteps",
        color = Color(0xFF00F5D4),
        fontSize = (8.2f * textScale).sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        style = WingTelemetryTextStyle,
       )
       Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
       ) {
        for (idx in 0 until totalSteps) {
         val reached = idx <= engine.practiceTutorialStepIndex
         val isCur = idx == engine.practiceTutorialStepIndex
         Box(
          modifier =
           Modifier.width(if (isCur) 13.dp else 6.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(
             when {
              isCur -> Color(0xFFFFD700)
              reached -> Color(0xFF00F5D4)
              else -> Color(0xFF1E293B)
             }
            ),
         )
        }
       }
      }

      Text(
       text = activeTutorialStep.title,
       color = Color(0xFFFFD700),
       fontSize = (10.6f * textScale).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
      )

      Text(
       text = activeTutorialStep.body,
       color = Color(0xFFE2E8F0),
       fontSize = (9.2f * textScale).sp,
       lineHeight = (12.4f * textScale).sp,
       fontWeight = FontWeight.Medium,
      )

      Row(
       modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
       verticalAlignment = Alignment.CenterVertically,
       horizontalArrangement = Arrangement.SpaceBetween,
      ) {
       Box(
        modifier =
         Modifier.minimumInteractiveComponentSize()
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xFF0F172A))
          .border(1.dp, Color(0xFF64748B), RoundedCornerShape(8.dp))
          .clickable { engine.skipPracticeTutorial() }
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .testTag("practice_tutorial_skip_btn"),
        contentAlignment = Alignment.Center,
       ) {
        Text(
         text = "SKIP",
         color = Color(0xFFCBD5E1),
         fontSize = (8.8f * textScale).sp,
         fontWeight = FontWeight.Black,
         fontFamily = FontFamily.Monospace,
         style = WingTelemetryTextStyle,
        )
       }

       Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
       ) {
        if (isFinalStep) {
         Box(
          modifier =
           Modifier.minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0D253B))
            .border(1.dp, Color(0xFF00F5D4), RoundedCornerShape(8.dp))
            .clickable { onOpenNexus() }
            .padding(horizontal = 11.dp, vertical = 8.dp)
            .testTag("practice_tutorial_enter_nexus_btn"),
          contentAlignment = Alignment.Center,
         ) {
          Text(
           text = "RIFT HUB",
           color = Color(0xFF00F5D4),
           fontSize = (8.8f * textScale).sp,
           fontWeight = FontWeight.Black,
           fontFamily = FontFamily.Monospace,
           style = WingTelemetryTextStyle,
          )
         }
        }
        Box(
         modifier =
          Modifier.minimumInteractiveComponentSize()
           .heightIn(min = 48.dp)
           .clip(RoundedCornerShape(8.dp))
           .background(Color(0xFF422006))
           .border(1.2.dp, Color(0xFFFFD700), RoundedCornerShape(8.dp))
           .clickable { engine.advancePracticeTutorialStep() }
           .padding(horizontal = 14.dp, vertical = 8.dp)
           .testTag("practice_tutorial_next_btn"),
         contentAlignment = Alignment.Center,
        ) {
         Text(
          text = if (isFinalStep) "KEEP FLYING" else "NEXT >",
          color = Color(0xFFFEF08A),
          fontSize = (8.8f * textScale).sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          style = WingTelemetryTextStyle,
         )
        }
       }
      }
     }
    }
   } else if (engine.activeRankedMode != RankedGameMode.SECTOR_CONVERGENCE || engine.isCustomGameActive() || uiUnlocked) {
   val mode = engine.effectiveModeRules()
   val topBarDragMod =
    Modifier.align(Alignment.TopCenter)
     .padding(top = 6.dp)
     .offset { IntOffset(RiftCalibrationState.topBarOffset.x.roundToInt(), RiftCalibrationState.topBarOffset.y.roundToInt()) }
     .graphicsLayer { scaleX = topBarEffScale; scaleY = topBarEffScale; transformOrigin = TransformOrigin(0.5f, 0f) }
     .then(
      if (uiUnlocked) {
       Modifier.pointerInput(Unit) {
        detectDragGestures(
         onDragEnd = { RiftCalibrationState.savePersistedLayout(context) },
         onDragCancel = { RiftCalibrationState.savePersistedLayout(context) },
        ) { change, dragAmount -> change.consume(); RiftCalibrationState.topBarOffset += dragAmount }
       }.wysiwygUnlockOutline(enabled = true, cornerRadius = 9.dp)
      } else Modifier
     )
   if (mode == RankedGameMode.RIFT_CONTROL && !uiUnlocked) {
    RiftControlTugOfWarHudBar(engine, player.freq, textScale, onOpenNexus, topBarDragMod.zIndex(11f), topBarRec, tickRead)
   } else {
    val defaultAccent = when (mode) {
     RankedGameMode.RIFT_SKIRMISH -> Color(0xFFF59E0B)
     RankedGameMode.FLUX_CORE -> Color(0xFF00F5D4)
     RankedGameMode.STASIS_BREACH -> Color(0xFFA855F7)
     RankedGameMode.RIFT_CONTROL -> Color(0xFF38BDF8)
     RankedGameMode.SYNDICATE_WARS -> Color(0xFFEF4444)
     RankedGameMode.FRACTURE -> Color(0xFF2DD4BF)
     RankedGameMode.RIFT_IGNITION -> Color(0xFFF59E0B)
     RankedGameMode.SECTOR_CONVERGENCE -> Color(0xFF38BDF8)
    }
    val modeAccent = if (topBarRec.isFactoryDefault) defaultAccent else Color(topBarRec.trimColorInt)
    val topBarBg = if (topBarRec.isFactoryDefault) Color(0xD9060E1C) else Color(topBarRec.primaryColorInt).copy(alpha = topBarRec.surfaceOpacity.coerceIn(0.25f, 0.98f))
    val teamCap = engine.teamSize.coerceAtLeast(1)
    val westAlive = engine.ships.count { it.freq == 0 && it.respawnTimer <= 0f }
    val eastAlive = engine.ships.count { it.freq == 1 && it.respawnTimer <= 0f }
    val localIsEast = player.freq == 1
    val yourAlive = if (localIsEast) eastAlive else westAlive
    val enemyAlive = if (localIsEast) westAlive else eastAlive
    val yourRounds = if (localIsEast) engine.skirmishEastRoundWins else engine.skirmishWestRoundWins
    val enemyRounds = if (localIsEast) engine.skirmishWestRoundWins else engine.skirmishEastRoundWins
    val yourCaptures = if (localIsEast) engine.stasisEastCaptures else engine.stasisWestCaptures
    val enemyCaptures = if (localIsEast) engine.stasisWestCaptures else engine.stasisEastCaptures
    val yourCoreHp = (if (localIsEast) engine.eastBrigGeneratorHp else engine.westBrigGeneratorHp).toInt()
    val enemyCoreHp = (if (localIsEast) engine.westBrigGeneratorHp else engine.eastBrigGeneratorHp).toInt()
    val yourCtrlScore = (if (localIsEast) engine.riftControlEastScore else engine.riftControlWestScore).toInt()
    val enemyCtrlScore = (if (localIsEast) engine.riftControlWestScore else engine.riftControlEastScore).toInt()
    val capMaxHp = engine.fractureCapacitorMaxHp.coerceAtLeast(1f)
    val yourCapPct =
     (((if (localIsEast) engine.fractureEastCapacitorHp else engine.fractureWestCapacitorHp) / capMaxHp) * 100f)
      .roundToInt()
      .coerceIn(0, 100)
    val enemyCapPct =
     (((if (localIsEast) engine.fractureWestCapacitorHp else engine.fractureEastCapacitorHp) / capMaxHp) * 100f)
      .roundToInt()
      .coerceIn(0, 100)
    val allyBlue = Color(0xFF38BDF8)
    val enemyRed = Color(0xFFFB7185)
    val customPrefix = if (engine.isCustomGameActive()) "CUSTOM: ${engine.currentCustomGame?.title ?: "Custom Match"} • " else ""

    val modeAnnotatedText: AnnotatedString = buildAnnotatedString {
     if (customPrefix.isNotEmpty()) {
      withStyle(SpanStyle(color = Color(0xFFC084FC))) { append(customPrefix) }
     }
     when (mode) {
      RankedGameMode.RIFT_SKIRMISH -> {
       val rndSec = engine.skirmishRoundTimerSec.toInt().coerceAtLeast(0)
       val rndTime = String.format(Locale.US, "%d:%02d", rndSec / 60, rndSec % 60)
       withStyle(SpanStyle(color = allyBlue)) {
        append("YOUR TEAM $yourAlive/$teamCap [$yourRounds]")
       }
       withStyle(SpanStyle(color = modeAccent)) {
        append("  •  RIFT SKIRMISH (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket}) RND ${engine.skirmishCurrentRound} ($rndTime)  •  ")
       }
       withStyle(SpanStyle(color = enemyRed)) {
        append("[$enemyRounds] $enemyAlive/$teamCap ENEMY TEAM")
       }
      }
      RankedGameMode.FLUX_CORE -> {
       val carrierShip = engine.ships.firstOrNull {
        it.id == engine.fluxCoreCarrierEntityId || (engine.fluxCoreOrb.carrierShipId != -1 && it.shipId == engine.fluxCoreOrb.carrierShipId)
       }
       val tier = engine.fluxCoreOrb.overchargeTier
       val holdSec = engine.fluxCoreOrb.holdDurationSec.toInt()
       when {
        engine.fluxCoreCarrierEntityId == player.id -> {
         withStyle(SpanStyle(color = allyBlue)) {
          append("YOUR TEAM • YOU HOLD FLUX CORE (TIER $tier/10)")
         }
         withStyle(SpanStyle(color = modeAccent)) { append(" • HOLD ${holdSec}s") }
        }
        carrierShip != null && engine.areAllied(player, carrierShip) -> {
         withStyle(SpanStyle(color = allyBlue)) {
          append("YOUR TEAM • ${carrierShip.callsign} (TIER $tier/10)")
         }
         withStyle(SpanStyle(color = modeAccent)) { append(" • HOLD ${holdSec}s") }
        }
        carrierShip != null -> {
         withStyle(SpanStyle(color = modeAccent)) { append("FLUX CORE • HOLD ${holdSec}s  •  ") }
         withStyle(SpanStyle(color = enemyRed)) {
          append("ENEMY TEAM • ${carrierShip.callsign} (TIER $tier/10)")
         }
        }
        else -> {
         withStyle(SpanStyle(color = modeAccent)) {
          append("FLUX CORE • ORB UNCLAIMED (${engine.fluxCoreOrb.x.toInt()},${engine.fluxCoreOrb.y.toInt()}) • HOLD ${holdSec}s")
         }
        }
       }
      }
      RankedGameMode.STASIS_BREACH -> {
       val sbSec = engine.stasisBreachMatchTimerSec.toInt().coerceAtLeast(0)
       val sbTime = String.format(Locale.US, "%d:%02d", sbSec / 60, sbSec % 60)
       withStyle(SpanStyle(color = allyBlue)) {
        append("YOUR TEAM $yourCaptures CAP (CORE $yourCoreHp)")
       }
       withStyle(SpanStyle(color = modeAccent)) {
        append("  •  STASIS BREACH $sbTime (YOU ${engine.localStasisCaptures})  •  ")
       }
       withStyle(SpanStyle(color = enemyRed)) {
        append("(CORE $enemyCoreHp) $enemyCaptures CAP ENEMY TEAM")
       }
      }
      RankedGameMode.RIFT_CONTROL -> {
       val mins = (engine.riftControlMatchTimerSec.toInt().coerceAtLeast(0)) / 60
       val secs = (engine.riftControlMatchTimerSec.toInt().coerceAtLeast(0)) % 60
       val timeFmt = String.format(Locale.US, "%d:%02d", mins, secs)
       withStyle(SpanStyle(color = allyBlue)) {
        append("YOUR TEAM $yourCtrlScore")
       }
       withStyle(SpanStyle(color = modeAccent)) {
        append("  •  RIFT CONTROL (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket}) $timeFmt  •  ")
       }
       withStyle(SpanStyle(color = enemyRed)) {
        append("$enemyCtrlScore ENEMY TEAM")
       }
      }
      RankedGameMode.SYNDICATE_WARS -> {
       val yourSynTag = player.syndicateTag.ifBlank { "SYN" }
       val enemySynTag = engine.rivalSyndicateWarTag.ifBlank { "OPP" }
       if (engine.isStasisBreachRulesActive()) {
        val sbSec = engine.stasisBreachMatchTimerSec.toInt().coerceAtLeast(0)
        val sbTime = String.format(Locale.US, "%d:%02d", sbSec / 60, sbSec % 60)
        withStyle(SpanStyle(color = allyBlue)) {
         append("YOUR TEAM [$yourSynTag] $yourCaptures CAP")
        }
        withStyle(SpanStyle(color = modeAccent)) {
         append("  •  SYNDICATE WARS (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket}) $sbTime  •  ")
        }
        withStyle(SpanStyle(color = enemyRed)) {
         append("$enemyCaptures CAP [$enemySynTag] ENEMY TEAM")
        }
       } else {
        val rndSec = engine.skirmishRoundTimerSec.toInt().coerceAtLeast(0)
        val rndTime = String.format(Locale.US, "%d:%02d", rndSec / 60, rndSec % 60)
        withStyle(SpanStyle(color = allyBlue)) {
         append("YOUR TEAM [$yourSynTag] $yourAlive/$teamCap [$yourRounds]")
        }
        withStyle(SpanStyle(color = modeAccent)) {
         append("  •  SYNDICATE WARS (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket}) $rndTime  •  ")
        }
        withStyle(SpanStyle(color = enemyRed)) {
         append("[$enemyRounds] $enemyAlive/$teamCap [$enemySynTag] ENEMY TEAM")
        }
       }
      }
      RankedGameMode.FRACTURE -> {
       val fSec = engine.fractureMatchTimerSec.toInt().coerceAtLeast(0)
       val fTime = String.format(Locale.US, "%d:%02d", fSec / 60, fSec % 60)
       val holdLabel =
        when {
         engine.fractureIsContested -> "CONTESTED"
         engine.fractureHolderFreq == player.freq -> "YOUR HOLD +35%"
         engine.fractureHolderFreq == (1 - player.freq) -> "ENEMY HOLD"
         else -> "CONTESTED"
        }
       withStyle(SpanStyle(color = allyBlue)) {
        append("YOUR CAP $yourCapPct%")
       }
       withStyle(SpanStyle(color = modeAccent)) {
        append("  •  FRACTURE (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket}) $fTime • $holdLabel  •  ")
       }
       withStyle(SpanStyle(color = enemyRed)) {
        append("$enemyCapPct% ENEMY CAP")
       }
      }
      RankedGameMode.RIFT_IGNITION -> {
       val igSec = engine.ignitionRoundTimerSec.toInt().coerceAtLeast(0)
       val igTime = String.format(Locale.US, "%d:%02d", igSec / 60, igSec % 60)
       val localAttacking = player.freq == engine.ignitionAttackerFreq
       val roleBadge = if (localAttacking) "ATTACK: INSTALL CORE" else "DEFEND: BLOCK CORE"
       val roleCol = if (localAttacking) Color(0xFF00F5D4) else Color(0xFFF59E0B)
       val yourIgWins = if (localIsEast) engine.ignitionEastRoundWins else engine.ignitionWestRoundWins
       val enemyIgWins = if (localIsEast) engine.ignitionWestRoundWins else engine.ignitionEastRoundWins
       withStyle(SpanStyle(color = allyBlue)) {
        append("YOUR TEAM [$yourIgWins/3]")
       }
       withStyle(SpanStyle(color = modeAccent)) {
        append("  •  RIFT IGNITION R${engine.ignitionRoundNumber} ($igTime) • ")
       }
       withStyle(SpanStyle(color = roleCol)) {
        append(roleBadge)
       }
       withStyle(SpanStyle(color = modeAccent)) {
        append("  •  ")
       }
       withStyle(SpanStyle(color = enemyRed)) {
        append("[$enemyIgWins/3] ENEMY")
       }
      }
      RankedGameMode.SECTOR_CONVERGENCE -> {
       withStyle(SpanStyle(color = modeAccent)) {
        append("SECTOR CONVERGENCE • TOP STATUS BAR")
       }
      }
     }
    }

    Box(
     modifier = topBarDragMod.zIndex(11f).clip(RoundedCornerShape(9.dp))
      .background(topBarBg).border((1.0f * topBarRec.borderWeight).dp, modeAccent, RoundedCornerShape(9.dp))
      .clickable(enabled = !uiUnlocked) { onOpenNexus() }.padding(horizontal = (11f * textScale).dp, vertical = (5.5f * textScale).dp)
      .testTag("hud_ranked_mode_banner"),
     contentAlignment = Alignment.Center,
    ) {
     Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      if (mode == RankedGameMode.FLUX_CORE) FluxEmblem(sizeDp = (11.5f * textScale).dp)
      if (mode == RankedGameMode.RIFT_IGNITION) {
       val yourIgWins = if (localIsEast) engine.ignitionEastRoundWins else engine.ignitionWestRoundWins
       Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp), verticalAlignment = Alignment.CenterVertically) {
        for (pip in 1..3) {
         Box(
          modifier = Modifier.size((6.5f * textScale).dp)
           .clip(CircleShape)
           .background(if (pip <= yourIgWins) allyBlue else Color(0xFF1E293B))
           .border(0.8.dp, allyBlue.copy(alpha = 0.8f), CircleShape),
         )
        }
       }
      }
      Text(modeAnnotatedText, fontSize = (10.4f * textScale).sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, style = WingTelemetryTextStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
      if (mode == RankedGameMode.RIFT_IGNITION) {
       val enemyIgWins = if (localIsEast) engine.ignitionWestRoundWins else engine.ignitionEastRoundWins
       Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp), verticalAlignment = Alignment.CenterVertically) {
        for (pip in 1..3) {
         Box(
          modifier = Modifier.size((6.5f * textScale).dp)
           .clip(CircleShape)
           .background(if (pip <= enemyIgWins) enemyRed else Color(0xFF1E293B))
           .border(0.8.dp, enemyRed.copy(alpha = 0.8f), CircleShape),
         )
        }
       }
      }
     }
    }
   }
  }

  val fractureFluxAnchorActive =
   engine.isFractureRulesActive() && !uiUnlocked && engine.fractureFluxRechargeBoostForShip(player) > 1.01f
  if (fractureFluxAnchorActive) {
   Row(
    modifier =
     Modifier.align(Alignment.TopCenter)
      .padding(top = 36.dp)
      .zIndex(14f)
      .clip(RoundedCornerShape(50))
      .background(Color(0xE6041A21))
      .border(1.dp, Color(0xFF00F5D4).copy(alpha = 0.88f), RoundedCornerShape(50))
      .padding(horizontal = (10f * textScale).dp, vertical = (3.5f * textScale).dp)
      .testTag("hud_fracture_flux_anchor_pill"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
   ) {
    FluxEmblem(sizeDp = (10.5f * textScale).dp)
    Text(
     text = "FRACTURE ANCHOR • +35% FLUX",
     color = Color(0xFF00F5D4),
     fontSize = (9.6f * textScale).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     maxLines = 1,
    )
   }
  }

  // Unobtrusive Rift-Styled 10s Between-Round Ready-Up Pill & 1v1 Abyssal Escalation Alert (Rift Skirmish / Syndicate Wars)
  if (engine.isSkirmishRulesActive() && !uiUnlocked) {
   val readyRem = engine.skirmishReadyCountdownSec
   val hasModalAnnouncement = engine.roundEndBannerTimerSec > 0f || engine.matchEndSummaryVisible
   val show1v1Banner = (engine.skirmishIs1v1Escalated || engine.skirmish1v1AlertTimer > 0f) && !hasModalAnnouncement
   val showReadyPill = readyRem > 0.01f && !hasModalAnnouncement
   if (showReadyPill || show1v1Banner) {
    Column(
     modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp).zIndex(15f),
     horizontalAlignment = Alignment.CenterHorizontally,
     verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
     if (showReadyPill) {
      val readyFrac = (1f - (readyRem / 10.0f)).coerceIn(0f, 1f)
      Column(
       modifier =
        Modifier.clip(RoundedCornerShape(9.dp))
         .background(Color(0xE605101F))
         .border(1.dp, Color(0xFF00F5D4).copy(alpha = 0.82f), RoundedCornerShape(9.dp))
         .padding(horizontal = (11f * textScale).dp, vertical = (4.5f * textScale).dp)
         .testTag("hud_skirmish_ready_up_pill"),
       horizontalAlignment = Alignment.CenterHorizontally,
       verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
       val nextRoundNum = engine.skirmishWestRoundWins + engine.skirmishEastRoundWins + 1
       Text(
        text = String.format(Locale.US, "ROUND %d READY-UP • LAUNCH IN %.1fs", nextRoundNum, readyRem),
        color = Color(0xFF00F5D4),
        fontSize = (10.0f * textScale).sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        style = WingTelemetryTextStyle,
        maxLines = 1,
       )
       Box(
        modifier = Modifier.width((184f * textScale).dp).height(3.5.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF0F1E36))
       ) {
        Box(
         modifier = Modifier.fillMaxWidth(readyFrac).height(3.5.dp).background(Color(0xFF00F5D4), RoundedCornerShape(2.dp))
        )
       }
      }
     } else if (show1v1Banner) {
      val alertText =
       if (engine.skirmish1v1AlertTimer > 0f && engine.skirmish1v1AlertBanner.isNotBlank()) {
        engine.skirmish1v1AlertBanner
       } else {
        "1V1 ABYSSAL ESCALATION • MAX TEMPO"
       }
      Row(
       modifier =
        Modifier.clip(RoundedCornerShape(9.dp))
         .background(Brush.horizontalGradient(listOf(Color(0xD9041821), Color(0xD908262A), Color(0xD9041821))))
         .border(1.dp, Color(0xFF34D399).copy(alpha = 0.85f), RoundedCornerShape(9.dp))
         .padding(horizontal = (10f * textScale).dp, vertical = (4f * textScale).dp)
         .testTag("hud_skirmish_1v1_escalation_pill"),
       verticalAlignment = Alignment.CenterVertically,
       horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
       FluxEmblem(sizeDp = (10.5f * textScale).dp)
       Text(
        text = alertText,
        color = Color(0xFF6EE7B7),
        fontSize = (9.6f * textScale).sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        style = WingTelemetryTextStyle,
        maxLines = 1,
       )
      }
     }
    }
   }
  }

  // Enlarged centered ~1/2-screen Between-Round Announcement Card (Skirmish, Syndicate Wars, Rift Ignition)
  if (
   engine.roundEndBannerTimerSec > 0f &&
    engine.roundEndSummaryTitle.isNotBlank() &&
    !engine.matchEndSummaryVisible &&
    !uiUnlocked
  ) {
   RoundEndSummaryToast(
    title = engine.roundEndSummaryTitle,
    subtitle = engine.roundEndSummarySubtitle,
    remainingSec = engine.roundEndBannerTimerSec,
    nextRoundCountdownSec = engine.roundEndNextRoundCountdownSec,
    nextRoundNumber = engine.roundEndNextRoundNumber,
    textScale = textScale,
    modifier = Modifier.align(Alignment.Center).zIndex(24f),
   )
  }

  // Dedicated Match-End Summary Screen across all ranked, team, objective, and timed modes
  if (engine.matchEndSummaryVisible && !uiUnlocked) {
   MatchEndSummaryOverlay(
    modeTitle = engine.matchEndModeTitle,
    winnerTitle = engine.matchEndWinnerTitle,
    scoreSummary = engine.matchEndScoreSummary,
    localWon = engine.matchEndLocalWon,
    personalStats = engine.matchEndPersonalStats,
    kills = player.kills,
    deaths = player.deaths,
    shipName = player.spec.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US),
    liveResonance = engine.liveResonance,
    remainingSec = engine.matchEndDisplayTimerSec,
    textScale = textScale,
    onContinue = { engine.dismissMatchEndSummary() },
    onOpenHub = {
     engine.dismissMatchEndSummary()
     onOpenNexus()
    },
    modifier = Modifier.align(Alignment.Center).zIndex(26f),
   )
  }

  if (promotedBannerTierIndex in RiftProgressionCatalog.CONDUIT_RANK_TIERS.indices) {
   val promotedTier = RiftProgressionCatalog.CONDUIT_RANK_TIERS[promotedBannerTierIndex]
   val promotedAccent = Color(promotedTier.accentColorHex)
   val promoResonanceIcon =
    remember(visualRev, RiftSpriteBaker.spriteVisualRevision) {
     RiftSpriteBaker.resonanceIconBitmap.asImageBitmap()
    }
   Box(
    modifier = Modifier.align(Alignment.TopCenter)
     .padding(top = if (showPracticeTutorialPanel) 172.dp else 48.dp)
     .zIndex(22f)
     .minimumInteractiveComponentSize()
     .clip(RoundedCornerShape(10.dp))
     .background(Brush.horizontalGradient(listOf(Color(0xEE081B33), Color(0xEE102438), Color(0xEE081B33))))
     .border(1.3.dp, promotedAccent, RoundedCornerShape(10.dp))
     .clickable { onOpenProgression() }
     .padding(horizontal = (12f * textScale).dp, vertical = (5f * textScale).dp)
     .testTag("hud_level_up_banner"),
    contentAlignment = Alignment.Center,
   ) {
    Row(
     verticalAlignment = Alignment.CenterVertically,
     horizontalArrangement = Arrangement.spacedBy((5f * textScale).dp),
    ) {
     Image(
      bitmap = promoResonanceIcon,
      contentDescription = "Resonance",
      filterQuality = FilterQuality.High,
      modifier = Modifier.size((13f * textScale).dp),
     )
     Text(
      "CONDUIT RANK ACHIEVED: ${promotedTier.title} — TAP FOR RESONANCE",
      color = Color(0xFFFFD700),
      fontSize = (9.5f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      maxLines = 1,
     )
    }
   }
  }

  val killFeedRec = remember(visualRev) { RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_KILL_FEED) }
  val killFeedEffScale = (RiftCalibrationState.killLogScale * killFeedRec.pixelScale).coerceIn(0.55f, 1.85f)
  Column(
   modifier = Modifier.align(Alignment.TopEnd)
    .offset { IntOffset(RiftCalibrationState.killLogOffset.x.roundToInt(), RiftCalibrationState.killLogOffset.y.roundToInt()) }
    .then(
     if (uiUnlocked) {
      Modifier.pointerInput(Unit) {
       detectDragGestures(
        onDragEnd = { RiftCalibrationState.savePersistedLayout(context) },
        onDragCancel = { RiftCalibrationState.savePersistedLayout(context) },
       ) { change, dragAmount -> change.consume(); RiftCalibrationState.killLogOffset += dragAmount }
      }.wysiwygUnlockOutline(enabled = true, cornerRadius = 8.dp)
     } else {
      Modifier.clickable(
       interactionSource = remember { MutableInteractionSource() },
       indication = null,
      ) {
       showRiftLeaderboardModal = !showRiftLeaderboardModal
      }
     }
    )
    .graphicsLayer {
     scaleX = killFeedEffScale; scaleY = killFeedEffScale
     transformOrigin = TransformOrigin(1f, 0f)
    }
    .padding(top = 6.dp, end = 8.dp)
    .width(256.dp)
    .heightIn(min = 48.dp)
    .then(
     if (!killFeedRec.isFactoryDefault) {
      Modifier.clip(RoundedCornerShape(8.dp))
       .background(Color(killFeedRec.primaryColorInt).copy(alpha = (killFeedRec.surfaceOpacity * 0.65f).coerceIn(0.15f, 0.85f)))
       .border((0.9f * killFeedRec.borderWeight).dp, Color(killFeedRec.trimColorInt).copy(alpha = 0.65f), RoundedCornerShape(8.dp))
     } else Modifier
    )
    .padding(horizontal = 4.dp, vertical = 2.dp)
    .testTag("hud_kill_log_window"),
   verticalArrangement = Arrangement.spacedBy(2.dp),
   horizontalAlignment = Alignment.End,
  ) {
   Row(
    modifier =
     Modifier.clip(RoundedCornerShape(8.dp))
      .background(Color(0x99061122))
      .border(0.8.dp, Color(0x6638BDF8), RoundedCornerShape(8.dp))
      .padding(horizontal = 8.dp, vertical = 2.5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
   ) {
    Text(
     text = if (uiUnlocked) "TACTICAL KILL FEED" else "RIFT BOARD",
     color = Color(0xFF7DD3FC),
     fontSize = (8.8f * textScale).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     maxLines = 1,
    )
   }
   engine.killFeed.take(8).forEachIndexed { index, entry ->
    KillFeedRow(entry = entry, alpha = ((8 - index) / 8.0f).coerceIn(0.15f, 1.0f))
   }
  }

  val safeZoneActive = engine.hasActiveSafeZone()
  val activeUnstableRift = engine.anomalies.firstOrNull { it.isUnstableMergedRift && it.life > 0f }
  val hasUnstableRift = activeUnstableRift != null && (!engine.isHubOverwatchActive || engine.hasJoinedMatch)
  val suppressOverlapBanner = engine.roundEndBannerTimerSec > 0f || engine.matchEndSummaryVisible
  val shutdownBanner = engine.highBountyShutdownBanner
  val hasShutdown = !suppressOverlapBanner && !shutdownBanner.isNullOrBlank() && engine.highBountyShutdownTimer > 0f
  val hasIdleDrain = player.isIdleDraining && player.respawnTimer <= 0f
  val hasToast = !suppressOverlapBanner && !toastMessage.isNullOrBlank()
  val distFromCenter = hypot(player.x - 4000f, player.y - 4000f)
  val safeZoneHalfSpan = (engine.safeZone.width() * 0.5f) * RiftCalibrationState.safeZoneScale
  val hasSafeLockout = safeZoneActive && player.safeZoneLockoutTimer > 0f && player.respawnTimer <= 0f && distFromCenter <= safeZoneHalfSpan + 260f
  val hasSafeEviction = safeZoneActive && player.inSafeZone && player.respawnTimer <= 0f && player.safeZoneStayTimer >= 3.0f

  if (hasUnstableRift || hasShutdown || hasIdleDrain || hasToast || hasSafeLockout || hasSafeEviction || uiUnlocked) {
   val warnRec = remember(visualRev) { RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_WARNING_BANNER) }
   val warnScale = (RiftCalibrationState.idleWarningBannerScale * warnRec.pixelScale).coerceIn(0.6f, 1.8f)
   val pulseWave = 0.55f + 0.45f * (0.5f + 0.5f * sin((System.currentTimeMillis() % 440L) / 440f * 6.28318f))
   val fluxPctInt = ((player.flux / player.maxFlux).coerceIn(0f, 1f) * 100f).roundToInt()
   val drainPctInt = (RiftCalibrationState.playfieldIdleDrainPctPerSec * 100f).roundToInt()
   val evictionRemSec = (RiftCalibrationState.safeZoneIdleLimitSec - player.safeZoneStayTimer).coerceAtLeast(0f)

   val promptTitle: String
   val promptSubtitle: String?
   val promptBg: Color
   val promptBorder: Color
   val promptTextColor: Color

   when {
    hasUnstableRift -> {
     promptTitle = String.format(Locale.US, "UNSTABLE RIFT CONVERGENCE • DETONATION IN %.1fs", activeUnstableRift!!.life.coerceAtLeast(0f))
     promptSubtitle = "CLEAR RIFT CORE • 3X SHOCKWAVE RADIUS"
     promptBg = Color(0xF0280714); promptBorder = Color(0xFFFACC15).copy(alpha = pulseWave); promptTextColor = Color(0xFFFEF08A)
    }
    hasShutdown -> {
     promptTitle = shutdownBanner ?: ""; promptSubtitle = null
     promptBg = Color(0xEE241404); promptBorder = Color(0xFFF59E0B).copy(alpha = pulseWave); promptTextColor = Color(0xFFFEF08A)
    }
    hasIdleDrain -> {
     promptTitle = "[!] IDLE FLUX DRAIN — ENGAGE THRUSTERS"
     promptSubtitle = "DRAINING -$drainPctInt% MAX FLUX/SEC • FLUX AT $fluxPctInt%"
     promptBg = Color(0xE62A060B); promptBorder = Color(0xFFEF4444).copy(alpha = pulseWave); promptTextColor = Color(0xFFFECACA)
    }
    hasToast -> {
     promptTitle = toastMessage ?: ""; promptSubtitle = null
     promptBg = Color(0xCC080E18); promptBorder = Color(0xAA38BDF8); promptTextColor = Color(0xFFFACC15)
    }
    hasSafeLockout -> {
     promptTitle = String.format(Locale.US, "SANCTUARY LOCKED: %.1fs", player.safeZoneLockoutTimer); promptSubtitle = null
     promptBg = Color(0xD924070B); promptBorder = Color(0xFFEF4444).copy(alpha = pulseWave); promptTextColor = Color(0xFFFCA5A5)
    }
    hasSafeEviction -> {
     promptTitle = String.format(Locale.US, "SANCTUARY EVICTION TELEPORT IN %.1fs", evictionRemSec); promptSubtitle = null
     promptBg = Color(0xD9051824)
     promptBorder = if (evictionRemSec <= 5f) Color(0xFFFACC15) else Color(0xFF38BDF8)
     promptTextColor = promptBorder
    }
    else -> {
     promptTitle = "SYSTEM PROMPTS / TOASTS"; promptSubtitle = null
     promptBg = Color(0xCC080E18); promptBorder = Color(0x8838BDF8); promptTextColor = Color(0xFFFACC15)
    }
   }

   val effectiveWarnBg = if (warnRec.isFactoryDefault) promptBg else Color(warnRec.primaryColorInt).copy(alpha = warnRec.surfaceOpacity.coerceIn(0.25f, 0.98f))
   val effectiveWarnBorder = if (warnRec.isFactoryDefault) promptBorder else Color(warnRec.trimColorInt).copy(alpha = pulseWave)
   val effectiveWarnText = if (warnRec.isFactoryDefault) promptTextColor else Color(warnRec.glowColorInt)
   val combinedWarnOffset = RiftCalibrationState.toastContainerOffset + RiftCalibrationState.idleWarningBannerOffset

   Box(
    modifier = Modifier.align(Alignment.TopCenter).padding(
     top =
      when {
       promotedBannerTierIndex >= 0 && showPracticeTutorialPanel -> 200.dp
       promotedBannerTierIndex >= 0 -> 76.dp
       showPracticeTutorialPanel -> 170.dp
       fractureFluxAnchorActive -> 54.dp
       else -> 44.dp
      }
    )
     .offset { IntOffset(combinedWarnOffset.x.roundToInt(), combinedWarnOffset.y.roundToInt()) }
     .graphicsLayer { scaleX = warnScale; scaleY = warnScale }
     .then(
      if (uiUnlocked) {
       Modifier.pointerInput(Unit) {
        detectDragGestures(
         onDragEnd = { RiftCalibrationState.savePersistedLayout(context) },
         onDragCancel = { RiftCalibrationState.savePersistedLayout(context) },
        ) { change, dragAmount -> change.consume(); RiftCalibrationState.idleWarningBannerOffset += dragAmount }
       }
      } else Modifier
     )
     .wrapContentSize().clip(RoundedCornerShape(10.dp)).background(effectiveWarnBg)
     .border((1.2f * warnRec.borderWeight).dp, effectiveWarnBorder, RoundedCornerShape(10.dp))
     .wysiwygUnlockOutline(enabled = uiUnlocked, cornerRadius = 10.dp)
     .padding(horizontal = (11f * textScale).dp, vertical = (5f * textScale).dp)
     .testTag("hud_tactical_toast"),
    contentAlignment = Alignment.Center,
   ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((1.5f * textScale).dp)) {
     Text(promptTitle, color = effectiveWarnText, fontSize = (11.0f * textScale).sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
     if (promptSubtitle != null) {
      Text(promptSubtitle, color = Color(0xFFF87171), fontSize = (8.5f * textScale).sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
     }
    }
   }
  }

  if (safeZoneActive && player.inSafeZone && player.respawnTimer <= 0f && !uiUnlocked) {
   val stayRemSec = (RiftCalibrationState.safeZoneIdleLimitSec - player.safeZoneStayTimer).coerceAtLeast(0f)
   val sanctuaryBottomPadding = if (RiftCalibrationState.minimapHidden) 160.dp else 172.dp
   Box(
    modifier =
     Modifier.align(Alignment.BottomCenter)
      .padding(bottom = sanctuaryBottomPadding)
      .zIndex(8f)
      .clip(RoundedCornerShape(50))
      .background(Color(0xDC041422))
      .border(1.dp, Color(0xAA00F5D4), RoundedCornerShape(50))
      .padding(horizontal = (12f * textScale).dp, vertical = (4.5f * textScale).dp)
      .testTag("hud_sanctuary_status_banner"),
    contentAlignment = Alignment.Center,
   ) {
    Text(
     text = String.format(Locale.US, "RIFT STATION SANCTUARY // WEAPONS DISARMED • %.0fs MAX STAY", stayRemSec),
     color = Color(0xFF00F5D4),
     fontSize = (10.0f * textScale).sp,
     fontWeight = FontWeight.ExtraBold,
     fontFamily = FontFamily.Monospace,
     maxLines = 1,
     overflow = TextOverflow.Ellipsis,
    )
   }
  }

  val radarScope = rememberCoroutineScope()
  var isRadarExpanded by remember { mutableStateOf(false) }
  var radarExpandCollapseJob by remember { mutableStateOf<Job?>(null) }
  val radarExpandScale by animateFloatAsState(
   targetValue = if (isRadarExpanded) 1.75f else 1.0f,
   animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
   label = "minimap_expand_scale",
  )
  LaunchedEffect(RiftCalibrationState.minimapHidden, uiUnlocked) {
   if (RiftCalibrationState.minimapHidden && !uiUnlocked) {
    radarExpandCollapseJob?.cancel()
    isRadarExpanded = false
   }
  }
  val isRadarOnTop = isRadarExpanded || radarExpandScale > 1.02f

  Column(
   modifier = Modifier.align(Alignment.BottomCenter)
    .offset { IntOffset(RiftCalibrationState.bottomConsoleOffset.x.roundToInt(), RiftCalibrationState.bottomConsoleOffset.y.roundToInt()) }
    .then(
     if (uiUnlocked) {
      Modifier.pointerInput(Unit) {
       detectDragGestures(
        onDragEnd = { RiftCalibrationState.savePersistedLayout(context) },
        onDragCancel = { RiftCalibrationState.savePersistedLayout(context) },
       ) { change, dragAmount -> change.consume(); RiftCalibrationState.bottomConsoleOffset += dragAmount }
      }
     } else Modifier
    )
    .onSizeChanged { bottomConsoleWidthPx = it.width }
    .padding(bottom = 8.dp).testTag("hud_bottom_console"),
   horizontalAlignment = Alignment.CenterHorizontally,
  ) {
   var buffBarBoostTrigger by remember { mutableIntStateOf(0) }
   var isBuffBarEnlarged by remember { mutableStateOf(false) }
   LaunchedEffect(buffBarBoostTrigger) {
    if (buffBarBoostTrigger > 0) {
     isBuffBarEnlarged = true
     delay(1250L)
     isBuffBarEnlarged = false
    }
   }
   val buffBarTapScale by animateFloatAsState(
    targetValue = if (isBuffBarEnlarged) 1.48f else 1.0f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "buff_bar_tap_enlarge",
   )

   val buffRec = remember(visualRev) { RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_BUFF_STRIP) }
   val buffStripEffScale = (RiftCalibrationState.buffBarScale * buffRec.pixelScale * buffBarTapScale).coerceIn(0.55f, 2.2f)
   if (player.overchargeActiveTimerSec > 0f && player.respawnTimer <= 0f) {
    val ocSec = ceil(player.overchargeActiveTimerSec).toInt().coerceAtLeast(1)
    Row(
     modifier =
      Modifier.zIndex(5f)
       .padding(bottom = 4.dp)
       .clip(RoundedCornerShape(10.dp))
       .background(Color(0xEB221606))
       .border(1.2.dp, Color(0xFFFACC15), RoundedCornerShape(10.dp))
       .padding(horizontal = 10.dp, vertical = 4.dp)
       .testTag("hud_overcharge_active_badge"),
     verticalAlignment = Alignment.CenterVertically,
     horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
     Box(
      modifier =
       Modifier.size(6.dp)
        .clip(CircleShape)
        .background(Color(0xFF00F5D4)),
     )
     Text(
      text = "OVERCHARGE • ${ocSec}s",
      color = Color(0xFFFDE68A),
      fontSize = (9.6f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      maxLines = 1,
     )
    }
   }
   Box(
    modifier = Modifier.zIndex(if ((isBuffBarEnlarged || buffBarTapScale > 1.02f) && !isRadarOnTop) 18f else 4f)
     .offset { IntOffset(RiftCalibrationState.buffBarOffset.x.roundToInt(), RiftCalibrationState.buffBarOffset.y.roundToInt()) }
     .then(
      if (uiUnlocked) {
       Modifier.pointerInput(Unit) {
        detectDragGestures(
         onDragEnd = { RiftCalibrationState.savePersistedLayout(context) },
         onDragCancel = { RiftCalibrationState.savePersistedLayout(context) },
        ) { change, dragAmount -> change.consume(); RiftCalibrationState.buffBarOffset += dragAmount }
       }
      } else {
       Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { buffBarBoostTrigger++ }
      }
     )
     .graphicsLayer {
      scaleX = buffStripEffScale
      scaleY = buffStripEffScale
      transformOrigin = TransformOrigin(0.5f, 1f)
     }
     .padding(bottom = 4.dp).testTag("hud_active_powerups_dock"),
    contentAlignment = Alignment.Center,
   ) {
    ActivePowerupsDock(player, engine.buffVersion, tickRead, textScale, uiUnlocked, buffRec)
   }

   val hideMinimap = RiftCalibrationState.minimapHidden && !uiUnlocked
   val showBottomFluxBarNow = hideMinimap && (RiftCalibrationState.showBottomFluxBar || uiUnlocked)
   Row(
    modifier =
     Modifier.zIndex(3f)
      .padding(bottom = if (showBottomFluxBarNow || !hideMinimap) 4.dp else 0.dp)
      .testTag("hud_bottom_flux_bars_row"),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
   ) {
    if (showBottomFluxBarNow) {
     UnifiedBottomFluxBar(
      flux = player.flux,
      maxFlux = player.maxFlux,
      isIdleDraining = player.isIdleDraining,
      isEmpLocked = player.empTimer > 0f,
      isUnderFire = !player.inSafeZone && player.damagedRegenTimer > 0f,
      isFiring = !player.inSafeZone && player.primaryAttackRegenTimer > 0f,
      frameTick = tickRead,
      textScale = textScale,
      modifier = Modifier.testTag("hud_flux_bar_single"),
     )
    } else if (!hideMinimap) {
     // Minimap visible: circular radar displays its own plasma Flux ring; omit duplicate horizontal Flux bars.
     Box(modifier = Modifier.size(1.dp).testTag("hud_flux_bar_left"))
     Box(modifier = Modifier.size(1.dp).testTag("hud_flux_bar_right"))
    }
   }

   SymmetricBottomConsoleLayout(
    engine = engine,
    uiUnlocked = uiUnlocked,
    frameTick = tickRead,
    rootScreenSize = rootScreenSize,
    isRadarExpanded = isRadarExpanded,
    radarExpandScale = radarExpandScale,
    onToggleRadarExpand = {
     radarExpandCollapseJob?.cancel()
     if (isRadarExpanded) isRadarExpanded = false
     else {
      isRadarExpanded = true
      radarExpandCollapseJob = radarScope.launch { delay(3000L); isRadarExpanded = false }
     }
    },
    modifier =
     Modifier.zIndex(if (isRadarOnTop) 40f else 1f)
      .graphicsLayer {
       scaleX = bottomRadarConsoleScale
       scaleY = bottomRadarConsoleScale
       transformOrigin = TransformOrigin(0.5f, 1f)
      },
   )
  }

  val brakeRec = remember(visualRev) { RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_BRAKE_BTN) }
  val brakeEffScale = (RiftCalibrationState.combatArcScale.coerceIn(0.70f, 1.40f) * brakeRec.pixelScale).coerceIn(0.55f, 2.0f)
  val brakingActive = engine.autoBraking && hypot(player.vx, player.vy) > 1f
  UnifiedThreeRingCockpitButton(
   title = "BRAKE",
   sub = if (brakingActive) "ACTIVE" else "STOP",
   strokeColor = when {
    brakingActive -> Color(0xFF00F5D4)
    !brakeRec.isFactoryDefault -> Color(brakeRec.trimColorInt)
    else -> Color(0xFF38BDF8)
   },
   fillColor = when {
    brakingActive -> Color(0xFF0284C7)
    !brakeRec.isFactoryDefault -> Color(brakeRec.primaryColorInt).copy(alpha = brakeRec.surfaceOpacity.coerceIn(0.25f, 0.98f))
    else -> Color(0xCC09182C)
   },
   subColor = when {
    brakingActive -> Color(0xFFFEF08A)
    !brakeRec.isFactoryDefault -> Color(brakeRec.glowColorInt)
    else -> Color(0xFFE0F2FE)
   },
   borderWeight = brakeRec.borderWeight,
   sizeDp = 50.dp,
   isBrakeIcon = true,
   modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp, end = bottomConsoleSpreadDp)
    .offset { IntOffset(RiftCalibrationState.brakeBtnOffset.x.roundToInt(), RiftCalibrationState.brakeBtnOffset.y.roundToInt()) }
    .graphicsLayer {
     scaleX = brakeEffScale; scaleY = brakeEffScale
     transformOrigin = TransformOrigin(0.5f, 0.5f)
    }
    .then(
     if (uiUnlocked) {
      Modifier.pointerInput(Unit) {
       detectDragGestures(
        onDragEnd = { RiftCalibrationState.savePersistedLayout(context) },
        onDragCancel = { RiftCalibrationState.savePersistedLayout(context) },
       ) { change, dragAmount -> change.consume(); RiftCalibrationState.brakeBtnOffset += dragAmount }
      }
     } else Modifier
    )
    .wysiwygUnlockOutline(enabled = uiUnlocked, isCircle = true)
    .clickable(enabled = !uiUnlocked) { onEngageBrake() }
    .testTag("hud_brake_button"),
  )

  // Dedicated RIFT IGNITION "CORE PASS" directional drag-to-aim-and-release action button in the former multi-shot HUD slot
  val showIgnitionCorePassBtn =
   (engine.isRiftIgnitionRulesActive() &&
    engine.ignitionCoreCarrierEntityId == player.id &&
    player.respawnTimer <= 0f) || uiUnlocked
  if (showIgnitionCorePassBtn) {
   val multiRec = remember(visualRev) { RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_MULTI_BTN) }
   val passEffScale = (RiftCalibrationState.combatArcScale.coerceIn(0.70f, 1.40f) * multiRec.pixelScale).coerceIn(0.55f, 2.0f)
   var isAimingCorePass by remember { mutableStateOf(false) }
   var corePassAimDrag by remember { mutableStateOf(Offset.Zero) }
   val corePassPulse = 0.5f + 0.5f * sin(((System.currentTimeMillis() % 900L) / 900f) * 6.28318f)

   Box(
    modifier = Modifier.align(Alignment.BottomCenter)
     .padding(bottom = 14.dp, start = bottomConsoleSpreadDp)
     .offset { IntOffset(RiftCalibrationState.multiBtnOffset.x.roundToInt(), RiftCalibrationState.multiBtnOffset.y.roundToInt()) }
     .graphicsLayer {
      scaleX = passEffScale; scaleY = passEffScale
      transformOrigin = TransformOrigin(0.5f, 0.5f)
     }
     .minimumInteractiveComponentSize()
     .size(56.dp)
     .zIndex(24f)
     .wysiwygUnlockOutline(enabled = uiUnlocked, isCircle = true)
     .then(
      if (uiUnlocked) {
       Modifier.pointerInput(Unit) {
        detectDragGestures(
         onDragEnd = { RiftCalibrationState.savePersistedLayout(context) },
         onDragCancel = { RiftCalibrationState.savePersistedLayout(context) },
        ) { change, dragAmount -> change.consume(); RiftCalibrationState.multiBtnOffset += dragAmount }
       }
      } else {
       Modifier.pointerInput(player.id) {
        detectTapGestures(
         onTap = {
          engine.passRiftIgnitionCore(engine.localPlayer.weaponAngle)
         }
        )
       }.pointerInput(player.id) {
        detectDragGestures(
         onDragStart = {
          isAimingCorePass = true
          corePassAimDrag = Offset.Zero
         },
         onDragCancel = {
          isAimingCorePass = false
          corePassAimDrag = Offset.Zero
         },
         onDragEnd = {
          val dragDist = hypot(corePassAimDrag.x, corePassAimDrag.y)
          val aimRad =
           if (dragDist >= 10f) atan2(corePassAimDrag.y, corePassAimDrag.x)
           else engine.localPlayer.weaponAngle
          isAimingCorePass = false
          corePassAimDrag = Offset.Zero
          engine.passRiftIgnitionCore(aimRad)
         },
         onDrag = { change, dragAmount ->
          change.consume()
          corePassAimDrag += dragAmount
         },
        )
       }
      }
     )
     .testTag("hud_btn_core_pass"),
    contentAlignment = Alignment.Center,
   ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
     val cx = size.width * 0.5f
     val cy = size.height * 0.5f
     val r = size.minDimension * 0.46f
     val accent = if (isAimingCorePass) Color(0xFF00F5D4) else Color(0xFFFACC15)
     val ringAlpha = (0.72f + 0.25f * corePassPulse).coerceIn(0.6f, 1.0f)

     drawCircle(accent.copy(alpha = 0.22f * ringAlpha), r * 1.12f, Offset(cx, cy))
     drawCircle(Color(0xEB070F1E), r * 1.02f, Offset(cx, cy))
     drawCircle(accent.copy(alpha = ringAlpha), r * 0.96f, Offset(cx, cy), style = Stroke(width = 2.2.dp.toPx()))
     drawCircle(Color(0xCC0D2336), r * 0.82f, Offset(cx, cy))

     val iconCy = cy - r * 0.12f
     val coreRingR = r * 0.44f
     val spinDeg = ((System.currentTimeMillis() % 2400L) / 2400f) * 360f
     for (seg in 0 until 3) {
      drawArc(
       color = Color(0xFF00F5D4),
       startAngle = spinDeg + seg * 120f,
       sweepAngle = 74f,
       useCenter = false,
       topLeft = Offset(cx - coreRingR, iconCy - coreRingR),
       size = Size(coreRingR * 2f, coreRingR * 2f),
       style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
      )
     }
     val innerCoreR = coreRingR * 0.62f
     drawCircle(Color(0xFFFACC15), innerCoreR, Offset(cx, iconCy))
     drawCircle(Color.White, innerCoreR * 0.52f, Offset(cx, iconCy))

     val dragMag = hypot(corePassAimDrag.x, corePassAimDrag.y)
     if (isAimingCorePass && dragMag >= 6f) {
      val aimAng = atan2(corePassAimDrag.y, corePassAimDrag.x)
      val tipLen = dragMag.coerceIn(22f, 54f)
      val tipX = cx + cos(aimAng) * tipLen
      val tipY = cy + sin(aimAng) * tipLen
      drawLine(Color(0xFF00F5D4), Offset(cx, cy), Offset(tipX, tipY), 2.8.dp.toPx(), StrokeCap.Round)
      drawCircle(Color.White, 4.dp.toPx(), Offset(tipX, tipY))
     }
    }
    Box(
     modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-2).dp).clip(RoundedCornerShape(5.dp))
      .background(Color(0xF0040A16))
      .border(1.dp, if (isAimingCorePass) Color(0xFF00F5D4) else Color(0xFFFACC15), RoundedCornerShape(5.dp))
      .padding(horizontal = 4.dp, vertical = 1.dp),
     contentAlignment = Alignment.Center,
    ) {
     Text(
      text = if (isAimingCorePass) "RELEASE" else "CORE PASS",
      color = if (isAimingCorePass) Color(0xFF00F5D4) else Color(0xFFFEF08A),
      fontSize = 6.2.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = CompactCircleTextStyle,
      maxLines = 1,
     )
    }
   }
  }

  // Off-Screen Edge Directional Chevrons + Distance Readouts for Allies & Active Mode Objectives
  if (
   engine.hasJoinedMatch &&
    !engine.isEphemeralPracticeRift &&
    !uiUnlocked &&
    rootScreenSize.width > 120 &&
    rootScreenSize.height > 120
  ) {
   OffScreenTacticalChevronsOverlay(
    engine = engine,
    screenWidthPx = rootScreenSize.width.toFloat(),
    screenHeightPx = rootScreenSize.height.toFloat(),
    textScale = textScale,
    frameTick = tickRead,
   )
  }

  if (showQuickShipBar && canQuickChangeShip && !engine.isEphemeralPracticeRift && !uiUnlocked) {
   QuickShipTopBar(
    activeShipId = player.shipId.coerceIn(1, 10),
    activeTrimStyle = RiftSpriteBaker.activeHullTrimStyle,
    visualRev = visualRev,
    textScale = textScale,
    onSelectShip = { hullId ->
     if (engine.switchLocalPlayerShip(hullId, forceFromHangar = true)) {
      engine.localPlayer.flux = engine.localPlayer.maxFlux
      showQuickShipBar = false
     }
    },
    onClose = { showQuickShipBar = false },
    modifier =
     Modifier.align(Alignment.TopCenter)
      .padding(top = 42.dp, start = 12.dp, end = 12.dp)
      .zIndex(21f),
   )
  }

  if (showRiftLeaderboardModal && !uiUnlocked) {
   RiftLeaderboardModal(
    engine = engine,
    player = player,
    frameTick = tickRead,
    textScale = textScale,
    onDismiss = { showRiftLeaderboardModal = false },
   )
  }
 }
}

@Composable
private fun OffScreenTacticalChevronsOverlay(
 engine: RiftGameEngine,
 screenWidthPx: Float,
 screenHeightPx: Float,
 textScale: Float,
 frameTick: Int,
) {
 if (frameTick == Int.MIN_VALUE) return
 val density = LocalDensity.current
 val camTarget = engine.localPlayer
 val camX = if (camTarget.respawnTimer > 0f) camTarget.deathX else camTarget.x
 val camY = if (camTarget.respawnTimer > 0f) camTarget.deathY else camTarget.y
 val worldScale = engine.effectiveCameraScale().coerceAtLeast(0.15f)
 val targets = engine.collectTacticalWaypointsForLocal()
 if (targets.isEmpty()) return

 val cx = screenWidthPx * 0.5f
 val cy = screenHeightPx * 0.5f
 val edgePadPx = with(density) { 36.dp.toPx() }
 val minSafeXPx = with(density) { 66.dp.toPx() }
 val maxSafeXPx = (screenWidthPx - with(density) { 66.dp.toPx() }).coerceAtLeast(minSafeXPx + 1f)
 val minSafeYPx = with(density) { 62.dp.toPx() }
 val maxSafeYPx = (screenHeightPx - with(density) { 98.dp.toPx() }).coerceAtLeast(minSafeYPx + 1f)

 val leftStickZoneX = with(density) { 205.dp.toPx() }
 val leftStickZoneY = screenHeightPx - with(density) { 215.dp.toPx() }
 val rightArcZoneX = screenWidthPx - with(density) { 225.dp.toPx() }
 val rightArcZoneY = screenHeightPx - with(density) { 250.dp.toPx() }
 val bottomConsoleHalfW = with(density) { 305.dp.toPx() }
 val bottomConsoleZoneY = screenHeightPx - with(density) { 154.dp.toPx() }
 val topLeftMinimapX = with(density) { 165.dp.toPx() }
 val topLeftMinimapY = with(density) { 165.dp.toPx() }
 val topRightFeedX = screenWidthPx - with(density) { 225.dp.toPx() }
 val topRightFeedY = with(density) { 145.dp.toPx() }

 data class ProjectedChevron(
  val target: OffScreenTacticalTarget,
  val anchorX: Float,
  val anchorY: Float,
  val angleRad: Float,
 )

 val offScreenItems =
  targets
   .mapNotNull { t ->
    val sx = (t.worldX - camX) * worldScale + cx
    val sy = (t.worldY - camY) * worldScale + cy
    val isOffScreen =
     sx < edgePadPx ||
      sx > screenWidthPx - edgePadPx ||
      sy < edgePadPx ||
      sy > screenHeightPx - edgePadPx
    if (!isOffScreen) {
     null
    } else {
     val dx = t.worldX - camX
     val dy = t.worldY - camY
     val ang = kotlin.math.atan2(dy, dx)
     val cosA = kotlin.math.cos(ang)
     val sinA = kotlin.math.sin(ang)
     val halfSpanX = ((maxSafeXPx - minSafeXPx) * 0.5f).coerceAtLeast(40f)
     val halfSpanY = ((maxSafeYPx - minSafeYPx) * 0.5f).coerceAtLeast(40f)
     val txRay = if (kotlin.math.abs(cosA) > 0.001f) halfSpanX / kotlin.math.abs(cosA) else Float.MAX_VALUE
     val tyRay = if (kotlin.math.abs(sinA) > 0.001f) halfSpanY / kotlin.math.abs(sinA) else Float.MAX_VALUE
     val rayLen = kotlin.math.min(txRay, tyRay)
     val midSafeY = (minSafeYPx + maxSafeYPx) * 0.5f
     var px = (cx + cosA * rayLen).coerceIn(minSafeXPx, maxSafeXPx)
     var py = (midSafeY + sinA * rayLen).coerceIn(minSafeYPx, maxSafeYPx)

     // Clamp clear of Left Thumbstick, Right Action Buttons, Bottom Console, Minimap & Kill Feed
     if (px < leftStickZoneX && py > leftStickZoneY) {
      if (abs(cosA) > abs(sinA)) py = leftStickZoneY else px = leftStickZoneX
     }
     if (px > rightArcZoneX && py > rightArcZoneY) {
      if (abs(cosA) > abs(sinA)) py = rightArcZoneY else px = rightArcZoneX
     }
     if (px in (cx - bottomConsoleHalfW)..(cx + bottomConsoleHalfW) && py > bottomConsoleZoneY) {
      py = bottomConsoleZoneY
     }
     if (px < topLeftMinimapX && py < topLeftMinimapY) {
      if (abs(cosA) > abs(sinA)) py = topLeftMinimapY else px = topLeftMinimapX
     }
     if (px > topRightFeedX && py < topRightFeedY) {
      if (abs(cosA) > abs(sinA)) py = topRightFeedY else px = topRightFeedX
     }
     px = px.coerceIn(minSafeXPx, maxSafeXPx)
     py = py.coerceIn(minSafeYPx, maxSafeYPx)

     ProjectedChevron(target = t, anchorX = px, anchorY = py, angleRad = ang)
    }
   }
   .sortedWith(
    compareByDescending<ProjectedChevron> { it.target.kind != OffScreenTargetKind.ALLY_SHIP }
     .thenByDescending { it.target.isUrgent }
     .thenBy { it.target.distanceMeters }
   )
   .take(6)

 if (offScreenItems.isEmpty()) return

 Box(modifier = Modifier.fillMaxSize().zIndex(6f).testTag("hud_offscreen_chevrons_layer")) {
  val pillHalfW = with(density) { (46f * textScale).dp.toPx() }
  val pillHalfH = with(density) { (12f * textScale).dp.toPx() }
  offScreenItems.forEach { item ->
   val accent = Color(item.target.colorHex)
   val deg = (item.angleRad * 180f / PI.toFloat())
   Row(
    modifier =
     Modifier.offset {
       IntOffset(
        (item.anchorX - pillHalfW).roundToInt(),
        (item.anchorY - pillHalfH).roundToInt(),
       )
      }
      .clip(RoundedCornerShape(7.dp))
      .background(Color(0xDD060D1A))
      .border(1.1.dp, accent, RoundedCornerShape(7.dp))
      .padding(horizontal = (5.5f * textScale).dp, vertical = (2.2f * textScale).dp)
      .testTag("hud_offscreen_chevron_${item.target.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy((3.5f * textScale).dp),
   ) {
    Canvas(modifier = Modifier.size((10f * textScale).dp)) {
     val c = Offset(size.width * 0.5f, size.height * 0.5f)
     val r = size.minDimension * 0.44f
     rotate(degrees = deg, pivot = c) {
      val path =
       Path().apply {
        moveTo(c.x + r, c.y)
        lineTo(c.x - r * 0.72f, c.y - r * 0.78f)
        lineTo(c.x - r * 0.30f, c.y)
        lineTo(c.x - r * 0.72f, c.y + r * 0.78f)
        close()
       }
      drawPath(path, color = accent)
     }
    }
    Text(
     text = "${item.target.label} • ${item.target.distanceMeters}m",
     color = accent,
     fontSize = (7.2f * textScale).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     maxLines = 1,
    )
   }
  }
 }
}

@Composable
private fun RiftControlTugOfWarHudBar(
 engine: RiftGameEngine,
 localPlayerFreq: Int = 0,
 textScale: Float,
 onClick: () -> Unit,
 modifier: Modifier = Modifier,
 topBarRec: VisualElementRecipe = RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_TOP_BAR),
 frameTick: Int = 0,
) {
 if (frameTick == Int.MIN_VALUE) return
 val totalSec = engine.riftControlMatchTimerSec.toInt().coerceAtLeast(0)
 val timerFormatted = String.format(Locale.US, "%d:%02d", totalSec / 60, totalSec % 60)
 val localIsEast = localPlayerFreq == 1
 val yourRawScore = if (localIsEast) engine.riftControlEastScore else engine.riftControlWestScore
 val enemyRawScore = if (localIsEast) engine.riftControlWestScore else engine.riftControlEastScore
 val yourScore = yourRawScore.toInt().coerceIn(0, 1000)
 val enemyScore = enemyRawScore.toInt().coerceIn(0, 1000)
 val barBg = if (topBarRec.isFactoryDefault) Color(0xEA050D1A) else Color(topBarRec.primaryColorInt).copy(alpha = topBarRec.surfaceOpacity.coerceIn(0.25f, 0.98f))
 val barBorder = if (topBarRec.isFactoryDefault) Color(0xFF38BDF8) else Color(topBarRec.trimColorInt)

 Row(
  modifier = modifier.clip(RoundedCornerShape(10.dp)).background(barBg)
   .border((1.1f * topBarRec.borderWeight).dp, barBorder, RoundedCornerShape(10.dp)).clickable { onClick() }
   .padding(horizontal = (10f * textScale).dp, vertical = (5f * textScale).dp)
   .testTag("hud_rift_control_tug_bar"),
  verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((9f * textScale).dp),
 ) {
  RiftTugGaugeWing("α ALPHA", "YOUR TEAM $yourScore", (yourRawScore / 1000f).coerceIn(0f, 1f), Color(0xFF38BDF8), engine.riftAlphaControlSec, engine.riftAlphaLockedBy, engine.riftAlphaWestCount, engine.riftAlphaEastCount, localIsEast, false, textScale, frameTick)
  Column(
   modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF0A192F))
    .border(0.8.dp, Color(0x6638BDF8), RoundedCornerShape(6.dp))
    .padding(horizontal = (7f * textScale).dp, vertical = (2.5f * textScale).dp),
   horizontalAlignment = Alignment.CenterHorizontally,
  ) {
   Text("${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket}", color = Color(0xFF00F5D4), fontSize = (8.6f * textScale).sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, style = WingTelemetryTextStyle, maxLines = 1)
   Text(timerFormatted, color = if (totalSec <= 30) Color(0xFFFACC15) else Color.White, fontSize = (10.2f * textScale).sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, style = WingTelemetryTextStyle, maxLines = 1)
  }
  RiftTugGaugeWing("Ω OMEGA", "$enemyScore ENEMY TEAM", (enemyRawScore / 1000f).coerceIn(0f, 1f), Color(0xFFFB7185), engine.riftOmegaControlSec, engine.riftOmegaLockedBy, engine.riftOmegaWestCount, engine.riftOmegaEastCount, localIsEast, true, textScale, frameTick)
 }
}

@Composable
private fun RiftTugGaugeWing(
 riftTitle: String,
 teamScoreLabel: String,
 teamScoreFraction: Float,
 teamScoreColor: Color,
 controlSec: Float,
 lockedBy: Int,
 westCount: Int,
 eastCount: Int,
 localIsEast: Boolean,
 alignEnd: Boolean,
 textScale: Float,
 frameTick: Int = 0,
) {
 if (frameTick == Int.MIN_VALUE) return
 val localFreq = if (localIsEast) 1 else 0
 val enemyFreq = 1 - localFreq
 // Relative control: negative = Your Team progress, positive = Enemy Team progress
 val relativeControlSec = if (localIsEast) -controlSec else controlSec
 val isContested = lockedBy == -1 && westCount > 0 && westCount == eastCount
 val statusText = when {
  lockedBy == localFreq -> "YOUR LOCK"
  lockedBy == enemyFreq -> "ENEMY LOCK"
  isContested -> "CONTESTED"
  abs(relativeControlSec) >= 0.5f -> "${((abs(relativeControlSec) / 15f) * 100f).roundToInt().coerceIn(1, 100)}%"
  else -> "OPEN"
 }
 val statusColor = when {
  lockedBy == localFreq -> Color(0xFF00F5D4)
  lockedBy == enemyFreq -> Color(0xFFFB7185)
  isContested -> Color(0xFFFACC15)
  relativeControlSec < -0.5f -> Color(0xFF38BDF8)
  relativeControlSec > 0.5f -> Color(0xFFFB7185)
  else -> Color(0xFF94A3B8)
 }

 Column(
  modifier = Modifier.width((154f * textScale).dp),
  horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
  verticalArrangement = Arrangement.spacedBy(2.5.dp),
 ) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
   if (alignEnd) {
    Text(teamScoreLabel, color = teamScoreColor, fontSize = (9.6f * textScale).sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, style = WingTelemetryTextStyle, maxLines = 1)
    Text("$riftTitle • $statusText", color = statusColor, fontSize = (8.6f * textScale).sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, style = WingTelemetryTextStyle, maxLines = 1)
   } else {
    Text("$riftTitle • $statusText", color = statusColor, fontSize = (8.6f * textScale).sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, style = WingTelemetryTextStyle, maxLines = 1)
    Text(teamScoreLabel, color = teamScoreColor, fontSize = (9.6f * textScale).sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, style = WingTelemetryTextStyle, maxLines = 1)
   }
  }

  Canvas(modifier = Modifier.fillMaxWidth().height((8.5f * textScale).dp).clip(RoundedCornerShape(4.dp))) {
   val w = size.width; val h = size.height; val gaugeH = h * 0.68f; val midX = w * 0.5f
   drawRoundRect(Color(0xFF0F1E36), Offset.Zero, Size(w, gaugeH), CornerRadius(3.dp.toPx(), 3.dp.toPx()))
   val norm = when (lockedBy) { localFreq -> -1f; enemyFreq -> 1f; else -> (relativeControlSec / 15f).coerceIn(-1f, 1f) }
   if (norm < -0.01f) {
    val fillW = abs(norm) * midX
    drawRoundRect(if (lockedBy == localFreq) Color(0xFF00F5D4) else Color(0xFF38BDF8), Offset(midX - fillW, 0f), Size(fillW, gaugeH), CornerRadius(2.dp.toPx(), 2.dp.toPx()))
   } else if (norm > 0.01f) {
    val fillW = norm * midX
    drawRoundRect(if (lockedBy == enemyFreq) Color(0xFFF43F5E) else Color(0xFFEF4444), Offset(midX, 0f), Size(fillW, gaugeH), CornerRadius(2.dp.toPx(), 2.dp.toPx()))
   }
   if (isContested) drawCircle(Color(0xFFFACC15), gaugeH * 0.52f, Offset(midX, gaugeH * 0.5f))
   else drawLine(Color(0xCCE2E8F0), Offset(midX, 0f), Offset(midX, gaugeH), 1.2.dp.toPx())
   val scoreTrackY = h - 1.8.dp.toPx()
   drawRect(Color(0x441E293B), Offset(0f, scoreTrackY), Size(w, 1.8.dp.toPx()))
   val scoreW = w * teamScoreFraction
   drawRect(teamScoreColor, Offset(if (alignEnd) w - scoreW else 0f, scoreTrackY), Size(scoreW, 1.8.dp.toPx()))
  }
 }
}

private class ScreenEdgeGlowBrushSet(
 val top: Brush,
 val bottom: Brush,
 val left: Brush,
 val right: Brush,
)

@Composable
private fun ScreenEdgeFluxGlowOverlay(
 player: ShipEntity,
 rootScreenSize: IntSize,
 frameTick: Int,
) {
 val screenW = rootScreenSize.width.coerceAtLeast(1).toFloat()
 val screenH = rootScreenSize.height.coerceAtLeast(1).toFloat()
 val edgeDepthPx = remember(screenW, screenH) {
  (min(screenW, screenH) * 0.085f).coerceIn(28f, 92f)
 }
 val greenBrushes = remember(screenW, screenH, edgeDepthPx) {
  val col = Color(0xFF10B981)
  ScreenEdgeGlowBrushSet(
   top = Brush.verticalGradient(listOf(col.copy(alpha = 0.42f), Color.Transparent), startY = 0f, endY = edgeDepthPx),
   bottom = Brush.verticalGradient(listOf(Color.Transparent, col.copy(alpha = 0.42f)), startY = screenH - edgeDepthPx, endY = screenH),
   left = Brush.horizontalGradient(listOf(col.copy(alpha = 0.36f), Color.Transparent), startX = 0f, endX = edgeDepthPx),
   right = Brush.horizontalGradient(listOf(Color.Transparent, col.copy(alpha = 0.36f)), startX = screenW - edgeDepthPx, endX = screenW),
  )
 }
 val amberBrushes = remember(screenW, screenH, edgeDepthPx) {
  val col = Color(0xFFF59E0B)
  ScreenEdgeGlowBrushSet(
   top = Brush.verticalGradient(listOf(col.copy(alpha = 0.48f), Color.Transparent), startY = 0f, endY = edgeDepthPx),
   bottom = Brush.verticalGradient(listOf(Color.Transparent, col.copy(alpha = 0.48f)), startY = screenH - edgeDepthPx, endY = screenH),
   left = Brush.horizontalGradient(listOf(col.copy(alpha = 0.42f), Color.Transparent), startX = 0f, endX = edgeDepthPx),
   right = Brush.horizontalGradient(listOf(Color.Transparent, col.copy(alpha = 0.42f)), startX = screenW - edgeDepthPx, endX = screenW),
  )
 }
 val redBrushes = remember(screenW, screenH, edgeDepthPx) {
  val col = Color(0xFFEF4444)
  ScreenEdgeGlowBrushSet(
   top = Brush.verticalGradient(listOf(col.copy(alpha = 0.62f), Color.Transparent), startY = 0f, endY = edgeDepthPx),
   bottom = Brush.verticalGradient(listOf(Color.Transparent, col.copy(alpha = 0.62f)), startY = screenH - edgeDepthPx, endY = screenH),
   left = Brush.horizontalGradient(listOf(col.copy(alpha = 0.56f), Color.Transparent), startX = 0f, endX = edgeDepthPx),
   right = Brush.horizontalGradient(listOf(Color.Transparent, col.copy(alpha = 0.56f)), startX = screenW - edgeDepthPx, endX = screenW),
  )
 }

 Canvas(
  modifier = Modifier.fillMaxSize().zIndex(1f).testTag("hud_screen_edge_flux_glow")
 ) {
  if (frameTick == Int.MIN_VALUE || player.respawnTimer > 0f) return@Canvas
  val w = size.width
  val h = size.height
  val d = edgeDepthPx.coerceAtMost(min(w, h) * 0.25f)
  val fluxPct = (player.flux / player.maxFlux.coerceAtLeast(1f)).coerceIn(0f, 1f)
  val critPulse =
   if (player.isIdleDraining || fluxPct < 0.22f) {
    0.58f + 0.42f * (0.5f + 0.5f * sin(((System.currentTimeMillis() % 480L) / 480f) * 6.283185f))
   } else 1.0f
  val baseIntensity = (0.55f + (1f - fluxPct) * 0.45f) * critPulse

  val greenWeight: Float
  val amberWeight: Float
  val redWeight: Float
  if (player.isIdleDraining) {
   greenWeight = 0f; amberWeight = 0f; redWeight = 1f
  } else if (fluxPct >= 0.50f) {
   val t = ((fluxPct - 0.50f) / 0.50f).coerceIn(0f, 1f)
   greenWeight = t; amberWeight = 1f - t; redWeight = 0f
  } else {
   val t = (fluxPct / 0.50f).coerceIn(0f, 1f)
   greenWeight = 0f; amberWeight = t; redWeight = 1f - t
  }

  fun drawEdges(set: ScreenEdgeGlowBrushSet, alpha: Float) {
   if (alpha <= 0.01f) return
   val clamped = alpha.coerceIn(0f, 1f)
   drawRect(brush = set.top, topLeft = Offset.Zero, size = Size(w, d), alpha = clamped)
   drawRect(brush = set.bottom, topLeft = Offset(0f, h - d), size = Size(w, d), alpha = clamped)
   drawRect(brush = set.left, topLeft = Offset.Zero, size = Size(d, h), alpha = clamped)
   drawRect(brush = set.right, topLeft = Offset(w - d, 0f), size = Size(d, h), alpha = clamped)
  }

  drawEdges(greenBrushes, greenWeight * baseIntensity)
  drawEdges(amberBrushes, amberWeight * baseIntensity)
  drawEdges(redBrushes, redWeight * baseIntensity)
 }
}

@Composable
private fun RoundEndSummaryToast(
 title: String,
 subtitle: String,
 remainingSec: Float,
 nextRoundCountdownSec: Float,
 nextRoundNumber: Int,
 textScale: Float,
 modifier: Modifier = Modifier,
) {
 val drainFrac = (remainingSec / 6.0f).coerceIn(0f, 1f)
 val isVictory = title.contains("VICTORY", ignoreCase = true) || title.contains("WINS", ignoreCase = true)
 val borderAccent = if (isVictory) Color(0xFFFFD700) else Color(0xFF38BDF8)
 val headlineSizeSp = (24.0f * textScale).coerceIn(22.0f, 28.0f).sp
 val scoreSizeSp = (16.5f * textScale).coerceIn(15.0f, 18.0f).sp
 val countdownSizeSp = (21.5f * textScale).coerceIn(20.0f, 24.0f).sp

 Column(
  modifier =
   modifier
    .fillMaxWidth(0.64f)
    .fillMaxHeight(0.46f)
    .clip(RoundedCornerShape(18.dp))
    .background(Brush.verticalGradient(listOf(Color(0xEB040C1A), Color(0xF2091B32), Color(0xEB040C1A))))
    .border(2.dp, borderAccent.copy(alpha = 0.92f), RoundedCornerShape(18.dp))
    .padding(horizontal = 24.dp, vertical = 16.dp)
    .testTag("hud_round_end_toast"),
  horizontalAlignment = Alignment.CenterHorizontally,
  verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
 ) {
  Text(
   text = "ROUND COMPLETE",
   color = Color(0xFF94A3B8),
   fontSize = (10.5f * textScale).coerceIn(9.5f, 12.5f).sp,
   fontWeight = FontWeight.Black,
   fontFamily = FontFamily.Monospace,
   letterSpacing = 2.sp,
   style = WingTelemetryTextStyle,
   maxLines = 1,
  )
  Text(
   text = title,
   color = Color(0xFFFFD700),
   fontSize = headlineSizeSp,
   fontWeight = FontWeight.Black,
   fontFamily = FontFamily.Monospace,
   style = WingTelemetryTextStyle,
   textAlign = TextAlign.Center,
   maxLines = 2,
   overflow = TextOverflow.Ellipsis,
  )
  if (subtitle.isNotBlank()) {
   Text(
    text = subtitle,
    color = Color(0xFFE0F2FE),
    fontSize = scoreSizeSp,
    fontWeight = FontWeight.ExtraBold,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    textAlign = TextAlign.Center,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis,
   )
  }
  if (nextRoundCountdownSec > 0.05f && nextRoundNumber > 0) {
   Text(
    text = String.format(Locale.US, "PREPARE FOR ROUND %d IN %.1fs", nextRoundNumber, nextRoundCountdownSec),
    color = Color(0xFF00F5D4),
    fontSize = countdownSizeSp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    textAlign = TextAlign.Center,
    maxLines = 1,
   )
  }
  Box(
   modifier =
    Modifier.padding(top = 4.dp)
     .fillMaxWidth(0.76f)
     .height(6.dp)
     .clip(RoundedCornerShape(3.dp))
     .background(Color(0xFF0F1E36)),
  ) {
   Box(
    modifier =
     Modifier.fillMaxWidth(drainFrac)
      .height(6.dp)
      .background(borderAccent, RoundedCornerShape(3.dp)),
   )
  }
 }
}

@Composable
private fun MatchEndSummaryOverlay(
 modeTitle: String,
 winnerTitle: String,
 scoreSummary: String,
 localWon: Boolean,
 personalStats: String,
 kills: Int,
 deaths: Int,
 shipName: String,
 liveResonance: Int,
 remainingSec: Float,
 textScale: Float,
 onContinue: () -> Unit,
 onOpenHub: () -> Unit,
 modifier: Modifier = Modifier,
) {
 val accentColor = if (localWon) Color(0xFFFFD700) else Color(0xFF38BDF8)
 val headerTitle = if (localWon) "VICTORY" else "MATCH CONCLUDED"
 val drainFrac = (remainingSec / 8.0f).coerceIn(0f, 1f)

 Column(
  modifier =
   modifier
    .fillMaxWidth(0.68f)
    .fillMaxHeight(0.62f)
    .clip(RoundedCornerShape(20.dp))
    .background(Brush.verticalGradient(listOf(Color(0xF2040B18), Color(0xF60A1C34), Color(0xF2040B18))))
    .border(2.dp, accentColor.copy(alpha = 0.94f), RoundedCornerShape(20.dp))
    .padding(horizontal = 24.dp, vertical = 16.dp)
    .testTag("hud_match_end_overlay"),
  horizontalAlignment = Alignment.CenterHorizontally,
  verticalArrangement = Arrangement.SpaceBetween,
 ) {
  Column(
   horizontalAlignment = Alignment.CenterHorizontally,
   verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
   Text(
    text = modeTitle.ifBlank { "RIFT MATCH" },
    color = Color(0xFF94A3B8),
    fontSize = (10.5f * textScale).coerceIn(9.5f, 12.5f).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    letterSpacing = 2.sp,
    style = WingTelemetryTextStyle,
    maxLines = 1,
   )
   Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
   ) {
    ResonanceCrestIcon(sizeDp = 24.dp)
    Text(
     text = headerTitle,
     color = accentColor,
     fontSize = (26.0f * textScale).coerceIn(22.0f, 30.0f).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     letterSpacing = 1.6.sp,
     style = WingTelemetryTextStyle,
     maxLines = 1,
    )
    ResonanceCrestIcon(sizeDp = 24.dp)
   }
   Text(
    text = winnerTitle.ifBlank { "MATCH COMPLETE" },
    color = Color.White,
    fontSize = (16.0f * textScale).coerceIn(14.0f, 19.0f).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    textAlign = TextAlign.Center,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
   )
   if (scoreSummary.isNotBlank()) {
    Text(
     text = scoreSummary,
     color = Color(0xFFE0F2FE),
     fontSize = (13.0f * textScale).coerceIn(11.5f, 15.5f).sp,
     fontWeight = FontWeight.Bold,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     textAlign = TextAlign.Center,
     maxLines = 2,
     overflow = TextOverflow.Ellipsis,
    )
   }
  }

  Column(
   modifier =
    Modifier.fillMaxWidth()
     .clip(RoundedCornerShape(12.dp))
     .background(Color(0x99061122))
     .border(1.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
     .padding(horizontal = 14.dp, vertical = 10.dp),
   horizontalAlignment = Alignment.CenterHorizontally,
   verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
   Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically,
   ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
     Text(
      text = "K / D",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
     )
     Text(
      text = "$kills / $deaths",
      color = Color(0xFFFFD700),
      fontSize = (14.5f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
     )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
     Text(
      text = "SHIP FLOWN",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
     )
     Text(
      text = shipName.ifBlank { "PULSAR" },
      color = Color(0xFF00F5D4),
      fontSize = (14.0f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
     )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
     Text(
      text = "RESONANCE",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
     )
     Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
     ) {
      ResonanceCrestIcon(sizeDp = 13.dp)
      Text(
       text = "$liveResonance",
       color = Color(0xFFFFD700),
       fontSize = (14.5f * textScale).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
      )
     }
    }
   }
   if (personalStats.isNotBlank()) {
    Text(
     text = personalStats,
     color = Color(0xFFCBD5E1),
     fontSize = (10.0f * textScale).sp,
     fontWeight = FontWeight.Bold,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     textAlign = TextAlign.Center,
     maxLines = 1,
     overflow = TextOverflow.Ellipsis,
    )
   }
  }

  Column(
   modifier = Modifier.fillMaxWidth(),
   horizontalAlignment = Alignment.CenterHorizontally,
   verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
   Box(
    modifier =
     Modifier.fillMaxWidth(0.72f)
      .height(4.dp)
      .clip(RoundedCornerShape(2.dp))
      .background(Color(0xFF0F1E36)),
   ) {
    Box(
     modifier =
      Modifier.fillMaxWidth(drainFrac)
       .height(4.dp)
       .background(accentColor, RoundedCornerShape(2.dp)),
    )
   }
   Row(
    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
   ) {
    Box(
     modifier =
      Modifier.minimumInteractiveComponentSize()
       .heightIn(min = 48.dp)
       .widthIn(min = 136.dp)
       .clip(RoundedCornerShape(12.dp))
       .background(Color(0xEE0B243B))
       .border(1.4.dp, Color(0xFF00F5D4), RoundedCornerShape(12.dp))
       .clickable { onContinue() }
       .padding(horizontal = 20.dp, vertical = 10.dp)
       .testTag("hud_match_end_continue_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Text(
      text = "CONTINUE",
      color = Color(0xFF00F5D4),
      fontSize = (12.5f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      letterSpacing = 1.sp,
      style = WingTelemetryTextStyle,
      maxLines = 1,
     )
    }
    Box(
     modifier =
      Modifier.minimumInteractiveComponentSize()
       .heightIn(min = 48.dp)
       .widthIn(min = 136.dp)
       .clip(RoundedCornerShape(12.dp))
       .background(Color(0xEE0A192F))
       .border(1.4.dp, accentColor, RoundedCornerShape(12.dp))
       .clickable { onOpenHub() }
       .padding(horizontal = 20.dp, vertical = 10.dp)
       .testTag("hud_match_end_hub_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Text(
      text = "RIFT HUB",
      color = accentColor,
      fontSize = (12.5f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      letterSpacing = 1.sp,
      style = WingTelemetryTextStyle,
      maxLines = 1,
     )
    }
   }
  }
 }
}

private val QUICK_SHIP_HULL_IDS = listOf(1, 4, 5, 6, 7, 8, 9, 10)

internal data class CornerRadarLayoutSpec(
 val outerR: Float,
 val cx: Float,
 val cy: Float,
 val fluxR: Float,
 val playfieldR: Float,
 val arenaCx: Float,
 val arenaCy: Float,
 val arenaProjR: Float,
 val maxBlipR: Float,
)

internal fun computeCornerRadarLayout(
 widthPx: Float,
 heightPx: Float,
 density: Float,
): CornerRadarLayoutSpec {
 val safeDensity = density.coerceAtLeast(0.5f)
 val sin15 = 0.25881904f
 val sqrt2 = 1.41421356f
 val outerR = ((min(widthPx, heightPx) - 2f * safeDensity) / (1f + sin15)).coerceAtLeast(24f)
 val cx = outerR * sin15
 val cy = outerR * sin15
 val fluxR = (outerR - 3.6f * safeDensity).coerceAtLeast(18f)
 val playfieldR = (fluxR - 3.6f * safeDensity).coerceAtLeast(14f)
 val edgePad = 3.0f * safeDensity
 val innerLimitR = (playfieldR - 2.6f * safeDensity).coerceAtLeast(16f)
 val arenaProjR = ((innerLimitR + sqrt2 * (cx - edgePad)) / (1f + sqrt2)).coerceAtLeast(14f)
 val arenaCx = edgePad + arenaProjR
 val arenaCy = edgePad + arenaProjR
 val maxBlipR = (arenaProjR - 2.2f * safeDensity).coerceAtLeast(8f)
 return CornerRadarLayoutSpec(
  outerR = outerR,
  cx = cx,
  cy = cy,
  fluxR = fluxR,
  playfieldR = playfieldR,
  arenaCx = arenaCx,
  arenaCy = arenaCy,
  arenaProjR = arenaProjR,
  maxBlipR = maxBlipR,
 )
}

private fun projectToCornerRadar(
 wx: Float,
 wy: Float,
 arenaCenterX: Float,
 arenaCenterY: Float,
 arenaCx: Float,
 arenaCy: Float,
 radarScale: Float,
 maxBlipR: Float,
): Offset {
 val rx = arenaCx + (wx - arenaCenterX) * radarScale
 val ry = arenaCy + (wy - arenaCenterY) * radarScale
 val dx = rx - arenaCx
 val dy = ry - arenaCy
 val dist = hypot(dx, dy)
 return if (dist <= maxBlipR || dist < 0.001f) {
  Offset(rx, ry)
 } else {
  Offset(arenaCx + dx * (maxBlipR / dist), arenaCy + dy * (maxBlipR / dist))
 }
}

private class CornerRadarRenderCache {
 var lastW: Float = -1f
 var lastH: Float = -1f
 var lastDensity: Float = -1f
 var layout: CornerRadarLayoutSpec = computeCornerRadarLayout(132f, 132f, 1f)
 var sectorRect: Rect = Rect.Zero
 var fluxRect: Rect = Rect.Zero
 var playfieldRect: Rect = Rect.Zero
 val sectorBackdropPath: Path = Path()
 val sectorClipPath: Path = Path()
 val shipTriPath: Path = Path()
 var ringStroke: Stroke = Stroke(width = 1f)
 var arenaStroke: Stroke = Stroke(width = 1.05f)
 var safeZoneStroke: Stroke = Stroke(width = 1.05f)
 var anomStroke: Stroke = Stroke(width = 0.9f)
 var objStroke: Stroke = Stroke(width = 1.25f)
 var capacitorStroke: Stroke = Stroke(width = 1.35f)
 var coreStroke: Stroke = Stroke(width = 0.95f)
 var haloStroke: Stroke = Stroke(width = 1.4f)
 var pingStroke: Stroke = Stroke(width = 1.1f)
 var humanStroke: Stroke = Stroke(width = 0.95f)
 var fluxBgStroke: Stroke = Stroke(width = 3f, cap = StrokeCap.Round)
 var fluxFgStroke: Stroke = Stroke(width = 2.6f, cap = StrokeCap.Round)
 var bezelStroke: Stroke = Stroke(width = 1.3f)

 fun syncIfNeeded(w: Float, h: Float, density: Float) {
  if (w == lastW && h == lastH && density == lastDensity) return
  lastW = w
  lastH = h
  lastDensity = density
  val spec = computeCornerRadarLayout(w, h, density)
  layout = spec
  val cos15 = 0.9659258f
  sectorRect = Rect(spec.cx - spec.outerR, spec.cy - spec.outerR, spec.cx + spec.outerR, spec.cy + spec.outerR)
  fluxRect = Rect(spec.cx - spec.fluxR, spec.cy - spec.fluxR, spec.cx + spec.fluxR, spec.cy + spec.fluxR)
  playfieldRect = Rect(spec.cx - spec.playfieldR, spec.cy - spec.playfieldR, spec.cx + spec.playfieldR, spec.cy + spec.playfieldR)

  sectorBackdropPath.reset()
  sectorBackdropPath.moveTo(0f, 0f)
  sectorBackdropPath.lineTo(spec.cx + spec.outerR * cos15, 0f)
  sectorBackdropPath.arcTo(sectorRect, -15f, 120f, false)
  sectorBackdropPath.lineTo(0f, spec.cy + spec.outerR * cos15)
  sectorBackdropPath.close()

  sectorClipPath.reset()
  sectorClipPath.moveTo(0f, 0f)
  sectorClipPath.lineTo((spec.cx + spec.playfieldR * cos15).coerceAtLeast(1f), 0f)
  sectorClipPath.arcTo(playfieldRect, -15f, 120f, false)
  sectorClipPath.lineTo(0f, (spec.cy + spec.playfieldR * cos15).coerceAtLeast(1f))
  sectorClipPath.close()

  ringStroke = Stroke(width = 0.8f * density)
  arenaStroke = Stroke(width = 1.05f * density)
  fluxBgStroke = Stroke(width = 3.0f * density, cap = StrokeCap.Round)
  fluxFgStroke = Stroke(width = 2.6f * density, cap = StrokeCap.Round)
  bezelStroke = Stroke(width = 1.3f * density)
 }
}

private class RiftHubOrbCache {
 var lastW: Float = -1f
 var lastH: Float = -1f
 var lastDensity: Float = -1f
 val coreHexPath: Path = Path()
 var outerRingStroke: Stroke = Stroke(width = 1.8f)
 var innerRingStroke: Stroke = Stroke(width = 0.95f)
 var specArcStroke: Stroke = Stroke(width = 1.45f, cap = StrokeCap.Round)
 var coreHexStroke: Stroke = Stroke(width = 1.25f)

 fun syncIfNeeded(w: Float, h: Float, density: Float) {
  if (w == lastW && h == lastH && density == lastDensity) return
  lastW = w
  lastH = h
  lastDensity = density
  val cx = w * 0.5f
  val cy = h * 0.5f
  val r = min(w, h) * 0.46f
  val coreCy = cy - r * 0.14f
  val hexR = r * 0.34f
  coreHexPath.reset()
  for (i in 0 until 6) {
   val angle = (-Math.PI / 2.0 + i * (Math.PI / 3.0)).toFloat()
   val px = cx + cos(angle) * hexR
   val py = coreCy + sin(angle) * hexR
   if (i == 0) coreHexPath.moveTo(px, py) else coreHexPath.lineTo(px, py)
  }
  coreHexPath.close()
  outerRingStroke = Stroke(width = 1.8f * density)
  innerRingStroke = Stroke(width = 0.95f * density)
  specArcStroke = Stroke(width = 1.45f * density, cap = StrokeCap.Round)
  coreHexStroke = Stroke(width = 1.25f * density)
 }
}

@Composable
private fun RiftHubOrbButton(
 textScale: Float,
 onOpenHub: () -> Unit,
 modifier: Modifier = Modifier,
) {
 val orbCache = remember { RiftHubOrbCache() }
 Box(
  modifier =
   modifier
    .minimumInteractiveComponentSize()
    .size(48.dp)
    .clip(CircleShape)
    .clickable { onOpenHub() }
    .testTag("hud_top_hub_btn"),
  contentAlignment = Alignment.Center,
 ) {
  Canvas(modifier = Modifier.fillMaxSize()) {
   orbCache.syncIfNeeded(size.width, size.height, density)
   val cx = size.width * 0.5f
   val cy = size.height * 0.5f
   val r = size.minDimension * 0.46f
   val coreCy = cy - r * 0.14f

   // Obsidian outer orb housing & cyan orbital rim
   drawCircle(Color(0xEE050C1B), r * 1.05f, Offset(cx, cy))
   drawCircle(Color(0xFF00F5D4), r, Offset(cx, cy), style = orbCache.outerRingStroke)
   val tickW = 1.25.dp.toPx()
   for (tick in 0 until 4) {
    val a = tick * (Math.PI.toFloat() * 0.5f)
    drawLine(
     color = if (tick % 2 == 0) Color(0xFFFFD700) else Color(0xFF00F5D4),
     start = Offset(cx + cos(a) * (r * 0.86f), cy + sin(a) * (r * 0.86f)),
     end = Offset(cx + cos(a) * (r * 1.03f), cy + sin(a) * (r * 1.03f)),
     strokeWidth = tickW,
     cap = StrokeCap.Round,
    )
   }

   // Inner dark-glass dome & cyan-gold specular ring
   drawCircle(Color(0xE00A2036), r * 0.85f, Offset(cx, cy))
   drawCircle(Color(0x7838BDF8), r * 0.80f, Offset(cx, cy), style = orbCache.innerRingStroke)
   val specR = r * 0.72f
   drawArc(
    color = Color(0xE6FACC15),
    startAngle = 205f,
    sweepAngle = 130f,
    useCenter = false,
    topLeft = Offset(cx - specR, cy - specR),
    size = Size(specR * 2f, specR * 2f),
    style = orbCache.specArcStroke,
   )

   // Inner Rift Hub aperture emblem (hexagonal gold bezel + glowing cyan core)
   drawCircle(Color(0x3300F5D4), r * 0.40f, Offset(cx, coreCy))
   drawPath(orbCache.coreHexPath, Color(0x55082A3E))
   drawPath(orbCache.coreHexPath, Color(0xFFFFD700), style = orbCache.coreHexStroke)
   drawCircle(Color(0xFF00F5D4), r * 0.16f, Offset(cx, coreCy))
   drawCircle(Color.White, r * 0.065f, Offset(cx, coreCy))
  }
  Box(
   modifier =
    Modifier.align(Alignment.BottomCenter)
     .offset(y = (-2).dp)
     .clip(RoundedCornerShape(5.dp))
     .background(Color(0xF2040A16))
     .border(0.9.dp, Color(0xCC38BDF8), RoundedCornerShape(5.dp))
     .padding(horizontal = 5.dp, vertical = 1.dp),
   contentAlignment = Alignment.Center,
  ) {
   Text(
    text = "HUB",
    color = Color(0xFFFEF08A),
    fontSize = (7.2f * textScale).coerceIn(6.8f, 8.6f).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    style = CompactCircleTextStyle,
    maxLines = 1,
   )
  }
 }
}

@Composable
private fun TopLeftCornerRadarAndControls(
 engine: RiftGameEngine,
 player: ShipEntity,
 activeShipId: Int,
 activeTrimStyle: Int,
 visualRev: Int,
 frameTick: Int,
 textScale: Float,
 canQuickChangeShip: Boolean,
 isQuickShipBarOpen: Boolean,
 isRadarExpanded: Boolean,
 radarExpandScale: Float,
 hideRadarBlips: Boolean,
 onToggleRadarExpand: () -> Unit,
 onToggleQuickShipBar: () -> Unit,
 onOpenHub: () -> Unit,
 modifier: Modifier = Modifier,
) {
 if (frameTick == Int.MIN_VALUE) return
 val clampedShipId = activeShipId.coerceIn(1, 10)
 val currentShipSpriteBitmap =
  remember(
   clampedShipId,
   activeTrimStyle,
   visualRev,
   RiftSpriteBaker.spriteVisualRevision,
   RiftSpriteBaker.customShip9Version,
  ) {
   RiftSpriteBaker.getShipSprite(
    shipId = clampedShipId,
    isAllied = true,
    isHitFlashing = false,
    trimStyleOverride = activeTrimStyle,
   ).asImageBitmap()
  }
 val currentShipName = remember(clampedShipId) { RiftCodex.getShipById(clampedShipId).name }
 val radarCache = remember { CornerRadarRenderCache() }
 val radarSizeDp = 132.dp

 Box(
  modifier =
   modifier
    .size(width = 278.dp, height = 156.dp)
    .testTag("hud_top_left_corner_radar_group"),
  contentAlignment = Alignment.TopStart,
 ) {
  // Expandable Top-Left 1/3-Circle (120 deg) Corner Radar anchored flush at (0, 0)
  Box(
   modifier =
    Modifier.align(Alignment.TopStart)
     .zIndex(if (isRadarExpanded || radarExpandScale > 1.02f) 10f else 1f)
     .size(radarSizeDp)
     .graphicsLayer {
      scaleX = radarExpandScale
      scaleY = radarExpandScale
      transformOrigin = TransformOrigin(0f, 0f)
     }
     .pointerInput(Unit) { detectTapGestures(onTap = { onToggleRadarExpand() }) }
     .testTag("hud_top_left_corner_radar_lens"),
  ) {
   Canvas(modifier = Modifier.fillMaxSize()) {
    if (frameTick == Int.MIN_VALUE) return@Canvas
    radarCache.syncIfNeeded(size.width, size.height, density)
    val spec = radarCache.layout
    val arenaCx = spec.arenaCx
    val arenaCy = spec.arenaCy
    val arenaProjR = spec.arenaProjR
    val maxBlipR = spec.maxBlipR

    // Translucent obsidian 1/3-circle (120 deg) corner dome glass backdrop flush to top & left edges
    drawPath(
     path = radarCache.sectorBackdropPath,
     color = if (isRadarExpanded) Color(0xF2040B16) else Color(0xD8040C18),
    )

    val p = engine.localPlayer
    val nowMs = System.currentTimeMillis()
    val pulsePhase = (nowMs % 1200L) / 1200f
    val goldPulse = 0.5f + 0.5f * sin(((nowMs % 640L) / 640f) * 6.28318f)

    if (!hideRadarBlips) {
     val arenaCenterX = engine.arenaCenterX
     val arenaCenterY = engine.arenaCenterY
     val radarScale = arenaProjR / engine.arenaRadius.coerceAtLeast(1000f)

     clipPath(radarCache.sectorClipPath) {
      // Projected circular arena centered cleanly inside the 120 deg dome with aligned range rings & crosshairs
      val arenaCenterPt = Offset(arenaCx, arenaCy)
      drawCircle(Color(0x2E082038), arenaProjR, arenaCenterPt)
      drawCircle(Color(0x2238BDF8), arenaProjR * 0.36f, arenaCenterPt, style = radarCache.ringStroke)
      drawCircle(Color(0x1E38BDF8), arenaProjR * 0.68f, arenaCenterPt, style = radarCache.ringStroke)
      val crossW = 0.75f * density
      drawLine(Color(0x1838BDF8), Offset(arenaCx - arenaProjR, arenaCy), Offset(arenaCx + arenaProjR, arenaCy), crossW)
      drawLine(Color(0x1838BDF8), Offset(arenaCx, arenaCy - arenaProjR), Offset(arenaCx, arenaCy + arenaProjR), crossW)
      drawCircle(Color(0x6E38BDF8), arenaProjR, arenaCenterPt, style = radarCache.arenaStroke)

      if (engine.hasActiveSafeZone()) {
       val szPt = projectToCornerRadar(arenaCenterX, arenaCenterY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
       val szR = ((engine.safeZone.width() * 0.5f) * RiftCalibrationState.safeZoneScale * radarScale).coerceAtLeast(2.8f)
       drawCircle(Color(0x2A00F5D4), szR, szPt)
       drawCircle(Color(0xB800F5D4), szR, szPt, style = radarCache.safeZoneStroke)
      }

      // Playfield Rifts (zero-allocation indexed iteration)
      val anomaliesList = engine.anomalies
      for (aIdx in 0 until anomaliesList.size) {
       val anom = anomaliesList[aIdx]
       val anomPt = projectToCornerRadar(anom.x, anom.y, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
       val anomR = (anom.physicalRadius * radarScale).coerceIn(2.2f, 8.5f)
       val anomCol =
        if (anom.isUnstableMergedRift) {
         Color(0xFFFACC15)
        } else {
         when (anom.type) {
          AnomalyType.PLASMA_RIFT -> Color(0xFFF43F5E)
          AnomalyType.REPULSOR_RIFT -> Color(0xFF38BDF8)
          AnomalyType.GRAVITY_RIFT -> Color(0xFFC084FC)
          AnomalyType.PHASE_RIFT_A, AnomalyType.PHASE_RIFT_B -> Color(0xFF00F5D4)
          AnomalyType.CHRONO_RIFT -> Color(0xFFFACC15)
         }
        }
       drawCircle(anomCol.copy(alpha = 0.24f), anomR, anomPt)
       drawCircle(anomCol.copy(alpha = 0.78f), anomR, anomPt, style = radarCache.anomStroke)
      }

      if (engine.isStasisBreachRulesActive()) {
       drawCircle(Color(0xFF38BDF8), 3.6f, projectToCornerRadar(engine.westBrigReactorX, engine.westBrigReactorY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
       drawCircle(Color(0xFFF43F5E), 3.6f, projectToCornerRadar(engine.eastBrigReactorX, engine.eastBrigReactorY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
      } else if (engine.isRiftControlRulesActive()) {
       val aCol = when (engine.riftAlphaLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
       val cCol = when (engine.riftCenterLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFFFACC15) }
       val oCol = when (engine.riftOmegaLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
       drawCircle(aCol, 3.8f, projectToCornerRadar(engine.riftAlphaX, engine.riftAlphaY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
       drawCircle(cCol, 4.2f, projectToCornerRadar(engine.riftCenterX, engine.riftCenterY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
       drawCircle(oCol, 3.8f, projectToCornerRadar(engine.riftOmegaX, engine.riftOmegaY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
      } else if (engine.isFractureRulesActive()) {
       val centerCol = when (engine.fractureHolderFreq) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
       val centerR = (engine.fractureCenterRadius * radarScale).coerceAtLeast(4.2f)
       drawCircle(centerCol.copy(alpha = 0.24f), centerR, arenaCenterPt)
       drawCircle(centerCol, centerR, arenaCenterPt, style = radarCache.objStroke)
       drawCircle(Color(0xFF00F5D4), 3.8f, projectToCornerRadar(engine.fractureWestCapacitorX, engine.fractureWestCapacitorY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.capacitorStroke)
       drawCircle(Color(0xFFF43F5E), 3.8f, projectToCornerRadar(engine.fractureEastCapacitorX, engine.fractureEastCapacitorY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.capacitorStroke)
      } else if (engine.isRiftIgnitionRulesActive()) {
       val pivPt = projectToCornerRadar(engine.ignitionPivotX, engine.ignitionPivotY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
       drawCircle(Color(0xFF00F5D4), 3.8f, pivPt, style = radarCache.objStroke)
       val corePt = projectToCornerRadar(engine.ignitionCoreX, engine.ignitionCoreY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
       drawCircle(Color(0xFFFFD700), 3.4f, corePt)
       drawCircle(Color.White, 3.4f, corePt, style = radarCache.coreStroke)
      }

      if (engine.isFluxCoreRulesActive() && engine.fluxCoreCarrierEntityId.isEmpty()) {
       val orbPt = projectToCornerRadar(engine.fluxCoreOrb.x, engine.fluxCoreOrb.y, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
       drawCircle(Color(0xFFFFD700), 3.6f, orbPt)
       drawCircle(Color.White, 3.6f, orbPt, style = radarCache.coreStroke)
      }

      val liveSpectateId = RiftCalibrationState.activeLiveSpectateShipId
      val shipsList = engine.ships
      val shipCount = if (engine.hasJoinedMatch && shipsList.isNotEmpty()) shipsList.size else 1
      for (i in 0 until shipCount) {
       val s = if (engine.hasJoinedMatch && shipsList.isNotEmpty()) shipsList[i] else p
       if (s.respawnTimer > 0f) continue
       val isFriendly = engine.areAllied(p, s)
       val isBallCarrier =
        engine.hasJoinedMatch &&
         engine.isFluxCoreRulesActive() &&
         (s.id == engine.fluxCoreCarrierEntityId || (engine.fluxCoreOrb.carrierShipId != -1 && s.shipId == engine.fluxCoreOrb.carrierShipId))
       if (s.isCloaked && !isFriendly && !s.isLocalPlayer && !isBallCarrier) continue

       val pt = projectToCornerRadar(s.x, s.y, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
       if (isBallCarrier) {
        val haloR = 4.8f + 3.6f * goldPulse
        drawCircle(Color(0xFFFACC15).copy(alpha = (0.88f - 0.45f * goldPulse).coerceIn(0.25f, 0.92f)), haloR, pt, style = radarCache.haloStroke)
        drawCircle(Color(0xFFFFD700), 4.2f, pt)
        continue
       }
       if (!engine.isFluxCoreRulesActive() && s.bounty >= RiftGameEngine.HVT_BOUNTY_THRESHOLD) {
        val pingR = 3.0f + pulsePhase * 5.0f
        drawCircle(Color(0xFFFFD700).copy(alpha = (1f - pulsePhase).coerceIn(0.20f, 0.85f)), pingR, pt, style = radarCache.pingStroke)
       }
       if (s.isLocalPlayer) {
        val r = 4.1f
        val a = s.angle
        radarCache.shipTriPath.reset()
        radarCache.shipTriPath.moveTo(pt.x + cos(a) * r, pt.y + sin(a) * r)
        radarCache.shipTriPath.lineTo(pt.x + cos(a + 2.4f) * r * 0.85f, pt.y + sin(a + 2.4f) * r * 0.85f)
        radarCache.shipTriPath.lineTo(pt.x + cos(a - 2.4f) * r * 0.85f, pt.y + sin(a - 2.4f) * r * 0.85f)
        radarCache.shipTriPath.close()
        drawPath(radarCache.shipTriPath, if (s.isCloaked) Color(0xFFD8B4FE) else Color.White)
       } else {
        val isSpectatedTarget =
         (liveSpectateId.isNotEmpty() && s.id == liveSpectateId) ||
          (engine.isActivelySpectatingTeammates() && s.id == engine.spectatingTargetShipId)
        val dotFill = when {
         isSpectatedTarget -> Color(0xFF00F5D4)
         isFriendly -> Color(0xFF3B82F6)
         else -> Color(0xFFEF4444)
        }
        val dotRadius = when {
         isSpectatedTarget -> 3.4f
         s.isHuman -> 2.7f
         else -> 2.1f
        }
        drawCircle(dotFill, dotRadius, pt)
        if (s.isHuman || isSpectatedTarget) {
         drawCircle(Color.White, dotRadius, pt, style = radarCache.humanStroke)
        }
       }
      }
     }
    }

    // Unified Emerald -> Amber -> Crimson Flux arc hugging the outer 120 deg (1/3-circle) bezel
    val fluxPct = (p.flux / p.maxFlux.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val critFlash =
     if (fluxPct < 0.20f || p.isIdleDraining) {
      0.38f + 0.62f * (0.5f + 0.5f * sin((nowMs % 320L) / 320f * 6.28318f))
     } else {
      1.0f
     }
    val fluxArcColor =
     when {
      p.isIdleDraining -> Color(0xFFEF4444).copy(alpha = critFlash)
      fluxPct >= 0.50f -> {
       val t = ((fluxPct - 0.50f) / 0.50f).coerceIn(0f, 1f)
       Color(
        red = (245f + (16f - 245f) * t) / 255f,
        green = (158f + (185f - 158f) * t) / 255f,
        blue = (11f + (129f - 11f) * t) / 255f,
        alpha = critFlash,
       )
      }
      else -> {
       val t = (fluxPct / 0.50f).coerceIn(0f, 1f)
       Color(
        red = (239f + (245f - 239f) * t) / 255f,
        green = (68f + (158f - 68f) * t) / 255f,
        blue = (68f + (11f - 68f) * t) / 255f,
        alpha = critFlash,
       )
      }
     }

    drawArc(
     color = Color(0x5508192C),
     startAngle = -15f,
     sweepAngle = 120f,
     useCenter = false,
     topLeft = radarCache.fluxRect.topLeft,
     size = radarCache.fluxRect.size,
     style = radarCache.fluxBgStroke,
    )
    if (fluxPct > 0.005f) {
     drawArc(
      color = fluxArcColor,
      startAngle = -15f,
      sweepAngle = 120f * fluxPct,
      useCenter = false,
      topLeft = radarCache.fluxRect.topLeft,
      size = radarCache.fluxRect.size,
      style = radarCache.fluxFgStroke,
     )
    }

    // Outer 120 deg curved bezel rim
    drawArc(
     color = Color(0x9938BDF8),
     startAngle = -15f,
     sweepAngle = 120f,
     useCenter = false,
     topLeft = radarCache.sectorRect.topLeft,
     size = radarCache.sectorRect.size,
     style = radarCache.bezelStroke,
    )
   }
  }

  // Curved Outer-Rim Controls & Telemetry Rows hugging the 1/3-circle corner radar (SHIP top, circular HUB orb below)
  Box(
   modifier = Modifier.fillMaxSize().zIndex(4f).testTag("hud_top_left_hull_pill"),
  ) {
   // Top arc position: SHIP quick-change button (>= 48dp touch target) with static current-ship sprite icon
   if (canQuickChangeShip) {
    Box(
     modifier =
      Modifier.offset(x = 132.dp, y = 2.dp)
       .minimumInteractiveComponentSize()
       .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
       .clickable { onToggleQuickShipBar() }
       .testTag("hud_quick_ship_change_btn"),
     contentAlignment = Alignment.CenterStart,
    ) {
     Row(
      modifier =
       Modifier.clip(RoundedCornerShape(12.dp))
        .background(if (isQuickShipBarOpen) Color(0xEE0F314D) else Color(0xDD0B243B))
        .border(
         width = if (isQuickShipBarOpen) 1.4.dp else 1.dp,
         color = if (isQuickShipBarOpen) Color(0xFFFFD700) else Color(0xFF00F5D4),
         shape = RoundedCornerShape(12.dp),
        )
        .padding(horizontal = 7.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
     ) {
      Image(
       bitmap = currentShipSpriteBitmap,
       contentDescription = currentShipName,
       contentScale = ContentScale.Fit,
       filterQuality = FilterQuality.High,
       modifier = Modifier.size(22.dp).testTag("hud_current_ship_sprite_icon"),
      )
      Text(
       text = "SHIP",
       color = if (isQuickShipBarOpen) Color(0xFFFFD700) else Color(0xFF00F5D4),
       fontSize = (9.4f * textScale).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
       maxLines = 1,
      )
     }
    }
   } else {
    Box(
     modifier =
      Modifier.offset(x = 132.dp, y = 10.dp)
       .clip(RoundedCornerShape(10.dp))
       .background(Color(0xCC0A192F))
       .border(1.dp, Color(0x6638BDF8), RoundedCornerShape(10.dp))
       .padding(horizontal = 6.dp, vertical = 3.dp)
       .testTag("hud_current_ship_indicator"),
     contentAlignment = Alignment.Center,
    ) {
     Image(
      bitmap = currentShipSpriteBitmap,
      contentDescription = currentShipName,
      contentScale = ContentScale.Fit,
      filterQuality = FilterQuality.High,
      modifier = Modifier.size(22.dp).testTag("hud_current_ship_sprite_icon"),
     )
    }
   }

   // Mid-upper arc: Overall Row — [ResonanceCrest] Live Resonance + Gold Overall K/D
   Row(
    modifier =
     Modifier.offset(x = 128.dp, y = 50.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(Color(0xDC06101F))
      .border(0.9.dp, Color(0x7738BDF8), RoundedCornerShape(10.dp))
      .padding(horizontal = 7.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
   ) {
    Row(
     verticalAlignment = Alignment.CenterVertically,
     horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
     ResonanceCrestIcon(sizeDp = (12.5f * textScale).dp)
     Text(
      text = "${engine.liveResonance}",
      color = Color(0xFFFFD700),
      fontSize = (10.4f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      maxLines = 1,
     )
    }
    Text(
     text = "${engine.allTimeKills}/${engine.allTimeDeaths}",
     color = Color(0xFFFFD700),
     fontSize = (10.4f * textScale).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     maxLines = 1,
     modifier = Modifier.testTag("hud_top_left_kd_readout"),
    )
   }

   // Lower outer-rim arc: Circular Rift Hub Orb Button (48dp touch target, zero overlap with telemetry rows)
   RiftHubOrbButton(
    textScale = textScale,
    onOpenHub = onOpenHub,
    modifier = Modifier.offset(x = 114.dp, y = 74.dp),
   )

   // Bottom arc: Ship Row — [ResonanceCrest] Ship Resonance + Gold Per-Ship K/D
   Row(
    modifier =
     Modifier.offset(x = 58.dp, y = 126.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(Color(0xDC06101F))
      .border(0.9.dp, Color(0x7700F5D4), RoundedCornerShape(10.dp))
      .padding(horizontal = 7.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
   ) {
    Row(
     verticalAlignment = Alignment.CenterVertically,
     horizontalArrangement = Arrangement.spacedBy(3.dp),
     modifier = Modifier.testTag("hud_top_left_ship_resonance"),
    ) {
     ResonanceCrestIcon(sizeDp = (12.5f * textScale).dp)
     Text(
      text = "${engine.getShipResonance(clampedShipId)}",
      color = Color(0xFF00F5D4),
      fontSize = (10.4f * textScale).sp,
      fontWeight = FontWeight.ExtraBold,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      maxLines = 1,
     )
    }
    Text(
     text = "${engine.getShipKills(clampedShipId)}/${engine.getShipDeaths(clampedShipId)}",
     color = Color(0xFFFFD700),
     fontSize = (10.4f * textScale).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     maxLines = 1,
     modifier = Modifier.testTag("hud_top_left_ship_kd_readout"),
    )
   }
  }
 }
}

@Composable
private fun QuickShipTopBar(
 activeShipId: Int,
 activeTrimStyle: Int,
 visualRev: Int,
 textScale: Float,
 onSelectShip: (Int) -> Unit,
 onClose: () -> Unit,
 modifier: Modifier = Modifier,
) {
 Row(
  modifier =
   modifier
    .clip(RoundedCornerShape(16.dp))
    .background(Color(0xF0050E1E))
    .border(1.2.dp, Color(0xCC00F5D4), RoundedCornerShape(16.dp))
    .horizontalScroll(rememberScrollState())
    .padding(horizontal = 8.dp, vertical = 4.dp)
    .testTag("hud_quick_ship_top_bar"),
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.spacedBy(4.dp),
 ) {
  QUICK_SHIP_HULL_IDS.forEach { hullId ->
   val isSelected = hullId == activeShipId
   val shipSprite =
    remember(
     hullId,
     activeTrimStyle,
     visualRev,
     RiftSpriteBaker.spriteVisualRevision,
     RiftSpriteBaker.customShip9Version,
    ) {
     RiftSpriteBaker.getShipSprite(
      shipId = hullId,
      isAllied = true,
      isHitFlashing = false,
      trimStyleOverride = activeTrimStyle,
     ).asImageBitmap()
    }
   val shortName =
    remember(hullId) {
     if (hullId == 10) "FRAME" else RiftCodex.getShipById(hullId).name.uppercase(Locale.US)
    }
   Column(
    modifier =
     Modifier.minimumInteractiveComponentSize()
      .sizeIn(minWidth = 54.dp, minHeight = 48.dp)
      .clip(RoundedCornerShape(11.dp))
      .background(if (isSelected) Color(0xE80C324A) else Color(0xAA071426))
      .border(
       width = if (isSelected) 1.3.dp else 0.8.dp,
       color = if (isSelected) Color(0xFF00F5D4) else Color(0x4438BDF8),
       shape = RoundedCornerShape(11.dp),
      )
      .clickable { onSelectShip(hullId) }
      .padding(horizontal = 6.dp, vertical = 4.dp)
      .testTag("hud_quick_ship_item_$hullId"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
   ) {
    Image(
     bitmap = shipSprite,
     contentDescription = shortName,
     contentScale = ContentScale.Fit,
     filterQuality = FilterQuality.High,
     modifier = Modifier.size(22.dp),
    )
    Text(
     text = shortName,
     color = if (isSelected) Color(0xFF00F5D4) else Color(0xFFE0F2FE),
     fontSize = (7.2f * textScale).sp,
     fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     maxLines = 1,
    )
   }
  }

  Box(
   modifier =
    Modifier.minimumInteractiveComponentSize()
     .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
     .clip(RoundedCornerShape(11.dp))
     .background(Color(0xCC1E1022))
     .border(1.dp, Color(0x99FB7185), RoundedCornerShape(11.dp))
     .clickable { onClose() }
     .testTag("hud_quick_ship_close_btn"),
   contentAlignment = Alignment.Center,
  ) {
   Text(
    text = "X",
    color = Color(0xFFFDA4AF),
    fontSize = (10.5f * textScale).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    maxLines = 1,
   )
  }
 }
}

@Composable
private fun RiftLeaderboardModal(
 engine: RiftGameEngine,
 player: ShipEntity,
 frameTick: Int,
 textScale: Float,
 onDismiss: () -> Unit,
) {
 if (frameTick == Int.MIN_VALUE) return
 val isTeamMode = engine.isTeamBasedRankedMode()
 val localIsEast = player.freq == 1
 val mode = engine.activeRankedMode
 val riftTitle =
  when {
   engine.isEphemeralPracticeRift -> "PRACTICE RIFT"
   engine.isCustomGameActive() ->
    "CUSTOM: ${(engine.currentCustomGame?.title ?: "CUSTOM RIFT").uppercase(Locale.US)}"
   else ->
    when (mode) {
     RankedGameMode.SECTOR_CONVERGENCE -> "SECTOR CONVERGENCE"
     RankedGameMode.RIFT_SKIRMISH -> "RIFT SKIRMISH (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket})"
     RankedGameMode.FLUX_CORE -> "FLUX CORE"
     RankedGameMode.STASIS_BREACH -> "STASIS BREACH"
     RankedGameMode.RIFT_CONTROL -> "RIFT CONTROL (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket})"
     RankedGameMode.SYNDICATE_WARS -> "SYNDICATE WARS (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket})"
     RankedGameMode.FRACTURE -> "FRACTURE (${engine.activeTeamSizeBracket}v${engine.activeTeamSizeBracket})"
     RankedGameMode.RIFT_IGNITION -> "RIFT IGNITION"
    }
  }

 val scoreAndTimerLine =
  when {
   engine.isEphemeralPracticeRift -> "ACTIVE TRAINING SECTOR • ${engine.ships.size} PILOTS"
   mode == RankedGameMode.RIFT_SKIRMISH -> {
    val sec = engine.skirmishRoundTimerSec.toInt().coerceAtLeast(0)
    val yourW = if (localIsEast) engine.skirmishEastRoundWins else engine.skirmishWestRoundWins
    val enemyW = if (localIsEast) engine.skirmishWestRoundWins else engine.skirmishEastRoundWins
    String.format(Locale.US, "YOUR TEAM %d - %d ENEMY • RND %d • %d:%02d", yourW, enemyW, engine.skirmishCurrentRound, sec / 60, sec % 60)
   }
   mode == RankedGameMode.RIFT_CONTROL -> {
    val sec = engine.riftControlMatchTimerSec.toInt().coerceAtLeast(0)
    val yourS = (if (localIsEast) engine.riftControlEastScore else engine.riftControlWestScore).toInt()
    val enemyS = (if (localIsEast) engine.riftControlWestScore else engine.riftControlEastScore).toInt()
    String.format(Locale.US, "YOUR TEAM %d - %d ENEMY • %d:%02d", yourS, enemyS, sec / 60, sec % 60)
   }
   mode == RankedGameMode.STASIS_BREACH -> {
    val sec = engine.stasisBreachMatchTimerSec.toInt().coerceAtLeast(0)
    val yourC = if (localIsEast) engine.stasisEastCaptures else engine.stasisWestCaptures
    val enemyC = if (localIsEast) engine.stasisWestCaptures else engine.stasisEastCaptures
    String.format(Locale.US, "YOUR TEAM %d CAP - %d CAP ENEMY • %d:%02d", yourC, enemyC, sec / 60, sec % 60)
   }
   mode == RankedGameMode.FRACTURE -> {
    val sec = engine.fractureMatchTimerSec.toInt().coerceAtLeast(0)
    val maxHp = engine.fractureCapacitorMaxHp.coerceAtLeast(1f)
    val yourPct = (((if (localIsEast) engine.fractureEastCapacitorHp else engine.fractureWestCapacitorHp) / maxHp) * 100f).roundToInt().coerceIn(0, 100)
    val enemyPct = (((if (localIsEast) engine.fractureWestCapacitorHp else engine.fractureEastCapacitorHp) / maxHp) * 100f).roundToInt().coerceIn(0, 100)
    String.format(Locale.US, "YOUR CAP %d%% - %d%% ENEMY • %d:%02d", yourPct, enemyPct, sec / 60, sec % 60)
   }
   mode == RankedGameMode.RIFT_IGNITION -> {
    val sec = engine.ignitionRoundTimerSec.toInt().coerceAtLeast(0)
    val yourW = if (localIsEast) engine.ignitionEastRoundWins else engine.ignitionWestRoundWins
    val enemyW = if (localIsEast) engine.ignitionWestRoundWins else engine.ignitionEastRoundWins
    String.format(Locale.US, "YOUR TEAM %d/3 - %d/3 ENEMY • RND %d • %d:%02d", yourW, enemyW, engine.ignitionRoundNumber, sec / 60, sec % 60)
   }
   mode == RankedGameMode.SYNDICATE_WARS -> {
    val sec = (if (engine.isStasisBreachRulesActive()) engine.stasisBreachMatchTimerSec else engine.skirmishRoundTimerSec).toInt().coerceAtLeast(0)
    val yourScore = if (engine.isStasisBreachRulesActive()) {
     if (localIsEast) engine.stasisEastCaptures else engine.stasisWestCaptures
    } else {
     if (localIsEast) engine.skirmishEastRoundWins else engine.skirmishWestRoundWins
    }
    val enemyScore = if (engine.isStasisBreachRulesActive()) {
     if (localIsEast) engine.stasisWestCaptures else engine.stasisEastCaptures
    } else {
     if (localIsEast) engine.skirmishWestRoundWins else engine.skirmishEastRoundWins
    }
    String.format(Locale.US, "YOUR TEAM %d - %d ENEMY • %d:%02d", yourScore, enemyScore, sec / 60, sec % 60)
   }
   mode == RankedGameMode.FLUX_CORE -> {
    val holdSec = engine.fluxCoreOrb.holdDurationSec.toInt().coerceAtLeast(0)
    "OVERCHARGE TIER ${engine.fluxCoreOrb.overchargeTier}/10 • HOLD ${holdSec}s"
   }
   else -> {
    val remSec = (engine.publicMatchCycleLimitSec - engine.publicMatchDurationSec).toInt().coerceAtLeast(0)
    String.format(Locale.US, "%d ACTIVE PILOTS • CYCLE %d:%02d", engine.ships.size.coerceAtLeast(1), remSec / 60, remSec % 60)
   }
  }

 val allPilots =
  if (engine.ships.any { it.isLocalPlayer }) engine.ships.toList() else (engine.ships.toList() + player)

 Box(
  modifier =
   Modifier.fillMaxSize()
    .zIndex(38f)
    .background(Color(0x8A020712))
    .clickable(
     interactionSource = remember { MutableInteractionSource() },
     indication = null,
    ) { onDismiss() },
  contentAlignment = Alignment.Center,
 ) {
  Column(
   modifier =
    Modifier.fillMaxWidth(0.74f)
     .fillMaxHeight(0.76f)
     .clip(RoundedCornerShape(18.dp))
     .background(Color(0xEB050D1C))
     .border(1.3.dp, Color(0xAA38BDF8), RoundedCornerShape(18.dp))
     .clickable(
      interactionSource = remember { MutableInteractionSource() },
      indication = null,
     ) {}
     .padding(horizontal = 16.dp, vertical = 12.dp)
     .testTag("hud_rift_leaderboard_modal"),
   verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
   // Header
   Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
   ) {
    Column(
     modifier = Modifier.weight(1f),
     verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
     Text(
      text = riftTitle,
      color = Color(0xFF00F5D4),
      fontSize = (16.0f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
     )
     Text(
      text = scoreAndTimerLine,
      color = Color(0xFFBAE6FD),
      fontSize = (11.0f * textScale).sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
     )
    }

    Box(
     modifier =
      Modifier.minimumInteractiveComponentSize()
       .sizeIn(minWidth = 76.dp, minHeight = 48.dp)
       .clip(RoundedCornerShape(12.dp))
       .background(Color(0xE0132238))
       .border(1.1.dp, Color(0xCC38BDF8), RoundedCornerShape(12.dp))
       .clickable { onDismiss() }
       .padding(horizontal = 14.dp, vertical = 7.dp)
       .testTag("hud_rift_leaderboard_close_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Text(
      text = "CLOSE",
      color = Color(0xFFE0F2FE),
      fontSize = (11.5f * textScale).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      maxLines = 1,
     )
    }
   }

   // Divider line
   Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0x4438BDF8)))

   // Column headers
   if (isTeamMode) {
    Row(
     modifier = Modifier.fillMaxWidth().testTag("hud_rift_leaderboard_column_headers"),
     horizontalArrangement = Arrangement.spacedBy(10.dp),
     verticalAlignment = Alignment.CenterVertically,
    ) {
     RiftLeaderboardColumnHeaderRow(textScale = textScale, modifier = Modifier.weight(1f))
     RiftLeaderboardColumnHeaderRow(textScale = textScale, modifier = Modifier.weight(1f))
    }
   } else {
    RiftLeaderboardColumnHeaderRow(
     textScale = textScale,
     modifier = Modifier.testTag("hud_rift_leaderboard_column_headers"),
    )
   }

   // Body
   Column(
    modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(8.dp),
   ) {
    if (isTeamMode) {
     val yourTeam =
      allPilots
       .filter { engine.areAllied(player, it) }
       .sortedWith(
        compareByDescending<ShipEntity> { it.kills }
         .thenByDescending { if (it.isLocalPlayer) engine.liveResonance else it.liveResonanceRating.coerceAtLeast(it.bounty) }
         .thenBy { it.deaths }
       )
     val enemyTeam =
      allPilots
       .filter { !engine.areAllied(player, it) }
       .sortedWith(
        compareByDescending<ShipEntity> { it.kills }
         .thenByDescending { it.liveResonanceRating.coerceAtLeast(it.bounty) }
         .thenBy { it.deaths }
       )

     Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
     ) {
      RiftLeaderboardTeamColumn(
       title = "YOUR TEAM (${yourTeam.size})",
       accent = Color(0xFF38BDF8),
       pilots = yourTeam,
       engine = engine,
       textScale = textScale,
       modifier = Modifier.weight(1f),
      )
      RiftLeaderboardTeamColumn(
       title = "ENEMY TEAM (${enemyTeam.size})",
       accent = Color(0xFFFB7185),
       pilots = enemyTeam,
       engine = engine,
       textScale = textScale,
       modifier = Modifier.weight(1f),
      )
     }
    } else {
     val rankedPilots =
      allPilots.sortedWith(
       compareByDescending<ShipEntity> {
        if (it.isLocalPlayer) engine.liveResonance else it.liveResonanceRating.coerceAtLeast(it.bounty)
       }.thenByDescending { it.kills }
      )
     rankedPilots.forEachIndexed { idx, ship ->
      RiftLeaderboardPilotRow(
       rankIndex = idx + 1,
       ship = ship,
       engine = engine,
       accent = if (ship.isLocalPlayer) Color(0xFF00F5D4) else Color(0xFF38BDF8),
       textScale = textScale,
      )
     }
    }
   }
  }
 }
}

@Composable
private fun RiftLeaderboardColumnHeaderRow(
 textScale: Float,
 modifier: Modifier = Modifier,
) {
 Row(
  modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.spacedBy(8.dp),
 ) {
  Text(
   text = "PILOT / HULL",
   color = Color(0xFF94A3B8),
   fontSize = (9.2f * textScale).sp,
   fontWeight = FontWeight.Bold,
   fontFamily = FontFamily.Monospace,
   style = WingTelemetryTextStyle,
   maxLines = 1,
   overflow = TextOverflow.Ellipsis,
   modifier = Modifier.weight(1f),
  )
  Text(
   text = "K/D",
   color = Color(0xFFFACC15),
   fontSize = (9.2f * textScale).sp,
   fontWeight = FontWeight.Bold,
   fontFamily = FontFamily.Monospace,
   style = WingTelemetryTextStyle,
   maxLines = 1,
  )
  Text(
   text = "RESONANCE",
   color = Color(0xFF00F5D4),
   fontSize = (9.2f * textScale).sp,
   fontWeight = FontWeight.Bold,
   fontFamily = FontFamily.Monospace,
   style = WingTelemetryTextStyle,
   maxLines = 1,
  )
 }
}

@Composable
private fun RiftLeaderboardTeamColumn(
 title: String,
 accent: Color,
 pilots: List<ShipEntity>,
 engine: RiftGameEngine,
 textScale: Float,
 modifier: Modifier = Modifier,
) {
 Column(
  modifier = modifier,
  verticalArrangement = Arrangement.spacedBy(7.dp),
 ) {
  Text(
   text = title,
   color = accent,
   fontSize = (12.0f * textScale).sp,
   fontWeight = FontWeight.Black,
   fontFamily = FontFamily.Monospace,
   style = WingTelemetryTextStyle,
   maxLines = 1,
  )
  pilots.forEachIndexed { idx, ship ->
   RiftLeaderboardPilotRow(
    rankIndex = idx + 1,
    ship = ship,
    engine = engine,
    accent = accent,
    textScale = textScale,
   )
  }
 }
}

@Composable
private fun RiftLeaderboardPilotRow(
 rankIndex: Int,
 ship: ShipEntity,
 engine: RiftGameEngine,
 accent: Color,
 textScale: Float,
) {
 val rawTag = ship.syndicateTag.trim()
 val tagPrefix =
  if (rawTag.isNotEmpty() && !rawTag.equals("GUEST", ignoreCase = true)) "[$rawTag] " else ""
 val displayName = "$tagPrefix${ship.callsign}"
 val hullLabel = engine.formatShipLabel(ship)
 val pilotRes =
  if (ship.isLocalPlayer) engine.liveResonance else ship.liveResonanceRating.coerceAtLeast(ship.bounty)

 Row(
  modifier =
   Modifier.fillMaxWidth()
    .clip(RoundedCornerShape(10.dp))
    .background(if (ship.isLocalPlayer) Color(0xCC0A2A3D) else Color(0x99071324))
    .border(
     width = if (ship.isLocalPlayer) 1.2.dp else 0.8.dp,
     color = if (ship.isLocalPlayer) Color(0xFF00F5D4) else accent.copy(alpha = 0.38f),
     shape = RoundedCornerShape(10.dp),
    )
    .padding(horizontal = 10.dp, vertical = 9.dp),
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.spacedBy(8.dp),
 ) {
  Text(
   text = "#$rankIndex",
   color = accent,
   fontSize = (12.5f * textScale).sp,
   fontWeight = FontWeight.Black,
   fontFamily = FontFamily.Monospace,
   style = WingTelemetryTextStyle,
   maxLines = 1,
  )
  Column(
   modifier = Modifier.weight(1f),
   verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
   Text(
    text = displayName,
    color = if (ship.isLocalPlayer) Color(0xFF00F5D4) else Color(0xFFF1F5F9),
    fontSize = (12.5f * textScale).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
   )
   Text(
    text = hullLabel,
    color = Color(0xFF94A3B8),
    fontSize = (10.5f * textScale).sp,
    fontWeight = FontWeight.SemiBold,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
   )
  }
  Text(
   text = "${ship.kills}/${ship.deaths}",
   color = Color(0xFFFFD700),
   fontSize = (13.0f * textScale).sp,
   fontWeight = FontWeight.Black,
   fontFamily = FontFamily.Monospace,
   style = WingTelemetryTextStyle,
   maxLines = 1,
  )
  Row(
   verticalAlignment = Alignment.CenterVertically,
   horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
   ResonanceCrestIcon(sizeDp = (13.0f * textScale).dp)
   Text(
    text = "$pilotRes",
    color = Color(0xFF00F5D4),
    fontSize = (13.0f * textScale).sp,
    fontWeight = FontWeight.ExtraBold,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    maxLines = 1,
   )
  }
 }
}

@Composable
private fun SquadronVerticalFluxStack(
 engine: RiftGameEngine,
 player: ShipEntity,
 textScale: Float,
 visualRev: Int,
 frameTick: Int,
 modifier: Modifier = Modifier,
) {
 if (frameTick == Int.MIN_VALUE) return
 val context = LocalContext.current
 val inActiveSquadronMatch =
  engine.hasJoinedMatch && !engine.isEphemeralPracticeRift && engine.activeArmadaName.isNotEmpty()
 var isVoiceDeafened by remember { mutableStateOf(false) }
 LaunchedEffect(inActiveSquadronMatch, engine.activeArmadaName) {
  if (!inActiveSquadronMatch) isVoiceDeafened = false
 }

 val alliedTeammates =
  engine.ships
   .filter { !it.isLocalPlayer && engine.areAllied(player, it) }
   .sortedWith(
    compareByDescending<ShipEntity> { it.isHuman }
     .thenByDescending { it.liveResonanceRating.coerceAtLeast(it.bounty) }
   )
 if (alliedTeammates.isEmpty() && !inActiveSquadronMatch) return

 val calRev = RiftCalibrationState.calibrationRevision
 val isMicMuted = if (calRev >= Int.MIN_VALUE) RiftCalibrationState.teamVoiceMuted else false

 val resonanceIcon =
  remember(visualRev, RiftSpriteBaker.spriteVisualRevision) {
   RiftSpriteBaker.resonanceIconBitmap.asImageBitmap()
  }
 val activeSpectateId =
  RiftCalibrationState.activeLiveSpectateShipId
   ?: if (engine.isActivelySpectatingTeammates()) engine.spectatingTargetShipId else null
 val localIsAlive = player.respawnTimer <= 0f && !player.isInStasisBrig
 val aliveSpectateTimer = RiftCalibrationState.aliveSpectateRemainingSec

 Column(
  modifier =
   modifier
    .width(138.dp)
    .testTag("hud_squadron_flux_stack"),
  verticalArrangement = Arrangement.spacedBy(4.dp),
 ) {
  if (inActiveSquadronMatch) {
   val voiceStatusLabel =
    when {
     isVoiceDeafened -> "VOICE: DEAFENED"
     isMicMuted -> "VOICE: MUTED"
     else -> "VOICE: ACTIVE"
    }
   val voiceStatusColor =
    when {
     isVoiceDeafened -> Color(0xFFFB7185)
     isMicMuted -> Color(0xFFFDE68A)
     else -> Color(0xFF00F5D4)
    }
   Text(
    text = voiceStatusLabel,
    color = voiceStatusColor,
    fontSize = (8.4f * textScale).sp,
    fontWeight = FontWeight.Bold,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    modifier =
     Modifier.fillMaxWidth()
      .padding(horizontal = 2.dp)
      .testTag("hud_squadron_voice_status"),
   )

   Row(
    modifier =
     Modifier.fillMaxWidth()
      .testTag("hud_squadron_voice_controls"),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
   ) {
    // MUTE / UNMUTE Button (>= 48dp touch target)
    Box(
     modifier =
      Modifier.weight(1f)
       .minimumInteractiveComponentSize()
       .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
       .clickable {
        val nextMuted = !RiftCalibrationState.teamVoiceMuted
        RiftCalibrationState.teamVoiceMuted = nextMuted
        if (!nextMuted) isVoiceDeafened = false
        RiftCalibrationState.calibrationRevision++
        RiftCalibrationState.savePersistedLayout(context)
       }
       .testTag("hud_squadron_voice_mute_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Box(
      modifier =
       Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(if (isMicMuted) Color(0xE62A1308) else Color(0xE6051D2B))
        .border(
         width = 1.dp,
         color = if (isMicMuted) Color(0xFFF59E0B) else Color(0xFF00F5D4),
         shape = RoundedCornerShape(8.dp),
        )
        .padding(horizontal = 4.dp, vertical = 5.dp),
      contentAlignment = Alignment.Center,
     ) {
      Text(
       text = if (isMicMuted) "UNMUTE" else "MUTE",
       color = if (isMicMuted) Color(0xFFFDE68A) else Color(0xFF00F5D4),
       fontSize = (8.0f * textScale).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
       maxLines = 1,
      )
     }
    }

    // DEAFEN / UNDEAFEN Button (>= 48dp touch target)
    Box(
     modifier =
      Modifier.weight(1f)
       .minimumInteractiveComponentSize()
       .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
       .clickable {
        val nextDeafened = !isVoiceDeafened
        isVoiceDeafened = nextDeafened
        if (nextDeafened) {
         RiftCalibrationState.teamVoiceMuted = true
         RiftCalibrationState.calibrationRevision++
         RiftCalibrationState.savePersistedLayout(context)
        }
       }
       .testTag("hud_squadron_voice_deafen_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Box(
      modifier =
       Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(if (isVoiceDeafened) Color(0xE6330816) else Color(0xE6091628))
        .border(
         width = 1.dp,
         color = if (isVoiceDeafened) Color(0xFFFB7185) else Color(0xAA38BDF8),
         shape = RoundedCornerShape(8.dp),
        )
        .padding(horizontal = 4.dp, vertical = 5.dp),
      contentAlignment = Alignment.Center,
     ) {
      Text(
       text = if (isVoiceDeafened) "UNDEAFEN" else "DEAFEN",
       color = if (isVoiceDeafened) Color(0xFFFECDD3) else Color(0xFFBAE6FD),
       fontSize = (7.6f * textScale).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
       maxLines = 1,
      )
     }
    }
   }
  }

  if (alliedTeammates.isNotEmpty()) {
   Column(
    modifier =
     Modifier.fillMaxWidth()
      .heightIn(max = 224.dp)
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(4.dp),
   ) {
    alliedTeammates.forEach { ally ->
     val isSpectated = activeSpectateId == ally.id
     val isDown = ally.respawnTimer > 0f || ally.isInStasisBrig
     val allyFluxPct =
      if (isDown) 0f else (ally.flux / ally.maxFlux.coerceAtLeast(1f)).coerceIn(0f, 1f)
     val fluxBarColor =
      when {
       isDown -> Color(0xFFEF4444)
       allyFluxPct >= 0.60f -> Color(0xFF10B981)
       allyFluxPct >= 0.28f -> Color(0xFFF59E0B)
       else -> Color(0xFFEF4444)
      }
     val borderColor =
      when {
       isSpectated -> Color(0xFF00F5D4)
       isDown -> Color(0x88FB7185)
       else -> Color(0x6638BDF8)
      }
     val bgColor =
      when {
       isSpectated -> Color(0xEC0A2338)
       isDown -> Color(0xCC160A14)
       else -> Color(0xDD06101F)
      }
     val liveRes = ally.liveResonanceRating.coerceAtLeast(ally.bounty).coerceAtLeast(0)
     val shipRes = ally.bounty.takeIf { it > 0 } ?: liveRes

     Column(
      modifier =
       Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(bgColor)
        .border(if (isSpectated) 1.3.dp else 0.9.dp, borderColor, RoundedCornerShape(10.dp))
        .clickable {
         if (isSpectated && localIsAlive) {
          RiftCalibrationState.clearLiveSpectate()
         } else {
          RiftCalibrationState.startTeammateSpectate(engine, ally.id)
         }
        }
        .padding(horizontal = 7.dp, vertical = 5.dp)
        .testTag("hud_squadron_flux_pill_${ally.id}"),
      verticalArrangement = Arrangement.spacedBy(2.5.dp),
     ) {
      // Row 1: Player Name + Live Resonance (+ active alive spectate countdown if targeted)
      Row(
       modifier = Modifier.fillMaxWidth(),
       verticalAlignment = Alignment.CenterVertically,
       horizontalArrangement = Arrangement.SpaceBetween,
      ) {
       Text(
        text = ally.callsign,
        color = if (isSpectated) Color(0xFF00F5D4) else if (isDown) Color(0xFFFDA4AF) else Color(0xFFF8FAFC),
        fontSize = (9.8f * textScale).sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        style = WingTelemetryTextStyle,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(end = 3.dp),
       )
       Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
       ) {
        if (isSpectated && localIsAlive && aliveSpectateTimer > 0f) {
         Text(
          text = String.format(Locale.US, "%.1fs", aliveSpectateTimer),
          color = Color(0xFF00F5D4),
          fontSize = (8.2f * textScale).sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          style = WingTelemetryTextStyle,
          maxLines = 1,
          modifier = Modifier.padding(end = 2.dp),
         )
        }
        Image(
         bitmap = resonanceIcon,
         contentDescription = "Teammate Resonance",
         filterQuality = FilterQuality.High,
         modifier = Modifier.size((10.5f * textScale).dp),
        )
        Text(
         text = "$liveRes",
         color = Color(0xFFFFD700),
         fontSize = (9.2f * textScale).sp,
         fontWeight = FontWeight.ExtraBold,
         fontFamily = FontFamily.Monospace,
         style = WingTelemetryTextStyle,
         maxLines = 1,
        )
       }
      }

      // Row 2: Ship Name + Ship Resonance (or down status)
      Row(
       modifier = Modifier.fillMaxWidth(),
       verticalAlignment = Alignment.CenterVertically,
       horizontalArrangement = Arrangement.SpaceBetween,
      ) {
       Text(
        text = ally.spec.name.uppercase(Locale.US),
        color = Color(0xFF94A3B8),
        fontSize = (8.8f * textScale).sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        style = WingTelemetryTextStyle,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(end = 3.dp),
       )
       if (isDown) {
        Text(
         text = if (ally.isInStasisBrig) "STASIS" else String.format(Locale.US, "%.0fs", ally.respawnTimer.coerceAtLeast(0f)),
         color = Color(0xFFFB7185),
         fontSize = (8.8f * textScale).sp,
         fontWeight = FontWeight.Bold,
         fontFamily = FontFamily.Monospace,
         style = WingTelemetryTextStyle,
         maxLines = 1,
        )
       } else {
        Row(
         verticalAlignment = Alignment.CenterVertically,
         horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
         Image(
          bitmap = resonanceIcon,
          contentDescription = "Teammate Ship Resonance",
          filterQuality = FilterQuality.High,
          modifier = Modifier.size((10.5f * textScale).dp),
         )
         Text(
          text = "$shipRes",
          color = Color(0xFF7DD3FC),
          fontSize = (9.2f * textScale).sp,
          fontWeight = FontWeight.ExtraBold,
          fontFamily = FontFamily.Monospace,
          style = WingTelemetryTextStyle,
          maxLines = 1,
         )
        }
       }
      }

      // Row 3: Horizontal Flux Bar
      Box(
       modifier =
        Modifier.fillMaxWidth()
         .height(5.5.dp)
         .clip(RoundedCornerShape(3.dp))
         .background(Color(0xFF152236)),
      ) {
       Box(
        modifier =
         Modifier.fillMaxWidth(allyFluxPct)
          .height(5.5.dp)
          .background(fluxBarColor, RoundedCornerShape(3.dp)),
       )
      }
     }
    }
   }
  }
 }
}

@Composable
private fun SymmetricBottomConsoleLayout(
 engine: RiftGameEngine,
 uiUnlocked: Boolean,
 frameTick: Int,
 rootScreenSize: IntSize,
 isRadarExpanded: Boolean,
 radarExpandScale: Float,
 onToggleRadarExpand: () -> Unit,
 modifier: Modifier = Modifier,
) {
 val hideMinimap = RiftCalibrationState.minimapHidden && !uiUnlocked
 if (hideMinimap) return
 Box(modifier = modifier, contentAlignment = Alignment.Center) {
  CircularRadarMinimap(
   engine = engine,
   frameTick = frameTick,
   rootScreenSize = rootScreenSize,
   isExpanded = isRadarExpanded,
   expandScale = radarExpandScale,
   onToggleExpand = onToggleRadarExpand,
   uiUnlocked = uiUnlocked,
  )
 }
}

@Composable
private fun CircularRadarMinimap(
 engine: RiftGameEngine,
 frameTick: Int,
 rootScreenSize: IntSize,
 isExpanded: Boolean,
 expandScale: Float,
 onToggleExpand: () -> Unit,
 uiUnlocked: Boolean = false,
) {
 var panOffsetX by remember { mutableFloatStateOf(0f) }
 var panOffsetY by remember { mutableFloatStateOf(0f) }
 LaunchedEffect(isExpanded) {
  if (!isExpanded) {
   panOffsetX = 0f
   panOffsetY = 0f
  }
 }
 val trianglePath = remember { Path() }
 var radarCenterOnScreen by remember { mutableStateOf(Offset(960f, 980f)) }

 val normX = if (rootScreenSize.width > 0) (radarCenterOnScreen.x / rootScreenSize.width.toFloat()).coerceIn(0f, 1f) else 0.5f
 val normY = if (rootScreenSize.height > 0) (radarCenterOnScreen.y / rootScreenSize.height.toFloat()).coerceIn(0f, 1f) else 1.0f
 val intelligentPivotX = when { normX < 0.28f -> 0.0f; normX > 0.72f -> 1.0f; else -> normX }
 val intelligentPivotY = when { normY > 0.65f -> 1.0f; normY < 0.35f -> 0.0f; else -> normY }

 var continuousFrameNanos by remember { mutableLongStateOf(0L) }
 LaunchedEffect(Unit) { while (true) { withFrameNanos { continuousFrameNanos = it } } }
 val innerClipPath = remember { Path() }
 val fluxAgslShader = remember {
  if (Build.VERSION.SDK_INT >= 33) {
   runCatching { RuntimeShader(MINIMAP_FLUX_PLASMA_AGSL) }.getOrNull()
  } else null
 }

 val highlightSharedFluxRing =
  engine.currentPracticeTutorialStep() == PracticeTutorialStep.FIRING_AND_SHARED_FLUX && !uiUnlocked
 val fluxHighlightPhaseRad = ((System.currentTimeMillis() % 6283L) / 1000f)

 Box(
  modifier = Modifier.zIndex(if (isExpanded || expandScale > 1.02f) 35f else 2f).size(132.dp)
   .onGloballyPositioned { coords ->
    val pos = coords.positionInRoot()
    radarCenterOnScreen = Offset(pos.x + coords.size.width * 0.5f, pos.y + coords.size.height * 0.5f)
   }
   .graphicsLayer {
    scaleX = expandScale; scaleY = expandScale
    transformOrigin = TransformOrigin(intelligentPivotX, intelligentPivotY)
   }
   .goldenRiftTutorialHighlight(
    active = highlightSharedFluxRing,
    phaseRad = fluxHighlightPhaseRad,
    isCircle = true,
   )
   .wysiwygUnlockOutline(enabled = uiUnlocked, isCircle = true)
   .then(
    if (!uiUnlocked) {
     Modifier.pointerInput(Unit) { detectTapGestures(onTap = { onToggleExpand() }) }
      .pointerInput(Unit) {
       detectDragGestures(
        onDragEnd = { panOffsetX = 0f; panOffsetY = 0f },
        onDragCancel = { panOffsetX = 0f; panOffsetY = 0f },
        onDrag = { change, dragAmount ->
         change.consume()
         panOffsetX = (panOffsetX + dragAmount.x).coerceIn(-24f, 24f)
         panOffsetY = (panOffsetY + dragAmount.y).coerceIn(-24f, 24f)
        },
       )
      }
    } else Modifier
   )
   .testTag("hud_circular_radar"),
 ) {
  Canvas(modifier = Modifier.fillMaxSize()) {
   val tickKeepAlive = frameTick.toLong() + continuousFrameNanos
   if (tickKeepAlive == Long.MIN_VALUE) return@Canvas
   val w = size.width; val h = size.height; val center = Offset(w * 0.5f, h * 0.5f)
   val outerBezelRadius = (min(w, h) * 0.5f - 1.5.dp.toPx()).coerceAtLeast(24f)
   val fluxRingRadius = (outerBezelRadius - 5.2.dp.toPx()).coerceAtLeast(20f)
   val playfieldRadius = (fluxRingRadius - 6.8.dp.toPx()).coerceAtLeast(14f)
   val maxBlipRadius = (playfieldRadius - 2.6.dp.toPx()).coerceAtLeast(8f)
   val radarScale = playfieldRadius / engine.arenaRadius.coerceAtLeast(1000f)

   fun clampToRadar(rawX: Float, rawY: Float): Offset {
    val dx = rawX - center.x; val dy = rawY - center.y; val dist = hypot(dx, dy)
    return if (dist <= maxBlipRadius || dist < 0.001f) Offset(rawX, rawY)
    else Offset(center.x + dx * (maxBlipRadius / dist), center.y + dy * (maxBlipRadius / dist))
   }
   fun worldToRadar(wx: Float, wy: Float): Offset = clampToRadar(
    center.x + panOffsetX + (wx - engine.arenaCenterX) * radarScale,
    center.y + panOffsetY + (wy - engine.arenaCenterY) * radarScale,
   )

   // Outer obsidian-glass bezel (eliminates bezel/tip clipping)
   drawCircle(Color(0xE8030812), outerBezelRadius, center)
   drawCircle(Color(0x4438BDF8), outerBezelRadius, center, style = Stroke(width = 1.0.dp.toPx()))

   // Inner 1:1 circular playfield scope
   drawCircle(if (isExpanded) Color(0xF5040B16) else Color(0xCC040B16), playfieldRadius, center)
   innerClipPath.reset()
   innerClipPath.addOval(Rect(center.x - playfieldRadius, center.y - playfieldRadius, center.x + playfieldRadius, center.y + playfieldRadius))

   val nowMs = System.currentTimeMillis()
   val pulsePhase = ((nowMs % 1200L) / 1200f)
   val goldPulse = 0.5f + 0.5f * sin(((nowMs % 640L) / 640f) * 6.28318f)
   val p = engine.localPlayer

   clipPath(innerClipPath) {
    val arenaCenterOnRadar = Offset(center.x + panOffsetX, center.y + panOffsetY)
    drawCircle(Color(0x2238BDF8), playfieldRadius * 0.55f, arenaCenterOnRadar, style = Stroke(width = 1.0f))
    drawLine(Color(0x1838BDF8), Offset(arenaCenterOnRadar.x - playfieldRadius, arenaCenterOnRadar.y), Offset(arenaCenterOnRadar.x + playfieldRadius, arenaCenterOnRadar.y), 1f)
    drawLine(Color(0x1838BDF8), Offset(arenaCenterOnRadar.x, arenaCenterOnRadar.y - playfieldRadius), Offset(arenaCenterOnRadar.x, arenaCenterOnRadar.y + playfieldRadius), 1f)

    if (engine.hasActiveSafeZone()) {
     val szCenter = Offset(
      center.x + panOffsetX + (4000f - engine.arenaCenterX) * radarScale,
      center.y + panOffsetY + (4000f - engine.arenaCenterY) * radarScale,
     )
     val szRadius = ((engine.safeZone.width() * 0.5f) * RiftCalibrationState.safeZoneScale * radarScale).coerceAtLeast(3.2f)
     drawCircle(Color(0x2600F5D4), szRadius, szCenter)
     drawCircle(Color(0xAA00F5D4), szRadius, szCenter, style = Stroke(width = 1.2f))
    }

    // High-signal mode objectives only (walls, supply pods, anomalies, bricks, Flux zones, decoys omitted for radar clarity)
    if (engine.isStasisBreachRulesActive()) {
     drawCircle(Color(0xFF38BDF8), 4.2f, worldToRadar(engine.westBrigReactorX, engine.westBrigReactorY), style = Stroke(1.3f))
     drawCircle(Color(0xFFF43F5E), 4.2f, worldToRadar(engine.eastBrigReactorX, engine.eastBrigReactorY), style = Stroke(1.3f))
    } else if (engine.isRiftControlRulesActive()) {
     val aCol = when (engine.riftAlphaLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
     val cCol = when (engine.riftCenterLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFFFACC15) }
     val oCol = when (engine.riftOmegaLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
     drawCircle(aCol, 4.6f, worldToRadar(engine.riftAlphaX, engine.riftAlphaY), style = Stroke(1.5f))
     drawCircle(cCol, 5.0f, worldToRadar(engine.riftCenterX, engine.riftCenterY), style = Stroke(1.5f))
     drawCircle(oCol, 4.6f, worldToRadar(engine.riftOmegaX, engine.riftOmegaY), style = Stroke(1.5f))
    } else if (engine.isFractureRulesActive()) {
     val centerCol = when (engine.fractureHolderFreq) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
     val centerR = (engine.fractureCenterRadius * radarScale).coerceAtLeast(4.5f)
     drawCircle(centerCol.copy(alpha = 0.22f), centerR, worldToRadar(engine.arenaCenterX, engine.arenaCenterY))
     drawCircle(centerCol, centerR, worldToRadar(engine.arenaCenterX, engine.arenaCenterY), style = Stroke(1.4f))
     drawCircle(Color(0xFF00F5D4), 4.4f, worldToRadar(engine.fractureWestCapacitorX, engine.fractureWestCapacitorY), style = Stroke(1.5f))
     drawCircle(Color(0xFFF43F5E), 4.4f, worldToRadar(engine.fractureEastCapacitorX, engine.fractureEastCapacitorY), style = Stroke(1.5f))
    } else if (engine.isRiftIgnitionRulesActive()) {
     val pivPt = worldToRadar(engine.ignitionPivotX, engine.ignitionPivotY)
     val outerRadPx = (engine.ignitionOuterRingRadius * radarScale).coerceAtLeast(6f)
     val innerRadPx = (engine.ignitionInnerRingRadius * radarScale).coerceAtLeast(3.5f)
     val stepDeg = 360f / engine.ignitionRingGapCount.toFloat()
     val outerSweep = stepDeg - engine.ignitionOuterRingGapDeg
     val innerSweep = stepDeg - engine.ignitionInnerRingGapDeg
     for (k in 0 until engine.ignitionRingGapCount) {
      drawArc(
       color = Color(0xAA38BDF8),
       startAngle = engine.ignitionOuterRingAngleDeg + k * stepDeg + engine.ignitionOuterRingGapDeg * 0.5f,
       sweepAngle = outerSweep,
       useCenter = false,
       topLeft = Offset(pivPt.x - outerRadPx, pivPt.y - outerRadPx),
       size = Size(outerRadPx * 2f, outerRadPx * 2f),
       style = Stroke(width = 1.4f),
      )
      drawArc(
       color = Color(0xAA00F5D4),
       startAngle = engine.ignitionInnerRingAngleDeg + k * stepDeg + engine.ignitionInnerRingGapDeg * 0.5f,
       sweepAngle = innerSweep,
       useCenter = false,
       topLeft = Offset(pivPt.x - innerRadPx, pivPt.y - innerRadPx),
       size = Size(innerRadPx * 2f, innerRadPx * 2f),
       style = Stroke(width = 1.4f),
      )
     }
     drawCircle(Color(0xFF00F5D4), 4.4f, pivPt, style = Stroke(1.4f))
     val padPt = worldToRadar(engine.ignitionStartPadX, engine.ignitionStartPadY)
     drawCircle(Color(0x88FACC15), 3.0f, padPt, style = Stroke(1.0f))
     val corePt = worldToRadar(engine.ignitionCoreX, engine.ignitionCoreY)
     drawCircle(Color(0xFFFFD700), 3.8f, corePt)
     drawCircle(Color.White, 3.8f, corePt, style = Stroke(1.0f))
    }

    if (engine.isFluxCoreRulesActive() && engine.fluxCoreCarrierEntityId.isEmpty()) {
     val orbPt = worldToRadar(engine.fluxCoreOrb.x, engine.fluxCoreOrb.y)
     val orbHaloR = 4.4f + 4.8f * goldPulse
     drawCircle(Color(0xFFFACC15).copy(alpha = (0.85f - 0.50f * goldPulse).coerceIn(0.25f, 0.90f)), orbHaloR, orbPt, style = Stroke(1.5f))
     drawCircle(Color(0xFFFFD700), 4.4f, orbPt)
     drawCircle(Color.White, 4.4f, orbPt, style = Stroke(1.1f))
    }

    val radarShips = if (engine.hasJoinedMatch) engine.ships else listOf(p)
    val liveSpectateId = RiftCalibrationState.activeLiveSpectateShipId
    for (s in radarShips) {
     if (s.respawnTimer > 0f) continue
     val isFriendly = engine.areAllied(p, s)
     val isBallCarrier = engine.hasJoinedMatch && engine.isFluxCoreRulesActive() &&
      (s.id == engine.fluxCoreCarrierEntityId || (engine.fluxCoreOrb.carrierShipId != -1 && s.shipId == engine.fluxCoreOrb.carrierShipId))
     if (s.isCloaked && !isFriendly && !s.isLocalPlayer && !isBallCarrier) continue

     val pt = worldToRadar(s.x, s.y)
     val sx = pt.x; val sy = pt.y
     if (isBallCarrier) {
      // 2x pulsing Gold Flux Core carrier beacon
      val carrierHaloR = 6.2f + 5.8f * goldPulse
      drawCircle(Color(0xFFFACC15).copy(alpha = (0.92f - 0.52f * goldPulse).coerceIn(0.30f, 0.95f)), carrierHaloR, pt, style = Stroke(1.8f))
      drawCircle(lerp(Color(0xFFFFD700), Color(0xFFFACC15), goldPulse), 6.2f, pt)
      drawCircle(Color.White, 6.2f, pt, style = Stroke(1.25f))
      continue
     }

     if (!engine.isFluxCoreRulesActive() && s.bounty >= RiftGameEngine.HVT_BOUNTY_THRESHOLD) {
      val pingR = 3.2f + pulsePhase * 6.5f
      drawCircle(Color(0xFFFFD700).copy(alpha = (1f - pulsePhase).coerceIn(0.20f, 0.90f)), pingR, pt, style = Stroke(1.3f))
     }

     if (s.isLocalPlayer) {
      val r = 4.2f; val a = s.angle
      trianglePath.reset()
      trianglePath.moveTo(sx + cos(a) * r, sy + sin(a) * r)
      trianglePath.lineTo(sx + cos(a + 2.4f) * r * 0.85f, sy + sin(a + 2.4f) * r * 0.85f)
      trianglePath.lineTo(sx + cos(a - 2.4f) * r * 0.85f, sy + sin(a - 2.4f) * r * 0.85f)
      trianglePath.close()
      drawPath(trianglePath, if (s.isCloaked) Color(0xFFD8B4FE) else Color.White)
     } else {
      val isSpectatedTarget =
       (liveSpectateId.isNotEmpty() && s.id == liveSpectateId) ||
        (engine.isActivelySpectatingTeammates() && s.id == engine.spectatingTargetShipId)
      val dotFill = when { isSpectatedTarget -> Color(0xFF00F5D4); isFriendly -> Color(0xFF3B82F6); else -> Color(0xFFEF4444) }
      val dotRadius = when { isSpectatedTarget -> 4.0f; s.isHuman -> 3.0f; else -> 2.2f }
      drawCircle(dotFill, dotRadius, pt)
      if (s.isHuman || isSpectatedTarget) drawCircle(Color.White, dotRadius, pt, style = Stroke(if (isSpectatedTarget) 1.3f else 1.0f))
     }
    }
   }

   drawCircle(Color(0x6638BDF8), playfieldRadius, center, style = Stroke(width = 1.1.dp.toPx()))

   // 3D AGSL Swirling Plasma Flux Ring wrapping the Circular Minimap
   val fluxPct = (p.flux / p.maxFlux.coerceAtLeast(1f)).coerceIn(0f, 1f)
   val critFlash = if (fluxPct < 0.20f || p.isIdleDraining) 0.38f + 0.62f * (0.5f + 0.5f * sin((nowMs % 320L) / 320f * 6.28318f)) else 1.0f
   val ringPrimary: Color
   val ringSecondary: Color
   when {
    p.isIdleDraining -> {
     ringPrimary = Color(0xFFEF4444).copy(alpha = critFlash)
     ringSecondary = Color(0xFFF97316).copy(alpha = critFlash)
    }
    fluxPct >= 0.50f -> {
     val t = ((fluxPct - 0.50f) / 0.50f).coerceIn(0f, 1f)
     // Primary: Amber (#F59E0B) -> Emerald Green (#10B981)
     val pr = (245f + (16f - 245f) * t) / 255f
     val pg = (158f + (185f - 158f) * t) / 255f
     val pb = (11f + (129f - 11f) * t) / 255f
     // Secondary highlight: Amber-Orange (#FBBF24) -> Bright Mint-Cyan (#00F5D4)
     val sr = (251f + (0f - 251f) * t) / 255f
     val sg = (191f + (245f - 191f) * t) / 255f
     val sb = (36f + (212f - 36f) * t) / 255f
     ringPrimary = Color(red = pr, green = pg, blue = pb, alpha = critFlash)
     ringSecondary = Color(red = sr, green = sg, blue = sb, alpha = critFlash)
    }
    else -> {
     val t = (fluxPct / 0.50f).coerceIn(0f, 1f)
     // Primary: Crimson Red (#EF4444) -> Amber (#F59E0B)
     val pr = (239f + (245f - 239f) * t) / 255f
     val pg = (68f + (158f - 68f) * t) / 255f
     val pb = (68f + (11f - 68f) * t) / 255f
     // Secondary highlight: Orange-Coral (#F97316) -> Gold-Amber (#FBBF24)
     val sr = (249f + (251f - 249f) * t) / 255f
     val sg = (115f + (191f - 115f) * t) / 255f
     val sb = (22f + (36f - 22f) * t) / 255f
     ringPrimary = Color(red = pr, green = pg, blue = pb, alpha = critFlash)
     ringSecondary = Color(red = sr, green = sg, blue = sb, alpha = critFlash)
    }
   }

   val trackStrokeW = 5.0.dp.toPx()
   val arcStrokeW = 4.6.dp.toPx()
   val arcTopLeft = Offset(center.x - fluxRingRadius, center.y - fluxRingRadius)
   val arcSize = Size(fluxRingRadius * 2f, fluxRingRadius * 2f)
   drawCircle(Color(0xBF071120), fluxRingRadius, center, style = Stroke(width = trackStrokeW))
   for (tick in 0 until 12) {
    val tickRad = Math.toRadians(-90.0 + tick * 30.0)
    val rIn = fluxRingRadius - trackStrokeW * 0.48f; val rOut = fluxRingRadius + trackStrokeW * 0.48f
    drawLine(Color(0x5538BDF8), Offset(center.x + rIn * cos(tickRad).toFloat(), center.y + rIn * sin(tickRad).toFloat()), Offset(center.x + rOut * cos(tickRad).toFloat(), center.y + rOut * sin(tickRad).toFloat()), 0.9.dp.toPx())
   }

   if (fluxPct > 0.005f) {
    val sweepDeg = 360f * fluxPct
    drawArc(ringPrimary.copy(alpha = 0.24f), -90f, sweepDeg, false, arcTopLeft, arcSize, style = Stroke(width = arcStrokeW * 1.75f, cap = StrokeCap.Round))
    var drewAgslRing = false
    if (Build.VERSION.SDK_INT >= 33 && fluxAgslShader != null) {
     val timeSec = ((nowMs % 60000L) / 1000f)
     drewAgslRing = runCatching {
      fluxAgslShader.setFloatUniform("uRes", w, h)
      fluxAgslShader.setFloatUniform("uTime", timeSec)
      fluxAgslShader.setFloatUniform("uSweepFrac", fluxPct.coerceIn(0f, 1f))
      fluxAgslShader.setFloatUniform("uRIn", fluxRingRadius - arcStrokeW * 0.56f)
      fluxAgslShader.setFloatUniform("uROut", fluxRingRadius + arcStrokeW * 0.56f)
      fluxAgslShader.setFloatUniform("uColA", ringSecondary.red, ringSecondary.green, ringSecondary.blue)
      fluxAgslShader.setFloatUniform("uColB", ringPrimary.red, ringPrimary.green, ringPrimary.blue)
      drawRect(brush = ShaderBrush(fluxAgslShader), topLeft = Offset.Zero, size = Size(w, h), alpha = critFlash)
      true
     }.getOrDefault(false)
    }
    if (!drewAgslRing) {
     drawArc(ringSecondary, -90f, sweepDeg, false, arcTopLeft, arcSize, style = Stroke(width = arcStrokeW, cap = StrokeCap.Round))
     drawArc(ringPrimary, -90f, sweepDeg, false, arcTopLeft, arcSize, style = Stroke(width = arcStrokeW * 0.58f, cap = StrokeCap.Round))
    }

    val tipRad = Math.toRadians(-90.0 + sweepDeg.toDouble())
    val tipCenter = Offset(center.x + fluxRingRadius * cos(tipRad).toFloat(), center.y + fluxRingRadius * sin(tipRad).toFloat())
    val tipSpinDeg = ((nowMs % 1800L) / 1800f) * 360f
    val tipPulse = 0.90f + 0.14f * sin((nowMs % 900L) / 900f * 6.283185f)
    val symR = 4.8.dp.toPx() * tipPulse
    drawCircle(ringPrimary.copy(alpha = 0.34f), symR * 1.32f, tipCenter)
    drawCircle(Color(0xF0050E1D), symR * 0.96f, tipCenter)
    drawCircle(ringSecondary.copy(alpha = 0.72f), symR * 0.94f, tipCenter, style = Stroke(0.85.dp.toPx()))
    val outerArcR = symR * 0.82f
    val innerArcR = symR * 0.56f
    for (i in 0 until 3) {
     val baseDeg = tipSpinDeg + i * 120f
     drawArc(
      color = ringSecondary,
      startAngle = baseDeg,
      sweepAngle = 82f,
      useCenter = false,
      topLeft = Offset(tipCenter.x - outerArcR, tipCenter.y - outerArcR),
      size = Size(outerArcR * 2f, outerArcR * 2f),
      style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round),
     )
     drawArc(
      color = ringPrimary,
      startAngle = baseDeg + 8f,
      sweepAngle = 68f,
      useCenter = false,
      topLeft = Offset(tipCenter.x - outerArcR, tipCenter.y - outerArcR),
      size = Size(outerArcR * 2f, outerArcR * 2f),
      style = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round),
     )
     drawArc(
      color = Color.White.copy(alpha = 0.88f),
      startAngle = -tipSpinDeg * 0.85f + i * 120f + 22f,
      sweepAngle = 54f,
      useCenter = false,
      topLeft = Offset(tipCenter.x - innerArcR, tipCenter.y - innerArcR),
      size = Size(innerArcR * 2f, innerArcR * 2f),
      style = Stroke(width = 0.75.dp.toPx(), cap = StrokeCap.Round),
     )
    }
    drawCircle(ringPrimary, 1.85.dp.toPx(), tipCenter)
    drawCircle(Color.White, 1.15.dp.toPx(), tipCenter)
   }
  }

  val playerFluxPct = (engine.localPlayer.flux / engine.localPlayer.maxFlux.coerceAtLeast(1f)).coerceIn(0f, 1f)
  val badgeColor = when {
   engine.localPlayer.isIdleDraining || playerFluxPct < 0.20f -> Color(0xFFEF4444)
   playerFluxPct >= 0.70f -> Color(0xFF00F5D4)
   playerFluxPct >= 0.35f -> Color(0xFF38BDF8)
   else -> Color(0xFFF59E0B)
  }
  Box(
   modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp).clip(RoundedCornerShape(6.dp))
    .background(Color(0xF2040B16)).border(1.dp, badgeColor.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
    .padding(horizontal = 5.dp, vertical = 1.dp),
   contentAlignment = Alignment.Center,
  ) {
   Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
    FluxEmblem(sizeDp = 9.5.dp)
    Text("${engine.localPlayer.flux.roundToInt()}", color = badgeColor, fontSize = 7.0.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, style = CompactCircleTextStyle, maxLines = 1)
   }
  }
 }
}

@Composable
private fun UnifiedThreeRingCockpitButton(
 title: String,
 sub: String,
 strokeColor: Color,
 fillColor: Color,
 subColor: Color,
 borderWeight: Float = 1.0f,
 sizeDp: Dp = 50.dp,
 iconBuffType: Int = -1,
 iconEnabled: Boolean = true,
 isBrakeIcon: Boolean = false,
 modifier: Modifier = Modifier,
) {
 Box(modifier = modifier.size(sizeDp), contentAlignment = Alignment.Center) {
  Canvas(modifier = Modifier.fillMaxSize()) {
   val cx = size.width * 0.5f; val cy = size.height * 0.5f; val r = size.minDimension * 0.47f
   drawCircle(Color(0xEB070F1E), r * 1.05f, Offset(cx, cy))
   drawCircle(strokeColor, r, Offset(cx, cy), style = Stroke(width = (2.0f * borderWeight).dp.toPx()))
   for (tick in 0 until 4) {
    val a = tick * (Math.PI.toFloat() * 0.5f)
    drawLine(strokeColor, Offset(cx + cos(a) * (r * 0.88f), cy + sin(a) * (r * 0.88f)), Offset(cx + cos(a) * (r * 1.03f), cy + sin(a) * (r * 1.03f)), 1.3.dp.toPx(), StrokeCap.Round)
   }
   drawCircle(fillColor, r * 0.86f, Offset(cx, cy))
   drawCircle(Color.White.copy(alpha = 0.55f), r * 0.82f, Offset(cx, cy), style = Stroke(width = 1.0.dp.toPx()))
   val specR = r * 0.74f
   drawArc(Color.White.copy(alpha = 0.45f), 205f, 130f, false, Offset(cx - specR, cy - specR), Size(specR * 2f, specR * 2f), style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))
   if (isBrakeIcon) {
    val iconCy = cy - r * 0.14f
    val chevW = r * 0.34f
    val chevH = r * 0.28f
    val strokeW = 2.2.dp.toPx()
    val chevronColor = if (sub == "ACTIVE") Color(0xFFFEF08A) else Color(0xFFE0F2FE)
    // Retro-thruster twin reverse chevrons + arrestor bar
    drawLine(chevronColor, Offset(cx - chevW, iconCy - chevH), Offset(cx, iconCy - chevH * 0.12f), strokeW, StrokeCap.Round)
    drawLine(chevronColor, Offset(cx + chevW, iconCy - chevH), Offset(cx, iconCy - chevH * 0.12f), strokeW, StrokeCap.Round)
    drawLine(strokeColor, Offset(cx - chevW * 0.85f, iconCy + chevH * 0.10f), Offset(cx, iconCy + chevH * 0.86f), strokeW, StrokeCap.Round)
    drawLine(strokeColor, Offset(cx + chevW * 0.85f, iconCy + chevH * 0.10f), Offset(cx, iconCy + chevH * 0.86f), strokeW, StrokeCap.Round)
    drawLine(chevronColor.copy(alpha = 0.9f), Offset(cx - chevW * 0.78f, iconCy + chevH * 1.08f), Offset(cx + chevW * 0.78f, iconCy + chevH * 1.08f), 1.8.dp.toPx(), StrokeCap.Round)
   }
  }
  if (iconBuffType >= 0) {
   val iconBmp =
    remember(iconBuffType, RiftVisualForgeState.visualRevision, RiftSpriteBaker.spriteVisualRevision) {
     RiftSpriteBaker.getBuffIconBitmap(iconBuffType).asImageBitmap()
    }
   Image(
    bitmap = iconBmp,
    contentDescription = title,
    filterQuality = FilterQuality.High,
    modifier =
     Modifier.size(sizeDp * 0.58f)
      .offset(y = (-4).dp)
      .graphicsLayer { alpha = if (iconEnabled) 0.96f else 0.45f },
   )
  } else if (!isBrakeIcon) {
   Text(title, color = Color.White, fontSize = 8.0.sp, fontWeight = FontWeight.Black, style = CompactCircleTextStyle, maxLines = 1, modifier = Modifier.offset(y = (-6).dp))
  }
  Box(
   modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-2).dp).clip(RoundedCornerShape(5.dp))
    .background(Color(0xF0040A16)).border(1.dp, strokeColor, RoundedCornerShape(5.dp)).padding(horizontal = 5.dp, vertical = 1.dp),
   contentAlignment = Alignment.Center,
  ) { Text(sub, color = subColor, fontSize = 6.8.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, style = CompactCircleTextStyle, maxLines = 1) }
 }
}

@Composable
private fun KillFeedRow(entry: KillFeedEntry, alpha: Float) {
 val cleanKillerTag = entry.killerTag.trim().uppercase(Locale.US).takeIf {
  it.isNotEmpty() && it !in RiftGameEngine.LEGACY_FOUNDRY_TAGS && it !in setOf("GUEST", "FREE", "UNAFFILIATED", "NONE", "SOLO")
 } ?: ""
 val cleanVictimTag = entry.victimTag.trim().uppercase(Locale.US).takeIf {
  it.isNotEmpty() && it !in RiftGameEngine.LEGACY_FOUNDRY_TAGS && it !in setOf("GUEST", "FREE", "UNAFFILIATED", "NONE", "SOLO")
 } ?: ""
 val killerDisplay = if (cleanKillerTag.isNotEmpty()) "[$cleanKillerTag] ${entry.killerName}" else entry.killerName
 val victimDisplay = if (cleanVictimTag.isNotEmpty()) "[$cleanVictimTag] ${entry.victimName}" else entry.victimName
 val isHighBountyShutdown = entry.victimBounty > 1000
 val rowDropShadow = if (isHighBountyShutdown) Shadow(Color(0xFFF59E0B).copy(alpha = alpha), Offset(0f, 1f), 8f) else Shadow(Color(0xF2000000).copy(alpha = alpha), Offset(0f, 1.5f), 3.5f)
 val rowTextStyle = TextStyle(lineHeight = 13.sp, shadow = rowDropShadow)
 val killerColor = (when { isHighBountyShutdown -> Color(0xFFFEF08A); entry.killerIsLocal -> Color(0xFF38BDF8); entry.killerIsAllied -> Color(0xFF60A5FA); else -> Color(0xFFF87171) }).copy(alpha = alpha)
 val victimColor = (when { isHighBountyShutdown -> Color(0xFFF59E0B); entry.victimIsLocal -> Color(0xFF38BDF8); entry.victimIsAllied -> Color(0xFF60A5FA); else -> Color(0xFFF87171) }).copy(alpha = alpha)
 val bountyColor = (when { isHighBountyShutdown -> Color(0xFFF59E0B); entry.wasHvt -> Color(0xFFFFD700); else -> Color(0xFFFACC15) }).copy(alpha = alpha)

 Row(modifier = Modifier.fillMaxWidth().padding(top = 1.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.5.dp)) {
  Text(killerDisplay, color = killerColor, fontSize = 8.8.sp, fontWeight = FontWeight.ExtraBold, style = rowTextStyle, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
  Text(">>", color = (if (isHighBountyShutdown) Color(0xFFF59E0B) else Color(0xFFCBD5E1)).copy(alpha = 0.85f * alpha), fontSize = 8.4.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, style = rowTextStyle)
  Text(victimDisplay, color = victimColor, fontSize = 9.2.sp, fontWeight = FontWeight.ExtraBold, style = rowTextStyle, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
  val feedResonanceBmp =
   remember(RiftVisualForgeState.visualRevision, RiftSpriteBaker.spriteVisualRevision) {
    RiftSpriteBaker.resonanceIconBitmap.asImageBitmap()
   }
  Image(
   bitmap = feedResonanceBmp,
   contentDescription = "Resonance",
   filterQuality = FilterQuality.High,
   modifier = Modifier.size(11.dp).graphicsLayer { this.alpha = alpha },
  )
  Text("${entry.victimBounty}", color = bountyColor, fontSize = 9.2.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, style = rowTextStyle, maxLines = 1)
 }
}

data class PermanentUpgradeSlot(
 val iconType: Int,
 val label: String,
 val valueText: String,
 val isActive: Boolean,
 val accentColor: Color,
)

@Composable
private fun ActivePowerupsDock(
 player: ShipEntity,
 buffVersion: Int,
 frameTick: Int,
 textScale: Float,
 uiUnlocked: Boolean,
 buffRec: VisualElementRecipe = RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_BUFF_STRIP),
) {
 val liveReadTick = frameTick + buffVersion
 if (liveReadTick < Int.MIN_VALUE) return

 // Collect ONLY static/persistent ship buffs & enhancers (strictly omitting ephemeral attack abilities and Surge)
 val slots = buildList {
  if (player.multiShotCharges > 0) {
   add(PermanentUpgradeSlot(10, "MULTI", "x${player.multiShotCharges}", true, Color(0xFFFACC15)))
  }
  if (player.hasBouncingBulletsUpgrade) {
   add(PermanentUpgradeSlot(9, "BOUNCE", "+1", true, Color(0xFFA855F7)))
  }
  if (player.speedOverchargeStacks > 0) {
   add(PermanentUpgradeSlot(-10, "OVERCLOCK", "x${player.speedOverchargeStacks}", true, Color(0xFF38BDF8)))
  }
  if (player.damageShieldStacks > 0) {
   add(PermanentUpgradeSlot(19, "AEGIS", "x${player.damageShieldStacks}", true, Color(0xFFFACC15)))
  }
  if (player.pickupMagnetStacks > 0) {
   add(PermanentUpgradeSlot(18, "MAGNET", "x${player.pickupMagnetStacks}", true, Color(0xFF38BDF8)))
  }
  if (player.thrustOverchargeStacks > 0) {
   add(PermanentUpgradeSlot(-11, "THRUST", "x${player.thrustOverchargeStacks}", true, Color(0xFFF59E0B)))
  }
  if (player.turnOverchargeStacks > 0) {
   add(PermanentUpgradeSlot(-13, "AGILITY", "x${player.turnOverchargeStacks}", true, Color(0xFFEC4899)))
  }
  if (player.maxFluxOverchargeStacks > 0) {
   add(PermanentUpgradeSlot(-14, "MAX FLUX", "x${player.maxFluxOverchargeStacks}", true, Color(0xFF00F5D4)))
  }
  if (player.rechargeOverchargeStacks > 0) {
   add(PermanentUpgradeSlot(-12, "RECHARGE", "x${player.rechargeOverchargeStacks}", true, Color(0xFF10B981)))
  }
  if (player.empTimer > 0f) {
   val empIcon = RiftCodex.BUFF_REGISTRY["EMP_PULSE"]?.buffTypeIndex ?: 11
   add(PermanentUpgradeSlot(empIcon, "EMP LOCK", "", true, Color(0xFFC084FC)))
  }
 }

 if (slots.isEmpty()) return

 val pillBg =
  if (buffRec.isFactoryDefault) Color(0xD407101E)
  else Color(buffRec.primaryColorInt).copy(alpha = buffRec.surfaceOpacity.coerceIn(0.30f, 0.92f))
 val containerBorderColor =
  if (buffRec.isFactoryDefault) Color(0x8838BDF8)
  else Color(buffRec.trimColorInt).copy(alpha = 0.72f)

 // Single unified translucent obsidian glass container pill holding all active static buffs
 Row(
  modifier = Modifier.wrapContentSize()
   .height(26.dp)
   .clip(RoundedCornerShape(13.dp))
   .background(pillBg)
   .border((0.9f * buffRec.borderWeight).dp, containerBorderColor, RoundedCornerShape(13.dp))
   .wysiwygUnlockOutline(enabled = uiUnlocked, cornerRadius = 13.dp)
   .padding(horizontal = 9.dp)
   .testTag("hud_static_buffs_single_pill"),
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.spacedBy(6.dp),
 ) {
  slots.forEachIndexed { index, slot ->
   if (index > 0) {
    Box(
     modifier = Modifier.width(1.dp).height(14.dp).background(Color(0x4438BDF8)),
    )
   }
   PermanentUpgradeBadge(
    slot = slot,
    textScale = textScale,
   )
  }
 }
}

@Composable
private fun PermanentUpgradeBadge(
 slot: PermanentUpgradeSlot,
 textScale: Float,
) {
 val spriteRev = RiftSpriteBaker.spriteVisualRevision
 val bmp = remember(slot.iconType, spriteRev) { RiftSpriteBaker.getBuffIconBitmap(slot.iconType).asImageBitmap() }
 val badgeText = if (slot.valueText.isNotBlank()) "${slot.label} ${slot.valueText}" else slot.label
 Row(
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.spacedBy(4.dp),
 ) {
  Box(modifier = Modifier.size(15.dp), contentAlignment = Alignment.Center) {
   if (slot.iconType == -14) {
    FluxEmblem(sizeDp = 13.dp)
   } else {
    Canvas(modifier = Modifier.size(15.dp)) {
     drawImage(bmp, IntOffset.Zero, IntSize(size.width.toInt(), size.height.toInt()), alpha = 1.0f)
    }
   }
  }
  Text(
   text = badgeText,
   color = slot.accentColor,
   fontSize = (9.8f * textScale.coerceIn(0.85f, 1.15f)).sp,
   fontWeight = FontWeight.Bold,
   fontFamily = FontFamily.Monospace,
   style = WingTelemetryTextStyle,
   maxLines = 1,
  )
 }
}

private val FLUX_BAR_CAPSULE_SHAPE = RoundedCornerShape(50)
private val FLUX_BAR_OBSIDIAN_BG = Color(0xEB050C18)
private val FLUX_BAR_SCRIM_COLOR = Color(0xA6030812)
private val FLUX_BAR_TICK_COLOR = Color(0x3D38BDF8)
private val FLUX_BAR_SPECULAR_COLOR = Color(0x38FFFFFF)

// Pre-allocated gradient brushes for zero per-frame allocations inside UnifiedBottomFluxBar Canvas
private val FLUX_BAR_BRUSH_CRIT_RIGHT = Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF97316)))
private val FLUX_BAR_BRUSH_WARN_RIGHT = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFEF4444)))
private val FLUX_BAR_BRUSH_MID_RIGHT = Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF10B981)))
private val FLUX_BAR_BRUSH_HIGH_RIGHT = Brush.horizontalGradient(listOf(Color(0xFF00F5D4), Color(0xFF38BDF8)))

@Composable
private fun UnifiedBottomFluxBar(
 flux: Float,
 maxFlux: Float,
 isIdleDraining: Boolean,
 isEmpLocked: Boolean,
 isUnderFire: Boolean,
 isFiring: Boolean,
 frameTick: Int,
 textScale: Float,
 modifier: Modifier = Modifier,
) {
 val safeMax = maxFlux.coerceAtLeast(1f)
 val fluxPct = (flux / safeMax).coerceIn(0f, 1f)
 val fluxInt = flux.roundToInt().coerceAtLeast(0)
 val maxFluxInt = safeMax.roundToInt().coerceAtLeast(1)
 val nowMs = System.currentTimeMillis()
 val isCritical = isIdleDraining || fluxPct < 0.20f
 val critPulse =
  if (isCritical) 0.48f + 0.52f * (0.5f + 0.5f * sin((nowMs % 320L) / 320f * 6.283185f))
  else 1.0f
 val rechargePulse =
  if (isEmpLocked || isUnderFire || isFiring) {
   0.46f + 0.54f * (0.5f + 0.5f * sin((nowMs % 420L) / 420f * 6.283185f))
  } else {
   1.0f
  }

 val fluxPrimaryColor =
  when {
   isCritical -> Color(0xFFEF4444)
   fluxPct < 0.35f -> Color(0xFFF59E0B)
   fluxPct < 0.70f -> Color(0xFF38BDF8)
   else -> Color(0xFF00F5D4)
  }
 val fillBrush =
  when {
   isCritical -> FLUX_BAR_BRUSH_CRIT_RIGHT
   fluxPct < 0.35f -> FLUX_BAR_BRUSH_WARN_RIGHT
   fluxPct < 0.70f -> FLUX_BAR_BRUSH_MID_RIGHT
   else -> FLUX_BAR_BRUSH_HIGH_RIGHT
  }
 val rechargePipColor =
  when {
   isIdleDraining -> Color(0xFFEF4444)
   isEmpLocked -> Color(0xFFC084FC)
   isUnderFire -> Color(0xFFFB7185)
   isFiring -> Color(0xFFF59E0B)
   else -> Color(0xFF10B981)
  }
 val borderColor =
  when {
   isCritical -> fluxPrimaryColor.copy(alpha = (0.95f * critPulse).coerceIn(0.45f, 1.0f))
   isEmpLocked || isUnderFire || isFiring ->
    lerp(fluxPrimaryColor, rechargePipColor, 0.38f * rechargePulse).copy(alpha = 0.88f)
   else -> fluxPrimaryColor.copy(alpha = 0.85f)
  }
 val barHeight = (18f * textScale).dp

 Box(
  modifier =
   modifier
    .width((276f * textScale).dp)
    .height(barHeight)
    .clip(FLUX_BAR_CAPSULE_SHAPE)
    .background(FLUX_BAR_OBSIDIAN_BG)
    .border(1.dp, borderColor, FLUX_BAR_CAPSULE_SHAPE),
  contentAlignment = Alignment.Center,
 ) {
  Canvas(modifier = Modifier.fillMaxSize()) {
   if (frameTick == Int.MIN_VALUE) return@Canvas
   val w = size.width
   val h = size.height
   if (w <= 1f || h <= 1f) return@Canvas

   // Subtle 25/50/75% capacitor scale ticks
   val tickStrokePx = 0.8.dp.toPx()
   drawLine(FLUX_BAR_TICK_COLOR, Offset(w * 0.25f, h * 0.20f), Offset(w * 0.25f, h * 0.80f), tickStrokePx)
   drawLine(FLUX_BAR_TICK_COLOR, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.86f), tickStrokePx)
   drawLine(FLUX_BAR_TICK_COLOR, Offset(w * 0.75f, h * 0.20f), Offset(w * 0.75f, h * 0.80f), tickStrokePx)

   // Unified Flux plasma fill growing smoothly left-to-right from 0%..100%
   val fillW = (w * fluxPct).coerceIn(0f, w)
   if (fillW > 0.5f) {
    val fillAlpha = if (isCritical) (0.76f * critPulse).coerceIn(0.35f, 0.92f) else 0.78f
    drawRect(
     brush = fillBrush,
     topLeft = Offset(0f, 0f),
     size = Size(fillW, h),
     alpha = fillAlpha,
    )
    // Specular glass highlight along top edge of filled bar
    drawRect(
     color = FLUX_BAR_SPECULAR_COLOR,
     topLeft = Offset(0f, 0f),
     size = Size(fillW, h * 0.34f),
    )
    // Bright moving plasma frontier tip
    drawLine(
     color = Color.White.copy(alpha = if (isCritical) critPulse else 0.85f),
     start = Offset(fillW, h * 0.12f),
     end = Offset(fillW, h * 0.88f),
     strokeWidth = 1.6.dp.toPx(),
    )
   }

   // Subtle centered contrast scrim behind numeric readout
   val scrimW = (w * 0.42f).coerceAtLeast(78.dp.toPx())
   drawRect(
    color = FLUX_BAR_SCRIM_COLOR,
    topLeft = Offset((w - scrimW) * 0.5f, 0f),
    size = Size(scrimW, h),
   )

   // 3-tier Combat Flux Recharge indicator pip anchored cleanly on right end
   val pipX = w - 7.dp.toPx()
   val pipY = h * 0.5f
   val pipAlpha = if (isIdleDraining) critPulse else rechargePulse
   drawCircle(
    color = rechargePipColor.copy(alpha = 0.28f * pipAlpha),
    radius = 4.2.dp.toPx(),
    center = Offset(pipX, pipY),
   )
   drawCircle(
    color = rechargePipColor.copy(alpha = (0.94f * pipAlpha).coerceIn(0.38f, 1.0f)),
    radius = 2.0.dp.toPx(),
    center = Offset(pipX, pipY),
   )
  }

  Row(
   verticalAlignment = Alignment.CenterVertically,
   horizontalArrangement = Arrangement.spacedBy((4.5f * textScale).dp),
  ) {
   FluxEmblem(sizeDp = (11.5f * textScale).dp)
   Text(
    text = "$fluxInt / $maxFluxInt",
    color = fluxPrimaryColor,
    fontSize = (9.8f * textScale).sp,
    fontWeight = FontWeight.Bold,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    maxLines = 1,
   )
  }
 }
}
