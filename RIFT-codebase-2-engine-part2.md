# RIFT — Codebase Snapshot (RIFT-codebase-2-engine • Part 2 • Build #428 • v1.0.428 • CI Run #400)

## Source Code Files (Continued)

### FILE: app/src/main/java/com/example/engine/RiftPlayfieldEntityRenderer.kt
```
package com.example.engine

import android.graphics.Bitmap
import android.graphics.Camera
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.os.Build
import android.os.SystemClock
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Single-source live playfield entity renderer shared 1:1 by both [RiftArenaView] and the Hangar /
 * Rift Frame Overwatch mini-playfield preview.
 *
 * All [Paint], [Path], [RectF], [Matrix], color tables, and API 33+ [RuntimeShader] instances are
 * pre-allocated once at object initialization so frame draws perform zero heap allocations.
 */
object RiftPlayfieldEntityRenderer {
  private val rendererStartElapsedNanos: Long = SystemClock.elapsedRealtimeNanos()

  internal fun currentMonotonicTimeSec(): Float =
    ((SystemClock.elapsedRealtimeNanos() - rendererStartElapsedNanos).coerceAtLeast(0L) / 1_000_000_000.0).toFloat()

  private const val COL_CYAN = 0xFF00F5D4.toInt()
  private const val COL_SKY = 0xFF38BDF8.toInt()
  private const val COL_GOLD = 0xFFFACC15.toInt()
  private const val COL_GOLD_PALE = 0xFFFEF08A.toInt()
  private const val COL_ORANGE = 0xFFF97316.toInt()
  private const val COL_ORANGE_DEEP = 0xFFEA580C.toInt()
  private const val COL_IRON_DARK = 0xFF431407.toInt()
  private const val COL_AMBER = 0xFFF59E0B.toInt()
  private const val COL_VIOLET = 0xFFC084FC.toInt()
  private const val COL_MAGENTA = 0xFFE879F9.toInt()
  private const val COL_FUCHSIA = 0xFFD946EF.toInt()
  private const val COL_PINK = 0xFFEC4899.toInt()
  private const val COL_EMERALD = 0xFF34D399.toInt()
  private const val COL_CORAL = 0xFFFB7185.toInt()
  private const val COL_RED = 0xFFEF4444.toInt()
  private const val COL_NAVY_DARK = 0xFF050A14.toInt()
  private const val COL_SLATE_DARK = 0xFF0F172A.toInt()
  private const val COL_SLATE_MID = 0xFF334155.toInt()
  private const val COL_SLATE_LIGHT = 0xFF94A3B8.toInt()
  private const val COL_CHASSIS_DARK = 0xFF061224.toInt()

  private val triPrismColors = intArrayOf(COL_SKY, COL_GOLD, COL_VIOLET)
  private val prismFinisherColors =
    intArrayOf(
      COL_CYAN,
      COL_SKY,
      COL_VIOLET,
      0xFFF43F5E.toInt(),
      COL_GOLD,
      COL_EMERALD,
    )

  private val bulletPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }

  private val bulletCorePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      color = Color.WHITE
    }

  private val fillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }

  private val ringPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }

  private val dashRingPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2.0f
      pathEffect = DashPathEffect(floatArrayOf(12f, 10f), 0f)
    }

  private val conduitFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }

  private val conduitStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }

  private val plasmaCoronaFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }

  private val plasmaCoronaRingPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
    }

  private val hexShieldFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }

  // Pre-allocated zero-allocation skin accent palettes for thruster plumes (skins 1..5)
  private val wingPrimaryColors =
    intArrayOf(
      0xFF3B5BDB.toInt(), // 1 = Obsidian Cobalt-Steel
      0xFFFACC15.toInt(), // 2 = Sovereign Solar Gold
      0xFFD946EF.toInt(), // 3 = Rift Singularity Violet
      0xFFFB7185.toInt(), // 4 = Crimson Forge Anodized
      0xFF22C55E.toInt(), // 5 = Emerald Titanium
    )
  private val wingDeepColors =
    intArrayOf(
      0xFF1E3A8A.toInt(),
      0xFFD97706.toInt(),
      0xFF7E22CE.toInt(),
      0xFFBE123C.toInt(),
      0xFF15803D.toInt(),
    )

  private val hexShieldGridPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 1.6f
      strokeJoin = Paint.Join.ROUND
    }

  private val hexShieldArcPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }

  private val shieldRipplePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 6.0f
      strokeCap = Paint.Cap.ROUND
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

  private val shockwavePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 5.5f
    }

  private val warpRippleFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }

  private val warpRippleStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }

  private val warpRippleRect = RectF()

  private val stasisShaderPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }

  private val shipShadowPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      colorFilter = PorterDuffColorFilter(Color.argb(135, 2, 6, 18), PorterDuff.Mode.SRC_IN)
    }

  private val shipAlphaPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val shipExtrudeRimPaints =
    Array(8) { step ->
      val rimColor =
        when (step) {
          0 -> Color.argb(242, 4, 10, 20) // deepest dark gunmetal under-chassis
          1 -> Color.argb(240, 7, 18, 32) // lower shadow hull chassis
          2 -> Color.argb(238, 11, 28, 48) // deep gunmetal lower wall
          3 -> Color.argb(236, 16, 40, 66) // mid-lower armored bulkhead
          4 -> Color.argb(234, 22, 56, 86) // mid steel-cyan hull wall
          5 -> Color.argb(232, 30, 82, 118) // upper metallic cyan flank
          6 -> Color.argb(228, 46, 138, 168) // bright cyan bevel shoulder
          else -> Color.argb(224, 188, 192, 146) // upper cyan-gold metallic bevel edge
        }
      Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = PorterDuffColorFilter(rimColor, PorterDuff.Mode.SRC_IN)
      }
    }
  private val shipSpecSheenPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      colorFilter = PorterDuffColorFilter(Color.argb(255, 224, 250, 255), PorterDuff.Mode.SRC_ATOP)
      xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
    }
  private val scratchPath = Path()
  private val hexClipPath = Path()
  private val hexGridPath = Path()
  private val cosmeticPath = Path()
  private val scratchRect = RectF()
  private val shipMatrix = Matrix()
  private val shadowMatrix = Matrix()
  private val shipExtrudeMatrix = Matrix()
  private val ship3dMatrix = Matrix()
  private val shipPitch3dMatrix = Matrix()
  private val ship3dCamera = Camera().apply { setLocation(0f, 0f, -4.4f) }

  // Pre-allocated zero-GC fields for Pulsar live hull FX (tri-thruster plumes, central Rift Core, prow rail lightning)
  private val pulsarFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private val pulsarStrokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }
  private val pulsarPlumePath = Path()
  private val pulsarRect = RectF()
  // Pre-allocated zero-GC paints for Pulsar static Layer-3 core/accent & Burn-only Layer-3 brightness surge
  private val pulsarLayer3StaticPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val pulsarLayer3BurnBoostPaint =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
    }
  private val AUTHORED_SHIP_IDS = intArrayOf(1, 4, 5, 6, 7, 8, 9, 10)

  private val stasisContainmentShaderPool: Array<Any?> =
    if (Build.VERSION.SDK_INT >= 33) {
      Array(8) { runCatching { RuntimeShader(STASIS_CONTAINMENT_AGSL) }.getOrNull() }
    } else {
      emptyArray()
    }
  private var stasisContainmentShaderCursor: Int = 0

  private fun normalizeArchetype(raw: String): String {
    return when (raw.trim().uppercase(Locale.US)) {
      "SNIPER_RAIL" -> "SNIPER_RAIL"
      "HEAVY_PLASMA" -> "HEAVY_PLASMA"
      "PARALLEL_AUTOCANNON" -> "PARALLEL_AUTOCANNON"
      "ION_NEEDLER", "NEEDLER" -> "ION_NEEDLER"
      "TRI_PRISM" -> "TRI_PRISM"
      "TWIN_SCATTER" -> "TWIN_SCATTER"
      "ANGLED_PULSE" -> "ANGLED_PULSE"
      else -> "LIGHT_PULSE"
    }
  }

  fun resolvePrimaryArchetypeForShip(shipId: Int, overrideArchetype: String = ""): String {
    if (overrideArchetype.isNotBlank()) {
      return normalizeArchetype(overrideArchetype)
    }
    return when (shipId) {
      1 -> "SNIPER_RAIL"
      4 -> "HEAVY_PLASMA"
      5 -> "PARALLEL_AUTOCANNON"
      6 -> "ION_NEEDLER"
      7 -> "TRI_PRISM"
      8 -> "TWIN_SCATTER"
      9 -> "ANGLED_PULSE"
      10 -> normalizeArchetype(RiftCodex.activeCustomShipSlot.primaryArchetype)
      else -> "LIGHT_PULSE"
    }
  }

  fun drawPrimaryProjectile(
    canvas: Canvas,
    x: Float,
    y: Float,
    vx: Float,
    vy: Float,
    archetype: String,
    colorInt: Int,
    projScale: Float,
    nowSpinRad: Float,
    isOvercharged: Boolean = false,
    streamIndex: Int = 0,
  ) {
    val speed = hypot(vx, vy).coerceAtLeast(1f)
    val dirX = vx / speed
    val dirY = vy / speed
    val perpX = -dirY
    val perpY = dirX
    val pulse = 0.94f + 0.06f * sin(nowSpinRad)

    when (archetype) {
      "SNIPER_RAIL" -> {
        // Pulsar: 34px elongated cyan-white rail beam + white diamond tip (longer + gold-cyan tint when overcharged)
        val len = (if (isOvercharged) 46f else 34f) * projScale
        val tailX = x - dirX * len
        val tailY = y - dirY * len
        if (isOvercharged) {
          bulletPaint.color = COL_GOLD
          bulletPaint.strokeWidth = 7.4f * projScale
          canvas.drawLine(x, y, tailX, tailY, bulletPaint)
          bulletPaint.color = COL_CYAN
          bulletPaint.strokeWidth = 4.6f * projScale
          canvas.drawLine(x, y, tailX, tailY, bulletPaint)
          bulletCorePaint.strokeWidth = 2.4f * projScale
          canvas.drawLine(x, y, tailX, tailY, bulletCorePaint)
        } else {
          bulletPaint.color = if (colorInt != 0) colorInt else COL_CYAN
          bulletPaint.strokeWidth = 4.5f * projScale
          bulletCorePaint.strokeWidth = 2.2f * projScale
          canvas.drawLine(x, y, tailX, tailY, bulletPaint)
          canvas.drawLine(x, y, tailX, tailY, bulletCorePaint)
        }
        val dSize = (if (isOvercharged) 6.2f else 4.8f) * projScale
        scratchPath.reset()
        scratchPath.moveTo(x + dirX * dSize, y + dirY * dSize)
        scratchPath.lineTo(x + perpX * (dSize * 0.6f), y + perpY * (dSize * 0.6f))
        scratchPath.lineTo(x - dirX * dSize, y - dirY * dSize)
        scratchPath.lineTo(x - perpX * (dSize * 0.6f), y - perpY * (dSize * 0.6f))
        scratchPath.close()
        fillPaint.color = Color.WHITE
        canvas.drawPath(scratchPath, fillPaint)
      }

      "HEAVY_PLASMA" -> {
        // Quasar: 8.5px glowing orange-red heavy cannon shell + 28px wake + white-hot #FEF08A nose
        val r = 8.5f * projScale
        val wakeX = x - dirX * (28f * projScale)
        val wakeY = y - dirY * (28f * projScale)
        bulletPaint.color = Color.argb(185, 234, 88, 12)
        bulletPaint.strokeWidth = 11.5f * projScale
        canvas.drawLine(x, y, wakeX, wakeY, bulletPaint)
        fillPaint.color = COL_ORANGE
        canvas.drawCircle(x, y, r, fillPaint)
        fillPaint.color = COL_GOLD_PALE
        canvas.drawCircle(x + dirX * (r * 0.28f), y + dirY * (r * 0.28f), r * 0.56f, fillPaint)
      }

      "PARALLEL_AUTOCANNON" -> {
        // Orion: 24px dual-tone #38BDF8 / white needle bolt + #C084FC trailing spark
        val len = 24f * projScale
        val tailX = x - dirX * len
        val tailY = y - dirY * len
        bulletPaint.color = COL_SKY
        bulletPaint.strokeWidth = 4.0f * projScale
        canvas.drawLine(x, y, tailX, tailY, bulletPaint)
        bulletCorePaint.strokeWidth = 1.9f * projScale
        canvas.drawLine(x, y, tailX, tailY, bulletCorePaint)
        fillPaint.color = COL_VIOLET
        canvas.drawCircle(tailX, tailY, 3.0f * projScale, fillPaint)
      }

      "ION_NEEDLER" -> {
        // Umbra: 16px #C084FC trail + #E879F9 6.5px arc ring + white core
        val r = 6.5f * projScale * pulse
        val tailX = x - dirX * (16f * projScale)
        val tailY = y - dirY * (16f * projScale)
        bulletPaint.color = COL_VIOLET
        bulletPaint.strokeWidth = 5.0f * projScale
        canvas.drawLine(x, y, tailX, tailY, bulletPaint)
        ringPaint.strokeWidth = 2.8f * projScale
        ringPaint.color = COL_MAGENTA
        canvas.drawCircle(x, y, r, ringPaint)
        fillPaint.color = Color.WHITE
        canvas.drawCircle(x, y, r * 0.45f, fillPaint)
      }

      "TRI_PRISM" -> {
        // Solaris: 26px prismatic beam cycling #38BDF8, #FACC15, #C084FC by streamIndex % 3 + white core + crisp bright nose
        val len = 26f * projScale
        val tailX = x - dirX * len
        val tailY = y - dirY * len
        val beamCol = triPrismColors[(streamIndex and 0x7FFFFFFF) % triPrismColors.size]
        bulletPaint.color = Color.argb(128, Color.red(beamCol), Color.green(beamCol), Color.blue(beamCol))
        bulletPaint.strokeWidth = 7.2f * projScale
        canvas.drawLine(x, y, tailX, tailY, bulletPaint)
        bulletPaint.color = beamCol
        bulletPaint.strokeWidth = 4.4f * projScale
        canvas.drawLine(x, y, tailX, tailY, bulletPaint)
        bulletCorePaint.strokeWidth = 2.1f * projScale
        canvas.drawLine(x, y, tailX, tailY, bulletCorePaint)
        fillPaint.color = Color.WHITE
        canvas.drawCircle(x, y, 3.6f * projScale * pulse, fillPaint)
      }

      "TWIN_SCATTER" -> {
        // Manta: 6.8px bio-luminescent #34D399 emerald plasma spheres with soft #10B981 halo + white core
        val r = 6.8f * projScale
        fillPaint.color = Color.argb(95, 16, 185, 129)
        canvas.drawCircle(x, y, r * 1.55f, fillPaint)
        fillPaint.color = COL_EMERALD
        canvas.drawCircle(x, y, r, fillPaint)
        fillPaint.color = Color.WHITE
        canvas.drawCircle(x, y, r * 0.45f, fillPaint)
      }

      "ANGLED_PULSE" -> {
        // Eclipse: 28px heavy #EC4899 amethyst-cyan gravimetric lance bolt (strokeWidth 5.8f) + white core + #00F5D4 nose orb
        val len = 28f * projScale
        val tailX = x - dirX * len
        val tailY = y - dirY * len
        bulletPaint.color = COL_PINK
        bulletPaint.strokeWidth = 5.8f * projScale
        bulletCorePaint.strokeWidth = 2.6f * projScale
        canvas.drawLine(x, y, tailX, tailY, bulletPaint)
        canvas.drawLine(x, y, tailX, tailY, bulletCorePaint)
        fillPaint.color = COL_CYAN
        canvas.drawCircle(x, y, 4.2f * projScale, fillPaint)
      }

      else -> {
        // LIGHT_PULSE / fallback: 26px colorInt bolt + white core + #FACC15 nose orb
        val len = 26f * projScale
        val tailX = x - dirX * len
        val tailY = y - dirY * len
        bulletPaint.color = if (colorInt != 0) colorInt else COL_CYAN
        bulletPaint.strokeWidth = 5.2f * projScale
        bulletCorePaint.strokeWidth = 2.4f * projScale
        canvas.drawLine(x, y, tailX, tailY, bulletPaint)
        canvas.drawLine(x, y, tailX, tailY, bulletCorePaint)
        fillPaint.color = COL_GOLD
        canvas.drawCircle(x, y, 3.6f * projScale, fillPaint)
      }
    }
  }

  fun drawSecondaryOrdnance(
    canvas: Canvas,
    type: String,
    x: Float,
    y: Float,
    vx: Float,
    vy: Float,
    radius: Float,
    projScale: Float,
    tSec: Float,
    nowSpinRad: Float,
    isFriendly: Boolean = true,
    ownerHash: Int = 0,
  ) {
    when (type) {
      "SIEGE" -> {
        // Quasar Siege Bomb: 24px dark-iron/orange spiked nuclear core + 6 rotating outer reactor spikes & double shock-ring
        val coreR = 24f * projScale
        val spikeOuterR = 32f * projScale
        ringPaint.strokeWidth = 3.0f * projScale
        ringPaint.color = Color.argb(195, 249, 115, 22)
        canvas.drawCircle(x, y, coreR * 1.25f, ringPaint)
        ringPaint.strokeWidth = 1.8f * projScale
        ringPaint.color = Color.argb(135, 254, 240, 138)
        canvas.drawCircle(x, y, coreR * 1.48f, ringPaint)

        bulletPaint.color = COL_ORANGE_DEEP
        bulletPaint.strokeWidth = 5.2f * projScale
        for (i in 0 until 6) {
          val a = nowSpinRad + i * (PI.toFloat() / 3f)
          val sx0 = x + cos(a) * (coreR * 0.7f)
          val sy0 = y + sin(a) * (coreR * 0.7f)
          val sx1 = x + cos(a) * spikeOuterR
          val sy1 = y + sin(a) * spikeOuterR
          canvas.drawLine(sx0, sy0, sx1, sy1, bulletPaint)
        }

        fillPaint.color = COL_IRON_DARK
        canvas.drawCircle(x, y, coreR, fillPaint)
        fillPaint.color = COL_ORANGE
        canvas.drawCircle(x, y, coreR * 0.76f, fillPaint)
        fillPaint.color = COL_GOLD_PALE
        canvas.drawCircle(x, y, coreR * 0.42f, fillPaint)
      }

      "MINE" -> {
        // Manta Proximity Mine: #050A14 armored sphere + 6 beveled metallic contact prongs + blinking #EF4444/#F59E0B LED + dashed 85f trigger ring
        val r = 20f * projScale
        dashRingPaint.color = Color.argb(120, 239, 68, 68)
        dashRingPaint.strokeWidth = 1.8f
        canvas.drawCircle(x, y, 85f * projScale, dashRingPaint)

        for (i in 0 until 6) {
          val a = i * (PI.toFloat() / 3f)
          val sx = x + cos(a) * (r * 1.38f)
          val sy = y + sin(a) * (r * 1.38f)
          bulletPaint.color = COL_SLATE_DARK
          bulletPaint.strokeWidth = 5.2f * projScale
          canvas.drawLine(x, y, sx, sy, bulletPaint)
          bulletPaint.color = COL_SLATE_LIGHT
          bulletPaint.strokeWidth = 2.6f * projScale
          canvas.drawLine(x, y, sx, sy, bulletPaint)
          fillPaint.color = COL_AMBER
          canvas.drawCircle(sx, sy, 2.5f * projScale, fillPaint)
        }

        fillPaint.color = COL_NAVY_DARK
        canvas.drawCircle(x, y, r * 0.84f, fillPaint)
        ringPaint.strokeWidth = 1.8f * projScale
        ringPaint.color = COL_SLATE_MID
        canvas.drawCircle(x, y, r * 0.84f, ringPaint)
        fillPaint.color = Color.argb(95, 148, 163, 184)
        canvas.drawCircle(x - r * 0.22f, y - r * 0.22f, r * 0.28f, fillPaint)

        val calmGlow = 0.65f + 0.35f * sin(tSec * 2.4f)
        fillPaint.color = Color.argb((215f * calmGlow).roundToInt().coerceIn(120, 245), 245, 118, 42)
        canvas.drawCircle(x, y, r * 0.36f, fillPaint)
        fillPaint.color = Color.argb(235, 254, 240, 138)
        canvas.drawCircle(x - r * 0.08f, y - r * 0.08f, r * 0.11f, fillPaint)
      }

      "CHAKRAM" -> {
        val discR = radius.coerceAtLeast(22f) * projScale
        val spinRad = tSec * 15.5f + ((ownerHash and 0xFF) * 0.07f)
        val tailX = x - vx * 0.042f
        val tailY = y - vy * 0.042f
        bulletPaint.color = Color.argb(135, 245, 158, 11)
        bulletPaint.strokeWidth = discR * 0.72f
        canvas.drawLine(x, y, tailX, tailY, bulletPaint)
        ringPaint.strokeWidth = 2.4f * projScale
        ringPaint.color = Color.argb(165, 250, 204, 21)
        scratchRect.set(x - discR * 1.18f, y - discR * 1.18f, x + discR * 1.18f, y + discR * 1.18f)
        val rotDeg = (spinRad * 180f / PI.toFloat()) % 360f
        canvas.drawArc(scratchRect, rotDeg, 105f, false, ringPaint)
        canvas.drawArc(scratchRect, rotDeg + 180f, 105f, false, ringPaint)
        RiftSpriteBaker.drawChakramDiscOnCanvas(
          c = canvas,
          cx = x,
          cy = y,
          radius = discR,
          spinAngleRad = spinRad,
        )
      }

      "SWARM_DRONE" -> {
        val trimCol = if (isFriendly) COL_CYAN else COL_CORAL
        val coreCol = if (isFriendly) COL_SKY else COL_GOLD
        val spd = hypot(vx, vy)
        val heading = if (spd > 1f) atan2(vy, vx) else 0f
        val dx = cos(heading)
        val dy = sin(heading)
        val px = -dy
        val py = dx
        val dScale = projScale.coerceIn(0.75f, 1.5f)
        val noseLen = 17f * dScale
        val wingSpan = 13f * dScale

        // Twin plasma exhaust trails (zero-allocation loop)
        for (sideIdx in 0..1) {
          val side = if (sideIdx == 0) -0.52f else 0.52f
          val ex0 = x - dx * (noseLen * 0.45f) + px * (wingSpan * side)
          val ey0 = y - dy * (noseLen * 0.45f) + py * (wingSpan * side)
          bulletPaint.color = Color.argb(175, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol))
          bulletPaint.strokeWidth = 3.2f * dScale
          canvas.drawLine(ex0, ey0, ex0 - dx * (20f * dScale), ey0 - dy * (20f * dScale), bulletPaint)
        }

        // Outer energy halo
        ringPaint.strokeWidth = 1.8f * dScale
        ringPaint.color = Color.argb(115, Color.red(trimCol), Color.green(trimCol), Color.blue(trimCol))
        canvas.drawCircle(x, y, 16f * dScale, ringPaint)

        // 3D Delta Hunter Chassis
        scratchPath.reset()
        scratchPath.moveTo(x + dx * noseLen, y + dy * noseLen)
        scratchPath.lineTo(x - dx * (noseLen * 0.55f) + px * wingSpan, y - dy * (noseLen * 0.55f) + py * wingSpan)
        scratchPath.lineTo(x - dx * (noseLen * 0.22f), y - dy * (noseLen * 0.22f))
        scratchPath.lineTo(x - dx * (noseLen * 0.55f) - px * wingSpan, y - dy * (noseLen * 0.55f) - py * wingSpan)
        scratchPath.close()
        fillPaint.color = COL_CHASSIS_DARK
        canvas.drawPath(scratchPath, fillPaint)
        ringPaint.strokeWidth = 2.2f * dScale
        ringPaint.color = trimCol
        canvas.drawPath(scratchPath, ringPaint)
        fillPaint.color = coreCol
        canvas.drawCircle(x + dx * (noseLen * 0.18f), y + dy * (noseLen * 0.18f), 3.6f * dScale, fillPaint)
        fillPaint.color = Color.WHITE
        canvas.drawCircle(x + dx * (noseLen * 0.22f), y + dy * (noseLen * 0.22f), 1.7f * dScale, fillPaint)
      }

      "SHATTER_SHARD" -> {
        val spd = hypot(vx, vy).coerceAtLeast(1f)
        val dx = vx / spd
        val dy = vy / spd
        val len = 22f * projScale
        bulletPaint.color = COL_CORAL
        bulletPaint.strokeWidth = 5.4f * projScale
        canvas.drawLine(x, y, x - dx * len, y - dy * len, bulletPaint)
        bulletPaint.color = COL_GOLD
        bulletPaint.strokeWidth = 2.6f * projScale
        canvas.drawLine(x, y, x - dx * (len * 0.65f), y - dy * (len * 0.65f), bulletPaint)
        fillPaint.color = Color.WHITE
        canvas.drawCircle(x, y, 3.0f * projScale, fillPaint)
      }
    }
  }

  fun drawVolumetricContainmentField(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    timeSec: Float,
    outerColor: Int,
    midColor: Int,
    coreColor: Int,
    opacity: Float,
    turbulence: Float,
    glowIntensity: Float,
    borderWeight: Float,
  ) {
    if (radius <= 4f || opacity <= 0.02f) return
    val op = opacity.coerceIn(0.10f, 1.0f)
    val turb = turbulence.coerceIn(0.15f, 2.2f)
    val glow = glowIntensity.coerceIn(0.25f, 2.4f)
    var drewAgsl = false
    if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated && stasisContainmentShaderPool.isNotEmpty()) {
      val slot = (stasisContainmentShaderCursor++ and 0x7FFFFFFF) % stasisContainmentShaderPool.size
      val rt = stasisContainmentShaderPool[slot] as? RuntimeShader
      if (rt != null) {
        rt.setFloatUniform("uCenter", cx, cy)
        rt.setFloatUniform("uRadius", radius)
        rt.setFloatUniform("uTime", timeSec)
        rt.setFloatUniform("uTurbulence", turb)
        rt.setFloatUniform("uGlow", glow)
        rt.setFloatUniform("uOpacity", op)
        rt.setFloatUniform("uOuterRGB", Color.red(outerColor) / 255f, Color.green(outerColor) / 255f, Color.blue(outerColor) / 255f)
        rt.setFloatUniform("uMidRGB", Color.red(midColor) / 255f, Color.green(midColor) / 255f, Color.blue(midColor) / 255f)
        rt.setFloatUniform("uCoreRGB", Color.red(coreColor) / 255f, Color.green(coreColor) / 255f, Color.blue(coreColor) / 255f)
        stasisShaderPaint.shader = rt
        val bound = radius * 1.24f
        canvas.drawRect(cx - bound, cy - bound, cx + bound, cy + bound, stasisShaderPaint)
        stasisShaderPaint.shader = null
        drewAgsl = true
      }
    }
    if (!drewAgsl) {
      fillPaint.color =
        Color.argb((28 * op).roundToInt().coerceIn(8, 64), Color.red(outerColor), Color.green(outerColor), Color.blue(outerColor))
      canvas.drawCircle(cx, cy, radius * 0.94f, fillPaint)
      RiftSpriteBaker.drawFeatheredStormRingClouds(
        canvas = canvas,
        cx = cx,
        cy = cy,
        ringRadius = radius * 0.92f,
        puffBaseRadius = radius * 0.24f,
        puffCount = 14,
        timeSec = timeSec,
        spinRad = -timeSec * 0.28f,
        colorA = outerColor,
        colorB = midColor,
        alphaScale = (0.56f * op * glow.coerceIn(0.5f, 1.5f)).coerceIn(0.10f, 0.88f),
      )
    }

    val deepCol =
      Color.rgb(
        (Color.red(outerColor) * 0.56f).roundToInt().coerceIn(0, 255),
        (Color.green(outerColor) * 0.56f).roundToInt().coerceIn(0, 255),
        (Color.blue(outerColor) * 0.56f).roundToInt().coerceIn(0, 255),
      )
    RiftSpriteBaker.drawFractalPerimeterLightningArcs(
      canvas = canvas,
      cx = cx,
      cy = cy,
      radius = radius,
      timeSec = timeSec,
      spinRad = timeSec * 0.26f,
      arcCount = 6,
      deepColor = deepCol,
      midColor = outerColor,
      brightColor = midColor,
      coreColor = coreColor,
      fadeAlpha = (op * 0.90f).coerceIn(0.18f, 1.0f),
      strokeWeight = (borderWeight * 0.56f).coerceIn(0.45f, 1.15f),
      seedOffset = ((outerColor shr 8) and 0xFF) * 0.041f + cx * 0.0017f,
    )
  }

  fun drawStasisContainmentDome(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    timeSec: Float,
    fadeAlpha: Float,
    lastIngressAngle: Float = 0f,
    lastIngressTimer: Float = 0f,
    secondaryIngressAngle: Float = 0f,
    secondaryIngressTimer: Float = 0f,
  ) {
    val bubbleRec = RiftVisualForgeState.getRecipe(ForgeElementTarget.ECLIPSE_STASIS_BUBBLE)
    val bubblePrimary = VisualElementRecipe.parseHexColorSafe(bubbleRec.primaryHex, Color.rgb(236, 72, 153))
    val bubbleGlow = VisualElementRecipe.parseHexColorSafe(bubbleRec.glowHex, Color.rgb(0, 245, 212))
    val bubbleTrim = VisualElementRecipe.parseHexColorSafe(bubbleRec.trimHex, Color.rgb(244, 114, 182))
    val bubbleTurb = bubbleRec.shaderTurbulence.coerceIn(0.15f, 2.2f)
    val bubbleGlowMult = bubbleRec.glowIntensity.coerceIn(0.25f, 2.5f)
    val bubbleBorderMult = bubbleRec.borderWeight.coerceIn(0.5f, 2.4f)
    val effectiveAlpha = (fadeAlpha.coerceIn(0.15f, 1f) * bubbleRec.surfaceOpacity.coerceIn(0.25f, 1f))
    val spinPhase = timeSec * 1.55f * (0.65f + 0.35f * bubbleTurb)

    drawVolumetricContainmentField(
      canvas = canvas,
      cx = cx,
      cy = cy,
      radius = radius,
      timeSec = timeSec,
      outerColor = bubblePrimary,
      midColor = bubbleGlow,
      coreColor = bubbleTrim,
      opacity = effectiveAlpha,
      turbulence = bubbleTurb,
      glowIntensity = bubbleGlowMult,
      borderWeight = bubbleBorderMult,
    )

    RiftSpriteBaker.drawLocalizedIngressPlumes(
      canvas = canvas,
      cx = cx,
      cy = cy,
      outerRimR = radius * 0.985f,
      innerReachR = radius * 0.56f,
      plumeCount = 6,
      phaseRad = -spinPhase * 0.72f,
      outerColor = bubblePrimary,
      midColor = bubbleGlow,
      coreColor = Color.WHITE,
      fadeAlpha = (effectiveAlpha * 0.82f).coerceIn(0.15f, 0.95f),
      swirlBias = 0.18f,
    )

    if (lastIngressTimer > 0.01f) {
      RiftSpriteBaker.drawContactIngressBurstPlume(
        canvas = canvas,
        cx = cx,
        cy = cy,
        outerRimR = radius * 0.99f,
        ingressAngleRad = lastIngressAngle,
        intensity = (lastIngressTimer / 0.58f).coerceIn(0f, 1f) * effectiveAlpha,
        outerColor = bubblePrimary,
        midColor = bubbleGlow,
        coreColor = Color.WHITE,
      )
    }

    if (secondaryIngressTimer > 0.01f) {
      RiftSpriteBaker.drawContactIngressBurstPlume(
        canvas = canvas,
        cx = cx,
        cy = cy,
        outerRimR = radius * 0.99f,
        ingressAngleRad = secondaryIngressAngle,
        intensity = (secondaryIngressTimer / 0.58f).coerceIn(0f, 1f) * effectiveAlpha * 0.80f,
        outerColor = bubbleTrim,
        midColor = bubbleGlow,
        coreColor = Color.WHITE,
      )
    }
  }

  fun drawFluxConduitField(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    lifeFrac: Float,
    timeSec: Float,
    isAllied: Boolean,
  ) {
    val fade = (lifeFrac * 3.5f).coerceIn(0.25f, 1f)
    val rCol = if (isAllied) 52 else 249
    val gCol = if (isAllied) 211 else 115
    val bCol = if (isAllied) 153 else 22
    val rimCol = if (isAllied) COL_CYAN else COL_CORAL

    conduitFillPaint.color = Color.argb((38 * fade).roundToInt().coerceIn(0, 120), rCol, gCol, bCol)
    canvas.drawCircle(cx, cy, radius, conduitFillPaint)

    conduitStrokePaint.strokeWidth = 3.2f
    conduitStrokePaint.color = Color.argb((210 * fade).roundToInt().coerceIn(0, 255), rCol, gCol, bCol)
    canvas.drawCircle(cx, cy, radius, conduitStrokePaint)

    // Pulsing inward concentric recharge ripples
    for (wave in 0 until 2) {
      val phase = ((timeSec * 0.72f + wave * 0.5f) % 1.0f)
      val rippleR = radius * (1.0f - phase * 0.82f)
      val rippleAlpha = ((1f - abs(phase - 0.5f) * 2f) * 145f * fade).roundToInt().coerceIn(0, 180)
      conduitStrokePaint.strokeWidth = 2.0f
      conduitStrokePaint.color = Color.argb(rippleAlpha, Color.red(rimCol), Color.green(rimCol), Color.blue(rimCol))
      canvas.drawCircle(cx, cy, rippleR, conduitStrokePaint)
    }

    // Remaining-duration perimeter sweep arc
    val clampedFrac = lifeFrac.coerceIn(0f, 1f)
    scratchRect.set(cx - radius - 6f, cy - radius - 6f, cx + radius + 6f, cy + radius + 6f)
    conduitStrokePaint.strokeWidth = 4.2f
    conduitStrokePaint.color = Color.argb((235 * fade).roundToInt().coerceIn(0, 255), Color.red(rimCol), Color.green(rimCol), Color.blue(rimCol))
    canvas.drawArc(scratchRect, -90f, 360f * clampedFrac, false, conduitStrokePaint)
  }

  fun drawPlasmaShieldCorona(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    stacks: Int,
    timeSec: Float,
  ) {
    val st = stacks.coerceIn(1, 3)
    val pulse = 0.96f + 0.04f * sin(timeSec * 2.6f)
    val drawnR = radius * pulse
    plasmaCoronaFillPaint.color = Color.argb(34 + st * 8, 251, 113, 133)
    canvas.drawCircle(cx, cy, drawnR, plasmaCoronaFillPaint)
    plasmaCoronaRingPaint.strokeWidth = 3.2f + st * 0.6f
    plasmaCoronaRingPaint.color = Color.argb(225, 251, 113, 133)
    canvas.drawCircle(cx, cy, drawnR, plasmaCoronaRingPaint)
    plasmaCoronaRingPaint.strokeWidth = 2.0f
    plasmaCoronaRingPaint.color = Color.argb(175, 249, 115, 22)
    canvas.drawCircle(cx, cy, drawnR * (0.76f + 0.04f * cos(timeSec * 2.2f)), plasmaCoronaRingPaint)
  }

  fun drawLanceBeam(
    canvas: Canvas,
    muzzleX: Float,
    muzzleY: Float,
    endX: Float,
    endY: Float,
    widthPx: Float,
    tSec: Float,
  ) {
    val wPx = widthPx.coerceIn(12f, 54f)
    val pulseW = 1f + 0.05f * sin(tSec * 3.2f)

    // Outer violet-magenta plasma sheath
    bulletPaint.color = Color.argb(115, 168, 85, 247)
    bulletPaint.strokeWidth = wPx * 1.65f * pulseW
    canvas.drawLine(muzzleX, muzzleY, endX, endY, bulletPaint)

    // Mid focused amethyst-cyan lance body
    bulletPaint.color = Color.argb(215, 217, 70, 239)
    bulletPaint.strokeWidth = wPx * 0.92f * pulseW
    canvas.drawLine(muzzleX, muzzleY, endX, endY, bulletPaint)

    // White-cyan razor core
    bulletCorePaint.color = Color.WHITE
    bulletCorePaint.strokeWidth = (wPx * 0.36f).coerceAtLeast(3.4f)
    canvas.drawLine(muzzleX, muzzleY, endX, endY, bulletCorePaint)

    // Muzzle lens & non-penetrating impact flare
    fillPaint.color = COL_MAGENTA
    canvas.drawCircle(muzzleX, muzzleY, wPx * 0.52f, fillPaint)
    fillPaint.color = Color.WHITE
    canvas.drawCircle(muzzleX, muzzleY, wPx * 0.24f, fillPaint)

    val flareR = wPx * (0.72f + 0.08f * sin(tSec * 3.4f))
    ringPaint.strokeWidth = 2.6f
    ringPaint.color = COL_CYAN
    canvas.drawCircle(endX, endY, flareR * 1.18f, ringPaint)
    fillPaint.color = COL_FUCHSIA
    canvas.drawCircle(endX, endY, flareR * 0.78f, fillPaint)
    fillPaint.color = Color.WHITE
    canvas.drawCircle(endX, endY, flareR * 0.38f, fillPaint)
  }

  fun drawTractorWeb(
    canvas: Canvas,
    muzzleX: Float,
    muzzleY: Float,
    targetX: Float,
    targetY: Float,
    targetRadius: Float,
    tSec: Float,
  ) {
    val dx = targetX - muzzleX
    val dy = targetY - muzzleY
    val dist = hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / dist
    val uy = dy / dist
    val px = -uy
    val py = ux

    // Soft gravimetric tether glow
    bulletPaint.color = Color.argb(86, 16, 185, 129)
    bulletPaint.strokeWidth = 18f
    canvas.drawLine(muzzleX, muzzleY, targetX, targetY, bulletPaint)

    // Dual braided laser-web strands + transverse harmonic web rungs
    val segs = 12
    var prevAx = muzzleX
    var prevAy = muzzleY
    var prevBx = muzzleX
    var prevBy = muzzleY
    for (step in 1..segs) {
      val frac = step / segs.toFloat()
      val env = sin(frac * PI.toFloat())
      val wave = sin(frac * 9.5f - tSec * 12f) * (16f * env + 4f)
      val cxPt = muzzleX + dx * frac
      val cyPt = muzzleY + dy * frac
      val ax = cxPt + px * wave
      val ay = cyPt + py * wave
      val bx = cxPt - px * wave
      val by = cyPt - py * wave
      ringPaint.strokeWidth = 2.6f
      ringPaint.color = Color.argb(225, 52, 211, 153)
      canvas.drawLine(prevAx, prevAy, ax, ay, ringPaint)
      ringPaint.color = Color.argb(215, 0, 245, 212)
      canvas.drawLine(prevBx, prevBy, bx, by, ringPaint)
      if (step < segs && step % 2 == 0) {
        ringPaint.strokeWidth = 1.6f
        ringPaint.color = Color.argb(150, 167, 243, 208)
        canvas.drawLine(ax, ay, bx, by, ringPaint)
      }
      prevAx = ax
      prevAy = ay
      prevBx = bx
      prevBy = by
    }

    // Snare containment rings around the caught ship
    val snareR = targetRadius * (1.16f + 0.06f * sin(tSec * 9f))
    ringPaint.strokeWidth = 3.0f
    ringPaint.color = Color.argb(225, 52, 211, 153)
    canvas.drawCircle(targetX, targetY, snareR, ringPaint)
    ringPaint.strokeWidth = 1.8f
    ringPaint.color = Color.argb(180, 0, 245, 212)
    canvas.drawCircle(targetX, targetY, snareR * 0.82f, ringPaint)
  }

  fun drawEmergenceHexShield(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    domeR: Float,
    frac: Float,
    phaseShieldTimer: Float,
    tSec: Float,
  ) {
    val clampedFrac = frac.coerceIn(0f, 1f)
    if (clampedFrac <= 0.005f) return
    val pulse = 0.5f + 0.5f * sin(tSec * 2.4f + cx * 0.01f)
    // Seizure-safe smooth monotonic fade-out during the final 1.15s (zero high-frequency strobing)
    val calmFade =
      if (phaseShieldTimer < 1.15f) (0.38f + 0.62f * (phaseShieldTimer / 1.15f).coerceIn(0f, 1f)) else 1f
    val alphaScale = (0.35f + 0.65f * clampedFrac).coerceIn(0.22f, 1f) * calmFade

    // 1. Semi-opaque translucent cyan-blue dome interior
    hexShieldFillPaint.color = Color.argb((68f * alphaScale + 10f * pulse).roundToInt().coerceIn(14, 110), 14, 165, 233)
    canvas.drawCircle(cx, cy, domeR, hexShieldFillPaint)

    // 2. Clipped hexagonal honeycomb energy lattice (zero allocations)
    canvas.save()
    hexClipPath.reset()
    hexClipPath.addCircle(cx, cy, domeR - 1.5f, Path.Direction.CW)
    canvas.clipPath(hexClipPath)

    hexGridPath.reset()
    val hexR = (domeR * (11.5f / 49f)).coerceAtLeast(8.5f)
    val dxStep = hexR * 1.5f
    val dyStep = hexR * 1.7320508f
    val drift = (tSec * 10f) % dyStep
    var colIdx = -4
    while (colIdx <= 4) {
      val cxCell = cx + colIdx * dxStep
      val yParity = if ((colIdx and 1) != 0) dyStep * 0.5f else 0f
      var rowIdx = -4
      while (rowIdx <= 4) {
        val cyCell = cy + rowIdx * dyStep + yParity - drift * 0.5f
        val ddx = cxCell - cx
        val ddy = cyCell - cy
        if (ddx * ddx + ddy * ddy <= (domeR + hexR) * (domeR + hexR)) {
          for (v in 0 until 6) {
            val a = v * 1.0471976f
            val vx = cxCell + cos(a) * hexR
            val vy = cyCell + sin(a) * hexR
            if (v == 0) hexGridPath.moveTo(vx, vy) else hexGridPath.lineTo(vx, vy)
          }
          hexGridPath.close()
        }
        rowIdx++
      }
      colIdx++
    }
    hexShieldGridPaint.color = Color.argb((148f * alphaScale + 22f * pulse).roundToInt().coerceIn(28, 210), 103, 232, 249)
    canvas.drawPath(hexGridPath, hexShieldGridPaint)
    canvas.restore()

    // 3. Soft outer rim + crisp 360->0 countdown sweep arc
    scratchRect.set(cx - domeR, cy - domeR, cx + domeR, cy + domeR)
    hexShieldArcPaint.strokeWidth = 2.0f
    hexShieldArcPaint.color = Color.argb((90f * alphaScale).roundToInt().coerceIn(20, 120), 56, 189, 248)
    canvas.drawCircle(cx, cy, domeR, hexShieldArcPaint)

    hexShieldArcPaint.strokeWidth = 3.8f
    hexShieldArcPaint.color = Color.argb((235f * calmFade).roundToInt().coerceIn(45, 255), 0, 245, 212)
    canvas.drawArc(scratchRect, -90f, 360f * clampedFrac, false, hexShieldArcPaint)
  }

  fun drawShieldImpactRipple(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    shipRadius: Float,
    impactAngle: Float,
    intensity: Float,
  ) {
    val r = shipRadius + 12f
    scratchRect.set(cx - r, cy - r, cx + r, cy + r)
    val degCenter = impactAngle * (180f / PI.toFloat())
    val alpha = (intensity.coerceIn(0f, 1f) * 255f).toInt()
    shieldRipplePaint.color = Color.argb(alpha, 56, 189, 248)
    canvas.drawArc(scratchRect, degCenter - 30f, 60f, false, shieldRipplePaint)
  }

  fun drawShockwaveRing(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    maxRadius: Float,
    colorInt: Int,
  ) {
    val fade = (1f - radius / maxRadius.coerceAtLeast(1f)).coerceIn(0f, 1f)
    if (fade <= 0.01f) return
    shockwavePaint.color = colorInt
    shockwavePaint.alpha = (fade * 230f).toInt().coerceIn(0, 255)
    canvas.drawCircle(cx, cy, radius, shockwavePaint)
    shockwavePaint.alpha = 255
  }

  fun drawResonanceLeaderHalo(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    baseRadius: Float,
    style: Int,
    tSec: Float,
    alphaScale: Float,
  ) {
    val aScale = alphaScale.coerceIn(0f, 1f)
    if (aScale <= 0.02f) return
    val spinDeg = (tSec * 44f) % 360f

    when (style.coerceIn(0, 3)) {
      1 -> {
        val rOuter = baseRadius * 1.12f
        val rInner = baseRadius * 0.94f
        cosmeticStrokePaint.strokeWidth = 2.6f
        cosmeticStrokePaint.color = Color.argb((235f * aScale).roundToInt(), 250, 204, 21)
        canvas.drawCircle(cx, cy, rOuter, cosmeticStrokePaint)
        cosmeticStrokePaint.strokeWidth = 1.6f
        cosmeticStrokePaint.color = Color.argb((200f * aScale).roundToInt(), 254, 240, 138)
        canvas.drawCircle(cx, cy, rInner, cosmeticStrokePaint)
        for (i in 0 until 6) {
          val a = (spinDeg + i * 60f) * PI.toFloat() / 180f
          val ca = cos(a)
          val sa = sin(a)
          val px = -sa
          val py = ca
          val tipX = cx + ca * (rOuter + 12f)
          val tipY = cy + sa * (rOuter + 12f)
          val baseX = cx + ca * (rOuter + 2f)
          val baseY = cy + sa * (rOuter + 2f)
          cosmeticStrokePaint.strokeWidth = 2.5f
          cosmeticStrokePaint.color = Color.argb((245f * aScale).roundToInt(), 254, 240, 138)
          canvas.drawLine(baseX + px * 6f, baseY + py * 6f, tipX, tipY, cosmeticStrokePaint)
          canvas.drawLine(baseX - px * 6f, baseY - py * 6f, tipX, tipY, cosmeticStrokePaint)
        }
      }

      2 -> {
        val rOrbit = baseRadius * 1.10f
        cosmeticStrokePaint.strokeWidth = 2.2f
        cosmeticStrokePaint.color = Color.argb((205f * aScale).roundToInt(), 168, 85, 247)
        canvas.drawCircle(cx, cy, rOrbit, cosmeticStrokePaint)
        for (i in 0 until 4) {
          val a = (spinDeg * 1.15f + i * 90f) * PI.toFloat() / 180f
          val nx = cx + cos(a) * rOrbit
          val ny = cy + sin(a) * rOrbit
          val d = 7.5f
          cosmeticPath.reset()
          cosmeticPath.moveTo(nx, ny - d)
          cosmeticPath.lineTo(nx + d * 0.72f, ny)
          cosmeticPath.lineTo(nx, ny + d)
          cosmeticPath.lineTo(nx - d * 0.72f, ny)
          cosmeticPath.close()
          cosmeticFillPaint.color = Color.argb((235f * aScale).roundToInt(), 192, 132, 252)
          canvas.drawPath(cosmeticPath, cosmeticFillPaint)
          cosmeticFillPaint.color = Color.argb((245f * aScale).roundToInt(), 245, 208, 254)
          canvas.drawCircle(nx, ny, 2.6f, cosmeticFillPaint)
        }
      }

      3 -> {
        val rCyan = baseRadius * 1.16f
        val rCrimson = baseRadius * 0.98f
        scratchRect.set(cx - rCyan, cy - rCyan, cx + rCyan, cy + rCyan)
        cosmeticStrokePaint.strokeWidth = 2.8f
        cosmeticStrokePaint.color = Color.argb((240f * aScale).roundToInt(), 0, 245, 212)
        for (i in 0 until 3) {
          canvas.drawArc(scratchRect, spinDeg + i * 120f, 68f, false, cosmeticStrokePaint)
        }
        scratchRect.set(cx - rCrimson, cy - rCrimson, cx + rCrimson, cy + rCrimson)
        cosmeticStrokePaint.strokeWidth = 2.6f
        cosmeticStrokePaint.color = Color.argb((235f * aScale).roundToInt(), 251, 113, 133)
        for (i in 0 until 3) {
          canvas.drawArc(scratchRect, -spinDeg * 1.35f + i * 120f + 24f, 62f, false, cosmeticStrokePaint)
        }
        cosmeticFillPaint.color = Color.argb((245f * aScale).roundToInt(), 248, 250, 252)
        for (i in 0 until 3) {
          val a = (spinDeg + i * 120f + 34f) * PI.toFloat() / 180f
          canvas.drawCircle(cx + cos(a) * rCyan, cy + sin(a) * rCyan, 3.2f, cosmeticFillPaint)
        }
      }

      else -> {
        val rRet = baseRadius * 1.06f
        scratchRect.set(cx - rRet, cy - rRet, cx + rRet, cy + rRet)
        cosmeticStrokePaint.strokeWidth = 2.5f
        cosmeticStrokePaint.color = Color.argb((230f * aScale).roundToInt(), 245, 158, 11)
        for (i in 0 until 4) {
          canvas.drawArc(scratchRect, spinDeg + i * 90f, 44f, false, cosmeticStrokePaint)
        }
      }
    }
  }

  fun drawKillFinisherBurst(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    style: Int,
    progress: Float,
    scale: Float,
  ) {
    val prog = progress.coerceIn(0f, 1f)
    val inv = (1f - prog).coerceIn(0f, 1f)
    if (inv <= 0.01f) return

    when (style.coerceIn(0, 5)) {
      1 -> {
        if (prog < 0.48f) {
          val pIn = prog / 0.48f
          val pullR = (165f * (1f - pIn * 0.82f)) * scale
          cosmeticFillPaint.color = Color.argb((125f * (0.4f + 0.6f * pIn)).roundToInt(), 79, 70, 229)
          canvas.drawCircle(cx, cy, pullR * 0.42f, cosmeticFillPaint)
          cosmeticStrokePaint.strokeWidth = 4.2f
          cosmeticStrokePaint.color = Color.argb(225, 129, 140, 248)
          canvas.drawCircle(cx, cy, pullR, cosmeticStrokePaint)
          cosmeticStrokePaint.strokeWidth = 2.2f
          cosmeticStrokePaint.color = Color.argb(230, 192, 132, 252)
          for (i in 0 until 8) {
            val a = i * (PI.toFloat() * 0.25f) + pIn * 1.6f
            canvas.drawLine(
              cx + cos(a) * pullR,
              cy + sin(a) * pullR,
              cx + cos(a) * (pullR * 0.34f),
              cy + sin(a) * (pullR * 0.34f),
              cosmeticStrokePaint,
            )
          }
        } else {
          val pOut = ((prog - 0.48f) / 0.52f).coerceIn(0f, 1f)
          val fadeOut = 1f - pOut
          val snapR = (28f + 225f * pOut) * scale
          cosmeticStrokePaint.strokeWidth = 6.5f * fadeOut + 1.5f
          cosmeticStrokePaint.color = Color.argb((235f * fadeOut).roundToInt(), 0, 245, 212)
          canvas.drawCircle(cx, cy, snapR, cosmeticStrokePaint)
          cosmeticStrokePaint.strokeWidth = 3.2f * fadeOut + 1f
          cosmeticStrokePaint.color = Color.argb((220f * fadeOut).roundToInt(), 168, 85, 247)
          canvas.drawCircle(cx, cy, snapR * 0.78f, cosmeticStrokePaint)
        }
      }

      2 -> {
        val coronaR = (28f + 195f * prog) * scale
        cosmeticFillPaint.color = Color.argb((110f * inv).roundToInt(), 250, 204, 21)
        canvas.drawCircle(cx, cy, coronaR * 0.44f, cosmeticFillPaint)
        cosmeticStrokePaint.strokeWidth = 5.4f * inv + 1.4f
        cosmeticStrokePaint.color = Color.argb((240f * inv).roundToInt(), 250, 204, 21)
        canvas.drawCircle(cx, cy, coronaR, cosmeticStrokePaint)
        cosmeticStrokePaint.strokeWidth = 2.6f * inv + 0.9f
        cosmeticStrokePaint.color = Color.argb((245f * inv).roundToInt(), 254, 240, 138)
        for (i in 0 until 12) {
          val a = i * (PI.toFloat() / 6f) + prog * 0.85f
          val r0 = coronaR * 0.32f
          val r1 = coronaR * (if (i % 2 == 0) 1.32f else 1.05f)
          canvas.drawLine(cx + cos(a) * r0, cy + sin(a) * r0, cx + cos(a) * r1, cy + sin(a) * r1, cosmeticStrokePaint)
        }
      }

      3 -> {
        val shatterR = (24f + 205f * prog) * scale
        cosmeticStrokePaint.strokeWidth = 4.2f * inv + 1.2f
        cosmeticStrokePaint.color = Color.argb((220f * inv).roundToInt(), 168, 85, 247)
        canvas.drawCircle(cx, cy, shatterR * 0.78f, cosmeticStrokePaint)
        for (i in 0 until 8) {
          val a = i * (PI.toFloat() * 0.25f) + prog * 1.15f
          val sx = cx + cos(a) * shatterR
          val sy = cy + sin(a) * shatterR
          val len = (24f * inv + 7f) * scale
          val wid = (8.5f * inv + 2.5f) * scale
          val ca = cos(a)
          val sa = sin(a)
          cosmeticPath.reset()
          cosmeticPath.moveTo(sx + ca * len, sy + sa * len)
          cosmeticPath.lineTo(sx - sa * wid, sy + ca * wid)
          cosmeticPath.lineTo(sx - ca * len * 0.65f, sy - sa * len * 0.65f)
          cosmeticPath.lineTo(sx + sa * wid, sy - ca * wid)
          cosmeticPath.close()
          cosmeticFillPaint.color = Color.argb((230f * inv).roundToInt(), 192, 132, 252)
          canvas.drawPath(cosmeticPath, cosmeticFillPaint)
          cosmeticStrokePaint.strokeWidth = 1.6f
          cosmeticStrokePaint.color = Color.argb((245f * inv).roundToInt(), 245, 208, 254)
          canvas.drawPath(cosmeticPath, cosmeticStrokePaint)
        }
      }

      4 -> {
        val apexR = (26f + 220f * prog) * scale
        val rotDeg = prog * 260f
        cosmeticFillPaint.color = Color.argb((145f * inv).roundToInt(), 255, 255, 255)
        canvas.drawCircle(cx, cy, apexR * 0.26f, cosmeticFillPaint)

        scratchRect.set(cx - apexR, cy - apexR, cx + apexR, cy + apexR)
        cosmeticStrokePaint.strokeWidth = 5.2f * inv + 1.4f
        cosmeticStrokePaint.color = Color.argb((240f * inv).roundToInt(), 251, 113, 133)
        canvas.drawArc(scratchRect, rotDeg, 130f, false, cosmeticStrokePaint)
        canvas.drawArc(scratchRect, rotDeg + 180f, 130f, false, cosmeticStrokePaint)

        val innerR = apexR * 0.76f
        scratchRect.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR)
        cosmeticStrokePaint.strokeWidth = 4.4f * inv + 1.2f
        cosmeticStrokePaint.color = Color.argb((245f * inv).roundToInt(), 0, 245, 212)
        canvas.drawArc(scratchRect, -rotDeg * 1.25f + 40f, 120f, false, cosmeticStrokePaint)
        canvas.drawArc(scratchRect, -rotDeg * 1.25f + 220f, 120f, false, cosmeticStrokePaint)

        cosmeticStrokePaint.strokeWidth = 2.4f * inv + 0.8f
        for (i in 0 until 8) {
          val a = i * (PI.toFloat() * 0.25f) + prog * 1.4f
          cosmeticStrokePaint.color =
            if (i % 2 == 0) Color.argb((235f * inv).roundToInt(), 0, 245, 212)
            else Color.argb((235f * inv).roundToInt(), 251, 113, 133)
          canvas.drawLine(
            cx + cos(a) * (apexR * 0.25f),
            cy + sin(a) * (apexR * 0.25f),
            cx + cos(a) * (apexR * 1.18f),
            cy + sin(a) * (apexR * 1.18f),
            cosmeticStrokePaint,
          )
        }
      }

      5 -> {
        val prismR = (26f + 210f * prog) * scale
        cosmeticStrokePaint.strokeWidth = 4.0f * inv + 1.1f
        for (i in 0 until 12) {
          val a = i * (PI.toFloat() / 6f) + prog * 1.6f
          val col = prismFinisherColors[i % prismFinisherColors.size]
          cosmeticStrokePaint.color = Color.argb((235f * inv).roundToInt(), Color.red(col), Color.green(col), Color.blue(col))
          canvas.drawLine(
            cx + cos(a) * (prismR * 0.20f),
            cy + sin(a) * (prismR * 0.20f),
            cx + cos(a) * prismR,
            cy + sin(a) * prismR,
            cosmeticStrokePaint,
          )
        }
        cosmeticFillPaint.color = Color.argb((220f * inv).roundToInt(), 255, 255, 255)
        canvas.drawCircle(cx, cy, prismR * 0.24f * inv, cosmeticFillPaint)
      }

      else -> {
        val novaR = (24f + 185f * prog) * scale
        cosmeticFillPaint.color = Color.argb((120f * inv).roundToInt(), 245, 158, 11)
        canvas.drawCircle(cx, cy, novaR * 0.36f, cosmeticFillPaint)
        cosmeticStrokePaint.strokeWidth = 5.0f * inv + 1.2f
        cosmeticStrokePaint.color = Color.argb((235f * inv).roundToInt(), 0, 245, 212)
        canvas.drawCircle(cx, cy, novaR, cosmeticStrokePaint)
        cosmeticStrokePaint.strokeWidth = 3.0f * inv + 1.0f
        cosmeticStrokePaint.color = Color.argb((230f * inv).roundToInt(), 250, 204, 21)
        canvas.drawCircle(cx, cy, novaR * 0.68f, cosmeticStrokePaint)
      }
    }
  }

  fun drawShipWithShadow(
    canvas: Canvas,
    bmp: Bitmap,
    cx: Float,
    cy: Float,
    headingRad: Float,
    drawSize: Float,
    alphaInt: Int = 255,
    isCloaked: Boolean = false,
    skinStyleOverride: Int = RiftSpriteBaker.activeHullTrimStyle,
    shipId: Int = 0,
    speedRatio: Float = 0.55f,
    isAfterburner: Boolean = false,
    isPhaseShieldActive: Boolean = false,
    tSec: Float = -1f,
    lowGraphics: Boolean = RiftSpriteBaker.lowGraphicsMode,
    bankRoll: Float = 0f,
    climbArc: Float = 0f,
    pitchTiltDeg: Float = 0f,
  ) {
    val useAuthoredArmorPass =
      !lowGraphics && !isCloaked && isAuthoredShipSpriteActive(shipId, lowGraphics)
    val armorBmp =
      if (useAuthoredArmorPass) {
        RiftSpriteBaker.getAuthoredShipLayer1BaseBitmap(shipId, skinStyleOverride)
      } else {
        null
      }
    val hasAuthoredArmorLayer = armorBmp != null
    val hasAuthoredSpriteFallback = useAuthoredArmorPass && !hasAuthoredArmorLayer
    val baseHullBmp = if (hasAuthoredArmorLayer) armorBmp!! else bmp

    val halfBmp = baseHullBmp.width * 0.5f
    if (halfBmp <= 0f) return
    val footprintScale =
      if (!lowGraphics && shipId in AUTHORED_SHIP_IDS) {
        RiftSpriteBaker.hullFootprintNormalizationForShip(shipId)
      } else {
        1.0f
      }
    val effectiveDrawSize = drawSize * footprintScale
    val drawScale = effectiveDrawSize / baseHullBmp.width.toFloat()
    val headingDeg = headingRad * 180f / PI.toFloat()
    val clampedRoll = bankRoll.coerceIn(-1.5f, 1.5f)
    val clampedClimb = climbArc.coerceIn(0f, 1f)
    val normPitchDeg = ((pitchTiltDeg % 360f) + 360f) % 360f
    val rawSignedPitchDeg = if (normPitchDeg > 180f) normPitchDeg - 360f else normPitchDeg
    // Smoothly bound screen pitch into a volumetric 3D gimbal cone (+/-44 deg) so 360-degree inspection
    // stays solid and never squashes Pulsar into a paper-thin edge sliver.
    val signedPitchDeg = sin(rawSignedPitchDeg * PI.toFloat() / 180f) * 44f
    val hasScreenPitch = abs(signedPitchDeg) > 0.25f
    val screenPitchRad = signedPitchDeg * PI.toFloat() / 180f
    val cosScreenPitch = if (hasScreenPitch) cos(screenPitchRad) else 1f
    val sinScreenPitch = if (hasScreenPitch) sin(screenPitchRad) else 0f

    val hasBankRoll = abs(clampedRoll) > 0.005f
    val rollRad = if (hasBankRoll) clampedRoll * 0.86f else 0f
    val cosRoll = if (hasBankRoll) cos(rollRad) else 1f
    val sinRoll = if (hasBankRoll) sin(rollRad) else 0f
    val lateralFactor = if (hasBankRoll) abs(cosRoll).coerceAtLeast(0.28f) else 1f
    val effectiveClimb =
      (clampedClimb + ((abs(clampedRoll) - 0.88f).coerceAtLeast(0f) / 0.62f) * 0.35f).coerceIn(0f, 1f)
    val hasClimbPitch = effectiveClimb > 0.005f
    val has3dTilt = hasBankRoll || hasClimbPitch
    // Strong nose-to-tail foreshortening during vertical flip climb
    val pitchFactor = if (hasClimbPitch) (1f - effectiveClimb * 0.56f).coerceAtLeast(0.36f) else 1f
    val rollSkewY = if (hasBankRoll) sinRoll * 0.22f else 0f
    val pitchSkewX = if (hasBankRoll && hasClimbPitch) -sinRoll * effectiveClimb * 0.14f else 0f
    val altitudeScale = 1f + effectiveClimb * 0.30f
    val fxTimeSec = if (tSec >= 0f && tSec.isFinite()) tSec else currentMonotonicTimeSec()

    // Build true 3D projective perspective matrices (zero per-frame heap allocations):
    // 1) Local ship vertical flip pitch (around lateral Y axis) + aileron roll (around +X flight axis)
    // 2) Optional bounded screen-space pitch tilt (for Hangar close-up inspection without edge-squash)
    val use3dCamera = !lowGraphics && has3dTilt
    if (use3dCamera) {
      val rollDeg = (clampedRoll * 46f).coerceIn(-62f, 62f)
      val climbPitchDeg = (effectiveClimb * 72f).coerceIn(0f, 74f)
      val zLift = -effectiveClimb * effectiveDrawSize * 0.34f
      ship3dCamera.save()
      ship3dCamera.translate(0f, 0f, zLift)
      ship3dCamera.rotateY(-climbPitchDeg)
      ship3dCamera.rotateX(rollDeg)
      ship3dCamera.getMatrix(ship3dMatrix)
      ship3dCamera.restore()
    }
    val useScreenPitchCamera = !lowGraphics && hasScreenPitch
    if (useScreenPitchCamera) {
      ship3dCamera.save()
      ship3dCamera.rotateX(signedPitchDeg)
      ship3dCamera.getMatrix(shipPitch3dMatrix)
      ship3dCamera.restore()
    }

    if (!isCloaked) {
      val shadowScale = (0.96f - effectiveClimb * 0.26f).coerceAtLeast(0.64f)
      val shadowOffX = 8f + sinRoll * 11f + effectiveClimb * 26f
      val shadowOffY = 12f + effectiveClimb * 34f + sinScreenPitch * 14f
      shadowMatrix.reset()
      shadowMatrix.postTranslate(-halfBmp, -halfBmp)
      shadowMatrix.postScale(
        drawScale * pitchFactor * shadowScale,
        drawScale * lateralFactor * shadowScale * 0.96f,
      )
      if (has3dTilt) shadowMatrix.postSkew(pitchSkewX, rollSkewY)
      shadowMatrix.postRotate(headingDeg)
      if (hasScreenPitch) {
        shadowMatrix.postScale(1f, abs(cosScreenPitch).coerceAtLeast(0.45f))
      }
      shadowMatrix.postTranslate(cx + shadowOffX, cy + shadowOffY)
      val shadowAlphaFactor = (1f - effectiveClimb * 0.48f).coerceIn(0.32f, 1f)
      shipShadowPaint.alpha = ((alphaInt / 255f) * 255f * shadowAlphaFactor).roundToInt().coerceIn(0, 255)
      canvas.drawBitmap(baseHullBmp, shadowMatrix, shipShadowPaint)
    }

    shipMatrix.reset()
    shipMatrix.postTranslate(-halfBmp, -halfBmp)
    if (use3dCamera) {
      shipMatrix.postScale(drawScale * altitudeScale, drawScale * altitudeScale)
      shipMatrix.postConcat(ship3dMatrix)
    } else {
      shipMatrix.postScale(
        drawScale * altitudeScale * pitchFactor,
        drawScale * altitudeScale * lateralFactor,
      )
      if (has3dTilt) shipMatrix.postSkew(pitchSkewX, rollSkewY)
    }
    shipMatrix.postRotate(headingDeg)
    if (useScreenPitchCamera) {
      shipMatrix.postConcat(shipPitch3dMatrix)
    } else if (hasScreenPitch) {
      val lowGfxPitchScaleY = (if (cosScreenPitch >= 0f) 1f else -1f) * abs(cosScreenPitch).coerceAtLeast(0.45f)
      shipMatrix.postScale(1f, lowGfxPitchScaleY)
    }
    shipMatrix.postTranslate(cx, cy)

    val depthScale = (effectiveDrawSize / 128f).coerceIn(0.50f, 2.25f)
    val applySpherical3dVolume = !isCloaked && !lowGraphics && (has3dTilt || hasScreenPitch)
    val tiltMag =
      if (applySpherical3dVolume) {
        (hypot(sinRoll, sinScreenPitch) + effectiveClimb * 0.55f).coerceIn(0f, 1f)
      } else {
        0f
      }
    if (!isCloaked && !lowGraphics && !hasAuthoredArmorLayer && applySpherical3dVolume) {
      // Sculpted 2.5D beveled thickness stack strictly for tilted procedural hulls (never applied to
      // authored Set 1/Set 2/Set 3 sprites so authored hulls stay single-pass and never appear doubled)
      val cosHeading = cos(headingRad)
      val sinHeading = sin(headingRad)
      val alphaNorm = alphaInt.coerceIn(0, 255) / 255f
      val extrudeDx = (-sinRoll * 14f - sinScreenPitch * cosHeading * 9f) * depthScale
      val extrudeDy = (-sinScreenPitch * 16f + effectiveClimb * 8f - sinRoll * sinHeading * 8f) * depthScale
      for (step in 0 until 8) {
        val frac = (8 - step) * 0.125f
        val rimPaint = shipExtrudeRimPaints[step]
        val stepAlpha =
          (alphaNorm * (162f + 86f * tiltMag) * (0.72f + 0.04f * step)).roundToInt().coerceIn(0, 245)
        rimPaint.alpha = stepAlpha
        shipExtrudeMatrix.set(shipMatrix)
        shipExtrudeMatrix.postTranslate(extrudeDx * frac, extrudeDy * frac)
        canvas.drawBitmap(baseHullBmp, shipExtrudeMatrix, rimPaint)
      }
    }

    if (isCloaked) {
      shipAlphaPaint.alpha = 78
      canvas.drawBitmap(bmp, shipMatrix, shipAlphaPaint)
      ringPaint.strokeWidth = 2.2f
      ringPaint.color = Color.argb(165, 179, 136, 255)
      canvas.drawCircle(cx, cy, drawSize * 0.5f, ringPaint)
    } else if (hasAuthoredArmorLayer) {
      // Canonical 8-Ship Authored Render inside shared shipMatrix local transform (0..baseHullBmp.width):
      // 1) Procedural swirling Rift Core inside each hull's open circular core socket (framed cleanly
      //    by the metallic containment ring bezel so there is zero spillover and zero gap along the rim)
      // 2) Single-pass normal-mapped canonical 8-ship hull with smooth, non-strobing relighting
      val clampedAlphaScale = (alphaInt / 255f).coerceIn(0f, 1f)
      val authoredBundle =
        RiftSpriteBaker.getShipRelightBundle(
          shipId = shipId,
          isAllied = true,
          trimStyleOverride = skinStyleOverride,
        )
      val coreSocket = RiftSpriteBaker.getAuthoredShipCoreSocket(shipId)
      val baseW = baseHullBmp.width.toFloat()
      val baseH = baseHullBmp.height.toFloat()
      val coreBurnEnergy = computePulsarBurnEnergyFactor(isAfterburner = isAfterburner, speedRatio = speedRatio)

      canvas.save()
      canvas.concat(shipMatrix)

      RiftSpriteBaker.drawAuthoredShipSwirlingCoreVortex(
        canvas = canvas,
        cx = coreSocket.centerXFrac * baseW,
        cy = coreSocket.centerYFrac * baseH,
        coreRadius = baseW * coreSocket.radiusFrac * 1.08f,
        timeSec = fxTimeSec,
        skinStyle = skinStyleOverride,
        alphaScale = clampedAlphaScale,
        burnEnergy = coreBurnEnergy,
        shipId = shipId,
      )

      RiftSpriteBaker.drawNormalMappedBitmapLocal(
        canvas = canvas,
        bundle = authoredBundle,
        paintAlpha = alphaInt.coerceIn(0, 255),
        rimDepth = 1.0f,
        light1Intensity = 0.24f,
        light2Intensity = 0.14f,
      )

      canvas.restore()
    } else {
      // Calm normal-mapped / procedural hull render for all other ships (4..10) & Low Graphics (zero full-hull bright wash)
      val matchedBundle =
        if (!lowGraphics && shipId in 1..10) {
          val alliedBundle =
            RiftSpriteBaker.getShipRelightBundle(
              shipId = shipId,
              isAllied = true,
              trimStyleOverride = skinStyleOverride,
            )
          if (alliedBundle.albedoBitmap === baseHullBmp) {
            alliedBundle
          } else {
            val hostileBundle =
              RiftSpriteBaker.getShipRelightBundle(
                shipId = shipId,
                isAllied = false,
                trimStyleOverride = skinStyleOverride,
              )
            if (hostileBundle.albedoBitmap === baseHullBmp) hostileBundle else null
          }
        } else {
          null
        }
      if (matchedBundle != null) {
        canvas.save()
        canvas.concat(shipMatrix)
        RiftSpriteBaker.drawNormalMappedBitmapLocal(
          canvas = canvas,
          bundle = matchedBundle,
          paintAlpha = alphaInt.coerceIn(0, 255),
          rimDepth = 1.0f,
          light1Intensity = 0.24f,
          light2Intensity = 0.14f,
        )
        canvas.restore()
      } else {
        shipAlphaPaint.alpha = alphaInt.coerceIn(0, 255)
        canvas.drawBitmap(baseHullBmp, shipMatrix, shipAlphaPaint)
      }

      if (applySpherical3dVolume) {
        val tiltSheen =
          ((1f - abs(cosRoll * cosScreenPitch)) * 0.72f + abs(sinRoll * 0.45f - sinScreenPitch * 0.55f) * 0.36f)
            .coerceIn(0f, 1f)
        val sheenAlpha = ((alphaInt / 255f) * (8f + 20f * tiltSheen)).roundToInt().coerceIn(0, 30)
        if (sheenAlpha > 2) {
          shipSpecSheenPaint.alpha = sheenAlpha
          shipExtrudeMatrix.set(shipMatrix)
          shipExtrudeMatrix.postTranslate(sinRoll * 1.25f * depthScale, sinScreenPitch * 1.40f * depthScale)
          canvas.drawBitmap(baseHullBmp, shipExtrudeMatrix, shipSpecSheenPaint)
        }
      }
    }

    if (shipId in 1..10 && !isCloaked && alphaInt > 20 && !hasAuthoredArmorLayer && !hasAuthoredSpriteFallback) {
      val fxRadius = effectiveDrawSize * 0.5f * altitudeScale
      canvas.save()
      canvas.translate(cx, cy)
      if (useScreenPitchCamera) {
        canvas.concat(shipPitch3dMatrix)
      } else if (hasScreenPitch) {
        val lowGfxPitchScaleY = (if (cosScreenPitch >= 0f) 1f else -1f) * abs(cosScreenPitch).coerceAtLeast(0.45f)
        canvas.scale(1f, lowGfxPitchScaleY)
      }
      canvas.rotate(headingDeg)
      if (use3dCamera) {
        canvas.concat(ship3dMatrix)
      } else if (has3dTilt) {
        canvas.skew(pitchSkewX, rollSkewY)
        canvas.scale(pitchFactor, lateralFactor)
      }
      drawShipLiveHullFx(
        canvas = canvas,
        shipId = shipId,
        radius = fxRadius,
        speedRatio = speedRatio,
        isAfterburner = isAfterburner,
        isPhaseShieldActive = isPhaseShieldActive,
        skinStyle = skinStyleOverride.coerceIn(0, 5),
        tSec = fxTimeSec,
        lowGraphics = lowGraphics,
        alphaScale = (alphaInt / 255f).coerceIn(0f, 1f),
        skipProceduralCoreGlow = hasAuthoredArmorLayer,
        applyPlayfieldPulsarScale = false,
      )
      canvas.restore()
    }
  }

  /**
   * Computes a smooth `[0f..1f]` Burn / Afterburner & speed energy factor driving Pulsar's centered
   * swirling Rift Core intensity and gentle accent-trim breathing pulse.
   */
  fun computePulsarBurnEnergyFactor(
    isAfterburner: Boolean,
    speedRatio: Float,
  ): Float {
    val clampedSpeed = speedRatio.coerceIn(0f, 1.4f)
    val cruiseEnergy = (clampedSpeed * 0.32f).coerceIn(0f, 0.42f)
    return if (isAfterburner) {
      (0.62f + clampedSpeed * 0.34f).coerceIn(0.62f, 1.0f)
    } else {
      cruiseEnergy
    }
  }

  /**
   * Renders the Layer-2 rift flux harness (`ship_<slug>_layer2_flux_3d`) or legacy Layer-3 glow
   * bitmap for authored hulls in bitmap-local space (`0..256`) with zero per-frame allocations.
   * Uses calm seizure-safe breathing at cruise and smoothly boosts Layer-2 flux brightness during
   * Burn / Afterburner without rapid flashing or strobing.
   */
  fun drawAuthoredShipFluxLayer(
    canvas: Canvas,
    shipId: Int,
    skinStyle: Int,
    isAfterburner: Boolean,
    speedRatio: Float,
    timeSec: Float,
    alphaScale: Float = 1f,
  ) {
    val clampedAlpha = alphaScale.coerceIn(0f, 1f)
    if (clampedAlpha <= 0.02f) return
    val fluxBmp = RiftSpriteBaker.getAuthoredShipLayer2FluxBitmap(shipId, skinStyle) ?: return
    if (fluxBmp.isRecycled) return

    // Gentle, seizure-safe idle breathing on Layer 2 flux conduits (~4.3s cycle, zero flashing)
    val calmIdleBreath =
      if (RiftSpriteBaker.hasTwoLayerShipAssets(shipId)) {
        0.92f + 0.08f * sin(timeSec * 1.45f)
      } else {
        1.0f
      }
    pulsarLayer3StaticPaint.alpha = (255f * calmIdleBreath * clampedAlpha).roundToInt().coerceIn(0, 255)
    canvas.drawBitmap(fluxBmp, 0f, 0f, pulsarLayer3StaticPaint)

    // Smooth Burn / Afterburner brightness surge strictly on Layer 2 flux harness (seizure-safe)
    if (isAfterburner) {
      val burnEnergy = computePulsarBurnEnergyFactor(isAfterburner = true, speedRatio = speedRatio)
      val smoothBreath = 0.90f + 0.10f * sin(timeSec * 1.60f)
      val boostAlpha = ((146f + 62f * burnEnergy) * smoothBreath * clampedAlpha).roundToInt().coerceIn(0, 212)
      if (boostAlpha > 1) {
        pulsarLayer3BurnBoostPaint.alpha = boostAlpha
        canvas.drawBitmap(fluxBmp, 0f, 0f, pulsarLayer3BurnBoostPaint)
      }
      val peakLiftAlpha = ((44f * burnEnergy) * smoothBreath * clampedAlpha).roundToInt().coerceIn(0, 58)
      if (peakLiftAlpha > 1) {
        pulsarLayer3BurnBoostPaint.alpha = peakLiftAlpha
        canvas.drawBitmap(fluxBmp, 0f, 0f, pulsarLayer3BurnBoostPaint)
      }
    }
  }

  /**
   * Computes a smooth display scale multiplier for any playfield rift based on its live radius
   * and active effect pulse timer (expands smoothly while exerting effect, settles cleanly when idle).
   */
  fun computeDynamicRiftVisualScale(
    currentRadius: Float,
    baseRadius: Float,
    effectActivityTimerSec: Float,
  ): Float {
    val safeBase = baseRadius.coerceAtLeast(1f)
    val radiusRatio = (currentRadius / safeBase).coerceIn(0.85f, 2.5f)
    val smoothPulse = (effectActivityTimerSec.coerceIn(0f, 1.5f) / 1.5f) * 0.06f
    return (radiusRatio + smoothPulse).coerceIn(0.85f, 2.55f)
  }

  /**
   * Draws any playfield rift entity with smooth dynamic radius scaling while exerting its effect
   * and clean settle-back when idle, with zero per-frame allocations.
   */
  fun drawScaledPlayfieldRift(
    canvas: Canvas,
    anom: SpatialAnomalyEntity,
    anomalyScale: Float = RiftCalibrationState.anomalyScale,
    fadeAlpha: Float = (anom.life / 2.0f).coerceIn(0f, 1f),
  ) {
    val visualScale =
      computeDynamicRiftVisualScale(
        currentRadius = anom.physicalRadius,
        baseRadius = anom.basePhysicalRadius,
        effectActivityTimerSec = anom.effectActivityTimerSec,
      )
    val effRadius = (anom.basePhysicalRadius * visualScale * anomalyScale).coerceAtLeast(16f)
    val effectGlowBoost = 1.0f + (anom.effectActivityTimerSec.coerceIn(0f, 1.5f) / 1.5f) * 0.28f
    RiftSpriteBaker.draw3dPlayfieldRiftVariant(
      canvas = canvas,
      type = anom.type,
      riftKind = anom.riftKind,
      cx = anom.x,
      cy = anom.y,
      radius = effRadius,
      spinAngle = anom.spinAngle,
      absorbedCount = anom.absorbedWeaponCount,
      fadeAlpha = fadeAlpha,
      effectGlowBoost = effectGlowBoost,
    )
  }

  /** Backwards-compatible wrapper delegating to [drawAuthoredShipFluxLayer]. */
  fun drawAuthoredShipLayer3(
    canvas: Canvas,
    shipId: Int,
    skinStyle: Int,
    isAfterburner: Boolean,
    speedRatio: Float,
    timeSec: Float,
    alphaScale: Float = 1f,
  ) {
    drawAuthoredShipFluxLayer(
      canvas = canvas,
      shipId = shipId,
      skinStyle = skinStyle,
      isAfterburner = isAfterburner,
      speedRatio = speedRatio,
      timeSec = timeSec,
      alphaScale = alphaScale,
    )
  }

  /** Compatibility wrapper delegating to [drawAuthoredShipFluxLayer] for Pulsar (`shipId == 1`). */
  fun drawAuthoredPulsarLayer3(
    canvas: Canvas,
    skinStyle: Int,
    isAfterburner: Boolean,
    speedRatio: Float,
    timeSec: Float,
    alphaScale: Float = 1f,
  ) {
    drawAuthoredShipFluxLayer(
      canvas = canvas,
      shipId = 1,
      skinStyle = skinStyle,
      isAfterburner = isAfterburner,
      speedRatio = speedRatio,
      timeSec = timeSec,
      alphaScale = alphaScale,
    )
  }

  /**
   * Renders the static Layer-3 core/conduit glow and Burn-only Layer-3 brightness surge directly
   * in bitmap-local space (`0..baseHullBmp.width`) for live playfield parity with [drawShipWithShadow].
   */
  fun drawAuthoredShipLiveOverlay(
    canvas: Canvas,
    shipId: Int = 1,
    baseHullBmp: Bitmap,
    speedRatio: Float,
    isAfterburner: Boolean,
    skinStyle: Int,
    timeSec: Float,
    alphaScale: Float = 1f,
  ) {
    val clampedAlpha = alphaScale.coerceIn(0f, 1f)
    if (baseHullBmp.isRecycled || baseHullBmp.width < 8 || clampedAlpha <= 0.02f) return
    drawAuthoredShipLayer3(
      canvas = canvas,
      shipId = shipId,
      skinStyle = skinStyle,
      isAfterburner = isAfterburner,
      speedRatio = speedRatio,
      timeSec = timeSec,
      alphaScale = clampedAlpha,
    )
  }

  /** Compatibility wrapper delegating to [drawAuthoredShipLiveOverlay] for Pulsar (`shipId == 1`). */
  fun drawAuthoredPulsarLiveOverlay(
    canvas: Canvas,
    baseHullBmp: Bitmap,
    speedRatio: Float,
    isAfterburner: Boolean,
    skinStyle: Int,
    timeSec: Float,
    alphaScale: Float = 1f,
  ) {
    drawAuthoredShipLiveOverlay(
      canvas = canvas,
      shipId = 1,
      baseHullBmp = baseHullBmp,
      speedRatio = speedRatio,
      isAfterburner = isAfterburner,
      skinStyle = skinStyle,
      timeSec = timeSec,
      alphaScale = alphaScale,
    )
  }

  /**
   * Compatibility wrapper invoking [drawShipLiveHullFx] for Pulsar (`shipId == 1`).
   */
  fun drawPulsarLiveHullFx(
    canvas: Canvas,
    radius: Float,
    speedRatio: Float,
    isAfterburner: Boolean,
    isPhaseShieldActive: Boolean,
    tSec: Float,
    lowGraphics: Boolean,
    alphaScale: Float = 1f,
  ) {
    drawShipLiveHullFx(
      canvas = canvas,
      shipId = 1,
      radius = radius,
      speedRatio = speedRatio,
      isAfterburner = isAfterburner,
      isPhaseShieldActive = isPhaseShieldActive,
      skinStyle = 0,
      tSec = tSec,
      lowGraphics = lowGraphics,
      alphaScale = alphaScale,
      applyPlayfieldPulsarScale = false,
    )
  }

  private fun drawThrusterPlume(
    canvas: Canvas,
    rootX: Float,
    rootY: Float,
    plumeLen: Float,
    baseHalfW: Float,
    speedFrac: Float,
    isAfterburner: Boolean,
    lowGraphics: Boolean,
    clampedAlpha: Float,
    outerR: Int,
    outerG: Int,
    outerB: Int,
    midR: Int,
    midG: Int,
    midB: Int,
  ) {
    val tipX = rootX - plumeLen
    val ctrlX = rootX - plumeLen * 0.42f

    // Pass 1: Outer plasma envelope
    pulsarPlumePath.reset()
    pulsarPlumePath.moveTo(rootX, rootY - baseHalfW)
    pulsarPlumePath.quadTo(ctrlX, rootY - baseHalfW * 0.72f, tipX, rootY)
    pulsarPlumePath.quadTo(ctrlX, rootY + baseHalfW * 0.72f, rootX, rootY + baseHalfW)
    pulsarPlumePath.close()

    val outerAlpha =
      ((if (isAfterburner) 150f else 110f) * (0.72f + 0.28f * speedFrac) * clampedAlpha)
        .roundToInt()
        .coerceIn(0, 255)
    pulsarFillPaint.color = Color.argb(outerAlpha, outerR, outerG, outerB)
    canvas.drawPath(pulsarPlumePath, pulsarFillPaint)

    if (!lowGraphics) {
      // Pass 2: Mid plasma cone
      val midLen = plumeLen * 0.76f
      val midHalfW = baseHalfW * 0.66f
      val midTipX = rootX - midLen
      val midCtrlX = rootX - midLen * 0.44f
      pulsarPlumePath.reset()
      pulsarPlumePath.moveTo(rootX, rootY - midHalfW)
      pulsarPlumePath.quadTo(midCtrlX, rootY - midHalfW * 0.65f, midTipX, rootY)
      pulsarPlumePath.quadTo(midCtrlX, rootY + midHalfW * 0.65f, rootX, rootY + midHalfW)
      pulsarPlumePath.close()
      val midAlpha =
        ((158f + 56f * speedFrac + if (isAfterburner) 32f else 0f) * clampedAlpha)
          .roundToInt()
          .coerceIn(0, 255)
      pulsarFillPaint.color = Color.argb(midAlpha, midR, midG, midB)
      canvas.drawPath(pulsarPlumePath, pulsarFillPaint)
    }

    // Pass 3 (or Pass 2 on lowGraphics): Inner white-hot core
    val coreLen = plumeLen * (if (isAfterburner) 0.56f else 0.46f)
    val coreHalfW = baseHalfW * 0.38f
    val coreTipX = rootX - coreLen
    val coreCtrlX = rootX - coreLen * 0.46f
    pulsarPlumePath.reset()
    pulsarPlumePath.moveTo(rootX, rootY - coreHalfW)
    pulsarPlumePath.quadTo(coreCtrlX, rootY - coreHalfW * 0.55f, coreTipX, rootY)
    pulsarPlumePath.quadTo(coreCtrlX, rootY + coreHalfW * 0.55f, rootX, rootY + coreHalfW)
    pulsarPlumePath.close()
    val coreAlpha =
      ((166f + 58f * speedFrac + if (isAfterburner) 32f else 0f) * clampedAlpha)
        .roundToInt()
        .coerceIn(0, 255)
    pulsarFillPaint.color = Color.argb(coreAlpha, 236, 255, 252)
    canvas.drawPath(pulsarPlumePath, pulsarFillPaint)

    if (!lowGraphics) {
      val flareR = baseHalfW * 0.85f
      pulsarRect.set(rootX - flareR * 0.7f, rootY - flareR, rootX + flareR * 0.5f, rootY + flareR)
      pulsarFillPaint.color = Color.argb((coreAlpha * 0.54f).roundToInt().coerceIn(0, 255), 255, 255, 255)
      canvas.drawOval(pulsarRect, pulsarFillPaint)
    }
  }

  /**
   * Renders zero-allocation live procedural hull FX for ALL 8 cosmic hulls (`shipId` 1, 4, 5, 6,
   * 7, 8, 9, 10) across ALL skins (`0..5`) in ship-local coordinates (`+X` nose at 0 deg, `-X`
   * stern, `(0f, 0f)` central Rift Core):
   * 1. Calm, steady rear thruster plasma plumes anchored 1:1 to each hull's actual engine nozzles,
   *    sleek at cruise and expanding smoothly during [isAfterburner]
   * 2. Subtle, seizure-safe translucent core breathing glow framing each sprite's painted central
   *    Rift Core with zero lines, crossbars, or opaque circles drawn over the core, nose, or wings
   */
  /**
   * Returns `true` when [shipId] is currently rendered using an authored 2-layer/3-layer bitmap
   * sprite rather than the procedural hull renderer (all 8 cosmic hulls in High Graphics mode
   * whenever their authored assets are present).
   */
  fun isAuthoredShipSpriteActive(shipId: Int, lowGraphics: Boolean): Boolean =
    !lowGraphics && shipId in AUTHORED_SHIP_IDS && RiftSpriteBaker.hasAuthoredShipAssets(shipId)

  /**
   * Resolves the effective playfield draw size for [shipId] so every ship renders on the playfield
   * at Pulsar's (`shipId == 1`) exact visual scale while combat hitboxes remain identical.
   */
  fun resolvePlayfieldShipDrawSize(shipId: Int, callerDrawSize: Float): Float =
    callerDrawSize * RiftSpriteBaker.playfieldVisualScaleCompensationForShip(shipId)

  /**
   * Resolves the effective visible hull footprint draw size for [shipId], combining Pulsar's
   * playfield scale compensation with per-ship opaque hull span normalization relative to Pulsar.
   */
  fun resolveEffectivePlayfieldVisualFootprintSize(shipId: Int, callerDrawSize: Float): Float =
    callerDrawSize *
      RiftSpriteBaker.playfieldVisualScaleCompensationForShip(shipId) *
      RiftSpriteBaker.hullFootprintNormalizationForShip(shipId)

  fun drawShipLiveHullFx(
    canvas: Canvas,
    shipId: Int,
    radius: Float,
    speedRatio: Float,
    isAfterburner: Boolean,
    isPhaseShieldActive: Boolean,
    skinStyle: Int = 0,
    tSec: Float,
    lowGraphics: Boolean,
    alphaScale: Float = 1f,
    skipProceduralCoreGlow: Boolean = false,
    applyPlayfieldPulsarScale: Boolean = true,
  ) {
    val clampedAlpha = alphaScale.coerceIn(0f, 1f)
    val footprintScale =
      if (!lowGraphics && shipId in AUTHORED_SHIP_IDS) {
        RiftSpriteBaker.hullFootprintNormalizationForShip(shipId)
      } else {
        1.0f
      }
    val effectiveRadius =
      if (applyPlayfieldPulsarScale) {
        radius * RiftSpriteBaker.playfieldVisualScaleCompensationForShip(shipId) * footprintScale
      } else {
        radius
      }
    if (shipId !in 1..10 || effectiveRadius <= 1f || clampedAlpha <= 0.02f) return

    val speedNorm = speedRatio.coerceIn(0f, 1.35f)
    val speedFrac = speedNorm / 1.35f
    val cruiseThrottle = 0.20f + 0.80f * speedFrac
    val boostLenMult = if (isAfterburner) 1.85f else 1.0f
    val boostWidthMult = if (isAfterburner) 1.26f else 1.0f

    // Resolve hull-native & skin-harmonized thruster/core glow colors matching 1:1 ship artwork (zero allocations)
    val nativeOuterCol =
      when (shipId) {
        1 -> if (isAfterburner) COL_SKY else COL_ORANGE_DEEP // Pulsar: teal/gold + cyan lightning, 4 rear nozzles
        4 -> COL_VIOLET // Quasar: dark violet/magenta stealth + purple/cyan lightning, tri-thruster
        5 -> COL_ORANGE_DEEP // Orion: heavy copper-orange/steel-blue + golden lightning, tri-thruster
        6 -> COL_SKY // Umbra: cyan/gold/magenta forward-swept + cyan lightning, tri-thruster
        7 -> COL_SKY // Solaris: teal/crimson/gold twin-prow + gold/cyan lightning, tri-thruster
        8 -> COL_SKY // Manta: royal blue/gold/crimson interceptor + blue lightning, tri-thruster
        9 -> COL_EMERALD // Eclipse: emerald-teal/bronze crescent-wing + cyan lightning, tri-thruster
        else -> COL_VIOLET // Rift Frame (10): purple/cyan crescent-claw + violet lightning, tri-thruster
      }
    val nativeMidCol =
      when (shipId) {
        1 -> COL_GOLD
        4 -> COL_MAGENTA
        5 -> COL_GOLD
        6 -> COL_CYAN
        7 -> COL_GOLD
        8 -> COL_CYAN
        9 -> COL_CYAN
        else -> COL_MAGENTA
      }
    val effectiveOuterCol =
      if (skinStyle in 1..5) wingDeepColors[skinStyle - 1] else nativeOuterCol
    val effectiveMidCol =
      if (skinStyle in 1..5) wingPrimaryColors[skinStyle - 1] else nativeMidCol

    val outR = (effectiveOuterCol ushr 16) and 0xFF
    val outG = (effectiveOuterCol ushr 8) and 0xFF
    val outB = effectiveOuterCol and 0xFF
    val midR = (effectiveMidCol ushr 16) and 0xFF
    val midG = (effectiveMidCol ushr 8) and 0xFF
    val midB = effectiveMidCol and 0xFF

    // 1. Procedural Rear Exhaust Plumes (-X): strictly suppressed on authored ship sprites
    //    (currently Pulsar in High Graphics) so authored sprites render without overlapping
    //    procedural thruster cones, while procedural hulls (4..10 & Low Graphics) keep live plumes.
    val suppressProceduralThrusters = isAuthoredShipSpriteActive(shipId, lowGraphics)
    val mainPlumeBase = effectiveRadius * (0.16f + 0.24f * cruiseThrottle) * boostLenMult
    val auxPlumeBase = effectiveRadius * (0.12f + 0.19f * cruiseThrottle) * boostLenMult
    val widthScale = effectiveRadius * (1f + 0.16f * speedFrac) * boostWidthMult
    if (suppressProceduralThrusters) {
      // Authored ship sprite active: skip procedural rear thruster plumes cleanly
    } else if (shipId == 1) {
      // Pulsar Low-Graphics procedural fallback: 2 rear nozzles
      val nozzleCount = if (lowGraphics) 2 else 4
      for (i in 0 until nozzleCount) {
        val isInner = i < 2
        val side = if (i % 2 == 0) -1f else 1f
        val breath = 0.96f + 0.04f * sin(tSec * 2.4f + side * 1.3f + i * 0.55f)
        drawThrusterPlume(
          canvas = canvas,
          rootX = if (isInner) -effectiveRadius * 0.68f else -effectiveRadius * 0.45f,
          rootY = side * effectiveRadius * (if (isInner) 0.170f else 0.536f),
          plumeLen = (if (isInner) mainPlumeBase else auxPlumeBase * 0.92f) * breath,
          baseHalfW = widthScale * (if (isInner) 0.066f else 0.064f),
          speedFrac = speedFrac,
          isAfterburner = isAfterburner,
          lowGraphics = lowGraphics,
          clampedAlpha = clampedAlpha,
          outerR = outR,
          outerG = outG,
          outerB = outB,
          midR = midR,
          midG = midG,
          midB = midB,
        )
      }
    } else {
      // Tri-thruster hulls (1 central tail nozzle + 2 symmetric flanking stern nozzles):
      // 4 = Quasar, 5 = Orion, 6 = Umbra, 7 = Solaris, 8 = Manta, 9 = Eclipse, 10 = Rift Frame
      val centerRootX: Float
      val centerHalfW: Float
      val flankRootX: Float
      val flankRootY: Float
      val flankHalfW: Float
      when (shipId) {
        4 -> { // Quasar (ship_quasar_3d, hull-centered stern nozzles flush with zero gap)
          centerRootX = -effectiveRadius * 0.72f
          centerHalfW = 0.058f
          flankRootX = -effectiveRadius * 0.74f
          flankRootY = 0.176f
          flankHalfW = 0.062f
        }
        5 -> { // Orion (ship_orion_3d)
          centerRootX = -effectiveRadius * 0.82f
          centerHalfW = 0.076f
          flankRootX = -effectiveRadius * 0.75f
          flankRootY = 0.244f
          flankHalfW = 0.068f
        }
        6 -> { // Umbra (ship_umbra_3d)
          centerRootX = -effectiveRadius * 0.72f
          centerHalfW = 0.066f
          flankRootX = -effectiveRadius * 0.67f
          flankRootY = 0.190f
          flankHalfW = 0.060f
        }
        7 -> { // Solaris (symmetric three-lobed tripod hull)
          centerRootX = -effectiveRadius * 0.82f
          centerHalfW = 0.070f
          flankRootX = -effectiveRadius * 0.74f
          flankRootY = 0.184f
          flankHalfW = 0.058f
        }
        8 -> { // Manta (ship_manta_3d)
          centerRootX = -effectiveRadius * 0.71f
          centerHalfW = 0.056f
          flankRootX = -effectiveRadius * 0.74f
          flankRootY = 0.184f
          flankHalfW = 0.066f
        }
        9 -> { // Eclipse (ship_eclipse_3d)
          centerRootX = -effectiveRadius * 0.62f
          centerHalfW = 0.056f
          flankRootX = -effectiveRadius * 0.62f
          flankRootY = 0.180f
          flankHalfW = 0.060f
        }
        else -> { // Rift Frame (10, asymmetric modular patchwork hull)
          centerRootX = -effectiveRadius * 0.74f
          centerHalfW = 0.064f
          flankRootX = -effectiveRadius * 0.72f
          flankRootY = 0.200f
          flankHalfW = 0.064f
        }
      }
      for (nozzleIdx in 0..2) {
        val isCenter = nozzleIdx == 0
        val sideSign = if (nozzleIdx == 1) -1f else if (nozzleIdx == 2) 1f else 0f
        val breath =
          if (isCenter) 0.96f + 0.04f * sin(tSec * 2.4f)
          else 0.96f + 0.04f * sin(tSec * 2.5f + sideSign * 1.35f)
        drawThrusterPlume(
          canvas = canvas,
          rootX = if (isCenter) centerRootX else flankRootX,
          rootY = sideSign * effectiveRadius * flankRootY,
          plumeLen = (if (isCenter) mainPlumeBase else auxPlumeBase) * breath,
          baseHalfW = widthScale * (if (isCenter) centerHalfW else flankHalfW),
          speedFrac = speedFrac,
          isAfterburner = isAfterburner,
          lowGraphics = lowGraphics,
          clampedAlpha = clampedAlpha,
          outerR = outR,
          outerG = outG,
          outerB = outB,
          midR = midR,
          midG = midG,
          midB = midB,
        )
      }
    }

    // 2. Swirling Rift Core & Subtle Translucent Core Breathing Glow:
    //    For authored ships (4..10 in High Graphics), seat the swirling Rift Core and collar ring
    //    directly inside the ship's real open circular core socket (zero spillover beyond the bezel
    //    or hitbox). For Low Graphics / procedural hulls, keep the calm centered core glow.
    if (skipProceduralCoreGlow) return
    val coreBoost =
      when {
        isPhaseShieldActive && isAfterburner -> 1.28f
        isPhaseShieldActive -> 1.22f
        isAfterburner -> 1.12f
        else -> 1.0f
      }
    val coreBreath = 0.78f + 0.22f * (0.5f + 0.5f * sin(tSec * 1.8f + shipId * 0.55f))
    val authoredSocketActive = !lowGraphics && isAuthoredShipSpriteActive(shipId, lowGraphics)
    val coreLocalX: Float
    val coreLocalY: Float
    val coreR: Float
    if (authoredSocketActive) {
      val socket = RiftSpriteBaker.getAuthoredShipCoreSocket(shipId)
      coreLocalX = (socket.centerXFrac - 0.5f) * 2f * effectiveRadius
      coreLocalY = (socket.centerYFrac - 0.5f) * 2f * effectiveRadius
      val socketRadius = (socket.radiusFrac * 2f * effectiveRadius).coerceAtLeast(2f)
      coreR = socketRadius * (0.94f + 0.025f * sin(tSec * 1.6f + shipId * 0.4f))
      val coreBurnEnergy =
        computePulsarBurnEnergyFactor(isAfterburner = isAfterburner, speedRatio = speedRatio)
      RiftSpriteBaker.drawAuthoredShipSwirlingCoreVortex(
        canvas = canvas,
        cx = coreLocalX,
        cy = coreLocalY,
        coreRadius = socketRadius * 0.90f,
        timeSec = tSec,
        skinStyle = skinStyle,
        alphaScale = clampedAlpha,
        burnEnergy = coreBurnEnergy,
        shipId = shipId,
      )
    } else {
      coreLocalX = 0f
      coreLocalY = 0f
      coreR = effectiveRadius * (0.185f + 0.006f * sin(tSec * 1.6f + shipId * 0.4f))
    }

    val rimR = if (isPhaseShieldActive) 192 else midR
    val rimG = if (isPhaseShieldActive) 132 else midG
    val rimB = if (isPhaseShieldActive) 252 else midB

    if (!lowGraphics && !authoredSocketActive) {
      // Soft translucent ambient corona hugging the central core rim (never opaque)
      val outerGlowAlpha = (32f * coreBoost * coreBreath * clampedAlpha).roundToInt().coerceIn(0, 80)
      pulsarFillPaint.color = Color.argb(outerGlowAlpha, outR, outG, outB)
      canvas.drawCircle(coreLocalX, coreLocalY, coreR * 1.26f, pulsarFillPaint)
    }

    // Delicate translucent core-collar shimmer ring framing the painted Rift Core aperture
    val rimGlowAlpha = (62f * coreBoost * coreBreath * clampedAlpha).roundToInt().coerceIn(0, 128)
    pulsarStrokePaint.strokeWidth = (effectiveRadius * 0.022f).coerceAtLeast(1.0f)
    pulsarStrokePaint.color = Color.argb(rimGlowAlpha, rimR, rimG, rimB)
    canvas.drawCircle(coreLocalX, coreLocalY, coreR, pulsarStrokePaint)
  }

  /**
   * Extra flowing nanocore wings are disabled across all skins (including Obsidian Ice Cyan,
   * `skinStyle == 1`) so every ship keeps its clean authored silhouette and multi-tone armor colors.
   */
  fun isPaidShardWingsEnabledForSkin(@Suppress("UNUSED_PARAMETER") skinStyle: Int): Boolean = false

  /**
   * Retained as a zero-allocation no-op for caller binary/source compatibility now that extra
   * flowing wings are removed from Obsidian Ice Cyan (`skinStyle == 1`) across all 8 ships.
   */
  fun drawFlowingNanocoreWings(
    @Suppress("UNUSED_PARAMETER") canvas: Canvas,
    @Suppress("UNUSED_PARAMETER") cx: Float,
    @Suppress("UNUSED_PARAMETER") cy: Float,
    @Suppress("UNUSED_PARAMETER") shipRadius: Float,
    @Suppress("UNUSED_PARAMETER") headingRad: Float,
    @Suppress("UNUSED_PARAMETER") vx: Float,
    @Suppress("UNUSED_PARAMETER") vy: Float,
    @Suppress("UNUSED_PARAMETER") skinStyle: Int,
    @Suppress("UNUSED_PARAMETER") tSec: Float,
    @Suppress("UNUSED_PARAMETER") alphaScale: Float = 1f,
  ) {
    // Extra flowing wings intentionally removed for all skins including skinStyle == 1.
  }

  /**
   * Renders a smooth, seizure-safe, zero-allocation space-time warp-in ripple with a radial
   * dark-indigo portal pocket bloom (`p in 0f..0.65f`), expanding primary wave ring (`0.45x..2.45x`),
   * offset secondary chromatic refraction ring (`0.88x`), and 3 slowly rotating lensing arcs.
   */
  fun drawSpacetimeWarpRipple(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    baseRadius: Float,
    progress: Float,
    primaryColor: Int,
    secondaryColor: Int,
    alphaScale: Float = 1f,
  ) {
    if (baseRadius <= 1f || alphaScale <= 0.01f) return
    val p = progress.coerceIn(0f, 1f)
    val inv = 1f - p
    val alphaEnv = (inv * alphaScale).coerceIn(0f, 1f)
    if (alphaEnv <= 0.01f) return
    val easeOut = 1f - inv * inv

    // 1. Portal Pocket Bloom (smooth dark-indigo/violet opening & closing over p in 0f..0.65f, zero white flash)
    if (p <= 0.65f) {
      val openT = (p / 0.14f).coerceIn(0f, 1f)
      val openSmooth = openT * openT * (3f - 2f * openT)
      val closeT = (1f - (p / 0.65f)).coerceIn(0f, 1f)
      val pocketEnv = (openSmooth * closeT * closeT * alphaScale).coerceIn(0f, 1f)
      if (pocketEnv > 0.01f) {
        val pocketR = baseRadius * (0.34f + 0.62f * (1f - closeT * 0.42f))
        warpRippleFillPaint.color = Color.argb((122f * pocketEnv).roundToInt().coerceIn(0, 140), 14, 10, 38)
        canvas.drawCircle(cx, cy, pocketR, warpRippleFillPaint)

        warpRippleFillPaint.color = Color.argb((46f * pocketEnv).roundToInt().coerceIn(0, 68), 67, 24, 138)
        canvas.drawCircle(cx, cy, pocketR * 0.72f, warpRippleFillPaint)

        warpRippleStrokePaint.strokeWidth = (baseRadius * 0.055f * closeT + 1.1f).coerceIn(1.1f, 3.8f)
        warpRippleStrokePaint.color =
          Color.argb(
            (108f * pocketEnv).roundToInt().coerceIn(0, 132),
            Color.red(primaryColor),
            Color.green(primaryColor),
            Color.blue(primaryColor),
          )
        canvas.drawCircle(cx, cy, pocketR * 0.96f, warpRippleStrokePaint)
      }
    }

    // 2. Expanding Space-Time Shockwave & Chromatic Refraction Rim (0.45x -> 2.45x)
    val waveR = baseRadius * (0.45f + 2.00f * easeOut)
    warpRippleStrokePaint.strokeWidth = (baseRadius * 0.095f * inv + 1.3f).coerceIn(1.3f, 6.0f)
    warpRippleStrokePaint.color =
      Color.argb(
        (172f * alphaEnv).roundToInt().coerceIn(0, 205),
        Color.red(primaryColor),
        Color.green(primaryColor),
        Color.blue(primaryColor),
      )
    canvas.drawCircle(cx, cy, waveR, warpRippleStrokePaint)

    val refractR = waveR * 0.88f
    warpRippleStrokePaint.strokeWidth = (baseRadius * 0.052f * inv + 0.9f).coerceIn(0.9f, 3.4f)
    warpRippleStrokePaint.color =
      Color.argb(
        (148f * alphaEnv).roundToInt().coerceIn(0, 180),
        Color.red(secondaryColor),
        Color.green(secondaryColor),
        Color.blue(secondaryColor),
      )
    canvas.drawCircle(cx, cy, refractR, warpRippleStrokePaint)

    // 3. Three calm curved lensing arcs rotating slowly around the outer wave rim
    val lensR = waveR * 1.06f
    warpRippleRect.set(cx - lensR, cy - lensR, cx + lensR, cy + lensR)
    val baseRotDeg = p * 84f
    warpRippleStrokePaint.strokeWidth = (baseRadius * 0.044f * inv + 0.9f).coerceIn(0.9f, 3.0f)
    val arcAlpha = (128f * alphaEnv).roundToInt().coerceIn(0, 160)
    for (i in 0 until 3) {
      val col = if (i % 2 == 0) secondaryColor else primaryColor
      warpRippleStrokePaint.color = Color.argb(arcAlpha, Color.red(col), Color.green(col), Color.blue(col))
      canvas.drawArc(warpRippleRect, baseRotDeg + i * 120f, 48f, false, warpRippleStrokePaint)
    }
  }
}

private const val STASIS_CONTAINMENT_AGSL =
  """
  uniform float2 uCenter;
  uniform float uRadius;
  uniform float uTime;
  uniform float uTurbulence;
  uniform float uGlow;
  uniform float uOpacity;
  uniform float3 uOuterRGB;
  uniform float3 uMidRGB;
  uniform float3 uCoreRGB;

  float hash21c(float2 p) {
    p = fract(p * float2(141.37, 289.19));
    p += dot(p, p + 37.81);
    return fract(p.x * p.y);
  }

  float noise2dc(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    float2 u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
    float a = hash21c(i);
    float b = hash21c(i + float2(1.0, 0.0));
    float c = hash21c(i + float2(0.0, 1.0));
    float d = hash21c(i + float2(1.0, 1.0));
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
  }

  float fbmc3(float2 p) {
    float v = 0.0;
    float amp = 0.54;
    for (int i = 0; i < 3; i++) {
      v += amp * noise2dc(p);
      p = float2(p.x * 1.62 - p.y * 1.21, p.x * 1.21 + p.y * 1.62) + float2(-1.5, 1.7);
      amp *= 0.5;
    }
    return v;
  }

  half4 main(float2 fragCoord) {
    float safeR = max(uRadius, 1.0);
    float2 rel = (fragCoord - uCenter) / safeR;
    float r = length(rel);
    if (r > 1.22) {
      return half4(0.0);
    }

    float turb = clamp(uTurbulence, 0.15, 2.2);
    float glow = clamp(uGlow, 0.25, 2.4);

    float twist = (1.10 - clamp(r, 0.0, 1.15)) * 0.72 * turb + uTime * 0.16;
    float ct = cos(twist);
    float st = sin(twist);
    float2 rotRel = float2(rel.x * ct - rel.y * st, rel.x * st + rel.y * ct);
    float cA = fbmc3(rotRel * (2.5 + 0.75 * turb) + float2(-uTime * 0.20, uTime * 0.17));
    float cB = fbmc3(rotRel * (3.9 + 0.95 * turb) + float2(uTime * 0.24 + cA * 1.25, -uTime * 0.21 - cA * 1.10));
    float billow = clamp(cA * 0.56 + cB * 0.56, 0.0, 1.0);

    // Soft smoothstep radial cloud feathering (zero hard jagged lip)
    float pertR = r + (cA - 0.5) * 0.09 + (cB - 0.5) * 0.05;
    float outerFade = 1.0 - smoothstep(0.92, 1.18, pertR);
    float rimShelf = smoothstep(0.60, 0.94, pertR) * outerFade;
    float ridge = clamp(1.0 - abs(cA - cB) * 3.0, 0.0, 1.0);
    float paletteShift = 0.5 + 0.5 * sin(uTime * 1.05 + cA * 3.4);
    float lightningVein = pow(ridge, 3.5) * rimShelf * (0.78 + 0.22 * sin(uTime * 1.25 + cB * 3.2));

    float3 interiorMist = mix(float3(0.010, 0.020, 0.046), uOuterRGB * 0.42, billow * 0.56);
    float3 rimStorm = mix(uOuterRGB * 0.78, uMidRGB, clamp(billow * 0.75 + paletteShift * 0.28, 0.0, 1.0));
    float3 col = mix(interiorMist, rimStorm, clamp(rimShelf * 1.15, 0.0, 1.0));
    col += uCoreRGB * (lightningVein * 0.66 * glow);

    float interiorAlpha = (1.0 - smoothstep(0.0, 0.98, pertR)) * (0.10 + 0.07 * billow);
    float rimAlpha = rimShelf * (0.30 + 0.55 * billow) + lightningVein * 0.26;
    float alpha = clamp((interiorAlpha + rimAlpha) * uOpacity, 0.0, 0.92);
    return half4(half3(col * alpha), half(alpha));
  }
  """

```

### FILE: app/src/main/java/com/example/engine/RiftSoundSynthesizer.kt
```
package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import org.json.JSONArray
import org.json.JSONObject

enum class MusicSynthArchetype(
  val id: String,
  val label: String,
  val defaultBpm: Int,
  val summary: String,
) {
  DARK_SYNTHWAVE(
    id = "DARK_SYNTHWAVE",
    label = "Dark Synthwave",
    defaultBpm = 118,
    summary = "Driving minor bassline + pulsing neon arpeggio",
  ),
  CYBER_INDUSTRIAL(
    id = "CYBER_INDUSTRIAL",
    label = "Industrial Bass",
    defaultBpm = 132,
    summary = "Aggressive Phrygian sawtooth + heavy gated percussion",
  ),
  COSMIC_AMBIENT(
    id = "COSMIC_AMBIENT",
    label = "Deep-Space Pad",
    defaultBpm = 84,
    summary = "Floating Lydian synth pads + sub-drone, no drums",
  ),
  RETRO_CHIPTUNE(
    id = "RETRO_CHIPTUNE",
    label = "Arcade Chiptune",
    defaultBpm = 142,
    summary = "Crisp pulse-wave arcade lead + rapid 16th-note arp",
  ),
  SINGULARITY_OVERDRIVE(
    id = "SINGULARITY_OVERDRIVE",
    label = "Singularity Drive",
    defaultBpm = 156,
    summary = "High-tension harmonic minor polyrhythm + punchy kick",
  );

  companion object {
    fun fromId(rawId: String?): MusicSynthArchetype =
      entries.firstOrNull { it.id.equals(rawId?.trim(), ignoreCase = true) } ?: DARK_SYNTHWAVE
  }
}

data class MusicForgeRecipe(
  val archetype: MusicSynthArchetype = MusicSynthArchetype.DARK_SYNTHWAVE,
  val bpm: Int = 118,
  val rootMidiNote: Int = 38, // D2 default
  val scaleIntervals: IntArray = intArrayOf(0, 2, 3, 5, 7, 8, 10), // Natural Minor
  val leadWaveform: Int = 0, // 0=DetunedSaw, 1=PulseSquare, 2=WarmSinePad, 3=FmBell
  val arpPattern: Int = 0, // 0=UpDown, 1=OctaveJump, 2=TripletRoll, 3=SparseAmbient
  val drumsEnabled: Boolean = true,
  val bassDrive: Float = 0.80f,
  val brightness: Float = 0.65f,
  val customPromptSummary: String = "Dark Synthwave • 118 BPM",
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("archetype", archetype.id)
      put("bpm", bpm.coerceIn(60, 180))
      put("rootMidiNote", rootMidiNote.coerceIn(28, 60))
      val scaleArr = JSONArray()
      scaleIntervals.forEach { scaleArr.put(it) }
      put("scaleIntervals", scaleArr)
      put("leadWaveform", leadWaveform.coerceIn(0, 3))
      put("arpPattern", arpPattern.coerceIn(0, 3))
      put("drumsEnabled", drumsEnabled)
      put("bassDrive", ((bassDrive.coerceIn(0.2f, 1.2f) * 100f).roundToInt() / 100.0))
      put("brightness", ((brightness.coerceIn(0.2f, 1.0f) * 100f).roundToInt() / 100.0))
      put("customPromptSummary", customPromptSummary.take(120))
    }

  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is MusicForgeRecipe) return false
    return archetype == other.archetype &&
      bpm == other.bpm &&
      rootMidiNote == other.rootMidiNote &&
      scaleIntervals.contentEquals(other.scaleIntervals) &&
      leadWaveform == other.leadWaveform &&
      arpPattern == other.arpPattern &&
      drumsEnabled == other.drumsEnabled &&
      bassDrive == other.bassDrive &&
      brightness == other.brightness &&
      customPromptSummary == other.customPromptSummary
  }

  override fun hashCode(): Int {
    var result = archetype.hashCode()
    result = 31 * result + bpm
    result = 31 * result + rootMidiNote
    result = 31 * result + scaleIntervals.contentHashCode()
    result = 31 * result + leadWaveform
    result = 31 * result + arpPattern
    result = 31 * result + drumsEnabled.hashCode()
    result = 31 * result + bassDrive.hashCode()
    result = 31 * result + brightness.hashCode()
    result = 31 * result + customPromptSummary.hashCode()
    return result
  }

  companion object {
    fun fromJson(obj: JSONObject?): MusicForgeRecipe {
      if (obj == null) return RiftSoundSynthesizer.buildArchetypeRecipe(MusicSynthArchetype.DARK_SYNTHWAVE, 118)
      val arch = MusicSynthArchetype.fromId(obj.optString("archetype", "DARK_SYNTHWAVE"))
      val bpm = obj.optInt("bpm", arch.defaultBpm).coerceIn(60, 180)
      val scaleArr = obj.optJSONArray("scaleIntervals")
      val intervals =
        if (scaleArr != null && scaleArr.length() > 0) {
          IntArray(scaleArr.length()) { idx -> scaleArr.optInt(idx, 0).coerceIn(0, 11) }
        } else {
          intArrayOf(0, 2, 3, 5, 7, 8, 10)
        }
      return MusicForgeRecipe(
        archetype = arch,
        bpm = bpm,
        rootMidiNote = obj.optInt("rootMidiNote", 38).coerceIn(28, 60),
        scaleIntervals = intervals,
        leadWaveform = obj.optInt("leadWaveform", 0).coerceIn(0, 3),
        arpPattern = obj.optInt("arpPattern", 0).coerceIn(0, 3),
        drumsEnabled = obj.optBoolean("drumsEnabled", arch != MusicSynthArchetype.COSMIC_AMBIENT),
        bassDrive = obj.optDouble("bassDrive", 0.80).toFloat().coerceIn(0.2f, 1.2f),
        brightness = obj.optDouble("brightness", 0.65).toFloat().coerceIn(0.2f, 1.0f),
        customPromptSummary =
          obj.optString("customPromptSummary", "${arch.label} • $bpm BPM")
            .ifBlank { "${arch.label} • $bpm BPM" }
            .take(120),
      )
    }
  }
}

/**
 * 100% On-Device Procedural Combat SFX Recipe for `NEXUS FORGE` (`Soundtrack & SFX Forge` bay).
 * Controls live PCM synthesis of lasers, explosions, Repel/shield ripples, and pickup chimes.
 */
data class SfxForgeRecipe(
  val laserPitchMultiplier: Float = 1.0f, // 0.55f .. 1.75f
  val laserHarmonicDrive: Float = 0.45f, // 0.10f .. 1.00f
  val explosionSubBass: Float = 0.85f, // 0.25f .. 1.40f
  val explosionDebrisCrunch: Float = 0.35f, // 0.05f .. 1.00f
  val shieldRippleResonance: Float = 0.70f, // 0.20f .. 1.35f
  val uiChimeBrightness: Float = 0.65f, // 0.20f .. 1.25f
  val promptUsed: String = "Tactical Standard SFX",
) {
  fun toJson(): JSONObject =
    JSONObject().apply {
      put("laserPitchMultiplier", ((laserPitchMultiplier.coerceIn(0.55f, 1.75f) * 100f).roundToInt() / 100.0))
      put("laserHarmonicDrive", ((laserHarmonicDrive.coerceIn(0.10f, 1.00f) * 100f).roundToInt() / 100.0))
      put("explosionSubBass", ((explosionSubBass.coerceIn(0.25f, 1.40f) * 100f).roundToInt() / 100.0))
      put("explosionDebrisCrunch", ((explosionDebrisCrunch.coerceIn(0.05f, 1.00f) * 100f).roundToInt() / 100.0))
      put("shieldRippleResonance", ((shieldRippleResonance.coerceIn(0.20f, 1.35f) * 100f).roundToInt() / 100.0))
      put("uiChimeBrightness", ((uiChimeBrightness.coerceIn(0.20f, 1.25f) * 100f).roundToInt() / 100.0))
      put("promptUsed", promptUsed.take(120))
    }

  companion object {
    fun fromJson(obj: JSONObject?): SfxForgeRecipe {
      if (obj == null) return SfxForgeRecipe()
      return SfxForgeRecipe(
        laserPitchMultiplier = obj.optDouble("laserPitchMultiplier", 1.0).toFloat().coerceIn(0.55f, 1.75f),
        laserHarmonicDrive = obj.optDouble("laserHarmonicDrive", 0.45).toFloat().coerceIn(0.10f, 1.00f),
        explosionSubBass = obj.optDouble("explosionSubBass", 0.85).toFloat().coerceIn(0.25f, 1.40f),
        explosionDebrisCrunch = obj.optDouble("explosionDebrisCrunch", 0.35).toFloat().coerceIn(0.05f, 1.00f),
        shieldRippleResonance = obj.optDouble("shieldRippleResonance", 0.70).toFloat().coerceIn(0.20f, 1.35f),
        uiChimeBrightness = obj.optDouble("uiChimeBrightness", 0.65).toFloat().coerceIn(0.20f, 1.25f),
        promptUsed = obj.optString("promptUsed", "Tactical Standard SFX").ifBlank { "Tactical Standard SFX" }.take(120),
      )
    }

    fun synthesizeFromPrompt(rawPrompt: String, variationSalt: Int = 0): SfxForgeRecipe {
      val cleaned = rawPrompt.trim()
      if (cleaned.isEmpty()) return SfxForgeRecipe()
      val lower = cleaned.lowercase(Locale.US)
      val hash = abs((lower + "#$variationSalt").hashCode())
      fun hasAny(vararg w: String): Boolean = w.any { lower.contains(it) }

      val pitch =
        when {
          hasAny("heavy", "deep", "cannon", "bass", "sub", "railgun", "thump", "low") -> 0.72f
          hasAny("chirp", "high", "needle", "crystal", "arcade", "8-bit", "8bit", "sharp", "crisp") -> 1.34f
          hasAny("stealth", "silenced", "soft", "muted", "suppressed") -> 0.86f
          else -> 0.92f + (hash % 25) * 0.01f
        }

      val drive =
        when {
          hasAny("gritty", "overdrive", "acid", "industrial", "distorted", "plasma", "heavy", "8-bit") -> 0.82f
          hasAny("clean", "pure", "glass", "crystal", "stealth", "soft") -> 0.24f
          else -> 0.48f
        }

      val subBass =
        when {
          hasAny("seismic", "sub", "bass", "boom", "heavy", "nuclear", "cinematic", "cannon") -> 1.25f
          hasAny("light", "arcade", "minimal", "stealth", "crisp") -> 0.58f
          else -> 0.88f
        }

      val crunch =
        when {
          hasAny("crunch", "debris", "shrapnel", "metallic", "industrial", "gritty") -> 0.78f
          hasAny("smooth", "clean", "sub", "pure", "soft") -> 0.18f
          else -> 0.38f
        }

      val shieldRes =
        when {
          hasAny("resonant", "quantum", "phase", "ripple", "magnetic", "sci-fi", "glass", "crystal") -> 1.15f
          hasAny("tight", "dry", "minimal", "stealth") -> 0.42f
          else -> 0.74f
        }

      val chime =
        when {
          hasAny("bright", "sparkle", "crystal", "bell", "chime", "arcade", "gold") -> 1.08f
          hasAny("dark", "warm", "deep", "stealth", "muted") -> 0.42f
          else -> 0.68f
        }

      return SfxForgeRecipe(
        laserPitchMultiplier = pitch.coerceIn(0.55f, 1.75f),
        laserHarmonicDrive = drive.coerceIn(0.10f, 1.00f),
        explosionSubBass = subBass.coerceIn(0.25f, 1.40f),
        explosionDebrisCrunch = crunch.coerceIn(0.05f, 1.00f),
        shieldRippleResonance = shieldRes.coerceIn(0.20f, 1.35f),
        uiChimeBrightness = chime.coerceIn(0.20f, 1.25f),
        promptUsed = cleaned.take(120),
      )
    }
  }
}

/**
 * Zero-Latency Procedural Space Audio Synthesizer + Real-Time 60–180 BPM Battle Soundtrack
 * with 3 persistent Track Slots (`Track A`, `Track B`, `Track C`) and live procedural SFX forging.
 */
class RiftSoundSynthesizer(
  cacheDir: File = File(System.getProperty("java.io.tmpdir") ?: "/data/local/tmp"),
) {
  private val sfxCacheDir: File = cacheDir
  private val sampleRate = 22050
  private val soundPool: SoundPool

  @Volatile var enabled: Boolean = true
  var soundEnabled: Boolean
    get() = enabled
    set(value) {
      enabled = value
    }

  @Volatile var musicEnabled: Boolean = true
  @Volatile var sfxVolume: Float = 0.85f
  @Volatile var musicVolume: Float = 0.70f
  @Volatile var musicBpm: Int = 128
  @Volatile var dynamicEscalationTargetBpm: Float = -1f
  @Volatile var liveEffectiveMusicBpm: Float = 128f
  @Volatile
  var currentMusicRecipe: MusicForgeRecipe =
    trackSlots.getOrNull(activeTrackSlotIndex)
      ?: buildArchetypeRecipe(MusicSynthArchetype.DARK_SYNTHWAVE, 128)

  fun setDynamicEscalationTargetBpm(targetBpm: Float?) {
    dynamicEscalationTargetBpm = targetBpm?.coerceIn(60f, 180f) ?: -1f
  }

  val musicTrackSlots: SnapshotStateList<MusicForgeRecipe>
    get() = trackSlots

  var currentTrackSlot: Int
    get() = activeTrackSlotIndex
    set(value) {
      selectTrackSlot(value)
    }

  var currentSfxRecipe: SfxForgeRecipe
    get() = sharedSfxRecipe
    set(value) {
      applySfxRecipe(value)
    }

  @Volatile private var appForegroundFlag: Boolean = true
  val isAppForeground: Boolean
    get() = appForegroundFlag

  @Volatile private var activeAudioTrack: AudioTrack? = null
  @Volatile private var isReleased: Boolean = false
  private val sfxBakeLock = Any()
  private val sfxBakeExecutor =
    Executors.newSingleThreadExecutor { runnable ->
      Thread(runnable, "RiftSfxBaker").apply {
        isDaemon = true
        priority = (Thread.NORM_PRIORITY - 1).coerceAtLeast(Thread.MIN_PRIORITY)
      }
    }
  private var ambientMusicThread: Thread? = null
  private var sfxBakeGeneration: Int = 0

  @Volatile private var sfxLaser: Int = 0
  @Volatile private var sfxBomb: Int = 0
  @Volatile private var sfxExplosion: Int = 0
  @Volatile private var sfxPrize: Int = 0
  @Volatile private var sfxPortal: Int = 0
  @Volatile private var sfxRepel: Int = 0
  @Volatile private var sfxWarp: Int = 0
  @Volatile private var sfxThor: Int = 0
  @Volatile private var sfxShotgun: Int = 0
  @Volatile private var sfxMissileBeep: Int = 0
  @Volatile private var sfxMutedClick: Int = 0
  @Volatile private var sfxBounce: Int = 0

  init {
    appForegroundFlag = globalForegroundState
    val attrs =
      AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    soundPool = SoundPool.Builder().setMaxStreams(12).setAudioAttributes(attrs).build()
    if (!appForegroundFlag) {
      runCatching { soundPool.autoPause() }
    }

    musicBpm = currentMusicRecipe.bpm.coerceIn(60, 180)
    liveEffectiveMusicBpm = musicBpm.toFloat()
    scheduleBakeAllSfxBuffers(sharedSfxRecipe)

    val superseded = activeInstance
    if (superseded != null && superseded !== this) {
      runCatching { superseded.release() }
    }
    activeInstance = this
    startAmbientMusicLoop()
  }

  fun setAppForeground(foreground: Boolean) {
    appForegroundFlag = foreground
    runCatching {
      if (!foreground) {
        soundPool.autoPause()
        activeAudioTrack?.let { tr ->
          if (tr.playState == AudioTrack.PLAYSTATE_PLAYING) {
            tr.pause()
            tr.flush()
          }
        }
      } else if (!isReleased) {
        soundPool.autoResume()
        if (musicEnabled && musicVolume > 0.001f) {
          activeAudioTrack?.let { tr ->
            if (tr.playState != AudioTrack.PLAYSTATE_PLAYING) {
              tr.play()
            }
          }
        }
      }
    }
  }

  private fun scheduleBakeAllSfxBuffers(recipe: SfxForgeRecipe) {
    if (isReleased) return
    runCatching {
      sfxBakeExecutor.execute {
        if (!isReleased) {
          synchronized(sfxBakeLock) {
            if (!isReleased) {
              runCatching { bakeAllSfxBuffers(recipe) }
            }
          }
        }
      }
    }
  }

  private fun bakeAllSfxBuffers(recipe: SfxForgeRecipe) {
    if (isReleased) return
    val gen = ++sfxBakeGeneration
    val pitch = recipe.laserPitchMultiplier.coerceIn(0.55f, 1.75f).toDouble()
    val drive = recipe.laserHarmonicDrive.coerceIn(0.10f, 1.00f).toDouble()
    val subBass = recipe.explosionSubBass.coerceIn(0.25f, 1.40f).toDouble()
    val crunch = recipe.explosionDebrisCrunch.coerceIn(0.05f, 1.00f).toDouble()
    val ripple = recipe.shieldRippleResonance.coerceIn(0.20f, 1.35f).toDouble()
    val chimeBright = recipe.uiChimeBrightness.coerceIn(0.20f, 1.25f).toDouble()

    val oldIds =
      intArrayOf(
        sfxLaser,
        sfxBomb,
        sfxExplosion,
        sfxPrize,
        sfxPortal,
        sfxRepel,
        sfxWarp,
        sfxThor,
        sfxShotgun,
        sfxMissileBeep,
        sfxMutedClick,
        sfxBounce,
      )

    sfxLaser =
      loadWav(
        sfxCacheDir,
        "sfx_laser_$gen.wav",
        synthSweep(
          fStart = 980.0 * pitch,
          fEnd = 220.0 * pitch,
          durationSec = 0.085,
          amp = 0.45,
          addNoise = (drive * 0.14).coerceIn(0.0, 0.35),
          harmonicDrive = drive,
        ),
      )
    sfxBomb =
      loadWav(
        sfxCacheDir,
        "sfx_bomb_$gen.wav",
        synthSweep(
          fStart = 320.0 * (0.75 + pitch * 0.25),
          fEnd = 62.0 / subBass.coerceIn(0.6, 1.35),
          durationSec = 0.24,
          amp = 0.78,
          addNoise = (0.20 + crunch * 0.25).coerceIn(0.05, 0.55),
          harmonicDrive = drive * 0.8,
        ),
      )
    sfxExplosion =
      loadWav(
        sfxCacheDir,
        "sfx_exp_$gen.wav",
        synthExplosionBurst(
          durationSec = 0.38,
          amp = 0.88,
          subBass = subBass,
          debrisCrunch = crunch,
        ),
      )
    sfxPrize =
      loadWav(
        sfxCacheDir,
        "sfx_prize_$gen.wav",
        synthArpeggio(
          notes =
            doubleArrayOf(
              523.25 * (0.85 + chimeBright * 0.22),
              659.25 * (0.85 + chimeBright * 0.22),
              783.99 * (0.85 + chimeBright * 0.22),
              1046.5 * (0.85 + chimeBright * 0.22),
            ),
          durationSec = 0.16,
          amp = 0.52,
          brightness = chimeBright,
        ),
      )
    sfxPortal =
      loadWav(
        sfxCacheDir,
        "sfx_portal_$gen.wav",
        synthSweep(
          fStart = 240.0 * ripple.coerceIn(0.65, 1.3),
          fEnd = 880.0 * ripple.coerceIn(0.65, 1.3),
          durationSec = 0.22,
          amp = 0.56,
          harmonicDrive = ripple * 0.45,
        ),
      )
    sfxRepel =
      loadWav(
        sfxCacheDir,
        "sfx_repel_$gen.wav",
        synthSweep(
          fStart = 150.0,
          fEnd = 740.0 * ripple.coerceIn(0.65, 1.35),
          durationSec = 0.25,
          amp = 0.74,
          addNoise = 0.16,
          harmonicDrive = ripple * 0.55,
        ),
      )
    sfxWarp =
      loadWav(
        sfxCacheDir,
        "sfx_warp_$gen.wav",
        synthSweep(660.0 * ripple.coerceIn(0.7, 1.25), 180.0, 0.20, 0.55),
      )
    sfxThor =
      loadWav(
        sfxCacheDir,
        "sfx_thor_$gen.wav",
        synthSweep(
          fStart = 140.0,
          fEnd = 42.0 / subBass.coerceIn(0.7, 1.3),
          durationSec = 0.34,
          amp = 0.90,
          addNoise = (0.28 + crunch * 0.30).coerceIn(0.1, 0.65),
          harmonicDrive = drive,
        ),
      )
    sfxShotgun =
      loadWav(
        sfxCacheDir,
        "sfx_shotgun_$gen.wav",
        synthSweep(
          fStart = 420.0 * pitch.coerceIn(0.75, 1.35),
          fEnd = 95.0,
          durationSec = 0.14,
          amp = 0.75,
          addNoise = (0.38 + crunch * 0.30).coerceIn(0.15, 0.72),
          harmonicDrive = drive,
        ),
      )
    sfxMissileBeep =
      loadWav(
        sfxCacheDir,
        "sfx_lock_beep_$gen.wav",
        synthArpeggio(
          notes = doubleArrayOf(1320.0 * (0.85 + chimeBright * 0.2), 1760.0 * (0.85 + chimeBright * 0.2)),
          durationSec = 0.11,
          amp = 0.55,
          brightness = chimeBright,
        ),
      )
    sfxMutedClick =
      loadWav(sfxCacheDir, "sfx_muted_click_$gen.wav", synthSweep(190.0, 110.0, 0.055, 0.38))
    sfxBounce =
      loadWav(
        sfxCacheDir,
        "sfx_bounce_$gen.wav",
        synthSweep(360.0 * ripple.coerceIn(0.75, 1.25), 580.0 * ripple.coerceIn(0.75, 1.25), 0.065, 0.48),
      )

    for (oldId in oldIds) {
      if (oldId > 0) {
        try {
          soundPool.unload(oldId)
        } catch (_: Throwable) {}
      }
    }
    // Clean up older cached wav generations quietly
    if (gen > 1) {
      val prev = gen - 1
      val prefixes =
        arrayOf(
          "sfx_laser_",
          "sfx_bomb_",
          "sfx_exp_",
          "sfx_prize_",
          "sfx_portal_",
          "sfx_repel_",
          "sfx_warp_",
          "sfx_thor_",
          "sfx_shotgun_",
          "sfx_lock_beep_",
          "sfx_muted_click_",
          "sfx_bounce_",
        )
      for (p in prefixes) {
        try {
          File(sfxCacheDir, "$p$prev.wav").delete()
        } catch (_: Throwable) {}
      }
    }
  }

  @JvmName("updateMusicEnabled")
  fun setMusicEnabled(enabledState: Boolean) {
    musicEnabled = enabledState
  }

  fun setMusicBpmLive(bpm: Int) {
    val clamped = bpm.coerceIn(60, 180)
    musicBpm = clamped
    val prev = currentMusicRecipe
    val baseTitle = prev.customPromptSummary.substringBefore("•").trim().ifEmpty { prev.archetype.label }
    val drumSuffix = if (!prev.drumsEnabled && !baseTitle.contains("Pad", ignoreCase = true)) " (No Drums)" else ""
    val updated =
      prev.copy(
        bpm = clamped,
        customPromptSummary = "$baseTitle • $clamped BPM$drumSuffix",
      )
    currentMusicRecipe = updated
    val slotIdx = activeTrackSlotIndex.coerceIn(0, 2)
    if (slotIdx in trackSlots.indices) {
      trackSlots[slotIdx] = updated
    }
  }

  fun setMusicVolumeLive(vol: Float) {
    musicVolume = vol.coerceIn(0f, 1f)
  }

  fun setSfxVolumeLive(vol: Float) {
    sfxVolume = vol.coerceIn(0f, 1f)
  }

  /**
   * Switches active playback instantaneously between Track A (`0`), Track B (`1`), and Track C (`2`).
   */
  fun selectTrackSlot(index: Int): MusicForgeRecipe {
    val clampedIdx = index.coerceIn(0, 2)
    activeTrackSlotIndex = clampedIdx
    val slotRecipe =
      trackSlots.getOrNull(clampedIdx)
        ?: buildArchetypeRecipe(MusicSynthArchetype.DARK_SYNTHWAVE, 128)
    musicBpm = slotRecipe.bpm.coerceIn(60, 180)
    currentMusicRecipe = slotRecipe
    return slotRecipe
  }

  /**
   * Saves the active procedural soundtrack recipe into `Track A` (`0`), `Track B` (`1`), or `Track C` (`2`).
   */
  fun saveCurrentMusicToSlot(
    index: Int = activeTrackSlotIndex,
    customTitle: String? = null,
  ): MusicForgeRecipe {
    val clampedIdx = index.coerceIn(0, 2)
    val slotPrefix = "Track ${'A' + clampedIdx}"
    val base = currentMusicRecipe
    val summary =
      if (!customTitle.isNullOrBlank()) {
        "$slotPrefix: ${customTitle.trim()} • ${base.bpm} BPM"
      } else if (base.customPromptSummary.startsWith("Track ")) {
        "$slotPrefix: ${base.customPromptSummary.substringAfter(":", base.customPromptSummary).trim()}"
      } else {
        "$slotPrefix: ${base.customPromptSummary}"
      }
    val saved = base.copy(customPromptSummary = summary.take(120))
    while (trackSlots.size < 3) {
      trackSlots.add(buildDefaultTrackSlots()[trackSlots.size])
    }
    trackSlots[clampedIdx] = saved
    activeTrackSlotIndex = clampedIdx
    currentMusicRecipe = saved
    return saved
  }

  fun applyMusicArchetype(
    archetype: MusicSynthArchetype,
    overrideBpm: Int? = null,
  ): MusicForgeRecipe {
    val targetBpm = (overrideBpm ?: archetype.defaultBpm).coerceIn(60, 180)
    val recipe = buildArchetypeRecipe(archetype, targetBpm)
    musicBpm = targetBpm
    currentMusicRecipe = recipe
    val slotIdx = activeTrackSlotIndex.coerceIn(0, 2)
    if (slotIdx in trackSlots.indices) {
      val slotPrefix = "Track ${'A' + slotIdx}"
      trackSlots[slotIdx] = recipe.copy(customPromptSummary = "$slotPrefix: ${recipe.customPromptSummary}")
    }
    return recipe
  }

  fun synthesizeMusicFromPrompt(
    prompt: String,
    currentBpm: Int? = null,
    saveToActiveSlot: Boolean = true,
  ): MusicForgeRecipe {
    val forged = forgeMusicFromPrompt(prompt, currentBpm)
    if (saveToActiveSlot) {
      return saveCurrentMusicToSlot(activeTrackSlotIndex)
    }
    return forged
  }

  /**
   * 100% On-Device Deterministic Prompt-to-Synth Forge (Zero External AI / Zero Network Calls).
   * Parses plain-English tempo, scale, waveform, arpeggio, root key, and percussion descriptors
   * and updates the live PCM synthesizer within <50ms.
   */
  fun forgeMusicFromPrompt(
    prompt: String,
    currentBpm: Int? = null,
  ): MusicForgeRecipe {
    val cleaned = prompt.trim()
    if (cleaned.isEmpty()) {
      return applyMusicArchetype(currentMusicRecipe.archetype, currentBpm)
    }
    val lower = cleaned.lowercase(Locale.US)
    val hashSalt = abs(lower.hashCode())

    // 1. Archetype & Scale / Mood Classification
    val isIndustrial =
      containsAnyKeyword(lower, "dark", "aggressive", "industrial", "evil", "metal", "acid", "gritty", "cyber", "cyberpunk")
    val isCosmic =
      containsAnyKeyword(lower, "dreamy", "cosmic", "ethereal", "nebula", "float", "floating", "pad", "calm", "chill", "ambient", "zero-g")
    val isRetro =
      containsAnyKeyword(lower, "retro", "8-bit", "8bit", "arcade", "chip", "chiptune", "pixel", "nes", "gameboy")
    val isHeroic =
      containsAnyKeyword(lower, "heroic", "epic", "anthem", "triumph", "glory", "uplifting", "soaring")
    val isOverdrive =
      containsAnyKeyword(lower, "hyper", "overdrive", "singularity", "boss", "polyrhythm", "bell", "quantum", "chaos")

    val resolvedArchetype =
      when {
        isRetro -> MusicSynthArchetype.RETRO_CHIPTUNE
        isCosmic && !isIndustrial && !isOverdrive -> MusicSynthArchetype.COSMIC_AMBIENT
        isOverdrive -> MusicSynthArchetype.SINGULARITY_OVERDRIVE
        isIndustrial -> MusicSynthArchetype.CYBER_INDUSTRIAL
        else -> MusicSynthArchetype.DARK_SYNTHWAVE
      }

    val scaleIntervals: IntArray
    val moodDescriptor: String
    when {
      isIndustrial -> {
        scaleIntervals = intArrayOf(0, 1, 3, 5, 7, 8, 10) // Phrygian
        moodDescriptor = if (lower.contains("acid")) "Phrygian Acid" else "Industrial Phrygian"
      }
      isCosmic && !isOverdrive -> {
        scaleIntervals = intArrayOf(0, 2, 4, 6, 7, 9, 11) // Lydian
        moodDescriptor = "Cosmic Lydian"
      }
      isHeroic -> {
        scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 9, 10) // Dorian
        moodDescriptor = "Heroic Dorian"
      }
      isOverdrive -> {
        scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 11) // Harmonic Minor
        moodDescriptor = "Singularity Harmonic"
      }
      isRetro -> {
        scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 9, 10) // Arcade Dorian Minor
        moodDescriptor = "8-Bit Arcade"
      }
      else -> {
        scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 10) // Natural Minor
        moodDescriptor = "Neon Synthwave"
      }
    }

    // 2. Tempo / BPM Extraction (60..180 BPM)
    val explicitBpmMatch =
      Regex("\\b(6[0-9]|[7-9][0-9]|1[0-7][0-9]|180)\\s*(?:bpm)?\\b").find(lower)
    val explicitBpm = explicitBpmMatch?.groupValues?.getOrNull(1)?.toIntOrNull()

    val resolvedBpm =
      when {
        explicitBpm != null -> explicitBpm.coerceIn(60, 180)
        containsAnyKeyword(lower, "fast", "intense", "hyper", "overdrive", "boss", "frantic", "rave", "speed", "rapid") ->
          148 + (hashSalt % 18)
        containsAnyKeyword(lower, "slow", "calm", "chill", "ambient", "space", "float", "drift", "meditative", "downtempo", "zero-g") ->
          76 + (hashSalt % 17)
        containsAnyKeyword(lower, "mid", "steady", "groove", "cruise") ->
          110 + (hashSalt % 15)
        currentBpm != null -> currentBpm.coerceIn(60, 180)
        else -> resolvedArchetype.defaultBpm
      }

    // 3. Lead Waveform Selection (0=DetunedSaw, 1=PulseSquare, 2=WarmSinePad, 3=FmBell)
    val leadWaveform =
      when {
        containsAnyKeyword(lower, "bell", "fm", "crystal", "glass", "chime") -> 3
        isRetro || containsAnyKeyword(lower, "square", "pulse", "chip", "8-bit", "8bit") -> 1
        (isCosmic && !isIndustrial) || containsAnyKeyword(lower, "pad", "warm", "sine", "smooth", "soft") -> 2
        else -> 0
      }

    val waveLabel =
      when (leadWaveform) {
        1 -> "Pulse"
        2 -> "Pad"
        3 -> "FM Bell"
        else -> "Saw"
      }

    // 4. Arpeggio Pattern Selection (0=UpDown, 1=OctaveJump, 2=TripletRoll, 3=SparseAmbient)
    val arpPattern =
      when {
        containsAnyKeyword(lower, "sparse", "drone", "pad only", "minimal", "float") -> 3
        containsAnyKeyword(lower, "triplet", "poly", "polyrhythm", "swirl", "spiral", "boss") || isOverdrive -> 2
        containsAnyKeyword(lower, "octave", "acid", "bounce", "arcade", "8-bit", "chip") || isRetro -> 1
        else -> 0
      }

    // 5. Drums & Bass Drive Selection
    val disableDrums =
      containsAnyKeyword(lower, "no drums", "no drum", "pad only", "beatless", "drumless", "no beat", "ambient") &&
        !containsAnyKeyword(lower, "with drums", "heavy drums")
    val heavyDrums =
      containsAnyKeyword(lower, "heavy drums", "techno", "percussion", "kick", "drums", "industrial", "hard")

    val drumsEnabled =
      when {
        disableDrums -> false
        heavyDrums -> true
        resolvedArchetype == MusicSynthArchetype.COSMIC_AMBIENT -> false
        else -> true
      }

    val bassDrive =
      when {
        heavyDrums || isIndustrial || lower.contains("acid") || lower.contains("bass") -> 1.0f
        !drumsEnabled -> 0.52f
        isOverdrive -> 0.92f
        else -> 0.80f
      }

    val brightness =
      when {
        containsAnyKeyword(lower, "bright", "neon", "laser", "acid", "arcade", "bell") -> 0.88f
        containsAnyKeyword(lower, "warm", "deep", "mellow", "sub", "dark") && !lower.contains("acid") -> 0.50f
        else -> 0.68f
      }

    // 6. Musical Root Note (C2=36 .. A2=45)
    val rootMidiNote =
      when {
        Regex("\\bc#\\b|\\bdb\\b").containsMatchIn(lower) -> 37
        Regex("\\bc\\b").containsMatchIn(lower) -> 36
        Regex("\\bd#\\b|\\beb\\b").containsMatchIn(lower) -> 39
        Regex("\\be\\b").containsMatchIn(lower) -> 40
        Regex("\\bf#\\b|\\bgb\\b").containsMatchIn(lower) -> 42
        Regex("\\bf\\b").containsMatchIn(lower) -> 41
        Regex("\\bg\\b").containsMatchIn(lower) -> 43
        Regex("\\ba\\b").containsMatchIn(lower) -> 45
        else -> intArrayOf(36, 38, 40, 41, 43, 45)[hashSalt % 6]
      }

    val drumNote = if (!drumsEnabled) " (No Drums)" else ""
    val summary = "Forged: $moodDescriptor $waveLabel • $resolvedBpm BPM$drumNote"

    val recipe =
      MusicForgeRecipe(
        archetype = resolvedArchetype,
        bpm = resolvedBpm,
        rootMidiNote = rootMidiNote,
        scaleIntervals = scaleIntervals,
        leadWaveform = leadWaveform,
        arpPattern = arpPattern,
        drumsEnabled = drumsEnabled,
        bassDrive = bassDrive,
        brightness = brightness,
        customPromptSummary = summary,
      )

    musicBpm = resolvedBpm
    currentMusicRecipe = recipe
    val slotIdx = activeTrackSlotIndex.coerceIn(0, 2)
    if (slotIdx in trackSlots.indices) {
      val slotPrefix = "Track ${'A' + slotIdx}"
      trackSlots[slotIdx] = recipe.copy(customPromptSummary = "$slotPrefix: $moodDescriptor $waveLabel • $resolvedBpm BPM$drumNote")
    }
    return recipe
  }

  /**
   * Applies a `SfxForgeRecipe` and immediately re-synthesizes all procedural combat WAV buffers on-device.
   */
  fun applySfxRecipe(recipe: SfxForgeRecipe) {
    sharedSfxRecipe = recipe
    if (!isReleased) {
      scheduleBakeAllSfxBuffers(recipe)
    }
  }

  fun synthesizeSfxFromPrompt(rawPrompt: String, variationSalt: Int = 0): SfxForgeRecipe {
    val forged = SfxForgeRecipe.synthesizeFromPrompt(rawPrompt, variationSalt)
    applySfxRecipe(forged)
    return forged
  }

  // 1-Tap Audition Triggers for `Soundtrack & SFX Forge`
  fun previewForgedLaser() {
    if (!isAppForeground || isReleased) return
    val id = sfxLaser
    if (id <= 0) return
    val v = sfxVolume.coerceAtLeast(0.45f).coerceIn(0f, 1f)
    soundPool.play(id, v, v, 2, 0, 1.0f)
  }

  fun previewForgedExplosion() {
    if (!isAppForeground || isReleased) return
    val id = sfxExplosion
    if (id <= 0) return
    val v = sfxVolume.coerceAtLeast(0.45f).coerceIn(0f, 1f)
    soundPool.play(id, v, v, 3, 0, 1.0f)
  }

  fun previewForgedShieldHit() {
    if (!isAppForeground || isReleased) return
    val id = sfxRepel
    if (id <= 0) return
    val v = sfxVolume.coerceAtLeast(0.45f).coerceIn(0f, 1f)
    soundPool.play(id, v, v, 3, 0, 1.0f)
  }

  fun previewForgedPrizeChime() {
    if (!isAppForeground || isReleased) return
    val id = sfxPrize
    if (id <= 0) return
    val v = sfxVolume.coerceAtLeast(0.45f).coerceIn(0f, 1f)
    soundPool.play(id, v, v, 2, 0, 1.0f)
  }

  fun exportAudioForgeObject(): JSONObject = exportAudioForgeJson()

  fun importAudioForgeObject(obj: JSONObject?) = importAudioForgeJson(obj)

  private fun startAmbientMusicLoop() {
    val musicSampleRate = 22050
    val chunkSamples = 1024
    val minBuf =
      AudioTrack.getMinBufferSize(
        musicSampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      ).coerceAtLeast(chunkSamples * 4)

    ambientMusicThread =
      Thread(
        {
          var track: AudioTrack? = null
          try {
            val musicAttrs =
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val format =
              AudioFormat.Builder()
                .setSampleRate(musicSampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            track =
              AudioTrack.Builder()
                .setAudioAttributes(musicAttrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            activeAudioTrack = track
            if (isAppForeground && musicEnabled) {
              track.play()
            }

            val progressionScaleIndices = intArrayOf(0, 5, 3, 4)
            val upDownDegrees = intArrayOf(0, 2, 4, 7, 4, 2, 0, 4)
            val octaveJumpDegrees = intArrayOf(0, 7, 2, 9, 4, 11, 2, 7)
            val tripletDegrees = intArrayOf(0, 2, 4, 6, 4, 2)
            val sparseDegrees = intArrayOf(0, 4, 7, 9)

            val pcmChunk = ShortArray(chunkSamples)
            var sampleInSixteenth = 0
            var sixteenthStepCounter = 0L
            var globalSampleCounter = 0L

            var phaseBassA = 0.0
            var phaseBassB = 0.0
            var phasePad1 = 0.0
            var phasePad2 = 0.0
            var phaseLeadA = 0.0
            var phaseLeadB = 0.0
            var phaseKick = 0.0
            var hatFilterState = 0.0
            var smoothedGain = musicVolume.toDouble()

            val twoPi = 2.0 * PI
            val invRate = 1.0 / musicSampleRate.toDouble()
            val chunkDurationNs = (chunkSamples * 1_000_000_000L) / musicSampleRate
            val maxAheadBufferNs = chunkDurationNs * 6L
            var virtualPlaybackHeadNs = System.nanoTime()

            while (!isReleased) {
              if (!isAppForeground) {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                  runCatching {
                    track.pause()
                    track.flush()
                  }
                }
                Thread.sleep(60L)
                virtualPlaybackHeadNs = System.nanoTime()
                continue
              }
              val volTarget = musicVolume.coerceIn(0f, 1f).toDouble()
              if (!musicEnabled || volTarget <= 0.001) {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                  runCatching {
                    track.pause()
                    track.flush()
                  }
                }
                Thread.sleep(50L)
                virtualPlaybackHeadNs = System.nanoTime()
                continue
              }

              val recipe = currentMusicRecipe
              val baseBpm = musicBpm.coerceIn(60, 180).toFloat()
              val desiredBpm =
                if (dynamicEscalationTargetBpm >= 60f) {
                  dynamicEscalationTargetBpm.coerceIn(60f, 180f)
                } else {
                  baseBpm
                }
              val chunkSec = (chunkSamples.toFloat() / musicSampleRate.toFloat()).coerceAtLeast(0.005f)
              val maxStepBpm = 24f * chunkSec
              val deltaBpm = desiredBpm - liveEffectiveMusicBpm
              liveEffectiveMusicBpm =
                if (kotlin.math.abs(deltaBpm) <= maxStepBpm) {
                  desiredBpm
                } else {
                  liveEffectiveMusicBpm + kotlin.math.sign(deltaBpm) * maxStepBpm
                }
              val liveBpm = liveEffectiveMusicBpm.coerceIn(60f, 180f).toDouble()
              val samplesPerSixteenth =
                (musicSampleRate * 60.0 / (liveBpm * 4.0)).toInt().coerceAtLeast(64)
              val scale =
                if (recipe.scaleIntervals.isNotEmpty()) recipe.scaleIntervals
                else intArrayOf(0, 2, 3, 5, 7, 8, 10)
              val bassDrive = recipe.bassDrive.coerceIn(0.2f, 1.2f).toDouble()
              val bright = recipe.brightness.coerceIn(0.2f, 1.0f).toDouble()

              for (i in 0 until chunkSamples) {
                globalSampleCounter++
                smoothedGain += (volTarget - smoothedGain) * 0.004

                sampleInSixteenth++
                if (sampleInSixteenth >= samplesPerSixteenth) {
                  sampleInSixteenth = 0
                  sixteenthStepCounter++
                }
                val posIn16th =
                  (sampleInSixteenth.toDouble() / samplesPerSixteenth.toDouble()).coerceIn(0.0, 1.0)

                val stepInBar = (sixteenthStepCounter % 16L).toInt()
                val chordBarIdx = ((sixteenthStepCounter / 16L) % 4L).toInt()
                val chordScaleDeg = progressionScaleIndices[chordBarIdx]

                val chordRootMidi = midiFromScaleDegree(recipe.rootMidiNote, scale, chordScaleDeg)
                val chordThirdMidi = midiFromScaleDegree(recipe.rootMidiNote + 12, scale, chordScaleDeg + 2)
                val chordFifthMidi = midiFromScaleDegree(recipe.rootMidiNote + 12, scale, chordScaleDeg + 4)

                val bassOctaveBoost =
                  if (recipe.drumsEnabled && (stepInBar % 4 == 2)) 12 else 0
                val bassHz = midiToHz(chordRootMidi + bassOctaveBoost)
                val padThirdHz = midiToHz(chordThirdMidi)
                val padFifthHz = midiToHz(chordFifthMidi)

                phaseBassA = (phaseBassA + twoPi * bassHz * invRate) % twoPi
                phaseBassB = (phaseBassB + twoPi * (bassHz * 0.5) * invRate) % twoPi
                val bassSaw = (phaseBassA / PI) - 1.0
                val bassGate =
                  if (recipe.drumsEnabled) {
                    (1.0 - posIn16th * 0.55).coerceIn(0.28, 1.0)
                  } else {
                    0.85
                  }
                val bassSample =
                  (0.58 * sin(phaseBassB) + 0.42 * sin(phaseBassA) + 0.34 * bassDrive * bassSaw) *
                    bassGate *
                    bassDrive

                val tSec = globalSampleCounter * invRate
                phasePad1 = (phasePad1 + twoPi * (padThirdHz * 1.003) * invRate) % twoPi
                phasePad2 = (phasePad2 + twoPi * (padFifthHz * 0.997) * invRate) % twoPi
                val padLfo = 0.65 + 0.35 * sin(twoPi * 0.25 * tSec)
                val padSample =
                  (0.48 * sin(phasePad1) + 0.38 * sin(phasePad2) + 0.18 * bright * sin(phasePad1 * 2.0)) *
                    padLfo

                val arpDegOffset: Int
                val arpTriggerActive: Boolean
                when (recipe.arpPattern) {
                  1 -> {
                    arpDegOffset = octaveJumpDegrees[(sixteenthStepCounter % octaveJumpDegrees.size).toInt()]
                    arpTriggerActive = true
                  }
                  2 -> {
                    arpDegOffset = tripletDegrees[(sixteenthStepCounter % tripletDegrees.size).toInt()]
                    arpTriggerActive = true
                  }
                  3 -> {
                    arpDegOffset = sparseDegrees[((sixteenthStepCounter / 4L) % sparseDegrees.size).toInt()]
                    arpTriggerActive = (stepInBar % 4 == 0)
                  }
                  else -> {
                    arpDegOffset = upDownDegrees[(sixteenthStepCounter % upDownDegrees.size).toInt()]
                    arpTriggerActive = true
                  }
                }

                val arpMidi = midiFromScaleDegree(recipe.rootMidiNote + 24, scale, chordScaleDeg + arpDegOffset)
                val arpHz = midiToHz(arpMidi)
                phaseLeadA = (phaseLeadA + twoPi * arpHz * invRate) % twoPi
                phaseLeadB = (phaseLeadB + twoPi * (arpHz * 1.007) * invRate) % twoPi

                val arpEnv =
                  if (recipe.arpPattern == 3) {
                    if (arpTriggerActive) sin(posIn16th * PI).coerceIn(0.0, 1.0) * 0.75 else 0.22
                  } else {
                    val decayShape = (1.0 - posIn16th).coerceIn(0.0, 1.0)
                    decayShape * (0.35 + 0.65 * decayShape)
                  }

                val rawLeadWave =
                  when (recipe.leadWaveform) {
                    1 -> {
                      val sq1 = if (phaseLeadA < PI * 0.65) 0.75 else -0.75
                      val sq2 = if (phaseLeadB < PI) 0.25 else -0.25
                      sq1 + sq2
                    }
                    2 -> {
                      0.72 * sin(phaseLeadA) + 0.28 * bright * sin(phaseLeadB * 2.0)
                    }
                    3 -> {
                      val modIndex = 1.65 * bright * arpEnv
                      sin(phaseLeadA + modIndex * sin(phaseLeadA * 2.0))
                    }
                    else -> {
                      val sawA = (phaseLeadA / PI) - 1.0
                      val sawB = (phaseLeadB / PI) - 1.0
                      0.45 * (sawA + sawB) * bright + 0.35 * sin(phaseLeadA)
                    }
                  }
                val leadSample = rawLeadWave * arpEnv

                var drumSample = 0.0
                if (recipe.drumsEnabled) {
                  val stepInBeat = stepInBar % 4
                  if (stepInBeat == 0) {
                    val kickEnv = (1.0 - posIn16th).coerceIn(0.0, 1.0).pow(2.2)
                    val kickFreq = 52.0 + 135.0 * (1.0 - posIn16th).pow(3.0)
                    phaseKick = (phaseKick + twoPi * kickFreq * invRate) % twoPi
                    drumSample += sin(phaseKick) * kickEnv * 0.95
                  } else if (stepInBeat == 2) {
                    val hatEnv = (1.0 - posIn16th).coerceIn(0.0, 1.0).pow(3.2)
                    val white = Random.nextDouble(-1.0, 1.0)
                    hatFilterState = hatFilterState * 0.35 + white * 0.65
                    val highPass = white - hatFilterState
                    drumSample += highPass * hatEnv * (0.38 + 0.22 * bright)
                  } else if (recipe.archetype == MusicSynthArchetype.SINGULARITY_OVERDRIVE && stepInBeat == 3) {
                    val ghostEnv = (1.0 - posIn16th).coerceIn(0.0, 1.0).pow(4.0)
                    val white = Random.nextDouble(-1.0, 1.0)
                    drumSample += white * ghostEnv * 0.22
                  }
                }

                val rawMix =
                  bassSample * 0.32 +
                    padSample * (if (recipe.drumsEnabled) 0.24 else 0.38) +
                    leadSample * 0.24 +
                    drumSample * 0.28
                val gained = (rawMix * 0.38 * smoothedGain).coerceIn(-0.98, 0.98)
                pcmChunk[i] = (gained * 32767.0).toInt().toShort()
              }

              if (!isAppForeground) {
                continue
              }
              if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                runCatching { track.play() }
              }
              val written = track.write(pcmChunk, 0, chunkSamples)
              val nowNs = System.nanoTime()
              if (written <= 0) {
                Thread.sleep(45L)
                virtualPlaybackHeadNs = System.nanoTime()
              } else {
                if (virtualPlaybackHeadNs < nowNs) {
                  virtualPlaybackHeadNs = nowNs
                }
                virtualPlaybackHeadNs += chunkDurationNs
                val aheadNs = virtualPlaybackHeadNs - nowNs
                if (aheadNs > maxAheadBufferNs) {
                  val sleepMs = ((aheadNs - maxAheadBufferNs) / 1_000_000L).coerceIn(15L, 50L)
                  Thread.sleep(sleepMs)
                }
              }
            }
          } catch (_: Throwable) {
          } finally {
            if (activeAudioTrack === track) {
              activeAudioTrack = null
            }
            try {
              track?.stop()
            } catch (_: Throwable) {}
            try {
              track?.release()
            } catch (_: Throwable) {}
          }
        },
        "RiftAmbientBattleMusic",
      ).apply {
        isDaemon = true
        priority = Thread.MIN_PRIORITY + 1
        start()
      }
  }

  private fun playSfxScaled(soundId: Int, baseVol: Float, priority: Int, rate: Float = 1.0f) {
    if (!isAppForeground || isReleased) return
    val v = (baseVol * sfxVolume.coerceIn(0f, 1f)).coerceIn(0f, 1f)
    if (enabled && v > 0.001f && soundId > 0) {
      soundPool.play(soundId, v, v, priority, 0, rate.coerceIn(0.5f, 2.0f))
    }
  }

  fun playLaser() {
    playSfxScaled(sfxLaser, 0.36f, 1, 1.0f + (Random.nextFloat() - 0.5f) * 0.08f)
  }

  fun playBomb() {
    playSfxScaled(sfxBomb, 0.65f, 2, 1.0f)
  }

  fun playExplosion() {
    playSfxScaled(sfxExplosion, 0.85f, 3, 0.92f + Random.nextFloat() * 0.16f)
  }

  fun playPrize() {
    playSfxScaled(sfxPrize, 0.55f, 2, 1.0f)
  }

  fun playPortal() {
    playSfxScaled(sfxPortal, 0.60f, 2, 1.0f)
  }

  fun playRepel() {
    playSfxScaled(sfxRepel, 0.75f, 3, 1.0f)
  }

  fun playWarp() {
    playSfxScaled(sfxWarp, 0.65f, 2, 1.0f)
  }

  fun playThor() {
    playSfxScaled(sfxThor, 0.90f, 3, 1.0f)
  }

  fun playShotgun() {
    playSfxScaled(sfxShotgun, 0.72f, 2, 0.96f + Random.nextFloat() * 0.08f)
  }

  fun playMissileLockBeep() {
    playSfxScaled(sfxMissileBeep, 0.60f, 2, 1.0f)
  }

  fun playMutedClick() {
    playSfxScaled(sfxMutedClick, 0.45f, 1, 1.0f)
  }

  fun playBounce() {
    playSfxScaled(sfxBounce, 0.42f, 1, 0.95f + Random.nextFloat() * 0.12f)
  }

  fun release() {
    isReleased = true
    activeAudioTrack = null
    if (activeInstance === this) {
      activeInstance = null
    }
    try {
      sfxBakeExecutor.shutdownNow()
    } catch (_: Throwable) {}
    try {
      ambientMusicThread?.interrupt()
    } catch (_: Throwable) {}
    synchronized(sfxBakeLock) {
      runCatching { soundPool.release() }
    }
  }

  private fun synthSweep(
    fStart: Double,
    fEnd: Double,
    durationSec: Double,
    amp: Double,
    addNoise: Double = 0.0,
    harmonicDrive: Double = 0.0,
  ): ShortArray {
    val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
    val pcm = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val env = (1.0 - t).coerceIn(0.0, 1.0)
      val freq = (fStart + (fEnd - fStart) * t).coerceIn(28.0, 9500.0)
      phase += 2.0 * PI * freq / sampleRate
      val fundamental = sin(phase)
      val harmonic = if (harmonicDrive > 0.01) sin(phase * 2.0) * 0.38 * harmonicDrive else 0.0
      val tone = (fundamental + harmonic).coerceIn(-1.1, 1.1)
      val noise = if (addNoise > 0.0) (Random.nextDouble(-1.0, 1.0) * addNoise) else 0.0
      val sample = ((tone * (1.0 - addNoise * 0.65) + noise) * env * amp).coerceIn(-1.0, 1.0)
      pcm[i] = (sample * 32767.0).toInt().toShort()
    }
    return pcm
  }

  private fun synthExplosionBurst(
    durationSec: Double,
    amp: Double,
    subBass: Double = 0.85,
    debrisCrunch: Double = 0.35,
  ): ShortArray {
    val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
    val pcm = ShortArray(count)
    var lp = 0.0
    var subPhase = 0.0
    val filterAlpha = (0.20 + debrisCrunch * 0.38).coerceIn(0.12, 0.72)
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val env = (1.0 - t) * (1.0 - t)
      val raw = Random.nextDouble(-1.0, 1.0)
      lp = lp * (1.0 - filterAlpha) + raw * filterAlpha
      val subFreq = 44.0 + 95.0 * (1.0 - t).pow(2.4)
      subPhase += 2.0 * PI * subFreq / sampleRate
      val subBoom = sin(subPhase) * (1.0 - t).pow(1.8) * 0.45 * subBass
      val sample = ((lp * 0.78 + subBoom) * env * amp).coerceIn(-1.0, 1.0)
      pcm[i] = (sample * 32767.0).toInt().toShort()
    }
    return pcm
  }

  private fun synthArpeggio(
    notes: DoubleArray,
    durationSec: Double,
    amp: Double,
    brightness: Double = 0.65,
  ): ShortArray {
    val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
    val pcm = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val idx = (t * notes.size).toInt().coerceIn(0, notes.lastIndex)
      val freq = notes[idx].coerceIn(80.0, 8800.0)
      val env = (1.0 - t * 0.6).coerceIn(0.0, 1.0)
      phase += 2.0 * PI * freq / sampleRate
      val shimmer = sin(phase * 2.0) * 0.25 * brightness.coerceIn(0.0, 1.25)
      val sample = ((sin(phase) * 0.85 + shimmer) * env * amp).coerceIn(-1.0, 1.0)
      pcm[i] = (sample * 32767.0).toInt().toShort()
    }
    return pcm
  }

  private fun loadWav(cacheDir: File, fileName: String, pcm: ShortArray): Int {
    if (!cacheDir.exists()) {
      cacheDir.mkdirs()
    }
    val file = File(cacheDir, fileName)
    val byteData = ByteBuffer.allocate(44 + pcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
    val dataSize = pcm.size * 2
    byteData.put("RIFF".toByteArray(Charsets.US_ASCII))
    byteData.putInt(36 + dataSize)
    byteData.put("WAVE".toByteArray(Charsets.US_ASCII))
    byteData.put("fmt ".toByteArray(Charsets.US_ASCII))
    byteData.putInt(16)
    byteData.putShort(1)
    byteData.putShort(1)
    byteData.putInt(sampleRate)
    byteData.putInt(sampleRate * 2)
    byteData.putShort(2)
    byteData.putShort(16)
    byteData.put("data".toByteArray(Charsets.US_ASCII))
    byteData.putInt(dataSize)
    for (s in pcm) {
      byteData.putShort(s)
    }
    FileOutputStream(file).use { it.write(byteData.array()) }
    return soundPool.load(file.absolutePath, 1)
  }

  companion object {
    @Volatile var activeInstance: RiftSoundSynthesizer? = null
    @Volatile private var globalForegroundState: Boolean = true

    fun isAppCurrentlyForeground(): Boolean = globalForegroundState

    fun notifyAppForegroundState(foreground: Boolean) {
      globalForegroundState = foreground
      activeInstance?.setAppForeground(foreground)
    }

    private fun buildDefaultTrackSlots(): List<MusicForgeRecipe> =
      listOf(
        buildArchetypeRecipe(MusicSynthArchetype.DARK_SYNTHWAVE, 128)
          .copy(customPromptSummary = "Track A: Dark Cyber-Pulse • 128 BPM"),
        buildArchetypeRecipe(MusicSynthArchetype.COSMIC_AMBIENT, 96)
          .copy(customPromptSummary = "Track B: Zero-G Drift Pad • 96 BPM"),
        buildArchetypeRecipe(MusicSynthArchetype.SINGULARITY_OVERDRIVE, 148)
          .copy(customPromptSummary = "Track C: Singularity Acid • 148 BPM"),
      )

    val trackSlots: SnapshotStateList<MusicForgeRecipe> =
      mutableStateListOf<MusicForgeRecipe>().apply { addAll(buildDefaultTrackSlots()) }

    var activeTrackSlotIndex by mutableIntStateOf(0)
    var sharedSfxRecipe by mutableStateOf(SfxForgeRecipe())

    fun resetAudioForgeToDefaults() {
      val defaults = buildDefaultTrackSlots()
      trackSlots.clear()
      trackSlots.addAll(defaults)
      activeTrackSlotIndex = 0
      sharedSfxRecipe = SfxForgeRecipe()
      activeInstance?.let { inst ->
        inst.selectTrackSlot(0)
        inst.applySfxRecipe(sharedSfxRecipe)
      }
    }

    fun exportAudioForgeJson(): JSONObject {
      val slotsArr = JSONArray()
      for (i in 0 until 3) {
        val rec = trackSlots.getOrNull(i) ?: buildDefaultTrackSlots()[i]
        slotsArr.put(rec.toJson())
      }
      return JSONObject().apply {
        put("activeTrackSlotIndex", activeTrackSlotIndex.coerceIn(0, 2))
        put("trackSlots", slotsArr)
        put("sfxRecipe", sharedSfxRecipe.toJson())
      }
    }

    fun importAudioForgeJson(obj: JSONObject?) {
      if (obj == null) return
      val defaults = buildDefaultTrackSlots()
      val slotsArr = obj.optJSONArray("trackSlots")
      if (slotsArr != null && slotsArr.length() > 0) {
        val loaded =
          (0 until 3).map { idx ->
            val item = slotsArr.optJSONObject(idx)
            if (item != null) MusicForgeRecipe.fromJson(item) else defaults[idx]
          }
        trackSlots.clear()
        trackSlots.addAll(loaded)
      }
      val selIdx = obj.optInt("activeTrackSlotIndex", 0).coerceIn(0, 2)
      activeTrackSlotIndex = selIdx
      val sfxObj = obj.optJSONObject("sfxRecipe")
      val restoredSfx = SfxForgeRecipe.fromJson(sfxObj)
      sharedSfxRecipe = restoredSfx

      activeInstance?.let { inst ->
        inst.selectTrackSlot(selIdx)
        inst.applySfxRecipe(restoredSfx)
      }
    }

    private fun containsAnyKeyword(lowerText: String, vararg keywords: String): Boolean =
      keywords.any { lowerText.contains(it) }

    private fun midiToHz(midiNote: Int): Double =
      440.0 * 2.0.pow((midiNote - 69) / 12.0)

    private fun midiFromScaleDegree(baseMidi: Int, scaleIntervals: IntArray, degree: Int): Int {
      val len = scaleIntervals.size.coerceAtLeast(1)
      val octaves = Math.floorDiv(degree, len)
      val idx = Math.floorMod(degree, len)
      return (baseMidi + octaves * 12 + scaleIntervals[idx]).coerceIn(24, 96)
    }

    fun buildArchetypeRecipe(
      archetype: MusicSynthArchetype,
      bpm: Int = archetype.defaultBpm,
    ): MusicForgeRecipe {
      val clampedBpm = bpm.coerceIn(60, 180)
      return when (archetype) {
        MusicSynthArchetype.DARK_SYNTHWAVE ->
          MusicForgeRecipe(
            archetype = archetype,
            bpm = clampedBpm,
            rootMidiNote = 38, // D2
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 10), // Natural Minor
            leadWaveform = 0, // DetunedSaw
            arpPattern = 0, // UpDown
            drumsEnabled = true,
            bassDrive = 0.80f,
            brightness = 0.68f,
            customPromptSummary = "${archetype.label} • $clampedBpm BPM",
          )

        MusicSynthArchetype.CYBER_INDUSTRIAL ->
          MusicForgeRecipe(
            archetype = archetype,
            bpm = clampedBpm,
            rootMidiNote = 40, // E2
            scaleIntervals = intArrayOf(0, 1, 3, 5, 7, 8, 10), // Phrygian
            leadWaveform = 0, // DetunedSaw
            arpPattern = 1, // OctaveJump
            drumsEnabled = true,
            bassDrive = 0.98f,
            brightness = 0.80f,
            customPromptSummary = "${archetype.label} • $clampedBpm BPM",
          )

        MusicSynthArchetype.COSMIC_AMBIENT ->
          MusicForgeRecipe(
            archetype = archetype,
            bpm = clampedBpm,
            rootMidiNote = 41, // F2
            scaleIntervals = intArrayOf(0, 2, 4, 6, 7, 9, 11), // Lydian
            leadWaveform = 2, // WarmSinePad
            arpPattern = 3, // SparseAmbient
            drumsEnabled = false,
            bassDrive = 0.52f,
            brightness = 0.48f,
            customPromptSummary = "${archetype.label} • $clampedBpm BPM",
          )

        MusicSynthArchetype.RETRO_CHIPTUNE ->
          MusicForgeRecipe(
            archetype = archetype,
            bpm = clampedBpm,
            rootMidiNote = 45, // A2
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 9, 10), // Dorian Minor
            leadWaveform = 1, // PulseSquare
            arpPattern = 1, // OctaveJump
            drumsEnabled = true,
            bassDrive = 0.76f,
            brightness = 0.88f,
            customPromptSummary = "${archetype.label} • $clampedBpm BPM",
          )

        MusicSynthArchetype.SINGULARITY_OVERDRIVE ->
          MusicForgeRecipe(
            archetype = archetype,
            bpm = clampedBpm,
            rootMidiNote = 38, // D2
            scaleIntervals = intArrayOf(0, 2, 3, 5, 7, 8, 11), // Harmonic Minor
            leadWaveform = 3, // FmBell
            arpPattern = 2, // TripletRoll
            drumsEnabled = true,
            bassDrive = 0.94f,
            brightness = 0.86f,
            customPromptSummary = "${archetype.label} • $clampedBpm BPM",
          )
      }
    }
  }
}

```

### FILE: app/src/main/java/com/example/engine/RiftSpriteBaker.kt
```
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

```

### FILE: app/src/main/java/com/example/engine/RiftVisualForgeState.kt
```
package com.example.engine

import android.content.Context
import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import org.json.JSONObject

enum class ForgeElementLayer(val label: String) {
 WORLD("WORLD"),
 HUD("HUD"),
}

enum class ForgeElementTarget(
 val key: String,
 val title: String,
 val subtitle: String,
 val layer: ForgeElementLayer,
 val presetPrompts: List<Pair<String, String>>,
) {
 SAFE_ZONE_WALL("safe_zone_wall", "Safe Zone Rift Rim", "Circular wall-less Rift rim & sanctuary boundary", ForgeElementLayer.WORLD, listOf(
  "Cyan Horizon" to "Crisp circular cyan Ring-Space Rift rim with luminous containment ticks",
  "Sovereign Gold" to "Imperial gold circular Rift sanctuary rim with warm amber corona",
  "Cryo Horizon" to "Glacial ice-blue circular Rift rim with frost-white horizon shimmer",
  "Crimson Lockdown" to "High-energy crimson circular Rift containment rim with deep obsidian edge",
 )),
 SAFE_ZONE_PAD("safe_zone_pad", "Rift Station", "5x ship-scale metallic Rift Station & Ops holographic ring", ForgeElementLayer.WORLD, listOf(
  "Sovereign Titanium" to "Brushed titanium steel Rift Station docking ring and curved pylons with sky-cyan Ops holo-ring",
  "Solar Gold" to "Gilded bronze-gold Rift Station bastion armor with warm solar-amber Ops holo-ring",
  "Obsidian Bastion" to "Pitch-black obsidian Rift Station armor with electric teal clamps and Ops holo-ring",
 )),
 PLACED_STASIS_BARRIER("placed_stasis_barrier", "Placed Stasis Barrier", "45.0s deployed tethered hard-light forcefield", ForgeElementLayer.WORLD, listOf(
  "Tethered Cyan" to "Tethered electric cyan hard-light forcefield beam with twin emitter nodes",
  "Violet Phase Wall" to "Amethyst phase-locked energy barrier with bright magenta core",
  "Solar Plasma" to "Blazing amber-gold plasma wall with white-hot core filament",
  "Emerald Aegis" to "Bio-emerald tactical shield wall with crisp teal tethers",
 )),
 OBSTACLE_ORBITAL_STATION("obstacle_orbital_station", "Orbital Ring Station", "3D ringed orbital station with lit decks & reactor core", ForgeElementLayer.WORLD, listOf(
  "Obsidian Ring" to "Pitch-black obsidian torus station with lit cyan viewports and reactor hub",
  "Solar Array Hub" to "Titanium orbital station with solar wings and warm amber deck windows",
  "Sovereign Bastion" to "Armored gunmetal citadel ring with gold trim and turquoise core",
  "Deep Void Relay" to "Dark indigo research station with violet energy conduits",
 )),
 OBSTACLE_ASTEROID_STATION("obstacle_asteroid_station", "Asteroid Outpost Base", "Hollowed asteroid mining outpost with lit hangar bay", ForgeElementLayer.WORLD, listOf(
  "Mining Outpost" to "Craggy dark basalt asteroid fused with recessed cyan-lit hangar bay",
  "Smuggler Dock" to "Hollowed obsidian rock base with amber landing lights and radar dish",
  "Cryo Research" to "Frost-rimmed glacier asteroid outpost with bright sky-blue bay",
  "Foundry Core" to "Volcanic dark iron asteroid station with molten orange reactor vents",
 )),
 OBSTACLE_SPACE_ASTEROID("obstacle_space_asteroid", "Space Basalt Asteroid", "Multi-faceted craggy basalt & obsidian space rock", ForgeElementLayer.WORLD, listOf(
  "Obsidian Monolith" to "Faceted pitch-black obsidian asteroid with glowing teal mineral veins",
  "Cratered Basalt" to "Weathered dark slate space rock with deep craters and sunlit rim",
  "Amethyst Geode" to "Fractured dark asteroid exposing luminous violet Rift crystal seams",
  "Magma Fissure" to "Charred volcanic asteroid with glowing crimson-amber magma cracks",
 )),
 OBSTACLE_FLOATING_DEBRIS("obstacle_floating_debris", "Derelict Hull Debris", "Drifting armored reactor pylon & sheared hull plate", ForgeElementLayer.WORLD, listOf(
  "Reactor Pylon" to "Obsidian reactor pylon wreckage with pulsing cyan conduit core",
  "Dreadnought Plate" to "Sheared gunmetal battleship armor girder with amber warning nodes",
  "Rift Conduit" to "Shattered violet phase-gate strut with glowing magenta arc",
  "Cryo Bulkhead" to "Frosted titanium hull rib with pale ice-blue specular edge",
 )),
 ARENA_PERIMETER_RING("arena_perimeter_ring", "Playfield Rift Storm Wall", "Rippling outer Rift clouds, mist & proximity lightning", ForgeElementLayer.WORLD, listOf(
  "Cyan Storm Cloud" to "Billowing electric-cyan Rift storm cloud wall with inward plasma mist and arc lightning",
  "Crimson Tempest" to "High-voltage crimson Rift storm cloud boundary with branching rose lightning",
  "Violet Horizon" to "Deep amethyst Ring-Space storm wall with indigo mist and electric arcs",
  "Gold Sovereign" to "Solar-gold Rift storm cloud perimeter with crisp white lightning filaments",
 )),
 BACKGROUND_NEBULA("background_nebula", "Deep-Space Nebula & Stars", "Parallax starfield, cosmic dust & volumetric nebula", ForgeElementLayer.WORLD, listOf(
  "Abyssal Cyan" to "Deep pitch-black void with subtle cyan and indigo nebula clouds",
  "Crimson Forge" to "Dark obsidian cosmos with distant crimson and violet star-forming dust",
  "Pure Pitch Void" to "Ultra-clean pitch-black competitive starfield with minimal nebula haze",
  "Emerald Drift" to "Deep-space teal and emerald cosmic aurora with crisp starlight",
 )),
 RIFT_PLASMA("rift_plasma", "Plasma Rift", "Crimson thermal burn vortex anomaly", ForgeElementLayer.WORLD, listOf(
  "Crimson Solar" to "Swirling crimson and magenta plasma vortex with white-hot core",
  "Blue Supergiant" to "White-hot cobalt-cyan stellar plasma vortex with radiant flare",
  "Molten Gold" to "Blazing solar-gold and orange fusion vortex with intense corona",
  "Venom Plasma" to "Corrosive acid-emerald and lime thermal plasma swirl",
 )),
 RIFT_REPULSOR("rift_repulsor", "Repulsor Rift", "Shockwave outward-push field anomaly", ForgeElementLayer.WORLD, listOf(
  "Sky Shockwave" to "Bright sky-cyan outward shockwave vortex with crisp white core",
  "Emerald Pulse" to "Kinetic emerald-teal repulsor vortex with concentric pulse rings",
  "Amber Kinetic" to "High-impulse amber-gold shockwave field with radiant rim",
  "Frost Gale" to "Crystalline ice-blue repulsor anomaly with diamond-white center",
 )),
 RIFT_GRAVITY("rift_gravity", "Gravity Rift", "Inward event-horizon singularity vortex", ForgeElementLayer.WORLD, listOf(
  "Violet Singularity" to "Deep amethyst and indigo inward spiral around pitch-black void core",
  "Golden Gargantua" to "Relativistic amber-gold accretion disk around dark event horizon",
  "Crimson Collapse" to "Collapsed crimson star singularity with dark void center",
  "Abyssal Teal" to "Cold deep-sea cyan accretion spiral around pitch-black core",
 )),
 RIFT_PHASE_PAIR("rift_phase_pair", "Paired Phase Rifts", "Linked Phase Rift A & B instant warp rifts", ForgeElementLayer.WORLD, listOf(
  "Teal & Violet" to "Paired teal-cyan and violet Phase Rifts with dark warp singularity",
  "Gold & Azure" to "Paired sovereign gold and electric blue Phase Rifts with twin rings",
  "Emerald & Magenta" to "High-contrast emerald and neon magenta linked Phase Rifts",
  "Ice & Obsidian" to "Crisp glacier-white and cyan Phase Rifts with razor ticks",
 )),
 SUPPLY_CRATE("supply_crate", "Supply Crate", "Floating 3D octagonal tactical pickup pod", ForgeElementLayer.WORLD, listOf(
  "Tactical Pod" to "Dark metallic octagonal supply pod with glowing cyan-emerald rim",
  "Sovereign Vault" to "Gilded obsidian loot pod with radiant gold bevels",
  "Holo Prism" to "Translucent crystalline supply cube with neon teal core",
  "Heavy Ordnance" to "Armored gunmetal ammo crate with bright amber beacon",
 )),
 PROJECTILE_PRIMARY_BOLT("projectile_primary_bolt", "Primary Plasma Bolt", "Main weapon laser bolts, railgun slugs & tracers", ForgeElementLayer.WORLD, listOf(
  "Crisp Plasma" to "High-contrast cyan-white plasma bolts with tight radiant halo",
  "Overcharged Rail" to "Thick blazing electric-teal lance bolts with intense bloom",
  "Solar Tracer" to "Golden-amber superheated bolts with bright white core",
  "Razor Minimal" to "Ultra-crisp needle laser bolts with subtle tournament glow",
 )),
 PROJECTILE_PROXIMITY_MINE("projectile_proximity_mine", "Proximity Mine & Bomb", "Armed proximity mines, siege warheads & trigger ring", ForgeElementLayer.WORLD, listOf(
  "Obsidian Spike" to "Spiked obsidian naval mine with pulsing crimson-amber fuse ring",
  "Plasma Sphere" to "Glowing violet-magenta gravimetric warhead with crisp danger ring",
  "Cryo Charge" to "Faceted ice-cyan stasis bomb with bright sky-blue sensor ring",
  "Stealth Mine" to "Low-profile gunmetal tactical mine with sharp red strobe core",
 )),
 ECLIPSE_STASIS_BUBBLE("eclipse_stasis_bubble", "Eclipse Stasis", "Two-way 275px Stasis containment field (6.0s)", ForgeElementLayer.WORLD, listOf(
  "Amethyst Stasis" to "Two-way magenta-violet gravimetric Stasis field with cyan inner horizon",
  "Cryo Stasis" to "Translucent glacier-cyan Stasis containment field with white hex rim",
  "Solar Quarantine" to "Golden-amber hard-light Stasis containment field with crisp edge",
  "Void Horizon" to "Deep indigo void Stasis horizon with electric violet boundary ring",
 )),
 FLUX_CORE_ORB("flux_core_orb", "Volatile Flux Core", "Golden singularity orb & carrier crown aura", ForgeElementLayer.WORLD, listOf(
  "Sovereign Gold" to "Pulsing golden singularity orb with radiant solar corona",
  "Supernova Cyan" to "Blazing diamond-cyan reactor core with electric white arcs",
  "Crimson Nova" to "Unstable crimson-gold fusion core with fiery shockwave",
  "Royal Amethyst" to "Luminous violet-gold crown singularity with intense halo",
 )),
 STASIS_BRIG_JAIL("stasis_brig_jail", "Stasis Brig Jail & Core", "Team brig containment ring & 8,000 Flux reactor core", ForgeElementLayer.WORLD, listOf(
  "Hard-Light Brig" to "Circular cyan-crimson team stasis brig with armored 8,000 Flux core",
  "Obsidian Vault" to "Heavy obsidian containment ring with blazing gold reactor heart",
  "Violet Lockdown" to "High-energy amethyst prison dome with pulsing teal generator",
  "Glacier Cell" to "Frost-blue cryo containment ring with crystalline core",
 )),
 SHIP_AURA_LABELS("ship_aura_labels", "Ship Flux Ring & Nametags", "In-world ship Flux arc, Rift Leader crown & callsign plates", ForgeElementLayer.WORLD, listOf(
  "Tactical Clean" to "Crisp cyan-emerald ship Flux arc with high-contrast callsign readout",
  "Tournament Bold" to "Thick luminous Flux ring with bright gold Rift Leader crown accents",
  "Minimal Pro" to "Sleek thin Flux ring and compact low-glare callsign plates",
  "Neon Cyber" to "Vibrant electric-teal Flux gauge with glowing violet trim",
 )),
 HUD_TOP_BAR("hud_top_bar", "Top Status & Mode Bar", "Match mode pill, score readout & Rift Control bar", ForgeElementLayer.HUD, listOf(
  "Obsidian Glass" to "Sleek obsidian glass top status pill with crisp cyan border",
  "Sovereign Gold" to "Dark command header pill with regal gold trim and warm glow",
  "Minimal Ghost" to "Ultra-translucent low-profile status bar with hairline teal rim",
  "Violet Tactics" to "Deep space-indigo header bar with glowing amethyst edge",
 )),
 HUD_NEXUS_BUTTON("hud_nexus_button", "Rift Hub Button", "Top-left Rift Hub & Overwatch launcher button", ForgeElementLayer.HUD, listOf(
  "Cyan Command" to "Beveled obsidian Rift Hub button with electric-cyan emblem glow",
  "Gold Crest" to "Armored command button with sovereign gold border and bright core",
  "Violet Singularity" to "Rift-violet Overwatch launcher with glowing magenta trim",
  "Stealth Slate" to "Compact dark titanium button with subtle sky-blue rim",
 )),
 HUD_MINIMAP_CONSOLE("hud_minimap_console", "Circular Radar & Telemetry", "1:1 circular minimap, Flux readout & Conduit Rank bar", ForgeElementLayer.HUD, listOf(
  "Tactical Cyan" to "1:1 circular obsidian radar scope with crisp cyan sweep ring",
  "Emerald Sonar" to "Deep-space tactical radar with emerald-teal grid and crisp rim",
  "Imperial Gold" to "Obsidian command radar framed in burnished gold with cyan core",
  "Translucent HUD" to "Lightweight low-opacity radar scope for maximum arena visibility",
 )),
 HUD_BUFF_STRIP("hud_buff_strip", "Active Buff Strip", "Held Special Buff & Overcharge stack display", ForgeElementLayer.HUD, listOf(
  "Hex Tactical" to "Obsidian buff strip with glowing cyan-teal slot frames",
  "Gold Overcharge" to "High-contrast buff strip with amber-gold upgrade borders",
  "Violet Foundry" to "Sleek indigo buff bar with amethyst slot highlights",
  "Compact Ghost" to "Minimal translucent buff strip with crisp thin outlines",
 )),
 HUD_KILL_FEED("hud_kill_feed", "Tactical Kill Feed", "Top-right elimination & Resonance payout log", ForgeElementLayer.HUD, listOf(
  "Clean Obsidian" to "Crisp dark obsidian kill cards with cyan and crimson accents",
  "Solar Gold" to "Elimination feed highlighted with warm solar-gold Resonance trim",
  "Ghost Feed" to "Ultra-light translucent kill log pills with zero visual clutter",
  "Cyber Violet" to "Sharp neon-violet bordered combat log entries",
 )),
 HUD_LEFT_STICK("hud_left_stick", "Left Thruster Stick", "Newtonian flight & afterburner thumbstick ring", ForgeElementLayer.HUD, listOf(
  "Cyan Gimbal" to "Precision cyan thruster gimbal ring with afterburner outer arc",
  "Minimal Ring" to "Subtle low-opacity flight ring with crisp center puck",
  "Amber Thruster" to "High-visibility amber-gold flight stick with bright core",
  "Emerald Vector" to "Bio-teal vector flight ring with glowing directional ticks",
 )),
 HUD_FIRE_STICK("hud_fire_stick", "Right Aim & Fire Stick", "360-degree turret aim & primary trigger stick", ForgeElementLayer.HUD, listOf(
  "Crimson Reticle" to "Tactical crimson-cyan weapon aim ring with precision crosshair",
  "Cyan Lance" to "Electric-cyan turret fire ring with glowing white reticle",
  "Gold Ordnance" to "Sovereign gold weapon gimbal with crisp degree marks",
  "Ghost Reticle" to "Translucent pro-grade aim stick with razor-thin ring",
 )),
 HUD_SECONDARY_BTN("hud_secondary_btn", "Secondary Ability Button", "Ship class bomb, cloak, dash or Stasis trigger", ForgeElementLayer.HUD, listOf(
  "Amber Ordnance" to "Beveled obsidian ability button with blazing amber-gold ring",
  "Violet Class" to "Amethyst-trimmed secondary trigger with bright magenta glow",
  "Crimson Strike" to "Heavy crimson warhead trigger button with bold border",
  "Cyan Pulse" to "Sleek electric-cyan ability button with clean cooldown arc",
 )),
 HUD_SPECIAL_BUFF_BTN("hud_special_buff_btn", "Special Buff Trigger", "Crate-equipped tactical weapon activation button", ForgeElementLayer.HUD, listOf(
  "Emerald Crate" to "Vibrant teal-emerald Special Buff button with hexagonal rim",
  "Solar Nova" to "Radiant orange-gold Special Buff trigger with bright halo",
  "Rift Violet" to "Glowing violet Special Buff button with crisp white glyph frame",
  "Minimal Tactician" to "Low-glare dark slate buff trigger with sharp cyan border",
 )),
 HUD_REPEL_BTN("hud_repel_btn", "Repel Shockwave Button", "360-degree defensive Repel pulse button", ForgeElementLayer.HUD, listOf(
  "Shockwave Cyan" to "Concentric electric-cyan Repel shockwave button with bright rim",
  "Aegis Gold" to "Golden defensive shockwave trigger with radiant pulse ring",
  "Violet Push" to "Gravimetric violet Repel button with twin wave rings",
  "Clean Ice" to "Crisp glacier-blue Repel button with subtle translucent fill",
 )),
 HUD_BRAKE_BTN("hud_brake_btn", "Retro-Brake Button", "Manual Newtonian velocity damper button", ForgeElementLayer.HUD, listOf(
  "Titanium Brake" to "Crisp slate-cyan retro-brake damper button with thruster chevrons",
  "Amber Caution" to "High-contrast amber retro-brake button with bold rim",
  "Crimson Stop" to "Sharp crimson velocity anchor button with bright core",
  "Ghost Damper" to "Subtle translucent brake button with clean sky-blue outline",
 )),
 HUD_MULTI_BTN("hud_multi_btn", "Multi-Shot Toggle", "Diverging multi-barrel fire toggle button", ForgeElementLayer.HUD, listOf(
  "Gold Trident" to "Golden triple-beam Multi-Shot toggle with obsidian housing",
  "Cyan Spread" to "Electric-cyan diverging beam button with glowing border",
  "Magenta Volley" to "Neon-magenta multi-barrel toggle with high-contrast rim",
  "Minimal Toggle" to "Compact dark slate Multi-Shot toggle with thin gold trim",
 )),
 HUD_SPECTATOR_BOX("hud_spectator_box", "Teammate Spectator Switcher", "Living ally camera cycling HUD panel", ForgeElementLayer.HUD, listOf(
  "Command Link" to "Obsidian tactical spectator switcher with cyan uplink border",
  "Squad Gold" to "Squadron gold-trimmed ally camera bar with crisp arrows",
  "Violet Feed" to "Deep-indigo spectator telemetry pill with violet glow",
  "Ghost Uplink" to "Low-profile translucent spectator switcher pill",
 )),
 HUD_WARNING_BANNER("hud_warning_banner", "Tactical Alert Banner", "Safe Zone lockout & AFK Flux drain warning pill", ForgeElementLayer.HUD, listOf(
  "Crimson Alert" to "High-contrast obsidian warning pill with pulsing crimson-amber border",
  "Solar Caution" to "Bright amber-gold tactical alert banner with clean dark backing",
  "Cyan Notice" to "Cool electric-cyan status alert pill with crisp rim",
  "Compact Alert" to "Sleek compact warning pill with subtle red edge",
 )),
 CURRENCY_FLUX_ICON("currency_flux_icon", "Swirling Plasma Flux Toroid", "3D tri-arc magnetic fusion Flux coil icon", ForgeElementLayer.HUD, listOf(
  "Canonical Toroid" to "3D swirling cyan-sapphire plasma toroid with counter-rotating magnetic containment arcs",
  "Overcharged Coil" to "Radiant mint-teal tri-arc fusion Flux coil with intense plasma core",
  "Cobalt Vortex" to "Deep royal-blue swirling magnetic Flux toroid with icy plasma filaments",
  "Golden Fusion" to "Solar-gold and cyan hybrid magnetic fusion toroid with bright core",
 )),
 CURRENCY_SHARD_ICON("currency_shard_icon", "Rift Shard Crystal Icon", "3D faceted amethyst Rift Shard spire icon", ForgeElementLayer.HUD, listOf(
  "Amethyst Spire" to "3D faceted amethyst crystal spire emerging from a cyan-violet Rift ring",
  "Rose Quartz" to "Luminous magenta-rose crystal cluster with bright white ridges",
  "Void Sapphire" to "Deep indigo-cyan Rift crystal spire with glowing teal vortex",
  "Sovereign Gem" to "Regal violet-gold crystal shard cluster with intense aura",
 ));

 companion object {
  fun fromKey(rawKey: String?): ForgeElementTarget? {
   if (rawKey.isNullOrBlank()) return null
   val trimmed = rawKey.trim()
   return entries.firstOrNull { it.key.equals(trimmed, ignoreCase = true) || it.name.equals(trimmed, ignoreCase = true) }
  }
 }
}

data class VisualElementRecipe(
 val targetKey: String,
 val primaryHex: String = "#040914",
 val trimHex: String = "#38BDF8",
 val glowHex: String = "#00F5D4",
 val geometryStyle: Int = 0,
 val pixelScale: Float = 1.0f,
 val borderWeight: Float = 1.0f,
 val glowIntensity: Float = 1.0f,
 val surfaceOpacity: Float = 0.90f,
 val rimLightDepth: Float = 0.70f,
 val detailDensity: Float = 0.70f,
 val shaderTurbulence: Float = 0.75f,
 val splatSoftness: Float = 0.68f,
 val splatRadiusMult: Float = 1.0f,
 val splatIntensity: Float = 0.60f,
 val splatAnisotropy: Float = 0.0f,
 val promptUsed: String = "Factory Default",
) {
 val primaryColorInt: Int get() = parseHexColorSafe(primaryHex, 0xFF040914.toInt())
 val trimColorInt: Int get() = parseHexColorSafe(trimHex, 0xFF38BDF8.toInt())
 val glowColorInt: Int get() = parseHexColorSafe(glowHex, 0xFF00F5D4.toInt())

 val isFactoryDefault: Boolean
  get() {
   val target = ForgeElementTarget.fromKey(targetKey) ?: return false
   val def = defaultFor(target)
   return primaryHex.equals(def.primaryHex, ignoreCase = true) &&
    trimHex.equals(def.trimHex, ignoreCase = true) &&
    glowHex.equals(def.glowHex, ignoreCase = true) &&
    geometryStyle == def.geometryStyle &&
    abs(pixelScale - def.pixelScale) < 0.005f &&
    abs(borderWeight - def.borderWeight) < 0.005f &&
    abs(glowIntensity - def.glowIntensity) < 0.005f &&
    abs(surfaceOpacity - def.surfaceOpacity) < 0.005f &&
    abs(rimLightDepth - def.rimLightDepth) < 0.005f &&
    abs(detailDensity - def.detailDensity) < 0.005f &&
    abs(shaderTurbulence - def.shaderTurbulence) < 0.005f &&
    abs(splatSoftness - def.splatSoftness) < 0.005f &&
    abs(splatRadiusMult - def.splatRadiusMult) < 0.005f &&
    abs(splatIntensity - def.splatIntensity) < 0.005f &&
    abs(splatAnisotropy - def.splatAnisotropy) < 0.005f
  }

 fun toJson(): JSONObject = JSONObject().apply {
  put("targetKey", targetKey)
  put("primaryHex", normalizeHexString(primaryHex, "#040914"))
  put("trimHex", normalizeHexString(trimHex, "#38BDF8"))
  put("glowHex", normalizeHexString(glowHex, "#00F5D4"))
  put("geometryStyle", geometryStyle.coerceIn(0, 3))
  put("pixelScale", ((pixelScale.coerceIn(0.50f, 2.00f) * 100f).roundToInt() / 100.0))
  put("borderWeight", ((borderWeight.coerceIn(0.40f, 2.50f) * 100f).roundToInt() / 100.0))
  put("glowIntensity", ((glowIntensity.coerceIn(0.00f, 2.50f) * 100f).roundToInt() / 100.0))
  put("surfaceOpacity", ((surfaceOpacity.coerceIn(0.15f, 1.00f) * 100f).roundToInt() / 100.0))
  put("rimLightDepth", ((rimLightDepth.coerceIn(0.00f, 1.50f) * 100f).roundToInt() / 100.0))
  put("detailDensity", ((detailDensity.coerceIn(0.00f, 1.50f) * 100f).roundToInt() / 100.0))
  put("shaderTurbulence", ((shaderTurbulence.coerceIn(0.00f, 2.00f) * 100f).roundToInt() / 100.0))
  put("splatSoftness", ((splatSoftness.coerceIn(0.10f, 1.80f) * 100f).roundToInt() / 100.0))
  put("splatRadiusMult", ((splatRadiusMult.coerceIn(0.40f, 2.40f) * 100f).roundToInt() / 100.0))
  put("splatIntensity", ((splatIntensity.coerceIn(0.00f, 2.20f) * 100f).roundToInt() / 100.0))
  put("splatAnisotropy", ((splatAnisotropy.coerceIn(-0.75f, 0.75f) * 100f).roundToInt() / 100.0))
  put("promptUsed", promptUsed.take(120))
 }

 companion object {
  fun parseHexColorSafe(hex: String?, fallback: Int): Int {
   if (hex.isNullOrBlank()) return fallback
   val cleaned = if (hex.trim().startsWith("#")) hex.trim() else "#${hex.trim()}"
   return try { Color.parseColor(cleaned) } catch (_: Exception) { fallback }
  }

  fun normalizeHexString(hex: String?, fallback: String): String {
   val parsed = parseHexColorSafe(hex, parseHexColorSafe(fallback, 0xFF38BDF8.toInt()))
   return String.format(Locale.US, "#%02X%02X%02X", Color.red(parsed), Color.green(parsed), Color.blue(parsed))
  }

  fun defaultFor(target: ForgeElementTarget): VisualElementRecipe {
   val k = target.key
   return when (target) {
    ForgeElementTarget.SAFE_ZONE_WALL -> VisualElementRecipe(k, "#040914", "#38BDF8", "#00F5D4", surfaceOpacity = 0.92f, rimLightDepth = 0.75f, detailDensity = 0.70f)
    ForgeElementTarget.SAFE_ZONE_PAD -> VisualElementRecipe(k, "#0F172A", "#38BDF8", "#00F5D4", surfaceOpacity = 0.96f, rimLightDepth = 0.85f, detailDensity = 0.80f)
    ForgeElementTarget.PLACED_STASIS_BARRIER -> VisualElementRecipe(k, "#040914", "#38BDF8", "#00F5D4", surfaceOpacity = 0.94f, rimLightDepth = 0.80f, detailDensity = 0.75f)
    ForgeElementTarget.OBSTACLE_ORBITAL_STATION -> VisualElementRecipe(k, "#040914", "#1E3A5F", "#00F5D4", surfaceOpacity = 0.98f, rimLightDepth = 0.80f, detailDensity = 0.75f)
    ForgeElementTarget.OBSTACLE_ASTEROID_STATION -> VisualElementRecipe(k, "#060D1C", "#38BDF8", "#00F5D4", surfaceOpacity = 0.98f, rimLightDepth = 0.80f, detailDensity = 0.75f)
    ForgeElementTarget.OBSTACLE_SPACE_ASTEROID -> VisualElementRecipe(k, "#040914", "#1E3A5F", "#00F5D4", surfaceOpacity = 0.98f, rimLightDepth = 0.82f, detailDensity = 0.75f)
    ForgeElementTarget.OBSTACLE_FLOATING_DEBRIS -> VisualElementRecipe(k, "#040914", "#38BDF8", "#00F5D4", surfaceOpacity = 0.96f, rimLightDepth = 0.75f, detailDensity = 0.70f)
    ForgeElementTarget.ARENA_PERIMETER_RING -> VisualElementRecipe(k, "#040914", "#38BDF8", "#00F5D4", surfaceOpacity = 0.90f, rimLightDepth = 0.70f, detailDensity = 0.70f)
    ForgeElementTarget.BACKGROUND_NEBULA -> VisualElementRecipe(k, "#02050B", "#0E7490", "#312E81", surfaceOpacity = 0.88f, rimLightDepth = 0.60f, detailDensity = 0.70f)
    ForgeElementTarget.RIFT_PLASMA -> VisualElementRecipe(k, "#EF4444", "#D946EF", "#FFE4E6", surfaceOpacity = 0.95f, rimLightDepth = 0.85f, detailDensity = 0.75f)
    ForgeElementTarget.RIFT_REPULSOR -> VisualElementRecipe(k, "#0369A1", "#0EA5E9", "#7DD3FC", surfaceOpacity = 0.95f, rimLightDepth = 0.85f, detailDensity = 0.75f)
    ForgeElementTarget.RIFT_GRAVITY -> VisualElementRecipe(k, "#A855F7", "#6366F1", "#E9D5FF", surfaceOpacity = 0.95f, rimLightDepth = 0.85f, detailDensity = 0.75f)
    ForgeElementTarget.RIFT_PHASE_PAIR -> VisualElementRecipe(k, "#2DD4BF", "#38BDF8", "#F0FDFA", surfaceOpacity = 0.95f, rimLightDepth = 0.85f, detailDensity = 0.75f)
    ForgeElementTarget.SUPPLY_CRATE -> VisualElementRecipe(k, "#081120", "#10B981", "#00F5D4", surfaceOpacity = 0.94f, rimLightDepth = 0.80f, detailDensity = 0.75f)
    ForgeElementTarget.PROJECTILE_PRIMARY_BOLT -> VisualElementRecipe(k, "#38BDF8", "#E0F2FE", "#00F5D4", surfaceOpacity = 0.96f, rimLightDepth = 0.75f, detailDensity = 0.70f)
    ForgeElementTarget.PROJECTILE_PROXIMITY_MINE -> VisualElementRecipe(k, "#0B1324", "#F59E0B", "#EF4444", surfaceOpacity = 0.95f, rimLightDepth = 0.80f, detailDensity = 0.75f)
    ForgeElementTarget.ECLIPSE_STASIS_BUBBLE -> VisualElementRecipe(k, "#3B0764", "#EC4899", "#00F5D4", surfaceOpacity = 0.78f, rimLightDepth = 0.80f, detailDensity = 0.75f)
    ForgeElementTarget.FLUX_CORE_ORB -> VisualElementRecipe(k, "#F59E0B", "#FACC15", "#FEF08A", surfaceOpacity = 0.98f, rimLightDepth = 0.90f, detailDensity = 0.80f)
    ForgeElementTarget.STASIS_BRIG_JAIL -> VisualElementRecipe(k, "#061020", "#38BDF8", "#EF4444", surfaceOpacity = 0.90f, rimLightDepth = 0.80f, detailDensity = 0.75f)
    ForgeElementTarget.SHIP_AURA_LABELS -> VisualElementRecipe(k, "#06101E", "#38BDF8", "#00F5D4", surfaceOpacity = 0.90f, rimLightDepth = 0.70f, detailDensity = 0.70f)
    ForgeElementTarget.HUD_SECONDARY_BTN -> VisualElementRecipe(k, "#0A1326", "#F59E0B", "#FBBF24", surfaceOpacity = 0.88f)
    ForgeElementTarget.HUD_SPECIAL_BUFF_BTN -> VisualElementRecipe(k, "#081624", "#10B981", "#2DD4BF", surfaceOpacity = 0.88f)
    ForgeElementTarget.HUD_REPEL_BTN -> VisualElementRecipe(k, "#071526", "#00F5D4", "#38BDF8", surfaceOpacity = 0.88f)
    ForgeElementTarget.HUD_MULTI_BTN -> VisualElementRecipe(k, "#0A1424", "#FACC15", "#FDE047", surfaceOpacity = 0.88f)
    ForgeElementTarget.HUD_WARNING_BANNER -> VisualElementRecipe(k, "#160912", "#EF4444", "#F59E0B", surfaceOpacity = 0.92f)
    ForgeElementTarget.CURRENCY_FLUX_ICON -> VisualElementRecipe(k, "#0284C7", "#38BDF8", "#00F5D4", surfaceOpacity = 1.00f, rimLightDepth = 0.85f, detailDensity = 0.75f)
    ForgeElementTarget.CURRENCY_SHARD_ICON -> VisualElementRecipe(k, "#9333EA", "#E879F9", "#00F5D4", surfaceOpacity = 1.00f, rimLightDepth = 0.88f, detailDensity = 0.80f)
    else -> VisualElementRecipe(k, "#071022", "#38BDF8", "#00F5D4", surfaceOpacity = 0.86f, rimLightDepth = 0.70f, detailDensity = 0.70f)
   }
  }

  fun fromJson(obj: JSONObject): VisualElementRecipe {
   val key = obj.optString("targetKey", ForgeElementTarget.SAFE_ZONE_WALL.key)
   val fallbackTarget = ForgeElementTarget.fromKey(key) ?: ForgeElementTarget.SAFE_ZONE_WALL
   val def = defaultFor(fallbackTarget)
   return VisualElementRecipe(
    targetKey = fallbackTarget.key,
    primaryHex = normalizeHexString(obj.optString("primaryHex", def.primaryHex), def.primaryHex),
    trimHex = normalizeHexString(obj.optString("trimHex", def.trimHex), def.trimHex),
    glowHex = normalizeHexString(obj.optString("glowHex", def.glowHex), def.glowHex),
    geometryStyle = obj.optInt("geometryStyle", def.geometryStyle).coerceIn(0, 3),
    pixelScale = obj.optDouble("pixelScale", def.pixelScale.toDouble()).toFloat().coerceIn(0.50f, 2.00f),
    borderWeight = obj.optDouble("borderWeight", def.borderWeight.toDouble()).toFloat().coerceIn(0.40f, 2.50f),
    glowIntensity = obj.optDouble("glowIntensity", def.glowIntensity.toDouble()).toFloat().coerceIn(0.00f, 2.50f),
    surfaceOpacity = obj.optDouble("surfaceOpacity", def.surfaceOpacity.toDouble()).toFloat().coerceIn(0.15f, 1.00f),
    rimLightDepth = obj.optDouble("rimLightDepth", def.rimLightDepth.toDouble()).toFloat().coerceIn(0.00f, 1.50f),
    detailDensity = obj.optDouble("detailDensity", def.detailDensity.toDouble()).toFloat().coerceIn(0.00f, 1.50f),
    shaderTurbulence = obj.optDouble("shaderTurbulence", def.shaderTurbulence.toDouble()).toFloat().coerceIn(0.00f, 2.00f),
    splatSoftness = obj.optDouble("splatSoftness", def.splatSoftness.toDouble()).toFloat().coerceIn(0.10f, 1.80f),
    splatRadiusMult = obj.optDouble("splatRadiusMult", def.splatRadiusMult.toDouble()).toFloat().coerceIn(0.40f, 2.40f),
    splatIntensity = obj.optDouble("splatIntensity", def.splatIntensity.toDouble()).toFloat().coerceIn(0.00f, 2.20f),
    splatAnisotropy = obj.optDouble("splatAnisotropy", def.splatAnisotropy.toDouble()).toFloat().coerceIn(-0.75f, 0.75f),
    promptUsed = obj.optString("promptUsed", def.promptUsed).ifBlank { def.promptUsed }.take(120),
   )
  }

  fun synthesizeFromPrompt(target: ForgeElementTarget, rawPrompt: String, variationSalt: Int = 0): VisualElementRecipe {
   val cleaned = rawPrompt.trim()
   val def = defaultFor(target)
   if (cleaned.isEmpty()) return def
   val lower = cleaned.lowercase(Locale.US)
   val hash = abs((lower + "#$variationSalt#${target.key}").hashCode())
   fun hasAny(vararg words: String): Boolean = words.any { lower.contains(it) }
   val isBrightRiftOrIcon = target in setOf(
    ForgeElementTarget.RIFT_PLASMA, ForgeElementTarget.RIFT_REPULSOR, ForgeElementTarget.RIFT_GRAVITY,
    ForgeElementTarget.RIFT_PHASE_PAIR, ForgeElementTarget.FLUX_CORE_ORB, ForgeElementTarget.PROJECTILE_PRIMARY_BOLT,
    ForgeElementTarget.CURRENCY_FLUX_ICON, ForgeElementTarget.CURRENCY_SHARD_ICON,
   )
   val (primary, trim, glow) = when {
    hasAny("gold", "sovereign", "imperial", "royal", "gilded", "amber", "solar", "sun") ->
     if (isBrightRiftOrIcon) Triple("#F59E0B", "#FACC15", "#FEF08A") else Triple("#120D05", "#FACC15", "#F59E0B")
    hasAny("crimson", "red", "blood", "magma", "lava", "volcanic", "molten", "hazard", "alert") ->
     if (isBrightRiftOrIcon) Triple("#EF4444", "#F97316", "#FFE4E6") else Triple("#14060A", "#EF4444", "#FB7185")
    hasAny("violet", "amethyst", "purple", "magenta", "phase", "void", "quantum", "singularity") ->
     if (isBrightRiftOrIcon) Triple("#A855F7", "#EC4899", "#F5D0FE") else Triple("#0B0618", "#A855F7", "#E879F9")
    hasAny("emerald", "green", "bio", "venom", "acid", "jade", "sonar") ->
     if (isBrightRiftOrIcon) Triple("#10B981", "#2DD4BF", "#D1FAE5") else Triple("#041410", "#10B981", "#00F5D4")
    hasAny("ice", "cryo", "glacier", "frost", "arctic", "diamond", "cobalt", "sapphire") ->
     if (isBrightRiftOrIcon) Triple("#0284C7", "#7DD3FC", "#F0F9FF") else Triple("#051122", "#7DD3FC", "#E0F2FE")
    hasAny("titanium", "gunmetal", "steel", "iron", "chrome", "basalt", "rock", "crater", "slate") ->
     if (isBrightRiftOrIcon) Triple("#475569", "#94A3B8", "#38BDF8") else Triple("#0B121E", "#64748B", "#38BDF8")
    hasAny("rose", "pink", "coral", "neon") ->
     if (isBrightRiftOrIcon) Triple("#EC4899", "#38BDF8", "#FCE7F3") else Triple("#140716", "#EC4899", "#00F5D4")
    hasAny("obsidian", "pitch", "black", "stealth", "ghost", "dark") ->
     if (isBrightRiftOrIcon) Triple("#0E7490", "#38BDF8", "#00F5D4") else Triple("#030710", "#1E3A5F", "#00F5D4")
    hasAny("cyan", "teal", "hard-light", "hardlight", "laser", "turquoise", "electric") ->
     if (isBrightRiftOrIcon) Triple("#00F5D4", "#38BDF8", "#E0F2FE") else Triple("#040914", "#38BDF8", "#00F5D4")
    else -> {
     val palettes = if (isBrightRiftOrIcon) arrayOf(
      Triple("#00F5D4", "#38BDF8", "#E0F2FE"), Triple("#A855F7", "#38BDF8", "#F5D0FE"),
      Triple("#F59E0B", "#FACC15", "#FEF08A"), Triple("#EF4444", "#D946EF", "#FFE4E6"),
     ) else arrayOf(
      Triple("#040914", "#38BDF8", "#00F5D4"), Triple("#090D1C", "#A855F7", "#00F5D4"),
      Triple("#0F0C06", "#F59E0B", "#38BDF8"), Triple("#051314", "#10B981", "#38BDF8"),
     )
     palettes[hash % palettes.size]
    }
   }
   val style = when {
    hasAny("solar", "wing", "array", "kite", "trident", "crystal", "geode") -> 1
    hasAny("crater", "boulder", "round", "octagon", "bastion", "sphere", "dome") -> 2
    hasAny("hollow", "minimal", "razor", "thin", "diamond", "frame", "lattice") -> 3
    variationSalt > 0 -> hash % 4
    else -> def.geometryStyle
   }
   val scale = when {
    hasAny("giant", "massive", "huge", "large") -> 1.25f
    hasAny("compact", "small", "tiny", "micro") -> 0.84f
    else -> def.pixelScale
   }
   val border = when {
    hasAny("thick", "heavy", "bold", "fortress", "armored", "bastion") -> 1.45f
    hasAny("thin", "razor", "hairline", "minimal", "sleek", "subtle") -> 0.68f
    else -> def.borderWeight
   }
   val glowAmt = when {
    hasAny("blazing", "intense", "radiant", "overcharged", "supernova", "neon", "bright") -> 1.65f
    hasAny("matte", "muted", "stealth", "low-glare", "minimal", "pure pitch") -> 0.42f
    else -> def.glowIntensity
   }
   val opacity = when {
    hasAny("ghost", "translucent", "transparent", "glass", "holo", "lightweight") -> 0.52f
    hasAny("solid", "opaque", "armored", "heavy", "obsidian") -> 0.96f
    else -> def.surfaceOpacity
   }
   val rimDepth = when {
    hasAny("3d", "bevel", "faceted", "craggy", "deep", "sculpted", "sunlit") -> 1.15f
    hasAny("flat", "clean", "minimal") -> 0.45f
    else -> def.rimLightDepth
   }
   val density = when {
    hasAny("ornate", "detailed", "intricate", "complex", "cratered", "lit", "windows", "conduits") -> 1.20f
    hasAny("clean", "minimal", "smooth", "pure", "simple") -> 0.38f
    else -> def.detailDensity
   }
   val turbulence = when {
    hasAny("storm", "tempest", "swirl", "chaotic", "turbulent", "arc", "lightning", "unstable", "vortex") -> 1.45f
    hasAny("calm", "still", "smooth", "minimal", "pure", "laminar") -> 0.28f
    variationSalt > 0 -> 0.45f + ((hash % 110) / 100f)
    else -> def.shaderTurbulence
   }
   val splatSoft = when {
    hasAny("gaussian", "splat", "nebula", "cloud", "diffuse", "halo", "vapor") -> 0.88f
    hasAny("crisp", "sharp", "razor", "hard", "faceted", "edge") -> 0.24f
    else -> def.splatSoftness
   }
   val splatRad = when {
    hasAny("corona", "giant", "supernova", "wide", "bloom", "aura") -> 1.55f
    hasAny("tight", "compact", "focused", "narrow") -> 0.78f
    else -> def.splatRadiusMult
   }
   val splatGain = when {
    hasAny("radiant", "blazing", "intense", "corona", "bloom", "splat") -> 1.25f
    hasAny("stealth", "dark", "obsidian", "muted") -> 0.35f
    else -> def.splatIntensity
   }
   val splatAniso = when {
    hasAny("streak", "flare", "anisotropic", "beam", "blade") -> 0.42f
    hasAny("vertical", "pillar", "spire") -> -0.36f
    else -> def.splatAnisotropy
   }
   return VisualElementRecipe(
    targetKey = target.key, primaryHex = primary, trimHex = trim, glowHex = glow, geometryStyle = style,
    pixelScale = scale.coerceIn(0.50f, 2.00f), borderWeight = border.coerceIn(0.40f, 2.50f),
    glowIntensity = glowAmt.coerceIn(0.00f, 2.50f), surfaceOpacity = opacity.coerceIn(0.15f, 1.00f),
    rimLightDepth = rimDepth.coerceIn(0.00f, 1.50f), detailDensity = density.coerceIn(0.00f, 1.50f),
    shaderTurbulence = turbulence.coerceIn(0.00f, 2.00f),
    splatSoftness = splatSoft.coerceIn(0.00f, 1.00f),
    splatRadiusMult = splatRad.coerceIn(0.50f, 2.20f),
    splatIntensity = splatGain.coerceIn(0.00f, 2.00f),
    splatAnisotropy = splatAniso.coerceIn(-0.65f, 0.65f),
    promptUsed = cleaned.take(120),
   )
  }
 }
}

data class SyndicateCrestRecipe(
 val shieldShape: Int = 0,
 val emblemGlyph: Int = 0,
 val primaryHex: String = "#0B1528",
 val trimHex: String = "#FACC15",
 val glowHex: String = "#00F5D4",
 val promptUsed: String = "Sovereign Gold & Cyan Aegis",
) {
 val primaryColorInt: Int get() = VisualElementRecipe.parseHexColorSafe(primaryHex, 0xFF0B1528.toInt())
 val trimColorInt: Int get() = VisualElementRecipe.parseHexColorSafe(trimHex, 0xFFFACC15.toInt())
 val glowColorInt: Int get() = VisualElementRecipe.parseHexColorSafe(glowHex, 0xFF00F5D4.toInt())

 val shieldShapeLabel: String
  get() = when (shieldShape.coerceIn(0, 3)) {
   1 -> "Chevron Kite"; 2 -> "Octagon Bastion"; 3 -> "Diamond Sovereign"; else -> "Hexagon Aegis"
  }

 val emblemGlyphLabel: String
  get() = when (emblemGlyph.coerceIn(0, 5)) {
   1 -> "Twin Blades"; 2 -> "Crown Spire"; 3 -> "Vortex Eye"; 4 -> "Winged Falcon"; 5 -> "Tactician Visor"; else -> "Rift Singularity"
  }

 fun toJson(): JSONObject = JSONObject().apply {
  put("shieldShape", shieldShape.coerceIn(0, 3))
  put("emblemGlyph", emblemGlyph.coerceIn(0, 5))
  put("primaryHex", VisualElementRecipe.normalizeHexString(primaryHex, "#0B1528"))
  put("trimHex", VisualElementRecipe.normalizeHexString(trimHex, "#FACC15"))
  put("glowHex", VisualElementRecipe.normalizeHexString(glowHex, "#00F5D4"))
  put("promptUsed", promptUsed.take(120))
 }

 companion object {
  fun fromJson(obj: JSONObject?): SyndicateCrestRecipe {
   if (obj == null) return SyndicateCrestRecipe()
   return SyndicateCrestRecipe(
    shieldShape = obj.optInt("shieldShape", 0).coerceIn(0, 3),
    emblemGlyph = obj.optInt("emblemGlyph", 0).coerceIn(0, 5),
    primaryHex = VisualElementRecipe.normalizeHexString(obj.optString("primaryHex", "#0B1528"), "#0B1528"),
    trimHex = VisualElementRecipe.normalizeHexString(obj.optString("trimHex", "#FACC15"), "#FACC15"),
    glowHex = VisualElementRecipe.normalizeHexString(obj.optString("glowHex", "#00F5D4"), "#00F5D4"),
    promptUsed = obj.optString("promptUsed", "Sovereign Gold & Cyan Aegis").ifBlank { "Sovereign Gold & Cyan Aegis" }.take(120),
   )
  }

  fun synthesizeFromPrompt(rawPrompt: String, variationSalt: Int = 0): SyndicateCrestRecipe {
   val cleaned = rawPrompt.trim()
   if (cleaned.isEmpty()) return SyndicateCrestRecipe()
   val lower = cleaned.lowercase(Locale.US)
   val hash = abs((lower + "#$variationSalt").hashCode())
   fun hasAny(vararg w: String): Boolean = w.any { lower.contains(it) }
   val shape = when {
    hasAny("kite", "chevron", "shield", "knight", "herald") -> 1
    hasAny("octagon", "bastion", "fortress", "heavy", "iron") -> 2
    hasAny("diamond", "prism", "rhombus", "crystal") -> 3
    hasAny("hex", "aegis", "hive") -> 0
    else -> hash % 4
   }
   val glyph = when {
    hasAny("blade", "sword", "dagger", "sabre", "duel", "fang") -> 1
    hasAny("crown", "king", "sovereign", "royal", "empire", "monarch") -> 2
    hasAny("vortex", "eye", "rift", "singularity", "black hole", "abyss") -> 3
    hasAny("wing", "falcon", "hawk", "eagle", "valkyrie", "phoenix", "bird") -> 4
    hasAny("skull", "visor", "phantom", "reaper", "ghost", "helm") -> 5
    hasAny("star", "nova", "astral", "sun") -> 0
    else -> (hash / 5) % 6
   }
   val (primary, trim, glow) = when {
    hasAny("crimson", "blood", "red", "war", "wrath") -> Triple("#1A070C", "#EF4444", "#F59E0B")
    hasAny("violet", "amethyst", "void", "purple", "eclipse") -> Triple("#0F0722", "#E879F9", "#00F5D4")
    hasAny("emerald", "venom", "jade", "green", "viper") -> Triple("#051914", "#10B981", "#00F5D4")
    hasAny("ice", "frost", "glacier", "cyan", "arctic") -> Triple("#061528", "#38BDF8", "#E0F2FE")
    hasAny("obsidian", "black", "shadow", "stealth") -> Triple("#040812", "#94A3B8", "#00F5D4")
    else -> Triple("#0B1528", "#FACC15", "#00F5D4")
   }
   return SyndicateCrestRecipe(shape, glyph, primary, trim, glow, cleaned.take(120))
  }
 }
}

object RiftVisualForgeState {
 const val SHOW_DEV_FORGE: Boolean = true
 private const val MAX_UNDO_PER_TARGET = 24

 var visualRevision by mutableIntStateOf(0)
 var pointLightEnabled by mutableStateOf(true)
 var pointLightTestOrbWorldPos by mutableStateOf<Offset?>(null)
 var dynamicLightIntensity by mutableFloatStateOf(1.0f)
 var projectileLightRadius by mutableFloatStateOf(1.0f)
 var ambientSpaceDarkness by mutableFloatStateOf(0.0f)
 var gaussianSplatMasterGain by mutableFloatStateOf(1.0f)
 var activeSyndicateCrestRecipe by mutableStateOf(SyndicateCrestRecipe())
 val activeRecipes = mutableStateMapOf<String, VisualElementRecipe>()

 private data class TargetUndoSnapshot(
  val recipe: VisualElementRecipe,
  val calibrationValues: Map<String, Float>,
  val hudOffset: Offset?,
 )

 private val undoStacks = mutableMapOf<String, ArrayDeque<TargetUndoSnapshot>>()

 init {
  for (target in ForgeElementTarget.entries) {
   activeRecipes[target.key] = VisualElementRecipe.defaultFor(target)
  }
 }

 fun getRecipe(target: ForgeElementTarget): VisualElementRecipe =
  activeRecipes[target.key] ?: VisualElementRecipe.defaultFor(target).also { activeRecipes[target.key] = it }

 fun getRecipeByKey(targetKey: String): VisualElementRecipe =
  getRecipe(ForgeElementTarget.fromKey(targetKey) ?: ForgeElementTarget.SAFE_ZONE_WALL)

 fun updateRecipe(target: ForgeElementTarget, recipe: VisualElementRecipe, recordUndo: Boolean = true, context: Context? = null) {
  if (recordUndo) pushUndoSnapshotForTarget(target)
  activeRecipes[target.key] = recipe.copy(targetKey = target.key)
  RiftSpriteBaker.invalidateVisualTarget(target)
  if (context != null) RiftCalibrationState.savePersistedLayout(context)
  visualRevision++
 }

 fun reforgeTargetFromPrompt(target: ForgeElementTarget, prompt: String, variationSalt: Int = 0, recordUndo: Boolean = true, context: Context? = null): VisualElementRecipe {
  val synthesized = VisualElementRecipe.synthesizeFromPrompt(target, prompt, variationSalt)
  updateRecipe(target, synthesized, recordUndo = recordUndo, context = context)
  return synthesized
 }

 fun updateSyndicateCrest(recipe: SyndicateCrestRecipe, context: Context? = null) {
  activeSyndicateCrestRecipe = recipe
  if (context != null) RiftCalibrationState.savePersistedLayout(context)
  visualRevision++
 }

 fun reforgeSyndicateCrestFromPrompt(prompt: String, variationSalt: Int = 0, context: Context? = null): SyndicateCrestRecipe {
  val forged = SyndicateCrestRecipe.synthesizeFromPrompt(prompt, variationSalt)
  activeSyndicateCrestRecipe = forged
  if (context != null) RiftCalibrationState.savePersistedLayout(context)
  visualRevision++
  return forged
 }

 fun getHudOffsetForTarget(target: ForgeElementTarget): Offset? = when (target) {
  ForgeElementTarget.HUD_TOP_BAR -> RiftCalibrationState.topBarOffset
  ForgeElementTarget.HUD_NEXUS_BUTTON -> RiftCalibrationState.nexusBtnOffset
  ForgeElementTarget.HUD_MINIMAP_CONSOLE -> RiftCalibrationState.bottomConsoleOffset
  ForgeElementTarget.HUD_BUFF_STRIP -> RiftCalibrationState.buffBarOffset
  ForgeElementTarget.HUD_KILL_FEED -> RiftCalibrationState.killLogOffset
  ForgeElementTarget.HUD_LEFT_STICK -> RiftCalibrationState.leftStickOffset
  ForgeElementTarget.HUD_FIRE_STICK -> RiftCalibrationState.fireStickOffset
  ForgeElementTarget.HUD_SECONDARY_BTN -> RiftCalibrationState.bombBtnOffset
  ForgeElementTarget.HUD_SPECIAL_BUFF_BTN -> RiftCalibrationState.burstBtnOffset
  ForgeElementTarget.HUD_REPEL_BTN -> RiftCalibrationState.repelBtnOffset
  ForgeElementTarget.HUD_BRAKE_BTN -> RiftCalibrationState.brakeBtnOffset
  ForgeElementTarget.HUD_MULTI_BTN -> RiftCalibrationState.multiBtnOffset
  ForgeElementTarget.HUD_SPECTATOR_BOX -> RiftCalibrationState.spectatorBoxOffset
  ForgeElementTarget.HUD_WARNING_BANNER -> RiftCalibrationState.idleWarningBannerOffset
  else -> null
 }

 fun setHudOffsetForTarget(target: ForgeElementTarget, offset: Offset, recordUndo: Boolean = false) {
  if (recordUndo) pushUndoSnapshotForTarget(target)
  when (target) {
   ForgeElementTarget.HUD_TOP_BAR -> RiftCalibrationState.topBarOffset = offset
   ForgeElementTarget.HUD_NEXUS_BUTTON -> RiftCalibrationState.nexusBtnOffset = offset
   ForgeElementTarget.HUD_MINIMAP_CONSOLE -> RiftCalibrationState.bottomConsoleOffset = offset
   ForgeElementTarget.HUD_BUFF_STRIP -> RiftCalibrationState.buffBarOffset = offset
   ForgeElementTarget.HUD_KILL_FEED -> RiftCalibrationState.killLogOffset = offset
   ForgeElementTarget.HUD_LEFT_STICK -> RiftCalibrationState.leftStickOffset = offset
   ForgeElementTarget.HUD_FIRE_STICK -> RiftCalibrationState.fireStickOffset = offset
   ForgeElementTarget.HUD_SECONDARY_BTN -> RiftCalibrationState.bombBtnOffset = offset
   ForgeElementTarget.HUD_SPECIAL_BUFF_BTN -> RiftCalibrationState.burstBtnOffset = offset
   ForgeElementTarget.HUD_REPEL_BTN -> RiftCalibrationState.repelBtnOffset = offset
   ForgeElementTarget.HUD_BRAKE_BTN -> RiftCalibrationState.brakeBtnOffset = offset
   ForgeElementTarget.HUD_MULTI_BTN -> RiftCalibrationState.multiBtnOffset = offset
   ForgeElementTarget.HUD_SPECTATOR_BOX -> RiftCalibrationState.spectatorBoxOffset = offset
   ForgeElementTarget.HUD_WARNING_BANNER -> RiftCalibrationState.idleWarningBannerOffset = offset
   else -> Unit
  }
  RiftCalibrationState.calibrationRevision++
  visualRevision++
 }

 fun getCalibrationDescriptorsForTarget(target: ForgeElementTarget): List<CalibrationParamDescriptor> {
  val boundKeys: List<String> = when (target) {
   ForgeElementTarget.SAFE_ZONE_WALL -> listOf("safeZoneScale", "safeZoneReentryLockoutTime", "safeZoneRepelForce", "wallElasticity")
   ForgeElementTarget.SAFE_ZONE_PAD -> listOf("safeZoneScale", "safeZoneRechargeMult", "safeZoneIdleLimitSec", "exitPhaseShieldSec")
   ForgeElementTarget.PLACED_STASIS_BARRIER -> listOf("stasisBarrierDuration", "stasisBarrierLength", "wallElasticity")
   ForgeElementTarget.OBSTACLE_ORBITAL_STATION, ForgeElementTarget.OBSTACLE_ASTEROID_STATION,
   ForgeElementTarget.OBSTACLE_SPACE_ASTEROID, ForgeElementTarget.OBSTACLE_FLOATING_DEBRIS,
   ForgeElementTarget.ARENA_PERIMETER_RING -> listOf("wallElasticity")
   ForgeElementTarget.BACKGROUND_NEBULA -> listOf("publicMatchCycleLimitSec", "hitStopDurationSec")
   ForgeElementTarget.RIFT_PLASMA -> listOf("anomalyScale", "riftLifespanSec", "riftPhysicalRadius", "plasmaRiftDamagePct")
   ForgeElementTarget.RIFT_REPULSOR -> listOf("anomalyScale", "riftLifespanSec", "riftPhysicalRadius", "repulsorFieldRadius", "repulsorBaseForce")
   ForgeElementTarget.RIFT_GRAVITY -> listOf("anomalyScale", "riftLifespanSec", "riftPhysicalRadius", "gravityPullRadius", "gravityPullForce", "gravityStopImmunitySec")
   ForgeElementTarget.RIFT_PHASE_PAIR -> listOf("anomalyScale", "riftLifespanSec", "riftPhysicalRadius", "phaseRiftCooldownSec")
   ForgeElementTarget.SUPPLY_CRATE -> listOf("crateScale", "buffCapFfa", "buffRespawnFrequency", "buffBaseRespawnDelay", "cratePickupBounty", "fullChargeCrateBounty")
   ForgeElementTarget.PROJECTILE_PRIMARY_BOLT -> listOf("projectileScale", "aimTelegraphScale", "crateMultiShotAmmo")
   ForgeElementTarget.PROJECTILE_PROXIMITY_MINE -> listOf("projectileScale", "maxMinesPerShip", "proxFuseRadius")
   ForgeElementTarget.ECLIPSE_STASIS_BUBBLE -> listOf("interdictorBubbleRadius", "interdictorBubbleDuration", "interdictorBubbleCooldown")
   ForgeElementTarget.FLUX_CORE_ORB -> listOf("fluxCoreBountyPerSec", "fluxCoreEjectSpeed")
   ForgeElementTarget.STASIS_BRIG_JAIL -> listOf("stasisBrigReactorMaxHp")
   ForgeElementTarget.SHIP_AURA_LABELS -> listOf("shipScale", "labelDistanceOffset", "hvtBountyThreshold", "bountyKillBonusPct")
   ForgeElementTarget.HUD_TOP_BAR -> listOf("topBarScale", "skirmishKillTargetPerRound")
   ForgeElementTarget.HUD_NEXUS_BUTTON -> listOf("topBarScale")
   ForgeElementTarget.HUD_MINIMAP_CONSOLE -> listOf("bottomConsoleScale")
   ForgeElementTarget.HUD_BUFF_STRIP -> listOf("buffBarScale", "overchargeSurgePctPerStack")
   ForgeElementTarget.HUD_KILL_FEED -> listOf("killLogScale", "bountyKillBonusPct")
   ForgeElementTarget.HUD_LEFT_STICK -> listOf("leftStickScale", "gamepadDeadzoneLeft", "afterburnerThrustMult", "afterburnerDrainPerSec")
   ForgeElementTarget.HUD_FIRE_STICK -> listOf("combatArcScale", "aimTelegraphScale", "gamepadDeadzoneRight")
   ForgeElementTarget.HUD_SECONDARY_BTN -> listOf("combatArcScale", "cloakDrainPerSec", "empPulseRadius", "empFluxDrainPct", "empFreezeSec", "phaseDashImpulse")
   ForgeElementTarget.HUD_SPECIAL_BUFF_BTN -> listOf("combatArcScale", "seekerDamage", "seekerSpeed", "novaBoltDamage", "shatterPelletDamage", "hyperSurgeSpeedMult")
   ForgeElementTarget.HUD_REPEL_BTN -> listOf("combatArcScale", "repelCost", "repelRadius", "repelPushForce")
   ForgeElementTarget.HUD_BRAKE_BTN -> listOf("combatArcScale", "retroBrakeDamping")
   ForgeElementTarget.HUD_MULTI_BTN -> listOf("combatArcScale", "crateMultiShotAmmo")
   ForgeElementTarget.HUD_SPECTATOR_BOX -> listOf("respawnDelaySec")
   ForgeElementTarget.HUD_WARNING_BANNER -> listOf("idleWarningBannerScale", "playfieldIdleLimitSec", "playfieldIdleDrainPctPerSec")
   ForgeElementTarget.CURRENCY_FLUX_ICON, ForgeElementTarget.CURRENCY_SHARD_ICON -> listOf("bottomConsoleScale", "topBarScale")
  }
  val byKey = RiftCalibrationState.buildAllParameterDescriptors().associateBy { it.key }
  val lighting = if (target == ForgeElementTarget.BACKGROUND_NEBULA) buildDynamicLightingDescriptors() else emptyList()
  return lighting + boundKeys.mapNotNull { byKey[it] }
 }

 fun buildDynamicLightingDescriptors(): List<CalibrationParamDescriptor> = listOf(
  CalibrationParamDescriptor(
   "forge_dynamicLightIntensity", 0, 0, "Dynamic Point-Light Intensity", "x",
   "Scales real-time radial light cast by plasma bolts, Rifts, and test orbs.",
   0.0f, 2.5f, 0.05f, 2, { dynamicLightIntensity },
   { dynamicLightIntensity = it.coerceIn(0.0f, 2.5f); visualRevision++ },
  ),
  CalibrationParamDescriptor(
   "forge_projectileLightRadius", 0, 0, "Projectile Light Radius", "x",
   "Scales illumination radius around flying bolts, bombs, and Flux Core.",
   0.3f, 2.5f, 0.05f, 2, { projectileLightRadius },
   { projectileLightRadius = it.coerceIn(0.3f, 2.5f); visualRevision++ },
  ),
  CalibrationParamDescriptor(
   "forge_ambientSpaceDarkness", 0, 0, "Ambient Void Contrast", "%",
   "Deepens ambient space darkness so dynamic point lights pop with higher contrast.",
   0.0f, 0.85f, 0.05f, 2, { ambientSpaceDarkness },
   { ambientSpaceDarkness = it.coerceIn(0.0f, 0.85f); visualRevision++ },
  ),
  CalibrationParamDescriptor(
   "forge_gaussianSplatMasterGain", 0, 0, "Gaussian Splat Halo Gain", "x",
   "Scales soft Gaussian splat volumetric corona intensity across 1:1 Star Forge specimens.",
   0.0f, 2.2f, 0.05f, 2, { gaussianSplatMasterGain },
   { gaussianSplatMasterGain = it.coerceIn(0.0f, 2.2f); visualRevision++ },
  ),
 )

 fun getCombatSandboxDescriptors(shipIdFilter: Int = 0): List<CalibrationParamDescriptor> {
  val all = RiftCalibrationState.buildAllParameterDescriptors()
  return if (shipIdFilter in 1..10) {
   all.filter { it.shipIdFilter == shipIdFilter || (it.tabIndex == 1 && it.shipIdFilter == 0) }
  } else {
   buildDynamicLightingDescriptors() + all.filter { it.shipIdFilter == 0 && it.tabIndex in setOf(1, 3, 4, 5, 6, 7) }
  }
 }

 fun pushUndoSnapshotForTarget(target: ForgeElementTarget) {
  val boundDescriptors = getCalibrationDescriptorsForTarget(target).filter { !it.key.startsWith("forge_") }
  val calSnapshot = LinkedHashMap<String, Float>()
  for (desc in boundDescriptors) calSnapshot[desc.key] = desc.getter()
  val snap = TargetUndoSnapshot(getRecipe(target), calSnapshot, getHudOffsetForTarget(target))
  val deque = undoStacks.getOrPut(target.key) { ArrayDeque() }
  if (deque.lastOrNull() == snap) return
  if (deque.size >= MAX_UNDO_PER_TARGET) deque.removeFirst()
  deque.addLast(snap)
  visualRevision++
 }

 fun canUndoTarget(target: ForgeElementTarget): Boolean = undoStacks[target.key]?.isNotEmpty() == true

 fun undoTarget(target: ForgeElementTarget, engine: RiftGameEngine? = null, context: Context? = null): Boolean {
  val deque = undoStacks[target.key] ?: return false
  val snap = deque.removeLastOrNull() ?: return false
  activeRecipes[target.key] = snap.recipe
  val byKey = RiftCalibrationState.buildAllParameterDescriptors().associateBy { it.key }
  for ((k, v) in snap.calibrationValues) byKey[k]?.setter?.invoke(v)
  if (snap.hudOffset != null) setHudOffsetForTarget(target, snap.hudOffset, recordUndo = false)
  RiftSpriteBaker.invalidateVisualTarget(target)
  RiftCalibrationState.applyCalibrationChangesLive(engine, context)
  visualRevision++
  return true
 }

 fun resetTargetToDefault(target: ForgeElementTarget, engine: RiftGameEngine? = null, context: Context? = null) {
  RiftCalibrationState.ensureBaselineCaptured()
  pushUndoSnapshotForTarget(target)
  activeRecipes[target.key] = VisualElementRecipe.defaultFor(target)
  if (target == ForgeElementTarget.BACKGROUND_NEBULA) {
   dynamicLightIntensity = 1.0f
   projectileLightRadius = 1.0f
   ambientSpaceDarkness = 0.0f
   gaussianSplatMasterGain = 1.0f
   pointLightEnabled = true
  }
  val boundDescriptors = getCalibrationDescriptorsForTarget(target).filter { !it.key.startsWith("forge_") }
  for (desc in boundDescriptors) {
   RiftCalibrationState.DEFAULT_GAME_CONFIG[desc.key]?.let { defVal -> desc.setter(defVal) }
  }
  if (getHudOffsetForTarget(target) != null) setHudOffsetForTarget(target, Offset.Zero, recordUndo = false)
  RiftSpriteBaker.invalidateVisualTarget(target)
  RiftCalibrationState.applyCalibrationChangesLive(engine, context)
  visualRevision++
 }

 fun resetAllVisualTargetsToDefault() {
  val hadCustomRecipes = activeRecipes.values.any { !it.isFactoryDefault }
  for (target in ForgeElementTarget.entries) activeRecipes[target.key] = VisualElementRecipe.defaultFor(target)
  pointLightEnabled = true
  pointLightTestOrbWorldPos = null
  dynamicLightIntensity = 1.0f
  projectileLightRadius = 1.0f
  ambientSpaceDarkness = 0.0f
  gaussianSplatMasterGain = 1.0f
  activeSyndicateCrestRecipe = SyndicateCrestRecipe()
  undoStacks.clear()
  if (hadCustomRecipes) {
   RiftSpriteBaker.invalidateAllVisualTargets()
  }
  visualRevision++
 }

 fun toJsonObject(): JSONObject {
  val recipesObj = JSONObject()
  for (target in ForgeElementTarget.entries) {
   val rec = getRecipe(target)
   if (!rec.isFactoryDefault) recipesObj.put(target.key, rec.toJson())
  }
  return JSONObject().apply {
   put("pointLightEnabled", pointLightEnabled)
   put("dynamicLightIntensity", ((dynamicLightIntensity * 100f).roundToInt() / 100.0))
   put("projectileLightRadius", ((projectileLightRadius * 100f).roundToInt() / 100.0))
   put("ambientSpaceDarkness", ((ambientSpaceDarkness * 100f).roundToInt() / 100.0))
   put("gaussianSplatMasterGain", ((gaussianSplatMasterGain * 100f).roundToInt() / 100.0))
   put("recipes", recipesObj)
  }
 }

 fun loadFromJsonObject(obj: JSONObject?) {
  val hadCustomBefore = activeRecipes.values.any { !it.isFactoryDefault }
  var loadedCustomNow = false
  for (target in ForgeElementTarget.entries) activeRecipes[target.key] = VisualElementRecipe.defaultFor(target)
  if (obj != null) {
   pointLightEnabled = obj.optBoolean("pointLightEnabled", true)
   dynamicLightIntensity = obj.optDouble("dynamicLightIntensity", 1.0).toFloat().coerceIn(0.0f, 2.5f)
   projectileLightRadius = obj.optDouble("projectileLightRadius", 1.0).toFloat().coerceIn(0.3f, 2.5f)
   ambientSpaceDarkness = obj.optDouble("ambientSpaceDarkness", 0.0).toFloat().coerceIn(0.0f, 0.85f)
   gaussianSplatMasterGain = obj.optDouble("gaussianSplatMasterGain", 1.0).toFloat().coerceIn(0.0f, 2.2f)
   val recipesObj = obj.optJSONObject("recipes")
   if (recipesObj != null) {
    val keys = recipesObj.keys()
    while (keys.hasNext()) {
     val k = keys.next()
     val target = ForgeElementTarget.fromKey(k) ?: continue
     val recJson = recipesObj.optJSONObject(k) ?: continue
     val loadedRec = VisualElementRecipe.fromJson(recJson).copy(targetKey = target.key)
     activeRecipes[target.key] = loadedRec
     if (!loadedRec.isFactoryDefault) loadedCustomNow = true
    }
   }
  }
  if (hadCustomBefore || loadedCustomNow) {
   RiftSpriteBaker.invalidateAllVisualTargets()
  }
  visualRevision++
 }
}

```

### FILE: app/src/main/java/com/example/engine/ShipSpecs.kt
```
package com.example.engine

import android.graphics.Color
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import org.json.JSONArray
import org.json.JSONObject

/**
 * Full 100-Point Rift Frame budget unlocked immediately for all pilots from 0 Resonance.
 */
@Suppress("UNUSED_PARAMETER")
fun getRiftFramePointBudget(pilotLevel: Int = 1, devOverride: Boolean = false): Int = 100

data class ConduitRankTier(
  val minResonance: Int,
  val maxResonance: Int,
  val title: String,
  val startingBounty: Int,
  val accentColorHex: Long,
)

enum class DailyDirectiveMetric {
  KILLS_EARNED,
  HVT_SHUTDOWNS,
  CRATES_COLLECTED,
  DAMAGE_DEALT,
  BOUNTY_PEAK_IN_LIFE,
  MATCHES_PLAYED,
}

data class DailyConduitDirective(
  val slotIndex: Int,
  val directiveId: String,
  val title: String,
  val subtitle: String,
  val metric: DailyDirectiveMetric,
  val targetValue: Int,
  val progressValue: Int = 0,
  val shardReward: Long,
  val resonanceReward: Int,
  val claimed: Boolean = false,
) {
  val isComplete: Boolean
    get() = progressValue >= targetValue

  val progressFraction: Float
    get() =
      if (targetValue <= 0) 1f
      else (progressValue.toFloat() / targetValue.toFloat()).coerceIn(0f, 1f)
}

data class CosmeticCatalogItem(
  val id: Int,
  val category: String,
  val name: String,
  val summary: String,
  val freeAtLevel: Int,
  val shardCost: Long,
  val accentColorHex: Int,
  val freeAtResonance: Int = 0,
)

data class FrameSlotGateInfo(
  val slotId: String,
  val archetypeTitle: String,
  val freeAtLevel: Int,
  val shardCost: Long,
  val summary: String,
  val freeAtResonance: Int = 0,
)

/**
 * Rift Conduit Live & Peak Resonance Catalog, Daily ❖ Directives Generator, and 3D Cosmetic Foundry.
 * All 10 ships (including modular Rift Frame at full 100-Point parity) are open from 0 Resonance.
 * Zero combat stat boosts are ever sold for currency.
 */
object RiftProgressionCatalog {

  const val ENABLE_COMMERCIAL_PAID_COSMETICS: Boolean = false

  val CONDUIT_RANK_TIERS: List<ConduitRankTier> =
    listOf(
      ConduitRankTier(0, 149, "DRIFT INITIATE", 100, 0xFF38BDF8),
      ConduitRankTier(150, 349, "VANGUARD", 150, 0xFF00F5D4),
      ConduitRankTier(350, 649, "INTERCEPTOR", 225, 0xFF34D399),
      ConduitRankTier(650, 999, "PHANTOM", 300, 0xFFC084FC),
      ConduitRankTier(1000, 1499, "RIFT COMMANDER", 400, 0xFFF59E0B),
      ConduitRankTier(1500, Int.MAX_VALUE, "APEX ARCHON", 500, 0xFFEC4899),
    )

  fun getConduitTierForResonance(liveResonance: Int): ConduitRankTier {
    val clean = liveResonance.coerceAtLeast(0)
    return CONDUIT_RANK_TIERS.firstOrNull { clean in it.minResonance..it.maxResonance }
      ?: CONDUIT_RANK_TIERS.last()
  }

  fun computeStartingBountyForResonance(liveResonance: Int): Int =
    getConduitTierForResonance(liveResonance).startingBounty

  fun getConduitProgressFraction(liveResonance: Int): Float {
    val clean = liveResonance.coerceAtLeast(0)
    val tier = getConduitTierForResonance(clean)
    if (tier.maxResonance == Int.MAX_VALUE) return 1f
    val span = (tier.maxResonance - tier.minResonance + 1).coerceAtLeast(1)
    return ((clean - tier.minResonance).toFloat() / span.toFloat()).coerceIn(0f, 1f)
  }

  fun getNextConduitTierThreshold(liveResonance: Int): Pair<Int, String> {
    val clean = liveResonance.coerceAtLeast(0)
    val nextTier = CONDUIT_RANK_TIERS.firstOrNull { it.minResonance > clean }
    return if (nextTier != null) {
      nextTier.minResonance to nextTier.title
    } else {
      1500 to "APEX ARCHON"
    }
  }

  private data class DirectiveTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val metric: DailyDirectiveMetric,
    val target: Int,
  )

  private val DIRECTIVE_TEMPLATES: List<DirectiveTemplate> =
    listOf(
      DirectiveTemplate(
        id = "elim_pilots_5",
        title = "SECTOR SWEEP",
        subtitle = "Eliminate 5 hostile hulls in any Arena sector.",
        metric = DailyDirectiveMetric.KILLS_EARNED,
        target = 5,
      ),
      DirectiveTemplate(
        id = "crates_collect_6",
        title = "SUPPLY HARVEST",
        subtitle = "Collect 6 Supply Crates in open sector space.",
        metric = DailyDirectiveMetric.CRATES_COLLECTED,
        target = 6,
      ),
      DirectiveTemplate(
        id = "flux_damage_7500",
        title = "PLASMA BARRAGE",
        subtitle = "Deal 7,500 Flux weapon damage to hostile ships.",
        metric = DailyDirectiveMetric.DAMAGE_DEALT,
        target = 7500,
      ),
      DirectiveTemplate(
        id = "hvt_shutdown_1",
        title = "APEX LEADER HUNT",
        subtitle = "Shut down 1 High-Resonance Target (250+ Resonance).",
        metric = DailyDirectiveMetric.HVT_SHUTDOWNS,
        target = 1,
      ),
      DirectiveTemplate(
        id = "bounty_peak_300",
        title = "RESONANCE SURGE",
        subtitle = "Reach 300+ Resonance in a single Arena sortie.",
        metric = DailyDirectiveMetric.BOUNTY_PEAK_IN_LIFE,
        target = 300,
      ),
      DirectiveTemplate(
        id = "matches_complete_2",
        title = "CONVERGENCE DUTY",
        subtitle = "Complete 2 Arena match cycles or Ranked rounds.",
        metric = DailyDirectiveMetric.MATCHES_PLAYED,
        target = 2,
      ),
      DirectiveTemplate(
        id = "elim_pilots_10",
        title = "SQUADRON VANGUARD",
        subtitle = "Eliminate 10 hostile hulls across any mode.",
        metric = DailyDirectiveMetric.KILLS_EARNED,
        target = 10,
      ),
      DirectiveTemplate(
        id = "flux_damage_14000",
        title = "REACTOR BREAKER",
        subtitle = "Inflict 14,000 cumulative Flux weapon damage.",
        metric = DailyDirectiveMetric.DAMAGE_DEALT,
        target = 14000,
      ),
    )

  /**
   * Deterministically generates the 3 Daily Conduit Directives for [utcDay] (100% on-device).
   * Slot rewards: Slot 0 = 8 Shards + 10 Resonance, Slot 1 = 10 Shards + 15 Resonance, Slot 2 = 12 Shards + 20 Resonance (+20 Shards & +25 Resonance Sweep = 50 Shards/day total).
   */
  fun generateDailyDirectivesForDay(
    utcDay: Long,
    slotRerollCounts: IntArray = intArrayOf(0, 0, 0),
  ): List<DailyConduitDirective> {
    val shardRewards = longArrayOf(8L, 10L, 12L)
    val resRewards = intArrayOf(10, 15, 20)
    val usedMetrics = mutableSetOf<DailyDirectiveMetric>()
    val result = ArrayList<DailyConduitDirective>(3)

    for (slot in 0..2) {
      val rerollSalt = slotRerollCounts.getOrElse(slot) { 0 }.coerceAtLeast(0)
      val rawHash = abs((utcDay * 1_103_515_245L + slot * 97_531L + rerollSalt * 31_337L).toInt())
      var chosen = DIRECTIVE_TEMPLATES[rawHash % DIRECTIVE_TEMPLATES.size]
      var probe = 1
      while (chosen.metric in usedMetrics && probe < DIRECTIVE_TEMPLATES.size) {
        chosen = DIRECTIVE_TEMPLATES[(rawHash + probe) % DIRECTIVE_TEMPLATES.size]
        probe++
      }
      usedMetrics.add(chosen.metric)
      result.add(
        DailyConduitDirective(
          slotIndex = slot,
          directiveId = "${chosen.id}_d${utcDay}_r$rerollSalt",
          title = chosen.title,
          subtitle = chosen.subtitle,
          metric = chosen.metric,
          targetValue = chosen.target,
          progressValue = 0,
          shardReward = shardRewards[slot],
          resonanceReward = resRewards[slot],
          claimed = false,
        )
      )
    }
    return result
  }

  fun getRiftFramePointBudget(pilotLevel: Int, devOverride: Boolean = false): Int =
    com.example.engine.getRiftFramePointBudget(pilotLevel, devOverride)

  fun getRankTitleForLevel(level: Int): String {
    val clamped = level.coerceIn(1, 100)
    return when {
      clamped >= 100 -> "APEX ARCHON"
      clamped >= 90 -> "SOVEREIGN ACE"
      clamped >= 70 -> "RIFT COMMANDER"
      clamped >= 50 -> "DREADNOUGHT"
      clamped >= 35 -> "PHANTOM"
      clamped >= 20 -> "INTERCEPTOR"
      clamped >= 10 -> "VANGUARD"
      else -> "CADET"
    }
  }

  fun getNextRankMilestoneInfo(level: Int): Pair<Int, String> {
    val clamped = level.coerceIn(1, 100)
    return when {
      clamped < 10 -> 10 to "VANGUARD"
      clamped < 20 -> 20 to "INTERCEPTOR"
      clamped < 35 -> 35 to "PHANTOM"
      clamped < 50 -> 50 to "DREADNOUGHT"
      clamped < 70 -> 70 to "RIFT COMMANDER"
      clamped < 90 -> 90 to "SOVEREIGN ACE"
      clamped < 100 -> 100 to "APEX ARCHON"
      else -> 100 to "APEX ARCHON"
    }
  }

  fun getShardRewardForLevel(level: Int): Long {
    if (level < 2 || level > 100) return 0L
    val base = 30L
    val milestoneBonus =
      when {
        level == 20 -> 300L
        level % 5 == 0 -> 150L
        else -> 0L
      }
    return base + milestoneBonus
  }

  fun calculateTotalMilestoneShardsUpTo(level: Int): Long {
    val top = level.coerceIn(1, 100)
    if (top < 2) return 0L
    var sum = 0L
    for (lv in 2..top) {
      sum += getShardRewardForLevel(lv)
    }
    return sum
  }

  fun calculateUnclaimedMilestoneShards(highestClaimedLevel: Int, currentLevel: Int): Long {
    val startLv = highestClaimedLevel.coerceAtLeast(1) + 1
    val endLv = currentLevel.coerceIn(1, 100)
    if (startLv > endLv) return 0L
    var sum = 0L
    for (lv in startLv..endLv) {
      sum += getShardRewardForLevel(lv)
    }
    return sum
  }

  val killFinishers: List<CosmeticCatalogItem> =
    listOf(
      CosmeticCatalogItem(
        id = 0,
        category = "KILL_FINISHER",
        name = "Plasma Supernova",
        summary = "Multi-stage cyan-amber reactor detonation with shockwave rings.",
        freeAtLevel = 1,
        shardCost = 0L,
        accentColorHex = 0xFF00E5FF.toInt(),
        freeAtResonance = 0,
      ),
      CosmeticCatalogItem(
        id = 1,
        category = "KILL_FINISHER",
        name = "Gravity Implosion",
        summary = "Collapses target hull inward before a high-velocity singularity snap.",
        freeAtLevel = 15,
        shardCost = 0L,
        accentColorHex = 0xFF818CF8.toInt(),
        freeAtResonance = 200,
      ),
      CosmeticCatalogItem(
        id = 2,
        category = "KILL_FINISHER",
        name = "Solar Crown Nova",
        summary = "Golden coronal flare burst with radiant executioner callcard banner.",
        freeAtLevel = 35,
        shardCost = 0L,
        accentColorHex = 0xFFFFCA28.toInt(),
        freeAtResonance = 550,
      ),
      CosmeticCatalogItem(
        id = 3,
        category = "KILL_FINISHER",
        name = "Void Rift Shatter",
        summary = "Crystalline amethyst rift fracture that splinters space around the wreck.",
        freeAtLevel = 60,
        shardCost = 0L,
        accentColorHex = 0xFFC084FC.toInt(),
        freeAtResonance = 1050,
      ),
      CosmeticCatalogItem(
        id = 4,
        category = "KILL_FINISHER",
        name = "Apex Singularity",
        summary = "Prismatic horizon collapse reserved for Sovereign and Archon aces.",
        freeAtLevel = 85,
        shardCost = 0L,
        accentColorHex = 0xFFF43F5E.toInt(),
        freeAtResonance = 1650,
      ),
      CosmeticCatalogItem(
        id = 5,
        category = "KILL_FINISHER",
        name = "Quantum Prism Collapse",
        summary = "Prismatic quantum collapse finisher owned per ship with Rift Shards.",
        freeAtLevel = 999,
        shardCost = 100L,
        accentColorHex = 0xFFE879F9.toInt(),
        freeAtResonance = 0,
      ),
    )

  private val baseHullTrims: List<CosmeticCatalogItem> =
    listOf(
      CosmeticCatalogItem(
        id = 0,
        category = "HULL_TRIM",
        name = "Standard Foundry",
        summary = "Brushed naval alloy chassis with tactical cyan reactor seams.",
        freeAtLevel = 1,
        shardCost = 0L,
        accentColorHex = 0xFF38BDF8.toInt(),
        freeAtResonance = 0,
      ),
      CosmeticCatalogItem(
        id = 1,
        category = "HULL_TRIM",
        name = "Obsidian Ice-Cyan",
        summary = "Matte obsidian armor plating with cryogenic ice-cyan bevels, owned per ship with Rift Shards.",
        freeAtLevel = 999,
        shardCost = 70L,
        accentColorHex = 0xFF00F5D4.toInt(),
        freeAtResonance = 0,
      ),
      CosmeticCatalogItem(
        id = 2,
        category = "HULL_TRIM",
        name = "Sovereign Solar Gold",
        summary = "Burnished solar-gold armor trim unlocked across all 8 ships while holding 350+ Live Resonance.",
        freeAtLevel = 999,
        shardCost = 0L,
        accentColorHex = 0xFFFACC15.toInt(),
        freeAtResonance = 350,
      ),
      CosmeticCatalogItem(
        id = 3,
        category = "HULL_TRIM",
        name = "Rift Singularity Violet",
        summary = "Deep singularity-violet anodized plating unlocked across all 8 ships while holding 850+ Live Resonance.",
        freeAtLevel = 999,
        shardCost = 0L,
        accentColorHex = 0xFFA855F7.toInt(),
        freeAtResonance = 850,
      ),
      CosmeticCatalogItem(
        id = 4,
        category = "HULL_TRIM",
        name = "Crimson Forge Anodized",
        summary = "High-contrast crimson plasma trim unlocked across all 8 ships while holding 1,400+ Live Resonance.",
        freeAtLevel = 999,
        shardCost = 0L,
        accentColorHex = 0xFFEF4444.toInt(),
        freeAtResonance = 1400,
      ),
    )

  private val commercialHullTrims: List<CosmeticCatalogItem> =
    listOf(
      CosmeticCatalogItem(
        id = 5,
        category = "HULL_TRIM",
        name = "Cryo-Titanium Stealth",
        summary = "Brushed cryo-titanium armor plating with sky-ice phase seams, owned per ship with Rift Shards.",
        freeAtLevel = 999,
        shardCost = 170L,
        accentColorHex = 0xFF38BDF8.toInt(),
        freeAtResonance = 0,
      ),
    )

  val hullTrims: List<CosmeticCatalogItem> =
    if (ENABLE_COMMERCIAL_PAID_COSMETICS) baseHullTrims + commercialHullTrims else baseHullTrims

  val warpSignatures: List<CosmeticCatalogItem> = emptyList()

  val hvtHalos: List<CosmeticCatalogItem> =
    listOf(
      CosmeticCatalogItem(
        id = 0,
        category = "HVT_HALO",
        name = "Tactical Amber Reticle",
        summary = "Classic #1 Rift Leader crown halo when holding top sector Resonance.",
        freeAtLevel = 1,
        shardCost = 0L,
        accentColorHex = 0xFFFACC15.toInt(),
        freeAtResonance = 0,
      ),
      CosmeticCatalogItem(
        id = 1,
        category = "HVT_HALO",
        name = "Sovereign Solar Crown",
        summary = "Rotating twin-ring auric halo with radiant sovereign chevrons.",
        freeAtLevel = 40,
        shardCost = 0L,
        accentColorHex = 0xFFFFD54F.toInt(),
        freeAtResonance = 500,
      ),
      CosmeticCatalogItem(
        id = 2,
        category = "HVT_HALO",
        name = "Void Monarch Orbitals",
        summary = "Orbiting amethyst singularity nodes circling the #1 Resonance leader.",
        freeAtLevel = 65,
        shardCost = 0L,
        accentColorHex = 0xFFA855F7.toInt(),
        freeAtResonance = 1000,
      ),
      CosmeticCatalogItem(
        id = 3,
        category = "HVT_HALO",
        name = "Apex Archon Aegis",
        summary = "Prismatic cyan-crimson apex crown reserved for elite sector champions.",
        freeAtLevel = 95,
        shardCost = 0L,
        accentColorHex = 0xFF00F5D4.toInt(),
        freeAtResonance = 1750,
      ),
      CosmeticCatalogItem(
        id = 4,
        category = "HVT_HALO",
        name = "Vanguard Obsidian Crown",
        summary = "Obsidian-cyan Resonance leader crown halo owned per ship with Rift Shards.",
        freeAtLevel = 999,
        shardCost = 100L,
        accentColorHex = 0xFF38BDF8.toInt(),
        freeAtResonance = 0,
      ),
    )

  val frameSlotGates: List<FrameSlotGateInfo> =
    listOf(
      FrameSlotGateInfo(
        slotId = "Frame A",
        archetypeTitle = "Rail Interceptor (100 Pts)",
        freeAtLevel = 1,
        shardCost = 0L,
        summary = "Open immediately at 0 Resonance with the full 100-Point Parity Budget.",
        freeAtResonance = 0,
      ),
      FrameSlotGateInfo(
        slotId = "Frame B",
        archetypeTitle = "Scatter Brawler (100 Pts)",
        freeAtLevel = 999,
        shardCost = 50L,
        summary = "Permanently unlockable in the Shard Store for 50 Rift Shards.",
        freeAtResonance = 0,
      ),
      FrameSlotGateInfo(
        slotId = "Frame C",
        archetypeTitle = "Bank Specialist (100 Pts)",
        freeAtLevel = 999,
        shardCost = 0L,
        summary = "Active while maintaining 650+ Live Resonance in ranked play.",
        freeAtResonance = 650,
      ),
      FrameSlotGateInfo(
        slotId = "Frame D",
        archetypeTitle = "Stealth Phantom (100 Pts)",
        freeAtLevel = 999,
        shardCost = 0L,
        summary = "Active while maintaining 1,100+ Live Resonance in ranked play.",
        freeAtResonance = 1100,
      ),
      FrameSlotGateInfo(
        slotId = "Frame E",
        archetypeTitle = "Stasis Archon (100 Pts)",
        freeAtLevel = 999,
        shardCost = 0L,
        summary = "Active while maintaining 1,600+ Live Resonance in ranked play.",
        freeAtResonance = 1600,
      ),
    )

  fun isFrameSlotActive(slotId: String, liveResonance: Int, isFrameBPurchased: Boolean): Boolean {
    val norm = CustomShipLoadoutSlot.normalizeSlotId(slotId)
    return when (norm) {
      "Frame A" -> true
      "Frame B" -> isFrameBPurchased
      "Frame C",
      "Frame D",
      "Frame E" -> liveResonance >= getFrameSlotGate(norm).freeAtResonance
      else -> false
    }
  }

  fun isPaidPerShipCosmetic(item: CosmeticCatalogItem): Boolean = item.shardCost > 0L

  fun isRankedCosmeticItem(item: CosmeticCatalogItem): Boolean =
    item.shardCost <= 0L && isRankedCosmeticCategory(item.category)

  fun isRankedCosmeticActive(item: CosmeticCatalogItem, liveResonance: Int): Boolean =
    item.id == 0 || (item.shardCost <= 0L && liveResonance >= item.freeAtResonance)

  fun isRankedCosmeticCategory(category: String): Boolean {
    return when (category.trim().uppercase(Locale.US)) {
      "HULL_TRIM",
      "SHIP_SKIN",
      "KILL_FINISHER",
      "HVT_HALO" -> true
      else -> false
    }
  }

  fun getItemsForCategory(category: String): List<CosmeticCatalogItem> {
    return when (category.trim().uppercase(Locale.US)) {
      "KILL_FINISHER" -> killFinishers
      "HULL_TRIM",
      "SHIP_SKIN" -> hullTrims
      "WARP_SIGNATURE" -> emptyList()
      "HVT_HALO" -> hvtHalos
      else -> emptyList()
    }
  }

  fun getCosmeticItem(category: String, id: Int): CosmeticCatalogItem? {
    return getItemsForCategory(category).firstOrNull { it.id == id }
  }

  fun getFrameSlotGate(slotId: String): FrameSlotGateInfo {
    val norm = CustomShipLoadoutSlot.normalizeSlotId(slotId)
    return frameSlotGates.firstOrNull { it.slotId == norm } ?: frameSlotGates.first()
  }
}

enum class BuffAimMode {
  AIM_DIRECTIONAL,
  TAP_INSTANT,
}

enum class CustomBuffEffect(val label: String) {
  NONE("Pure Plasma Damage"),
  PULL("Gravity Vortex Pull"),
  PUSH("Shockwave Repel Knockback"),
  EMP("Flux-Drain EMP Lockout"),
  SLOW("Cryo Velocity Snare"),
  BARRIER("45s Tethered Hard-Light Barrier"),
  SPEED_BOOST("Hyper-Thruster Surge"),
  CLONE("Holographic Decoy Clone"),
}

data class SpecialBuffRegistryEntry(
  val id: String,
  val buffTypeIndex: Int,
  val officialName: String,
  val shortLabel: String,
  var chargesPerPickup: Int,
  val aimMode: BuffAimMode,
  val strokeColorHex: String,
  val fillColorArgb: Int,
  val summary: String,
  val isCustomForged: Boolean = false,
  var projectileSpeed: Float = 640f,
  var flightDuration: Float = 2.5f,
  var damage: Float = 480f,
  var blastRadius: Float = 200f,
  val specialEffect: CustomBuffEffect = CustomBuffEffect.NONE,
  val wallBounces: Int = 2,
  val promptUsed: String = "",
) {
  val strokeColorInt: Int
    get() =
      try {
        Color.parseColor(strokeColorHex)
      } catch (_: Exception) {
        0xFF00F5D4.toInt()
      }

  fun toJsonObject(): JSONObject =
    JSONObject().apply {
      put("id", id)
      put("buffTypeIndex", buffTypeIndex)
      put("officialName", officialName)
      put("shortLabel", shortLabel)
      put("chargesPerPickup", chargesPerPickup)
      put("aimMode", aimMode.name)
      put("strokeColorHex", strokeColorHex)
      put("fillColorArgb", fillColorArgb)
      put("summary", summary)
      put("isCustomForged", isCustomForged)
      put("projectileSpeed", projectileSpeed.toDouble())
      put("flightDuration", flightDuration.toDouble())
      put("damage", damage.toDouble())
      put("blastRadius", blastRadius.toDouble())
      put("specialEffect", specialEffect.name)
      put("wallBounces", wallBounces)
      put("promptUsed", promptUsed)
    }

  companion object {
    fun fillColorFromStroke(hex: String): Int {
      return try {
        val c = Color.parseColor(hex)
        Color.argb(165, (Color.red(c) * 0.35f).toInt(), (Color.green(c) * 0.35f).toInt(), (Color.blue(c) * 0.35f).toInt())
      } catch (_: Exception) {
        Color.argb(165, 16, 48, 78)
      }
    }

    fun fromJsonObject(obj: JSONObject): SpecialBuffRegistryEntry {
      val strokeHex = obj.optString("strokeColorHex", "#C084FC")
      val aimName = obj.optString("aimMode", BuffAimMode.AIM_DIRECTIONAL.name)
      val effName = obj.optString("specialEffect", CustomBuffEffect.PULL.name)
      val isCustom = obj.optBoolean("isCustomForged", true)
      return SpecialBuffRegistryEntry(
        id = obj.optString("id", "FORGED_BUFF_${System.currentTimeMillis()}"),
        buffTypeIndex = obj.optInt("buffTypeIndex", 20).coerceAtLeast(if (isCustom) 20 else 0),
        officialName = obj.optString("officialName", "GRAVITY WELL").take(20),
        shortLabel = obj.optString("shortLabel", "GRAVITY").take(8),
        chargesPerPickup = obj.optInt("chargesPerPickup", 2).coerceIn(1, 8),
        aimMode = BuffAimMode.entries.firstOrNull { it.name == aimName } ?: BuffAimMode.AIM_DIRECTIONAL,
        strokeColorHex = strokeHex,
        fillColorArgb = obj.optInt("fillColorArgb", fillColorFromStroke(strokeHex)),
        summary = obj.optString("summary", "Custom forged special buff."),
        isCustomForged = obj.optBoolean("isCustomForged", true),
        projectileSpeed = obj.optDouble("projectileSpeed", 420.0).toFloat().coerceIn(120f, 1600f),
        flightDuration = obj.optDouble("flightDuration", 3.0).toFloat().coerceIn(0.5f, 12.0f),
        damage = obj.optDouble("damage", 420.0).toFloat().coerceIn(0f, 2500f),
        blastRadius = obj.optDouble("blastRadius", 220.0).toFloat().coerceIn(40f, 650f),
        specialEffect = CustomBuffEffect.entries.firstOrNull { it.name == effName } ?: CustomBuffEffect.PULL,
        wallBounces = obj.optInt("wallBounces", 2).coerceIn(0, 6),
        promptUsed = obj.optString("promptUsed", ""),
      )
    }

    /**
     * Retired in BUILD #183: custom buff prompt synthesis has been purged.
     * Kept as a source-safe fallback returning the canonical core Shatter Cone entry.
     */
    fun synthesizeFromPrompt(
      @Suppress("UNUSED_PARAMETER") rawPrompt: String,
      @Suppress("UNUSED_PARAMETER") nextBuffTypeIndex: Int,
    ): SpecialBuffRegistryEntry =
      RiftCodex.BUFF_REGISTRY["SHATTER_CONE"]
        ?: SpecialBuffRegistryEntry(
          id = "SHATTER_CONE",
          buffTypeIndex = 1,
          officialName = "SHATTER CONE",
          shortLabel = "SHATTER",
          chargesPerPickup = 2,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#FB7185",
          fillColorArgb = fillColorFromStroke("#FB7185"),
          summary = "2 staggered waves of 7 bouncing shards.",
          isCustomForged = false,
        )
  }
}

/**
 * Ship Specification for all 10 Playable Hulls in RIFT (9 Signature Hulls + Ship #10 Modular Rift Frame).
 */
data class ShipSpec(
  val id: Int,
  val name: String,
  val role: String,
  val tacticalLore: String,
  val silhouetteDesc: String,
  val weaponSummary: String,
  val primaryTitle: String,
  val secondaryTitle: String,
  val primaryShortLabel: String,
  val secondaryShortLabel: String,
  var maxFlux: Float,
  var rechargeRate: Float,
  var topSpeed: Float,
  var afterburnerSpeed: Float,
  var thrust: Float,
  var turnRate: Float,
  var primaryCost: Float,
  var primaryCooldown: Float,
  var primaryDamage: Float,
  var primarySpeed: Float,
  val primaryStreams: Int,
  val primarySpreadRad: Float,
  val primaryBounces: Int,
  val isParallelTwin: Boolean = false,
  val hasBomb: Boolean,
  val bombType: String,
  var bombCost: Float,
  var bombCooldown: Float,
  var bombDamage: Float,
  val bombBounces: Int,
  var bombRecoil: Float,
  val supportsNativeMultifire: Boolean,
  val initialRepels: Int,
  val accentColorHex: Int,
  val speedPts: Int = 10,
  val thrustPts: Int = 10,
  val turnPts: Int = 10,
  val maxFluxPts: Int = 10,
  val rechargePts: Int = 10,
  val primaryPts: Int = 15,
  val secondaryPts: Int = 15,
  val isCustomModularFrame: Boolean = false,
  val activeCustomSlotId: String = "Frame A",
) {
  val totalHullStatPoints: Int
    get() = speedPts + thrustPts + turnPts + maxFluxPts + rechargePts

  val totalAllocatedPoints: Int
    get() = totalHullStatPoints + primaryPts + secondaryPts
}

data class SpatialAnomalyCodexEntry(
  val id: String,
  val title: String,
  val badge: String,
  val accentColorHex: Long,
  val radiusRule: String,
  val mechanicsSummary: String,
  val tacticalCounterplay: String,
)

data class RiftAnomalyCodexEntry(
  val id: String,
  val title: String,
  val classification: String,
  val specBadge: String,
  val accentHex: String,
  val effectSummary: String,
  val tacticalNote: String,
)

/**
 * Procedural Hull Visual Recipe generated by the Hangar Hull Forge (Ship #10).
 */
data class CustomHullVisualRecipe(
  val hullName: String = "RIFT FRAME",
  val silhouette: String = "DELTA_INTERCEPTOR",
  val wingSweep: Float = 1.0f,
  val chassisPlates: Int = 2,
  val primaryHex: String = "#1D4ED8",
  val trimHex: String = "#38BDF8",
  val coreGlowHex: String = "#00F5D4",
  val engineStyle: String = "TWIN_PLASMA",
  val promptUsed: String = "Default cobalt-cyan modular Rift Frame interceptor",
) {
  fun toJsonString(): String {
    return JSONObject()
      .apply {
        put("hullName", hullName)
        put("silhouette", silhouette)
        put("wingSweep", wingSweep.toDouble())
        put("chassisPlates", chassisPlates)
        put("primaryHex", primaryHex)
        put("trimHex", trimHex)
        put("coreGlowHex", coreGlowHex)
        put("engineStyle", engineStyle)
        put("promptUsed", promptUsed)
      }
      .toString()
  }

  companion object {
    fun ensureMinLuminanceHex(hex: String, minLum: Float): String {
      return try {
        val c = Color.parseColor(hex)
        val r = Color.red(c) / 255f
        val g = Color.green(c) / 255f
        val b = Color.blue(c) / 255f
        val lum = 0.2126f * r + 0.7152f * g + 0.0722f * b
        if (lum >= minLum) {
          hex
        } else {
          val boost = (minLum - lum).coerceIn(0f, 1f)
          val nr = ((r + boost * (1f - r)) * 255f).roundToInt().coerceIn(0, 255)
          val ng = ((g + boost * (1f - g)) * 255f).roundToInt().coerceIn(0, 255)
          val nb = ((b + boost * (1f - b)) * 255f).roundToInt().coerceIn(0, 255)
          String.format(Locale.US, "#%02X%02X%02X", nr, ng, nb)
        }
      } catch (_: Exception) {
        "#38BDF8"
      }
    }

    fun fromJsonString(raw: String?): CustomHullVisualRecipe {
      if (raw.isNullOrBlank()) return CustomHullVisualRecipe()
      return try {
        val obj = JSONObject(raw)
        CustomHullVisualRecipe(
          hullName = obj.optString("hullName", "RIFT FRAME").take(20),
          silhouette = obj.optString("silhouette", "DELTA_INTERCEPTOR"),
          wingSweep = obj.optDouble("wingSweep", 1.0).toFloat().coerceIn(0.65f, 1.35f),
          chassisPlates = obj.optInt("chassisPlates", 2).coerceIn(1, 4),
          primaryHex = obj.optString("primaryHex", "#1D4ED8"),
          trimHex = obj.optString("trimHex", "#38BDF8"),
          coreGlowHex = obj.optString("coreGlowHex", "#00F5D4"),
          engineStyle = obj.optString("engineStyle", "TWIN_PLASMA"),
          promptUsed = obj.optString("promptUsed", "Custom modular hull"),
        )
      } catch (_: Exception) {
        CustomHullVisualRecipe()
      }
    }

    fun synthesizeFromPrompt(rawPrompt: String, variationSalt: Int = 0): CustomHullVisualRecipe {
      val clean = rawPrompt.trim().ifEmpty { "Sleek obsidian stealth scythe with crimson plasma core" }
      val lower = clean.lowercase(Locale.US)
      val hash = abs(clean.hashCode() + variationSalt * 3571)

      val silhouette =
        when {
          lower.contains("scythe") || lower.contains("crescent") || lower.contains("blade") || lower.contains("talon") ->
            "CRESCENT_SCYTHE"
          lower.contains("heavy") || lower.contains("tank") || lower.contains("dreadnought") || lower.contains("fortress") || lower.contains("bastion") || lower.contains("goliath") ->
            "BASTION_DREADNOUGHT"
          lower.contains("manta") || lower.contains("ray") || lower.contains("bio") || lower.contains("organic") || lower.contains("alien") ->
            "MANTA_STINGRAY"
          lower.contains("twin") || lower.contains("fork") || lower.contains("prong") || lower.contains("rail") || lower.contains("sniper") ->
            "TWIN_BOOM_STRIKER"
          lower.contains("predator") || lower.contains("raptor") || lower.contains("fang") || lower.contains("claw") || lower.contains("swept") ->
            "FORWARD_SWEPT_PREDATOR"
          else -> {
            val all =
              listOf(
                "DELTA_INTERCEPTOR",
                "FORWARD_SWEPT_PREDATOR",
                "TWIN_BOOM_STRIKER",
                "CRESCENT_SCYTHE",
                "BASTION_DREADNOUGHT",
                "MANTA_STINGRAY",
              )
            all[hash % all.size]
          }
        }

      val (pri, trim, glow) =
        when {
          lower.contains("crimson") || lower.contains("red") || lower.contains("blood") || lower.contains("inferno") || lower.contains("lava") ->
            Triple("#7F1D1D", "#F87171", "#FF1744")
          lower.contains("gold") || lower.contains("solar") || lower.contains("amber") || lower.contains("sun") || lower.contains("royal") ->
            Triple("#78350F", "#FACC15", "#FFEA00")
          lower.contains("void") || lower.contains("purple") || lower.contains("violet") || lower.contains("nebula") || lower.contains("amethyst") ->
            Triple("#4C1D95", "#C084FC", "#E040FB")
          lower.contains("emerald") || lower.contains("green") || lower.contains("jade") || lower.contains("venom") || lower.contains("acid") ->
            Triple("#064E3B", "#34D399", "#00E676")
          lower.contains("obsidian") || lower.contains("stealth") || lower.contains("shadow") || lower.contains("black") || lower.contains("phantom") ->
            Triple("#0F172A", "#94A3B8", "#38BDF8")
          lower.contains("white") || lower.contains("ivory") || lower.contains("ice") || lower.contains("frost") || lower.contains("arctic") ->
            Triple("#CBD5E1", "#38BDF8", "#00E5FF")
          else -> {
            val palettes =
              listOf(
                Triple("#1E3A8A", "#38BDF8", "#00F5D4"),
                Triple("#581C87", "#E879F9", "#00E5FF"),
                Triple("#881337", "#FB7185", "#FBBF24"),
                Triple("#134E4A", "#2DD4BF", "#A3E635"),
              )
            palettes[hash % palettes.size]
          }
        }

      val engines = listOf("TWIN_PLASMA", "QUAD_NOVA", "HEAVY_THRUSTER", "BIO_ARC")
      val engineStyle = engines[(hash / 7) % engines.size]
      val sweep = (0.72f + (hash % 36) / 100f).coerceIn(0.70f, 1.08f)
      val plates = 1 + (hash % 4)

      val titleWords =
        clean
          .uppercase(Locale.US)
          .replace(Regex("[^A-Z0-9 ]"), " ")
          .split(Regex("\\s+"))
          .filter { it.length in 3..9 && it !in setOf("WITH", "AND", "THE", "SHIP", "HULL", "CORE") }
      val generatedTitle =
        if (titleWords.size >= 2) {
          "${titleWords[0]} ${titleWords[1]}".take(18)
        } else if (titleWords.size == 1) {
          "${titleWords[0]} MK-IX".take(18)
        } else {
          "APEX RIFT-IX"
        }

      return CustomHullVisualRecipe(
        hullName = generatedTitle,
        silhouette = silhouette,
        wingSweep = sweep,
        chassisPlates = plates,
        primaryHex = pri,
        trimHex = trim,
        coreGlowHex = glow,
        engineStyle = engineStyle,
        promptUsed = clean,
      )
    }
  }
}

data class PrimaryWeaponOption(
  val id: String,
  val title: String,
  val shortLabel: String,
  val pointCost: Int,
  val summary: String,
)

data class SecondaryAbilityOption(
  val id: String,
  val title: String,
  val shortLabel: String,
  val pointCost: Int,
  val fluxAndCdLabel: String,
  val summary: String,
) {
  val fluxCostLabel: String
    get() = fluxAndCdLabel
}

/**
 * Saved Loadout Slot (Frame A, Frame B, Frame C, Frame D, Frame E) for Ship #10 (Rift Frame).
 */
data class PrimaryWeaponStats(
  val id: String,
  val title: String,
  val shortLabel: String,
  val pointCost: Int,
  val streams: Int,
  val damagePerBolt: Float,
  val cooldown: Float,
  val fluxCost: Float,
  val speed: Float,
  val spreadRad: Float,
  val bounces: Int,
  val isParallel: Boolean = false,
  val summary: String,
)

private val CANONICAL_PRIMARY_WEAPON_STATS: Map<String, PrimaryWeaponStats> =
  linkedMapOf(
    "LIGHT_PULSE" to
      PrimaryWeaponStats(
        id = "LIGHT_PULSE",
        title = "Light Pulse Repeater",
        shortLabel = "PULSE",
        pointCost = 6,
        streams = 1,
        damagePerBolt = 135f,
        cooldown = 0.15f,
        fluxCost = 14f,
        speed = 980f,
        spreadRad = 0f,
        bounces = 0,
        isParallel = false,
        summary = "Fast single-bolt repeater (14 Flux • 135 DMG • 0 Bounces)",
      ),
    "NANITE_SWARM" to
      PrimaryWeaponStats(
        id = "NANITE_SWARM",
        title = "Nanites",
        shortLabel = "NANITES",
        pointCost = 12,
        streams = 2,
        damagePerBolt = 26f,
        cooldown = 0.14f,
        fluxCost = 14f,
        speed = 980f,
        spreadRad = 0.035f,
        bounces = 0,
        isParallel = false,
        summary = "Nanites: 2x26 hit + stacking damage over time up to 6 stacks (108 DoT DPS over 3.5s)",
      ),
    "TWIN_SCATTER" to
      PrimaryWeaponStats(
        id = "TWIN_SCATTER",
        title = "Scatter Blaster",
        shortLabel = "SCATTER",
        pointCost = 10,
        streams = 4,
        damagePerBolt = 46f,
        cooldown = 0.17f,
        fluxCost = 16f,
        speed = 900f,
        spreadRad = 0.095f,
        bounces = 0,
        isParallel = false,
        summary = "Wide 4-bolt close-quarters spread (16 Flux • 4x46 DMG • 0 Bounces)",
      ),
    "ANGLED_PULSE" to
      PrimaryWeaponStats(
        id = "ANGLED_PULSE",
        title = "Ricochet Pulse",
        shortLabel = "RICOCHET",
        pointCost = 12,
        streams = 2,
        damagePerBolt = 80f,
        cooldown = 0.16f,
        fluxCost = 15f,
        speed = 940f,
        spreadRad = 0.045f,
        bounces = 1,
        isParallel = false,
        summary = "1-Bounce bank-shot twin cannons (15 Flux • 2x80 DMG • 1 Bounce • +10% Bank Bonus)",
      ),
    "TRI_PRISM" to
      PrimaryWeaponStats(
        id = "TRI_PRISM",
        title = "Tri-Prism Splitter",
        shortLabel = "PRISM",
        pointCost = 12,
        streams = 3,
        damagePerBolt = 53f,
        cooldown = 0.16f,
        fluxCost = 16f,
        speed = 960f,
        spreadRad = 0.055f,
        bounces = 0,
        isParallel = false,
        summary = "3-stream prism suppression volley (16 Flux • 3x53 DMG • 0 Bounces)",
      ),
    "HEAVY_PLASMA" to
      PrimaryWeaponStats(
        id = "HEAVY_PLASMA",
        title = "Heavy Twin Plasma",
        shortLabel = "PLASMA",
        pointCost = 12,
        streams = 2,
        damagePerBolt = 124f,
        cooldown = 0.21f,
        fluxCost = 26f,
        speed = 880f,
        spreadRad = 0.05f,
        bounces = 0,
        isParallel = false,
        summary = "High-caliber twin siege bolts (26 Flux • 2x124 DMG • 0 Bounces)",
      ),
    "SNIPER_RAIL" to
      PrimaryWeaponStats(
        id = "SNIPER_RAIL",
        title = "1-Bounce Rail-Laser",
        shortLabel = "RAILGUN",
        pointCost = 15,
        streams = 1,
        damagePerBolt = 175f,
        cooldown = 0.18f,
        fluxCost = 18f,
        speed = 1280f,
        spreadRad = 0f,
        bounces = 1,
        isParallel = false,
        summary = "1,280 px/s rail-laser (18 Flux • 175 DMG • 1 Wall Bounce • +10% Bank Bonus)",
      ),
    "PARALLEL_AUTOCANNON" to
      PrimaryWeaponStats(
        id = "PARALLEL_AUTOCANNON",
        title = "Parallel Autocannon",
        shortLabel = "AUTOCANNON",
        pointCost = 15,
        streams = 2,
        damagePerBolt = 78f,
        cooldown = 0.13f,
        fluxCost = 16f,
        speed = 1000f,
        spreadRad = 0.025f,
        bounces = 0,
        isParallel = true,
        summary = "Parallel dogfighter twin stream (16 Flux • 2x78 DMG • 0 Bounces)",
      ),
  )

data class CustomShipLoadoutSlot(
  val slotId: String = "Frame A",
  val customName: String = "Rift Frame",
  val speedPts: Int = 25,
  val thrustPts: Int = 8,
  val turnPts: Int = 18,
  val maxFluxPts: Int = 0,
  val rechargePts: Int = 14,
  val primaryArchetype: String = "SNIPER_RAIL",
  val secondaryType: String = "PHASE_DASH",
  val visualRecipe: CustomHullVisualRecipe = CustomHullVisualRecipe(),
  val aiGenerationsCount: Int = 0,
) {
  val primaryPts: Int
    get() = primaryPointCost()

  val secondaryPts: Int
    get() = secondaryPointCost()

  fun primaryPointCost(): Int = getPrimaryPointCost(primaryArchetype)
  fun secondaryPointCost(): Int = getSecondaryPointCost(secondaryType)

  fun hullStatPoints(): Int = speedPts + thrustPts + turnPts + maxFluxPts + rechargePts
  fun totalAllocatedPoints(): Int = hullStatPoints() + primaryPointCost() + secondaryPointCost()
  fun remainingPoints(maxBudget: Int = 100): Int = (maxBudget - totalAllocatedPoints()).coerceAtLeast(0)

  /**
   * Guarantees 100-Point Parity Compliance whenever a Primary or Secondary weapon is changed
   * or a saved slot is loaded: keeps the newly chosen weapon(s) and trims excess hull stat
   * points (1 point at a time from whichever hull stat currently has the highest allocation)
   * until `totalAllocatedPoints() <= maxBudget`.
   */
  fun clampToPointBudget(maxBudget: Int = 100): CustomShipLoadoutSlot {
    var sp = speedPts.coerceIn(0, 30)
    var th = thrustPts.coerceIn(0, 30)
    var tu = turnPts.coerceIn(0, 30)
    var mf = maxFluxPts.coerceIn(0, 30)
    var rc = rechargePts.coerceIn(0, 30)
    val weaponPts = primaryPointCost() + secondaryPointCost()
    val allowedHullPts = (maxBudget - weaponPts).coerceAtLeast(0)
    while (sp + th + tu + mf + rc > allowedHullPts) {
      val maxStat = maxOf(sp, th, tu, mf, rc)
      if (maxStat <= 0) break
      when {
        mf == maxStat -> mf--
        rc == maxStat -> rc--
        sp == maxStat -> sp--
        tu == maxStat -> tu--
        else -> th--
      }
    }
    return copy(
      speedPts = sp,
      thrustPts = th,
      turnPts = tu,
      maxFluxPts = mf,
      rechargePts = rc,
    )
  }

  /**
   * Purges all hull stat points back to 0 and resets weapons to Light Pulse Repeater (6 Pts) + None (0 Pts)
   * while preserving custom name, slot ID, and hull visual recipe if desired.
   */
  fun resetToZeroedFrame(resetVisuals: Boolean = false): CustomShipLoadoutSlot {
    val def = defaultSlot(slotId)
    return copy(
      speedPts = 0,
      thrustPts = 0,
      turnPts = 0,
      maxFluxPts = 0,
      rechargePts = 0,
      primaryArchetype = "LIGHT_PULSE",
      secondaryType = "NONE",
      visualRecipe = if (resetVisuals) def.visualRecipe else visualRecipe,
    )
  }

  fun toJsonString(): String {
    return JSONObject()
      .apply {
        put("slotId", slotId)
        put("customName", customName)
        put("speedPts", speedPts)
        put("thrustPts", thrustPts)
        put("turnPts", turnPts)
        put("maxFluxPts", maxFluxPts)
        put("rechargePts", rechargePts)
        put("primaryArchetype", primaryArchetype)
        put("secondaryType", secondaryType)
        put("visualRecipe", JSONObject(visualRecipe.toJsonString()))
        put("aiGenerationsCount", aiGenerationsCount)
      }
      .toString()
  }

  companion object {
    val ALL_SLOT_IDS: List<String> = listOf("Frame A", "Frame B", "Frame C", "Frame D", "Frame E")

    // Exactly 8 Canonical Primary Weapon Archetypes (Single Source of Truth)
    val PRIMARY_OPTIONS: List<PrimaryWeaponOption> =
      CANONICAL_PRIMARY_WEAPON_STATS.values.map { st ->
        PrimaryWeaponOption(
          id = st.id,
          title = st.title,
          shortLabel = st.shortLabel,
          pointCost = st.pointCost,
          summary = st.summary,
        )
      }

    // Exactly 15 Zero-Redundancy Secondary Weapons & Abilities (Build #175)
    val SECONDARY_OPTIONS: List<SecondaryAbilityOption> =
      listOf(
        SecondaryAbilityOption(
          "NONE",
          "No Secondary (Pure Hull Focus)",
          "NONE",
          0,
          "0 Flux • Passive",
          "Save all 15-25 weapon points to max out Hull Speed, Flux & Recharge!",
        ),
        SecondaryAbilityOption(
          "PHASE_DASH",
          "Phase Dash + +35% Overcharge",
          "DASH",
          20,
          "320 Flux • 0.65s CD",
          "Instant 135px forward phase blink + 0.65s shield + +35% next shot damage.",
        ),
        SecondaryAbilityOption(
          "NATIVE_MULTI",
          "Always-On 4-Bolt Multi-Fan",
          "FAN",
          15,
          "Passive • 0 Flux",
          "Permanently active 4-bolt spread on Primary Fire at 0 Flux (never turns off; upgrades to 5-stream overdrive with Multi-Shot crates).",
        ),
        SecondaryAbilityOption(
          "SIEGE",
          "Siege Warhead (Air-Burst)",
          "SIEGE",
          25,
          "520 Flux • 1.25s CD",
          "780 DMG 1-bounce Siege Warhead; tap Secondary mid-flight to air-burst on command.",
        ),
        SecondaryAbilityOption(
          "CLOAK_EMP",
          "Stealth Cloak + 0-Flux Decloak EMP",
          "CLOAK",
          25,
          "36 Flux/s • 0 Flux EMP",
          "Invisible stealth cloak (20 Flux entry, 50% AB drain, 4.5s CD); decloak EMP drains 25% Max Flux (cap 650) + 2.0s freeze.",
        ),
        SecondaryAbilityOption(
          "MINE",
          "Magnetic Proximity Mines (Max 6)",
          "MINE",
          18,
          "280 Flux • 0.85s CD",
          "Drops stationary 620 DMG mines with 165px magnetic lunge (max 6) + +1 starting Repel.",
        ),
        SecondaryAbilityOption(
          "INTERDICTOR_DOME",
          "Two-Way Stasis",
          "STASIS",
          22,
          "320 Flux • 8.5s CD",
          "6.0s two-way Stasis field (275px radius). Nothing enters or leaves.",
        ),
        SecondaryAbilityOption(
          "FLUX_REGEN_AOE",
          "Flux Conduit Field (240px • 8.0s)",
          "CONDUIT",
          21,
          "320 Flux • 9.0s CD",
          "Deploys a 240px emerald-cyan conduit field restoring +110 Flux/s to you and allied ships for 8.0s.",
        ),
        SecondaryAbilityOption(
          "SWARM_DRONES",
          "5-Drone Hunter Swarm",
          "SWARM",
          23,
          "440 Flux • 1.8s CD",
          "Unleashes 5 zig-zagging hunter micro-drones (220 DMG each) that weave onto hostile hulls.",
        ),
        SecondaryAbilityOption(
          "SHATTER_CONE",
          "Shatter Cone (2x7 Shards)",
          "SHATTER",
          22,
          "380 Flux • 0.85s CD",
          "Unleashes 2 staggered waves of 7 bouncing plasma shards (85 DMG each, 1 wall bounce).",
        ),
        SecondaryAbilityOption(
          "CHAKRAM",
          "Chakram Ricochet Saw-Disc",
          "CHAKRAM",
          22,
          "400 Flux • 0.90s CD",
          "8-blade kinetic plasma saw-disc (520 DMG • 4 Wall Bounces) that caroms around corners with +10% bank bonus.",
        ),
        SecondaryAbilityOption(
          "TRACTOR_BEAM",
          "Tractor Web (Toggle)",
          "TRACTOR",
          21,
          "Toggle • 75 Flux/s",
          "Gravimetric laser web that slows and reels a caught enemy toward your hull; tap again to release.",
        ),
        SecondaryAbilityOption(
          "LANCE_BEAM",
          "Toggleable Plasma Lance",
          "LANCE",
          22,
          "Toggle • 105 Flux/s",
          "Continuous non-penetrating thermal cutting beam dealing 260 DMG every 0.5s; tap again to shut off.",
        ),
        SecondaryAbilityOption(
          "PLASMA_SHIELD",
          "Toggleable Plasma Shield Aura",
          "PLASMA",
          22,
          "Toggle • 85 Flux/s",
          "Ignites a superheated 210px crimson-orange corona around your hull dealing 220 DPS to nearby enemies while draining Flux.",
        ),
        SecondaryAbilityOption(
          "HOLO_PHANTOM",
          "Holo Phantom Projection",
          "PHANTOM",
          22,
          "400 Flux • 3.5s CD",
          "Projects a 6.5s holographic phantom along your aim vector that absorbs fire and breaks enemy locks.",
        ),
      )

    fun getAllAvailableSecondaryOptions(): List<SecondaryAbilityOption> = SECONDARY_OPTIONS

    fun getPrimaryPointCost(archetype: String): Int =
      PRIMARY_OPTIONS.firstOrNull { it.id == normalizeLegacyPrimaryCode(archetype) }?.pointCost ?: 0

    fun getSecondaryPointCost(secType: String): Int {
      val norm = normalizeLegacySecondaryCode(secType)
      return SECONDARY_OPTIONS.firstOrNull { it.id == norm }?.pointCost ?: 0
    }

    fun normalizeLegacyPrimaryCode(rawCode: String): String =
      when (rawCode.trim().uppercase(Locale.US)) {
        "QUAD_PULSE" -> "TRI_PRISM"
        "ION_NEEDLER", "NEEDLER", "NANITES" -> "NANITE_SWARM"
        else -> rawCode.trim().uppercase(Locale.US)
      }

    fun normalizeLegacySecondaryCode(rawCode: String): String =
      when (rawCode.trim().uppercase(Locale.US)) {
        "BOUNCE", "CLUSTER", "PROX", "DISC" -> "CHAKRAM"
        "SEEKER_TORPEDO", "PROX_SEEKER", "MI" + "SSILE" -> "SWARM_DRONES"
        "NOVA_RING", "BURST", "SH" + "OTGUN" -> "SHATTER_CONE"
        "STASIS_BARRIER", "BRICK" -> "INTERDICTOR_DOME"
        "HYPER_SURGE", "ROCKET" -> "PHASE_DASH"
        "REPEL_PULSE", "NATIVE_RICOCHET" -> "NONE"
        else -> rawCode.trim().uppercase(Locale.US)
      }

    fun normalizeSlotId(slotId: String): String =
      when (slotId.trim().uppercase(Locale.US)) {
        "FRAME B", "9B", "B" -> "Frame B"
        "FRAME C", "9C", "C" -> "Frame C"
        "FRAME D", "9D", "D" -> "Frame D"
        "FRAME E", "9E", "E" -> "Frame E"
        else -> "Frame A"
      }

    private val LEGACY_AUTO_FRAME_NAMES: Set<String> =
      setOf(
        "rail interceptor",
        "scatter brawler",
        "bank specialist",
        "stealth phantom",
        "stasis archon",
      )

    fun defaultSlot(slotId: String): CustomShipLoadoutSlot {
      return when (normalizeSlotId(slotId)) {
        "Frame B" ->
          CustomShipLoadoutSlot(
            slotId = "Frame B",
            customName = "Rift Frame",
            speedPts = 14,
            thrustPts = 22,
            turnPts = 12,
            maxFluxPts = 12,
            rechargePts = 8,
            primaryArchetype = "TWIN_SCATTER",
            secondaryType = "SHATTER_CONE",
            visualRecipe =
              CustomHullVisualRecipe(
                hullName = "FRAME B",
                silhouette = "BASTION_DREADNOUGHT",
                wingSweep = 1.04f,
                chassisPlates = 4,
                primaryHex = "#4C1D95",
                trimHex = "#FACC15",
                coreGlowHex = "#FFAB00",
                engineStyle = "QUAD_NOVA",
                promptUsed = "Obsidian violet dreadnought with gold bastion armor and solar core",
              ),
          )
        "Frame C" ->
          CustomShipLoadoutSlot(
            slotId = "Frame C",
            customName = "Rift Frame",
            speedPts = 18,
            thrustPts = 14,
            turnPts = 16,
            maxFluxPts = 8,
            rechargePts = 10,
            primaryArchetype = "ANGLED_PULSE",
            secondaryType = "CHAKRAM",
            visualRecipe =
              CustomHullVisualRecipe(
                hullName = "FRAME C",
                silhouette = "CRESCENT_SCYTHE",
                wingSweep = 1.06f,
                chassisPlates = 3,
                primaryHex = "#065F46",
                trimHex = "#34D399",
                coreGlowHex = "#00E676",
                engineStyle = "BIO_ARC",
                promptUsed = "Emerald crescent scythe with bank-shot chakram vectoring arrays",
              ),
          )
        "Frame D" ->
          CustomShipLoadoutSlot(
            slotId = "Frame D",
            customName = "Rift Frame",
            speedPts = 20,
            thrustPts = 8,
            turnPts = 20,
            maxFluxPts = 5,
            rechargePts = 12,
            primaryArchetype = "NANITE_SWARM",
            secondaryType = "CLOAK_EMP",
            visualRecipe =
              CustomHullVisualRecipe(
                hullName = "FRAME D",
                silhouette = "MANTA_STINGRAY",
                wingSweep = 1.08f,
                chassisPlates = 2,
                primaryHex = "#0F172A",
                trimHex = "#C084FC",
                coreGlowHex = "#00F5D4",
                engineStyle = "TWIN_PLASMA",
                promptUsed = "Obsidian stealth stingray with violet phase emitters",
              ),
          )
        "Frame E" ->
          CustomShipLoadoutSlot(
            slotId = "Frame E",
            customName = "Rift Frame",
            speedPts = 12,
            thrustPts = 12,
            turnPts = 11,
            maxFluxPts = 18,
            rechargePts = 13,
            primaryArchetype = "ANGLED_PULSE",
            secondaryType = "INTERDICTOR_DOME",
            visualRecipe =
              CustomHullVisualRecipe(
                hullName = "FRAME E",
                silhouette = "FORWARD_SWEPT_PREDATOR",
                wingSweep = 1.02f,
                chassisPlates = 4,
                primaryHex = "#78350F",
                trimHex = "#FACC15",
                coreGlowHex = "#EC4899",
                engineStyle = "HEAVY_THRUSTER",
                promptUsed = "Sovereign gold gravimetric cruiser with magenta stasis core",
              ),
          )
        else ->
          CustomShipLoadoutSlot(
            slotId = "Frame A",
            customName = "Rift Frame",
            speedPts = 25,
            thrustPts = 8,
            turnPts = 18,
            maxFluxPts = 0,
            rechargePts = 14,
            primaryArchetype = "SNIPER_RAIL",
            secondaryType = "PHASE_DASH",
            visualRecipe =
              CustomHullVisualRecipe(
                hullName = "FRAME A",
                silhouette = "TWIN_BOOM_STRIKER",
                wingSweep = 1.00f,
                chassisPlates = 2,
                primaryHex = "#1D4ED8",
                trimHex = "#38BDF8",
                coreGlowHex = "#00F5D4",
                engineStyle = "TWIN_PLASMA",
                promptUsed = "Cobalt-cyan twin-boom rail sniper interceptor with phase capacitor",
              ),
          )
      }
    }

    fun fromJsonString(raw: String?, fallbackSlotId: String = "Frame A"): CustomShipLoadoutSlot {
      val cleanFallback = normalizeSlotId(fallbackSlotId)
      if (raw.isNullOrBlank()) return defaultSlot(cleanFallback)
      return try {
        val obj = JSONObject(raw)
        val recipeObj = obj.optJSONObject("visualRecipe")
        val rawPri = normalizeLegacyPrimaryCode(obj.optString("primaryArchetype", "SNIPER_RAIL"))
        val validPri = if (PRIMARY_OPTIONS.any { it.id == rawPri }) rawPri else "SNIPER_RAIL"
        val rawSec = normalizeLegacySecondaryCode(obj.optString("secondaryType", "PHASE_DASH"))
        val validSec =
          if (SECONDARY_OPTIONS.any { it.id == rawSec }) {
            rawSec
          } else {
            "NONE"
          }
        val cleanSlot = normalizeSlotId(obj.optString("slotId", cleanFallback))

        val sp = obj.optInt("speedPts", 25).coerceIn(0, 30)
        val th = obj.optInt("thrustPts", 8).coerceIn(0, 30)
        val tu = obj.optInt("turnPts", 18).coerceIn(0, 30)
        val mf = obj.optInt("maxFluxPts", 0).coerceIn(0, 30)
        val rc = obj.optInt("rechargePts", 14).coerceIn(0, 30)
        val aiCount = obj.optInt("aiGenerationsCount", 0).coerceAtLeast(0)

        val isUntouchedLegacyA =
          cleanSlot == "Frame A" &&
            aiCount == 0 &&
            sp == 4 &&
            th == 4 &&
            tu == 4 &&
            mf == 4 &&
            rc == 4 &&
            validPri == "LIGHT_PULSE" &&
            validSec == "NONE"
        val isUntouchedLegacyB =
          cleanSlot == "Frame B" &&
            aiCount == 0 &&
            sp == 2 &&
            th == 2 &&
            tu == 2 &&
            mf == 2 &&
            rc == 2 &&
            validPri == "TWIN_SCATTER" &&
            validSec == "NONE"
        val isUntouchedLegacyC =
          cleanSlot == "Frame C" &&
            aiCount == 0 &&
            sp == 5 &&
            th == 0 &&
            tu == 0 &&
            mf == 0 &&
            rc == 0 &&
            validPri == "LIGHT_PULSE" &&
            validSec == "PHASE_DASH"
        if (isUntouchedLegacyA || isUntouchedLegacyB || isUntouchedLegacyC) {
          return defaultSlot(cleanSlot)
        }

        val rawCustomName = obj.optString("customName", "Rift Frame")
        val sanitizedName =
          rawCustomName
            .replace(Regex("(?i)^RIFT FRAME\\s*9[ABCDE]$"), "Rift Frame")
            .replace("9A", "Frame A")
            .replace("9B", "Frame B")
            .replace("9C", "Frame C")
            .replace("9D", "Frame D")
            .replace("9E", "Frame E")
            .take(18)
            .ifBlank { "Rift Frame" }
        val cleanName =
          if (aiCount == 0 && sanitizedName.trim().lowercase(Locale.US) in LEGACY_AUTO_FRAME_NAMES) {
            "Rift Frame"
          } else {
            sanitizedName
          }

        CustomShipLoadoutSlot(
          slotId = cleanSlot,
          customName = cleanName,
          speedPts = sp,
          thrustPts = th,
          turnPts = tu,
          maxFluxPts = mf,
          rechargePts = rc,
          primaryArchetype = validPri,
          secondaryType = validSec,
          visualRecipe =
            if (recipeObj != null) {
              CustomHullVisualRecipe.fromJsonString(recipeObj.toString())
            } else {
              defaultSlot(cleanSlot).visualRecipe
            },
          aiGenerationsCount = aiCount,
        ).clampToPointBudget(100)
      } catch (_: Exception) {
        defaultSlot(cleanFallback)
      }
    }
  }
}

private data class SecondaryTuple(
  val title: String,
  val shortLabel: String,
  val cost: Float,
  val cooldown: Float,
  val damage: Float,
  val bounces: Int,
  val recoil: Float,
)

data class PowerUpCodexEntry(
  val id: String,
  val buffTypeIndex: Int,
  val title: String,
  val dropRatePercent: Int,
  val category: String,
  val effectSummary: String,
  val tacticalNote: String,
)

object RiftCodex {
  const val BASE_TOP_SPEED = 380f
  const val SPEED_PER_PT = 8f

  const val BASE_THRUST = 600f
  const val THRUST_PER_PT = 15f

  const val BASE_TURN_RATE = 3.2f
  const val TURN_PER_PT = 0.10f

  const val BASE_MAX_FLUX = 2200f
  const val MAX_FLUX_PER_PT = 80f

  const val BASE_RECHARGE = 210f
  const val RECHARGE_PER_PT = 7f

  val PRIMARY_WEAPON_STATS: Map<String, PrimaryWeaponStats> = CANONICAL_PRIMARY_WEAPON_STATS

  fun getPrimaryWeaponStats(id: String): PrimaryWeaponStats {
    val norm = CustomShipLoadoutSlot.normalizeLegacyPrimaryCode(id)
    return PRIMARY_WEAPON_STATS[norm] ?: PRIMARY_WEAPON_STATS.getValue("LIGHT_PULSE")
  }

  fun resolvePrimaryArchetypeForSpec(spec: ShipSpec): String {
    if (spec.isCustomModularFrame) {
      return CustomShipLoadoutSlot.normalizeLegacyPrimaryCode(activeCustomShipSlot.primaryArchetype)
    }
    return PRIMARY_WEAPON_STATS.values.firstOrNull {
      it.shortLabel.equals(spec.primaryShortLabel, ignoreCase = true) ||
        it.title.equals(spec.primaryTitle, ignoreCase = true)
    }?.id
      ?: when (spec.id) {
        1 -> "SNIPER_RAIL"
        4 -> "HEAVY_PLASMA"
        5 -> "PARALLEL_AUTOCANNON"
        6 -> "NANITE_SWARM"
        7 -> "TRI_PRISM"
        8 -> "TWIN_SCATTER"
        9 -> "ANGLED_PULSE"
        else -> "LIGHT_PULSE"
      }
  }

  val primaryWeaponOptions: List<PrimaryWeaponOption>
    get() = CustomShipLoadoutSlot.PRIMARY_OPTIONS

  val secondaryAbilityOptions: List<SecondaryAbilityOption>
    get() = CustomShipLoadoutSlot.getAllAvailableSecondaryOptions()

  fun getRiftFramePointBudget(pilotLevel: Int, devOverride: Boolean = false): Int =
    com.example.engine.getRiftFramePointBudget(pilotLevel, devOverride)

  fun computeTopSpeed(pts: Int): Float = BASE_TOP_SPEED + pts.coerceIn(0, 30) * SPEED_PER_PT
  fun computeThrust(pts: Int): Float = BASE_THRUST + pts.coerceIn(0, 30) * THRUST_PER_PT
  fun computeTurnRate(pts: Int): Float = BASE_TURN_RATE + pts.coerceIn(0, 30) * TURN_PER_PT
  fun computeMaxFlux(pts: Int): Float = BASE_MAX_FLUX + pts.coerceIn(0, 30) * MAX_FLUX_PER_PT
  fun computeRecharge(pts: Int): Float = BASE_RECHARGE + pts.coerceIn(0, 30) * RECHARGE_PER_PT

  @Volatile
  var activeCustomShipSlot: CustomShipLoadoutSlot = CustomShipLoadoutSlot.defaultSlot("Frame A")

  val customShip9Spec: ShipSpec
    get() = buildShipSpecFromCustomSlot(activeCustomShipSlot)

  fun updateActiveCustomShipSlot(slot: CustomShipLoadoutSlot) {
    val clamped = slot.clampToPointBudget(100)
    activeCustomShipSlot = clamped
    RiftSpriteBaker.updateCustomShip9Sprites(clamped.visualRecipe)
  }

  private fun createCoreBuffRegistry(): MutableMap<String, SpecialBuffRegistryEntry> =
    linkedMapOf(
      "NOVA_RING" to
        SpecialBuffRegistryEntry(
          id = "NOVA_RING",
          buffTypeIndex = 0,
          officialName = "NOVA RING",
          shortLabel = "NOVA",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.TAP_INSTANT,
          strokeColorHex = "#F97316",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#F97316"),
          summary = "Fires 16 1-bounce plasma bolts in a full 360° ring at 0 Flux cost; N stacked crates unleash N staggered 360° Nova waves.",
          isCustomForged = false,
          projectileSpeed = 780f,
          flightDuration = 1.6f,
          damage = 135f,
          blastRadius = 240f,
        ),
      "SHATTER_CONE" to
        SpecialBuffRegistryEntry(
          id = "SHATTER_CONE",
          buffTypeIndex = 1,
          officialName = "SHATTER CONE",
          shortLabel = "SHATTER",
          chargesPerPickup = 2,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#FB7185",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#FB7185"),
          summary = "Unleashes a 2-wave 60° cone of 7 bouncing plasma shards (85 DMG each, 1 wall bounce) at 0 Flux cost.",
          isCustomForged = false,
          projectileSpeed = 860f,
          flightDuration = 1.2f,
          damage = 85f,
          blastRadius = 180f,
          wallBounces = 1,
        ),
      "SEEKER_TORPEDO" to
        SpecialBuffRegistryEntry(
          id = "SEEKER_TORPEDO",
          buffTypeIndex = 2,
          officialName = "SEEKER TORPEDO",
          shortLabel = "SEEKER",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#EF4444",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#EF4444"),
          summary = "Launches a fast predictive homing Seeker Torpedo that leads hostile targets.",
          isCustomForged = false,
          projectileSpeed = 680f,
          flightDuration = 2.5f,
          damage = 680f,
          blastRadius = 160f,
        ),
      "HOLO_PHANTOM" to
        SpecialBuffRegistryEntry(
          id = "HOLO_PHANTOM",
          buffTypeIndex = 3,
          officialName = "HOLO PHANTOM",
          shortLabel = "PHANTOM",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#2DD4BF",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#2DD4BF"),
          summary = "Projects a 6.5s holographic phantom ship along your aim vector that absorbs fire and breaks enemy locks.",
          isCustomForged = false,
          projectileSpeed = 520f,
          flightDuration = 6.5f,
          damage = 0f,
          blastRadius = 200f,
          specialEffect = CustomBuffEffect.CLONE,
        ),
      "STASIS_BARRIER" to
        SpecialBuffRegistryEntry(
          id = "STASIS_BARRIER",
          buffTypeIndex = 4,
          officialName = "STASIS BARRIER",
          shortLabel = "BARRIER",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#38BDF8",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#38BDF8"),
          summary = "Deploys 45.0s tethered cyan hard-light forcefield ahead of your ship; N stacked crates deploy N distinct wall segments.",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 45.0f,
          damage = 0f,
          blastRadius = 220f,
          specialEffect = CustomBuffEffect.BARRIER,
        ),
      "HYPER_SURGE" to
        SpecialBuffRegistryEntry(
          id = "HYPER_SURGE",
          buffTypeIndex = 5,
          officialName = "HYPER SURGE",
          shortLabel = "SURGE",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#F43F5E",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#F43F5E"),
          summary = "Ignites hyper-thrusters for supersonic intercept velocity.",
          isCustomForged = false,
          projectileSpeed = 880f,
          flightDuration = 3.2f,
          damage = 0f,
          blastRadius = 190f,
          specialEffect = CustomBuffEffect.SPEED_BOOST,
        ),
      "SWARM_DRONES" to
        SpecialBuffRegistryEntry(
          id = "SWARM_DRONES",
          buffTypeIndex = 11,
          officialName = "SWARM",
          shortLabel = "SWARM",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#00F5D4",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#00F5D4"),
          summary = "Deploys 5 zig-zagging hunter micro-drones (220 DMG each) that weave onto hostile hulls at 0 Flux cost.",
          isCustomForged = false,
          projectileSpeed = 620f,
          flightDuration = 6.5f,
          damage = 220f,
          blastRadius = 110f,
        ),
      "TRACTOR_BEAM" to
        SpecialBuffRegistryEntry(
          id = "TRACTOR_BEAM",
          buffTypeIndex = 12,
          officialName = "TRACTOR WEB",
          shortLabel = "TRACTOR",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#34D399",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#34D399"),
          summary = "Toggleable gravimetric laser web (75 Flux/s) that slows and pulls a caught hostile hull toward your ship; tap again to shut off and clear.",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 12.0f,
          damage = 0f,
          blastRadius = 560f,
        ),
      "PROX_SEEKER" to
        SpecialBuffRegistryEntry(
          id = "PROX_SEEKER",
          buffTypeIndex = 13,
          officialName = "PROXIMITY WARHEAD",
          shortLabel = "PROX LOCK",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#FACC15",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#FACC15"),
          summary = "Infinite-duration, infinite-bounce warhead with a visible proximity ring; locks onto entering hulls and dynamically switches target lock if another ship enters.",
          isCustomForged = false,
          projectileSpeed = 540f,
          flightDuration = 999f,
          damage = 640f,
          blastRadius = 340f,
        ),
      "LANCE_BEAM" to
        SpecialBuffRegistryEntry(
          id = "LANCE_BEAM",
          buffTypeIndex = 14,
          officialName = "LANCE BEAM",
          shortLabel = "LANCE",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#A855F7",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#A855F7"),
          summary = "Toggleable continuous plasma lance (105 Flux/s) that stops on first target or obstacle hit, deals 260 DMG every 0.5s, scales wider/longer with stacks, and clears on toggle off.",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 12.0f,
          damage = 260f,
          blastRadius = 640f,
        ),
      "CHAKRAM" to
        SpecialBuffRegistryEntry(
          id = "CHAKRAM",
          buffTypeIndex = 15,
          officialName = "CHAKRAM",
          shortLabel = "CHAKRAM",
          chargesPerPickup = 2,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#F59E0B",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#F59E0B"),
          summary = "Launches a high-spin 8-blade kinetic plasma saw-disc (520 Flux damage, 4 wall/barrier bounces, +10% bank bonus) that caroms down corridors at 0 Flux cost.",
          isCustomForged = false,
          projectileSpeed = 760f,
          flightDuration = 3.4f,
          damage = 520f,
          blastRadius = 140f,
          wallBounces = 4,
        ),
      "PLASMA_SHIELD" to
        SpecialBuffRegistryEntry(
          id = "PLASMA_SHIELD",
          buffTypeIndex = 16,
          officialName = "PLASMA SHIELD",
          shortLabel = "PLASMA",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.TAP_INSTANT,
          strokeColorHex = "#FB7185",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#FB7185"),
          summary = "Toggleable superheated crimson-orange corona (85 Flux/s) around your hull dealing 220 DPS to nearby enemies (stacks up to 3x radius & damage).",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 12.0f,
          damage = 220f,
          blastRadius = 210f,
          specialEffect = CustomBuffEffect.NONE,
        ),
      "FLUX_REGEN_AOE" to
        SpecialBuffRegistryEntry(
          id = "FLUX_REGEN_AOE",
          buffTypeIndex = 17,
          officialName = "FLUX CONDUIT",
          shortLabel = "CONDUIT",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.AIM_DIRECTIONAL,
          strokeColorHex = "#34D399",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#34D399"),
          summary = "Projects a 240px allied Flux recharge field (+110 Flux/s for 8.0s, +2.0s per stack up to 3x) with Keep-Caster-Inside aiming.",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 8.0f,
          damage = 0f,
          blastRadius = 240f,
          specialEffect = CustomBuffEffect.NONE,
        ),
      "PICKUP_MAGNET" to
        SpecialBuffRegistryEntry(
          id = "PICKUP_MAGNET",
          buffTypeIndex = 18,
          officialName = "MAGNET FIELD",
          shortLabel = "MAGNET",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.TAP_INSTANT,
          strokeColorHex = "#38BDF8",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#38BDF8"),
          summary = "Passive tractor magnet until death (stacks 1..3) that expands Supply Crate pickup reach and gently pulls nearby crates into your hull.",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 0f,
          damage = 0f,
          blastRadius = 260f,
          specialEffect = CustomBuffEffect.PULL,
        ),
      "DAMAGE_SHIELD" to
        SpecialBuffRegistryEntry(
          id = "DAMAGE_SHIELD",
          buffTypeIndex = 19,
          officialName = "AEGIS PLATING",
          shortLabel = "AEGIS",
          chargesPerPickup = 1,
          aimMode = BuffAimMode.TAP_INSTANT,
          strokeColorHex = "#FACC15",
          fillColorArgb = SpecialBuffRegistryEntry.fillColorFromStroke("#FACC15"),
          summary = "Passive ablative hull plating until death (stacks 1..3) granting 8% / 14% / 20% damage reduction and +5% Max Flux per stack.",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 0f,
          damage = 0f,
          blastRadius = 0f,
          specialEffect = CustomBuffEffect.BARRIER,
        ),
    )

  val BUFF_REGISTRY: MutableMap<String, SpecialBuffRegistryEntry> = createCoreBuffRegistry()

  fun normalizeSpecialBuffId(raw: String): String {
    val clean = raw.trim().uppercase(Locale.US)
    return when (clean) {
      "BURST", "NOVA", "NOVA_RING" -> "NOVA_RING"
      "SHOTGUN", "SHATTER", "SHATTER_CONE" -> "SHATTER_CONE"
      "MISSILE", "SEEKER", "SEEKER_TORPEDO", "THOR" -> "SEEKER_TORPEDO"
      "DECOY", "PHANTOM", "HOLO_PHANTOM" -> "HOLO_PHANTOM"
      "BRICK", "BARRIER", "STASIS_BARRIER" -> "STASIS_BARRIER"
      "ROCKET", "SURGE", "HYPER_SURGE", "PHASE_BLINK" -> "HYPER_SURGE"
      "SWARM", "DRONES", "SWARM_DRONES" -> "SWARM_DRONES"
      "TRACTOR", "TRACTOR_BEAM", "WEB" -> "TRACTOR_BEAM"
      "PROX_MISSILE", "PROX_SEEKER", "PROX_LOCK", "INFINITE_MISSILE" -> "PROX_SEEKER"
      "LANCE", "LANCE_BEAM", "CONTINUOUS_LANCE" -> "LANCE_BEAM"
      "CHAKRAM", "DISC", "SAW_DISC", "PIZZA_DISC" -> "CHAKRAM"
      "PLASMA", "PLASMA_SHIELD", "CORONA" -> "PLASMA_SHIELD"
      "CONDUIT", "FLUX_CONDUIT", "FLUX_REGEN", "FLUX_REGEN_AOE" -> "FLUX_REGEN_AOE"
      "MAGNET", "MAGNET_FIELD", "PICKUP_MAGNET" -> "PICKUP_MAGNET"
      "AEGIS", "AEGIS_PLATING", "DAMAGE_SHIELD" -> "DAMAGE_SHIELD"
      else -> clean
    }
  }

  fun getBuffRegistryEntry(idOrAlias: String): SpecialBuffRegistryEntry? {
    val norm = normalizeSpecialBuffId(idOrAlias)
    return (BUFF_REGISTRY[norm] ?: BUFF_REGISTRY[idOrAlias])?.takeIf { !it.isCustomForged }
  }

  fun getBuffRegistryByIndex(index: Int): SpecialBuffRegistryEntry? {
    return BUFF_REGISTRY.values.firstOrNull { !it.isCustomForged && it.buffTypeIndex == index }
  }

  fun getCustomForgedBuffs(): List<SpecialBuffRegistryEntry> = emptyList()

  fun nextCustomBuffTypeIndex(): Int = 20

  fun registerCustomBuff(@Suppress("UNUSED_PARAMETER") entry: SpecialBuffRegistryEntry) {
    // Retired in BUILD #183: custom-forged buffs are no longer registered.
  }

  fun removeCustomBuff(@Suppress("UNUSED_PARAMETER") id: String) {
    // Retired in BUILD #183: custom-forged buffs are no longer registered.
  }

  fun resetBuffRegistryToDefaults(@Suppress("UNUSED_PARAMETER") preserveCustomForged: Boolean = false) {
    BUFF_REGISTRY.clear()
    BUFF_REGISTRY.putAll(createCoreBuffRegistry())
  }

  fun buildShipSpecFromCustomSlot(slot: CustomShipLoadoutSlot): ShipSpec {
    val spPts = slot.speedPts.coerceIn(0, 30)
    val thPts = slot.thrustPts.coerceIn(0, 30)
    val tuPts = slot.turnPts.coerceIn(0, 30)
    val mfPts = slot.maxFluxPts.coerceIn(0, 30)
    val rcPts = slot.rechargePts.coerceIn(0, 30)

    val topSpd = computeTopSpeed(spPts)
    val thrustVal = computeThrust(thPts)
    val turnVal = computeTurnRate(tuPts)
    val maxFlx = computeMaxFlux(mfPts)
    val rechVal = computeRecharge(rcPts)

    val priPts = slot.primaryPointCost()
    val secPts = slot.secondaryPointCost()

    val priStats = getPrimaryWeaponStats(slot.primaryArchetype)
    val normSec = CustomShipLoadoutSlot.normalizeLegacySecondaryCode(slot.secondaryType)
    val supportsNativeMulti = normSec == "NATIVE_MULTI"
    val extraRepel = if (normSec == "MINE") 1 else 0
    val hasSecBomb = normSec != "NONE"

    val (sTitle, sShort, bCost, bCd, bDmg, bBounces, bRecoil) =
      when (normSec) {
        "NATIVE_MULTI" ->
          SecondaryTuple("Always-On 4-Bolt Multi-Fan (Passive • 0 Flux)", "FAN", 0f, 0.25f, 0f, 0, 0f)
        "PHASE_DASH" ->
          SecondaryTuple("Phase Dash + +35% Overcharge", "PHASE DASH", 320f, 0.65f, 0f, 0, 0f)
        "MINE" ->
          SecondaryTuple("Magnetic Proximity Mines (280 Flux • Max 6)", "PROX MINE", 280f, 0.85f, 620f, 0, 0f)
        "SHATTER_CONE" ->
          SecondaryTuple("Shatter Cone (2x7 Shards)", "SHATTER", 380f, 0.85f, 85f, 1, 260f)
        "CHAKRAM" ->
          SecondaryTuple("Chakram Ricochet Saw-Disc (4 Bounces)", "CHAKRAM", 400f, 0.90f, 520f, 4, 140f)
        "HOLO_PHANTOM" ->
          SecondaryTuple("Holo Phantom Projection (6.5s)", "PHANTOM", 400f, 3.5f, 0f, 0, 0f)
        "SWARM_DRONES" ->
          SecondaryTuple("5-Drone Hunter Swarm", "SWARM", 440f, 1.8f, 220f, 0, 0f)
        "TRACTOR_BEAM" ->
          SecondaryTuple("Tractor Web (75 Flux/s)", "TRACTOR", 0f, 0.35f, 0f, 0, 0f)
        "LANCE_BEAM" ->
          SecondaryTuple("Toggleable Plasma Lance (105 Flux/s)", "LANCE", 0f, 0.35f, 260f, 0, 0f)
        "CLOAK_EMP" ->
          SecondaryTuple("Stealth Cloak + 0-Flux Decloak EMP", "CLOAK", 0f, 4.5f, 0f, 0, 0f)
        "SIEGE" ->
          SecondaryTuple("Siege Warhead (Air-Burst)", "SIEGE", 520f, 1.25f, 780f, 1, 320f)
        "INTERDICTOR_DOME" ->
          SecondaryTuple("Two-Way Stasis (320 Flux • 6.0s)", "STASIS", 320f, 8.5f, 0f, 0, 0f)
        "PLASMA_SHIELD" ->
          SecondaryTuple("Toggleable Plasma Shield (85 Flux/s)", "PLASMA", 0f, 0.35f, 220f, 0, 0f)
        "FLUX_REGEN_AOE" ->
          SecondaryTuple("Flux Conduit Field (320 Flux • 8.0s)", "CONDUIT", 320f, 9.0f, 0f, 0, 0f)
        else ->
          SecondaryTuple("Pure Hull Focus (No Secondary)", "NONE", 0f, 0f, 0f, 0, 0f)
      }

    val cleanHullTitle = slot.customName.trim().ifEmpty { "Rift Frame" }
    return ShipSpec(
      id = 10,
      name = cleanHullTitle,
      role = "Modular Custom Hull (${slot.totalAllocatedPoints()}/100 Pts)",
      tacticalLore = "Pilot-engineered modular Rift Frame combining custom 100-Point stat allocation, curated weapon hardpoints, and procedural 3D chassis geometry.",
      silhouetteDesc = "${slot.visualRecipe.silhouette.replace('_', ' ')} • Prompt: \"${slot.visualRecipe.promptUsed.take(64)}\"",
      weaponSummary = "PRI: ${priStats.shortLabel} (${priStats.fluxCost.toInt()} Flux) • SEC: $sShort" + (if (bCost > 0f) " (${bCost.toInt()} Flux)" else ""),
      primaryTitle = priStats.title,
      secondaryTitle = sTitle,
      primaryShortLabel = priStats.shortLabel,
      secondaryShortLabel = sShort,
      maxFlux = maxFlx,
      rechargeRate = rechVal,
      topSpeed = topSpd,
      afterburnerSpeed = topSpd * 1.32f,
      thrust = thrustVal,
      turnRate = turnVal,
      primaryCost = priStats.fluxCost,
      primaryCooldown = priStats.cooldown,
      primaryDamage = priStats.damagePerBolt,
      primarySpeed = priStats.speed,
      primaryStreams = priStats.streams,
      primarySpreadRad = priStats.spreadRad,
      primaryBounces = priStats.bounces,
      isParallelTwin = priStats.isParallel,
      hasBomb = hasSecBomb,
      bombType = if (hasSecBomb) normSec else "NONE",
      bombCost = bCost,
      bombCooldown = bCd,
      bombDamage = bDmg,
      bombBounces = bBounces,
      bombRecoil = bRecoil,
      supportsNativeMultifire = supportsNativeMulti,
      initialRepels = 2 + extraRepel,
      accentColorHex = 0xFF38BDF8.toInt(),
      speedPts = spPts,
      thrustPts = thPts,
      turnPts = tuPts,
      maxFluxPts = mfPts,
      rechargePts = rcPts,
      primaryPts = priPts,
      secondaryPts = secPts,
      isCustomModularFrame = true,
      activeCustomSlotId = slot.slotId,
    )
  }

  val RIFT_ANOMALIES_CODEX: List<RiftAnomalyCodexEntry> =
    listOf(
      RiftAnomalyCodexEntry(
        id = "plasma_rift",
        title = "PLASMA RIFT",
        classification = "THERMAL HAZARD",
        specBadge = "180px • BURNS FLUX",
        accentHex = "#FB7185",
        effectSummary = "Superheated crimson event horizon that sears ship shields on contact (8% Max Flux/s) and can finish critically low-Flux hulls.",
        tacticalNote = "Use Repel or knockback warheads to shove wounded enemies directly into the crimson core.",
      ),
      RiftAnomalyCodexEntry(
        id = "repulsor_rift",
        title = "REPULSOR RIFT",
        classification = "KINETIC DEFLECTOR",
        specBadge = "180px • SUPERSONIC SLINGSHOT",
        accentHex = "#7DD3FC",
        effectSummary = "Inverted gravimetric field that violently deflects ships outward and slingshots hulls grazing its inner core faster than Afterburner thrust.",
        tacticalNote = "Dive across the inner ice-blue core to catapult across the sector at 1.45x Afterburner speed.",
      ),
      RiftAnomalyCodexEntry(
        id = "gravity_rift",
        title = "GRAVITY RIFT",
        classification = "GROWING SINGULARITY",
        specBadge = "UP TO 440px • TIDAL IMPLOSION",
        accentHex = "#C084FC",
        effectSummary = "Swept full-disc weapon absorption across 0.92x visible radius (+14px per primary bolt, +32px per warhead, +14px per drone/phantom) up to 440px max with crackling rim lightning. At >= 260px swollen mass, drags nearby Crystal Asteroids and Orbital Stations into the core (950/s tidal crush damage -> implosion + Supply Crate + 20.0s respawn + 16-bolt 360° Overload Nova on Stations).",
        tacticalNote = "Feed volleys into a Gravity Rift to swell it past 260px and implode nearby cover or trigger a 16-bolt 360° Station Overload Nova.",
      ),
      RiftAnomalyCodexEntry(
        id = "phase_rift",
        title = "PAIRED PHASE RIFTS",
        classification = "PAIRED TELEPORT",
        specBadge = "A <-> B • MOMENTUM",
        accentHex = "#34D399",
        effectSummary = "Linked Paired Phase Rifts (Phase Rift A & Phase Rift B) that teleport ships, lasers, and warheads across quadrants while preserving 100% velocity.",
        tacticalNote = "Fire Siege Warheads or Chakrams through Phase Rift A to ambush targets near Phase Rift B.",
      ),
      RiftAnomalyCodexEntry(
        id = "chrono_rift",
        title = "CHRONO RIFT",
        classification = "TEMPORAL DILATION",
        specBadge = "45% BULLET TIME • 1.5X SECONDARY CD",
        accentHex = "#FACC15",
        effectSummary = "Amber-gold temporal dilation pocket extending 1.45x beyond its core that slows incoming lasers, warheads, and Swarm Drones to 45% velocity (0.55x lifetime decay) while ships maneuver at 100% full speed and cycle Secondary cooldowns 1.5x faster.",
        tacticalNote = "Weave between slowed enemy volleys inside a Chrono Rift to rapid-cycle Tactical Secondaries and counter-strike.",
      ),
      RiftAnomalyCodexEntry(
        id = "unstable_rift",
        title = "UNSTABLE RIFT",
        classification = "SPACETIME CONVERGENCE",
        specBadge = "10.0s • 1X CORE INSTA-KILL / 3X SHOCKWAVE",
        accentHex = "#FACC15",
        effectSummary = "Formed when ANY two overlapping active Playfield Rifts touch or expand into contact, fusing into a 10.0s unstable spacetime tear. At 0.0s the core (1x Rift radius) insta-kills ships inside it (-25 Live Resonance, floored at 0), while a diminishing shockwave out to 3x Rift radius deals up to 65% Max Flux falloff damage and outward knockback, shattering Crystal Asteroids inside the blast.",
        tacticalNote = "Boost clear of the 1x lethal core immediately and angle outside the 3x shockwave ring before the 10.0s countdown hits 0.0s.",
      ),
    )

  val ANOMALY_CODEX: List<SpatialAnomalyCodexEntry> =
    listOf(
      SpatialAnomalyCodexEntry(
        id = "GRAVITY_RIFT",
        title = "GRAVITY RIFT SINGULARITY",
        badge = "GRAV",
        accentColorHex = 0xFFC084FC,
        radiusRule = "180px..440px Swept Disc • >= 260px Tidal Implosion",
        mechanicsSummary = "Absorbs ordnance across 0.92x visible radius (+14px bolt, +32px warhead, +14px drone/phantom up to 440px) and drags Asteroids, Stations, Debris, and Barriers into a 950/s tidal crush core.",
        tacticalCounterplay = "Slingshot around the outer rim or swell the core >= 260px to implode enemy station cover.",
      ),
      SpatialAnomalyCodexEntry(
        id = "PLASMA_RIFT",
        title = "PLASMA RIFT",
        badge = "PLASMA",
        accentColorHex = 0xFFFB7185,
        radiusRule = "180px Thermal Zone",
        mechanicsSummary = "Superheated crimson event horizon that sears 8% Max Flux/s on contact.",
        tacticalCounterplay = "Knock pursuers into active crimson rifts with Repel.",
      ),
      SpatialAnomalyCodexEntry(
        id = "PHASE_RIFT_PAIR",
        title = "PAIRED PHASE RIFTS (A <-> B)",
        badge = "WARP",
        accentColorHex = 0xFF00F5D4,
        radiusRule = "Paired Aperture",
        mechanicsSummary = "Paired Phase Rifts preserving 100% momentum for ships and ordnance.",
        tacticalCounterplay = "Fire Siege Warheads through Phase Rift A to ambush enemies near Phase Rift B.",
      ),
    )

  private fun createDefaultSignatureShips(): List<ShipSpec> {
    val rail = getPrimaryWeaponStats("SNIPER_RAIL")
    val plasma = getPrimaryWeaponStats("HEAVY_PLASMA")
    val auto = getPrimaryWeaponStats("PARALLEL_AUTOCANNON")
    val nanites = getPrimaryWeaponStats("NANITE_SWARM")
    val prism = getPrimaryWeaponStats("TRI_PRISM")
    val scatter = getPrimaryWeaponStats("TWIN_SCATTER")
    val ricochet = getPrimaryWeaponStats("ANGLED_PULSE")

    return listOf(
      // 1. Pulsar (Interceptor — 100 Pts)
      ShipSpec(
        id = 1,
        name = "Pulsar",
        role = "Interceptor",
        tacticalLore = "Fastest hull in the sector (620 px/s) armed with a 1-bounce rail-laser (+10% bank bonus) and instant 135px Phase Dash.",
        silhouetteDesc = "Forward-swept gold/bronze prongs framing a glowing V-shaped cyan reactor core.",
        weaponSummary = "PRI: ${rail.shortLabel} (${rail.fluxCost.toInt()} Flux • 1 Bounce) • SEC: PHASE DASH (320 Flux • +35% Overcharge)",
        primaryTitle = rail.title,
        secondaryTitle = "Phase Dash (320 Flux • 135px Blink + 0.65s Shield + +35% Next Shot)",
        primaryShortLabel = rail.shortLabel,
        secondaryShortLabel = "PHASE DASH",
        speedPts = 30,
        turnPts = 18,
        rechargePts = 12,
        thrustPts = 5,
        maxFluxPts = 0,
        primaryPts = rail.pointCost,
        secondaryPts = 20,
        maxFlux = computeMaxFlux(0),
        rechargeRate = computeRecharge(12),
        topSpeed = computeTopSpeed(30),
        afterburnerSpeed = computeTopSpeed(30) * 1.32f,
        thrust = computeThrust(5),
        turnRate = computeTurnRate(18),
        primaryCost = rail.fluxCost,
        primaryCooldown = rail.cooldown,
        primaryDamage = rail.damagePerBolt,
        primarySpeed = rail.speed,
        primaryStreams = rail.streams,
        primarySpreadRad = rail.spreadRad,
        primaryBounces = rail.bounces,
        isParallelTwin = rail.isParallel,
        hasBomb = true,
        bombType = "PHASE_DASH",
        bombCost = 320f,
        bombCooldown = 0.65f,
        bombDamage = 0f,
        bombBounces = 0,
        bombRecoil = 0f,
        supportsNativeMultifire = false,
        initialRepels = 2,
        accentColorHex = 0xFF38BDF8.toInt(),
      ),
      // 4. Quasar (Heavy Vanguard — 100 Pts)
      ShipSpec(
        id = 4,
        name = "Quasar",
        role = "Heavy Vanguard",
        tacticalLore = "4,600-Flux dreadnought firing twin heavy plasma cannons and 780-damage 1-bounce Siege Warheads; tap Secondary mid-flight to air-burst on command.",
        silhouetteDesc = "Broad bastion dreadnought with thick gold-trimmed prow plates and twin V-cyan conduits.",
        weaponSummary = "PRI: ${plasma.shortLabel} (${plasma.fluxCost.toInt()} Flux) • SEC: SIEGE WARHEAD (520 Flux • Tap Again to Air-Burst)",
        primaryTitle = plasma.title,
        secondaryTitle = "Siege Warhead (520 Flux • 780 DMG • 1 Bounce • Mid-Flight Air-Burst)",
        primaryShortLabel = plasma.shortLabel,
        secondaryShortLabel = "SIEGE",
        maxFluxPts = 30,
        rechargePts = 20,
        thrustPts = 8,
        turnPts = 5,
        speedPts = 0,
        primaryPts = plasma.pointCost,
        secondaryPts = 25,
        maxFlux = computeMaxFlux(30),
        rechargeRate = computeRecharge(20),
        topSpeed = computeTopSpeed(0),
        afterburnerSpeed = computeTopSpeed(0) * 1.35f,
        thrust = computeThrust(8),
        turnRate = computeTurnRate(5),
        primaryCost = plasma.fluxCost,
        primaryCooldown = plasma.cooldown,
        primaryDamage = plasma.damagePerBolt,
        primarySpeed = plasma.speed,
        primaryStreams = plasma.streams,
        primarySpreadRad = plasma.spreadRad,
        primaryBounces = plasma.bounces,
        isParallelTwin = plasma.isParallel,
        hasBomb = true,
        bombType = "SIEGE",
        bombCost = 520f,
        bombCooldown = 1.25f,
        bombDamage = 780f,
        bombBounces = 1,
        bombRecoil = 320f,
        supportsNativeMultifire = false,
        initialRepels = 2,
        accentColorHex = 0xFFFFB300.toInt(),
      ),
      // 5. Orion (Assault Striker — 100 Pts)
      ShipSpec(
        id = 5,
        name = "Orion",
        role = "Assault Striker",
        tacticalLore = "Agile assault striker firing parallel twin autocannons enhanced by an Always-On 4-Bolt Multi-Fan passive secondary (0 Flux, never turns off; upgrades to 5-stream overdrive with Multi-Shot crates).",
        silhouetteDesc = "Predatory twin-boom manta frame with bronze fangs and a split electric-cyan core.",
        weaponSummary = "PRI: ${auto.shortLabel} (${auto.fluxCost.toInt()} Flux) • SEC: ALWAYS-ON 4-BOLT MULTI-FAN (0 Flux)",
        primaryTitle = auto.title,
        secondaryTitle = "Always-On 4-Bolt Multi-Fan (Passive • 0 Flux)",
        primaryShortLabel = auto.shortLabel,
        secondaryShortLabel = "FAN",
        speedPts = 22,
        thrustPts = 18,
        turnPts = 15,
        maxFluxPts = 8,
        rechargePts = 7,
        primaryPts = auto.pointCost,
        secondaryPts = 15,
        maxFlux = computeMaxFlux(8),
        rechargeRate = computeRecharge(7),
        topSpeed = computeTopSpeed(22),
        afterburnerSpeed = computeTopSpeed(22) * 1.32f,
        thrust = computeThrust(18),
        turnRate = computeTurnRate(15),
        primaryCost = auto.fluxCost,
        primaryCooldown = auto.cooldown,
        primaryDamage = auto.damagePerBolt,
        primarySpeed = auto.speed,
        primaryStreams = auto.streams,
        primarySpreadRad = auto.spreadRad,
        primaryBounces = auto.bounces,
        isParallelTwin = auto.isParallel,
        hasBomb = true,
        bombType = "NATIVE_MULTI",
        bombCost = 0f,
        bombCooldown = 0.25f,
        bombDamage = 0f,
        bombBounces = 0,
        bombRecoil = 0f,
        supportsNativeMultifire = true,
        initialRepels = 2,
        accentColorHex = 0xFF00E5FF.toInt(),
      ),
      // 6. Umbra (Stealth Recon — 100 Pts)
      ShipSpec(
        id = 6,
        name = "Umbra",
        role = "Stealth Recon",
        tacticalLore = "Fires twin Nanites bolts (2x26 hit + stacking DoT up to 6 stacks / 108 DPS over 3.5s), cloaks invisibly (36 Flux/s, 20 Flux entry, 50% cloaked AB drain, 4.5s CD), and unleashes a 0-Flux 360° EMP burst on decloak (-25% Max Flux capped at 650 + 2.0s recharge freeze).",
        silhouetteDesc = "Wide stingray hydrofoil with gold-plated arc emitters and a pulsing V-cyan capacitor.",
        weaponSummary = "PRI: ${nanites.shortLabel} (${nanites.fluxCost.toInt()} Flux • 6x DoT) • SEC: CLOAK (36/s • 4.5s CD) + 0-Flux Decloak EMP (Cap 650)",
        primaryTitle = nanites.title,
        secondaryTitle = "Stealth Cloak (36 Flux/s • 4.5s CD) + 0-Flux Decloak EMP (25% Cap 650 • 2.0s Freeze)",
        primaryShortLabel = nanites.shortLabel,
        secondaryShortLabel = "CLOAK",
        turnPts = 20,
        speedPts = 20,
        rechargePts = 13,
        thrustPts = 6,
        maxFluxPts = 4,
        primaryPts = nanites.pointCost,
        secondaryPts = 25,
        maxFlux = computeMaxFlux(4),
        rechargeRate = computeRecharge(13),
        topSpeed = computeTopSpeed(20),
        afterburnerSpeed = computeTopSpeed(20) * 1.32f,
        thrust = computeThrust(6),
        turnRate = computeTurnRate(20),
        primaryCost = nanites.fluxCost,
        primaryCooldown = nanites.cooldown,
        primaryDamage = nanites.damagePerBolt,
        primarySpeed = nanites.speed,
        primaryStreams = nanites.streams,
        primarySpreadRad = nanites.spreadRad,
        primaryBounces = nanites.bounces,
        isParallelTwin = nanites.isParallel,
        hasBomb = true,
        bombType = "CLOAK_EMP",
        bombCost = 0f,
        bombCooldown = 4.5f,
        bombDamage = 0f,
        bombBounces = 0,
        bombRecoil = 0f,
        supportsNativeMultifire = false,
        initialRepels = 2,
        accentColorHex = 0xFFB388FF.toInt(),
      ),
      // 7. Solaris (Fleet Support — 100 Pts)
      ShipSpec(
        id = 7,
        name = "Solaris",
        role = "Fleet Support",
        tacticalLore = "Balanced fleet anchor armed with a 3-stream Tri-Prism Splitter and a 240px allied Flux Conduit field (+110 Flux/s for 8.0s).",
        silhouetteDesc = "Aggressive X-wing skeletal support frame with bronze capacitor pods and emerald-cyan reactor.",
        weaponSummary = "PRI: ${prism.shortLabel} (${prism.fluxCost.toInt()} Flux) • SEC: FLUX CONDUIT (320 Flux • +110/s • 8.0s)",
        primaryTitle = prism.title,
        secondaryTitle = "Flux Conduit Field (320 Flux • 240px Allied +110 Flux/s • 8.0s)",
        primaryShortLabel = prism.shortLabel,
        secondaryShortLabel = "CONDUIT",
        maxFluxPts = 16,
        rechargePts = 16,
        speedPts = 12,
        thrustPts = 12,
        turnPts = 11,
        primaryPts = prism.pointCost,
        secondaryPts = 21,
        maxFlux = computeMaxFlux(16),
        rechargeRate = computeRecharge(16),
        topSpeed = computeTopSpeed(12),
        afterburnerSpeed = computeTopSpeed(12) * 1.32f,
        thrust = computeThrust(12),
        turnRate = computeTurnRate(11),
        primaryCost = prism.fluxCost,
        primaryCooldown = prism.cooldown,
        primaryDamage = prism.damagePerBolt,
        primarySpeed = prism.speed,
        primaryStreams = prism.streams,
        primarySpreadRad = prism.spreadRad,
        primaryBounces = prism.bounces,
        isParallelTwin = prism.isParallel,
        hasBomb = true,
        bombType = "FLUX_REGEN_AOE",
        bombCost = 320f,
        bombCooldown = 9.0f,
        bombDamage = 0f,
        bombBounces = 0,
        bombRecoil = 0f,
        supportsNativeMultifire = false,
        initialRepels = 2,
        accentColorHex = 0xFF34D399.toInt(),
      ),
      // 8. Manta (Area Denial — 100 Pts)
      ShipSpec(
        id = 8,
        name = "Manta",
        role = "Area Denial",
        tacticalLore = "High-thrust area-denial hull armed with a 4-bolt Scatter Blaster, up to 6 magnetic proximity mines (620 DMG, 165px lunge), and +1 starting Repel.",
        silhouetteDesc = "Armored pincer hull with gold-beveled mandible plates and a twin-cell V-cyan core.",
        weaponSummary = "PRI: ${scatter.shortLabel} (${scatter.fluxCost.toInt()} Flux) • SEC: MAG MINE (280 Flux • 620 DMG • Max 6) +1 Repel",
        primaryTitle = scatter.title,
        secondaryTitle = "Magnetic Proximity Mines (280 Flux • 620 DMG • 165px Lunge • Max 6) +1 Repel",
        primaryShortLabel = scatter.shortLabel,
        secondaryShortLabel = "PROX MINE",
        thrustPts = 30,
        maxFluxPts = 16,
        rechargePts = 12,
        turnPts = 10,
        speedPts = 4,
        primaryPts = scatter.pointCost,
        secondaryPts = 18,
        maxFlux = computeMaxFlux(16),
        rechargeRate = computeRecharge(12),
        topSpeed = computeTopSpeed(4),
        afterburnerSpeed = computeTopSpeed(4) * 1.34f,
        thrust = computeThrust(30),
        turnRate = computeTurnRate(10),
        primaryCost = scatter.fluxCost,
        primaryCooldown = scatter.cooldown,
        primaryDamage = scatter.damagePerBolt,
        primarySpeed = scatter.speed,
        primaryStreams = scatter.streams,
        primarySpreadRad = scatter.spreadRad,
        primaryBounces = scatter.bounces,
        isParallelTwin = scatter.isParallel,
        hasBomb = true,
        bombType = "MINE",
        bombCost = 280f,
        bombCooldown = 0.85f,
        bombDamage = 620f,
        bombBounces = 0,
        bombRecoil = 0f,
        supportsNativeMultifire = false,
        initialRepels = 3,
        accentColorHex = 0xFF66BB6A.toInt(),
      ),
      // 9. Eclipse (Zone Interdictor — 100 Pts)
      ShipSpec(
        id = 9,
        name = "Eclipse",
        role = "Zone Interdictor",
        tacticalLore = "Bank-shot zone controller firing 1-bounce Ricochet Pulse cannons (+10% bank bonus) and anchoring a 6.0s two-way Stasis field (275px radius).",
        silhouetteDesc = "Twin-ringed amethyst gravimetric cruiser with forward containment prongs and a glowing magenta-cyan singularity core.",
        weaponSummary = "PRI: ${ricochet.shortLabel} (${ricochet.fluxCost.toInt()} Flux • 1 Bounce) • SEC: STASIS (320 Flux • 6.0s • 275px)",
        primaryTitle = ricochet.title,
        secondaryTitle = "Two-Way Stasis (320 Flux • 6.0s • 275px • 8.5s CD)",
        primaryShortLabel = ricochet.shortLabel,
        secondaryShortLabel = "STASIS",
        speedPts = 12,
        thrustPts = 12,
        turnPts = 10,
        maxFluxPts = 18,
        rechargePts = 14,
        primaryPts = ricochet.pointCost,
        secondaryPts = 22,
        maxFlux = computeMaxFlux(18),
        rechargeRate = computeRecharge(14),
        topSpeed = computeTopSpeed(12),
        afterburnerSpeed = computeTopSpeed(12) * 1.32f,
        thrust = computeThrust(12),
        turnRate = computeTurnRate(10),
        primaryCost = ricochet.fluxCost,
        primaryCooldown = ricochet.cooldown,
        primaryDamage = ricochet.damagePerBolt,
        primarySpeed = ricochet.speed,
        primaryStreams = ricochet.streams,
        primarySpreadRad = ricochet.spreadRad,
        primaryBounces = ricochet.bounces,
        isParallelTwin = ricochet.isParallel,
        hasBomb = true,
        bombType = "INTERDICTOR_DOME",
        bombCost = 320f,
        bombCooldown = 8.5f,
        bombDamage = 0f,
        bombBounces = 0,
        bombRecoil = 0f,
        supportsNativeMultifire = false,
        initialRepels = 2,
        accentColorHex = 0xFFEC4899.toInt(),
      ),
    )
  }

  var SHIPS: List<ShipSpec> = createDefaultSignatureShips()
    private set

  fun resetShipsToDefaults() {
    val fresh = createDefaultSignatureShips()
    if (SHIPS.size == fresh.size) {
      for (i in fresh.indices) {
        val dst = SHIPS[i]
        val src = fresh[i]
        dst.maxFlux = src.maxFlux
        dst.rechargeRate = src.rechargeRate
        dst.topSpeed = src.topSpeed
        dst.afterburnerSpeed = src.afterburnerSpeed
        dst.thrust = src.thrust
        dst.turnRate = src.turnRate
        dst.primaryCost = src.primaryCost
        dst.primaryCooldown = src.primaryCooldown
        dst.primaryDamage = src.primaryDamage
        dst.primarySpeed = src.primarySpeed
        dst.bombCost = src.bombCost
        dst.bombCooldown = src.bombCooldown
        dst.bombDamage = src.bombDamage
        dst.bombRecoil = src.bombRecoil
      }
    } else {
      SHIPS = fresh
    }
  }

  // Zero-Redundancy 13-Crate Pool (Bucket A: 7 Active = 50% • Bucket B: 6 Enhancers = 50% • Total = 100%)
  val POWERUP_CODEX: List<PowerUpCodexEntry> =
    listOf(
      PowerUpCodexEntry(
        id = "special_swarm_drones",
        buffTypeIndex = 11,
        title = "SWARM (+1 CHARGE • 0 FLUX)",
        dropRatePercent = 8,
        category = "BUCKET A: SPECIAL BUFF SLOT (0 FLUX)",
        effectSummary = "Loads +1 Swarm charge (up to 3) into your Special Buff Button. Launches 5 zig-zagging hunter micro-drones (220 Flux each) at 0 Flux cost!",
        tacticalNote = "Unleash all 5 weaving micro-drones down corridors to overwhelm evasive interceptors!",
      ),
      PowerUpCodexEntry(
        id = "special_shatter_cone",
        buffTypeIndex = 1,
        title = "SHATTER CONE (+2 CHARGES • 0 FLUX)",
        dropRatePercent = 7,
        category = "BUCKET A: SPECIAL BUFF SLOT (0 FLUX)",
        effectSummary = "Loads +2 Shatter Cone charges (up to 4) into your Special Buff Button. Unleashes 2 staggered waves of 7 bouncing shards (85 DMG each, 1 bounce)!",
        tacticalNote = "Bank close-quarters shard waves around corners for +10% ricochet damage!",
      ),
      PowerUpCodexEntry(
        id = "special_chakram",
        buffTypeIndex = 15,
        title = "CHAKRAM (+2 CHARGES • 4 BOUNCES)",
        dropRatePercent = 8,
        category = "BUCKET A: SPECIAL BUFF SLOT (0 FLUX)",
        effectSummary = "Loads +2 Chakram charges (up to 4) into your Special Buff Button. Hurls an 8-blade kinetic plasma saw-disc (520 Flux damage) that bounces up to 4 times off walls and barriers!",
        tacticalNote = "Bank the spinning Chakram off corridor walls to cleave targets on the rebound with +10% bank bonus!",
      ),
      PowerUpCodexEntry(
        id = "special_tractor_beam",
        buffTypeIndex = 12,
        title = "TRACTOR WEB (TOGGLE • 75 FLUX/S)",
        dropRatePercent = 7,
        category = "BUCKET A: SPECIAL BUFF SLOT (ACTIVE TOGGLE)",
        effectSummary = "Projects a gravimetric laser web that slows and pulls a caught hostile hull toward your ship while draining 75 Flux/s. Tap again to turn off and clear.",
        tacticalNote = "Snare fleeing Flux Core carriers or drag targets into close-quarters shatter volleys!",
      ),
      PowerUpCodexEntry(
        id = "special_lance_beam",
        buffTypeIndex = 14,
        title = "LANCE BEAM (TOGGLE • 105 FLUX/S)",
        dropRatePercent = 7,
        category = "BUCKET A: SPECIAL BUFF SLOT (ACTIVE TOGGLE)",
        effectSummary = "Fires a continuous non-penetrating plasma lance (105 Flux/s) that stops on first ship or obstacle hit, deals 260 DMG every 0.5s, scales wider/longer per stack, and clears on toggle off.",
        tacticalNote = "Stack Lance crates before activating for a wide, long-reach thermal cutting beam!",
      ),
      PowerUpCodexEntry(
        id = "special_plasma_shield",
        buffTypeIndex = 16,
        title = "PLASMA SHIELD (TOGGLE • 85 FLUX/S)",
        dropRatePercent = 7,
        category = "BUCKET A: SPECIAL BUFF SLOT (ACTIVE TOGGLE)",
        effectSummary = "Ignites a pulsing crimson-orange plasma corona (210px..270px) around your hull dealing 220 DPS to nearby enemies while draining 85 Flux/s (auto-disables at 150 Flux).",
        tacticalNote = "Dive into close-quarters dogfights with up to 3 stacks to punish interceptors hugging your flanks!",
      ),
      PowerUpCodexEntry(
        id = "special_holo_phantom",
        buffTypeIndex = 3,
        title = "HOLO PHANTOM (+1 CHARGE • 0 FLUX)",
        dropRatePercent = 6,
        category = "BUCKET A: SPECIAL BUFF SLOT (0 FLUX)",
        effectSummary = "Projects a 6.5s mirrored holographic phantom flying along your aim vector that absorbs fire and breaks enemy locks!",
        tacticalNote = "Enemy Swarm drones and bots lock onto your Holo Phantom—aim it across sightlines to break pressure!",
      ),
      PowerUpCodexEntry(
        id = "flux_restore",
        buffTypeIndex = 6,
        title = "FLUX SURGE (+750 FLUX)",
        dropRatePercent = 9,
        category = "BUCKET B: INSTANT SHIP ENHANCER",
        effectSummary = "Instantly restores a fixed +750 Flux (clamped to Max Flux) to your ship's shield and weapon capacitor.",
        tacticalNote = "Grab mid-dogfight to survive heavy volleys without retreating to the Rift Station Sanctuary.",
      ),
      PowerUpCodexEntry(
        id = "repel_charge",
        buffTypeIndex = 7,
        title = "REPEL CHARGE (+1 CHARGE)",
        dropRatePercent = 9,
        category = "BUCKET B: INSTANT SHIP ENHANCER",
        effectSummary = "Adds +1 Repel Shockwave charge (up to 4 max).",
        tacticalNote = "Deflects enemy warheads, mines, drones, and ships within 360px!",
      ),
      PowerUpCodexEntry(
        id = "multi_fire_unlock",
        buffTypeIndex = 8,
        title = "MULTI-SHOT (+25 SHOTS)",
        dropRatePercent = 8,
        category = "BUCKET B: INSTANT SHIP ENHANCER",
        effectSummary = "Unlocks angled multi-shot side barrels on ANY ship for +25 shots (0.60x per bolt on non-native hulls; 5-stream overdrive on Orion)!",
        tacticalNote = "Turns Pulsar into a 3-beam rail prism or Quasar into a 4-stream siege wall!",
      ),
      PowerUpCodexEntry(
        id = "bounce_bullets",
        buffTypeIndex = 9,
        title = "RICOCHET ROUNDS (+1 WALL BOUNCE)",
        dropRatePercent = 8,
        category = "BUCKET B: INSTANT SHIP ENHANCER",
        effectSummary = "Grants +1 wall/obstacle bounce to your primary weapon until death, unlocking the +10% bank-shot damage bonus on reflected hits.",
        tacticalNote = "Bank shots around orbital stations and sector walls for +10% bonus damage!",
      ),
      PowerUpCodexEntry(
        id = "thruster_overclock",
        buffTypeIndex = 10,
        title = "THRUSTER OVERCLOCK (+6% SPD / +8% THR & TURN)",
        dropRatePercent = 8,
        category = "BUCKET B: INSTANT SHIP ENHANCER",
        effectSummary = "Awards +1 Thruster Overclock stack (max 3 until death), granting +6% Top Speed, +8% Thrust, and +8% Turn Rate per stack!",
        tacticalNote = "Stack up to 3x to transform heavy hulls into nimble corner-fighting predators!",
      ),
      PowerUpCodexEntry(
        id = "damage_shield",
        buffTypeIndex = 19,
        title = "AEGIS PLATING (8/14/20% DR + 5% MAX FLUX)",
        dropRatePercent = 8,
        category = "BUCKET B: INSTANT SHIP ENHANCER",
        effectSummary = "Reinforces your hull with ablative armor arcs until death (max 3 stacks), granting 8% / 14% / 20% damage reduction and +5% Max Flux per stack (does not block Unstable Rift Core insta-kills).",
        tacticalNote = "Stack up to 3 plates to gain both damage mitigation and deeper capacitor reserves!",
      ),
    )

  fun getAllTenShips(): List<ShipSpec> = SHIPS + buildShipSpecFromCustomSlot(activeCustomShipSlot)

  fun getAllNineShips(): List<ShipSpec> = getAllTenShips()

  fun getShipById(id: Int): ShipSpec {
    if (id == 10) return buildShipSpecFromCustomSlot(activeCustomShipSlot)
    if (id == 2) return SHIPS.find { it.id == 9 } ?: SHIPS.first()
    if (id == 3) return SHIPS.find { it.id == 5 } ?: SHIPS.first()
    return SHIPS.find { it.id == id } ?: SHIPS.first()
  }
}

```
