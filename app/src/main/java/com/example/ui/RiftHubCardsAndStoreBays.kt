package com.example.ui

import android.app.Activity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalPilotPrefs
import com.example.data.RiftBillingManager
import com.example.data.ShardPurchaseResult
import com.example.data.ShardVaultSkuPack
import com.example.engine.CosmeticCatalogItem
import com.example.engine.CustomShipLoadoutSlot
import com.example.engine.FrameSlotGateInfo
import com.example.engine.PrimaryWeaponOption
import com.example.engine.RiftCodex
import com.example.engine.RiftPlayfieldEntityRenderer
import com.example.engine.RiftProgressionCatalog
import com.example.engine.RiftSpriteBaker
import com.example.engine.RiftVisualForgeState
import com.example.engine.SecondaryAbilityOption
import com.example.engine.ShipSpec
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.launch

internal fun isFrameBPurchasedInPrefs(localPrefs: LocalPilotPrefs, uidOrNull: String?): Boolean =
  localPrefs.isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, uidOrNull)

internal fun isPaidHullSkinOwnedInPrefs(
  itemId: Int,
  localPrefs: LocalPilotPrefs,
  uidOrNull: String?,
): Boolean = itemId <= 0 || localPrefs.isCosmeticUnlocked("SHIP_SKIN_PURCHASE", itemId, 1, uidOrNull)

/**
 * 3D Cockpit Pure-Light Holographic Projection used across Rift Hub, Hangar, Rift Frame,
 * Conduit Rank Track, Ranked Modes, and Shard Store:
 * - Zero dark rectangular slabs, zero vertical equator walls, zero closed borders, zero boxed corner badges
 * - Edge-free elliptical radial contrast feather behind floating art and typography
 * - Open 4-corner targeting reticle ticks + tapered center-outward laser underline when highlighted
 * - Dynamic spotlight scaling (hero Hub enlarged 66..74dp; spotlight 62dp; compact peer 38dp row)
 */
@Composable
internal fun RiftVerticalCard(
  modifier: Modifier = Modifier,
  title: String,
  subtitle: String,
  accent: Color,
  secondaryAccent: Color = Color(0xFF38BDF8),
  isRightColumn: Boolean = false,
  isHighlighted: Boolean = false,
  badgeText: String? = null,
  badgeColor: Color = secondaryAccent,
  showBadgeResonanceIcon: Boolean = false,
  secondaryBadgeText: String? = null,
  secondaryBadgeColor: Color = Color(0xFFFFD700),
  showSecondaryBadgeResonanceIcon: Boolean = false,
  shardCost: Long? = null,
  statusLabel: String? = null,
  statusColor: Color = accent,
  @Suppress("UNUSED_PARAMETER") isTabletDeck: Boolean = false,
  minHeightDp: Dp = 96.dp,
  titleMaxLines: Int = 1,
  isCompactPeer: Boolean = false,
  heroHubMode: Boolean = false,
  testTag: String = "",
  visualContent: @Composable (Dp) -> Unit,
  onClick: () -> Unit,
) {
  val titleGlow =
    remember(accent, isHighlighted, heroHubMode) {
      Shadow(
        color = if (isHighlighted || heroHubMode) accent.copy(alpha = 0.65f) else Color(0xE6020611),
        offset = Offset(0f, 1f),
        blurRadius = if (isHighlighted || heroHubMode) 8f else 5f,
      )
    }
  val bodyShadow =
    remember {
      Shadow(color = Color(0xE6020611), offset = Offset(0f, 1f), blurRadius = 5f)
    }
  val targetScale =
    when {
      heroHubMode && isHighlighted -> 1.08f
      heroHubMode -> 1.0f
      isHighlighted && !isCompactPeer -> 1.08f
      isCompactPeer -> 0.92f
      else -> 1.0f
    }
  val spotlightScale by
    animateFloatAsState(
      targetValue = targetScale,
      animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
      label = "spotlight_card_scale",
    )

  BoxWithConstraints(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .heightIn(min = minHeightDp.coerceAtLeast(48.dp))
        .graphicsLayer {
          scaleX = spotlightScale
          scaleY = spotlightScale
          clip = false
        }
        .drawBehind {
          val w = size.width
          val h = size.height
          if (w <= 8f || h <= 8f) return@drawBehind

          val cx = w * 0.5f
          val cy = h * 0.5f
          val featherR = maxOf(w * 0.60f, h * 0.74f)

          // 1. Edge-free radial contrast feather (zero dark rectangular slab or vertical rail)
          drawCircle(
            brush =
              Brush.radialGradient(
                colorStops =
                  arrayOf(
                    0.00f to Color(if (isHighlighted || heroHubMode) 0x94020611 else 0x6E020611),
                    0.56f to Color(if (isHighlighted || heroHubMode) 0x3C040C1D else 0x26040C1D),
                    1.00f to Color.Transparent,
                  ),
                center = Offset(cx, cy),
                radius = featherR,
              ),
            radius = featherR,
            center = Offset(cx, cy),
          )

          // 2. Luminous radial aura behind non-hero spotlight visuals (heroHubMode skips colored background haze)
          if (isHighlighted && !heroHubMode) {
            val auraCenter = if (isCompactPeer) Offset(w * 0.22f, cy) else Offset(cx, h * 0.36f)
            val auraRadius = (min(w, h) * 0.54f).coerceAtLeast(22f)
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      accent.copy(alpha = 0.28f),
                      secondaryAccent.copy(alpha = 0.11f),
                      Color.Transparent,
                    ),
                  center = auraCenter,
                  radius = auraRadius,
                ),
              radius = auraRadius,
              center = auraCenter,
            )
          }

          // 3. Open 4-corner targeting reticle ticks + tapered laser underline ONLY on non-hero highlighted cards
          // (heroHubMode cards float purely on edge-free radial feathers & auras with zero dividers or corner ticks)
          if (isHighlighted && !heroHubMode) {
            val tick = minOf(6.dp.toPx(), w * 0.12f, h * 0.24f)
            val sw = 1.2.dp.toPx()
            val c = accent.copy(alpha = 0.92f)
            drawLine(c, Offset(2f, tick), Offset(2f, 2f), sw, StrokeCap.Round)
            drawLine(c, Offset(2f, 2f), Offset(tick, 2f), sw, StrokeCap.Round)
            drawLine(c, Offset(w - tick, 2f), Offset(w - 2f, 2f), sw, StrokeCap.Round)
            drawLine(c, Offset(w - 2f, 2f), Offset(w - 2f, tick), sw, StrokeCap.Round)
            drawLine(c, Offset(2f, h - tick), Offset(2f, h - 2f), sw, StrokeCap.Round)
            drawLine(c, Offset(2f, h - 2f), Offset(tick, h - 2f), sw, StrokeCap.Round)
            drawLine(c, Offset(w - tick, h - 2f), Offset(w - 2f, h - 2f), sw, StrokeCap.Round)
            drawLine(c, Offset(w - 2f, h - tick), Offset(w - 2f, h - 2f), sw, StrokeCap.Round)

            val yLine = (h - 1.2.dp.toPx()).coerceAtLeast(1f)
            drawLine(
              brush =
                Brush.horizontalGradient(
                  colorStops =
                    arrayOf(
                      0.00f to Color.Transparent,
                      0.18f to accent.copy(alpha = 0.85f),
                      0.50f to Color.White.copy(alpha = 0.90f),
                      0.82f to secondaryAccent.copy(alpha = 0.80f),
                      1.00f to Color.Transparent,
                    ),
                ),
              start = Offset(w * 0.06f, yLine),
              end = Offset(w * 0.94f, yLine),
              strokeWidth = 1.5.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
        }
        .clickable { onClick() }
        .padding(
          horizontal = if (isCompactPeer) 6.dp else 8.dp,
          vertical = if (isCompactPeer) 2.dp else 5.dp,
        )
        .let { base -> if (testTag.isNotBlank()) base.testTag(testTag) else base },
  ) {
    if (isCompactPeer) {
      val compactVisualDp = 38.dp
      Row(
        modifier = Modifier.fillMaxWidth().align(Alignment.Center),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (!isRightColumn) {
          visualContent(compactVisualDp)
        }
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = if (isRightColumn) Alignment.End else Alignment.Start,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = title,
            color = Color(0xFFE2E8F0),
            fontSize = 10.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            textAlign = if (isRightColumn) TextAlign.End else TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          if (!badgeText.isNullOrBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              if (showBadgeResonanceIcon) {
                ResonanceCrestIcon(sizeDp = 9.5.dp)
              }
              Text(
                text = badgeText,
                color = badgeColor,
                fontSize = 8.6.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
            }
          } else if (shardCost != null && shardCost > 0L) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              RiftShardGemIcon(sizeDp = 10.dp)
              Text(
                text = formatOverwatchResonance(shardCost.toInt()),
                color = Color(0xFF38BDF8),
                fontSize = 8.8.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
            }
          } else if (!statusLabel.isNullOrBlank()) {
            Text(
              text = statusLabel,
              color = statusColor,
              fontSize = 8.4.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          } else {
            Text(
              text = subtitle,
              color = Color(0xFF94A3B8),
              fontSize = 8.4.sp,
              fontWeight = FontWeight.Medium,
              fontFamily = FontFamily.SansSerif,
              textAlign = if (isRightColumn) TextAlign.End else TextAlign.Start,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          }
        }
        if (isRightColumn) {
          visualContent(compactVisualDp)
        }
      }
    } else {
      val visualDp =
        when {
          heroHubMode && maxHeight >= 150.dp -> 96.dp
          heroHubMode && maxHeight >= 122.dp -> 88.dp
          heroHubMode -> 80.dp
          isHighlighted -> 76.dp
          maxHeight >= 120.dp -> 54.dp
          else -> 46.dp
        }
      val titleFontSp =
        when {
          heroHubMode -> 14.6.sp
          isHighlighted -> 13.4.sp
          titleMaxLines > 1 && title.length > 14 -> 10.8.sp
          else -> 12.0.sp
        }
      val subtitleFontSp = if (heroHubMode) 10.4.sp else 9.6.sp

      Column(
        modifier = Modifier.fillMaxWidth().align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (heroHubMode) 3.dp else 2.5.dp),
      ) {
        visualContent(visualDp)

        Text(
          text = title,
          color = Color(0xFFF8FAFC),
          fontSize = titleFontSp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          textAlign = TextAlign.Center,
          lineHeight = if (titleMaxLines > 1) 12.2.sp else (titleFontSp.value + 1.5f).sp,
          maxLines = titleMaxLines,
          softWrap = titleMaxLines > 1,
          overflow = TextOverflow.Ellipsis,
          style =
            TextStyle(
              shadow = titleGlow,
              platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )

        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            color = Color(0xFFCBD5E1),
            fontSize = subtitleFontSp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
            textAlign = TextAlign.Center,
            lineHeight = 11.6.sp,
            maxLines = if (heroHubMode) 1 else 2,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }

        // Borderless inline HUD telemetry (badge / secondary badge / shard cost / status — zero boxed corner tags)
        if (!badgeText.isNullOrBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (showBadgeResonanceIcon) {
              ResonanceCrestIcon(sizeDp = 10.5.dp)
            }
            Text(
              text = badgeText,
              color = badgeColor,
              fontSize = 9.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          }
        }

        if (!secondaryBadgeText.isNullOrBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (showSecondaryBadgeResonanceIcon) {
              ResonanceCrestIcon(sizeDp = 10.5.dp)
            }
            Text(
              text = secondaryBadgeText,
              color = secondaryBadgeColor,
              fontSize = 9.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          }
        }

        if (shardCost != null && shardCost > 0L) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            RiftShardGemIcon(sizeDp = 12.dp)
            Text(
              text = formatOverwatchResonance(shardCost.toInt()),
              color = Color(0xFF38BDF8),
              fontSize = 10.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          }
        } else if (!statusLabel.isNullOrBlank()) {
          Text(
            text = statusLabel,
            color = statusColor,
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = bodyShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      }
    }
  }
}

@Composable
internal fun Brawl3dMenuEmblem(
  iconKey: String,
  sizeDp: Dp,
) {
  val context = LocalContext.current
  remember(context) {
    RiftSpriteBaker.initHubAssetContext(context)
    true
  }
  val bmp =
    remember(iconKey, RiftSpriteBaker.spriteVisualRevision) {
      RiftSpriteBaker.getHubMenu3dAssetBitmap(iconKey, 256).asImageBitmap()
    }
  Image(
    bitmap = bmp,
    contentDescription = iconKey,
    contentScale = ContentScale.Fit,
    filterQuality = FilterQuality.High,
    modifier = Modifier.size(sizeDp),
  )
}

@Composable
internal fun HangarStationaryDockingVisual(
  shipId: Int,
  sizeDp: Dp,
  trimStyleOverride: Int? = null,
) {
  val context = LocalContext.current
  remember(context) {
    RiftSpriteBaker.initHubAssetContext(context)
    true
  }
  val isHeadless = remember { isHeadlessGlEnvironment() }
  val animTimeState = remember { mutableFloatStateOf(1.25f) }
  LaunchedEffect(isHeadless) {
    if (!isHeadless) {
      val baseSec = animTimeState.floatValue
      var startNs = 0L
      while (true) {
        withFrameNanos { frameNs ->
          if (startNs == 0L) startNs = frameNs
          animTimeState.floatValue = baseSec + ((frameNs - startNs) / 1_000_000_000.0).toFloat()
        }
      }
    }
  }
  val clampedId = shipId.coerceIn(1, 10)
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val artSet = RiftSpriteBaker.activeShipArtSet
  val customRev = RiftSpriteBaker.customShip9Version
  val visualRev = RiftVisualForgeState.visualRevision
  val effectiveTrim = (trimStyleOverride ?: RiftSpriteBaker.activeHullTrimStyle).coerceIn(0, 5)
  val padBmp =
    remember(spriteRev) {
      RiftSpriteBaker.getHubMenu3dAssetBitmap("HANGAR_PAD", 256).asImageBitmap()
    }
  val shipRawBmp =
    remember(clampedId, spriteRev, artSet, customRev, effectiveTrim, visualRev) {
      RiftSpriteBaker.getShipSprite(
        shipId = clampedId,
        isAllied = true,
        isHitFlashing = false,
        trimStyleOverride = effectiveTrim,
      )
    }
  val density = LocalDensity.current
  val liftUpPx = with(density) { (sizeDp * 0.025f).toPx() }

  Box(
    modifier = Modifier.size(sizeDp),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      bitmap = padBmp,
      contentDescription = "Hangar launch pad",
      contentScale = ContentScale.Fit,
      filterQuality = FilterQuality.High,
      modifier = Modifier.fillMaxSize(),
    )
    Canvas(modifier = Modifier.size(sizeDp * 0.46f)) {
      drawOval(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xB8010308), Color(0x66010308), Color.Transparent),
            center = center,
            radius = size.maxDimension * 0.5f,
          ),
        topLeft = Offset(size.width * 0.06f, size.height * 0.16f),
        size = Size(size.width * 0.88f, size.height * 0.68f),
      )
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
      val drawSz = size.minDimension * 0.62f
      if (drawSz <= 4f) return@Canvas
      val liveSec = animTimeState.floatValue
      drawIntoCanvas { canvas ->
        RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = canvas.nativeCanvas,
          bmp = shipRawBmp,
          cx = center.x,
          cy = center.y - liftUpPx,
          headingRad = -(PI.toFloat() * 0.5f),
          drawSize = drawSz,
          skinStyleOverride = effectiveTrim,
          shipId = clampedId,
          speedRatio = 0.75f,
          isAfterburner = false,
          isPhaseShieldActive = false,
          tSec = liveSec,
          lowGraphics = RiftSpriteBaker.lowGraphicsMode,
        )
      }
    }
  }
}

@Composable
private fun LiveCoreSpinning25dShipCard(
  shipId: Int,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  isCharged: Boolean,
  isBestShip: Boolean = false,
  isSelected: Boolean = false,
  sizeDp: Dp = 54.dp,
  trimStyleOverride: Int? = null,
) {
  val clampedId = shipId.coerceIn(1, 10)
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val artSet = RiftSpriteBaker.activeShipArtSet
  val customRev = RiftSpriteBaker.customShip9Version
  val visualRev = RiftVisualForgeState.visualRevision
  val effectiveTrim = (trimStyleOverride ?: RiftSpriteBaker.activeHullTrimStyle).coerceIn(0, 5)
  val shipRawBmp =
    remember(clampedId, spriteRev, artSet, customRev, effectiveTrim, visualRev) {
      RiftSpriteBaker.getShipSprite(
        shipId = clampedId,
        isAllied = true,
        isHitFlashing = false,
        trimStyleOverride = effectiveTrim,
      )
    }
  val hullFraction = if (artSet == 3) 0.82f else if (isCharged) 0.80f else 0.82f
  val socketColors =
    remember(isCharged, isBestShip) {
      when {
        isCharged -> listOf(Color(0xFF102E4A), Color(0xFF060D1A), Color(0xFF02050B))
        isBestShip -> listOf(Color(0xFF241E0A), Color(0xFF091528), Color(0xFF02050B))
        else -> listOf(Color(0xFF0B192E), Color(0xFF060D1A), Color(0xFF02050B))
      }
    }
  val rimColors =
    remember(isCharged, isBestShip, isSelected) {
      val rimColor =
        when {
          isCharged -> Color(0xFF00F5D4)
          isBestShip -> Color(0xFFFFD700)
          isSelected -> Color(0xFF38BDF8)
          else -> Color(0xFF38BDF8).copy(alpha = 0.52f)
        }
      listOf(Color.White.copy(alpha = 0.42f), rimColor, Color(0xFF02050B))
    }

  Box(
    modifier = Modifier.size(sizeDp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val minDim = size.minDimension
      if (minDim <= 6f) return@Canvas
      val cx = center.x
      val cy = center.y
      val socketR = minDim * 0.45f

      drawCircle(
        color = Color(0xD9010308),
        radius = socketR,
        center = Offset(cx, cy + 1.4.dp.toPx()),
      )
      drawCircle(
        brush = Brush.radialGradient(colors = socketColors, center = center, radius = socketR),
        radius = socketR,
        center = center,
      )
      drawCircle(
        brush = Brush.verticalGradient(rimColors),
        radius = socketR,
        center = center,
        style = Stroke(width = if (isCharged || isBestShip || isSelected) 1.45.dp.toPx() else 1.0.dp.toPx()),
      )

      if (isBestShip && !isCharged) {
        val crownR = socketR * 0.92f
        val crownTopLeft = Offset(cx - crownR, cy - crownR)
        val crownSize = Size(crownR * 2f, crownR * 2f)
        val crownStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        for (k in 0 until 4) {
          drawArc(
            color = Color(0xFFFFD700),
            startAngle = k * 90f - 14f,
            sweepAngle = 28f,
            useCenter = false,
            topLeft = crownTopLeft,
            size = crownSize,
            style = crownStroke,
          )
        }
      }

      val headingRad = (shipSpinDeg + clampedId * 18f) * (PI.toFloat() / 180f)
      drawIntoCanvas { canvas ->
        RiftPlayfieldEntityRenderer.drawShipWithShadow(
          canvas = canvas.nativeCanvas,
          bmp = shipRawBmp,
          cx = cx,
          cy = cy,
          headingRad = headingRad,
          drawSize = minDim * hullFraction,
          skinStyleOverride = effectiveTrim,
          shipId = clampedId,
          speedRatio = if (isSelected || isCharged) 0.75f else 0.45f,
          isAfterburner = isCharged,
          isPhaseShieldActive = false,
          tSec = fluxOrbitRad * 0.65f,
          lowGraphics = RiftSpriteBaker.lowGraphicsMode,
        )
      }
    }
  }
}

@Composable
internal fun SubspaceWaveformEmblem(
  sizeDp: Dp,
  @Suppress("UNUSED_PARAMETER") hasUnread: Boolean,
) {
  Brawl3dMenuEmblem(iconKey = "SUBSPACE_COMMS", sizeDp = sizeDp)
}

@Composable
internal fun ActiveRiftsEmblem(
  sizeDp: Dp,
) {
  Brawl3dMenuEmblem(iconKey = "ACTIVE_RIFTS", sizeDp = sizeDp)
}

@Composable
internal fun PrismaticShardClusterEmblem(
  sizeDp: Dp,
  @Suppress("UNUSED_PARAMETER") accentColor: Color,
  @Suppress("UNUSED_PARAMETER") crystalCount: Int = 3,
) {
  Brawl3dMenuEmblem(iconKey = "SHARD_STORE", sizeDp = sizeDp)
}

@Composable
internal fun CosmeticSwatchEmblem(
  item: CosmeticCatalogItem,
  sizeDp: Dp,
) {
  val accent = Color(item.accentColorHex)
  Box(modifier = Modifier.size(sizeDp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = center.x
      val cy = center.y
      val r = size.minDimension * 0.44f
      drawCircle(
        brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.28f), Color(0xFF060D1A), Color(0xFF02050B))),
        radius = r,
        center = center,
      )
      drawCircle(
        color = accent,
        radius = r,
        center = center,
        style = Stroke(width = 1.3.dp.toPx()),
      )
      when (item.category) {
        "HULL_TRIM" -> {
          val hull =
            Path().apply {
              moveTo(cx, cy - r * 0.58f)
              lineTo(cx + r * 0.48f, cy + r * 0.42f)
              lineTo(cx, cy + r * 0.18f)
              lineTo(cx - r * 0.48f, cy + r * 0.42f)
              close()
            }
          drawPath(hull, brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), accent)))
          drawPath(hull, color = Color.White, style = Stroke(width = 1.0.dp.toPx()))
        }
        "KILL_FINISHER" -> {
          for (i in 0 until 8) {
            val a = (i * 45.0 * PI / 180.0).toFloat()
            val inner = r * 0.18f
            val outer = if (i % 2 == 0) r * 0.66f else r * 0.44f
            drawLine(
              color = if (i % 2 == 0) Color.White else accent,
              start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
              end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
              strokeWidth = 1.6.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
        }
        "WARP_SIGNATURE" -> {
          drawCircle(color = accent, radius = r * 0.56f, style = Stroke(width = 1.6.dp.toPx()))
          drawArc(
            color = Color.White,
            startAngle = -140f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.36f, cy - r * 0.36f),
            size = Size(r * 0.72f, r * 0.72f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
          )
        }
        else -> {
          // HVT_HALO (Rift Leader Crown Halo)
          drawCircle(color = accent, radius = r * 0.58f, style = Stroke(width = 1.8.dp.toPx()))
          val crown =
            Path().apply {
              moveTo(cx - r * 0.36f, cy + r * 0.16f)
              lineTo(cx - r * 0.30f, cy - r * 0.24f)
              lineTo(cx - r * 0.10f, cy - r * 0.02f)
              lineTo(cx, cy - r * 0.34f)
              lineTo(cx + r * 0.10f, cy - r * 0.02f)
              lineTo(cx + r * 0.30f, cy - r * 0.24f)
              lineTo(cx + r * 0.36f, cy + r * 0.16f)
              close()
            }
          drawPath(crown, color = accent.copy(alpha = 0.85f))
          drawPath(crown, color = Color.White, style = Stroke(width = 0.9.dp.toPx()))
        }
      }
    }
  }
}

internal fun cleanShipRoleSummary(shipId: Int): String =
  when (shipId) {
    1 -> "Precision rail phase interceptor"
    4 -> "Heavy siege blast juggernaut"
    5 -> "Assault Striker • Always-On 4-Bolt Multi-Fan"
    6 -> "Stealth cloak EMP ambusher"
    7 -> "Fleet Support • Tri-Prism & Allied Flux Conduit"
    8 -> "Area Denial • Scatter Blaster & Proximity Mines"
    9 -> "Bank-shot stasis controller"
    else -> "Custom 100-point modular hull"
  }

@Composable
internal fun HangarLeftRosterBay(
  ships: List<ShipSpec>,
  isTabletDeck: Boolean,
  wingStackGap: Dp,
  chargedShipId: Int,
  bestShipId: Int,
  selectedShipId: Int,
  activeCustomSlotName: String,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  shipResonanceFor: (Int) -> Int,
  skinForShip: (Int) -> Int,
  onTapShip: (Int) -> Unit,
  compareShipIds: List<Int> = emptyList(),
  onOpenCompare: () -> Unit = {},
) {
  val hudShadow = remember { Shadow(color = Color(0xE6020611), offset = Offset(0f, 1f), blurRadius = 6f) }
  val heroShipId =
    when {
      chargedShipId in 1..10 -> chargedShipId
      bestShipId in 1..10 -> bestShipId
      else -> selectedShipId.coerceIn(1, 10)
    }
  val heroShip = remember(ships, heroShipId) { ships.firstOrNull { it.id == heroShipId } ?: ships.first() }
  val heroIsCharged = chargedShipId == heroShip.id
  val heroIsBest = bestShipId in 1..10 && bestShipId == heroShip.id
  val heroIsSelected = selectedShipId == heroShip.id
  val heroDisplayName =
    remember(heroShip.id, heroShip.name, activeCustomSlotName) {
      if (heroShip.id == 10) {
        activeCustomSlotName.trim().takeIf { it.isNotBlank() }?.uppercase(Locale.US) ?: "RIFT FRAME"
      } else {
        heroShip.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
      }
    }
  val heroRes = shipResonanceFor(heroShip.id)
  val heroSkin = skinForShip(heroShip.id)
  val shipPairs = remember(ships) { ships.sortedBy { it.id }.chunked(2) }

  BoxWithConstraints(
    modifier =
      Modifier.fillMaxSize()
        .padding(end = 14.dp)
        .testTag("hangar_left_roster_bay"),
  ) {
    val sectionGap = wingStackGap.coerceAtMost(3.dp)
    val compareHeight =
      if (isTabletDeck) {
        (maxHeight * 0.22f).coerceIn(108.dp, 118.dp)
      } else {
        (maxHeight * 0.225f).coerceIn(104.dp, 112.dp)
      }
    val upperBudget = (maxHeight - compareHeight - sectionGap).coerceAtLeast(310.dp)
    val heroGap = 2.dp
    val rowGap = 2.dp
    val heroHeight = (upperBudget * 0.23f).coerceIn(76.dp, 102.dp)
    val heroSpriteSize = (heroHeight - 8.dp).coerceIn(64.dp, 88.dp)
    val tileHeight = ((upperBudget - heroHeight - heroGap - rowGap * 3) / 4f).coerceIn(62.dp, 94.dp)
    val tileSpriteSize = (tileHeight - 16.dp).coerceIn(48.dp, 72.dp)
    val compareIconSize = if (isTabletDeck) 36.dp else 32.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(sectionGap),
    ) {
      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(heroGap),
      ) {
        // Flipped Hero Charged Ship Pod: ALL text on LEFT, enlarged Charged Ship sprite on RIGHT
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = heroHeight)
              .minimumInteractiveComponentSize()
              .cockpitReticleSurface(
                accent = if (heroIsCharged) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                isSelected = heroIsSelected || heroIsCharged,
                drawCornerTicks = heroIsSelected || heroIsCharged,
                featherAlpha = if (heroIsSelected) 0.46f else 0.30f,
              )
              .clickable { onTapShip(heroShip.id) }
              .padding(horizontal = 8.dp, vertical = 5.dp)
              .testTag("hangar_hero_charged_ship_card"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Text(
                text = if (heroIsCharged) "CHARGED SHIP" else "ACTIVE HULL",
                color = if (heroIsCharged) Color(0xFF00F5D4) else Color(0xFFFACC15),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
              if (heroIsCharged) {
                Text(
                  text = "EQUIPPED • INSPECT >",
                  color = Color(0xFF00F5D4),
                  fontSize = 8.6.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                  style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )
              }
            }
            Text(
              text = heroDisplayName,
              color = Color.White,
              fontSize = 12.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            Text(
              text = cleanShipRoleSummary(heroShip.id),
              color = Color(0xFFCBD5E1),
              fontSize = 8.8.sp,
              lineHeight = 10.8.sp,
              fontWeight = FontWeight.SemiBold,
              fontFamily = FontFamily.SansSerif,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              ResonanceCrestIcon(sizeDp = 10.5.dp)
              Text(
                text = formatOverwatchResonance(heroRes),
                color = Color(0xFFFFD700),
                fontSize = 10.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
              )
              if (heroIsBest) {
                Text(
                  text = "• BEST",
                  color = Color(0xFFFACC15),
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
          LiveCoreSpinning25dShipCard(
            shipId = heroShip.id,
            shipSpinDeg = shipSpinDeg,
            fluxOrbitRad = fluxOrbitRad,
            isCharged = heroIsCharged,
            isBestShip = heroIsBest,
            isSelected = heroIsSelected,
            sizeDp = heroSpriteSize,
            trimStyleOverride = heroSkin,
          )
        }

        // Enlarged 2-Column x 4-Row Cosmic Ship Roster (zero ASCII [X], inline #1/#2 badge, Ship #10 CUSTOM tag)
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(rowGap),
        ) {
          shipPairs.forEach { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            ) {
              pair.forEach { ship ->
                val isCharged = chargedShipId == ship.id
                val isBest = bestShipId in 1..10 && bestShipId == ship.id
                val isSelected = selectedShipId == ship.id
                val compareSlotIdx = compareShipIds.indexOf(ship.id)
                val isInCompare = compareSlotIdx >= 0
                val shipRes = shipResonanceFor(ship.id)
                val shipSkin = skinForShip(ship.id)
                val cellName =
                  remember(ship.id, ship.name, activeCustomSlotName) {
                    if (ship.id == 10) {
                      activeCustomSlotName.trim().takeIf { it.isNotBlank() }?.uppercase(Locale.US) ?: "RIFT FRAME"
                    } else {
                      ship.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US)
                    }
                  }
                val isRiftFrameTile = ship.id == 10
                val isFocusedTile = isSelected || isInCompare
                val accent =
                  when {
                    isInCompare -> Color(0xFFFFD700)
                    isSelected -> if (isRiftFrameTile) Color(0xFFC084FC) else Color(0xFF00F5D4)
                    isRiftFrameTile -> Color(0xFFC084FC)
                    isCharged -> Color(0xFF38BDF8)
                    isBest -> Color(0xFFFACC15)
                    else -> Color(0xFF64748B)
                  }

                Box(
                  modifier =
                    Modifier.weight(1f)
                      .height(tileHeight)
                      .minimumInteractiveComponentSize()
                      .cockpitReticleSurface(
                        accent = accent,
                        isSelected = isFocusedTile,
                        drawCornerTicks = isFocusedTile,
                        featherAlpha =
                          when {
                            isFocusedTile -> 0.48f
                            isRiftFrameTile -> 0.24f
                            isCharged -> 0.20f
                            else -> 0.10f
                          },
                      )
                      .clickable { onTapShip(ship.id) }
                      .padding(horizontal = 3.dp, vertical = 1.dp)
                      .testTag("hangar_bay_ship_${ship.id}"),
                ) {
                  Box(
                    modifier = Modifier.align(Alignment.TopCenter),
                    contentAlignment = Alignment.Center,
                  ) {
                    LiveCoreSpinning25dShipCard(
                      shipId = ship.id,
                      shipSpinDeg = shipSpinDeg,
                      fluxOrbitRad = fluxOrbitRad,
                      isCharged = isCharged,
                      isBestShip = isBest,
                      isSelected = isSelected,
                      sizeDp = tileSpriteSize,
                      trimStyleOverride = shipSkin,
                    )
                  }
                  Column(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                  ) {
                    Text(
                      text = cellName,
                      color =
                        when {
                          isSelected -> Color.White
                          isInCompare -> Color(0xFFFFD700)
                          isRiftFrameTile -> Color(0xFFE9D5FF)
                          isCharged -> Color(0xFFE2E8F0)
                          else -> Color(0xFFCBD5E1)
                        },
                      fontSize = 10.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      textAlign = TextAlign.Center,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                      ResonanceCrestIcon(sizeDp = 9.dp)
                      Text(
                        text = formatOverwatchResonance(shipRes),
                        color = Color(0xFFFFD700),
                        fontSize = 9.0.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false,
                        style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                      )
                      when {
                        isRiftFrameTile -> {
                          Text(
                            text = "• 100-PT BUILDER",
                            color = Color(0xFFE9D5FF),
                            fontSize = 9.0.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                          )
                        }
                        isCharged -> {
                          Text(
                            text = "• CHG",
                            color = Color(0xFF00F5D4),
                            fontSize = 9.0.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                          )
                        }
                        isBest -> {
                          Text(
                            text = "• BEST",
                            color = Color(0xFFFACC15),
                            fontSize = 9.0.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                          )
                        }
                      }
                    }
                  }
                  if (isInCompare) {
                    Text(
                      text = "#${compareSlotIdx + 1}",
                      color = if (compareSlotIdx == 0) Color(0xFF00F5D4) else Color(0xFFFFD700),
                      fontSize = 9.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      modifier = Modifier.align(Alignment.TopEnd).padding(top = 1.dp, end = 3.dp),
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                  }
                }
              }
              if (pair.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }

      // Pinned Bottom-Left 2x Visual 3-Pair COMPARE Pod (104..118.dp height, enlarged Ship / Primary / Secondary pairs)
      val hasCompareSelection = compareShipIds.isNotEmpty()
      val compareAccent = if (compareShipIds.size >= 2) Color(0xFFFFD700) else Color(0xFF00F5D4)
      val pairShipAId = (compareShipIds.getOrNull(0) ?: chargedShipId).coerceIn(1, 10)
      val pairShipBId =
        (compareShipIds.getOrNull(1)
            ?: selectedShipId.coerceIn(1, 10).takeIf { it != pairShipAId }
            ?: if (pairShipAId == 1) 5 else 1)
          .coerceIn(1, 10)
      val pairSpecA = remember(ships, pairShipAId) { ships.firstOrNull { it.id == pairShipAId } ?: RiftCodex.getShipById(1) }
      val pairSpecB = remember(ships, pairShipBId) { ships.firstOrNull { it.id == pairShipBId } ?: RiftCodex.getShipById(5) }
      val pairSkinA = skinForShip(pairSpecA.id)
      val pairSkinB = skinForShip(pairSpecB.id)
      val activeCustomPrimaryKey = RiftCodex.activeCustomShipSlot.primaryArchetype.ifBlank { "SNIPER_RAIL" }
      val activeCustomSecondaryKey = RiftCodex.activeCustomShipSlot.secondaryType.ifBlank { "PHASE_DASH" }
      fun primaryIconKeyForSpec(spec: ShipSpec): String =
        when (spec.id) {
          1 -> "SNIPER_RAIL"
          4 -> "HEAVY_PLASMA"
          5 -> "PARALLEL_AUTOCANNON"
          6 -> "ION_NEEDLER"
          7 -> "TRI_PRISM"
          8 -> "TWIN_SCATTER"
          9 -> "ANGLED_PULSE"
          10 -> activeCustomPrimaryKey
          else -> "SNIPER_RAIL"
        }
      fun secondaryIconKeyForSpec(spec: ShipSpec): String =
        when (spec.id) {
          5 -> "NATIVE_MULTI"
          10 -> activeCustomSecondaryKey
          else -> spec.bombType.ifBlank { "PHASE_DASH" }
        }
      val compareSpriteRev = RiftSpriteBaker.spriteVisualRevision
      val compareArtSet = RiftSpriteBaker.activeShipArtSet
      val compareCustomRev = RiftSpriteBaker.customShip9Version
      val compareVisualRev = RiftVisualForgeState.visualRevision
      val pairShipRawA =
        remember(pairSpecA.id, pairSkinA, compareSpriteRev, compareArtSet, compareCustomRev, compareVisualRev) {
          RiftSpriteBaker.getShipSprite(pairSpecA.id, isAllied = true, isHitFlashing = false, trimStyleOverride = pairSkinA)
        }
      val pairShipRawB =
        remember(pairSpecB.id, pairSkinB, compareSpriteRev, compareArtSet, compareCustomRev, compareVisualRev) {
          RiftSpriteBaker.getShipSprite(pairSpecB.id, isAllied = true, isHitFlashing = false, trimStyleOverride = pairSkinB)
        }
      val pairPriKeyA = primaryIconKeyForSpec(pairSpecA)
      val pairPriKeyB = primaryIconKeyForSpec(pairSpecB)
      val pairSecKeyA = secondaryIconKeyForSpec(pairSpecA)
      val pairSecKeyB = secondaryIconKeyForSpec(pairSpecB)
      val pairPriBmpA =
        remember(pairPriKeyA, RiftSpriteBaker.spriteVisualRevision, RiftSpriteBaker.customShip9Version) {
          RiftSpriteBaker.getPrimaryWeaponIconBitmap(pairPriKeyA).asImageBitmap()
        }
      val pairPriBmpB =
        remember(pairPriKeyB, RiftSpriteBaker.spriteVisualRevision, RiftSpriteBaker.customShip9Version) {
          RiftSpriteBaker.getPrimaryWeaponIconBitmap(pairPriKeyB).asImageBitmap()
        }
      val pairSecBmpA =
        remember(pairSecKeyA, RiftSpriteBaker.spriteVisualRevision, RiftSpriteBaker.customShip9Version) {
          RiftSpriteBaker.getSecondaryAbilityIconBitmap(pairSecKeyA).asImageBitmap()
        }
      val pairSecBmpB =
        remember(pairSecKeyB, RiftSpriteBaker.spriteVisualRevision, RiftSpriteBaker.customShip9Version) {
          RiftSpriteBaker.getSecondaryAbilityIconBitmap(pairSecKeyB).asImageBitmap()
        }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .height(compareHeight)
            .minimumInteractiveComponentSize()
            .cockpitReticleSurface(
              accent = if (hasCompareSelection) compareAccent else Color(0xFF38BDF8),
              isSelected = hasCompareSelection,
              drawCornerTicks = hasCompareSelection,
              featherAlpha = if (hasCompareSelection) 0.48f else 0.26f,
            )
            .clickable { onOpenCompare() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("hangar_compare_button"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
          Text(
            text = "COMPARE",
            color = if (compareShipIds.size >= 2) Color(0xFFFFD700) else if (hasCompareSelection) Color(0xFF00F5D4) else Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.1.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
          val isOneTapVsCharged =
            (compareShipIds.size == 1 && compareShipIds[0] != chargedShipId) ||
              (compareShipIds.isEmpty() && selectedShipId in 1..10 && selectedShipId != chargedShipId)
          Text(
            text =
              when {
                compareShipIds.size >= 2 -> "${compareShipIds.size}/2 READY"
                isOneTapVsCharged -> "1-TAP VS CHARGED"
                hasCompareSelection -> "${compareShipIds.size}/2 READY"
                else -> "SHIPS • WEAPONS"
              },
            color =
              when {
                compareShipIds.size >= 2 -> Color(0xFFFEF08A)
                isOneTapVsCharged -> Color(0xFF00F5D4)
                else -> Color(0xFFCBD5E1)
              },
            fontSize = 10.0.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          // 1. Ship Pair (unified live set-matched framing)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Canvas(
              modifier = Modifier.size(compareIconSize).semantics { contentDescription = "Compare ship A" },
            ) {
              val drawSz = size.minDimension * 0.90f
              if (drawSz <= 4f) return@Canvas
              drawIntoCanvas { canvas ->
                RiftPlayfieldEntityRenderer.drawShipWithShadow(
                  canvas = canvas.nativeCanvas,
                  bmp = pairShipRawA,
                  cx = center.x,
                  cy = center.y,
                  headingRad = -(PI.toFloat() * 0.5f),
                  drawSize = drawSz,
                  skinStyleOverride = pairSkinA,
                  shipId = pairSpecA.id,
                  speedRatio = 0.55f,
                  isAfterburner = false,
                  isPhaseShieldActive = false,
                  tSec = fluxOrbitRad * 0.65f,
                  lowGraphics = RiftSpriteBaker.lowGraphicsMode,
                )
              }
            }
            Canvas(
              modifier = Modifier.size(compareIconSize).semantics { contentDescription = "Compare ship B" },
            ) {
              val drawSz = size.minDimension * 0.90f
              if (drawSz <= 4f) return@Canvas
              drawIntoCanvas { canvas ->
                RiftPlayfieldEntityRenderer.drawShipWithShadow(
                  canvas = canvas.nativeCanvas,
                  bmp = pairShipRawB,
                  cx = center.x,
                  cy = center.y,
                  headingRad = -(PI.toFloat() * 0.5f),
                  drawSize = drawSz,
                  skinStyleOverride = pairSkinB,
                  shipId = pairSpecB.id,
                  speedRatio = 0.55f,
                  isAfterburner = false,
                  isPhaseShieldActive = false,
                  tSec = fluxOrbitRad * 0.65f,
                  lowGraphics = RiftSpriteBaker.lowGraphicsMode,
                )
              }
            }
          }
          // 2. Primary Pair
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Image(
              bitmap = pairPriBmpA,
              contentDescription = "Compare primary A",
              contentScale = ContentScale.Fit,
              modifier = Modifier.size(compareIconSize),
            )
            Image(
              bitmap = pairPriBmpB,
              contentDescription = "Compare primary B",
              contentScale = ContentScale.Fit,
              modifier = Modifier.size(compareIconSize),
            )
          }
          // 3. Secondary Pair
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Image(
              bitmap = pairSecBmpA,
              contentDescription = "Compare secondary A",
              contentScale = ContentScale.Fit,
              modifier = Modifier.size(compareIconSize),
            )
            Image(
              bitmap = pairSecBmpB,
              contentDescription = "Compare secondary B",
              contentScale = ContentScale.Fit,
              modifier = Modifier.size(compareIconSize),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun RiftFrameLoadoutSideBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  activeCustomSlot: CustomShipLoadoutSlot,
  activeCustomSlotId: String,
  liveResonance: Int,
  pointBudget: Int,
  localPrefs: LocalPilotPrefs,
  currentUserId: String,
  comparePrimaryIds: List<String> = emptyList(),
  compareSecondaryIds: List<String> = emptyList(),
  onBackToHub: () -> Unit,
  onSelectFrameSlot: (String) -> Unit,
  onSaveCustomSlot: (CustomShipLoadoutSlot) -> Unit,
  onPreviewWeaponStage: (OverwatchCircularPrompt.InfoStageInspect) -> Unit,
  onInspectWeapon: (isPrimary: Boolean, weaponId: String) -> Unit = { _, _ -> },
  onOpenWeaponCompare: (isPrimary: Boolean) -> Unit = {},
  onOpenFrameRenamePrompt: (() -> Unit)? = null,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val uidOrNull = currentUserId.ifBlank { null }
  val effectiveBudget = pointBudget.coerceAtLeast(100)
  val normalizedActiveId = localPrefs.normalizeCustomSlotId(activeCustomSlotId)
  val isFrameBPurchased = isFrameBPurchasedInPrefs(localPrefs, uidOrNull)

  LaunchedEffect(normalizedActiveId, liveResonance, isFrameBPurchased) {
    if (!RiftProgressionCatalog.isFrameSlotActive(normalizedActiveId, liveResonance, isFrameBPurchased)) {
      onSelectFrameSlot("Frame A")
    }
  }

  var draftSlot by remember(activeCustomSlot, normalizedActiveId, effectiveBudget) {
    mutableStateOf(activeCustomSlot.copy(slotId = normalizedActiveId).clampToPointBudget(effectiveBudget))
  }
  var isEditingName by remember(normalizedActiveId) { mutableStateOf(false) }
  var renameDraft by remember(activeCustomSlot.customName, normalizedActiveId) {
    mutableStateOf(activeCustomSlot.customName.ifBlank { normalizedActiveId })
  }
  var weaponTab by remember { mutableStateOf("PRI") }

  val primaryOptions = remember { CustomShipLoadoutSlot.PRIMARY_OPTIONS }
  val secondaryOptions = remember(RiftSpriteBaker.customShip9Version) {
    CustomShipLoadoutSlot.getAllAvailableSecondaryOptions()
  }
  val usedPoints = draftSlot.totalAllocatedPoints()
  val isPriTab = weaponTab == "PRI"
  val activeCompareCount = if (isPriTab) comparePrimaryIds.size else compareSecondaryIds.size

  fun commitDraftClamped(updated: CustomShipLoadoutSlot) {
    val clamped = updated.clampToPointBudget(effectiveBudget)
    draftSlot = clamped
    onSaveCustomSlot(clamped)
  }

  fun commitRename() {
    val cleanName =
      renameDraft
        .trim()
        .replace(Regex("[^a-zA-Z0-9 _\\-]"), "")
        .take(16)
        .ifBlank { normalizedActiveId }
    renameDraft = cleanName
    isEditingName = false
    keyboardController?.hide()
    commitDraftClamped(draftSlot.copy(customName = cleanName))
  }

  Column(
    modifier = Modifier.fillMaxSize().testTag("rift_frame_left_loadout_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = "RIFT FRAME • $usedPoints/$effectiveBudget PTS",
      accent = Color(0xFFC084FC),
      trailingLabel = null,
      trailingTag = null,
      onTrailingClick = null,
      onBackToHub = onBackToHub,
    )

    // Compact Frame A..E Selector Row (height = 48.dp)
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(end = 18.dp)
          .height(48.dp)
          .chamferedSciFiPodSurface(
            isRightSide = false,
            primaryBorder = Color(0xFFC084FC),
            secondaryBorder = Color(0xFF00F5D4),
          )
          .padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf("A", "B", "C", "D", "E").forEach { shortKey ->
        val fullSlotId = localPrefs.normalizeCustomSlotId(shortKey)
        val isSelected = normalizedActiveId == fullSlotId
        val isActiveSlot =
          RiftProgressionCatalog.isFrameSlotActive(fullSlotId, liveResonance, isFrameBPurchased)
        val gate = RiftProgressionCatalog.getFrameSlotGate(fullSlotId)
        val slotAccent =
          when {
            isSelected -> Color(0xFF00F5D4)
            isActiveSlot -> Color(0xFF38BDF8)
            else -> Color(0xFFFACC15)
          }
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .cockpitReticleSurface(
                accent = slotAccent,
                isSelected = isSelected,
                drawCornerTicks = isSelected,
                featherAlpha = if (isSelected) 0.48f else 0.16f,
              )
              .clickable {
                if (isActiveSlot || fullSlotId == "Frame B") {
                  onSelectFrameSlot(fullSlotId)
                } else {
                  onPreviewWeaponStage(
                    OverwatchCircularPrompt.InfoStageInspect(
                      kicker = "RANKED FRAME SLOT",
                      title = "${gate.slotId.uppercase(Locale.US)} • ${gate.archetypeTitle.uppercase(Locale.US)}",
                      badge = "${formatOverwatchResonance(gate.freeAtResonance)} LIVE RESONANCE",
                      summary = gate.summary,
                      tacticalNote =
                        "Maintained solely through active Live Resonance (${formatOverwatchResonance(liveResonance)} / ${formatOverwatchResonance(gate.freeAtResonance)}). Saved builds remain preserved whenever your rank fluctuates.",
                      accentHex = 0xFFC084FCL,
                      shipId = 10,
                      showResonanceCrest = true,
                    )
                  )
                }
              }
              .testTag("rift_frame_slot_$shortKey"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (isActiveSlot) shortKey else "${shortKey}*",
            color =
              when {
                isSelected -> Color.White
                isActiveSlot -> Color(0xFFCBD5E1)
                else -> Color(0xFFFACC15)
              },
            fontSize = 10.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
      }
    }

    // Single Compact Row: Active Frame Name + Inline RENAME and RESET Buttons
    if (isEditingName) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        BasicTextField(
          value = renameDraft,
          onValueChange = { renameDraft = it.take(16) },
          singleLine = true,
          textStyle =
            TextStyle(
              color = Color.White,
              fontSize = 10.2.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
            ),
          cursorBrush = SolidColor(Color(0xFF00F5D4)),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { commitRename() }),
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 40.dp)
              .cockpitLaserInputSurface(Color(0xFF00F5D4))
              .padding(horizontal = 8.dp, vertical = 8.dp)
              .testTag("rift_frame_rename_input"),
        )
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(48.dp)
              .cockpitReticleSurface(
                accent = Color(0xFF00F5D4),
                isSelected = true,
                drawCornerTicks = false,
                featherAlpha = 0.42f,
              )
              .clickable { commitRename() }
              .padding(horizontal = 10.dp)
              .testTag("rift_frame_rename_save"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "SAVE",
            color = Color.White,
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth().padding(end = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = draftSlot.customName.ifBlank { normalizedActiveId }.uppercase(Locale.US),
          color = Color.White,
          fontSize = 10.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 4.dp),
        )
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(48.dp)
              .cockpitReticleSurface(
                accent = Color(0xFF38BDF8),
                isSelected = true,
                drawCornerTicks = false,
                featherAlpha = 0.30f,
              )
              .clickable {
                if (onOpenFrameRenamePrompt != null) {
                  onOpenFrameRenamePrompt()
                } else {
                  renameDraft = draftSlot.customName.ifBlank { normalizedActiveId }
                  isEditingName = true
                }
              }
              .padding(horizontal = 8.dp)
              .testTag("rift_frame_rename_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "RENAME",
            color = Color(0xFF38BDF8),
            fontSize = 8.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(48.dp)
              .cockpitReticleSurface(
                accent = Color(0xFFFB7185),
                isSelected = true,
                drawCornerTicks = false,
                featherAlpha = 0.30f,
              )
              .clickable {
                commitDraftClamped(draftSlot.resetToZeroedFrame(resetVisuals = false))
              }
              .padding(horizontal = 8.dp)
              .testTag("rift_frame_reset_points_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "RESET",
            color = Color(0xFFFB7185),
            fontSize = 8.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
      }
    }

    // 2-Tab Switcher: PRIMARY vs SECONDARY
    Row(
      modifier = Modifier.fillMaxWidth().padding(end = 18.dp).height(48.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf(
        "PRI" to "PRIMARY (${draftSlot.primaryPointCost()}P)",
        "SEC" to "SECONDARY (${draftSlot.secondaryPointCost()}P)",
      ).forEach { (key, label) ->
        val active = weaponTab == key
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .cockpitReticleSurface(
                accent = if (key == "PRI") Color(0xFF00F5D4) else Color(0xFFC084FC),
                isSelected = active,
                drawCornerTicks = false,
                featherAlpha = if (active) 0.44f else 0.14f,
              )
              .clickable { weaponTab = key }
              .padding(horizontal = 4.dp)
              .testTag("rift_frame_weapon_tab_${key.lowercase(Locale.US)}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            color = if (active) Color.White else Color(0xFF7C93B0),
            fontSize = 8.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    // Compact Click-Only 2-Column Visual Icon Grid (6-8 weapons visible at once)
    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (isPriTab) {
        val priRows = remember(primaryOptions) { primaryOptions.chunked(2) }
        priRows.forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            rowItems.forEach { pri ->
              val isMounted = draftSlot.primaryArchetype.equals(pri.id, ignoreCase = true)
              val compareSlotIdx = comparePrimaryIds.indexOfFirst { it.equals(pri.id, ignoreCase = true) }
              val isCompared = compareSlotIdx >= 0
              val iconBmp =
                remember(pri.id, RiftSpriteBaker.spriteVisualRevision) {
                  RiftSpriteBaker.getPrimaryWeaponIconBitmap(pri.id).asImageBitmap()
                }
              val tileAccent =
                when {
                  isMounted -> Color(0xFF00F5D4)
                  isCompared -> Color(0xFFFACC15)
                  else -> Color(0xFF38BDF8)
                }
              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(82.dp)
                    .minimumInteractiveComponentSize()
                    .cockpitReticleSurface(
                      accent = tileAccent,
                      isSelected = isMounted || isCompared,
                      drawCornerTicks = isMounted || isCompared,
                      featherAlpha = if (isMounted) 0.44f else if (isCompared) 0.34f else 0.22f,
                    )
                    .clickable { onInspectWeapon(true, pri.id) }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("rift_frame_pri_${pri.id.lowercase(Locale.US)}"),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize(),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                  Image(
                    bitmap = iconBmp,
                    contentDescription = pri.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp),
                  )
                  Text(
                    text = pri.shortLabel.uppercase(Locale.US),
                    color = if (isCompared) Color(0xFFFFD700) else Color.White,
                    fontSize = 9.4.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = if (isMounted) "${pri.pointCost}P • ON" else "${pri.pointCost}P",
                    color = if (isMounted) Color(0xFF00F5D4) else Color(0xFFFACC15),
                    fontSize = 8.6.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    maxLines = 1,
                    softWrap = false,
                  )
                }
                if (isCompared) {
                  Text(
                    text = "#${compareSlotIdx + 1}",
                    color = if (compareSlotIdx == 0) Color(0xFF00F5D4) else Color(0xFFFFD700),
                    fontSize = 8.4.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 1.dp, end = 2.dp),
                  )
                }
              }
            }
            if (rowItems.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      } else {
        val secRows = remember(secondaryOptions) { secondaryOptions.chunked(2) }
        secRows.forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            rowItems.forEach { sec ->
              val isMounted = draftSlot.secondaryType.equals(sec.id, ignoreCase = true)
              val compareSlotIdx = compareSecondaryIds.indexOfFirst { it.equals(sec.id, ignoreCase = true) }
              val isCompared = compareSlotIdx >= 0
              val iconBmp =
                remember(sec.id, RiftSpriteBaker.spriteVisualRevision, RiftSpriteBaker.customShip9Version) {
                  RiftSpriteBaker.getSecondaryAbilityIconBitmap(sec.id).asImageBitmap()
                }
              val tileAccent =
                when {
                  isMounted -> Color(0xFF00F5D4)
                  isCompared -> Color(0xFFFACC15)
                  else -> Color(0xFFC084FC)
                }
              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(82.dp)
                    .minimumInteractiveComponentSize()
                    .cockpitReticleSurface(
                      accent = tileAccent,
                      isSelected = isMounted || isCompared,
                      drawCornerTicks = isMounted || isCompared,
                      featherAlpha = if (isMounted) 0.44f else if (isCompared) 0.34f else 0.22f,
                    )
                    .clickable { onInspectWeapon(false, sec.id) }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("rift_frame_sec_${sec.id.lowercase(Locale.US)}"),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize(),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                  Image(
                    bitmap = iconBmp,
                    contentDescription = sec.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp),
                  )
                  Text(
                    text = sec.shortLabel.uppercase(Locale.US),
                    color = if (isCompared) Color(0xFFFFD700) else Color.White,
                    fontSize = 9.4.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = if (isMounted) "${sec.pointCost}P • ON" else "${sec.pointCost}P",
                    color = if (isMounted) Color(0xFF00F5D4) else Color(0xFFFACC15),
                    fontSize = 8.6.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    maxLines = 1,
                    softWrap = false,
                  )
                }
                if (isCompared) {
                  Text(
                    text = "#${compareSlotIdx + 1}",
                    color = if (compareSlotIdx == 0) Color(0xFF00F5D4) else Color(0xFFFFD700),
                    fontSize = 8.4.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 1.dp, end = 2.dp),
                  )
                }
              }
            }
            if (rowItems.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }

    // Pinned Bottom-Left COMPARE (N/2) Button
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .padding(end = 18.dp)
          .height(48.dp)
          .minimumInteractiveComponentSize()
          .cockpitReticleSurface(
            accent = if (activeCompareCount > 0) Color(0xFF00F5D4) else Color(0xFF38BDF8),
            isSelected = activeCompareCount > 0,
            drawCornerTicks = activeCompareCount > 0,
            featherAlpha = if (activeCompareCount > 0) 0.44f else 0.24f,
          )
          .clickable { onOpenWeaponCompare(isPriTab) }
          .padding(horizontal = 10.dp)
          .testTag("rift_frame_compare_weapon_button"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "COMPARE ($activeCompareCount/2)",
        color = if (activeCompareCount > 0) Color(0xFF00F5D4) else Color.White,
        fontSize = 10.4.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 0.8.sp,
        maxLines = 1,
        softWrap = false,
      )
    }
  }
}

@Composable
private fun CosmeticLiveMiniPreview(
  item: CosmeticCatalogItem,
  shipId: Int,
  animPhaseRad: Float,
  sizeDp: Dp = 52.dp,
) {
  val clampedSid = shipId.coerceIn(1, 10)
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val artSet = RiftSpriteBaker.activeShipArtSet
  val customRev = RiftSpriteBaker.customShip9Version
  val visualRev = RiftVisualForgeState.visualRevision
  val shipRawBmp =
    remember(clampedSid, item.category, spriteRev, artSet, customRev, visualRev) {
      if (item.category == "HVT_HALO") {
        RiftSpriteBaker.getShipSprite(shipId = clampedSid, isAllied = true, isHitFlashing = false, trimStyleOverride = 0)
      } else {
        null
      }
    }
  val accent = Color(item.accentColorHex)

  Canvas(modifier = Modifier.size(sizeDp)) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = min(size.width, size.height) * 0.45f
    val cycle = ((animPhaseRad / (2f * PI.toFloat())) % 1f + 1f) % 1f

    // Subtle dark circular backdrop feather so VFX pop cleanly
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(accent.copy(alpha = 0.22f), Color(0x88040B18), Color.Transparent),
          center = Offset(cx, cy),
          radius = r * 1.10f,
        ),
      radius = r * 1.10f,
      center = Offset(cx, cy),
    )

    if (item.category == "KILL_FINISHER") {
      val prog = cycle
      val inv = (1f - prog).coerceIn(0.10f, 1f)
      when (item.id.coerceIn(0, 5)) {
        0 -> {
          // 0: Plasma Supernova cyan-amber dual rings
          val outerR = (r * (0.28f + prog * 0.72f)).coerceAtLeast(3f)
          val innerR = (r * (0.16f + prog * 0.52f)).coerceAtLeast(2f)
          drawCircle(Color(0xFF00E5FF).copy(alpha = inv * 0.92f), outerR, Offset(cx, cy), style = Stroke(2.2.dp.toPx()))
          drawCircle(Color(0xFFF59E0B).copy(alpha = inv * 0.88f), innerR, Offset(cx, cy), style = Stroke(1.8.dp.toPx()))
          drawCircle(Color.White.copy(alpha = inv * 0.85f), r * (0.22f * inv + 0.08f), Offset(cx, cy))
        }
        1 -> {
          // 1: Gravity Implosion inward violet collapse
          val collapseR = (r * (1.0f - prog * 0.78f)).coerceAtLeast(3f)
          drawCircle(Color(0xFF818CF8).copy(alpha = 0.35f + prog * 0.60f), collapseR, Offset(cx, cy), style = Stroke(2.0.dp.toPx()))
          drawCircle(Color(0xFFA855F7).copy(alpha = 0.45f + prog * 0.45f), collapseR * 0.62f, Offset(cx, cy), style = Stroke(1.4.dp.toPx()))
          for (i in 0 until 6) {
            val a = animPhaseRad * 1.6f + i * (PI.toFloat() / 3f)
            val sR = collapseR * 1.05f
            val eR = (collapseR * 0.36f).coerceAtLeast(2f)
            drawLine(
              color = Color(0xFFC084FC).copy(alpha = 0.85f),
              start = Offset(cx + cos(a) * sR, cy + sin(a) * sR),
              end = Offset(cx + cos(a) * eR, cy + sin(a) * eR),
              strokeWidth = 1.6.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          drawCircle(Color(0xFF1E1B4B), r * 0.24f, Offset(cx, cy))
          drawCircle(Color.White.copy(alpha = 0.75f + prog * 0.25f), r * 0.14f, Offset(cx, cy), style = Stroke(1.2.dp.toPx()))
        }
        2 -> {
          // 2: Solar Crown golden flare rays
          val crownR = (r * (0.26f + prog * 0.70f)).coerceAtLeast(3f)
          drawCircle(Color(0xFFFFD700).copy(alpha = inv * 0.90f), crownR * 0.78f, Offset(cx, cy), style = Stroke(2.0.dp.toPx()))
          for (i in 0 until 10) {
            val a = animPhaseRad * 0.8f + i * (PI.toFloat() * 0.2f)
            val tipR = if (i % 2 == 0) crownR * 1.08f else crownR * 0.66f
            drawLine(
              color = if (i % 2 == 0) Color(0xFFFFD700).copy(alpha = inv) else Color(0xFFF59E0B).copy(alpha = inv * 0.85f),
              start = Offset(cx + cos(a) * (r * 0.16f), cy + sin(a) * (r * 0.16f)),
              end = Offset(cx + cos(a) * tipR, cy + sin(a) * tipR),
              strokeWidth = if (i % 2 == 0) 2.2.dp.toPx() else 1.4.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          drawCircle(Color(0xFFFEF08A).copy(alpha = inv), r * 0.22f, Offset(cx, cy))
        }
        3 -> {
          // 3: Void Rift amethyst crystalline shards
          val shardR = (r * (0.28f + prog * 0.72f)).coerceAtLeast(3f)
          drawCircle(Color(0xFFC084FC).copy(alpha = inv * 0.72f), shardR * 0.74f, Offset(cx, cy), style = Stroke(1.6.dp.toPx()))
          for (i in 0 until 6) {
            val a = -animPhaseRad * 0.9f + i * (PI.toFloat() / 3f)
            val sx = cx + cos(a) * shardR
            val sy = cy + sin(a) * shardR
            val px = -sin(a) * (r * 0.14f)
            val py = cos(a) * (r * 0.14f)
            val crystal =
              Path().apply {
                moveTo(sx, sy)
                lineTo(cx + cos(a) * (shardR * 0.42f) + px, cy + sin(a) * (shardR * 0.42f) + py)
                lineTo(cx + cos(a) * (shardR * 0.22f), cy + sin(a) * (shardR * 0.22f))
                lineTo(cx + cos(a) * (shardR * 0.42f) - px, cy + sin(a) * (shardR * 0.42f) - py)
                close()
              }
            drawPath(crystal, Color(0xFFE879F9).copy(alpha = inv * 0.88f))
          }
          drawCircle(Color.White.copy(alpha = inv), r * 0.16f, Offset(cx, cy))
        }
        4 -> {
          // 4: Apex Singularity crimson-cyan collapse
          val outerR = (r * (0.30f + prog * 0.68f)).coerceAtLeast(3f)
          val innerR = (r * (0.95f - prog * 0.68f)).coerceAtLeast(3f)
          drawCircle(Color(0xFFF43F5E).copy(alpha = inv * 0.92f), outerR, Offset(cx, cy), style = Stroke(2.2.dp.toPx()))
          drawCircle(Color(0xFF00F5D4).copy(alpha = 0.40f + prog * 0.55f), innerR, Offset(cx, cy), style = Stroke(1.7.dp.toPx()))
          for (i in 0 until 4) {
            val a = animPhaseRad * 1.8f + i * (PI.toFloat() * 0.5f)
            drawLine(
              color = if (i % 2 == 0) Color(0xFFF43F5E).copy(alpha = inv) else Color(0xFF00F5D4).copy(alpha = 0.85f),
              start = Offset(cx + cos(a) * (r * 0.20f), cy + sin(a) * (r * 0.20f)),
              end = Offset(cx + cos(a) * outerR, cy + sin(a) * outerR),
              strokeWidth = 1.8.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          drawCircle(Color(0xFF090D18), r * 0.22f, Offset(cx, cy))
          drawCircle(Color(0xFF00F5D4), r * 0.12f, Offset(cx, cy))
        }
        else -> {
          // 5: Quantum Prism prismatic starburst
          val burstR = (r * (0.28f + prog * 0.72f)).coerceAtLeast(3f)
          val prismColors = listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFFF43F5E), Color(0xFFFACC15), Color(0xFF34D399))
          for (i in 0 until 12) {
            val a = animPhaseRad * 1.2f + i * (PI.toFloat() / 6f)
            val col = prismColors[i % prismColors.size]
            drawLine(
              color = col.copy(alpha = inv * 0.92f),
              start = Offset(cx + cos(a) * (r * 0.14f), cy + sin(a) * (r * 0.14f)),
              end = Offset(cx + cos(a) * burstR, cy + sin(a) * burstR),
              strokeWidth = 1.9.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          drawCircle(Color.White.copy(alpha = inv), r * 0.22f, Offset(cx, cy))
        }
      }
    } else {
      // HVT_HALO: Miniature ship sprite centered inside exact animated Leader Halo (0..4)
      val haloR = r * 0.88f
      when (item.id.coerceIn(0, 4)) {
        0 -> {
          // 0: Amber reticle
          drawCircle(Color(0xFFF59E0B).copy(alpha = 0.75f), haloR, Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
          for (i in 0 until 4) {
            val a = animPhaseRad * 0.6f + i * (PI.toFloat() * 0.5f)
            drawLine(
              color = Color(0xFFFACC15),
              start = Offset(cx + cos(a) * (haloR * 0.76f), cy + sin(a) * (haloR * 0.76f)),
              end = Offset(cx + cos(a) * (haloR * 1.06f), cy + sin(a) * (haloR * 1.06f)),
              strokeWidth = 1.7.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
        }
        1 -> {
          // 1: Twin rotating gold crown rings
          val deg = Math.toDegrees(animPhaseRad.toDouble()).toFloat()
          drawArc(
            color = Color(0xFFFFD700),
            startAngle = deg,
            sweepAngle = 125f,
            useCenter = false,
            topLeft = Offset(cx - haloR, cy - haloR),
            size = Size(haloR * 2f, haloR * 2f),
            style = Stroke(2.0.dp.toPx(), cap = StrokeCap.Round),
          )
          drawArc(
            color = Color(0xFFFFD700),
            startAngle = deg + 180f,
            sweepAngle = 125f,
            useCenter = false,
            topLeft = Offset(cx - haloR, cy - haloR),
            size = Size(haloR * 2f, haloR * 2f),
            style = Stroke(2.0.dp.toPx(), cap = StrokeCap.Round),
          )
          val innerR = haloR * 0.78f
          drawArc(
            color = Color(0xFFFEF08A).copy(alpha = 0.88f),
            startAngle = -deg + 35f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(cx - innerR, cy - innerR),
            size = Size(innerR * 2f, innerR * 2f),
            style = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round),
          )
          drawArc(
            color = Color(0xFFFEF08A).copy(alpha = 0.88f),
            startAngle = -deg + 215f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(cx - innerR, cy - innerR),
            size = Size(innerR * 2f, innerR * 2f),
            style = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round),
          )
        }
        2 -> {
          // 2: Orbiting violet singularity nodes
          drawCircle(Color(0xFFA855F7).copy(alpha = 0.72f), haloR * 0.90f, Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
          for (i in 0 until 4) {
            val a = animPhaseRad * 1.4f + i * (PI.toFloat() * 0.5f)
            drawCircle(Color(0xFFE879F9), 2.8.dp.toPx(), Offset(cx + cos(a) * haloR * 0.90f, cy + sin(a) * haloR * 0.90f))
            drawCircle(Color.White, 1.3.dp.toPx(), Offset(cx + cos(a) * haloR * 0.90f, cy + sin(a) * haloR * 0.90f))
          }
        }
        3 -> {
          // 3: Cyan-crimson apex aegis
          val deg = Math.toDegrees(animPhaseRad.toDouble()).toFloat() * 1.15f
          drawArc(
            color = Color(0xFF00F5D4),
            startAngle = deg,
            sweepAngle = 145f,
            useCenter = false,
            topLeft = Offset(cx - haloR, cy - haloR),
            size = Size(haloR * 2f, haloR * 2f),
            style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round),
          )
          drawArc(
            color = Color(0xFFF43F5E),
            startAngle = deg + 180f,
            sweepAngle = 145f,
            useCenter = false,
            topLeft = Offset(cx - haloR, cy - haloR),
            size = Size(haloR * 2f, haloR * 2f),
            style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round),
          )
          drawCircle(Color(0x5538BDF8), haloR * 0.74f, Offset(cx, cy), style = Stroke(1.1.dp.toPx()))
        }
        else -> {
          // 4: Obsidian-cyan vanguard crown
          drawCircle(Color(0xFF0F172A), haloR * 0.96f, Offset(cx, cy), style = Stroke(3.2.dp.toPx()))
          drawCircle(Color(0xFF38BDF8).copy(alpha = 0.92f), haloR * 0.92f, Offset(cx, cy), style = Stroke(1.6.dp.toPx()))
          for (i in 0 until 6) {
            val a = -animPhaseRad * 0.9f + i * (PI.toFloat() / 3f)
            drawLine(
              color = Color(0xFF00F5D4),
              start = Offset(cx + cos(a) * (haloR * 0.80f), cy + sin(a) * (haloR * 0.80f)),
              end = Offset(cx + cos(a) * (haloR * 1.08f), cy + sin(a) * (haloR * 1.08f)),
              strokeWidth = 1.9.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
        }
      }

      if (shipRawBmp != null) {
        val shipPx = min(size.width, size.height) * 0.58f
        if (shipPx > 4f) {
          drawIntoCanvas { canvas ->
            RiftPlayfieldEntityRenderer.drawShipWithShadow(
              canvas = canvas.nativeCanvas,
              bmp = shipRawBmp,
              cx = cx,
              cy = cy,
              headingRad = -35f * (PI.toFloat() / 180f),
              drawSize = shipPx,
              skinStyleOverride = 0,
              shipId = clampedSid,
              speedRatio = 0.55f,
              isAfterburner = false,
              isPhaseShieldActive = false,
              tSec = animPhaseRad * 0.65f,
              lowGraphics = RiftSpriteBaker.lowGraphicsMode,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun HangarRightCosmeticsBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  shardText: String,
  liveResonance: Int,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  targetShipId: Int,
  targetShipName: String,
  isTargetShipCharged: Boolean,
  cosmeticRefreshNonce: Int,
  previewSkinId: Int? = null,
  previewFinisherId: Int? = null,
  previewHaloStyleId: Int? = null,
  localPrefs: LocalPilotPrefs,
  currentUserId: String,
  statusBanner: String? = null,
  showShareBuildAction: Boolean = false,
  onShareBuild: () -> Unit = {},
  onPreviewCosmetic: (CosmeticCatalogItem) -> Unit = {},
  onEquipOrBuyCosmetic: (Int, CosmeticCatalogItem) -> Unit = { _, _ -> },
) {
  val hudShadow = remember { Shadow(color = Color(0xE6020611), offset = Offset(0f, 1f), blurRadius = 6f) }
  val uidOrNull = currentUserId.ifBlank { null }
  val clampedSid = targetShipId.coerceIn(1, 10)
  val cleanShipTitle = remember(targetShipName) { targetShipName.trim().uppercase(Locale.US) }
  var selectedCategory by remember { mutableStateOf("HULL_TRIM") }

  fun resolveEffectiveEquippedId(category: String): Int {
    val saved = localPrefs.getEquippedShipCosmeticId(category, clampedSid, uidOrNull)
    val savedItem = RiftProgressionCatalog.getCosmeticItem(category, saved)
    return if (saved > 0 && savedItem != null && RiftProgressionCatalog.isRankedCosmeticItem(savedItem)) {
      if (RiftProgressionCatalog.isRankedCosmeticActive(savedItem, liveResonance)) saved else 0
    } else {
      saved
    }
  }

  val equippedForCategory =
    remember(clampedSid, selectedCategory, uidOrNull, cosmeticRefreshNonce, liveResonance) {
      resolveEffectiveEquippedId(selectedCategory)
    }
  val previewedIdForCategory =
    when (selectedCategory) {
      "HULL_TRIM" -> previewSkinId
      "KILL_FINISHER" -> previewFinisherId
      else -> previewHaloStyleId
    }
  val rawItemsForTab =
    remember(selectedCategory) {
      when (selectedCategory) {
        "HULL_TRIM" -> RiftProgressionCatalog.hullTrims
        "KILL_FINISHER" -> RiftProgressionCatalog.killFinishers
        else -> RiftProgressionCatalog.hvtHalos
      }
    }
  val defaultItems = remember(rawItemsForTab) { rawItemsForTab.filter { it.id == 0 } }
  val resonanceItems =
    remember(rawItemsForTab) {
      rawItemsForTab
        .filter { it.id > 0 && !RiftProgressionCatalog.isPaidPerShipCosmetic(it) }
        .sortedBy { it.freeAtResonance }
    }
  val paidItems =
    remember(rawItemsForTab) {
      rawItemsForTab
        .filter { RiftProgressionCatalog.isPaidPerShipCosmetic(it) }
        .sortedBy { it.shardCost }
    }
  val orderedItemsWithHeaders =
    remember(defaultItems, resonanceItems, paidItems, cleanShipTitle) {
      buildList<Pair<String?, CosmeticCatalogItem?>> {
        defaultItems.forEach { add(null to it) }
        if (resonanceItems.isNotEmpty()) {
          add("RESONANCE • ALL SHIPS" to null)
          resonanceItems.forEach { add(null to it) }
        }
        if (paidItems.isNotEmpty()) {
          add("SHARD EXCLUSIVE • $cleanShipTitle" to null)
          paidItems.forEach { add(null to it) }
        }
      }
    }

  Column(
    modifier = Modifier.fillMaxSize().testTag("rift_frame_right_cosmetics_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap.coerceAtMost(5.dp)),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = "$cleanShipTitle COSMETICS",
      accent = Color(0xFFFFD700),
      trailingLabel = if (showShareBuildAction) "SHARE >" else null,
      trailingTag = if (showShareBuildAction) "rift_frame_share_build" else null,
      onTrailingClick = if (showShareBuildAction) onShareBuild else null,
    )

    // Slim Single-Line Live Resonance & Rift Shards Readout
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 14.dp)
          .chamferedSciFiPodSurface(
            isRightSide = true,
            primaryBorder = Color(0xFFC084FC),
            secondaryBorder = Color(0xFF00F5D4),
          )
          .padding(horizontal = 8.dp, vertical = 3.dp),
      verticalArrangement = Arrangement.spacedBy(1.5.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        ResonanceCrestIcon(sizeDp = 11.dp)
        Text(
          text = "LIVE ${formatOverwatchResonance(liveResonance)}",
          color = Color(0xFFFFD700),
          fontSize = 10.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(
          text = "•",
          color = Color(0xFF64748B),
          fontSize = 10.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
        )
        RiftShardGemIcon(sizeDp = 11.dp)
        Text(
          text = shardText,
          color = Color(0xFF00F5D4),
          fontSize = 10.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
      if (!statusBanner.isNullOrBlank()) {
        Text(
          text = statusBanner,
          color = Color(0xFF00F5D4),
          fontSize = 9.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
      }
    }

    // 3 Crisp Category Tabs (SKINS / FINISH / HALOS, height = 48.dp, zero ALL tab)
    val tabs =
      listOf(
        Triple("HULL_TRIM", "SKINS", "hangar_cosmetic_tab_skins"),
        Triple("KILL_FINISHER", "FINISH", "hangar_cosmetic_tab_finish"),
        Triple("HVT_HALO", "HALOS", "hangar_cosmetic_tab_halos"),
      )
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      tabs.forEach { (cat, label, tag) ->
        val isActiveTab = selectedCategory == cat
        val tabAccent =
          when (cat) {
            "HULL_TRIM" -> Color(0xFF00F5D4)
            "KILL_FINISHER" -> Color(0xFFFB7185)
            else -> Color(0xFFFFD700)
          }
        Box(
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .minimumInteractiveComponentSize()
              .cockpitReticleSurface(
                accent = if (isActiveTab) tabAccent else Color(0xFF64748B),
                isSelected = isActiveTab,
                drawCornerTicks = isActiveTab,
                featherAlpha = if (isActiveTab) 0.46f else 0.12f,
              )
              .clickable { selectedCategory = cat }
              .testTag(tag),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            color = if (isActiveTab) tabAccent else Color(0xFFCBD5E1),
            fontSize = 10.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.6.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
          )
        }
      }
    }

    // Scrollable Cosmetic Rows with Live Animated Mini-Preview + Row Tap Preview + Right Action Pill
    val cosmeticPreviewSize = if (isTabletDeck) 48.dp else 40.dp
    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .padding(start = 12.dp)
          .verticalScroll(rememberScrollState())
          .padding(bottom = 22.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      orderedItemsWithHeaders.forEach { (sectionHeader, itemOrNull) ->
        val rowKey =
          if (sectionHeader != null) {
            "hdr_${selectedCategory}_$sectionHeader"
          } else {
            "item_${itemOrNull?.category}_${itemOrNull?.id}"
          }
        androidx.compose.runtime.key(rowKey) {
          if (sectionHeader != null) {
            val headerAccent = if (sectionHeader.startsWith("RESONANCE")) Color(0xFFFFD700) else Color(0xFF38BDF8)
            Text(
              text = sectionHeader,
              color = headerAccent,
              fontSize = 9.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              letterSpacing = 0.6.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 5.dp, bottom = 1.dp),
              style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
            )
          } else if (itemOrNull != null) {
            val item = itemOrNull
            val isPaidPerShip = RiftProgressionCatalog.isPaidPerShipCosmetic(item)
            val isRanked = RiftProgressionCatalog.isRankedCosmeticItem(item)
            val unlocked =
              if (isRanked) {
                RiftProgressionCatalog.isRankedCosmeticActive(item, liveResonance)
              } else {
                localPrefs.isShipCosmeticUnlocked(item.category, item.id, clampedSid, uidOrNull)
              }
            val equipped = unlocked && equippedForCategory == item.id
            val isPreviewing = previewedIdForCategory == item.id
            val isRowHighlighted = isPreviewing || equipped
            val rowAccent =
              when {
                isPreviewing -> Color(0xFF00F5D4)
                equipped -> Color(0xFF00F5D4)
                else -> Color(item.accentColorHex)
              }
            val itemSlug = "${item.category.lowercase(Locale.US)}_${item.id}"

            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 56.dp)
                  .minimumInteractiveComponentSize()
                  .cockpitReticleSurface(
                    accent = rowAccent,
                    isSelected = isRowHighlighted,
                    drawCornerTicks = isRowHighlighted,
                    featherAlpha =
                      when {
                        isPreviewing -> 0.46f
                        equipped -> 0.36f
                        else -> 0.08f
                      },
                  )
                  .clickable { onPreviewCosmetic(item) }
                  .padding(horizontal = 5.dp, vertical = 4.dp)
                  .testTag("hangar_cosmetic_item_$itemSlug"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              if (item.category == "HULL_TRIM") {
                LiveCoreSpinning25dShipCard(
                  shipId = clampedSid,
                  shipSpinDeg = shipSpinDeg,
                  fluxOrbitRad = fluxOrbitRad,
                  isCharged = isTargetShipCharged,
                  isBestShip = false,
                  isSelected = isRowHighlighted,
                  sizeDp = cosmeticPreviewSize,
                  trimStyleOverride = item.id.coerceIn(0, 5),
                )
              } else {
                CosmeticLiveMiniPreview(
                  item = item,
                  shipId = clampedSid,
                  animPhaseRad = fluxOrbitRad,
                  sizeDp = cosmeticPreviewSize,
                )
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = item.name.uppercase(Locale.US),
                  color = if (isRowHighlighted) Color.White else Color(0xFFE2E8F0),
                  fontSize = 9.8.sp,
                  lineHeight = 11.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )
                Text(
                  text =
                    when {
                      isPreviewing && isRanked && !unlocked && item.freeAtResonance > 0 ->
                        "NEEDS ${formatOverwatchResonance(item.freeAtResonance)}+"
                      isPreviewing -> "PREVIEWING"
                      isPaidPerShip -> "FOR $cleanShipTitle"
                      isRanked && item.freeAtResonance > 0 -> "ALL SHIPS • RANKED"
                      else -> "STANDARD ISSUE"
                    },
                  color =
                    when {
                      isPreviewing && isRanked && !unlocked && item.freeAtResonance > 0 -> Color(0xFFFACC15)
                      isPreviewing -> Color(0xFF00F5D4)
                      isPaidPerShip -> Color(0xFF38BDF8)
                      isRanked && item.freeAtResonance > 0 -> Color(0xFFCBD5E1)
                      else -> Color(0xFF94A3B8)
                    },
                  fontSize = 8.8.sp,
                  lineHeight = 10.6.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                )
              }

              // Right >= 48dp Action Pill (ACTIVE / EQUIP / BUY [Shard] X / [Crest] X+)
              val actionEnabled = !equipped && (unlocked || isPaidPerShip)
              val pillAccent =
                when {
                  equipped -> Color(0xFF00F5D4)
                  unlocked -> Color(0xFF00F5D4)
                  isPaidPerShip -> Color(0xFFFACC15)
                  else -> Color(0xFF94A3B8)
                }
              Row(
                modifier =
                  Modifier.heightIn(min = 48.dp)
                    .minimumInteractiveComponentSize()
                    .cockpitReticleSurface(
                      accent = pillAccent,
                      isSelected = actionEnabled,
                      drawCornerTicks = false,
                      featherAlpha =
                        when {
                          equipped -> 0.0f
                          actionEnabled -> 0.34f
                          else -> 0.10f
                        },
                    )
                    .clickable(enabled = actionEnabled) {
                      onEquipOrBuyCosmetic(clampedSid, item)
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("hangar_cosmetic_action_$itemSlug"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                when {
                  equipped -> {
                    Text(
                      text = "ACTIVE",
                      color = Color(0xFF00F5D4),
                      fontSize = 9.4.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                  }
                  unlocked -> {
                    Text(
                      text = "EQUIP",
                      color = Color.White,
                      fontSize = 9.4.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                  }
                  isPaidPerShip -> {
                    Text(
                      text = "BUY",
                      color = Color(0xFFFACC15),
                      fontSize = 9.2.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                    RiftShardGemIcon(sizeDp = 10.dp)
                    Text(
                      text = "${item.shardCost}",
                      color = Color(0xFFFACC15),
                      fontSize = 9.2.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      softWrap = false,
                      style = TextStyle(shadow = hudShadow, platformStyle = PlatformTextStyle(includeFontPadding = false)),
                    )
                  }
                  else -> {
                    ResonanceCrestIcon(sizeDp = 10.dp)
                    Text(
                      text = "${formatOverwatchResonance(item.freeAtResonance)}+",
                      color = Color(0xFFFFD700),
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
        }
      }
    }
  }
}

@Composable
internal fun ConduitRankTrackSideBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  liveResonance: Int,
  onInspectTierStage: (OverwatchCircularPrompt.InfoStageInspect) -> Unit,
) {
  val currentTier = remember(liveResonance) { RiftProgressionCatalog.getConduitTierForResonance(liveResonance) }

  Column(
    modifier = Modifier.fillMaxSize().testTag("conduit_rank_track_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = "CONDUIT TRACK",
      accent = Color(0xFFFFD700),
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      RiftProgressionCatalog.CONDUIT_RANK_TIERS.forEach { tier ->
        val isCurrent = currentTier.title == tier.title
        val isReached = liveResonance >= tier.minResonance
        val tierAccent = Color(tier.accentColorHex)

        RiftVerticalCard(
          modifier = Modifier.fillMaxWidth(),
          title = tier.title.uppercase(Locale.US),
          subtitle = "Start match with ${tier.startingBounty} Resonance",
          accent = if (isCurrent) Color(0xFF00F5D4) else tierAccent,
          secondaryAccent = if (isReached) Color(0xFFFACC15) else Color(0xFF38BDF8),
          isRightColumn = true,
          isHighlighted = isCurrent,
          isCompactPeer = !isCurrent,
          badgeText =
            when {
              isCurrent -> "ACTIVE"
              isReached -> "EARNED"
              else -> "${tier.minResonance}+"
            },
          badgeColor = if (isCurrent) Color(0xFF00F5D4) else tierAccent,
          showBadgeResonanceIcon = !isCurrent && !isReached,
          statusLabel = "MIN ${formatOverwatchResonance(tier.minResonance)} LIVE RESONANCE",
          statusColor = if (isReached) Color(0xFFFACC15) else Color(0xFF94A3B8),
          minHeightDp = if (isCurrent) 112.dp else 52.dp,
          testTag = "conduit_tier_${tier.title.lowercase(Locale.US).replace(" ", "_")}",
          visualContent = { visualDp ->
            Box(
              modifier =
                Modifier.size(visualDp)
                  .drawBehind {
                    val r = size.minDimension * 0.46f
                    drawCircle(
                      brush = Brush.radialGradient(listOf(tierAccent.copy(alpha = 0.24f), Color.Transparent)),
                      radius = r * 1.1f,
                      center = center,
                    )
                    drawCircle(
                      color = tierAccent.copy(alpha = 0.85f),
                      radius = r,
                      center = center,
                      style = Stroke(width = 1.25.dp.toPx()),
                    )
                  },
              contentAlignment = Alignment.Center,
            ) {
              ResonanceCrestIcon(sizeDp = visualDp * 0.65f)
            }
          },
          onClick = {
            onInspectTierStage(
              OverwatchCircularPrompt.InfoStageInspect(
                kicker = "CONDUIT RANK TIER",
                title = tier.title.uppercase(Locale.US),
                badge =
                  if (isCurrent) "ACTIVE RANK"
                  else if (isReached) "ACTIVE TIER"
                  else "${formatOverwatchResonance(tier.minResonance)} LIVE RESONANCE",
                summary =
                  "Maintaining ${formatOverwatchResonance(tier.minResonance)} Live Resonance sets your starting match Resonance baseline to ${tier.startingBounty}.",
                tacticalNote = "Pure competitive tier progression — zero paid combat advantages.",
                accentHex = tier.accentColorHex,
                showResonanceCrest = true,
              )
            )
          },
        )
      }

      RiftProgressionCatalog.frameSlotGates
        .filter { it.freeAtResonance > 0 }
        .forEach { gate ->
          val active = liveResonance >= gate.freeAtResonance
          RiftVerticalCard(
            modifier = Modifier.fillMaxWidth(),
            title = gate.slotId.uppercase(Locale.US),
            subtitle = "Active at ${formatOverwatchResonance(gate.freeAtResonance)} Live Resonance",
            accent = if (active) Color(0xFF00F5D4) else Color(0xFFC084FC),
            isRightColumn = true,
            isHighlighted = active,
            isCompactPeer = !active,
            badgeText = if (active) "ACTIVE" else "${gate.freeAtResonance}+",
            badgeColor = if (active) Color(0xFF00F5D4) else Color(0xFFC084FC),
            showBadgeResonanceIcon = !active,
            statusLabel = gate.archetypeTitle.uppercase(Locale.US),
            statusColor = Color(0xFFCBD5E1),
            minHeightDp = if (active) 108.dp else 52.dp,
            testTag = "conduit_milestone_${gate.slotId.lowercase(Locale.US).replace(" ", "_")}",
            visualContent = { visualDp ->
              ResonanceCrestIcon(sizeDp = visualDp * 0.72f)
            },
            onClick = {
              onInspectTierStage(
                OverwatchCircularPrompt.InfoStageInspect(
                  kicker = "RANKED FRAME MILESTONE",
                  title = "${gate.slotId.uppercase(Locale.US)} • ${gate.archetypeTitle.uppercase(Locale.US)}",
                  badge =
                    if (active) "ACTIVE BY LIVE RESONANCE"
                    else "${formatOverwatchResonance(gate.freeAtResonance)} LIVE RESONANCE",
                  summary = "Active at ${formatOverwatchResonance(gate.freeAtResonance)} Live Resonance.",
                  tacticalNote =
                    "Ranked loadout bay maintained strictly through Live Resonance. Dropping below ${formatOverwatchResonance(gate.freeAtResonance)} preserves your saved build and switches to Frame A.",
                  accentHex = 0xFFC084FCL,
                  shipId = 10,
                  showResonanceCrest = true,
                )
              )
            },
          )
        }
    }
  }
}

@Composable
internal fun ShardStoreLeftTreasuryBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  shardText: String,
  liveResonance: Int,
  activeCustomSlotId: String,
  purchaseStatusMessage: String?,
  localPrefs: LocalPilotPrefs,
  currentUserId: String,
  indicatedShipId: Int = 1,
  shipSpinDeg: Float = 0f,
  fluxOrbitRad: Float = 0f,
  onBackToHub: () -> Unit,
  onInspectFrameB: (FrameSlotGateInfo, Boolean, Boolean) -> Unit,
  onInspectPaidSkin: (CosmeticCatalogItem, Boolean, Boolean) -> Unit,
  onOpenRiftFrameBay: () -> Unit,
  onOpenConduitQuests: () -> Unit,
) {
  val uidOrNull = currentUserId.ifBlank { null }
  val normalizedActiveId = localPrefs.normalizeCustomSlotId(activeCustomSlotId)
  val isTesterMode = RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE
  val frameBGate = remember { RiftProgressionCatalog.getFrameSlotGate("Frame B") }
  val isFrameBOwned = isFrameBPurchasedInPrefs(localPrefs, uidOrNull)
  val isFrameBSelected = isFrameBOwned && normalizedActiveId == "Frame B"
  val paidSkins =
    remember {
      RiftProgressionCatalog.hullTrims.filter { RiftProgressionCatalog.isPaidPerShipCosmetic(it) }
    }
  val equippedSkinId = localPrefs.getEquippedShipCosmeticId("HULL_TRIM", indicatedShipId, uidOrNull)
  val spotlightSkinId =
    paidSkins.firstOrNull { it.id == equippedSkinId }?.id ?: paidSkins.firstOrNull()?.id ?: 1

  Column(
    modifier = Modifier.fillMaxSize().testTag("shard_store_left_summary_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = "SHARD STORE",
      accent = Color(0xFF00F5D4),
      trailingLabel = "CONDUIT >",
      trailingTag = "shard_vault_open_quests",
      onTrailingClick = onOpenConduitQuests,
      onBackToHub = onBackToHub,
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      // Live Treasury & Billing Status Shelf
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .chamferedSciFiPodSurface(
              isRightSide = false,
              primaryBorder = Color(0xFF00F5D4),
              secondaryBorder = Color(0xFFFFD700),
            )
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          RiftShardGemIcon(sizeDp = 16.dp)
          Text(
            text = "$shardText RIFT SHARDS",
            color = Color(0xFF00F5D4),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
          ResonanceCrestIcon(sizeDp = 12.dp)
          Text(
            text = "LIVE ${formatOverwatchResonance(liveResonance)} RESONANCE",
            color = Color(0xFFFFD700),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
          )
        }
        Text(
          text =
            purchaseStatusMessage
              ?: if (isTesterMode) {
                "Tester Treasury active (999 non-depleting Shards). Google Play Billing by ${RiftBillingManager.STUDIO_LEGAL_NAME}."
              } else {
                "Google Play Billing active (${RiftBillingManager.STUDIO_LEGAL_NAME}). Unlock Frame B or permanent Ship Skins below."
              },
          color = if (purchaseStatusMessage != null) Color(0xFF00F5D4) else Color(0xFFCBD5E1),
          fontSize = 9.5.sp,
          fontFamily = FontFamily.SansSerif,
        )
      }

      // Single Purchasable Frame B Bay Card (50 Shards, permanent once bought)
      RiftVerticalCard(
        modifier = Modifier.fillMaxWidth(),
        title = "FRAME B BAY",
        subtitle = "Permanent custom 100-point bay",
        accent = if (isFrameBSelected) Color(0xFF00F5D4) else Color(0xFFC084FC),
        secondaryAccent = if (isFrameBOwned) Color(0xFF38BDF8) else Color(0xFFFACC15),
        isRightColumn = false,
        isHighlighted = isFrameBSelected || isFrameBOwned,
        badgeText =
          when {
            isFrameBSelected -> "ACTIVE"
            isFrameBOwned -> "OWNED"
            else -> "PERMANENT"
          },
        badgeColor = if (isFrameBSelected) Color(0xFF00F5D4) else Color(0xFFFACC15),
        shardCost = if (!isFrameBOwned) frameBGate.shardCost else null,
        statusLabel =
          when {
            isFrameBSelected -> "ACTIVE BAY"
            isFrameBOwned -> "TAP TO SELECT"
            else -> null
          },
        statusColor = if (isFrameBSelected) Color(0xFF00F5D4) else Color(0xFFC084FC),
        minHeightDp = 96.dp,
        testTag = "shard_vault_slot_B",
        visualContent = { visualDp ->
          PrismaticShardClusterEmblem(
            sizeDp = visualDp,
            accentColor = if (isFrameBSelected) Color(0xFF00F5D4) else Color(0xFFC084FC),
            crystalCount = if (isFrameBOwned) 3 else 2,
          )
        },
        onClick = { onInspectFrameB(frameBGate, isFrameBOwned, isFrameBSelected) },
      )

      // Permanent Purchasable Ship Skins (per-ship ownership for the indicated ship)
      paidSkins.forEach { skin ->
        val owned = localPrefs.isShipCosmeticUnlocked("HULL_TRIM", skin.id, indicatedShipId, uidOrNull)
        val equipped = owned && equippedSkinId == skin.id
        val isSpotlightSkin = skin.id == spotlightSkinId
        val skinAccent = Color(skin.accentColorHex)

        RiftVerticalCard(
          modifier = Modifier.fillMaxWidth(),
          title = skin.name.uppercase(Locale.US),
          subtitle = skin.summary,
          accent = if (equipped) Color(0xFF00F5D4) else skinAccent,
          secondaryAccent = if (owned) Color(0xFFFACC15) else Color(0xFF38BDF8),
          isRightColumn = false,
          isHighlighted = isSpotlightSkin,
          isCompactPeer = !isSpotlightSkin,
          badgeText =
            when {
              equipped -> "EQUIPPED"
              owned -> "OWNED"
              else -> "SHIP SKIN"
            },
          badgeColor = if (equipped) Color(0xFF00F5D4) else skinAccent,
          shardCost = if (!owned) skin.shardCost else null,
          statusLabel =
            when {
              equipped -> "ACTIVE LIVERY"
              owned -> "TAP TO EQUIP"
              else -> null
            },
          statusColor = if (equipped) Color(0xFF00F5D4) else Color(0xFFFACC15),
          minHeightDp = if (isSpotlightSkin) 114.dp else 54.dp,
          testTag = "shard_store_skin_${skin.id}",
          visualContent = { visualDp ->
            LiveCoreSpinning25dShipCard(
              shipId = indicatedShipId,
              shipSpinDeg = shipSpinDeg,
              fluxOrbitRad = fluxOrbitRad,
              isCharged = false,
              isBestShip = false,
              isSelected = isSpotlightSkin || equipped,
              sizeDp = visualDp,
              trimStyleOverride = skin.id.coerceIn(0, 5),
            )
          },
          onClick = { onInspectPaidSkin(skin, owned, equipped) },
        )
      }

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .cockpitReticleSurface(
              accent = Color(0xFFC084FC),
              isSelected = true,
              drawCornerTicks = true,
              featherAlpha = 0.48f,
            )
            .clickable { onOpenRiftFrameBay() }
            .testTag("shard_vault_open_rift_frame"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "CONFIGURE RIFT FRAME >>",
          color = Color(0xFFE9D5FF),
          fontSize = 9.8.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
        )
      }
    }
  }
}

@Composable
internal fun ShardStoreRightPacksBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  currentUserId: String,
  callsign: String,
  onInspectSkuPack: (ShardVaultSkuPack, () -> Unit) -> Unit,
  onPurchaseResultBanner: (String, Long) -> Unit,
) {
  val context = LocalContext.current
  val activity = context as? Activity
  val coroutineScope = rememberCoroutineScope()
  var purchaseBusyProductId by remember { mutableStateOf<String?>(null) }
  var selectedPackIndex by remember { mutableIntStateOf(2) }

  Column(
    modifier = Modifier.fillMaxSize().testTag("shard_store_right_packs_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = "SHARD PACKS",
      accent = Color(0xFFFACC15),
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      RiftBillingManager.OFFICIAL_SKU_CATALOG.forEachIndexed { idx, sku ->
        val packAccent =
          when (sku.productId) {
            "shards_250" -> Color(0xFF38BDF8)
            "shards_700" -> Color(0xFF00F5D4)
            "shards_2000" -> Color(0xFFA855F7)
            else -> Color(0xFFFACC15)
          }
        val subtitle =
          if (sku.bonusShards > 0L) {
            "${formatOverwatchResonance(sku.shardAmount.toInt())} + ${sku.bonusShards} bonus shards"
          } else {
            "${formatOverwatchResonance(sku.shardAmount.toInt())} Rift Shards pack"
          }
        val isBusy = purchaseBusyProductId == sku.productId
        val isFeaturedPack = idx == selectedPackIndex

        RiftVerticalCard(
          modifier = Modifier.fillMaxWidth(),
          title = sku.title.uppercase(Locale.US),
          subtitle = subtitle,
          accent = packAccent,
          secondaryAccent = Color(0xFF00F5D4),
          isRightColumn = true,
          isHighlighted = isFeaturedPack,
          isCompactPeer = !isFeaturedPack,
          badgeText = sku.badgeLabel,
          badgeColor = packAccent,
          statusLabel = if (isBusy) "PROCESSING..." else "${sku.displayPriceUsd} • BUY PACK",
          statusColor = if (isBusy) Color(0xFF00F5D4) else Color.White,
          minHeightDp = if (isFeaturedPack) 112.dp else 52.dp,
          testTag = "shard_store_pack_${sku.productId}",
          visualContent = { visualDp ->
            PrismaticShardClusterEmblem(
              sizeDp = visualDp,
              accentColor = packAccent,
              crystalCount = (idx + 1).coerceAtMost(3),
            )
          },
          onClick = {
            selectedPackIndex = idx
            if (purchaseBusyProductId == null) {
              onInspectSkuPack(sku) {
                purchaseBusyProductId = sku.productId
                coroutineScope.launch {
                  try {
                    when (
                      val res =
                        RiftBillingManager.launchShardPackPurchaseFlow(
                          activity = activity,
                          sku = sku,
                          currentUid = currentUserId,
                          callsign = callsign,
                        )
                    ) {
                      is ShardPurchaseResult.VerifiedAndCredited -> {
                        onPurchaseResultBanner(
                          "CREDITED +${formatOverwatchResonance(res.shardsCredited.toInt())} RIFT SHARDS (${sku.title})",
                          res.shardsCredited,
                        )
                      }
                      is ShardPurchaseResult.TesterModeDormantNotice -> {
                        onPurchaseResultBanner(res.message, 0L)
                      }
                      is ShardPurchaseResult.BillingUnavailable -> {
                        onPurchaseResultBanner(res.reason, 0L)
                      }
                    }
                  } finally {
                    purchaseBusyProductId = null
                  }
                }
              }
            }
          },
        )
      }
    }
  }
}

@Composable
fun BuffIconPreview(buffType: Int, sizeDp: Int, accentColor: Color) {
  val visualRev = RiftVisualForgeState.visualRevision
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val bmp =
    remember(buffType, visualRev, spriteRev) {
      RiftSpriteBaker.getBuffIconBitmap(buffType).asImageBitmap()
    }
  Box(
    modifier =
      Modifier.size(sizeDp.dp).drawBehind {
        val radius = size.minDimension * 0.56f
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent),
              center = center,
              radius = radius.coerceAtLeast(1f),
            ),
          radius = radius,
          center = center,
        )
      },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size((sizeDp - 6).coerceAtLeast(16).dp)) {
      drawImage(
        image = bmp,
        dstOffset = IntOffset.Zero,
        dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
      )
    }
  }
}

@Composable
fun ShipSpritePreview(shipId: Int, sizeDp: Int = 32, isAllied: Boolean = true) {
  val clampedId = shipId.coerceIn(1, 10)
  val customVer = RiftSpriteBaker.customShip9Version
  val trimVer = if (isAllied) RiftSpriteBaker.activeHullTrimStyle else 0
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val artSet = RiftSpriteBaker.activeShipArtSet
  val visualRev = RiftVisualForgeState.visualRevision
  val shipName = remember(clampedId) { RiftCodex.getShipById(clampedId).name }
  val shipRawBmp =
    remember(clampedId, isAllied, customVer, trimVer, spriteRev, artSet, visualRev) {
      RiftSpriteBaker.getShipSprite(clampedId, isAllied = isAllied, isHitFlashing = false, trimStyleOverride = trimVer)
    }
  Canvas(
    modifier = Modifier.size(sizeDp.dp).semantics { contentDescription = shipName },
  ) {
    val drawSz = size.minDimension * 0.90f
    if (drawSz <= 4f) return@Canvas
    drawIntoCanvas { canvas ->
      RiftPlayfieldEntityRenderer.drawShipWithShadow(
        canvas = canvas.nativeCanvas,
        bmp = shipRawBmp,
        cx = center.x,
        cy = center.y,
        headingRad = -(PI.toFloat() * 0.5f),
        drawSize = drawSz,
        skinStyleOverride = trimVer,
        shipId = clampedId,
        speedRatio = 0.55f,
        isAfterburner = false,
        isPhaseShieldActive = false,
        tSec = 0.5f,
        lowGraphics = RiftSpriteBaker.lowGraphicsMode,
      )
    }
  }
}

