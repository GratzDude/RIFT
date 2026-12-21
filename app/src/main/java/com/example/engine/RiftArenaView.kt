package com.example.engine

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Typeface
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class StarPoint(
  val x: Float,
  val y: Float,
  val radius: Float,
  val parallax: Float,
  val color: Int,
  val hasHalo: Boolean,
)

private data class NebulaBlob(
  val x: Float,
  val y: Float,
  val radius: Float,
  val parallax: Float,
  val variant: Int,
)

private data class CelestialFeature(
  val x: Float,
  val y: Float,
  val radius: Float,
  val parallax: Float,
  val isSpiralGalaxy: Boolean,
  val alpha: Int,
)

private data class ParallaxDustBank(
  val x: Float,
  val y: Float,
  val rx: Float,
  val ry: Float,
  val rotDeg: Float,
  val parallax: Float,
  val color: Int,
  val alpha: Int,
)

private class ParallaxDeepAsteroid(
  val x: Float,
  val y: Float,
  val radius: Float,
  val parallax: Float,
  val baseRotRad: Float,
  val rotSpeedRadPerSec: Float,
  val fillColor: Int,
  val rimColor: Int,
  val vxNorm: FloatArray,
  val vyNorm: FloatArray,
)

private data class UtilityButtonSlot(
  val type: String,
  val title: String,
  val sub: String,
  val cx: Float,
  val cy: Float,
  val r: Float,
  val strokeColor: Int,
  val fillColor: Int,
  val enabled: Boolean,
  val iconBuffType: Int = -1,
)

class RiftArenaView(
  context: Context,
  val engine: RiftGameEngine,
  val onHudTelemetryTick: (fps: Int) -> Unit = {},
  val onGamepadCycleCameraZoom: (deltaSteps: Int) -> Unit = {},
  val onGamepadToggleHangar: () -> Unit = {},
  val onGamepadToggleCalibration: () -> Unit = {},
  val onGamepadOpenNexus: () -> Unit = {},
) : View(context) {

  companion object {
    internal const val TARGET_ASSIST_MAX_RANGE_PX = 2200f
    internal const val TARGET_ASSIST_AIM_CONE_RAD = 1.08f
    internal const val TARGET_ASSIST_MAX_INTERCEPT_SEC = 1.85f
    internal const val TARGET_ASSIST_MAX_TRACK_SPEED_PX = 1400f
    internal const val TARGET_ASSIST_MAX_LEAD_OFFSET_PX = 900f
    internal const val AUTHORED_NEBULA_BACKDROP_ALPHA = 218
    internal const val AUTHORED_NEBULA_HAZE_VEIL_ALPHA = 0

    internal fun computeOverwatchBaseScale(effectiveOverwatchR: Float, arenaRadius: Float): Float =
      ((effectiveOverwatchR * 0.910f) / arenaRadius.coerceAtLeast(1200f)).coerceAtLeast(0.0001f)

    /**
     * Mid-ground procedural dust ovals and asteroid polygon silhouettes only render in High
     * Graphics mode when no authored deep nebula backdrop is active, preventing faint polygon or
     * oval patches from floating over the seamless nebula artwork while keeping procedural fallback intact.
     */
    internal fun shouldRenderProceduralMidGroundPatches(
      lowGraphicsMode: Boolean,
      hasAuthoredDeepBackdrop: Boolean,
    ): Boolean = !lowGraphicsMode && !hasAuthoredDeepBackdrop

    internal fun computeAuthoredNebulaAlpha(backgroundBrightness: Float): Int {
      val b =
        if (backgroundBrightness.isFinite()) {
          backgroundBrightness.coerceIn(
            RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS,
            RiftCalibrationState.MAX_BACKGROUND_BRIGHTNESS,
          )
        } else {
          RiftCalibrationState.DEFAULT_BACKGROUND_BRIGHTNESS
        }
      return (b * AUTHORED_NEBULA_BACKDROP_ALPHA).roundToInt().coerceIn(48, AUTHORED_NEBULA_BACKDROP_ALPHA)
    }

    /**
     * Scales Fracture and Rift Ignition station artwork cleanly with Helm Background Brightness
     * while preserving a readable structural silhouette at minimum brightness (0.25f..1.0f -> 155..255).
     */
    internal fun computeStationBackdropAlpha(backgroundBrightness: Float): Int {
      val b =
        if (backgroundBrightness.isFinite()) {
          backgroundBrightness.coerceIn(
            RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS,
            RiftCalibrationState.MAX_BACKGROUND_BRIGHTNESS,
          )
        } else {
          RiftCalibrationState.DEFAULT_BACKGROUND_BRIGHTNESS
        }
      val norm =
        ((b - RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS) /
            (RiftCalibrationState.MAX_BACKGROUND_BRIGHTNESS - RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS))
          .coerceIn(0f, 1f)
      return (155f + norm * 100f).roundToInt().coerceIn(155, 255)
    }

    /**
     * Computes a restrained center contrast veil alpha over the authored deep-space nebula so ships,
     * projectiles, and active Rifts pop immediately without a cloudy or glossy wash over the backdrop.
     */
    internal fun computeSecondaryBackdropContrastAlpha(backgroundBrightness: Float): Int {
      val b =
        if (backgroundBrightness.isFinite()) {
          backgroundBrightness.coerceIn(
            RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS,
            RiftCalibrationState.MAX_BACKGROUND_BRIGHTNESS,
          )
        } else {
          RiftCalibrationState.DEFAULT_BACKGROUND_BRIGHTNESS
        }
      return ((0.76f - b * 0.28f) * 255f).roundToInt().coerceIn(96, 176)
    }

    /**
     * Zero-allocation quadratic intercept-time solver (`|r + v*t| = s*t`) clamped safely so
     * stationary, flipping, or warping ships never divide by zero, yield NaN, or snap wildly.
     */
    internal fun solveTargetAssistInterceptTimeSec(
      rx: Float,
      ry: Float,
      rvx: Float,
      rvy: Float,
      projectileSpeed: Float,
    ): Float {
      if (!rx.isFinite() || !ry.isFinite() || !rvx.isFinite() || !rvy.isFinite() || projectileSpeed <= 1f) {
        return 0f
      }
      val distSq = rx * rx + ry * ry
      if (distSq <= 1f) return 0f
      val dist = sqrt(distSq)
      var tvx = rvx
      var tvy = rvy
      val vMag = hypot(tvx, tvy)
      if (vMag > TARGET_ASSIST_MAX_TRACK_SPEED_PX) {
        val clampScale = TARGET_ASSIST_MAX_TRACK_SPEED_PX / vMag
        tvx *= clampScale
        tvy *= clampScale
      }
      val sSq = projectileSpeed * projectileSpeed
      val a = (tvx * tvx + tvy * tvy) - sSq
      val b = 2f * (rx * tvx + ry * tvy)
      val c = distSq
      val tRaw =
        if (abs(a) < 0.001f) {
          if (abs(b) < 0.001f) dist / projectileSpeed else (-c / b)
        } else {
          val disc = b * b - 4f * a * c
          if (disc < 0f) {
            dist / projectileSpeed
          } else {
            val sqrtDisc = sqrt(disc)
            val t1 = (-b - sqrtDisc) / (2f * a)
            val t2 = (-b + sqrtDisc) / (2f * a)
            when {
              t1 > 0f && t2 > 0f -> min(t1, t2)
              t1 > 0f -> t1
              t2 > 0f -> t2
              else -> dist / projectileSpeed
            }
          }
        }
      return if (tRaw.isFinite()) tRaw.coerceIn(0f, TARGET_ASSIST_MAX_INTERCEPT_SEC) else 0f
    }

    /**
     * Zero-allocation pure helper computing calm, seizure-safe 3-beat explosion metrics:
     * - `outMetrics[0]`: Beat 1 centered core bloom alpha `[0f .. 0.58f]` (peaks briefly in `p < 0.34f`, zero whiteout)
     * - `outMetrics[1]`: Beat 1 centered core bloom radius in px (strictly capped `<= 96f`)
     * - `outMetrics[2]`: Beat 2 single expanding shockwave Hermite alpha `[0f .. 1f]` (monotonically tapering)
     * - `outMetrics[3]`: Beat 2 shockwave stroke width in px (`6.4f -> 1.2f` smooth taper)
     */
    internal fun computeExplosionBeatMetrics(
      progress: Float,
      maxRadius: Float,
      outMetrics: FloatArray,
    ) {
      if (outMetrics.size < 4) return
      val p = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 1f
      val safeMaxR = if (maxRadius.isFinite()) maxRadius.coerceAtLeast(8f) else 8f
      val inv = (1f - p).coerceIn(0f, 1f)
      val hermiteFade = inv * inv * (3f - 2f * inv)

      val coreWindow = 0.34f
      val coreAlphaNorm =
        if (p < coreWindow) {
          val u = (p / coreWindow).coerceIn(0f, 1f)
          (sin(u * PI.toFloat()) * (1f - u * 0.45f) * 0.58f).coerceIn(0f, 0.58f)
        } else {
          0f
        }
      val coreCapR = min(safeMaxR * 0.42f, 96f).coerceAtLeast(6f)
      val coreExpand = (p / coreWindow).coerceIn(0f, 1f)
      val coreRadiusPx = coreCapR * (0.42f + 0.58f * coreExpand)

      outMetrics[0] = coreAlphaNorm
      outMetrics[1] = coreRadiusPx
      outMetrics[2] = hermiteFade
      outMetrics[3] = 5.2f * inv + 1.2f
    }

    /**
     * Computes a smooth wrapped `[0f, 1f)` outward space-time ripple phase from a monotonic clock.
     */
    internal fun computeSpaceTimeRippleProgress(
      monotonicTimeSec: Float,
      cyclePeriodSec: Float,
      phaseOffset: Float = 0f,
    ): Float {
      if (!monotonicTimeSec.isFinite() || !cyclePeriodSec.isFinite() || cyclePeriodSec <= 0.05f) {
        return 0f
      }
      val raw = ((monotonicTimeSec / cyclePeriodSec) + phaseOffset) % 1f
      return if (raw < 0f) raw + 1f else raw
    }
  }

  init {
    isFocusable = true
    isFocusableInTouchMode = true
    requestFocus()
  }

  // [Z-0] & [Z-1] True Deep-Space 3-Plane Parallax Pinpoint Starfield (0.04x, 0.09x, 0.16x)
  private val stars: List<StarPoint> = run {
    val rng = Random(11307)
    List(240) { i ->
      val plane =
        when {
          i < 115 -> 0
          i < 195 -> 1
          else -> 2
        }
      val parallax =
        when (plane) {
          0 -> 0.04f
          1 -> 0.09f
          else -> 0.16f
        }
      val radius =
        when (plane) {
          0 -> 0.78f + (i % 3) * 0.24f
          1 -> 1.05f + (i % 3) * 0.32f
          else -> 1.35f + (i % 3) * 0.42f
        }
      val alphaBase =
        when (plane) {
          0 -> 135 + (i % 4) * 22
          1 -> 170 + (i % 4) * 20
          else -> 205 + (i % 3) * 22
        }.coerceIn(110, 250)
      val color =
        when (i % 7) {
          0, 3 -> Color.argb(alphaBase, 219, 234, 254) // Blue-white #DBEAFE
          1, 5 -> Color.argb(alphaBase, 248, 250, 252) // Pure stellar white #F8FAFC
          2 -> Color.argb(alphaBase, 186, 230, 253) // Crisp ice-blue #BAE6FD
          4 -> Color.argb((alphaBase * 0.92f).roundToInt(), 254, 240, 138) // Warm gold #FEF08A
          else -> Color.argb((alphaBase * 0.88f).roundToInt(), 224, 231, 255) // Soft indigo-white #E0E7FF
        }
      StarPoint(
        x = rng.nextFloat() * 3200f,
        y = rng.nextFloat() * 3200f,
        radius = radius,
        parallax = parallax,
        color = color,
        hasHalo = plane == 2 && (i % 4 == 0),
      )
    }
  }

  // Soft Feathered Multi-Plane Volumetric Nebula & Stardust Clouds (#1E1B4B indigo, #3B0764 violet, #083344 deep cyan)
  private val nebulaBlobs: List<NebulaBlob> =
    List(12) { i ->
      val parallax =
        when (i % 3) {
          0 -> 0.06f
          1 -> 0.11f
          else -> 0.18f
        }
      NebulaBlob(
        x = 280f + (i * 590f) % 3200f,
        y = 340f + (i * 770f) % 3200f,
        radius = 250f + (i % 4) * 72f,
        parallax = parallax,
        variant = i % 3,
      )
    }

  // Ultra-Deep Parallax Distant Celestial Bodies (0.034x crescent moon + 0.046x spiral galaxy)
  private val celestialFeatures: List<CelestialFeature> =
    listOf(
      CelestialFeature(
        x = 780f,
        y = 620f,
        radius = 128f,
        parallax = 0.034f,
        isSpiralGalaxy = false,
        alpha = 188,
      ),
      CelestialFeature(
        x = 2140f,
        y = 1680f,
        radius = 215f,
        parallax = 0.046f,
        isSpiralGalaxy = true,
        alpha = 196,
      ),
    )

  // [Z-2.5] Deterministic Zero-GC Multi-Plane Cosmic Dust Drifts (0.22f..0.30f, muted alpha 16..34)
  private val parallaxDustBanks: List<ParallaxDustBank> = run {
    val rng = Random(33901)
    List(14) { i ->
      val parallax = 0.22f + (i % 5) * 0.02f
      val color =
        when (i % 3) {
          0 -> Color.rgb(30, 27, 75) // muted deep indigo
          1 -> Color.rgb(22, 36, 56) // muted dark slate-blue
          else -> Color.rgb(12, 46, 58) // muted deep teal
        }
      ParallaxDustBank(
        x = rng.nextFloat() * 3200f,
        y = rng.nextFloat() * 3200f,
        rx = 160f + rng.nextFloat() * 170f,
        ry = 48f + rng.nextFloat() * 54f,
        rotDeg = -34f + rng.nextFloat() * 68f,
        parallax = parallax,
        color = color,
        alpha = 16 + (rng.nextInt(19)), // 16..34 inclusive
      )
    }
  }

  // [Z-2.5] Deterministic Zero-GC Deep-Space Parallax Asteroid Silhouettes (0.26f & 0.40f sub-planes)
  private val parallaxDeepAsteroids: List<ParallaxDeepAsteroid> = run {
    val rng = Random(33918)
    List(18) { i ->
      val isMidPlane = i >= 10
      val parallax = if (isMidPlane) 0.40f else 0.26f
      val radius =
        if (isMidPlane) 26f + rng.nextFloat() * 24f else 13f + rng.nextFloat() * 14f
      val fillColor =
        if (isMidPlane) {
          Color.argb(176, 17, 23, 39) // muted dark-slate obsidian
        } else {
          Color.argb(138, 12, 16, 31) // deeper muted indigo-slate
        }
      val rimAlpha = if (isMidPlane) 42 else 28 // strictly <= 48
      val rimColor =
        if (isMidPlane) {
          Color.argb(rimAlpha, 118, 146, 188)
        } else {
          Color.argb(rimAlpha, 88, 112, 154)
        }
      val vxNorm = FloatArray(7)
      val vyNorm = FloatArray(7)
      for (v in 0 until 7) {
        val baseAng = (v * (2f * PI.toFloat() / 7f)) + (rng.nextFloat() - 0.5f) * 0.26f
        val dist = 0.68f + rng.nextFloat() * 0.34f
        vxNorm[v] = cos(baseAng) * dist
        vyNorm[v] = sin(baseAng) * dist
      }
      val rotDir = if (i % 2 == 0) 1f else -1f
      ParallaxDeepAsteroid(
        x = rng.nextFloat() * 3200f,
        y = rng.nextFloat() * 3200f,
        radius = radius,
        parallax = parallax,
        baseRotRad = rng.nextFloat() * 2f * PI.toFloat(),
        rotSpeedRadPerSec = rotDir * (0.045f + rng.nextFloat() * 0.065f),
        fillColor = fillColor,
        rimColor = rimColor,
        vxNorm = vxNorm,
        vyNorm = vyNorm,
      )
    }
  }

  private val arenaStartElapsedNanos: Long = android.os.SystemClock.elapsedRealtimeNanos()
  private var currentMonoTimeSec: Float = 0f
  private var lastFrameNs: Long = System.nanoTime()
  private var fpsFrameCount: Int = 0
  private var fpsAccumSec: Float = 0f
  var currentFps: Int = 60
    private set

  // Build #200: Zero-allocation RSI combat ergonomics & FPS counters
  private var combatMissTapCount: Int = 0
  private var secondaryDragAimCount: Int = 0
  private var secondaryQuickTapCount: Int = 0
  private var secondaryCancelCount: Int = 0
  private var fpsSampleSum: Int = 0
  private var fpsSampleCount: Int = 0
  private var minFpsObserved: Int = Int.MAX_VALUE
  private var lowFpsSampleCount: Int = 0
  private var consecutiveLowFpsWindows: Int = 0
  private var consecutiveRecoveryFpsWindows: Int = 0
  private var adaptive60HzFallbackActive: Boolean = false
  private var lastObservedPreferMaxRefreshRate: Boolean = RiftCalibrationState.preferMaxRefreshRate

  // Camera state (stationary on death)
  private var camX: Float = engine.localPlayer.x
  private var camY: Float = engine.localPlayer.y

  @Volatile private var isWindowVisibleForRender: Boolean = true

  var isModalOverlayOpen: Boolean = false
    set(value) {
      val wasOpen = field
      field = value
      if (value && !RiftCalibrationState.isUiUnlockedForDragging) {
        leftPointerId = MotionEvent.INVALID_POINTER_ID
        firePointerId = MotionEvent.INVALID_POINTER_ID
        bombPointerId = MotionEvent.INVALID_POINTER_ID
        engine.leftStickActive = false
        engine.leftStickMag = 0f
        engine.fireStickActive = false
        engine.bombStickActive = false
      }
      if (
        isWindowVisibleForRender &&
          RiftSoundSynthesizer.isAppCurrentlyForeground() &&
          ((wasOpen && !value) || !value || isHubOverwatchMode || RiftCalibrationState.isUiUnlockedForDragging)
      ) {
        lastFrameNs = System.nanoTime()
        postInvalidateOnAnimation()
      }
    }

  var isHubOverwatchMode: Boolean = false
    set(value) {
      val changed = field != value
      field = value
      if (!value && changed) {
        overwatchZoom = 1.0f
        overwatchPanWorldX = 0f
        overwatchPanWorldY = 0f
      }
      if (isWindowVisibleForRender && RiftSoundSynthesizer.isAppCurrentlyForeground() && (value || changed)) {
        lastFrameNs = System.nanoTime()
        postInvalidateOnAnimation()
      }
    }

  var overwatchCenterX: Float = 0f
  var overwatchCenterY: Float = 0f
  var overwatchRadiusPx: Float = 0f
  var overwatchZoom: Float = 1.0f
    private set
  var overwatchPanWorldX: Float = 0f
    private set
  var overwatchPanWorldY: Float = 0f
    private set
  private var currentRenderWorldScale: Float = 1.0f
  private var currentRenderCamX: Float = 4000f
  private var currentRenderCamY: Float = 4000f
  private var currentRenderPivotX: Float = 0f
  private var currentRenderPivotY: Float = 0f
  private var overwatchLabelAlphaFactor: Float = 1.0f
  private val overwatchClipPath = Path()

  internal fun isTeamMatchOverwatchFogLockActive(): Boolean =
    isHubOverwatchMode &&
      engine.hasJoinedMatch &&
      !engine.isEphemeralPracticeRift &&
      engine.isTeamBasedRankedMode()

  override fun onWindowVisibilityChanged(visibility: Int) {
    super.onWindowVisibilityChanged(visibility)
    val nowVisible = visibility == View.VISIBLE
    isWindowVisibleForRender = nowVisible
    if (!nowVisible) {
      leftPointerId = MotionEvent.INVALID_POINTER_ID
      firePointerId = MotionEvent.INVALID_POINTER_ID
      bombPointerId = MotionEvent.INVALID_POINTER_ID
      specialPointerId = MotionEvent.INVALID_POINTER_ID
      engine.leftStickActive = false
      engine.leftStickMag = 0f
      engine.fireStickActive = false
      engine.bombStickActive = false
      engine.bombStickDragFrac = 0f
      engine.specialStickActive = false
      engine.specialStickDragFrac = 0f
      engine.isSpecialCancelActive = false
    } else if (
      RiftSoundSynthesizer.isAppCurrentlyForeground() &&
        (!isModalOverlayOpen || isHubOverwatchMode || RiftCalibrationState.isUiUnlockedForDragging)
    ) {
      lastFrameNs = System.nanoTime()
      postInvalidateOnAnimation()
    }
  }

  fun onHostForegroundChanged(foreground: Boolean) {
    if (!foreground) {
      leftPointerId = MotionEvent.INVALID_POINTER_ID
      firePointerId = MotionEvent.INVALID_POINTER_ID
      bombPointerId = MotionEvent.INVALID_POINTER_ID
      specialPointerId = MotionEvent.INVALID_POINTER_ID
      engine.leftStickActive = false
      engine.leftStickMag = 0f
      engine.fireStickActive = false
      engine.bombStickActive = false
      engine.bombStickDragFrac = 0f
      engine.specialStickActive = false
      engine.specialStickDragFrac = 0f
      engine.isSpecialCancelActive = false
    } else if (
      isWindowVisibleForRender &&
        (!isModalOverlayOpen || isHubOverwatchMode || RiftCalibrationState.isUiUnlockedForDragging)
    ) {
      lastFrameNs = System.nanoTime()
      postInvalidateOnAnimation()
    }
  }

  fun resetOverwatchCamera() {
    overwatchZoom = 1.0f
    overwatchPanWorldX = 0f
    overwatchPanWorldY = 0f
    if (isWindowVisibleForRender && RiftSoundSynthesizer.isAppCurrentlyForeground() && isHubOverwatchMode) {
      postInvalidateOnAnimation()
    }
  }

  fun applyOverwatchTransformGesture(
    centroidScreenX: Float,
    centroidScreenY: Float,
    panDxPx: Float,
    panDyPx: Float,
    zoomChange: Float,
  ): Float {
    if (isTeamMatchOverwatchFogLockActive()) {
      overwatchZoom = 1.0f
      overwatchPanWorldX = 0f
      overwatchPanWorldY = 0f
      if (isWindowVisibleForRender && RiftSoundSynthesizer.isAppCurrentlyForeground()) {
        postInvalidateOnAnimation()
      }
      return 1.0f
    }
    val vw = width.toFloat().coerceAtLeast(1f)
    val vh = height.toFloat().coerceAtLeast(1f)
    val effectiveOverwatchR =
      if (overwatchRadiusPx > 24f) overwatchRadiusPx else (min(vw, vh) * 0.36f).coerceAtLeast(120f)
    val pivotX = if (overwatchCenterX > 1f) overwatchCenterX else vw * 0.5f
    val pivotY = if (overwatchCenterY > 1f) overwatchCenterY else vh * 0.5f
    val baseScale = computeOverwatchBaseScale(effectiveOverwatchR, engine.arenaRadius)

    val oldZoom = overwatchZoom.coerceIn(1.0f, 6.0f)
    val safeZoomFactor = if (zoomChange.isFinite() && zoomChange > 0.01f) zoomChange else 1.0f
    val rawNewZoom = (oldZoom * safeZoomFactor).coerceIn(1.0f, 6.0f)
    val newZoom = if (rawNewZoom < 1.01f && safeZoomFactor <= 1.0f) 1.0f else rawNewZoom

    val oldWorldScale = baseScale * oldZoom
    val newWorldScale = baseScale * newZoom

    val safeCentroidX = if (centroidScreenX.isFinite()) centroidScreenX else pivotX
    val safeCentroidY = if (centroidScreenY.isFinite()) centroidScreenY else pivotY
    val safePanDx = if (panDxPx.isFinite()) panDxPx else 0f
    val safePanDy = if (panDyPx.isFinite()) panDyPx else 0f

    val prevRelX = (safeCentroidX - safePanDx) - pivotX
    val prevRelY = (safeCentroidY - safePanDy) - pivotY
    val curRelX = safeCentroidX - pivotX
    val curRelY = safeCentroidY - pivotY

    val anchorWorldOffsetX = overwatchPanWorldX + (prevRelX / oldWorldScale)
    val anchorWorldOffsetY = overwatchPanWorldY + (prevRelY / oldWorldScale)

    var candidatePanX = anchorWorldOffsetX - (curRelX / newWorldScale)
    var candidatePanY = anchorWorldOffsetY - (curRelY / newWorldScale)

    val zoomProgress = ((newZoom - 1.0f) / 0.35f).coerceIn(0f, 1f)
    val maxPanWorldRadius =
      if (newZoom <= 1.005f) {
        0f
      } else {
        engine.arenaRadius * (1f - 1f / newZoom).coerceAtLeast(0f) + 32f * zoomProgress
      }
    val panDist = hypot(candidatePanX, candidatePanY)
    if (panDist > maxPanWorldRadius && panDist > 0.001f) {
      val clampScale = maxPanWorldRadius / panDist
      candidatePanX *= clampScale
      candidatePanY *= clampScale
    }

    overwatchZoom = newZoom
    overwatchPanWorldX = candidatePanX
    overwatchPanWorldY = candidatePanY

    if (isWindowVisibleForRender && RiftSoundSynthesizer.isAppCurrentlyForeground() && isHubOverwatchMode) {
      postInvalidateOnAnimation()
    }
    return overwatchZoom
  }

  private fun blendColorsInt(c1: Int, c2: Int, frac: Float): Int {
    val t = frac.coerceIn(0f, 1f)
    val inv = 1f - t
    val r = (Color.red(c1) * inv + Color.red(c2) * t).toInt().coerceIn(0, 255)
    val g = (Color.green(c1) * inv + Color.green(c2) * t).toInt().coerceIn(0, 255)
    val b = (Color.blue(c1) * inv + Color.blue(c2) * t).toInt().coerceIn(0, 255)
    return Color.rgb(r, g, b)
  }

  private val ambientDarknessPaint = Paint()
  private val dynamicRimPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }

  // Multi-touch pointer tracking
  private var leftPointerId: Int = MotionEvent.INVALID_POINTER_ID
  private var leftOriginX: Float = 0f
  private var leftOriginY: Float = 0f
  private var leftCurX: Float = 0f
  private var leftCurY: Float = 0f

  private var firePointerId: Int = MotionEvent.INVALID_POINTER_ID
  private var fireCurX: Float = 0f
  private var fireCurY: Float = 0f
  private var fireHasExitedDeadzone: Boolean = false

  private var bombPointerId: Int = MotionEvent.INVALID_POINTER_ID
  private var bombCurX: Float = 0f
  private var bombCurY: Float = 0f
  private var bombHasExitedDeadzone: Boolean = false

  private var specialPointerId: Int = MotionEvent.INVALID_POINTER_ID
  private var specialAnchorX: Float = 0f
  private var specialAnchorY: Float = 0f
  private var specialAnchorR: Float = 0f
  private var specialHasExitedDeadzone: Boolean = false

  // Hardware Gamepad / Controller tracking state
  private var gamepadLeftStickActive: Boolean = false
  private var gamepadRightStickActive: Boolean = false
  private var gamepadPrimaryFireHeld: Boolean = false
  private var gamepadRightTriggerHeld: Boolean = false
  private var gamepadLeftTriggerHeld: Boolean = false
  private var lastDpadUpPressed: Boolean = false
  private var lastDpadDownPressed: Boolean = false
  private var lastDpadLeftPressed: Boolean = false
  private var lastDpadRightPressed: Boolean = false

  // Pre-allocated Paints (Zero allocations or shadowBlur inside onDraw)
  private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val spaceBackdropPaint = Paint().apply { style = Paint.Style.FILL }
  private var cachedBackdropW: Float = -1f
  private var cachedBackdropH: Float = -1f
  private var cachedBackdropTopCol: Int = Int.MIN_VALUE
  private var cachedBackdropBotCol: Int = Int.MIN_VALUE
  private val nebulaDstRect = RectF()
  private val buttonIconDstRect = RectF()
  private val buttonIconPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val aimGhostStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2.8f
      pathEffect = DashPathEffect(floatArrayOf(14f, 10f), 0f)
    }
  private val aimGhostFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val chronoFieldRingPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.0f
      pathEffect = DashPathEffect(floatArrayOf(18f, 14f), 0f)
    }

  private val safeFillPaint =
    Paint().apply {
      style = Paint.Style.FILL
      color = Color.argb(18, 16, 185, 129)
    }

  private val safeDashPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2f
      color = Color.argb(150, 56, 189, 248)
      pathEffect = DashPathEffect(floatArrayOf(12f, 10f), 0f)
    }

  private val safeBracketPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3f
      color = Color.parseColor("#38BDF8")
    }

  private val safeTextPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      textSize = 14f
      textAlign = Paint.Align.CENTER
      color = Color.argb(185, 56, 189, 248)
    }

  // Cached High-Graphics Cutout Fracture Station Playfield Asset (Zero Per-Frame GC)
  private var fractureStationBitmapAttempted: Boolean = false
  private var fractureStationBitmap: Bitmap? = null
  private val fractureStationDestRect = RectF()
  private val fractureStationPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      isDither = true
    }
  private val singleShipScratchList = ArrayList<ShipEntity>(1)

  private fun resolveFractureStationBitmap(): Bitmap? {
    if (RiftSpriteBaker.lowGraphicsMode) return null
    val existing = fractureStationBitmap
    if (existing != null && !existing.isRecycled) return existing
    if (fractureStationBitmapAttempted) return null
    fractureStationBitmapAttempted = true
    val resId = resources.getIdentifier("bg_arena_fracture_station_3d", "drawable", context.packageName)
    if (resId == 0) return null
    val opts = BitmapFactory.Options().apply { inScaled = false }
    val decoded = BitmapFactory.decodeResource(resources, resId, opts) ?: return null
    fractureStationBitmap = decoded
    engine.loadFractureStationAlphaMask(decoded)
    return decoded
  }

  // Cached High-Graphics Rift Ignition Base & Counter-Rotating Ring Bitmaps (Zero Per-Frame GC)
  private var ignitionBaseBitmapAttempted: Boolean = false
  private var ignitionBaseBitmap: Bitmap? = null
  private val ignitionDestRect = RectF()

  private fun decodeOptionalArenaDrawable(resName: String): Bitmap? {
    val resId = resources.getIdentifier(resName, "drawable", context.packageName)
    if (resId == 0) return null
    val opts = BitmapFactory.Options().apply { inScaled = false }
    return BitmapFactory.decodeResource(resources, resId, opts)
  }

  private fun resolveRiftIgnitionBaseBitmap(): Bitmap? {
    if (RiftSpriteBaker.lowGraphicsMode) return null
    val existing = ignitionBaseBitmap
    if (existing != null && !existing.isRecycled) return existing
    if (ignitionBaseBitmapAttempted) return null
    ignitionBaseBitmapAttempted = true
    val decoded = decodeOptionalArenaDrawable("bg_arena_rift_ignition_3d") ?: return null
    ignitionBaseBitmap = decoded
    return decoded
  }

  // High-Contrast Brushed Gunmetal & Neon Bulkhead Wall Paints (Pre-allocated, Zero GC)
  private val wallBodyPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.rgb(22, 34, 56)
    }

  private val wallTopBevelPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.SQUARE
      color = Color.argb(225, 203, 213, 225)
    }

  private val wallBottomBevelPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.SQUARE
      color = Color.rgb(3, 7, 18)
    }

  private val wallHazardPaint =
    Paint(Paint.FILTER_BITMAP_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 4.5f
      shader = RiftSpriteBaker.hazardShader
    }

  private val wallCyanSeamPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.2f
      color = Color.parseColor("#00F5D4")
    }

  private val wallGoldBracketPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.4f
      strokeCap = Paint.Cap.SQUARE
      color = Color.parseColor("#F59E0B")
    }

  private val wallRivetPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.parseColor("#94A3B8")
    }

  private val phaseEchoPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      colorFilter =
        android.graphics.PorterDuffColorFilter(
          Color.argb(185, 0, 245, 212),
          android.graphics.PorterDuff.Mode.SRC_ATOP,
        )
    }

  // Pre-allocated 2.5D Perspective-Extruded Space Obstacle & 3D Ship Roll Paints (Zero GC)
  private val obstacleSideDarkPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.parseColor("#0B1324")
    }
  private val obstacleSideLitPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.parseColor("#1E293B")
    }
  private val obstacleCapPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.parseColor("#283548")
    }
  private val obstacleRockPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.parseColor("#334155")
    }
  private val obstacleCrystalPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.parseColor("#A855F7")
    }
  private val obstacleBeaconPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.parseColor("#00F5D4")
    }
  private val perimeterStormShaderPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private val cosmeticStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }
  private val cosmeticFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private val cosmeticPath = Path()
  private val cosmeticRect = RectF()
  private val parallaxDustPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private val parallaxDustRect = RectF()
  private val parallaxAsteroidFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private val parallaxAsteroidRimPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 1.4f
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }
  private val parallaxAsteroidPath = Path()
  private val parallaxAsteroidRimPath = Path()
  private val arenaParallaxDeepPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      alpha = computeAuthoredNebulaAlpha(RiftCalibrationState.DEFAULT_BACKGROUND_BRIGHTNESS)
      colorFilter = null
    }
  private val arenaCenterContrastPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private var cachedCenterContrastW: Float = -1f
  private var cachedCenterContrastH: Float = -1f
  private val arenaParallaxDstRect = RectF()
  private val targetAssistRingPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  private val targetAssistLinePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  private val targetAssistTickPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  private val targetAssistRect = RectF()
  private var targetAssistTrackedId: String = ""
  private var targetAssistDrawX: Float = 0f
  private var targetAssistDrawY: Float = 0f
  private var targetAssistSmoothAlpha: Float = 0f
  private var targetAssistLockedSmooth: Float = 0f
  private val perimeterGlowPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 22f
      color = Color.argb(90, 0, 245, 212)
    }
  private val perimeterRingPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 4.2f
      color = Color.parseColor("#00F5D4")
    }
  private val safeNexusShaderPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private val lightningOuterPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
      strokeWidth = 10f
    }
  private val lightningMidPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
      strokeWidth = 4.4f
    }
  private val lightningCorePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
      strokeWidth = 2.0f
      color = Color.WHITE
    }
  private val lightningPath = Path()
  private val lightningForkPath = Path()

  private val stormBoundaryRuntimeShader: Any? =
    if (Build.VERSION.SDK_INT >= 33) {
      runCatching { RuntimeShader(STORM_BOUNDARY_AGSL) }.getOrNull()
    } else {
      null
    }

  private val safeNexusRuntimeShader: Any? =
    if (Build.VERSION.SDK_INT >= 33) {
      runCatching { RuntimeShader(SAFE_NEXUS_RIFT_AGSL) }.getOrNull()
    } else {
      null
    }

  private val shipShadowPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      colorFilter =
        android.graphics.PorterDuffColorFilter(
          Color.argb(135, 2, 6, 18),
          android.graphics.PorterDuff.Mode.SRC_IN,
        )
    }
  // Pre-allocated 24-light flat world emitter buffers & top-2 resolved light scratch state (zero per-frame allocations)
  private val sceneLightX = FloatArray(24)
  private val sceneLightY = FloatArray(24)
  private val sceneLightRange = FloatArray(24)
  private val sceneLightBaseIntensity = FloatArray(24)
  private val sceneLightColor = IntArray(24)
  private var activeSceneLightCount: Int = 0
  private var resolvedLight1X: Float = 0f
  private var resolvedLight1Y: Float = 0f
  private var resolvedLight1Color: Int = Color.WHITE
  private var resolvedLight1Intensity: Float = 0f
  private var resolvedLight2X: Float = 0f
  private var resolvedLight2Y: Float = 0f
  private var resolvedLight2Color: Int = Color.WHITE
  private var resolvedLight2Intensity: Float = 0f
  private val nebulaPrimaryPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val nebulaSecondaryPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val nebulaTertiaryPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val celestialBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private var cachedNebulaTintKey: Int = Int.MIN_VALUE

  private val shipBellyTintPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      colorFilter =
        android.graphics.PorterDuffColorFilter(
          Color.argb(115, 56, 189, 248),
          android.graphics.PorterDuff.Mode.SRC_ATOP,
        )
    }
  private val shipGlintPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeWidth = 3.2f
      color = Color.argb(185, 224, 242, 254)
    }
  private val vortexRibbonPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeWidth = 3.4f
    }

  private val shieldRipplePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 6.0f
      strokeCap = Paint.Cap.ROUND
    }

  private val buffGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

  private val turretReticlePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.2f
      color = Color.parseColor("#EF4444")
    }

  private val spreadConePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.argb(72, 56, 189, 248)
    }

  // Dashed Cyan/Amber Trajectory Line
  private val trajectoryLinePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.2f
      color = Color.parseColor("#38BDF8")
      pathEffect = DashPathEffect(floatArrayOf(12f, 6f), 0f)
    }

  private val aimGuidePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2.8f
      color = Color.argb(180, 56, 189, 248)
      pathEffect = DashPathEffect(floatArrayOf(12f, 6f), 0f)
    }

  // Split World Ship Label Paints (Resonance above hull, Callsign below hull)
  private val shipLabelStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      style = Paint.Style.STROKE
      strokeWidth = 4.2f
      strokeJoin = Paint.Join.ROUND
      textAlign = Paint.Align.CENTER
      color = Color.argb(235, 3, 7, 18)
    }

  private val shipLabelFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      style = Paint.Style.FILL
      textAlign = Paint.Align.CENTER
    }

  private val bulletPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 6.4f
      strokeCap = Paint.Cap.ROUND
    }

  private val bulletCorePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2.8f
      color = Color.WHITE
    }

  private val shotDarkHaloStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      color = Color.argb(156, 2, 5, 14)
    }

  private val shotDarkHaloFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.argb(148, 2, 5, 14)
    }

  private val bombPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val bombRingPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.6f
    }

  private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val particleTrailPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  private val explosionCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val explosionRimUnderPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 7.2f
    }
  private val shockwavePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 5.0f
    }
  private val explosionBeatScratch = FloatArray(4)

  // Spatial Anomaly Rendering Paints (Pre-allocated, Zero GC)
  private val anomalyFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val anomalyRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
  private val anomalyCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

  private val popupPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
      textSize = 16f
      textAlign = Paint.Align.CENTER
    }

  private val hudCircleFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val hudCircleStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2.6f
    }
  private val hudLabelPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }

  private val respawnOverlayFill =
    Paint().apply {
      style = Paint.Style.FILL
      color = Color.argb(195, 3, 7, 18)
    }
  private val respawnOverlayStroke =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3f
      color = Color.parseColor("#EF4444")
    }

  private val shipMatrix = Matrix()
  private val shadowMatrix = Matrix()
  private val arcRect = RectF()
  private val shipFluxRingRect = RectF()
  private val shipFluxRingTrackPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      color = Color.argb(145, 7, 17, 32)
    }
  private val shipFluxRingGlowPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  private val shipFluxRingArcPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  private val shipFluxRingTipPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private val trajPath = Path()
  private val plumePath = Path()
  private val obstaclePath = Path()
  private val activeUtilitySlots = mutableListOf<UtilityButtonSlot>()

  private var dpDensity: Float = resources.displayMetrics.density
  private var cancelDeadzonePx: Float = 32f

  // Dynamic Circular Touch Button Coordinates (calculated per layout size)
  private var leftStickBaseX = 0f
  private var leftStickBaseY = 0f
  private var leftStickRadius = 0f

  private var fireBtnX = 0f
  private var fireBtnY = 0f
  private var fireBtnRadius = 0f

  private var bombBtnX = 0f
  private var bombBtnY = 0f
  private var bombBtnRadius = 0f

  private var utilBtnRadius = 0f
  private var arcDistBomb = 0f
  private var arcDistUtil = 0f
  private var overchargeBtnX = 0f
  private var overchargeBtnY = 0f
  private var overchargeBtnR = 0f
  private var flipBtnX = 0f
  private var flipBtnY = 0f
  private var flipBtnR = 0f
  private val overchargeCountdownRect = RectF()

  // UI Unlock drag state for canvas controls
  private var uiDragPointerId: Int = MotionEvent.INVALID_POINTER_ID
  private var uiDraggedControl: String? = null
  private var uiDragLastX: Float = 0f
  private var uiDragLastY: Float = 0f

  private val unlockDashPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.0f
      color = Color.parseColor("#FACC15")
      pathEffect = DashPathEffect(floatArrayOf(10f, 6f), 0f)
    }

  private fun effLeftBaseX(): Float {
    val mirroredBase =
      if (RiftCalibrationState.swapLeftRightControls && width > 0) {
        width.toFloat() - leftStickBaseX
      } else {
        leftStickBaseX
      }
    return mirroredBase + RiftCalibrationState.leftStickOffset.x
  }

  private fun effLeftBaseY(): Float = leftStickBaseY + RiftCalibrationState.leftStickOffset.y
  private fun effLeftRadius(): Float = leftStickRadius * RiftCalibrationState.leftStickScale.coerceIn(0.70f, 1.40f)

  private fun effFireBtnX(): Float {
    val mirroredBase =
      if (RiftCalibrationState.swapLeftRightControls && width > 0) {
        width.toFloat() - fireBtnX
      } else {
        fireBtnX
      }
    return mirroredBase + RiftCalibrationState.combatArcOffset.x + RiftCalibrationState.fireStickOffset.x
  }

  private fun effFireBtnY(): Float =
    fireBtnY + RiftCalibrationState.combatArcOffset.y + RiftCalibrationState.fireStickOffset.y
  private fun effFireRadius(): Float = fireBtnRadius * RiftCalibrationState.combatArcScale.coerceIn(0.70f, 1.40f)

  private fun effBombBtnX(): Float {
    val angle188 = (188.0 * PI / 180.0).toFloat()
    val xDir = if (RiftCalibrationState.swapLeftRightControls) -cos(angle188) else cos(angle188)
    val baseFire =
      if (RiftCalibrationState.swapLeftRightControls && width > 0) {
        width.toFloat() - fireBtnX
      } else {
        fireBtnX
      }
    return baseFire + xDir * arcDistBomb + RiftCalibrationState.combatArcOffset.x + RiftCalibrationState.bombBtnOffset.x
  }

  private fun effBombBtnY(): Float =
    bombBtnY + RiftCalibrationState.combatArcOffset.y + RiftCalibrationState.bombBtnOffset.y
  private fun effBombRadius(): Float = bombBtnRadius * RiftCalibrationState.combatArcScale.coerceIn(0.70f, 1.40f)

  override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
    super.onSizeChanged(w, h, oldw, oldh)
    dpDensity = resources.displayMetrics.density
    cancelDeadzonePx = 32f * dpDensity
    val wf = w.toFloat()
    val hf = h.toFloat()

    // Left Floating Virtual Joystick base anchor (permanently visible at 0.55 idle opacity)
    leftStickRadius = max(42f * dpDensity, min(wf, hf) * 0.115f)
    leftStickBaseX = max(78f * dpDensity, wf * 0.125f)
    leftStickBaseY = hf - max(94f * dpDensity, hf * 0.26f)
    if (leftPointerId == MotionEvent.INVALID_POINTER_ID) {
      leftOriginX = effLeftBaseX()
      leftOriginY = effLeftBaseY()
      leftCurX = effLeftBaseX()
      leftCurY = effLeftBaseY()
    }

    // Primary Right [FIRE] Joystick anchored cleanly in bottom-right corner
    fireBtnRadius = max(40f * dpDensity, min(wf, hf) * 0.098f)
    fireBtnX = wf - max(82f * dpDensity, wf * 0.11f)
    fireBtnY = hf - max(84f * dpDensity, hf * 0.24f)
    if (firePointerId == MotionEvent.INVALID_POINTER_ID) {
      fireCurX = effFireBtnX()
      fireCurY = effFireBtnY()
    }

    bombBtnRadius = max(25f * dpDensity, min(wf, hf) * 0.058f)
    utilBtnRadius = max(21.5f * dpDensity, min(wf, hf) * 0.049f)
    // Ergonomic thumb arc around the Fire stick with ~10dp clean breathing room between buttons
    arcDistBomb = fireBtnRadius + bombBtnRadius + 20f * dpDensity
    arcDistUtil = fireBtnRadius + utilBtnRadius + 24f * dpDensity

    // 188° (Left-Slightly-Up in Canvas coordinates) -> [BOMB / MINE]
    val angle188 = (188.0 * PI / 180.0).toFloat()
    bombBtnX = fireBtnX + cos(angle188) * arcDistBomb
    bombBtnY = fireBtnY + sin(angle188) * arcDistBomb
  }

  /**
   * Computes the fixed-angle muscle-memory utility button slots for the Combat Cluster
   * (automatically mirrored across X when Swap Left/Right Controls is enabled):
   * - 188°: Secondary Ability / Bomb (handled by effBombBtnX/Y)
   * - 227°: Special Crate Attack Button (permanently locked; never shifts when charges == 0)
   * - 265°: Repel Shockwave Button (permanently locked; never shifts down)
   */
  private fun rebuildActiveUtilitySlots(p: ShipEntity) {
    activeUtilitySlots.clear()
    val showAll = RiftCalibrationState.forceAllButtonsVisible || RiftCalibrationState.isUiUnlockedForDragging
    val arcScale = RiftCalibrationState.combatArcScale.coerceIn(0.70f, 1.40f)
    val swapped = RiftCalibrationState.swapLeftRightControls
    val rawFireBaseX = if (swapped && width > 0) width.toFloat() - fireBtnX else fireBtnX
    val baseArcX = rawFireBaseX + RiftCalibrationState.combatArcOffset.x
    val baseArcY = fireBtnY + RiftCalibrationState.combatArcOffset.y
    val scaledDist = arcDistUtil * arcScale
    val scaledR = utilBtnRadius * arcScale

    // Slot 1: Permanently locked at 227.0° -> SPECIAL CRATE ATTACK (or Active Toggle Off for Tractor / Lance / Plasma Shield)
    val radSpecial = (227.0 * PI / 180.0).toFloat()
    val specCos = if (swapped) -cos(radSpecial) else cos(radSpecial)
    val isToggleActive = p.tractorBeamActive || p.lanceBeamActive || p.plasmaShieldActive
    val hasSpecialCharges = p.specialWeaponCharges > 0 || isToggleActive
    val specialCount = if (p.specialWeaponCharges > 0) p.specialWeaponCharges else if (showAll) 1 else 0
    val activeType =
      when {
        p.tractorBeamActive -> "TRACTOR_BEAM"
        p.lanceBeamActive -> "LANCE_BEAM"
        p.plasmaShieldActive -> "PLASMA_SHIELD"
        p.specialWeaponType != "NONE" -> p.specialWeaponType
        else -> "NOVA_RING"
      }
    val reg = RiftCodex.getBuffRegistryEntry(activeType) ?: RiftCodex.BUFF_REGISTRY.getValue("NOVA_RING")
    val stackBadge =
      if (p.specialWeaponStacks > 1 && activeType in setOf("STASIS_BARRIER", "NOVA_RING", "LANCE_BEAM", "PLASMA_SHIELD", "FLUX_REGEN_AOE")) {
        "x${p.specialWeaponStacks}"
      } else {
        "[$specialCount]"
      }
    val specialTitle =
      when {
        engine.isSpecialCancelActive -> "X"
        p.tractorBeamActive -> "WEB ON"
        p.lanceBeamActive -> if (p.specialWeaponStacks > 1) "LANCE x${p.specialWeaponStacks}" else "LANCE ON"
        p.plasmaShieldActive -> if (p.plasmaShieldStacks > 1) "PLASMA x${p.plasmaShieldStacks}" else "PLASMA ON"
        hasSpecialCharges || showAll -> "${reg.shortLabel} $stackBadge"
        else -> "CRATE [0]"
      }
    val specialSub =
      when {
        engine.isSpecialCancelActive -> "CANCEL"
        isToggleActive -> "TAP OFF"
        activeType in setOf("TRACTOR_BEAM", "LANCE_BEAM", "PLASMA_SHIELD") && hasSpecialCharges -> "TOGGLE"
        hasSpecialCharges || showAll -> "0"
        else -> "EMPTY"
      }
    activeUtilitySlots.add(
      UtilityButtonSlot(
        type = "SPECIAL",
        title = specialTitle,
        sub = specialSub,
        cx = baseArcX + specCos * scaledDist + RiftCalibrationState.burstBtnOffset.x,
        cy = baseArcY + sin(radSpecial) * scaledDist + RiftCalibrationState.burstBtnOffset.y,
        r = scaledR,
        strokeColor =
          when {
            engine.isSpecialCancelActive -> Color.parseColor("#EF4444")
            isToggleActive -> Color.parseColor("#00F5D4")
            hasSpecialCharges || showAll -> reg.strokeColorInt
            else -> Color.parseColor("#475569")
          },
        fillColor =
          when {
            engine.isSpecialCancelActive -> Color.argb(200, 127, 29, 29)
            isToggleActive -> Color.argb(195, 6, 78, 59)
            hasSpecialCharges || showAll -> reg.fillColorArgb
            else -> Color.argb(120, 15, 23, 42)
          },
        enabled = isToggleActive || (p.canFire && p.specialWeaponCharges > 0),
        iconBuffType = reg.buffTypeIndex.coerceAtLeast(0),
      )
    )

    // Slot 2: Permanently locked at 265.0° -> REPEL SHOCKWAVE
    val radRepel = (265.0 * PI / 180.0).toFloat()
    val repelCos = if (swapped) -cos(radRepel) else cos(radRepel)
    val repelCount = if (p.repels > 0) p.repels else if (showAll) 3 else 0
    val rCost = RiftCalibrationState.repelCost
    activeUtilitySlots.add(
      UtilityButtonSlot(
        type = "REPEL",
        title = "REPEL [$repelCount]",
        sub = "${rCost.toInt()}",
        cx = baseArcX + repelCos * scaledDist + RiftCalibrationState.repelBtnOffset.x,
        cy = baseArcY + sin(radRepel) * scaledDist + RiftCalibrationState.repelBtnOffset.y,
        r = scaledR,
        strokeColor = Color.parseColor("#38BDF8"),
        fillColor = Color.argb(165, 10, 48, 82),
        enabled = p.canFire && p.repels > 0 && (p.flux - rCost >= 1f),
        iconBuffType = 7, // Codex / Playfield Repel Charge icon
      )
    )

    // Slot 3 (Dedicated Tactical Overcharge Ring at 148° lower-arc around Fire stick, clamped inside viewport)
    val radOvercharge = (148.0 * PI / 180.0).toFloat()
    val ocCos = if (swapped) -cos(radOvercharge) else cos(radOvercharge)
    overchargeBtnR = max(scaledR, 24f * dpDensity)
    val rawOcX = baseArcX + ocCos * scaledDist
    val rawOcY = baseArcY + sin(radOvercharge) * scaledDist
    overchargeBtnX =
      if (width > 0) rawOcX.coerceIn(overchargeBtnR + 8f * dpDensity, width.toFloat() - overchargeBtnR - 8f * dpDensity)
      else rawOcX
    overchargeBtnY =
      if (height > 0) rawOcY.coerceIn(overchargeBtnR + 8f * dpDensity, height.toFloat() - overchargeBtnR - 10f * dpDensity)
      else rawOcY

    // Slot 4 (Dedicated 180-Degree FLIP Maneuver Ring alongside OVERCHARGE, >= 48dp target, zero overlap)
    flipBtnR = max(scaledR, 24f * dpDensity)
    val rawFlipX = overchargeBtnX + (if (swapped) 1f else -1f) * (flipBtnR * 2.38f)
    val rawFlipY = overchargeBtnY
    flipBtnX =
      if (width > 0) rawFlipX.coerceIn(flipBtnR + 8f * dpDensity, width.toFloat() - flipBtnR - 8f * dpDensity)
      else rawFlipX
    flipBtnY =
      if (height > 0) rawFlipY.coerceIn(flipBtnR + 8f * dpDensity, height.toFloat() - flipBtnR - 10f * dpDensity)
      else rawFlipY
  }

  override fun onDraw(canvas: Canvas) {
    super.onDraw(canvas)

    if (!isWindowVisibleForRender || !RiftSoundSynthesizer.isAppCurrentlyForeground()) {
      return
    }

    val vw = width.toFloat()
    val vh = height.toFloat()
    if (vw <= 1f || vh <= 1f) {
      return
    }

    // Native Landscape Enforcement Guard
    if (vh > vw) {
      canvas.drawColor(Color.parseColor("#030712"))
      hudLabelPaint.textSize = 18f * dpDensity
      hudLabelPaint.color = Color.parseColor("#38BDF8")
      canvas.drawText("PLEASE ROTATE DEVICE TO LANDSCAPE", vw * 0.5f, vh * 0.48f, hudLabelPaint)
      hudLabelPaint.textSize = 12f * dpDensity
      hudLabelPaint.color = Color.parseColor("#94A3B8")
      canvas.drawText("RIFT WIDESCREEN ARENA REQUIRES LANDSCAPE VIEWPORT", vw * 0.5f, vh * 0.54f, hudLabelPaint)
      postInvalidateOnAnimation()
      return
    }

    if (isModalOverlayOpen && !isHubOverwatchMode && !RiftCalibrationState.isUiUnlockedForDragging) {
      canvas.drawColor(Color.parseColor("#02050B"))
      return
    }

    // 1. Delta-time step
    val nowNs = System.nanoTime()
    val dt = ((nowNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
    lastFrameNs = nowNs

    if (RiftCalibrationState.preferMaxRefreshRate != lastObservedPreferMaxRefreshRate) {
      lastObservedPreferMaxRefreshRate = RiftCalibrationState.preferMaxRefreshRate
      consecutiveLowFpsWindows = 0
      consecutiveRecoveryFpsWindows = 0
      adaptive60HzFallbackActive = false
    }

    fpsFrameCount++
    fpsAccumSec += dt
    if (fpsAccumSec >= 0.35f) {
      currentFps = ((fpsFrameCount / fpsAccumSec).toInt()).coerceIn(30, 120)
      if (!isHubOverwatchMode && !isModalOverlayOpen) {
        fpsSampleSum += currentFps
        fpsSampleCount++
        if (currentFps < minFpsObserved) minFpsObserved = currentFps
        if (currentFps < 50) lowFpsSampleCount++
        if (RiftCalibrationState.preferMaxRefreshRate) {
          if (!adaptive60HzFallbackActive) {
            if (currentFps < 68) {
              consecutiveLowFpsWindows++
              if (consecutiveLowFpsWindows >= 3) {
                adaptive60HzFallbackActive = true
                consecutiveRecoveryFpsWindows = 0
              }
            } else {
              consecutiveLowFpsWindows = 0
            }
          } else {
            if (currentFps >= 58) {
              consecutiveRecoveryFpsWindows++
              if (consecutiveRecoveryFpsWindows >= 3) {
                adaptive60HzFallbackActive = false
                consecutiveLowFpsWindows = 0
                consecutiveRecoveryFpsWindows = 0
              }
            } else {
              consecutiveRecoveryFpsWindows = 0
            }
          }
        }
      }
      fpsFrameCount = 0
      fpsAccumSec = 0f
      onHudTelemetryTick(currentFps)
    }

    engine.stepSimulation(dt)

    val p = engine.localPlayer
    rebuildActiveUtilitySlots(p)

    // Validated Pilot, Ready-Up, Stationary Death, or Teammate Spectator Camera (zero allocations, never empty void)
    updatePilotCameraTarget(dt)

    val tSec = engine.traumaTimeSec
    val monoTimeSec = (android.os.SystemClock.elapsedRealtimeNanos() - arenaStartElapsedNanos) * 1e-9f
    currentMonoTimeSec = monoTimeSec
    val traumaSq = if (isHubOverwatchMode) 0f else engine.cameraTrauma * engine.cameraTrauma
    val shakeOffsetX = if (traumaSq > 0.0001f) traumaSq * 14f * sin(tSec * 47.0f) else 0f
    val shakeOffsetY = if (traumaSq > 0.0001f) traumaSq * 14f * cos(tSec * 53.0f) else 0f
    val shakeAngleDeg =
      if (traumaSq > 0.0001f) (traumaSq * 0.035f * sin(tSec * 39.0f)) * (180f / PI.toFloat()) else 0f

    val effectiveOverwatchR =
      if (overwatchRadiusPx > 24f) overwatchRadiusPx else (min(vw, vh) * 0.36f).coerceAtLeast(120f)
    val pivotScreenX = if (isHubOverwatchMode && overwatchCenterX > 1f) overwatchCenterX else vw * 0.5f
    val pivotScreenY = if (isHubOverwatchMode && overwatchCenterY > 1f) overwatchCenterY else vh * 0.5f
    val fogLockActive = isTeamMatchOverwatchFogLockActive()
    val activeOverwatchZoom = if (fogLockActive) 1.0f else overwatchZoom.coerceIn(1.0f, 6.0f)
    val rawWorldScale =
      if (isHubOverwatchMode && !fogLockActive) {
        val baseOverwatchScale = computeOverwatchBaseScale(effectiveOverwatchR, engine.arenaRadius)
        baseOverwatchScale * activeOverwatchZoom
      } else {
        engine.effectiveCameraScale()
      }
    val worldScale = if (rawWorldScale.isFinite() && rawWorldScale > 0.05f) rawWorldScale else 1.0f
    currentRenderWorldScale = worldScale
    overwatchLabelAlphaFactor =
      if (!isHubOverwatchMode || fogLockActive) {
        1.0f
      } else {
        ((activeOverwatchZoom - 1.55f) / 0.45f).coerceIn(0f, 1f)
      }

    val rawEffectiveCamX =
      if (isHubOverwatchMode && !fogLockActive) {
        engine.arenaCenterX + overwatchPanWorldX
      } else if (fogLockActive) {
        camX
      } else {
        camX + shakeOffsetX
      }
    val rawEffectiveCamY =
      if (isHubOverwatchMode && !fogLockActive) {
        engine.arenaCenterY + overwatchPanWorldY
      } else if (fogLockActive) {
        camY
      } else {
        camY + shakeOffsetY
      }
    val effectiveCamX = if (rawEffectiveCamX.isFinite()) rawEffectiveCamX else engine.arenaCenterX
    val effectiveCamY = if (rawEffectiveCamY.isFinite()) rawEffectiveCamY else engine.arenaCenterY
    currentRenderCamX = effectiveCamX
    currentRenderCamY = effectiveCamY
    currentRenderPivotX = pivotScreenX
    currentRenderPivotY = pivotScreenY

    val clippedToOverwatchCircle = isHubOverwatchMode
    val rawBgCamX =
      if (isHubOverwatchMode && !fogLockActive) effectiveCamX + monoTimeSec * 24f else effectiveCamX
    val rawBgCamY =
      if (isHubOverwatchMode && !fogLockActive) effectiveCamY + sin(monoTimeSec * 0.16f) * 34f else effectiveCamY
    val bgCamX = if (rawBgCamX.isFinite()) rawBgCamX else engine.arenaCenterX
    val bgCamY = if (rawBgCamY.isFinite()) rawBgCamY else engine.arenaCenterY

    // [Z-0] Deep Abyssal Space Gradient (#010308 -> #040917) — Zero background lines, grid ticks, or wireframe arcs
    val abyssalBlend = if (isHubOverwatchMode) 0f else engine.skirmishAbyssalBlend.coerceIn(0f, 1f)
    val nebRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.BACKGROUND_NEBULA)
    val topVoidRaw = if (!nebRec.isFactoryDefault) nebRec.primaryColorInt else Color.rgb(1, 3, 8)
    val botVoidRaw =
      if (!nebRec.isFactoryDefault) {
        blendColorsInt(nebRec.primaryColorInt, nebRec.trimColorInt, 0.16f)
      } else {
        Color.rgb(4, 9, 23)
      }
    val topVoidColor =
      if (abyssalBlend > 0.005f) blendColorsInt(topVoidRaw, Color.rgb(1, 8, 16), abyssalBlend) else topVoidRaw
    val botVoidColor =
      if (abyssalBlend > 0.005f) blendColorsInt(botVoidRaw, Color.rgb(3, 18, 29), abyssalBlend) else botVoidRaw
    if (vw != cachedBackdropW || vh != cachedBackdropH || topVoidColor != cachedBackdropTopCol || botVoidColor != cachedBackdropBotCol) {
      cachedBackdropW = vw
      cachedBackdropH = vh
      cachedBackdropTopCol = topVoidColor
      cachedBackdropBotCol = botVoidColor
      spaceBackdropPaint.shader =
        android.graphics.LinearGradient(
          0f,
          0f,
          vw * 0.45f,
          vh,
          topVoidColor,
          botVoidColor,
          android.graphics.Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(0f, 0f, vw, vh, spaceBackdropPaint)

    // Resolve optional authored deep-space nebula backdrop (High Graphics only; null falls back cleanly)
    val authoredDeepBg =
      if (RiftSpriteBaker.lowGraphicsMode) null else RiftSpriteBaker.getArenaParallaxDeepBitmap()
    val hasAuthoredDeepBg = authoredDeepBg != null && !authoredDeepBg.isRecycled

    if (authoredDeepBg != null && !authoredDeepBg.isRecycled) {
      // [Z-1.5] Dimmed Seamless Authored Deep-Space Nebula Backdrop driven by Helm Background Brightness
      // plus a subtle edge-faded dark center-weighted contrast pass so bright dust bands never wash out ordnance.
      val bgBrightness = RiftCalibrationState.backgroundBrightness
      arenaParallaxDeepPaint.alpha = computeAuthoredNebulaAlpha(bgBrightness)
      drawSeamlessNebulaBackdrop(
        canvas = canvas,
        bmp = authoredDeepBg,
        vw = vw,
        vh = vh,
        camX = bgCamX,
        camY = bgCamY,
        timeSec = monoTimeSec,
        paint = arenaParallaxDeepPaint,
      )
      if (vw != cachedCenterContrastW || vh != cachedCenterContrastH) {
        cachedCenterContrastW = vw
        cachedCenterContrastH = vh
        arenaCenterContrastPaint.shader =
          android.graphics.RadialGradient(
            vw * 0.5f,
            vh * 0.5f,
            (max(vw, vh) * 0.58f).coerceAtLeast(1f),
            intArrayOf(
              Color.argb(56, 2, 5, 14),
              Color.argb(28, 2, 5, 14),
              Color.argb(0, 2, 5, 14),
            ),
            floatArrayOf(0f, 0.48f, 1f),
            android.graphics.Shader.TileMode.CLAMP,
          )
      }
      arenaCenterContrastPaint.alpha = computeSecondaryBackdropContrastAlpha(bgBrightness)
      canvas.drawRect(0f, 0f, vw, vh, arenaCenterContrastPaint)
    } else {
      // [Z-1] Ultra-Deep Parallax Celestial Bodies (0.034x crescent moon + 0.046x spiral galaxy)
      val bgBrightnessFallback =
        RiftCalibrationState.backgroundBrightness.coerceIn(
          RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS,
          RiftCalibrationState.MAX_BACKGROUND_BRIGHTNESS,
        )
      val celestialScale = nebRec.pixelScale.coerceIn(0.70f, 1.35f)
      val celestialOpacity = (nebRec.surfaceOpacity.coerceIn(0.30f, 1.0f) * bgBrightnessFallback).coerceIn(0.20f, 1.0f)
      for (cf in celestialFeatures) {
        val cRad = cf.radius * celestialScale
        val pad = cRad + 48f
        val wrapW = (vw + pad * 2f).coerceAtLeast(cRad * 4f)
        val wrapH = (vh + pad * 2f).coerceAtLeast(cRad * 4f)
        val cxScreen = (((cf.x - bgCamX * cf.parallax) % wrapW + wrapW) % wrapW) - pad
        val cyScreen = (((cf.y - bgCamY * cf.parallax) % wrapH + wrapH) % wrapH) - pad
        celestialBodyPaint.alpha = (cf.alpha * celestialOpacity).roundToInt().coerceIn(32, 225)
        nebulaDstRect.set(cxScreen - cRad, cyScreen - cRad, cxScreen + cRad, cyScreen + cRad)
        val stamp = if (cf.isSpiralGalaxy) RiftSpriteBaker.spiralGalaxyStamp else RiftSpriteBaker.distantCelestialMoonStamp
        canvas.drawBitmap(stamp, null, nebulaDstRect, celestialBodyPaint)
      }

      // [Z-2] Soft Feathered Multi-Plane Volumetric Nebula & Stardust Clouds (#1E1B4B indigo, #3B0764 violet, #083344 deep cyan)
      val abyssalQuant = (abyssalBlend * 40f).roundToInt()
      val bgBrightQuant = (bgBrightnessFallback * 100f).roundToInt()
      val nebTintKey =
        (engine.activeRankedMode.ordinal shl 20) xor
          (if (nebRec.isFactoryDefault) 0 else (nebRec.trimColorInt xor (nebRec.glowColorInt shl 3))) xor
          ((nebRec.surfaceOpacity * 100f).roundToInt() shl 6) xor
          (bgBrightQuant shl 13) xor
          abyssalQuant
      if (nebTintKey != cachedNebulaTintKey) {
        cachedNebulaTintKey = nebTintKey
        val nebAlpha =
          ((225f + 20f * abyssalBlend) * nebRec.surfaceOpacity.coerceIn(0.25f, 1.0f) * bgBrightnessFallback)
            .roundToInt()
            .coerceIn(40, 240)
        nebulaPrimaryPaint.alpha = nebAlpha
        nebulaSecondaryPaint.alpha = nebAlpha
        nebulaTertiaryPaint.alpha = (nebAlpha * 0.92f).roundToInt().coerceIn(36, 225)
        if (!nebRec.isFactoryDefault) {
          nebulaPrimaryPaint.colorFilter =
            android.graphics.PorterDuffColorFilter(
              Color.argb(165, Color.red(nebRec.glowColorInt), Color.green(nebRec.glowColorInt), Color.blue(nebRec.glowColorInt)),
              android.graphics.PorterDuff.Mode.SRC_ATOP,
            )
          nebulaSecondaryPaint.colorFilter =
            android.graphics.PorterDuffColorFilter(
              Color.argb(165, Color.red(nebRec.trimColorInt), Color.green(nebRec.trimColorInt), Color.blue(nebRec.trimColorInt)),
              android.graphics.PorterDuff.Mode.SRC_ATOP,
            )
          nebulaTertiaryPaint.colorFilter = nebulaSecondaryPaint.colorFilter
        } else if (abyssalBlend > 0.02f) {
          val mixAlpha = (145f * abyssalBlend).roundToInt().coerceIn(12, 165)
          nebulaPrimaryPaint.colorFilter =
            android.graphics.PorterDuffColorFilter(Color.argb(mixAlpha, 0, 245, 196), android.graphics.PorterDuff.Mode.SRC_ATOP)
          nebulaSecondaryPaint.colorFilter =
            android.graphics.PorterDuffColorFilter(Color.argb(mixAlpha, 16, 142, 178), android.graphics.PorterDuff.Mode.SRC_ATOP)
          nebulaTertiaryPaint.colorFilter =
            android.graphics.PorterDuffColorFilter(Color.argb(mixAlpha, 124, 58, 237), android.graphics.PorterDuff.Mode.SRC_ATOP)
        } else {
          nebulaPrimaryPaint.colorFilter = null
          nebulaSecondaryPaint.colorFilter = null
          nebulaTertiaryPaint.colorFilter = null
        }
      }

      for (nb in nebulaBlobs) {
        val scaledR = nb.radius * nebRec.pixelScale.coerceIn(0.65f, 1.45f) * (1f + 0.12f * abyssalBlend)
        val pad = scaledR + 36f
        val wrapW = (vw + pad * 2f).coerceAtLeast(1f)
        val wrapH = (vh + pad * 2f).coerceAtLeast(1f)
        val nx = (((nb.x - bgCamX * nb.parallax) % wrapW + wrapW) % wrapW) - pad
        val ny = (((nb.y - bgCamY * nb.parallax) % wrapH + wrapH) % wrapH) - pad
        nebulaDstRect.set(nx - scaledR, ny - scaledR, nx + scaledR, ny + scaledR)
        when (nb.variant) {
          0 -> canvas.drawBitmap(RiftSpriteBaker.nebulaIndigoStamp, null, nebulaDstRect, nebulaSecondaryPaint)
          1 -> canvas.drawBitmap(RiftSpriteBaker.nebulaVioletStamp, null, nebulaDstRect, nebulaTertiaryPaint)
          else -> canvas.drawBitmap(RiftSpriteBaker.nebulaCyanStamp, null, nebulaDstRect, nebulaPrimaryPaint)
        }
      }
    }

    // [Z-2.5] Procedural Mid-Ground Dust Drifts & Rotating Deep-Space Asteroid Silhouettes
    // Skipped whenever the seamless authored nebula backdrop is active or Low Graphics is enabled.
    if (shouldRenderProceduralMidGroundPatches(RiftSpriteBaker.lowGraphicsMode, hasAuthoredDeepBg)) {
      for (db in parallaxDustBanks) {
        val pad = db.rx + 42f
        val wrapW = (vw + pad * 2f).coerceAtLeast(1f)
        val wrapH = (vh + pad * 2f).coerceAtLeast(1f)
        val dx = (((db.x - bgCamX * db.parallax + monoTimeSec * 3.2f) % wrapW + wrapW) % wrapW) - pad
        val dy = (((db.y - bgCamY * db.parallax) % wrapH + wrapH) % wrapH) - pad
        if (dx + pad < 0f || dx - pad > vw || dy + pad < 0f || dy - pad > vh) continue
        parallaxDustPaint.color =
          Color.argb(db.alpha, Color.red(db.color), Color.green(db.color), Color.blue(db.color))
        canvas.save()
        canvas.translate(dx, dy)
        canvas.rotate(db.rotDeg)
        parallaxDustRect.set(-db.rx, -db.ry, db.rx, db.ry)
        canvas.drawOval(parallaxDustRect, parallaxDustPaint)
        canvas.restore()
      }

      for (ast in parallaxDeepAsteroids) {
        val pad = ast.radius + 32f
        val wrapW = (vw + pad * 2f).coerceAtLeast(1f)
        val wrapH = (vh + pad * 2f).coerceAtLeast(1f)
        val ax = (((ast.x - bgCamX * ast.parallax) % wrapW + wrapW) % wrapW) - pad
        val ay = (((ast.y - bgCamY * ast.parallax) % wrapH + wrapH) % wrapH) - pad
        if (ax + pad < 0f || ax - pad > vw || ay + pad < 0f || ay - pad > vh) continue
        val rot = ast.baseRotRad + monoTimeSec * ast.rotSpeedRadPerSec
        val cosR = cos(rot)
        val sinR = sin(rot)
        parallaxAsteroidPath.reset()
        parallaxAsteroidRimPath.reset()
        var rimStarted = false
        for (v in 0 until 7) {
          val lx = ast.vxNorm[v] * ast.radius
          val ly = ast.vyNorm[v] * ast.radius
          val wx = ax + (lx * cosR - ly * sinR)
          val wy = ay + (lx * sinR + ly * cosR)
          if (v == 0) {
            parallaxAsteroidPath.moveTo(wx, wy)
          } else {
            parallaxAsteroidPath.lineTo(wx, wy)
          }
          // Subtle top-left directional rim highlight edge (keeps depth reading clearly beneath foreground ships)
          val rxDir = wx - ax
          val ryDir = wy - ay
          if (rxDir + ryDir <= ast.radius * 0.14f) {
            if (!rimStarted) {
              parallaxAsteroidRimPath.moveTo(wx, wy)
              rimStarted = true
            } else {
              parallaxAsteroidRimPath.lineTo(wx, wy)
            }
          } else {
            rimStarted = false
          }
        }
        parallaxAsteroidPath.close()
        parallaxAsteroidFillPaint.color = ast.fillColor
        canvas.drawPath(parallaxAsteroidPath, parallaxAsteroidFillPaint)
        parallaxAsteroidRimPaint.color = ast.rimColor
        canvas.drawPath(parallaxAsteroidRimPath, parallaxAsteroidRimPaint)
      }
    }

    // 1v1 Bioluminescent Stardust Motes (pinpoint stars only — zero concentric coordinate rings)
    if (abyssalBlend > 0.01f) {
      for (spIdx in 0 until 22) {
        val baseX = ((spIdx * 317f + monoTimeSec * (10f + (spIdx % 5) * 2.5f) - bgCamX * 0.11f) % vw + vw) % vw
        val baseY =
          ((spIdx * 193f + sin(monoTimeSec * 0.9f + spIdx) * 22f - bgCamY * 0.11f) % vh + vh) % vh
        val sporePulse = 0.5f + 0.5f * sin(monoTimeSec * 1.15f + spIdx * 1.3f)
        val spAlpha = (abyssalBlend * (46f + 68f * sporePulse)).roundToInt().coerceIn(0, 128)
        starPaint.color =
          when (spIdx % 3) {
            0 -> Color.argb(spAlpha, 0, 245, 212)
            1 -> Color.argb(spAlpha, 52, 211, 153)
            else -> Color.argb(spAlpha, 196, 181, 253)
          }
        canvas.drawCircle(baseX, baseY, 1.5f + 0.9f * sporePulse, starPaint)
      }
    }

    // [Z-3] Crisp 3-Plane Parallax Pinpoint Stars (0.04x, 0.09x, 0.16x)
    for (st in stars) {
      val sx = ((st.x - bgCamX * st.parallax) % vw + vw) % vw
      val sy = ((st.y - bgCamY * st.parallax) % vh + vh) % vh
      if (st.hasHalo) {
        val baseCol = st.color
        starPaint.color = Color.argb(42, Color.red(baseCol), Color.green(baseCol), Color.blue(baseCol))
        canvas.drawCircle(sx, sy, st.radius * 2.5f, starPaint)
      }
      starPaint.color = st.color
      canvas.drawCircle(sx, sy, st.radius, starPaint)
    }

    // Optional ambient space darkness contrast veil from STAR FORGE lighting studio
    val ambientDark = RiftVisualForgeState.ambientSpaceDarkness.coerceIn(0f, 0.85f)
    if (ambientDark > 0.01f) {
      ambientDarknessPaint.color = Color.argb((ambientDark * 220f).toInt().coerceIn(0, 220), 2, 4, 10)
      canvas.drawRect(0f, 0f, vw, vh, ambientDarknessPaint)
    }

    if (clippedToOverwatchCircle) {
      canvas.save()
      overwatchClipPath.reset()
      overwatchClipPath.addCircle(pivotScreenX, pivotScreenY, effectiveOverwatchR, Path.Direction.CW)
      canvas.clipPath(overwatchClipPath)
    }

    // 3. World-Space Camera Transform (Zoomable/Pannable Orbital Overwatch when isHubOverwatchMode, else Pilot Camera)
    canvas.save()
    canvas.translate(pivotScreenX, pivotScreenY)
    if (shakeAngleDeg != 0f) {
      canvas.rotate(shakeAngleDeg)
    }
    canvas.scale(worldScale, worldScale)
    canvas.translate(-effectiveCamX, -effectiveCamY)

    val safeWorldScale = worldScale.coerceAtLeast(0.0001f)
    val halfWorldW =
      if (isHubOverwatchMode) (effectiveOverwatchR / safeWorldScale) + 380f else (vw / safeWorldScale) * 0.56f
    val halfWorldH =
      if (isHubOverwatchMode) (effectiveOverwatchR / safeWorldScale) + 380f else (vh / safeWorldScale) * 0.56f
    val viewLeft = effectiveCamX - halfWorldW
    val viewRight = effectiveCamX + halfWorldW
    val viewTop = effectiveCamY - halfWorldH
    val viewBottom = effectiveCamY + halfWorldH

    // 3b. Reset 48-slot AGSL relight shader pool & collect dynamic world point-light emitters once per frame
    collectScenePointLights(
      p = p,
      monoTimeSec = monoTimeSec,
      viewLeft = viewLeft,
      viewRight = viewRight,
      viewTop = viewTop,
      viewBottom = viewBottom,
    )

    // 4. Wall-less Circular Volumetric Safe-Zone Rift Aperture & 5x Rift Station (active ONLY in SECTOR_CONVERGENCE & FLUX_CORE)
    if (engine.hasActiveSafeZone()) {
      drawCircularNexusSafeRift(
        canvas = canvas,
        p = p,
        worldScale = worldScale,
        tSec = monoTimeSec,
        viewLeft = viewLeft,
        viewRight = viewRight,
        viewTop = viewTop,
        viewBottom = viewBottom,
      )
    }

    // 4b. STASIS_BREACH (10v10 Jailbreak): Vertical Sector Divider (x = 4000), Circular Stasis Jails & 8,000 Flux Reactor Cores
    if (engine.isStasisBreachRulesActive()) {
      drawStasisBreachPlayfieldStructures(canvas, p, viewLeft, viewRight, viewTop, viewBottom)
    }

    // 4b-2. RIFT_CONTROL: 2-Rift Tug-of-War Capture Zones (Rift Alpha & Rift Omega)
    if (engine.isRiftControlRulesActive()) {
      drawRiftControlZones(canvas, p, viewLeft, viewRight, viewTop, viewBottom)
    }

    // 4b-3. FRACTURE: Ruined Concentric Rift Station Bulkheads, Linked N/S Phase Rifts & Contested Center Flux Ring
    val fractureModeActive = engine.isFractureRulesActive()
    if (fractureModeActive) {
      drawFractureArenaStructures(canvas, viewLeft, viewRight, viewTop, viewBottom)
    }

    // 4b-4. RIFT IGNITION: Layered Counter-Rotating Station Rings, Top Core Socket, Bottom Start Pad & Hockey-Pass Core
    if (engine.isRiftIgnitionRulesActive()) {
      drawRiftIgnitionArenaStructures(canvas, p, viewLeft, viewRight, viewTop, viewBottom)
    }

    // 4c. FLUX_CORE: Free/Ejected Singularity Orb & Supersonic Velocity Trail
    if (engine.isFluxCoreRulesActive() && engine.fluxCoreCarrierEntityId.isEmpty()) {
      drawFreeFluxCoreOrb(canvas, viewLeft, viewRight, viewTop, viewBottom)
    }

    // 5. Circular Dynamic-Radius Containment Perimeter (skipped in Fracture) + 2.5D Space Obstacles
    if (engine.isOuterStormWallActive()) {
      drawCircularContainmentPerimeter(canvas, effectiveCamX, effectiveCamY, viewLeft, viewRight, viewTop, viewBottom)
    }
    for (w in engine.walls) {
      if (fractureModeActive && w.style == SpaceObstacleStyle.PERMANENT_BARRIER) {
        continue
      }
      if (w.x + w.w < viewLeft - 48f || w.x > viewRight + 48f || w.y + w.h < viewTop - 48f || w.y > viewBottom + 48f) {
        continue
      }
      drawSpaceObstacle3D(canvas, w, effectiveCamX, effectiveCamY)
    }

    // 6. Contained Smooth-Beveled 3D Supply Pods + Calm Radial Powerup Aura + Crisp Non-Spiky Buff Icons
    val crateRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.SUPPLY_CRATE)
    val buffDrawSize = 88f * 0.89f * RiftCalibrationState.crateScale * crateRec.pixelScale.coerceIn(0.70f, 1.35f)
    val buffHalf = buffDrawSize * 0.5f
    val podBundle = RiftSpriteBaker.getSupplyPodRelightBundle()
    val podHalf = buffHalf * 1.10f
    val iconHalf = buffHalf * 0.78f
    val podAlpha = (255f * crateRec.surfaceOpacity.coerceIn(0.35f, 1.0f)).roundToInt().coerceIn(90, 255)
    for (g in engine.greens) {
      g.spinPhase += dt * 1.85f
      if (g.x < viewLeft - 95f || g.x > viewRight + 95f || g.y < viewTop - 95f || g.y > viewBottom + 95f) {
        continue
      }
      val bobOffsetY = sin(g.spinPhase) * 2.4f
      val gy = g.y + bobOffsetY
      val pulse = 0.5f + 0.5f * sin(g.spinPhase * 1.25f)

      // Calm, smooth radial emerald-cyan powerup halo
      val glowRadius = podHalf * (1.02f + 0.08f * pulse)
      buffGlowPaint.alpha =
        ((56f + 26f * pulse) * crateRec.glowIntensity.coerceIn(0.2f, 1.8f)).roundToInt().coerceIn(24, 128)
      nebulaDstRect.set(
        g.x - glowRadius,
        gy - glowRadius,
        g.x + glowRadius,
        gy + glowRadius,
      )
      canvas.drawBitmap(RiftSpriteBaker.emeraldGlowStamp, null, nebulaDstRect, buffGlowPaint)

      // Smoothly Rotating Normal-Mapped Beveled Gunmetal/Emerald Containment Pod Frame
      selectTopTwoLightsAt(g.x, gy)
      val podRotRad = ((g.spinPhase * 22f) % 360f) * (PI.toFloat() / 180f)
      RiftSpriteBaker.drawNormalMappedSprite(
        canvas = canvas,
        bundle = podBundle,
        cx = g.x,
        cy = gy,
        drawSize = podHalf * 2f,
        rotationRad = podRotRad,
        paintAlpha = podAlpha,
        rimDepth = crateRec.rimLightDepth,
        light1WorldX = resolvedLight1X,
        light1WorldY = resolvedLight1Y,
        light1Color = resolvedLight1Color,
        light1Intensity = resolvedLight1Intensity,
        light2WorldX = resolvedLight2X,
        light2WorldY = resolvedLight2Y,
        light2Color = resolvedLight2Color,
        light2Intensity = resolvedLight2Intensity,
      )

      // Crisp Centered Rounded Buff Icon inside the Supply Pod
      val buffBmp = RiftSpriteBaker.getBuffIconBitmap(g.buffType)
      nebulaDstRect.set(
        g.x - iconHalf,
        gy - iconHalf,
        g.x + iconHalf,
        gy + iconHalf,
      )
      canvas.drawBitmap(buffBmp, null, nebulaDstRect, null)
    }

    // 6b. 4-Layer 3D Playfield Rift Obstacles (Standard + Void/Kinetic/Stasis + Unstable Merged Rift)
    val anomaliesList = engine.anomalies
    for (anomIdx in 0 until anomaliesList.size) {
      val anom = anomaliesList[anomIdx]
      val visualScale =
        RiftPlayfieldEntityRenderer.computeDynamicRiftVisualScale(
          currentRadius = anom.physicalRadius,
          baseRadius = anom.basePhysicalRadius,
          effectActivityTimerSec = anom.effectActivityTimerSec,
        )
      val r =
        if (anom.isUnstableMergedRift) {
          anom.physicalRadius * RiftCalibrationState.anomalyScale
        } else {
          (anom.basePhysicalRadius * visualScale * RiftCalibrationState.anomalyScale).coerceAtLeast(16f)
        }
      val cullMargin = if (anom.isUnstableMergedRift) r * 2.35f else r * 1.65f
      if (anom.x + cullMargin < viewLeft || anom.x - cullMargin > viewRight || anom.y + cullMargin < viewTop || anom.y - cullMargin > viewBottom) {
        continue
      }
      val safeScale = worldScale.coerceAtLeast(0.15f)
      if (anom.isUnstableMergedRift) {
        val lifeFrac = (anom.life / anom.maxLife.coerceAtLeast(1f)).coerceIn(0f, 1f)
        if (anom.life <= 4.0f) {
          val warnPulse = 0.5f + 0.5f * sin(monoTimeSec * 4.2f)
          buffGlowPaint.alpha = (52 + (58 * warnPulse).toInt()).coerceIn(24, 120)
          val warnR = anom.physicalRadius * 2.15f
          nebulaDstRect.set(anom.x - warnR, anom.y - warnR, anom.x + warnR, anom.y + warnR)
          canvas.drawBitmap(RiftSpriteBaker.amberGlowStamp, null, nebulaDstRect, buffGlowPaint)
          buffGlowPaint.alpha = 255
        }
        RiftSpriteBaker.drawUnstableMergedRiftOnCanvas(
          canvas = canvas,
          cx = anom.x,
          cy = anom.y,
          r = r,
          spinAngle = anom.spinAngle,
          fadeAlpha = 1.0f,
          parallaxOffsetX = 0f,
          parallaxOffsetY = 0f,
        )
        if (anom.lastIngressTimer > 0.01f) {
          RiftSpriteBaker.drawContactIngressBurstPlume(
            canvas = canvas,
            cx = anom.x,
            cy = anom.y,
            outerRimR = r * 0.88f,
            ingressAngleRad = anom.lastIngressAngle,
            intensity = (anom.lastIngressTimer / 0.58f).coerceIn(0f, 1f),
            outerColor = Color.rgb(236, 72, 153),
            midColor = Color.rgb(0, 245, 212),
            coreColor = Color.rgb(254, 249, 195),
          )
        }
        if (anom.secondaryIngressTimer > 0.01f) {
          RiftSpriteBaker.drawContactIngressBurstPlume(
            canvas = canvas,
            cx = anom.x,
            cy = anom.y,
            outerRimR = r * 0.88f,
            ingressAngleRad = anom.secondaryIngressAngle,
            intensity = (anom.secondaryIngressTimer / 0.58f).coerceIn(0f, 1f) * 0.82f,
            outerColor = Color.rgb(250, 204, 21),
            midColor = Color.rgb(0, 245, 212),
            coreColor = Color.WHITE,
          )
        }
        val ringR = r * 1.08f
        arcRect.set(anom.x - ringR, anom.y - ringR, anom.x + ringR, anom.y + ringR)
        anomalyRingPaint.strokeWidth = 5.4f
        anomalyRingPaint.color = if (anom.life <= 3.0f) Color.parseColor("#EF4444") else Color.parseColor("#FACC15")
        canvas.drawArc(arcRect, -90f, lifeFrac * 360f, false, anomalyRingPaint)

        val unstableHint = "CLEAR RIFT CORE • 3X SHOCKWAVE"
        drawWorldOverheadBanner(
          canvas = canvas,
          text = String.format(java.util.Locale.US, "UNSTABLE RIFT • %.1fs // %s", max(0f, anom.life), unstableHint),
          worldX = anom.x,
          worldY = anom.y - ringR - (20f / safeScale),
          fillColor = if (anom.life <= 3.0f) Color.parseColor("#FB7185") else Color.parseColor("#FACC15"),
          worldScale = worldScale,
          sizeMultiplier = 1.24f,
          alpha = 255,
        )
        continue
      }

      val fadeAlpha = (anom.life / 2.0f).coerceIn(0f, 1f)
      val baseAlphaInt = (255 * fadeAlpha).toInt().coerceIn(0, 255)
      val ingOuter: Int
      val ingMid: Int
      val ingCore: Int
      when (anom.riftKind) {
        PlayfieldRiftKind.VOID_RIFT -> {
          ingOuter = Color.rgb(124, 58, 237)
          ingMid = Color.rgb(236, 72, 153)
          ingCore = Color.rgb(251, 207, 232)
        }
        PlayfieldRiftKind.KINETIC_RIFT -> {
          ingOuter = Color.rgb(20, 184, 166)
          ingMid = Color.rgb(190, 242, 100)
          ingCore = Color.rgb(254, 240, 138)
        }
        PlayfieldRiftKind.STASIS_RIFT -> {
          ingOuter = Color.rgb(147, 51, 234)
          ingMid = Color.rgb(103, 232, 249)
          ingCore = Color.rgb(224, 242, 254)
        }
        PlayfieldRiftKind.STANDARD -> {
          when (anom.type) {
            AnomalyType.PLASMA_RIFT -> {
              ingOuter = Color.rgb(239, 68, 68)
              ingMid = Color.rgb(217, 70, 239)
              ingCore = Color.rgb(255, 228, 230)
            }
            AnomalyType.REPULSOR_RIFT -> {
              ingOuter = Color.rgb(14, 165, 233)
              ingMid = Color.rgb(125, 211, 252)
              ingCore = Color.rgb(240, 249, 255)
            }
            AnomalyType.GRAVITY_RIFT -> {
              ingOuter = Color.rgb(168, 85, 247)
              ingMid = Color.rgb(124, 58, 237)
              ingCore = Color.rgb(243, 232, 255)
            }
            AnomalyType.CHRONO_RIFT -> {
              ingOuter = Color.rgb(217, 119, 6)
              ingMid = Color.rgb(250, 204, 21)
              ingCore = Color.rgb(254, 249, 195)
            }
            else -> {
              ingOuter = Color.rgb(45, 212, 191)
              ingMid = Color.rgb(56, 189, 248)
              ingCore = Color.rgb(240, 253, 250)
            }
          }
        }
      }
      val isPhaseStandard =
        anom.riftKind == PlayfieldRiftKind.STANDARD &&
          (anom.type == AnomalyType.PHASE_RIFT_A || anom.type == AnomalyType.PHASE_RIFT_B)
      val effRimR = if (isPhaseStandard) r * 0.85f * 0.88f else r * 0.88f

      when (anom.riftKind) {
        PlayfieldRiftKind.VOID_RIFT -> {
          RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
            canvas = canvas,
            anom = anom,
            anomalyScale = RiftCalibrationState.anomalyScale,
            fadeAlpha = fadeAlpha,
          )
          drawWorldOverheadBanner(
            canvas = canvas,
            text = "VOID RIFT • 2S CLOAK • ${anom.life.toInt()}s",
            worldX = anom.x,
            worldY = anom.y - r - (18f / safeScale),
            fillColor = Color.parseColor("#F472B6"),
            worldScale = worldScale,
            sizeMultiplier = 1.15f,
            alpha = baseAlphaInt,
          )
        }

        PlayfieldRiftKind.KINETIC_RIFT -> {
          RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
            canvas = canvas,
            anom = anom,
            anomalyScale = RiftCalibrationState.anomalyScale,
            fadeAlpha = fadeAlpha,
          )
          drawWorldOverheadBanner(
            canvas = canvas,
            text = "KINETIC RIFT • 2X SLINGSHOT • ${anom.life.toInt()}s",
            worldX = anom.x,
            worldY = anom.y - r - (18f / safeScale),
            fillColor = Color.parseColor("#BEF264"),
            worldScale = worldScale,
            sizeMultiplier = 1.15f,
            alpha = baseAlphaInt,
          )
        }

        PlayfieldRiftKind.STASIS_RIFT -> {
          RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
            canvas = canvas,
            anom = anom,
            anomalyScale = RiftCalibrationState.anomalyScale,
            fadeAlpha = fadeAlpha,
          )
          drawWorldOverheadBanner(
            canvas = canvas,
            text = "STASIS RIFT • +5 BOUNCE TRAP • ${anom.life.toInt()}s",
            worldX = anom.x,
            worldY = anom.y - r - (18f / safeScale),
            fillColor = Color.parseColor("#67E8F9"),
            worldScale = worldScale,
            sizeMultiplier = 1.15f,
            alpha = baseAlphaInt,
          )
        }

        PlayfieldRiftKind.STANDARD -> {
          when (anom.type) {
            AnomalyType.PLASMA_RIFT -> {
              RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
                canvas = canvas,
                anom = anom,
                anomalyScale = RiftCalibrationState.anomalyScale,
                fadeAlpha = fadeAlpha,
              )
              drawWorldOverheadBanner(
                canvas = canvas,
                text = "PLASMA RIFT • ${anom.life.toInt()}s",
                worldX = anom.x,
                worldY = anom.y - r - 18f,
                fillColor = Color.parseColor("#FB7185"),
                worldScale = worldScale,
                sizeMultiplier = 1.15f,
                alpha = baseAlphaInt,
              )
            }

            AnomalyType.REPULSOR_RIFT -> {
              RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
                canvas = canvas,
                anom = anom,
                anomalyScale = RiftCalibrationState.anomalyScale,
                fadeAlpha = fadeAlpha,
              )
              drawWorldOverheadBanner(
                canvas = canvas,
                text = "REPULSOR RIFT • ${anom.life.toInt()}s",
                worldX = anom.x,
                worldY = anom.y - r - 18f,
                fillColor = Color.parseColor("#7DD3FC"),
                worldScale = worldScale,
                sizeMultiplier = 1.15f,
                alpha = baseAlphaInt,
              )
            }

            AnomalyType.GRAVITY_RIFT -> {
              RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
                canvas = canvas,
                anom = anom,
                anomalyScale = RiftCalibrationState.anomalyScale,
                fadeAlpha = fadeAlpha,
              )
              val baseOffset = 18f / safeScale
              drawWorldOverheadBanner(
                canvas = canvas,
                text = "GRAVITY RIFT • ${anom.life.toInt()}s",
                worldX = anom.x,
                worldY = anom.y - r - baseOffset,
                fillColor = Color.parseColor("#C084FC"),
                worldScale = worldScale,
                sizeMultiplier = 1.15f,
                alpha = baseAlphaInt,
              )
              if (anom.absorbedWeaponCount > 0) {
                val growthPct = ((anom.physicalRadius / RiftCalibrationState.riftPhysicalRadius.coerceAtLeast(120f)) * 100f).toInt()
                val maxTag = if (anom.physicalRadius >= 395f) " // MAX PULL" else ""
                drawWorldOverheadBanner(
                  canvas = canvas,
                  text = "MASS ${growthPct}% (+${anom.absorbedWeaponCount} ABSORBED)$maxTag",
                  worldX = anom.x,
                  worldY = anom.y - r - baseOffset - (22f / safeScale),
                  fillColor = Color.parseColor("#E9D5FF"),
                  worldScale = worldScale,
                  sizeMultiplier = 1.05f,
                  alpha = baseAlphaInt,
                )
              }
            }

            AnomalyType.PHASE_RIFT_A, AnomalyType.PHASE_RIFT_B -> {
              val isNodeA = anom.type == AnomalyType.PHASE_RIFT_A
              val phaseR = r * 0.85f
              val phaseRippleP =
                computeSpaceTimeRippleProgress(
                  monotonicTimeSec = RiftSpriteBaker.currentBakerMonotonicTimeSec(),
                  cyclePeriodSec = 2.6f,
                  phaseOffset = if (isNodeA) 0f else 0.5f,
                )
              drawAnchorSpacetimeRipple(
                canvas = canvas,
                cx = anom.x,
                cy = anom.y,
                baseRadius = phaseR * 0.76f,
                progress = phaseRippleP,
                primaryColor = Color.rgb(6, 182, 212),
                secondaryColor = Color.rgb(0, 245, 212),
                alphaScale = 0.42f * fadeAlpha,
              )
              RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
                canvas = canvas,
                anom = anom,
                anomalyScale = RiftCalibrationState.anomalyScale * 0.85f,
                fadeAlpha = fadeAlpha,
              )
              drawWorldOverheadBanner(
                canvas = canvas,
                text = "PHASE RIFT ${if (isNodeA) "A" else "B"} • ${anom.life.toInt()}s",
                worldX = anom.x,
                worldY = anom.y - phaseR - 18f,
                fillColor = Color.parseColor("#2DD4BF"),
                worldScale = worldScale,
                sizeMultiplier = 1.15f,
                alpha = baseAlphaInt,
              )
            }

            AnomalyType.CHRONO_RIFT -> {
              val fieldR = engine.chronoFieldRadius(anom)
              chronoFieldRingPaint.color = Color.argb((48 * fadeAlpha).toInt().coerceIn(0, 72), 250, 204, 21)
              canvas.drawCircle(anom.x, anom.y, fieldR, chronoFieldRingPaint)
              RiftPlayfieldEntityRenderer.drawScaledPlayfieldRift(
                canvas = canvas,
                anom = anom,
                anomalyScale = RiftCalibrationState.anomalyScale,
                fadeAlpha = fadeAlpha,
              )
              drawWorldOverheadBanner(
                canvas = canvas,
                text = "CHRONO RIFT • 45% BULLET TIME • 1.5X CD • ${anom.life.toInt()}s",
                worldX = anom.x,
                worldY = anom.y - r - 18f,
                fillColor = Color.parseColor("#FACC15"),
                worldScale = worldScale,
                sizeMultiplier = 1.15f,
                alpha = baseAlphaInt,
              )
            }
          }
        }
      }

      val riftAge = anom.maxLife - anom.life
      if (anom.lastIngressTimer > 0.01f || riftAge in 0f..0.85f) {
        val rippleProgress =
          if (riftAge in 0f..0.85f) {
            (riftAge / 0.85f).coerceIn(0f, 1f)
          } else {
            (1f - (anom.lastIngressTimer / 0.62f)).coerceIn(0f, 1f)
          }
        RiftPlayfieldEntityRenderer.drawSpacetimeWarpRipple(
          canvas = canvas,
          cx = anom.x,
          cy = anom.y,
          baseRadius = effRimR * 0.82f,
          progress = rippleProgress,
          primaryColor = ingOuter,
          secondaryColor = ingMid,
          alphaScale = 0.65f * fadeAlpha,
        )
      }

      if (anom.lastIngressTimer > 0.01f) {
        RiftSpriteBaker.drawContactIngressBurstPlume(
          canvas = canvas,
          cx = anom.x,
          cy = anom.y,
          outerRimR = effRimR,
          ingressAngleRad = anom.lastIngressAngle,
          intensity = (anom.lastIngressTimer / 0.62f).coerceIn(0f, 1f) * fadeAlpha,
          outerColor = ingOuter,
          midColor = ingMid,
          coreColor = ingCore,
        )
      }
      if (anom.secondaryIngressTimer > 0.01f) {
        RiftSpriteBaker.drawContactIngressBurstPlume(
          canvas = canvas,
          cx = anom.x,
          cy = anom.y,
          outerRimR = effRimR,
          ingressAngleRad = anom.secondaryIngressAngle,
          intensity = (anom.secondaryIngressTimer / 0.62f).coerceIn(0f, 1f) * fadeAlpha * 0.82f,
          outerColor = ingOuter,
          midColor = ingMid,
          coreColor = ingCore,
        )
      }
    }

    // 7. AimingTelegraphSystem — Spread Cones & 2-Bounce Raycast Prediction
    val telegraphScale = RiftCalibrationState.aimTelegraphScale
    if (p.respawnTimer <= 0f && p.canFire) {
      val rightStickAimOnly =
        RiftCalibrationState.gamepadConnected &&
          gamepadRightStickActive &&
          engine.fireStickHasAimVector &&
          !engine.isCancelActive
      if ((engine.fireStickActive && !engine.isCancelActive) || rightStickAimOnly) {
        val activeAimAngle =
          when {
            p.independentAimActive -> p.weaponAngle
            RiftCalibrationState.gamepadConnected -> p.angle
            else -> engine.findQuickTapAutoAimAngle(p)
          }
        val hasMultiShot = (p.spec.supportsNativeMultifire && p.multifireOn) || p.multiShotCharges > 0
        val streams =
          when {
            p.shipId == 3 && !hasMultiShot -> 1
            p.shipId == 3 && p.multiShotCharges > 0 -> 5
            p.shipId == 3 && hasMultiShot -> 3
            p.shipId == 5 && !hasMultiShot -> 2
            p.shipId == 5 && p.multiShotCharges > 0 -> 5
            p.shipId == 5 && hasMultiShot -> 4
            hasMultiShot -> p.spec.primaryStreams + 2
            else -> p.spec.primaryStreams
          }
        val spreadRad =
          if (hasMultiShot) max(0.11f, p.spec.primarySpreadRad * 1.4f) else p.spec.primarySpreadRad

        if (streams > 1 && spreadRad > 0.03f) {
          val halfConeDeg = (spreadRad * (streams - 1) * 0.5f) * (180f / PI.toFloat())
          val centerDeg = activeAimAngle * (180f / PI.toFloat())
          val coneR = 440f * telegraphScale
          arcRect.set(p.x - coneR, p.y - coneR, p.x + coneR, p.y + coneR)
          canvas.drawArc(arcRect, centerDeg - halfConeDeg, halfConeDeg * 2f, true, spreadConePaint)
        }

        val gunBounces = p.spec.primaryBounces + (if (p.hasBouncingBulletsUpgrade) 1 else 0)
        if (gunBounces > 0) {
          val pts = engine.computeBounceTrajectory(p, activeAimAngle, maxBounces = 2, segmentMaxLen = 540f * telegraphScale)
          drawRaycastTrajectory(canvas, pts, Color.parseColor("#38BDF8"))
        } else {
          val ax = p.x + cos(activeAimAngle) * (500f * telegraphScale)
          val ay = p.y + sin(activeAimAngle) * (500f * telegraphScale)
          canvas.drawLine(p.x, p.y, ax, ay, aimGuidePaint)
        }
      }

      if (engine.bombStickActive && !engine.isBombCancelActive && p.spec.hasBomb) {
        drawAbilityAimGhost(
          canvas = canvas,
          p = p,
          abilityType = p.spec.bombType,
          aimAngle = engine.bombStickAngle,
          dragFrac = if (bombHasExitedDeadzone) engine.bombStickDragFrac else 0f,
          telegraphScale = telegraphScale,
          bounces = max(1, p.spec.bombBounces),
        )
      }
      if (engine.specialStickActive && !engine.isSpecialCancelActive && (p.specialWeaponCharges > 0 || p.lanceBeamActive || p.tractorBeamActive)) {
        val specType =
          when {
            p.lanceBeamActive -> "LANCE_BEAM"
            p.tractorBeamActive -> "TRACTOR_BEAM"
            else -> RiftCodex.normalizeSpecialBuffId(p.specialWeaponType)
          }
        drawAbilityAimGhost(
          canvas = canvas,
          p = p,
          abilityType = specType,
          aimAngle = engine.specialStickAngle,
          dragFrac = if (specialHasExitedDeadzone) engine.specialStickDragFrac else 0f,
          telegraphScale = telegraphScale,
          bounces = 2,
        )
      }
    }

    // 7b. Permanent Placed 2.5D Anchored Rift Bulkhead Barriers (stay until round/match reset)
    for (bw in engine.brickWalls) {
      if (bw.x + bw.w < viewLeft - 56f || bw.x > viewRight + 56f ||
        bw.y + bw.h < viewTop - 56f || bw.y > viewBottom + 56f
      ) {
        continue
      }
      val isFriendlyWall = bw.ownerId == p.id || bw.freq == p.freq
      drawPermanentBarrier3D(canvas, bw, isFriendlyWall, effectiveCamX, effectiveCamY)
    }

    // 7c. Eclipse Stasis Bubbles (Two-Way Volumetric Storm-Cloud & Fracture-Lightning Containment Domes: 275px radius, 6.0s lifespan)
    val bubbleRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.ECLIPSE_STASIS_BUBBLE)
    val bubbleTrim = VisualElementRecipe.parseHexColorSafe(bubbleRec.trimHex, Color.rgb(244, 114, 182))
    val bubbleOpacity = bubbleRec.surfaceOpacity.coerceIn(0.25f, 1f)
    for (ib in engine.interdictorBubbles) {
      val r = ib.radius * bubbleRec.pixelScale.coerceIn(0.6f, 1.6f)
      if (ib.x + r < viewLeft - 40f || ib.x - r > viewRight + 40f ||
        ib.y + r < viewTop - 40f || ib.y - r > viewBottom + 40f
      ) {
        continue
      }
      val lifeFade = (ib.life / 1.5f).coerceIn(0.25f, 1f)
      RiftPlayfieldEntityRenderer.drawStasisContainmentDome(
        canvas = canvas,
        cx = ib.x,
        cy = ib.y,
        radius = r,
        timeSec = monoTimeSec,
        fadeAlpha = lifeFade,
        lastIngressAngle = ib.lastIngressAngle,
        lastIngressTimer = ib.lastIngressTimer,
        secondaryIngressAngle = ib.secondaryIngressAngle,
        secondaryIngressTimer = ib.secondaryIngressTimer,
      )

      val safeScale = worldScale.coerceAtLeast(0.15f)
      drawWorldOverheadBanner(
        canvas = canvas,
        text = "STASIS • ${String.format(java.util.Locale.US, "%.1fs", ib.life)}",
        worldX = ib.x,
        worldY = ib.y - r - (16f / safeScale),
        fillColor = bubbleTrim,
        worldScale = worldScale,
        sizeMultiplier = 1.20f,
        alpha = (240 * lifeFade * bubbleOpacity).toInt().coerceIn(0, 255),
      )
    }

    // 7d. Flux Conduit Zones (240px allied Flux recharge fields; emerald-cyan for allies, amber-red for hostiles)
    for (zone in engine.fluxRegenZones) {
      val r = zone.radius
      if (zone.x + r < viewLeft - 40f || zone.x - r > viewRight + 40f ||
        zone.y + r < viewTop - 40f || zone.y - r > viewBottom + 40f
      ) {
        continue
      }
      val ownerShip = engine.ships.firstOrNull { it.id == zone.ownerId }
      val isAlliedZone =
        zone.ownerId == p.id ||
          (ownerShip != null && engine.areAllied(p, ownerShip)) ||
          (engine.isTeamBasedRankedMode() && zone.ownerFreq == p.freq)
      val fade = (zone.life / 1.4f).coerceIn(0.25f, 1f)
      val rimCol = if (isAlliedZone) Color.parseColor("#00F5D4") else Color.parseColor("#FB7185")
      val lifeFrac = (zone.life / zone.maxLife.coerceAtLeast(0.1f)).coerceIn(0f, 1f)

      RiftPlayfieldEntityRenderer.drawFluxConduitField(
        canvas = canvas,
        cx = zone.x,
        cy = zone.y,
        radius = r,
        lifeFrac = lifeFrac,
        timeSec = monoTimeSec,
        isAllied = isAlliedZone,
      )

      val safeScale = worldScale.coerceAtLeast(0.15f)
      drawWorldOverheadBanner(
        canvas = canvas,
        text = "CONDUIT • ${String.format(java.util.Locale.US, "%.1fs", zone.life)}",
        worldX = zone.x,
        worldY = zone.y - r - (16f / safeScale),
        fillColor = rimCol,
        worldScale = worldScale,
        sizeMultiplier = 1.15f,
        alpha = (235 * fade).roundToInt().coerceIn(0, 255),
      )
    }

    // 8. Distinct Per-Ship Primary Projectiles + Station Defense Nova Bolts (scaled by engine.getEffectiveProjectileScale())
    val projScale = engine.getEffectiveProjectileScale()
    val nowSpinRad = engine.traumaTimeSec * (PI.toFloat() * 2f / 0.9f)
    val bulletsList = engine.bullets
    for (bi in 0 until bulletsList.size) {
      val b = bulletsList[bi]
      if (b.x < viewLeft - 40f || b.x > viewRight + 40f || b.y < viewTop - 40f || b.y > viewBottom + 40f) continue

      if (b.ownerId.startsWith("station_")) {
        val speed = hypot(b.vx, b.vy).coerceAtLeast(1f)
        val dirX = b.vx / speed
        val dirY = b.vy / speed
        val isCascade = b.ownerId == "station_cascade"
        val len = (if (isCascade) 27f else 31f) * projScale
        val tailX = b.x - dirX * len
        val tailY = b.y - dirY * len
        shotDarkHaloStrokePaint.strokeWidth = (if (isCascade) 11.4f else 12.2f) * projScale
        canvas.drawLine(b.x, b.y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(b.x, b.y, 8.4f * projScale, shotDarkHaloFillPaint)
        bulletPaint.color = if (isCascade) Color.parseColor("#38BDF8") else Color.parseColor("#FACC15")
        bulletPaint.strokeWidth = (if (isCascade) 5.6f else 6.4f) * projScale
        bulletCorePaint.strokeWidth = 2.6f * projScale
        canvas.drawLine(b.x, b.y, tailX, tailY, bulletPaint)
        canvas.drawLine(b.x, b.y, tailX, tailY, bulletCorePaint)
        bombPaint.color = if (isCascade) Color.parseColor("#FACC15") else Color.parseColor("#EF4444")
        canvas.drawCircle(b.x, b.y, 4.8f * projScale, bombPaint)
        continue
      }

      val archetype = RiftPlayfieldEntityRenderer.resolvePrimaryArchetypeForShip(b.ownerShipId)
      val isOverchargedShot = b.weaponLabel.contains("Overcharged")
      drawPrimaryShotDarkHalo(
        canvas = canvas,
        x = b.x,
        y = b.y,
        vx = b.vx,
        vy = b.vy,
        archetype = archetype,
        projScale = projScale,
        isOvercharged = isOverchargedShot,
      )
      RiftPlayfieldEntityRenderer.drawPrimaryProjectile(
        canvas = canvas,
        x = b.x,
        y = b.y,
        vx = b.vx,
        vy = b.vy,
        archetype = archetype,
        colorInt = b.color,
        projScale = projScale,
        nowSpinRad = nowSpinRad,
        isOvercharged = isOverchargedShot,
        streamIndex = bi,
      )
    }

    // 9. Distinct Per-Ship Secondary Warheads, Mines, Seeker Torpedoes & Infinite Proximity-Lock Missiles (scaled by projScale)
    for (bm in engine.bombs) {
      val cullPad = if (bm.isInfiniteProxMissile) bm.proxLockRadius + 60f else 95f
      if (bm.x < viewLeft - cullPad || bm.x > viewRight + cullPad || bm.y < viewTop - cullPad || bm.y > viewBottom + cullPad) {
        continue
      }
      drawSecondaryOrdnanceDarkHalo(
        canvas = canvas,
        type = bm.type,
        x = bm.x,
        y = bm.y,
        vx = bm.vx,
        vy = bm.vy,
        radius = bm.radius,
        projScale = projScale,
      )
      when (bm.type) {
        "SIEGE" -> {
          RiftPlayfieldEntityRenderer.drawSecondaryOrdnance(
            canvas = canvas,
            type = "SIEGE",
            x = bm.x,
            y = bm.y,
            vx = bm.vx,
            vy = bm.vy,
            radius = bm.radius,
            projScale = projScale,
            tSec = tSec,
            nowSpinRad = nowSpinRad,
          )
        }

        "PROX" -> {
          // Valkyrie Proximity Flak Bomb: 18px Octagonal Shrapnel Warhead with 8 outward fins + pulsing dashed 95px trigger ring
          val r = 17f * projScale
          val proxRingR = 95f * projScale
          safeDashPaint.color = Color.argb(165, 251, 113, 133)
          safeDashPaint.strokeWidth = 2.2f
          canvas.drawCircle(bm.x, bm.y, proxRingR, safeDashPaint)

          // 8 outward shrapnel fins
          bulletPaint.color = Color.parseColor("#FB7185")
          bulletPaint.strokeWidth = 3.6f * projScale
          for (i in 0 until 8) {
            val a = -nowSpinRad * 0.8f + i * (PI.toFloat() * 0.25f)
            val fx = bm.x + cos(a) * (r * 1.38f)
            val fy = bm.y + sin(a) * (r * 1.38f)
            canvas.drawLine(bm.x, bm.y, fx, fy, bulletPaint)
          }

          // Octagonal crimson-coral body + white-gold core
          plumePath.reset()
          for (i in 0 until 8) {
            val a = i * (PI.toFloat() * 0.25f)
            val ox = bm.x + cos(a) * r
            val oy = bm.y + sin(a) * r
            if (i == 0) plumePath.moveTo(ox, oy) else plumePath.lineTo(ox, oy)
          }
          plumePath.close()
          bombPaint.color = Color.parseColor("#E11D48")
          canvas.drawPath(plumePath, bombPaint)
          bombPaint.color = Color.parseColor("#FDE047")
          canvas.drawCircle(bm.x, bm.y, r * 0.46f, bombPaint)
        }

        "BOUNCE" -> {
          // Ricochet Bounce Bomb: 17px Emerald-Gold Gyro Sphere with dual counter-rotating gyroscopic bounce rings
          val r = 17f * projScale
          bombRingPaint.strokeWidth = 2.8f * projScale
          bombRingPaint.color = Color.parseColor("#10B981")
          arcRect.set(bm.x - r * 1.32f, bm.y - r * 1.32f, bm.x + r * 1.32f, bm.y + r * 1.32f)
          val deg = (nowSpinRad * 180f / PI.toFloat())
          canvas.drawArc(arcRect, deg, 120f, false, bombRingPaint)
          canvas.drawArc(arcRect, deg + 180f, 120f, false, bombRingPaint)

          bombRingPaint.color = Color.parseColor("#FACC15")
          arcRect.set(bm.x - r * 1.05f, bm.y - r * 1.05f, bm.x + r * 1.05f, bm.y + r * 1.05f)
          canvas.drawArc(arcRect, -deg + 45f, 110f, false, bombRingPaint)
          canvas.drawArc(arcRect, -deg + 225f, 110f, false, bombRingPaint)

          bombPaint.color = Color.parseColor("#10B981")
          canvas.drawCircle(bm.x, bm.y, r * 0.72f, bombPaint)
          bombPaint.color = Color.parseColor("#FEF08A")
          canvas.drawCircle(bm.x, bm.y, r * 0.36f, bombPaint)
        }

        "MINE" -> {
          RiftPlayfieldEntityRenderer.drawSecondaryOrdnance(
            canvas = canvas,
            type = "MINE",
            x = bm.x,
            y = bm.y,
            vx = bm.vx,
            vy = bm.vy,
            radius = bm.radius,
            projScale = projScale,
            tSec = engine.traumaTimeSec,
            nowSpinRad = nowSpinRad,
          )
        }

        "MISSILE" -> {
          // Seeker Torpedo: Elongated finned homing torpedo fuselage aligned to (bm.vx, bm.vy) + twin exhaust plumes
          val spd = hypot(bm.vx, bm.vy).coerceAtLeast(1f)
          val dx = bm.vx / spd
          val dy = bm.vy / spd
          val px = -dy
          val py = dx
          val len = 24f * projScale
          val wid = 9f * projScale

          // Twin afterburner exhaust plumes
          for (side in listOf(-0.45f, 0.45f)) {
            val ex0 = bm.x - dx * (len * 0.55f) + px * (wid * side)
            val ey0 = bm.y - dy * (len * 0.55f) + py * (wid * side)
            val ex1 = ex0 - dx * (22f * projScale)
            val ey1 = ey0 - dy * (22f * projScale)
            bulletPaint.color = Color.parseColor("#FB923C")
            bulletPaint.strokeWidth = 4.2f * projScale
            canvas.drawLine(ex0, ey0, ex1, ey1, bulletPaint)
          }

          // Finned torpedo fuselage
          plumePath.reset()
          plumePath.moveTo(bm.x + dx * len, bm.y + dy * len)
          plumePath.lineTo(bm.x - dx * (len * 0.5f) + px * wid, bm.y - dy * (len * 0.5f) + py * wid)
          plumePath.lineTo(bm.x - dx * (len * 0.3f), bm.y - dy * (len * 0.3f))
          plumePath.lineTo(bm.x - dx * (len * 0.5f) - px * wid, bm.y - dy * (len * 0.5f) - py * wid)
          plumePath.close()
          bombPaint.color = Color.parseColor("#EF4444")
          canvas.drawPath(plumePath, bombPaint)
          bombPaint.color = Color.WHITE
          canvas.drawCircle(bm.x + dx * (len * 0.35f), bm.y + dy * (len * 0.35f), 3.8f * projScale, bombPaint)
        }

        "PROX_MISSILE" -> {
          // Infinite Proximity-Lock Missile: Visible 340px Influence Ring + Dynamic Re-Lock Tether + Solar-Gold/Cyan Warhead
          val lockR = bm.proxLockRadius.coerceAtLeast(220f)
          val hasLock = bm.targetShipId.isNotEmpty()
          val ringCol = if (hasLock) Color.parseColor("#FACC15") else Color.parseColor("#38BDF8")
          val ringPulse = 0.5f + 0.5f * sin(tSec * (if (hasLock) 8.5f else 3.2f))

          // Subtle translucent influence field fill + crisp segmented proximity ring
          anomalyFillPaint.color =
            Color.argb(
              if (hasLock) 18 else 11,
              Color.red(ringCol),
              Color.green(ringCol),
              Color.blue(ringCol),
            )
          canvas.drawCircle(bm.x, bm.y, lockR, anomalyFillPaint)

          safeDashPaint.color =
            Color.argb(
              (115f + 65f * ringPulse).roundToInt().coerceIn(85, 195),
              Color.red(ringCol),
              Color.green(ringCol),
              Color.blue(ringCol),
            )
          safeDashPaint.strokeWidth = if (hasLock) 2.6f else 2.0f
          canvas.drawCircle(bm.x, bm.y, lockR, safeDashPaint)

          arcRect.set(bm.x - lockR, bm.y - lockR, bm.x + lockR, bm.y + lockR)
          bombRingPaint.strokeWidth = 3.0f
          bombRingPaint.color =
            Color.argb(185, Color.red(ringCol), Color.green(ringCol), Color.blue(ringCol))
          val rotDeg = (tSec * (if (hasLock) 72f else 32f)) % 360f
          for (seg in 0 until 4) {
            canvas.drawArc(arcRect, rotDeg + seg * 90f, 22f, false, bombRingPaint)
          }

          if (hasLock) {
            val lockedShip = engine.ships.firstOrNull { it.id == bm.targetShipId && it.respawnTimer <= 0f }
            if (lockedShip != null && !lockedShip.isCloaked) {
              safeDashPaint.color = Color.argb(145, 250, 204, 21)
              safeDashPaint.strokeWidth = 1.8f
              canvas.drawLine(bm.x, bm.y, lockedShip.x, lockedShip.y, safeDashPaint)
            }
          }

          val spd = hypot(bm.vx, bm.vy).coerceAtLeast(1f)
          val dx = bm.vx / spd
          val dy = bm.vy / spd
          val px = -dy
          val py = dx
          val len = 25f * projScale
          val wid = 10f * projScale

          // Twin cyan-gold plasma exhaust trails
          for (side in listOf(-0.46f, 0.46f)) {
            val ex0 = bm.x - dx * (len * 0.52f) + px * (wid * side)
            val ey0 = bm.y - dy * (len * 0.52f) + py * (wid * side)
            bulletPaint.color = Color.parseColor("#00F5D4")
            bulletPaint.strokeWidth = 4.0f * projScale
            canvas.drawLine(ex0, ey0, ex0 - dx * (24f * projScale), ey0 - dy * (24f * projScale), bulletPaint)
          }

          plumePath.reset()
          plumePath.moveTo(bm.x + dx * len, bm.y + dy * len)
          plumePath.lineTo(bm.x - dx * (len * 0.50f) + px * wid, bm.y - dy * (len * 0.50f) + py * wid)
          plumePath.lineTo(bm.x - dx * (len * 0.26f), bm.y - dy * (len * 0.26f))
          plumePath.lineTo(bm.x - dx * (len * 0.50f) - px * wid, bm.y - dy * (len * 0.50f) - py * wid)
          plumePath.close()
          bombPaint.color = Color.parseColor("#FACC15")
          canvas.drawPath(plumePath, bombPaint)
          bombRingPaint.strokeWidth = 1.8f * projScale
          bombRingPaint.color = Color.parseColor("#00F5D4")
          canvas.drawPath(plumePath, bombRingPaint)
          bombPaint.color = Color.WHITE
          canvas.drawCircle(bm.x + dx * (len * 0.34f), bm.y + dy * (len * 0.34f), 4.0f * projScale, bombPaint)
        }

        "CHAKRAM" -> {
          RiftPlayfieldEntityRenderer.drawSecondaryOrdnance(
            canvas = canvas,
            type = "CHAKRAM",
            x = bm.x,
            y = bm.y,
            vx = bm.vx,
            vy = bm.vy,
            radius = bm.radius,
            projScale = projScale,
            tSec = tSec,
            nowSpinRad = nowSpinRad,
            ownerHash = bm.ownerId.hashCode(),
          )
        }

        else -> {
          val c =
            when (bm.type) {
              "EMP" -> Color.parseColor("#B388FF")
              "CUSTOM_ORB" -> if (bm.customColor != 0) bm.customColor else Color.parseColor("#22D3EE")
              else -> Color.parseColor("#FBBF24")
            }
          val tailX = bm.x - bm.vx * 0.05f
          val tailY = bm.y - bm.vy * 0.05f
          bulletPaint.color = c
          bulletPaint.strokeWidth = 7.5f * projScale
          canvas.drawLine(bm.x, bm.y, tailX, tailY, bulletPaint)
          bombRingPaint.color = Color.argb(150, Color.red(c), Color.green(c), Color.blue(c))
          val auraR =
            if (bm.customEffect != CustomBuffEffect.NONE && bm.customBlastRadius > 0f) {
              (bm.customBlastRadius * 0.35f).coerceIn(bm.radius + 12f, 110f)
            } else {
              bm.radius + 12f
            }
          canvas.drawCircle(bm.x, bm.y, auraR * projScale, bombRingPaint)
          bombPaint.color = c
          canvas.drawCircle(bm.x, bm.y, bm.radius * projScale, bombPaint)
          bombPaint.color = Color.WHITE
          canvas.drawCircle(bm.x, bm.y, bm.radius * 0.44f * projScale, bombPaint)
        }
      }
    }

    // 9a. 5-Drone Autonomous Zig-Zagging SWARM Drones (3D Delta Chassis + Twin Plasma Trails)
    for (dr in engine.swarmDrones) {
      if (dr.x < viewLeft - 70f || dr.x > viewRight + 70f || dr.y < viewTop - 70f || dr.y > viewBottom + 70f) {
        continue
      }
      val droneVx = cos(dr.angle) * 320f
      val droneVy = sin(dr.angle) * 320f
      drawSecondaryOrdnanceDarkHalo(
        canvas = canvas,
        type = "SWARM_DRONE",
        x = dr.x,
        y = dr.y,
        vx = droneVx,
        vy = droneVy,
        radius = 16f,
        projScale = projScale,
      )
      val isFriendlyDrone = engine.isDroneAlliedWithShip(dr, p)
      RiftPlayfieldEntityRenderer.drawSecondaryOrdnance(
        canvas = canvas,
        type = "SWARM_DRONE",
        x = dr.x,
        y = dr.y,
        vx = droneVx,
        vy = droneVy,
        radius = 16f,
        projScale = projScale,
        tSec = tSec,
        nowSpinRad = nowSpinRad,
        isFriendly = isFriendlyDrone,
      )
    }

    // 9b. Decoy Hologram Clones (Render identically to real ships for enemies; subtle cyan ring for owner/allies)
    for (dc in engine.decoys) {
      if (dc.x < viewLeft - 110f || dc.x > viewRight + 110f || dc.y < viewTop - 110f || dc.y > viewBottom + 110f) {
        continue
      }
      val isFriendlyDecoy =
        dc.ownerId == p.id ||
          (p.armadaName.isNotEmpty() && dc.armadaName == p.armadaName) ||
          (p.syndicateTag != "GUEST" && dc.syndicateTag == p.syndicateTag)
      val bmp =
        RiftSpriteBaker.getShipSprite(
          shipId = dc.shipId,
          isAllied = isFriendlyDecoy,
          isHitFlashing = false,
        )
      val halfBmp = bmp.width * 0.5f
      val decoyVisualScale = 1.25f * RiftCalibrationState.shipScale
      val decoyPulsarMult = if (dc.shipId == 1) 1.38f else 1.0f
      val drawScale = ((88f * decoyPulsarMult) / bmp.width.toFloat()) * decoyVisualScale
      val renderHeadingRad = if (hypot(dc.vx, dc.vy) > 2f) atan2(dc.vy, dc.vx) else dc.angle
      shipMatrix.reset()
      shipMatrix.postTranslate(-halfBmp, -halfBmp)
      shipMatrix.postScale(drawScale, drawScale)
      shipMatrix.postRotate(renderHeadingRad * 180f / PI.toFloat())
      shipMatrix.postTranslate(dc.x, dc.y)
      if (isFriendlyDecoy) {
        buffGlowPaint.alpha = 185
        canvas.drawBitmap(bmp, shipMatrix, buffGlowPaint)
        bombRingPaint.color = Color.argb(175, 56, 189, 248)
        canvas.drawCircle(dc.x, dc.y, 44f * decoyVisualScale, bombRingPaint)
      } else {
        canvas.drawBitmap(bmp, shipMatrix, null)
      }

      if (overwatchLabelAlphaFactor > 0.02f) {
        val safeWorldScale = worldScale.coerceAtLeast(0.15f)
        val baseTextScale = engine.playfieldTextScale * RiftCalibrationState.labelTextScale
        val callsignTextSize = (RiftCalibrationState.nametagFontSizePx * 0.5f * dpDensity * baseTextScale) / safeWorldScale
        val radialDist = (44f * decoyVisualScale + 10f) * RiftCalibrationState.labelDistanceOffset
        val tagStr = if (dc.armadaName.isNotEmpty()) "[${dc.armadaName}]" else "[${dc.syndicateTag.ifEmpty { "GUEST" }}]"
        val labelText = if (isFriendlyDecoy) "[PHANTOM] ${dc.callsign}" else "$tagStr ${dc.callsign} • ${dc.bounty}"
        val decoyAlpha = (240f * overwatchLabelAlphaFactor).roundToInt().coerceIn(0, 255)
        shipLabelStrokePaint.strokeWidth = (1.7f * dpDensity * baseTextScale) / safeWorldScale
        shipLabelStrokePaint.textSize = callsignTextSize
        shipLabelStrokePaint.alpha = decoyAlpha
        shipLabelStrokePaint.textAlign = Paint.Align.CENTER
        shipLabelFillPaint.textSize = callsignTextSize
        shipLabelFillPaint.alpha = decoyAlpha
        shipLabelFillPaint.textAlign = Paint.Align.CENTER
        shipLabelFillPaint.color = if (isFriendlyDecoy) Color.parseColor("#38BDF8") else Color.parseColor("#F87171")
        canvas.drawText(labelText, dc.x, dc.y + radialDist + callsignTextSize * 0.85f, shipLabelStrokePaint)
        canvas.drawText(labelText, dc.x, dc.y + radialDist + callsignTextSize * 0.85f, shipLabelFillPaint)
      }
    }

    // 9b. Phase Dash Holographic Cyan Afterimages (spatial blink echoes)
    for (pa in engine.phaseAfterimages) {
      if (pa.x < viewLeft - 110f || pa.x > viewRight + 110f || pa.y < viewTop - 110f || pa.y > viewBottom + 110f) {
        continue
      }
      val echoBmp =
        RiftSpriteBaker.getShipSprite(
          shipId = pa.shipId,
          isAllied = pa.isAllied,
          isHitFlashing = false,
        )
      val halfEcho = echoBmp.width * 0.5f
      val echoPulsarMult = if (pa.shipId == 1) 1.38f else 1.0f
      val echoScale = ((88f * echoPulsarMult) / echoBmp.width.toFloat()) * (1.25f * RiftCalibrationState.shipScale)
      val normLife = (pa.life / pa.maxLife).coerceIn(0f, 1f)
      shipMatrix.reset()
      shipMatrix.postTranslate(-halfEcho, -halfEcho)
      shipMatrix.postScale(echoScale, echoScale)
      shipMatrix.postRotate(pa.angleRad * 180f / PI.toFloat())
      shipMatrix.postTranslate(pa.x, pa.y)
      phaseEchoPaint.alpha = (normLife * 195f).toInt().coerceIn(0, 255)
      canvas.drawBitmap(echoBmp, shipMatrix, phaseEchoPaint)
    }

    // 10. 2x Playfield 3D Metallic Ship Sprites (88px) + Active Tractor Webs & Continuous Lance Beams + 3D Turn Banking:
    val shipsToRender: List<ShipEntity> =
      if (engine.hasJoinedMatch || isHubOverwatchMode || engine.isHubOverwatchActive) {
        engine.ships
      } else {
        singleShipScratchList.clear()
        singleShipScratchList.add(p)
        singleShipScratchList
      }
    for (beamOwner in shipsToRender) {
      if (beamOwner.respawnTimer > 0f) continue
      val aimRad =
        when {
          beamOwner.beamAimActive -> beamOwner.beamAimAngle
          beamOwner.independentAimActive -> beamOwner.weaponAngle
          else -> beamOwner.angle
        }
      val muzzleX = beamOwner.x + cos(aimRad) * (beamOwner.radius * 0.85f)
      val muzzleY = beamOwner.y + sin(aimRad) * (beamOwner.radius * 0.85f)

      // 10-pre-A: Toggleable Tractor Beam Laser Web (scanning cone or braided snare web pulling caught ship)
      if (beamOwner.tractorBeamActive) {
        val caught =
          if (beamOwner.tractorTargetShipId.isNotEmpty()) {
            engine.ships.firstOrNull { it.id == beamOwner.tractorTargetShipId && it.respawnTimer <= 0f }
          } else {
            null
          }
        if (caught != null) {
          RiftPlayfieldEntityRenderer.drawTractorWeb(
            canvas = canvas,
            muzzleX = muzzleX,
            muzzleY = muzzleY,
            targetX = caught.x,
            targetY = caught.y,
            targetRadius = caught.radius,
            tSec = tSec,
          )
        } else {
          // Scanning laser-web emitter cone ahead of ship
          val scanRange = 540f
          val halfCone = 0.40f
          val leftX = muzzleX + cos(aimRad - halfCone) * scanRange
          val leftY = muzzleY + sin(aimRad - halfCone) * scanRange
          val rightX = muzzleX + cos(aimRad + halfCone) * scanRange
          val rightY = muzzleY + sin(aimRad + halfCone) * scanRange
          safeDashPaint.color = Color.argb(120, 52, 211, 153)
          safeDashPaint.strokeWidth = 1.8f
          canvas.drawLine(muzzleX, muzzleY, leftX, leftY, safeDashPaint)
          canvas.drawLine(muzzleX, muzzleY, rightX, rightY, safeDashPaint)
          arcRect.set(muzzleX - scanRange, muzzleY - scanRange, muzzleX + scanRange, muzzleY + scanRange)
          val startDeg = ((aimRad - halfCone) * 180f / PI.toFloat())
          val sweepDeg = (halfCone * 2f * 180f / PI.toFloat())
          anomalyRingPaint.strokeWidth = 2.2f
          anomalyRingPaint.color = Color.argb(135, 0, 245, 212)
          canvas.drawArc(arcRect, startDeg, sweepDeg, false, anomalyRingPaint)
          val innerArcR = scanRange * (0.35f + 0.55f * ((tSec * 1.35f) % 1.0f))
          arcRect.set(muzzleX - innerArcR, muzzleY - innerArcR, muzzleX + innerArcR, muzzleY + innerArcR)
          anomalyRingPaint.strokeWidth = 1.6f
          anomalyRingPaint.color = Color.argb(95, 52, 211, 153)
          canvas.drawArc(arcRect, startDeg, sweepDeg, false, anomalyRingPaint)
        }
      }

      // 10-pre-B: Toggleable Continuous Lance Beam (stops cleanly at first ship/obstacle impact point!)
      if (beamOwner.lanceBeamActive) {
        val endX =
          if (beamOwner.lanceRenderEndX != 0f || beamOwner.lanceRenderEndY != 0f) {
            beamOwner.lanceRenderEndX
          } else {
            muzzleX + cos(aimRad) * 760f
          }
        val endY =
          if (beamOwner.lanceRenderEndX != 0f || beamOwner.lanceRenderEndY != 0f) {
            beamOwner.lanceRenderEndY
          } else {
            muzzleY + sin(aimRad) * 760f
          }
        RiftPlayfieldEntityRenderer.drawLanceBeam(
          canvas = canvas,
          muzzleX = muzzleX,
          muzzleY = muzzleY,
          endX = endX,
          endY = endY,
          widthPx = beamOwner.lanceRenderWidthPx,
          tSec = tSec,
        )
      }
    }
    // Compute the sector's top-Resonance Leader ship (strictly above match average) for Resonance Leader Halos
    var resonanceTotal = 0L
    var resonanceShipCount = 0
    var topLeaderResonance = -1
    var topResonanceLeaderId: String? = null
    for (cand in shipsToRender) {
      if (cand.respawnTimer > 0f) continue
      val candRes =
        when {
          cand.isLocalPlayer ->
            engine.getShipResonance(cand.shipId).let { if (it > 0) it else engine.liveResonance }
          cand.isHuman -> cand.liveResonanceRating
          else ->
            max(
              cand.liveResonanceRating,
              (cand.kills * 16 + max(0, cand.bounty - 100) / 4 - cand.deaths * 4).coerceAtLeast(0),
            )
        }
      resonanceTotal += candRes
      resonanceShipCount++
      if (candRes > topLeaderResonance) {
        topLeaderResonance = candRes
        topResonanceLeaderId = cand.id
      }
    }
    val avgSectorResonance = if (resonanceShipCount > 0) resonanceTotal.toFloat() / resonanceShipCount.toFloat() else 0f
    if (topLeaderResonance <= 0 || topLeaderResonance.toFloat() <= avgSectorResonance) {
      topResonanceLeaderId = null
    }

    val shipAuraRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.SHIP_AURA_LABELS)

    for (s in shipsToRender) {
      if (s.respawnTimer > 0f) continue
      if (s.x < viewLeft - 110f || s.x > viewRight + 110f || s.y < viewTop - 110f || s.y > viewBottom + 110f) {
        continue
      }

      val isFriendly = engine.areAllied(p, s)
      if (s.isCloaked && !isFriendly && !s.isLocalPlayer) {
        // Complete playfield + nametag invisibility against enemies while Stealth Cloak is active!
        continue
      }

      // 2x 3D Metallic Ship Sprite (88f world units) with Live Ship Skins 0..5, Dynamic 3D Turn Banking & 360° Barrel Roll
      val resolvedSkin =
        if (s.isLocalPlayer) RiftSpriteBaker.activeHullTrimStyle.coerceIn(0, 5)
        else s.equippedHullSkin.coerceIn(0, 5)
      val bmp =
        RiftSpriteBaker.getShipSprite(
          shipId = s.shipId,
          isAllied = isFriendly,
          isHitFlashing = false,
          trimStyleOverride = resolvedSkin,
        )
      val halfBmp = bmp.width * 0.5f
      val shipVisualScale = 1.25f * RiftCalibrationState.shipScale
      val pulsarPlayfieldScale = if (s.shipId == 1) 1.38f else 1.0f
      val hullDrawSize = 88f * shipVisualScale * pulsarPlayfieldScale
      val drawScale = hullDrawSize / bmp.width.toFloat()
      val renderHeadingRad = if (hypot(s.vx, s.vy) > 2f) atan2(s.vy, s.vx) else s.angle
      val renderHeadingDeg = renderHeadingRad * 180f / PI.toFloat()

      val barrelProgress =
        if (s.barrelRollTimer > 0f) {
          (1f - (s.barrelRollTimer / s.barrelRollDuration.coerceAtLeast(0.1f))).coerceIn(0f, 1f)
        } else {
          0f
        }
      val easedBarrel = barrelProgress * barrelProgress * (3f - 2f * barrelProgress)
      val barrelRad =
        if (s.barrelRollTimer > 0f) easedBarrel * (PI.toFloat() * 2f) * s.barrelRollDir else 0f
      val totalRollRad = (s.visualBankRoll * 0.72f) + barrelRad
      val cosRoll = cos(totalRollRad)
      val sinRoll = sin(totalRollRad)
      val lateralScaleY = kotlin.math.abs(cosRoll).coerceAtLeast(0.28f) * drawScale
      val rollSkewY = sinRoll * 0.14f

      // 10a-0. Optional Circular Plasma Flux Ring (local ship + allied teammates) + Local Forward Heading Chevron
      if ((s.isLocalPlayer || isFriendly) && (!isHubOverwatchMode || overwatchLabelAlphaFactor > 0.15f)) {
        val ringAlphaScale = if (isHubOverwatchMode) overwatchLabelAlphaFactor else 1.0f
        if (RiftCalibrationState.showShipFluxRing) {
          val fluxPct = (s.flux / s.maxFlux.coerceAtLeast(1f)).coerceIn(0f, 1f)
          val critPulse =
            if (fluxPct < 0.20f || s.isIdleDraining) {
              0.42f + 0.58f * (0.5f + 0.5f * sin(tSec * 19.6f))
            } else {
              1.0f
            }
          val ringR = 54f * shipVisualScale
          val arcW = (4.6f * shipVisualScale).coerceIn(3.2f, 8.5f)
          shipFluxRingRect.set(s.x - ringR, s.y - ringR, s.x + ringR, s.y + ringR)
          shipFluxRingTrackPaint.strokeWidth = arcW * 1.1f
          shipFluxRingTrackPaint.color = Color.argb((148 * ringAlphaScale).roundToInt().coerceIn(0, 255), 7, 17, 32)
          canvas.drawCircle(s.x, s.y, ringR, shipFluxRingTrackPaint)

          if (fluxPct > 0.005f) {
            val sweepDeg = 360f * fluxPct
            val pR: Int
            val pG: Int
            val pB: Int
            val sR: Int
            val sG: Int
            val sB: Int
            when {
              s.isIdleDraining -> {
                pR = 239; pG = 68; pB = 68
                sR = 249; sG = 115; sB = 22
              }
              fluxPct >= 0.50f -> {
                val t = ((fluxPct - 0.50f) / 0.50f).coerceIn(0f, 1f)
                // Primary: Amber (245, 158, 11) -> Emerald Green (16, 185, 129)
                pR = (245f + (16f - 245f) * t).roundToInt().coerceIn(0, 255)
                pG = (158f + (185f - 158f) * t).roundToInt().coerceIn(0, 255)
                pB = (11f + (129f - 11f) * t).roundToInt().coerceIn(0, 255)
                // Secondary highlight: Amber-Orange (251, 191, 36) -> Bright Mint-Cyan (0, 245, 212)
                sR = (251f + (0f - 251f) * t).roundToInt().coerceIn(0, 255)
                sG = (191f + (245f - 191f) * t).roundToInt().coerceIn(0, 255)
                sB = (36f + (212f - 36f) * t).roundToInt().coerceIn(0, 255)
              }
              else -> {
                val t = (fluxPct / 0.50f).coerceIn(0f, 1f)
                // Primary: Crimson Red (239, 68, 68) -> Amber (245, 158, 11)
                pR = (239f + (245f - 239f) * t).roundToInt().coerceIn(0, 255)
                pG = (68f + (158f - 68f) * t).roundToInt().coerceIn(0, 255)
                pB = (68f + (11f - 68f) * t).roundToInt().coerceIn(0, 255)
                // Secondary highlight: Orange-Coral (249, 115, 22) -> Gold-Amber (251, 191, 36)
                sR = (249f + (251f - 249f) * t).roundToInt().coerceIn(0, 255)
                sG = (115f + (191f - 115f) * t).roundToInt().coerceIn(0, 255)
                sB = (22f + (36f - 22f) * t).roundToInt().coerceIn(0, 255)
              }
            }
            val effAlpha = ringAlphaScale * critPulse
            shipFluxRingGlowPaint.strokeWidth = arcW * 1.85f
            shipFluxRingGlowPaint.color = Color.argb((70 * effAlpha).roundToInt().coerceIn(0, 255), pR, pG, pB)
            canvas.drawArc(shipFluxRingRect, -90f, sweepDeg, false, shipFluxRingGlowPaint)

            shipFluxRingArcPaint.strokeWidth = arcW
            shipFluxRingArcPaint.color = Color.argb((225 * effAlpha).roundToInt().coerceIn(0, 255), sR, sG, sB)
            canvas.drawArc(shipFluxRingRect, -90f, sweepDeg, false, shipFluxRingArcPaint)

            shipFluxRingArcPaint.strokeWidth = arcW * 0.56f
            shipFluxRingArcPaint.color = Color.argb((248 * effAlpha).roundToInt().coerceIn(0, 255), pR, pG, pB)
            canvas.drawArc(shipFluxRingRect, -90f, sweepDeg, false, shipFluxRingArcPaint)

            val tipRad = (-90f + sweepDeg) * PI.toFloat() / 180f
            val tipCx = s.x + cos(tipRad) * ringR
            val tipCy = s.y + sin(tipRad) * ringR
            shipFluxRingTipPaint.color = Color.argb((110 * effAlpha).roundToInt().coerceIn(0, 255), pR, pG, pB)
            canvas.drawCircle(tipCx, tipCy, arcW * 1.15f, shipFluxRingTipPaint)
            shipFluxRingTipPaint.color = Color.argb((250 * effAlpha).roundToInt().coerceIn(0, 255), 255, 255, 255)
            canvas.drawCircle(tipCx, tipCy, arcW * 0.52f, shipFluxRingTipPaint)
          }
        }
      }

      if (s.isLocalPlayer && (!isHubOverwatchMode || overwatchLabelAlphaFactor > 0.15f)) {
        val ringAlphaScale = if (isHubOverwatchMode) overwatchLabelAlphaFactor else 1.0f
        val noseX = cos(renderHeadingRad)
        val noseY = sin(renderHeadingRad)
        val perpX = -noseY
        val perpY = noseX
        val tipDist = 52f * shipVisualScale
        val baseDist = 44f * shipVisualScale
        val wingHalf = 6.5f * shipVisualScale
        val tipX = s.x + noseX * tipDist
        val tipY = s.y + noseY * tipDist
        val leftX = s.x + noseX * baseDist + perpX * wingHalf
        val leftY = s.y + noseY * baseDist + perpY * wingHalf
        val rightX = s.x + noseX * baseDist - perpX * wingHalf
        val rightY = s.y + noseY * baseDist - perpY * wingHalf
        bombRingPaint.strokeWidth = 2.4f
        bombRingPaint.color = Color.argb((225 * ringAlphaScale).roundToInt().coerceIn(0, 255), 0, 245, 212)
        canvas.drawLine(leftX, leftY, tipX, tipY, bombRingPaint)
        canvas.drawLine(rightX, rightY, tipX, tipY, bombRingPaint)
        bombRingPaint.strokeWidth = 2.2f
      }

      // 10a-1. Active Plasma Shield Corona ONLY when Plasma Shield is engaged (orbiting passive Aegis/Magnet clutter stripped)
      if (s.plasmaShieldActive) {
        val stacks = s.plasmaShieldStacks.coerceIn(1, 3)
        RiftPlayfieldEntityRenderer.drawPlasmaShieldCorona(
          canvas = canvas,
          cx = s.x,
          cy = s.y,
          radius = 210f + 30f * (stacks - 1),
          stacks = stacks,
          timeSec = tSec,
        )
      }

      // 10a. Offset 3D Silhouette Drop-Shadow beneath the banking/rolling ship
      if (!s.isCloaked) {
        shadowMatrix.reset()
        shadowMatrix.postTranslate(-halfBmp, -halfBmp)
        shadowMatrix.postScale(drawScale * 0.96f, lateralScaleY * 0.94f)
        shadowMatrix.postSkew(0f, rollSkewY)
        shadowMatrix.postRotate(renderHeadingDeg)
        shadowMatrix.postTranslate(s.x + 8f + sinRoll * 6f, s.y + 12f)
        canvas.drawBitmap(bmp, shadowMatrix, shipShadowPaint)
      }

      // 10a-2. Flowing Nanocore Wings (wispy smoke plumes & branching lightning) beneath active non-cloaked paid-skin hulls
      if (
        !s.isCloaked &&
          !s.isInStasisBrig &&
          resolvedSkin in 1..5 &&
          !RiftSpriteBaker.lowGraphicsMode &&
          (!isHubOverwatchMode || overwatchLabelAlphaFactor >= 0.35f)
      ) {
        RiftPlayfieldEntityRenderer.drawFlowingNanocoreWings(
          canvas = canvas,
          cx = s.x,
          cy = s.y,
          shipRadius = 44f * shipVisualScale,
          headingRad = renderHeadingRad,
          vx = s.vx,
          vy = s.vy,
          skinStyle = resolvedSkin,
          tSec = tSec,
          alphaScale = if (isHubOverwatchMode) overwatchLabelAlphaFactor.coerceIn(0.45f, 1.0f) else 1.0f,
        )
      }

      // 10b. Foreshortened, Perspective-Skewed & Normal-Mapped 2.5D Ship Hull (inverted cool-steel belly tint when cosRoll < 0f)
      if (s.isCloaked) {
        shipMatrix.reset()
        shipMatrix.postTranslate(-halfBmp, -halfBmp)
        shipMatrix.postScale(drawScale, lateralScaleY)
        shipMatrix.postSkew(0f, rollSkewY)
        shipMatrix.postRotate(renderHeadingDeg)
        shipMatrix.postTranslate(s.x, s.y)
        buffGlowPaint.alpha = 78
        canvas.drawBitmap(bmp, shipMatrix, buffGlowPaint)
        bombRingPaint.color = Color.argb(165, 179, 136, 255)
        canvas.drawCircle(s.x, s.y, 44f * shipVisualScale, bombRingPaint)
        if (s.isLocalPlayer && (s.shipId == 6 || s.spec.bombType == "CLOAK_EMP")) {
          val prevStroke = bombRingPaint.strokeWidth
          bombRingPaint.strokeWidth = 2.4f
          bombRingPaint.color = Color.argb(112, 179, 136, 255)
          canvas.drawCircle(s.x, s.y, 220f, bombRingPaint)
          bombRingPaint.strokeWidth = 1.1f
          bombRingPaint.color = Color.argb(72, 0, 245, 212)
          canvas.drawCircle(s.x, s.y, 214f, bombRingPaint)
          bombRingPaint.strokeWidth = prevStroke
        }
      } else {
        val shipBundle =
          RiftSpriteBaker.getShipRelightBundle(
            shipId = s.shipId,
            isAllied = isFriendly,
            trimStyleOverride = resolvedSkin,
          )
        selectTopTwoLightsAt(s.x, s.y)
        RiftSpriteBaker.drawNormalMappedSprite(
          canvas = canvas,
          bundle = shipBundle,
          cx = s.x,
          cy = s.y,
          drawSize = hullDrawSize,
          rotationRad = renderHeadingRad,
          paintAlpha = 255,
          rimDepth = shipAuraRec.rimLightDepth,
          light1WorldX = resolvedLight1X,
          light1WorldY = resolvedLight1Y,
          light1Color = resolvedLight1Color,
          light1Intensity = resolvedLight1Intensity,
          light2WorldX = resolvedLight2X,
          light2WorldY = resolvedLight2Y,
          light2Color = resolvedLight2Color,
          light2Intensity = resolvedLight2Intensity,
          lateralScaleYFactor = kotlin.math.abs(cosRoll).coerceAtLeast(0.28f),
          rollSkewY = rollSkewY,
          colorFilter = if (cosRoll < 0f) shipBellyTintPaint.colorFilter else null,
        )
        val isAuthoredPulsar = s.shipId == 1 && !RiftSpriteBaker.lowGraphicsMode
        if (isAuthoredPulsar && !s.isInStasisBrig) {
          val liveSpeedRatio = (hypot(s.vx, s.vy) / s.spec.topSpeed.coerceAtLeast(1f)).coerceIn(0f, 1.35f)
          val liveAfterburner =
            s.afterburning || s.rocketBoostTimer > 0f || s.phaseDashTimer > 0f || s.flipActiveTimerSec > 0f
          val liveAlphaScale = if (isHubOverwatchMode) overwatchLabelAlphaFactor.coerceIn(0.45f, 1.0f) else 1.0f
          shipMatrix.reset()
          shipMatrix.postTranslate(-halfBmp, -halfBmp)
          shipMatrix.postScale(drawScale, lateralScaleY)
          shipMatrix.postSkew(0f, rollSkewY)
          shipMatrix.postRotate(renderHeadingDeg)
          shipMatrix.postTranslate(s.x, s.y)
          canvas.save()
          canvas.concat(shipMatrix)
          RiftPlayfieldEntityRenderer.drawAuthoredPulsarLiveOverlay(
            canvas = canvas,
            baseHullBmp = bmp,
            speedRatio = liveSpeedRatio,
            isAfterburner = liveAfterburner,
            skinStyle = resolvedSkin,
            timeSec = tSec,
            alphaScale = liveAlphaScale,
          )
          canvas.restore()
        } else if (s.shipId in 1..10 && !s.isInStasisBrig && !isAuthoredPulsar) {
          val liveSpeedRatio = (hypot(s.vx, s.vy) / s.spec.topSpeed.coerceAtLeast(1f)).coerceIn(0f, 1.35f)
          val liveAfterburner =
            s.afterburning || s.rocketBoostTimer > 0f || s.phaseDashTimer > 0f || s.flipActiveTimerSec > 0f
          val livePhaseShield = s.phaseShieldTimer > 0f || s.flipActiveTimerSec > 0f
          val liveAlphaScale = if (isHubOverwatchMode) overwatchLabelAlphaFactor.coerceIn(0.45f, 1.0f) else 1.0f
          canvas.save()
          canvas.translate(s.x, s.y)
          canvas.rotate(renderHeadingDeg)
          canvas.scale(1f, kotlin.math.abs(cosRoll).coerceAtLeast(0.28f))
          RiftPlayfieldEntityRenderer.drawShipLiveHullFx(
            canvas = canvas,
            shipId = s.shipId,
            radius = 44f * shipVisualScale,
            speedRatio = liveSpeedRatio,
            isAfterburner = liveAfterburner,
            isPhaseShieldActive = livePhaseShield,
            skinStyle = resolvedSkin,
            tSec = tSec,
            lowGraphics = RiftSpriteBaker.lowGraphicsMode,
            alphaScale = liveAlphaScale,
          )
          canvas.restore()
        }
      }

      // 10c. Specular Wing-Ridge Glint on Steep Bank/Roll + Swirling 360° Wingtip Vortex Helices on Bounce Barrel Roll
      if (!s.isCloaked) {
        val bankIntensity = kotlin.math.abs(sinRoll)
        if (bankIntensity > 0.22f) {
          val perpAng = renderHeadingRad + (if (sinRoll >= 0f) -PI.toFloat() * 0.5f else PI.toFloat() * 0.5f)
          val ridgeDist = 16f * shipVisualScale * kotlin.math.abs(cosRoll).coerceAtLeast(0.32f)
          val gx = s.x + cos(perpAng) * ridgeDist
          val gy = s.y + sin(perpAng) * ridgeDist
          val halfSpan = 20f * shipVisualScale
          shipGlintPaint.alpha = ((bankIntensity - 0.20f) * 230f).toInt().coerceIn(30, 195)
          canvas.drawLine(
            gx - cos(renderHeadingRad) * halfSpan,
            gy - sin(renderHeadingRad) * halfSpan,
            gx + cos(renderHeadingRad) * halfSpan,
            gy + sin(renderHeadingRad) * halfSpan,
            shipGlintPaint,
          )
        }
        if (s.barrelRollTimer > 0f) {
          val fade = sin(barrelProgress * PI.toFloat()).coerceIn(0f, 1f)
          val vortexR = 38f * shipVisualScale
          arcRect.set(s.x - vortexR, s.y - vortexR, s.x + vortexR, s.y + vortexR)
          val spinDeg = (barrelRad * 180f / PI.toFloat()) + renderHeadingDeg
          vortexRibbonPaint.strokeWidth = 3.2f
          vortexRibbonPaint.color = Color.argb((215 * fade).toInt(), 0, 245, 212)
          canvas.drawArc(arcRect, spinDeg, 105f, false, vortexRibbonPaint)
          vortexRibbonPaint.color = Color.argb((205 * fade).toInt(), 250, 204, 21)
          canvas.drawArc(arcRect, spinDeg + 180f, 105f, false, vortexRibbonPaint)
        }
      }

      // 10c-3. Live Resonance Leader Halo (equippedHvtHaloStyle 0..3) on the sector's top-Resonance ship
      if (topResonanceLeaderId != null && s.id == topResonanceLeaderId && !s.isCloaked) {
        RiftPlayfieldEntityRenderer.drawResonanceLeaderHalo(
          canvas = canvas,
          cx = s.x,
          cy = s.y,
          baseRadius = 50f * shipVisualScale,
          style = s.equippedHvtHaloStyle.coerceIn(0, 3),
          tSec = tSec,
          alphaScale = if (isHubOverwatchMode) overwatchLabelAlphaFactor.coerceAtLeast(0.45f) else 1f,
        )
      }

      // 10c-4. Live Warp Signature Arrival Animation (equippedWarpStyle 0..3)
      if (s.warpInAnimTimer > 0f) {
        val warpProg = (1f - (s.warpInAnimTimer / 0.65f)).coerceIn(0f, 1f)
        drawWarpSignatureEffect(
          canvas = canvas,
          cx = s.x,
          cy = s.y,
          baseRadius = 46f * shipVisualScale,
          style = s.equippedWarpStyle.coerceIn(0, 3),
          progress = warpProg,
        )
      }

      // 10c-5. 5.0-Second Hexagonal Cyan-Blue Emergence Shield Dome, Drop-In Ripple & 360->0 Countdown Ring
      if (s.phaseShieldTimer > 0f && s.respawnTimer <= 0f) {
        val maxSec = RiftCalibrationState.exitPhaseShieldSec.coerceAtLeast(1f)
        val domeR = (49f * shipVisualScale).coerceAtLeast(32f)
        val shieldAgeSec = (maxSec - s.phaseShieldTimer).coerceAtLeast(0f)
        if (shieldAgeSec < 0.78f && s.warpInAnimTimer <= 0f) {
          drawAnchorSpacetimeRipple(
            canvas = canvas,
            cx = s.x,
            cy = s.y,
            baseRadius = domeR * 0.92f,
            progress = (shieldAgeSec / 0.78f).coerceIn(0f, 1f),
            primaryColor = Color.rgb(14, 165, 233),
            secondaryColor = Color.rgb(0, 245, 212),
            alphaScale = 0.64f,
          )
        }
        RiftPlayfieldEntityRenderer.drawEmergenceHexShield(
          canvas = canvas,
          cx = s.x,
          cy = s.y,
          domeR = domeR,
          frac = (s.phaseShieldTimer / maxSec).coerceIn(0f, 1f),
          phaseShieldTimer = s.phaseShieldTimer,
          tSec = tSec,
        )
      }

      if (s.phaseDashTimer > 0f) {
        bombRingPaint.strokeWidth = 3.2f
        bombRingPaint.color = Color.argb(235, 0, 245, 212)
        canvas.drawCircle(s.x, s.y, 50f * shipVisualScale, bombRingPaint)
        bombRingPaint.strokeWidth = 2.2f
      }
      if (s.overchargeActiveTimerSec > 0f && s.respawnTimer <= 0f) {
        val ocPulse = 0.5f + 0.5f * sin(tSec * 7.5f)
        val ocR = (47f + 4.5f * ocPulse) * shipVisualScale
        anomalyFillPaint.color = Color.argb((26 + (22 * ocPulse).toInt()).coerceIn(0, 96), 0, 245, 212)
        canvas.drawCircle(s.x, s.y, ocR + 6f, anomalyFillPaint)
        bombRingPaint.strokeWidth = 2.8f
        bombRingPaint.color = Color.argb((180 + (55 * ocPulse).toInt()).coerceIn(0, 255), 250, 204, 21)
        canvas.drawCircle(s.x, s.y, ocR, bombRingPaint)
        bombRingPaint.strokeWidth = 1.6f
        bombRingPaint.color = Color.argb((150 + (75 * ocPulse).toInt()).coerceIn(0, 255), 0, 245, 212)
        canvas.drawCircle(s.x, s.y, ocR + 5.5f, bombRingPaint)
        bombRingPaint.strokeWidth = 2.2f
      }
      if (engine.isFluxCoreRulesActive() && engine.fluxCoreCarrierEntityId == s.id) {
        val pulse = 0.5f + 0.5f * sin(engine.fluxCoreOrb.pulsePhase * 1.6f)
        val tier = engine.fluxCoreOrb.overchargeTier.coerceIn(1, 10)
        val ringR = (54f + 8f * pulse) * shipVisualScale
        anomalyFillPaint.color = Color.argb((42 + (34 * pulse).toInt()).coerceIn(0, 140), 250, 204, 21)
        canvas.drawCircle(s.x, s.y, ringR + 12f, anomalyFillPaint)
        bombRingPaint.strokeWidth = 3.8f
        bombRingPaint.color = Color.argb(235, 250, 204, 21)
        canvas.drawCircle(s.x, s.y, ringR, bombRingPaint)
        bombRingPaint.strokeWidth = 2.2f
        bombRingPaint.color = Color.argb(200, 34, 211, 238)
        canvas.drawCircle(s.x, s.y, ringR + 7f, bombRingPaint)

        val orbitAngle = engine.fluxCoreOrb.pulsePhase * 0.92f - PI.toFloat() * 0.5f
        val carriedOrbX = s.x + cos(orbitAngle) * ringR
        val carriedOrbY = s.y + sin(orbitAngle) * ringR
        val carriedOrbR = (16f + 2.2f * pulse) * shipVisualScale.coerceIn(0.75f, 1.55f)
        drawFluxCoreOrbCoreAndHalo(
          canvas = canvas,
          cx = carriedOrbX,
          cy = carriedOrbY,
          r = carriedOrbR,
          pulsePhase = engine.fluxCoreOrb.pulsePhase,
        )

        drawWorldOverheadBanner(
          canvas = canvas,
          text = "FLUX CORE TIER $tier/10",
          worldX = s.x,
          worldY = s.y - ringR - 22f,
          fillColor = Color.parseColor("#FACC15"),
          worldScale = worldScale,
          sizeMultiplier = 1.18f,
        )
      }
      if (engine.isStasisBreachRulesActive() && s.isInStasisBrig) {
        bombRingPaint.strokeWidth = 2.6f
        bombRingPaint.color = Color.argb(210, 244, 63, 94)
        canvas.drawCircle(s.x, s.y, 46f * shipVisualScale, bombRingPaint)
      }

      // Independent 360-degree turret/rail directional indicator on 2x hull
      if (s.independentAimActive) {
        val reticleScale = shipVisualScale
        val tx1 = s.x + cos(s.weaponAngle) * (34f * reticleScale)
        val ty1 = s.y + sin(s.weaponAngle) * (34f * reticleScale)
        val tx2 = s.x + cos(s.weaponAngle) * (52f * reticleScale)
        val ty2 = s.y + sin(s.weaponAngle) * (52f * reticleScale)
        canvas.drawLine(tx1, ty1, tx2, ty2, turretReticlePaint)
      }

      // Pulsing Red MISSILE LOCK Reticle & Warning Tag on targeted ship
      if (s.missileLockWarningTimer > 0f) {
        val pulse = 0.5f + 0.5f * sin(engine.traumaTimeSec * 19.6f)
        val lockR = (54f + 8f * pulse) * shipVisualScale
        bombRingPaint.strokeWidth = 3.2f
        bombRingPaint.color = Color.argb((180 + (75 * pulse).toInt()).coerceIn(0, 255), 239, 68, 68)
        canvas.drawCircle(s.x, s.y, lockR, bombRingPaint)
        val bLen = 14f * shipVisualScale
        val bx0 = s.x - lockR
        val by0 = s.y - lockR
        val bx1 = s.x + lockR
        val by1 = s.y + lockR
        canvas.drawLine(bx0, by0, bx0 + bLen, by0, bombRingPaint)
        canvas.drawLine(bx0, by0, bx0, by0 + bLen, bombRingPaint)
        canvas.drawLine(bx1 - bLen, by0, bx1, by0, bombRingPaint)
        canvas.drawLine(bx1, by0, bx1, by0 + bLen, bombRingPaint)
        canvas.drawLine(bx0, by1 - bLen, bx0, by1, bombRingPaint)
        canvas.drawLine(bx0, by1, bx0 + bLen, by1, bombRingPaint)
        canvas.drawLine(bx1 - bLen, by1, bx1, by1, bombRingPaint)
        canvas.drawLine(bx1, by1 - bLen, bx1, by1, bombRingPaint)
        bombRingPaint.strokeWidth = 2.2f

        if (overwatchLabelAlphaFactor > 0.02f) {
          popupPaint.color = Color.parseColor("#EF4444")
          popupPaint.alpha = ((195 + (60 * pulse).toInt()) * overwatchLabelAlphaFactor).roundToInt().coerceIn(0, 255)
          popupPaint.textSize = 14f * shipVisualScale
          canvas.drawText("SEEKER LOCK", s.x, s.y - lockR - 8f, popupPaint)
          popupPaint.alpha = 255
        }
      }

      // 1) Customizable Ship Labels (Bounty, Tag, Name) with clock positioning and consolidated mode
      // Omit bounty and name of the player's ship; keep them for all other ships on the playfield.
      if (s.isLocalPlayer || overwatchLabelAlphaFactor <= 0.02f) {
        continue
      }

      val inSafe = engine.isInsideSafeZone(s.x, s.y)
      val labelAlpha = ((if (inSafe) 130 else 255) * overwatchLabelAlphaFactor).roundToInt().coerceIn(0, 255)
      val isHvt = s.bounty >= RiftCalibrationState.hvtBountyThreshold

      val safeWorldScale = worldScale.coerceAtLeast(0.15f)
      val baseTextScale = engine.playfieldTextScale * RiftCalibrationState.labelTextScale
      val bountyScreenPx =
        if (isHvt) RiftCalibrationState.bountyFontSizePx * 1.12f else RiftCalibrationState.bountyFontSizePx
      val bountyTextSize = (bountyScreenPx * 0.5f * dpDensity * baseTextScale) / safeWorldScale
      val callsignTextSize = (RiftCalibrationState.nametagFontSizePx * 0.5f * dpDensity * baseTextScale) / safeWorldScale
      val tagTextSize = (RiftCalibrationState.nametagFontSizePx * 0.94f * 0.5f * dpDensity * baseTextScale) / safeWorldScale

      // Project ship position to screen coordinates to prevent HUD console and controls overlap
      val screenX = (s.x - effectiveCamX) * worldScale + vw * 0.5f
      val screenY = (s.y - effectiveCamY) * worldScale + vh * 0.5f

      // 1. Bottom console bounding box: [vw/2 - 270dp .. vw/2 + 270dp], y >= vh - 84dp
      val inBottomConsole = (screenX >= vw * 0.5f - 270f * dpDensity &&
        screenX <= vw * 0.5f + 270f * dpDensity &&
        screenY >= vh - 92f * dpDensity)

      // 2. Top navigation bar & powerups dock: y <= 48dp, or y <= 75dp near center
      val inTopBar = screenY <= 52f * dpDensity ||
        (screenY <= 80f * dpDensity && screenX >= vw * 0.5f - 150f * dpDensity && screenX <= vw * 0.5f + 150f * dpDensity)

      // 3. Left thumbstick: x <= 160dp && y >= vh - 170dp
      val inLeftStick = screenX <= 160f * dpDensity && screenY >= vh - 170f * dpDensity

      // 4. Right combat buttons: x >= vw - 180dp && y >= vh - 220dp
      val inRightControls = screenX >= vw - 180f * dpDensity && screenY >= vh - 220f * dpDensity

      if (!isHubOverwatchMode && (inBottomConsole || inTopBar || inLeftStick || inRightControls)) {
        continue // Skip drawing nametag when projected under HUD buttons so ship names never bleed over MULTI or BRAKE STOP
      }

      val badgePrefix =
        when {
          !s.isHuman -> "[BOT]"
          s.armadaName.isNotEmpty() -> "[${s.armadaName}]"
          s.syndicateTag.isNotEmpty() && s.syndicateTag !in RiftGameEngine.LEGACY_FOUNDRY_TAGS -> "[${s.syndicateTag}]"
          else -> "[GUEST]"
        }
      val displayedResonance =
        when {
          s.isLocalPlayer ->
            engine.getShipResonance(s.shipId).let { if (it > 0) it else engine.liveResonance }
          s.isHuman -> s.liveResonanceRating
          else ->
            kotlin.math.max(
              s.liveResonanceRating,
              (s.kills * 16 + kotlin.math.max(0, s.bounty - 100) / 4 - s.deaths * 4).coerceAtLeast(0),
            )
        }
      val resonanceValueText = "$displayedResonance"
      val teamColor =
        when {
          isFriendly -> Color.parseColor("#60A5FA")
          else -> Color.parseColor("#F87171")
        }
      val resonanceColor = if (isHvt) Color.parseColor("#FFD700") else Color.parseColor("#FACC15")

      val radialDist = (44f * shipVisualScale + 12f) * RiftCalibrationState.labelDistanceOffset
      val topRadialDist = radialDist

      val isConsolidated = (RiftCalibrationState.bountyPlacement == LabelPlacement.CONSOLIDATED_TOP ||
        RiftCalibrationState.bountyPlacement == LabelPlacement.CONSOLIDATED_BOTTOM ||
        RiftCalibrationState.tagPlacement == LabelPlacement.CONSOLIDATED_TOP ||
        RiftCalibrationState.tagPlacement == LabelPlacement.CONSOLIDATED_BOTTOM ||
        RiftCalibrationState.namePlacement == LabelPlacement.CONSOLIDATED_TOP ||
        RiftCalibrationState.namePlacement == LabelPlacement.CONSOLIDATED_BOTTOM)

      if (isConsolidated) {
        val isTop = (RiftCalibrationState.bountyPlacement == LabelPlacement.CONSOLIDATED_TOP ||
          RiftCalibrationState.tagPlacement == LabelPlacement.CONSOLIDATED_TOP ||
          RiftCalibrationState.namePlacement == LabelPlacement.CONSOLIDATED_TOP)
        val textY = if (isTop) s.y - topRadialDist else s.y + radialDist + callsignTextSize * 0.85f
        val prefixText = "$badgePrefix ${s.callsign} • "

        shipLabelStrokePaint.strokeWidth = (1.7f * dpDensity * baseTextScale) / safeWorldScale
        shipLabelStrokePaint.textSize = callsignTextSize
        shipLabelStrokePaint.alpha = labelAlpha
        shipLabelStrokePaint.textAlign = Paint.Align.LEFT

        shipLabelFillPaint.textSize = callsignTextSize
        shipLabelFillPaint.alpha = labelAlpha
        shipLabelFillPaint.textAlign = Paint.Align.LEFT

        val prefixW = shipLabelFillPaint.measureText(prefixText)
        val resW = shipLabelFillPaint.measureText(resonanceValueText)
        val iconSizeW = callsignTextSize * 1.06f
        val iconGapW = callsignTextSize * 0.22f
        val totalW = prefixW + iconSizeW + iconGapW + resW
        val startX = s.x - totalW * 0.5f

        shipLabelFillPaint.color = teamColor
        canvas.drawText(prefixText, startX, textY, shipLabelStrokePaint)
        canvas.drawText(prefixText, startX, textY, shipLabelFillPaint)

        val iconLeft = startX + prefixW
        val iconCenterY = textY - callsignTextSize * 0.35f
        nebulaDstRect.set(
          iconLeft,
          iconCenterY - iconSizeW * 0.5f,
          iconLeft + iconSizeW,
          iconCenterY + iconSizeW * 0.5f,
        )
        shipLabelFillPaint.color = Color.argb(labelAlpha, 255, 255, 255)
        canvas.drawBitmap(RiftSpriteBaker.resonanceIconBitmap, null, nebulaDstRect, shipLabelFillPaint)

        val resX = iconLeft + iconSizeW + iconGapW
        shipLabelFillPaint.color = resonanceColor
        canvas.drawText(resonanceValueText, resX, textY, shipLabelStrokePaint)
        canvas.drawText(resonanceValueText, resX, textY, shipLabelFillPaint)
      } else {
        // Render each preset clock position (TOP, BOTTOM, LEFT, RIGHT)
        val clockPositions = arrayOf(LabelPlacement.TOP, LabelPlacement.BOTTOM, LabelPlacement.LEFT, LabelPlacement.RIGHT)
        for (pos in clockPositions) {
          val hasResonance = (RiftCalibrationState.bountyPlacement == pos)
          val hasTag = (RiftCalibrationState.tagPlacement == pos)
          val hasName = (RiftCalibrationState.namePlacement == pos)

          if (!hasResonance && !hasTag && !hasName) continue

          val items = mutableListOf<Triple<String, Float, Int>>() // text, size, color
          if (hasResonance) {
            items.add(Triple(resonanceValueText, bountyTextSize, resonanceColor))
          }
          if (hasTag && hasName) {
            items.add(Triple("$badgePrefix ${s.callsign}", callsignTextSize, teamColor))
          } else {
            if (hasTag) items.add(Triple(badgePrefix, tagTextSize, teamColor))
            if (hasName) items.add(Triple(s.callsign, callsignTextSize, teamColor))
          }

          val align = when (pos) {
            LabelPlacement.TOP, LabelPlacement.BOTTOM -> Paint.Align.CENTER
            LabelPlacement.LEFT -> Paint.Align.RIGHT
            LabelPlacement.RIGHT -> Paint.Align.LEFT
            else -> Paint.Align.CENTER
          }

          shipLabelStrokePaint.strokeWidth = (1.7f * dpDensity * baseTextScale) / safeWorldScale
          shipLabelStrokePaint.alpha = labelAlpha
          shipLabelFillPaint.alpha = labelAlpha

          for (i in items.indices) {
            val (text, size, color) = items[i]
            var itemX = s.x
            var itemY = s.y

            when (pos) {
              LabelPlacement.TOP -> {
                itemX = s.x
                itemY = if (items.size == 1) s.y - topRadialDist else s.y - topRadialDist - (items.size - 1 - i) * (size * 0.95f)
              }
              LabelPlacement.BOTTOM -> {
                itemX = s.x
                itemY = if (items.size == 1) s.y + radialDist + size * 0.85f else s.y + radialDist + (i + 1) * (size * 0.88f)
              }
              LabelPlacement.LEFT -> {
                itemX = s.x - radialDist
                itemY = if (items.size == 1) s.y + size * 0.35f else s.y + (i - 0.5f * (items.size - 1)) * (size * 1.05f) + size * 0.35f
              }
              LabelPlacement.RIGHT -> {
                itemX = s.x + radialDist
                itemY = if (items.size == 1) s.y + size * 0.35f else s.y + (i - 0.5f * (items.size - 1)) * (size * 1.05f) + size * 0.35f
              }
              else -> {}
            }

            val isResonanceRow = hasResonance && i == 0
            if (isResonanceRow) {
              if (isHvt && !inSafe) {
                val glowHalfW = 68f * baseTextScale
                nebulaDstRect.set(itemX - glowHalfW, itemY - 22f * baseTextScale, itemX + glowHalfW, itemY + 12f * baseTextScale)
                canvas.drawBitmap(RiftSpriteBaker.amberGlowStamp, null, nebulaDstRect, null)
              }

              shipLabelStrokePaint.textSize = size
              shipLabelFillPaint.textSize = size
              shipLabelStrokePaint.textAlign = Paint.Align.LEFT
              shipLabelFillPaint.textAlign = Paint.Align.LEFT

              val valW = shipLabelFillPaint.measureText(text)
              val iconSizeW = size * 1.08f
              val iconGapW = size * 0.22f
              val groupW = iconSizeW + iconGapW + valW
              val groupLeft =
                when (align) {
                  Paint.Align.LEFT -> itemX
                  Paint.Align.RIGHT -> itemX - groupW
                  else -> itemX - groupW * 0.5f
                }
              val iconCenterY = itemY - size * 0.35f
              nebulaDstRect.set(
                groupLeft,
                iconCenterY - iconSizeW * 0.5f,
                groupLeft + iconSizeW,
                iconCenterY + iconSizeW * 0.5f,
              )
              shipLabelFillPaint.color = Color.argb(labelAlpha, 255, 255, 255)
              canvas.drawBitmap(RiftSpriteBaker.resonanceIconBitmap, null, nebulaDstRect, shipLabelFillPaint)

              val numX = groupLeft + iconSizeW + iconGapW
              shipLabelFillPaint.color = color
              canvas.drawText(text, numX, itemY, shipLabelStrokePaint)
              canvas.drawText(text, numX, itemY, shipLabelFillPaint)
            } else {
              shipLabelStrokePaint.textAlign = align
              shipLabelFillPaint.textAlign = align
              shipLabelStrokePaint.textSize = size
              shipLabelFillPaint.textSize = size
              shipLabelFillPaint.color = color

              canvas.drawText(text, itemX, itemY, shipLabelStrokePaint)
              canvas.drawText(text, itemX, itemY, shipLabelFillPaint)
            }
          }
        }
      }
    }
    shipLabelStrokePaint.alpha = 255
    shipLabelStrokePaint.textAlign = Paint.Align.CENTER
    shipLabelFillPaint.alpha = 255
    shipLabelFillPaint.textAlign = Paint.Align.CENTER

    // Directional Shield Impact Ripples
    for (sr in engine.shieldRipples) {
      val targetShip = engine.ships.firstOrNull { it.id == sr.shipId && it.respawnTimer <= 0f } ?: continue
      RiftPlayfieldEntityRenderer.drawShieldImpactRipple(
        canvas = canvas,
        cx = targetShip.x,
        cy = targetShip.y,
        shipRadius = targetShip.radius,
        impactAngle = sr.impactAngle,
        intensity = ((sr.life / sr.maxLife).coerceIn(0f, 1f) * sr.intensity),
      )
    }

    // 11. Reactive Filament Trails, Faceted Precipitate Crystals, Particles, Shockwaves & Object-Pooled FCT
    for (fl in engine.reactiveFilaments) {
      val minX = min(min(fl.x0, fl.x1), fl.ctrlX) - 24f
      val maxX = max(max(fl.x0, fl.x1), fl.ctrlX) + 24f
      val minY = min(min(fl.y0, fl.y1), fl.ctrlY) - 24f
      val maxY = max(max(fl.y0, fl.y1), fl.ctrlY) + 24f
      if (maxX < viewLeft || minX > viewRight || maxY < viewTop || minY > viewBottom) continue
      val lifeFrac = (fl.life / fl.maxLife.coerceAtLeast(0.05f)).coerceIn(0f, 1f)
      RiftSpriteBaker.drawReactiveFilamentStrand(
        canvas = canvas,
        x0 = fl.x0,
        y0 = fl.y0,
        ctrlX = fl.ctrlX,
        ctrlY = fl.ctrlY,
        x1 = fl.x1,
        y1 = fl.y1,
        thickness = fl.thickness * RiftCalibrationState.projectileScale,
        outerColor = fl.outerColor,
        midColor = fl.midColor,
        coreColor = fl.coreColor,
        alphaFrac = lifeFrac * (2f - lifeFrac),
      )
    }

    for (pc in engine.reactivePrecipitates) {
      if (pc.x + 28f < viewLeft || pc.x - 28f > viewRight || pc.y + 28f < viewTop || pc.y - 28f > viewBottom) continue
      val lifeFrac = (pc.life / pc.maxLife.coerceAtLeast(0.05f)).coerceIn(0f, 1f)
      RiftSpriteBaker.drawPrecipitateCrystalCluster(
        canvas = canvas,
        cx = pc.x,
        cy = pc.y,
        radius = pc.radius * RiftCalibrationState.projectileScale,
        angleRad = pc.angle,
        primaryColor = pc.primaryColor,
        coreColor = pc.coreColor,
        alphaFrac = lifeFrac * (2f - lifeFrac),
        facetSeed = pc.facetSeed,
      )
    }

    val isLowGfxVfx = RiftSpriteBaker.lowGraphicsMode

    // Beat 1 & Beat 2 — Calm 3-Beat Explosions: brief centered core bloom + one smooth tapered shockwave ring
    for (sw in engine.shockwaves) {
      val scaledMaxR = sw.maxR.coerceAtLeast(8f) * RiftCalibrationState.projectileScale
      if (
        sw.x + scaledMaxR < viewLeft - 48f ||
          sw.x - scaledMaxR > viewRight + 48f ||
          sw.y + scaledMaxR < viewTop - 48f ||
          sw.y - scaledMaxR > viewBottom + 48f
      ) {
        continue
      }
      val p = (sw.r / sw.maxR.coerceAtLeast(1f)).coerceIn(0f, 1f)
      val scaledR = (sw.r * RiftCalibrationState.projectileScale).coerceAtLeast(2f)
      computeExplosionBeatMetrics(p, scaledMaxR, explosionBeatScratch)
      val coreAlphaNorm = explosionBeatScratch[0]
      val coreRadiusPx = explosionBeatScratch[1]
      val swAlphaNorm = explosionBeatScratch[2]
      val swStrokePx = explosionBeatScratch[3]

      // Beat 1: Brief centered core bloom (strictly capped radius & alpha; zero full-screen whiteout)
      if (coreAlphaNorm > 0.01f) {
        explosionCorePaint.color = sw.color
        explosionCorePaint.alpha = (coreAlphaNorm * 235f).roundToInt().coerceIn(0, 140)
        canvas.drawCircle(sw.x, sw.y, coreRadiusPx, explosionCorePaint)
        if (!isLowGfxVfx) {
          explosionCorePaint.color = Color.rgb(255, 247, 237)
          explosionCorePaint.alpha = (coreAlphaNorm * 165f).roundToInt().coerceIn(0, 102)
          canvas.drawCircle(sw.x, sw.y, coreRadiusPx * 0.46f, explosionCorePaint)
        }
      }

      // Beat 2: One expanding radial shockwave ring with dark contrast under-rim and Hermite alpha taper
      if (swAlphaNorm > 0.01f) {
        if (!isLowGfxVfx) {
          explosionRimUnderPaint.color = Color.rgb(2, 4, 10)
          explosionRimUnderPaint.alpha = (swAlphaNorm * 108f).roundToInt().coerceIn(0, 112)
          explosionRimUnderPaint.strokeWidth = swStrokePx + 2.8f
          canvas.drawCircle(sw.x, sw.y, scaledR, explosionRimUnderPaint)
        }
        shockwavePaint.color = sw.color
        shockwavePaint.alpha = (swAlphaNorm * 218f).roundToInt().coerceIn(0, 218)
        shockwavePaint.strokeWidth = swStrokePx
        canvas.drawCircle(sw.x, sw.y, scaledR, shockwavePaint)
        if (!isLowGfxVfx && p < 0.68f) {
          val innerFade = swAlphaNorm * (1f - p / 0.68f)
          shockwavePaint.color = Color.rgb(224, 242, 254)
          shockwavePaint.alpha = (innerFade * 136f).roundToInt().coerceIn(0, 136)
          shockwavePaint.strokeWidth = (swStrokePx * 0.36f).coerceAtLeast(0.9f)
          canvas.drawCircle(sw.x, sw.y, (scaledR - swStrokePx * 0.45f).coerceAtLeast(1.5f), shockwavePaint)
        }
      }
    }
    explosionCorePaint.alpha = 255
    explosionRimUnderPaint.alpha = 255
    shockwavePaint.strokeWidth = 5.0f
    shockwavePaint.alpha = 255

    // Beat 3 — Short, non-clutter velocity-aligned spark / ember tail (smooth circular embers in Low Graphics)
    for (pt in engine.particles) {
      if (pt.x < viewLeft || pt.x > viewRight || pt.y < viewTop || pt.y > viewBottom) continue
      val lifeFrac = (pt.life / pt.maxLife.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
      val emberAlpha = (lifeFrac * lifeFrac * 215f).roundToInt().coerceIn(0, 215)
      if (emberAlpha <= 3) continue
      val speed = hypot(pt.vx, pt.vy)
      val dotR = (pt.size * 0.50f * (0.45f + 0.55f * lifeFrac)).coerceIn(1.1f, 3.8f)
      if (!isLowGfxVfx && speed > 45f) {
        val tailLen = ((speed * 0.022f).coerceIn(3.5f, 13.5f)) * lifeFrac
        val invSpd = 1f / speed
        particleTrailPaint.color = pt.color
        particleTrailPaint.alpha = (emberAlpha * 0.78f).roundToInt().coerceIn(0, 175)
        particleTrailPaint.strokeWidth = (dotR * 1.15f).coerceIn(1.2f, 3.4f)
        canvas.drawLine(pt.x, pt.y, pt.x - pt.vx * invSpd * tailLen, pt.y - pt.vy * invSpd * tailLen, particleTrailPaint)
      }
      particlePaint.color = pt.color
      particlePaint.alpha = emberAlpha
      canvas.drawCircle(pt.x, pt.y, dotR, particlePaint)
    }
    particlePaint.alpha = 255
    particleTrailPaint.alpha = 255

    // 10d. Live Kill Finisher Cosmetic Bursts (styles 0..5, zero per-frame allocations)
    for (fb in engine.finisherBursts) {
      if (fb.x < viewLeft - 240f || fb.x > viewRight + 240f || fb.y < viewTop - 240f || fb.y > viewBottom + 240f) {
        continue
      }
      RiftPlayfieldEntityRenderer.drawKillFinisherBurst(
        canvas = canvas,
        cx = fb.x,
        cy = fb.y,
        style = fb.style,
        progress = (fb.ageSec / fb.maxLifeSec.coerceAtLeast(0.01f)).coerceIn(0f, 1f),
        scale = RiftCalibrationState.projectileScale,
      )
    }

    if (overwatchLabelAlphaFactor > 0.02f) {
      val safeFctWorldScale = worldScale.coerceAtLeast(0.15f)
      for (fp in engine.floatingPopups) {
        if (!fp.active) continue
        val norm = (fp.elapsed / fp.maxLife).coerceIn(0f, 1f)
        val quadFade = (1f - norm * norm).coerceIn(0f, 1f)
        val fctAlpha = (quadFade * 255f * overwatchLabelAlphaFactor).roundToInt().coerceIn(0, 255)
        if (fctAlpha < 6) continue
        popupPaint.color = fp.color
        popupPaint.alpha = fctAlpha
        popupPaint.textSize =
          (RiftCalibrationState.fctFontSizePx * 0.5f * dpDensity * fp.scale * engine.playfieldTextScale * RiftCalibrationState.fctScale) / safeFctWorldScale
        canvas.drawText(fp.text, fp.x, fp.y, popupPaint)
      }
      popupPaint.alpha = 255
    }

    // 11a. Interactive Point-Light Test Orb (visible when spawned from NEXUS FORGE Studio Stage)
    val testOrbPos = RiftVisualForgeState.pointLightTestOrbWorldPos
    if (testOrbPos != null) {
      val lightRadius = RiftVisualForgeState.projectileLightRadius.coerceIn(120f, 900f)
      dynamicRimPaint.strokeWidth = 2.0f
      dynamicRimPaint.color = Color.argb(95, 250, 204, 21)
      canvas.drawCircle(testOrbPos.x, testOrbPos.y, lightRadius, dynamicRimPaint)
      anomalyFillPaint.color = Color.argb(38, 250, 204, 21)
      canvas.drawCircle(testOrbPos.x, testOrbPos.y, 44f, anomalyFillPaint)
      obstacleBeaconPaint.color = Color.parseColor("#FACC15")
      canvas.drawCircle(testOrbPos.x, testOrbPos.y, 16f, obstacleBeaconPaint)
      obstacleBeaconPaint.color = Color.WHITE
      canvas.drawCircle(testOrbPos.x, testOrbPos.y, 7f, obstacleBeaconPaint)
      drawWorldOverheadBanner(
        canvas = canvas,
        text = "POINT-LIGHT TEST ORB",
        worldX = testOrbPos.x,
        worldY = testOrbPos.y - 28f,
        fillColor = Color.parseColor("#FACC15"),
        worldScale = worldScale,
        sizeMultiplier = 1.0f,
        alpha = 235,
      )
    }

    // 11a-2. Practice Rift World-Space Golden Rift Target Outline Highlighter
    if (engine.isEphemeralPracticeRift && engine.practiceTutorialActive && !isHubOverwatchMode) {
      drawPracticeTutorialWorldHighlight(canvas, worldScale, tSec)
    }

    // 11a-3. Toggleable Target Assist Lead-Intercept Reticle (calm, zero-GC, bypassed when OFF)
    drawTargetAssistLeadReticle(canvas, p, worldScale, dt, tSec)

    canvas.restore()
    if (clippedToOverwatchCircle) {
      canvas.restore()
    }

    // Suppress screen-space Arena HUD overlays behind NEXUS Master Window, Overwatch & modals (Law #4)
    if ((!isModalOverlayOpen && !isHubOverwatchMode) || RiftCalibrationState.isUiUnlockedForDragging) {
      // 11b. Screen-Space Ranked Mode Banner & Off-Screen Objective Indicator (Flux Core / Stasis Breach / Skirmish)
      drawRankedModeScreenOverlay(canvas, vw, vh, p, effectiveCamX, effectiveCamY, worldScale)

      // 12. Screen-Space Multi-Touch Controls (Always-Visible Left Stick + Strict Dynamic Right Combat Arc)
      drawTouchControlsOverlay(canvas, p)

      // 12b. Practice Rift Screen-Space Golden Rift Control Outline & Offscreen Target Pointer
      if (engine.isEphemeralPracticeRift && engine.practiceTutorialActive && !RiftCalibrationState.isUiUnlockedForDragging) {
        drawPracticeTutorialScreenHighlight(canvas, vw, vh, p, effectiveCamX, effectiveCamY, worldScale, tSec)
      }

      // 13. Stationary Death Camera 3-Second Respawn Countdown Overlay
      if (p.respawnTimer > 0f) {
        drawStationaryRespawnBanner(canvas, vw, vh, p.respawnTimer)
      }
    }

    // Schedule next frame only while window is visible and app is foregrounded (60Hz cap vs Max Hz with adaptive fallback)
    if (isWindowVisibleForRender && RiftSoundSynthesizer.isAppCurrentlyForeground()) {
      val useMaxHz = RiftCalibrationState.preferMaxRefreshRate && !adaptive60HzFallbackActive
      if (useMaxHz) {
        postInvalidateOnAnimation()
      } else {
        val elapsedDrawMs = ((System.nanoTime() - nowNs) / 1_000_000L).coerceAtLeast(0L)
        val waitMs = (16L - elapsedDrawMs).coerceIn(0L, 16L)
        if (waitMs <= 1L) {
          postInvalidateOnAnimation()
        } else {
          postDelayed(
            {
              if (isWindowVisibleForRender && RiftSoundSynthesizer.isAppCurrentlyForeground()) {
                postInvalidateOnAnimation()
              }
            },
            waitMs,
          )
        }
      }
    }
  }

  private fun drawStasisBreachPlayfieldStructures(
    canvas: Canvas,
    p: ShipEntity,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float,
  ) {
    val eastPrisonersInWestBrig = engine.ships.count { it.freq == 1 && it.isInStasisBrig }
    val westPrisonersInEastBrig = engine.ships.count { it.freq == 0 && it.isInStasisBrig }
    val brigRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.STASIS_BRIG_JAIL)
    val jailR = engine.stasisJailRadius * brigRec.pixelScale.coerceIn(0.65f, 1.45f)
    val brigTimeSec = currentMonoTimeSec
    val spinPhase = brigTimeSec * 1.31f * (0.65f + 0.35f * brigRec.shaderTurbulence.coerceIn(0.15f, 2.0f))

    fun drawCircularStasisJailAndCore(
      reactorX: Float,
      reactorY: Float,
      reactorHp: Float,
      brigOwnerFreq: Int,
      capturedCount: Int,
      labelPrefix: String,
    ) {
      val maxReactorHp = engine.getEffectiveBrigReactorMaxHp(brigOwnerFreq)
      if (reactorX + jailR < viewLeft - 90f || reactorX - jailR > viewRight + 90f ||
        reactorY + jailR < viewTop - 90f || reactorY - jailR > viewBottom + 90f
      ) {
        return
      }
      val isFriendlyBrig = p.freq == brigOwnerFreq
      val borderCol =
        if (!brigRec.isFactoryDefault) {
          VisualElementRecipe.parseHexColorSafe(brigRec.trimHex, Color.parseColor("#38BDF8"))
        } else if (isFriendlyBrig) {
          Color.parseColor("#38BDF8")
        } else {
          Color.parseColor("#F43F5E")
        }
      val midCol =
        if (!brigRec.isFactoryDefault) {
          VisualElementRecipe.parseHexColorSafe(brigRec.glowHex, Color.parseColor("#00F5D4"))
        } else if (isFriendlyBrig) {
          Color.parseColor("#00F5D4")
        } else {
          Color.parseColor("#FB7185")
        }

      // 1. Unified Volumetric Storm-Cloud & Fractal Branching Lightning Containment Perimeter (zero jagged polylines or wire rims)
      RiftPlayfieldEntityRenderer.drawVolumetricContainmentField(
        canvas = canvas,
        cx = reactorX,
        cy = reactorY,
        radius = jailR,
        timeSec = brigTimeSec,
        outerColor = borderCol,
        midColor = midCol,
        coreColor = Color.rgb(224, 242, 254),
        opacity = brigRec.surfaceOpacity.coerceIn(0.35f, 1.0f),
        turbulence = brigRec.shaderTurbulence.coerceIn(0.15f, 2.2f),
        glowIntensity = brigRec.glowIntensity.coerceIn(0.25f, 2.4f),
        borderWeight = brigRec.borderWeight.coerceIn(0.5f, 2.2f),
      )

      // 2. Localized Inward-Blooming Stasis Ingress Wisps
      RiftSpriteBaker.drawLocalizedIngressPlumes(
        canvas = canvas,
        cx = reactorX,
        cy = reactorY,
        outerRimR = jailR * 0.985f,
        innerReachR = jailR * 0.58f,
        plumeCount = 8,
        phaseRad = -spinPhase * 0.65f,
        outerColor = borderCol,
        midColor = midCol,
        coreColor = Color.WHITE,
        fadeAlpha = (0.78f * brigRec.surfaceOpacity.coerceIn(0.35f, 1f)).coerceIn(0.18f, 0.92f),
        swirlBias = 0.20f,
      )

      val curWorldScale = if (isHubOverwatchMode) currentRenderWorldScale else engine.effectiveCameraScale()
      drawWorldOverheadBanner(
        canvas = canvas,
        text = "$labelPrefix STASIS VAULT • $capturedCount/10 DETAINED",
        worldX = reactorX,
        worldY = reactorY - jailR - 20f,
        fillColor = borderCol,
        worldScale = curWorldScale,
        sizeMultiplier = 1.20f,
      )

      // 3. Center 8,000 Flux Volumetric Stasis Rift Core (collarless, ball-free tear) with HP Bar & Breakout Instructions
      val coreR = 54f * brigRec.pixelScale.coerceIn(0.65f, 1.45f)
      draw3dPlayfieldRift(
        canvas = canvas,
        cx = reactorX,
        cy = reactorY,
        r = coreR * 1.35f,
        spinAngle = spinPhase * 2.2f,
        fadeAlpha = 1.0f,
        outerColor = if (isFriendlyBrig) Color.rgb(56, 189, 248) else Color.rgb(245, 158, 11),
        midColor = Color.rgb(250, 204, 21),
        coreColor = Color.rgb(255, 255, 255),
        darkVoidCenter = true,
        inwardSpiral = true,
      )

      val hpFrac = (reactorHp / maxReactorHp).coerceIn(0f, 1f)
      val barW = 168f
      val barH = 12f
      val barLeft = reactorX - barW * 0.5f
      val barTop = reactorY - coreR * 1.35f - 28f
      arcRect.set(barLeft, barTop, barLeft + barW, barTop + barH)
      hudCircleFillPaint.color = Color.argb(225, 10, 18, 34)
      canvas.drawRoundRect(arcRect, 5f, 5f, hudCircleFillPaint)
      arcRect.set(barLeft, barTop, barLeft + barW * hpFrac, barTop + barH)
      hudCircleFillPaint.color =
        if (hpFrac > 0.5f) Color.parseColor("#22D3EE")
        else if (hpFrac > 0.25f) Color.parseColor("#F59E0B")
        else Color.parseColor("#EF4444")
      canvas.drawRoundRect(arcRect, 5f, 5f, hudCircleFillPaint)

      drawWorldOverheadBanner(
        canvas = canvas,
        text = "STASIS RIFT CORE: ${reactorHp.toInt()} / ${maxReactorHp.toInt()} FLUX (SHOOT TO BREAK OUT)",
        worldX = reactorX,
        worldY = barTop - 10f,
        fillColor = Color.parseColor("#FACC15"),
        worldScale = curWorldScale,
        sizeMultiplier = 1.08f,
      )
    }

    drawCircularStasisJailAndCore(
      reactorX = engine.westBrigReactorX,
      reactorY = engine.westBrigReactorY,
      reactorHp = engine.westBrigGeneratorHp,
      brigOwnerFreq = 0,
      capturedCount = eastPrisonersInWestBrig,
      labelPrefix = "WEST",
    )
    drawCircularStasisJailAndCore(
      reactorX = engine.eastBrigReactorX,
      reactorY = engine.eastBrigReactorY,
      reactorHp = engine.eastBrigGeneratorHp,
      brigOwnerFreq = 1,
      capturedCount = westPrisonersInEastBrig,
      labelPrefix = "EAST",
    )
  }

  private fun drawRiftControlZones(
    canvas: Canvas,
    p: ShipEntity,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float,
  ) {
    val zoneR = engine.riftCaptureRadius
    val ctrlTimeSec = currentMonoTimeSec
    val pulse = 0.5f + 0.5f * sin(ctrlTimeSec * 6.98f)
    val spinPhase = ctrlTimeSec * 1.49f

    fun drawSingleControlZone(
      cx: Float,
      cy: Float,
      controlSec: Float,
      lockedBy: Int,
      westCount: Int,
      eastCount: Int,
      zoneTitle: String,
    ) {
      if (cx + zoneR < viewLeft - 80f || cx - zoneR > viewRight + 80f ||
        cy + zoneR < viewTop - 80f || cy - zoneR > viewBottom + 80f
      ) {
        return
      }

      val isContested = westCount > 0 && eastCount > 0 && westCount == eastCount
      val isWestControl = lockedBy == 0 || (lockedBy == -1 && controlSec < -0.1f)
      val isEastControl = lockedBy == 1 || (lockedBy == -1 && controlSec > 0.1f)
      val primaryColor =
        when {
          isContested -> Color.parseColor("#F59E0B")
          lockedBy == 0 -> Color.parseColor("#38BDF8")
          lockedBy == 1 -> Color.parseColor("#F43F5E")
          isWestControl -> Color.parseColor("#38BDF8")
          isEastControl -> Color.parseColor("#F43F5E")
          else -> Color.parseColor("#00F5D4")
        }
      val secondaryColor =
        when {
          lockedBy != -1 -> Color.parseColor("#FACC15")
          isContested -> Color.parseColor("#FB7185")
          else -> Color.parseColor("#38BDF8")
        }

      // 1. Unified Volumetric Storm-Cloud & Fractal Branching Lightning Capture Perimeter
      RiftPlayfieldEntityRenderer.drawVolumetricContainmentField(
        canvas = canvas,
        cx = cx,
        cy = cy,
        radius = zoneR,
        timeSec = ctrlTimeSec,
        outerColor = primaryColor,
        midColor = secondaryColor,
        coreColor = Color.WHITE,
        opacity = if (lockedBy != -1 || isContested) 0.90f else 0.72f,
        turbulence = if (isContested) 1.35f else 1.0f,
        glowIntensity = if (lockedBy != -1) 1.25f else 1.0f,
        borderWeight = if (isContested) 1.25f else 1.0f,
      )

      // 2. Localized Inward-Blooming Ingress Wisps
      RiftSpriteBaker.drawLocalizedIngressPlumes(
        canvas = canvas,
        cx = cx,
        cy = cy,
        outerRimR = zoneR * 0.985f,
        innerReachR = zoneR * 0.56f,
        plumeCount = 6,
        phaseRad = -spinPhase * 0.68f,
        outerColor = primaryColor,
        midColor = secondaryColor,
        coreColor = Color.WHITE,
        fadeAlpha = if (isContested || lockedBy != -1) 0.80f else 0.64f,
        swirlBias = 0.20f,
      )

      // 3. 360-Degree Tug-of-War Progress Arc (sweepAngle = (abs(controlSec) / 15f) * 360f)
      val progressFrac = if (lockedBy != -1) 1f else (abs(controlSec) / 15f).coerceIn(0f, 1f)
      if (progressFrac > 0.01f) {
        arcRect.set(cx - zoneR, cy - zoneR, cx + zoneR, cy + zoneR)
        anomalyRingPaint.strokeWidth = 7.5f
        anomalyRingPaint.color = if (lockedBy != -1) Color.parseColor("#FACC15") else primaryColor
        canvas.drawArc(arcRect, -90f, progressFrac * 360f, false, anomalyRingPaint)
      }

      // 4. Center Volumetric Rift Beacon (collarless, ball-free spacetime tear)
      val beaconR = 78f + 6f * pulse
      draw3dPlayfieldRift(
        canvas = canvas,
        cx = cx,
        cy = cy,
        r = beaconR,
        spinAngle = spinPhase * 1.8f,
        fadeAlpha = 1.0f,
        outerColor = primaryColor,
        midColor = secondaryColor,
        coreColor = if (lockedBy != -1) Color.rgb(250, 204, 21) else Color.rgb(255, 255, 255),
        darkVoidCenter = true,
        inwardSpiral = true,
      )

      // 6. Status Text above Rift Zone
      val pct = ((abs(controlSec) / 15f) * 100f).toInt().coerceIn(0, 100)
      val statusText =
        when {
          lockedBy == 0 -> "$zoneTitle • CAPTURED BY WEST ($pct%)"
          lockedBy == 1 -> "$zoneTitle • CAPTURED BY EAST ($pct%)"
          isContested -> "$zoneTitle • CONTESTED (WEST $westCount vs EAST $eastCount)"
          controlSec < -0.2f -> "$zoneTitle • WEST CAPTURING $pct% (${abs(controlSec).toInt()}s / 15s)"
          controlSec > 0.2f -> "$zoneTitle • EAST CAPTURING $pct% (${abs(controlSec).toInt()}s / 15s)"
          else -> "$zoneTitle • OPEN OBJECTIVE (FLY INSIDE RING TO CAPTURE)"
        }
      val statusCol =
        when {
          isContested -> Color.parseColor("#FACC15")
          lockedBy != -1 -> Color.parseColor("#FACC15")
          else -> primaryColor
        }
      val curWorldScale = if (isHubOverwatchMode) currentRenderWorldScale else engine.effectiveCameraScale()
      drawWorldOverheadBanner(
        canvas = canvas,
        text = statusText,
        worldX = cx,
        worldY = cy - zoneR - 20f,
        fillColor = statusCol,
        worldScale = curWorldScale,
        sizeMultiplier = 1.20f,
      )

      // 7. Live Ship Count Sub-Label below Center 3D Rift Beacon
      drawWorldOverheadBanner(
        canvas = canvas,
        text = "WEST: $westCount  |  EAST: $eastCount",
        worldX = cx,
        worldY = cy + beaconR + 28f,
        fillColor = Color.parseColor("#E2E8F0"),
        worldScale = curWorldScale,
        sizeMultiplier = 1.05f,
      )
    }

    // 0. Subtle glowing triangular tactical lanes connecting ALPHA <-> CENTER <-> OMEGA (Zero GC)
    val prevGuideColor = aimGuidePaint.color
    val prevGuideStroke = aimGuidePaint.strokeWidth
    aimGuidePaint.color = Color.argb(64, 56, 189, 248)
    aimGuidePaint.strokeWidth = 3.2f
    canvas.drawLine(engine.riftAlphaX, engine.riftAlphaY, engine.riftCenterX, engine.riftCenterY, aimGuidePaint)
    canvas.drawLine(engine.riftCenterX, engine.riftCenterY, engine.riftOmegaX, engine.riftOmegaY, aimGuidePaint)
    canvas.drawLine(engine.riftOmegaX, engine.riftOmegaY, engine.riftAlphaX, engine.riftAlphaY, aimGuidePaint)
    aimGuidePaint.color = prevGuideColor
    aimGuidePaint.strokeWidth = prevGuideStroke

    drawSingleControlZone(
      cx = engine.riftAlphaX,
      cy = engine.riftAlphaY,
      controlSec = engine.riftAlphaControlSec,
      lockedBy = engine.riftAlphaLockedBy,
      westCount = engine.riftAlphaWestCount,
      eastCount = engine.riftAlphaEastCount,
      zoneTitle = "RIFT ALPHA",
    )
    drawSingleControlZone(
      cx = engine.riftCenterX,
      cy = engine.riftCenterY,
      controlSec = engine.riftCenterControlSec,
      lockedBy = engine.riftCenterLockedBy,
      westCount = engine.riftCenterWestCount,
      eastCount = engine.riftCenterEastCount,
      zoneTitle = "RIFT CENTER",
    )
    drawSingleControlZone(
      cx = engine.riftOmegaX,
      cy = engine.riftOmegaY,
      controlSec = engine.riftOmegaControlSec,
      lockedBy = engine.riftOmegaLockedBy,
      westCount = engine.riftOmegaWestCount,
      eastCount = engine.riftOmegaEastCount,
      zoneTitle = "RIFT OMEGA",
    )
  }

  /**
   * Renders Fracture mode playfield structures with zero per-frame object allocations:
   * 1. Linked North ⇄ South Phase Rift connecting energy tether and animated portal rings.
   * 2. Contested center Flux hold ring (`fractureCenterRadius`) with `+35% FLUX` anchor ring indicator.
   * 3. Ruined concentric-ring station bulkhead segments (`fractureStationWalls`) with metallic rim
   *    highlights and scorched exposed fracture edges over open flyable deep-space void gaps.
   */
  private fun drawFractureArenaStructures(
    canvas: Canvas,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float,
  ) {
    val tSec = currentMonoTimeSec
    val pulse = 0.5f + 0.5f * sin(tSec * 3.2f)
    val curWorldScale = if (isHubOverwatchMode) currentRenderWorldScale else engine.effectiveCameraScale()
    val cx = engine.arenaCenterX
    val cy = engine.arenaCenterY
    val arenaR = engine.arenaRadius
    val outerHullR = engine.fractureOuterHullRadius()
    val stationBmp = resolveFractureStationBitmap()

    // 0. High-Graphics Cutout Fracture Station Playfield OR Low-Graphics Outer Station Containment Collar (Zero GC)
    if (stationBmp != null) {
      engine.loadFractureStationAlphaMask(stationBmp)
      if (cx + arenaR >= viewLeft && cx - arenaR <= viewRight &&
        cy + arenaR >= viewTop && cy - arenaR <= viewBottom
      ) {
        fractureStationPaint.alpha = computeStationBackdropAlpha(RiftCalibrationState.backgroundBrightness)
        fractureStationDestRect.set(cx - arenaR, cy - arenaR, cx + arenaR, cy + arenaR)
        canvas.drawBitmap(stationBmp, null, fractureStationDestRect, fractureStationPaint)
      }
    } else {
      engine.loadFractureStationAlphaMask(null)
      val collarVisR = outerHullR + 80f
      if (cx + collarVisR >= viewLeft && cx - collarVisR <= viewRight &&
        cy + collarVisR >= viewTop && cy - collarVisR <= viewBottom
      ) {
        val hullCollarMidR = outerHullR + 28f
        // Deep shadow outer collar backing (#020612)
        anomalyRingPaint.strokeWidth = 64f
        anomalyRingPaint.color = Color.rgb(2, 6, 18)
        canvas.drawCircle(cx, cy, hullCollarMidR + 3f, anomalyRingPaint)

        // Solid gunmetal armor collar (#18243C)
        anomalyRingPaint.strokeWidth = 52f
        anomalyRingPaint.color = Color.rgb(24, 36, 60)
        canvas.drawCircle(cx, cy, hullCollarMidR, anomalyRingPaint)

        // Recessed titanium collar band (#233554)
        anomalyRingPaint.strokeWidth = 22f
        anomalyRingPaint.color = Color.rgb(35, 53, 84)
        canvas.drawCircle(cx, cy, hullCollarMidR, anomalyRingPaint)

        // Hard dark inner & outer collision borders (#030712)
        anomalyRingPaint.strokeWidth = 4.8f
        anomalyRingPaint.color = Color.rgb(3, 7, 18)
        canvas.drawCircle(cx, cy, outerHullR, anomalyRingPaint)
        canvas.drawCircle(cx, cy, outerHullR + 54f, anomalyRingPaint)

        // Crisp titanium specular rim (#CBD5E1)
        anomalyRingPaint.strokeWidth = 2.6f
        anomalyRingPaint.color = Color.argb(232, 203, 213, 225)
        canvas.drawCircle(cx, cy, outerHullR + 3.2f, anomalyRingPaint)

        // Subtle West Cyan (#00F5D4) / East Amber (#F59E0B) perimeter containment trim
        val trimAlpha = (118 + (52 * pulse).toInt()).coerceIn(95, 185)
        arcRect.set(cx - outerHullR - 1f, cy - outerHullR - 1f, cx + outerHullR + 1f, cy + outerHullR + 1f)
        anomalyRingPaint.strokeWidth = 3.0f
        anomalyRingPaint.color = Color.argb(trimAlpha, 0, 245, 212)
        canvas.drawArc(arcRect, 90f, 180f, false, anomalyRingPaint)
        anomalyRingPaint.color = Color.argb(trimAlpha, 245, 158, 11)
        canvas.drawArc(arcRect, -90f, 180f, false, anomalyRingPaint)
      }
    }

    // 1. Subtle Connecting Energy Tether between Offset Phase A (NW) & Phase B (SE) Portals
    val nx = engine.fractureNorthRiftX
    val ny = engine.fractureNorthRiftY
    val sx = engine.fractureSouthRiftX
    val sy = engine.fractureSouthRiftY
    val minTetherX = min(nx, sx)
    val maxTetherX = max(nx, sx)
    val minTetherY = min(ny, sy)
    val maxTetherY = max(ny, sy)
    if (maxTetherX >= viewLeft - 240f && minTetherX <= viewRight + 240f &&
      maxTetherY >= viewTop - 240f && minTetherY <= viewBottom + 240f
    ) {
      anomalyRingPaint.strokeWidth = 6.0f
      anomalyRingPaint.color = Color.argb((30 + (20 * pulse).toInt()).coerceIn(20, 70), 45, 212, 191)
      canvas.drawLine(nx, ny, sx, sy, anomalyRingPaint)
      anomalyRingPaint.strokeWidth = 1.8f
      anomalyRingPaint.color = Color.argb((105 + (45 * pulse).toInt()).coerceIn(80, 175), 56, 189, 248)
      canvas.drawLine(nx, ny, sx, sy, anomalyRingPaint)

      // Animated bi-directional phase energy pulses traveling along the diagonal tether
      for (i in 0 until 6) {
        val fracA = ((tSec * 0.28f + i / 6f) % 1f)
        val pxA = nx + (sx - nx) * fracA
        val pyA = ny + (sy - ny) * fracA
        if (pxA >= viewLeft - 60f && pxA <= viewRight + 60f && pyA >= viewTop - 60f && pyA <= viewBottom + 60f) {
          anomalyFillPaint.color = Color.argb(150, 45, 212, 191)
          canvas.drawCircle(pxA, pyA, 4.8f + 2.0f * pulse, anomalyFillPaint)
        }
        val fracB = 1f - fracA
        val pxB = nx + (sx - nx) * fracB
        val pyB = ny + (sy - ny) * fracB
        if (pxB >= viewLeft - 60f && pxB <= viewRight + 60f && pyB >= viewTop - 60f && pyB <= viewBottom + 60f) {
          anomalyFillPaint.color = Color.argb(130, 56, 189, 248)
          canvas.drawCircle(pxB, pyB, 4.0f + 1.8f * pulse, anomalyFillPaint)
        }
      }
    }

    // 2. West (#00F5D4) & East (#F59E0B) 25,000 HP Capacitors with Circular HP Rings & Compact Labels
    val capR = engine.fractureCapacitorRadius
    val capMaxHp = engine.fractureCapacitorMaxHp.coerceAtLeast(1f)
    for (capTeam in 0..1) {
      val capX = if (capTeam == 0) engine.fractureWestCapacitorX else engine.fractureEastCapacitorX
      val capY = if (capTeam == 0) engine.fractureWestCapacitorY else engine.fractureEastCapacitorY
      if (capX + capR * 1.8f < viewLeft || capX - capR * 1.8f > viewRight ||
        capY + capR * 1.8f < viewTop || capY - capR * 1.8f > viewBottom
      ) {
        continue
      }
      val capHp = (if (capTeam == 0) engine.fractureWestCapacitorHp else engine.fractureEastCapacitorHp).coerceIn(0f, capMaxHp)
      val hpFrac = (capHp / capMaxHp).coerceIn(0f, 1f)
      val hpPct = (hpFrac * 100f).roundToInt().coerceIn(0, 100)
      val primaryCapCol = if (capTeam == 0) Color.rgb(0, 245, 212) else Color.rgb(245, 158, 11)
      val secondaryCapCol = if (capTeam == 0) Color.rgb(56, 189, 248) else Color.rgb(251, 146, 60)
      val coreDarkCol = if (capTeam == 0) Color.rgb(6, 28, 44) else Color.rgb(44, 22, 8)

      RiftPlayfieldEntityRenderer.drawVolumetricContainmentField(
        canvas = canvas,
        cx = capX,
        cy = capY,
        radius = capR * 1.10f,
        timeSec = tSec * (if (capTeam == 0) 1.0f else -1.0f),
        outerColor = primaryCapCol,
        midColor = secondaryCapCol,
        coreColor = Color.WHITE,
        opacity = if (hpFrac > 0f) 0.80f else 0.24f,
        turbulence = 0.80f + (1f - hpFrac) * 0.60f,
        glowIntensity = if (hpFrac > 0f) 1.12f else 0.42f,
        borderWeight = 1.10f,
      )

      // Armored Capacitor Core Structure
      anomalyFillPaint.color = coreDarkCol
      canvas.drawCircle(capX, capY, capR * 0.66f, anomalyFillPaint)
      if (hpFrac > 0f) {
        anomalyFillPaint.color =
          Color.argb(
            (140 + (75 * pulse).toInt()).coerceIn(110, 235),
            Color.red(primaryCapCol),
            Color.green(primaryCapCol),
            Color.blue(primaryCapCol),
          )
        canvas.drawCircle(capX, capY, capR * (0.28f + 0.08f * hpFrac), anomalyFillPaint)
        anomalyFillPaint.color = Color.argb(230, 248, 250, 252)
        canvas.drawCircle(capX, capY, capR * 0.12f, anomalyFillPaint)
      }

      // Rotating inner containment brackets
      arcRect.set(capX - capR * 0.78f, capY - capR * 0.78f, capX + capR * 0.78f, capY + capR * 0.78f)
      anomalyRingPaint.strokeWidth = 5.0f
      anomalyRingPaint.color = secondaryCapCol
      val capSpin = (tSec * (if (capTeam == 0) 48f else -48f)) % 360f
      canvas.drawArc(arcRect, capSpin, 70f, false, anomalyRingPaint)
      canvas.drawArc(arcRect, capSpin + 120f, 70f, false, anomalyRingPaint)
      canvas.drawArc(arcRect, capSpin + 240f, 70f, false, anomalyRingPaint)

      // Outer 360-degree Health Ring
      arcRect.set(capX - capR, capY - capR, capX + capR, capY + capR)
      anomalyRingPaint.strokeWidth = 11.0f
      anomalyRingPaint.color = Color.argb(135, 10, 16, 30)
      canvas.drawCircle(capX, capY, capR, anomalyRingPaint)
      anomalyRingPaint.color = primaryCapCol
      canvas.drawArc(arcRect, -90f, 360f * hpFrac, false, anomalyRingPaint)

      drawWorldOverheadBanner(
        canvas = canvas,
        text = if (capTeam == 0) "WEST CORE • $hpPct%" else "EAST CORE • $hpPct%",
        worldX = capX,
        worldY = capY - capR - 28f,
        fillColor = primaryCapCol,
        worldScale = curWorldScale,
        sizeMultiplier = 1.08f,
      )
    }

    // 3. Wide-Open Contested Center `+35%` Flux Control Ring (`fractureCenterRadius = 560f`) with Blue Rift Centerpiece
    val ringR = engine.fractureCenterRadius
    val boostR = ringR * 1.15f
    if (cx + boostR >= viewLeft - 90f && cx - boostR <= viewRight + 90f &&
      cy + boostR >= viewTop - 90f && cy - boostR <= viewBottom + 90f
    ) {
      val holder = engine.fractureHolderFreq
      val contested = engine.fractureIsContested
      val primaryCol =
        when {
          contested -> Color.rgb(250, 204, 21)
          holder == 0 -> Color.rgb(0, 245, 212)
          holder == 1 -> Color.rgb(245, 158, 11)
          else -> Color.rgb(56, 189, 248)
        }
      val secondaryCol =
        when {
          contested -> Color.rgb(245, 158, 11)
          holder == 0 -> Color.rgb(56, 189, 248)
          holder == 1 -> Color.rgb(251, 146, 60)
          else -> Color.rgb(0, 245, 212)
        }

      // Soft translucent Flux field fill across the wide-open 560f control ring (zero walls around perimeter)
      anomalyFillPaint.color =
        Color.argb(
          if (holder != -1 || contested) (24 + (14 * pulse).toInt()).coerceIn(18, 42) else 16,
          Color.red(primaryCol),
          Color.green(primaryCol),
          Color.blue(primaryCol),
        )
      canvas.drawCircle(cx, cy, ringR, anomalyFillPaint)

      // Clean Blue Rift Centerpiece anchored at true center `(cx, cy)` (`fractureCenterRadius * 0.42f`)
      val blueRiftR = ringR * 0.42f
      RiftSpriteBaker.draw3dPlayfieldRift(
        canvas = canvas,
        type = AnomalyType.PHASE_RIFT_A,
        cx = cx,
        cy = cy,
        radius = blueRiftR,
        spinAngle = tSec * 1.65f,
        fadeAlpha = 0.96f,
        parallaxOffsetX = 0f,
        parallaxOffsetY = 0f,
      )

      // Dark outer collar + crisp tactical ring boundary
      anomalyRingPaint.strokeWidth = 11.0f
      anomalyRingPaint.color = Color.argb(180, 5, 10, 20)
      canvas.drawCircle(cx, cy, ringR, anomalyRingPaint)

      anomalyRingPaint.strokeWidth = 4.4f
      anomalyRingPaint.color = primaryCol
      canvas.drawCircle(cx, cy, ringR, anomalyRingPaint)

      // Rotating capture/hold perimeter arcs
      arcRect.set(cx - ringR, cy - ringR, cx + ringR, cy + ringR)
      anomalyRingPaint.strokeWidth = if (contested) 6.2f else 5.4f
      anomalyRingPaint.color = if (contested) Color.WHITE else secondaryCol
      val spinDeg = (tSec * (if (contested) 72f else 48f)) % 360f
      canvas.drawArc(arcRect, spinDeg, 64f, false, anomalyRingPaint)
      canvas.drawArc(arcRect, spinDeg + 180f, 64f, false, anomalyRingPaint)

      // Subtle outer `+35%` aura ring when held by either team
      if (holder == 0 || holder == 1) {
        anomalyRingPaint.strokeWidth = 3.0f
        anomalyRingPaint.color =
          Color.argb(
            (95 + (55 * pulse).toInt()).coerceIn(75, 175),
            Color.red(primaryCol),
            Color.green(primaryCol),
            Color.blue(primaryCol),
          )
        canvas.drawCircle(cx, cy, boostR, anomalyRingPaint)
      }

      val statusLabel = if (contested) "CONTESTED" else "FLUX RING • +35%"
      drawWorldOverheadBanner(
        canvas = canvas,
        text = statusLabel,
        worldX = cx,
        worldY = cy - ringR - 30f,
        fillColor = primaryCol,
        worldScale = curWorldScale,
        sizeMultiplier = 1.08f,
      )
    }

    // 4. Linked Offset Phase A (NW) & Phase B (SE) Portals (`fracturePhaseRiftRadius = 185f`)
    val portalR = engine.fracturePhaseRiftRadius
    for (portalIdx in 0..1) {
      val px = if (portalIdx == 0) nx else sx
      val py = if (portalIdx == 0) ny else sy
      if (px + portalR * 1.4f < viewLeft || px - portalR * 1.4f > viewRight ||
        py + portalR * 1.4f < viewTop || py - portalR * 1.4f > viewBottom
      ) {
        continue
      }
      val spinDir = if (portalIdx == 0) 1f else -1f
      val riftType = if (portalIdx == 0) AnomalyType.PHASE_RIFT_A else AnomalyType.PHASE_RIFT_B
      val fractureRippleP =
        computeSpaceTimeRippleProgress(
          monotonicTimeSec = RiftSpriteBaker.currentBakerMonotonicTimeSec(),
          cyclePeriodSec = 2.6f,
          phaseOffset = if (portalIdx == 0) 0f else 0.5f,
        )
      drawAnchorSpacetimeRipple(
        canvas = canvas,
        cx = px,
        cy = py,
        baseRadius = portalR * 0.72f,
        progress = fractureRippleP,
        primaryColor = Color.rgb(6, 182, 212),
        secondaryColor = Color.rgb(0, 245, 212),
        alphaScale = 0.36f,
      )
      // Ringless torn spacetime vortex ripping through the ruined station
      RiftSpriteBaker.draw3dPlayfieldRift(
        canvas = canvas,
        type = riftType,
        cx = px,
        cy = py,
        radius = portalR * 0.88f,
        spinAngle = tSec * 2.1f * spinDir,
        fadeAlpha = 1.0f,
        parallaxOffsetX = 0f,
        parallaxOffsetY = 0f,
      )

      drawWorldOverheadBanner(
        canvas = canvas,
        text = if (portalIdx == 0) "PHASE A" else "PHASE B",
        worldX = px,
        worldY = py - portalR - 24f,
        fillColor = Color.rgb(45, 212, 191),
        worldScale = curWorldScale,
        sizeMultiplier = 1.04f,
      )
    }

    // 5. Low-Graphics / Missing-Asset Fallback: 6 Solid 2.5D Beveled `fractureStationWalls` Bulkheads
    if (stationBmp == null) {
      val bulkheads = engine.fractureStationWalls
      val bulkheadTrimAlpha = (150 + (60 * pulse).toInt()).coerceIn(125, 230)
      for (i in 0 until bulkheads.size) {
      val w = bulkheads[i]
      val left = w.x
      val top = w.y
      val right = w.x + w.w
      val bottom = w.y + w.h
      if (right < viewLeft - 48f || left > viewRight + 48f || bottom < viewTop - 48f || top > viewBottom + 48f) {
        continue
      }

      val isWestSide = (left + right) * 0.5f < cx
      val hitBoost = if (w.hitFlashTimer > 0f) ((w.hitFlashTimer / 0.22f).coerceIn(0f, 1f) * 115f).toInt() else 0

      // Offset drop shadow (+7f, +9f)
      ambientDarknessPaint.color = Color.argb(155, 2, 6, 14)
      canvas.drawRect(left + 7f, top + 9f, right + 7f, bottom + 9f, ambientDarknessPaint)

      // Solid gunmetal armor fill (#18243C)
      wallBodyPaint.color = Color.rgb(24, 36, 60)
      canvas.drawRect(left, top, right, bottom, wallBodyPaint)

      // Recessed inner armor plate (#233554)
      val inset = 8f
      if (w.w > inset * 2.4f && w.h > inset * 2.4f) {
        wallBodyPaint.color = Color.rgb(35, 53, 84)
        canvas.drawRect(left + inset, top + inset, right - inset, bottom - inset, wallBodyPaint)
      }

      // Internal structural deck ribs
      wallCyanSeamPaint.color = Color.argb(110, 148, 163, 184)
      wallCyanSeamPaint.strokeWidth = 1.6f
      val isWide = w.w >= w.h
      if (isWide) {
        val midY = (top + bottom) * 0.5f
        canvas.drawLine(left + 14f, midY, right - 14f, midY, wallCyanSeamPaint)
        val rib1X = left + w.w * 0.33f
        val rib2X = left + w.w * 0.67f
        canvas.drawLine(rib1X, top + 6f, rib1X, bottom - 6f, wallCyanSeamPaint)
        canvas.drawLine(rib2X, top + 6f, rib2X, bottom - 6f, wallCyanSeamPaint)
      } else {
        val midX = (left + right) * 0.5f
        canvas.drawLine(midX, top + 14f, midX, bottom - 14f, wallCyanSeamPaint)
        val rib1Y = top + w.h * 0.33f
        val rib2Y = top + w.h * 0.67f
        canvas.drawLine(left + 6f, rib1Y, right - 6f, rib1Y, wallCyanSeamPaint)
        canvas.drawLine(left + 6f, rib2Y, right - 6f, rib2Y, wallCyanSeamPaint)
      }

      // Hard dark outer border (#030712)
      wallBottomBevelPaint.color = Color.rgb(3, 7, 18)
      wallBottomBevelPaint.strokeWidth = 3.8f
      canvas.drawRect(left, top, right, bottom, wallBottomBevelPaint)

      // Crisp top-left specular bevel (#CBD5E1)
      wallTopBevelPaint.color = Color.argb(242, 203, 213, 225)
      wallTopBevelPaint.strokeWidth = 2.8f
      canvas.drawLine(left + 2.4f, top + 2.4f, right - 2.4f, top + 2.4f, wallTopBevelPaint)
      canvas.drawLine(left + 2.4f, top + 2.4f, left + 2.4f, bottom - 2.4f, wallTopBevelPaint)

      // Bottom-right shadow bevel
      wallBottomBevelPaint.color = Color.argb(240, 5, 10, 20)
      wallBottomBevelPaint.strokeWidth = 3.2f
      canvas.drawLine(left + 2.5f, bottom - 2.4f, right - 2.4f, bottom - 2.4f, wallBottomBevelPaint)
      canvas.drawLine(right - 2.4f, top + 2.5f, right - 2.4f, bottom - 2.4f, wallBottomBevelPaint)

      // Corner metallic rivets
      wallRivetPaint.color = Color.argb(225, 203, 213, 225)
      canvas.drawCircle(left + 10f, top + 10f, 2.4f, wallRivetPaint)
      canvas.drawCircle(right - 10f, top + 10f, 2.4f, wallRivetPaint)
      canvas.drawCircle(left + 10f, bottom - 10f, 2.4f, wallRivetPaint)
      canvas.drawCircle(right - 10f, bottom - 10f, 2.4f, wallRivetPaint)

      // West Cyan (#00F5D4) / East Amber (#F59E0B) containment edge trim with hit-flash boost
      val edgeAlpha = (bulkheadTrimAlpha + hitBoost).coerceAtMost(255)
      wallCyanSeamPaint.strokeWidth = if (hitBoost > 0) 3.8f else 2.6f
      wallCyanSeamPaint.color =
        if (isWestSide) {
          Color.argb(edgeAlpha, 0, 245, 212)
        } else {
          Color.argb(edgeAlpha, 245, 158, 11)
        }
      canvas.drawRect(left + 3.4f, top + 3.4f, right - 3.4f, bottom - 3.4f, wallCyanSeamPaint)
      }
    }
  }

  /**
   * Renders a 4-Layer 3D Swirling Rift Singularity on the playfield Canvas:
   * - Layer 1: Volumetric outer radial accretion aura + deep-space event horizon backdrop
   * - Layer 2: Beveled 3D outer containment torus ring with 16 degree ticks & counter-rotating inner arc
   * - Layer 3: Multi-layered 3D logarithmic spiral plasma arms (outer glow + bright inner core filaments)
   * - Layer 4: 3D Event-Horizon Singularity Core with specular photon ring
   */
  private fun draw3dPlayfieldRift(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    spinAngle: Float,
    fadeAlpha: Float,
    outerColor: Int,
    midColor: Int,
    coreColor: Int,
    darkVoidCenter: Boolean,
    inwardSpiral: Boolean,
  ) {
    RiftSpriteBaker.draw3dPlayfieldRiftColors(
      canvas = canvas,
      cx = cx,
      cy = cy,
      r = r,
      spinAngle = spinAngle,
      fadeAlpha = fadeAlpha,
      outerColor = outerColor,
      midColor = midColor,
      coreColor = coreColor,
      darkVoidCenter = darkVoidCenter,
      inwardSpiral = inwardSpiral,
      parallaxOffsetX = 0f,
      parallaxOffsetY = 0f,
    )
  }

  private fun drawFluxCoreOrbCoreAndHalo(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    pulsePhase: Float,
  ) {
    val coreRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.FLUX_CORE_ORB)
    val pulse = 0.5f + 0.5f * sin(pulsePhase)
    val glowMult = coreRec.glowIntensity.coerceIn(0.2f, 1.8f)
    val borderMult = coreRec.borderWeight.coerceIn(0.5f, 2.2f)
    val auraBaseCol =
      if (coreRec.isFactoryDefault) Color.rgb(250, 204, 21) else coreRec.glowColorInt
    val trimCol =
      if (coreRec.isFactoryDefault) Color.parseColor("#FACC15") else coreRec.trimColorInt

    val haloAlpha = ((75f + 50f * pulse) * glowMult).roundToInt().coerceIn(0, 235)
    anomalyFillPaint.color =
      Color.argb(
        haloAlpha,
        Color.red(auraBaseCol),
        Color.green(auraBaseCol),
        Color.blue(auraBaseCol),
      )
    canvas.drawCircle(cx, cy, r * 1.56f, anomalyFillPaint)

    anomalyRingPaint.strokeWidth = (r * 0.105f * borderMult).coerceAtLeast(1.6f)
    anomalyRingPaint.color = Color.parseColor("#22D3EE")
    canvas.drawCircle(cx, cy, r * 1.04f, anomalyRingPaint)

    anomalyRingPaint.strokeWidth = (r * 0.078f * borderMult).coerceAtLeast(1.3f)
    anomalyRingPaint.color = trimCol
    canvas.drawCircle(cx, cy, r * 0.91f, anomalyRingPaint)

    canvas.save()
    canvas.translate(cx, cy)
    canvas.rotate((pulsePhase * 22f) % 360f)
    RiftSpriteBaker.drawFluxPrismIcon(
      c = canvas,
      cx = 0f,
      cy = 0f,
      r = r * 0.80f,
      alpha = 255,
    )
    canvas.restore()
    RiftSpriteBaker.drawRefractiveMeniscusRim(
      canvas = canvas,
      cx = cx,
      cy = cy,
      rimRadius = r * 1.02f,
      throatRadius = 0f,
      lightAngleRad = -2.28f,
      rimTintColor = auraBaseCol,
      secondaryTintColor = trimCol,
      fadeAlpha = 0.88f,
      strokeScale = borderMult,
    )
  }

  /**
   * Renders the RIFT IGNITION counter-rotating station playfield (Zero Per-Frame GC):
   * - High Graphics: draws `bg_arena_rift_ignition_3d` base plus counter-rotated outer & inner
   *   ring bitmaps around `(ignitionPivotX, ignitionPivotY)`.
   * - Low Graphics (or missing bitmap fallback): draws metallic/cyan counter-rotating arc walls
   *   and outer station collar matching the exact engine ring geometry.
   * - Always draws the top 220f Station Installation Core Socket, bottom Start/Recovery Pad,
   *   and live carried/loose Ignition Flux Core orb.
   */
  private fun drawRiftIgnitionArenaStructures(
    canvas: Canvas,
    localShip: ShipEntity,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float,
  ) {
    val tSec = currentMonoTimeSec
    val pulse = 0.5f + 0.5f * sin(tSec * 3.4f)
    val curWorldScale = if (isHubOverwatchMode) currentRenderWorldScale else engine.effectiveCameraScale()
    val cx = engine.arenaCenterX
    val cy = engine.arenaCenterY
    val arenaR = engine.arenaRadius
    val pivotX = engine.ignitionPivotX
    val pivotY = engine.ignitionPivotY
    val outerR = engine.ignitionOuterRingRadius
    val innerR = engine.ignitionInnerRingRadius
    val outerAngleDeg = engine.ignitionOuterRingAngleDeg
    val innerAngleDeg = engine.ignitionInnerRingAngleDeg

    val baseBmp = resolveRiftIgnitionBaseBitmap()

    // 1. Base Station Layer or Clean Outer Containment Collar
    if (baseBmp != null) {
      if (cx + arenaR >= viewLeft && cx - arenaR <= viewRight &&
        cy + arenaR >= viewTop && cy - arenaR <= viewBottom
      ) {
        fractureStationPaint.alpha = computeStationBackdropAlpha(RiftCalibrationState.backgroundBrightness)
        ignitionDestRect.set(cx - arenaR, cy - arenaR, cx + arenaR, cy + arenaR)
        canvas.drawBitmap(baseBmp, null, ignitionDestRect, fractureStationPaint)
      }
    } else {
      val boundR = arenaR - 24f
      val collarVisR = boundR + 80f
      if (cx + collarVisR >= viewLeft && cx - collarVisR <= viewRight &&
        cy + collarVisR >= viewTop && cy - collarVisR <= viewBottom
      ) {
        val hullMidR = boundR + 26f
        anomalyRingPaint.strokeWidth = 60f
        anomalyRingPaint.color = Color.rgb(2, 6, 18)
        canvas.drawCircle(cx, cy, hullMidR + 3f, anomalyRingPaint)
        anomalyRingPaint.strokeWidth = 48f
        anomalyRingPaint.color = Color.rgb(22, 34, 56)
        canvas.drawCircle(cx, cy, hullMidR, anomalyRingPaint)
        anomalyRingPaint.strokeWidth = 20f
        anomalyRingPaint.color = Color.rgb(34, 52, 82)
        canvas.drawCircle(cx, cy, hullMidR, anomalyRingPaint)
        anomalyRingPaint.strokeWidth = 2.6f
        anomalyRingPaint.color = Color.argb(225, 203, 213, 225)
        canvas.drawCircle(cx, cy, boundR + 2.5f, anomalyRingPaint)
        anomalyRingPaint.strokeWidth = 2.4f
        anomalyRingPaint.color = Color.argb((115 + (55 * pulse).toInt()).coerceIn(90, 185), 245, 158, 11)
        canvas.drawCircle(cx, cy, boundR - 1f, anomalyRingPaint)
      }
    }

    // 2. Seamless Procedural 2.5D Beveled Counter-Rotating Ring Assemblies (Zero Rotating Bitmap Seams / Baked Arrows)
    fun drawProceduralRingArcs(
      ringR: Float,
      ringAngleDeg: Float,
      halfThick: Float,
      gapDeg: Float,
      trimR: Int,
      trimG: Int,
      trimB: Int,
    ) {
      val visR = ringR + halfThick + 40f
      if (pivotX + visR < viewLeft || pivotX - visR > viewRight ||
        pivotY + visR < viewTop || pivotY - visR > viewBottom
      ) {
        return
      }
      val gapCount = engine.ignitionRingGapCount
      val stepDeg = 360f / gapCount.toFloat()
      val solidSweep = (stepDeg - gapDeg).coerceAtLeast(10f)
      val halfGap = gapDeg * 0.5f
      val thick = halfThick * 2f
      val edgeAlpha = (152 + (64 * pulse).toInt()).coerceIn(124, 232)
      val capSweep = 1.4f.coerceAtMost(solidSweep * 0.15f)
      arcRect.set(pivotX - ringR, pivotY - ringR, pivotX + ringR, pivotY + ringR)

      for (k in 0 until gapCount) {
        // Open gaps sit at ringAngleDeg + (k + 0.5f) * stepDeg (60°, 180°, 300° offset), matching RiftGameEngine.isAngleInIgnitionRingGap 1:1
        val startDeg = ringAngleDeg + (k + 0.5f) * stepDeg + halfGap

        // Deep shadow backing
        anomalyRingPaint.strokeWidth = thick + 14f
        anomalyRingPaint.color = Color.rgb(2, 6, 18)
        canvas.drawArc(arcRect, startDeg, solidSweep, false, anomalyRingPaint)

        // Brushed gunmetal hull
        anomalyRingPaint.strokeWidth = thick
        anomalyRingPaint.color = Color.rgb(24, 38, 62)
        canvas.drawArc(arcRect, startDeg, solidSweep, false, anomalyRingPaint)

        // 2.5D beveled titanium spine + specular ridge
        anomalyRingPaint.strokeWidth = thick * 0.48f
        anomalyRingPaint.color = Color.rgb(42, 66, 102)
        canvas.drawArc(arcRect, startDeg, solidSweep, false, anomalyRingPaint)
        anomalyRingPaint.strokeWidth = thick * 0.16f
        anomalyRingPaint.color = Color.argb(120, 148, 197, 255)
        canvas.drawArc(arcRect, startDeg, solidSweep, false, anomalyRingPaint)

        // Crisp neon bulkhead end-caps framing each open choke gap
        anomalyRingPaint.strokeWidth = thick + 4f
        anomalyRingPaint.color = Color.argb((205 + (45 * pulse).toInt()).coerceIn(180, 255), trimR, trimG, trimB)
        canvas.drawArc(arcRect, startDeg, capSweep, false, anomalyRingPaint)
        canvas.drawArc(arcRect, startDeg + solidSweep - capSweep, capSweep, false, anomalyRingPaint)

        // Bright entry beacon chevrons flanking each open ring choke gap (zero allocations)
        val gapCenterDeg = ringAngleDeg + (k + 0.5f) * stepDeg
        val gapCenterRad = Math.toRadians(gapCenterDeg.toDouble()).toFloat()
        val gx = pivotX + cos(gapCenterRad) * ringR
        val gy = pivotY + sin(gapCenterRad) * ringR
        val inX = -cos(gapCenterRad)
        val inY = -sin(gapCenterRad)
        val tanX = -sin(gapCenterRad)
        val tanY = cos(gapCenterRad)
        val chevAlpha = (165 + (80 * pulse).toInt()).coerceIn(140, 250)
        anomalyRingPaint.strokeWidth = 4.2f
        anomalyRingPaint.color = Color.argb(chevAlpha, trimR, trimG, trimB)
        for (cIdx in 0..1) {
          val radialShift = if (cIdx == 0) 24f else -24f
          val tipX = gx + inX * (radialShift + 26f)
          val tipY = gy + inY * (radialShift + 26f)
          val wingBaseX = gx + inX * (radialShift - 8f)
          val wingBaseY = gy + inY * (radialShift - 8f)
          canvas.drawLine(wingBaseX - tanX * 30f, wingBaseY - tanY * 30f, tipX, tipY, anomalyRingPaint)
          canvas.drawLine(wingBaseX + tanX * 30f, wingBaseY + tanY * 30f, tipX, tipY, anomalyRingPaint)
        }
        anomalyFillPaint.color = Color.argb((120 + (95 * pulse).toInt()).coerceIn(90, 225), 255, 255, 255)
        val leftGapRad = Math.toRadians((gapCenterDeg - halfGap).toDouble()).toFloat()
        val rightGapRad = Math.toRadians((gapCenterDeg + halfGap).toDouble()).toFloat()
        canvas.drawCircle(pivotX + cos(leftGapRad) * ringR, pivotY + sin(leftGapRad) * ringR, 9f, anomalyFillPaint)
        canvas.drawCircle(pivotX + cos(rightGapRad) * ringR, pivotY + sin(rightGapRad) * ringR, 9f, anomalyFillPaint)

        // Crisp neon energy edge highlights along inner & outer ring faces
        anomalyRingPaint.strokeWidth = 3.2f
        anomalyRingPaint.color = Color.argb(edgeAlpha, trimR, trimG, trimB)
        arcRect.set(
          pivotX - (ringR + halfThick),
          pivotY - (ringR + halfThick),
          pivotX + (ringR + halfThick),
          pivotY + (ringR + halfThick),
        )
        canvas.drawArc(arcRect, startDeg, solidSweep, false, anomalyRingPaint)
        arcRect.set(
          pivotX - (ringR - halfThick),
          pivotY - (ringR - halfThick),
          pivotX + (ringR - halfThick),
          pivotY + (ringR - halfThick),
        )
        canvas.drawArc(arcRect, startDeg, solidSweep, false, anomalyRingPaint)
        arcRect.set(pivotX - ringR, pivotY - ringR, pivotX + ringR, pivotY + ringR)
      }
    }

    drawProceduralRingArcs(
      ringR = outerR,
      ringAngleDeg = outerAngleDeg,
      halfThick = engine.ignitionOuterRingHalfThickness,
      gapDeg = engine.ignitionOuterRingGapDeg,
      trimR = 56,
      trimG = 189,
      trimB = 248,
    )

    drawProceduralRingArcs(
      ringR = innerR,
      ringAngleDeg = innerAngleDeg,
      halfThick = engine.ignitionInnerRingHalfThickness,
      gapDeg = engine.ignitionInnerRingGapDeg,
      trimR = 0,
      trimG = 245,
      trimB = 212,
    )

    // 3. Top Station Installation Core Socket (220f radius) with pulsing directional beacon ring
    val sockR = engine.ignitionSocketRadius
    if (pivotX + sockR + 110f >= viewLeft && pivotX - sockR - 110f <= viewRight &&
      pivotY + sockR + 110f >= viewTop && pivotY - sockR - 110f <= viewBottom
    ) {
      val localAttacking = localShip.freq == engine.ignitionAttackerFreq
      val sR = if (localAttacking) 0 else 245
      val sG = if (localAttacking) 245 else 158
      val sB = if (localAttacking) 212 else 11
      anomalyFillPaint.color = Color.argb((38 + (28 * pulse).toInt()).coerceIn(28, 76), sR, sG, sB)
      canvas.drawCircle(pivotX, pivotY, sockR, anomalyFillPaint)
      // Outer pulsing directional beacon halo
      val beaconR = sockR + 22f + 16f * pulse
      anomalyRingPaint.strokeWidth = 3.2f
      anomalyRingPaint.color = Color.argb((130 - (65 * pulse).toInt()).coerceIn(45, 165), sR, sG, sB)
      canvas.drawCircle(pivotX, pivotY, beaconR, anomalyRingPaint)
      // Main high-contrast socket ring
      anomalyRingPaint.strokeWidth = 8.0f
      anomalyRingPaint.color = Color.argb((195 + (55 * pulse).toInt()).coerceIn(175, 255), sR, sG, sB)
      canvas.drawCircle(pivotX, pivotY, sockR, anomalyRingPaint)
      anomalyRingPaint.strokeWidth = 3.0f
      anomalyRingPaint.color = Color.argb(215, 255, 255, 255)
      arcRect.set(pivotX - sockR * 0.72f, pivotY - sockR * 0.72f, pivotX + sockR * 0.72f, pivotY + sockR * 0.72f)
      val retSpin = (tSec * 36f) % 360f
      for (seg in 0 until 4) {
        canvas.drawArc(arcRect, retSpin + seg * 90f, 48f, false, anomalyRingPaint)
      }
      // Four cardinal docking alignment ticks pointing inward into the Core Socket
      anomalyRingPaint.strokeWidth = 4.0f
      anomalyRingPaint.color = Color.argb(210, sR, sG, sB)
      canvas.drawLine(pivotX, pivotY - sockR + 8f, pivotX, pivotY - sockR * 0.45f, anomalyRingPaint)
      canvas.drawLine(pivotX, pivotY + sockR - 8f, pivotX, pivotY + sockR * 0.45f, anomalyRingPaint)
      canvas.drawLine(pivotX - sockR + 8f, pivotY, pivotX - sockR * 0.45f, pivotY, anomalyRingPaint)
      canvas.drawLine(pivotX + sockR - 8f, pivotY, pivotX + sockR * 0.45f, pivotY, anomalyRingPaint)
      anomalyFillPaint.color = Color.argb(175, sR, sG, sB)
      canvas.drawCircle(pivotX, pivotY, 30f + 7f * pulse, anomalyFillPaint)
      anomalyFillPaint.color = Color.argb(220, 255, 255, 255)
      canvas.drawCircle(pivotX, pivotY, 12f + 2f * pulse, anomalyFillPaint)
      drawWorldOverheadBanner(
        canvas = canvas,
        text = if (localAttacking) "INSTALL HERE" else "DEFEND SOCKET",
        worldX = pivotX,
        worldY = pivotY - sockR - 26f,
        fillColor = if (localAttacking) Color.parseColor("#00F5D4") else Color.parseColor("#F59E0B"),
        worldScale = curWorldScale,
        sizeMultiplier = 1.32f,
      )
    }

    // 4. Bottom Flux Core Start / Recovery Pad with pulsing gold/cyan beacon & North guidance chevron
    val padX = engine.ignitionStartPadX
    val padY = engine.ignitionStartPadY
    if (padX + 200f >= viewLeft && padX - 200f <= viewRight &&
      padY + 200f >= viewTop && padY - 200f <= viewBottom
    ) {
      anomalyFillPaint.color = Color.argb((42 + (24 * pulse).toInt()).coerceIn(32, 74), 250, 204, 21)
      canvas.drawCircle(padX, padY, 102f, anomalyFillPaint)
      anomalyRingPaint.strokeWidth = 2.8f
      anomalyRingPaint.color = Color.argb((125 - (55 * pulse).toInt()).coerceIn(50, 150), 0, 245, 212)
      canvas.drawCircle(padX, padY, 114f + 10f * pulse, anomalyRingPaint)
      anomalyRingPaint.strokeWidth = 4.6f
      anomalyRingPaint.color = Color.argb((180 + (65 * pulse).toInt()).coerceIn(150, 250), 250, 204, 21)
      canvas.drawCircle(padX, padY, 100f, anomalyRingPaint)
      anomalyRingPaint.strokeWidth = 2.6f
      anomalyRingPaint.color = Color.argb(200, 56, 189, 248)
      canvas.drawCircle(padX, padY, 62f, anomalyRingPaint)
      // Directional North launch chevron pointing toward the counter-rotating rings
      val chevTipY = padY - 128f - 8f * pulse
      anomalyRingPaint.strokeWidth = 4.5f
      anomalyRingPaint.color = Color.argb((175 + (70 * pulse).toInt()).coerceIn(150, 250), 0, 245, 212)
      canvas.drawLine(padX - 28f, chevTipY + 26f, padX, chevTipY, anomalyRingPaint)
      canvas.drawLine(padX + 28f, chevTipY + 26f, padX, chevTipY, anomalyRingPaint)
      drawWorldOverheadBanner(
        canvas = canvas,
        text = "CORE START PAD",
        worldX = padX,
        worldY = padY + 128f,
        fillColor = Color.parseColor("#FACC15"),
        worldScale = curWorldScale,
        sizeMultiplier = 1.12f,
      )
    }

    // 5. Live Rift Ignition Flux Core Orb (Loose/Passed OR Carrier Halo)
    val coreX = engine.ignitionCoreX
    val coreY = engine.ignitionCoreY
    if (coreX + 140f >= viewLeft && coreX - 140f <= viewRight &&
      coreY + 140f >= viewTop && coreY - 140f <= viewBottom
    ) {
      if (engine.ignitionCoreCarrierEntityId.isEmpty()) {
        val coreSpeed = hypot(engine.ignitionCoreVx, engine.ignitionCoreVy)
        if (coreSpeed > 40f) {
          val tailX = coreX - engine.ignitionCoreVx * 0.085f
          val tailY = coreY - engine.ignitionCoreVy * 0.085f
          bulletPaint.color = Color.argb(195, 0, 245, 212)
          bulletPaint.strokeWidth = 14f
          canvas.drawLine(coreX, coreY, tailX, tailY, bulletPaint)
          bulletCorePaint.strokeWidth = 6f
          canvas.drawLine(coreX, coreY, tailX, tailY, bulletCorePaint)
        }
        val r = 34f + 5f * pulse
        drawFluxCoreOrbCoreAndHalo(
          canvas = canvas,
          cx = coreX,
          cy = coreY,
          r = r,
          pulsePhase = tSec * 4.2f,
        )
        drawWorldOverheadBanner(
          canvas = canvas,
          text = "IGNITION FLUX CORE",
          worldX = coreX,
          worldY = coreY - r - 18f,
          fillColor = Color.parseColor("#FACC15"),
          worldScale = curWorldScale,
          sizeMultiplier = 1.15f,
        )
      } else {
        // Carrier Beacon Halo around the ship carrying the Ignition Flux Core
        val haloR = 56f + 8f * pulse
        anomalyRingPaint.strokeWidth = 4.2f
        anomalyRingPaint.color = Color.argb(220, 250, 204, 21)
        canvas.drawCircle(coreX, coreY, haloR, anomalyRingPaint)
        anomalyRingPaint.strokeWidth = 2.2f
        anomalyRingPaint.color = Color.argb(195, 0, 245, 212)
        canvas.drawCircle(coreX, coreY, haloR + 10f, anomalyRingPaint)
      }
    }
  }

  private fun drawFreeFluxCoreOrb(
    canvas: Canvas,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float,
  ) {
    val orb = engine.fluxCoreOrb
    if (orb.x < viewLeft - 140f || orb.x > viewRight + 140f ||
      orb.y < viewTop - 140f || orb.y > viewBottom + 140f
    ) {
      return
    }
    val coreRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.FLUX_CORE_ORB)
    val pulse = 0.5f + 0.5f * sin(orb.pulsePhase)
    val r = (38f + 6f * pulse) * coreRec.pixelScale.coerceIn(0.65f, 1.45f)

    if (orb.ejectDecelTimerSec > 0f && hypot(orb.vx, orb.vy) > 25f) {
      val tailX = orb.x - orb.vx * 0.085f
      val tailY = orb.y - orb.vy * 0.085f
      bulletPaint.color = Color.argb(190, 250, 204, 21)
      bulletPaint.strokeWidth = 14f
      canvas.drawLine(orb.x, orb.y, tailX, tailY, bulletPaint)
      bulletCorePaint.strokeWidth = 6f
      canvas.drawLine(orb.x, orb.y, tailX, tailY, bulletCorePaint)
    }

    drawFluxCoreOrbCoreAndHalo(
      canvas = canvas,
      cx = orb.x,
      cy = orb.y,
      r = r,
      pulsePhase = orb.pulsePhase,
    )

    val statusLbl =
      if (orb.ejectDecelTimerSec > 0f) {
        "FLUX CORE EJECTED (${orb.ejectDecelTimerSec.toInt()}s)"
      } else {
        "FLUX CORE SINGULARITY (+15/S)"
      }
    drawWorldOverheadBanner(
      canvas = canvas,
      text = statusLbl,
      worldX = orb.x,
      worldY = orb.y - r - 18f,
      fillColor = Color.parseColor("#FACC15"),
      worldScale = if (isHubOverwatchMode) currentRenderWorldScale else engine.effectiveCameraScale(),
      sizeMultiplier = 1.18f,
    )
  }

  /**
   * Renders enlarged, zoom-compensated world overhead text banners above Playfield Rifts,
   * Stasis Bubbles, Flux Core Carriers, Rift Control Zones, and Stasis Breach Jails.
   * Hidden cleanly below `1.55x` Hub Overwatch zoom (`overwatchLabelAlphaFactor`) and fades in as you zoom closer.
   */
  private fun drawWorldOverheadBanner(
    canvas: Canvas,
    text: String,
    worldX: Float,
    worldY: Float,
    fillColor: Int,
    worldScale: Float,
    sizeMultiplier: Float = 1.0f,
    alpha: Int = 255,
  ) {
    val clampedAlpha = (alpha.coerceIn(0, 255) * overwatchLabelAlphaFactor).roundToInt().coerceIn(0, 255)
    if (clampedAlpha < 6) return

    val safeScale = worldScale.coerceAtLeast(0.15f)
    val baseTextScale = engine.playfieldTextScale * RiftCalibrationState.labelTextScale
    val effectiveSizePx =
      (RiftCalibrationState.nametagFontSizePx * 0.68f * dpDensity * baseTextScale * sizeMultiplier) / safeScale

    shipLabelStrokePaint.strokeWidth = (2.4f * dpDensity * baseTextScale) / safeScale
    shipLabelStrokePaint.textSize = effectiveSizePx
    shipLabelStrokePaint.alpha = clampedAlpha
    shipLabelStrokePaint.textAlign = Paint.Align.CENTER

    shipLabelFillPaint.textSize = effectiveSizePx
    shipLabelFillPaint.color = fillColor
    shipLabelFillPaint.alpha = clampedAlpha
    shipLabelFillPaint.textAlign = Paint.Align.CENTER

    var drawWorldX = worldX
    var drawWorldY = worldY
    if (!isHubOverwatchMode && width > 0 && height > 0) {
      val vw = width.toFloat()
      val vh = height.toFloat()
      val screenX = currentRenderPivotX + (worldX - currentRenderCamX) * safeScale
      val screenY = currentRenderPivotY + (worldY - currentRenderCamY) * safeScale
      val nearEdgePadPx = 24f * dpDensity
      if (screenX in -nearEdgePadPx..(vw + nearEdgePadPx) &&
        screenY in -nearEdgePadPx..(vh + nearEdgePadPx)
      ) {
        var clampedScreenX = screenX
        var clampedScreenY = screenY
        // Guard lower-left thrust stick cluster so on-screen banners never overlap flight stick
        val thrustRightX = vw * 0.28f
        val thrustTopY = vh * 0.58f
        if (clampedScreenX < thrustRightX && clampedScreenY > thrustTopY) {
          val distToTop = clampedScreenY - thrustTopY
          val distToRight = thrustRightX - clampedScreenX
          if (distToTop <= distToRight) {
            clampedScreenY = thrustTopY - 4f * dpDensity
          } else {
            clampedScreenX = thrustRightX + 6f * dpDensity
          }
        }
        // Guard lower-right combat button cluster (REPEL / BOMB / GUNS)
        val guardLeftX = vw * 0.72f
        val guardTopY = vh * 0.56f
        if (clampedScreenX > guardLeftX && clampedScreenY > guardTopY) {
          val distToTop = clampedScreenY - guardTopY
          val distToLeft = clampedScreenX - guardLeftX
          if (distToTop <= distToLeft) {
            clampedScreenY = guardTopY - 4f * dpDensity
          } else {
            clampedScreenX = guardLeftX - 6f * dpDensity
          }
        }
        val leftMarginPx = 88f * dpDensity
        val rightMarginPx = 96f * dpDensity
        val topMarginPx = 54f * dpDensity
        val bottomMarginPx = 96f * dpDensity
        val minX = min(leftMarginPx, vw * 0.5f)
        val maxX = max(minX, vw - rightMarginPx)
        val minY = min(topMarginPx, vh * 0.5f)
        val maxY = max(minY, vh - bottomMarginPx)
        clampedScreenX = clampedScreenX.coerceIn(minX, maxX)
        clampedScreenY = clampedScreenY.coerceIn(minY, maxY)
        drawWorldX = currentRenderCamX + (clampedScreenX - currentRenderPivotX) / safeScale
        drawWorldY = currentRenderCamY + (clampedScreenY - currentRenderPivotY) / safeScale
      }
    }

    canvas.drawText(text, drawWorldX, drawWorldY, shipLabelStrokePaint)
    canvas.drawText(text, drawWorldX, drawWorldY, shipLabelFillPaint)
  }

  @Suppress("UNUSED_PARAMETER")
  private fun drawRankedModeScreenOverlay(
    canvas: Canvas,
    vw: Float,
    vh: Float,
    p: ShipEntity,
    effectiveCamX: Float,
    effectiveCamY: Float,
    worldScale: Float,
  ) {
    // Off-screen ally and active mode objective directional chevrons with distance readouts are
    // rendered uniformly in RiftHudOverlay so they stay clamped clear of all HUD controls without duplicate icons.
  }

  private fun drawExtrudedBox3D(
    canvas: Canvas,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    ex: Float,
    ey: Float,
    sideDarkColor: Int,
    sideLitColor: Int,
  ) {
    val tLeft = left + ex
    val tTop = top + ey
    val tRight = right + ex
    val tBottom = bottom + ey

    obstacleSideDarkPaint.color = sideDarkColor
    obstacleSideLitPaint.color = sideLitColor

    if (ey > 0.5f) {
      obstaclePath.reset()
      obstaclePath.moveTo(left, top)
      obstaclePath.lineTo(right, top)
      obstaclePath.lineTo(tRight, tTop)
      obstaclePath.lineTo(tLeft, tTop)
      obstaclePath.close()
      canvas.drawPath(obstaclePath, obstacleSideLitPaint)
    } else if (ey < -0.5f) {
      obstaclePath.reset()
      obstaclePath.moveTo(left, bottom)
      obstaclePath.lineTo(right, bottom)
      obstaclePath.lineTo(tRight, tBottom)
      obstaclePath.lineTo(tLeft, tBottom)
      obstaclePath.close()
      canvas.drawPath(obstaclePath, obstacleSideDarkPaint)
    }

    if (ex > 0.5f) {
      obstaclePath.reset()
      obstaclePath.moveTo(left, top)
      obstaclePath.lineTo(left, bottom)
      obstaclePath.lineTo(tLeft, tBottom)
      obstaclePath.lineTo(tLeft, tTop)
      obstaclePath.close()
      canvas.drawPath(obstaclePath, obstacleSideLitPaint)
    } else if (ex < -0.5f) {
      obstaclePath.reset()
      obstaclePath.moveTo(right, top)
      obstaclePath.lineTo(right, bottom)
      obstaclePath.lineTo(tRight, tBottom)
      obstaclePath.lineTo(tRight, tTop)
      obstaclePath.close()
      canvas.drawPath(obstaclePath, obstacleSideDarkPaint)
    }
  }

  private fun drawCircularNexusSafeRift(
    canvas: Canvas,
    p: ShipEntity,
    worldScale: Float,
    tSec: Float,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float,
  ) {
    val szPadRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.SAFE_ZONE_PAD)
    val szCX = engine.arenaCenterX
    val szCY = engine.arenaCenterY
    val szR = engine.getSafeZoneRadius() * szPadRec.pixelScale.coerceIn(0.6f, 1.6f)
    if (szCX + szR * 1.35f < viewLeft || szCX - szR * 1.35f > viewRight || szCY + szR * 1.35f < viewTop || szCY - szR * 1.35f > viewBottom) {
      return
    }

    val isLockedOut = p.safeZoneLockoutTimer > 0f && p.respawnTimer <= 0f
    val padGlow = VisualElementRecipe.parseHexColorSafe(szPadRec.glowHex, Color.rgb(0, 245, 212))
    val padTrim = VisualElementRecipe.parseHexColorSafe(szPadRec.trimHex, Color.rgb(56, 189, 248))
    val opScale = szPadRec.surfaceOpacity.coerceIn(0.30f, 1.0f)
    val szWallRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.SAFE_ZONE_WALL)
    val szTurb = szWallRec.shaderTurbulence.coerceIn(0.15f, 2.2f)
    val szGlowMult = szWallRec.glowIntensity.coerceIn(0.25f, 2.4f)
    val szBorderMult = szWallRec.borderWeight.coerceIn(0.5f, 2.2f)

    // Layer 1: Calm #030A16 Sanctuary Inside (r < szR) + Billowing Volumetric Storm Clouds Pressing Inward Outside (r in szR*0.92f..szR*1.32f)
    var drewAgsl = false
    if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated) {
      val rt = safeNexusRuntimeShader as? RuntimeShader
      if (rt != null) {
        rt.setFloatUniform("uCenter", szCX, szCY)
        rt.setFloatUniform("uRadius", szR)
        rt.setFloatUniform("uTime", tSec)
        rt.setFloatUniform("uLocked", if (isLockedOut) 1.0f else 0.0f)
        rt.setFloatUniform("uOpacity", opScale)
        rt.setFloatUniform("uTurbulence", szTurb)
        rt.setFloatUniform("uGlow", szGlowMult)
        safeNexusShaderPaint.shader = rt
        canvas.drawCircle(szCX, szCY, szR * 1.32f, safeNexusShaderPaint)
        safeNexusShaderPaint.shader = null
        drewAgsl = true
      }
    }
    if (!drewAgsl) {
      // Calm #030A16 sanctuary interior + multi-layer feathered volumetric storm-cloud shelves outside szR (API 24-32 / JVM fallback)
      anomalyFillPaint.color =
        if (isLockedOut) Color.argb(72, 69, 10, 10) else Color.argb((128 * opScale).toInt().coerceIn(55, 185), 3, 10, 22)
      canvas.drawCircle(szCX, szCY, szR, anomalyFillPaint)
      val stormColA = if (isLockedOut) Color.rgb(239, 68, 68) else Color.rgb(124, 58, 237)
      val stormColB = if (isLockedOut) Color.rgb(245, 158, 11) else padGlow
      RiftSpriteBaker.drawFeatheredStormRingClouds(
        canvas = canvas,
        cx = szCX,
        cy = szCY,
        ringRadius = szR * 1.05f,
        puffBaseRadius = szR * 0.24f,
        puffCount = 16,
        timeSec = tSec,
        spinRad = -tSec * 0.22f,
        colorA = stormColA,
        colorB = stormColB,
        alphaScale = (0.58f * opScale * szGlowMult.coerceIn(0.5f, 1.5f)).coerceIn(0.12f, 0.90f),
      )
    }

    val rimPulse = 0.5f + 0.5f * sin(tSec * (if (isLockedOut) 3.2f else 1.6f))
    val hubAccent =
      if (isLockedOut) {
        if (rimPulse > 0.5f) Color.parseColor("#EF4444") else Color.parseColor("#F59E0B")
      } else {
        padGlow
      }
    val hubSecondary = if (isLockedOut) Color.parseColor("#F59E0B") else padTrim
    val goldCol = if (isLockedOut) Color.parseColor("#EF4444") else Color.parseColor("#FACC15")

    // Layer 2: 5x Ship-Size (180px base world radius) Rift Station Metallic Safe-Zone Station Sprite
    // + Revolving Ops Holographic Ring (ZERO radial spoke lines, ZERO chevrons, ZERO interior wire circles)
    val stationR =
      (180f * RiftCalibrationState.safeZoneScale * szPadRec.pixelScale.coerceIn(0.65f, 1.45f))
        .coerceAtMost(szR * 0.86f)
        .coerceAtLeast(48f)

    // Smoothly Rotating 5x Normal-Mapped Metallic Rift Station Sprite (diameter = stationR * 2f)
    val stationBundle = RiftSpriteBaker.getSafeZoneStationRelightBundle()
    val stationBmp = stationBundle.albedoBitmap
    val halfBmp = stationBmp.width * 0.5f
    val stationScale = (stationR * 2f) / stationBmp.width.toFloat().coerceAtLeast(1f)
    val stationSpinDeg = (tSec * 7.5f) % 360f

    // Subtle deep-space under-shadow beneath the 5x Rift Station
    shadowMatrix.reset()
    shadowMatrix.postTranslate(-halfBmp, -halfBmp)
    shadowMatrix.postScale(stationScale * 0.98f, stationScale * 0.98f)
    shadowMatrix.postRotate(stationSpinDeg)
    shadowMatrix.postTranslate(szCX + 10f, szCY + 14f)
    canvas.drawBitmap(stationBmp, shadowMatrix, shipShadowPaint)

    // Revolving Ops Holo-Ring key light (orbiting at 46 deg/s on -16 deg tilted 0.38r ring) + strongest external Rift light
    val holoSpinRad = ((tSec * 46f) % 360f) * (PI.toFloat() / 180f)
    val holoLocalX = cos(holoSpinRad) * (stationR * 0.38f)
    val holoLocalY = sin(holoSpinRad) * (stationR * 0.38f) * 0.72f
    val holoWorldX = szCX + (holoLocalX * 0.96126f - holoLocalY * (-0.27564f))
    val holoWorldY = szCY + (holoLocalX * (-0.27564f) + holoLocalY * 0.96126f)
    val holoLightCol = if (isLockedOut) Color.rgb(244, 63, 94) else szPadRec.glowColorInt
    val holoLightIntensity =
      if (RiftVisualForgeState.pointLightEnabled) {
        (0.82f *
            szPadRec.glowIntensity.coerceIn(0.30f, 2.0f) *
            RiftVisualForgeState.dynamicLightIntensity.coerceIn(0f, 2.2f))
          .coerceIn(0f, 1.55f)
      } else {
        0f
      }
    selectTopTwoLightsAt(szCX, szCY, skipCenterNearX = szCX, skipCenterNearY = szCY)
    RiftSpriteBaker.drawNormalMappedSprite(
      canvas = canvas,
      bundle = stationBundle,
      cx = szCX,
      cy = szCY,
      drawSize = stationR * 2f,
      rotationRad = stationSpinDeg * (PI.toFloat() / 180f),
      paintAlpha = (opScale * 255f).roundToInt().coerceIn(75, 255),
      rimDepth = szPadRec.rimLightDepth,
      light1WorldX = holoWorldX,
      light1WorldY = holoWorldY,
      light1Color = holoLightCol,
      light1Intensity = holoLightIntensity,
      light2WorldX = resolvedLight1X,
      light2WorldY = resolvedLight1Y,
      light2Color = resolvedLight1Color,
      light2Intensity = resolvedLight1Intensity,
    )

    // Revolving 3D-Tilted Cyan/Gold Holographic Ring Orbiting Central Ops Spire (stationR * 0.34f)
    RiftSpriteBaker.drawSafeZoneStationHoloRing(
      c = canvas,
      cx = szCX,
      cy = szCY,
      stationRadius = stationR,
      timeSec = tSec,
      isLockedOut = isLockedOut,
      alphaScale = opScale,
    )

    // Layer 3: Localized Inward-Blooming Safe-Harbor Cloud Wisps + Color-Shifting Fractal Branching Lightning along szR (zero solid jagged polylines or wire rims)
    RiftSpriteBaker.drawLocalizedIngressPlumes(
      canvas = canvas,
      cx = szCX,
      cy = szCY,
      outerRimR = szR * 0.985f,
      innerReachR = max(stationR * 1.08f, szR * 0.66f),
      plumeCount = 8,
      phaseRad = -tSec * 0.45f,
      outerColor = hubSecondary,
      midColor = hubAccent,
      coreColor = Color.WHITE,
      fadeAlpha = (0.72f * opScale).coerceIn(0.20f, 0.88f),
      swirlBias = 0.18f,
    )
    val rimColor = hubAccent
    val deepSafeCol = if (isLockedOut) Color.rgb(153, 27, 27) else Color.rgb(55, 48, 163)
    RiftSpriteBaker.drawFractalPerimeterLightningArcs(
      canvas = canvas,
      cx = szCX,
      cy = szCY,
      radius = szR,
      timeSec = tSec,
      spinRad = -tSec * 0.24f,
      arcCount = 7,
      deepColor = deepSafeCol,
      midColor = hubSecondary,
      brightColor = rimColor,
      coreColor = if (isLockedOut) Color.rgb(255, 228, 230) else Color.rgb(224, 242, 254),
      fadeAlpha = (opScale * 0.92f).coerceIn(0.20f, 1.0f),
      strokeWeight = (szBorderMult * 0.58f).coerceIn(0.45f, 1.15f),
      seedOffset = 8.7f,
    )

    // Layer 4: Readable Zoom-Compensated Safe-Harbor Banner
    val safeScale = worldScale.coerceAtLeast(0.15f)
    val safeBannerText =
      when {
        isLockedOut ->
          String.format(
            java.util.Locale.US,
            "SANCTUARY LOCKED • %.1fs // REPULSION SHIELD ACTIVE",
            p.safeZoneLockoutTimer,
          )
        p.inSafeZone && p.respawnTimer <= 0f -> {
          val rem = max(0f, RiftCalibrationState.safeZoneIdleLimitSec - p.safeZoneStayTimer)
          String.format(java.util.Locale.US, "RIFT STATION SANCTUARY // WEAPONS DISARMED • EVICTION WARP IN %.1fs", rem)
        }
        else ->
          String.format(java.util.Locale.US, "RIFT STATION SANCTUARY // WEAPONS DISARMED • %.0fs MAX STAY", RiftCalibrationState.safeZoneIdleLimitSec)
      }
    drawWorldOverheadBanner(
      canvas = canvas,
      text = safeBannerText,
      worldX = szCX,
      worldY = szCY - szR - (24f / safeScale),
      fillColor = if (isLockedOut) rimColor else Color.parseColor("#67E8F9"),
      worldScale = worldScale,
      sizeMultiplier = 1.22f,
      alpha = 245,
    )
  }

  private fun drawLightningBoltBranch(
    canvas: Canvas,
    x0: Float,
    y0: Float,
    x1: Float,
    y1: Float,
    jitterAmp: Float,
    seedPhase: Float,
    outerCol: Int,
    midCol: Int,
  ) {
    val dx = x1 - x0
    val dy = y1 - y0
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val px = -dy / len
    val py = dx / len
    val steps = 8
    lightningPath.reset()
    lightningForkPath.reset()
    lightningPath.moveTo(x0, y0)

    var branchAx = x0 + dx * 0.38f
    var branchAy = y0 + dy * 0.38f
    var branchBx = x0 + dx * 0.68f
    var branchBy = y0 + dy * 0.68f

    for (k in 1 until steps) {
      val frac = k.toFloat() / steps.toFloat()
      val env = sin(frac * PI.toFloat())
      val n = sin(seedPhase * 11.3f + k * 3.7f) * cos(seedPhase * 6.9f - k * 2.3f)
      val jx = x0 + dx * frac + px * jitterAmp * env * n
      val jy = y0 + dy * frac + py * jitterAmp * env * n
      if (k == 3) {
        branchAx = jx
        branchAy = jy
      } else if (k == 5) {
        branchBx = jx
        branchBy = jy
      }
      lightningPath.lineTo(jx, jy)
    }
    lightningPath.lineTo(x1, y1)

    // Two organic midpoint-kinked forked sub-branches (Paint.Cap.ROUND & Paint.Join.ROUND)
    val baseAng = atan2(dy, dx)
    for (fIdx in 0..1) {
      val bx = if (fIdx == 0) branchAx else branchBx
      val by = if (fIdx == 0) branchAy else branchBy
      val sign = if ((fIdx == 0) == (sin(seedPhase * 4.1f) >= 0f)) 1f else -1f
      val forkAng = baseAng + sign * (0.48f + 0.18f * cos(seedPhase * 3.3f + fIdx))
      val forkLen = len * (if (fIdx == 0) 0.34f else 0.26f)
      val midForkAng = forkAng - sign * 0.16f
      val mx = bx + cos(midForkAng) * (forkLen * 0.52f)
      val my = by + sin(midForkAng) * (forkLen * 0.52f)
      val tx = bx + cos(forkAng) * forkLen
      val ty = by + sin(forkAng) * forkLen
      lightningForkPath.moveTo(bx, by)
      lightningForkPath.lineTo(mx, my)
      lightningForkPath.lineTo(tx, ty)
    }

    lightningOuterPaint.color = outerCol
    lightningOuterPaint.strokeWidth = 10f
    canvas.drawPath(lightningPath, lightningOuterPaint)
    lightningOuterPaint.strokeWidth = 6.2f
    canvas.drawPath(lightningForkPath, lightningOuterPaint)
    lightningOuterPaint.strokeWidth = 10f

    lightningMidPaint.color = midCol
    lightningMidPaint.strokeWidth = 4.4f
    canvas.drawPath(lightningPath, lightningMidPaint)
    lightningMidPaint.strokeWidth = 2.6f
    canvas.drawPath(lightningForkPath, lightningMidPaint)
    lightningMidPaint.strokeWidth = 4.4f

    lightningCorePaint.strokeWidth = 1.9f
    canvas.drawPath(lightningPath, lightningCorePaint)
    lightningCorePaint.strokeWidth = 1.15f
    canvas.drawPath(lightningForkPath, lightningCorePaint)
    lightningCorePaint.strokeWidth = 2.0f
  }

  private fun drawCircularContainmentPerimeter(
    canvas: Canvas,
    @Suppress("UNUSED_PARAMETER") camX: Float,
    @Suppress("UNUSED_PARAMETER") camY: Float,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float,
  ) {
    if (!engine.isOuterStormWallActive()) return
    val cx = engine.arenaCenterX
    val cy = engine.arenaCenterY
    val r = engine.arenaRadius
    val monoSec = currentMonoTimeSec
    val perimRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.ARENA_PERIMETER_RING)
    val rawPerimTrim = VisualElementRecipe.parseHexColorSafe(perimRec.trimHex, Color.parseColor("#38BDF8"))
    val rawPerimGlow = VisualElementRecipe.parseHexColorSafe(perimRec.glowHex, Color.parseColor("#00F5D4"))
    val perimAbyssal = if (isHubOverwatchMode) 0f else engine.skirmishAbyssalBlend.coerceIn(0f, 1f)
    val perimTrim =
      if (perimAbyssal > 0.01f) {
        Color.rgb(
          (Color.red(rawPerimTrim) + (16 - Color.red(rawPerimTrim)) * perimAbyssal).roundToInt().coerceIn(0, 255),
          (Color.green(rawPerimTrim) + (185 - Color.green(rawPerimTrim)) * perimAbyssal).roundToInt().coerceIn(0, 255),
          (Color.blue(rawPerimTrim) + (129 - Color.blue(rawPerimTrim)) * perimAbyssal).roundToInt().coerceIn(0, 255),
        )
      } else {
        rawPerimTrim
      }
    val perimGlow =
      if (perimAbyssal > 0.01f) {
        Color.rgb(
          (Color.red(rawPerimGlow) + (52 - Color.red(rawPerimGlow)) * perimAbyssal).roundToInt().coerceIn(0, 255),
          (Color.green(rawPerimGlow) + (211 - Color.green(rawPerimGlow)) * perimAbyssal).roundToInt().coerceIn(0, 255),
          (Color.blue(rawPerimGlow) + (153 - Color.blue(rawPerimGlow)) * perimAbyssal).roundToInt().coerceIn(0, 255),
        )
      } else {
        rawPerimGlow
      }

    // Layer 1: Seamless 360-Degree Volumetric Outer Storm Wall (viewport-clamped FILL quad — zero East seam, zero outer clip ring)
    val perimTurb = perimRec.shaderTurbulence.coerceIn(0.15f, 2.2f)
    val perimGlowMult = perimRec.glowIntensity.coerceIn(0.25f, 2.4f)
    val perimOpacity = perimRec.surfaceOpacity.coerceIn(0.25f, 1.0f)
    var drewStormShader = false
    if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated) {
      val rt = stormBoundaryRuntimeShader as? RuntimeShader
      if (rt != null) {
        rt.setFloatUniform("uCenter", cx, cy)
        rt.setFloatUniform("uRadius", r)
        rt.setFloatUniform("uTime", monoSec)
        rt.setFloatUniform("uTurbulence", perimTurb)
        rt.setFloatUniform("uGlow", perimGlowMult)
        rt.setFloatUniform("uOpacity", perimOpacity)
        rt.setFloatUniform("uGlowRGB", Color.red(perimGlow) / 255f, Color.green(perimGlow) / 255f, Color.blue(perimGlow) / 255f)
        rt.setFloatUniform("uTrimRGB", Color.red(perimTrim) / 255f, Color.green(perimTrim) / 255f, Color.blue(perimTrim) / 255f)
        perimeterStormShaderPaint.shader = rt
        val left = max(viewLeft - 64f, cx - r - 260f)
        val top = max(viewTop - 64f, cy - r - 260f)
        val right = min(viewRight + 64f, cx + r + 260f)
        val bottom = min(viewBottom + 64f, cy + r + 260f)
        if (left < right && top < bottom) {
          canvas.drawRect(left, top, right, bottom, perimeterStormShaderPaint)
        }
        perimeterStormShaderPaint.shader = null
        drewStormShader = true
      }
    }

    val segCount = 64
    val twoPi = PI.toFloat() * 2f
    if (!drewStormShader) {
      // Soft feathered volumetric storm-cloud puffs along visible perimeter arc (API 24-32 / JVM fallback — zero boxy polygons or jagged lines)
      val puffAlpha = (145 * perimOpacity * perimGlowMult.coerceIn(0.5f, 1.4f)).roundToInt().coerceIn(35, 225)
      buffGlowPaint.alpha = puffAlpha
      for (i in 0 until segCount) {
        val ang = (i.toFloat() / segCount.toFloat()) * twoPi + monoSec * 0.018f
        val driftR = r - 24f + sin(monoSec * 0.85f + i * 1.9f) * 28f
        val px = cx + cos(ang) * driftR
        val py = cy + sin(ang) * driftR
        if (px < viewLeft - 260f || px > viewRight + 260f || py < viewTop - 260f || py > viewBottom + 260f) continue
        val puffR = 175f + 35f * sin(monoSec * 1.1f + i * 2.3f)
        nebulaDstRect.set(px - puffR, py - puffR, px + puffR, py + puffR)
        val stamp = if (i % 2 == 0) RiftSpriteBaker.nebulaCyanStamp else RiftSpriteBaker.nebulaVioletStamp
        canvas.drawBitmap(stamp, null, nebulaDstRect, buffGlowPaint)
      }
      buffGlowPaint.alpha = 255
    }

    // Layer 2: Organic Cloud-to-Cloud Branching Sheet Lightning inside the visible 280px storm band (ZERO solid jagged rim polylines!)
    for (i in 0 until segCount) {
      val baseAng = (i.toFloat() / segCount.toFloat()) * twoPi
      val px = cx + cos(baseAng) * r
      val py = cy + sin(baseAng) * r
      if (px < viewLeft - 280f || px > viewRight + 280f || py < viewTop - 280f || py > viewBottom + 280f) continue
      val flashWave = 0.5f + 0.5f * sin(monoSec * 1.85f + i * 2.71f) * cos(monoSec * 1.25f - i * 1.83f)
      if (flashWave > 0.85f) {
        val env = ((flashWave - 0.85f) / 0.15f).coerceIn(0.15f, 1.0f)
        val spanAng = baseAng + (twoPi / segCount.toFloat()) * (1.35f + 0.45f * sin(monoSec * 0.7f + i))
        val r0 = r - 48f + sin(monoSec * 1.1f + i) * 28f
        val r1 = r + 18f + cos(monoSec * 1.25f - i) * 24f
        val colorMix = 0.5f + 0.5f * sin(monoSec * 1.0f + i * 1.3f)
        val sheetCol = blendColorsInt(perimTrim, perimGlow, colorMix)
        drawLightningBoltBranch(
          canvas = canvas,
          x0 = cx + cos(baseAng) * r0,
          y0 = cy + sin(baseAng) * r0,
          x1 = cx + cos(spanAng) * r1,
          y1 = cy + sin(spanAng) * r1,
          jitterAmp = 18f,
          seedPhase = monoSec * 1.4f + i * 1.7f,
          outerCol = Color.argb((96 * perimOpacity * env).roundToInt().coerceIn(20, 165), 124, 58, 237),
          midCol = Color.argb((185 * perimOpacity * env).roundToInt().coerceIn(40, 215), Color.red(sheetCol), Color.green(sheetCol), Color.blue(sheetCol)),
        )
      }
    }

    // Layer 3: Live Proximity Branching Lightning striking outward toward ANY living ship within 220px of arenaRadius (zero root balls or crystal dots on wall)!
    val candidateShips = if (engine.hasJoinedMatch) engine.ships else listOf(engine.localPlayer)
    for (s in candidateShips) {
      if (s.respawnTimer > 0f) continue
      if (s.x < viewLeft - 260f || s.x > viewRight + 260f || s.y < viewTop - 260f || s.y > viewBottom + 260f) {
        continue
      }
      val dx = s.x - cx
      val dy = s.y - cy
      val distCenter = hypot(dx, dy)
      val distFromWall = r - distCenter
      if (distFromWall in -30f..220f && distCenter > 1f) {
        val proximityFrac = (1f - (distFromWall.coerceAtLeast(0f) / 220f)).coerceIn(0.18f, 1f)
        val rootAng = atan2(dy, dx)
        val rootX = cx + cos(rootAng) * (r + 12f)
        val rootY = cy + sin(rootAng) * (r + 12f)
        val outerAlpha = (165f * proximityFrac).toInt().coerceIn(45, 220)
        val midAlpha = (245f * proximityFrac).toInt().coerceIn(85, 255)
        drawLightningBoltBranch(
          canvas = canvas,
          x0 = rootX,
          y0 = rootY,
          x1 = s.x,
          y1 = s.y,
          jitterAmp = 24f * proximityFrac + 8f,
          seedPhase = monoSec * 5.8f + s.shipId * 1.7f,
          outerCol = Color.argb(outerAlpha, 168, 85, 247),
          midCol = Color.argb(midAlpha, 0, 245, 212),
        )
        if (proximityFrac > 0.55f) {
          val sideAng = rootAng + 0.045f * sin(monoSec * 7.5f + s.shipId)
          drawLightningBoltBranch(
            canvas = canvas,
            x0 = cx + cos(sideAng) * (r + 18f),
            y0 = cy + sin(sideAng) * (r + 18f),
            x1 = s.x,
            y1 = s.y,
            jitterAmp = 18f,
            seedPhase = monoSec * 7.1f + s.shipId * 3.1f,
            outerCol = Color.argb((outerAlpha * 0.75f).toInt(), 56, 189, 248),
            midCol = Color.argb((midAlpha * 0.85f).toInt(), 250, 204, 21),
          )
        }
        // Storm-plasma hull trailing filament curl on the starfighter hull (zero solid white ship hit-flashes)
        val hullRimX = s.x + cos(rootAng) * (s.radius * 0.72f)
        val hullRimY = s.y + sin(rootAng) * (s.radius * 0.72f)
        val wakeAng = rootAng + PI.toFloat() + 0.35f * sin(monoSec * 6.4f + s.shipId)
        RiftSpriteBaker.drawReactiveFilamentStrand(
          canvas = canvas,
          x0 = hullRimX,
          y0 = hullRimY,
          ctrlX = s.x + cos(wakeAng + 0.45f) * 26f,
          ctrlY = s.y + sin(wakeAng + 0.45f) * 26f,
          x1 = s.x + cos(wakeAng) * (36f + 22f * proximityFrac),
          y1 = s.y + sin(wakeAng) * (36f + 22f * proximityFrac),
          thickness = 2.8f + 1.4f * proximityFrac,
          outerColor = Color.rgb(168, 85, 247),
          midColor = Color.rgb(0, 245, 212),
          coreColor = Color.rgb(250, 204, 21),
          alphaFrac = proximityFrac * 0.88f,
        )
      }
    }
  }

  private fun drawTetheredHardLightForcefield(
    canvas: Canvas,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    camX: Float,
    camY: Float,
    railColor: Int,
    coreColor: Int,
    pulseAlphaFrac: Float = 1.0f,
  ) {
    val w = right - left
    val h = bottom - top
    val cx = left + w * 0.5f
    val cy = top + h * 0.5f
    val ex = ((cx - camX) * 0.036f).coerceIn(-18f, 18f)
    val ey = ((cy - camY) * 0.036f).coerceIn(-18f, 18f)
    val tLeft = left + ex
    val tTop = top + ey
    val tRight = right + ex
    val tBottom = bottom + ey

    // Translucent obsidian containment channel (#AA030814)
    obstacleCapPaint.color = Color.argb((170 * pulseAlphaFrac).toInt().coerceIn(45, 210), 3, 8, 20)
    arcRect.set(tLeft, tTop, tRight, tBottom)
    canvas.drawRoundRect(arcRect, 7f, 7f, obstacleCapPaint)

    val rRed = Color.red(railColor)
    val rGrn = Color.green(railColor)
    val rBlu = Color.blue(railColor)

    val isHorizontal = w >= h
    val ax = if (isHorizontal) tLeft + 10f else (tLeft + tRight) * 0.5f
    val ay = if (isHorizontal) (tTop + tBottom) * 0.5f else tTop + 10f
    val bx = if (isHorizontal) tRight - 10f else (tLeft + tRight) * 0.5f
    val by = if (isHorizontal) (tTop + tBottom) * 0.5f else tBottom - 10f

    // Outer plasma glow sheath
    bulletPaint.color = Color.argb((115 * pulseAlphaFrac).toInt().coerceIn(30, 180), rRed, rGrn, rBlu)
    bulletPaint.strokeWidth = min(w, h).coerceIn(10f, 22f)
    canvas.drawLine(ax, ay, bx, by, bulletPaint)

    // Dual parallel hard-light forcefield rails
    val railOffset = (min(w, h) * 0.24f).coerceIn(2.6f, 6.5f)
    anomalyRingPaint.strokeWidth = 2.4f
    anomalyRingPaint.color = Color.argb((235 * pulseAlphaFrac).toInt().coerceIn(70, 255), rRed, rGrn, rBlu)
    if (isHorizontal) {
      canvas.drawLine(ax, ay - railOffset, bx, by - railOffset, anomalyRingPaint)
      canvas.drawLine(ax, ay + railOffset, bx, by + railOffset, anomalyRingPaint)
    } else {
      canvas.drawLine(ax - railOffset, ay, bx - railOffset, by, anomalyRingPaint)
      canvas.drawLine(ax + railOffset, ay, bx + railOffset, by, anomalyRingPaint)
    }

    // White-cyan center plasma filament
    bulletCorePaint.color =
      Color.argb(
        (240 * pulseAlphaFrac).toInt().coerceIn(80, 255),
        Color.red(coreColor),
        Color.green(coreColor),
        Color.blue(coreColor),
      )
    bulletCorePaint.strokeWidth = 2.6f
    canvas.drawLine(ax, ay, bx, by, bulletCorePaint)
    bulletCorePaint.color = Color.WHITE

    // Twin 5-Stop Beveled Hexagonal Gunmetal Emitter Pylons anchored at both ends
    val pylonR = (min(w, h) * 0.58f).coerceIn(9.5f, 16.5f)
    for ((px, py) in arrayOf(ax to ay, bx to by)) {
      obstaclePath.reset()
      for (hIdx in 0 until 6) {
        val ha = (hIdx * PI / 3.0 - PI / 6.0).toFloat()
        val hx = px + cos(ha) * pylonR
        val hy = py + sin(ha) * pylonR
        if (hIdx == 0) obstaclePath.moveTo(hx, hy) else obstaclePath.lineTo(hx, hy)
      }
      obstaclePath.close()
      obstacleCapPaint.color = Color.parseColor("#1E293B")
      canvas.drawPath(obstaclePath, obstacleCapPaint)

      // Upper-left specular titanium bevel + dark armor outline
      anomalyRingPaint.strokeWidth = 2.0f
      anomalyRingPaint.color = Color.parseColor("#040914")
      canvas.drawPath(obstaclePath, anomalyRingPaint)
      anomalyRingPaint.strokeWidth = 1.5f
      anomalyRingPaint.color = Color.parseColor("#94A3B8")
      canvas.drawLine(
        px + cos((-5.0 * PI / 6.0).toFloat()) * (pylonR * 0.88f),
        py + sin((-5.0 * PI / 6.0).toFloat()) * (pylonR * 0.88f),
        px + cos((-PI / 6.0).toFloat()) * (pylonR * 0.88f),
        py + sin((-PI / 6.0).toFloat()) * (pylonR * 0.88f),
        anomalyRingPaint,
      )

      // Inner sovereign-gold collar + glowing cyan/core emitter lens
      anomalyRingPaint.strokeWidth = 1.4f
      anomalyRingPaint.color = Color.parseColor("#F59E0B")
      canvas.drawCircle(px, py, pylonR * 0.54f, anomalyRingPaint)
      obstacleBeaconPaint.color = railColor
      canvas.drawCircle(px, py, pylonR * 0.42f, obstacleBeaconPaint)
      obstacleBeaconPaint.color = Color.parseColor("#E0F2FE")
      canvas.drawCircle(px - pylonR * 0.08f, py - pylonR * 0.08f, pylonR * 0.19f, obstacleBeaconPaint)
    }
  }

  private fun pushSceneLight(
    lx: Float,
    ly: Float,
    range: Float,
    intensity: Float,
    color: Int,
  ) {
    val idx = activeSceneLightCount
    val maxLights = if (isHubOverwatchMode) min(8, sceneLightX.size) else sceneLightX.size
    if (idx >= maxLights || intensity <= 0.01f || range <= 10f) return
    sceneLightX[idx] = lx
    sceneLightY[idx] = ly
    sceneLightRange[idx] = range
    sceneLightBaseIntensity[idx] = intensity
    sceneLightColor[idx] = color
    activeSceneLightCount = idx + 1
  }

  private fun collectScenePointLights(
    p: ShipEntity,
    monoTimeSec: Float,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float,
  ) {
    RiftSpriteBaker.beginFrameRelightPass(forceReset = true)
    activeSceneLightCount = 0
    if (!RiftVisualForgeState.pointLightEnabled) return
    val masterGain = RiftVisualForgeState.dynamicLightIntensity.coerceIn(0f, 2.5f)
    if (masterGain <= 0.02f) return
    val maxLights = if (isHubOverwatchMode) min(8, sceneLightX.size) else sceneLightX.size

    // 1. Star Forge Interactive Point-Light Test Orb (when spawned on stage)
    val testOrb = RiftVisualForgeState.pointLightTestOrbWorldPos
    if (testOrb != null) {
      val orbRange = RiftVisualForgeState.projectileLightRadius.coerceIn(240f, 980f)
      pushSceneLight(testOrb.x, testOrb.y, orbRange, 1.38f * masterGain, Color.rgb(250, 204, 21))
    }

    // 2. Playfield Rifts & Unstable Merged Rifts (fixed canonical palettes)
    val anomalies = engine.anomalies
    for (i in 0 until anomalies.size) {
      if (activeSceneLightCount >= maxLights) break
      val anom = anomalies[i]
      val r = anom.physicalRadius * RiftCalibrationState.anomalyScale
      val reach =
        if (anom.isUnstableMergedRift) (r * 6.8f).coerceIn(580f, 1180f)
        else (r * 5.6f).coerceIn(480f, 940f)
      if (
        anom.x + reach < viewLeft ||
          anom.x - reach > viewRight ||
          anom.y + reach < viewTop ||
          anom.y - reach > viewBottom
      ) {
        continue
      }
      val col =
        if (anom.isUnstableMergedRift) {
          val phase = 0.5f + 0.5f * sin(monoTimeSec * 2.6f + anom.x * 0.002f)
          blendColorsInt(Color.rgb(0, 245, 212), Color.rgb(192, 132, 252), phase)
        } else {
          when (anom.riftKind) {
            PlayfieldRiftKind.VOID_RIFT -> Color.rgb(236, 72, 153)
            PlayfieldRiftKind.KINETIC_RIFT -> Color.rgb(190, 242, 100)
            PlayfieldRiftKind.STASIS_RIFT -> Color.rgb(103, 232, 249)
            PlayfieldRiftKind.STANDARD ->
              when (anom.type) {
                AnomalyType.PLASMA_RIFT -> Color.rgb(251, 113, 133)
                AnomalyType.REPULSOR_RIFT -> Color.rgb(125, 211, 252)
                AnomalyType.GRAVITY_RIFT -> Color.rgb(192, 132, 252)
                AnomalyType.CHRONO_RIFT -> Color.rgb(250, 204, 21)
                AnomalyType.PHASE_RIFT_A, AnomalyType.PHASE_RIFT_B -> Color.rgb(0, 245, 212)
              }
          }
        }
      val baseInt = (if (anom.isUnstableMergedRift) 1.48f else 1.24f) * masterGain
      pushSceneLight(anom.x, anom.y, reach, baseInt, col)
    }

    // 3. Central Safe-Zone Rift Harbor (when active in SECTOR_CONVERGENCE or FLUX_CORE)
    if (engine.hasActiveSafeZone() && activeSceneLightCount < maxLights) {
      val szReach = 1080f * RiftCalibrationState.safeZoneScale.coerceIn(0.6f, 1.5f)
      val cx = engine.arenaCenterX
      val cy = engine.arenaCenterY
      if (cx + szReach >= viewLeft && cx - szReach <= viewRight && cy + szReach >= viewTop && cy - szReach <= viewBottom) {
        val isLockedOut = p.safeZoneLockoutTimer > 0f && p.respawnTimer <= 0f
        val szCol = if (isLockedOut) Color.rgb(244, 63, 94) else Color.rgb(0, 245, 212)
        pushSceneLight(cx, cy, szReach, 1.12f * masterGain, szCol)
      }
    }

    // 4. Active Flux Core Singularity Orb (free or carried)
    if (engine.isFluxCoreRulesActive() && activeSceneLightCount < maxLights) {
      val carrierId = engine.fluxCoreCarrierEntityId
      var ox = engine.fluxCoreOrb.x
      var oy = engine.fluxCoreOrb.y
      if (carrierId.isNotEmpty()) {
        if (p.id == carrierId) {
          ox = p.x
          oy = p.y
        } else {
          val ships = engine.ships
          for (sIdx in 0 until ships.size) {
            val ship = ships[sIdx]
            if (ship.id == carrierId) {
              ox = ship.x
              oy = ship.y
              break
            }
          }
        }
      }
      val coreReach = 680f
      if (ox + coreReach >= viewLeft && ox - coreReach <= viewRight && oy + coreReach >= viewTop && oy - coreReach <= viewBottom) {
        val pulse = 0.88f + 0.12f * sin(engine.fluxCoreOrb.pulsePhase * 1.8f)
        pushSceneLight(ox, oy, coreReach, 1.28f * pulse * masterGain, Color.rgb(250, 204, 21))
      }
    }

    // 5. High-Energy Explosions (shockwaves), Kill Finisher Bursts & Goliath Siege Nuclear Cores
    val shockwaves = engine.shockwaves
    for (i in 0 until shockwaves.size) {
      if (activeSceneLightCount >= maxLights) break
      val sw = shockwaves[i]
      val lifeFrac = (1f - sw.r / sw.maxR.coerceAtLeast(1f)).coerceIn(0f, 1f)
      if (lifeFrac <= 0.18f) continue
      val swReach = (sw.maxR * 2.5f).coerceIn(260f, 680f)
      if (sw.x + swReach < viewLeft || sw.x - swReach > viewRight || sw.y + swReach < viewTop || sw.y - swReach > viewBottom) {
        continue
      }
      pushSceneLight(sw.x, sw.y, swReach, 1.34f * lifeFrac * masterGain, sw.color)
    }

    val finishers = engine.finisherBursts
    for (i in 0 until finishers.size) {
      if (activeSceneLightCount >= maxLights) break
      val fb = finishers[i]
      val inv = (1f - fb.ageSec / fb.maxLifeSec.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
      if (inv <= 0.06f) continue
      val fbReach = 620f
      if (fb.x + fbReach < viewLeft || fb.x - fbReach > viewRight || fb.y + fbReach < viewTop || fb.y - fbReach > viewBottom) {
        continue
      }
      val fbCol =
        when (fb.style.coerceIn(0, 4)) {
          1 -> Color.rgb(168, 85, 247)
          2 -> Color.rgb(250, 204, 21)
          3 -> Color.rgb(0, 245, 212)
          4 -> Color.rgb(244, 63, 94)
          else -> Color.rgb(56, 189, 248)
        }
      pushSceneLight(fb.x, fb.y, fbReach, 1.42f * inv * masterGain, fbCol)
    }

    val bombs = engine.bombs
    for (i in 0 until bombs.size) {
      if (activeSceneLightCount >= maxLights) break
      val bm = bombs[i]
      if (bm.type != "SIEGE") continue
      val siegeReach = 460f
      if (bm.x + siegeReach < viewLeft || bm.x - siegeReach > viewRight || bm.y + siegeReach < viewTop || bm.y - siegeReach > viewBottom) {
        continue
      }
      pushSceneLight(bm.x, bm.y, siegeReach, 1.16f * masterGain, Color.rgb(251, 146, 60))
    }
  }

  private fun selectTopTwoLightsAt(
    wx: Float,
    wy: Float,
    skipCenterNearX: Float = Float.NaN,
    skipCenterNearY: Float = Float.NaN,
  ) {
    resolvedLight1X = wx
    resolvedLight1Y = wy
    resolvedLight1Color = Color.WHITE
    resolvedLight1Intensity = 0f
    resolvedLight2X = wx
    resolvedLight2Y = wy
    resolvedLight2Color = Color.WHITE
    resolvedLight2Intensity = 0f

    val hasSkip = !skipCenterNearX.isNaN() && !skipCenterNearY.isNaN()
    val count = activeSceneLightCount
    for (i in 0 until count) {
      val lx = sceneLightX[i]
      val ly = sceneLightY[i]
      if (hasSkip) {
        val sdx = lx - skipCenterNearX
        val sdy = ly - skipCenterNearY
        if (sdx * sdx + sdy * sdy < 256f) continue
      }
      val dx = lx - wx
      val dy = ly - wy
      val range = sceneLightRange[i]
      val dSq = dx * dx + dy * dy
      if (dSq >= range * range) continue
      val dist = kotlin.math.sqrt(dSq)
      val falloff = (1f - dist / range).coerceIn(0f, 1f)
      val effIntensity = sceneLightBaseIntensity[i] * falloff * (0.45f + 0.55f * falloff)
      if (effIntensity > resolvedLight1Intensity) {
        resolvedLight2X = resolvedLight1X
        resolvedLight2Y = resolvedLight1Y
        resolvedLight2Color = resolvedLight1Color
        resolvedLight2Intensity = resolvedLight1Intensity

        resolvedLight1X = lx
        resolvedLight1Y = ly
        resolvedLight1Color = sceneLightColor[i]
        resolvedLight1Intensity = effIntensity
      } else if (effIntensity > resolvedLight2Intensity) {
        resolvedLight2X = lx
        resolvedLight2Y = ly
        resolvedLight2Color = sceneLightColor[i]
        resolvedLight2Intensity = effIntensity
      }
    }
  }

  private fun drawSpaceObstacle3D(
    canvas: Canvas,
    w: WallRect,
    camX: Float,
    camY: Float,
  ) {
    val left = w.x
    val top = w.y
    val right = w.x + w.w
    val bottom = w.y + w.h

    if (w.style == SpaceObstacleStyle.PERMANENT_BARRIER) {
      val szWallRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.SAFE_ZONE_WALL)
      drawTetheredHardLightForcefield(
        canvas = canvas,
        left = left,
        top = top,
        right = right,
        bottom = bottom,
        camX = camX,
        camY = camY,
        railColor = VisualElementRecipe.parseHexColorSafe(szWallRec.glowHex, Color.parseColor("#00F5D4")),
        coreColor = VisualElementRecipe.parseHexColorSafe(szWallRec.trimHex, Color.parseColor("#E0F2FE")),
        pulseAlphaFrac = szWallRec.surfaceOpacity.coerceIn(0.3f, 1.0f),
      )
      return
    }

    val forgeTarget =
      when (w.style) {
        SpaceObstacleStyle.ORBITAL_STATION -> ForgeElementTarget.OBSTACLE_ORBITAL_STATION
        SpaceObstacleStyle.ASTEROID_STATION -> ForgeElementTarget.OBSTACLE_ASTEROID_STATION
        SpaceObstacleStyle.CRYSTAL_ASTEROID -> ForgeElementTarget.OBSTACLE_SPACE_ASTEROID
        SpaceObstacleStyle.FLOATING_DEBRIS,
        SpaceObstacleStyle.PERMANENT_BARRIER -> ForgeElementTarget.OBSTACLE_FLOATING_DEBRIS
      }
    val obsRec = RiftVisualForgeState.getRecipe(forgeTarget)

    val wCx = left + w.w * 0.5f
    val wCy = top + w.h * 0.5f
    val visR = (max(w.w, w.h) * 0.56f * obsRec.pixelScale.coerceIn(0.70f, 1.35f)).coerceAtLeast(18f)
    val rotDeg =
      ((w.variantSeed * 47) and 359).toFloat() +
        if (w.style == SpaceObstacleStyle.ORBITAL_STATION) {
          (engine.traumaTimeSec * 4.5f) % 360f
        } else {
          0f
        }

    // 1. Soft 2.5D Camera-Offset Drop Shadow on the Sector Plane (away from camera)
    val ex = ((wCx - camX) * 0.045f).coerceIn(-22f, 22f)
    val ey = ((wCy - camY) * 0.045f).coerceIn(-22f, 22f)
    val obsBundle = RiftSpriteBaker.getSpaceObstacleRelightBundle(w.style, w.variantSeed)
    val bmp = obsBundle.albedoBitmap
    val bmpHalf = (bmp.width * 0.5f).coerceAtLeast(1f)
    val spriteScale = visR / bmpHalf

    shadowMatrix.reset()
    shadowMatrix.postTranslate(-bmpHalf, -bmpHalf)
    shadowMatrix.postRotate(rotDeg)
    shadowMatrix.postScale(spriteScale * 1.03f, spriteScale * 1.03f)
    shadowMatrix.postTranslate(wCx + ex, wCy + ey)
    canvas.drawBitmap(bmp, shadowMatrix, shipShadowPaint)

    // 2. Crisp 224x224 Normal-Mapped Obstacle Sprite at calmer luminance (alpha 228) so ships & projectiles pop cleanly
    val obsAlpha = (228f * obsRec.surfaceOpacity.coerceIn(0.35f, 1.0f)).roundToInt().coerceIn(85, 228)
    selectTopTwoLightsAt(wCx, wCy)
    RiftSpriteBaker.drawNormalMappedSprite(
      canvas = canvas,
      bundle = obsBundle,
      cx = wCx,
      cy = wCy,
      drawSize = visR * 2f,
      rotationRad = rotDeg * (PI.toFloat() / 180f),
      paintAlpha = obsAlpha,
      rimDepth = obsRec.rimLightDepth,
      light1WorldX = resolvedLight1X,
      light1WorldY = resolvedLight1Y,
      light1Color = resolvedLight1Color,
      light1Intensity = resolvedLight1Intensity,
      light2WorldX = resolvedLight2X,
      light2WorldY = resolvedLight2Y,
      light2Color = resolvedLight2Color,
      light2Intensity = resolvedLight2Intensity,
    )

    // 3. Ship-Style Expanding Directional Impact Ripple Arcs + Radial Armor Sparks at w.lastHitAngle (Zero White-Washing)
    if (w.hitFlashTimer > 0f) {
      val t = (w.hitFlashTimer / 0.22f).coerceIn(0f, 1f)
      val progress = 1f - t
      val degCenter = w.lastHitAngle * (180f / PI.toFloat())
      val isStationObs =
        w.style == SpaceObstacleStyle.ORBITAL_STATION || w.style == SpaceObstacleStyle.ASTEROID_STATION
      val outerRippleRgb =
        when {
          isStationObs && w.stationHitCounter >= 8 -> Color.rgb(239, 68, 68)
          isStationObs -> Color.rgb(56, 189, 248)
          w.style == SpaceObstacleStyle.CRYSTAL_ASTEROID -> Color.rgb(192, 132, 252)
          else -> Color.rgb(56, 189, 248)
        }
      val innerRippleRgb =
        when {
          isStationObs -> Color.rgb(250, 204, 21)
          w.style == SpaceObstacleStyle.CRYSTAL_ASTEROID -> Color.rgb(0, 245, 212)
          else -> Color.rgb(224, 242, 254)
        }

      // Outer expanding shield/hull deflection arc
      val outerR = visR * (0.94f + 0.18f * progress)
      val outerSweep = 56f + 28f * progress
      val outerAlpha = (t * 245f).roundToInt().coerceIn(0, 255)
      arcRect.set(wCx - outerR, wCy - outerR, wCx + outerR, wCy + outerR)
      shieldRipplePaint.strokeWidth = 3.6f * (0.55f + 0.45f * t)
      shieldRipplePaint.color =
        Color.argb(
          outerAlpha,
          Color.red(outerRippleRgb),
          Color.green(outerRippleRgb),
          Color.blue(outerRippleRgb),
        )
      canvas.drawArc(arcRect, degCenter - outerSweep * 0.5f, outerSweep, false, shieldRipplePaint)

      // Inner harmonic reaction arc hugging the impact rim
      val innerR = visR * (0.85f + 0.09f * progress)
      val innerSweep = 38f + 16f * progress
      val innerAlpha = (t * t * 225f).roundToInt().coerceIn(0, 255)
      arcRect.set(wCx - innerR, wCy - innerR, wCx + innerR, wCy + innerR)
      shieldRipplePaint.strokeWidth = 2.2f
      shieldRipplePaint.color =
        Color.argb(
          innerAlpha,
          Color.red(innerRippleRgb),
          Color.green(innerRippleRgb),
          Color.blue(innerRippleRgb),
        )
      canvas.drawArc(arcRect, degCenter - innerSweep * 0.5f, innerSweep, false, shieldRipplePaint)

      // Short radial armor sparks bursting outward along the impact normal
      val sparkAlpha = (t * 235f).roundToInt().coerceIn(0, 255)
      if (sparkAlpha > 16 && (!isHubOverwatchMode || overwatchLabelAlphaFactor >= 0.25f)) {
        shieldRipplePaint.strokeWidth = 1.9f
        shieldRipplePaint.color =
          Color.argb(
            sparkAlpha,
            Color.red(innerRippleRgb),
            Color.green(innerRippleRgb),
            Color.blue(innerRippleRgb),
          )
        for (sIdx in -2..2) {
          val sAng = w.lastHitAngle + sIdx * 0.17f
          val startR = visR * (0.88f + 0.14f * progress)
          val endR = startR + visR * (0.14f * t + 0.06f)
          canvas.drawLine(
            wCx + cos(sAng) * startR,
            wCy + sin(sAng) * startR,
            wCx + cos(sAng) * endR,
            wCy + sin(sAng) * endR,
            shieldRipplePaint,
          )
        }
      }
      shieldRipplePaint.strokeWidth = 3.2f
    }

    // 4. 10-Segment Station Defense Nova Charge Ring (ORBITAL_STATION & ASTEROID_STATION)
    if (
      (w.style == SpaceObstacleStyle.ORBITAL_STATION || w.style == SpaceObstacleStyle.ASTEROID_STATION) &&
        w.stationHitCounter > 0
    ) {
      val chargeR = (visR * 0.56f).coerceAtLeast(18f)
      arcRect.set(wCx - chargeR, wCy - chargeR, wCx + chargeR, wCy + chargeR)
      anomalyRingPaint.strokeWidth = 3.4f
      anomalyRingPaint.color =
        if (w.stationHitCounter >= 8) Color.parseColor("#EF4444") else Color.parseColor("#FACC15")
      for (seg in 0 until w.stationHitCounter.coerceIn(0, 10)) {
        canvas.drawArc(arcRect, -90f + seg * 36f, 26f, false, anomalyRingPaint)
      }
    }

    // 5. Circular Flux Integrity Ring whenever Obstacle Takes Damage (w.hp < w.maxHp)
    if (w.hp < w.maxHp) {
      val hpFrac = (w.hp / w.maxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
      val integR = (visR * 0.84f).coerceAtLeast(20f)
      arcRect.set(wCx - integR, wCy - integR, wCx + integR, wCy + integR)
      anomalyRingPaint.strokeWidth = 3.8f
      anomalyRingPaint.color = Color.argb(145, 15, 23, 42)
      canvas.drawCircle(wCx, wCy, integR, anomalyRingPaint)
      anomalyRingPaint.color =
        when {
          hpFrac > 0.55f -> Color.parseColor("#00F5D4")
          hpFrac > 0.25f -> Color.parseColor("#FACC15")
          else -> Color.parseColor("#EF4444")
        }
      canvas.drawArc(arcRect, -90f, hpFrac * 360f, false, anomalyRingPaint)
    }
  }

  private fun drawPermanentBarrier3D(
    canvas: Canvas,
    bw: BrickWallEntity,
    isFriendlyWall: Boolean,
    camX: Float,
    camY: Float,
  ) {
    val barrierRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.PLACED_STASIS_BARRIER)
    val pulseAlpha =
      if (bw.life <= 5.0f) {
        val warnWave = 0.55f + 0.45f * sin(engine.traumaTimeSec * 19.6f)
        warnWave.coerceIn(0.38f, 1.0f)
      } else {
        barrierRec.surfaceOpacity.coerceIn(0.35f, 1.0f)
      }
    val railColor =
      if (!barrierRec.isFactoryDefault) {
        VisualElementRecipe.parseHexColorSafe(barrierRec.glowHex, Color.parseColor("#00F5D4"))
      } else if (isFriendlyWall) {
        Color.parseColor("#00F5D4")
      } else {
        Color.parseColor("#38BDF8")
      }
    val coreColor =
      if (!barrierRec.isFactoryDefault) {
        VisualElementRecipe.parseHexColorSafe(barrierRec.trimHex, Color.parseColor("#E0F2FE"))
      } else if (isFriendlyWall) {
        Color.parseColor("#E0F2FE")
      } else {
        Color.parseColor("#BAE6FD")
      }
    drawTetheredHardLightForcefield(
      canvas = canvas,
      left = bw.x,
      top = bw.y,
      right = bw.x + bw.w,
      bottom = bw.y + bw.h,
      camX = camX,
      camY = camY,
      railColor = railColor,
      coreColor = coreColor,
      pulseAlphaFrac = pulseAlpha,
    )
    if (bw.stackCount > 1) {
      val curScale = engine.effectiveCameraScale().coerceAtLeast(0.15f)
      drawWorldOverheadBanner(
        canvas = canvas,
        text = "BARRIER x${bw.stackCount}",
        worldX = bw.x + bw.w * 0.5f,
        worldY = bw.y - (12f / curScale),
        fillColor = Color.parseColor("#00F5D4"),
        worldScale = curScale,
        sizeMultiplier = 0.98f,
        alpha = (235 * pulseAlpha).toInt().coerceIn(90, 255),
      )
    }
  }

  private fun drawRaycastTrajectory(canvas: Canvas, pts: List<TrajectoryPoint>, color: Int) {
    if (pts.size < 2) return
    trajectoryLinePaint.color = color
    trajPath.reset()
    trajPath.moveTo(pts[0].x, pts[0].y)
    for (i in 1 until pts.size) {
      val pt = pts[i]
      if (pt.isWarp && pt.isBounce) {
        trajPath.moveTo(pt.x, pt.y)
      } else {
        trajPath.lineTo(pt.x, pt.y)
      }
    }
    canvas.drawPath(trajPath, trajectoryLinePaint)
    for (pt in pts) {
      if (pt.isWarp) {
        bombRingPaint.color = Color.parseColor("#2DD4BF")
        canvas.drawCircle(pt.x, pt.y, 9.0f, bombRingPaint)
      } else if (pt.isBounce) {
        bombRingPaint.color = color
        canvas.drawCircle(pt.x, pt.y, 6.5f, bombRingPaint)
      }
    }
  }

  private fun hasActiveAirborneSiegeBomb(p: ShipEntity): Boolean {
    if (p.spec.id != 4 && p.spec.bombType != "SIEGE") return false
    val list = engine.bombs
    for (i in 0 until list.size) {
      val b = list[i]
      if (b.ownerId == p.id && b.type == "SIEGE") return true
    }
    return false
  }

  private fun drawTouchControlsOverlay(canvas: Canvas, p: ShipEntity) {
    val unlocked = RiftCalibrationState.isUiUnlockedForDragging
    if (!engine.hasJoinedMatch && !unlocked) return
    val gpConnected = RiftCalibrationState.gamepadConnected
    val gpIdleAlpha = (RiftCalibrationState.gamepadIdleTouchOpacity * 255f).toInt().coerceIn(20, 240)

    // 1. Always-Visible Left Dynamic Thumbstick (0.55 opacity when touch idle, gamepadIdleTouchOpacity when gamepad idle, 1.0 when active or unlocked)
    val leftActive = leftPointerId != MotionEvent.INVALID_POINTER_ID || gamepadLeftStickActive
    val stickAlphaScale =
      when {
        leftActive || unlocked -> 1.0f
        gpConnected -> RiftCalibrationState.gamepadIdleTouchOpacity
        else -> 0.55f
      }
    val baseLeftX = effLeftBaseX()
    val baseLeftY = effLeftBaseY()
    val effLeftR = effLeftRadius()
    // Lock all concentric rings and center puck to shared (baseLeftX, baseLeftY) center when UI Unlock is active
    val lx = if (leftPointerId != MotionEvent.INVALID_POINTER_ID && !unlocked) leftOriginX else baseLeftX
    val ly = if (leftPointerId != MotionEvent.INVALID_POINTER_ID && !unlocked) leftOriginY else baseLeftY
    val kx = if (leftActive && !unlocked) leftCurX else baseLeftX
    val ky = if (leftActive && !unlocked) leftCurY else baseLeftY

    hudCircleFillPaint.color = Color.argb((110 * stickAlphaScale).toInt(), 8, 18, 34)
    canvas.drawCircle(lx, ly, effLeftR, hudCircleFillPaint)

    hudCircleStrokePaint.color =
      if (p.afterburning) {
        Color.argb((255 * stickAlphaScale).toInt(), 245, 158, 11)
      } else {
        Color.argb((220 * stickAlphaScale).toInt(), 56, 189, 248)
      }
    canvas.drawCircle(lx, ly, effLeftR, hudCircleStrokePaint)

    // Afterburner 80% threshold ring (concentric with outer ring)
    hudCircleStrokePaint.strokeWidth = 1.5f
    hudCircleStrokePaint.color = Color.argb((110 * stickAlphaScale).toInt(), 245, 158, 11)
    canvas.drawCircle(lx, ly, effLeftR * 0.80f, hudCircleStrokePaint)
    hudCircleStrokePaint.strokeWidth = 2.6f

    // 70-Degree Directional Thrust Arc along the outer rim when Left Stick is deflected (leftStickMag > 0.08f)
    if (engine.leftStickMag > 0.08f && !unlocked) {
      arcRect.set(lx - effLeftR, ly - effLeftR, lx + effLeftR, ly + effLeftR)
      hudCircleStrokePaint.strokeWidth = 3.5f * dpDensity
      hudCircleStrokePaint.color =
        if (p.afterburning) {
          Color.parseColor("#F59E0B")
        } else {
          Color.parseColor("#00F5D4")
        }
      val centerDeg = (engine.leftStickAngle * 180f / PI.toFloat())
      canvas.drawArc(arcRect, centerDeg - 35f, 70f, false, hudCircleStrokePaint)
      hudCircleStrokePaint.strokeWidth = 2.6f
    }

    val knobR = effLeftR * 0.42f
    hudCircleFillPaint.color =
      if (p.afterburning) {
        Color.argb((240 * stickAlphaScale).toInt(), 245, 158, 11)
      } else {
        Color.argb((230 * stickAlphaScale).toInt(), 56, 189, 248)
      }
    canvas.drawCircle(kx, ky, knobR, hudCircleFillPaint)

    hudLabelPaint.textSize = 9.0f * dpDensity * RiftCalibrationState.leftStickScale.coerceIn(0.70f, 1.40f)
    hudLabelPaint.color = Color.argb((255 * stickAlphaScale).toInt(), 3, 7, 18)
    canvas.drawText(
      if (p.afterburning) "BURN" else "THRUST",
      kx,
      ky + 3.2f * dpDensity,
      hudLabelPaint,
    )

    if (unlocked) {
      canvas.drawCircle(lx, ly, effLeftR, unlockDashPaint)
      drawUnlockCornerBadge(canvas, lx + effLeftR * 0.707f, ly - effLeftR * 0.707f)
    }

    val disarmedInSafeZone = !p.canFire && !unlocked
    val gunCost = p.spec.primaryCost.toInt()
    val arcScale = RiftCalibrationState.combatArcScale.coerceIn(0.70f, 1.40f)

    // 2. Primary Right [FIRE] Stick with exact Per-Ship Primary Weapon Label & Flux Prism Cost + 32dp Cancel Deadzone Ring
    val fX = effFireBtnX()
    val fY = effFireBtnY()
    val fR = effFireRadius()
    val rightStickActive =
      firePointerId != MotionEvent.INVALID_POINTER_ID || gamepadRightStickActive || engine.fireStickActive
    val fireAlpha =
      when {
        disarmedInSafeZone -> 110
        gpConnected && !rightStickActive && !unlocked -> gpIdleAlpha
        else -> 255
      }
    hudCircleFillPaint.color =
      when {
        disarmedInSafeZone -> Color.argb(85, 45, 20, 28)
        engine.isCancelActive -> Color.argb(190, 127, 29, 29)
        engine.fireStickActive -> Color.argb(175, 95, 16, 30)
        gpConnected && !rightStickActive && !unlocked -> Color.argb((gpIdleAlpha * 0.6f).toInt(), 65, 12, 22)
        else -> Color.argb(145, 65, 12, 22)
      }
    canvas.drawCircle(fX, fY, fR, hudCircleFillPaint)
    hudCircleStrokePaint.color =
      when {
        disarmedInSafeZone -> Color.argb(100, 239, 68, 68)
        p.multiShotCharges > 0 -> Color.argb(fireAlpha, 250, 204, 21)
        else -> Color.argb(fireAlpha, 239, 68, 68)
      }
    canvas.drawCircle(fX, fY, fR, hudCircleStrokePaint)

    if (engine.fireStickActive && fireHasExitedDeadzone && !unlocked) {
      hudCircleStrokePaint.strokeWidth = 2.0f
      hudCircleStrokePaint.color =
        if (engine.isCancelActive) Color.parseColor("#EF4444") else Color.argb(110, 239, 68, 68)
      canvas.drawCircle(fX, fY, cancelDeadzonePx, hudCircleStrokePaint)
      hudCircleStrokePaint.strokeWidth = 2.6f
    }

    val fkX =
      if ((firePointerId != MotionEvent.INVALID_POINTER_ID || gamepadRightStickActive) && !unlocked) fireCurX
      else fX
    val fkY =
      if ((firePointerId != MotionEvent.INVALID_POINTER_ID || gamepadRightStickActive) && !unlocked) fireCurY
      else fY
    hudCircleFillPaint.color =
      when {
        disarmedInSafeZone -> Color.argb(95, 140, 40, 52)
        engine.isCancelActive -> Color.parseColor("#EF4444")
        engine.fireStickActive -> Color.argb(225, 195, 36, 52)
        gpConnected && !rightStickActive && !unlocked -> Color.argb((gpIdleAlpha * 0.78f).toInt(), 130, 26, 42)
        else -> Color.argb(175, 130, 26, 42)
      }
    canvas.drawCircle(fkX, fkY, fR * 0.64f, hudCircleFillPaint)

    if (engine.isCancelActive) {
      hudLabelPaint.textSize = 11.5f * dpDensity * arcScale
      hudLabelPaint.color = Color.argb(fireAlpha, 255, 255, 255)
      canvas.drawText("X", fkX, fkY - 1.0f * dpDensity * arcScale, hudLabelPaint)
      hudLabelPaint.textSize = 7.6f * dpDensity * arcScale
      hudLabelPaint.color = Color.argb(fireAlpha, 254, 202, 202)
      canvas.drawText("CANCEL", fkX, fkY + 10.0f * dpDensity * arcScale, hudLabelPaint)
    } else {
      val primaryIcon = RiftSpriteBaker.getPrimaryWeaponIconForShip(p.spec)
      val primaryIconHalf = fR * 0.56f
      val iconShiftY = -3.0f * dpDensity * arcScale
      buttonIconDstRect.set(
        fkX - primaryIconHalf,
        fkY - primaryIconHalf + iconShiftY,
        fkX + primaryIconHalf,
        fkY + primaryIconHalf + iconShiftY,
      )
      buttonIconPaint.alpha = if (disarmedInSafeZone) 115 else (fireAlpha * 0.96f).toInt().coerceIn(80, 245)
      canvas.drawBitmap(primaryIcon, null, buttonIconDstRect, buttonIconPaint)
      buttonIconPaint.alpha = 255

      val pillW = fR * 1.18f
      val pillH = 13.5f * dpDensity * arcScale
      val pillTop = fkY + fR * 0.36f
      arcRect.set(fkX - pillW * 0.5f, pillTop, fkX + pillW * 0.5f, pillTop + pillH)
      hudCircleFillPaint.color = Color.argb(if (disarmedInSafeZone) 165 else 232, 12, 8, 18)
      canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleFillPaint)
      hudCircleStrokePaint.strokeWidth = 1.1f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb(fireAlpha, 239, 68, 68)
      canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleStrokePaint)
      hudCircleStrokePaint.strokeWidth = 2.6f

      hudLabelPaint.textSize = 7.4f * dpDensity * arcScale
      hudLabelPaint.color = Color.argb(fireAlpha, 254, 202, 202)
      if (!p.canFire) {
        canvas.drawText("SAFE", fkX, pillTop + pillH * 0.74f, hudLabelPaint)
      } else {
        val costText = gunCost.toString()
        val costW = hudLabelPaint.measureText(costText)
        val prismR = 3.8f * dpDensity * arcScale
        val gap = 2.2f * dpDensity * arcScale
        val totalW = prismR * 2f + gap + costW
        val startX = fkX - totalW * 0.5f
        RiftSpriteBaker.drawFluxPrismIcon(canvas, startX + prismR, pillTop + pillH * 0.50f, prismR, alpha = fireAlpha)
        canvas.drawText(
          costText,
          startX + prismR * 2f + gap + costW * 0.5f,
          pillTop + pillH * 0.74f,
          hudLabelPaint,
        )
      }
    }

    if (unlocked) {
      canvas.drawCircle(fX, fY, fR, unlockDashPaint)
      drawUnlockCornerBadge(canvas, fX + fR * 0.707f, fY - fR * 0.707f)
    }

    // 25-Shot Multi-Shot Crate Counter Badge on Primary Fire Stick Ring
    if (p.multiShotCharges > 0) {
      val badgeW = 68f * dpDensity * arcScale
      val badgeH = 16f * dpDensity * arcScale
      val badgeTop = fY - fR - badgeH * 0.65f
      arcRect.set(fX - badgeW * 0.5f, badgeTop, fX + badgeW * 0.5f, badgeTop + badgeH)
      hudCircleFillPaint.color = Color.argb(230, 66, 32, 6)
      canvas.drawRoundRect(arcRect, 8f * dpDensity, 8f * dpDensity, hudCircleFillPaint)
      hudCircleStrokePaint.strokeWidth = 1.6f
      hudCircleStrokePaint.color = Color.parseColor("#FACC15")
      canvas.drawRoundRect(arcRect, 8f * dpDensity, 8f * dpDensity, hudCircleStrokePaint)
      hudCircleStrokePaint.strokeWidth = 2.6f
      hudLabelPaint.textSize = 8.2f * dpDensity * arcScale
      hudLabelPaint.color = Color.parseColor("#FEF08A")
      canvas.drawText(
        "MULTI [${p.multiShotCharges}]",
        fX,
        badgeTop + badgeH * 0.72f,
        hudLabelPaint,
      )
    }

    // 3. Contextual Secondary / Class Ability Circular Button — ONLY rendered for ships with a Secondary/Class Ability (HIDDEN on Suppressor & Twinfang)
    if (p.spec.hasBomb || RiftCalibrationState.forceAllButtonsVisible || unlocked) {
      val bX = effBombBtnX()
      val bY = effBombBtnY()
      val bR = effBombRadius()
      val hasAirborneSiege = hasActiveAirborneSiegeBomb(p)
      val isNativeMultiPassive = p.spec.bombType == "NATIVE_MULTI"
      val isCloakToggleReady = (p.spec.bombType == "CLOAK_EMP" && !p.isCloaked)
      val isCloakEmpPulseReady = (p.spec.bombType == "CLOAK_EMP" && p.isCloaked)
      val isTractorSecActive = (p.spec.bombType == "TRACTOR_BEAM" && p.tractorBeamActive)
      val isTractorSecReady = (p.spec.bombType == "TRACTOR_BEAM" && !p.tractorBeamActive)
      val isLanceSecActive = (p.spec.bombType == "LANCE_BEAM" && p.lanceBeamActive)
      val isLanceSecReady = (p.spec.bombType == "LANCE_BEAM" && !p.lanceBeamActive)
      val isPlasmaSecActive = (p.spec.bombType == "PLASMA_SHIELD" && p.plasmaShieldActive)
      val isPlasmaSecReady = (p.spec.bombType == "PLASMA_SHIELD" && !p.plasmaShieldActive)
      val bombCost =
        when {
          isNativeMultiPassive || hasAirborneSiege || isCloakEmpPulseReady || isTractorSecActive || isLanceSecActive || isPlasmaSecActive -> 0f
          !p.spec.hasBomb -> 300f
          isCloakToggleReady -> RiftCalibrationState.cloakDrainPerSec
          isTractorSecReady -> 112f
          isLanceSecReady -> 145f
          isPlasmaSecReady -> 115f
          else -> p.spec.bombCost
        }
      val hasEnoughFluxForSecondary =
        when {
          isNativeMultiPassive || hasAirborneSiege || isCloakEmpPulseReady || isTractorSecActive || isLanceSecActive || isPlasmaSecActive -> true
          isCloakToggleReady || isTractorSecReady || isLanceSecReady || isPlasmaSecReady -> p.flux > 180f
          else -> (p.flux - bombCost) >= 1f
        }
      val bombAvailable =
        isNativeMultiPassive || hasAirborneSiege || (p.canFire && p.bombTimer <= 0f && hasEnoughFluxForSecondary) || unlocked
      val bombAlpha = if (isNativeMultiPassive || hasAirborneSiege || bombAvailable) 255 else 115
      val strokeCol =
        when {
          engine.isBombCancelActive -> Color.parseColor("#EF4444")
          isNativeMultiPassive -> Color.parseColor("#FACC15")
          hasAirborneSiege -> Color.rgb(249, 115, 22)
          p.spec.bombType == "PHASE_DASH" || p.spec.bombType == "STASIS_BARRIER" -> Color.parseColor("#38BDF8")
          p.spec.bombType == "CLOAK_EMP" || p.spec.bombType == "LANCE_BEAM" -> Color.parseColor("#B388FF")
          p.spec.bombType == "INTERDICTOR_DOME" || p.spec.bombType == "HYPER_SURGE" -> Color.parseColor("#EC4899")
          p.spec.bombType == "PLASMA_SHIELD" -> Color.parseColor("#FB7185")
          p.spec.bombType == "SWARM_DRONES" || p.spec.bombType == "HOLO_PHANTOM" || p.spec.bombType == "REPEL_PULSE" ->
            Color.parseColor("#00F5D4")
          p.spec.bombType == "TRACTOR_BEAM" || p.spec.bombType == "FLUX_REGEN_AOE" -> Color.parseColor("#34D399")
          else -> Color.parseColor("#F59E0B")
        }
      val fillCol =
        when {
          engine.isBombCancelActive -> Color.rgb(127, 29, 29)
          isNativeMultiPassive -> Color.rgb(133, 77, 14)
          hasAirborneSiege -> Color.rgb(249, 115, 22)
          p.isCloaked && p.spec.bombType == "CLOAK_EMP" -> Color.rgb(109, 40, 217)
          p.spec.bombType == "PHASE_DASH" -> Color.rgb(12, 74, 110)
          p.spec.bombType == "CLOAK_EMP" -> Color.rgb(76, 29, 149)
          p.spec.bombType == "INTERDICTOR_DOME" -> Color.rgb(131, 24, 67)
          p.spec.bombType == "PLASMA_SHIELD" -> Color.rgb(136, 19, 55)
          p.spec.bombType == "FLUX_REGEN_AOE" -> Color.rgb(6, 78, 59)
          else -> Color.rgb(113, 63, 18)
        }
      val sR = Color.red(strokeCol)
      val sG = Color.green(strokeCol)
      val sB = Color.blue(strokeCol)

      // 1. Unified 3-Ring Tactile Cockpit Button Housing
      // Outer Ring 1: Dark-obsidian 3D bezel ring (bR * 1.06f) with 4 cardinal ticks
      hudCircleFillPaint.color = Color.argb(if (bombAvailable) 230 else 150, 7, 15, 30)
      canvas.drawCircle(bX, bY, bR * 1.06f, hudCircleFillPaint)
      hudCircleStrokePaint.strokeWidth = 2.4f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb(bombAlpha, sR, sG, sB)
      canvas.drawCircle(bX, bY, bR, hudCircleStrokePaint)
      hudCircleStrokePaint.strokeWidth = 1.4f * dpDensity * arcScale
      for (tick in 0 until 4) {
        val ta = tick * (PI.toFloat() * 0.5f)
        canvas.drawLine(
          bX + cos(ta) * (bR * 0.90f),
          bY + sin(ta) * (bR * 0.90f),
          bX + cos(ta) * (bR * 1.04f),
          bY + sin(ta) * (bR * 1.04f),
          hudCircleStrokePaint,
        )
      }

      // Inner Ring 2: Recessed tech ring (bR * 0.88f)
      hudCircleFillPaint.color =
        Color.argb(
          if (isNativeMultiPassive || ((engine.bombStickActive || hasAirborneSiege) && bombAvailable)) 215 else if (bombAvailable) 175 else 75,
          Color.red(fillCol),
          Color.green(fillCol),
          Color.blue(fillCol),
        )
      canvas.drawCircle(bX, bY, bR * 0.88f, hudCircleFillPaint)
      if (isNativeMultiPassive) {
        hudCircleFillPaint.color = Color.argb(54, 250, 204, 21)
        canvas.drawCircle(bX, bY, bR * 0.72f, hudCircleFillPaint)
      }
      hudCircleStrokePaint.strokeWidth = 1.1f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb((bombAlpha * 0.65f).toInt(), 255, 255, 255)
      canvas.drawCircle(bX, bY, bR * 0.84f, hudCircleStrokePaint)

      // Inner Ring 3: Top specular highlight arc
      arcRect.set(bX - bR * 0.78f, bY - bR * 0.78f, bX + bR * 0.78f, bY + bR * 0.78f)
      hudCircleStrokePaint.strokeWidth = 1.6f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb((bombAlpha * 0.50f).toInt(), 255, 255, 255)
      canvas.drawArc(arcRect, 205f, 130f, false, hudCircleStrokePaint)
      hudCircleStrokePaint.strokeWidth = 2.6f

      // Active Toggle Glow Rim & Radial Cooldown Sweep Arc
      val isToggleSecActive =
        isNativeMultiPassive || hasAirborneSiege || isCloakEmpPulseReady || isTractorSecActive || isLanceSecActive || isPlasmaSecActive
      if (isToggleSecActive) {
        hudCircleStrokePaint.strokeWidth = 3.2f * dpDensity * arcScale
        hudCircleStrokePaint.color = Color.argb(235, 250, 204, 21)
        canvas.drawCircle(bX, bY, bR * 1.03f, hudCircleStrokePaint)
        hudCircleStrokePaint.strokeWidth = 2.6f
      } else if (p.bombTimer > 0.05f) {
        val totalCd = p.spec.bombCooldown.coerceAtLeast(0.5f)
        val cdFrac = (p.bombTimer / totalCd).coerceIn(0f, 1f)
        arcRect.set(bX - bR * 0.96f, bY - bR * 0.96f, bX + bR * 0.96f, bY + bR * 0.96f)
        hudCircleStrokePaint.strokeWidth = 3.0f * dpDensity * arcScale
        hudCircleStrokePaint.color = Color.argb(220, 250, 204, 21)
        canvas.drawArc(arcRect, -90f, 360f * cdFrac, false, hudCircleStrokePaint)
        hudCircleStrokePaint.strokeWidth = 2.6f
      }

      val activeMineCount =
        if (p.spec.bombType == "MINE") {
          engine.bombs.count { it.ownerId == p.id && it.type == "MINE" }
        } else {
          0
        }
      val activeProxMissileCount =
        if (p.spec.bombType == "PROX_SEEKER") {
          engine.bombs.count { it.ownerId == p.id && it.type == "PROX_MISSILE" }
        } else {
          0
        }
      val isUmbraCloakEmp = p.shipId == 6 || p.spec.bombType == "CLOAK_EMP"
      val bSub =
        when {
          engine.isBombCancelActive -> "CANCEL"
          isNativeMultiPassive -> if (p.multiShotCharges > 0) "5X FAN" else "FAN"
          hasAirborneSiege -> "DET"
          p.bombTimer > 0.1f -> String.format(java.util.Locale.US, "%.1fs", p.bombTimer)
          isCloakToggleReady -> "CLOAK / EMP"
          isCloakEmpPulseReady -> "EMP • 0F/2s"
          isTractorSecActive || isLanceSecActive || isPlasmaSecActive -> "ON"
          isTractorSecReady -> "112/S"
          isLanceSecReady -> "145/S"
          isPlasmaSecReady -> "115/S"
          p.spec.bombType == "MINE" -> "${bombCost.toInt()} • $activeMineCount/6"
          p.spec.bombType == "PROX_SEEKER" -> "${bombCost.toInt()} • $activeProxMissileCount/2"
          else -> "${bombCost.toInt()}"
        }

      // Authored Graphical Secondary Weapon Icon centered inside circle (or bold X when cancelling)
      if (engine.isBombCancelActive) {
        hudLabelPaint.textSize = 12.0f * dpDensity * arcScale
        hudLabelPaint.color = Color.argb(bombAlpha, 255, 255, 255)
        canvas.drawText("X", bX, bY - 1.5f * dpDensity * arcScale, hudLabelPaint)
      } else {
        val secBmp = RiftSpriteBaker.getSecondaryAbilityIconBitmap(p.spec.bombType)
        val secIconHalf = bR * 0.64f
        val secShiftY = -3.0f * dpDensity * arcScale
        buttonIconDstRect.set(
          bX - secIconHalf,
          bY - secIconHalf + secShiftY,
          bX + secIconHalf,
          bY + secIconHalf + secShiftY,
        )
        buttonIconPaint.alpha = if (hasAirborneSiege || bombAvailable) 245 else 115
        canvas.drawBitmap(secBmp, null, buttonIconDstRect, buttonIconPaint)
        buttonIconPaint.alpha = 255
      }

      // Docked Bottom Pill Badge with Vector Flux Prism Icon inline next to bSub
      val pillW = if (isUmbraCloakEmp) bR * 2.12f else bR * 1.72f
      val pillH = 14.0f * dpDensity * arcScale
      val pillTop = bY + bR * 0.36f
      arcRect.set(bX - pillW * 0.5f, pillTop, bX + pillW * 0.5f, pillTop + pillH)
      hudCircleFillPaint.color = Color.argb(if (bombAvailable) 235 else 175, 4, 10, 22)
      canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleFillPaint)
      hudCircleStrokePaint.strokeWidth = 1.2f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb(bombAlpha, sR, sG, sB)
      canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleStrokePaint)
      hudCircleStrokePaint.strokeWidth = 2.6f

      hudLabelPaint.textSize = (if (isUmbraCloakEmp) 6.6f else 7.4f) * dpDensity * arcScale
      hudLabelPaint.color =
        when {
          isNativeMultiPassive -> Color.argb(255, 254, 240, 138)
          isToggleSecActive -> Color.argb(bombAlpha, 110, 231, 183)
          else -> Color.argb(bombAlpha, 253, 224, 71)
        }
      val showPrism =
        !engine.isBombCancelActive &&
          !isToggleSecActive &&
          !isNativeMultiPassive &&
          !isUmbraCloakEmp &&
          p.bombTimer <= 0.1f
      val textW = hudLabelPaint.measureText(bSub)
      if (showPrism) {
        val prismR = 4.0f * dpDensity * arcScale
        val gap = 2.2f * dpDensity * arcScale
        val totalContentW = prismR * 2f + gap + textW
        val startX = bX - totalContentW * 0.5f
        RiftSpriteBaker.drawFluxPrismIcon(canvas, startX + prismR, pillTop + pillH * 0.5f, prismR, alpha = bombAlpha)
        canvas.drawText(
          bSub,
          startX + prismR * 2f + gap + textW * 0.5f,
          pillTop + pillH * 0.74f,
          hudLabelPaint,
        )
      } else {
        canvas.drawText(bSub, bX, pillTop + pillH * 0.74f, hudLabelPaint)
      }
      if (isUmbraCloakEmp && !engine.isBombCancelActive) {
        hudLabelPaint.textSize = 5.8f * dpDensity * arcScale
        hudLabelPaint.color = Color.argb(if (p.isCloaked) 235 else 175, 216, 180, 254)
        canvas.drawText("0F DRAIN + 2.0s REGEN LOCK", bX, bY - bR * 1.16f, hudLabelPaint)
      }

      if (unlocked) {
        canvas.drawCircle(bX, bY, bR, unlockDashPaint)
        drawUnlockCornerBadge(canvas, bX + bR * 0.707f, bY - bR * 0.707f)
      }
    }

    // 4. Fixed-Position Muscle-Memory Upper-Arc Utility Buttons (227° SPECIAL CRATE & 265° REPEL)
    for (slot in activeUtilitySlots) {
      drawSatelliteButton(
        canvas = canvas,
        cx = slot.cx,
        cy = slot.cy,
        r = slot.r,
        title = slot.title,
        sub = slot.sub,
        strokeColor = slot.strokeColor,
        fillColor = slot.fillColor,
        enabled = slot.enabled || unlocked,
        unlocked = unlocked,
        arcScale = arcScale,
        iconBuffType = slot.iconBuffType,
      )
    }

    // 5. Dedicated Tactical OVERCHARGE Circular Button (148° Right-Joystick Arc: Ready / 15s Active / 45s Cooldown)
    if (overchargeBtnR > 1f) {
      drawOverchargeButton(
        canvas = canvas,
        p = p,
        cx = overchargeBtnX,
        cy = overchargeBtnY,
        r = overchargeBtnR,
        arcScale = arcScale,
        unlocked = unlocked,
      )
    }
    if (flipBtnR > 1f) {
      drawFlipButton(
        canvas = canvas,
        p = p,
        cx = flipBtnX,
        cy = flipBtnY,
        r = flipBtnR,
        arcScale = arcScale,
        unlocked = unlocked,
      )
    }
  }

  private fun drawOverchargeButton(
    canvas: Canvas,
    p: ShipEntity,
    cx: Float,
    cy: Float,
    r: Float,
    arcScale: Float,
    unlocked: Boolean,
  ) {
    val isActive = p.overchargeActiveTimerSec > 0f
    val isCooldown = !isActive && p.overchargeCooldownSec > 0f
    val isReady = !isActive && !isCooldown && p.respawnTimer <= 0f && !p.isInStasisBrig
    val alphaVal =
      when {
        isActive -> 255
        isReady -> 248
        else -> 125
      }

    // Outer dark-glass bezel housing
    hudCircleFillPaint.color =
      when {
        isActive -> Color.argb(235, 42, 24, 5)
        isReady -> Color.argb(228, 6, 22, 34)
        else -> Color.argb(150, 9, 15, 28)
      }
    canvas.drawCircle(cx, cy, r * 1.06f, hudCircleFillPaint)

    hudCircleFillPaint.color =
      when {
        isActive -> Color.argb(190, 120, 72, 10)
        isReady -> Color.argb(165, 8, 68, 76)
        else -> Color.argb(85, 18, 28, 46)
      }
    canvas.drawCircle(cx, cy, r * 0.92f, hudCircleFillPaint)

    // Base border ring
    hudCircleStrokePaint.strokeWidth = 2.4f * dpDensity * arcScale
    hudCircleStrokePaint.color =
      when {
        isActive -> Color.argb(130, 245, 158, 11)
        isReady -> Color.argb(255, 0, 245, 212)
        else -> Color.argb(120, 71, 85, 105)
      }
    canvas.drawCircle(cx, cy, r, hudCircleStrokePaint)

    // State-specific progress/ready ring (zero allocations via pre-allocated RectF & Paint)
    overchargeCountdownRect.set(cx - r, cy - r, cx + r, cy + r)
    if (isActive) {
      val frac = (p.overchargeActiveTimerSec / RiftGameEngine.OVERCHARGE_DURATION_SEC).coerceIn(0f, 1f)
      shipFluxRingArcPaint.strokeWidth = 3.2f * dpDensity * arcScale
      shipFluxRingArcPaint.color = Color.argb(255, 250, 204, 21)
      canvas.drawArc(overchargeCountdownRect, -90f, 360f * frac, false, shipFluxRingArcPaint)
      hudCircleStrokePaint.strokeWidth = 1.2f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb(210, 0, 245, 212)
      canvas.drawCircle(cx, cy, r * 0.84f, hudCircleStrokePaint)
    } else if (isReady) {
      hudCircleStrokePaint.strokeWidth = 1.5f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb(235, 250, 204, 21)
      canvas.drawCircle(cx, cy, r * 0.84f, hudCircleStrokePaint)
    } else if (isCooldown) {
      val progress = (1f - (p.overchargeCooldownSec / RiftGameEngine.OVERCHARGE_COOLDOWN_SEC).coerceIn(0f, 1f)).coerceIn(0f, 1f)
      shipFluxRingArcPaint.strokeWidth = 2.4f * dpDensity * arcScale
      shipFluxRingArcPaint.color = Color.argb(175, 56, 189, 248)
      canvas.drawArc(overchargeCountdownRect, -90f, 360f * progress, false, shipFluxRingArcPaint)
    }
    hudCircleStrokePaint.strokeWidth = 2.6f

    // Center telemetry text
    val centerText =
      when {
        isActive -> "${kotlin.math.ceil(p.overchargeActiveTimerSec).toInt()}s"
        isCooldown -> {
          val rem = kotlin.math.ceil(p.overchargeCooldownSec).toInt().coerceAtLeast(1)
          if (rem >= 60) {
            val mins = rem / 60
            val secs = rem % 60
            if (secs < 10) "$mins:0$secs" else "$mins:$secs"
          } else {
            "${rem}s"
          }
        }
        else -> "+15%"
      }
    hudLabelPaint.textSize = (if (isActive) 10.6f else 9.2f) * dpDensity * arcScale
    hudLabelPaint.color =
      when {
        isActive -> Color.argb(255, 254, 240, 138)
        isReady -> Color.argb(255, 250, 204, 21)
        else -> Color.argb(185, 148, 163, 184)
      }
    canvas.drawText(centerText, cx, cy + 1.0f * dpDensity * arcScale, hudLabelPaint)

    // Bottom OVERCHARGE label pill
    val pillW = r * 2.02f
    val pillH = 13.5f * dpDensity * arcScale
    val pillTop = cy + r * 0.36f
    arcRect.set(cx - pillW * 0.5f, pillTop, cx + pillW * 0.5f, pillTop + pillH)
    hudCircleFillPaint.color = Color.argb(if (isActive || isReady) 235 else 175, 4, 10, 22)
    canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleFillPaint)
    hudCircleStrokePaint.strokeWidth = 1.1f * dpDensity * arcScale
    hudCircleStrokePaint.color =
      when {
        isActive -> Color.argb(255, 250, 204, 21)
        isReady -> Color.argb(255, 0, 245, 212)
        else -> Color.argb(120, 71, 85, 105)
      }
    canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleStrokePaint)
    hudCircleStrokePaint.strokeWidth = 2.6f

    hudLabelPaint.textSize = 6.6f * dpDensity * arcScale
    hudLabelPaint.color =
      when {
        isActive -> Color.argb(255, 254, 240, 138)
        isReady -> Color.argb(alphaVal, 0, 245, 212)
        else -> Color.argb(150, 148, 163, 184)
      }
    canvas.drawText("OVERCHARGE", cx, pillTop + pillH * 0.74f, hudLabelPaint)

    if (unlocked) {
      canvas.drawCircle(cx, cy, r, unlockDashPaint)
      drawUnlockCornerBadge(canvas, cx + r * 0.707f, cy - r * 0.707f)
    }
  }

  private fun drawFlipButton(
    canvas: Canvas,
    p: ShipEntity,
    cx: Float,
    cy: Float,
    r: Float,
    arcScale: Float,
    unlocked: Boolean,
  ) {
    val isActive = p.barrelRollTimer > 0f || p.flipActiveTimerSec > 0f
    val isCooldown = !isActive && p.immelmanCooldownSec > 0f
    val isReady =
      !isActive &&
        !isCooldown &&
        p.respawnTimer <= 0f &&
        !p.isInStasisBrig &&
        !engine.isInsideSafeZone(p.x, p.y)
    val alphaVal =
      when {
        isActive -> 255
        isReady -> 248
        else -> 125
      }

    // Outer dark-glass bezel housing
    hudCircleFillPaint.color =
      when {
        isActive -> Color.argb(235, 8, 36, 56)
        isReady -> Color.argb(228, 6, 20, 36)
        else -> Color.argb(150, 9, 15, 28)
      }
    canvas.drawCircle(cx, cy, r * 1.06f, hudCircleFillPaint)

    hudCircleFillPaint.color =
      when {
        isActive -> Color.argb(195, 14, 116, 144)
        isReady -> Color.argb(165, 12, 54, 86)
        else -> Color.argb(85, 18, 28, 46)
      }
    canvas.drawCircle(cx, cy, r * 0.92f, hudCircleFillPaint)

    // Base border ring
    hudCircleStrokePaint.strokeWidth = 2.4f * dpDensity * arcScale
    hudCircleStrokePaint.color =
      when {
        isActive -> Color.argb(255, 0, 245, 212)
        isReady -> Color.argb(255, 56, 189, 248)
        else -> Color.argb(120, 71, 85, 105)
      }
    canvas.drawCircle(cx, cy, r, hudCircleStrokePaint)

    // State-specific progress/active arc (zero allocations via pre-allocated RectF & Paint)
    overchargeCountdownRect.set(cx - r, cy - r, cx + r, cy + r)
    if (isActive) {
      val frac =
        if (p.barrelRollTimer > 0f) {
          (p.barrelRollTimer / p.barrelRollDuration.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
        } else {
          (p.flipActiveTimerSec / RiftGameEngine.FLIP_DURATION_SEC).coerceIn(0f, 1f)
        }
      shipFluxRingArcPaint.strokeWidth = 3.2f * dpDensity * arcScale
      shipFluxRingArcPaint.color = Color.argb(255, 0, 245, 212)
      canvas.drawArc(overchargeCountdownRect, -90f, 360f * frac, false, shipFluxRingArcPaint)
      hudCircleStrokePaint.strokeWidth = 1.2f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb(220, 125, 211, 252)
      canvas.drawCircle(cx, cy, r * 0.84f, hudCircleStrokePaint)
    } else if (isReady) {
      hudCircleStrokePaint.strokeWidth = 1.4f * dpDensity * arcScale
      hudCircleStrokePaint.color = Color.argb(225, 0, 245, 212)
      canvas.drawCircle(cx, cy, r * 0.84f, hudCircleStrokePaint)
    } else if (isCooldown) {
      val progress = (1f - (p.immelmanCooldownSec / RiftGameEngine.IMMELMAN_FLIP_COOLDOWN_SEC).coerceIn(0f, 1f)).coerceIn(0f, 1f)
      shipFluxRingArcPaint.strokeWidth = 2.4f * dpDensity * arcScale
      shipFluxRingArcPaint.color = Color.argb(180, 56, 189, 248)
      canvas.drawArc(overchargeCountdownRect, -90f, 360f * progress, false, shipFluxRingArcPaint)
    }
    hudCircleStrokePaint.strokeWidth = 2.6f

    // Center telemetry text (zero allocations)
    if (isActive) {
      hudLabelPaint.textSize = 10.2f * dpDensity * arcScale
      hudLabelPaint.color = Color.argb(255, 224, 242, 254)
      canvas.drawText("180°", cx, cy + 1.0f * dpDensity * arcScale, hudLabelPaint)
    } else if (isCooldown) {
      hudLabelPaint.textSize = 9.4f * dpDensity * arcScale
      hudLabelPaint.color = Color.argb(185, 148, 163, 184)
      val cdLabel = if (p.immelmanCooldownSec > 0.65f) "1.0s" else "0.5s"
      canvas.drawText(cdLabel, cx, cy + 1.0f * dpDensity * arcScale, hudLabelPaint)
    } else {
      hudLabelPaint.textSize = 9.8f * dpDensity * arcScale
      hudLabelPaint.color =
        if (isReady) Color.argb(255, 125, 211, 252) else Color.argb(155, 148, 163, 184)
      canvas.drawText("180°", cx, cy + 1.2f * dpDensity * arcScale, hudLabelPaint)
    }

    // Bottom FLIP label pill
    val pillW = r * 1.72f
    val pillH = 13.5f * dpDensity * arcScale
    val pillTop = cy + r * 0.36f
    arcRect.set(cx - pillW * 0.5f, pillTop, cx + pillW * 0.5f, pillTop + pillH)
    hudCircleFillPaint.color = Color.argb(if (isActive || isReady) 235 else 175, 4, 10, 22)
    canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleFillPaint)
    hudCircleStrokePaint.strokeWidth = 1.1f * dpDensity * arcScale
    hudCircleStrokePaint.color =
      when {
        isActive -> Color.argb(255, 0, 245, 212)
        isReady -> Color.argb(255, 56, 189, 248)
        else -> Color.argb(120, 71, 85, 105)
      }
    canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleStrokePaint)
    hudCircleStrokePaint.strokeWidth = 2.6f

    hudLabelPaint.textSize = 7.0f * dpDensity * arcScale
    hudLabelPaint.color =
      when {
        isActive -> Color.argb(255, 224, 242, 254)
        isReady -> Color.argb(alphaVal, 56, 189, 248)
        else -> Color.argb(150, 148, 163, 184)
      }
    canvas.drawText("FLIP", cx, pillTop + pillH * 0.74f, hudLabelPaint)

    if (unlocked) {
      canvas.drawCircle(cx, cy, r, unlockDashPaint)
      drawUnlockCornerBadge(canvas, cx + r * 0.707f, cy - r * 0.707f)
    }
  }

  private fun drawUnlockCornerBadge(canvas: Canvas, x: Float, y: Float) {
    val badgeR = 6.2f * dpDensity
    hudCircleFillPaint.color = Color.argb(235, 30, 27, 8)
    canvas.drawCircle(x, y, badgeR, hudCircleFillPaint)
    hudCircleStrokePaint.strokeWidth = 1.4f
    hudCircleStrokePaint.color = Color.parseColor("#FACC15")
    canvas.drawCircle(x, y, badgeR, hudCircleStrokePaint)
    hudCircleStrokePaint.strokeWidth = 2.6f
    hudLabelPaint.textSize = 7.2f * dpDensity
    hudLabelPaint.color = Color.parseColor("#FACC15")
    canvas.drawText("+", x, y + 2.5f * dpDensity, hudLabelPaint)
  }

  private fun drawSatelliteButton(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    title: String,
    sub: String,
    strokeColor: Int,
    fillColor: Int,
    enabled: Boolean,
    unlocked: Boolean = false,
    arcScale: Float = 1.0f,
    iconBuffType: Int = -1,
  ) {
    val alphaVal = if (enabled) 255 else 115
    val sR = Color.red(strokeColor)
    val sG = Color.green(strokeColor)
    val sB = Color.blue(strokeColor)

    // 1. Outer 3D Beveled Dark-Glass Housing + Metallic Rim
    hudCircleFillPaint.color = Color.argb(if (enabled) 225 else 145, 7, 15, 30)
    canvas.drawCircle(cx, cy, r * 1.06f, hudCircleFillPaint)
    hudCircleFillPaint.color =
      Color.argb(
        if (enabled) 165 else 70,
        Color.red(fillColor),
        Color.green(fillColor),
        Color.blue(fillColor),
      )
    canvas.drawCircle(cx, cy, r * 0.94f, hudCircleFillPaint)

    hudCircleStrokePaint.strokeWidth = 2.6f * dpDensity * arcScale
    hudCircleStrokePaint.color = Color.argb(alphaVal, sR, sG, sB)
    canvas.drawCircle(cx, cy, r, hudCircleStrokePaint)

    // Subtle inner beveled highlight ring
    hudCircleStrokePaint.strokeWidth = 1.1f * dpDensity * arcScale
    hudCircleStrokePaint.color = Color.argb((alphaVal * 0.55f).toInt(), 255, 255, 255)
    canvas.drawCircle(cx, cy, r * 0.86f, hudCircleStrokePaint)
    hudCircleStrokePaint.strokeWidth = 2.6f

    // 2. Authored Graphical Crate / Ability Icon centered inside the button
    if (iconBuffType >= 0) {
      val bmp = RiftSpriteBaker.getBuffIconBitmap(iconBuffType)
      val iconHalf = r * 0.66f
      buttonIconDstRect.set(
        cx - iconHalf,
        cy - iconHalf - 2.5f * dpDensity * arcScale,
        cx + iconHalf,
        cy + iconHalf - 2.5f * dpDensity * arcScale,
      )
      buttonIconPaint.alpha = if (enabled) 245 else 115
      canvas.drawBitmap(bmp, null, buttonIconDstRect, buttonIconPaint)
      buttonIconPaint.alpha = 255
    }

    // 3. Compact Beveled Bottom Readout Pill (Charge Count + Flux Cost)
    val pillW = r * 1.88f
    val pillH = 14.5f * dpDensity * arcScale
    val pillTop = cy + r * 0.36f
    arcRect.set(cx - pillW * 0.5f, pillTop, cx + pillW * 0.5f, pillTop + pillH)
    hudCircleFillPaint.color = Color.argb(if (enabled) 235 else 175, 4, 10, 22)
    canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleFillPaint)
    hudCircleStrokePaint.strokeWidth = 1.2f * dpDensity * arcScale
    hudCircleStrokePaint.color = Color.argb(alphaVal, sR, sG, sB)
    canvas.drawRoundRect(arcRect, 6f * dpDensity, 6f * dpDensity, hudCircleStrokePaint)
    hudCircleStrokePaint.strokeWidth = 2.6f

    hudLabelPaint.textSize = 7.4f * dpDensity * arcScale
    hudLabelPaint.color = Color.argb(alphaVal, 255, 255, 255)
    val numericFluxCost = sub.all { it.isDigit() } && sub.isNotEmpty()
    if (numericFluxCost) {
      val leftStr = "$title • "
      val leftW = hudLabelPaint.measureText(leftStr)
      val numW = hudLabelPaint.measureText(sub)
      val prismR = 3.8f * dpDensity * arcScale
      val gap = 2.0f * dpDensity * arcScale
      val totalW = leftW + prismR * 2f + gap + numW
      val startX = cx - totalW * 0.5f
      canvas.drawText(leftStr, startX + leftW * 0.5f, pillTop + pillH * 0.73f, hudLabelPaint)
      RiftSpriteBaker.drawFluxPrismIcon(canvas, startX + leftW + prismR, pillTop + pillH * 0.50f, prismR, alpha = alphaVal)
      canvas.drawText(sub, startX + leftW + prismR * 2f + gap + numW * 0.5f, pillTop + pillH * 0.73f, hudLabelPaint)
    } else {
      canvas.drawText("$title • $sub", cx, pillTop + pillH * 0.73f, hudLabelPaint)
    }

    if (unlocked) {
      canvas.drawCircle(cx, cy, r, unlockDashPaint)
      drawUnlockCornerBadge(canvas, cx + r * 0.707f, cy - r * 0.707f)
    }
  }

  internal fun getCameraFocusX(): Float = camX

  internal fun getCameraFocusY(): Float = camY

  /**
   * Zero-allocation pilot/ready-up/spectator camera resolver.
   * Ensures between-round Skirmish Ready-Up locks directly onto the staged local ship (never stale death coords),
   * guards non-finite or out-of-bounds death/spectator targets back inside the arena envelope so the deep-space
   * starfield, nebula, and arena containment/landmarks never frame an empty black void.
   */
  internal fun updatePilotCameraTarget(dt: Float) {
    val p = engine.localPlayer
    val centerX = engine.arenaCenterX
    val centerY = engine.arenaCenterY
    val maxFocusR = engine.arenaRadius + 160f

    fun isInsideArenaEnvelope(x: Float, y: Float): Boolean =
      x.isFinite() && y.isFinite() && hypot(x - centerX, y - centerY) <= maxFocusR

    val inSkirmishReadyHold = engine.isSkirmishRulesActive() && engine.skirmishReadyCountdownSec > 0f
    val detainedSpectating =
      engine.isStasisBreachRulesActive() &&
        p.isInStasisBrig &&
        engine.isActivelySpectatingTeammates()

    if (!engine.hasJoinedMatch || engine.isEphemeralPracticeRift || engine.isInLobbyStaging || inSkirmishReadyHold) {
      if (RiftCalibrationState.activeLiveSpectateShipId.isNotEmpty()) {
        RiftCalibrationState.clearLiveSpectate()
      }
    }

    // Resolve click-to-spectate target (works while alive with 1s..15s countdown OR while dead/detained)
    var manualSpectateTarget: ShipEntity? = null
    val liveSpecId = RiftCalibrationState.activeLiveSpectateShipId
    if (liveSpecId.isNotEmpty()) {
      val candidate =
        engine.ships.firstOrNull {
          it.id == liveSpecId &&
            !it.isLocalPlayer &&
            engine.areAllied(p, it) &&
            it.respawnTimer <= 0f &&
            !it.isInStasisBrig
        }
      if (candidate == null) {
        // Spectated teammate died, entered Stasis, or left roster -> break immediately
        RiftCalibrationState.clearLiveSpectate()
      } else if (p.respawnTimer <= 0f && !detainedSpectating) {
        val nextRem = (RiftCalibrationState.aliveSpectateRemainingSec - dt.coerceAtLeast(0f)).coerceAtLeast(0f)
        RiftCalibrationState.aliveSpectateRemainingSec = nextRem
        if (nextRem <= 0f) {
          RiftCalibrationState.clearLiveSpectate()
        } else {
          manualSpectateTarget = candidate
        }
      } else {
        manualSpectateTarget = candidate
      }
    }

    if (manualSpectateTarget != null && isInsideArenaEnvelope(manualSpectateTarget.x, manualSpectateTarget.y)) {
      val followLerp = (dt * 12f).coerceIn(0.08f, 1f)
      if (!camX.isFinite() || !camY.isFinite() || hypot(manualSpectateTarget.x - camX, manualSpectateTarget.y - camY) > 1800f) {
        camX = manualSpectateTarget.x
        camY = manualSpectateTarget.y
      } else {
        camX += (manualSpectateTarget.x - camX) * followLerp
        camY += (manualSpectateTarget.y - camY) * followLerp
      }
    } else if (inSkirmishReadyHold || (p.respawnTimer <= 0f && !detainedSpectating)) {
      if (isInsideArenaEnvelope(p.x, p.y)) {
        camX = p.x
        camY = p.y
      } else {
        camX = centerX
        camY = centerY
      }
    } else {
      val specTarget =
        if (engine.isActivelySpectatingTeammates()) {
          engine.getLivingSpectatableTeammates().firstOrNull { it.id == engine.spectatingTargetShipId }
            ?: engine.getLivingSpectatableTeammates().firstOrNull()
        } else {
          null
        }
      if (specTarget != null && isInsideArenaEnvelope(specTarget.x, specTarget.y)) {
        val followLerp = (dt * 12f).coerceIn(0.08f, 1f)
        if (!camX.isFinite() || !camY.isFinite() || hypot(specTarget.x - camX, specTarget.y - camY) > 1800f) {
          camX = specTarget.x
          camY = specTarget.y
        } else {
          camX += (specTarget.x - camX) * followLerp
          camY += (specTarget.y - camY) * followLerp
        }
      } else if (isInsideArenaEnvelope(p.deathX, p.deathY)) {
        camX = p.deathX
        camY = p.deathY
      } else if (isInsideArenaEnvelope(p.x, p.y)) {
        camX = p.x
        camY = p.y
      } else {
        camX = centerX
        camY = centerY
      }
    }

    // Final safety clamp: never let camera leave finite arena bounds into empty void
    if (!camX.isFinite() || !camY.isFinite()) {
      camX = centerX
      camY = centerY
    } else {
      val dx = camX - centerX
      val dy = camY - centerY
      val dist = hypot(dx, dy)
      val hardClampR = engine.arenaRadius + 240f
      if (dist > hardClampR && dist > 0.001f) {
        val inv = hardClampR / dist
        camX = centerX + dx * inv
        camY = centerY + dy * inv
      }
    }
  }

  private fun drawStationaryRespawnBanner(canvas: Canvas, vw: Float, vh: Float, timer: Float) {
    // When spectating living teammates or staged in between-round Ready-Up, keep the center viewport unobstructed
    if (
      engine.isActivelySpectatingTeammates() ||
        RiftCalibrationState.activeLiveSpectateShipId.isNotEmpty() ||
        (engine.isSkirmishRulesActive() && engine.skirmishReadyCountdownSec > 0f)
    ) {
      return
    }

    val boxW = min(vw * 0.64f, 360f * dpDensity)
    val boxH = 82f * dpDensity
    val left = (vw - boxW) * 0.5f
    val top = (vh - boxH) * 0.38f
    arcRect.set(left, top, left + boxW, top + boxH)
    canvas.drawRoundRect(arcRect, 14f * dpDensity, 14f * dpDensity, respawnOverlayFill)
    canvas.drawRoundRect(arcRect, 14f * dpDensity, 14f * dpDensity, respawnOverlayStroke)

    hudLabelPaint.textSize = 15f * dpDensity
    hudLabelPaint.color = Color.parseColor("#EF4444")
    canvas.drawText("HULL BREACH // FLUX DEPLETED", vw * 0.5f, top + 30f * dpDensity, hudLabelPaint)

    hudLabelPaint.textSize = 13f * dpDensity
    hudLabelPaint.color = Color.parseColor("#F59E0B")
    val secStr = String.format(java.util.Locale.US, "%.1f", max(0f, timer))
    val reconCopy =
      if (engine.hasActiveSafeZone()) "RECONSTRUCTING AT SANCTUARY IN ${secStr}s..."
      else "RECONSTRUCTING IN SECTOR IN ${secStr}s..."
    canvas.drawText(
      reconCopy,
      vw * 0.5f,
      top + 58f * dpDensity,
      hudLabelPaint,
    )
  }

  @SuppressLint("ClickableViewAccessibility")
  override fun onTouchEvent(event: MotionEvent): Boolean {
    if (isModalOverlayOpen && !RiftCalibrationState.isUiUnlockedForDragging) return false
    if (height > width) return true
    val action = event.actionMasked
    if (action == MotionEvent.ACTION_DOWN) {
      RiftCalibrationState.gamepadConnected = false
      requestFocus()
    }
    val actionIndex = event.actionIndex
    val pointerId = event.getPointerId(actionIndex)
    val x = event.getX(actionIndex)
    val y = event.getY(actionIndex)
    val p = engine.localPlayer
    rebuildActiveUtilitySlots(p)

    val fX = effFireBtnX()
    val fY = effFireBtnY()
    val fR = effFireRadius()
    val bX = effBombBtnX()
    val bY = effBombBtnY()
    val bR = effBombRadius()
    val lX = effLeftBaseX()
    val lY = effLeftBaseY()
    val lR = effLeftRadius()

    // In UI Unlock Mode: allow independent dragging of Left Stick, Right Fire Stick, Bomb, Repel, and Special Buff Slot
    if (RiftCalibrationState.isUiUnlockedForDragging) {
      when (action) {
        MotionEvent.ACTION_DOWN,
        MotionEvent.ACTION_POINTER_DOWN -> {
          if (uiDragPointerId != MotionEvent.INVALID_POINTER_ID) return true
          for (slot in activeUtilitySlots) {
            if (hypot(x - slot.cx, y - slot.cy) <= slot.r * 1.28f) {
              uiDragPointerId = pointerId
              uiDraggedControl = slot.type
              uiDragLastX = x
              uiDragLastY = y
              return true
            }
          }
          if (hypot(x - bX, y - bY) <= bR * 1.28f) {
            uiDragPointerId = pointerId
            uiDraggedControl = "BOMB"
            uiDragLastX = x
            uiDragLastY = y
            return true
          }
          if (hypot(x - fX, y - fY) <= fR * 1.28f) {
            uiDragPointerId = pointerId
            uiDraggedControl = "FIRE"
            uiDragLastX = x
            uiDragLastY = y
            return true
          }
          if (hypot(x - lX, y - lY) <= lR * 1.28f) {
            uiDragPointerId = pointerId
            uiDraggedControl = "LEFT_STICK"
            uiDragLastX = x
            uiDragLastY = y
            return true
          }
          return false
        }

        MotionEvent.ACTION_MOVE -> {
          if (uiDragPointerId == MotionEvent.INVALID_POINTER_ID) return false
          for (i in 0 until event.pointerCount) {
            if (event.getPointerId(i) == uiDragPointerId) {
              val px = event.getX(i)
              val py = event.getY(i)
              val dx = px - uiDragLastX
              val dy = py - uiDragLastY
              uiDragLastX = px
              uiDragLastY = py
              val delta = androidx.compose.ui.geometry.Offset(dx, dy)
              when (uiDraggedControl) {
                "SPECIAL", "BURST" -> RiftCalibrationState.burstBtnOffset += delta
                "REPEL" -> RiftCalibrationState.repelBtnOffset += delta
                "BOMB" -> RiftCalibrationState.bombBtnOffset += delta
                "FIRE" -> RiftCalibrationState.fireStickOffset += delta
                "LEFT_STICK" -> RiftCalibrationState.leftStickOffset += delta
              }
              return true
            }
          }
          return false
        }

        MotionEvent.ACTION_UP,
        MotionEvent.ACTION_POINTER_UP,
        MotionEvent.ACTION_CANCEL -> {
          if (pointerId == uiDragPointerId || action == MotionEvent.ACTION_CANCEL) {
            uiDragPointerId = MotionEvent.INVALID_POINTER_ID
            uiDraggedControl = null
            RiftCalibrationState.savePersistedLayout(context)
            return true
          }
          return false
        }
      }
      return false
    }

    if (engine.isMatchCountdownLocked()) {
      leftPointerId = MotionEvent.INVALID_POINTER_ID
      firePointerId = MotionEvent.INVALID_POINTER_ID
      bombPointerId = MotionEvent.INVALID_POINTER_ID
      specialPointerId = MotionEvent.INVALID_POINTER_ID
      engine.leftStickActive = false
      engine.leftStickMag = 0f
      engine.fireStickActive = false
      engine.bombStickActive = false
      engine.specialStickActive = false
      engine.gamepadAfterburnerHeld = false
      return true
    }

    when (action) {
      MotionEvent.ACTION_DOWN,
      MotionEvent.ACTION_POINTER_DOWN -> {
        // 1. Check Active Upper-Arc Utility Buttons (SPECIAL BUFF SLOT with universal drag-to-aim & REPEL)
        for (slot in activeUtilitySlots) {
          if (hypot(x - slot.cx, y - slot.cy) <= slot.r * 1.16f) {
            if (slot.type == "SPECIAL") {
              val normSpec =
                when {
                  p.lanceBeamActive -> "LANCE_BEAM"
                  p.tractorBeamActive -> "TRACTOR_BEAM"
                  else -> RiftCodex.normalizeSpecialBuffId(p.specialWeaponType)
                }
              val isBeamSpecial = normSpec == "LANCE_BEAM" || normSpec == "TRACTOR_BEAM"
              val isInstantSpecial =
                !p.canFire ||
                  p.plasmaShieldActive ||
                  (!isBeamSpecial && p.specialWeaponCharges <= 0) ||
                  (isBeamSpecial && !p.lanceBeamActive && !p.tractorBeamActive && p.specialWeaponCharges <= 0) ||
                  normSpec in setOf("NOVA_RING", "PLASMA_SHIELD")
              if (isInstantSpecial) {
                engine.activateUtility("SPECIAL")
                return true
              }
              specialPointerId = pointerId
              specialAnchorX = slot.cx
              specialAnchorY = slot.cy
              specialAnchorR = slot.r
              specialHasExitedDeadzone = false
              engine.isSpecialCancelActive = false
              engine.specialStickActive = true
              engine.specialStickAngle = if (isBeamSpecial && p.beamAimActive) p.beamAimAngle else p.angle
              engine.specialStickDragFrac = 0f
              return true
            }
            engine.activateUtility(slot.type)
            return true
          }
        }

        // 1b. Check Dedicated Tactical OVERCHARGE Circular Button (ignores input while active or cooling down)
        if (overchargeBtnR > 1f && hypot(x - overchargeBtnX, y - overchargeBtnY) <= max(overchargeBtnR * 1.18f, 24f * dpDensity)) {
          if (p.overchargeCooldownSec <= 0f && p.overchargeActiveTimerSec <= 0f) {
            if (engine.activateOvercharge(p)) {
              performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
              invalidate()
            }
          }
          return true
        }

        // 1c. Check Dedicated 180-Degree Immelman FLIP Maneuver Circular Button (1.2s cooldown)
        if (flipBtnR > 1f && hypot(x - flipBtnX, y - flipBtnY) <= max(flipBtnR * 1.18f, 24f * dpDensity)) {
          if (p.immelmanCooldownSec <= 0f && p.barrelRollTimer <= 0f) {
            if (engine.triggerImmelmanFlip(p)) {
              performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
              invalidate()
            }
          }
          return true
        }

        // 2. Check Secondary / Class Ability Concentric Slot (universal drag-to-aim including Lance & Tractor)
        if (
          p.respawnTimer <= 0f &&
            hasActiveAirborneSiegeBomb(p) &&
            hypot(x - bX, y - bY) <= bR * 1.28f
        ) {
          bombPointerId = MotionEvent.INVALID_POINTER_ID
          bombHasExitedDeadzone = false
          engine.isBombCancelActive = false
          engine.bombStickActive = false
          engine.bombStickMag = 0f
          engine.bombStickDragFrac = 0f
          engine.fireSecondaryBomb(p, p.angle, 0f)
          performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
          invalidate()
          return true
        }
        if ((p.spec.hasBomb || RiftCalibrationState.forceAllButtonsVisible) &&
          hypot(x - bX, y - bY) <= bR * 1.18f
        ) {
          val isBeamBomb = p.spec.bombType == "LANCE_BEAM" || p.spec.bombType == "TRACTOR_BEAM"
          val isInstantSelfAbility =
            !p.canFire ||
              p.spec.bombType == "CLOAK_EMP" ||
              p.spec.bombType == "PLASMA_SHIELD" ||
              p.spec.bombType == "REPEL_PULSE" ||
              p.spec.bombType == "NOVA_RING" ||
              p.spec.bombType == "BURST"
          if (isInstantSelfAbility) {
            engine.fireSecondaryBomb(p, p.angle, 0f)
            return true
          }
          bombPointerId = pointerId
          bombCurX = x
          bombCurY = y
          bombHasExitedDeadzone = false
          engine.isBombCancelActive = false
          engine.bombStickActive = true
          engine.bombStickAngle = if (isBeamBomb && p.beamAimActive) p.beamAimAngle else p.angle
          engine.bombStickMag = 0.2f
          engine.bombStickDragFrac = 0f
          return true
        }

        // 3. Check Primary [FIRE] 360-Degree Aiming Stick (supports Swap Left/Right Controls)
        val swappedControls = RiftCalibrationState.swapLeftRightControls
        val inFireCornerZone =
          if (swappedControls) {
            x < width * 0.28f && y > height * 0.56f
          } else {
            x > width * 0.72f && y > height * 0.56f
          }
        if (
          hypot(x - fX, y - fY) <= fR * 1.32f ||
            (inFireCornerZone && firePointerId == MotionEvent.INVALID_POINTER_ID)
        ) {
          firePointerId = pointerId
          fireHasExitedDeadzone = false
          engine.isCancelActive = false
          val dx = x - fX
          val dy = y - fY
          val dist = hypot(dx, dy)
          val clamped = min(dist, fR * 0.68f)
          if (dist >= cancelDeadzonePx) {
            fireHasExitedDeadzone = true
            val aimA = atan2(dy, dx)
            fireCurX = fX + cos(aimA) * clamped
            fireCurY = fY + sin(aimA) * clamped
            engine.fireStickHasAimVector = true
            engine.fireStickAimAngle = aimA
            p.independentAimActive = true
            p.weaponAngle = aimA
          } else {
            fireCurX = fX
            fireCurY = fY
            engine.fireStickHasAimVector = false
            p.independentAimActive = false
            p.weaponAngle = engine.findQuickTapAutoAimAngle(p)
          }
          engine.fireStickActive = true
          engine.firePrimaryGun(p)
          return true
        }

        // 4. Movement Stick (Floating vs Fixed anchor + Deadzone & Sensitivity + Swap Left/Right Controls)
        val inMoveHalfZone = if (swappedControls) x > width * 0.55f else x < width * 0.45f
        if ((inMoveHalfZone || hypot(x - lX, y - lY) <= lR * 1.4f) && leftPointerId == MotionEvent.INVALID_POINTER_ID) {
          leftPointerId = pointerId
          val isFloating = RiftCalibrationState.touchFloatingJoystick
          leftOriginX = if (isFloating) x else lX
          leftOriginY = if (isFloating) y else lY
          val dx0 = x - leftOriginX
          val dy0 = y - leftOriginY
          val dist0 = hypot(dx0, dy0)
          val deadzone0 = RiftCalibrationState.touchJoystickDeadzone.coerceIn(0.02f, 0.28f)
          val sens0 = RiftCalibrationState.touchJoystickSensitivity.coerceIn(0.50f, 1.80f)
          if (!isFloating && dist0 > lR * deadzone0) {
            val clamped0 = min(dist0, lR)
            val ang0 = atan2(dy0, dx0)
            leftCurX = leftOriginX + cos(ang0) * clamped0
            leftCurY = leftOriginY + sin(ang0) * clamped0
            val rawNorm = (dist0 / lR).coerceIn(0f, 1f)
            val adjMag = (((rawNorm - deadzone0) / (1f - deadzone0).coerceAtLeast(0.1f)) * sens0).coerceIn(0f, 1f)
            engine.leftStickActive = true
            engine.leftStickAngle = ang0
            engine.leftStickMag = adjMag
          } else {
            leftCurX = leftOriginX
            leftCurY = leftOriginY
            engine.leftStickActive = true
            engine.leftStickMag = 0f
          }
          engine.autoBraking = false
          return true
        }

        // Build #200: Right-half combat cluster miss-tap ergonomics counter (zero heap allocation)
        val inCombatClusterHalf = if (swappedControls) x < width * 0.48f else x > width * 0.52f
        if (
          !isHubOverwatchMode &&
            !isModalOverlayOpen &&
            !RiftCalibrationState.isUiUnlockedForDragging &&
            inCombatClusterHalf
        ) {
          combatMissTapCount++
        }
      }

      MotionEvent.ACTION_MOVE -> {
        for (i in 0 until event.pointerCount) {
          val pid = event.getPointerId(i)
          val px = event.getX(i)
          val py = event.getY(i)

          if (pid == leftPointerId) {
            val dx = px - leftOriginX
            val dy = py - leftOriginY
            val dist = hypot(dx, dy)
            val clampedDist = min(dist, lR)
            val angle = atan2(dy, dx)
            leftCurX = leftOriginX + cos(angle) * clampedDist
            leftCurY = leftOriginY + sin(angle) * clampedDist
            val deadzone = RiftCalibrationState.touchJoystickDeadzone.coerceIn(0.02f, 0.28f)
            val sens = RiftCalibrationState.touchJoystickSensitivity.coerceIn(0.50f, 1.80f)
            val rawNorm = (dist / lR).coerceIn(0f, 1f)
            val adjMag =
              if (rawNorm <= deadzone) {
                0f
              } else {
                (((rawNorm - deadzone) / (1f - deadzone).coerceAtLeast(0.1f)) * sens).coerceIn(0f, 1f)
              }
            engine.leftStickActive = true
            engine.leftStickAngle = angle
            engine.leftStickMag = adjMag
          } else if (pid == firePointerId) {
            val dx = px - fX
            val dy = py - fY
            val dist = hypot(dx, dy)
            val clamped = min(dist, fR * 0.68f)
            if (dist >= cancelDeadzonePx) {
              fireHasExitedDeadzone = true
              engine.isCancelActive = false
              val aimA = atan2(dy, dx)
              fireCurX = fX + cos(aimA) * clamped
              fireCurY = fY + sin(aimA) * clamped
              engine.fireStickHasAimVector = true
              engine.fireStickAimAngle = aimA
              p.independentAimActive = true
              p.weaponAngle = aimA
            } else {
              fireCurX = fX
              fireCurY = fY
              if (fireHasExitedDeadzone) {
                if (!engine.isCancelActive) {
                  engine.isCancelActive = true
                  performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                }
              } else {
                engine.fireStickHasAimVector = false
                p.independentAimActive = false
                p.weaponAngle = engine.findQuickTapAutoAimAngle(p)
              }
            }
          } else if (pid == bombPointerId) {
            bombCurX = px
            bombCurY = py
            val dx = px - bX
            val dy = py - bY
            val dist = hypot(dx, dy)
            val isBeamBomb = p.spec.bombType == "LANCE_BEAM" || p.spec.bombType == "TRACTOR_BEAM"
            if (isBeamBomb) {
              val beamDeadzone = bR * 0.22f
              if (dist > beamDeadzone) {
                bombHasExitedDeadzone = true
                engine.isBombCancelActive = false
                val aimAng = atan2(dy, dx)
                engine.bombStickAngle = aimAng
                engine.bombStickDragFrac = ((dist - beamDeadzone) / (bR * 0.9f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                p.beamAimAngle = aimAng
                p.beamAimActive = true
                p.weaponAngle = aimAng
                p.independentAimActive = true
                val beamNeedsActivation =
                  (p.spec.bombType == "LANCE_BEAM" && !p.lanceBeamActive) ||
                    (p.spec.bombType == "TRACTOR_BEAM" && !p.tractorBeamActive)
                if (beamNeedsActivation && p.canFire) {
                  engine.fireSecondaryBomb(p, aimAng, engine.bombStickDragFrac)
                }
              } else {
                engine.bombStickDragFrac = 0f
              }
            } else if (dist >= cancelDeadzonePx) {
              bombHasExitedDeadzone = true
              engine.isBombCancelActive = false
              engine.bombStickAngle = atan2(dy, dx)
              engine.bombStickDragFrac = ((dist - cancelDeadzonePx) / (bR * 0.9f).coerceAtLeast(1f)).coerceIn(0f, 1f)
              p.weaponAngle = engine.bombStickAngle
            } else if (bombHasExitedDeadzone) {
              engine.bombStickDragFrac = 0f
              if (!engine.isBombCancelActive) {
                engine.isBombCancelActive = true
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
              }
            } else {
              engine.bombStickDragFrac = 0f
            }
            engine.bombStickMag = (dist / bR).coerceIn(0.15f, 1f)
          } else if (pid == specialPointerId) {
            val dx = px - specialAnchorX
            val dy = py - specialAnchorY
            val dist = hypot(dx, dy)
            val normSpec =
              when {
                p.lanceBeamActive -> "LANCE_BEAM"
                p.tractorBeamActive -> "TRACTOR_BEAM"
                else -> RiftCodex.normalizeSpecialBuffId(p.specialWeaponType)
              }
            val isBeamSpecial = normSpec == "LANCE_BEAM" || normSpec == "TRACTOR_BEAM"
            if (isBeamSpecial) {
              val beamDeadzone = specialAnchorR * 0.22f
              if (dist > beamDeadzone) {
                specialHasExitedDeadzone = true
                engine.isSpecialCancelActive = false
                val aimAng = atan2(dy, dx)
                engine.specialStickAngle = aimAng
                engine.specialStickDragFrac =
                  ((dist - beamDeadzone) / (specialAnchorR * 0.9f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                p.beamAimAngle = aimAng
                p.beamAimActive = true
                p.weaponAngle = aimAng
                p.independentAimActive = true
                val beamNeedsActivation =
                  (normSpec == "LANCE_BEAM" && !p.lanceBeamActive) ||
                    (normSpec == "TRACTOR_BEAM" && !p.tractorBeamActive)
                if (beamNeedsActivation && p.canFire && p.specialWeaponCharges > 0) {
                  engine.activateUtility("SPECIAL", aimAng, engine.specialStickDragFrac)
                }
              } else {
                engine.specialStickDragFrac = 0f
              }
            } else if (dist >= cancelDeadzonePx) {
              specialHasExitedDeadzone = true
              engine.isSpecialCancelActive = false
              engine.specialStickAngle = atan2(dy, dx)
              engine.specialStickDragFrac =
                ((dist - cancelDeadzonePx) / (specialAnchorR * 0.9f).coerceAtLeast(1f)).coerceIn(0f, 1f)
              p.weaponAngle = engine.specialStickAngle
            } else if (specialHasExitedDeadzone) {
              engine.specialStickDragFrac = 0f
              if (!engine.isSpecialCancelActive) {
                engine.isSpecialCancelActive = true
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
              }
            } else {
              engine.specialStickDragFrac = 0f
            }
          }
        }
      }

      MotionEvent.ACTION_UP,
      MotionEvent.ACTION_POINTER_UP,
      MotionEvent.ACTION_CANCEL -> {
        if (pointerId == leftPointerId || action == MotionEvent.ACTION_CANCEL) {
          leftPointerId = MotionEvent.INVALID_POINTER_ID
          leftCurX = lX
          leftCurY = lY
          engine.leftStickActive = false
          engine.leftStickMag = 0f
          // Pure SubSpace zero-friction glide: releasing the stick does NOT slow down the ship!
        }
        if (pointerId == firePointerId || action == MotionEvent.ACTION_CANCEL) {
          firePointerId = MotionEvent.INVALID_POINTER_ID
          fireCurX = fX
          fireCurY = fY
          fireHasExitedDeadzone = false
          engine.isCancelActive = false
          engine.fireStickActive = false
          engine.fireStickHasAimVector = false
          p.independentAimActive = false
        }
        if (pointerId == bombPointerId || action == MotionEvent.ACTION_CANCEL) {
          val isBeamBomb = p.spec.bombType == "LANCE_BEAM" || p.spec.bombType == "TRACTOR_BEAM"
          if (action == MotionEvent.ACTION_CANCEL || engine.isBombCancelActive) {
            secondaryCancelCount++
          } else {
            if (bombHasExitedDeadzone) secondaryDragAimCount++ else secondaryQuickTapCount++
            if (isBeamBomb) {
              // Crisp tap toggles Lance/Tractor ON or OFF; dragging already fired & steered the beam live
              if (!bombHasExitedDeadzone) {
                val tapAim = if (engine.fireStickHasAimVector) engine.fireStickAimAngle else p.angle
                engine.fireSecondaryBomb(p, tapAim, 0f)
              }
            } else {
              val releasedAngle =
                when {
                  bombHasExitedDeadzone -> engine.bombStickAngle
                  engine.fireStickHasAimVector -> engine.fireStickAimAngle
                  else -> p.angle
                }
              val releasedDrag = if (bombHasExitedDeadzone) engine.bombStickDragFrac else 0f
              engine.fireSecondaryBomb(p, releasedAngle, releasedDrag)
            }
          }
          bombPointerId = MotionEvent.INVALID_POINTER_ID
          bombHasExitedDeadzone = false
          engine.isBombCancelActive = false
          engine.bombStickActive = false
          engine.bombStickMag = 0f
          engine.bombStickDragFrac = 0f
        }
        if (pointerId == specialPointerId || action == MotionEvent.ACTION_CANCEL) {
          val normSpec =
            when {
              p.lanceBeamActive -> "LANCE_BEAM"
              p.tractorBeamActive -> "TRACTOR_BEAM"
              else -> RiftCodex.normalizeSpecialBuffId(p.specialWeaponType)
            }
          val isBeamSpecial = normSpec == "LANCE_BEAM" || normSpec == "TRACTOR_BEAM"
          if (action == MotionEvent.ACTION_CANCEL || engine.isSpecialCancelActive) {
            secondaryCancelCount++
          } else {
            if (specialHasExitedDeadzone) secondaryDragAimCount++ else secondaryQuickTapCount++
            if (isBeamSpecial) {
              if (!specialHasExitedDeadzone) {
                val tapAim = if (engine.fireStickHasAimVector) engine.fireStickAimAngle else p.angle
                engine.activateUtility("SPECIAL", tapAim, 0f)
              }
            } else {
              val releasedAngle = if (specialHasExitedDeadzone) engine.specialStickAngle else null
              val releasedDrag = if (specialHasExitedDeadzone) engine.specialStickDragFrac else 0f
              engine.activateUtility("SPECIAL", releasedAngle, releasedDrag)
            }
          }
          specialPointerId = MotionEvent.INVALID_POINTER_ID
          specialHasExitedDeadzone = false
          engine.isSpecialCancelActive = false
          engine.specialStickActive = false
          engine.specialStickDragFrac = 0f
        }
      }
    }
    return true
  }

  fun drainCombatAndPerfSnapshot(
    engine: RiftGameEngine,
    context: Context,
  ): com.example.data.RsiControlAndPerfSnapshot {
    val missTaps = combatMissTapCount
    val dragAims = secondaryDragAimCount
    val quickTaps = secondaryQuickTapCount
    val cancels = secondaryCancelCount
    val sampleCnt = fpsSampleCount
    val avgFps = if (sampleCnt > 0) fpsSampleSum.toFloat() / sampleCnt.toFloat() else 0f
    val minFps = if (sampleCnt > 0 && minFpsObserved != Int.MAX_VALUE) minFpsObserved else 0
    val lowFpsPct = if (sampleCnt > 0) (lowFpsSampleCount.toFloat() * 100f) / sampleCnt.toFloat() else 0f

    combatMissTapCount = 0
    secondaryDragAimCount = 0
    secondaryQuickTapCount = 0
    secondaryCancelCount = 0
    fpsSampleSum = 0
    fpsSampleCount = 0
    minFpsObserved = Int.MAX_VALUE
    lowFpsSampleCount = 0

    val (snapBacks, hostMigrations, stallEvents) = engine.drainNetcodeTelemetryDeltas()
    val mmHide = if (RiftCalibrationState.minimapHidden) 1 else 0
    val mmScale = String.format(java.util.Locale.US, "%.2f", RiftCalibrationState.bottomConsoleScale)
    val arcScale = String.format(java.util.Locale.US, "%.2f", RiftCalibrationState.combatArcScale)
    val lStick = String.format(java.util.Locale.US, "%.2f", RiftCalibrationState.leftStickScale)
    val tSens = String.format(java.util.Locale.US, "%.2f", RiftCalibrationState.touchJoystickSensitivity)
    val pSens = String.format(java.util.Locale.US, "%.2f", RiftCalibrationState.gamepadStickSensitivity)
    val zoom = String.format(java.util.Locale.US, "%.2f", RiftCalibrationState.cameraZoomScale)
    val pad = if (RiftCalibrationState.gamepadConnected) 1 else 0
    val lowGfx = if (RiftSpriteBaker.lowGraphicsMode) 1 else 0
    val hudSummary =
      "mmHide=$mmHide,mmScale=$mmScale,arcScale=$arcScale,lStick=$lStick,tSens=$tSens,pSens=$pSens,zoom=$zoom,pad=$pad,lowGfx=$lowGfx"
    val smallestWidthDp = context.resources.configuration.smallestScreenWidthDp
    val screenBucket = if (smallestWidthDp >= 600) "tablet" else "phone"
    val maxPracticeStep =
      if (engine.practiceTutorialActive || engine.practiceTutorialStepIndex > 0) {
        engine.practiceTutorialStepIndex + 1
      } else {
        0
      }

    return com.example.data.RsiControlAndPerfSnapshot(
      combatMissTaps = missTaps,
      secondaryDragAims = dragAims,
      secondaryQuickTaps = quickTaps,
      secondaryCancels = cancels,
      avgFps = avgFps,
      minFps = minFps,
      lowFpsPct = lowFpsPct,
      netSnapBacks = snapBacks,
      netHostMigrations = hostMigrations,
      netStallEvents = stallEvents,
      maxPracticeStep = maxPracticeStep,
      hudOverridesSummary = hudSummary.take(160),
      deviceModel = (android.os.Build.MODEL ?: "UNKNOWN").take(28),
      androidSdk = android.os.Build.VERSION.SDK_INT,
      screenBucket = screenBucket,
    )
  }

  private fun drawAbilityAimGhost(
    canvas: Canvas,
    p: ShipEntity,
    abilityType: String,
    aimAngle: Float,
    dragFrac: Float,
    telegraphScale: Float,
    bounces: Int,
  ) {
    when (abilityType) {
      "INTERDICTOR_DOME" -> {
        val r = RiftCalibrationState.interdictorBubbleRadius
        val (gx, gy) = engine.computeKeepCasterInsidePoint(p, aimAngle, dragFrac, r)
        aimGhostFillPaint.color = Color.argb(30, 236, 72, 153)
        canvas.drawCircle(gx, gy, r, aimGhostFillPaint)
        aimGhostStrokePaint.color = Color.argb(215, 244, 114, 182)
        aimGhostStrokePaint.strokeWidth = 3.0f
        canvas.drawCircle(gx, gy, r, aimGhostStrokePaint)
        aimGhostStrokePaint.color = Color.argb(150, 0, 245, 212)
        aimGhostStrokePaint.strokeWidth = 2.0f
        canvas.drawLine(p.x, p.y, gx, gy, aimGhostStrokePaint)
      }
      "FLUX_REGEN_AOE" -> {
        val r = 240f
        val (gx, gy) = engine.computeKeepCasterInsidePoint(p, aimAngle, dragFrac, r)
        aimGhostFillPaint.color = Color.argb(30, 52, 211, 153)
        canvas.drawCircle(gx, gy, r, aimGhostFillPaint)
        aimGhostStrokePaint.color = Color.argb(220, 52, 211, 153)
        aimGhostStrokePaint.strokeWidth = 3.0f
        canvas.drawCircle(gx, gy, r, aimGhostStrokePaint)
        aimGhostStrokePaint.color = Color.argb(155, 0, 245, 212)
        aimGhostStrokePaint.strokeWidth = 2.0f
        canvas.drawLine(p.x, p.y, gx, gy, aimGhostStrokePaint)
      }
      "STASIS_BARRIER" -> {
        val dist = 85f + 60f * dragFrac.coerceIn(0f, 1f)
        val cx = p.x + cos(aimAngle) * dist
        val cy = p.y + sin(aimAngle) * dist
        val span = RiftCalibrationState.stasisBarrierLength
        val horizPerp = kotlin.math.abs(sin(aimAngle)) >= kotlin.math.abs(cos(aimAngle))
        val w = if (horizPerp) span else 48f
        val h = if (horizPerp) 48f else span
        arcRect.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
        aimGhostFillPaint.color = Color.argb(42, 0, 245, 212)
        canvas.drawRect(arcRect, aimGhostFillPaint)
        aimGhostStrokePaint.color = Color.argb(225, 56, 189, 248)
        aimGhostStrokePaint.strokeWidth = 2.8f
        canvas.drawRect(arcRect, aimGhostStrokePaint)
      }
      "MINE" -> {
        val (mx, my) =
          if (dragFrac > 0.05f) {
            val dist = 44f + 136f * dragFrac.coerceIn(0f, 1f)
            (p.x + cos(aimAngle) * dist) to (p.y + sin(aimAngle) * dist)
          } else {
            (p.x - cos(p.angle) * 44f) to (p.y - sin(p.angle) * 44f)
          }
        aimGhostStrokePaint.color = Color.argb(180, 245, 158, 11)
        aimGhostStrokePaint.strokeWidth = 2.2f
        canvas.drawLine(p.x, p.y, mx, my, aimGhostStrokePaint)
        aimGhostFillPaint.color = Color.argb(48, 245, 158, 11)
        canvas.drawCircle(mx, my, 24f, aimGhostFillPaint)
        aimGhostStrokePaint.color = Color.argb(230, 250, 204, 21)
        canvas.drawCircle(mx, my, 24f, aimGhostStrokePaint)
      }
      "PHASE_DASH", "HYPER_SURGE" -> {
        val len = if (abilityType == "PHASE_DASH") 135f else 260f
        val ex = p.x + cos(aimAngle) * len
        val ey = p.y + sin(aimAngle) * len
        val col = if (abilityType == "PHASE_DASH") Color.parseColor("#00F5D4") else Color.parseColor("#F43F5E")
        aimGhostStrokePaint.color = col
        aimGhostStrokePaint.strokeWidth = 3.0f
        canvas.drawLine(p.x, p.y, ex, ey, aimGhostStrokePaint)
        aimGhostFillPaint.color = Color.argb(46, Color.red(col), Color.green(col), Color.blue(col))
        canvas.drawCircle(ex, ey, 28f, aimGhostFillPaint)
        canvas.drawCircle(ex, ey, 28f, aimGhostStrokePaint)
      }
      "LANCE_BEAM" -> {
        val len = 500f * telegraphScale
        val ex = p.x + cos(aimAngle) * len
        val ey = p.y + sin(aimAngle) * len
        aimGhostStrokePaint.color = Color.argb(120, 179, 136, 255)
        aimGhostStrokePaint.strokeWidth = 10.0f
        canvas.drawLine(p.x, p.y, ex, ey, aimGhostStrokePaint)
        aimGhostStrokePaint.color = Color.argb(235, 224, 242, 254)
        aimGhostStrokePaint.strokeWidth = 2.8f
        canvas.drawLine(p.x, p.y, ex, ey, aimGhostStrokePaint)
        aimGhostFillPaint.color = Color.argb(46, 179, 136, 255)
        canvas.drawCircle(ex, ey, 16f, aimGhostFillPaint)
        canvas.drawCircle(ex, ey, 16f, aimGhostStrokePaint)
      }
      "TRACTOR_BEAM" -> {
        val len = 380f * telegraphScale
        val halfCone = 0.34f
        val leftX = p.x + cos(aimAngle - halfCone) * len
        val leftY = p.y + sin(aimAngle - halfCone) * len
        val rightX = p.x + cos(aimAngle + halfCone) * len
        val rightY = p.y + sin(aimAngle + halfCone) * len
        aimGhostStrokePaint.color = Color.argb(215, 52, 211, 153)
        aimGhostStrokePaint.strokeWidth = 2.6f
        canvas.drawLine(p.x, p.y, leftX, leftY, aimGhostStrokePaint)
        canvas.drawLine(p.x, p.y, rightX, rightY, aimGhostStrokePaint)
        arcRect.set(p.x - len, p.y - len, p.x + len, p.y + len)
        val degStart = Math.toDegrees((aimAngle - halfCone).toDouble()).toFloat()
        val degSweep = Math.toDegrees((halfCone * 2f).toDouble()).toFloat()
        canvas.drawArc(arcRect, degStart, degSweep, false, aimGhostStrokePaint)
      }
      "SHATTER_CONE", "SHOTGUN" -> {
        val len = 340f * telegraphScale
        aimGhostStrokePaint.color = Color.argb(215, 250, 204, 21)
        aimGhostStrokePaint.strokeWidth = 2.2f
        for (i in -2..2) {
          val a = aimAngle + i * 0.13f
          canvas.drawLine(p.x, p.y, p.x + cos(a) * len, p.y + sin(a) * len, aimGhostStrokePaint)
        }
      }
      "SWARM_DRONES" -> {
        val len = 320f * telegraphScale
        aimGhostStrokePaint.color = Color.argb(215, 0, 245, 212)
        aimGhostStrokePaint.strokeWidth = 2.2f
        aimGhostFillPaint.color = Color.argb(56, 0, 245, 212)
        for (i in -2..2) {
          val a = aimAngle + i * 0.16f
          val tx = p.x + cos(a) * len
          val ty = p.y + sin(a) * len
          canvas.drawLine(p.x, p.y, tx, ty, aimGhostStrokePaint)
          canvas.drawCircle(tx, ty, 8f, aimGhostFillPaint)
        }
      }
      "CHAKRAM" -> {
        val pts =
          engine.computeBounceTrajectory(
            p,
            aimAngle,
            maxBounces = 3,
            segmentMaxLen = 620f * telegraphScale,
          )
        drawRaycastTrajectory(canvas, pts, Color.parseColor("#00F5D4"))
      }
      "HOLO_PHANTOM" -> {
        val len = 220f * telegraphScale
        val ex = p.x + cos(aimAngle) * len
        val ey = p.y + sin(aimAngle) * len
        aimGhostStrokePaint.color = Color.argb(220, 0, 245, 212)
        aimGhostStrokePaint.strokeWidth = 2.6f
        canvas.drawLine(p.x, p.y, ex, ey, aimGhostStrokePaint)
        aimGhostFillPaint.color = Color.argb(46, 0, 245, 212)
        canvas.drawCircle(ex, ey, 24f, aimGhostFillPaint)
        canvas.drawCircle(ex, ey, 24f, aimGhostStrokePaint)
      }
      else -> {
        if (dragFrac > 0.04f || engine.bombStickMag > 0.12f) {
          val pts =
            engine.computeBounceTrajectory(
              p,
              aimAngle,
              maxBounces = bounces,
              segmentMaxLen = 600f * telegraphScale,
            )
          drawRaycastTrajectory(canvas, pts, Color.parseColor("#F59E0B"))
        }
      }
    }
  }

  private fun getCenteredAxis(event: MotionEvent, axis: Int): Float {
    val range = event.device?.getMotionRange(axis, event.source)
    val value = event.getAxisValue(axis)
    if (range != null) {
      val flat = range.flat
      if (abs(value) <= flat) return 0f
    }
    return value
  }

  private fun isGamepadSource(source: Int): Boolean {
    return (source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
      (source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
      (source and InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD
  }

  private fun handleBoundControllerInput(bindCode: Int, isPressed: Boolean) {
    if (engine.isMatchCountdownLocked()) {
      gamepadPrimaryFireHeld = false
      engine.fireStickActive = false
      engine.gamepadAfterburnerHeld = false
      return
    }
    val p = engine.localPlayer
    val normCode = RiftCalibrationState.normalizeBindingCode(bindCode)

    // Keep weaponAngle aligned to Right Stick (if active) or Left Stick heading (p.angle)
    val aimAngle = if (engine.fireStickHasAimVector) engine.fireStickAimAngle else p.angle

    if (normCode == RiftCalibrationState.bindPrimaryFire) {
      gamepadPrimaryFireHeld = isPressed
      if (isPressed) {
        engine.fireStickActive = true
        engine.isCancelActive = false
        p.weaponAngle = aimAngle
        engine.firePrimaryGun(p)
      } else {
        if (
          firePointerId == MotionEvent.INVALID_POINTER_ID &&
            !(gamepadRightStickActive && RiftCalibrationState.gamepadRightStickAutoFire)
        ) {
          engine.fireStickActive = false
        }
      }
    }

    if (normCode == RiftCalibrationState.bindSecondaryAbility && isPressed) {
      p.weaponAngle = aimAngle
      engine.fireSecondaryBomb(p, aimAngle)
    }

    if (normCode == RiftCalibrationState.bindSpecialBuff && isPressed) {
      p.weaponAngle = aimAngle
      engine.activateUtility("SPECIAL")
    }

    if (normCode == RiftCalibrationState.bindFlipManeuver && isPressed) {
      engine.triggerImmelmanFlip(p)
    }

    if (normCode == RiftCalibrationState.bindOvercharge && isPressed) {
      engine.activateOvercharge(p)
    }

    if (normCode == RiftCalibrationState.bindRepel && isPressed) {
      engine.activateUtility("REPEL")
    }

    if (normCode == RiftCalibrationState.bindBrake) {
      if (isPressed) {
        engine.engageManualBrake()
      }
    }

    if (normCode == RiftCalibrationState.bindAfterburner) {
      engine.gamepadAfterburnerHeld = isPressed
      if (isPressed) {
        engine.autoBraking = false
      }
    }

    if (normCode == RiftCalibrationState.bindMultiToggle && isPressed) {
      if (p.spec.supportsNativeMultifire || p.spec.bombType == "NATIVE_MULTI") {
        p.multifireOn = true
        engine.sfx.playMutedClick()
        engine.buffVersion++
      }
    }
  }

  private var suppressNextCapturedKeyCode: Int = 0

  override fun onGenericMotionEvent(event: MotionEvent): Boolean {
    val isJoystickOrPad =
      (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
        isGamepadSource(event.source)
    if (!isJoystickOrPad || event.action != MotionEvent.ACTION_MOVE) {
      return super.onGenericMotionEvent(event)
    }

    RiftCalibrationState.gamepadConnected = true

    // Tap-to-Arm live controller binding capture for analog triggers and D-Pad hat axes
    if (RiftCalibrationState.capturingActionSlot != null) {
      val rtCapture =
        max(
          event.getAxisValue(MotionEvent.AXIS_RTRIGGER),
          max(
            event.getAxisValue(MotionEvent.AXIS_GAS),
            event.getAxisValue(MotionEvent.AXIS_THROTTLE),
          ),
        )
      val ltCapture = max(event.getAxisValue(MotionEvent.AXIS_LTRIGGER), event.getAxisValue(MotionEvent.AXIS_BRAKE))
      val hatYCapture = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
      val hatXCapture = event.getAxisValue(MotionEvent.AXIS_HAT_X)

      var capturedCode = 0
      when {
        rtCapture > 0.65f -> {
          capturedCode = RiftCalibrationState.BIND_R2
          gamepadRightTriggerHeld = true
        }
        ltCapture > 0.65f -> {
          capturedCode = RiftCalibrationState.BIND_L2
          gamepadLeftTriggerHeld = true
        }
        hatYCapture < -0.6f -> {
          capturedCode = KeyEvent.KEYCODE_DPAD_UP
          lastDpadUpPressed = true
        }
        hatYCapture > 0.6f -> {
          capturedCode = KeyEvent.KEYCODE_DPAD_DOWN
          lastDpadDownPressed = true
        }
        hatXCapture < -0.6f -> {
          capturedCode = KeyEvent.KEYCODE_DPAD_LEFT
          lastDpadLeftPressed = true
        }
        hatXCapture > 0.6f -> {
          capturedCode = KeyEvent.KEYCODE_DPAD_RIGHT
          lastDpadRightPressed = true
        }
      }
      if (capturedCode != 0 && RiftCalibrationState.commitCapturedControllerBinding(capturedCode, context)) {
        engine.sfx.playPrize()
        return true
      }
      return true
    }

    if ((event.source and InputDevice.SOURCE_JOYSTICK) != InputDevice.SOURCE_JOYSTICK) {
      return super.onGenericMotionEvent(event)
    }

    if (engine.isMatchCountdownLocked()) {
      gamepadLeftStickActive = false
      gamepadRightStickActive = false
      gamepadPrimaryFireHeld = false
      engine.leftStickActive = false
      engine.leftStickMag = 0f
      engine.fireStickActive = false
      engine.gamepadAfterburnerHeld = false
      return true
    }
    val p = engine.localPlayer
    val stickSens = RiftCalibrationState.gamepadStickSensitivity.coerceIn(0.60f, 1.80f)

    // 1. Left Stick (AXIS_X, AXIS_Y) -> 360° Flight Thrust, >80% Afterburner & Zero-Friction Drift on Release
    val lx = getCenteredAxis(event, MotionEvent.AXIS_X)
    val ly = getCenteredAxis(event, MotionEvent.AXIS_Y)
    val lMagRaw = hypot(lx, ly)
    val dzL = RiftCalibrationState.gamepadDeadzoneLeft
    if (lMagRaw >= dzL) {
      gamepadLeftStickActive = true
      val remappedMag = ((lMagRaw - dzL) / (1f - dzL).coerceAtLeast(0.1f)).coerceIn(0f, 1f)
      val normMag = (remappedMag * stickSens).coerceIn(0f, 1f)
      val ang = atan2(ly, lx)
      engine.leftStickActive = true
      engine.leftStickAngle = ang
      engine.leftStickMag = normMag
      engine.autoBraking = false
      p.angle = ang
      leftOriginX = effLeftBaseX()
      leftOriginY = effLeftBaseY()
      leftCurX = effLeftBaseX() + cos(ang) * normMag * effLeftRadius()
      leftCurY = effLeftBaseY() + sin(ang) * normMag * effLeftRadius()
    } else if (gamepadLeftStickActive && leftPointerId == MotionEvent.INVALID_POINTER_ID) {
      gamepadLeftStickActive = false
      engine.leftStickActive = false
      engine.leftStickMag = 0f
      leftCurX = effLeftBaseX()
      leftCurY = effLeftBaseY()
      // Zero-friction Newtonian drift: NEVER set engine.autoBraking = true on Left Stick release!
    }

    // 2. Right Stick (AXIS_Z, AXIS_RZ) -> 360° Independent Aiming WITHOUT Auto-Shoot by default
    val rx = getCenteredAxis(event, MotionEvent.AXIS_Z)
    val ry = getCenteredAxis(event, MotionEvent.AXIS_RZ)
    val rMagRaw = hypot(rx, ry)
    val dzR = RiftCalibrationState.gamepadDeadzoneRight
    if (rMagRaw >= dzR) {
      gamepadRightStickActive = true
      val remappedMag = ((rMagRaw - dzR) / (1f - dzR).coerceAtLeast(0.1f)).coerceIn(0f, 1f)
      val normMag = (remappedMag * stickSens).coerceIn(0f, 1f)
      val aimA = atan2(ry, rx)
      engine.fireStickHasAimVector = true
      engine.fireStickAimAngle = aimA
      p.independentAimActive = true
      p.weaponAngle = aimA
      if (!gamepadLeftStickActive) {
        p.angle = aimA
      }
      if (RiftCalibrationState.gamepadRightStickAutoFire) {
        engine.fireStickActive = true
        engine.isCancelActive = false
      } else if (!gamepadPrimaryFireHeld && firePointerId == MotionEvent.INVALID_POINTER_ID) {
        engine.fireStickActive = false
      }
      fireCurX = effFireBtnX() + cos(aimA) * normMag * effFireRadius() * 0.68f
      fireCurY = effFireBtnY() + sin(aimA) * normMag * effFireRadius() * 0.68f
    } else if (firePointerId == MotionEvent.INVALID_POINTER_ID) {
      if (gamepadRightStickActive) {
        gamepadRightStickActive = false
        fireCurX = effFireBtnX()
        fireCurY = effFireBtnY()
      }
      if (!gamepadPrimaryFireHeld) {
        engine.fireStickActive = false
      }
      engine.fireStickHasAimVector = false
      p.independentAimActive = false
      p.weaponAngle = p.angle
    }

    // 3. Right Trigger (AXIS_RTRIGGER / AXIS_GAS / AXIS_THROTTLE) -> BIND_R2 (hysteresis: press > 0.55f, release < 0.25f)
    val rt =
      max(
        event.getAxisValue(MotionEvent.AXIS_RTRIGGER),
        max(
          event.getAxisValue(MotionEvent.AXIS_GAS),
          event.getAxisValue(MotionEvent.AXIS_THROTTLE),
        ),
      )
    if (rt > 0.55f) {
      if (!gamepadRightTriggerHeld) {
        gamepadRightTriggerHeld = true
        handleBoundControllerInput(RiftCalibrationState.BIND_R2, isPressed = true)
      } else if (RiftCalibrationState.bindPrimaryFire == RiftCalibrationState.BIND_R2) {
        p.weaponAngle = if (engine.fireStickHasAimVector) engine.fireStickAimAngle else p.angle
        engine.firePrimaryGun(p)
      }
    } else if (rt < 0.25f && gamepadRightTriggerHeld) {
      gamepadRightTriggerHeld = false
      handleBoundControllerInput(RiftCalibrationState.BIND_R2, isPressed = false)
    }

    // 4. Left Trigger (AXIS_LTRIGGER / AXIS_BRAKE) -> BIND_L2 (hysteresis: press > 0.55f, release < 0.25f)
    val lt = max(event.getAxisValue(MotionEvent.AXIS_LTRIGGER), event.getAxisValue(MotionEvent.AXIS_BRAKE))
    if (lt > 0.55f) {
      if (!gamepadLeftTriggerHeld) {
        gamepadLeftTriggerHeld = true
        handleBoundControllerInput(RiftCalibrationState.BIND_L2, isPressed = true)
      } else if (RiftCalibrationState.bindPrimaryFire == RiftCalibrationState.BIND_L2) {
        p.weaponAngle = if (engine.fireStickHasAimVector) engine.fireStickAimAngle else p.angle
        engine.firePrimaryGun(p)
      }
    } else if (lt < 0.25f && gamepadLeftTriggerHeld) {
      gamepadLeftTriggerHeld = false
      handleBoundControllerInput(RiftCalibrationState.BIND_L2, isPressed = false)
    }

    // 5. Hat Switch D-Pad (AXIS_HAT_X, AXIS_HAT_Y) -> Bound Combat Action or Camera Zoom / Overwatch
    val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
    if (hatY < -0.5f && !lastDpadUpPressed) {
      lastDpadUpPressed = true
      if (RiftCalibrationState.getActionForBinding(KeyEvent.KEYCODE_DPAD_UP) != null) {
        handleBoundControllerInput(KeyEvent.KEYCODE_DPAD_UP, isPressed = true)
      } else {
        onGamepadCycleCameraZoom(1)
      }
    } else if (hatY > 0.5f && !lastDpadDownPressed) {
      lastDpadDownPressed = true
      if (RiftCalibrationState.getActionForBinding(KeyEvent.KEYCODE_DPAD_DOWN) != null) {
        handleBoundControllerInput(KeyEvent.KEYCODE_DPAD_DOWN, isPressed = true)
      } else {
        onGamepadCycleCameraZoom(-1)
      }
    } else if (abs(hatY) <= 0.3f) {
      if (lastDpadUpPressed) {
        lastDpadUpPressed = false
        handleBoundControllerInput(KeyEvent.KEYCODE_DPAD_UP, isPressed = false)
      }
      if (lastDpadDownPressed) {
        lastDpadDownPressed = false
        handleBoundControllerInput(KeyEvent.KEYCODE_DPAD_DOWN, isPressed = false)
      }
    }

    val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
    if (hatX < -0.5f && !lastDpadLeftPressed) {
      lastDpadLeftPressed = true
      if (engine.isActivelySpectatingTeammates()) {
        engine.cycleSpectatorTarget(-1)
      } else if (RiftCalibrationState.getActionForBinding(KeyEvent.KEYCODE_DPAD_LEFT) != null) {
        handleBoundControllerInput(KeyEvent.KEYCODE_DPAD_LEFT, isPressed = true)
      }
    } else if (hatX > 0.5f && !lastDpadRightPressed) {
      lastDpadRightPressed = true
      if (engine.isActivelySpectatingTeammates()) {
        engine.cycleSpectatorTarget(1)
      } else if (RiftCalibrationState.getActionForBinding(KeyEvent.KEYCODE_DPAD_RIGHT) != null) {
        handleBoundControllerInput(KeyEvent.KEYCODE_DPAD_RIGHT, isPressed = true)
      } else {
        onGamepadOpenNexus()
      }
    } else if (abs(hatX) <= 0.3f) {
      if (lastDpadLeftPressed) {
        lastDpadLeftPressed = false
        handleBoundControllerInput(KeyEvent.KEYCODE_DPAD_LEFT, isPressed = false)
      }
      if (lastDpadRightPressed) {
        lastDpadRightPressed = false
        handleBoundControllerInput(KeyEvent.KEYCODE_DPAD_RIGHT, isPressed = false)
      }
    }

    return true
  }

  override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
    if (isGamepadSource(event.source)) {
      RiftCalibrationState.gamepadConnected = true
    }

    // Tap-to-Arm live controller binding capture: intercept hardware buttons, stick clicks & D-Pad without firing
    if (RiftCalibrationState.capturingActionSlot != null) {
      val isDpadKey = keyCode in KeyEvent.KEYCODE_DPAD_UP..KeyEvent.KEYCODE_DPAD_RIGHT
      val isControllerButton =
        isGamepadSource(event.source) || KeyEvent.isGamepadButton(keyCode) || isDpadKey
      if (isControllerButton && keyCode != KeyEvent.KEYCODE_BACK) {
        if (event.repeatCount == 0 && RiftCalibrationState.commitCapturedControllerBinding(keyCode, context)) {
          suppressNextCapturedKeyCode = RiftCalibrationState.normalizeBindingCode(keyCode)
          engine.sfx.playPrize()
        }
        return true
      }
    }

    when (keyCode) {
      KeyEvent.KEYCODE_BUTTON_START -> {
        if (event.repeatCount == 0) {
          onGamepadToggleHangar()
        }
        return true
      }

      KeyEvent.KEYCODE_BUTTON_SELECT -> {
        if (event.repeatCount == 0) {
          onGamepadToggleCalibration()
        }
        return true
      }
    }

    // Interactive Teammate Spectator Cycling on Gamepad LB/RB or D-Pad Left/Right while spectating
    if (engine.isActivelySpectatingTeammates() && event.repeatCount == 0) {
      when (keyCode) {
        KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_DPAD_LEFT -> {
          engine.cycleSpectatorTarget(-1)
          return true
        }
        KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_DPAD_RIGHT -> {
          engine.cycleSpectatorTarget(1)
          return true
        }
      }
    }

    val normCode = RiftCalibrationState.normalizeBindingCode(keyCode)

    // If this button/trigger is mapped to any of the 8 combat/flight actions, execute via handleBoundControllerInput
    if (RiftCalibrationState.getActionForBinding(normCode) != null) {
      if (normCode == RiftCalibrationState.BIND_L2 && gamepadLeftTriggerHeld) return true
      if (normCode == RiftCalibrationState.BIND_R2 && gamepadRightTriggerHeld) return true
      if (event.repeatCount == 0 || normCode == RiftCalibrationState.bindPrimaryFire) {
        handleBoundControllerInput(normCode, isPressed = true)
      }
      return true
    }

    // Unbound utility / navigation keys
    when (keyCode) {
      KeyEvent.KEYCODE_DPAD_UP -> {
        if (event.repeatCount == 0) {
          onGamepadCycleCameraZoom(1)
        }
        return true
      }

      KeyEvent.KEYCODE_DPAD_DOWN -> {
        if (event.repeatCount == 0) {
          onGamepadCycleCameraZoom(-1)
        }
        return true
      }

      KeyEvent.KEYCODE_DPAD_RIGHT -> {
        if (event.repeatCount == 0) {
          onGamepadOpenNexus()
        }
        return true
      }
    }
    return super.onKeyDown(keyCode, event)
  }

  override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
    if (isGamepadSource(event.source)) {
      RiftCalibrationState.gamepadConnected = true
    }
    val normCode = RiftCalibrationState.normalizeBindingCode(keyCode)
    if (suppressNextCapturedKeyCode != 0 && normCode == suppressNextCapturedKeyCode) {
      suppressNextCapturedKeyCode = 0
      return true
    }
    if (RiftCalibrationState.capturingActionSlot != null) {
      val isDpadKey = keyCode in KeyEvent.KEYCODE_DPAD_UP..KeyEvent.KEYCODE_DPAD_RIGHT
      val isControllerButton =
        isGamepadSource(event.source) || KeyEvent.isGamepadButton(keyCode) || isDpadKey
      if (isControllerButton && keyCode != KeyEvent.KEYCODE_BACK) {
        return true
      }
    }
    if (RiftCalibrationState.getActionForBinding(normCode) != null) {
      if (normCode == RiftCalibrationState.BIND_L2 && gamepadLeftTriggerHeld) return true
      if (normCode == RiftCalibrationState.BIND_R2 && gamepadRightTriggerHeld) return true
      handleBoundControllerInput(normCode, isPressed = false)
      return true
    }
    return super.onKeyUp(keyCode, event)
  }

  private fun drawGoldenRiftOutlineCircle(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    baseRadius: Float,
    strokeScale: Float,
    tSec: Float,
    jumpFrac: Float,
  ) {
    val pulse = 0.5f + 0.5f * sin(tSec * 5.2f)
    val r = baseRadius * (1.0f + 0.24f * jumpFrac + 0.035f * pulse)

    // Soft solar-gold outer Rift aura
    anomalyFillPaint.color = Color.argb((32 + (36 * jumpFrac).toInt()).coerceIn(16, 84), 250, 204, 21)
    canvas.drawCircle(cx, cy, r * 1.12f, anomalyFillPaint)

    // Outer rotating 6-segment Golden Rift vortex ribbon (#FFD700)
    val spinDeg = (tSec * 58f) % 360f
    anomalyRingPaint.strokeWidth = 3.4f * strokeScale
    anomalyRingPaint.color = Color.argb(242, 255, 215, 0)
    arcRect.set(cx - r, cy - r, cx + r, cy + r)
    for (seg in 0 until 6) {
      canvas.drawArc(arcRect, spinDeg + seg * 60f, 38f, false, anomalyRingPaint)
    }

    // Counter-rotating inner harmonic gold-cream ring (#FEF08A)
    val innerR = r * 0.90f
    val counterDeg = (-tSec * 42f) % 360f
    anomalyRingPaint.strokeWidth = 2.0f * strokeScale
    anomalyRingPaint.color = Color.argb(215, 254, 240, 138)
    arcRect.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR)
    for (seg in 0 until 4) {
      canvas.drawArc(arcRect, counterDeg + seg * 90f, 52f, false, anomalyRingPaint)
    }

    // 4 Golden Rift harmonic diamond nodes along the outer ring
    val nodeSize = (4.8f * strokeScale).coerceAtLeast(2.4f)
    for (nIdx in 0 until 4) {
      val rad = (spinDeg + nIdx * 90f) * (PI.toFloat() / 180f)
      val nx = cx + cos(rad) * r
      val ny = cy + sin(rad) * r
      anomalyCorePaint.color = Color.parseColor("#FFD700")
      canvas.drawCircle(nx, ny, nodeSize, anomalyCorePaint)
      anomalyCorePaint.color = Color.WHITE
      canvas.drawCircle(nx, ny, nodeSize * 0.46f, anomalyCorePaint)
    }

    // 4 Tactical Golden Rift lock brackets framing the circular outline
    val bracketR = r * 1.07f
    val arm = (r * 0.22f).coerceIn(10f * strokeScale, 34f * strokeScale)
    anomalyRingPaint.strokeWidth = 2.6f * strokeScale
    anomalyRingPaint.color = Color.parseColor("#FACC15")
    val x0 = cx - bracketR
    val y0 = cy - bracketR
    val x1 = cx + bracketR
    val y1 = cy + bracketR
    canvas.drawLine(x0, y0, x0 + arm, y0, anomalyRingPaint)
    canvas.drawLine(x0, y0, x0, y0 + arm, anomalyRingPaint)
    canvas.drawLine(x1 - arm, y0, x1, y0, anomalyRingPaint)
    canvas.drawLine(x1, y0, x1, y0 + arm, anomalyRingPaint)
    canvas.drawLine(x0, y1 - arm, x0, y1, anomalyRingPaint)
    canvas.drawLine(x0, y1, x0 + arm, y1, anomalyRingPaint)
    canvas.drawLine(x1 - arm, y1, x1, y1, anomalyRingPaint)
    canvas.drawLine(x1, y1 - arm, x1, y1, anomalyRingPaint)
  }

  private fun drawPracticeTutorialWorldHighlight(
    canvas: Canvas,
    worldScale: Float,
    tSec: Float,
  ) {
    val target = engine.resolvePracticeTutorialWorldTarget() ?: return
    val safeScale = worldScale.coerceAtLeast(0.18f)
    val invScale = 1f / safeScale
    val jumpFrac = (engine.practiceTutorialStepJumpFlashSec / 0.42f).coerceIn(0f, 1f)

    drawGoldenRiftOutlineCircle(
      canvas = canvas,
      cx = target.x,
      cy = target.y,
      baseRadius = target.radius,
      strokeScale = invScale * dpDensity * 0.92f,
      tSec = tSec,
      jumpFrac = jumpFrac,
    )

    drawWorldOverheadBanner(
      canvas = canvas,
      text = "TARGET // ${target.tagLabel}",
      worldX = target.x,
      worldY = target.y - target.radius * 1.12f - (14f * invScale),
      fillColor = Color.parseColor("#FFD700"),
      worldScale = worldScale,
      sizeMultiplier = 1.14f,
      alpha = 245,
    )
  }

  private fun drawPracticeTutorialScreenHighlight(
    canvas: Canvas,
    vw: Float,
    vh: Float,
    p: ShipEntity,
    effectiveCamX: Float,
    effectiveCamY: Float,
    worldScale: Float,
    tSec: Float,
  ) {
    val step = engine.currentPracticeTutorialStep() ?: return
    val jumpFrac = (engine.practiceTutorialStepJumpFlashSec / 0.42f).coerceIn(0f, 1f)

    when (step) {
      PracticeTutorialStep.MOVEMENT_AND_BOOST -> {
        val lx = if (leftPointerId != MotionEvent.INVALID_POINTER_ID) leftOriginX else effLeftBaseX()
        val ly = if (leftPointerId != MotionEvent.INVALID_POINTER_ID) leftOriginY else effLeftBaseY()
        val lr = effLeftRadius() + 12f * dpDensity
        drawGoldenRiftOutlineCircle(
          canvas = canvas,
          cx = lx,
          cy = ly,
          baseRadius = lr,
          strokeScale = dpDensity * 0.90f,
          tSec = tSec,
          jumpFrac = jumpFrac,
        )
      }
      PracticeTutorialStep.FIRING_AND_SHARED_FLUX -> {
        val fx = effFireBtnX()
        val fy = effFireBtnY()
        val fr = effFireRadius() + 12f * dpDensity
        drawGoldenRiftOutlineCircle(
          canvas = canvas,
          cx = fx,
          cy = fy,
          baseRadius = fr,
          strokeScale = dpDensity * 0.90f,
          tSec = tSec,
          jumpFrac = jumpFrac,
        )
        if (p.spec.hasBomb) {
          drawGoldenRiftOutlineCircle(
            canvas = canvas,
            cx = effBombBtnX(),
            cy = effBombBtnY(),
            baseRadius = effBombRadius() + 8f * dpDensity,
            strokeScale = dpDensity * 0.72f,
            tSec = tSec,
            jumpFrac = jumpFrac,
          )
        }
      }
      PracticeTutorialStep.BUFF_CRATE,
      PracticeTutorialStep.OBSTACLE,
      PracticeTutorialStep.PLAYFIELD_RIFT,
      PracticeTutorialStep.SAFE_ZONE -> {
        val target = engine.resolvePracticeTutorialWorldTarget() ?: return
        val sx = (target.x - effectiveCamX) * worldScale + vw * 0.5f
        val sy = (target.y - effectiveCamY) * worldScale + vh * 0.5f
        val marginX = 96f * dpDensity
        val marginTop = 148f * dpDensity
        val marginBot = 112f * dpDensity
        val isOffscreen =
          sx < marginX || sx > vw - marginX || sy < marginTop || sy > vh - marginBot
        if (isOffscreen) {
          val cx = vw * 0.5f
          val cy = vh * 0.5f
          val ang = atan2(sy - cy, sx - cx)
          val rx = (vw * 0.5f - marginX).coerceAtLeast(100f)
          val ry = (vh * 0.5f - max(marginTop, marginBot)).coerceAtLeast(70f)
          val px = (cx + cos(ang) * rx).coerceIn(marginX, vw - marginX)
          val py = (cy + sin(ang) * ry).coerceIn(marginTop, vh - marginBot)
          val pulse = 0.5f + 0.5f * sin(tSec * 6.0f)

          hudCircleFillPaint.color = Color.argb(215, 6, 13, 26)
          canvas.drawCircle(px, py, 20f * dpDensity, hudCircleFillPaint)
          hudCircleStrokePaint.strokeWidth = 2.4f * dpDensity
          hudCircleStrokePaint.color =
            Color.argb((210 + (45 * pulse).toInt()).coerceIn(0, 255), 255, 215, 0)
          canvas.drawCircle(px, py, 20f * dpDensity, hudCircleStrokePaint)

          val tipDist = 29f * dpDensity
          val tipX = px + cos(ang) * tipDist
          val tipY = py + sin(ang) * tipDist
          val wingLeftX = px + cos(ang + 0.42f) * (19f * dpDensity)
          val wingLeftY = py + sin(ang + 0.42f) * (19f * dpDensity)
          val wingRightX = px + cos(ang - 0.42f) * (19f * dpDensity)
          val wingRightY = py + sin(ang - 0.42f) * (19f * dpDensity)
          plumePath.reset()
          plumePath.moveTo(tipX, tipY)
          plumePath.lineTo(wingLeftX, wingLeftY)
          plumePath.lineTo(wingRightX, wingRightY)
          plumePath.close()
          hudCircleFillPaint.color = Color.parseColor("#FFD700")
          canvas.drawPath(plumePath, hudCircleFillPaint)

          val distMeters = (hypot(target.x - p.x, target.y - p.y) / 10f).roundToInt()
          hudLabelPaint.textSize = 8.4f * dpDensity
          hudLabelPaint.color = Color.parseColor("#FEF08A")
          canvas.drawText("${distMeters}m", px, py + 3.0f * dpDensity, hudLabelPaint)
          hudLabelPaint.textSize = 7.8f * dpDensity
          hudLabelPaint.color = Color.parseColor("#FFD700")
          canvas.drawText(
            target.tagLabel,
            px,
            py + (if (sin(ang) > 0f) -26f else 32f) * dpDensity,
            hudLabelPaint,
          )
        }
      }
      else -> Unit
    }
  }

  private fun drawSeamlessNebulaBackdrop(
    canvas: Canvas,
    bmp: Bitmap,
    vw: Float,
    vh: Float,
    camX: Float,
    camY: Float,
    timeSec: Float,
    paint: Paint,
  ) {
    if (vw <= 1f || vh <= 1f || bmp.isRecycled) return
    val bw = bmp.width.toFloat().coerceAtLeast(1f)
    val bh = bmp.height.toFloat().coerceAtLeast(1f)
    // Draw a single oversized, pre-feathered nebula sheet with bounded camera parallax so there
    // are zero tile/quadrant intersections and zero rectangular border seams across any aspect ratio.
    val coverScale = max(vw / bw, vh / bh) * 1.42f
    val drawW = bw * coverScale
    val drawH = bh * coverScale
    val maxShiftX = (drawW - vw) * 0.34f
    val maxShiftY = (drawH - vh) * 0.34f
    val normX: Float
    val normY: Float
    if (isHubOverwatchMode) {
      normX = sin(timeSec * 0.055f) * 0.45f
      normY = cos(timeSec * 0.042f) * 0.38f
    } else {
      val safeRadius = engine.arenaRadius.coerceAtLeast(1200f)
      normX = ((camX - engine.arenaCenterX) / safeRadius).coerceIn(-1.0f, 1.0f)
      normY = ((camY - engine.arenaCenterY) / safeRadius).coerceIn(-1.0f, 1.0f)
    }
    val cx = vw * 0.5f - normX * maxShiftX
    val cy = vh * 0.5f - normY * maxShiftY
    arenaParallaxDstRect.set(
      cx - drawW * 0.5f,
      cy - drawH * 0.5f,
      cx + drawW * 0.5f,
      cy + drawH * 0.5f,
    )
    canvas.drawBitmap(bmp, null, arenaParallaxDstRect, paint)
  }

  /**
   * Zero-allocation dark under-halo behind primary bolts and plasma shots so bright/pale
   * projectiles maintain crisp visual separation across bright nebula dust clouds.
   */
  private fun drawPrimaryShotDarkHalo(
    canvas: Canvas,
    x: Float,
    y: Float,
    vx: Float,
    vy: Float,
    archetype: String,
    projScale: Float,
    isOvercharged: Boolean,
  ) {
    val speed = hypot(vx, vy).coerceAtLeast(1f)
    val dirX = vx / speed
    val dirY = vy / speed
    when (archetype) {
      "TWIN_SCATTER" -> {
        canvas.drawCircle(x, y, 11.2f * projScale, shotDarkHaloFillPaint)
      }
      "HEAVY_PLASMA" -> {
        val tailX = x - dirX * (28f * projScale)
        val tailY = y - dirY * (28f * projScale)
        shotDarkHaloStrokePaint.strokeWidth = 17.5f * projScale
        canvas.drawLine(x, y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, 12.6f * projScale, shotDarkHaloFillPaint)
      }
      "ION_NEEDLER" -> {
        val tailX = x - dirX * (16f * projScale)
        val tailY = y - dirY * (16f * projScale)
        shotDarkHaloStrokePaint.strokeWidth = 10.6f * projScale
        canvas.drawLine(x, y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, 10.6f * projScale, shotDarkHaloFillPaint)
      }
      "SNIPER_RAIL" -> {
        val len = (if (isOvercharged) 46f else 34f) * projScale
        val tailX = x - dirX * len
        val tailY = y - dirY * len
        shotDarkHaloStrokePaint.strokeWidth = (if (isOvercharged) 13.2f else 10.4f) * projScale
        canvas.drawLine(x, y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, (if (isOvercharged) 9.6f else 8.2f) * projScale, shotDarkHaloFillPaint)
      }
      "PARALLEL_AUTOCANNON" -> {
        val tailX = x - dirX * (24f * projScale)
        val tailY = y - dirY * (24f * projScale)
        shotDarkHaloStrokePaint.strokeWidth = 9.8f * projScale
        canvas.drawLine(x, y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, 6.8f * projScale, shotDarkHaloFillPaint)
      }
      "TRI_PRISM" -> {
        val tailX = x - dirX * (26f * projScale)
        val tailY = y - dirY * (26f * projScale)
        shotDarkHaloStrokePaint.strokeWidth = 12.6f * projScale
        canvas.drawLine(x, y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, 7.6f * projScale, shotDarkHaloFillPaint)
      }
      "ANGLED_PULSE" -> {
        val tailX = x - dirX * (28f * projScale)
        val tailY = y - dirY * (28f * projScale)
        shotDarkHaloStrokePaint.strokeWidth = 11.6f * projScale
        canvas.drawLine(x, y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, 8.0f * projScale, shotDarkHaloFillPaint)
      }
      else -> {
        val tailX = x - dirX * (26f * projScale)
        val tailY = y - dirY * (26f * projScale)
        shotDarkHaloStrokePaint.strokeWidth = 11.0f * projScale
        canvas.drawLine(x, y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, 7.4f * projScale, shotDarkHaloFillPaint)
      }
    }
  }

  /**
   * Zero-allocation dark under-halo behind secondary warheads, mines, missiles, chakrams, and
   * swarm drones for instant readability over bright nebula sections.
   */
  private fun drawSecondaryOrdnanceDarkHalo(
    canvas: Canvas,
    type: String,
    x: Float,
    y: Float,
    vx: Float,
    vy: Float,
    radius: Float,
    projScale: Float,
  ) {
    when (type) {
      "SIEGE" -> {
        canvas.drawCircle(x, y, 31f * projScale, shotDarkHaloFillPaint)
      }
      "PROX" -> {
        canvas.drawCircle(x, y, 23f * projScale, shotDarkHaloFillPaint)
      }
      "BOUNCE" -> {
        canvas.drawCircle(x, y, 23.5f * projScale, shotDarkHaloFillPaint)
      }
      "MINE" -> {
        canvas.drawCircle(x, y, 25f * projScale, shotDarkHaloFillPaint)
      }
      "MISSILE", "PROX_MISSILE" -> {
        val spd = hypot(vx, vy).coerceAtLeast(1f)
        val dx = vx / spd
        val dy = vy / spd
        val headX = x + dx * (22f * projScale)
        val headY = y + dy * (22f * projScale)
        val tailX = x - dx * (30f * projScale)
        val tailY = y - dy * (30f * projScale)
        shotDarkHaloStrokePaint.strokeWidth = 16.5f * projScale
        canvas.drawLine(headX, headY, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, 13.5f * projScale, shotDarkHaloFillPaint)
      }
      "CHAKRAM" -> {
        canvas.drawCircle(x, y, (radius.coerceAtLeast(16f) + 6f) * projScale, shotDarkHaloFillPaint)
      }
      "SWARM_DRONE" -> {
        val spd = hypot(vx, vy).coerceAtLeast(1f)
        val dx = vx / spd
        val dy = vy / spd
        shotDarkHaloStrokePaint.strokeWidth = 11.5f * projScale
        canvas.drawLine(x, y, x - dx * (20f * projScale), y - dy * (20f * projScale), shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, 15.5f * projScale, shotDarkHaloFillPaint)
      }
      else -> {
        val tailX = x - vx * 0.05f
        val tailY = y - vy * 0.05f
        shotDarkHaloStrokePaint.strokeWidth = 13.5f * projScale
        canvas.drawLine(x, y, tailX, tailY, shotDarkHaloStrokePaint)
        canvas.drawCircle(x, y, (radius.coerceAtLeast(10f) + 6.5f) * projScale, shotDarkHaloFillPaint)
      }
    }
  }

  private fun drawTargetAssistLeadReticle(
    canvas: Canvas,
    player: ShipEntity,
    worldScale: Float,
    dt: Float,
    tSec: Float,
  ) {
    if (
      !RiftCalibrationState.targetAssistEnabled ||
        isModalOverlayOpen ||
        isHubOverwatchMode ||
        player.respawnTimer > 0f ||
        player.inSafeZone
    ) {
      targetAssistTrackedId = ""
      targetAssistSmoothAlpha = 0f
      targetAssistLockedSmooth = 0f
      return
    }

    val aimAngle = if (player.independentAimActive) player.weaponAngle else player.angle
    val bombs = engine.bombs
    val ships = engine.ships
    val safeWorldScale = worldScale.coerceAtLeast(0.18f)

    // Check if player has an active lock-on ordnance entity tracking a valid enemy
    var activeMissileLockTargetId = ""
    for (bi in 0 until bombs.size) {
      val bm = bombs[bi]
      if (
        bm.ownerId == player.id &&
          bm.life > 0f &&
          bm.targetShipId.isNotEmpty() &&
          (bm.type == "MISSILE" || bm.type == "PROX_MISSILE")
      ) {
        activeMissileLockTargetId = bm.targetShipId
        break
      }
    }

    val playerHasSeekingLoadout =
      player.spec.bombType == "SEEKER_TORPEDO" ||
        player.spec.bombType == "PROX_SEEKER" ||
        player.spec.bombType == "SWARM_DRONES" ||
        (player.specialWeaponCharges > 0 &&
          (player.specialWeaponType == "SEEKER_TORPEDO" ||
            player.specialWeaponType == "PROX_SEEKER" ||
            player.specialWeaponType == "SWARM_DRONES"))

    var bestTarget: ShipEntity? = null
    var bestScore = Float.MAX_VALUE
    var bestIsLocked = false

    for (si in 0 until ships.size) {
      val cand = ships[si]
      if (cand.id == player.id || cand.respawnTimer > 0f || cand.isCloaked) continue
      if (engine.areAllied(player, cand)) continue
      if (engine.isInsideSafeZone(cand.x, cand.y)) continue

      val dx = cand.x - player.x
      val dy = cand.y - player.y
      val dist = hypot(dx, dy)
      if (!dist.isFinite() || dist > TARGET_ASSIST_MAX_RANGE_PX || dist < 24f) continue

      val isMissileLocked = activeMissileLockTargetId.isNotEmpty() && cand.id == activeMissileLockTargetId
      val toAngle = atan2(dy, dx)
      val angleDiff = abs(atan2(sin(toAngle - aimAngle), cos(toAngle - aimAngle)))
      if (!isMissileLocked && angleDiff > TARGET_ASSIST_AIM_CONE_RAD) continue

      val score = if (isMissileLocked) -10_000f else dist * (0.55f + angleDiff * 1.15f)
      if (score < bestScore) {
        bestScore = score
        bestTarget = cand
        bestIsLocked = isMissileLocked
      }
    }

    val fadeRate = 1f - exp(-dt.coerceIn(0.001f, 0.05f) * 10f)
    if (bestTarget == null) {
      targetAssistSmoothAlpha *= (1f - fadeRate)
      if (targetAssistSmoothAlpha < 0.02f) {
        targetAssistSmoothAlpha = 0f
        targetAssistTrackedId = ""
        targetAssistLockedSmooth = 0f
      }
      return
    }

    val projSpeed = player.spec.primarySpeed.coerceAtLeast(180f)
    val rx = bestTarget.x - player.x
    val ry = bestTarget.y - player.y
    val rvx = bestTarget.vx - player.vx * 0.35f
    val rvy = bestTarget.vy - player.vy * 0.35f
    val interceptT = solveTargetAssistInterceptTimeSec(rx, ry, rvx, rvy, projSpeed)

    var leadOffX = bestTarget.vx * interceptT
    var leadOffY = bestTarget.vy * interceptT
    val leadMag = hypot(leadOffX, leadOffY)
    if (leadMag > TARGET_ASSIST_MAX_LEAD_OFFSET_PX) {
      val s = TARGET_ASSIST_MAX_LEAD_OFFSET_PX / leadMag
      leadOffX *= s
      leadOffY *= s
    }
    val rawLeadX = bestTarget.x + leadOffX
    val rawLeadY = bestTarget.y + leadOffY

    if (targetAssistTrackedId != bestTarget.id || targetAssistSmoothAlpha < 0.05f) {
      targetAssistTrackedId = bestTarget.id
      targetAssistDrawX = rawLeadX
      targetAssistDrawY = rawLeadY
    } else {
      val posSmooth = 1f - exp(-dt.coerceIn(0.001f, 0.05f) * 16f)
      targetAssistDrawX += (rawLeadX - targetAssistDrawX) * posSmooth
      targetAssistDrawY += (rawLeadY - targetAssistDrawY) * posSmooth
    }
    targetAssistSmoothAlpha += (1f - targetAssistSmoothAlpha) * fadeRate
    val lockGoal = if (bestIsLocked) 1f else if (playerHasSeekingLoadout) 0.45f else 0f
    targetAssistLockedSmooth += (lockGoal - targetAssistLockedSmooth) * fadeRate

    val steadyBreath = 0.94f + 0.06f * sin(tSec * 2.2f)
    val alphaBase = (targetAssistSmoothAlpha * steadyBreath).coerceIn(0f, 1f)
    val invScale = (1f / safeWorldScale).coerceIn(0.75f, 1.85f)
    val reticleR = 20f * invScale
    val tickLen = 6.5f * invScale

    // Faint connector line from target hull to predicted intercept reticle
    val connDist = hypot(targetAssistDrawX - bestTarget.x, targetAssistDrawY - bestTarget.y)
    if (connDist > 12f) {
      targetAssistLinePaint.color = Color.argb((68f * alphaBase).roundToInt().coerceIn(0, 120), 56, 189, 248)
      targetAssistLinePaint.strokeWidth = 1.5f * invScale
      canvas.drawLine(bestTarget.x, bestTarget.y, targetAssistDrawX, targetAssistDrawY, targetAssistLinePaint)
    }

    // Main calm lead-intercept ring (cyan-teal steady hue)
    targetAssistRingPaint.color = Color.argb((178f * alphaBase).roundToInt().coerceIn(0, 220), 0, 245, 212)
    targetAssistRingPaint.strokeWidth = 2.0f * invScale
    canvas.drawCircle(targetAssistDrawX, targetAssistDrawY, reticleR, targetAssistRingPaint)

    // Center pip dot rendered with a short crisp stroke cap (zero extra Paint)
    targetAssistTickPaint.color = Color.argb((195f * alphaBase).roundToInt().coerceIn(0, 230), 186, 230, 253)
    targetAssistTickPaint.strokeWidth = 2.6f * invScale
    canvas.drawPoint(targetAssistDrawX, targetAssistDrawY, targetAssistTickPaint)

    // Four cardinal bracket ticks around the predicted intercept point
    targetAssistTickPaint.strokeWidth = 1.9f * invScale
    canvas.drawLine(targetAssistDrawX - reticleR - tickLen, targetAssistDrawY, targetAssistDrawX - reticleR + 1.5f * invScale, targetAssistDrawY, targetAssistTickPaint)
    canvas.drawLine(targetAssistDrawX + reticleR - 1.5f * invScale, targetAssistDrawY, targetAssistDrawX + reticleR + tickLen, targetAssistDrawY, targetAssistTickPaint)
    canvas.drawLine(targetAssistDrawX, targetAssistDrawY - reticleR - tickLen, targetAssistDrawX, targetAssistDrawY - reticleR + 1.5f * invScale, targetAssistTickPaint)
    canvas.drawLine(targetAssistDrawX, targetAssistDrawY + reticleR - 1.5f * invScale, targetAssistDrawX, targetAssistDrawY + reticleR + tickLen, targetAssistTickPaint)

    // Distinct calm gold lock-confirmed outer ring when seeking/lock-on ordnance is active
    if (targetAssistLockedSmooth > 0.04f) {
      val lockAlpha = (182f * alphaBase * targetAssistLockedSmooth).roundToInt().coerceIn(0, 220)
      val lockR = reticleR + (9f * invScale)
      targetAssistRingPaint.color = Color.argb(lockAlpha, 250, 204, 21)
      targetAssistRingPaint.strokeWidth = 2.1f * invScale
      targetAssistRect.set(
        targetAssistDrawX - lockR,
        targetAssistDrawY - lockR,
        targetAssistDrawX + lockR,
        targetAssistDrawY + lockR,
      )
      if (bestIsLocked) {
        canvas.drawCircle(targetAssistDrawX, targetAssistDrawY, lockR, targetAssistRingPaint)
      } else {
        for (q in 0 until 4) {
          canvas.drawArc(targetAssistRect, q * 90f + 16f, 58f, false, targetAssistRingPaint)
        }
      }
    }
  }

  /**
   * Draws a calm, zero-allocation outward space-time ripple ring anchoring warp-ins, Phase Rift
   * links, and Emergence Shield drop-ins, with a lightweight single-ring fallback in Low Graphics.
   */
  private fun drawAnchorSpacetimeRipple(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    baseRadius: Float,
    progress: Float,
    primaryColor: Int,
    secondaryColor: Int,
    alphaScale: Float,
  ) {
    val p = progress.coerceIn(0f, 1f)
    val inv = (1f - p).coerceIn(0f, 1f)
    val hermiteFade = inv * inv * (3f - 2f * inv)
    val effAlpha = (hermiteFade * alphaScale.coerceIn(0f, 1f)).coerceIn(0f, 1f)
    if (effAlpha <= 0.01f || baseRadius <= 2f) return

    if (RiftSpriteBaker.lowGraphicsMode) {
      val easedOut = 1f - inv * inv
      val ringR = baseRadius * (0.58f + 1.18f * easedOut)
      cosmeticStrokePaint.strokeWidth = 2.8f * inv + 0.9f
      cosmeticStrokePaint.color = secondaryColor
      cosmeticStrokePaint.alpha = (188f * effAlpha).roundToInt().coerceIn(0, 195)
      canvas.drawCircle(cx, cy, ringR, cosmeticStrokePaint)
      cosmeticStrokePaint.alpha = 255
      return
    }

    RiftPlayfieldEntityRenderer.drawSpacetimeWarpRipple(
      canvas = canvas,
      cx = cx,
      cy = cy,
      baseRadius = baseRadius,
      progress = p,
      primaryColor = primaryColor,
      secondaryColor = secondaryColor,
      alphaScale = alphaScale.coerceIn(0f, 1f),
    )
  }

  private fun drawWarpSignatureEffect(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    baseRadius: Float,
    style: Int,
    progress: Float,
  ) {
    val p = progress.coerceIn(0f, 1f)
    val inv = (1f - p).coerceIn(0f, 1f)
    val fade = inv * inv * (3f - 2f * inv)
    if (fade <= 0.01f) return
    val spinDeg = p * 220f
    val clampedStyle = style.coerceIn(0, 3)

    // Base space-time warp ripple beneath all warp signature styles (smooth, non-strobing)
    val ripplePrimary: Int
    val rippleSecondary: Int
    when (clampedStyle) {
      1 -> {
        ripplePrimary = Color.rgb(217, 119, 6)
        rippleSecondary = Color.rgb(250, 204, 21)
      }
      2 -> {
        ripplePrimary = Color.rgb(147, 51, 234)
        rippleSecondary = Color.rgb(240, 171, 252)
      }
      3 -> {
        ripplePrimary = Color.rgb(220, 38, 38)
        rippleSecondary = Color.rgb(251, 113, 133)
      }
      else -> {
        ripplePrimary = Color.rgb(124, 58, 237) // deep violet #7C3AED
        rippleSecondary = Color.rgb(0, 245, 212) // electric cyan #00F5D4
      }
    }
    drawAnchorSpacetimeRipple(
      canvas = canvas,
      cx = cx,
      cy = cy,
      baseRadius = baseRadius,
      progress = p,
      primaryColor = ripplePrimary,
      secondaryColor = rippleSecondary,
      alphaScale = 0.86f,
    )
    if (RiftSpriteBaker.lowGraphicsMode) return

    when (clampedStyle) {
      1 -> {
        val rOut = baseRadius * (1.75f - 0.55f * p)
        val rIn = baseRadius * (0.72f + 0.52f * p)
        cosmeticRect.set(cx - rOut, cy - rOut, cx + rOut, cy + rOut)
        cosmeticStrokePaint.strokeWidth = 4.0f * fade + 1.1f
        cosmeticStrokePaint.color = Color.argb((215f * fade).roundToInt(), 250, 204, 21)
        canvas.drawArc(cosmeticRect, spinDeg, 108f, false, cosmeticStrokePaint)
        canvas.drawArc(cosmeticRect, spinDeg + 180f, 108f, false, cosmeticStrokePaint)

        cosmeticRect.set(cx - rIn, cy - rIn, cx + rIn, cy + rIn)
        cosmeticStrokePaint.strokeWidth = 2.0f * fade + 0.8f
        cosmeticStrokePaint.color = Color.argb((225f * fade).roundToInt(), 254, 240, 138)
        canvas.drawArc(cosmeticRect, -spinDeg * 1.2f + 35f, 84f, false, cosmeticStrokePaint)
        canvas.drawArc(cosmeticRect, -spinDeg * 1.2f + 215f, 84f, false, cosmeticStrokePaint)
      }
      2 -> {
        val rRing = baseRadius * (0.85f + 0.95f * p)
        cosmeticStrokePaint.strokeWidth = 2.5f * fade + 0.8f
        cosmeticStrokePaint.color = Color.argb((198f * fade).roundToInt(), 192, 132, 252)
        canvas.drawCircle(cx, cy, rRing, cosmeticStrokePaint)

        cosmeticFillPaint.color = Color.argb((220f * fade).roundToInt(), 245, 208, 254)
        for (k in 0 until 8) {
          val ang = (k * PI.toFloat() * 0.25f) + p * 1.4f
          val dist = baseRadius * (0.55f + 1.28f * p)
          val sx = cx + cos(ang) * dist
          val sy = cy + sin(ang) * dist
          val len = (11f * fade + 3f)
          val wid = (4.2f * fade + 1.2f)
          val ca = cos(ang)
          val sa = sin(ang)
          cosmeticPath.reset()
          cosmeticPath.moveTo(sx + ca * len, sy + sa * len)
          cosmeticPath.lineTo(sx - sa * wid, sy + ca * wid)
          cosmeticPath.lineTo(sx - ca * len * 0.65f, sy - sa * len * 0.65f)
          cosmeticPath.lineTo(sx + sa * wid, sy - ca * wid)
          cosmeticPath.close()
          canvas.drawPath(cosmeticPath, cosmeticFillPaint)
        }
      }
      3 -> {
        val rWave = baseRadius * (0.60f + 1.55f * p)
        cosmeticStrokePaint.strokeWidth = 5.6f * fade + 1.2f
        cosmeticStrokePaint.color = Color.argb((185f * fade).roundToInt(), 239, 68, 68)
        canvas.drawCircle(cx, cy, rWave, cosmeticStrokePaint)
        cosmeticStrokePaint.strokeWidth = 2.4f * fade + 0.9f
        cosmeticStrokePaint.color = Color.argb((225f * fade).roundToInt(), 254, 205, 211)
        canvas.drawCircle(cx, cy, rWave * 0.88f, cosmeticStrokePaint)
      }
      else -> {
        val rOuter = baseRadius * (1.85f - 0.72f * p)
        val rInner = baseRadius * (0.52f + 0.88f * p)
        cosmeticStrokePaint.strokeWidth = 3.2f * fade + 1.0f
        cosmeticStrokePaint.color = Color.argb((212f * fade).roundToInt(), 0, 245, 212)
        canvas.drawCircle(cx, cy, rOuter, cosmeticStrokePaint)
        cosmeticStrokePaint.strokeWidth = 1.9f * fade + 0.8f
        cosmeticStrokePaint.color = Color.argb((228f * fade).roundToInt(), 224, 242, 254)
        canvas.drawCircle(cx, cy, rInner, cosmeticStrokePaint)
      }
    }
  }

}

private const val SAFE_NEXUS_RIFT_AGSL =
  """
  uniform float2 uCenter;
  uniform float uRadius;
  uniform float uTime;
  uniform float uLocked;
  uniform float uOpacity;
  uniform float uTurbulence;
  uniform float uGlow;

  float hash21(float2 p) {
    p = fract(p * float2(127.1, 311.7));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
  }

  float noise2d(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    float2 u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
    float a = hash21(i);
    float b = hash21(i + float2(1.0, 0.0));
    float c = hash21(i + float2(0.0, 1.0));
    float d = hash21(i + float2(1.0, 1.0));
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
  }

  float fbm3(float2 p) {
    float v = 0.0;
    float amp = 0.54;
    for (int i = 0; i < 3; i++) {
      v += amp * noise2d(p);
      p = float2(p.x * 1.62 - p.y * 1.21, p.x * 1.21 + p.y * 1.62) + float2(1.7, -1.3);
      amp *= 0.5;
    }
    return v;
  }

  half4 main(float2 fragCoord) {
    float safeR = max(uRadius, 1.0);
    float2 rel = (fragCoord - uCenter) / safeR;
    float r = length(rel);
    if (r > 1.32) {
      return half4(0.0);
    }

    float locked = clamp(uLocked, 0.0, 1.0);
    float turb = clamp(uTurbulence, 0.15, 2.2);
    float glow = clamp(uGlow, 0.25, 2.4);

    // 2D Cartesian world-space domain-warped storm clouds (zero polar stretching, zero boxy cells)
    float twist = (1.18 - clamp(r, 0.0, 1.28)) * 0.65 * turb - uTime * 0.14;
    float ct = cos(twist);
    float st = sin(twist);
    float2 rotRel = float2(rel.x * ct - rel.y * st, rel.x * st + rel.y * ct);
    float2 stormUv = rotRel * (2.6 + 0.7 * turb) + float2(uTime * 0.18, -uTime * 0.15);
    float n1 = fbm3(stormUv);
    float n2 = fbm3(rotRel * (4.1 + 0.9 * turb) + float2(-uTime * 0.22 + n1 * 1.25, uTime * 0.19 - n1 * 1.10));
    float billow = clamp(n1 * 0.56 + n2 * 0.56, 0.0, 1.0);

    float calmMask = 1.0 - smoothstep(0.86, 1.03, r + (n1 - 0.5) * 0.06);
    float stormInner = smoothstep(0.82, 1.01, r + (n2 - 0.5) * 0.08);
    float stormOuter = 1.0 - smoothstep(1.06, 1.30, r + (n1 - 0.5) * 0.07);
    float stormBand = stormInner * stormOuter;

    float paletteShift = 0.5 + 0.5 * sin(uTime * 1.15 + n1 * 3.8);
    float ridge = clamp(1.0 - abs(n1 - n2) * 2.9, 0.0, 1.0);
    float lightningVein = pow(ridge, 3.4) * stormBand * (0.76 + 0.24 * sin(uTime * 1.35 + n2 * 3.0));

    float3 calmBase = mix(float3(0.012, 0.039, 0.086), float3(0.11, 0.015, 0.025), locked);
    float3 shieldGlow = mix(float3(0.00, 0.96, 0.83), float3(0.96, 0.24, 0.28), locked);
    float3 calmCol = calmBase + shieldGlow * (smoothstep(0.76, 1.0, r) * 0.24 * glow);

    float3 riftCyan = float3(0.00, 0.96, 0.83);
    float3 riftViolet = float3(0.49, 0.23, 0.93);
    float3 riftMagenta = float3(0.93, 0.28, 0.60);
    float3 openStorm = mix(riftViolet, mix(riftMagenta, riftCyan, paletteShift), billow) + float3(0.88, 0.98, 1.0) * (lightningVein * 0.62 * glow);
    float3 lockedStorm = mix(float3(0.60, 0.11, 0.11), float3(0.98, 0.58, 0.18), billow) + float3(1.0, 0.92, 0.86) * (lightningVein * 0.60 * glow);
    float3 stormCol = mix(openStorm, lockedStorm, locked);

    float stormAlpha = stormBand * (0.34 + 0.58 * billow) + lightningVein * 0.24;
    float calmAlpha = calmMask * 0.48;
    float3 col = mix(calmCol, stormCol, clamp(stormBand * 1.15, 0.0, 1.0));
    float alpha = clamp(max(calmAlpha, stormAlpha) * uOpacity, 0.0, 0.94);
    return half4(half3(col * alpha), half(alpha));
  }
  """

private const val STORM_BOUNDARY_AGSL =
  """
  uniform float2 uCenter;
  uniform float uRadius;
  uniform float uTime;
  uniform float uTurbulence;
  uniform float uGlow;
  uniform float uOpacity;
  uniform float3 uGlowRGB;
  uniform float3 uTrimRGB;

  float hash21s(float2 p) {
    p = fract(p * float2(127.1, 311.7));
    p += dot(p, p + 41.23);
    return fract(p.x * p.y);
  }

  float noise2ds(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    float2 u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
    float a = hash21s(i);
    float b = hash21s(i + float2(1.0, 0.0));
    float c = hash21s(i + float2(0.0, 1.0));
    float d = hash21s(i + float2(1.0, 1.0));
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
  }

  float fbms3(float2 p) {
    float v = 0.0;
    float amp = 0.54;
    for (int i = 0; i < 3; i++) {
      v += amp * noise2ds(p);
      p = float2(p.x * 1.62 - p.y * 1.21, p.x * 1.21 + p.y * 1.62) + float2(-1.4, 1.9);
      amp *= 0.5;
    }
    return v;
  }

  half4 main(float2 fragCoord) {
    float2 delta = fragCoord - uCenter;
    float dist = length(delta);
    float signedOff = dist - uRadius;
    if (signedOff < -255.0 || signedOff > 250.0) {
      return half4(0.0);
    }

    // Continuous 2D Cartesian world-space coordinates (zero East seam, zero polar stretching, zero clip ring)
    float turb = clamp(uTurbulence, 0.15, 2.2);
    float glow = clamp(uGlow, 0.25, 2.4);
    float worldScale = 0.0046 * (0.76 + 0.32 * turb);
    float2 worldUv = delta * worldScale;

    float cloudA = fbms3(worldUv + float2(uTime * 0.14, -uTime * 0.18));
    float cloudB = fbms3(worldUv * 1.92 + float2(-uTime * 0.21 + cloudA * 1.35, uTime * 0.16 - cloudA * 1.15));
    float billow = clamp(cloudA * 0.56 + cloudB * 0.56, 0.0, 1.0);

    // Smooth radial smoothstep feathering with quadratic outer tail dissolving seamlessly into #010308 deep space
    float pertIn = signedOff + (cloudA - 0.5) * 72.0 * clamp(turb, 0.5, 1.5);
    float pertOut = signedOff + (cloudB - 0.5) * 42.0;
    float inwardMask = smoothstep(-235.0, -14.0, pertIn);
    float outwardMask = 1.0 - smoothstep(10.0, 235.0, pertOut);
    float stormEnvelope = inwardMask * (outwardMask * outwardMask);

    float paletteShift = 0.5 + 0.5 * sin(uTime * 1.05 + cloudA * 3.8);
    float ridge = clamp(1.0 - abs(cloudA - cloudB) * 3.1, 0.0, 1.0);
    float flash = 0.78 + 0.22 * sin(uTime * 1.35 + cloudB * 3.2 + cloudA * 2.0);
    float lightningVein = pow(ridge, 3.6) * flash * stormEnvelope;

    float3 deepViolet = float3(0.18, 0.08, 0.38);
    float3 midStorm = mix(deepViolet, uTrimRGB * 0.78, clamp(billow * 0.85 + paletteShift * 0.25, 0.0, 1.0));
    float3 highStorm = mix(midStorm, uGlowRGB * clamp(0.76 + 0.24 * glow, 0.4, 1.65), smoothstep(0.26, 0.82, billow));
    float3 col = highStorm + float3(0.88, 0.98, 1.0) * (lightningVein * 0.64 * glow);

    float alpha = clamp((stormEnvelope * (0.28 + 0.62 * billow) + lightningVein * 0.26) * clamp(uOpacity, 0.2, 1.0), 0.0, 0.94);
    return half4(half3(col * alpha), half(alpha));
  }
  """
