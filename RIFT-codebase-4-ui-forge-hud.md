# RIFT — Codebase Snapshot (Volume 4: Star Forge, HUD, Assets & Auxiliary UI • Build #428 • v1.0.428 • CI Run #400)

## Source Code Files

### FILE: app/src/main/assets/index.html
```
<!-- Unused -->

```

### FILE: app/src/main/java/com/example/ui/AuthScreen.kt
```
package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Matrix
import android.graphics.RectF
import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.NetworkConnectivityMonitor
import com.example.engine.RiftSpriteBaker
import com.example.engine.RiftVisualForgeState
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

fun attemptAutoSignIn(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onUnauthenticated: () -> Unit,
  scope: CoroutineScope,
) {
  if (runCatching { Firebase.auth.currentUser }.getOrNull() != null) {
    onAuthSuccess()
    return
  }
  val activityContext = context.findActivity() ?: context
  val clientId =
    try {
      context.getString(R.string.default_web_client_id).trim()
    } catch (e: Exception) {
      onUnauthenticated()
      return
    }
  if (clientId.isBlank() || clientId.startsWith("000000000000-placeholder")) {
    onUnauthenticated()
    return
  }

  val request =
    try {
      val googleIdOption =
        GetGoogleIdOption.Builder()
          .setFilterByAuthorizedAccounts(true)
          .setServerClientId(clientId)
          .setAutoSelectEnabled(true)
          .build()
      GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    } catch (t: Throwable) {
      onUnauthenticated()
      return
    }

  scope.launch {
    try {
      val result = credentialManager.getCredential(activityContext, request)
      val credential = result.credential
      if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        Firebase.auth.signInWithCredential(authCredential).await()
        onAuthSuccess()
      } else {
        onUnauthenticated()
      }
    } catch (t: CancellationException) {
      onUnauthenticated()
      throw t
    } catch (t: Throwable) {
      onUnauthenticated()
    }
  }
}

fun onGoogleSignInClicked(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onAuthError: (String) -> Unit,
  scope: CoroutineScope,
  onAuthCancelled: () -> Unit = {},
) {
  if (
    !NetworkConnectivityMonitor.isCurrentlyOnline(context) &&
      runCatching { Firebase.auth.currentUser }.getOrNull() != null
  ) {
    onAuthSuccess()
    return
  }
  val activityContext = context.findActivity() ?: context
  val clientId =
    try {
      context.getString(R.string.default_web_client_id).trim()
    } catch (e: Exception) {
      onAuthError(
        "Google Sign-In configuration missing: default_web_client_id was not found in this build. Tap Play as Drifter below to play right away."
      )
      return
    }

  if (clientId.isBlank() || clientId.startsWith("000000000000-placeholder")) {
    onAuthError(
      "Google Sign-In is not configured on this build yet (missing Web Client ID). Set RIFT_WEB_CLIENT_ID in build secrets, or tap Play as Drifter below to play right away."
    )
    return
  }

  val request =
    try {
      val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
      GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    } catch (t: Throwable) {
      Log.e("Auth", "Failed to build Google Sign-In request", t)
      onAuthError(
        "Could not start Google Sign-In (${t.localizedMessage ?: "invalid client configuration"}). Tap Play as Drifter below to play right away."
      )
      return
    }

  scope.launch {
    try {
      val result = credentialManager.getCredential(activityContext, request)
      val credential = result.credential
      if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        Firebase.auth.signInWithCredential(authCredential).await()
        onAuthSuccess()
      } else {
        onAuthError(
          "Google Sign-In returned an unrecognized credential type (${credential.type}). Tap Sign In with Google to retry, or tap Play as Drifter below."
        )
      }
    } catch (e: GetCredentialCancellationException) {
      val detail = e.localizedMessage?.trim().orEmpty()
      Log.w("Auth", "Google Sign-In cancelled or dismissed: $detail", e)
      val cancelFeedback =
        if (
          detail.isNotBlank() &&
            !detail.contains("cancelled by the user", ignoreCase = true) &&
            !detail.contains("canceled", ignoreCase = true)
        ) {
          "Google Sign-In was cancelled ($detail). Tap Sign In with Google to retry, or tap Play as Drifter below."
        } else {
          "Google Sign-In was cancelled or could not verify this build's Google OAuth setup. Tap Sign In with Google to retry, or tap Play as Drifter below."
        }
      onAuthCancelled()
      onAuthError(cancelFeedback)
    } catch (e: NoCredentialException) {
      Log.w("Auth", "No Google credentials available: ${e.message}", e)
      onAuthError(
        "No authorized Google account was available on this device (or OAuth SHA-1 / Web Client ID is not linked yet). Add a Google account in Android Settings, or tap Play as Drifter below."
      )
    } catch (e: GetCredentialException) {
      val detail = e.localizedMessage?.trim().orEmpty()
      Log.e("Auth", "Google Credential Manager error (${e.type}): $detail", e)
      val offlineHint =
        if (!NetworkConnectivityMonitor.isCurrentlyOnline(context)) {
          "Device appears offline. Connect to the internet to sign in with Google, or tap Play as Drifter below."
        } else {
          "Google Sign-In could not complete (${detail.ifBlank { e.type }}). Tap Sign In with Google to retry, or tap Play as Drifter below."
        }
      onAuthError(offlineHint)
    } catch (e: CancellationException) {
      onAuthCancelled()
      throw e
    } catch (t: Throwable) {
      val detail = t.localizedMessage?.trim().orEmpty()
      Log.e("Auth", "Google Sign-In failed", t)
      val friendlyMsg =
        when {
          com.example.RiftApplication.isUsingFallbackFirebase ||
            detail.contains("API key not valid", ignoreCase = true) ||
            detail.contains("rift-offline-fallback", ignoreCase = true) ->
            "Google account selected, but cloud Firebase credentials (google-services.json) are not bundled in this build. Set GOOGLE_SERVICES_JSON in GitHub Secrets, or tap Play as Drifter below to play."
          !NetworkConnectivityMonitor.isCurrentlyOnline(context) ->
            "Device is currently offline. Connect to the internet to complete Google Sign-In, or tap Play as Drifter below."
          else ->
            "Google Sign-In failed: ${detail.ifBlank { t::class.java.simpleName }}. Tap Sign In with Google to retry, or tap Play as Drifter below."
        }
      onAuthError(friendlyMsg)
    }
  }
}

fun signOut(
  credentialManager: CredentialManager,
  scope: CoroutineScope,
  onSignOutComplete: () -> Unit = {},
) {
  scope.launch {
    withContext(NonCancellable) {
      try {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
      } catch (e: Exception) {
        Log.w("Auth", "Failed to clear credential state: ${e.message}")
      } finally {
        Firebase.auth.signOut()
        onSignOutComplete()
      }
    }
  }
}

@Composable
fun AuthScreen(
  onAuthSuccess: () -> Unit,
  onPlayAsGuest: () -> Unit = {},
  onOpenChangelog: () -> Unit = {},
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager =
    remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  val scrollState = rememberScrollState()
  val isOnline by
    remember(context) { NetworkConnectivityMonitor.observeOnlineState(context) }
      .collectAsState(initial = NetworkConnectivityMonitor.isCurrentlyOnline(context))

  val startGoogleSignIn: () -> Unit = {
    val cm = credentialManager
    if (cm == null) {
      isLoading = false
      errorMessage =
        "Google Credential Manager is unavailable on this device. Tap Play as Drifter below to play right away."
    } else {
      errorMessage = null
      isLoading = true
      onGoogleSignInClicked(
        context = context,
        credentialManager = cm,
        onAuthSuccess = {
          isLoading = false
          errorMessage = null
          onAuthSuccess()
        },
        onAuthError = { msg ->
          isLoading = false
          errorMessage = msg
        },
        scope = coroutineScope,
        onAuthCancelled = {
          isLoading = false
          if (errorMessage.isNullOrBlank()) {
            errorMessage =
              "Google Sign-In was cancelled or dismissed. Tap Sign In with Google to retry, or tap Play as Drifter below."
          }
        },
      )
    }
  }

  LaunchedEffect(Unit) {
    if (runCatching { Firebase.auth.currentUser }.getOrNull() != null) {
      onAuthSuccess()
    }
  }

  Box(
    modifier = Modifier.fillMaxSize().background(Color(0xFF02050B)),
    contentAlignment = Alignment.Center,
  ) {
    // RIFT Title Artwork atmospheric backdrop + translucent #02050B vignette
    Image(
      painter = painterResource(id = R.drawable.rift_title_loading),
      contentDescription = "RIFT Title Artwork",
      contentScale = ContentScale.Crop,
      alpha = 0.36f,
      modifier = Modifier.fillMaxSize(),
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      drawRect(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0x9E08162E), Color(0xC9040A16), Color(0xE802050B)),
            center = Offset(w * 0.34f, h * 0.50f),
            radius = maxOf(w, h) * 0.80f,
          )
      )
      val starCount = 46
      for (i in 0 until starCount) {
        val hx = ((i * 73856093) xor 0x5A17) and 0xFFFF
        val hy = ((i * 19349663) xor 0x2F91) and 0xFFFF
        val sx = (hx / 65535f) * w
        val sy = (hy / 65535f) * h
        val starCol =
          when {
            i % 7 == 0 -> Color(0xFF00F5D4).copy(alpha = 0.42f)
            i % 5 == 0 -> Color(0xFFFACC15).copy(alpha = 0.36f)
            else -> Color(0xFFCBD5E1).copy(alpha = 0.28f)
          }
        val r = if (i % 6 == 0) 1.6.dp.toPx() else 1.0.dp.toPx()
        drawCircle(color = starCol, radius = r, center = Offset(sx, sy))
      }
    }

    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 14.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      val viewportMaxHeight = maxHeight
      val aspect = if (viewportMaxHeight.value > 0f) maxWidth.value / viewportMaxHeight.value else 1.6f
      val isWideLandscape = maxWidth >= 560.dp && aspect >= 1.15f
      val isUltraCompactHeight = viewportMaxHeight < 410.dp
      val cardMaxWidth = if (maxWidth >= 1000.dp) 980.dp else 940.dp

      Surface(
        modifier =
          Modifier.widthIn(max = cardMaxWidth)
            .fillMaxWidth()
            .then(
              if (isWideLandscape && !isUltraCompactHeight) {
                Modifier.heightIn(max = (maxHeight * 0.94f).coerceAtMost(540.dp))
              } else {
                Modifier.heightIn(max = maxHeight * 0.96f)
              }
            )
            .border(
              1.2.dp,
              Brush.linearGradient(
                listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFFACC15))
              ),
              RoundedCornerShape(14.dp),
            ),
        color = Color(0xEE060D1A),
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 10.dp,
      ) {
        Box(modifier = Modifier.fillMaxWidth()) {
          // Sci-Fi Command Tablet chamfer/corner registration brackets
          Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 1.8.dp.toPx()
            val inset = 5.dp.toPx()
            val arm = 20.dp.toPx()
            val cyan = Color(0xFF00F5D4)
            val gold = Color(0xFFFACC15)
            drawLine(cyan, Offset(inset, inset), Offset(inset + arm, inset), stroke)
            drawLine(cyan, Offset(inset, inset), Offset(inset, inset + arm), stroke)
            drawLine(gold, Offset(size.width - inset - arm, inset), Offset(size.width - inset, inset), stroke)
            drawLine(gold, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), stroke)
            drawLine(gold, Offset(inset, size.height - inset - arm), Offset(inset, size.height - inset), stroke)
            drawLine(gold, Offset(inset, size.height - inset), Offset(inset + arm, size.height - inset), stroke)
            drawLine(
              cyan,
              Offset(size.width - inset - arm, size.height - inset),
              Offset(size.width - inset, size.height - inset),
              stroke,
            )
            drawLine(
              cyan,
              Offset(size.width - inset, size.height - inset - arm),
              Offset(size.width - inset, size.height - inset),
              stroke,
            )
          }

          val bodyModifier =
            if (!isWideLandscape || isUltraCompactHeight) {
              Modifier.fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
            } else {
              Modifier.fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp)
            }

          Column(
            modifier = bodyModifier,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // TOP TABLET HEADER STRIP
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(Color(0xFF081326))
                  .border(1.dp, Color(0x3D38BDF8), RoundedCornerShape(10.dp))
                  .padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                NexusMergedBrandEmblem(modifier = Modifier.size(28.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = stringResource(R.string.auth_title),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.0.sp,
                    maxLines = 1,
                  )
                  Text(
                    text = "// THRESHOLD DYNAMICS STUDIO, LLC",
                    color = Color(0xFFFACC15),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              Spacer(modifier = Modifier.width(8.dp))

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                val netColor = if (isOnline) Color(0xFF10B981) else Color(0xFFF59E0B)
                val netBg = if (isOnline) Color(0x2610B981) else Color(0x2EF59E0B)
                Row(
                  modifier =
                    Modifier.clip(RoundedCornerShape(8.dp))
                      .background(netBg)
                      .border(1.dp, netColor, RoundedCornerShape(8.dp))
                      .padding(horizontal = 8.dp, vertical = 5.dp)
                      .testTag("auth_network_status_badge"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Canvas(modifier = Modifier.size(7.dp)) {
                    drawCircle(color = netColor)
                  }
                  Text(
                    text = if (isOnline) "ONLINE" else "OFFLINE",
                    color = netColor,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }

                Button(
                  onClick = onOpenChangelog,
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = Color(0xFF0B1C32),
                      contentColor = Color(0xFF00F5D4),
                    ),
                  border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .heightIn(min = 36.dp)
                      .testTag("auth_changelog_button"),
                ) {
                  Icon(
                    imageVector = RiftAuthIcons.Terminal,
                    contentDescription = "Patch Log",
                    tint = Color(0xFF00F5D4),
                    modifier = Modifier.size(14.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "[ BUILD #$CURRENT_RIFT_BUILD_VERSION PATCH LOG ]",
                    fontSize = 9.8.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                  )
                }
              }
            }

            // 2-COLUMN SCI-FI COMMAND TABLET DECK (Left: Live Safe-Harbor Showcase | Right: Briefing & Auth)
            if (isWideLandscape) {
              val showcaseMaxH = (viewportMaxHeight * 0.66f).coerceIn(185.dp, 310.dp)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                AuthSafeHarborRadarShowcase(
                  modifier =
                    Modifier.weight(0.46f)
                      .heightIn(min = 180.dp, max = showcaseMaxH)
                      .fillMaxWidth()
                )
                AuthCommandBriefingColumn(
                  modifier =
                    Modifier.weight(0.54f)
                      .then(if (isUltraCompactHeight) Modifier else Modifier.verticalScroll(scrollState)),
                  isOnline = isOnline,
                  isLoading = isLoading,
                  errorMessage = errorMessage,
                  onSignInGoogle = startGoogleSignIn,
                  onEnterDrifter = onPlayAsGuest,
                )
              }
            } else {
              val portraitShowcaseH = (viewportMaxHeight * 0.28f).coerceIn(160.dp, 225.dp)
              AuthSafeHarborRadarShowcase(
                modifier =
                  Modifier.fillMaxWidth()
                    .height(portraitShowcaseH)
              )
              AuthCommandBriefingColumn(
                modifier = Modifier.fillMaxWidth(),
                isOnline = isOnline,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onSignInGoogle = startGoogleSignIn,
                onEnterDrifter = onPlayAsGuest,
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Left Column (`weight(0.46f)`): Live Gameplay-Honest Circular Safe-Harbor Radar Showcase.
 * Renders a round rippling cyan/gold digitized aperture framing the real `5x` `Rift Station`
 * sprite (`RiftSpriteBaker.safeZoneStationBitmap` + `drawSafeZoneStationHoloRing`) and
 * 3 real `128x128` ship sprites (`getShipSprite`) banking along orbital patrol arcs with thruster trails.
 */
@Composable
private fun AuthSafeHarborRadarShowcase(modifier: Modifier = Modifier) {
  val headless = remember { isHeadlessGlEnvironment() }
  val visualRev = RiftVisualForgeState.visualRevision
  val spriteRev = RiftSpriteBaker.spriteVisualRevision
  val customVer = RiftSpriteBaker.customShip9Version

  val orbitPhaseRad =
    if (headless) {
      0.85f
    } else {
      val transition = rememberInfiniteTransition(label = "auth_safe_harbor_showcase")
      val p by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = (2.0 * PI).toFloat(),
          animationSpec = infiniteRepeatable(tween(9600, easing = LinearEasing), RepeatMode.Restart),
          label = "auth_orbit_rad",
        )
      p
    }

  val stationBmp = remember(visualRev, spriteRev) { RiftSpriteBaker.safeZoneStationBitmap }
  val patrolShip1 = remember(customVer, visualRev, spriteRev) { RiftSpriteBaker.getShipSprite(1, isAllied = true, isHitFlashing = false) }
  val patrolShip2 = remember(customVer, visualRev, spriteRev) { RiftSpriteBaker.getShipSprite(5, isAllied = true, isHitFlashing = false) }
  val patrolShip3 = remember(customVer, visualRev, spriteRev) { RiftSpriteBaker.getShipSprite(9, isAllied = false, isHitFlashing = false) }
  val shipMatrix = remember { Matrix() }
  val stationRect = remember { RectF() }

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xFF040A16))
        .border(1.dp, Color(0x3838BDF8), RoundedCornerShape(12.dp))
        .padding(6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxHeight().aspectRatio(1f, matchHeightConstraintsFirst = true)) {
      val w = size.width
      val h = size.height
      if (w <= 8f || h <= 8f) return@Canvas
      val cx = w * 0.5f
      val cy = h * 0.5f
      val center = Offset(cx, cy)
      val apertureR = (min(w, h) * 0.41f).coerceAtLeast(36f)
      val timeSec = (orbitPhaseRad / (2f * PI.toFloat())) * 9.6f

      // 1. Deep Safe-Harbor abyssal space inside the circular Overwatch aperture
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFF0A1D3B), Color(0xFF050E20), Color(0xFF020611)),
            center = center,
            radius = apertureR,
          ),
        radius = apertureR,
        center = center,
      )

      // Subtle tactical polar radar rings & crosshairs
      val gridColor = Color(0xFF38BDF8).copy(alpha = 0.14f)
      drawCircle(gridColor, radius = apertureR * 0.42f, center = center, style = Stroke(width = 1.dp.toPx()))
      drawCircle(gridColor, radius = apertureR * 0.72f, center = center, style = Stroke(width = 1.dp.toPx()))
      drawLine(gridColor, Offset(cx - apertureR * 0.92f, cy), Offset(cx + apertureR * 0.92f, cy), strokeWidth = 0.9.dp.toPx())
      drawLine(gridColor, Offset(cx, cy - apertureR * 0.92f), Offset(cx, cy + apertureR * 0.92f), strokeWidth = 0.9.dp.toPx())

      // 8 Radial Cyan/Gold Safe-Zone Stabilizer Beams bracing the Safe Harbor perimeter
      val safeShieldR = apertureR * 0.86f
      for (b in 0 until 8) {
        val bAng = (b * PI * 0.25).toFloat() + sin(orbitPhaseRad) * 0.02f
        val innerPt = Offset(cx + cos(bAng) * (apertureR * 0.22f), cy + sin(bAng) * (apertureR * 0.22f))
        val outerPt = Offset(cx + cos(bAng) * safeShieldR, cy + sin(bAng) * safeShieldR)
        drawLine(
          brush =
            Brush.linearGradient(
              listOf(Color(0x99FACC15), Color(0xAA00F5D4), Color(0x2238BDF8)),
              start = innerPt,
              end = outerPt,
            ),
          start = innerPt,
          end = outerPt,
          strokeWidth = 1.6.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }
      drawCircle(
        color = Color(0xFF00F5D4).copy(alpha = 0.55f),
        radius = safeShieldR,
        center = center,
        style = Stroke(width = 1.6.dp.toPx()),
      )

      // 2. Real 5x Rift Station Sprite + Revolving Ops Holo-Ring + 3 Real 128x128 Patrol Ships
      val stationR = apertureR * 0.34f
      val patrolSpecs =
        arrayOf(
          Triple(patrolShip1, apertureR * 0.58f, orbitPhaseRad),
          Triple(patrolShip2, apertureR * 0.73f, -orbitPhaseRad * 1.0f + 2.15f),
          Triple(patrolShip3, apertureR * 0.66f, orbitPhaseRad * 1.0f + 4.20f),
        )

      // Draw curved cyan/gold thruster wakes first (under hulls)
      patrolSpecs.forEachIndexed { idx, (_, orbitR, angRad) ->
        val dirSign = if (idx == 1) -1f else 1f
        val trailColor = if (idx == 2) Color(0xFFFACC15) else Color(0xFF00F5D4)
        val segments = 8
        for (s in 0 until segments) {
          val a0 = angRad - dirSign * (s * 0.065f)
          val a1 = angRad - dirSign * ((s + 1) * 0.065f)
          val frac = 1f - (s / segments.toFloat())
          drawLine(
            color = trailColor.copy(alpha = 0.58f * frac),
            start = Offset(cx + cos(a0) * orbitR, cy + sin(a0) * orbitR),
            end = Offset(cx + cos(a1) * orbitR, cy + sin(a1) * orbitR),
            strokeWidth = (3.4f * frac).dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }

      drawIntoCanvas { composeCanvas ->
        val nc = composeCanvas.nativeCanvas
        // Center 5x Rift Station
        nc.save()
        nc.translate(cx, cy)
        nc.rotate((orbitPhaseRad * 180f / PI.toFloat()) * 0.25f)
        stationRect.set(-stationR, -stationR, stationR, stationR)
        nc.drawBitmap(stationBmp, null, stationRect, null)
        nc.restore()

        // Shrunk 3D-tilted revolving cyan/gold Ops Holo-Ring
        RiftSpriteBaker.drawSafeZoneStationHoloRing(
          c = nc,
          cx = cx,
          cy = cy,
          stationRadius = stationR,
          timeSec = timeSec,
          isLockedOut = false,
          alphaScale = 1f,
        )

        // 3 Real 128x128 Ship Sprites banking along orbital patrol arcs
        val shipRenderSize = (apertureR * 0.22f).coerceAtLeast(18f)
        patrolSpecs.forEachIndexed { idx, (bmp, orbitR, angRad) ->
          val dirSign = if (idx == 1) -1f else 1f
          val sx = cx + cos(angRad) * orbitR
          val sy = cy + sin(angRad) * orbitR
          // Tangent heading (+ slight inward bank toward station)
          val headingRad = angRad + dirSign * (PI.toFloat() * 0.5f) - dirSign * 0.12f
          val halfBmp = bmp.width * 0.5f
          val drawScale = shipRenderSize / bmp.width.toFloat()
          shipMatrix.reset()
          shipMatrix.postTranslate(-halfBmp, -halfBmp)
          shipMatrix.postScale(drawScale, drawScale)
          shipMatrix.postRotate(headingRad * 180f / PI.toFloat())
          shipMatrix.postTranslate(sx, sy)
          nc.drawBitmap(bmp, shipMatrix, null)
        }
      }

      // 3. Mask #060D1A tablet glass outside aperture & draw Round Rippling Polar Digitization Rings
      val outerMask =
        Path().apply {
          fillType = PathFillType.EvenOdd
          addRect(Rect(0f, 0f, w, h))
          addOval(Rect(cx - apertureR, cy - apertureR, cx + apertureR, cy + apertureR))
        }
      drawPath(outerMask, color = Color(0xFF060D1A))

      val numBands = 6
      val numSegs = 40
      val segSweepDeg = 360f / numSegs.toFloat()
      val segGapDeg = 1.5f
      val borderSw = 0.9.dp.toPx()

      for (band in 0 until numBands) {
        val outerFrac = 1.20f - band * 0.038f
        val innerFrac = outerFrac - 0.032f
        val rMid = apertureR * ((outerFrac + innerFrac) * 0.5f)
        val bandThickness = (apertureR * (outerFrac - innerFrac)).coerceAtLeast(1.4f)
        val arcRect = Rect(cx - rMid, cy - rMid, cx + rMid, cy + rMid)
        val keepThreshold = 1.0f - band * 0.16f

        for (seg in 0 until numSegs) {
          val hash = ((band * 73856093) xor (seg * 19349663)) and 0xFF
          val normHash = hash / 255f
          val segAng = ((seg + 0.5f) / numSegs.toFloat()) * (2f * PI.toFloat())
          val inwardWave = 0.5f + 0.5f * sin(band * 0.95f - orbitPhaseRad * 3.0f + sin(segAng * 3f) * 0.5f)
          if (normHash > keepThreshold + inwardWave * 0.12f) continue

          val startDeg = seg * segSweepDeg + segGapDeg * 0.5f
          val sweepDeg = (segSweepDeg - segGapDeg).coerceAtLeast(1.2f)
          val cyanLit = (0.5f + 0.5f * cos(segAng - orbitPhaseRad)).pow(2.0f)
          val goldLit = (0.5f + 0.5f * cos(segAng + orbitPhaseRad * 0.7f - 1.8f)).pow(2.4f)
          val litAlpha = ((0.18f + 0.52f * cyanLit + 0.38f * goldLit) * inwardWave).coerceIn(0.08f, 0.82f)
          val cellColor = if (goldLit > cyanLit * 1.06f) Color(0xFFFACC15) else Color(0xFF00F5D4)

          drawArc(
            color = cellColor.copy(alpha = litAlpha * (1f - band * 0.10f).coerceAtLeast(0.25f)),
            startAngle = startDeg,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = arcRect.topLeft,
            size = arcRect.size,
            style = Stroke(width = if (band >= 4) borderSw * 1.2f else borderSw, cap = StrokeCap.Butt),
          )
        }
      }

      rotate(degrees = (orbitPhaseRad * 180f / PI.toFloat())) {
        drawCircle(
          brush =
            Brush.sweepGradient(
              0.00f to Color(0xFF00F5D4),
              0.25f to Color(0xFF38BDF8).copy(alpha = 0.48f),
              0.50f to Color(0xFFFACC15),
              0.75f to Color(0xFF1E293B).copy(alpha = 0.50f),
              1.00f to Color(0xFF00F5D4),
              center = center,
            ),
          radius = apertureR,
          center = center,
          style = Stroke(width = 1.7.dp.toPx()),
        )
      }
    }

    // Compact live telemetry label pinned at bottom of showcase
    Box(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .padding(bottom = 4.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(Color(0xE6060D1A))
          .border(0.9.dp, Color(0x8800F5D4), RoundedCornerShape(6.dp))
          .padding(horizontal = 8.dp, vertical = 2.5.dp)
    ) {
      Text(
        text = "RIFT STATION • SANCTUARY",
        color = Color(0xFF00F5D4),
        fontSize = 8.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
      )
    }
  }
}

/**
 * Right Column (`weight(0.54f)`): Plain-English Briefing, Tagline #2 & Auth Actions.
 */
@Composable
private fun AuthCommandBriefingColumn(
  modifier: Modifier = Modifier,
  isOnline: Boolean = true,
  isLoading: Boolean,
  errorMessage: String?,
  onSignInGoogle: () -> Unit,
  onEnterDrifter: () -> Unit,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Text(
        text = "Fast-Paced Competitive 2.5D Space Dogfighter",
        color = Color.White,
        fontSize = 14.0.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
      )
      Text(
        text = "Solo • Syndicate • Squadron — 6 Competitive Modes + Custom Arenas",
        color = Color(0xFF38BDF8),
        fontSize = 10.2.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
      )
      Text(
        text = stringResource(R.string.auth_tagline_two),
        color = Color(0xFFFACC15),
        fontSize = 10.6.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Monospace,
      )
    }

    if (!isOnline) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x26F59E0B))
            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
      ) {
        Text(
          text = "OFFLINE MODE READY — Practice Rift, Custom Arenas & Bot Matches work offline.",
          color = Color(0xFFFDE68A),
          fontSize = 9.8.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
        )
      }
    }

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xD9091528))
          .border(1.dp, Color(0x4738BDF8), RoundedCornerShape(10.dp))
          .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      AuthTelemetryRow(
        iconSlot = { NexusMergedBrandEmblem(modifier = Modifier.size(16.dp)) },
        text = stringResource(R.string.auth_feature_physics),
      )
      AuthTelemetryRow(
        iconSlot = { ResonanceCrestIcon(sizeDp = 16.dp) },
        text = stringResource(R.string.auth_feature_ships),
      )
      AuthTelemetryRow(
        iconSlot = { RiftShardGemIcon(sizeDp = 16.dp) },
        text = stringResource(R.string.auth_feature_cloud),
      )
    }

    if (errorMessage != null) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x33FF3B4E))
            .border(1.dp, Color(0xFFFF3B4E), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
      ) {
        Text(
          text = errorMessage,
          color = Color(0xFFFF6B7A),
          fontSize = 10.5.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().testTag("auth_error_text"),
        )
      }
    }

    Button(
      onClick = onSignInGoogle,
      enabled = !isLoading,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = Color(0xFF00F5D4),
          contentColor = Color(0xFF030A14),
        ),
      shape = RoundedCornerShape(10.dp),
      modifier =
        Modifier.fillMaxWidth()
          .minimumInteractiveComponentSize()
          .height(48.dp)
          .testTag("google_sign_in_button"),
    ) {
      if (isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(20.dp),
          color = Color(0xFF030A14),
          strokeWidth = 2.5.dp,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.signing_in),
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
        )
      } else {
        Text(
          text = stringResource(R.string.sign_in_with_google),
          fontSize = 12.2.sp,
          fontWeight = FontWeight.Black,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Button(
      onClick = onEnterDrifter,
      enabled = !isLoading,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = Color(0xFF0D1D34),
          contentColor = Color(0xFFFACC15),
        ),
      border = BorderStroke(1.4.dp, Color(0xFFFACC15)),
      shape = RoundedCornerShape(10.dp),
      modifier =
        Modifier.fillMaxWidth()
          .minimumInteractiveComponentSize()
          .height(48.dp)
          .testTag("skip_sign_in_guest_button"),
    ) {
      Icon(
        imageVector = RiftAuthIcons.WingChevron,
        contentDescription = "Enter as RFT Drifter",
        tint = Color(0xFFFACC15),
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.enter_as_drifter),
        fontSize = 11.8.sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AuthTelemetryRow(
  iconSlot: @Composable () -> Unit,
  text: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
      iconSlot()
    }
    Text(
      text = text,
      color = Color(0xFFE2E8F0),
      fontSize = 11.0.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = FontFamily.Monospace,
      lineHeight = 14.sp,
    )
  }
}

private object RiftAuthIcons {
  val WingChevron: ImageVector by lazy {
    ImageVector.Builder(
        name = "NexusWingChevron",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
      )
      .apply {
        path(fill = SolidColor(Color.White)) {
          moveTo(4.5f, 5f)
          lineTo(12.8f, 12f)
          lineTo(4.5f, 19f)
          lineTo(7.9f, 19f)
          lineTo(16.2f, 12f)
          lineTo(7.9f, 5f)
          close()
          moveTo(13.2f, 5f)
          lineTo(20.5f, 12f)
          lineTo(13.2f, 19f)
          lineTo(16.0f, 19f)
          lineTo(23.0f, 12f)
          lineTo(16.0f, 5f)
          close()
        }
      }
      .build()
  }

  val Terminal: ImageVector by lazy {
    ImageVector.Builder(
        name = "NexusTerminalLog",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
      )
      .apply {
        path(fill = SolidColor(Color.White)) {
          moveTo(4f, 4f)
          horizontalLineTo(20f)
          verticalLineTo(20f)
          horizontalLineTo(4f)
          close()
          moveTo(6f, 7f)
          verticalLineTo(17f)
          horizontalLineTo(18f)
          verticalLineTo(7f)
          close()
          moveTo(8f, 9.5f)
          lineTo(11.5f, 12f)
          lineTo(8f, 14.5f)
          verticalLineTo(12.8f)
          lineTo(9.4f, 12f)
          lineTo(8f, 11.2f)
          close()
          moveTo(12.5f, 13.5f)
          horizontalLineTo(16.5f)
          verticalLineTo(15f)
          horizontalLineTo(12.5f)
          close()
        }
      }
      .build()
  }
}

```

### FILE: app/src/main/java/com/example/ui/CodexModal.kt
```
package com.example.ui

/**
 * Retired in BUILD #145.
 * Live Rift Codex & Tactical Handbook now runs inside OrbitalHubSpatialStage
 * via CodexSideBay (RiftLiveSubBays.kt) and the circular Overwatch lens (NexusAiConsoleModal.kt).
 */

```

### FILE: app/src/main/java/com/example/ui/DossierModal.kt
```
package com.example.ui

/**
 * Retired in BUILD #141.
 * Live Pilot Dossier and survival telemetry now run inside OrbitalHubSpatialStage
 * via PilotDossierSideBay (RiftLiveSubBays.kt) and circular Overwatch sheets.
 */

```

### FILE: app/src/main/java/com/example/ui/HangarModal.kt
```
package com.example.ui

/**
 * Retired in BUILD #141.
 * Live Hangar Deck and Rift Frame Drydock now run inside OrbitalHubSpatialStage
 * via HangarDeckSideBay and RiftFrameLoadoutSideBay (RiftHubCardsAndStoreBays.kt).
 * ShipSpritePreview has been hoisted to RiftHubCardsAndStoreBays.kt.
 */

```

### FILE: app/src/main/java/com/example/ui/MatchmakingQueueViewModel.kt
```
package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LivePilotState
import com.example.engine.RankedGameMode
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftGameEngine
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MatchmakingQueueStatus {
  IDLE,
  SEARCHING_BALANCED,
  EXPANDING_BRACKET,
  MATCH_FOUND,
  CANCELLED,
  TIMED_OUT,
}

data class LobbyPilotEntry(
  val uid: String,
  val callsign: String,
  val syndicateTag: String,
  val armadaName: String,
  val shipId: Int,
  val resonance: Int,
  val isLocalPilot: Boolean,
  val isWingmate: Boolean,
  val isEligibleOpponent: Boolean,
)

data class MatchmakingQueueUiState(
  val status: MatchmakingQueueStatus = MatchmakingQueueStatus.IDLE,
  val modeTitle: String = "",
  val riftLabel: String = "",
  val targetSectorKey: String = "",
  val rankedMode: RankedGameMode = RankedGameMode.SECTOR_CONVERGENCE,
  val requiresOpponentTeam: Boolean = false,
  val teamAvgResonance: Int = 0,
  val elapsedSec: Float = 0f,
  val maxDurationSec: Float = MAX_QUEUE_DURATION_SEC,
  val lobbyPilots: List<LobbyPilotEntry> = emptyList(),
  val eligibleOpponentCount: Int = 0,
  val balancedOpponentCount: Int = 0,
  val noticeMessage: String? = null,
) {
  val isQueueActive: Boolean
    get() =
      status == MatchmakingQueueStatus.SEARCHING_BALANCED ||
        status == MatchmakingQueueStatus.EXPANDING_BRACKET

  val remainingSec: Float
    get() = (maxDurationSec - elapsedSec).coerceIn(0f, maxDurationSec)

  val progressFraction: Float
    get() = (elapsedSec / maxDurationSec.coerceAtLeast(0.1f)).coerceIn(0f, 1f)

  val statusTransitionLabel: String
    get() =
      when (status) {
        MatchmakingQueueStatus.SEARCHING_BALANCED -> "BALANCED WINDOW (+/- 250 RESONANCE)"
        MatchmakingQueueStatus.EXPANDING_BRACKET -> "OPEN BRACKET (ACCEPTING ANY AVAILABLE TEAM)"
        MatchmakingQueueStatus.MATCH_FOUND -> "MATCH LOCKED // ENTERING RIFT"
        MatchmakingQueueStatus.CANCELLED -> "QUEUE CANCELLED"
        MatchmakingQueueStatus.TIMED_OUT -> "NO OTHER AVAILABLE TEAMS"
        MatchmakingQueueStatus.IDLE -> "STANDBY"
      }

  companion object {
    const val MAX_QUEUE_DURATION_SEC = 15.0f
    const val BRACKET_EXPANSION_SEC = 7.5f
    const val BALANCED_RESONANCE_WINDOW = 250
  }
}

/**
 * Lifecycle-aware ViewModel managing Ranked Resonance matchmaking queue state,
 * live lobby pilot tracking, Resonance bracket expansion (0-7.5s +/-250 RES -> 7.5-15.0s Open),
 * and clean status transitions (IDLE -> SEARCHING_BALANCED -> EXPANDING_BRACKET -> MATCH_FOUND / CANCELLED / TIMED_OUT).
 */
class MatchmakingQueueViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(MatchmakingQueueUiState())
  val uiState: StateFlow<MatchmakingQueueUiState> = _uiState.asStateFlow()

  private var queueTimerJob: Job? = null
  private var pendingLaunchAction: (() -> Unit)? = null
  private var pendingTimeoutNoticeCallback: ((String) -> Unit)? = null

  private var latestUserId: String = ""
  private var latestCallsign: String = "COMMANDER"
  private var latestSyndicateTag: String = ""
  private var latestArmadaName: String = ""
  private var latestShipId: Int = 1
  private var latestLocalResonance: Int = 0
  private var latestIsDeviceOnline: Boolean = true
  private var latestMergedPilots: List<LivePilotState> = emptyList()

  /**
   * Streams live local & remote pilot presence into the matchmaking state machine so lobby
   * rosters, Strike Wing Resonance averages, and opponent match checks react in real time.
   */
  fun updateLobbySnapshot(
    currentUserId: String,
    localCallsign: String,
    localSyndicateTag: String,
    localArmadaName: String,
    localShipId: Int,
    localLiveResonance: Int,
    isDeviceOnline: Boolean,
    mergedLivePilots: List<LivePilotState>,
  ) {
    latestUserId = currentUserId
    latestCallsign = localCallsign.ifBlank { "PILOT" }
    latestSyndicateTag = RiftGameEngine.cleanTag(localSyndicateTag)
    latestArmadaName = localArmadaName.trim()
    latestShipId = localShipId.coerceIn(1, 10)
    latestLocalResonance = localLiveResonance.coerceAtLeast(0)
    latestIsDeviceOnline = isDeviceOnline
    latestMergedPilots = mergedLivePilots

    val cur = _uiState.value
    if (!cur.isQueueActive) return

    val computed =
      evaluateLobbyForTarget(
        targetSectorKey = cur.targetSectorKey,
        rankedMode = cur.rankedMode,
      )

    _uiState.value =
      cur.copy(
        teamAvgResonance = computed.teamAvgResonance,
        lobbyPilots = computed.lobbyPilots,
        eligibleOpponentCount = computed.eligibleOpponentCount,
        balancedOpponentCount = computed.balancedOpponentCount,
      )

    val readyToMatchNow =
      when (cur.status) {
        MatchmakingQueueStatus.SEARCHING_BALANCED -> computed.balancedOpponentCount > 0
        MatchmakingQueueStatus.EXPANDING_BRACKET -> computed.eligibleOpponentCount > 0
        else -> false
      }
    if (readyToMatchNow) {
      completeMatchFoundAndLaunch()
    }
  }

  /**
   * Enqueues or immediately dispatches Resonance-based matchmaking depending on mode rules,
   * device connectivity, and live lobby opponent availability.
   */
  fun enqueueOrExecute(
    modeTitle: String,
    riftLabel: String,
    targetSectorKey: String,
    rankedMode: RankedGameMode,
    isCustomInstance: Boolean,
    onNoTeamsNotice: (String) -> Unit = {},
    onExecuteLaunch: () -> Unit,
  ) {
    queueTimerJob?.cancel()
    queueTimerJob = null

    val isTeamRankedMode =
      !isCustomInstance &&
        rankedMode in
          setOf(
            RankedGameMode.SYNDICATE_WARS,
            RankedGameMode.RIFT_SKIRMISH,
            RankedGameMode.RIFT_CONTROL,
            RankedGameMode.FLUX_CORE,
            RankedGameMode.STASIS_BREACH,
          )
    val requiresOpponentTeam =
      !isCustomInstance &&
        (rankedMode == RankedGameMode.SYNDICATE_WARS ||
          (!RiftCalibrationState.botsEnabled && isTeamRankedMode))

    if (!isTeamRankedMode || (!latestIsDeviceOnline && !requiresOpponentTeam)) {
      pendingLaunchAction = null
      pendingTimeoutNoticeCallback = null
      _uiState.value =
        MatchmakingQueueUiState(
          status = MatchmakingQueueStatus.MATCH_FOUND,
          modeTitle = modeTitle,
          riftLabel = riftLabel,
          targetSectorKey = targetSectorKey,
          rankedMode = rankedMode,
        )
      _uiState.value = MatchmakingQueueUiState(status = MatchmakingQueueStatus.IDLE)
      onExecuteLaunch()
      return
    }

    val computed =
      evaluateLobbyForTarget(
        targetSectorKey = targetSectorKey,
        rankedMode = rankedMode,
      )

    if (computed.balancedOpponentCount > 0) {
      pendingLaunchAction = null
      pendingTimeoutNoticeCallback = null
      _uiState.value =
        MatchmakingQueueUiState(
          status = MatchmakingQueueStatus.MATCH_FOUND,
          modeTitle = modeTitle,
          riftLabel = riftLabel,
          targetSectorKey = targetSectorKey,
          rankedMode = rankedMode,
          requiresOpponentTeam = requiresOpponentTeam,
          teamAvgResonance = computed.teamAvgResonance,
          lobbyPilots = computed.lobbyPilots,
          eligibleOpponentCount = computed.eligibleOpponentCount,
          balancedOpponentCount = computed.balancedOpponentCount,
        )
      _uiState.value = MatchmakingQueueUiState(status = MatchmakingQueueStatus.IDLE)
      onExecuteLaunch()
      return
    }

    if (!latestIsDeviceOnline && requiresOpponentTeam) {
      pendingLaunchAction = null
      pendingTimeoutNoticeCallback = null
      val msg = "No other available teams"
      _uiState.value =
        MatchmakingQueueUiState(
          status = MatchmakingQueueStatus.TIMED_OUT,
          modeTitle = modeTitle,
          riftLabel = riftLabel,
          targetSectorKey = targetSectorKey,
          rankedMode = rankedMode,
          requiresOpponentTeam = requiresOpponentTeam,
          teamAvgResonance = computed.teamAvgResonance,
          lobbyPilots = computed.lobbyPilots,
          noticeMessage = msg,
        )
      onNoTeamsNotice(msg)
      return
    }

    pendingLaunchAction = onExecuteLaunch
    pendingTimeoutNoticeCallback = onNoTeamsNotice
    _uiState.value =
      MatchmakingQueueUiState(
        status = MatchmakingQueueStatus.SEARCHING_BALANCED,
        modeTitle = modeTitle,
        riftLabel = riftLabel,
        targetSectorKey = targetSectorKey,
        rankedMode = rankedMode,
        requiresOpponentTeam = requiresOpponentTeam,
        teamAvgResonance = computed.teamAvgResonance,
        elapsedSec = 0f,
        lobbyPilots = computed.lobbyPilots,
        eligibleOpponentCount = computed.eligibleOpponentCount,
        balancedOpponentCount = computed.balancedOpponentCount,
        noticeMessage = null,
      )

    queueTimerJob =
      viewModelScope.launch {
        var elapsed = 0f
        while (elapsed < MatchmakingQueueUiState.MAX_QUEUE_DURATION_SEC) {
          delay(100L)
          val activeState = _uiState.value
          if (!activeState.isQueueActive) return@launch

          elapsed =
            (elapsed + 0.1f).coerceAtMost(MatchmakingQueueUiState.MAX_QUEUE_DURATION_SEC)
          val nextStatus =
            if (elapsed < MatchmakingQueueUiState.BRACKET_EXPANSION_SEC) {
              MatchmakingQueueStatus.SEARCHING_BALANCED
            } else {
              MatchmakingQueueStatus.EXPANDING_BRACKET
            }
          val liveEval =
            evaluateLobbyForTarget(
              targetSectorKey = activeState.targetSectorKey,
              rankedMode = activeState.rankedMode,
            )

          _uiState.value =
            activeState.copy(
              status = nextStatus,
              elapsedSec = elapsed,
              teamAvgResonance = liveEval.teamAvgResonance,
              lobbyPilots = liveEval.lobbyPilots,
              eligibleOpponentCount = liveEval.eligibleOpponentCount,
              balancedOpponentCount = liveEval.balancedOpponentCount,
            )

          val foundMatch =
            if (nextStatus == MatchmakingQueueStatus.SEARCHING_BALANCED) {
              liveEval.balancedOpponentCount > 0
            } else {
              liveEval.eligibleOpponentCount > 0
            }
          if (foundMatch) {
            completeMatchFoundAndLaunch()
            return@launch
          }
        }

        val finalState = _uiState.value
        if (finalState.isQueueActive) {
          val finalEval =
            evaluateLobbyForTarget(
              targetSectorKey = finalState.targetSectorKey,
              rankedMode = finalState.rankedMode,
            )
          if (finalEval.eligibleOpponentCount > 0 || !finalState.requiresOpponentTeam) {
            completeMatchFoundAndLaunch()
          } else {
            val msg = "No other available teams"
            val notify = pendingTimeoutNoticeCallback
            pendingLaunchAction = null
            pendingTimeoutNoticeCallback = null
            _uiState.value =
              finalState.copy(
                status = MatchmakingQueueStatus.TIMED_OUT,
                elapsedSec = MatchmakingQueueUiState.MAX_QUEUE_DURATION_SEC,
                lobbyPilots = finalEval.lobbyPilots,
                eligibleOpponentCount = finalEval.eligibleOpponentCount,
                balancedOpponentCount = finalEval.balancedOpponentCount,
                noticeMessage = msg,
              )
            notify?.invoke(msg)
          }
        }
      }
  }

  /**
   * Immediately deploys into the match when bots / open-slot fill is allowed.
   */
  fun deployNow() {
    val cur = _uiState.value
    if (!cur.isQueueActive || cur.requiresOpponentTeam) return
    completeMatchFoundAndLaunch()
  }

  /**
   * Cancels the active matchmaking queue and returns status to CANCELLED -> IDLE.
   */
  fun cancelQueue() {
    queueTimerJob?.cancel()
    queueTimerJob = null
    pendingLaunchAction = null
    pendingTimeoutNoticeCallback = null
    _uiState.value =
      _uiState.value.copy(
        status = MatchmakingQueueStatus.CANCELLED,
        elapsedSec = 0f,
        noticeMessage = null,
      )
  }

  fun dismissNotice() {
    val cur = _uiState.value
    if (cur.noticeMessage != null || cur.status == MatchmakingQueueStatus.TIMED_OUT) {
      _uiState.value = MatchmakingQueueUiState(status = MatchmakingQueueStatus.IDLE)
    }
  }

  fun resetForAccountSwitch() {
    queueTimerJob?.cancel()
    queueTimerJob = null
    pendingLaunchAction = null
    pendingTimeoutNoticeCallback = null
    _uiState.value = MatchmakingQueueUiState(status = MatchmakingQueueStatus.IDLE)
  }

  private fun completeMatchFoundAndLaunch() {
    queueTimerJob?.cancel()
    queueTimerJob = null
    val launch = pendingLaunchAction
    pendingLaunchAction = null
    pendingTimeoutNoticeCallback = null
    _uiState.value = _uiState.value.copy(status = MatchmakingQueueStatus.MATCH_FOUND, noticeMessage = null)
    _uiState.value = MatchmakingQueueUiState(status = MatchmakingQueueStatus.IDLE)
    launch?.invoke()
  }

  private data class EvaluatedLobbySnapshot(
    val teamAvgResonance: Int,
    val lobbyPilots: List<LobbyPilotEntry>,
    val eligibleOpponentCount: Int,
    val balancedOpponentCount: Int,
  )

  private fun evaluateLobbyForTarget(
    targetSectorKey: String,
    rankedMode: RankedGameMode,
  ): EvaluatedLobbySnapshot {
    val wingResValues = mutableListOf(latestLocalResonance)
    if (latestIsDeviceOnline && latestArmadaName.isNotBlank()) {
      for (st in latestMergedPilots) {
        val rUid = st.userId.ifEmpty { st.id }
        if (
          rUid.isNotBlank() &&
            rUid != latestUserId &&
            st.armadaName.trim().equals(latestArmadaName, ignoreCase = true)
        ) {
          val pRes = (if (st.liveResonance > 0L) st.liveResonance else st.bounty).toInt().coerceAtLeast(0)
          wingResValues.add(pRes)
        }
      }
    }
    val teamAvgRes = (wingResValues.sum() / wingResValues.size.coerceAtLeast(1)).coerceAtLeast(0)

    val entries = mutableListOf<LobbyPilotEntry>()
    entries.add(
      LobbyPilotEntry(
        uid = latestUserId.ifBlank { "local" },
        callsign = latestCallsign.uppercase(Locale.US),
        syndicateTag = latestSyndicateTag,
        armadaName = latestArmadaName,
        shipId = latestShipId,
        resonance = latestLocalResonance,
        isLocalPilot = true,
        isWingmate = true,
        isEligibleOpponent = false,
      )
    )

    var eligibleOpponents = 0
    var balancedOpponents = 0

    if (latestIsDeviceOnline) {
      for (st in latestMergedPilots) {
        val rUid = st.userId.ifEmpty { st.id }
        if (rUid.isBlank() || rUid == latestUserId) continue
        val sameSector = st.sectorId.equals(targetSectorKey, ignoreCase = true)
        val sameWing =
          latestArmadaName.isNotBlank() &&
            st.armadaName.trim().equals(latestArmadaName, ignoreCase = true)
        if (!sameSector && !sameWing) continue

        val cleanRemoteSyn = RiftGameEngine.cleanTag(st.syndicateTag)
        val sameSyndicateInWar =
          rankedMode == RankedGameMode.SYNDICATE_WARS &&
            latestSyndicateTag.isNotBlank() &&
            cleanRemoteSyn == latestSyndicateTag
        val isOpponent = sameSector && !sameWing && !sameSyndicateInWar
        val pilotRes =
          (if (st.liveResonance > 0L) st.liveResonance else st.bounty).toInt().coerceAtLeast(0)

        if (isOpponent) {
          eligibleOpponents++
          if (abs(pilotRes - teamAvgRes) <= MatchmakingQueueUiState.BALANCED_RESONANCE_WINDOW) {
            balancedOpponents++
          }
        }

        entries.add(
          LobbyPilotEntry(
            uid = rUid,
            callsign = st.callsign.ifBlank { "PILOT" }.uppercase(Locale.US),
            syndicateTag = cleanRemoteSyn,
            armadaName = st.armadaName.trim(),
            shipId = st.shipId.toInt().coerceIn(1, 10),
            resonance = pilotRes,
            isLocalPilot = false,
            isWingmate = sameWing,
            isEligibleOpponent = isOpponent,
          )
        )
      }
    }

    return EvaluatedLobbySnapshot(
      teamAvgResonance = teamAvgRes,
      lobbyPilots = entries,
      eligibleOpponentCount = eligibleOpponents,
      balancedOpponentCount = balancedOpponents,
    )
  }
}

```

### FILE: app/src/main/java/com/example/ui/NexusAiViewModel.kt
```
package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.RiftApplication
import com.example.data.LeaderboardEntry
import com.example.data.LocalPilotPrefs
import com.example.engine.CustomHullVisualRecipe
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftCodex
import com.example.engine.RiftGameEngine
import com.example.engine.RiftNexusKnowledge
import com.example.engine.RiftProgressionCatalog
import com.example.engine.SpecialBuffRegistryEntry
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.max
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "NexusAiViewModel"

enum class NexusRole {
  USER,
  NEXUS,
}

data class NexusChatMessage(
  val id: Long,
  val role: NexusRole,
  val text: String,
  val isStreaming: Boolean = false,
)

sealed interface NexusStreamState {
  data object Idle : NexusStreamState
  data object Loading : NexusStreamState
  data class Streaming(val partialText: String) : NexusStreamState
  data class Success(val text: String) : NexusStreamState
  data class Error(val message: String) : NexusStreamState
}

/**
 * Live Firebase AI Logic (`gemini-4-hydrogen` primary + `gemini-3.8-flash` cloud fallback +
 * offline on-device tactical responder) Tactical Intelligence Engine for `#rift-ai`,
 * backed by App Check attestation and grounded in real-time RIFT sector telemetry.
 */
class NexusAiViewModel : ViewModel() {

  private val primaryModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-hydrogen",
      systemInstruction = content { text(RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION) },
    )
  }

  private val fallbackCloudModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      systemInstruction = content { text(RiftNexusKnowledge.NEXUS_SYSTEM_INSTRUCTION) },
    )
  }

  private val _messages = MutableStateFlow<List<NexusChatMessage>>(emptyList())
  val messages: StateFlow<List<NexusChatMessage>> = _messages.asStateFlow()

  private val _streamState = MutableStateFlow<NexusStreamState>(NexusStreamState.Idle)
  val streamState: StateFlow<NexusStreamState> = _streamState.asStateFlow()

  private var nextMessageId = 1L
  private var activeJob: Job? = null
  var lastFailedQuestion: String? = null
    private set

  private var cachedEngine: RiftGameEngine? = null
  private var cachedPvpLeaderboard: List<LeaderboardEntry> = emptyList()
  private var cachedAllTimeLeaderboard: List<LeaderboardEntry> = emptyList()

  val isBusy: Boolean
    get() =
      _streamState.value is NexusStreamState.Loading ||
        _streamState.value is NexusStreamState.Streaming

  fun askNexus(
    userQuestion: String,
    engine: RiftGameEngine,
    pvpLeaderboard: List<LeaderboardEntry> = emptyList(),
    allTimeLeaderboard: List<LeaderboardEntry> = emptyList(),
    onStatsMutated: () -> Unit = {},
  ) {
    cachedEngine = engine
    cachedPvpLeaderboard = pvpLeaderboard
    cachedAllTimeLeaderboard = allTimeLeaderboard
    val fallbackSnapshot = buildEngineQuickSnapshot(engine, pvpLeaderboard, allTimeLeaderboard)
    streamGeminiResponse(
      rawQuestion = userQuestion,
      liveTelemetrySnapshot = fallbackSnapshot,
      onStatsMutated = onStatsMutated,
    )
  }

  fun askNexus(rawQuestion: String, liveTelemetrySnapshot: String) {
    val effectiveSnapshot =
      liveTelemetrySnapshot.ifBlank {
        cachedEngine?.let { eng ->
          buildEngineQuickSnapshot(eng, cachedPvpLeaderboard, cachedAllTimeLeaderboard)
        }.orEmpty()
      }
    streamGeminiResponse(
      rawQuestion = rawQuestion,
      liveTelemetrySnapshot = effectiveSnapshot,
    )
  }

  private suspend fun collectModelStream(
    targetModel: GenerativeModel,
    historyContents: List<Content>,
    promptWithGroundTruth: String,
    streamingNexusId: Long,
    accumulatedText: StringBuilder,
  ) {
    withTimeout(45_000L) {
      val stream =
        if (historyContents.isEmpty()) {
          targetModel.generateContentStream(promptWithGroundTruth)
        } else {
          val chat = targetModel.startChat(history = historyContents)
          chat.sendMessageStream(promptWithGroundTruth)
        }
      stream.collect { chunk ->
        val chunkText = chunk.text.orEmpty()
        if (chunkText.isNotEmpty()) {
          accumulatedText.append(chunkText)
          val partial = accumulatedText.toString()
          _streamState.value = NexusStreamState.Streaming(partial)
          updateStreamingMessage(streamingNexusId, partial, stillStreaming = true)
        }
      }
    }
  }

  private fun streamGeminiResponse(
    rawQuestion: String,
    liveTelemetrySnapshot: String,
    onStatsMutated: () -> Unit = {},
  ) {
    val question = rawQuestion.trim()
    if (question.isEmpty() || isBusy) return

    lastFailedQuestion = null
    val priorCompletedMessages = _messages.value.filter { !it.isStreaming && it.text.isNotBlank() }

    val userMsg =
      NexusChatMessage(
        id = nextMessageId++,
        role = NexusRole.USER,
        text = question,
        isStreaming = false,
      )
    val streamingNexusId = nextMessageId++
    val placeholderNexusMsg =
      NexusChatMessage(
        id = streamingNexusId,
        role = NexusRole.NEXUS,
        text = "",
        isStreaming = true,
      )
    _messages.value = priorCompletedMessages + userMsg + placeholderNexusMsg
    _streamState.value = NexusStreamState.Loading

    if (RiftApplication.isUsingFallbackFirebase) {
      val offlineReply = buildOfflineTacticalResponse(question, liveTelemetrySnapshot)
      updateStreamingMessage(streamingNexusId, offlineReply, stillStreaming = false)
      _streamState.value = NexusStreamState.Success(offlineReply)
      onStatsMutated()
      return
    }

    activeJob =
      viewModelScope.launch {
        val accumulatedText = StringBuilder()
        val historyContents =
          priorCompletedMessages.takeLast(10).map { msg ->
            content(role = if (msg.role == NexusRole.USER) "user" else "model") {
              text(msg.text)
            }
          }
        val promptWithGroundTruth =
          if (liveTelemetrySnapshot.isNotBlank()) {
            buildString(liveTelemetrySnapshot.length + question.length + 128) {
              appendLine(liveTelemetrySnapshot)
              appendLine()
              appendLine("=== [PILOT QUERY] ===")
              append(question)
            }
          } else {
            question
          }

        var retryWithFallbackCloud = false
        try {
          collectModelStream(
            targetModel = primaryModel,
            historyContents = historyContents,
            promptWithGroundTruth = promptWithGroundTruth,
            streamingNexusId = streamingNexusId,
            accumulatedText = accumulatedText,
          )
        } catch (e: TimeoutCancellationException) {
          Log.w(TAG, "Primary gemini-4-hydrogen stream timed out", e)
          if (accumulatedText.isEmpty()) {
            retryWithFallbackCloud = true
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Primary gemini-4-hydrogen stream failed; retrying gemini-3.8-flash", e)
          if (accumulatedText.isEmpty()) {
            retryWithFallbackCloud = true
          }
        }

        if (retryWithFallbackCloud && accumulatedText.isEmpty()) {
          try {
            collectModelStream(
              targetModel = fallbackCloudModel,
              historyContents = historyContents,
              promptWithGroundTruth = promptWithGroundTruth,
              streamingNexusId = streamingNexusId,
              accumulatedText = accumulatedText,
            )
          } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Fallback gemini-3.8-flash stream timed out; using offline tactical responder", e)
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            Log.w(TAG, "Fallback gemini-3.8-flash stream failed; using offline tactical responder", e)
          }
        }

        val finalText = accumulatedText.toString().trim()
        if (finalText.isNotBlank()) {
          updateStreamingMessage(streamingNexusId, finalText, stillStreaming = false)
          _streamState.value = NexusStreamState.Success(finalText)
          onStatsMutated()
        } else {
          val offlineReply = buildOfflineTacticalResponse(question, liveTelemetrySnapshot)
          updateStreamingMessage(streamingNexusId, offlineReply, stillStreaming = false)
          _streamState.value = NexusStreamState.Success(offlineReply)
          onStatsMutated()
        }
      }
  }

  fun retryLastQuestion(liveTelemetrySnapshot: String = "") {
    val failed = lastFailedQuestion ?: return
    if (liveTelemetrySnapshot.isNotBlank()) {
      askNexus(failed, liveTelemetrySnapshot)
    } else {
      val eng = cachedEngine
      if (eng != null) {
        askNexus(failed, eng, cachedPvpLeaderboard, cachedAllTimeLeaderboard)
      } else {
        askNexus(failed, "")
      }
    }
  }

  fun clearConversation() {
    activeJob?.cancel()
    activeJob = null
    lastFailedQuestion = null
    _messages.value = emptyList()
    _streamState.value = NexusStreamState.Idle
  }

  fun forgeCustomHullRecipe(
    prompt: String,
    variationSalt: Int = 0,
    onResult: ((CustomHullVisualRecipe) -> Unit)? = null,
  ): CustomHullVisualRecipe {
    val recipe = RiftCalibrationState.generateLocalHullRecipe(prompt, variationSalt)
    onResult?.invoke(recipe)
    return recipe
  }

  fun forgeCustomBuffSpec(
    prompt: String,
    onResult: ((SpecialBuffRegistryEntry) -> Unit)? = null,
  ): SpecialBuffRegistryEntry {
    val entry = RiftCalibrationState.forgeBuffFromPrompt(prompt)
    onResult?.invoke(entry)
    return entry
  }

  private fun buildEngineQuickSnapshot(
    engine: RiftGameEngine,
    pvpLeaderboard: List<LeaderboardEntry>,
    allTimeLeaderboard: List<LeaderboardEntry>,
  ): String {
    val p = engine.localPlayer
    val liveRes = engine.liveResonance
    val peakRes = max(liveRes, engine.peakResonance)
    val conduitTier = RiftProgressionCatalog.getConduitTierForResonance(liveRes)
    val nextTier = RiftProgressionCatalog.getNextConduitTierThreshold(liveRes)
    val startRes = engine.getLocalStartingBounty()
    val mergedBoard =
      (allTimeLeaderboard + pvpLeaderboard)
        .distinctBy { "${it.userId}|${it.callsign}" }
        .filter {
          val tag = it.syndicateTag.trim().uppercase(Locale.US)
          tag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS && !it.callsign.contains("[BOT]")
        }
    return buildString {
      appendLine("=== [LIVE RIFT TELEMETRY SUMMARY — BUILD #$CURRENT_RIFT_BUILD_VERSION] ===")
      appendLine(
        "Pilot: [${p.syndicateTag}] ${p.callsign} | Conduit Rank Tier: ${conduitTier.title} (Next: ${if (liveRes >= 1500) "MAX TIER" else "${nextTier.first} -> ${nextTier.second}"}) | Active Hull: ${engine.formatShipLabel(p)} (${p.spec.role}) | Flux: ${p.flux.toInt()}/${p.maxFlux.toInt()} | Live Resonance: $liveRes | Peak Resonance: $peakRes | Starting Match Resonance: $startRes | Rift Shards: ${engine.riftShards}"
      )
      appendLine(
        "Active Mode: ${engine.currentCustomGame?.let { "Custom Rift ${it.title} (${it.baseMode.title})" } ?: engine.activeRankedMode.title} | Rift Station Sanctuary Active: ${engine.hasActiveSafeZone()}"
      )
      if (mergedBoard.isNotEmpty()) {
        appendLine("Top Sworn Pilots:")
        mergedBoard.take(5).forEachIndexed { idx, entry ->
          val tag = if (entry.syndicateTag.isNotBlank()) "[${entry.syndicateTag}] " else ""
          appendLine("  #${idx + 1} $tag${entry.callsign} — ${entry.allTimeBounty} Peak Resonance")
        }
      }
    }
  }

  private fun buildOfflineTacticalResponse(
    question: String,
    liveTelemetrySnapshot: String,
  ): String {
    val q = question.trim().lowercase(Locale.US)
    val eng = cachedEngine
    val allShips = RiftCodex.getAllTenShips()
    fun cleanName(id: Int, raw: String): String =
      if (id == 10) "Rift Frame" else raw.replace(Regex("^#?[0-9]+[-\\s]*"), "").trim()

    fun hasAny(vararg terms: String): Boolean = terms.any { q.contains(it) }

    val sb = StringBuilder()
    sb.appendLine("RIFT AI // LOCAL SECTOR TELEMETRY (BUILD #$CURRENT_RIFT_BUILD_VERSION)")

    // 1. Quasar / Siege Warhead / Detonate air-burst
    if (hasAny("quasar", "siege", "detonate", "air-burst", "airburst", "warhead")) {
      val quasar = RiftCodex.getShipById(4)
      val radiusPx = 24f * RiftCalibrationState.projectileScale
      sb.appendLine()
      sb.appendLine("QUASAR & SIEGE WARHEAD AIR-BURST:")
      sb.appendLine(
        "- Hull: Max Flux ${quasar.maxFlux.toInt()}, Recharge ${quasar.rechargeRate.toInt()} Flux/s, Top Speed ${quasar.topSpeed.toInt()} px/s (Afterburner ${quasar.afterburnerSpeed.toInt()} px/s)."
      )
      sb.appendLine(
        "- Primary: Heavy Twin Plasma (2x124 DMG, 0 bounces). Secondary: Siege Warhead (${quasar.bombCost.toInt()} Flux, ${String.format(Locale.US, "%.2f", quasar.bombCooldown)}s CD, ${quasar.bombDamage.toInt()} DMG, 1 bounce, ${String.format(Locale.US, "%.1f", radiusPx)} world px warhead radius)."
      )
      sb.appendLine(
        "- Instant 0-Flux Mid-Flight Detonation: While your Siege Warhead is airborne (on Quasar or a SIEGE Rift Frame), tapping Secondary again immediately detonates it mid-flight at 0 Flux cost."
      )
      return sb.toString().trim()
    }

    // 2. Orion / Always-On Multi-Fan
    if (hasAny("orion", "multi-fan", "multifan", "multi fan", "5-stream", "overdrive")) {
      val orion = RiftCodex.getShipById(5)
      sb.appendLine()
      sb.appendLine("ORION — ALWAYS-ON 4-BOLT MULTI-FAN:")
      sb.appendLine(
        "- Hull: Max Flux ${orion.maxFlux.toInt()}, Recharge ${orion.rechargeRate.toInt()} Flux/s, Top Speed ${orion.topSpeed.toInt()} px/s."
      )
      sb.appendLine(
        "- Primary: Parallel Autocannon (2x78 DMG). Secondary: Always-On 4-Bolt Multi-Fan passive secondary (0 Flux, permanently active — never turns off; upgrades to 5-stream overdrive whenever carrying Multi-Shot crate ammo)."
      )
      return sb.toString().trim()
    }

    // 3. Umbra / Stealth Cloak / Decloak EMP
    if (hasAny("umbra", "cloak", "emp", "stealth", "decloak")) {
      val umbra = RiftCodex.getShipById(6)
      sb.appendLine()
      sb.appendLine("UMBRA STEALTH CLOAK & 0-FLUX DECLOAK EMP:")
      sb.appendLine(
        "- Hull: Max Flux ${umbra.maxFlux.toInt()}, Recharge ${umbra.rechargeRate.toInt()} Flux/s, Top Speed ${umbra.topSpeed.toInt()} px/s. Primary: Ion Needler (2x68 DMG)."
      )
      sb.appendLine(
        "- Cloak Entry & Drain: 20 Flux entry cost, ${RiftCalibrationState.cloakDrainPerSec.toInt()} Flux/s cloak drain (50% cloaked Afterburner drain), 4.5s cooldown, and a 150 Flux safety floor. Taking fire breaks cloak cleanly without firing EMP."
      )
      sb.appendLine(
        "- Manual Decloak EMP: Re-pressing Secondary while cloaked fires a 0-Flux ${RiftCalibrationState.empPulseRadius.toInt()} world px 360-degree EMP draining 25% Max Flux (capped at 650 Flux) plus a 2.0s recharge lock."
      )
      return sb.toString().trim()
    }

    // 4. Eclipse / Two-Way Stasis Dome
    if (hasAny("eclipse", "stasis dome", "interdictor", "dome", "bubble")) {
      val ecl = RiftCodex.getShipById(9)
      val rad = RiftCalibrationState.interdictorBubbleRadius.toInt()
      sb.appendLine()
      sb.appendLine("ECLIPSE TWO-WAY STASIS DOME:")
      sb.appendLine(
        "- Hull: Max Flux ${ecl.maxFlux.toInt()}, Recharge ${ecl.rechargeRate.toInt()} Flux/s, Top Speed ${ecl.topSpeed.toInt()} px/s. Primary: Ricochet Pulse (2x80 DMG, 1 bounce, +10% bank bonus)."
      )
      sb.appendLine(
        "- Stasis Dome: ${rad} world px radius (${rad * 2} world px diameter) two-way containment dome lasting ${String.format(Locale.US, "%.1f", RiftCalibrationState.interdictorBubbleDuration)}s at ${ecl.bombCost.toInt()} Flux cost (${String.format(Locale.US, "%.1f", RiftCalibrationState.interdictorBubbleCooldown)}s cooldown). Projectiles cannot cross in either direction, isolating duels or shielding your Squadron."
      )
      return sb.toString().trim()
    }

    // 5. 3-Tier Combat Flux Recharge / Flight Controls / Emergence Shield
    if (hasAny("flux", "regen", "recharge", "3-tier", "three-tier", "control", "drift", "brake", "drag-aim", "drag aim", "emergence")) {
      sb.appendLine()
      sb.appendLine("FLIGHT CONTROLS & 3-TIER COMBAT FLUX RECHARGE:")
      sb.appendLine(
        "- Flight & Aim: Zero-gravity drift persists when the left stick is released; push past 80% for Afterburner; tap Retro-Brake to stop. Every Secondary button supports universal drag-to-aim (including live 360-degree Lance Beam and Tractor Web steering), with no standalone Multi button on the HUD."
      )
      sb.appendLine(
        "- 3-Tier Combat Flux Recharge (BASE_RECHARGE = 210 + 7/pt): 100% while idle or inside Rift Station Sanctuary, 50% for 0.85s after primary fire, 25% for 1.50s after taking damage (overrides attack tier), and 0% during EMP lock or active drain toggles."
      )
      sb.appendLine(
        "- Emergence Shield & Bank Bonus: Respawning or exiting Sanctuary grants a Hexagonal Emergence Shield (5.0s for pilots / 2.5s for AI bots; cancelled if you fire). Ricochet bank-shots earn +10% bonus damage."
      )
      return sb.toString().trim()
    }

    // 6. Specific named ship lookup (Pulsar, Solaris, Manta, etc.)
    val matchedShip =
      allShips.firstOrNull { spec ->
        val cname = cleanName(spec.id, spec.name).lowercase(Locale.US)
        spec.id != 10 && q.contains(cname)
      }
    if (matchedShip != null) {
      val cname = cleanName(matchedShip.id, matchedShip.name)
      val shotsPerSec = if (matchedShip.primaryCooldown > 0.001f) 1f / matchedShip.primaryCooldown else 0f
      val volleyDmg = matchedShip.primaryDamage * matchedShip.primaryStreams
      val rawDps = volleyDmg * shotsPerSec
      sb.appendLine()
      sb.appendLine("$cname (${matchedShip.role}) — 100-POINT PARITY SPEC:")
      sb.appendLine(
        "- Allocation: Speed ${matchedShip.speedPts}, Thrust ${matchedShip.thrustPts}, Turn ${matchedShip.turnPts}, Max Flux ${matchedShip.maxFluxPts}, Regen ${matchedShip.rechargePts}, Primary ${matchedShip.primaryPts}, Secondary ${matchedShip.secondaryPts} (${matchedShip.totalAllocatedPoints} Pts)."
      )
      sb.appendLine(
        "- Hull: Max Flux ${matchedShip.maxFlux.toInt()}, Recharge ${matchedShip.rechargeRate.toInt()} Flux/s, Top Speed ${matchedShip.topSpeed.toInt()} px/s (Afterburner ${matchedShip.afterburnerSpeed.toInt()} px/s)."
      )
      sb.appendLine(
        "- Primary [${matchedShip.primaryTitle}]: ${matchedShip.primaryStreams}x${matchedShip.primaryDamage.toInt()} DMG (${volleyDmg.toInt()}/volley), Cost ${matchedShip.primaryCost.toInt()} Flux, CD ${String.format(Locale.US, "%.2f", matchedShip.primaryCooldown)}s, Bounces ${matchedShip.primaryBounces}, Raw DPS ${rawDps.toInt()} Flux/s."
      )
      if (matchedShip.hasBomb) {
        sb.appendLine(
          "- Secondary [${matchedShip.secondaryTitle}]: Cost ${matchedShip.bombCost.toInt()} Flux, CD ${String.format(Locale.US, "%.2f", matchedShip.bombCooldown)}s, Damage ${matchedShip.bombDamage.toInt()} Flux, Bounces ${matchedShip.bombBounces}."
        )
      } else {
        sb.appendLine("- Secondary: None (all 100 points invested into hull and Primary firepower).")
      }
      return sb.toString().trim()
    }

    // 7. Rift Frame / 100-Point Drydock / Frame A-E builds
    if (hasAny("rift frame", "drydock", "frame a", "frame b", "frame c", "frame d", "frame e", "100-point", "100 point", "custom ship", "build")) {
      sb.appendLine()
      sb.appendLine("100-POINT RIFT FRAME DRYDOCK & FRAMES A-E:")
      sb.appendLine(
        "- All 8 cosmic hulls including Rift Frame are open immediately at 0 Resonance with full 100-Point parity."
      )
      sb.appendLine(
        "- Click-Only Drydock: Select from 8 Primaries and 15 Secondaries, dial your 5 hull stats (FLUX, REGEN, SPEED, THRUST, TURN) inside the 100-Point budget, compare loadouts side-by-side, and test live in the 1:1 Mini-Rift preview."
      )
      sb.appendLine(
        "- Slot Economy: Frame A is always open at 0 Resonance; Frame B is a permanent 50 Rift Shard unlock; Frame C (650), Frame D (1,100), and Frame E (1,600) activate strictly while Live Resonance meets their threshold and fall back cleanly to Frame A if Live Resonance drops."
      )
      return sb.toString().trim()
    }

    // 8. Playfield Rifts / Chrono Rift / Gravity Implosion / Unstable Convergence
    if (hasAny("chrono", "gravity", "repulsor", "phase", "unstable", "storm wall", "plasma rift", "implosion", "anomaly", "playfield rift")) {
      sb.appendLine()
      sb.appendLine("5 VOLUMETRIC PLAYFIELD RIFTS & 10.0s UNSTABLE CONVERGENCE:")
      sb.appendLine(
        "- Plasma Rift (Crimson-Magenta): Thermal burn draining ${(RiftCalibrationState.plasmaRiftDamagePct * 100f).toInt()}% Max Flux per 0.6s and incinerating Swarm Drones and Holo Phantoms."
      )
      sb.appendLine(
        "- Repulsor Rift (Ice-Blue): Outward deflection plus inner-rim 1.45x Afterburner supersonic slingshot."
      )
      sb.appendLine(
        "- Gravity Rift (Violet): Absorbs primary bolts (+14px), warheads (+32px), and drones/phantoms (+14px) up to 440px max; at >= 260px mass drags nearby Crystal Asteroids, Orbital Stations, and Debris into a 950/s tidal crush implosion."
      )
      sb.appendLine(
        "- Paired Phase Rifts (Cyan-Teal A <-> B): Instant quadrant portal preserving 100% momentum for ships and projectiles."
      )
      sb.appendLine(
        "- Chrono Rift (Amber-Gold): Slows incoming projectiles and Swarm Drones to 45% velocity while ships fly at 100% speed and cycle Secondary cooldowns 1.5x faster."
      )
      sb.appendLine(
        "- Unstable Rift Convergence (Multi-Spectrum): Any two overlapping Rifts fuse into a 10.0s tear. At 0.0s the 1x core insta-kills ships inside (-25 Live Resonance, floored at 0) while a 3x shockwave deals up to 65% Max Flux falloff damage and shatters nearby Crystal Asteroids."
      )
      return sb.toString().trim()
    }

    // 9. Rift Station Sanctuary / Defense Nova / Crystal Asteroids
    if (hasAny("station", "sanctuary", "safe zone", "nova", "asteroid", "crystal", "backfire")) {
      sb.appendLine()
      sb.appendLine("RIFT STATION SANCTUARY, CRYSTAL ASTEROIDS & 10-HIT DEFENSE NOVAS:")
      sb.appendLine(
        "- Rift Station Sanctuary: Central weapons-disarmed ring active in Rift Convergence and Flux Core (15.0s max stay / eviction warp, 15.0s re-entry lockout, accelerated Flux recharge; disabled in Rift Skirmish, Stasis Breach, Rift Control, and Syndicate Wars)."
      )
      sb.appendLine(
        "- Crystal Asteroids: 1,800 HP integrity; shattering one guarantees a visible Supply Pod drop and queues a 20s respawn."
      )
      sb.appendLine(
        "- 10-Hit Orbital Station Defense Nova: Orbital Stations absorb hits 1-9 and unleash a 16-bolt 360-degree Defense Nova (135 DMG per bolt) on hit 10."
      )
      return sb.toString().trim()
    }

    // 10. Modes / Custom Rifts / Practice Rift
    if (hasAny("mode", "ranked", "convergence", "skirmish", "flux core", "breach", "control", "syndicate war", "custom", "practice")) {
      sb.appendLine()
      sb.appendLine("6 RANKED MODES, CUSTOM RIFTS & PRACTICE RIFT:")
      sb.appendLine("- 1. Rift Convergence: Open FFA public arena with Rift Station Sanctuary, Playfield Rifts, and Live Resonance.")
      sb.appendLine("- 2. Flux Core: Capture and hold the central Flux Core orb (strictly entity-ID tracked) across 10 Overcharge Tiers; core ejects at 1,650 px/s on carrier elimination or Sanctuary entry.")
      sb.appendLine("- 3. Rift Skirmish: 2v2-5v5 Best-of-3 team combat (Ship Lock ON, Sanctuary OFF).")
      sb.appendLine("- 4. Rift Control: 3v3 / 5v5 / 10v10 two-Rift Alpha/Omega tug-of-war to 1,000 points (Sanctuary OFF).")
      sb.appendLine("- 5. Stasis Breach: 10v10 team capture into East/West Stasis Vaults — smash the 6,000 Flux Stasis Vault Core to free Detained allies (Sanctuary OFF).")
      sb.appendLine("- 6. Syndicate Wars: Direct Syndicate-vs-Syndicate team clash (Ship Lock ON, same-Syndicate Squadron).")
      sb.appendLine("- Plus Custom Rifts (Public/Private rooms with 5%-step rules) and Practice Rift (12-crate floor and optional sparring bots).")
      return sb.toString().trim()
    }

    // 11. Closed Crate Economy / 13-Crate Pool / Weapons / Buffs
    if (hasAny("weapon", "dps", "damage", "buff", "crate", "supply", "repel", "swarm", "chakram", "shatter", "tractor", "lance", "phantom", "aegis", "overclock")) {
      sb.appendLine()
      sb.appendLine("CLOSED 2x-SHIPS CRATE ECONOMY & EXACT 13-CRATE POOL:")
      sb.appendLine(
        "- Closed Conservation: Active buffs (playfield + held) are conserved at 2 x active ships (min 6 live / min 12 Practice Rift). Eliminated ships drop a visible crate near wreckage; Crystal Asteroids guarantee a drop; bots skip extra crates once holding 2 buffs unless below 55% Flux."
      )
      sb.appendLine(
        "- Bucket A (7 Tactical Deployables, 50%): Swarm Drones (8%, 5x220 DMG, 620 px/s), Shatter Cone (7%, +2 charges, 2x7x85 DMG), Chakram (8%, +2 charges, 520 DMG, 4 bounces), Tractor Web (7%, 75F/s), Lance Beam (7%, 105F/s, 260 DMG/0.5s), Plasma Shield (7%, 85F/s, 220 DPS), Holo Phantom (6%, 6.5s decoy)."
      )
      sb.appendLine(
        "- Bucket B (6 Instant & Hull Enhancers, 50%): Flux Surge (9%, +750F), Repel (9%, max 4), Multi-Shot (8%), Ricochet (8%, +1 bounce), Thruster Overclock (8%, 3x), Aegis Plating (8%, 8/14/20% DR + 5/10/15% Max Flux)."
      )
      return sb.toString().trim()
    }

    // 12. Hub / Hangar / Dossier / Helm Systems / Codex navigation
    if (hasAny("helm", "codex", "audio", "synth", "graphics", "dossier", "telemetry", "tab", "hub", "settings", "menu", "enter rift", "exit rift", "hangar", "charge")) {
      sb.appendLine()
      sb.appendLine("HUB, HANGAR DECK, 3-TAB PILOT DOSSIER, 3-TAB HELM SYSTEMS & 4-TAB TACTICAL CODEX:")
      sb.appendLine(
        "- Hangar Deck & Compare Workbench: Select any of the 8 cosmic hulls and tap Charge to set it as your Charged active combat hull. Tap the bottom-left Compare pod to open the 3-Tab Overwatch Compare Workbench (Ships | Primary | Secondary), pick any 2 items, and tap the gold-lit top Compare button for side-by-side stats, weapons, and hull ownership — or tap any of the 5 stat tiles to rank all 8 hulls with the 5-stat quick switcher (Flux, Regen, Speed, Thrust, Turn)."
      )
      sb.appendLine(
        "- Deployment & Return: Tap Enter Rift >> from Active Rifts or Overwatch to deploy into a match, and tap Exit Rift to leave an active match cleanly back to Rift Station orbit."
      )
      sb.appendLine(
        "- Pilot Dossier (tap Callsign in Canopy): Left Identity Bay + 3-Tab Right Bay (CAREER | HULLS | TELEMETRY) with career stats, per-ship Resonance progress bars, and the 8-hull Survival Sheet."
      )
      sb.appendLine(
        "- Helm Systems & Tactical Codex: 3-Tab left bay (CONTROLS | AUDIO | SYSTEM) paired with the 4-Tab Tactical Codex (BASICS | MODES | BUFFS | RIFTS)."
      )
      return sb.toString().trim()
    }

    // 13. Economy / Shards / Cosmetics / Conduit Tiers / Leaderboard / My Stats
    if (hasAny("resonance", "conduit", "shard", "store", "cosmetic", "skin", "halo", "finisher", "leaderboard", "top", "accuracy", "directive", "stat", "profile", "my ")) {
      if (eng != null) {
        val p = eng.localPlayer
        val liveRes = eng.liveResonance
        val peakRes = max(liveRes, eng.peakResonance)
        val tier = RiftProgressionCatalog.getConduitTierForResonance(liveRes)
        val next = RiftProgressionCatalog.getNextConduitTierThreshold(liveRes)
        val startRes = eng.getLocalStartingBounty()
        sb.appendLine()
        sb.appendLine("ACTIVE PILOT STATUS:")
        sb.appendLine(
          "- Pilot: ${p.callsign} | Conduit Rank Tier: ${tier.title} (${if (liveRes >= 1500) "MAX TIER" else "Next: ${next.first} Resonance -> ${next.second}"})"
        )
        sb.appendLine(
          "- Resonance: Live $liveRes | Peak $peakRes | Starting Match Resonance $startRes | Active Hull: ${eng.formatShipLabel(p)} (${eng.getShipResonance(p.shipId)} Resonance) | Rift Shards: ${eng.riftShards}"
        )
      }
      val realBoard =
        (cachedAllTimeLeaderboard + cachedPvpLeaderboard)
          .distinctBy { "${it.userId}|${it.callsign}" }
          .filter {
            val tag = it.syndicateTag.trim().uppercase(Locale.US)
            tag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS && !it.callsign.contains("[BOT]")
          }
          .sortedByDescending { it.allTimeBounty }
      if (realBoard.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("TOP SWORN PILOTS:")
        realBoard.take(5).forEachIndexed { idx, entry ->
          val tag = if (entry.syndicateTag.isNotBlank()) "[${entry.syndicateTag}] " else ""
          sb.appendLine("  #${idx + 1} $tag${entry.callsign} — ${entry.allTimeBounty} Peak Resonance (${entry.allTimeKills}K/${entry.allTimeDeaths}D)")
        }
      }
      sb.appendLine()
      sb.appendLine("RESONANCE PROGRESSION & FAIR COSMETIC ECONOMY:")
      sb.appendLine(
        "- Progression is 100% Live Resonance and 3 Daily Directives (8 / 10 / 12 Rift Shards + 20 Shard 3/3 Sweep Bonus; 30 starting Shards; 999 non-depleting tester Shards while Play Billing is dormant)."
      )
      sb.appendLine(
        "- 3 Cosmetic Categories (Skins, Finish, Halos): Every tab follows one consistent order — Standard Issue -> Universal Live Resonance Unlocks (All Ships, reverting cleanly to default if Resonance drops) -> Paid Per-Ship Exclusives (Rift Shards)."
      )
      sb.appendLine(
        "- Frame Slots & Renames: Frame A is open at 0 Resonance; Frame B and 2nd+ Callsign renames cost 50 Rift Shards (1st rename free); Frames C/D/E (650/1,100/1,600) activate strictly via Live Resonance."
      )
      return sb.toString().trim()
    }

    // 14. 8-Ship Cosmic Roster & 3-Tab Overwatch Compare Workbench overview
    if (hasAny("ship", "hull", "roster", "all 8", "best ship", "compare")) {
      sb.appendLine()
      sb.appendLine("8-SHIP COSMIC ROSTER & 3-TAB OVERWATCH COMPARE WORKBENCH:")
      sb.appendLine(
        "- Hangar Deck: Select any hull and tap Charge to set it as your Charged ship. Tap the bottom-left Compare button to open the 3-Tab Overwatch Compare Workbench (Ships | Primary | Secondary), pick any 2 items, and tap the gold-lit top Compare button — or tap any of the 5 stat tiles to switch across Max Flux, Regen, Max Speed, Thrust, and Turn rankings."
      )
      for (spec in allShips) {
        val cname = cleanName(spec.id, spec.name)
        sb.appendLine(
          "- $cname (${spec.role}): Flux ${spec.maxFlux.toInt()}, Speed ${spec.topSpeed.toInt()} px/s, Primary ${spec.primaryTitle}, Secondary ${if (spec.hasBomb) spec.secondaryTitle else "None"}."
        )
      }
      return sb.toString().trim()
    }

    // 15. General RIFT tactical brief (grounded in live snapshot & engine)
    sb.appendLine()
    if (eng != null) {
      val p = eng.localPlayer
      val liveRes = eng.liveResonance
      val peakRes = max(liveRes, eng.peakResonance)
      val tier = RiftProgressionCatalog.getConduitTierForResonance(liveRes)
      sb.appendLine(
        "Active Telemetry: ${p.callsign} flying ${eng.formatShipLabel(p)} | Conduit Tier: ${tier.title} | Live Resonance: $liveRes (Peak $peakRes) | Rift Shards: ${eng.riftShards}."
      )
    } else if (liveTelemetrySnapshot.isNotBlank()) {
      val activeLine =
        liveTelemetrySnapshot
          .lineSequence()
          .firstOrNull { it.contains("Active Pilot:") || it.startsWith("Pilot:") }
      if (!activeLine.isNullOrBlank()) {
        sb.appendLine(activeLine.trim())
      }
    }
    sb.appendLine(
      "Local tactical database online. Ask about the 8-Ship Cosmic Roster (Pulsar through Rift Frame), Orion Always-On Multi-Fan, 3-Tier Combat Flux Recharge, Closed 2x-Ships Supply Crate Economy & 13-Crate Pool, Crystal Asteroids (1,800 HP) & 10-Hit Orbital Stations, 5 Playfield Rifts & 10s Unstable Convergence, 6 Ranked Modes (incl. Stasis Breach 6,000 Flux Vault Core), fair universal vs. per-ship cosmetics, or 3-Tab Dossier / Helm Systems / 4-Tab Codex navigation."
    )
    return sb.toString().trim()
  }

  private fun updateStreamingMessage(targetId: Long, newText: String, stillStreaming: Boolean) {
    _messages.value =
      _messages.value.map { msg ->
        if (msg.id == targetId) {
          msg.copy(text = newText, isStreaming = stillStreaming)
        } else {
          msg
        }
      }
  }
}

```

### FILE: app/src/main/java/com/example/ui/NexusForgeModal.kt
```
package com.example.ui

/**
 * Retired in BUILD #186.
 * Rift Frame customization runs in Hangar -> Rift Frame (RiftHubCardsAndStoreBays.kt),
 * and the 3-Track Procedural Music & Combat SFX Synthesizer runs in Helm Systems -> Audio
 * (RiftLiveSubBays.kt).
 */

```

### FILE: app/src/main/java/com/example/ui/NexusSpaceGlView.kt
```
package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES30
import android.opengl.GLUtils
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Choreographer
import android.view.TextureView
import androidx.compose.ui.graphics.Color
import com.example.engine.RiftSpriteBaker
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.Random
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * 3D World-Space Node Specification for the Sci-Fi Command Tablet `NEXUS` Hub:
 * - Index `0` (`CONVERGENCE_GATE`) anchors the central **3D Safe-Zone Sanctuary** (`shieldR = 0.92f`)
 *   and its `[ PLAY // ENTER THE RIFT ]` launch console.
 * - Indices `1..7` map the Left Column (`HANGAR_DECK`, `RIFT_CONDUIT`, `STAR_FORGE`),
 *   Right Column (`SUBSPACE_COMMS`, `SYNDICATE_CITADEL`, `ARCHIVE_CODEX`), and Top Bar (`HELM_SYSTEMS`)
 *   for unified D-Pad/Controller focus & dive camera cues.
 */
data class RiftTearWorldSpec(
  val index: Int,
  val node: NexusCoreNode,
  val title: String,
  val subtitle: String,
  val worldX: Float,
  val worldY: Float,
  val worldZ: Float,
  val halfWidthWorld: Float,
  val halfHeightWorld: Float,
  val tiltRad: Float,
  val lipColorA: Color,
  val lipColorB: Color,
  val accentColor: Color,
  val phaseOffset: Float,
  val testTag: String,
)

data class ProjectedRiftTearScreenState(
  val index: Int,
  val node: NexusCoreNode,
  val screenCenterX: Float,
  val screenCenterY: Float,
  val projectedWidthPx: Float,
  val projectedHeightPx: Float,
  val depthScale: Float,
  val visible: Boolean,
)

val NEXUS_3D_RIFT_TEARS: List<RiftTearWorldSpec> =
  listOf(
    // Index 0: Central 3D Safe-Zone Sanctuary — PLAY // ENTER THE RIFT (CONVERGENCE GATE)
    RiftTearWorldSpec(
      index = 0,
      node = NexusCoreNode.CONVERGENCE_GATE,
      title = "PLAY",
      subtitle = "ENTER THE RIFT",
      worldX = 0.00f,
      worldY = 0.04f,
      worldZ = 0.08f,
      halfWidthWorld = 0.94f,
      halfHeightWorld = 0.94f,
      tiltRad = -0.14f,
      lipColorA = Color(0xFF00F5D4),
      lipColorB = Color(0xFF38BDF8),
      accentColor = Color(0xFF00F5D4),
      phaseOffset = 0.0f,
      testTag = "nexus_node_convergence_gate",
    ),
    // Left Tactical Terminal Column (Indices 1..3)
    RiftTearWorldSpec(
      index = 1,
      node = NexusCoreNode.HANGAR_DECK,
      title = "HANGAR DECK",
      subtitle = "10 Ships & 100-Pt Builder",
      worldX = -1.55f,
      worldY = 0.56f,
      worldZ = 0.00f,
      halfWidthWorld = 0.40f,
      halfHeightWorld = 0.36f,
      tiltRad = -0.04f,
      lipColorA = Color(0xFF38BDF8),
      lipColorB = Color(0xFF00F5D4),
      accentColor = Color(0xFF38BDF8),
      phaseOffset = 0.85f,
      testTag = "nexus_node_hangar_deck",
    ),
    RiftTearWorldSpec(
      index = 2,
      node = NexusCoreNode.RIFT_CONDUIT,
      title = "RIFT CONDUIT",
      subtitle = "Resonance, Quests & Cosmetics",
      worldX = -1.55f,
      worldY = -0.02f,
      worldZ = 0.00f,
      halfWidthWorld = 0.40f,
      halfHeightWorld = 0.36f,
      tiltRad = -0.04f,
      lipColorA = Color(0xFF38BDF8),
      lipColorB = Color(0xFF00F5D4),
      accentColor = Color(0xFF38BDF8),
      phaseOffset = 1.70f,
      testTag = "nexus_node_rift_conduit",
    ),
    RiftTearWorldSpec(
      index = 3,
      node = NexusCoreNode.STAR_FORGE,
      title = "STAR FORGE",
      subtitle = "1:1 Asset & Audio Studio",
      worldX = -1.55f,
      worldY = -0.60f,
      worldZ = 0.00f,
      halfWidthWorld = 0.40f,
      halfHeightWorld = 0.36f,
      tiltRad = -0.04f,
      lipColorA = Color(0xFF0EA5E9),
      lipColorB = Color(0xFF00F5D4),
      accentColor = Color(0xFF38BDF8),
      phaseOffset = 2.55f,
      testTag = "nexus_node_star_forge",
    ),
    // Right Tactical Terminal Column (Indices 4..6)
    RiftTearWorldSpec(
      index = 4,
      node = NexusCoreNode.SUBSPACE_COMMS,
      title = "SUBSPACE COMMS",
      subtitle = "Live chat, voice, AI",
      worldX = 1.55f,
      worldY = 0.56f,
      worldZ = 0.00f,
      halfWidthWorld = 0.40f,
      halfHeightWorld = 0.36f,
      tiltRad = 0.04f,
      lipColorA = Color(0xFF00F5D4),
      lipColorB = Color(0xFFFACC15),
      accentColor = Color(0xFF00F5D4),
      phaseOffset = 3.40f,
      testTag = "nexus_node_subspace_comms",
    ),
    RiftTearWorldSpec(
      index = 5,
      node = NexusCoreNode.SYNDICATE_CITADEL,
      title = "SYNDICATE CITADEL",
      subtitle = "Syndicates & Strike Wings",
      worldX = 1.55f,
      worldY = -0.02f,
      worldZ = 0.00f,
      halfWidthWorld = 0.40f,
      halfHeightWorld = 0.36f,
      tiltRad = 0.04f,
      lipColorA = Color(0xFFFACC15),
      lipColorB = Color(0xFF38BDF8),
      accentColor = Color(0xFFFACC15),
      phaseOffset = 4.25f,
      testTag = "nexus_node_syndicate_citadel",
    ),
    RiftTearWorldSpec(
      index = 6,
      node = NexusCoreNode.ARCHIVE_CODEX,
      title = "ARCHIVE & CODEX",
      subtitle = "Dossier & Field Manual",
      worldX = 1.55f,
      worldY = -0.60f,
      worldZ = 0.00f,
      halfWidthWorld = 0.40f,
      halfHeightWorld = 0.36f,
      tiltRad = 0.04f,
      lipColorA = Color(0xFF34D399),
      lipColorB = Color(0xFF06B6D4),
      accentColor = Color(0xFF34D399),
      phaseOffset = 5.10f,
      testTag = "nexus_node_archive_codex",
    ),
    // Top Terminal Header System Node (Index 7)
    RiftTearWorldSpec(
      index = 7,
      node = NexusCoreNode.HELM_SYSTEMS,
      title = "HELM SYSTEMS",
      subtitle = "Audio, FOV & Controls",
      worldX = 1.25f,
      worldY = 0.92f,
      worldZ = 0.00f,
      halfWidthWorld = 0.36f,
      halfHeightWorld = 0.32f,
      tiltRad = 0.02f,
      lipColorA = Color(0xFF94A3B8),
      lipColorB = Color(0xFF38BDF8),
      accentColor = Color(0xFFCBD5E1),
      phaseOffset = 5.95f,
      testTag = "nexus_node_helm_systems",
    ),
  )

internal fun isHeadlessGlEnvironment(): Boolean {
  val fp = Build.FINGERPRINT ?: ""
  val model = Build.MODEL ?: ""
  if (fp.contains("robolectric", ignoreCase = true) ||
    model.contains("robolectric", ignoreCase = true)
  ) {
    return true
  }
  return runCatching {
    Class.forName("org.robolectric.Robolectric")
    true
  }.getOrDefault(false)
}

private const val CAMERA_FOV_Y_DEG = 46.0f
private const val BASE_CAMERA_Z = 3.16f

private const val STATION_CENTER_X = 0.00f
private const val STATION_CENTER_Y = 0.05f
private const val STATION_CENTER_Z = 0.08f
private const val SANCTUARY_SHIELD_RADIUS = 0.94f
private const val SANCTUARY_PITCH_X_RAD = 0.46f
private const val SANCTUARY_ROLL_Z_RAD = -0.14f

internal data class CameraBasis3D(
  val camX: Float,
  val camY: Float,
  val camZ: Float,
  val fwdX: Float,
  val fwdY: Float,
  val fwdZ: Float,
  val rightX: Float,
  val rightY: Float,
  val rightZ: Float,
  val upX: Float,
  val upY: Float,
  val upZ: Float,
  val tanHalfFovY: Float,
  val aspect: Float,
)

/**
 * Orthonormal 3D frame for the tilted Safe-Zone Sanctuary disc & `NEXUS` Orbital Citadel:
 * - `(ux, uy, uz)` & `(vx, vy, vz)` span the tilted Safe-Zone plane (`R = 0.92f`).
 * - `(nx, ny, nz)` is the outward/upward citadel spire axis perpendicular to the Safe-Zone plane.
 */
private data class SanctuaryFrame3D(
  val ux: Float,
  val uy: Float,
  val uz: Float,
  val vx: Float,
  val vy: Float,
  val vz: Float,
  val nx: Float,
  val ny: Float,
  val nz: Float,
)

private fun buildSanctuaryFrame3D(
  pitchX: Float = SANCTUARY_PITCH_X_RAD,
  rollZ: Float = SANCTUARY_ROLL_Z_RAD,
): SanctuaryFrame3D {
  val cp = cos(pitchX)
  val sp = sin(pitchX)
  val cr = cos(rollZ)
  val sr = sin(rollZ)

  // Start with disc in (X, Y) and spire along +Z, pitch back by Rx(-pitchX) so top recedes into -Z,
  // then bank by Rz(rollZ):
  // u0 = (1, 0, 0) -> Rx(-pitchX) = (1, 0, 0) -> Rz(rollZ) = (cr, sr, 0)
  // v0 = (0, 1, 0) -> Rx(-pitchX) = (0, cp, -sp) -> Rz(rollZ) = (-sr*cp, cr*cp, -sp)
  // n0 = (0, 0, 1) -> Rx(-pitchX) = (0, sp, cp) -> Rz(rollZ) = (-sr*sp, cr*sp, cp)
  return SanctuaryFrame3D(
    ux = cr,
    uy = sr,
    uz = 0f,
    vx = -sr * cp,
    vy = cr * cp,
    vz = -sp,
    nx = -sr * sp,
    ny = cr * sp,
    nz = cp,
  )
}

private val DEFAULT_SANCTUARY_FRAME = buildSanctuaryFrame3D()

private fun buildCameraBasis3D(
  viewportW: Float,
  viewportH: Float,
  timeSec: Float,
  lookYawRad: Float,
  lookPitchRad: Float,
  diveTearIdx: Int,
  diveProgress: Float,
  isSplashMode: Boolean,
): CameraBasis3D {
  val safeW = max(1f, viewportW)
  val safeH = max(1f, viewportH)
  val aspect = safeW / safeH
  val tanHalfFovY = tan((CAMERA_FOV_Y_DEG * 0.5f) * (PI.toFloat() / 180f))
  val aspectPullback = if (isSplashMode) 1.04f else max(1.0f, 1.55f / aspect.coerceAtLeast(0.55f))
  val baseZ = BASE_CAMERA_Z * aspectPullback

  val orbitX = if (isSplashMode) sin(timeSec * 0.22f) * 0.032f else 0f
  val orbitY = if (isSplashMode) cos(timeSec * 0.18f) * 0.022f else 0f
  val orbitZ = if (isSplashMode) sin(timeSec * 0.15f) * 0.024f else 0f

  var camX = orbitX + sin(lookYawRad) * 0.44f
  var camY = orbitY + sin(lookPitchRad) * 0.34f
  var camZ = baseZ + orbitZ

  var lookX = -sin(lookYawRad) * 0.42f
  var lookY = STATION_CENTER_Y - sin(lookPitchRad) * 0.32f
  var lookZ = STATION_CENTER_Z

  if (!isSplashMode && diveTearIdx in NEXUS_3D_RIFT_TEARS.indices && diveProgress > 0.001f) {
    val target = NEXUS_3D_RIFT_TEARS[diveTearIdx]
    val ease = diveProgress * diveProgress * (3f - 2f * diveProgress)
    val diveTargetX = if (diveTearIdx == 0) STATION_CENTER_X else target.worldX * 0.34f
    val diveTargetY = if (diveTearIdx == 0) STATION_CENTER_Y else target.worldY * 0.34f
    camX += (diveTargetX - camX) * (ease * 0.74f)
    camY += (diveTargetY - camY) * (ease * 0.74f)
    camZ += (0.86f - camZ) * (ease * 0.80f)
    lookX += (diveTargetX - lookX) * ease
    lookY += (diveTargetY - lookY) * ease
    lookZ += (STATION_CENTER_Z - lookZ) * ease
  }

  var fx = lookX - camX
  var fy = lookY - camY
  var fz = lookZ - camZ
  val fLen = sqrt(max(1e-6f, fx * fx + fy * fy + fz * fz))
  fx /= fLen
  fy /= fLen
  fz /= fLen

  var rx = -fz
  var ry = 0f
  var rz = fx
  val rLen = sqrt(max(1e-6f, rx * rx + ry * ry + rz * rz))
  rx /= rLen
  ry /= rLen
  rz /= rLen

  val ux = ry * fz - rz * fy
  val uy = rz * fx - rx * fz
  val uz = rx * fy - ry * fx

  return CameraBasis3D(
    camX = camX,
    camY = camY,
    camZ = camZ,
    fwdX = fx,
    fwdY = fy,
    fwdZ = fz,
    rightX = rx,
    rightY = ry,
    rightZ = rz,
    upX = ux,
    upY = uy,
    upZ = uz,
    tanHalfFovY = tanHalfFovY,
    aspect = aspect,
  )
}

internal fun projectTearsWithBasis(
  basis: CameraBasis3D,
  viewportW: Float,
  viewportH: Float,
  @Suppress("UNUSED_PARAMETER") timeSec: Float,
): List<ProjectedRiftTearScreenState> {
  val safeW = max(1f, viewportW)
  val safeH = max(1f, viewportH)
  return NEXUS_3D_RIFT_TEARS.map { spec ->
    val wx = spec.worldX
    val wy = spec.worldY
    val wz = spec.worldZ

    val dx = wx - basis.camX
    val dy = wy - basis.camY
    val dz = wz - basis.camZ

    val vx = dx * basis.rightX + dy * basis.rightY + dz * basis.rightZ
    val vy = dx * basis.upX + dy * basis.upY + dz * basis.upZ
    val vz = dx * basis.fwdX + dy * basis.fwdY + dz * basis.fwdZ

    if (vz <= 0.12f) {
      ProjectedRiftTearScreenState(
        index = spec.index,
        node = spec.node,
        screenCenterX = safeW * 0.5f,
        screenCenterY = safeH * 0.5f,
        projectedWidthPx = 0f,
        projectedHeightPx = 0f,
        depthScale = 0f,
        visible = false,
      )
    } else {
      val ndcX = vx / (vz * basis.aspect * basis.tanHalfFovY)
      val ndcY = vy / (vz * basis.tanHalfFovY)
      val pxPerWorld = (safeH * 0.5f) / (vz * basis.tanHalfFovY)
      val projW = 2f * spec.halfWidthWorld * pxPerWorld
      val projH = 2f * spec.halfHeightWorld * pxPerWorld
      val cx = (0.5f + 0.5f * ndcX) * safeW
      val cy = (0.5f - 0.5f * ndcY) * safeH
      val visible =
        cx + projW * 0.5f > 0f &&
          cx - projW * 0.5f < safeW &&
          cy + projH * 0.5f > 0f &&
          cy - projH * 0.5f < safeH
      ProjectedRiftTearScreenState(
        index = spec.index,
        node = spec.node,
        screenCenterX = cx,
        screenCenterY = cy,
        projectedWidthPx = projW,
        projectedHeightPx = projH,
        depthScale = (BASE_CAMERA_Z / vz).coerceIn(0.55f, 2.2f),
        visible = visible,
      )
    }
  }
}

fun computeStaticProjectedTearStates(
  viewportW: Float,
  viewportH: Float,
): List<ProjectedRiftTearScreenState> {
  val basis =
    buildCameraBasis3D(
      viewportW = viewportW,
      viewportH = viewportH,
      timeSec = 0f,
      lookYawRad = 0f,
      lookPitchRad = 0f,
      diveTearIdx = -1,
      diveProgress = 0f,
      isSplashMode = false,
    )
  return projectTearsWithBasis(basis, viewportW, viewportH, 0f)
}

/**
 * Procedural 3D Mesh Builder (`11` floats per vertex: `pos(3) + normal(3) + color(3) + emissive(1) + radialT(1)`)
 * for the Multi-Ring 3D `NEXUS` Orbital Citadel, Counter-Rotating Docking Rings, 3D Containment Shield Ring,
 * 8 Golden-Cyan 3D Stabilizer Beams, and 8 Outward-Bracing Emitter Chevrons.
 */
private class StationMeshBuilder(initialFloats: Int = 24576) {
  private var data = FloatArray(initialFloats)
  var floatCount: Int = 0
    private set

  val vertexCount: Int
    get() = floatCount / FLOATS_PER_VERTEX

  private fun ensureCapacity(extraFloats: Int) {
    if (floatCount + extraFloats <= data.size) return
    var next = data.size * 2
    while (next < floatCount + extraFloats) next *= 2
    data = data.copyOf(next)
  }

  private fun pushVertex(
    px: Float, py: Float, pz: Float,
    nx: Float, ny: Float, nz: Float,
    r: Float, g: Float, b: Float,
    emissive: Float,
    radialT: Float,
  ) {
    ensureCapacity(FLOATS_PER_VERTEX)
    var i = floatCount
    data[i++] = px; data[i++] = py; data[i++] = pz
    data[i++] = nx; data[i++] = ny; data[i++] = nz
    data[i++] = r; data[i++] = g; data[i++] = b
    data[i++] = emissive
    data[i++] = radialT
    floatCount = i
  }

  fun addTri(
    ax: Float, ay: Float, az: Float,
    bx: Float, by: Float, bz: Float,
    cx: Float, cy: Float, cz: Float,
    r: Float, g: Float, b: Float,
    emissive: Float = 0f,
    radialT: Float = -1f,
  ) {
    val ux = bx - ax; val uy = by - ay; val uz = bz - az
    val vx = cx - ax; val vy = cy - ay; val vz = cz - az
    var nx = uy * vz - uz * vy
    var ny = uz * vx - ux * vz
    var nz = ux * vy - uy * vx
    val nLen = sqrt(max(1e-8f, nx * nx + ny * ny + nz * nz))
    nx /= nLen; ny /= nLen; nz /= nLen
    pushVertex(ax, ay, az, nx, ny, nz, r, g, b, emissive, radialT)
    pushVertex(bx, by, bz, nx, ny, nz, r, g, b, emissive, radialT)
    pushVertex(cx, cy, cz, nx, ny, nz, r, g, b, emissive, radialT)
  }

  fun addTriGradRadial(
    ax: Float, ay: Float, az: Float, ta: Float, ra: Float, ga: Float, ba: Float,
    bx: Float, by: Float, bz: Float, tb: Float, rb: Float, gb: Float, bb: Float,
    cx: Float, cy: Float, cz: Float, tc: Float, rc: Float, gc: Float, bc: Float,
    emissive: Float,
  ) {
    val ux = bx - ax; val uy = by - ay; val uz = bz - az
    val vx = cx - ax; val vy = cy - ay; val vz = cz - az
    var nx = uy * vz - uz * vy
    var ny = uz * vx - ux * vz
    var nz = ux * vy - uy * vx
    val nLen = sqrt(max(1e-8f, nx * nx + ny * ny + nz * nz))
    nx /= nLen; ny /= nLen; nz /= nLen
    pushVertex(ax, ay, az, nx, ny, nz, ra, ga, ba, emissive, ta)
    pushVertex(bx, by, bz, nx, ny, nz, rb, gb, bb, emissive, tb)
    pushVertex(cx, cy, cz, nx, ny, nz, rc, gc, bc, emissive, tc)
  }

  fun addQuad(
    x0: Float, y0: Float, z0: Float,
    x1: Float, y1: Float, z1: Float,
    x2: Float, y2: Float, z2: Float,
    x3: Float, y3: Float, z3: Float,
    r: Float, g: Float, b: Float,
    emissive: Float = 0f,
    radialT: Float = -1f,
  ) {
    addTri(x0, y0, z0, x1, y1, z1, x2, y2, z2, r, g, b, emissive, radialT)
    addTri(x0, y0, z0, x2, y2, z2, x3, y3, z3, r, g, b, emissive, radialT)
  }

  /**
   * Builds a tapered polygonal frustum around the local `Z` spire axis (`z0 -> z1`, radii `r0 -> r1`).
   */
  fun addSpireFrustumZ(
    sides: Int,
    z0: Float,
    z1: Float,
    r0: Float,
    r1: Float,
    r: Float,
    g: Float,
    b: Float,
    emissive: Float = 0f,
    capBottom: Boolean = false,
    capTop: Boolean = false,
    angleOffset: Float = 0f,
  ) {
    val step = (PI.toFloat() * 2f) / sides.toFloat()
    for (i in 0 until sides) {
      val a0 = angleOffset + i * step
      val a1 = angleOffset + (i + 1) * step
      val c0 = cos(a0); val s0 = sin(a0)
      val c1 = cos(a1); val s1 = sin(a1)
      if (r0 > 1e-4f && r1 > 1e-4f) {
        addQuad(
          c0 * r0, s0 * r0, z0,
          c1 * r0, s1 * r0, z0,
          c1 * r1, s1 * r1, z1,
          c0 * r1, s0 * r1, z1,
          r, g, b, emissive,
        )
      } else if (r1 <= 1e-4f) {
        addTri(
          c0 * r0, s0 * r0, z0,
          c1 * r0, s1 * r0, z0,
          0f, 0f, z1,
          r, g, b, emissive,
        )
      } else {
        addTri(
          0f, 0f, z0,
          c1 * r1, s1 * r1, z1,
          c0 * r1, s0 * r1, z1,
          r, g, b, emissive,
        )
      }
      if (capTop && r1 > 1e-4f) {
        addTri(0f, 0f, z1, c0 * r1, s0 * r1, z1, c1 * r1, s1 * r1, z1, r * 1.12f, g * 1.12f, b * 1.12f, emissive)
      }
      if (capBottom && r0 > 1e-4f) {
        addTri(0f, 0f, z0, c1 * r0, s1 * r0, z0, c0 * r0, s0 * r0, z0, r * 0.82f, g * 0.82f, b * 0.82f, emissive)
      }
    }
  }

  /**
   * Builds a beveled 4-sided diamond/chamfered 3D ring lying in the local `(X, Y)` disc plane.
   */
  fun addBeveledRingXY(
    segments: Int,
    majorR: Float,
    halfRadialW: Float,
    halfHeightZ: Float,
    hullR: Float, hullG: Float, hullB: Float,
    innerTrimR: Float, innerTrimG: Float, innerTrimB: Float,
    innerEmissive: Float,
    outerTrimR: Float, outerTrimG: Float, outerTrimB: Float,
    outerEmissive: Float,
  ) {
    val step = (PI.toFloat() * 2f) / segments.toFloat()
    val rIn = majorR - halfRadialW
    val rMid = majorR
    val rOut = majorR + halfRadialW
    for (i in 0 until segments) {
      val a0 = i * step
      val a1 = (i + 1) * step
      val c0 = cos(a0); val s0 = sin(a0)
      val c1 = cos(a1); val s1 = sin(a1)

      // Top-inner slope (brushed titanium)
      addQuad(
        c0 * rIn, s0 * rIn, 0f,
        c1 * rIn, s1 * rIn, 0f,
        c1 * rMid, s1 * rMid, halfHeightZ,
        c0 * rMid, s0 * rMid, halfHeightZ,
        innerTrimR, innerTrimG, innerTrimB, innerEmissive,
      )
      // Top-outer slope (armored hull)
      addQuad(
        c0 * rMid, s0 * rMid, halfHeightZ,
        c1 * rMid, s1 * rMid, halfHeightZ,
        c1 * rOut, s1 * rOut, 0f,
        c0 * rOut, s0 * rOut, 0f,
        hullR, hullG, hullB, 0f,
      )
      // Bottom-outer slope
      addQuad(
        c0 * rOut, s0 * rOut, 0f,
        c1 * rOut, s1 * rOut, 0f,
        c1 * rMid, s1 * rMid, -halfHeightZ,
        c0 * rMid, s0 * rMid, -halfHeightZ,
        outerTrimR, outerTrimG, outerTrimB, outerEmissive,
      )
      // Bottom-inner slope
      addQuad(
        c0 * rMid, s0 * rMid, -halfHeightZ,
        c1 * rMid, s1 * rMid, -halfHeightZ,
        c1 * rIn, s1 * rIn, 0f,
        c0 * rIn, s0 * rIn, 0f,
        hullR * 0.82f, hullG * 0.82f, hullB * 0.86f, 0f,
      )
    }
  }

  fun addOrientedBoxXY(
    angleRad: Float,
    rStart: Float,
    rEnd: Float,
    halfTangentialW: Float,
    zBottom: Float,
    zTop: Float,
    r: Float, g: Float, b: Float,
    emissive: Float = 0f,
  ) {
    val ca = cos(angleRad); val sa = sin(angleRad)
    val px = -sa * halfTangentialW; val py = ca * halfTangentialW

    val x0L = ca * rStart + px; val y0L = sa * rStart + py
    val x0R = ca * rStart - px; val y0R = sa * rStart - py
    val x1L = ca * rEnd + px; val y1L = sa * rEnd + py
    val x1R = ca * rEnd - px; val y1R = sa * rEnd - py

    // Top (+Z)
    addQuad(x0R, y0R, zTop, x1R, y1R, zTop, x1L, y1L, zTop, x0L, y0L, zTop, r, g, b, emissive)
    // Bottom (-Z)
    addQuad(x0L, y0L, zBottom, x1L, y1L, zBottom, x1R, y1R, zBottom, x0R, y0R, zBottom, r * 0.78f, g * 0.78f, b * 0.82f, emissive)
    // Outer end (rEnd)
    addQuad(x1R, y1R, zBottom, x1L, y1L, zBottom, x1L, y1L, zTop, x1R, y1R, zTop, r * 1.08f, g * 1.08f, b * 1.08f, emissive)
    // Inner end (rStart)
    addQuad(x0L, y0L, zBottom, x0R, y0R, zBottom, x0R, y0R, zTop, x0L, y0L, zTop, r * 0.88f, g * 0.88f, b * 0.88f, emissive)
    // Left flank
    addQuad(x0L, y0L, zBottom, x0L, y0L, zTop, x1L, y1L, zTop, x1L, y1L, zBottom, r * 0.92f, g * 0.92f, b * 0.95f, emissive)
    // Right flank
    addQuad(x1R, y1R, zBottom, x1R, y1R, zTop, x0R, y0R, zTop, x0R, y0R, zBottom, r * 0.92f, g * 0.92f, b * 0.95f, emissive)
  }

  fun toFloatBuffer(): FloatBuffer {
    val buf = ByteBuffer.allocateDirect(floatCount * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    buf.put(data, 0, floatCount)
    buf.position(0)
    return buf
  }

  companion object {
    const val FLOATS_PER_VERTEX = 11
    const val STRIDE_BYTES = FLOATS_PER_VERTEX * 4

    /**
     * Builds the central dark-titanium octagonal `NEXUS` Command Citadel Spire with twinkling
     * cyan/gold micro-windows, central reactor heart, and 4 armored docking pylons.
     */
    fun buildCentralSpireMesh(): StationMeshBuilder {
      val m = StationMeshBuilder(12288)
      // Dark brushed titanium-obsidian palette (#0D1729 / #1C2E4A / #2A4365)
      val darkHullR = 0.052f; val darkHullG = 0.092f; val darkHullB = 0.165f
      val midHullR = 0.110f; val midHullG = 0.180f; val midHullB = 0.292f
      val litBevelR = 0.175f; val litBevelG = 0.275f; val litBevelB = 0.420f

      // Lower deep-space reactor keel (-0.34 -> -0.05)
      m.addSpireFrustumZ(8, -0.34f, -0.22f, 0.0f, 0.055f, darkHullR, darkHullG, darkHullB)
      m.addSpireFrustumZ(8, -0.22f, -0.09f, 0.055f, 0.115f, midHullR, midHullG, midHullB, capTop = true)
      // Glowing lower keel cyan thruster/stabilizer band
      m.addSpireFrustumZ(8, -0.105f, -0.088f, 0.117f, 0.119f, 0.0f, 0.96f, 0.83f, emissive = 1.35f)

      // Central Reactor Heart & Octagonal Command Citadel (-0.09 -> +0.16)
      m.addSpireFrustumZ(8, -0.09f, -0.02f, 0.138f, 0.156f, darkHullR, darkHullG, darkHullB, capBottom = true)
      // Glowing Solar-Gold & Cyan Reactor Core Band around z = -0.01..+0.03
      m.addSpireFrustumZ(12, -0.018f, 0.026f, 0.148f, 0.148f, 0.05f, 0.95f, 0.88f, emissive = 1.65f)
      m.addSpireFrustumZ(8, 0.026f, 0.125f, 0.156f, 0.122f, midHullR, midHullG, midHullB, capTop = true)
      m.addSpireFrustumZ(8, 0.125f, 0.225f, 0.102f, 0.072f, litBevelR, litBevelG, litBevelB, capTop = true)
      // Upper Command Bridge & Tall Sensor Mast (+0.225 -> +0.40)
      m.addSpireFrustumZ(8, 0.225f, 0.305f, 0.052f, 0.028f, midHullR, midHullG, midHullB)
      m.addSpireFrustumZ(6, 0.305f, 0.405f, 0.018f, 0.002f, litBevelR, litBevelG, litBevelB)
      // Apex Beacon Tip (HDR Solar-Gold / Cyan)
      m.addSpireFrustumZ(8, 0.385f, 0.415f, 0.014f, 0.0f, 0.98f, 0.82f, 0.15f, emissive = 1.85f)

      // Twinkling Cyan & Solar-Gold Micro-Windows across the 8 Citadel Faces
      val octStep = (PI.toFloat() * 2f) / 8f
      for (face in 0 until 8) {
        val midAng = (face + 0.5f) * octStep
        for (tier in 0 until 3) {
          val zBot = 0.042f + tier * 0.025f
          val zTop = zBot + 0.012f
          val tierFrac = (zBot - 0.026f) / (0.125f - 0.026f)
          val faceR = (0.156f + (0.122f - 0.156f) * tierFrac) * cos(octStep * 0.5f) + 0.003f
          val isGold = (face + tier) % 3 == 0
          val wr = if (isGold) 0.98f else 0.00f
          val wg = if (isGold) 0.80f else 0.96f
          val wb = if (isGold) 0.12f else 0.85f
          m.addOrientedBoxXY(
            angleRad = midAng,
            rStart = faceR - 0.002f,
            rEnd = faceR + 0.003f,
            halfTangentialW = 0.018f,
            zBottom = zBot,
            zTop = zTop,
            r = wr, g = wg, b = wb,
            emissive = 1.42f,
          )
        }
      }

      // 8 Radial Collar Anchor Buttresses around z = -0.015..+0.025 (from r = 0.135 -> 0.185)
      for (k in 0 until 8) {
        val ang = k * (PI.toFloat() * 0.25f)
        m.addOrientedBoxXY(
          angleRad = ang,
          rStart = 0.130f,
          rEnd = 0.186f,
          halfTangentialW = if (k % 2 == 0) 0.022f else 0.015f,
          zBottom = -0.018f,
          zTop = 0.026f,
          r = midHullR, g = midHullG, b = midHullB,
        )
        m.addOrientedBoxXY(
          angleRad = ang,
          rStart = 0.168f,
          rEnd = 0.192f,
          halfTangentialW = 0.010f,
          zBottom = 0.026f,
          zTop = 0.035f,
          r = 0.98f, g = 0.80f, b = 0.10f,
          emissive = 1.35f,
        )
      }
      return m
    }

    /**
     * Builds the Outer Sovereign Docking Ring (`R = 0.44f`) with 8 armored docking clamps.
     */
    fun buildOuterDockingRingMesh(): StationMeshBuilder {
      val m = StationMeshBuilder(8192)
      m.addBeveledRingXY(
        segments = 44,
        majorR = 0.44f,
        halfRadialW = 0.032f,
        halfHeightZ = 0.019f,
        hullR = 0.115f, hullG = 0.190f, hullB = 0.305f,
        innerTrimR = 0.05f, innerTrimG = 0.82f, innerTrimB = 0.96f,
        innerEmissive = 1.22f,
        outerTrimR = 0.075f, outerTrimG = 0.130f, outerTrimB = 0.220f,
        outerEmissive = 0f,
      )
      for (k in 0 until 8) {
        val ang = k * (PI.toFloat() * 0.25f)
        m.addOrientedBoxXY(
          angleRad = ang,
          rStart = 0.395f,
          rEnd = 0.485f,
          halfTangentialW = 0.020f,
          zBottom = -0.024f,
          zTop = 0.024f,
          r = 0.165f, g = 0.260f, b = 0.395f,
        )
        // Solar-gold docking beacon light on each clamp
        m.addOrientedBoxXY(
          angleRad = ang,
          rStart = 0.402f,
          rEnd = 0.422f,
          halfTangentialW = 0.009f,
          zBottom = 0.024f,
          zTop = 0.031f,
          r = 0.98f, g = 0.80f, b = 0.10f,
          emissive = 1.45f,
        )
      }
      return m
    }

    /**
     * Builds the Inner Counter-Rotating Gyro Ring (`R = 0.28f`).
     */
    fun buildInnerGyroRingMesh(): StationMeshBuilder {
      val m = StationMeshBuilder(6144)
      m.addBeveledRingXY(
        segments = 36,
        majorR = 0.28f,
        halfRadialW = 0.022f,
        halfHeightZ = 0.014f,
        hullR = 0.140f, hullG = 0.225f, hullB = 0.355f,
        innerTrimR = 0.98f, innerTrimG = 0.80f, innerTrimB = 0.12f,
        innerEmissive = 1.28f,
        outerTrimR = 0.00f, outerTrimG = 0.96f, outerTrimB = 0.83f,
        outerEmissive = 1.15f,
      )
      for (k in 0 until 4) {
        val ang = k * (PI.toFloat() * 0.5f) + 0.39f
        m.addOrientedBoxXY(
          angleRad = ang,
          rStart = 0.248f,
          rEnd = 0.312f,
          halfTangentialW = 0.015f,
          zBottom = -0.018f,
          zTop = 0.018f,
          r = 0.20f, g = 0.31f, b = 0.46f,
        )
      }
      return m
    }

    /**
     * Builds the **3D Containment Shield Ring (`R = 0.92f`) + 8 Golden-Cyan 3D Stabilizer Beams +
     * 8 Outward-Bracing 3D Emitter Chevrons** visibly pushing outward to hold back storm collapse.
     */
    fun buildContainmentAssemblyMesh(): StationMeshBuilder {
      val m = StationMeshBuilder(16384)
      val shieldR = SANCTUARY_SHIELD_RADIUS

      // 1. Crisp 3D Containment Shield Torus Ring at R = 0.92f
      m.addBeveledRingXY(
        segments = 64,
        majorR = shieldR,
        halfRadialW = 0.018f,
        halfHeightZ = 0.012f,
        hullR = 0.08f, hullG = 0.28f, hullB = 0.44f,
        innerTrimR = 0.00f, innerTrimG = 0.96f, innerTrimB = 0.85f,
        innerEmissive = 1.52f,
        outerTrimR = 0.22f, outerTrimG = 0.74f, outerTrimB = 0.98f,
        outerEmissive = 1.38f,
      )

      // 2. 8 Golden-Cyan 3D Stabilizer Beams (r = 0.175f -> 0.905f) + 8 Outward-Bracing Emitter Chevrons
      val beamSteps = 6
      val rStart = 0.175f
      val rEnd = shieldR - 0.015f
      for (k in 0 until 8) {
        val ang = k * (PI.toFloat() * 0.25f)
        val ca = cos(ang)
        val sa = sin(ang)
        val px = -sa
        val py = ca

        // Segmented 3D diamond-cross-section energy beam from Solar-Gold collar emitter to Bioluminescent Cyan shield rim
        for (s in 0 until beamSteps) {
          val t0 = s.toFloat() / beamSteps.toFloat()
          val t1 = (s + 1).toFloat() / beamSteps.toFloat()
          val rad0 = rStart + (rEnd - rStart) * t0
          val rad1 = rStart + (rEnd - rStart) * t1
          val w0 = 0.0105f * (1f - 0.22f * t0)
          val w1 = 0.0105f * (1f - 0.22f * t1)
          val h0 = 0.0085f * (1f - 0.20f * t0)
          val h1 = 0.0085f * (1f - 0.20f * t1)

          // Smooth gradient from Solar-Gold (#FACC15) near station collar -> Cyan (#00F5D4) into containment rim
          val goldMix0 = (1f - t0 * 1.45f).coerceIn(0f, 1f)
          val goldMix1 = (1f - t1 * 1.45f).coerceIn(0f, 1f)
          val rCol0 = 0.00f * (1f - goldMix0) + 0.98f * goldMix0
          val gCol0 = 0.96f * (1f - goldMix0) + 0.82f * goldMix0
          val bCol0 = 0.84f * (1f - goldMix0) + 0.12f * goldMix0
          val rCol1 = 0.00f * (1f - goldMix1) + 0.98f * goldMix1
          val gCol1 = 0.96f * (1f - goldMix1) + 0.82f * goldMix1
          val bCol1 = 0.84f * (1f - goldMix1) + 0.12f * goldMix1

          val top0x = ca * rad0; val top0y = sa * rad0; val top0z = h0
          val top1x = ca * rad1; val top1y = sa * rad1; val top1z = h1
          val bot0x = ca * rad0; val bot0y = sa * rad0; val bot0z = -h0
          val bot1x = ca * rad1; val bot1y = sa * rad1; val bot1z = -h1
          val lft0x = ca * rad0 + px * w0; val lft0y = sa * rad0 + py * w0
          val lft1x = ca * rad1 + px * w1; val lft1y = sa * rad1 + py * w1
          val rgt0x = ca * rad0 - px * w0; val rgt0y = sa * rad0 - py * w0
          val rgt1x = ca * rad1 - px * w1; val rgt1y = sa * rad1 - py * w1

          val beamEmissive = 1.48f
          // Top-left facet
          m.addTriGradRadial(top0x, top0y, top0z, t0, rCol0, gCol0, bCol0, lft0x, lft0y, 0f, t0, rCol0, gCol0, bCol0, lft1x, lft1y, 0f, t1, rCol1, gCol1, bCol1, beamEmissive)
          m.addTriGradRadial(top0x, top0y, top0z, t0, rCol0, gCol0, bCol0, lft1x, lft1y, 0f, t1, rCol1, gCol1, bCol1, top1x, top1y, top1z, t1, rCol1, gCol1, bCol1, beamEmissive)
          // Top-right facet
          m.addTriGradRadial(rgt0x, rgt0y, 0f, t0, rCol0, gCol0, bCol0, top0x, top0y, top0z, t0, rCol0, gCol0, bCol0, top1x, top1y, top1z, t1, rCol1, gCol1, bCol1, beamEmissive)
          m.addTriGradRadial(rgt0x, rgt0y, 0f, t0, rCol0, gCol0, bCol0, top1x, top1y, top1z, t1, rCol1, gCol1, bCol1, rgt1x, rgt1y, 0f, t1, rCol1, gCol1, bCol1, beamEmissive)
          // Bottom-left facet
          m.addTriGradRadial(lft0x, lft0y, 0f, t0, rCol0, gCol0, bCol0, bot0x, bot0y, bot0z, t0, rCol0, gCol0, bCol0, bot1x, bot1y, bot1z, t1, rCol1, gCol1, bCol1, beamEmissive)
          m.addTriGradRadial(lft0x, lft0y, 0f, t0, rCol0, gCol0, bCol0, bot1x, bot1y, bot1z, t1, rCol1, gCol1, bCol1, lft1x, lft1y, 0f, t1, rCol1, gCol1, bCol1, beamEmissive)
          // Bottom-right facet
          m.addTriGradRadial(bot0x, bot0y, bot0z, t0, rCol0, gCol0, bCol0, rgt0x, rgt0y, 0f, t0, rCol0, gCol0, bCol0, rgt1x, rgt1y, 0f, t1, rCol1, gCol1, bCol1, beamEmissive)
          m.addTriGradRadial(bot0x, bot0y, bot0z, t0, rCol0, gCol0, bCol0, rgt1x, rgt1y, 0f, t1, rCol1, gCol1, bCol1, bot1x, bot1y, bot1z, t1, rCol1, gCol1, bCol1, beamEmissive)
        }

        // Armored Pylon Node Socket on the Containment Ring (r = 0.89f..0.95f)
        m.addOrientedBoxXY(
          angleRad = ang,
          rStart = shieldR - 0.030f,
          rEnd = shieldR + 0.026f,
          halfTangentialW = 0.026f,
          zBottom = -0.018f,
          zTop = 0.018f,
          r = 0.125f, g = 0.215f, b = 0.345f,
        )

        // 3D Outward-Bracing V-Shaped Emitter Chevron (r = 0.935f -> 1.035f) visibly bracing back the outer storm!
        val chevBaseR = shieldR + 0.015f
        val chevTipR = shieldR + 0.108f
        val chevWingSpan = 0.068f
        val tipX = ca * chevTipR
        val tipY = sa * chevTipR
        val wingLx = ca * chevBaseR + px * chevWingSpan
        val wingLy = sa * chevBaseR + py * chevWingSpan
        val wingRx = ca * chevBaseR - px * chevWingSpan
        val wingRy = sa * chevBaseR - py * chevWingSpan
        val throatX = ca * (chevBaseR + 0.028f)
        val throatY = sa * (chevBaseR + 0.028f)

        // Top armored solar-gold & cyan chevron wings
        m.addTri(throatX, throatY, 0.016f, wingLx, wingLy, 0.004f, tipX, tipY, 0.0f, 0.98f, 0.82f, 0.14f, emissive = 1.46f, radialT = 1.0f)
        m.addTri(throatX, throatY, 0.016f, tipX, tipY, 0.0f, wingRx, wingRy, 0.004f, 0.00f, 0.96f, 0.85f, emissive = 1.52f, radialT = 1.0f)
        // Bottom chevron wings
        m.addTri(throatX, throatY, -0.016f, tipX, tipY, 0.0f, wingLx, wingLy, -0.004f, 0.00f, 0.82f, 0.92f, emissive = 1.32f, radialT = 1.0f)
        m.addTri(throatX, throatY, -0.016f, wingRx, wingRy, -0.004f, tipX, tipY, 0.0f, 0.98f, 0.78f, 0.12f, emissive = 1.32f, radialT = 1.0f)
      }
      return m
    }
  }
}

/**
 * Live 3D Playfield Ship Entity undocking, patrolling in 3D inside `shieldR`, and docking back at the
 * central 3D `NEXUS` Orbital Station.
 */
private class HubTrafficShip(
  var shipId: Int = 1,
  var routeType: Int = 0, // 0 = UNDOCK_TO_PATROL, 1 = SANCTUARY_ORBIT_PATROL, 2 = PATROL_TO_DOCK
  var progress: Float = 0f,
  var durationSec: Float = 6.5f,
  var p0x: Float = 0f, var p0y: Float = 0f, var p0z: Float = 0f,
  var p1x: Float = 0f, var p1y: Float = 0f, var p1z: Float = 0f,
  var p2x: Float = 0f, var p2y: Float = 0f, var p2z: Float = 0f,
  var p3x: Float = 0f, var p3y: Float = 0f, var p3z: Float = 0f,
  var curX: Float = 0f, var curY: Float = 0f, var curZ: Float = 0f,
  var dirX: Float = 1f, var dirY: Float = 0f, var dirZ: Float = 0f,
  var bankRad: Float = 0f,
  var orbitAnchorAngle: Float = 0f,
  val trailHistoryX: FloatArray = FloatArray(TRAIL_POINTS),
  val trailHistoryY: FloatArray = FloatArray(TRAIL_POINTS),
  val trailHistoryZ: FloatArray = FloatArray(TRAIL_POINTS),
  var trailInitialized: Boolean = false,
) {
  companion object {
    const val TRAIL_POINTS = 10
  }
}

/**
 * Hardware-accelerated OpenGL ES 3.0 (`#version 300 es`) `Abyssal-Garden` 3D Safe-Zone Sanctuary Renderer:
 * - Choreographer hardware VSYNC pacing (`eglSwapInterval(1)` + EMA `dt` smoothing).
 * - Zero tie-dye magenta/rainbow swirls:
 *   - Inside `r < shieldR`: Calm volumetric `#020814` -> `#041428` abyssal space-ocean clarity with angled
 *     light shafts, gentle cyan/sapphire caustic shimmer (`0.10..0.22`), crisp `1.0x` starlight, and drifting
 *     cyan/gold depth motes.
 *   - At `r == shieldR`: Braced `#00F5D4` / `#38BDF8` 3D Containment Shield Ring (`R = 0.92f`) with 8
 *     golden-cyan 3D stabilizer beams & 8 outward-bracing emitter chevrons radiating outward ripples.
 *   - Outside `r > shieldR`: Dark encroaching abyssal storm clouds (`#050914`, `#0B192E`, `#1E3A5F` / `#0284C7`
 *     ridges + fine ice-cyan veins) pressing inward and physically held back from collapsing in.
 * - High-contrast 3D Multi-Ring `NEXUS` Orbital Citadel + live `128x128` Playfield ships patrolling in 3D under
 *   hardware `GL_DEPTH_TEST`, finished with half-res `>1.05` HDR bloom & haze-free ACES Filmic Tonemap.
 */
class NexusSpaceGlView(context: Context) :
  TextureView(context), TextureView.SurfaceTextureListener {

  @Volatile var isSplashMode: Boolean = false
  @Volatile var dimFactor: Float = 1.0f
  @Volatile var focusedTearIndex: Int = -1
  @Volatile private var activeDiveTearIdx: Int = -1
  @Volatile private var activeDiveProgress: Float = 0f

  @Volatile private var targetLookYawRad: Float = 0f
  @Volatile private var targetLookPitchRad: Float = 0f
  @Volatile private var currentLookYawRad: Float = 0f
  @Volatile private var currentLookPitchRad: Float = 0f
  @Volatile private var springBackActive: Boolean = true
  @Volatile private var latestTimeSec: Float = 0f

  @Volatile private var onlinePilotShipIds: IntArray = intArrayOf(1)
  @Volatile private var holoOnlinePilots: Int = 1
  @Volatile private var holoUnreadComms: Int = 0
  @Volatile private var projectionDirty: Boolean = true

  private var renderThread: GlSpaceRenderThread? = null

  init {
    isOpaque = false
    if (!isHeadlessGlEnvironment()) {
      surfaceTextureListener = this
    }
  }

  fun consumeProjectionDirty(): Boolean {
    if (projectionDirty) {
      projectionDirty = false
      return true
    }
    return false
  }

  fun updateStationHologramTelemetry(onlinePilots: Int, unreadComms: Int) {
    holoOnlinePilots = onlinePilots.coerceAtLeast(1)
    holoUnreadComms = unreadComms.coerceAtLeast(0)
  }

  fun updateOnlinePilotShips(shipIds: IntArray) {
    onlinePilotShipIds =
      if (shipIds.isEmpty()) {
        intArrayOf(1)
      } else {
        IntArray(shipIds.size) { i -> shipIds[i].coerceIn(1, 10) }
      }
  }

  fun addCameraLookDelta(dxPx: Float, dyPx: Float) {
    val w = max(1f, width.toFloat())
    val h = max(1f, height.toFloat())
    springBackActive = false
    targetLookYawRad = (targetLookYawRad - (dxPx / w) * 0.42f).coerceIn(-0.22f, 0.22f)
    targetLookPitchRad = (targetLookPitchRad + (dyPx / h) * 0.30f).coerceIn(-0.15f, 0.15f)
    projectionDirty = true
  }

  fun releaseCameraLookSpring() {
    springBackActive = true
    projectionDirty = true
  }

  fun triggerTearDive(tearIndex: Int) {
    activeDiveTearIdx = tearIndex
    activeDiveProgress = 0.01f
    projectionDirty = true
  }

  fun triggerDiveIntoTear(tearIndex: Int) = triggerTearDive(tearIndex)

  fun clearTearDive() {
    activeDiveTearIdx = -1
    activeDiveProgress = 0f
    projectionDirty = true
  }

  fun resetCameraDive() = clearTearDive()

  fun computeProjectedTearStates(
    viewportW: Float = width.toFloat(),
    viewportH: Float = height.toFloat(),
  ): List<ProjectedRiftTearScreenState> {
    val basis =
      buildCameraBasis3D(
        viewportW = viewportW,
        viewportH = viewportH,
        timeSec = latestTimeSec,
        lookYawRad = currentLookYawRad,
        lookPitchRad = currentLookPitchRad,
        diveTearIdx = activeDiveTearIdx,
        diveProgress = activeDiveProgress,
        isSplashMode = isSplashMode,
      )
    return projectTearsWithBasis(basis, viewportW, viewportH, latestTimeSec)
  }

  override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
    if (isHeadlessGlEnvironment()) return
    projectionDirty = true
    stopRenderThread()
    renderThread =
      GlSpaceRenderThread(surface, max(1, width), max(1, height)).also { it.start() }
  }

  override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
    projectionDirty = true
    renderThread?.updateViewportSize(max(1, width), max(1, height))
  }

  override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
    stopRenderThread()
    return true
  }

  override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    if (!isHeadlessGlEnvironment() && isAvailable && renderThread == null) {
      surfaceTexture?.let { st ->
        onSurfaceTextureAvailable(st, max(1, width), max(1, height))
      }
    }
  }

  override fun onDetachedFromWindow() {
    stopRenderThread()
    super.onDetachedFromWindow()
  }

  private fun stopRenderThread() {
    val thread = renderThread ?: return
    renderThread = null
    thread.requestStop()
    runCatching { thread.join(350L) }
  }

  private inner class GlSpaceRenderThread(
    private val surfaceTexture: SurfaceTexture,
    initialWidth: Int,
    initialHeight: Int,
  ) : Thread("NexusSpaceGlES30Thread") {

    private val running = AtomicBoolean(true)
    @Volatile private var viewportW: Int = initialWidth
    @Volatile private var viewportH: Int = initialHeight

    private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
    private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE

    private var emptyVao = 0
    private var progScene = 0
    private var progSceneUpsample = 0
    private var progStation = 0
    private var progShipHull = 0
    private var progShipTrail = 0
    private var progBright = 0
    private var progBlur = 0
    private var progComposite = 0

    private var fboPlasma = 0
    private var texPlasma = 0
    private var plasmaW = 0
    private var plasmaH = 0
    private var fboScene = 0
    private var texScene = 0
    private var rboSceneDepth = 0
    private var fboBloomA = 0
    private var texBloomA = 0
    private var fboBloomB = 0
    private var texBloomB = 0
    private var allocatedW = 0
    private var allocatedH = 0

    // 4 Static 3D Station & Containment Mesh Groups
    private var vaoSpire = 0
    private var vboSpire = 0
    private var countSpire = 0

    private var vaoOuterRing = 0
    private var vboOuterRing = 0
    private var countOuterRing = 0

    private var vaoInnerRing = 0
    private var vboInnerRing = 0
    private var countInnerRing = 0

    private var vaoContainment = 0
    private var vboContainment = 0
    private var countContainment = 0

    private var texShipAtlas = 0
    private var bakedCustomShipVersion = -1
    private var bakedHullTrimStyle = -1
    private var vaoShipHull = 0
    private var vboShipHull = 0
    private var vaoShipTrail = 0
    private var vboShipTrail = 0
    private val shipHullScratch = FloatArray(32 * 6 * 7)
    private val shipHullBuffer: FloatBuffer =
      ByteBuffer.allocateDirect(shipHullScratch.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    private val shipTrailScratch = FloatArray(32 * (HubTrafficShip.TRAIL_POINTS + 2) * 6 * 7)
    private val shipTrailBuffer: FloatBuffer =
      ByteBuffer.allocateDirect(shipTrailScratch.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()

    private val trafficRng = Random(0x68AB54L)
    private val trafficShips = ArrayList<HubTrafficShip>(28)

    private val vsyncLock = Object()
    @Volatile private var pendingVsyncFrameNs: Long = 0L
    @Volatile private var hasPendingVsync: Boolean = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val vsyncCallback =
      object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
          if (!running.get()) return
          synchronized(vsyncLock) {
            pendingVsyncFrameNs = frameTimeNanos
            hasPendingVsync = true
            vsyncLock.notifyAll()
          }
          Choreographer.getInstance().postFrameCallback(this)
        }
      }

    fun updateViewportSize(w: Int, h: Int) {
      viewportW = w
      viewportH = h
      projectionDirty = true
    }

    fun requestStop() {
      running.set(false)
      synchronized(vsyncLock) {
        hasPendingVsync = true
        vsyncLock.notifyAll()
      }
      mainHandler.post {
        runCatching { Choreographer.getInstance().removeFrameCallback(vsyncCallback) }
      }
    }

    override fun run() {
      if (!initEglAndGl()) {
        releaseAllGlResources()
        return
      }

      mainHandler.post {
        if (running.get()) {
          runCatching { Choreographer.getInstance().postFrameCallback(vsyncCallback) }
        }
      }

      var startNs = 0L
      var prevFrameNs = 0L
      var smoothedDtSec = 1f / 60f
      var wasCameraMoving = false

      try {
        while (running.get()) {
          var vsyncNs: Long
          synchronized(vsyncLock) {
            if (!hasPendingVsync && running.get()) {
              runCatching { vsyncLock.wait(32L) }
            }
            hasPendingVsync = false
            vsyncNs = pendingVsyncFrameNs
          }
          if (!running.get()) break

          val frameNs = if (vsyncNs > 0L) vsyncNs else System.nanoTime()
          if (startNs == 0L) startNs = frameNs
          val rawDt =
            if (prevFrameNs == 0L) (1f / 60f)
            else ((frameNs - prevFrameNs) * 1e-9f).coerceIn(0.002f, 0.05f)
          prevFrameNs = frameNs
          smoothedDtSec += (rawDt - smoothedDtSec) * 0.22f
          val dtSec = smoothedDtSec.coerceIn(0.004f, 0.034f)
          val elapsedSec = ((frameNs - startNs) * 1e-9f).coerceAtLeast(0f)
          latestTimeSec = elapsedSec

          if (springBackActive) {
            targetLookYawRad += (0f - targetLookYawRad) * min(1f, dtSec * 4.5f)
            targetLookPitchRad += (0f - targetLookPitchRad) * min(1f, dtSec * 4.5f)
          }
          val smooth = min(1f, dtSec * 9.5f)
          currentLookYawRad += (targetLookYawRad - currentLookYawRad) * smooth
          currentLookPitchRad += (targetLookPitchRad - currentLookPitchRad) * smooth

          if (activeDiveTearIdx >= 0 && activeDiveProgress > 0f) {
            activeDiveProgress = (activeDiveProgress + dtSec * 2.8f).coerceAtMost(1f)
          }

          val cameraActiveNow =
            abs(currentLookYawRad) > 1e-4f ||
              abs(currentLookPitchRad) > 1e-4f ||
              abs(targetLookYawRad) > 1e-4f ||
              abs(targetLookPitchRad) > 1e-4f ||
              activeDiveProgress > 0f
          if (cameraActiveNow) {
            projectionDirty = true
            wasCameraMoving = true
          } else if (wasCameraMoving) {
            currentLookYawRad = 0f
            currentLookPitchRad = 0f
            targetLookYawRad = 0f
            targetLookPitchRad = 0f
            projectionDirty = true
            wasCameraMoving = false
          }

          val w = max(1, viewportW)
          val h = max(1, viewportH)
          runCatching {
            if (w != allocatedW || h != allocatedH) {
              allocateFramebuffers(w, h)
              projectionDirty = true
            }
            ensureShipAtlasUpToDate()
            stepTrafficSimulation(dtSec)

            drawFrame(w, h, elapsedSec)
            EGL14.eglSwapBuffers(eglDisplay, eglSurface)
          }.onFailure { err ->
            Log.e("NexusSpaceGlView", "Frame render error", err)
          }
        }
      } finally {
        mainHandler.post {
          runCatching { Choreographer.getInstance().removeFrameCallback(vsyncCallback) }
        }
        releaseAllGlResources()
      }
    }

    private fun initEglAndGl(): Boolean {
      return runCatching {
        eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        if (eglDisplay == EGL14.EGL_NO_DISPLAY) return false
        val vers = IntArray(2)
        if (!EGL14.eglInitialize(eglDisplay, vers, 0, vers, 1)) return false

        val configAttribs =
          intArrayOf(
            EGL14.EGL_RENDERABLE_TYPE, 0x0040, // EGL_OPENGL_ES3_BIT_KHR
            EGL14.EGL_RED_SIZE, 8,
            EGL14.EGL_GREEN_SIZE, 8,
            EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_DEPTH_SIZE, 0,
            EGL14.EGL_STENCIL_SIZE, 0,
            EGL14.EGL_NONE,
          )
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        if (!EGL14.eglChooseConfig(eglDisplay, configAttribs, 0, configs, 0, 1, numConfigs, 0) ||
          numConfigs[0] <= 0
        ) {
          return false
        }
        val chosenConfig = configs[0] ?: return false

        val ctxAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE)
        eglContext = EGL14.eglCreateContext(eglDisplay, chosenConfig, EGL14.EGL_NO_CONTEXT, ctxAttribs, 0)
        if (eglContext == EGL14.EGL_NO_CONTEXT) return false

        val surfAttribs = intArrayOf(EGL14.EGL_NONE)
        eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, chosenConfig, surfaceTexture, surfAttribs, 0)
        if (eglSurface == EGL14.EGL_NO_SURFACE) return false

        if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) return false
        EGL14.eglSwapInterval(eglDisplay, 1)

        val vaos = IntArray(1)
        GLES30.glGenVertexArrays(1, vaos, 0)
        emptyVao = vaos[0]

        progScene = linkProgram("progScene", FULLSCREEN_TRI_VERT_GLSL, ABYSSAL_SANCTUARY_SCENE_FRAG_GLSL)
        progSceneUpsample = linkProgram("progSceneUpsample", FULLSCREEN_TRI_VERT_GLSL, ABYSSAL_SCENE_UPSAMPLE_FRAG_GLSL)
        progStation = linkProgram("progStation", STATION_VERT_GLSL, STATION_FRAG_GLSL)
        progShipHull = linkProgram("progShipHull", SHIP_HULL_VERT_GLSL, SHIP_HULL_FRAG_GLSL)
        progShipTrail = linkProgram("progShipTrail", SHIP_TRAIL_VERT_GLSL, SHIP_TRAIL_FRAG_GLSL)
        progBright = linkProgram("progBright", FULLSCREEN_TRI_VERT_GLSL, BLOOM_BRIGHT_EXTRACT_FRAG_GLSL)
        progBlur = linkProgram("progBlur", FULLSCREEN_TRI_VERT_GLSL, BLOOM_GAUSSIAN_BLUR_FRAG_GLSL)
        progComposite = linkProgram("progComposite", FULLSCREEN_TRI_VERT_GLSL, FINAL_ACES_COMPOSITE_FRAG_GLSL)

        if (progScene == 0 || progSceneUpsample == 0 || progStation == 0 || progBright == 0 || progBlur == 0 || progComposite == 0) {
          Log.e(
            "NexusSpaceGlView",
            "Core GL program link failed: scene=$progScene upsample=$progSceneUpsample station=$progStation bright=$progBright blur=$progBlur comp=$progComposite",
          )
          return false
        }

        initStaticStationMeshes()
        initDynamicShipBuffers()
        true
      }.onFailure { err ->
        Log.e("NexusSpaceGlView", "initEglAndGl failed", err)
      }.getOrDefault(false)
    }

    private fun uploadStaticStationMesh(mesh: StationMeshBuilder): IntArray {
      val vaoArr = IntArray(1)
      val vboArr = IntArray(1)
      GLES30.glGenVertexArrays(1, vaoArr, 0)
      GLES30.glGenBuffers(1, vboArr, 0)
      val vao = vaoArr[0]
      val vbo = vboArr[0]
      val buf = mesh.toFloatBuffer()
      val stride = StationMeshBuilder.STRIDE_BYTES

      GLES30.glBindVertexArray(vao)
      GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
      GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, mesh.floatCount * 4, buf, GLES30.GL_STATIC_DRAW)

      // aPos (vec3)
      GLES30.glEnableVertexAttribArray(0)
      GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)
      // aNormal (vec3)
      GLES30.glEnableVertexAttribArray(1)
      GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)
      // aColor (vec3)
      GLES30.glEnableVertexAttribArray(2)
      GLES30.glVertexAttribPointer(2, 3, GLES30.GL_FLOAT, false, stride, 6 * 4)
      // aEmissiveRadial (vec2: emissive, radialT)
      GLES30.glEnableVertexAttribArray(3)
      GLES30.glVertexAttribPointer(3, 2, GLES30.GL_FLOAT, false, stride, 9 * 4)

      GLES30.glBindVertexArray(0)
      GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
      return intArrayOf(vao, vbo, mesh.vertexCount)
    }

    private fun initStaticStationMeshes() {
      val spireTriple = uploadStaticStationMesh(StationMeshBuilder.buildCentralSpireMesh())
      vaoSpire = spireTriple[0]; vboSpire = spireTriple[1]; countSpire = spireTriple[2]

      val outerTriple = uploadStaticStationMesh(StationMeshBuilder.buildOuterDockingRingMesh())
      vaoOuterRing = outerTriple[0]; vboOuterRing = outerTriple[1]; countOuterRing = outerTriple[2]

      val innerTriple = uploadStaticStationMesh(StationMeshBuilder.buildInnerGyroRingMesh())
      vaoInnerRing = innerTriple[0]; vboInnerRing = innerTriple[1]; countInnerRing = innerTriple[2]

      val containTriple = uploadStaticStationMesh(StationMeshBuilder.buildContainmentAssemblyMesh())
      vaoContainment = containTriple[0]; vboContainment = containTriple[1]; countContainment = containTriple[2]
    }

    private fun initDynamicShipBuffers() {
      val vaos = IntArray(2)
      val vbos = IntArray(2)
      GLES30.glGenVertexArrays(2, vaos, 0)
      GLES30.glGenBuffers(2, vbos, 0)

      vaoShipHull = vaos[0]
      vboShipHull = vbos[0]
      val hullStride = 7 * 4
      GLES30.glBindVertexArray(vaoShipHull)
      GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboShipHull)
      GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, shipHullScratch.size * 4, null, GLES30.GL_DYNAMIC_DRAW)
      GLES30.glEnableVertexAttribArray(0)
      GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, hullStride, 0)
      GLES30.glEnableVertexAttribArray(1)
      GLES30.glVertexAttribPointer(1, 2, GLES30.GL_FLOAT, false, hullStride, 3 * 4)
      GLES30.glEnableVertexAttribArray(2)
      GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, hullStride, 5 * 4)

      vaoShipTrail = vaos[1]
      vboShipTrail = vbos[1]
      val trailStride = 7 * 4
      GLES30.glBindVertexArray(vaoShipTrail)
      GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboShipTrail)
      GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, shipTrailScratch.size * 4, null, GLES30.GL_DYNAMIC_DRAW)
      GLES30.glEnableVertexAttribArray(0)
      GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, trailStride, 0)
      GLES30.glEnableVertexAttribArray(1)
      GLES30.glVertexAttribPointer(1, 4, GLES30.GL_FLOAT, false, trailStride, 3 * 4)

      GLES30.glBindVertexArray(0)
      GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }

    private fun ensureShipAtlasUpToDate() {
      val curCustomVer = RiftSpriteBaker.customShip9Version
      val curTrimStyle = RiftSpriteBaker.activeHullTrimStyle.coerceIn(0, 5)
      if (
        texShipAtlas != 0 &&
          curCustomVer == bakedCustomShipVersion &&
          curTrimStyle == bakedHullTrimStyle
      ) {
        return
      }
      bakedCustomShipVersion = curCustomVer
      bakedHullTrimStyle = curTrimStyle

      val tilePx = 256
      val atlasW = tilePx * 5
      val atlasH = tilePx * 2
      val atlasBmp = Bitmap.createBitmap(atlasW, atlasH, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(atlasBmp)
      val dstRect = android.graphics.Rect()
      for (shipId in 1..10) {
        val col = (shipId - 1) % 5
        val row = (shipId - 1) / 5
        val left = col * tilePx
        val top = row * tilePx
        dstRect.set(left, top, left + tilePx, top + tilePx)
        val sprite =
          RiftSpriteBaker.getShipSprite(
            shipId = shipId,
            isAllied = true,
            isHitFlashing = false,
            trimStyleOverride = curTrimStyle,
          )
        canvas.drawBitmap(sprite, null, dstRect, null)
      }

      if (texShipAtlas == 0) {
        val texArr = IntArray(1)
        GLES30.glGenTextures(1, texArr, 0)
        texShipAtlas = texArr[0]
      }
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texShipAtlas)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
      GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, atlasBmp, 0)
      GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
      atlasBmp.recycle()
    }

    private fun sanctuaryLocalToWorldX(lu: Float, lv: Float, ln: Float): Float {
      val f = DEFAULT_SANCTUARY_FRAME
      return STATION_CENTER_X + f.ux * lu + f.vx * lv + f.nx * ln
    }

    private fun sanctuaryLocalToWorldY(lu: Float, lv: Float, ln: Float): Float {
      val f = DEFAULT_SANCTUARY_FRAME
      return STATION_CENTER_Y + f.uy * lu + f.vy * lv + f.ny * ln
    }

    private fun sanctuaryLocalToWorldZ(lu: Float, lv: Float, ln: Float): Float {
      val f = DEFAULT_SANCTUARY_FRAME
      return STATION_CENTER_Z + f.uz * lu + f.vz * lv + f.nz * ln
    }

    /**
     * Assigns smooth 3D Bezier routes inside the tilted `R = 0.92f` Safe-Zone Sanctuary:
     * - `0`: Undock from the Outer Sovereign Docking Ring (`r ~ 0.24..0.44`) out to patrol orbit (`r ~ 0.62..0.80`).
     * - `1`: Curved 3D Sanctuary Patrol Arc inside `shieldR` (varying local `ln` height so ships pass
     *        both in front of and behind the 3D `NEXUS` Spire & Docking Rings under `GL_DEPTH_TEST`!).
     * - `2`: Return approach banking inward from Sanctuary Patrol to dock at the station collar (`r ~ 0.22`).
     */
    private fun assignNextRoute(ship: HubTrafficShip, slotIdx: Int, randomizeInitialProgress: Boolean) {
      val nextType =
        when {
          randomizeInitialProgress -> slotIdx % 3
          ship.routeType == 0 -> 1
          ship.routeType == 1 -> if (trafficRng.nextFloat() < 0.45f) 1 else 2
          else -> 0
        }
      ship.routeType = nextType
      ship.durationSec = 5.4f + trafficRng.nextFloat() * 2.6f
      ship.progress = if (randomizeInitialProgress) trafficRng.nextFloat() * 0.90f else 0f
      ship.trailInitialized = false

      if (randomizeInitialProgress) {
        ship.orbitAnchorAngle = (slotIdx * 1.18f) + trafficRng.nextFloat() * (PI.toFloat() * 2f)
      }
      val dir = if (slotIdx % 2 == 0) 1f else -1f
      val a0 = ship.orbitAnchorAngle
      val dockR = 0.24f + (slotIdx % 2) * 0.16f
      val patrolR = 0.56f + (slotIdx % 4) * 0.068f
      val hWave = if (slotIdx % 2 == 0) 0.09f else -0.08f

      when (nextType) {
        0 -> { // UNDOCK_TO_PATROL
          val a1 = a0 + dir * 0.55f
          val a2 = a0 + dir * 1.15f
          val a3 = a0 + dir * 1.65f
          ship.orbitAnchorAngle = a3
          val u0 = cos(a0) * dockR; val v0 = sin(a0) * dockR; val n0 = 0.02f
          val u1 = cos(a1) * (dockR + 0.14f); val v1 = sin(a1) * (dockR + 0.14f); val n1 = hWave * 0.65f
          val u2 = cos(a2) * (patrolR * 0.92f); val v2 = sin(a2) * (patrolR * 0.92f); val n2 = hWave
          val u3 = cos(a3) * patrolR; val v3 = sin(a3) * patrolR; val n3 = hWave * 0.45f
          ship.p0x = sanctuaryLocalToWorldX(u0, v0, n0); ship.p0y = sanctuaryLocalToWorldY(u0, v0, n0); ship.p0z = sanctuaryLocalToWorldZ(u0, v0, n0)
          ship.p1x = sanctuaryLocalToWorldX(u1, v1, n1); ship.p1y = sanctuaryLocalToWorldY(u1, v1, n1); ship.p1z = sanctuaryLocalToWorldZ(u1, v1, n1)
          ship.p2x = sanctuaryLocalToWorldX(u2, v2, n2); ship.p2y = sanctuaryLocalToWorldY(u2, v2, n2); ship.p2z = sanctuaryLocalToWorldZ(u2, v2, n2)
          ship.p3x = sanctuaryLocalToWorldX(u3, v3, n3); ship.p3y = sanctuaryLocalToWorldY(u3, v3, n3); ship.p3z = sanctuaryLocalToWorldZ(u3, v3, n3)
        }
        1 -> { // SANCTUARY_ORBIT_PATROL (inside r < 0.84f, weaving smoothly in 3D depth)
          val sweep = dir * (1.75f + trafficRng.nextFloat() * 0.55f)
          val a1 = a0 + sweep * 0.33f
          val a2 = a0 + sweep * 0.67f
          val a3 = a0 + sweep
          ship.orbitAnchorAngle = a3
          val u0 = cos(a0) * patrolR; val v0 = sin(a0) * patrolR; val n0 = hWave * 0.45f
          val u1 = cos(a1) * (patrolR * 1.08f); val v1 = sin(a1) * (patrolR * 1.08f); val n1 = -hWave * 0.85f
          val u2 = cos(a2) * (patrolR * 1.06f); val v2 = sin(a2) * (patrolR * 1.06f); val n2 = hWave * 0.90f
          val u3 = cos(a3) * patrolR; val v3 = sin(a3) * patrolR; val n3 = -hWave * 0.35f
          ship.p0x = sanctuaryLocalToWorldX(u0, v0, n0); ship.p0y = sanctuaryLocalToWorldY(u0, v0, n0); ship.p0z = sanctuaryLocalToWorldZ(u0, v0, n0)
          ship.p1x = sanctuaryLocalToWorldX(u1, v1, n1); ship.p1y = sanctuaryLocalToWorldY(u1, v1, n1); ship.p1z = sanctuaryLocalToWorldZ(u1, v1, n1)
          ship.p2x = sanctuaryLocalToWorldX(u2, v2, n2); ship.p2y = sanctuaryLocalToWorldY(u2, v2, n2); ship.p2z = sanctuaryLocalToWorldZ(u2, v2, n2)
          ship.p3x = sanctuaryLocalToWorldX(u3, v3, n3); ship.p3y = sanctuaryLocalToWorldY(u3, v3, n3); ship.p3z = sanctuaryLocalToWorldZ(u3, v3, n3)
        }
        else -> { // PATROL_TO_DOCK
          val a1 = a0 + dir * 0.55f
          val a2 = a0 + dir * 1.10f
          val a3 = a0 + dir * 1.55f
          ship.orbitAnchorAngle = a3
          val u0 = cos(a0) * patrolR; val v0 = sin(a0) * patrolR; val n0 = -hWave * 0.35f
          val u1 = cos(a1) * (patrolR * 0.86f); val v1 = sin(a1) * (patrolR * 0.86f); val n1 = hWave * 0.55f
          val u2 = cos(a2) * (dockR + 0.12f); val v2 = sin(a2) * (dockR + 0.12f); val n2 = 0.04f
          val u3 = cos(a3) * dockR; val v3 = sin(a3) * dockR; val n3 = 0.015f
          ship.p0x = sanctuaryLocalToWorldX(u0, v0, n0); ship.p0y = sanctuaryLocalToWorldY(u0, v0, n0); ship.p0z = sanctuaryLocalToWorldZ(u0, v0, n0)
          ship.p1x = sanctuaryLocalToWorldX(u1, v1, n1); ship.p1y = sanctuaryLocalToWorldY(u1, v1, n1); ship.p1z = sanctuaryLocalToWorldZ(u1, v1, n1)
          ship.p2x = sanctuaryLocalToWorldX(u2, v2, n2); ship.p2y = sanctuaryLocalToWorldY(u2, v2, n2); ship.p2z = sanctuaryLocalToWorldZ(u2, v2, n2)
          ship.p3x = sanctuaryLocalToWorldX(u3, v3, n3); ship.p3y = sanctuaryLocalToWorldY(u3, v3, n3); ship.p3z = sanctuaryLocalToWorldZ(u3, v3, n3)
        }
      }
    }

    private fun evalBezierPosAndVel(ship: HubTrafficShip, t: Float) {
      val u = 1f - t
      val b0 = u * u * u
      val b1 = 3f * u * u * t
      val b2 = 3f * u * t * t
      val b3 = t * t * t
      ship.curX = b0 * ship.p0x + b1 * ship.p1x + b2 * ship.p2x + b3 * ship.p3x
      ship.curY = b0 * ship.p0y + b1 * ship.p1y + b2 * ship.p2y + b3 * ship.p3y
      ship.curZ = b0 * ship.p0z + b1 * ship.p1z + b2 * ship.p2z + b3 * ship.p3z

      val d0 = 3f * u * u
      val d1 = 6f * u * t
      val d2 = 3f * t * t
      var vx = d0 * (ship.p1x - ship.p0x) + d1 * (ship.p2x - ship.p1x) + d2 * (ship.p3x - ship.p2x)
      var vy = d0 * (ship.p1y - ship.p0y) + d1 * (ship.p2y - ship.p1y) + d2 * (ship.p3y - ship.p2y)
      var vz = d0 * (ship.p1z - ship.p0z) + d1 * (ship.p2z - ship.p1z) + d2 * (ship.p3z - ship.p2z)
      val vLen = sqrt(max(1e-6f, vx * vx + vy * vy + vz * vz))
      vx /= vLen
      vy /= vLen
      vz /= vLen

      val prevDx = ship.dirX
      val prevDy = ship.dirY
      ship.dirX = vx
      ship.dirY = vy
      ship.dirZ = vz
      val turnSignal = (vx * prevDy - vy * prevDx) * 10f
      ship.bankRad = (ship.bankRad * 0.85f + turnSignal.coerceIn(-0.65f, 0.65f) * 0.15f)
    }

    private fun stepTrafficSimulation(dtSec: Float) {
      val onlineIds = onlinePilotShipIds
      val desiredCount = max(5, onlineIds.size).coerceAtMost(24)

      while (trafficShips.size < desiredCount) {
        val idx = trafficShips.size
        val assignedHull =
          if (idx < onlineIds.size) {
            onlineIds[idx].coerceIn(1, 10)
          } else {
            ((idx * 3 + 1) % 10) + 1
          }
        val s = HubTrafficShip(shipId = assignedHull)
        assignNextRoute(s, idx, randomizeInitialProgress = true)
        evalBezierPosAndVel(s, s.progress)
        trafficShips.add(s)
      }
      while (trafficShips.size > desiredCount) {
        trafficShips.removeAt(trafficShips.lastIndex)
      }

      for (i in 0 until trafficShips.size) {
        val s = trafficShips[i]
        s.shipId =
          if (i < onlineIds.size) {
            onlineIds[i].coerceIn(1, 10)
          } else {
            ((i * 3 + 1) % 10) + 1
          }

        s.progress += dtSec / max(2.8f, s.durationSec)
        if (s.progress >= 1f) {
          assignNextRoute(s, i, randomizeInitialProgress = false)
        }
        evalBezierPosAndVel(s, s.progress.coerceIn(0f, 1f))

        if (!s.trailInitialized) {
          for (k in 0 until HubTrafficShip.TRAIL_POINTS) {
            val back = k * 0.016f
            s.trailHistoryX[k] = s.curX - s.dirX * back
            s.trailHistoryY[k] = s.curY - s.dirY * back
            s.trailHistoryZ[k] = s.curZ - s.dirZ * back
          }
          s.trailInitialized = true
        } else {
          val headDist =
            hypot(
              hypot((s.curX - s.trailHistoryX[0]).toDouble(), (s.curY - s.trailHistoryY[0]).toDouble()),
              (s.curZ - s.trailHistoryZ[0]).toDouble(),
            ).toFloat()
          if (headDist >= 0.018f) {
            for (k in HubTrafficShip.TRAIL_POINTS - 1 downTo 1) {
              s.trailHistoryX[k] = s.trailHistoryX[k - 1]
              s.trailHistoryY[k] = s.trailHistoryY[k - 1]
              s.trailHistoryZ[k] = s.trailHistoryZ[k - 1]
            }
            s.trailHistoryX[0] = s.curX - s.dirX * 0.026f
            s.trailHistoryY[0] = s.curY - s.dirY * 0.026f
            s.trailHistoryZ[0] = s.curZ - s.dirZ * 0.026f
          }
        }
      }
    }

    private fun allocateFramebuffers(w: Int, h: Int) {
      deleteFramebuffers()
      allocatedW = w
      allocatedH = h

      plasmaW = max(2, (w * 0.62f).toInt() and -2)
      plasmaH = max(2, (h * 0.62f).toInt() and -2)
      val plasmaPair = createColorFbo(plasmaW, plasmaH)
      fboPlasma = plasmaPair[0]
      texPlasma = plasmaPair[1]

      val scenePair = createSceneColorDepthFbo(w, h)
      fboScene = scenePair[0]
      texScene = scenePair[1]
      rboSceneDepth = scenePair[2]

      val bw = max(1, w / 2)
      val bh = max(1, h / 2)
      val pairA = createColorFbo(bw, bh)
      fboBloomA = pairA[0]
      texBloomA = pairA[1]

      val pairB = createColorFbo(bw, bh)
      fboBloomB = pairB[0]
      texBloomB = pairB[1]
    }

    private fun createSceneColorDepthFbo(w: Int, h: Int): IntArray {
      val texArr = IntArray(1)
      val fboArr = IntArray(1)
      val rboArr = IntArray(1)
      GLES30.glGenTextures(1, texArr, 0)
      GLES30.glGenFramebuffers(1, fboArr, 0)
      GLES30.glGenRenderbuffers(1, rboArr, 0)

      val tex = texArr[0]
      val fbo = fboArr[0]
      val rbo = rboArr[0]

      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)

      GLES30.glTexImage2D(
        GLES30.GL_TEXTURE_2D,
        0,
        GLES30.GL_RGBA16F,
        w,
        h,
        0,
        GLES30.GL_RGBA,
        GLES30.GL_HALF_FLOAT,
        null,
      )

      GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, rbo)
      GLES30.glRenderbufferStorage(GLES30.GL_RENDERBUFFER, GLES30.GL_DEPTH_COMPONENT16, w, h)

      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbo)
      GLES30.glFramebufferTexture2D(
        GLES30.GL_FRAMEBUFFER,
        GLES30.GL_COLOR_ATTACHMENT0,
        GLES30.GL_TEXTURE_2D,
        tex,
        0,
      )
      GLES30.glFramebufferRenderbuffer(
        GLES30.GL_FRAMEBUFFER,
        GLES30.GL_DEPTH_ATTACHMENT,
        GLES30.GL_RENDERBUFFER,
        rbo,
      )
      if (GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER) != GLES30.GL_FRAMEBUFFER_COMPLETE) {
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex)
        GLES30.glTexImage2D(
          GLES30.GL_TEXTURE_2D,
          0,
          GLES30.GL_RGBA8,
          w,
          h,
          0,
          GLES30.GL_RGBA,
          GLES30.GL_UNSIGNED_BYTE,
          null,
        )
      }
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
      GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, 0)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
      return intArrayOf(fbo, tex, rbo)
    }

    private fun createColorFbo(w: Int, h: Int): IntArray {
      val texArr = IntArray(1)
      val fboArr = IntArray(1)
      GLES30.glGenTextures(1, texArr, 0)
      GLES30.glGenFramebuffers(1, fboArr, 0)
      val tex = texArr[0]
      val fbo = fboArr[0]

      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)

      GLES30.glTexImage2D(
        GLES30.GL_TEXTURE_2D,
        0,
        GLES30.GL_RGBA16F,
        w,
        h,
        0,
        GLES30.GL_RGBA,
        GLES30.GL_HALF_FLOAT,
        null,
      )
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbo)
      GLES30.glFramebufferTexture2D(
        GLES30.GL_FRAMEBUFFER,
        GLES30.GL_COLOR_ATTACHMENT0,
        GLES30.GL_TEXTURE_2D,
        tex,
        0,
      )
      if (GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER) != GLES30.GL_FRAMEBUFFER_COMPLETE) {
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex)
        GLES30.glTexImage2D(
          GLES30.GL_TEXTURE_2D,
          0,
          GLES30.GL_RGBA8,
          w,
          h,
          0,
          GLES30.GL_RGBA,
          GLES30.GL_UNSIGNED_BYTE,
          null,
        )
      }
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
      return intArrayOf(fbo, tex)
    }

    private fun drawStationMeshGroup(
      vao: Int,
      vertCount: Int,
      spinRad: Float,
      extraPitchX: Float = 0f,
    ) {
      if (vao == 0 || vertCount <= 0) return
      val f =
        if (abs(extraPitchX) > 1e-4f) {
          buildSanctuaryFrame3D(SANCTUARY_PITCH_X_RAD + extraPitchX, SANCTUARY_ROLL_Z_RAD)
        } else {
          DEFAULT_SANCTUARY_FRAME
        }
      val cs = cos(spinRad)
      val ss = sin(spinRad)
      val rUx = f.ux * cs + f.vx * ss
      val rUy = f.uy * cs + f.vy * ss
      val rUz = f.uz * cs + f.vz * ss
      val rVx = -f.ux * ss + f.vx * cs
      val rVy = -f.uy * ss + f.vy * cs
      val rVz = -f.uz * ss + f.vz * cs

      GLES30.glUniform3f(GLES30.glGetUniformLocation(progStation, "uAxisU"), rUx, rUy, rUz)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progStation, "uAxisV"), rVx, rVy, rVz)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progStation, "uAxisN"), f.nx, f.ny, f.nz)

      GLES30.glBindVertexArray(vao)
      GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, vertCount)
    }

    private fun drawOrbitalCitadelAndContainment3D(basis: CameraBasis3D, timeSec: Float) {
      if (progStation == 0) return
      GLES30.glDisable(GLES30.GL_BLEND)
      GLES30.glEnable(GLES30.GL_DEPTH_TEST)
      GLES30.glDepthFunc(GLES30.GL_LEQUAL)
      GLES30.glDepthMask(true)

      GLES30.glUseProgram(progStation)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progStation, "uOrigin"), STATION_CENTER_X, STATION_CENTER_Y, STATION_CENTER_Z)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progStation, "uCamPos"), basis.camX, basis.camY, basis.camZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progStation, "uCamFwd"), basis.fwdX, basis.fwdY, basis.fwdZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progStation, "uCamRight"), basis.rightX, basis.rightY, basis.rightZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progStation, "uCamUp"), basis.upX, basis.upY, basis.upZ)
      GLES30.glUniform1f(GLES30.glGetUniformLocation(progStation, "uTanHalfFovY"), basis.tanHalfFovY)
      GLES30.glUniform1f(GLES30.glGetUniformLocation(progStation, "uAspect"), basis.aspect)
      GLES30.glUniform1f(GLES30.glGetUniformLocation(progStation, "uTime"), timeSec)

      // 1. Central Octagonal Command Spire (smooth regal rotation)
      drawStationMeshGroup(vaoSpire, countSpire, spinRad = timeSec * 0.28f)
      // 2. Outer Sovereign Docking Ring (R = 0.44f)
      drawStationMeshGroup(vaoOuterRing, countOuterRing, spinRad = timeSec * 0.62f)
      // 3. Inner Counter-Rotating Gyro Ring (R = 0.28f with subtle secondary gimbal cant)
      drawStationMeshGroup(vaoInnerRing, countInnerRing, spinRad = -timeSec * 1.10f, extraPitchX = 0.11f * sin(timeSec * 0.55f))
      // 4. 3D Containment Shield Ring (R = 0.94f) + 8 Golden-Cyan 3D Stabilizer Beams + 8 Outward Emitter Chevrons
      drawStationMeshGroup(vaoContainment, countContainment, spinRad = timeSec * 0.10f)

      GLES30.glBindVertexArray(0)
    }

    private fun drawLiveShipTraffic3D(basis: CameraBasis3D) {
      if (progShipHull == 0 || progShipTrail == 0 || texShipAtlas == 0 || trafficShips.isEmpty()) return

      var hullFloats = 0
      var trailFloats = 0

      fun pushHullVert(x: Float, y: Float, z: Float, u: Float, v: Float, alpha: Float, boost: Float) {
        if (hullFloats + 7 > shipHullScratch.size) return
        shipHullScratch[hullFloats++] = x
        shipHullScratch[hullFloats++] = y
        shipHullScratch[hullFloats++] = z
        shipHullScratch[hullFloats++] = u
        shipHullScratch[hullFloats++] = v
        shipHullScratch[hullFloats++] = alpha
        shipHullScratch[hullFloats++] = boost
      }

      fun pushTrailVert(x: Float, y: Float, z: Float, r: Float, g: Float, b: Float, a: Float) {
        if (trailFloats + 7 > shipTrailScratch.size) return
        shipTrailScratch[trailFloats++] = x
        shipTrailScratch[trailFloats++] = y
        shipTrailScratch[trailFloats++] = z
        shipTrailScratch[trailFloats++] = r
        shipTrailScratch[trailFloats++] = g
        shipTrailScratch[trailFloats++] = b
        shipTrailScratch[trailFloats++] = a
      }

      for (i in 0 until trafficShips.size) {
        val s = trafficShips[i]
        val p = s.progress.coerceIn(0f, 1f)

        var hullScale = 1f
        var dockGlow = 0f
        if (s.routeType == 0 && p < 0.16f) { // UNDOCKING
          val k = (p / 0.16f).coerceIn(0f, 1f)
          hullScale = 0.38f + 0.62f * k
          dockGlow = sin(k * PI.toFloat()) * 0.85f
        } else if (s.routeType == 2 && p > 0.84f) { // DOCKING
          val k = ((p - 0.84f) / 0.16f).coerceIn(0f, 1f)
          hullScale = 1f - 0.62f * k
          dockGlow = sin(k * PI.toFloat()) * 0.85f
        }

        var toCamX = basis.camX - s.curX
        var toCamY = basis.camY - s.curY
        var toCamZ = basis.camZ - s.curZ
        val tcLen = sqrt(max(1e-6f, toCamX * toCamX + toCamY * toCamY + toCamZ * toCamZ))
        toCamX /= tcLen; toCamY /= tcLen; toCamZ /= tcLen

        var wx = toCamY * s.dirZ - toCamZ * s.dirY
        var wy = toCamZ * s.dirX - toCamX * s.dirZ
        var wz = toCamX * s.dirY - toCamY * s.dirX
        val wLen = sqrt(max(1e-6f, wx * wx + wy * wy + wz * wz))
        wx /= wLen; wy /= wLen; wz /= wLen

        val dx = s.dirY * wz - s.dirZ * wy
        val dy = s.dirZ * wx - s.dirX * wz
        val dz = s.dirX * wy - s.dirY * wx

        val cb = cos(s.bankRad)
        val sb = sin(s.bankRad)
        val bankedWx = wx * cb + dx * sb
        val bankedWy = wy * cb + dy * sb
        val bankedWz = wz * cb + dz * sb

        val halfSize = 0.064f * hullScale
        val nx = s.dirX * halfSize
        val ny = s.dirY * halfSize
        val nz = s.dirZ * halfSize
        val sx = bankedWx * halfSize
        val sy = bankedWy * halfSize
        val sz = bankedWz * halfSize

        val col = (s.shipId - 1) % 5
        val row = (s.shipId - 1) / 5
        val u0 = (col + 0.012f) / 5f
        val u1 = (col + 0.988f) / 5f
        val v0 = (row + 0.012f) / 2f
        val v1 = (row + 0.988f) / 2f

        val stX = s.curX - nx + sx; val stY = s.curY - ny + sy; val stZ = s.curZ - nz + sz
        val ntX = s.curX + nx + sx; val ntY = s.curY + ny + sy; val ntZ = s.curZ + nz + sz
        val nbX = s.curX + nx - sx; val nbY = s.curY + ny - sy; val nbZ = s.curZ + nz - sz
        val sbX = s.curX - nx - sx; val sbY = s.curY - ny - sy; val sbZ = s.curZ - nz - sz

        val boostGlow = 1.0f + dockGlow * 1.15f
        pushHullVert(stX, stY, stZ, u0, v0, 1f, boostGlow)
        pushHullVert(ntX, ntY, ntZ, u1, v0, 1f, boostGlow)
        pushHullVert(nbX, nbY, nbZ, u1, v1, 1f, boostGlow)
        pushHullVert(stX, stY, stZ, u0, v0, 1f, boostGlow)
        pushHullVert(nbX, nbY, nbZ, u1, v1, 1f, boostGlow)
        pushHullVert(sbX, sbY, sbZ, u0, v1, 1f, boostGlow)

        val isGoldTrail = (s.shipId == 4 || s.shipId == 7 || s.shipId == 10)
        val trR = if (isGoldTrail) 0.98f else 0.00f
        val trG = if (isGoldTrail) 0.80f else 0.96f
        val trB = if (isGoldTrail) 0.14f else 0.85f

        var prevLx = s.curX - nx * 0.72f + wx * (0.014f * hullScale)
        var prevLy = s.curY - ny * 0.72f + wy * (0.014f * hullScale)
        var prevLz = s.curZ - nz * 0.72f + wz * (0.014f * hullScale)
        var prevRx = s.curX - nx * 0.72f - wx * (0.014f * hullScale)
        var prevRy = s.curY - ny * 0.72f - wy * (0.014f * hullScale)
        var prevRz = s.curZ - nz * 0.72f - wz * (0.014f * hullScale)
        var prevAlpha = 0.82f * hullScale

        for (k in 0 until HubTrafficShip.TRAIL_POINTS) {
          val frac = 1f - (k + 1).toFloat() / HubTrafficShip.TRAIL_POINTS.toFloat()
          val wHalf = 0.013f * frac * hullScale
          val curAlpha = 0.62f * frac * frac * hullScale
          val tx = s.trailHistoryX[k]
          val ty = s.trailHistoryY[k]
          val tz = s.trailHistoryZ[k]
          val curLx = tx + wx * wHalf; val curLy = ty + wy * wHalf; val curLz = tz + wz * wHalf
          val curRx = tx - wx * wHalf; val curRy = ty - wy * wHalf; val curRz = tz - wz * wHalf

          pushTrailVert(prevLx, prevLy, prevLz, trR, trG, trB, prevAlpha)
          pushTrailVert(prevRx, prevRy, prevRz, trR, trG, trB, prevAlpha)
          pushTrailVert(curRx, curRy, curRz, trR * 0.6f, trG * 0.8f, trB, curAlpha)
          pushTrailVert(prevLx, prevLy, prevLz, trR, trG, trB, prevAlpha)
          pushTrailVert(curRx, curRy, curRz, trR * 0.6f, trG * 0.8f, trB, curAlpha)
          pushTrailVert(curLx, curLy, curLz, trR * 0.6f, trG * 0.8f, trB, curAlpha)

          prevLx = curLx; prevLy = curLy; prevLz = curLz
          prevRx = curRx; prevRy = curRy; prevRz = curRz
          prevAlpha = curAlpha
        }
      }

      if (hullFloats > 0) {
        shipHullBuffer.clear()
        shipHullBuffer.put(shipHullScratch, 0, hullFloats)
        shipHullBuffer.position(0)

        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        GLES30.glDepthMask(true)

        GLES30.glUseProgram(progShipHull)
        GLES30.glUniform3f(GLES30.glGetUniformLocation(progShipHull, "uCamPos"), basis.camX, basis.camY, basis.camZ)
        GLES30.glUniform3f(GLES30.glGetUniformLocation(progShipHull, "uCamFwd"), basis.fwdX, basis.fwdY, basis.fwdZ)
        GLES30.glUniform3f(GLES30.glGetUniformLocation(progShipHull, "uCamRight"), basis.rightX, basis.rightY, basis.rightZ)
        GLES30.glUniform3f(GLES30.glGetUniformLocation(progShipHull, "uCamUp"), basis.upX, basis.upY, basis.upZ)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(progShipHull, "uTanHalfFovY"), basis.tanHalfFovY)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(progShipHull, "uAspect"), basis.aspect)

        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texShipAtlas)
        GLES30.glUniform1i(GLES30.glGetUniformLocation(progShipHull, "uAtlasTex"), 0)

        GLES30.glBindVertexArray(vaoShipHull)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboShipHull)
        GLES30.glBufferSubData(GLES30.GL_ARRAY_BUFFER, 0, hullFloats * 4, shipHullBuffer)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, hullFloats / 7)
      }

      if (trailFloats > 0) {
        shipTrailBuffer.clear()
        shipTrailBuffer.put(shipTrailScratch, 0, trailFloats)
        shipTrailBuffer.position(0)

        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE)
        GLES30.glDepthMask(false)

        GLES30.glUseProgram(progShipTrail)
        GLES30.glUniform3f(GLES30.glGetUniformLocation(progShipTrail, "uCamPos"), basis.camX, basis.camY, basis.camZ)
        GLES30.glUniform3f(GLES30.glGetUniformLocation(progShipTrail, "uCamFwd"), basis.fwdX, basis.fwdY, basis.fwdZ)
        GLES30.glUniform3f(GLES30.glGetUniformLocation(progShipTrail, "uCamRight"), basis.rightX, basis.rightY, basis.rightZ)
        GLES30.glUniform3f(GLES30.glGetUniformLocation(progShipTrail, "uCamUp"), basis.upX, basis.upY, basis.upZ)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(progShipTrail, "uTanHalfFovY"), basis.tanHalfFovY)
        GLES30.glUniform1f(GLES30.glGetUniformLocation(progShipTrail, "uAspect"), basis.aspect)

        GLES30.glBindVertexArray(vaoShipTrail)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboShipTrail)
        GLES30.glBufferSubData(GLES30.GL_ARRAY_BUFFER, 0, trailFloats * 4, shipTrailBuffer)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, trailFloats / 7)
      }

      GLES30.glDepthMask(true)
      GLES30.glDisable(GLES30.GL_BLEND)
      GLES30.glBindVertexArray(0)
      GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }

    private fun drawFrame(w: Int, h: Int, timeSec: Float) {
      val basis =
        buildCameraBasis3D(
          viewportW = w.toFloat(),
          viewportH = h.toFloat(),
          timeSec = timeSec,
          lookYawRad = currentLookYawRad,
          lookPitchRad = currentLookPitchRad,
          diveTearIdx = activeDiveTearIdx,
          diveProgress = activeDiveProgress,
          isSplashMode = isSplashMode,
        )

      val f = DEFAULT_SANCTUARY_FRAME
      val focusGain = if (!isSplashMode && (focusedTearIndex == 0 || activeDiveTearIdx >= 0)) 1.16f else 1.0f
      val spinPhase = timeSec * 0.10f
      val cs = cos(spinPhase)
      val ss = sin(spinPhase)
      val planeUx = f.ux * cs + f.vx * ss
      val planeUy = f.uy * cs + f.vy * ss
      val planeUz = f.uz * cs + f.vz * ss
      val planeVx = -f.ux * ss + f.vx * cs
      val planeVy = -f.uy * ss + f.vy * cs
      val planeVz = -f.uz * ss + f.vz * cs

      // PASS 1A-1: 0.62x Split-Res Abyssal-Garden Safe-Zone Sanctuary + Outer Storm Backdrop -> fboPlasma
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fboPlasma)
      GLES30.glViewport(0, 0, plasmaW, plasmaH)
      GLES30.glColorMask(true, true, true, true)
      GLES30.glDepthMask(false)
      GLES30.glDisable(GLES30.GL_DEPTH_TEST)
      GLES30.glDisable(GLES30.GL_BLEND)

      GLES30.glBindVertexArray(emptyVao)
      GLES30.glUseProgram(progScene)
      GLES30.glUniform2f(GLES30.glGetUniformLocation(progScene, "uResolution"), plasmaW.toFloat(), plasmaH.toFloat())
      GLES30.glUniform1f(GLES30.glGetUniformLocation(progScene, "uTime"), timeSec)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progScene, "uCamPos"), basis.camX, basis.camY, basis.camZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progScene, "uCamFwd"), basis.fwdX, basis.fwdY, basis.fwdZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progScene, "uCamRight"), basis.rightX, basis.rightY, basis.rightZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progScene, "uCamUp"), basis.upX, basis.upY, basis.upZ)
      GLES30.glUniform1f(GLES30.glGetUniformLocation(progScene, "uTanHalfFovY"), basis.tanHalfFovY)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progScene, "uPlaneOrigin"), STATION_CENTER_X, STATION_CENTER_Y, STATION_CENTER_Z)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progScene, "uPlaneU"), planeUx, planeUy, planeUz)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progScene, "uPlaneV"), planeVx, planeVy, planeVz)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progScene, "uPlaneN"), f.nx, f.ny, f.nz)
      GLES30.glUniform2f(GLES30.glGetUniformLocation(progScene, "uShieldCfg"), SANCTUARY_SHIELD_RADIUS, focusGain)
      GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)

      // PASS 1A-2: Full-Res 1.0x Upsample + Crisp Multi-Depth Starlight -> fboScene
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fboScene)
      GLES30.glViewport(0, 0, w, h)
      GLES30.glColorMask(true, true, true, true)
      GLES30.glDepthMask(true)
      GLES30.glDisable(GLES30.GL_DEPTH_TEST)
      GLES30.glDisable(GLES30.GL_BLEND)
      GLES30.glClearColor(0.008f, 0.031f, 0.078f, 1.0f)
      GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

      GLES30.glUseProgram(progSceneUpsample)
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texPlasma)
      GLES30.glUniform1i(GLES30.glGetUniformLocation(progSceneUpsample, "uPlasmaTex"), 0)
      GLES30.glUniform2f(GLES30.glGetUniformLocation(progSceneUpsample, "uResolution"), w.toFloat(), h.toFloat())
      GLES30.glUniform1f(GLES30.glGetUniformLocation(progSceneUpsample, "uTime"), timeSec)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progSceneUpsample, "uCamPos"), basis.camX, basis.camY, basis.camZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progSceneUpsample, "uCamFwd"), basis.fwdX, basis.fwdY, basis.fwdZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progSceneUpsample, "uCamRight"), basis.rightX, basis.rightY, basis.rightZ)
      GLES30.glUniform3f(GLES30.glGetUniformLocation(progSceneUpsample, "uCamUp"), basis.upX, basis.upY, basis.upZ)
      GLES30.glUniform1f(GLES30.glGetUniformLocation(progSceneUpsample, "uTanHalfFovY"), basis.tanHalfFovY)
      GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)

      // PASS 1B: 3D Multi-Ring NEXUS Orbital Citadel + 8 Golden-Cyan Stabilizer Beams + Containment Shield Ring
      drawOrbitalCitadelAndContainment3D(basis, timeSec)

      // PASS 1C: Live Real-Ship Sanctuary Patrols (128x128 Playfield Ships under GL_DEPTH_TEST)
      drawLiveShipTraffic3D(basis)

      GLES30.glDisable(GLES30.GL_DEPTH_TEST)
      GLES30.glColorMask(true, true, true, true)

      val bw = max(1, w / 2)
      val bh = max(1, h / 2)
      GLES30.glBindVertexArray(emptyVao)

      // PASS 2: Half-Res High-Threshold (>1.05) HDR Bright-Pass Extraction -> fboBloomA
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fboBloomA)
      GLES30.glViewport(0, 0, bw, bh)
      GLES30.glUseProgram(progBright)
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texScene)
      GLES30.glUniform1i(GLES30.glGetUniformLocation(progBright, "uSceneTex"), 0)
      GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)

      // PASS 3: Horizontal Separable 9-Tap Gaussian Blur -> fboBloomB
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fboBloomB)
      GLES30.glViewport(0, 0, bw, bh)
      GLES30.glUseProgram(progBlur)
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texBloomA)
      GLES30.glUniform1i(GLES30.glGetUniformLocation(progBlur, "uTex"), 0)
      GLES30.glUniform2f(GLES30.glGetUniformLocation(progBlur, "uDir"), 1.28f / bw.toFloat(), 0f)
      GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)

      // PASS 4: Vertical Separable 9-Tap Gaussian Blur -> fboBloomA
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fboBloomA)
      GLES30.glViewport(0, 0, bw, bh)
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texBloomB)
      GLES30.glUniform2f(GLES30.glGetUniformLocation(progBlur, "uDir"), 0f, 1.28f / bh.toFloat())
      GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)

      // PASS 5: Final ACES Filmic Tonemap + Crisp HDR Bloom + Bioluminescent Abyssal Motes -> Default Screen
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
      GLES30.glViewport(0, 0, w, h)
      GLES30.glUseProgram(progComposite)
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texScene)
      GLES30.glUniform1i(GLES30.glGetUniformLocation(progComposite, "uSceneTex"), 0)
      GLES30.glActiveTexture(GLES30.GL_TEXTURE1)
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texBloomA)
      GLES30.glUniform1i(GLES30.glGetUniformLocation(progComposite, "uBloomTex"), 1)
      GLES30.glUniform2f(GLES30.glGetUniformLocation(progComposite, "uResolution"), w.toFloat(), h.toFloat())
      GLES30.glUniform1f(GLES30.glGetUniformLocation(progComposite, "uTime"), timeSec)
      GLES30.glUniform1f(
        GLES30.glGetUniformLocation(progComposite, "uDimFactor"),
        dimFactor.coerceIn(0.15f, 1.25f),
      )
      GLES30.glUniform2f(
        GLES30.glGetUniformLocation(progComposite, "uParallax"),
        currentLookYawRad,
        currentLookPitchRad,
      )
      GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)

      GLES30.glBindVertexArray(0)
    }

    private fun compileShader(label: String, type: Int, src: String): Int {
      val s = GLES30.glCreateShader(type)
      if (s == 0) return 0
      GLES30.glShaderSource(s, src)
      GLES30.glCompileShader(s)
      val status = IntArray(1)
      GLES30.glGetShaderiv(s, GLES30.GL_COMPILE_STATUS, status, 0)
      if (status[0] == 0) {
        val log = GLES30.glGetShaderInfoLog(s)
        Log.e("NexusSpaceGlView", "Shader compile failed [$label]: $log")
        GLES30.glDeleteShader(s)
        return 0
      }
      return s
    }

    private fun linkProgram(label: String, vertSrc: String, fragSrc: String): Int {
      val vs = compileShader("$label:VS", GLES30.GL_VERTEX_SHADER, vertSrc)
      if (vs == 0) return 0
      val fs = compileShader("$label:FS", GLES30.GL_FRAGMENT_SHADER, fragSrc)
      if (fs == 0) {
        GLES30.glDeleteShader(vs)
        return 0
      }
      val prog = GLES30.glCreateProgram()
      GLES30.glAttachShader(prog, vs)
      GLES30.glAttachShader(prog, fs)
      GLES30.glLinkProgram(prog)
      GLES30.glDeleteShader(vs)
      GLES30.glDeleteShader(fs)
      val status = IntArray(1)
      GLES30.glGetProgramiv(prog, GLES30.GL_LINK_STATUS, status, 0)
      if (status[0] == 0) {
        val log = GLES30.glGetProgramInfoLog(prog)
        Log.e("NexusSpaceGlView", "Program link failed [$label]: $log")
        GLES30.glDeleteProgram(prog)
        return 0
      }
      return prog
    }

    private fun deleteFramebuffers() {
      val fbos = intArrayOf(fboPlasma, fboScene, fboBloomA, fboBloomB)
      val texs = intArrayOf(texPlasma, texScene, texBloomA, texBloomB)
      val rbos = intArrayOf(rboSceneDepth)
      for (i in fbos.indices) {
        if (fbos[i] != 0) GLES30.glDeleteFramebuffers(1, intArrayOf(fbos[i]), 0)
        if (texs[i] != 0) GLES30.glDeleteTextures(1, intArrayOf(texs[i]), 0)
      }
      if (rbos[0] != 0) GLES30.glDeleteRenderbuffers(1, rbos, 0)
      fboPlasma = 0; texPlasma = 0; plasmaW = 0; plasmaH = 0
      fboScene = 0; texScene = 0; rboSceneDepth = 0
      fboBloomA = 0; texBloomA = 0
      fboBloomB = 0; texBloomB = 0
      allocatedW = 0; allocatedH = 0
    }

    private fun releaseAllGlResources() {
      runCatching {
        if (eglDisplay != EGL14.EGL_NO_DISPLAY && eglContext != EGL14.EGL_NO_CONTEXT) {
          deleteFramebuffers()
          if (texShipAtlas != 0) GLES30.glDeleteTextures(1, intArrayOf(texShipAtlas), 0)
          val vaos = intArrayOf(emptyVao, vaoSpire, vaoOuterRing, vaoInnerRing, vaoContainment, vaoShipHull, vaoShipTrail)
          for (v in vaos) if (v != 0) GLES30.glDeleteVertexArrays(1, intArrayOf(v), 0)
          val vbos = intArrayOf(vboSpire, vboOuterRing, vboInnerRing, vboContainment, vboShipHull, vboShipTrail)
          for (b in vbos) if (b != 0) GLES30.glDeleteBuffers(1, intArrayOf(b), 0)
          val progs = intArrayOf(progScene, progSceneUpsample, progStation, progShipHull, progShipTrail, progBright, progBlur, progComposite)
          for (p in progs) if (p != 0) GLES30.glDeleteProgram(p)
        }
      }
      runCatching {
        if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
          EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
          if (eglSurface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(eglDisplay, eglSurface)
          if (eglContext != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(eglDisplay, eglContext)
          EGL14.eglTerminate(eglDisplay)
        }
      }
      eglDisplay = EGL14.EGL_NO_DISPLAY
      eglContext = EGL14.EGL_NO_CONTEXT
      eglSurface = EGL14.EGL_NO_SURFACE
    }
  }
}

private const val FULLSCREEN_TRI_VERT_GLSL =
  """#version 300 es
precision highp float;
precision highp int;
out vec2 vUv;
void main() {
    vec2 pos = vec2((gl_VertexID == 1) ? 3.0 : -1.0, (gl_VertexID == 2) ? 3.0 : -1.0);
    vUv = pos * 0.5 + 0.5;
    gl_Position = vec4(pos, 0.0, 1.0);
}
"""

private const val STATION_VERT_GLSL =
  """#version 300 es
precision highp float;
precision highp int;

layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec3 aColor;
layout(location = 3) in vec2 aEmissiveRadial;

uniform vec3 uOrigin;
uniform vec3 uAxisU;
uniform vec3 uAxisV;
uniform vec3 uAxisN;

uniform vec3 uCamPos;
uniform vec3 uCamFwd;
uniform vec3 uCamRight;
uniform vec3 uCamUp;
uniform float uTanHalfFovY;
uniform float uAspect;

out vec3 vWorldPos;
out vec3 vWorldNormal;
out vec3 vColor;
out vec2 vEmissiveRadial;

void main() {
    vec3 worldPos = uOrigin + uAxisU * aPos.x + uAxisV * aPos.y + uAxisN * aPos.z;
    vec3 worldNrm = normalize(uAxisU * aNormal.x + uAxisV * aNormal.y + uAxisN * aNormal.z);

    vWorldPos = worldPos;
    vWorldNormal = worldNrm;
    vColor = aColor;
    vEmissiveRadial = aEmissiveRadial;

    vec3 d = worldPos - uCamPos;
    float vx = dot(d, uCamRight);
    float vy = dot(d, uCamUp);
    float vz = max(0.08, dot(d, uCamFwd));

    float clipX = vx / (uAspect * uTanHalfFovY);
    float clipY = vy / uTanHalfFovY;
    float zNear = 0.20;
    float zFar = 12.0;
    float clipZ = ((zFar + zNear) * vz - 2.0 * zFar * zNear) / (zFar - zNear);
    gl_Position = vec4(clipX, clipY, clipZ, vz);
}
"""

private const val STATION_FRAG_GLSL =
  """#version 300 es
precision highp float;
precision highp int;

in vec3 vWorldPos;
in vec3 vWorldNormal;
in vec3 vColor;
in vec2 vEmissiveRadial;

uniform vec3 uCamPos;
uniform float uTime;

out vec4 fragColor;

void main() {
    vec3 N = normalize(vWorldNormal);
    vec3 V = normalize(uCamPos - vWorldPos);
    if (dot(N, V) < 0.0) {
        N = -N;
    }

    // Key light aligned with angled abyssal-garden volumetric shafts from upper-left-front
    vec3 keyDir = normalize(vec3(-0.52, 0.72, 0.68));
    // Subtle warm solar-gold rim bounce from lower-right
    vec3 fillDir = normalize(vec3(0.64, -0.38, 0.55));

    float diffKey = max(dot(N, keyDir), 0.0);
    float diffFill = max(dot(N, fillDir), 0.0);

    vec3 halfKey = normalize(keyDir + V);
    float specKey = pow(max(dot(N, halfKey), 0.0), 42.0);
    float fresnel = pow(1.0 - max(dot(N, V), 0.0), 3.4);

    vec3 lit =
        vColor * (0.24 + 0.88 * diffKey + 0.26 * diffFill) +
        vec3(0.55, 0.88, 1.0) * (specKey * 0.44 + fresnel * 0.18) +
        vec3(0.98, 0.80, 0.16) * (diffFill * 0.08);

    float emissive = vEmissiveRadial.x;
    if (emissive > 0.01) {
        float pulse = 0.90 + 0.10 * sin(uTime * 2.6 + vWorldPos.x * 7.0 + vWorldPos.y * 5.0);
        // Outward-traveling stabilizer wave along the 8 golden-cyan beams (vEmissiveRadial.y >= 0.0)
        if (vEmissiveRadial.y >= 0.0) {
            float wave = 0.72 + 0.46 * pow(0.5 + 0.5 * sin(vEmissiveRadial.y * 10.5 - uTime * 3.8), 2.2);
            pulse *= wave;
        }
        lit = mix(lit, vColor * emissive * pulse, 0.88);
    }

    fragColor = vec4(max(lit, vec3(0.0)), 1.0);
}
"""

private const val SHIP_HULL_VERT_GLSL =
  """#version 300 es
precision highp float;
precision highp int;

layout(location = 0) in vec3 aPos;
layout(location = 1) in vec2 aUv;
layout(location = 2) in vec2 aAlphaBoost;

uniform vec3 uCamPos;
uniform vec3 uCamFwd;
uniform vec3 uCamRight;
uniform vec3 uCamUp;
uniform float uTanHalfFovY;
uniform float uAspect;

out vec2 vUv;
out vec2 vAlphaBoost;

void main() {
    vUv = aUv;
    vAlphaBoost = aAlphaBoost;

    vec3 d = aPos - uCamPos;
    float vx = dot(d, uCamRight);
    float vy = dot(d, uCamUp);
    float vz = max(0.05, dot(d, uCamFwd));

    float clipX = vx / (uAspect * uTanHalfFovY);
    float clipY = vy / uTanHalfFovY;
    float zNear = 0.20;
    float zFar = 12.0;
    float clipZ = ((zFar + zNear) * vz - 2.0 * zFar * zNear) / (zFar - zNear);
    gl_Position = vec4(clipX, clipY, clipZ, vz);
}
"""

private const val SHIP_HULL_FRAG_GLSL =
  """#version 300 es
precision highp float;
precision highp int;

in vec2 vUv;
in vec2 vAlphaBoost;

uniform sampler2D uAtlasTex;

out vec4 fragColor;

void main() {
    vec4 texel = texture(uAtlasTex, vUv);
    if (texel.a < 0.06) {
        discard;
    }
    float alpha = texel.a * vAlphaBoost.x;
    vec3 boosted = texel.rgb * (1.06 * vAlphaBoost.y);
    fragColor = vec4(boosted, alpha);
}
"""

private const val SHIP_TRAIL_VERT_GLSL =
  """#version 300 es
precision highp float;
precision highp int;

layout(location = 0) in vec3 aPos;
layout(location = 1) in vec4 aColor;

uniform vec3 uCamPos;
uniform vec3 uCamFwd;
uniform vec3 uCamRight;
uniform vec3 uCamUp;
uniform float uTanHalfFovY;
uniform float uAspect;

out vec4 vColor;

void main() {
    vColor = aColor;

    vec3 d = aPos - uCamPos;
    float vx = dot(d, uCamRight);
    float vy = dot(d, uCamUp);
    float vz = max(0.05, dot(d, uCamFwd));

    float clipX = vx / (uAspect * uTanHalfFovY);
    float clipY = vy / uTanHalfFovY;
    float zNear = 0.20;
    float zFar = 12.0;
    float clipZ = ((zFar + zNear) * vz - 2.0 * zFar * zNear) / (zFar - zNear);
    gl_Position = vec4(clipX, clipY, clipZ, vz);
}
"""

private const val SHIP_TRAIL_FRAG_GLSL =
  """#version 300 es
precision highp float;
precision highp int;

in vec4 vColor;
out vec4 fragColor;

void main() {
    fragColor = vec4(vColor.rgb * vColor.a, vColor.a);
}
"""

/**
 * Volumetric `Abyssal-Garden` 3D Safe-Zone Sanctuary + Braced Outer Storm Backdrop (`progScene`):
 * - Zero tie-dye magenta/pink/purple spiral vortex!
 * - `r < shieldR`: Calm `#020814` -> `#041428` abyssal space-ocean clarity with angled volumetric light shafts
 *   and gentle cyan/sapphire caustic shimmer (`0.10..0.22`).
 * - `r ~ shieldR`: Crisp `#00F5D4` / `#38BDF8` braced containment energy barrier with outward deflection waves.
 * - `r > shieldR`: Dark encroaching abyssal storm clouds (`#050914`, `#0B192E`, `#1E3A5F` / `#0284C7` ridges
 *   + fine ice-cyan static veins) pressing inward and physically held back from collapsing in!
 */
private const val ABYSSAL_SANCTUARY_SCENE_FRAG_GLSL =
  """#version 300 es
precision highp float;
precision highp int;

in vec2 vUv;
out vec4 fragColor;

uniform vec2 uResolution;
uniform float uTime;
uniform vec3 uCamPos;
uniform vec3 uCamFwd;
uniform vec3 uCamRight;
uniform vec3 uCamUp;
uniform float uTanHalfFovY;

uniform vec3 uPlaneOrigin;
uniform vec3 uPlaneU;
uniform vec3 uPlaneV;
uniform vec3 uPlaneN;
uniform vec2 uShieldCfg; // (shieldRadius = 0.92, focusGain)

float noise3(vec3 x) {
    vec3 i = floor(x);
    vec3 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    float n = i.x + i.y * 57.0 + 113.0 * i.z;
    float a = fract(sin(n + 0.0) * 43758.5453);
    float b = fract(sin(n + 1.0) * 43758.5453);
    float c = fract(sin(n + 57.0) * 43758.5453);
    float d = fract(sin(n + 58.0) * 43758.5453);
    float e = fract(sin(n + 113.0) * 43758.5453);
    float f1 = fract(sin(n + 114.0) * 43758.5453);
    float g = fract(sin(n + 170.0) * 43758.5453);
    float h = fract(sin(n + 171.0) * 43758.5453);
    return mix(
        mix(mix(a, b, f.x), mix(c, d, f.x), f.y),
        mix(mix(e, f1, f.x), mix(g, h, f.x), f.y),
        f.z
    );
}

float fbm4(vec3 p) {
    float v = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        v += amp * noise3(p);
        p = p * 2.03 + vec3(6.7, -4.3, 5.4);
        amp *= 0.5;
    }
    return v;
}

float causticPattern(vec2 p, float t) {
    float n1 = noise3(vec3(p * 3.8, t * 0.28));
    float n2 = noise3(vec3(p * 3.8 + vec2(2.4, -1.7), -t * 0.24 + 4.1));
    float ridge = 1.0 - abs(n1 - n2) * 3.6;
    return pow(clamp(ridge, 0.0, 1.0), 2.8);
}

void main() {
    float aspect = uResolution.x / max(1.0, uResolution.y);
    vec2 ndc = vUv * 2.0 - 1.0;

    vec3 rayDir = normalize(
        uCamFwd +
        ndc.x * aspect * uTanHalfFovY * uCamRight +
        ndc.y * uTanHalfFovY * uCamUp
    );

    float shieldR = uShieldCfg.x;
    float focusGain = uShieldCfg.y;

    // Calm #020814 -> #041428 abyssal space-ocean base gradient
    float vertGrad = clamp(vUv.y * 0.85 + 0.15, 0.0, 1.0);
    vec3 abyssalDeep = vec3(0.008, 0.031, 0.078);   // #020814
    vec3 abyssalMid  = vec3(0.016, 0.078, 0.157);   // #041428
    vec3 col = mix(abyssalDeep, abyssalMid, vertGrad * 0.65);

    // Subtle angled volumetric god-ray light shafts descending from upper-left across the sanctuary
    vec2 screenMetric = vec2(ndc.x * aspect, ndc.y);
    float shaftCoord = dot(screenMetric, vec2(0.76, 0.65));
    float shaftNoise = fbm4(vec3(shaftCoord * 3.2 - uTime * 0.05, screenMetric.y * 0.85, uTime * 0.09));
    float shaftBands = pow(0.5 + 0.5 * sin(shaftCoord * 7.5 + shaftNoise * 3.2 - uTime * 0.18), 3.2);
    float shaftTopFade = smoothstep(-0.75, 0.92, ndc.y - ndc.x * 0.38);

    float denom = dot(rayDir, uPlaneN);
    if (abs(denom) > 1e-4) {
        float tHit = dot(uPlaneOrigin - uCamPos, uPlaneN) / denom;
        if (tHit > 0.15) {
            vec3 hit = uCamPos + rayDir * tHit - uPlaneOrigin;
            vec2 q = vec2(dot(hit, uPlaneU), dot(hit, uPlaneV));
            float r = length(q);
            vec2 dir = q / max(r, 1e-4);

            float insideMask = 1.0 - smoothstep(shieldR - 0.035, shieldR + 0.035, r);
            float outsideMask = smoothstep(shieldR - 0.015, shieldR + 0.065, r);

            // 1. INSIDE CENTRAL RIFT PORTAL (r < shieldR): Full-aperture 0.94r fast swirling volumetric Rift vortex
            if (insideMask > 0.002) {
                float portalNormR = clamp(r / max(shieldR, 0.001), 0.0, 1.0);
                float portalTurb = 1.45;
                float portalSpin = uTime * 0.88 + (1.0 - portalNormR) * 2.35 * portalTurb;
                float pc = cos(portalSpin);
                float ps = sin(portalSpin);
                vec2 swirlQ = vec2(q.x * pc - q.y * ps, q.x * ps + q.y * pc);

                float swirlA = fbm4(vec3(swirlQ * (2.65 * portalTurb), uTime * 0.58));
                float swirlB = fbm4(vec3(swirlQ * (4.10 * portalTurb) + vec2(swirlA * 1.45, -swirlA * 1.25), -uTime * 0.66));
                float vortexCloud = clamp(swirlA * 0.55 + swirlB * 0.55, 0.0, 1.0);
                float outerCloudMask = smoothstep(0.14, 0.38, portalNormR) * (1.0 - smoothstep(0.84, 0.98, portalNormR));

                float c1 = causticPattern(swirlQ * 1.65, uTime * 2.15);
                float c2 = causticPattern(swirlQ * 2.85 + vec2(1.3, -0.8), uTime * 2.45);
                float caustic = (c1 * 0.65 + c2 * 0.35);

                vec3 deepIndigo  = vec3(0.014, 0.055, 0.145);
                vec3 sapphireCol = vec3(0.055, 0.647, 0.914); // #0EA5E9
                vec3 cyanCol     = vec3(0.000, 0.961, 0.831); // #00F5D4

                float radialCalm = smoothstep(shieldR, 0.14, r);
                vec3 swirlRibbons = mix(deepIndigo, mix(sapphireCol, cyanCol, 0.54), smoothstep(0.28, 0.84, vortexCloud)) * (0.28 * outerCloudMask);
                vec3 causticGlow = mix(sapphireCol, cyanCol, 0.44) * (0.10 + 0.16 * caustic) * (0.48 + 0.52 * radialCalm);
                vec3 godRays = mix(sapphireCol, cyanCol, 0.35) * (shaftBands * shaftTopFade * 0.12);
                float stationHalo = exp(-r * r * 5.8) * 0.16;
                vec3 heartGlow = mix(vec3(0.012, 0.412, 0.631), cyanCol, 0.38) * stationHalo;

                col += (swirlRibbons + causticGlow + godRays + heartGlow) * insideMask * focusGain;
            }

            // 2. BRACED CONTAINMENT PERIMETER (r ~ shieldR): Crisp #00F5D4 / #38BDF8 Barrier + Outward Deflection Waves
            float distFromShield = r - shieldR;
            float rimCore = exp(-abs(distFromShield) * 28.0);
            // 8 Nodal Brace Hot-Spots where the 8 Stabilizer Beams & Chevrons brace the Containment Ring!
            // Compute cos(8*theta) via Chebyshev without atan seam!
            float c2t = dir.x * dir.x - dir.y * dir.y;
            float s2t = 2.0 * dir.x * dir.y;
            float c4t = c2t * c2t - s2t * s2t;
            float s4t = 2.0 * c2t * s2t;
            float cos8Theta = c4t * c4t - s4t * s4t;
            float braceNodes = 0.72 + 0.38 * max(0.0, cos8Theta);

            // Outward-pushing deflection ripples (r = shieldR -> shieldR + 0.18)
            float outwardZone = smoothstep(-0.01, 0.02, distFromShield) * exp(-max(distFromShield, 0.0) * 11.5);
            float outwardRipple = pow(0.5 + 0.5 * sin(distFromShield * 44.0 - uTime * 4.8), 3.0) * outwardZone;

            vec3 rimCyan = vec3(0.000, 0.961, 0.831);
            vec3 rimSky  = vec3(0.220, 0.741, 0.973);
            vec3 rimGold = vec3(0.980, 0.804, 0.082);
            vec3 barrierGlow =
                mix(rimSky, rimCyan, 0.62) * (rimCore * 0.92 * braceNodes + outwardRipple * 0.52) +
                rimGold * (rimCore * pow(max(0.0, cos8Theta), 3.0) * 0.34);
            col += barrierGlow * focusGain;

            // 3. OUTSIDE PERIMETER (r > shieldR): Faster Swirling Abyssal Storm Clouds (2.2x advection, 1.45 turbulence)
            if (outsideMask > 0.002) {
                float safeR = max(r, shieldR * 0.94);
                float logR = log(safeR);
                float stormTurb = 1.45;
                float outerTwist = uTime * 0.24;
                float oc = cos(outerTwist);
                float os = sin(outerTwist);
                vec2 swirlDir = vec2(dir.x * oc - dir.y * os, dir.x * os + dir.y * oc);
                // +uTime in radial coordinate advects storm clouds INWARD (~2.2x faster) until they pile up against shieldR!
                float stormA = fbm4(vec3(swirlDir * (3.2 * stormTurb), logR * 2.9 + uTime * 0.84));
                float stormB = fbm4(vec3(swirlDir * (6.2 * stormTurb) + vec2(3.1, -2.4), logR * 4.4 + uTime * 1.18 - stormA * (1.45 * stormTurb)));

                // Storm compression pile-up right against the outer side of shieldR (0.94r)
                float pileUp = exp(-max(distFromShield, 0.0) * 3.0);
                float farFade = exp(-max(distFromShield - 0.58, 0.0) * 0.92);

                vec3 stormVoid  = vec3(0.020, 0.035, 0.078); // #050914 dark abyssal storm shadow
                vec3 stormSlate = vec3(0.043, 0.098, 0.180); // #0B192E heavy storm cloud body
                vec3 stormRidge = vec3(0.118, 0.227, 0.373); // #1E3A5F muted deep-cobalt ridge
                vec3 stormSteel = vec3(0.008, 0.518, 0.780); // #0284C7 muted storm-crest highlight

                float billow = smoothstep(0.30, 0.78, stormA * 0.62 + stormB * 0.38);
                vec3 stormCloud = mix(stormVoid, stormSlate, billow);
                stormCloud = mix(stormCloud, stormRidge, pow(billow, 2.2) * (0.45 + 0.55 * pileUp));
                stormCloud += stormSteel * (pow(stormB, 3.4) * pileUp * 0.30);

                // Smooth non-strobing ice-cyan filaments drifting along outer storm ridges (seizure-safe)
                float filament = max(0.0, 1.0 - abs(stormA - stormB) * 5.0);
                float calmGlow = 0.82 + 0.18 * sin(uTime * 1.8 + dot(swirlDir, vec2(4.2, -3.5)));
                vec3 iceFilament = vec3(0.55, 0.86, 1.0) * (pow(filament, 4.2) * pileUp * calmGlow * 0.58);

                vec3 outerTotal = (stormCloud + iceFilament) * farFade;
                col = mix(col, outerTotal + barrierGlow * 0.65, outsideMask * 0.92);
            }
        }
    } else {
        col += vec3(0.02, 0.10, 0.18) * (shaftBands * shaftTopFade * 0.08);
    }

    fragColor = vec4(max(col, vec3(0.0)), 1.0);
}
"""

private const val ABYSSAL_SCENE_UPSAMPLE_FRAG_GLSL =
  """#version 300 es
precision highp float;
precision highp int;

in vec2 vUv;
out vec4 fragColor;

uniform sampler2D uPlasmaTex;
uniform vec2 uResolution;
uniform float uTime;
uniform vec3 uCamPos;
uniform vec3 uCamFwd;
uniform vec3 uCamRight;
uniform vec3 uCamUp;
uniform float uTanHalfFovY;

vec2 hash22(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.xx + p3.yz) * p3.zy);
}

vec3 starFieldLayer(vec2 dirUv, float scale, float densityCut, float t) {
    vec2 gv = fract(dirUv * scale) - 0.5;
    vec2 id = floor(dirUv * scale);
    vec2 rnd = hash22(id);
    if (rnd.x < densityCut) return vec3(0.0);
    vec2 offs = (rnd - 0.5) * 0.68;
    float d = length(gv - offs);
    float twinkle = 0.76 + 0.24 * sin(t * (1.2 + rnd.y * 2.4) + rnd.x * 37.0);
    float core = smoothstep(0.074, 0.0, d) * twinkle;
    vec3 tint = mix(vec3(0.72, 0.90, 1.0), vec3(1.0, 0.92, 0.74), fract(rnd.y * 7.3));
    return tint * core * (0.58 + 0.78 * fract(rnd.x * 13.7));
}

vec3 sampleSanctuaryStars(vec3 rayDir, float t) {
    vec2 sph = rayDir.xy / max(0.32, abs(rayDir.z));
    vec3 stars = vec3(0.0);
    stars += starFieldLayer(sph + vec2(t * 0.0005, 0.0), 38.0, 0.85, t) * 0.90;
    stars += starFieldLayer(sph * 1.35 - vec2(0.0, t * 0.0004), 70.0, 0.88, t) * 0.68;
    stars += starFieldLayer(sph * 1.80 + vec2(4.2, -1.9), 118.0, 0.91, t) * 0.46;
    return stars;
}

void main() {
    vec3 col = texture(uPlasmaTex, vUv).rgb;

    float aspect = uResolution.x / max(1.0, uResolution.y);
    vec2 ndc = vUv * 2.0 - 1.0;
    vec3 rayDir = normalize(
        uCamFwd +
        ndc.x * aspect * uTanHalfFovY * uCamRight +
        ndc.y * uTanHalfFovY * uCamUp
    );

    vec3 stars = sampleSanctuaryStars(rayDir, uTime);
    float bgLum = dot(col, vec3(0.2126, 0.7152, 0.0722));
    col += stars * (0.46 + 0.34 * clamp(1.0 - bgLum * 0.75, 0.20, 1.0));

    fragColor = vec4(max(col, vec3(0.0)), 1.0);
}
"""

private const val BLOOM_BRIGHT_EXTRACT_FRAG_GLSL =
  """#version 300 es
precision highp float;
precision highp int;
in vec2 vUv;
out vec4 fragColor;
uniform sampler2D uSceneTex;

void main() {
    vec4 s = texture(uSceneTex, vUv);
    float maxCh = max(s.r, max(s.g, s.b));
    float knee = smoothstep(1.05, 2.15, maxCh);
    fragColor = vec4(s.rgb * knee, 1.0);
}
"""

private const val BLOOM_GAUSSIAN_BLUR_FRAG_GLSL =
  """#version 300 es
precision highp float;
precision highp int;
in vec2 vUv;
out vec4 fragColor;
uniform sampler2D uTex;
uniform vec2 uDir;

void main() {
    vec3 sum = texture(uTex, vUv).rgb * 0.227027;
    sum += texture(uTex, vUv + uDir * 1.384615).rgb * 0.316216;
    sum += texture(uTex, vUv - uDir * 1.384615).rgb * 0.316216;
    sum += texture(uTex, vUv + uDir * 3.230769).rgb * 0.070270;
    sum += texture(uTex, vUv - uDir * 3.230769).rgb * 0.070270;
    fragColor = vec4(sum, 1.0);
}
"""

private const val FINAL_ACES_COMPOSITE_FRAG_GLSL =
  """#version 300 es
precision highp float;
precision highp int;
in vec2 vUv;
out vec4 fragColor;

uniform sampler2D uSceneTex;
uniform sampler2D uBloomTex;
uniform vec2 uResolution;
uniform float uTime;
uniform float uDimFactor;
uniform vec2 uParallax;

vec2 hash22(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.xx + p3.yz) * p3.zy);
}

vec3 acesTonemap(vec3 x) {
    const float a = 2.51;
    const float b = 0.03;
    const float c = 2.43;
    const float d = 0.59;
    const float e = 0.14;
    return clamp((x * (a * x + b)) / (x * (c * x + d) + e), 0.0, 1.0);
}

vec3 abyssalBioluminescentMotes(vec2 uv, float aspect, float t, vec2 parallax) {
    vec3 acc = vec3(0.0);
    for (int layer = 0; layer < 2; layer++) {
        float fl = float(layer);
        float scale = mix(8.5, 14.5, fl);
        vec2 drift = vec2(t * (0.008 + fl * 0.005), t * (0.010 + fl * 0.004));
        vec2 p = vec2(uv.x * aspect, uv.y) * scale + drift + parallax * (1.1 + fl * 0.7);
        vec2 id = floor(p);
        vec2 gv = fract(p) - 0.5;
        vec2 rnd = hash22(id + fl * 31.0);
        if (rnd.x > 0.84) {
            vec2 pos = (rnd - 0.5) * 0.62;
            float d = length(gv - pos);
            float pulse = 0.55 + 0.45 * sin(t * 1.85 + rnd.y * 23.0);
            float glow = smoothstep(0.078, 0.0, d) * pulse;
            vec3 c = mix(vec3(0.0, 0.96, 0.83), vec3(0.98, 0.82, 0.18), fract(rnd.y * 5.7) * 0.65);
            acc += c * glow * (0.24 - fl * 0.08);
        }
    }
    return acc;
}

void main() {
    vec3 scene = texture(uSceneTex, vUv).rgb;
    vec3 bloom = texture(uBloomTex, vUv).rgb;

    float aspect = uResolution.x / max(1.0, uResolution.y);
    float centerSoft = smoothstep(0.06, 0.24, length((vUv - vec2(0.5)) * vec2(aspect, 1.0)));
    vec3 motes = abyssalBioluminescentMotes(vUv, aspect, uTime, uParallax) * (0.45 + 0.55 * centerSoft);

    vec3 hdr = scene + bloom * 0.28 + motes;
    vec3 mapped = acesTonemap(hdr * 1.12);
    mapped = pow(mapped, vec3(0.96));
    mapped = smoothstep(vec3(0.004), vec3(0.996), mapped);

    vec2 vigUv = vUv * 2.0 - 1.0;
    float vig = clamp(1.0 - dot(vigUv, vigUv) * 0.09, 0.84, 1.0);
    mapped *= vig;

    fragColor = vec4(mapped * uDimFactor, 1.0);
}
"""

```

### FILE: app/src/main/java/com/example/ui/RiftCalibrationDialog.kt
```
package com.example.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftGameEngine

private fun resetAllHudElementOffsets(context: Context) {
  RiftCalibrationState.topBarOffset = Offset.Zero
  RiftCalibrationState.buffBarOffset = Offset.Zero
  RiftCalibrationState.killLogOffset = Offset.Zero
  RiftCalibrationState.bottomConsoleOffset = Offset.Zero
  RiftCalibrationState.combatArcOffset = Offset.Zero
  RiftCalibrationState.leftStickOffset = Offset.Zero
  RiftCalibrationState.fireStickOffset = Offset.Zero
  RiftCalibrationState.bombBtnOffset = Offset.Zero
  RiftCalibrationState.repelBtnOffset = Offset.Zero
  RiftCalibrationState.burstBtnOffset = Offset.Zero
  RiftCalibrationState.brakeBtnOffset = Offset.Zero
  RiftCalibrationState.multiBtnOffset = Offset.Zero
  RiftCalibrationState.calibrationBtnOffset = Offset.Zero
  RiftCalibrationState.nexusBtnOffset = Offset.Zero
  RiftCalibrationState.toastContainerOffset = Offset.Zero
  RiftCalibrationState.spectatorBoxOffset = Offset.Zero
  RiftCalibrationState.idleWarningBannerOffset = Offset.Zero
  RiftCalibrationState.calibrationRevision++
  RiftCalibrationState.savePersistedLayout(context)
}

@Composable
fun RiftCalibrationDialog(
  engine: RiftGameEngine? = null,
  onDismiss: () -> Unit,
  onSyncToAllTesters: (() -> Unit)? = null,
  onEnterHudDragArenaMode: (() -> Unit)? = null,
  onReturnToNexusCalibration: (() -> Unit)? = null,
) {
  val context = LocalContext.current
  val isCompactPhone = LocalConfiguration.current.screenHeightDp < 480
  val uiUnlocked = RiftCalibrationState.isUiUnlockedForDragging

  DisposableEffect(Unit) {
    RiftCalibrationState.ensureBaselineCaptured()
    onDispose {
      RiftCalibrationState.isDraggingAnySlider = false
      RiftCalibrationState.activeDraggingParamKey = null
    }
  }

  BackHandler {
    RiftCalibrationState.isDraggingAnySlider = false
    RiftCalibrationState.activeDraggingParamKey = null
    if (uiUnlocked) {
      RiftCalibrationState.isUiUnlockedForDragging = false
      RiftCalibrationState.savePersistedLayout(context)
      onReturnToNexusCalibration?.invoke() ?: onDismiss()
    } else {
      onDismiss()
    }
  }

  if (!uiUnlocked) return

  Box(
    modifier =
      Modifier.fillMaxSize()
        .padding(top = 8.dp, start = 12.dp, end = 12.dp)
        .testTag("full_screen_calibration_panel"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Surface(
      modifier = Modifier.border(1.2.dp, Color(0xFF00E676), RoundedCornerShape(12.dp)),
      color = Color(0xEB050E1C),
      shape = RoundedCornerShape(12.dp),
    ) {
      Row(
        modifier =
          Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "DRAG ANY HUD CONTROL DIRECTLY ON ARENA",
          color = Color(0xFF00E676),
          fontSize = if (isCompactPhone) 9.5.sp else 10.5.sp,
          fontWeight = FontWeight.ExtraBold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
        )
        CalibrationHeaderActionBtn(
          label = "LOCK & RETURN TO HELM",
          bgColor = Color(0xFF063A28),
          borderColor = Color(0xFF00E676),
          textColor = Color(0xFF6EE7B7),
          isCompactPhone = isCompactPhone,
          testTag = "calibration_lock_return_button",
          onClick = {
            RiftCalibrationState.isUiUnlockedForDragging = false
            RiftCalibrationState.savePersistedLayout(context)
            onReturnToNexusCalibration?.invoke() ?: onDismiss()
          },
        )
        CalibrationHeaderActionBtn(
          label = "RESET HUD OFFSETS",
          bgColor = Color(0xFF2B1810),
          borderColor = Color(0xFFF59E0B),
          textColor = Color(0xFFFBBF24),
          isCompactPhone = isCompactPhone,
          testTag = "calibration_reset_hud_offsets_button",
          onClick = {
            resetAllHudElementOffsets(context)
            engine?.onPrizeToast("HUD OFFSETS RESET TO DEFAULT POSITIONS")
          },
        )
      }
    }
  }
}

@Composable
private fun CalibrationHeaderActionBtn(
  label: String,
  bgColor: Color,
  borderColor: Color,
  textColor: Color,
  isCompactPhone: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .heightIn(min = 48.dp)
        .clickable(onClick = onClick)
        .padding(vertical = 6.dp)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(8.dp))
          .background(bgColor)
          .border(1.dp, borderColor, RoundedCornerShape(8.dp))
          .padding(horizontal = 9.dp, vertical = if (isCompactPhone) 4.dp else 5.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        color = textColor,
        fontSize = if (isCompactPhone) 8.5.sp else 9.5.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
      )
    }
  }
}

```

### FILE: app/src/main/java/com/example/ui/RiftHudOverlay.kt
```
package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import kotlinx.coroutines.delay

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
 onLeaveRiftToHub: () -> Unit = {
  engine.exitActiveMatchToHub()
  onOpenNexus()
 },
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
 var showQuickShipBar by remember { mutableStateOf(false) }
 var showRiftLeaderboardModal by remember { mutableStateOf(false) }
 var showInRiftHubPopup by remember { mutableStateOf(false) }
 val canQuickChangeShip =
  !engine.isShipLockedForMatch && (!engine.isTeamBasedRankedMode() || engine.hasActiveSafeZone())
 LaunchedEffect(canQuickChangeShip, uiUnlocked, engine.isEphemeralPracticeRift) {
  if (!canQuickChangeShip || uiUnlocked || engine.isEphemeralPracticeRift) {
   showQuickShipBar = false
  }
 }
 LaunchedEffect(uiUnlocked) {
  if (uiUnlocked) {
   showRiftLeaderboardModal = false
   showInRiftHubPopup = false
  }
 }
 BackHandler(enabled = showInRiftHubPopup) { showInRiftHubPopup = false }
 BackHandler(enabled = showRiftLeaderboardModal && !showInRiftHubPopup) { showRiftLeaderboardModal = false }
 BackHandler(enabled = showQuickShipBar && !showRiftLeaderboardModal && !showInRiftHubPopup) { showQuickShipBar = false }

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
 val bottomConsoleSpreadDp = remember(bottomConsoleWidthPx, density) {
  val measuredDp = if (bottomConsoleWidthPx > 0) with(density) { bottomConsoleWidthPx.toDp().value } else 0f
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
   if (showPracticeTutorialPanel) ((tickRead and 0x7FFF) * 0.06f) else 0f

  if (RiftCalibrationState.showScreenEdgeFluxGlow && !uiUnlocked) {
   ScreenEdgeFluxGlowOverlay(
    player = player,
    rootScreenSize = rootScreenSize,
    frameTick = tickRead,
   )
  }

  if (!engine.isEphemeralPracticeRift && !uiUnlocked) {
   TopLeftHubShipResonanceCluster(
    engine = engine,
    activeShipId = player.shipId.coerceIn(1, 10),
    activeTrimStyle = RiftSpriteBaker.activeHullTrimStyle,
    visualRev = visualRev,
    frameTick = tickRead,
    textScale = textScale,
    canQuickChangeShip = canQuickChangeShip,
    isQuickShipBarOpen = showQuickShipBar,
    onToggleQuickShipBar = { showQuickShipBar = !showQuickShipBar },
    onOpenHub = {
     showQuickShipBar = false
     showRiftLeaderboardModal = false
     showInRiftHubPopup = true
    },
    modifier =
     Modifier.align(Alignment.TopStart)
      .padding(start = 10.dp, top = 6.dp)
      .zIndex(18f),
   )

   SquadronVerticalFluxStack(
    engine = engine,
    player = player,
    textScale = textScale,
    visualRev = visualRev,
    frameTick = tickRead,
    modifier =
     Modifier.align(Alignment.TopStart)
      .padding(start = 10.dp, top = SQUADRON_STACK_TOP_DP.dp)
      .zIndex(17f),
   )

   if (!RiftCalibrationState.minimapHidden) {
    FloatingBottomCenterMinimap(
     engine = engine,
     frameTick = tickRead,
     modifier =
      Modifier.align(Alignment.BottomCenter)
       .padding(bottom = 10.dp)
       .zIndex(24f),
    )
   }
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

  val activeRulesMode = engine.effectiveModeRules()
  val topBarClearanceDp =
    if (
      activeRulesMode == RankedGameMode.RIFT_CONTROL ||
        activeRulesMode == RankedGameMode.FRACTURE ||
        activeRulesMode == RankedGameMode.RIFT_IGNITION
    ) {
      52.dp
    } else {
      46.dp
    }

  val fractureFluxAnchorActive =
   engine.isFractureRulesActive() && !uiUnlocked && engine.fractureFluxRechargeBoostForShip(player) > 1.01f
  if (fractureFluxAnchorActive) {
   Row(
    modifier =
     Modifier.align(Alignment.TopCenter)
      .padding(top = topBarClearanceDp)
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
  val readyRem = engine.skirmishReadyCountdownSec
  val hasModalAnnouncement = engine.roundEndBannerTimerSec > 0f || engine.matchEndSummaryVisible
  val show1v1Banner =
   engine.isSkirmishRulesActive() &&
    !uiUnlocked &&
    (engine.skirmishIs1v1Escalated || engine.skirmish1v1AlertTimer > 0f) &&
    !hasModalAnnouncement
  val showReadyPill =
   engine.isSkirmishRulesActive() && !uiUnlocked && readyRem > 0.01f && !hasModalAnnouncement
  val hasTopStatusPill = fractureFluxAnchorActive || showReadyPill || show1v1Banner
  if (showReadyPill || show1v1Banner) {
    Column(
     modifier = Modifier.align(Alignment.TopCenter).padding(top = topBarClearanceDp).zIndex(15f),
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

  // Non-blocking centered 3.5s Pre-Match Objective & Lineup Splash
  val preMatchSplashSec = engine.preMatchObjectiveSplashSec
  if (
   preMatchSplashSec > 0f &&
    !engine.matchEndSummaryVisible &&
    engine.roundEndBannerTimerSec <= 0f &&
    !uiUnlocked
  ) {
   val (splashModeTitle, splashObjectiveLine) = engine.currentModeObjectiveBanner()
   PreMatchObjectiveSplashCard(
    modeTitle = splashModeTitle,
    objectiveLine = splashObjectiveLine,
    remainingSec = preMatchSplashSec,
    textScale = textScale,
    modifier = Modifier.align(Alignment.Center).zIndex(23f),
   )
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
    rewardLabel = engine.matchEndPenaltyOrRewardLabel,
    mostEliminationsLabel = engine.matchEndMostEliminationsLabel,
    mostDamageLabel = engine.matchEndMostDamageLabel,
    topResonanceLabel = engine.matchEndTopResonanceLabel,
    pilotRows = engine.matchEndPilotRows,
    kudosGivenIds = engine.matchEndKudosGivenIds,
    kills = player.kills,
    deaths = player.deaths,
    shipName = player.spec.name.replace(Regex("^[0-9]+-"), "").trim().uppercase(Locale.US),
    liveResonance = engine.liveResonance,
    remainingSec = engine.matchEndDisplayTimerSec,
    textScale = textScale,
    onSendKudos = { pilotId -> engine.sendPostMatchKudos(pilotId) },
    onPlayAgain = { engine.redeployCurrentMatch() },
    onReturnToHub = { onLeaveRiftToHub() },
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
   val promoTopDp =
    when {
     showPracticeTutorialPanel -> 176.dp
     hasTopStatusPill -> topBarClearanceDp + 38.dp
     else -> topBarClearanceDp + 4.dp
    }
   Box(
    modifier = Modifier.align(Alignment.TopCenter)
     .padding(top = promoTopDp)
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
  val suppressOverlapBanner =
   engine.roundEndBannerTimerSec > 0f ||
    engine.matchEndSummaryVisible ||
    engine.preMatchObjectiveSplashSec > 0f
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
   val pulseWave = 0.55f + 0.45f * (0.5f + 0.5f * sin((tickRead and 0x7FFF) * 0.42f))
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

   val warnTopDp =
    when {
     promotedBannerTierIndex >= 0 && showPracticeTutorialPanel -> 214.dp
     promotedBannerTierIndex >= 0 && hasTopStatusPill -> topBarClearanceDp + 76.dp
     promotedBannerTierIndex >= 0 -> topBarClearanceDp + 42.dp
     showPracticeTutorialPanel -> 176.dp
     hasTopStatusPill -> topBarClearanceDp + 38.dp
     else -> topBarClearanceDp + 4.dp
    }
   Box(
    modifier = Modifier.align(Alignment.TopCenter).padding(top = warnTopDp)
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
   Box(
    modifier =
     Modifier.align(Alignment.BottomCenter)
      .padding(bottom = 160.dp)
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
   val buffRec = remember(visualRev) { RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_BUFF_STRIP) }
   val buffStripEffScale = (RiftCalibrationState.buffBarScale * buffRec.pixelScale).coerceIn(0.55f, 2.2f)
   Box(
    modifier = Modifier.zIndex(4f)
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
       Modifier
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
    ActivePowerupsDock(
     multiShotActive = player.multiShotCharges > 0,
     hasBounce = player.hasBouncingBulletsUpgrade,
     speedStacks = player.speedOverchargeStacks,
     aegisStacks = player.damageShieldStacks,
     magnetStacks = player.pickupMagnetStacks,
     thrustStacks = player.thrustOverchargeStacks,
     turnStacks = player.turnOverchargeStacks,
     maxFluxStacks = player.maxFluxOverchargeStacks,
     rechargeStacks = player.rechargeOverchargeStacks,
     isEmpLocked = player.empTimer > 0f,
     textScale = textScale,
     uiUnlocked = uiUnlocked,
     buffRec = buffRec,
    )
   }

   val showBottomFluxBarNow = RiftCalibrationState.showBottomFluxBar || uiUnlocked
   val practiceSmokeAnchors = engine.isEphemeralPracticeRift && !RiftCalibrationState.minimapHidden && !uiUnlocked
   Row(
    modifier =
     Modifier.zIndex(3f)
      .padding(bottom = if (showBottomFluxBarNow) 4.dp else 0.dp)
      .testTag("hud_bottom_flux_bars_row"),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
   ) {
    if (practiceSmokeAnchors) {
     Box(modifier = Modifier.size(1.dp).testTag("hud_flux_bar_left"))
    }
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
    }
    if (practiceSmokeAnchors) {
     Box(modifier = Modifier.size(1.dp).testTag("hud_flux_bar_right"))
    }
   }
   if (practiceSmokeAnchors) {
    Box(modifier = Modifier.size(1.dp).testTag("hud_circular_radar"))
   }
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
   val corePassPulse = 0.5f + 0.5f * sin((tickRead and 0x7FFF) * 0.22f)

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
     val spinDeg = ((tickRead and 0x7FFF) * 4.5f) % 360f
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
      .padding(top = topBarClearanceDp + 6.dp, start = 12.dp, end = 12.dp)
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

  if (showInRiftHubPopup && !uiUnlocked) {
   InRiftHubPopupOverlay(
    engine = engine,
    textScale = textScale,
    onDismiss = { showInRiftHubPopup = false },
    onLeaveToHub = onLeaveRiftToHub,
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
    0.58f + 0.42f * (0.5f + 0.5f * sin((frameTick and 0x7FFF) * 0.38f))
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
private fun PreMatchObjectiveSplashCard(
 modeTitle: String,
 objectiveLine: String,
 remainingSec: Float,
 textScale: Float,
 modifier: Modifier = Modifier,
) {
 val drainFrac = (remainingSec / 3.5f).coerceIn(0f, 1f)
 val countdownLabel = String.format(Locale.US, "ENGAGING IN %.1fs", remainingSec.coerceAtLeast(0f))
 Column(
  modifier =
   modifier
    .widthIn(min = 320.dp, max = 540.dp)
    .clip(RoundedCornerShape(16.dp))
    .background(Brush.verticalGradient(listOf(Color(0xD8040B18), Color(0xE00A1C34), Color(0xD8040B18))))
    .border(1.5.dp, Color(0xCC00F5D4), RoundedCornerShape(16.dp))
    .padding(horizontal = 20.dp, vertical = 12.dp)
    .testTag("hud_pre_match_objective_splash"),
  horizontalAlignment = Alignment.CenterHorizontally,
  verticalArrangement = Arrangement.spacedBy(6.dp),
 ) {
  Row(
   verticalAlignment = Alignment.CenterVertically,
   horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
   ResonanceCrestIcon(sizeDp = 16.dp)
   Text(
    text = modeTitle.ifBlank { "ACTIVE RIFT" },
    color = Color(0xFFFFD700),
    fontSize = (13.0f * textScale).coerceIn(11.5f, 15.5f).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    letterSpacing = 1.4.sp,
    style = WingTelemetryTextStyle,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
   )
   ResonanceCrestIcon(sizeDp = 16.dp)
  }
  Text(
   text = objectiveLine,
   color = Color.White,
   fontSize = (10.6f * textScale).coerceIn(9.5f, 12.5f).sp,
   fontWeight = FontWeight.ExtraBold,
   fontFamily = FontFamily.Monospace,
   textAlign = TextAlign.Center,
   style = WingTelemetryTextStyle,
   maxLines = 2,
   overflow = TextOverflow.Ellipsis,
  )
  Text(
   text = countdownLabel,
   color = Color(0xFF00F5D4),
   fontSize = (10.0f * textScale).coerceIn(9.0f, 11.8f).sp,
   fontWeight = FontWeight.Black,
   fontFamily = FontFamily.Monospace,
   letterSpacing = 1.0.sp,
   style = WingTelemetryTextStyle,
   maxLines = 1,
  )
  Box(
   modifier =
    Modifier.fillMaxWidth(0.76f)
     .height(3.5.dp)
     .clip(RoundedCornerShape(2.dp))
     .background(Color(0xFF0F1E36)),
  ) {
   Box(
    modifier =
     Modifier.fillMaxWidth(drainFrac)
      .height(3.5.dp)
      .background(Color(0xFF00F5D4), RoundedCornerShape(2.dp)),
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
 rewardLabel: String,
 mostEliminationsLabel: String,
 mostDamageLabel: String,
 topResonanceLabel: String,
 pilotRows: List<MatchEndPilotRow>,
 kudosGivenIds: List<String> = emptyList(),
 kills: Int,
 deaths: Int,
 shipName: String,
 liveResonance: Int,
 remainingSec: Float,
 textScale: Float,
 onSendKudos: (String) -> Unit = {},
 onPlayAgain: () -> Unit,
 onReturnToHub: () -> Unit,
 modifier: Modifier = Modifier,
) {
 val accentColor = if (localWon) Color(0xFFFFD700) else Color(0xFF38BDF8)
 val headerTitle = if (localWon) "VICTORY" else "MATCH CONCLUDED"
 val drainFrac = (remainingSec / 15.0f).coerceIn(0f, 1f)
 var showPilotStats by remember { mutableStateOf(false) }

 Column(
  modifier =
   modifier
    .fillMaxWidth(0.78f)
    .fillMaxHeight(0.78f)
    .clip(RoundedCornerShape(20.dp))
    .background(Brush.verticalGradient(listOf(Color(0xF5040B18), Color(0xF80A1C34), Color(0xF5040B18))))
    .border(2.dp, accentColor.copy(alpha = 0.94f), RoundedCornerShape(20.dp))
    .padding(horizontal = 20.dp, vertical = 14.dp)
    .testTag("hud_match_end_overlay"),
  horizontalAlignment = Alignment.CenterHorizontally,
  verticalArrangement = Arrangement.SpaceBetween,
 ) {
  // Header: Mode + VICTORY / MATCH CONCLUDED + Final Scoreline + Reward/Delta
  Column(
   horizontalAlignment = Alignment.CenterHorizontally,
   verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
   Text(
    text = modeTitle.ifBlank { "RIFT MATCH" },
    color = Color(0xFF94A3B8),
    fontSize = (10.0f * textScale).coerceIn(9.2f, 12.0f).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    letterSpacing = 1.8.sp,
    style = WingTelemetryTextStyle,
    maxLines = 1,
   )
   Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
   ) {
    ResonanceCrestIcon(sizeDp = 20.dp)
    Text(
     text = headerTitle,
     color = accentColor,
     fontSize = (22.0f * textScale).coerceIn(19.0f, 26.0f).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     letterSpacing = 1.4.sp,
     style = WingTelemetryTextStyle,
     maxLines = 1,
    )
    ResonanceCrestIcon(sizeDp = 20.dp)
   }
   Text(
    text = winnerTitle.ifBlank { "MATCH COMPLETE" },
    color = Color.White,
    fontSize = (13.5f * textScale).coerceIn(12.0f, 16.5f).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    style = WingTelemetryTextStyle,
    textAlign = TextAlign.Center,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
   )
   if (scoreSummary.isNotBlank() || rewardLabel.isNotBlank()) {
    val lineText =
     listOf(scoreSummary, rewardLabel).filter { it.isNotBlank() }.joinToString(" • ")
    Text(
     text = lineText,
     color = Color(0xFF00F5D4),
     fontSize = (10.8f * textScale).coerceIn(9.8f, 13.0f).sp,
     fontWeight = FontWeight.Bold,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     textAlign = TextAlign.Center,
     maxLines = 1,
     overflow = TextOverflow.Ellipsis,
    )
   }
  }

  // Standout Callout Pills (MOST ELIMINATIONS, MOST DAMAGE, TOP RESONANCE)
  Row(
   modifier = Modifier.fillMaxWidth(),
   horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
   MatchEndStandoutPill(
    modifier = Modifier.weight(1f),
    kicker = "MOST ELIMINATIONS",
    value = mostEliminationsLabel.ifBlank { "$kills" },
    accent = Color(0xFFFFD700),
    textScale = textScale,
   )
   MatchEndStandoutPill(
    modifier = Modifier.weight(1f),
    kicker = "MOST DAMAGE",
    value = mostDamageLabel.ifBlank { "0" },
    accent = Color(0xFF38BDF8),
    textScale = textScale,
   )
   MatchEndStandoutPill(
    modifier = Modifier.weight(1f),
    kicker = "TOP RESONANCE",
    value = topResonanceLabel.ifBlank { "$liveResonance" },
    accent = Color(0xFF00F5D4),
    textScale = textScale,
   )
  }

  // Center Panel: Toggleable Summary Card vs Scrollable PILOT STATS Breakdown Table
  Column(
   modifier =
    Modifier.fillMaxWidth()
     .weight(1f)
     .padding(vertical = 6.dp)
     .clip(RoundedCornerShape(12.dp))
     .background(Color(0x99061122))
     .border(1.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
     .padding(horizontal = 12.dp, vertical = 8.dp),
   verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
   Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
   ) {
    Text(
     text = if (showPilotStats) "PILOT STATS (${pilotRows.size})" else "YOUR MATCH SUMMARY",
     color = Color(0xFFE0F2FE),
     fontSize = (9.6f * textScale).coerceIn(9.0f, 11.5f).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     style = WingTelemetryTextStyle,
     maxLines = 1,
    )
    Box(
     modifier =
      Modifier.minimumInteractiveComponentSize()
       .heightIn(min = 48.dp)
       .clip(RoundedCornerShape(8.dp))
       .background(if (showPilotStats) Color(0xD90E2B44) else Color(0xCC07182B))
       .border(1.dp, if (showPilotStats) Color(0xFF00F5D4) else Color(0x8838BDF8), RoundedCornerShape(8.dp))
       .clickable { showPilotStats = !showPilotStats }
       .padding(horizontal = 12.dp)
       .testTag("hud_match_end_stats_toggle_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Text(
      text = if (showPilotStats) "HIDE STATS" else "PILOT STATS",
      color = if (showPilotStats) Color(0xFF00F5D4) else Color(0xFFE0F2FE),
      fontSize = (9.6f * textScale).coerceIn(9.0f, 11.5f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
     )
    }
   }

   if (!showPilotStats) {
    Row(
     modifier = Modifier.fillMaxWidth().weight(1f),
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
       text = "HULL",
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
      fontSize = (9.5f * textScale).coerceIn(9.0f, 11.5f).sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      style = WingTelemetryTextStyle,
      textAlign = TextAlign.Center,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.fillMaxWidth(),
     )
    }
   } else {
    // Table Header: PILOT | HULL | K/D | DAMAGE | RESONANCE | KUDOS
    Row(
     modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
     verticalAlignment = Alignment.CenterVertically,
    ) {
     Text(
      text = "PILOT",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).coerceIn(8.8f, 10.5f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      modifier = Modifier.weight(1.35f),
      maxLines = 1,
     )
     Text(
      text = "HULL",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).coerceIn(8.8f, 10.5f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      modifier = Modifier.weight(0.95f),
      maxLines = 1,
     )
     Text(
      text = "K/D",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).coerceIn(8.8f, 10.5f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      textAlign = TextAlign.End,
      modifier = Modifier.weight(0.65f),
      maxLines = 1,
     )
     Text(
      text = "DAMAGE",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).coerceIn(8.8f, 10.5f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      textAlign = TextAlign.End,
      modifier = Modifier.weight(0.85f),
      maxLines = 1,
     )
     Text(
      text = "RESONANCE",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).coerceIn(8.8f, 10.5f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      textAlign = TextAlign.End,
      modifier = Modifier.weight(0.85f),
      maxLines = 1,
     )
     Text(
      text = "KUDOS",
      color = Color(0xFF94A3B8),
      fontSize = (9.0f * textScale).coerceIn(8.8f, 10.5f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(0.95f),
      maxLines = 1,
     )
    }
    Column(
     modifier =
      Modifier.fillMaxWidth()
       .weight(1f)
       .verticalScroll(rememberScrollState())
       .testTag("hud_match_end_pilot_stats_table"),
     verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
     pilotRows.forEach { row ->
      val rowBg = if (row.isLocalPlayer) Color(0x4400F5D4) else Color(0x220F1E36)
      val nameColor = if (row.isLocalPlayer) Color(0xFFFFD700) else Color.White
      val kudosSent = row.pilotId in kudosGivenIds
      Row(
       modifier =
        Modifier.fillMaxWidth()
         .clip(RoundedCornerShape(6.dp))
         .background(rowBg)
         .padding(horizontal = 6.dp, vertical = 2.dp),
       verticalAlignment = Alignment.CenterVertically,
      ) {
       Text(
        text = if (row.syndicateTag.isNotBlank()) "[${row.syndicateTag}] ${row.callsign}" else row.callsign,
        color = nameColor,
        fontSize = (9.2f * textScale).coerceIn(9.0f, 11.0f).sp,
        fontWeight = if (row.isLocalPlayer) FontWeight.Black else FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.weight(1.35f).padding(end = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
       )
       Text(
        text = row.hullName,
        color = Color(0xFF00F5D4),
        fontSize = (9.0f * textScale).coerceIn(8.8f, 10.8f).sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.weight(0.95f).padding(end = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
       )
       Text(
        text = "${row.kills}/${row.deaths}",
        color = Color(0xFFFFD700),
        fontSize = (9.2f * textScale).coerceIn(9.0f, 11.0f).sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(0.65f),
        maxLines = 1,
       )
       Text(
        text = String.format(Locale.US, "%,d", row.damageDealt),
        color = Color(0xFF38BDF8),
        fontSize = (9.2f * textScale).coerceIn(9.0f, 11.0f).sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(0.85f),
        maxLines = 1,
       )
       Text(
        text = String.format(Locale.US, "%,d", row.resonance),
        color = Color(0xFFFFD700),
        fontSize = (9.2f * textScale).coerceIn(9.0f, 11.0f).sp,
        fontWeight = FontWeight.Black,
        fontFamily = FontFamily.Monospace,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(0.85f),
        maxLines = 1,
       )
       Box(
        modifier = Modifier.weight(0.95f),
        contentAlignment = Alignment.Center,
       ) {
        if (row.isLocalPlayer) {
         Text(
          text = "YOU",
          color = Color(0xFF94A3B8),
          fontSize = (9.0f * textScale).coerceIn(8.8f, 10.5f).sp,
          fontWeight = FontWeight.Bold,
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
         )
        } else {
         Box(
          modifier =
           Modifier.defaultMinSize(minWidth = 54.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = !kudosSent) { onSendKudos(row.pilotId) }
            .testTag("hud_match_end_kudos_btn_${row.pilotId}"),
          contentAlignment = Alignment.Center,
         ) {
          Box(
           modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
             .background(if (kudosSent) Color(0x33FFD700) else Color(0x3300F5D4))
             .border(
              width = 1.dp,
              color = if (kudosSent) Color(0xAAFFD700) else Color(0xCC00F5D4),
              shape = RoundedCornerShape(8.dp),
             )
             .padding(horizontal = 8.dp, vertical = 4.dp),
           contentAlignment = Alignment.Center,
          ) {
           Text(
            text = if (kudosSent) "SENT" else "KUDOS",
            color = if (kudosSent) Color(0xFFFFD700) else Color(0xFF00F5D4),
            fontSize = (9.0f * textScale).coerceIn(8.8f, 10.5f).sp,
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
   }
  }

  // Bottom Countdown Bar + PLAY AGAIN / RETURN TO HUB (>= 48dp touch targets)
  Column(
   modifier = Modifier.fillMaxWidth(),
   horizontalAlignment = Alignment.CenterHorizontally,
   verticalArrangement = Arrangement.spacedBy(6.dp),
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
    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
   ) {
    Box(
     modifier =
      Modifier.minimumInteractiveComponentSize()
       .heightIn(min = 48.dp)
       .widthIn(min = 148.dp)
       .clip(RoundedCornerShape(12.dp))
       .background(Color(0xEE0B243B))
       .border(1.4.dp, Color(0xFF00F5D4), RoundedCornerShape(12.dp))
       .clickable { onPlayAgain() }
       .padding(horizontal = 20.dp, vertical = 10.dp)
       .testTag("hud_match_end_play_again_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Text(
      text = "PLAY AGAIN",
      color = Color(0xFF00F5D4),
      fontSize = (12.0f * textScale).coerceIn(11.0f, 14.0f).sp,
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
       .widthIn(min = 148.dp)
       .clip(RoundedCornerShape(12.dp))
       .background(Color(0xEE0A192F))
       .border(1.4.dp, accentColor, RoundedCornerShape(12.dp))
       .clickable { onReturnToHub() }
       .padding(horizontal = 20.dp, vertical = 10.dp)
       .testTag("hud_match_end_hub_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Text(
      text = "RETURN TO HUB",
      color = accentColor,
      fontSize = (12.0f * textScale).coerceIn(11.0f, 14.0f).sp,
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

@Composable
private fun MatchEndStandoutPill(
 kicker: String,
 value: String,
 accent: Color,
 textScale: Float,
 modifier: Modifier = Modifier,
) {
 Column(
  modifier =
   modifier
    .clip(RoundedCornerShape(10.dp))
    .background(Color(0xB3071526))
    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
    .padding(horizontal = 8.dp, vertical = 5.dp),
  horizontalAlignment = Alignment.CenterHorizontally,
  verticalArrangement = Arrangement.spacedBy(2.dp),
 ) {
  Text(
   text = kicker,
   color = Color(0xFF94A3B8),
   fontSize = (8.2f * textScale).coerceIn(8.0f, 9.6f).sp,
   fontWeight = FontWeight.Black,
   fontFamily = FontFamily.Monospace,
   maxLines = 1,
   overflow = TextOverflow.Ellipsis,
  )
  Text(
   text = value,
   color = accent,
   fontSize = (10.0f * textScale).coerceIn(9.2f, 12.0f).sp,
   fontWeight = FontWeight.Black,
   fontFamily = FontFamily.Monospace,
   maxLines = 1,
   overflow = TextOverflow.Ellipsis,
  )
 }
}

private val QUICK_SHIP_HULL_IDS = listOf(1, 4, 5, 6, 7, 8, 9, 10)

internal data class CornerRadarLayoutSpec(
 val outerR: Float,
 val cx: Float,
 val cy: Float,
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
 val playfieldR = (outerR - 2.6f * safeDensity).coerceAtLeast(16f)
 val edgePad = 2.6f * safeDensity
 val innerLimitR = (playfieldR - 2.2f * safeDensity).coerceAtLeast(16f)
 val arenaProjR = ((innerLimitR + sqrt2 * (cx - edgePad)) / (1f + sqrt2)).coerceAtLeast(14f)
 val arenaCx = edgePad + arenaProjR
 val arenaCy = edgePad + arenaProjR
 val maxBlipR = (arenaProjR - 2.2f * safeDensity).coerceAtLeast(8f)
 return CornerRadarLayoutSpec(
  outerR = outerR,
  cx = cx,
  cy = cy,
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

internal const val CORNER_RADAR_FULL_DIAMETER_DP = 216f
internal const val CORNER_RADAR_REST_OFFSET_DP = -78f
internal const val CORNER_RADAR_EXPANDED_OFFSET_DP = 10f

internal fun computeCornerRadarSlideOffsetDp(slideProgress: Float): Offset {
 val p = slideProgress.coerceIn(0f, 1f)
 val d = CORNER_RADAR_REST_OFFSET_DP + (CORNER_RADAR_EXPANDED_OFFSET_DP - CORNER_RADAR_REST_OFFSET_DP) * p
 return Offset(d, d)
}

private class CornerRadarRenderCache {
 var lastW: Float = -1f
 var lastH: Float = -1f
 var lastDensity: Float = -1f
 var cx: Float = 108f
 var cy: Float = 108f
 var outerR: Float = 106f
 var arenaProjR: Float = 100f
 var maxBlipR: Float = 96f
 val circleClipPath: Path = Path()
 val shipTriPath: Path = Path()
 var ringStroke: Stroke = Stroke(width = 1f)
 var arenaStroke: Stroke = Stroke(width = 1.25f)
 var safeZoneStroke: Stroke = Stroke(width = 1.15f)
 var anomStroke: Stroke = Stroke(width = 1.05f)
 var objStroke: Stroke = Stroke(width = 1.4f)
 var capacitorStroke: Stroke = Stroke(width = 1.4f)
 var coreStroke: Stroke = Stroke(width = 1.0f)
 var haloStroke: Stroke = Stroke(width = 1.45f)
 var pingStroke: Stroke = Stroke(width = 1.15f)
 var humanStroke: Stroke = Stroke(width = 1.0f)
 var bezelStroke: Stroke = Stroke(width = 1.75f)
 var innerRimStroke: Stroke = Stroke(width = 0.9f)

 fun syncIfNeeded(w: Float, h: Float, density: Float) {
  if (w == lastW && h == lastH && density == lastDensity) return
  lastW = w
  lastH = h
  lastDensity = density
  val safeDensity = density.coerceAtLeast(0.5f)
  cx = w * 0.5f
  cy = h * 0.5f
  outerR = (min(w, h) * 0.5f - 1.2f * safeDensity).coerceAtLeast(24f)
  arenaProjR = (outerR - 3.6f * safeDensity).coerceAtLeast(18f)
  maxBlipR = (arenaProjR - 3.0f * safeDensity).coerceAtLeast(10f)

  circleClipPath.reset()
  circleClipPath.addOval(Rect(cx - outerR, cy - outerR, cx + outerR, cy + outerR))

  ringStroke = Stroke(width = 0.9f * safeDensity)
  arenaStroke = Stroke(width = 1.25f * safeDensity)
  safeZoneStroke = Stroke(width = 1.15f * safeDensity)
  anomStroke = Stroke(width = 1.05f * safeDensity)
  objStroke = Stroke(width = 1.4f * safeDensity)
  capacitorStroke = Stroke(width = 1.4f * safeDensity)
  coreStroke = Stroke(width = 1.0f * safeDensity)
  haloStroke = Stroke(width = 1.45f * safeDensity)
  pingStroke = Stroke(width = 1.15f * safeDensity)
  humanStroke = Stroke(width = 1.0f * safeDensity)
  bezelStroke = Stroke(width = 1.75f * safeDensity)
  innerRimStroke = Stroke(width = 0.9f * safeDensity)
 }
}

@Composable
private fun InRiftHubPopupOverlay(
 engine: RiftGameEngine,
 textScale: Float,
 onDismiss: () -> Unit,
 onLeaveToHub: () -> Unit,
) {
 val context = LocalContext.current
 val leavePenalty = engine.computeEarlyLeaveResonancePenalty()
 var musicEnabledState by remember { mutableStateOf(engine.sfx.musicEnabled) }
 val zoomPercent = (RiftCalibrationState.cameraZoomScale * 100f).roundToInt()

 Box(
  modifier =
   Modifier.fillMaxSize()
    .zIndex(60f)
    .background(Color(0xA8020612))
    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() }
    .testTag("hud_in_rift_hub_popup_backdrop"),
  contentAlignment = Alignment.Center,
 ) {
  Column(
   modifier =
    Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
     .widthIn(min = 312.dp, max = 404.dp)
     .clip(RoundedCornerShape(16.dp))
     .background(Color(0xF5050D1C))
     .border(1.3.dp, Color(0xCC00F5D4), RoundedCornerShape(16.dp))
     .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
     .verticalScroll(rememberScrollState())
     .padding(horizontal = 14.dp, vertical = 12.dp)
     .testTag("hud_in_rift_hub_popup"),
   verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
   // Header row: Exact NexusMergedBrandEmblem Crest + title + CLOSE button (>= 48dp touch target)
   Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
   ) {
    Row(
     verticalAlignment = Alignment.CenterVertically,
     horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
     NexusMergedBrandEmblem(modifier = Modifier.size(34.dp))
     Column {
      Text(
       text = "RIFT HUB",
       color = Color(0xFFFFD700),
       fontSize = (12.2f * textScale).coerceIn(11f, 14f).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
       maxLines = 1,
      )
      Text(
       text = "IN-RIFT CONTROLS",
       color = Color(0xFF38BDF8),
       fontSize = (8.6f * textScale).coerceIn(8f, 10f).sp,
       fontWeight = FontWeight.Bold,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
       maxLines = 1,
      )
     }
    }
    Box(
     modifier =
      Modifier.minimumInteractiveComponentSize()
       .heightIn(min = 48.dp)
       .clip(RoundedCornerShape(10.dp))
       .background(Color(0xD90A1C30))
       .border(1.dp, Color(0x9938BDF8), RoundedCornerShape(10.dp))
       .clickable { onDismiss() }
       .padding(horizontal = 14.dp)
       .testTag("hud_popup_close_btn"),
     contentAlignment = Alignment.Center,
    ) {
     Text(
      text = "CLOSE",
      color = Color(0xFFE2E8F0),
      fontSize = (10.2f * textScale).coerceIn(9.5f, 12f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
     )
    }
   }

   // Top Action: LEAVE RIFT Button with dynamic conditional Live Resonance warning & true exit
   val hasLeavePenalty = leavePenalty > 0
   val leaveLabel =
    if (hasLeavePenalty) "LEAVE RIFT (-$leavePenalty LIVE RESONANCE)"
    else "LEAVE RIFT (NO PENALTY)"
   val leaveSubline =
    if (hasLeavePenalty) "EARLY TEAM ABANDONMENT PENALTY APPLIES"
    else "SOLO / FFA / PRACTICE EXIT — 0 RESONANCE PENALTY"
   Column(
    modifier =
     Modifier.fillMaxWidth()
      .minimumInteractiveComponentSize()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(if (hasLeavePenalty) Color(0xEB3B0B14) else Color(0xE00B243B))
      .border(
       width = 1.4.dp,
       color = if (hasLeavePenalty) Color(0xFFF59E0B) else Color(0xFF00F5D4),
       shape = RoundedCornerShape(12.dp),
      )
      .clickable {
       onDismiss()
       onLeaveToHub()
      }
      .padding(horizontal = 12.dp, vertical = 9.dp)
      .testTag("hud_popup_leave_rift_btn"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
   ) {
    Text(
     text = leaveLabel,
     color = if (hasLeavePenalty) Color(0xFFFEF08A) else Color(0xFF00F5D4),
     fontSize = (10.8f * textScale).coerceIn(10f, 12.8f).sp,
     fontWeight = FontWeight.Black,
     fontFamily = FontFamily.Monospace,
     textAlign = TextAlign.Center,
     maxLines = 1,
     overflow = TextOverflow.Ellipsis,
    )
    Text(
     text = leaveSubline,
     color = if (hasLeavePenalty) Color(0xFFFCA5A5) else Color(0xFF94A3B8),
     fontSize = (8.4f * textScale).coerceIn(8.0f, 10.0f).sp,
     fontWeight = FontWeight.Bold,
     fontFamily = FontFamily.Monospace,
     textAlign = TextAlign.Center,
     maxLines = 1,
     overflow = TextOverflow.Ellipsis,
    )
   }

   Box(
    modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0x4438BDF8)),
   )

   // Playfield Scale quick step (- / +) with live % readout
   Row(
    modifier =
     Modifier.fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(Color(0xBF081728))
      .border(0.9.dp, Color(0x5538BDF8), RoundedCornerShape(10.dp))
      .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
   ) {
    Column(modifier = Modifier.weight(1f)) {
     Text(
      text = "PLAYFIELD SCALE",
      color = Color(0xFFE2E8F0),
      fontSize = (10.0f * textScale).coerceIn(9.2f, 11.5f).sp,
      fontWeight = FontWeight.ExtraBold,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
     )
     Text(
      text = "$zoomPercent%",
      color = Color(0xFF00F5D4),
      fontSize = (9.4f * textScale).coerceIn(8.8f, 11f).sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Monospace,
      modifier = Modifier.testTag("hud_popup_zoom_readout"),
      maxLines = 1,
     )
    }
    Row(
     verticalAlignment = Alignment.CenterVertically,
     horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
     Box(
      modifier =
       Modifier.minimumInteractiveComponentSize()
        .size(48.dp)
        .clip(RoundedCornerShape(9.dp))
        .background(Color(0xE00C2238))
        .border(1.dp, Color(0x9938BDF8), RoundedCornerShape(9.dp))
        .clickable {
         val stepped = (((RiftCalibrationState.cameraZoomScale - 0.10f) * 10f).roundToInt() / 10f).coerceIn(0.50f, 2.00f)
         RiftCalibrationState.cameraZoomScale = stepped
         RiftCalibrationState.savePersistedLayout(context)
        }
        .testTag("hud_popup_zoom_minus"),
      contentAlignment = Alignment.Center,
     ) {
      Text(
       text = "-",
       color = Color(0xFFFFD700),
       fontSize = 16.sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
      )
     }
     Box(
      modifier =
       Modifier.minimumInteractiveComponentSize()
        .size(48.dp)
        .clip(RoundedCornerShape(9.dp))
        .background(Color(0xE00C2238))
        .border(1.dp, Color(0x9938BDF8), RoundedCornerShape(9.dp))
        .clickable {
         val stepped = (((RiftCalibrationState.cameraZoomScale + 0.10f) * 10f).roundToInt() / 10f).coerceIn(0.50f, 2.00f)
         RiftCalibrationState.cameraZoomScale = stepped
         RiftCalibrationState.savePersistedLayout(context)
        }
        .testTag("hud_popup_zoom_plus"),
      contentAlignment = Alignment.Center,
     ) {
      Text(
       text = "+",
       color = Color(0xFF00F5D4),
       fontSize = 16.sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
      )
     }
    }
   }

   InRiftQuickSettingToggleRow(
    label = "SHIP FLUX RING",
    enabled = RiftCalibrationState.showShipFluxRing,
    textScale = textScale,
    tag = "hud_popup_toggle_ship_flux_ring",
    onToggle = {
     RiftCalibrationState.showShipFluxRing = !RiftCalibrationState.showShipFluxRing
     RiftCalibrationState.savePersistedLayout(context)
    },
   )

   InRiftQuickSettingToggleRow(
    label = "SCREEN EDGE FLUX GLOW",
    enabled = RiftCalibrationState.showScreenEdgeFluxGlow,
    textScale = textScale,
    tag = "hud_popup_toggle_edge_flux_glow",
    onToggle = {
     RiftCalibrationState.showScreenEdgeFluxGlow = !RiftCalibrationState.showScreenEdgeFluxGlow
     RiftCalibrationState.savePersistedLayout(context)
    },
   )

   InRiftQuickSettingToggleRow(
    label = "BOTTOM FLUX BAR",
    enabled = RiftCalibrationState.showBottomFluxBar,
    textScale = textScale,
    tag = "hud_popup_toggle_bottom_flux_bar",
    onToggle = {
     RiftCalibrationState.showBottomFluxBar = !RiftCalibrationState.showBottomFluxBar
     RiftCalibrationState.savePersistedLayout(context)
    },
   )

   InRiftQuickSettingToggleRow(
    label = "MINIMAP",
    enabled = !RiftCalibrationState.minimapHidden,
    textScale = textScale,
    tag = "hud_popup_toggle_minimap",
    onToggle = {
     RiftCalibrationState.minimapHidden = !RiftCalibrationState.minimapHidden
     RiftCalibrationState.savePersistedLayout(context)
    },
   )

   InRiftQuickSettingToggleRow(
    label = "MUSIC",
    enabled = musicEnabledState,
    textScale = textScale,
    tag = "hud_popup_toggle_music",
    onToggle = {
     val next = !musicEnabledState
     musicEnabledState = next
     engine.sfx.setMusicEnabled(next)
     val prefs = engine.localPrefs ?: com.example.data.LocalPilotPrefs(context).also { engine.localPrefs = it }
     prefs.setMusicEnabled(next)
    },
   )
  }
 }
}

@Composable
private fun InRiftQuickSettingToggleRow(
 label: String,
 enabled: Boolean,
 textScale: Float,
 tag: String,
 onToggle: () -> Unit,
) {
 Row(
  modifier =
   Modifier.fillMaxWidth()
    .minimumInteractiveComponentSize()
    .heightIn(min = 48.dp)
    .clip(RoundedCornerShape(10.dp))
    .background(if (enabled) Color(0xCC0A2238) else Color(0xBF081422))
    .border(
     width = 1.dp,
     color = if (enabled) Color(0xAA00F5D4) else Color(0x5538BDF8),
     shape = RoundedCornerShape(10.dp),
    )
    .clickable { onToggle() }
    .padding(horizontal = 12.dp, vertical = 8.dp)
    .testTag(tag),
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.SpaceBetween,
 ) {
  Text(
   text = label,
   color = Color(0xFFE2E8F0),
   fontSize = (10.0f * textScale).coerceIn(9.2f, 11.5f).sp,
   fontWeight = FontWeight.ExtraBold,
   fontFamily = FontFamily.Monospace,
   maxLines = 1,
   overflow = TextOverflow.Ellipsis,
   modifier = Modifier.weight(1f),
  )
  Box(
   modifier =
    Modifier.clip(RoundedCornerShape(8.dp))
     .background(if (enabled) Color(0xD905332E) else Color(0xCC1E293B))
     .border(
      width = 1.dp,
      color = if (enabled) Color(0xFF00F5D4) else Color(0x7794A3B8),
      shape = RoundedCornerShape(8.dp),
     )
     .padding(horizontal = 10.dp, vertical = 4.dp),
   contentAlignment = Alignment.Center,
  ) {
   Text(
    text = if (enabled) "ON" else "OFF",
    color = if (enabled) Color(0xFF00F5D4) else Color(0xFF94A3B8),
    fontSize = (9.6f * textScale).coerceIn(9f, 11f).sp,
    fontWeight = FontWeight.Black,
    fontFamily = FontFamily.Monospace,
    maxLines = 1,
   )
  }
 }
}

internal const val FLOATING_MINIMAP_DIAMETER_DP = 106f

@Composable
private fun FloatingBottomCenterMinimap(
 engine: RiftGameEngine,
 frameTick: Int,
 modifier: Modifier = Modifier,
) {
 if (frameTick == Int.MIN_VALUE) return
 val context = LocalContext.current
 val radarCache = remember { CornerRadarRenderCache() }
 val minimapOffset = RiftCalibrationState.floatingMinimapOffset

 Box(
  modifier =
   modifier
    .offset { IntOffset(minimapOffset.x.roundToInt(), minimapOffset.y.roundToInt()) }
    .size(FLOATING_MINIMAP_DIAMETER_DP.dp)
    .clip(CircleShape)
    .pointerInput(Unit) {
     detectDragGestures(
      onDrag = { change, dragAmount ->
       change.consume()
       val cur = RiftCalibrationState.floatingMinimapOffset
       RiftCalibrationState.floatingMinimapOffset = Offset(cur.x + dragAmount.x, cur.y + dragAmount.y)
      },
      onDragEnd = { RiftCalibrationState.savePersistedLayout(context) },
      onDragCancel = { RiftCalibrationState.savePersistedLayout(context) },
     )
    }
    .semantics { contentDescription = "Floating Draggable Tactical Minimap" }
    .testTag("hud_floating_bottom_minimap"),
 ) {
  Canvas(modifier = Modifier.fillMaxSize()) {
   if (frameTick == Int.MIN_VALUE) return@Canvas
   radarCache.syncIfNeeded(size.width, size.height, density)
   val arenaCx = radarCache.cx
   val arenaCy = radarCache.cy
   val outerR = radarCache.outerR
   val arenaProjR = radarCache.arenaProjR
   val maxBlipR = radarCache.maxBlipR
   val arenaCenterPt = Offset(arenaCx, arenaCy)

   drawCircle(
    color = Color(0xE0040C18),
    radius = outerR,
    center = arenaCenterPt,
   )

   val p = engine.localPlayer
   val radarTick = frameTick and 0x7FFF
   val pulsePhase = (radarTick * 0.025f) % 1.0f
   val goldPulse = 0.5f + 0.5f * sin(radarTick * 0.29f)
   val arenaCenterX = engine.arenaCenterX
   val arenaCenterY = engine.arenaCenterY
   val radarScale = arenaProjR / engine.arenaRadius.coerceAtLeast(1000f)

   clipPath(radarCache.circleClipPath) {
    drawCircle(Color(0x3D0A2540), arenaProjR, arenaCenterPt)
    drawCircle(Color(0x3638BDF8), arenaProjR * 0.36f, arenaCenterPt, style = radarCache.ringStroke)
    drawCircle(Color(0x2E38BDF8), arenaProjR * 0.68f, arenaCenterPt, style = radarCache.ringStroke)
    val crossW = 0.75f * density
    drawLine(Color(0x2838BDF8), Offset(arenaCx - arenaProjR, arenaCy), Offset(arenaCx + arenaProjR, arenaCy), crossW)
    drawLine(Color(0x2838BDF8), Offset(arenaCx, arenaCy - arenaProjR), Offset(arenaCx, arenaCy + arenaProjR), crossW)
    drawCircle(Color(0xB838BDF8), arenaProjR, arenaCenterPt, style = radarCache.arenaStroke)

    if (engine.hasActiveSafeZone()) {
     val szPt = projectToCornerRadar(arenaCenterX, arenaCenterY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
     val szR = ((engine.safeZone.width() * 0.5f) * RiftCalibrationState.safeZoneScale * radarScale).coerceAtLeast(3.0f)
     drawCircle(Color(0x3600F5D4), szR, szPt)
     drawCircle(Color(0xCC00F5D4), szR, szPt, style = radarCache.safeZoneStroke)
    }

    val anomaliesList = engine.anomalies
    for (aIdx in 0 until anomaliesList.size) {
     val anom = anomaliesList[aIdx]
     val anomPt = projectToCornerRadar(anom.x, anom.y, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
     val anomR = (anom.physicalRadius * radarScale).coerceIn(2.2f, 7.2f)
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
     drawCircle(anomCol.copy(alpha = 0.30f), anomR, anomPt)
     drawCircle(anomCol.copy(alpha = 0.88f), anomR, anomPt, style = radarCache.anomStroke)
    }

    if (engine.isStasisBreachRulesActive()) {
     drawCircle(Color(0xFF38BDF8), 3.4f, projectToCornerRadar(engine.westBrigReactorX, engine.westBrigReactorY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
     drawCircle(Color(0xFFF43F5E), 3.4f, projectToCornerRadar(engine.eastBrigReactorX, engine.eastBrigReactorY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
    } else if (engine.isRiftControlRulesActive()) {
     val aCol = when (engine.riftAlphaLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
     val cCol = when (engine.riftCenterLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFFFACC15) }
     val oCol = when (engine.riftOmegaLockedBy) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
     drawCircle(aCol, 3.6f, projectToCornerRadar(engine.riftAlphaX, engine.riftAlphaY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
     drawCircle(cCol, 4.0f, projectToCornerRadar(engine.riftCenterX, engine.riftCenterY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
     drawCircle(oCol, 3.6f, projectToCornerRadar(engine.riftOmegaX, engine.riftOmegaY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.objStroke)
    } else if (engine.isFractureRulesActive()) {
     val centerCol = when (engine.fractureHolderFreq) { 0 -> Color(0xFF00F5D4); 1 -> Color(0xFFF43F5E); else -> Color(0xFF38BDF8) }
     val centerR = (engine.fractureCenterRadius * radarScale).coerceAtLeast(4.2f)
     drawCircle(centerCol.copy(alpha = 0.28f), centerR, arenaCenterPt)
     drawCircle(centerCol, centerR, arenaCenterPt, style = radarCache.objStroke)
     drawCircle(Color(0xFF00F5D4), 3.6f, projectToCornerRadar(engine.fractureWestCapacitorX, engine.fractureWestCapacitorY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.capacitorStroke)
     drawCircle(Color(0xFFF43F5E), 3.6f, projectToCornerRadar(engine.fractureEastCapacitorX, engine.fractureEastCapacitorY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR), style = radarCache.capacitorStroke)
    } else if (engine.isRiftIgnitionRulesActive()) {
     val pivPt = projectToCornerRadar(engine.ignitionPivotX, engine.ignitionPivotY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
     drawCircle(Color(0xFF00F5D4), 3.6f, pivPt, style = radarCache.objStroke)
     val corePt = projectToCornerRadar(engine.ignitionCoreX, engine.ignitionCoreY, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
     drawCircle(Color(0xFFFFD700), 3.2f, corePt)
     drawCircle(Color.White, 3.2f, corePt, style = radarCache.coreStroke)
    }

    if (engine.isFluxCoreRulesActive() && engine.fluxCoreCarrierEntityId.isEmpty()) {
     val orbPt = projectToCornerRadar(engine.fluxCoreOrb.x, engine.fluxCoreOrb.y, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
     drawCircle(Color(0xFFFFD700), 3.4f, orbPt)
     drawCircle(Color.White, 3.4f, orbPt, style = radarCache.coreStroke)
    }

    val liveSpectateId = RiftCalibrationState.activeLiveSpectateShipId
    val shipsList = engine.ships
    val useShipList = shipsList.isNotEmpty()
    val shipCount = if (useShipList) shipsList.size else 1
    for (i in 0 until shipCount) {
     val s = if (useShipList) shipsList[i] else p
     if (s.respawnTimer > 0f) continue
     val isFriendly = engine.areAllied(p, s)
     val isBallCarrier =
      engine.hasJoinedMatch &&
       engine.isFluxCoreRulesActive() &&
       (s.id == engine.fluxCoreCarrierEntityId || (engine.fluxCoreOrb.carrierShipId != -1 && s.shipId == engine.fluxCoreOrb.carrierShipId))
     if (s.isCloaked && !isFriendly && !s.isLocalPlayer && !isBallCarrier) continue

     val pt = projectToCornerRadar(s.x, s.y, arenaCenterX, arenaCenterY, arenaCx, arenaCy, radarScale, maxBlipR)
     if (isBallCarrier) {
      val haloR = 4.4f + 3.0f * goldPulse
      drawCircle(Color(0xFFFACC15).copy(alpha = (0.90f - 0.45f * goldPulse).coerceIn(0.28f, 0.94f)), haloR, pt, style = radarCache.haloStroke)
      drawCircle(Color(0xFFFFD700), 3.8f, pt)
      continue
     }
     if (!engine.isFluxCoreRulesActive() && s.bounty >= RiftGameEngine.HVT_BOUNTY_THRESHOLD) {
      val pingR = 2.8f + pulsePhase * 4.4f
      drawCircle(Color(0xFFFFD700).copy(alpha = (1f - pulsePhase).coerceIn(0.24f, 0.88f)), pingR, pt, style = radarCache.pingStroke)
     }
     if (s.isLocalPlayer) {
      val r = 4.2f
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
       isFriendly -> Color(0xFF38BDF8)
       else -> Color(0xFFEF4444)
      }
      val dotRadius = when {
       isSpectatedTarget -> 3.2f
       s.isHuman -> 2.7f
       else -> 2.2f
      }
      drawCircle(dotFill, dotRadius, pt)
      if (s.isHuman || isSpectatedTarget) {
       drawCircle(Color.White, dotRadius, pt, style = radarCache.humanStroke)
      }
     }
    }
   }

   drawCircle(
    color = Color(0xCC38BDF8),
    radius = outerR,
    center = arenaCenterPt,
    style = radarCache.bezelStroke,
   )
   drawCircle(
    color = Color(0x4400F5D4),
    radius = (outerR - 1.8f * density).coerceAtLeast(10f),
    center = arenaCenterPt,
    style = radarCache.innerRimStroke,
   )
  }
 }
}

@Composable
private fun TopLeftHubShipResonanceCluster(
 engine: RiftGameEngine,
 activeShipId: Int,
 activeTrimStyle: Int,
 visualRev: Int,
 frameTick: Int,
 textScale: Float,
 canQuickChangeShip: Boolean,
 isQuickShipBarOpen: Boolean,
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

 Row(
  modifier = modifier.testTag("hud_top_left_hull_pill"),
  verticalAlignment = Alignment.Top,
  horizontalArrangement = Arrangement.spacedBy(8.dp),
 ) {
  // Left Column: Top-left Hub button (NexusMergedBrandEmblem, >= 48dp) + Live Resonance & Overall K/D directly beneath
  Column(
   horizontalAlignment = Alignment.Start,
   verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
   Box(
    modifier =
     Modifier.minimumInteractiveComponentSize()
      .size(width = 52.dp, height = 48.dp)
      .clickable { onOpenHub() }
      .semantics { contentDescription = "Open Rift Hub Controls" }
      .testTag("hud_top_hub_btn"),
    contentAlignment = Alignment.Center,
   ) {
    NexusMergedBrandEmblem(modifier = Modifier.size(46.dp))
   }

   Row(
    modifier =
     Modifier.clip(RoundedCornerShape(10.dp))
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
  }

  // Right Column: Change Ship button (>= 48dp) immediately right of Hub + Ship Resonance & Ship K/D directly beneath
  Column(
   horizontalAlignment = Alignment.Start,
   verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
   if (canQuickChangeShip) {
    Box(
     modifier =
      Modifier.minimumInteractiveComponentSize()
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
      Modifier.heightIn(min = 48.dp),
     contentAlignment = Alignment.CenterStart,
    ) {
     Box(
      modifier =
       Modifier.clip(RoundedCornerShape(10.dp))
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
   }

   Row(
    modifier =
     Modifier.clip(RoundedCornerShape(10.dp))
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

internal const val SQUADRON_STACK_WIDTH_DP = 118f
internal const val SQUADRON_STACK_TOP_DP = 148f
internal const val SQUADRON_STACK_MAX_HEIGHT_DP = 176f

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
    .width(SQUADRON_STACK_WIDTH_DP.dp)
    .heightIn(max = SQUADRON_STACK_MAX_HEIGHT_DP.dp)
    .testTag("hud_squadron_flux_stack"),
  verticalArrangement = Arrangement.spacedBy(3.dp),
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
       fontSize = (7.0f * textScale).sp,
       fontWeight = FontWeight.Black,
       fontFamily = FontFamily.Monospace,
       style = WingTelemetryTextStyle,
       maxLines = 1,
       softWrap = false,
       overflow = TextOverflow.Ellipsis,
      )
     }
    }
   }
  }

  if (alliedTeammates.isNotEmpty()) {
   Column(
    modifier =
     Modifier.fillMaxWidth()
      .weight(1f, fill = false)
      .heightIn(max = SQUADRON_STACK_MAX_HEIGHT_DP.dp)
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(3.dp),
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
        .padding(horizontal = 6.dp, vertical = 3.dp)
        .testTag("hud_squadron_flux_pill_${ally.id}"),
      verticalArrangement = Arrangement.spacedBy(2.dp),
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
 multiShotActive: Boolean,
 hasBounce: Boolean,
 speedStacks: Int,
 aegisStacks: Int,
 magnetStacks: Int,
 thrustStacks: Int,
 turnStacks: Int,
 maxFluxStacks: Int,
 rechargeStacks: Int,
 isEmpLocked: Boolean,
 textScale: Float,
 uiUnlocked: Boolean,
 buffRec: VisualElementRecipe = RiftVisualForgeState.getRecipe(ForgeElementTarget.HUD_BUFF_STRIP),
) {
 // Collect ONLY static/persistent ship buffs & enhancers (strictly omitting ephemeral attack abilities and Surge)
 val slots =
  remember(
   multiShotActive,
   hasBounce,
   speedStacks,
   aegisStacks,
   magnetStacks,
   thrustStacks,
   turnStacks,
   maxFluxStacks,
   rechargeStacks,
   isEmpLocked,
  ) {
   buildList {
    if (multiShotActive) {
     add(PermanentUpgradeSlot(10, "MULTI", "", true, Color(0xFFFACC15)))
    }
    if (hasBounce) {
     add(PermanentUpgradeSlot(9, "BOUNCE", "+1", true, Color(0xFFA855F7)))
    }
    if (speedStacks > 0) {
     add(PermanentUpgradeSlot(-10, "OVERCLOCK", "x$speedStacks", true, Color(0xFF38BDF8)))
    }
    if (aegisStacks > 0) {
     add(PermanentUpgradeSlot(19, "AEGIS", "x$aegisStacks", true, Color(0xFFFACC15)))
    }
    if (magnetStacks > 0) {
     add(PermanentUpgradeSlot(18, "MAGNET", "x$magnetStacks", true, Color(0xFF38BDF8)))
    }
    if (thrustStacks > 0) {
     add(PermanentUpgradeSlot(-11, "THRUST", "x$thrustStacks", true, Color(0xFFF59E0B)))
    }
    if (turnStacks > 0) {
     add(PermanentUpgradeSlot(-13, "AGILITY", "x$turnStacks", true, Color(0xFFEC4899)))
    }
    if (maxFluxStacks > 0) {
     add(PermanentUpgradeSlot(-14, "MAX FLUX", "x$maxFluxStacks", true, Color(0xFF00F5D4)))
    }
    if (rechargeStacks > 0) {
     add(PermanentUpgradeSlot(-12, "RECHARGE", "x$rechargeStacks", true, Color(0xFF10B981)))
    }
    if (isEmpLocked) {
     val empIcon = RiftCodex.BUFF_REGISTRY["EMP_PULSE"]?.buffTypeIndex ?: 11
     add(PermanentUpgradeSlot(empIcon, "EMP LOCK", "", true, Color(0xFFC084FC)))
    }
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
  Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
   if (slot.iconType == -14) {
    FluxEmblem(sizeDp = 14.dp)
   } else {
    Image(
     bitmap = bmp,
     contentDescription = slot.label,
     filterQuality = FilterQuality.High,
     contentScale = ContentScale.Fit,
     modifier = Modifier.size(16.dp),
    )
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
 val barTick = frameTick and 0x7FFF
 val isCritical = isIdleDraining || fluxPct < 0.20f
 val critPulse =
  if (isCritical) 0.48f + 0.52f * (0.5f + 0.5f * sin(barTick * 0.58f))
  else 1.0f
 val rechargePulse =
  if (isEmpLocked || isUnderFire || isFiring) {
   0.46f + 0.54f * (0.5f + 0.5f * sin(barTick * 0.44f))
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

```

### FILE: app/src/main/java/com/example/ui/RiftShardsStoreModal.kt
```
package com.example.ui

/**
 * Retired in BUILD #144.
 * Live Rift Shard Store, Ship Skin Cosmetics, Frame B Unlock, and Resonance Conduit Decks
 * now run inside OrbitalHubSpatialStage via RiftHubCardsAndStoreBays.kt and RiftLiveSubBays.kt.
 */

```

### FILE: app/src/main/java/com/example/ui/RiftViewModel.kt
```
package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudCustomGameRoom
import com.example.data.CloudSyncHealth
import com.example.data.CloudSyndicateMeta
import com.example.data.FriendPilotEntry
import com.example.data.LeaderboardEntry
import com.example.data.LivePilotState
import com.example.data.LocalPilotPrefs
import com.example.data.PilotDossier
import com.example.data.RiftRepository
import com.example.data.SectorBugReport
import com.example.data.SectorCombatEvent
import com.example.data.SectorInstanceState
import com.example.data.SyndicateChatMessage
import com.example.data.SyndicateInfo
import com.example.data.UgcModeration
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

private fun <T> Flow<T>.retryWithExponentialBackoff(tagLabel: String): Flow<T> =
  this.retryWhen { cause, attempt ->
    if (cause is CancellationException) {
      false
    } else {
      val backoffMs = minOf(8_000L, 900L * (1L shl attempt.coerceAtMost(3L).toInt()))
      Log.w("RiftViewModel", "Retrying $tagLabel stream in ${backoffMs}ms after transient error: ${cause.message}")
      delay(backoffMs)
      true
    }
  }

@OptIn(ExperimentalCoroutinesApi::class)
class RiftViewModel(
  private val repository: RiftRepository,
  val currentUserId: String,
  val initialCallsign: String,
  val isGoogleAuthenticated: Boolean = Firebase.auth.currentUser != null,
) : ViewModel() {

  private val _activeSectorId = MutableStateFlow("NEXUS_LOBBY")
  val activeSectorId: StateFlow<String> = _activeSectorId.asStateFlow()

  private val _globalDirectoryActive = MutableStateFlow(true)
  private val _hubMetaStreamsActive = MutableStateFlow(true)

  @Volatile private var lastKnownLeaderboard: List<LeaderboardEntry> = emptyList()
  @Volatile private var lastKnownSyndicates: List<SyndicateInfo> = emptyList()
  @Volatile private var lastKnownSectorComms: List<SyndicateChatMessage> = emptyList()
  @Volatile private var lastKnownPublicCustomGames: List<CloudCustomGameRoom> = emptyList()
  private val _deletedCustomRoomIds = MutableStateFlow<Set<String>>(emptySet())

  fun setGlobalDirectoryActive(active: Boolean) {
    if (_globalDirectoryActive.value != active) {
      _globalDirectoryActive.value = active
    }
  }

  fun setHubMetaStreamsActive(active: Boolean) {
    if (_hubMetaStreamsActive.value != active) {
      _hubMetaStreamsActive.value = active
    }
  }

  fun setActiveSector(sectorId: String) {
    val cleanSector = repository.sanitizeSectorMode(sectorId.ifBlank { "NEXUS_LOBBY" })
    if (_activeSectorId.value != cleanSector) {
      _activeSectorId.value = cleanSector
    }
  }

  val cloudSyncHealth: StateFlow<CloudSyncHealth> = repository.cloudSyncHealth

  private val cloudReadyFlow: StateFlow<Boolean> =
    callbackFlow {
        val auth = Firebase.auth
        fun checkReady(): Boolean {
          val uid = auth.currentUser?.uid?.trim()
          return isGoogleAuthenticated && !uid.isNullOrEmpty() && !uid.startsWith("dev_")
        }
        trySend(checkReady())
        val listener = FirebaseAuth.AuthStateListener { trySend(checkReady()) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
      }
      .distinctUntilChanged()
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = isGoogleAuthenticated && Firebase.auth.currentUser != null,
      )

  private fun isCloudSessionReady(): Boolean {
    val uid = Firebase.auth.currentUser?.uid?.trim()
    return isGoogleAuthenticated && !uid.isNullOrEmpty() && !uid.startsWith("dev_")
  }

  val dossierState: StateFlow<UiState<PilotDossier?>> =
    cloudReadyFlow
      .flatMapLatest { ready ->
        if (!ready) {
          flowOf(UiState.Success(null))
        } else {
          val resolvedUid = Firebase.auth.currentUser?.uid?.trim()?.ifEmpty { currentUserId } ?: currentUserId
          repository
            .observePilotDossier(resolvedUid)
            .map<PilotDossier?, UiState<PilotDossier?>> { UiState.Success(it) }
            .retryWithExponentialBackoff("pilotDossier")
            .catch { error ->
              if (error is CancellationException) throw error
              emit(UiState.Error(error.message ?: "Failed to load pilot dossier"))
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (isCloudSessionReady()) UiState.Loading else UiState.Success(null),
      )

  val cloudProgressionState: StateFlow<String?> =
    cloudReadyFlow
      .flatMapLatest { ready ->
        if (!ready) {
          flowOf(null)
        } else {
          val resolvedUid = Firebase.auth.currentUser?.uid?.trim()?.ifEmpty { currentUserId } ?: currentUserId
          repository
            .observeCloudPilotProgression(resolvedUid)
            .distinctUntilChanged()
            .retryWithExponentialBackoff("pilotProgression")
            .catch { error ->
              if (error is CancellationException) throw error
              emit(null)
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
      )

  val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
    combine(cloudReadyFlow, _hubMetaStreamsActive) { ready, active -> ready && active }
      .distinctUntilChanged()
      .flatMapLatest { shouldObserve ->
        if (!shouldObserve) {
          flowOf(UiState.Success(lastKnownLeaderboard))
        } else {
          repository
            .observeLeaderboard()
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { entries ->
              lastKnownLeaderboard = entries
              UiState.Success(entries)
            }
            .retryWithExponentialBackoff("leaderboard")
            .catch { error ->
              if (error is CancellationException) throw error
              emit(UiState.Error(error.message ?: "Failed to load leaderboard"))
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (isCloudSessionReady()) UiState.Loading else UiState.Success(emptyList()),
      )

  val sectorPilotsState: StateFlow<UiState<List<LivePilotState>>> =
    cloudReadyFlow
      .flatMapLatest { ready ->
        if (!ready) {
          flowOf(UiState.Success(emptyList()))
        } else {
          _activeSectorId
            .flatMapLatest { sectorId ->
              repository
                .observeSectorPilots(sectorId)
                .map<List<LivePilotState>, UiState<List<LivePilotState>>> { UiState.Success(it) }
                .retryWithExponentialBackoff("sectorPilots:$sectorId")
                .catch { error ->
                  if (error is CancellationException) throw error
                  emit(UiState.Error(error.message ?: "Failed to observe sector pilots"))
                }
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = if (isCloudSessionReady()) UiState.Loading else UiState.Success(emptyList()),
      )

  val allOnlineHumansState: StateFlow<List<LivePilotState>> =
    combine(cloudReadyFlow, _globalDirectoryActive) { ready, active -> ready && active }
      .distinctUntilChanged()
      .flatMapLatest { shouldObserve ->
        if (!shouldObserve) {
          flowOf(emptyList())
        } else {
          repository
            .observeAllOnlineHumanPilots()
            .retryWithExponentialBackoff("allOnlineHumanPilots")
            .catch { error ->
              if (error is CancellationException) throw error
              emit(emptyList())
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  val sectorCombatEventsState: StateFlow<List<SectorCombatEvent>> =
    cloudReadyFlow
      .flatMapLatest { ready ->
        if (!ready) {
          flowOf(emptyList())
        } else {
          _activeSectorId.flatMapLatest { sectorId ->
            if (sectorId == "NEXUS_LOBBY") {
              flowOf(emptyList())
            } else {
              repository
                .observeSectorCombatEvents(sectorId)
                .retryWithExponentialBackoff("combatEvents:$sectorId")
                .catch { error ->
                  if (error is CancellationException) throw error
                  emit(emptyList())
                }
            }
          }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
      )

  val sectorInstanceState: StateFlow<SectorInstanceState?> =
    cloudReadyFlow
      .flatMapLatest { ready ->
        if (!ready) {
          flowOf(null)
        } else {
          _activeSectorId.flatMapLatest { sectorId ->
            if (sectorId == "NEXUS_LOBBY") {
              flowOf(null)
            } else {
              repository
                .observeSectorInstanceState(sectorId)
                .retryWithExponentialBackoff("sectorInstance:$sectorId")
                .catch { error ->
                  if (error is CancellationException) throw error
                  emit(null)
                }
            }
          }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
      )

  val sectorWorldStateJson: StateFlow<String?> =
    cloudReadyFlow
      .flatMapLatest { ready ->
        if (!ready) {
          flowOf(null)
        } else {
          _activeSectorId.flatMapLatest { sectorId ->
            if (sectorId == "NEXUS_LOBBY") {
              flowOf(null)
            } else {
              repository
                .observeSectorWorldStateJson(sectorId)
                .retryWithExponentialBackoff("sectorWorld:$sectorId")
                .catch { error ->
                  if (error is CancellationException) throw error
                  emit(null)
                }
            }
          }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
      )

  val cloudSyndicatesState: StateFlow<UiState<List<SyndicateInfo>>> =
    combine(cloudReadyFlow, _hubMetaStreamsActive) { ready, active -> ready && active }
      .distinctUntilChanged()
      .flatMapLatest { shouldObserve ->
        if (!shouldObserve) {
          flowOf(UiState.Success(lastKnownSyndicates))
        } else {
          repository
            .observeCloudSyndicates()
            .map<List<SyndicateInfo>, UiState<List<SyndicateInfo>>> { syndicates ->
              lastKnownSyndicates = syndicates
              UiState.Success(syndicates)
            }
            .retryWithExponentialBackoff("cloudSyndicates")
            .catch { error ->
              if (error is CancellationException) throw error
              emit(UiState.Error(error.message ?: "Failed to observe cloud syndicates"))
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (isCloudSessionReady()) UiState.Loading else UiState.Success(emptyList()),
      )

  val sectorCommsState: StateFlow<UiState<List<SyndicateChatMessage>>> =
    combine(cloudReadyFlow, _hubMetaStreamsActive) { ready, active -> ready && active }
      .distinctUntilChanged()
      .flatMapLatest { shouldObserve ->
        if (!shouldObserve) {
          flowOf(UiState.Success(lastKnownSectorComms))
        } else {
          repository
            .observeSectorComms()
            .map<List<SyndicateChatMessage>, UiState<List<SyndicateChatMessage>>> { messages ->
              lastKnownSectorComms = messages
              UiState.Success(messages)
            }
            .retryWithExponentialBackoff("sectorComms")
            .catch { error ->
              if (error is CancellationException) throw error
              emit(UiState.Error(error.message ?: "Failed to observe sector comms"))
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (isCloudSessionReady()) UiState.Loading else UiState.Success(emptyList()),
      )

  val latestCalibrationBroadcast: StateFlow<RiftRepository.LiveCalibrationBroadcast?> =
    combine(cloudReadyFlow, _activeSectorId) { ready, sector ->
        if (ready && sector.startsWith("CUSTOM_", ignoreCase = true)) sector else ""
      }
      .distinctUntilChanged()
      .flatMapLatest { customSector ->
        if (customSector.isBlank()) {
          flowOf(null)
        } else {
          repository
            .observeCustomGameCalibrationForRoom(customSector)
            .retryWithExponentialBackoff("customCalibration")
            .catch { error ->
              if (error is CancellationException) throw error
              emit(null)
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = null,
      )

  val publicCustomGamesState: StateFlow<List<CloudCustomGameRoom>> =
    combine(
        combine(cloudReadyFlow, _hubMetaStreamsActive) { ready, active -> ready && active }
          .distinctUntilChanged()
          .flatMapLatest { shouldObserve ->
            if (!shouldObserve) {
              flowOf(lastKnownPublicCustomGames)
            } else {
              repository
                .observePublicCustomGames()
                .map { rooms ->
                  lastKnownPublicCustomGames = rooms
                  rooms
                }
                .retryWithExponentialBackoff("publicCustomGames")
                .catch { error ->
                  if (error is CancellationException) throw error
                  emit(emptyList())
                }
            }
          },
        _deletedCustomRoomIds,
      ) { rooms, deletedIds ->
        if (deletedIds.isEmpty()) {
          rooms
        } else {
          rooms.filterNot { room ->
            room.instanceId.lowercase(Locale.US) in deletedIds ||
              (room.roomCode.isNotBlank() && room.roomCode.lowercase(Locale.US) in deletedIds)
          }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList(),
      )

  private val pendingLivePilotState = MutableStateFlow<LivePilotState?>(null)
  private val liveStateRevision = AtomicLong(0L)
  private val liveStateSignal = Channel<Unit>(Channel.CONFLATED)
  private val pendingCloudProgressionJson = MutableStateFlow<String?>(null)
  private val cloudProgressionSignal = Channel<Unit>(Channel.CONFLATED)

  init {
    viewModelScope.launch {
      cloudReadyFlow.collect { ready ->
        if (ready) {
          ensureInitialProfile()
          liveStateSignal.trySend(Unit)
          cloudProgressionSignal.trySend(Unit)
        }
      }
    }
    // Single-flight conflated cloud progression writer paced at >= 1,200ms:
    // Skips consecutive identical JSON payloads while guaranteeing the latest state flushes cleanly.
    viewModelScope.launch {
      var lastWrittenJson: String? = null
      while (true) {
        val nextJson = pendingCloudProgressionJson.value
        if (!isCloudSessionReady() || nextJson.isNullOrBlank() || nextJson == lastWrittenJson) {
          cloudProgressionSignal.receive()
          continue
        }
        val ok =
          try {
            repository.saveCloudPilotProgression(nextJson)
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            Log.w(TAG, "Transient cloud progression sync error", e)
            false
          }
        if (ok) {
          lastWrittenJson = nextJson
        }
        delay(if (ok) 1_200L else 4_000L)
      }
    }
    // Single-flight conflated presence/telemetry writer:
    // Prevents concurrent Firestore .update() calls from piling up and stalling after initial spawn.
    viewModelScope.launch {
      var lastSentRevision = 0L
      var lastSentSector = ""
      var lastSentFiring = false
      var lastSentSecondarySeq = 0L
      var lastSentRespawning = false
      while (true) {
        val currentRev = liveStateRevision.get()
        val snapshot = pendingLivePilotState.value
        if (!isCloudSessionReady() || snapshot == null || currentRev <= lastSentRevision) {
          liveStateSignal.receive()
          continue
        }
        lastSentRevision = currentRev
        lastSentSector = snapshot.sectorId
        lastSentFiring = snapshot.isFiringPrimary
        lastSentSecondarySeq = snapshot.secondarySeq
        lastSentRespawning = snapshot.isRespawning
        try {
          repository.saveLivePilotState(snapshot)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Transient live state sync error", e)
        }
        // Pace steady position updates at ~115ms while waking immediately on urgent combat/sector changes
        withTimeoutOrNull(115L) {
          while (true) {
            liveStateSignal.receive()
            val next = pendingLivePilotState.value
            if (
              next != null &&
                (next.sectorId != lastSentSector ||
                  next.isFiringPrimary != lastSentFiring ||
                  next.secondarySeq != lastSentSecondarySeq ||
                  next.isRespawning != lastSentRespawning)
            ) {
              break
            }
          }
        }
      }
    }
  }

  private fun ensureInitialProfile() {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        val resolvedUid = Firebase.auth.currentUser?.uid?.trim()?.ifEmpty { currentUserId } ?: currentUserId
        val existingResult = repository.getPilotDossier(resolvedUid)
        if (existingResult.isFailure) return@launch
        val existing = existingResult.getOrNull()
        if (existing == null) {
          val defaultDossier =
            PilotDossier(
              userId = resolvedUid,
              callsign = initialCallsign,
              syndicateTag = "",
              syndicateName = "Unaffiliated",
              preferredShipId = 1L,
              preferredFoundry = "Independent",
              preferredMode = "SECTOR_CONVERGENCE",
              pvpKills = 0L,
              pvpDeaths = 0L,
              pvpBountyPeak = 100L,
              allTimeKills = 0L,
              allTimeDeaths = 0L,
              allTimeBountyPeak = 100L,
              convergencesWon = 0L,
            )
          repository.savePilotDossier(defaultDossier)
          repository.saveLeaderboardEntry(
            LeaderboardEntry(
              userId = resolvedUid,
              callsign = initialCallsign,
              shipId = 1L,
              syndicateTag = "",
              armadaTag = "SOLO",
              armadaTierSize = 1,
              foundry = "Independent",
              pvpKills = 0L,
              pvpDeaths = 0L,
              pvpBounty = 100L,
              allTimeKills = 0L,
              allTimeDeaths = 0L,
              allTimeBounty = 100L,
              convergencesWon = 0L,
            )
          )
        }
      } catch (e: Exception) {
        Log.w(TAG, "Initial profile check skipped or offline", e)
      }
    }
  }

  fun syncCloudPilotProgression(payloadJson: String) {
    val cleanJson = payloadJson.trim()
    if (cleanJson.isEmpty() || !isCloudSessionReady()) return
    pendingCloudProgressionJson.value = cleanJson
    cloudProgressionSignal.trySend(Unit)
  }

  fun observeSyndicateMeta(tag: String): Flow<CloudSyndicateMeta?> {
    val cleanTag = tag.trim().uppercase(Locale.US)
    if (!isCloudSessionReady() || cleanTag.isEmpty() || cleanTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
      return flowOf(null)
    }
    return repository
      .observeCloudSyndicateMeta(cleanTag)
      .retryWithExponentialBackoff("syndicateMeta:$cleanTag")
      .catch { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Error observing syndicate meta for $cleanTag", error)
        emit(null)
      }
  }

  fun syncSyndicateMetaToCloud(
    tag: String,
    crestJson: String,
    channels: List<String>,
    invitedGuests: Set<String>,
    inviteOnly: Boolean = false,
    officerCallsigns: Set<String> = emptySet(),
  ) {
    val cleanTag = tag.trim().uppercase(Locale.US)
    if (!isCloudSessionReady() || cleanTag.isEmpty() || cleanTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
      return
    }
    viewModelScope.launch {
      try {
        repository.saveCloudSyndicateMeta(
          CloudSyndicateMeta(
            tag = cleanTag,
            ownerId = currentUserId,
            crestJson = crestJson,
            customChannels = channels,
            invitedGuests = invitedGuests,
            inviteOnly = inviteOnly,
            officerCallsigns = officerCallsigns,
            updatedAtMs = System.currentTimeMillis(),
          )
        )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.w(TAG, "Failed to sync cloud syndicate meta", e)
      }
    }
  }

  fun createCloudSyndicate(syndicate: SyndicateInfo) {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        repository.saveCloudSyndicate(syndicate)
      } catch (e: Exception) {
        Log.w(TAG, "Failed to save cloud syndicate", e)
      }
    }
  }

  fun sendSectorComm(msg: SyndicateChatMessage) {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        repository.postSectorCommMessage(msg)
      } catch (e: Exception) {
        Log.w(TAG, "Failed to post sector comm message", e)
      }
    }
  }

  fun emitCombatEvent(event: SectorCombatEvent) {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        repository.postSectorCombatEvent(event)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.w(TAG, "Failed to emit combat event", e)
      }
    }
  }

  fun publishSectorInstanceState(state: SectorInstanceState) {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        repository.saveSectorInstanceState(state)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.w(TAG, "Failed to publish sector instance state", e)
      }
    }
  }

  fun publishSectorWorldState(sectorId: String, payloadJson: String) {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        repository.saveSectorWorldStateJson(sectorId, payloadJson)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.w(TAG, "Failed to publish sector world state", e)
      }
    }
  }

  fun postStructuredChannelMessage(
    senderCallsign: String,
    senderSyndicateTag: String,
    channelKey: String,
    messageText: String,
    armadaName: String = "",
    armadaCurrentSize: Int = 1,
    armadaMaxSize: Int = 5,
    armadaObjective: String = "",
    isArmadaRecruitBanner: Boolean = false,
  ): SyndicateChatMessage {
    val now = System.currentTimeMillis()
    val safeChannelLabel = channelKey.trim().uppercase(Locale.US).take(24).ifEmpty { "#SECTOR-LOUNGE" }
    val safeMessage = UgcModeration.sanitizeUgcText(messageText).take(240)
    val safeObjective =
      (if (
        armadaObjective.startsWith("BUILD|", ignoreCase = true) ||
          armadaObjective.startsWith("ROOM|", ignoreCase = true) ||
          armadaObjective.startsWith("BUG|", ignoreCase = true)
      ) {
        armadaObjective.trim()
      } else {
        UgcModeration.sanitizeUgcText(armadaObjective)
      }).take(120)

    val msg =
      SyndicateChatMessage(
        id = RiftRepository.buildSortableEventDocId("comm", now),
        senderUid = currentUserId,
        senderCallsign = senderCallsign,
        senderSyndicateTag = senderSyndicateTag,
        timestampLabel = safeChannelLabel,
        messageText = safeMessage,
        isArmadaRecruitBanner = isArmadaRecruitBanner,
        armadaName = armadaName.trim().uppercase(Locale.US).take(14),
        armadaCurrentSize = armadaCurrentSize.coerceIn(1, 5),
        armadaMaxSize = armadaMaxSize.coerceIn(1, 5),
        armadaObjective = safeObjective,
        requestSent = false,
        createdAtMs = now,
      )

    if (isCloudSessionReady()) {
      viewModelScope.launch {
        try {
          repository.postSectorCommMessage(msg)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Failed to post structured channel message", e)
        }
      }
    }
    return msg
  }

  fun submitCloudBugReport(
    reporterCallsign: String,
    syndicateTag: String,
    category: String,
    description: String,
    buildVersion: Int,
    activeMode: String,
    activeShipId: Int,
    screenDpSummary: String,
    onResult: (Boolean) -> Unit = {},
  ) {
    val now = System.currentTimeMillis()
    val report =
      SectorBugReport(
        id = "bug_${now}_${(100..999).random()}",
        reporterUid = currentUserId,
        reporterCallsign = reporterCallsign,
        syndicateTag = syndicateTag,
        category = category,
        description = description,
        buildVersion = buildVersion,
        activeMode = activeMode,
        activeShipId = activeShipId,
        screenDpSummary = screenDpSummary,
        createdAtMs = now,
      )
    viewModelScope.launch {
      val ok =
        try {
          repository.submitBugReportToCloud(report).isSuccess
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Failed to submit cloud bug report", e)
          false
        }
      onResult(ok)
    }
  }

  fun lookupAndAddRealFriendByCallsign(
    rawCallsign: String,
    localPrefs: LocalPilotPrefs,
    onResult: (FriendPilotEntry?, String) -> Unit,
  ) {
    val cleanTarget =
      rawCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    if (cleanTarget.length < 2 || UgcModeration.containsProfanity(cleanTarget)) {
      onResult(null, "INVALID OR RESTRICTED CALLSIGN.")
      return
    }
    if (cleanTarget.equals(initialCallsign, ignoreCase = true)) {
      onResult(null, "CANNOT ADD YOUR OWN CALLSIGN TO SQUADRON ROSTER.")
      return
    }
    val existingLocal = localPrefs.addFriendByCallsign(cleanTarget)
    if (existingLocal != null) {
      onResult(
        existingLocal,
        "VERIFIED PILOT [${existingLocal.syndicateTag.ifEmpty { "SOLO" }}] ${existingLocal.callsign} ALREADY IN ROSTER.",
      )
      return
    }
    if (!isCloudSessionReady()) {
      onResult(null, "LINK GOOGLE ACCOUNT IN HELM SYSTEMS TO SEARCH LIVE SWORN PILOTS.")
      return
    }
    viewModelScope.launch {
      val found =
        try {
          repository.findRealSwornPilotByCallsign(cleanTarget, excludeUid = currentUserId)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Failed to lookup sworn pilot by callsign", e)
          null
        }
      if (found != null) {
        localPrefs.saveVerifiedFriendPilot(found)
        val badge = found.syndicateTag.ifEmpty { "SOLO" }
        onResult(found, "VERIFIED SWORN PILOT [$badge] ${found.callsign} ADDED TO ROSTER.")
      } else {
        onResult(null, "NO VERIFIED SWORN PILOT FOUND FOR CALLSIGN $cleanTarget.")
      }
    }
  }

  fun broadcastCalibrationToCustomGame(
    customGameId: String,
    authorCallsign: String,
    payloadJson: String,
    onResult: (Boolean) -> Unit = {},
  ) {
    viewModelScope.launch {
      val ok =
        try {
          repository.broadcastCustomGameCalibration(customGameId, authorCallsign, payloadJson)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Failed to broadcast custom game calibration", e)
          false
        }
      onResult(ok)
    }
  }

  fun publishCustomGameRoom(
    room: CloudCustomGameRoom,
    onResult: (Boolean) -> Unit = {},
  ) {
    val stampedRoom =
      if (currentUserId.isNotBlank()) {
        room.copy(hostUid = currentUserId)
      } else {
        room
      }
    val instKey = stampedRoom.instanceId.trim().lowercase(Locale.US)
    val codeKey = stampedRoom.roomCode.trim().lowercase(Locale.US)
    if (instKey.isNotEmpty() || codeKey.isNotEmpty()) {
      _deletedCustomRoomIds.value = _deletedCustomRoomIds.value - setOf(instKey, codeKey)
    }
    if (!isCloudSessionReady()) {
      onResult(false)
      return
    }
    viewModelScope.launch {
      val ok =
        try {
          repository.saveCustomGameRoom(stampedRoom).isSuccess
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Failed to publish custom game room", e)
          false
        }
      if (ok && hostBroadcastCustomPhysics) {
        runCatching {
          val payloadObj =
            JSONObject(com.example.engine.RiftCalibrationState.exportGameplaySyncPayloadJson(null)).apply {
              put("botsEnabled", stampedRoom.botsEnabled)
              put("damageTakenScalePct", com.example.data.snapCustomFivePercentScale(stampedRoom.damageTakenScalePct))
              put("weaponFluxCostScalePct", com.example.data.snapCustomFivePercentScale(stampedRoom.weaponFluxCostScalePct))
            }
          repository.broadcastCustomGameCalibration(
            stampedRoom.instanceId,
            stampedRoom.hostCallsign.ifBlank { initialCallsign },
            payloadObj.toString(),
          )
        }.onFailure { err ->
          if (err is CancellationException) throw err
          Log.w(TAG, "Failed to broadcast custom room physics calibration", err)
        }
      }
      onResult(ok)
    }
  }

  fun deleteCustomGameRoom(
    instanceId: String,
    onComplete: (Boolean) -> Unit = {},
  ) {
    val cleanId = instanceId.trim()
    if (cleanId.isBlank()) {
      onComplete(false)
      return
    }
    val lowerId = cleanId.lowercase(Locale.US)
    val lowerCode = cleanId.substringAfterLast('_').trim().lowercase(Locale.US)
    val keysToPrune =
      buildSet {
        add(lowerId)
        if (lowerCode.length in 4..8) add(lowerCode)
      }
    lastKnownPublicCustomGames =
      lastKnownPublicCustomGames.filterNot { room ->
        room.instanceId.lowercase(Locale.US) in keysToPrune ||
          (room.roomCode.isNotBlank() && room.roomCode.lowercase(Locale.US) in keysToPrune)
      }
    _deletedCustomRoomIds.value = _deletedCustomRoomIds.value + keysToPrune
    viewModelScope.launch {
      val ok =
        if (isCloudSessionReady()) {
          try {
            repository.deleteCustomGameRoom(cleanId, currentUserId)
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            Log.w(TAG, "Failed to delete custom game room $cleanId", e)
            false
          }
        } else {
          true
        }
      onComplete(ok)
    }
  }

  fun lookupCustomGameByCode(
    rawCode: String,
    onResult: (CloudCustomGameRoom?, String) -> Unit,
  ) {
    val cleanCode = rawCode.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(8)
    if (cleanCode.length !in 4..8) {
      onResult(null, "ENTER A VALID 6-CHARACTER JOIN CODE.")
      return
    }
    if (!isCloudSessionReady()) {
      onResult(null, "SIGN IN WITH GOOGLE TO JOIN REMOTE CUSTOM GAMES BY CODE.")
      return
    }
    viewModelScope.launch {
      val result =
        try {
          repository.getCustomGameByJoinCode(cleanCode)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Result.failure(e)
        }
      val found = result.getOrNull()
      if (found != null) {
        onResult(found, "JOINING CUSTOM GAME [${found.roomCode}] // ${found.title}")
      } else if (result.isFailure) {
        onResult(null, "UNABLE TO REACH CLOUD DIRECTORY FOR CODE [$cleanCode].")
      } else {
        onResult(null, "NO ACTIVE CUSTOM GAME FOUND FOR CODE [$cleanCode].")
      }
    }
  }

  fun syncFromEngineJson(payloadJson: String) {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        val obj = JSONObject(payloadJson)
        val callsign = obj.optString("callsign", initialCallsign)
        val syndicateTag = obj.optString("syndicateTag", "").trim()
        val syndicateName =
          obj.optString("syndicateName", if (syndicateTag.isEmpty()) "Unaffiliated" else "$syndicateTag Syndicate")
        val shipId = obj.optLong("shipId", 1L)
        val foundry = obj.optString("foundry", "Independent")
        val mode = repository.sanitizeSectorMode(obj.optString("mode", "SECTOR_CONVERGENCE"))
        val pvpKills = obj.optLong("pvpKills", 0L)
        val pvpDeaths = obj.optLong("pvpDeaths", 0L)
        val pvpBountyPeak = obj.optLong("pvpBountyPeak", 100L)
        val allTimeKills = obj.optLong("allTimeKills", 0L)
        val allTimeDeaths = obj.optLong("allTimeDeaths", 0L)
        val allTimeBountyPeak = obj.optLong("allTimeBountyPeak", 100L)
        val convergencesWon = obj.optLong("convergencesWon", 0L)

        if (_activeSectorId.value != mode) {
          _activeSectorId.value = mode
        }

        repository.savePilotDossier(
          PilotDossier(
            userId = currentUserId,
            callsign = callsign,
            syndicateTag = syndicateTag,
            syndicateName = syndicateName,
            preferredShipId = shipId,
            preferredFoundry = foundry,
            preferredMode = mode,
            pvpKills = pvpKills,
            pvpDeaths = pvpDeaths,
            pvpBountyPeak = pvpBountyPeak,
            allTimeKills = allTimeKills,
            allTimeDeaths = allTimeDeaths,
            allTimeBountyPeak = allTimeBountyPeak,
            convergencesWon = convergencesWon,
          )
        )
        repository.saveLeaderboardEntry(
          LeaderboardEntry(
            userId = currentUserId,
            callsign = callsign,
            shipId = shipId,
            syndicateTag = syndicateTag,
            foundry = foundry,
            pvpKills = pvpKills,
            pvpDeaths = pvpDeaths,
            pvpBounty = pvpBountyPeak,
            allTimeKills = allTimeKills,
            allTimeDeaths = allTimeDeaths,
            allTimeBounty = allTimeBountyPeak,
            convergencesWon = convergencesWon,
          )
        )
      } catch (e: Exception) {
        Log.w(TAG, "Failed to parse engine stats JSON", e)
      }
    }
  }

  fun syncTelemetryFromEngineJson(payloadJson: String) {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        val obj = JSONObject(payloadJson)
        val sectorId = repository.sanitizeSectorMode(obj.optString("sectorId", "SECTOR_CONVERGENCE"))
        if (_activeSectorId.value != sectorId) {
          _activeSectorId.value = sectorId
        }
        val state =
          LivePilotState(
            userId = currentUserId,
            sectorId = sectorId,
            callsign = obj.optString("callsign", initialCallsign),
            shipId = obj.optLong("shipId", 1L),
            freq = obj.optLong("freq", 0L),
            x = obj.optDouble("x", 2000.0),
            y = obj.optDouble("y", 2000.0),
            vx = obj.optDouble("vx", 0.0),
            vy = obj.optDouble("vy", 0.0),
            angle = obj.optDouble("angle", 0.0),
            energy = obj.optLong("energy", 1200L),
            maxEnergy = obj.optLong("maxEnergy", 1200L),
            bounty = obj.optLong("bounty", 100L),
            lastPingType = obj.optString("lastPingType", "NONE"),
            lastPingX = obj.optDouble("lastPingX", 0.0),
            lastPingY = obj.optDouble("lastPingY", 0.0),
          )
        repository.saveLivePilotState(state)
      } catch (e: Exception) {
        Log.w(TAG, "Failed to parse telemetry JSON", e)
      }
    }
  }

  fun syncNativePilotStats(
    callsign: String,
    shipId: Int,
    foundry: String,
    mode: String,
    pvpKills: Long,
    pvpDeaths: Long,
    pvpBountyPeak: Long,
    allTimeKills: Long,
    allTimeDeaths: Long,
    allTimeBountyPeak: Long,
    convergencesWon: Long,
    syndicateTag: String = "",
    syndicateName: String = "",
    armadaTag: String = "SOLO",
    armadaTierSize: Int = 1,
  ) {
    if (!isCloudSessionReady()) return
    viewModelScope.launch {
      try {
        repository.savePilotDossier(
          PilotDossier(
            userId = currentUserId,
            callsign = callsign,
            syndicateTag = syndicateTag,
            syndicateName = syndicateName,
            preferredShipId = shipId.toLong(),
            preferredFoundry = foundry,
            preferredMode = mode,
            pvpKills = pvpKills,
            pvpDeaths = pvpDeaths,
            pvpBountyPeak = pvpBountyPeak,
            allTimeKills = allTimeKills,
            allTimeDeaths = allTimeDeaths,
            allTimeBountyPeak = allTimeBountyPeak,
            convergencesWon = convergencesWon,
          )
        )
        repository.saveLeaderboardEntry(
          LeaderboardEntry(
            userId = currentUserId,
            callsign = callsign,
            shipId = shipId.toLong(),
            syndicateTag = syndicateTag,
            armadaTag = armadaTag.ifBlank { "SOLO" },
            armadaTierSize = armadaTierSize.coerceIn(1, 5),
            foundry = foundry,
            pvpKills = pvpKills,
            pvpDeaths = pvpDeaths,
            pvpBounty = pvpBountyPeak,
            allTimeKills = allTimeKills,
            allTimeDeaths = allTimeDeaths,
            allTimeBounty = allTimeBountyPeak,
            convergencesWon = convergencesWon,
          )
        )
      } catch (e: Exception) {
        Log.w(TAG, "Failed to sync native pilot stats", e)
      }
    }
  }

  fun syncNativeLiveState(
    sectorId: String,
    callsign: String,
    syndicateTag: String = "",
    armadaName: String = "",
    shipId: Int,
    freq: Int,
    x: Float,
    y: Float,
    vx: Float,
    vy: Float,
    angle: Float,
    weaponAngle: Float = angle,
    isFiringPrimary: Boolean = false,
    isAfterburning: Boolean = false,
    isCloaked: Boolean = false,
    isRespawning: Boolean = false,
    isInStasisBrig: Boolean = false,
    secondarySeq: Long = 0L,
    secondaryType: String = "NONE",
    secondaryAim: Float = angle,
    flux: Float,
    maxFlux: Float,
    bounty: Int,
    liveResonance: Int = 0,
  ) {
    val cleanSector = repository.sanitizeSectorMode(sectorId.ifBlank { "NEXUS_LOBBY" })
    if (_activeSectorId.value != cleanSector) {
      _activeSectorId.value = cleanSector
    }
    if (!isCloudSessionReady()) return
    pendingLivePilotState.value =
      LivePilotState(
        userId = currentUserId,
        sectorId = cleanSector,
        callsign = callsign,
        syndicateTag = syndicateTag,
        armadaName = armadaName.take(14),
        shipId = shipId.toLong(),
        freq = freq.toLong(),
        x = x.toDouble(),
        y = y.toDouble(),
        vx = vx.toDouble(),
        vy = vy.toDouble(),
        angle = angle.toDouble(),
        weaponAngle = weaponAngle.toDouble(),
        isFiringPrimary = isFiringPrimary,
        isAfterburning = isAfterburning,
        isCloaked = isCloaked,
        isRespawning = isRespawning,
        isInStasisBrig = isInStasisBrig,
        secondarySeq = secondarySeq,
        secondaryType = secondaryType,
        secondaryAim = secondaryAim.toDouble(),
        energy = flux.toLong().coerceIn(0L, 10000L),
        maxEnergy = maxFlux.toLong().coerceIn(100L, 10000L),
        bounty = bounty.toLong(),
        liveResonance = liveResonance.toLong(),
        lastPingType = "NONE",
        lastPingX = 0.0,
        lastPingY = 0.0,
      )
    liveStateRevision.incrementAndGet()
    liveStateSignal.trySend(Unit)
  }

  fun buildCloudSnapshotJson(): String {
    val root = JSONObject()
    root.put("userId", currentUserId)
    root.put("defaultCallsign", initialCallsign)

    val dossier = (dossierState.value as? UiState.Success)?.data
    if (dossier != null) {
      val dObj =
        JSONObject().apply {
          put("callsign", dossier.callsign)
          put("preferredShipId", dossier.preferredShipId)
          put("preferredFoundry", dossier.preferredFoundry)
          put("preferredMode", dossier.preferredMode)
          put("pvpKills", dossier.pvpKills)
          put("pvpDeaths", dossier.pvpDeaths)
          put("pvpBountyPeak", dossier.pvpBountyPeak)
          put("allTimeKills", dossier.allTimeKills)
          put("allTimeDeaths", dossier.allTimeDeaths)
          put("allTimeBountyPeak", dossier.allTimeBountyPeak)
          put("convergencesWon", dossier.convergencesWon)
        }
      root.put("dossier", dObj)
    }

    val lbList = (leaderboardState.value as? UiState.Success)?.data ?: emptyList()
    val lbArray = JSONArray()
    lbList.forEach { entry ->
      lbArray.put(
        JSONObject().apply {
          put("userId", entry.userId.ifEmpty { entry.id })
          put("callsign", entry.callsign)
          put("shipId", entry.shipId)
          put("foundry", entry.foundry)
          put("pvpKills", entry.pvpKills)
          put("pvpDeaths", entry.pvpDeaths)
          put("pvpBounty", entry.pvpBounty)
          put("allTimeKills", entry.allTimeKills)
          put("allTimeDeaths", entry.allTimeDeaths)
          put("allTimeBounty", entry.allTimeBounty)
          put("convergencesWon", entry.convergencesWon)
          put("isHuman", true)
        }
      )
    }
    root.put("leaderboard", lbArray)

    val pilotsList = (sectorPilotsState.value as? UiState.Success)?.data ?: emptyList()
    val pilotsArray = JSONArray()
    pilotsList.forEach { p ->
      val pUid = p.userId.ifEmpty { p.id }.trim()
      if (pUid.isNotEmpty() && pUid != currentUserId) {
        pilotsArray.put(
          JSONObject().apply {
            put("userId", pUid)
            put("sectorId", p.sectorId)
            put("callsign", p.callsign)
            put("shipId", p.shipId)
            put("freq", p.freq)
            put("x", p.x)
            put("y", p.y)
            put("vx", p.vx)
            put("vy", p.vy)
            put("angle", p.angle)
            put("energy", p.energy)
            put("maxEnergy", p.maxEnergy)
            put("bounty", p.bounty)
            put("liveResonance", p.liveResonance)
            put("lastPingType", p.lastPingType)
            put("lastPingX", p.lastPingX)
            put("lastPingY", p.lastPingY)
          }
        )
      }
    }
    root.put("remotePilots", pilotsArray)

    return root.toString()
  }

  fun flushPreviousSessionRsiTelemetryOnLaunch(
    localPrefs: LocalPilotPrefs,
    uid: String,
    callsign: String,
    buildVersion: Int,
    activeOnlinePilots: Int,
    onStatusUpdated: () -> Unit = {},
  ) {
    viewModelScope.launch {
      try {
        val uidOrNull = uid.trim().ifBlank { null }
        localPrefs.sealPreviousSessionForNextLaunch(
          callsign = callsign,
          uid = uidOrNull ?: "",
          buildVersion = buildVersion,
        )
        if (isCloudSessionReady()) {
          val remoteMode =
            try {
              repository.fetchCloudRsiGateMode()
            } catch (e: CancellationException) {
              throw e
            } catch (_: Exception) {
              null
            }
          if (remoteMode != null) {
            localPrefs.setRsiTelemetryMode(remoteMode)
          }
        }
        val gate = localPrefs.evaluateRsiGateStatus(activeOnlinePilots = activeOnlinePilots)
        if (!gate.isUploadAllowed) {
          onStatusUpdated()
          return@launch
        }
        val pendingPayload = localPrefs.peekPendingRsiOutboxJson()
        val webhookUrl = com.example.BuildConfig.RIFT_TELEMETRY_WEBHOOK_URL.trim()
        val token = com.example.BuildConfig.RIFT_TELEMETRY_TOKEN.trim()
        if (pendingPayload.isNullOrBlank() || webhookUrl.isEmpty()) {
          onStatusUpdated()
          return@launch
        }
        val (ok, quotaPause) =
          com.example.data.RiftTelemetryUploader.uploadSessionToGoogleDrive(
            uid = uidOrNull ?: "local",
            payloadJson = pendingPayload,
            webhookUrl = webhookUrl,
            token = token,
          )
        when {
          ok -> localPrefs.clearPendingRsiOutboxOnAck()
          quotaPause -> localPrefs.tripRsiQuotaPauseUntilMidnightPt("DRIVE QUOTA BACKOFF")
          else -> localPrefs.recordRsiUploadFailure("NEXT_LAUNCH_RETRY")
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.w(TAG, "RSI next-launch flush deferred cleanly", e)
      } finally {
        onStatusUpdated()
      }
    }
  }

  companion object {
    private const val TAG = "RiftViewModel"
    private const val STOP_TIMEOUT_MILLIS = 5000L

    @Volatile
    var hostBroadcastCustomPhysics: Boolean = true
  }
}

```

### FILE: app/src/main/java/com/example/ui/SettingsModal.kt
```
package com.example.ui

/**
 * Retired in BUILD #144.
 * Live Helm Systems (Controls, Audio, System, Tactical Codex, and Star Forge routing)
 * now runs inside OrbitalHubSpatialStage via RiftLiveSubBays.kt.
 */

```

### FILE: app/src/main/java/com/example/ui/SyndicatesModal.kt
```
package com.example.ui

/**
 * Retired in BUILD #145.
 * Live Syndicates directory, chartering, invites, and 5-Slot Squadron management
 * now run inside OrbitalHubSpatialStage via SyndicatesSideBay (RiftLiveSubBays.kt).
 */

```

### FILE: app/src/main/java/com/example/ui/theme/Color.kt
```
package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

```

### FILE: app/src/main/java/com/example/ui/theme/Theme.kt
```
package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80)

private val LightColorScheme =
  lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

```

### FILE: app/src/main/java/com/example/ui/theme/Type.kt
```
package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography =
  Typography(
    bodyLarge =
      TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
      )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
  )

```

### FILE: index.html
```
<!-- Unused -->

```
