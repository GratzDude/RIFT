package com.example.ui

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.InputDevice
import android.view.KeyEvent
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.ArmadaMemberSlot
import com.example.data.CloudSyncHealth
import com.example.data.ConduitMissionDefinition
import com.example.data.LeaderboardEntry
import com.example.data.LocalPilotPrefs
import com.example.data.SyndicateChatMessage
import com.example.data.SyndicateInfo
import com.example.data.SyndicateMemberEntry
import com.example.data.SyndicateWarRecord
import com.example.data.UgcModeration
import com.example.data.formatSurvivalDurationSec
import com.example.data.snapCustomFivePercentScale
import com.example.engine.CustomGameConfig
import com.example.engine.DailyConduitDirective
import com.example.engine.DailyDirectiveMetric
import com.example.engine.MusicSynthArchetype
import com.example.engine.RankedGameMode
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftCodex
import com.example.engine.RiftGameEngine
import com.example.engine.RiftProgressionCatalog
import com.example.engine.RiftSoundSynthesizer
import com.example.engine.RiftSpriteBaker
import com.example.engine.RiftVisualForgeState
import com.example.engine.SpaceObstacleStyle
import com.example.engine.SyndicateCrestRecipe
import java.io.File
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import org.json.JSONObject

private fun cleanCodexShipName(rawName: String): String =
  rawName.replace(Regex("^#?[0-9]+[-\\s]*"), "").trim().uppercase(Locale.US)

private fun cleanDisplayShipTitle(shipId: Int, rawName: String): String =
  if (shipId == 10) "RIFT FRAME" else cleanCodexShipName(rawName)

internal fun copyTelemetryTextToClipboard(
  context: Context,
  formatLabel: String,
  payload: String,
): String {
  return runCatching {
      val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      cm?.setPrimaryClip(ClipData.newPlainText("Rift Telemetry $formatLabel", payload))
      "COPIED $formatLabel TELEMETRY TO CLIPBOARD"
    }
    .getOrDefault("READY // $formatLabel TELEMETRY GENERATED")
}

internal fun saveOrOpenTelemetryHtmlFile(
  context: Context,
  callsign: String,
  htmlPayload: String,
): String {
  val cleanCallsign =
    callsign
      .trim()
      .uppercase(Locale.US)
      .replace(Regex("[^A-Z0-9_\\-]"), "")
      .ifEmpty { "PILOT" }
  val fileName = "rift_telemetry_${cleanCallsign}.html"

  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    val resolver = context.contentResolver
    val values =
      ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, "text/html")
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.MediaColumns.IS_PENDING, 1)
      }
    val insertedUri =
      runCatching { resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) }.getOrNull()
    if (insertedUri != null) {
      val wroteOk =
        runCatching {
            resolver.openOutputStream(insertedUri)?.use { out ->
              out.write(htmlPayload.toByteArray(Charsets.UTF_8))
              out.flush()
            }
            val publishValues = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
            resolver.update(insertedUri, publishValues, null, null)
            true
          }
          .getOrDefault(false)
      if (wroteOk) {
        val openedInViewer =
          runCatching {
              val viewIntent =
                Intent(Intent.ACTION_VIEW).apply {
                  setDataAndType(insertedUri, "text/html")
                  clipData = ClipData.newRawUri("Rift Telemetry HTML", insertedUri)
                  addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
              context.startActivity(viewIntent)
              true
            }
            .getOrDefault(false)
        if (!openedInViewer) {
          runCatching {
            val sendFileIntent =
              Intent(Intent.ACTION_SEND).apply {
                type = "text/html"
                putExtra(Intent.EXTRA_STREAM, insertedUri)
                clipData = ClipData.newRawUri("Rift Telemetry HTML", insertedUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
              }
            val chooser =
              Intent.createChooser(sendFileIntent, "Open or Share $fileName")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
          }
        }
        return "SAVED $fileName TO DOWNLOADS"
      }
    }
  }

  return runCatching {
      val localFile = File(context.cacheDir, fileName)
      localFile.writeText(htmlPayload, Charsets.UTF_8)
      "SAVED $fileName // VIEWING LIVE BELOW"
    }
    .getOrDefault("VIEWING LIVE .HTML SHEET BELOW")
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun RiftTelemetryWebSheetModal(
  callsign: String,
  liveResonance: Int,
  uidOrNull: String?,
  localPrefs: LocalPilotPrefs,
  onClose: () -> Unit,
) {
  BackHandler(onBack = onClose)
  val context = LocalContext.current
  val htmlPayload =
    remember(callsign, liveResonance, uidOrNull) {
      localPrefs.exportSurvivalTelemetryHtmlSpreadsheet(callsign, liveResonance, uidOrNull)
    }
  var statusBanner by remember { mutableStateOf<String?>(null) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xE802050B))
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .testTag("rift_telemetry_websheet_modal"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 1080.dp)
          .border(
            1.2.dp,
            Brush.linearGradient(listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFFFD700))),
            RoundedCornerShape(14.dp),
          ),
      color = Color(0xFA040914),
      shape = RoundedCornerShape(14.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
              text = "PILOT, SURVIVAL & HUB TAP TELEMETRY (.HTML SHEET)",
              color = Color(0xFF00F5D4),
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = statusBanner ?: "Filter hulls, actors, sessions, and Hub tap regions live below or save .HTML to Downloads.",
              color = if (statusBanner != null) Color(0xFFFFD700) else Color(0xFFCBD5E1),
              fontSize = 8.2.sp,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            HubTelemetryMiniExportBtn(
              label = "SAVE / OPEN .HTML",
              accent = Color(0xFF00F5D4),
              testTag = "telemetry_websheet_save_open_html",
              onClick = {
                statusBanner = saveOrOpenTelemetryHtmlFile(context, callsign, htmlPayload)
              },
            )
            HubTelemetryMiniExportBtn(
              label = "COPY CSV",
              accent = Color(0xFF38BDF8),
              testTag = "telemetry_websheet_copy_csv",
              onClick = {
                val csv = localPrefs.exportSurvivalTelemetryCsv(callsign, liveResonance, uidOrNull)
                statusBanner = copyTelemetryTextToClipboard(context, "CSV", csv)
              },
            )
            HubTelemetryMiniExportBtn(
              label = "COPY JSON",
              accent = Color(0xFFFFD700),
              testTag = "telemetry_websheet_copy_json",
              onClick = {
                val json = localPrefs.exportSurvivalTelemetryJson(callsign, liveResonance, uidOrNull)
                statusBanner = copyTelemetryTextToClipboard(context, "JSON", json)
              },
            )
            HubTelemetryMiniExportBtn(
              label = "CLOSE",
              accent = Color(0xFFFB7185),
              testTag = "telemetry_websheet_close",
              onClick = onClose,
            )
          }
        }

        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(Color(0xFF02050B))
              .border(1.dp, Color(0x5538BDF8), RoundedCornerShape(10.dp)),
        ) {
          AndroidView(
            modifier = Modifier.fillMaxSize().testTag("telemetry_websheet_webview"),
            factory = { ctx ->
              WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.parseColor("#02050B"))
                settings.javaScriptEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.domStorageEnabled = false
                loadDataWithBaseURL(
                  "https://rift.telemetry.local/",
                  htmlPayload,
                  "text/html",
                  "UTF-8",
                  null,
                )
              }
            },
            update = { webView ->
              if (webView.tag != htmlPayload.hashCode()) {
                webView.tag = htmlPayload.hashCode()
                webView.loadDataWithBaseURL(
                  "https://rift.telemetry.local/",
                  htmlPayload,
                  "text/html",
                  "UTF-8",
                  null,
                )
              }
            },
          )
        }
      }
    }
  }
}

private data class LiveControllerActionSlotInfo(
  val slotId: String,
  val title: String,
  val subtitle: String,
  val accentColor: Color,
)

private val LIVE_CONTROLLER_ACTION_SLOTS =
  listOf(
    LiveControllerActionSlotInfo(
      "PRIMARY_FIRE",
      "PRIMARY FIRE",
      "Fires primary weapon along aimed angle",
      Color(0xFFEF4444),
    ),
    LiveControllerActionSlotInfo(
      "SECONDARY_ABILITY",
      "SECONDARY ATTACK",
      "Phase Dash, Cloak, Stasis, or Warhead",
      Color(0xFFF59E0B),
    ),
    LiveControllerActionSlotInfo(
      "SPECIAL_BUFF",
      "BUFF ATTACK",
      "Fires equipped Supply Crate Buff",
      Color(0xFF34D399),
    ),
    LiveControllerActionSlotInfo(
      "FLIP_MANEUVER",
      "FLIP",
      "180-degree flip turn and velocity reversal",
      Color(0xFF00F5D4),
    ),
    LiveControllerActionSlotInfo(
      "OVERCHARGE",
      "OVERCHARGE",
      "15s Overcharge Surge (+15% hull stats)",
      Color(0xFFFACC15),
    ),
    LiveControllerActionSlotInfo(
      "REPEL",
      "REPEL",
      "360-degree tactical Repel shockwave",
      Color(0xFF60A5FA),
    ),
    LiveControllerActionSlotInfo(
      "BRAKE",
      "BRAKE",
      "Progressive retro-brake deceleration",
      Color(0xFF38BDF8),
    ),
    LiveControllerActionSlotInfo(
      "AFTERBURNER",
      "BURN / AFTERBURNER",
      "Triggered above 80% left-stick push or hold bound button",
      Color(0xFFA855F7),
    ),
  )

@Composable
internal fun DossierLeftIdentityBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  callsign: String,
  syndicateTag: String,
  liveResonance: Int,
  peakResonance: Int,
  localPrefs: LocalPilotPrefs,
  currentUserId: String,
  dossierRefreshNonce: Int = 0,
  onBackToHub: () -> Unit,
  onOpenRenamePrompt: () -> Unit,
  onOpenResetPrompt: () -> Unit,
  onOpenSwitchAccountPrompt: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onOpenSurvivalSpreadsheet: () -> Unit,
) {
  val uidOrNull = currentUserId.ifBlank { null }
  val effectivePeakResonance = max(liveResonance, peakResonance)
  val conduitTier =
    remember(liveResonance) {
      RiftProgressionCatalog.getConduitTierForResonance(liveResonance)
    }
  val conduitProgress =
    remember(liveResonance) {
      RiftProgressionCatalog.getConduitProgressFraction(liveResonance)
    }
  val nextTier =
    remember(liveResonance) {
      RiftProgressionCatalog.getNextConduitTierThreshold(liveResonance)
    }
  val startingResonance =
    remember(liveResonance) {
      RiftProgressionCatalog.computeStartingBountyForResonance(liveResonance)
    }
  val tierAccent = Color(conduitTier.accentColorHex)
  val callsignChangeCount =
    remember(currentUserId, liveResonance, dossierRefreshNonce, callsign) {
      localPrefs.getCallsignChangeCount(uidOrNull)
    }
  val isFirstRenameFree = callsignChangeCount == 0

  Column(
    modifier = Modifier.fillMaxSize().testTag("dossier_left_identity_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = "PILOT DOSSIER",
      accent = Color(0xFF00F5D4),
      onBackToHub = onBackToHub,
    )

    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .padding(end = 18.dp, bottom = 10.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      // Pilot Identity + Conduit Rank Tier & Live Resonance Header Pod
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .chamferedSciFiPodSurface(
              isRightSide = false,
              primaryBorder = Color(0xFF00F5D4),
              secondaryBorder = Color(0xFFFFD700),
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (syndicateTag.isNotBlank()) "[$syndicateTag] $callsign" else callsign,
            color = Color.White,
            fontSize = if (isTabletDeck) 13.5.sp else 12.5.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 6.dp),
          )
          Box(
            modifier =
              Modifier.cockpitReticleSurface(
                  accent = tierAccent,
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.30f,
                )
                .padding(horizontal = 7.dp, vertical = 3.dp)
                .testTag("dossier_conduit_tier_badge"),
          ) {
            Text(
              text = conduitTier.title,
              color = tierAccent,
              fontSize = 9.6.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }
        }

        // Conduit Rank Tier Laser Filament Progress Bar + Next-Tier Threshold Readout
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
            val cy = size.height * 0.5f
            val fillFrac = conduitProgress.coerceIn(0.05f, 1f)
            val fillX = (size.width * fillFrac).coerceIn(4f, size.width)
            drawLine(
              color = tierAccent.copy(alpha = 0.20f),
              start = Offset(0f, cy),
              end = Offset(size.width, cy),
              strokeWidth = 1.8.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              brush = Brush.horizontalGradient(listOf(tierAccent, Color(0xFFFFD700))),
              start = Offset(0f, cy),
              end = Offset(fillX, cy),
              strokeWidth = 3.2.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawCircle(
              color = Color.White,
              radius = 2.6.dp.toPx(),
              center = Offset(fillX, cy),
            )
          }
          Text(
            text =
              if (liveResonance >= 1500) {
                "APEX ARCHON • MAX TIER"
              } else {
                "${String.format(Locale.US, "%,d", liveResonance)} / ${String.format(Locale.US, "%,d", nextTier.first)} TO ${nextTier.second}"
              },
            color = Color(0xFFCBD5E1),
            fontSize = 9.0.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ResonanceCrestIcon(sizeDp = 14.dp)
          Text(
            text =
              "LIVE ${String.format(Locale.US, "%,d", liveResonance)} • PEAK ${String.format(Locale.US, "%,d", effectivePeakResonance)} • START $startingResonance",
            color = Color(0xFFFFD700),
            fontSize = 9.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Text(
        text = "ACCOUNT & IDENTITY",
        color = Color(0xFF38BDF8),
        fontSize = 9.4.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.padding(start = 2.dp, top = 4.dp),
      )

      // Rename Callsign (1ST FREE vs 50 Shards with Crystal Icon)
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .chamferedSciFiPodSurface(
              isRightSide = false,
              primaryBorder = Color(0xFF00F5D4),
              secondaryBorder = Color(0xFF091528),
            )
            .clickable { onOpenRenamePrompt() }
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("dossier_btn_rename_callsign"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "RENAME CALLSIGN",
          color = Color.White,
          fontSize = 10.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (isFirstRenameFree) {
          Text(
            text = "1ST FREE >",
            color = Color(0xFF00F5D4),
            fontSize = 9.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
          )
        } else {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            RiftShardGemIcon(sizeDp = 14.dp)
            Text(
              text = "50 >",
              color = Color(0xFFFACC15),
              fontSize = 9.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .chamferedSciFiPodSurface(
                isRightSide = false,
                primaryBorder = Color(0xFF38BDF8),
                secondaryBorder = Color(0xFF091528),
              )
              .clickable { onOpenSwitchAccountPrompt() }
              .padding(horizontal = 4.dp)
              .testTag("dossier_btn_switch_account"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "SWITCH ACCOUNT",
            color = Color(0xFF38BDF8),
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Box(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .chamferedSciFiPodSurface(
                isRightSide = false,
                primaryBorder = Color(0xFFFB7185),
                secondaryBorder = Color(0xFF091528),
              )
              .clickable { onOpenResetPrompt() }
              .padding(horizontal = 4.dp)
              .testTag("dossier_btn_reset_record"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "RESET RECORD",
            color = Color(0xFFFB7185),
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
internal fun DossierRightCareerBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  bestShipId: Int,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  shipResonanceFor: (Int) -> Int,
  localPrefs: LocalPilotPrefs,
  currentUserId: String,
  liveResonance: Int,
  dossierRefreshNonce: Int = 0,
  cloudLeaderboardEntries: List<LeaderboardEntry>,
  onInspectShip: (Int) -> Unit,
  onOpenSurvivalSpreadsheet: () -> Unit = {},
) {
  val context = LocalContext.current
  val uidOrNull = currentUserId.ifBlank { null }
  val pilotCallsign =
    remember(currentUserId, liveResonance, dossierRefreshNonce) {
      localPrefs.getCallsign(uidOrNull)
    }
  val isArchitectPilot =
    remember(currentUserId, pilotCallsign) {
      com.example.data.RiftCommunityRoles.isDeveloperArchitect(currentUserId, pilotCallsign)
    }
  val career =
    remember(currentUserId, liveResonance, dossierRefreshNonce) {
      localPrefs.getPilotCareerStatsSummary(uidOrNull)
    }
  val survival =
    remember(currentUserId, liveResonance, dossierRefreshNonce) {
      localPrefs.getPilotSurvivalTelemetrySummary(uidOrNull)
    }
  val hubTapCount =
    remember(currentUserId, liveResonance, dossierRefreshNonce) {
      localPrefs.getHubTapTelemetryHistory().size
    }
  val allTimePeak =
    remember(currentUserId, liveResonance, dossierRefreshNonce) {
      localPrefs.getAllTimePeakBountySnapshot(uidOrNull)
    }
  val pvpPeak =
    remember(currentUserId, liveResonance, dossierRefreshNonce) {
      localPrefs.getPvpPeakBountySnapshot(uidOrNull)
    }
  val syndicateHistory =
    remember(currentUserId, liveResonance, dossierRefreshNonce) {
      localPrefs.getSyndicateServiceHistory(uidOrNull)
    }
  var activeDossierTab by remember { mutableIntStateOf(0) } // 0 = CAREER, 1 = HULLS, 2 = TELEMETRY
  var peakTabIdx by remember { mutableIntStateOf(0) }
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val customShipRev = RiftSpriteBaker.customShip9Version
  val allShips = remember(spriteRev, customShipRev) { RiftCodex.getAllTenShips() }
  val maxShipResonance =
    remember(allShips, currentUserId, liveResonance, dossierRefreshNonce) {
      (allShips.maxOfOrNull { shipResonanceFor(it.id) } ?: 0).coerceAtLeast(100)
    }
  val hallOfFame = remember(cloudLeaderboardEntries) { cloudLeaderboardEntries.take(5) }
  var exportBanner by remember { mutableStateOf<String?>(null) }

  val rsiScope = rememberCoroutineScope()
  var rsiStatusNonce by remember { mutableIntStateOf(0) }
  var rsiUploadBusy by remember { mutableStateOf(false) }
  var rsiActionBanner by remember { mutableStateOf("") }

  val rightScrollState = rememberScrollState()
  LaunchedEffect(activeDossierTab) { rightScrollState.scrollTo(0) }

  Column(
    modifier = Modifier.fillMaxSize().testTag("dossier_right_career_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = "CAREER & TELEMETRY",
      accent = Color(0xFFFFD700),
    )

    // 3-Tab Right Dossier Bar: CAREER | HULLS | TELEMETRY
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 18.dp, end = 6.dp)
          .height(48.dp)
          .chamferedSciFiPodSurface(
            isRightSide = true,
            primaryBorder = Color(0xFF38BDF8),
            secondaryBorder = Color(0xFF091528),
          )
          .padding(horizontal = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val dossierTabs =
        listOf(
          Triple(0, "CAREER", Color(0xFF38BDF8)),
          Triple(1, "HULLS", Color(0xFFFFD700)),
          Triple(2, "TELEMETRY", Color(0xFF00F5D4)),
        )
      dossierTabs.forEach { (idx, label, tabAccent) ->
        val sel = activeDossierTab == idx
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .clickable { activeDossierTab = idx }
              .padding(vertical = 5.dp)
              .testTag("dossier_right_tab_$idx"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.fillMaxSize()
                .cockpitReticleSurface(
                  accent = tabAccent,
                  isSelected = sel,
                  drawCornerTicks = false,
                  featherAlpha = if (sel) 0.44f else 0.14f,
                ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              color = if (sel) Color.White else Color(0xFF94A3B8),
              fontSize = if (isTabletDeck) 10.2.sp else 9.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }
        }
      }
    }

    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .padding(start = 18.dp, end = 6.dp, bottom = 10.dp)
          .verticalScroll(rightScrollState),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      when (activeDossierTab) {
        0 -> {
          // TAB 0: CAREER — Match Record, Ship Survival Duration, Peak Sortie & Executioner, Syndicate Service Record
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = Color(0xFF38BDF8),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("dossier_career_stats_grid"),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Text(
              text = "MATCH RECORD",
              color = Color(0xFF38BDF8),
              fontSize = 9.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
            val statRows =
              listOf(
                "MATCHES" to "${career.matchesPlayed}",
                "WINS / LOSSES" to "${career.wins} / ${career.losses}",
                "WIN RATE" to "${career.winPercent}%",
                "ELIMINATIONS" to "${career.eliminations}",
                "DEATHS / ASSISTS" to "${career.deaths} / ${career.assists}",
                "ACCURACY" to "${career.accuracyPercent}%",
                "CRATES / RIFTS" to "${career.cratePickups} / ${career.riftCaptures}",
              )
            statRows.forEach { (k, v) ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = k,
                  color = Color(0xFF94A3B8),
                  fontSize = 9.0.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                )
                Text(
                  text = v,
                  color = Color.White,
                  fontSize = 9.8.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
          }

          // Ship Survival Duration Readout
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = Color(0xFF00F5D4),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("dossier_survival_summary_card"),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Text(
              text = "SHIP SURVIVAL DURATION (${survival.pilotCompletedLives} LIVES)",
              color = Color(0xFF00F5D4),
              fontSize = 9.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "AVG ${formatSurvivalDurationSec(survival.pilotAvgSurvivalSec)}",
                color = Color.White,
                fontSize = 9.6.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              Text(
                text = "LAST ${formatSurvivalDurationSec(survival.pilotLastSurvivalSec)}",
                color = Color(0xFF38BDF8),
                fontSize = 9.6.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              Text(
                text = "MAX ${formatSurvivalDurationSec(survival.pilotMaxSurvivalSec)}",
                color = Color(0xFFFFD700),
                fontSize = 9.6.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }

          // Peak Resonance Sortie & Executioner Telemetry (ALL-TIME / PVP)
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = Color(0xFFFFD700),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("dossier_peak_run_card"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "PEAK RESONANCE SORTIE & EXECUTIONER",
              color = Color(0xFFFFD700),
              fontSize = 9.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              listOf(0 to ("ALL-TIME" to "dossier_peak_tab_all"), 1 to ("PVP" to "dossier_peak_tab_pvp")).forEach { (idx, meta) ->
                val sel = peakTabIdx == idx
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .clickable { peakTabIdx = idx }
                      .padding(vertical = 5.dp)
                      .testTag(meta.second),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.fillMaxSize()
                        .cockpitReticleSurface(
                          accent = if (idx == 0) Color(0xFFFFD700) else Color(0xFF00F5D4),
                          isSelected = sel,
                          drawCornerTicks = sel,
                          featherAlpha = if (sel) 0.42f else 0.14f,
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = meta.first,
                      color = if (sel) Color.White else Color(0xFF94A3B8),
                      fontSize = 9.6.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }
            val activePeak = if (peakTabIdx == 0) allTimePeak else pvpPeak
            if (activePeak == null) {
              Text(
                text =
                  if (peakTabIdx == 0) "No recorded Peak Resonance sorties yet — launch into a Rift to log your top run."
                  else "No recorded PvP Peak Resonance sorties yet — defeat rival pilots in ranked Rifts to log this record.",
                color = Color(0xFFCBD5E1),
                fontSize = 9.0.sp,
                lineHeight = 12.2.sp,
                fontFamily = FontFamily.SansSerif,
              )
            } else {
              val peakHullTitle =
                cleanDisplayShipTitle(
                  activePeak.shipId.coerceIn(1, 10),
                  activePeak.shipFlown.ifBlank { RiftCodex.getShipById(activePeak.shipId.coerceIn(1, 10)).name },
                )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "PEAK RESONANCE",
                  color = Color(0xFF94A3B8),
                  fontSize = 9.0.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  ResonanceCrestIcon(sizeDp = 13.dp)
                  Text(
                    text = String.format(Locale.US, "%,d", activePeak.bountyReached.coerceAtLeast(0)),
                    color = Color(0xFFFFD700),
                    fontSize = 10.2.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                }
              }
              val peakRows =
                listOf(
                  "HULL FLOWN" to peakHullTitle,
                  "TIME SURVIVED" to activePeak.formattedDuration(),
                  "PVP / BOT ELIMS" to "${activePeak.pvpKills} / ${activePeak.botKills}",
                  "ACCURACY" to "${activePeak.accuracyPercent()}%",
                )
              peakRows.forEach { (k, v) ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = k,
                    color = Color(0xFF94A3B8),
                    fontSize = 9.0.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                  )
                  Text(
                    text = v,
                    color = Color.White,
                    fontSize = 9.6.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                }
              }
              val exec = activePeak.executioner
              val cleanKillerTag =
                exec.killerSyndicateTag
                  .trim()
                  .uppercase(Locale.US)
                  .takeIf { it.isNotEmpty() && it !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS }
                  .orEmpty()
              val execPrefix = if (cleanKillerTag.isNotEmpty()) "[$cleanKillerTag] " else ""
              val (outcomeText, outcomeColor) =
                when {
                  exec.survivedToConvergence -> "SURVIVED TO CONVERGENCE" to Color(0xFF00F5D4)
                  exec.killerCallsign.isBlank() -> "ACTIVE UNDEFEATED STREAK" to Color(0xFFFFD700)
                  else -> {
                    val killerHull = exec.killerShip.ifBlank { "UNKNOWN HULL" }.uppercase(Locale.US)
                    val killerWeapon = exec.killingWeapon.ifBlank { "WEAPON FIRE" }.uppercase(Locale.US)
                    "ELIMINATED BY $execPrefix${exec.killerCallsign.uppercase(Locale.US)} • $killerHull • $killerWeapon" to
                      Color(0xFFFB7185)
                  }
                }
              Text(
                text = outcomeText,
                color = outcomeColor,
                fontSize = 9.0.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          if (syndicateHistory.isNotEmpty()) {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .chamferedSciFiPodSurface(
                    isRightSide = true,
                    primaryBorder = Color(0xFFC084FC),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .padding(horizontal = 10.dp, vertical = 8.dp)
                  .testTag("dossier_syndicate_history_card"),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Text(
                text = "SYNDICATE SERVICE RECORD",
                color = Color(0xFFC084FC),
                fontSize = 9.8.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              syndicateHistory.take(5).forEach { entry ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Text(
                      text = "[${entry.syndicateTag.uppercase(Locale.US)}] ${entry.syndicateName}",
                      color = Color.White,
                      fontSize = 9.6.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${entry.role.uppercase(Locale.US)} • ${entry.formatTenure()}",
                      color = Color(0xFF94A3B8),
                      fontSize = 9.0.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = "${entry.totalKills} ELIMS • ${entry.publicGameWins}W",
                    color = Color(0xFF00F5D4),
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
        1 -> {
          // TAB 1: HULLS — Unified Per-Ship Resonance (8 Hulls with spinning ship + progress bar + value) & Hall of Fame
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = Color(0xFFFFD700),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(horizontal = 9.dp, vertical = 8.dp)
                .testTag("dossier_per_ship_mastery"),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Text(
              text = "PER-SHIP RESONANCE (8 HULLS)",
              color = Color(0xFFFFD700),
              fontSize = 9.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
            allShips.forEach { ship ->
              val cleanShip = cleanDisplayShipTitle(ship.id, ship.name)
              val shipRes = shipResonanceFor(ship.id)
              val isBest = ship.id == bestShipId
              val barCol =
                when {
                  isBest || ship.id == 10 -> Color(0xFFFFD700)
                  shipRes > 0 -> Color(0xFF00F5D4)
                  else -> Color(0xFF475569)
                }
              val frac =
                if (shipRes <= 0) 0.04f
                else (shipRes.toFloat() / maxShipResonance.toFloat()).coerceIn(0.06f, 1f)
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .cockpitReticleSurface(
                      accent = if (isBest) Color(0xFFFFD700) else Color(0xFF38BDF8),
                      isSelected = isBest,
                      drawCornerTicks = isBest,
                      featherAlpha = if (isBest) 0.44f else 0.22f,
                    )
                    .clickable { onInspectShip(ship.id) }
                    .padding(horizontal = 7.dp, vertical = 5.dp)
                    .testTag("dossier_ship_mastery_${ship.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                key(ship.id, spriteRev, customShipRev) {
                  Spinning25dShipWithOrbitingFlux(
                    shipId = ship.id,
                    shipSpinDeg = shipSpinDeg,
                    fluxOrbitRad = fluxOrbitRad,
                    isCharged = false,
                    isBestShip = isBest,
                    sizeDp = 32.dp,
                  )
                }
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = cleanShip,
                    color = if (isBest) Color(0xFFFFD700) else Color.White,
                    fontSize = 10.0.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Canvas(modifier = Modifier.fillMaxWidth().height(4.dp)) {
                    val cy = size.height * 0.5f
                    val fillX = (size.width * frac).coerceIn(3f, size.width)
                    drawLine(
                      color = barCol.copy(alpha = 0.20f),
                      start = Offset(0f, cy),
                      end = Offset(size.width, cy),
                      strokeWidth = 1.4.dp.toPx(),
                      cap = StrokeCap.Round,
                    )
                    drawLine(
                      color = barCol,
                      start = Offset(0f, cy),
                      end = Offset(fillX, cy),
                      strokeWidth = 2.4.dp.toPx(),
                      cap = StrokeCap.Round,
                    )
                  }
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  ResonanceCrestIcon(sizeDp = 13.dp)
                  Text(
                    text = String.format(Locale.US, "%,d", shipRes),
                    color = Color(0xFFFFD700),
                    fontSize = 10.2.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                }
              }
            }
          }

          if (hallOfFame.isNotEmpty()) {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .chamferedSciFiPodSurface(
                    isRightSide = true,
                    primaryBorder = Color(0xFF38BDF8),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .padding(horizontal = 10.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Text(
                text = "SECTOR HALL OF FAME",
                color = Color(0xFF38BDF8),
                fontSize = 9.8.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              hallOfFame.forEachIndexed { idx, entry ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${idx + 1}. ${entry.callsign}",
                    color = if (idx == 0) Color(0xFFFFD700) else Color.White,
                    fontSize = 9.6.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    ResonanceCrestIcon(sizeDp = 12.dp)
                    Text(
                      text = String.format(Locale.US, "%,d", entry.allTimeBounty.coerceAtLeast(0L)),
                      color = Color(0xFF00F5D4),
                      fontSize = 9.8.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }
          }
        }
        else -> {
          // TAB 2: TELEMETRY — Survival Sheet button, Export (HTML/CSV/JSON), and Architect RSI Telemetry (Drive)
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = Color(0xFFFFD700),
                  secondaryBorder = Color(0xFF091528),
                )
                .clickable { onOpenSurvivalSpreadsheet() }
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("dossier_btn_survival_sheet"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "SURVIVAL SHEET",
              color = Color(0xFFFFD700),
              fontSize = 10.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
            Text(
              text = "OPEN TABLE >",
              color = Color(0xFF00F5D4),
              fontSize = 9.6.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
          }

          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = Color(0xFF00F5D4),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "TELEMETRY EXPORT ($hubTapCount HUB TAPS LOGGED)",
              color = Color(0xFF00F5D4),
              fontSize = 9.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              HubTelemetryMiniExportBtn(
                modifier = Modifier.weight(1f),
                label = "HTML TABLE",
                accent = Color(0xFF00F5D4),
                testTag = "dossier_export_html",
                onClick = onOpenSurvivalSpreadsheet,
              )
              HubTelemetryMiniExportBtn(
                modifier = Modifier.weight(1f),
                label = "CSV",
                accent = Color(0xFF38BDF8),
                testTag = "dossier_export_csv",
                onClick = {
                  val payload =
                    localPrefs.exportSurvivalTelemetryCsv(
                      pilotCallsign,
                      localPrefs.getLiveResonance(uidOrNull),
                      uidOrNull,
                    )
                  exportBanner = copyTelemetryTextToClipboard(context, "CSV", payload)
                },
              )
              HubTelemetryMiniExportBtn(
                modifier = Modifier.weight(1f),
                label = "JSON",
                accent = Color(0xFFFFD700),
                testTag = "dossier_export_json",
                onClick = {
                  val payload =
                    localPrefs.exportSurvivalTelemetryJson(
                      pilotCallsign,
                      localPrefs.getLiveResonance(uidOrNull),
                      uidOrNull,
                    )
                  exportBanner = copyTelemetryTextToClipboard(context, "JSON", payload)
                },
              )
            }
            if (!exportBanner.isNullOrBlank()) {
              Text(
                text = exportBanner!!,
                color = Color(0xFF00F5D4),
                fontSize = 9.0.sp,
                fontFamily = FontFamily.Monospace,
              )
            }
          }

          if (isArchitectPilot) {
            val rsiGate =
              remember(rsiStatusNonce, dossierRefreshNonce) {
                localPrefs.evaluateRsiGateStatus(activeOnlinePilots = 1)
              }
            val dailyUploads =
              remember(rsiStatusNonce, dossierRefreshNonce) {
                localPrefs.getRsiDailyUploadCount()
              }
            val gateBadgeLabel =
              when {
                rsiGate.mode == com.example.data.RsiTelemetryMode.OFF -> "OFF"
                !rsiGate.isUploadAllowed -> "PAUSED"
                rsiGate.mode == com.example.data.RsiTelemetryMode.FORCE_ON -> "FORCE ON"
                else -> "AUTO"
              }
            val gateBadgeColor =
              when (gateBadgeLabel) {
                "OFF" -> Color(0xFFFB7185)
                "PAUSED" -> Color(0xFFFACC15)
                "FORCE ON" -> Color(0xFF00F5D4)
                else -> Color(0xFF38BDF8)
              }
            val lastOkText =
              if (rsiGate.lastUploadOkMs > 0L) {
                val mins = ((System.currentTimeMillis() - rsiGate.lastUploadOkMs).coerceAtLeast(0L) / 60_000L)
                "${mins}M AGO"
              } else {
                "NONE"
              }
            val subtitleText =
              buildString {
                append("OUTBOX: ${if (rsiGate.hasPendingSession) "PENDING" else "EMPTY"}")
                append(" • TODAY: $dailyUploads • LAST OK: $lastOkText")
                if (rsiGate.pausedReason.isNotBlank()) {
                  append(" • ${rsiGate.pausedReason}")
                } else if (rsiGate.lastUploadError.isNotBlank()) {
                  append(" • ${rsiGate.lastUploadError}")
                }
              }

            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .chamferedSciFiPodSurface(
                    isRightSide = true,
                    primaryBorder = gateBadgeColor,
                    secondaryBorder = Color(0xFF091528),
                  )
                  .padding(horizontal = 10.dp, vertical = 8.dp)
                  .testTag("dossier_rsi_control_card"),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "RSI TELEMETRY (DRIVE)",
                  color = Color.White,
                  fontSize = 9.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f).padding(end = 6.dp),
                )
                Box(
                  modifier =
                    Modifier.cockpitReticleSurface(
                        accent = gateBadgeColor,
                        isSelected = true,
                        drawCornerTicks = false,
                        featherAlpha = 0.28f,
                      )
                      .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                  Text(
                    text = gateBadgeLabel,
                    color = gateBadgeColor,
                    fontSize = 9.0.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
              }

              Text(
                text = subtitleText,
                color = Color(0xFFCBD5E1),
                fontSize = 9.0.sp,
                lineHeight = 12.0.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                val modeOptions =
                  listOf(
                    Triple(com.example.data.RsiTelemetryMode.AUTO, "AUTO", "dossier_rsi_mode_auto"),
                    Triple(com.example.data.RsiTelemetryMode.FORCE_ON, "ON", "dossier_rsi_mode_on"),
                    Triple(com.example.data.RsiTelemetryMode.OFF, "OFF", "dossier_rsi_mode_off"),
                  )
                modeOptions.forEach { (mode, label, tag) ->
                  val selected = rsiGate.mode == mode
                  val accent =
                    when (mode) {
                      com.example.data.RsiTelemetryMode.AUTO -> Color(0xFF38BDF8)
                      com.example.data.RsiTelemetryMode.FORCE_ON -> Color(0xFF00F5D4)
                      com.example.data.RsiTelemetryMode.OFF -> Color(0xFFFB7185)
                    }
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .cockpitReticleSurface(
                          accent = accent,
                          isSelected = selected,
                          drawCornerTicks = selected,
                          featherAlpha = if (selected) 0.30f else 0.12f,
                        )
                        .clickable {
                          localPrefs.setRsiTelemetryMode(mode)
                          rsiActionBanner = "MODE SET: $label"
                          rsiStatusNonce++
                          rsiScope.launch {
                            com.example.data.RiftRepository(context).saveCloudRsiGateMode(mode)
                          }
                        }
                        .testTag(tag),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = label,
                      color = if (selected) accent else Color(0xFF94A3B8),
                      fontSize = 9.4.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                    )
                  }
                }
              }

              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .chamferedSciFiPodSurface(
                      isRightSide = true,
                      primaryBorder = if (rsiUploadBusy) Color(0xFFFACC15) else Color(0xFF00F5D4),
                      secondaryBorder = Color(0xFF091528),
                    )
                    .clickable(enabled = !rsiUploadBusy) {
                      val webhookUrl = com.example.BuildConfig.RIFT_TELEMETRY_WEBHOOK_URL.trim()
                      val token = com.example.BuildConfig.RIFT_TELEMETRY_TOKEN.trim()
                      if (webhookUrl.isEmpty()) {
                        localPrefs.recordRsiUploadFailure("NO WEBHOOK URL")
                        rsiActionBanner = "FAILED: NO WEBHOOK URL"
                        rsiStatusNonce++
                        return@clickable
                      }
                      if (token.isEmpty()) {
                        localPrefs.recordRsiUploadFailure("NO SECRET TOKEN")
                        rsiActionBanner = "FAILED: NO SECRET TOKEN"
                        rsiStatusNonce++
                        return@clickable
                      }
                      rsiUploadBusy = true
                      rsiActionBanner = "UPLOADING TO DRIVE..."
                      rsiScope.launch {
                        try {
                          localPrefs.sealCurrentSessionForManualFlush(
                            callsign = pilotCallsign,
                            uid = uidOrNull ?: "",
                            buildVersion = CURRENT_RIFT_BUILD_VERSION,
                          )
                          val payload = localPrefs.peekPendingRsiOutboxJson()
                          if (payload.isNullOrBlank()) {
                            rsiActionBanner = "NO SESSION DATA YET"
                          } else {
                            val res =
                              com.example.data.RiftTelemetryUploader.uploadSessionToGoogleDriveDetailed(
                                uid = uidOrNull ?: "architect",
                                payloadJson = payload,
                                webhookUrl = webhookUrl,
                                token = token,
                              )
                            when {
                              res.ok -> {
                                localPrefs.clearPendingRsiOutboxOnAck()
                                rsiActionBanner = "UPLOADED: ${res.detail}"
                              }
                              res.quotaPause -> {
                                localPrefs.tripRsiQuotaPauseUntilMidnightPt(res.detail)
                                rsiActionBanner = "PAUSED: ${res.detail}"
                              }
                              else -> {
                                localPrefs.recordRsiUploadFailure(res.detail)
                                rsiActionBanner = "FAILED: ${res.detail}"
                              }
                            }
                          }
                        } finally {
                          rsiUploadBusy = false
                          rsiStatusNonce++
                        }
                      }
                    }
                    .padding(horizontal = 8.dp)
                    .testTag("dossier_rsi_flush_now"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (rsiUploadBusy) "UPLOADING..." else "TEST UPLOAD TO DRIVE",
                  color = if (rsiUploadBusy) Color(0xFFFACC15) else Color(0xFF00F5D4),
                  fontSize = 9.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                )
              }

              if (rsiActionBanner.isNotBlank()) {
                Text(
                  text = rsiActionBanner,
                  color =
                    when {
                      rsiActionBanner.startsWith("UPLOADED:") -> Color(0xFF00F5D4)
                      rsiActionBanner.startsWith("PAUSED:") -> Color(0xFFFACC15)
                      rsiActionBanner.startsWith("FAILED:") -> Color(0xFFFB7185)
                      else -> Color(0xFFCBD5E1)
                    },
                  fontSize = 8.8.sp,
                  lineHeight = 11.8.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun HubTelemetryMiniExportBtn(
  modifier: Modifier = Modifier,
  label: String,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(48.dp)
        .clickable { onClick() }
        .padding(vertical = 4.dp)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.height(38.dp)
          .cockpitReticleSurface(
            accent = accent,
            isSelected = true,
            drawCornerTicks = true,
            featherAlpha = 0.36f,
          )
          .padding(horizontal = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        color = Color.White,
        fontSize = 9.4.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun SyndicateLeftDirectoryBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  currentTag: String,
  syndicateDirectory: List<SyndicateInfo>,
  syndicateWarRecord: SyndicateWarRecord,
  statusMessage: String?,
  callsign: String = "",
  lobbyMessages: List<SyndicateChatMessage> = emptyList(),
  onAcceptSyndicateInvite: (tag: String, name: String) -> Unit = { _, _ -> },
  onBackToHub: () -> Unit,
  onInspectSyndicate: (SyndicateInfo) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var dismissedInviteIds by remember { mutableStateOf(emptySet<String>()) }
  val cleanCurrentTagNorm = currentTag.trim().uppercase(Locale.US)
  val pendingSyndicateInvites =
    remember(lobbyMessages, callsign, cleanCurrentTagNorm, dismissedInviteIds) {
      val cleanCall = callsign.trim()
      if (cleanCall.isBlank()) {
        emptyList()
      } else {
        val seenTags = HashSet<String>()
        lobbyMessages
          .sortedByDescending { it.createdAtMs }
          .mapNotNull { msg ->
            if (msg.id in dismissedInviteIds) return@mapNotNull null
            val obj = msg.armadaObjective.trim()
            if (!obj.startsWith("SYNINVITE|", ignoreCase = true)) return@mapNotNull null
            val parts = obj.split("|")
            if (parts.size < 3) return@mapNotNull null
            val invTag = parts[1].trim().uppercase(Locale.US)
            val targetCall = parts[2].trim()
            val invName = parts.getOrNull(3)?.trim().orEmpty().ifBlank { "[$invTag] Syndicate" }
            if (invTag.isBlank() || invTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) return@mapNotNull null
            if (!targetCall.equals(cleanCall, ignoreCase = true)) return@mapNotNull null
            if (invTag.equals(cleanCurrentTagNorm, ignoreCase = true)) return@mapNotNull null
            if (!seenTags.add(invTag)) return@mapNotNull null
            Triple(msg, invTag, invName)
          }
      }
    }
  val realSyndicates =
    remember(syndicateDirectory, searchQuery) {
      val q = searchQuery.trim().uppercase(Locale.US)
      syndicateDirectory
        .filter { it.isRealPlayerFoundedSyndicate() }
        .filter { syn ->
          q.isEmpty() ||
            syn.tag.uppercase(Locale.US).contains(q) ||
            syn.name.uppercase(Locale.US).contains(q) ||
            syn.motto.uppercase(Locale.US).contains(q)
        }
    }

  Column(
    modifier = Modifier.fillMaxSize().testTag("syndicate_left_directory_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = "SYNDICATES",
      accent = Color(0xFFFFD700),
      onBackToHub = onBackToHub,
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      // War Standings Readout Pod
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .chamferedSciFiPodSurface(
              isRightSide = false,
              primaryBorder = Color(0xFFFFD700),
              secondaryBorder = Color(0xFF091528),
            )
            .padding(horizontal = 9.dp, vertical = 6.dp)
            .testTag("syndicate_war_standings_pod"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "WAR STANDINGS",
          color = Color(0xFFFFD700),
          fontSize = 7.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
        )
        Text(
          text = "${syndicateWarRecord.warTrophies} TROPHIES • ${syndicateWarRecord.warWins}-${syndicateWarRecord.warLosses}",
          color = Color(0xFF00F5D4),
          fontSize = 7.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
        )
      }

      // Pending Syndicate Invites addressed to this pilot
      pendingSyndicateInvites.forEach { (inviteMsg, invTag, invName) ->
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .chamferedSciFiPodSurface(
                isRightSide = false,
                primaryBorder = Color(0xFF00F5D4),
                secondaryBorder = Color(0xFFFFD700),
              )
              .padding(horizontal = 9.dp, vertical = 7.dp)
              .testTag("syndicate_pending_invite_$invTag"),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "SYNDICATE INVITATION // [$invTag]",
            color = Color(0xFF00F5D4),
            fontSize = 7.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "$invName • Invited by ${inviteMsg.senderCallsign.uppercase(Locale.US)}",
            color = Color.White,
            fontSize = 7.4.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .clickable {
                    dismissedInviteIds = dismissedInviteIds + inviteMsg.id
                    onAcceptSyndicateInvite(invTag, invName)
                  }
                  .padding(vertical = 5.dp)
                  .testTag("syndicate_invite_accept_$invTag"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .cockpitReticleSurface(
                      accent = Color(0xFF00F5D4),
                      isSelected = true,
                      drawCornerTicks = true,
                      featherAlpha = 0.44f,
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "ACCEPT",
                  color = Color.White,
                  fontSize = 7.8.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .clickable {
                    dismissedInviteIds = dismissedInviteIds + inviteMsg.id
                  }
                  .padding(vertical = 5.dp)
                  .testTag("syndicate_invite_decline_$invTag"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .cockpitReticleSurface(
                      accent = Color(0xFFFB7185),
                      isSelected = false,
                      drawCornerTicks = false,
                      featherAlpha = 0.28f,
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "DECLINE",
                  color = Color(0xFFFB7185),
                  fontSize = 7.8.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
          }
        }
      }

      // Live Search Bar
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .cockpitLaserInputSurface(Color(0xFF38BDF8))
            .padding(horizontal = 9.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (searchQuery.isEmpty()) {
          Text(
            text = "Search chartered Syndicates by tag or name...",
            color = Color(0xFFCBD5E1),
            fontSize = 8.0.sp,
            fontFamily = FontFamily.Monospace,
          )
        }
        BasicTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it.take(24) },
          singleLine = true,
          cursorBrush = SolidColor(Color(0xFF00F5D4)),
          textStyle =
            TextStyle(
              color = Color.White,
              fontSize = 8.4.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
            ),
          modifier = Modifier.fillMaxWidth().testTag("syndicate_search_input"),
        )
      }

      if (!statusMessage.isNullOrBlank()) {
        Text(
          text = statusMessage,
          color = Color(0xFF00F5D4),
          fontSize = 7.6.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
      }

      val cleanCurrentTag = currentTag.trim().uppercase(Locale.US)
      val isCurrentTagAffiliated =
        cleanCurrentTag.isNotEmpty() && cleanCurrentTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS

      if (realSyndicates.isEmpty()) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .chamferedSciFiPodSurface(
                isRightSide = false,
                primaryBorder = Color(0xFF38BDF8),
                secondaryBorder = Color(0xFF091528),
              )
              .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text =
              if (searchQuery.isBlank()) "NO CHARTERED SYNDICATES YET"
              else "NO SYNDICATES MATCH \"$searchQuery\"",
            color = Color(0xFFFFD700),
            fontSize = 8.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
          Text(
            text = "Use the Charter Syndicate bay on the right to found a real-player Syndicate.",
            color = Color(0xFFCBD5E1),
            fontSize = 7.6.sp,
            fontFamily = FontFamily.SansSerif,
          )
        }
      } else {
        realSyndicates.forEach { syn ->
          val isCurrent = isCurrentTagAffiliated && syn.tag.equals(cleanCurrentTag, ignoreCase = true)
          RiftVerticalCard(
            modifier = Modifier.fillMaxWidth(),
            title = "[${syn.tag.uppercase(Locale.US)}] ${syn.name.uppercase(Locale.US)}",
            subtitle = "${syn.memberCount.coerceAtLeast(1)} pilots • ${String.format(Locale.US, "%,d", syn.combinedBounty.coerceAtLeast(0L))}",
            accent = if (isCurrent) Color(0xFF00F5D4) else Color(0xFFFFD700),
            secondaryAccent = Color(0xFF38BDF8),
            isRightColumn = false,
            isHighlighted = isCurrent,
            badgeText = if (isCurrent) "MEMBER" else "CHARTERED",
            badgeColor = if (isCurrent) Color(0xFF00F5D4) else Color(0xFFFFD700),
            isTabletDeck = isTabletDeck,
            minHeightDp = if (isTabletDeck) 92.dp else 80.dp,
            testTag = "syndicate_dir_${syn.tag}",
            visualContent = { sizeDp ->
              ResonanceCrestIcon(sizeDp = (sizeDp * 0.65f).coerceAtLeast(22.dp))
            },
            onClick = { onInspectSyndicate(syn) },
          )
        }
      }
    }
  }
}

@Composable
internal fun SyndicateRightCitadelBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  syndicateTag: String,
  syndicateName: String,
  syndicateOnlineCount: Int,
  syndicateWarRecord: SyndicateWarRecord,
  currentUserId: String,
  callsign: String,
  localShipId: Int,
  liveResonance: Long,
  kills: Long,
  localPrefs: LocalPilotPrefs,
  onLeaveCurrentSyndicate: () -> Unit,
  onCharterCustomSyndicate: (tag: String, name: String, motto: String) -> Unit,
  onOpenCrestBuilder: (String) -> Unit,
  onToggleInviteOnlySynced: () -> Unit = {},
  onInviteSyndicateGuest: (String) -> Unit = {},
) {
  var tagDraft by remember { mutableStateOf("") }
  var nameDraft by remember { mutableStateOf("") }
  var mottoDraft by remember { mutableStateOf("") }
  var inviteCallsignDraft by remember { mutableStateOf("") }
  var inviteSentNotice by remember { mutableStateOf<String?>(null) }
  var rosterRefreshTick by remember { mutableIntStateOf(0) }
  val cleanSynTag = syndicateTag.trim().uppercase(Locale.US)
  val isAffiliatedSyndicate =
    cleanSynTag.isNotEmpty() && cleanSynTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS

  var inviteOnly by remember(cleanSynTag, isAffiliatedSyndicate, rosterRefreshTick) {
    mutableStateOf(
      if (isAffiliatedSyndicate) localPrefs.isSyndicateInviteOnly(cleanSynTag) else false
    )
  }

  val activeCrestRecipe =
    remember(cleanSynTag, isAffiliatedSyndicate, RiftVisualForgeState.visualRevision) {
      val savedJson = if (isAffiliatedSyndicate) localPrefs.getSyndicateCrestJson(cleanSynTag) else null
      if (!savedJson.isNullOrBlank()) {
        runCatching { SyndicateCrestRecipe.fromJson(JSONObject(savedJson)) }
          .getOrDefault(RiftVisualForgeState.activeSyndicateCrestRecipe)
      } else {
        RiftVisualForgeState.activeSyndicateCrestRecipe
      }
    }

  val rosterMembers =
    remember(cleanSynTag, isAffiliatedSyndicate, callsign, localShipId, liveResonance, rosterRefreshTick) {
      if (!isAffiliatedSyndicate) {
        emptyList()
      } else {
        val loaded =
          localPrefs.getMySyndicateRoster(currentUserId, callsign, localShipId, liveResonance, kills)
        if (loaded.any { it.isLocalPlayer }) {
          loaded
        } else {
          val fallbackSelf =
            SyndicateMemberEntry(
              uid = currentUserId,
              callsign = callsign,
              tag = cleanSynTag,
              shipId = localShipId.coerceIn(1, 10),
              shipName = cleanDisplayShipTitle(localShipId, RiftCodex.getShipById(localShipId).name),
              role = "Founder",
              bountyContribution = liveResonance.coerceAtLeast(0L),
              kills = kills,
              isOnline = true,
              isLocalPlayer = true,
            )
          listOf(fallbackSelf) + loaded
        }
      }
    }
  val myRole =
    rosterMembers.firstOrNull { it.isLocalPlayer }?.role?.uppercase(Locale.US) ?: "PILOT"
  val isLeaderOrOfficer =
    myRole.contains("LEADER") || myRole.contains("FOUNDER") || myRole.contains("COMMANDER") || myRole.contains("OFFICER")

  Column(
    modifier = Modifier.fillMaxSize().testTag("syndicate_right_citadel_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = if (isAffiliatedSyndicate) "[$cleanSynTag] CITADEL" else "CHARTER SYNDICATE",
      accent = Color(0xFF00F5D4),
      trailingLabel = if (isAffiliatedSyndicate) "LEAVE" else null,
      trailingTag = if (isAffiliatedSyndicate) "syndicate_btn_leave_header" else null,
      onTrailingClick = if (isAffiliatedSyndicate) onLeaveCurrentSyndicate else null,
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      if (isAffiliatedSyndicate) {
        val onlineDisplayCount =
          kotlin.math.max(syndicateOnlineCount, rosterMembers.count { it.isOnline }).coerceAtLeast(1)
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .chamferedSciFiPodSurface(
                isRightSide = true,
                primaryBorder = Color(0xFFFFD700),
                secondaryBorder = Color(0xFF091528),
              )
              .padding(horizontal = 9.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Canvas(modifier = Modifier.size(if (isTabletDeck) 52.dp else 44.dp)) {
            drawIntoCanvas { canvas ->
              RiftSpriteBaker.drawSyndicateCrestOnCanvas(
                c = canvas.nativeCanvas,
                cx = size.width * 0.5f,
                cy = size.height * 0.5f,
                r = min(size.width, size.height) * 0.44f,
                recipe = activeCrestRecipe,
                tagText = cleanSynTag,
              )
            }
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "[$cleanSynTag] $syndicateName",
              color = Color.White,
              fontSize = if (isTabletDeck) 9.8.sp else 8.8.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "$onlineDisplayCount ONLINE • ${syndicateWarRecord.warWins}W-${syndicateWarRecord.warLosses}L",
              color = Color(0xFF00F5D4),
              fontSize = 7.4.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clickable { onOpenCrestBuilder(cleanSynTag) }
                    .padding(vertical = 4.dp)
                    .testTag("syndicate_btn_crest_builder"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.cockpitReticleSurface(
                        accent = Color(0xFF00F5D4),
                        isSelected = true,
                        drawCornerTicks = true,
                        featherAlpha = 0.40f,
                      )
                      .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                  Text(
                    text = "CUSTOMIZE CREST",
                    color = Color(0xFF00F5D4),
                    fontSize = 7.8.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                }
              }

              if (isLeaderOrOfficer) {
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .clickable {
                        val next = !inviteOnly
                        inviteOnly = next
                        localPrefs.setSyndicateInviteOnly(cleanSynTag, next)
                        onToggleInviteOnlySynced()
                      }
                      .padding(vertical = 4.dp)
                      .testTag("syndicate_toggle_invite_only"),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.cockpitReticleSurface(
                          accent = if (inviteOnly) Color(0xFFFACC15) else Color(0xFF10B981),
                          isSelected = true,
                          drawCornerTicks = true,
                          featherAlpha = 0.40f,
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                  ) {
                    Text(
                      text = if (inviteOnly) "INVITE-ONLY" else "OPEN JOIN",
                      color = Color.White,
                      fontSize = 7.8.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }
          }
        }

        if (isLeaderOrOfficer) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = Color(0xFF00F5D4),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "INVITE PILOT BY CALLSIGN",
              color = Color(0xFF00F5D4),
              fontSize = 7.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .cockpitLaserInputSurface(Color(0xFF00F5D4))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                if (inviteCallsignDraft.isEmpty()) {
                  Text(
                    text = "Target pilot callsign...",
                    color = Color(0xFF94A3B8),
                    fontSize = 7.8.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
                BasicTextField(
                  value = inviteCallsignDraft,
                  onValueChange = { inviteCallsignDraft = it.take(16) },
                  singleLine = true,
                  cursorBrush = SolidColor(Color(0xFF00F5D4)),
                  textStyle =
                    TextStyle(
                      color = Color.White,
                      fontSize = 8.2.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                    ),
                  modifier = Modifier.fillMaxWidth().testTag("syndicate_invite_pilot_input"),
                )
              }
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clickable {
                      val cleanTarget =
                        inviteCallsignDraft.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
                      when {
                        cleanTarget.length < 2 -> inviteSentNotice = "ENTER AT LEAST 2 CHARACTERS"
                        UgcModeration.containsProfanity(cleanTarget) ->
                          inviteSentNotice = "CALLSIGN REJECTED BY SAFETY FILTER"
                        else -> {
                          onInviteSyndicateGuest(cleanTarget)
                          inviteCallsignDraft = ""
                          inviteSentNotice = "INVITE DISPATCHED TO $cleanTarget"
                        }
                      }
                    }
                    .padding(vertical = 4.dp)
                    .testTag("syndicate_btn_send_invite"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.cockpitReticleSurface(
                        accent = Color(0xFF00F5D4),
                        isSelected = true,
                        drawCornerTicks = true,
                        featherAlpha = 0.44f,
                      )
                      .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                  Text(
                    text = "INVITE",
                    color = Color.White,
                    fontSize = 7.8.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                }
              }
            }
            if (!inviteSentNotice.isNullOrBlank()) {
              Text(
                text = inviteSentNotice!!,
                color = Color(0xFFFFD700),
                fontSize = 7.0.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
        }

        Text(
          text = "MEMBER ROSTER (${rosterMembers.size})",
          color = Color(0xFF38BDF8),
          fontSize = 7.8.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
        rosterMembers.forEach { member ->
          val memberRoleUp = member.role.uppercase(Locale.US)
          val isMemberOfficer = memberRoleUp.contains("OFFICER")
          val memberRes =
            if (member.isLocalPlayer) liveResonance.coerceAtLeast(0L)
            else member.bountyContribution.coerceAtLeast(0L)
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = if (member.isOnline) Color(0xFF10B981) else Color(0xFF334155),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("syndicate_member_${member.callsign}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier.size(8.dp)
                  .clip(CircleShape)
                  .background(if (member.isOnline) Color(0xFF10B981) else Color(0xFF475569)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = if (member.isLocalPlayer) "${member.callsign} (YOU)" else member.callsign,
                color = Color.White,
                fontSize = 8.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(
                  text = memberRoleUp,
                  color = Color(0xFF7DD3FC),
                  fontSize = 7.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
                ResonanceCrestIcon(sizeDp = 10.dp)
                Text(
                  text = String.format(Locale.US, "%,d", memberRes),
                  color = Color(0xFFFFD700),
                  fontSize = 7.2.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
            if (isLeaderOrOfficer && !member.isLocalPlayer && !memberRoleUp.contains("FOUNDER")) {
              Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .height(48.dp)
                      .clickable {
                        localPrefs.toggleSyndicateOfficer(cleanSynTag, member.callsign)
                        rosterRefreshTick++
                      }
                      .padding(vertical = 6.dp)
                      .testTag("syndicate_toggle_officer_${member.callsign}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.cockpitReticleSurface(
                          accent = Color(0xFFFACC15),
                          isSelected = true,
                          drawCornerTicks = false,
                          featherAlpha = 0.34f,
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                  ) {
                    Text(
                      text = if (isMemberOfficer) "DEMOTE" else "PROMOTE",
                      color = Color(0xFFFACC15),
                      fontSize = 7.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .height(48.dp)
                      .clickable {
                        localPrefs.kickSyndicateMember(cleanSynTag, member.callsign)
                        rosterRefreshTick++
                      }
                      .padding(vertical = 6.dp)
                      .testTag("syndicate_kick_${member.callsign}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.cockpitReticleSurface(
                          accent = Color(0xFFFB7185),
                          isSelected = true,
                          drawCornerTicks = false,
                          featherAlpha = 0.34f,
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                  ) {
                    Text(
                      text = "REMOVE",
                      color = Color(0xFFFB7185),
                      fontSize = 7.0.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }
          }
        }
      } else {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .chamferedSciFiPodSurface(
                isRightSide = true,
                primaryBorder = Color(0xFF00F5D4),
                secondaryBorder = Color(0xFF091528),
              )
              .padding(horizontal = 9.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "CHARTER NEW SYNDICATE",
            color = Color(0xFF00F5D4),
            fontSize = 8.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
          Text(
            text = "Unaffiliated Sworn Pilots can register a 2 to 3 character Syndicate tag and unlock Syndicate Wars.",
            color = Color(0xFFCBD5E1),
            fontSize = 7.4.sp,
            lineHeight = 10.4.sp,
            fontFamily = FontFamily.SansSerif,
          )
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .cockpitLaserInputSurface(Color(0xFF38BDF8))
                .padding(horizontal = 8.dp, vertical = 7.dp),
          ) {
            if (tagDraft.isEmpty()) {
              Text(
                text = "3-CHAR TAG (e.g. APX)",
                color = Color(0xFFCBD5E1),
                fontSize = 7.8.sp,
                fontFamily = FontFamily.Monospace,
              )
            }
            BasicTextField(
              value = tagDraft,
              onValueChange = { tagDraft = it.uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(3) },
              singleLine = true,
              cursorBrush = SolidColor(Color(0xFF00F5D4)),
              textStyle =
                TextStyle(
                  color = Color.White,
                  fontSize = 8.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                ),
              modifier = Modifier.fillMaxWidth().testTag("syndicate_charter_tag_input"),
            )
          }
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .cockpitLaserInputSurface(Color(0xFF38BDF8))
                .padding(horizontal = 8.dp, vertical = 7.dp),
          ) {
            if (nameDraft.isEmpty()) {
              Text(
                text = "SYNDICATE NAME",
                color = Color(0xFFCBD5E1),
                fontSize = 7.8.sp,
                fontFamily = FontFamily.Monospace,
              )
            }
            BasicTextField(
              value = nameDraft,
              onValueChange = { nameDraft = it.take(26) },
              singleLine = true,
              cursorBrush = SolidColor(Color(0xFF00F5D4)),
              textStyle =
                TextStyle(
                  color = Color.White,
                  fontSize = 8.4.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                ),
              modifier = Modifier.fillMaxWidth().testTag("syndicate_charter_name_input"),
            )
          }
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .cockpitLaserInputSurface(Color(0xFF38BDF8))
                .padding(horizontal = 8.dp, vertical = 7.dp),
          ) {
            if (mottoDraft.isEmpty()) {
              Text(
                text = "MOTTO (OPTIONAL)",
                color = Color(0xFFCBD5E1),
                fontSize = 7.8.sp,
                fontFamily = FontFamily.Monospace,
              )
            }
            BasicTextField(
              value = mottoDraft,
              onValueChange = { mottoDraft = it.take(48) },
              singleLine = true,
              cursorBrush = SolidColor(Color(0xFF00F5D4)),
              textStyle =
                TextStyle(
                  color = Color(0xFFE2E8F0),
                  fontSize = 8.0.sp,
                  fontFamily = FontFamily.Monospace,
                ),
              modifier = Modifier.fillMaxWidth().testTag("syndicate_charter_motto_input"),
            )
          }

          val canCharter = tagDraft.length in 2..3 && nameDraft.trim().length >= 3
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .clickable(enabled = canCharter) {
                  onCharterCustomSyndicate(tagDraft, nameDraft.trim(), mottoDraft.trim())
                }
                .padding(vertical = 4.dp)
                .testTag("syndicate_btn_charter"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .cockpitReticleSurface(
                    accent = if (canCharter) Color(0xFF00F5D4) else Color(0xFF475569),
                    isSelected = canCharter,
                    drawCornerTicks = canCharter,
                    featherAlpha = if (canCharter) 0.50f else 0.22f,
                  )
                  .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "CHARTER SYNDICATE >>",
                color = if (canCharter) Color.White else Color(0xFF94A3B8),
                fontSize = 8.8.sp,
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

@Composable
internal fun SquadronLeftPilotListBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  filter: SquadronPilotFilter,
  onSelectFilter: (SquadronPilotFilter) -> Unit,
  sortMode: SquadronPilotSort,
  onToggleSort: () -> Unit,
  pilots: List<SquadronOnlinePilotItem>,
  selectedPilotUid: String,
  squadronStatusBanner: String?,
  onBackToHub: () -> Unit,
  onBroadcastLfg: () -> Unit,
  onAddFriendCallsign: (String) -> Unit,
  onTapPilot: (SquadronOnlinePilotItem) -> Unit,
) {
  var friendDraft by remember { mutableStateOf("") }
  var friendSearchQuery by remember { mutableStateOf("") }
  val filteredList =
    remember(pilots, friendSearchQuery) {
      val q = friendSearchQuery.trim().uppercase(Locale.US)
      if (q.isEmpty()) pilots
      else pilots.filter { it.callsign.uppercase(Locale.US).contains(q) || it.syndicateTag.uppercase(Locale.US).contains(q) }
    }

  Column(
    modifier = Modifier.fillMaxSize().testTag("squadron_left_pilot_list_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = "SQUADRON",
      accent = Color(0xFF00F5D4),
      trailingLabel = "LFG PING",
      trailingTag = "squadron_btn_lfg",
      onTrailingClick = onBroadcastLfg,
      onBackToHub = onBackToHub,
    )

    // Untruncated Filter Row: ALL | SYNDICATE | FRIENDS
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(end = 18.dp)
          .height(48.dp)
          .chamferedSciFiPodSurface(
            isRightSide = false,
            primaryBorder = Color(0xFF38BDF8),
            secondaryBorder = Color(0xFF091528),
          )
          .padding(horizontal = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf(
        SquadronPilotFilter.ALL to "ALL",
        SquadronPilotFilter.SYNDICATE to "SYNDICATE",
        SquadronPilotFilter.FRIENDS to "FRIENDS",
      ).forEach { (tab, label) ->
        val sel = filter == tab
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .clickable { onSelectFilter(tab) }
              .padding(vertical = 5.dp)
              .testTag("squadron_filter_${tab.name}"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.fillMaxSize()
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = sel,
                  drawCornerTicks = false,
                  featherAlpha = if (sel) 0.42f else 0.14f,
                ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              color = if (sel) Color.White else Color(0xFF7C93B0),
              fontSize = if (isTabletDeck) 8.4.sp else 7.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }
        }
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .fillMaxHeight()
            .clickable { onToggleSort() }
            .padding(vertical = 5.dp)
            .testTag("squadron_toggle_sort"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.cockpitReticleSurface(
                accent = Color(0xFFFACC15),
                isSelected = true,
                drawCornerTicks = false,
                featherAlpha = 0.34f,
              )
              .padding(horizontal = 6.dp, vertical = 4.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (sortMode == SquadronPilotSort.RESONANCE) "SORT: RANK" else "SORT: ACT",
            color = Color(0xFFFACC15),
            fontSize = 7.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
          )
        }
      }
    }

    // Add Friend by Callsign + Quick Search Bar
    Row(
      modifier = Modifier.fillMaxWidth().padding(end = 18.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.weight(1f)
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .cockpitLaserInputSurface(Color(0xFF38BDF8))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (friendDraft.isEmpty()) {
          Text(
            text = "Callsign to add friend or filter...",
            color = Color(0xFFCBD5E1),
            fontSize = 7.4.sp,
            fontFamily = FontFamily.Monospace,
          )
        }
        BasicTextField(
          value = friendDraft,
          onValueChange = { raw ->
            val clean = raw.uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
            friendDraft = clean
            friendSearchQuery = clean
          },
          singleLine = true,
          cursorBrush = SolidColor(Color(0xFF00F5D4)),
          textStyle =
            TextStyle(
              color = Color.White,
              fontSize = 8.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            ),
          modifier = Modifier.fillMaxWidth().testTag("squadron_friend_search_input"),
        )
      }
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .height(48.dp)
            .clickable(enabled = friendDraft.length >= 2) {
              onAddFriendCallsign(friendDraft)
              friendDraft = ""
              friendSearchQuery = ""
            }
            .padding(vertical = 4.dp)
            .testTag("squadron_btn_add_friend"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.cockpitReticleSurface(
                accent = if (friendDraft.length >= 2) Color(0xFFFACC15) else Color(0xFF475569),
                isSelected = friendDraft.length >= 2,
                drawCornerTicks = friendDraft.length >= 2,
                featherAlpha = if (friendDraft.length >= 2) 0.42f else 0.18f,
              )
              .padding(horizontal = 8.dp, vertical = 7.dp),
        ) {
          Text(
            text = "+ FRIEND",
            color = if (friendDraft.length >= 2) Color(0xFFFACC15) else Color(0xFF94A3B8),
            fontSize = 7.8.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
      }
    }

    if (!squadronStatusBanner.isNullOrBlank()) {
      Text(
        text = squadronStatusBanner,
        color = Color(0xFF00F5D4),
        fontSize = 7.4.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
    }

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      if (filteredList.isEmpty()) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .chamferedSciFiPodSurface(
                isRightSide = false,
                primaryBorder = Color(0xFF38BDF8),
                secondaryBorder = Color(0xFF091528),
              )
              .padding(10.dp),
        ) {
          Text(
            text = "NO MATCHING ONLINE PILOTS RIGHT NOW. USE LFG PING OR ADD A FRIEND CALLSIGN ABOVE.",
            color = Color(0xFFCBD5E1),
            fontSize = 7.6.sp,
            lineHeight = 11.0.sp,
            fontFamily = FontFamily.Monospace,
          )
        }
      } else {
        filteredList.forEach { pilot ->
          val isSel = selectedPilotUid.isNotBlank() && selectedPilotUid == pilot.uid
          val cleanPilotTag = pilot.syndicateTag.trim().uppercase(Locale.US)
          val tagStr =
            if (cleanPilotTag.isNotEmpty() && cleanPilotTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
              "[$cleanPilotTag] "
            } else ""
          val shipId = (if (pilot.lockedShipId in 1..10) pilot.lockedShipId else pilot.bestShipId).coerceIn(1, 10)
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .chamferedSciFiPodSurface(
                  isRightSide = false,
                  primaryBorder = if (isSel) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                  secondaryBorder = if (pilot.isInSquadron) Color(0xFFFFD700) else Color(0xFF091528),
                )
                .clickable { onTapPilot(pilot) }
                .padding(horizontal = 8.dp, vertical = 5.dp)
                .testTag("squadron_pilot_${pilot.uid}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier.size(7.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF10B981)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
              Text(
                text = "$tagStr${pilot.callsign}",
                color = Color.White,
                fontSize = 8.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                ResonanceCrestIcon(sizeDp = 10.dp)
                Text(
                  text = "${String.format(Locale.US, "%,d", pilot.resonance)} • ${cleanDisplayShipTitle(shipId, RiftCodex.getShipById(shipId).name)}",
                  color = Color(0xFFFFD700),
                  fontSize = 7.2.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Text(
              text = if (pilot.isInSquadron) "SQUAD" else "INSPECT >",
              color = if (pilot.isInSquadron) Color(0xFF00F5D4) else Color(0xFF38BDF8),
              fontSize = 7.4.sp,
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
internal fun SquadronRightPlayfieldShipBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  localCallsign: String,
  localSyndicateTag: String,
  localShipId: Int,
  localShipResonance: Int,
  isLocalShipCharged: Boolean,
  inspectedPilot: SquadronOnlinePilotItem?,
  armadaName: String,
  armadaSlots: List<ArmadaMemberSlot>,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  onLeaveSquadron: () -> Unit,
  onInspectPilotPrompt: (SquadronOnlinePilotItem) -> Unit,
  onOpenFullSquadronModal: () -> Unit,
  onTapLeaderSlot: () -> Unit = {},
  onTapMemberSlot: (ArmadaMemberSlot) -> Unit = {},
  onTapOpenSlot: () -> Unit = {},
) {
  val context = LocalContext.current
  var voiceEnabled by remember { mutableStateOf(RiftCalibrationState.squadronVoiceEnabled) }
  val targetShipId = (inspectedPilot?.lockedShipId ?: localShipId).coerceIn(1, 10)
  val targetResonance = inspectedPilot?.resonance ?: localShipResonance
  val cleanLocalTag = localSyndicateTag.trim().uppercase(Locale.US)
  val hasAffiliatedLocalTag =
    cleanLocalTag.isNotEmpty() && cleanLocalTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS
  val targetName =
    if (inspectedPilot != null) {
      val cleanP = inspectedPilot.syndicateTag.trim().uppercase(Locale.US)
      if (cleanP.isNotEmpty() && cleanP !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) "[$cleanP] ${inspectedPilot.callsign}"
      else inspectedPilot.callsign
    } else {
      if (hasAffiliatedLocalTag) "[$cleanLocalTag] $localCallsign" else localCallsign
    }
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val customShipRev = RiftSpriteBaker.customShip9Version
  val targetShipSpec = remember(targetShipId, spriteRev, customShipRev) { RiftCodex.getShipById(targetShipId) }
  val cleanShipTitle = remember(targetShipId, targetShipSpec.name) { cleanDisplayShipTitle(targetShipId, targetShipSpec.name) }
  val canLeaveSquadron = armadaName.isNotBlank() || armadaSlots.size > 1

  val avgSquadResonance =
    remember(armadaSlots, localShipResonance) {
      val vals = armadaSlots.map { it.resonance }.ifEmpty { listOf(localShipResonance) }
      vals.average().roundToInt()
    }

  Column(
    modifier = Modifier.fillMaxSize().testTag("squadron_right_formation_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = if (armadaName.isNotBlank()) "SQUAD [$armadaName]" else "5-SLOT FORMATION",
      accent = Color(0xFF38BDF8),
      trailingLabel = if (canLeaveSquadron) "LEAVE" else "ROSTER >",
      trailingTag = if (canLeaveSquadron) "squadron_btn_leave_header" else "squadron_bay_open_full_roster",
      onTrailingClick = if (canLeaveSquadron) onLeaveSquadron else onOpenFullSquadronModal,
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = if (isTabletDeck) 176.dp else 148.dp)
            .chamferedSciFiPodSurface(
              isRightSide = true,
              primaryBorder = Color(0xFF00F5D4),
              secondaryBorder = Color(0xFFFFD700),
            )
            .clickable(enabled = inspectedPilot != null) {
              if (inspectedPilot != null) onInspectPilotPrompt(inspectedPilot)
            }
            .padding(8.dp)
            .testTag("squadron_playfield_ship_stage"),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Row(
            modifier =
              Modifier.cockpitReticleSurface(
                  accent = Color(0xFFFFD700),
                  isSelected = true,
                  drawCornerTicks = false,
                  featherAlpha = 0.34f,
                )
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            ResonanceCrestIcon(sizeDp = 13.dp)
            Text(
              text = String.format(Locale.US, "%,d", targetResonance),
              color = Color(0xFFFFD700),
              fontSize = 10.6.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
          }

          key(targetShipId, spriteRev, customShipRev) {
            Spinning25dShipWithOrbitingFlux(
              shipId = targetShipId,
              shipSpinDeg = shipSpinDeg,
              fluxOrbitRad = fluxOrbitRad,
              isCharged = inspectedPilot?.isInSquadron ?: isLocalShipCharged,
              sizeDp = if (isTabletDeck) 84.dp else 66.dp,
            )
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = targetName,
              color = Color.White,
              fontSize = 9.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "CHARGED // $cleanShipTitle",
              color = Color(0xFF00F5D4),
              fontSize = 7.2.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
            )
          }
        }
      }

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .chamferedSciFiPodSurface(
              isRightSide = true,
              primaryBorder = Color(0xFFFFD700),
              secondaryBorder = Color(0xFF091528),
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "SQUADRON AVG",
            color = Color(0xFFCBD5E1),
            fontSize = 7.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
          ResonanceCrestIcon(sizeDp = 11.dp)
          Text(
            text = String.format(Locale.US, "%,d", avgSquadResonance),
            color = Color(0xFFFFD700),
            fontSize = 8.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .height(48.dp)
                .clickable {
                  val next = !voiceEnabled
                  voiceEnabled = next
                  RiftCalibrationState.squadronVoiceEnabled = next
                  RiftCalibrationState.savePersistedLayout(context)
                }
                .padding(vertical = 8.dp)
                .testTag("squadron_voice_toggle"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.cockpitReticleSurface(
                    accent = if (voiceEnabled) Color(0xFF00F5D4) else Color(0xFF475569),
                    isSelected = voiceEnabled,
                    drawCornerTicks = false,
                    featherAlpha = if (voiceEnabled) 0.38f else 0.18f,
                  )
                  .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
              Text(
                text = if (voiceEnabled) "VOICE ON" else "VOICE OFF",
                color = if (voiceEnabled) Color(0xFF00F5D4) else Color(0xFF94A3B8),
                fontSize = 7.2.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
          if (canLeaveSquadron) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .clickable { onLeaveSquadron() }
                  .padding(vertical = 8.dp)
                  .testTag("squadron_btn_leave"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.cockpitReticleSurface(
                      accent = Color(0xFFFB7185),
                      isSelected = true,
                      drawCornerTicks = false,
                      featherAlpha = 0.34f,
                    )
                    .padding(horizontal = 6.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "LEAVE",
                  color = Color(0xFFFB7185),
                  fontSize = 7.2.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
          }
        }
      }

      for (slotIdx in 0 until 5) {
        val member = armadaSlots.getOrNull(slotIdx)
        val slotNum = slotIdx + 1
        if (member != null) {
          val cleanMTag = member.syndicateTag.trim().uppercase(Locale.US)
          val tagStr =
            if (cleanMTag.isNotEmpty() && cleanMTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) "[$cleanMTag] "
            else ""
          RiftVerticalCard(
            modifier = Modifier.fillMaxWidth(),
            title = "SLOT $slotNum • $tagStr${member.callsign}",
            subtitle = if (member.isLeader) "Squadron Leader • Tap to rename tag" else "Active Wingmate • Tap to manage",
            accent = if (member.isLeader) Color(0xFFFFD700) else Color(0xFF00F5D4),
            secondaryAccent = Color(0xFF38BDF8),
            isRightColumn = true,
            isHighlighted = member.isLeader,
            badgeText = "${String.format(Locale.US, "%,d", member.resonance)}",
            badgeColor = Color(0xFFFFD700),
            isTabletDeck = isTabletDeck,
            minHeightDp = if (isTabletDeck) 90.dp else 78.dp,
            testTag = "squadron_slot_card_$slotNum",
            visualContent = { sizeDp ->
              key(member.shipId, spriteRev, customShipRev) {
                Spinning25dShipWithOrbitingFlux(
                  shipId = member.shipId.coerceIn(1, 10),
                  shipSpinDeg = shipSpinDeg,
                  fluxOrbitRad = fluxOrbitRad,
                  isCharged = member.isOnline,
                  sizeDp = (sizeDp * 0.86f).coerceAtLeast(32.dp),
                )
              }
            },
            onClick = { if (member.isLeader) onTapLeaderSlot() else onTapMemberSlot(member) },
          )
        } else {
          RiftVerticalCard(
            modifier = Modifier.fillMaxWidth(),
            title = "SLOT $slotNum • OPEN SLOT",
            subtitle = "Tap to invite an online pilot",
            accent = Color(0xFF475569),
            secondaryAccent = Color(0xFF1E293B),
            isRightColumn = true,
            isHighlighted = false,
            badgeText = "OPEN",
            badgeColor = Color(0xFFCBD5E1),
            isTabletDeck = isTabletDeck,
            minHeightDp = if (isTabletDeck) 80.dp else 70.dp,
            testTag = "squadron_slot_card_$slotNum",
            visualContent = { sizeDp ->
              Box(
                modifier = Modifier.size((sizeDp * 0.56f).coerceAtLeast(22.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "+",
                  color = Color(0xFF38BDF8),
                  fontSize = 18.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            },
            onClick = { onTapOpenSlot() },
          )
        }
      }
    }
  }
}

data class SyndicateWarsSquadronGateResult(
  val isUnlocked: Boolean,
  val sameSyndicateSquadronCount: Int,
  val nonSyndicateSquadronCount: Int,
  val syndicateTag: String,
  val reason: String,
)

val SYNDICATE_WAR_FORMAT_OPTIONS: List<RankedGameMode> =
  listOf(
    RankedGameMode.RIFT_SKIRMISH,
    RankedGameMode.FRACTURE,
    RankedGameMode.RIFT_IGNITION,
    RankedGameMode.RIFT_CONTROL,
    RankedGameMode.FLUX_CORE,
    RankedGameMode.STASIS_BREACH,
    RankedGameMode.SECTOR_CONVERGENCE,
  )

fun syndicateWarFormatShortLabel(mode: RankedGameMode): String =
  when (mode) {
    RankedGameMode.RIFT_SKIRMISH -> "SKIRMISH"
    RankedGameMode.FRACTURE -> "FRACTURE"
    RankedGameMode.RIFT_IGNITION -> "IGNITION"
    RankedGameMode.RIFT_CONTROL -> "CONTROL"
    RankedGameMode.FLUX_CORE -> "FLUX CORE"
    RankedGameMode.STASIS_BREACH -> "STASIS"
    RankedGameMode.SECTOR_CONVERGENCE -> "CONVERGENCE"
    else -> mode.title.uppercase(Locale.US)
  }

/**
 * Evaluates the canonical Syndicate Wars unlock rule:
 * 1) Pilot belongs to a real player-founded Syndicate,
 * 2) Active Squadron has at least 2 same-Syndicate pilots (`sameSyndicateSquadronCount >= 2`), AND
 * 3) Active Squadron has zero non-Syndicate or other-Syndicate members (`nonSyndicateSquadronCount == 0`).
 */
fun evaluateSyndicateWarsSquadronGate(
  pilotSyndicateTag: String,
  armadaSlots: List<ArmadaMemberSlot>,
  isDrifterOrGuest: Boolean = false,
  foundedSyndicates: List<SyndicateInfo> = emptyList(),
): SyndicateWarsSquadronGateResult {
  val legacyFoundryTags = setOf("KSL", "AUR", "VTX", "RST")
  val cleanTag = pilotSyndicateTag.trim().uppercase(Locale.US)
  val matchingDirectoryEntry =
    if (cleanTag.isNotEmpty() && foundedSyndicates.isNotEmpty()) {
      foundedSyndicates.firstOrNull { it.tag.trim().equals(cleanTag, ignoreCase = true) }
    } else {
      null
    }
  val hasRealSyndicate =
    !isDrifterOrGuest &&
      cleanTag.length in 1..3 &&
      cleanTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS &&
      cleanTag !in legacyFoundryTags &&
      (matchingDirectoryEntry == null || matchingDirectoryEntry.isRealPlayerFoundedSyndicate())

  if (!hasRealSyndicate) {
    return SyndicateWarsSquadronGateResult(
      isUnlocked = false,
      sameSyndicateSquadronCount = 0,
      nonSyndicateSquadronCount = armadaSlots.size,
      syndicateTag = "",
      reason =
        "Syndicate Wars requires a player-founded Syndicate and at least 2 same-Syndicate pilots in your Squadron with zero outside members.",
    )
  }

  var sameCount = 0
  var nonSameCount = 0
  if (armadaSlots.isEmpty()) {
    sameCount = 1
  } else {
    var sawLeader = false
    for (slot in armadaSlots) {
      if (slot.isLeader) sawLeader = true
      val slotTag =
        slot.syndicateTag.trim().uppercase(Locale.US).ifEmpty {
          if (slot.isLeader) cleanTag else ""
        }
      if (slotTag == cleanTag) {
        sameCount++
      } else {
        nonSameCount++
      }
    }
    if (!sawLeader) {
      sameCount++
    }
  }

  val unlocked = sameCount >= 2 && nonSameCount == 0
  val reason =
    when {
      nonSameCount > 0 ->
        "Syndicate Wars is locked: remove $nonSameCount outside member${if (nonSameCount == 1) "" else "s"} so your Squadron has at least 2 [$cleanTag] pilots with zero outside members."
      sameCount < 2 ->
        "Syndicate Wars requires at least 2 same-Syndicate [$cleanTag] pilots in your Squadron with zero outside members ($sameCount/2 in Squadron)."
      else ->
        "[$cleanTag] Syndicate Wars unlocked ($sameCount same-Syndicate pilots, 0 outside members). Choose your War format below."
    }
  return SyndicateWarsSquadronGateResult(
    isUnlocked = unlocked,
    sameSyndicateSquadronCount = sameCount,
    nonSyndicateSquadronCount = nonSameCount,
    syndicateTag = cleanTag,
    reason = reason,
  )
}

@Composable
internal fun GameModesLeftRankedBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  activeRankedMode: RankedGameMode,
  selectedRankedMode: RankedGameMode = activeRankedMode,
  onSelectRankedMode: (RankedGameMode) -> Unit = {},
  skirmishBracket: Int,
  onSelectSkirmishBracket: (Int) -> Unit,
  riftControlBracket: Int,
  onSelectRiftControlBracket: (Int) -> Unit,
  syndicateWarBracket: Int,
  onSelectSyndicateWarBracket: (Int) -> Unit,
  selectedSyndicateWarFormat: RankedGameMode = RankedGameMode.RIFT_SKIRMISH,
  onSelectSyndicateWarFormat: (RankedGameMode) -> Unit = {},
  humanPilotCountByMode: (RankedGameMode) -> Int,
  canQueueSyndicateWars: Pair<Boolean, String>,
  syndicateWarsGate: SyndicateWarsSquadronGateResult? = null,
  isConduitOpen: Boolean = false,
  conduitCompletedCount: Int = 0,
  conduitOverallFloor: Int = 0,
  onOpenConduit: () -> Unit = {},
  overwatchInstances: List<OverwatchRiftInstance>,
  onSelectOverwatchKey: (String) -> Unit,
  onBackToHub: () -> Unit,
  onInspectMode: (RankedGameMode, Int, Boolean) -> Unit,
) {
  val canonicalModes = remember {
    listOf(
      RankedGameMode.SECTOR_CONVERGENCE,
      RankedGameMode.FLUX_CORE,
      RankedGameMode.RIFT_SKIRMISH,
      RankedGameMode.RIFT_CONTROL,
      RankedGameMode.STASIS_BREACH,
      RankedGameMode.SYNDICATE_WARS,
      RankedGameMode.FRACTURE,
      RankedGameMode.RIFT_IGNITION,
    )
  }
  val modeAccentMap = remember {
    mapOf(
      RankedGameMode.SECTOR_CONVERGENCE to Color(0xFF00F5D4),
      RankedGameMode.FLUX_CORE to Color(0xFFFACC15),
      RankedGameMode.RIFT_SKIRMISH to Color(0xFF38BDF8),
      RankedGameMode.RIFT_CONTROL to Color(0xFF34D399),
      RankedGameMode.STASIS_BREACH to Color(0xFFC084FC),
      RankedGameMode.SYNDICATE_WARS to Color(0xFFFB7185),
      RankedGameMode.FRACTURE to Color(0xFF2DD4BF),
      RankedGameMode.RIFT_IGNITION to Color(0xFFF59E0B),
    )
  }
  val effectiveSyndicateUnlocked = syndicateWarsGate?.isUnlocked ?: canQueueSyndicateWars.first
  val effectiveSyndicateReason = syndicateWarsGate?.reason ?: canQueueSyndicateWars.second

  Column(
    modifier = Modifier.fillMaxSize().testTag("game_modes_left_ranked_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = if (isConduitOpen) "THE CONDUIT" else "ACTIVE RIFTS",
      accent = if (isConduitOpen) Color(0xFF00F5D4) else Color(0xFFFFD700),
      onBackToHub = onBackToHub,
    )

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 18.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      // Dedicated Solo PvE Entry (kept separate from ranked PvP Resonance risk)
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = 52.dp)
            .cockpitReticleSurface(
              accent = Color(0xFF00F5D4),
              isSelected = isConduitOpen,
              drawCornerTicks = isConduitOpen,
              featherAlpha = if (isConduitOpen) 0.54f else 0.28f,
            )
            .clickable { onOpenConduit() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("active_rifts_open_conduit_btn"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Text(
            text = "THE CONDUIT",
            color = if (isConduitOpen) Color(0xFF00F5D4) else Color.White,
            fontSize = if (isTabletDeck) 11.4.sp else 10.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "10 Solo PvE Missions • Floor $conduitOverallFloor/100 • 0 PvP Risk",
            color = Color(0xFF94A3B8),
            fontSize = if (isTabletDeck) 8.6.sp else 8.0.sp,
            fontFamily = FontFamily.SansSerif,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = "$conduitCompletedCount/10",
          color = if (conduitCompletedCount >= 10) Color(0xFF34D399) else Color(0xFF00F5D4),
          fontSize = if (isTabletDeck) 10.2.sp else 9.4.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
        )
      }

      Text(
        text = "RANKED PVP RIFTS",
        color = Color(0xFF94A3B8),
        fontSize = 8.4.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 6.dp, top = 2.dp),
        maxLines = 1,
      )

      canonicalModes.forEach { mode ->
        val isSelected = !isConduitOpen && mode == selectedRankedMode
        val isLiveActive = mode == activeRankedMode
        val accentCol = modeAccentMap[mode] ?: Color(0xFF00F5D4)
        val humanCount = humanPilotCountByMode(mode)
        val bracketForMode =
          when (mode) {
            RankedGameMode.RIFT_SKIRMISH -> skirmishBracket
            RankedGameMode.RIFT_CONTROL,
            RankedGameMode.FRACTURE,
            RankedGameMode.RIFT_IGNITION -> riftControlBracket
            RankedGameMode.SYNDICATE_WARS -> syndicateWarBracket
            else -> 0
          }
        val canDeploy =
          mode != RankedGameMode.SYNDICATE_WARS || effectiveSyndicateUnlocked
        val shortDesc =
          when (mode) {
            RankedGameMode.SECTOR_CONVERGENCE -> "Open Sanctuary arena"
            RankedGameMode.FLUX_CORE -> "Hold central Flux Core orb"
            RankedGameMode.RIFT_SKIRMISH -> "Matched Squadron team combat"
            RankedGameMode.RIFT_CONTROL -> "Contest Alpha and Omega rings"
            RankedGameMode.STASIS_BREACH -> "Breach rival Stasis Vault"
            RankedGameMode.SYNDICATE_WARS ->
              if (canDeploy) {
                "${syndicateWarFormatShortLabel(selectedSyndicateWarFormat)} • Syndicate War"
              } else {
                "Locked • 2+ Same-Syndicate Squadron"
              }
            RankedGameMode.FRACTURE -> "Ruined ring station • Linked Phase Rifts"
            RankedGameMode.RIFT_IGNITION -> "Best-of-5 • 90s Counter-Rotating Core Assault"
          }
        val badgeLabel =
          when {
            mode == RankedGameMode.SYNDICATE_WARS && !canDeploy -> "LOCKED"
            mode == RankedGameMode.SYNDICATE_WARS && canDeploy ->
              "${(syndicateWarsGate?.sameSyndicateSquadronCount ?: 2)} READY"
            isLiveActive && !isSelected -> "LIVE"
            humanCount == 1 -> "1 PILOT"
            else -> "$humanCount LIVE"
          }

        RiftVerticalCard(
          modifier = Modifier.fillMaxWidth(),
          title = mode.title.uppercase(Locale.US),
          subtitle = shortDesc,
          accent = if (mode == RankedGameMode.SYNDICATE_WARS && !canDeploy) Color(0xFF94A3B8) else accentCol,
          secondaryAccent = if (isSelected) Color(0xFFFFD700) else Color(0xFF38BDF8),
          isRightColumn = false,
          isHighlighted = isSelected,
          isCompactPeer = !isSelected,
          badgeText = badgeLabel,
          badgeColor =
            when {
              mode == RankedGameMode.SYNDICATE_WARS && !canDeploy -> Color(0xFFFB7185)
              mode == RankedGameMode.SYNDICATE_WARS && canDeploy -> Color(0xFF34D399)
              isLiveActive && !isSelected -> Color(0xFFFFD700)
              else -> accentCol
            },
          isTabletDeck = isTabletDeck,
          minHeightDp = if (isSelected) 94.dp else 48.dp,
          testTag = "game_mode_card_${mode.name}",
          visualContent = { sizeDp ->
            RankedModeDistinctEmblem(
              modeIndex = rankedModeEmblemIndex(mode),
              sizeDp = if (isSelected) (sizeDp * 0.88f).coerceAtLeast(48.dp) else (sizeDp * 0.86f).coerceAtLeast(28.dp),
            )
          },
          onClick = {
            onSelectRankedMode(mode)
            val matchingInstance =
              overwatchInstances.firstOrNull { it.customConfig == null && it.rankedMode == mode }
            if (matchingInstance != null) {
              onSelectOverwatchKey(matchingInstance.key)
            }
            onInspectMode(mode, bracketForMode, canDeploy)
          },
        )

        if (isSelected && mode == RankedGameMode.SYNDICATE_WARS && !canDeploy) {
          Text(
            text = effectiveSyndicateReason,
            color = Color(0xFFFDA4AF),
            fontSize = if (isTabletDeck) 9.2.sp else 8.6.sp,
            lineHeight = if (isTabletDeck) 12.2.sp else 11.4.sp,
            fontFamily = FontFamily.SansSerif,
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp)
                .testTag("syndicate_wars_lock_reason_banner"),
          )
        }

        if (isSelected && mode == RankedGameMode.SYNDICATE_WARS && canDeploy) {
          Text(
            text = "WAR FORMAT",
            color = Color(0xFFFB7185),
            fontSize = 8.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.7.sp,
            modifier = Modifier.padding(start = 6.dp, top = 2.dp),
            maxLines = 1,
          )
          SYNDICATE_WAR_FORMAT_OPTIONS.chunked(3).forEach { rowFormats ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              rowFormats.forEach { fmt ->
                val isFmtSelected = selectedSyndicateWarFormat == fmt
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .clickable {
                        onSelectSyndicateWarFormat(fmt)
                        onInspectMode(RankedGameMode.SYNDICATE_WARS, bracketForMode, true)
                      }
                      .padding(vertical = 3.dp)
                      .testTag("syndicate_war_format_${fmt.name}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .heightIn(min = 38.dp)
                        .cockpitReticleSurface(
                          accent = if (isFmtSelected) Color(0xFFFFD700) else Color(0xFFFB7185),
                          isSelected = isFmtSelected,
                          drawCornerTicks = isFmtSelected,
                          featherAlpha = if (isFmtSelected) 0.48f else 0.16f,
                        )
                        .padding(horizontal = 3.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = syndicateWarFormatShortLabel(fmt),
                      color = if (isFmtSelected) Color(0xFFFFD700) else Color(0xFFE2E8F0),
                      fontSize = 8.0.sp,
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
        }

        if (isSelected && canDeploy && (mode == RankedGameMode.RIFT_SKIRMISH ||
          mode == RankedGameMode.RIFT_CONTROL ||
          mode == RankedGameMode.SYNDICATE_WARS ||
          mode == RankedGameMode.FRACTURE ||
          mode == RankedGameMode.RIFT_IGNITION)
        ) {
          val options =
            if (mode == RankedGameMode.RIFT_SKIRMISH) listOf(2, 3, 4, 5)
            else listOf(3, 5, 10)
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            options.forEach { size ->
              val sel = bracketForMode == size
              Box(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clickable {
                      when (mode) {
                        RankedGameMode.RIFT_SKIRMISH -> onSelectSkirmishBracket(size)
                        RankedGameMode.RIFT_CONTROL,
                        RankedGameMode.FRACTURE,
                        RankedGameMode.RIFT_IGNITION -> onSelectRiftControlBracket(size)
                        RankedGameMode.SYNDICATE_WARS -> onSelectSyndicateWarBracket(size)
                        else -> Unit
                      }
                      onInspectMode(mode, size, canDeploy)
                    }
                    .padding(vertical = 4.dp)
                    .testTag("game_mode_bracket_${mode.name}_$size"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 38.dp)
                      .cockpitReticleSurface(
                        accent = accentCol,
                        isSelected = sel,
                        drawCornerTicks = sel,
                        featherAlpha = if (sel) 0.46f else 0.16f,
                      )
                      .padding(vertical = 5.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "${size}V${size}",
                    color = if (sel) Color.White else Color(0xFFCBD5E1),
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
        }
      }
    }
  }
}

internal fun buildDailyDirectiveOverwatchPrompt(
  directive: DailyConduitDirective
): OverwatchCircularPrompt.InfoStageInspect {
  val clampedProgress = directive.progressValue.coerceAtLeast(0)
  val clampedTarget = directive.targetValue.coerceAtLeast(1)
  val remaining = (clampedTarget - clampedProgress).coerceAtLeast(0)
  val cleanObjective =
    directive.subtitle.trim().ifBlank {
      when (directive.metric) {
        DailyDirectiveMetric.KILLS_EARNED ->
          "Eliminate $clampedTarget hostile hulls in any Arena sector."
        DailyDirectiveMetric.HVT_SHUTDOWNS ->
          "Shut down $clampedTarget High-Resonance Target carrying 250+ Resonance."
        DailyDirectiveMetric.CRATES_COLLECTED ->
          "Collect $clampedTarget Supply Crates in open sector space."
        DailyDirectiveMetric.DAMAGE_DEALT ->
          "Deal ${String.format(Locale.US, "%,d", clampedTarget)} Flux weapon damage to hostile ships."
        DailyDirectiveMetric.BOUNTY_PEAK_IN_LIFE ->
          "Reach $clampedTarget+ Resonance in a single Arena sortie."
        DailyDirectiveMetric.MATCHES_PLAYED ->
          "Complete $clampedTarget Arena match cycles or Ranked rounds."
      }
    }
  val statusSentence =
    when {
      directive.claimed ->
        "Mission completed and rewards claimed (+${directive.shardReward} Shards, +${directive.resonanceReward} Resonance)."
      directive.isComplete ->
        "Objective reached! Tap CLAIM on this directive card to collect +${directive.shardReward} Shards and +${directive.resonanceReward} Resonance."
      else ->
        "$remaining remaining to earn +${directive.shardReward} Shards and +${directive.resonanceReward} Resonance."
    }
  val howToComplete =
    when (directive.metric) {
      DailyDirectiveMetric.KILLS_EARNED ->
        "Deploy into any Arena sector or Ranked mode and destroy hostile ships. Both primary guns and secondary ordnance count toward your eliminations."
      DailyDirectiveMetric.HVT_SHUTDOWNS ->
        "Track a glowing High-Resonance Target carrying 250+ Resonance on your minimap and deliver the final blow to score the shutdown."
      DailyDirectiveMetric.CRATES_COLLECTED ->
        "Fly through drifting Supply Crates in open sector space to harvest them. Crates spawn across active sectors and replenish throughout combat."
      DailyDirectiveMetric.DAMAGE_DEALT ->
        "Land sustained primary and secondary weapon hits against hostile hulls in any combat mode. Cumulative Flux damage carries across sorties."
      DailyDirectiveMetric.BOUNTY_PEAK_IN_LIFE ->
        "Build your Resonance to $clampedTarget+ in a single life without being destroyed by chaining eliminations and harvesting Supply Crates."
      DailyDirectiveMetric.MATCHES_PLAYED ->
        "Play through full Arena match cycles or Ranked rounds until the post-match summary triggers to log each completed duty."
    }
  val accentHex =
    when {
      directive.claimed -> 0xFF34D399L
      directive.isComplete -> 0xFF00F5D4L
      else -> 0xFFFFD700L
    }
  return OverwatchCircularPrompt.InfoStageInspect(
    kicker = "DAILY DIRECTIVE • SLOT ${directive.slotIndex + 1}",
    title = directive.title,
    badge = "$clampedProgress/$clampedTarget • +${directive.shardReward} SHARDS",
    summary = "$cleanObjective $statusSentence",
    tacticalNote = howToComplete,
    accentHex = accentHex,
    showResonanceCrest = true,
  )
}

@Composable
internal fun ConduitSoloTrackRightBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  missions: List<ConduitMissionDefinition>,
  completedMissionNumbers: Set<Int>,
  selectedMissionNumber: Int,
  overallFloor: Int,
  shipFloor: Int,
  liveResonance: Int,
  resonancePermissionCompleted: Boolean,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  onSelectMission: (ConduitMissionDefinition) -> Unit,
  onBackToActiveRifts: () -> Unit,
) {
  val completedCount = completedMissionNumbers.size
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val customShipRev = RiftSpriteBaker.customShip9Version
  Column(
    modifier = Modifier.fillMaxSize().testTag("conduit_solo_track_right_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = "THE CONDUIT • $completedCount/10",
      accent = Color(0xFF00F5D4),
      onBackToHub = onBackToActiveRifts,
    )

    Column(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "FLOOR $overallFloor/100 • SHIP CAP $shipFloor/20",
          color = Color(0xFF00F5D4),
          fontSize = if (isTabletDeck) 9.4.sp else 8.6.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "0 PVP RISK",
          color = Color(0xFF34D399),
          fontSize = if (isTabletDeck) 8.8.sp else 8.0.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
        )
      }
      if (resonancePermissionCompleted) {
        Text(
          text = "RESONANCE PERMISSION COMPLETED • 100 FLOOR LOCKED",
          color = Color(0xFFFFD700),
          fontSize = if (isTabletDeck) 8.6.sp else 7.8.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("conduit_permission_completed_banner"),
        )
      }
    }

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 16.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      missions.forEach { mission ->
        val isSelected = mission.missionNumber == selectedMissionNumber
        val isCompleted = mission.missionNumber in completedMissionNumbers
        val accentCol = Color(mission.accentHex)
        val badgeText =
          when {
            isCompleted -> "PRACTICE REPLAY"
            liveResonance > LocalPilotPrefs.CONDUIT_OVERALL_FLOOR_MAX && completedCount == missions.size - 1 ->
              "PERMISSION"
            else -> "+10 FLOOR"
          }
        val badgeCol =
          when {
            isCompleted -> Color(0xFF38BDF8)
            liveResonance > LocalPilotPrefs.CONDUIT_OVERALL_FLOOR_MAX -> Color(0xFFFFD700)
            else -> accentCol
          }
        val missionTag = String.format(Locale.US, "M%02d", mission.missionNumber)

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .heightIn(min = if (isSelected) 66.dp else 52.dp)
              .cockpitReticleSurface(
                accent = if (isSelected) accentCol else if (isCompleted) Color(0xFF38BDF8) else Color(0xFF64748B),
                isSelected = isSelected,
                drawCornerTicks = isSelected,
                featherAlpha = if (isSelected) 0.56f else 0.22f,
              )
              .clickable { onSelectMission(mission) }
              .padding(horizontal = 8.dp, vertical = 6.dp)
              .testTag("conduit_mission_row_${mission.missionNumber}"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          key(mission.requiredShipId, spriteRev, customShipRev) {
            Spinning25dShipWithOrbitingFlux(
              shipId = mission.requiredShipId,
              shipSpinDeg = if (isSelected) shipSpinDeg else 0f,
              fluxOrbitRad = if (isSelected) fluxOrbitRad else 0f,
              isCharged = isCompleted,
              isBestShip = false,
              isSelected = isSelected,
              sizeDp = if (isSelected) 40.dp else 30.dp,
            )
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
          ) {
            Text(
              text = "$missionTag • ${mission.title}",
              color = if (isSelected) Color.White else Color(0xFFE2E8F0),
              fontSize = if (isSelected) (if (isTabletDeck) 10.6.sp else 9.8.sp) else (if (isTabletDeck) 9.4.sp else 8.8.sp),
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${mission.requiredShipName} • ${mission.roleTag}",
              color = accentCol.copy(alpha = if (isSelected) 1f else 0.82f),
              fontSize = if (isTabletDeck) 8.4.sp else 7.8.sp,
              fontWeight = FontWeight.SemiBold,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = badgeText,
            color = badgeCol,
            fontSize = if (isTabletDeck) 8.2.sp else 7.6.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.End,
          )
        }
      }
    }
  }
}

@Composable
internal fun GameModesRightCustomBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  publicCustomGames: List<CustomGameConfig>,
  engineCustomGames: List<CustomGameConfig>,
  unlockedPrivateCodes: List<String>,
  currentUserId: String = "",
  callsign: String = "",
  customIsPrivateRoom: Boolean,
  onTogglePrivateRoom: (Boolean) -> Unit,
  generatedRoomCode: String,
  joinRoomCodeDraft: String,
  onJoinRoomCodeDraftChange: (String) -> Unit,
  roomCodeBanner: String?,
  onJoinByRoomCode: () -> Unit,
  customRoomTitleDraft: String = "",
  onCustomRoomTitleDraftChange: (String) -> Unit = {},
  customBaseMode: RankedGameMode,
  onSelectCustomBaseMode: (RankedGameMode) -> Unit,
  customTeamBracket: Int = 5,
  onSelectCustomTeamBracket: (Int) -> Unit = {},
  customDamageTakenScalePct: Int,
  onSelectCustomDamageTakenScalePct: (Int) -> Unit,
  customWeaponFluxCostScalePct: Int,
  onSelectCustomWeaponFluxCostScalePct: (Int) -> Unit,
  customBotCount: Int,
  onSelectCustomBotCount: (Int) -> Unit,
  customBotSkillLevel: Int,
  onSelectCustomBotSkillLevel: (Int) -> Unit,
  customResetMinutes: Int,
  onSelectCustomResetMinutes: (Int) -> Unit,
  customScoreCap: Int,
  onSelectCustomScoreCap: (Int) -> Unit,
  customBulletSizeMult: Float,
  onSelectCustomBulletSizeMult: (Float) -> Unit,
  customSpeedMult: Float,
  onSelectCustomSpeedMult: (Float) -> Unit,
  customDamageMult: Float,
  onSelectCustomDamageMult: (Float) -> Unit,
  customRechargeMult: Float,
  onSelectCustomRechargeMult: (Float) -> Unit,
  customCrateSpawnMult: Float,
  onSelectCustomCrateSpawnMult: (Float) -> Unit,
  customAllowArmadasInFfa: Boolean,
  onToggleAllowArmadasInFfa: (Boolean) -> Unit,
  onJoinCustomInstance: (String) -> Unit,
  onDeleteCustomInstance: (String) -> Unit = {},
  onQuickCreateCustomGame: () -> Unit,
  onOpenSliderWorkbench: (OverwatchCircularPrompt.SliderWorkbench) -> Unit = {},
  onOpenDeleteConfirmPrompt: (OverwatchCircularPrompt.ActionConfirm) -> Unit = {},
  onDismissOverwatchDial: () -> Unit = {},
) {
  val context = LocalContext.current
  val layoutPrefs = remember(context) { context.getSharedPreferences("rift_ui_layout_prefs", Context.MODE_PRIVATE) }
  var rightTab by remember { mutableIntStateOf(0) } // 0 = PUBLIC BROWSER, 1 = CREATE RIFT
  val contentScrollState = rememberScrollState()
  LaunchedEffect(rightTab) {
    contentScrollState.scrollTo(0)
  }
  var hostBroadcastPhysics by remember {
    mutableStateOf(
      layoutPrefs.getBoolean("host_broadcast_custom_physics", RiftViewModel.hostBroadcastCustomPhysics)
    )
  }
  LaunchedEffect(hostBroadcastPhysics) {
    RiftViewModel.hostBroadcastCustomPhysics = hostBroadcastPhysics
  }
  val publicVisibleRooms =
    remember(publicCustomGames, engineCustomGames, unlockedPrivateCodes) {
      val merged = LinkedHashMap<String, CustomGameConfig>()
      engineCustomGames.forEach { merged[it.instanceId] = it }
      publicCustomGames.forEach { merged.putIfAbsent(it.instanceId, it) }
      merged.values.filter { !it.privateRoom || it.roomCode in unlockedPrivateCodes }
    }
  fun formatBotSkillName(level: Int): String =
    when (level.coerceIn(0, 3)) {
      0 -> "CADET"
      1 -> "REGULAR"
      2 -> "VETERAN"
      else -> "ACE"
    }
  val botSkillLabel = formatBotSkillName(customBotSkillLevel)

  Column(
    modifier = Modifier.fillMaxSize().testTag("game_modes_right_custom_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = "CUSTOM RIFTS",
      accent = Color(0xFF00F5D4),
    )

    // Tab Switcher: PUBLIC BROWSER | CREATE RIFT
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 18.dp)
          .height(48.dp)
          .chamferedSciFiPodSurface(
            isRightSide = true,
            primaryBorder = Color(0xFF38BDF8),
            secondaryBorder = Color(0xFF091528),
          )
          .padding(horizontal = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf("PUBLIC BROWSER", "CREATE RIFT").forEachIndexed { idx, label ->
        val sel = rightTab == idx
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .clickable {
                if (rightTab != idx) {
                  rightTab = idx
                  onDismissOverwatchDial()
                }
              }
              .padding(vertical = 4.dp)
              .testTag("custom_right_tab_$idx"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.fillMaxSize()
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = sel,
                  drawCornerTicks = false,
                  featherAlpha = if (sel) 0.44f else 0.14f,
                ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              color = if (sel) Color.White else Color(0xFFCBD5E1),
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

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 18.dp).verticalScroll(contentScrollState),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      if (rightTab == 0) {
        // Browser-Only Join Room by 6-Character Code (Edge-Free Laser Input)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .cockpitLaserInputSurface(Color(0xFF38BDF8))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (joinRoomCodeDraft.isEmpty()) {
              Text(
                text = "6-CHAR ROOM CODE",
                color = Color(0xFF94A3B8),
                fontSize = 9.2.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
              )
            }
            BasicTextField(
              value = joinRoomCodeDraft,
              onValueChange = onJoinRoomCodeDraftChange,
              singleLine = true,
              cursorBrush = SolidColor(Color(0xFF00F5D4)),
              textStyle =
                TextStyle(
                  color = Color.White,
                  fontSize = 9.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                ),
              modifier = Modifier.fillMaxWidth().testTag("custom_join_code_input"),
            )
          }
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .height(48.dp)
                .clickable(enabled = joinRoomCodeDraft.length >= 4) { onJoinByRoomCode() }
                .padding(vertical = 4.dp)
                .testTag("custom_btn_join_code"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.cockpitReticleSurface(
                    accent = Color(0xFF00F5D4),
                    isSelected = joinRoomCodeDraft.length >= 4,
                    drawCornerTicks = joinRoomCodeDraft.length >= 4,
                    featherAlpha = if (joinRoomCodeDraft.length >= 4) 0.44f else 0.18f,
                  )
                  .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
              Text(
                text = "JOIN",
                color = Color.White,
                fontSize = 9.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
        }

        if (!roomCodeBanner.isNullOrBlank()) {
          Text(
            text = roomCodeBanner,
            color = Color(0xFFFACC15),
            fontSize = 9.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
        }

        if (publicVisibleRooms.isEmpty()) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = true,
                  primaryBorder = Color(0xFF38BDF8),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "NO PUBLIC CUSTOM RIFTS LIVE",
              color = Color(0xFFFFD700),
              fontSize = 9.6.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
            Text(
              text = "Switch to CREATE RIFT to launch a custom match or enter a 6-character code above.",
              color = Color(0xFFCBD5E1),
              fontSize = 9.0.sp,
              lineHeight = 12.6.sp,
              fontFamily = FontFamily.SansSerif,
            )
          }
        } else {
          publicVisibleRooms.forEach { room ->
            val isOwnedByCurrentPilot =
              (room.hostUid.isNotBlank() && currentUserId.isNotBlank() && room.hostUid == currentUserId) ||
                (room.hostUid.isBlank() &&
                  callsign.isNotBlank() &&
                  room.hostCallsign.trim().equals(callsign.trim(), ignoreCase = true))
            val teamLabel =
              when (room.baseMode) {
                RankedGameMode.RIFT_SKIRMISH,
                RankedGameMode.RIFT_CONTROL,
                RankedGameMode.SYNDICATE_WARS,
                RankedGameMode.FRACTURE -> " • ${room.teamSizeBracket}V${room.teamSizeBracket}"
                else -> ""
              }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RiftVerticalCard(
                modifier = Modifier.weight(1f),
                title = room.title.uppercase(Locale.US),
                subtitle = "Host ${room.hostCallsign}$teamLabel • ${room.damageTakenScalePct}% DMG • ${room.weaponFluxCostScalePct}% FLUX",
                accent = if (room.privateRoom) Color(0xFFC084FC) else Color(0xFF00F5D4),
                secondaryAccent = Color(0xFFFFD700),
                isRightColumn = true,
                badgeText = if (room.privateRoom) "CODE ${room.roomCode}" else "PUBLIC",
                badgeColor = if (room.privateRoom) Color(0xFFC084FC) else Color(0xFF00F5D4),
                isTabletDeck = isTabletDeck,
                minHeightDp = if (isTabletDeck) 94.dp else 82.dp,
                testTag = "custom_public_room_${room.instanceId}",
                visualContent = { sizeDp ->
                  RankedModeDistinctEmblem(
                    modeIndex = rankedModeEmblemIndex(room.baseMode),
                    sizeDp = (sizeDp * 0.72f).coerceAtLeast(22.dp),
                  )
                },
                onClick = { onJoinCustomInstance(room.instanceId) },
              )
              if (isOwnedByCurrentPilot) {
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .cockpitReticleSurface(
                        accent = Color(0xFFFB7185),
                        isSelected = true,
                        drawCornerTicks = true,
                        featherAlpha = 0.44f,
                      )
                      .clickable {
                        onOpenDeleteConfirmPrompt(
                          OverwatchCircularPrompt.ActionConfirm(
                            kicker = "CUSTOM RIFT",
                            title = "DELETE CUSTOM RIFT?",
                            subtitle = "Remove ${room.title.uppercase(Locale.US)} from Public Browser across all devices?",
                            confirmLabel = "REMOVE ROOM",
                            accentHex = 0xFFFB7185L,
                            onConfirm = { onDeleteCustomInstance(room.instanceId) },
                          )
                        )
                      }
                      .padding(horizontal = 8.dp, vertical = 10.dp)
                      .testTag("custom_delete_room_${room.instanceId}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "DELETE",
                    color = Color(0xFFFDA4AF),
                    fontSize = 9.2.sp,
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
      } else {
        // CREATE RIFT: VISIBILITY, ROOM NAME, BASE MODE, conditional TEAM SIZE, Rules Steppers, Launch CTA
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "VISIBILITY",
              color = Color(0xFF94A3B8),
              fontSize = 9.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              modifier = Modifier.padding(start = 2.dp),
            )
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .heightIn(min = 48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = true,
                    primaryBorder = if (customIsPrivateRoom) Color(0xFFC084FC) else Color(0xFF00F5D4),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable { onTogglePrivateRoom(!customIsPrivateRoom) }
                  .padding(horizontal = 12.dp, vertical = 8.dp)
                  .testTag("custom_toggle_privacy"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (customIsPrivateRoom) "PRIVATE [$generatedRoomCode]" else "PUBLIC ROOM",
                color = if (customIsPrivateRoom) Color(0xFFC084FC) else Color(0xFF00F5D4),
                fontSize = 9.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
              )
            }
          }

          // Optional Custom Room Name Input (>= 48dp, 9.4sp)
          Text(
            text = "ROOM NAME",
            color = Color(0xFF94A3B8),
            fontSize = 9.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 2.dp),
          )
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .cockpitLaserInputSurface(Color(0xFF00F5D4))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (customRoomTitleDraft.isEmpty()) {
              Text(
                text = "OPTIONAL ROOM TITLE",
                color = Color(0xFF94A3B8),
                fontSize = 9.4.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
              )
            }
            BasicTextField(
              value = customRoomTitleDraft,
              onValueChange = { next -> onCustomRoomTitleDraftChange(next.take(32)) },
              singleLine = true,
              cursorBrush = SolidColor(Color(0xFF00F5D4)),
              textStyle =
                TextStyle(
                  color = Color.White,
                  fontSize = 9.4.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                ),
              modifier = Modifier.fillMaxWidth().testTag("custom_room_title_input"),
            )
          }

          val customModeChips = remember {
            listOf(
              RankedGameMode.SECTOR_CONVERGENCE to "FFA",
              RankedGameMode.FLUX_CORE to "FLUX CORE",
              RankedGameMode.RIFT_SKIRMISH to "SKIRMISH",
              RankedGameMode.RIFT_CONTROL to "CONTROL",
              RankedGameMode.STASIS_BREACH to "BREACH",
              RankedGameMode.SYNDICATE_WARS to "SYN WARS",
              RankedGameMode.FRACTURE to "FRACTURE",
            )
          }

          Text(
            text = "BASE MODE",
            color = Color(0xFF94A3B8),
            fontSize = 9.0.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier =
              Modifier.padding(start = 2.dp)
                .clickable {
                  val nextIdx = (customModeChips.indexOfFirst { it.first == customBaseMode } + 1) % customModeChips.size
                  onSelectCustomBaseMode(customModeChips[nextIdx].first)
                }
                .testTag("hub_custom_cycle_base_mode"),
          )

          customModeChips.chunked(3).forEach { rowChips ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              rowChips.forEach { (modeItem, shortLabel) ->
                val isSelectedMode = customBaseMode == modeItem
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .cockpitReticleSurface(
                        accent = if (isSelectedMode) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                        isSelected = isSelectedMode,
                        drawCornerTicks = isSelectedMode,
                        featherAlpha = if (isSelectedMode) 0.46f else 0.16f,
                      )
                      .clickable { onSelectCustomBaseMode(modeItem) }
                      .padding(horizontal = 4.dp, vertical = 6.dp)
                      .testTag("hub_custom_base_mode_${modeItem.name}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = shortLabel,
                    color = if (isSelectedMode) Color(0xFFFFD700) else Color(0xFFE2E8F0),
                    fontSize = 9.2.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    softWrap = false,
                  )
                }
              }
            }
          }

          // Conditional TEAM SIZE Selector Row for team-bracket base modes
          val bracketOptions =
            when (customBaseMode) {
              RankedGameMode.RIFT_SKIRMISH -> listOf(2, 3, 4, 5)
              RankedGameMode.RIFT_CONTROL,
              RankedGameMode.SYNDICATE_WARS,
              RankedGameMode.FRACTURE -> listOf(3, 5, 10)
              else -> emptyList()
            }
          if (bracketOptions.isNotEmpty()) {
            Text(
              text = "TEAM SIZE",
              color = Color(0xFF94A3B8),
              fontSize = 9.0.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              modifier = Modifier.padding(start = 2.dp),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              bracketOptions.forEach { size ->
                val sel = customTeamBracket == size
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .cockpitReticleSurface(
                        accent = if (sel) Color(0xFFFFD700) else Color(0xFF38BDF8),
                        isSelected = sel,
                        drawCornerTicks = sel,
                        featherAlpha = if (sel) 0.48f else 0.16f,
                      )
                      .clickable { onSelectCustomTeamBracket(size) }
                      .padding(horizontal = 4.dp, vertical = 6.dp)
                      .testTag("custom_create_bracket_$size"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "${size}V${size}",
                    color = if (sel) Color(0xFFFFD700) else Color(0xFFE2E8F0),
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
        }

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .chamferedSciFiPodSurface(
                isRightSide = true,
                primaryBorder = Color(0xFF38BDF8),
                secondaryBorder = Color(0xFF091528),
              )
              .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          HubCustomFivePercentStepperRow(
            label = "DAMAGE TAKEN",
            valuePct = customDamageTakenScalePct,
            minusTag = "custom_dmg_minus",
            valueTag = "custom_dmg_val",
            plusTag = "custom_dmg_plus",
            onMinus = { onSelectCustomDamageTakenScalePct((customDamageTakenScalePct - 5).coerceIn(0, 100)) },
            onPlus = { onSelectCustomDamageTakenScalePct((customDamageTakenScalePct + 5).coerceIn(0, 100)) },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "custom_dmg_taken",
                  title = "DAMAGE TAKEN",
                  subtitle = "Scales incoming weapon & hazard damage in this Custom Rift (0% = Practice Shield).",
                  currentValue = customDamageTakenScalePct.toFloat(),
                  minValue = 0f,
                  maxValue = 100f,
                  stepSize = 5f,
                  defaultValue = 100f,
                  unitSuffix = "%",
                  accentHex = 0xFF00F5D4L,
                  presets = listOf("0%" to 0f, "50%" to 50f, "75%" to 75f, "100%" to 100f),
                  valueFormatter = { "${snapCustomFivePercentScale(it.roundToInt())}%" },
                  onValueChange = { onSelectCustomDamageTakenScalePct(snapCustomFivePercentScale(it.roundToInt())) },
                )
              )
            },
          )
          HubCustomFivePercentStepperRow(
            label = "WEAPON FLUX COST",
            valuePct = customWeaponFluxCostScalePct,
            minusTag = "custom_flux_minus",
            valueTag = "custom_flux_val",
            plusTag = "custom_flux_plus",
            onMinus = { onSelectCustomWeaponFluxCostScalePct((customWeaponFluxCostScalePct - 5).coerceIn(0, 100)) },
            onPlus = { onSelectCustomWeaponFluxCostScalePct((customWeaponFluxCostScalePct + 5).coerceIn(0, 100)) },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "custom_flux_cost",
                  title = "WEAPON FLUX COST",
                  subtitle = "Scales Flux energy drained per weapon shot (0% = Unlimited Firing).",
                  currentValue = customWeaponFluxCostScalePct.toFloat(),
                  minValue = 0f,
                  maxValue = 100f,
                  stepSize = 5f,
                  defaultValue = 100f,
                  unitSuffix = "%",
                  accentHex = 0xFF38BDF8L,
                  presets = listOf("0%" to 0f, "50%" to 50f, "75%" to 75f, "100%" to 100f),
                  valueFormatter = { "${snapCustomFivePercentScale(it.roundToInt())}%" },
                  onValueChange = { onSelectCustomWeaponFluxCostScalePct(snapCustomFivePercentScale(it.roundToInt())) },
                )
              )
            },
          )
        }

        HelmStepperControlRow(
          label = "BOT COUNT",
          valueText = "$customBotCount",
          onMinus = { onSelectCustomBotCount((customBotCount - 1).coerceIn(0, 19)) },
          onPlus = { onSelectCustomBotCount((customBotCount + 1).coerceIn(0, 19)) },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_bot_count",
                title = "BOT COUNT",
                subtitle = "Number of AI wingmen & rival bots active inside this Custom Rift.",
                currentValue = customBotCount.toFloat(),
                minValue = 0f,
                maxValue = 19f,
                stepSize = 1f,
                defaultValue = 9f,
                accentHex = 0xFF00F5D4L,
                presets = listOf("0" to 0f, "5" to 5f, "9" to 9f, "19" to 19f),
                valueFormatter = { "${it.roundToInt()} BOTS" },
                onValueChange = { onSelectCustomBotCount(it.roundToInt().coerceIn(0, 19)) },
              )
            )
          },
        )
        HelmStepperControlRow(
          label = "BOT SKILL",
          valueText = botSkillLabel,
          onMinus = { onSelectCustomBotSkillLevel((customBotSkillLevel - 1).coerceIn(0, 3)) },
          onPlus = { onSelectCustomBotSkillLevel((customBotSkillLevel + 1).coerceIn(0, 3)) },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_bot_skill",
                title = "BOT SKILL",
                subtitle = "AI pilot aim prediction, evasion timing, and Supply Crate priority.",
                currentValue = customBotSkillLevel.coerceIn(0, 3).toFloat(),
                minValue = 0f,
                maxValue = 3f,
                stepSize = 1f,
                defaultValue = 1f,
                accentHex = 0xFFFFD700L,
                presets = listOf("CADET" to 0f, "REGULAR" to 1f, "VETERAN" to 2f, "ACE" to 3f),
                valueFormatter = { formatBotSkillName(it.roundToInt()) },
                onValueChange = { onSelectCustomBotSkillLevel(it.roundToInt().coerceIn(0, 3)) },
              )
            )
          },
        )
        HelmStepperControlRow(
          label = "TIME LIMIT",
          valueText = "${customResetMinutes}M",
          onMinus = { onSelectCustomResetMinutes((customResetMinutes - 5).coerceIn(5, 60)) },
          onPlus = { onSelectCustomResetMinutes((customResetMinutes + 5).coerceIn(5, 60)) },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_time_limit",
                title = "TIME LIMIT",
                subtitle = "Match cycle duration in minutes before sector reset.",
                currentValue = customResetMinutes.toFloat(),
                minValue = 5f,
                maxValue = 60f,
                stepSize = 5f,
                defaultValue = 15f,
                unitSuffix = "M",
                accentHex = 0xFF38BDF8L,
                presets = listOf("10M" to 10f, "15M" to 15f, "30M" to 30f, "60M" to 60f),
                valueFormatter = { "${((it / 5f).roundToInt() * 5).coerceIn(5, 60)} MIN" },
                onValueChange = { onSelectCustomResetMinutes(((it / 5f).roundToInt() * 5).coerceIn(5, 60)) },
              )
            )
          },
        )
        HelmStepperControlRow(
          label = "SCORE CAP",
          valueText = "$customScoreCap",
          onMinus = { onSelectCustomScoreCap((customScoreCap - 5).coerceIn(10, 200)) },
          onPlus = { onSelectCustomScoreCap((customScoreCap + 5).coerceIn(10, 200)) },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_score_cap",
                title = "SCORE CAP",
                subtitle = "Target victory score before the Custom Rift concludes.",
                currentValue = customScoreCap.toFloat(),
                minValue = 10f,
                maxValue = 200f,
                stepSize = 5f,
                defaultValue = 50f,
                accentHex = 0xFFFACC15L,
                presets = listOf("25" to 25f, "50" to 50f, "100" to 100f, "200" to 200f),
                valueFormatter = { "${((it / 5f).roundToInt() * 5).coerceIn(10, 200)} PTS" },
                onValueChange = { onSelectCustomScoreCap(((it / 5f).roundToInt() * 5).coerceIn(10, 200)) },
              )
            )
          },
        )
        HelmStepperControlRow(
          label = "BULLET SCALE",
          valueText = String.format(Locale.US, "%.2fx", customBulletSizeMult),
          onMinus = { onSelectCustomBulletSizeMult((customBulletSizeMult - 0.15f).coerceIn(0.70f, 1.75f)) },
          onPlus = { onSelectCustomBulletSizeMult((customBulletSizeMult + 0.15f).coerceIn(0.70f, 1.75f)) },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_bullet_scale",
                title = "BULLET SCALE",
                subtitle = "Visual and collision radius multiplier for primary bolts.",
                currentValue = customBulletSizeMult,
                minValue = 0.70f,
                maxValue = 1.75f,
                stepSize = 0.05f,
                defaultValue = 1.00f,
                unitSuffix = "x",
                accentHex = 0xFF00F5D4L,
                presets = listOf("0.85x" to 0.85f, "1.0x" to 1.00f, "1.25x" to 1.25f, "1.5x" to 1.50f),
                valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                onValueChange = { onSelectCustomBulletSizeMult(it.coerceIn(0.70f, 1.75f)) },
              )
            )
          },
        )
        HelmStepperControlRow(
          label = "SHIP SPEED",
          valueText = String.format(Locale.US, "%.2fx", customSpeedMult),
          onMinus = {
            val next = (((customSpeedMult - 0.25f) * 100f).roundToInt() / 100f).coerceIn(0.75f, 1.75f)
            onSelectCustomSpeedMult(next)
          },
          onPlus = {
            val next = (((customSpeedMult + 0.25f) * 100f).roundToInt() / 100f).coerceIn(0.75f, 1.75f)
            onSelectCustomSpeedMult(next)
          },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_ship_speed",
                title = "SHIP SPEED",
                subtitle = "Global top speed and thrust multiplier for all hulls.",
                currentValue = customSpeedMult,
                minValue = 0.75f,
                maxValue = 1.75f,
                stepSize = 0.05f,
                defaultValue = 1.00f,
                unitSuffix = "x",
                accentHex = 0xFF38BDF8L,
                presets = listOf("0.75x" to 0.75f, "1.0x" to 1.00f, "1.25x" to 1.25f, "1.5x" to 1.50f),
                valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                onValueChange = { onSelectCustomSpeedMult(it.coerceIn(0.75f, 1.75f)) },
              )
            )
          },
        )
        HelmStepperControlRow(
          label = "WEAPON DAMAGE",
          valueText = String.format(Locale.US, "%.2fx", customDamageMult),
          onMinus = {
            val next = (((customDamageMult - 0.25f) * 100f).roundToInt() / 100f).coerceIn(0.50f, 2.00f)
            onSelectCustomDamageMult(next)
          },
          onPlus = {
            val next = (((customDamageMult + 0.25f) * 100f).roundToInt() / 100f).coerceIn(0.50f, 2.00f)
            onSelectCustomDamageMult(next)
          },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_weapon_dmg",
                title = "WEAPON DAMAGE",
                subtitle = "Outgoing weapon damage multiplier across all ship classes.",
                currentValue = customDamageMult,
                minValue = 0.50f,
                maxValue = 2.00f,
                stepSize = 0.05f,
                defaultValue = 1.00f,
                unitSuffix = "x",
                accentHex = 0xFFFB7185L,
                presets = listOf("0.75x" to 0.75f, "1.0x" to 1.00f, "1.5x" to 1.50f, "2.0x" to 2.00f),
                valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                onValueChange = { onSelectCustomDamageMult(it.coerceIn(0.50f, 2.00f)) },
              )
            )
          },
        )
        HelmStepperControlRow(
          label = "FLUX REGEN",
          valueText = String.format(Locale.US, "%.2fx", customRechargeMult),
          onMinus = {
            val next = (((customRechargeMult - 0.25f) * 100f).roundToInt() / 100f).coerceIn(0.75f, 2.00f)
            onSelectCustomRechargeMult(next)
          },
          onPlus = {
            val next = (((customRechargeMult + 0.25f) * 100f).roundToInt() / 100f).coerceIn(0.75f, 2.00f)
            onSelectCustomRechargeMult(next)
          },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_flux_regen",
                title = "FLUX REGEN",
                subtitle = "Passive Flux ring recharge rate multiplier.",
                currentValue = customRechargeMult,
                minValue = 0.75f,
                maxValue = 2.00f,
                stepSize = 0.05f,
                defaultValue = 1.00f,
                unitSuffix = "x",
                accentHex = 0xFF00F5D4L,
                presets = listOf("0.75x" to 0.75f, "1.0x" to 1.00f, "1.5x" to 1.50f, "2.0x" to 2.00f),
                valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                onValueChange = { onSelectCustomRechargeMult(it.coerceIn(0.75f, 2.00f)) },
              )
            )
          },
        )
        HelmStepperControlRow(
          label = "SUPPLY POD RATE",
          valueText = String.format(Locale.US, "%.2fx", customCrateSpawnMult),
          onMinus = {
            val next = (((customCrateSpawnMult - 0.50f) * 100f).roundToInt() / 100f).coerceIn(0.50f, 2.50f)
            onSelectCustomCrateSpawnMult(next)
          },
          onPlus = {
            val next = (((customCrateSpawnMult + 0.50f) * 100f).roundToInt() / 100f).coerceIn(0.50f, 2.50f)
            onSelectCustomCrateSpawnMult(next)
          },
          onTapRow = {
            onOpenSliderWorkbench(
              OverwatchCircularPrompt.SliderWorkbench(
                key = "custom_supply_pods",
                title = "SUPPLY POD RATE",
                subtitle = "Spawn density multiplier for green tactical Supply Crates.",
                currentValue = customCrateSpawnMult,
                minValue = 0.50f,
                maxValue = 2.50f,
                stepSize = 0.10f,
                defaultValue = 1.00f,
                unitSuffix = "x",
                accentHex = 0xFF34D399L,
                presets = listOf("0.5x" to 0.50f, "1.0x" to 1.00f, "1.5x" to 1.50f, "2.5x" to 2.50f),
                valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                onValueChange = { onSelectCustomCrateSpawnMult(it.coerceIn(0.50f, 2.50f)) },
              )
            )
          },
        )
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .chamferedSciFiPodSurface(
                isRightSide = true,
                primaryBorder = if (customAllowArmadasInFfa) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                secondaryBorder = Color(0xFF091528),
              )
              .clickable { onToggleAllowArmadasInFfa(!customAllowArmadasInFfa) }
              .padding(horizontal = 8.dp)
              .testTag("custom_toggle_allow_squadrons_ffa"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "ALLOW SQUADRONS IN FFA",
            color = Color(0xFFE2E8F0),
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 6.dp),
          )
          Text(
            text = if (customAllowArmadasInFfa) "ON" else "OFF",
            color = if (customAllowArmadasInFfa) Color(0xFF00F5D4) else Color(0xFFFB7185),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }

        // Host Broadcast Physics Toggle inside CREATE RIFT
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .chamferedSciFiPodSurface(
                isRightSide = true,
                primaryBorder = if (hostBroadcastPhysics) Color(0xFFFFD700) else Color(0xFF38BDF8),
                secondaryBorder = Color(0xFF091528),
              )
              .clickable {
                val next = !hostBroadcastPhysics
                hostBroadcastPhysics = next
                RiftViewModel.hostBroadcastCustomPhysics = next
                layoutPrefs.edit().putBoolean("host_broadcast_custom_physics", next).apply()
              }
              .padding(horizontal = 8.dp)
              .testTag("custom_toggle_host_broadcast_physics"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "HOST BROADCAST PHYSICS",
            color = Color(0xFFE2E8F0),
            fontSize = 9.2.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 6.dp),
          )
          Text(
            text = if (hostBroadcastPhysics) "LIVE" else "LOCAL",
            color = if (hostBroadcastPhysics) Color(0xFFFFD700) else Color(0xFF94A3B8),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
          )
        }

        Box(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .clickable {
                RiftViewModel.hostBroadcastCustomPhysics = hostBroadcastPhysics
                onQuickCreateCustomGame()
              }
              .padding(vertical = 4.dp)
              .testTag("hub_btn_quick_create_custom"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = true,
                  drawCornerTicks = true,
                  featherAlpha = 0.54f,
                )
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "CREATE RIFT >>",
              color = Color.White,
              fontSize = 10.2.sp,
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
internal fun HubCustomFivePercentStepperRow(
  label: String,
  valuePct: Int,
  minusTag: String,
  valueTag: String,
  plusTag: String,
  onMinus: () -> Unit,
  onPlus: () -> Unit,
  onTapRow: (() -> Unit)? = null,
) {
  val snapped = snapCustomFivePercentScale(valuePct)
  val fillFrac = (snapped / 100f).coerceIn(0.04f, 1f)
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .let { base -> if (onTapRow != null) base.clickable { onTapRow() } else base },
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
        fontSize = 9.4.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Canvas(modifier = Modifier.fillMaxWidth(0.78f).height(2.5.dp)) {
        val cy = size.height * 0.5f
        val fillX = (size.width * fillFrac).coerceIn(3f, size.width)
        drawLine(
          color = Color(0xFF38BDF8).copy(alpha = 0.22f),
          start = Offset(0f, cy),
          end = Offset(size.width, cy),
          strokeWidth = 1.2.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          brush = Brush.horizontalGradient(listOf(Color(0xFF00F5D4), Color(0xFFFFD700))),
          start = Offset(0f, cy),
          end = Offset(fillX, cy),
          strokeWidth = 2.0.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(enabled = snapped > 0) { onMinus() }
            .testTag(minusTag),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "<",
          color = if (snapped > 0) Color(0xFF00F5D4) else Color(0xFF475569),
          fontSize = 12.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
        )
      }
      Text(
        text = "$snapped%",
        color = if (snapped == 100) Color(0xFFE2E8F0) else Color(0xFFFFD700),
        fontSize = 10.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        modifier =
          Modifier.width(38.dp)
            .let { mod -> if (onTapRow != null) mod.clickable { onTapRow() } else mod }
            .testTag(valueTag),
        textAlign = TextAlign.Center,
      )
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(enabled = snapped < 100) { onPlus() }
            .testTag(plusTag),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = ">",
          color = if (snapped < 100) Color(0xFF00F5D4) else Color(0xFF475569),
          fontSize = 12.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
        )
      }
    }
  }
}

@Composable
internal fun HelmLeftSystemsBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  sfxEnabled: Boolean,
  musicEnabled: Boolean,
  musicBpm: Int,
  musicVolume: Float,
  sfxVolume: Float,
  cameraZoom: Float,
  playfieldTextScale: Float,
  onToggleSfx: (Boolean) -> Unit,
  onToggleMusic: (Boolean) -> Unit,
  onChangeMusicBpm: (Int) -> Unit,
  onChangeMusicVolume: (Float) -> Unit,
  onChangeSfxVolume: (Float) -> Unit,
  onChangeCameraZoom: (Float) -> Unit,
  onChangePlayfieldTextScale: (Float) -> Unit,
  onOpenChangelogModal: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onOpenAudioSynthForge: () -> Unit = {},
  @Suppress("UNUSED_PARAMETER") onOpenStarForge: () -> Unit = {},
  onStartTutorial: () -> Unit,
  isNetworkOnline: Boolean,
  isGoogleAuthenticated: Boolean,
  cloudSyncHealth: CloudSyncHealth,
  updateStatusLabel: String,
  hasUpdateAvailable: Boolean,
  onCheckOrApplyUpdate: () -> Unit,
  onOpenSwitchAccountPrompt: () -> Unit,
  onBackToHub: () -> Unit,
  onEnterHudDragArenaMode: () -> Unit = {},
  onOpenSliderWorkbench: (OverwatchCircularPrompt.SliderWorkbench) -> Unit = {},
  onDismissSliderWorkbench: () -> Unit = {},
) {
  val context = LocalContext.current
  val localPrefs = remember(context) { LocalPilotPrefs(context) }
  var activeSubTab by remember { mutableIntStateOf(0) } // 0 = CONTROLS, 1 = AUDIO, 2 = SYSTEM
  var touchFloating by remember { mutableStateOf(RiftCalibrationState.touchFloatingJoystick) }
  var swapControls by remember { mutableStateOf(RiftCalibrationState.swapLeftRightControls) }
  var touchDeadzone by remember { mutableStateOf(RiftCalibrationState.touchJoystickDeadzone) }
  var touchSens by remember { mutableStateOf(RiftCalibrationState.touchJoystickSensitivity) }
  var gpDeadLeft by remember { mutableStateOf(RiftCalibrationState.gamepadDeadzoneLeft) }
  var gpDeadRight by remember { mutableStateOf(RiftCalibrationState.gamepadDeadzoneRight) }
  var gpSens by remember { mutableStateOf(RiftCalibrationState.gamepadStickSensitivity) }
  var minimapScale by remember { mutableStateOf(RiftCalibrationState.bottomConsoleScale) }
  var minimapHidden by remember { mutableStateOf(RiftCalibrationState.minimapHidden) }
  var showShipFluxRing by remember { mutableStateOf(RiftCalibrationState.showShipFluxRing) }
  var showScreenEdgeFluxGlow by remember { mutableStateOf(RiftCalibrationState.showScreenEdgeFluxGlow) }
  var targetAssistEnabled by remember { mutableStateOf(RiftCalibrationState.targetAssistEnabled) }
  var aliveSpectateSec by remember { mutableStateOf(RiftCalibrationState.aliveTeamSpectateDurationSec) }
  var leftStickScale by remember { mutableStateOf(RiftCalibrationState.leftStickScale) }
  var hudBtnScale by remember { mutableStateOf(RiftCalibrationState.combatArcScale) }
  var hudIdleOpacity by remember { mutableStateOf(RiftCalibrationState.gamepadIdleTouchOpacity) }
  var graphicsTier by remember { mutableIntStateOf(RiftCalibrationState.graphicsQualityTier) }
  var preferMaxHz by remember { mutableStateOf(RiftCalibrationState.preferMaxRefreshRate) }
  var isLowGraphics by remember { mutableStateOf(localPrefs.isLowGraphicsMode()) }
  var bgBrightness by remember { mutableStateOf(RiftCalibrationState.backgroundBrightness) }
  val shipArtPrefs = remember(context) { context.getSharedPreferences("rift_ui_layout_prefs", Context.MODE_PRIVATE) }
  var activeShipArtSet by remember {
    mutableIntStateOf(
      shipArtPrefs.getInt(RiftSpriteBaker.PREF_ACTIVE_SHIP_ART_SET, RiftSpriteBaker.activeShipArtSet).coerceIn(1, 3),
    )
  }
  val capturingSlot = RiftCalibrationState.capturingActionSlot
  val hostView = LocalView.current
  var synthPromptDraft by remember { mutableStateOf("") }
  var sfxPromptDraft by remember { mutableStateOf("") }
  var synthStatusNotice by remember { mutableStateOf<String?>(null) }
  val activeSynth = RiftSoundSynthesizer.activeInstance
  val activeTrackIdx = RiftSoundSynthesizer.activeTrackSlotIndex.coerceIn(0, 2)
  val activeMusicArchetype = activeSynth?.currentMusicRecipe?.archetype ?: MusicSynthArchetype.DARK_SYNTHWAVE

  LaunchedEffect(capturingSlot) {
    if (capturingSlot != null) {
      fun findArenaView(view: android.view.View): com.example.engine.RiftArenaView? {
        if (view is com.example.engine.RiftArenaView) return view
        if (view is android.view.ViewGroup) {
          for (i in 0 until view.childCount) {
            findArenaView(view.getChildAt(i))?.let { return it }
          }
        }
        return null
      }
      findArenaView(hostView.rootView)?.requestFocus()
    }
  }
  LaunchedEffect(activeSubTab) {
    if (activeSubTab != 0) {
      RiftCalibrationState.cancelControllerCapture()
    }
  }
  DisposableEffect(Unit) {
    onDispose { RiftCalibrationState.cancelControllerCapture() }
  }
  BackHandler(enabled = capturingSlot != null) {
    RiftCalibrationState.cancelControllerCapture()
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .onPreviewKeyEvent { keyEvent ->
          if (RiftCalibrationState.capturingActionSlot == null) return@onPreviewKeyEvent false
          val nativeEvent = keyEvent.nativeKeyEvent
          val keyCode = nativeEvent.keyCode
          val src = nativeEvent.source
          val isGamepadSrc =
            (src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
              (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
              (src and InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD
          val isDpadKey = keyCode in KeyEvent.KEYCODE_DPAD_UP..KeyEvent.KEYCODE_DPAD_RIGHT
          val isControllerButton = isGamepadSrc || KeyEvent.isGamepadButton(keyCode) || isDpadKey
          if (!isControllerButton || keyCode == KeyEvent.KEYCODE_BACK) {
            return@onPreviewKeyEvent false
          }
          if (nativeEvent.action == KeyEvent.ACTION_DOWN && nativeEvent.repeatCount == 0) {
            if (RiftCalibrationState.commitCapturedControllerBinding(keyCode, context)) {
              activeSynth?.playPrize()
            }
          }
          true
        }
        .testTag("helm_left_systems_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = false,
      isTabletDeck = isTabletDeck,
      sectionTitle = "HELM SYSTEMS",
      accent = Color(0xFF00F5D4),
      trailingLabel = "PATCH LOG",
      trailingTag = "helm_open_changelog",
      onTrailingClick = onOpenChangelogModal,
      onBackToHub = onBackToHub,
    )

    // 3 Split Sub-Tabs: CONTROLS | AUDIO | SYSTEM
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(end = 18.dp)
          .height(48.dp)
          .chamferedSciFiPodSurface(
            isRightSide = false,
            primaryBorder = Color(0xFF38BDF8),
            secondaryBorder = Color(0xFF091528),
          )
          .padding(horizontal = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf("CONTROLS", "AUDIO", "SYSTEM").forEachIndexed { idx, label ->
        val sel = activeSubTab == idx
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .clickable {
                if (activeSubTab != idx) {
                  onDismissSliderWorkbench()
                  activeSubTab = idx
                }
              }
              .padding(vertical = 5.dp)
              .testTag("helm_systems_tab_$idx"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.fillMaxSize()
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = sel,
                  drawCornerTicks = false,
                  featherAlpha = if (sel) 0.44f else 0.14f,
                ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              color = if (sel) Color.White else Color(0xFF94A3B8),
              fontSize = 9.6.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }
        }
      }
    }

    val tabScrollState = rememberScrollState()
    LaunchedEffect(activeSubTab) { tabScrollState.scrollTo(0) }

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(end = 18.dp).verticalScroll(tabScrollState),
      verticalArrangement = Arrangement.spacedBy(wingStackGap),
    ) {
      when (activeSubTab) {
        0 -> {
          // CONTROLS: Grouped into TOUCH FLIGHT, HUD LAYOUT & SIZING, GAMEPAD & REMAPPING
          Text(
            text = "TOUCH FLIGHT",
            color = Color(0xFF00F5D4),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 2.dp, top = 2.dp),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = Color(0xFF00F5D4),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable {
                    val next = !touchFloating
                    touchFloating = next
                    RiftCalibrationState.touchFloatingJoystick = next
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_toggle_stick_mode"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (touchFloating) "STICK: FLOATING" else "STICK: FIXED",
                color = Color(0xFF00F5D4),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = if (swapControls) Color(0xFFFACC15) else Color(0xFF38BDF8),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable {
                    val next = !swapControls
                    swapControls = next
                    RiftCalibrationState.swapLeftRightControls = next
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_toggle_swap_controls"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (swapControls) "SWAP L/R: ON" else "SWAP L/R: OFF",
                color = if (swapControls) Color(0xFFFACC15) else Color(0xFF38BDF8),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          HelmStepperControlRow(
            label = "TOUCH DEADZONE",
            valueText = "${(touchDeadzone * 100f).roundToInt()}%",
            onMinus = {
              val v = (touchDeadzone - 0.02f).coerceIn(0.02f, 0.30f)
              touchDeadzone = v
              RiftCalibrationState.touchJoystickDeadzone = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onPlus = {
              val v = (touchDeadzone + 0.02f).coerceIn(0.02f, 0.30f)
              touchDeadzone = v
              RiftCalibrationState.touchJoystickDeadzone = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_touch_deadzone",
                  title = "TOUCH DEADZONE",
                  subtitle = "Inner radial deadzone before touch thrust engages.",
                  currentValue = touchDeadzone,
                  minValue = 0.02f,
                  maxValue = 0.30f,
                  stepSize = 0.01f,
                  defaultValue = 0.08f,
                  unitSuffix = "%",
                  accentHex = 0xFF00F5D4L,
                  presets = listOf("4%" to 0.04f, "8%" to 0.08f, "14%" to 0.14f, "22%" to 0.22f),
                  valueFormatter = { "${(it * 100f).roundToInt()}%" },
                  onValueChange = {
                    val v = it.coerceIn(0.02f, 0.30f)
                    touchDeadzone = v
                    RiftCalibrationState.touchJoystickDeadzone = v
                    RiftCalibrationState.savePersistedLayout(context)
                  },
                )
              )
            },
          )

          HelmStepperControlRow(
            label = "TOUCH STICK SENS",
            valueText = String.format(Locale.US, "%.2fx", touchSens),
            onMinus = {
              val v = (touchSens - 0.10f).coerceIn(0.60f, 1.80f)
              touchSens = v
              RiftCalibrationState.touchJoystickSensitivity = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onPlus = {
              val v = (touchSens + 0.10f).coerceIn(0.60f, 1.80f)
              touchSens = v
              RiftCalibrationState.touchJoystickSensitivity = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_touch_sens",
                  title = "TOUCH STICK SENS",
                  subtitle = "Response curve multiplier for virtual twin-stick deflection.",
                  currentValue = touchSens,
                  minValue = 0.60f,
                  maxValue = 1.80f,
                  stepSize = 0.05f,
                  defaultValue = 1.00f,
                  unitSuffix = "x",
                  accentHex = 0xFF38BDF8L,
                  presets = listOf("0.8x" to 0.80f, "1.0x" to 1.00f, "1.25x" to 1.25f, "1.5x" to 1.50f),
                  valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                  onValueChange = {
                    val v = it.coerceIn(0.60f, 1.80f)
                    touchSens = v
                    RiftCalibrationState.touchJoystickSensitivity = v
                    RiftCalibrationState.savePersistedLayout(context)
                  },
                )
              )
            },
          )

          Text(
            text = "HUD LAYOUT & SIZING",
            color = Color(0xFF38BDF8),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 2.dp, top = 4.dp),
          )

          Box(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .cockpitReticleSurface(
                  accent = Color(0xFF00F5D4),
                  isSelected = true,
                  drawCornerTicks = true,
                  featherAlpha = 0.44f,
                )
                .clickable { onEnterHudDragArenaMode() }
                .padding(horizontal = 10.dp)
                .testTag("helm_btn_reposition_hud"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "REPOSITION ARENA HUD >>",
              color = Color.White,
              fontSize = 9.6.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }

          val showBottomFluxBar = RiftCalibrationState.showBottomFluxBar
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier =
                Modifier.weight(0.44f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = if (minimapHidden) Color(0xFFFACC15) else Color(0xFF00F5D4),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable {
                    val next = !minimapHidden
                    minimapHidden = next
                    RiftCalibrationState.minimapHidden = next
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_toggle_minimap_hidden"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (minimapHidden) "MINIMAP: HIDE" else "MINIMAP: ON",
                color = if (minimapHidden) Color(0xFFFACC15) else Color(0xFF00F5D4),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Box(
              modifier =
                Modifier.weight(0.56f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = if (showBottomFluxBar) Color(0xFF00F5D4) else Color(0xFF475569),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable {
                    RiftCalibrationState.showBottomFluxBar = !RiftCalibrationState.showBottomFluxBar
                    RiftCalibrationState.calibrationRevision++
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_toggle_bottom_flux_bar"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (showBottomFluxBar) "BOTTOM FLUX BAR: ON" else "BOTTOM FLUX BAR: OFF",
                color = if (showBottomFluxBar) Color(0xFF00F5D4) else Color(0xFF94A3B8),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = if (showShipFluxRing) Color(0xFF00F5D4) else Color(0xFF38BDF8),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable {
                    val next = !showShipFluxRing
                    showShipFluxRing = next
                    RiftCalibrationState.showShipFluxRing = next
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_toggle_ship_flux_ring"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (showShipFluxRing) "SHIP FLUX RING: ON" else "SHIP FLUX RING: OFF",
                color = if (showShipFluxRing) Color(0xFF00F5D4) else Color(0xFF94A3B8),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = if (showScreenEdgeFluxGlow) Color(0xFF10B981) else Color(0xFF38BDF8),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable {
                    val next = !showScreenEdgeFluxGlow
                    showScreenEdgeFluxGlow = next
                    RiftCalibrationState.showScreenEdgeFluxGlow = next
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_toggle_screen_edge_flux_glow"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (showScreenEdgeFluxGlow) "EDGE FLUX GLOW: ON" else "EDGE FLUX GLOW: OFF",
                color = if (showScreenEdgeFluxGlow) Color(0xFF10B981) else Color(0xFF94A3B8),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Box(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .chamferedSciFiPodSurface(
                  isRightSide = false,
                  primaryBorder = if (targetAssistEnabled) Color(0xFF00F5D4) else Color(0xFF475569),
                  secondaryBorder = Color(0xFF091528),
                )
                .clickable {
                  val next = !targetAssistEnabled
                  targetAssistEnabled = next
                  RiftCalibrationState.setTargetAssistEnabled(next, context)
                }
                .padding(horizontal = 8.dp)
                .testTag("helm_target_assist_toggle"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (targetAssistEnabled) "TARGET ASSIST: ON" else "TARGET ASSIST: OFF",
              color = if (targetAssistEnabled) Color(0xFF00F5D4) else Color(0xFF94A3B8),
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Box(modifier = Modifier.fillMaxWidth().testTag("helm_alive_spectate_duration")) {
            HelmStepperControlRow(
              label = "TEAM SPECTATE (ALIVE)",
              valueText = "${aliveSpectateSec.roundToInt()}s",
              onMinus = {
                val v = (aliveSpectateSec.roundToInt() - 1).coerceIn(1, 15).toFloat()
                aliveSpectateSec = v
                RiftCalibrationState.aliveTeamSpectateDurationSec = v
                RiftCalibrationState.savePersistedLayout(context)
              },
              onPlus = {
                val v = (aliveSpectateSec.roundToInt() + 1).coerceIn(1, 15).toFloat()
                aliveSpectateSec = v
                RiftCalibrationState.aliveTeamSpectateDurationSec = v
                RiftCalibrationState.savePersistedLayout(context)
              },
              onTapRow = {
                onOpenSliderWorkbench(
                  OverwatchCircularPrompt.SliderWorkbench(
                    key = "helm_alive_spectate_duration",
                    title = "TEAM SPECTATE (ALIVE)",
                    subtitle = "How long clicking a Squadron Flux pill spectates a teammate while your ship is alive.",
                    currentValue = aliveSpectateSec,
                    minValue = 1.0f,
                    maxValue = 15.0f,
                    stepSize = 1.0f,
                    defaultValue = 5.0f,
                    unitSuffix = "s",
                    accentHex = 0xFF00F5D4L,
                    presets = listOf("3s" to 3.0f, "5s" to 5.0f, "10s" to 10.0f, "15s" to 15.0f),
                    valueFormatter = { "${it.roundToInt()}s" },
                    onValueChange = {
                      val v = it.roundToInt().coerceIn(1, 15).toFloat()
                      aliveSpectateSec = v
                      RiftCalibrationState.aliveTeamSpectateDurationSec = v
                      RiftCalibrationState.savePersistedLayout(context)
                    },
                  )
                )
              },
            )
          }

          Box(modifier = Modifier.fillMaxWidth().testTag("helm_minimap_scale")) {
            HelmStepperControlRow(
              label = "MINIMAP SCALE",
              valueText = if (minimapHidden) "HIDDEN" else String.format(Locale.US, "%.2fx", minimapScale),
              onMinus = {
                val v = (minimapScale - 0.05f).coerceIn(0.50f, 1.40f)
                minimapScale = v
                minimapHidden = false
                RiftCalibrationState.bottomConsoleScale = v
                RiftCalibrationState.minimapHidden = false
                RiftCalibrationState.savePersistedLayout(context)
              },
              onPlus = {
                val v = (minimapScale + 0.05f).coerceIn(0.50f, 1.40f)
                minimapScale = v
                minimapHidden = false
                RiftCalibrationState.bottomConsoleScale = v
                RiftCalibrationState.minimapHidden = false
                RiftCalibrationState.savePersistedLayout(context)
              },
              onTapRow = {
                onOpenSliderWorkbench(
                  OverwatchCircularPrompt.SliderWorkbench(
                    key = "helm_minimap_scale",
                    title = "MINIMAP SCALE",
                    subtitle = "Scales the bottom radar minimap independently from combat buttons.",
                    currentValue = minimapScale,
                    minValue = 0.50f,
                    maxValue = 1.40f,
                    stepSize = 0.05f,
                    defaultValue = 1.00f,
                    unitSuffix = "x",
                    accentHex = 0xFF00F5D4L,
                    presets = listOf("0.55x" to 0.55f, "0.75x" to 0.75f, "1.0x" to 1.00f, "1.25x" to 1.25f),
                    valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                    onValueChange = {
                      val v = it.coerceIn(0.50f, 1.40f)
                      minimapScale = v
                      minimapHidden = false
                      RiftCalibrationState.bottomConsoleScale = v
                      RiftCalibrationState.minimapHidden = false
                      RiftCalibrationState.savePersistedLayout(context)
                    },
                  )
                )
              },
            )
          }

          Box(modifier = Modifier.fillMaxWidth().testTag("helm_left_stick_scale")) {
            HelmStepperControlRow(
              label = "LEFT STICK SCALE",
              valueText = String.format(Locale.US, "%.2fx", leftStickScale),
              onMinus = {
                val v = (leftStickScale - 0.05f).coerceIn(0.70f, 1.40f)
                leftStickScale = v
                RiftCalibrationState.leftStickScale = v
                RiftCalibrationState.savePersistedLayout(context)
              },
              onPlus = {
                val v = (leftStickScale + 0.05f).coerceIn(0.70f, 1.40f)
                leftStickScale = v
                RiftCalibrationState.leftStickScale = v
                RiftCalibrationState.savePersistedLayout(context)
              },
              onTapRow = {
                onOpenSliderWorkbench(
                  OverwatchCircularPrompt.SliderWorkbench(
                    key = "helm_left_stick_scale",
                    title = "LEFT STICK SCALE",
                    subtitle = "Scales the virtual movement joystick ring independently from buttons.",
                    currentValue = leftStickScale,
                    minValue = 0.70f,
                    maxValue = 1.40f,
                    stepSize = 0.05f,
                    defaultValue = 1.00f,
                    unitSuffix = "x",
                    accentHex = 0xFF38BDF8L,
                    presets = listOf("0.85x" to 0.85f, "1.0x" to 1.00f, "1.15x" to 1.15f, "1.30x" to 1.30f),
                    valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                    onValueChange = {
                      val v = it.coerceIn(0.70f, 1.40f)
                      leftStickScale = v
                      RiftCalibrationState.leftStickScale = v
                      RiftCalibrationState.savePersistedLayout(context)
                    },
                  )
                )
              },
            )
          }

          HelmStepperControlRow(
            label = "HUD BUTTON SCALE",
            valueText = String.format(Locale.US, "%.2fx", hudBtnScale),
            onMinus = {
              val v = (hudBtnScale - 0.05f).coerceIn(0.70f, 1.40f)
              hudBtnScale = v
              RiftCalibrationState.combatArcScale = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onPlus = {
              val v = (hudBtnScale + 0.05f).coerceIn(0.70f, 1.40f)
              hudBtnScale = v
              RiftCalibrationState.combatArcScale = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_hud_btn_scale",
                  title = "HUD BUTTON SCALE",
                  subtitle = "Scales combat arc action buttons in live arena flight.",
                  currentValue = hudBtnScale,
                  minValue = 0.70f,
                  maxValue = 1.40f,
                  stepSize = 0.05f,
                  defaultValue = 1.00f,
                  unitSuffix = "x",
                  accentHex = 0xFF00F5D4L,
                  presets = listOf("0.85x" to 0.85f, "1.0x" to 1.00f, "1.15x" to 1.15f, "1.30x" to 1.30f),
                  valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                  onValueChange = {
                    val v = it.coerceIn(0.70f, 1.40f)
                    hudBtnScale = v
                    RiftCalibrationState.combatArcScale = v
                    RiftCalibrationState.savePersistedLayout(context)
                  },
                )
              )
            },
          )

          HelmStepperControlRow(
            label = "HUD OPACITY",
            valueText = "${(hudIdleOpacity * 100f).roundToInt()}%",
            onMinus = {
              val v = (hudIdleOpacity - 0.05f).coerceIn(0.15f, 1.00f)
              hudIdleOpacity = v
              RiftCalibrationState.gamepadIdleTouchOpacity = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onPlus = {
              val v = (hudIdleOpacity + 0.05f).coerceIn(0.15f, 1.00f)
              hudIdleOpacity = v
              RiftCalibrationState.gamepadIdleTouchOpacity = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_hud_opacity",
                  title = "HUD OPACITY",
                  subtitle = "Transparency of on-screen combat HUD rings and controls.",
                  currentValue = hudIdleOpacity,
                  minValue = 0.15f,
                  maxValue = 1.00f,
                  stepSize = 0.05f,
                  defaultValue = 0.28f,
                  unitSuffix = "%",
                  accentHex = 0xFF38BDF8L,
                  presets = listOf("25%" to 0.25f, "50%" to 0.50f, "75%" to 0.75f, "100%" to 1.00f),
                  valueFormatter = { "${(it * 100f).roundToInt()}%" },
                  onValueChange = {
                    val v = it.coerceIn(0.15f, 1.00f)
                    hudIdleOpacity = v
                    RiftCalibrationState.gamepadIdleTouchOpacity = v
                    RiftCalibrationState.savePersistedLayout(context)
                  },
                )
              )
            },
          )

          HelmStepperControlRow(
            label = "HUD TEXT",
            valueText = String.format(Locale.US, "%.2fx", playfieldTextScale),
            onMinus = { onChangePlayfieldTextScale((playfieldTextScale - 0.08f).coerceIn(0.80f, 1.35f)) },
            onPlus = { onChangePlayfieldTextScale((playfieldTextScale + 0.08f).coerceIn(0.80f, 1.35f)) },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_hud_text",
                  title = "HUD TEXT SCALE",
                  subtitle = "Callsign, damage readout, and playfield telemetry text size.",
                  currentValue = playfieldTextScale,
                  minValue = 0.80f,
                  maxValue = 1.35f,
                  stepSize = 0.05f,
                  defaultValue = 1.00f,
                  unitSuffix = "x",
                  accentHex = 0xFF38BDF8L,
                  presets = listOf("0.85x" to 0.85f, "1.0x" to 1.00f, "1.15x" to 1.15f, "1.30x" to 1.30f),
                  valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                  onValueChange = { onChangePlayfieldTextScale(it.coerceIn(0.80f, 1.35f)) },
                )
              )
            },
          )

          Text(
            text = "GAMEPAD & REMAPPING",
            color = Color(0xFFFACC15),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 2.dp, top = 4.dp),
          )

          HelmStepperControlRow(
            label = "PAD L-DEADZONE",
            valueText = "${(gpDeadLeft * 100f).roundToInt()}%",
            onMinus = {
              val v = (gpDeadLeft - 0.02f).coerceIn(0.04f, 0.36f)
              gpDeadLeft = v
              RiftCalibrationState.gamepadDeadzoneLeft = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onPlus = {
              val v = (gpDeadLeft + 0.02f).coerceIn(0.04f, 0.36f)
              gpDeadLeft = v
              RiftCalibrationState.gamepadDeadzoneLeft = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_pad_l_deadzone",
                  title = "PAD L-DEADZONE",
                  subtitle = "Left analog stick drift filter for hardware controllers.",
                  currentValue = gpDeadLeft,
                  minValue = 0.04f,
                  maxValue = 0.36f,
                  stepSize = 0.01f,
                  defaultValue = 0.12f,
                  unitSuffix = "%",
                  accentHex = 0xFF00F5D4L,
                  presets = listOf("8%" to 0.08f, "12%" to 0.12f, "18%" to 0.18f, "26%" to 0.26f),
                  valueFormatter = { "${(it * 100f).roundToInt()}%" },
                  onValueChange = {
                    val v = it.coerceIn(0.04f, 0.36f)
                    gpDeadLeft = v
                    RiftCalibrationState.gamepadDeadzoneLeft = v
                    RiftCalibrationState.savePersistedLayout(context)
                  },
                )
              )
            },
          )

          HelmStepperControlRow(
            label = "PAD R-DEADZONE",
            valueText = "${(gpDeadRight * 100f).roundToInt()}%",
            onMinus = {
              val v = (gpDeadRight - 0.02f).coerceIn(0.04f, 0.36f)
              gpDeadRight = v
              RiftCalibrationState.gamepadDeadzoneRight = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onPlus = {
              val v = (gpDeadRight + 0.02f).coerceIn(0.04f, 0.36f)
              gpDeadRight = v
              RiftCalibrationState.gamepadDeadzoneRight = v
              RiftCalibrationState.savePersistedLayout(context)
            },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_pad_r_deadzone",
                  title = "PAD R-DEADZONE",
                  subtitle = "Right analog aim stick deadzone before firing engages.",
                  currentValue = gpDeadRight,
                  minValue = 0.04f,
                  maxValue = 0.36f,
                  stepSize = 0.01f,
                  defaultValue = 0.18f,
                  unitSuffix = "%",
                  accentHex = 0xFFFACC15L,
                  presets = listOf("10%" to 0.10f, "18%" to 0.18f, "24%" to 0.24f, "30%" to 0.30f),
                  valueFormatter = { "${(it * 100f).roundToInt()}%" },
                  onValueChange = {
                    val v = it.coerceIn(0.04f, 0.36f)
                    gpDeadRight = v
                    RiftCalibrationState.gamepadDeadzoneRight = v
                    RiftCalibrationState.savePersistedLayout(context)
                  },
                )
              )
            },
          )

          Box(modifier = Modifier.fillMaxWidth().testTag("helm_pad_stick_sens")) {
            HelmStepperControlRow(
              label = "PAD STICK SENS",
              valueText = String.format(Locale.US, "%.2fx", gpSens),
              onMinus = {
                val v = (gpSens - 0.05f).coerceIn(0.60f, 1.80f)
                gpSens = v
                RiftCalibrationState.gamepadStickSensitivity = v
                RiftCalibrationState.savePersistedLayout(context)
              },
              onPlus = {
                val v = (gpSens + 0.05f).coerceIn(0.60f, 1.80f)
                gpSens = v
                RiftCalibrationState.gamepadStickSensitivity = v
                RiftCalibrationState.savePersistedLayout(context)
              },
              onTapRow = {
                onOpenSliderWorkbench(
                  OverwatchCircularPrompt.SliderWorkbench(
                    key = "helm_pad_stick_sens",
                    title = "PAD STICK SENS",
                    subtitle = "Analog stick sensitivity curve for hardware controllers.",
                    currentValue = gpSens,
                    minValue = 0.60f,
                    maxValue = 1.80f,
                    stepSize = 0.05f,
                    defaultValue = 1.00f,
                    unitSuffix = "x",
                    accentHex = 0xFFFACC15L,
                    presets = listOf("0.8x" to 0.80f, "1.0x" to 1.00f, "1.25x" to 1.25f, "1.5x" to 1.50f),
                    valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                    onValueChange = {
                      val v = it.coerceIn(0.60f, 1.80f)
                      gpSens = v
                      RiftCalibrationState.gamepadStickSensitivity = v
                      RiftCalibrationState.savePersistedLayout(context)
                    },
                  )
                )
              },
            )
          }

          // Hardware Controller Remapper (Action Slot Bind Grid)
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = false,
                  primaryBorder = Color(0xFF38BDF8),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "GAMEPAD REMAPPING",
                color = Color(0xFF38BDF8),
                fontSize = 9.2.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .testTag("gamepad_reset_defaults_button")
                    .clickable { RiftCalibrationState.resetGamepadBindings(context) }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "RESET DEFAULTS",
                  color = Color(0xFFFACC15),
                  fontSize = 8.8.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }
            val rightStickAutoFire = RiftCalibrationState.gamepadRightStickAutoFire
            val primaryFireLabel = RiftCalibrationState.getBindingLabel(RiftCalibrationState.bindPrimaryFire)
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 48.dp)
                  .testTag("gamepad_right_stick_aim_mode_toggle")
                  .cockpitReticleSurface(
                    accent = if (rightStickAutoFire) Color(0xFFF59E0B) else Color(0xFF00F5D4),
                    isSelected = !rightStickAutoFire,
                    drawCornerTicks = true,
                    featherAlpha = 0.28f,
                  )
                  .clickable {
                    RiftCalibrationState.gamepadRightStickAutoFire = !rightStickAutoFire
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 8.dp, vertical = 7.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "RIGHT STICK AIM",
                color = Color.White,
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              Text(
                text = if (rightStickAutoFire) "AUTO-FIRE" else "AIM ONLY ($primaryFireLabel FIRE)",
                color = if (rightStickAutoFire) Color(0xFFF59E0B) else Color(0xFF00F5D4),
                fontSize = 8.8.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
              )
            }
            LIVE_CONTROLLER_ACTION_SLOTS.forEach { slot ->
              val currentCode = RiftCalibrationState.getBindingForActionSlot(slot.slotId)
              val currentLabel = RiftCalibrationState.getBindingLabel(currentCode)
              val isEditing = capturingSlot == slot.slotId
              val rowAccent = if (isEditing) Color(0xFFFACC15) else slot.accentColor
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .testTag("gamepad_bind_slot_${slot.slotId.lowercase(Locale.US)}")
                    .cockpitReticleSurface(
                      accent = rowAccent,
                      isSelected = isEditing,
                      drawCornerTicks = isEditing,
                      featherAlpha = if (isEditing) 0.44f else 0.20f,
                    )
                    .clickable {
                      if (isEditing) {
                        RiftCalibrationState.cancelControllerCapture()
                      } else {
                        RiftCalibrationState.beginControllerCapture(slot.slotId)
                      }
                    }
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                  ) {
                    Text(
                      text = slot.title,
                      color = if (isEditing) Color(0xFFFACC15) else Color.White,
                      fontSize = 9.2.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = slot.subtitle,
                      color = if (isEditing) Color(0xFF00F5D4) else Color(0xFF94A3B8),
                      fontSize = 7.8.sp,
                      fontFamily = FontFamily.Monospace,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = if (isEditing) "PRESS ANY BUTTON..." else currentLabel,
                    color = if (isEditing) Color(0xFFFACC15) else slot.accentColor,
                    fontSize = if (isEditing) 8.6.sp else 9.2.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
                if (isEditing) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "PRESS BUTTON, TRIGGER, STICK CLICK OR D-PAD",
                      color = Color(0xFF00F5D4),
                      fontSize = 7.6.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                      modifier = Modifier.weight(1f).padding(end = 6.dp),
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Box(
                      modifier =
                        Modifier.minimumInteractiveComponentSize()
                          .heightIn(min = 48.dp)
                          .testTag("gamepad_cancel_capture_button")
                          .cockpitReticleSurface(
                            accent = Color(0xFF00F5D4),
                            isSelected = true,
                            drawCornerTicks = true,
                            featherAlpha = 0.34f,
                          )
                          .clickable { RiftCalibrationState.cancelControllerCapture() }
                          .padding(horizontal = 10.dp, vertical = 4.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = "CANCEL",
                        color = Color(0xFFFACC15),
                        fontSize = 8.8.sp,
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
        1 -> {
          // AUDIO: MASTER AUDIO, 3-TRACK SYNTH DECK, AUDITION COMBAT SFX
          Text(
            text = "MASTER AUDIO",
            color = Color(0xFF00F5D4),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 2.dp, top = 2.dp),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = if (musicEnabled) Color(0xFF00F5D4) else Color(0xFF475569),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable { onToggleMusic(!musicEnabled) }
                  .testTag("helm_toggle_music"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (musicEnabled) "MUSIC: ON" else "MUSIC: OFF",
                color = if (musicEnabled) Color(0xFF00F5D4) else Color(0xFF94A3B8),
                fontSize = 9.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = if (sfxEnabled) Color(0xFF00F5D4) else Color(0xFF475569),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable { onToggleSfx(!sfxEnabled) }
                  .testTag("helm_toggle_sfx"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (sfxEnabled) "SFX: ON" else "SFX: OFF",
                color = if (sfxEnabled) Color(0xFF00F5D4) else Color(0xFF94A3B8),
                fontSize = 9.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
          }

          HelmStepperControlRow(
            label = "MUSIC VOL",
            valueText = "${(musicVolume * 100f).roundToInt()}%",
            onMinus = { onChangeMusicVolume((musicVolume - 0.10f).coerceIn(0f, 1f)) },
            onPlus = { onChangeMusicVolume((musicVolume + 0.10f).coerceIn(0f, 1f)) },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_music_vol",
                  title = "MUSIC VOLUME",
                  subtitle = "Procedural 3-Track synthesizer master mix.",
                  currentValue = musicVolume,
                  minValue = 0f,
                  maxValue = 1f,
                  stepSize = 0.05f,
                  defaultValue = 0.70f,
                  unitSuffix = "%",
                  accentHex = 0xFF00F5D4L,
                  presets = listOf("25%" to 0.25f, "50%" to 0.50f, "75%" to 0.75f, "100%" to 1.00f),
                  valueFormatter = { "${(it * 100f).roundToInt()}%" },
                  onValueChange = { onChangeMusicVolume(it.coerceIn(0f, 1f)) },
                )
              )
            },
          )
          HelmStepperControlRow(
            label = "SFX VOL",
            valueText = "${(sfxVolume * 100f).roundToInt()}%",
            onMinus = { onChangeSfxVolume((sfxVolume - 0.10f).coerceIn(0f, 1f)) },
            onPlus = { onChangeSfxVolume((sfxVolume + 0.10f).coerceIn(0f, 1f)) },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_sfx_vol",
                  title = "SFX VOLUME",
                  subtitle = "Primary weapons, explosions, Repel ripples, and UI chimes.",
                  currentValue = sfxVolume,
                  minValue = 0f,
                  maxValue = 1f,
                  stepSize = 0.05f,
                  defaultValue = 0.85f,
                  unitSuffix = "%",
                  accentHex = 0xFF38BDF8L,
                  presets = listOf("25%" to 0.25f, "50%" to 0.50f, "85%" to 0.85f, "100%" to 1.00f),
                  valueFormatter = { "${(it * 100f).roundToInt()}%" },
                  onValueChange = { onChangeSfxVolume(it.coerceIn(0f, 1f)) },
                )
              )
            },
          )
          HelmStepperControlRow(
            label = "SYNTH BPM",
            valueText = "$musicBpm",
            onMinus = { onChangeMusicBpm((musicBpm - 6).coerceIn(96, 168)) },
            onPlus = { onChangeMusicBpm((musicBpm + 6).coerceIn(96, 168)) },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_synth_bpm",
                  title = "SYNTH BPM",
                  subtitle = "Live tempo clock for the active procedural soundtrack.",
                  currentValue = musicBpm.toFloat(),
                  minValue = 96f,
                  maxValue = 168f,
                  stepSize = 2f,
                  defaultValue = 118f,
                  unitSuffix = " BPM",
                  accentHex = 0xFFFACC15L,
                  presets = listOf("96" to 96f, "118" to 118f, "138" to 138f, "160" to 160f),
                  valueFormatter = { "${it.roundToInt()} BPM" },
                  onValueChange = { onChangeMusicBpm(it.roundToInt().coerceIn(96, 168)) },
                )
              )
            },
          )

          Text(
            text = "3-TRACK SYNTH DECK",
            color = Color(0xFFFFD700),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 2.dp, top = 4.dp),
          )

          // Embedded 3-Track Procedural Music & Weapon SFX Synthesizer Deck
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = false,
                  primaryBorder = Color(0xFFFFD700),
                  secondaryBorder = Color(0xFF00F5D4),
                )
                .padding(9.dp)
                .testTag("helm_procedural_synth_deck"),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            // Track A / Track B / Track C Selector Pills
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              listOf(0 to "TRACK A", 1 to "TRACK B", 2 to "TRACK C").forEach { (slotIdx, slotLabel) ->
                val isTrackSel = activeTrackIdx == slotIdx
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .clickable {
                        val recipe = activeSynth?.selectTrackSlot(slotIdx)
                        if (recipe != null) {
                          onChangeMusicBpm(recipe.bpm.coerceIn(96, 168))
                          synthStatusNotice = "$slotLabel ACTIVE • ${recipe.archetype.label.uppercase(Locale.US)}"
                        }
                      }
                      .padding(vertical = 5.dp)
                      .testTag("helm_synth_track_$slotIdx"),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.fillMaxSize()
                        .cockpitReticleSurface(
                          accent = Color(0xFF00F5D4),
                          isSelected = isTrackSel,
                          drawCornerTicks = isTrackSel,
                          featherAlpha = if (isTrackSel) 0.44f else 0.16f,
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = slotLabel,
                      color = if (isTrackSel) Color.White else Color(0xFF94A3B8),
                      fontSize = 9.2.sp,
                      fontWeight = FontWeight.Black,
                      fontFamily = FontFamily.Monospace,
                    )
                  }
                }
              }
            }

            // 5 MusicSynthArchetype Preset Chips
            MusicSynthArchetype.entries.chunked(2).forEach { pair ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                pair.forEach { arch ->
                  val isArchActive = activeMusicArchetype == arch
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clickable {
                          val recipe = activeSynth?.applyMusicArchetype(arch)
                          if (recipe != null) {
                            onChangeMusicBpm(recipe.bpm.coerceIn(96, 168))
                            synthStatusNotice = "PRESET: ${arch.label.uppercase(Locale.US)} (${recipe.bpm} BPM)"
                          }
                        }
                        .padding(vertical = 4.dp)
                        .testTag("helm_synth_arch_${arch.id.lowercase(Locale.US)}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Box(
                      modifier =
                        Modifier.fillMaxSize()
                          .cockpitReticleSurface(
                            accent = Color(0xFFFFD700),
                            isSelected = isArchActive,
                            drawCornerTicks = isArchActive,
                            featherAlpha = if (isArchActive) 0.44f else 0.16f,
                          )
                          .padding(horizontal = 4.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = arch.label.uppercase(Locale.US),
                        color = if (isArchActive) Color(0xFFFEF08A) else Color(0xFFCBD5E1),
                        fontSize = 9.0.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
                if (pair.size == 1) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }

            // Natural-Language Prompt Music Synthesizer
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .cockpitLaserInputSurface(Color(0xFF38BDF8))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                if (synthPromptDraft.isEmpty()) {
                  Text(
                    text = "Describe mood or tempo (e.g. fast industrial 145)...",
                    color = Color(0xFF94A3B8),
                    fontSize = 8.6.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                BasicTextField(
                  value = synthPromptDraft,
                  onValueChange = { synthPromptDraft = it.take(48) },
                  singleLine = true,
                  cursorBrush = SolidColor(Color(0xFF00F5D4)),
                  textStyle =
                    TextStyle(
                      color = Color.White,
                      fontSize = 9.4.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                    ),
                  modifier = Modifier.fillMaxWidth().testTag("helm_synth_prompt_input"),
                )
              }
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clickable {
                      val recipe =
                        activeSynth?.synthesizeMusicFromPrompt(
                          prompt = synthPromptDraft.ifBlank { "dark synthwave 124 bpm" },
                          currentBpm = musicBpm,
                          saveToActiveSlot = true,
                        )
                      if (recipe != null) {
                        onChangeMusicBpm(recipe.bpm.coerceIn(96, 168))
                        synthStatusNotice = "FORGED -> ${recipe.archetype.label.uppercase(Locale.US)} (${recipe.bpm} BPM)"
                      }
                    }
                    .padding(vertical = 4.dp)
                    .testTag("helm_synth_forge_btn"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.cockpitReticleSurface(
                        accent = Color(0xFF00F5D4),
                        isSelected = true,
                        drawCornerTicks = true,
                        featherAlpha = 0.42f,
                      )
                      .padding(horizontal = 8.dp, vertical = 7.dp),
                ) {
                  Text(
                    text = "FORGE",
                    color = Color(0xFF00F5D4),
                    fontSize = 9.2.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                }
              }
            }

            if (!synthStatusNotice.isNullOrBlank()) {
              Text(
                text = synthStatusNotice!!,
                color = Color(0xFF00F5D4),
                fontSize = 8.6.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Inline Combat SFX Prompt Forge
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .cockpitLaserInputSurface(Color(0xFFFB7185))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                if (sfxPromptDraft.isEmpty()) {
                  Text(
                    text = "Describe SFX tone (e.g. heavy cannon, crystal)...",
                    color = Color(0xFF94A3B8),
                    fontSize = 8.6.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                BasicTextField(
                  value = sfxPromptDraft,
                  onValueChange = { sfxPromptDraft = it.take(48) },
                  singleLine = true,
                  cursorBrush = SolidColor(Color(0xFFFB7185)),
                  textStyle =
                    TextStyle(
                      color = Color.White,
                      fontSize = 9.4.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                    ),
                  modifier = Modifier.fillMaxWidth().testTag("helm_sfx_prompt_input"),
                )
              }
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clickable {
                      val forged =
                        activeSynth?.synthesizeSfxFromPrompt(
                          sfxPromptDraft.ifBlank { "heavy plasma cannon" },
                        )
                      activeSynth?.previewForgedLaser()
                      if (forged != null) {
                        synthStatusNotice = "SFX FORGED: ${forged.promptUsed.uppercase(Locale.US)}"
                      }
                    }
                    .padding(vertical = 4.dp)
                    .testTag("helm_sfx_forge_btn"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.cockpitReticleSurface(
                        accent = Color(0xFFFB7185),
                        isSelected = true,
                        drawCornerTicks = true,
                        featherAlpha = 0.42f,
                      )
                      .padding(horizontal = 8.dp, vertical = 7.dp),
                ) {
                  Text(
                    text = "FORGE SFX",
                    color = Color(0xFFFB7185),
                    fontSize = 9.2.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                  )
                }
              }
            }

            // One-Tap Reset Synth to Tactical Defaults
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .clickable {
                    RiftSoundSynthesizer.resetAudioForgeToDefaults()
                    onChangeMusicBpm(RiftSoundSynthesizer.activeInstance?.musicBpm ?: 128)
                    synthStatusNotice = "SYNTH RESET TO TACTICAL DEFAULTS"
                  }
                  .padding(vertical = 4.dp)
                  .testTag("helm_synth_reset_btn"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .cockpitReticleSurface(
                      accent = Color(0xFF94A3B8),
                      isSelected = false,
                      drawCornerTicks = true,
                      featherAlpha = 0.30f,
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "RESET SYNTH",
                  color = Color(0xFFCBD5E1),
                  fontSize = 9.2.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                )
              }
            }

            // 4 Instant Weapon & Combat SFX Audition Pads
            Text(
              text = "AUDITION COMBAT SFX",
              color = Color(0xFF38BDF8),
              fontSize = 9.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              modifier = Modifier.padding(top = 4.dp),
            )
            val sfxPads =
              listOf(
                Triple("PRIMARY FIRE", Color(0xFF00F5D4)) { activeSynth?.playLaser() ?: Unit },
                Triple("EXPLOSION", Color(0xFFFB7185)) { activeSynth?.playExplosion() ?: Unit },
                Triple("SHIELD RIPPLE", Color(0xFF38BDF8)) { activeSynth?.playRepel() ?: Unit },
                Triple("UI CHIME", Color(0xFFFACC15)) { activeSynth?.playPrize() ?: Unit },
              )
            sfxPads.chunked(2).forEach { padRow ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                padRow.forEach { (padLabel, padAccent, triggerSfx) ->
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clickable { triggerSfx() }
                        .padding(vertical = 4.dp)
                        .testTag("helm_sfx_pad_${padLabel.lowercase(Locale.US).replace(" ", "_")}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Box(
                      modifier =
                        Modifier.fillMaxSize()
                          .cockpitReticleSurface(
                            accent = padAccent,
                            isSelected = true,
                            drawCornerTicks = true,
                            featherAlpha = 0.36f,
                          ),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = padLabel,
                        color = Color.White,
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
        else -> {
          // SYSTEM: DISPLAY & GRAPHICS (no HUD TEXT duplicate) + SYSTEM & ACCOUNT
          Text(
            text = "DISPLAY & GRAPHICS",
            color = Color(0xFF38BDF8),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 2.dp, top = 2.dp),
          )

          val graphicsAccent = if (isLowGraphics) Color(0xFFFACC15) else Color(0xFF00F5D4)
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .heightIn(min = 52.dp)
                .chamferedSciFiPodSurface(
                  isRightSide = false,
                  primaryBorder = graphicsAccent,
                  secondaryBorder = Color(0xFF091528),
                )
                .clickable {
                  val next = !isLowGraphics
                  isLowGraphics = next
                  localPrefs.setLowGraphicsMode(next)
                  RiftSpriteBaker.setLowGraphicsModeEnabled(next)
                  activeSynth?.playMutedClick()
                }
                .padding(horizontal = 9.dp, vertical = 7.dp)
                .testTag("helm_low_graphics_toggle"),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "GRAPHICS MODE",
                color = Color(0xFFE2E8F0),
                fontSize = 9.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              Text(
                text = if (isLowGraphics) "LOW • PROCEDURAL" else "HIGH • 3D ASSETS",
                color = graphicsAccent,
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            Text(
              text = "High uses 3D ship & arena art with 2.5D relighting; Low switches to lightweight procedural graphics.",
              color = Color(0xFF94A3B8),
              fontSize = 8.4.sp,
              lineHeight = 11.sp,
              fontFamily = FontFamily.Monospace,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "BACKGROUND BRIGHTNESS",
                color = Color(0xFF38BDF8),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              Text(
                text = "${(bgBrightness * 100f).roundToInt()}%",
                color = Color(0xFF00F5D4),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            Slider(
              value = bgBrightness.coerceIn(
                RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS,
                RiftCalibrationState.MAX_BACKGROUND_BRIGHTNESS,
              ),
              onValueChange = { raw ->
                val clamped =
                  raw.coerceIn(
                    RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS,
                    RiftCalibrationState.MAX_BACKGROUND_BRIGHTNESS,
                  )
                bgBrightness = clamped
                RiftCalibrationState.setBackgroundBrightness(clamped, context)
              },
              valueRange =
                RiftCalibrationState.MIN_BACKGROUND_BRIGHTNESS..RiftCalibrationState.MAX_BACKGROUND_BRIGHTNESS,
              colors =
                SliderDefaults.colors(
                  thumbColor = Color(0xFF00F5D4),
                  activeTrackColor = Color(0xFF00F5D4),
                  inactiveTrackColor = Color(0xFF1E293B),
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 48.dp)
                  .testTag("helm_background_brightness_slider"),
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "SHIP ART SET",
                color = Color(0xFF38BDF8),
                fontSize = 9.4.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
              Text(
                text =
                  if (isLowGraphics) {
                    "LOW GFX • PROCEDURAL"
                  } else {
                    when (activeShipArtSet) {
                      2 -> "SET 2 ACTIVE"
                      3 -> "SET 3 ACTIVE"
                      else -> "SET 1 ACTIVE"
                    }
                  },
                color = if (isLowGraphics) Color(0xFFFACC15) else Color(0xFF00F5D4),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
              )
            }
            val shipArtSetOptions =
              listOf(
                Triple(1, "1-CHUNKY ARCADE", Color(0xFF00F5D4)),
                Triple(2, "2-CONTAINMENT RING", Color(0xFF38BDF8)),
                Triple(3, "3-LIGHTNING RIFT CORE", Color(0xFFC084FC)),
              )
            shipArtSetOptions.forEach { (setId, setLabel, setAccent) ->
              val isSelected = activeShipArtSet == setId
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .cockpitReticleSurface(
                      accent = if (isSelected) setAccent else Color(0xFF64748B),
                      isSelected = isSelected,
                      drawCornerTicks = isSelected,
                      featherAlpha = if (isSelected) 0.42f else 0.22f,
                    )
                    .clickable {
                      activeShipArtSet = setId
                      RiftSpriteBaker.activeShipArtSet = setId
                      shipArtPrefs.edit().putInt(RiftSpriteBaker.PREF_ACTIVE_SHIP_ART_SET, setId).apply()
                      activeSynth?.playMutedClick()
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("helm_ship_art_set_$setId"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = setLabel,
                  color = if (isSelected) setAccent else Color(0xFFCBD5E1),
                  fontSize = 9.6.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = if (isSelected) "< ACTIVE >" else "SELECT",
                  color = if (isSelected) setAccent else Color(0xFF64748B),
                  fontSize = 9.0.sp,
                  fontWeight = FontWeight.Black,
                  fontFamily = FontFamily.Monospace,
                  maxLines = 1,
                )
              }
            }
            Text(
              text = "Procedural hulls activate automatically in Low Graphics mode.",
              color = Color(0xFF94A3B8),
              fontSize = 9.0.sp,
              lineHeight = 12.sp,
              fontFamily = FontFamily.Monospace,
              modifier = Modifier.padding(horizontal = 2.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            val tierLabel =
              when (graphicsTier.coerceIn(0, 2)) {
                0 -> "QUALITY: BATTERY"
                1 -> "QUALITY: BALANCED"
                else -> "QUALITY: HIGH"
              }
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = Color(0xFF38BDF8),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable {
                    val next = (graphicsTier + 1) % 3
                    graphicsTier = next
                    RiftCalibrationState.graphicsQualityTier = next
                    RiftVisualForgeState.pointLightEnabled = next != 0
                    RiftVisualForgeState.dynamicLightIntensity =
                      when (next) {
                        0 -> 0.0f
                        1 -> 0.85f
                        else -> 1.35f
                      }
                    RiftVisualForgeState.projectileLightRadius =
                      when (next) {
                        0 -> 0.70f
                        1 -> 0.90f
                        else -> 1.25f
                      }
                    RiftCalibrationState.calibrationRevision++
                    RiftVisualForgeState.visualRevision++
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_toggle_graphics_tier"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = tierLabel,
                color = Color(0xFF38BDF8),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = Color(0xFFFACC15),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable {
                    val next = !preferMaxHz
                    preferMaxHz = next
                    RiftCalibrationState.preferMaxRefreshRate = next
                    RiftCalibrationState.savePersistedLayout(context)
                  }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_toggle_frame_pacing"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (preferMaxHz) "FPS: MAX HZ" else "FPS: 60 HZ",
                color = Color(0xFFFACC15),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          HelmStepperControlRow(
            label = "ARENA ZOOM",
            valueText = String.format(Locale.US, "%.2fx", cameraZoom),
            onMinus = { onChangeCameraZoom((cameraZoom - 0.08f).coerceIn(0.65f, 1.45f)) },
            onPlus = { onChangeCameraZoom((cameraZoom + 0.08f).coerceIn(0.65f, 1.45f)) },
            onTapRow = {
              onOpenSliderWorkbench(
                OverwatchCircularPrompt.SliderWorkbench(
                  key = "helm_arena_zoom",
                  title = "ARENA ZOOM",
                  subtitle = "Live combat camera field-of-view scale.",
                  currentValue = cameraZoom,
                  minValue = 0.65f,
                  maxValue = 1.45f,
                  stepSize = 0.05f,
                  defaultValue = 1.00f,
                  unitSuffix = "x",
                  accentHex = 0xFF00F5D4L,
                  presets = listOf("0.75x" to 0.75f, "1.0x" to 1.00f, "1.20x" to 1.20f, "1.40x" to 1.40f),
                  valueFormatter = { String.format(Locale.US, "%.2fx", it) },
                  onValueChange = { onChangeCameraZoom(it.coerceIn(0.65f, 1.45f)) },
                )
              )
            },
          )

          Text(
            text = "SYSTEM & ACCOUNT",
            color = Color(0xFF00F5D4),
            fontSize = 9.4.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 2.dp, top = 4.dp),
          )

          Box(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .clickable { onStartTutorial() }
                .padding(vertical = 2.dp)
                .testTag("helm_start_tutorial"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .cockpitReticleSurface(
                    accent = Color(0xFFFACC15),
                    isSelected = true,
                    drawCornerTicks = true,
                    featherAlpha = 0.46f,
                  )
                  .padding(horizontal = 6.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "TUTORIAL >>",
                color = Color(0xFFFACC15),
                fontSize = 9.8.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
              )
            }
          }

          val syncHealthy = isNetworkOnline && cloudSyncHealth.isConnected
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .chamferedSciFiPodSurface(
                  isRightSide = false,
                  primaryBorder = if (syncHealthy) Color(0xFF00F5D4) else Color(0xFFFACC15),
                  secondaryBorder = Color(0xFF091528),
                )
                .padding(horizontal = 9.dp, vertical = 7.dp)
                .testTag("helm_cloud_sync_health_pod"),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text =
                when {
                  !isNetworkOnline -> "CLOUD SYNC • OFFLINE LOCAL"
                  syncHealthy -> "CLOUD SYNC • LIVE CONNECTED"
                  isGoogleAuthenticated -> "CLOUD SYNC • RECONNECTING"
                  else -> "CLOUD SYNC • LOCAL PILOT"
                },
              color = if (syncHealthy) Color(0xFF00F5D4) else Color(0xFFFACC15),
              fontSize = 9.4.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
            )
            Text(
              text = cloudSyncHealth.statusLabel.ifBlank { "Realtime sector presence & profile uplink." },
              color = Color(0xFF94A3B8),
              fontSize = 8.4.sp,
              lineHeight = 11.sp,
              fontFamily = FontFamily.Monospace,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = if (hasUpdateAvailable) Color(0xFFFFD700) else Color(0xFF38BDF8),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable { onCheckOrApplyUpdate() }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_check_update"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text =
                  when {
                    hasUpdateAvailable -> "APPLY UPDATE >"
                    updateStatusLabel.isNotBlank() -> updateStatusLabel.uppercase(Locale.US)
                    else -> "CHECK UPDATE"
                  },
                color = if (hasUpdateAvailable) Color(0xFFFFD700) else Color(0xFF38BDF8),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .chamferedSciFiPodSurface(
                    isRightSide = false,
                    primaryBorder = Color(0xFFFACC15),
                    secondaryBorder = Color(0xFF091528),
                  )
                  .clickable { onOpenSwitchAccountPrompt() }
                  .padding(horizontal = 4.dp)
                  .testTag("helm_switch_account"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "SWITCH ACCOUNT",
                color = Color(0xFFFACC15),
                fontSize = 9.0.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun CodexBasicEmblem(
  basicIndex: Int,
  sizeDp: Dp,
) {
  Canvas(modifier = Modifier.size(sizeDp)) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = min(size.width, size.height) * 0.44f
    val strokeThin = (r * 0.11f).coerceAtLeast(1.4f)
    val strokeMed = (r * 0.15f).coerceAtLeast(1.8f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x4400F5D4), Color(0x18091528), Color.Transparent),
          center = Offset(cx, cy),
          radius = r * 1.15f,
        ),
      radius = r * 1.12f,
      center = Offset(cx, cy),
    )
    when (basicIndex) {
      0 -> {
        drawArc(
          color = Color(0xFF00F5D4),
          startAngle = -140f,
          sweepAngle = 280f,
          useCenter = false,
          topLeft = Offset(cx - r, cy - r),
          size = Size(r * 2f, r * 2f),
          style = Stroke(width = strokeMed, cap = StrokeCap.Round),
        )
        val chevron =
          Path().apply {
            moveTo(cx, cy - r * 0.62f)
            lineTo(cx + r * 0.46f, cy + r * 0.36f)
            lineTo(cx, cy + r * 0.10f)
            lineTo(cx - r * 0.46f, cy + r * 0.36f)
            close()
          }
        drawPath(chevron, color = Color(0xFF38BDF8).copy(alpha = 0.34f))
        drawPath(chevron, color = Color(0xFFE0F2FE), style = Stroke(width = strokeThin))
        drawCircle(Color(0xFFFFD700), radius = r * 0.14f, center = Offset(cx, cy + r * 0.46f))
      }
      1 -> {
        val diamond =
          Path().apply {
            moveTo(cx, cy - r * 0.86f)
            lineTo(cx + r * 0.82f, cy)
            lineTo(cx, cy + r * 0.86f)
            lineTo(cx - r * 0.82f, cy)
            close()
          }
        drawPath(diamond, color = Color(0x33FFD700))
        drawPath(diamond, color = Color(0xFFFFD700), style = Stroke(width = strokeMed))
        drawLine(
          color = Color(0xFF00F5D4),
          start = Offset(cx - r * 0.48f, cy),
          end = Offset(cx + r * 0.48f, cy),
          strokeWidth = strokeMed,
          cap = StrokeCap.Round,
        )
        drawCircle(Color.White, radius = r * 0.15f, center = Offset(cx, cy))
      }
      2 -> {
        val oct = Path()
        for (i in 0 until 8) {
          val ang = (i * 45.0 - 22.5) * PI / 180.0
          val px = cx + (cos(ang) * r * 0.88f).toFloat()
          val py = cy + (sin(ang) * r * 0.88f).toFloat()
          if (i == 0) oct.moveTo(px, py) else oct.lineTo(px, py)
        }
        oct.close()
        drawPath(oct, color = Color(0x2800F5D4))
        drawPath(oct, color = Color(0xFF00F5D4), style = Stroke(width = strokeMed))
        drawCircle(Color(0xFF38BDF8), radius = r * 0.42f, center = Offset(cx, cy), style = Stroke(width = strokeThin))
        drawCircle(Color(0xFFFFD700), radius = r * 0.18f, center = Offset(cx, cy))
      }
      3 -> {
        val crate =
          Path().apply {
            moveTo(cx, cy - r * 0.80f)
            lineTo(cx + r * 0.72f, cy - r * 0.28f)
            lineTo(cx + r * 0.72f, cy + r * 0.44f)
            lineTo(cx, cy + r * 0.84f)
            lineTo(cx - r * 0.72f, cy + r * 0.44f)
            lineTo(cx - r * 0.72f, cy - r * 0.28f)
            close()
          }
        drawPath(crate, color = Color(0x2E34D399))
        drawPath(crate, color = Color(0xFF34D399), style = Stroke(width = strokeMed))
        drawLine(Color(0xFF00F5D4), Offset(cx - r * 0.34f, cy), Offset(cx + r * 0.34f, cy), strokeWidth = strokeMed, cap = StrokeCap.Round)
        drawLine(Color(0xFF00F5D4), Offset(cx, cy - r * 0.34f), Offset(cx, cy + r * 0.34f), strokeWidth = strokeMed, cap = StrokeCap.Round)
      }
      else -> {
        drawCircle(Color(0xFF38BDF8), radius = r * 0.84f, center = Offset(cx, cy), style = Stroke(width = strokeThin))
        val pts =
          listOf(
            Offset(cx, cy - r * 0.50f),
            Offset(cx - r * 0.46f, cy + r * 0.34f),
            Offset(cx + r * 0.46f, cy + r * 0.34f),
          )
        drawLine(Color(0xFF00F5D4), pts[0], pts[1], strokeWidth = strokeThin)
        drawLine(Color(0xFF00F5D4), pts[1], pts[2], strokeWidth = strokeThin)
        drawLine(Color(0xFF00F5D4), pts[2], pts[0], strokeWidth = strokeThin)
        pts.forEachIndexed { idx, pt ->
          drawCircle(
            color = if (idx == 0) Color(0xFFFFD700) else Color(0xFF00F5D4),
            radius = r * 0.18f,
            center = pt,
          )
        }
      }
    }
  }
}

internal fun rankedModeEmblemIndex(mode: RankedGameMode): Int =
  when (mode) {
    RankedGameMode.SECTOR_CONVERGENCE -> 0
    RankedGameMode.FLUX_CORE -> 1
    RankedGameMode.RIFT_SKIRMISH -> 2
    RankedGameMode.RIFT_CONTROL -> 3
    RankedGameMode.STASIS_BREACH -> 4
    RankedGameMode.SYNDICATE_WARS -> 5
    RankedGameMode.FRACTURE -> 3
    RankedGameMode.RIFT_IGNITION -> 1
  }

@Composable
internal fun RankedModeDistinctEmblem(
  modeIndex: Int,
  sizeDp: Dp,
) {
  Canvas(modifier = Modifier.size(sizeDp)) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = min(size.width, size.height) * 0.44f
    val sw = (r * 0.14f).coerceAtLeast(1.6f)
    when (modeIndex) {
      0 -> {
        drawCircle(Color(0x2800F5D4), radius = r * 0.96f, center = Offset(cx, cy))
        for (a in listOf(0f, 120f, 240f)) {
          drawArc(
            color = Color(0xFF00F5D4),
            startAngle = a,
            sweepAngle = 82f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.88f, cy - r * 0.88f),
            size = Size(r * 1.76f, r * 1.76f),
            style = Stroke(width = sw, cap = StrokeCap.Round),
          )
        }
        drawCircle(Color(0xFF38BDF8), radius = r * 0.44f, center = Offset(cx, cy), style = Stroke(width = sw * 0.8f))
        drawCircle(Color.White, radius = r * 0.16f, center = Offset(cx, cy))
      }
      1 -> {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color.White, Color(0xFFFFD700), Color(0x44F59E0B), Color.Transparent),
              center = Offset(cx, cy),
              radius = r,
            ),
          radius = r,
          center = Offset(cx, cy),
        )
        for (a in listOf(-35f, 55f, 145f, 235f)) {
          drawArc(
            color = Color(0xFFFEF08A),
            startAngle = a,
            sweepAngle = 54f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.84f, cy - r * 0.84f),
            size = Size(r * 1.68f, r * 1.68f),
            style = Stroke(width = sw, cap = StrokeCap.Round),
          )
        }
        drawCircle(Color(0xFFFFD700), radius = r * 0.34f, center = Offset(cx, cy))
      }
      2 -> {
        drawCircle(Color(0x2638BDF8), radius = r * 0.92f, center = Offset(cx, cy))
        val leftWing =
          Path().apply {
            moveTo(cx - r * 0.72f, cy + r * 0.48f)
            lineTo(cx - r * 0.12f, cy - r * 0.68f)
            lineTo(cx + r * 0.06f, cy - r * 0.14f)
            close()
          }
        val rightWing =
          Path().apply {
            moveTo(cx + r * 0.72f, cy + r * 0.48f)
            lineTo(cx + r * 0.12f, cy - r * 0.68f)
            lineTo(cx - r * 0.06f, cy - r * 0.14f)
            close()
          }
        drawPath(leftWing, color = Color(0xFF38BDF8))
        drawPath(rightWing, color = Color(0xFF00F5D4))
        drawLine(Color(0xFFFFD700), Offset(cx - r * 0.58f, cy + r * 0.64f), Offset(cx + r * 0.58f, cy - r * 0.64f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
      }
      3 -> {
        val rRing = r * 0.56f
        val cA = Offset(cx - r * 0.32f, cy)
        val cB = Offset(cx + r * 0.32f, cy)
        drawCircle(Color(0x2234D399), radius = rRing, center = cA)
        drawCircle(Color(0x2200F5D4), radius = rRing, center = cB)
        drawCircle(Color(0xFF34D399), radius = rRing, center = cA, style = Stroke(width = sw))
        drawCircle(Color(0xFF00F5D4), radius = rRing, center = cB, style = Stroke(width = sw))
        drawCircle(Color(0xFFFFD700), radius = r * 0.14f, center = cA)
        drawCircle(Color(0xFFFFD700), radius = r * 0.14f, center = cB)
      }
      4 -> {
        val hex = Path()
        for (i in 0 until 6) {
          val ang = (i * 60.0 - 30.0) * PI / 180.0
          val px = cx + (cos(ang) * r * 0.84f).toFloat()
          val py = cy + (sin(ang) * r * 0.84f).toFloat()
          if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
        }
        hex.close()
        drawPath(hex, color = Color(0x2BC084FC))
        drawPath(hex, color = Color(0xFFC084FC), style = Stroke(width = sw))
        drawLine(
          color = Color(0xFF00F5D4),
          start = Offset(cx - r * 0.72f, cy + r * 0.56f),
          end = Offset(cx + r * 0.72f, cy - r * 0.56f),
          strokeWidth = sw * 1.15f,
          cap = StrokeCap.Round,
        )
        drawCircle(Color.White, radius = r * 0.16f, center = Offset(cx, cy))
      }
      5 -> {
        val shield =
          Path().apply {
            moveTo(cx, cy - r * 0.86f)
            lineTo(cx + r * 0.74f, cy - r * 0.42f)
            lineTo(cx + r * 0.56f, cy + r * 0.42f)
            lineTo(cx, cy + r * 0.88f)
            lineTo(cx - r * 0.56f, cy + r * 0.42f)
            lineTo(cx - r * 0.74f, cy - r * 0.42f)
            close()
          }
        drawPath(shield, color = Color(0x33FB7185))
        drawPath(shield, color = Color(0xFFFB7185), style = Stroke(width = sw))
        drawLine(Color(0xFFFFD700), Offset(cx - r * 0.44f, cy + r * 0.42f), Offset(cx + r * 0.44f, cy - r * 0.42f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFD700), Offset(cx + r * 0.44f, cy + r * 0.42f), Offset(cx - r * 0.44f, cy - r * 0.42f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
        drawCircle(Color.White, radius = r * 0.14f, center = Offset(cx, cy))
      }
      else -> {
        drawCircle(Color(0x2600F5D4), radius = r * 0.90f, center = Offset(cx, cy))
        for ((rowIdx, yOff) in listOf(-r * 0.42f, 0f, r * 0.42f).withIndex()) {
          val y = cy + yOff
          drawLine(Color(0xFF38BDF8), Offset(cx - r * 0.68f, y), Offset(cx + r * 0.68f, y), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)
          val knobX = cx + listOf(-r * 0.24f, r * 0.28f, -r * 0.06f)[rowIdx]
          drawCircle(Color(0xFFFFD700), radius = r * 0.17f, center = Offset(knobX, y))
        }
      }
    }
  }
}

internal data class CodexCardDescriptor(
  val heading: String,
  val badge: String,
  val shortSubtitle: String,
  val fullSummary: String,
  val tacticalNote: String = "",
  val accentColor: Color,
  val accentHex: Long,
)

internal val TACTICAL_CODEX_BASICS_CARDS: List<CodexCardDescriptor> =
  listOf(
    CodexCardDescriptor(
      heading = "FLIGHT, DRAG-AIM & 3-TIER FLUX",
      badge = "FLIGHT",
      shortSubtitle = "Universal drag-aim & 3-tier Flux regen",
      fullSummary = "Left stick drives zero-gravity drift thrust (tap Retro-Brake to stop) while every Secondary button supports Universal Drag-to-Aim, including live 360-degree Lance Beam and Tractor Web steering. Your shared Flux core regenerates at 100% idle or inside Sanctuary, 50% while firing Primary weapons, and 25% while taking fire.",
      tacticalNote = "Pause primary fire or duck behind cover to climb back into 100% Flux recovery before counter-striking.",
      accentColor = Color(0xFF00F5D4),
      accentHex = 0xFF00F5D4L,
    ),
    CodexCardDescriptor(
      heading = "8-HULL 100-PT & HONEST BOT PARITY",
      badge = "PARITY",
      shortSubtitle = "Pulsar to Rift Frame • Equal 100-pt hulls & bots",
      fullSummary = "All 8 cosmic hulls (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) share an exact 100-Point stat and weapon budget from 0 Resonance with zero combat advantages sold. AI pilots fly the same 100-point hulls under honest parity with 0.20s 6-sector peripheral scanning and smooth focus-lock windows. Freshly warped ships receive a Hex Emergence Shield lasting 5.0 seconds for pilots and 2.5 seconds for AI bots.",
      tacticalNote = "Your highest-Resonance ship is highlighted in Solar Gold across Hangar and Pilot Dossier.",
      accentColor = Color(0xFFFFD700),
      accentHex = 0xFFFFD700L,
    ),
    CodexCardDescriptor(
      heading = "5X RIFT STATION SANCTUARY",
      badge = "STATION",
      shortSubtitle = "Central disarm recharge sanctuary",
      fullSummary = "Convergence and Flux Core anchor the sector with a 5x ship-scale Rift Station Sanctuary. Weapons disarm inside while Flux rapidly recharges at full speed; lingering past 15 seconds triggers an automatic sector eviction lockout.",
      tacticalNote = "Objective team modes disable the central Sanctuary to enforce continuous territory control.",
      accentColor = Color(0xFF38BDF8),
      accentHex = 0xFF38BDF8L,
    ),
    CodexCardDescriptor(
      heading = "CLOSED 2X SUPPLY CRATE ECONOMY",
      badge = "SUPPLIES",
      shortSubtitle = "Conserved 2x pool & visible drops",
      fullSummary = "Each sector conserves a closed Supply Crate pool scaled to 2x active ships (minimum 12 crates in Practice Rift). Eliminating a buffed ship or shattering a Crystal Asteroid visibly drops Supply Pods back onto the playfield.",
      tacticalNote = "Hunt high-stack pilots and intact Crystal Asteroids to strip enemy buffs and claim fresh ordnance.",
      accentColor = Color(0xFF34D399),
      accentHex = 0xFF34D399L,
    ),
    CodexCardDescriptor(
      heading = "MATCH FLOW, KUDOS & LEAVE RIFT",
      badge = "MATCHES",
      shortSubtitle = "Objective splash, Kudos, Play Again & clean exit",
      fullSummary = "Every deployment opens with a non-blocking 3.5-second Pre-Match Objective Splash showing the mode title and win condition. Concluded matches display standout awards, toggleable PILOT STATS with one-tap KUDOS commendations for every other pilot, PLAY AGAIN, and RETURN TO HUB. Tapping LEAVE RIFT from the In-Rift Hub pop-up performs a true match exit back to Rift Hub with an explicit conditional penalty readout (early team abandonment penalty only when leaving an active team ranked match with other real pilots; zero penalty in solo, bot-only, Convergence, or Practice Rift).",
      tacticalNote = "Tap any Daily Directive card in the Resonance Conduit bay to inspect its live Overwatch mission brief.",
      accentColor = Color(0xFF38BDF8),
      accentHex = 0xFF38BDF8L,
    ),
    CodexCardDescriptor(
      heading = "SYNDICATES, SQUADRONS & SHIP SKINS",
      badge = "SOCIAL",
      shortSubtitle = "Syndicates, Squadrons, Ship Skins",
      fullSummary = "Charter or join a real-player Syndicate, form a 5-pilot Squadron with team voice chat, earn Ranked cosmetics via Live Resonance, or unlock Frame B and per-ship hull liveries in Hangar and the Shard Store.",
      tacticalNote = "Open Subspace Comms anytime for live channels, Squadron LFG invites, and tactical RIFT AI.",
      accentColor = Color(0xFFC084FC),
      accentHex = 0xFFC084FCL,
    ),
  )

internal val TACTICAL_CODEX_MODE_CARDS: List<CodexCardDescriptor> =
  listOf(
    CodexCardDescriptor(
      heading = "CONVERGENCE",
      badge = "OPEN 60M",
      shortSubtitle = "Open Sanctuary arena",
      fullSummary = "Continuous 60-minute open sector dogfighting anchored by the central 5x Rift Station Sanctuary. Harvest Supply Crates, ride Playfield Rifts, and build Live Resonance.",
      tacticalNote = "Eliminating the sector Rift Leader awards bonus Resonance and shuts down their streak.",
      accentColor = Color(0xFF00F5D4),
      accentHex = 0xFF00F5D4L,
    ),
    CodexCardDescriptor(
      heading = "FLUX CORE",
      badge = "OBJECTIVE",
      shortSubtitle = "Hold central Flux Core orb",
      fullSummary = "Capture and carry the golden Flux Core Singularity Orb at the center of the sector to generate continuous Resonance while fending off rival pilots and squads.",
      tacticalNote = "Escort your Flux Core carrier with Eclipse Stasis Domes and Repulsor Rifts to extend hold streaks.",
      accentColor = Color(0xFFFACC15),
      accentHex = 0xFFFACC15L,
    ),
    CodexCardDescriptor(
      heading = "RIFT SKIRMISH",
      badge = "2V2-5V5",
      shortSubtitle = "Matched Squadron team combat",
      fullSummary = "Coordinated 2v2 through 5v5 Squadron team battles matched against the closest-Resonance opponent squad within a crisp 15-second matchmaking window.",
      tacticalNote = "Focus fire on low-Flux targets and rotate wingmates to preserve team Resonance.",
      accentColor = Color(0xFF38BDF8),
      accentHex = 0xFF38BDF8L,
    ),
    CodexCardDescriptor(
      heading = "RIFT CONTROL",
      badge = "3 RINGS",
      shortSubtitle = "Contest Alpha, Center, and Omega rings",
      fullSummary = "Contest and hold the Alpha, Center, and Omega territory beacons in 3v3, 5v5, or 10v10 brackets to score team dominance points with no central Sanctuary active.",
      tacticalNote = "Split a fast interceptor wing to pressure the far beacon whenever rivals over-stack one ring.",
      accentColor = Color(0xFF34D399),
      accentHex = 0xFF34D399L,
    ),
    CodexCardDescriptor(
      heading = "STASIS BREACH",
      badge = "RESCUE",
      shortSubtitle = "Breach rival Stasis Vault",
      fullSummary = "Eliminated pilots are detained inside the opposing Stasis Vault. Crack the enemy Stasis Vault shield to trigger a full-team breakout or eliminate every opposing pilot to sweep the round.",
      tacticalNote = "Save heavy piercing ordnance like Lance Beam, Chakram or Siege Warhead to crack the Stasis Vault fast.",
      accentColor = Color(0xFFC084FC),
      accentHex = 0xFFC084FCL,
    ),
    CodexCardDescriptor(
      heading = "SYNDICATE WARS",
      badge = "CHARTERED",
      shortSubtitle = "Official chartered Syndicate warfare",
      fullSummary = "Official 3v3, 5v5, and 10v10 chartered Syndicate warfare competing for War Record standings, Syndicate Leaderboard prestige, and sector supremacy.",
      tacticalNote = "Requires an active player-founded Syndicate charter and matching Squadron bracket formation.",
      accentColor = Color(0xFFFB7185),
      accentHex = 0xFFFB7185L,
    ),
    CodexCardDescriptor(
      heading = "FRACTURE",
      badge = "3V3-10V10",
      shortSubtitle = "Ruined ring station • Linked Phase Rifts • +35% Flux ring",
      fullSummary = "Battle across a ruined concentric-ring Rift Station with exploded bulkhead channels between West and East team spawns, linked North and South Phase Rifts that warp ships and fire across the split hull, and a contested center ring granting +35% Flux recharge to the holding team in a race to shatter the rival 25,000 HP Capacitor.",
      tacticalNote = "Anchor heavy hulls inside the center Flux ring for +35% Flux recharge while flankers warp through the North and South Phase Rifts.",
      accentColor = Color(0xFF2DD4BF),
      accentHex = 0xFF2DD4BFL,
    ),
    CodexCardDescriptor(
      heading = "THE CONDUIT & DAILY DIRECTIVES",
      badge = "10 MISSIONS",
      shortSubtitle = "Solo PvE floor track & clickable Directives brief",
      fullSummary = "Complete The Conduit 10-mission solo PvE track with zero PvP risk to raise your Resonance floor up to 100 overall (+10 per mission) and +2 per-ship up to 20 per hull. Veterans above 100 Resonance receive a one-time permission clear with zero farming, and mission replays earn 0 rewards. Clickable Daily Directives in the Resonance Conduit bay open a live Overwatch mission brief.",
      tacticalNote = "Clear all 3 Daily Directives each day for 8, 10, and 12 Rift Shards plus a 20 Shard sweep bonus.",
      accentColor = Color(0xFFFFD700),
      accentHex = 0xFFFFD700L,
    ),
    CodexCardDescriptor(
      heading = "CUSTOM RIFTS & TUTORIAL",
      badge = "SANDBOX",
      shortSubtitle = "Custom rules and Practice Rift",
      fullSummary = "Host public or private 6-character room-code Custom Rifts with Overwatch sliders for damage, Flux cost, speed, and bots, or run the Guided Tutorial inside Practice Rift anytime.",
      tacticalNote = "Custom Rifts and Practice Rift sessions let you test any 100-Point build risk-free.",
      accentColor = Color(0xFF00F5D4),
      accentHex = 0xFF00F5D4L,
    ),
  )

private fun cleanCodexBuffHeading(buffTypeIndex: Int, rawTitle: String): String =
  when (buffTypeIndex) {
    11 -> "SWARM DRONES"
    10 -> "THRUSTER OVERCLOCK"
    else -> rawTitle.replace(Regex("\\s*\\([^)]*\\)"), "").trim().uppercase(Locale.US)
  }

private fun cleanCodexBuffShortSubtitle(buffTypeIndex: Int): String =
  when (buffTypeIndex) {
    0 -> "Stackable 360 plasma shockwaves"
    1 -> "Point-blank kinetic fan blast"
    2 -> "Predictive homing heavy torpedo"
    3 -> "6.5s hologram decoy that breaks enemy locks"
    4 -> "Deployable hard-light shield wall"
    5 -> "Zero-Flux supersonic speed burst"
    6 -> "Instant 750 Flux restore"
    7 -> "Extra radial shockwave charge"
    8 -> "Angled side-barrel weapon split"
    9 -> "Wall-bouncing primary weapon bolts"
    10 -> "Stacking hull speed & thrust boost"
    11 -> "Five weaving hunter micro-drones"
    12 -> "Gravimetric snare laser toggle"
    13 -> "Re-locking corridor patrol warhead"
    14 -> "Stacking thermal cutting beam"
    15 -> "Four-bounce serrated ricochet disc"
    16 -> "Toggleable thermal damage corona"
    17 -> "Allied +110 Flux/s recharge zone"
    18 -> "Expanded Supply Pod pull reach"
    19 -> "Stacking DR + Max Flux armor"
    else -> "Tactical Supply Crate ordnance"
  }

private fun cleanCodexRiftShortSubtitle(riftId: String): String =
  when (riftId) {
    "plasma_rift" -> "High-energy Flux burn storm"
    "repulsor_rift" -> "Ice-blue radial knockback field"
    "gravity_rift" -> "Inward singularity pull vortex"
    "unstable_rift" -> "Collapsing shockwave blast hazard"
    "chrono_rift" -> "45% bullet-time & 1.5x CD"
    else -> "Linked instant sector transit"
  }

private fun sanitizeCodexBodyCopy(raw: String): String =
  raw
    .replace("Spacetime-Tear Rift", "Unstable Rift", ignoreCase = true)
    .replace("High-Value Targets", "High-Resonance Targets", ignoreCase = true)
    .replace("High-Value Target", "High-Resonance Target", ignoreCase = true)

@Composable
internal fun HelmRightCodexBay(
  isTabletDeck: Boolean,
  headerHeight: Dp,
  wingStackGap: Dp,
  initialSubDeck: Int = 0,
  shipSpinDeg: Float,
  fluxOrbitRad: Float,
  onInspectCodexStage: (OverwatchCircularPrompt.InfoStageInspect) -> Unit,
  @Suppress("UNUSED_PARAMETER") onInspectShipStage: (Int) -> Unit,
  onDismissCodexInspect: () -> Unit = {},
) {
  var selectedCategory by remember(initialSubDeck) { mutableIntStateOf(initialSubDeck.coerceIn(0, 3)) }
  var selectedCardIndex by remember(selectedCategory) { mutableIntStateOf(0) }
  val categories = remember {
    listOf(
      "BASICS" to Color(0xFF00F5D4),
      "MODES" to Color(0xFFFACC15),
      "BUFFS" to Color(0xFF34D399),
      "RIFTS" to Color(0xFF38BDF8),
    )
  }

  val basicsCards = TACTICAL_CODEX_BASICS_CARDS
  val modeCards = TACTICAL_CODEX_MODE_CARDS

  val codexScrollState = rememberScrollState()
  LaunchedEffect(selectedCategory) { codexScrollState.scrollTo(0) }

  Column(
    modifier = Modifier.fillMaxSize().testTag("helm_right_codex_bay"),
    verticalArrangement = Arrangement.spacedBy(wingStackGap),
  ) {
    HubDigitizedReturnBar(
      heightDp = headerHeight,
      isRightSide = true,
      isTabletDeck = isTabletDeck,
      sectionTitle = "TACTICAL CODEX",
      accent = Color(0xFFFFD700),
    )

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 18.dp)
          .height(48.dp)
          .chamferedSciFiPodSurface(
            isRightSide = true,
            primaryBorder = Color(0xFF38BDF8),
            secondaryBorder = Color(0xFF091528),
          )
          .padding(horizontal = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      categories.forEachIndexed { idx, (label, col) ->
        val sel = selectedCategory == idx
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .clickable {
                if (selectedCategory != idx) {
                  onDismissCodexInspect()
                  selectedCategory = idx
                }
              }
              .padding(vertical = 5.dp)
              .testTag("helm_codex_tab_$idx"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.fillMaxSize()
                .cockpitReticleSurface(
                  accent = col,
                  isSelected = sel,
                  drawCornerTicks = false,
                  featherAlpha = if (sel) 0.44f else 0.14f,
                ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              color = if (sel) Color.White else Color(0xFF94A3B8),
              fontSize = if (isTabletDeck) 9.8.sp else 9.2.sp,
              fontWeight = FontWeight.Black,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
            )
          }
        }
      }
    }

    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 18.dp).verticalScroll(codexScrollState),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      when (selectedCategory) {
        0 -> {
          basicsCards.forEachIndexed { idx, card ->
            val isSel = selectedCardIndex == idx
            RiftVerticalCard(
              modifier = Modifier.fillMaxWidth(),
              title = card.heading,
              subtitle = card.shortSubtitle,
              accent = card.accentColor,
              isRightColumn = true,
              isHighlighted = isSel,
              isCompactPeer = !isSel,
              badgeText = card.badge,
              badgeColor = card.accentColor,
              isTabletDeck = isTabletDeck,
              minHeightDp = if (isSel) 108.dp else 52.dp,
              testTag = "codex_basics_card_$idx",
              visualContent = { sizeDp ->
                CodexBasicEmblem(
                  basicIndex = idx,
                  sizeDp = if (isSel) 64.dp else (sizeDp * 0.84f).coerceAtLeast(28.dp),
                )
              },
              onClick = {
                selectedCardIndex = idx
                onInspectCodexStage(
                  OverwatchCircularPrompt.InfoStageInspect(
                    kicker = "CODEX • FLIGHT BASICS",
                    title = card.heading,
                    badge = card.badge,
                    summary = card.fullSummary,
                    tacticalNote = card.tacticalNote,
                    accentHex = card.accentHex,
                    showStationPreview = idx == 2,
                    codexBasicIndex = idx,
                  )
                )
              },
            )
          }
        }
        1 -> {
          modeCards.forEachIndexed { idx, card ->
            val isSel = selectedCardIndex == idx
            RiftVerticalCard(
              modifier = Modifier.fillMaxWidth(),
              title = card.heading,
              subtitle = card.shortSubtitle,
              accent = card.accentColor,
              isRightColumn = true,
              isHighlighted = isSel,
              isCompactPeer = !isSel,
              badgeText = card.badge,
              badgeColor = card.accentColor,
              isTabletDeck = isTabletDeck,
              minHeightDp = if (isSel) 108.dp else 52.dp,
              testTag = "codex_modes_card_$idx",
              visualContent = { sizeDp ->
                RankedModeDistinctEmblem(
                  modeIndex = idx,
                  sizeDp = if (isSel) 64.dp else (sizeDp * 0.84f).coerceAtLeast(28.dp),
                )
              },
              onClick = {
                selectedCardIndex = idx
                onInspectCodexStage(
                  OverwatchCircularPrompt.InfoStageInspect(
                    kicker = "CODEX • GAME MODES",
                    title = card.heading,
                    badge = card.badge,
                    summary = card.fullSummary,
                    tacticalNote = card.tacticalNote,
                    accentHex = card.accentHex,
                    codexModeIndex = idx,
                  )
                )
              },
            )
          }
        }
        2 -> {
          RiftCodex.POWERUP_CODEX.forEachIndexed { idx, buff ->
            val isSel = selectedCardIndex == idx
            val cleanTitle = cleanCodexBuffHeading(buff.buffTypeIndex, buff.title)
            val shortSub = cleanCodexBuffShortSubtitle(buff.buffTypeIndex)
            val cleanSummary = sanitizeCodexBodyCopy(buff.effectSummary)
            val cleanNote = sanitizeCodexBodyCopy(buff.tacticalNote)
            RiftVerticalCard(
              modifier = Modifier.fillMaxWidth(),
              title = cleanTitle,
              subtitle = shortSub,
              accent = Color(0xFF34D399),
              isRightColumn = true,
              isHighlighted = isSel,
              isCompactPeer = !isSel,
              badgeText = "${buff.dropRatePercent}% DROP",
              badgeColor = Color(0xFF34D399),
              isTabletDeck = isTabletDeck,
              minHeightDp = if (isSel) 108.dp else 52.dp,
              testTag = "codex_buff_card_${buff.buffTypeIndex}",
              visualContent = { sizeDp ->
                BuffIconPreview(
                  buffType = buff.buffTypeIndex,
                  sizeDp = if (isSel) 64 else sizeDp.value.roundToInt().coerceAtLeast(30),
                  accentColor = Color(0xFF34D399),
                )
              },
              onClick = {
                selectedCardIndex = idx
                onInspectCodexStage(
                  OverwatchCircularPrompt.InfoStageInspect(
                    kicker = "SUPPLY CRATE BUFF",
                    title = cleanTitle,
                    badge = "${buff.dropRatePercent}% DROP",
                    summary = cleanSummary,
                    tacticalNote = cleanNote,
                    accentHex = 0xFF34D399L,
                    buffTypeIndex = buff.buffTypeIndex,
                  )
                )
              },
            )
          }
        }
        else -> {
          RiftCodex.RIFT_ANOMALIES_CODEX.forEachIndexed { idx, rift ->
            val isSel = selectedCardIndex == idx
            val riftAccent =
              when (rift.id) {
                "plasma_rift" -> Color(0xFFEC4899)
                "repulsor_rift" -> Color(0xFF38BDF8)
                "gravity_rift" -> Color(0xFFA855F7)
                "unstable_rift" -> Color(0xFFFACC15)
                "chrono_rift" -> Color(0xFFF59E0B)
                else -> Color(0xFF00F5D4)
              }
            val cleanRiftSummary = sanitizeCodexBodyCopy(rift.effectSummary)
            val cleanRiftCounter = sanitizeCodexBodyCopy(rift.tacticalNote)
            RiftVerticalCard(
              modifier = Modifier.fillMaxWidth(),
              title = rift.title.uppercase(Locale.US),
              subtitle = cleanCodexRiftShortSubtitle(rift.id),
              accent = riftAccent,
              isRightColumn = true,
              isHighlighted = isSel,
              isCompactPeer = !isSel,
              badgeText = rift.specBadge.uppercase(Locale.US),
              badgeColor = riftAccent,
              isTabletDeck = isTabletDeck,
              minHeightDp = if (isSel) 108.dp else 52.dp,
              testTag = "codex_rift_card_${rift.id}",
              visualContent = { sizeDp ->
                val phase = ((fluxOrbitRad / (2.0 * PI)).toFloat() % 1f).let { if (it < 0f) it + 1f else it }
                Canvas(modifier = Modifier.size(if (isSel) 64.dp else sizeDp)) {
                  drawIntoCanvas { canvas ->
                    RiftSpriteBaker.drawAnimatedCodexRiftPreview(
                      canvas = canvas.nativeCanvas,
                      riftId = rift.id,
                      cx = size.width * 0.5f,
                      cy = size.height * 0.5f,
                      radiusPx = min(size.width, size.height) * 0.40f,
                      pulsePhase = phase,
                      spinAngle = shipSpinDeg * 0.01745f,
                    )
                  }
                }
              },
              onClick = {
                selectedCardIndex = idx
                onInspectCodexStage(
                  OverwatchCircularPrompt.InfoStageInspect(
                    kicker = "PLAYFIELD RIFT",
                    title = rift.title.uppercase(Locale.US),
                    badge = rift.specBadge.uppercase(Locale.US),
                    summary = cleanRiftSummary,
                    tacticalNote = cleanRiftCounter,
                    accentHex =
                      when (rift.id) {
                        "plasma_rift" -> 0xFFEC4899L
                        "repulsor_rift" -> 0xFF38BDF8L
                        "gravity_rift" -> 0xFFA855F7L
                        "unstable_rift" -> 0xFFFACC15L
                        "chrono_rift" -> 0xFFF59E0BL
                        else -> 0xFF00F5D4L
                      },
                    riftAnomalyId = rift.id,
                  )
                )
              },
            )
          }
          val crystalIdx = RiftCodex.RIFT_ANOMALIES_CODEX.size
          val crystalSelected = selectedCardIndex == crystalIdx
          val crystalBmp =
            remember(
              RiftSpriteBaker.spriteVisualRevision,
              RiftSpriteBaker.customShip9Version,
              RiftVisualForgeState.visualRevision,
            ) {
              RiftSpriteBaker.getSpaceObstacleBitmap(SpaceObstacleStyle.CRYSTAL_ASTEROID, 0).asImageBitmap()
            }
          RiftVerticalCard(
            modifier = Modifier.fillMaxWidth(),
            title = "CRYSTAL ASTEROIDS",
            subtitle = "1,800 HP • Supply Pod Drop",
            accent = Color(0xFF38BDF8),
            isRightColumn = true,
            isHighlighted = crystalSelected,
            isCompactPeer = !crystalSelected,
            badgeText = "DESTRUCTIBLE",
            badgeColor = Color(0xFF38BDF8),
            isTabletDeck = isTabletDeck,
            minHeightDp = if (crystalSelected) 108.dp else 52.dp,
            testTag = "codex_obstacle_crystal_asteroid",
            visualContent = { sizeDp ->
              Image(
                bitmap = crystalBmp,
                contentDescription = "Crystal Asteroid Obstacle",
                contentScale = ContentScale.Fit,
                modifier =
                  Modifier.size(if (crystalSelected) 64.dp else sizeDp)
                    .graphicsLayer { rotationZ = shipSpinDeg * 0.25f },
              )
            },
            onClick = {
              selectedCardIndex = crystalIdx
              onInspectCodexStage(
                OverwatchCircularPrompt.InfoStageInspect(
                  kicker = "ARENA HAZARD",
                  title = "CRYSTAL ASTEROIDS",
                  badge = "1,800 HP",
                  summary =
                    "Shatters after 1,800 HP damage to drop a guaranteed Supply Pod and respawns 20.0 seconds later. Gravity Rifts at 260px radius or larger pull nearby Crystal Asteroids inward.",
                  tacticalNote =
                    "Break intact Crystal Asteroids between skirmishes for guaranteed Supply Pods, or force rivals near Gravity Rifts as asteroids implode.",
                  accentHex = 0xFF38BDF8L,
                  obstacleStyleOrdinal = SpaceObstacleStyle.CRYSTAL_ASTEROID.ordinal,
                )
              )
            },
          )

          val stationIdx = RiftCodex.RIFT_ANOMALIES_CODEX.size + 1
          val stationSelected = selectedCardIndex == stationIdx
          val orbitalStationBmp =
            remember(
              RiftSpriteBaker.spriteVisualRevision,
              RiftSpriteBaker.customShip9Version,
              RiftVisualForgeState.visualRevision,
            ) {
              RiftSpriteBaker.getSpaceObstacleBitmap(SpaceObstacleStyle.ORBITAL_STATION, 0).asImageBitmap()
            }
          RiftVerticalCard(
            modifier = Modifier.fillMaxWidth(),
            title = "ARMED ORBITAL STATIONS",
            subtitle = "10-Hit 360 Defense Nova",
            accent = Color(0xFFFACC15),
            isRightColumn = true,
            isHighlighted = stationSelected,
            isCompactPeer = !stationSelected,
            badgeText = "16-BOLT NOVA",
            badgeColor = Color(0xFFFACC15),
            isTabletDeck = isTabletDeck,
            minHeightDp = if (stationSelected) 108.dp else 52.dp,
            testTag = "codex_obstacle_orbital_station",
            visualContent = { sizeDp ->
              Image(
                bitmap = orbitalStationBmp,
                contentDescription = "Armed Orbital Station Obstacle",
                contentScale = ContentScale.Fit,
                modifier =
                  Modifier.size(if (stationSelected) 64.dp else sizeDp)
                    .graphicsLayer { rotationZ = shipSpinDeg * 0.25f },
              )
            },
            onClick = {
              selectedCardIndex = stationIdx
              onInspectCodexStage(
                OverwatchCircularPrompt.InfoStageInspect(
                  kicker = "ARENA HAZARD",
                  title = "ARMED ORBITAL STATIONS",
                  badge = "10-HIT NOVA",
                  summary =
                    "Absorbs 10 weapon hits or triggers immediately on Gravity Rift implosion to unleash a 16-bolt 360-degree Defense Nova.",
                  tacticalNote =
                    "Eliminating an opponent with a triggered Defense Nova awards +10% Resonance credit; catching yourself in your own trigger incurs a -15% self-backfire penalty.",
                  accentHex = 0xFFFACC15L,
                  obstacleStyleOrdinal = SpaceObstacleStyle.ORBITAL_STATION.ordinal,
                )
              )
            },
          )
        }
      }
    }
  }
}
