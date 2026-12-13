package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import java.util.Locale
import java.util.WeakHashMap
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

  // Pre-allocated zero-allocation fields for paid Rift Shard Flowing Nanocore Wings (skins 1..5)
  private val wingPrimaryColors =
    intArrayOf(
      0xFF00F5D4.toInt(), // 1 = Obsidian Ice-Cyan
      0xFFFACC15.toInt(), // 2 = Sovereign Solar Gold
      0xFFD946EF.toInt(), // 3 = Rift Singularity Violet
      0xFFFB7185.toInt(), // 4 = Crimson Forge Anodized
      0xFFBAE6FD.toInt(), // 5 = Cryo-Titanium
    )
  private val wingDeepColors =
    intArrayOf(
      0xFF0891B2.toInt(),
      0xFFD97706.toInt(),
      0xFF7E22CE.toInt(),
      0xFFBE123C.toInt(),
      0xFF38BDF8.toInt(),
    )
  private val wingCoreColors =
    intArrayOf(
      0xFFE0FFFA.toInt(),
      0xFFFEF9C3.toInt(),
      0xFFFAE8FF.toInt(),
      0xFFFFE4E6.toInt(),
      0xFFF0F9FF.toInt(),
    )
  private val wingPlumePath = Path()
  private val wingLightningPath = Path()
  private val wingBranchPath = Path()
  private val wingBoundsRect = RectF()
  private val wingPlumePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }
  private val wingWispFillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
    }
  private val wingLightningGlowPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }
  private val wingLightningCorePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }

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
  // Pre-allocated zero-GC scratch buffers for Overwatch-style 16-step midpoint-displaced jagged rail lightning
  private val pulsarBoltOffsets = FloatArray(17)
  private val pulsarBoltX = FloatArray(17)
  private val pulsarBoltY = FloatArray(17)
  private val pulsarSisterX = FloatArray(17)
  private val pulsarSisterY = FloatArray(17)
  private val pulsarForkNodes = intArrayOf(3, 6, 9, 12)
  private val shipBevelDepthPaintIndices = intArrayOf(0, 1, 3, 5, 6, 7)

  private class Layer1SilhouetteMask(
    val w: Int,
    val h: Int,
    val inside: BooleanArray,
  )

  private val layer1SilhouetteCache = WeakHashMap<Bitmap, Layer1SilhouetteMask>()
  private val layer1SilhouetteLock = Any()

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
        RiftSpriteBaker.getAuthoredShipArmorLayerBitmap(shipId, skinStyleOverride)
      } else {
        null
      }
    val hasAuthoredArmorLayer = armorBmp != null
    val baseHullBmp = if (hasAuthoredArmorLayer) armorBmp!! else bmp

    val halfBmp = baseHullBmp.width * 0.5f
    if (halfBmp <= 0f) return
    val drawScale = drawSize / baseHullBmp.width.toFloat()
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
    val fxTimeSec = if (tSec >= 0f) tSec else (System.currentTimeMillis() % 100_000L) / 1000f

    // Build true 3D projective perspective matrices (zero per-frame heap allocations):
    // 1) Local ship vertical flip pitch (around lateral Y axis) + aileron roll (around +X flight axis)
    // 2) Optional bounded screen-space pitch tilt (for Hangar close-up inspection without edge-squash)
    val use3dCamera = !lowGraphics && has3dTilt
    if (use3dCamera) {
      val rollDeg = (clampedRoll * 46f).coerceIn(-62f, 62f)
      val climbPitchDeg = (effectiveClimb * 72f).coerceIn(0f, 74f)
      val zLift = -effectiveClimb * drawSize * 0.34f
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

    if (!isCloaked && alphaInt >= 250 && isPaidShardWingsEnabledForSkin(skinStyleOverride) && !lowGraphics) {
      drawFlowingNanocoreWings(
        canvas = canvas,
        cx = cx,
        cy = cy,
        shipRadius = drawSize * 0.46f * altitudeScale,
        headingRad = headingRad,
        vx = 0f,
        vy = 0f,
        skinStyle = skinStyleOverride,
        tSec = fxTimeSec,
        alphaScale = (alphaInt / 255f).coerceIn(0f, 1f),
      )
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

    val depthScale = (drawSize / 128f).coerceIn(0.50f, 2.25f)
    val applySpherical3dVolume = !isCloaked && !lowGraphics && (has3dTilt || hasScreenPitch)
    val tiltMag =
      if (applySpherical3dVolume) {
        (hypot(sinRoll, sinScreenPitch) + effectiveClimb * 0.55f).coerceIn(0f, 1f)
      } else {
        0f
      }
    if (!isCloaked && !lowGraphics && (hasAuthoredArmorLayer || applySpherical3dVolume)) {
      // Sculpted 2.5D/3D beveled chassis thickness stack (active even at rest for Pulsar so armor reads
      // with tangible 3D depth at every spin/tilt angle; zero per-frame allocations)
      val cosHeading = cos(headingRad)
      val sinHeading = sin(headingRad)
      val alphaNorm = alphaInt.coerceIn(0, 255) / 255f
      if (hasAuthoredArmorLayer) {
        val extrudeDx = (-2.8f - sinRoll * 11f - sinScreenPitch * cosHeading * 5f) * depthScale
        val extrudeDy = (3.4f - sinScreenPitch * 13f + effectiveClimb * 6f - sinRoll * sinHeading * 5f) * depthScale
        for (step in 0 until 6) {
          val frac = (6 - step) / 6f
          val rimPaint = shipExtrudeRimPaints[shipBevelDepthPaintIndices[step]]
          val stepAlpha =
            (alphaNorm * (174f + 68f * tiltMag) * (0.74f + 0.045f * step)).roundToInt().coerceIn(0, 242)
          rimPaint.alpha = stepAlpha
          shipExtrudeMatrix.set(shipMatrix)
          shipExtrudeMatrix.postTranslate(extrudeDx * frac, extrudeDy * frac)
          canvas.drawBitmap(baseHullBmp, shipExtrudeMatrix, rimPaint)
        }
      } else {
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
    }

    if (isCloaked) {
      shipAlphaPaint.alpha = 78
      canvas.drawBitmap(bmp, shipMatrix, shipAlphaPaint)
      ringPaint.strokeWidth = 2.2f
      ringPaint.color = Color.argb(165, 179, 136, 255)
      canvas.drawCircle(cx, cy, drawSize * 0.5f, ringPaint)
    } else if (hasAuthoredArmorLayer) {
      // Authored High-Graphics Render inside exact shared transform (Layer 3 purged; FX 100% procedural):
      // Pass A: Normal-mapped orbital-relit Layer-2 Armor Hull (`PBR_RELIGHT_AGSL` / zero-GC fallback)
      //         + subtle upper-left directional rim specular sheen
      // Pass B1: Recessed socket ambient occlusion well + pixel-exact swirling volumetric Rift Core
      // Pass B2: Socket-anchored Overwatch-style 16-step midpoint-displaced jagged rail & wing lightning
      val relightBundle =
        RiftSpriteBaker.getShipRelightBundle(
          shipId = shipId,
          isAllied = true,
          trimStyleOverride = skinStyleOverride,
        )
      RiftSpriteBaker.beginFrameRelightPass(forceReset = false)
      val orbitalBoost = if (applySpherical3dVolume) (0.42f + 0.14f * tiltMag).coerceIn(0.42f, 0.56f) else 0.42f
      val l1OffsetX = (-0.92f - sinRoll * 0.95f + sinScreenPitch * 0.35f) * halfBmp
      val l1OffsetY = (-0.94f - sinScreenPitch * 1.05f - sinRoll * 0.30f) * halfBmp
      val l2OffsetX = (0.96f + sinRoll * 0.88f - sinScreenPitch * 0.32f) * halfBmp
      val l2OffsetY = (0.92f + sinScreenPitch * 0.96f + sinRoll * 0.34f) * halfBmp

      val burnEnergy = computePulsarBurnEnergyFactor(isAfterburner = isAfterburner, speedRatio = speedRatio)
      val clampedAlphaScale = (alphaInt / 255f).coerceIn(0f, 1f)
      val socket = RiftSpriteBaker.getAuthoredShipCoreSocket(shipId)
      val coreCx = baseHullBmp.width * socket.centerXFrac
      val coreCy = baseHullBmp.height * socket.centerYFrac
      val coreR = baseHullBmp.width * socket.radiusFrac * 0.86f

      canvas.save()
      canvas.concat(shipMatrix)

      // Recessed inner-socket ambient occlusion well underneath the swirling energy vortex
      pulsarFillPaint.color = Color.argb((198f * clampedAlphaScale).roundToInt().coerceIn(0, 225), 2, 6, 16)
      canvas.drawCircle(coreCx, coreCy, coreR * 1.02f, pulsarFillPaint)

      // Pass A: Normal-mapped orbital-relit Layer-2 Armor Hull
      RiftSpriteBaker.drawNormalMappedSprite(
        canvas = canvas,
        bundle = relightBundle,
        cx = halfBmp,
        cy = halfBmp,
        drawSize = baseHullBmp.width.toFloat(),
        rotationRad = 0f,
        paintAlpha = alphaInt.coerceIn(0, 255),
        rimDepth = if (applySpherical3dVolume) 1.15f else 0.95f,
        light1WorldX = halfBmp + l1OffsetX,
        light1WorldY = halfBmp + l1OffsetY,
        light1Color = 0xFFE0FAFF.toInt(), // cyan-white upper-left orbital key light
        light1Intensity = orbitalBoost,
        light2WorldX = halfBmp + l2OffsetX,
        light2WorldY = halfBmp + l2OffsetY,
        light2Color = 0xFFF4C9E8.toInt(), // warm gold-violet lower-right orbital fill light
        light2Intensity = (orbitalBoost * 0.65f).coerceIn(0.24f, 0.42f),
      )

      // Subtle upper-left directional rim specular sheen giving armor plates crisp 3D elevation
      val rimSheenAlpha = (clampedAlphaScale * (20f + 22f * tiltMag)).roundToInt().coerceIn(0, 44)
      if (rimSheenAlpha > 2) {
        shipSpecSheenPaint.alpha = rimSheenAlpha
        canvas.drawBitmap(baseHullBmp, -1.15f, -1.15f, shipSpecSheenPaint)
      }

      // Soft recessed inner-socket ambient occlusion collar ring framing the core well
      pulsarStrokePaint.strokeWidth = (coreR * 0.16f).coerceAtLeast(1.2f)
      pulsarStrokePaint.color = Color.argb((156f * clampedAlphaScale).roundToInt().coerceIn(0, 185), 2, 6, 18)
      canvas.drawCircle(coreCx, coreCy, coreR * 0.96f, pulsarStrokePaint)

      // Pass B1: Tightened pixel-exact swirling volumetric Rift Core vortex locked inside the containment ring
      RiftSpriteBaker.drawAuthoredShipSwirlingCoreVortex(
        canvas = canvas,
        cx = coreCx,
        cy = coreCy,
        coreRadius = coreR,
        timeSec = fxTimeSec,
        skinStyle = skinStyleOverride,
        alphaScale = clampedAlphaScale,
        burnEnergy = burnEnergy,
      )

      // Pass B2: Socket-anchored jagged flux-energy lightning clamped strictly inside Layer-1 silhouette bounds
      val silhouetteMask = getOrBuildLayer1SilhouetteMask(baseHullBmp)
      drawPulsarProceduralRailLightning(
        canvas = canvas,
        halfBmp = halfBmp,
        coreCx = coreCx,
        coreCy = coreCy,
        coreR = coreR,
        timeSec = fxTimeSec,
        skinStyle = skinStyleOverride,
        burnEnergy = burnEnergy,
        alphaScale = clampedAlphaScale,
        silhouetteMask = silhouetteMask,
      )
      canvas.restore()
    } else {
      // Single-bitmap fallback for procedural hulls (4..10) & Low Graphics mode
      shipAlphaPaint.alpha = alphaInt.coerceIn(0, 255)
      canvas.drawBitmap(baseHullBmp, shipMatrix, shipAlphaPaint)

      if (applySpherical3dVolume) {
        val tiltSheen =
          ((1f - abs(cosRoll * cosScreenPitch)) * 0.80f + abs(sinRoll * 0.45f - sinScreenPitch * 0.55f) * 0.45f)
            .coerceIn(0f, 1f)
        val sheenAlpha = ((alphaInt / 255f) * (16f + 46f * tiltSheen)).roundToInt().coerceIn(0, 68)
        if (sheenAlpha > 2) {
          shipSpecSheenPaint.alpha = sheenAlpha
          shipExtrudeMatrix.set(shipMatrix)
          shipExtrudeMatrix.postTranslate(sinRoll * 1.35f * depthScale, sinScreenPitch * 1.55f * depthScale)
          canvas.drawBitmap(baseHullBmp, shipExtrudeMatrix, shipSpecSheenPaint)
        }
      }
    }

    if (shipId in 1..10 && !isCloaked && alphaInt > 20 && !hasAuthoredArmorLayer) {
      val fxRadius = drawSize * 0.5f * altitudeScale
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
      )
      canvas.restore()
    }
  }

  /**
   * Computes a smooth `[0f..1f]` Burn / Afterburner & speed energy factor driving Pulsar's centered
   * swirling Rift Core intensity and branching railgun/wing lightning arcs.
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
   * Deterministic integer hash noise returning `[-1f, +1f]`, matching the Overwatch ring's
   * `boltNoise` crackle generator with zero heap allocations.
   */
  private fun pulsarBoltNoise(salt: Int, seed: Int, jitterTick: Int): Float {
    var x = (salt * 73856093) xor (seed * 19349663) xor (jitterTick * 83492791)
    x = (x xor (x ushr 13)) * 1274126177
    x = x xor (x ushr 16)
    return ((x and 0xFFFF).toFloat() / 32767.5f) - 1f
  }

  /**
   * Renders Pulsar's tightened swirling Rift Core and silhouette-clamped jagged flux-energy
   * lightning directly in bitmap-local space (`0..baseHullBmp.width`) for live playfield parity.
   */
  fun drawAuthoredPulsarLiveOverlay(
    canvas: Canvas,
    baseHullBmp: Bitmap,
    speedRatio: Float,
    isAfterburner: Boolean,
    skinStyle: Int,
    timeSec: Float,
    alphaScale: Float = 1f,
  ) {
    val clampedAlpha = alphaScale.coerceIn(0f, 1f)
    if (baseHullBmp.isRecycled || baseHullBmp.width < 8 || clampedAlpha <= 0.02f) return
    val halfBmp = baseHullBmp.width * 0.5f
    val socket = RiftSpriteBaker.getAuthoredShipCoreSocket(1)
    val coreCx = baseHullBmp.width * socket.centerXFrac
    val coreCy = baseHullBmp.height * socket.centerYFrac
    val coreR = baseHullBmp.width * socket.radiusFrac * 0.86f
    val burnEnergy = computePulsarBurnEnergyFactor(isAfterburner = isAfterburner, speedRatio = speedRatio)

    pulsarStrokePaint.strokeWidth = (coreR * 0.16f).coerceAtLeast(1.2f)
    pulsarStrokePaint.color = Color.argb((148f * clampedAlpha).roundToInt().coerceIn(0, 180), 2, 6, 18)
    canvas.drawCircle(coreCx, coreCy, coreR * 0.96f, pulsarStrokePaint)

    RiftSpriteBaker.drawAuthoredShipSwirlingCoreVortex(
      canvas = canvas,
      cx = coreCx,
      cy = coreCy,
      coreRadius = coreR,
      timeSec = timeSec,
      skinStyle = skinStyle,
      alphaScale = clampedAlpha,
      burnEnergy = burnEnergy,
    )

    val silhouetteMask = getOrBuildLayer1SilhouetteMask(baseHullBmp)
    drawPulsarProceduralRailLightning(
      canvas = canvas,
      halfBmp = halfBmp,
      coreCx = coreCx,
      coreCy = coreCy,
      coreR = coreR,
      timeSec = timeSec,
      skinStyle = skinStyle,
      burnEnergy = burnEnergy,
      alphaScale = clampedAlpha,
      silhouetteMask = silhouetteMask,
    )
  }

  /**
   * Populates [pulsarBoltOffsets] with 17 sharply kinked midpoint-displaced perpendicular offsets
   * (`16` segments, recursive steps `8, 4, 2, 1`, `amp *= 0.58f`, alternating sign-biased zig-zag
   * kinks, pinned endpoints `[0] = 0f`, `[16] = 0f`) so bolts read unmistakably as jagged lightning.
   */
  private fun fillPulsarMidpointOffsets(
    maxJitter: Float,
    jitterScale: Float,
    strandSalt: Int,
    seed: Int,
    jitterTick: Int,
  ) {
    pulsarBoltOffsets[0] = 0f
    pulsarBoltOffsets[16] = 0f
    var step = 8
    var amp = maxJitter * jitterScale
    while (step >= 1) {
      var i = 0
      while (i < 16) {
        val mid = i + step
        val avg = (pulsarBoltOffsets[i] + pulsarBoltOffsets[i + step * 2]) * 0.5f
        val rawNoise = pulsarBoltNoise(mid * 31 + step * 17 + strandSalt, seed, jitterTick)
        // Bias micro-steps into crisp alternating zig-zag kinks so bolts never flatten into straight lines
        val kinkSign = if (((mid / step) + jitterTick + strandSalt) and 1 == 0) 1f else -1f
        val shapedNoise =
          if (step <= 2) {
            val mag = 0.42f + 0.58f * abs(rawNoise)
            kinkSign * mag
          } else {
            val mag = 0.28f + 0.72f * abs(rawNoise)
            if (rawNoise >= 0f) mag else -mag
          }
        pulsarBoltOffsets[mid] = avg + shapedNoise * amp
        i += step * 2
      }
      amp *= 0.58f
      step /= 2
    }
    pulsarBoltOffsets[0] = 0f
    pulsarBoltOffsets[16] = 0f
  }

  private fun decodePulsarLayer1OutlineOnce(targetW: Int, targetH: Int): Bitmap? {
    return runCatching {
      val ctxField = RiftSpriteBaker::class.java.getDeclaredField("hubAssetContext")
      ctxField.isAccessible = true
      val ctx = ctxField.get(RiftSpriteBaker) as? Context ?: return@runCatching null
      val resId = ctx.resources.getIdentifier("ship_pulsar_layer1_outline_3d", "drawable", ctx.packageName)
      if (resId == 0) return@runCatching null
      val opts =
        BitmapFactory.Options().apply {
          inScaled = false
          inPreferredConfig = Bitmap.Config.ARGB_8888
        }
      val raw = BitmapFactory.decodeResource(ctx.resources, resId, opts) ?: return@runCatching null
      if (raw.width == targetW && raw.height == targetH) {
        raw
      } else {
        val scaled = Bitmap.createScaledBitmap(raw, targetW, targetH, true)
        if (scaled !== raw) raw.recycle()
        scaled
      }
    }.getOrNull()
  }

  /**
   * Builds and caches a 1px-dilated silhouette mask once per hull [Bitmap] instance using
   * `ship_pulsar_layer1_outline_3d` (when available) combined with `baseHullBmp` alpha (`alpha > 16`),
   * ensuring zero per-frame allocations while keeping all Pulsar lightning inside Layer-1 bounds.
   */
  private fun getOrBuildLayer1SilhouetteMask(baseHullBmp: Bitmap): Layer1SilhouetteMask? {
    val w = baseHullBmp.width
    val h = baseHullBmp.height
    if (w < 8 || h < 8 || baseHullBmp.isRecycled) return null
    synchronized(layer1SilhouetteLock) {
      layer1SilhouetteCache[baseHullBmp]?.let { return it }
    }
    val total = w * h
    val basePixels = IntArray(total)
    baseHullBmp.getPixels(basePixels, 0, w, 0, 0, w, h)
    val rawOpaque = BooleanArray(total)
    for (i in 0 until total) {
      if (((basePixels[i] ushr 24) and 0xFF) > 16) {
        rawOpaque[i] = true
      }
    }
    val layer1Bmp = decodePulsarLayer1OutlineOnce(w, h)
    if (layer1Bmp != null) {
      try {
        val l1Pixels = IntArray(total)
        layer1Bmp.getPixels(l1Pixels, 0, w, 0, 0, w, h)
        for (i in 0 until total) {
          if (((l1Pixels[i] ushr 24) and 0xFF) > 16) {
            rawOpaque[i] = true
          }
        }
      } finally {
        layer1Bmp.recycle()
      }
    }

    // Dilate by 1 pixel (3x3 neighborhood) so lightning hugs the inner armor/outline edge cleanly
    val dilated = BooleanArray(total)
    for (y in 0 until h) {
      val y0 = if (y > 0) y - 1 else 0
      val y1 = if (y + 1 < h) y + 1 else h - 1
      val rowOff = y * w
      for (x in 0 until w) {
        if (!rawOpaque[rowOff + x]) continue
        val x0 = if (x > 0) x - 1 else 0
        val x1 = if (x + 1 < w) x + 1 else w - 1
        for (ny in y0..y1) {
          val nRow = ny * w
          for (nx in x0..x1) {
            dilated[nRow + nx] = true
          }
        }
      }
    }

    val built = Layer1SilhouetteMask(w = w, h = h, inside = dilated)
    synchronized(layer1SilhouetteLock) {
      layer1SilhouetteCache[baseHullBmp]?.let { return it }
      layer1SilhouetteCache[baseHullBmp] = built
      return built
    }
  }

  private fun packPointFloats(x: Float, y: Float): Long =
    (x.toRawBits().toLong() shl 32) or (y.toRawBits().toLong() and 0xFFFFFFFFL)

  private fun unpackPointX(packed: Long): Float = Float.fromBits((packed ushr 32).toInt())

  private fun unpackPointY(packed: Long): Float = Float.fromBits((packed and 0xFFFFFFFFL).toInt())

  private fun isPointInsideLayer1Mask(x: Float, y: Float, mask: Layer1SilhouetteMask): Boolean {
    val ix = x.toInt()
    val iy = y.toInt()
    if (ix < 0 || ix >= mask.w || iy < 0 || iy >= mask.h) return false
    return mask.inside[iy * mask.w + ix]
  }

  /**
   * Zero-allocation clamp that packs the resulting `(x, y)` floats into a `Long`. If `(ptX, ptY)`
   * falls outside the cached Layer-1 silhouette mask, performs 5 binary-search steps from
   * `(anchorX, anchorY)` toward `(ptX, ptY)` to find the furthest point still inside the hull bounds.
   */
  private fun clampPointToLayer1Silhouette(
    ptX: Float,
    ptY: Float,
    anchorX: Float,
    anchorY: Float,
    halfBmp: Float,
    mask: Layer1SilhouetteMask?,
  ): Long {
    if (mask == null || halfBmp <= 0f) return packPointFloats(ptX, ptY)
    if (isPointInsideLayer1Mask(ptX, ptY, mask)) return packPointFloats(ptX, ptY)
    var lo = 0f
    var hi = 1f
    val dx = ptX - anchorX
    val dy = ptY - anchorY
    for (iter in 0 until 5) {
      val mid = (lo + hi) * 0.5f
      val tx = anchorX + dx * mid
      val ty = anchorY + dy * mid
      if (isPointInsideLayer1Mask(tx, ty, mask)) {
        lo = mid
      } else {
        hi = mid
      }
    }
    return packPointFloats(anchorX + dx * lo, anchorY + dy * lo)
  }

  /**
   * Resolves 17 jagged bolt vertices along `(sx, sy) -> (ex, ey)` into pre-allocated `[outX, outY]`,
   * clamping every displaced vertex strictly inside [silhouetteMask] with zero heap allocations.
   */
  private fun resolvePulsarBoltStrand(
    sx: Float,
    sy: Float,
    ex: Float,
    ey: Float,
    dirX: Float,
    dirY: Float,
    perpX: Float,
    perpY: Float,
    conduitLen: Float,
    maxJitter: Float,
    jitterScale: Float,
    strandSalt: Int,
    seed: Int,
    jitterTick: Int,
    halfBmp: Float,
    silhouetteMask: Layer1SilhouetteMask?,
    outX: FloatArray,
    outY: FloatArray,
  ) {
    fillPulsarMidpointOffsets(maxJitter, jitterScale, strandSalt, seed, jitterTick)
    outX[0] = sx
    outY[0] = sy
    for (s in 1..16) {
      val t = s / 16f
      val baseX = sx + (ex - sx) * t
      val baseY = sy + (ey - sy) * t
      val candX: Float
      val candY: Float
      if (s == 16) {
        candX = baseX
        candY = baseY
      } else {
        val envelope = sin(t * PI.toFloat()).coerceAtLeast(0.18f)
        val tangJitter = pulsarBoltNoise(s * 53 + strandSalt * 11, seed, jitterTick) * conduitLen * 0.015f * jitterScale
        val perpDisp = pulsarBoltOffsets[s] * envelope
        candX = baseX + dirX * tangJitter + perpX * perpDisp
        candY = baseY + dirY * tangJitter + perpY * perpDisp
      }
      val anchorX: Float
      val anchorY: Float
      if (silhouetteMask != null && isPointInsideLayer1Mask(baseX, baseY, silhouetteMask)) {
        anchorX = baseX
        anchorY = baseY
      } else {
        anchorX = outX[s - 1]
        anchorY = outY[s - 1]
      }
      val clamped = clampPointToLayer1Silhouette(candX, candY, anchorX, anchorY, halfBmp, silhouetteMask)
      outX[s] = unpackPointX(clamped)
      outY[s] = unpackPointY(clamped)
    }
  }

  /**
   * Draws a single crisp Overwatch-ring 16-step midpoint-displaced jagged bolt (delicate low-alpha
   * tinted halo <= 0.36f, crisp electric mid-tone filament, razor-thin bright core — zero thick
   * marker smear) + fine intertwined sister strand + 3-segment jagged diagonal forks at nodes
   * `4, 8, 12`, strictly clamped inside [silhouetteMask] with zero per-frame allocations.
   */
  private fun drawPulsarConduitBolt(
    canvas: Canvas,
    sx: Float,
    sy: Float,
    ex: Float,
    ey: Float,
    seed: Int,
    jitterTick: Int,
    intensity: Float,
    clampedBurn: Float,
    clampedAlpha: Float,
    halfBmp: Float,
    outerColor: Int,
    midColor: Int,
    sisterMidColor: Int,
    coreColor: Int,
    silhouetteMask: Layer1SilhouetteMask?,
  ) {
    if (intensity <= 0.04f) return
    val clampedEnd = clampPointToLayer1Silhouette(ex, ey, sx, sy, halfBmp, silhouetteMask)
    val endX = unpackPointX(clampedEnd)
    val endY = unpackPointY(clampedEnd)
    val dx = endX - sx
    val dy = endY - sy
    val len = hypot(dx, dy)
    if (len <= 2f) return
    val dirX = dx / len
    val dirY = dy / len
    val perpX = -dirY
    val perpY = dirX

    val maxJitter = halfBmp * (0.068f + 0.028f * clampedBurn)
    val haloStroke = (halfBmp * (0.015f + 0.005f * clampedBurn)).coerceAtLeast(1.4f)
    val midStroke = (halfBmp * (0.0080f + 0.0028f * clampedBurn)).coerceAtLeast(0.90f)
    val coreStroke = (halfBmp * 0.0042f).coerceAtLeast(0.55f)

    val haloAlphaFrac = ((0.18f + 0.16f * clampedBurn) * intensity * clampedAlpha).coerceIn(0.04f, 0.36f)
    val midAlphaFrac = ((0.76f + 0.20f * clampedBurn) * intensity * clampedAlpha).coerceIn(0.14f, 0.96f)
    val coreAlphaFrac = ((0.90f + 0.09f * clampedBurn) * intensity * clampedAlpha).coerceIn(0.20f, 0.99f)

    val outR = Color.red(outerColor)
    val outG = Color.green(outerColor)
    val outB = Color.blue(outerColor)
    val midR = Color.red(midColor)
    val midG = Color.green(midColor)
    val midB = Color.blue(midColor)
    val sisR = Color.red(sisterMidColor)
    val sisG = Color.green(sisterMidColor)
    val sisB = Color.blue(sisterMidColor)
    val coreR = Color.red(coreColor)
    val coreG = Color.green(coreColor)
    val coreB = Color.blue(coreColor)

    // 1. Primary 16-step jagged bolt (delicate halo <= 0.36 alpha -> crisp electric filament -> razor core)
    resolvePulsarBoltStrand(
      sx = sx,
      sy = sy,
      ex = endX,
      ey = endY,
      dirX = dirX,
      dirY = dirY,
      perpX = perpX,
      perpY = perpY,
      conduitLen = len,
      maxJitter = maxJitter,
      jitterScale = 1.0f,
      strandSalt = 13,
      seed = seed,
      jitterTick = jitterTick,
      halfBmp = halfBmp,
      silhouetteMask = silhouetteMask,
      outX = pulsarBoltX,
      outY = pulsarBoltY,
    )

    pulsarStrokePaint.strokeWidth = haloStroke
    pulsarStrokePaint.color = Color.argb((haloAlphaFrac * 255f).roundToInt().coerceIn(0, 92), outR, outG, outB)
    for (s in 1..16) {
      canvas.drawLine(pulsarBoltX[s - 1], pulsarBoltY[s - 1], pulsarBoltX[s], pulsarBoltY[s], pulsarStrokePaint)
    }

    pulsarStrokePaint.strokeWidth = midStroke
    pulsarStrokePaint.color = Color.argb((midAlphaFrac * 255f).roundToInt().coerceIn(0, 255), midR, midG, midB)
    for (s in 1..16) {
      canvas.drawLine(pulsarBoltX[s - 1], pulsarBoltY[s - 1], pulsarBoltX[s], pulsarBoltY[s], pulsarStrokePaint)
    }

    pulsarStrokePaint.strokeWidth = coreStroke
    pulsarStrokePaint.color = Color.argb((coreAlphaFrac * 255f).roundToInt().coerceIn(0, 255), coreR, coreG, coreB)
    for (s in 1..16) {
      canvas.drawLine(pulsarBoltX[s - 1], pulsarBoltY[s - 1], pulsarBoltX[s], pulsarBoltY[s], pulsarStrokePaint)
    }

    // 2. Crisp intertwined sister filament (NO outer marker stroke — crisp filament + razor core only)
    resolvePulsarBoltStrand(
      sx = sx,
      sy = sy,
      ex = endX,
      ey = endY,
      dirX = dirX,
      dirY = dirY,
      perpX = perpX,
      perpY = perpY,
      conduitLen = len,
      maxJitter = maxJitter,
      jitterScale = 0.72f,
      strandSalt = 97,
      seed = seed,
      jitterTick = jitterTick,
      halfBmp = halfBmp,
      silhouetteMask = silhouetteMask,
      outX = pulsarSisterX,
      outY = pulsarSisterY,
    )

    pulsarStrokePaint.strokeWidth = (midStroke * 0.68f).coerceAtLeast(0.65f)
    pulsarStrokePaint.color = Color.argb((midAlphaFrac * 0.62f * 255f).roundToInt().coerceIn(0, 255), sisR, sisG, sisB)
    for (s in 1..16) {
      canvas.drawLine(pulsarSisterX[s - 1], pulsarSisterY[s - 1], pulsarSisterX[s], pulsarSisterY[s], pulsarStrokePaint)
    }

    pulsarStrokePaint.strokeWidth = (coreStroke * 0.68f).coerceAtLeast(0.45f)
    pulsarStrokePaint.color = Color.argb((coreAlphaFrac * 0.66f * 255f).roundToInt().coerceIn(0, 255), coreR, coreG, coreB)
    for (s in 1..16) {
      canvas.drawLine(pulsarSisterX[s - 1], pulsarSisterY[s - 1], pulsarSisterX[s], pulsarSisterY[s], pulsarStrokePaint)
    }

    // 3. Sharp 3-segment jagged diagonal forks branching off nodes 3, 6, 9, 12 (+ secondary Burn twigs), clamped inside Layer-1 bounds
    val forkMidStroke = (midStroke * 0.74f).coerceAtLeast(0.68f)
    val forkCoreStroke = (coreStroke * 0.74f).coerceAtLeast(0.48f)
    val forkReachScale = 0.74f + 0.52f * clampedBurn
    val forkMidAlpha = (0.76f * intensity * clampedAlpha).coerceIn(0.10f, 0.92f)
    val forkCoreAlpha = (0.90f * intensity * clampedAlpha).coerceIn(0.16f, 0.96f)

    for (nodeIdx in pulsarForkNodes) {
      // At cruise energy, forks dance selectively across nodes; during Burn all nodes crackle outward
      val forkGate = pulsarBoltNoise(nodeIdx * 47 + 19, seed, jitterTick)
      if (clampedBurn < 0.40f && forkGate < -0.25f) continue

      val baseX = pulsarBoltX[nodeIdx]
      val baseY = pulsarBoltY[nodeIdx]
      val dirFwd = if (pulsarBoltNoise(nodeIdx * 71 + 3, seed, jitterTick) >= -0.30f) 1f else -1f
      val dirSide = if (pulsarBoltNoise(nodeIdx * 89 + 7, seed, jitterTick) >= 0f) 1f else -1f
      val fwdReach = len * (0.16f * forkReachScale) * dirFwd
      val sideReach = halfBmp * (0.115f * forkReachScale) * dirSide

      var prevX = baseX
      var prevY = baseY
      var twigOriginX = baseX
      var twigOriginY = baseY
      var hasTwigOrigin = false
      for (segIdx in 1..3) {
        val ft = segIdx / 3f
        val zigzag = if (segIdx and 1 == 1) 1f else -1f
        val fwdJit = pulsarBoltNoise(nodeIdx * 101 + segIdx * 29, seed, jitterTick) * len * 0.036f
        val sideJit =
          (pulsarBoltNoise(nodeIdx * 131 + segIdx * 43, seed, jitterTick) * 0.55f + zigzag * 0.45f) * halfBmp * 0.038f
        val candX = baseX + dirX * (fwdReach * ft + fwdJit) + perpX * (sideReach * ft + sideJit)
        val candY = baseY + dirY * (fwdReach * ft + fwdJit) + perpY * (sideReach * ft + sideJit)
        val clampedFork = clampPointToLayer1Silhouette(candX, candY, prevX, prevY, halfBmp, silhouetteMask)
        val nextX = unpackPointX(clampedFork)
        val nextY = unpackPointY(clampedFork)
        if (hypot(nextX - prevX, nextY - prevY) < 0.6f) break
        val decay = 1.0f - (segIdx - 1) * 0.20f

        pulsarStrokePaint.strokeWidth = forkMidStroke * decay
        pulsarStrokePaint.color = Color.argb((forkMidAlpha * decay * 255f).roundToInt().coerceIn(0, 255), sisR, sisG, sisB)
        canvas.drawLine(prevX, prevY, nextX, nextY, pulsarStrokePaint)

        pulsarStrokePaint.strokeWidth = forkCoreStroke * decay
        pulsarStrokePaint.color = Color.argb((forkCoreAlpha * decay * 255f).roundToInt().coerceIn(0, 255), coreR, coreG, coreB)
        canvas.drawLine(prevX, prevY, nextX, nextY, pulsarStrokePaint)

        if (segIdx == 2) {
          twigOriginX = nextX
          twigOriginY = nextY
          hasTwigOrigin = true
        }
        prevX = nextX
        prevY = nextY
      }

      // Secondary Burn twig branching sharply off mid-fork for unmistakable crackling energy
      if (hasTwigOrigin && clampedBurn > 0.32f) {
        val twigSide = -dirSide
        val tCandX = twigOriginX + dirX * (len * 0.065f * dirFwd) + perpX * (halfBmp * 0.062f * twigSide)
        val tCandY = twigOriginY + dirY * (len * 0.065f * dirFwd) + perpY * (halfBmp * 0.062f * twigSide)
        val clampedTwig = clampPointToLayer1Silhouette(tCandX, tCandY, twigOriginX, twigOriginY, halfBmp, silhouetteMask)
        val tx = unpackPointX(clampedTwig)
        val ty = unpackPointY(clampedTwig)
        if (hypot(tx - twigOriginX, ty - twigOriginY) >= 0.8f) {
          pulsarStrokePaint.strokeWidth = forkMidStroke * 0.56f
          pulsarStrokePaint.color = Color.argb((forkMidAlpha * 0.65f * 255f).roundToInt().coerceIn(0, 255), midR, midG, midB)
          canvas.drawLine(twigOriginX, twigOriginY, tx, ty, pulsarStrokePaint)
          pulsarStrokePaint.strokeWidth = forkCoreStroke * 0.56f
          pulsarStrokePaint.color = Color.argb((forkCoreAlpha * 0.70f * 255f).roundToInt().coerceIn(0, 255), coreR, coreG, coreB)
          canvas.drawLine(twigOriginX, twigOriginY, tx, ty, pulsarStrokePaint)
        }
      }
    }
  }

  /**
   * Renders zero-allocation jagged flux-energy lightning bolts and branches coursing outward from
   * Pulsar's Rift Core into its twin forward railgun prongs, swept port/starboard wings, and mid-aft
   * hull body, strictly clamped inside Layer-1 bounds and surging brighter during Burn / Afterburner.
   */
  private fun drawPulsarProceduralRailLightning(
    canvas: Canvas,
    halfBmp: Float,
    coreCx: Float,
    coreCy: Float,
    coreR: Float,
    timeSec: Float,
    skinStyle: Int,
    burnEnergy: Float,
    alphaScale: Float,
    silhouetteMask: Layer1SilhouetteMask?,
  ) {
    val clampedAlpha = alphaScale.coerceIn(0f, 1f)
    if (halfBmp <= 2f || clampedAlpha <= 0.02f) return
    val clampedBurn = burnEnergy.coerceIn(0f, 1f)

    val outerColor: Int
    val midColor: Int
    val sisterMidColor: Int
    val coreColor: Int
    when (skinStyle.coerceIn(0, 5)) {
      1 -> { // Obsidian Ice-Cyan
        outerColor = 0xFF0284C7.toInt()
        midColor = 0xFF00F5D4.toInt()
        sisterMidColor = 0xFF38BDF8.toInt()
        coreColor = 0xFFF0F9FF.toInt()
      }
      2 -> { // Sovereign Solar Gold
        outerColor = 0xFFD97706.toInt()
        midColor = 0xFFFACC15.toInt()
        sisterMidColor = 0xFFFDE047.toInt()
        coreColor = 0xFFFEF9C3.toInt()
      }
      3 -> { // Rift Singularity Violet
        outerColor = 0xFF7E22CE.toInt()
        midColor = 0xFFE879F9.toInt()
        sisterMidColor = 0xFFC084FC.toInt()
        coreColor = 0xFFF0F9FF.toInt()
      }
      4 -> { // Crimson Forge
        outerColor = 0xFFBE123C.toInt()
        midColor = 0xFFFB7185.toInt()
        sisterMidColor = 0xFFF59E0B.toInt()
        coreColor = 0xFFF0F9FF.toInt()
      }
      5 -> { // Cryo-Titanium
        outerColor = 0xFF0369A1.toInt()
        midColor = 0xFF38BDF8.toInt()
        sisterMidColor = 0xFF7DD3FC.toInt()
        coreColor = 0xFFF0F9FF.toInt()
      }
      else -> { // 0 = Default Pulsar: Overwatch sky-cyan outer + #00F5D4 electric body + #F0F9FF core
        outerColor = 0xFF0284C7.toInt()
        midColor = 0xFF00F5D4.toInt()
        sisterMidColor = 0xFF38BDF8.toInt()
        coreColor = 0xFFF0F9FF.toInt()
      }
    }

    val jitterTick = (timeSec * (16f + 10f * clampedBurn)).toInt()
    val waveOmega = 2.85f + 1.35f * clampedBurn

    // 1. Twin forward railgun prongs anchored on the core socket rim (coreCx + coreR * 0.90f -> halfBmp * 1.78f)
    val railStartX = coreCx + coreR * 0.90f
    val railTipX = halfBmp * 1.78f
    for (sideIdx in 0..1) {
      val side = if (sideIdx == 0) -1f else 1f
      val wave = 0.5f + 0.5f * sin(timeSec * waveOmega + sideIdx * PI.toFloat())
      val cruiseIntensity = 0.24f + ((wave - 0.12f) / 0.88f).coerceIn(0f, 1f) * 0.52f
      val burnIntensity = 0.78f + 0.22f * wave
      val intensity = cruiseIntensity + (burnIntensity - cruiseIntensity) * clampedBurn
      val reach = (0.76f + 0.14f * wave + 0.10f * clampedBurn).coerceIn(0.68f, 1.0f)

      val sx = coreCx + coreR * 0.88f
      val sy = coreCy + side * coreR * 0.62f
      val ex = railStartX + (railTipX - railStartX) * reach
      val ey = coreCy + side * (coreR * 0.64f + halfBmp * 0.048f * reach)

      drawPulsarConduitBolt(
        canvas = canvas,
        sx = sx,
        sy = sy,
        ex = ex,
        ey = ey,
        seed = 107 + sideIdx * 53,
        jitterTick = jitterTick,
        intensity = intensity,
        clampedBurn = clampedBurn,
        clampedAlpha = clampedAlpha,
        halfBmp = halfBmp,
        outerColor = outerColor,
        midColor = midColor,
        sisterMidColor = sisterMidColor,
        coreColor = coreColor,
        silhouetteMask = silhouetteMask,
      )
    }

    // 2. Swept port & starboard wing conduits anchored on the socket rim along Pulsar's forward-swept wing spars
    val wingStartX = coreCx + halfBmp * 0.02f
    val wingTipX = coreCx + halfBmp * 0.28f
    for (sideIdx in 0..1) {
      val side = if (sideIdx == 0) -1f else 1f
      val wave = 0.5f + 0.5f * sin(timeSec * (waveOmega * 0.92f) + 1.57f + sideIdx * PI.toFloat())
      val cruiseIntensity = 0.22f + ((wave - 0.15f) / 0.85f).coerceIn(0f, 1f) * 0.48f
      val burnIntensity = 0.74f + 0.26f * wave
      val intensity = cruiseIntensity + (burnIntensity - cruiseIntensity) * clampedBurn
      val reach = (0.74f + 0.16f * wave + 0.10f * clampedBurn).coerceIn(0.66f, 1.0f)

      val wx0 = wingStartX
      val wy0 = coreCy + side * coreR * 0.88f
      val wx1 = wingStartX + (wingTipX - wingStartX) * reach
      val wy1 = wy0 + side * (halfBmp * 0.48f * reach)

      drawPulsarConduitBolt(
        canvas = canvas,
        sx = wx0,
        sy = wy0,
        ex = wx1,
        ey = wy1,
        seed = 233 + sideIdx * 67,
        jitterTick = jitterTick,
        intensity = intensity,
        clampedBurn = clampedBurn,
        clampedAlpha = clampedAlpha,
        halfBmp = halfBmp,
        outerColor = outerColor,
        midColor = midColor,
        sisterMidColor = sisterMidColor,
        coreColor = coreColor,
        silhouetteMask = silhouetteMask,
      )
    }

    // 3. Central body & aft hull flux arcs coursing from the Rift Core back into Pulsar's armored chassis flanks
    for (sideIdx in 0..1) {
      val side = if (sideIdx == 0) -1f else 1f
      val wave = 0.5f + 0.5f * sin(timeSec * (waveOmega * 1.08f) + 0.78f + sideIdx * PI.toFloat())
      val cruiseIntensity = 0.18f + ((wave - 0.20f) / 0.80f).coerceIn(0f, 1f) * 0.44f
      val burnIntensity = 0.70f + 0.30f * wave
      val intensity = cruiseIntensity + (burnIntensity - cruiseIntensity) * clampedBurn
      val reach = (0.72f + 0.16f * wave + 0.12f * clampedBurn).coerceIn(0.64f, 1.0f)

      val bx0 = coreCx - coreR * 0.68f
      val by0 = coreCy + side * coreR * 0.54f
      val bx1 = bx0 - halfBmp * (0.34f * reach)
      val by1 = by0 + side * (halfBmp * 0.24f * reach)

      drawPulsarConduitBolt(
        canvas = canvas,
        sx = bx0,
        sy = by0,
        ex = bx1,
        ey = by1,
        seed = 389 + sideIdx * 79,
        jitterTick = jitterTick,
        intensity = intensity,
        clampedBurn = clampedBurn,
        clampedAlpha = clampedAlpha,
        halfBmp = halfBmp,
        outerColor = outerColor,
        midColor = midColor,
        sisterMidColor = sisterMidColor,
        coreColor = coreColor,
        silhouetteMask = silhouetteMask,
      )
    }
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
   * Returns `true` when [shipId] is currently rendered using an authored bitmap sprite rather than
   * the procedural hull renderer (currently Pulsar in High Graphics mode).
   */
  fun isAuthoredShipSpriteActive(shipId: Int, lowGraphics: Boolean): Boolean =
    shipId == 1 && !lowGraphics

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
  ) {
    val clampedAlpha = alphaScale.coerceIn(0f, 1f)
    if (shipId !in 1..10 || radius <= 1f || clampedAlpha <= 0.02f) return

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
    val mainPlumeBase = radius * (0.16f + 0.24f * cruiseThrottle) * boostLenMult
    val auxPlumeBase = radius * (0.12f + 0.19f * cruiseThrottle) * boostLenMult
    val widthScale = radius * (1f + 0.16f * speedFrac) * boostWidthMult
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
          rootX = if (isInner) -radius * 0.68f else -radius * 0.45f,
          rootY = side * radius * (if (isInner) 0.170f else 0.536f),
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
        4 -> { // Quasar (ship_quasar_3d)
          centerRootX = -radius * 0.70f
          centerHalfW = 0.058f
          flankRootX = -radius * 0.73f
          flankRootY = 0.176f
          flankHalfW = 0.062f
        }
        5 -> { // Orion (ship_orion_3d)
          centerRootX = -radius * 0.82f
          centerHalfW = 0.076f
          flankRootX = -radius * 0.75f
          flankRootY = 0.244f
          flankHalfW = 0.068f
        }
        6 -> { // Umbra (ship_umbra_3d)
          centerRootX = -radius * 0.72f
          centerHalfW = 0.066f
          flankRootX = -radius * 0.67f
          flankRootY = 0.190f
          flankHalfW = 0.060f
        }
        7 -> { // Solaris (ship_solaris_3d)
          centerRootX = -radius * 0.74f
          centerHalfW = 0.064f
          flankRootX = -radius * 0.72f
          flankRootY = 0.200f
          flankHalfW = 0.064f
        }
        8 -> { // Manta (ship_manta_3d)
          centerRootX = -radius * 0.71f
          centerHalfW = 0.056f
          flankRootX = -radius * 0.74f
          flankRootY = 0.184f
          flankHalfW = 0.066f
        }
        9 -> { // Eclipse (ship_eclipse_3d)
          centerRootX = -radius * 0.62f
          centerHalfW = 0.056f
          flankRootX = -radius * 0.62f
          flankRootY = 0.180f
          flankHalfW = 0.060f
        }
        else -> { // Rift Frame (10, ship_rift_frame_3d)
          centerRootX = -radius * 0.82f
          centerHalfW = 0.070f
          flankRootX = -radius * 0.74f
          flankRootY = 0.184f
          flankHalfW = 0.058f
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
          rootY = sideSign * radius * flankRootY,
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

    // 2. Subtle, Calm Translucent Core Breathing Glow ONLY — skipped cleanly when authored Layer 3
    //    core FX is rendered directly so the authored Rift Core vortex shines unobstructed
    if (skipProceduralCoreGlow) return
    val coreBoost =
      when {
        isPhaseShieldActive && isAfterburner -> 1.28f
        isPhaseShieldActive -> 1.22f
        isAfterburner -> 1.12f
        else -> 1.0f
      }
    val coreBreath = 0.78f + 0.22f * (0.5f + 0.5f * sin(tSec * 1.8f + shipId * 0.55f))
    val coreR = radius * (0.185f + 0.006f * sin(tSec * 1.6f + shipId * 0.4f))

    val rimR = if (isPhaseShieldActive) 192 else midR
    val rimG = if (isPhaseShieldActive) 132 else midG
    val rimB = if (isPhaseShieldActive) 252 else midB

    if (!lowGraphics) {
      // Soft translucent ambient corona hugging the central core rim (never opaque)
      val outerGlowAlpha = (32f * coreBoost * coreBreath * clampedAlpha).roundToInt().coerceIn(0, 80)
      pulsarFillPaint.color = Color.argb(outerGlowAlpha, outR, outG, outB)
      canvas.drawCircle(0f, 0f, coreR * 1.26f, pulsarFillPaint)
    }

    // Delicate translucent core-collar shimmer ring framing the painted Rift Core aperture
    val rimGlowAlpha = (62f * coreBoost * coreBreath * clampedAlpha).roundToInt().coerceIn(0, 128)
    pulsarStrokePaint.strokeWidth = (radius * 0.022f).coerceAtLeast(1.0f)
    pulsarStrokePaint.color = Color.argb(rimGlowAlpha, rimR, rimG, rimB)
    canvas.drawCircle(0f, 0f, coreR, pulsarStrokePaint)
  }

  /**
   * Paid Rift Shard Nanocore Wings are strictly exclusive to the paid Rift Shard skin (`skinStyle == 1`)
   * and never render on default (`0`) or Live Resonance reward skins (`2..4`).
   */
  fun isPaidShardWingsEnabledForSkin(skinStyle: Int): Boolean = skinStyle == 1

  /**
   * Renders zero-allocation Compact Side-Wingtip Flowing Nanocore Wings (feathered wispy smoke/plasma
   * plumes paired with branching jagged lightning filaments) anchored at the outer left/right wingtips
   * strictly for the paid Rift Shard skin (`skinStyle == 1`).
   */
  fun drawFlowingNanocoreWings(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    shipRadius: Float,
    headingRad: Float,
    vx: Float,
    vy: Float,
    skinStyle: Int,
    tSec: Float,
    alphaScale: Float = 1f,
  ) {
    if (!isPaidShardWingsEnabledForSkin(skinStyle) || alphaScale <= 0.02f || shipRadius <= 1f) return
    val clampedAlpha = alphaScale.coerceIn(0f, 1f)
    val paletteIdx = 0
    val primaryCol = wingPrimaryColors[paletteIdx]
    val deepCol = wingDeepColors[paletteIdx]
    val coreCol = wingCoreColors[paletteIdx]

    val primR = (primaryCol ushr 16) and 0xFF
    val primG = (primaryCol ushr 8) and 0xFF
    val primB = primaryCol and 0xFF
    val deepR = (deepCol ushr 16) and 0xFF
    val deepG = (deepCol ushr 8) and 0xFF
    val deepB = deepCol and 0xFF
    val coreR = (coreCol ushr 16) and 0xFF
    val coreG = (coreCol ushr 8) and 0xFF
    val coreB = coreCol and 0xFF

    val fwdX = cos(headingRad)
    val fwdY = sin(headingRad)
    val rightX = -fwdY
    val rightY = fwdX

    val speed = hypot(vx, vy)
    val speedNorm = (speed / 500f).coerceIn(0f, 1.35f)
    val dragX = (vx / 680f).coerceIn(-0.65f, 0.65f) * 0.28f
    val dragY = (vy / 680f).coerceIn(-0.65f, 0.65f) * 0.28f
    val rawTrailX = -fwdX - dragX
    val rawTrailY = -fwdY - dragY
    val trailLen = hypot(rawTrailX, rawTrailY).coerceAtLeast(0.001f)
    val trailX = rawTrailX / trailLen
    val trailY = rawTrailY / trailLen

    for (sideIdx in 0..1) {
      val side = if (sideIdx == 0) -1f else 1f
      val latX = rightX * side
      val latY = rightY * side

      for (tier in 0..1) {
        // Anchor emitters cleanly at the outer left/right wingtips (not under the ship belly)
        val localX = if (tier == 0) -0.14f * shipRadius else -0.22f * shipRadius
        val localY = (if (tier == 0) 0.78f else 0.72f) * shipRadius * side
        val rootX = cx + fwdX * localX + rightX * localY
        val rootY = cy + fwdY * localX + rightY * localY

        // Extend laterally outward (±rightX, ±rightY) with gentle backward sweep (-0.28f * trail)
        val backSweep = if (tier == 0) 0.28f else 0.36f
        val rawDirX = latX + trailX * backSweep
        val rawDirY = latY + trailY * backSweep
        val dirLen = hypot(rawDirX, rawDirY).coerceAtLeast(0.001f)
        val wingDirX = rawDirX / dirLen
        val wingDirY = rawDirY / dirLen
        val wingBackX = trailX
        val wingBackY = trailY

        // Compact ~0.5x plume length: 0.82R primary tier, 0.64R secondary tier
        val plumeSpan = shipRadius * (if (tier == 0) 0.82f else 0.64f) * (0.90f + 0.25f * speedNorm)
        val wavePhase = tSec * (5.6f + tier * 1.4f) + side * 1.15f + tier * 0.90f
        val w1 = sin(wavePhase) * shipRadius * 0.075f
        val w2 = sin(wavePhase - 1.35f) * shipRadius * 0.115f
        val w3 = sin(wavePhase - 2.65f) * shipRadius * 0.155f

        val p1x = rootX + wingDirX * (plumeSpan * 0.36f) + wingBackX * (shipRadius * 0.03f + w1)
        val p1y = rootY + wingDirY * (plumeSpan * 0.36f) + wingBackY * (shipRadius * 0.03f + w1)
        val p2x = rootX + wingDirX * (plumeSpan * 0.72f) + wingBackX * (shipRadius * 0.10f + w2)
        val p2y = rootY + wingDirY * (plumeSpan * 0.72f) + wingBackY * (shipRadius * 0.10f + w2)
        val p3x = rootX + wingDirX * (plumeSpan * 1.04f) + wingBackX * (shipRadius * 0.20f + w3)
        val p3y = rootY + wingDirY * (plumeSpan * 1.04f) + wingBackY * (shipRadius * 0.20f + w3)

        // Subtle wingtip nanocore emitter glow
        val rootFlareR = shipRadius * (if (tier == 0) 0.17f else 0.13f)
        wingBoundsRect.set(rootX - rootFlareR, rootY - rootFlareR, rootX + rootFlareR, rootY + rootFlareR)
        wingWispFillPaint.color = Color.argb((74f * clampedAlpha).roundToInt().coerceIn(0, 255), primR, primG, primB)
        canvas.drawOval(wingBoundsRect, wingWispFillPaint)

        // 1. Multi-pass feathered smoke/plasma wingtip plume (zero hard boxes)
        wingPlumePath.reset()
        wingPlumePath.moveTo(rootX, rootY)
        wingPlumePath.cubicTo(p1x, p1y, p2x, p2y, p3x, p3y)

        wingPlumePaint.strokeWidth = shipRadius * (if (tier == 0) 0.34f else 0.25f)
        wingPlumePaint.color = Color.argb((58f * clampedAlpha).roundToInt().coerceIn(0, 255), deepR, deepG, deepB)
        canvas.drawPath(wingPlumePath, wingPlumePaint)

        wingPlumePaint.strokeWidth = shipRadius * (if (tier == 0) 0.19f else 0.14f)
        wingPlumePaint.color = Color.argb((110f * clampedAlpha).roundToInt().coerceIn(0, 255), primR, primG, primB)
        canvas.drawPath(wingPlumePath, wingPlumePaint)

        wingPlumePaint.strokeWidth = shipRadius * (if (tier == 0) 0.082f else 0.060f)
        wingPlumePaint.color = Color.argb((148f * clampedAlpha).roundToInt().coerceIn(0, 255), coreR, coreG, coreB)
        canvas.drawPath(wingPlumePath, wingPlumePaint)

        // Tapered wispy smoke/plasma puffs along the compact wingtip span
        for (puff in 0..2) {
          val u = 0.22f + puff * 0.30f
          val invU = 1f - u
          val bx = invU * invU * invU * rootX +
            3f * invU * invU * u * p1x +
            3f * invU * u * u * p2x +
            u * u * u * p3x
          val by = invU * invU * invU * rootY +
            3f * invU * invU * u * p1y +
            3f * invU * u * u * p2y +
            u * u * u * p3y
          val puffR = shipRadius * (0.19f - puff * 0.042f) * (if (tier == 0) 1.02f else 0.82f)
          val puffAlpha = ((52f - puff * 12f) * clampedAlpha).roundToInt().coerceIn(0, 255)
          wingBoundsRect.set(bx - puffR, by - puffR, bx + puffR, by + puffR)
          wingWispFillPaint.color = Color.argb(puffAlpha, deepR, deepG, deepB)
          canvas.drawOval(wingBoundsRect, wingWispFillPaint)
          val innerR = puffR * 0.60f
          wingBoundsRect.set(bx - innerR, by - innerR, bx + innerR, by + innerR)
          wingWispFillPaint.color = Color.argb((puffAlpha * 1.25f).roundToInt().coerceIn(0, 255), primR, primG, primB)
          canvas.drawOval(wingBoundsRect, wingWispFillPaint)
        }

        // 2. Smooth fluid branching lightning tendrils extending from the outer wingtips (zero rapid strobing)
        val jitterAmp = shipRadius * (if (tier == 0) 0.095f else 0.075f)
        val crackleSeed = tSec * 4.2f + side * 2.4f + tier * 3.7f
        val j1 = sin(crackleSeed + 1.1f) * jitterAmp
        val j2 = sin(crackleSeed * 1.21f + 2.9f) * jitterAmp * 1.15f
        val j3 = sin(crackleSeed * 1.38f + 4.6f) * jitterAmp * 0.92f
        val j4 = sin(crackleSeed * 1.52f + 6.1f) * jitterAmp * 0.70f

        val l1x = rootX + (p1x - rootX) * 0.88f + wingBackX * j1
        val l1y = rootY + (p1y - rootY) * 0.88f + wingBackY * j1
        val l2x = rootX + (p2x - rootX) * 0.72f + wingBackX * j2
        val l2y = rootY + (p2y - rootY) * 0.72f + wingBackY * j2
        val l3x = rootX + (p2x - rootX) * 1.02f + wingBackX * j3
        val l3y = rootY + (p2y - rootY) * 1.02f + wingBackY * j3
        val l4x = rootX + (p3x - rootX) * 0.94f + wingBackX * j4
        val l4y = rootY + (p3y - rootY) * 0.94f + wingBackY * j4

        wingLightningPath.reset()
        wingLightningPath.moveTo(rootX, rootY)
        wingLightningPath.lineTo(l1x, l1y)
        wingLightningPath.lineTo(l2x, l2y)
        wingLightningPath.lineTo(l3x, l3y)
        wingLightningPath.lineTo(l4x, l4y)

        val forkTrailingScale = 0.18f + 0.06f * sin(crackleSeed * 0.85f)
        val forkMidAX = l1x + wingDirX * (plumeSpan * 0.24f) + wingBackX * (shipRadius * forkTrailingScale + j2 * 0.45f)
        val forkMidAY = l1y + wingDirY * (plumeSpan * 0.24f) + wingBackY * (shipRadius * forkTrailingScale + j2 * 0.45f)
        val forkTipAX = forkMidAX + wingDirX * (plumeSpan * 0.20f) + wingBackX * (shipRadius * forkTrailingScale * 0.72f - j1 * 0.40f)
        val forkTipAY = forkMidAY + wingDirY * (plumeSpan * 0.20f) + wingBackY * (shipRadius * forkTrailingScale * 0.72f - j1 * 0.40f)

        val forkLeadingScale = -(0.12f + 0.04f * sin(crackleSeed * 1.1f + 1.4f))
        val forkTipBX = l2x + wingDirX * (plumeSpan * 0.22f) + wingBackX * (shipRadius * forkLeadingScale + j3 * 0.40f)
        val forkTipBY = l2y + wingDirY * (plumeSpan * 0.22f) + wingBackY * (shipRadius * forkLeadingScale + j3 * 0.40f)

        wingBranchPath.reset()
        wingBranchPath.moveTo(l1x, l1y)
        wingBranchPath.lineTo(forkMidAX, forkMidAY)
        wingBranchPath.lineTo(forkTipAX, forkTipAY)
        wingBranchPath.moveTo(l2x, l2y)
        wingBranchPath.lineTo(forkTipBX, forkTipBY)

        val calmBreath = 0.90f + 0.10f * sin(tSec * 2.4f + side * 1.9f + tier * 2.7f)
        val glowAlpha = (150f * clampedAlpha * calmBreath).roundToInt().coerceIn(0, 255)
        val coreAlpha = (242f * clampedAlpha * calmBreath).roundToInt().coerceIn(0, 255)

        wingLightningGlowPaint.strokeWidth = shipRadius * (if (tier == 0) 0.095f else 0.072f)
        wingLightningGlowPaint.color = Color.argb(glowAlpha, primR, primG, primB)
        canvas.drawPath(wingLightningPath, wingLightningGlowPaint)
        wingLightningGlowPaint.strokeWidth = shipRadius * 0.062f
        canvas.drawPath(wingBranchPath, wingLightningGlowPaint)

        wingLightningCorePaint.strokeWidth = shipRadius * (if (tier == 0) 0.036f else 0.026f)
        wingLightningCorePaint.color = Color.argb(coreAlpha, coreR, coreG, coreB)
        canvas.drawPath(wingLightningPath, wingLightningCorePaint)
        wingLightningCorePaint.strokeWidth = shipRadius * 0.022f
        canvas.drawPath(wingBranchPath, wingLightningCorePaint)
      }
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
    float paletteShift = 0.5 + 0.5 * sin(uTime * 1.2 + cA * 3.6);
    float lightningVein = pow(ridge, 3.5) * rimShelf * (0.72 + 0.28 * sin(uTime * 2.1 + cB * 4.2));

    float3 interiorMist = mix(float3(0.010, 0.020, 0.046), uOuterRGB * 0.42, billow * 0.58);
    float3 rimStorm = mix(uOuterRGB * 0.78, uMidRGB, clamp(billow * 0.75 + paletteShift * 0.30, 0.0, 1.0));
    float3 col = mix(interiorMist, rimStorm, clamp(rimShelf * 1.18, 0.0, 1.0));
    col += uCoreRGB * (lightningVein * 1.05 * glow);

    float interiorAlpha = (1.0 - smoothstep(0.0, 0.98, pertR)) * (0.10 + 0.07 * billow);
    float rimAlpha = rimShelf * (0.30 + 0.58 * billow) + lightningVein * 0.38;
    float alpha = clamp((interiorAlpha + rimAlpha) * uOpacity, 0.0, 0.94);
    return half4(half3(col * alpha), half(alpha));
  }
  """
