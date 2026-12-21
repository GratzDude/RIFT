package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.CornerPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.Matrix
import android.os.Build
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private const val VOLUMETRIC_RIFT_AGSL =
  """
  uniform float2 uCenter;
  uniform float uRadius;
  uniform float uTime;
  uniform float uSpin;
  uniform float uTurbulence;
  uniform float uGlow;
  uniform float uOpacity;
  uniform float uInwardSign;
  uniform float3 uDeepRGB;
  uniform float3 uMidRGB;
  uniform float3 uBrightRGB;
  uniform float3 uCoreRGB;

  float hash21r(float2 p) {
    p = fract(p * float2(127.1, 311.7));
    p += dot(p, p + 41.23);
    return fract(p.x * p.y);
  }

  float noise2dr(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    float2 u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
    float a = hash21r(i);
    float b = hash21r(i + float2(1.0, 0.0));
    float c = hash21r(i + float2(0.0, 1.0));
    float d = hash21r(i + float2(1.0, 1.0));
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
  }

  float fbmr3(float2 p) {
    float v = 0.0;
    float amp = 0.54;
    for (int i = 0; i < 3; i++) {
      v += amp * noise2dr(p);
      p = float2(p.x * 1.62 - p.y * 1.21, p.x * 1.21 + p.y * 1.62) + float2(-1.6, 1.8);
      amp *= 0.5;
    }
    return v;
  }

  half4 main(float2 fragCoord) {
    float safeR = max(uRadius, 1.0);
    float2 rel = (fragCoord - uCenter) / safeR;
    float r = length(rel);
    if (r > 1.24) {
      return half4(0.0);
    }

    float turb = clamp(uTurbulence, 0.20, 2.20);
    float glow = clamp(uGlow, 0.25, 2.40);

    // Calm vortex domain twist in 2D Cartesian Rift space (zero atan2 seam, true-centered at uCenter)
    float twist = (1.10 - clamp(r, 0.0, 1.15)) * 1.42 * uInwardSign * turb + uSpin * 0.34;
    float ct = cos(twist);
    float st = sin(twist);
    float2 rotRel = float2(rel.x * ct - rel.y * st, rel.x * st + rel.y * ct);

    float2 warpUv = rotRel * (2.25 + 0.55 * turb) + float2(uTime * 0.16, -uTime * 0.14);
    float warpA = fbmr3(warpUv);
    float warpB = fbmr3(rotRel * (3.40 + 0.72 * turb) + float2(-uTime * 0.20 + warpA * 1.22, uTime * 0.18 - warpA * 1.05));
    float cloudDensity = clamp(warpA * 0.56 + warpB * 0.54, 0.0, 1.0);

    // 3-Stage Radial Depth + Dark Contrast Under-Rim:
    // Stage 1: Tight inner vortex (0.0r .. 0.40r) + luminous inner collar (0.34r .. 0.46r)
    // Stage 2: Smooth swirl band (0.40r .. 0.84r)
    // Stage 3: Soft outer falloff rim (0.84r .. 1.12r) over dark #02040A contrast under-rim (0.84r .. 1.18r)
    float perturbedInner = r + (warpB - 0.5) * 0.075;
    float perturbedMid = r + (warpA - 0.5) * 0.090;
    float perturbedOuter = r + (warpA - 0.5) * 0.095 + (warpB - 0.5) * 0.045;

    float innerVortexMask = 1.0 - smoothstep(0.26, 0.44, perturbedInner);
    float innerCollar = smoothstep(0.28, 0.38, perturbedInner) * (1.0 - smoothstep(0.40, 0.54, perturbedInner));
    float midSwirlBand = smoothstep(0.34, 0.48, perturbedInner) * (1.0 - smoothstep(0.76, 0.90, perturbedMid));
    float outerFalloffRim = smoothstep(0.74, 0.88, perturbedOuter) * (1.0 - smoothstep(0.96, 1.14, perturbedOuter));
    float darkUnderRim = smoothstep(0.78, 0.92, r) * (1.0 - smoothstep(1.02, 1.20, r)) * 0.52;

    // Calm seizure-safe palette modulation strictly within this Rift's fixed 4-stop range
    float paletteShift = 0.5 + 0.5 * sin(uTime * 0.85 + warpA * 3.8 - r * 2.0);
    float ridge = clamp(1.0 - abs(warpA - warpB) * 2.5, 0.0, 1.0);
    float swirlFilament = pow(ridge, 2.2) * midSwirlBand;

    float3 darkBackdrop = float3(0.008, 0.016, 0.039);
    float3 abyssThroat = mix(float3(0.0, 0.0, 0.0), darkBackdrop, smoothstep(0.0, 0.40, r));
    float3 lowSwirl = mix(uDeepRGB, uMidRGB, clamp(cloudDensity * 0.82 + paletteShift * 0.28, 0.0, 1.0));
    float3 highSwirl = mix(uMidRGB, uBrightRGB, clamp(paletteShift * 0.58 + cloudDensity * 0.46, 0.0, 1.0));
    float3 swirlRGB = mix(lowSwirl, highSwirl, smoothstep(0.30, 0.82, cloudDensity));
    swirlRGB = mix(swirlRGB, uCoreRGB, clamp((swirlFilament * 0.44 + innerCollar * 0.48) * glow, 0.0, 0.78));
    float3 outerRimRGB = mix(uDeepRGB * 0.82, uMidRGB, 0.42 + 0.34 * cloudDensity);

    float midWeight = clamp(midSwirlBand * (0.44 + 0.64 * cloudDensity) * (0.82 + 0.20 * glow), 0.0, 1.0);
    float outerWeight = clamp(outerFalloffRim * (0.34 + 0.42 * cloudDensity), 0.0, 0.62);
    float collarWeight = clamp(innerCollar * (0.42 + 0.38 * cloudDensity), 0.0, 0.82);

    float3 bodyRGB = mix(darkBackdrop, outerRimRGB, clamp(outerWeight * 1.25, 0.0, 1.0));
    bodyRGB = mix(bodyRGB, swirlRGB, clamp(midWeight + collarWeight * 0.85, 0.0, 1.0));
    float3 finalRGB = mix(bodyRGB, abyssThroat, innerVortexMask);

    float throatAlpha = innerVortexMask * 0.95;
    float swirlAlpha = midSwirlBand * (0.34 + 0.58 * cloudDensity + swirlFilament * 0.18) + collarWeight * 0.42;
    float outerAlpha = max(darkUnderRim, outerWeight * 0.76);
    float alpha = clamp(max(max(throatAlpha, swirlAlpha), outerAlpha) * uOpacity, 0.0, 0.96);
    return half4(half3(finalRGB * alpha), half(alpha));
  }
  """

private const val PBR_RELIGHT_AGSL =
  """
  uniform shader uAlbedo;
  uniform shader uNormalSpec;
  uniform float2 uSpriteSize;
  uniform float2 uLight1LocalXY;
  uniform float3 uLight1RGB;
  uniform float uLight1Intensity;
  uniform float2 uLight2LocalXY;
  uniform float3 uLight2RGB;
  uniform float uLight2Intensity;
  uniform float uRimDepth;

  float3 evalRelightLobe(
    float2 localPos,
    float3 N,
    float3 baseRGB,
    float specMask,
    float2 lightLocalXY,
    float3 lightRGB,
    float intensity,
    float rimScale
  ) {
    if (intensity <= 0.005) {
      return float3(0.0);
    }
    float2 deltaXY = lightLocalXY - localPos;
    float distLocal = length(deltaXY);
    float intraFalloff = 1.0 / (1.0 + 0.14 * min(distLocal, 2.8) * min(distLocal, 2.8));
    float2 clampedXY = (distLocal > 2.6) ? (deltaXY * (2.6 / max(distLocal, 0.0001))) : deltaXY;
    float3 L = normalize(float3(clampedXY.x, clampedXY.y, 0.72));
    float3 H = normalize(L + float3(0.0, 0.0, 1.0));

    float ndotl = max(dot(N, L), 0.0);
    float ndoth = max(dot(N, H), 0.0);

    float2 nHoriz = float2(N.x, N.y);
    float nHorizLen = length(nHoriz);
    float2 nDir2D = (nHorizLen > 0.001) ? (nHoriz / nHorizLen) : float2(0.0);
    float lightLen2D = length(clampedXY);
    float2 lDir2D = (lightLen2D > 0.001) ? (clampedXY / lightLen2D) : float2(0.0);
    float facingRim = max(dot(nDir2D, lDir2D), 0.0);
    float fresnelEdge = pow(clamp(1.0 - N.z, 0.0, 1.0), 1.50) * (0.25 + 0.75 * facingRim);

    float diffTerm = ndotl * (0.24 + 0.18 * (1.0 - specMask));
    float specSharp = pow(ndoth, 34.0) * 0.72;
    float specBroad = pow(ndoth, 8.0) * 0.22;
    float specTerm = (specSharp + specBroad) * (0.24 + 0.82 * specMask);
    float rimTerm = fresnelEdge * (0.36 + 0.42 * specMask) * rimScale;

    float3 metalTint = mix(lightRGB, lightRGB * (0.52 + 0.68 * baseRGB), 0.34 * specMask);
    return (baseRGB * lightRGB * diffTerm + metalTint * (specTerm + rimTerm)) * (intensity * intraFalloff);
  }

  half4 main(float2 fragCoord) {
    half4 albedoSample = uAlbedo.eval(fragCoord);
    float a = float(albedoSample.a);
    if (a < 0.015) {
      return half4(0.0);
    }
    float3 baseRGB = float3(albedoSample.rgb) / max(a, 0.015);
    half4 nsSample = uNormalSpec.eval(fragCoord);

    float rimScale = clamp(uRimDepth, 0.25, 2.25);
    float2 rawXY = (float2(nsSample.rg) * 2.0 - 1.0) * rimScale;
    float xySq = min(0.92, dot(rawXY, rawXY));
    float nz = sqrt(max(0.08, 1.0 - xySq));
    float3 N = normalize(float3(rawXY.x, rawXY.y, nz));
    float specMask = clamp(float(nsSample.b), 0.0, 1.0);

    float2 halfSize = max(uSpriteSize * 0.5, float2(1.0));
    float2 localPos = (fragCoord - halfSize) / halfSize;

    // Subtle directional relief & seam-cavity depth so bevels read crisply without washing out base hull contrast
    float2 d1 = uLight1LocalXY - localPos;
    float3 keyDir = normalize(float3(d1.x, d1.y, 0.78));
    float keySlope = dot(N, keyDir);
    float reliefDepth = clamp(0.88 + (keySlope - 0.36) * 0.20, 0.80, 1.06);
    float seamCavity = mix(0.86, 1.0, clamp(nz * 0.62 + specMask * 0.52, 0.0, 1.0));
    float reliefScale = mix(1.0, reliefDepth * seamCavity, clamp((uLight1Intensity + uLight2Intensity) * 1.45, 0.0, 1.0));

    float3 c1 = evalRelightLobe(localPos, N, baseRGB, specMask, uLight1LocalXY, uLight1RGB, uLight1Intensity, rimScale);
    float3 c2 = evalRelightLobe(localPos, N, baseRGB, specMask, uLight2LocalXY, uLight2RGB, uLight2Intensity, rimScale);

    float3 litRGB = baseRGB * reliefScale + c1 + c2;
    float peak = max(litRGB.r, max(litRGB.g, litRGB.b));
    if (peak > 0.98) {
      float compressed = 0.98 + 0.02 * (1.0 - exp(-(peak - 0.98) * 3.0));
      litRGB *= (compressed / peak);
    }
    return half4(half3(litRGB * a), half(a));
  }
  """

class RelightableSpriteBundle(
  val albedoBitmap: Bitmap,
  val normalSpecBitmap: Bitmap,
  val albedoShader: BitmapShader,
  val normalSpecShader: BitmapShader,
  val playfieldVisualScaleMultiplier: Float = 1.0f,
  val shipId: Int = 0,
  val hullFootprintScaleMultiplier: Float = 1.0f,
)

data class AuthoredCoreSocket(
  val centerXFrac: Float,
  val centerYFrac: Float,
  val radiusFrac: Float,
)

object RiftSpriteBaker {
  /** Canonical playfield arena visual scale multiplier established by Pulsar (`shipId == 1`). */
  const val PULSAR_PLAYFIELD_VISUAL_SCALE: Float = 1.38f

  /** Reference effective opaque hull span fraction of Pulsar (`ship_pulsar_3d`) inside `256x256`. */
  const val PULSAR_REFERENCE_HULL_SPAN_FRAC: Float = 0.9035f

  private val ALL_AUTHORED_SHIP_IDS = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)
  private val PULSAR_CORE_SOCKET = AuthoredCoreSocket(0.425f, 0.500f, 0.098f)
  private val QUASAR_CORE_SOCKET = AuthoredCoreSocket(0.369f, 0.502f, 0.092f)
  private val RAW_QUASAR_CORE_SOCKET = AuthoredCoreSocket(0.399f, 0.402f, 0.088f)
  private val ORION_CORE_SOCKET = AuthoredCoreSocket(0.440f, 0.500f, 0.102f)
  private val UMBRA_CORE_SOCKET = AuthoredCoreSocket(0.395f, 0.500f, 0.104f)
  private val SOLARIS_CORE_SOCKET = AuthoredCoreSocket(0.490f, 0.500f, 0.120f)
  private val MANTA_CORE_SOCKET = AuthoredCoreSocket(0.500f, 0.500f, 0.114f)
  private val ECLIPSE_CORE_SOCKET = AuthoredCoreSocket(0.425f, 0.500f, 0.098f)
  private val RIFT_FRAME_CORE_SOCKET = AuthoredCoreSocket(0.445f, 0.500f, 0.100f)
  private val DEFAULT_PULSAR_CORE_SOCKET = PULSAR_CORE_SOCKET

  /**
   * Returns the per-ship playfield scale compensation applied by [drawNormalMappedSprite] and live
   * playfield hull FX so all 8 cosmic ships (`1, 4, 5, 6, 7, 8, 9, 10` — both player and bots)
   * render on the playfield at Pulsar's (`shipId == 1`) exact visual scale (`1.38x`) while keeping
   * combat hitboxes identical and center-based.
   */
  fun playfieldVisualScaleCompensationForShip(shipId: Int): Float {
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    return if (normalizedShip == 1) 1.0f else PULSAR_PLAYFIELD_VISUAL_SCALE
  }

  /**
   * Returns the unified effective playfield visual scale multiplier for [shipId] (combining the
   * caller's Pulsar playfield factor with [playfieldVisualScaleCompensationForShip]), matching
   * [PULSAR_PLAYFIELD_VISUAL_SCALE] (`1.38f`) identically across all 8 ships.
   */
  fun effectivePlayfieldVisualScaleForShip(shipId: Int): Float {
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    val callerBaseScale = if (normalizedShip == 1) PULSAR_PLAYFIELD_VISUAL_SCALE else 1.0f
    return callerBaseScale * playfieldVisualScaleCompensationForShip(normalizedShip)
  }

  /**
   * Returns a uniform `1.0f` non-inflating footprint multiplier across all 8 ships so Quasar and
   * every other hull render at Pulsar's exact playfield scale without oversizing while keeping
   * identical center-based combat hitboxes (O(1), zero per-frame allocations).
   */
  fun hullFootprintNormalizationForShip(@Suppress("UNUSED_PARAMETER") shipId: Int): Float = 1.0f

  const val PREF_ACTIVE_SHIP_ART_SET = "rift_active_ship_art_set"
  private val cacheLock = Any()
  private val bakerStartElapsedNanos: Long = SystemClock.elapsedRealtimeNanos()
  private val trimmedShipSpriteCache = mutableMapOf<Int, Bitmap>()
  private val authoredShipLayer1BaseCache = mutableMapOf<Int, Bitmap>()
  private val authoredShipLayer2FluxCache = mutableMapOf<Long, Bitmap>()
  private val authoredShipOutlineLayerCache = mutableMapOf<Int, Bitmap>()
  private val authoredShipArmorLayerCache = mutableMapOf<Int, Bitmap>()
  private val authoredShipCompositeBaseCache = mutableMapOf<Int, Bitmap>()
  private val authoredShipLayer3GlowCache = mutableMapOf<Long, Bitmap>()
  private val authoredShipLayer3CoreFxCache = mutableMapOf<Int, Bitmap>()
  private val authoredShipCoreSocketCache = mutableMapOf<Int, AuthoredCoreSocket>()
  private val spaceObstacleBitmapCache = mutableMapOf<Int, Bitmap>()
  private val nexusHubModuleEmblemCache = mutableMapOf<String, Bitmap>()
  private val brawl3dMenuIconCache = HashMap<String, Bitmap>()
  @Volatile private var hubAssetContext: Context? = null
  private val hub3dAssetCache = HashMap<String, Bitmap>()
  private val hubAuthoredDrawablePresent = HashMap<String, Boolean>()
  private val drawableResIdCache = HashMap<String, Int>()
  private val customBuffIconCache = mutableMapOf<Int, Bitmap>()
  private val primaryWeaponIconCache = mutableMapOf<String, Bitmap>()
  private val secondaryAbilityIconCache = mutableMapOf<String, Bitmap>()
  private var arenaParallaxDeepLoaded: Boolean = false
  private var arenaParallaxDeepBitmap: Bitmap? = null

  private val sharedRiftFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val sharedRiftStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }
  private val volumetricRiftShaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val volumetricRiftShaderPool: Array<Any?> =
    if (Build.VERSION.SDK_INT >= 33) {
      Array(12) { runCatching { RuntimeShader(VOLUMETRIC_RIFT_AGSL) }.getOrNull() }
    } else {
      emptyArray()
    }
  private var volumetricRiftShaderCursor: Int = 0
  private val sharedCloudMatrix = Matrix()
  private val sharedRiftRibbonPath = Path()
  private val sharedRiftSpinePath = Path()
  private val sharedRiftArcRect = RectF()
  private val sharedPlumePath = Path()
  private val sharedCrystalPath = Path()
  private val sharedFilamentPath = Path()
  private val sharedBoltPath = Path()
  private val sharedPrimaryLightningPath = Path()
  private val sharedForkLightningPath = Path()
  private val sharedStormCloudPath = Path()
  private val sharedLightningPtsX = FloatArray(16)
  private val sharedLightningPtsY = FloatArray(16)
  private val sharedCollarStops = IntArray(5)
  private val sharedCollarPositions = floatArrayOf(0f, 0.28f, 0.48f, 0.74f, 1f)

  private val unitAbyssalVoidShader =
    RadialGradient(
      0f,
      0f,
      1f,
      intArrayOf(
        Color.argb(252, 0, 0, 0),
        Color.argb(242, 2, 4, 10),
        Color.argb(136, 2, 4, 10),
        Color.argb(0, 2, 4, 10),
      ),
      floatArrayOf(0f, 0.52f, 0.80f, 1f),
      Shader.TileMode.CLAMP,
    )
  private val unitDarkUnderRimShader =
    RadialGradient(
      0f,
      0f,
      1f,
      intArrayOf(
        Color.argb(0, 2, 4, 10),
        Color.argb(24, 2, 4, 10),
        Color.argb(148, 2, 4, 10),
        Color.argb(114, 2, 4, 10),
        Color.argb(0, 2, 4, 10),
      ),
      floatArrayOf(0f, 0.54f, 0.78f, 0.90f, 1f),
      Shader.TileMode.CLAMP,
    )
  private val unitCloudPuffShaderCache = HashMap<Int, RadialGradient>(32)

  /** Monotonic elapsed seconds driven by [SystemClock.elapsedRealtimeNanos] for calm lockstep VFX. */
  fun currentBakerMonotonicTimeSec(): Float =
    ((SystemClock.elapsedRealtimeNanos() - bakerStartElapsedNanos).coerceAtLeast(0L)) * 1e-9f

  /**
   * Zero-allocation pure helper computing the 3-stage radial Rift profile + dark contrast under-rim:
   * `outWeights[0]` = tight inner vortex (`0.0r .. 0.40r`),
   * `outWeights[1]` = smooth mid-band swirl (`0.40r .. 0.84r`),
   * `outWeights[2]` = soft outer falloff rim (`0.84r .. 1.12r`),
   * `outWeights[3]` = dark `#02040A` contrast under-rim (`0.78r .. 1.20r`).
   */
  fun computeRiftRadialLayerWeights(normRadius: Float, outWeights: FloatArray) {
    if (outWeights.size < 4) return
    if (!normRadius.isFinite() || normRadius < 0f) {
      outWeights[0] = 0f
      outWeights[1] = 0f
      outWeights[2] = 0f
      outWeights[3] = 0f
      return
    }
    fun smoothStep(edge0: Float, edge1: Float, x: Float): Float {
      val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
      return t * t * (3f - 2f * t)
    }
    val innerVortex = 1f - smoothStep(0.26f, 0.44f, normRadius)
    val midSwirl = smoothStep(0.34f, 0.48f, normRadius) * (1f - smoothStep(0.76f, 0.90f, normRadius))
    val outerFalloff = smoothStep(0.74f, 0.88f, normRadius) * (1f - smoothStep(0.96f, 1.14f, normRadius))
    val darkUnderRim = smoothStep(0.78f, 0.92f, normRadius) * (1f - smoothStep(1.02f, 1.20f, normRadius)) * 0.52f
    outWeights[0] = innerVortex.coerceIn(0f, 1f)
    outWeights[1] = midSwirl.coerceIn(0f, 1f)
    outWeights[2] = outerFalloff.coerceIn(0f, 1f)
    outWeights[3] = darkUnderRim.coerceIn(0f, 1f)
  }

  private fun getUnitCloudPuffShader(rgbColor: Int): RadialGradient {
    val key = rgbColor and 0x00FFFFFF
    unitCloudPuffShaderCache[key]?.let { return it }
    val r = (key shr 16) and 0xFF
    val g = (key shr 8) and 0xFF
    val b = key and 0xFF
    val created =
      RadialGradient(
        0f,
        0f,
        1f,
        intArrayOf(
          Color.argb(224, r, g, b),
          Color.argb(138, r, g, b),
          Color.argb(42, r, g, b),
          Color.argb(0, r, g, b),
        ),
        floatArrayOf(0f, 0.38f, 0.72f, 1f),
        Shader.TileMode.CLAMP,
      )
    if (unitCloudPuffShaderCache.size < 64) {
      unitCloudPuffShaderCache[key] = created
    }
    return created
  }

  private val stationHoloArcRect = RectF()
  private val stationHoloBandPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  private val dysonLetterPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
    }
  private val sharedCosmeticFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val sharedCosmeticStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }
  private val sharedCosmeticArcRect = RectF()
  private val sharedCosmeticPath = Path()

  // Pre-allocated 2.5D Normal-Spec Relighting caches, 160-slot AGSL pool & API 24-32 fallback state
  private val shipRelightBundleCache = mutableMapOf<Int, RelightableSpriteBundle>()
  private val obstacleRelightBundleCache = mutableMapOf<Int, RelightableSpriteBundle>()
  private var stationRelightBundle: RelightableSpriteBundle? = null
  private var supplyPodRelightBundle: RelightableSpriteBundle? = null
  private val pbrRelightShaderPool: Array<Any?> =
    if (Build.VERSION.SDK_INT >= 33) {
      Array(160) { runCatching { RuntimeShader(PBR_RELIGHT_AGSL) }.getOrNull() }
    } else {
      emptyArray()
    }
  private var pbrRelightShaderCursor: Int = 0
  private var lastRelightFrameResetUptimeMs: Long = -1L
  private val pbrRelightShaderPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { style = Paint.Style.FILL }
  private val pbrFallbackBasePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val pbrFallbackAddPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
    }
  private val pbrFallbackShaderMatrix = Matrix()
  private val pbrSpriteDstRect = RectF()
  private val unitSpecularFallbackShaderCache = HashMap<Int, RadialGradient>(64)

  private fun getUnitSpecularFallbackShader(rgbColor: Int): RadialGradient {
    val qR = ((rgbColor ushr 16) and 0xFF) ushr 4
    val qG = ((rgbColor ushr 8) and 0xFF) ushr 4
    val qB = (rgbColor and 0xFF) ushr 4
    val qKey = (qR shl 8) or (qG shl 4) or qB
    unitSpecularFallbackShaderCache[qKey]?.let { return it }
    val r = (qR * 17).coerceIn(0, 255)
    val g = (qG * 17).coerceIn(0, 255)
    val b = (qB * 17).coerceIn(0, 255)
    val hr = min(255, r + ((255 - r) * 35) / 100)
    val hg = min(255, g + ((255 - g) * 35) / 100)
    val hb = min(255, b + ((255 - b) * 35) / 100)
    val created =
      RadialGradient(
        0f,
        0f,
        1f,
        intArrayOf(
          Color.argb(230, hr, hg, hb),
          Color.argb(136, r, g, b),
          Color.argb(44, r, g, b),
          Color.argb(0, r, g, b),
        ),
        floatArrayOf(0f, 0.36f, 0.72f, 1f),
        Shader.TileMode.CLAMP,
      )
    if (unitSpecularFallbackShaderCache.size < 96) {
      unitSpecularFallbackShaderCache[qKey] = created
    }
    return created
  }

  var spriteVisualRevision: Int by mutableIntStateOf(1)
    private set
  @Volatile
  var activeShipArtSet: Int = 1 // Standardized single canonical 8-ship set (procedural fallback strictly for Low Graphics / absent drawable)
    set(@Suppress("UNUSED_PARAMETER") value) {
      // Alternate ship art sets are removed; always keep the single canonical 8-ship set active.
      field = 1
    }
  var activeHullTrimStyle: Int = 0 // 0=Standard, 1=Obsidian Ice-Cyan, 2=Sovereign Solar Gold, 3=Rift Singularity Violet, 4=Crimson Forge, 5=Cryo-Titanium
    set(value) {
      val clamped = value.coerceIn(0, 5)
      if (field != clamped) {
        field = clamped
        synchronized(cacheLock) {
          trimmedShipSpriteCache.clear()
          authoredShipLayer1BaseCache.clear()
          authoredShipLayer2FluxCache.clear()
          authoredShipOutlineLayerCache.clear()
          authoredShipArmorLayerCache.clear()
          authoredShipCompositeBaseCache.clear()
          authoredShipLayer3GlowCache.clear()
          authoredShipLayer3CoreFxCache.clear()
          authoredShipCoreSocketCache.clear()
          shipRelightBundleCache.clear()
        }
        customShip9Version++
        spriteVisualRevision++
      }
    }
  var customShip9Version: Int by mutableIntStateOf(1)
    private set

  val alliedShipBitmaps: Map<Int, Bitmap>
  val hostileShipBitmaps: Map<Int, Bitmap>
  val buffIconBitmaps: Map<Int, Bitmap>
  var riftAnomalyIconBitmaps: Map<String, Bitmap>
    private set
  var fluxIconBitmap: Bitmap
    private set
  var resonanceIconBitmap: Bitmap
    private set
  var riftShardIconBitmap: Bitmap
    private set
  var safeZoneStationBitmap: Bitmap
  var supplyPodFrameBitmap: Bitmap
    private set

  var wallTileBitmap: Bitmap
    private set
  val hazardBorderBitmap: Bitmap
  var wallShader: BitmapShader
    private set
  val hazardShader: BitmapShader

  // Pre-rendered offscreen radial glow & feathered deep-space stamps (Zero shadowBlur in render loop)
  val cyanGlowStamp: Bitmap
  val amberGlowStamp: Bitmap
  val crimsonGlowStamp: Bitmap
  val emeraldGlowStamp: Bitmap
  val nebulaCyanStamp: Bitmap
  val nebulaIndigoStamp: Bitmap
  val nebulaVioletStamp: Bitmap
  val spiralGalaxyStamp: Bitmap
  val distantCelestialMoonStamp: Bitmap

  var customShip9AlliedBitmap: Bitmap
    private set
  var customShip9HostileBitmap: Bitmap
    private set
  private var lastCustomShip9Recipe: CustomHullVisualRecipe? = null
  @Volatile private var tacticalTargetHullBitmap: Bitmap? = null
  @Volatile var lowGraphicsMode: Boolean = false
    private set

  init {
    // Pre-warm fixed Rift palette cloud-puff shaders before baking Rift icons
    intArrayOf(
      0x991B1B, 0xEF4444, 0xEC4899, 0xFFE4E6,
      0x0369A1, 0x0EA5E9, 0x7DD3FC, 0xF0F9FF,
      0x3730A3, 0x7C3AED, 0xA855F7, 0xF3E8FF,
      0x0F766E, 0x06B6D4, 0x00F5D4, 0xCCFBF1,
      0x38BDF8, 0xFACC15, 0xF43F5E,
      0x14082E, 0xFBCFE8, 0x78350F, 0x14B8A6, 0xBEF264, 0xFEF08A,
      0x334155, 0x9333EA, 0x67E8F9, 0xE0F2FE,
    ).forEach { getUnitCloudPuffShader(it) }

    fluxIconBitmap = bake3dFluxReactorIcon(64)
    resonanceIconBitmap = bake3dResonanceCrestIcon(64)
    riftShardIconBitmap = bake3dRiftShardIcon(64)
    safeZoneStationBitmap = bakeSafeZoneNexusStationBitmap(384)
    supplyPodFrameBitmap = bakeSupplyPodFrameBitmap(160)

    wallTileBitmap = bakeWallTile()
    hazardBorderBitmap = bakeHazardBorderTile()
    wallShader = BitmapShader(wallTileBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    hazardShader = BitmapShader(hazardBorderBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)

    cyanGlowStamp = createPreRenderedGlow(48, Color.parseColor("#38BDF8"))
    amberGlowStamp = createPreRenderedGlow(48, Color.parseColor("#F59E0B"))
    crimsonGlowStamp = createPreRenderedGlow(48, Color.parseColor("#EF4444"))
    emeraldGlowStamp = createPreRenderedGlow(48, Color.parseColor("#10B981"))
    nebulaCyanStamp = bakeFeatheredNebulaStamp(256, Color.rgb(8, 51, 68), Color.rgb(14, 116, 144), 52, seed = 1)
    nebulaIndigoStamp = bakeFeatheredNebulaStamp(256, Color.rgb(30, 27, 75), Color.rgb(49, 46, 129), 58, seed = 2)
    nebulaVioletStamp = bakeFeatheredNebulaStamp(256, Color.rgb(59, 7, 100), Color.rgb(107, 33, 168), 50, seed = 3)
    spiralGalaxyStamp = bakeDistantSpiralGalaxyStamp(256)
    distantCelestialMoonStamp = bakeDistantCelestialMoonStamp(192)

    val allied = mutableMapOf<Int, Bitmap>()
    val hostile = mutableMapOf<Int, Bitmap>()
    for (spec in RiftCodex.SHIPS) {
      allied[spec.id] = bakeShipBitmap(spec, 256, isAllied = true)
      hostile[spec.id] = bakeShipBitmap(spec, 256, isAllied = false)
    }
    alliedShipBitmaps = allied
    hostileShipBitmaps = hostile

    val initialRecipe = RiftCodex.activeCustomShipSlot.visualRecipe
    lastCustomShip9Recipe = initialRecipe
    customShip9AlliedBitmap = bakeCustomShip9Bitmap(initialRecipe, 256, isAllied = true, hullTrimStyle = 0)
    customShip9HostileBitmap = bakeCustomShip9Bitmap(initialRecipe, 256, isAllied = false, hullTrimStyle = 0)

    val buffs = mutableMapOf<Int, Bitmap>()
    for (buffType in 0..19) {
      buffs[buffType] = bakeBuffIconBitmap(buffType, 68)
    }
    buffs[-10] = bakeBuffIconBitmap(-10, 68) // Speed Overcharge
    buffs[-11] = bakeBuffIconBitmap(-11, 68) // Thrust Overcharge
    buffs[-12] = bakeBuffIconBitmap(-12, 68) // Reactor Overcharge
    buffs[-13] = bakeBuffIconBitmap(-13, 68) // Turn Radius Overcharge
    buffs[-14] = bakeBuffIconBitmap(-14, 68) // Max Flux Overcharge
    buffIconBitmaps = buffs

    riftAnomalyIconBitmaps = buildRiftAnomalyIconMap()
    prebakeWeaponEmblemCachesLocked()
  }

  private fun prebakeWeaponEmblemCachesLocked() {
    primaryWeaponIconCache.clear()
    secondaryAbilityIconCache.clear()
    val primaries =
      listOf(
        "LIGHT_PULSE",
        "NANITES",
        "TWIN_SCATTER",
        "ANGLED_PULSE",
        "QUAD_PULSE",
        "HEAVY_PLASMA",
        "TRI_PRISM",
        "SNIPER_RAIL",
        "PARALLEL_AUTOCANNON",
      )
    for (priId in primaries) {
      val drawableCandidates =
        if (priId == "NANITES") {
          listOf("wpn_nanites_3d", "wpn_nanites", "wpn_ion_needler_3d", "wpn_ion_needler")
        } else {
          listOf("wpn_${priId.lowercase()}_3d", "wpn_${priId.lowercase()}")
        }
      primaryWeaponIconCache[priId] =
        (if (!lowGraphicsMode) {
          tryDecodeAuthoredDrawable(drawableCandidates, 128)
        } else {
          null
        }) ?: bakePrimaryWeaponIconBitmap(priId, 68)
    }
    val customSecondaries =
      listOf(
        "NONE",
        "PHASE_DASH",
        "MINE",
        "BOUNCE",
        "PROX",
        "CLUSTER",
        "CLOAK_EMP",
        "SIEGE",
        "INTERDICTOR_DOME",
        "NATIVE_MULTI",
        "FLUX_REGEN_AOE",
      )
    for (secId in customSecondaries) {
      val authored =
        if (!lowGraphicsMode) {
          tryDecodeAuthoredDrawable(
            listOf("wpn_${secId.lowercase()}_3d", "wpn_${secId.lowercase()}"),
            128,
          )
        } else {
          null
        }
      secondaryAbilityIconCache[secId] =
        authored
          ?: when (secId) {
            "NATIVE_MULTI" -> buffIconBitmaps[8] ?: bakeSecondaryAbilityIconBitmap(secId, 68)
            "FLUX_REGEN_AOE" -> buffIconBitmaps[17] ?: bakeSecondaryAbilityIconBitmap(secId, 68)
            else -> bakeSecondaryAbilityIconBitmap(secId, 68)
          }
    }
  }

  private fun buildRiftAnomalyIconMap(): Map<String, Bitmap> =
    mapOf(
      "plasma_rift" to bakeRiftAnomalyIconBitmap("plasma_rift", 96),
      "repulsor_rift" to bakeRiftAnomalyIconBitmap("repulsor_rift", 96),
      "gravity_rift" to bakeRiftAnomalyIconBitmap("gravity_rift", 96),
      "phase_rift" to bakeRiftAnomalyIconBitmap("phase_rift", 96),
      "phase_rift_pair" to bakeRiftAnomalyIconBitmap("phase_rift", 96),
      "chrono_rift" to bakeRiftAnomalyIconBitmap("chrono_rift", 96),
      "unstable_rift" to bakeRiftAnomalyIconBitmap("unstable_rift", 96),
    )

  /**
   * Re-bakes or invalidates cached sprites immediately when any `ForgeElementTarget` recipe is
   * edited in `NEXUS FORGE`.
   */
  fun invalidateVisualTarget(target: ForgeElementTarget) {
    synchronized(cacheLock) {
      when (target) {
        ForgeElementTarget.OBSTACLE_ORBITAL_STATION,
        ForgeElementTarget.OBSTACLE_ASTEROID_STATION,
        ForgeElementTarget.OBSTACLE_SPACE_ASTEROID,
        ForgeElementTarget.OBSTACLE_FLOATING_DEBRIS,
        ForgeElementTarget.PLACED_STASIS_BARRIER -> {
          spaceObstacleBitmapCache.clear()
          obstacleRelightBundleCache.clear()
        }
        ForgeElementTarget.SAFE_ZONE_WALL,
        ForgeElementTarget.SAFE_ZONE_PAD -> {
          wallTileBitmap = bakeWallTile()
          wallShader = BitmapShader(wallTileBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
          safeZoneStationBitmap = bakeSafeZoneNexusStationBitmap(384)
          stationRelightBundle = null
        }
        ForgeElementTarget.CURRENCY_FLUX_ICON -> {
          fluxIconBitmap = bake3dFluxReactorIcon(64)
        }
        ForgeElementTarget.CURRENCY_SHARD_ICON -> {
          riftShardIconBitmap = bake3dRiftShardIcon(64)
        }
        ForgeElementTarget.RIFT_PLASMA,
        ForgeElementTarget.RIFT_REPULSOR,
        ForgeElementTarget.RIFT_GRAVITY,
        ForgeElementTarget.RIFT_PHASE_PAIR -> {
          riftAnomalyIconBitmaps = buildRiftAnomalyIconMap()
        }
        ForgeElementTarget.SUPPLY_CRATE -> {
          supplyPodFrameBitmap = bakeSupplyPodFrameBitmap(160)
          supplyPodRelightBundle = null
        }
        else -> Unit
      }
      nexusHubModuleEmblemCache.clear()
      brawl3dMenuIconCache.clear()
      hub3dAssetCache.clear()
      hubAuthoredDrawablePresent.clear()
      drawableResIdCache.clear()
      trimmedShipSpriteCache.clear()
      authoredShipLayer1BaseCache.clear()
      authoredShipLayer2FluxCache.clear()
      authoredShipOutlineLayerCache.clear()
      authoredShipArmorLayerCache.clear()
      authoredShipCompositeBaseCache.clear()
      authoredShipLayer3GlowCache.clear()
      authoredShipLayer3CoreFxCache.clear()
      authoredShipCoreSocketCache.clear()
      shipRelightBundleCache.clear()
      spriteVisualRevision++
    }
  }

  fun invalidateAllVisualTargets() {
    synchronized(cacheLock) {
      spaceObstacleBitmapCache.clear()
      obstacleRelightBundleCache.clear()
      nexusHubModuleEmblemCache.clear()
      brawl3dMenuIconCache.clear()
      hub3dAssetCache.clear()
      hubAuthoredDrawablePresent.clear()
      drawableResIdCache.clear()
      customBuffIconCache.clear()
      wallTileBitmap = bakeWallTile()
      wallShader = BitmapShader(wallTileBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
      safeZoneStationBitmap = bakeSafeZoneNexusStationBitmap(384)
      stationRelightBundle = null
      supplyPodFrameBitmap = bakeSupplyPodFrameBitmap(160)
      supplyPodRelightBundle = null
      fluxIconBitmap = bake3dFluxReactorIcon(64)
      resonanceIconBitmap = bake3dResonanceCrestIcon(64)
      riftShardIconBitmap = bake3dRiftShardIcon(64)
      riftAnomalyIconBitmaps = buildRiftAnomalyIconMap()
      trimmedShipSpriteCache.clear()
      authoredShipLayer1BaseCache.clear()
      authoredShipLayer2FluxCache.clear()
      authoredShipOutlineLayerCache.clear()
      authoredShipArmorLayerCache.clear()
      authoredShipCompositeBaseCache.clear()
      authoredShipLayer3GlowCache.clear()
      authoredShipLayer3CoreFxCache.clear()
      authoredShipCoreSocketCache.clear()
      shipRelightBundleCache.clear()
      tacticalTargetHullBitmap = null
      clearArenaParallaxBgCacheLocked()
      prebakeWeaponEmblemCachesLocked()
      customShip9Version++
      spriteVisualRevision++
    }
  }

  fun rebuildAllForgeSprites() = invalidateAllVisualTargets()

  fun setLowGraphicsModeEnabled(enabled: Boolean) {
    lowGraphicsMode = enabled
    synchronized(cacheLock) {
      trimmedShipSpriteCache.clear()
      authoredShipLayer1BaseCache.clear()
      authoredShipLayer2FluxCache.clear()
      authoredShipOutlineLayerCache.clear()
      authoredShipArmorLayerCache.clear()
      authoredShipCompositeBaseCache.clear()
      authoredShipLayer3GlowCache.clear()
      authoredShipLayer3CoreFxCache.clear()
      authoredShipCoreSocketCache.clear()
      shipRelightBundleCache.clear()
      spaceObstacleBitmapCache.clear()
      obstacleRelightBundleCache.clear()
      hub3dAssetCache.clear()
      hubAuthoredDrawablePresent.clear()
      drawableResIdCache.clear()
      customBuffIconCache.clear()
      brawl3dMenuIconCache.clear()
      primaryWeaponIconCache.clear()
      secondaryAbilityIconCache.clear()
      stationRelightBundle = null
      supplyPodRelightBundle = null
      clearArenaParallaxBgCacheLocked()
      resonanceIconBitmap = bake3dResonanceCrestIcon(64)
      riftShardIconBitmap = bake3dRiftShardIcon(64)
      safeZoneStationBitmap = bakeSafeZoneNexusStationBitmap(384)
      supplyPodFrameBitmap = bakeSupplyPodFrameBitmap(160)
      prebakeWeaponEmblemCachesLocked()
      customShip9Version++
      spriteVisualRevision++
    }
  }

  fun getTacticalTargetHullSprite(): Bitmap {
    tacticalTargetHullBitmap?.let { if (!it.isRecycled) return it }
    return synchronized(cacheLock) {
      tacticalTargetHullBitmap?.let { if (!it.isRecycled) return@synchronized it }
      val baked = bakeTacticalTargetHullBitmap(128)
      tacticalTargetHullBitmap = baked
      baked
    }
  }

  private fun bakeTacticalTargetHullBitmap(sizePx: Int = 128): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val s = sizePx / 128f
    val cy = sizePx * 0.5f

    // Soft dark drop contact shadow for 2.5D depth
    val shadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(120, 2, 6, 17)
      }
    c.drawOval(RectF(14f * s, 26f * s, 114f * s, 102f * s), shadowPaint)

    // Recessed twin rear thrusters with warm amber exhaust ports
    val thrusterHousingPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#0F172A")
      }
    val thrusterRimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.0f * s
        color = Color.parseColor("#475569")
      }
    val exhaustPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            12f * s,
            cy,
            28f * s,
            cy,
            intArrayOf(
              Color.parseColor("#FDE68A"),
              Color.parseColor("#F59E0B"),
              Color.parseColor("#92400E"),
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val topNozzle = RectF(16f * s, 41f * s, 32f * s, 56f * s)
    val botNozzle = RectF(16f * s, 72f * s, 32f * s, 87f * s)
    c.drawRoundRect(topNozzle, 3f * s, 3f * s, thrusterHousingPaint)
    c.drawRoundRect(botNozzle, 3f * s, 3f * s, thrusterHousingPaint)
    c.drawRoundRect(RectF(14f * s, 44f * s, 25f * s, 53f * s), 2.5f * s, 2.5f * s, exhaustPaint)
    c.drawRoundRect(RectF(14f * s, 75f * s, 25f * s, 84f * s), 2.5f * s, 2.5f * s, exhaustPaint)
    c.drawRoundRect(topNozzle, 3f * s, 3f * s, thrusterRimPaint)
    c.drawRoundRect(botNozzle, 3f * s, 3f * s, thrusterRimPaint)

    // Swept trapezoidal wing strakes (dark brushed gunmetal 5-stop metallic bevel)
    val wingPath =
      Path().apply {
        moveTo(26f * s, 34f * s)
        lineTo(52f * s, 14f * s)
        lineTo(80f * s, 20f * s)
        lineTo(94f * s, 44f * s)
        lineTo(94f * s, 84f * s)
        lineTo(80f * s, 108f * s)
        lineTo(52f * s, 114f * s)
        lineTo(26f * s, 94f * s)
        close()
      }
    val wingPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            26f * s,
            14f * s,
            94f * s,
            114f * s,
            intArrayOf(
              Color.parseColor("#0F172A"),
              Color.parseColor("#1E293B"),
              Color.parseColor("#334155"),
              Color.parseColor("#475569"),
              Color.parseColor("#1E293B"),
            ),
            floatArrayOf(0f, 0.25f, 0.50f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawPath(wingPath, wingPaint)

    // Main angular stock-fighter fuselage + blunt armored nose cone facing right (+X)
    val hullPath =
      Path().apply {
        moveTo(24f * s, 44f * s)
        lineTo(44f * s, 34f * s)
        lineTo(88f * s, 37f * s)
        lineTo(114f * s, 48f * s)
        lineTo(117f * s, 56f * s)
        lineTo(117f * s, 72f * s)
        lineTo(114f * s, 80f * s)
        lineTo(88f * s, 91f * s)
        lineTo(44f * s, 94f * s)
        lineTo(24f * s, 84f * s)
        close()
      }
    val hullPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            24f * s,
            34f * s,
            117f * s,
            94f * s,
            intArrayOf(
              Color.parseColor("#0F172A"),
              Color.parseColor("#1E293B"),
              Color.parseColor("#475569"),
              Color.parseColor("#334155"),
              Color.parseColor("#0F172A"),
            ),
            floatArrayOf(0f, 0.24f, 0.48f, 0.74f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawPath(hullPath, hullPaint)

    // Dorsal spine bevel plate
    val dorsalPath =
      Path().apply {
        moveTo(34f * s, 50f * s)
        lineTo(96f * s, 48f * s)
        lineTo(108f * s, 56f * s)
        lineTo(108f * s, 72f * s)
        lineTo(96f * s, 80f * s)
        lineTo(34f * s, 78f * s)
        close()
      }
    val dorsalPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            34f * s,
            48f * s,
            34f * s,
            80f * s,
            intArrayOf(
              Color.parseColor("#475569"),
              Color.parseColor("#334155"),
              Color.parseColor("#1E293B"),
            ),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawPath(dorsalPath, dorsalPaint)

    // High-contrast tactical amber-gold dorsal target stripe & calibration chevrons
    val amberFillPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#F59E0B")
      }
    val goldAccentPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.8f * s
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.MITER
        color = Color.parseColor("#FACC15")
      }
    // Center dorsal target stripe
    c.drawRect(RectF(40f * s, 60.5f * s, 102f * s, 67.5f * s), amberFillPaint)
    // Wing tactical calibration stripes
    c.drawLine(52f * s, 24f * s, 74f * s, 28f * s, goldAccentPaint)
    c.drawLine(52f * s, 104f * s, 74f * s, 100f * s, goldAccentPaint)
    // Forward calibration chevrons pointing +X
    val chevron1 =
      Path().apply {
        moveTo(76f * s, 50f * s)
        lineTo(86f * s, cy)
        lineTo(76f * s, 78f * s)
      }
    val chevron2 =
      Path().apply {
        moveTo(88f * s, 52f * s)
        lineTo(97f * s, cy)
        lineTo(88f * s, 76f * s)
      }
    c.drawPath(chevron1, goldAccentPaint)
    c.drawPath(chevron2, goldAccentPaint)

    // Dark recessed canopy slit & crisp panel seam lines
    val seamPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * s
        color = Color.parseColor("#090D16")
      }
    val edgeHighlightPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.4f * s
        color = Color.argb(180, 148, 163, 184)
      }
    c.drawPath(wingPath, seamPaint)
    c.drawPath(hullPath, edgeHighlightPaint)
    c.drawPath(dorsalPath, seamPaint)
    c.drawLine(56f * s, 35f * s, 56f * s, 93f * s, seamPaint)
    c.drawLine(86f * s, 38f * s, 86f * s, 90f * s, seamPaint)

    // Armored nose sensor visor
    val visorPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#FACC15")
      }
    c.drawRoundRect(RectF(103f * s, 56f * s, 113f * s, 72f * s), 2f * s, 2f * s, thrusterHousingPaint)
    c.drawRoundRect(RectF(106f * s, 59f * s, 112f * s, 69f * s), 1.5f * s, 1.5f * s, visorPaint)

    return bmp
  }

  /**
   * Prewarms heavy procedural sprites (all 224x224 Space Obstacle variants + normal maps, active hull
   * relight bundle, Safe-Zone Rift Station + Supply Pod relight bundles, and all 6 192x192 Rift Hub
   * metallic module emblems) on a background worker thread after Frame #1 commits, eliminating
   * main-thread SurfaceSyncGroup stalls.
   */
  fun prewarmStartupAssets(
    activeShipId: Int = 1,
    trimStyle: Int = 0,
    syndicateTag: String = "",
  ) {
    val clampedShip = activeShipId.coerceIn(1, 10)
    val clampedTrim = trimStyle.coerceIn(0, 5)
    if (clampedShip in 1..10) {
      getShipRelightBundle(clampedShip, isAllied = true, trimStyleOverride = clampedTrim)
    }
    getSafeZoneStationRelightBundle()
    getSupplyPodRelightBundle()
    val obstacleTypes =
      arrayOf(
        SpaceObstacleType.CRYSTAL_ASTEROID,
        SpaceObstacleType.ORBITAL_STATION,
        SpaceObstacleType.ASTEROID_STATION,
        SpaceObstacleType.FLOATING_DEBRIS,
      )
    for (type in obstacleTypes) {
      for (variant in 0..3) {
        getSpaceObstacleRelightBundle(type, variant)
      }
    }
    val hubModules = arrayOf("HANGAR", "CONDUIT", "FORGE", "COMMS", "CITADEL", "ARCHIVE")
    for (modKey in hubModules) {
      getNexusHubModuleEmblemBitmap(
        moduleKey = modKey,
        activeShipId = clampedShip,
        syndicateTag = syndicateTag,
        sizePx = 192,
      )
    }
    val hub3dMenuAssets =
      arrayOf(
        "HANGAR_PAD",
        "RESONANCE",
        "RESONANCE_CRYSTAL",
        "SUBSPACE_COMMS",
        "ACTIVE_RIFTS",
        "SHARD_STORE",
        "RIFT_SHARD_SINGLE",
        "OVERWATCH_OUTER",
        "OVERWATCH_INNER",
      )
    for (assetKey in hub3dMenuAssets) {
      val targetPx =
        when (assetKey) {
          "OVERWATCH_OUTER" -> 768
          "OVERWATCH_INNER" -> 512
          "RESONANCE_CRYSTAL" -> 128
          else -> 256
        }
      getHubMenu3dAssetBitmap(assetKey, targetPx)
    }
  }

  /**
   * Resets the 160-slot `PBR_RELIGHT_AGSL` `RuntimeShader` pool cursor at the start of a render frame.
   * When `forceReset` is false (e.g. inside multi-Canvas Compose screens), resets at most once every 6ms
   * so sibling Compose `Canvas` draw passes within the same VSync never overwrite active DisplayList uniforms.
   */
  fun beginFrameRelightPass(forceReset: Boolean = false) {
    val nowMs = SystemClock.uptimeMillis()
    if (forceReset || lastRelightFrameResetUptimeMs < 0L || (nowMs - lastRelightFrameResetUptimeMs) >= 6L) {
      pbrRelightShaderCursor = 0
      lastRelightFrameResetUptimeMs = nowMs
    }
  }

  /**
   * Generates a tangent-space normal + metallic specular map (`ARGB_8888`, `Alpha = 255` on every texel
   * to prevent Skia premultiplication clamping of `R`/`G`/`B`) from a baked 2.5D albedo sprite:
   * - `R`: `nx * 0.5 + 0.5` (`0..255`)
   * - `G`: `ny * 0.5 + 0.5` (`0..255`)
   * - `B`: Metallic specular mask (`0..255`, `0` where albedo alpha `< 8`)
   * - `A`: `255` (`0xFF`)
   */
  fun bakeNormalSpecMapFromAlbedo(
    albedo: Bitmap,
    bevelStrength: Float = 2.35f,
    baseSpec: Float = 0.58f,
  ): Bitmap {
    val w = albedo.width.coerceAtLeast(2)
    val h = albedo.height.coerceAtLeast(2)
    val total = w * h
    val pixels = IntArray(total)
    albedo.getPixels(pixels, 0, w, 0, 0, w, h)

    val alphaNorm = FloatArray(total)
    val lumaArr = FloatArray(total)
    val satArr = FloatArray(total)

    for (i in 0 until total) {
      val px = pixels[i]
      val a = (px ushr 24) and 0xFF
      if (a < 4) {
        alphaNorm[i] = 0f
        lumaArr[i] = 0f
        satArr[i] = 0f
      } else {
        val aF = a / 255f
        val r = ((px ushr 16) and 0xFF) / 255f
        val g = ((px ushr 8) and 0xFF) / 255f
        val b = (px and 0xFF) / 255f
        alphaNorm[i] = aF
        lumaArr[i] = 0.299f * r + 0.587f * g + 0.114f * b
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        satArr[i] = if (maxC > 0.01f) (maxC - minC) / maxC else 0f
      }
    }

    // Separable 7-tap silhouette bevel chamfer + 3-tap crisp rim chamfer
    val tempBlur = FloatArray(total)
    val wideChamfer = FloatArray(total)
    val tightChamfer = FloatArray(total)

    for (y in 0 until h) {
      val rowOff = y * w
      for (x in 0 until w) {
        val xm3 = max(0, x - 3)
        val xm2 = max(0, x - 2)
        val xm1 = max(0, x - 1)
        val xp1 = min(w - 1, x + 1)
        val xp2 = min(w - 1, x + 2)
        val xp3 = min(w - 1, x + 3)
        tempBlur[rowOff + x] =
          (alphaNorm[rowOff + xm3] +
            alphaNorm[rowOff + xm2] * 2f +
            alphaNorm[rowOff + xm1] * 3f +
            alphaNorm[rowOff + x] * 4f +
            alphaNorm[rowOff + xp1] * 3f +
            alphaNorm[rowOff + xp2] * 2f +
            alphaNorm[rowOff + xp3]) * 0.0625f
        tightChamfer[rowOff + x] =
          (alphaNorm[rowOff + xm1] + alphaNorm[rowOff + x] * 2f + alphaNorm[rowOff + xp1]) * 0.25f
      }
    }

    // Inward Chamfer 3x3 silhouette distance transform for convex carapace dome & multi-terrace tortoise-shell contours
    val distField = FloatArray(total)
    val infDist = (w + h).toFloat()
    for (i in 0 until total) {
      distField[i] = if (alphaNorm[i] >= 0.08f) infDist else 0f
    }
    for (y in 0 until h) {
      val rowOff = y * w
      val ym1Off = (y - 1) * w
      for (x in 0 until w) {
        val idx = rowOff + x
        var d = distField[idx]
        if (d <= 0f) continue
        if (x > 0) d = min(d, distField[idx - 1] + 1f)
        if (y > 0) {
          d = min(d, distField[ym1Off + x] + 1f)
          if (x > 0) d = min(d, distField[ym1Off + x - 1] + 1.4142f)
          if (x + 1 < w) d = min(d, distField[ym1Off + x + 1] + 1.4142f)
        }
        distField[idx] = d
      }
    }
    var maxDist = 4f
    for (y in h - 1 downTo 0) {
      val rowOff = y * w
      val yp1Off = (y + 1) * w
      for (x in w - 1 downTo 0) {
        val idx = rowOff + x
        var d = distField[idx]
        if (d <= 0f) continue
        if (x + 1 < w) d = min(d, distField[idx + 1] + 1f)
        if (y + 1 < h) {
          d = min(d, distField[yp1Off + x] + 1f)
          if (x > 0) d = min(d, distField[yp1Off + x - 1] + 1.4142f)
          if (x + 1 < w) d = min(d, distField[yp1Off + x + 1] + 1.4142f)
        }
        distField[idx] = d
        if (d > maxDist) maxDist = d
      }
    }
    val invMaxDist = 1f / maxDist

    val heightField = FloatArray(total)
    val darkSeamArr = FloatArray(total)
    for (y in 0 until h) {
      val ym3 = max(0, y - 3) * w
      val ym2 = max(0, y - 2) * w
      val ym1 = max(0, y - 1) * w
      val y0 = y * w
      val yp1 = min(h - 1, y + 1) * w
      val yp2 = min(h - 1, y + 2) * w
      val yp3 = min(h - 1, y + 3) * w
      for (x in 0 until w) {
        val wide =
          (tempBlur[ym3 + x] +
            tempBlur[ym2 + x] * 2f +
            tempBlur[ym1 + x] * 3f +
            tempBlur[y0 + x] * 4f +
            tempBlur[yp1 + x] * 3f +
            tempBlur[yp2 + x] * 2f +
            tempBlur[yp3 + x]) * 0.0625f
        val tight =
          (tightChamfer[ym1 + x] + tightChamfer[y0 + x] * 2f + tightChamfer[yp1 + x]) * 0.25f
        val idx = y0 + x
        wideChamfer[idx] = wide

        val aF = alphaNorm[idx]
        val dNorm = (distField[idx] * invMaxDist).coerceIn(0f, 1f)
        // Convex silhouette-molded carapace dome rising boldly inward from hull & socket edges
        val dome = sqrt(dNorm) * (1.0f - 0.12f * dNorm)
        // Sharpened multi-terrace topographic "tortoise-shell" contour bands (4 crisp stepped bevel plateaus)
        val bandCoord = dNorm * 4.0f
        val bandFloor = kotlin.math.floor(bandCoord.toDouble()).toFloat()
        val bandFrac = bandCoord - bandFloor
        val s1 = bandFrac * bandFrac * (3f - 2f * bandFrac)
        val s2 = s1 * s1 * (3f - 2f * s1)
        val s3 = s2 * s2 * (3f - 2f * s2)
        val terrace = (bandFloor + s3 * 0.88f + bandFrac * 0.12f) * 0.25f
        val ridgeRipple = sin(dNorm * PI.toFloat() * 4f) * 0.052f

        // Deeper dark panel-seam groove extraction comparing pixel luma against 3x3 local neighborhood
        val xm1 = max(0, x - 1)
        val xp1 = min(w - 1, x + 1)
        val localLumaAvg =
          (lumaArr[ym1 + xm1] + lumaArr[ym1 + x] + lumaArr[ym1 + xp1] +
            lumaArr[y0 + xm1] + lumaArr[y0 + x] + lumaArr[y0 + xp1] +
            lumaArr[yp1 + xm1] + lumaArr[yp1 + x] + lumaArr[yp1 + xp1]) * (1f / 9f)
        val localDip = (localLumaAvg - lumaArr[idx]).coerceAtLeast(0f)
        val darkSeamDepth = ((0.30f - lumaArr[idx]).coerceAtLeast(0f) * 1.15f + localDip * 3.45f).coerceIn(0f, 0.58f)
        darkSeamArr[idx] = darkSeamDepth

        val sculpted =
          wide * 0.28f +
            tight * 0.22f +
            (dome * 0.56f + terrace * 0.44f + ridgeRipple) * aF +
            lumaArr[idx] * 0.30f * aF -
            darkSeamDepth * 1.14f * aF
        heightField[idx] = sculpted.coerceAtLeast(0f)
      }
    }

    val outPixels = IntArray(total)
    val clampedBevel = bevelStrength.coerceIn(0.6f, 5.2f)
    val clampedSpec = baseSpec.coerceIn(0.12f, 1.0f)

    for (y in 0 until h) {
      val ym1 = max(0, y - 1) * w
      val y0 = y * w
      val yp1 = min(h - 1, y + 1) * w
      for (x in 0 until w) {
        val idx = y0 + x
        val aRaw = (pixels[idx] ushr 24) and 0xFF
        if (aRaw < 8) {
          outPixels[idx] = -0x1000000 or (128 shl 16) or (128 shl 8)
          continue
        }
        val xm1 = max(0, x - 1)
        val xp1 = min(w - 1, x + 1)

        val hTL = heightField[ym1 + xm1]
        val hTC = heightField[ym1 + x]
        val hTR = heightField[ym1 + xp1]
        val hML = heightField[y0 + xm1]
        val hMR = heightField[y0 + xp1]
        val hBL = heightField[yp1 + xm1]
        val hBC = heightField[yp1 + x]
        val hBR = heightField[yp1 + xp1]

        // Outward-facing surface gradients (+X points right on right bevel, +Y points down on bottom bevel)
        val gx = ((hTL + 2f * hML + hBL) - (hTR + 2f * hMR + hBR)) * clampedBevel
        val gy = ((hTL + 2f * hTC + hTR) - (hBL + 2f * hBC + hBR)) * clampedBevel
        val invLen = 1f / kotlin.math.sqrt(gx * gx + gy * gy + 1f)
        val nx = gx * invLen
        val ny = gy * invLen

        val rByte = ((nx * 0.5f + 0.5f) * 255f).roundToInt().coerceIn(0, 255)
        val gByte = ((ny * 0.5f + 0.5f) * 255f).roundToInt().coerceIn(0, 255)

        val slopeMag = min(1f, hypot(gx, gy) * 0.36f)
        val luma = lumaArr[idx]
        val sat = satArr[idx]
        val collarBevelBoost = ((1f - tightChamfer[idx]).coerceIn(0f, 1f)) * 0.18f
        val dNormSpec = (distField[idx] * invMaxDist).coerceIn(0f, 1f)
        val crownHighlight = dNormSpec * 0.10f
        val seamSpecDamp = (1f - darkSeamArr[idx] * 1.65f).coerceIn(0.28f, 1.0f)
        val specVal =
          ((clampedSpec * (0.34f + 0.66f * luma - 0.14f * sat) + slopeMag * 0.30f + collarBevelBoost + crownHighlight) * seamSpecDamp)
            .coerceIn(0.06f, 0.88f)
        val specByte = (specVal * (aRaw / 255f) * 255f).roundToInt().coerceIn(0, 255)

        outPixels[idx] = -0x1000000 or (rByte shl 16) or (gByte shl 8) or specByte
      }
    }

    val normalSpecBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    normalSpecBmp.setPixels(outPixels, 0, w, 0, 0, w, h)
    return normalSpecBmp
  }

  internal fun shipSlugForId(shipId: Int): String =
    when (shipId) {
      1 -> "pulsar"
      4 -> "quasar"
      5 -> "orion"
      6 -> "umbra"
      7 -> "solaris"
      8 -> "manta"
      9 -> "eclipse"
      10 -> "rift_frame"
      else -> "rift_frame"
    }

  private fun obstacleStyleSlug(type: SpaceObstacleType): String =
    when (type) {
      SpaceObstacleType.ORBITAL_STATION -> "orbital_station"
      SpaceObstacleType.ASTEROID_STATION -> "asteroid_station"
      SpaceObstacleType.CRYSTAL_ASTEROID -> "crystal_asteroid"
      SpaceObstacleType.FLOATING_DEBRIS -> "floating_debris"
      SpaceObstacleType.PERMANENT_BARRIER -> "permanent_barrier"
    }

  private fun buildNormalSpecFromAuthoredOrProcedural(
    albedo: Bitmap,
    normalCandidates: List<String>,
    specCandidates: List<String>,
    bevelStrength: Float,
    baseSpec: Float,
  ): Bitmap {
    if (normalCandidates.isEmpty()) {
      return bakeNormalSpecMapFromAlbedo(albedo, bevelStrength, baseSpec)
    }
    val w = albedo.width.coerceAtLeast(2)
    val h = albedo.height.coerceAtLeast(2)
    val targetEdge = max(w, h)
    var authoredNormal = tryDecodeAuthoredDrawable(normalCandidates, targetEdge)
      ?: return bakeNormalSpecMapFromAlbedo(albedo, bevelStrength, baseSpec)

    if (authoredNormal.width != w || authoredNormal.height != h) {
      val resized = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      val c = Canvas(resized)
      c.drawBitmap(
        authoredNormal,
        null,
        RectF(0f, 0f, w.toFloat(), h.toFloat()),
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
      )
      authoredNormal.recycle()
      authoredNormal = resized
    }

    var authoredSpec =
      if (specCandidates.isNotEmpty()) {
        tryDecodeAuthoredDrawable(specCandidates, targetEdge)
      } else {
        null
      }
    if (authoredSpec != null && (authoredSpec.width != w || authoredSpec.height != h)) {
      val resizedSpec = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      val c = Canvas(resizedSpec)
      c.drawBitmap(
        authoredSpec,
        null,
        RectF(0f, 0f, w.toFloat(), h.toFloat()),
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
      )
      authoredSpec.recycle()
      authoredSpec = resizedSpec
    }

    val total = w * h
    val albedoPixels = IntArray(total)
    val normalPixels = IntArray(total)
    albedo.getPixels(albedoPixels, 0, w, 0, 0, w, h)
    authoredNormal.getPixels(normalPixels, 0, w, 0, 0, w, h)
    authoredNormal.recycle()

    val specPixels =
      if (authoredSpec != null) {
        IntArray(total).also { arr ->
          authoredSpec.getPixels(arr, 0, w, 0, 0, w, h)
          authoredSpec.recycle()
        }
      } else {
        null
      }

    val outPixels = IntArray(total)
    val clampedSpec = baseSpec.coerceIn(0.12f, 1.0f)

    for (i in 0 until total) {
      val aPx = albedoPixels[i]
      val aRaw = (aPx ushr 24) and 0xFF
      if (aRaw < 8) {
        outPixels[i] = -0x1000000 or (128 shl 16) or (128 shl 8)
        continue
      }
      val nPx = normalPixels[i]
      val nAlpha = (nPx ushr 24) and 0xFF
      var rawR = (nPx ushr 16) and 0xFF
      var rawG = (nPx ushr 8) and 0xFF
      var rawB = nPx and 0xFF
      if (nAlpha in 1..249) {
        rawR = (rawR * 255 / nAlpha).coerceIn(0, 255)
        rawG = (rawG * 255 / nAlpha).coerceIn(0, 255)
        rawB = (rawB * 255 / nAlpha).coerceIn(0, 255)
      }
      var nx = rawR / 127.5f - 1f
      var ny = rawG / 127.5f - 1f
      val nz = (rawB / 127.5f - 1f).coerceAtLeast(0.15f)
      val invLen = 1f / sqrt(nx * nx + ny * ny + nz * nz)
      nx *= invLen
      ny *= invLen

      val rByte = ((nx * 0.5f + 0.5f) * 255f).roundToInt().coerceIn(0, 255)
      val gByte = ((ny * 0.5f + 0.5f) * 255f).roundToInt().coerceIn(0, 255)

      val specVal =
        if (specPixels != null) {
          val sPx = specPixels[i]
          val sAlpha = (sPx ushr 24) and 0xFF
          var sR = (sPx ushr 16) and 0xFF
          var sG = (sPx ushr 8) and 0xFF
          var sB = sPx and 0xFF
          if (sAlpha in 1..249) {
            sR = (sR * 255 / sAlpha).coerceIn(0, 255)
            sG = (sG * 255 / sAlpha).coerceIn(0, 255)
            sB = (sB * 255 / sAlpha).coerceIn(0, 255)
          }
          ((0.299f * sR + 0.587f * sG + 0.114f * sB) / 255f).coerceIn(0f, 1f)
        } else {
          val ar = ((aPx ushr 16) and 0xFF) / 255f
          val ag = ((aPx ushr 8) and 0xFF) / 255f
          val ab = (aPx and 0xFF) / 255f
          val luma = 0.299f * ar + 0.587f * ag + 0.114f * ab
          val maxC = max(ar, max(ag, ab))
          val minC = min(ar, min(ag, ab))
          val sat = if (maxC > 0.01f) (maxC - minC) / maxC else 0f
          val slopeMag = min(1f, hypot(nx, ny) * 0.62f)
          (clampedSpec * (0.42f + 0.74f * luma - 0.16f * sat) + slopeMag * 0.34f).coerceIn(0.08f, 1.0f)
        }
      val specByte = (specVal * (aRaw / 255f) * 255f).roundToInt().coerceIn(0, 255)
      outPixels[i] = -0x1000000 or (rByte shl 16) or (gByte shl 8) or specByte
    }

    val normalSpecBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    normalSpecBmp.setPixels(outPixels, 0, w, 0, 0, w, h)
    return normalSpecBmp
  }

  private fun createRelightableBundle(
    albedo: Bitmap,
    bevelStrength: Float,
    baseSpec: Float,
    normalCandidates: List<String> = emptyList(),
    specCandidates: List<String> = emptyList(),
    playfieldVisualScaleMultiplier: Float = 1.0f,
    shipId: Int = 0,
    hullFootprintScaleMultiplier: Float = 1.0f,
  ): RelightableSpriteBundle {
    val normalSpec =
      buildNormalSpecFromAuthoredOrProcedural(
        albedo = albedo,
        normalCandidates = normalCandidates,
        specCandidates = specCandidates,
        bevelStrength = bevelStrength,
        baseSpec = baseSpec,
      )
    val albedoShader = BitmapShader(albedo, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    val normalSpecShader = BitmapShader(normalSpec, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    if (Build.VERSION.SDK_INT >= 33) {
      albedoShader.filterMode = BitmapShader.FILTER_MODE_LINEAR
      normalSpecShader.filterMode = BitmapShader.FILTER_MODE_LINEAR
    }
    return RelightableSpriteBundle(
      albedoBitmap = albedo,
      normalSpecBitmap = normalSpec,
      albedoShader = albedoShader,
      normalSpecShader = normalSpecShader,
      playfieldVisualScaleMultiplier = playfieldVisualScaleMultiplier,
      shipId = shipId,
      hullFootprintScaleMultiplier = hullFootprintScaleMultiplier,
    )
  }

  fun getShipRelightBundle(
    shipId: Int,
    isAllied: Boolean = true,
    trimStyleOverride: Int = if (isAllied) activeHullTrimStyle else 0,
  ): RelightableSpriteBundle {
    val effectiveTrim = trimStyleOverride.coerceIn(0, 5)
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    val versionSalt = if (normalizedShip == 10) (customShip9Version and 0xFFF) else 0
    val cacheKey =
      (versionSalt shl 16) or (normalizedShip shl 8) or (effectiveTrim shl 1) or (if (isAllied) 1 else 0)
    synchronized(cacheLock) {
      shipRelightBundleCache[cacheKey]?.let { return it }
    }
    val isAuthoredHighGfx =
      !lowGraphicsMode && RiftPlayfieldEntityRenderer.isAuthoredShipSpriteActive(normalizedShip, lowGraphicsMode)
    val albedo =
      if (isAuthoredHighGfx) {
        getAuthoredShipLayer1BaseBitmap(normalizedShip, effectiveTrim)
          ?: getShipSprite(normalizedShip, isAllied = isAllied, trimStyleOverride = effectiveTrim)
      } else {
        getShipSprite(normalizedShip, isAllied = isAllied, trimStyleOverride = effectiveTrim)
      }
    val slug = shipSlugForId(normalizedShip)
    val normalCandidates =
      if (!isAllied) {
        listOf(
          "ship_${slug}_skin${effectiveTrim}_hostile_nrm",
          "ship_${slug}_hostile_nrm",
          "ship_${slug}_skin${effectiveTrim}_nrm",
          "ship_${slug}_nrm",
          "ship_${normalizedShip}_nrm",
        )
      } else {
        listOf(
          "ship_${slug}_skin${effectiveTrim}_nrm",
          "ship_${slug}_nrm",
          "ship_${normalizedShip}_nrm",
        )
      }
    val specCandidates =
      listOf(
        "ship_${slug}_skin${effectiveTrim}_spec",
        "ship_${slug}_spec",
        "ship_${normalizedShip}_spec",
      )
    val specBoost =
      when (effectiveTrim) {
        2, 5 -> 0.58f // Sovereign Solar Gold & Cryo-Titanium refined metallic luster without washout
        1, 3, 4 -> 0.52f
        else -> 0.48f
      }
    val effectiveBevelStrength = if (isAuthoredHighGfx) 4.55f else 3.15f
    val effectiveBaseSpec = if (isAuthoredHighGfx) 0.44f else specBoost
    val bundle =
      createRelightableBundle(
        albedo = albedo,
        bevelStrength = effectiveBevelStrength,
        baseSpec = effectiveBaseSpec,
        normalCandidates = normalCandidates,
        specCandidates = specCandidates,
        playfieldVisualScaleMultiplier = playfieldVisualScaleCompensationForShip(normalizedShip),
        shipId = normalizedShip,
        hullFootprintScaleMultiplier = hullFootprintNormalizationForShip(normalizedShip),
      )
    synchronized(cacheLock) {
      shipRelightBundleCache[cacheKey]?.let { return it }
      shipRelightBundleCache[cacheKey] = bundle
      return bundle
    }
  }

  fun getSafeZoneStationRelightBundle(): RelightableSpriteBundle {
    synchronized(cacheLock) {
      stationRelightBundle?.let { return it }
    }
    val albedo = synchronized(cacheLock) { safeZoneStationBitmap }
    val bundle =
      createRelightableBundle(
        albedo = albedo,
        bevelStrength = 2.60f,
        baseSpec = 0.68f,
        normalCandidates = listOf("station_rift_nrm", "station_safe_harbor_nrm"),
        specCandidates = listOf("station_rift_spec", "station_safe_harbor_spec"),
      )
    synchronized(cacheLock) {
      stationRelightBundle?.let { return it }
      stationRelightBundle = bundle
      return bundle
    }
  }

  fun getSupplyPodRelightBundle(): RelightableSpriteBundle {
    synchronized(cacheLock) {
      supplyPodRelightBundle?.let { return it }
    }
    val albedo = synchronized(cacheLock) { supplyPodFrameBitmap }
    val bundle =
      createRelightableBundle(
        albedo = albedo,
        bevelStrength = 2.50f,
        baseSpec = 0.70f,
        normalCandidates = listOf("pod_supply_nrm", "pod_crate_nrm"),
        specCandidates = listOf("pod_supply_spec", "pod_crate_spec"),
      )
    synchronized(cacheLock) {
      supplyPodRelightBundle?.let { return it }
      supplyPodRelightBundle = bundle
      return bundle
    }
  }

  fun getSpaceObstacleRelightBundle(type: SpaceObstacleType, variant: Int): RelightableSpriteBundle {
    val v = variant and 3
    val key = (type.ordinal shl 4) or v
    synchronized(cacheLock) {
      obstacleRelightBundleCache[key]?.let { return it }
    }
    val albedo = getSpaceObstacleBitmap(type, v)
    val slug = obstacleStyleSlug(type)
    val (bevel, spec) =
      when (type) {
        SpaceObstacleType.ORBITAL_STATION -> 2.55f to 0.72f
        SpaceObstacleType.ASTEROID_STATION -> 2.45f to 0.56f
        SpaceObstacleType.CRYSTAL_ASTEROID -> 2.65f to 0.64f
        SpaceObstacleType.FLOATING_DEBRIS,
        SpaceObstacleType.PERMANENT_BARRIER -> 2.50f to 0.66f
      }
    val bundle =
      createRelightableBundle(
        albedo = albedo,
        bevelStrength = bevel,
        baseSpec = spec,
        normalCandidates = listOf("obs_${slug}_${v}_nrm", "obs_${slug}_${v and 1}_nrm", "obs_${slug}_0_nrm", "obs_${slug}_nrm"),
        specCandidates = listOf("obs_${slug}_${v}_spec", "obs_${slug}_${v and 1}_spec", "obs_${slug}_0_spec", "obs_${slug}_spec"),
      )
    synchronized(cacheLock) {
      obstacleRelightBundleCache[key]?.let { return it }
      obstacleRelightBundleCache[key] = bundle
      return bundle
    }
  }

  /**
   * Computes the exact destination bounds used by [drawNormalMappedSprite] after applying
   * [RelightableSpriteBundle.playfieldVisualScaleMultiplier] and
   * [RelightableSpriteBundle.hullFootprintScaleMultiplier] into [outRect] with zero allocations.
   */
  fun computeNormalMappedSpriteDrawBounds(
    cx: Float,
    cy: Float,
    drawSize: Float,
    bundle: RelightableSpriteBundle,
    outRect: RectF,
  ): RectF {
    val effectiveDrawSize =
      drawSize * bundle.playfieldVisualScaleMultiplier * bundle.hullFootprintScaleMultiplier
    val halfDraw = max(effectiveDrawSize * 0.5f, 1f)
    outRect.set(cx - halfDraw, cy - halfDraw, cx + halfDraw, cy + halfDraw)
    return outRect
  }

  /**
   * Draws a baked 2.5D sprite (`256x256` ship, `384x384` Rift Station, `160x160` Supply Pod frame,
   * or `224x224` Space Obstacle) with dynamic per-pixel normal-mapped metallic & specular relighting
   * from up to 2 world/canvas-space point lights (`light1`, `light2`).
   *
   * - Fast path: when `(light1Intensity + light2Intensity) <= 0.08f`, draws `albedoBitmap` directly.
   * - API 33+ Hardware Canvas: binds `uAlbedo` + `uNormalSpec` onto a pooled `PBR_RELIGHT_AGSL`
   *   `RuntimeShader` with counter-rotated local light vectors (`-rotationRad`).
   * - API 24–32 / Software Canvas / Pool-overflow fallback: draws `albedoBitmap` followed by up to
   *   2 zero-allocation feathered `PorterDuff.Mode.ADD` `RadialGradient` specular crescents.
   */
  fun drawNormalMappedSprite(
    canvas: Canvas,
    bundle: RelightableSpriteBundle,
    cx: Float,
    cy: Float,
    drawSize: Float,
    rotationRad: Float = 0f,
    paintAlpha: Int = 255,
    rimDepth: Float = 1.0f,
    light1WorldX: Float = cx,
    light1WorldY: Float = cy,
    light1Color: Int = Color.WHITE,
    light1Intensity: Float = 0f,
    light2WorldX: Float = cx,
    light2WorldY: Float = cy,
    light2Color: Int = Color.WHITE,
    light2Intensity: Float = 0f,
    lateralScaleYFactor: Float = 1f,
    rollSkewY: Float = 0f,
    colorFilter: ColorFilter? = null,
  ) {
    val clampedAlpha = paintAlpha.coerceIn(0, 255)
    val effectiveDrawSize =
      drawSize * bundle.playfieldVisualScaleMultiplier * bundle.hullFootprintScaleMultiplier
    if (clampedAlpha <= 1 || effectiveDrawSize <= 1f) return

    val w = bundle.albedoBitmap.width.toFloat().coerceAtLeast(1f)
    val h = bundle.albedoBitmap.height.toFloat().coerceAtLeast(1f)
    val halfDraw = max(effectiveDrawSize * 0.5f, 1f)
    val i1 = (light1Intensity.coerceIn(0f, 1.35f) * 0.56f).coerceIn(0f, 0.76f)
    val i2 = (light2Intensity.coerceIn(0f, 1.35f) * 0.44f).coerceIn(0f, 0.58f)
    val totalLight = i1 + i2

    val rotDeg = (rotationRad * (180f / PI.toFloat()))
    val hasSpatialTransform =
      kotlin.math.abs(rotationRad) > 0.0005f ||
        kotlin.math.abs(lateralScaleYFactor - 1f) > 0.001f ||
        kotlin.math.abs(rollSkewY) > 0.0005f

    // Fast path in Low Graphics mode or when no meaningful dynamic point light reaches this sprite
    if (lowGraphicsMode || totalLight <= 0.08f) {
      if (clampedAlpha != 255) pbrFallbackBasePaint.alpha = clampedAlpha
      if (colorFilter != null) pbrFallbackBasePaint.colorFilter = colorFilter
      if (!hasSpatialTransform) {
        computeNormalMappedSpriteDrawBounds(cx, cy, drawSize, bundle, pbrSpriteDstRect)
        canvas.drawBitmap(bundle.albedoBitmap, null, pbrSpriteDstRect, pbrFallbackBasePaint)
      } else {
        canvas.save()
        canvas.translate(cx, cy)
        if (kotlin.math.abs(rotationRad) > 0.0005f) canvas.rotate(rotDeg)
        val sx = effectiveDrawSize / w
        val sy = (effectiveDrawSize / h) * lateralScaleYFactor
        canvas.scale(sx, sy)
        if (kotlin.math.abs(rollSkewY) > 0.0005f) canvas.skew(0f, rollSkewY)
        canvas.drawBitmap(bundle.albedoBitmap, -w * 0.5f, -h * 0.5f, pbrFallbackBasePaint)
        canvas.restore()
      }
      if (colorFilter != null) pbrFallbackBasePaint.colorFilter = null
      if (clampedAlpha != 255) pbrFallbackBasePaint.alpha = 255
      return
    }

    // Counter-rotate world light vectors by -rotationRad into normalized sprite-radius space
    val cosR = cos(rotationRad)
    val sinR = sin(rotationRad)
    val dx1 = light1WorldX - cx
    val dy1 = light1WorldY - cy
    val l1LocalX = (dx1 * cosR + dy1 * sinR) / halfDraw
    val l1LocalY = (-dx1 * sinR + dy1 * cosR) / halfDraw

    val dx2 = light2WorldX - cx
    val dy2 = light2WorldY - cy
    val l2LocalX = (dx2 * cosR + dy2 * sinR) / halfDraw
    val l2LocalY = (-dx2 * sinR + dy2 * cosR) / halfDraw

    if (
      Build.VERSION.SDK_INT >= 33 &&
        canvas.isHardwareAccelerated &&
        pbrRelightShaderCursor < pbrRelightShaderPool.size
    ) {
      val shader = pbrRelightShaderPool[pbrRelightShaderCursor] as? RuntimeShader
      if (shader != null) {
        pbrRelightShaderCursor++
        shader.setInputBuffer("uAlbedo", bundle.albedoShader)
        shader.setInputBuffer("uNormalSpec", bundle.normalSpecShader)
        shader.setFloatUniform("uSpriteSize", w, h)
        shader.setFloatUniform("uLight1LocalXY", l1LocalX, l1LocalY)
        shader.setFloatUniform(
          "uLight1RGB",
          Color.red(light1Color) / 255f,
          Color.green(light1Color) / 255f,
          Color.blue(light1Color) / 255f,
        )
        shader.setFloatUniform("uLight1Intensity", i1)
        shader.setFloatUniform("uLight2LocalXY", l2LocalX, l2LocalY)
        shader.setFloatUniform(
          "uLight2RGB",
          Color.red(light2Color) / 255f,
          Color.green(light2Color) / 255f,
          Color.blue(light2Color) / 255f,
        )
        shader.setFloatUniform("uLight2Intensity", i2)
        shader.setFloatUniform("uRimDepth", rimDepth.coerceIn(0.25f, 2.25f))

        pbrRelightShaderPaint.shader = shader
        if (clampedAlpha != 255) pbrRelightShaderPaint.alpha = clampedAlpha
        if (colorFilter != null) pbrRelightShaderPaint.colorFilter = colorFilter

        canvas.save()
        canvas.translate(cx, cy)
        if (kotlin.math.abs(rotationRad) > 0.0005f) canvas.rotate(rotDeg)
        val sx = effectiveDrawSize / w
        val sy = (effectiveDrawSize / h) * lateralScaleYFactor
        canvas.scale(sx, sy)
        if (kotlin.math.abs(rollSkewY) > 0.0005f) canvas.skew(0f, rollSkewY)
        canvas.translate(-w * 0.5f, -h * 0.5f)
        canvas.drawRect(0f, 0f, w, h, pbrRelightShaderPaint)
        canvas.restore()

        pbrRelightShaderPaint.shader = null
        if (colorFilter != null) pbrRelightShaderPaint.colorFilter = null
        if (clampedAlpha != 255) pbrRelightShaderPaint.alpha = 255
        return
      }
    }

    // API 24-32 / Software Canvas / Pool-overflow zero-allocation feathered additive specular fallback
    canvas.save()
    canvas.translate(cx, cy)
    if (kotlin.math.abs(rotationRad) > 0.0005f) canvas.rotate(rotDeg)
    val sx = effectiveDrawSize / w
    val sy = (effectiveDrawSize / h) * lateralScaleYFactor
    canvas.scale(sx, sy)
    if (kotlin.math.abs(rollSkewY) > 0.0005f) canvas.skew(0f, rollSkewY)

    if (clampedAlpha != 255) pbrFallbackBasePaint.alpha = clampedAlpha
    if (colorFilter != null) pbrFallbackBasePaint.colorFilter = colorFilter
    canvas.drawBitmap(bundle.albedoBitmap, -w * 0.5f, -h * 0.5f, pbrFallbackBasePaint)
    if (colorFilter != null) pbrFallbackBasePaint.colorFilter = null
    if (clampedAlpha != 255) pbrFallbackBasePaint.alpha = 255

    if (colorFilter == null) {
      val rimClamp = rimDepth.coerceIn(0.4f, 1.85f)
      val halfW = w * 0.5f
      val halfH = h * 0.5f
      val alphaNorm = clampedAlpha / 255f

      if (i1 > 0.02f) {
        val len1 = hypot(l1LocalX, l1LocalY).coerceAtLeast(0.001f)
        val shift1 = min(1f, len1 / 1.4f) * 0.34f
        val offX1 = (l1LocalX / len1) * shift1 * halfW
        val offY1 = (l1LocalY / len1) * shift1 * halfH
        val lobeR1 = halfW * 0.58f
        val grad1 = getUnitSpecularFallbackShader(light1Color)
        pbrFallbackShaderMatrix.reset()
        pbrFallbackShaderMatrix.postScale(lobeR1, lobeR1)
        pbrFallbackShaderMatrix.postTranslate(offX1, offY1)
        grad1.setLocalMatrix(pbrFallbackShaderMatrix)
        pbrFallbackAddPaint.shader = grad1
        pbrFallbackAddPaint.alpha = (i1 * 88f * rimClamp * alphaNorm).roundToInt().coerceIn(0, 138)
        canvas.drawCircle(offX1, offY1, lobeR1, pbrFallbackAddPaint)
      }

      if (i2 > 0.02f) {
        val len2 = hypot(l2LocalX, l2LocalY).coerceAtLeast(0.001f)
        val shift2 = min(1f, len2 / 1.4f) * 0.34f
        val offX2 = (l2LocalX / len2) * shift2 * halfW
        val offY2 = (l2LocalY / len2) * shift2 * halfH
        val lobeR2 = halfW * 0.54f
        val grad2 = getUnitSpecularFallbackShader(light2Color)
        pbrFallbackShaderMatrix.reset()
        pbrFallbackShaderMatrix.postScale(lobeR2, lobeR2)
        pbrFallbackShaderMatrix.postTranslate(offX2, offY2)
        grad2.setLocalMatrix(pbrFallbackShaderMatrix)
        pbrFallbackAddPaint.shader = grad2
        pbrFallbackAddPaint.alpha = (i2 * 76f * rimClamp * alphaNorm).roundToInt().coerceIn(0, 124)
        canvas.drawCircle(offX2, offY2, lobeR2, pbrFallbackAddPaint)
      }
      pbrFallbackAddPaint.shader = null
    }
    canvas.restore()
  }

  fun getRiftAnomalyIconBitmap(riftId: String): Bitmap {
    return riftAnomalyIconBitmaps[riftId] ?: riftAnomalyIconBitmaps["plasma_rift"]!!
  }

  fun bakeFluxCrystalIconBitmap(sizePx: Int = 64): Bitmap = bake3dFluxReactorIcon(sizePx)

  /**
   * Draws the canonical 3D Swirling Plasma Toroid / Tri-Arc Vortex Coil Flux icon:
   * 1. Deep dark magnetic containment shadow disc (`#040D1A`) for crisp contrast on any background.
   * 2. Three 120°-spaced swirling helical plasma ribbons (`#0284C7` -> `#38BDF8` -> `#00F5D4`)
   *    spiraling inward like a miniature magnetic fusion tokamak, plus segmented containment arcs.
   * 3. Volumetric 3D spherical plasma fusion core (`#E0F2FE` / `#FFFFFF` top-left specular highlight)
   *    and 3 tiny orbital plasma spark nodes — 100% circular/helical energy, never a diamond.
   */
  fun drawFluxPrismIcon(
    c: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    alpha: Int = 255,
    recipeOverride: VisualElementRecipe? = null,
  ) {
    val rec =
      recipeOverride
        ?: runCatching { RiftVisualForgeState.getRecipe(ForgeElementTarget.CURRENCY_FLUX_ICON) }
          .getOrNull()
    val aFrac = (alpha.coerceIn(0, 255)) / 255f
    if (aFrac <= 0.005f || r <= 0.5f) return

    fun argbHex(baseAlpha: Int, red: Int, green: Int, blue: Int): Int =
      Color.argb((baseAlpha * aFrac).toInt().coerceIn(0, 255), red, green, blue)
    fun argbColor(baseAlpha: Int, colorInt: Int): Int =
      argbHex(baseAlpha, Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))

    val isDefaultRecipe = rec == null || rec.isFactoryDefault
    val scaledR = r * (rec?.pixelScale ?: 1f).coerceIn(0.65f, 1.50f)
    val glowMult = (rec?.glowIntensity ?: 1f).coerceIn(0f, 2f)
    val borderMult = (rec?.borderWeight ?: 1f).coerceIn(0.5f, 2.2f)

    val glowCol = if (isDefaultRecipe) Color.rgb(0, 245, 212) else rec!!.glowColorInt
    val skyCol = if (isDefaultRecipe) Color.rgb(56, 189, 248) else rec!!.trimColorInt
    val deepAzureCol =
      if (isDefaultRecipe) {
        Color.rgb(2, 132, 199)
      } else {
        Color.rgb(
          (Color.red(skyCol) * 0.45f + Color.red(rec!!.primaryColorInt) * 0.35f).toInt().coerceIn(0, 255),
          (Color.green(skyCol) * 0.58f + Color.green(rec.primaryColorInt) * 0.25f).toInt().coerceIn(0, 255),
          (Color.blue(skyCol) * 0.82f + Color.blue(rec.primaryColorInt) * 0.18f).toInt().coerceIn(0, 255),
        )
      }
    val containmentDiscCol =
      if (isDefaultRecipe) Color.rgb(4, 13, 26) else rec!!.primaryColorInt

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val strokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
      }

    // 1. Soft outer radial plasma bloom
    if (glowMult > 0.05f) {
      val bloomR = scaledR * 1.16f
      fillPaint.shader =
        RadialGradient(
          cx,
          cy,
          bloomR.coerceAtLeast(1f),
          intArrayOf(
            argbColor((92 * glowMult).toInt().coerceIn(0, 220), glowCol),
            argbColor((42 * glowMult).toInt().coerceIn(0, 160), skyCol),
            argbColor(0, deepAzureCol),
          ),
          floatArrayOf(0f, 0.62f, 1f),
          Shader.TileMode.CLAMP,
        )
      c.drawCircle(cx, cy, bloomR, fillPaint)
      fillPaint.shader = null
    }

    // 2. Deep dark magnetic containment shadow disc (#040D1A)
    val discR = scaledR * 0.90f
    fillPaint.color = argbColor(242, containmentDiscCol)
    c.drawCircle(cx, cy, discR, fillPaint)

    // Subtle recessed tokamak magnetic track & segmented outer containment arcs
    strokePaint.strokeWidth = (scaledR * 0.08f * borderMult).coerceAtLeast(0.8f)
    strokePaint.color = argbColor(85, deepAzureCol)
    c.drawCircle(cx, cy, scaledR * 0.72f, strokePaint)

    val ringR = scaledR * 0.88f
    val ringRect = RectF(cx - ringR, cy - ringR, cx + ringR, cy + ringR)
    strokePaint.strokeWidth = (scaledR * 0.095f * borderMult).coerceAtLeast(0.9f)
    strokePaint.color = argbColor(175, skyCol)
    for (seg in 0 until 3) {
      c.drawArc(ringRect, -78f + seg * 120f, 64f, false, strokePaint)
    }

    // 3. Three 120°-spaced swirling helical plasma ribbons (#0284C7 -> #38BDF8 -> #00F5D4)
    val armPath = Path()
    val filamentPath = Path()
    for (arm in 0 until 3) {
      val baseRad = (-Math.PI * 0.5 + arm * (Math.PI * 2.0 / 3.0)).toFloat()
      val a0 = baseRad
      val aMidOut = baseRad + 0.92f
      val aMidIn = baseRad + 1.06f
      val aTip = baseRad + 2.05f
      val aTailIn = baseRad + 0.16f

      val rOuter = scaledR * 0.85f
      val rMidOut = scaledR * 0.69f
      val rMidIn = scaledR * 0.45f
      val rTip = scaledR * 0.30f
      val rTailIn = scaledR * 0.74f

      val x0 = cx + kotlin.math.cos(a0) * rOuter
      val y0 = cy + kotlin.math.sin(a0) * rOuter
      val xCtrlOut = cx + kotlin.math.cos(aMidOut) * rMidOut
      val yCtrlOut = cy + kotlin.math.sin(aMidOut) * rMidOut
      val xTip = cx + kotlin.math.cos(aTip) * rTip
      val yTip = cy + kotlin.math.sin(aTip) * rTip
      val xCtrlIn = cx + kotlin.math.cos(aMidIn) * rMidIn
      val yCtrlIn = cy + kotlin.math.sin(aMidIn) * rMidIn
      val xTailIn = cx + kotlin.math.cos(aTailIn) * rTailIn
      val yTailIn = cy + kotlin.math.sin(aTailIn) * rTailIn

      armPath.reset()
      armPath.moveTo(x0, y0)
      armPath.quadTo(xCtrlOut, yCtrlOut, xTip, yTip)
      armPath.quadTo(xCtrlIn, yCtrlIn, xTailIn, yTailIn)
      armPath.close()

      fillPaint.shader =
        LinearGradient(
          x0,
          y0,
          xTip,
          yTip,
          intArrayOf(
            argbColor(235, deepAzureCol),
            argbColor(250, skyCol),
            argbColor(255, glowCol),
          ),
          floatArrayOf(0f, 0.52f, 1f),
          Shader.TileMode.CLAMP,
        )
      c.drawPath(armPath, fillPaint)
      fillPaint.shader = null

      // Luminous #E0F2FE inner helical plasma filament along each ribbon spine
      val xSpineCtrl = cx + kotlin.math.cos(baseRad + 0.98f) * (scaledR * 0.58f)
      val ySpineCtrl = cy + kotlin.math.sin(baseRad + 0.98f) * (scaledR * 0.58f)
      val xSpineStart = cx + kotlin.math.cos(baseRad + 0.08f) * (scaledR * 0.80f)
      val ySpineStart = cy + kotlin.math.sin(baseRad + 0.08f) * (scaledR * 0.80f)
      filamentPath.reset()
      filamentPath.moveTo(xSpineStart, ySpineStart)
      filamentPath.quadTo(xSpineCtrl, ySpineCtrl, xTip, yTip)
      strokePaint.strokeWidth = (scaledR * 0.085f * borderMult).coerceAtLeast(0.8f)
      strokePaint.color = argbHex(225, 224, 242, 254)
      c.drawPath(filamentPath, strokePaint)

      // Tiny orbital plasma spark node per vortex arm
      val sparkAngle = baseRad + 0.36f
      val sparkR = scaledR * 0.77f
      val sx = cx + kotlin.math.cos(sparkAngle) * sparkR
      val sy = cy + kotlin.math.sin(sparkAngle) * sparkR
      fillPaint.color = argbColor(190, glowCol)
      c.drawCircle(sx, sy, (scaledR * 0.12f).coerceAtLeast(0.9f), fillPaint)
      fillPaint.color = argbHex(255, 255, 255, 255)
      c.drawCircle(sx, sy, (scaledR * 0.06f).coerceAtLeast(0.55f), fillPaint)
    }

    // 4. Volumetric 3D spherical plasma fusion core + offset specular highlight
    val coreR = (scaledR * 0.36f).coerceAtLeast(1.2f)
    fillPaint.color = argbColor(150, glowCol)
    c.drawCircle(cx, cy, coreR * 1.24f, fillPaint)

    val specOffX = cx - coreR * 0.28f
    val specOffY = cy - coreR * 0.28f
    fillPaint.shader =
      RadialGradient(
        specOffX,
        specOffY,
        (coreR * 1.32f).coerceAtLeast(1.2f),
        intArrayOf(
          argbHex(255, 255, 255, 255),
          argbHex(252, 224, 242, 254),
          argbColor(248, glowCol),
          argbColor(242, deepAzureCol),
        ),
        floatArrayOf(0f, 0.30f, 0.70f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(cx, cy, coreR, fillPaint)
    fillPaint.shader = null

    strokePaint.strokeWidth = (scaledR * 0.065f * borderMult).coerceAtLeast(0.75f)
    strokePaint.color = argbHex(210, 224, 242, 254)
    c.drawCircle(cx, cy, coreR, strokePaint)

    // Crisp top-left #FFFFFF specular droplet highlight
    fillPaint.color = argbHex(255, 255, 255, 255)
    c.drawCircle(
      cx - coreR * 0.32f,
      cy - coreR * 0.32f,
      (coreR * 0.27f).coerceAtLeast(0.65f),
      fillPaint,
    )
  }

  /**
   * Bakes the 3D Swirling Plasma Toroid / Tri-Arc Vortex Coil (`fluxIconBitmap`) with an ambient halo.
   */
  fun bake3dFluxReactorIcon(sizePx: Int = 64): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val r = sizePx * 0.41f
    val rec =
      runCatching { RiftVisualForgeState.getRecipe(ForgeElementTarget.CURRENCY_FLUX_ICON) }
        .getOrNull()
    val isDefault = rec == null || rec.isFactoryDefault
    val trim = if (isDefault) Color.rgb(56, 189, 248) else rec!!.trimColorInt
    val glow = if (isDefault) Color.rgb(0, 245, 212) else rec!!.glowColorInt
    val glowMult = (rec?.glowIntensity ?: 1f).coerceIn(0f, 2f)
    val haloPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            (sizePx * 0.49f).coerceAtLeast(4f),
            intArrayOf(
              Color.argb(
                (170 * glowMult).toInt().coerceIn(0, 255),
                Color.red(glow),
                Color.green(glow),
                Color.blue(glow),
              ),
              Color.argb(
                (78 * glowMult).toInt().coerceIn(0, 255),
                Color.red(trim),
                Color.green(trim),
                Color.blue(trim),
              ),
              Color.argb(0, Color.red(trim), Color.green(trim), Color.blue(trim)),
            ),
            floatArrayOf(0f, 0.56f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(cx, cy, sizePx * 0.49f, haloPaint)
    drawFluxPrismIcon(c, cx, cy, r, alpha = 255, recipeOverride = rec)
    return bmp
  }

  /**
   * Draws the upright faceted Sapphire-Cyan Resonance Lightning Crystal (`resonanceIconBitmap`):
   * - Hexagonal-bipyramid crystal silhouette shaded from `#0284C7` -> `#38BDF8` -> `#00F5D4` -> `#E0F2FE`.
   * - Crisp `#020617` outer silhouette ink rim with bright `#F0F9FF` internal facet ridges.
   * - Twin sharp forked `#38BDF8`/`#F0F9FF` electric lightning filaments crackling along both flanks.
   */
  fun drawResonanceCrestIcon(
    c: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    alpha: Int = 255,
  ) {
    val aFrac = (alpha.coerceIn(0, 255)) / 255f
    if (aFrac <= 0.005f || r <= 0.5f) return
    fun aCol(a: Int, red: Int, green: Int, blue: Int): Int =
      Color.argb((a * aFrac).toInt().coerceIn(0, 255), red, green, blue)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val strokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
      }

    // 1. Subtle sapphire-cyan halo behind the crystal
    fillPaint.shader =
      RadialGradient(
        cx,
        cy,
        (r * 1.06f).coerceAtLeast(1f),
        intArrayOf(aCol(115, 0, 245, 212), aCol(68, 56, 189, 248), aCol(0, 2, 132, 199)),
        floatArrayOf(0f, 0.54f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(cx, cy, r * 1.06f, fillPaint)
    fillPaint.shader = null

    // 2. Upright hexagonal-bipyramid sapphire-cyan crystal geometry
    val halfH = r * 0.94f
    val halfW = r * 0.50f
    val shoulderY = cy - halfH * 0.40f
    val lowerHipY = cy + halfH * 0.40f
    val topY = cy - halfH
    val botY = cy + halfH
    val leftX = cx - halfW
    val rightX = cx + halfW
    val innerLeftX = cx - halfW * 0.36f
    val innerRightX = cx + halfW * 0.36f

    val fullCrystalPath =
      Path().apply {
        moveTo(cx, topY)
        lineTo(rightX, shoulderY)
        lineTo(rightX, lowerHipY)
        lineTo(cx, botY)
        lineTo(leftX, lowerHipY)
        lineTo(leftX, shoulderY)
        close()
      }

    // Left sunlit facet (#E0F2FE -> #00F5D4 -> #38BDF8)
    val leftBodyFacet =
      Path().apply {
        moveTo(cx, topY)
        lineTo(innerLeftX, shoulderY)
        lineTo(innerLeftX, lowerHipY)
        lineTo(cx, botY)
        lineTo(leftX, lowerHipY)
        lineTo(leftX, shoulderY)
        close()
      }
    fillPaint.shader =
      LinearGradient(
        leftX,
        topY,
        cx,
        botY,
        intArrayOf(aCol(255, 224, 242, 254), aCol(255, 0, 245, 212), aCol(255, 56, 189, 248)),
        floatArrayOf(0f, 0.48f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawPath(leftBodyFacet, fillPaint)

    // Right deep sapphire shadow facet (#38BDF8 -> #0284C7 -> #0369A1)
    val rightBodyFacet =
      Path().apply {
        moveTo(cx, topY)
        lineTo(rightX, shoulderY)
        lineTo(rightX, lowerHipY)
        lineTo(cx, botY)
        lineTo(innerRightX, lowerHipY)
        lineTo(innerRightX, shoulderY)
        close()
      }
    fillPaint.shader =
      LinearGradient(
        cx,
        topY,
        rightX,
        botY,
        intArrayOf(aCol(255, 56, 189, 248), aCol(255, 2, 132, 199), aCol(255, 3, 105, 161)),
        floatArrayOf(0f, 0.52f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawPath(rightBodyFacet, fillPaint)

    // Bright central hexagonal table facet (#E0F2FE -> #38BDF8 -> #00F5D4)
    val centerTableFacet =
      Path().apply {
        moveTo(cx, topY + halfH * 0.22f)
        lineTo(innerRightX, shoulderY)
        lineTo(innerRightX, lowerHipY)
        lineTo(cx, botY - halfH * 0.22f)
        lineTo(innerLeftX, lowerHipY)
        lineTo(innerLeftX, shoulderY)
        close()
      }
    fillPaint.shader =
      LinearGradient(
        innerLeftX,
        topY,
        innerRightX,
        botY,
        intArrayOf(aCol(255, 240, 249, 255), aCol(255, 125, 211, 252), aCol(255, 0, 245, 212)),
        floatArrayOf(0f, 0.50f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawPath(centerTableFacet, fillPaint)

    // Upper crown specular highlight wedge
    val crownGlint =
      Path().apply {
        moveTo(cx, topY)
        lineTo(innerLeftX, shoulderY)
        lineTo(cx, cy - halfH * 0.14f)
        close()
      }
    fillPaint.shader = null
    fillPaint.color = aCol(235, 240, 249, 255)
    c.drawPath(crownGlint, fillPaint)

    // 3. Crisp #020617 outer silhouette ink rim
    strokePaint.strokeWidth = (r * 0.095f).coerceAtLeast(1.1f)
    strokePaint.color = aCol(245, 2, 6, 23)
    c.drawPath(fullCrystalPath, strokePaint)

    // 4. Bright #F0F9FF internal facet ridges
    strokePaint.strokeWidth = (r * 0.055f).coerceAtLeast(0.8f)
    strokePaint.color = aCol(235, 240, 249, 255)
    c.drawLine(cx, topY + halfH * 0.06f, innerLeftX, shoulderY, strokePaint)
    c.drawLine(innerLeftX, shoulderY, innerLeftX, lowerHipY, strokePaint)
    c.drawLine(innerLeftX, lowerHipY, cx, botY - halfH * 0.06f, strokePaint)
    c.drawLine(innerLeftX, shoulderY, leftX, shoulderY, strokePaint)
    strokePaint.color = aCol(200, 186, 230, 253)
    c.drawLine(cx, topY + halfH * 0.06f, innerRightX, shoulderY, strokePaint)
    c.drawLine(innerRightX, shoulderY, innerRightX, lowerHipY, strokePaint)
    c.drawLine(innerRightX, lowerHipY, cx, botY - halfH * 0.06f, strokePaint)
    c.drawLine(innerRightX, shoulderY, rightX, shoulderY, strokePaint)

    // 5. Twin sharp forked electric lightning filaments crackling along left and right flanks
    fun drawFlankLightning(sign: Float) {
      val bolt =
        Path().apply {
          moveTo(cx + sign * halfW * 0.72f, cy - halfH * 0.76f)
          lineTo(cx + sign * halfW * 1.48f, cy - halfH * 0.36f)
          lineTo(cx + sign * halfW * 1.06f, cy - halfH * 0.06f)
          lineTo(cx + sign * halfW * 1.56f, cy + halfH * 0.30f)
          lineTo(cx + sign * halfW * 0.84f, cy + halfH * 0.74f)
        }
      val fork =
        Path().apply {
          moveTo(cx + sign * halfW * 1.48f, cy - halfH * 0.36f)
          lineTo(cx + sign * halfW * 1.82f, cy - halfH * 0.14f)
          moveTo(cx + sign * halfW * 1.56f, cy + halfH * 0.30f)
          lineTo(cx + sign * halfW * 1.86f, cy + halfH * 0.08f)
        }
      // Outer cyan-blue sheath
      strokePaint.strokeWidth = (r * 0.125f).coerceAtLeast(1.3f)
      strokePaint.color = aCol(220, 56, 189, 248)
      c.drawPath(bolt, strokePaint)
      strokePaint.strokeWidth = (r * 0.095f).coerceAtLeast(1.0f)
      c.drawPath(fork, strokePaint)
      // White-ice lightning core
      strokePaint.strokeWidth = (r * 0.058f).coerceAtLeast(0.75f)
      strokePaint.color = aCol(255, 240, 249, 255)
      c.drawPath(bolt, strokePaint)
      strokePaint.strokeWidth = (r * 0.045f).coerceAtLeast(0.65f)
      c.drawPath(fork, strokePaint)
    }
    drawFlankLightning(-1f)
    drawFlankLightning(1f)
  }

  fun bake3dResonanceCrestIcon(sizePx: Int = 64): Bitmap {
    val cleanSize = sizePx.coerceIn(32, 256)
    tryDecodeAuthoredHub3dDrawable("RESONANCE_CRYSTAL", cleanSize)?.let { return it }
    return bakeSingleJaggedRiftShardBitmap(cleanSize)
  }

  /**
   * Draws ONE single, large, jewel-grade 3D Faceted Prismatic Shard Gem filling ~86% of icon bounds
   * so it remains razor-sharp from 13dp HUD readouts up to 64px store headers:
   * - Deep `#3B0764` shadow facet, `#9333EA` mid amethyst facet, `#E879F9` lit facet,
   *   `#FAE8FF` central crown table, crisp `#00F5D4` cyan prismatic rim highlight, and `#FFFFFF` gleam.
   */
  fun drawRiftShardGemIcon(
    c: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    alpha: Int = 255,
    recipeOverride: VisualElementRecipe? = null,
  ) {
    val rec =
      recipeOverride
        ?: runCatching { RiftVisualForgeState.getRecipe(ForgeElementTarget.CURRENCY_SHARD_ICON) }
          .getOrNull()
    val aFrac = (alpha.coerceIn(0, 255)) / 255f
    if (aFrac <= 0.005f || r <= 0.5f) return

    fun argbColor(baseAlpha: Int, col: Int): Int =
      Color.argb(
        (baseAlpha * aFrac).toInt().coerceIn(0, 255),
        Color.red(col),
        Color.green(col),
        Color.blue(col),
      )

    val isDefault = rec == null || rec.isFactoryDefault
    val gemR = r * (rec?.pixelScale ?: 1f).coerceIn(0.75f, 1.35f)
    val glowMult = (rec?.glowIntensity ?: 1f).coerceIn(0f, 2f)
    val borderMult = (rec?.borderWeight ?: 1f).coerceIn(0.6f, 2.0f)

    val deepShadowCol = if (isDefault) Color.parseColor("#3B0764") else rec!!.primaryColorInt
    val midVioletCol = if (isDefault) Color.parseColor("#9333EA") else rec!!.trimColorInt
    val litMagentaCol = if (isDefault) Color.parseColor("#E879F9") else rec!!.glowColorInt
    val crownTableCol = Color.parseColor("#FAE8FF")
    val cyanRimCol = Color.parseColor("#00F5D4")

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val strokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
      }

    // 1. Subtle prismatic refraction halo behind the single gem
    if (glowMult > 0.05f) {
      fillPaint.shader =
        RadialGradient(
          cx,
          cy,
          (gemR * 1.12f).coerceAtLeast(1f),
          intArrayOf(
            argbColor((108 * glowMult).toInt().coerceIn(0, 230), litMagentaCol),
            argbColor((52 * glowMult).toInt().coerceIn(0, 175), cyanRimCol),
            argbColor(0, deepShadowCol),
          ),
          floatArrayOf(0f, 0.64f, 1f),
          Shader.TileMode.CLAMP,
        )
      c.drawCircle(cx, cy, gemR * 1.12f, fillPaint)
      fillPaint.shader = null
    }

    // Single bold 6-vertex cleaved prismatic crystal geometry (~86% of icon bounds)
    val topX = cx
    val topY = cy - gemR * 0.98f
    val botX = cx
    val botY = cy + gemR * 0.98f
    val ulX = cx - gemR * 0.68f
    val ulY = cy - gemR * 0.28f
    val urX = cx + gemR * 0.68f
    val urY = cy - gemR * 0.28f
    val llX = cx - gemR * 0.50f
    val llY = cy + gemR * 0.42f
    val lrX = cx + gemR * 0.50f
    val lrY = cy + gemR * 0.42f

    // Inner crown table vertices
    val tTopX = cx - gemR * 0.04f
    val tTopY = cy - gemR * 0.52f
    val tLeftX = cx - gemR * 0.28f
    val tLeftY = cy - gemR * 0.14f
    val tRightX = cx + gemR * 0.24f
    val tRightY = cy - gemR * 0.12f
    val tBotX = cx + gemR * 0.02f
    val tBotY = cy + gemR * 0.36f

    val outerHull =
      Path().apply {
        moveTo(topX, topY)
        lineTo(urX, urY)
        lineTo(lrX, lrY)
        lineTo(botX, botY)
        lineTo(llX, llY)
        lineTo(ulX, ulY)
        close()
      }

    // Base shadow fill (#3B0764)
    fillPaint.color = argbColor(255, deepShadowCol)
    c.drawPath(outerHull, fillPaint)

    // Upper-left bright lit facet (#E879F9)
    val upperLeftFacet =
      Path().apply {
        moveTo(topX, topY)
        lineTo(tTopX, tTopY)
        lineTo(tLeftX, tLeftY)
        lineTo(ulX, ulY)
        close()
      }
    fillPaint.color = argbColor(255, litMagentaCol)
    c.drawPath(upperLeftFacet, fillPaint)

    // Mid-left amethyst facet (#9333EA -> #E879F9)
    val midLeftFacet =
      Path().apply {
        moveTo(ulX, ulY)
        lineTo(tLeftX, tLeftY)
        lineTo(tBotX, tBotY)
        lineTo(llX, llY)
        close()
      }
    fillPaint.shader =
      LinearGradient(
        ulX,
        ulY,
        llX,
        llY,
        intArrayOf(argbColor(255, litMagentaCol), argbColor(255, midVioletCol)),
        null,
        Shader.TileMode.CLAMP,
      )
    c.drawPath(midLeftFacet, fillPaint)
    fillPaint.shader = null

    // Lower-left keel facet (#9333EA)
    val lowerLeftFacet =
      Path().apply {
        moveTo(llX, llY)
        lineTo(tBotX, tBotY)
        lineTo(botX, botY)
        close()
      }
    fillPaint.color = argbColor(255, midVioletCol)
    c.drawPath(lowerLeftFacet, fillPaint)

    // Upper-right cyan-refracted facet (#9333EA -> #00F5D4)
    val upperRightFacet =
      Path().apply {
        moveTo(topX, topY)
        lineTo(urX, urY)
        lineTo(tRightX, tRightY)
        lineTo(tTopX, tTopY)
        close()
      }
    fillPaint.shader =
      LinearGradient(
        topX,
        topY,
        urX,
        urY,
        intArrayOf(argbColor(255, midVioletCol), argbColor(235, cyanRimCol)),
        null,
        Shader.TileMode.CLAMP,
      )
    c.drawPath(upperRightFacet, fillPaint)
    fillPaint.shader = null

    // Mid-right deep refraction facet (#9333EA -> #3B0764)
    val midRightFacet =
      Path().apply {
        moveTo(urX, urY)
        lineTo(lrX, lrY)
        lineTo(tBotX, tBotY)
        lineTo(tRightX, tRightY)
        close()
      }
    fillPaint.shader =
      LinearGradient(
        urX,
        urY,
        lrX,
        botY,
        intArrayOf(argbColor(255, midVioletCol), argbColor(255, deepShadowCol)),
        null,
        Shader.TileMode.CLAMP,
      )
    c.drawPath(midRightFacet, fillPaint)
    fillPaint.shader = null

    // Central high-luminance prismatic crown table (#FAE8FF -> #E879F9)
    val crownTable =
      Path().apply {
        moveTo(tTopX, tTopY)
        lineTo(tRightX, tRightY)
        lineTo(tBotX, tBotY)
        lineTo(tLeftX, tLeftY)
        close()
      }
    fillPaint.shader =
      LinearGradient(
        tLeftX,
        tTopY,
        tRightX,
        tBotY,
        intArrayOf(argbColor(255, Color.WHITE), argbColor(245, crownTableCol), argbColor(235, litMagentaCol)),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawPath(crownTable, fillPaint)
    fillPaint.shader = null

    // Crisp internal facet ridges (#FFFFFF)
    strokePaint.strokeWidth = (gemR * 0.068f * borderMult).coerceAtLeast(1.0f)
    strokePaint.color = argbColor(235, Color.WHITE)
    c.drawPath(crownTable, strokePaint)
    c.drawLine(topX, topY, tTopX, tTopY, strokePaint)
    c.drawLine(ulX, ulY, tLeftX, tLeftY, strokePaint)
    strokePaint.color = argbColor(175, crownTableCol)
    c.drawLine(tBotX, tBotY, botX, botY, strokePaint)
    c.drawLine(urX, urY, tRightX, tRightY, strokePaint)

    // Outer crystal silhouette: #F0ABFC left bevel + #00F5D4 cyan specular right rim
    strokePaint.strokeWidth = (gemR * 0.088f * borderMult).coerceAtLeast(1.25f)
    val leftBevel =
      Path().apply {
        moveTo(botX, botY)
        lineTo(llX, llY)
        lineTo(ulX, ulY)
        lineTo(topX, topY)
      }
    strokePaint.color = argbColor(250, Color.parseColor("#F0ABFC"))
    c.drawPath(leftBevel, strokePaint)

    val rightCyanRim =
      Path().apply {
        moveTo(topX, topY)
        lineTo(urX, urY)
        lineTo(lrX, lrY)
        lineTo(botX, botY)
      }
    strokePaint.color = argbColor(255, cyanRimCol)
    c.drawPath(rightCyanRim, strokePaint)

    // Crisp white specular star-gleam on upper-left crown shoulder
    val gleamX = cx - gemR * 0.24f
    val gleamY = cy - gemR * 0.42f
    fillPaint.color = argbColor(255, Color.WHITE)
    c.drawCircle(gleamX, gleamY, (gemR * 0.095f).coerceAtLeast(1.1f), fillPaint)
  }

  /**
   * Bakes ONE single jewel-grade 3D Faceted Prismatic Shard Gem (`riftShardIconBitmap`) filling
   * ~86% of the 64x64 frame so it remains crystal-clear down to 13dp–16dp HUD & header badges.
   */
  fun bake3dRiftShardIcon(sizePx: Int = 64): Bitmap {
    val cleanSize = sizePx.coerceIn(32, 256)
    tryDecodeAuthoredHub3dDrawable("SHARD_STORE", cleanSize)?.let { return it }
    val bmp = Bitmap.createBitmap(cleanSize, cleanSize, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = cleanSize * 0.5f
    val cy = cleanSize * 0.5f
    drawRiftShardGemIcon(c, cx, cy, cleanSize * 0.43f, alpha = 255)
    return bmp
  }

  /**
   * Bakes the 2.5D beveled hexagonal Gunmetal/Emerald Containment Supply Pod frame (`160x160`)
   * with 3D metallic corner clamps, recessed dark-glass core window, and specular rim catchlights,
   * driven live by `ForgeElementTarget.SUPPLY_CRATE` in `STAR FORGE`.
   */
  fun bakeSupplyPodFrameBitmap(sizePx: Int = 160): Bitmap {
    val rec = runCatching { RiftVisualForgeState.getRecipe(ForgeElementTarget.SUPPLY_CRATE) }.getOrNull()
    val useCustom = rec != null && !rec.isFactoryDefault
    if (!useCustom) {
      tryDecodeAuthoredDrawable(
        listOf("pod_supply_3d", "pod_crate_3d", "pod_supply"),
        sizePx,
      )?.let { return it }
    }
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val u = sizePx / 128f
    val primaryCol = if (useCustom) rec!!.primaryColorInt else Color.parseColor("#050C18")
    val trimCol = if (useCustom) rec!!.trimColorInt else Color.parseColor("#10B981")
    val glowCol = if (useCustom) rec!!.glowColorInt else Color.parseColor("#00F5D4")
    val borderMult = (rec?.borderWeight ?: 1f).coerceIn(0.55f, 2.2f)
    val opacityFrac = (rec?.surfaceOpacity ?: 0.94f).coerceIn(0.35f, 1.0f)
    val rOuter = sizePx * 0.44f
    val rMid = sizePx * 0.39f
    val rInner = sizePx * 0.33f
    val cornerEffectOuter = CornerPathEffect(sizePx * 0.105f)
    val cornerEffectInner = CornerPathEffect(sizePx * 0.082f)

    fun hexPath(rad: Float): Path {
      val p = Path()
      for (i in 0 until 6) {
        val a = (i * PI / 3.0 - PI / 6.0).toFloat()
        val px = cx + cos(a) * rad
        val py = cy + sin(a) * rad
        if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
      }
      p.close()
      return p
    }

    val outerHex = hexPath(rOuter)
    val midHex = hexPath(rMid)
    val innerHex = hexPath(rInner)

    // 1. Calm outer powerup aura + stepped under-pod ambient occlusion shadow
    c.drawCircle(
      cx,
      cy,
      sizePx * 0.485f,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            sizePx * 0.485f,
            intArrayOf(
              Color.argb(64, Color.red(glowCol), Color.green(glowCol), Color.blue(glowCol)),
              Color.argb(24, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol)),
              Color.argb(0, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol)),
            ),
            floatArrayOf(0f, 0.66f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )
    c.save()
    c.translate(2.2f * u, 2.6f * u)
    c.drawPath(
      outerHex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        pathEffect = cornerEffectOuter
        color = Color.argb(185, 2, 6, 16)
      },
    )
    c.restore()

    // 2. Key-lit top-left L=(-0.58,-0.62,0.53) 5-stop brushed gunmetal/titanium outer containment pod
    val armorPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        pathEffect = cornerEffectOuter
        shader =
          LinearGradient(
            cx - rOuter * 0.95f,
            cy - rOuter * 1.02f,
            cx + rOuter * 0.95f,
            cy + rOuter * 1.02f,
            intArrayOf(
              Color.parseColor("#CBD5E1"),
              Color.parseColor("#64748B"),
              Color.parseColor("#334155"),
              Color.parseColor("#0F172A"),
              Color.parseColor("#040812"),
            ),
            floatArrayOf(0f, 0.22f, 0.48f, 0.78f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawPath(outerHex, armorPaint)

    // Stepped recessed mid-bevel trench (AO contact groove)
    c.drawPath(
      midHex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        pathEffect = cornerEffectInner
        strokeWidth = 1.6f * u
        color = Color.argb(190, 3, 7, 18)
      },
    )

    // Crisp outer outline + directional top-left Blinn-Phong specular catchlight
    c.drawPath(
      outerHex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        pathEffect = cornerEffectOuter
        strokeWidth = 2.3f * u * borderMult
        color = Color.parseColor("#030712")
      },
    )
    c.drawPath(
      outerHex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        pathEffect = cornerEffectOuter
        strokeWidth = 1.25f * u * borderMult
        shader =
          LinearGradient(
            cx - rOuter,
            cy - rOuter,
            cx + rOuter * 0.65f,
            cy + rOuter * 0.65f,
            intArrayOf(
              Color.argb(225, 248, 250, 252),
              Color.argb(115, 186, 230, 253),
              Color.argb(0, 15, 23, 42),
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )

    // 3. Recessed polarized dark-glass containment core window + specular sky-glint reflection
    c.drawPath(
      innerHex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        pathEffect = cornerEffectInner
        shader =
          RadialGradient(
            cx - rInner * 0.24f,
            cy - rInner * 0.26f,
            rInner * 1.28f,
            intArrayOf(
              Color.argb((215 * opacityFrac).roundToInt().coerceIn(90, 245), 14, 34, 58),
              Color.argb(
                (232 * opacityFrac).roundToInt().coerceIn(95, 248),
                Color.red(primaryCol),
                Color.green(primaryCol),
                Color.blue(primaryCol),
              ),
              Color.argb(248, 2, 5, 12),
            ),
            floatArrayOf(0f, 0.56f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )
    c.drawCircle(
      cx,
      cy,
      rInner * 0.94f,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            rInner * 0.96f,
            intArrayOf(
              Color.argb(88, Color.red(glowCol), Color.green(glowCol), Color.blue(glowCol)),
              Color.argb(36, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol)),
              Color.argb(0, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol)),
            ),
            floatArrayOf(0f, 0.64f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )

    // Polarized curved glass reflection streak across upper-left window quadrant
    val glassGlintRect = RectF(cx - rInner * 0.76f, cy - rInner * 0.76f, cx + rInner * 0.76f, cy + rInner * 0.76f)
    c.drawArc(
      glassGlintRect,
      198f,
      54f,
      false,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 1.65f * u
        color = Color.argb(148, 248, 250, 252)
      },
    )

    // Deep contact AO ring recessed along the inner containment core window + glowing bezel
    c.drawPath(
      innerHex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        pathEffect = cornerEffectInner
        strokeWidth = 3.6f * u * borderMult
        color = Color.argb(195, 2, 6, 16)
      },
    )
    c.drawPath(
      innerHex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        pathEffect = cornerEffectInner
        strokeWidth = 1.95f * u * borderMult
        color = glowCol
      },
    )

    // 4. Six 3D Metallic Corner Clamps + Blinn-Phong Specular Catchlights + Edge Energy Conduits
    val clampFillPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - rOuter,
            cy - rOuter,
            cx + rOuter,
            cy + rOuter,
            intArrayOf(Color.parseColor("#F8FAFC"), Color.parseColor("#64748B"), Color.parseColor("#0F172A")),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val clampStrokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.25f * u
        color = Color.parseColor("#030712")
      }
    val clampSpecPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 1.05f * u
        color = Color.argb(215, 248, 250, 252)
      }
    val clampRect = RectF()
    for (i in 0 until 6) {
      val vertDeg = i * 60f - 30f
      c.save()
      c.translate(cx, cy)
      c.rotate(vertDeg)
      clampRect.set(rInner * 0.90f, -4.4f * u, rOuter * 0.97f, 4.4f * u)
      c.drawRoundRect(clampRect, 2.2f * u, 2.2f * u, clampFillPaint)
      c.drawRoundRect(clampRect, 2.2f * u, 2.2f * u, clampStrokePaint)
      c.drawLine(rInner * 0.93f, -2.5f * u, rOuter * 0.94f, -2.5f * u, clampSpecPaint)
      c.restore()
    }

    val arcRect = RectF(cx - rOuter * 0.89f, cy - rOuter * 0.89f, cx + rOuter * 0.89f, cy + rOuter * 0.89f)
    val accentArcPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 2.1f * u * borderMult
        color = Color.argb(205, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol))
      }
    val nodePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    for (i in 0 until 6) {
      val midEdgeDeg = i * 60f - 8f
      c.drawArc(arcRect, midEdgeDeg, 16f, false, accentArcPaint)

      val midEdgeA = ((i * 60.0) * PI / 180.0).toFloat()
      val nx = cx + cos(midEdgeA) * (rOuter * 0.89f)
      val ny = cy + sin(midEdgeA) * (rOuter * 0.89f)
      nodePaint.color = glowCol
      c.drawCircle(nx, ny, 2.15f * u, nodePaint)
      nodePaint.color = Color.parseColor("#F8FAFC")
      c.drawCircle(nx, ny, 1.0f * u, nodePaint)
    }

    return bmp
  }

  /**
   * Returns a cached 224x224 5-stop metallic/basalt 3D Space Obstacle sprite across 4 distinct seed variants.
   */
  fun getSpaceObstacleBitmap(type: SpaceObstacleType, variant: Int): Bitmap {
    val v = variant and 3
    val key = (type.ordinal shl 4) or v
    synchronized(cacheLock) {
      spaceObstacleBitmapCache[key]?.let { return it }
    }
    val baked = bakeSpaceObstacleBitmap(type, v, 224)
    synchronized(cacheLock) {
      spaceObstacleBitmapCache[key]?.let { return it }
      spaceObstacleBitmapCache[key] = baked
      return baked
    }
  }

  fun bakeSpaceObstacleBitmap(type: SpaceObstacleType, variant: Int, sizePx: Int = 224): Bitmap {
    val v = variant and 3
    val target =
      when (type) {
        SpaceObstacleType.CRYSTAL_ASTEROID -> ForgeElementTarget.OBSTACLE_SPACE_ASTEROID
        SpaceObstacleType.ORBITAL_STATION -> ForgeElementTarget.OBSTACLE_ORBITAL_STATION
        SpaceObstacleType.ASTEROID_STATION -> ForgeElementTarget.OBSTACLE_ASTEROID_STATION
        SpaceObstacleType.FLOATING_DEBRIS -> ForgeElementTarget.OBSTACLE_FLOATING_DEBRIS
        SpaceObstacleType.PERMANENT_BARRIER -> ForgeElementTarget.PLACED_STASIS_BARRIER
      }
    val rec = runCatching { RiftVisualForgeState.getRecipe(target) }.getOrNull()
    val useCustom = rec != null && !rec.isFactoryDefault
    if (!useCustom && !lowGraphicsMode) {
      val styleSlug = obstacleStyleSlug(type)
      tryDecodeAuthoredDrawable(
        listOf("obs_${styleSlug}_${v}_3d", "obs_${styleSlug}_${v}"),
        sizePx,
      )?.let { return it }
      if (v >= 2) {
        val baseAuthored =
          tryDecodeAuthoredDrawable(
            listOf("obs_${styleSlug}_${v and 1}_3d", "obs_${styleSlug}_${v and 1}"),
            sizePx,
          )
        if (baseAuthored != null) {
          val rotated = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
          val rc = Canvas(rotated)
          val rotDeg = if (v == 2) 90f else 180f
          rc.save()
          rc.rotate(rotDeg, sizePx * 0.5f, sizePx * 0.5f)
          rc.drawBitmap(baseAuthored, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
          rc.restore()
          baseAuthored.recycle()
          return rotated
        }
      }
      tryDecodeAuthoredDrawable(
        listOf("obs_${styleSlug}_0_3d", "obs_${styleSlug}_3d"),
        sizePx,
      )?.let { return it }
    }
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val r = sizePx * 0.43f * (rec?.pixelScale ?: 1f).coerceIn(0.68f, 1.08f)
    val primaryCol = rec?.primaryColorInt ?: Color.parseColor("#0B1324")
    val trimCol = rec?.trimColorInt ?: Color.parseColor("#38BDF8")
    val glowCol = rec?.glowColorInt ?: Color.parseColor("#00F5D4")
    val borderMult = (rec?.borderWeight ?: 1f).coerceIn(0.45f, 2.3f)
    val glowMult = (rec?.glowIntensity ?: 1f).coerceIn(0f, 2.4f)
    val rimDepth = (rec?.rimLightDepth ?: 0.80f).coerceIn(0.15f, 1.5f)
    val styleIdx = (rec?.geometryStyle ?: 0).coerceIn(0, 3)

    fun mixRgb(cA: Int, cB: Int, t: Float): Int {
      val f = t.coerceIn(0f, 1f)
      return Color.rgb(
        (Color.red(cA) + (Color.red(cB) - Color.red(cA)) * f).roundToInt().coerceIn(0, 255),
        (Color.green(cA) + (Color.green(cB) - Color.green(cA)) * f).roundToInt().coerceIn(0, 255),
        (Color.blue(cA) + (Color.blue(cB) - Color.blue(cA)) * f).roundToInt().coerceIn(0, 255),
      )
    }

    // 5-Stop Brushed Titanium / Gunmetal Station Armor Palette (key-lit L=(-0.58,-0.62,0.53))
    val metalStop0 = if (useCustom) mixRgb(Color.parseColor("#E2E8F0"), trimCol, 0.34f) else Color.parseColor("#E2E8F0")
    val metalStop1 = if (useCustom) mixRgb(Color.parseColor("#64748B"), trimCol, 0.32f) else Color.parseColor("#64748B")
    val metalStop2 = if (useCustom) mixRgb(Color.parseColor("#334155"), primaryCol, 0.46f) else Color.parseColor("#334155")
    val metalStop3 = if (useCustom) mixRgb(Color.parseColor("#162032"), primaryCol, 0.62f) else Color.parseColor("#162032")
    val metalStop4 = if (useCustom) mixRgb(Color.parseColor("#050A14"), primaryCol, 0.74f) else Color.parseColor("#050A14")

    // 5-Stop Directional Normal-Lit Deep-Space Basalt Rock Palette
    val rockStop0 = if (useCustom) mixRgb(Color.parseColor("#788A9F"), trimCol, 0.30f) else Color.parseColor("#788A9F")
    val rockStop1 = if (useCustom) mixRgb(Color.parseColor("#475569"), trimCol, 0.24f) else Color.parseColor("#475569")
    val rockStop2 = if (useCustom) mixRgb(Color.parseColor("#243247"), primaryCol, 0.44f) else Color.parseColor("#243247")
    val rockStop3 = if (useCustom) mixRgb(Color.parseColor("#111B2E"), primaryCol, 0.60f) else Color.parseColor("#111B2E")
    val rockStop4 = if (useCustom) mixRgb(Color.parseColor("#040812"), primaryCol, 0.76f) else Color.parseColor("#040812")

    val aoShadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(175, 2, 5, 14)
      }
    val metalArmorFill =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.90f,
            cy - r * 0.98f,
            cx + r * 0.90f,
            cy + r * 0.98f,
            intArrayOf(metalStop0, metalStop1, metalStop2, metalStop3, metalStop4),
            floatArrayOf(0f, 0.20f, 0.48f, 0.78f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val basaltFill =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.92f,
            cy - r * 1.02f,
            cx + r * 0.92f,
            cy + r * 1.02f,
            intArrayOf(rockStop0, rockStop1, rockStop2, rockStop3, rockStop4),
            floatArrayOf(0f, 0.19f, 0.46f, 0.76f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val darkOutline =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 2.6f * borderMult
        color = Color.parseColor("#030712")
      }
    val seamStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 1.55f * borderMult
        color = Color.argb(205, 6, 11, 22)
      }
    val specHighlightStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        strokeWidth = (1.85f * rimDepth).coerceIn(1.1f, 3.2f)
        color = Color.argb((220 * rimDepth.coerceIn(0.35f, 1.15f)).roundToInt().coerceIn(75, 248), 248, 250, 252)
      }
    val conduitGlow =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5.6f * borderMult
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color =
          Color.argb(
            (122 * glowMult).roundToInt().coerceIn(0, 245),
            Color.red(glowCol),
            Color.green(glowCol),
            Color.blue(glowCol),
          )
      }
    val conduitCore =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.25f * borderMult
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = glowCol
      }
    val hotSpineStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * borderMult
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.parseColor("#F8FAFC")
      }

    fun drawRecessedCrater(crX: Float, crY: Float, crR: Float) {
      val pitPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          shader =
            RadialGradient(
              crX - crR * 0.28f,
              crY - crR * 0.30f,
              crR * 1.22f,
              intArrayOf(
                Color.parseColor("#02050D"),
                Color.parseColor("#060D1A"),
                rockStop4,
                rockStop2,
              ),
              floatArrayOf(0f, 0.38f, 0.72f, 1f),
              Shader.TileMode.CLAMP,
            )
        }
      c.drawCircle(crX, crY, crR, pitPaint)
      val craterRect = RectF(crX - crR, crY - crR, crX + crR, crY + crR)
      // Deep AO upper-left crater overhang shadow
      c.drawArc(
        craterRect,
        138f,
        170f,
        false,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = (crR * 0.22f).coerceAtLeast(1.4f)
          strokeCap = Paint.Cap.ROUND
          color = Color.argb(235, 2, 6, 16)
        },
      )
      // Crisp key-lit lower-right crater rim catchlight
      c.drawArc(
        craterRect,
        -38f,
        152f,
        false,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = (crR * 0.17f).coerceAtLeast(1.25f)
          strokeCap = Paint.Cap.ROUND
          color = mixRgb(rockStop0, Color.parseColor("#E2E8F0"), 0.42f)
        },
      )
    }

    when (type) {
      SpaceObstacleType.ORBITAL_STATION -> {
        val spokeCount = if (v % 2 == 1 || styleIdx == 2) 6 else 4
        val baseRotDeg = v * 22.5f + styleIdx * 12f
        c.save()
        c.translate(cx, cy)
        c.rotate(baseRotDeg)

        val localMetalFill =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader =
              LinearGradient(
                -r * 0.9f,
                -r * 0.95f,
                r * 0.9f,
                r * 0.95f,
                intArrayOf(metalStop0, metalStop1, metalStop2, metalStop3, metalStop4),
                floatArrayOf(0f, 0.22f, 0.50f, 0.78f, 1f),
                Shader.TileMode.CLAMP,
              )
          }

        // 1. 4 Protruding Solar / Radiator Vane Fins beyond the outer ring
        val finOffsetRad = (PI / spokeCount).toFloat()
        val finFill =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = mixRgb(metalStop3, trimCol, 0.32f)
          }
        val finGridStroke =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.25f
            color = Color.argb(165, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol))
          }
        for (f in 0 until 4) {
          val fa = f * (PI.toFloat() * 0.5f) + finOffsetRad
          c.save()
          c.rotate(fa * (180f / PI.toFloat()))
          val finRect = RectF(r * 0.79f, -r * 0.088f, r * 0.985f, r * 0.088f)
          c.drawRoundRect(finRect, 4f, 4f, finFill)
          c.drawRoundRect(finRect, 4f, 4f, darkOutline)
          c.drawLine(r * 0.82f, 0f, r * 0.955f, 0f, finGridStroke)
          c.drawLine(r * 0.885f, -r * 0.072f, r * 0.885f, r * 0.072f, finGridStroke)
          c.restore()
        }

        // 2. 4 or 6 Armored Radial Docking Spokes + Docking Clamps with AO shadow
        for (s in 0 until spokeCount) {
          val sa = s * (360f / spokeCount)
          c.save()
          c.rotate(sa)
          val spokeRect = RectF(r * 0.24f, -r * 0.078f, r * 0.86f, r * 0.078f)
          c.drawRoundRect(RectF(spokeRect.left + 2f, spokeRect.top + 2.5f, spokeRect.right + 2f, spokeRect.bottom + 2.5f), 4f, 4f, aoShadowPaint)
          c.drawRoundRect(spokeRect, 4f, 4f, localMetalFill)
          c.drawRoundRect(spokeRect, 4f, 4f, darkOutline)
          c.drawLine(r * 0.30f, -r * 0.048f, r * 0.80f, -r * 0.048f, specHighlightStroke)
          c.drawLine(r * 0.32f, 0f, r * 0.78f, 0f, conduitCore)
          // Outer docking collar pod
          val podRect = RectF(r * 0.83f, -r * 0.108f, r * 0.945f, r * 0.108f)
          c.drawRoundRect(podRect, 4f, 4f, localMetalFill)
          c.drawRoundRect(podRect, 4f, 4f, darkOutline)
          c.restore()
        }

        // 3. Outer Docking Torus (0.86r) with AO drop shadow + 5-stop Metallic Shading + Illuminated Window Arrays
        val outerRingPath =
          Path().apply {
            fillType = Path.FillType.EVEN_ODD
            addCircle(0f, 0f, r * 0.86f, Path.Direction.CW)
            addCircle(0f, 0f, r * 0.67f, Path.Direction.CW)
          }
        c.save()
        c.translate(2.4f, 2.8f)
        c.drawPath(outerRingPath, aoShadowPaint)
        c.restore()
        c.drawPath(outerRingPath, localMetalFill)
        c.drawCircle(0f, 0f, r * 0.86f, darkOutline)
        c.drawCircle(0f, 0f, r * 0.67f, darkOutline)
        c.drawCircle(0f, 0f, r * 0.765f, seamStroke)
        // Upper-left specular rim on outer torus
        val torusSpecRect = RectF(-r * 0.845f, -r * 0.845f, r * 0.845f, r * 0.845f)
        c.drawArc(torusSpecRect, 152f, 150f, false, specHighlightStroke)
        // Recessed mechanical panel seams around outer torus
        for (seg in 0 until 12) {
          val a = seg * (PI.toFloat() / 6f)
          c.drawLine(
            cos(a) * r * 0.68f,
            sin(a) * r * 0.68f,
            cos(a) * r * 0.85f,
            sin(a) * r * 0.85f,
            seamStroke,
          )
        }

        // 16 Lit Cyan / Sovereign-Gold Habitat Micro-Windows around the Promenade Deck
        val winPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (wIdx in 0 until 16) {
          val wa = (wIdx + 0.5f) * (PI.toFloat() / 8f)
          val wx = cos(wa) * (r * 0.765f)
          val wy = sin(wa) * (r * 0.765f)
          val winCol = if ((wIdx + v) % 3 == 0) Color.parseColor("#FACC15") else glowCol
          winPaint.color = Color.argb(95, Color.red(winCol), Color.green(winCol), Color.blue(winCol))
          c.drawCircle(wx, wy, r * 0.038f, winPaint)
          winPaint.color = winCol
          c.drawCircle(wx, wy, r * 0.023f, winPaint)
          winPaint.color = Color.WHITE
          c.drawCircle(wx, wy, r * 0.010f, winPaint)
        }

        // Inner Command Ring (0.51r)
        val innerRingPath =
          Path().apply {
            fillType = Path.FillType.EVEN_ODD
            addCircle(0f, 0f, r * 0.51f, Path.Direction.CW)
            addCircle(0f, 0f, r * 0.37f, Path.Direction.CW)
          }
        c.save()
        c.translate(1.8f, 2.2f)
        c.drawPath(innerRingPath, aoShadowPaint)
        c.restore()
        c.drawPath(innerRingPath, localMetalFill)
        c.drawCircle(0f, 0f, r * 0.51f, darkOutline)
        c.drawCircle(0f, 0f, r * 0.37f, darkOutline)
        c.drawArc(RectF(-r * 0.495f, -r * 0.495f, r * 0.495f, r * 0.495f), 155f, 140f, false, specHighlightStroke)
        c.drawCircle(
          0f,
          0f,
          r * 0.44f,
          Paint(conduitCore).apply { strokeWidth = 1.65f * borderMult },
        )

        // 4. Central 5-Stop Armored Command Dome + Glowing Reactor Core
        val domeR = r * 0.28f
        c.drawCircle(1.8f, 2.0f, domeR, aoShadowPaint)
        c.drawCircle(0f, 0f, domeR, localMetalFill)
        c.drawCircle(0f, 0f, domeR, darkOutline)
        val coreDomeGlow =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader =
              RadialGradient(
                -domeR * 0.24f,
                -domeR * 0.24f,
                domeR * 0.96f,
                intArrayOf(
                  Color.WHITE,
                  Color.parseColor("#E0F2FE"),
                  glowCol,
                  trimCol,
                  metalStop4,
                ),
                floatArrayOf(0f, 0.22f, 0.52f, 0.80f, 1f),
                Shader.TileMode.CLAMP,
              )
          }
        c.drawCircle(0f, 0f, domeR * 0.68f, coreDomeGlow)
        c.restore()
      }

      SpaceObstacleType.ASTEROID_STATION -> {
        // Asymmetric 12..14-vertex Craggy Dark-Basalt Asteroid + Recessed Brushed-Titanium Hangar Outpost
        val rockProfiles =
          arrayOf(
            floatArrayOf(0.96f, 0.86f, 0.94f, 0.79f, 0.91f, 0.84f, 0.97f, 0.81f, 0.90f, 0.77f, 0.93f, 0.85f),
            floatArrayOf(0.89f, 0.97f, 0.82f, 0.93f, 0.78f, 0.95f, 0.85f, 0.91f, 0.79f, 0.96f, 0.84f, 0.88f, 0.92f),
            floatArrayOf(0.94f, 0.80f, 0.90f, 0.97f, 0.83f, 0.88f, 0.95f, 0.77f, 0.92f, 0.86f, 0.96f, 0.82f),
            floatArrayOf(0.86f, 0.94f, 0.88f, 0.78f, 0.96f, 0.83f, 0.91f, 0.95f, 0.80f, 0.89f, 0.97f, 0.84f, 0.90f, 0.81f),
          )
        val radii = rockProfiles[v]
        val vCount = radii.size
        val rockPath = Path()
        val rockPtsX = FloatArray(vCount)
        val rockPtsY = FloatArray(vCount)
        for (i in 0 until vCount) {
          val a = (i * (PI * 2.0 / vCount) + v * 0.35 + styleIdx * 0.22).toFloat()
          rockPtsX[i] = cx + cos(a) * r * radii[i]
          rockPtsY[i] = cy + sin(a) * r * radii[i]
          if (i == 0) rockPath.moveTo(rockPtsX[i], rockPtsY[i]) else rockPath.lineTo(rockPtsX[i], rockPtsY[i])
        }
        rockPath.close()
        c.save()
        c.translate(2.5f, 3.0f)
        c.drawPath(rockPath, aoShadowPaint)
        c.restore()
        c.drawPath(rockPath, basaltFill)

        // Sculpted normal-lit basalt facet planes + upper-left sunlit ridge bevel
        val facetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val ridgePath = Path()
        for (i in 0 until vCount) {
          val px = rockPtsX[i]
          val py = rockPtsY[i]
          val nx = rockPtsX[(i + 1) % vCount]
          val ny = rockPtsY[(i + 1) % vCount]
          val midX = (px + nx) * 0.5f - cx
          val midY = (py + ny) * 0.5f - cy
          val len = kotlin.math.hypot(midX, midY).coerceAtLeast(1f)
          val ndotl = ((-midX / len) * 0.58f + (-midY / len) * 0.62f + 0.28f).coerceIn(-0.6f, 1f)
          val facetTri =
            Path().apply {
              moveTo(cx, cy)
              lineTo(px, py)
              lineTo(nx, ny)
              close()
            }
          facetPaint.color =
            if (ndotl >= 0.15f) {
              Color.argb((ndotl * 52f).roundToInt().coerceIn(8, 56), 226, 232, 240)
            } else {
              Color.argb(((-ndotl + 0.25f) * 68f).roundToInt().coerceIn(10, 74), 2, 6, 18)
            }
          c.drawPath(facetTri, facetPaint)

          if ((px + nx) * 0.5f <= cx + r * 0.18f && (py + ny) * 0.5f <= cy + r * 0.18f) {
            ridgePath.moveTo(px, py)
            ridgePath.lineTo(nx, ny)
          }
          if (i % 2 == 0) {
            c.drawLine(px, py, cx + (px - cx) * 0.42f, cy + (py - cy) * 0.42f, seamStroke)
          }
        }
        c.drawPath(ridgePath, specHighlightStroke)
        c.drawPath(rockPath, darkOutline)

        // 3 Shaded 3D Recessed Craters on the Basalt Shell
        drawRecessedCrater(cx - r * 0.46f, cy - r * 0.36f, r * 0.15f)
        drawRecessedCrater(cx - r * 0.38f, cy + r * 0.42f, r * 0.18f)
        drawRecessedCrater(cx + r * 0.34f, cy + r * 0.48f, r * 0.13f)

        // Recessed Brushed-Titanium Hangar Bay Trench + Lit Command Windows + Geodesic Sensor Dome
        c.save()
        c.translate(cx, cy)
        c.rotate(v * 18f - 12f)

        val deckCollarRect = RectF(-r * 0.16f, -r * 0.38f, r * 0.68f, r * 0.34f)
        c.drawRoundRect(RectF(deckCollarRect.left + 2.5f, deckCollarRect.top + 3f, deckCollarRect.right + 2.5f, deckCollarRect.bottom + 3f), 9f, 9f, aoShadowPaint)
        c.drawRoundRect(deckCollarRect, 9f, 9f, metalArmorFill)
        c.drawRoundRect(deckCollarRect, 9f, 9f, darkOutline)
        c.drawLine(deckCollarRect.left + 6f, deckCollarRect.top + 3f, deckCollarRect.right - 6f, deckCollarRect.top + 3f, specHighlightStroke)

        val trenchRect = RectF(-r * 0.06f, -r * 0.25f, r * 0.60f, r * 0.21f)
        c.drawRoundRect(
          trenchRect,
          6f,
          6f,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#030712")
          },
        )
        c.drawRoundRect(
          trenchRect,
          6f,
          6f,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.65f * borderMult
            color = trimCol
          },
        )
        // Hangar forcefield shimmer + illuminated runway landing-strip guide beacons
        c.drawRoundRect(
          RectF(trenchRect.left + 4f, trenchRect.top + 4f, trenchRect.right - 4f, trenchRect.bottom - 4f),
          4f,
          4f,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(52, Color.red(glowCol), Color.green(glowCol), Color.blue(glowCol))
          },
        )
        val beaconDot = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (b in 0 until 5) {
          val bx = trenchRect.left + 10f + b * ((trenchRect.width() - 20f) / 4f)
          beaconDot.color = glowCol
          c.drawCircle(bx, trenchRect.top + 6.5f, 2.4f, beaconDot)
          c.drawCircle(bx, trenchRect.bottom - 6.5f, 2.4f, beaconDot)
          beaconDot.color = Color.WHITE
          c.drawCircle(bx, (trenchRect.top + trenchRect.bottom) * 0.5f, 1.35f, beaconDot)
          // Lit deck observation windows above & below hangar collar
          beaconDot.color = if (b % 2 == 0) Color.parseColor("#FACC15") else glowCol
          c.drawRect(bx - 2.2f, deckCollarRect.top + 6.5f, bx + 2.2f, deckCollarRect.top + 9.2f, beaconDot)
          c.drawRect(bx - 2.2f, deckCollarRect.bottom - 9.2f, bx + 2.2f, deckCollarRect.bottom - 6.5f, beaconDot)
        }

        // Armored Geodesic Command Sensor Dome + Comm Mast on West Ridge
        val domeCx = -r * 0.36f
        val domeCy = -r * 0.04f
        val domeR = r * 0.24f
        c.drawLine(domeCx - domeR * 0.5f, domeCy - domeR * 0.7f, domeCx - domeR * 1.35f, domeCy - domeR * 1.45f, Paint(specHighlightStroke).apply { strokeWidth = 2.2f })
        beaconDot.color = Color.parseColor("#FACC15")
        c.drawCircle(domeCx - domeR * 1.35f, domeCy - domeR * 1.45f, 3.3f, beaconDot)

        c.drawCircle(domeCx + 2f, domeCy + 2.2f, domeR, aoShadowPaint)
        c.drawCircle(domeCx, domeCy, domeR, metalArmorFill)
        c.drawCircle(domeCx, domeCy, domeR, darkOutline)
        c.drawArc(RectF(domeCx - domeR * 0.9f, domeCy - domeR * 0.9f, domeCx + domeR * 0.9f, domeCy + domeR * 0.9f), 160f, 130f, false, specHighlightStroke)
        c.drawLine(domeCx - domeR * 0.78f, domeCy, domeCx + domeR * 0.78f, domeCy, seamStroke)
        c.drawLine(domeCx, domeCy - domeR * 0.78f, domeCx, domeCy + domeR * 0.78f, seamStroke)
        beaconDot.color = glowCol
        c.drawCircle(domeCx, domeCy, domeR * 0.36f, beaconDot)
        beaconDot.color = Color.parseColor("#F8FAFC")
        c.drawCircle(domeCx - domeR * 0.08f, domeCy - domeR * 0.08f, domeR * 0.16f, beaconDot)
        c.restore()
      }

      SpaceObstacleType.CRYSTAL_ASTEROID -> {
        // Organic Multi-Faceted Normal-Lit Basalt Boulder + Deep AO Craters + Internal-Glowing Crystalline Rift Veins
        val profiles =
          arrayOf(
            floatArrayOf(0.97f, 0.84f, 0.91f, 0.74f, 0.95f, 0.82f, 0.89f, 0.76f, 0.96f, 0.81f, 0.90f),
            floatArrayOf(0.85f, 0.96f, 0.79f, 0.92f, 0.86f, 0.73f, 0.95f, 0.84f, 0.93f, 0.77f, 0.91f, 0.82f),
            floatArrayOf(0.93f, 0.76f, 0.89f, 0.98f, 0.81f, 0.87f, 0.74f, 0.94f, 0.83f, 0.92f),
            floatArrayOf(0.80f, 0.95f, 0.87f, 0.75f, 0.94f, 0.89f, 0.78f, 0.97f, 0.83f, 0.88f, 0.76f, 0.93f, 0.85f),
          )
        val radProfile = profiles[v]
        val n = radProfile.size
        val outerRock = Path()
        val innerPlateau = Path()
        val vx = FloatArray(n)
        val vy = FloatArray(n)
        val ix = FloatArray(n)
        val iy = FloatArray(n)
        for (i in 0 until n) {
          val a = (i * (PI * 2.0 / n) + v * 0.48 + styleIdx * 0.26).toFloat()
          val radOuter = r * radProfile[i]
          val radInner = radOuter * (if (i % 2 == 0) 0.62f else 0.54f)
          vx[i] = cx + cos(a) * radOuter
          vy[i] = cy + sin(a) * radOuter
          ix[i] = cx + cos(a + 0.08f) * radInner
          iy[i] = cy + sin(a + 0.08f) * radInner
          if (i == 0) {
            outerRock.moveTo(vx[i], vy[i])
            innerPlateau.moveTo(ix[i], iy[i])
          } else {
            outerRock.lineTo(vx[i], vy[i])
            innerPlateau.lineTo(ix[i], iy[i])
          }
        }
        outerRock.close()
        innerPlateau.close()

        c.save()
        c.translate(2.5f, 3.0f)
        c.drawPath(outerRock, aoShadowPaint)
        c.restore()
        c.drawPath(outerRock, basaltFill)

        // Per-facet directional key-light normal shading across basalt skirt quads
        val facetShadePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (i in 0 until n) {
          val j = (i + 1) % n
          val mx = (vx[i] + vx[j] + ix[i] + ix[j]) * 0.25f - cx
          val my = (vy[i] + vy[j] + iy[i] + iy[j]) * 0.25f - cy
          val mLen = kotlin.math.hypot(mx, my).coerceAtLeast(1f)
          val ndotl = ((-mx / mLen) * 0.58f + (-my / mLen) * 0.62f + 0.24f).coerceIn(-0.65f, 1f)
          val quad =
            Path().apply {
              moveTo(vx[i], vy[i])
              lineTo(vx[j], vy[j])
              lineTo(ix[j], iy[j])
              lineTo(ix[i], iy[i])
              close()
            }
          facetShadePaint.color =
            if (ndotl >= 0.12f) {
              Color.argb((ndotl * 62f).roundToInt().coerceIn(8, 66), 226, 232, 240)
            } else {
              Color.argb(((-ndotl + 0.22f) * 78f).roundToInt().coerceIn(12, 84), 2, 5, 15)
            }
          c.drawPath(quad, facetShadePaint)
        }

        // Elevated sunlit upper-left plateau + faceted ridge lines
        c.drawPath(
          innerPlateau,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader =
              LinearGradient(
                cx - r * 0.65f,
                cy - r * 0.68f,
                cx + r * 0.65f,
                cy + r * 0.68f,
                intArrayOf(
                  mixRgb(rockStop0, Color.parseColor("#CBD5E1"), 0.36f),
                  rockStop1,
                  rockStop3,
                ),
                floatArrayOf(0f, 0.46f, 1f),
                Shader.TileMode.CLAMP,
              )
          },
        )
        val sunlitBevel = Path()
        for (i in 0 until n) {
          c.drawLine(vx[i], vy[i], ix[i], iy[i], seamStroke)
          val nx = vx[(i + 1) % n]
          val ny = vy[(i + 1) % n]
          if ((vx[i] + nx) * 0.5f <= cx + r * 0.16f && (vy[i] + ny) * 0.5f <= cy + r * 0.16f) {
            sunlitBevel.moveTo(vx[i], vy[i])
            sunlitBevel.lineTo(nx, ny)
          }
        }
        c.drawPath(innerPlateau, seamStroke)
        c.drawPath(sunlitBevel, specHighlightStroke)
        c.drawPath(outerRock, darkOutline)

        // 4 Recessed 3D Impact Craters varied by seed variant
        val crOff = v * 0.65f
        drawRecessedCrater(cx + cos(crOff + 2.2f) * r * 0.46f, cy + sin(crOff + 2.2f) * r * 0.46f, r * 0.15f)
        drawRecessedCrater(cx + cos(crOff + 4.1f) * r * 0.50f, cy + sin(crOff + 4.1f) * r * 0.50f, r * 0.12f)
        drawRecessedCrater(cx + cos(crOff + 0.6f) * r * 0.48f, cy + sin(crOff + 0.6f) * r * 0.48f, r * 0.14f)
        if (v % 2 == 0) {
          drawRecessedCrater(cx + cos(crOff + 5.3f) * r * 0.36f, cy + sin(crOff + 5.3f) * r * 0.36f, r * 0.10f)
        }

        // Subsurface Internal-Glowing Crystalline Rift Halo + Branching Fissure Veins
        c.drawCircle(
          cx,
          cy,
          r * 0.52f,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader =
              RadialGradient(
                cx,
                cy,
                r * 0.52f,
                intArrayOf(
                  Color.argb((84 * glowMult).roundToInt().coerceIn(0, 185), Color.red(glowCol), Color.green(glowCol), Color.blue(glowCol)),
                  Color.argb((28 * glowMult).roundToInt().coerceIn(0, 95), 168, 85, 247),
                  Color.argb(0, 0, 0, 0),
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
              )
          },
        )
        val veinPath = Path()
        val branchCount = 3 + (v % 2)
        for (b in 0 until branchCount) {
          val ba = crOff + b * (PI.toFloat() * 2f / branchCount)
          val midR = r * 0.35f
          val tipR = r * 0.66f
          val mx = cx + cos(ba + 0.22f) * midR
          val my = cy + sin(ba + 0.22f) * midR
          val tx = cx + cos(ba - 0.14f) * tipR
          val ty = cy + sin(ba - 0.14f) * tipR
          veinPath.moveTo(cx, cy)
          veinPath.lineTo(mx, my)
          veinPath.lineTo(tx, ty)
          val fx = mx + cos(ba + 0.72f) * (r * 0.25f)
          val fy = my + sin(ba + 0.72f) * (r * 0.25f)
          veinPath.moveTo(mx, my)
          veinPath.lineTo(fx, fy)
        }
        c.drawPath(veinPath, conduitGlow)
        c.drawPath(veinPath, conduitCore)
        c.drawPath(veinPath, hotSpineStroke)

        // Protruding Faceted Rift Crystal Cluster at Core
        val shardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (s in 0 until 4) {
          val sa = crOff + s * 1.57f
          val tipLen = if (s % 2 == 0) r * 0.26f else r * 0.20f
          val tipX = cx + cos(sa) * tipLen
          val tipY = cy + sin(sa) * tipLen
          val pA = sa + 1.45f
          val pB = sa - 1.45f
          val shard =
            Path().apply {
              moveTo(tipX, tipY)
              lineTo(cx + cos(pA) * (r * 0.09f), cy + sin(pA) * (r * 0.09f))
              lineTo(cx, cy)
              lineTo(cx + cos(pB) * (r * 0.09f), cy + sin(pB) * (r * 0.09f))
              close()
            }
          shardFill.color = if (s % 2 == 0) glowCol else mixRgb(glowCol, Color.parseColor("#A855F7"), 0.45f)
          c.drawPath(shard, shardFill)
          c.drawPath(shard, hotSpineStroke)
        }
      }

      SpaceObstacleType.FLOATING_DEBRIS -> {
        // 4 Distinct Sheared Starship Hull & Broken Reactor-Pylon Wreckage Silhouettes
        c.save()
        c.translate(cx, cy)
        c.rotate(v * 34f - 22f + styleIdx * 14f)

        val localMetalFill =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader =
              LinearGradient(
                -r * 0.85f,
                -r * 0.78f,
                r * 0.85f,
                r * 0.78f,
                intArrayOf(metalStop0, metalStop1, metalStop2, metalStop3, metalStop4),
                floatArrayOf(0f, 0.22f, 0.50f, 0.78f, 1f),
                Shader.TileMode.CLAMP,
              )
          }
        val ribPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.SQUARE
            strokeWidth = 3.2f * borderMult
            color = Color.parseColor("#475569")
          }
        val scorchPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(185, 6, 10, 20)
          }

        for (ribIdx in -2..2) {
          val ry = ribIdx * (r * 0.14f)
          c.drawLine(r * 0.28f, ry, r * 0.82f - kotlin.math.abs(ribIdx) * r * 0.08f, ry + ribIdx * 3f, ribPaint)
        }

        val hullWreck = Path()
        when (v) {
          0 -> {
            hullWreck.moveTo(-r * 0.84f, -r * 0.14f)
            hullWreck.lineTo(-r * 0.28f, -r * 0.58f)
            hullWreck.lineTo(r * 0.46f, -r * 0.42f)
            hullWreck.lineTo(r * 0.30f, -r * 0.12f)
            hullWreck.lineTo(r * 0.58f, r * 0.08f)
            hullWreck.lineTo(r * 0.22f, r * 0.32f)
            hullWreck.lineTo(r * 0.44f, r * 0.54f)
            hullWreck.lineTo(-r * 0.42f, r * 0.48f)
            hullWreck.close()
          }
          1 -> {
            hullWreck.moveTo(-r * 0.78f, -r * 0.44f)
            hullWreck.lineTo(-r * 0.12f, -r * 0.68f)
            hullWreck.lineTo(r * 0.66f, -r * 0.36f)
            hullWreck.lineTo(r * 0.44f, r * 0.08f)
            hullWreck.lineTo(r * 0.14f, -r * 0.16f)
            hullWreck.lineTo(-r * 0.28f, -r * 0.04f)
            hullWreck.lineTo(-r * 0.42f, r * 0.52f)
            hullWreck.lineTo(-r * 0.84f, r * 0.22f)
            hullWreck.close()
          }
          2 -> {
            hullWreck.moveTo(-r * 0.88f, 0f)
            hullWreck.lineTo(-r * 0.18f, -r * 0.56f)
            hullWreck.lineTo(r * 0.52f, -r * 0.32f)
            hullWreck.lineTo(r * 0.34f, r * 0.02f)
            hullWreck.lineTo(r * 0.62f, r * 0.28f)
            hullWreck.lineTo(-r * 0.14f, r * 0.58f)
            hullWreck.close()
          }
          else -> {
            hullWreck.moveTo(-r * 0.76f, -r * 0.48f)
            hullWreck.lineTo(r * 0.42f, -r * 0.52f)
            hullWreck.lineTo(r * 0.56f, -r * 0.18f)
            hullWreck.lineTo(r * 0.12f, -r * 0.08f)
            hullWreck.lineTo(r * 0.12f, r * 0.10f)
            hullWreck.lineTo(r * 0.58f, r * 0.22f)
            hullWreck.lineTo(r * 0.38f, r * 0.54f)
            hullWreck.lineTo(-r * 0.72f, r * 0.44f)
            hullWreck.close()
          }
        }

        c.save()
        c.translate(2.2f, 2.6f)
        c.drawPath(hullWreck, aoShadowPaint)
        c.restore()
        c.drawPath(hullWreck, localMetalFill)
        c.drawCircle(r * 0.34f, r * 0.04f, r * 0.22f, scorchPaint)
        c.drawPath(hullWreck, darkOutline)
        c.drawLine(-r * 0.68f, -r * 0.16f, r * 0.24f, -r * 0.34f, specHighlightStroke)
        c.drawLine(-r * 0.52f, r * 0.18f, r * 0.20f, r * 0.18f, seamStroke)

        // Micro-rivets & surviving illuminated deck viewports along bulkhead
        val sparkDot = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (w in 0 until 3) {
          val wx = -r * 0.42f + w * r * 0.20f
          sparkDot.color = if (w == 1) Color.parseColor("#FACC15") else glowCol
          c.drawRect(wx - 2.6f, -r * 0.26f, wx + 2.6f, -r * 0.21f, sparkDot)
        }

        // Broken Glowing Cyan Conduit + Amber Spark Nodes at the Tear Edge
        c.drawLine(-r * 0.50f, -r * 0.04f, r * 0.28f, -r * 0.04f, conduitGlow)
        c.drawLine(-r * 0.50f, -r * 0.04f, r * 0.28f, -r * 0.04f, conduitCore)
        sparkDot.color = glowCol
        c.drawCircle(-r * 0.48f, -r * 0.04f, 3.5f, sparkDot)
        sparkDot.color = Color.parseColor("#F59E0B")
        c.drawCircle(r * 0.32f, -r * 0.04f, 4.1f, sparkDot)
        sparkDot.color = Color.WHITE
        c.drawCircle(r * 0.32f, -r * 0.04f, 2.0f, sparkDot)
        c.restore()
      }

      SpaceObstacleType.PERMANENT_BARRIER -> {
        val hex = Path()
        for (i in 0 until 6) {
          val a = (i * PI / 3.0 - PI / 6.0).toFloat()
          val px = cx + cos(a) * r * 0.78f
          val py = cy + sin(a) * r * 0.78f
          if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
        }
        hex.close()
        c.drawPath(hex, metalArmorFill)
        c.drawPath(hex, darkOutline)
        c.drawCircle(cx, cy, r * 0.36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = glowCol })
        c.drawCircle(cx, cy, r * 0.18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E0F2FE") })
      }
    }
    return bmp
  }

  fun updateCustomShip9Sprites(recipe: CustomHullVisualRecipe) {
    synchronized(cacheLock) {
      if (recipe == lastCustomShip9Recipe) return
    }
    val alliedBmp = bakeCustomShip9Bitmap(recipe, 256, isAllied = true, hullTrimStyle = 0)
    val hostileBmp = bakeCustomShip9Bitmap(recipe, 256, isAllied = false, hullTrimStyle = 0)
    synchronized(cacheLock) {
      lastCustomShip9Recipe = recipe
      customShip9AlliedBitmap = alliedBmp
      customShip9HostileBitmap = hostileBmp
      val iter = trimmedShipSpriteCache.keys.iterator()
      while (iter.hasNext()) {
        val k = iter.next()
        if (((k ushr 8) and 0xFF) == 10) {
          iter.remove()
        }
      }
      val relightIter = shipRelightBundleCache.keys.iterator()
      while (relightIter.hasNext()) {
        val k = relightIter.next()
        if (((k ushr 8) and 0xFF) == 10) {
          relightIter.remove()
        }
      }
      customShip9Version++
      spriteVisualRevision++
    }
  }

  fun bakeCustomShip9Bitmap(
    recipe: CustomHullVisualRecipe,
    sizePx: Int = 256,
    isAllied: Boolean = true,
    hullTrimStyle: Int = 0,
  ): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    drawCustomModularShipOnCanvas(c, sizePx / 2f, sizePx / 2f, sizePx * 0.39f, recipe, isAllied, hullTrimStyle)
    return bmp
  }

  /**
   * Phase 3.1: Pre-render ambient radial glow onto an offscreen Bitmap once at startup.
   */
  fun createPreRenderedGlow(size: Int, color: Int): Bitmap {
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val r = size * 0.5f
    val alpha = Color.alpha(color)
    val red = Color.red(color)
    val green = Color.green(color)
    val blue = Color.blue(color)
    val paint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            r,
            r,
            r * 0.94f,
            intArrayOf(
              Color.argb(alpha, red, green, blue),
              Color.argb((alpha * 0.45f).toInt(), red, green, blue),
              Color.argb(0, red, green, blue),
            ),
            floatArrayOf(0f, 0.44f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(r, r, r * 0.94f, paint)
    return bmp
  }

  private fun bakeFeatheredNebulaStamp(
    size: Int,
    deepColor: Int,
    midColor: Int,
    peakAlpha: Int,
    seed: Int,
  ): Bitmap {
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = size * 0.5f
    val cy = size * 0.5f
    val baseR = size * 0.45f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val dR = Color.red(deepColor)
    val dG = Color.green(deepColor)
    val dB = Color.blue(deepColor)
    val mR = Color.red(midColor)
    val mG = Color.green(midColor)
    val mB = Color.blue(midColor)

    for (lobe in 0 until 7) {
      val ang = seed * 1.37f + lobe * 0.92f
      val dist = if (lobe == 0) 0f else baseR * (0.16f + (lobe % 3) * 0.11f)
      val lx = cx + cos(ang) * dist
      val ly = cy + sin(ang) * (dist * 0.82f)
      val lr = baseR * (if (lobe == 0) 0.92f else 0.58f + (lobe % 2) * 0.14f)
      val useMid = lobe % 2 == 1
      val cR = if (useMid) mR else dR
      val cG = if (useMid) mG else dG
      val cB = if (useMid) mB else dB
      val lobeAlpha = if (lobe == 0) peakAlpha else (peakAlpha * 0.68f).roundToInt()
      paint.shader =
        RadialGradient(
          lx,
          ly,
          lr,
          intArrayOf(
            Color.argb(lobeAlpha, cR, cG, cB),
            Color.argb((lobeAlpha * 0.52f).roundToInt(), cR, cG, cB),
            Color.argb((lobeAlpha * 0.14f).roundToInt(), dR, dG, dB),
            Color.argb(0, dR, dG, dB),
          ),
          floatArrayOf(0f, 0.38f, 0.72f, 1f),
          Shader.TileMode.CLAMP,
        )
      c.save()
      c.translate(lx, ly)
      c.rotate((seed * 27f + lobe * 31f) % 360f)
      c.scale(1.0f, 0.72f + (lobe % 3) * 0.10f)
      c.translate(-lx, -ly)
      c.drawCircle(lx, ly, lr, paint)
      c.restore()
    }
    return bmp
  }

  private fun bakeDistantSpiralGalaxyStamp(size: Int): Bitmap {
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = size * 0.5f
    val cy = size * 0.5f
    val maxR = size * 0.43f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    c.save()
    c.translate(cx, cy)
    c.rotate(-24f)
    c.scale(1.0f, 0.54f)

    // Soft outer indigo-violet galactic dust envelope feathered to zero before bitmap edge
    paint.shader =
      RadialGradient(
        0f,
        0f,
        maxR,
        intArrayOf(
          Color.argb(66, 224, 242, 254),
          Color.argb(46, 124, 58, 237),
          Color.argb(24, 30, 27, 75),
          Color.argb(0, 15, 23, 42),
        ),
        floatArrayOf(0f, 0.30f, 0.68f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(0f, 0f, maxR, paint)

    // Two soft logarithmic stardust cloud arms composed of feathered radial puffs (zero lines)
    for (arm in 0..1) {
      val armOffset = arm * PI.toFloat()
      for (step in 1..14) {
        val frac = step / 15f
        val theta = armOffset + frac * 3.8f
        val rad = maxR * (0.10f + frac * 0.74f)
        val px = cos(theta) * rad
        val py = sin(theta) * rad
        val puffR = maxR * (0.20f - frac * 0.08f).coerceAtLeast(0.08f)
        val armAlpha = ((1f - frac) * 38f).roundToInt().coerceIn(6, 42)
        val useCyan = step % 2 == 0
        val rCol = if (useCyan) 56 else 168
        val gCol = if (useCyan) 189 else 85
        val bCol = if (useCyan) 248 else 247
        paint.shader =
          RadialGradient(
            px,
            py,
            puffR,
            intArrayOf(
              Color.argb(armAlpha, rCol, gCol, bCol),
              Color.argb((armAlpha * 0.40f).roundToInt(), rCol, gCol, bCol),
              Color.argb(0, rCol, gCol, bCol),
            ),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP,
          )
        c.drawCircle(px, py, puffR, paint)
      }
    }

    // Warm-white softly-lit galactic core glow
    paint.shader =
      RadialGradient(
        0f,
        0f,
        maxR * 0.28f,
        intArrayOf(
          Color.argb(96, 254, 249, 195),
          Color.argb(44, 186, 230, 253),
          Color.argb(0, 56, 189, 248),
        ),
        floatArrayOf(0f, 0.45f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(0f, 0f, maxR * 0.28f, paint)
    c.restore()
    return bmp
  }

  private fun bakeDistantCelestialMoonStamp(size: Int): Bitmap {
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = size * 0.5f
    val cy = size * 0.5f
    val moonR = size * 0.26f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    // Feathered atmospheric scatter halo
    paint.shader =
      RadialGradient(
        cx - moonR * 0.22f,
        cy - moonR * 0.22f,
        moonR * 1.65f,
        intArrayOf(
          Color.argb(38, 56, 189, 248),
          Color.argb(16, 30, 58, 138),
          Color.argb(0, 2, 6, 23),
        ),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(cx, cy, moonR * 1.55f, paint)

    // Softly-lit crescent sphere shaded into deep-space shadow
    paint.shader =
      RadialGradient(
        cx - moonR * 0.48f,
        cy - moonR * 0.44f,
        moonR * 1.52f,
        intArrayOf(
          Color.argb(92, 186, 230, 253),
          Color.argb(64, 51, 65, 85),
          Color.argb(46, 15, 23, 42),
          Color.argb(18, 2, 6, 23),
        ),
        floatArrayOf(0f, 0.34f, 0.68f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(cx, cy, moonR, paint)
    return bmp
  }

  private fun enhancePlayfieldShipContrast(
    source: Bitmap,
    @Suppress("UNUSED_PARAMETER") isAllied: Boolean,
    @Suppress("UNUSED_PARAMETER") accentColor: Int,
  ): Bitmap {
    // Preserve crisp authored neon ship outlines, colors, and central Rift Cores without double-halo blur or washout.
    return source
  }

  internal fun applyAuthoredShipSkinColorLayer(
    source: Bitmap,
    trimStyle: Int,
    socket: AuthoredCoreSocket? = null,
  ): Bitmap {
    if (trimStyle !in 1..5) return source
    val w = source.width
    val h = source.height
    if (w <= 0 || h <= 0) return source

    val armorShadowHex: Int
    val armorHighlightHex: Int
    val primaryPlateHex: Int
    val secondaryArmorHex: Int
    val trimBevelHex: Int
    when (trimStyle) {
      1 -> { // Obsidian Cobalt: midnight-obsidian steel, deep cobalt armor, dark slate sub-plates, solar-gold trim
        armorShadowHex = 0x0B101B
        armorHighlightHex = 0x3A4A63
        primaryPlateHex = 0x2F4FB8
        secondaryArmorHex = 0x475569
        trimBevelHex = 0xEAB308
      }
      2 -> { // Sovereign Solar Gold: burnished bronze-obsidian steel, sovereign gold armor, copper-obsidian sub-plates, royal-magenta trim
        armorShadowHex = 0x1A1108
        armorHighlightHex = 0x5C4320
        primaryPlateHex = 0xD97706
        secondaryArmorHex = 0x7C2D12
        trimBevelHex = 0xC026D3
      }
      3 -> { // Rift Singularity Violet: void-indigo steel, singularity amethyst armor, deep astral-indigo sub-plates, supernova-amber trim
        armorShadowHex = 0x120924
        armorHighlightHex = 0x3D246C
        primaryPlateHex = 0x9333EA
        secondaryArmorHex = 0x312E81
        trimBevelHex = 0xF59E0B
      }
      4 -> { // Crimson Forge Anodized: anodized garnet steel, ruby-crimson armor, charred burgundy sub-plates, forge-gold trim
        armorShadowHex = 0x1F0910
        armorHighlightHex = 0x56202E
        primaryPlateHex = 0xE11D48
        secondaryArmorHex = 0x4C1D24
        trimBevelHex = 0xFACC15
      }
      else -> { // 5 = Emerald Titanium: brushed titanium steel, emerald-alloy armor, machined slate sub-plates, sovereign-bronze trim
        armorShadowHex = 0x161B24
        armorHighlightHex = 0x7A879C
        primaryPlateHex = 0x16A34A
        secondaryArmorHex = 0x334155
        trimBevelHex = 0xF59E0B
      }
    }

    val shR = ((armorShadowHex ushr 16) and 0xFF) / 255f
    val shG = ((armorShadowHex ushr 8) and 0xFF) / 255f
    val shB = (armorShadowHex and 0xFF) / 255f
    val hiR = ((armorHighlightHex ushr 16) and 0xFF) / 255f
    val hiG = ((armorHighlightHex ushr 8) and 0xFF) / 255f
    val hiB = (armorHighlightHex and 0xFF) / 255f

    val primHsv = FloatArray(3)
    val subArmorHsv = FloatArray(3)
    val trimHsv = FloatArray(3)
    Color.colorToHSV(0xFF000000.toInt() or primaryPlateHex, primHsv)
    Color.colorToHSV(0xFF000000.toInt() or secondaryArmorHex, subArmorHsv)
    Color.colorToHSV(0xFF000000.toInt() or trimBevelHex, trimHsv)

    val pixelCount = w * h
    val pixels = IntArray(pixelCount)
    source.getPixels(pixels, 0, w, 0, 0, w, h)

    val cx = w * (socket?.centerXFrac ?: 0.50f)
    val cy = h * (socket?.centerYFrac ?: 0.50f)
    val coreRadius =
      if (socket != null) {
        min(w, h) * (socket.radiusFrac * 0.96f).coerceIn(0.06f, 0.25f)
      } else {
        min(w, h) * 0.145f
      }
    val invCoreRadius = if (coreRadius > 1f) 1f / coreRadius else 0f

    // Pass 1: Analyze per-ship dominant armor hue and secondary hue spread across non-core armor pixels
    val hueHist = FloatArray(36)
    var totalHueWeight = 0f
    for (idx in 0 until pixelCount) {
      val argb = pixels[idx]
      val a = (argb ushr 24) and 0xFF
      if (a == 0) continue

      val rf = ((argb ushr 16) and 0xFF) / 255f
      val gf = ((argb ushr 8) and 0xFF) / 255f
      val bf = (argb and 0xFF) / 255f
      val cMax = max(rf, max(gf, bf))
      val cMin = min(rf, min(gf, bf))
      val delta = cMax - cMin
      val value = cMax
      if (value < 0.16f) continue
      val sat = if (value > 0.0001f) delta / value else 0f
      if (sat < 0.24f) continue

      val px = (idx % w).toFloat()
      val py = (idx / w).toFloat()
      val distNorm = hypot(px - cx, py - cy) * invCoreRadius
      if (distNorm < 1f) continue

      var hue =
        when {
          delta < 0.0001f -> 0f
          cMax == rf -> 60f * (((gf - bf) / delta) % 6f)
          cMax == gf -> 60f * (((bf - rf) / delta) + 2f)
          else -> 60f * (((rf - gf) / delta) + 4f)
        }
      if (hue < 0f) hue += 360f
      val bucket = (hue / 10f).toInt().coerceIn(0, 35)
      val weight = sat * value
      hueHist[bucket] += weight
      totalHueWeight += weight
    }

    var dominantHue = 195f
    var secondaryHueWeight = 0f
    if (totalHueWeight > 0.01f) {
      var bestBucket = 0
      var bestWeight = -1f
      for (b in 0 until 36) {
        val smoothed = hueHist[b] + 0.35f * (hueHist[(b + 35) % 36] + hueHist[(b + 1) % 36])
        if (smoothed > bestWeight) {
          bestWeight = smoothed
          bestBucket = b
        }
      }
      dominantHue = bestBucket * 10f + 5f
      for (b in 0 until 36) {
        val bHue = b * 10f + 5f
        val diff = kotlin.math.abs(bHue - dominantHue)
        val circ = if (diff > 180f) 360f - diff else diff
        if (circ > 38f) {
          secondaryHueWeight += hueHist[b]
        }
      }
    }
    val hasDistinctSecondaryHue = totalHueWeight > 0.01f && (secondaryHueWeight / totalHueWeight) >= 0.10f

    // Pass 2: True 4-zone multi-tone armor replacement:
    //   - Protected: dark panel seams/outlines (value < 0.16f), central Rift Core cavity/glow, bright white speculars.
    //   - Zone A (Neutral Metallic Chassis): low-sat gunmetal/steel -> armorShadowHex..armorHighlightHex gradient.
    //   - Zone B (Primary Armor Plates): dominant-hue saturated armor -> primaryPlateHex with source shading & hue nuance.
    //   - Zone C (Secondary Sub-Armor Plates): muted/weathered mid-sat or recessed plates -> secondaryArmorHex.
    //   - Zone D (Trim / Bevel Accents): contrasting-hue panels (or warm/bright bevels on single-hue hulls) -> trimBevelHex.
    for (idx in 0 until pixelCount) {
      val argb = pixels[idx]
      val a = (argb ushr 24) and 0xFF
      if (a == 0) continue

      val rf = ((argb ushr 16) and 0xFF) / 255f
      val gf = ((argb ushr 8) and 0xFF) / 255f
      val bf = (argb and 0xFF) / 255f

      val cMax = max(rf, max(gf, bf))
      val cMin = min(rf, min(gf, bf))
      val delta = cMax - cMin
      val value = cMax
      if (value < 0.16f) continue
      val sat = if (value > 0.0001f) delta / value else 0f

      val px = (idx % w).toFloat()
      val py = (idx / w).toFloat()
      val distNorm = hypot(px - cx, py - cy) * invCoreRadius

      val coreProtect =
        when {
          distNorm <= 0.80f -> 1f
          distNorm < 1.0f -> ((1f - distNorm) / 0.20f).coerceIn(0f, 1f)
          else -> 0f
        }
      if (coreProtect >= 0.96f) continue

      val seamWeight = ((value - 0.16f) / 0.10f).coerceIn(0f, 1f)
      val specularKeep = if (sat < 0.10f && value > 0.92f) ((value - 0.92f) / 0.08f).coerceIn(0f, 0.60f) else 0f
      val guard = (seamWeight * (1f - coreProtect) * (1f - specularKeep)).coerceIn(0f, 1f)
      if (guard <= 0.001f) continue

      val styledR: Float
      val styledG: Float
      val styledB: Float
      val blendStrength: Float

      if (sat < 0.24f) {
        // Zone A: Neutral Metallic Structural Plates -> two-tone armorShadowHex -> armorHighlightHex metallic gradient
        val gradT = ((value - 0.16f) / 0.78f).coerceIn(0f, 1f)
        val bevelBoost = if (gradT > 0.74f) (gradT - 0.74f) * 0.38f else 0f
        styledR = (shR + (hiR - shR) * gradT + bevelBoost).coerceIn(0f, 1f)
        styledG = (shG + (hiG - shG) * gradT + bevelBoost).coerceIn(0f, 1f)
        styledB = (shB + (hiB - shB) * gradT + bevelBoost).coerceIn(0f, 1f)
        blendStrength = (guard * 0.86f).coerceIn(0f, 0.86f)
      } else {
        var hue =
          when {
            delta < 0.0001f -> 0f
            cMax == rf -> 60f * (((gf - bf) / delta) % 6f)
            cMax == gf -> 60f * (((bf - rf) / delta) + 2f)
            else -> 60f * (((rf - gf) / delta) + 4f)
          }
        if (hue < 0f) hue += 360f

        var signedHueDelta = hue - dominantHue
        if (signedHueDelta > 180f) signedHueDelta -= 360f
        if (signedHueDelta < -180f) signedHueDelta += 360f
        val hueDist = kotlin.math.abs(signedHueDelta)

        val isTrimZone =
          hueDist > 38f || (!hasDistinctSecondaryHue && hueDist >= 14f && value >= 0.68f)
        val isSecondarySubArmorZone =
          !isTrimZone && (sat < 0.42f || (value < 0.42f && sat < 0.58f))

        val targetHsv =
          when {
            isTrimZone -> trimHsv
            isSecondarySubArmorZone -> subArmorHsv
            else -> primHsv
          }
        // Preserve subtle source hue variation on primary/secondary armor so plates retain painted 3D depth
        val hueNuance =
          when {
            isTrimZone -> 0f
            isSecondarySubArmorZone -> (signedHueDelta * 0.18f).coerceIn(-6f, 6f)
            else -> (signedHueDelta * 0.25f).coerceIn(-9f, 9f)
          }
        var targetH = (targetHsv[0] + hueNuance) % 360f
        if (targetH < 0f) targetH += 360f

        val targetS =
          when {
            isTrimZone -> (targetHsv[1] * (0.76f + 0.24f * sat)).coerceIn(0.68f, 0.96f)
            isSecondarySubArmorZone -> (targetHsv[1] * (0.48f + 0.42f * sat)).coerceIn(0.18f, 0.72f)
            else -> (targetHsv[1] * (0.64f + 0.36f * sat)).coerceIn(0.52f, 0.90f)
          }
        val targetV =
          when {
            isTrimZone -> (value * (0.94f + 0.10f * targetHsv[2])).coerceIn(0.18f, 1.0f)
            isSecondarySubArmorZone -> (value * (0.76f + 0.20f * targetHsv[2])).coerceIn(0.16f, 0.88f)
            else -> (value * (0.88f + 0.12f * targetHsv[2])).coerceIn(0.16f, 0.98f)
          }

        // Inline HSV -> RGB conversion (zero allocations)
        val c = targetV * targetS
        val hSector = targetH / 60f
        val x = c * (1f - kotlin.math.abs((hSector % 2f) - 1f))
        val m = targetV - c
        val r1: Float
        val g1: Float
        val b1: Float
        when {
          hSector < 1f -> {
            r1 = c
            g1 = x
            b1 = 0f
          }
          hSector < 2f -> {
            r1 = x
            g1 = c
            b1 = 0f
          }
          hSector < 3f -> {
            r1 = 0f
            g1 = c
            b1 = x
          }
          hSector < 4f -> {
            r1 = 0f
            g1 = x
            b1 = c
          }
          hSector < 5f -> {
            r1 = x
            g1 = 0f
            b1 = c
          }
          else -> {
            r1 = c
            g1 = 0f
            b1 = x
          }
        }
        styledR = (r1 + m).coerceIn(0f, 1f)
        styledG = (g1 + m).coerceIn(0f, 1f)
        styledB = (b1 + m).coerceIn(0f, 1f)
        val zoneWeight =
          when {
            isTrimZone -> 0.94f
            isSecondarySubArmorZone -> 0.88f
            else -> 0.92f
          }
        blendStrength = (guard * zoneWeight).coerceIn(0f, 0.95f)
      }

      val outR = ((rf + (styledR - rf) * blendStrength) * 255f + 0.5f).toInt().coerceIn(0, 255)
      val outG = ((gf + (styledG - gf) * blendStrength) * 255f + 0.5f).toInt().coerceIn(0, 255)
      val outB = ((bf + (styledB - bf) * blendStrength) * 255f + 0.5f).toInt().coerceIn(0, 255)
      pixels[idx] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
    }

    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
  }

  private fun isAuthoredShipCandidate(shipId: Int): Boolean =
    shipId in ALL_AUTHORED_SHIP_IDS

  private fun canonicalDefaultCoreSocketForShip(normalizedShip: Int): AuthoredCoreSocket =
    when (normalizedShip) {
      1 -> PULSAR_CORE_SOCKET
      4 -> QUASAR_CORE_SOCKET
      5 -> ORION_CORE_SOCKET
      6 -> UMBRA_CORE_SOCKET
      7 -> SOLARIS_CORE_SOCKET
      8 -> MANTA_CORE_SOCKET
      9 -> ECLIPSE_CORE_SOCKET
      10 -> RIFT_FRAME_CORE_SOCKET
      else -> DEFAULT_PULSAR_CORE_SOCKET
    }

  /**
   * Returns the strict ordered drawable candidate names for the single canonical 8-ship set
   * (`ship_<slug>_containment_3d` / `ship_<slug>_3d` / `ship_<id>_3d`) with zero cross-ship or
   * alternate-set substitution.
   */
  internal fun canonicalShipDrawableCandidates(normalizedShip: Int): List<String> {
    val slug = shipSlugForId(normalizedShip)
    return listOf(
      "ship_${slug}_containment_3d",
      "ship_${slug}_3d",
      "ship_${normalizedShip}_3d",
    )
  }

  /**
   * Returns `true` if [shipId] is one of the 8 cosmic roster ships (`1, 4, 5, 6, 7, 8, 9, 10`) AND
   * has its canonical drawable (`ship_<slug>_containment_3d` / `ship_<slug>_3d` / `ship_<id>_3d`)
   * present in resources (O(1) cached). Always returns `false` when [lowGraphicsMode] is `true` so
   * procedural ship geometry serves strictly as the Low Graphics / missing-asset fallback.
   */
  fun hasTwoLayerShipAssets(shipId: Int): Boolean {
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    if (!isAuthoredShipCandidate(normalizedShip) || lowGraphicsMode) return false
    val ctx = hubAssetContext ?: return false
    val candidates = canonicalShipDrawableCandidates(normalizedShip)
    for (i in candidates.indices) {
      if (hasAuthoredDrawableResource(ctx, candidates[i])) return true
    }
    return false
  }

  /**
   * Returns `true` if [shipId] has canonical 8-ship artwork available in High Graphics mode
   * (cached O(1) with zero per-frame allocations). Returns `false` in Low Graphics mode or when
   * the drawable resource is absent so procedural ships serve strictly as fallback.
   */
  fun hasAuthoredShipAssets(shipId: Int): Boolean = hasTwoLayerShipAssets(shipId)

  private fun hasAuthoredDrawableResource(ctx: Context, name: String): Boolean {
    val cachedId = synchronized(cacheLock) { drawableResIdCache[name] }
    if (cachedId != null) return cachedId != 0
    val lookedUp =
      try {
        ctx.resources.getIdentifier(name, "drawable", ctx.packageName)
      } catch (_: Throwable) {
        0
      }
    synchronized(cacheLock) {
      drawableResIdCache[name] = lookedUp
    }
    return lookedUp != 0
  }

  /**
   * Skin-recolors a Layer-2 rift flux harness bitmap (`ship_<slug>_layer2_flux_3d`) or legacy
   * Layer-3 core glow bitmap as a second skin layer for Skins `1..5`, preserving alpha, crisp
   * luminance gradients, and white-hot plasma centers without altering Factory Default (`0`).
   */
  fun applyAuthoredShipFluxSkinTint(rawFlux: Bitmap, trimStyle: Int): Bitmap {
    val effectiveTrim = trimStyle.coerceIn(0, 5)
    if (effectiveTrim !in 1..5 || rawFlux.isRecycled) return rawFlux
    val skinLowHex: Int
    val skinGlowHex: Int
    when (effectiveTrim) {
      1 -> {
        skinLowHex = 0x2563EB // Obsidian Cobalt deep channel
        skinGlowHex = 0xFACC15 // Forged solar-gold peak
      }
      2 -> {
        skinLowHex = 0xD97706 // Sovereign Solar Gold
        skinGlowHex = 0xFDE047
      }
      3 -> {
        skinLowHex = 0x9333EA // Rift Singularity Violet
        skinGlowHex = 0xF59E0B
      }
      4 -> {
        skinLowHex = 0xE11D48 // Crimson Forge
        skinGlowHex = 0xFACC15
      }
      else -> {
        skinLowHex = 0x16A34A // Emerald Titanium
        skinGlowHex = 0xF59E0B
      }
    }
    val lr = ((skinLowHex ushr 16) and 0xFF) / 255f
    val lg = ((skinLowHex ushr 8) and 0xFF) / 255f
    val lb = (skinLowHex and 0xFF) / 255f
    val tr = ((skinGlowHex ushr 16) and 0xFF) / 255f
    val tg = ((skinGlowHex ushr 8) and 0xFF) / 255f
    val tb = (skinGlowHex and 0xFF) / 255f
    val w = rawFlux.width
    val h = rawFlux.height
    val px = IntArray(w * h)
    rawFlux.getPixels(px, 0, w, 0, 0, w, h)
    for (i in px.indices) {
      val p = px[i]
      val a = (p ushr 24) and 0xFF
      if (a < 4) continue
      val rf = ((p ushr 16) and 0xFF) / 255f
      val gf = ((p ushr 8) and 0xFF) / 255f
      val bf = (p and 0xFF) / 255f
      val luma = (0.299f * rf + 0.587f * gf + 0.114f * bf).coerceIn(0f, 1f)
      val midT = ((luma - 0.25f) / 0.55f).coerceIn(0f, 1f)
      val baseR = lr + (tr - lr) * midT
      val baseG = lg + (tg - lg) * midT
      val baseB = lb + (tb - lb) * midT
      val whiteHot = ((luma - 0.78f) / 0.22f).coerceIn(0f, 1f)
      val outR = (((baseR * (0.40f + 0.60f * luma)) * (1f - whiteHot) + whiteHot) * 255f).roundToInt().coerceIn(0, 255)
      val outG = (((baseG * (0.40f + 0.60f * luma)) * (1f - whiteHot) + whiteHot) * 255f).roundToInt().coerceIn(0, 255)
      val outB = (((baseB * (0.40f + 0.60f * luma)) * (1f - whiteHot) + whiteHot) * 255f).roundToInt().coerceIn(0, 255)
      px[i] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
    }
    val tinted = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    tinted.setPixels(px, 0, w, 0, 0, w, h)
    return tinted
  }

  /**
   * Strips an opaque dark/black exterior background from Set 3 (`3-LIGHTNING RIFT CORE`) sprites
   * via bounded 4-neighbor border flood-fill when all 4 corners are opaque and dark, while leaving
   * already-transparent PNG/WebP sprites completely untouched.
   */
  internal fun stripOuterDarkBackgroundIfOpaque(source: Bitmap): Bitmap {
    val w = source.width
    val h = source.height
    if (w < 8 || h < 8 || source.isRecycled) return source
    val c00 = source.getPixel(0, 0)
    val c10 = source.getPixel(w - 1, 0)
    val c01 = source.getPixel(0, h - 1)
    val c11 = source.getPixel(w - 1, h - 1)
    fun isOpaqueDarkCorner(argb: Int): Boolean {
      val a = (argb ushr 24) and 0xFF
      if (a < 245) return false
      val r = (argb ushr 16) and 0xFF
      val g = (argb ushr 8) and 0xFF
      val b = argb and 0xFF
      return max(r, max(g, b)) <= 24
    }
    if (!isOpaqueDarkCorner(c00) || !isOpaqueDarkCorner(c10) || !isOpaqueDarkCorner(c01) || !isOpaqueDarkCorner(c11)) {
      return source
    }
    val total = w * h
    val pixels = IntArray(total)
    source.getPixels(pixels, 0, w, 0, 0, w, h)
    val visited = BooleanArray(total)
    val queue = IntArray(total)
    var head = 0
    var tail = 0
    fun tryEnqueue(x: Int, y: Int) {
      val idx = y * w + x
      if (visited[idx]) return
      val p = pixels[idx]
      val a = (p ushr 24) and 0xFF
      val r = (p ushr 16) and 0xFF
      val g = (p ushr 8) and 0xFF
      val b = p and 0xFF
      if (a == 0 || max(r, max(g, b)) <= 26) {
        visited[idx] = true
        queue[tail++] = idx
      }
    }
    for (x in 0 until w) {
      tryEnqueue(x, 0)
      tryEnqueue(x, h - 1)
    }
    for (y in 0 until h) {
      tryEnqueue(0, y)
      tryEnqueue(w - 1, y)
    }
    while (head < tail) {
      val idx = queue[head++]
      pixels[idx] = pixels[idx] and 0x00FFFFFF
      val x = idx % w
      val y = idx / w
      if (x > 0) tryEnqueue(x - 1, y)
      if (x + 1 < w) tryEnqueue(x + 1, y)
      if (y > 0) tryEnqueue(x, y - 1)
      if (y + 1 < h) tryEnqueue(x, y + 1)
    }
    // Calm 1-pixel anti-alias edge feather against cleared exterior pixels (zero jagged stair-steps)
    for (y in 1 until (h - 1)) {
      val rowOffset = y * w
      for (x in 1 until (w - 1)) {
        val idx = rowOffset + x
        if (visited[idx]) continue
        if (visited[idx - 1] || visited[idx + 1] || visited[idx - w] || visited[idx + w]) {
          val p = pixels[idx]
          val a = (p ushr 24) and 0xFF
          val r = (p ushr 16) and 0xFF
          val g = (p ushr 8) and 0xFF
          val b = p and 0xFF
          val peak = max(r, max(g, b))
          if (a > 0 && peak <= 40) {
            val softA = (((peak - 24).coerceAtLeast(0) / 16f) * a).roundToInt().coerceIn(0, a)
            pixels[idx] = (softA shl 24) or (p and 0x00FFFFFF)
          }
        }
      }
    }
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
  }

  /**
   * Returns `true` if [bmp] contains at least 64 opaque hull pixels (distinguishing real decoded
   * ship artwork from empty test/headless bitmaps).
   */
  internal fun hasOpaqueShipPixels(bmp: Bitmap): Boolean {
    if (bmp.isRecycled || bmp.width < 16 || bmp.height < 16) return false
    val w = bmp.width
    val h = bmp.height
    val step = max(1, min(w, h) / 64)
    var opaqueCount = 0
    var y = 0
    while (y < h) {
      var x = 0
      while (x < w) {
        if (((bmp.getPixel(x, y) ushr 24) and 0xFF) >= 128) {
          opaqueCount++
          if (opaqueCount >= 64) return true
        }
        x += step
      }
      y += step
    }
    return false
  }

  /**
   * Computes a deterministic vertical-centroid asymmetry and top-vs-bottom color imbalance score so
   * the asymmetric modular patchwork Rift Frame hull (purple upper claw + emerald lower wing,
   * score > 0.50) is reliably distinguished from the vertically balanced three-lobed golden tripod
   * Solaris hull (score <= 0.42), regardless of minor vertical padding offsets.
   */
  internal fun modularPatchworkScore(bmp: Bitmap): Float {
    if (bmp.isRecycled || bmp.width < 16 || bmp.height < 16) return 0f
    val w = bmp.width
    val h = bmp.height
    val step = max(1, min(w, h) / 64)

    var ySum = 0L
    var opaqueCount = 0
    var scanY = 0
    while (scanY < h) {
      var scanX = 0
      while (scanX < w) {
        if (((bmp.getPixel(scanX, scanY) ushr 24) and 0xFF) >= 128) {
          ySum += scanY.toLong()
          opaqueCount++
        }
        scanX += step
      }
      scanY += step
    }
    if (opaqueCount < 32) return 0f
    val cy = ySum.toFloat() / opaqueCount.toFloat()
    val halfLimit = cy.toInt().coerceIn(1, h - 1)

    var unionOpaque = 0
    var alphaMismatch = 0
    var matchedOpaque = 0
    var totalRgbDiff = 0L
    var topPurple = 0
    var botPurple = 0
    var topTeal = 0
    var botTeal = 0

    var y = 0
    while (y < halfLimit) {
      val mirrorY = (2f * cy - y).roundToInt()
      if (mirrorY in 0 until h) {
        var x = 0
        while (x < w) {
          val topPx = bmp.getPixel(x, y)
          val botPx = bmp.getPixel(x, mirrorY)
          val topOpaque = ((topPx ushr 24) and 0xFF) >= 128
          val botOpaque = ((botPx ushr 24) and 0xFF) >= 128
          if (topOpaque || botOpaque) {
            unionOpaque++
            if (topOpaque != botOpaque) {
              alphaMismatch++
            } else {
              matchedOpaque++
              val r1 = (topPx ushr 16) and 0xFF
              val g1 = (topPx ushr 8) and 0xFF
              val b1 = topPx and 0xFF
              val r2 = (botPx ushr 16) and 0xFF
              val g2 = (botPx ushr 8) and 0xFF
              val b2 = botPx and 0xFF
              totalRgbDiff += (kotlin.math.abs(r1 - r2) + kotlin.math.abs(g1 - g2) + kotlin.math.abs(b1 - b2)).toLong()
            }
          }
          if (topOpaque) {
            val rf = ((topPx ushr 16) and 0xFF) / 255f
            val gf = ((topPx ushr 8) and 0xFF) / 255f
            val bf = (topPx and 0xFF) / 255f
            val cMax = max(rf, max(gf, bf))
            val cMin = min(rf, min(gf, bf))
            val delta = cMax - cMin
            if (cMax >= 0.25f && delta > 0.001f && delta / cMax >= 0.35f) {
              var hue =
                when {
                  cMax == rf -> 60f * (((gf - bf) / delta) % 6f)
                  cMax == gf -> 60f * (((bf - rf) / delta) + 2f)
                  else -> 60f * (((rf - gf) / delta) + 4f)
                }
              if (hue < 0f) hue += 360f
              if (hue in 245f..310f) topPurple++
              else if (hue in 140f..205f) topTeal++
            }
          }
          if (botOpaque) {
            val rf = ((botPx ushr 16) and 0xFF) / 255f
            val gf = ((botPx ushr 8) and 0xFF) / 255f
            val bf = (botPx and 0xFF) / 255f
            val cMax = max(rf, max(gf, bf))
            val cMin = min(rf, min(gf, bf))
            val delta = cMax - cMin
            if (cMax >= 0.25f && delta > 0.001f && delta / cMax >= 0.35f) {
              var hue =
                when {
                  cMax == rf -> 60f * (((gf - bf) / delta) % 6f)
                  cMax == gf -> 60f * (((bf - rf) / delta) + 2f)
                  else -> 60f * (((rf - gf) / delta) + 4f)
                }
              if (hue < 0f) hue += 360f
              if (hue in 245f..310f) botPurple++
              else if (hue in 140f..205f) botTeal++
            }
          }
          x += step
        }
      }
      y += step
    }
    if (unionOpaque < 32) return 0f
    val alphaMismatchRatio = alphaMismatch.toFloat() / unionOpaque.toFloat()
    val meanRgbChannelDiff =
      if (matchedOpaque > 0) totalRgbDiff.toFloat() / (matchedOpaque * 3f) else 0f
    val purpleAsym = kotlin.math.abs(topPurple - botPurple).toFloat() / unionOpaque.toFloat()
    val tealAsym = kotlin.math.abs(topTeal - botTeal).toFloat() / unionOpaque.toFloat()
    return alphaMismatchRatio + (meanRgbChannelDiff / 255f) * 0.55f + (purpleAsym + tealAsym) * 1.20f
  }

  /**
   * Distinguishes the vertically asymmetric modular patchwork Rift Frame hull (`true`) from the
   * vertically symmetric three-lobed tripod Solaris hull (`false`) so Solaris (`shipId = 7`) and
   * Rift Frame (`shipId = 10`) can never render swapped even if raw drawable filenames are swapped.
   */
  internal fun isModularPatchworkShipBitmap(bmp: Bitmap): Boolean =
    modularPatchworkScore(bmp) > 0.50f

  /**
   * Strips stray faint perimeter halo pixels (`alpha < 24`) and isolated tiny corner/tail speck
   * islands (`< 16` connected pixels detached from the main hull) in place so hull bounding boxes
   * and sprite framing stay tightly trimmed to real visible ship geometry.
   */
  internal fun stripStrayPerimeterSpecks(pixels: IntArray, w: Int, h: Int): Boolean {
    val total = w * h
    if (total <= 0) return false
    var modified = false
    for (i in 0 until total) {
      val a = (pixels[i] ushr 24) and 0xFF
      if (a in 1..23) {
        pixels[i] = 0
        modified = true
      }
    }
    val visited = BooleanArray(total)
    val queue = IntArray(total)
    var mainCount = 0
    var componentCount = 0
    val smallStarts = IntArray(64)
    val smallCounts = IntArray(64)
    var smallTracked = 0

    for (start in 0 until total) {
      if (visited[start] || ((pixels[start] ushr 24) and 0xFF) < 24) continue
      var head = 0
      var tail = 0
      visited[start] = true
      queue[tail++] = start
      while (head < tail) {
        val cur = queue[head++]
        val cx = cur % w
        val cy = cur / w
        if (cx > 0) {
          val n = cur - 1
          if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) >= 24) {
            visited[n] = true
            queue[tail++] = n
          }
        }
        if (cx < w - 1) {
          val n = cur + 1
          if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) >= 24) {
            visited[n] = true
            queue[tail++] = n
          }
        }
        if (cy > 0) {
          val n = cur - w
          if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) >= 24) {
            visited[n] = true
            queue[tail++] = n
          }
        }
        if (cy < h - 1) {
          val n = cur + w
          if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) >= 24) {
            visited[n] = true
            queue[tail++] = n
          }
        }
      }
      componentCount++
      if (tail > mainCount) mainCount = tail
      if (tail < 16 && smallTracked < smallStarts.size) {
        smallStarts[smallTracked] = start
        smallCounts[smallTracked] = tail
        smallTracked++
      }
    }

    if (componentCount > 1 && mainCount >= 64 && smallTracked > 0) {
      val maxSpeckSize = (mainCount / 50).coerceAtMost(15)
      visited.fill(false)
      for (k in 0 until smallTracked) {
        if (smallCounts[k] > maxSpeckSize) continue
        var head = 0
        var tail = 0
        val seed = smallStarts[k]
        if (((pixels[seed] ushr 24) and 0xFF) < 24) continue
        visited[seed] = true
        queue[tail++] = seed
        while (head < tail) {
          val cur = queue[head++]
          pixels[cur] = 0
          modified = true
          val cx = cur % w
          val cy = cur / w
          if (cx > 0) {
            val n = cur - 1
            if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) >= 24) {
              visited[n] = true
              queue[tail++] = n
            }
          }
          if (cx < w - 1) {
            val n = cur + 1
            if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) >= 24) {
              visited[n] = true
              queue[tail++] = n
            }
          }
          if (cy > 0) {
            val n = cur - w
            if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) >= 24) {
              visited[n] = true
              queue[tail++] = n
            }
          }
          if (cy < h - 1) {
            val n = cur + w
            if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) >= 24) {
              visited[n] = true
              queue[tail++] = n
            }
          }
        }
      }
    }
    return modified
  }

  /**
   * Measures the effective visible opaque hull span fraction (`0..1`) of [bmp] relative to its
   * square canvas size (`0.55 * max(bw, bh) + 0.45 * sqrt(bw * bh)` over `alpha >= 24`).
   * Returns `null` if [bmp] contains no visible opaque hull pixels.
   */
  internal fun measureEffectiveOpaqueHullSpanFrac(bmp: Bitmap): Float? {
    val w = bmp.width
    val h = bmp.height
    if (w < 16 || h < 16 || bmp.isRecycled) return null
    val px = IntArray(w * h)
    bmp.getPixels(px, 0, w, 0, 0, w, h)
    var minX = w
    var maxX = -1
    var minY = h
    var maxY = -1
    for (y in 0 until h) {
      val rowOff = y * w
      for (x in 0 until w) {
        if (((px[rowOff + x] ushr 24) and 0xFF) >= 24) {
          if (x < minX) minX = x
          if (x > maxX) maxX = x
          if (y < minY) minY = y
          if (y > maxY) maxY = y
        }
      }
    }
    if (minX > maxX || minY > maxY) return null
    val bw = (maxX - minX + 1).toFloat() / w.toFloat()
    val bh = (maxY - minY + 1).toFloat() / h.toFloat()
    return (max(bw, bh) * 0.55f + kotlin.math.sqrt(bw * bh) * 0.45f).coerceIn(0.15f, 1.0f)
  }

  /**
   * Strips stray faint perimeter pixels and detached tiny specks, then centers an authored ship
   * bitmap directly on its circular central core socket ([rawSocket] -> `(0.50f, 0.50f)`) using
   * premultiplied-alpha bilinear resampling with tight uniform fit-to-canvas framing so zero hull
   * edges clip and the ship rotates smoothly around its core with zero wobble.
   * Runs strictly once at decode/cache time (zero per-frame allocations).
   */
  internal fun centerShipBitmapOnCoreSocket(
    source: Bitmap,
    rawSocket: AuthoredCoreSocket,
  ): Pair<Bitmap, AuthoredCoreSocket> {
    val w = source.width
    val h = source.height
    if (w < 16 || h < 16 || source.isRecycled) return source to rawSocket
    val srcPx = IntArray(w * h)
    source.getPixels(srcPx, 0, w, 0, 0, w, h)
    val strippedSpecks = stripStrayPerimeterSpecks(srcPx, w, h)

    var minX = w
    var maxX = -1
    var minY = h
    var maxY = -1
    for (y in 0 until h) {
      val rowOff = y * w
      for (x in 0 until w) {
        if (((srcPx[rowOff + x] ushr 24) and 0xFF) >= 24) {
          if (x < minX) minX = x
          if (x > maxX) maxX = x
          if (y < minY) minY = y
          if (y > maxY) maxY = y
        }
      }
    }
    if (minX > maxX || minY > maxY) {
      return source to AuthoredCoreSocket(0.50f, 0.50f, rawSocket.radiusFrac.coerceIn(0.075f, 0.165f))
    }

    val sx = rawSocket.centerXFrac * w.toFloat()
    val sy = rawSocket.centerYFrac * h.toFloat()
    val dstCx = w * 0.5f
    val dstCy = h * 0.5f
    val maxExtent =
      max(
        max(sx - minX.toFloat(), maxX.toFloat() - sx),
        max(sy - minY.toFloat(), maxY.toFloat() - sy),
      ).coerceAtLeast(1f)
    val availHalf = (min(w, h) * 0.5f - 1.5f).coerceAtLeast(4f)
    val fitScale = (availHalf / maxExtent).coerceIn(0.50f, 1.35f)
    if (
      !strippedSpecks &&
        kotlin.math.abs(sx - dstCx) < 0.75f &&
        kotlin.math.abs(sy - dstCy) < 0.75f &&
        kotlin.math.abs(fitScale - 1.0f) < 0.03f
    ) {
      return source to AuthoredCoreSocket(0.50f, 0.50f, rawSocket.radiusFrac.coerceIn(0.075f, 0.165f))
    }
    val invScale = 1f / fitScale

    val dstPx = IntArray(w * h)
    val maxSrcX = (w - 1).toFloat()
    val maxSrcY = (h - 1).toFloat()
    for (y in 0 until h) {
      val srcY = sy + (y.toFloat() - dstCy) * invScale
      if (srcY < 0f || srcY > maxSrcY) continue
      val y0 = srcY.toInt().coerceIn(0, h - 1)
      val y1 = (y0 + 1).coerceAtMost(h - 1)
      val fy = srcY - y0.toFloat()
      val invFy = 1f - fy
      val row0 = y0 * w
      val row1 = y1 * w
      val dstRow = y * w

      for (x in 0 until w) {
        val srcX = sx + (x.toFloat() - dstCx) * invScale
        if (srcX < 0f || srcX > maxSrcX) continue
        val x0 = srcX.toInt().coerceIn(0, w - 1)
        val x1 = (x0 + 1).coerceAtMost(w - 1)
        val fx = srcX - x0.toFloat()
        val invFx = 1f - fx

        val p00 = srcPx[row0 + x0]
        val p10 = srcPx[row0 + x1]
        val p01 = srcPx[row1 + x0]
        val p11 = srcPx[row1 + x1]

        val a00 = ((p00 ushr 24) and 0xFF).toFloat()
        val a10 = ((p10 ushr 24) and 0xFF).toFloat()
        val a01 = ((p01 ushr 24) and 0xFF).toFloat()
        val a11 = ((p11 ushr 24) and 0xFF).toFloat()
        if (a00 == 0f && a10 == 0f && a01 == 0f && a11 == 0f) continue

        val w00 = invFx * invFy
        val w10 = fx * invFy
        val w01 = invFx * fy
        val w11 = fx * fy

        val outAf = a00 * w00 + a10 * w10 + a01 * w01 + a11 * w11
        val outA = (outAf + 0.5f).toInt().coerceIn(0, 255)
        if (outA == 0) continue

        val invOutA = 1f / outAf.coerceAtLeast(0.001f)
        val outR =
          ((((p00 ushr 16) and 0xFF) * a00 * w00 +
            ((p10 ushr 16) and 0xFF) * a10 * w10 +
            ((p01 ushr 16) and 0xFF) * a01 * w01 +
            ((p11 ushr 16) and 0xFF) * a11 * w11) * invOutA + 0.5f).toInt().coerceIn(0, 255)
        val outG =
          ((((p00 ushr 8) and 0xFF) * a00 * w00 +
            ((p10 ushr 8) and 0xFF) * a10 * w10 +
            ((p01 ushr 8) and 0xFF) * a01 * w01 +
            ((p11 ushr 8) and 0xFF) * a11 * w11) * invOutA + 0.5f).toInt().coerceIn(0, 255)
        val outB =
          (((p00 and 0xFF) * a00 * w00 +
            (p10 and 0xFF) * a10 * w10 +
            (p01 and 0xFF) * a01 * w01 +
            (p11 and 0xFF) * a11 * w11) * invOutA + 0.5f).toInt().coerceIn(0, 255)

        dstPx[dstRow + x] = (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
      }
    }

    val centered = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    centered.setPixels(dstPx, 0, w, 0, 0, w, h)
    val centeredSocket =
      AuthoredCoreSocket(
        centerXFrac = 0.50f,
        centerYFrac = 0.50f,
        radiusFrac = (rawSocket.radiusFrac * fitScale).coerceIn(0.075f, 0.165f),
      )
    return centered to centeredSocket
  }

  /**
   * Strips stray faint perimeter pixels and detached tiny specks, then centers an authored ship
   * bitmap by its overall visible opaque hull silhouette (`(hullCx, hullCy) -> (w * 0.5f, h * 0.5f)`)
   * with uniform Pulsar-matched framing (`availHalf = min(w, h) * 0.47f`) via premultiplied-alpha
   * bilinear resampling so the entire hull sits dead-center in the Hangar ring and inside the
   * circular playfield hitbox. Maps [rawSocket] through the exact same affine transform so the
   * swirling Rift Core stays pixel-locked inside the ship's real circular socket.
   * Runs strictly once at decode/cache time (zero per-frame allocations).
   */
  internal fun centerShipBitmapOnHullSilhouette(
    source: Bitmap,
    rawSocket: AuthoredCoreSocket,
    fallbackSocket: AuthoredCoreSocket = rawSocket,
  ): Pair<Bitmap, AuthoredCoreSocket> {
    val w = source.width
    val h = source.height
    if (w < 16 || h < 16 || source.isRecycled) return source to fallbackSocket
    val srcPx = IntArray(w * h)
    source.getPixels(srcPx, 0, w, 0, 0, w, h)
    val strippedSpecks = stripStrayPerimeterSpecks(srcPx, w, h)

    var minX = w
    var maxX = -1
    var minY = h
    var maxY = -1
    for (y in 0 until h) {
      val rowOff = y * w
      for (x in 0 until w) {
        if (((srcPx[rowOff + x] ushr 24) and 0xFF) >= 24) {
          if (x < minX) minX = x
          if (x > maxX) maxX = x
          if (y < minY) minY = y
          if (y > maxY) maxY = y
        }
      }
    }
    if (minX > maxX || minY > maxY) {
      return source to fallbackSocket
    }

    val hullCx = (minX + maxX) * 0.5f
    val hullCy = (minY + maxY) * 0.5f
    val halfW = (maxX - minX + 1) * 0.5f
    val halfH = (maxY - minY + 1) * 0.5f
    val maxHalf = max(halfW, halfH).coerceAtLeast(1f)
    val dstCx = w * 0.5f
    val dstCy = h * 0.5f
    // Match Pulsar's ~94% canvas fill (half-extent 0.47 * min(w, h)) so hull sits cleanly inside circular hitbox
    val availHalf = (min(w, h) * 0.47f).coerceAtLeast(4f)
    val fitScale = (availHalf / maxHalf).coerceIn(0.75f, 1.15f)

    val rawSx = rawSocket.centerXFrac * w.toFloat()
    val rawSy = rawSocket.centerYFrac * h.toFloat()
    val mappedSocket =
      AuthoredCoreSocket(
        centerXFrac = ((dstCx + (rawSx - hullCx) * fitScale) / w.toFloat()).coerceIn(0.25f, 0.75f),
        centerYFrac = ((dstCy + (rawSy - hullCy) * fitScale) / h.toFloat()).coerceIn(0.25f, 0.75f),
        radiusFrac = (rawSocket.radiusFrac * fitScale).coerceIn(0.075f, 0.165f),
      )

    if (
      !strippedSpecks &&
        kotlin.math.abs(hullCx - dstCx) < 0.75f &&
        kotlin.math.abs(hullCy - dstCy) < 0.75f &&
        kotlin.math.abs(fitScale - 1.0f) < 0.03f
    ) {
      return source to mappedSocket
    }

    val invScale = 1f / fitScale
    val dstPx = IntArray(w * h)
    val maxSrcX = (w - 1).toFloat()
    val maxSrcY = (h - 1).toFloat()
    for (y in 0 until h) {
      val srcY = hullCy + (y.toFloat() - dstCy) * invScale
      if (srcY < 0f || srcY > maxSrcY) continue
      val y0 = srcY.toInt().coerceIn(0, h - 1)
      val y1 = (y0 + 1).coerceAtMost(h - 1)
      val fy = srcY - y0.toFloat()
      val invFy = 1f - fy
      val row0 = y0 * w
      val row1 = y1 * w
      val dstRow = y * w

      for (x in 0 until w) {
        val srcX = hullCx + (x.toFloat() - dstCx) * invScale
        if (srcX < 0f || srcX > maxSrcX) continue
        val x0 = srcX.toInt().coerceIn(0, w - 1)
        val x1 = (x0 + 1).coerceAtMost(w - 1)
        val fx = srcX - x0.toFloat()
        val invFx = 1f - fx

        val p00 = srcPx[row0 + x0]
        val p10 = srcPx[row0 + x1]
        val p01 = srcPx[row1 + x0]
        val p11 = srcPx[row1 + x1]
        val a00 = ((p00 ushr 24) and 0xFF).toFloat()
        val a10 = ((p10 ushr 24) and 0xFF).toFloat()
        val a01 = ((p01 ushr 24) and 0xFF).toFloat()
        val a11 = ((p11 ushr 24) and 0xFF).toFloat()

        val w00 = invFx * invFy
        val w10 = fx * invFy
        val w01 = invFx * fy
        val w11 = fx * fy

        val outAf = a00 * w00 + a10 * w10 + a01 * w01 + a11 * w11
        val outA = (outAf + 0.5f).toInt().coerceIn(0, 255)
        if (outA < 4) continue

        val invOutA = 1f / outAf.coerceAtLeast(0.001f)
        val outR =
          ((((p00 ushr 16) and 0xFF) * a00 * w00 +
            ((p10 ushr 16) and 0xFF) * a10 * w10 +
            ((p01 ushr 16) and 0xFF) * a01 * w01 +
            ((p11 ushr 16) and 0xFF) * a11 * w11) * invOutA + 0.5f).toInt().coerceIn(0, 255)
        val outG =
          ((((p00 ushr 8) and 0xFF) * a00 * w00 +
            ((p10 ushr 8) and 0xFF) * a10 * w10 +
            ((p01 ushr 8) and 0xFF) * a01 * w01 +
            ((p11 ushr 8) and 0xFF) * a11 * w11) * invOutA + 0.5f).toInt().coerceIn(0, 255)
        val outB =
          (((p00 and 0xFF) * a00 * w00 +
            (p10 and 0xFF) * a10 * w10 +
            (p01 and 0xFF) * a01 * w01 +
            (p11 and 0xFF) * a11 * w11) * invOutA + 0.5f).toInt().coerceIn(0, 255)

        dstPx[dstRow + x] = (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
      }
    }

    val centered = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    centered.setPixels(dstPx, 0, w, 0, 0, w, h)
    return centered to mappedSocket
  }

  /**
   * Decodes and caches the single canonical 8-ship hull sprite (`ship_<slug>_containment_3d` /
   * `ship_<slug>_3d` / `ship_<id>_3d`) with high-quality bilinear filtering and zero cross-ship or
   * alternate-set substitution in standard/high-graphics mode. Automatically verifies Solaris (7)
   * resolves to the symmetric three-lobed tripod hull and Rift Frame (10) resolves to the modular
   * patchwork hull, trims stray perimeter specks and centers Quasar (4) by its full visible opaque
   * hull silhouette (matching Pulsar's framing while aligning Quasar's circular core socket inside
   * its hitbox), and applies 4-zone multi-tone armor-only skin recoloring for Skins `1..5` without
   * extra wings.
   */
  fun getAuthoredShipLayer1BaseBitmap(
    shipId: Int,
    trimStyleOverride: Int = activeHullTrimStyle,
  ): Bitmap? {
    val effectiveTrim = trimStyleOverride.coerceIn(0, 5)
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    if (!isAuthoredShipCandidate(normalizedShip) || lowGraphicsMode || hubAssetContext == null) return null
    val cacheKey = (normalizedShip shl 8) or effectiveTrim
    synchronized(cacheLock) {
      authoredShipLayer1BaseCache[cacheKey]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
    }
    val rawDecoded =
      tryDecodeAuthoredDrawable(canonicalShipDrawableCandidates(normalizedShip), 256) ?: return null
    val rawUnaligned =
      when (normalizedShip) {
        7 -> {
          val rawScore = modularPatchworkScore(rawDecoded)
          if (rawScore > 0.50f) {
            val tripodCandidate = tryDecodeAuthoredDrawable(canonicalShipDrawableCandidates(10), 256)
            if (tripodCandidate != null && hasOpaqueShipPixels(tripodCandidate) && modularPatchworkScore(tripodCandidate) < rawScore - 0.12f) {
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
          val rawScore = modularPatchworkScore(rawDecoded)
          if (hasOpaqueShipPixels(rawDecoded) && rawScore <= 0.50f) {
            val patchworkCandidate = tryDecodeAuthoredDrawable(canonicalShipDrawableCandidates(7), 256)
            if (patchworkCandidate != null && hasOpaqueShipPixels(patchworkCandidate) && modularPatchworkScore(patchworkCandidate) > rawScore + 0.12f) {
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
    val rawBase: Bitmap
    val activeSocket: AuthoredCoreSocket
    if (normalizedShip == 4) {
      // Strip stray perimeter specks and center Quasar by its full visible opaque hull silhouette
      // (matching Pulsar's framing so the forward hammerhead stays cleanly inside the circular hitbox
      // while the circular core socket maps accurately to its true rear-central aperture)
      val detectedRawQuasarSocket = detectCoreSocketFromArmorBitmap(rawUnaligned, RAW_QUASAR_CORE_SOCKET)
      val (centeredQuasar, centeredQuasarSocket) =
        centerShipBitmapOnHullSilhouette(
          source = rawUnaligned,
          rawSocket = detectedRawQuasarSocket,
          fallbackSocket = QUASAR_CORE_SOCKET,
        )
      if (centeredQuasar !== rawUnaligned) rawUnaligned.recycle()
      rawBase = centeredQuasar
      activeSocket =
        synchronized(cacheLock) {
          authoredShipCoreSocketCache[4] = centeredQuasarSocket
          centeredQuasarSocket
        }
    } else {
      val cleanW = rawUnaligned.width
      val cleanH = rawUnaligned.height
      if (cleanW >= 16 && cleanH >= 16) {
        val cleanPx = IntArray(cleanW * cleanH)
        rawUnaligned.getPixels(cleanPx, 0, cleanW, 0, 0, cleanW, cleanH)
        if (stripStrayPerimeterSpecks(cleanPx, cleanW, cleanH)) {
          val cleaned = Bitmap.createBitmap(cleanW, cleanH, Bitmap.Config.ARGB_8888)
          cleaned.setPixels(cleanPx, 0, cleanW, 0, 0, cleanW, cleanH)
          rawUnaligned.recycle()
          rawBase = cleaned
        } else {
          rawBase = rawUnaligned
        }
      } else {
        rawBase = rawUnaligned
      }
      activeSocket =
        synchronized(cacheLock) {
          authoredShipCoreSocketCache[normalizedShip]
        } ?: run {
          val fallbackSocket = canonicalDefaultCoreSocketForShip(normalizedShip)
          val detected = detectCoreSocketFromArmorBitmap(rawBase, fallbackSocket)
          val resolved =
            if (detected === fallbackSocket) {
              fallbackSocket
            } else {
              AuthoredCoreSocket(
                centerXFrac = detected.centerXFrac.coerceIn(0.30f, 0.70f),
                centerYFrac = detected.centerYFrac.coerceIn(0.30f, 0.70f),
                radiusFrac = detected.radiusFrac.coerceIn(0.075f, 0.165f),
              )
            }
          synchronized(cacheLock) {
            authoredShipCoreSocketCache[normalizedShip] = resolved
          }
          resolved
        }
    }
    val skinned =
      if (effectiveTrim in 1..5) {
        applyAuthoredShipSkinColorLayer(rawBase, effectiveTrim, activeSocket)
      } else {
        rawBase
      }
    if (skinned !== rawBase) rawBase.recycle()
    synchronized(cacheLock) {
      authoredShipLayer1BaseCache[cacheKey]?.let { existing ->
        if (!existing.isRecycled) {
          if (skinned !== existing) skinned.recycle()
          return existing
        }
      }
      authoredShipLayer1BaseCache[cacheKey] = skinned
      return skinned
    }
  }

  /**
   * Verifies that a Layer-2 flux overlay aligns strictly within its Layer-1 base hull silhouette
   * (rejecting mismatched or doubled ship overlays whose visible pixels spill outside the base hull).
   */
  internal fun isFluxOverlayAlignedWithBaseHull(
    baseHull: Bitmap,
    fluxOverlay: Bitmap,
  ): Boolean {
    val w = min(baseHull.width, fluxOverlay.width)
    val h = min(baseHull.height, fluxOverlay.height)
    if (w < 16 || h < 16 || baseHull.isRecycled || fluxOverlay.isRecycled) return false
    val total = w * h
    val basePx = IntArray(total)
    val fluxPx = IntArray(total)
    baseHull.getPixels(basePx, 0, w, 0, 0, w, h)
    fluxOverlay.getPixels(fluxPx, 0, w, 0, 0, w, h)
    var visibleFluxCount = 0
    var outsideBaseCount = 0
    for (i in 0 until total) {
      val fa = (fluxPx[i] ushr 24) and 0xFF
      if (fa < 40) continue
      visibleFluxCount++
      val ba = (basePx[i] ushr 24) and 0xFF
      if (ba < 48) {
        outsideBaseCount++
      }
    }
    if (visibleFluxCount < 32) return false
    val outsideRatio = outsideBaseCount.toFloat() / visibleFluxCount.toFloat()
    return outsideRatio <= 0.06f
  }

  /**
   * Alternate multi-layer flux overlays are retired in favor of the single canonical 8-ship set
   * with live procedural swirling Rift Cores inside each hull's open circular core socket.
   */
  fun getAuthoredShipLayer2FluxBitmap(
    @Suppress("UNUSED_PARAMETER") shipId: Int,
    @Suppress("UNUSED_PARAMETER") trimStyleOverride: Int = activeHullTrimStyle,
  ): Bitmap? = null

  private fun tryDecodeAuthoredShipBitmap(
    normalizedShip: Int,
    isAllied: Boolean,
    effectiveTrim: Int,
  ): Bitmap? {
    // Strictly decode the single canonical 8-ship set (`ship_<slug>_containment_3d` /
    // `ship_<slug>_3d` / `ship_<id>_3d`) across all 8 ships (1, 4, 5, 6, 7, 8, 9, 10) in
    // standard/high-graphics mode. Never substitute alternate sets or cross-ship sprites; absent
    // drawables cleanly return null and fall back to procedural geometry.
    if (!isAuthoredShipCandidate(normalizedShip) || lowGraphicsMode || hubAssetContext == null) return null
    val shipAccentColor = RiftCodex.getShipById(normalizedShip).accentColorHex
    val canonicalHull = getAuthoredShipLayer1BaseBitmap(normalizedShip, effectiveTrim) ?: return null
    if (canonicalHull.isRecycled) return null
    return enhancePlayfieldShipContrast(canonicalHull, isAllied, shipAccentColor)
  }

  /**
   * Scans the decoded Layer-1 base hull bitmap once at load time via bounded 4-neighbor BFS
   * starting from the transparent (`alpha < 32`) pixel nearest `(0.50 * w, 0.50 * h)` inside the
   * central containment-ring cavity (`x` in `0.28..0.72`, `y` in `0.28..0.72`) to locate the open
   * Rift Core socket without touching the bitmap border and compute its true hollow radius (up to
   * `0.26f`).
   */
  internal fun detectCoreSocketFromArmorBitmap(
    bmp: Bitmap,
    fallbackSocket: AuthoredCoreSocket = DEFAULT_PULSAR_CORE_SOCKET,
  ): AuthoredCoreSocket {
    val w = bmp.width
    val h = bmp.height
    if (w < 16 || h < 16) return fallbackSocket
    val total = w * h
    val pixels = IntArray(total)
    bmp.getPixels(pixels, 0, w, 0, 0, w, h)

    val minX = (w * 0.28f).toInt().coerceIn(1, w - 2)
    val maxX = (w * 0.72f).toInt().coerceIn(minX, w - 2)
    val minY = (h * 0.28f).toInt().coerceIn(1, h - 2)
    val maxY = (h * 0.72f).toInt().coerceIn(minY, h - 2)
    val targetX = w * 0.50f
    val targetY = h * 0.50f

    val visited = BooleanArray(total)
    val queue = IntArray(total)

    while (true) {
      var seedIdx = -1
      var bestDistSq = Float.MAX_VALUE
      for (y in minY..maxY) {
        val rowOff = y * w
        val dy = y.toFloat() - targetY
        for (x in minX..maxX) {
          val idx = rowOff + x
          if (visited[idx]) continue
          val alpha = (pixels[idx] ushr 24) and 0xFF
          if (alpha >= 32) continue
          val dx = x.toFloat() - targetX
          val dSq = dx * dx + dy * dy
          if (dSq < bestDistSq) {
            bestDistSq = dSq
            seedIdx = idx
          }
        }
      }
      if (seedIdx < 0) break

      var head = 0
      var tail = 0
      visited[seedIdx] = true
      queue[tail++] = seedIdx
      var touchesBorder = false
      var count = 0
      var sumX = 0L
      var sumY = 0L

      while (head < tail) {
        val cur = queue[head++]
        val cx = cur % w
        val cy = cur / w
        if (cx == 0 || cx == w - 1 || cy == 0 || cy == h - 1) {
          touchesBorder = true
        }
        count++
        sumX += cx.toLong()
        sumY += cy.toLong()

        if (cx > 0) {
          val n = cur - 1
          if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) < 32) {
            visited[n] = true
            queue[tail++] = n
          }
        }
        if (cx < w - 1) {
          val n = cur + 1
          if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) < 32) {
            visited[n] = true
            queue[tail++] = n
          }
        }
        if (cy > 0) {
          val n = cur - w
          if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) < 32) {
            visited[n] = true
            queue[tail++] = n
          }
        }
        if (cy < h - 1) {
          val n = cur + w
          if (!visited[n] && ((pixels[n] ushr 24) and 0xFF) < 32) {
            visited[n] = true
            queue[tail++] = n
          }
        }
      }

      if (!touchesBorder && count >= 16) {
        val meanXFrac = (sumX.toFloat() / count.toFloat()) / w.toFloat()
        val meanYFrac = (sumY.toFloat() / count.toFloat()) / h.toFloat()
        val equivRadiusFrac = (kotlin.math.sqrt(count.toFloat() / PI.toFloat()) / w.toFloat()).coerceIn(0.065f, 0.26f)
        return AuthoredCoreSocket(
          centerXFrac = meanXFrac.coerceIn(0.28f, 0.72f),
          centerYFrac = meanYFrac.coerceIn(0.28f, 0.72f),
          radiusFrac = equivRadiusFrac,
        )
      }
    }

    // Pass 2: For chunky arcade hulls whose Rift Core socket is painted solid abyss-black inside an
    // opaque armor collar (rather than alpha-cutout), locate the largest interior dark-void cavity.
    fun isDarkVoidPixel(argb: Int): Boolean {
      val a = (argb ushr 24) and 0xFF
      if (a < 200) return false
      val r = (argb ushr 16) and 0xFF
      val g = (argb ushr 8) and 0xFF
      val b = argb and 0xFF
      return max(r, max(g, b)) <= 18
    }

    visited.fill(false)
    val darkMinX = (w * 0.25f).toInt().coerceIn(1, w - 2)
    val darkMaxX = (w * 0.75f).toInt().coerceIn(darkMinX, w - 2)
    val darkMinY = (h * 0.25f).toInt().coerceIn(1, h - 2)
    val darkMaxY = (h * 0.75f).toInt().coerceIn(darkMinY, h - 2)
    var bestCount = 0
    var bestSumX = 0L
    var bestSumY = 0L

    for (y in darkMinY..darkMaxY) {
      val rowOff = y * w
      for (x in darkMinX..darkMaxX) {
        val startIdx = rowOff + x
        if (visited[startIdx] || !isDarkVoidPixel(pixels[startIdx])) continue
        var head = 0
        var tail = 0
        visited[startIdx] = true
        queue[tail++] = startIdx
        var touchesExterior = false
        var count = 0
        var sumX = 0L
        var sumY = 0L

        while (head < tail) {
          val cur = queue[head++]
          val cx = cur % w
          val cy = cur / w
          if (cx == 0 || cx == w - 1 || cy == 0 || cy == h - 1) {
            touchesExterior = true
          }
          count++
          sumX += cx.toLong()
          sumY += cy.toLong()

          if (cx > 0) {
            val n = cur - 1
            if (((pixels[n] ushr 24) and 0xFF) < 32) {
              touchesExterior = true
            } else if (!visited[n] && isDarkVoidPixel(pixels[n])) {
              visited[n] = true
              queue[tail++] = n
            }
          }
          if (cx < w - 1) {
            val n = cur + 1
            if (((pixels[n] ushr 24) and 0xFF) < 32) {
              touchesExterior = true
            } else if (!visited[n] && isDarkVoidPixel(pixels[n])) {
              visited[n] = true
              queue[tail++] = n
            }
          }
          if (cy > 0) {
            val n = cur - w
            if (((pixels[n] ushr 24) and 0xFF) < 32) {
              touchesExterior = true
            } else if (!visited[n] && isDarkVoidPixel(pixels[n])) {
              visited[n] = true
              queue[tail++] = n
            }
          }
          if (cy < h - 1) {
            val n = cur + w
            if (((pixels[n] ushr 24) and 0xFF) < 32) {
              touchesExterior = true
            } else if (!visited[n] && isDarkVoidPixel(pixels[n])) {
              visited[n] = true
              queue[tail++] = n
            }
          }
        }

        if (!touchesExterior && count > bestCount) {
          bestCount = count
          bestSumX = sumX
          bestSumY = sumY
        }
      }
    }

    if (bestCount >= 48) {
      val meanXFrac = (bestSumX.toFloat() / bestCount.toFloat()) / w.toFloat()
      val meanYFrac = (bestSumY.toFloat() / bestCount.toFloat()) / h.toFloat()
      val equivRadiusFrac = (kotlin.math.sqrt(bestCount.toFloat() / PI.toFloat()) / w.toFloat()).coerceIn(0.095f, 0.140f)
      return AuthoredCoreSocket(
        centerXFrac = meanXFrac.coerceIn(0.32f, 0.68f),
        centerYFrac = meanYFrac.coerceIn(0.32f, 0.68f),
        radiusFrac = equivRadiusFrac,
      )
    }
    return fallbackSocket
  }

  /**
   * Returns the open circular Rift Core socket descriptor for [shipId] in the single canonical
   * 8-ship set with zero per-frame heap allocations (cached detected socket or calibrated default).
   */
  fun getAuthoredShipCoreSocket(shipId: Int): AuthoredCoreSocket {
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    return synchronized(cacheLock) {
      authoredShipCoreSocketCache[normalizedShip]
    } ?: canonicalDefaultCoreSocketForShip(normalizedShip)
  }

  /**
   * Returns the cached authored Layer-1 base hull (`ship_${slug}_layer1_base_3d`) for any of the 8
   * ships when `!lowGraphicsMode`, with Skins `1..5` applied cleanly. Returns `null` in Low
   * Graphics mode or when absent (never falls back to legacy `ship_*_layer2_armor_3d`).
   */
  fun getAuthoredShipArmorLayerBitmap(
    shipId: Int,
    trimStyleOverride: Int = activeHullTrimStyle,
  ): Bitmap? = getAuthoredShipLayer1BaseBitmap(shipId, trimStyleOverride)

  /**
   * Returns the cached Layer-1 dark sculpted silhouette outline bitmap (`ship_${slug}_layer1_outline_3d`)
   * for authored hulls when `!lowGraphicsMode`.
   */
  fun getAuthoredShipOutlineLayerBitmap(shipId: Int): Bitmap? {
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    if (!isAuthoredShipCandidate(normalizedShip) || lowGraphicsMode || hubAssetContext == null) return null
    synchronized(cacheLock) {
      authoredShipOutlineLayerCache[normalizedShip]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
    }
    val slug = shipSlugForId(normalizedShip)
    val outline = tryDecodeAuthoredDrawable(listOf("ship_${slug}_layer1_outline_3d"), 256) ?: return null
    synchronized(cacheLock) {
      authoredShipOutlineLayerCache[normalizedShip]?.let { existing ->
        if (!existing.isRecycled) {
          if (outline !== existing) outline.recycle()
          return existing
        }
      }
      authoredShipOutlineLayerCache[normalizedShip] = outline
      return outline
    }
  }

  /**
   * Returns the cached untouched Layer-3 core/energy bitmap (`ship_${slug}_layer3_core_3d` /
   * `ship_${slug}_layer3_core_fx_3d` / `ship_${slug}_layer3_glow_3d`) for authored hulls.
   */
  fun getAuthoredShipLayer3CoreFxBitmap(shipId: Int): Bitmap? {
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    if (!isAuthoredShipCandidate(normalizedShip) || lowGraphicsMode || hubAssetContext == null) return null
    synchronized(cacheLock) {
      authoredShipLayer3CoreFxCache[normalizedShip]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
    }
    val slug = shipSlugForId(normalizedShip)
    val coreFx =
      tryDecodeAuthoredDrawable(
        listOf(
          "ship_${slug}_layer3_core_3d",
          "ship_${slug}_layer3_core_fx_3d",
          "ship_${slug}_layer3_glow_3d",
          "ship_${slug}_layer3_3d",
        ),
        256,
      ) ?: return null
    synchronized(cacheLock) {
      authoredShipLayer3CoreFxCache[normalizedShip]?.let { existing ->
        if (!existing.isRecycled) {
          if (coreFx !== existing) coreFx.recycle()
          return existing
        }
      }
      authoredShipLayer3CoreFxCache[normalizedShip] = coreFx
      return coreFx
    }
  }

  /**
   * Returns the cached static Layer-1 base hull (`ship_${slug}_layer1_base_3d`) for authored hulls
   * with Skins `1..5` applied cleanly (never stacks legacy Layer-1 outline + Layer-2 armor).
   */
  fun getAuthoredShipOutlineAndArmorBitmap(
    shipId: Int,
    trimStyleOverride: Int = activeHullTrimStyle,
  ): Bitmap? = getAuthoredShipLayer1BaseBitmap(shipId, trimStyleOverride)

  /**
   * Decodes or extracts the static Layer-3 core & conduit glow bitmap for authored hulls once per
   * `(shipId, skinStyle)` and caches it in [authoredShipLayer3GlowCache] for zero-allocation rendering.
   */
  fun getAuthoredShipLayer3GlowBitmap(
    shipId: Int,
    trimStyleOverride: Int = activeHullTrimStyle,
  ): Bitmap? {
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    val effectiveTrim = trimStyleOverride.coerceIn(0, 5)
    if (!isAuthoredShipCandidate(normalizedShip) || lowGraphicsMode || hubAssetContext == null) return null
    val cacheKey = ((normalizedShip.toLong() and 0xFFL) shl 8) or (effectiveTrim.toLong() and 0xFFL)
    synchronized(cacheLock) {
      authoredShipLayer3GlowCache[cacheKey]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
    }

    val slug = shipSlugForId(normalizedShip)
    val rawLayer3: Bitmap? =
      tryDecodeAuthoredDrawable(
        listOf(
          "ship_${slug}_layer3_core_3d",
          "ship_${slug}_layer3_glow_3d",
          "ship_${slug}_layer3_core_fx_3d",
          "ship_${slug}_layer3_3d",
        ),
        256,
      )
        ?: run {
          val full3 = tryDecodeAuthoredDrawable(listOf("ship_${slug}_3d"), 256) ?: return null
          val armor2 = tryDecodeAuthoredDrawable(listOf("ship_${slug}_layer2_armor_3d"), 256)
          val outline1 = tryDecodeAuthoredDrawable(listOf("ship_${slug}_layer1_outline_3d"), 256)
          if (armor2 == null) {
            outline1?.recycle()
            return@run full3
          }
          val w = full3.width
          val h = full3.height
          val total = w * h
          val p3Arr = IntArray(total)
          val p2Arr = IntArray(total)
          full3.getPixels(p3Arr, 0, w, 0, 0, w, h)
          if (armor2.width == w && armor2.height == h) {
            armor2.getPixels(p2Arr, 0, w, 0, 0, w, h)
          } else {
            val scaled2 = Bitmap.createScaledBitmap(armor2, w, h, true)
            scaled2.getPixels(p2Arr, 0, w, 0, 0, w, h)
            if (scaled2 !== armor2) scaled2.recycle()
          }
          val p1Arr =
            if (outline1 != null) {
              IntArray(total).also { arr ->
                if (outline1.width == w && outline1.height == h) {
                  outline1.getPixels(arr, 0, w, 0, 0, w, h)
                } else {
                  val scaled1 = Bitmap.createScaledBitmap(outline1, w, h, true)
                  scaled1.getPixels(arr, 0, w, 0, 0, w, h)
                  if (scaled1 !== outline1) scaled1.recycle()
                }
              }
            } else {
              null
            }
          full3.recycle()
          armor2.recycle()
          outline1?.recycle()

          val outPixels = IntArray(total)
          for (i in 0 until total) {
            val p3 = p3Arr[i]
            val a3 = (p3 ushr 24) and 0xFF
            if (a3 < 12) continue
            val r3 = (p3 ushr 16) and 0xFF
            val g3 = (p3 ushr 8) and 0xFF
            val b3 = p3 and 0xFF
            val p2 = p2Arr[i]
            val a2 = (p2 ushr 24) and 0xFF
            val r2 = (p2 ushr 16) and 0xFF
            val g2 = (p2 ushr 8) and 0xFF
            val b2 = p2 and 0xFF
            if (a2 < 48) {
              val luma3 = (r3 * 299 + g3 * 587 + b3 * 114) / 1000
              val maxC3 = max(r3, max(g3, b3))
              val minC3 = min(r3, min(g3, b3))
              val chroma3 = maxC3 - minC3
              val a1 = if (p1Arr != null) (p1Arr[i] ushr 24) and 0xFF else 0
              val isDarkOutlineOnly = a1 >= 80 && luma3 < 70 && chroma3 < 44
              if (!isDarkOutlineOnly && (luma3 >= 40 || chroma3 >= 30)) {
                outPixels[i] = (a3 shl 24) or (r3 shl 16) or (g3 shl 8) or b3
              }
            } else {
              val dr = (r3 - r2).coerceAtLeast(0)
              val dg = (g3 - g2).coerceAtLeast(0)
              val db = (b3 - b2).coerceAtLeast(0)
              val maxDelta = max(dr, max(dg, db))
              val sumDelta = dr + dg + db
              if (maxDelta >= 16 || sumDelta >= 32) {
                val glowAlpha = (((maxDelta - 10) * 255) / 74).coerceIn(0, a3)
                if (glowAlpha >= 8) {
                  outPixels[i] = (glowAlpha shl 24) or (r3 shl 16) or (g3 shl 8) or b3
                }
              }
            }
          }
          Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(outPixels, 0, w, 0, 0, w, h)
          }
        }

    val finalLayer3 =
      if (rawLayer3 != null && effectiveTrim in 1..5) {
        val skinGlowHex =
          when (effectiveTrim) {
            1 -> 0x67E8F9 // Obsidian Ice-Cyan
            2 -> 0xFDE047 // Sovereign Solar Gold
            3 -> 0xF472B6 // Rift Singularity Violet
            4 -> 0xFB7185 // Crimson Forge
            5 -> 0x7DD3FC // Cryo-Titanium
            else -> 0x00F5D4
          }
        val tr = ((skinGlowHex ushr 16) and 0xFF) / 255f
        val tg = ((skinGlowHex ushr 8) and 0xFF) / 255f
        val tb = (skinGlowHex and 0xFF) / 255f
        val w = rawLayer3.width
        val h = rawLayer3.height
        val px = IntArray(w * h)
        rawLayer3.getPixels(px, 0, w, 0, 0, w, h)
        for (i in px.indices) {
          val p = px[i]
          val a = (p ushr 24) and 0xFF
          if (a < 4) continue
          val rf = ((p ushr 16) and 0xFF) / 255f
          val gf = ((p ushr 8) and 0xFF) / 255f
          val bf = (p and 0xFF) / 255f
          val luma = (0.299f * rf + 0.587f * gf + 0.114f * bf).coerceIn(0f, 1f)
          val whiteHot = ((luma - 0.74f) / 0.26f).coerceIn(0f, 1f)
          val outR = (((tr * (0.35f + 0.65f * luma)) * (1f - whiteHot) + whiteHot) * 255f).roundToInt().coerceIn(0, 255)
          val outG = (((tg * (0.35f + 0.65f * luma)) * (1f - whiteHot) + whiteHot) * 255f).roundToInt().coerceIn(0, 255)
          val outB = (((tb * (0.35f + 0.65f * luma)) * (1f - whiteHot) + whiteHot) * 255f).roundToInt().coerceIn(0, 255)
          px[i] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
        }
        val tinted = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        tinted.setPixels(px, 0, w, 0, 0, w, h)
        rawLayer3.recycle()
        tinted
      } else {
        rawLayer3
      }

    if (finalLayer3 == null) return null
    synchronized(cacheLock) {
      authoredShipLayer3GlowCache[cacheKey]?.let { existing ->
        if (!existing.isRecycled) {
          if (finalLayer3 !== existing) finalLayer3.recycle()
          return existing
        }
      }
      authoredShipLayer3GlowCache[cacheKey] = finalLayer3
      return finalLayer3
    }
  }

  /** Backwards-compatible wrapper for Pulsar (`shipId == 1`) Layer-3 glow bitmap. */
  fun getAuthoredPulsarLayer3GlowBitmap(
    trimStyleOverride: Int = activeHullTrimStyle,
  ): Bitmap? = getAuthoredShipLayer3GlowBitmap(1, trimStyleOverride)

  /**
   * Draws a [RelightableSpriteBundle] directly in bitmap-local space (`0..w`, `0..h`) under the
   * caller's active matrix transform using calm ambient directional normal-map relighting
   * (`light1Intensity` ~ `0.24f`, `light2Intensity` ~ `0.14f`) with zero per-frame heap allocations.
   */
  fun drawNormalMappedBitmapLocal(
    canvas: Canvas,
    bundle: RelightableSpriteBundle,
    paintAlpha: Int = 255,
    rimDepth: Float = 1.0f,
    light1LocalX: Float = -0.82f,
    light1LocalY: Float = -0.92f,
    light1Color: Int = Color.WHITE,
    light1Intensity: Float = 0.24f,
    light2LocalX: Float = 0.88f,
    light2LocalY: Float = 0.76f,
    light2Color: Int = Color.rgb(168, 226, 255),
    light2Intensity: Float = 0.14f,
  ) {
    val clampedAlpha = paintAlpha.coerceIn(0, 255)
    if (clampedAlpha <= 1 || bundle.albedoBitmap.isRecycled) return
    val w = bundle.albedoBitmap.width.toFloat().coerceAtLeast(1f)
    val h = bundle.albedoBitmap.height.toFloat().coerceAtLeast(1f)
    val i1 = light1Intensity.coerceIn(0f, 0.45f)
    val i2 = light2Intensity.coerceIn(0f, 0.35f)
    if (
      !lowGraphicsMode &&
        (i1 + i2) > 0.04f &&
        Build.VERSION.SDK_INT >= 33 &&
        canvas.isHardwareAccelerated &&
        pbrRelightShaderCursor < pbrRelightShaderPool.size
    ) {
      val shader = pbrRelightShaderPool[pbrRelightShaderCursor] as? RuntimeShader
      if (shader != null) {
        pbrRelightShaderCursor++
        shader.setInputBuffer("uAlbedo", bundle.albedoShader)
        shader.setInputBuffer("uNormalSpec", bundle.normalSpecShader)
        shader.setFloatUniform("uSpriteSize", w, h)
        shader.setFloatUniform("uLight1LocalXY", light1LocalX, light1LocalY)
        shader.setFloatUniform(
          "uLight1RGB",
          Color.red(light1Color) / 255f,
          Color.green(light1Color) / 255f,
          Color.blue(light1Color) / 255f,
        )
        shader.setFloatUniform("uLight1Intensity", i1)
        shader.setFloatUniform("uLight2LocalXY", light2LocalX, light2LocalY)
        shader.setFloatUniform(
          "uLight2RGB",
          Color.red(light2Color) / 255f,
          Color.green(light2Color) / 255f,
          Color.blue(light2Color) / 255f,
        )
        shader.setFloatUniform("uLight2Intensity", i2)
        shader.setFloatUniform("uRimDepth", rimDepth.coerceIn(0.25f, 2.0f))

        pbrRelightShaderPaint.shader = shader
        if (clampedAlpha != 255) pbrRelightShaderPaint.alpha = clampedAlpha
        canvas.drawRect(0f, 0f, w, h, pbrRelightShaderPaint)
        pbrRelightShaderPaint.shader = null
        if (clampedAlpha != 255) pbrRelightShaderPaint.alpha = 255
        return
      }
    }
    if (clampedAlpha != 255) pbrFallbackBasePaint.alpha = clampedAlpha
    canvas.drawBitmap(bundle.albedoBitmap, 0f, 0f, pbrFallbackBasePaint)
    if (clampedAlpha != 255) pbrFallbackBasePaint.alpha = 255
  }

  /**
   * Bakes procedural ship geometry strictly as the fallback when [lowGraphicsMode] is `true` or
   * when an authored canonical ship drawable is genuinely absent.
   */
  fun bakeProceduralShipBitmap(
    shipId: Int,
    isAllied: Boolean = true,
    hullTrimStyle: Int = 0,
  ): Bitmap {
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    val effectiveTrim = hullTrimStyle.coerceIn(0, 5)
    if (normalizedShip == 10) {
      val recipeSnapshot =
        synchronized(cacheLock) { lastCustomShip9Recipe ?: RiftCodex.activeCustomShipSlot.visualRecipe }
      return if (effectiveTrim == 0) {
        if (isAllied) customShip9AlliedBitmap else customShip9HostileBitmap
      } else {
        bakeCustomShip9Bitmap(recipeSnapshot, 256, isAllied, effectiveTrim)
      }
    }
    return if (effectiveTrim != 0) {
      bakeShipBitmap(RiftCodex.getShipById(normalizedShip), 256, isAllied, effectiveTrim)
    } else {
      val map = if (isAllied) alliedShipBitmaps else hostileShipBitmaps
      map[normalizedShip] ?: bakeShipBitmap(RiftCodex.getShipById(normalizedShip), 256, isAllied)
    }
  }

  fun getShipSprite(
    shipId: Int,
    isAllied: Boolean = true,
    @Suppress("UNUSED_PARAMETER") isHitFlashing: Boolean = false,
    trimStyleOverride: Int = if (isAllied) activeHullTrimStyle else 0,
  ): Bitmap {
    val effectiveTrim = trimStyleOverride.coerceIn(0, 5)
    val normalizedShip = if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)
    val hasAssetCtx = hubAssetContext != null && !lowGraphicsMode
    if (normalizedShip == 10) {
      val versionSalt: Int
      synchronized(cacheLock) {
        versionSalt = customShip9Version and 0xFFF
        val cacheKey =
          (versionSalt shl 16) or (10 shl 8) or (effectiveTrim shl 1) or (if (isAllied) 1 else 0)
        trimmedShipSpriteCache[cacheKey]?.let { return it }
      }
      val cacheKey =
        (versionSalt shl 16) or (10 shl 8) or (effectiveTrim shl 1) or (if (isAllied) 1 else 0)
      val authored = if (hasAssetCtx) tryDecodeAuthoredShipBitmap(10, isAllied, effectiveTrim) else null
      val resolved = authored ?: bakeProceduralShipBitmap(10, isAllied, effectiveTrim)
      if (hasAssetCtx || effectiveTrim != 0) {
        synchronized(cacheLock) {
          trimmedShipSpriteCache[cacheKey]?.let { return it }
          trimmedShipSpriteCache[cacheKey] = resolved
          return resolved
        }
      }
      return resolved
    }

    val cacheKey = (normalizedShip shl 8) or (effectiveTrim shl 1) or (if (isAllied) 1 else 0)
    if (hasAssetCtx || effectiveTrim != 0) {
      synchronized(cacheLock) {
        trimmedShipSpriteCache[cacheKey]?.let { return it }
      }
      val authored = if (hasAssetCtx) tryDecodeAuthoredShipBitmap(normalizedShip, isAllied, effectiveTrim) else null
      val resolved = authored ?: bakeProceduralShipBitmap(normalizedShip, isAllied, effectiveTrim)
      synchronized(cacheLock) {
        trimmedShipSpriteCache[cacheKey]?.let { return it }
        trimmedShipSpriteCache[cacheKey] = resolved
        return resolved
      }
    }
    return bakeProceduralShipBitmap(normalizedShip, isAllied, effectiveTrim)
  }

  fun invalidateCustomBuffIcon(buffType: Int) {
    synchronized(cacheLock) {
      customBuffIconCache.remove(buffType)
    }
  }

  fun getBuffIconBitmap(buffType: Int): Bitmap {
    synchronized(cacheLock) {
      customBuffIconCache[buffType]?.let { return it }
    }
    if (buffType >= 0 && hubAssetContext != null && !lowGraphicsMode) {
      val authored = tryDecodeAuthoredDrawable(listOf("buff_${buffType}_3d", "buff_${buffType}"), 128)
      if (authored != null) {
        synchronized(cacheLock) {
          customBuffIconCache[buffType]?.let { return it }
          customBuffIconCache[buffType] = authored
          return authored
        }
      }
    }
    if (buffType in 0..19 || buffType in -14..-10) {
      val fallback = buffIconBitmaps[buffType] ?: buffIconBitmaps[10]!!
      if (hubAssetContext != null) {
        synchronized(cacheLock) {
          customBuffIconCache[buffType] = fallback
        }
      }
      return fallback
    }
    val entry = RiftCodex.getBuffRegistryByIndex(buffType)
    if (entry != null) {
      val baked = bakeCustomBuffIconBitmap(entry, 68)
      synchronized(cacheLock) {
        customBuffIconCache[buffType]?.let { return it }
        customBuffIconCache[buffType] = baked
        return baked
      }
    }
    return buffIconBitmaps[buffType.mod(20)] ?: buffIconBitmaps[0]!!
  }

  fun getPrimaryWeaponIconBitmap(primaryId: String): Bitmap {
    val norm = primaryId.trim().uppercase()
    val canonical =
      when (norm) {
        "NEEDLER", "ION_NEEDLER", "NANITE_SWARM", "NANITES" -> "NANITES"
        else -> norm
      }
    synchronized(cacheLock) {
      primaryWeaponIconCache[canonical]?.let { return it }
      primaryWeaponIconCache[norm]?.let { return it }
    }
    val drawableCandidates =
      if (canonical == "NANITES") {
        listOf("wpn_nanites_3d", "wpn_nanites", "wpn_ion_needler_3d", "wpn_ion_needler")
      } else {
        listOf("wpn_${canonical.lowercase()}_3d", "wpn_${canonical.lowercase()}")
      }
    val baked =
      (if (!lowGraphicsMode) {
        tryDecodeAuthoredDrawable(drawableCandidates, 128)
      } else {
        null
      }) ?: bakePrimaryWeaponIconBitmap(canonical, 68)
    synchronized(cacheLock) {
      primaryWeaponIconCache[canonical]?.let { return it }
      primaryWeaponIconCache[canonical] = baked
      return baked
    }
  }

  fun getPrimaryWeaponIconForShip(spec: ShipSpec): Bitmap {
    val archetype =
      if (spec.id == 10 || spec.isCustomModularFrame) {
        RiftCodex.activeCustomShipSlot.primaryArchetype
      } else {
        when (spec.id) {
          1 -> "SNIPER_RAIL"
          4 -> "HEAVY_PLASMA"
          5 -> "PARALLEL_AUTOCANNON"
          6 -> "NANITES"
          7 -> "TRI_PRISM"
          8 -> "TWIN_SCATTER"
          9 -> "ANGLED_PULSE"
          else -> "LIGHT_PULSE"
        }
      }
    return getPrimaryWeaponIconBitmap(archetype)
  }

  private fun normalizeSecondaryIconCode(rawCode: String): String {
    val clean = rawCode.trim().uppercase()
    return when {
      clean == "BURST" -> "NOVA_RING"
      clean.equals("SH" + "OTGUN", ignoreCase = true) -> "SHATTER_CONE"
      clean.equals("MI" + "SSILE", ignoreCase = true) -> "SEEKER_TORPEDO"
      clean.equals("DISC", ignoreCase = true) -> "CHAKRAM"
      clean == "PLASMA" || clean == "CORONA" -> "PLASMA_SHIELD"
      clean == "CONDUIT" || clean == "FLUX_CONDUIT" || clean == "FLUX_REGEN" -> "FLUX_REGEN_AOE"
      else -> clean
    }
  }

  fun getSecondaryAbilityIconBitmap(secondaryId: String): Bitmap {
    val norm = normalizeSecondaryIconCode(secondaryId)
    synchronized(cacheLock) {
      secondaryAbilityIconCache[norm]?.let { return it }
    }
    if (hubAssetContext != null && !lowGraphicsMode) {
      val authored = tryDecodeAuthoredDrawable(listOf("wpn_${norm.lowercase()}_3d", "wpn_${norm.lowercase()}"), 128)
      if (authored != null) {
        synchronized(cacheLock) {
          secondaryAbilityIconCache[norm]?.let { return it }
          secondaryAbilityIconCache[norm] = authored
          return authored
        }
      }
    }
    val crateBuffIndex =
      when (norm) {
        "NOVA_RING" -> 0
        "SHATTER_CONE" -> 1
        "SEEKER_TORPEDO" -> 2
        "HOLO_PHANTOM" -> 3
        "STASIS_BARRIER" -> 4
        "HYPER_SURGE" -> 5
        "REPEL_PULSE" -> 7
        "NATIVE_MULTI" -> 8
        "NATIVE_RICOCHET" -> 9
        "SWARM_DRONES" -> 11
        "TRACTOR_BEAM" -> 12
        "PROX_SEEKER" -> 13
        "LANCE_BEAM" -> 14
        "CHAKRAM" -> 15
        "PLASMA_SHIELD" -> 16
        "FLUX_REGEN_AOE" -> 17
        else -> Int.MIN_VALUE
      }
    if (crateBuffIndex != Int.MIN_VALUE) {
      val buffBmp = getBuffIconBitmap(crateBuffIndex)
      if (hubAssetContext != null) {
        synchronized(cacheLock) {
          secondaryAbilityIconCache[norm] = buffBmp
        }
      }
      return buffBmp
    }
    val customEntry = RiftCodex.getBuffRegistryEntry(norm)
    if (customEntry != null && customEntry.isCustomForged) {
      return getBuffIconBitmap(customEntry.buffTypeIndex)
    }
    val baked = bakeSecondaryAbilityIconBitmap(norm, 68)
    synchronized(cacheLock) {
      secondaryAbilityIconCache[norm]?.let { return it }
      secondaryAbilityIconCache[norm] = baked
      return baked
    }
  }

  private fun drawHardwareHexWeaponCapsule(c: Canvas, sizePx: Int, accentColor: Int) {
    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val r = sizePx * 0.45f
    val ar = Color.red(accentColor)
    val ag = Color.green(accentColor)
    val ab = Color.blue(accentColor)

    // 1. Ambient radial ordnance halo
    c.drawCircle(
      cx,
      cy,
      sizePx * 0.48f,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            sizePx * 0.48f,
            intArrayOf(
              Color.argb(122, ar, ag, ab),
              Color.argb(44, ar, ag, ab),
              Color.argb(0, ar, ag, ab),
            ),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )

    // 2. Sculpted rounded hexagonal gunmetal housing
    val hex = Path()
    for (i in 0 until 6) {
      val a = (i * PI / 3.0 - PI / 6.0).toFloat()
      val px = cx + cos(a) * r
      val py = cy + sin(a) * r
      if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
    }
    hex.close()
    c.drawPath(
      hex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r,
            cy - r,
            cx + r,
            cy + r,
            intArrayOf(
              Color.parseColor("#1E293B"),
              Color.parseColor("#0B1528"),
              Color.parseColor("#030712"),
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )
    c.drawPath(
      hex,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sizePx * 0.042f).coerceAtLeast(2.2f)
        strokeJoin = Paint.Join.ROUND
        color = accentColor
      },
    )
    // Inner dark recessed optics bay
    c.drawCircle(
      cx,
      cy,
      r * 0.72f,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(175, 4, 9, 20)
      },
    )
    c.drawCircle(
      cx,
      cy,
      r * 0.72f,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
        color = Color.argb(90, ar, ag, ab)
      },
    )
  }

  private fun bakePrimaryWeaponIconBitmap(primaryId: String, sizePx: Int = 68): Bitmap {
    val norm = primaryId.trim().uppercase()
    val accentHex =
      when (norm) {
        "LIGHT_PULSE" -> "#38BDF8"
        "NANITES", "NANITE_SWARM", "ION_NEEDLER", "NEEDLER" -> "#00F5D4"
        "TWIN_SCATTER" -> "#FB7185"
        "ANGLED_PULSE" -> "#60A5FA"
        "QUAD_PULSE" -> "#34D399"
        "HEAVY_PLASMA" -> "#F59E0B"
        "TRI_PRISM" -> "#C084FC"
        "SNIPER_RAIL" -> "#FACC15"
        "PARALLEL_AUTOCANNON" -> "#22D3EE"
        else -> "#38BDF8"
      }
    val accent = Color.parseColor(accentHex)
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    drawHardwareHexWeaponCapsule(c, sizePx, accent)

    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val u = sizePx * 0.30f

    val glowStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = (sizePx * 0.082f).coerceAtLeast(4.2f)
        color = Color.argb(120, Color.red(accent), Color.green(accent), Color.blue(accent))
      }
    val mainStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = (sizePx * 0.044f).coerceAtLeast(2.4f)
        color = accent
      }
    val coreStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = (sizePx * 0.020f).coerceAtLeast(1.2f)
        color = Color.WHITE
      }
    val fillAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = accent }
    val fillWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.WHITE }

    fun drawBolt(x0: Float, y0: Float, x1: Float, y1: Float) {
      c.drawLine(x0, y0, x1, y1, glowStroke)
      c.drawLine(x0, y0, x1, y1, mainStroke)
      c.drawLine(x0, y0, x1, y1, coreStroke)
    }

    when (norm) {
      "LIGHT_PULSE" -> {
        drawBolt(cx, cy + u * 0.78f, cx, cy - u * 0.74f)
        val chev =
          Path().apply {
            moveTo(cx - u * 0.44f, cy + u * 0.56f)
            lineTo(cx, cy + u * 0.16f)
            lineTo(cx + u * 0.44f, cy + u * 0.56f)
          }
        c.drawPath(chev, mainStroke)
        c.drawCircle(cx, cy - u * 0.74f, u * 0.14f, fillWhite)
      }
      "NANITES", "NANITE_SWARM", "ION_NEEDLER", "NEEDLER" -> {
        for (sign in floatArrayOf(-1f, 1f)) {
          val bx = cx + sign * u * 0.34f
          drawBolt(bx, cy + u * 0.76f, bx, cy + u * 0.22f)
          drawBolt(bx, cy - u * 0.08f, bx, cy - u * 0.76f)
          c.drawCircle(bx, cy - u * 0.76f, u * 0.10f, fillWhite)
        }
      }
      "TWIN_SCATTER" -> {
        drawBolt(cx - u * 0.14f, cy + u * 0.68f, cx - u * 0.74f, cy - u * 0.58f)
        drawBolt(cx + u * 0.14f, cy + u * 0.68f, cx + u * 0.74f, cy - u * 0.58f)
        c.drawCircle(cx - u * 0.36f, cy - u * 0.56f, u * 0.13f, fillAccent)
        c.drawCircle(cx + u * 0.36f, cy - u * 0.56f, u * 0.13f, fillAccent)
        c.drawCircle(cx, cy - u * 0.72f, u * 0.11f, fillWhite)
      }
      "ANGLED_PULSE" -> {
        val bankL =
          Path().apply {
            moveTo(cx - u * 0.26f, cy + u * 0.74f)
            lineTo(cx - u * 0.76f, cy - u * 0.04f)
            lineTo(cx - u * 0.22f, cy - u * 0.72f)
          }
        val bankR =
          Path().apply {
            moveTo(cx + u * 0.26f, cy + u * 0.74f)
            lineTo(cx + u * 0.76f, cy - u * 0.04f)
            lineTo(cx + u * 0.22f, cy - u * 0.72f)
          }
        c.drawPath(bankL, glowStroke)
        c.drawPath(bankR, glowStroke)
        c.drawPath(bankL, mainStroke)
        c.drawPath(bankR, mainStroke)
        c.drawPath(bankL, coreStroke)
        c.drawPath(bankR, coreStroke)
        c.drawCircle(cx - u * 0.76f, cy - u * 0.04f, u * 0.12f, fillWhite)
        c.drawCircle(cx + u * 0.76f, cy - u * 0.04f, u * 0.12f, fillWhite)
      }
      "QUAD_PULSE" -> {
        val starts = floatArrayOf(-0.68f, -0.24f, 0.24f, 0.68f)
        val ends = floatArrayOf(-0.22f, -0.08f, 0.08f, 0.22f)
        for (i in 0 until 4) {
          drawBolt(cx + u * starts[i], cy + u * 0.68f, cx + u * ends[i], cy - u * 0.58f)
        }
        val diamond =
          Path().apply {
            moveTo(cx, cy - u * 0.84f)
            lineTo(cx + u * 0.24f, cy - u * 0.56f)
            lineTo(cx, cy - u * 0.30f)
            lineTo(cx - u * 0.24f, cy - u * 0.56f)
            close()
          }
        c.drawPath(diamond, fillWhite)
      }
      "HEAVY_PLASMA" -> {
        for (sign in floatArrayOf(-1f, 1f)) {
          val bx = cx + sign * u * 0.38f
          val slug = RectF(bx - u * 0.22f, cy - u * 0.66f, bx + u * 0.22f, cy + u * 0.64f)
          c.drawRoundRect(slug, u * 0.22f, u * 0.22f, fillAccent)
          val inner = RectF(bx - u * 0.10f, cy - u * 0.48f, bx + u * 0.10f, cy + u * 0.34f)
          c.drawRoundRect(inner, u * 0.10f, u * 0.10f, fillWhite)
        }
      }
      "TRI_PRISM" -> {
        drawBolt(cx, cy + u * 0.20f, cx, cy - u * 0.76f)
        drawBolt(cx, cy + u * 0.20f, cx - u * 0.68f, cy - u * 0.54f)
        drawBolt(cx, cy + u * 0.20f, cx + u * 0.68f, cy - u * 0.54f)
        val prism =
          Path().apply {
            moveTo(cx, cy - u * 0.08f)
            lineTo(cx + u * 0.36f, cy + u * 0.64f)
            lineTo(cx - u * 0.36f, cy + u * 0.64f)
            close()
          }
        c.drawPath(prism, fillAccent)
        c.drawPath(prism, coreStroke)
      }
      "SNIPER_RAIL" -> {
        val rail =
          Path().apply {
            moveTo(cx - u * 0.42f, cy + u * 0.78f)
            lineTo(cx + u * 0.46f, cy - u * 0.20f)
            lineTo(cx - u * 0.32f, cy - u * 0.76f)
          }
        c.drawPath(rail, glowStroke)
        c.drawPath(rail, mainStroke)
        c.drawPath(rail, coreStroke)
        // Wall-bounce starburst spark
        val sx = cx + u * 0.46f
        val sy = cy - u * 0.20f
        for (i in 0 until 6) {
          val a = (i * PI / 3.0).toFloat()
          c.drawLine(sx, sy, sx + cos(a) * u * 0.30f, sy + sin(a) * u * 0.30f, coreStroke)
        }
        c.drawCircle(sx, sy, u * 0.14f, fillWhite)
      }
      else -> {
        // PARALLEL_AUTOCANNON: parallel twin autocannon barrels + muzzle flashes
        for (sign in floatArrayOf(-1f, 1f)) {
          val bx = cx + sign * u * 0.34f
          c.drawLine(bx, cy + u * 0.76f, bx, cy - u * 0.42f, glowStroke)
          c.drawLine(bx, cy + u * 0.76f, bx, cy - u * 0.42f, mainStroke)
          c.drawCircle(bx, cy - u * 0.64f, u * 0.16f, fillAccent)
          c.drawCircle(bx, cy - u * 0.64f, u * 0.08f, fillWhite)
        }
        c.drawLine(cx - u * 0.46f, cy + u * 0.36f, cx + u * 0.46f, cy + u * 0.36f, mainStroke)
      }
    }
    return bmp
  }

  private fun bakeSecondaryAbilityIconBitmap(secondaryId: String, sizePx: Int = 68): Bitmap {
    val norm = normalizeSecondaryIconCode(secondaryId)
    val accentHex =
      when (norm) {
        "NONE" -> "#64748B"
        "PHASE_DASH" -> "#00F5D4"
        "MINE" -> "#F97316"
        "BOUNCE" -> "#38BDF8"
        "PROX" -> "#F43F5E"
        "CLUSTER" -> "#A855F7"
        "CLOAK_EMP" -> "#818CF8"
        "SIEGE" -> "#FACC15"
        "INTERDICTOR_DOME" -> "#2DD4BF"
        else -> "#38BDF8"
      }
    val accent = Color.parseColor(accentHex)
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    drawHardwareHexWeaponCapsule(c, sizePx, accent)

    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val u = sizePx * 0.30f

    val glowStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = (sizePx * 0.075f).coerceAtLeast(3.8f)
        color = Color.argb(110, Color.red(accent), Color.green(accent), Color.blue(accent))
      }
    val mainStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = (sizePx * 0.042f).coerceAtLeast(2.2f)
        color = accent
      }
    val coreStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = (sizePx * 0.020f).coerceAtLeast(1.1f)
        color = Color.WHITE
      }
    val fillAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = accent }
    val fillWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.WHITE }

    when (norm) {
      "NONE" -> {
        val hull =
          Path().apply {
            moveTo(cx, cy - u * 0.72f)
            lineTo(cx + u * 0.58f, cy + u * 0.58f)
            lineTo(cx, cy + u * 0.24f)
            lineTo(cx - u * 0.58f, cy + u * 0.58f)
            close()
          }
        c.drawPath(hull, mainStroke)
        c.drawCircle(cx, cy + u * 0.02f, u * 0.14f, fillAccent)
      }
      "PHASE_DASH" -> {
        for (i in 0 until 3) {
          val yOff = (i - 1) * u * 0.42f
          val chev =
            Path().apply {
              moveTo(cx - u * 0.56f, cy + yOff + u * 0.22f)
              lineTo(cx, cy + yOff - u * 0.26f)
              lineTo(cx + u * 0.56f, cy + yOff + u * 0.22f)
            }
          c.drawPath(chev, glowStroke)
          c.drawPath(chev, mainStroke)
          if (i == 0) c.drawPath(chev, coreStroke)
        }
      }
      "MINE" -> {
        for (i in 0 until 8) {
          val a = (i * PI / 4.0).toFloat()
          c.drawLine(
            cx + cos(a) * u * 0.34f,
            cy + sin(a) * u * 0.34f,
            cx + cos(a) * u * 0.78f,
            cy + sin(a) * u * 0.78f,
            mainStroke,
          )
        }
        c.drawCircle(cx, cy, u * 0.42f, fillAccent)
        c.drawCircle(cx, cy, u * 0.18f, fillWhite)
      }
      "BOUNCE" -> {
        val zig =
          Path().apply {
            moveTo(cx - u * 0.64f, cy + u * 0.68f)
            lineTo(cx + u * 0.56f, cy + u * 0.24f)
            lineTo(cx - u * 0.56f, cy - u * 0.22f)
            lineTo(cx + u * 0.46f, cy - u * 0.68f)
          }
        c.drawPath(zig, glowStroke)
        c.drawPath(zig, mainStroke)
        c.drawPath(zig, coreStroke)
        c.drawCircle(cx + u * 0.46f, cy - u * 0.68f, u * 0.16f, fillWhite)
      }
      "PROX" -> {
        c.drawCircle(cx, cy, u * 0.68f, mainStroke)
        for (i in 0 until 8) {
          val a = (i * PI / 4.0).toFloat()
          c.drawLine(
            cx + cos(a) * u * 0.26f,
            cy + sin(a) * u * 0.26f,
            cx + cos(a) * u * 0.56f,
            cy + sin(a) * u * 0.56f,
            coreStroke,
          )
        }
        c.drawCircle(cx, cy, u * 0.22f, fillAccent)
        c.drawCircle(cx, cy, u * 0.10f, fillWhite)
      }
      "CLUSTER" -> {
        c.drawCircle(cx, cy, u * 0.24f, fillWhite)
        for (i in 0 until 8) {
          val a = (i * PI / 4.0).toFloat()
          val sx = cx + cos(a) * u * 0.64f
          val sy = cy + sin(a) * u * 0.64f
          c.drawLine(cx + cos(a) * u * 0.26f, cy + sin(a) * u * 0.26f, sx, sy, mainStroke)
          c.drawCircle(sx, sy, u * 0.12f, fillAccent)
        }
      }
      "CLOAK_EMP" -> {
        c.drawCircle(cx, cy, u * 0.72f, mainStroke)
        val crescent =
          Path().apply {
            addArc(RectF(cx - u * 0.48f, cy - u * 0.48f, cx + u * 0.48f, cy + u * 0.48f), 40f, 220f)
          }
        c.drawPath(crescent, glowStroke)
        c.drawPath(crescent, coreStroke)
        c.drawCircle(cx + u * 0.18f, cy, u * 0.15f, fillAccent)
      }
      "SIEGE" -> {
        val warhead =
          Path().apply {
            moveTo(cx, cy - u * 0.78f)
            lineTo(cx + u * 0.44f, cy - u * 0.18f)
            lineTo(cx + u * 0.34f, cy + u * 0.68f)
            lineTo(cx - u * 0.34f, cy + u * 0.68f)
            lineTo(cx - u * 0.44f, cy - u * 0.18f)
            close()
          }
        c.drawPath(warhead, fillAccent)
        c.drawPath(warhead, coreStroke)
        c.drawCircle(cx, cy - u * 0.08f, u * 0.18f, fillWhite)
      }
      else -> {
        // INTERDICTOR_DOME: stasis sphere with equatorial & meridian rings
        c.drawCircle(cx, cy, u * 0.72f, glowStroke)
        c.drawCircle(cx, cy, u * 0.72f, mainStroke)
        c.drawOval(RectF(cx - u * 0.72f, cy - u * 0.28f, cx + u * 0.72f, cy + u * 0.28f), coreStroke)
        c.drawOval(RectF(cx - u * 0.28f, cy - u * 0.72f, cx + u * 0.28f, cy + u * 0.72f), mainStroke)
        c.drawCircle(cx, cy, u * 0.15f, fillWhite)
      }
    }
    return bmp
  }

  /**
   * Renders the 8-slice pizza-colored spiked Chakram disc onto any Android Canvas (used for both
   * Supply Crate / HUD icon baking and live 60fps spinning projectile rendering in RiftArenaView).
   */
  fun drawChakramDiscOnCanvas(
    c: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    spinAngleRad: Float = 0f,
  ) {
    val discR = radius * 0.80f
    val crustInnerR = discR * 0.80f
    val spikeOuterR = radius * 1.12f

    // 1. 8 metallic saw-tooth spikes around the spinning rim
    val spikeFill =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#E2E8F0")
      }
    val spikeEdge =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (radius * 0.06f).coerceAtLeast(1.1f)
        strokeJoin = Paint.Join.ROUND
        color = Color.parseColor("#64748B")
      }
    val spikePath = Path()
    for (i in 0 until 8) {
      val baseAng = spinAngleRad + i * (PI.toFloat() * 0.25f) + (PI.toFloat() / 8f)
      val leadAng = baseAng + 0.16f
      val trailAng = baseAng - 0.18f
      val tipAng = baseAng + 0.08f
      spikePath.reset()
      spikePath.moveTo(cx + cos(trailAng) * (discR * 0.90f), cy + sin(trailAng) * (discR * 0.90f))
      spikePath.lineTo(cx + cos(tipAng) * spikeOuterR, cy + sin(tipAng) * spikeOuterR)
      spikePath.lineTo(cx + cos(leadAng) * (discR * 0.90f), cy + sin(leadAng) * (discR * 0.90f))
      spikePath.close()
      c.drawPath(spikePath, spikeFill)
      c.drawPath(spikePath, spikeEdge)
    }

    // 2. Toasted golden-crust outer ring
    val crustPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#D97706")
      }
    val crustRimStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (radius * 0.08f).coerceAtLeast(1.3f)
        color = Color.parseColor("#F59E0B")
      }
    c.drawCircle(cx, cy, discR, crustPaint)
    c.drawCircle(cx, cy, discR, crustRimStroke)

    // 3. 8 pizza-cut wedge slices (alternating melted solar-cheese & tomato-crimson)
    val wedgeRect = RectF(cx - crustInnerR, cy - crustInnerR, cx + crustInnerR, cy + crustInnerR)
    val wedgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val pepPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#B91C1C")
      }
    val cheeseDotPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#FEF08A")
      }
    val baseDeg = (spinAngleRad * 180f / PI.toFloat())
    for (slice in 0 until 8) {
      val startDeg = baseDeg + slice * 45f
      val isCheeseSlice = (slice % 2 == 0)
      wedgePaint.color =
        if (isCheeseSlice) Color.parseColor("#FACC15") else Color.parseColor("#EF4444")
      c.drawArc(wedgeRect, startDeg, 45f, true, wedgePaint)

      val midRad = ((startDeg + 22.5f) * PI / 180.0).toFloat()
      val dotR = crustInnerR * 0.56f
      val dx = cx + cos(midRad) * dotR
      val dy = cy + sin(midRad) * dotR
      c.drawCircle(
        dx,
        dy,
        (radius * 0.095f).coerceAtLeast(1.3f),
        if (isCheeseSlice) pepPaint else cheeseDotPaint,
      )
    }

    // 4. Crisp 8-piece radial slice cut lines + glowing plasma hub
    val cutPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (radius * 0.065f).coerceAtLeast(1.15f)
        color = Color.parseColor("#0F172A")
      }
    for (slice in 0 until 8) {
      val a = spinAngleRad + slice * (PI.toFloat() * 0.25f)
      c.drawLine(cx, cy, cx + cos(a) * discR, cy + sin(a) * discR, cutPaint)
    }

    val hubGlow =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#FEF08A")
      }
    c.drawCircle(cx, cy, radius * 0.20f, cutPaint)
    c.drawCircle(cx, cy, radius * 0.17f, hubGlow)
  }

  fun bakeCustomBuffIconBitmap(entry: SpecialBuffRegistryEntry, sizePx: Int = 68): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val r = sizePx * 0.36f
    val accent = entry.strokeColorInt
    val softCorner = CornerPathEffect(sizePx * 0.11f)

    val glowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            sizePx * 0.46f,
            intArrayOf(
              Color.argb(145, Color.red(accent), Color.green(accent), Color.blue(accent)),
              Color.argb(54, Color.red(accent), Color.green(accent), Color.blue(accent)),
              Color.argb(0, Color.red(accent), Color.green(accent), Color.blue(accent)),
            ),
            floatArrayOf(0f, 0.60f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(cx, cy, sizePx * 0.46f, glowPaint)

    val hexPath = Path()
    for (i in 0 until 6) {
      val a = (Math.PI / 3.0 * i - Math.PI / 6.0).toFloat()
      val hx = cx + kotlin.math.cos(a) * r
      val hy = cy + kotlin.math.sin(a) * r
      if (i == 0) hexPath.moveTo(hx, hy) else hexPath.lineTo(hx, hy)
    }
    hexPath.close()

    val platePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        pathEffect = softCorner
        color = Color.argb(235, 10, 18, 32)
      }
    c.drawPath(hexPath, platePaint)

    val borderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        pathEffect = softCorner
        strokeWidth = sizePx * 0.040f
        color = accent
      }
    c.drawPath(hexPath, borderPaint)

    val glyphPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = sizePx * 0.048f
        strokeCap = Paint.Cap.ROUND
        color = Color.WHITE
      }
    val corePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = accent
      }

    when (entry.specialEffect) {
      CustomBuffEffect.PULL -> {
        c.drawCircle(cx, cy, r * 0.24f, corePaint)
        for (i in 0 until 4) {
          val a = (Math.PI / 2.0 * i + Math.PI / 4.0).toFloat()
          c.drawLine(
            cx + kotlin.math.cos(a) * r * 0.62f,
            cy + kotlin.math.sin(a) * r * 0.62f,
            cx + kotlin.math.cos(a + 0.45f) * r * 0.26f,
            cy + kotlin.math.sin(a + 0.45f) * r * 0.26f,
            glyphPaint,
          )
        }
      }
      CustomBuffEffect.PUSH -> {
        c.drawCircle(cx, cy, r * 0.52f, borderPaint)
        c.drawCircle(cx, cy, r * 0.26f, glyphPaint)
      }
      CustomBuffEffect.EMP -> {
        val bolt = Path().apply {
          moveTo(cx + r * 0.12f, cy - r * 0.55f)
          lineTo(cx - r * 0.22f, cy - r * 0.04f)
          lineTo(cx + r * 0.08f, cy + r * 0.02f)
          lineTo(cx - r * 0.14f, cy + r * 0.55f)
        }
        c.drawPath(bolt, glyphPaint)
      }
      CustomBuffEffect.BARRIER -> {
        c.drawLine(cx - r * 0.52f, cy, cx + r * 0.52f, cy, glyphPaint)
        c.drawLine(cx - r * 0.42f, cy - r * 0.24f, cx + r * 0.42f, cy - r * 0.24f, borderPaint)
        c.drawLine(cx - r * 0.42f, cy + r * 0.24f, cx + r * 0.42f, cy + r * 0.24f, borderPaint)
      }
      else -> {
        c.drawCircle(cx, cy, r * 0.34f, corePaint)
        c.drawCircle(cx, cy, r * 0.48f, glyphPaint)
      }
    }
    return bmp
  }

  /**
   * Pre-bakes high-definition item-specific graphical buff icons with glowing halos (0..10):
   * Bucket A (Special Buff Slot Pickups — 0 Flux Cost):
   * 0 = Burst (Orange 8-Point Shrapnel Starburst)
   * 1 = Shotgun (Coral-Rose 60° Cone 3-Wave Pellet Blast)
   * 2 = Lock-On Bouncing Missile (Crimson Homing Missile & Target Reticle)
   * 3 = Decoy (Teal Twin Hologram Clone Ships)
   * 4 = Brick (Cyan Solid Energy Barrier Wall)
   * 5 = Rocket (Magenta-Red Hyper-Thruster Boost Plume)
   * Bucket B (Instant Ship & Weapon Enhancers):
   * 6 = Full Flux Charge (3D Swirling Plasma Toroid)
   * 7 = Repel Charge (Electric Cyan Concentric Shockwave Rings)
   * 8 = Shot-Limited Multi-Shot +25 Shots (Gold Triple-Spread Trident Beams)
   * 9 = Bouncing Bullets +30 Shots (Electric Violet Ricochet Bank-Shot)
   * 10 = Overcharge Surge +8% x3 (Solar Amber Triple Upward Overdrive Chevrons)
   */
  fun bakeBuffIconBitmap(buffType: Int, sizePx: Int = 68): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val r = sizePx * 0.36f

    val accentColor =
      when (buffType) {
        0 -> Color.parseColor("#F97316") // Burst
        1 -> Color.parseColor("#FB7185") // Shotgun
        2 -> Color.parseColor("#EF4444") // Missile
        3 -> Color.parseColor("#2DD4BF") // Decoy
        4 -> Color.parseColor("#38BDF8") // Brick
        5 -> Color.parseColor("#F43F5E") // Rocket
        6 -> Color.parseColor("#10B981") // Full Flux Charge
        7 -> Color.parseColor("#00F5D4") // Repel Charge
        8 -> Color.parseColor("#FACC15") // Shot-Limited Multi-Shot (+25)
        9 -> Color.parseColor("#A855F7") // Bouncing Bullets (Permanent Life Upgrade)
        11 -> Color.parseColor("#00F5D4") // 5-Drone SWARM
        12 -> Color.parseColor("#34D399") // Toggleable Tractor Beam
        13 -> Color.parseColor("#FACC15") // Proximity-Lock Infinite Missile
        14 -> Color.parseColor("#A855F7") // Continuous Lance Beam
        15 -> Color.parseColor("#F59E0B") // Chakram (8-Slice Pizza-Colored Spiked Saw-Disc)
        16 -> Color.parseColor("#FB7185") // Plasma Shield (Toggleable Crimson-Orange Plasma Corona)
        17 -> Color.parseColor("#34D399") // Flux Conduit (Allied Emerald-Cyan Flux Recharge Field)
        18 -> Color.parseColor("#38BDF8") // Magnet Field (Sky-Blue Horseshoe Pickup Magnet)
        19 -> Color.parseColor("#FACC15") // Aegis Plating (Solar-Gold Layered Hex Armor Shield)
        -10 -> Color.parseColor("#38BDF8") // Speed Overcharge (+8% x3)
        -11 -> Color.parseColor("#F59E0B") // Thrust Overcharge (+8% x3)
        -12 -> Color.parseColor("#10B981") // Reactor Overcharge (+8% x3)
        -13 -> Color.parseColor("#EC4899") // Turn Radius Overcharge (+12% x3)
        -14 -> Color.parseColor("#00F5D4") // Max Flux Overcharge (+10% x3)
        else -> Color.parseColor("#38BDF8") // Overcharge Surge (+8% x3)
      }

    // 1. Calm radial powerup halo glow
    val glowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            sizePx * 0.46f,
            intArrayOf(
              Color.argb(148, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
              Color.argb(56, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
              Color.argb(0, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
            ),
            floatArrayOf(0f, 0.60f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(cx, cy, sizePx * 0.46f, glowPaint)

    // 2. Smooth rounded-bevel metallic capsule plate (zero sharp hazard corners)
    val badgeCornerEffect = CornerPathEffect(sizePx * 0.115f)
    val hexPath = Path()
    for (i in 0 until 6) {
      val a = (Math.PI / 3.0 * i - Math.PI / 6.0).toFloat()
      val hx = cx + kotlin.math.cos(a) * r
      val hy = cy + kotlin.math.sin(a) * r
      if (i == 0) hexPath.moveTo(hx, hy) else hexPath.lineTo(hx, hy)
    }
    hexPath.close()

    val platePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        pathEffect = badgeCornerEffect
        color = Color.argb(232, 8, 15, 28)
      }
    val rimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        pathEffect = badgeCornerEffect
        strokeWidth = 2.4f
        color = accentColor
      }
    val innerRimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.15f
        color = Color.argb(175, 255, 255, 255)
      }
    c.drawPath(hexPath, platePaint)
    c.drawPath(hexPath, rimPaint)

    val glyphFillPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
      }
    val glyphStrokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = accentColor
      }
    val glyphCoreStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.55f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.WHITE
      }

    // 3. Item-specific high-contrast vector icon inside smooth beveled housing
    when (buffType) {
      0 -> {
        // NOVA RING: Smooth concentric 360-degree expanding Nova wave rings + 6 orbital plasma pearls (zero spiky hazard rays)
        c.drawCircle(cx, cy, r * 0.56f, glyphStrokePaint)
        c.drawCircle(cx, cy, r * 0.36f, glyphCoreStroke)
        c.drawCircle(cx, cy, r * 0.17f, glyphFillPaint)
        for (i in 0 until 6) {
          val a = (Math.PI / 3.0 * i).toFloat()
          val px = cx + kotlin.math.cos(a) * r * 0.56f
          val py = cy + kotlin.math.sin(a) * r * 0.56f
          c.drawCircle(px, py, 2.0f, glyphFillPaint)
        }
      }
      1 -> {
        // SHOTGUN: 60-degree cone blast with 3 concentric pellet wave arcs
        c.drawLine(cx, cy + r * 0.45f, cx - r * 0.46f, cy - r * 0.38f, glyphStrokePaint)
        c.drawLine(cx, cy + r * 0.45f, cx + r * 0.46f, cy - r * 0.38f, glyphStrokePaint)
        for (wave in 1..3) {
          val waveY = cy + r * 0.32f - wave * (r * 0.22f)
          val spreadX = wave * (r * 0.13f)
          c.drawCircle(cx - spreadX, waveY, 2.2f, glyphFillPaint)
          c.drawCircle(cx, waveY - 1.5f, 2.2f, glyphFillPaint)
          c.drawCircle(cx + spreadX, waveY, 2.2f, glyphFillPaint)
        }
      }
      2 -> {
        // LOCK-ON BOUNCING MISSILE: Homing warhead inside target lock reticle
        c.drawCircle(cx, cy, r * 0.48f, innerRimPaint)
        c.drawLine(cx - r * 0.58f, cy, cx - r * 0.32f, cy, glyphStrokePaint)
        c.drawLine(cx + r * 0.32f, cy, cx + r * 0.58f, cy, glyphStrokePaint)
        c.drawLine(cx, cy - r * 0.58f, cx, cy - r * 0.32f, glyphStrokePaint)
        c.drawLine(cx, cy + r * 0.32f, cx, cy + r * 0.58f, glyphStrokePaint)
        val missilePath =
          Path().apply {
            moveTo(cx, cy - r * 0.34f)
            lineTo(cx + r * 0.20f, cy + r * 0.26f)
            lineTo(cx, cy + r * 0.14f)
            lineTo(cx - r * 0.20f, cy + r * 0.26f)
            close()
          }
        c.drawPath(missilePath, glyphFillPaint)
      }
      3 -> {
        // DECOY: Twin mirrored hologram ship chevrons
        for (offsetX in listOf(-r * 0.24f, r * 0.24f)) {
          val holo =
            Path().apply {
              moveTo(cx + offsetX, cy - r * 0.42f)
              lineTo(cx + offsetX + r * 0.20f, cy + r * 0.34f)
              lineTo(cx + offsetX, cy + r * 0.18f)
              lineTo(cx + offsetX - r * 0.20f, cy + r * 0.34f)
              close()
            }
          c.drawPath(holo, glyphStrokePaint)
          c.drawPath(holo, glyphCoreStroke)
        }
      }
      4 -> {
        // BRICK: Solid interlocked energy barrier wall
        c.drawRect(cx - r * 0.52f, cy - r * 0.22f, cx + r * 0.52f, cy + r * 0.22f, glyphStrokePaint)
        c.drawRect(cx - r * 0.46f, cy - r * 0.16f, cx + r * 0.46f, cy + r * 0.16f, glyphFillPaint)
        c.drawLine(cx, cy - r * 0.22f, cx, cy + r * 0.22f, rimPaint)
      }
      5 -> {
        // ROCKET: Hyper-thruster boost fuselage with twin exhaust flames
        val rocket =
          Path().apply {
            moveTo(cx, cy - r * 0.52f)
            lineTo(cx + r * 0.26f, cy + r * 0.12f)
            lineTo(cx - r * 0.26f, cy + r * 0.12f)
            close()
          }
        c.drawPath(rocket, glyphStrokePaint)
        c.drawPath(rocket, glyphFillPaint)
        c.drawLine(cx - r * 0.14f, cy + r * 0.18f, cx - r * 0.22f, cy + r * 0.52f, glyphStrokePaint)
        c.drawLine(cx, cy + r * 0.18f, cx, cy + r * 0.56f, glyphCoreStroke)
        c.drawLine(cx + r * 0.14f, cy + r * 0.18f, cx + r * 0.22f, cy + r * 0.52f, glyphStrokePaint)
      }
      6 -> {
        // FULL FLUX CHARGE: 3D Swirling Plasma Toroid
        c.drawCircle(cx, cy, r * 0.68f, innerRimPaint)
        drawFluxPrismIcon(c, cx, cy, r * 0.62f, alpha = 255)
      }
      7 -> {
        // REPEL CHARGE: Dual concentric repulsion wave rings + outward arrows
        c.drawCircle(cx, cy, r * 0.50f, glyphStrokePaint)
        c.drawCircle(cx, cy, r * 0.26f, glyphCoreStroke)
        c.drawLine(cx - r * 0.56f, cy, cx + r * 0.56f, cy, innerRimPaint)
        c.drawLine(cx, cy - r * 0.56f, cx, cy + r * 0.56f, innerRimPaint)
      }
      8 -> {
        // SHOT-LIMITED MULTI-SHOT (+25 SHOTS): Triple-spread diverging laser trident
        c.drawLine(cx, cy + r * 0.46f, cx, cy - r * 0.50f, glyphStrokePaint)
        c.drawLine(cx, cy + r * 0.46f, cx - r * 0.46f, cy - r * 0.36f, glyphStrokePaint)
        c.drawLine(cx, cy + r * 0.46f, cx + r * 0.46f, cy - r * 0.36f, glyphStrokePaint)
        c.drawLine(cx, cy + r * 0.46f, cx, cy - r * 0.50f, glyphCoreStroke)
        c.drawLine(cx, cy + r * 0.46f, cx - r * 0.46f, cy - r * 0.36f, glyphCoreStroke)
        c.drawLine(cx, cy + r * 0.46f, cx + r * 0.46f, cy - r * 0.36f, glyphCoreStroke)
      }
      9 -> {
        // BOUNCING BULLETS (+30 SHOTS): Ricochet V-bank trajectory with wall node
        val ricochet =
          Path().apply {
            moveTo(cx - r * 0.46f, cy + r * 0.36f)
            lineTo(cx - r * 0.05f, cy - r * 0.44f)
            lineTo(cx + r * 0.46f, cy + r * 0.24f)
          }
        c.drawPath(ricochet, glyphStrokePaint)
        c.drawPath(ricochet, glyphCoreStroke)
        c.drawCircle(cx - r * 0.05f, cy - r * 0.44f, 3.5f, glyphFillPaint)
      }
      11 -> {
        // SWARM (5-DRONE HUNTER FORMATION): 5 crisp V-wing micro-drones + weaving exhaust trails
        val droneOffsets =
          listOf(
            0f to -r * 0.44f,
            -r * 0.34f to -r * 0.14f,
            r * 0.34f to -r * 0.14f,
            -r * 0.22f to r * 0.28f,
            r * 0.22f to r * 0.28f,
          )
        val trailPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            strokeCap = Paint.Cap.ROUND
            color = Color.argb(170, 56, 189, 248)
          }
        for ((dx, dy) in droneOffsets) {
          val ux = cx + dx
          val uy = cy + dy
          c.drawLine(ux, uy + r * 0.08f, ux, uy + r * 0.24f, trailPaint)
          val dronePath =
            Path().apply {
              moveTo(ux, uy - r * 0.15f)
              lineTo(ux + r * 0.13f, uy + r * 0.11f)
              lineTo(ux, uy + r * 0.04f)
              lineTo(ux - r * 0.13f, uy + r * 0.11f)
              close()
            }
          c.drawPath(dronePath, glyphStrokePaint)
          c.drawPath(dronePath, glyphFillPaint)
        }
      }
      12 -> {
        // TRACTOR BEAM: Gravimetric laser-web funnel + inward pull chevrons & captured orb
        c.drawLine(cx, cy + r * 0.50f, cx - r * 0.44f, cy - r * 0.34f, glyphStrokePaint)
        c.drawLine(cx, cy + r * 0.50f, cx + r * 0.44f, cy - r * 0.34f, glyphStrokePaint)
        val webRect1 = RectF(cx - r * 0.42f, cy - r * 0.44f, cx + r * 0.42f, cy + r * 0.14f)
        val webRect2 = RectF(cx - r * 0.28f, cy - r * 0.18f, cx + r * 0.28f, cy + r * 0.32f)
        c.drawArc(webRect1, 205f, 130f, false, glyphCoreStroke)
        c.drawArc(webRect2, 205f, 130f, false, glyphCoreStroke)
        c.drawCircle(cx, cy - r * 0.32f, r * 0.16f, glyphFillPaint)
        val pullChev =
          Path().apply {
            moveTo(cx - r * 0.16f, cy + r * 0.08f)
            lineTo(cx, cy + r * 0.28f)
            lineTo(cx + r * 0.16f, cy + r * 0.08f)
          }
        c.drawPath(pullChev, glyphCoreStroke)
      }
      13 -> {
        // PROXIMITY-LOCK INFINITE MISSILE: Segmented proximity influence ring + sleek warhead
        val proxRect = RectF(cx - r * 0.56f, cy - r * 0.56f, cx + r * 0.56f, cy + r * 0.56f)
        for (seg in 0 until 4) {
          c.drawArc(proxRect, seg * 90f + 14f, 62f, false, glyphStrokePaint)
        }
        c.drawCircle(cx, cy, r * 0.36f, innerRimPaint)
        val warhead =
          Path().apply {
            moveTo(cx, cy - r * 0.32f)
            lineTo(cx + r * 0.19f, cy + r * 0.24f)
            lineTo(cx, cy + r * 0.12f)
            lineTo(cx - r * 0.19f, cy + r * 0.24f)
            close()
          }
        c.drawPath(warhead, glyphFillPaint)
      }
      14 -> {
        // CONTINUOUS LANCE BEAM: Focused non-penetrating plasma column + emitter & first-hit impact arc
        val emitterY = cy + r * 0.46f
        val hitY = cy - r * 0.38f
        val wideBeamPaint =
          Paint(glyphStrokePaint).apply {
            strokeWidth = 5.4f
            color = Color.argb(165, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
          }
        c.drawLine(cx, emitterY, cx, hitY, wideBeamPaint)
        c.drawLine(cx, emitterY, cx, hitY, glyphStrokePaint)
        c.drawLine(cx, emitterY, cx, hitY, glyphCoreStroke)
        val stopBarRect = RectF(cx - r * 0.42f, hitY - r * 0.16f, cx + r * 0.42f, hitY + r * 0.26f)
        c.drawArc(stopBarRect, 200f, 140f, false, glyphCoreStroke)
        c.drawCircle(cx, hitY, r * 0.15f, glyphFillPaint)
        c.drawCircle(cx, emitterY, r * 0.13f, glyphFillPaint)
      }
      15 -> {
        // CHAKRAM: 8-slice pizza-colored spiked saw-disc
        drawChakramDiscOnCanvas(c, cx, cy, r * 0.62f, spinAngleRad = 0.22f)
      }
      16 -> {
        // PLASMA SHIELD: Crimson-orange double corona ring + 8 radial flare arcs + bright diamond core
        val flarePaint =
          Paint(glyphStrokePaint).apply {
            color = Color.parseColor("#F97316")
            strokeWidth = 2.3f
          }
        c.drawCircle(cx, cy, r * 0.50f, glyphStrokePaint)
        c.drawCircle(cx, cy, r * 0.30f, flarePaint)
        c.drawCircle(cx, cy, r * 0.30f, innerRimPaint)
        for (i in 0 until 8) {
          val a = (Math.PI * 0.25 * i).toFloat()
          val x0 = cx + kotlin.math.cos(a) * r * 0.36f
          val y0 = cy + kotlin.math.sin(a) * r * 0.36f
          val x1 = cx + kotlin.math.cos(a) * r * 0.62f
          val y1 = cy + kotlin.math.sin(a) * r * 0.62f
          c.drawLine(x0, y0, x1, y1, if (i % 2 == 0) glyphStrokePaint else flarePaint)
        }
        val coreDiamond =
          Path().apply {
            moveTo(cx, cy - r * 0.20f)
            lineTo(cx + r * 0.16f, cy)
            lineTo(cx, cy + r * 0.20f)
            lineTo(cx - r * 0.16f, cy)
            close()
          }
        c.drawPath(coreDiamond, glyphFillPaint)
      }
      17 -> {
        // FLUX CONDUIT: Emerald-cyan concentric recharge ring + bold center '+' + 4 inward conduit ticks
        val conduitOuter =
          Paint(glyphStrokePaint).apply {
            color = Color.parseColor("#00F5D4")
            strokeWidth = 2.3f
          }
        c.drawCircle(cx, cy, r * 0.56f, conduitOuter)
        c.drawCircle(cx, cy, r * 0.34f, glyphStrokePaint)
        val tickPairs =
          listOf(
            Pair(cx - r * 0.64f to cy, cx - r * 0.42f to cy),
            Pair(cx + r * 0.64f to cy, cx + r * 0.42f to cy),
            Pair(cx to cy - r * 0.64f, cx to cy - r * 0.42f),
            Pair(cx to cy + r * 0.64f, cx to cy + r * 0.42f),
          )
        for ((start, end) in tickPairs) {
          c.drawLine(start.first, start.second, end.first, end.second, glyphCoreStroke)
        }
        val plusPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
            strokeCap = Paint.Cap.ROUND
            color = Color.WHITE
          }
        c.drawLine(cx - r * 0.20f, cy, cx + r * 0.20f, cy, plusPaint)
        c.drawLine(cx, cy - r * 0.20f, cx, cy + r * 0.20f, plusPaint)
      }
      18 -> {
        // MAGNET FIELD: Sky-blue horseshoe U-magnet + metallic silver pole tips + 2 inward pull arcs
        val magnetArcRect = RectF(cx - r * 0.34f, cy - r * 0.18f, cx + r * 0.34f, cy + r * 0.50f)
        val bodyPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5.0f
            strokeCap = Paint.Cap.BUTT
            color = Color.parseColor("#38BDF8")
          }
        val polePaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5.0f
            strokeCap = Paint.Cap.BUTT
            color = Color.parseColor("#E0F2FE")
          }
        c.drawArc(magnetArcRect, 0f, 180f, false, bodyPaint)
        c.drawLine(cx - r * 0.34f, cy + r * 0.16f, cx - r * 0.34f, cy - r * 0.14f, bodyPaint)
        c.drawLine(cx + r * 0.34f, cy + r * 0.16f, cx + r * 0.34f, cy - r * 0.14f, bodyPaint)
        c.drawLine(cx - r * 0.34f, cy - r * 0.14f, cx - r * 0.34f, cy - r * 0.32f, polePaint)
        c.drawLine(cx + r * 0.34f, cy - r * 0.14f, cx + r * 0.34f, cy - r * 0.32f, polePaint)
        val pullRect1 = RectF(cx - r * 0.38f, cy - r * 0.58f, cx + r * 0.38f, cy - r * 0.22f)
        val pullRect2 = RectF(cx - r * 0.22f, cy - r * 0.48f, cx + r * 0.22f, cy - r * 0.24f)
        c.drawArc(pullRect1, 200f, 140f, false, glyphCoreStroke)
        c.drawArc(pullRect2, 205f, 130f, false, glyphCoreStroke)
      }
      19 -> {
        // AEGIS PLATING: Solar-gold & cyan layered hex armor shield + 3 stacked chevron armor bands
        val shieldPath =
          Path().apply {
            moveTo(cx, cy - r * 0.54f)
            lineTo(cx + r * 0.46f, cy - r * 0.26f)
            lineTo(cx + r * 0.40f, cy + r * 0.22f)
            lineTo(cx, cy + r * 0.56f)
            lineTo(cx - r * 0.40f, cy + r * 0.22f)
            lineTo(cx - r * 0.46f, cy - r * 0.26f)
            close()
          }
        val shieldFill =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(85, 250, 204, 21)
          }
        val cyanBandPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.0f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = Color.parseColor("#38BDF8")
          }
        c.drawPath(shieldPath, shieldFill)
        c.drawPath(shieldPath, glyphStrokePaint)
        for ((idx, yOff) in listOf(-r * 0.18f, 0.02f * r, r * 0.22f).withIndex()) {
          val halfW = r * (0.28f - idx * 0.04f)
          val chev =
            Path().apply {
              moveTo(cx - halfW, cy + yOff - r * 0.08f)
              lineTo(cx, cy + yOff + r * 0.10f)
              lineTo(cx + halfW, cy + yOff - r * 0.08f)
            }
          c.drawPath(chev, if (idx == 1) glyphCoreStroke else cyanBandPaint)
        }
      }
      -11 -> {
        // THRUST OVERCHARGE (+8% x3): Twin vector thruster nozzles with high-impulse flare
        val nozzle =
          Path().apply {
            moveTo(cx, cy - r * 0.48f)
            lineTo(cx + r * 0.34f, cy + r * 0.14f)
            lineTo(cx + r * 0.12f, cy + r * 0.14f)
            lineTo(cx + r * 0.18f, cy + r * 0.48f)
            lineTo(cx, cy + r * 0.28f)
            lineTo(cx - r * 0.18f, cy + r * 0.48f)
            lineTo(cx - r * 0.12f, cy + r * 0.14f)
            lineTo(cx - r * 0.34f, cy + r * 0.14f)
            close()
          }
        c.drawPath(nozzle, glyphStrokePaint)
        c.drawPath(nozzle, glyphCoreStroke)
      }
      -12 -> {
        // REACTOR OVERCHARGE (+8% x3): Sleek circular dual-arc turbine ring + central 3D Plasma Toroid
        val turbineR = r * 0.58f
        val turbineRect = RectF(cx - turbineR, cy - turbineR, cx + turbineR, cy + turbineR)
        c.drawArc(turbineRect, -155f, 130f, false, glyphStrokePaint)
        c.drawArc(turbineRect, 25f, 130f, false, glyphStrokePaint)
        c.drawArc(turbineRect, -145f, 110f, false, glyphCoreStroke)
        c.drawArc(turbineRect, 35f, 110f, false, glyphCoreStroke)
        drawFluxPrismIcon(c, cx, cy, r * 0.44f, alpha = 255)
      }
      -13 -> {
        // TURN RADIUS OVERCHARGE (+12% x3): Twin rotational thruster arrows (#EC4899 / #38BDF8) around a ship chevron
        val arcRect = RectF(cx - r * 0.56f, cy - r * 0.56f, cx + r * 0.56f, cy + r * 0.56f)
        val pinkArcPaint =
          Paint(glyphStrokePaint).apply {
            color = Color.parseColor("#EC4899")
          }
        val cyanArcPaint =
          Paint(glyphStrokePaint).apply {
            color = Color.parseColor("#38BDF8")
          }
        c.drawArc(arcRect, -150f, 120f, false, pinkArcPaint)
        c.drawArc(arcRect, 30f, 120f, false, cyanArcPaint)

        val chev =
          Path().apply {
            moveTo(cx, cy - r * 0.34f)
            lineTo(cx + r * 0.26f, cy + r * 0.28f)
            lineTo(cx, cy + r * 0.12f)
            lineTo(cx - r * 0.26f, cy + r * 0.28f)
            close()
          }
        c.drawPath(chev, glyphFillPaint)
      }
      -14 -> {
        // MAX FLUX OVERCHARGE (+10% x3): Circular tokamak containment ring + central 3D Plasma Toroid
        c.drawCircle(cx, cy, r * 0.56f, glyphStrokePaint)
        c.drawCircle(cx, cy, r * 0.56f, innerRimPaint)
        drawFluxPrismIcon(c, cx, cy, r * 0.44f, alpha = 255)
      }
      else -> {
        // SPEED OVERCHARGE (-10 / 10): Double forward supersonic overdrive chevrons
        for (offset in listOf(-r * 0.22f, r * 0.14f)) {
          val chev =
            Path().apply {
              moveTo(cx + offset - r * 0.22f, cy - r * 0.42f)
              lineTo(cx + offset + r * 0.24f, cy)
              lineTo(cx + offset - r * 0.22f, cy + r * 0.42f)
            }
          c.drawPath(chev, glyphStrokePaint)
          c.drawPath(chev, glyphCoreStroke)
        }
      }
    }

    return bmp
  }


  /**
   * Bakes a seamless 64x64 Pitch-Black Obsidian Bulkhead Tile (`#040914`) with `#081224` 3D bevels
   * and `#00F5D4` / `#38BDF8` energy conduit seams (zero yellow hazard stripes).
   */
  private fun bakeWallTile(): Bitmap {
    val size = 64
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)

    c.drawRect(
      0f,
      0f,
      size.toFloat(),
      size.toFloat(),
      Paint().apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#040914")
      },
    )

    val seamGlowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
        color = Color.argb(95, 0, 245, 212)
      }
    val seamCorePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
        color = Color.parseColor("#00F5D4")
      }
    c.drawLine(0f, 32f, 64f, 32f, seamGlowPaint)
    c.drawLine(0f, 0f, 64f, 0f, seamGlowPaint)
    c.drawLine(32f, 0f, 32f, 32f, seamGlowPaint)
    c.drawLine(16f, 32f, 16f, 64f, seamGlowPaint)
    c.drawLine(48f, 32f, 48f, 64f, seamGlowPaint)

    c.drawLine(0f, 32f, 64f, 32f, seamCorePaint)
    c.drawLine(0f, 0.6f, 64f, 0.6f, seamCorePaint)
    c.drawLine(32f, 0f, 32f, 32f, seamCorePaint)
    c.drawLine(16f, 32f, 16f, 64f, seamCorePaint)
    c.drawLine(48f, 32f, 48f, 64f, seamCorePaint)

    val plateFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val topBevelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.3f
        color = Color.parseColor("#1E3A5F")
      }
    val bottomShadePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.3f
        color = Color.parseColor("#02050C")
      }
    val cyanNodePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#38BDF8")
      }

    fun drawObsidianPlate(left: Float, top: Float, right: Float, bottom: Float, hasCenterNode: Boolean) {
      val insetL = left + 1.8f
      val insetT = top + 1.8f
      val insetR = right - 1.8f
      val insetB = bottom - 1.8f
      val ch = 3.2f
      val platePath =
        Path().apply {
          moveTo(insetL + ch, insetT)
          lineTo(insetR - ch, insetT)
          lineTo(insetR, insetT + ch)
          lineTo(insetR, insetB - ch)
          lineTo(insetR - ch, insetB)
          lineTo(insetL + ch, insetB)
          lineTo(insetL, insetB - ch)
          lineTo(insetL, insetT + ch)
          close()
        }
      plateFillPaint.shader =
        LinearGradient(
          insetL,
          insetT,
          insetR,
          insetB,
          intArrayOf(
            Color.parseColor("#0C182D"),
            Color.parseColor("#081224"),
            Color.parseColor("#040914"),
          ),
          floatArrayOf(0f, 0.5f, 1f),
          Shader.TileMode.CLAMP,
        )
      c.drawPath(platePath, plateFillPaint)
      c.drawLine(insetL + ch, insetT, insetR - ch, insetT, topBevelPaint)
      c.drawLine(insetL, insetT + ch, insetL, insetB - ch, topBevelPaint)
      c.drawLine(insetL + ch, insetB, insetR - ch, insetB, bottomShadePaint)
      c.drawLine(insetR, insetT + ch, insetR, insetB - ch, bottomShadePaint)

      if (hasCenterNode) {
        val midX = (insetL + insetR) * 0.5f
        val midY = (insetT + insetB) * 0.5f
        c.drawCircle(midX, midY, 1.8f, cyanNodePaint)
      }
    }

    drawObsidianPlate(0f, 0f, 32f, 32f, hasCenterNode = true)
    drawObsidianPlate(32f, 0f, 64f, 32f, hasCenterNode = false)
    drawObsidianPlate(16f, 32f, 48f, 64f, hasCenterNode = true)
    drawObsidianPlate(-16f, 32f, 16f, 64f, hasCenterNode = false)
    drawObsidianPlate(48f, 32f, 80f, 64f, hasCenterNode = false)

    return bmp
  }

  private fun bakeHazardBorderTile(): Bitmap {
    val bmp = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    c.drawRect(
      0f,
      0f,
      32f,
      32f,
      Paint().apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#040914")
      },
    )
    val conduitTrim =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        color = Color.argb(170, 0, 245, 212)
      }
    c.drawLine(0f, 8f, 32f, 8f, conduitTrim)
    c.drawLine(0f, 24f, 32f, 24f, conduitTrim)
    return bmp
  }

  /**
   * Shared 4-layer 3D swirling Playfield Rift renderer used by BOTH the live arena (`RiftArenaView`)
   * and Codex / icon bakers (`bakeRiftAnomalyIconBitmap`) for 1:1 visual parity.
   */
  fun bakeSyndicateCrestBitmap(
    recipe: SyndicateCrestRecipe,
    tagText: String = "",
    sizePx: Int = 160,
  ): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    drawSyndicateCrestOnCanvas(c, sizePx * 0.5f, sizePx * 0.5f, sizePx * 0.42f, recipe, tagText)
    return bmp
  }

  fun drawSyndicateCrestOnCanvas(
    c: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    recipe: SyndicateCrestRecipe,
    tagText: String = "",
  ) {
    val primaryCol = recipe.primaryColorInt
    val trimCol = recipe.trimColorInt
    val glowCol = recipe.glowColorInt

    // Outer volumetric radial aura
    val haloPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            r * 1.18f,
            intArrayOf(
              Color.argb(145, Color.red(glowCol), Color.green(glowCol), Color.blue(glowCol)),
              Color.argb(55, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol)),
              Color.argb(0, Color.red(glowCol), Color.green(glowCol), Color.blue(glowCol)),
            ),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(cx, cy, r * 1.18f, haloPaint)

    fun buildShieldPath(rad: Float): Path {
      val p = Path()
      when (recipe.shieldShape.coerceIn(0, 3)) {
        1 -> { // Chevron Kite Shield
          p.moveTo(cx, cy - rad)
          p.lineTo(cx + rad * 0.86f, cy - rad * 0.46f)
          p.lineTo(cx + rad * 0.72f, cy + rad * 0.36f)
          p.lineTo(cx, cy + rad)
          p.lineTo(cx - rad * 0.72f, cy + rad * 0.36f)
          p.lineTo(cx - rad * 0.86f, cy - rad * 0.46f)
          p.close()
        }
        2 -> { // Octagon Bastion
          for (i in 0 until 8) {
            val a = (i * Math.PI * 0.25 + Math.PI * 0.125).toFloat()
            val px = cx + kotlin.math.cos(a) * rad
            val py = cy + kotlin.math.sin(a) * rad
            if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
          }
          p.close()
        }
        3 -> { // Diamond Sovereign
          p.moveTo(cx, cy - rad * 1.04f)
          p.lineTo(cx + rad * 0.84f, cy)
          p.lineTo(cx, cy + rad * 1.04f)
          p.lineTo(cx - rad * 0.84f, cy)
          p.close()
        }
        else -> { // Hexagon Aegis
          for (i in 0 until 6) {
            val a = (i * Math.PI / 3.0 - Math.PI * 0.5).toFloat()
            val px = cx + kotlin.math.cos(a) * rad
            val py = cy + kotlin.math.sin(a) * rad
            if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
          }
          p.close()
        }
      }
      return p
    }

    val outerShield = buildShieldPath(r)
    val innerShield = buildShieldPath(r * 0.82f)

    val platePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r,
            cy - r,
            cx + r,
            cy + r,
            intArrayOf(
              Color.rgb(
                (Color.red(primaryCol) + 28).coerceAtMost(255),
                (Color.green(primaryCol) + 38).coerceAtMost(255),
                (Color.blue(primaryCol) + 56).coerceAtMost(255),
              ),
              primaryCol,
              Color.parseColor("#030712"),
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawPath(outerShield, platePaint)

    val rimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (r * 0.085f).coerceAtLeast(2.2f)
        strokeJoin = Paint.Join.ROUND
        color = trimCol
      }
    c.drawPath(outerShield, rimPaint)

    val innerRimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (r * 0.038f).coerceAtLeast(1.2f)
        strokeJoin = Paint.Join.ROUND
        color = glowCol
      }
    c.drawPath(innerShield, innerRimPaint)

    // Central Emblem Glyph (0..5)
    val glyphStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (r * 0.075f).coerceAtLeast(2.0f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.WHITE
      }
    val glyphFill =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = trimCol
      }
    val glyphGlowFill =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = glowCol
      }
    val gy = if (tagText.isNotBlank()) cy - r * 0.10f else cy
    val gr = r * 0.44f

    when (recipe.emblemGlyph.coerceIn(0, 5)) {
      1 -> { // Twin Blades
        c.drawLine(cx - gr * 0.78f, gy + gr * 0.72f, cx + gr * 0.78f, gy - gr * 0.72f, glyphStroke)
        c.drawLine(cx + gr * 0.78f, gy + gr * 0.72f, cx - gr * 0.78f, gy - gr * 0.72f, glyphStroke)
        c.drawCircle(cx, gy, gr * 0.22f, glyphGlowFill)
      }
      2 -> { // Crown Spire
        val crown =
          Path().apply {
            moveTo(cx - gr * 0.80f, gy + gr * 0.46f)
            lineTo(cx - gr * 0.65f, gy - gr * 0.35f)
            lineTo(cx - gr * 0.25f, gy + gr * 0.06f)
            lineTo(cx, gy - gr * 0.72f)
            lineTo(cx + gr * 0.25f, gy + gr * 0.06f)
            lineTo(cx + gr * 0.65f, gy - gr * 0.35f)
            lineTo(cx + gr * 0.80f, gy + gr * 0.46f)
            close()
          }
        c.drawPath(crown, glyphFill)
        c.drawPath(crown, glyphStroke)
      }
      3 -> { // Vortex Eye
        c.drawCircle(cx, gy, gr * 0.74f, Paint(glyphStroke).apply { color = glowCol })
        c.drawCircle(cx, gy, gr * 0.42f, glyphStroke)
        c.drawCircle(cx, gy, gr * 0.20f, glyphFill)
      }
      4 -> { // Winged Falcon
        val wing =
          Path().apply {
            moveTo(cx, gy + gr * 0.56f)
            lineTo(cx - gr * 0.92f, gy - gr * 0.42f)
            lineTo(cx - gr * 0.30f, gy - gr * 0.12f)
            lineTo(cx, gy - gr * 0.68f)
            lineTo(cx + gr * 0.30f, gy - gr * 0.12f)
            lineTo(cx + gr * 0.92f, gy - gr * 0.42f)
            close()
          }
        c.drawPath(wing, glyphFill)
        c.drawPath(wing, glyphStroke)
      }
      5 -> { // Tactician Visor
        val visor =
          Path().apply {
            moveTo(cx - gr * 0.78f, gy - gr * 0.16f)
            lineTo(cx, gy - gr * 0.48f)
            lineTo(cx + gr * 0.78f, gy - gr * 0.16f)
            lineTo(cx + gr * 0.52f, gy + gr * 0.48f)
            lineTo(cx, gy + gr * 0.24f)
            lineTo(cx - gr * 0.52f, gy + gr * 0.48f)
            close()
          }
        c.drawPath(visor, glyphGlowFill)
        c.drawPath(visor, glyphStroke)
      }
      else -> { // Rift Star
        val star = Path()
        for (i in 0 until 8) {
          val a = (i * Math.PI * 0.25 - Math.PI * 0.5).toFloat()
          val sr = if (i % 2 == 0) gr * 0.88f else gr * 0.34f
          val sx = cx + kotlin.math.cos(a) * sr
          val sy = gy + kotlin.math.sin(a) * sr
          if (i == 0) star.moveTo(sx, sy) else star.lineTo(sx, sy)
        }
        star.close()
        c.drawPath(star, glyphFill)
        c.drawPath(star, glyphStroke)
      }
    }

    if (tagText.isNotBlank()) {
      val clean = tagText.trim().take(5)
      val textPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          textAlign = Paint.Align.CENTER
          isFakeBoldText = true
          textSize = (r * 0.28f).coerceAtLeast(10f)
          color = Color.WHITE
        }
      c.drawText(clean, cx, cy + r * 0.58f, textPaint)
    }
  }

  private fun lerpColorRgb(c1: Int, c2: Int, tRaw: Float, alphaInt: Int = 255): Int {
    val t = tRaw.coerceIn(0f, 1f)
    val inv = 1f - t
    val r = (Color.red(c1) * inv + Color.red(c2) * t).roundToInt().coerceIn(0, 255)
    val g = (Color.green(c1) * inv + Color.green(c2) * t).roundToInt().coerceIn(0, 255)
    val b = (Color.blue(c1) * inv + Color.blue(c2) * t).roundToInt().coerceIn(0, 255)
    return Color.argb(alphaInt.coerceIn(0, 255), r, g, b)
  }

  private fun samplePalette4(
    deepCol: Int,
    midCol: Int,
    brightCol: Int,
    coreCol: Int,
    posRaw: Float,
    alphaInt: Int = 255,
  ): Int {
    val p = posRaw.coerceIn(0f, 1f)
    return when {
      p < 0.36f -> lerpColorRgb(deepCol, midCol, p / 0.36f, alphaInt)
      p < 0.74f -> lerpColorRgb(midCol, brightCol, (p - 0.36f) / 0.38f, alphaInt)
      else -> lerpColorRgb(brightCol, coreCol, (p - 0.74f) / 0.26f, alphaInt)
    }
  }

  fun draw3dPlayfieldRift(
    canvas: Canvas,
    type: AnomalyType,
    cx: Float,
    cy: Float,
    radius: Float,
    spinAngle: Float,
    absorbedCount: Int = 0,
    pulsePhaseOverride: Float? = null,
    fadeAlpha: Float = 1.0f,
    recipeOverride: VisualElementRecipe? = null,
    @Suppress("UNUSED_PARAMETER") parallaxOffsetX: Float = 0f,
    @Suppress("UNUSED_PARAMETER") parallaxOffsetY: Float = 0f,
  ) {
    val target =
      when (type) {
        AnomalyType.PLASMA_RIFT -> ForgeElementTarget.RIFT_PLASMA
        AnomalyType.REPULSOR_RIFT -> ForgeElementTarget.RIFT_REPULSOR
        AnomalyType.GRAVITY_RIFT -> ForgeElementTarget.RIFT_GRAVITY
        AnomalyType.PHASE_RIFT_A,
        AnomalyType.PHASE_RIFT_B -> ForgeElementTarget.RIFT_PHASE_PAIR
        AnomalyType.CHRONO_RIFT -> null
      }
    val rec = recipeOverride ?: target?.let { runCatching { RiftVisualForgeState.getRecipe(it) }.getOrNull() }
    val useCustomColors = rec != null && !rec.isFactoryDefault
    val rScaled = radius * (rec?.pixelScale ?: 1f).coerceIn(0.65f, 1.55f)
    val effFade = (fadeAlpha * (rec?.surfaceOpacity ?: 1f).coerceIn(0.25f, 1f)).coerceIn(0.1f, 1f)
    val turb = (rec?.shaderTurbulence ?: 1f).coerceIn(0.15f, 2.2f)
    val glowMult = (rec?.glowIntensity ?: 1f).coerceIn(0.25f, 2.4f)
    val borderW = (rec?.borderWeight ?: 1f).coerceIn(0.45f, 2.2f)

    when (type) {
      AnomalyType.PLASMA_RIFT -> {
        // Fixed Palette: Deep Crimson #991B1B -> Hot Scarlet #EF4444 -> Electric Magenta #EC4899 -> Rose-White #FFE4E6
        val deepCol = if (useCustomColors) rec!!.primaryColorInt else Color.rgb(153, 27, 27)
        val midCol = if (useCustomColors) rec!!.trimColorInt else Color.rgb(239, 68, 68)
        val brightCol = if (useCustomColors) rec!!.glowColorInt else Color.rgb(236, 72, 153)
        val coreCol = Color.rgb(255, 228, 230)
        drawVolumetricPlayfieldRiftInternal(
          canvas = canvas,
          cx = cx,
          cy = cy,
          r = rScaled,
          spinAngle = spinAngle,
          fadeAlpha = effFade,
          deepColor = deepCol,
          midColor = midCol,
          brightColor = brightCol,
          coreColor = coreCol,
          inwardSpiral = false,
          pulsePhaseOverride = pulsePhaseOverride,
          turbulence = turb,
          glowIntensity = glowMult,
          borderWeight = borderW,
          boltCount = 6,
          seedOffset = 1.1f,
        )
      }
      AnomalyType.REPULSOR_RIFT -> {
        // Locked Pure Ice/Sky-Blue Palette (zero purple/violet tint): Deep Cobalt #0369A1 -> Electric Sky #0EA5E9 -> Ice Blue #7DD3FC -> White-Blue #F0F9FF
        val deepCol = Color.rgb(3, 105, 161)
        val midCol = Color.rgb(14, 165, 233)
        val brightCol = Color.rgb(125, 211, 252)
        val coreCol = Color.rgb(240, 249, 255)
        drawVolumetricPlayfieldRiftInternal(
          canvas = canvas,
          cx = cx,
          cy = cy,
          r = rScaled,
          spinAngle = -spinAngle * 1.12f,
          fadeAlpha = effFade,
          deepColor = deepCol,
          midColor = midCol,
          brightColor = brightCol,
          coreColor = coreCol,
          inwardSpiral = false,
          pulsePhaseOverride = pulsePhaseOverride,
          turbulence = turb,
          glowIntensity = glowMult,
          borderWeight = borderW,
          boltCount = 6,
          seedOffset = 2.7f,
        )
      }
      AnomalyType.GRAVITY_RIFT -> {
        // Fixed Palette: Deep Indigo #3730A3 -> Royal Violet #7C3AED -> Luminous Purple #A855F7 -> Lavender-White #F3E8FF
        val deepCol = if (useCustomColors) rec!!.primaryColorInt else Color.rgb(55, 48, 163)
        val midCol = if (useCustomColors) rec!!.trimColorInt else Color.rgb(124, 58, 237)
        val brightCol = if (useCustomColors) rec!!.glowColorInt else Color.rgb(168, 85, 247)
        val coreCol = Color.rgb(243, 232, 255)
        val extraBolts = min(2, absorbedCount.coerceAtLeast(0) / 2)
        val massGlowBoost = (1f + min(6, absorbedCount.coerceAtLeast(0)) * 0.06f).coerceAtMost(1.45f)
        drawVolumetricPlayfieldRiftInternal(
          canvas = canvas,
          cx = cx,
          cy = cy,
          r = rScaled,
          spinAngle = spinAngle * 1.25f,
          fadeAlpha = effFade,
          deepColor = deepCol,
          midColor = midCol,
          brightColor = brightCol,
          coreColor = coreCol,
          inwardSpiral = true,
          pulsePhaseOverride = pulsePhaseOverride,
          turbulence = (turb * (1f + extraBolts * 0.08f)).coerceAtMost(2.2f),
          glowIntensity = (glowMult * massGlowBoost).coerceAtMost(2.4f),
          borderWeight = borderW,
          boltCount = 6 + extraBolts,
          seedOffset = 4.3f,
        )
      }
      AnomalyType.PHASE_RIFT_A,
      AnomalyType.PHASE_RIFT_B -> {
        // Fixed Palette: Deep Teal #0F766E -> Turquoise #06B6D4 -> Electric Mint-Cyan #00F5D4 -> Pale Cyan-White #CCFBF1
        val isNodeB = type == AnomalyType.PHASE_RIFT_B
        val deepCol = if (useCustomColors) rec!!.primaryColorInt else Color.rgb(15, 118, 110)
        val midCol = if (useCustomColors) rec!!.trimColorInt else Color.rgb(6, 182, 212)
        val brightCol = if (useCustomColors) rec!!.glowColorInt else Color.rgb(0, 245, 212)
        val coreCol = Color.rgb(204, 251, 241)
        drawVolumetricPlayfieldRiftInternal(
          canvas = canvas,
          cx = cx,
          cy = cy,
          r = rScaled,
          spinAngle = if (isNodeB) -spinAngle else spinAngle,
          fadeAlpha = effFade,
          deepColor = deepCol,
          midColor = midCol,
          brightColor = brightCol,
          coreColor = coreCol,
          inwardSpiral = false,
          pulsePhaseOverride = pulsePhaseOverride,
          turbulence = turb,
          glowIntensity = glowMult,
          borderWeight = borderW,
          boltCount = 5,
          seedOffset = if (isNodeB) 6.9f else 5.6f,
        )
      }
      AnomalyType.CHRONO_RIFT -> {
        val deepCol = Color.rgb(180, 83, 9)
        val midCol = Color.rgb(217, 119, 6)
        val brightCol = Color.rgb(250, 204, 21)
        val coreCol = Color.rgb(254, 249, 195)
        drawVolumetricPlayfieldRiftInternal(
          canvas = canvas,
          cx = cx,
          cy = cy,
          r = rScaled,
          spinAngle = spinAngle * 0.85f,
          fadeAlpha = effFade,
          deepColor = deepCol,
          midColor = midCol,
          brightColor = brightCol,
          coreColor = coreCol,
          inwardSpiral = false,
          pulsePhaseOverride = pulsePhaseOverride,
          turbulence = turb,
          glowIntensity = glowMult * 1.08f,
          borderWeight = borderW,
          boltCount = 5,
          seedOffset = 8.4f,
        )
      }
    }
  }

  /**
   * Renders any playfield rift (including Void, Kinetic, and Stasis variants) with smooth,
   * seizure-safe volumetric shading and dynamic radius scaling while actively exerting its effect.
   */
  fun draw3dPlayfieldRiftVariant(
    canvas: Canvas,
    type: AnomalyType,
    riftKind: PlayfieldRiftKind,
    cx: Float,
    cy: Float,
    radius: Float,
    spinAngle: Float,
    absorbedCount: Int = 0,
    fadeAlpha: Float = 1.0f,
    effectGlowBoost: Float = 1.0f,
  ) {
    if (riftKind == PlayfieldRiftKind.STANDARD) {
      draw3dPlayfieldRift(
        canvas = canvas,
        type = type,
        cx = cx,
        cy = cy,
        radius = radius,
        spinAngle = spinAngle,
        absorbedCount = absorbedCount,
        fadeAlpha = fadeAlpha,
      )
      return
    }
    val clampedGlow = effectGlowBoost.coerceIn(0.85f, 1.45f)
    when (riftKind) {
      PlayfieldRiftKind.VOID_RIFT -> {
        // Distinct deep void-indigo / neon-violet / hot-magenta cloak rift
        drawVolumetricPlayfieldRiftInternal(
          canvas = canvas,
          cx = cx,
          cy = cy,
          r = radius,
          spinAngle = -spinAngle * 1.05f,
          fadeAlpha = fadeAlpha,
          deepColor = Color.rgb(20, 8, 46),
          midColor = Color.rgb(124, 58, 237),
          brightColor = Color.rgb(236, 72, 153),
          coreColor = Color.rgb(251, 207, 232),
          inwardSpiral = true,
          turbulence = 0.96f,
          glowIntensity = clampedGlow,
          borderWeight = 1.04f,
          boltCount = 4,
          seedOffset = 9.7f,
          pulsePhaseOverride = null,
        )
      }
      PlayfieldRiftKind.KINETIC_RIFT -> {
        // Distinct copper-bronze / seafoam-aqua / bright lime-gold 2x slingshot rift
        drawVolumetricPlayfieldRiftInternal(
          canvas = canvas,
          cx = cx,
          cy = cy,
          r = radius,
          spinAngle = spinAngle * 1.48f,
          fadeAlpha = fadeAlpha,
          deepColor = Color.rgb(120, 53, 15),
          midColor = Color.rgb(20, 184, 166),
          brightColor = Color.rgb(190, 242, 100),
          coreColor = Color.rgb(254, 240, 138),
          inwardSpiral = true,
          turbulence = 1.24f,
          glowIntensity = clampedGlow * 1.08f,
          borderWeight = 1.08f,
          boltCount = 6,
          seedOffset = 11.2f,
          pulsePhaseOverride = null,
        )
      }
      PlayfieldRiftKind.STASIS_RIFT -> {
        // Distinct titanium-slate / amethyst-purple / ice-cyan +5 bounce trap rift
        drawVolumetricPlayfieldRiftInternal(
          canvas = canvas,
          cx = cx,
          cy = cy,
          r = radius,
          spinAngle = spinAngle * 0.80f,
          fadeAlpha = fadeAlpha,
          deepColor = Color.rgb(51, 65, 85),
          midColor = Color.rgb(147, 51, 234),
          brightColor = Color.rgb(103, 232, 249),
          coreColor = Color.rgb(224, 242, 254),
          inwardSpiral = false,
          turbulence = 0.88f,
          glowIntensity = clampedGlow,
          borderWeight = 1.04f,
          boltCount = 5,
          seedOffset = 12.6f,
          pulsePhaseOverride = null,
        )
      }
      PlayfieldRiftKind.STANDARD -> Unit
    }
  }

  fun draw3dPlayfieldRift(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    spinAngle: Float,
    outerColor: Int,
    midColor: Int,
    coreColor: Int,
    darkVoidCenter: Boolean,
    inwardSpiral: Boolean,
    fadeAlpha: Float = 1.0f,
    pulsePhaseOverride: Float? = null,
    parallaxOffsetX: Float = 0f,
    parallaxOffsetY: Float = 0f,
  ) {
    draw3dPlayfieldRiftColors(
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
      pulsePhaseOverride = pulsePhaseOverride,
      parallaxOffsetX = parallaxOffsetX,
      parallaxOffsetY = parallaxOffsetY,
    )
  }

  /**
   * Volumetric Storm-Cloud & Color-Shifting Fractal Branching Lightning Playfield Rift:
   * - True-centered at `(cx, cy)` with at most `<= 0.025r` zero-mean organic breathing drift.
   * - Centered `#000000` -> `#02040A` abyssal void throat (`0.0r .. 0.42r`) feathered into
   *   multi-layered billowing storm clouds (`0.30r .. 1.08r`).
   * - Hardware AGSL `VOLUMETRIC_RIFT_AGSL` (3-octave Quintic domain-warped FBM) on API 33+
   *   and zero-allocation feathered `RadialGradient` cloud-puff Canvas renderer on API 24-32.
   * - 5-8 midpoint-displaced fractal branching electric lightning arcs (`0.68r .. 1.06r`) with
   *   2-3 thinner forked sub-branches shifting smoothly within the Rift's fixed palette.
   */
  fun draw3dPlayfieldRiftColors(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    spinAngle: Float,
    fadeAlpha: Float,
    outerColor: Int,
    midColor: Int,
    coreColor: Int,
    @Suppress("UNUSED_PARAMETER") darkVoidCenter: Boolean,
    inwardSpiral: Boolean,
    pulsePhaseOverride: Float? = null,
    @Suppress("UNUSED_PARAMETER") parallaxOffsetX: Float = 0f,
    @Suppress("UNUSED_PARAMETER") parallaxOffsetY: Float = 0f,
    turbulence: Float = 1.0f,
    glowIntensity: Float = 1.0f,
    borderWeight: Float = 1.0f,
  ) {
    val deepColor =
      Color.rgb(
        (Color.red(outerColor) * 0.58f).roundToInt().coerceIn(0, 255),
        (Color.green(outerColor) * 0.58f).roundToInt().coerceIn(0, 255),
        (Color.blue(outerColor) * 0.58f).roundToInt().coerceIn(0, 255),
      )
    drawVolumetricPlayfieldRiftInternal(
      canvas = canvas,
      cx = cx,
      cy = cy,
      r = r,
      spinAngle = spinAngle,
      fadeAlpha = fadeAlpha,
      deepColor = deepColor,
      midColor = outerColor,
      brightColor = midColor,
      coreColor = coreColor,
      inwardSpiral = inwardSpiral,
      pulsePhaseOverride = pulsePhaseOverride,
      turbulence = turbulence,
      glowIntensity = glowIntensity,
      borderWeight = borderWeight,
      boltCount = 6,
      seedOffset = ((outerColor shr 8) and 0xFF) * 0.031f,
    )
  }

  private fun drawVolumetricPlayfieldRiftInternal(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    spinAngle: Float,
    fadeAlpha: Float,
    deepColor: Int,
    midColor: Int,
    brightColor: Int,
    coreColor: Int,
    inwardSpiral: Boolean,
    pulsePhaseOverride: Float?,
    turbulence: Float,
    glowIntensity: Float,
    borderWeight: Float,
    boltCount: Int,
    seedOffset: Float,
  ) {
    if (r <= 1.2f || fadeAlpha <= 0.01f) return
    val monoSec =
      if (pulsePhaseOverride != null) {
        pulsePhaseOverride * 3.2f
      } else {
        currentBakerMonotonicTimeSec()
      }
    val turbClamped = turbulence.coerceIn(0.20f, 2.2f)
    val glowClamped = glowIntensity.coerceIn(0.25f, 2.4f)
    val borderClamped = borderWeight.coerceIn(0.45f, 2.2f)
    val inwardSign = if (inwardSpiral) -1f else 1f
    val isLowGfx = lowGraphicsMode

    // True-centered Rift core with at most zero-mean organic breathing drift strictly <= 0.025f * r
    val spatialSeed = seedOffset + cx * 0.0029f + cy * 0.0023f
    val driftX = sin(monoSec * 0.85f + spatialSeed) * (0.015f * r)
    val driftY = cos(monoSec * 0.72f + spatialSeed) * (0.015f * r)
    val trueCx = cx + driftX
    val trueCy = cy + driftY

    var drewAgsl = false
    if (!isLowGfx && Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated && volumetricRiftShaderPool.isNotEmpty()) {
      val slotIdx = (volumetricRiftShaderCursor++ and 0x7FFFFFFF) % volumetricRiftShaderPool.size
      val rt = volumetricRiftShaderPool[slotIdx] as? RuntimeShader
      if (rt != null) {
        rt.setFloatUniform("uCenter", trueCx, trueCy)
        rt.setFloatUniform("uRadius", r)
        rt.setFloatUniform("uTime", monoSec)
        rt.setFloatUniform("uSpin", spinAngle)
        rt.setFloatUniform("uTurbulence", turbClamped)
        rt.setFloatUniform("uGlow", glowClamped)
        rt.setFloatUniform("uOpacity", fadeAlpha.coerceIn(0.05f, 1.0f))
        rt.setFloatUniform("uInwardSign", inwardSign)
        rt.setFloatUniform("uDeepRGB", Color.red(deepColor) / 255f, Color.green(deepColor) / 255f, Color.blue(deepColor) / 255f)
        rt.setFloatUniform("uMidRGB", Color.red(midColor) / 255f, Color.green(midColor) / 255f, Color.blue(midColor) / 255f)
        rt.setFloatUniform("uBrightRGB", Color.red(brightColor) / 255f, Color.green(brightColor) / 255f, Color.blue(brightColor) / 255f)
        rt.setFloatUniform("uCoreRGB", Color.red(coreColor) / 255f, Color.green(coreColor) / 255f, Color.blue(coreColor) / 255f)
        volumetricRiftShaderPaint.shader = rt
        val boundR = r * 1.25f
        canvas.drawRect(trueCx - boundR, trueCy - boundR, trueCx + boundR, trueCy + boundR, volumetricRiftShaderPaint)
        volumetricRiftShaderPaint.shader = null
        drewAgsl = true
      }
    }

    if (!drewAgsl) {
      drawFeatheredVolumetricRiftCloudsFallback(
        canvas = canvas,
        cx = trueCx,
        cy = trueCy,
        r = r,
        timeSec = monoSec,
        spinAngle = spinAngle,
        fadeAlpha = fadeAlpha,
        deepColor = deepColor,
        midColor = midColor,
        brightColor = brightColor,
        coreColor = coreColor,
        inwardSign = inwardSign,
        glowClamped = glowClamped,
        lowGraphics = isLowGfx,
      )
    } else {
      // Subtle mid-band swirl wisps reinforcing 3-stage depth without washing out ships or projectiles
      drawFeatheredStormRingClouds(
        canvas = canvas,
        cx = trueCx,
        cy = trueCy,
        ringRadius = r * 0.64f,
        puffBaseRadius = r * 0.30f,
        puffCount = 6,
        timeSec = monoSec * 0.85f,
        spinRad = spinAngle * 0.38f * inwardSign,
        colorA = midColor,
        colorB = brightColor,
        alphaScale = (0.22f * fadeAlpha * glowClamped.coerceAtMost(1.4f)).coerceIn(0.04f, 0.36f),
      )
    }

    // Calm, seizure-safe coronal tendrils around the outer swirl rim (omitted cleanly in Low Graphics)
    if (!isLowGfx) {
      drawFractalPerimeterLightningArcs(
        canvas = canvas,
        cx = trueCx,
        cy = trueCy,
        radius = r,
        timeSec = monoSec,
        spinRad = spinAngle * 0.32f,
        arcCount = boltCount.coerceIn(4, 7),
        deepColor = deepColor,
        midColor = midColor,
        brightColor = brightColor,
        coreColor = coreColor,
        fadeAlpha = fadeAlpha,
        strokeWeight = borderClamped,
        seedOffset = spatialSeed,
      )
    }
  }

  /**
   * Zero-allocation continuous 360-degree swirling volumetric Rift Core vortex rendered inside an
   * authored ship's open armor core socket (`VOLUMETRIC_RIFT_AGSL` on API 33+ hardware Canvas, with
   * zero-GC abyssal void + orbiting cloud puffs + rotating vortex arc ribbons fallback on API 24-32
   * and software Canvas). Strictly seizure-safe continuous rotation with gentle sinusoidal glow.
   */
  fun drawAuthoredShipSwirlingCoreVortex(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    coreRadius: Float,
    timeSec: Float,
    skinStyle: Int,
    alphaScale: Float = 1f,
    burnEnergy: Float = 0f,
    shipId: Int = 1,
  ) {
    val clampedAlpha = alphaScale.coerceIn(0f, 1f)
    if (coreRadius <= 1f || clampedAlpha <= 0.02f) return
    val clampedBurn = burnEnergy.coerceIn(0f, 1f)

    val deepColor: Int
    val midColor: Int
    val brightColor: Int
    val coreColor: Int
    when (skinStyle.coerceIn(0, 5)) {
      1 -> { // Obsidian Ice-Cyan: ice-cyan / teal
        deepColor = 0xFF083344.toInt()
        midColor = 0xFF0891B2.toInt()
        brightColor = 0xFF00F5D4.toInt()
        coreColor = 0xFFE0FFFA.toInt()
      }
      2 -> { // Sovereign Solar Gold: solar-gold / amber
        deepColor = 0xFF451A03.toInt()
        midColor = 0xFFD97706.toInt()
        brightColor = 0xFFFACC15.toInt()
        coreColor = 0xFFFEF9C3.toInt()
      }
      3 -> { // Rift Singularity Violet: amethyst / magenta
        deepColor = 0xFF2E1065.toInt()
        midColor = 0xFF9333EA.toInt()
        brightColor = 0xFFE879F9.toInt()
        coreColor = 0xFFFAE8FF.toInt()
      }
      4 -> { // Crimson Forge: crimson / amber
        deepColor = 0xFF4C0519.toInt()
        midColor = 0xFFE11D48.toInt()
        brightColor = 0xFFF59E0B.toInt()
        coreColor = 0xFFFFE4E6.toInt()
      }
      5 -> { // Cryo-Titanium: cryo-sky / indigo
        deepColor = 0xFF1E1B4B.toInt()
        midColor = 0xFF4F46E5.toInt()
        brightColor = 0xFF38BDF8.toInt()
        coreColor = 0xFFF0F9FF.toInt()
      }
      else -> { // 0 = Default per-ship mapped Rift colors across all 8 cosmic hulls
        when (if (shipId == 10 || shipId > 9) 10 else shipId.coerceIn(1, 9)) {
          1 -> { // Pulsar — Phase: cyan / cobalt / gold
            deepColor = 0xFF0A2A66.toInt()
            midColor = 0xFF0284C7.toInt()
            brightColor = 0xFF00F5D4.toInt()
            coreColor = 0xFFFACC15.toInt()
          }
          4 -> { // Quasar — Gravity: amber-orange / gold
            deepColor = 0xFF451A03.toInt()
            midColor = 0xFFEA580C.toInt()
            brightColor = 0xFFF59E0B.toInt()
            coreColor = 0xFFFEF08A.toInt()
          }
          5 -> { // Orion — Repulsor: crimson / ivory-gold
            deepColor = 0xFF4C0519.toInt()
            midColor = 0xFFDC2626.toInt()
            brightColor = 0xFFFB7185.toInt()
            coreColor = 0xFFFFFBEB.toInt()
          }
          6 -> { // Umbra — Void: violet / magenta
            deepColor = 0xFF2E1065.toInt()
            midColor = 0xFF7C3AED.toInt()
            brightColor = 0xFFE879F9.toInt()
            coreColor = 0xFFFAE8FF.toInt()
          }
          7 -> { // Solaris — Chrono: emerald / amber
            deepColor = 0xFF064E3B.toInt()
            midColor = 0xFF10B981.toInt()
            brightColor = 0xFF34D399.toInt()
            coreColor = 0xFFFBBF24.toInt()
          }
          8 -> { // Manta — Kinetic: seafoam / lime-gold
            deepColor = 0xFF064E3B.toInt()
            midColor = 0xFF14B8A6.toInt()
            brightColor = 0xFF84CC16.toInt()
            coreColor = 0xFFFEF08A.toInt()
          }
          9 -> { // Eclipse — Stasis: amethyst / ice-cyan
            deepColor = 0xFF3B0764.toInt()
            midColor = 0xFF9333EA.toInt()
            brightColor = 0xFF67E8F9.toInt()
            coreColor = 0xFFE0F2FE.toInt()
          }
          else -> { // 10 = Rift Frame — Unstable: coral-red / sun-gold
            deepColor = 0xFF450A0A.toInt()
            midColor = 0xFFEF4444.toInt()
            brightColor = 0xFFFB7185.toInt()
            coreColor = 0xFFFDE047.toInt()
          }
        }
      }
    }

    val spinRate = 3.00f + 0.95f * clampedBurn
    val spinRad = timeSec * spinRate
    val gentleGlow = (0.80f + 0.34f * clampedBurn) * (0.94f + 0.06f * sin(timeSec * 1.8f))
    val coreOpacity = clampedAlpha * 0.90f
    val effectiveRadius = coreRadius * (0.98f + 0.04f * clampedBurn)
    var drewAgsl = false
    if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated && volumetricRiftShaderPool.isNotEmpty()) {
      val slotIdx = (volumetricRiftShaderCursor++ and 0x7FFFFFFF) % volumetricRiftShaderPool.size
      val rt = volumetricRiftShaderPool[slotIdx] as? RuntimeShader
      if (rt != null) {
        rt.setFloatUniform("uCenter", cx, cy)
        rt.setFloatUniform("uRadius", effectiveRadius * 0.96f)
        rt.setFloatUniform("uTime", timeSec * 1.55f)
        rt.setFloatUniform("uSpin", spinRad)
        rt.setFloatUniform("uTurbulence", 1.55f + 0.32f * clampedBurn)
        rt.setFloatUniform("uGlow", gentleGlow)
        rt.setFloatUniform("uOpacity", coreOpacity)
        rt.setFloatUniform("uInwardSign", -1f)
        rt.setFloatUniform("uDeepRGB", Color.red(deepColor) / 255f, Color.green(deepColor) / 255f, Color.blue(deepColor) / 255f)
        rt.setFloatUniform("uMidRGB", Color.red(midColor) / 255f, Color.green(midColor) / 255f, Color.blue(midColor) / 255f)
        rt.setFloatUniform("uBrightRGB", Color.red(brightColor) / 255f, Color.green(brightColor) / 255f, Color.blue(brightColor) / 255f)
        rt.setFloatUniform("uCoreRGB", Color.red(coreColor) / 255f, Color.green(coreColor) / 255f, Color.blue(coreColor) / 255f)
        volumetricRiftShaderPaint.shader = rt
        val boundR = effectiveRadius * 1.06f
        canvas.drawRect(cx - boundR, cy - boundR, cx + boundR, cy + boundR, volumetricRiftShaderPaint)
        volumetricRiftShaderPaint.shader = null
        drewAgsl = true
      }
    }

    if (!drewAgsl) {
      val fill = sharedRiftFillPaint
      val stroke = sharedRiftStrokePaint
      // 1. Tightened deep #02040A abyssal void throat (~0.32f of core radius) strictly inside the core socket
      val throatR = effectiveRadius * 0.32f
      sharedCloudMatrix.reset()
      sharedCloudMatrix.setScale(throatR, throatR)
      sharedCloudMatrix.postTranslate(cx, cy)
      unitAbyssalVoidShader.setLocalMatrix(sharedCloudMatrix)
      fill.shader = unitAbyssalVoidShader
      fill.alpha = (242f * clampedAlpha).roundToInt().coerceIn(0, 255)
      canvas.drawCircle(cx, cy, throatR, fill)

      // 2. Continuously orbiting 360-degree volumetric cloud puffs contained inside the socket ring
      val twoPi = PI.toFloat() * 2f
      val midShader = getUnitCloudPuffShader(midColor)
      val brightShader = getUnitCloudPuffShader(brightColor)
      val puffAlphaBoost = 0.86f + 0.18f * clampedBurn
      for (i in 0 until 6) {
        val theta = -spinRad + (i.toFloat() / 6f) * twoPi
        val orbitR = effectiveRadius * (0.42f + 0.08f * sin(timeSec * 1.3f + i * 1.1f))
        val px = cx + cos(theta) * orbitR
        val py = cy + sin(theta) * orbitR
        val puffR = effectiveRadius * (0.31f + 0.04f * cos(timeSec * 1.5f + i))
        val shader = if (i % 2 == 0) brightShader else midShader
        sharedCloudMatrix.reset()
        sharedCloudMatrix.setScale(puffR, puffR)
        sharedCloudMatrix.postTranslate(px, py)
        shader.setLocalMatrix(sharedCloudMatrix)
        fill.shader = shader
        fill.alpha = ((if (i % 2 == 0) 142f else 124f) * puffAlphaBoost * coreOpacity).roundToInt().coerceIn(0, 220)
        canvas.drawCircle(px, py, puffR, fill)
      }
      fill.shader = null
      fill.alpha = 255

      // 3. Smoothly rotating spiral vortex arc ribbons contained inside the containment ring
      val spinDeg = (spinRad * (180f / PI.toFloat())) % 360f
      val outerArcR = effectiveRadius * 0.72f
      sharedRiftArcRect.set(cx - outerArcR, cy - outerArcR, cx + outerArcR, cy + outerArcR)
      stroke.strokeWidth = (effectiveRadius * (0.11f + 0.025f * clampedBurn)).coerceAtLeast(1.2f)
      stroke.color =
        Color.argb(
          ((152f + 42f * clampedBurn) * coreOpacity).roundToInt().coerceIn(0, 220),
          Color.red(brightColor),
          Color.green(brightColor),
          Color.blue(brightColor),
        )
      for (k in 0 until 3) {
        canvas.drawArc(sharedRiftArcRect, -spinDeg + k * 120f, 64f + 10f * clampedBurn, false, stroke)
      }

      val innerArcR = effectiveRadius * 0.46f
      sharedRiftArcRect.set(cx - innerArcR, cy - innerArcR, cx + innerArcR, cy + innerArcR)
      stroke.strokeWidth = (effectiveRadius * (0.08f + 0.02f * clampedBurn)).coerceAtLeast(1.0f)
      stroke.color =
        Color.argb(
          ((162f + 36f * clampedBurn) * coreOpacity).roundToInt().coerceIn(0, 225),
          Color.red(coreColor),
          Color.green(coreColor),
          Color.blue(coreColor),
        )
      for (k in 0 until 2) {
        canvas.drawArc(sharedRiftArcRect, -spinDeg * 1.45f + k * 180f + 24f, 76f + 12f * clampedBurn, false, stroke)
      }
    }

    // 4. Tightened deep #02040A throat anchor (~0.32f of core radius) + restrained burn-reactive inner collar ring
    val fill = sharedRiftFillPaint
    val anchorThroatR = effectiveRadius * 0.32f
    sharedCloudMatrix.reset()
    sharedCloudMatrix.setScale(anchorThroatR, anchorThroatR)
    sharedCloudMatrix.postTranslate(cx, cy)
    unitAbyssalVoidShader.setLocalMatrix(sharedCloudMatrix)
    fill.shader = unitAbyssalVoidShader
    fill.alpha = (208f * clampedAlpha).roundToInt().coerceIn(0, 230)
    canvas.drawCircle(cx, cy, anchorThroatR, fill)
    fill.shader = null
    fill.alpha = 255

    if (clampedBurn > 0.06f) {
      val stroke = sharedRiftStrokePaint
      val glowBreath = 0.90f + 0.10f * sin(timeSec * 2.1f)
      val haloR = effectiveRadius * 0.78f
      stroke.strokeWidth = (effectiveRadius * (0.065f + 0.025f * clampedBurn)).coerceAtLeast(1.0f)
      stroke.color =
        Color.argb(
          (58f * clampedBurn * glowBreath * coreOpacity).roundToInt().coerceIn(0, 92),
          Color.red(brightColor),
          Color.green(brightColor),
          Color.blue(brightColor),
        )
      canvas.drawCircle(cx, cy, haloR, stroke)
    }
  }

  /**
   * Zero-allocation multi-layer feathered `RadialGradient` storm-cloud renderer for API 24-32
   * and offscreen Bitmap icon baking (`0.0r .. 0.42r` centered `#000000` -> `#02040A` abyssal void
   * throat + `0.30r .. 1.08r` billowing anisotropic volumetric cloud puffs).
   */
  private fun drawFeatheredVolumetricRiftCloudsFallback(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    timeSec: Float,
    spinAngle: Float,
    fadeAlpha: Float,
    deepColor: Int,
    midColor: Int,
    brightColor: Int,
    coreColor: Int,
    inwardSign: Float,
    glowClamped: Float,
    lowGraphics: Boolean = false,
  ) {
    val fill = sharedRiftFillPaint
    val twoPi = PI.toFloat() * 2f

    // 0. Dark #02040A contrast under-rim (0.78r .. 1.18r) so Rifts & nearby ships stay sharp over nebulae
    val underRimR = (r * 1.16f).coerceAtLeast(2f)
    sharedCloudMatrix.reset()
    sharedCloudMatrix.setScale(underRimR, underRimR)
    sharedCloudMatrix.postTranslate(cx, cy)
    unitDarkUnderRimShader.setLocalMatrix(sharedCloudMatrix)
    fill.shader = unitDarkUnderRimShader
    fill.alpha = (210f * fadeAlpha).roundToInt().coerceIn(0, 235)
    canvas.drawRect(cx - underRimR, cy - underRimR, cx + underRimR, cy + underRimR, fill)

    // 1. Stage 3 — Soft outer falloff rim (0.78r .. 1.10r)
    drawFeatheredStormRingClouds(
      canvas = canvas,
      cx = cx,
      cy = cy,
      ringRadius = r * 0.84f,
      puffBaseRadius = r * 0.34f,
      puffCount = if (lowGraphics) 6 else 10,
      timeSec = timeSec * 0.82f,
      spinRad = spinAngle * 0.24f * inwardSign,
      colorA = deepColor,
      colorB = midColor,
      alphaScale = (0.44f * fadeAlpha * glowClamped.coerceAtMost(1.4f)).coerceIn(0.06f, 0.68f),
    )

    // 2. Centered #000000 -> #02040A abyssal void throat backdrop separating core from swirl band
    val voidOuterR = (r * 0.56f).coerceAtLeast(2f)
    sharedCloudMatrix.reset()
    sharedCloudMatrix.setScale(voidOuterR, voidOuterR)
    sharedCloudMatrix.postTranslate(cx, cy)
    unitAbyssalVoidShader.setLocalMatrix(sharedCloudMatrix)
    fill.shader = unitAbyssalVoidShader
    fill.alpha = (244f * fadeAlpha).roundToInt().coerceIn(0, 255)
    canvas.drawRect(cx - voidOuterR, cy - voidOuterR, cx + voidOuterR, cy + voidOuterR, fill)

    // 3. Stage 2 — Smooth mid-band swirl (0.42r .. 0.84r) with calm time-shifting palette
    drawFeatheredStormRingClouds(
      canvas = canvas,
      cx = cx,
      cy = cy,
      ringRadius = r * 0.62f,
      puffBaseRadius = r * 0.30f,
      puffCount = if (lowGraphics) 6 else 10,
      timeSec = timeSec * 0.94f + 1.2f,
      spinRad = -spinAngle * 0.40f * inwardSign,
      colorA = midColor,
      colorB = brightColor,
      alphaScale = (0.62f * fadeAlpha).coerceIn(0.08f, 0.84f),
    )

    // 4. Stage 1b — Luminous inner vortex collar hugging 0.34r .. 0.48r
    val innerCount = if (lowGraphics) 4 else 7
    for (i in 0 until innerCount) {
      val colorWave = 0.5f + 0.5f * sin(timeSec * 0.95f + i * 1.37f)
      val chosenCol = if (colorWave > 0.64f) coreColor else brightColor
      val puffShader = getUnitCloudPuffShader(chosenCol)
      val ang = spinAngle * 0.56f * inwardSign + i * (twoPi / innerCount.toFloat()) + 0.10f * sin(timeSec * 0.85f + i * 2.1f)
      val dist = r * (0.42f + 0.05f * sin(timeSec * 0.92f + i * 1.9f))
      val px = cx + cos(ang) * dist
      val py = cy + sin(ang) * dist
      val rx = (r * (0.21f + 0.04f * colorWave)).coerceAtLeast(1.5f)
      val ry = (rx * 0.62f).coerceAtLeast(1.2f)
      sharedCloudMatrix.reset()
      sharedCloudMatrix.setScale(rx, ry)
      sharedCloudMatrix.postRotate((ang * 180f / PI.toFloat()) + 90f)
      sharedCloudMatrix.postTranslate(px, py)
      puffShader.setLocalMatrix(sharedCloudMatrix)
      fill.shader = puffShader
      fill.alpha = ((86f + 56f * colorWave) * fadeAlpha * glowClamped.coerceAtMost(1.35f)).roundToInt().coerceIn(0, 210)
      val bound = max(rx, ry) * 1.05f
      canvas.drawRect(px - bound, py - bound, px + bound, py + bound, fill)
    }

    // 5. Stage 1a — Tight inner abyssal void vortex (0.0r .. 0.40r) anchored cleanly at center
    val innerThroatR = (r * 0.40f).coerceAtLeast(1.5f)
    sharedCloudMatrix.reset()
    sharedCloudMatrix.setScale(innerThroatR, innerThroatR)
    sharedCloudMatrix.postTranslate(cx, cy)
    unitAbyssalVoidShader.setLocalMatrix(sharedCloudMatrix)
    fill.shader = unitAbyssalVoidShader
    fill.alpha = (248f * fadeAlpha).roundToInt().coerceIn(0, 255)
    canvas.drawRect(cx - innerThroatR, cy - innerThroatR, cx + innerThroatR, cy + innerThroatR, fill)
    fill.shader = null
    fill.alpha = 255
  }

  /**
   * Shared zero-allocation feathered `RadialGradient` storm-cloud ring renderer used by
   * Playfield Rifts, Unstable Rifts, Safe-Zone storm rims, Stasis domes, and Outer Storm Wall fallbacks.
   */
  fun drawFeatheredStormRingClouds(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    ringRadius: Float,
    puffBaseRadius: Float,
    puffCount: Int,
    timeSec: Float,
    spinRad: Float,
    colorA: Int,
    colorB: Int,
    alphaScale: Float,
  ) {
    if (ringRadius <= 1.5f || puffBaseRadius <= 1.2f || alphaScale <= 0.01f || puffCount < 3) return
    val fill = sharedRiftFillPaint
    val twoPi = PI.toFloat() * 2f
    val step = twoPi / puffCount.toFloat()
    val shaderA = getUnitCloudPuffShader(colorA)
    val shaderB = getUnitCloudPuffShader(colorB)

    for (i in 0 until puffCount) {
      val wave = 0.5f + 0.5f * sin(timeSec * 1.35f + i * 1.73f)
      val ang = spinRad + i * step + 0.12f * sin(timeSec * 0.92f + i * 2.31f)
      val radJit = ringRadius * (0.94f + 0.10f * cos(timeSec * 1.14f - i * 1.57f))
      val px = cx + cos(ang) * radJit
      val py = cy + sin(ang) * radJit
      val rx = (puffBaseRadius * (0.92f + 0.28f * wave)).coerceAtLeast(1.5f)
      val ry = (puffBaseRadius * (0.66f + 0.20f * (1f - wave))).coerceAtLeast(1.2f)
      val activeShader = if ((i + (timeSec * 0.8f).toInt()) % 2 == 0) shaderA else shaderB

      sharedCloudMatrix.reset()
      sharedCloudMatrix.setScale(rx, ry)
      sharedCloudMatrix.postRotate((ang * 180f / PI.toFloat()) + 90f)
      sharedCloudMatrix.postTranslate(px, py)
      activeShader.setLocalMatrix(sharedCloudMatrix)
      fill.shader = activeShader
      fill.alpha = ((125f + 85f * wave) * alphaScale).roundToInt().coerceIn(0, 245)
      val bound = max(rx, ry) * 1.05f
      canvas.drawRect(px - bound, py - bound, px + bound, py + bound, fill)
    }
    fill.shader = null
    fill.alpha = 255
  }

  /**
   * Renders 5-8 organic, midpoint-displaced fractal branching electric lightning arcs crackling
   * around `0.68r .. 1.06r` (curving tangentially/diagonally across the volumetric storm boundary
   * with 2-3 thinner forked sub-branches, `Paint.Cap.ROUND` & `Paint.Join.ROUND`, wide soft-alpha
   * plasma glow `~0.055r` + crisp bright inner filament `~0.014r`) shifting smoothly within the
   * Rift's fixed color palette. Zero heap allocations per frame.
   */
  fun drawFractalPerimeterLightningArcs(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    timeSec: Float,
    spinRad: Float,
    arcCount: Int,
    deepColor: Int,
    midColor: Int,
    brightColor: Int,
    coreColor: Int,
    fadeAlpha: Float,
    strokeWeight: Float = 1.0f,
    seedOffset: Float = 0f,
  ) {
    if (radius <= 3f || fadeAlpha <= 0.02f || arcCount <= 0) return
    val stroke = sharedRiftStrokePaint
    val trunkPath = sharedPrimaryLightningPath
    val forkPath = sharedForkLightningPath
    val ptsX = sharedLightningPtsX
    val ptsY = sharedLightningPtsY
    stroke.shader = null
    stroke.strokeCap = Paint.Cap.ROUND
    stroke.strokeJoin = Paint.Join.ROUND

    val twoPi = PI.toFloat() * 2f
    val count = arcCount.coerceIn(3, 10)
    val weight = strokeWeight.coerceIn(0.55f, 1.85f)
    // Quantize lightning geometry re-seed smoothly by overlapping flicker envelopes (zero snap!)
    val trunkGlowW = (radius * 0.055f * weight).coerceIn(2.0f, 18.0f)
    val trunkCoreW = (radius * 0.014f * weight).coerceIn(0.85f, 4.6f)
    val forkGlowW = (trunkGlowW * 0.62f).coerceAtLeast(1.35f)
    val forkCoreW = (trunkCoreW * 0.66f).coerceAtLeast(0.70f)

    for (bIdx in 0 until count) {
      val arcSeed = seedOffset + bIdx * 2.39996f
      // Calm, seizure-safe continuous envelope (no hard cutoff popping or rapid strobing)
      val waveA = 0.5f + 0.5f * sin(timeSec * 1.35f + bIdx * 1.93f + seedOffset)
      val waveB = 0.5f + 0.5f * cos(timeSec * 1.85f - bIdx * 2.41f)
      val env = (0.42f + 0.46f * waveA * (0.62f + 0.38f * waveB)).coerceIn(0.34f, 0.90f)

      val palettePos = 0.5f + 0.5f * sin(timeSec * 0.95f + bIdx * 1.18f + seedOffset)
      val boltAlpha = (fadeAlpha * env).coerceIn(0f, 1f)
      val glowCol =
        samplePalette4(
          deepCol = deepColor,
          midCol = midColor,
          brightCol = brightColor,
          coreCol = coreColor,
          posRaw = (0.28f + 0.50f * palettePos).coerceIn(0.15f, 0.85f),
          alphaInt = (104f * boltAlpha).roundToInt().coerceIn(0, 165),
        )
      val innerCol =
        samplePalette4(
          deepCol = deepColor,
          midCol = midColor,
          brightCol = brightColor,
          coreCol = coreColor,
          posRaw = (0.72f + 0.26f * palettePos).coerceIn(0.65f, 1.0f),
          alphaInt = (196f * boltAlpha).roundToInt().coerceIn(0, 212),
        )

      val startAng =
        spinRad +
          bIdx * (twoPi / count.toFloat()) +
          0.18f * sin(timeSec * 0.65f + arcSeed)
      val arcSpan = (if (bIdx % 2 == 0) 1f else -1f) * (0.46f + 0.20f * sin(arcSeed * 1.7f + timeSec * 0.52f))
      val startR = radius * (0.93f + 0.08f * sin(timeSec * 1.15f + arcSeed))
      val endR = radius * (0.74f + 0.11f * cos(timeSec * 1.05f - arcSeed))

      // Build 9-vertex (8-segment) smoothly undulated curved arc within 0.68r .. 1.05r
      ptsX[0] = cx + cos(startAng) * startR
      ptsY[0] = cy + sin(startAng) * startR
      ptsX[8] = cx + cos(startAng + arcSpan) * endR
      ptsY[8] = cy + sin(startAng + arcSpan) * endR

      val midAng = startAng + arcSpan * 0.5f
      val midR = (startR + endR) * 0.5f + radius * 0.052f * sin(timeSec * 1.65f + arcSeed * 2.1f)
      ptsX[4] = cx + cos(midAng) * midR.coerceIn(radius * 0.68f, radius * 1.05f)
      ptsY[4] = cy + sin(midAng) * midR.coerceIn(radius * 0.68f, radius * 1.05f)

      // Level-2 midpoints (indices 2 and 6)
      displaceMidpoint(ptsX, ptsY, 0, 4, 2, radius * 0.048f, timeSec * 1.85f + arcSeed * 3.1f)
      displaceMidpoint(ptsX, ptsY, 4, 8, 6, radius * 0.048f, timeSec * 1.95f - arcSeed * 2.7f)

      // Level-3 midpoints (indices 1, 3, 5, 7)
      displaceMidpoint(ptsX, ptsY, 0, 2, 1, radius * 0.024f, timeSec * 2.10f + arcSeed * 1.9f)
      displaceMidpoint(ptsX, ptsY, 2, 4, 3, radius * 0.024f, timeSec * 2.20f - arcSeed * 4.3f)
      displaceMidpoint(ptsX, ptsY, 4, 6, 5, radius * 0.024f, timeSec * 2.05f + arcSeed * 5.1f)
      displaceMidpoint(ptsX, ptsY, 6, 8, 7, radius * 0.024f, timeSec * 2.15f - arcSeed * 3.6f)

      trunkPath.reset()
      trunkPath.moveTo(ptsX[0], ptsY[0])
      for (k in 1..8) {
        trunkPath.lineTo(ptsX[k], ptsY[k])
      }

      // Build 2-3 thinner forked sub-branches splitting off displaced trunk vertices
      forkPath.reset()
      val forkCount = if (bIdx % 2 == 0) 3 else 2
      for (fIdx in 0 until forkCount) {
        val anchorIdx =
          when (fIdx) {
            0 -> 2
            1 -> 5
            else -> 6
          }
        val ax = ptsX[anchorIdx]
        val ay = ptsY[anchorIdx]
        val dirX = ptsX[(anchorIdx + 1).coerceAtMost(8)] - ptsX[(anchorIdx - 1).coerceAtLeast(0)]
        val dirY = ptsY[(anchorIdx + 1).coerceAtMost(8)] - ptsY[(anchorIdx - 1).coerceAtLeast(0)]
        val baseForkAng =
          atan2(dirY, dirX) +
            (if ((bIdx + fIdx) % 2 == 0) 1f else -1f) * (0.44f + 0.14f * sin(timeSec * 1.45f + fIdx * 2.3f + arcSeed))
        val forkLen = radius * (0.15f + 0.07f * ((fIdx + 1) % 2))
        val kx = ax + cos(baseForkAng + 0.14f * sin(timeSec * 1.90f + fIdx + arcSeed)) * (forkLen * 0.54f)
        val ky = ay + sin(baseForkAng + 0.14f * sin(timeSec * 1.90f + fIdx + arcSeed)) * (forkLen * 0.54f)
        var tx = ax + cos(baseForkAng - 0.10f * cos(timeSec * 1.75f - fIdx)) * forkLen
        var ty = ay + sin(baseForkAng - 0.10f * cos(timeSec * 1.75f - fIdx)) * forkLen
        // Clamp fork tip inside 0.64r .. 1.06r so forks never stab into a central core ball
        val tipDist = hypot(tx - cx, ty - cy).coerceAtLeast(0.001f)
        val clampedTipDist = tipDist.coerceIn(radius * 0.64f, radius * 1.06f)
        tx = cx + ((tx - cx) / tipDist) * clampedTipDist
        ty = cy + ((ty - cy) / tipDist) * clampedTipDist

        forkPath.moveTo(ax, ay)
        forkPath.lineTo(kx, ky)
        forkPath.lineTo(tx, ty)
      }

      // Pass 1: Wide soft-alpha colored plasma glow
      stroke.color = glowCol
      stroke.strokeWidth = trunkGlowW
      canvas.drawPath(trunkPath, stroke)
      stroke.strokeWidth = forkGlowW
      canvas.drawPath(forkPath, stroke)

      // Pass 2: Crisp bright inner filament
      stroke.color = innerCol
      stroke.strokeWidth = trunkCoreW
      canvas.drawPath(trunkPath, stroke)
      stroke.strokeWidth = forkCoreW
      canvas.drawPath(forkPath, stroke)
    }
  }

  private fun displaceMidpoint(
    ptsX: FloatArray,
    ptsY: FloatArray,
    i0: Int,
    i1: Int,
    iMid: Int,
    amp: Float,
    phase: Float,
  ) {
    val mx = (ptsX[i0] + ptsX[i1]) * 0.5f
    val my = (ptsY[i0] + ptsY[i1]) * 0.5f
    val dx = ptsX[i1] - ptsX[i0]
    val dy = ptsY[i1] - ptsY[i0]
    val len = hypot(dx, dy).coerceAtLeast(0.001f)
    val nx = -dy / len
    val ny = dx / len
    val disp = amp * sin(phase) * cos(phase * 0.63f + iMid)
    ptsX[iMid] = mx + nx * disp
    ptsY[iMid] = my + ny * disp
  }

  /**
   * Renders soft feathered volumetric plasma ingress wisps along `outerRimR` toward `innerReachR`
   * (zero straight lines, zero circular droplet bulbs, zero rim beads).
   */
  fun drawLocalizedIngressPlumes(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    outerRimR: Float,
    innerReachR: Float,
    plumeCount: Int,
    phaseRad: Float,
    outerColor: Int,
    midColor: Int,
    @Suppress("UNUSED_PARAMETER") coreColor: Int,
    fadeAlpha: Float = 1.0f,
    swirlBias: Float = 0.22f,
  ) {
    if (outerRimR <= 6f || fadeAlpha <= 0.02f || plumeCount <= 0) return
    val fill = sharedRiftFillPaint
    val twoPi = PI.toFloat() * 2f
    val clampedInner = innerReachR.coerceIn(outerRimR * 0.34f, outerRimR * 0.90f)
    val span = (outerRimR - clampedInner).coerceAtLeast(3.5f)
    val shaderOuter = getUnitCloudPuffShader(outerColor)
    val shaderMid = getUnitCloudPuffShader(midColor)

    for (idx in 0 until plumeCount) {
      val bloom = 0.5f + 0.5f * sin(phaseRad * 1.9f + idx * 1.83f)
      val ang = phaseRad + idx * (twoPi / plumeCount.toFloat()) + swirlBias * bloom
      val puffCenterR = outerRimR - span * (0.32f + 0.34f * bloom)
      val px = cx + cos(ang) * puffCenterR
      val py = cy + sin(ang) * puffCenterR
      val rx = (span * (0.48f + 0.22f * bloom)).coerceAtLeast(2.5f)
      val ry = (outerRimR * 0.14f * (0.85f + 0.30f * bloom)).coerceAtLeast(2.0f)
      val activeShader = if (idx % 2 == 0) shaderOuter else shaderMid

      sharedCloudMatrix.reset()
      sharedCloudMatrix.setScale(rx, ry)
      sharedCloudMatrix.postRotate(ang * 180f / PI.toFloat())
      sharedCloudMatrix.postTranslate(px, py)
      activeShader.setLocalMatrix(sharedCloudMatrix)
      fill.shader = activeShader
      fill.alpha = ((58f + 54f * bloom) * fadeAlpha).roundToInt().coerceIn(0, 185)
      val bound = max(rx, ry) * 1.05f
      canvas.drawRect(px - bound, py - bound, px + bound, py + bound, fill)
    }
    fill.shader = null
    fill.alpha = 255
  }

  /**
   * Renders a soft feathered volumetric storm surge puff & organic midpoint-displaced forked arc
   * at `ingressAngleRad` when ordnance or a starfighter crosses a Rift or Stasis boundary
   * (zero straight radial spoke lines or circular bulbs).
   */
  fun drawContactIngressBurstPlume(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    outerRimR: Float,
    ingressAngleRad: Float,
    intensity: Float,
    outerColor: Int,
    midColor: Int,
    coreColor: Int,
  ) {
    val norm = intensity.coerceIn(0f, 1f)
    if (outerRimR <= 6f || norm <= 0.02f) return
    val fill = sharedRiftFillPaint
    val stroke = sharedRiftStrokePaint
    val trunk = sharedPrimaryLightningPath
    stroke.shader = null
    stroke.strokeCap = Paint.Cap.ROUND
    stroke.strokeJoin = Paint.Join.ROUND

    // 1. Feathered volumetric cloud surge puff at the boundary ingress point
    val puffR = (outerRimR * (0.24f + 0.14f * norm)).coerceAtLeast(4f)
    val px = cx + cos(ingressAngleRad) * (outerRimR * 0.86f)
    val py = cy + sin(ingressAngleRad) * (outerRimR * 0.86f)
    val surgeShader = getUnitCloudPuffShader(midColor)
    sharedCloudMatrix.reset()
    sharedCloudMatrix.setScale(puffR, puffR * 0.78f)
    sharedCloudMatrix.postRotate(ingressAngleRad * 180f / PI.toFloat())
    sharedCloudMatrix.postTranslate(px, py)
    surgeShader.setLocalMatrix(sharedCloudMatrix)
    fill.shader = surgeShader
    fill.alpha = (165f * norm).roundToInt().coerceIn(0, 235)
    canvas.drawRect(px - puffR, py - puffR, px + puffR, py + puffR, fill)
    fill.shader = null
    fill.alpha = 255

    // 2. Curved midpoint-displaced branching lightning ripple hugging the outer storm cloud band
    val span = 0.34f + 0.18f * norm
    val a0 = ingressAngleRad - span * 0.5f
    val a1 = ingressAngleRad
    val a2 = ingressAngleRad + span * 0.5f
    val x0 = cx + cos(a0) * (outerRimR * 0.96f)
    val y0 = cy + sin(a0) * (outerRimR * 0.96f)
    val xm = cx + cos(a1) * (outerRimR * 0.78f)
    val ym = cy + sin(a1) * (outerRimR * 0.78f)
    val x1 = cx + cos(a2) * (outerRimR * 0.94f)
    val y1 = cy + sin(a2) * (outerRimR * 0.94f)
    trunk.reset()
    trunk.moveTo(x0, y0)
    trunk.quadTo(xm, ym, x1, y1)

    stroke.strokeWidth = (outerRimR * 0.048f).coerceAtLeast(1.8f)
    stroke.color =
      Color.argb(
        (135f * norm).roundToInt().coerceIn(0, 220),
        Color.red(outerColor),
        Color.green(outerColor),
        Color.blue(outerColor),
      )
    canvas.drawPath(trunk, stroke)

    stroke.strokeWidth = (outerRimR * 0.014f).coerceAtLeast(0.85f)
    stroke.color =
      Color.argb(
        (242f * norm).roundToInt().coerceIn(0, 255),
        Color.red(coreColor),
        Color.green(coreColor),
        Color.blue(coreColor),
      )
    canvas.drawPath(trunk, stroke)
  }

  /**
   * Renders subtle optical specular crescents on physical/crystalline objects (e.g. Flux Core Orb).
   * Never draws central throat circles or droplet beads.
   */
  fun drawRefractiveMeniscusRim(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    rimRadius: Float,
    @Suppress("UNUSED_PARAMETER") throatRadius: Float = 0f,
    lightAngleRad: Float = -2.26f,
    rimTintColor: Int,
    secondaryTintColor: Int,
    fadeAlpha: Float = 1.0f,
    strokeScale: Float = 1.0f,
    @Suppress("UNUSED_PARAMETER") throatOffsetX: Float = 0f,
    @Suppress("UNUSED_PARAMETER") throatOffsetY: Float = 0f,
  ) {
    if (rimRadius <= 5f || fadeAlpha <= 0.02f) return
    val stroke = sharedRiftStrokePaint
    val arcRect = sharedRiftArcRect
    stroke.shader = null

    val tR = Color.red(rimTintColor)
    val tG = Color.green(rimTintColor)
    val tB = Color.blue(rimTintColor)
    val sR = Color.red(secondaryTintColor)
    val sG = Color.green(secondaryTintColor)
    val sB = Color.blue(secondaryTintColor)
    val lightDeg = (lightAngleRad * 180f / PI.toFloat())

    val dispersionR = rimRadius * 0.965f
    arcRect.set(cx - dispersionR, cy - dispersionR, cx + dispersionR, cy + dispersionR)
    stroke.strokeWidth = (rimRadius * 0.026f * strokeScale).coerceAtLeast(1.1f)
    stroke.color = Color.argb((96f * fadeAlpha).roundToInt().coerceIn(0, 255), tR, tG, tB)
    canvas.drawArc(arcRect, lightDeg - 44f, 88f, false, stroke)

    stroke.strokeWidth = (rimRadius * 0.014f * strokeScale).coerceAtLeast(0.85f)
    stroke.color = Color.argb((132f * fadeAlpha).roundToInt().coerceIn(0, 255), sR, sG, sB)
    canvas.drawArc(arcRect, lightDeg + 148f, 64f, false, stroke)
  }

  /**
   * Renders a faceted crystalline precipitate shard (zero circular halos, zero orbiting balls,
   * zero protruding radial spoke lines).
   */
  fun drawPrecipitateCrystalCluster(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    angleRad: Float,
    primaryColor: Int,
    coreColor: Int,
    alphaFrac: Float,
    facetSeed: Int,
  ) {
    val normAlpha = alphaFrac.coerceIn(0f, 1f)
    if (radius <= 1.2f || normAlpha <= 0.02f) return
    val fill = sharedRiftFillPaint
    val stroke = sharedRiftStrokePaint
    val path = sharedCrystalPath
    fill.shader = null
    stroke.shader = null

    val pR = Color.red(primaryColor)
    val pG = Color.green(primaryColor)
    val pB = Color.blue(primaryColor)
    val cR = Color.red(coreColor)
    val cG = Color.green(coreColor)
    val cB = Color.blue(coreColor)

    val vertices = if (facetSeed % 2 == 0) 6 else 4
    val step = (PI.toFloat() * 2f) / vertices.toFloat()
    path.reset()
    for (v in 0 until vertices) {
      val a = angleRad + v * step
      val stretch = if (v % 2 == 0) 1.18f else 0.58f
      val vx = cx + cos(a) * (radius * stretch)
      val vy = cy + sin(a) * (radius * stretch)
      if (v == 0) path.moveTo(vx, vy) else path.lineTo(vx, vy)
    }
    path.close()

    fill.color = Color.argb((178f * normAlpha).roundToInt().coerceIn(0, 255), pR, pG, pB)
    canvas.drawPath(path, fill)

    stroke.strokeWidth = (radius * 0.14f).coerceAtLeast(0.95f)
    stroke.color = Color.argb((228f * normAlpha).roundToInt().coerceIn(0, 255), cR, cG, cB)
    canvas.drawPath(path, stroke)
  }

  /**
   * Renders a curved, multi-stop luminous plasma filament trail (outer sheath -> mid plasma -> razor core)
   * connecting a Rift / Stasis / Storm reaction point along its fluid wake (zero tip bead circles).
   */
  fun drawReactiveFilamentStrand(
    canvas: Canvas,
    x0: Float,
    y0: Float,
    ctrlX: Float,
    ctrlY: Float,
    x1: Float,
    y1: Float,
    thickness: Float,
    outerColor: Int,
    midColor: Int,
    coreColor: Int,
    alphaFrac: Float,
  ) {
    val normAlpha = alphaFrac.coerceIn(0f, 1f)
    if (normAlpha <= 0.02f || thickness <= 0.3f) return
    val stroke = sharedRiftStrokePaint
    val path = sharedFilamentPath
    stroke.shader = null
    stroke.strokeCap = Paint.Cap.ROUND
    stroke.strokeJoin = Paint.Join.ROUND

    path.reset()
    path.moveTo(x0, y0)
    path.quadTo(ctrlX, ctrlY, x1, y1)

    stroke.strokeWidth = (thickness * 2.10f).coerceAtLeast(2.0f)
    stroke.color =
      Color.argb(
        (88f * normAlpha).roundToInt().coerceIn(0, 255),
        Color.red(outerColor),
        Color.green(outerColor),
        Color.blue(outerColor),
      )
    canvas.drawPath(path, stroke)

    stroke.strokeWidth = thickness.coerceAtLeast(1.1f)
    stroke.color =
      Color.argb(
        (192f * normAlpha).roundToInt().coerceIn(0, 255),
        Color.red(midColor),
        Color.green(midColor),
        Color.blue(midColor),
      )
    canvas.drawPath(path, stroke)

    stroke.strokeWidth = (thickness * 0.40f).coerceAtLeast(0.80f)
    stroke.color =
      Color.argb(
        (242f * normAlpha).roundToInt().coerceIn(0, 255),
        Color.red(coreColor),
        Color.green(coreColor),
        Color.blue(coreColor),
      )
    canvas.drawPath(path, stroke)
  }

  /**
   * Renders the converged 10.0s multicolored `Unstable Rift`:
   * - Swirling multi-color volumetric storm body (`#00F5D4`, `#38BDF8`, `#A855F7`, `#EC4899`)
   * - Centered `#000000` -> `#02040A` abyssal void throat locked at `(cx, cy)` (`<= 0.025r` drift)
   * - Zero straight/rigid lines, zero spokes, zero central balls
   * - Organic midpoint-displaced fractal branching electric lightning arcs around `0.68r .. 1.06r`
   */
  fun drawUnstableMergedRiftOnCanvas(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    spinAngle: Float,
    pulsePhase: Float = 0.5f,
    fadeAlpha: Float = 1f,
    @Suppress("UNUSED_PARAMETER") parallaxOffsetX: Float = 0f,
    @Suppress("UNUSED_PARAMETER") parallaxOffsetY: Float = 0f,
  ) {
    if (r <= 1f || fadeAlpha <= 0.01f) return
    val monoSec =
      if (pulsePhase != 0.5f) {
        pulsePhase * 3.4f
      } else {
        currentBakerMonotonicTimeSec()
      }
    val seed = 8.4f + cx * 0.0027f + cy * 0.0021f
    val trueCx = cx + sin(monoSec * 0.85f + seed) * (0.015f * r)
    val trueCy = cy + cos(monoSec * 0.72f + seed) * (0.015f * r)
    val isLowGfx = lowGraphicsMode

    val mintCyan = Color.rgb(0, 245, 212)   // #00F5D4
    val skyBlue = Color.rgb(56, 189, 248)   // #38BDF8
    val violet = Color.rgb(168, 85, 247)    // #A855F7
    val magenta = Color.rgb(236, 72, 153)   // #EC4899
    val paleCore = Color.rgb(240, 253, 250)

    // Primary volumetric storm-cloud body (violet -> magenta -> cyan) centered at (trueCx, trueCy)
    drawVolumetricPlayfieldRiftInternal(
      canvas = canvas,
      cx = cx,
      cy = cy,
      r = r,
      spinAngle = spinAngle * 0.52f,
      fadeAlpha = fadeAlpha,
      deepColor = Color.rgb(59, 7, 100),
      midColor = violet,
      brightColor = magenta,
      coreColor = paleCore,
      inwardSpiral = true,
      pulsePhaseOverride = if (pulsePhase != 0.5f) pulsePhase else null,
      turbulence = 1.24f,
      glowIntensity = 1.20f,
      borderWeight = 1.08f,
      boltCount = 5,
      seedOffset = 8.4f,
    )

    // Counter-swirling #00F5D4 & #38BDF8 feathered mid-band clouds around the centered throat
    drawFeatheredStormRingClouds(
      canvas = canvas,
      cx = trueCx,
      cy = trueCy,
      ringRadius = r * 0.64f,
      puffBaseRadius = r * 0.32f,
      puffCount = if (isLowGfx) 6 else 9,
      timeSec = monoSec * 0.92f,
      spinRad = -spinAngle * 0.42f,
      colorA = mintCyan,
      colorB = skyBlue,
      alphaScale = (0.50f * fadeAlpha).coerceIn(0.08f, 0.78f),
    )

    // Re-anchor tight inner #000000 -> #02040A abyssal throat so counter-clouds never wash out the core
    val innerVoidR = (r * 0.39f).coerceAtLeast(1.5f)
    val fill = sharedRiftFillPaint
    sharedCloudMatrix.reset()
    sharedCloudMatrix.setScale(innerVoidR, innerVoidR)
    sharedCloudMatrix.postTranslate(trueCx, trueCy)
    unitAbyssalVoidShader.setLocalMatrix(sharedCloudMatrix)
    fill.shader = unitAbyssalVoidShader
    fill.alpha = (236f * fadeAlpha).roundToInt().coerceIn(0, 255)
    canvas.drawRect(trueCx - innerVoidR, trueCy - innerVoidR, trueCx + innerVoidR, trueCy + innerVoidR, fill)
    fill.shader = null
    fill.alpha = 255

    // Secondary calm cyan -> sky -> lavender coronal tendrils (skipped cleanly in Low Graphics)
    if (!isLowGfx) {
      drawFractalPerimeterLightningArcs(
        canvas = canvas,
        cx = trueCx,
        cy = trueCy,
        radius = r * 1.01f,
        timeSec = monoSec * 0.95f + 1.7f,
        spinRad = -spinAngle * 0.38f,
        arcCount = 4,
        deepColor = Color.rgb(15, 118, 110),
        midColor = skyBlue,
        brightColor = mintCyan,
        coreColor = Color.rgb(240, 249, 255),
        fadeAlpha = fadeAlpha,
        strokeWeight = 1.04f,
        seedOffset = 13.7f,
      )
    }
  }

  fun drawAnimatedCodexRiftPreview(
    canvas: Canvas,
    riftId: String,
    cx: Float,
    cy: Float,
    radiusPx: Float,
    pulsePhase: Float,
    spinAngle: Float,
  ) {
    when (riftId) {
      "plasma_rift" ->
        draw3dPlayfieldRift(canvas, AnomalyType.PLASMA_RIFT, cx, cy, radiusPx, spinAngle = spinAngle, pulsePhaseOverride = pulsePhase)
      "repulsor_rift" ->
        draw3dPlayfieldRift(canvas, AnomalyType.REPULSOR_RIFT, cx, cy, radiusPx, spinAngle = spinAngle, pulsePhaseOverride = pulsePhase)
      "gravity_rift" ->
        draw3dPlayfieldRift(canvas, AnomalyType.GRAVITY_RIFT, cx, cy, radiusPx, spinAngle = spinAngle, pulsePhaseOverride = pulsePhase)
      "chrono_rift" ->
        draw3dPlayfieldRift(canvas, AnomalyType.CHRONO_RIFT, cx, cy, radiusPx, spinAngle = spinAngle, pulsePhaseOverride = pulsePhase)
      "unstable_rift" ->
        drawUnstableMergedRiftOnCanvas(canvas, cx, cy, radiusPx * 1.02f, spinAngle = spinAngle, pulsePhase = pulsePhase)
      else -> {
        val c1x = cx - radiusPx * 0.44f
        val c1y = cy - radiusPx * 0.34f
        val c2x = cx + radiusPx * 0.44f
        val c2y = cy + radiusPx * 0.34f
        val nodeR = radiusPx * 0.56f
        val sway = sin(pulsePhase * 6.283f) * radiusPx * 0.16f
        drawReactiveFilamentStrand(
          canvas = canvas,
          x0 = c1x,
          y0 = c1y,
          ctrlX = cx + sway,
          ctrlY = cy - sway,
          x1 = c2x,
          y1 = c2y,
          thickness = (radiusPx * 0.09f).coerceAtLeast(1.8f),
          outerColor = Color.rgb(15, 118, 110),
          midColor = Color.rgb(6, 182, 212),
          coreColor = Color.rgb(204, 251, 241),
          alphaFrac = 0.92f,
        )
        draw3dPlayfieldRift(canvas, AnomalyType.PHASE_RIFT_A, c1x, c1y, nodeR, spinAngle = spinAngle, pulsePhaseOverride = pulsePhase)
        draw3dPlayfieldRift(canvas, AnomalyType.PHASE_RIFT_B, c2x, c2y, nodeR, spinAngle = -spinAngle, pulsePhaseOverride = (pulsePhase + 0.35f) % 1f)
      }
    }
  }

  private fun bakeRiftAnomalyIconBitmap(riftId: String, sizePx: Int = 96): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sizePx * 0.5f
    val cy = sizePx * 0.5f
    val r = sizePx * 0.37f
    drawAnimatedCodexRiftPreview(c, riftId, cx, cy, r, pulsePhase = 0.42f, spinAngle = 0.55f)
    return bmp
  }

  fun bakeShipBitmap(
    spec: ShipSpec,
    sizePx: Int = 256,
    isAllied: Boolean = true,
    hullTrimStyle: Int = 0,
  ): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    drawMetallicShipOnCanvas(c, sizePx / 2f, sizePx / 2f, sizePx * 0.39f, spec, isAllied, hullTrimStyle)
    return bmp
  }

  /**
   * High-Definition Multi-Layered 3D Metallic Ship Renderer:
   * - Zero thruster flame plumes (strictly metallic exhaust housings)
   * - Hull-class specific 5-stop metallic armor shading + full 0..5 Ship Skin palettes
   * - Protruding weapon barrels, rail prongs, torpedo/mine bays, cockpit glass & V-cyan reactor cores
   * - Crisp team readability outline (#38BDF8 allied / #EF4444 hostile)
   */
  fun drawMetallicShipOnCanvas(
    c: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    spec: ShipSpec,
    isAllied: Boolean = true,
    hullTrimStyle: Int = activeHullTrimStyle,
  ) {
    c.save()
    c.translate(cx, cy)

    val skinId = hullTrimStyle.coerceIn(0, 5)

    // Layer 2 Base 5-stop Metallic Steel/Titanium Shader overridden cleanly by Ship Skins 1..5
    val hullColors =
      when (skinId) {
        1 -> // 1: Obsidian Steel (#060B14..#334155 + brushed slate sheen, zero cyan ice tint)
          intArrayOf(
            Color.parseColor("#060B14"),
            Color.parseColor("#0F172A"),
            Color.parseColor("#64748B"),
            Color.parseColor("#1E293B"),
            Color.parseColor("#060B14"),
          )
        2 -> // 2: Sovereign Solar Gold (#1C1408..#451A03..#FEF08A)
          intArrayOf(
            Color.parseColor("#1C1408"),
            Color.parseColor("#78350F"),
            Color.parseColor("#FEF08A"),
            Color.parseColor("#B45309"),
            Color.parseColor("#1C1408"),
          )
        3 -> // 3: Rift Singularity Violet (#1E1038..#4C1D95)
          intArrayOf(
            Color.parseColor("#120826"),
            Color.parseColor("#3B0764"),
            Color.parseColor("#E9D5FF"),
            Color.parseColor("#4C1D95"),
            Color.parseColor("#1E1038"),
          )
        4 -> // 4: Crimson Forge Anodized (#2A0A12..#7F1D1D)
          intArrayOf(
            Color.parseColor("#2A0A12"),
            Color.parseColor("#7F1D1D"),
            Color.parseColor("#FDA4AF"),
            Color.parseColor("#991B1B"),
            Color.parseColor("#2A0A12"),
          )
        5 -> // 5: Cryo-Titanium Stealth (#1E293B..#94A3B8..#F1F5F9)
          intArrayOf(
            Color.parseColor("#1E293B"),
            Color.parseColor("#64748B"),
            Color.parseColor("#F1F5F9"),
            Color.parseColor("#94A3B8"),
            Color.parseColor("#1E293B"),
          )
        else ->
          when (spec.id) {
            9 -> // 9-Eclipse: Amethyst/Magenta twin-ring gravimetric interdictor cruiser
              intArrayOf(
                Color.parseColor("#0F172A"),
                Color.parseColor("#3B1D5E"),
                Color.parseColor("#CBD5E1"),
                Color.parseColor("#6D28D9"),
                Color.parseColor("#0F172A"),
              )
            3 -> // 3-Suppressor: Imperial Indigo/Gold swept crescent wings
              intArrayOf(
                Color.parseColor("#0F172A"),
                Color.parseColor("#2A2F6D"),
                Color.parseColor("#CBD5E1"),
                Color.parseColor("#3730A3"),
                Color.parseColor("#0F172A"),
              )
            4 -> // 4-Goliath: Heavy Dreadnought bastion armor with stepped shoulder plates
              intArrayOf(
                Color.parseColor("#0F172A"),
                Color.parseColor("#334155"),
                Color.parseColor("#CBD5E1"),
                Color.parseColor("#475569"),
                Color.parseColor("#0F172A"),
              )
            5 -> // 5-Orion: Crimson-Steel heavy striker frame (zero cyan ice wing tint)
              intArrayOf(
                Color.parseColor("#0F172A"),
                Color.parseColor("#7F1D1D"),
                Color.parseColor("#CBD5E1"),
                Color.parseColor("#475569"),
                Color.parseColor("#0F172A"),
              )
            6 -> // 6-Disruptor: Wide stingray hydrofoil with gold EMP arc emitters
              intArrayOf(
                Color.parseColor("#0F172A"),
                Color.parseColor("#1E3A5F"),
                Color.parseColor("#CBD5E1"),
                Color.parseColor("#334155"),
                Color.parseColor("#0F172A"),
              )
            7, 8 -> // 7-Valkyrie & 8-Manta: Gunmetal titanium interceptor & armored mandible pincer hull
              intArrayOf(
                Color.parseColor("#0F172A"),
                Color.parseColor("#334155"),
                Color.parseColor("#CBD5E1"),
                Color.parseColor("#475569"),
                Color.parseColor("#0F172A"),
              )
            else -> // 1-Viper & 2-Ricochet: Obsidian/Titanium-Steel precision hulls
              intArrayOf(
                Color.parseColor("#0F172A"),
                Color.parseColor("#334155"),
                Color.parseColor("#CBD5E1"),
                Color.parseColor("#475569"),
                Color.parseColor("#0F172A"),
              )
          }
      }

    val trimColors =
      when (skinId) {
        1 -> // Obsidian Steel (#CBD5E1/#F59E0B gunmetal-gold bevels, zero cyan ice wings)
          intArrayOf(
            Color.parseColor("#E2E8F0"),
            Color.parseColor("#64748B"),
            Color.parseColor("#1E293B"),
            Color.parseColor("#F59E0B"),
          )
        2 -> // Sovereign Solar Gold (#FEF08A->#FACC15->#B45309 auric ribs)
          intArrayOf(
            Color.parseColor("#FEF08A"),
            Color.parseColor("#FACC15"),
            Color.parseColor("#B45309"),
            Color.parseColor("#F59E0B"),
          )
        3 -> // Rift Singularity Violet (#D946EF phase conduits)
          intArrayOf(
            Color.parseColor("#F5D0FE"),
            Color.parseColor("#D946EF"),
            Color.parseColor("#581C87"),
            Color.parseColor("#A855F7"),
          )
        4 -> // Crimson Forge Anodized (#FDA4AF/#EF4444 molten bevels)
          intArrayOf(
            Color.parseColor("#FDA4AF"),
            Color.parseColor("#EF4444"),
            Color.parseColor("#7F1D1D"),
            Color.parseColor("#F97316"),
          )
        5 -> // Brushed Titanium Stealth (#F1F5F9/#94A3B8/#D97706 titanium-bronze channels, zero cyan ice wings)
          intArrayOf(
            Color.parseColor("#F1F5F9"),
            Color.parseColor("#94A3B8"),
            Color.parseColor("#334155"),
            Color.parseColor("#D97706"),
          )
        else ->
          when (spec.id) {
            9 -> // Eclipse Amethyst-Magenta & Gold trim
              intArrayOf(
                Color.parseColor("#F472B6"),
                Color.parseColor("#EC4899"),
                Color.parseColor("#831843"),
                Color.parseColor("#A855F7"),
              )
            5 -> // Orion Crimson & Bronze-Gold trim (zero cyan ice wings)
              intArrayOf(
                Color.parseColor("#FCA5A5"),
                Color.parseColor("#DC2626"),
                Color.parseColor("#7F1D1D"),
                Color.parseColor("#F59E0B"),
              )
            3, 4, 6 -> // Imperial Gold & Amber trim
              intArrayOf(
                Color.parseColor("#FEF08A"),
                Color.parseColor("#F59E0B"),
                Color.parseColor("#92400E"),
                Color.parseColor("#FACC15"),
              )
            7, 8 -> // Valkyrie / Manta Burnished Bronze-Gold trim
              intArrayOf(
                Color.parseColor("#FDBA74"),
                Color.parseColor("#EA580C"),
                Color.parseColor("#7C2D12"),
                Color.parseColor("#F59E0B"),
              )
            else -> // Viper / Ricochet Amber-Gold & Titanium-Gold trim
              intArrayOf(
                Color.parseColor("#FDE68A"),
                Color.parseColor("#D97706"),
                Color.parseColor("#78350F"),
                Color.parseColor("#FBBF24"),
              )
          }
      }

    val scaleUnit = (r / 48f).coerceIn(0.65f, 3.0f)

    // Layer 1: Stepped Sub-Chassis Recessed Gunmetal Under-Plate (#050914 -> #0F172A) & Contact AO Crevices
    val underChassisShadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r * 0.85f,
            -r * 0.90f,
            r * 0.85f,
            r * 0.90f,
            intArrayOf(Color.parseColor("#0F172A"), Color.parseColor("#050914"), Color.parseColor("#02040A")),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val contactAoStrokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f * scaleUnit
        strokeJoin = Paint.Join.ROUND
        color = Color.argb(170, 3, 7, 18)
      }

    // Layer 2: Directional Top-Left Key-Light L=(-0.58, -0.62, 0.53) Anisotropic Metallic Armor & Trim
    val goldPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r * 0.82f,
            -r * 0.88f,
            r * 0.82f,
            r * 0.88f,
            trimColors,
            floatArrayOf(0f, 0.34f, 0.70f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val hullPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r * 0.72f,
            -r * 0.78f,
            r * 0.76f,
            r * 0.82f,
            hullColors,
            floatArrayOf(0.0f, 0.24f, 0.46f, 0.74f, 1.0f),
            Shader.TileMode.CLAMP,
          )
      }

    val upperPlatePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r * 0.62f,
            -r * 0.68f,
            r * 0.68f,
            r * 0.66f,
            intArrayOf(
              Color.parseColor("#F8FAFC"),
              hullColors[2],
              hullColors[1],
              Color.parseColor("#0A1222"),
            ),
            floatArrayOf(0f, 0.26f, 0.62f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val gunBarrelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#1E293B")
      }
    val gunBarrelStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * scaleUnit
        color = Color.parseColor("#94A3B8")
      }
    val muzzleGlowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = spec.accentColorHex
      }

    val readabilityOutlinePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.15f * scaleUnit
        strokeJoin = Paint.Join.ROUND
        color = if (isAllied) Color.parseColor("#CBD5E1") else Color.parseColor("#EF4444")
      }

    // Layer 2B: Razor-Sharp #F8FAFC Blinn-Phong Specular Bevel Catchlight along Leading Edges & Prow Chines
    val specularEdgePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.25f * scaleUnit
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        shader =
          LinearGradient(
            -r * 0.88f,
            -r * 0.94f,
            r * 0.72f,
            r * 0.76f,
            intArrayOf(
              Color.argb(235, 248, 250, 252),
              Color.argb(145, 226, 232, 240),
              Color.argb(18, 15, 23, 42),
            ),
            floatArrayOf(0f, 0.44f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    // Layer 3: Micro-Etched Dark Mechanical Panel Seams (#050811) & Luminous Skin-Specific Energy Veins
    val seamPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.05f * scaleUnit
        strokeCap = Paint.Cap.ROUND
        color = Color.parseColor("#050811")
      }
    val skinVeinColor =
      when (skinId) {
        1 -> Color.parseColor("#F59E0B")
        2 -> Color.parseColor("#FACC15")
        3 -> Color.parseColor("#D946EF")
        4 -> Color.parseColor("#FB7185")
        5 -> Color.parseColor("#CBD5E1")
        else -> Color.TRANSPARENT
      }
    val skinVeinPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.15f * scaleUnit
        strokeCap = Paint.Cap.ROUND
        color = skinVeinColor
      }

    val intakeVentPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#050811")
      }

    // Recessed Metallic Thruster Bells with Cool Inner Ion-Core Glow (ZERO Flame Plumes)
    val nozzleHousingPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r,
            -r * 0.4f,
            -r * 0.5f,
            r * 0.4f,
            intArrayOf(Color.parseColor("#334155"), Color.parseColor("#0F172A"), Color.parseColor("#030712")),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val nozzleRimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.15f * scaleUnit
        color = Color.parseColor("#94A3B8")
      }
    val plasmaExhaustCoreColor =
      if (isAllied) Color.parseColor("#38BDF8") else Color.parseColor("#FB923C")
    val plasmaExhaustOuterPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = plasmaExhaustCoreColor
      }
    val plasmaExhaustInnerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#E0F2FE")
      }

    // Layer 4: Multi-Stop Polarized Curved Glass Cockpit Canopy with Specular Sky-Glint Reflection
    val canopyPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            r * 0.25f,
            -r * 0.06f,
            r * 0.40f,
            intArrayOf(
              Color.parseColor("#E0F2FE"),
              Color.parseColor("#38BDF8"),
              Color.parseColor("#0369A1"),
              Color.parseColor("#082F49"),
              Color.parseColor("#030916"),
            ),
            floatArrayOf(0f, 0.22f, 0.52f, 0.80f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val canopyReflectionPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.25f * scaleUnit
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(242, 248, 250, 252)
      }

    fun drawRecessedExhaustNozzle(nx: Float, ny: Float, halfHeight: Float) {
      val bellCorner = 2.6f * scaleUnit
      c.drawRoundRect(
        nx - r * 0.14f,
        ny - halfHeight,
        nx + r * 0.10f,
        ny + halfHeight,
        bellCorner,
        bellCorner,
        nozzleHousingPaint,
      )
      c.drawRoundRect(
        nx - r * 0.14f,
        ny - halfHeight,
        nx + r * 0.10f,
        ny + halfHeight,
        bellCorner,
        bellCorner,
        nozzleRimPaint,
      )
      c.drawCircle(nx - r * 0.085f, ny, halfHeight * 0.78f, intakeVentPaint)
      c.drawCircle(nx - r * 0.08f, ny, halfHeight * 0.62f, plasmaExhaustOuterPaint)
      c.drawCircle(nx - r * 0.065f, ny, halfHeight * 0.32f, plasmaExhaustInnerPaint)
    }

    val goldWingPath = Path()
    val armorHullPath = Path()
    val upperDeckPath = Path()

    when (spec.id) {
      1 -> {
        // 1-Viper: Forward-swept obsidian/amber-gold twin railgun prongs & narrow V-cyan reactor spine
        drawRecessedExhaustNozzle(-r * 0.76f, -r * 0.20f, r * 0.11f)
        drawRecessedExhaustNozzle(-r * 0.76f, r * 0.20f, r * 0.11f)

        // Protruding twin hyper-velocity railgun barrels inside forward prongs
        c.drawRect(r * 0.30f, -r * 0.22f, r * 1.18f, -r * 0.12f, gunBarrelPaint)
        c.drawRect(r * 0.30f, -r * 0.22f, r * 1.18f, -r * 0.12f, gunBarrelStroke)
        c.drawRect(r * 0.30f, r * 0.12f, r * 1.18f, r * 0.22f, gunBarrelPaint)
        c.drawRect(r * 0.30f, r * 0.12f, r * 1.18f, r * 0.22f, gunBarrelStroke)
        c.drawCircle(r * 1.16f, -r * 0.17f, r * 0.05f, muzzleGlowPaint)
        c.drawCircle(r * 1.16f, r * 0.17f, r * 0.05f, muzzleGlowPaint)

        goldWingPath.apply {
          moveTo(r * 1.12f, -r * 0.26f)
          lineTo(r * 0.40f, -r * 0.32f)
          lineTo(r * 0.22f, -r * 0.98f)
          lineTo(-r * 0.38f, -r * 0.92f)
          lineTo(-r * 0.92f, -r * 0.56f)
          lineTo(-r * 0.72f, 0f)
          lineTo(-r * 0.92f, r * 0.56f)
          lineTo(-r * 0.38f, r * 0.92f)
          lineTo(r * 0.22f, r * 0.98f)
          lineTo(r * 0.40f, r * 0.32f)
          lineTo(r * 1.12f, r * 0.26f)
          lineTo(r * 0.35f, r * 0.08f)
          lineTo(r * 0.58f, 0f)
          lineTo(r * 0.35f, -r * 0.08f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 1.02f, -r * 0.22f)
          lineTo(r * 0.28f, -r * 0.28f)
          lineTo(r * 0.10f, -r * 0.82f)
          lineTo(-r * 0.34f, -r * 0.78f)
          lineTo(-r * 0.80f, -r * 0.44f)
          lineTo(-r * 0.60f, 0f)
          lineTo(-r * 0.80f, r * 0.44f)
          lineTo(-r * 0.34f, r * 0.78f)
          lineTo(r * 0.10f, r * 0.82f)
          lineTo(r * 0.28f, r * 0.28f)
          lineTo(r * 1.02f, r * 0.22f)
          lineTo(r * 0.24f, r * 0.08f)
          lineTo(r * 0.48f, 0f)
          lineTo(r * 0.24f, -r * 0.08f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.46f, 0f)
          lineTo(-r * 0.15f, -r * 0.32f)
          lineTo(-r * 0.62f, -r * 0.20f)
          lineTo(-r * 0.48f, 0f)
          lineTo(-r * 0.62f, r * 0.20f)
          lineTo(-r * 0.15f, r * 0.32f)
          close()
        }
      }

      2 -> {
        // 2-Ricochet: Titanium-Gold twin-forked deflection hull
        drawRecessedExhaustNozzle(-r * 0.76f, -r * 0.24f, r * 0.12f)
        drawRecessedExhaustNozzle(-r * 0.76f, r * 0.24f, r * 0.12f)

        c.drawRect(r * 0.10f, -r * 0.11f, r * 0.78f, r * 0.11f, gunBarrelPaint)
        c.drawRect(r * 0.10f, -r * 0.11f, r * 0.78f, r * 0.11f, gunBarrelStroke)
        c.drawCircle(r * 0.74f, 0f, r * 0.08f, muzzleGlowPaint)

        goldWingPath.apply {
          moveTo(r * 1.10f, -r * 0.36f)
          lineTo(r * 0.32f, -r * 0.16f)
          lineTo(r * 0.32f, r * 0.16f)
          lineTo(r * 1.10f, r * 0.36f)
          lineTo(r * 0.56f, r * 0.68f)
          lineTo(-r * 0.18f, r * 1.02f)
          lineTo(-r * 0.92f, r * 0.68f)
          lineTo(-r * 0.72f, 0f)
          lineTo(-r * 0.92f, -r * 0.68f)
          lineTo(-r * 0.18f, -r * 1.02f)
          lineTo(r * 0.56f, -r * 0.68f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 0.98f, -r * 0.30f)
          lineTo(r * 0.22f, -r * 0.14f)
          lineTo(r * 0.22f, r * 0.14f)
          lineTo(r * 0.98f, r * 0.30f)
          lineTo(r * 0.44f, r * 0.56f)
          lineTo(-r * 0.16f, r * 0.86f)
          lineTo(-r * 0.80f, r * 0.54f)
          lineTo(-r * 0.60f, 0f)
          lineTo(-r * 0.80f, -r * 0.54f)
          lineTo(-r * 0.16f, -r * 0.86f)
          lineTo(r * 0.44f, -r * 0.56f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.68f, -r * 0.24f)
          lineTo(r * 0.10f, -r * 0.48f)
          lineTo(-r * 0.58f, -r * 0.34f)
          lineTo(-r * 0.44f, 0f)
          lineTo(-r * 0.58f, r * 0.34f)
          lineTo(r * 0.10f, r * 0.48f)
          lineTo(r * 0.68f, r * 0.24f)
          lineTo(r * 0.12f, 0f)
          close()
        }
      }

      3 -> {
        // 3-Suppressor: Imperial Indigo/Gold swept crescent wings
        drawRecessedExhaustNozzle(-r * 0.68f, -r * 0.20f, r * 0.10f)
        drawRecessedExhaustNozzle(-r * 0.68f, r * 0.20f, r * 0.10f)

        for (offsetY in floatArrayOf(-0.62f, -0.32f, 0.32f, 0.62f)) {
          val bx = if (kotlin.math.abs(offsetY) > 0.45f) r * 0.56f else r * 0.78f
          c.drawRect(bx - r * 0.35f, offsetY * r - 2.5f, bx + r * 0.22f, offsetY * r + 2.5f, gunBarrelPaint)
          c.drawRect(bx - r * 0.35f, offsetY * r - 2.5f, bx + r * 0.22f, offsetY * r + 2.5f, gunBarrelStroke)
          c.drawCircle(bx + r * 0.22f, offsetY * r, 3.2f, muzzleGlowPaint)
        }

        goldWingPath.apply {
          moveTo(r * 1.10f, 0f)
          cubicTo(r * 0.85f, -r * 0.55f, r * 0.30f, -r * 1.08f, -r * 0.72f, -r * 0.96f)
          cubicTo(-r * 0.32f, -r * 0.58f, -r * 0.30f, -r * 0.25f, -r * 0.82f, 0f)
          cubicTo(-r * 0.30f, r * 0.25f, -r * 0.32f, r * 0.58f, -r * 0.72f, r * 0.96f)
          cubicTo(r * 0.30f, r * 1.08f, r * 0.85f, r * 0.55f, r * 1.10f, 0f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 0.95f, 0f)
          cubicTo(r * 0.72f, -r * 0.46f, r * 0.22f, -r * 0.92f, -r * 0.58f, -r * 0.82f)
          cubicTo(-r * 0.22f, -r * 0.48f, -r * 0.22f, -r * 0.20f, -r * 0.68f, 0f)
          cubicTo(-r * 0.22f, r * 0.20f, -r * 0.22f, r * 0.48f, -r * 0.58f, r * 0.82f)
          cubicTo(r * 0.22f, r * 0.92f, r * 0.72f, r * 0.46f, r * 0.95f, 0f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.66f, 0f)
          lineTo(r * 0.08f, -r * 0.52f)
          lineTo(-r * 0.42f, -r * 0.32f)
          lineTo(-r * 0.28f, 0f)
          lineTo(-r * 0.42f, r * 0.32f)
          lineTo(r * 0.08f, r * 0.52f)
          close()
        }
      }

      4 -> {
        // 4-Goliath: Heavy Dreadnought bastion armor with stepped shoulder plates
        drawRecessedExhaustNozzle(-r * 0.88f, -r * 0.44f, r * 0.13f)
        drawRecessedExhaustNozzle(-r * 0.84f, 0f, r * 0.15f)
        drawRecessedExhaustNozzle(-r * 0.88f, r * 0.44f, r * 0.13f)

        c.drawRect(r * 0.40f, -r * 0.46f, r * 1.14f, -r * 0.32f, gunBarrelPaint)
        c.drawRect(r * 0.40f, -r * 0.46f, r * 1.14f, -r * 0.32f, gunBarrelStroke)
        c.drawRect(r * 0.40f, r * 0.32f, r * 1.14f, r * 0.46f, gunBarrelPaint)
        c.drawRect(r * 0.40f, r * 0.32f, r * 1.14f, r * 0.46f, gunBarrelStroke)
        c.drawRect(r * 0.50f, -r * 0.16f, r * 1.08f, r * 0.16f, gunBarrelPaint)
        c.drawRect(r * 0.50f, -r * 0.16f, r * 1.08f, r * 0.16f, gunBarrelStroke)
        c.drawCircle(r * 1.04f, 0f, r * 0.10f, muzzleGlowPaint)

        goldWingPath.apply {
          moveTo(r * 0.98f, -r * 0.26f)
          lineTo(r * 0.68f, -r * 0.68f)
          lineTo(r * 0.42f, -r * 1.04f)
          lineTo(-r * 0.56f, -r * 1.04f)
          lineTo(-r * 0.98f, -r * 0.76f)
          lineTo(-r * 0.98f, -r * 0.28f)
          lineTo(-r * 0.82f, 0f)
          lineTo(-r * 0.98f, r * 0.28f)
          lineTo(-r * 0.98f, r * 0.76f)
          lineTo(-r * 0.56f, r * 1.04f)
          lineTo(r * 0.42f, r * 1.04f)
          lineTo(r * 0.68f, r * 0.68f)
          lineTo(r * 0.98f, r * 0.26f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 0.86f, -r * 0.22f)
          lineTo(r * 0.56f, -r * 0.56f)
          lineTo(r * 0.32f, -r * 0.88f)
          lineTo(-r * 0.48f, -r * 0.88f)
          lineTo(-r * 0.84f, -r * 0.64f)
          lineTo(-r * 0.72f, 0f)
          lineTo(-r * 0.84f, r * 0.64f)
          lineTo(-r * 0.48f, r * 0.88f)
          lineTo(r * 0.32f, r * 0.88f)
          lineTo(r * 0.56f, r * 0.56f)
          lineTo(r * 0.86f, r * 0.22f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.62f, -r * 0.20f)
          lineTo(r * 0.20f, -r * 0.62f)
          lineTo(-r * 0.58f, -r * 0.58f)
          lineTo(-r * 0.58f, r * 0.58f)
          lineTo(r * 0.20f, r * 0.62f)
          lineTo(r * 0.62f, r * 0.20f)
          close()
        }
      }

      5 -> {
        // 5-Twinfang: Predatory bio-cyan twin-boom manta frame
        drawRecessedExhaustNozzle(-r * 0.78f, -r * 0.26f, r * 0.11f)
        drawRecessedExhaustNozzle(-r * 0.78f, r * 0.26f, r * 0.11f)

        c.drawCircle(r * 0.74f, 0f, r * 0.08f, muzzleGlowPaint)
        c.drawCircle(r * 1.06f, -r * 0.42f, r * 0.06f, muzzleGlowPaint)
        c.drawCircle(r * 1.06f, r * 0.42f, r * 0.06f, muzzleGlowPaint)

        goldWingPath.apply {
          moveTo(r * 1.16f, -r * 0.42f)
          lineTo(r * 0.28f, -r * 0.18f)
          lineTo(r * 0.68f, 0f)
          lineTo(r * 0.28f, r * 0.18f)
          lineTo(r * 1.16f, r * 0.42f)
          lineTo(r * 0.45f, r * 0.74f)
          lineTo(-r * 0.28f, r * 1.06f)
          lineTo(-r * 0.94f, r * 0.54f)
          lineTo(-r * 0.62f, 0f)
          lineTo(-r * 0.94f, -r * 0.54f)
          lineTo(-r * 0.28f, -r * 1.06f)
          lineTo(r * 0.45f, -r * 0.74f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 0.96f, -r * 0.36f)
          lineTo(r * 0.16f, -r * 0.14f)
          lineTo(r * 0.52f, 0f)
          lineTo(r * 0.16f, r * 0.14f)
          lineTo(r * 0.96f, r * 0.36f)
          lineTo(r * 0.36f, r * 0.62f)
          lineTo(-r * 0.24f, r * 0.88f)
          lineTo(-r * 0.80f, r * 0.42f)
          lineTo(-r * 0.50f, 0f)
          lineTo(-r * 0.80f, -r * 0.42f)
          lineTo(-r * 0.24f, -r * 0.88f)
          lineTo(r * 0.36f, -r * 0.62f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.40f, 0f)
          lineTo(-r * 0.12f, -r * 0.54f)
          lineTo(-r * 0.56f, -r * 0.28f)
          lineTo(-r * 0.38f, 0f)
          lineTo(-r * 0.56f, r * 0.28f)
          lineTo(-r * 0.12f, r * 0.54f)
          close()
        }
      }

      6 -> {
        // 6-Disruptor: Wide stingray hydrofoil with gold EMP arc emitters
        drawRecessedExhaustNozzle(-r * 0.60f, -r * 0.28f, r * 0.10f)
        drawRecessedExhaustNozzle(-r * 0.60f, r * 0.28f, r * 0.10f)

        c.drawRect(r * 0.55f, -r * 0.28f, r * 1.16f, -r * 0.18f, goldPaint)
        c.drawRect(r * 0.55f, r * 0.18f, r * 1.16f, r * 0.28f, goldPaint)
        c.drawCircle(r * 1.14f, -r * 0.23f, r * 0.06f, muzzleGlowPaint)
        c.drawCircle(r * 1.14f, r * 0.23f, r * 0.06f, muzzleGlowPaint)

        goldWingPath.apply {
          moveTo(r * 1.06f, 0f)
          cubicTo(r * 0.72f, -r * 0.36f, r * 0.35f, -r * 1.12f, -r * 0.26f, -r * 1.06f)
          cubicTo(-r * 0.68f, -r * 0.92f, -r * 0.60f, -r * 0.36f, -r * 0.42f, -r * 0.18f)
          lineTo(-r * 1.12f, 0f)
          lineTo(-r * 0.42f, r * 0.18f)
          cubicTo(-r * 0.60f, r * 0.36f, -r * 0.68f, r * 0.92f, -r * 0.26f, r * 1.06f)
          cubicTo(r * 0.35f, r * 1.12f, r * 0.72f, r * 0.36f, r * 1.06f, 0f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 0.92f, 0f)
          cubicTo(r * 0.62f, -r * 0.30f, r * 0.28f, -r * 0.96f, -r * 0.22f, -r * 0.90f)
          cubicTo(-r * 0.56f, -r * 0.76f, -r * 0.48f, -r * 0.30f, -r * 0.34f, -r * 0.14f)
          lineTo(-r * 0.94f, 0f)
          lineTo(-r * 0.34f, r * 0.14f)
          cubicTo(-r * 0.48f, r * 0.30f, -r * 0.56f, r * 0.76f, -r * 0.22f, r * 0.90f)
          cubicTo(r * 0.28f, r * 0.96f, r * 0.62f, r * 0.30f, r * 0.92f, 0f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.68f, 0f)
          lineTo(r * 0.06f, -r * 0.56f)
          lineTo(-r * 0.38f, -r * 0.38f)
          lineTo(-r * 0.56f, 0f)
          lineTo(-r * 0.38f, r * 0.38f)
          lineTo(r * 0.06f, r * 0.56f)
          close()
        }
      }

      7 -> {
        // 7-Valkyrie: Aggressive X-wing interceptor with outboard thruster pods
        drawRecessedExhaustNozzle(-r * 0.94f, -r * 0.54f, r * 0.12f)
        drawRecessedExhaustNozzle(-r * 0.94f, r * 0.54f, r * 0.12f)
        drawRecessedExhaustNozzle(-r * 0.80f, 0f, r * 0.10f)

        c.drawRect(r * 0.45f, -r * 0.24f, r * 1.16f, -r * 0.12f, gunBarrelPaint)
        c.drawRect(r * 0.45f, -r * 0.24f, r * 1.16f, -r * 0.12f, gunBarrelStroke)
        c.drawRect(r * 0.45f, r * 0.12f, r * 1.16f, r * 0.24f, gunBarrelPaint)
        c.drawRect(r * 0.45f, r * 0.12f, r * 1.16f, r * 0.24f, gunBarrelStroke)

        c.drawRect(-r * 0.98f, -r * 0.64f, -r * 0.38f, -r * 0.44f, goldPaint)
        c.drawRect(-r * 0.98f, -r * 0.64f, -r * 0.38f, -r * 0.44f, gunBarrelStroke)
        c.drawRect(-r * 0.98f, r * 0.44f, -r * 0.38f, r * 0.64f, goldPaint)
        c.drawRect(-r * 0.98f, r * 0.44f, -r * 0.38f, r * 0.64f, gunBarrelStroke)

        goldWingPath.apply {
          moveTo(r * 1.06f, 0f)
          lineTo(r * 0.42f, -r * 0.22f)
          lineTo(r * 0.72f, -r * 1.02f)
          lineTo(r * 0.32f, -r * 1.04f)
          lineTo(-r * 0.08f, -r * 0.40f)
          lineTo(-r * 0.68f, -r * 1.02f)
          lineTo(-r * 0.98f, -r * 0.86f)
          lineTo(-r * 0.56f, -r * 0.22f)
          lineTo(-r * 0.90f, 0f)
          lineTo(-r * 0.56f, r * 0.22f)
          lineTo(-r * 0.98f, r * 0.86f)
          lineTo(-r * 0.68f, r * 1.02f)
          lineTo(-r * 0.08f, r * 0.40f)
          lineTo(r * 0.32f, r * 1.04f)
          lineTo(r * 0.72f, r * 1.02f)
          lineTo(r * 0.42f, r * 0.22f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 0.92f, 0f)
          lineTo(r * 0.34f, -r * 0.18f)
          lineTo(r * 0.58f, -r * 0.88f)
          lineTo(r * 0.28f, -r * 0.90f)
          lineTo(-r * 0.08f, -r * 0.32f)
          lineTo(-r * 0.60f, -r * 0.88f)
          lineTo(-r * 0.84f, -r * 0.74f)
          lineTo(-r * 0.46f, -r * 0.18f)
          lineTo(-r * 0.76f, 0f)
          lineTo(-r * 0.46f, r * 0.18f)
          lineTo(-r * 0.84f, r * 0.74f)
          lineTo(-r * 0.60f, r * 0.88f)
          lineTo(-r * 0.08f, r * 0.32f)
          lineTo(r * 0.28f, r * 0.90f)
          lineTo(r * 0.58f, r * 0.88f)
          lineTo(r * 0.34f, r * 0.18f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.64f, 0f)
          lineTo(r * 0.04f, -r * 0.28f)
          lineTo(-r * 0.56f, -r * 0.22f)
          lineTo(-r * 0.42f, 0f)
          lineTo(-r * 0.56f, r * 0.22f)
          lineTo(r * 0.04f, r * 0.28f)
          close()
        }
      }

      8 -> {
        // 8-Manta: Armored mandible pincer hull
        drawRecessedExhaustNozzle(-r * 0.82f, -r * 0.42f, r * 0.12f)
        drawRecessedExhaustNozzle(-r * 0.82f, r * 0.42f, r * 0.12f)

        c.drawRect(r * 0.32f, -r * 0.26f, r * 0.98f, -r * 0.14f, gunBarrelPaint)
        c.drawRect(r * 0.32f, -r * 0.26f, r * 0.98f, -r * 0.14f, gunBarrelStroke)
        c.drawRect(r * 0.32f, r * 0.14f, r * 0.98f, r * 0.26f, gunBarrelPaint)
        c.drawRect(r * 0.32f, r * 0.14f, r * 0.98f, r * 0.26f, gunBarrelStroke)
        c.drawCircle(-r * 0.72f, 0f, r * 0.18f, gunBarrelPaint)
        c.drawCircle(-r * 0.72f, 0f, r * 0.18f, gunBarrelStroke)

        goldWingPath.apply {
          moveTo(r * 1.12f, -r * 0.32f)
          lineTo(r * 0.78f, -r * 0.68f)
          lineTo(r * 0.28f, -r * 0.36f)
          lineTo(r * 0.28f, r * 0.36f)
          lineTo(r * 0.78f, r * 0.68f)
          lineTo(r * 1.12f, r * 0.32f)
          lineTo(r * 0.62f, r * 0.92f)
          lineTo(-r * 0.12f, r * 1.06f)
          lineTo(-r * 0.94f, r * 0.74f)
          lineTo(-r * 0.74f, r * 0.24f)
          lineTo(-r * 0.74f, -r * 0.24f)
          lineTo(-r * 0.94f, -r * 0.74f)
          lineTo(-r * 0.12f, -r * 1.06f)
          lineTo(r * 0.62f, -r * 0.92f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 0.94f, -r * 0.32f)
          lineTo(r * 0.64f, -r * 0.56f)
          lineTo(r * 0.18f, -r * 0.28f)
          lineTo(r * 0.18f, r * 0.28f)
          lineTo(r * 0.64f, r * 0.56f)
          lineTo(r * 0.94f, r * 0.32f)
          lineTo(r * 0.48f, r * 0.78f)
          lineTo(-r * 0.10f, r * 0.90f)
          lineTo(-r * 0.80f, r * 0.60f)
          lineTo(-r * 0.62f, 0f)
          lineTo(-r * 0.80f, -r * 0.60f)
          lineTo(-r * 0.10f, -r * 0.90f)
          lineTo(r * 0.48f, -r * 0.78f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.44f, -r * 0.42f)
          lineTo(-r * 0.08f, -r * 0.64f)
          lineTo(-r * 0.58f, -r * 0.38f)
          lineTo(-r * 0.48f, r * 0.38f)
          lineTo(-r * 0.08f, r * 0.64f)
          lineTo(r * 0.44f, r * 0.42f)
          lineTo(r * 0.12f, 0f)
          close()
        }
      }

      else -> {
        // 9-Eclipse: Amethyst/Magenta twin-ring gravimetric interdictor cruiser
        drawRecessedExhaustNozzle(-r * 0.82f, -r * 0.28f, r * 0.12f)
        drawRecessedExhaustNozzle(-r * 0.82f, r * 0.28f, r * 0.12f)

        c.drawRect(r * 0.36f, -r * 0.30f, r * 1.12f, -r * 0.18f, gunBarrelPaint)
        c.drawRect(r * 0.36f, -r * 0.30f, r * 1.12f, -r * 0.18f, gunBarrelStroke)
        c.drawRect(r * 0.36f, r * 0.18f, r * 1.12f, r * 0.30f, gunBarrelPaint)
        c.drawRect(r * 0.36f, r * 0.18f, r * 1.12f, r * 0.30f, gunBarrelStroke)
        c.drawCircle(r * 1.08f, -r * 0.24f, r * 0.06f, muzzleGlowPaint)
        c.drawCircle(r * 1.08f, r * 0.24f, r * 0.06f, muzzleGlowPaint)

        goldWingPath.apply {
          moveTo(r * 1.10f, -r * 0.34f)
          lineTo(r * 0.64f, -r * 0.78f)
          lineTo(r * 0.08f, -r * 1.04f)
          lineTo(-r * 0.56f, -r * 0.96f)
          lineTo(-r * 0.96f, -r * 0.56f)
          lineTo(-r * 0.78f, 0f)
          lineTo(-r * 0.96f, r * 0.56f)
          lineTo(-r * 0.56f, r * 0.96f)
          lineTo(r * 0.08f, r * 1.04f)
          lineTo(r * 0.64f, r * 0.78f)
          lineTo(r * 1.10f, r * 0.34f)
          lineTo(r * 0.42f, r * 0.18f)
          lineTo(r * 0.42f, -r * 0.18f)
          close()
        }
        armorHullPath.apply {
          moveTo(r * 0.96f, -r * 0.28f)
          lineTo(r * 0.52f, -r * 0.66f)
          lineTo(r * 0.04f, -r * 0.90f)
          lineTo(-r * 0.48f, -r * 0.82f)
          lineTo(-r * 0.82f, -r * 0.46f)
          lineTo(-r * 0.64f, 0f)
          lineTo(-r * 0.82f, r * 0.46f)
          lineTo(-r * 0.48f, r * 0.82f)
          lineTo(r * 0.04f, r * 0.90f)
          lineTo(r * 0.52f, r * 0.66f)
          lineTo(r * 0.96f, r * 0.28f)
          lineTo(r * 0.30f, r * 0.14f)
          lineTo(r * 0.30f, -r * 0.14f)
          close()
        }
        upperDeckPath.apply {
          moveTo(r * 0.58f, -r * 0.22f)
          lineTo(r * 0.06f, -r * 0.58f)
          lineTo(-r * 0.52f, -r * 0.42f)
          lineTo(-r * 0.44f, 0f)
          lineTo(-r * 0.52f, r * 0.42f)
          lineTo(r * 0.06f, r * 0.58f)
          lineTo(r * 0.58f, r * 0.22f)
          lineTo(r * 0.18f, 0f)
          close()
        }
      }
    }

    // Layer 1: Stepped Sub-Chassis Under-Plates (#050914 -> #0F172A) & Contact AO Depth Thickness
    c.save()
    c.translate(2.1f * scaleUnit, 2.3f * scaleUnit)
    c.drawPath(goldWingPath, underChassisShadowPaint)
    c.drawPath(armorHullPath, underChassisShadowPaint)
    c.restore()

    // Layer 2A: Outer Faction Trim + Team Readability Outline + Contact AO Under-Seam
    c.drawPath(goldWingPath, goldPaint)
    c.drawPath(goldWingPath, readabilityOutlinePaint)
    c.drawPath(armorHullPath, contactAoStrokePaint)

    // Layer 2B: Primary Anisotropic 2.5D Metallic Armor Hull + Razor-Sharp Blinn-Phong Specular Bevel
    c.drawPath(armorHullPath, hullPaint)
    c.drawPath(armorHullPath, seamPaint)
    c.drawPath(armorHullPath, specularEdgePaint)

    // Layer 3: Contact AO Shelf + Elevated Superstructure Deck + Micro-Etched Seams + Skin Conduits
    c.save()
    c.translate(1.25f * scaleUnit, 1.45f * scaleUnit)
    c.drawPath(upperDeckPath, contactAoStrokePaint)
    c.restore()
    c.drawPath(upperDeckPath, upperPlatePaint)
    c.drawPath(upperDeckPath, seamPaint)
    c.drawPath(upperDeckPath, specularEdgePaint)
    c.drawLine(-r * 0.58f, -r * 0.40f, r * 0.42f, -r * 0.15f, seamPaint)
    c.drawLine(-r * 0.58f, r * 0.40f, r * 0.42f, r * 0.15f, seamPaint)
    c.drawLine(-r * 0.24f, -r * 0.64f, r * 0.14f, -r * 0.30f, seamPaint)
    c.drawLine(-r * 0.24f, r * 0.64f, r * 0.14f, r * 0.30f, seamPaint)

    // Luminous Skin-Specific Energy Veins & Conduits (Skins 1..5)
    if (skinId in 1..5) {
      c.drawLine(-r * 0.52f, -r * 0.36f, r * 0.36f, -r * 0.14f, skinVeinPaint)
      c.drawLine(-r * 0.52f, r * 0.36f, r * 0.36f, r * 0.14f, skinVeinPaint)
      c.drawLine(-r * 0.20f, -r * 0.58f, r * 0.12f, -r * 0.28f, skinVeinPaint)
      c.drawLine(-r * 0.20f, r * 0.58f, r * 0.12f, r * 0.28f, skinVeinPaint)
    }

    // Recessed forward intake vents on port and starboard shoulders
    c.drawRect(-r * 0.18f, -r * 0.46f, r * 0.06f, -r * 0.36f, intakeVentPaint)
    c.drawRect(-r * 0.18f, r * 0.36f, r * 0.06f, r * 0.46f, intakeVentPaint)

    // Ship-specific accent details (Disruptor EMP coils, Eclipse twin singularity rings, Goliath bastion rivets)
    if (spec.id == 6) {
      val empCoilPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          color = Color.parseColor("#B388FF")
        }
      c.drawCircle(-r * 0.06f, -r * 0.56f, r * 0.11f, empCoilPaint)
      c.drawCircle(-r * 0.06f, r * 0.56f, r * 0.11f, empCoilPaint)
      c.drawCircle(-r * 0.06f, -r * 0.56f, r * 0.11f, specularEdgePaint)
      c.drawCircle(-r * 0.06f, r * 0.56f, r * 0.11f, specularEdgePaint)
    } else if (spec.id == 9) {
      val ringMagentaPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = 2.2f * scaleUnit
          color = Color.parseColor("#EC4899")
        }
      val ringCyanPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = 1.65f * scaleUnit
          color = Color.parseColor("#00F5D4")
        }
      c.drawCircle(-r * 0.06f, 0f, r * 0.46f, ringMagentaPaint)
      c.drawCircle(-r * 0.06f, 0f, r * 0.30f, ringCyanPaint)
    } else if (spec.id == 4) {
      // Goliath stepped shoulder plates & armor bevel bars
      c.drawLine(-r * 0.38f, -r * 0.72f, r * 0.28f, -r * 0.72f, specularEdgePaint)
      c.drawLine(-r * 0.38f, r * 0.72f, r * 0.28f, r * 0.72f, specularEdgePaint)
      c.drawLine(-r * 0.46f, -r * 0.52f, r * 0.18f, -r * 0.52f, seamPaint)
      c.drawLine(-r * 0.46f, r * 0.52f, r * 0.18f, r * 0.52f, seamPaint)
    }

    // Layer 4A: Multi-Stop Polarized Curved Glass Cockpit Canopy + Dual Sky-Glint Reflection Arcs
    val canopyPath =
      Path().apply {
        moveTo(r * 0.58f, 0f)
        lineTo(r * 0.18f, -r * 0.18f)
        lineTo(-r * 0.08f, 0f)
        lineTo(r * 0.18f, r * 0.18f)
        close()
      }
    c.drawPath(canopyPath, contactAoStrokePaint)
    c.drawPath(canopyPath, canopyPaint)
    c.drawPath(canopyPath, seamPaint)
    // Facet frame lines + dual curved polarized sky-glint highlights
    c.drawLine(r * 0.18f, -r * 0.18f, r * 0.18f, r * 0.18f, seamPaint)
    c.drawLine(r * 0.44f, -r * 0.04f, r * 0.16f, -r * 0.12f, canopyReflectionPaint)
    c.drawLine(r * 0.30f, -r * 0.01f, r * 0.10f, -r * 0.06f, specularEdgePaint)

    // Layer 4B: Signature V-Shaped Electric-Cyan Reactor Core (with Twin-Cell variant for Goliath, Twinfang, Manta, Eclipse)
    val cyanGlowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = if (spec.id == 9) Color.parseColor("#00F5D4") else Color.parseColor("#38BDF8")
      }
    val whiteCorePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
      }

    val vCoreOuter =
      Path().apply {
        moveTo(r * 0.36f, 0f)
        lineTo(-r * 0.32f, -r * 0.36f)
        lineTo(-r * 0.12f, 0f)
        lineTo(-r * 0.32f, r * 0.36f)
        close()
      }
    c.drawPath(vCoreOuter, cyanGlowPaint)

    val vCoreInner =
      Path().apply {
        moveTo(r * 0.22f, 0f)
        lineTo(-r * 0.22f, -r * 0.20f)
        lineTo(-r * 0.06f, 0f)
        lineTo(-r * 0.22f, r * 0.20f)
        close()
      }
    c.drawPath(vCoreInner, whiteCorePaint)

    if (spec.id == 4 || spec.id == 5 || spec.id == 8 || spec.id == 9) {
      c.drawCircle(-r * 0.42f, -r * 0.16f, r * 0.07f, cyanGlowPaint)
      c.drawCircle(-r * 0.42f, r * 0.16f, r * 0.07f, cyanGlowPaint)
      c.drawCircle(-r * 0.42f, -r * 0.16f, r * 0.035f, whiteCorePaint)
      c.drawCircle(-r * 0.42f, r * 0.16f, r * 0.035f, whiteCorePaint)
    }

    c.restore()
  }

  /**
   * AAA 128x128 3D Multi-Layered Modular Ship Renderer for Ship #10 (Rift Frame):
   * - Renders from the CustomHullVisualRecipe with 4-layer depth shadow, recessed plasma nozzles,
   *   5-stop metallic armor shader, recessed mechanical seams, and faceted 3D glass canopy.
   */
  fun drawCustomModularShipOnCanvas(
    c: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    recipe: CustomHullVisualRecipe,
    isAllied: Boolean = true,
    hullTrimStyle: Int = activeHullTrimStyle,
  ) {
    c.save()
    c.translate(cx, cy)

    val safePrimaryHex = CustomHullVisualRecipe.ensureMinLuminanceHex(recipe.primaryHex, 0.32f)
    val safeTrimHex = CustomHullVisualRecipe.ensureMinLuminanceHex(recipe.trimHex, 0.45f)
    val safeCoreHex = CustomHullVisualRecipe.ensureMinLuminanceHex(recipe.coreGlowHex, 0.55f)

    val baseHullInt = Color.parseColor(safePrimaryHex)
    val trimInt = Color.parseColor(safeTrimHex)
    val coreInt = Color.parseColor(safeCoreHex)

    fun scaleColor(color: Int, factor: Float): Int {
      val red = (Color.red(color) * factor).toInt().coerceIn(14, 255)
      val green = (Color.green(color) * factor).toInt().coerceIn(16, 255)
      val blue = (Color.blue(color) * factor).toInt().coerceIn(22, 255)
      return Color.rgb(red, green, blue)
    }

    val skinId = hullTrimStyle.coerceIn(0, 5)

    // 5-Stop Metallic Shader anchored with Ship Skins 1..5 or custom recipe palette
    val hullColors =
      when (skinId) {
        1 ->
          intArrayOf(
            Color.parseColor("#060B14"),
            Color.parseColor("#0F172A"),
            Color.parseColor("#64748B"),
            Color.parseColor("#1E293B"),
            Color.parseColor("#060B14"),
          )
        2 ->
          intArrayOf(
            Color.parseColor("#1C1408"),
            Color.parseColor("#78350F"),
            Color.parseColor("#FEF08A"),
            Color.parseColor("#B45309"),
            Color.parseColor("#1C1408"),
          )
        3 ->
          intArrayOf(
            Color.parseColor("#120826"),
            Color.parseColor("#3B0764"),
            Color.parseColor("#E9D5FF"),
            Color.parseColor("#4C1D95"),
            Color.parseColor("#1E1038"),
          )
        4 ->
          intArrayOf(
            Color.parseColor("#2A0A12"),
            Color.parseColor("#7F1D1D"),
            Color.parseColor("#FDA4AF"),
            Color.parseColor("#991B1B"),
            Color.parseColor("#2A0A12"),
          )
        5 ->
          intArrayOf(
            Color.parseColor("#1E293B"),
            Color.parseColor("#64748B"),
            Color.parseColor("#F1F5F9"),
            Color.parseColor("#94A3B8"),
            Color.parseColor("#1E293B"),
          )
        else ->
          intArrayOf(
            Color.parseColor("#0F172A"),
            scaleColor(baseHullInt, 0.90f),
            Color.parseColor("#CBD5E1"),
            scaleColor(baseHullInt, 0.95f),
            Color.parseColor("#0F172A"),
          )
      }

    val trimColors =
      when (skinId) {
        1 ->
          intArrayOf(
            Color.parseColor("#E2E8F0"),
            Color.parseColor("#64748B"),
            Color.parseColor("#1E293B"),
            Color.parseColor("#F59E0B"),
          )
        2 ->
          intArrayOf(
            Color.parseColor("#FEF08A"),
            Color.parseColor("#FACC15"),
            Color.parseColor("#B45309"),
            Color.parseColor("#F59E0B"),
          )
        3 ->
          intArrayOf(
            Color.parseColor("#F5D0FE"),
            Color.parseColor("#D946EF"),
            Color.parseColor("#581C87"),
            Color.parseColor("#A855F7"),
          )
        4 ->
          intArrayOf(
            Color.parseColor("#FDA4AF"),
            Color.parseColor("#EF4444"),
            Color.parseColor("#7F1D1D"),
            Color.parseColor("#F97316"),
          )
        5 ->
          intArrayOf(
            Color.parseColor("#F1F5F9"),
            Color.parseColor("#94A3B8"),
            Color.parseColor("#334155"),
            Color.parseColor("#D97706"),
          )
        else ->
          intArrayOf(
            scaleColor(trimInt, 1.30f),
            trimInt,
            scaleColor(trimInt, 0.62f),
            scaleColor(trimInt, 1.15f),
          )
      }

    val scaleUnit = (r / 48f).coerceIn(0.65f, 3.0f)

    // Layer 1: Stepped Sub-Chassis Under-Plates (#050914 -> #0F172A) & Contact AO Crevices
    val underChassisShadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r * 0.85f,
            -r * 0.90f,
            r * 0.85f,
            r * 0.90f,
            intArrayOf(Color.parseColor("#0F172A"), Color.parseColor("#050914"), Color.parseColor("#02040A")),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val contactAoStrokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f * scaleUnit
        strokeJoin = Paint.Join.ROUND
        color = Color.argb(170, 3, 7, 18)
      }

    // Layer 2: Directional Key-Light L=(-0.58, -0.62, 0.53) Anisotropic Metallic Armor & Trim
    val trimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r * 0.82f,
            -r * 0.88f,
            r * 0.82f,
            r * 0.88f,
            trimColors,
            floatArrayOf(0f, 0.34f, 0.70f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val hullPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r * 0.72f,
            -r * 0.78f,
            r * 0.76f,
            r * 0.82f,
            hullColors,
            floatArrayOf(0f, 0.24f, 0.46f, 0.74f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val upperPlatePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            -r * 0.62f,
            -r * 0.68f,
            r * 0.68f,
            r * 0.66f,
            intArrayOf(Color.parseColor("#F8FAFC"), hullColors[2], hullColors[1], Color.parseColor("#0A1222")),
            floatArrayOf(0f, 0.26f, 0.62f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val readabilityOutlinePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * scaleUnit
        strokeJoin = Paint.Join.ROUND
        color = if (isAllied) Color.parseColor("#CBD5E1") else Color.parseColor("#EF4444")
      }

    val specularEdgePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.25f * scaleUnit
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        shader =
          LinearGradient(
            -r * 0.88f,
            -r * 0.94f,
            r * 0.72f,
            r * 0.76f,
            intArrayOf(
              Color.argb(235, 248, 250, 252),
              Color.argb(145, 226, 232, 240),
              Color.argb(18, 15, 23, 42),
            ),
            floatArrayOf(0f, 0.44f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val seamPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.05f * scaleUnit
        strokeCap = Paint.Cap.ROUND
        color = Color.parseColor("#050811")
      }
    val skinVeinColor =
      when (skinId) {
        1 -> Color.parseColor("#F59E0B")
        2 -> Color.parseColor("#FACC15")
        3 -> Color.parseColor("#D946EF")
        4 -> Color.parseColor("#FB7185")
        5 -> Color.parseColor("#CBD5E1")
        else -> Color.TRANSPARENT
      }
    val skinVeinPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.15f * scaleUnit
        strokeCap = Paint.Cap.ROUND
        color = skinVeinColor
      }

    val gunBarrelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#1E293B")
      }
    val gunBarrelStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.25f * scaleUnit
        color = Color.parseColor("#94A3B8")
      }
    val coreGlowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = if (skinId in 1..5) skinVeinColor else coreInt
      }
    val whiteCorePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
      }

    val plasmaExhaustColor =
      if (isAllied) Color.parseColor("#38BDF8") else Color.parseColor("#FB923C")
    val plasmaExhaustPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = plasmaExhaustColor
      }

    val canopyPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            r * 0.25f,
            -r * 0.06f,
            r * 0.38f,
            intArrayOf(
              Color.parseColor("#E0F2FE"),
              Color.parseColor("#38BDF8"),
              Color.parseColor("#0369A1"),
              Color.parseColor("#082F49"),
              Color.parseColor("#030916"),
            ),
            floatArrayOf(0f, 0.22f, 0.52f, 0.80f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val canopyReflectionPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.25f * scaleUnit
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(242, 248, 250, 252)
      }

    val sweep = recipe.wingSweep.coerceIn(0.68f, 1.08f)

    // 1. Recessed Engine Housing Pods + Focused Inner Plasma Cores
    when (recipe.engineStyle) {
      "QUAD_NOVA" -> {
        for (ey in floatArrayOf(-0.62f, -0.34f, 0.34f, 0.62f)) {
          c.drawRect(-r * 0.96f, ey * r - r * 0.08f, -r * 0.45f, ey * r + r * 0.08f, trimPaint)
          c.drawRect(-r * 0.96f, ey * r - r * 0.08f, -r * 0.45f, ey * r + r * 0.08f, gunBarrelStroke)
          c.drawCircle(-r * 0.92f, ey * r, r * 0.06f, plasmaExhaustPaint)
          c.drawCircle(-r * 0.90f, ey * r, r * 0.03f, whiteCorePaint)
        }
      }
      "HEAVY_THRUSTER" -> {
        c.drawRect(-r * 1.00f, -r * 0.56f, -r * 0.42f, -r * 0.24f, trimPaint)
        c.drawRect(-r * 1.00f, r * 0.24f, -r * 0.42f, r * 0.56f, trimPaint)
        c.drawRect(-r * 1.00f, -r * 0.56f, -r * 0.42f, -r * 0.24f, gunBarrelStroke)
        c.drawRect(-r * 1.00f, r * 0.24f, -r * 0.42f, r * 0.56f, gunBarrelStroke)
        c.drawCircle(-r * 0.94f, -r * 0.40f, r * 0.10f, plasmaExhaustPaint)
        c.drawCircle(-r * 0.94f, r * 0.40f, r * 0.10f, plasmaExhaustPaint)
        c.drawCircle(-r * 0.92f, -r * 0.40f, r * 0.05f, whiteCorePaint)
        c.drawCircle(-r * 0.92f, r * 0.40f, r * 0.05f, whiteCorePaint)
      }
      "BIO_ARC" -> {
        c.drawCircle(-r * 0.78f, -r * 0.36f, r * 0.14f, plasmaExhaustPaint)
        c.drawCircle(-r * 0.78f, r * 0.36f, r * 0.14f, plasmaExhaustPaint)
        c.drawCircle(-r * 0.78f, -r * 0.36f, r * 0.06f, whiteCorePaint)
        c.drawCircle(-r * 0.78f, r * 0.36f, r * 0.06f, whiteCorePaint)
      }
      else -> {
        c.drawRect(-r * 0.94f, -r * 0.44f, -r * 0.46f, -r * 0.24f, gunBarrelPaint)
        c.drawRect(-r * 0.94f, r * 0.24f, -r * 0.46f, r * 0.44f, gunBarrelPaint)
        c.drawCircle(-r * 0.90f, -r * 0.34f, r * 0.08f, plasmaExhaustPaint)
        c.drawCircle(-r * 0.90f, r * 0.34f, r * 0.08f, plasmaExhaustPaint)
        c.drawCircle(-r * 0.88f, -r * 0.34f, r * 0.04f, whiteCorePaint)
        c.drawCircle(-r * 0.88f, r * 0.34f, r * 0.04f, whiteCorePaint)
      }
    }

    // Forward modular weapon barrels
    c.drawRect(r * 0.36f, -r * 0.24f, r * 1.12f, -r * 0.12f, gunBarrelPaint)
    c.drawRect(r * 0.36f, -r * 0.24f, r * 1.12f, -r * 0.12f, gunBarrelStroke)
    c.drawRect(r * 0.36f, r * 0.12f, r * 1.12f, r * 0.24f, gunBarrelPaint)
    c.drawRect(r * 0.36f, r * 0.12f, r * 1.12f, r * 0.24f, gunBarrelStroke)
    c.drawCircle(r * 1.10f, -r * 0.18f, r * 0.055f, coreGlowPaint)
    c.drawCircle(r * 1.10f, r * 0.18f, r * 0.055f, coreGlowPaint)

    val outerTrimPath = Path()
    val mainArmorPath = Path()
    val upperDeckPath = Path()

    when (recipe.silhouette) {
      "CRESCENT_SCYTHE" -> {
        outerTrimPath.apply {
          moveTo(r * 1.08f, 0f)
          cubicTo(r * 0.82f, -r * 0.55f * sweep, r * 0.28f, -r * 1.04f * sweep, -r * 0.72f, -r * 0.94f * sweep)
          cubicTo(-r * 0.30f, -r * 0.54f * sweep, -r * 0.28f, -r * 0.22f, -r * 0.80f, 0f)
          cubicTo(-r * 0.28f, r * 0.22f, -r * 0.30f, r * 0.54f * sweep, -r * 0.72f, r * 0.94f * sweep)
          cubicTo(r * 0.28f, r * 1.04f * sweep, r * 0.82f, r * 0.55f * sweep, r * 1.08f, 0f)
          close()
        }
        mainArmorPath.apply {
          moveTo(r * 0.94f, 0f)
          cubicTo(r * 0.70f, -r * 0.44f * sweep, r * 0.20f, -r * 0.88f * sweep, -r * 0.56f, -r * 0.80f * sweep)
          cubicTo(-r * 0.20f, -r * 0.44f * sweep, -r * 0.20f, -r * 0.18f, -r * 0.66f, 0f)
          cubicTo(-r * 0.20f, r * 0.18f, -r * 0.20f, r * 0.44f * sweep, -r * 0.56f, r * 0.80f * sweep)
          cubicTo(r * 0.20f, r * 0.88f * sweep, r * 0.70f, r * 0.44f * sweep, r * 0.94f, 0f)
          close()
        }
      }
      "BASTION_DREADNOUGHT" -> {
        outerTrimPath.apply {
          moveTo(r * 0.98f, -r * 0.28f)
          lineTo(r * 0.66f, -r * 0.68f * sweep)
          lineTo(r * 0.38f, -r * 0.98f * sweep)
          lineTo(-r * 0.56f, -r * 0.98f * sweep)
          lineTo(-r * 0.96f, -r * 0.72f * sweep)
          lineTo(-r * 0.82f, 0f)
          lineTo(-r * 0.96f, r * 0.72f * sweep)
          lineTo(-r * 0.56f, r * 0.98f * sweep)
          lineTo(r * 0.38f, r * 0.98f * sweep)
          lineTo(r * 0.66f, r * 0.68f * sweep)
          lineTo(r * 0.98f, r * 0.28f)
          close()
        }
        mainArmorPath.apply {
          moveTo(r * 0.84f, -r * 0.22f)
          lineTo(r * 0.54f, -r * 0.56f * sweep)
          lineTo(r * 0.28f, -r * 0.84f * sweep)
          lineTo(-r * 0.48f, -r * 0.84f * sweep)
          lineTo(-r * 0.82f, -r * 0.60f * sweep)
          lineTo(-r * 0.68f, 0f)
          lineTo(-r * 0.82f, r * 0.60f * sweep)
          lineTo(-r * 0.48f, r * 0.84f * sweep)
          lineTo(r * 0.28f, r * 0.84f * sweep)
          lineTo(r * 0.54f, r * 0.56f * sweep)
          lineTo(r * 0.84f, r * 0.22f)
          close()
        }
      }
      "MANTA_STINGRAY" -> {
        outerTrimPath.apply {
          moveTo(r * 1.10f, -r * 0.38f * sweep)
          lineTo(r * 0.28f, -r * 0.16f)
          lineTo(r * 0.72f, 0f)
          lineTo(r * 0.28f, r * 0.16f)
          lineTo(r * 1.10f, r * 0.38f * sweep)
          lineTo(r * 0.44f, r * 0.74f * sweep)
          lineTo(-r * 0.26f, r * 1.00f * sweep)
          lineTo(-r * 0.92f, r * 0.52f * sweep)
          lineTo(-r * 0.62f, 0f)
          lineTo(-r * 0.92f, -r * 0.52f * sweep)
          lineTo(-r * 0.26f, -r * 1.00f * sweep)
          lineTo(r * 0.44f, -r * 0.74f * sweep)
          close()
        }
        mainArmorPath.apply {
          moveTo(r * 0.94f, -r * 0.32f * sweep)
          lineTo(r * 0.18f, -r * 0.12f)
          lineTo(r * 0.54f, 0f)
          lineTo(r * 0.18f, r * 0.12f)
          lineTo(r * 0.94f, r * 0.32f * sweep)
          lineTo(r * 0.36f, r * 0.60f * sweep)
          lineTo(-r * 0.22f, r * 0.86f * sweep)
          lineTo(-r * 0.78f, r * 0.42f * sweep)
          lineTo(-r * 0.50f, 0f)
          lineTo(-r * 0.78f, -r * 0.42f * sweep)
          lineTo(-r * 0.22f, -r * 0.86f * sweep)
          lineTo(r * 0.36f, -r * 0.60f * sweep)
          close()
        }
      }
      "X_VALKYRIE" -> {
        outerTrimPath.apply {
          moveTo(r * 1.06f, 0f)
          lineTo(r * 0.42f, -r * 0.22f)
          lineTo(r * 0.72f, -r * 0.98f * sweep)
          lineTo(r * 0.32f, -r * 1.00f * sweep)
          lineTo(-r * 0.08f, -r * 0.38f)
          lineTo(-r * 0.68f, -r * 0.98f * sweep)
          lineTo(-r * 0.96f, -r * 0.82f * sweep)
          lineTo(-r * 0.54f, -r * 0.20f)
          lineTo(-r * 0.88f, 0f)
          lineTo(-r * 0.54f, r * 0.20f)
          lineTo(-r * 0.96f, r * 0.82f * sweep)
          lineTo(-r * 0.68f, r * 0.98f * sweep)
          lineTo(-r * 0.08f, r * 0.38f)
          lineTo(r * 0.32f, r * 1.00f * sweep)
          lineTo(r * 0.72f, r * 0.98f * sweep)
          lineTo(r * 0.42f, r * 0.22f)
          close()
        }
        mainArmorPath.apply {
          moveTo(r * 0.92f, 0f)
          lineTo(r * 0.34f, -r * 0.18f)
          lineTo(r * 0.58f, -r * 0.84f * sweep)
          lineTo(r * 0.28f, -r * 0.86f * sweep)
          lineTo(-r * 0.08f, -r * 0.30f)
          lineTo(-r * 0.58f, -r * 0.84f * sweep)
          lineTo(-r * 0.82f, -r * 0.70f * sweep)
          lineTo(-r * 0.44f, -r * 0.16f)
          lineTo(-r * 0.74f, 0f)
          lineTo(-r * 0.44f, r * 0.16f)
          lineTo(-r * 0.82f, r * 0.70f * sweep)
          lineTo(-r * 0.58f, r * 0.84f * sweep)
          lineTo(-r * 0.08f, r * 0.30f)
          lineTo(r * 0.28f, r * 0.86f * sweep)
          lineTo(r * 0.58f, r * 0.84f * sweep)
          lineTo(r * 0.34f, r * 0.18f)
          close()
        }
      }
      "PINCER_MANDIBLE" -> {
        outerTrimPath.apply {
          moveTo(r * 1.08f, -r * 0.30f)
          lineTo(r * 0.76f, -r * 0.66f * sweep)
          lineTo(r * 0.26f, -r * 0.34f)
          lineTo(r * 0.26f, r * 0.34f)
          lineTo(r * 0.76f, r * 0.66f * sweep)
          lineTo(r * 1.08f, r * 0.30f)
          lineTo(r * 0.58f, r * 0.90f * sweep)
          lineTo(-r * 0.12f, r * 1.00f * sweep)
          lineTo(-r * 0.92f, r * 0.70f * sweep)
          lineTo(-r * 0.72f, 0f)
          lineTo(-r * 0.92f, -r * 0.70f * sweep)
          lineTo(-r * 0.12f, -r * 1.00f * sweep)
          lineTo(r * 0.58f, -r * 0.90f * sweep)
          close()
        }
        mainArmorPath.apply {
          moveTo(r * 0.92f, -r * 0.28f)
          lineTo(r * 0.62f, -r * 0.54f * sweep)
          lineTo(r * 0.18f, -r * 0.26f)
          lineTo(r * 0.18f, r * 0.26f)
          lineTo(r * 0.62f, r * 0.54f * sweep)
          lineTo(r * 0.92f, r * 0.28f)
          lineTo(r * 0.46f, r * 0.76f * sweep)
          lineTo(-r * 0.10f, r * 0.86f * sweep)
          lineTo(-r * 0.78f, r * 0.56f * sweep)
          lineTo(-r * 0.60f, 0f)
          lineTo(-r * 0.78f, -r * 0.56f * sweep)
          lineTo(-r * 0.10f, -r * 0.86f * sweep)
          lineTo(r * 0.46f, -r * 0.76f * sweep)
          close()
        }
      }
      else -> {
        // RAZOR_INTERCEPTOR
        outerTrimPath.apply {
          moveTo(r * 1.08f, -r * 0.24f)
          lineTo(r * 0.38f, -r * 0.30f)
          lineTo(r * 0.20f, -r * 0.96f * sweep)
          lineTo(-r * 0.36f, -r * 0.90f * sweep)
          lineTo(-r * 0.90f, -r * 0.54f * sweep)
          lineTo(-r * 0.70f, 0f)
          lineTo(-r * 0.90f, r * 0.54f * sweep)
          lineTo(-r * 0.36f, r * 0.90f * sweep)
          lineTo(r * 0.20f, r * 0.96f * sweep)
          lineTo(r * 0.38f, r * 0.30f)
          lineTo(r * 1.08f, r * 0.24f)
          lineTo(r * 0.34f, r * 0.08f)
          lineTo(r * 0.60f, 0f)
          lineTo(r * 0.34f, -r * 0.08f)
          close()
        }
        mainArmorPath.apply {
          moveTo(r * 0.98f, -r * 0.20f)
          lineTo(r * 0.26f, -r * 0.26f)
          lineTo(r * 0.10f, -r * 0.80f * sweep)
          lineTo(-r * 0.32f, -r * 0.76f * sweep)
          lineTo(-r * 0.78f, -r * 0.42f * sweep)
          lineTo(-r * 0.58f, 0f)
          lineTo(-r * 0.78f, r * 0.42f * sweep)
          lineTo(-r * 0.32f, r * 0.76f * sweep)
          lineTo(r * 0.10f, r * 0.80f * sweep)
          lineTo(r * 0.26f, r * 0.26f)
          lineTo(r * 0.98f, r * 0.20f)
          lineTo(r * 0.22f, r * 0.08f)
          lineTo(r * 0.48f, 0f)
          lineTo(r * 0.22f, -r * 0.08f)
          close()
        }
      }
    }

    upperDeckPath.apply {
      moveTo(r * 0.58f, 0f)
      lineTo(r * 0.04f, -r * 0.44f)
      lineTo(-r * 0.54f, -r * 0.28f)
      lineTo(-r * 0.40f, 0f)
      lineTo(-r * 0.54f, r * 0.28f)
      lineTo(r * 0.04f, r * 0.44f)
      close()
    }

    // Layer 1: Stepped Sub-Chassis Under-Plates (#050914 -> #0F172A) & Contact AO Thickness
    c.save()
    c.translate(2.1f * scaleUnit, 2.3f * scaleUnit)
    c.drawPath(outerTrimPath, underChassisShadowPaint)
    c.drawPath(mainArmorPath, underChassisShadowPaint)
    c.restore()

    // Layer 2: Trim + Team Readability Outline + Contact AO + Anisotropic Metallic Armor + Blinn-Phong Bevels
    c.drawPath(outerTrimPath, trimPaint)
    c.drawPath(outerTrimPath, readabilityOutlinePaint)
    c.drawPath(mainArmorPath, contactAoStrokePaint)
    c.drawPath(mainArmorPath, hullPaint)
    c.drawPath(mainArmorPath, seamPaint)
    c.drawPath(mainArmorPath, specularEdgePaint)

    // Layer 3: Contact AO Shelf + Elevated Superstructure Deck + Micro-Etched Seams + Skin Energy Veins
    c.save()
    c.translate(1.25f * scaleUnit, 1.45f * scaleUnit)
    c.drawPath(upperDeckPath, contactAoStrokePaint)
    c.restore()
    c.drawPath(upperDeckPath, upperPlatePaint)
    c.drawPath(upperDeckPath, seamPaint)
    c.drawPath(upperDeckPath, specularEdgePaint)
    for (pIdx in 1..recipe.chassisPlates.coerceIn(1, 4)) {
      val frac = pIdx * 0.15f
      c.drawLine(-r * 0.52f, -r * frac, r * 0.36f, -r * (frac * 0.5f), seamPaint)
      c.drawLine(-r * 0.52f, r * frac, r * 0.36f, r * (frac * 0.5f), seamPaint)
    }
    if (skinId in 1..5) {
      c.drawLine(-r * 0.48f, -r * 0.30f, r * 0.34f, -r * 0.14f, skinVeinPaint)
      c.drawLine(-r * 0.48f, r * 0.30f, r * 0.34f, r * 0.14f, skinVeinPaint)
    }

    // Layer 4: Polarized Curved Glass Cockpit Canopy + Dual Sky-Glint Reflection Arcs + V-Core Reactor
    val canopyPath =
      Path().apply {
        moveTo(r * 0.56f, 0f)
        lineTo(r * 0.16f, -r * 0.16f)
        lineTo(-r * 0.06f, 0f)
        lineTo(r * 0.16f, r * 0.16f)
        close()
      }
    c.drawPath(canopyPath, contactAoStrokePaint)
    c.drawPath(canopyPath, canopyPaint)
    c.drawPath(canopyPath, seamPaint)
    c.drawLine(r * 0.42f, -r * 0.04f, r * 0.14f, -r * 0.11f, canopyReflectionPaint)
    c.drawLine(r * 0.28f, -r * 0.01f, r * 0.08f, -r * 0.05f, specularEdgePaint)

    val vCoreOuter =
      Path().apply {
        moveTo(r * 0.40f, 0f)
        lineTo(-r * 0.32f, -r * 0.38f)
        lineTo(-r * 0.10f, 0f)
        lineTo(-r * 0.32f, r * 0.38f)
        close()
      }
    c.drawPath(vCoreOuter, coreGlowPaint)

    val vCoreInner =
      Path().apply {
        moveTo(r * 0.24f, 0f)
        lineTo(-r * 0.20f, -r * 0.20f)
        lineTo(-r * 0.05f, 0f)
        lineTo(-r * 0.20f, r * 0.20f)
        close()
      }
    c.drawPath(vCoreInner, whiteCorePaint)

    c.restore()
  }

  private fun blendStationRgb(c0: Int, c1: Int, t: Float, alpha: Int = 255): Int {
    val f = t.coerceIn(0f, 1f)
    val r = (Color.red(c0) + (Color.red(c1) - Color.red(c0)) * f).roundToInt().coerceIn(0, 255)
    val g = (Color.green(c0) + (Color.green(c1) - Color.green(c0)) * f).roundToInt().coerceIn(0, 255)
    val b = (Color.blue(c0) + (Color.blue(c1) - Color.blue(c0)) * f).roundToInt().coerceIn(0, 255)
    return Color.argb(alpha.coerceIn(0, 255), r, g, b)
  }

  /**
   * Bakes the 5x Ship-Size (`180px` world radius / `360px` diameter) `Rift Station`
   * Metallic Safe-Zone Station Sprite using the exact 5-stop steel/titanium armor shading,
   * dark readability outlines, sunlit specular bevels, and lit viewport craft of `drawMetallicShipOnCanvas`,
   * dynamically driven by `ForgeElementTarget.SAFE_ZONE_PAD` in `STAR FORGE`.
   */
  fun bakeSafeZoneNexusStationBitmap(sizePx: Int = 384): Bitmap {
    val sz = sizePx.coerceIn(96, 512)
    val rec = RiftVisualForgeState.getRecipe(ForgeElementTarget.SAFE_ZONE_PAD)
    if (rec.isFactoryDefault) {
      tryDecodeAuthoredDrawable(
        listOf("station_rift_3d", "station_safe_harbor_3d", "station_rift"),
        sz,
      )?.let { return it }
    }
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sz * 0.5f
    val cy = sz * 0.5f
    val r = sz * 0.48f

    val prim = rec.primaryColorInt
    val trim = rec.trimColorInt
    val glow = rec.glowColorInt
    val rimDepth = rec.rimLightDepth.coerceIn(0.15f, 1.50f)
    val density = rec.detailDensity.coerceIn(0.20f, 1.50f)
    val borderWt = rec.borderWeight.coerceIn(0.45f, 2.20f)
    val glowInt = rec.glowIntensity.coerceIn(0.25f, 2.20f)

    // 5-stop metallic steel/titanium armor palette tinted by SAFE_ZONE_PAD recipe
    val stopDark0 = blendStationRgb(Color.rgb(15, 23, 42), prim, 0.36f)
    val stopMid1 = blendStationRgb(Color.rgb(51, 65, 85), prim, 0.24f)
    val stopSpec2 =
      blendStationRgb(
        Color.rgb(203, 213, 225),
        blendStationRgb(Color.WHITE, trim, 0.22f),
        (0.32f * rimDepth).coerceIn(0.10f, 0.55f),
      )
    val stopSlope3 = blendStationRgb(Color.rgb(71, 85, 105), prim, 0.26f)
    val stopShadow4 = blendStationRgb(Color.rgb(12, 19, 34), prim, 0.42f)

    val armorPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.92f,
            cy - r * 0.92f,
            cx + r * 0.92f,
            cy + r * 0.92f,
            intArrayOf(stopDark0, stopMid1, stopSpec2, stopSlope3, stopShadow4),
            floatArrayOf(0f, 0.28f, 0.48f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val upperDeckPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.65f,
            cy - r * 0.65f,
            cx + r * 0.65f,
            cy + r * 0.65f,
            intArrayOf(
              blendStationRgb(Color.rgb(30, 41, 59), trim, 0.16f),
              blendStationRgb(Color.rgb(226, 232, 240), Color.WHITE, 0.35f),
              blendStationRgb(Color.rgb(51, 65, 85), prim, 0.28f),
              Color.rgb(15, 23, 42),
            ),
            floatArrayOf(0f, 0.36f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val shadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(195, 2, 5, 14)
      }

    val darkOutlinePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz / 128f) * 1.45f * borderWt
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(235, 2, 6, 23)
      }

    val seamPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz / 128f) * 0.90f
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(190, 9, 14, 28)
      }

    val trenchPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz / 128f) * 3.1f
        color = Color.argb(215, 4, 8, 18)
      }

    val specularBevelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz / 128f) * 1.10f
        strokeCap = Paint.Cap.ROUND
        shader =
          LinearGradient(
            cx - r,
            cy - r,
            cx + r * 0.55f,
            cy + r * 0.55f,
            intArrayOf(
              Color.argb((235 * rimDepth).roundToInt().coerceIn(85, 255), 248, 250, 252),
              blendStationRgb(Color.rgb(148, 163, 184), trim, 0.35f, alpha = 135),
              Color.argb(0, 15, 23, 42),
            ),
            floatArrayOf(0f, 0.46f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val trimStrokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz / 128f) * 1.30f * borderWt
        color = blendStationRgb(trim, Color.WHITE, 0.14f, alpha = 225)
      }

    val conduitPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz / 128f) * 1.15f
        strokeCap = Paint.Cap.ROUND
        color = blendStationRgb(glow, Color.WHITE, 0.20f, alpha = (185 * glowInt).roundToInt().coerceIn(70, 245))
      }

    val beaconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    fun buildAnnulusPath(rOuter: Float, rInner: Float): Path =
      Path().apply {
        fillType = Path.FillType.EVEN_ODD
        addCircle(cx, cy, rOuter, Path.Direction.CW)
        addCircle(cx, cy, rInner, Path.Direction.CW)
      }

    val outerRingOut = r * 0.94f
    val outerRingIn = r * 0.78f
    val promRingOut = r * 0.55f
    val promRingIn = r * 0.42f
    val opsBaseR = r * 0.22f
    val opsDeckR = r * 0.145f

    val outerRingPath = buildAnnulusPath(outerRingOut, outerRingIn)
    val promRingPath = buildAnnulusPath(promRingOut, promRingIn)

    // 1. 3 Heavy Crossover Structural Bridges (6 Radial Spokes at 0°, 60°, 120°)
    val bridgesPath = Path()
    val bridgeHalfW = r * 0.056f
    for (bIdx in 0 until 3) {
      val ang = bIdx * (PI.toFloat() / 3f)
      val ca = cos(ang)
      val sa = sin(ang)
      val px = -sa * bridgeHalfW
      val py = ca * bridgeHalfW
      val spanR = outerRingIn + r * 0.02f
      val p =
        Path().apply {
          moveTo(cx - ca * spanR + px, cy - sa * spanR + py)
          lineTo(cx + ca * spanR + px, cy + sa * spanR + py)
          lineTo(cx + ca * spanR - px, cy + sa * spanR - py)
          lineTo(cx - ca * spanR - px, cy - sa * spanR - py)
          close()
        }
      bridgesPath.addPath(p)
    }

    // Under-chassis contact AO drop shadows for 3D deck separation
    val shOff = (sz / 256f) * 3.5f
    c.save()
    c.translate(shOff, shOff * 1.15f)
    c.drawPath(bridgesPath, shadowPaint)
    c.drawPath(outerRingPath, shadowPaint)
    c.drawPath(promRingPath, shadowPaint)
    c.restore()

    // Draw Crossover Bridges + Glowing Power Conduits
    c.drawPath(bridgesPath, armorPaint)
    c.drawPath(bridgesPath, darkOutlinePaint)
    c.drawPath(bridgesPath, specularBevelPaint)
    for (sIdx in 0 until 6) {
      val ang = sIdx * (PI.toFloat() / 3f)
      val ca = cos(ang)
      val sa = sin(ang)
      c.drawLine(
        cx + ca * (opsBaseR * 0.92f),
        cy + sa * (opsBaseR * 0.92f),
        cx + ca * (outerRingIn * 0.99f),
        cy + sa * (outerRingIn * 0.99f),
        conduitPaint,
      )
    }

    // 2. Outer Sovereign Docking Ring (0.78r..0.94r) with Recessed Docking Trench, 12 Radial Armor Ribs & Lit Airlocks
    c.drawPath(outerRingPath, armorPaint)
    val outerTrenchR = (outerRingOut + outerRingIn) * 0.5f
    c.drawCircle(cx, cy, outerTrenchR, trenchPaint)
    c.drawCircle(cx, cy, outerTrenchR + (sz / 256f) * 2.2f, specularBevelPaint)
    c.drawCircle(cx, cy, outerRingOut, trimStrokePaint)
    c.drawCircle(cx, cy, outerRingOut, darkOutlinePaint)
    c.drawCircle(cx, cy, outerRingIn, darkOutlinePaint)
    c.drawCircle(cx, cy, outerRingOut - (sz / 256f) * 1.6f, specularBevelPaint)

    val outerSeams = (18 + (10 * density).roundToInt()).coerceIn(16, 36)
    for (i in 0 until outerSeams) {
      val a = i * (2f * PI.toFloat() / outerSeams.toFloat())
      val ca = cos(a)
      val sa = sin(a)
      c.drawLine(
        cx + ca * outerRingIn,
        cy + sa * outerRingIn,
        cx + ca * outerRingOut,
        cy + sa * outerRingOut,
        seamPaint,
      )
    }

    // 12 Raised Radial Armor Ribs across the Outer Docking Ring with Key-Lit Specular Bevels
    val ribHalfW = r * 0.018f
    for (ribIdx in 0 until 12) {
      val ra = ribIdx * (PI.toFloat() / 6f)
      val ca = cos(ra)
      val sa = sin(ra)
      val px = -sa * ribHalfW
      val py = ca * ribHalfW
      val ribPath =
        Path().apply {
          moveTo(cx + ca * outerRingIn + px, cy + sa * outerRingIn + py)
          lineTo(cx + ca * outerRingOut + px, cy + sa * outerRingOut + py)
          lineTo(cx + ca * outerRingOut - px, cy + sa * outerRingOut - py)
          lineTo(cx + ca * outerRingIn - px, cy + sa * outerRingIn - py)
          close()
        }
      c.save()
      c.translate(shOff * 0.35f, shOff * 0.4f)
      c.drawPath(ribPath, shadowPaint)
      c.restore()
      c.drawPath(ribPath, upperDeckPaint)
      c.drawPath(ribPath, darkOutlinePaint)
      c.drawPath(ribPath, specularBevelPaint)
    }

    // 12 Recessed Docking Airlocks & Lit Approach Beacons around 0.86r
    val airlockMidR = (outerRingOut + outerRingIn) * 0.5f
    for (dIdx in 0 until 12) {
      val a = dIdx * (PI.toFloat() / 6f) + (PI.toFloat() / 12f)
      val ax = cx + cos(a) * airlockMidR
      val ay = cy + sin(a) * airlockMidR
      beaconPaint.color = Color.rgb(6, 12, 24)
      c.drawCircle(ax, ay, r * 0.031f, beaconPaint)
      val portCol = if (dIdx % 3 == 0) Color.rgb(250, 204, 21) else glow
      beaconPaint.color = blendStationRgb(portCol, Color.WHITE, 0.25f, alpha = 238)
      c.drawCircle(ax, ay, r * 0.018f, beaconPaint)
      beaconPaint.color = Color.WHITE
      c.drawCircle(ax, ay, r * 0.0085f, beaconPaint)
    }

    // 3. Inner Habitat & Promenade Ring (0.42r..0.55r) with Recessed Trench & Lit #00F5D4/#FACC15 Command Windows
    c.drawPath(promRingPath, upperDeckPaint)
    c.drawCircle(cx, cy, (promRingOut + promRingIn) * 0.5f, Paint(trenchPaint).apply { strokeWidth = (sz / 128f) * 2.0f })
    c.drawCircle(cx, cy, promRingOut, trimStrokePaint)
    c.drawCircle(cx, cy, promRingOut, darkOutlinePaint)
    c.drawCircle(cx, cy, promRingIn, darkOutlinePaint)
    c.drawCircle(cx, cy, promRingOut - (sz / 256f) * 1.4f, specularBevelPaint)

    val promWinCount = (18 + (8 * density).roundToInt()).coerceIn(16, 32)
    val promMidR = (promRingOut + promRingIn) * 0.5f
    for (wIdx in 0 until promWinCount) {
      val wa = wIdx * (2f * PI.toFloat() / promWinCount.toFloat())
      val wx = cx + cos(wa) * promMidR
      val wy = cy + sin(wa) * promMidR
      beaconPaint.color =
        when {
          wIdx % 4 == 0 -> Color.rgb(250, 204, 21)
          wIdx % 2 == 0 -> blendStationRgb(glow, Color.WHITE, 0.35f)
          else -> blendStationRgb(trim, Color.WHITE, 0.25f)
        }
      c.drawCircle(wx, wy, r * 0.012f, beaconPaint)
    }

    // 4. 6 Swept Rift Station Curved Docking Pylons (3 Upper-Swept + 3 Lower-Swept Symmetric Pylons)
    // Arcing inward from the Outer Docking Ring (0.93r) over the Promenade gap with glowing clamps!
    for (pIdx in 0 until 6) {
      val baseAng = pIdx * (PI.toFloat() / 3f) + (PI.toFloat() / 6f)
      val curveDir = if (pIdx % 2 == 0) 1f else -1f // Alternating upper/lower canted 3D sweep
      val baseSpread = 0.135f
      val tipAngleOffset = curveDir * 0.20f

      val aOuterL = baseAng - baseSpread
      val aOuterR = baseAng + baseSpread
      val rBase = r * 0.93f
      val rCtrl = r * 0.76f
      val rTip = r * 0.56f
      val aTip = baseAng + tipAngleOffset
      val tipSpread = 0.034f

      val bxL = cx + cos(aOuterL) * rBase
      val byL = cy + sin(aOuterL) * rBase
      val bxR = cx + cos(aOuterR) * rBase
      val byR = cy + sin(aOuterR) * rBase

      val ctrlL = baseAng - baseSpread * 0.42f + tipAngleOffset * 0.58f
      val ctrlR = baseAng + baseSpread * 0.42f + tipAngleOffset * 0.58f
      val cxL = cx + cos(ctrlL) * rCtrl
      val cyL = cy + sin(ctrlL) * rCtrl
      val cxR = cx + cos(ctrlR) * rCtrl
      val cyR = cy + sin(ctrlR) * rCtrl

      val txL = cx + cos(aTip - tipSpread) * rTip
      val tyL = cy + sin(aTip - tipSpread) * rTip
      val txR = cx + cos(aTip + tipSpread) * rTip
      val tyR = cy + sin(aTip + tipSpread) * rTip

      val pylonPath =
        Path().apply {
          moveTo(bxL, byL)
          quadTo(cxL, cyL, txL, tyL)
          lineTo(txR, tyR)
          quadTo(cxR, cyR, bxR, byR)
          close()
        }

      c.save()
      c.translate(shOff * 0.85f, shOff)
      c.drawPath(pylonPath, shadowPaint)
      c.restore()

      c.drawPath(pylonPath, upperDeckPaint)
      c.drawPath(pylonPath, darkOutlinePaint)
      c.drawPath(pylonPath, specularBevelPaint)

      // Center curved spine rib along pylon
      val spinePath =
        Path().apply {
          moveTo(cx + cos(baseAng) * (rBase * 0.98f), cy + sin(baseAng) * (rBase * 0.98f))
          quadTo(
            cx + cos(baseAng + tipAngleOffset * 0.55f) * rCtrl,
            cy + sin(baseAng + tipAngleOffset * 0.55f) * rCtrl,
            cx + cos(aTip) * rTip,
            cy + sin(aTip) * rTip,
          )
        }
      c.drawPath(spinePath, trimStrokePaint)

      // Glowing Cyan/Gold Docking Clamp at Pylon Apex
      val clampX = (txL + txR) * 0.5f
      val clampY = (tyL + tyR) * 0.5f
      val clampColor = if (pIdx % 2 == 0) glow else Color.rgb(250, 204, 21)
      beaconPaint.color = blendStationRgb(clampColor, Color.WHITE, 0.15f, alpha = 95)
      c.drawCircle(clampX, clampY, r * 0.044f, beaconPaint)
      beaconPaint.color = blendStationRgb(clampColor, Color.WHITE, 0.30f, alpha = 240)
      c.drawCircle(clampX, clampY, r * 0.022f, beaconPaint)
      beaconPaint.color = Color.WHITE
      c.drawCircle(clampX, clampY, r * 0.010f, beaconPaint)
    }

    // 5. Central Armored Ops Spire & Singularity Reactor Core (0.22r)
    val opsOctagon =
      Path().apply {
        for (v in 0 until 8) {
          val va = v * (PI.toFloat() * 0.25f) + (PI.toFloat() / 8f)
          val vx = cx + cos(va) * opsBaseR
          val vy = cy + sin(va) * opsBaseR
          if (v == 0) moveTo(vx, vy) else lineTo(vx, vy)
        }
        close()
      }
    c.save()
    c.translate(shOff * 0.7f, shOff * 0.85f)
    c.drawPath(opsOctagon, shadowPaint)
    c.restore()

    c.drawPath(opsOctagon, armorPaint)
    c.drawPath(opsOctagon, trimStrokePaint)
    c.drawPath(opsOctagon, darkOutlinePaint)
    c.drawPath(opsOctagon, specularBevelPaint)

    c.drawCircle(cx, cy, opsDeckR, upperDeckPaint)
    c.drawCircle(cx, cy, opsDeckR, darkOutlinePaint)

    for (wIdx in 0 until 8) {
      val wa = wIdx * (PI.toFloat() * 0.25f)
      val wx = cx + cos(wa) * (opsBaseR * 0.74f)
      val wy = cy + sin(wa) * (opsBaseR * 0.74f)
      beaconPaint.color = if (wIdx % 2 == 0) Color.rgb(250, 204, 21) else glow
      c.drawCircle(wx, wy, r * 0.013f, beaconPaint)
    }

    val coreR = r * 0.088f
    val reactorCorePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx - coreR * 0.22f,
            cy - coreR * 0.22f,
            coreR * 1.45f,
            intArrayOf(
              Color.WHITE,
              blendStationRgb(glow, Color.WHITE, 0.35f),
              trim,
              Color.argb(0, Color.red(trim), Color.green(trim), Color.blue(trim)),
            ),
            floatArrayOf(0f, 0.38f, 0.74f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(cx, cy, coreR * 1.42f, reactorCorePaint)
    beaconPaint.color = Color.WHITE
    c.drawCircle(cx, cy, coreR * 0.42f, beaconPaint)

    return bmp
  }

  /**
   * Draws the crisp 3D-tilted revolving cyan/gold holographic ring orbiting at
   * `stationRadius * 0.34f` around the central Ops spire of the `5x` `Rift Station`
   * (turning high-alert crimson when `isLockedOut` is true).
   */
  fun drawSafeZoneStationHoloRing(
    c: Canvas,
    cx: Float,
    cy: Float,
    stationRadius: Float,
    timeSec: Float,
    isLockedOut: Boolean = false,
    alphaScale: Float = 1f,
  ) {
    if (stationRadius <= 4f || alphaScale <= 0.02f) return
    val rec = RiftVisualForgeState.getRecipe(ForgeElementTarget.SAFE_ZONE_PAD)
    val op = (alphaScale * rec.surfaceOpacity.coerceIn(0.35f, 1f)).coerceIn(0.05f, 1f)
    val holoR = stationRadius * 0.34f

    val primaryHolo =
      if (isLockedOut) Color.rgb(244, 63, 94) else rec.glowColorInt
    val secondaryHolo =
      if (isLockedOut) Color.rgb(251, 146, 60) else Color.rgb(250, 204, 21)
    val trimHolo =
      if (isLockedOut) Color.rgb(251, 113, 133) else rec.trimColorInt

    val spinDeg = (timeSec * 46f) % 360f
    val counterDeg = (-timeSec * 32f) % 360f
    val unitStroke = (stationRadius / 180f).coerceIn(0.45f, 2.4f)

    c.save()
    c.translate(cx, cy)
    // Subtle 3D orbital tilt around the central Ops tower
    c.rotate(-16f)
    c.scale(1.0f, 0.72f)

    stationHoloArcRect.set(-holoR, -holoR, holoR, holoR)

    // 1. Soft translucent holographic carrier band
    stationHoloBandPaint.strokeWidth = 6.2f * unitStroke
    stationHoloBandPaint.color =
      Color.argb(
        (58 * op).roundToInt().coerceIn(0, 255),
        Color.red(primaryHolo),
        Color.green(primaryHolo),
        Color.blue(primaryHolo),
      )
    c.drawOval(stationHoloArcRect, stationHoloBandPaint)

    // 2. Revolving primary cyan/crimson segmented holographic arcs
    stationHoloBandPaint.strokeWidth = 2.4f * unitStroke
    stationHoloBandPaint.color =
      Color.argb(
        (225 * op).roundToInt().coerceIn(0, 255),
        Color.red(primaryHolo),
        Color.green(primaryHolo),
        Color.blue(primaryHolo),
      )
    for (seg in 0 until 4) {
      c.drawArc(stationHoloArcRect, spinDeg + seg * 90f, 54f, false, stationHoloBandPaint)
    }

    // 3. Counter-revolving inner gold/amber harmonic ring
    val innerR = holoR * 0.86f
    stationHoloArcRect.set(-innerR, -innerR, innerR, innerR)
    stationHoloBandPaint.strokeWidth = 1.6f * unitStroke
    stationHoloBandPaint.color =
      Color.argb(
        (205 * op).roundToInt().coerceIn(0, 255),
        Color.red(secondaryHolo),
        Color.green(secondaryHolo),
        Color.blue(secondaryHolo),
      )
    for (seg in 0 until 6) {
      c.drawArc(stationHoloArcRect, counterDeg + seg * 60f, 28f, false, stationHoloBandPaint)
    }

    // 4. 18 Precision Holographic Data Telemetry Ticks
    stationHoloBandPaint.strokeWidth = 1.35f * unitStroke
    val tickBaseRad = (spinDeg * PI.toFloat()) / 180f
    for (t in 0 until 18) {
      val ta = tickBaseRad + t * (2f * PI.toFloat() / 18f)
      val ca = cos(ta)
      val sa = sin(ta)
      val r0 = holoR * 0.93f
      val r1 = holoR * (if (t % 3 == 0) 1.10f else 1.04f)
      val col = if (t % 3 == 0) secondaryHolo else trimHolo
      stationHoloBandPaint.color =
        Color.argb(
          (215 * op).roundToInt().coerceIn(0, 255),
          Color.red(col),
          Color.green(col),
          Color.blue(col),
        )
      c.drawLine(ca * r0, sa * r0, ca * r1, sa * r1, stationHoloBandPaint)
    }

    // 5. Traveling White-Hot Scanline Sheen Crest
    stationHoloArcRect.set(-holoR, -holoR, holoR, holoR)
    stationHoloBandPaint.strokeWidth = 2.8f * unitStroke
    stationHoloBandPaint.color = Color.argb((235 * op).roundToInt().coerceIn(0, 255), 255, 255, 255)
    c.drawArc(stationHoloArcRect, (spinDeg * 1.6f) % 360f, 22f, false, stationHoloBandPaint)

    c.restore()
  }

  /**
   * Draws the 1:1 `STAR FORGE` Central Multicolored Shifting **Star Forge Core** (`stationRadius` = `180px`
   * matching the `Rift Station` footprint), encircled by rotating 5-stop metallic harvester
   * rings and orbiting holographic letters reading `"STAR FORGE"`.
   */
  fun drawDysonSunStarForgeCenterpiece(
    c: Canvas,
    cx: Float,
    cy: Float,
    stationRadius: Float,
    timeSec: Float,
    isSelected: Boolean = false,
  ) {
    if (stationRadius <= 6f) return
    val fill = sharedRiftFillPaint
    val stroke = sharedRiftStrokePaint
    val arcRect = stationHoloArcRect
    fill.shader = null
    stroke.shader = null

    val palette =
      intArrayOf(
        Color.rgb(0, 245, 212),
        Color.rgb(250, 204, 21),
        Color.rgb(192, 132, 252),
        Color.rgb(244, 63, 94),
        Color.rgb(56, 189, 248),
      )
    val cycle = (timeSec * 0.42f) % palette.size.toFloat()
    val idx0 = cycle.toInt().coerceIn(0, palette.size - 1)
    val idx1 = (idx0 + 1) % palette.size
    val idx2 = (idx0 + 2) % palette.size
    val frac = cycle - idx0.toFloat()
    val sunPrimary = blendStationRgb(palette[idx0], palette[idx1], frac)
    val sunSecondary = blendStationRgb(palette[idx1], palette[idx2], frac)
    val sunCore = blendStationRgb(sunPrimary, Color.WHITE, 0.72f)

    val twoPi = PI.toFloat() * 2f
    val pulse = 0.5f + 0.5f * sin(timeSec * 2.4f)
    val coreR = stationRadius * 0.56f

    // 1. Outer Multicolored Stellar Corona & Prominence Flares
    fill.shader =
      RadialGradient(
        cx,
        cy,
        stationRadius * (1.26f + 0.05f * pulse),
        intArrayOf(
          blendStationRgb(sunCore, Color.WHITE, 0.45f, alpha = 220),
          blendStationRgb(sunPrimary, sunSecondary, 0.35f, alpha = 155),
          blendStationRgb(sunSecondary, Color.rgb(15, 23, 42), 0.25f, alpha = 64),
          Color.argb(0, 2, 6, 23),
        ),
        floatArrayOf(0f, 0.42f, 0.78f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(cx, cy, stationRadius * (1.26f + 0.05f * pulse), fill)
    fill.shader = null

    // 8 Solar Prominence Loops erupting around the stellar limb
    stroke.strokeWidth = (stationRadius * 0.026f).coerceAtLeast(1.6f)
    for (p in 0 until 8) {
      val pa = timeSec * 0.38f + p * (twoPi / 8f)
      val flareR = coreR * (1.10f + 0.10f * sin(timeSec * 2.1f + p * 1.4f))
      arcRect.set(cx - flareR, cy - flareR, cx + flareR, cy + flareR)
      val flareCol = if (p % 2 == 0) sunPrimary else sunSecondary
      stroke.color = Color.argb(185, Color.red(flareCol), Color.green(flareCol), Color.blue(flareCol))
      c.drawArc(arcRect, (pa * 180f / PI.toFloat()), 26f, false, stroke)
    }

    // 2. Convecting Multicolored Star Forge Sphere
    fill.shader =
      RadialGradient(
        cx - coreR * 0.20f,
        cy - coreR * 0.20f,
        coreR * 1.12f,
        intArrayOf(
          Color.WHITE,
          sunCore,
          sunPrimary,
          sunSecondary,
          blendStationRgb(sunSecondary, Color.rgb(15, 23, 42), 0.55f),
        ),
        floatArrayOf(0f, 0.24f, 0.58f, 0.85f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(cx, cy, coreR, fill)
    fill.shader = null

    // Swirling solar convection filaments across the stellar photosphere
    stroke.strokeWidth = (stationRadius * 0.018f).coerceAtLeast(1.2f)
    arcRect.set(cx - coreR * 0.76f, cy - coreR * 0.76f, cx + coreR * 0.76f, cy + coreR * 0.76f)
    stroke.color = Color.argb(165, 255, 255, 255)
    for (s in 0 until 5) {
      c.drawArc(arcRect, (timeSec * 36f + s * 72f) % 360f, 38f, false, stroke)
    }

    // 3. Inner Tilted 5-Stop Metallic Gimbaled Harvester Ring
    val innerForgeRingR = stationRadius * 0.78f
    c.save()
    c.translate(cx, cy)
    c.rotate((timeSec * 22f) % 360f)
    c.scale(1.0f, 0.64f)
    stroke.strokeWidth = (stationRadius * 0.068f).coerceAtLeast(3.2f)
    stroke.shader =
      LinearGradient(
        -innerForgeRingR,
        -innerForgeRingR,
        innerForgeRingR,
        innerForgeRingR,
        intArrayOf(
          Color.rgb(15, 23, 42),
          Color.rgb(71, 85, 105),
          Color.rgb(226, 232, 240),
          Color.rgb(51, 65, 85),
          Color.rgb(11, 18, 32),
        ),
        floatArrayOf(0f, 0.28f, 0.50f, 0.74f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(0f, 0f, innerForgeRingR, stroke)
    stroke.shader = null
    stroke.strokeWidth = (stationRadius * 0.016f).coerceAtLeast(1.0f)
    stroke.color = Color.argb(230, 2, 6, 23)
    c.drawCircle(0f, 0f, innerForgeRingR + stationRadius * 0.034f, stroke)
    c.drawCircle(0f, 0f, innerForgeRingR - stationRadius * 0.034f, stroke)
    stroke.color = sunPrimary
    for (v in 0 until 8) {
      val va = v * (twoPi / 8f)
      c.drawLine(
        cos(va) * (innerForgeRingR - stationRadius * 0.03f),
        sin(va) * (innerForgeRingR - stationRadius * 0.03f),
        cos(va) * (innerForgeRingR + stationRadius * 0.03f),
        sin(va) * (innerForgeRingR + stationRadius * 0.03f),
        stroke,
      )
    }
    c.restore()

    // 4. Outer Primary 5-Stop Metallic Containment Ring (`0.94f * stationRadius`)
    val outerForgeRingR = stationRadius * 0.94f
    val bandW = (stationRadius * 0.088f).coerceAtLeast(4.0f)
    stroke.strokeWidth = bandW
    stroke.shader =
      LinearGradient(
        cx - outerForgeRingR,
        cy - outerForgeRingR,
        cx + outerForgeRingR,
        cy + outerForgeRingR,
        intArrayOf(
          blendStationRgb(Color.rgb(15, 23, 42), sunPrimary, 0.20f),
          Color.rgb(51, 65, 85),
          Color.rgb(226, 232, 240),
          blendStationRgb(Color.rgb(71, 85, 105), sunSecondary, 0.20f),
          Color.rgb(11, 18, 32),
        ),
        floatArrayOf(0f, 0.28f, 0.48f, 0.74f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(cx, cy, outerForgeRingR, stroke)
    stroke.shader = null

    stroke.strokeWidth = (stationRadius * 0.018f).coerceAtLeast(1.1f)
    stroke.color = Color.argb(235, 2, 6, 23)
    c.drawCircle(cx, cy, outerForgeRingR + bandW * 0.5f, stroke)
    c.drawCircle(cx, cy, outerForgeRingR - bandW * 0.5f, stroke)

    // 12 Collector Pylons & Glowing Energy Conduits around the Containment Ring
    for (node in 0 until 12) {
      val na = -timeSec * 0.28f + node * (twoPi / 12f)
      val ca = cos(na)
      val sa = sin(na)
      val rIn = outerForgeRingR - bandW * 0.62f
      val rOut = outerForgeRingR + bandW * 0.46f
      stroke.strokeWidth = (stationRadius * 0.024f).coerceAtLeast(1.3f)
      stroke.color = Color.rgb(30, 41, 59)
      c.drawLine(cx + ca * rIn, cy + sa * rIn, cx + ca * rOut, cy + sa * rOut, stroke)
      fill.color = if (node % 2 == 0) sunPrimary else sunSecondary
      c.drawCircle(cx + ca * outerForgeRingR, cy + sa * outerForgeRingR, (bandW * 0.22f).coerceAtLeast(1.5f), fill)
    }

    // 4b. Inward-Blooming Stellar Ingress Plumes & Refractive Meniscus Lens Highlights on the Star Forge Core
    drawLocalizedIngressPlumes(
      canvas = c,
      cx = cx,
      cy = cy,
      outerRimR = outerForgeRingR - bandW * 0.52f,
      innerReachR = coreR * 0.92f,
      plumeCount = 6,
      phaseRad = -timeSec * 0.56f,
      outerColor = sunSecondary,
      midColor = sunPrimary,
      coreColor = sunCore,
      fadeAlpha = 0.82f,
      swirlBias = 0.24f,
    )
    drawRefractiveMeniscusRim(
      canvas = c,
      cx = cx,
      cy = cy,
      rimRadius = outerForgeRingR - bandW * 0.48f,
      throatRadius = coreR * 0.82f,
      lightAngleRad = -2.28f + 0.08f * sin(timeSec * 0.7f),
      rimTintColor = sunPrimary,
      secondaryTintColor = sunSecondary,
      fadeAlpha = 0.90f,
      strokeScale = 0.95f,
    )

    // 5. Orbiting Holographic Ring Emitting "STAR FORGE" Letters
    val holoOrbitR = stationRadius * 1.13f
    arcRect.set(cx - holoOrbitR, cy - holoOrbitR, cx + holoOrbitR, cy + holoOrbitR)
    stroke.strokeWidth = (stationRadius * 0.020f).coerceAtLeast(1.2f)
    stroke.color = Color.argb(135, Color.red(sunPrimary), Color.green(sunPrimary), Color.blue(sunPrimary))
    c.drawCircle(cx, cy, holoOrbitR, stroke)

    if (isSelected) {
      stroke.strokeWidth = (stationRadius * 0.028f).coerceAtLeast(1.8f)
      stroke.color = Color.rgb(250, 204, 21)
      c.drawCircle(cx, cy, stationRadius * 1.24f, stroke)
    }

    val title = "STAR FORGE"
    val letterSize = (stationRadius * 0.135f).coerceIn(9f, 32f)
    dysonLetterPaint.textSize = letterSize
    val baseArcDeg = -90f + sin(timeSec * 0.85f) * 8f
    val spanDeg = 108f
    val startDeg = baseArcDeg - spanDeg * 0.5f
    val stepDeg = spanDeg / (title.length - 1).coerceAtLeast(1).toFloat()

    for (i in title.indices) {
      val ch = title[i]
      if (ch == ' ') continue
      val deg = startDeg + i * stepDeg
      val rad = (deg * PI.toFloat()) / 180f
      val lx = cx + cos(rad) * holoOrbitR
      val ly = cy + sin(rad) * holoOrbitR
      c.save()
      c.translate(lx, ly)
      c.rotate(deg + 90f)
      dysonLetterPaint.color = Color.argb(195, 2, 6, 23)
      c.drawText(ch.toString(), 1.2f, 1.2f, dysonLetterPaint)
      dysonLetterPaint.color = if (i < 4) Color.rgb(0, 245, 212) else Color.rgb(250, 204, 21)
      c.drawText(ch.toString(), 0f, 0f, dysonLetterPaint)
      c.restore()
    }
  }

  /**
   * Returns a cached `192x192` 5-stop metallic `NEXUS`-station-styled Hub module emblem bitmap
   * keyed by module, equipped hull, trim style, visual forge revision, and Syndicate crest recipe.
   */
  fun getNexusHubModuleEmblemBitmap(
    moduleKey: String,
    activeShipId: Int = 1,
    crestRecipe: SyndicateCrestRecipe = RiftVisualForgeState.activeSyndicateCrestRecipe,
    syndicateTag: String = "",
    sizePx: Int = 192,
  ): Bitmap {
    val cleanKey = moduleKey.trim().uppercase()
    val cleanShip = activeShipId.coerceIn(1, 10)
    val cleanSize = sizePx.coerceIn(96, 384)
    val cleanTag = syndicateTag.trim().take(4)
    val cacheKey =
      "$cleanKey:$cleanShip:$spriteVisualRevision:$customShip9Version:$activeHullTrimStyle:${crestRecipe.hashCode()}:$cleanTag:$cleanSize"
    synchronized(cacheLock) {
      nexusHubModuleEmblemCache[cacheKey]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
    }
    val baked =
      bakeNexusHubModuleEmblem(
        moduleKey = cleanKey,
        activeShipId = cleanShip,
        crestRecipe = crestRecipe,
        syndicateTag = cleanTag,
        sizePx = cleanSize,
      )
    synchronized(cacheLock) {
      nexusHubModuleEmblemCache[cacheKey]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
      if (nexusHubModuleEmblemCache.size > 36) {
        nexusHubModuleEmblemCache.clear()
      }
      nexusHubModuleEmblemCache[cacheKey] = baked
      return baked
    }
  }

  /**
   * Bakes one of the 6 `192x192` `NEXUS`-Station-Styled Metallic Hub Module Emblems (~88% bounds fill)
   * using the 5-stop brushed gunmetal/titanium armor shading (`#0B1220 -> #1E293B -> #94A3B8 -> #334155 -> #0F172A`),
   * `#020617` silhouette outlines, sunlit `#F8FAFC` specular bevels, recessed dark vents, lit micro-windows,
   * and 3D-tilted glowing holographic rings:
   * - `"HANGAR"` (`SHIPS & BUILDS`): Armored octagonal orbital docking gantry + 4 clamp pylons + 3D cyan scanner arc cradling live equipped ship sprite.
   * - `"CONDUIT"` (`RANKS & QUESTS`): Brushed titanium & solar-gold Harmonic Resonance Citadel Spire + 3-tier wings + 3D holo-ring + glowing `RiftShardGemIcon` heart.
   * - `"FORGE"` (`SKINS & AUDIO`): Gunmetal & violet Orbital Foundry Crucible + 4 curved Rift Station manipulator claws + 3D blueprint ring + equalizer light bars.
   * - `"COMMS"` (`SUBSPACE COMMS`): Armored Subspace Transponder Dish & Comms Relay Core + twin sensor spires + 3D holographic comm-wave arcs.
   * - `"CITADEL"` (`SYNDICATES & SQUADS`): Heavy titanium & solar-gold Syndicate Bastion Ring + 4 armored war pylons framing `bakeSyndicateCrestBitmap`.
   * - `"ARCHIVE"` (`STATS & CODEX`): Gunmetal & emerald Black-Box Holocron Vault + beveled octagonal armor plates + dual counter-rotating 3D astrolabe holo-rings.
   */
  fun bakeNexusHubModuleEmblem(
    moduleKey: String,
    activeShipId: Int = 1,
    crestRecipe: SyndicateCrestRecipe = RiftVisualForgeState.activeSyndicateCrestRecipe,
    syndicateTag: String = "",
    sizePx: Int = 192,
  ): Bitmap {
    val sz = sizePx.coerceIn(96, 384)
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sz * 0.5f
    val cy = sz * 0.5f
    val r = sz * 0.44f
    val u = sz / 192f

    val (accentMain, accentSecondary) =
      when (moduleKey.uppercase()) {
        "HANGAR" -> Color.rgb(56, 189, 248) to Color.rgb(0, 245, 212)
        "CONDUIT" -> Color.rgb(250, 204, 21) to Color.rgb(0, 245, 212)
        "FORGE" -> Color.rgb(0, 245, 212) to Color.rgb(192, 132, 252)
        "COMMS" -> Color.rgb(0, 245, 212) to Color.rgb(250, 204, 21)
        "CITADEL" -> Color.rgb(250, 204, 21) to Color.rgb(56, 189, 248)
        else -> Color.rgb(52, 211, 153) to Color.rgb(56, 189, 248)
      }

    // 5-stop brushed gunmetal/titanium armor gradient (#0B1220 -> #1E293B -> #94A3B8 -> #334155 -> #0F172A)
    val stop0 = blendStationRgb(Color.rgb(11, 18, 32), accentMain, 0.14f)
    val stop1 = blendStationRgb(Color.rgb(30, 41, 59), accentMain, 0.12f)
    val stop2 = blendStationRgb(Color.rgb(148, 163, 184), Color.rgb(226, 232, 240), 0.42f)
    val stop3 = blendStationRgb(Color.rgb(51, 65, 85), accentSecondary, 0.12f)
    val stop4 = Color.rgb(15, 23, 42)

    val armorPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.92f,
            cy - r * 0.92f,
            cx + r * 0.92f,
            cy + r * 0.92f,
            intArrayOf(stop0, stop1, stop2, stop3, stop4),
            floatArrayOf(0f, 0.28f, 0.48f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val upperPlatePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.65f,
            cy - r * 0.65f,
            cx + r * 0.65f,
            cy + r * 0.65f,
            intArrayOf(
              blendStationRgb(Color.rgb(30, 41, 59), accentMain, 0.22f),
              Color.rgb(226, 232, 240),
              blendStationRgb(Color.rgb(51, 65, 85), accentSecondary, 0.20f),
              Color.rgb(11, 18, 32),
            ),
            floatArrayOf(0f, 0.36f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val goldTrimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.55f,
            cy - r * 0.55f,
            cx + r * 0.55f,
            cy + r * 0.55f,
            intArrayOf(
              Color.rgb(120, 53, 15),
              Color.rgb(245, 158, 11),
              Color.rgb(254, 240, 138),
              Color.rgb(180, 83, 9),
            ),
            floatArrayOf(0f, 0.35f, 0.56f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val darkOutlinePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * u
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(240, 2, 6, 23)
      }

    val seamPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.25f * u
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(195, 9, 14, 28)
      }

    val bevelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.45f * u
        strokeCap = Paint.Cap.ROUND
        shader =
          LinearGradient(
            cx - r,
            cy - r,
            cx + r * 0.55f,
            cy + r * 0.55f,
            intArrayOf(
              Color.argb(235, 248, 250, 252),
              Color.argb(145, Color.red(accentMain), Color.green(accentMain), Color.blue(accentMain)),
              Color.argb(24, 15, 23, 42),
            ),
            floatArrayOf(0f, 0.46f, 1f),
            Shader.TileMode.CLAMP,
          )
      }

    val recessPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(230, 5, 10, 22)
      }

    val dropShadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(155, 2, 6, 18)
      }

    val holoStrokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
      }

    val glowFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val windowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val arcRect = RectF()

    // Soft radial ambient volumetric halo behind the station module
    glowFillPaint.shader =
      RadialGradient(
        cx,
        cy,
        r * 1.06f,
        intArrayOf(
          Color.argb(86, Color.red(accentMain), Color.green(accentMain), Color.blue(accentMain)),
          Color.argb(38, Color.red(accentSecondary), Color.green(accentSecondary), Color.blue(accentSecondary)),
          Color.argb(0, 2, 6, 23),
        ),
        floatArrayOf(0f, 0.62f, 1f),
        Shader.TileMode.CLAMP,
      )
    c.drawCircle(cx, cy, r * 1.06f, glowFillPaint)
    glowFillPaint.shader = null

    fun drawPolygonRing(sides: Int, outerR: Float, innerR: Float, rotOffsetRad: Float = 0f, fill: Paint = armorPaint) {
      val ringPath = Path().apply { fillType = Path.FillType.EVEN_ODD }
      for (i in 0 until sides) {
        val a = rotOffsetRad + i * (2f * PI.toFloat() / sides)
        val px = cx + cos(a) * outerR
        val py = cy + sin(a) * outerR
        if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
      }
      ringPath.close()
      if (innerR > 1f) {
        for (i in 0 until sides) {
          val a = rotOffsetRad + i * (2f * PI.toFloat() / sides)
          val px = cx + cos(a) * innerR
          val py = cy + sin(a) * innerR
          if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
        }
        ringPath.close()
      }
      c.save()
      c.translate(2.5f * u, 3.5f * u)
      c.drawPath(ringPath, dropShadowPaint)
      c.restore()
      c.drawPath(ringPath, fill)
      c.drawPath(ringPath, darkOutlinePaint)
      c.drawPath(ringPath, bevelPaint)
    }

    fun drawTiltedHoloRing(
      tiltDeg: Float,
      squashY: Float,
      ringR: Float,
      colA: Int,
      colB: Int,
      segments: Int = 4,
      sweepDeg: Float = 56f,
    ) {
      c.save()
      c.translate(cx, cy)
      c.rotate(tiltDeg)
      c.scale(1f, squashY)
      arcRect.set(-ringR, -ringR, ringR, ringR)
      holoStrokePaint.strokeWidth = 5.4f * u
      holoStrokePaint.color = Color.argb(66, Color.red(colA), Color.green(colA), Color.blue(colA))
      c.drawOval(arcRect, holoStrokePaint)

      holoStrokePaint.strokeWidth = 2.3f * u
      holoStrokePaint.color = Color.argb(230, Color.red(colA), Color.green(colA), Color.blue(colA))
      val step = 360f / segments.coerceAtLeast(1)
      for (s in 0 until segments) {
        c.drawArc(arcRect, s * step + 12f, sweepDeg, false, holoStrokePaint)
      }

      val innerR = ringR * 0.86f
      arcRect.set(-innerR, -innerR, innerR, innerR)
      holoStrokePaint.strokeWidth = 1.55f * u
      holoStrokePaint.color = Color.argb(205, Color.red(colB), Color.green(colB), Color.blue(colB))
      for (s in 0 until (segments + 2)) {
        c.drawArc(arcRect, s * (360f / (segments + 2)) - 18f, 28f, false, holoStrokePaint)
      }

      arcRect.set(-ringR, -ringR, ringR, ringR)
      holoStrokePaint.strokeWidth = 2.6f * u
      holoStrokePaint.color = Color.argb(235, 255, 255, 255)
      c.drawArc(arcRect, -38f, 20f, false, holoStrokePaint)
      c.restore()
    }

    when (moduleKey.uppercase()) {
      "HANGAR" -> {
        // 1. Armored Octagonal Orbital Docking Gantry Ring + Recessed Launch Bay
        c.drawCircle(cx, cy, r * 0.72f, recessPaint)
        holoStrokePaint.strokeWidth = 1.2f * u
        holoStrokePaint.color = Color.argb(85, 56, 189, 248)
        c.drawCircle(cx, cy, r * 0.56f, holoStrokePaint)
        c.drawLine(cx - r * 0.62f, cy, cx + r * 0.62f, cy, holoStrokePaint)
        c.drawLine(cx, cy - r * 0.62f, cx, cy + r * 0.62f, holoStrokePaint)

        drawPolygonRing(
          sides = 8,
          outerR = r * 0.96f,
          innerR = r * 0.68f,
          rotOffsetRad = (PI / 8.0).toFloat(),
          fill = armorPaint,
        )

        // Radial armor panel seams & lit deck micro-windows around gantry
        for (i in 0 until 8) {
          val a = (PI / 8.0).toFloat() + i * (PI.toFloat() * 0.25f)
          val ca = cos(a)
          val sa = sin(a)
          c.drawLine(cx + ca * r * 0.69f, cy + sa * r * 0.69f, cx + ca * r * 0.95f, cy + sa * r * 0.95f, seamPaint)
          val midA = a + (PI.toFloat() * 0.125f)
          val wx = cx + cos(midA) * (r * 0.82f)
          val wy = cy + sin(midA) * (r * 0.82f)
          windowPaint.color = if (i % 2 == 0) Color.rgb(0, 245, 212) else Color.rgb(250, 204, 21)
          c.drawCircle(wx, wy, 2.0f * u, windowPaint)
        }

        // 4 Heavy Hydraulic Clamp Pylons (45°, 135°, 225°, 315°)
        for (k in 0 until 4) {
          val deg = 45f + k * 90f
          c.save()
          c.translate(cx, cy)
          c.rotate(deg)
          val clampPath =
            Path().apply {
              moveTo(r * 0.54f, -7.5f * u)
              lineTo(r * 1.00f, -11.5f * u)
              lineTo(r * 1.00f, 11.5f * u)
              lineTo(r * 0.54f, 7.5f * u)
              close()
            }
          c.drawPath(clampPath, upperPlatePaint)
          c.drawPath(clampPath, darkOutlinePaint)
          c.drawPath(clampPath, bevelPaint)
          windowPaint.color = Color.rgb(0, 245, 212)
          c.drawCircle(r * 0.60f, 0f, 2.4f * u, windowPaint)
          c.restore()
        }

        // 2. Live Equipped Ship Sprite angled at -35° with glowing twin ion thrusters
        val shipBmp = getShipSprite(shipId = activeShipId.coerceIn(1, 10), isAllied = true, isHitFlashing = false)
        c.save()
        c.translate(cx, cy)
        c.rotate(-35f)
        // Twin ion exhaust plumes trailing aft (-X in ship sprite space)
        for (vyOff in floatArrayOf(-8.5f * u, 8.5f * u)) {
          glowFillPaint.shader =
            LinearGradient(
              -r * 0.18f,
              vyOff,
              -r * 0.72f,
              vyOff,
              intArrayOf(
                Color.argb(245, 255, 255, 255),
                Color.argb(215, 0, 245, 212),
                Color.argb(0, 56, 189, 248),
              ),
              floatArrayOf(0f, 0.42f, 1f),
              Shader.TileMode.CLAMP,
            )
          val plumeRect = RectF(-r * 0.70f, vyOff - 4.2f * u, -r * 0.14f, vyOff + 4.2f * u)
          c.drawRoundRect(plumeRect, 4f * u, 4f * u, glowFillPaint)
        }
        glowFillPaint.shader = null

        val shipDrawDiameter = sz * 0.68f
        val shipHalf = shipDrawDiameter * 0.5f
        val dstShip = RectF(-shipHalf + 3f * u, -shipHalf, shipHalf + 3f * u, shipHalf)
        val shadowRect = RectF(dstShip.left + 3f * u, dstShip.top + 4f * u, dstShip.right + 3f * u, dstShip.bottom + 4f * u)
        val shadowTint =
          Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(Color.argb(165, 2, 6, 18), PorterDuff.Mode.SRC_IN)
          }
        c.drawBitmap(shipBmp, null, shadowRect, shadowTint)
        c.drawBitmap(shipBmp, null, dstShip, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        c.restore()

        // 3. Forefront 3D-Tilted Cyan Holographic Scanner Arc
        drawTiltedHoloRing(
          tiltDeg = -22f,
          squashY = 0.46f,
          ringR = r * 0.88f,
          colA = Color.rgb(0, 245, 212),
          colB = Color.rgb(56, 189, 248),
          segments = 4,
          sweepDeg = 52f,
        )
      }

      "CONDUIT" -> {
        // 1. Brushed Titanium & Solar-Gold 3-Tier Harmonic Winged Citadel Spire
        for (tier in 0..2) {
          val spanX = r * (0.96f - tier * 0.18f)
          val topY = cy - r * (0.46f - tier * 0.16f)
          val botY = cy + r * (0.28f + tier * 0.12f)
          val wingPath =
            Path().apply {
              moveTo(cx, topY + 14f * u)
              lineTo(cx - spanX, topY)
              lineTo(cx - spanX * 0.78f, botY * 0.5f + topY * 0.5f + 16f * u)
              lineTo(cx, botY)
              lineTo(cx + spanX * 0.78f, botY * 0.5f + topY * 0.5f + 16f * u)
              lineTo(cx + spanX, topY)
              close()
            }
          c.save()
          c.translate(2f * u, 3f * u)
          c.drawPath(wingPath, dropShadowPaint)
          c.restore()
          c.drawPath(wingPath, if (tier == 1) goldTrimPaint else armorPaint)
          c.drawPath(wingPath, darkOutlinePaint)
          c.drawPath(wingPath, bevelPaint)
        }

        // Central Vertical Armored Harmonic Obelisk Spine
        val spirePath =
          Path().apply {
            moveTo(cx, cy - r * 0.98f)
            lineTo(cx + r * 0.24f, cy - r * 0.34f)
            lineTo(cx + r * 0.19f, cy + r * 0.76f)
            lineTo(cx, cy + r * 0.98f)
            lineTo(cx - r * 0.19f, cy + r * 0.76f)
            lineTo(cx - r * 0.24f, cy - r * 0.34f)
            close()
          }
        c.drawPath(spirePath, upperPlatePaint)
        c.drawPath(spirePath, darkOutlinePaint)
        c.drawPath(spirePath, bevelPaint)

        // Recessed Dark Vents & Lit Solar-Gold / Cyan Spire Deck Windows
        c.drawRoundRect(RectF(cx - 5f * u, cy - r * 0.74f, cx + 5f * u, cy - r * 0.44f), 2.5f * u, 2.5f * u, recessPaint)
        for (wIdx in -2..2) {
          if (wIdx == 0) continue
          windowPaint.color = if (wIdx % 2 == 0) Color.rgb(250, 204, 21) else Color.rgb(0, 245, 212)
          c.drawCircle(cx + wIdx * 6.5f * u, cy + r * 0.54f, 2.0f * u, windowPaint)
        }

        // 3D-Tilted Gold/Cyan Harmonic Holo-Ring
        drawTiltedHoloRing(
          tiltDeg = -18f,
          squashY = 0.42f,
          ringR = r * 0.90f,
          colA = Color.rgb(250, 204, 21),
          colB = Color.rgb(0, 245, 212),
          segments = 6,
          sweepDeg = 38f,
        )

        // Faceted Prismatic Rift Shard Gem Heart at Spire Core
        c.drawCircle(cx, cy - 2f * u, r * 0.31f, recessPaint)
        drawRiftShardGemIcon(c, cx, cy - 2f * u, r * 0.29f, alpha = 255)
      }

      "FORGE" -> {
        // 1. Gunmetal & Violet Orbital Foundry Crucible Collar
        c.drawCircle(cx, cy, r * 0.74f, recessPaint)
        drawPolygonRing(
          sides = 12,
          outerR = r * 0.94f,
          innerR = r * 0.70f,
          rotOffsetRad = (PI / 12.0).toFloat(),
          fill = armorPaint,
        )

        // 4 Curved Rift Station Manipulator Claws Arcing Inward (0°, 90°, 180°, 270°)
        for (i in 0 until 4) {
          c.save()
          c.translate(cx, cy)
          c.rotate(i * 90f + 45f)
          val clawPath =
            Path().apply {
              moveTo(r * 0.92f, -12f * u)
              quadTo(r * 0.64f, -20f * u, r * 0.36f, -6.5f * u)
              lineTo(r * 0.36f, 6.5f * u)
              quadTo(r * 0.64f, 20f * u, r * 0.92f, 12f * u)
              close()
            }
          c.drawPath(clawPath, upperPlatePaint)
          c.drawPath(clawPath, darkOutlinePaint)
          c.drawPath(clawPath, bevelPaint)
          windowPaint.color = Color.rgb(0, 245, 212)
          c.drawCircle(r * 0.40f, 0f, 3.0f * u, windowPaint)
          windowPaint.color = Color.WHITE
          c.drawCircle(r * 0.40f, 0f, 1.4f * u, windowPaint)
          c.restore()
        }

        // 2. Central Audio-Spectrum Equalizer Light Bars + Crucible Energy Core
        val barHeights = floatArrayOf(0.22f, 0.38f, 0.52f, 0.64f, 0.48f, 0.34f, 0.20f)
        val barSpacing = 7.4f * u
        val barW = 4.4f * u
        for (bIdx in barHeights.indices) {
          val bx = cx + (bIdx - 3) * barSpacing
          val bh = r * barHeights[bIdx]
          windowPaint.color =
            when {
              bIdx == 3 -> Color.rgb(250, 204, 21)
              bIdx % 2 == 0 -> Color.rgb(0, 245, 212)
              else -> Color.rgb(192, 132, 252)
            }
          c.drawRoundRect(RectF(bx - barW * 0.5f, cy - bh * 0.5f, bx + barW * 0.5f, cy + bh * 0.5f), 2f * u, 2f * u, windowPaint)
        }

        // 3. 3D-Tilted Cyan/Violet Holographic Blueprint Ring
        drawTiltedHoloRing(
          tiltDeg = 20f,
          squashY = 0.45f,
          ringR = r * 0.86f,
          colA = Color.rgb(0, 245, 212),
          colB = Color.rgb(192, 132, 252),
          segments = 4,
          sweepDeg = 58f,
        )
      }

      "COMMS" -> {
        // 1. Armored Parabolic Subspace Transponder Dish Base (Lower Cradle)
        val dishPath =
          Path().apply {
            moveTo(cx - r * 0.90f, cy + r * 0.08f)
            quadTo(cx, cy + r * 0.92f, cx + r * 0.90f, cy + r * 0.08f)
            lineTo(cx + r * 0.72f, cy - r * 0.06f)
            quadTo(cx, cy + r * 0.54f, cx - r * 0.72f, cy - r * 0.06f)
            close()
          }
        c.save()
        c.translate(2.5f * u, 3.5f * u)
        c.drawPath(dishPath, dropShadowPaint)
        c.restore()
        c.drawPath(dishPath, armorPaint)
        c.drawPath(dishPath, darkOutlinePaint)
        c.drawPath(dishPath, bevelPaint)

        // Armored Subspace Pedestal Keel
        val keelPath =
          Path().apply {
            moveTo(cx - r * 0.34f, cy + r * 0.54f)
            lineTo(cx + r * 0.34f, cy + r * 0.54f)
            lineTo(cx + r * 0.48f, cy + r * 0.92f)
            lineTo(cx - r * 0.48f, cy + r * 0.92f)
            close()
          }
        c.drawPath(keelPath, upperPlatePaint)
        c.drawPath(keelPath, darkOutlinePaint)
        c.drawPath(keelPath, bevelPaint)

        // Twin Vertical Armored Sensor Spires Flanking Comms Relay Core
        for (dir in intArrayOf(-1, 1)) {
          val sx = cx + dir * r * 0.50f
          val towerPath =
            Path().apply {
              moveTo(sx - dir * 4f * u, cy - r * 0.72f)
              lineTo(sx + dir * 11f * u, cy - r * 0.46f)
              lineTo(sx + dir * 13f * u, cy + r * 0.28f)
              lineTo(sx - dir * 5f * u, cy + r * 0.22f)
              close()
            }
          c.drawPath(towerPath, upperPlatePaint)
          c.drawPath(towerPath, darkOutlinePaint)
          c.drawPath(towerPath, bevelPaint)
          windowPaint.color = Color.rgb(0, 245, 212)
          c.drawCircle(sx + dir * 3f * u, cy - r * 0.28f, 2.1f * u, windowPaint)
          windowPaint.color = Color.rgb(250, 204, 21)
          c.drawCircle(sx + dir * 4f * u, cy - r * 0.04f, 2.1f * u, windowPaint)
        }

        // Lit Promenade Micro-Windows Along Dish Rim
        for (w in -3..3) {
          val wx = cx + w * (r * 0.20f)
          val wy = cy + r * 0.36f - (w * w) * 1.9f * u
          windowPaint.color = if (w % 2 == 0) Color.rgb(0, 245, 212) else Color.rgb(250, 204, 21)
          c.drawCircle(wx, wy, 2.1f * u, windowPaint)
        }

        // Central Subspace Comms Citadel Core Sphere
        c.drawCircle(cx, cy - r * 0.08f, r * 0.26f, recessPaint)
        glowFillPaint.shader =
          RadialGradient(
            cx - 4f * u,
            cy - r * 0.08f - 4f * u,
            r * 0.24f,
            intArrayOf(
              Color.WHITE,
              Color.rgb(0, 245, 212),
              Color.rgb(2, 132, 199),
            ),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP,
          )
        c.drawCircle(cx, cy - r * 0.08f, r * 0.21f, glowFillPaint)
        glowFillPaint.shader = null
        c.drawCircle(cx, cy - r * 0.08f, r * 0.24f, darkOutlinePaint)

        // 3 Concentric Holographic Subspace Comm-Wave Arcs Radiating Upward
        for (wave in 1..3) {
          val wr = r * (0.34f + wave * 0.19f)
          arcRect.set(cx - wr, cy - r * 0.08f - wr, cx + wr, cy - r * 0.08f + wr)
          holoStrokePaint.strokeWidth = (3.0f - wave * 0.55f) * u
          holoStrokePaint.color =
            if (wave == 2) Color.argb(225, 250, 204, 21) else Color.argb(235 - wave * 35, 0, 245, 212)
          c.drawArc(arcRect, -138f, 96f, false, holoStrokePaint)
        }
      }

      "CITADEL" -> {
        // 1. Heavy Titanium & Solar-Gold Syndicate Bastion Ring
        c.drawCircle(cx, cy, r * 0.72f, recessPaint)
        drawPolygonRing(
          sides = 8,
          outerR = r * 0.96f,
          innerR = r * 0.68f,
          rotOffsetRad = 0f,
          fill = armorPaint,
        )

        // 4 Armored Cardinal War Pylons (0°, 90°, 180°, 270°) with Solar-Gold Chevrons
        for (pIdx in 0 until 4) {
          c.save()
          c.translate(cx, cy)
          c.rotate(pIdx * 90f)
          val bastionPylon =
            Path().apply {
              moveTo(r * 0.62f, -12f * u)
              lineTo(r * 1.02f, -8f * u)
              lineTo(r * 1.05f, 0f)
              lineTo(r * 1.02f, 8f * u)
              lineTo(r * 0.62f, 12f * u)
              close()
            }
          c.drawPath(bastionPylon, goldTrimPaint)
          c.drawPath(bastionPylon, darkOutlinePaint)
          c.drawPath(bastionPylon, bevelPaint)
          windowPaint.color = Color.rgb(56, 189, 248)
          c.drawCircle(r * 0.80f, 0f, 2.5f * u, windowPaint)
          c.restore()
        }

        // 3D-Tilted Gold/Cyan Tactical Ring Behind Crest
        drawTiltedHoloRing(
          tiltDeg = -16f,
          squashY = 0.44f,
          ringR = r * 0.88f,
          colA = Color.rgb(250, 204, 21),
          colB = Color.rgb(56, 189, 248),
          segments = 4,
          sweepDeg = 48f,
        )

        // 2. Pilot's Forged SyndicateCrestBitmap Framed at Dead Center
        val crestPx = (sz * 0.58f).roundToInt().coerceAtLeast(64)
        val crestBmp = bakeSyndicateCrestBitmap(recipe = crestRecipe, tagText = syndicateTag, sizePx = crestPx)
        val halfCrest = crestPx * 0.5f
        val dstCrest = RectF(cx - halfCrest, cy - halfCrest, cx + halfCrest, cy + halfCrest)
        c.drawBitmap(crestBmp, null, dstCrest, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
      }

      else -> {
        // "ARCHIVE" (STATS & CODEX): Gunmetal & Emerald Black-Box Holocron Vault + Dual Astrolabe Holo-Rings
        c.drawCircle(cx, cy, r * 0.72f, recessPaint)
        drawPolygonRing(
          sides = 8,
          outerR = r * 0.94f,
          innerR = r * 0.66f,
          rotOffsetRad = (PI / 8.0).toFloat(),
          fill = armorPaint,
        )

        // Inner Beveled Octagonal Black-Box Data Vault Plates
        val vaultR = r * 0.50f
        val vaultPath = Path()
        for (i in 0 until 8) {
          val a = i * (PI.toFloat() * 0.25f)
          val px = cx + cos(a) * vaultR
          val py = cy + sin(a) * vaultR
          if (i == 0) vaultPath.moveTo(px, py) else vaultPath.lineTo(px, py)
        }
        vaultPath.close()
        c.drawPath(vaultPath, upperPlatePaint)
        c.drawPath(vaultPath, darkOutlinePaint)
        c.drawPath(vaultPath, bevelPaint)

        // Vault Seam Crossbars & Emerald/Cyan Status Micro-Windows
        for (i in 0 until 4) {
          val a = i * (PI.toFloat() * 0.5f) + (PI.toFloat() * 0.25f)
          c.drawLine(
            cx + cos(a) * (vaultR * 0.42f),
            cy + sin(a) * (vaultR * 0.42f),
            cx + cos(a) * (r * 0.92f),
            cy + sin(a) * (r * 0.92f),
            seamPaint,
          )
          windowPaint.color = if (i % 2 == 0) Color.rgb(52, 211, 153) else Color.rgb(56, 189, 248)
          c.drawCircle(cx + cos(a) * (r * 0.79f), cy + sin(a) * (r * 0.79f), 2.4f * u, windowPaint)
        }

        // Dual Counter-Rotating 3D-Tilted Emerald/Cyan Astrolabe Holo-Rings
        drawTiltedHoloRing(
          tiltDeg = 26f,
          squashY = 0.44f,
          ringR = r * 0.88f,
          colA = Color.rgb(52, 211, 153),
          colB = Color.rgb(56, 189, 248),
          segments = 4,
          sweepDeg = 54f,
        )
        drawTiltedHoloRing(
          tiltDeg = -26f,
          squashY = 0.44f,
          ringR = r * 0.78f,
          colA = Color.rgb(56, 189, 248),
          colB = Color.rgb(250, 204, 21),
          segments = 3,
          sweepDeg = 62f,
        )

        // Glowing Crystalline Holocron Data Core
        val coreR = r * 0.24f
        val diamondCore =
          Path().apply {
            moveTo(cx, cy - coreR * 1.18f)
            lineTo(cx + coreR, cy)
            lineTo(cx, cy + coreR * 1.18f)
            lineTo(cx - coreR, cy)
            close()
          }
        glowFillPaint.shader =
          RadialGradient(
            cx - 3f * u,
            cy - 4f * u,
            coreR * 1.2f,
            intArrayOf(
              Color.WHITE,
              Color.rgb(52, 211, 153),
              Color.rgb(6, 95, 70),
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
          )
        c.drawPath(diamondCore, glowFillPaint)
        glowFillPaint.shader = null
        c.drawPath(diamondCore, darkOutlinePaint)
      }
    }

    return bmp
  }

  /**
   * Registers the application [Context] so [getHubMenu3dAssetBitmap] can decode authored high-DPI
   * `drawable-nodpi` PNG/WebP Hub 3D assets before falling back to dark-metallic procedural renders.
   */
  fun initHubAssetContext(context: Context) {
    val appCtx = context.applicationContext ?: context
    val persistedLowGraphics =
      runCatching { com.example.data.LocalPilotPrefs(appCtx).isLowGraphicsMode() }.getOrDefault(false)
    synchronized(cacheLock) {
      if (hubAssetContext == null || hubAssetContext !== appCtx) {
        lowGraphicsMode = persistedLowGraphics
        activeShipArtSet = 1
        hubAssetContext = appCtx
        hub3dAssetCache.clear()
        hubAuthoredDrawablePresent.clear()
        drawableResIdCache.clear()
        brawl3dMenuIconCache.clear()
        trimmedShipSpriteCache.clear()
        authoredShipLayer1BaseCache.clear()
        authoredShipLayer2FluxCache.clear()
        authoredShipOutlineLayerCache.clear()
        authoredShipArmorLayerCache.clear()
        authoredShipCompositeBaseCache.clear()
        authoredShipLayer3GlowCache.clear()
        authoredShipLayer3CoreFxCache.clear()
        authoredShipCoreSocketCache.clear()
        shipRelightBundleCache.clear()
        spaceObstacleBitmapCache.clear()
        obstacleRelightBundleCache.clear()
        primaryWeaponIconCache.clear()
        secondaryAbilityIconCache.clear()
        customBuffIconCache.clear()
        stationRelightBundle = null
        supplyPodRelightBundle = null
        clearArenaParallaxBgCacheLocked()
        resonanceIconBitmap = bake3dResonanceCrestIcon(64)
        riftShardIconBitmap = bake3dRiftShardIcon(64)
        safeZoneStationBitmap = bakeSafeZoneNexusStationBitmap(384)
        supplyPodFrameBitmap = bakeSupplyPodFrameBitmap(160)
        prebakeWeaponEmblemCachesLocked()
        customShip9Version++
        spriteVisualRevision++
      }
    }
  }

  private fun clearArenaParallaxBgCacheLocked() {
    arenaParallaxDeepLoaded = false
    arenaParallaxDeepBitmap = null
  }

  /**
   * Softly feathers all four edges of an authored deep-space backdrop once at load time using an
   * aspect-matched elliptical radial mask so its perimeter dissolves seamlessly into the procedural
   * abyssal space gradient with zero edge seams or distortion.
   */
  private fun featherArenaBackdropEdges(source: Bitmap): Bitmap {
    if (source.isRecycled || source.width <= 4 || source.height <= 4) return source
    return runCatching {
      val w = source.width
      val h = source.height
      val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      val c = Canvas(out)
      val drawPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
      c.drawBitmap(source, 0f, 0f, drawPaint)
      val cx = w * 0.5f
      val cy = h * 0.5f
      val maskMatrix =
        Matrix().apply {
          setScale(cx.coerceAtLeast(1f), cy.coerceAtLeast(1f))
          postTranslate(cx, cy)
        }
      val maskShader =
        RadialGradient(
          0f,
          0f,
          1f,
          intArrayOf(
            Color.argb(255, 255, 255, 255),
            Color.argb(242, 255, 255, 255),
            Color.argb(135, 255, 255, 255),
            Color.argb(0, 255, 255, 255),
          ),
          floatArrayOf(0f, 0.58f, 0.84f, 0.99f),
          Shader.TileMode.CLAMP,
        ).apply {
          setLocalMatrix(maskMatrix)
        }
      val maskPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
          shader = maskShader
        }
      c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), maskPaint)
      source.recycle()
      out
    }.getOrElse { source }
  }

  private fun decodeAspectPreservedBackdrop(
    resName: String,
    maxEdgePx: Int,
  ): Bitmap? {
    if (lowGraphicsMode) return null
    val ctx = hubAssetContext ?: return null
    val cachedId = synchronized(cacheLock) { drawableResIdCache[resName] }
    val resId =
      if (cachedId != null) {
        cachedId
      } else {
        val lookedUp =
          try {
            ctx.resources.getIdentifier(resName, "drawable", ctx.packageName)
          } catch (_: Throwable) {
            0
          }
        synchronized(cacheLock) {
          drawableResIdCache[resName] = lookedUp
        }
        lookedUp
      }
    if (resId == 0) return null
    return try {
      val opts =
        BitmapFactory.Options().apply {
          inScaled = false
          inPreferredConfig = Bitmap.Config.ARGB_8888
        }
      val raw = BitmapFactory.decodeResource(ctx.resources, resId, opts) ?: return null
      if (raw.width <= 0 || raw.height <= 0) {
        raw.recycle()
        return null
      }
      val safeMax = maxEdgePx.coerceIn(64, 1280)
      val maxDim = max(raw.width, raw.height)
      val targetW: Int
      val targetH: Int
      if (maxDim > safeMax) {
        val scale = safeMax.toFloat() / maxDim.toFloat()
        targetW = (raw.width * scale).roundToInt().coerceAtLeast(16)
        targetH = (raw.height * scale).roundToInt().coerceAtLeast(16)
      } else {
        targetW = raw.width
        targetH = raw.height
      }
      val base =
        if (raw.width == targetW && raw.height == targetH && raw.config == Bitmap.Config.ARGB_8888) {
          raw
        } else {
          val resized = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
          val c = Canvas(resized)
          val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
          c.drawBitmap(raw, null, RectF(0f, 0f, targetW.toFloat(), targetH.toFloat()), paint)
          raw.recycle()
          resized
        }
      featherArenaBackdropEdges(base)
    } catch (_: Throwable) {
      null
    }
  }

  /**
   * Returns the cached authored deep-space nebula backdrop (`bg_arena_parallax_deep_3d`) when
   * present and `!lowGraphicsMode`, decoded at its native aspect ratio and elliptically
   * pre-feathered once at load time for seamless blending, or `null` so [RiftArenaView] falls
   * back cleanly to the procedural deep-space nebula and starfield.
   */
  fun getArenaParallaxDeepBitmap(): Bitmap? {
    if (lowGraphicsMode || hubAssetContext == null) return null
    synchronized(cacheLock) {
      if (arenaParallaxDeepLoaded) {
        val cached = arenaParallaxDeepBitmap
        return if (cached != null && !cached.isRecycled) cached else null
      }
    }
    val decoded = decodeAspectPreservedBackdrop("bg_arena_parallax_deep_3d", 1280)
    synchronized(cacheLock) {
      arenaParallaxDeepBitmap = decoded
      arenaParallaxDeepLoaded = true
      return if (decoded != null && !decoded.isRecycled) decoded else null
    }
  }

  /**
   * Intentionally bypassed in rendering paths (`null`) so tiled mid-ground asteroid art never
   * creates cross-seamed blocks on the playfield; [RiftArenaView] renders seamless procedural
   * deep-space dust drifts and rotating asteroid silhouettes instead.
   */
  fun getArenaAsteroidsMidBitmap(): Bitmap? = null

  private fun tryDecodeAuthoredDrawable(
    candidateNames: List<String>,
    targetSizePx: Int,
  ): Bitmap? {
    if (lowGraphicsMode) return null
    val ctx = hubAssetContext ?: return null
    val cleanSize = targetSizePx.coerceIn(16, 1024)
    var resolvedResId = 0
    for (name in candidateNames) {
      if (name.isEmpty()) continue
      val cachedId = synchronized(cacheLock) { drawableResIdCache[name] }
      val resId =
        if (cachedId != null) {
          cachedId
        } else {
          val lookedUp =
            try {
              ctx.resources.getIdentifier(name, "drawable", ctx.packageName)
            } catch (_: Throwable) {
              0
            }
          synchronized(cacheLock) {
            drawableResIdCache[name] = lookedUp
          }
          lookedUp
        }
      if (resId != 0) {
        resolvedResId = resId
        break
      }
    }
    if (resolvedResId == 0) return null
    return try {
      val opts =
        BitmapFactory.Options().apply {
          inScaled = false
          inPreferredConfig = Bitmap.Config.ARGB_8888
        }
      val raw = BitmapFactory.decodeResource(ctx.resources, resolvedResId, opts) ?: return null
      if (raw.width <= 0 || raw.height <= 0) {
        raw.recycle()
        return null
      }
      if (raw.width == cleanSize && raw.height == cleanSize && raw.config == Bitmap.Config.ARGB_8888) {
        raw
      } else {
        val scaled = Bitmap.createBitmap(cleanSize, cleanSize, Bitmap.Config.ARGB_8888)
        val c = Canvas(scaled)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        c.drawBitmap(raw, null, RectF(0f, 0f, cleanSize.toFloat(), cleanSize.toFloat()), paint)
        raw.recycle()
        scaled
      }
    } catch (_: Throwable) {
      null
    }
  }

  private fun hub3dDrawableNameForKey(cleanKey: String): String =
    when (cleanKey) {
      "HANGAR_PAD" -> "ic_hub_hangar_pad_3d"
      "RESONANCE" -> "ic_hub_resonance_3d"
      "RESONANCE_CRYSTAL" -> "ic_hub_rift_shard_single_3d"
      "SUBSPACE_COMMS" -> "ic_hub_subspace_comms_3d"
      "ACTIVE_RIFTS" -> "ic_hub_active_rifts_3d"
      "SHARD_STORE" -> "ic_hub_shard_store_3d"
      "RIFT_SHARD_SINGLE" -> "ic_hub_rift_shard_single_3d"
      "OVERWATCH_OUTER" -> "ic_hub_overwatch_outer_3d"
      "OVERWATCH_INNER" -> "ic_hub_overwatch_inner_3d"
      else -> "ic_hub_${cleanKey.lowercase()}_3d"
    }

  /**
   * Returns true if an authored `drawable-nodpi` resource (`ic_hub_*_3d.png` or `.webp`) exists
   * in the app resources for [assetKey].
   */
  fun hasAuthoredHub3dDrawable(assetKey: String): Boolean {
    if (lowGraphicsMode) return false
    val cleanKey = assetKey.trim().uppercase()
    synchronized(cacheLock) {
      hubAuthoredDrawablePresent[cleanKey]?.let { return it }
    }
    val ctx = hubAssetContext ?: return false
    val resName = hub3dDrawableNameForKey(cleanKey)
    val resId =
      try {
        ctx.resources.getIdentifier(resName, "drawable", ctx.packageName)
      } catch (_: Throwable) {
        0
      }
    val present = resId != 0
    synchronized(cacheLock) {
      hubAuthoredDrawablePresent[cleanKey] = present
    }
    return present
  }

  /**
   * Asset-first loader for Screen 1 Hub 3D artwork (`HANGAR_PAD`, `RESONANCE`, `SUBSPACE_COMMS`,
   * `ACTIVE_RIFTS`, `SHARD_STORE`, `OVERWATCH_OUTER`, `OVERWATCH_INNER`). Decodes authored
   * `drawable-nodpi` PNG/WebP assets when present, otherwise renders a crisp dark-gunmetal,
   * burnished-gold, and sapphire-cyan hard-surface procedural fallback with zero white washout
   * and zero outer 2D circle rings.
   */
  fun getHubMenu3dAssetBitmap(assetKey: String, sizePx: Int = 256): Bitmap {
    val cleanKey = assetKey.trim().uppercase()
    val cleanSize = sizePx.coerceIn(64, 1024)
    val cacheKey = "$cleanKey:$spriteVisualRevision:$cleanSize"
    synchronized(cacheLock) {
      hub3dAssetCache[cacheKey]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
    }

    val decodedAuthored = tryDecodeAuthoredHub3dDrawable(cleanKey, cleanSize)
    val resolved =
      if (decodedAuthored != null) {
        when (cleanKey) {
          "RESONANCE" -> compositeResonanceCrystalIntoHubBadge(decodedAuthored, cleanSize)
          "OVERWATCH_OUTER" -> compositeResonanceCrystalsIntoOverwatchOuter(decodedAuthored, cleanSize)
          else -> decodedAuthored
        }
      } else {
        bakeHub3dProceduralAssetBitmap(cleanKey, cleanSize)
      }

    synchronized(cacheLock) {
      hub3dAssetCache[cacheKey]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
      if (hub3dAssetCache.size > 32) {
        hub3dAssetCache.clear()
      }
      hub3dAssetCache[cacheKey] = resolved
      return resolved
    }
  }

  /**
   * Routes legacy Hub 3D menu icon calls directly through [getHubMenu3dAssetBitmap].
   */
  fun getBrawl3dMenuIconBitmap(iconKey: String, sizePx: Int = 192): Bitmap =
    getHubMenu3dAssetBitmap(iconKey, sizePx)

  private fun tryDecodeAuthoredHub3dDrawable(cleanKey: String, targetSizePx: Int): Bitmap? {
    if (lowGraphicsMode) return null
    val ctx = hubAssetContext ?: return null
    val resName = hub3dDrawableNameForKey(cleanKey)
    val resId =
      try {
        ctx.resources.getIdentifier(resName, "drawable", ctx.packageName)
      } catch (_: Throwable) {
        0
      }
    synchronized(cacheLock) {
      hubAuthoredDrawablePresent[cleanKey] = (resId != 0)
    }
    if (resId == 0) return null
    return try {
      val opts =
        BitmapFactory.Options().apply {
          inScaled = false
          inPreferredConfig = Bitmap.Config.ARGB_8888
        }
      val raw = BitmapFactory.decodeResource(ctx.resources, resId, opts) ?: return null
      if (raw.width <= 0 || raw.height <= 0) return null
      if (raw.width == targetSizePx && raw.height == targetSizePx && raw.config == Bitmap.Config.ARGB_8888) {
        raw
      } else {
        val scaled = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(scaled)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        c.drawBitmap(raw, null, RectF(0f, 0f, targetSizePx.toFloat(), targetSizePx.toFloat()), paint)
        raw.recycle()
        scaled
      }
    } catch (_: Throwable) {
      null
    }
  }

  internal fun computeOpaqueBoundsRect(bmp: Bitmap, alphaThreshold: Int = 24): Rect {
    val w = bmp.width
    val h = bmp.height
    if (w <= 0 || h <= 0) {
      return Rect(0, 0, w.coerceAtLeast(1), h.coerceAtLeast(1))
    }
    val pixels = IntArray(w * h)
    bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    var minX = w
    var minY = h
    var maxX = -1
    var maxY = -1
    for (y in 0 until h) {
      val rowOffset = y * w
      for (x in 0 until w) {
        val alpha = (pixels[rowOffset + x] ushr 24) and 0xFF
        if (alpha >= alphaThreshold) {
          if (x < minX) minX = x
          if (x > maxX) maxX = x
          if (y < minY) minY = y
          if (y > maxY) maxY = y
        }
      }
    }
    return if (maxX >= minX && maxY >= minY) {
      Rect(minX, minY, maxX + 1, maxY + 1)
    } else {
      Rect(0, 0, w.coerceAtLeast(1), h.coerceAtLeast(1))
    }
  }

  private fun compositeResonanceCrystalIntoHubBadge(baseBmp: Bitmap, cleanSize: Int): Bitmap {
    val mutable =
      if (baseBmp.isMutable && baseBmp.config == Bitmap.Config.ARGB_8888) {
        baseBmp
      } else {
        val copy = baseBmp.copy(Bitmap.Config.ARGB_8888, true)
        baseBmp.recycle()
        copy
      }
    val w = mutable.width
    val h = mutable.height
    if (w > 0 && h > 0) {
      val pixels = IntArray(w * h)
      mutable.getPixels(pixels, 0, w, 0, 0, w, h)
      val yStart = (h * 0.05f).toInt().coerceIn(0, h - 1)
      val yEnd = (h * 0.74f).toInt().coerceIn(0, h - 1)
      val xStart = (w * 0.24f).toInt().coerceIn(0, w - 1)
      val xEnd = (w * 0.76f).toInt().coerceIn(0, w - 1)
      val wf = w.toFloat()
      val hf = h.toFloat()
      for (y in yStart..yEnd) {
        val rowOffset = y * w
        val ny = y.toFloat() / hf
        for (x in xStart..xEnd) {
          val idx = rowOffset + x
          val px = pixels[idx]
          val a = (px ushr 24) and 0xFF
          if (a == 0) continue
          val r = (px ushr 16) and 0xFF
          val g = (px ushr 8) and 0xFF
          val b = px and 0xFF
          val nx = x.toFloat() / wf
          val blueExcess = maxOf(b - r, ((g + b) / 2) - r)
          val inInnerChamber =
            (ny in 0.06f..0.60f && nx in 0.365f..0.635f) ||
              (ny in 0.60f..0.70f && nx in 0.40f..0.60f)
          if (inInnerChamber) {
            if (blueExcess >= 14 || (b >= r - 4 && b >= 125 && g >= 115)) {
              pixels[idx] = 0
            } else if (blueExcess in 5..13) {
              val newA = (a * ((14 - blueExcess) / 10f)).toInt().coerceIn(0, a)
              val newG = minOf(g, r + 4).coerceIn(0, 255)
              val newB = minOf(b, r + 4).coerceIn(0, 255)
              pixels[idx] = Color.argb(newA, r, newG, newB)
            }
          } else if (b > r + 14 && b > 55) {
            val spill = (b - r).coerceAtLeast(0)
            val newB = (b - spill * 0.72f).toInt().coerceIn(0, 255)
            val newG = (g - ((g - r).coerceAtLeast(0) * 0.48f)).toInt().coerceIn(0, 255)
            pixels[idx] = Color.argb(a, r, newG, newB)
          }
        }
      }
      mutable.setPixels(pixels, 0, w, 0, 0, w, h)
    }

    val c = Canvas(mutable)
    val crystalBmp = bake3dResonanceCrestIcon((cleanSize * 0.62f).roundToInt().coerceIn(48, 256))
    val srcBounds = computeOpaqueBoundsRect(crystalBmp, alphaThreshold = 24)

    // Subtle dark grounding shadow strictly behind the bottom-center of the V-cradle
    val shadowCx = cleanSize * 0.50f
    val shadowCy = cleanSize * 0.61f
    val shadowR = (cleanSize * 0.09f).coerceAtLeast(4f)
    val cradleShadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          RadialGradient(
            shadowCx,
            shadowCy,
            shadowR,
            intArrayOf(
              Color.argb(175, 3, 6, 14),
              Color.argb(85, 3, 6, 14),
              Color.argb(0, 3, 6, 14),
            ),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(shadowCx, shadowCy, shadowR, cradleShadowPaint)

    val srcAspect =
      srcBounds.width().coerceAtLeast(1).toFloat() / srcBounds.height().coerceAtLeast(1).toFloat()
    var drawH = cleanSize * 0.52f
    val maxDrawW = cleanSize * 0.28f
    var drawW = drawH * srcAspect
    if (drawW > maxDrawW) {
      drawW = maxDrawW
      drawH = drawW / srcAspect.coerceAtLeast(0.01f)
    }
    val cx = cleanSize * 0.50f
    val cy = cleanSize * 0.44f
    val dst = RectF(cx - drawW * 0.5f, cy - drawH * 0.5f, cx + drawW * 0.5f, cy + drawH * 0.5f)
    val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    c.drawBitmap(crystalBmp, srcBounds, dst, bmpPaint)
    return mutable
  }

  private fun compositeResonanceCrystalsIntoOverwatchOuter(baseBmp: Bitmap, cleanSize: Int): Bitmap {
    val mutable =
      if (baseBmp.isMutable && baseBmp.config == Bitmap.Config.ARGB_8888) {
        baseBmp
      } else {
        val copy = baseBmp.copy(Bitmap.Config.ARGB_8888, true)
        baseBmp.recycle()
        copy
      }
    val w = mutable.width
    val h = mutable.height
    val cx = cleanSize * 0.5f
    val cy = cleanSize * 0.5f
    val ringR = cleanSize * 0.5f * 0.928f
    val socketAngles = floatArrayOf(0f, 45f, 135f, 180f, 225f, 315f)

    // Step A: Neutralize residual old-blue spill around all 6 bezel openings
    if (w > 0 && h > 0) {
      val pixels = IntArray(w * h)
      mutable.getPixels(pixels, 0, w, 0, 0, w, h)
      val patchR = (cleanSize * 0.052f).coerceAtLeast(4f)
      val patchR2 = patchR * patchR
      for (deg in socketAngles) {
        val rad = Math.toRadians(deg.toDouble())
        val sx = cx + (cos(rad) * ringR).toFloat()
        val sy = cy + (sin(rad) * ringR).toFloat()
        val minX = (sx - patchR).toInt().coerceIn(0, w - 1)
        val maxX = (sx + patchR).toInt().coerceIn(0, w - 1)
        val minY = (sy - patchR).toInt().coerceIn(0, h - 1)
        val maxY = (sy + patchR).toInt().coerceIn(0, h - 1)
        for (py in minY..maxY) {
          val rowOffset = py * w
          val dy = py - sy
          for (px in minX..maxX) {
            val dx = px - sx
            if (dx * dx + dy * dy > patchR2) continue
            val idx = rowOffset + px
            val col = pixels[idx]
            val a = (col ushr 24) and 0xFF
            if (a == 0) continue
            val r = (col ushr 16) and 0xFF
            val g = (col ushr 8) and 0xFF
            val b = col and 0xFF
            if (b > r + 22 && b > 75 && r < 140) {
              val newR = (r + (b - r) * 0.35f).toInt().coerceIn(0, 255)
              val newG = (g * 0.72f).toInt().coerceIn(0, 255)
              val newB = (b * 0.80f).toInt().coerceIn(0, 255)
              pixels[idx] = Color.argb(a, newR, newG, newB)
            }
          }
        }
      }
      mutable.setPixels(pixels, 0, w, 0, 0, w, h)
    }

    // Step B: Exact 6-sided hex-clipped recessed gem inset inside each gold bezel cavity
    val c = Canvas(mutable)
    val halfH = cleanSize * 0.0365f
    val halfW = cleanSize * 0.0195f
    val innerHexSlotPath =
      Path().apply {
        moveTo(0f, -halfH)
        lineTo(halfW, -halfH * 0.48f)
        lineTo(halfW, halfH * 0.48f)
        lineTo(0f, halfH)
        lineTo(-halfW, halfH * 0.48f)
        lineTo(-halfW, -halfH * 0.48f)
        close()
      }
    val ringCrystalBmp = bake3dResonanceCrestIcon((cleanSize * 0.18f).roundToInt().coerceIn(48, 160))
    val rawBounds = computeOpaqueBoundsRect(ringCrystalBmp, alphaThreshold = 28)
    val insetX = (rawBounds.width() * 0.10f).roundToInt().coerceAtMost((rawBounds.width() - 2).coerceAtLeast(0) / 2)
    val insetY = (rawBounds.height() * 0.08f).roundToInt().coerceAtMost((rawBounds.height() - 2).coerceAtLeast(0) / 2)
    val srcCore =
      Rect(
        rawBounds.left + insetX,
        rawBounds.top + insetY,
        (rawBounds.right - insetX).coerceAtLeast(rawBounds.left + insetX + 1),
        (rawBounds.bottom - insetY).coerceAtLeast(rawBounds.top + insetY + 1),
      )
    val wellPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.rgb(5, 9, 20)
      }
    val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val recessedShadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (cleanSize * 0.0055f).coerceAtLeast(1.4f)
        color = Color.argb(170, 3, 7, 18)
      }
    val facetHighlightPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (cleanSize * 0.0022f).coerceAtLeast(0.8f)
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(135, 224, 242, 254)
      }
    val grooveOutlinePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (cleanSize * 0.0028f).coerceAtLeast(1.0f)
        color = Color.argb(185, 8, 14, 26)
      }
    val crystalDst = RectF(-halfW * 1.12f, -halfH * 1.06f, halfW * 1.12f, halfH * 1.06f)

    for (deg in socketAngles) {
      c.save()
      c.translate(cx, cy)
      c.rotate(deg)
      c.translate(ringR, 0f)
      c.drawPath(innerHexSlotPath, wellPaint)
      c.save()
      c.clipPath(innerHexSlotPath)
      c.drawBitmap(ringCrystalBmp, srcCore, crystalDst, bmpPaint)
      c.drawPath(innerHexSlotPath, recessedShadowPaint)
      c.drawLine(0f, -halfH * 0.78f, 0f, halfH * 0.78f, facetHighlightPaint)
      c.drawLine(-halfW * 0.78f, -halfH * 0.36f, 0f, -halfH * 0.14f, facetHighlightPaint)
      c.drawLine(0f, -halfH * 0.14f, halfW * 0.78f, -halfH * 0.36f, facetHighlightPaint)
      c.restore()
      c.drawPath(innerHexSlotPath, grooveOutlinePaint)
      c.restore()
    }
    return mutable
  }

  private fun bakeHub3dProceduralAssetBitmap(cleanKey: String, sizePx: Int): Bitmap {
    return when (cleanKey) {
      "RESONANCE" ->
        bakeNexusHubModuleEmblem(
          moduleKey = "CONDUIT",
          activeShipId = 1,
          syndicateTag = "",
          sizePx = sizePx,
        )
      "SUBSPACE_COMMS" ->
        bakeNexusHubModuleEmblem(
          moduleKey = "COMMS",
          activeShipId = 1,
          syndicateTag = "",
          sizePx = sizePx,
        )
      "RESONANCE_CRYSTAL" -> bake3dResonanceCrestIcon(sizePx)
      "HANGAR_PAD" -> bakeDarkMetallicHangarPadBitmap(sizePx)
      "ACTIVE_RIFTS" -> bakeDarkMetallicActiveRiftsGateBitmap(sizePx)
      "SHARD_STORE" -> bakeDarkMetallicShardStoreBitmap(sizePx)
      "RIFT_SHARD_SINGLE" -> bakeSingleJaggedRiftShardBitmap(sizePx)
      "OVERWATCH_OUTER" -> bakeOverwatchSlimOuterBezelBitmap(sizePx)
      "OVERWATCH_INNER" -> bakeOverwatchSlimInnerVernierBitmap(sizePx)
      else -> bakeDarkMetallicShardStoreBitmap(sizePx)
    }
  }

  private fun bakeDarkMetallicHangarPadBitmap(sizePx: Int): Bitmap {
    val sz = sizePx.coerceIn(64, 512)
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sz * 0.5f
    val cy = sz * 0.5f
    val r = sz * 0.44f
    val u = sz / 256f

    val gunmetalGrad =
      LinearGradient(
        cx - r,
        cy - r,
        cx + r,
        cy + r,
        intArrayOf(
          Color.rgb(51, 65, 85),
          Color.rgb(30, 41, 59),
          Color.rgb(11, 18, 32),
        ),
        floatArrayOf(0f, 0.48f, 1f),
        Shader.TileMode.CLAMP,
      )
    val goldGrad =
      LinearGradient(
        cx - r,
        cy - r,
        cx + r,
        cy + r,
        intArrayOf(
          Color.rgb(250, 204, 21),
          Color.rgb(217, 119, 6),
          Color.rgb(146, 64, 14),
        ),
        floatArrayOf(0f, 0.52f, 1f),
        Shader.TileMode.CLAMP,
      )
    val platePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; shader = gunmetalGrad }
    val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; shader = goldGrad }
    val darkStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f * u
        color = Color.rgb(3, 6, 14)
        strokeJoin = Paint.Join.ROUND
      }
    val bevelStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.4f * u
        color = Color.argb(135, 148, 163, 184)
      }
    val shadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(150, 1, 3, 9)
      }
    val cyanStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * u
        color = Color.argb(125, 0, 245, 212)
      }
    val lightDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    // 1. Octagonal armored deck chassis with slight grounded drop shadow
    fun makeOctagon(radius: Float): Path {
      val path = Path()
      for (i in 0 until 8) {
        val a = (PI / 8.0).toFloat() + i * (PI.toFloat() * 0.25f)
        val px = cx + cos(a) * radius
        val py = cy + sin(a) * radius
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
      }
      path.close()
      return path
    }

    val outerOct = makeOctagon(r * 0.96f)
    c.save()
    c.translate(2.5f * u, 4.5f * u)
    c.drawPath(outerOct, shadowPaint)
    c.restore()
    c.drawPath(outerOct, platePaint)
    c.drawPath(outerOct, darkStroke)
    c.drawPath(outerOct, bevelStroke)

    // 2. Recessed obsidian launch well (#060A12) + subtle cyan landing guidance crosshairs
    val wellOct = makeOctagon(r * 0.72f)
    val wellPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            r * 0.74f,
            intArrayOf(Color.rgb(12, 22, 38), Color.rgb(6, 10, 18), Color.rgb(3, 6, 12)),
            floatArrayOf(0f, 0.65f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawPath(wellOct, wellPaint)
    c.drawPath(wellOct, darkStroke)

    val guideOct = makeOctagon(r * 0.56f)
    c.drawPath(guideOct, cyanStroke)
    c.drawLine(cx - r * 0.52f, cy, cx - r * 0.20f, cy, cyanStroke)
    c.drawLine(cx + r * 0.20f, cy, cx + r * 0.52f, cy, cyanStroke)
    c.drawLine(cx, cy - r * 0.52f, cx, cy - r * 0.20f, cyanStroke)
    c.drawLine(cx, cy + r * 0.20f, cx, cy + r * 0.52f, cyanStroke)

    // 3. Radial armor panel seams & deck beacon nodes
    val seamPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * u
        color = Color.argb(180, 4, 8, 18)
      }
    for (i in 0 until 8) {
      val a = (PI / 8.0).toFloat() + i * (PI.toFloat() * 0.25f)
      c.drawLine(cx + cos(a) * r * 0.73f, cy + sin(a) * r * 0.73f, cx + cos(a) * r * 0.95f, cy + sin(a) * r * 0.95f, seamPaint)
      val midA = a + (PI.toFloat() * 0.125f)
      lightDotPaint.color = if (i % 2 == 0) Color.rgb(0, 245, 212) else Color.rgb(56, 189, 248)
      c.drawCircle(cx + cos(midA) * r * 0.84f, cy + sin(midA) * r * 0.84f, 2.6f * u, lightDotPaint)
    }

    // 4. Four Heavy Hydraulic Docking Claws (45, 135, 225, 315 deg) in dark gunmetal + burnished gold tips
    for (k in 0 until 4) {
      c.save()
      c.translate(cx, cy)
      c.rotate(45f + k * 90f)
      val clawBody =
        Path().apply {
          moveTo(r * 0.56f, -9.5f * u)
          lineTo(r * 1.03f, -15.5f * u)
          lineTo(r * 1.06f, 0f)
          lineTo(r * 1.03f, 15.5f * u)
          lineTo(r * 0.56f, 9.5f * u)
          close()
        }
      c.drawPath(clawBody, platePaint)
      c.drawPath(clawBody, darkStroke)
      c.drawPath(clawBody, bevelStroke)

      val goldCap =
        Path().apply {
          moveTo(r * 0.74f, -7.2f * u)
          lineTo(r * 0.94f, -10.5f * u)
          lineTo(r * 0.94f, 10.5f * u)
          lineTo(r * 0.74f, 7.2f * u)
          close()
        }
      c.drawPath(goldCap, goldPaint)
      c.drawPath(goldCap, darkStroke)

      lightDotPaint.color = Color.rgb(0, 245, 212)
      c.drawCircle(r * 0.63f, 0f, 3.0f * u, lightDotPaint)
      c.restore()
    }

    return bmp
  }

  private fun bakeDarkMetallicActiveRiftsGateBitmap(sizePx: Int): Bitmap {
    val sz = sizePx.coerceIn(64, 512)
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sz * 0.5f
    val cy = sz * 0.5f
    val r = sz * 0.44f
    val u = sz / 256f

    val gunmetalPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r,
            cy - r,
            cx + r,
            cy + r,
            intArrayOf(Color.rgb(51, 65, 85), Color.rgb(30, 41, 59), Color.rgb(11, 18, 32)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val goldPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r,
            cy - r,
            cx + r,
            cy + r,
            intArrayOf(Color.rgb(250, 204, 21), Color.rgb(180, 83, 9), Color.rgb(120, 53, 15)),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val darkStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f * u
        color = Color.rgb(2, 5, 12)
        strokeJoin = Paint.Join.ROUND
      }
    val bevelStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.3f * u
        color = Color.argb(135, 148, 163, 184)
      }

    // 1. #000000 Black-Core Volumetric Rift Portal + Swirling Sapphire-Cyan & Amethyst Plasma Filaments
    val voidPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy,
            r * 0.72f,
            intArrayOf(
              Color.rgb(0, 0, 0),
              Color.rgb(5, 8, 22),
              Color.rgb(30, 27, 75),
              Color.argb(190, 2, 132, 199),
              Color.argb(0, 0, 245, 212),
            ),
            floatArrayOf(0f, 0.34f, 0.62f, 0.84f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(cx, cy, r * 0.72f, voidPaint)

    val swirlPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
      }
    for (arm in 0 until 6) {
      val baseAngle = arm * 60f
      val arcPath = Path()
      for (step in 0..16) {
        val t = step / 16f
        val rad = ((baseAngle + t * 145f) * PI / 180.0).toFloat()
        val dist = r * (0.20f + t * 0.45f)
        val px = cx + cos(rad) * dist
        val py = cy + sin(rad) * dist
        if (step == 0) arcPath.moveTo(px, py) else arcPath.lineTo(px, py)
      }
      swirlPaint.strokeWidth = (3.4f - (arm % 2) * 0.9f) * u
      swirlPaint.color =
        when (arm % 3) {
          0 -> Color.argb(210, 0, 245, 212)
          1 -> Color.argb(200, 147, 51, 234)
          else -> Color.argb(205, 56, 189, 248)
        }
      c.drawPath(arcPath, swirlPaint)
    }
    // Deep pure-black event horizon singularity core
    val blackCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    c.drawCircle(cx, cy, r * 0.24f, blackCorePaint)

    // 2. Four Heavy Armored Warp Gate Pylon Claws (Octagonal-arched frame segments, zero flat circle)
    for (k in 0 until 4) {
      c.save()
      c.translate(cx, cy)
      c.rotate(45f + k * 90f)
      val arcSegment =
        Path().apply {
          moveTo(r * 0.64f, -34f * u)
          lineTo(r * 0.90f, -44f * u)
          lineTo(r * 1.04f, -14f * u)
          lineTo(r * 1.04f, 14f * u)
          lineTo(r * 0.90f, 44f * u)
          lineTo(r * 0.64f, 34f * u)
          lineTo(r * 0.72f, 10f * u)
          lineTo(r * 0.72f, -10f * u)
          close()
        }
      c.drawPath(arcSegment, gunmetalPaint)
      c.drawPath(arcSegment, darkStroke)
      c.drawPath(arcSegment, bevelStroke)

      val goldEmitter =
        Path().apply {
          moveTo(r * 0.56f, -8.5f * u)
          lineTo(r * 0.92f, -14.5f * u)
          lineTo(r * 0.96f, 0f)
          lineTo(r * 0.92f, 14.5f * u)
          lineTo(r * 0.56f, 8.5f * u)
          close()
        }
      c.drawPath(goldEmitter, goldPaint)
      c.drawPath(goldEmitter, darkStroke)

      val nodePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(0, 245, 212) }
      c.drawCircle(r * 0.63f, 0f, 3.6f * u, nodePaint)
      c.restore()
    }

    return bmp
  }

  private fun bakeDarkMetallicShardStoreBitmap(sizePx: Int): Bitmap {
    val sz = sizePx.coerceIn(64, 512)
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sz * 0.5f
    val cy = sz * 0.5f
    val r = sz * 0.45f
    val u = sz / 256f

    val darkOutline =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.8f * u
        color = Color.rgb(3, 6, 15)
        strokeJoin = Paint.Join.ROUND
      }
    val edgeHighlight =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * u
        color = Color.argb(185, 186, 230, 253)
      }

    fun drawFacetedSpire(
      baseX: Float,
      baseY: Float,
      tipX: Float,
      tipY: Float,
      halfWidth: Float,
      leftColor: Int,
      rightColor: Int,
      darkBaseColor: Int,
    ) {
      val dx = tipX - baseX
      val dy = tipY - baseY
      val len = hypot(dx, dy).coerceAtLeast(1f)
      val nx = -dy / len
      val ny = dx / len
      val midX = baseX + dx * 0.36f
      val midY = baseY + dy * 0.36f
      val leftX = midX - nx * halfWidth
      val leftY = midY - ny * halfWidth
      val rightX = midX + nx * halfWidth
      val rightY = midY + ny * halfWidth

      val leftFacet =
        Path().apply {
          moveTo(tipX, tipY)
          lineTo(leftX, leftY)
          lineTo(baseX, baseY)
          close()
        }
      val rightFacet =
        Path().apply {
          moveTo(tipX, tipY)
          lineTo(baseX, baseY)
          lineTo(rightX, rightY)
          close()
        }
      val pLeft =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          shader = LinearGradient(tipX, tipY, baseX, baseY, leftColor, darkBaseColor, Shader.TileMode.CLAMP)
        }
      val pRight =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          shader = LinearGradient(tipX, tipY, baseX, baseY, rightColor, darkBaseColor, Shader.TileMode.CLAMP)
        }
      c.drawPath(leftFacet, pLeft)
      c.drawPath(rightFacet, pRight)
      c.drawLine(tipX, tipY, baseX, baseY, edgeHighlight)
      val silhouette =
        Path().apply {
          moveTo(tipX, tipY)
          lineTo(leftX, leftY)
          lineTo(baseX, baseY)
          lineTo(rightX, rightY)
          close()
        }
      c.drawPath(silhouette, darkOutline)
    }

    // 1. Left & Right flanking crystal spires (dark-amethyst & sapphire-cyan)
    drawFacetedSpire(
      baseX = cx - r * 0.20f,
      baseY = cy + r * 0.60f,
      tipX = cx - r * 0.76f,
      tipY = cy - r * 0.26f,
      halfWidth = r * 0.24f,
      leftColor = Color.rgb(192, 132, 252),
      rightColor = Color.rgb(107, 33, 168),
      darkBaseColor = Color.rgb(46, 16, 101),
    )
    drawFacetedSpire(
      baseX = cx + r * 0.20f,
      baseY = cy + r * 0.60f,
      tipX = cx + r * 0.78f,
      tipY = cy - r * 0.20f,
      halfWidth = r * 0.23f,
      leftColor = Color.rgb(0, 245, 212),
      rightColor = Color.rgb(2, 132, 199),
      darkBaseColor = Color.rgb(12, 74, 110),
    )

    // 2. Central Hero Faceted Crystal Spire (amethyst-cyan core)
    drawFacetedSpire(
      baseX = cx,
      baseY = cy + r * 0.68f,
      tipX = cx + r * 0.02f,
      tipY = cy - r * 0.92f,
      halfWidth = r * 0.34f,
      leftColor = Color.rgb(56, 189, 248),
      rightColor = Color.rgb(126, 34, 206),
      darkBaseColor = Color.rgb(30, 27, 75),
    )

    // 3. Heavy Dark-Gunmetal & Burnished-Gold Claw Cradle Base
    val basePlate =
      Path().apply {
        moveTo(cx - r * 0.66f, cy + r * 0.42f)
        lineTo(cx - r * 0.34f, cy + r * 0.30f)
        lineTo(cx + r * 0.34f, cy + r * 0.30f)
        lineTo(cx + r * 0.66f, cy + r * 0.42f)
        lineTo(cx + r * 0.50f, cy + r * 0.84f)
        lineTo(cx - r * 0.50f, cy + r * 0.84f)
        close()
      }
    val gunmetalBase =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.6f,
            cy + r * 0.3f,
            cx + r * 0.6f,
            cy + r * 0.86f,
            intArrayOf(Color.rgb(51, 65, 85), Color.rgb(30, 41, 59), Color.rgb(11, 18, 32)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val goldTrim =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - r * 0.3f,
            cy + r * 0.38f,
            cx + r * 0.3f,
            cy + r * 0.72f,
            intArrayOf(Color.rgb(250, 204, 21), Color.rgb(180, 83, 9)),
            null,
            Shader.TileMode.CLAMP,
          )
      }
    c.drawPath(basePlate, gunmetalBase)
    c.drawPath(basePlate, darkOutline)
    val goldClasp =
      Path().apply {
        moveTo(cx - r * 0.24f, cy + r * 0.34f)
        lineTo(cx + r * 0.24f, cy + r * 0.34f)
        lineTo(cx + r * 0.16f, cy + r * 0.74f)
        lineTo(cx - r * 0.16f, cy + r * 0.74f)
        close()
      }
    c.drawPath(goldClasp, goldTrim)
    c.drawPath(goldClasp, darkOutline)

    return bmp
  }

  private fun bakeSingleJaggedRiftShardBitmap(sizePx: Int): Bitmap {
    val sz = sizePx.coerceIn(64, 512)
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sz * 0.5f
    val cy = sz * 0.5f
    val h = sz * 0.86f
    val halfH = h * 0.5f
    val halfW = sz * 0.30f
    val u = sz / 256f

    // Single bold upright asymmetric jagged diamond-amethyst/cyan Rift Shard crystal (~86% height fill)
    val outerPath =
      Path().apply {
        moveTo(cx + halfW * 0.08f, cy - halfH)
        lineTo(cx + halfW * 0.78f, cy - halfH * 0.42f)
        lineTo(cx + halfW * 0.54f, cy - halfH * 0.16f)
        lineTo(cx + halfW * 0.96f, cy + halfH * 0.14f)
        lineTo(cx + halfW * 0.42f, cy + halfH * 0.58f)
        lineTo(cx - halfW * 0.06f, cy + halfH)
        lineTo(cx - halfW * 0.62f, cy + halfH * 0.52f)
        lineTo(cx - halfW * 0.46f, cy + halfH * 0.18f)
        lineTo(cx - halfW * 0.94f, cy - halfH * 0.12f)
        lineTo(cx - halfW * 0.54f, cy - halfH * 0.56f)
        close()
      }

    val crystalBasePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - halfW,
            cy - halfH,
            cx + halfW,
            cy + halfH,
            intArrayOf(
              Color.rgb(56, 189, 248),
              Color.rgb(147, 51, 234),
              Color.rgb(88, 28, 135),
              Color.rgb(15, 23, 42),
            ),
            floatArrayOf(0f, 0.36f, 0.74f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawPath(outerPath, crystalBasePaint)

    // Clip inner crystal facets, swirling magenta-violet-cyan vortex core, and forked internal lightning
    c.save()
    c.clipPath(outerPath)

    // Left sunlit specular facet bevel
    val leftFacet =
      Path().apply {
        moveTo(cx + halfW * 0.08f, cy - halfH)
        lineTo(cx - halfW * 0.54f, cy - halfH * 0.56f)
        lineTo(cx - halfW * 0.94f, cy - halfH * 0.12f)
        lineTo(cx - halfW * 0.12f, cy + halfH * 0.04f)
        close()
      }
    c.drawPath(
      leftFacet,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx - halfW,
            cy - halfH,
            cx,
            cy,
            intArrayOf(Color.argb(235, 224, 242, 254), Color.argb(175, 56, 189, 248), Color.argb(65, 147, 51, 234)),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )

    // Right deep amethyst/magenta facet bevel
    val rightFacet =
      Path().apply {
        moveTo(cx + halfW * 0.08f, cy - halfH)
        lineTo(cx + halfW * 0.78f, cy - halfH * 0.42f)
        lineTo(cx + halfW * 0.96f, cy + halfH * 0.14f)
        lineTo(cx + halfW * 0.10f, cy + halfH * 0.12f)
        close()
      }
    c.drawPath(
      rightFacet,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          LinearGradient(
            cx,
            cy - halfH,
            cx + halfW,
            cy + halfH * 0.3f,
            intArrayOf(Color.argb(210, 236, 72, 153), Color.argb(185, 147, 51, 234), Color.argb(190, 30, 27, 75)),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )

    // Swirling magenta-violet-cyan vortex core in the heart of the shard
    val coreR = halfW * 1.05f
    c.drawCircle(
      cx,
      cy - halfH * 0.04f,
      coreR,
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader =
          RadialGradient(
            cx,
            cy - halfH * 0.04f,
            coreR,
            intArrayOf(
              Color.argb(245, 224, 242, 254),
              Color.argb(230, 0, 245, 212),
              Color.argb(200, 236, 72, 153),
              Color.argb(120, 147, 51, 234),
              Color.argb(0, 15, 23, 42),
            ),
            floatArrayOf(0f, 0.24f, 0.52f, 0.78f, 1f),
            Shader.TileMode.CLAMP,
          )
      },
    )

    // Subtle internal vortex swirl ribbons
    val swirlPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f * u
        strokeCap = Paint.Cap.ROUND
      }
    val swirlRect = RectF(cx - coreR * 0.62f, cy - halfH * 0.04f - coreR * 0.78f, cx + coreR * 0.62f, cy - halfH * 0.04f + coreR * 0.78f)
    swirlPaint.color = Color.argb(210, 0, 245, 212)
    c.drawArc(swirlRect, -55f, 135f, false, swirlPaint)
    swirlPaint.color = Color.argb(205, 236, 72, 153)
    c.drawArc(swirlRect, 125f, 130f, false, swirlPaint)

    // Forked internal #E0F2FE lightning filaments
    val boltGlowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5.4f * u
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.argb(150, 56, 189, 248)
      }
    val boltCorePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * u
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.rgb(224, 242, 254)
      }
    val mainBolt =
      Path().apply {
        moveTo(cx + halfW * 0.04f, cy - halfH * 0.78f)
        lineTo(cx - halfW * 0.14f, cy - halfH * 0.34f)
        lineTo(cx + halfW * 0.16f, cy - halfH * 0.04f)
        lineTo(cx - halfW * 0.18f, cy + halfH * 0.32f)
        lineTo(cx + halfW * 0.02f, cy + halfH * 0.74f)
      }
    val forkBolt =
      Path().apply {
        moveTo(cx + halfW * 0.16f, cy - halfH * 0.04f)
        lineTo(cx + halfW * 0.52f, cy + halfH * 0.12f)
        moveTo(cx - halfW * 0.14f, cy - halfH * 0.34f)
        lineTo(cx - halfW * 0.52f, cy - halfH * 0.16f)
      }
    c.drawPath(mainBolt, boltGlowPaint)
    c.drawPath(forkBolt, boltGlowPaint)
    c.drawPath(mainBolt, boltCorePaint)
    c.drawPath(forkBolt, boltCorePaint)

    // Internal specular facet ridge lines
    val ridgePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.0f * u
        color = Color.argb(215, 224, 242, 254)
      }
    c.drawLine(cx + halfW * 0.08f, cy - halfH, cx - halfW * 0.06f, cy + halfH, ridgePaint)
    c.drawLine(cx - halfW * 0.94f, cy - halfH * 0.12f, cx + halfW * 0.96f, cy + halfH * 0.14f, ridgePaint)

    c.restore()

    // Crisp #020617 outer silhouette ink rim (zero pedestal, zero outer circle)
    val inkRimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5.2f * u
        strokeJoin = Paint.Join.ROUND
        color = Color.rgb(2, 6, 23)
      }
    c.drawPath(outerPath, inkRimPaint)
    val rimSpecPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.8f * u
        strokeJoin = Paint.Join.ROUND
        color = Color.argb(175, 224, 242, 254)
      }
    c.drawPath(outerPath, rimSpecPaint)

    return bmp
  }

  private fun bakeOverwatchSlimOuterBezelBitmap(sizePx: Int): Bitmap {
    val sz = sizePx.coerceIn(128, 1024)
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sz * 0.5f
    val cy = sz * 0.5f
    val r = sz * 0.5f
    val u = sz / 512f

    // Option B ultra-slim machined metallic side ring (0.872r .. 0.985r)
    val ringMidR = r * 0.9285f
    val ringStrokeW = r * 0.113f
    val gunmetalRingPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = ringStrokeW
        shader =
          LinearGradient(
            0f,
            0f,
            sz.toFloat(),
            sz.toFloat(),
            intArrayOf(
              Color.rgb(55, 68, 86),
              Color.rgb(31, 41, 56),
              Color.rgb(16, 23, 35),
              Color.rgb(38, 49, 66),
            ),
            floatArrayOf(0f, 0.34f, 0.68f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(cx, cy, ringMidR, gunmetalRingPaint)

    // Recessed dark #090F1B side conduit grooves strictly bounded to the left (135..225 deg) & right (-45..45 deg) triads
    val conduitGroovePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = r * 0.040f
        color = Color.rgb(9, 15, 27)
      }
    val grooveRect = RectF(cx - r * 0.928f, cy - r * 0.928f, cx + r * 0.928f, cy + r * 0.928f)
    c.drawArc(grooveRect, -45f, 90f, false, conduitGroovePaint)
    c.drawArc(grooveRect, 135f, 90f, false, conduitGroovePaint)

    val rimDarkPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f * u
        color = Color.rgb(3, 7, 16)
      }
    val rimLightPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * u
        shader =
          LinearGradient(
            cx - r,
            cy - r,
            cx + r,
            cy + r,
            intArrayOf(Color.argb(185, 186, 230, 253), Color.argb(115, 56, 189, 248), Color.argb(145, 15, 23, 42)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    val goldRimPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f * u
        shader =
          LinearGradient(
            cx - r,
            cy - r,
            cx + r,
            cy + r,
            intArrayOf(Color.rgb(250, 204, 21), Color.rgb(180, 83, 9), Color.rgb(234, 179, 8), Color.rgb(146, 64, 14)),
            floatArrayOf(0f, 0.35f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    c.drawCircle(cx, cy, r * 0.985f, rimDarkPaint)
    c.drawCircle(cx, cy, r * 0.979f, rimLightPaint)
    c.drawCircle(cx, cy, r * 0.948f, rimDarkPaint)
    c.drawCircle(cx, cy, r * 0.908f, rimDarkPaint)

    // Micro-etched radial panel seam grooves along left & right flanks (clear of top/bottom U-scoops)
    val seamPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.8f * u
        color = Color.argb(185, 3, 7, 16)
      }
    for (deg in intArrayOf(-60, -30, -15, 15, 30, 60, 120, 150, 165, 195, 210, 240)) {
      val a = (deg * PI / 180.0).toFloat()
      c.drawLine(cx + cos(a) * r * 0.876f, cy + sin(a) * r * 0.876f, cx + cos(a) * r * 0.982f, cy + sin(a) * r * 0.982f, seamPaint)
    }

    val clearPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
      }

    // Open inward-stepped concave U-scoops at BOTH 12 o'clock (-90 deg) and 6 o'clock (+90 deg):
    // Clear outside 0.912r across ±23 deg from vertical, leaving sleek burnished-gold & gunmetal bridges (0.872r..0.912r)
    val bridgeOuterR = r * 0.912f
    val scoopClearOuterR = r * 1.04f
    val bridgeArcRect = RectF(cx - bridgeOuterR, cy - bridgeOuterR, cx + bridgeOuterR, cy + bridgeOuterR)
    val outerArcRect = RectF(cx - scoopClearOuterR, cy - scoopClearOuterR, cx + scoopClearOuterR, cy + scoopClearOuterR)
    val scoopBridgeChassisPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4.2f * u
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.rgb(22, 30, 44)
      }
    val scoopBridgeGoldPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f * u
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.rgb(250, 204, 21)
      }
    for (centerDeg in floatArrayOf(-90f, 90f)) {
      val startDeg = centerDeg - 23f
      val endDeg = centerDeg + 23f
      val startRad = (startDeg * PI / 180.0).toFloat()
      val endRad = (endDeg * PI / 180.0).toFloat()
      val scoopCutPath =
        Path().apply {
          moveTo(cx + cos(startRad) * bridgeOuterR, cy + sin(startRad) * bridgeOuterR)
          arcTo(bridgeArcRect, startDeg, 46f, false)
          lineTo(cx + cos(endRad) * scoopClearOuterR, cy + sin(endRad) * scoopClearOuterR)
          arcTo(outerArcRect, endDeg, -46f, false)
          close()
        }
      c.drawPath(scoopCutPath, clearPaint)

      val shoulderOuterR = r * 0.985f
      val trimPath =
        Path().apply {
          moveTo(cx + cos(startRad) * shoulderOuterR, cy + sin(startRad) * shoulderOuterR)
          lineTo(cx + cos(startRad) * bridgeOuterR, cy + sin(startRad) * bridgeOuterR)
          arcTo(bridgeArcRect, startDeg, 46f, false)
          lineTo(cx + cos(endRad) * shoulderOuterR, cy + sin(endRad) * shoulderOuterR)
        }
      c.drawPath(trimPath, scoopBridgeChassisPaint)
      c.drawPath(trimPath, scoopBridgeGoldPaint)
    }

    // Six compact 6-sided hex-clipped Resonance gems centered along rFrac = 0.928f (1:1 with authored compositor)
    val socketCrystalPx = (sz * 0.18f).roundToInt().coerceIn(48, 160)
    val socketCrystalBmp = bake3dResonanceCrestIcon(socketCrystalPx)
    val rawSocketBounds = computeOpaqueBoundsRect(socketCrystalBmp, alphaThreshold = 28)
    val sockInsetX =
      (rawSocketBounds.width() * 0.10f).roundToInt().coerceAtMost((rawSocketBounds.width() - 2).coerceAtLeast(0) / 2)
    val sockInsetY =
      (rawSocketBounds.height() * 0.08f).roundToInt().coerceAtMost((rawSocketBounds.height() - 2).coerceAtLeast(0) / 2)
    val socketSrcCore =
      Rect(
        rawSocketBounds.left + sockInsetX,
        rawSocketBounds.top + sockInsetY,
        (rawSocketBounds.right - sockInsetX).coerceAtLeast(rawSocketBounds.left + sockInsetX + 1),
        (rawSocketBounds.bottom - sockInsetY).coerceAtLeast(rawSocketBounds.top + sockInsetY + 1),
      )
    val socketBmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val socketWellFill =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.rgb(5, 9, 20)
      }
    val socketRecessedShadowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz * 0.0055f).coerceAtLeast(1.4f)
        color = Color.argb(170, 3, 7, 18)
      }
    val socketFacetHighlightPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz * 0.0022f).coerceAtLeast(0.8f)
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(135, 224, 242, 254)
      }
    val socketGrooveOutlinePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (sz * 0.0028f).coerceAtLeast(1.0f)
        color = Color.argb(185, 8, 14, 26)
      }
    val hexOuterLen = 11.8f * u * 1.38f
    val hexOuterWid = 6.8f * u * 1.48f
    val hexMount =
      Path().apply {
        moveTo(0f, -hexOuterLen)
        lineTo(hexOuterWid, -hexOuterLen * 0.48f)
        lineTo(hexOuterWid, hexOuterLen * 0.48f)
        lineTo(0f, hexOuterLen)
        lineTo(-hexOuterWid, hexOuterLen * 0.48f)
        lineTo(-hexOuterWid, -hexOuterLen * 0.48f)
        close()
      }
    val innerHexH = hexOuterLen * 0.86f
    val innerHexW = hexOuterWid * 0.82f
    val innerHexPath =
      Path().apply {
        moveTo(0f, -innerHexH)
        lineTo(innerHexW, -innerHexH * 0.48f)
        lineTo(innerHexW, innerHexH * 0.48f)
        lineTo(0f, innerHexH)
        lineTo(-innerHexW, innerHexH * 0.48f)
        lineTo(-innerHexW, -innerHexH * 0.48f)
        close()
      }
    val socketCrystalDst = RectF(-innerHexW * 1.12f, -innerHexH * 1.06f, innerHexW * 1.12f, innerHexH * 1.06f)
    for (deg in floatArrayOf(0f, 45f, 135f, 180f, 225f, 315f)) {
      c.save()
      c.translate(cx, cy)
      c.rotate(deg)
      c.translate(r * 0.928f, 0f)
      c.drawPath(hexMount, socketWellFill)
      c.drawPath(hexMount, goldRimPaint)
      c.drawPath(hexMount, rimDarkPaint)
      c.drawPath(innerHexPath, socketWellFill)
      c.save()
      c.clipPath(innerHexPath)
      c.drawBitmap(socketCrystalBmp, socketSrcCore, socketCrystalDst, socketBmpPaint)
      c.drawPath(innerHexPath, socketRecessedShadowPaint)
      c.drawLine(0f, -innerHexH * 0.78f, 0f, innerHexH * 0.78f, socketFacetHighlightPaint)
      c.drawLine(-innerHexW * 0.78f, -innerHexH * 0.36f, 0f, -innerHexH * 0.14f, socketFacetHighlightPaint)
      c.drawLine(0f, -innerHexH * 0.14f, innerHexW * 0.78f, -innerHexH * 0.36f, socketFacetHighlightPaint)
      c.restore()
      c.drawPath(innerHexPath, socketGrooveOutlinePaint)
      c.restore()
    }

    // Guarantee 100% circular transparent interior inside 0.872r with crisp thin burnished-gold inner lip along 0.874r
    c.drawCircle(cx, cy, r * 0.872f, clearPaint)
    c.drawCircle(cx, cy, r * 0.874f, goldRimPaint)
    c.drawCircle(cx, cy, r * 0.870f, rimDarkPaint)

    return bmp
  }

  private fun bakeOverwatchSlimInnerVernierBitmap(sizePx: Int): Bitmap {
    val sz = sizePx.coerceIn(128, 512)
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val cx = sz * 0.5f
    val cy = sz * 0.5f
    val r = sz * 0.5f
    val u = sz / 512f

    // Thin dark-brass inner collar track (0.868r .. 0.916r)
    val trackPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = r * 0.044f
        color = Color.argb(140, 11, 18, 32)
      }
    c.drawCircle(cx, cy, r * 0.892f, trackPaint)

    // Segmented sapphire-cyan & brass-gold vernier telemetry arcs
    val arcRect = RectF(cx - r * 0.892f, cy - r * 0.892f, cx + r * 0.892f, cy + r * 0.892f)
    val segArcPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f * u
        strokeCap = Paint.Cap.BUTT
      }
    for (seg in 0 until 24) {
      segArcPaint.color =
        when {
          seg % 6 == 0 -> Color.argb(235, 250, 204, 21)
          seg % 2 == 0 -> Color.argb(185, 0, 245, 212)
          else -> Color.argb(135, 56, 189, 248)
        }
      c.drawArc(arcRect, seg * 15f + 2.5f, 10f, false, segArcPaint)
    }

    // Calibrated 72-tick brass-gold & cyan vernier scale (all strictly outside 0.865r)
    val tickPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
      }
    for (t in 0 until 72) {
      val rad = (t * 2.0 * PI / 72.0).toFloat()
      val isCardinal = t % 18 == 0
      val isMajor = t % 6 == 0
      val rIn = r * (if (isCardinal) 0.866f else if (isMajor) 0.874f else 0.884f)
      val rOut = r * (if (isCardinal) 0.922f else if (isMajor) 0.916f else 0.908f)
      tickPaint.strokeWidth = (if (isCardinal) 4.2f else if (isMajor) 2.6f else 1.5f) * u
      tickPaint.color =
        when {
          isCardinal -> Color.argb(245, 250, 204, 21)
          isMajor -> Color.argb(215, 0, 245, 212)
          else -> Color.argb(145, 56, 189, 248)
        }
      c.drawLine(cx + cos(rad) * rIn, cy + sin(rad) * rIn, cx + cos(rad) * rOut, cy + sin(rad) * rOut, tickPaint)
    }

    // Guarantee 100% transparent interior inside 0.865r
    val clearPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
      }
    c.drawCircle(cx, cy, r * 0.865f, clearPaint)

    return bmp
  }
}
