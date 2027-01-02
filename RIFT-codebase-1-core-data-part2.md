# RIFT — Codebase Snapshot (RIFT-codebase-1-core-data • Part 2 • Build #454 • v1.0.454 • CI Run #427)

## Source Code Files (Continued)

### FILE: app/src/test/java/com/example/RiftViewportSmokeTest.kt
```
package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import com.example.data.CloudSyncHealth
import com.example.data.LeaderboardEntry
import com.example.data.LivePilotState
import com.example.data.RiftBillingManager
import com.example.data.SyndicateInfo
import com.example.engine.CustomGameConfig
import com.example.engine.RankedGameMode
import com.example.engine.RiftCalibrationState
import com.example.engine.RiftGameEngine
import com.example.engine.RiftSoundSynthesizer
import com.example.engine.RiftSpriteBaker
import com.example.ui.ActiveRiftsModeEmblemArtworkCache
import com.example.ui.CURRENT_RIFT_BUILD_VERSION
import com.example.ui.HUB_BUTTON_FLASH_AND_DRAG_HIGHLIGHT_DISABLED
import com.example.ui.HUB_CHARGED_SHIP_HEADING_RAD
import com.example.ui.HubBulkheadSkinAccentResolver
import com.example.ui.HubCockpitShellAccentCache
import com.example.ui.HubDynamicHudAccentPolicy
import com.example.ui.HubHarnessedRiftType
import com.example.ui.HubNoFlashIndication
import com.example.ui.HubOverwatchFramePolicy
import com.example.ui.HubPerimeterBayAnchors
import com.example.ui.HubPerimeterFrameValidationCache
import com.example.ui.HubRiftCoreFluxResolver
import com.example.ui.HubShellAccentPixelZone
import com.example.ui.HubUnifiedLayoutPolicy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.ui.HubResponsiveStageLayout
import com.example.ui.HubStageShipArtworkCache
import com.example.ui.HubStageShipArtworkPolicy
import com.example.ui.HubStageShipTiltRig
import com.example.ui.HubStageShipTiltState
import com.example.ui.HubOverwatchAccentContrastGuard
import com.example.ui.HubValidatedPerimeterFrameState
import com.example.ui.RiftFrameStatHullArchetype
import com.example.ui.RiftFrameStatHullResolver
import com.example.ui.computeAutoFitMonospaceSp
import com.example.ui.formatHubKillsDeaths
import com.example.ui.resolveHubChargedShipHeadingRad
import com.example.ui.resolveHubPilotIdentityLabel
import com.example.ui.NexusAiConsoleModal
import com.example.ui.NexusChatMessage
import com.example.ui.NexusCoreNode
import com.example.ui.NexusStreamState
import com.example.ui.OverwatchRiftInstance
import com.example.ui.RIFT_FULL_CHANGELOG
import com.example.ui.RiftCalibrationDialog
import com.example.ui.RiftChangelogModal
import com.example.ui.RiftHubSideBayMode
import com.example.ui.RiftHudOverlay
import android.graphics.Bitmap
import com.example.engine.CustomShipLoadoutSlot
import com.example.ui.HttpProxyRiftFrameForgeClient
import com.example.ui.RiftFrameForgeClientHook
import com.example.ui.RiftFrameForgeLayerBytes
import com.example.ui.RiftFrameForgeOutcome
import com.example.ui.RiftFrameForgedHullCache
import com.example.ui.RiftFrameShardForgeService
import com.example.ui.SKIRMISH_BRACKET_OPTIONS
import com.example.ui.activeRiftsModeDisplayTitle
import com.example.ui.activeRiftsModeDrawableName
import com.example.ui.resolveSubScreenTabLabels
import com.example.ui.theme.MyApplicationTheme
import java.io.ByteArrayOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RiftViewportSmokeTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUp() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    RiftSoundSynthesizer.notifyAppForegroundState(false)
    RiftCalibrationState.resetAll(context = ctx, engine = null)
    HubDynamicHudAccentPolicy.resetForTests(ctx)
    HubStageShipArtworkCache.clearForTests()
    HubCockpitShellAccentCache.clearForTests()
    ActiveRiftsModeEmblemArtworkCache.clearForTests()
    RiftFrameStatHullResolver.clearCacheForTests()
  }

  @After
  fun tearDown() {
    val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    RiftSoundSynthesizer.notifyAppForegroundState(false)
    RiftSoundSynthesizer.activeInstance?.release()
    RiftSoundSynthesizer.activeInstance = null
    RiftCalibrationState.resetAll(context = ctx, engine = null)
    HubDynamicHudAccentPolicy.resetForTests(ctx)
    HubStageShipArtworkCache.clearForTests()
    HubCockpitShellAccentCache.clearForTests()
    ActiveRiftsModeEmblemArtworkCache.clearForTests()
    RiftFrameStatHullResolver.clearCacheForTests()
  }

  private fun settleUi() {
    if (composeTestRule.mainClock.autoAdvance) {
      composeTestRule.waitForIdle()
    } else {
      composeTestRule.mainClock.advanceTimeByFrame()
      composeTestRule.waitForIdle()
    }
  }

  private fun assertAllVisibleTagsInsideRoot(tags: List<String>) {
    settleUi()
    val rootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val rootLeftPx = rootNode.positionInRoot.x
    val rootTopPx = rootNode.positionInRoot.y
    val rootWidthPx = rootNode.size.width.toFloat()
    val rootHeightPx = rootNode.size.height.toFloat()
    val rootRightPx = rootLeftPx + rootWidthPx
    val rootBottomPx = rootTopPx + rootHeightPx
    assertTrue("Root width must be positive ($rootWidthPx px)", rootWidthPx > 0f)
    assertTrue("Root height must be positive ($rootHeightPx px)", rootHeightPx > 0f)
    val tolerancePx = 2f * rootNode.layoutInfo.density.density
    for (tag in tags) {
      val matches = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue("Expected testTag '$tag' to exist in composition tree", matches.isNotEmpty())
      val node = matches.first()
      val leftPx = node.positionInRoot.x
      val topPx = node.positionInRoot.y
      val widthPx = node.size.width.toFloat()
      val heightPx = node.size.height.toFloat()
      val rightPx = leftPx + widthPx
      val bottomPx = topPx + heightPx
      assertTrue("Tag '$tag' has non-positive width ($widthPx px)", widthPx > 0f)
      assertTrue("Tag '$tag' has non-positive height ($heightPx px)", heightPx > 0f)
      assertTrue(
        "Tag '$tag' clipped left: left=${leftPx}px, rootLeft=${rootLeftPx}px",
        leftPx >= rootLeftPx - tolerancePx,
      )
      assertTrue(
        "Tag '$tag' clipped right: right=${rightPx}px, rootRight=${rootRightPx}px",
        rightPx <= rootRightPx + tolerancePx,
      )
      assertTrue(
        "Tag '$tag' clipped top: top=${topPx}px, rootTop=${rootTopPx}px",
        topPx >= rootTopPx - tolerancePx,
      )
      assertTrue(
        "Tag '$tag' clipped bottom: bottom=${bottomPx}px, rootBottom=${rootBottomPx}px",
        bottomPx <= rootBottomPx + tolerancePx,
      )
    }
  }

  private fun assertNoTagOverlap(tagA: String, tagB: String) {
    val nodeA = composeTestRule.onAllNodesWithTag(tagA, useUnmergedTree = true).fetchSemanticsNodes().first()
    val nodeB = composeTestRule.onAllNodesWithTag(tagB, useUnmergedTree = true).fetchSemanticsNodes().first()
    val aLeft = nodeA.positionInRoot.x
    val aTop = nodeA.positionInRoot.y
    val aRight = aLeft + nodeA.size.width
    val aBottom = aTop + nodeA.size.height
    val bLeft = nodeB.positionInRoot.x
    val bTop = nodeB.positionInRoot.y
    val bRight = bLeft + nodeB.size.width
    val bBottom = bTop + nodeB.size.height
    val overlaps = aLeft < bRight && aRight > bLeft && aTop < bBottom && aBottom > bTop
    assertFalse(
      "Expected '$tagA' ($aLeft,$aTop-$aRight,$aBottom) not to overlap '$tagB' ($bLeft,$bTop-$bRight,$bBottom)",
      overlaps,
    )
  }

  private fun assertCircleClearOfRect(circleTag: String, rectTag: String, minClearanceDp: Float = 4f) {
    val circleNode = composeTestRule.onAllNodesWithTag(circleTag, useUnmergedTree = true).fetchSemanticsNodes().first()
    val rectNode = composeTestRule.onAllNodesWithTag(rectTag, useUnmergedTree = true).fetchSemanticsNodes().first()
    val dens = circleNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    val cx = circleNode.positionInRoot.x + circleNode.size.width * 0.5f
    val cy = circleNode.positionInRoot.y + circleNode.size.height * 0.5f
    val radiusPx = minOf(circleNode.size.width, circleNode.size.height) * 0.5f
    val rLeft = rectNode.positionInRoot.x
    val rTop = rectNode.positionInRoot.y
    val rRight = rLeft + rectNode.size.width
    val rBottom = rTop + rectNode.size.height
    val closestX = cx.coerceIn(rLeft, rRight)
    val closestY = cy.coerceIn(rTop, rBottom)
    val distPx = hypot(cx - closestX, cy - closestY)
    val clearanceDp = (distPx - radiusPx) / dens
    assertTrue(
      "Expected '$rectTag' to stay radially clear of circular '$circleTag' by >= ${minClearanceDp}dp (actual=${clearanceDp}dp)",
      clearanceDp >= minClearanceDp,
    )
  }

  private fun assertAllTagsMutuallyNonOverlapping(tags: List<String>) {
    for (i in tags.indices) {
      for (j in i + 1 until tags.size) {
        assertNoTagOverlap(tags[i], tags[j])
      }
    }
  }

  private fun assertNoBannedCopyOrEmojis() {
    composeTestRule.waitForIdle()
    val allNodes =
      composeTestRule.onAllNodes(SemanticsMatcher("all_semantics_nodes") { true }, useUnmergedTree = true)
        .fetchSemanticsNodes()
    val collectedStrings = ArrayList<String>(allNodes.size * 2)
    for (node in allNodes) {
      val cfg = node.config
      if (SemanticsProperties.Text in cfg) {
        cfg[SemanticsProperties.Text].forEach { collectedStrings.add(it.text) }
      }
      if (SemanticsProperties.EditableText in cfg) {
        collectedStrings.add(cfg[SemanticsProperties.EditableText].text)
      }
      if (SemanticsProperties.ContentDescription in cfg) {
        collectedStrings.addAll(cfg[SemanticsProperties.ContentDescription])
      }
    }
    for (raw in collectedStrings) {
      if (raw.isEmpty()) continue
      for (ch in raw) {
        val code = ch.code
        val isEmoji =
          Character.isSurrogate(ch) ||
            code == 0xFE0F ||
            code in 0x2600..0x27BF ||
            code in 0x23E9..0x23FF ||
            code == 0x2B50 ||
            code == 0x2B55
        assertFalse("Found disallowed emoji/symbol U+${code.toString(16)} in UI string: '$raw'", isEmoji)
      }
      for (pattern in BANNED_COPY_PATTERNS) {
        assertFalse(
          "Found banned jargon matching '${pattern.pattern}' in UI string: '$raw'",
          pattern.containsMatchIn(raw),
        )
      }
    }
  }

  private fun clickFirstTag(tag: String, scrollFirst: Boolean = false) {
    val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).onFirst()
    if (scrollFirst) {
      runCatching { node.performScrollTo() }
    }
    node.performClick()
    settleUi()
  }

  private fun buildSampleOverwatchInstances(): List<OverwatchRiftInstance> =
    listOf(
      OverwatchRiftInstance(
        key = "SECTOR_CONVERGENCE",
        modeTitle = "CONVERGENCE",
        riftLabel = "SECTOR ALPHA",
        rankedMode = RankedGameMode.SECTOR_CONVERGENCE,
        customConfig = null,
        pilotCount = 6,
        combinedResonance = 1860,
        seedSalt = 101,
        avgResonance = 310,
        remainingSeconds = 2400,
      ),
      OverwatchRiftInstance(
        key = "FLUX_CORE",
        modeTitle = "FLUX CORE",
        riftLabel = "CORE BETA",
        rankedMode = RankedGameMode.FLUX_CORE,
        customConfig = null,
        pilotCount = 4,
        combinedResonance = 1120,
        seedSalt = 202,
        avgResonance = 280,
        remainingSeconds = 1800,
      ),
    )

  private fun buildSamplePilots(): List<LivePilotState> =
    listOf(
      LivePilotState(
        id = "pilot_2",
        userId = "pilot_2",
        callsign = "VANGUARD",
        syndicateTag = "NOVA",
        shipId = 2L,
        sectorId = "RIFT_HUB",
        bounty = 420L,
        liveResonance = 420L,
      ),
      LivePilotState(
        id = "pilot_3",
        userId = "pilot_3",
        callsign = "SPECTRE",
        syndicateTag = "SOL",
        shipId = 5L,
        sectorId = "SECTOR_CONVERGENCE",
        bounty = 610L,
        liveResonance = 610L,
      ),
    )

  private fun buildSampleSyndicates(): List<SyndicateInfo> =
    listOf(
      SyndicateInfo(
        tag = "NOVA",
        name = "SOLAR NOVA",
        motto = "Hold the Rift horizon.",
        memberCount = 12,
        combinedBounty = 9400L,
        isCustom = false,
      ),
    )

  private fun buildSampleLeaderboard(): List<LeaderboardEntry> =
    listOf(
      LeaderboardEntry(
        userId = "pilot_1",
        callsign = "TESTPILOT",
        syndicateTag = "NOVA",
        shipId = 1L,
        pvpBounty = 320L,
        allTimeBounty = 320L,
      ),
      LeaderboardEntry(
        userId = "pilot_2",
        callsign = "VANGUARD",
        syndicateTag = "NOVA",
        shipId = 2L,
        pvpBounty = 420L,
        allTimeBounty = 420L,
      ),
    )

  private class HubHarnessCounters {
    var showWelcome by mutableStateOf(true)
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var enterPracticeRiftCount by mutableIntStateOf(0)
    var openChangelogCount by mutableIntStateOf(0)
  }

  private fun mountHubHarness(): HubHarnessCounters {
    val state = HubHarnessCounters()
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 3,
            syndicateOnlineCount = 2,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            onEnterPracticeRift = { state.enterPracticeRiftCount++ },
            onOpenHowToPlayTutorial = { state.enterPracticeRiftCount++ },
            activeNode = state.activeNode,
            onSelectNode = { state.activeNode = it },
            onSelectNexusLobby = { state.activeNode = NexusCoreNode.ORBITAL_HUB },
            onOpenChangelogModal = { state.openChangelogCount++ },
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = state.showWelcome,
            onDismissStartupWelcomePrompt = { state.showWelcome = false },
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    return state
  }

  private fun verifyHubMainAndFullBaySweep(state: HubHarnessCounters) {
    assertAllVisibleTagsInsideRoot(
      HUB_MAIN_CORE_TAGS +
        listOf(
          "hub_unified_top_plate_container",
          "hub_unified_top_plate_row",
          "hub_cockpit_perimeter_frame",
          "hub_bottom_utility_dock",
          "hub_bottom_dock_divider_0",
          "hub_bottom_dock_divider_1",
          "hub_bottom_dock_divider_2",
          "hub_bottom_dock_divider_3",
          "hub_top_callsign_text",
          "hub_charged_ship_live_canvas",
          "hub_overwatch_portal_ring",
          "nexus_overwatch_telemetry_row",
          "hub_comms_unread_pill",
        ),
    )
    assertTrue(
      "Standalone stage HANGAR button label (hub_hangar_button_label) must be completely removed from the Hub stage",
      composeTestRule.onAllNodesWithTag("hub_hangar_button_label", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertAllTagsMutuallyNonOverlapping(HUB_MAIN_CORE_TAGS)

    // Verify full-perimeter cockpit frame and edge-to-edge 5-bay bottom cockpit dock span full root bounds,
    // legacy standalone bottom-panel image node is hard-purged, and all 5 stepped slots sit in one horizontal row
    val perimeterRootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val perimeterFrameNode =
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().first()
    val dockContainerNode =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "Legacy standalone bottom-dock panel image node (hub_bottom_panel_frame_img) must be hard-purged from Hub render path",
      composeTestRule.onAllNodesWithTag("hub_bottom_panel_frame_img", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val dockDens = dockContainerNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Full-perimeter Hub cockpit frame must anchor flush at root left & top edges (framePos=${perimeterFrameNode.positionInRoot}, rootPos=${perimeterRootNode.positionInRoot})",
      abs(perimeterFrameNode.positionInRoot.x - perimeterRootNode.positionInRoot.x) <= 2f * dockDens &&
        abs(perimeterFrameNode.positionInRoot.y - perimeterRootNode.positionInRoot.y) <= 2f * dockDens,
    )
    assertTrue(
      "Full-perimeter Hub cockpit frame must span full root width edge-to-edge (frame=${perimeterFrameNode.size.width}, root=${perimeterRootNode.size.width})",
      abs(perimeterFrameNode.size.width - perimeterRootNode.size.width) <= 4f * dockDens,
    )
    assertTrue(
      "Full-perimeter Hub cockpit frame must span full root height edge-to-edge (frame=${perimeterFrameNode.size.height}, root=${perimeterRootNode.size.height})",
      abs(perimeterFrameNode.size.height - perimeterRootNode.size.height) <= 4f * dockDens,
    )
    assertTrue(
      "5-bay bottom cockpit dock must span full root width edge-to-edge (dock=${dockContainerNode.size.width}, root=${perimeterRootNode.size.width})",
      abs(dockContainerNode.size.width - perimeterRootNode.size.width) <= 4f * dockDens,
    )
    val dockButtonYCenters = mutableListOf<Float>()
    HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
      val node = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val hDp = node.size.height / dens
      val wDp = node.size.width / dens
      assertTrue("Bottom dock button '$dockTag' height must be >= 55.5dp (was ${hDp}dp)", hDp >= 55.5f)
      assertTrue("Bottom dock button '$dockTag' width must be >= 48dp (was ${wDp}dp)", wDp >= 47.5f)
      assertTrue("Bottom dock button '$dockTag' must be wider than tall (${wDp}dp x ${hDp}dp)", wDp > hDp)
      val innerBayNode =
        composeTestRule.onAllNodesWithTag("${dockTag}_inner_bay", useUnmergedTree = true).fetchSemanticsNodes().first()
      val innerLeftInsetDp = (innerBayNode.positionInRoot.x - node.positionInRoot.x) / dens
      val innerRightInsetDp =
        ((node.positionInRoot.x + node.size.width) - (innerBayNode.positionInRoot.x + innerBayNode.size.width)) / dens
      val innerTopInsetDp = (innerBayNode.positionInRoot.y - node.positionInRoot.y) / dens
      val innerBottomInsetDp =
        ((node.positionInRoot.y + node.size.height) - (innerBayNode.positionInRoot.y + innerBayNode.size.height)) / dens
      assertTrue(
        "Inner bay bounds for '$dockTag' must exclude perimeter bevel seams symmetrically (L=${innerLeftInsetDp}dp R=${innerRightInsetDp}dp T=${innerTopInsetDp}dp B=${innerBottomInsetDp}dp)",
        innerLeftInsetDp >= 5.5f &&
          innerRightInsetDp >= 5.5f &&
          innerTopInsetDp >= 4.0f &&
          innerBottomInsetDp >= 4.0f &&
          abs(innerLeftInsetDp - innerRightInsetDp) <= 1.5f &&
          abs(innerTopInsetDp - innerBottomInsetDp) <= 1.5f,
      )
      val titleNode =
        composeTestRule.onAllNodesWithTag("${dockTag}_title", useUnmergedTree = true).fetchSemanticsNodes().first()
      val subtitleNode =
        composeTestRule.onAllNodesWithTag("${dockTag}_subtitle", useUnmergedTree = true).fetchSemanticsNodes().first()
      val contentStackNode =
        composeTestRule.onAllNodesWithTag("${dockTag}_content_stack", useUnmergedTree = true).fetchSemanticsNodes().first()
      val bayCenterXPx = node.positionInRoot.x + node.size.width * 0.5f
      val bayCenterYPx = node.positionInRoot.y + node.size.height * 0.5f
      val titleCenterXPx = titleNode.positionInRoot.x + titleNode.size.width * 0.5f
      val subtitleCenterXPx = subtitleNode.positionInRoot.x + subtitleNode.size.width * 0.5f
      val stackCenterYPx = contentStackNode.positionInRoot.y + contentStackNode.size.height * 0.5f
      assertTrue(
        "Bottom dock title for '$dockTag' must center horizontally inside its bay (delta=${abs(titleCenterXPx - bayCenterXPx) / dens}dp)",
        abs(titleCenterXPx - bayCenterXPx) <= 3.5f * dens,
      )
      assertTrue(
        "Bottom dock subtitle for '$dockTag' must center horizontally inside its bay (delta=${abs(subtitleCenterXPx - bayCenterXPx) / dens}dp)",
        abs(subtitleCenterXPx - bayCenterXPx) <= 10.5f * dens,
      )
      assertTrue(
        "Bottom dock content stack for '$dockTag' must center vertically inside its bay (delta=${abs(stackCenterYPx - bayCenterYPx) / dens}dp)",
        abs(stackCenterYPx - bayCenterYPx) <= 3.5f * dens,
      )
      assertTrue(
        "Bottom dock title and subtitle for '$dockTag' must sit strictly inside inner bay bounds",
        titleNode.positionInRoot.x >= innerBayNode.positionInRoot.x - 1f * dens &&
          titleNode.positionInRoot.x + titleNode.size.width <= innerBayNode.positionInRoot.x + innerBayNode.size.width + 1f * dens &&
          titleNode.positionInRoot.y >= innerBayNode.positionInRoot.y - 1f * dens &&
          titleNode.positionInRoot.y + titleNode.size.height <= innerBayNode.positionInRoot.y + innerBayNode.size.height + 1f * dens &&
          subtitleNode.positionInRoot.x >= innerBayNode.positionInRoot.x - 1f * dens &&
          subtitleNode.positionInRoot.x + subtitleNode.size.width <= innerBayNode.positionInRoot.x + innerBayNode.size.width + 1f * dens &&
          subtitleNode.positionInRoot.y >= innerBayNode.positionInRoot.y - 1f * dens &&
          subtitleNode.positionInRoot.y + subtitleNode.size.height <= innerBayNode.positionInRoot.y + innerBayNode.size.height + 1f * dens,
      )
      dockButtonYCenters.add(node.positionInRoot.y + node.size.height * 0.5f)
      val bayIdx = HUB_BOTTOM_DOCK_TAGS.indexOf(dockTag)
      val expectedBayMidXPx =
        perimeterRootNode.positionInRoot.x +
          perimeterRootNode.size.width * HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS[bayIdx]
      val bayMidXDeltaDp = abs(bayCenterXPx - expectedBayMidXPx) / dens
      assertTrue(
        "Bottom dock bay '$dockTag' (idx=$bayIdx) must anchor to measured 2688x1512 HUD Border X midpoint (delta=${bayMidXDeltaDp}dp)",
        bayMidXDeltaDp <= 4.5f,
      )
      val expectedBayMidYPx =
        perimeterRootNode.positionInRoot.y +
          perimeterRootNode.size.height * HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC
      val bayMidYDeltaDp = abs(bayCenterYPx - expectedBayMidYPx) / dens
      assertTrue(
        "Bottom dock bay '$dockTag' (idx=$bayIdx) must anchor near measured 2688x1512 HUD Border Y midpoint (delta=${bayMidYDeltaDp}dp)",
        bayMidYDeltaDp <= 9.0f,
      )
    }
    // Verify pure monospace auto-fit helper scales down on narrow bays, scales up on wide bays, and respects readable floor
    val narrowTitleSp = computeAutoFitMonospaceSp("PRACTICE / GUIDE", availableWidthDp = 96f, maxByHeightSp = 15f, minSp = 9.5f, maxSp = 15f)
    val wideTitleSp = computeAutoFitMonospaceSp("PRACTICE / GUIDE", availableWidthDp = 190f, maxByHeightSp = 15f, minSp = 9.5f, maxSp = 15f)
    assertTrue(
      "Auto-fit monospace typography must scale down on narrow widths ($narrowTitleSp) and scale up on wide widths ($wideTitleSp)",
      narrowTitleSp >= 9.5f && wideTitleSp > narrowTitleSp && wideTitleSp <= 15f,
    )
    val dockRowSpreadPx = (dockButtonYCenters.maxOrNull() ?: 0f) - (dockButtonYCenters.minOrNull() ?: 0f)
    assertTrue("All 5 bottom dock buttons must share one horizontal row (spread=${dockRowSpreadPx}px)", dockRowSpreadPx <= 4f)
    // Verify strictly left-to-right 5-bay bottom dock order: RESONANCE | HANGAR | SQUADRON | SYNDICATES | SUBSPACE COMMS
    val orderedDockCentersX =
      HUB_BOTTOM_DOCK_TAGS.map { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        node.positionInRoot.x + node.size.width * 0.5f
      }
    for (idx in 0 until orderedDockCentersX.lastIndex) {
      assertTrue(
        "Bottom dock bay ${HUB_BOTTOM_DOCK_TAGS[idx]} (${orderedDockCentersX[idx]}px) must sit strictly left of ${HUB_BOTTOM_DOCK_TAGS[idx + 1]} (${orderedDockCentersX[idx + 1]}px)",
        orderedDockCentersX[idx] < orderedDockCentersX[idx + 1],
      )
    }
    listOf(
      "RESONANCE",
      "HANGAR",
      "SQUADRON",
      "SYNDICATES",
      "SUBSPACE COMMS",
      "1/5 PILOTS",
    ).forEach { dockLabel ->
      assertTrue(
        "Bottom dock must render unclipped scaled label/subtitle '$dockLabel'",
        composeTestRule.onAllNodesWithText(dockLabel, substring = false, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
      )
    }
    assertTrue(
      "PRACTICE / GUIDE must be moved out of the 5-bay bottom dock into Helm Systems",
      composeTestRule.onAllNodesWithTag("nexus_btn_how_to_play", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithText("PRACTICE / GUIDE", substring = false, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    // Verify unread comms badge sits cleanly inside both the measured inner bay box and outer SUBSPACE COMMS bay bounds (clear of bevel seams)
    val commsSlotNode =
      composeTestRule.onAllNodesWithTag("nexus_node_subspace_comms", useUnmergedTree = true).fetchSemanticsNodes().first()
    val commsInnerBayNode =
      composeTestRule.onAllNodesWithTag("nexus_node_subspace_comms_inner_bay", useUnmergedTree = true).fetchSemanticsNodes().first()
    val unreadPillNode =
      composeTestRule.onAllNodesWithTag("hub_comms_unread_pill", useUnmergedTree = true).fetchSemanticsNodes().first()
    val commsDens = commsSlotNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    val unreadLeftInsetDp = (unreadPillNode.positionInRoot.x - commsSlotNode.positionInRoot.x) / commsDens
    val unreadRightInsetDp =
      ((commsSlotNode.positionInRoot.x + commsSlotNode.size.width) - (unreadPillNode.positionInRoot.x + unreadPillNode.size.width)) / commsDens
    val unreadTopInsetDp = (unreadPillNode.positionInRoot.y - commsSlotNode.positionInRoot.y) / commsDens
    val unreadBottomInsetDp =
      ((commsSlotNode.positionInRoot.y + commsSlotNode.size.height) - (unreadPillNode.positionInRoot.y + unreadPillNode.size.height)) / commsDens
    val unreadInnerLeftDp = (unreadPillNode.positionInRoot.x - commsInnerBayNode.positionInRoot.x) / commsDens
    val unreadInnerRightDp =
      ((commsInnerBayNode.positionInRoot.x + commsInnerBayNode.size.width) - (unreadPillNode.positionInRoot.x + unreadPillNode.size.width)) / commsDens
    val unreadInnerTopDp = (unreadPillNode.positionInRoot.y - commsInnerBayNode.positionInRoot.y) / commsDens
    val unreadInnerBottomDp =
      ((commsInnerBayNode.positionInRoot.y + commsInnerBayNode.size.height) - (unreadPillNode.positionInRoot.y + unreadPillNode.size.height)) / commsDens
    val unreadCenterXPx = unreadPillNode.positionInRoot.x + unreadPillNode.size.width * 0.5f
    val unreadCenterYPx = unreadPillNode.positionInRoot.y + unreadPillNode.size.height * 0.5f
    val commsSlotCenterXPx = commsSlotNode.positionInRoot.x + commsSlotNode.size.width * 0.5f
    val commsSlotCenterYPx = commsSlotNode.positionInRoot.y + commsSlotNode.size.height * 0.5f
    assertTrue(
      "Unread comms badge must stay inset well off SUBSPACE COMMS right seam (left=${unreadLeftInsetDp}dp, right=${unreadRightInsetDp}dp)",
      unreadLeftInsetDp >= 4f && unreadRightInsetDp >= 13.5f,
    )
    assertTrue(
      "Unread comms badge must sit inside upper-right interior off top seam (top=${unreadTopInsetDp}dp, bottom=${unreadBottomInsetDp}dp)",
      unreadTopInsetDp >= 7.5f && unreadBottomInsetDp >= 4f &&
        unreadCenterXPx > commsSlotCenterXPx && unreadCenterYPx < commsSlotCenterYPx,
    )
    assertTrue(
      "Unread comms badge must sit cleanly inside measured inner bay box (innerL=${unreadInnerLeftDp}dp innerR=${unreadInnerRightDp}dp innerT=${unreadInnerTopDp}dp innerB=${unreadInnerBottomDp}dp)",
      unreadInnerLeftDp >= 2f && unreadInnerRightDp >= 2f && unreadInnerTopDp >= 0f && unreadInnerBottomDp >= 2f,
    )
    assertNoTagOverlap("nexus_node_subspace_comms_title", "hub_comms_unread_pill")
    assertNoTagOverlap("nexus_node_subspace_comms_subtitle", "hub_comms_unread_pill")

    // Verify top-bar cleanup (redundant RESONANCE and PATCH LOG triggers removed) and symmetric safe-cutout insets on pilot identity & HELM SYSTEMS
    assertTrue(
      "Redundant top-bar RESONANCE trigger must be removed from TwinStageTopHeaderBar",
      composeTestRule.onAllNodesWithTag("nexus_top_account_telemetry", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Redundant top-bar PATCH LOG trigger must be removed from TwinStageTopHeaderBar",
      composeTestRule.onAllNodesWithTag("hub_dock_changelog_btn", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Redundant 'PATCH LOG' text must not appear on the main Rift Hub top bar",
      composeTestRule.onAllNodesWithText("PATCH LOG", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val cornerCallsignNode =
      composeTestRule.onAllNodesWithTag("nexus_top_callsign", useUnmergedTree = true).fetchSemanticsNodes().first()
    val cornerHelmNode =
      composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().first()
    val cornerRiftReadoutNode =
      composeTestRule.onAllNodesWithTag("nexus_overwatch_terminal_readout", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertEquals(
      "Top-left corner HELM SYSTEMS hitbox must appear exactly once on Rift Hub (never duplicated beneath HANGAR on stage)",
      1,
      composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().size,
    )
    assertTrue(
      "Top-left corner Helm Systems hitbox must expose accessible contentDescription = 'Helm Systems'",
      SemanticsProperties.ContentDescription in cornerHelmNode.config &&
        cornerHelmNode.config[SemanticsProperties.ContentDescription].any { it == "Helm Systems" },
    )
    assertEquals(
      "Pilot Dossier pocket (nexus_top_callsign) must appear exactly once on Rift Hub (top-left pocket)",
      1,
      composeTestRule.onAllNodesWithTag("nexus_top_callsign", useUnmergedTree = true).fetchSemanticsNodes().size,
    )
    val topLeftCornerInsetDp = (cornerCallsignNode.positionInRoot.x - perimeterRootNode.positionInRoot.x) / dockDens
    val topRightCornerInsetDp =
      ((perimeterRootNode.positionInRoot.x + perimeterRootNode.size.width) -
        (cornerRiftReadoutNode.positionInRoot.x + cornerRiftReadoutNode.size.width)) / dockDens
    assertTrue(
      "Top-left Pilot Dossier (${topLeftCornerInsetDp}dp) and top-right Rift Name (${topRightCornerInsetDp}dp) pockets must keep symmetric safe-cutout insets >= 23.5dp",
      topLeftCornerInsetDp >= 23.5f &&
        topRightCornerInsetDp >= 23.5f &&
        abs(topLeftCornerInsetDp - topRightCornerInsetDp) <= 2.5f,
    )
    assertTrue(
      "Top-left Pilot Dossier pocket height must be >= 48dp (was ${cornerCallsignNode.size.height / dockDens}dp)",
      cornerCallsignNode.size.height / dockDens >= 47.5f,
    )
    assertTrue(
      "Top-left Helm Systems corner hitbox width must be >= 48dp (was ${cornerHelmNode.size.width / dockDens}dp)",
      cornerHelmNode.size.width / dockDens >= 47.5f,
    )
    assertTrue(
      "Top-left Helm Systems corner hitbox height must be >= 48dp (was ${cornerHelmNode.size.height / dockDens}dp)",
      cornerHelmNode.size.height / dockDens >= 47.5f,
    )
    assertTrue(
      "Top-right Rift Name pocket height must be >= 48dp (was ${cornerRiftReadoutNode.size.height / dockDens}dp)",
      cornerRiftReadoutNode.size.height / dockDens >= 47.5f,
    )
    // Verify Top-Left Pilot Name + PILOT DOSSIER, stage HELM SYSTEMS (AUDIO & CODEX), and untouched Top-Right Active Rift Name + compact telemetry
    // sit 100% unclipped inside their bounds with zero hover boxes or decorative icon clutter
    val topCallsignTextNode =
      composeTestRule.onAllNodesWithTag("hub_top_callsign_text", useUnmergedTree = true).fetchSemanticsNodes().first()
    val topCallsignSubNode =
      composeTestRule.onAllNodesWithTag("hub_top_callsign_subtitle_text", useUnmergedTree = true).fetchSemanticsNodes().first()
    val topCallsignLabelText = topCallsignTextNode.config[SemanticsProperties.Text].joinToString("") { it.text }
    val chargedShipTitleText =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_name", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .first()
        .config[SemanticsProperties.Text]
        .joinToString("") { it.text }
    assertTrue(
      "Top-left pocket must show pilot callsign 'TESTPILOT' (never defaulting to ship name '$chargedShipTitleText', was '$topCallsignLabelText')",
      topCallsignLabelText == "TESTPILOT" && !topCallsignLabelText.equals(chargedShipTitleText, ignoreCase = true),
    )
    assertEquals(
      "resolveHubPilotIdentityLabel must preserve [DEV] GRATZDUDE syndicate tag + callsign",
      "[DEV] GRATZDUDE",
      resolveHubPilotIdentityLabel("GRATZDUDE", "DEV", activeShipTitle = "PULSAR", persistedFallbackCallsign = "COMMANDER"),
    )
    assertEquals(
      "resolveHubPilotIdentityLabel must reject HORIZON and recover real pilot callsign from fallback candidates",
      "[DEV] GRATZDUDE",
      resolveHubPilotIdentityLabel(
        rawCallsign = "HORIZON",
        rawSyndicateTag = "DEV",
        activeShipTitle = "PULSAR",
        persistedFallbackCallsign = "HORIZON",
        secondaryFallbackCallsigns = listOf("PULSAR", "GRATZDUDE"),
      ),
    )
    assertEquals(
      "resolveHubPilotIdentityLabel must never output HORIZON or a ship name even when all candidates are blocked placeholders",
      "COMMANDER",
      resolveHubPilotIdentityLabel(
        rawCallsign = "HORIZON",
        rawSyndicateTag = "NOVA",
        activeShipTitle = "PULSAR",
        persistedFallbackCallsign = "PULSAR",
        secondaryFallbackCallsigns = listOf("WEST HORIZON", "DRIFTER", "RFT-999999"),
      ),
    )
    assertEquals(
      "resolveHubPilotIdentityLabel must return real player syndicate + callsign",
      "[VEX] TESTPILOT",
      resolveHubPilotIdentityLabel("TESTPILOT", "VEX", activeShipTitle = "PULSAR", persistedFallbackCallsign = "COMMANDER"),
    )
    assertEquals(
      "resolveHubPilotIdentityLabel must omit non-player syndicate tags like NOVA/GUEST",
      "ACE_ZERO",
      resolveHubPilotIdentityLabel("ACE_ZERO", "NOVA", activeShipTitle = "PULSAR", persistedFallbackCallsign = "COMMANDER"),
    )
    assertEquals(
      "resolveHubPilotIdentityLabel must never default to a ship name like PULSAR and must fall back to persisted pilot callsign",
      "VANGUARD",
      resolveHubPilotIdentityLabel("PULSAR", "", activeShipTitle = "PULSAR", persistedFallbackCallsign = "VANGUARD"),
    )
    assertEquals(
      "resolveHubPilotIdentityLabel must fall back to COMMANDER when both raw and persisted callsigns are blank or ship names",
      "COMMANDER",
      resolveHubPilotIdentityLabel("  ", "NONE", activeShipTitle = "PULSAR", persistedFallbackCallsign = "PULSAR"),
    )
    val topRiftTitleNode =
      composeTestRule.onAllNodesWithTag("hub_top_rift_name_text", useUnmergedTree = true).fetchSemanticsNodes().first()
    val topRiftTelemetryNode =
      composeTestRule.onAllNodesWithTag("nexus_overwatch_telemetry_row", useUnmergedTree = true).fetchSemanticsNodes().first()
    val helmTextTolPx = 1.5f * dockDens
    listOf("hub_top_callsign_text" to topCallsignTextNode, "hub_top_callsign_subtitle_text" to topCallsignSubNode).forEach { (label, textNode) ->
      assertTrue(
        "$label must remain 100% unclipped inside top-left nexus_top_callsign bounds",
        textNode.positionInRoot.x >= cornerCallsignNode.positionInRoot.x - helmTextTolPx &&
          textNode.positionInRoot.x + textNode.size.width <= cornerCallsignNode.positionInRoot.x + cornerCallsignNode.size.width + helmTextTolPx &&
          textNode.positionInRoot.y >= cornerCallsignNode.positionInRoot.y - helmTextTolPx &&
          textNode.positionInRoot.y + textNode.size.height <= cornerCallsignNode.positionInRoot.y + cornerCallsignNode.size.height + helmTextTolPx,
      )
    }
    listOf("hub_top_rift_name_text" to topRiftTitleNode, "nexus_overwatch_telemetry_row" to topRiftTelemetryNode).forEach { (label, textNode) ->
      assertTrue(
        "$label must remain 100% unclipped inside top-right nexus_overwatch_terminal_readout bounds",
        textNode.positionInRoot.x >= cornerRiftReadoutNode.positionInRoot.x - helmTextTolPx &&
          textNode.positionInRoot.x + textNode.size.width <= cornerRiftReadoutNode.positionInRoot.x + cornerRiftReadoutNode.size.width + helmTextTolPx &&
          textNode.positionInRoot.y >= cornerRiftReadoutNode.positionInRoot.y - helmTextTolPx &&
          textNode.positionInRoot.y + textNode.size.height <= cornerRiftReadoutNode.positionInRoot.y + cornerRiftReadoutNode.size.height + helmTextTolPx,
      )
    }
    listOf(
      "hub_helm_systems_title_text",
      "hub_helm_systems_subtitle_text",
      "hub_helm_systems_icon",
      "hub_account_kd_icon",
      "hub_ship_kd_icon",
      "hub_charged_ship_historic_ratio_text",
    ).forEach { removedTag ->
      assertTrue(
        "Removed stage Helm / icon / K/D node '$removedTag' must not appear on main Rift Hub",
        composeTestRule.onAllNodesWithTag(removedTag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
    }
    // Verify Shard Store (999) readout/button is removed from the main Rift Hub top bar & surface
    assertTrue(
      "Main-screen Shard Store pod (nexus_top_shards) must be removed from main Rift Hub top bar",
      composeTestRule.onAllNodesWithTag("nexus_top_shards", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Main-screen Shard Store icon (hub_shard_store_icon) must be removed from main Rift Hub",
      composeTestRule.onAllNodesWithTag("hub_shard_store_icon", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Main-screen 'SHARD STORE' text must not appear on the main Rift Hub surface",
      composeTestRule.onAllNodesWithText("SHARD STORE", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Main-screen Shard Store '999' treasury readout must not appear on the main Rift Hub surface",
      composeTestRule.onAllNodesWithText("999", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    // Verify 5 bottom dock bays are symmetrically centered inside the cockpit perimeter frame
    val firstBayNode =
      composeTestRule.onAllNodesWithTag(HUB_BOTTOM_DOCK_TAGS.first(), useUnmergedTree = true).fetchSemanticsNodes().first()
    val lastBayNode =
      composeTestRule.onAllNodesWithTag(HUB_BOTTOM_DOCK_TAGS.last(), useUnmergedTree = true).fetchSemanticsNodes().first()
    val dockLeftInsetDp = (firstBayNode.positionInRoot.x - perimeterRootNode.positionInRoot.x) / dockDens
    val dockRightInsetDp =
      ((perimeterRootNode.positionInRoot.x + perimeterRootNode.size.width) -
        (lastBayNode.positionInRoot.x + lastBayNode.size.width)) / dockDens
    assertTrue(
      "Bottom 5-bay dock left (${dockLeftInsetDp}dp) and right (${dockRightInsetDp}dp) frame insets must stay symmetric",
      abs(dockLeftInsetDp - dockRightInsetDp) <= 2.5f && dockLeftInsetDp >= 12f && dockRightInsetDp >= 12f,
    )

    assertNoTagOverlap("hub_bottom_utility_dock", "hub_charged_ship_showcase")
    assertNoTagOverlap("hub_bottom_utility_dock", "nexus_node_helm_systems")
    assertNoTagOverlap("nexus_top_callsign", "nexus_scoop_window_identifier")
    assertTrue(
      "Separate bottom-middle RIFT MODES button (hub_overwatch_rift_selector_btn) must be removed from main Rift Hub",
      composeTestRule.onAllNodesWithTag("hub_overwatch_rift_selector_btn", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "ENTER RIFT must stay hidden by default before CONVERGENCE is tapped to open Rift Intel",
      composeTestRule.onAllNodesWithTag("nexus_node_convergence_gate", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithText("ENTER RIFT", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    // Verify responsive stage layout by aspect ratio (widescreen phone middle controls vs squarer 8.8-inch tablet vertical stack)
    val hubRootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val portalRingNode =
      composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().first()
    val portalDensity = portalRingNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    val portalDiameterDp = minOf(portalRingNode.size.width, portalRingNode.size.height) / portalDensity
    val rootWidthDp = hubRootNode.size.width / portalDensity
    val rootHeightDp = hubRootNode.size.height / portalDensity
    val isTabletStage = (rootWidthDp / rootHeightDp.coerceAtLeast(1f)) < 1.76f || rootHeightDp >= 560f
    val rootMidXPx = hubRootNode.positionInRoot.x + hubRootNode.size.width * 0.5f
    val rootRightPx = hubRootNode.positionInRoot.x + hubRootNode.size.width
    val minExpectedPortalDp = if (isTabletStage) 320f else 310f
    assertTrue(
      "Circular Overwatch portal diameter must be >= ${minExpectedPortalDp}dp (was ${portalDiameterDp}dp at ${rootWidthDp}x${rootHeightDp}dp)",
      portalDiameterDp >= minExpectedPortalDp,
    )
    val portalRightShiftFromMidDp = (portalRingNode.positionInRoot.x - rootMidXPx) / portalDensity
    assertTrue(
      "Right-stage Overwatch ring must shift cleanly right past screen midpoint (shift=${portalRightShiftFromMidDp}dp)",
      portalRightShiftFromMidDp >= 26f,
    )
    assertTrue(
      "Right-stage Overwatch ring must stay inside right screen boundary with zero rim clipping (ringRight=${portalRingNode.positionInRoot.x + portalRingNode.size.width}, rootRight=$rootRightPx)",
      portalRingNode.positionInRoot.x + portalRingNode.size.width <= rootRightPx + 2f * portalDensity,
    )
    val portalCenterXPx = portalRingNode.positionInRoot.x + portalRingNode.size.width * 0.5f

    assertNoTagOverlap("nexus_overwatch_terminal_readout", "nexus_scoop_window_identifier")
    assertNoTagOverlap("hub_overwatch_portal_ring", "nexus_scoop_window_identifier")
    assertNoTagOverlap("hub_overwatch_portal_ring", "hub_bottom_utility_dock")
    assertNoTagOverlap("hub_overwatch_portal_ring", "hub_charged_ship_showcase")
    assertNoTagOverlap("hub_overwatch_portal_ring", "hub_charged_ship_live_canvas")
    assertNoTagOverlap("hub_overwatch_portal_ring", "nexus_node_hangar_deck")
    assertNoTagOverlap("hub_overwatch_portal_ring", "nexus_node_helm_systems")
    assertNoTagOverlap("hub_overwatch_portal_ring", "nexus_top_callsign")
    assertCircleClearOfRect("hub_overwatch_portal_ring", "nexus_overwatch_terminal_readout", minClearanceDp = 6f)

    // Verify unpacked integrated Overwatch perimeter frame is active and ALL legacy procedural borders,
    // separate bottom dock slabs, standalone top plate, and duplicate procedural Overwatch bezel are suppressed
    assertTrue(
      "Unpacked integrated bg_hub_overwatch_cockpit_shell_3d image must be active (hub_cockpit_perimeter_frame)",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isNotEmpty(),
    )
    assertTrue(
      "Legacy procedural outer perimeter border fallback must be suppressed when integrated frame is active",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame_fallback", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Separate fallback bottom dock backing/slabs must be suppressed when integrated frame is active",
      composeTestRule.onAllNodesWithTag("hub_bottom_dock_fallback_backing", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Integrated Overwatch aperture canvas must be active when bg_hub_overwatch_cockpit_shell_3d is validated",
      composeTestRule.onAllNodesWithTag("hub_overwatch_integrated_aperture_canvas", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isNotEmpty(),
    )
    assertTrue(
      "Legacy duplicate procedural Overwatch bezel canvas must be suppressed when integrated frame is active",
      composeTestRule.onAllNodesWithTag("hub_overwatch_legacy_bezel_canvas", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    NexusCoreNode.values().forEach { node ->
      val expectedShow = node != NexusCoreNode.SUBSPACE_COMMS
      assertEquals(
        "Integrated Overwatch frame visibility policy mismatch for $node",
        expectedShow,
        HubOverwatchFramePolicy.shouldShowIntegratedPerimeterFrame(node),
      )
    }
    assertTrue(
      "Bezel suppression must engage on ORBITAL_HUB when Low Graphics is OFF and perimeter frame is valid",
      HubOverwatchFramePolicy.shouldSuppressLegacyOverwatchBezel(NexusCoreNode.ORBITAL_HUB, lowGraphics = false, hasValidatedPerimeterPainter = true),
    )
    assertFalse(
      "Low Graphics mode must preserve procedural Overwatch bezel fallback",
      HubOverwatchFramePolicy.shouldSuppressLegacyOverwatchBezel(NexusCoreNode.ORBITAL_HUB, lowGraphics = true, hasValidatedPerimeterPainter = true),
    )
    assertFalse(
      "Missing/invalid perimeter frame must preserve procedural Overwatch bezel fallback",
      HubOverwatchFramePolicy.shouldSuppressLegacyOverwatchBezel(NexusCoreNode.ORBITAL_HUB, lowGraphics = false, hasValidatedPerimeterPainter = false),
    )
    assertFalse(
      "SUBSPACE COMMS must never activate the integrated Overwatch frame",
      HubOverwatchFramePolicy.shouldSuppressLegacyOverwatchBezel(NexusCoreNode.SUBSPACE_COMMS, lowGraphics = false, hasValidatedPerimeterPainter = true),
    )

    // Verify Overwatch aperture renders as a strict 1:1 circle anchored cleanly inside the integrated right-side ring housing
    val shellGeom =
      HubResponsiveStageLayout.computeOverwatchShellGeometry(
        rootWidthDp = rootWidthDp,
        rootHeightDp = rootHeightDp,
      )
    assertTrue(
      "Overwatch ring must stay a strict 1:1 circle (w=${portalRingNode.size.width / portalDensity}dp, h=${portalRingNode.size.height / portalDensity}dp)",
      abs(portalRingNode.size.width - portalRingNode.size.height) <= 2.0f * portalDensity,
    )
    val expectedApertureCenterXPx = hubRootNode.positionInRoot.x + shellGeom.ringApertureCenterXDp * portalDensity
    val expectedApertureCenterYPx = hubRootNode.positionInRoot.y + shellGeom.ringApertureCenterYDp * portalDensity
    val portalCenterYPx = portalRingNode.positionInRoot.y + portalRingNode.size.height * 0.5f
    assertTrue(
      "Live Overwatch radar must anchor cleanly inside the 1:1 right-side ring aperture (dx=${abs(portalCenterXPx - expectedApertureCenterXPx) / portalDensity}dp, dy=${abs(portalCenterYPx - expectedApertureCenterYPx) / portalDensity}dp)",
      abs(portalCenterXPx - expectedApertureCenterXPx) <= 4.0f * portalDensity &&
        abs(portalCenterYPx - expectedApertureCenterYPx) <= 6.0f * portalDensity,
    )

    // Verify 1:1 circularity, CONVERGENCE-driven floating top pockets, ring webbing trim, & removed bottom bulkhead strip across 16:9 phone, 20:9 ultrawide, and 16:10 tablet
    run {
      val phone16x9 = HubResponsiveStageLayout.computeOverwatchShellGeometry(960f, 540f)
      val ultrawide20x9 = HubResponsiveStageLayout.computeOverwatchShellGeometry(1200f, 540f)
      val tablet16x10 = HubResponsiveStageLayout.computeOverwatchShellGeometry(960f, 600f)

      listOf(
        Triple("16:9 phone", phone16x9, 65f),
        Triple("20:9 ultrawide", ultrawide20x9, 65f),
        Triple("16:10 tablet", tablet16x10, 70f),
      ).forEach { (label, g, topBarH) ->
        assertTrue(
          "$label top-right CONVERGENCE pocket center X (${g.topRightPocketCenterXDp}dp) must align directly above Overwatch ring center X (${g.ringApertureCenterXDp}dp)",
          abs(g.topRightPocketCenterXDp - g.ringApertureCenterXDp) <= 1.0f,
        )
        assertTrue(
          "$label top-center RIFT HUB pocket must stay centered at 50% width",
          abs(g.topCenterPocketCenterXDp - g.rootWidthDp * 0.5f) <= 0.5f,
        )
        assertTrue(
          "$label top pockets must stay cleanly ordered with non-overlapping margins",
          g.topLeftPocketLeftDp >= 15f &&
            g.topLeftPocketLeftDp + g.topLeftPocketWidthDp <= g.topCenterPocketLeftDp - 5f &&
            g.topCenterPocketLeftDp + g.topCenterPocketWidthDp <= g.topRightPocketLeftDp - 5f &&
            g.topRightPocketLeftDp + g.topRightPocketWidthDp <= g.rootWidthDp - 15f,
        )
        val ringWidthRatio = (g.ringOuterRightDp - g.ringOuterLeftDp) / (g.ringBodyBottomDp - g.ringBodyTopDp)
        val expectedRingRatio = HubPerimeterBayAnchors.SHELL_RING_SLICE_WIDTH_PX / HubPerimeterBayAnchors.SHELL_RING_SLICE_HEIGHT_PX
        assertTrue(
          "$label Overwatch shell ring slice must preserve exact 1:1 uniform scale (ratio=$ringWidthRatio, expected=$expectedRingRatio)",
          abs(ringWidthRatio - expectedRingRatio) <= 0.005f,
        )
        // Verify Overwatch ring's full curved lower arc (down to y=640px) meets the 5-bay bottom dock cleanly with zero straight horizontal cutout line or seam patch
        assertTrue(
          "$label Overwatch ring bottom (${g.ringBodyBottomDp}dp) must clear the ring's curved lower arc (sliceBottom=${HubPerimeterBayAnchors.SHELL_RING_SLICE_BOTTOM_PX}px) and meet the 5-bay bottom dock top (${g.bottomDockTopDp}dp) cleanly",
          HubPerimeterBayAnchors.SHELL_RING_SLICE_BOTTOM_PX >= 640f &&
            HubPerimeterBayAnchors.SHELL_BOTTOM_DOCK_START_Y_PX >= 640f &&
            abs(HubPerimeterBayAnchors.SHELL_RING_SLICE_BOTTOM_PX - HubPerimeterBayAnchors.SHELL_BOTTOM_DOCK_START_Y_PX) <= 0.5f &&
            abs(g.bottomDockTopDp - g.ringBodyBottomDp) <= 1.5f &&
            (g.ringApertureCenterYDp + g.ringApertureDiameterDp * 0.5f) < (g.ringBodyBottomDp - 16f),
        )
        // Verify zero horizontal step misalignment at y=86 between Top-Right block & Ring Slice AND between Top-Left block & Left Pillar
        val expectedTopRightToRingDelta =
          (HubPerimeterBayAnchors.SHELL_TOP_RIGHT_BLOCK_START_PX - HubPerimeterBayAnchors.SHELL_RING_SLICE_START_X_PX) * g.ringScale
        assertTrue(
          "$label Top-Right block must align with Ring Slice at y=86 with zero horizontal step (delta=${abs((g.topRightBlockLeftDp - g.ringOuterLeftDp) - expectedTopRightToRingDelta)}dp)",
          abs((g.topRightBlockLeftDp - g.ringOuterLeftDp) - expectedTopRightToRingDelta) <= 0.5f,
        )
        assertTrue(
          "$label Left Pillar must match Top-Left horizontal ringScale at y=86 with zero horizontal step (actual=${g.leftPillarRightDp}dp, expected=${HubPerimeterBayAnchors.SHELL_LEFT_PILLAR_WIDTH_PX * g.ringScale}dp)",
          abs(g.leftPillarRightDp - HubPerimeterBayAnchors.SHELL_LEFT_PILLAR_WIDTH_PX * g.ringScale) <= 0.5f,
        )
        // Verify compact floating top pockets scale from CONVERGENCE reference with >= 48dp touch targets and zero top/bottom clipping
        val floating =
          HubResponsiveStageLayout.computeFloatingTopPocketsLayout(
            shellGeom = g,
            topBarHeightDp = topBarH,
            pilotIdentityLabel = "[DEV] GRATZDUDE",
            headerStatusText = "SYNCED • v1.0.$CURRENT_RIFT_BUILD_VERSION",
            activeRiftTitle = "CONVERGENCE",
            telemetrySampleText = "03:00 • 100 • 1 PILOT",
            fontScale = 1.0f,
          )
        assertTrue(
          "$label compact top pockets must scale from CONVERGENCE reference (${floating.referenceConvergenceWidthDp}x${floating.referenceConvergenceHeightDp}dp, scale=${floating.referenceScale}) with >= 48dp touch targets and zero top/bottom clipping",
          floating.referenceConvergenceHeightDp >= 48f &&
            floating.slotHeightDp >= 48f &&
            floating.slotTopYDp >= 1.5f &&
            floating.slotTopYDp + floating.slotHeightDp <= topBarH + 0.5f &&
            abs(floating.leftPocketWidthDp - floating.referenceConvergenceWidthDp) <= 1.0f &&
            floating.centerPocketWidthDp >= floating.referenceConvergenceWidthDp - 0.5f &&
            floating.leftTitleSp in 8.8f..floating.referenceTitleSp + 0.01f &&
            floating.centerTitleSp >= floating.referenceTitleSp,
        )
      }
      val tabletRingWidthShare = (tablet16x10.ringOuterRightDp - tablet16x10.ringOuterLeftDp) / tablet16x10.rootWidthDp
      assertTrue(
        "8.8-inch 16:10 tablet Overwatch ring must expand vertically into right stage (dia=${tablet16x10.ringApertureDiameterDp}dp, widthShare=$tabletRingWidthShare)",
        tablet16x10.ringApertureDiameterDp >= 355f &&
          tablet16x10.ringApertureDiameterDp > phone16x9.ringApertureDiameterDp + 25f &&
          tabletRingWidthShare in 0.45f..0.52f,
      )
      val ultrawideLeftStageShare = ultrawide20x9.ringOuterLeftDp / ultrawide20x9.rootWidthDp
      assertTrue(
        "20:9 ultrawide phone must anchor circular Overwatch ring toward right side, leaving generous left-stage room (leftShare=$ultrawideLeftStageShare)",
        ultrawideLeftStageShare >= 0.60f && ultrawide20x9.ringOuterRightDp == ultrawide20x9.rootWidthDp,
      )
    }

    // Verify tablet vertical Overwatch ring expansion and top-left circular Helm Systems corner hitbox alignment
    if (isTabletStage) {
      assertTrue(
        "8.8-inch tablet live Overwatch ring must expand cleanly into available vertical space (was ${portalDiameterDp}dp)",
        portalDiameterDp >= 350f,
      )
    }
    run {
      val helmBtnNode =
        composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().first()
      val callsignBtnNode =
        composeTestRule.onAllNodesWithTag("nexus_top_callsign", useUnmergedTree = true).fetchSemanticsNodes().first()
      val helmLeftDp = (helmBtnNode.positionInRoot.x - hubRootNode.positionInRoot.x) / portalDensity
      val helmTopDp = (helmBtnNode.positionInRoot.y - hubRootNode.positionInRoot.y) / portalDensity
      val helmRightDp = (helmBtnNode.positionInRoot.x + helmBtnNode.size.width - hubRootNode.positionInRoot.x) / portalDensity
      val helmBottomDp = (helmBtnNode.positionInRoot.y + helmBtnNode.size.height - hubRootNode.positionInRoot.y) / portalDensity
      val visibleGearRightDp = HubPerimeterBayAnchors.SHELL_TOP_LEFT_HELM_ICON_RIGHT_PX * shellGeom.ringScale
      val visibleGearBottomDp = HubPerimeterBayAnchors.SHELL_TOP_LEFT_HELM_ICON_BOTTOM_PX * shellGeom.scaleY
      val callsignLeftDp = (callsignBtnNode.positionInRoot.x - hubRootNode.positionInRoot.x) / portalDensity
      assertTrue(
        "Top-left Helm Systems hitbox must anchor at corner (0, 0) and cover the ENTIRE visible gear/rift button (bounds=${helmLeftDp},${helmTopDp}..${helmRightDp},${helmBottomDp}dp, visibleGearRight=${visibleGearRightDp}dp, visibleGearBottom=${visibleGearBottomDp}dp, callsignLeft=${callsignLeftDp}dp)",
        helmLeftDp <= 1.0f &&
          helmTopDp <= 1.0f &&
          helmRightDp >= minOf(visibleGearRightDp, callsignLeftDp - 4.0f) - 1.0f &&
          helmBottomDp >= visibleGearBottomDp - 1.0f &&
          helmRightDp <= callsignLeftDp - 3.5f,
      )
      assertNoTagOverlap("nexus_node_helm_systems", "nexus_top_callsign")
      assertNoTagOverlap("nexus_node_helm_systems", "nexus_scoop_window_identifier")
      assertNoTagOverlap("nexus_node_helm_systems", "nexus_overwatch_terminal_readout")
      assertNoTagOverlap("nexus_node_helm_systems", "hub_charged_ship_showcase")
      // Verify curved-phone displayCutout keeps full outer-edge coverage anchored at (0, 0), >= 48dp inside safe area, and zero Pilot Dossier overlap
      val cutoutHitbox =
        HubResponsiveStageLayout.computeTopLeftHelmHitbox(
          shellGeom = shellGeom,
          topBarHeightDp = if (isTabletStage) 70f else 65f,
          cutoutLeftDp = 28f,
        )
      assertTrue("Cutout-adjusted Helm hitbox must anchor flush at (0, 0) for curved-phone corner touches", cutoutHitbox.leftDp == 0f && cutoutHitbox.topDp == 0f)
      assertTrue("Cutout-adjusted Helm hitbox must stay >= 48dp wide/tall", cutoutHitbox.widthDp >= 48f && cutoutHitbox.heightDp >= 48f)
      assertTrue(
        "Cutout-adjusted Helm hitbox must extend >= 48dp past left displayCutout while staying clear of Pilot Dossier",
        cutoutHitbox.rightDp >= minOf(28f + 48f, shellGeom.topLeftPocketLeftDp - 4f) &&
          cutoutHitbox.rightDp <= shellGeom.topLeftPocketLeftDp - 3.9f,
      )
    }

    // Verify all 8 cockpit text containers keep >= 48dp touch targets & align within 2% of their physical dead-centers (adapting top side pockets cleanly when tablet ring expands)
    run {
      val rootW = hubRootNode.size.width.toFloat().coerceAtLeast(1f)
      val rootH = hubRootNode.size.height.toFloat().coerceAtLeast(1f)
      val rootX0 = hubRootNode.positionInRoot.x
      val rootY0 = hubRootNode.positionInRoot.y
      val topLeftTargetX = if (isTabletStage) shellGeom.topLeftPocketCenterXDp / rootWidthDp else 0.212f
      val topRightTargetX = if (isTabletStage) shellGeom.topRightPocketCenterXDp / rootWidthDp else 0.788f
      val deadCenterTargets =
        listOf(
          Triple("nexus_top_callsign", topLeftTargetX, 0.057f),
          Triple("nexus_scoop_window_identifier", 0.500f, 0.057f),
          Triple("nexus_overwatch_terminal_readout", topRightTargetX, 0.057f),
          Triple("nexus_node_resonance", HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS[0], HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC),
          Triple("nexus_node_hangar_deck", HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS[1], HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC),
          Triple("nexus_top_wing", HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS[2], HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC),
          Triple("nexus_top_syn", HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS[3], HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC),
          Triple("nexus_node_subspace_comms", HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS[4], HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC),
        )
      deadCenterTargets.forEach { (tag, targetXFrac, targetYFrac) ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val nodeDens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        val wDp = node.size.width / nodeDens
        val hDp = node.size.height / nodeDens
        assertTrue("Cockpit container '$tag' must keep >= 48dp touch target (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
        val actualXFrac = (node.positionInRoot.x + node.size.width * 0.5f - rootX0) / rootW
        val actualYFrac = (node.positionInRoot.y + node.size.height * 0.5f - rootY0) / rootH
        val dxFrac = abs(actualXFrac - targetXFrac)
        val dyFrac = abs(actualYFrac - targetYFrac)
        assertTrue(
          "Cockpit container '$tag' dead-center (${actualXFrac}W, ${actualYFrac}H) must align within 2% of target (${targetXFrac}W, ${targetYFrac}H) [dx=${dxFrac}, dy=${dyFrac}]",
          dxFrac <= 0.02f && dyFrac <= 0.02f,
        )
      }
    }

    assertTrue(
      "Removed 'LIVE SECTOR' text must not appear on main Rift Hub",
      composeTestRule.onAllNodesWithText("LIVE SECTOR", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val topLabelNode =
      composeTestRule.onAllNodesWithTag("nexus_overwatch_terminal_readout", useUnmergedTree = true).fetchSemanticsNodes().first()
    val topLabelHeightDp = topLabelNode.size.height / portalDensity
    val topLabelWidthDp = topLabelNode.size.width / portalDensity
    assertTrue("Top-right active Rift pocket height must be >= 48dp (was ${topLabelHeightDp}dp)", topLabelHeightDp >= 47.5f)
    assertTrue(
      "Top-right active Rift pocket width must be >= 180dp (was ${topLabelWidthDp}dp)",
      topLabelWidthDp >= 180f,
    )
    val topTelemetryRowNode =
      composeTestRule.onAllNodesWithTag("nexus_overwatch_telemetry_row", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "Compact telemetry row (timer, Resonance, pilots) must sit inside top-right nexus_overwatch_terminal_readout below active Rift name",
      topTelemetryRowNode.positionInRoot.y >= topLabelNode.positionInRoot.y - 2f * portalDensity &&
        topTelemetryRowNode.positionInRoot.y + topTelemetryRowNode.size.height <=
          topLabelNode.positionInRoot.y + topLabelNode.size.height + 2f * portalDensity &&
        topTelemetryRowNode.positionInRoot.y >= topRiftTitleNode.positionInRoot.y + topRiftTitleNode.size.height - 2f * portalDensity,
    )

    val riftHubNode =
      composeTestRule.onAllNodesWithTag("nexus_scoop_window_identifier", useUnmergedTree = true).fetchSemanticsNodes().first()
    val topPlateContainerNode =
      composeTestRule.onAllNodesWithTag("hub_unified_top_plate_container", useUnmergedTree = true).fetchSemanticsNodes().first()
    val unifiedTopPlateRowNode =
      composeTestRule.onAllNodesWithTag("hub_unified_top_plate_row", useUnmergedTree = true).fetchSemanticsNodes().first()
    val riftHubHeightDp = riftHubNode.size.height / portalDensity
    val riftHubWidthDp = riftHubNode.size.width / portalDensity
    val expectedCenterWidthDp = shellGeom.topCenterPocketWidthDp
    assertTrue("Flush top-center RIFT HUB slot height must be >= 48dp and <= 58dp (was ${riftHubHeightDp}dp)", riftHubHeightDp in 47.5f..58f)
    assertTrue(
      "Flush top-center RIFT HUB slot width (${riftHubWidthDp}dp) must match HUD Border center letterbox (${expectedCenterWidthDp}dp) without enlarged hover box",
      abs(riftHubWidthDp - expectedCenterWidthDp) <= 4.0f,
    )
    val riftHubCenterXPx = riftHubNode.positionInRoot.x + riftHubNode.size.width * 0.5f
    val riftHubCenterYPx = riftHubNode.positionInRoot.y + riftHubNode.size.height * 0.5f
    val expectedTopCenterXPx = hubRootNode.positionInRoot.x + shellGeom.topCenterPocketCenterXDp * portalDensity
    val expectedTopCenterYPx = hubRootNode.positionInRoot.y + shellGeom.topCenterPocketMidYDp * portalDensity
    assertTrue(
      "Top-center RIFT HUB pocket must anchor to exact border center letterbox X midpoint (delta=${abs(riftHubCenterXPx - expectedTopCenterXPx) / portalDensity}dp)",
      abs(riftHubCenterXPx - expectedTopCenterXPx) <= 3.0f * portalDensity,
    )
    assertTrue(
      "Top-center RIFT HUB pocket must anchor flush to border center letterbox Y midpoint (delta=${abs(riftHubCenterYPx - expectedTopCenterYPx) / portalDensity}dp)",
      abs(riftHubCenterYPx - expectedTopCenterYPx) <= 4.0f * portalDensity,
    )
    assertEquals(
      "RIFT HUB header title must appear exactly once (zero right-side duplicate)",
      1,
      composeTestRule.onAllNodesWithText("RIFT HUB", substring = false, useUnmergedTree = true).fetchSemanticsNodes().size,
    )
    assertTrue(
      "Legacy standalone top plate node must be hard-purged from main Rift Hub",
      composeTestRule.onAllNodesWithTag("hub_top_plate_frame_img", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val appCtx = ApplicationProvider.getApplicationContext<android.content.Context>()
    listOf(
      "bg_hub_overwatch_cockpit_shell_3d",
      "ic_hub_rift_shard_3d",
      "ic_hub_account_kd_crest_3d",
      "ic_hub_ship_kd_crest_3d",
      "ic_hub_helm_systems_3d",
    ).forEach { drawableName ->
      assertTrue(
        "Authored Hub drawable '$drawableName' must resolve in res/drawable-nodpi",
        appCtx.resources.getIdentifier(drawableName, "drawable", appCtx.packageName) != 0,
      )
    }
    assertEquals(
      "Retired old perimeter border drawable must be deleted from res/drawable-nodpi",
      0,
      appCtx.resources.getIdentifier("bg_hub_cockpit_perimeter_frame_3d", "drawable", appCtx.packageName),
    )
    // Verify safe perimeter frame downsampling, fallback gating (lowGraphics || hudBorderBitmap == null), & transparent-center validation
    assertEquals(
      "3072x4080 asset must downsample by inSampleSize=2 to stay <= 2048px",
      2,
      HubPerimeterFrameValidationCache.computeSafePerimeterSampleSize(3072, 4080, 2048),
    )
    assertEquals(
      "2688x1512 16:9 HUD Border must decode at native full resolution (inSampleSize=1) under 2800px cap",
      1,
      HubPerimeterFrameValidationCache.computeSafePerimeterSampleSize(2688, 1512, 2800),
    )
    assertTrue(
      "2688x1512 transparent-center HUD Border must validate as active",
      HubPerimeterFrameValidationCache.evaluatePerimeterBitmapForHud(2688, 1512, 0, 0, 0),
    )
    assertFalse(
      "Opaque-center bitmap must safely fall back",
      HubPerimeterFrameValidationCache.evaluatePerimeterBitmapForHud(1536, 2040, 255, 255, 255),
    )
    val dummyBorderPainter = androidx.compose.ui.graphics.painter.ColorPainter(androidx.compose.ui.graphics.Color.Transparent)
    assertFalse(
      "Active HUD Border with Low Graphics OFF must bypass minimal fallback",
      HubPerimeterFrameValidationCache.shouldUseProceduralFallback(lowGraphics = false, hudBorderPainter = dummyBorderPainter),
    )
    assertTrue(
      "Low Graphics ON must always engage calm minimal fallback",
      HubPerimeterFrameValidationCache.shouldUseProceduralFallback(lowGraphics = true, hudBorderPainter = dummyBorderPainter),
    )
    assertTrue(
      "Null HUD Border bitmap must engage calm minimal fallback",
      HubPerimeterFrameValidationCache.shouldUseProceduralFallback(lowGraphics = false, hudBorderPainter = null),
    )
    val perimeterResId = appCtx.resources.getIdentifier("bg_hub_overwatch_cockpit_shell_3d", "drawable", appCtx.packageName)
    val resolvedPerimeterPainter = HubPerimeterFrameValidationCache.getOrResolve(appCtx, perimeterResId, lowGraphics = false)
    val perimeterStatus = HubPerimeterFrameValidationCache.lastResolutionStatus
    println(
      "RIFT_HUD_BORDER_DIAGNOSTIC: resId=$perimeterResId raw=${HubPerimeterFrameValidationCache.lastRawWidth}x${HubPerimeterFrameValidationCache.lastRawHeight} " +
        "decoded=${HubPerimeterFrameValidationCache.lastDecodedWidth}x${HubPerimeterFrameValidationCache.lastDecodedHeight} " +
        "sample=${HubPerimeterFrameValidationCache.lastSampleSize} centerAlpha=${HubPerimeterFrameValidationCache.lastCenterAlpha} " +
        "leftAlpha=${HubPerimeterFrameValidationCache.lastLeftMidAlpha} rightAlpha=${HubPerimeterFrameValidationCache.lastRightMidAlpha} " +
        "rawBitmapNonNull=${HubPerimeterFrameValidationCache.lastDecodedRawBitmapNonNull} activeForHud=${HubPerimeterFrameValidationCache.lastIsActiveForHud} status=$perimeterStatus"
    )
    assertTrue(
      "bg_hub_overwatch_cockpit_shell_3d must resolve to a non-null active landscape transparent-center HUD Border painter (status='$perimeterStatus')",
      resolvedPerimeterPainter != null &&
        perimeterStatus.startsWith("DECODED_VALID_PERIMETER_FRAME") &&
        HubPerimeterFrameValidationCache.lastDecodedRawBitmapNonNull &&
        HubPerimeterFrameValidationCache.lastIsActiveForHud &&
        HubPerimeterFrameValidationCache.lastRawWidth >= 1280 &&
        HubPerimeterFrameValidationCache.lastRawHeight >= 720 &&
        HubPerimeterFrameValidationCache.lastRawWidth > HubPerimeterFrameValidationCache.lastRawHeight &&
        HubPerimeterFrameValidationCache.lastDecodedWidth >= 640 &&
        HubPerimeterFrameValidationCache.lastDecodedHeight >= 360 &&
        HubPerimeterFrameValidationCache.lastSampleSize == 1 &&
        HubPerimeterFrameValidationCache.lastCenterAlpha == 0 &&
        HubPerimeterFrameValidationCache.lastLeftMidAlpha == 0 &&
        HubPerimeterFrameValidationCache.lastRightMidAlpha == 0,
    )
    val sharedActiveFrameState =
      HubValidatedPerimeterFrameState(
        lowGraphics = false,
        resId = perimeterResId,
        painter = resolvedPerimeterPainter,
        resolutionStatus = perimeterStatus,
      )
    assertTrue(
      "Single shared root HubValidatedPerimeterFrameState must stay active across ORBITAL_HUB and non-Comms terminal nodes while hiding on SUBSPACE_COMMS",
      sharedActiveFrameState.hasValidatedPainter &&
        !sharedActiveFrameState.useProceduralFallback &&
        sharedActiveFrameState.shouldShowFrame(NexusCoreNode.ORBITAL_HUB) &&
        sharedActiveFrameState.isIntegratedFrameActive(NexusCoreNode.ORBITAL_HUB) &&
        sharedActiveFrameState.isIntegratedFrameActive(NexusCoreNode.ARCHIVE_CODEX) &&
        !sharedActiveFrameState.shouldShowFrame(NexusCoreNode.SUBSPACE_COMMS) &&
        !sharedActiveFrameState.isIntegratedFrameActive(NexusCoreNode.SUBSPACE_COMMS),
    )
    val sharedLowGfxFrameState =
      HubValidatedPerimeterFrameState(
        lowGraphics = true,
        resId = 0,
        painter = null,
        resolutionStatus = "FALLBACK_LOW_GRAPHICS_OR_MISSING_RES",
      )
    assertTrue(
      "Low Graphics shared HubValidatedPerimeterFrameState must engage procedural fallback consistently across Hub and terminal deck",
      !sharedLowGfxFrameState.hasValidatedPainter &&
        sharedLowGfxFrameState.useProceduralFallback &&
        !sharedLowGfxFrameState.isIntegratedFrameActive(NexusCoreNode.ORBITAL_HUB) &&
        !sharedLowGfxFrameState.isIntegratedFrameActive(NexusCoreNode.ARCHIVE_CODEX),
    )
    // Verify Low Graphics / missing resource fallback returns null and restoring resId recovers cached resolution status
    assertTrue(
      "Low Graphics ON must fall back cleanly to null painter",
      HubPerimeterFrameValidationCache.getOrResolve(appCtx, perimeterResId, lowGraphics = true) == null &&
        HubPerimeterFrameValidationCache.lastResolutionStatus == "FALLBACK_LOW_GRAPHICS_OR_MISSING_RES",
    )
    assertTrue(
      "Missing resource (resId=0) must fall back cleanly to null painter",
      HubPerimeterFrameValidationCache.getOrResolve(appCtx, 0, lowGraphics = false) == null &&
        HubPerimeterFrameValidationCache.lastResolutionStatus == "FALLBACK_LOW_GRAPHICS_OR_MISSING_RES",
    )
    val restoredPerimeterPainter = HubPerimeterFrameValidationCache.getOrResolve(appCtx, perimeterResId, lowGraphics = false)
    assertEquals(
      "Re-resolving cached perimeter resId must restore identical painter presence",
      resolvedPerimeterPainter != null,
      restoredPerimeterPainter != null,
    )
    assertEquals(
      "Re-resolving cached perimeter resId must restore cached resolution status",
      perimeterStatus,
      HubPerimeterFrameValidationCache.lastResolutionStatus,
    )
    assertTrue(
      "Re-resolving cached perimeter resId after Low Graphics / missing-res fallback must restore lastIsActiveForHud=true",
      HubPerimeterFrameValidationCache.lastIsActiveForHud,
    )
    HubPerimeterFrameValidationCache.invalidateCache()
    val freshlyDecodedPainter = HubPerimeterFrameValidationCache.getOrResolve(appCtx, perimeterResId, lowGraphics = false)
    assertTrue(
      "Fresh decode after invalidateCache() must produce an active non-null transparent-center perimeter frame",
      freshlyDecodedPainter != null &&
        HubPerimeterFrameValidationCache.lastIsActiveForHud &&
        HubPerimeterFrameValidationCache.lastResolutionStatus.startsWith("DECODED_VALID_PERIMETER_FRAME"),
    )
    // Verify live dynamic Compose RIFT HUB + SYNCED/OFFLINE + v1.0.<CURRENT_RIFT_BUILD_VERSION> text inside header plate
    val liveHeaderTitleNodes =
      composeTestRule.onAllNodesWithTag("hub_top_header_title_text", useUnmergedTree = true).fetchSemanticsNodes()
    assertTrue("Top-center header must render live Compose RIFT HUB title", liveHeaderTitleNodes.isNotEmpty())
    val liveHeaderVersionNodes =
      composeTestRule.onAllNodesWithTag("hub_top_header_version_text", useUnmergedTree = true).fetchSemanticsNodes()
    assertTrue("Top-center header must render live Compose version status text", liveHeaderVersionNodes.isNotEmpty())
    val liveVersionDisplayed =
      composeTestRule.onAllNodesWithText(
        "v1.0.$CURRENT_RIFT_BUILD_VERSION",
        substring = true,
        useUnmergedTree = true,
      ).fetchSemanticsNodes()
    assertTrue(
      "Top-center header must dynamically display live version v1.0.$CURRENT_RIFT_BUILD_VERSION",
      liveVersionDisplayed.isNotEmpty(),
    )
    assertTrue(
      "Top-center header must not render stale baked v1.0.356 text in live Compose semantics",
      composeTestRule.onAllNodesWithText("v1.0.356", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val headerTitleNode = liveHeaderTitleNodes.first()
    val headerVersionNode = liveHeaderVersionNodes.first()
    val plateTolerancePx = 2f * portalDensity
    listOf("hub_top_header_title_text" to headerTitleNode, "hub_top_header_version_text" to headerVersionNode).forEach { (label, textNode) ->
      assertTrue(
        "$label must sit cleanly inside nexus_scoop_window_identifier horizontally",
        textNode.positionInRoot.x >= riftHubNode.positionInRoot.x - plateTolerancePx &&
          textNode.positionInRoot.x + textNode.size.width <= riftHubNode.positionInRoot.x + riftHubNode.size.width + plateTolerancePx,
      )
      assertTrue(
        "$label must sit cleanly inside nexus_scoop_window_identifier vertically",
        textNode.positionInRoot.y >= riftHubNode.positionInRoot.y - plateTolerancePx &&
          textNode.positionInRoot.y + textNode.size.height <= riftHubNode.positionInRoot.y + riftHubNode.size.height + plateTolerancePx,
      )
      val textCenterXPx = textNode.positionInRoot.x + textNode.size.width * 0.5f
      assertTrue(
        "$label must be horizontally centered inside RIFT HUB recess without side emblem offset (delta=${abs(textCenterXPx - riftHubCenterXPx) / portalDensity}dp)",
        abs(textCenterXPx - riftHubCenterXPx) <= 3.0f * portalDensity,
      )
    }
    assertNoTagOverlap("nexus_top_callsign", "nexus_scoop_window_identifier")
    assertNoTagOverlap("nexus_overwatch_terminal_readout", "nexus_scoop_window_identifier")

    // Verify Pilot Dossier (left), RIFT HUB (center), and untouched Active Rift Name (right) are all nested inside ONE unified top plate Row
    val topCallsignNode =
      composeTestRule.onAllNodesWithTag("nexus_top_callsign", useUnmergedTree = true).fetchSemanticsNodes().first()
    val topRiftNode =
      composeTestRule.onAllNodesWithTag("nexus_overwatch_terminal_readout", useUnmergedTree = true).fetchSemanticsNodes().first()
    listOf(
      "nexus_top_callsign" to topCallsignNode,
      "nexus_scoop_window_identifier" to riftHubNode,
      "nexus_overwatch_terminal_readout" to topRiftNode,
    ).forEach { (slotTag, slotNode) ->
      assertTrue(
        "Top-bar slot '$slotTag' must sit cleanly inside hub_unified_top_plate_row",
        slotNode.positionInRoot.x >= unifiedTopPlateRowNode.positionInRoot.x - plateTolerancePx &&
          slotNode.positionInRoot.x + slotNode.size.width <= unifiedTopPlateRowNode.positionInRoot.x + unifiedTopPlateRowNode.size.width + plateTolerancePx &&
          slotNode.positionInRoot.y >= unifiedTopPlateRowNode.positionInRoot.y - plateTolerancePx &&
          slotNode.positionInRoot.y + slotNode.size.height <= unifiedTopPlateRowNode.positionInRoot.y + unifiedTopPlateRowNode.size.height + plateTolerancePx,
      )
    }
    val leftInsetDp = (topCallsignNode.positionInRoot.x - hubRootNode.positionInRoot.x) / portalDensity
    val rightInsetDp =
      ((hubRootNode.positionInRoot.x + hubRootNode.size.width) - (topRiftNode.positionInRoot.x + topRiftNode.size.width)) / portalDensity
    assertTrue("Top-left Pilot Dossier cluster must be safely inset >= 15dp (was ${leftInsetDp}dp)", leftInsetDp >= 15f)
    assertTrue("Top-right Active Rift cluster must be safely inset >= 15dp (was ${rightInsetDp}dp)", rightInsetDp >= 15f)
    assertTrue("Top-left Pilot Dossier height must be >= 48dp", topCallsignNode.size.height / portalDensity >= 47.5f)
    assertTrue("Top-right Active Rift height must be >= 48dp", topRiftNode.size.height / portalDensity >= 47.5f)
    assertTrue(
      "Top-left Pilot Dossier must sit cleanly to the left of centered RIFT HUB",
      topCallsignNode.positionInRoot.x + topCallsignNode.size.width <= riftHubNode.positionInRoot.x + 1f,
    )
    assertTrue(
      "Top-right Active Rift Name must sit cleanly to the right of centered RIFT HUB",
      topRiftNode.positionInRoot.x >= riftHubNode.positionInRoot.x + riftHubNode.size.width - 1f,
    )

    assertTrue(
      "Redundant 'ACTIVE RIFTS •' line must be completely removed from the main Rift Hub",
      composeTestRule.onAllNodesWithText("ACTIVE RIFTS", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val topLeftCenterXPx = topCallsignNode.positionInRoot.x + topCallsignNode.size.width * 0.5f
    val topLeftCenterYPx = topCallsignNode.positionInRoot.y + topCallsignNode.size.height * 0.5f
    val topRightCenterXPx = topRiftNode.positionInRoot.x + topRiftNode.size.width * 0.5f
    val topRightCenterYPx = topRiftNode.positionInRoot.y + topRiftNode.size.height * 0.5f
    val expectedTopLeftMidXPx = hubRootNode.positionInRoot.x + shellGeom.topLeftPocketCenterXDp * portalDensity
    val expectedTopRightMidXPx = hubRootNode.positionInRoot.x + shellGeom.topRightPocketCenterXDp * portalDensity
    val expectedTopSideMidYPx = hubRootNode.positionInRoot.y + shellGeom.topLeftPocketMidYDp * portalDensity
    assertTrue(
      "Top-left Pilot Dossier slot must anchor flush inside the top-left letterbox (dx=${abs(topLeftCenterXPx - expectedTopLeftMidXPx) / portalDensity}dp, dy=${abs(topLeftCenterYPx - expectedTopSideMidYPx) / portalDensity}dp)",
      abs(topLeftCenterXPx - expectedTopLeftMidXPx) <= 3.5f * portalDensity &&
        abs(topLeftCenterYPx - expectedTopSideMidYPx) <= 4.0f * portalDensity,
    )
    assertTrue(
      "Top-right Active Rift slot must anchor flush inside the top-right letterbox AND center directly above the Overwatch ring (dxRing=${abs(topRightCenterXPx - portalCenterXPx) / portalDensity}dp, dxPocket=${abs(topRightCenterXPx - expectedTopRightMidXPx) / portalDensity}dp, dy=${abs(topRightCenterYPx - expectedTopSideMidYPx) / portalDensity}dp)",
      abs(topRightCenterXPx - expectedTopRightMidXPx) <= 3.5f * portalDensity &&
        abs(topRightCenterXPx - portalCenterXPx) <= 4.0f * portalDensity &&
        abs(topRightCenterYPx - expectedTopSideMidYPx) <= 4.0f * portalDensity,
    )
    assertTrue(
      "Scaled Hub typography must render unclipped top-bar and stage labels (PILOT DOSSIER, CONVERGENCE, HANGAR)",
      listOf("PILOT DOSSIER", "CONVERGENCE", "HANGAR").all { expectedLabel ->
        composeTestRule.onAllNodesWithText(expectedLabel, substring = false, useUnmergedTree = true)
          .fetchSemanticsNodes()
          .isNotEmpty()
      },
    )
    assertTrue(
      "Removed stage Helm Systems subtitle ('AUDIO & CODEX') must not appear on main Rift Hub",
      composeTestRule.onAllNodesWithText("AUDIO & CODEX", substring = false, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val topBevelPodCenterYs =
      listOf(
        "nexus_top_callsign",
        "nexus_overwatch_terminal_readout",
      ).map { topTag ->
        val pod = composeTestRule.onAllNodesWithTag(topTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (pod.positionInRoot.y + pod.size.height * 0.5f) / portalDensity
      }
    val topBevelYSpreadDp = (topBevelPodCenterYs.maxOrNull() ?: 0f) - (topBevelPodCenterYs.minOrNull() ?: 0f)
    assertTrue(
      "Top-left Pilot Dossier and top-right Active Rift pockets must align evenly along one horizontal baseline (spread=${topBevelYSpreadDp}dp)",
      topBevelYSpreadDp <= 2.5f,
    )

    val shipCanvasNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_live_canvas", useUnmergedTree = true).fetchSemanticsNodes().first()
    val shipCanvasDensity = shipCanvasNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    val shipCanvasMinDp = minOf(shipCanvasNode.size.width, shipCanvasNode.size.height) / shipCanvasDensity
    assertTrue(
      "Rift Hub Charged Ship heading must aim at 3:00 (0 rad / +X, was $HUB_CHARGED_SHIP_HEADING_RAD)",
      abs(HUB_CHARGED_SHIP_HEADING_RAD - 0f) < 0.001f,
    )
    listOf(1, 4, 5, 6, 7, 8, 9, 10).forEach { rosterShipId ->
      val resolvedHeading = resolveHubChargedShipHeadingRad(rosterShipId)
      assertTrue(
        "Ship id=$rosterShipId must resolve to 3:00 (0 rad / +X, was $resolvedHeading)",
        abs(resolvedHeading - 0f) < 0.001f,
      )
    }
    assertTrue(
      "Larger scaled Charged Ship live canvas on Rift Hub must be >= 240dp (was ${shipCanvasMinDp}dp)",
      shipCanvasMinDp >= 240f,
    )
    val showcaseNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_showcase", useUnmergedTree = true).fetchSemanticsNodes().first()
    val shipCanvasRightPx = shipCanvasNode.positionInRoot.x + shipCanvasNode.size.width
    val showcaseRightPx = showcaseNode.positionInRoot.x + showcaseNode.size.width
    assertTrue(
      "Left-half 3:00 Charged Ship must never cross the horizontal screen midpoint (shipRight=$shipCanvasRightPx, midX=$rootMidXPx)",
      shipCanvasRightPx <= rootMidXPx + 2f * shipCanvasDensity &&
        showcaseRightPx <= rootMidXPx + 2f * shipCanvasDensity,
    )

    // Verify Build #391 calm flash-free Hub, NNN / NNN Kills/Deaths readouts (blue icons removed), centered middle stage, larger dynamically balanced ship, & 360-degree spin + tilt rig
    run {
      assertTrue(
        "Hub button snow/flash ripple and ship drag highlight box must remain disabled",
        HUB_BUTTON_FLASH_AND_DRAG_HIGHLIGHT_DISABLED && HubNoFlashIndication == HubNoFlashIndication,
      )
      assertFalse(
        "Dark circular stage/pad disc beneath the Hub ship must stay disabled",
        HubStageShipTiltRig.STAGE_PAD_DISC_ENABLED,
      )
      assertEquals("Kills / Deaths helper must format 0/0 cleanly", "0 / 0", formatHubKillsDeaths(0L, 0L))
      assertEquals("Kills / Deaths helper must format counts as NNN / NNN", "125 / 42", formatHubKillsDeaths(125L, 42L))
      assertEquals("Kills / Deaths helper must clamp negatives to 0", "0 / 0", formatHubKillsDeaths(-5L, -2L))

      // Verify responsive dynamic stage sizing & outward ship offset across narrow, standard 960x540, and ultra-wide phone viewports
      listOf(
        Triple(820f, 310f, 1.80f),
        Triple(960f, 395f, 1.78f),
        Triple(1140f, 395f, 2.11f),
      ).forEach { (wDp, hDp, asp) ->
        val m = HubResponsiveStageLayout.computePhoneStageMetrics(wDp, hDp, asp)
        val midCenter = m.middleColLeftDp + m.middleColWidthDp * 0.5f
        assertTrue(
          "Middle controls column must stay centered at 50% width for ${wDp}x${hDp} (midCenter=$midCenter, expected=${wDp * 0.5f})",
          abs(midCenter - wDp * 0.5f) <= 0.5f,
        )
        assertTrue(
          "Larger phone ship must shift outward dynamically and stay clear of left edge & middle stack for ${wDp}x${hDp} (size=${m.shipSizeDp}, left=${m.shipLeftDp}, shift=${m.shipOutwardShiftDp}, midLeft=${m.middleColLeftDp})",
          m.shipSizeDp >= 260f &&
            m.shipOutwardShiftDp > 0f &&
            m.shipLeftDp >= 7.5f &&
            m.shipLeftDp + m.shipSizeDp <= m.middleColLeftDp - 7.5f,
        )
        assertTrue(
          "Right Overwatch ring must stay clear of middle stack & right edge for ${wDp}x${hDp} (portalLeft=${m.portalLeftDp}, dia=${m.portalDiameterDp})",
          m.portalLeftDp >= m.middleColLeftDp + m.middleColWidthDp + 7.5f &&
            m.portalLeftDp + m.portalDiameterDp <= wDp - 7.5f,
        )
      }
      val tabletShipMetrics = HubResponsiveStageLayout.computeTabletShipMetrics(columnWidthDp = 452f, slotHeightDp = 310f, screenAspect = 1.60f)
      assertTrue(
        "Tablet ship must scale larger (>= 280dp) with positive outward offset staying inside column bounds",
        tabletShipMetrics.shipSizeDp >= 280f &&
          tabletShipMetrics.outwardShiftDp > 0f &&
          tabletShipMetrics.shipSizeDp * 0.5f + tabletShipMetrics.outwardShiftDp <= 452f * 0.5f - 6f,
      )

      // Verify NNN / NNN Kills / Deaths readout beside ship Resonance on stage (with blue icon removed and zero literal "K/D" copy)
      val killsDeathsRegex = Regex("^\\d+ / \\d+$")
      val stageResNode =
        composeTestRule.onAllNodesWithTag("hub_charged_ship_resonance_text", useUnmergedTree = true).fetchSemanticsNodes().first()
      val stageRatioTextNode =
        composeTestRule.onAllNodesWithTag("hub_charged_ship_combat_ratio_text", useUnmergedTree = true).fetchSemanticsNodes().first()
      val stageKillsDeathsCopy = stageRatioTextNode.config[SemanticsProperties.Text].joinToString("") { it.text }
      assertTrue(
        "Stage ship combat counter must use 'NNN / NNN' format without decimal ratio (was '$stageKillsDeathsCopy')",
        killsDeathsRegex.matches(stageKillsDeathsCopy),
      )
      assertTrue(
        "Blue ratio icon (hub_charged_ship_combat_ratio_mark) must be removed next to stage ship counter",
        composeTestRule.onAllNodesWithTag("hub_charged_ship_combat_ratio_mark", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertTrue(
        "Blue ratio icon (hub_dock_account_combat_ratio_mark) must be removed next to bottom dock account counter",
        composeTestRule.onAllNodesWithTag("hub_dock_account_combat_ratio_mark", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertTrue(
        "Ship Kills / Deaths readout must sit beside ship Resonance on the same stage row",
        stageRatioTextNode.positionInRoot.x >= stageResNode.positionInRoot.x + stageResNode.size.width &&
          abs((stageRatioTextNode.positionInRoot.y + stageRatioTextNode.size.height * 0.5f) - (stageResNode.positionInRoot.y + stageResNode.size.height * 0.5f)) <= 8f * shipCanvasDensity,
      )
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hub_charged_ship_resonance_text",
          "hub_charged_ship_combat_ratio_text",
          "hub_dock_account_combat_ratio_text",
        ),
      )

      // Verify account-wide NNN / NNN Kills / Deaths readout beside bottom dock RESONANCE readout inside bay bounds
      val dockResInnerNode =
        composeTestRule.onAllNodesWithTag("nexus_node_resonance_inner_bay", useUnmergedTree = true).fetchSemanticsNodes().first()
      val dockResSubNode =
        composeTestRule.onAllNodesWithTag("nexus_node_resonance_subtitle", useUnmergedTree = true).fetchSemanticsNodes().first()
      val dockAccountRatioNode =
        composeTestRule.onAllNodesWithTag("hub_dock_account_combat_ratio_text", useUnmergedTree = true).fetchSemanticsNodes().first()
      val dockKillsDeathsCopy = dockAccountRatioNode.config[SemanticsProperties.Text].joinToString("") { it.text }
      assertTrue(
        "Bottom dock account combat counter must use 'NNN / NNN' format without decimal ratio (was '$dockKillsDeathsCopy')",
        killsDeathsRegex.matches(dockKillsDeathsCopy),
      )
      assertTrue(
        "Account-wide Kills / Deaths must sit beside bottom dock Resonance readout and stay inside nexus_node_resonance_inner_bay",
        dockAccountRatioNode.positionInRoot.x >= dockResSubNode.positionInRoot.x + dockResSubNode.size.width &&
          dockAccountRatioNode.positionInRoot.x + dockAccountRatioNode.size.width <= dockResInnerNode.positionInRoot.x + dockResInnerNode.size.width + 2f * shipCanvasDensity &&
          abs((dockAccountRatioNode.positionInRoot.y + dockAccountRatioNode.size.height * 0.5f) - (dockResSubNode.positionInRoot.y + dockResSubNode.size.height * 0.5f)) <= 8f * shipCanvasDensity,
      )
      assertTrue(
        "Literal 'K/D' text must not appear on main Rift Hub",
        composeTestRule.onAllNodesWithText("K/D", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )

      val tiltRig = HubStageShipTiltState()
      assertEquals("Stage ship tilt must start neutral X", 0f, tiltRig.tiltX, 0.0001f)
      assertEquals("Stage ship tilt must start neutral Y", 0f, tiltRig.tiltY, 0.0001f)
      assertEquals("Stage ship 2D spin must start at 0 deg (3:00)", 0f, tiltRig.spinDeg, 0.0001f)

      // Orbit drag around the hull center must drive full 360-degree 2D rotation + bounded tilt
      tiltRig.beginDrag()
      val orbitRadius = 86f
      val orbitSteps = 36
      var prevOx = 120f + orbitRadius
      var prevOy = 120f
      var sawMidSpin = false
      for (s in 1..orbitSteps) {
        val theta = (s.toDouble() / orbitSteps.toDouble()) * (2.0 * PI)
        val curOx = 120f + cos(theta).toFloat() * orbitRadius
        val curOy = 120f + sin(theta).toFloat() * orbitRadius
        tiltRig.applySpinAndTiltDrag(
          prevX = prevOx,
          prevY = prevOy,
          curX = curOx,
          curY = curOy,
          centerX = 120f,
          centerY = 120f,
          stageSpanPx = 240f,
          dtSec = 1f / 60f,
        )
        assertTrue(
          "2D spin angle must always stay normalized inside [0, 360) (was ${tiltRig.spinDeg})",
          tiltRig.spinDeg >= 0f && tiltRig.spinDeg < 360f,
        )
        assertTrue(
          "Spin angular velocity must stay capped at seizure-safe limit (was ${tiltRig.spinVelDegPerSec})",
          abs(tiltRig.spinVelDegPerSec) <= HubStageShipTiltRig.MAX_SPIN_VEL_DEG_PER_SEC + 0.01f,
        )
        if (tiltRig.spinDeg in 120f..240f) {
          sawMidSpin = true
        }
        prevOx = curOx
        prevOy = curOy
      }
      assertTrue("Orbit drag must rotate stage ship through full 360-degree 2D arc (passing 120..240 deg)", sawMidSpin)

      tiltRig.applyDragDelta(dxPx = 900f, dyPx = 900f, stageSpanPx = 240f)
      val clampedMag = hypot(tiltRig.tiltX, tiltRig.tiltY)
      assertTrue(
        "Extreme grab-and-tilt drag must stay clamped inside unit disc (mag=$clampedMag, x=${tiltRig.tiltX}, y=${tiltRig.tiltY})",
        abs(tiltRig.tiltX) <= HubStageShipTiltRig.MAX_TILT_NORM + 0.0001f &&
          abs(tiltRig.tiltY) <= HubStageShipTiltRig.MAX_TILT_NORM + 0.0001f &&
          clampedMag <= HubStageShipTiltRig.MAX_TILT_NORM + 0.001f &&
          clampedMag >= 0.95f,
      )
      val layerOffsets = FloatArray(6)
      tiltRig.computeLayerOffsets(drawSizePx = 240f, outOffsets = layerOffsets)
      assertTrue(
        "3-layer depth offsets must separate outline (${layerOffsets[0]}), swirling core (${layerOffsets[2]}), and armor (${layerOffsets[4]}) in order",
        layerOffsets[0] < layerOffsets[2] && layerOffsets[2] < layerOffsets[4],
      )
      assertTrue(
        "3-layer depth offsets must remain subtle and bounded (<= 8px at 240px draw size)",
        layerOffsets.all { abs(it) <= 8.0f },
      )
      tiltRig.releaseDrag()
      assertTrue("Releasing a spun/tilted ship must engage calm damped spring-back", tiltRig.isSpringActive)
      var springSteps = 0
      while (tiltRig.isSpringActive && springSteps < 180) {
        tiltRig.stepSpring(1f / 60f)
        assertTrue(
          "Damped spring-back must stay bounded without wild overshoot",
          hypot(tiltRig.tiltX, tiltRig.tiltY) <= HubStageShipTiltRig.MAX_TILT_NORM + 0.001f &&
            tiltRig.spinDeg >= 0f && tiltRig.spinDeg < 360f,
        )
        springSteps++
      }
      assertFalse("Damped spring-back and spin coasting must settle cleanly within 3 seconds (steps=$springSteps)", tiltRig.isSpringActive)
      assertEquals("Settled tiltX must return to neutral 0", 0f, tiltRig.tiltX, 0.0001f)
      assertEquals("Settled tiltY must return to neutral 0", 0f, tiltRig.tiltY, 0.0001f)
      assertEquals("Settled spin velocity must damp cleanly to 0", 0f, tiltRig.spinVelDegPerSec, 0.001f)

      // Live Compose touch-drag smoke check on the stage ship canvas (must spin & tilt smoothly without leaving HUB_MAIN)
      composeTestRule.onAllNodesWithTag("hub_charged_ship_live_canvas", useUnmergedTree = true)
        .onFirst()
        .performTouchInput {
          swipeRight(
            startX = centerX - 24f,
            endX = centerX + 36f,
            durationMillis = 120L,
          )
        }
      composeTestRule.mainClock.advanceTimeBy(450L)
      settleUi()
      assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
    }
    val leftFlankPanelNode =
      composeTestRule.onAllNodesWithTag("hub_left_flank_ship_panel", useUnmergedTree = true).fetchSemanticsNodes().first()
    val leftHeaderRightPx = leftFlankPanelNode.positionInRoot.x + leftFlankPanelNode.size.width
    val leftHeaderBottomPx = leftFlankPanelNode.positionInRoot.y + leftFlankPanelNode.size.height
    assertTrue(
      "Removed 'HANGAR DECK' label must not appear on the main Rift Hub stage",
      composeTestRule.onAllNodesWithText("HANGAR DECK", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Removed 'EDIT SHIP' copy must not appear on the main Rift Hub stage",
      composeTestRule.onAllNodesWithText("EDIT SHIP", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertTrue(
      "Removed 'CUSTOMIZE' copy must not appear on the main Rift Hub stage",
      composeTestRule.onAllNodesWithText("CUSTOMIZE", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val shipNameNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_name", useUnmergedTree = true).fetchSemanticsNodes().first()
    val shipTelemetryNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_telemetry", useUnmergedTree = true).fetchSemanticsNodes().first()
    val shipResTextNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_resonance_text", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "Ship Resonance text must be non-empty",
      shipResTextNode.config[SemanticsProperties.Text].any { it.text.isNotBlank() },
    )
    assertTrue(
      "Main Rift Hub must not display literal 'K/D' text",
      composeTestRule.onAllNodesWithText("K/D", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    val hangarDockNodes =
      composeTestRule.onAllNodesWithTag("nexus_node_hangar_deck", useUnmergedTree = true).fetchSemanticsNodes()
    assertEquals(
      "HANGAR button (nexus_node_hangar_deck) must exist strictly once inside the 5-bay bottom dock (never duplicated on the Hub stage)",
      1,
      hangarDockNodes.size,
    )
    val hangarBtnNode = hangarDockNodes.first()
    val bottomDockNode =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "HANGAR button must sit inside the 5-bay bottom dock",
      hangarBtnNode.positionInRoot.y >= bottomDockNode.positionInRoot.y - 2f * portalDensity &&
        hangarBtnNode.positionInRoot.y + hangarBtnNode.size.height <= bottomDockNode.positionInRoot.y + bottomDockNode.size.height + 2f * portalDensity,
    )
    val chargedShipShowcaseNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_showcase", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "Charged ship showcase must expose accessible contentDescription = 'Open Hangar' and >= 48dp touch target",
      SemanticsProperties.ContentDescription in chargedShipShowcaseNode.config &&
        chargedShipShowcaseNode.config[SemanticsProperties.ContentDescription].any { it == "Open Hangar" } &&
        chargedShipShowcaseNode.size.width / portalDensity >= 48f &&
        chargedShipShowcaseNode.size.height / portalDensity >= 48f,
    )
    if (isTabletStage) {
      assertTrue(
        "Tablet stage must stack ship header cleanly above the larger live 3:00 tap-to-Hangar ship inside left open viewport (with standalone stage HANGAR removed)",
        composeTestRule.onAllNodesWithTag("hub_phone_middle_controls_column", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          leftHeaderRightPx <= rootMidXPx + 2f * shipCanvasDensity &&
          leftHeaderBottomPx <= shipCanvasNode.positionInRoot.y + 2f * shipCanvasDensity &&
          shipTelemetryNode.positionInRoot.y >= shipNameNode.positionInRoot.y + shipNameNode.size.height - 2f * shipCanvasDensity &&
          shipCanvasNode.positionInRoot.y >= shipTelemetryNode.positionInRoot.y + shipTelemetryNode.size.height - 2f * shipCanvasDensity,
      )
      val leftStageTopGapDp = (leftFlankPanelNode.positionInRoot.y - (topPlateContainerNode.positionInRoot.y + topPlateContainerNode.size.height)) / portalDensity
      val leftStageBottomGapDp =
        (bottomDockNode.positionInRoot.y - (shipCanvasNode.positionInRoot.y + shipCanvasNode.size.height)) / portalDensity
      assertTrue(
        "Tablet left-stage ship header top (${leftStageTopGapDp}dp) and charged ship bottom (${leftStageBottomGapDp}dp) clearance must stay balanced",
        abs(leftStageTopGapDp - leftStageBottomGapDp) <= 16f && leftStageTopGapDp >= 3.5f && leftStageBottomGapDp >= 3.5f,
      )
    } else {
      val middleColNode =
        composeTestRule.onAllNodesWithTag("hub_phone_middle_controls_column", useUnmergedTree = true).fetchSemanticsNodes().first()
      val middleColCenterXPx = middleColNode.positionInRoot.x + middleColNode.size.width * 0.5f
      val shipPanelCenterXPx = leftFlankPanelNode.positionInRoot.x + leftFlankPanelNode.size.width * 0.5f
      val integratedOuterRingLeftPx =
        hubRootNode.positionInRoot.x + shellGeom.ringOuterLeftDp * portalDensity
      assertTrue(
        "Widescreen phone must align ship header cleanly inside the open middle channel between the larger left tap-to-Hangar ship and the integrated Overwatch ring (shipRight=$shipCanvasRightPx, midLeft=${middleColNode.positionInRoot.x}, midRight=${middleColNode.positionInRoot.x + middleColNode.size.width}, outerRingLeft=$integratedOuterRingLeftPx)",
        abs(shipPanelCenterXPx - middleColCenterXPx) <= 4.0f * shipCanvasDensity &&
          shipCanvasRightPx <= middleColNode.positionInRoot.x + 2f * shipCanvasDensity &&
          middleColNode.positionInRoot.x + middleColNode.size.width <= integratedOuterRingLeftPx + 2f * shipCanvasDensity &&
          middleColNode.positionInRoot.x + middleColNode.size.width <= portalRingNode.positionInRoot.x - 4f * shipCanvasDensity,
      )
    }

    (HUB_BOTTOM_DOCK_TAGS + listOf("nexus_node_helm_systems", "nexus_top_callsign", "hub_left_flank_ship_panel", "nexus_scoop_window_identifier", "hub_bottom_utility_dock")).forEach { navTag ->
      assertNoTagOverlap("hub_charged_ship_live_canvas", navTag)
    }
    assertTrue(
      "Extra Hangar launch pad artwork must not render on the main Rift Hub",
      composeTestRule
        .onAllNodes(
          SemanticsMatcher("hangar_launch_pad_desc") { node ->
            SemanticsProperties.ContentDescription in node.config &&
              node.config[SemanticsProperties.ContentDescription].any { it.equals("Hangar launch pad", ignoreCase = true) }
          },
          useUnmergedTree = true,
        )
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
    assertTrue(
      "Universal top-center header must display RIFT HUB on Twin-Stage Hub",
      composeTestRule
        .onAllNodesWithText("RIFT HUB", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isNotEmpty(),
    )
    assertTrue(
      "Tester Shard treasury billing flag must remain intact even with Shard Store removed from main Hub surface",
      RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE,
    )

    // 0. Tapping CONVERGENCE toggles in-ring Rift Intel overlay AND reveals ENTER RIFT inside the Overwatch ring; tapping again closes both
    assertTrue(
      "In-ring Rift Intel overlay and ENTER RIFT must start hidden before CONVERGENCE is tapped",
      composeTestRule.onAllNodesWithTag("hub_in_ring_rift_intel_overlay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("nexus_node_convergence_gate", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    clickFirstTag("nexus_overwatch_terminal_readout")
    assertAllVisibleTagsInsideRoot(
      HUB_MAIN_CORE_TAGS +
        listOf(
          "hub_in_ring_rift_intel_overlay",
          "hub_in_ring_rift_intel_objective",
          "hub_in_ring_intel_pilots",
          "hub_in_ring_intel_ship_res",
          "nexus_node_convergence_gate",
        ),
    )
    assertTrue(
      "Removed K/D tile (hub_in_ring_intel_kd) must not appear inside in-ring Rift Intel",
      composeTestRule.onAllNodesWithTag("hub_in_ring_intel_kd", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "ENTER RIFT label must surface inside Overwatch ring after tapping CONVERGENCE",
      composeTestRule.onAllNodesWithText("ENTER RIFT", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    val inRingEnterRiftNode =
      composeTestRule.onAllNodesWithTag("nexus_node_convergence_gate", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "Intel-gated ENTER RIFT button height must be >= 48dp (was ${inRingEnterRiftNode.size.height / portalDensity}dp)",
      inRingEnterRiftNode.size.height / portalDensity >= 47.5f,
    )
    val intelOverlayNode =
      composeTestRule.onAllNodesWithTag("hub_in_ring_rift_intel_overlay", useUnmergedTree = true).fetchSemanticsNodes().first()
    val ringCx = portalRingNode.positionInRoot.x + portalRingNode.size.width * 0.5f
    val ringCy = portalRingNode.positionInRoot.y + portalRingNode.size.height * 0.5f
    val ringRadiusPx = minOf(portalRingNode.size.width, portalRingNode.size.height) * 0.5f
    assertTrue(
      "In-ring Rift Intel overlay diameter must sit cleanly inside the Overwatch ring bezel",
      maxOf(intelOverlayNode.size.width, intelOverlayNode.size.height) <= minOf(portalRingNode.size.width, portalRingNode.size.height) * 0.88f + 2f * portalDensity,
    )
    listOf(
      "hub_in_ring_rift_intel_objective",
      "hub_in_ring_intel_pilots",
      "hub_in_ring_intel_ship_res",
      "nexus_node_convergence_gate",
    ).forEach { intelChildTag ->
      val childNode = composeTestRule.onAllNodesWithTag(intelChildTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val corners =
        listOf(
          childNode.positionInRoot.x to childNode.positionInRoot.y,
          (childNode.positionInRoot.x + childNode.size.width) to childNode.positionInRoot.y,
          childNode.positionInRoot.x to (childNode.positionInRoot.y + childNode.size.height),
          (childNode.positionInRoot.x + childNode.size.width) to (childNode.positionInRoot.y + childNode.size.height),
        )
      val maxCornerDistPx = corners.maxOf { (cx, cy) -> hypot(cx - ringCx, cy - ringCy) }
      assertTrue(
        "In-ring Intel child '$intelChildTag' must stay inside Overwatch ring bezel (maxDist=${maxCornerDistPx}px, ringR=${ringRadiusPx}px)",
        maxCornerDistPx <= ringRadiusPx - 4f * portalDensity,
      )
    }
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_overwatch_terminal_readout")
    composeTestRule.mainClock.advanceTimeBy(300L)
    settleUi()
    assertTrue(
      "Second tap on CONVERGENCE must close in-ring Rift Intel overlay and hide ENTER RIFT cleanly",
      composeTestRule.onAllNodesWithTag("hub_in_ring_rift_intel_overlay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("nexus_node_convergence_gate", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    // 0b. Tapping top-center RIFT HUB on the main screen opens Rift Modes (GAME_MODES_BAY), and tapping < RIFT HUB inside the sub-bay returns cleanly to Hub
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("nexus_scoop_window_identifier", "game_mode_card_RIFT_SKIRMISH"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
    assertAllTagsMutuallyNonOverlapping(HUB_MAIN_CORE_TAGS)

    // 1. Hangar Deck -> Unified 5 stat tiles + Primary/Secondary sockets + Closeup toggle -> Cosmetics -> Weapon Intel -> Compare -> Rift Frame click-only inspect/install/compare
    val allFiveStatTags =
      listOf(
        "hangar_stat_btn_max_flux",
        "hangar_stat_btn_regen",
        "hangar_stat_btn_max_spd",
        "hangar_stat_btn_thrust",
        "hangar_stat_btn_turn",
      )
    val hangarSocketAndPreviewTags =
      listOf(
        "overwatch_ship_primary_socket",
        "overwatch_ship_secondary_socket",
        "overwatch_preview_toggle_closeup",
      )
    // 1. Tap the charged ship directly on the Hub stage -> opens Hangar -> Return to Hub -> verify bottom-dock HANGAR also opens Hangar
    clickFirstTag("hub_charged_ship_showcase")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "hangar_left_roster_bay",
        "hangar_hero_charged_ship_card",
      ),
    )
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)

    clickFirstTag("nexus_node_hangar_deck")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "sub_screen_two_tab_bar",
        "hangar_left_roster_bay",
        "hangar_hero_charged_ship_card",
        "hangar_bay_ship_1",
        "hangar_bay_ship_4",
        "hangar_bay_ship_5",
        "hangar_bay_ship_6",
        "hangar_bay_ship_7",
        "hangar_bay_ship_8",
        "hangar_bay_ship_9",
        "hangar_bay_ship_10",
        "sub_screen_tab_2",
        "overwatch_ship_charge_button",
      ) + allFiveStatTags + hangarSocketAndPreviewTags,
    )
    assertTrue(
      "Dead 1dp overwatch_compare_checkbox spacer must remain removed from ShipInspect",
      composeTestRule.onAllNodesWithTag("overwatch_compare_checkbox", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()

    // 1a. Toggle Static Cosmetic Close-Up and resume Live Duel
    clickFirstTag("overwatch_preview_toggle_closeup")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + hangarSocketAndPreviewTags)
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_preview_toggle_closeup")

    // 1b. Tap Primary Weapon Socket -> Weapon Inspect -> Top-Scoop < HANGAR returns to ShipInspect (not Hub!)
    clickFirstTag("overwatch_ship_primary_socket")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_weapon_inspect",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertTrue(
      "Dead 1dp overwatch_weapon_compare_checkbox spacer must remain removed from WeaponInspect",
      composeTestRule.onAllNodesWithTag("overwatch_weapon_compare_checkbox", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "Dead 1dp overwatch_weapon_open_compare_btn spacer must remain removed from WeaponInspect",
      composeTestRule.onAllNodesWithTag("overwatch_weapon_open_compare_btn", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "Top scoop must show < HANGAR while inspecting a weapon inside Hangar",
      composeTestRule
        .onAllNodesWithText("< HANGAR", substring = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isNotEmpty(),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + hangarSocketAndPreviewTags)

    // 1c. Single-Stat Compare -> verify 5-stat switcher pills -> Bottom-Scoop DONE
    clickFirstTag("hangar_stat_btn_max_flux")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_single_stat_compare",
        "overwatch_stat_switch_max_flux",
        "overwatch_stat_switch_regen",
        "overwatch_stat_switch_max_spd",
        "overwatch_stat_switch_thrust",
        "overwatch_stat_switch_turn",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_bottom_scoop_done_btn")

    // 1d. Tab 2 COSMETICS Live Preview (never replaces Overwatch ShipInspect)
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "rift_frame_right_cosmetics_bay",
        "hangar_cosmetic_tab_skins",
        "hangar_cosmetic_tab_finish",
        "hangar_cosmetic_tab_halos",
        "hangar_cosmetic_action_hull_trim_0",
      ),
    )
    clickFirstTag("hangar_cosmetic_item_hull_trim_1", scrollFirst = true)
    assertAllVisibleTagsInsideRoot(allFiveStatTags + listOf("overwatch_ship_charge_button", "hangar_cosmetic_action_hull_trim_1"))
    assertNoBannedCopyOrEmojis()

    clickFirstTag("hangar_cosmetic_tab_finish")
    runCatching {
      composeTestRule.onAllNodesWithTag("hangar_cosmetic_item_kill_finisher_1", useUnmergedTree = true).onFirst().performScrollTo()
    }
    assertAllVisibleTagsInsideRoot(listOf("hangar_cosmetic_item_kill_finisher_1", "hangar_cosmetic_action_kill_finisher_1") + allFiveStatTags)
    clickFirstTag("hangar_cosmetic_item_kill_finisher_1")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + listOf("overwatch_ship_charge_button"))
    assertNoBannedCopyOrEmojis()

    clickFirstTag("hangar_cosmetic_tab_halos")
    runCatching {
      composeTestRule.onAllNodesWithTag("hangar_cosmetic_item_hvt_halo_1", useUnmergedTree = true).onFirst().performScrollTo()
    }
    assertAllVisibleTagsInsideRoot(listOf("hangar_cosmetic_item_hvt_halo_1", "hangar_cosmetic_action_hvt_halo_1") + allFiveStatTags)
    clickFirstTag("hangar_cosmetic_item_hvt_halo_1")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + listOf("overwatch_ship_charge_button"))
    assertNoBannedCopyOrEmojis()

    // Switch back to Skins tab and Tab 1 SHIPS so default state is clean
    clickFirstTag("hangar_cosmetic_tab_skins")
    clickFirstTag("sub_screen_tab_0")

    // 1e. Promoted Tab 3 COMPARE opens main-stage compare-selection first -> Pick 2 -> Overwatch ShipCompare -> DONE -> Tab 1 SHIPS
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hangar_compare_stage_bay",
        "overwatch_compare_launch_btn",
        "overwatch_compare_tab_ships",
        "overwatch_compare_tab_primary",
        "overwatch_compare_tab_secondary",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_compare_tab_primary")
    assertAllVisibleTagsInsideRoot(listOf("hangar_compare_stage_bay", "overwatch_compare_launch_btn"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_compare_tab_secondary")
    assertAllVisibleTagsInsideRoot(listOf("hangar_compare_stage_bay", "overwatch_compare_launch_btn"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_compare_tab_ships")
    clickFirstTag("overwatch_compare_pick_ship_1", scrollFirst = true)
    clickFirstTag("overwatch_compare_pick_ship_5", scrollFirst = true)
    clickFirstTag("overwatch_compare_launch_btn")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_ship_compare",
        "overwatch_compare_pick_again_btn",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_bottom_scoop_done_btn")
    clickFirstTag("sub_screen_tab_0")

    // 1f. Ship 10 (unified 5 stat tiles + sockets + CUSTOMIZE button inside bounds) -> Rift Frame Drydock
    clickFirstTag("hangar_bay_ship_10")
    assertAllVisibleTagsInsideRoot(allFiveStatTags + hangarSocketAndPreviewTags + listOf("overwatch_customize_rift_frame_btn"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_customize_rift_frame_btn")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "sub_screen_two_tab_bar",
        "rift_frame_left_loadout_bay",
        "rift_frame_weapon_tab_pri",
        "rift_frame_weapon_tab_sec",
        "rift_frame_compare_weapon_button",
        "overwatch_rift_frame_drydock",
        "overwatch_drydock_primary_socket",
        "overwatch_drydock_secondary_socket",
        "drydock_stat_btn_flux",
        "drydock_stat_btn_regen",
        "drydock_stat_btn_speed",
        "drydock_stat_btn_thrust",
        "drydock_stat_btn_turn",
      ),
    )
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("rift_frame_right_cosmetics_bay"))
    clickFirstTag("sub_screen_tab_0")
    assertNoBannedCopyOrEmojis()
    clickFirstTag("drydock_stat_btn_flux")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_slider_workbench",
        "overwatch_slider_done_button",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_slider_done_button")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_rift_frame_drydock"))

    // 1g. Click-Only Weapon Inspect -> Top-Scoop < RIFT FRAME cancels back to Drydock -> Re-inspect + Install -> Weapon Compare -> DONE
    clickFirstTag("rift_frame_pri_heavy_plasma", scrollFirst = true)
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_weapon_inspect",
        "overwatch_bottom_scoop_install_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_rift_frame_drydock"))

    clickFirstTag("rift_frame_pri_heavy_plasma", scrollFirst = true)
    clickFirstTag("overwatch_bottom_scoop_install_btn")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_rift_frame_drydock"))

    clickFirstTag("rift_frame_compare_weapon_button")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_weapon_compare",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_bottom_scoop_done_btn")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_rift_frame_drydock"))

    // Top scoop in Rift Frame returns to Hangar Deck, then second tap returns to Rift Hub
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("hangar_bay_ship_1", "sub_screen_tab_2"))
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)

    // 2. Resonance Bay -> Return to Hub
    clickFirstTag("nexus_node_resonance")
    assertAllVisibleTagsInsideRoot(listOf("nexus_scoop_window_identifier"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 3. Active Rifts Bay -> Tap top-right CONVERGENCE to reveal Intel-gated ENTER RIFT -> Open Active Rifts Bay -> Verify integrated Overwatch perimeter frame remains full-bleed on Hub sub-screens -> Return to Hub
    clickFirstTag("nexus_overwatch_terminal_readout")
    clickFirstTag("nexus_node_convergence_gate")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_scoop_window_identifier",
        "sub_screen_two_tab_bar",
        "game_mode_card_RIFT_SKIRMISH",
      ),
    )
    clickFirstTag("game_mode_card_RIFT_SKIRMISH", scrollFirst = true)
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "overwatch_mode_bracket_1",
        "overwatch_mode_bracket_2",
        "overwatch_mode_bracket_3",
        "overwatch_mode_bracket_5",
        "overwatch_mode_rift_in_btn",
        "overwatch_info_close_button",
      ),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_mode_bracket_1")
    assertNoBannedCopyOrEmojis()
    clickFirstTag("overwatch_info_close_button")

    // Switch to Tab 3 CUSTOM RIFTS then CREATE RIFT: room code bar must hide, room title input + conditional Skirmish team size chips appear
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "custom_right_tab_0",
        "custom_right_tab_1",
        "custom_join_code_input",
        "custom_btn_join_code",
      ),
    )
    clickFirstTag("custom_right_tab_1")
    assertTrue(
      "custom_join_code_input must not appear in CREATE RIFT tab",
      composeTestRule.onAllNodesWithTag("custom_join_code_input", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertAllVisibleTagsInsideRoot(listOf("custom_room_title_input"))
    clickFirstTag("hub_custom_base_mode_RIFT_SKIRMISH", scrollFirst = true)
    listOf(
      "custom_create_bracket_1",
      "custom_create_bracket_2",
      "custom_create_bracket_3",
      "custom_create_bracket_5",
    ).forEach { bracketTag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(bracketTag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      assertAllVisibleTagsInsideRoot(listOf(bracketTag))
    }
    assertNoBannedCopyOrEmojis()
    clickFirstTag("custom_right_tab_0")
    assertAllVisibleTagsInsideRoot(listOf("custom_join_code_input", "custom_btn_join_code"))
    clickFirstTag("nexus_scoop_window_identifier")

    // 4. Full-Screen Subspace Comms -> Must SUPPRESS integrated Overwatch perimeter frame & ring for full-width chat/reading space -> Return to Hub
    clickFirstTag("nexus_node_subspace_comms")
    assertEquals(NexusCoreNode.SUBSPACE_COMMS, state.activeNode)
    assertAllVisibleTagsInsideRoot(listOf("nexus_btn_back_to_hub"))
    assertTrue(
      "SUBSPACE COMMS must suppress hub_cockpit_perimeter_frame (Overwatch ring) for full-width reading and chat space",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "SUBSPACE COMMS must suppress hub_overwatch_portal_ring",
      composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_btn_back_to_hub")
    assertEquals(NexusCoreNode.ORBITAL_HUB, state.activeNode)
    assertAllVisibleTagsInsideRoot(listOf("hub_cockpit_perimeter_frame"))

    // 5. Squadron Bay -> Verify integrated Overwatch perimeter frame stays active -> Return to Hub
    clickFirstTag("nexus_top_wing")
    assertAllVisibleTagsInsideRoot(listOf("hub_cockpit_perimeter_frame", "nexus_scoop_window_identifier"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 6. Syndicates Bay -> Verify integrated Overwatch perimeter frame stays active -> Return to Hub
    clickFirstTag("nexus_top_syn")
    assertAllVisibleTagsInsideRoot(listOf("hub_cockpit_perimeter_frame", "nexus_scoop_window_identifier"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 7. Pilot Dossier Bay (Tab 1 IDENTITY + Tab 2 CAREER / HULLS / TELEMETRY) -> Return to Hub
    clickFirstTag("nexus_top_callsign")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "sub_screen_two_tab_bar",
        "dossier_left_identity_bay",
      ),
    )
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "dossier_right_career_bay",
        "dossier_right_tab_0",
        "dossier_right_tab_1",
        "dossier_right_tab_2",
      ),
    )
    clickFirstTag("dossier_right_tab_0")
    assertAllVisibleTagsInsideRoot(listOf("dossier_career_stats_grid"))
    assertNoBannedCopyOrEmojis()

    clickFirstTag("dossier_right_tab_1")
    val perShipNodes =
      composeTestRule.onAllNodesWithTag("dossier_per_ship_mastery", useUnmergedTree = true).fetchSemanticsNodes()
    assertTrue("Expected dossier_per_ship_mastery in Dossier HULLS tab", perShipNodes.isNotEmpty())
    val dossierRootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val dossierTolPx = 2f * dossierRootNode.layoutInfo.density.density
    val perShipNode = perShipNodes.first()
    assertTrue("dossier_per_ship_mastery must have positive bounds", perShipNode.size.width > 0 && perShipNode.size.height > 0)
    assertTrue(
      "dossier_per_ship_mastery clipped horizontally",
      perShipNode.positionInRoot.x >= dossierRootNode.positionInRoot.x - dossierTolPx &&
        perShipNode.positionInRoot.x + perShipNode.size.width <=
          dossierRootNode.positionInRoot.x + dossierRootNode.size.width + dossierTolPx,
    )
    assertNoBannedCopyOrEmojis()

    clickFirstTag("dossier_right_tab_2")
    runCatching {
      composeTestRule.onAllNodesWithTag("dossier_btn_survival_sheet", useUnmergedTree = true).onFirst().performScrollTo()
    }
    assertAllVisibleTagsInsideRoot(listOf("dossier_btn_survival_sheet"))
    assertNoBannedCopyOrEmojis()
    clickFirstTag("nexus_scoop_window_identifier")

    // 8. Verify Shard Store route & bay enum remain intact even though Shard Store button is removed from main Hub top bar
    assertEquals(
      "Shard Store bay route must remain intact in RiftHubSideBayMode",
      RiftHubSideBayMode.SHARD_STORE_BAY,
      RiftHubSideBayMode.valueOf("SHARD_STORE_BAY"),
    )

    // 9. Helm Systems (Controls / Audio Synth Deck / System), Practice / Guide, Patch Log tab, Codex tabs -> Return to Hub
    clickFirstTag("nexus_node_helm_systems")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "nexus_scoop_window_identifier",
        "helm_left_systems_bay",
        "sub_screen_tab_0",
        "sub_screen_tab_1",
        "sub_screen_tab_2",
        "helm_systems_tab_0",
        "helm_systems_tab_1",
        "helm_systems_tab_2",
        "helm_practice_guide_button",
        "helm_target_assist_toggle",
        "helm_dynamic_hud_accents_toggle",
      ),
    )
    listOf("helm_practice_guide_button", "helm_target_assist_toggle", "helm_dynamic_hud_accents_toggle").forEach { toggleTag ->
      val toggleNode =
        composeTestRule.onAllNodesWithTag(toggleTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = toggleNode.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "Helm action/toggle '$toggleTag' must keep >= 48dp touch height (was ${toggleNode.size.height / dens}dp)",
        toggleNode.size.height / dens >= 47.5f,
      )
    }
    val helmPracticeNode =
      composeTestRule.onAllNodesWithTag("helm_practice_guide_button", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "Practice / Guide button inside Helm Systems must expose contentDescription = 'Practice / Guide'",
      SemanticsProperties.ContentDescription in helmPracticeNode.config &&
        helmPracticeNode.config[SemanticsProperties.ContentDescription].any { it == "Practice / Guide" },
    )
    clickFirstTag("helm_practice_guide_button")
    assertAllVisibleTagsInsideRoot(
      listOf("overwatch_open_practice_rift_btn", "overwatch_open_guided_tutorial_btn"),
    )
    assertNoBannedCopyOrEmojis()

    val changelogBefore = state.openChangelogCount
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("helm_patch_log_stage_bay", "helm_open_changelog"))
    assertEquals("Selecting PATCH LOG tab must not auto-open full changelog modal", changelogBefore, state.openChangelogCount)
    clickFirstTag("helm_open_changelog")
    assertEquals(changelogBefore + 1, state.openChangelogCount)
    clickFirstTag("sub_screen_tab_0")

    clickFirstTag("helm_systems_tab_1")
    // Verify embedded 3-Track Procedural Synth Deck, Combat SFX Prompt Forge, Reset Synth, and absence of Graphics Mode
    val synthDeckNodes =
      composeTestRule.onAllNodesWithTag("helm_procedural_synth_deck", useUnmergedTree = true).fetchSemanticsNodes()
    assertTrue("Expected helm_procedural_synth_deck in Helm Audio tab", synthDeckNodes.isNotEmpty())
    val rootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val rootTolerancePx = 2f * rootNode.layoutInfo.density.density
    val deckNode = synthDeckNodes.first()
    assertTrue("helm_procedural_synth_deck must have positive bounds", deckNode.size.width > 0 && deckNode.size.height > 0)
    assertTrue(
      "helm_procedural_synth_deck clipped horizontally",
      deckNode.positionInRoot.x >= rootNode.positionInRoot.x - rootTolerancePx &&
        deckNode.positionInRoot.x + deckNode.size.width <= rootNode.positionInRoot.x + rootNode.size.width + rootTolerancePx,
    )
    listOf(
      "helm_sfx_prompt_input",
      "helm_sfx_forge_btn",
      "helm_synth_reset_btn",
    ).forEach { audioTag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(audioTag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      assertAllVisibleTagsInsideRoot(listOf(audioTag))
    }
    assertTrue(
      "helm_low_graphics_toggle must not appear in Helm AUDIO tab",
      composeTestRule.onAllNodesWithTag("helm_low_graphics_toggle", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()

    clickFirstTag("helm_systems_tab_2")
    listOf(
      "helm_low_graphics_toggle",
      "helm_toggle_graphics_tier",
      "helm_toggle_frame_pacing",
      "helm_start_tutorial",
    ).forEach { systemTag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(systemTag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      assertAllVisibleTagsInsideRoot(listOf(systemTag))
    }
    assertNoBannedCopyOrEmojis()

    clickFirstTag("sub_screen_tab_1")
    for (codexIdx in 0..3) {
      clickFirstTag("helm_codex_tab_$codexIdx")
      assertNoBannedCopyOrEmojis()
    }
    assertTrue(
      "helm_codex_tab_4 (removed SHIPS tab) must not exist in Helm Tactical Codex",
      composeTestRule.onAllNodesWithTag("helm_codex_tab_4", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun phone960x540_hubCornerPodsAndFullBaySweep_zeroClippingOrCrash() {
    val state = mountHubHarness()

    // Welcome briefing verification & full 6-step guided Hub tutorial walkthrough
    assertAllVisibleTagsInsideRoot(
      listOf("rift_startup_welcome_prompt", "welcome_btn_skip", "welcome_btn_tutorial"),
    )
    assertNoBannedCopyOrEmojis()

    clickFirstTag("welcome_btn_tutorial")
    assertFalse("Welcome overlay should dismiss when Tutorial starts", state.showWelcome)

    for (step in 1..6) {
      assertAllVisibleTagsInsideRoot(listOf("hub_guided_tutorial_card", "hub_tutorial_btn_next"))
      assertNoBannedCopyOrEmojis()
      clickFirstTag("hub_tutorial_btn_next")
    }
    assertEquals(1, state.enterPracticeRiftCount)

    verifyHubMainAndFullBaySweep(state)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h600dp-land-xhdpi")
  fun tablet88Inch16x10_hubAndSubBays_zeroClippingOrCrash() {
    val state = mountHubHarness()

    assertAllVisibleTagsInsideRoot(
      listOf("rift_startup_welcome_prompt", "welcome_btn_skip", "welcome_btn_tutorial"),
    )
    assertNoBannedCopyOrEmojis()
    clickFirstTag("welcome_btn_skip")
    assertFalse("Welcome overlay should dismiss on Skip", state.showWelcome)

    verifyHubMainAndFullBaySweep(state)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w800dp-h500dp-land-xhdpi")
  fun virtualViewportScalerAndChangelog_verifyDensityAndDismissal() {
    var nativeDensity = 0f
    var scaledCapturedDensity = 0f
    var changelogAcknowledged by mutableStateOf(false)

    composeTestRule.mainClock.autoAdvance = false
    try {
      composeTestRule.setContent {
        MyApplicationTheme {
          nativeDensity = LocalDensity.current.density
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            scaledCapturedDensity = LocalDensity.current.density
            RiftChangelogModal(
              lastSeenBuild = CURRENT_RIFT_BUILD_VERSION - 1,
              onAcknowledgeAndContinue = { changelogAcknowledged = true },
            )
          }
        }
      }
      settleUi()
      composeTestRule.mainClock.advanceTimeByFrame()

      assertTrue("Native density must be positive", nativeDensity > 0f)
      assertTrue(
        "bypassScaling = false must compute 960x540 virtual viewport density cleanly",
        abs(scaledCapturedDensity - (1600f / 960f).coerceAtMost(1000f / 540f)) < 0.05f,
      )
      assertTrue(
        "CURRENT_RIFT_BUILD_VERSION must be >= 424 (was $CURRENT_RIFT_BUILD_VERSION)",
        CURRENT_RIFT_BUILD_VERSION >= 424,
      )
      assertTrue(
        "RIFT_FULL_CHANGELOG must preserve BUILD #1 history",
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
      )
      assertEquals(
        "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
        BuildConfig.VERSION_CODE,
        CURRENT_RIFT_BUILD_VERSION,
      )
      assertEquals(
        "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
        "1.0.$CURRENT_RIFT_BUILD_VERSION",
        BuildConfig.VERSION_NAME,
      )
      assertEquals(
        "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
        CURRENT_RIFT_BUILD_VERSION,
        RIFT_FULL_CHANGELOG.first().buildNumber,
      )
      assertEquals(
        "Latest changelog entry badgeLabel must be LATEST RELEASE",
        "LATEST RELEASE",
        RIFT_FULL_CHANGELOG.first().badgeLabel,
      )
      assertTrue(
        "All older changelog entries must be demoted from LATEST RELEASE",
        RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
      )
      assertTrue(
        "Historical Build #1 entry must remain preserved in cumulative changelog",
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
      )
      assertAllVisibleTagsInsideRoot(
        listOf(
          "rift_changelog_modal",
          "changelog_top_rail",
          "changelog_filter_dock",
          "changelog_stage_container",
          "changelog_tab_all",
          "changelog_tab_new",
          "changelog_btn_continue",
        ),
      )
      listOf("changelog_tab_all", "changelog_tab_new", "changelog_btn_continue").forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        val heightDp = node.size.height / dens
        assertTrue("Changelog control '$tag' must meet >= 48dp touch height (was ${heightDp}dp)", heightDp >= 47.5f)
      }
      assertTrue(
        "Changelog modal must display current build version $CURRENT_RIFT_BUILD_VERSION",
        composeTestRule.onAllNodesWithText(
          "BUILD #$CURRENT_RIFT_BUILD_VERSION",
          substring = true,
          useUnmergedTree = true,
        ).fetchSemanticsNodes().isNotEmpty(),
      )
      RIFT_FULL_CHANGELOG.take(3).forEach { entry ->
        val entryText = buildString {
          append(entry.headline).append(' ')
          append(entry.badgeLabel).append(' ')
          entry.highlights.forEach { append(it).append(' ') }
        }
        for (pattern in LEGACY_HUD_FORBIDDEN_PATTERNS) {
          assertFalse(
            "Found forbidden legacy phrase '${pattern.pattern}' in BUILD #${entry.buildNumber} changelog: '$entryText'",
            pattern.containsMatchIn(entryText),
          )
        }
      }
      clickFirstTag("changelog_btn_continue")
      assertTrue("Changelog acknowledge button must invoke dismissal callback", changelogAcknowledged)
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun hudCalibrationAndChangelogCopy_forbidsLegacyTerms() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val sfx = RiftSoundSynthesizer(context.cacheDir)
    val engine = RiftGameEngine(sfx)
    var showCalibrationOverlay by mutableStateOf(false)
    composeTestRule.mainClock.autoAdvance = false
    try {
      engine.isEphemeralPracticeRift = true
      engine.localPlayer.x = engine.arenaCenterX
      engine.localPlayer.y = engine.arenaCenterY
      engine.localPlayer.inSafeZone = true
      engine.localPlayer.respawnTimer = 0f
      engine.localPlayer.safeZoneLockoutTimer = 3.2f
      engine.localPlayer.safeZoneStayTimer = 2f
      RiftCalibrationState.isUiUnlockedForDragging = false
      RiftCalibrationState.minimapHidden = false

      composeTestRule.setContent {
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            if (showCalibrationOverlay) {
              RiftCalibrationDialog(
                engine = engine,
                onDismiss = {},
              )
            } else {
              RiftHudOverlay(
                engine = engine,
                fps = 60,
                sfxEnabled = true,
                unreadCommsCount = 0,
                toastMessage = null,
                frameTick = 1,
                onOpenHangar = {},
                onOpenCodex = {},
                onOpenSyndicateCommand = {},
                onOpenArmadaFleet = {},
                onOpenComms = {},
                onOpenDossier = {},
                onOpenSettings = {},
                onEngageBrake = {},
                onToggleMultifire = {},
              )
            }
          }
        }
      }
      settleUi()
      composeTestRule.mainClock.advanceTimeByFrame()

      fun assertNoOverlap(tagA: String, tagB: String) {
        val nodeA = composeTestRule.onAllNodesWithTag(tagA, useUnmergedTree = true).fetchSemanticsNodes().first()
        val nodeB = composeTestRule.onAllNodesWithTag(tagB, useUnmergedTree = true).fetchSemanticsNodes().first()
        val aLeft = nodeA.positionInRoot.x
        val aTop = nodeA.positionInRoot.y
        val aRight = aLeft + nodeA.size.width
        val aBottom = aTop + nodeA.size.height
        val bLeft = nodeB.positionInRoot.x
        val bTop = nodeB.positionInRoot.y
        val bRight = bLeft + nodeB.size.width
        val bBottom = bTop + nodeB.size.height
        val overlaps = aLeft < bRight && aRight > bLeft && aTop < bBottom && aBottom > bTop
        assertFalse(
          "Expected '$tagA' ($aLeft,$aTop-$aRight,$aBottom) not to overlap '$tagB' ($bLeft,$bTop-$bRight,$bBottom)",
          overlaps,
        )
      }

      // Minimap ON: circular radar, both mirrored bottom Flux bars, Sanctuary banner, and tactical toast all fit with zero overlap
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hud_circular_radar",
          "hud_bottom_flux_bars_row",
          "hud_flux_bar_left",
          "hud_flux_bar_right",
          "hud_sanctuary_status_banner",
          "hud_tactical_toast",
        )
      )
      assertNoOverlap("hud_flux_bar_left", "hud_tactical_toast")
      assertNoOverlap("hud_flux_bar_right", "hud_tactical_toast")
      assertNoOverlap("hud_sanctuary_status_banner", "hud_tactical_toast")
      assertNoOverlap("hud_sanctuary_status_banner", "hud_bottom_flux_bars_row")
      val leftFluxNode = composeTestRule.onAllNodesWithTag("hud_flux_bar_left", useUnmergedTree = true).fetchSemanticsNodes().first()
      val rightFluxNode = composeTestRule.onAllNodesWithTag("hud_flux_bar_right", useUnmergedTree = true).fetchSemanticsNodes().first()
      assertEquals("Mirrored bottom Flux bars must have identical width", leftFluxNode.size.width, rightFluxNode.size.width)
      assertEquals("Mirrored bottom Flux bars must have identical height", leftFluxNode.size.height, rightFluxNode.size.height)
      assertTrue(
        "Left Flux bar must sit cleanly to the left of right Flux bar",
        leftFluxNode.positionInRoot.x + leftFluxNode.size.width < rightFluxNode.positionInRoot.x,
      )

      assertTrue(
        "HUD Sanctuary banner must render RIFT STATION SANCTUARY",
        composeTestRule.onAllNodesWithText("RIFT STATION SANCTUARY", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes().isNotEmpty(),
      )
      assertTrue(
        "HUD lockout banner must render SANCTUARY LOCKED",
        composeTestRule.onAllNodesWithText("SANCTUARY LOCKED", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes().isNotEmpty(),
      )
      assertTrue(
        "Practice Range top-bar exit button must render EXIT RIFT",
        composeTestRule.onAllNodesWithText("EXIT RIFT", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes().isNotEmpty(),
      )
      assertNoBannedCopyOrEmojis()

      // Minimap OFF: circular radar is hidden and the bottom console renders a single unified Flux bar with zero overlap
      RiftCalibrationState.minimapHidden = true
      settleUi()
      composeTestRule.mainClock.advanceTimeByFrame()
      assertTrue(
        "Circular radar minimap must hide when RiftCalibrationState.minimapHidden is true",
        composeTestRule.onAllNodesWithTag("hud_circular_radar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertTrue(
        "Mirrored left Flux bar tag must not exist when minimap is hidden",
        composeTestRule.onAllNodesWithTag("hud_flux_bar_left", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertTrue(
        "Mirrored right Flux bar tag must not exist when minimap is hidden",
        composeTestRule.onAllNodesWithTag("hud_flux_bar_right", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hud_bottom_flux_bars_row",
          "hud_flux_bar_single",
          "hud_sanctuary_status_banner",
          "hud_tactical_toast",
        )
      )
      assertNoOverlap("hud_flux_bar_single", "hud_tactical_toast")
      assertNoOverlap("hud_sanctuary_status_banner", "hud_bottom_flux_bars_row")

      RiftCalibrationState.minimapHidden = false
      RiftCalibrationState.isUiUnlockedForDragging = true
      showCalibrationOverlay = true
      settleUi()
      composeTestRule.mainClock.advanceTimeByFrame()

      assertTrue(
        "Calibration drag bar must render LOCK & RETURN TO HELM",
        composeTestRule.onAllNodesWithText("LOCK & RETURN TO HELM", substring = true, useUnmergedTree = true)
          .fetchSemanticsNodes().isNotEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftCalibrationState.minimapHidden = false
      RiftCalibrationState.isUiUnlockedForDragging = false
      composeTestRule.mainClock.autoAdvance = true
      sfx.release()
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun targetAssistAndDynamicHudAccents_persistedAcrossHelmInRiftAnd8Ships() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    // 1. Verify frame/Overwatch-only dynamic 8-ship + 6-skin accent mapping (never text colors),
    //    smooth Rift-driven Overwatch flux tube colors across all 8 Rifts, preserved dark seams, and neutral fallback when OFF
    val expectedRiftsByShipId =
      linkedMapOf(
        1 to HubHarnessedRiftType.PHASE_RIFT,
        4 to HubHarnessedRiftType.GRAVITY_RIFT,
        5 to HubHarnessedRiftType.REPULSOR_RIFT,
        6 to HubHarnessedRiftType.VOID_RIFT,
        7 to HubHarnessedRiftType.CHRONO_RIFT,
        8 to HubHarnessedRiftType.KINETIC_RIFT,
        9 to HubHarnessedRiftType.STASIS_RIFT,
        10 to HubHarnessedRiftType.UNSTABLE_RIFT,
      )
    val expectedRiftDisplayNames =
      setOf(
        "Phase Rift",
        "Gravity Rift",
        "Repulsor Rift",
        "Void Rift",
        "Chrono Rift",
        "Kinetic Rift",
        "Stasis Rift",
        "Unstable Rift",
      )
    assertEquals(
      "All 8 canonical harnessed Rift display names must be present",
      expectedRiftDisplayNames,
      expectedRiftsByShipId.values.map { it.displayName }.toSet(),
    )
    assertEquals(
      "Segmented Overwatch flux tube arc arrays must match length and preserve dark metallic seam gaps (< 300deg total sweep)",
      HubDynamicHudAccentPolicy.FLUX_TUBE_ARC_STARTS_DEG.size,
      HubDynamicHudAccentPolicy.FLUX_TUBE_ARC_SWEEPS_DEG.size,
    )
    val totalFluxArcSweepDeg = HubDynamicHudAccentPolicy.FLUX_TUBE_ARC_SWEEPS_DEG.sum()
    assertTrue(
      "Overwatch flux tube segments must leave dark metallic bulkhead seam gaps between arcs (totalSweep=$totalFluxArcSweepDeg)",
      HubDynamicHudAccentPolicy.FLUX_TUBE_ARC_STARTS_DEG.size >= 4 && totalFluxArcSweepDeg in 180f..295f,
    )

    val baseShipColors = mutableSetOf<androidx.compose.ui.graphics.Color>()
    val fluxTubePrimaryColors = mutableSetOf<androidx.compose.ui.graphics.Color>()
    expectedRiftsByShipId.forEach { (shipId, expectedRift) ->
      val stockPalette =
        HubDynamicHudAccentPolicy.resolveHubAccentPalette(
          shipId = shipId,
          trimStyleId = 0,
          dynamicEnabled = true,
        )
      assertTrue("Dynamic palette for ship $shipId must be active", stockPalette.isDynamicActive)
      assertFalse("Dynamic HUD accents must NEVER tint text colors (frame/Overwatch trim only)", stockPalette.tintsTextColors)
      assertEquals("Ship $shipId must harness ${expectedRift.displayName}", expectedRift, stockPalette.harnessedRift)
      assertTrue(
        "Dynamic rim tint alpha for ship $shipId must stay calm & low-glare (<= 0.16f, was ${stockPalette.rimTintAlpha})",
        stockPalette.rimTintAlpha in 0.08f..0.16f,
      )
      assertTrue(
        "Rift-driven flux tube glow alpha for ship $shipId must stay calm & non-strobing (was ${stockPalette.fluxTubeGlowAlpha})",
        stockPalette.fluxTubeGlowAlpha in 0.16f..0.28f,
      )
      assertTrue(
        "Dynamic saturation clamp for ship $shipId must prevent neon glare (was ${stockPalette.clampedSaturation})",
        stockPalette.clampedSaturation in 0.18f..0.68f,
      )
      assertTrue(
        "Dynamic luminance clamp for ship $shipId must stay calm & legible (was ${stockPalette.clampedValue})",
        stockPalette.clampedValue in 0.46f..0.80f,
      )
      assertFalse(
        "Flux tube primary color for ship $shipId must be non-transparent when dynamic accents are ON",
        stockPalette.fluxTubePrimaryColor == androidx.compose.ui.graphics.Color.Transparent,
      )
      val directBulkheadStock =
        HubBulkheadSkinAccentResolver.resolveBulkheadPalette(
          shipId = shipId,
          trimStyleId = 0,
          dynamicEnabled = true,
        )
      val directRiftFlux =
        HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(
          shipId = shipId,
          dynamicEnabled = true,
        )
      assertEquals("Composite bulkheadPalette must match HubBulkheadSkinAccentResolver", directBulkheadStock, stockPalette.bulkheadPalette)
      assertEquals("Composite riftCoreFluxPalette must match HubRiftCoreFluxResolver", directRiftFlux, stockPalette.riftCoreFluxPalette)
      assertFalse("Stock bulkhead for ship $shipId must never tint text colors", directBulkheadStock.tintsTextColors)
      assertFalse("Rift-Core flux palette for ship $shipId must never tint text colors", directRiftFlux.tintsTextColors)
      assertFalse(
        "Stock bulkhead for ship $shipId must split primary armor and secondary bevel (no flat single-color wash)",
        stockPalette.bulkheadPrimaryArmorColor == stockPalette.bulkheadSecondaryBevelColor,
      )
      assertFalse(
        "Stock bulkhead for ship $shipId must split secondary bevel and edge rim (no flat single-color wash)",
        stockPalette.bulkheadSecondaryBevelColor == stockPalette.bulkheadEdgeRimColor,
      )
      assertFalse(
        "Stock bulkhead for ship $shipId must split primary armor and edge rim (no flat single-color wash)",
        stockPalette.bulkheadPrimaryArmorColor == stockPalette.bulkheadEdgeRimColor,
      )
      baseShipColors.add(stockPalette.primaryTrim)
      fluxTubePrimaryColors.add(stockPalette.fluxTubePrimaryColor)

      for (skinId in 1..5) {
        val skinnedPalette =
          HubDynamicHudAccentPolicy.resolveHubAccentPalette(
            shipId = shipId,
            trimStyleId = skinId,
            dynamicEnabled = true,
          )
        assertFalse("Skinned palette ($shipId, skin $skinId) must never tint text colors", skinnedPalette.tintsTextColors)
        assertEquals("Armor skin must not override ship $shipId harnessed Rift", expectedRift, skinnedPalette.harnessedRift)
        assertEquals(
          "Armor skin $skinId must NOT alter ship $shipId Rift-Core flux tube palette",
          directRiftFlux,
          skinnedPalette.riftCoreFluxPalette,
        )
        assertFalse(
          "Skinned bulkhead ($shipId, skin $skinId) must maintain distinct primary armor vs secondary bevel",
          skinnedPalette.bulkheadPrimaryArmorColor == skinnedPalette.bulkheadSecondaryBevelColor,
        )
        assertFalse(
          "Skinned bulkhead ($shipId, skin $skinId) must maintain distinct secondary bevel vs edge rim",
          skinnedPalette.bulkheadSecondaryBevelColor == skinnedPalette.bulkheadEdgeRimColor,
        )
        assertFalse(
          "Skinned bulkhead ($shipId, skin $skinId) must maintain distinct primary armor vs edge rim",
          skinnedPalette.bulkheadPrimaryArmorColor == skinnedPalette.bulkheadEdgeRimColor,
        )
        assertTrue("Skinned palette ($shipId, skin $skinId) must stay calm", skinnedPalette.clampedSaturation <= 0.68f)
        assertTrue("Skinned palette ($shipId, skin $skinId) value must stay clamped", skinnedPalette.clampedValue in 0.46f..0.80f)
      }

      val neutralPalette =
        HubDynamicHudAccentPolicy.resolveHubAccentPalette(
          shipId = shipId,
          trimStyleId = 4,
          dynamicEnabled = false,
        )
      assertFalse("Dynamic accents OFF must deactivate dynamic trim", neutralPalette.isDynamicActive)
      assertFalse("Neutral fallback must never tint text colors", neutralPalette.tintsTextColors)
      assertEquals("Dynamic accents OFF must zero out frame rim tint alpha", 0f, neutralPalette.rimTintAlpha, 0.0001f)
      assertEquals("Dynamic accents OFF must zero out Overwatch flux tube glow alpha", 0f, neutralPalette.fluxTubeGlowAlpha, 0.0001f)
      assertEquals("Dynamic accents OFF must clear frame tint wash", androidx.compose.ui.graphics.Color.Transparent, neutralPalette.cockpitFrameTintColor)
      assertEquals("Dynamic accents OFF must clear flux tube primary tint", androidx.compose.ui.graphics.Color.Transparent, neutralPalette.fluxTubePrimaryColor)
      assertEquals("Dynamic accents OFF must restore neutral primary trim", HubDynamicHudAccentPolicy.NEUTRAL_PRIMARY, neutralPalette.primaryTrim)
      assertEquals("Dynamic accents OFF must restore neutral secondary trim", HubDynamicHudAccentPolicy.NEUTRAL_SECONDARY, neutralPalette.secondaryTrim)
    }
    assertTrue("Canonical 8-ship palette must produce distinct ship accent colors (found ${baseShipColors.size})", baseShipColors.size >= 6)
    assertEquals("All 8 harnessed Rifts must map to 8 distinct flux tube primary tints", 8, fluxTubePrimaryColors.size)
    val pulsarStock = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 1, trimStyleId = 0, dynamicEnabled = true)
    val pulsarCrimson = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 1, trimStyleId = 4, dynamicEnabled = true)
    assertFalse(
      "Equipping Crimson Forge armor skin must softly shift dynamic frame trim relative to Standard Foundry",
      pulsarStock.primaryTrim == pulsarCrimson.primaryTrim,
    )
    assertEquals(
      "Equipping an armor skin must preserve the ship's harnessed Rift flux tube tint",
      pulsarStock.fluxTubePrimaryColor,
      pulsarCrimson.fluxTubePrimaryColor,
    )

    // 2. Mount Rift Hub -> Helm Systems (out-of-match & in-Rift) and verify persisted Target Assist & Dynamic HUD Accents toggles (>= 48dp)
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var isInMatchState by mutableStateOf(false)
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 4,
            bestShipId = 4,
            riftShards = 999L,
            unreadCommsCount = 0,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = isInMatchState,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = { activeNode = NexusCoreNode.ORBITAL_HUB },
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    // Navigate from Hub into Helm Systems (HELM_CODEX_BAY)
    clickFirstTag("nexus_node_helm_systems")

    // Helm Systems (out of match): verify >= 48dp Target Assist & Dynamic HUD Accents toggles + persistence
    assertAllVisibleTagsInsideRoot(
      listOf("helm_target_assist_toggle", "helm_dynamic_hud_accents_toggle"),
    )
    assertTrue(
      "Helm Systems must display explicit DYNAMIC HUD ACCENTS toggle label",
      composeTestRule.onAllNodesWithText("DYNAMIC HUD ACCENTS", substring = false, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isNotEmpty(),
    )
    assertNoBannedCopyOrEmojis()
    assertTrue("Target Assist must default ON", RiftCalibrationState.targetAssistEnabled)
    assertTrue("Dynamic HUD Accents must default ON", HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled)

    clickFirstTag("helm_target_assist_toggle")
    assertFalse("Clicking Helm Target Assist toggle must disable Target Assist", RiftCalibrationState.targetAssistEnabled)
    // Verify SharedPreferences cold-start reload persistence for Target Assist
    RiftCalibrationState.targetAssistEnabled = true
    RiftCalibrationState.loadFromPrefs(context)
    assertFalse("Target Assist OFF must persist across SharedPreferences reload", RiftCalibrationState.targetAssistEnabled)

    clickFirstTag("helm_dynamic_hud_accents_toggle")
    assertFalse("Clicking Helm HUD Accents toggle must turn dynamic accents OFF", HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled)
    HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled = true
    assertFalse(
      "Dynamic HUD Accents OFF must persist across SharedPreferences cold-start reload",
      HubDynamicHudAccentPolicy.syncFromPrefs(context),
    )

    // Switch to in-Rift playfield settings menu (isInMatch = true) and verify in-Rift Target Assist toggle (>= 48dp)
    isInMatchState = true
    settleUi()
    assertAllVisibleTagsInsideRoot(
      listOf("in_rift_playfield_settings_bar", "in_rift_target_assist_toggle", "helm_dynamic_hud_accents_toggle"),
    )
    val inRiftToggleNode =
      composeTestRule.onAllNodesWithTag("in_rift_target_assist_toggle", useUnmergedTree = true).fetchSemanticsNodes().first()
    val inRiftDens = inRiftToggleNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "In-Rift Target Assist toggle height must be >= 48dp (was ${inRiftToggleNode.size.height / inRiftDens}dp)",
      inRiftToggleNode.size.height / inRiftDens >= 47.5f,
    )
    assertNoBannedCopyOrEmojis()

    clickFirstTag("in_rift_target_assist_toggle")
    assertTrue("Clicking in-Rift Target Assist toggle must re-enable Target Assist", RiftCalibrationState.targetAssistEnabled)
    RiftCalibrationState.targetAssistEnabled = false
    RiftCalibrationState.loadFromPrefs(context)
    assertTrue("In-Rift Target Assist ON must persist across SharedPreferences reload", RiftCalibrationState.targetAssistEnabled)

    clickFirstTag("helm_dynamic_hud_accents_toggle")
    assertTrue("Dynamic HUD Accents must toggle cleanly back ON", HubDynamicHudAccentPolicy.syncFromPrefs(context))

    // Also verify in-Rift glass terminal header Target Assist toggle when opened directly on NexusCoreNode.HELM_SYSTEMS
    activeNode = NexusCoreNode.HELM_SYSTEMS
    settleUi()
    assertAllVisibleTagsInsideRoot(listOf("in_rift_header_target_assist_toggle"))
    val headerToggleNode =
      composeTestRule.onAllNodesWithTag("in_rift_header_target_assist_toggle", useUnmergedTree = true).fetchSemanticsNodes().first()
    val headerDens = headerToggleNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "In-Rift header Target Assist toggle height must be >= 48dp (was ${headerToggleNode.size.height / headerDens}dp)",
      headerToggleNode.size.height / headerDens >= 47.5f,
    )
    clickFirstTag("in_rift_header_target_assist_toggle")
    assertFalse("Clicking in-Rift header Target Assist toggle must persist OFF", RiftCalibrationState.targetAssistEnabled)
    clickFirstTag("in_rift_header_target_assist_toggle")
    assertTrue("Clicking in-Rift header Target Assist toggle again must persist ON", RiftCalibrationState.targetAssistEnabled)
  }

  @Test
  fun audioLifecycleSilence_togglesCleanlyAcrossPauseAndResume() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val sfx = RiftSoundSynthesizer(context.cacheDir)
    try {
      RiftSoundSynthesizer.activeInstance = sfx

      RiftSoundSynthesizer.notifyAppForegroundState(false)
      assertFalse(
        "Audio foreground state must be false after backgrounding",
        RiftSoundSynthesizer.isAppCurrentlyForeground(),
      )

      RiftSoundSynthesizer.notifyAppForegroundState(true)
      assertTrue(
        "Audio foreground state must be true after resuming",
        RiftSoundSynthesizer.isAppCurrentlyForeground(),
      )

      RiftSoundSynthesizer.notifyAppForegroundState(false)
      assertFalse(
        "Audio foreground state must return to false on pause/stop",
        RiftSoundSynthesizer.isAppCurrentlyForeground(),
      )
    } finally {
      sfx.release()
      RiftSoundSynthesizer.activeInstance = null
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun hubStageShipArtwork_highQualityScalingDeGrainAnd8ShipParity() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    // 1. Verify high-quality Hub ship scaling/filtering policy guards
    assertTrue("Hub ship stage must decode full un-downsampled drawable-nodpi assets", HubStageShipArtworkPolicy.USE_FULL_UNDOWNSAMPLED_DECODE)
    assertFalse("Grainy 4.55x Sobel PBR normal-map shader must stay bypassed on Hub stage", HubStageShipArtworkPolicy.USE_PBR_SOBEL_NORMAL_OVERLAY)
    assertFalse("Pixelated 1.016x silhouette outline fringe must stay removed on Hub stage", HubStageShipArtworkPolicy.USE_PIXELATED_OUTLINE_FRINGE)
    assertTrue("Edge-preserving interior de-grain must be active", HubStageShipArtworkPolicy.ENABLE_EDGE_PRESERVING_DEGRAIN)
    assertTrue("Mitchell-Netravali bicubic supersampling must be active", HubStageShipArtworkPolicy.ENABLE_MITCHELL_BICUBIC_UPSCALE)
    assertEquals("Hub ship stage must use FilterQuality.High", FilterQuality.High, HubStageShipArtworkPolicy.STAGE_FILTER_QUALITY)

    // 2. Verify target-dimension scaling never downscales high-res sources and cleanly upscales 256px -> 512px
    assertEquals(512 to 512, HubStageShipArtworkPolicy.computeStageTargetDimensions(256, 256))
    assertEquals(512 to 512, HubStageShipArtworkPolicy.computeStageTargetDimensions(512, 512))
    assertEquals(1024 to 1024, HubStageShipArtworkPolicy.computeStageTargetDimensions(1024, 1024))

    // 3. Verify Mitchell-Netravali kernel partition of unity and zero support outside radius 2
    listOf(0.0f, 0.25f, 0.5f, 0.75f).forEach { frac ->
      val sum =
        HubStageShipArtworkPolicy.mitchellNetravaliWeight(-1f - frac) +
          HubStageShipArtworkPolicy.mitchellNetravaliWeight(-frac) +
          HubStageShipArtworkPolicy.mitchellNetravaliWeight(1f - frac) +
          HubStageShipArtworkPolicy.mitchellNetravaliWeight(2f - frac)
      assertEquals("Mitchell-Netravali 4-tap weights must sum to 1.0 at frac=$frac", 1.0f, sum, 0.0005f)
    }
    assertEquals(0f, HubStageShipArtworkPolicy.mitchellNetravaliWeight(2.0f), 0.0001f)
    assertEquals(0f, HubStageShipArtworkPolicy.mitchellNetravaliWeight(2.5f), 0.0001f)

    // 4. Verify edge-preserving de-grain reduces micro-speckling on flat metallic plates while keeping dark seams & alpha crisp
    val testDim = 16
    val noisyPixels = IntArray(testDim * testDim)
    for (y in 0 until testDim) {
      for (x in 0 until testDim) {
        val idx = y * testDim + x
        if (x < 2 || x >= testDim - 2 || y < 2 || y >= testDim - 2) {
          noisyPixels[idx] = 0x00000000 // transparent exterior
        } else if (x == 8) {
          noisyPixels[idx] = (0xFF shl 24) or (22 shl 16) or (26 shl 8) or 34 // crisp dark armor panel seam
        } else {
          // Metallic plate with alternating +/- 8 micro-grain speckle
          val grain = if (((x + y) and 1) == 0) 8 else -8
          val v = (140 + grain).coerceIn(0, 255)
          noisyPixels[idx] = (0xFF shl 24) or (v shl 16) or (v shl 8) or (v + 10)
        }
      }
    }
    val deGrained = HubStageShipArtworkCache.applyEdgePreservingDeGrain(noisyPixels, testDim, testDim)
    val rawCenterDelta =
      abs(((noisyPixels[6 * testDim + 5] ushr 16) and 0xFF) - ((noisyPixels[6 * testDim + 6] ushr 16) and 0xFF))
    val smoothCenterDelta =
      abs(((deGrained[6 * testDim + 5] ushr 16) and 0xFF) - ((deGrained[6 * testDim + 6] ushr 16) and 0xFF))
    assertTrue(
      "Edge-preserving de-grain must smooth low-amplitude plate micro-speckling (rawDelta=$rawCenterDelta, smoothDelta=$smoothCenterDelta)",
      smoothCenterDelta < rawCenterDelta,
    )
    val seamRedAfter = (deGrained[6 * testDim + 8] ushr 16) and 0xFF
    assertTrue("Edge-preserving de-grain must keep high-contrast dark armor seams crisp (seamR=$seamRedAfter)", seamRedAfter <= 30)
    assertEquals("Transparent exterior must remain untouched", 0x00000000, deGrained[0])

    // 5. Verify premultiplied Mitchell-Netravali 2x upscale produces smooth anti-aliased edge with zero dark fringe
    val upscaled = HubStageShipArtworkCache.upscaleMitchellBicubicPremultiplied(deGrained, testDim, testDim, testDim * 2, testDim * 2)
    assertEquals(testDim * 2 * testDim * 2, upscaled.size)
    val upscaledInterior = upscaled[12 * (testDim * 2) + 10]
    assertTrue("Upscaled interior armor pixel must stay opaque (alpha=${(upscaledInterior ushr 24) and 0xFF})", ((upscaledInterior ushr 24) and 0xFF) >= 250)
    assertEquals("Upscaled exterior corner must remain cleanly transparent", 0x00000000, upscaled[0])

    // 6. Verify all 8 canonical ships resolve cleanly via HubStageShipArtworkCache (cached O(1), skins supported, Low Graphics bypasses cleanly)
    val canonicalShipIds = listOf(1, 4, 5, 6, 7, 8, 9, 10)
    canonicalShipIds.forEach { shipId ->
      val entry =
        HubStageShipArtworkCache.resolveStageArtwork(
          context = context,
          shipId = shipId,
          trimStyleOverride = 0,
          lowGraphics = false,
        )
      assertTrue("Canonical ship id=$shipId must resolve a valid Hub stage artwork entry", entry != null)
      val resolved = entry!!
      assertFalse("Resolved stage bitmap for ship id=$shipId must not be recycled", resolved.stageBitmap.isRecycled)
      assertTrue(
        "Resolved stage ImageBitmap for ship id=$shipId must be >= 512px (was ${resolved.stageImageBitmap.width}x${resolved.stageImageBitmap.height})",
        resolved.stageImageBitmap.width >= HubStageShipArtworkPolicy.MIN_STAGE_SUPERSAMPLE_PX &&
          resolved.stageImageBitmap.height >= HubStageShipArtworkPolicy.MIN_STAGE_SUPERSAMPLE_PX,
      )
      val cachedHit =
        HubStageShipArtworkCache.resolveStageArtwork(
          context = context,
          shipId = shipId,
          trimStyleOverride = 0,
          lowGraphics = false,
        )
      assertTrue("Second resolveStageArtwork call for ship id=$shipId must return exact cached instance (zero reallocation)", cachedHit === resolved)
    }
    val skinnedEntry =
      HubStageShipArtworkCache.resolveStageArtwork(
        context = context,
        shipId = 1,
        trimStyleOverride = 4,
        lowGraphics = false,
      )
    assertTrue("Skinned Hub ship artwork must resolve cleanly with trimStyle=4", skinnedEntry != null && skinnedEntry.trimStyle == 4)
    val lowGfxEntry =
      HubStageShipArtworkCache.resolveStageArtwork(
        context = context,
        shipId = 1,
        trimStyleOverride = 0,
        lowGraphics = true,
      )
    assertTrue("Low Graphics mode must bypass high-res authored stage cache cleanly for procedural fallback", lowGfxEntry == null)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun cockpitShellAccentCache_recolorsFrameTrimAndOverwatchFluxTubesWithoutTouchingSeamsOrText() {
    val brushedArmorPlateArgb = (0xFF shl 24) or (114 shl 16) or (122 shl 8) or 132
    val goldTrimArgb = (0xFF shl 24) or (218 shl 16) or (168 shl 8) or 68
    val perimeterEdgeCyanArgb = (0xFF shl 24) or (44 shl 16) or (196 shl 8) or 224
    val cyanFluxArgb = (0xFF shl 24) or (24 shl 16) or (210 shl 8) or 248
    val hotCoreArgb = (0xFF shl 24) or (214 shl 16) or (244 shl 8) or 252
    val darkGunmetalArgb = (0xFF shl 24) or (34 shl 16) or (42 shl 8) or 54
    val blackSeamArgb = (0xFF shl 24) or (8 shl 16) or (12 shl 8) or 18
    val transparentArgb = 0x00000000

    // 1. Verify pixel classifier splits bulkhead into 3 distinct ship/skin zones (primary armor plate, secondary bevel, subtle edge rim)
    val primaryArmorPlate = HubCockpitShellAccentCache.classifyShellAccentPixel(brushedArmorPlateArgb, normX = 0.04f, normY = 0.45f)
    val topPocketBevel = HubCockpitShellAccentCache.classifyShellAccentPixel(goldTrimArgb, normX = 0.21f, normY = 0.05f)
    val sideRailBevel = HubCockpitShellAccentCache.classifyShellAccentPixel(goldTrimArgb, normX = 0.03f, normY = 0.45f)
    val cornerBracketBevel = HubCockpitShellAccentCache.classifyShellAccentPixel(goldTrimArgb, normX = 0.08f, normY = 0.14f)
    val bottomBayBevel = HubCockpitShellAccentCache.classifyShellAccentPixel(goldTrimArgb, normX = 0.50f, normY = 0.92f)
    val outerEdgeRim = HubCockpitShellAccentCache.classifyShellAccentPixel(perimeterEdgeCyanArgb, normX = 0.15f, normY = 0.92f)
    assertEquals(HubShellAccentPixelZone.BULKHEAD_PRIMARY_ARMOR, primaryArmorPlate.zone)
    assertTrue(
      "Primary armor plate anodized highlight must stay subtle (never a flat wash, weight=${primaryArmorPlate.weight})",
      primaryArmorPlate.weight in 0.12f..0.32f,
    )
    assertEquals(HubShellAccentPixelZone.BULKHEAD_SECONDARY_BEVEL, topPocketBevel.zone)
    assertEquals(HubShellAccentPixelZone.BULKHEAD_SECONDARY_BEVEL, sideRailBevel.zone)
    assertEquals(HubShellAccentPixelZone.BULKHEAD_SECONDARY_BEVEL, cornerBracketBevel.zone)
    assertEquals(HubShellAccentPixelZone.BULKHEAD_SECONDARY_BEVEL, bottomBayBevel.zone)
    assertTrue("Gold bevel weight must be substantial (> 0.5)", topPocketBevel.weight > 0.5f)
    assertEquals(HubShellAccentPixelZone.BULKHEAD_EDGE_RIM, outerEdgeRim.zone)
    assertTrue("Outer edge-rim strip weight must be substantial (> 0.5)", outerEdgeRim.weight > 0.5f)

    // 2. Verify pixel classifier isolates Overwatch ring flux tubes, upper-right Rift conduit, lower-right energy cell & circular corner Rift cutout
    val ringFluxTube = HubCockpitShellAccentCache.classifyShellAccentPixel(cyanFluxArgb, normX = 0.72f, normY = 0.50f)
    val upperRightConduit = HubCockpitShellAccentCache.classifyShellAccentPixel(cyanFluxArgb, normX = 0.89f, normY = 0.20f)
    val lowerRightCell = HubCockpitShellAccentCache.classifyShellAccentPixel(cyanFluxArgb, normX = 0.92f, normY = 0.72f)
    val hotFluxCore = HubCockpitShellAccentCache.classifyShellAccentPixel(hotCoreArgb, normX = 0.92f, normY = 0.72f)
    val cornerRiftCenter =
      HubCockpitShellAccentCache.classifyShellAccentPixel(
        cyanFluxArgb,
        normX = HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_X_PX / HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX,
        normY = HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_Y_PX / HubPerimeterBayAnchors.SHELL_SRC_HEIGHT_PX,
      )
    assertEquals(HubShellAccentPixelZone.OVERWATCH_FLUX, ringFluxTube.zone)
    assertEquals(HubShellAccentPixelZone.OVERWATCH_FLUX, upperRightConduit.zone)
    assertEquals(HubShellAccentPixelZone.OVERWATCH_FLUX, lowerRightCell.zone)
    assertEquals(HubShellAccentPixelZone.OVERWATCH_FLUX, hotFluxCore.zone)
    assertEquals(HubShellAccentPixelZone.CORNER_RIFT_CUTOUT, cornerRiftCenter.zone)
    assertEquals("Corner Rift cutout center must punch out at 100% strength", 1f, cornerRiftCenter.weight, 0.001f)
    assertTrue(
      "Corner Rift center must lie inside circular cutout mask",
      HubCockpitShellAccentCache.isInsideCornerRiftCutout(
        HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_X_PX / HubPerimeterBayAnchors.SHELL_SRC_WIDTH_PX,
        HubPerimeterBayAnchors.SHELL_CORNER_RIFT_CENTER_Y_PX / HubPerimeterBayAnchors.SHELL_SRC_HEIGHT_PX,
      ),
    )
    assertFalse(
      "Upper-right conduit pipe outside circular bezel must remain outside cutout mask",
      HubCockpitShellAccentCache.isInsideCornerRiftCutout(0.89f, 0.20f),
    )
    assertTrue("Flux tube weight must be substantial (> 0.6)", ringFluxTube.weight > 0.6f)
    assertTrue("White-hot flux core tint must stay gentle (<= 0.45)", hotFluxCore.weight in 0.15f..0.45f)

    // 3. Verify dark gunmetal recesses, black panel seams, and transparent apertures stay 100% untouched
    assertEquals(
      HubShellAccentPixelZone.NONE,
      HubCockpitShellAccentCache.classifyShellAccentPixel(darkGunmetalArgb, normX = 0.25f, normY = 0.05f).zone,
    )
    assertEquals(
      HubShellAccentPixelZone.NONE,
      HubCockpitShellAccentCache.classifyShellAccentPixel(blackSeamArgb, normX = 0.75f, normY = 0.50f).zone,
    )
    assertEquals(
      HubShellAccentPixelZone.NONE,
      HubCockpitShellAccentCache.classifyShellAccentPixel(transparentArgb, normX = 0.75f, normY = 0.50f).zone,
    )

    // 4. Verify HSV recoloring preserves original alpha & luminance while cleanly shifting hue
    val recoloredToViolet =
      HubCockpitShellAccentCache.recolorShellPixelHsv(
        argb = cyanFluxArgb,
        targetHue = 275f,
        targetSat = 0.65f,
        blendWeight = 0.92f,
        isLuminousEnergy = true,
      )
    assertEquals("Alpha channel must remain bit-exact", 0xFF, (recoloredToViolet ushr 24) and 0xFF)
    val recR = (recoloredToViolet ushr 16) and 0xFF
    val recG = (recoloredToViolet ushr 8) and 0xFF
    val recB = recoloredToViolet and 0xFF
    assertTrue("Gravity Rift violet recolor must shift red above green (r=$recR, g=$recG, b=$recB)", recR > recG + 30 && recB > recG + 40)

    // 5. Build a synthetic multi-zone cockpit shell bitmap and verify end-to-end cache behavior across ships, skins, Rifts, corner cutout & OFF toggle
    val w = 32
    val h = 18
    val pixels = IntArray(w * h) { darkGunmetalArgb }
    val armorPlateX = 2; val armorPlateY = 8 // normX=0.08, normY=0.47 (side-rail brushed steel armor plate)
    val topBevelX = 6; val topBevelY = 1 // normX=0.20, normY=0.08 (top pocket bevel trim)
    val bottomBevelX = 16; val bottomBevelY = 16 // normX=0.52, normY=0.92 (5-bay bottom bevel rim)
    val edgeRimX = 5; val edgeRimY = 16 // normX=0.17, normY=0.92 (outer bulkhead edge-rim strip)
    val ringFluxX = 22; val ringFluxY = 9 // normX=0.70, normY=0.53 (Overwatch ring flux tube)
    val upperConduitX = 28; val upperConduitY = 3 // normX=0.89, normY=0.19 (upper-right Rift conduit outside circular corner socket)
    val cornerRiftX = 29; val cornerRiftY = 2 // normX=0.92, normY=0.14 (inside circular upper-right corner Rift cutout)
    val lowerCellX = 29; val lowerCellY = 13 // normX=0.92, normY=0.75 (lower-right energy cell)
    val darkPocketX = 8; val darkPocketY = 1 // dark gunmetal pocket recess
    val seamX = 10; val seamY = 9 // dark metal seam
    val apertureX = 16; val apertureY = 9 // transparent window
    pixels[armorPlateY * w + armorPlateX] = brushedArmorPlateArgb
    pixels[topBevelY * w + topBevelX] = goldTrimArgb
    pixels[bottomBevelY * w + bottomBevelX] = goldTrimArgb
    pixels[edgeRimY * w + edgeRimX] = perimeterEdgeCyanArgb
    pixels[ringFluxY * w + ringFluxX] = cyanFluxArgb
    pixels[upperConduitY * w + upperConduitX] = cyanFluxArgb
    pixels[cornerRiftY * w + cornerRiftX] = cyanFluxArgb
    pixels[lowerCellY * w + lowerCellX] = cyanFluxArgb
    pixels[darkPocketY * w + darkPocketX] = darkGunmetalArgb
    pixels[seamY * w + seamX] = blackSeamArgb
    pixels[apertureY * w + apertureX] = transparentArgb

    val sourceBmp = android.graphics.Bitmap.createBitmap(pixels, w, h, android.graphics.Bitmap.Config.ARGB_8888)
    val sourceImg = sourceBmp.asImageBitmap()

    // OFF toggle immediately returns exact untouched neutral ImageBitmap reference
    val offPalette = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 4, trimStyleId = 4, dynamicEnabled = false)
    val offResult = HubCockpitShellAccentCache.resolveAccentedShellImageBitmap(sourceBmp, sourceImg, offPalette)
    assertTrue("Dynamic HUD Accents OFF must immediately return untouched neutral ImageBitmap", offResult === sourceImg)
    assertFalse("OFF palette must never tint text colors", offPalette.tintsTextColors)

    // Pulsar Stock vs Pulsar Sovereign Gold (skin 2): all 3 bulkhead zones shift with 2-tone separation while Phase Rift flux tubes remain steady
    val pulsarStock = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 1, trimStyleId = 0, dynamicEnabled = true)
    val pulsarSovereign = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 1, trimStyleId = 2, dynamicEnabled = true)
    val pulsarStockImg = HubCockpitShellAccentCache.resolveAccentedShellImageBitmap(sourceBmp, sourceImg, pulsarStock)
    val pulsarStockHit = HubCockpitShellAccentCache.resolveAccentedShellImageBitmap(sourceBmp, sourceImg, pulsarStock)
    assertTrue("Repeat call with identical palette must return exact cached ImageBitmap", pulsarStockHit === pulsarStockImg)
    val pulsarSovereignImg = HubCockpitShellAccentCache.resolveAccentedShellImageBitmap(sourceBmp, sourceImg, pulsarSovereign)

    val stockAndroid = pulsarStockImg.asAndroidBitmap()
    val sovereignAndroid = pulsarSovereignImg.asAndroidBitmap()
    assertEquals(
      "Static baked corner Rift pixel inside circular upper-right cutout must be cleanly punched out (alpha == 0)",
      0,
      (stockAndroid.getPixel(cornerRiftX, cornerRiftY) ushr 24) and 0xFF,
    )
    assertEquals(
      "Static baked corner Rift pixel must remain cleanly punched out across equipped armor skins",
      0,
      (sovereignAndroid.getPixel(cornerRiftX, cornerRiftY) ushr 24) and 0xFF,
    )
    assertFalse(
      "Equipping Sovereign Gold armor skin must shift primary brushed armor plate tone",
      stockAndroid.getPixel(armorPlateX, armorPlateY) == sovereignAndroid.getPixel(armorPlateX, armorPlateY),
    )
    assertFalse(
      "Equipping Sovereign Gold armor skin must shift top pocket secondary bevel color",
      stockAndroid.getPixel(topBevelX, topBevelY) == sovereignAndroid.getPixel(topBevelX, topBevelY),
    )
    assertFalse(
      "Equipping Sovereign Gold armor skin must shift 5-bay bottom rim secondary bevel color",
      stockAndroid.getPixel(bottomBevelX, bottomBevelY) == sovereignAndroid.getPixel(bottomBevelX, bottomBevelY),
    )
    assertFalse(
      "Equipping Sovereign Gold armor skin must shift outer perimeter edge-rim color",
      stockAndroid.getPixel(edgeRimX, edgeRimY) == sovereignAndroid.getPixel(edgeRimX, edgeRimY),
    )
    assertFalse(
      "Multi-tone bulkhead must keep primary armor plate distinct from secondary bevel",
      sovereignAndroid.getPixel(armorPlateX, armorPlateY) == sovereignAndroid.getPixel(topBevelX, topBevelY),
    )
    assertFalse(
      "Multi-tone bulkhead must keep secondary bevel distinct from outer edge rim",
      sovereignAndroid.getPixel(topBevelX, topBevelY) == sovereignAndroid.getPixel(edgeRimX, edgeRimY),
    )
    assertEquals(
      "Armor skin change alone must keep harnessed Phase Rift flux tube color steady",
      stockAndroid.getPixel(ringFluxX, ringFluxY),
      sovereignAndroid.getPixel(ringFluxX, ringFluxY),
    )
    assertEquals(
      "Armor skin change alone must keep upper-right Rift conduit color steady",
      stockAndroid.getPixel(upperConduitX, upperConduitY),
      sovereignAndroid.getPixel(upperConduitX, upperConduitY),
    )
    assertEquals(
      "Armor skin change alone must keep lower-right energy cell color steady",
      stockAndroid.getPixel(lowerCellX, lowerCellY),
      sovereignAndroid.getPixel(lowerCellX, lowerCellY),
    )
    assertEquals("Dark gunmetal pocket recess must remain 100% untouched", darkGunmetalArgb, sovereignAndroid.getPixel(darkPocketX, darkPocketY))
    assertEquals("Black panel seam must remain 100% untouched", blackSeamArgb, sovereignAndroid.getPixel(seamX, seamY))
    assertEquals("Transparent aperture must remain 100% untouched", transparentArgb, sovereignAndroid.getPixel(apertureX, apertureY))

    // Switching ship from Quasar (Gravity Rift amber-gold) -> Solaris (Chrono Rift emerald-mint) shifts Overwatch flux tubes, upper-right conduit & lower-right energy cell
    val quasarPalette = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 4, trimStyleId = 0, dynamicEnabled = true)
    val solarisPalette = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 7, trimStyleId = 0, dynamicEnabled = true)
    val quasarAndroid = HubCockpitShellAccentCache.resolveAccentedShellImageBitmap(sourceBmp, sourceImg, quasarPalette).asAndroidBitmap()
    val solarisAndroid = HubCockpitShellAccentCache.resolveAccentedShellImageBitmap(sourceBmp, sourceImg, solarisPalette).asAndroidBitmap()
    assertFalse(
      "Gravity Rift vs Chrono Rift must distinctly shift Overwatch ring flux tubes",
      quasarAndroid.getPixel(ringFluxX, ringFluxY) == solarisAndroid.getPixel(ringFluxX, ringFluxY),
    )
    assertFalse(
      "Gravity Rift vs Chrono Rift must distinctly shift upper-right Rift conduit",
      quasarAndroid.getPixel(upperConduitX, upperConduitY) == solarisAndroid.getPixel(upperConduitX, upperConduitY),
    )
    assertFalse(
      "Gravity Rift vs Chrono Rift must distinctly shift lower-right energy cell",
      quasarAndroid.getPixel(lowerCellX, lowerCellY) == solarisAndroid.getPixel(lowerCellX, lowerCellY),
    )
    assertTrue(
      "Bounded shell accent LRU cache must stay <= 2 entries to protect mobile memory (was ${HubCockpitShellAccentCache.cachedEntryCountForTests()})",
      HubCockpitShellAccentCache.cachedEntryCountForTests() <= 2,
    )

    // Verify all 8 canonical ships resolve cleanly with neutral text locked
    listOf(1, 4, 5, 6, 7, 8, 9, 10).forEach { sid ->
      val p = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = sid, trimStyleId = 0, dynamicEnabled = true)
      assertFalse("Ship $sid dynamic palette must never tint text colors", p.tintsTextColors)
      val out = HubCockpitShellAccentCache.resolveAccentedShellImageBitmap(sourceBmp, sourceImg, p)
      assertTrue("Ship $sid must produce valid accented shell bitmap", out.width == w && out.height == h)
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun dominantTwoToneSkinExtractionAndLiveCornerRift_verifyCutoutPlacementAndCoreExclusion() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    HubDynamicHudAccentPolicy.resetForTests(context)
    HubCockpitShellAccentCache.clearForTests()

    // 1. Synthetic armor skin bitmap with Crimson plates (hue ~350deg), Cobalt trim (hue ~220deg), and a neon-green central Rift Core socket (hue ~120deg)
    val dim = 32
    val skinPixels = IntArray(dim * dim) { 0x00000000 }
    val crimsonPlateArgb = (0xFF shl 24) or (215 shl 16) or (42 shl 8) or 68
    val cobaltTrimArgb = (0xFF shl 24) or (40 shl 16) or (118 shl 8) or 224
    val neonGreenCoreArgb = (0xFF shl 24) or (20 shl 16) or (245 shl 8) or 45
    for (y in 4 until dim - 4) {
      for (x in 4 until dim - 4) {
        val dx = (x + 0.5f) / dim - 0.5f
        val dy = (y + 0.5f) / dim - 0.5f
        val dist = kotlin.math.hypot(dx, dy)
        skinPixels[y * dim + x] =
          when {
            dist <= 0.14f -> neonGreenCoreArgb // Inside central Rift Core socket: MUST be excluded from armor extraction!
            y < 11 || y >= dim - 11 -> cobaltTrimArgb // Secondary contrasting trim band
            else -> crimsonPlateArgb // Primary dominant armor plate
          }
      }
    }
    val syntheticSkinBmp = android.graphics.Bitmap.createBitmap(skinPixels, dim, dim, android.graphics.Bitmap.Config.ARGB_8888)
    val extracted =
      HubBulkheadSkinAccentResolver.extractDominantTwoToneSkinColors(
        bitmap = syntheticSkinBmp,
        fallbackPrimaryColor = androidx.compose.ui.graphics.Color(0xFF38BDF8),
        fallbackSecondaryColor = androidx.compose.ui.graphics.Color(0xFFEAB308),
        coreSocket = com.example.engine.AuthoredCoreSocket(0.5f, 0.5f, 0.14f),
      )
    assertTrue("Extractor must mark bitmap extraction active", extracted.extractedFromBitmap)
    assertTrue(
      "Extracted 2-tone bulkhead colors must maintain >= 40deg high-contrast hue separation (was ${extracted.hueSeparationDeg})",
      extracted.hueSeparationDeg >= HubBulkheadSkinAccentResolver.MIN_TWO_TONE_HUE_SEPARATION_DEG - 1f,
    )
    val h1 = HubBulkheadSkinAccentResolver.colorHueDeg(extracted.dominantPrimaryColor)
    val h2 = HubBulkheadSkinAccentResolver.colorHueDeg(extracted.dominantSecondaryColor)
    assertTrue(
      "Extracted tones must exclude central neon-green Rift Core (~120deg); got h1=$h1, h2=$h2",
      HubBulkheadSkinAccentResolver.circularHueDistanceDeg(h1, 120f) > 35f &&
        HubBulkheadSkinAccentResolver.circularHueDistanceDeg(h2, 120f) > 35f,
    )

    // 2. Verify live Hub renders 1:1 circular live corner Rift cutout inside root bounds in BOTH full graphics and Low Graphics fallback
    var recomposeTick by mutableIntStateOf(0)
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val prevLowGfx = com.example.engine.RiftSpriteBaker.lowGraphicsMode
    com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(false)
    try {
      composeTestRule.setContent {
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            androidx.compose.runtime.key(recomposeTick) {
              NexusAiConsoleModal(
                messages = emptyList<NexusChatMessage>(),
                streamState = NexusStreamState.Idle,
                lastFailedQuestion = null,
                activeShipSummary = "INTERCEPTOR MK-I",
                pilotLevel = 1,
                pointBudget = 100,
                highestBountySummary = "320",
                onSendQuestion = {},
                onRetryLastQuestion = {},
                onClearHistory = {},
                onCloseModal = {},
                callsign = "TESTPILOT",
                syndicateTag = "NOVA",
                syndicateName = "SOLAR NOVA",
                activeShipId = 4,
                bestShipId = 4,
                riftShards = 999L,
                unreadCommsCount = 0,
                currentUserId = "pilot_1",
                totalOnlinePilots = 2,
                syndicateOnlineCount = 1,
                strikeWingOnlineCount = 1,
                onlineHumanPilots = samplePilots,
                isInMatch = false,
                activeNode = NexusCoreNode.ORBITAL_HUB,
                onSelectNode = {},
                onSelectNexusLobby = {},
                liveResonance = 320,
                isGoogleAuthenticated = true,
                overwatchInstances = sampleInstances,
                selectedOverwatchKey = "SECTOR_CONVERGENCE",
                isNetworkOnline = true,
                cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
                syndicateDirectory = sampleSyndicates,
                cloudLeaderboard = sampleLeaderboard,
                showStartupWelcomePrompt = false,
                onDismissStartupWelcomePrompt = {},
              )
            }
          }
        }
      }
      settleUi()

      assertAllVisibleTagsInsideRoot(listOf("hub_cockpit_perimeter_frame", "hub_overwatch_live_corner_rift"))
      val cornerNode =
        composeTestRule.onAllNodesWithTag("hub_overwatch_live_corner_rift", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
      assertTrue(
        "Live corner Rift cutout must maintain strict 1:1 circular aspect ratio (w=${cornerNode.size.width}, h=${cornerNode.size.height})",
        abs(cornerNode.size.width - cornerNode.size.height) <= 2,
      )
      assertTrue(
        "Live corner Rift cutout must have non-trivial visible diameter (w=${cornerNode.size.width})",
        cornerNode.size.width >= 16,
      )
      assertNoBannedCopyOrEmojis()

      // Switch to Low Graphics fallback and verify fallback frame + procedural corner Rift remain cleanly inside bounds
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      recomposeTick++
      settleUi()
      assertAllVisibleTagsInsideRoot(listOf("hub_cockpit_perimeter_frame_fallback", "hub_overwatch_live_corner_rift"))
      val fallbackCornerNode =
        composeTestRule.onAllNodesWithTag("hub_overwatch_live_corner_rift", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
      assertTrue(
        "Low Graphics corner Rift node must remain 1:1 circular (w=${fallbackCornerNode.size.width}, h=${fallbackCornerNode.size.height})",
        abs(fallbackCornerNode.size.width - fallbackCornerNode.size.height) <= 2,
      )
    } finally {
      com.example.engine.RiftSpriteBaker.setLowGraphicsModeEnabled(prevLowGfx)
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun phone960x540_noUpperBackdropSeamHairlineAndLeftStageShipClearsBottomDock() {
    assertFalse(
      "Upper-stage horizontal backdrop seam hairline must remain disabled",
      HubOverwatchFramePolicy.DRAW_UPPER_STAGE_HORIZONTAL_SEAM_HAIRLINE,
    )
    assertTrue(
      "Minimum left-stage ship bottom clearance policy must be >= 16dp",
      HubOverwatchFramePolicy.MIN_LEFT_STAGE_SHIP_BOTTOM_CLEARANCE_DP >= 16f,
    )
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = NexusCoreNode.ORBITAL_HUB,
            onSelectNode = {},
            onSelectNexusLobby = {},
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
    assertNoTagOverlap("nexus_node_helm_systems", "hub_charged_ship_showcase")
    val shipNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_showcase", useUnmergedTree = true).fetchSemanticsNodes().first()
    val helmNode =
      composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().first()
    val dockNode =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first()
    val density = shipNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    val shipTopDp = shipNode.positionInRoot.y / density
    val shipBottomDp = (shipNode.positionInRoot.y + shipNode.size.height) / density
    val helmBottomDp = (helmNode.positionInRoot.y + helmNode.size.height) / density
    val dockTopDp = dockNode.positionInRoot.y / density
    val bottomClearanceDp = dockTopDp - shipBottomDp

    assertTrue(
      "Phone 960x540 charged ship must sit cleanly below top-left Helm hitbox (shipTop=${shipTopDp}dp, helmBottom=${helmBottomDp}dp)",
      shipTopDp >= helmBottomDp + 2f,
    )
    assertTrue(
      "Phone 960x540 charged ship must retain >= ${HubOverwatchFramePolicy.MIN_LEFT_STAGE_SHIP_BOTTOM_CLEARANCE_DP}dp breathing room above bottom dock (clearance=${bottomClearanceDp}dp, shipBottom=${shipBottomDp}dp, dockTop=${dockTopDp}dp)",
      bottomClearanceDp >= HubOverwatchFramePolicy.MIN_LEFT_STAGE_SHIP_BOTTOM_CLEARANCE_DP,
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h600dp-land-mdpi")
  fun tablet88Inch_noUpperBackdropSeamHairlineAndLeftStageShipClearsBottomDock() {
    assertFalse(
      "Upper-stage horizontal backdrop seam hairline must remain disabled on 8.8-inch tablet",
      HubOverwatchFramePolicy.DRAW_UPPER_STAGE_HORIZONTAL_SEAM_HAIRLINE,
    )
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 4,
            bestShipId = 4,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = NexusCoreNode.ORBITAL_HUB,
            onSelectNode = {},
            onSelectNexusLobby = {},
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
    assertNoTagOverlap("nexus_node_helm_systems", "hub_charged_ship_showcase")
    val shipNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_showcase", useUnmergedTree = true).fetchSemanticsNodes().first()
    val dockNode =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first()
    val density = shipNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    val shipBottomDp = (shipNode.positionInRoot.y + shipNode.size.height) / density
    val dockTopDp = dockNode.positionInRoot.y / density
    val bottomClearanceDp = dockTopDp - shipBottomDp

    assertTrue(
      "Tablet 8.8-inch charged ship must retain >= ${HubOverwatchFramePolicy.MIN_LEFT_STAGE_SHIP_BOTTOM_CLEARANCE_DP}dp breathing room above bottom dock (clearance=${bottomClearanceDp}dp, shipBottom=${shipBottomDp}dp, dockTop=${dockTopDp}dp)",
      bottomClearanceDp >= HubOverwatchFramePolicy.MIN_LEFT_STAGE_SHIP_BOTTOM_CLEARANCE_DP,
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun unifiedHubLayoutAndButtonLock_coversNonCommsScreensAndExcludesSubspaceComms() {
    assertTrue(
      "Subspace Comms must remain explicitly excluded from unified layout changes",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertTrue(
      "Primary navigation/action button anchors must stay locked",
      HubUnifiedLayoutPolicy.LOCK_PRIMARY_BUTTON_ANCHORS,
    )
    assertTrue(
      "Minimum interactive touch target policy must be >= 48dp",
      HubUnifiedLayoutPolicy.MIN_INTERACTIVE_TOUCH_TARGET_DP >= 48f,
    )
    assertFalse(
      "Subspace Comms node must return false for unified Hub layout",
      HubUnifiedLayoutPolicy.isUnifiedHubLayoutActiveForNode(NexusCoreNode.SUBSPACE_COMMS),
    )
    NexusCoreNode.entries.filter { it != NexusCoreNode.SUBSPACE_COMMS }.forEach { node ->
      assertTrue(
        "Non-Comms node $node must participate in unified Hub layout",
        HubUnifiedLayoutPolicy.isUnifiedHubLayoutActiveForNode(node),
      )
    }
    RiftHubSideBayMode.entries.forEach { bay ->
      assertTrue(
        "Hub side bay $bay must participate in unified Hub layout",
        HubUnifiedLayoutPolicy.isUnifiedHubLayoutActiveForBay(bay),
      )
    }

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    // 1. Hub main: all locked primary buttons stay inside root
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)

    // 2. Sweep non-Comms Hub sub-bays and verify unified full-width 2-tab stage framing and locked return/action buttons
    val bayTriggers =
      listOf(
        Triple(listOf("hub_charged_ship_showcase"), listOf("overwatch_ship_charge_button", "sub_screen_tab_2"), listOf("rift_frame_right_cosmetics_bay")),
        Triple(listOf("nexus_node_resonance"), emptyList(), listOf("conduit_rank_track_bay")),
        Triple(listOf("nexus_top_wing"), emptyList(), listOf("squadron_right_formation_bay")),
        Triple(listOf("nexus_top_syn"), emptyList(), listOf("syndicate_right_citadel_bay")),
        Triple(listOf("nexus_overwatch_terminal_readout", "nexus_node_convergence_gate"), listOf("game_mode_card_RIFT_SKIRMISH"), listOf("conduit_solo_track_right_bay")),
        Triple(listOf("nexus_top_callsign"), listOf("dossier_left_identity_bay"), listOf("dossier_right_career_bay")),
        Triple(
          listOf("nexus_node_helm_systems"),
          listOf(
            "helm_practice_guide_button",
            "helm_target_assist_toggle",
            "helm_dynamic_hud_accents_toggle",
          ),
          listOf("helm_right_codex_bay"),
        ),
      )

    for ((triggerSequence, requiredTab0Tags, requiredTab1Tags) in bayTriggers) {
      for (triggerTag in triggerSequence) {
        clickFirstTag(triggerTag)
      }
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hub_unified_port_wing_stage",
          "sub_screen_two_tab_bar",
          "nexus_scoop_window_identifier",
        ) + requiredTab0Tags,
      )
      if (triggerSequence.last() == "nexus_node_helm_systems") {
        listOf(
          "helm_practice_guide_button",
          "helm_target_assist_toggle",
          "helm_dynamic_hud_accents_toggle",
        ).forEach { helmControlTag ->
          val node =
            composeTestRule.onAllNodesWithTag(helmControlTag, useUnmergedTree = true).fetchSemanticsNodes().first()
          val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
          val heightDp = node.size.height / dens
          assertTrue(
            "Helm unified dock control '$helmControlTag' must be >= 48dp tall (was ${heightDp}dp)",
            heightDp >= 47.5f,
          )
        }
      }
      if (requiredTab1Tags.isNotEmpty()) {
        clickFirstTag("sub_screen_tab_1")
        assertAllVisibleTagsInsideRoot(requiredTab1Tags)
      }
      if (triggerSequence.last() == "nexus_node_convergence_gate") {
        clickFirstTag("sub_screen_tab_2")
        assertAllVisibleTagsInsideRoot(listOf("custom_right_tab_0"))
      }
      assertNoBannedCopyOrEmojis()
      // Return cleanly to Hub main via locked top-center RIFT HUB identifier
      clickFirstTag("nexus_scoop_window_identifier")
      assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
    }

    // 3. Explicitly verify Subspace Comms is EXCLUDED from unified Hub layout and perimeter chrome
    clickFirstTag("nexus_node_subspace_comms")
    assertEquals("Clicking SUBSPACE COMMS must open SUBSPACE_COMMS node", NexusCoreNode.SUBSPACE_COMMS, activeNode)
    assertTrue(
      "Subspace Comms must NOT attach hub_unified_port_wing_stage",
      composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "Subspace Comms must NOT attach hub_unified_starboard_wing_stage",
      composeTestRule.onAllNodesWithTag("hub_unified_starboard_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "Subspace Comms must NOT attach unified_terminal_top_rail",
      composeTestRule.onAllNodesWithTag("unified_terminal_top_rail", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "Subspace Comms must continue hiding the Hub perimeter cockpit frame",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun inRiftHeaderRail_appliesUnifiedRailToNonCommsAndExcludesSubspaceComms() {
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.HELM_SYSTEMS)

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = true,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    assertAllVisibleTagsInsideRoot(listOf("unified_terminal_top_rail", "in_rift_header_target_assist_toggle"))
    val assistNode =
      composeTestRule.onAllNodesWithTag("in_rift_header_target_assist_toggle", useUnmergedTree = true).fetchSemanticsNodes().first()
    val assistDens = assistNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "In-Rift header Target Assist toggle must be >= 48dp tall (was ${assistNode.size.height / assistDens}dp)",
      assistNode.size.height / assistDens >= 47.5f,
    )
    val initialAssist = RiftCalibrationState.targetAssistEnabled
    clickFirstTag("in_rift_header_target_assist_toggle")
    assertEquals(
      "In-Rift header Target Assist toggle must persist toggled state",
      !initialAssist,
      RiftCalibrationState.targetAssistEnabled,
    )

    // Switch to Subspace Comms while in-match -> unified_terminal_top_rail must NOT apply
    activeNode = NexusCoreNode.SUBSPACE_COMMS
    settleUi()
    assertTrue(
      "In-match Subspace Comms must remain excluded from unified_terminal_top_rail",
      composeTestRule.onAllNodesWithTag("unified_terminal_top_rail", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun resonanceOpenStageAndLeaderboardOverwatch_preservesDataAndBulkheadInvariants() {
    // 1. Verify Build #418 open-stage policy invariants and Build #417 separated bulkhead/flux-tube invariants
    assertTrue(
      "Open-stage flush-slot layout must be enabled across non-Comms screens",
      HubUnifiedLayoutPolicy.OPEN_STAGE_FLUSH_SLOT_ENABLED,
    )
    assertTrue(
      "Heavy opaque floating sub-bay card boxes must remain removed",
      HubUnifiedLayoutPolicy.HEAVY_OPAQUE_SUB_BAY_CARD_BOXES_REMOVED,
    )
    assertTrue(
      "Resonance Overwatch Leaderboards crown header must be enabled",
      HubUnifiedLayoutPolicy.RESONANCE_OVERWATCH_LEADERBOARD_HEADER_ENABLED,
    )
    assertTrue(
      "Resonance left stage open rows must be enabled",
      HubUnifiedLayoutPolicy.RESONANCE_LEFT_STAGE_OPEN_ROWS_ENABLED,
    )
    assertTrue(
      "Resonance right stage Conduit Track band must be enabled",
      HubUnifiedLayoutPolicy.RESONANCE_RIGHT_STAGE_TRACK_BAND_ENABLED,
    )
    assertTrue(
      "Subspace Comms must remain explicitly excluded from layout/button-lock changes",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 418 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 418,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG must preserve BUILD #1 history",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    // Verify separated HubBulkheadSkinAccentResolver (multi-tone split, never tints text) & HubRiftCoreFluxResolver (dark seams preserved)
    val bulkheadPalette = HubBulkheadSkinAccentResolver.resolveBulkheadPalette(shipId = 1, trimStyleId = 2, dynamicEnabled = true)
    val riftFluxPalette = HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(shipId = 1, dynamicEnabled = true)
    assertFalse("Bulkhead palette must never tint text colors", bulkheadPalette.tintsTextColors)
    assertFalse("Rift-Core flux palette must never tint text colors", riftFluxPalette.tintsTextColors)
    assertFalse(
      "Bulkhead palette must preserve multi-tone primary/secondary split",
      bulkheadPalette.primaryArmorHighlight == bulkheadPalette.secondaryBevelAccent,
    )
    assertTrue(
      "Overwatch flux-tube segments must leave dark metallic seam gaps (< 300deg total sweep)",
      HubDynamicHudAccentPolicy.FLUX_TUBE_ARC_SWEEPS_DEG.sum() in 180f..295f,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    // 2. Open Resonance from locked 5-bay bottom dock
    clickFirstTag("nexus_node_resonance")

    // Verify full-bleed cockpit shell, top-left Helm trigger, center < RIFT HUB / RESONANCE + LEADERBOARDS crown above ring,
    // Tab 1 DIRECTIVES (Conduit rank progress + directives + STANDINGS), Tab 2 CONDUIT TRACK, and Leaderboard Overwatch ring
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "nexus_scoop_window_identifier",
        "resonance_overwatch_leaderboard_header",
        "hub_unified_port_wing_stage",
        "sub_screen_two_tab_bar",
        "conduit_left_directives_bay",
        "conduit_open_leaderboards",
        "resonance_open_stage_rank_progress",
        "conduit_directive_card_0",
        "overwatch_resonance_leaderboard",
        "overwatch_lb_tab_global",
        "overwatch_lb_tab_ship",
        "overwatch_lb_tab_syndicates",
        "overwatch_leaderboard_close_button",
      ),
    )

    // Verify top-left Helm Systems trigger stays cleanly separated from STANDINGS and >= 48dp
    assertNoTagOverlap("nexus_node_helm_systems", "conduit_open_leaderboards")
    listOf(
      "nexus_node_helm_systems",
      "nexus_scoop_window_identifier",
      "sub_screen_tab_0",
      "sub_screen_tab_1",
      "conduit_open_leaderboards",
      "conduit_directive_card_0",
      "overwatch_lb_tab_global",
      "overwatch_lb_tab_ship",
      "overwatch_lb_tab_syndicates",
      "overwatch_leaderboard_close_button",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val heightDp = node.size.height / dens
      assertTrue("Resonance interactive control '$tag' must meet >= 48dp touch height (was ${heightDp}dp)", heightDp >= 47.5f)
    }

    // Verify LEADERBOARDS header text sits above the Overwatch leaderboard tabs
    val lbHeaderNode =
      composeTestRule.onAllNodesWithTag("resonance_overwatch_leaderboard_header", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .first()
    val lbGlobalTabNode =
      composeTestRule.onAllNodesWithTag("overwatch_lb_tab_global", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .first()
    assertTrue(
      "LEADERBOARDS crown header must sit above the Overwatch leaderboard tabs (headerY=${lbHeaderNode.positionInRoot.y}, tabY=${lbGlobalTabNode.positionInRoot.y})",
      lbHeaderNode.positionInRoot.y < lbGlobalTabNode.positionInRoot.y,
    )

    // Switch to Tab 2 CONDUIT TRACK to verify Conduit Track band, >= 48dp tier chips, and canonical tiers & Frame C milestone
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "conduit_rank_track_bay",
        "resonance_open_stage_track_band",
        "conduit_tier_drift_initiate",
        "conduit_tier_vanguard",
      ),
    )
    listOf("conduit_tier_drift_initiate", "conduit_tier_vanguard").forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val heightDp = node.size.height / dens
      assertTrue("Resonance track control '$tag' must meet >= 48dp touch height (was ${heightDp}dp)", heightDp >= 47.5f)
    }
    listOf("DRIFT INITIATE", "VANGUARD", "INTERCEPTOR", "PHANTOM", "RIFT COMMANDER", "APEX ARCHON", "FRAME C").forEach { label ->
      assertTrue(
        "Resonance open-stage Conduit Track must preserve tier/milestone '$label'",
        composeTestRule.onAllNodesWithText(label, substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
      )
    }
    clickFirstTag("sub_screen_tab_0")

    // Exercise Global Top / By Ship / Syndicates tabs, Close, and Standings reopen inside the Overwatch ring
    clickFirstTag("overwatch_lb_tab_ship")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_lb_ship_chip_1", "overwatch_leaderboard_close_button"))
    clickFirstTag("overwatch_lb_tab_syndicates")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_resonance_leaderboard", "overwatch_leaderboard_close_button"))
    clickFirstTag("overwatch_lb_tab_global")
    assertTrue(
      "Global Top leaderboard must render local pilot row",
      composeTestRule.onAllNodesWithText("TESTPILOT", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    clickFirstTag("overwatch_leaderboard_close_button")
    assertTrue(
      "Closing leaderboard must dismiss overwatch_resonance_leaderboard cleanly",
      composeTestRule.onAllNodesWithTag("overwatch_resonance_leaderboard", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    clickFirstTag("conduit_open_leaderboards")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_resonance_leaderboard", "overwatch_leaderboard_close_button"))
    assertNoBannedCopyOrEmojis()

    // 3. Verify top-left Helm trigger opens Helm Systems directly from Resonance
    clickFirstTag("nexus_node_helm_systems")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "helm_practice_guide_button",
        "helm_target_assist_toggle",
        "helm_dynamic_hud_accents_toggle",
      ),
    )

    // 4. Return to Hub and confirm Subspace Comms remains untouched
    activeNode = NexusCoreNode.SUBSPACE_COMMS
    settleUi()
    assertTrue(
      "Subspace Comms must remain excluded from Resonance leaderboard crown and open-stage wrappers",
      composeTestRule.onAllNodesWithTag("resonance_overwatch_leaderboard_header", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_starboard_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-xhdpi")
  fun activeRiftsOpenStage_preservesModesCustomBrowserCreateRiftAndBulkheadInvariants() {
    // 1. Verify Build #419 Active Rifts open-stage invariants, version lockstep, BUILD #1 history, and Subspace Comms exclusion
    assertTrue(
      "Active Rifts open-stage redesign must be enabled",
      HubUnifiedLayoutPolicy.ACTIVE_RIFTS_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Active Rifts boxed side-panel backgrounds must be removed",
      HubUnifiedLayoutPolicy.ACTIVE_RIFTS_BOXED_SIDE_PANELS_REMOVED,
    )
    assertTrue(
      "Active Rifts left stage Conduit & Ranked PvP open rows must be enabled",
      HubUnifiedLayoutPolicy.ACTIVE_RIFTS_LEFT_CONDUIT_AND_RANKED_OPEN_ROWS_ENABLED,
    )
    assertTrue(
      "Active Rifts right stage Custom Rifts open controls must be enabled",
      HubUnifiedLayoutPolicy.ACTIVE_RIFTS_RIGHT_CUSTOM_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Subspace Comms must remain explicitly excluded from layout/button-lock changes",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 419 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 419,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG must preserve BUILD #1 history",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    // Verify separated 2-tone bulkhead & Rift-Core flux palette invariants (never tints text)
    val bulkheadPalette = HubBulkheadSkinAccentResolver.resolveBulkheadPalette(shipId = 4, trimStyleId = 1, dynamicEnabled = true)
    val riftFluxPalette = HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(shipId = 4, dynamicEnabled = true)
    assertFalse("Bulkhead palette must never tint text colors", bulkheadPalette.tintsTextColors)
    assertFalse("Rift-Core flux palette must never tint text colors", riftFluxPalette.tintsTextColors)
    assertFalse(
      "Bulkhead palette must preserve multi-tone primary/secondary split",
      bulkheadPalette.primaryArmorHighlight == bulkheadPalette.secondaryBevelAccent,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val samplePublicRooms =
      listOf(
        CustomGameConfig(
          instanceId = "custom_open_stage_1",
          title = "VOID ARENA OPEN",
          hostCallsign = "VANGUARD_ALPHA",
          baseMode = RankedGameMode.SECTOR_CONVERGENCE,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 85,
          roomCode = "ABC123",
          privateRoom = false,
          hostUid = "other_pilot",
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "TESTPILOT",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 320,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            publicCustomGames = samplePublicRooms,
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    // 2. Open Active Rifts via top-right CONVERGENCE pocket -> ACTIVE RIFTS gate
    clickFirstTag("nexus_overwatch_terminal_readout")
    clickFirstTag("nexus_node_convergence_gate")

    // Verify full-bleed v5 cockpit shell, top-left Helm trigger, < RIFT HUB / ACTIVE RIFTS return scoop,
    // unclipped Overwatch ring, Tab 1 MODES (2x4 Ranked PvP Rifts), Tab 2 THE CONDUIT, and Tab 3 CUSTOM RIFTS
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "nexus_scoop_window_identifier",
        "nexus_overwatch_gesture_surface",
        "hub_unified_port_wing_stage",
        "sub_screen_two_tab_bar",
        "game_modes_left_ranked_bay",
        "active_rifts_open_stage_left_list",
        "game_mode_card_SECTOR_CONVERGENCE",
        "game_mode_card_FLUX_CORE",
        "game_mode_card_RIFT_SKIRMISH",
      ),
    )

    // Verify all canonical Ranked PvP Rifts tiles meet >= 48dp touch height
    listOf(
      "game_mode_card_SECTOR_CONVERGENCE",
      "game_mode_card_FLUX_CORE",
      "game_mode_card_RIFT_SKIRMISH",
      "game_mode_card_RIFT_CONTROL",
      "game_mode_card_STASIS_BREACH",
      "game_mode_card_SYNDICATE_WARS",
      "game_mode_card_FRACTURE",
    ).forEach { modeTag ->
      val nodes = composeTestRule.onAllNodesWithTag(modeTag, useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue("Active Rifts open left stage must render '$modeTag'", nodes.isNotEmpty())
      val node = nodes.first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val hDp = node.size.height / dens
      assertTrue("Active Rifts mode row '$modeTag' must meet >= 48dp touch height (was ${hDp}dp)", hDp >= 47.5f)
    }

    // Verify locked Tab 1..3 interactive controls meet >= 48dp touch target bounds
    listOf(
      "nexus_node_helm_systems",
      "nexus_scoop_window_identifier",
      "sub_screen_tab_0",
      "sub_screen_tab_1",
      "sub_screen_tab_2",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Active Rifts control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // 3. Switch to Tab 3 CUSTOM RIFTS, verify controls >= 48dp, enter room code, switch to CREATE RIFT and back to PUBLIC BROWSER
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "game_modes_right_custom_bay",
        "active_rifts_open_stage_right_content",
        "custom_right_tab_0",
        "custom_right_tab_1",
        "custom_join_code_input",
        "custom_btn_join_code",
        "custom_public_room_custom_open_stage_1",
      ),
    )
    listOf(
      "custom_right_tab_0",
      "custom_right_tab_1",
      "custom_btn_join_code",
      "custom_public_room_custom_open_stage_1",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Active Rifts custom control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }
    composeTestRule.onAllNodesWithTag("custom_join_code_input", useUnmergedTree = true).onFirst().performTextInput("ABC123")
    settleUi()
    clickFirstTag("custom_btn_join_code")

    clickFirstTag("custom_right_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "custom_toggle_privacy",
        "custom_room_title_input",
        "hub_custom_base_mode_SECTOR_CONVERGENCE",
      ),
    )
    runCatching {
      composeTestRule.onAllNodesWithTag("hub_btn_quick_create_custom", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    assertAllVisibleTagsInsideRoot(listOf("hub_btn_quick_create_custom"))
    val createBtnNode =
      composeTestRule.onAllNodesWithTag("hub_btn_quick_create_custom", useUnmergedTree = true).fetchSemanticsNodes().first()
    val createBtnDens = createBtnNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "CREATE RIFT launch button must meet >= 48dp height (was ${createBtnNode.size.height / createBtnDens}dp)",
      createBtnNode.size.height / createBtnDens >= 47.5f,
    )
    clickFirstTag("custom_right_tab_0")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "custom_join_code_input",
        "custom_btn_join_code",
        "custom_public_room_custom_open_stage_1",
      ),
    )

    // 4. Switch to Tab 2 THE CONDUIT (0/10 progress) & return to Active Rifts Modes via < ACTIVE RIFTS scoop
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("conduit_solo_track_right_bay", "conduit_mission_row_1"))
    assertTrue(
      "The Conduit progress counter (0/10) must be visible on dedicated Conduit tab",
      composeTestRule.onAllNodesWithText("0/10", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("game_modes_left_ranked_bay", "game_mode_card_SECTOR_CONVERGENCE"))

    // 5. Tap top-left Helm Systems directly from Active Rifts -> opens Helm Systems cleanly
    clickFirstTag("nexus_node_helm_systems")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "helm_practice_guide_button",
        "helm_target_assist_toggle",
        "helm_dynamic_hud_accents_toggle",
      ),
    )

    // 6. Confirm Subspace Comms remains completely untouched
    activeNode = NexusCoreNode.SUBSPACE_COMMS
    settleUi()
    assertTrue(
      "Subspace Comms must remain excluded from Active Rifts open-stage and perimeter frame wrappers",
      composeTestRule.onAllNodesWithTag("game_modes_left_ranked_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("game_modes_right_custom_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-xhdpi")
  fun pilotDossierOpenStage_preservesIdentityControlsTabsTelemetryAndBulkheadInvariants() {
    // 1. Verify Build #420 Pilot Dossier open-stage invariants, version lockstep, BUILD #1 history, and Subspace Comms exclusion
    assertTrue(
      "Pilot Dossier open-stage redesign must be enabled",
      HubUnifiedLayoutPolicy.PILOT_DOSSIER_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Pilot Dossier boxed side-panel backgrounds must be removed",
      HubUnifiedLayoutPolicy.PILOT_DOSSIER_BOXED_SIDE_PANELS_REMOVED,
    )
    assertTrue(
      "Pilot Dossier left identity open stage must be enabled",
      HubUnifiedLayoutPolicy.PILOT_DOSSIER_LEFT_IDENTITY_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Pilot Dossier right Career/Hulls/Telemetry open stage must be enabled",
      HubUnifiedLayoutPolicy.PILOT_DOSSIER_RIGHT_CAREER_HULLS_TELEMETRY_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Subspace Comms must remain explicitly excluded from layout/button-lock changes",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 420 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 420,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG latest build must be >= 420",
      RIFT_FULL_CHANGELOG.first().buildNumber >= 420,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG must preserve BUILD #1 history",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    // Verify separated 2-tone bulkhead & Rift-Core flux invariants (never tints text)
    val bulkheadPalette = HubBulkheadSkinAccentResolver.resolveBulkheadPalette(shipId = 1, trimStyleId = 2, dynamicEnabled = true)
    val riftFluxPalette = HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(shipId = 1, dynamicEnabled = true)
    assertFalse("Bulkhead palette must never tint text colors", bulkheadPalette.tintsTextColors)
    assertFalse("Rift-Core flux palette must never tint text colors", riftFluxPalette.tintsTextColors)
    assertFalse(
      "Bulkhead palette must preserve 2-tone primary/secondary split",
      bulkheadPalette.primaryArmorHighlight == bulkheadPalette.secondaryBevelAccent,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "480",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_ONE",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 480,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    // 2. Open Pilot Dossier from the top-left callsign bay
    clickFirstTag("nexus_top_callsign")

    // Verify full-bleed v5 cockpit shell, live top-left Helm trigger, < RIFT HUB / PILOT DOSSIER return scoop,
    // unclipped Overwatch ring, Tab 1 IDENTITY (identity, rank progress, Rename/Switch/Reset),
    // and Tab 2 CAREER (Career/Hulls/Telemetry tabs + Match Record + Survival Duration + Peak Sortie)
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "nexus_scoop_window_identifier",
        "nexus_overwatch_gesture_surface",
        "hub_unified_port_wing_stage",
        "sub_screen_two_tab_bar",
        "dossier_left_identity_bay",
        "pilot_dossier_open_stage_left_content",
        "dossier_conduit_tier_badge",
        "dossier_rank_progress_bar",
        "dossier_btn_rename_callsign",
        "dossier_btn_switch_account",
        "dossier_btn_reset_record",
      ),
    )

    // Verify identity & rank progress copy are preserved on Tab 1 IDENTITY
    assertTrue(
      "Pilot callsign must be visible on Pilot Dossier left stage",
      composeTestRule.onAllNodesWithText("VANGUARD_ONE", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    listOf(
      "nexus_node_helm_systems",
      "nexus_scoop_window_identifier",
      "sub_screen_tab_0",
      "sub_screen_tab_1",
      "dossier_btn_rename_callsign",
      "dossier_btn_switch_account",
      "dossier_btn_reset_record",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Pilot Dossier control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // Switch to Tab 2 CAREER to verify Career/Hulls/Telemetry tabs, Match Record, Survival Duration, and Peak Sortie
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "dossier_right_career_bay",
        "pilot_dossier_open_stage_right_content",
        "dossier_right_tab_0",
        "dossier_right_tab_1",
        "dossier_right_tab_2",
        "dossier_career_stats_grid",
      ),
    )
    assertTrue(
      "Match Record stats must be visible on Pilot Dossier Career tab",
      composeTestRule.onAllNodesWithText("MATCH RECORD", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )

    // Scroll Career stage to verify Ship Survival Duration and Peak Resonance Sortie & Executioner filters
    runCatching {
      composeTestRule.onAllNodesWithTag("dossier_peak_tab_pvp", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    assertAllVisibleTagsInsideRoot(
      listOf(
        "dossier_survival_summary_card",
        "dossier_peak_run_card",
        "dossier_peak_tab_all",
        "dossier_peak_tab_pvp",
      ),
    )

    listOf(
      "dossier_right_tab_0",
      "dossier_right_tab_1",
      "dossier_right_tab_2",
      "dossier_peak_tab_all",
      "dossier_peak_tab_pvp",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Pilot Dossier Career control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // Toggle Peak Resonance ALL-TIME / PVP filters cleanly
    clickFirstTag("dossier_peak_tab_pvp")
    assertTrue(
      "PvP Peak Resonance filter must remain active",
      composeTestRule.onAllNodesWithText("PvP Peak Resonance", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    clickFirstTag("dossier_peak_tab_all")

    // 3. Verify HULLS tab renders all 8 ships on open stage with >= 48dp rows
    clickFirstTag("dossier_right_tab_1")
    val perShipNodes =
      composeTestRule.onAllNodesWithTag("dossier_per_ship_mastery", useUnmergedTree = true).fetchSemanticsNodes()
    assertTrue("HULLS tab must render dossier_per_ship_mastery", perShipNodes.isNotEmpty())
    listOf(1, 4, 5, 6, 7, 8, 9, 10).forEach { shipId ->
      val rowNodes = composeTestRule.onAllNodesWithTag("dossier_ship_mastery_$shipId", useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue("HULLS tab must render hull row dossier_ship_mastery_$shipId", rowNodes.isNotEmpty())
      val node = rowNodes.first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val hDp = node.size.height / dens
      assertTrue("HULLS row $shipId must meet >= 48dp touch height (was ${hDp}dp)", hDp >= 47.5f)
    }

    // 4. Verify TELEMETRY tab renders Survival Sheet and HTML/CSV/JSON export controls >= 48dp
    clickFirstTag("dossier_right_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "dossier_btn_survival_sheet",
        "dossier_export_html",
        "dossier_export_csv",
        "dossier_export_json",
      ),
    )
    listOf("dossier_btn_survival_sheet", "dossier_export_html", "dossier_export_csv", "dossier_export_json").forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Telemetry control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // 5. Return to Tab 1 IDENTITY, verify Rename Callsign opens the Overwatch prompt and cancels cleanly, then return to Hub
    clickFirstTag("sub_screen_tab_0")
    clickFirstTag("dossier_btn_rename_callsign")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_callsign_rename_input", "overwatch_callsign_cancel_button"))
    clickFirstTag("overwatch_callsign_cancel_button")
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("hub_charged_ship_showcase", "nexus_top_callsign"))

    // 6. Confirm Subspace Comms remains completely untouched
    activeNode = NexusCoreNode.SUBSPACE_COMMS
    settleUi()
    assertTrue(
      "Subspace Comms must remain excluded from Pilot Dossier open-stage and perimeter frame wrappers",
      composeTestRule.onAllNodesWithTag("dossier_left_identity_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("dossier_right_career_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-xhdpi")
  fun helmSystemsOpenStage_preservesControlsAudioSystemPracticeTogglesPatchLogAndCodexInvariants() {
    // 1. Verify Build #421 Helm Systems open-stage invariants, version lockstep, BUILD #1 history, and Subspace Comms exclusion
    assertTrue(
      "Helm Systems open-stage redesign must be enabled",
      HubUnifiedLayoutPolicy.HELM_SYSTEMS_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Helm Systems boxed side-panel backgrounds must be removed",
      HubUnifiedLayoutPolicy.HELM_SYSTEMS_BOXED_SIDE_PANELS_REMOVED,
    )
    assertTrue(
      "Helm Systems left Controls/Audio/System open stage must be enabled",
      HubUnifiedLayoutPolicy.HELM_SYSTEMS_LEFT_CONTROLS_AUDIO_SYSTEM_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Helm Systems right Tactical Codex open stage must be enabled",
      HubUnifiedLayoutPolicy.HELM_SYSTEMS_RIGHT_TACTICAL_CODEX_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Subspace Comms must remain explicitly excluded from layout/button-lock changes",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 421 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 421,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG latest build must be >= 421",
      RIFT_FULL_CHANGELOG.first().buildNumber >= 421,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG must preserve BUILD #1 history",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    // Verify separated 2-tone bulkhead & Rift-Core flux invariants (never tints text)
    val bulkheadPalette = HubBulkheadSkinAccentResolver.resolveBulkheadPalette(shipId = 1, trimStyleId = 2, dynamicEnabled = true)
    val riftFluxPalette = HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(shipId = 1, dynamicEnabled = true)
    assertFalse("Bulkhead palette must never tint text colors", bulkheadPalette.tintsTextColors)
    assertFalse("Rift-Core flux palette must never tint text colors", riftFluxPalette.tintsTextColors)
    assertFalse(
      "Bulkhead palette must preserve 2-tone primary/secondary split",
      bulkheadPalette.primaryArmorHighlight == bulkheadPalette.secondaryBevelAccent,
    )

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val initialTargetAssist = RiftCalibrationState.targetAssistEnabled
    val initialDynamicHudAccents = HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled
    RiftCalibrationState.setTargetAssistEnabled(true, context)
    HubDynamicHudAccentPolicy.setEnabled(true, context)

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var changelogOpenedCount = 0

    try {
      composeTestRule.setContent {
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "INTERCEPTOR MK-I",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "480",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_ONE",
              syndicateTag = "NOVA",
              syndicateName = "SOLAR NOVA",
              activeShipId = 1,
              bestShipId = 1,
              riftShards = 999L,
              unreadCommsCount = 2,
              currentUserId = "pilot_1",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              onOpenChangelogModal = { changelogOpenedCount++ },
              liveResonance = 480,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = true,
              cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      // 2. Open Helm Systems from top-left Helm Systems trigger
      clickFirstTag("nexus_node_helm_systems")

      // Verify full-bleed v5 cockpit shell, live top-left Helm trigger, < RIFT HUB / HELM SYSTEMS return scoop,
      // unclipped Overwatch ring, Tab 1 SETTINGS (Controls/Audio/System + Toggles dock), Tab 2 CODEX, Tab 3 PATCH LOG + paired PRACTICE / GUIDE
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hub_cockpit_perimeter_frame",
          "nexus_node_helm_systems",
          "nexus_scoop_window_identifier",
          "nexus_overwatch_gesture_surface",
          "hub_unified_port_wing_stage",
          "sub_screen_two_tab_bar",
          "sub_screen_tab_0",
          "sub_screen_tab_1",
          "sub_screen_tab_2",
          "helm_left_systems_bay",
          "helm_open_stage_left_content",
          "helm_systems_tab_0",
          "helm_systems_tab_1",
          "helm_systems_tab_2",
          "helm_toggle_stick_mode",
          "helm_toggle_swap_controls",
          "helm_btn_reposition_hud",
          "helm_practice_guide_button",
          "helm_target_assist_toggle",
          "helm_dynamic_hud_accents_toggle",
        ),
      )

      // Verify all locked Helm Systems Tab 1 buttons, tabs, and toggles meet >= 48dp touch bounds
      listOf(
        "nexus_node_helm_systems",
        "nexus_scoop_window_identifier",
        "sub_screen_tab_0",
        "sub_screen_tab_1",
        "sub_screen_tab_2",
        "helm_systems_tab_0",
        "helm_systems_tab_1",
        "helm_systems_tab_2",
        "helm_toggle_stick_mode",
        "helm_toggle_swap_controls",
        "helm_btn_reposition_hud",
        "helm_practice_guide_button",
        "helm_target_assist_toggle",
        "helm_dynamic_hud_accents_toggle",
      ).forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        val wDp = node.size.width / dens
        val hDp = node.size.height / dens
        assertTrue("Helm Systems control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
      }

      // 3. Verify PATCH LOG tab opens inline stage without auto-opening modal, explicit FULL LOG opens modal, and toggles remain live & persisted
      clickFirstTag("sub_screen_tab_2")
      assertAllVisibleTagsInsideRoot(listOf("helm_patch_log_stage_bay", "helm_open_changelog"))
      assertEquals("PATCH LOG tab must not auto-open full changelog modal", 0, changelogOpenedCount)
      clickFirstTag("helm_open_changelog")
      assertEquals("Patch Log FULL LOG trigger must invoke onOpenChangelogModal", 1, changelogOpenedCount)
      clickFirstTag("sub_screen_tab_0")

      clickFirstTag("helm_target_assist_toggle")
      assertFalse("Target Assist toggle must persist OFF", RiftCalibrationState.targetAssistEnabled)
      clickFirstTag("helm_target_assist_toggle")
      assertTrue("Target Assist toggle must persist ON", RiftCalibrationState.targetAssistEnabled)

      clickFirstTag("helm_dynamic_hud_accents_toggle")
      assertFalse("Dynamic HUD Accents toggle must persist OFF", HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled)
      clickFirstTag("helm_dynamic_hud_accents_toggle")
      assertTrue("Dynamic HUD Accents toggle must persist ON", HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled)

      // 4. Verify AUDIO & SYSTEM tabs render cleanly on Tab 1 SETTINGS
      clickFirstTag("helm_systems_tab_1")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "helm_toggle_music",
          "helm_toggle_sfx",
        ),
      )
      assertTrue(
        "AUDIO tab must render scrollable procedural synth deck",
        composeTestRule.onAllNodesWithTag("helm_procedural_synth_deck", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
      )

      clickFirstTag("helm_systems_tab_2")
      assertAllVisibleTagsInsideRoot(listOf("helm_low_graphics_toggle", "helm_background_brightness_tile"))
      runCatching {
        composeTestRule.onAllNodesWithTag("helm_start_tutorial", useUnmergedTree = true).onFirst().performScrollTo()
      }
      settleUi()
      assertAllVisibleTagsInsideRoot(listOf("helm_start_tutorial"))

      // 5. Switch to Tab 2 CODEX and verify all 4 Tactical Codex tabs render cleanly with >= 48dp touch targets
      clickFirstTag("sub_screen_tab_1")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "helm_right_codex_bay",
          "helm_open_stage_right_codex_content",
          "helm_codex_tab_0",
          "helm_codex_tab_1",
          "helm_codex_tab_2",
          "helm_codex_tab_3",
          "codex_basics_card_0",
        ),
      )
      assertTrue(
        "Tactical Codex must expose exactly 4 tabs (BASICS, MODES, BUFFS, RIFTS)",
        composeTestRule.onAllNodesWithTag("helm_codex_tab_4", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      listOf("helm_codex_tab_0", "helm_codex_tab_1", "helm_codex_tab_2", "helm_codex_tab_3").forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        val wDp = node.size.width / dens
        val hDp = node.size.height / dens
        assertTrue("Helm Codex tab '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
      }
      clickFirstTag("helm_codex_tab_1")
      assertAllVisibleTagsInsideRoot(listOf("codex_modes_card_0"))
      clickFirstTag("helm_codex_tab_2")
      assertTrue(
        "Tactical Codex BUFFS tab must render supply crate cards",
        composeTestRule.onAllNodesWithTag("codex_buff_card_1", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
      )
      clickFirstTag("helm_codex_tab_3")
      assertTrue(
        "Tactical Codex RIFTS tab must render playfield rift cards",
        composeTestRule.onAllNodesWithTag("codex_rift_card_plasma_rift", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
      )

      // 6. Return cleanly to Rift Hub via < RIFT HUB / HELM SYSTEMS scoop
      clickFirstTag("nexus_scoop_window_identifier")
      assertAllVisibleTagsInsideRoot(listOf("hub_charged_ship_showcase", "nexus_top_callsign"))

      // 7. Confirm Subspace Comms remains completely untouched
      activeNode = NexusCoreNode.SUBSPACE_COMMS
      settleUi()
      assertTrue(
        "Subspace Comms must remain excluded from Helm Systems open-stage and perimeter frame wrappers",
        composeTestRule.onAllNodesWithTag("helm_left_systems_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("helm_right_codex_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftCalibrationState.setTargetAssistEnabled(initialTargetAssist, context)
      HubDynamicHudAccentPolicy.setEnabled(initialDynamicHudAccents, context)
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-xhdpi")
  fun syndicatesOpenStage_preservesStandingsSearchCitadelCrestJoinInviteRosterAndBulkheadInvariants() {
    // 1. Verify Build #422 Syndicates open-stage invariants, version lockstep, BUILD #1 history, and Subspace Comms exclusion
    assertTrue(
      "Syndicates open-stage redesign must be enabled",
      HubUnifiedLayoutPolicy.SYNDICATES_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Syndicates boxed side-panel backgrounds must be removed",
      HubUnifiedLayoutPolicy.SYNDICATES_BOXED_SIDE_PANELS_REMOVED,
    )
    assertTrue(
      "Syndicates left standings and directory open stage must be enabled",
      HubUnifiedLayoutPolicy.SYNDICATES_LEFT_STANDINGS_AND_DIRECTORY_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Syndicates right Citadel and roster open stage must be enabled",
      HubUnifiedLayoutPolicy.SYNDICATES_RIGHT_CITADEL_AND_ROSTER_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Subspace Comms must remain explicitly excluded from layout/button-lock changes",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 422 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 422,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG latest build must be >= 422",
      RIFT_FULL_CHANGELOG.first().buildNumber >= 422,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG must preserve BUILD #1 history",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    // Verify separated 2-tone bulkhead & Rift-Core flux invariants (never tints text)
    val bulkheadPalette = HubBulkheadSkinAccentResolver.resolveBulkheadPalette(shipId = 1, trimStyleId = 2, dynamicEnabled = true)
    val riftFluxPalette = HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(shipId = 1, dynamicEnabled = true)
    assertFalse("Bulkhead palette must never tint text colors", bulkheadPalette.tintsTextColors)
    assertFalse("Rift-Core flux palette must never tint text colors", riftFluxPalette.tintsTextColors)
    assertFalse(
      "Bulkhead palette must preserve 2-tone primary/secondary split",
      bulkheadPalette.primaryArmorHighlight == bulkheadPalette.secondaryBevelAccent,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleLeaderboard = buildSampleLeaderboard()
    val charteredSyndicates =
      listOf(
        SyndicateInfo(
          id = "syn_custom_apx",
          ownerId = "pilot_1",
          tag = "APX",
          name = "APEX HORIZON",
          motto = "Hold the Rift horizon.",
          memberCount = 5,
          combinedBounty = 4200L,
          isCustom = true,
        ),
        SyndicateInfo(
          id = "syn_custom_vlt",
          ownerId = "pilot_2",
          tag = "VLT",
          name = "VOLT VANGUARD",
          motto = "Strike first.",
          memberCount = 3,
          combinedBounty = 2150L,
          isCustom = true,
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var invitedPilotCallsign = ""

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "480",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_ONE",
            syndicateTag = "APX",
            syndicateName = "APEX HORIZON",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 2,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onInviteSyndicateGuest = { target -> invitedPilotCallsign = target },
            liveResonance = 480,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = charteredSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    // 2. Open Syndicates from the 5-bay bottom dock
    clickFirstTag("nexus_top_syn")

    // Verify full-bleed v5 cockpit shell, live top-left Helm trigger, < RIFT HUB / SYNDICATES return scoop,
    // unclipped Overwatch ring, Tab 1 STANDINGS (War Standings, search bar, chartered Syndicate rows),
    // and Tab 2 CITADEL (Citadel header, Leave, Customize Crest, Open Join, Invite by Callsign, Member Roster)
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "nexus_scoop_window_identifier",
        "nexus_overwatch_gesture_surface",
        "hub_unified_port_wing_stage",
        "sub_screen_two_tab_bar",
        "syndicate_left_directory_bay",
        "syndicates_open_stage_left_content",
        "syndicate_war_standings_pod",
        "syndicate_search_input",
        "syndicate_dir_APX",
        "syndicate_dir_VLT",
      ),
    )
    listOf(
      "nexus_node_helm_systems",
      "nexus_scoop_window_identifier",
      "sub_screen_tab_0",
      "sub_screen_tab_1",
      "syndicate_search_input",
      "syndicate_dir_APX",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Syndicates control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // 3. Exercise live search filter on Tab 1 STANDINGS
    composeTestRule.onAllNodesWithTag("syndicate_search_input", useUnmergedTree = true).onFirst().performTextInput("VLT")
    settleUi()
    assertTrue(
      "Search query 'VLT' must keep matching chartered Syndicate row visible",
      composeTestRule.onAllNodesWithTag("syndicate_dir_VLT", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    assertTrue(
      "Search query 'VLT' must filter out non-matching Syndicate rows",
      composeTestRule.onAllNodesWithTag("syndicate_dir_APX", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    // 4. Switch to Tab 2 CITADEL, verify Member Roster, >= 48dp controls, Open Join / Invite-Only, Invite Pilot, Crest & Leave
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "syndicate_right_citadel_bay",
        "syndicates_open_stage_right_content",
        "syndicate_btn_leave_header",
        "syndicate_btn_crest_builder",
        "syndicate_toggle_invite_only",
        "syndicate_invite_pilot_input",
        "syndicate_btn_send_invite",
      ),
    )
    runCatching {
      composeTestRule.onAllNodesWithTag("syndicate_member_VANGUARD_ONE", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    assertAllVisibleTagsInsideRoot(listOf("syndicate_member_VANGUARD_ONE"))

    runCatching {
      composeTestRule.onAllNodesWithTag("syndicate_btn_crest_builder", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()

    listOf(
      "syndicate_btn_leave_header",
      "syndicate_btn_crest_builder",
      "syndicate_toggle_invite_only",
      "syndicate_invite_pilot_input",
      "syndicate_btn_send_invite",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Syndicates Citadel control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    clickFirstTag("syndicate_toggle_invite_only")
    assertTrue(
      "Toggling Open Join must switch label to INVITE-ONLY",
      composeTestRule.onAllNodesWithText("INVITE-ONLY", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    clickFirstTag("syndicate_toggle_invite_only")
    assertTrue(
      "Toggling Invite-Only back must restore OPEN JOIN",
      composeTestRule.onAllNodesWithText("OPEN JOIN", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )

    composeTestRule.onAllNodesWithTag("syndicate_invite_pilot_input", useUnmergedTree = true).onFirst().performTextInput("NOVA_ACE")
    settleUi()
    clickFirstTag("syndicate_btn_send_invite")
    assertEquals("Invite button must dispatch clean target callsign", "NOVA_ACE", invitedPilotCallsign)

    // 5. Verify Customize Crest & Leave header triggers open Overwatch prompts cleanly, then return to Rift Hub
    clickFirstTag("syndicate_btn_crest_builder")
    assertTrue(
      "Customize Crest trigger must open Overwatch crest customizer",
      composeTestRule.onAllNodesWithText("CREST", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    clickFirstTag("syndicate_btn_leave_header")
    assertTrue(
      "Leave trigger must open Overwatch leave confirmation prompt",
      composeTestRule.onAllNodesWithText("LEAVE [APX]?", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )

    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("hub_charged_ship_showcase", "nexus_top_callsign"))

    // 6. Confirm Subspace Comms remains completely untouched
    activeNode = NexusCoreNode.SUBSPACE_COMMS
    settleUi()
    assertTrue(
      "Subspace Comms must remain excluded from Syndicates open-stage and perimeter frame wrappers",
      composeTestRule.onAllNodesWithTag("syndicate_left_directory_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("syndicate_right_citadel_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-xhdpi")
  fun squadronOpenStage_preservesLfgFiltersFriendVoiceRosterSlotsAndBulkheadInvariants() {
    // 1. Verify Build #423 Squadron open-stage invariants, version lockstep, BUILD #1 history, and Subspace Comms exclusion
    assertTrue(
      "Squadron open-stage redesign must be enabled",
      HubUnifiedLayoutPolicy.SQUADRON_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Squadron boxed side-panel backgrounds must be removed",
      HubUnifiedLayoutPolicy.SQUADRON_BOXED_SIDE_PANELS_REMOVED,
    )
    assertTrue(
      "Squadron left pilot list open stage must be enabled",
      HubUnifiedLayoutPolicy.SQUADRON_LEFT_PILOT_LIST_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Squadron right 5-slot formation open stage must be enabled",
      HubUnifiedLayoutPolicy.SQUADRON_RIGHT_FORMATION_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "Subspace Comms must remain explicitly excluded from layout/button-lock changes",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 423 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 423,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG latest build must be >= 423",
      RIFT_FULL_CHANGELOG.first().buildNumber >= 423,
    )
    assertTrue(
      "RIFT_FULL_CHANGELOG must preserve BUILD #1 history",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )

    // Verify separated 2-tone bulkhead & Rift-Core flux invariants (never tints text)
    val bulkheadPalette = HubBulkheadSkinAccentResolver.resolveBulkheadPalette(shipId = 1, trimStyleId = 2, dynamicEnabled = true)
    val riftFluxPalette = HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(shipId = 1, dynamicEnabled = true)
    assertFalse("Bulkhead palette must never tint text colors", bulkheadPalette.tintsTextColors)
    assertFalse("Rift-Core flux palette must never tint text colors", riftFluxPalette.tintsTextColors)
    assertFalse(
      "Bulkhead palette must preserve 2-tone primary/secondary split",
      bulkheadPalette.primaryArmorHighlight == bulkheadPalette.secondaryBevelAccent,
    )

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val initialVoiceEnabled = RiftCalibrationState.squadronVoiceEnabled
    RiftCalibrationState.squadronVoiceEnabled = true
    RiftCalibrationState.savePersistedLayout(context)

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var lfgBroadcastCount = 0
    var addedFriendCallsign = ""

    try {
      composeTestRule.setContent {
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "INTERCEPTOR MK-I",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "480",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_ONE",
              syndicateTag = "NOVA",
              syndicateName = "SOLAR NOVA",
              activeShipId = 1,
              bestShipId = 1,
              riftShards = 999L,
              unreadCommsCount = 2,
              currentUserId = "pilot_1",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              onPostStrikeWingInvite = { lfgBroadcastCount++ },
              onAddOnlinePilotFriend = { call -> addedFriendCallsign = call },
              liveResonance = 480,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = true,
              cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      // 2. Open Squadron from the 5-bay bottom dock
      clickFirstTag("nexus_top_wing")

      // Verify full-bleed v5 cockpit shell, live top-left Helm trigger, < RIFT HUB / SQUADRON return scoop,
      // unclipped Overwatch ring, Tab 1 FIND PILOTS (LFG Ping, filter/sort tabs, + Friend, online pilot list),
      // and Tab 2 FORMATION (5-Slot Formation, Roster >, pilot ship showcase, Squadron Avg, Voice toggle, Slots 1-5)
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hub_cockpit_perimeter_frame",
          "nexus_node_helm_systems",
          "nexus_scoop_window_identifier",
          "nexus_overwatch_gesture_surface",
          "hub_unified_port_wing_stage",
          "sub_screen_two_tab_bar",
          "squadron_left_pilot_list_bay",
          "squadron_open_stage_left_content",
          "squadron_btn_lfg",
          "squadron_filter_ALL",
          "squadron_filter_SYNDICATE",
          "squadron_filter_FRIENDS",
          "squadron_toggle_sort",
          "squadron_friend_search_input",
          "squadron_btn_add_friend",
        ),
      )

      // Verify all locked Squadron Tab 1 controls meet >= 48dp touch bounds
      listOf(
        "nexus_node_helm_systems",
        "nexus_scoop_window_identifier",
        "sub_screen_tab_0",
        "sub_screen_tab_1",
        "squadron_btn_lfg",
        "squadron_filter_ALL",
        "squadron_filter_SYNDICATE",
        "squadron_filter_FRIENDS",
        "squadron_toggle_sort",
        "squadron_friend_search_input",
        "squadron_btn_add_friend",
      ).forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        val wDp = node.size.width / dens
        val hDp = node.size.height / dens
        assertTrue("Squadron control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
      }

      // 3. Exercise LFG Ping, filter/sort tabs, + Friend input/action on Tab 1 FIND PILOTS
      clickFirstTag("squadron_btn_lfg")
      assertEquals("LFG Ping trigger must invoke onPostStrikeWingInvite", 1, lfgBroadcastCount)

      clickFirstTag("squadron_filter_SYNDICATE")
      clickFirstTag("squadron_filter_FRIENDS")
      clickFirstTag("squadron_filter_ALL")
      clickFirstTag("squadron_toggle_sort")

      composeTestRule.onAllNodesWithTag("squadron_friend_search_input", useUnmergedTree = true).onFirst().performTextInput("APEX_ACE")
      settleUi()
      clickFirstTag("squadron_btn_add_friend")
      assertEquals("+ Friend button must dispatch clean target callsign", "APEX_ACE", addedFriendCallsign)

      // 3b. Switch to Tab 2 FORMATION and verify Slots 1-5, >= 48dp controls, Voice toggle, Roster >, and Slot 2 click
      clickFirstTag("sub_screen_tab_1")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "squadron_right_formation_bay",
          "squadron_open_stage_right_content",
          "squadron_bay_open_full_roster",
          "squadron_playfield_ship_stage",
          "squadron_voice_toggle",
        ),
      )
      for (slotNum in 1..5) {
        assertTrue(
          "5-Slot Formation must render squadron_slot_card_$slotNum",
          composeTestRule.onAllNodesWithTag("squadron_slot_card_$slotNum", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
        )
      }
      listOf(
        "squadron_bay_open_full_roster",
        "squadron_voice_toggle",
        "squadron_slot_card_1",
      ).forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        val wDp = node.size.width / dens
        val hDp = node.size.height / dens
        assertTrue("Squadron formation control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
      }

      clickFirstTag("squadron_voice_toggle")
      assertFalse("Voice toggle must switch squadronVoiceEnabled OFF", RiftCalibrationState.squadronVoiceEnabled)
      clickFirstTag("squadron_voice_toggle")
      assertTrue("Voice toggle must switch squadronVoiceEnabled back ON", RiftCalibrationState.squadronVoiceEnabled)

      clickFirstTag("squadron_bay_open_full_roster")
      assertAllVisibleTagsInsideRoot(listOf("squadron_right_formation_bay"))

      // Scroll to verify open slot 2 is clickable on the open outer stage
      runCatching {
        composeTestRule.onAllNodesWithTag("squadron_slot_card_2", useUnmergedTree = true).onFirst().performScrollTo()
      }
      settleUi()
      clickFirstTag("squadron_slot_card_2")

      // 4. Return cleanly to Rift Hub via < RIFT HUB / SQUADRON scoop
      clickFirstTag("nexus_scoop_window_identifier")
      assertAllVisibleTagsInsideRoot(listOf("hub_charged_ship_showcase", "nexus_top_callsign"))

      // 5. Confirm Subspace Comms remains completely untouched
      activeNode = NexusCoreNode.SUBSPACE_COMMS
      settleUi()
      assertTrue(
        "Subspace Comms must remain excluded from Squadron open-stage and perimeter frame wrappers",
        composeTestRule.onAllNodesWithTag("squadron_left_pilot_list_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("squadron_right_formation_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftCalibrationState.squadronVoiceEnabled = initialVoiceEnabled
      RiftCalibrationState.savePersistedLayout(context)
    }
  }

  /**
   * Build #424 regression test: Hangar Deck Open-Stage Redesign.
   *
   * Verifies:
   * - Heavy opaque floating side-panel cards on Hangar Deck are removed so the 8-ship roster
   *   (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, Rift Frame), Compare Ships/Weapons bar,
   *   and Inspect link sit cleanly on the open left stage, while Cosmetics (Skins, Finish, Halos,
   *   Live Resonance & Shard counters, Equip actions) sit cleanly on the open right stage.
   * - The live charged ship preview, Tap for Live Duel, Primary/Secondary selectors, 5 stat tiles
   *   (Max Flux, Regen, Max Spd, Thrust, Turn), and bottom Charged button remain anchored cleanly
   *   inside/around the Overwatch ring without clipping.
   * - All existing buttons and return-to-Hub triggers stay locked with >= 48dp touch targets;
   *   Subspace Comms remains completely untouched; 2-tone bulkhead accents, Rift-Core flux tubes,
   *   neutral text invariants, and canonical RIFT terminology remain intact.
   */
  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun hangarDeckOpenStage_preserves8ShipsCompareWeaponsStatsChargedCosmeticsAndBulkheadInvariants() {
    // 1. Policy & version invariants for Build #424
    assertTrue("HANGAR_DECK_OPEN_STAGE_ENABLED must be true", HubUnifiedLayoutPolicy.HANGAR_DECK_OPEN_STAGE_ENABLED)
    assertTrue("HANGAR_DECK_BOXED_SIDE_PANELS_REMOVED must be true", HubUnifiedLayoutPolicy.HANGAR_DECK_BOXED_SIDE_PANELS_REMOVED)
    assertTrue(
      "HANGAR_DECK_LEFT_ROSTER_AND_COMPARE_OPEN_STAGE_ENABLED must be true",
      HubUnifiedLayoutPolicy.HANGAR_DECK_LEFT_ROSTER_AND_COMPARE_OPEN_STAGE_ENABLED,
    )
    assertTrue(
      "HANGAR_DECK_RIGHT_COSMETICS_OPEN_STAGE_ENABLED must be true",
      HubUnifiedLayoutPolicy.HANGAR_DECK_RIGHT_COSMETICS_OPEN_STAGE_ENABLED,
    )
    assertTrue("SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT must stay true", HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT)
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 424", CURRENT_RIFT_BUILD_VERSION >= 424)
    assertTrue("RIFT_FULL_CHANGELOG top entry must be >= 424", RIFT_FULL_CHANGELOG.first().buildNumber >= 424)
    assertTrue("RIFT_FULL_CHANGELOG must preserve BUILD #1 history", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })

    // Bulkhead & Rift-Core invariants stay active and never tint text
    val bulkheadPalette = HubBulkheadSkinAccentResolver.resolveBulkheadPalette(shipId = 1, trimStyleId = 2, dynamicEnabled = true)
    val riftFluxPalette = HubRiftCoreFluxResolver.resolveRiftCoreFluxPalette(shipId = 1, dynamicEnabled = true)
    assertFalse("Bulkhead palette must never tint text colors", bulkheadPalette.tintsTextColors)
    assertFalse("Rift-Core flux palette must never tint text colors", riftFluxPalette.tintsTextColors)
    assertFalse(
      "Bulkhead palette must preserve 2-tone primary/secondary split",
      bulkheadPalette.primaryArmorHighlight == bulkheadPalette.secondaryBevelAccent,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(1)

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "480",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_ONE",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = activeShipId,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 480,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    // 2. Open Hangar Deck from the 5-bay bottom dock
    clickFirstTag("nexus_node_hangar_deck")

    // Verify full-bleed v5 cockpit shell, live top-left Helm trigger, < RIFT HUB / HANGAR DECK return scoop,
    // unclipped Overwatch ring with live ship preview, Primary/Secondary selectors, 5 stat tiles, Charged button,
    // Tab 1 SHIPS (8-ship roster + Compare Ships/Weapons bar + Inspect), and Tab 2 COSMETICS
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "nexus_scoop_window_identifier",
        "hangar_top_active_rifts_btn",
        "nexus_overwatch_gesture_surface",
        "hub_unified_port_wing_stage",
        "sub_screen_two_tab_bar",
        "hangar_left_roster_bay",
        "hangar_open_stage_left_content",
        "hangar_hero_charged_ship_card",
        "sub_screen_tab_2",
        "overwatch_preview_toggle_closeup",
        "overwatch_ship_primary_socket",
        "overwatch_ship_secondary_socket",
        "hangar_stat_btn_max_flux",
        "hangar_stat_btn_regen",
        "hangar_stat_btn_max_spd",
        "hangar_stat_btn_thrust",
        "hangar_stat_btn_turn",
        "overwatch_ship_charge_button",
      ),
    )

    // Verify all 8 cosmic hulls (1, 4, 5, 6, 7, 8, 9, 10) render inside Tab 1 SHIPS
    listOf(1, 4, 5, 6, 7, 8, 9, 10).forEach { shipId ->
      val tag = "hangar_bay_ship_$shipId"
      val nodes = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue("Hangar open left stage must render ship tile '$tag'", nodes.isNotEmpty())
      val node = nodes.first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Hangar ship tile '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // Verify locked Hangar Tab 1 controls, Compare bar, Overwatch weapon/stat/Charged controls,
    // and return triggers meet >= 48dp touch bounds
    listOf(
      "nexus_node_helm_systems",
      "nexus_scoop_window_identifier",
      "sub_screen_tab_0",
      "sub_screen_tab_1",
      "hangar_top_active_rifts_btn",
      "hangar_hero_charged_ship_card",
      "sub_screen_tab_2",
      "overwatch_preview_toggle_closeup",
      "overwatch_ship_primary_socket",
      "overwatch_ship_secondary_socket",
      "hangar_stat_btn_max_flux",
      "hangar_stat_btn_regen",
      "hangar_stat_btn_max_spd",
      "hangar_stat_btn_thrust",
      "hangar_stat_btn_turn",
      "overwatch_ship_charge_button",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Hangar Deck control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // 3. Exercise ship selection and Charge action on Tab 1 SHIPS
    runCatching {
      composeTestRule.onAllNodesWithTag("hangar_bay_ship_8", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    clickFirstTag("hangar_bay_ship_8")
    clickFirstTag("overwatch_ship_charge_button")
    assertEquals("Charging selected Manta hull must update activeShipId to 8", 8, activeShipId)

    // Switch to Tab 2 COSMETICS and verify Skins/Finish/Halos tabs >= 48dp and Standard Issue items/actions
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "rift_frame_right_cosmetics_bay",
        "hangar_open_stage_right_cosmetics_content",
        "hangar_cosmetic_tab_skins",
        "hangar_cosmetic_tab_finish",
        "hangar_cosmetic_tab_halos",
      ),
    )
    listOf("hangar_cosmetic_tab_skins", "hangar_cosmetic_tab_finish", "hangar_cosmetic_tab_halos").forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Hangar Cosmetics tab '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }
    assertTrue(
      "Tab 2 Cosmetics bay must render Standard Issue hull trim item",
      composeTestRule.onAllNodesWithTag("hangar_cosmetic_item_hull_trim_0", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    assertTrue(
      "Tab 2 Cosmetics bay must render Standard Issue hull trim action button",
      composeTestRule.onAllNodesWithTag("hangar_cosmetic_action_hull_trim_0", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )

    clickFirstTag("hangar_cosmetic_tab_finish")
    clickFirstTag("hangar_cosmetic_tab_halos")
    clickFirstTag("hangar_cosmetic_tab_skins")

    // Switch to Tab 3 COMPARE main-stage selection -> pick 2 ships -> Overwatch ShipCompare -> return to Hangar Deck
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("hangar_compare_stage_bay", "overwatch_compare_launch_btn"))
    clickFirstTag("overwatch_compare_pick_ship_1", scrollFirst = true)
    clickFirstTag("overwatch_compare_pick_ship_5", scrollFirst = true)
    assertAllVisibleTagsInsideRoot(listOf("overwatch_ship_compare", "overwatch_bottom_scoop_done_btn"))
    // Return from Overwatch ShipCompare to Hangar ShipInspect, then back to Rift Hub via < RIFT HUB / HANGAR DECK scoop
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_ship_charge_button", "sub_screen_tab_2"))

    // 4. Return cleanly to Rift Hub via < RIFT HUB / HANGAR DECK scoop
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(listOf("hub_charged_ship_showcase", "nexus_top_callsign"))

    // 5. Confirm Subspace Comms remains completely untouched
    activeNode = NexusCoreNode.SUBSPACE_COMMS
    settleUi()
    assertTrue(
      "Subspace Comms must remain excluded from Hangar Deck open-stage and perimeter frame wrappers",
      composeTestRule.onAllNodesWithTag("hangar_left_roster_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("rift_frame_right_cosmetics_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun lockedHubChromeRightRingOverwatchAnd3ZoneStageAllNonCommsScreens_build425() {
    // 1. Verify Build #425 version, changelog history, and locked-chrome / 3-zone policy flags
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 425", CURRENT_RIFT_BUILD_VERSION >= 425)
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue(
      "Build #1 origin history must remain intact in RIFT_FULL_CHANGELOG",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 },
    )
    assertTrue("Global Hub chrome lock must be enabled", HubUnifiedLayoutPolicy.LOCKED_GLOBAL_HUB_CHROME_ENABLED)
    assertTrue("Centered sub-bay circle overlay must be removed", HubUnifiedLayoutPolicy.CENTERED_SUB_BAY_CIRCLE_REMOVED)
    assertTrue("Right-ring Overwatch 3-zone stage must be enabled", HubUnifiedLayoutPolicy.RIGHT_RING_OVERWATCH_3_ZONE_ENABLED)
    assertTrue(
      "Dynamic top-right Overwatch header must be enabled",
      HubUnifiedLayoutPolicy.DYNAMIC_TOP_RIGHT_OVERWATCH_HEADER_ENABLED,
    )
    assertTrue(
      "Resonance transparent quest cards on left stage must be enabled",
      HubUnifiedLayoutPolicy.RESONANCE_TRANSPARENT_QUEST_CARDS_LEFT_STAGE_ENABLED,
    )
    assertTrue(
      "Resonance progression flowchart on middle stage must be enabled",
      HubUnifiedLayoutPolicy.RESONANCE_PROGRESSION_FLOWCHART_MIDDLE_STAGE_ENABLED,
    )
    assertTrue(
      "Subspace Comms must remain excluded from unified Hub layout",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(1)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1650",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_425",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = activeShipId,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 1650,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootBounds = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
    val tolPx = 6f * capturedDensity

    fun assertMinTouchTargets(tags: List<String>, fallbackDensity: Float) {
      tags.forEach { tag ->
        val nodes = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("Expected interactive node '$tag' to exist for touch-target check", nodes.isNotEmpty())
        val node = nodes.first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(fallbackDensity.coerceAtLeast(0.5f))
        val wDp = node.size.width / dens
        val hDp = node.size.height / dens
        assertTrue(
          "Interactive control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)",
          wDp >= 47.5f && hDp >= 47.5f,
        )
      }
    }

    fun readTagText(tag: String): String {
      val nodes = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
      if (nodes.isEmpty()) return ""
      val cfg = nodes.first().config
      return if (SemanticsProperties.Text in cfg) {
        cfg[SemanticsProperties.Text].joinToString(" ") { it.text }
      } else {
        ""
      }
    }

    fun assertLockedHubChromeAnd3ZoneStage(screenLabel: String, expectedRightTitle: String) {
      // Locked global Hub chrome always visible, uncovered, and >= 48dp
      assertAllVisibleTagsInsideRoot(
        listOf(
          "nexus_node_helm_systems",
          "nexus_top_callsign",
          "nexus_scoop_window_identifier",
          "nexus_overwatch_terminal_readout",
          "hub_overwatch_portal_ring",
          "hub_unified_port_wing_stage",
          "sub_screen_two_tab_bar",
        ) + HUB_BOTTOM_DOCK_TAGS,
      )
      assertMinTouchTargets(
        listOf(
          "nexus_node_helm_systems",
          "nexus_top_callsign",
          "nexus_scoop_window_identifier",
          "nexus_overwatch_terminal_readout",
          "sub_screen_tab_0",
          "sub_screen_tab_1",
        ) + HUB_BOTTOM_DOCK_TAGS,
        capturedDensity,
      )

      // Top-left pilot callsign bay must remain intact (never overwritten)
      val callsignText = readTagText("hub_top_callsign_text")
      assertTrue(
        "$screenLabel must keep pilot callsign intact in top-left bay (got '$callsignText')",
        callsignText.contains("VANGUARD_425", ignoreCase = true),
      )

      // Top-right bay title must dynamically label the active Overwatch ring content
      val rightTitleText = readTagText("hub_top_rift_name_text")
      assertEquals(
        "$screenLabel top-right Overwatch bay title must match",
        expectedRightTitle,
        rightTitleText,
      )

      // Zero centered circular overlay: Overwatch ring sits strictly on the right, between top rail and bottom dock
      val ringBounds =
        composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true)
          .fetchSemanticsNodes().first().boundsInRoot
      val topBarBounds =
        composeTestRule.onAllNodesWithTag("hub_unified_top_plate_container", useUnmergedTree = true)
          .fetchSemanticsNodes().first().boundsInRoot
      val bottomDockBounds =
        composeTestRule.onAllNodesWithTag("nexus_node_resonance", useUnmergedTree = true)
          .fetchSemanticsNodes().first().boundsInRoot
      val leftStageBounds =
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true)
          .fetchSemanticsNodes().first().boundsInRoot

      val ringCenterX = (ringBounds.left + ringBounds.right) * 0.5f
      assertTrue(
        "$screenLabel Overwatch ring must sit on the right side (not dead-center): centerX=$ringCenterX rootW=${rootBounds.width}",
        ringCenterX > rootBounds.width * 0.58f,
      )
      assertTrue(
        "$screenLabel Overwatch ring must stay below top header bar (ringTop=${ringBounds.top}, topBarBottom=${topBarBounds.bottom})",
        ringBounds.top >= topBarBounds.bottom - tolPx,
      )
      assertTrue(
        "$screenLabel Overwatch ring must stay above bottom 5-bay dock (ringBottom=${ringBounds.bottom}, dockTop=${bottomDockBounds.top})",
        ringBounds.bottom <= bottomDockBounds.top + tolPx,
      )
      assertTrue(
        "$screenLabel full-width 2-tab left stage must NEVER overlap the right-side Overwatch ring (stageRight=${leftStageBounds.right}, ringLeft=${ringBounds.left})",
        leftStageBounds.right <= ringBounds.left + tolPx,
      )
      assertNoBannedCopyOrEmojis()
    }

    // 2. Resonance: Tab 1 Directives | Tab 2 Conduit Track | Leaderboards inside right Overwatch ring
    clickFirstTag("nexus_node_resonance")
    assertLockedHubChromeAnd3ZoneStage("Resonance", "LEADERBOARDS")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "resonance_overwatch_leaderboard_header",
        "conduit_directive_card_0",
        "conduit_directive_card_1",
        "conduit_directive_card_2",
        "overwatch_resonance_leaderboard",
      ),
    )
    assertMinTouchTargets(listOf("resonance_overwatch_leaderboard_header", "conduit_open_leaderboards"), capturedDensity)
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("resonance_progression_flowchart", "overwatch_resonance_leaderboard"))

    // 3. Hangar Deck: Tab 1 SHIPS | Tab 2 COSMETICS | Live hull + 5 stat tiles + Charge inside right Overwatch ring
    clickFirstTag("nexus_node_hangar_deck")
    assertLockedHubChromeAnd3ZoneStage("Hangar Deck", "HANGAR DECK")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hangar_top_active_rifts_btn",
        "hangar_left_roster_bay",
        "hangar_stat_btn_max_flux",
        "hangar_stat_btn_regen",
        "hangar_stat_btn_max_spd",
        "hangar_stat_btn_thrust",
        "hangar_stat_btn_turn",
        "overwatch_ship_charge_button",
      ),
    )
    assertMinTouchTargets(
      listOf(
        "hangar_top_active_rifts_btn",
        "hangar_stat_btn_max_flux",
        "hangar_stat_btn_thrust",
        "hangar_stat_btn_turn",
        "overwatch_ship_charge_button",
      ),
      capturedDensity,
    )
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("rift_frame_right_cosmetics_bay", "overwatch_ship_charge_button"))

    // 4. Squadron: Tab 1 FIND PILOTS | Tab 2 FORMATION | Squadron status inside right Overwatch ring
    clickFirstTag("nexus_top_wing")
    assertLockedHubChromeAnd3ZoneStage("Squadron", "SQUADRON")
    assertAllVisibleTagsInsideRoot(listOf("squadron_left_pilot_list_bay", "overwatch_sub_bay_ring_summary"))
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("squadron_right_formation_bay", "overwatch_sub_bay_ring_summary"))

    // 5. Syndicates: Tab 1 STANDINGS | Tab 2 CITADEL | Syndicate status inside right Overwatch ring
    clickFirstTag("nexus_top_syn")
    assertLockedHubChromeAnd3ZoneStage("Syndicates", "SYNDICATES")
    assertAllVisibleTagsInsideRoot(listOf("syndicate_left_directory_bay", "overwatch_sub_bay_ring_summary"))
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("syndicate_right_citadel_bay", "overwatch_sub_bay_ring_summary"))

    // 6. Pilot Dossier: Tab 1 IDENTITY | Tab 2 CAREER | Pilot record inside right Overwatch ring
    clickFirstTag("nexus_top_callsign")
    assertLockedHubChromeAnd3ZoneStage("Pilot Dossier", "PILOT DOSSIER")
    assertAllVisibleTagsInsideRoot(listOf("dossier_left_identity_bay", "overwatch_sub_bay_ring_summary"))
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("dossier_right_career_bay", "overwatch_sub_bay_ring_summary"))

    // 7. Helm Systems: Tab 1 SETTINGS | Tab 2 CODEX | Right Overwatch ring live
    clickFirstTag("nexus_node_helm_systems")
    assertLockedHubChromeAnd3ZoneStage("Helm Systems", "HELM SYSTEMS")
    assertAllVisibleTagsInsideRoot(listOf("helm_practice_guide_button", "helm_target_assist_toggle"))

    // 8. Active Rifts: Return to Hub via top-center RIFT HUB, then enter Active Rifts
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(HUB_MAIN_CORE_TAGS)
    clickFirstTag("nexus_scoop_window_identifier")
    assertLockedHubChromeAnd3ZoneStage("Active Rifts", "ACTIVE RIFTS")
    assertAllVisibleTagsInsideRoot(listOf("active_rifts_open_stage_left_list"))
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("conduit_solo_track_right_bay"))
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("active_rifts_open_stage_right_content"))

    // 9. Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and excluded from 3-zone Hub chrome wrappers",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun flatNonCommsTextCenteredMainDockAndHangarDeckCleanup_build426() {
    // 1. Version lockstep, Build #1 history, and Build #426 flat-text / dock-centering / Hangar-cleanup policy invariants
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 426", CURRENT_RIFT_BUILD_VERSION >= 426)
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Build #1 history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("Flat upright non-Comms text policy must be enabled", HubUnifiedLayoutPolicy.FLAT_UPRIGHT_NON_COMMS_TEXT_ENABLED)
    assertEquals("Wing perspective tilt must be strictly 0 degrees", 0f, HubUnifiedLayoutPolicy.HUB_WING_PERSPECTIVE_TILT_DEG, 0.001f)
    assertTrue("Main dock exact bay centering must be enabled", HubUnifiedLayoutPolicy.MAIN_DOCK_EXACT_BAY_CENTERING_ENABLED)
    assertTrue("Hangar Deck clean 3-zone clearance must be enabled", HubUnifiedLayoutPolicy.HANGAR_DECK_CLEAN_3_ZONE_CLEARANCE_ENABLED)
    assertTrue("Subspace Comms must remain excluded", HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT)

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(1)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_426",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = activeShipId,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val rootX0 = rootNode.positionInRoot.x
    val rootY0 = rootNode.positionInRoot.y
    val rootW = rootNode.size.width.toFloat().coerceAtLeast(1f)
    val rootH = rootNode.size.height.toFloat().coerceAtLeast(1f)
    val tolPx = 3f * capturedDensity

    // 2. Verify all 5 bottom dock bays & labels/subtitles are centered cleanly inside their physical bays on main screen
    HUB_BOTTOM_DOCK_TAGS.forEachIndexed { idx, dockTag ->
      val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val titleNode = composeTestRule.onAllNodesWithTag("${dockTag}_title", useUnmergedTree = true).fetchSemanticsNodes().first()
      val subtitleRowNode = composeTestRule.onAllNodesWithTag("${dockTag}_subtitle_row", useUnmergedTree = true).fetchSemanticsNodes().first()
      val stackNode = composeTestRule.onAllNodesWithTag("${dockTag}_content_stack", useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = bayNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
      val bayWDp = bayNode.size.width / dens
      val bayHDp = bayNode.size.height / dens
      assertTrue("Bottom dock bay '$dockTag' must be >= 48dp (was ${bayWDp}x${bayHDp}dp)", bayWDp >= 47.5f && bayHDp >= 47.5f)

      val bayCenterX = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
      val bayCenterY = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
      val expectedBayX = rootX0 + rootW * HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS[idx]
      val expectedBayY = rootY0 + rootH * HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC
      assertTrue(
        "Main dock bay '$dockTag' X center delta must be <= 2.5dp (was ${abs(bayCenterX - expectedBayX) / dens}dp)",
        abs(bayCenterX - expectedBayX) <= 2.5f * dens,
      )
      assertTrue(
        "Main dock bay '$dockTag' Y center delta must be <= 2.5dp (was ${abs(bayCenterY - expectedBayY) / dens}dp)",
        abs(bayCenterY - expectedBayY) <= 2.5f * dens,
      )
      val titleCenterX = titleNode.positionInRoot.x + titleNode.size.width * 0.5f
      val subtitleRowCenterX = subtitleRowNode.positionInRoot.x + subtitleRowNode.size.width * 0.5f
      val stackCenterY = stackNode.positionInRoot.y + stackNode.size.height * 0.5f
      assertTrue(
        "Main dock title '$dockTag' must center horizontally (delta=${abs(titleCenterX - bayCenterX) / dens}dp)",
        abs(titleCenterX - bayCenterX) <= 2.5f * dens,
      )
      assertTrue(
        "Main dock subtitle row '$dockTag' must center horizontally (delta=${abs(subtitleRowCenterX - bayCenterX) / dens}dp)",
        abs(subtitleRowCenterX - bayCenterX) <= 2.5f * dens,
      )
      assertTrue(
        "Main dock content stack '$dockTag' must center vertically (delta=${abs(stackCenterY - bayCenterY) / dens}dp)",
        abs(stackCenterY - bayCenterY) <= 2.5f * dens,
      )
    }

    // 3. Verify Hangar Deck decluttered full-stage 2-tab clearance & unclipped Overwatch lens controls (weapons, 5 stats, Charged)
    clickFirstTag("nexus_node_hangar_deck")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "sub_screen_two_tab_bar",
        "hangar_left_roster_bay",
        "hangar_hero_charged_ship_card",
        "sub_screen_tab_2",
        "hub_overwatch_portal_ring",
        "overwatch_preview_toggle_closeup",
        "overwatch_ship_primary_socket",
        "overwatch_ship_secondary_socket",
        "hangar_stat_btn_max_flux",
        "hangar_stat_btn_regen",
        "hangar_stat_btn_max_spd",
        "hangar_stat_btn_thrust",
        "hangar_stat_btn_turn",
        "overwatch_ship_charge_button",
      ),
    )

    val leftRosterBounds = composeTestRule.onAllNodesWithTag("hangar_left_roster_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val overwatchRingBounds = composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "Hangar full-stage 8-ship roster must stay strictly left of right-side Overwatch lens with clearance (leftR=${leftRosterBounds.right}, ringL=${overwatchRingBounds.left})",
      leftRosterBounds.right <= overwatchRingBounds.left - 4f * capturedDensity,
    )

    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "rift_frame_right_cosmetics_bay",
        "hangar_cosmetic_tab_skins",
        "hangar_cosmetic_tab_finish",
        "hangar_cosmetic_tab_halos",
        "hangar_cosmetic_action_hull_trim_0",
      ),
    )
    val cosmeticsStageBounds = composeTestRule.onAllNodesWithTag("rift_frame_right_cosmetics_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "Hangar full-stage Cosmetics view must stay strictly left of right-side Overwatch lens with clearance (cosR=${cosmeticsStageBounds.right}, ringL=${overwatchRingBounds.left})",
      cosmeticsStageBounds.right <= overwatchRingBounds.left - 4f * capturedDensity,
    )

    // Verify weapon sockets, 5 stat tiles, and Charged button sit cleanly inside the Overwatch lens with zero vertical collisions and >= 48dp touch bounds
    val primaryBounds = composeTestRule.onAllNodesWithTag("overwatch_ship_primary_socket", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val secondaryBounds = composeTestRule.onAllNodesWithTag("overwatch_ship_secondary_socket", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val statFluxBounds = composeTestRule.onAllNodesWithTag("hangar_stat_btn_max_flux", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val statThrustBounds = composeTestRule.onAllNodesWithTag("hangar_stat_btn_thrust", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val chargeBounds = composeTestRule.onAllNodesWithTag("overwatch_ship_charge_button", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

    listOf(
      "overwatch_ship_primary_socket" to primaryBounds,
      "overwatch_ship_secondary_socket" to secondaryBounds,
      "hangar_stat_btn_max_flux" to statFluxBounds,
      "hangar_stat_btn_thrust" to statThrustBounds,
      "overwatch_ship_charge_button" to chargeBounds,
    ).forEach { (tag, rect) ->
      assertTrue(
        "Hangar Overwatch control '$tag' must stay clipped cleanly inside Overwatch lens (rect=$rect, ring=$overwatchRingBounds)",
        rect.left >= overwatchRingBounds.left - tolPx &&
          rect.right <= overwatchRingBounds.right + tolPx &&
          rect.top >= overwatchRingBounds.top - tolPx &&
          rect.bottom <= overwatchRingBounds.bottom + tolPx,
      )
      val wDp = rect.width / capturedDensity
      val hDp = rect.height / capturedDensity
      assertTrue("Hangar Overwatch control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }
    assertTrue("Weapon sockets must sit cleanly above top stat row", primaryBounds.bottom <= statFluxBounds.top + tolPx)
    assertTrue("Top stat row must sit cleanly above bottom stat row", statFluxBounds.bottom <= statThrustBounds.top + tolPx)
    assertTrue("Bottom stat row must sit cleanly above Charged button", statThrustBounds.bottom <= chargeBounds.top + tolPx)

    // 4. Verify Helm Systems preserves Practice/Guide + Target Assist + Dynamic HUD Accents toggles >= 48dp
    clickFirstTag("nexus_node_helm_systems")
    val helmDockTags =
      listOf(
        "helm_practice_guide_button",
        "helm_target_assist_toggle",
        "helm_dynamic_hud_accents_toggle",
      )
    assertAllVisibleTagsInsideRoot(helmDockTags)
    helmDockTags.forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Helm dock control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // 5. Verify Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and excluded from non-Comms cockpit wrappers",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hangar_left_roster_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun globalButtonAndTextAlignmentPass_build427() {
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 427", CURRENT_RIFT_BUILD_VERSION >= 427)
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Build #1 must remain intact in RIFT_FULL_CHANGELOG", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(
      "Build #427 global alignment policy flags must all be active",
      HubUnifiedLayoutPolicy.GLOBAL_BUTTON_TEXT_ALIGNMENT_PASS_ENABLED &&
        HubUnifiedLayoutPolicy.TOP_RAIL_DEAD_CENTER_ALIGNMENT_ENABLED &&
        HubUnifiedLayoutPolicy.HANGAR_COSMETICS_FLUSH_EQUIP_ROW_ENABLED &&
        HubUnifiedLayoutPolicy.OVERWATCH_SHIP_TITLE_WEAPON_CHARGE_CLEARANCE_ENABLED,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(1)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_427",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = activeShipId,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 3,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val rootBounds = rootNode.boundsInRoot
    val tolPx = 3f * capturedDensity

    fun assertTopRailCentered(screenLabel: String) {
      val topPairs =
        listOf(
          Triple("nexus_top_callsign", "hub_top_callsign_text", "hub_top_callsign_subtitle_text"),
          Triple("nexus_scoop_window_identifier", "hub_top_header_title_text", "hub_top_header_version_text"),
          Triple("nexus_overwatch_terminal_readout", "hub_top_rift_name_text", "nexus_overwatch_telemetry_row"),
        )
      topPairs.forEach { (bayTag, titleTag, subTag) ->
        val bayNode = composeTestRule.onAllNodesWithTag(bayTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val titleNode = composeTestRule.onAllNodesWithTag(titleTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val subNode = composeTestRule.onAllNodesWithTag(subTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = bayNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
        val bayBounds = bayNode.boundsInRoot
        val titleBounds = titleNode.boundsInRoot
        val subBounds = subNode.boundsInRoot
        assertTrue(
          "$screenLabel top rail bay '$bayTag' must meet >= 48dp touch height (was ${bayBounds.height / dens}dp)",
          bayBounds.height / dens >= 47.5f,
        )
        val bayCenterX = (bayBounds.left + bayBounds.right) * 0.5f
        val titleCenterX = (titleBounds.left + titleBounds.right) * 0.5f
        val subCenterX = (subBounds.left + subBounds.right) * 0.5f
        assertTrue(
          "$screenLabel top rail '$titleTag' must center horizontally in '$bayTag' (delta=${abs(titleCenterX - bayCenterX) / dens}dp)",
          abs(titleCenterX - bayCenterX) <= 2.5f * dens,
        )
        assertTrue(
          "$screenLabel top rail '$subTag' must center horizontally in '$bayTag' (delta=${abs(subCenterX - bayCenterX) / dens}dp)",
          abs(subCenterX - bayCenterX) <= 2.5f * dens,
        )
        assertTrue(
          "$screenLabel top rail texts must stay unclipped inside '$bayTag' bounds",
          titleBounds.left >= bayBounds.left - tolPx &&
            titleBounds.right <= bayBounds.right + tolPx &&
            subBounds.left >= bayBounds.left - tolPx &&
            subBounds.right <= bayBounds.right + tolPx,
        )
      }
    }

    fun assertBottomDockCentered(screenLabel: String) {
      val bayAnchors = HubPerimeterBayAnchors.BOTTOM_BAY_MID_X_FRACS
      HUB_BOTTOM_DOCK_TAGS.forEachIndexed { idx, dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val titleNode = composeTestRule.onAllNodesWithTag("${dockTag}_title", useUnmergedTree = true).fetchSemanticsNodes().first()
        val subRowNode = composeTestRule.onAllNodesWithTag("${dockTag}_subtitle_row", useUnmergedTree = true).fetchSemanticsNodes().first()
        val stackNode = composeTestRule.onAllNodesWithTag("${dockTag}_content_stack", useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = bayNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
        val bayCenterX = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val bayCenterY = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val expectedX = rootBounds.left + rootBounds.width * bayAnchors[idx]
        val expectedY = rootBounds.top + rootBounds.height * HubPerimeterBayAnchors.BOTTOM_BAY_MID_Y_FRAC
        assertTrue(
          "$screenLabel dock bay '$dockTag' must meet >= 48dp touch bounds (was ${bayNode.size.width / dens}x${bayNode.size.height / dens}dp)",
          bayNode.size.width / dens >= 47.5f && bayNode.size.height / dens >= 47.5f,
        )
        assertTrue(
          "$screenLabel dock bay '$dockTag' X center delta must be <= 2.5dp (was ${abs(bayCenterX - expectedX) / dens}dp)",
          abs(bayCenterX - expectedX) <= 2.5f * dens,
        )
        assertTrue(
          "$screenLabel dock bay '$dockTag' Y center delta must be <= 2.5dp (was ${abs(bayCenterY - expectedY) / dens}dp)",
          abs(bayCenterY - expectedY) <= 2.5f * dens,
        )
        val titleCenterX = titleNode.positionInRoot.x + titleNode.size.width * 0.5f
        val subCenterX = subRowNode.positionInRoot.x + subRowNode.size.width * 0.5f
        val stackCenterY = stackNode.positionInRoot.y + stackNode.size.height * 0.5f
        assertTrue(
          "$screenLabel dock title '$dockTag' must center horizontally (delta=${abs(titleCenterX - bayCenterX) / dens}dp)",
          abs(titleCenterX - bayCenterX) <= 2.5f * dens,
        )
        assertTrue(
          "$screenLabel dock subtitle '$dockTag' must center horizontally (delta=${abs(subCenterX - bayCenterX) / dens}dp)",
          abs(subCenterX - bayCenterX) <= 2.5f * dens,
        )
        assertTrue(
          "$screenLabel dock stack '$dockTag' must center vertically (delta=${abs(stackCenterY - bayCenterY) / dens}dp)",
          abs(stackCenterY - bayCenterY) <= 2.5f * dens,
        )
      }
      val commsNode = composeTestRule.onAllNodesWithTag("nexus_node_subspace_comms", useUnmergedTree = true).fetchSemanticsNodes().first()
      val badgeNode = composeTestRule.onAllNodesWithTag("hub_comms_unread_pill", useUnmergedTree = true).fetchSemanticsNodes().first()
      val commsDens = commsNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
      val topInsetDp = (badgeNode.positionInRoot.y - commsNode.positionInRoot.y) / commsDens
      val rightInsetDp =
        ((commsNode.positionInRoot.x + commsNode.size.width) - (badgeNode.positionInRoot.x + badgeNode.size.width)) / commsDens
      assertTrue(
        "$screenLabel SUBSPACE COMMS unread badge must stay cleanly inset off upper-right seam (top=${topInsetDp}dp, right=${rightInsetDp}dp)",
        topInsetDp >= 7.5f && rightInsetDp >= 13.5f,
      )
      assertNoTagOverlap("nexus_node_subspace_comms_title", "hub_comms_unread_pill")
      assertNoTagOverlap("nexus_node_subspace_comms_subtitle", "hub_comms_unread_pill")
    }

    // 1. Main screen top rail + 5-bay bottom dock centering
    assertTopRailCentered("Main Hub")
    assertBottomDockCentered("Main Hub")

    // 2. Hangar Deck alignment: top rail, bottom dock, equal SKINS/FINISH/HALOS tabs on Tab 2 COSMETICS, flush EQUIP row, Overwatch lens clearance
    clickFirstTag("nexus_node_hangar_deck")
    assertTopRailCentered("Hangar Deck")
    assertBottomDockCentered("Hangar Deck")
    clickFirstTag("sub_screen_tab_1")

    val tabTags = listOf("hangar_cosmetic_tab_skins", "hangar_cosmetic_tab_finish", "hangar_cosmetic_tab_halos")
    val tabBounds = tabTags.map { tag ->
      composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    }
    val minTabW = tabBounds.minOf { it.width }
    val maxTabW = tabBounds.maxOf { it.width }
    assertTrue(
      "SKINS / FINISH / HALOS tabs must use equal-width columns (spread=${(maxTabW - minTabW) / capturedDensity}dp)",
      (maxTabW - minTabW) <= 1.5f * capturedDensity,
    )
    tabBounds.forEachIndexed { i, rect ->
      assertTrue(
        "Hangar tab '${tabTags[i]}' must meet >= 48dp height (was ${rect.height / capturedDensity}dp)",
        rect.height / capturedDensity >= 47.5f,
      )
    }

    val foundryRowBounds =
      composeTestRule.onAllNodesWithTag("hangar_cosmetic_item_hull_trim_0", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val foundryActionBounds =
      composeTestRule.onAllNodesWithTag("hangar_cosmetic_action_hull_trim_0", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val actionRightInsetDp = (foundryRowBounds.right - foundryActionBounds.right) / capturedDensity
    assertTrue(
      "STANDARD FOUNDRY action button must sit tightly aligned flush-right inside row bounds with zero floating gap (rightInset=${actionRightInsetDp}dp)",
      actionRightInsetDp in 2.0f..8.0f &&
        foundryActionBounds.top >= foundryRowBounds.top - tolPx &&
        foundryActionBounds.bottom <= foundryRowBounds.bottom + tolPx &&
        foundryActionBounds.width / capturedDensity >= 47.5f &&
        foundryActionBounds.height / capturedDensity >= 47.5f,
    )

    // 3. Overwatch lens: ship title/Resonance clears hull, SECONDARY • PTS fits cleanly, CHARGE/CHARGED centered in reticle brackets
    val ringBounds =
      composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val shipZoneBounds =
      composeTestRule.onAllNodesWithTag("overwatch_closeup_ship_zone", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val shipHeaderBounds =
      composeTestRule.onAllNodesWithTag("overwatch_ship_title_header_row", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "Active ship preview zone must clear ship title & Resonance row (shipBottom=${shipZoneBounds.bottom}, headerTop=${shipHeaderBounds.top})",
      shipZoneBounds.bottom <= shipHeaderBounds.top + tolPx,
    )

    val primaryKickerNode =
      composeTestRule.onAllNodesWithTag("overwatch_ship_primary_kicker", useUnmergedTree = true).fetchSemanticsNodes().first()
    val secondaryKickerNode =
      composeTestRule.onAllNodesWithTag("overwatch_ship_secondary_kicker", useUnmergedTree = true).fetchSemanticsNodes().first()
    val primaryKickerText = primaryKickerNode.config[SemanticsProperties.Text].joinToString("") { it.text }
    val secondaryKickerText = secondaryKickerNode.config[SemanticsProperties.Text].joinToString("") { it.text }
    assertTrue(
      "Primary weapon kicker must render compact unclipped format without trailing chevron (was '$primaryKickerText')",
      primaryKickerText.startsWith("PRIMARY • ") && primaryKickerText.endsWith("PTS") && !primaryKickerText.endsWith(">"),
    )
    assertTrue(
      "Secondary weapon kicker must render compact unclipped format without trailing chevron (was '$secondaryKickerText')",
      secondaryKickerText.startsWith("SECONDARY • ") && secondaryKickerText.endsWith("PTS") && !secondaryKickerText.endsWith(">"),
    )

    val chargeBtnBounds =
      composeTestRule.onAllNodesWithTag("overwatch_ship_charge_button", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val chargeTextBounds =
      composeTestRule.onAllNodesWithTag("overwatch_ship_charge_button_text", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val ringCenterX = (ringBounds.left + ringBounds.right) * 0.5f
    val chargeBtnCenterX = (chargeBtnBounds.left + chargeBtnBounds.right) * 0.5f
    val chargeBtnCenterY = (chargeBtnBounds.top + chargeBtnBounds.bottom) * 0.5f
    val chargeTextCenterX = (chargeTextBounds.left + chargeTextBounds.right) * 0.5f
    val chargeTextCenterY = (chargeTextBounds.top + chargeTextBounds.bottom) * 0.5f
    assertTrue(
      "CHARGE/CHARGED button must center horizontally inside Overwatch ring (delta=${abs(chargeBtnCenterX - ringCenterX) / capturedDensity}dp)",
      abs(chargeBtnCenterX - ringCenterX) <= 2.5f * capturedDensity &&
        chargeBtnBounds.width / capturedDensity >= 47.5f &&
        chargeBtnBounds.height / capturedDensity >= 47.5f,
    )
    assertTrue(
      "CHARGE/CHARGED label must center cleanly inside its reticle brackets (dx=${abs(chargeTextCenterX - chargeBtnCenterX) / capturedDensity}dp, dy=${abs(chargeTextCenterY - chargeBtnCenterY) / capturedDensity}dp)",
      abs(chargeTextCenterX - chargeBtnCenterX) <= 2.0f * capturedDensity &&
        abs(chargeTextCenterY - chargeBtnCenterY) <= 2.0f * capturedDensity,
    )

    // 4. Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and excluded from non-Comms cockpit wrappers",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hangar_left_roster_bay", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun subScreenCutoutShiftRemovedAndSharedCoordinateFrame_build428() {
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 428 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 428,
    )
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Build #1 must remain intact in RIFT_FULL_CHANGELOG", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(
      "Build #428 shared coordinate-frame and cutout-drift removal flags must be active",
      HubUnifiedLayoutPolicy.SUB_SCREEN_LEGACY_CUTOUT_SHIFT_REMOVED &&
        HubUnifiedLayoutPolicy.NON_COMMS_SHARED_FULL_BLEED_COORDINATE_FRAME_ENABLED &&
        HubUnifiedLayoutPolicy.TOP_RAIL_CUTOUT_PADDING_DRIFT_REMOVED,
    )
    NexusCoreNode.entries.forEach { node ->
      val expectedFullBleed = node != NexusCoreNode.SUBSPACE_COMMS
      assertEquals(
        "shouldUseFullBleedCoordinateFrame($node) must be $expectedFullBleed",
        expectedFullBleed,
        HubUnifiedLayoutPolicy.shouldUseFullBleedCoordinateFrame(node),
      )
    }
    val phoneGeom = HubResponsiveStageLayout.computeOverwatchShellGeometry(960f, 540f)
    val tabletGeom = HubResponsiveStageLayout.computeOverwatchShellGeometry(960f, 600f)
    val phoneCutoutHelmBox =
      HubResponsiveStageLayout.computeTopLeftHelmHitbox(
        shellGeom = phoneGeom,
        topBarHeightDp = 65f,
        cutoutLeftDp = 44f,
      )
    val tabletCutoutHelmBox =
      HubResponsiveStageLayout.computeTopLeftHelmHitbox(
        shellGeom = tabletGeom,
        topBarHeightDp = 70f,
        cutoutLeftDp = 0f,
      )
    assertTrue(
      "Top-left Helm Systems hitbox must stay >= 48dp on cutout phones and 8.8-inch tablets (phone=${phoneCutoutHelmBox.widthDp}x${phoneCutoutHelmBox.heightDp}dp, tablet=${tabletCutoutHelmBox.widthDp}x${tabletCutoutHelmBox.heightDp}dp)",
      phoneCutoutHelmBox.widthDp >= 48f &&
        phoneCutoutHelmBox.heightDp >= 48f &&
        phoneCutoutHelmBox.rightDp <= phoneGeom.topLeftPocketLeftDp - 3.9f &&
        tabletCutoutHelmBox.widthDp >= 48f &&
        tabletCutoutHelmBox.heightDp >= 48f &&
        tabletCutoutHelmBox.rightDp <= tabletGeom.topLeftPocketLeftDp - 3.9f,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(1)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_428",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = activeShipId,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 3,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val topBayTags =
      listOf(
        "nexus_top_callsign",
        "nexus_scoop_window_identifier",
        "nexus_overwatch_terminal_readout",
      )
    val topLabelTriples =
      listOf(
        Triple("nexus_top_callsign", "hub_top_callsign_text", "hub_top_callsign_subtitle_text"),
        Triple("nexus_scoop_window_identifier", "hub_top_header_title_text", "hub_top_header_version_text"),
        Triple("nexus_overwatch_terminal_readout", "hub_top_rift_name_text", "nexus_overwatch_telemetry_row"),
      )

    fun captureCenter(tag: String): Pair<Float, Float> {
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val cx = node.positionInRoot.x + node.size.width * 0.5f
      val cy = node.positionInRoot.y + node.size.height * 0.5f
      return cx to cy
    }

    val mainTopCenters = topBayTags.associateWith { captureCenter(it) }
    val mainDockCenters = HUB_BOTTOM_DOCK_TAGS.associateWith { captureCenter(it) }
    val mainHelmCenter = captureCenter("nexus_node_helm_systems")

    fun assertSharedHubCoordinateFrame(screenLabel: String) {
      val driftTolPx = 0.5f * capturedDensity
      val centerTolPx = 2.5f * capturedDensity

      // Top-left Helm Systems hitbox stays locked & >= 48dp
      val helmNode =
        composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().first()
      val helmDens = helmNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
      val helmCx = helmNode.positionInRoot.x + helmNode.size.width * 0.5f
      val helmCy = helmNode.positionInRoot.y + helmNode.size.height * 0.5f
      assertTrue(
        "$screenLabel Helm Systems hitbox must be >= 48dp (was ${helmNode.size.width / helmDens}x${helmNode.size.height / helmDens}dp)",
        helmNode.size.width / helmDens >= 47.5f && helmNode.size.height / helmDens >= 47.5f,
      )
      assertTrue(
        "$screenLabel Helm Systems hitbox must match Main Hub center (dx=${abs(helmCx - mainHelmCenter.first) / helmDens}dp, dy=${abs(helmCy - mainHelmCenter.second) / helmDens}dp)",
        abs(helmCx - mainHelmCenter.first) <= driftTolPx && abs(helmCy - mainHelmCenter.second) <= driftTolPx,
      )

      // All 3 top header bays match Main Hub coordinate frame identically with centered labels
      topLabelTriples.forEach { (bayTag, titleTag, subTag) ->
        val bayNode = composeTestRule.onAllNodesWithTag(bayTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val titleNode = composeTestRule.onAllNodesWithTag(titleTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val subNode = composeTestRule.onAllNodesWithTag(subTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = bayNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
        val bayCx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val bayCy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainTopCenters.getValue(bayTag)
        assertTrue(
          "$screenLabel top bay '$bayTag' must match Main Hub center with zero cutout drift (dx=${abs(bayCx - base.first) / dens}dp, dy=${abs(bayCy - base.second) / dens}dp)",
          abs(bayCx - base.first) <= driftTolPx && abs(bayCy - base.second) <= driftTolPx,
        )
        assertTrue(
          "$screenLabel top bay '$bayTag' must meet >= 48dp touch height (was ${bayNode.size.height / dens}dp)",
          bayNode.size.height / dens >= 47.5f,
        )
        val titleCx = titleNode.positionInRoot.x + titleNode.size.width * 0.5f
        val subCx = subNode.positionInRoot.x + subNode.size.width * 0.5f
        assertTrue(
          "$screenLabel top bay '$bayTag' labels must center horizontally (titleDx=${abs(titleCx - bayCx) / dens}dp, subDx=${abs(subCx - bayCx) / dens}dp)",
          abs(titleCx - bayCx) <= centerTolPx && abs(subCx - bayCx) <= centerTolPx,
        )
      }

      // All 5 bottom dock bays match Main Hub coordinate frame identically with centered text & >= 48dp targets
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val titleNode = composeTestRule.onAllNodesWithTag("${dockTag}_title", useUnmergedTree = true).fetchSemanticsNodes().first()
        val subRowNode = composeTestRule.onAllNodesWithTag("${dockTag}_subtitle_row", useUnmergedTree = true).fetchSemanticsNodes().first()
        val stackNode = composeTestRule.onAllNodesWithTag("${dockTag}_content_stack", useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = bayNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
        val bayCx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val bayCy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "$screenLabel dock bay '$dockTag' must match Main Hub center with zero cutout drift (dx=${abs(bayCx - base.first) / dens}dp, dy=${abs(bayCy - base.second) / dens}dp)",
          abs(bayCx - base.first) <= driftTolPx && abs(bayCy - base.second) <= driftTolPx,
        )
        assertTrue(
          "$screenLabel dock bay '$dockTag' must meet >= 48dp touch bounds (was ${bayNode.size.width / dens}x${bayNode.size.height / dens}dp)",
          bayNode.size.width / dens >= 47.5f && bayNode.size.height / dens >= 47.5f,
        )
        val titleCx = titleNode.positionInRoot.x + titleNode.size.width * 0.5f
        val subCx = subRowNode.positionInRoot.x + subRowNode.size.width * 0.5f
        val stackCy = stackNode.positionInRoot.y + stackNode.size.height * 0.5f
        assertTrue(
          "$screenLabel dock bay '$dockTag' text must sit dead-center inside bay (titleDx=${abs(titleCx - bayCx) / dens}dp, subDx=${abs(subCx - bayCx) / dens}dp, stackDy=${abs(stackCy - bayCy) / dens}dp)",
          abs(titleCx - bayCx) <= centerTolPx &&
            abs(subCx - bayCx) <= centerTolPx &&
            abs(stackCy - bayCy) <= centerTolPx,
        )
      }
      assertNoBannedCopyOrEmojis()
    }

    // Verify Main Hub + all 7 non-Comms sub-screens share the exact same coordinate frame
    assertSharedHubCoordinateFrame("Main Hub")

    clickFirstTag("nexus_node_resonance")
    assertSharedHubCoordinateFrame("Resonance")

    clickFirstTag("nexus_node_hangar_deck")
    assertSharedHubCoordinateFrame("Hangar Deck")

    clickFirstTag("nexus_top_wing")
    assertSharedHubCoordinateFrame("Squadron")

    clickFirstTag("nexus_top_syn")
    assertSharedHubCoordinateFrame("Syndicates")

    clickFirstTag("nexus_top_callsign")
    assertSharedHubCoordinateFrame("Pilot Dossier")

    clickFirstTag("nexus_node_helm_systems")
    assertSharedHubCoordinateFrame("Helm Systems")

    // Return to Hub via top-center RIFT HUB, then enter Active Rifts
    clickFirstTag("nexus_scoop_window_identifier")
    assertSharedHubCoordinateFrame("Main Hub Return")
    clickFirstTag("nexus_scoop_window_identifier")
    assertSharedHubCoordinateFrame("Active Rifts")

    // Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and excluded from the non-Comms cockpit perimeter frame",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun frontCameraLeftSafeNudgeDossierRatioAndBackLabelPadding_build429() {
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 429 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 429,
    )
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Build #1 must remain intact in RIFT_FULL_CHANGELOG", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(
      "Build #429 front-camera safe nudge, Dossier SERVICE RATIO, and back-label padding flags must be active",
      HubUnifiedLayoutPolicy.LEFT_STAGE_FRONT_CAMERA_SAFE_NUDGE_ENABLED &&
        HubUnifiedLayoutPolicy.DOSSIER_SERVICE_RATIO_CANONICAL_LABEL_ENABLED &&
        HubUnifiedLayoutPolicy.OPEN_STAGE_BACK_LABEL_LEFT_RAIL_PADDING_ENABLED,
    )

    // 1. Pure layout helper checks for baseline phones & front-camera cutout phones
    val phoneShell = HubResponsiveStageLayout.computeOverwatchShellGeometry(960f, 540f)
    val baselineSafeLeft =
      HubResponsiveStageLayout.computeLeftStageCameraSafeStartDp(
        leftPillarRightDp = phoneShell.leftPillarRightDp,
        cutoutLeftDp = 0f,
      )
    val cutoutSafeLeft =
      HubResponsiveStageLayout.computeLeftStageCameraSafeStartDp(
        leftPillarRightDp = phoneShell.leftPillarRightDp,
        cutoutLeftDp = 34f,
      )
    assertTrue(
      "Baseline left-stage safe start must apply a camera-safe rightward inset >= 30dp (was ${baselineSafeLeft}dp)",
      baselineSafeLeft >= 30f,
    )
    assertTrue(
      "Front-camera cutout left-stage safe start must clear 34dp cutout + breathing room cleanly >= 38dp (was ${cutoutSafeLeft}dp)",
      cutoutSafeLeft >= 38f,
    )
    val integratedAperture =
      HubResponsiveStageLayout.computeIntegratedOverwatchApertureMetrics(
        rootWidthDp = 960f,
        rootHeightDp = 540f,
        topBarHeightDp = 65f,
        stageBodyHeightDp = 406f,
      )
    val cutoutHubMetrics =
      HubResponsiveStageLayout.computePhoneStageMetrics(
        stageWidthDp = 960f,
        stageHeightDp = 406f,
        screenAspect = 1.78f,
        integratedAperture = integratedAperture,
        cutoutLeftDp = 34f,
      )
    assertTrue(
      "Main Hub left stage ship must clear a 34dp left camera cutout (shipLeft=${cutoutHubMetrics.shipLeftDp}dp)",
      cutoutHubMetrics.shipLeftDp >= 38f,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(1)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_429",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = activeShipId,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 3,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootNode = composeTestRule.onRoot().fetchSemanticsNode()
    val rootBounds = rootNode.boundsInRoot

    fun captureCenter(tag: String): Pair<Float, Float> {
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      return (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
    }

    val mainDockCenters = HUB_BOTTOM_DOCK_TAGS.associateWith { captureCenter(it) }

    fun assertOuterShellFullBleedAndDockLocked(screenLabel: String) {
      val driftTolPx = 0.5f * capturedDensity
      val frameNode =
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().first()
      assertTrue(
        "$screenLabel outer cockpit shell must remain full-bleed at (0, 0) without shrinking",
        abs(frameNode.boundsInRoot.left - rootBounds.left) <= 1.5f * capturedDensity &&
          abs(frameNode.boundsInRoot.top - rootBounds.top) <= 1.5f * capturedDensity &&
          abs(frameNode.boundsInRoot.width - rootBounds.width) <= 2f * capturedDensity,
      )
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = bayNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "$screenLabel bottom dock bay '$dockTag' must remain unshifted (dx=${abs(cx - base.first) / dens}dp, dy=${abs(cy - base.second) / dens}dp)",
          abs(cx - base.first) <= driftTolPx && abs(cy - base.second) <= driftTolPx,
        )
        assertTrue(
          "$screenLabel bottom dock bay '$dockTag' must stay >= 48dp touch bounds",
          bayNode.size.width / dens >= 47.5f && bayNode.size.height / dens >= 47.5f,
        )
      }
      assertNoBannedCopyOrEmojis()
    }

    fun assertSubScreenLeftSafeNudge(screenLabel: String) {
      assertOuterShellFullBleedAndDockLocked(screenLabel)
      val portWing =
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = portWing.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
      val leftOffsetDp = (portWing.boundsInRoot.left - rootBounds.left) / dens
      assertTrue(
        "$screenLabel inner left column must apply front-camera safe rightward nudge >= 27.5dp (was ${leftOffsetDp}dp)",
        leftOffsetDp >= 27.5f,
      )
    }

    // 2. Main Hub: left ship clears front-camera zone while outer cockpit shell & 5-bay dock remain locked
    assertOuterShellFullBleedAndDockLocked("Main Hub")
    val hubShipNode =
      composeTestRule.onAllNodesWithTag("hub_charged_ship_showcase", useUnmergedTree = true).fetchSemanticsNodes().first()
    val hubShipLeftDp = (hubShipNode.boundsInRoot.left - rootBounds.left) / capturedDensity
    assertTrue(
      "Main Hub left stage ship must clear left front-camera safe edge >= 22dp (was ${hubShipLeftDp}dp)",
      hubShipLeftDp >= 22f,
    )

    // 3. Resonance & Hangar Deck: left safe nudge + locked chrome/dock
    clickFirstTag("nexus_node_resonance")
    assertSubScreenLeftSafeNudge("Resonance")

    clickFirstTag("nexus_node_hangar_deck")
    assertSubScreenLeftSafeNudge("Hangar Deck")

    // 4. Squadron: left safe nudge + < SQUADRON back-label clean breathing room off left border rail
    clickFirstTag("nexus_top_wing")
    assertSubScreenLeftSafeNudge("Squadron")
    run {
      val portWing =
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first()
      val backLabel =
        composeTestRule.onAllNodesWithTag("open_stage_back_label_squadron", useUnmergedTree = true).fetchSemanticsNodes().first()
      val backChevron =
        composeTestRule.onAllNodesWithTag("open_stage_back_chevron_squadron", useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = portWing.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
      val chevronPadDp = (backChevron.boundsInRoot.left - portWing.boundsInRoot.left) / dens
      assertTrue(
        "< SQUADRON chevron must have clean horizontal breathing room >= 14dp off the left border rail (was ${chevronPadDp}dp)",
        chevronPadDp >= 14f,
      )
      assertTrue(
        "< SQUADRON back-label button must meet >= 48dp touch height (was ${backLabel.size.height / dens}dp)",
        backLabel.size.height / dens >= 47.5f,
      )
    }

    // 5. Syndicates: left safe nudge + < SYNDICATES back-label clean breathing room off left border rail
    clickFirstTag("nexus_top_syn")
    assertSubScreenLeftSafeNudge("Syndicates")
    run {
      val portWing =
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first()
      val backLabel =
        composeTestRule.onAllNodesWithTag("open_stage_back_label_syndicates", useUnmergedTree = true).fetchSemanticsNodes().first()
      val backChevron =
        composeTestRule.onAllNodesWithTag("open_stage_back_chevron_syndicates", useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = portWing.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
      val chevronPadDp = (backChevron.boundsInRoot.left - portWing.boundsInRoot.left) / dens
      assertTrue(
        "< SYNDICATES chevron must have clean horizontal breathing room >= 14dp off the left border rail (was ${chevronPadDp}dp)",
        chevronPadDp >= 14f,
      )
      assertTrue(
        "< SYNDICATES back-label button must meet >= 48dp touch height (was ${backLabel.size.height / dens}dp)",
        backLabel.size.height / dens >= 47.5f,
      )
    }

    // 6. Pilot Dossier: left safe nudge + canonical SERVICE RATIO wording + ZERO literal "K/D" labels anywhere
    clickFirstTag("nexus_top_callsign")
    assertSubScreenLeftSafeNudge("Pilot Dossier")
    run {
      val secondaryNode =
        composeTestRule
          .onAllNodesWithTag("overwatch_sub_bay_ring_secondary_line", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
      val secondaryText = secondaryNode.config[SemanticsProperties.Text].joinToString("") { it.text }
      assertTrue(
        "Pilot Dossier Overwatch ring must use canonical SERVICE RATIO wording with live numeric ratio (was '$secondaryText')",
        secondaryText.startsWith("SERVICE RATIO ") && secondaryText.contains("/"),
      )
      assertTrue(
        "Pilot Dossier must display ZERO literal 'K/D' labels anywhere",
        composeTestRule.onAllNodesWithText("K/D", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
    }

    // 7. Helm Systems & Active Rifts: left safe nudge + locked chrome/dock
    clickFirstTag("nexus_node_helm_systems")
    assertSubScreenLeftSafeNudge("Helm Systems")

    clickFirstTag("nexus_scoop_window_identifier")
    clickFirstTag("nexus_scoop_window_identifier")
    assertSubScreenLeftSafeNudge("Active Rifts")

    // 8. Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and excluded from non-Comms cockpit wrappers",
      composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun fullStageTwoTabBarLeftOfOverwatchAllNonCommsScreens_build430() {
    // 1. Version lockstep, BUILD #1 preservation, and Build #430 full-stage 2-tab policy flags
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 430 (was $CURRENT_RIFT_BUILD_VERSION)", CURRENT_RIFT_BUILD_VERSION >= 430)
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Build #1 history must remain intact in RIFT_FULL_CHANGELOG", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(
      "Build #430 full-stage 2-tab bar & Hangar 4x2 ship grid policy flags must be active",
      HubUnifiedLayoutPolicy.FULL_STAGE_TWO_TAB_BAR_ENABLED &&
        HubUnifiedLayoutPolicy.HANGAR_FOUR_BY_TWO_EXPANDED_SHIP_GRID_ENABLED &&
        HubUnifiedLayoutPolicy.HANGAR_COSMETICS_CHARGED_SHIP_SYNC_ENABLED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(4) // Quasar charged so Hangar Tab 2 COSMETICS sync check is unmistakable
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "QUASAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_430",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = activeShipId,
            bestShipId = 4,
            riftShards = 999L,
            unreadCommsCount = 3,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootBounds = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
    val tolPx = 3f * capturedDensity

    fun readTagText(tag: String): String {
      val nodes = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
      if (nodes.isEmpty()) return ""
      val cfg = nodes.first().config
      return if (SemanticsProperties.Text in cfg) cfg[SemanticsProperties.Text].joinToString(" ") { it.text } else ""
    }

    fun assertFullStageTwoTabContract(
      screenLabel: String,
      expectedTab0: String,
      expectedTab1: String,
      tab0MarkerTag: String,
      tab1MarkerTag: String,
    ) {
      // Locked Hub chrome & 5-bay dock remain visible and >= 48dp; old dual starboard column is removed
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hub_cockpit_perimeter_frame",
          "nexus_node_helm_systems",
          "nexus_top_callsign",
          "nexus_scoop_window_identifier",
          "nexus_overwatch_terminal_readout",
          "hub_overwatch_portal_ring",
          "hub_unified_port_wing_stage",
          "sub_screen_two_tab_bar",
          "sub_screen_tab_0",
          "sub_screen_tab_1",
          "sub_screen_active_tab_stage",
          tab0MarkerTag,
        ) + HUB_BOTTOM_DOCK_TAGS,
      )
      assertTrue(
        "$screenLabel must NOT render legacy simultaneous hub_unified_starboard_wing_stage",
        composeTestRule.onAllNodesWithTag("hub_unified_starboard_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertEquals("$screenLabel Tab 0 label must match", expectedTab0, readTagText("sub_screen_tab_0_label"))
      assertEquals("$screenLabel Tab 1 label must match", expectedTab1, readTagText("sub_screen_tab_1_label"))

      val stageBounds = composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val ringBounds = composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val tab0Bounds = composeTestRule.onAllNodesWithTag("sub_screen_tab_0", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val tab1Bounds = composeTestRule.onAllNodesWithTag("sub_screen_tab_1", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

      val leftOffsetDp = (stageBounds.left - rootBounds.left) / capturedDensity
      val stageWidthDp = stageBounds.width / capturedDensity
      assertTrue("$screenLabel stage must clear left camera-safe edge >= 27.5dp (was ${leftOffsetDp}dp)", leftOffsetDp >= 27.5f)
      assertTrue("$screenLabel stage must span full open width >= 360dp (was ${stageWidthDp}dp)", stageWidthDp >= 360f)
      assertTrue(
        "$screenLabel stage must stay strictly left of Overwatch ring (stageR=${stageBounds.right}, ringL=${ringBounds.left})",
        stageBounds.right <= ringBounds.left + tolPx,
      )
      assertTrue(
        "$screenLabel 2-tab buttons must be equal width (spread=${abs(tab0Bounds.width - tab1Bounds.width) / capturedDensity}dp) and >= 48dp tall",
        abs(tab0Bounds.width - tab1Bounds.width) <= 2f * capturedDensity &&
          tab0Bounds.height / capturedDensity >= 47.5f &&
          tab1Bounds.height / capturedDensity >= 47.5f,
      )

      // Single-tab exclusivity: Tab 1 marker absent while Tab 0 is active
      assertTrue(
        "$screenLabel Tab 1 content '$tab1MarkerTag' must NOT render while Tab 0 is active",
        composeTestRule.onAllNodesWithTag(tab1MarkerTag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )

      // Switch to Tab 1 -> Tab 0 hides, Tab 1 renders across full width
      clickFirstTag("sub_screen_tab_1")
      assertAllVisibleTagsInsideRoot(listOf(tab1MarkerTag))
      assertTrue(
        "$screenLabel Tab 0 content '$tab0MarkerTag' must NOT render while Tab 1 is active",
        composeTestRule.onAllNodesWithTag(tab0MarkerTag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )

      // Switch back to Tab 0 cleanly
      clickFirstTag("sub_screen_tab_0")
      assertAllVisibleTagsInsideRoot(listOf(tab0MarkerTag))
      assertNoBannedCopyOrEmojis()
    }

    // 2. Hangar Deck: Tab 1 "SHIPS" full-width 4x2 grid with noticeably larger ship art; Tab 2 "COSMETICS" synced to charged Quasar
    clickFirstTag("nexus_node_hangar_deck")
    assertFullStageTwoTabContract("Hangar Deck", "SHIPS", "COSMETICS", "hangar_left_roster_bay", "rift_frame_right_cosmetics_bay")

    val all8ShipIds = listOf(1, 4, 5, 6, 7, 8, 9, 10)
    val shipTileBounds = all8ShipIds.map { shipId ->
      val tile = composeTestRule.onAllNodesWithTag("hangar_bay_ship_$shipId", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val sprite = composeTestRule.onAllNodesWithTag("hangar_ship_sprite_$shipId", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val spriteWDp = sprite.width / capturedDensity
      val spriteHDp = sprite.height / capturedDensity
      assertTrue(
        "Hangar 4x2 ship sprite #$shipId must be noticeably larger (>= 56dp, was ${spriteWDp}x${spriteHDp}dp)",
        spriteWDp >= 56f && spriteHDp >= 56f,
      )
      tile
    }
    // Verify 4x2 grid: top 4 ships share row Y and span 4 ascending X columns; bottom 4 ships sit cleanly below row 1
    for (col in 0 until 3) {
      assertTrue(
        "Hangar top row ships must spread left-to-right across 4 columns",
        shipTileBounds[col].right <= shipTileBounds[col + 1].left + tolPx,
      )
      assertTrue(
        "Hangar bottom row ships must spread left-to-right across 4 columns",
        shipTileBounds[col + 4].right <= shipTileBounds[col + 5].left + tolPx,
      )
    }
    assertTrue(
      "Hangar 4x2 bottom row must sit cleanly below top row",
      shipTileBounds[0].bottom <= shipTileBounds[4].top + tolPx,
    )

    // Inspect Ship 1 (Pulsar) while Ship 4 (Quasar) is charged, then tap Tab 2 COSMETICS -> must target charged Quasar
    clickFirstTag("hangar_bay_ship_1")
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "rift_frame_right_cosmetics_bay",
        "hangar_cosmetic_tab_skins",
        "hangar_cosmetic_tab_finish",
        "hangar_cosmetic_tab_halos",
        "hangar_cosmetic_action_hull_trim_0",
      ),
    )
    assertTrue(
      "Hangar Tab 2 COSMETICS must target the currently charged ship (QUASAR) with Shards on the COSMETICS tab and no redundant header bar",
      composeTestRule.onAllNodesWithText("QUASAR", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("QUASAR COSMETICS", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hangar_cosmetics_tab_shards", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )

    // 3. Resonance: DIRECTIVES | CONDUIT TRACK
    clickFirstTag("nexus_node_resonance")
    assertFullStageTwoTabContract("Resonance", "DIRECTIVES", "CONDUIT TRACK", "conduit_left_directives_bay", "conduit_rank_track_bay")

    // 4. Squadron: FIND PILOTS | FORMATION
    clickFirstTag("nexus_top_wing")
    assertFullStageTwoTabContract("Squadron", "FIND PILOTS", "FORMATION", "squadron_left_pilot_list_bay", "squadron_right_formation_bay")

    // 5. Syndicates: STANDINGS | CITADEL
    clickFirstTag("nexus_top_syn")
    assertFullStageTwoTabContract("Syndicates", "STANDINGS", "CITADEL", "syndicate_left_directory_bay", "syndicate_right_citadel_bay")

    // 6. Pilot Dossier: IDENTITY | CAREER (preserving canonical SERVICE RATIO wording and zero literal "K/D")
    clickFirstTag("nexus_top_callsign")
    assertFullStageTwoTabContract("Pilot Dossier", "IDENTITY", "CAREER", "dossier_left_identity_bay", "dossier_right_career_bay")
    assertTrue(
      "Pilot Dossier must display ZERO literal 'K/D' labels",
      composeTestRule.onAllNodesWithText("K/D", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    // 7. Helm Systems: SETTINGS | CODEX
    clickFirstTag("nexus_node_helm_systems")
    assertFullStageTwoTabContract("Helm Systems", "SETTINGS", "CODEX", "helm_left_systems_bay", "helm_right_codex_bay")

    // 8. Active Rifts: MODES | THE CONDUIT | CUSTOM RIFTS (via top-center return to Hub then Active Rifts)
    clickFirstTag("nexus_scoop_window_identifier")
    clickFirstTag("nexus_scoop_window_identifier")
    assertFullStageTwoTabContract("Active Rifts", "MODES", "THE CONDUIT", "game_modes_left_ranked_bay", "conduit_solo_track_right_bay")
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("game_modes_right_custom_bay"))
    clickFirstTag("sub_screen_tab_0")

    // 9. Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and exclude sub_screen_two_tab_bar & Hub perimeter chrome",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun cameraSafeLeftInsetAndTightenedFullSpanTwoTabStage_build431() {
    // 1. Version lockstep, BUILD #1 preservation, and Build #431 camera-safe inset + tightened 2-tab stage policy flags
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 431 (was $CURRENT_RIFT_BUILD_VERSION)", CURRENT_RIFT_BUILD_VERSION >= 431)
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("Build #1 history must remain intact in RIFT_FULL_CHANGELOG", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(
      "Build #431 camera-safe left inset and tightened full-span 2-tab stage policy flags must be active",
      HubUnifiedLayoutPolicy.CAMERA_SAFE_INWARD_LEFT_INSET_ENABLED &&
        HubUnifiedLayoutPolicy.TIGHTENED_FULL_SPAN_TWO_TAB_STAGE_ENABLED &&
        HubUnifiedLayoutPolicy.MIN_CAMERA_SAFE_LEFT_INSET_DP >= 52f &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    // Pure geometry check: inward left camera-safe inset clears baseline & wide phone front-camera cutouts cleanly
    val phoneShell = HubResponsiveStageLayout.computeOverwatchShellGeometry(960f, 540f)
    val baselineSafeLeft =
      HubResponsiveStageLayout.computeLeftStageCameraSafeStartDp(
        leftPillarRightDp = phoneShell.leftPillarRightDp,
        cutoutLeftDp = 0f,
      )
    val wideCutoutSafeLeft =
      HubResponsiveStageLayout.computeLeftStageCameraSafeStartDp(
        leftPillarRightDp = phoneShell.leftPillarRightDp,
        cutoutLeftDp = 44f,
      )
    assertTrue(
      "Build #431 baseline camera-safe left inset must sit inward >= 52dp (was ${baselineSafeLeft}dp)",
      baselineSafeLeft in 52f..56f,
    )
    assertTrue(
      "Build #431 wide 44dp camera cutout must shift inward >= 62dp (was ${wideCutoutSafeLeft}dp)",
      wideCutoutSafeLeft in 62f..72f,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(1)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_431",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = activeShipId,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootBounds = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertCameraSafeInsetAndTightenedStage(
      screenLabel: String,
      tab0MarkerTag: String,
      tab1MarkerTag: String,
      extraTab0Check: () -> Unit = {},
      extraTab1Check: () -> Unit = {},
    ) {
      // Full-bleed outer cockpit shell stays at (0, 0) and 5 centered bottom dock bays stay completely unshifted
      val frameBounds =
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      assertTrue(
        "$screenLabel outer cockpit shell must remain full-bleed at root origin",
        abs(frameBounds.left - rootBounds.left) <= 1.5f * capturedDensity &&
          abs(frameBounds.width - rootBounds.width) <= 2f * capturedDensity,
      )
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = bayNode.layoutInfo.density.density.coerceAtLeast(capturedDensity.coerceAtLeast(0.5f))
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "$screenLabel bottom dock bay '$dockTag' must remain identically centered (dx=${abs(cx - base.first) / dens}dp, dy=${abs(cy - base.second) / dens}dp)",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
        assertTrue(
          "$screenLabel bottom dock bay '$dockTag' must meet >= 48dp touch bounds",
          bayNode.size.width / dens >= 47.5f && bayNode.size.height / dens >= 47.5f,
        )
      }

      val stageBounds =
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val tabBarBounds =
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val tab0Bounds =
        composeTestRule.onAllNodesWithTag("sub_screen_tab_0", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val tab1Bounds =
        composeTestRule.onAllNodesWithTag("sub_screen_tab_1", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val ringBounds =
        composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

      val leftInsetDp = (stageBounds.left - rootBounds.left) / capturedDensity
      val stageRightDp = (stageBounds.right - rootBounds.left) / capturedDensity
      val outerSeamGapDp = phoneShell.ringOuterLeftDp - stageRightDp
      val tabBarSpanRatio = tabBarBounds.width / stageBounds.width.coerceAtLeast(1f)

      assertTrue(
        "$screenLabel left stage must shift inward >= 51.5dp clear of front-camera cutout (was ${leftInsetDp}dp)",
        leftInsetDp >= 51.5f,
      )
      assertTrue(
        "$screenLabel stage must extend smoothly to the outer Overwatch ring seam without touching it (outerSeamGap=${outerSeamGapDp}dp, expected 4..10dp)",
        outerSeamGapDp in 4f..10f && stageBounds.right <= ringBounds.left - 4f * capturedDensity,
      )
      assertTrue(
        "$screenLabel 2-tab bar must span >= 96% of tightened stage width (ratio=$tabBarSpanRatio)",
        tabBarSpanRatio >= 0.96f,
      )
      assertTrue(
        "$screenLabel 2-tab buttons must stay equal-width and >= 48dp tall",
        abs(tab0Bounds.width - tab1Bounds.width) <= 2f * capturedDensity &&
          tab0Bounds.height / capturedDensity >= 47.5f &&
          tab1Bounds.height / capturedDensity >= 47.5f,
      )

      assertAllVisibleTagsInsideRoot(listOf(tab0MarkerTag))
      extraTab0Check()

      clickFirstTag("sub_screen_tab_1")
      assertAllVisibleTagsInsideRoot(listOf(tab1MarkerTag))
      extraTab1Check()

      clickFirstTag("sub_screen_tab_0")
      assertNoBannedCopyOrEmojis()
    }

    // 2. Syndicates: Search bar paired inline beside War Standings pod; Citadel crest + actions paired cleanly
    clickFirstTag("nexus_top_syn")
    assertCameraSafeInsetAndTightenedStage(
      screenLabel = "Syndicates",
      tab0MarkerTag = "syndicate_left_directory_bay",
      tab1MarkerTag = "syndicate_right_citadel_bay",
      extraTab0Check = {
        val searchBounds =
          composeTestRule.onAllNodesWithTag("syndicate_search_input", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        val standingsBounds =
          composeTestRule.onAllNodesWithTag("syndicate_war_standings_pod", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Syndicates Search input and War Standings pod must pair side-by-side on the top toolbar row",
          searchBounds.right <= standingsBounds.left + 12f * capturedDensity &&
            abs(searchBounds.center.y - standingsBounds.center.y) <= 14f * capturedDensity,
        )
      },
      extraTab1Check = {
        assertAllVisibleTagsInsideRoot(listOf("syndicate_btn_crest_builder"))
      },
    )

    // 3. Squadron: 2-column online pilot grid & unified horizontal Formation Hero Deck + 2-column Formation Slots
    clickFirstTag("nexus_top_wing")
    assertCameraSafeInsetAndTightenedStage(
      screenLabel = "Squadron",
      tab0MarkerTag = "squadron_left_pilot_list_bay",
      tab1MarkerTag = "squadron_right_formation_bay",
      extraTab1Check = {
        val slot1 =
          composeTestRule.onAllNodesWithTag("squadron_slot_card_1", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        val slot2 =
          composeTestRule.onAllNodesWithTag("squadron_slot_card_2", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Squadron Formation Slot 1 and Slot 2 must pair side-by-side in tightened 2-column grid",
          slot1.right <= slot2.left + 8f * capturedDensity &&
            abs(slot1.center.y - slot2.center.y) <= 12f * capturedDensity,
        )
        val voiceBounds =
          composeTestRule.onAllNodesWithTag("squadron_voice_toggle", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Squadron Voice toggle must meet >= 48dp touch height",
          voiceBounds.height / capturedDensity >= 47.5f,
        )
      },
    )

    // 4. Hangar Deck: full-span 4x2 ships + tightened Cosmetics rows
    clickFirstTag("nexus_node_hangar_deck")
    assertCameraSafeInsetAndTightenedStage(
      screenLabel = "Hangar Deck",
      tab0MarkerTag = "hangar_left_roster_bay",
      tab1MarkerTag = "rift_frame_right_cosmetics_bay",
    )

    // 5. Resonance: paired Directives + Conduit Track
    clickFirstTag("nexus_node_resonance")
    assertCameraSafeInsetAndTightenedStage(
      screenLabel = "Resonance",
      tab0MarkerTag = "conduit_left_directives_bay",
      tab1MarkerTag = "conduit_rank_track_bay",
    )

    // 6. Pilot Dossier: zero legacy 18dp dead margins & zero literal "K/D"
    clickFirstTag("nexus_top_callsign")
    assertCameraSafeInsetAndTightenedStage(
      screenLabel = "Pilot Dossier",
      tab0MarkerTag = "dossier_left_identity_bay",
      tab1MarkerTag = "dossier_right_career_bay",
      extraTab0Check = {
        val stageBounds =
          composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        val renameBounds =
          composeTestRule.onAllNodesWithTag("dossier_btn_rename_callsign", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Pilot Dossier Rename Callsign row must extend cleanly to right seam without legacy 18dp gap (gap=${(stageBounds.right - renameBounds.right) / capturedDensity}dp)",
          (stageBounds.right - renameBounds.right) / capturedDensity <= 8f,
        )
      },
      extraTab1Check = {
        val stageBounds =
          composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        val careerTabBounds =
          composeTestRule.onAllNodesWithTag("dossier_right_tab_0", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Pilot Dossier Career tabs must sit flush without legacy 18dp left gap (gap=${(careerTabBounds.left - stageBounds.left) / capturedDensity}dp)",
          (careerTabBounds.left - stageBounds.left) / capturedDensity <= 8f,
        )
        assertTrue(
          "Pilot Dossier must display ZERO literal 'K/D' labels",
          composeTestRule.onAllNodesWithText("K/D", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
        )
      },
    )

    // 7. Helm Systems: zero legacy 18dp dead margin on Codex tab
    clickFirstTag("nexus_node_helm_systems")
    assertCameraSafeInsetAndTightenedStage(
      screenLabel = "Helm Systems",
      tab0MarkerTag = "helm_left_systems_bay",
      tab1MarkerTag = "helm_right_codex_bay",
      extraTab1Check = {
        val stageBounds =
          composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        val codexTab0 =
          composeTestRule.onAllNodesWithTag("helm_codex_tab_0", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Helm Tactical Codex tabs must sit flush without legacy 18dp left gap (gap=${(codexTab0.left - stageBounds.left) / capturedDensity}dp)",
          (codexTab0.left - stageBounds.left) / capturedDensity <= 8f,
        )
      },
    )

    // 8. Active Rifts: Modes + The Conduit + Custom Rifts
    clickFirstTag("nexus_scoop_window_identifier")
    clickFirstTag("nexus_scoop_window_identifier")
    assertCameraSafeInsetAndTightenedStage(
      screenLabel = "Active Rifts",
      tab0MarkerTag = "game_modes_left_ranked_bay",
      tab1MarkerTag = "conduit_solo_track_right_bay",
    )
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("game_modes_right_custom_bay"))
    clickFirstTag("sub_screen_tab_0")

    // 9. Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and exclude non-Comms cockpit chrome & 2-tab stage",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun balancedVerticalStageCenteringAndBorderClearance_build432() {
    // 1. Version lockstep, BUILD #1 preservation, and Build #432 vertical centering & clip policy flags
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 432 (was $CURRENT_RIFT_BUILD_VERSION)", CURRENT_RIFT_BUILD_VERSION >= 432)
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("BUILD #1 changelog history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(
      "Build #432 balanced vertical stage centering and explicit clip bounds policy flags must be active",
      HubUnifiedLayoutPolicy.BALANCED_VERTICAL_STAGE_CENTERING_ENABLED &&
        HubUnifiedLayoutPolicy.EXPLICIT_STAGE_VERTICAL_CLIP_BOUNDS_ENABLED &&
        HubUnifiedLayoutPolicy.MIN_STAGE_BOTTOM_DOCK_CLEARANCE_DP >= 16f &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    // Verify pure balanced vertical margin geometry across compact phone, standard 960x540 phone, and 8.8"/10" tablets
    data class StageViewportCase(
      val label: String,
      val wDp: Float,
      val hDp: Float,
      val topBarDp: Float,
      val stageBodyDp: Float,
    )
    listOf(
      StageViewportCase("Compact Phone 915x412", 915f, 412f, 65f, 271f),
      StageViewportCase("Standard Phone 960x540", 960f, 540f, 65f, 393.57f),
      StageViewportCase("Tablet 1080x675", 1080f, 675f, 70f, 509f),
      StageViewportCase("Large Tablet 1280x800", 1280f, 800f, 70f, 634f),
    ).forEach { vp ->
      val shell = HubResponsiveStageLayout.computeOverwatchShellGeometry(rootWidthDp = vp.wDp, rootHeightDp = vp.hDp)
      val helm = HubResponsiveStageLayout.computeTopLeftHelmHitbox(shellGeom = shell, topBarHeightDp = vp.topBarDp)
      val margins =
        HubResponsiveStageLayout.computeBalancedTwoTabStageVerticalMarginsDp(
          shellGeom = shell,
          topBarHeightDp = vp.topBarDp,
          stageBodyHeightDp = vp.stageBodyDp,
          helmHitboxBottomDp = helm.bottomDp,
        )
      val actualBottomInRoot = vp.topBarDp + vp.stageBodyDp - margins.bottomPaddingInStageDp
      assertTrue(
        "${vp.label} must keep >= 16dp visual clearance above bottom 5-bay dock (was ${margins.visualBottomGapFromBottomDockDp}dp)",
        margins.visualBottomGapFromBottomDockDp >= 16f &&
          actualBottomInRoot <= shell.bottomDockTopDp - 16f + 0.5f,
      )
      assertTrue(
        "${vp.label} must keep >= 14dp visual clearance below top HUD rail (was ${margins.visualTopGapFromTopRailDp}dp)",
        margins.visualTopGapFromTopRailDp >= 14f,
      )
      assertTrue(
        "${vp.label} top/bottom visual breathing room must stay balanced (top=${margins.visualTopGapFromTopRailDp}dp, bottom=${margins.visualBottomGapFromBottomDockDp}dp)",
        abs(margins.visualTopGapFromTopRailDp - margins.visualBottomGapFromBottomDockDp) <= 10.5f,
      )
    }

    val phoneShell = HubResponsiveStageLayout.computeOverwatchShellGeometry(rootWidthDp = 960f, rootHeightDp = 540f)
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var activeShipId by mutableStateOf(1)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_432",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = activeShipId,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onOpenHangarForShip = { chosenId -> activeShipId = chosenId },
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootBounds = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertBalancedStageVerticalClearance(
      screenLabel: String,
      tab0MarkerTag: String,
      tab1MarkerTag: String,
      extraTab0Check: () -> Unit = {},
      extraTab1Check: () -> Unit = {},
    ) {
      val dockBounds =
        composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val stageBounds =
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val activeTabBounds =
        composeTestRule.onAllNodesWithTag("sub_screen_active_tab_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val tabBarBounds =
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val tab0Bounds =
        composeTestRule.onAllNodesWithTag("sub_screen_tab_0", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val tab1Bounds =
        composeTestRule.onAllNodesWithTag("sub_screen_tab_1", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val ringBounds =
        composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

      val stageTopDp = (stageBounds.top - rootBounds.top) / capturedDensity
      val stageBottomDp = (stageBounds.bottom - rootBounds.top) / capturedDensity
      val dockTopDp = (dockBounds.top - rootBounds.top) / capturedDensity
      val visualTopGapDp = stageTopDp - phoneShell.topRailBottomDp
      val bottomDockClearanceDp = dockTopDp - stageBottomDp
      val leftInsetDp = (stageBounds.left - rootBounds.left) / capturedDensity
      val tabBarSpanRatio = tabBarBounds.width / stageBounds.width.coerceAtLeast(1f)

      assertTrue(
        "$screenLabel stage must sit slightly higher with balanced top clearance (stageTop=${stageTopDp}dp, visualTopGap=${visualTopGapDp}dp)",
        stageTopDp <= 94f && visualTopGapDp >= 16f,
      )
      assertTrue(
        "$screenLabel stage must keep >= 16dp breathing room above bottom 5-bay dock (bottomClearance=${bottomDockClearanceDp}dp)",
        bottomDockClearanceDp >= 16f && activeTabBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
      )
      assertTrue(
        "$screenLabel top and bottom vertical breathing room must stay balanced (topGap=${visualTopGapDp}dp, bottomGap=${bottomDockClearanceDp}dp)",
        abs(visualTopGapDp - bottomDockClearanceDp) <= 8f,
      )
      assertTrue(
        "$screenLabel left camera-safe inset (>= 51.5dp), 2-tab span (>= 96%), >= 48dp tabs, and Overwatch seam must remain intact",
        leftInsetDp >= 51.5f &&
          tabBarSpanRatio >= 0.96f &&
          stageBounds.right <= ringBounds.left - 4f * capturedDensity &&
          tab0Bounds.height / capturedDensity >= 47.5f &&
          tab1Bounds.height / capturedDensity >= 47.5f,
      )
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val bayBounds = bayNode.boundsInRoot
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "$screenLabel bottom dock bay '$dockTag' must remain unshifted and zero-overlap with 2-tab stage",
          abs(cx - base.first) <= dockDriftTolPx &&
            abs(cy - base.second) <= dockDriftTolPx &&
            stageBounds.bottom <= bayBounds.top - 16f * capturedDensity,
        )
      }

      assertAllVisibleTagsInsideRoot(listOf(tab0MarkerTag))
      extraTab0Check()

      clickFirstTag("sub_screen_tab_1")
      assertAllVisibleTagsInsideRoot(listOf(tab1MarkerTag))
      extraTab1Check()

      clickFirstTag("sub_screen_tab_0")
      assertNoBannedCopyOrEmojis()
    }

    // 2. Active Rifts (Primary regression fix for 1000007102.png: Fracture & Rift Ignition must never spill into bottom 5-bay dock)
    clickFirstTag("nexus_scoop_window_identifier")
    assertBalancedStageVerticalClearance(
      screenLabel = "Active Rifts",
      tab0MarkerTag = "game_modes_left_ranked_bay",
      tab1MarkerTag = "conduit_solo_track_right_bay",
      extraTab0Check = {
        val dockBounds =
          composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        val stageBounds =
          composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        listOf("game_mode_card_FRACTURE", "game_mode_card_RIFT_IGNITION").forEach { modeTag ->
          val cardNode =
            composeTestRule.onAllNodesWithTag(modeTag, useUnmergedTree = true).fetchSemanticsNodes().first()
          val cardBounds = cardNode.boundsInRoot
          val clearanceDp = (dockBounds.top - cardBounds.bottom) / capturedDensity
          assertTrue(
            "Active Rifts '$modeTag' must sit cleanly inside clipped stage and >= 16dp above bottom 5-bay dock (clearance=${clearanceDp}dp, h=${cardBounds.height / capturedDensity}dp)",
            cardBounds.bottom <= stageBounds.bottom + 1f &&
              cardBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f &&
              cardBounds.height / capturedDensity >= 47.5f,
          )
        }
        // Selecting Fracture expands its bracket strip; clipped stage must still stay strictly >= 16dp above bottom dock
        clickFirstTag("game_mode_card_FRACTURE")
        val expandedStageBounds =
          composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Expanding Fracture bracket row must keep stage strictly >= 16dp clear of bottom 5-bay dock",
          expandedStageBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
        )
      },
    )

    // 3. Resonance
    clickFirstTag("nexus_node_resonance")
    assertBalancedStageVerticalClearance(
      screenLabel = "Resonance",
      tab0MarkerTag = "conduit_left_directives_bay",
      tab1MarkerTag = "conduit_rank_track_bay",
    )

    // 4. Hangar Deck (verify all 8 ships stay visible & unclipped)
    clickFirstTag("nexus_node_hangar_deck")
    assertBalancedStageVerticalClearance(
      screenLabel = "Hangar Deck",
      tab0MarkerTag = "hangar_left_roster_bay",
      tab1MarkerTag = "rift_frame_right_cosmetics_bay",
      extraTab0Check = {
        assertAllVisibleTagsInsideRoot(
          listOf(
            "hangar_bay_ship_1",
            "hangar_bay_ship_4",
            "hangar_bay_ship_5",
            "hangar_bay_ship_6",
            "hangar_bay_ship_7",
            "hangar_bay_ship_8",
            "hangar_bay_ship_9",
            "hangar_bay_ship_10",
          ),
        )
      },
    )

    // 5. Syndicates
    clickFirstTag("nexus_top_syn")
    assertBalancedStageVerticalClearance(
      screenLabel = "Syndicates",
      tab0MarkerTag = "syndicate_left_directory_bay",
      tab1MarkerTag = "syndicate_right_citadel_bay",
    )

    // 6. Squadron
    clickFirstTag("nexus_top_wing")
    assertBalancedStageVerticalClearance(
      screenLabel = "Squadron",
      tab0MarkerTag = "squadron_left_pilot_list_bay",
      tab1MarkerTag = "squadron_right_formation_bay",
    )

    // 7. Pilot Dossier (zero literal K/D)
    clickFirstTag("nexus_top_callsign")
    assertBalancedStageVerticalClearance(
      screenLabel = "Pilot Dossier",
      tab0MarkerTag = "dossier_left_identity_bay",
      tab1MarkerTag = "dossier_right_career_bay",
      extraTab1Check = {
        assertTrue(
          "Pilot Dossier must display ZERO literal 'K/D' labels",
          composeTestRule.onAllNodesWithText("K/D", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
        )
      },
    )

    // 8. Helm Systems
    clickFirstTag("nexus_node_helm_systems")
    assertBalancedStageVerticalClearance(
      screenLabel = "Helm Systems",
      tab0MarkerTag = "helm_left_systems_bay",
      tab1MarkerTag = "helm_right_codex_bay",
    )

    // 9. Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and exclude non-Comms cockpit chrome & 2-tab stage",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun activeRiftsHangarStyleTwoRowGridParity_build433() {
    // 1. Version lockstep, BUILD #1 preservation, and Build #433 Active Rifts Hangar-grid parity flags
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 433 (was $CURRENT_RIFT_BUILD_VERSION)", CURRENT_RIFT_BUILD_VERSION >= 433)
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("BUILD #1 changelog history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(
      "Build #433 Active Rifts Hangar-grid parity flags must be enabled and Subspace Comms excluded",
      HubUnifiedLayoutPolicy.ACTIVE_RIFTS_HANGAR_GRID_PARITY_ENABLED &&
        HubUnifiedLayoutPolicy.ACTIVE_RIFTS_TWO_ROW_TILE_GRID_ENABLED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_433",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootBounds = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    // 2. Open Active Rifts MODES tab
    clickFirstTag("nexus_scoop_window_identifier")

    val row1Tags =
      listOf(
        "game_mode_card_SECTOR_CONVERGENCE",
        "game_mode_card_FLUX_CORE",
        "game_mode_card_RIFT_SKIRMISH",
        "game_mode_card_RIFT_CONTROL",
      )
    val row2Tags =
      listOf(
        "game_mode_card_STASIS_BREACH",
        "game_mode_card_SYNDICATE_WARS",
        "game_mode_card_FRACTURE",
        "game_mode_card_RIFT_IGNITION",
      )
    val allModeTags = row1Tags + row2Tags

    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "hub_unified_port_wing_stage",
        "sub_screen_two_tab_bar",
        "sub_screen_tab_0",
        "sub_screen_tab_1",
        "sub_screen_tab_2",
        "game_modes_left_ranked_bay",
        "active_rifts_mode_grid",
      ) + allModeTags,
    )
    assertTrue(
      "MODES tab must no longer render legacy active_rifts_open_conduit_btn or active_rifts_context_footer",
      composeTestRule.onAllNodesWithTag("active_rifts_open_conduit_btn", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("active_rifts_context_footer", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val stageBounds =
      composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val ringBounds =
      composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

    val leftInsetDp = (stageBounds.left - rootBounds.left) / capturedDensity
    assertTrue(
      "Active Rifts stage must preserve front-camera left safe inset (>= 51.5dp), Overwatch clearance, and >= 16dp bottom dock clearance",
      leftInsetDp >= 51.5f &&
        stageBounds.right <= ringBounds.left - 4f * capturedDensity &&
        stageBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )

    // 3. Verify true 2-row x 4-column Hangar-style grid geometry (zero tall stacked strips, zero dock clipping)
    val row1Bounds =
      row1Tags.map { tag ->
        composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      }
    val row2Bounds =
      row2Tags.map { tag ->
        composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      }

    fun assertFourColumnRow(rowName: String, boundsList: List<androidx.compose.ui.geometry.Rect>) {
      val firstCy = (boundsList.first().top + boundsList.first().bottom) * 0.5f
      val firstW = boundsList.first().width
      boundsList.forEachIndexed { idx, rect ->
        val wDp = rect.width / capturedDensity
        val hDp = rect.height / capturedDensity
        val cy = (rect.top + rect.bottom) * 0.5f
        assertTrue(
          "$rowName tile #$idx must meet >= 48dp touch bounds and sit cleanly inside stage & >= 16dp above bottom dock (w=${wDp}dp, h=${hDp}dp)",
          wDp >= 47.5f &&
            hDp >= 47.5f &&
            rect.top >= stageBounds.top - 1f &&
            rect.bottom <= stageBounds.bottom + 1f &&
            rect.bottom <= dockBounds.top - 16f * capturedDensity + 1f &&
            rect.right <= ringBounds.left - 4f * capturedDensity,
        )
        assertTrue(
          "$rowName tile #$idx must align horizontally on the same grid row (deltaCy=${abs(cy - firstCy) / capturedDensity}dp)",
          abs(cy - firstCy) <= 4f * capturedDensity,
        )
        assertTrue(
          "$rowName tile #$idx must have uniform grid column width (deltaW=${abs(rect.width - firstW) / capturedDensity}dp)",
          abs(rect.width - firstW) <= 2.5f * capturedDensity,
        )
        if (idx > 0) {
          assertTrue(
            "$rowName tile #$idx must sit cleanly to the right of tile #${idx - 1}",
            rect.left >= boundsList[idx - 1].right - 1f,
          )
        }
      }
    }

    assertFourColumnRow("Active Rifts Row 1", row1Bounds)
    assertFourColumnRow("Active Rifts Row 2", row2Bounds)

    val row1Bottom = row1Bounds.maxOf { it.bottom }
    val row2Top = row2Bounds.minOf { it.top }
    val row2Bottom = row2Bounds.maxOf { it.bottom }

    assertTrue(
      "Row 2 must sit cleanly below Row 1 (row1Bottom=${row1Bottom / capturedDensity}dp, row2Top=${row2Top / capturedDensity}dp)",
      row2Top >= row1Bottom - 1f,
    )
    assertTrue(
      "Row 2 must sit cleanly >= 16dp above bottom 5-bay dock",
      row2Bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )

    // 4. Verify live interactions: Fracture bracket pills in Overwatch ring, Syndicate Wars LOCKED state, THE CONDUIT Tab 2, and Custom Rifts Tab 3
    clickFirstTag("game_mode_card_FRACTURE")
    listOf("overwatch_mode_bracket_3", "overwatch_mode_bracket_5", "overwatch_mode_bracket_10").forEach { bracketTag ->
      val bBounds =
        composeTestRule.onAllNodesWithTag(bracketTag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      assertTrue(
        "Fracture Overwatch bracket chip '$bracketTag' must meet >= 48dp touch height",
        bBounds.height / capturedDensity >= 47.5f,
      )
    }

    clickFirstTag("game_mode_card_SYNDICATE_WARS")
    assertTrue(
      "Locked Syndicate Wars tile must display LOCKED status",
      composeTestRule.onAllNodesWithText("LOCKED", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )

    // Verify locked 5-bay bottom dock remains completely unshifted
    HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
      val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
      val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
      val base = mainDockCenters.getValue(dockTag)
      assertTrue(
        "Active Rifts bottom dock bay '$dockTag' must remain unshifted",
        abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
      )
    }

    // Tab 2 THE CONDUIT opens The Conduit mission track cleanly
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("conduit_solo_track_right_bay", "conduit_mission_row_1"))

    // Tab 3 CUSTOM RIFTS remains intact
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("game_modes_right_custom_bay", "custom_join_code_input", "custom_btn_join_code"))

    // 5. Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and exclude non-Comms cockpit chrome & 2-tab stage",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-mdpi")
  fun activeRiftsThreeTabConduitSkirmishAndNoParityCopy_build434() {
    // 1. Version lockstep, BUILD #1 preservation, and Build #434 policy flags
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 434 (was $CURRENT_RIFT_BUILD_VERSION)", CURRENT_RIFT_BUILD_VERSION >= 434)
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertTrue("BUILD #1 changelog history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(
      "Build #434 policy flags must all be active and Subspace Comms excluded",
      HubUnifiedLayoutPolicy.ACTIVE_RIFTS_THREE_TAB_CONDUIT_ENABLED &&
        HubUnifiedLayoutPolicy.ACTIVE_RIFTS_BOTTOM_SUMMARY_STRIP_REMOVED &&
        HubUnifiedLayoutPolicy.SKIRMISH_RENAME_AND_1V1_TO_5V5_ENABLED &&
        HubUnifiedLayoutPolicy.PARITY_COPY_RESTRICTED_TO_TUTORIAL_AND_CODEX &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertEquals(
      "SKIRMISH_BRACKET_OPTIONS must be exactly [1, 2, 3, 5]",
      listOf(1, 2, 3, 5),
      SKIRMISH_BRACKET_OPTIONS,
    )
    assertEquals(
      "Active Rifts 3-tab labels must be MODES | THE CONDUIT | CUSTOM RIFTS",
      listOf("MODES", "THE CONDUIT", "CUSTOM RIFTS"),
      resolveSubScreenTabLabels(RiftHubSideBayMode.GAME_MODES_BAY),
    )
    assertEquals(
      "activeRiftsModeDisplayTitle must rename RIFT_SKIRMISH to Skirmish",
      "Skirmish",
      activeRiftsModeDisplayTitle(RankedGameMode.RIFT_SKIRMISH),
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_434",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val rootBounds = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertNoParityMarketingCopy(contextLabel: String) {
      listOf("100-point parity", "100-Point hull parity", "hull parity").forEach { forbidden ->
        assertTrue(
          "$contextLabel must NOT display '$forbidden' outside Tutorial & Tactical Codex",
          composeTestRule.onAllNodesWithText(forbidden, substring = true, ignoreCase = true, useUnmergedTree = true)
            .fetchSemanticsNodes()
            .isEmpty(),
        )
      }
    }

    // 2. Open Active Rifts and verify 3 equal-width >= 48dp tabs: MODES | THE CONDUIT | CUSTOM RIFTS
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "hub_unified_port_wing_stage",
        "sub_screen_two_tab_bar",
        "sub_screen_tab_0",
        "sub_screen_tab_1",
        "sub_screen_tab_2",
        "game_modes_left_ranked_bay",
        "active_rifts_mode_grid",
      ),
    )
    val tabBounds =
      listOf("sub_screen_tab_0", "sub_screen_tab_1", "sub_screen_tab_2").map { tag ->
        composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      }
    tabBounds.forEachIndexed { idx, rect ->
      assertTrue(
        "Active Rifts tab #$idx must meet >= 48dp height and equal width (h=${rect.height / capturedDensity}dp, dw=${abs(rect.width - tabBounds[0].width) / capturedDensity}dp)",
        rect.height / capturedDensity >= 47.5f &&
          abs(rect.width - tabBounds[0].width) <= 2.5f * capturedDensity,
      )
    }
    listOf("MODES", "THE CONDUIT", "CUSTOM RIFTS").forEach { tabText ->
      assertTrue(
        "Active Rifts 3-tab bar must show '$tabText'",
        composeTestRule.onAllNodesWithText(tabText, substring = false, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
      )
    }

    // 3. Verify bottom detail strip & inline Conduit banner are gone; all 8 PvP mode tiles fill 2x4 grid with >= 16dp bottom clearance
    assertTrue(
      "Active Rifts MODES tab must remove active_rifts_context_footer and active_rifts_open_conduit_btn",
      composeTestRule.onAllNodesWithTag("active_rifts_context_footer", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("active_rifts_open_conduit_btn", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val stageBounds =
      composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val leftInsetDp = (stageBounds.left - rootBounds.left) / capturedDensity
    assertTrue(
      "Active Rifts left camera-safe inset must remain >= 51.5dp (was ${leftInsetDp}dp)",
      leftInsetDp >= 51.5f,
    )

    val all8ModeTags =
      listOf(
        "game_mode_card_SECTOR_CONVERGENCE",
        "game_mode_card_FLUX_CORE",
        "game_mode_card_RIFT_SKIRMISH",
        "game_mode_card_RIFT_CONTROL",
        "game_mode_card_STASIS_BREACH",
        "game_mode_card_SYNDICATE_WARS",
        "game_mode_card_FRACTURE",
        "game_mode_card_RIFT_IGNITION",
      )
    all8ModeTags.forEach { modeTag ->
      val rect = composeTestRule.onAllNodesWithTag(modeTag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      assertTrue(
        "Active Rifts 2x4 tile '$modeTag' must be >= 48dp, expanded cleanly (>= 80dp tall), and >= 16dp above bottom dock (h=${rect.height / capturedDensity}dp)",
        rect.width / capturedDensity >= 47.5f &&
          rect.height / capturedDensity >= 80f &&
          rect.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
      )
    }

    // 4. Verify Skirmish rename & 1v1 / 2v2 / 3v3 / 5v5 brackets + zero "Rift Skirmish" + zero parity marketing copy
    assertTrue(
      "Active Rifts must display SKIRMISH and ZERO 'Rift Skirmish' text",
      composeTestRule.onAllNodesWithText("SKIRMISH", substring = false, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("Rift Skirmish", substring = true, ignoreCase = true, useUnmergedTree = true)
          .fetchSemanticsNodes()
          .isEmpty(),
    )
    clickFirstTag("game_mode_card_RIFT_SKIRMISH")
    assertTrue(
      "Skirmish Overwatch intel must show SKIRMISH with ZERO 'Rift Skirmish' wording",
      composeTestRule.onAllNodesWithText("Rift Skirmish", substring = true, ignoreCase = true, useUnmergedTree = true)
        .fetchSemanticsNodes()
        .isEmpty(),
    )
    assertNoParityMarketingCopy("Active Rifts Skirmish Overwatch intel")
    listOf("overwatch_mode_bracket_1", "overwatch_mode_bracket_2", "overwatch_mode_bracket_3", "overwatch_mode_bracket_5").forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val rect = node.boundsInRoot
      val nodeDens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val layoutHeightDp = node.size.height / nodeDens
      val visibleHeightDp = rect.height / nodeDens
      assertTrue(
        "Skirmish Overwatch bracket '$tag' must be >= 48dp tall (layout=${layoutHeightDp}dp, visible=${visibleHeightDp}dp, nodeDens=$nodeDens, capturedDens=$capturedDensity)",
        layoutHeightDp >= 47.5f && visibleHeightDp >= 47.5f,
      )
    }
    assertTrue(
      "Legacy 4v4 Skirmish bracket (overwatch_mode_bracket_4) must NOT exist",
      composeTestRule.onAllNodesWithTag("overwatch_mode_bracket_4", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    clickFirstTag("overwatch_mode_bracket_1")
    assertTrue(
      "Selecting 1v1 bracket must display 1V1 cleanly",
      composeTestRule.onAllNodesWithText("1V1", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )

    // 5. Switch to Tab 2 THE CONDUIT -> full-stage Conduit solo mission track & 0/10 floor status
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("conduit_solo_track_right_bay", "conduit_mission_row_1"))
    assertTrue(
      "Dedicated THE CONDUIT tab must display 0/10 progress and FLOOR 0/100 status",
      composeTestRule.onAllNodesWithText("0/10", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("FLOOR 0/100", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    val conduitStageBounds =
      composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "THE CONDUIT tab stage must keep >= 16dp clearance above bottom dock",
      conduitStageBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )

    // 6. Switch to Tab 3 CUSTOM RIFTS -> CREATE RIFT Skirmish shows 1v1, 2v2, 3v3, 5v5 (zero 4v4)
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("game_modes_right_custom_bay", "custom_join_code_input", "custom_btn_join_code"))
    clickFirstTag("custom_right_tab_1")
    clickFirstTag("hub_custom_base_mode_RIFT_SKIRMISH", scrollFirst = true)
    listOf("custom_create_bracket_1", "custom_create_bracket_2", "custom_create_bracket_3", "custom_create_bracket_5").forEach { tag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      assertAllVisibleTagsInsideRoot(listOf(tag))
    }
    assertTrue(
      "Custom Rifts Skirmish must NOT show legacy custom_create_bracket_4",
      composeTestRule.onAllNodesWithTag("custom_create_bracket_4", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    // 7. Verify Hangar Deck has zero parity marketing copy and locked 5-bay dock remains unshifted
    clickFirstTag("nexus_node_hangar_deck")
    assertNoParityMarketingCopy("Hangar Deck")
    HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
      val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
      val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
      val base = mainDockCenters.getValue(dockTag)
      assertTrue(
        "Bottom 5-bay dock bay '$dockTag' must remain unshifted",
        abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
      )
    }

    // 8. Subspace Comms remains 100% untouched
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain untouched and exclude non-Comms cockpit chrome & tab bar",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_unified_port_wing_stage", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun activeRiftsTransparentModeEmblemsAndFramelessTiles_build436() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val previousLowGraphics = RiftSpriteBaker.lowGraphicsMode

    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#436), and Build #436 policy invariants
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 436 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 436,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1 and BUILD #435",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 435 },
    )
    assertTrue(
      "Build #436 transparent emblem & frameless tile policy flags must be enabled",
      HubUnifiedLayoutPolicy.ACTIVE_RIFTS_TRANSPARENT_MODE_EMBLEMS_ENABLED &&
        HubUnifiedLayoutPolicy.ACTIVE_RIFTS_TILE_FILL_SHADING_REMOVED &&
        HubUnifiedLayoutPolicy.ACTIVE_RIFTS_TILE_FILL_ALPHA == 0f,
    )

    // 2. Verify all 8 RankedGameMode entries resolve to lossless transparent drawable-nodpi WebP resources
    val expectedDrawableNames =
      linkedMapOf(
        RankedGameMode.SECTOR_CONVERGENCE to "ic_mode_convergence_3d",
        RankedGameMode.FLUX_CORE to "ic_mode_flux_core_3d",
        RankedGameMode.RIFT_SKIRMISH to "ic_mode_skirmish_3d",
        RankedGameMode.RIFT_CONTROL to "ic_mode_rift_control_3d",
        RankedGameMode.STASIS_BREACH to "ic_mode_stasis_breach_3d",
        RankedGameMode.SYNDICATE_WARS to "ic_mode_syndicate_wars_3d",
        RankedGameMode.FRACTURE to "ic_mode_fracture_3d",
        RankedGameMode.RIFT_IGNITION to "ic_mode_rift_ignition_3d",
      )
    assertEquals("All 8 ranked modes must be mapped", 8, expectedDrawableNames.size)
    expectedDrawableNames.forEach { (mode, expectedResName) ->
      assertEquals(
        "Drawable name for $mode must match $expectedResName",
        expectedResName,
        activeRiftsModeDrawableName(mode),
      )
      val resId = context.resources.getIdentifier(expectedResName, "drawable", context.packageName)
      assertTrue("Drawable resource '$expectedResName' must exist in drawable-nodpi", resId != 0)
      val decoded = ActiveRiftsModeEmblemArtworkCache.resolveEmblemBitmap(context, mode)
      assertTrue("Decoded ImageBitmap for $mode ($expectedResName) must be non-null", decoded != null)
      val bmp = decoded!!.asAndroidBitmap()
      assertTrue("Decoded WebP for $mode must have positive dimensions", bmp.width > 0 && bmp.height > 0)
      val cornerAlpha = (bmp.getPixel(0, 0) ushr 24) and 0xFF
      assertEquals("WebP emblem for $mode must preserve transparent corner alpha (0)", 0, cornerAlpha)
      // Verify caching returns the exact same ImageBitmap instance on repeat lookup (zero per-frame allocations)
      val cachedAgain = ActiveRiftsModeEmblemArtworkCache.resolveEmblemBitmap(context, mode)
      assertTrue("ActiveRiftsModeEmblemArtworkCache must return cached instance for $mode", cachedAgain === decoded)
    }

    // 3. Render Hub -> Active Rifts on 960x540 and verify all 8 mode tiles display WebP emblems cleanly,
    //    keep >= 48dp touch targets & >= 16dp bottom dock clearance, and fall back cleanly when Low Graphics is active
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f
    val samplePilots = buildSamplePilots()
    val sampleInstances = buildSampleOverwatchInstances()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()

    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "PULSAR",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "1820",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_436",
              syndicateTag = "VEX",
              syndicateName = "VEX VANGUARD",
              activeShipId = 1,
              bestShipId = 1,
              riftShards = 999L,
              unreadCommsCount = 1,
              currentUserId = "pilot_1",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              liveResonance = 1820,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = true,
              cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      val dockDriftTolPx = 1.5f * capturedDensity
      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
          val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }

      // Open Active Rifts
      clickFirstTag("nexus_scoop_window_identifier")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "sub_screen_tab_0",
          "sub_screen_tab_1",
          "sub_screen_tab_2",
          "active_rifts_mode_grid",
          "nexus_node_helm_systems",
        ),
      )

      val dockBounds =
        composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

      expectedDrawableNames.keys.forEach { mode ->
        val cardTag = "game_mode_card_${mode.name}"
        val webpEmblemTag = "active_rifts_mode_emblem_webp_${mode.name}"
        val fallbackEmblemTag = "active_rifts_mode_emblem_fallback_${mode.name}"
        assertAllVisibleTagsInsideRoot(listOf(cardTag, webpEmblemTag))
        assertTrue(
          "Normal graphics mode must render transparent WebP emblem (not fallback) for $mode",
          composeTestRule.onAllNodesWithTag(fallbackEmblemTag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
        )
        val cardBounds = composeTestRule.onAllNodesWithTag(cardTag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        val emblemBounds = composeTestRule.onAllNodesWithTag(webpEmblemTag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Tile '$cardTag' must stay >= 48dp, >= 80dp tall, and >= 16dp above bottom dock",
          cardBounds.width / capturedDensity >= 47.5f &&
            cardBounds.height / capturedDensity >= 80f &&
            cardBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
        )
        assertTrue(
          "Transparent WebP emblem for $mode must fit cleanly inside its tile bounds with crisp padding",
          emblemBounds.left >= cardBounds.left - 1f &&
            emblemBounds.right <= cardBounds.right + 1f &&
            emblemBounds.top >= cardBounds.top - 1f &&
            emblemBounds.bottom <= cardBounds.bottom + 1f &&
            emblemBounds.width / capturedDensity >= 40f,
        )
      }

      // Clicking Skirmish shows its WebP emblem in Overwatch intel while keeping 1v1..5v5 brackets unclipped
      clickFirstTag("game_mode_card_RIFT_SKIRMISH")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "overwatch_mode_emblem_webp_RIFT_SKIRMISH",
          "overwatch_mode_bracket_1",
          "overwatch_mode_bracket_2",
          "overwatch_mode_bracket_3",
          "overwatch_mode_bracket_5",
        ),
      )

      // Verify 5-bay bottom dock remains unshifted on Active Rifts
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "Bottom 5-bay dock bay '$dockTag' must remain unshifted on Active Rifts",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }

      // Verify Low Graphics fallback cleanly swaps all 8 mode tiles and Overwatch inspect to procedural fallback
      composeTestRule.runOnUiThread {
        RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      }
      settleUi()
      expectedDrawableNames.keys.forEach { mode ->
        val fallbackEmblemTag = "active_rifts_mode_emblem_fallback_${mode.name}"
        val webpEmblemTag = "active_rifts_mode_emblem_webp_${mode.name}"
        assertAllVisibleTagsInsideRoot(listOf(fallbackEmblemTag))
        assertTrue(
          "Low Graphics mode must fall back cleanly from WebP to procedural emblem for $mode",
          composeTestRule.onAllNodesWithTag(webpEmblemTag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
        )
      }
      assertAllVisibleTagsInsideRoot(listOf("overwatch_mode_emblem_fallback_RIFT_SKIRMISH"))

      // Restoring Normal graphics swaps all 8 mode tiles back to transparent WebP emblems cleanly
      composeTestRule.runOnUiThread {
        RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      }
      settleUi()
      expectedDrawableNames.keys.forEach { mode ->
        assertAllVisibleTagsInsideRoot(listOf("active_rifts_mode_emblem_webp_${mode.name}"))
      }

      // Verify Subspace Comms remains untouched
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(previousLowGraphics)
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun conduitAndCustomRiftsFloatingBorderlessStage_build437() {
    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#437), and Build #437 policy invariants
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 437 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 437,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1 and BUILD #436",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 436 },
    )
    assertTrue(
      "Build #437 floating borderless Conduit & Custom Rifts policy flags must be enabled",
      HubUnifiedLayoutPolicy.CONDUIT_FLOATING_BORDERLESS_ROWS_ENABLED &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_FLOATING_BORDERLESS_STAGE_ENABLED &&
        HubUnifiedLayoutPolicy.CONDUIT_AND_CUSTOM_HEAVY_CARD_BOXES_REMOVED &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_OVERWATCH_DYNAMIC_SYNC_ENABLED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val samplePublicRooms =
      listOf(
        CustomGameConfig(
          instanceId = "custom_437_room_1",
          title = "NEBULA SKIRMISH OPEN",
          hostCallsign = "VANGUARD_ALPHA",
          baseMode = RankedGameMode.RIFT_SKIRMISH,
          teamSizeBracket = 3,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 85,
          roomCode = "XYZ789",
          privateRoom = false,
          hostUid = "other_pilot",
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_437",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            publicCustomGames = samplePublicRooms,
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertDockUnshifted(stageLabel: String) {
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "Bottom 5-bay dock '$dockTag' must remain unshifted on $stageLabel",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
    }

    // 2. Open Active Rifts -> Tab 2 THE CONDUIT: verify floating mission rows, dock clearance, scrolling M04+,
    //    and unclipped right-side Overwatch brief + hull preview + >= 48dp LAUNCH MISSION >>
    clickFirstTag("nexus_scoop_window_identifier")
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "conduit_solo_track_right_bay",
        "conduit_mission_list",
        "conduit_mission_row_1",
        "overwatch_conduit_mission_brief",
        "overwatch_conduit_live_weapon_preview",
        "overwatch_conduit_launch_btn",
      ),
    )
    assertTrue(
      "THE CONDUIT must display 0/10 progress, FLOOR 0/100, 0 PVP RISK, and +10 FLOOR reward",
      composeTestRule.onAllNodesWithText("0/10", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("FLOOR 0/100", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("0 PVP RISK", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("+10 FLOOR", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val conduitListBounds =
      composeTestRule.onAllNodesWithTag("conduit_mission_list", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "THE CONDUIT mission list must stay cleanly bounded >= 16dp above the 5-bay bottom dock",
      conduitListBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    listOf("conduit_mission_row_1", "conduit_mission_row_2", "conduit_mission_row_3", "conduit_mission_row_4").forEach { rowTag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(rowTag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      settleUi()
      val node = composeTestRule.onAllNodesWithTag(rowTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "Conduit floating mission row '$rowTag' must meet >= 48dp touch height and stay above dock (h=${node.size.height / dens}dp)",
        node.size.height / dens >= 47.5f &&
          node.boundsInRoot.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
      )
    }
    // Select M04 and verify Overwatch mission brief + >= 48dp LAUNCH MISSION >> button stay unclipped
    clickFirstTag("conduit_mission_row_4")
    val launchBtnNode =
      composeTestRule.onAllNodesWithTag("overwatch_conduit_launch_btn", useUnmergedTree = true).fetchSemanticsNodes().first()
    val launchDens = launchBtnNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Overwatch LAUNCH MISSION >> button must meet >= 48dp unclipped touch target (layout=${launchBtnNode.size.height / launchDens}dp, visible=${launchBtnNode.boundsInRoot.height / launchDens}dp)",
      launchBtnNode.size.height / launchDens >= 47.5f &&
        launchBtnNode.boundsInRoot.height / launchDens >= 47.5f,
    )
    assertTrue(
      "Selecting M04 must update the right Overwatch brief to M04",
      composeTestRule.onAllNodesWithText("M04/10", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    assertDockUnshifted("THE CONDUIT")

    // 3. Switch to Tab 3 CUSTOM RIFTS: verify floating borderless Public Browser, dynamic Overwatch sync,
    //    >= 48dp controls, >= 16dp dock clearance, and Create Rift Overwatch sync
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "game_modes_right_custom_bay",
        "active_rifts_open_stage_right_content",
        "custom_right_tab_0",
        "custom_right_tab_1",
        "custom_join_code_input",
        "custom_btn_join_code",
        "custom_public_room_custom_437_room_1",
      ),
    )
    val customStageBounds =
      composeTestRule.onAllNodesWithTag("game_modes_right_custom_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "CUSTOM RIFTS stage must stay cleanly bounded >= 16dp above the 5-bay bottom dock",
      customStageBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    assertTrue(
      "CUSTOM RIFTS tab must dynamically sync right Overwatch header & live browser intel",
      composeTestRule.onAllNodesWithText("CUSTOM RIFTS • BROWSER", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("1 LIVE ROOM", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    listOf("custom_right_tab_0", "custom_right_tab_1", "custom_btn_join_code", "custom_public_room_custom_437_room_1").forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "CUSTOM RIFTS control '$tag' must meet >= 48dp touch bounds (was ${node.size.width / dens}x${node.size.height / dens}dp)",
        node.size.width / dens >= 47.5f && node.size.height / dens >= 47.5f,
      )
    }

    // Switch to CREATE RIFT and verify Overwatch intel dynamically updates to CREATE mode
    clickFirstTag("custom_right_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "custom_toggle_privacy",
        "custom_room_title_input",
        "hub_custom_base_mode_RIFT_SKIRMISH",
      ),
    )
    assertTrue(
      "CREATE RIFT sub-tab must dynamically sync Overwatch intel to CUSTOM RIFTS • CREATE",
      composeTestRule.onAllNodesWithText("CUSTOM RIFTS • CREATE", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    runCatching {
      composeTestRule.onAllNodesWithTag("hub_btn_quick_create_custom", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    val createBtnNode =
      composeTestRule.onAllNodesWithTag("hub_btn_quick_create_custom", useUnmergedTree = true).fetchSemanticsNodes().first()
    val createDens = createBtnNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Floating CREATE RIFT >> CTA must meet >= 48dp touch height",
      createBtnNode.size.height / createDens >= 47.5f,
    )
    assertDockUnshifted("CUSTOM RIFTS")

    // 4. Verify Subspace Comms remains 100% untouched & zero banned copy/emojis
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun conduitAndCustomRiftsTranslucentCards_build438() {
    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#438), and Build #438 translucent card policy invariants
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 438 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 438,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1 and BUILD #437",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 437 },
    )
    assertTrue(
      "Build #438 translucent floating card policy flags must be enabled with low-alpha nebula-showing backing",
      HubUnifiedLayoutPolicy.CONDUIT_TRANSLUCENT_FLOATING_CARDS_ENABLED &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_TRANSLUCENT_FLOATING_CARDS_ENABLED &&
        HubUnifiedLayoutPolicy.CONDUIT_DEBUG_CORNER_BRACKETS_REMOVED &&
        HubUnifiedLayoutPolicy.TRANSLUCENT_CARD_MAX_BACKING_ALPHA <= 0.35f &&
        HubUnifiedLayoutPolicy.ACTIVE_RIFTS_TRANSPARENT_MODE_EMBLEMS_ENABLED &&
        HubUnifiedLayoutPolicy.ACTIVE_RIFTS_TILE_FILL_SHADING_REMOVED &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_OVERWATCH_DYNAMIC_SYNC_ENABLED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val samplePublicRooms =
      listOf(
        CustomGameConfig(
          instanceId = "custom_438_room_1",
          title = "FRACTURE GLASS ARENA",
          hostCallsign = "VANGUARD_438",
          baseMode = RankedGameMode.FRACTURE,
          teamSizeBracket = 5,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 90,
          roomCode = "RFT438",
          privateRoom = false,
          hostUid = "pilot_1",
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_438",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            publicCustomGames = samplePublicRooms,
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertDockUnshifted(stageLabel: String) {
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "Bottom 5-bay dock '$dockTag' must remain unshifted on $stageLabel",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
    }

    // 2. Open Active Rifts -> verify MODES frameless 2x4 grid remains intact
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "game_mode_card_SECTOR_CONVERGENCE",
        "game_mode_card_FRACTURE",
      ),
    )

    // 3. Switch to Tab 2 THE CONDUIT: verify M01-M10 translucent cards, >= 16dp dock clearance,
    //    >= 48dp touch targets, scrolling to M05, and unclipped Overwatch brief + LAUNCH MISSION >>
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "conduit_solo_track_right_bay",
        "conduit_mission_list",
        "conduit_mission_row_1",
        "overwatch_conduit_mission_brief",
        "overwatch_conduit_live_weapon_preview",
        "overwatch_conduit_launch_btn",
      ),
    )
    assertTrue(
      "THE CONDUIT translucent cards must display 0/10 progress, 0 PVP RISK, and +10 FLOOR rewards",
      composeTestRule.onAllNodesWithText("0/10", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("0 PVP RISK", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("+10 FLOOR", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val conduitListBounds =
      composeTestRule.onAllNodesWithTag("conduit_mission_list", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "THE CONDUIT translucent card list must stay >= 16dp above the 5-bay bottom dock",
      conduitListBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    listOf("conduit_mission_row_1", "conduit_mission_row_2", "conduit_mission_row_3", "conduit_mission_row_5").forEach { rowTag ->
      runCatching {
        composeTestRule.onAllNodesWithTag(rowTag, useUnmergedTree = true).onFirst().performScrollTo()
      }
      settleUi()
      val node = composeTestRule.onAllNodesWithTag(rowTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "Conduit translucent card '$rowTag' must meet >= 48dp touch height and stay above dock (h=${node.size.height / dens}dp)",
        node.size.height / dens >= 47.5f &&
          node.boundsInRoot.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
      )
    }
    clickFirstTag("conduit_mission_row_5")
    val launchBtnNode =
      composeTestRule.onAllNodesWithTag("overwatch_conduit_launch_btn", useUnmergedTree = true).fetchSemanticsNodes().first()
    val launchDens = launchBtnNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Overwatch LAUNCH MISSION >> button must stay >= 48dp unclipped (layout=${launchBtnNode.size.height / launchDens}dp, visible=${launchBtnNode.boundsInRoot.height / launchDens}dp)",
      launchBtnNode.size.height / launchDens >= 47.5f &&
        launchBtnNode.boundsInRoot.height / launchDens >= 47.5f,
    )
    assertTrue(
      "Selecting M05 translucent card must sync Overwatch brief to M05/10",
      composeTestRule.onAllNodesWithText("M05/10", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    assertDockUnshifted("THE CONDUIT (BUILD 438)")

    // 4. Switch to Tab 3 CUSTOM RIFTS: verify translucent Public Browser, room code input, Join,
    //    live room card + host Delete card, Create Rift cards, Overwatch sync, and dock clearance
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "game_modes_right_custom_bay",
        "active_rifts_open_stage_right_content",
        "custom_right_tab_0",
        "custom_right_tab_1",
        "custom_join_code_input",
        "custom_btn_join_code",
        "custom_public_room_custom_438_room_1",
        "custom_delete_room_custom_438_room_1",
      ),
    )
    val customStageBounds =
      composeTestRule.onAllNodesWithTag("game_modes_right_custom_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "CUSTOM RIFTS translucent card stage must stay >= 16dp above the 5-bay bottom dock",
      customStageBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    assertTrue(
      "CUSTOM RIFTS browser must dynamically sync right Overwatch header & room count",
      composeTestRule.onAllNodesWithText("CUSTOM RIFTS • BROWSER", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        composeTestRule.onAllNodesWithText("1 LIVE ROOM", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    listOf(
      "custom_right_tab_0",
      "custom_right_tab_1",
      "custom_btn_join_code",
      "custom_public_room_custom_438_room_1",
      "custom_delete_room_custom_438_room_1",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "CUSTOM RIFTS translucent card control '$tag' must meet >= 48dp touch bounds (was ${node.size.width / dens}x${node.size.height / dens}dp)",
        node.size.width / dens >= 47.5f && node.size.height / dens >= 47.5f,
      )
    }

    clickFirstTag("custom_right_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "custom_toggle_privacy",
        "custom_room_title_input",
        "hub_custom_base_mode_RIFT_SKIRMISH",
      ),
    )
    runCatching {
      composeTestRule.onAllNodesWithTag("hub_custom_base_mode_FRACTURE", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    assertTrue(
      "FRACTURE base mode translucent card must be reachable inside Create Rift",
      composeTestRule.onAllNodesWithTag("hub_custom_base_mode_FRACTURE", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    assertTrue(
      "CREATE RIFT translucent cards must dynamically sync Overwatch intel to CUSTOM RIFTS • CREATE",
      composeTestRule.onAllNodesWithText("CUSTOM RIFTS • CREATE", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
    )
    runCatching {
      composeTestRule.onAllNodesWithTag("hub_btn_quick_create_custom", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    val createBtnNode =
      composeTestRule.onAllNodesWithTag("hub_btn_quick_create_custom", useUnmergedTree = true).fetchSemanticsNodes().first()
    val createDens = createBtnNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "CREATE RIFT >> translucent action card must meet >= 48dp touch height",
      createBtnNode.size.height / createDens >= 47.5f,
    )
    assertDockUnshifted("CUSTOM RIFTS (BUILD 438)")

    // 5. Verify Subspace Comms remains 100% untouched & zero banned copy/emojis
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun conduitAndCustomRiftsForcedSpacedCards_build439() {
    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#439), and Build #439 forced card spacing policy invariants
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 439 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 439,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1 and BUILD #438",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 438 },
    )
    assertTrue(
      "Build #439 forced spaced translucent card policy flags must be enabled",
      HubUnifiedLayoutPolicy.CONDUIT_FORCED_SPACED_CARDS_ENABLED &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_FORCED_SPACED_CARDS_ENABLED &&
        HubUnifiedLayoutPolicy.CONDUIT_CARD_VERTICAL_SPACING_DP >= 8f &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_CARD_VERTICAL_SPACING_DP >= 8f &&
        HubUnifiedLayoutPolicy.TRANSLUCENT_CARD_CORNER_RADIUS_DP >= 8f &&
        HubUnifiedLayoutPolicy.CONDUIT_DEBUG_CORNER_BRACKETS_REMOVED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val samplePublicRooms =
      listOf(
        CustomGameConfig(
          instanceId = "custom_439_room_1",
          title = "NEBULA GLASS DUEL",
          hostCallsign = "VANGUARD_439",
          baseMode = RankedGameMode.RIFT_SKIRMISH,
          teamSizeBracket = 2,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 90,
          roomCode = "RFT439",
          privateRoom = false,
          hostUid = "pilot_1",
        ),
        CustomGameConfig(
          instanceId = "custom_439_room_2",
          title = "FRACTURE CORE CLASH",
          hostCallsign = "ORION_WING",
          baseMode = RankedGameMode.FRACTURE,
          teamSizeBracket = 5,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 100,
          roomCode = "FRC439",
          privateRoom = false,
          hostUid = "pilot_2",
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_439",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            publicCustomGames = samplePublicRooms,
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertDockUnshifted(stageLabel: String) {
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "Bottom 5-bay dock '$dockTag' must remain unshifted on $stageLabel",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
    }

    // 2. Open Active Rifts -> Tab 2 THE CONDUIT: measure actual vertical spacing between M01..M03 cards (>= 7.5dp)
    clickFirstTag("nexus_scoop_window_identifier")
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "conduit_solo_track_right_bay",
        "conduit_mission_list",
        "conduit_mission_row_1",
        "conduit_mission_row_2",
        "overwatch_conduit_mission_brief",
        "overwatch_conduit_launch_btn",
      ),
    )
    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val conduitListBounds =
      composeTestRule.onAllNodesWithTag("conduit_mission_list", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "THE CONDUIT spaced card list must stay >= 16dp above the 5-bay bottom dock",
      conduitListBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    val m1Node = composeTestRule.onAllNodesWithTag("conduit_mission_row_1", useUnmergedTree = true).fetchSemanticsNodes().first()
    val m2Node = composeTestRule.onAllNodesWithTag("conduit_mission_row_2", useUnmergedTree = true).fetchSemanticsNodes().first()
    val m3NodeInitial = composeTestRule.onAllNodesWithTag("conduit_mission_row_3", useUnmergedTree = true).fetchSemanticsNodes().first()
    val cardDens = m1Node.layoutInfo.density.density.coerceAtLeast(0.5f)
    val m1ToM2HorizontalGapDp = (m2Node.positionInRoot.x - (m1Node.positionInRoot.x + m1Node.size.width)) / cardDens
    val m1ToM3VerticalGapDp = (m3NodeInitial.positionInRoot.y - (m1Node.positionInRoot.y + m1Node.size.height)) / cardDens
    assertTrue(
      "THE CONDUIT floating card grid must have >= 7.5dp horizontal (M01->M02=${m1ToM2HorizontalGapDp}dp) and vertical (M01->M03=${m1ToM3VerticalGapDp}dp) nebula gaps",
      m1ToM2HorizontalGapDp >= 7.5f && m1ToM3VerticalGapDp >= 7.5f,
    )
    assertTrue(
      "THE CONDUIT M01 & M02 cards must meet >= 48dp touch height",
      m1Node.size.height / cardDens >= 47.5f && m2Node.size.height / cardDens >= 47.5f,
    )
    // Verify M03 also scrolls cleanly with >= 48dp target and stays above bottom dock
    runCatching {
      composeTestRule.onAllNodesWithTag("conduit_mission_row_3", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    val m3Node = composeTestRule.onAllNodesWithTag("conduit_mission_row_3", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "THE CONDUIT M03 card must meet >= 48dp touch height and stay above bottom dock",
      m3Node.size.height / cardDens >= 47.5f &&
        m3Node.boundsInRoot.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    val launchBtnNode =
      composeTestRule.onAllNodesWithTag("overwatch_conduit_launch_btn", useUnmergedTree = true).fetchSemanticsNodes().first()
    val launchDens = launchBtnNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Overwatch LAUNCH MISSION >> must stay >= 48dp unclipped",
      launchBtnNode.size.height / launchDens >= 47.5f && launchBtnNode.boundsInRoot.height / launchDens >= 47.5f,
    )
    assertDockUnshifted("THE CONDUIT (BUILD 439)")

    // 3. Switch to Tab 3 CUSTOM RIFTS: measure actual >= 7.5dp vertical gaps between action/input & live room cards
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "game_modes_right_custom_bay",
        "custom_right_tab_0",
        "custom_right_tab_1",
        "custom_join_code_input",
        "custom_btn_join_code",
        "custom_public_room_custom_439_room_1",
        "custom_delete_room_custom_439_room_1",
      ),
    )
    val customStageBounds =
      composeTestRule.onAllNodesWithTag("game_modes_right_custom_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "CUSTOM RIFTS spaced card stage must stay >= 16dp above the 5-bay bottom dock",
      customStageBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    val tab0Node = composeTestRule.onAllNodesWithTag("custom_right_tab_0", useUnmergedTree = true).fetchSemanticsNodes().first()
    val joinBtnNode = composeTestRule.onAllNodesWithTag("custom_btn_join_code", useUnmergedTree = true).fetchSemanticsNodes().first()
    val room1Node = composeTestRule.onAllNodesWithTag("custom_public_room_custom_439_room_1", useUnmergedTree = true).fetchSemanticsNodes().first()
    val customDens = room1Node.layoutInfo.density.density.coerceAtLeast(0.5f)
    val tabToJoinGapDp = (joinBtnNode.positionInRoot.y - (tab0Node.positionInRoot.y + tab0Node.size.height)) / customDens
    val joinToRoom1GapDp = (room1Node.positionInRoot.y - (joinBtnNode.positionInRoot.y + joinBtnNode.size.height)) / customDens
    assertTrue(
      "CUSTOM RIFTS sub-tabs -> join row must have >= 7.5dp vertical spacing (was ${tabToJoinGapDp}dp)",
      tabToJoinGapDp >= 7.5f,
    )
    assertTrue(
      "CUSTOM RIFTS join row -> room 1 card must have >= 7.5dp vertical spacing (was ${joinToRoom1GapDp}dp)",
      joinToRoom1GapDp >= 7.5f,
    )
    runCatching {
      composeTestRule.onAllNodesWithTag("custom_public_room_custom_439_room_2", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    val room1AfterScroll = composeTestRule.onAllNodesWithTag("custom_public_room_custom_439_room_1", useUnmergedTree = true).fetchSemanticsNodes().first()
    val room2AfterScroll = composeTestRule.onAllNodesWithTag("custom_public_room_custom_439_room_2", useUnmergedTree = true).fetchSemanticsNodes().first()
    val room1ToRoom2GapDp = (room2AfterScroll.positionInRoot.y - (room1AfterScroll.positionInRoot.y + room1AfterScroll.size.height)) / customDens
    assertTrue(
      "CUSTOM RIFTS room 1 -> room 2 cards must have >= 7.5dp vertical spacing (was ${room1ToRoom2GapDp}dp)",
      room1ToRoom2GapDp >= 7.5f,
    )
    listOf(
      "custom_right_tab_0",
      "custom_right_tab_1",
      "custom_btn_join_code",
      "custom_public_room_custom_439_room_1",
      "custom_delete_room_custom_439_room_1",
      "custom_public_room_custom_439_room_2",
    ).forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "CUSTOM RIFTS spaced card '$tag' must meet >= 48dp touch bounds (was ${node.size.width / dens}x${node.size.height / dens}dp)",
        node.size.width / dens >= 47.5f && node.size.height / dens >= 47.5f,
      )
    }
    assertDockUnshifted("CUSTOM RIFTS (BUILD 439)")

    // 4. Verify Subspace Comms remains 100% untouched & zero banned copy/emojis
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun activeRiftsConduitAndCustomFloatingModeCards_build440() {
    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#440), and Build #440 floating mode-card policy flags
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 440 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 440,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1 and BUILD #439",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 439 },
    )
    assertTrue(
      "Build #440 floating mode-card grid & policy flags must be enabled",
      HubUnifiedLayoutPolicy.CONDUIT_TWO_COLUMN_FLOATING_MODE_CARD_GRID_ENABLED &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_FLOATING_MODE_CARDS_ENABLED &&
        HubUnifiedLayoutPolicy.CONDUIT_FLOATING_CARD_COLUMNS == 2 &&
        HubUnifiedLayoutPolicy.CONDUIT_CARD_VERTICAL_SPACING_DP >= 8f &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_CARD_VERTICAL_SPACING_DP >= 8f &&
        HubUnifiedLayoutPolicy.ACTIVE_RIFTS_TRANSPARENT_MODE_EMBLEMS_ENABLED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val samplePublicRooms =
      listOf(
        CustomGameConfig(
          instanceId = "custom_440_room_1",
          title = "CONVERGENCE FLOATING ARENA",
          hostCallsign = "VANGUARD_440",
          baseMode = RankedGameMode.SECTOR_CONVERGENCE,
          teamSizeBracket = 0,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 85,
          roomCode = "RFT440",
          privateRoom = false,
          hostUid = "pilot_1",
        ),
        CustomGameConfig(
          instanceId = "custom_440_room_2",
          title = "SKIRMISH WING DUEL",
          hostCallsign = "PULSAR_ACE",
          baseMode = RankedGameMode.RIFT_SKIRMISH,
          teamSizeBracket = 2,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 100,
          roomCode = "SKR440",
          privateRoom = false,
          hostUid = "pilot_2",
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_440",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            publicCustomGames = samplePublicRooms,
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertDockUnshifted(stageLabel: String) {
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "Bottom 5-bay dock '$dockTag' must remain unshifted on $stageLabel",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
    }

    // 2. Open Active Rifts -> verify MODES 2x4 frameless floating cards stay intact
    clickFirstTag("nexus_scoop_window_identifier")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_cockpit_perimeter_frame",
        "nexus_node_helm_systems",
        "game_mode_card_SECTOR_CONVERGENCE",
        "game_mode_card_FRACTURE",
      ),
    )

    // 3. Tab 2 THE CONDUIT: verify 2-column floating mode-card grid (M01|M02 on row 1, M03|M04 on row 2),
    //    >= 7.5dp horizontal & vertical gaps, >= 48dp touch bounds, >= 16dp dock clearance, & unclipped Overwatch launch
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "conduit_solo_track_right_bay",
        "conduit_mission_list",
        "conduit_mission_row_1",
        "conduit_mission_row_2",
        "conduit_mission_row_3",
        "conduit_mission_row_4",
        "overwatch_conduit_mission_brief",
        "overwatch_conduit_launch_btn",
      ),
    )
    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val conduitListBounds =
      composeTestRule.onAllNodesWithTag("conduit_mission_list", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "THE CONDUIT 2-column floating card grid must stay >= 16dp above the 5-bay bottom dock",
      conduitListBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    val m1 = composeTestRule.onAllNodesWithTag("conduit_mission_row_1", useUnmergedTree = true).fetchSemanticsNodes().first()
    val m2 = composeTestRule.onAllNodesWithTag("conduit_mission_row_2", useUnmergedTree = true).fetchSemanticsNodes().first()
    val m3 = composeTestRule.onAllNodesWithTag("conduit_mission_row_3", useUnmergedTree = true).fetchSemanticsNodes().first()
    val m4 = composeTestRule.onAllNodesWithTag("conduit_mission_row_4", useUnmergedTree = true).fetchSemanticsNodes().first()
    val dens = m1.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "M01 & M02 must sit side-by-side in row 1 of the 2-column Conduit floating card grid",
      abs(m1.positionInRoot.y - m2.positionInRoot.y) <= 2f * dens &&
        (m2.positionInRoot.x - (m1.positionInRoot.x + m1.size.width)) / dens >= 7.5f,
    )
    assertTrue(
      "M03 & M04 must sit side-by-side in row 2 with >= 7.5dp vertical gap below row 1",
      abs(m3.positionInRoot.y - m4.positionInRoot.y) <= 2f * dens &&
        (m3.positionInRoot.y - (m1.positionInRoot.y + m1.size.height)) / dens >= 7.5f,
    )
    listOf(m1, m2, m3, m4).forEachIndexed { idx, node ->
      assertTrue(
        "Conduit floating card M0${idx + 1} must meet >= 48dp touch bounds",
        node.size.width / dens >= 47.5f && node.size.height / dens >= 47.5f,
      )
    }
    clickFirstTag("conduit_mission_row_4")
    val launchNode =
      composeTestRule.onAllNodesWithTag("overwatch_conduit_launch_btn", useUnmergedTree = true).fetchSemanticsNodes().first()
    val launchDens = launchNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Selecting M04 card must sync Overwatch brief to M04/10 and keep >= 48dp LAUNCH MISSION >> unclipped",
      composeTestRule.onAllNodesWithText("M04/10", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
        launchNode.size.height / launchDens >= 47.5f &&
        launchNode.boundsInRoot.height / launchDens >= 47.5f,
    )
    assertDockUnshifted("THE CONDUIT (BUILD 440)")

    // 4. Tab 3 CUSTOM RIFTS: verify low-alpha floating cards in Public Browser & 2-column floating toggle cards in Create Rift
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "game_modes_right_custom_bay",
        "custom_right_tab_0",
        "custom_right_tab_1",
        "custom_join_code_input",
        "custom_btn_join_code",
        "custom_public_room_custom_440_room_1",
        "custom_delete_room_custom_440_room_1",
      ),
    )
    val customBounds =
      composeTestRule.onAllNodesWithTag("game_modes_right_custom_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "CUSTOM RIFTS floating cards must stay >= 16dp above the 5-bay bottom dock",
      customBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
    )
    clickFirstTag("custom_right_tab_1")
    runCatching {
      composeTestRule.onAllNodesWithTag("custom_toggle_allow_squadrons_ffa", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    val ffaToggle =
      composeTestRule.onAllNodesWithTag("custom_toggle_allow_squadrons_ffa", useUnmergedTree = true).fetchSemanticsNodes().first()
    val hostToggle =
      composeTestRule.onAllNodesWithTag("custom_toggle_host_broadcast_physics", useUnmergedTree = true).fetchSemanticsNodes().first()
    val toggleDens = ffaToggle.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Create Rift toggle cards must render side-by-side as floating cards with >= 7.5dp gap and >= 48dp height",
      abs(ffaToggle.positionInRoot.y - hostToggle.positionInRoot.y) <= 2f * toggleDens &&
        (hostToggle.positionInRoot.x - (ffaToggle.positionInRoot.x + ffaToggle.size.width)) / toggleDens >= 7.5f &&
        ffaToggle.size.height / toggleDens >= 47.5f &&
        hostToggle.size.height / toggleDens >= 47.5f,
    )
    assertDockUnshifted("CUSTOM RIFTS (BUILD 440)")

    // 5. Verify Subspace Comms remains 100% untouched & zero banned copy/emojis
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun activeRiftsConduitAndCustomFramelessModesPresentation_build441() {
    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#441), and Build #441 frameless policy flags
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 441 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 441,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1 and BUILD #440",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 440 },
    )
    assertTrue(
      "Build #441 frameless floating presentation policy flags must be enabled",
      HubUnifiedLayoutPolicy.CONDUIT_FRAMELESS_FLOATING_TILES_ENABLED &&
        HubUnifiedLayoutPolicy.CUSTOM_RIFTS_FRAMELESS_FLOATING_PRESENTATION_ENABLED &&
        HubUnifiedLayoutPolicy.CONDUIT_AND_CUSTOM_TILE_FILL_ALPHA == 0f &&
        HubUnifiedLayoutPolicy.CONDUIT_AND_CUSTOM_FOUR_SIDE_BORDER_REMOVED &&
        HubUnifiedLayoutPolicy.CONDUIT_FLOATING_CARD_COLUMNS == 2 &&
        HubUnifiedLayoutPolicy.ACTIVE_RIFTS_TILE_FILL_ALPHA == 0f &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val samplePublicRooms =
      listOf(
        CustomGameConfig(
          instanceId = "custom_441_room_1",
          title = "NEBULA FRAMELESS ARENA",
          hostCallsign = "VANGUARD_441",
          baseMode = RankedGameMode.SECTOR_CONVERGENCE,
          teamSizeBracket = 0,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 90,
          roomCode = "RFT441",
          privateRoom = false,
          hostUid = "pilot_1",
        ),
        CustomGameConfig(
          instanceId = "custom_441_room_2",
          title = "SKIRMISH OPEN SKY",
          hostCallsign = "ORION_WING",
          baseMode = RankedGameMode.RIFT_SKIRMISH,
          teamSizeBracket = 3,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 100,
          roomCode = "SKR441",
          privateRoom = false,
          hostUid = "pilot_2",
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f
    val priorLowGraphics = RiftSpriteBaker.lowGraphicsMode

    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "PULSAR",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "1820",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_441",
              syndicateTag = "VEX",
              syndicateName = "VEX VANGUARD",
              activeShipId = 1,
              bestShipId = 1,
              riftShards = 999L,
              unreadCommsCount = 1,
              currentUserId = "pilot_1",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              liveResonance = 1820,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              publicCustomGames = samplePublicRooms,
              isNetworkOnline = true,
              cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      val dockDriftTolPx = 1.5f * capturedDensity
      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
          val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }

      fun assertDockUnshifted(stageLabel: String) {
        HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
          val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
          val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
          val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
          val base = mainDockCenters.getValue(dockTag)
          assertTrue(
            "Bottom 5-bay dock '$dockTag' must remain unshifted on $stageLabel",
            abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
          )
        }
      }

      // 2. Open Active Rifts -> Tab 2 THE CONDUIT: verify centered frameless floating tiles with large ship emblems
      clickFirstTag("nexus_scoop_window_identifier")
      clickFirstTag("sub_screen_tab_1")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hub_cockpit_perimeter_frame",
          "nexus_node_helm_systems",
          "conduit_solo_track_right_bay",
          "conduit_mission_list",
          "conduit_mission_row_1",
          "conduit_mission_row_2",
          "conduit_mission_row_3",
          "conduit_mission_row_4",
          "overwatch_conduit_mission_brief",
          "overwatch_conduit_launch_btn",
        ),
      )
      val dockBounds =
        composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val conduitListBounds =
        composeTestRule.onAllNodesWithTag("conduit_mission_list", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      assertTrue(
        "THE CONDUIT frameless floating grid must stay >= 16dp above the 5-bay bottom dock",
        conduitListBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
      )
      val m1 = composeTestRule.onAllNodesWithTag("conduit_mission_row_1", useUnmergedTree = true).fetchSemanticsNodes().first()
      val m2 = composeTestRule.onAllNodesWithTag("conduit_mission_row_2", useUnmergedTree = true).fetchSemanticsNodes().first()
      val m3 = composeTestRule.onAllNodesWithTag("conduit_mission_row_3", useUnmergedTree = true).fetchSemanticsNodes().first()
      val m4 = composeTestRule.onAllNodesWithTag("conduit_mission_row_4", useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = m1.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "THE CONDUIT M01 & M02 frameless tiles must sit side-by-side with >= 7.5dp gap and >= 90dp centered tile height",
        abs(m1.positionInRoot.y - m2.positionInRoot.y) <= 2f * dens &&
          (m2.positionInRoot.x - (m1.positionInRoot.x + m1.size.width)) / dens >= 7.5f &&
          m1.size.height / dens >= 90f &&
          m2.size.height / dens >= 90f,
      )
      assertTrue(
        "THE CONDUIT M03 & M04 frameless tiles must sit in row 2 with >= 7.5dp vertical gap below row 1",
        abs(m3.positionInRoot.y - m4.positionInRoot.y) <= 2f * dens &&
          (m3.positionInRoot.y - (m1.positionInRoot.y + m1.size.height)) / dens >= 7.5f,
      )
      assertTrue(
        "THE CONDUIT centered tiles must display concise mission code + title (M01 • ...) and +10 FLOOR reward",
        composeTestRule.onAllNodesWithText("M01 • ", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
          composeTestRule.onAllNodesWithText("+10 FLOOR", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
      )
      val m1ShipId = com.example.data.LocalPilotPrefs.CONDUIT_MISSIONS.first().requiredShipId
      val m1EmblemNodes =
        composeTestRule.onAllNodesWithTag("conduit_ship_emblem_hd_$m1ShipId", useUnmergedTree = true).fetchSemanticsNodes() +
          composeTestRule.onAllNodesWithTag("conduit_ship_emblem_fallback_$m1ShipId", useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue("Conduit M01 tile must render a centered high-quality or fallback ship emblem", m1EmblemNodes.isNotEmpty())
      val m1Emblem = m1EmblemNodes.first()
      val tileCenterX = m1.positionInRoot.x + m1.size.width * 0.5f
      val emblemCenterX = m1Emblem.positionInRoot.x + m1Emblem.size.width * 0.5f
      assertTrue(
        "Conduit M01 ship emblem must be centered horizontally and sized >= 44dp above the title",
        abs(emblemCenterX - tileCenterX) <= 4f * dens &&
          m1Emblem.size.height / dens >= 44f,
      )

      // Verify selecting M04 syncs Overwatch brief & keeps >= 48dp LAUNCH MISSION >> unclipped
      clickFirstTag("conduit_mission_row_4")
      val launchNode =
        composeTestRule.onAllNodesWithTag("overwatch_conduit_launch_btn", useUnmergedTree = true).fetchSemanticsNodes().first()
      val launchDens = launchNode.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "Selecting M04 frameless tile must sync Overwatch brief to M04/10 and keep >= 48dp LAUNCH MISSION >> unclipped",
        composeTestRule.onAllNodesWithText("M04/10", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() &&
          launchNode.size.height / launchDens >= 47.5f &&
          launchNode.boundsInRoot.height / launchDens >= 47.5f,
      )
      assertDockUnshifted("THE CONDUIT (BUILD 441)")

      // 3. Switch to Tab 3 CUSTOM RIFTS: verify frameless floating Public Browser, Join, live rooms, & Create Rift controls
      clickFirstTag("sub_screen_tab_2")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "game_modes_right_custom_bay",
          "custom_right_tab_0",
          "custom_right_tab_1",
          "custom_join_code_input",
          "custom_btn_join_code",
          "custom_public_room_custom_441_room_1",
          "custom_delete_room_custom_441_room_1",
        ),
      )
      val customBounds =
        composeTestRule.onAllNodesWithTag("game_modes_right_custom_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      assertTrue(
        "CUSTOM RIFTS frameless floating stage must stay >= 16dp above the 5-bay bottom dock",
        customBounds.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
      )
      listOf(
        "custom_right_tab_0",
        "custom_right_tab_1",
        "custom_btn_join_code",
        "custom_public_room_custom_441_room_1",
        "custom_delete_room_custom_441_room_1",
      ).forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val nDens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        assertTrue(
          "CUSTOM RIFTS frameless control '$tag' must meet >= 48dp touch bounds",
          node.size.width / nDens >= 47.5f && node.size.height / nDens >= 47.5f,
        )
      }
      clickFirstTag("custom_right_tab_1")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "custom_toggle_privacy",
          "custom_room_title_input",
          "hub_custom_base_mode_RIFT_SKIRMISH",
        ),
      )
      runCatching {
        composeTestRule.onAllNodesWithTag("hub_btn_quick_create_custom", useUnmergedTree = true).onFirst().performScrollTo()
      }
      settleUi()
      val createBtn =
        composeTestRule.onAllNodesWithTag("hub_btn_quick_create_custom", useUnmergedTree = true).fetchSemanticsNodes().first()
      val createDens = createBtn.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "Frameless CREATE RIFT >> trigger must stay >= 48dp and above bottom dock",
        createBtn.size.height / createDens >= 47.5f &&
          createBtn.boundsInRoot.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
      )
      assertDockUnshifted("CUSTOM RIFTS (BUILD 441)")

      // 4. Verify Subspace Comms remains 100% untouched & zero banned copy/emojis
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(priorLowGraphics)
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun allSevenNonCommsWindowsFramelessFloatingCards_build442() {
    // 1. Dynamic version lockstep (442), cumulative changelog (BUILD #1..#442), and Build #442 unified frameless policy flags
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 442 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 442,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1 and BUILD #441",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 441 },
    )
    assertTrue(
      "Build #442 unified frameless floating-card policy flags must cover all 7 non-Comms bays and exclude Subspace Comms",
      HubUnifiedLayoutPolicy.ALL_NON_COMMS_FRAMELESS_FLOATING_CARDS_UNIFIED &&
        HubUnifiedLayoutPolicy.ALL_NON_COMMS_TWO_TAB_BAR_FRAMELESS_ENABLED &&
        HubUnifiedLayoutPolicy.NON_COMMS_FLOATING_CARD_MAX_BACKING_ALPHA <= 0.16f &&
        HubUnifiedLayoutPolicy.FRAMELESS_FLOATING_NON_COMMS_BAYS.size == 7 &&
        HubUnifiedLayoutPolicy.MIN_CAMERA_SAFE_LEFT_INSET_DP >= 52f &&
        HubUnifiedLayoutPolicy.MIN_STAGE_BOTTOM_DOCK_CLEARANCE_DP >= 16f &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val samplePublicRooms =
      listOf(
        CustomGameConfig(
          instanceId = "custom_442_room_1",
          title = "UNIFIED FRAMELESS SECTOR",
          hostCallsign = "VANGUARD_442",
          baseMode = RankedGameMode.RIFT_SKIRMISH,
          teamSizeBracket = 2,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 90,
          roomCode = "RFT442",
          privateRoom = false,
          hostUid = "pilot_1",
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_442",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            publicCustomGames = samplePublicRooms,
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertFramelessNonCommsWindow(
      screenName: String,
      openTriggerTags: List<String>,
      tabSpecs: List<Pair<String, String>>,
    ) {
      openTriggerTags.forEach { clickFirstTag(it) }
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hub_cockpit_perimeter_frame",
          "nexus_node_helm_systems",
          "sub_screen_two_tab_bar",
        ),
      )
      val tabBarNode =
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().first()
      val tabDens = tabBarNode.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "$screenName floating tab bar must respect front-camera left safe inset (>= 50dp, was ${tabBarNode.positionInRoot.x / tabDens}dp)",
        tabBarNode.positionInRoot.x / tabDens >= 50f,
      )
      tabSpecs.forEachIndexed { idx, (tabLabel, markerTag) ->
        clickFirstTag("sub_screen_tab_$idx")
        val tabNode =
          composeTestRule.onAllNodesWithTag("sub_screen_tab_$idx", useUnmergedTree = true).fetchSemanticsNodes().first()
        assertTrue(
          "$screenName tab '$tabLabel' must meet >= 48dp touch height (was ${tabNode.size.height / tabDens}dp)",
          tabNode.size.height / tabDens >= 47.5f,
        )
        assertAllVisibleTagsInsideRoot(listOf(markerTag))
        val markerNode =
          composeTestRule.onAllNodesWithTag(markerTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        assertTrue(
          "$screenName tab '$tabLabel' stage '$markerTag' must stay >= 16dp above 5-bay bottom dock",
          markerNode.boundsInRoot.bottom <= dockBounds.top - 16f * capturedDensity + 1f,
        )
        HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
          val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
          val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
          val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
          val base = mainDockCenters.getValue(dockTag)
          assertTrue(
            "5-bay bottom dock '$dockTag' must remain unshifted on $screenName ($tabLabel)",
            abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
          )
        }
      }
    }

    // 2. Sweep all 7 non-Comms windows & every tab
    assertFramelessNonCommsWindow(
      screenName = "Hangar Deck",
      openTriggerTags = listOf("nexus_node_hangar_deck"),
      tabSpecs = listOf("SHIPS" to "hangar_left_roster_bay", "COSMETICS" to "rift_frame_right_cosmetics_bay"),
    )
    assertFramelessNonCommsWindow(
      screenName = "Resonance",
      openTriggerTags = listOf("nexus_node_resonance"),
      tabSpecs = listOf("DIRECTIVES" to "conduit_left_directives_bay", "CONDUIT TRACK" to "conduit_rank_track_bay"),
    )
    assertFramelessNonCommsWindow(
      screenName = "Syndicates",
      openTriggerTags = listOf("nexus_top_syn"),
      tabSpecs = listOf("STANDINGS" to "syndicate_left_directory_bay", "CITADEL" to "syndicate_right_citadel_bay"),
    )
    assertFramelessNonCommsWindow(
      screenName = "Squadron",
      openTriggerTags = listOf("nexus_top_wing"),
      tabSpecs = listOf("FIND PILOTS" to "squadron_left_pilot_list_bay", "FORMATION" to "squadron_right_formation_bay"),
    )
    assertFramelessNonCommsWindow(
      screenName = "Pilot Dossier",
      openTriggerTags = listOf("nexus_top_callsign"),
      tabSpecs = listOf("IDENTITY" to "dossier_left_identity_bay", "CAREER" to "dossier_right_career_bay"),
    )
    assertFramelessNonCommsWindow(
      screenName = "Helm Systems",
      openTriggerTags = listOf("nexus_node_helm_systems"),
      tabSpecs = listOf("SETTINGS" to "helm_left_systems_bay", "CODEX" to "helm_right_codex_bay"),
    )
    assertFramelessNonCommsWindow(
      screenName = "Active Rifts",
      openTriggerTags = listOf("nexus_scoop_window_identifier", "nexus_overwatch_terminal_readout", "nexus_node_convergence_gate"),
      tabSpecs =
        listOf(
          "MODES" to "game_modes_left_ranked_bay",
          "THE CONDUIT" to "conduit_solo_track_right_bay",
          "CUSTOM RIFTS" to "game_modes_right_custom_bay",
        ),
    )

    // 3. Verify Subspace Comms remains 100% untouched & zero banned copy/emojis
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-xhdpi")
  fun allSevenNonCommsScreensUnifiedEightCardStageAndOverwatchInspector_build443() {
    // 1. Dynamic version lockstep, Build #443 changelog integrity, and unified 8-card stage + Overwatch inspector flags
    assertTrue(
      "Build #443+ CURRENT_RIFT_BUILD_VERSION must be >= 443",
      CURRENT_RIFT_BUILD_VERSION >= 443,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1, BUILD #442, and BUILD #443",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 442 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 443 },
    )
    assertTrue(
      "Build #443 unified 8-card floating stage & Overwatch inspector policy flags must be enabled",
      HubUnifiedLayoutPolicy.UNIFIED_EIGHT_CARD_STAGE_AND_OVERWATCH_INSPECTOR_ENABLED &&
        HubUnifiedLayoutPolicy.UNIFIED_STAGE_GRID_MAX_VISIBLE_CARDS_PER_PAGE == 8 &&
        HubUnifiedLayoutPolicy.UNIFIED_OVERWATCH_INSPECTOR_SYNC_ALL_NON_COMMS_BAYS &&
        HubUnifiedLayoutPolicy.UNIFIED_NON_COMMS_STAGE_CARD_COLUMNS == 4 &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val samplePublicRooms =
      listOf(
        CustomGameConfig(
          instanceId = "custom_443_room_1",
          title = "OVERWATCH RING TEST",
          hostCallsign = "VANGUARD_443",
          baseMode = RankedGameMode.RIFT_SKIRMISH,
          teamSizeBracket = 2,
          damageTakenScalePct = 100,
          weaponFluxCostScalePct = 90,
          roomCode = "RFT443",
          privateRoom = false,
          hostUid = "pilot_1",
        ),
      )
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_443",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            publicCustomGames = samplePublicRooms,
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    fun assertStageCardSyncsOverwatchInspector(
      screenName: String,
      cardTag: String,
    ) {
      clickFirstTag(cardTag)
      val inspectorNodes =
        composeTestRule.onAllNodesWithTag("overwatch_circular_glass_prompt", useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue(
        "$screenName tapping '$cardTag' must load details into the right-side Overwatch ring inspector",
        inspectorNodes.isNotEmpty(),
      )
      val inspectorBounds = inspectorNodes.first().boundsInRoot
      assertTrue(
        "$screenName Overwatch inspector must stay above the 5-bay bottom dock",
        inspectorBounds.bottom <= dockBounds.top + 2f * capturedDensity,
      )
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "5-bay bottom dock '$dockTag' must remain unshifted after tapping '$cardTag' on $screenName",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
    }

    // 2. Hangar Deck: SHIPS (2x4 8-ship grid) & COSMETICS -> Overwatch inspector
    clickFirstTag("nexus_node_hangar_deck")
    assertStageCardSyncsOverwatchInspector("Hangar Deck SHIPS", "hangar_bay_ship_4")
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("rift_frame_right_cosmetics_bay"))

    // 3. Resonance: DIRECTIVES & CONDUIT TRACK -> Overwatch inspector
    clickFirstTag("nexus_node_resonance")
    assertStageCardSyncsOverwatchInspector("Resonance DIRECTIVES", "conduit_directive_card_0")
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("conduit_rank_track_bay"))

    // 4. Syndicates: STANDINGS & CITADEL -> Overwatch inspector
    clickFirstTag("nexus_top_syn")
    assertStageCardSyncsOverwatchInspector("Syndicates STANDINGS", "syndicate_war_standings_pod")
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("syndicate_right_citadel_bay"))

    // 5. Squadron: FIND PILOTS & FORMATION (2x4 8-card grid) -> Overwatch inspector
    clickFirstTag("nexus_top_wing")
    assertAllVisibleTagsInsideRoot(listOf("squadron_left_pilot_list_bay"))
    clickFirstTag("sub_screen_tab_1")
    assertStageCardSyncsOverwatchInspector("Squadron FORMATION", "squadron_slot_card_1")

    // 6. Pilot Dossier: IDENTITY (2x4 8-card grid) & CAREER -> Overwatch inspector
    clickFirstTag("nexus_top_callsign")
    assertStageCardSyncsOverwatchInspector("Pilot Dossier IDENTITY", "dossier_btn_rename_callsign")
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("dossier_right_career_bay"))

    // 7. Helm Systems: SETTINGS (2x4 8-card grid) & CODEX -> Overwatch inspector
    clickFirstTag("nexus_node_helm_systems")
    assertAllVisibleTagsInsideRoot(listOf("helm_left_systems_bay"))
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("helm_right_codex_bay"))

    // 8. Active Rifts: MODES, THE CONDUIT, CUSTOM RIFTS -> Overwatch inspector
    clickFirstTag("nexus_scoop_window_identifier")
    clickFirstTag("nexus_overwatch_terminal_readout")
    clickFirstTag("nexus_node_convergence_gate")
    assertAllVisibleTagsInsideRoot(listOf("game_modes_left_ranked_bay"))
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(listOf("conduit_solo_track_right_bay"))
    clickFirstTag("sub_screen_tab_2")
    assertStageCardSyncsOverwatchInspector("Active Rifts CUSTOM RIFTS", "custom_public_room_custom_443_room_1")

    // 9. Subspace Comms remains 100% untouched & zero banned copy/emojis
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-xhdpi")
  fun hangarFloatingShipsThreeTabCompareAndCosmeticsCleanup_build444() {
    // 1. Version lockstep, changelog integrity, and Build #444 Hangar policy flags
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 444 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 444,
    )
    assertEquals(
      "Top changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1, BUILD #443, and BUILD #444",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 443 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 444 },
    )
    assertTrue(
      "Build #444 Hangar floating ship, 3-tab Compare stage, and Cosmetics cleanup policy flags must be enabled",
      HubUnifiedLayoutPolicy.HANGAR_THREE_TAB_COMPARE_ENABLED &&
        HubUnifiedLayoutPolicy.HANGAR_SHIP_SPIN_DISABLED_STEADY_RIGHT &&
        HubUnifiedLayoutPolicy.HANGAR_SHIP_BACKING_PLATES_REMOVED &&
        HubUnifiedLayoutPolicy.HANGAR_INLINE_BOTTOM_COMPARE_STRIP_REMOVED &&
        HubUnifiedLayoutPolicy.HANGAR_COMPARE_MAIN_STAGE_FIRST_ENABLED &&
        HubUnifiedLayoutPolicy.HANGAR_COSMETICS_HEADER_BAR_REMOVED &&
        HubUnifiedLayoutPolicy.HANGAR_COSMETICS_SHARDS_ON_TAB_ENABLED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertEquals(
      "Hangar top tabs must be SHIPS, COSMETICS, COMPARE",
      listOf("SHIPS", "COSMETICS", "COMPARE"),
      resolveSubScreenTabLabels(RiftHubSideBayMode.HANGAR_BAY),
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "MANTA",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_444",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 8,
            bestShipId = 8,
            riftShards = 999L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val dockBounds =
      composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    // 2. Open Hangar Deck: verify 3 top tabs (SHIPS, COSMETICS, COMPARE) >= 48dp, Shards on COSMETICS tab, and inline compare strip removed
    clickFirstTag("nexus_node_hangar_deck")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "sub_screen_two_tab_bar",
        "sub_screen_tab_0",
        "sub_screen_tab_1",
        "sub_screen_tab_2",
        "hangar_cosmetics_tab_shards",
        "hangar_left_roster_bay",
        "hangar_hero_charged_ship_card",
        "hangar_bay_ship_1",
        "hangar_bay_ship_4",
        "hangar_bay_ship_5",
        "hangar_bay_ship_6",
        "hangar_bay_ship_7",
        "hangar_bay_ship_8",
        "hangar_bay_ship_9",
        "hangar_bay_ship_10",
        "overwatch_ship_charge_button",
      ),
    )
    assertTrue(
      "Old inline bottom hangar_compare_button strip must be completely removed",
      composeTestRule.onAllNodesWithTag("hangar_compare_button", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    listOf("sub_screen_tab_0", "sub_screen_tab_1", "sub_screen_tab_2", "hangar_hero_charged_ship_card").forEach { tag ->
      val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
      val wDp = node.size.width / dens
      val hDp = node.size.height / dens
      assertTrue("Hangar control '$tag' must meet >= 48dp touch bounds (was ${wDp}x${hDp}dp)", wDp >= 47.5f && hDp >= 47.5f)
    }

    // 3. SHIPS layout order: 8-ship grid sits ABOVE condensed Charged Ship block, unclipped above 5-bay bottom dock
    val row2ShipBounds =
      composeTestRule.onAllNodesWithTag("hangar_bay_ship_10", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val chargedBlockBounds =
      composeTestRule.onAllNodesWithTag("hangar_hero_charged_ship_card", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "Condensed Charged Ship block must render below the 8-ship grid (row2Bottom=${row2ShipBounds.bottom}, chargedTop=${chargedBlockBounds.top})",
      chargedBlockBounds.top >= row2ShipBounds.bottom - 2f * capturedDensity,
    )
    assertTrue(
      "Condensed Charged Ship block must stay cleanly above the 5-bay bottom dock (chargedBottom=${chargedBlockBounds.bottom}, dockTop=${dockBounds.top})",
      chargedBlockBounds.bottom <= dockBounds.top + 2f * capturedDensity,
    )

    // 4. COSMETICS tab: redundant "MANTA COSMETICS / LIVE" header bar removed, Shards on COSMETICS tab, Skins/Finishes/Halos cards shifted up cleanly
    clickFirstTag("sub_screen_tab_1")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "rift_frame_right_cosmetics_bay",
        "hangar_cosmetics_tab_shards",
        "hangar_cosmetic_tab_skins",
        "hangar_cosmetic_tab_finish",
        "hangar_cosmetic_tab_halos",
        "hangar_cosmetic_item_hull_trim_0",
        "hangar_cosmetic_action_hull_trim_0",
      ),
    )
    assertTrue(
      "Redundant '<SHIP> COSMETICS' header bar must be removed from Hangar Cosmetics tab",
      composeTestRule.onAllNodesWithText("MANTA COSMETICS", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithText("PULSAR COSMETICS", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    val tabBarBounds =
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val skinsTabBounds =
      composeTestRule.onAllNodesWithTag("hangar_cosmetic_tab_skins", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "Skins/Finish/Halos row must shift directly under the top tab bar without a redundant header bar (gap=${(skinsTabBounds.top - tabBarBounds.bottom) / capturedDensity}dp)",
      skinsTabBounds.top - tabBarBounds.bottom <= 22f * capturedDensity,
    )
    clickFirstTag("hangar_cosmetic_tab_finish")
    assertAllVisibleTagsInsideRoot(listOf("hangar_cosmetic_item_kill_finisher_0", "hangar_cosmetic_action_kill_finisher_0"))
    clickFirstTag("hangar_cosmetic_tab_halos")
    assertAllVisibleTagsInsideRoot(listOf("hangar_cosmetic_item_hvt_halo_0", "hangar_cosmetic_action_hvt_halo_0"))

    // 5. COMPARE tab: opens main-stage compare-selection first, selecting 2 items sends matchup into right-side Overwatch ring
    clickFirstTag("sub_screen_tab_2")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hangar_compare_stage_bay",
        "overwatch_compare_tab_ships",
        "overwatch_compare_tab_primary",
        "overwatch_compare_tab_secondary",
        "overwatch_compare_launch_btn",
        "overwatch_compare_pick_ship_1",
        "overwatch_compare_pick_ship_5",
      ),
    )
    clickFirstTag("overwatch_compare_pick_ship_1")
    clickFirstTag("overwatch_compare_pick_ship_5")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "overwatch_ship_compare",
        "overwatch_compare_pick_again_btn",
        "overwatch_bottom_scoop_done_btn",
      ),
    )
    val compareStageBounds =
      composeTestRule.onAllNodesWithTag("hangar_compare_stage_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val overwatchCompareBounds =
      composeTestRule.onAllNodesWithTag("overwatch_ship_compare", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    assertTrue(
      "Main-stage Compare selection bay must stay strictly left of right-side Overwatch matchup ring",
      compareStageBounds.right <= overwatchCompareBounds.left + 8f * capturedDensity,
    )
    clickFirstTag("overwatch_compare_tab_primary")
    assertAllVisibleTagsInsideRoot(listOf("hangar_compare_stage_bay", "overwatch_compare_launch_btn"))
    clickFirstTag("overwatch_compare_tab_secondary")
    assertAllVisibleTagsInsideRoot(listOf("hangar_compare_stage_bay", "overwatch_compare_launch_btn"))

    // 6. Verify 5-bay bottom dock order/position unshifted and Subspace Comms untouched
    HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
      val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
      val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
      val base = mainDockCenters.getValue(dockTag)
      assertTrue(
        "5-bay bottom dock '$dockTag' must remain unshifted on Build #444 Hangar tabs",
        abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
      )
    }
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun helmSystemsThreeTabSettingsGridAndCodexCompletion_build445() {
    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#445), and Build #445 policy flags
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 445 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 445,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1, BUILD #444, and BUILD #445",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 444 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 445 },
    )
    assertTrue(
      "Build #445 Helm Systems 3-tab, Settings grid, and Codex completion policy flags must be enabled",
      HubUnifiedLayoutPolicy.HELM_THREE_TAB_PATCH_LOG_ENABLED &&
        HubUnifiedLayoutPolicy.HELM_PRACTICE_GUIDE_PAIRED_IN_TAB_BAR &&
        HubUnifiedLayoutPolicy.HELM_STRAY_BACK_BUTTON_REMOVED &&
        HubUnifiedLayoutPolicy.HELM_SETTINGS_EIGHT_CARD_GRID_ENABLED &&
        HubUnifiedLayoutPolicy.HELM_CODEX_COMPLETE_RIFT_AND_SHIP_PARITY_ROSTER_ENABLED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertEquals(
      "Helm Systems top tabs must be SETTINGS, CODEX, PATCH LOG",
      listOf("SETTINGS", "CODEX", "PATCH LOG"),
      resolveSubScreenTabLabels(RiftHubSideBayMode.HELM_CODEX_BAY),
    )

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    val previousTargetAssist = RiftCalibrationState.targetAssistEnabled
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var changelogOpenedCount = 0
    var practiceEnteredCount = 0
    var capturedDensity = 1f

    try {
      RiftCalibrationState.targetAssistEnabled = true
      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "PULSAR",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "1820",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_445",
              syndicateTag = "VEX",
              syndicateName = "VEX VANGUARD",
              activeShipId = 1,
              bestShipId = 1,
              riftShards = 999L,
              unreadCommsCount = 1,
              currentUserId = "pilot_1",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              liveResonance = 1820,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = true,
              cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              onOpenChangelogModal = { changelogOpenedCount += 1 },
              onEnterPracticeRift = { practiceEnteredCount += 1 },
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      val dockDriftTolPx = 1.5f * capturedDensity
      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
          val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }

      // 2. Open Helm Systems: verify 3-tab top bar (SETTINGS | CODEX | PATCH LOG) + paired PRACTICE / GUIDE,
      //    removal of stray back-button artifact, upward shift of CONTROLS / AUDIO / SYSTEM, and 8-card Settings grid
      clickFirstTag("nexus_node_helm_systems")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "sub_screen_two_tab_bar",
          "sub_screen_tab_0",
          "sub_screen_tab_1",
          "sub_screen_tab_2",
          "helm_practice_guide_button",
          "helm_left_systems_bay",
          "helm_systems_tab_0",
          "helm_systems_tab_1",
          "helm_systems_tab_2",
          "helm_toggle_stick_mode",
          "helm_toggle_swap_controls",
          "helm_target_assist_toggle",
          "helm_btn_reposition_hud",
          "helm_dynamic_hud_accents_toggle",
        ),
      )
      assertTrue(
        "Stray Helm Systems back-button artifact must be completely removed",
        composeTestRule.onAllNodesWithTag("open_stage_back_label_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("open_stage_back_chevron_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      val tabBarBounds =
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val patchLogTabBounds =
        composeTestRule.onAllNodesWithTag("sub_screen_tab_2", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val practiceBtnBounds =
        composeTestRule.onAllNodesWithTag("helm_practice_guide_button", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val controlsTabBounds =
        composeTestRule.onAllNodesWithTag("helm_systems_tab_0", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val dockBounds =
        composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      assertTrue(
        "PRACTICE / GUIDE must be paired directly beside PATCH LOG in the top tab bar",
        practiceBtnBounds.left >= patchLogTabBounds.right - 2f * capturedDensity &&
          abs(practiceBtnBounds.top - patchLogTabBounds.top) <= 6f * capturedDensity,
      )
      assertTrue(
        "CONTROLS / AUDIO / SYSTEM tabs must shift directly beneath the top tab bar (gap=${(controlsTabBounds.top - tabBarBounds.bottom) / capturedDensity}dp)",
        controlsTabBounds.top - tabBarBounds.bottom <= 18f * capturedDensity,
      )
      listOf(
        "sub_screen_tab_0",
        "sub_screen_tab_1",
        "sub_screen_tab_2",
        "helm_practice_guide_button",
        "helm_systems_tab_0",
        "helm_systems_tab_1",
        "helm_systems_tab_2",
        "helm_target_assist_toggle",
        "helm_dynamic_hud_accents_toggle",
      ).forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        assertTrue(
          "Helm Systems Build #445 control '$tag' must meet >= 48dp touch height (was ${node.size.height / dens}dp)",
          node.size.height / dens >= 47.5f,
        )
      }

      // Verify SYSTEM tab keeps persisted Helm Background Brightness tile opening the Overwatch ring dial
      clickFirstTag("helm_systems_tab_2")
      assertAllVisibleTagsInsideRoot(listOf("helm_low_graphics_toggle", "helm_background_brightness_tile"))
      clickFirstTag("helm_background_brightness_tile")
      assertAllVisibleTagsInsideRoot(listOf("overwatch_slider_workbench", "overwatch_slider_arc_dial"))
      clickFirstTag("overwatch_slider_done_button")

      // 3. Tapping PRACTICE / GUIDE opens Overwatch chooser (zero auto-modal); tapping PATCH LOG opens inline stage (zero auto-modal)
      clickFirstTag("helm_practice_guide_button")
      assertAllVisibleTagsInsideRoot(listOf("overwatch_open_practice_rift_btn", "overwatch_open_guided_tutorial_btn"))
      assertEquals("Tapping PRACTICE / GUIDE must not auto-open full changelog modal", 0, changelogOpenedCount)
      assertEquals("Practice Rift must wait for Overwatch confirmation", 0, practiceEnteredCount)

      clickFirstTag("sub_screen_tab_2")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "helm_patch_log_stage_bay",
          "helm_patch_log_card_445",
          "helm_open_changelog",
          "overwatch_circular_glass_prompt",
        ),
      )
      assertEquals("Switching to PATCH LOG tab must NOT auto-open RiftChangelogModal", 0, changelogOpenedCount)
      clickFirstTag("helm_open_changelog")
      assertEquals("Explicit FULL LOG button must open RiftChangelogModal", 1, changelogOpenedCount)

      // 4. Switch to Tab 1 CODEX: verify zero clipping above 5-bay bottom dock, 8-ship 100-point parity roster on BASICS,
      //    and complete Playfield + Harnessed Ship-Core Rift roster on RIFTS + Overwatch inspection
      clickFirstTag("sub_screen_tab_1")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "helm_right_codex_bay",
          "helm_codex_tab_0",
          "helm_codex_tab_1",
          "helm_codex_tab_2",
          "helm_codex_tab_3",
          "codex_basics_card_0",
          "codex_basics_card_7",
        ),
      )
      val codexBayBounds =
        composeTestRule.onAllNodesWithTag("helm_right_codex_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      assertTrue(
        "Tactical Codex stage must stay cleanly above the 5-bay bottom dock with zero clipping",
        codexBayBounds.bottom <= dockBounds.top - 14f * capturedDensity + 1f,
      )
      // Scroll to 8-ship 100-point parity roster inside BASICS and verify all 8 hulls are selectable
      listOf(1, 4, 5, 6, 7, 8, 9, 10).forEach { shipId ->
        val shipCardTag = "codex_ship_parity_card_$shipId"
        runCatching {
          composeTestRule.onAllNodesWithTag(shipCardTag, useUnmergedTree = true).onFirst().performScrollTo()
        }
        settleUi()
        assertAllVisibleTagsInsideRoot(listOf(shipCardTag))
      }
      clickFirstTag("codex_ship_parity_card_10")
      assertAllVisibleTagsInsideRoot(listOf("overwatch_circular_glass_prompt"))

      // Switch to RIFTS tab and verify ALL Playfield + Harnessed Ship-Core Rifts (Plasma, Phase, Gravity, Repulsor, Void, Chrono, Kinetic, Stasis, Unstable) + obstacles
      clickFirstTag("helm_codex_tab_3")
      val expectedCodexRiftTags =
        listOf(
          "codex_rift_card_plasma_rift",
          "codex_rift_card_phase_rift",
          "codex_rift_card_gravity_rift",
          "codex_rift_card_repulsor_rift",
          "codex_rift_card_void_rift",
          "codex_rift_card_chrono_rift",
          "codex_rift_card_kinetic_rift",
          "codex_rift_card_stasis_rift",
          "codex_rift_card_unstable_rift",
          "codex_obstacle_crystal_asteroid",
          "codex_obstacle_orbital_station",
        )
      expectedCodexRiftTags.forEach { riftTag ->
        runCatching {
          composeTestRule.onAllNodesWithTag(riftTag, useUnmergedTree = true).onFirst().performScrollTo()
        }
        settleUi()
        assertAllVisibleTagsInsideRoot(listOf(riftTag))
        val cardBounds = composeTestRule.onAllNodesWithTag(riftTag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(
          "Codex Rift card '$riftTag' must stay cleanly above bottom dock",
          cardBounds.bottom <= dockBounds.top - 10f * capturedDensity + 1f,
        )
      }
      listOf(
        "codex_rift_card_void_rift",
        "codex_rift_card_kinetic_rift",
        "codex_rift_card_stasis_rift",
        "codex_rift_card_unstable_rift",
      ).forEach { harnessedTag ->
        clickFirstTag(harnessedTag, scrollFirst = true)
        assertAllVisibleTagsInsideRoot(listOf("overwatch_circular_glass_prompt"))
      }

      // 5. Verify 5-bay bottom dock order/position unshifted and Subspace Comms untouched
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "5-bay bottom dock '$dockTag' must remain unshifted on Build #445 Helm Systems",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftCalibrationState.targetAssistEnabled = previousTargetAssist
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun riftFrameCreationShardForgeTwoLayerCacheAndFallback_build446() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val previousLowGraphics = RiftSpriteBaker.lowGraphicsMode

    fun makeValidLayerPngBytes(argbColor: Int): ByteArray {
      val bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
      bmp.eraseColor(argbColor)
      val out = ByteArrayOutputStream()
      bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
      bmp.recycle()
      return out.toByteArray()
    }

    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#446), and Build #446 policy flags
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 446 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 446,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1, BUILD #445, and BUILD #446",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 445 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 446 },
    )
    assertTrue(
      "Build #446 Rift Frame Shard-Forge policy flags must be enabled",
      HubUnifiedLayoutPolicy.RIFT_FRAME_SHARD_FORGE_ENABLED &&
        HubUnifiedLayoutPolicy.RIFT_FRAME_FORGE_BLOCKED_MID_MATCH &&
        HubUnifiedLayoutPolicy.RIFT_FRAME_FORGE_TWO_LAYER_CACHE_ENABLED &&
        HubUnifiedLayoutPolicy.RIFT_FRAME_FORGE_LOW_GFX_PROCEDURAL_FALLBACK_ENABLED &&
        HubUnifiedLayoutPolicy.RIFT_FRAME_FORGE_ZERO_CLIENT_API_KEYS &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )
    assertEquals(
      "Rift Frame top tabs must be LOADOUT, COSMETICS, FORGE HULL",
      listOf("LOADOUT", "COSMETICS", "FORGE HULL"),
      resolveSubScreenTabLabels(RiftHubSideBayMode.RIFT_FRAME_BAY),
    )
    assertFalse(
      "Client BuildConfig forge proxy hook must never embed a raw Google API key",
      BuildConfig.RIFT_FRAME_FORGE_PROXY_URL.contains("AIza"),
    )

    // 2. Verify attribute-injected prompt template (Frame variant A-E, primary, secondary, stat focus, Rift type, art invariants)
    val heavyFluxSlot =
      CustomShipLoadoutSlot(
        slotId = "Frame B",
        customName = "BASTION",
        maxFluxPts = 28,
        rechargePts = 12,
        speedPts = 10,
        thrustPts = 8,
        turnPts = 8,
        primaryArchetype = "HEAVY_PLASMA",
        secondaryType = "STASIS_DOME",
      )
    assertTrue("100-Point combat parity budget must stay intact", heavyFluxSlot.totalAllocatedPoints() <= 100)
    val specB = RiftFrameShardForgeService.buildSpec("Frame B", heavyFluxSlot, HubHarnessedRiftType.VOID_RIFT)
    val promptB = RiftFrameShardForgeService.buildPromptPayload(specB)
    assertEquals("Frame B", specB.frameVariant)
    assertEquals("HEAVY FLUX VANGUARD", specB.statFocus)
    assertTrue("Base prompt must inject Frame B", promptB.baseHullPrompt.contains("Frame B"))
    assertTrue("Base prompt must inject primary weapon", promptB.baseHullPrompt.contains(specB.primaryTitle))
    assertTrue("Base prompt must inject secondary system", promptB.baseHullPrompt.contains(specB.secondaryTitle))
    assertTrue("Base prompt must inject stat focus", promptB.baseHullPrompt.contains("HEAVY FLUX VANGUARD"))
    assertTrue("Base prompt must inject Rift type", promptB.baseHullPrompt.contains("Void Rift"))
    assertTrue(
      "Base prompt must enforce nose-right 3 o'clock, chunky hitbox fill, 1/3 open core socket, 2-3 colors, and zero text",
      promptB.baseHullPrompt.contains("nose-right (3 o'clock", ignoreCase = true) &&
        promptB.baseHullPrompt.contains("hitbox fill", ignoreCase = true) &&
        promptB.baseHullPrompt.contains("1/3") &&
        promptB.baseHullPrompt.contains("2-3 high-contrast colors") &&
        promptB.baseHullPrompt.contains("Zero text", ignoreCase = true) &&
        promptB.paletteHexes.size in 2..3,
    )
    assertTrue(
      "Flux layer prompt must enforce calm non-strobing internal conduits and zero text/emojis",
      promptB.fluxLayerPrompt.contains("calm non-strobing", ignoreCase = true) &&
        promptB.fluxLayerPrompt.contains("nose-right (3 o'clock)", ignoreCase = true) &&
        promptB.fluxLayerPrompt.contains("zero text", ignoreCase = true) &&
        promptB.fluxLayerPrompt.contains("zero emojis", ignoreCase = true),
    )

    // 3. Service guards: mid-match block, offline fallback, balance guard, unconfigured proxy fallback,
    //    real 2-layer disk cache persistence & reload, repeat cache hit (0 Shards), rate limit, and Low Graphics fallback
    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameShardForgeService.resetForTests()

      var fakeClockMs = 1_000_000L
      RiftFrameShardForgeService.nowMsProvider = { fakeClockMs }
      var backendCalls = 0
      val validBaseBytes = makeValidLayerPngBytes(0xFF1E293B.toInt())
      val validFluxBytes = makeValidLayerPngBytes(0xCC00F5D4.toInt())
      val testHook =
        RiftFrameForgeClientHook { _, _, _ ->
          backendCalls += 1
          Result.success(RiftFrameForgeLayerBytes(validBaseBytes, validFluxBytes, "TEST_PROXY"))
        }

      val slotA = CustomShipLoadoutSlot(slotId = "Frame A", maxFluxPts = 14, rechargePts = 14, speedPts = 24, thrustPts = 10, turnPts = 10)
      runBlocking {
        // Mid-match block -> 0 backend calls, 0 Shards spent
        val midMatch =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = slotA,
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            isInMatch = true,
            isNetworkOnline = true,
            availableShards = 200L,
            clientHook = testHook,
          )
        assertTrue("Mid-match forge must be blocked", midMatch is RiftFrameForgeOutcome.Blocked && midMatch.reasonCode == "MID_MATCH_BLOCKED")
        assertEquals(0, backendCalls)

        // Offline forge -> instant local pre-made stat-based hull, 0 backend calls, 0 Shards spent
        val offline =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = slotA,
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            isInMatch = false,
            isNetworkOnline = false,
            availableShards = 200L,
            clientHook = testHook,
          )
        assertTrue(
          "Offline forge must succeed locally with pre-made stat hull and 0 Shards spent",
          offline is RiftFrameForgeOutcome.Success &&
            offline.usedLocalStatHull &&
            offline.shardsSpent == 0L &&
            offline.remainingShards == 200L &&
            offline.statHullArchetype == RiftFrameStatHullArchetype.MAX_SPEED,
        )
        assertEquals(0, backendCalls)
        RiftFrameForgedHullCache.clearSlotCache(context, "Frame A")

        // Balance guard (< 25 Shards) -> 0 backend calls
        val lowShards =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = slotA,
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            isInMatch = false,
            isNetworkOnline = true,
            availableShards = 10L,
            clientHook = testHook,
          )
        assertTrue(
          "Insufficient Shards must block before backend call",
          lowShards is RiftFrameForgeOutcome.Blocked && lowShards.reasonCode == "INSUFFICIENT_SHARDS",
        )
        assertEquals(0, backendCalls)

        // Unconfigured default proxy -> instant local pre-made stat-based hull, zero proxy-error dead end, 0 Shards spent
        val unconfigured =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = slotA,
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            isInMatch = false,
            isNetworkOnline = true,
            availableShards = 100L,
            proxyUrl = "",
            clientHook = HttpProxyRiftFrameForgeClient,
          )
        assertTrue(
          "Unconfigured proxy must load local pre-made stat hull cleanly with 0 Shards spent",
          unconfigured is RiftFrameForgeOutcome.Success &&
            unconfigured.usedLocalStatHull &&
            unconfigured.shardsSpent == 0L &&
            unconfigured.remainingShards == 100L &&
            unconfigured.statHullArchetype == RiftFrameStatHullArchetype.MAX_SPEED,
        )
        RiftFrameForgedHullCache.clearSlotCache(context, "Frame A")

        // Successful forge -> 1 backend call, 25 Shards spent, 2-layer PNGs persisted to local disk
        val okForge =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = slotA,
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            isInMatch = false,
            isNetworkOnline = true,
            availableShards = 100L,
            clientHook = testHook,
          )
        assertTrue("Forge via backend hook must succeed", okForge is RiftFrameForgeOutcome.Success)
        val okSuccess = okForge as RiftFrameForgeOutcome.Success
        assertEquals(1, backendCalls)
        assertEquals(RiftFrameShardForgeService.FORGE_SHARD_COST, okSuccess.shardsSpent)
        assertEquals(75L, okSuccess.remainingShards)
        assertFalse(okSuccess.fromCache)

        // Cold-start disk reload: clear memory cache, verify 2-layer PNGs reload from filesDir
        RiftFrameForgedHullCache.clearMemoryOnlyForTests()
        val diskReloaded = RiftFrameForgedHullCache.resolveCachedLayersForSlot(context, "Frame A")
        assertTrue("Both base hull and flux layers must reload cleanly from disk cache", diskReloaded != null)

        // Repeat forge for identical spec -> instant cache hit, 0 Shards, 0 extra backend calls
        val cachedHit =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = slotA,
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            isInMatch = false,
            isNetworkOnline = true,
            availableShards = 75L,
            clientHook = testHook,
          )
        assertTrue("Repeat forge must hit local cache with 0 Shards spent", cachedHit is RiftFrameForgeOutcome.Success && cachedHit.fromCache && cachedHit.shardsSpent == 0L)
        assertEquals(1, backendCalls)

        // Rate-limit guard for a brand-new spec within 15s cooldown -> blocked before backend call
        fakeClockMs += 2_000L
        val rateLimited =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = slotA,
            riftType = HubHarnessedRiftType.GRAVITY_RIFT,
            isInMatch = false,
            isNetworkOnline = true,
            availableShards = 75L,
            clientHook = testHook,
          )
        assertTrue(
          "Immediate second forge within cooldown must be rate-limited",
          rateLimited is RiftFrameForgeOutcome.Blocked && rateLimited.reasonCode == "RATE_LIMITED",
        )
        assertEquals(1, backendCalls)

        // Low Graphics fallback -> resolveCachedLayersForSlot returns null immediately
        RiftSpriteBaker.setLowGraphicsModeEnabled(true)
        assertEquals(
          "Low Graphics mode must automatically fall back to procedural hull (null cached layers)",
          null,
          RiftFrameForgedHullCache.resolveCachedLayersForSlot(context, "Frame A"),
        )
        RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      }

      // 4. Full 960x540 Compose UI verification of Rift Frame FORGE HULL tab, explicit confirmation,
      //    cached two-layer rendering, Low Graphics fallback toggle, >= 48dp targets, and Subspace Comms untouched
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameShardForgeService.resetForTests()
      RiftFrameShardForgeService.enforceStrictShardBalanceForTests = true
      RiftFrameShardForgeService.clientHookOverrideForTests = testHook
      RiftFrameShardForgeService.nowMsProvider = { fakeClockMs + 60_000L }

      val sampleInstances = buildSampleOverwatchInstances()
      val samplePilots = buildSamplePilots()
      val sampleSyndicates = buildSampleSyndicates()
      val sampleLeaderboard = buildSampleLeaderboard()
      var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
      var capturedDensity = 1f

      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "RIFT FRAME",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "1820",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_446",
              syndicateTag = "VEX",
              syndicateName = "VEX VANGUARD",
              activeShipId = 10,
              bestShipId = 10,
              riftShards = 100L,
              unreadCommsCount = 1,
              currentUserId = "pilot_1",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              liveResonance = 1820,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = true,
              cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      val dockDriftTolPx = 1.5f * capturedDensity
      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
          val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }

      // Open Hangar -> Ship 10 -> Rift Frame Drydock -> Tab 2 FORGE HULL
      clickFirstTag("nexus_node_hangar_deck")
      clickFirstTag("hangar_bay_ship_10")
      clickFirstTag("overwatch_customize_rift_frame_btn")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "sub_screen_tab_0",
          "sub_screen_tab_1",
          "sub_screen_tab_2",
          "overwatch_rift_frame_drydock",
          "rift_frame_stat_hull_base_layer",
        ),
      )

      clickFirstTag("sub_screen_tab_2")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "rift_frame_forge_stage_bay",
          "rift_frame_forge_layer_badge",
          "rift_frame_forge_rift_VOID_RIFT",
          "rift_frame_forge_rift_UNSTABLE_RIFT",
          "rift_frame_forge_blueprint_summary",
          "rift_frame_forge_balance_chip",
          "rift_frame_forge_hull_btn",
          "rift_frame_forge_status_banner",
        ),
      )
      val dockBounds =
        composeTestRule.onAllNodesWithTag("hub_bottom_utility_dock", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      val forgeStageBounds =
        composeTestRule.onAllNodesWithTag("rift_frame_forge_stage_bay", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
      assertTrue(
        "Rift Frame Forge stage must stay cleanly above the 5-bay bottom dock with zero clipping",
        forgeStageBounds.bottom <= dockBounds.top - 12f * capturedDensity + 1f,
      )

      // Verify >= 48dp touch heights on Forge Hull action controls
      listOf("sub_screen_tab_2", "rift_frame_forge_rift_VOID_RIFT", "rift_frame_forge_hull_btn").forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        assertTrue(
          "Rift Frame Forge control '$tag' must meet >= 48dp touch height (was ${node.size.height / dens}dp)",
          node.size.height / dens >= 47.5f,
        )
      }

      // Select Void Rift -> tap FORGE HULL -> explicit 2-step confirmation -> CONFIRM -25 SHARDS
      clickFirstTag("rift_frame_forge_rift_VOID_RIFT")
      clickFirstTag("rift_frame_forge_hull_btn")
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_forge_confirm_btn", "rift_frame_forge_cancel_btn"))
      listOf("rift_frame_forge_confirm_btn", "rift_frame_forge_cancel_btn").forEach { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val dens = node.layoutInfo.density.density.coerceAtLeast(0.5f)
        assertTrue(
          "Forge confirmation button '$tag' must meet >= 48dp touch height",
          node.size.height / dens >= 47.5f,
        )
      }

      clickFirstTag("rift_frame_forge_confirm_btn")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "rift_frame_forged_base_layer",
          "rift_frame_forged_flux_layer",
          "rift_frame_forge_clear_cache_btn",
        ),
      )
      assertTrue(
        "Shard balance chip must deduct 25 Shards after confirmed forge (100 -> 75)",
        composeTestRule.onAllNodesWithText("SHARDS: 75", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
      )

      // Toggle Low Graphics ON -> cached forged layers cleanly fall back to procedural Rift Frame hull
      composeTestRule.runOnUiThread {
        RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      }
      settleUi()
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_procedural_fallback_layer"))
      assertTrue(
        "Low Graphics active must hide forged bitmap layers and display procedural fallback",
        composeTestRule.onAllNodesWithTag("rift_frame_forged_base_layer", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )

      // Restore Normal Graphics -> cached 2-layer forged hull immediately returns
      composeTestRule.runOnUiThread {
        RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      }
      settleUi()
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_forged_base_layer", "rift_frame_forged_flux_layer"))

      // 5. Verify 5-bay bottom dock unshifted and Subspace Comms 100% untouched
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "5-bay bottom dock '$dockTag' must remain unshifted on Build #446 Rift Frame Forge",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(previousLowGraphics)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameShardForgeService.resetForTests()
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun topLeftHelmLabelAndOverwatchAccentContrastGuard_build447() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    HubDynamicHudAccentPolicy.resetForTests(context)
    HubCockpitShellAccentCache.clearForTests()

    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#447), and Build #447 policy flags
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 447 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 447,
    )
    assertEquals(
      "BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      BuildConfig.VERSION_CODE,
    )
    assertEquals(
      "BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>",
      "1.0.$CURRENT_RIFT_BUILD_VERSION",
      BuildConfig.VERSION_NAME,
    )
    assertEquals(
      "Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION",
      CURRENT_RIFT_BUILD_VERSION,
      RIFT_FULL_CHANGELOG.first().buildNumber,
    )
    assertEquals(
      "Latest changelog entry must carry LATEST RELEASE badge",
      "LATEST RELEASE",
      RIFT_FULL_CHANGELOG.first().badgeLabel,
    )
    assertTrue(
      "Only the latest changelog entry may carry LATEST RELEASE",
      RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Cumulative changelog must preserve BUILD #1, BUILD #446, and BUILD #447",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 446 } &&
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 447 },
    )
    assertTrue(
      "Build #447 policy flags must be enabled",
      HubUnifiedLayoutPolicy.TOP_LEFT_HELM_SINGLE_WORD_LABEL_ENABLED &&
        HubUnifiedLayoutPolicy.OVERWATCH_RIFT_FRAME_ACCENT_CONTRAST_GUARD_ENABLED &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    // 2. Deterministic Overwatch accent contrast guard unit verification
    val fluxPrimary = androidx.compose.ui.graphics.Color(0xFFFB7185) // Unstable Rift rose-crimson
    val fluxSecondary = androidx.compose.ui.graphics.Color(0xFFFDE047) // Unstable Rift solar-gold
    val clearCyan = androidx.compose.ui.graphics.Color(0xFF22D3EE)
    val clearResult =
      HubOverwatchAccentContrastGuard.resolveContrastingRiftFrameAccent(
        candidateAccent = clearCyan,
        overwatchFluxPrimary = fluxPrimary,
        overwatchFluxSecondary = fluxSecondary,
        skinPaletteCandidates = listOf(androidx.compose.ui.graphics.Color(0xFF38BDF8)),
      )
    assertFalse("Well-separated accent must not be unnecessarily shifted", clearResult.contrastAdjusted)
    assertEquals(HubOverwatchAccentContrastGuard.STRATEGY_ORIGINAL_CLEAR, clearResult.strategy)
    assertEquals(clearCyan, clearResult.resolvedAccent)

    // Clashing accent with contrasting equipped skin candidate selects from equipped ship skin palette
    val clashingRose = androidx.compose.ui.graphics.Color(0xFFF43F5E)
    val skinCyanCandidate = androidx.compose.ui.graphics.Color(0xFF2DD4BF)
    val skinResult =
      HubOverwatchAccentContrastGuard.resolveContrastingRiftFrameAccent(
        candidateAccent = clashingRose,
        overwatchFluxPrimary = fluxPrimary,
        overwatchFluxSecondary = fluxSecondary,
        skinPaletteCandidates = listOf(clashingRose, skinCyanCandidate),
      )
    assertTrue("Clashing accent must be adjusted by contrast guard", skinResult.contrastAdjusted)
    assertEquals(HubOverwatchAccentContrastGuard.STRATEGY_SKIN_PALETTE_CANDIDATE, skinResult.strategy)
    assertFalse(
      "Resolved skin candidate must no longer clash with Overwatch ring flux",
      HubOverwatchAccentContrastGuard.isClashingWithFlux(skinResult.resolvedAccent, fluxPrimary, fluxSecondary),
    )

    // Clashing accent when all skin candidates also clash smoothly shifts luminance/saturation
    val shiftResult =
      HubOverwatchAccentContrastGuard.resolveContrastingRiftFrameAccent(
        candidateAccent = clashingRose,
        overwatchFluxPrimary = fluxPrimary,
        overwatchFluxSecondary = fluxSecondary,
        skinPaletteCandidates = listOf(clashingRose, fluxPrimary, fluxSecondary),
      )
    assertTrue("Clashing accent with clashing skin candidates must shift smoothly", shiftResult.contrastAdjusted)
    assertEquals(HubOverwatchAccentContrastGuard.STRATEGY_SMOOTH_LUMINANCE_SATURATION_SHIFT, shiftResult.strategy)
    assertFalse(
      "Shifted accent must not clash with Overwatch ring flux",
      HubOverwatchAccentContrastGuard.isClashingWithFlux(shiftResult.resolvedAccent, fluxPrimary, fluxSecondary),
    )

    // End-to-end Rift Frame palette resolution with custom accent matching Unstable Rift flux primary
    val riftFrameClashingPalette =
      HubDynamicHudAccentPolicy.resolveHubAccentPalette(
        shipId = 10,
        trimStyleId = 4,
        dynamicEnabled = true,
        customFrameAccentHex = HubHarnessedRiftType.UNSTABLE_RIFT.primaryFluxHex,
      )
    assertTrue(
      "Rift Frame accent matching Unstable Rift flux must trigger contrast guard",
      riftFrameClashingPalette.overwatchContrastResult?.contrastAdjusted == true,
    )
    assertFalse(
      "Guarded Rift Frame primaryTrim must never blend with Unstable Rift Overwatch flux",
      HubOverwatchAccentContrastGuard.isClashingWithFlux(
        riftFrameClashingPalette.primaryTrim,
        riftFrameClashingPalette.fluxTubePrimaryColor,
        riftFrameClashingPalette.fluxTubeSecondaryColor,
      ),
    )
    assertFalse("Guarded palette must keep text colors neutral", riftFrameClashingPalette.tintsTextColors)
    assertFalse(
      "Guarded multi-tone bulkhead must keep primary and secondary distinct",
      riftFrameClashingPalette.bulkheadPrimaryArmorColor == riftFrameClashingPalette.bulkheadSecondaryBevelColor,
    )

    // All 8 canonical ships with dynamic accents ON must produce non-blending primary accents against their Overwatch flux
    listOf(1, 4, 5, 6, 7, 8, 9, 10).forEach { sid ->
      val p = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = sid, trimStyleId = 0, dynamicEnabled = true)
      assertFalse(
        "Ship $sid primaryTrim must never blend with its Overwatch ring flux energy",
        HubOverwatchAccentContrastGuard.isClashingWithFlux(p.primaryTrim, p.fluxTubePrimaryColor, p.fluxTubeSecondaryColor),
      )
      assertFalse("Ship $sid dynamic palette must never tint text colors", p.tintsTextColors)
    }

    // 3. 960x540 Compose UI check: top-left HELM label across Hub & sub-bays, >= 48dp touch target,
    // front-camera safe left inset, zero stray back button, untouched Brightness slider / Forge / Comms
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "RIFT FRAME",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "320",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VEX_PRIME",
            syndicateTag = "VEX",
            syndicateName = "VEX VANGUARD",
            activeShipId = 10,
            bestShipId = 10,
            riftShards = 120L,
            unreadCommsCount = 1,
            currentUserId = "pilot_1",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    fun assertTopLeftHelmLabelValid(contextLabel: String) {
      val triggerNodes =
        composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue("$contextLabel: top-left Helm trigger must be mounted", triggerNodes.isNotEmpty())
      val trigger = triggerNodes.first()
      val dens = trigger.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue(
        "$contextLabel: top-left Helm trigger width must be >= 48dp (was ${trigger.size.width / dens}dp)",
        trigger.size.width / dens >= 47.5f,
      )
      assertTrue(
        "$contextLabel: top-left Helm trigger height must be >= 48dp (was ${trigger.size.height / dens}dp)",
        trigger.size.height / dens >= 47.5f,
      )
      val cueNodes =
        composeTestRule.onAllNodesWithTag("hub_top_left_helm_cue", useUnmergedTree = true).fetchSemanticsNodes()
      assertTrue("$contextLabel: top-left trigger must render calm rotating Helm cue", cueNodes.isNotEmpty())
      val cueNode = cueNodes.first()
      assertTrue(
        "$contextLabel: legacy HELM text label must remain removed",
        composeTestRule.onAllNodesWithTag("hub_top_left_helm_label", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertTrue(
        "$contextLabel: Helm cue must sit inside the top-left trigger bounds with left safe padding",
        cueNode.boundsInRoot.left >= trigger.boundsInRoot.left - 1f &&
          cueNode.boundsInRoot.right <= trigger.boundsInRoot.right + 1f &&
          cueNode.boundsInRoot.bottom <= trigger.boundsInRoot.bottom + 1f,
      )
      assertTrue(
        "$contextLabel: stray back-button artifact must remain absent",
        composeTestRule.onAllNodesWithTag("open_stage_back_label_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
    }

    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    // Verify on HUB_MAIN
    assertTopLeftHelmLabelValid("HUB_MAIN")
    assertNoTagOverlap("nexus_node_helm_systems", "nexus_top_callsign")

    // Verify on Hangar Deck and Rift Frame (FORGE HULL tab untouched)
    clickFirstTag("nexus_node_hangar_deck")
    assertTopLeftHelmLabelValid("HANGAR_BAY")
    clickFirstTag("hangar_bay_ship_10")
    clickFirstTag("overwatch_customize_rift_frame_btn")
    assertTopLeftHelmLabelValid("RIFT_FRAME_BAY")
    assertAllVisibleTagsInsideRoot(listOf("sub_screen_tab_2"))

    // Tap top-left HELM button -> Helm Systems opens cleanly, HELM label stays visible, Overwatch brightness dial intact
    clickFirstTag("nexus_node_helm_systems")
    assertTopLeftHelmLabelValid("HELM_CODEX_BAY")
    clickFirstTag("helm_systems_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("helm_background_brightness_tile"))
    clickFirstTag("helm_background_brightness_tile")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_slider_arc_dial", "overwatch_slider_reset_default", "overwatch_slider_done_button"))
    clickFirstTag("overwatch_slider_done_button")

    // Verify 5-bay bottom dock unshifted and Subspace Comms 100% untouched
    HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
      val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
      val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
      val base = mainDockCenters.getValue(dockTag)
      assertTrue(
        "5-bay bottom dock '$dockTag' must remain unshifted on Build #447",
        abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
      )
    }
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-xhdpi")
  fun overwatchBrightnessArcSettingsDeduplicationAndDossierAccountMove_build448() {
    // 1. Version lockstep, changelog history, and Build #448 policy invariants
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 448", CURRENT_RIFT_BUILD_VERSION >= 448)
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", CURRENT_RIFT_BUILD_VERSION, BuildConfig.VERSION_CODE)
    assertEquals("BuildConfig.VERSION_NAME must match 1.0.<build>", "1.0.$CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_NAME)
    assertEquals("Top changelog entry must match CURRENT_RIFT_BUILD_VERSION", CURRENT_RIFT_BUILD_VERSION, RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals(
      "Exactly one changelog entry may carry LATEST RELEASE badge",
      1,
      RIFT_FULL_CHANGELOG.count { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue("BUILD #1 history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("BUILD #447 history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 447 })
    assertTrue("BUILD #448 entry must exist", RIFT_FULL_CHANGELOG.any { it.buildNumber == 448 })
    assertTrue(HubUnifiedLayoutPolicy.OVERWATCH_BACKGROUND_BRIGHTNESS_ONLY_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.OVERWATCH_SLIDER_RESET_ABOVE_DONE_STACK_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.OVERWATCH_SLIDER_DUPLICATE_DONE_REMOVED)
    assertTrue(HubUnifiedLayoutPolicy.HELM_LEGACY_SHIP_ART_TOGGLES_REMOVED)
    assertTrue(HubUnifiedLayoutPolicy.HELM_ACCOUNT_SWITCH_MOVED_TO_DOSSIER)
    assertTrue(HubUnifiedLayoutPolicy.HELM_DUPLICATE_TARGET_ASSIST_REMOVED)
    assertTrue(HubUnifiedLayoutPolicy.HELM_DYNAMIC_HUD_ACCENTS_CARD_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.HELM_CONTROLS_ACTION_CLARITY_NO_DIAGRAM_ENABLED)

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    RiftCalibrationState.setBackgroundBrightness(1.35f, context)
    HubDynamicHudAccentPolicy.setEnabled(true, context)

    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var switchAccountClicks = 0
    var capturedDensity = 2f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "INTERCEPTOR MK-I",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1820",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_448",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 999L,
            unreadCommsCount = 2,
            currentUserId = "pilot_448_uid",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            onSwitchAccount = { switchAccountClicks += 1 },
            liveResonance = 1820,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = true,
            cloudSyncHealth = CloudSyncHealth(isConnected = true, statusLabel = "SYNCED"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    val dockDriftTolPx = 1.5f * capturedDensity
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
        val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }

    // 2. Open Helm Systems via top-left HELM trigger -> verify deduplicated Controls + Dynamic HUD Accents card
    clickFirstTag("nexus_node_helm_systems")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_top_left_helm_cue",
        "helm_open_stage_left_content",
        "helm_target_assist_toggle",
        "helm_dynamic_hud_accents_toggle",
      ),
    )
    assertTrue(
      "Duplicate out-of-match bottom strip helm_quick_settings_bar must be removed",
      composeTestRule.onAllNodesWithTag("helm_quick_settings_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertTrue(
      "Duplicate bottom Target Assist button helm_quick_target_assist_toggle must be removed",
      composeTestRule.onAllNodesWithTag("helm_quick_target_assist_toggle", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertEquals(
      "Exactly one Target Assist toggle card must exist on Controls tab",
      1,
      composeTestRule.onAllNodesWithTag("helm_target_assist_toggle", useUnmergedTree = true).fetchSemanticsNodes().size,
    )
    val stageBounds =
      composeTestRule.onAllNodesWithTag("helm_open_stage_left_content", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val dynamicAccentsNode =
      composeTestRule.onAllNodesWithTag("helm_dynamic_hud_accents_toggle", useUnmergedTree = true).fetchSemanticsNodes().first()
    val dynDens = dynamicAccentsNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Dynamic HUD Accents must render as a card inside the Settings grid stage (not a bottom strip)",
      dynamicAccentsNode.boundsInRoot.top >= stageBounds.top - 2f * dynDens &&
        dynamicAccentsNode.boundsInRoot.bottom <= stageBounds.bottom + 2f * dynDens &&
        dynamicAccentsNode.size.height / dynDens >= 47.5f,
    )
    clickFirstTag("helm_dynamic_hud_accents_toggle")
    assertFalse("Dynamic HUD Accents card must toggle persisted state OFF", HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled)
    clickFirstTag("helm_dynamic_hud_accents_toggle")
    assertTrue("Dynamic HUD Accents card must toggle persisted state ON", HubDynamicHudAccentPolicy.dynamicHudAccentsEnabled)

    // Verify Controls action descriptions prioritize clarity without controller diagrams
    runCatching {
      composeTestRule.onAllNodesWithTag("gamepad_bind_slot_primary_fire", useUnmergedTree = true).onFirst().performScrollTo()
    }
    settleUi()
    val primaryBindNode =
      composeTestRule.onAllNodesWithTag("gamepad_bind_slot_primary_fire", useUnmergedTree = false).fetchSemanticsNodes().first()
    val primaryBindText =
      (if (SemanticsProperties.Text in primaryBindNode.config) primaryBindNode.config[SemanticsProperties.Text] else emptyList())
        .joinToString(" ") { it.text }
    assertTrue(
      "Controls card must show clear action description (got '$primaryBindText')",
      primaryBindText.contains("Fire primary weapon", ignoreCase = true),
    )

    // 3. Switch to SYSTEM tab -> verify legacy ship-art toggles, Account Switch, and stage brightness bar are removed
    clickFirstTag("helm_systems_tab_2")
    assertAllVisibleTagsInsideRoot(listOf("helm_low_graphics_toggle", "helm_background_brightness_tile"))
    listOf(
      "helm_ship_art_set_1",
      "helm_ship_art_set_2",
      "helm_ship_art_set_3",
      "helm_switch_account",
      "helm_background_brightness_slider",
    ).forEach { removedTag ->
      assertTrue(
        "Legacy/moved control '$removedTag' must be completely absent from Settings -> SYSTEM",
        composeTestRule.onAllNodesWithTag(removedTag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
    }

    // 4. Open Background Brightness strictly inside Overwatch ring -> verify widened arc, clean title, Reset Default above Done, single Done
    clickFirstTag("helm_background_brightness_tile")
    assertAllVisibleTagsInsideRoot(
      listOf(
        "hub_overwatch_portal_ring",
        "overwatch_slider_workbench",
        "overwatch_slider_title",
        "overwatch_slider_arc_dial",
        "overwatch_slider_reset_default",
        "overwatch_slider_done_button",
      ),
    )
    assertEquals(
      "Duplicate bottom-scoop Done button must be absent during Overwatch brightness slider",
      0,
      composeTestRule.onAllNodesWithTag("overwatch_bottom_scoop_done_btn", useUnmergedTree = true).fetchSemanticsNodes().size,
    )
    assertEquals(
      "Exactly one Done button must exist inside Overwatch brightness workbench",
      1,
      composeTestRule.onAllNodesWithTag("overwatch_slider_done_button", useUnmergedTree = true).fetchSemanticsNodes().size,
    )
    val ringBounds =
      composeTestRule.onAllNodesWithTag("hub_overwatch_portal_ring", useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
    val titleNode =
      composeTestRule.onAllNodesWithTag("overwatch_slider_title", useUnmergedTree = true).fetchSemanticsNodes().first()
    val titleText = titleNode.config[SemanticsProperties.Text].joinToString("") { it.text }
    assertEquals("Brightness header must use concise 'Background Brightness' copy", "Background Brightness", titleText)
    assertTrue(
      "Background Brightness title must stay strictly inside Overwatch ring without clipping",
      titleNode.boundsInRoot.left >= ringBounds.left - 2f * capturedDensity &&
        titleNode.boundsInRoot.right <= ringBounds.right + 2f * capturedDensity &&
        titleNode.boundsInRoot.top >= ringBounds.top - 2f * capturedDensity,
    )
    val dialNode =
      composeTestRule.onAllNodesWithTag("overwatch_slider_arc_dial", useUnmergedTree = true).fetchSemanticsNodes().first()
    val dialDens = dialNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Overwatch brightness adjustment arc must be widened (>= 140dp, was ${dialNode.size.width / dialDens}dp)",
      dialNode.size.width / dialDens >= 140f,
    )
    val resetNode =
      composeTestRule.onAllNodesWithTag("overwatch_slider_reset_default", useUnmergedTree = true).fetchSemanticsNodes().first()
    val doneNode =
      composeTestRule.onAllNodesWithTag("overwatch_slider_done_button", useUnmergedTree = true).fetchSemanticsNodes().first()
    val btnDens = resetNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Reset Default button must meet >= 48dp touch height (was ${resetNode.size.height / btnDens}dp)",
      resetNode.size.height / btnDens >= 47.5f,
    )
    assertTrue(
      "Done button must meet >= 48dp touch height (was ${doneNode.size.height / btnDens}dp)",
      doneNode.size.height / btnDens >= 47.5f,
    )
    assertTrue(
      "Reset Default must stack cleanly above Done inside Overwatch ring (resetBottom=${resetNode.boundsInRoot.bottom}, doneTop=${doneNode.boundsInRoot.top})",
      resetNode.boundsInRoot.bottom <= doneNode.boundsInRoot.top + 2f * btnDens &&
        doneNode.boundsInRoot.bottom <= ringBounds.bottom + 2f * btnDens,
    )

    // Tap Reset Default -> resets persisted brightness to 1.0f; tap Done -> closes workbench
    clickFirstTag("overwatch_slider_reset_default")
    assertEquals("Reset Default must restore 100% backdrop brightness", 1.0f, RiftCalibrationState.backgroundBrightness, 0.01f)
    clickFirstTag("overwatch_slider_done_button")
    assertTrue(
      "Done button must close Overwatch brightness workbench",
      composeTestRule.onAllNodesWithTag("overwatch_slider_workbench", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    // 5. Open Pilot Dossier -> verify Account ID / Switch Pilot moved cleanly into Dossier and preserves switch flow
    clickFirstTag("nexus_top_callsign")
    assertAllVisibleTagsInsideRoot(listOf("dossier_left_identity_bay", "dossier_btn_switch_account"))
    val dossierSwitchNode =
      composeTestRule.onAllNodesWithTag("dossier_btn_switch_account", useUnmergedTree = false).fetchSemanticsNodes().first()
    val dDens = dossierSwitchNode.layoutInfo.density.density.coerceAtLeast(0.5f)
    assertTrue(
      "Dossier Account ID / Switch Pilot card must meet >= 48dp touch height (was ${dossierSwitchNode.size.height / dDens}dp)",
      dossierSwitchNode.size.height / dDens >= 47.5f,
    )
    val dossierSwitchText =
      (if (SemanticsProperties.Text in dossierSwitchNode.config) dossierSwitchNode.config[SemanticsProperties.Text] else emptyList())
        .joinToString(" ") { it.text }
    assertTrue(
      "Dossier Account card must display Account ID and SWITCH PILOT action (got '$dossierSwitchText')",
      dossierSwitchText.contains("ACCOUNT ID", ignoreCase = true) &&
        dossierSwitchText.contains("SWITCH PILOT", ignoreCase = true) &&
        dossierSwitchText.contains("PILOT_44", ignoreCase = true),
    )
    clickFirstTag("dossier_btn_switch_account")
    assertAllVisibleTagsInsideRoot(listOf("overwatch_action_confirm_button"))
    clickFirstTag("overwatch_action_confirm_button")
    assertEquals("Confirming Switch Pilot in Dossier Overwatch must invoke onSwitchAccount", 1, switchAccountClicks)

    // 6. Verify 5-bay bottom dock order/positions locked and Subspace Comms 100% untouched
    HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
      val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
      val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
      val base = mainDockCenters.getValue(dockTag)
      assertTrue(
        "5-bay bottom dock '$dockTag' must remain unshifted on Build #448",
        abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
      )
    }
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-xhdpi")
  fun riftFrameStatHullsOfflineForgeHelmLabelAndOverwatchContrast_build449() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val previousLowGraphics = RiftSpriteBaker.lowGraphicsMode

    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#449), and Build #449 policy invariants
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 449", CURRENT_RIFT_BUILD_VERSION >= 449)
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", CURRENT_RIFT_BUILD_VERSION, BuildConfig.VERSION_CODE)
    assertEquals("BuildConfig.VERSION_NAME must match 1.0.<build>", "1.0.$CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_NAME)
    assertEquals("Top changelog entry must match CURRENT_RIFT_BUILD_VERSION", CURRENT_RIFT_BUILD_VERSION, RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals(
      "Exactly one changelog entry may carry LATEST RELEASE badge",
      1,
      RIFT_FULL_CHANGELOG.count { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue("BUILD #1 history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("BUILD #448 history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 448 })
    assertTrue("BUILD #449 entry must exist", RIFT_FULL_CHANGELOG.any { it.buildNumber == 449 })
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_PREMADE_STAT_HULLS_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_OFFLINE_ZERO_PROXY_ERROR_FALLBACK_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_STAT_HULL_LOW_GFX_PROCEDURAL_FALLBACK_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_CALM_CORE_AND_EXHAUST_MOTION_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.TOP_LEFT_HELM_SINGLE_WORD_LABEL_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.OVERWATCH_RIFT_FRAME_ACCENT_CONTRAST_GUARD_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT)

    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameStatHullResolver.clearCacheForTests()
      RiftFrameShardForgeService.resetForTests()
      HubDynamicHudAccentPolicy.resetForTests(context)
      HubCockpitShellAccentCache.clearForTests()

      // 2. Verify all 5 highest-stat hulls (Max Flux, Regen, Max Speed, Thrust, Turn) map cleanly and load locally
      val statSlots =
        listOf(
          RiftFrameStatHullArchetype.MAX_FLUX to CustomShipLoadoutSlot(maxFluxPts = 32, rechargePts = 12, speedPts = 10, thrustPts = 10, turnPts = 10),
          RiftFrameStatHullArchetype.REGEN to CustomShipLoadoutSlot(maxFluxPts = 10, rechargePts = 32, speedPts = 12, thrustPts = 10, turnPts = 10),
          RiftFrameStatHullArchetype.MAX_SPEED to CustomShipLoadoutSlot(maxFluxPts = 10, rechargePts = 10, speedPts = 32, thrustPts = 12, turnPts = 10),
          RiftFrameStatHullArchetype.THRUST to CustomShipLoadoutSlot(maxFluxPts = 10, rechargePts = 10, speedPts = 10, thrustPts = 32, turnPts = 12),
          RiftFrameStatHullArchetype.TURN to CustomShipLoadoutSlot(maxFluxPts = 10, rechargePts = 10, speedPts = 10, thrustPts = 12, turnPts = 32),
        )
      val resolvedBaseDrawables = mutableSetOf<String>()
      statSlots.forEach { (expectedArch, slot) ->
        val actualArch = RiftFrameStatHullResolver.resolveHighestStatArchetype(slot)
        assertEquals("Highest stat slot must map to $expectedArch", expectedArch, actualArch)
        val baseResName = RiftFrameStatHullResolver.resolveBestResourceName(context, actualArch.baseDrawableCandidates)
        assertTrue("Stat hull $expectedArch must resolve a local bundled base drawable", !baseResName.isNullOrBlank())
        resolvedBaseDrawables.add(baseResName!!)
        val layers = RiftFrameStatHullResolver.resolveLocalStatHullLayers(context, actualArch, lowGraphics = false)
        assertTrue("Stat hull $expectedArch must decode 2-layer local bitmaps instantly", layers != null && layers.baseHull.width > 0 && layers.fluxLayer.width > 0)
        // Low Graphics must immediately return null so procedural fallback takes over
        assertEquals(
          "Low Graphics must return null for $expectedArch to trigger procedural fallback",
          null,
          RiftFrameStatHullResolver.resolveLocalStatHullLayers(context, actualArch, lowGraphics = true),
        )
      }
      assertEquals("All 5 stat hulls must resolve distinct pre-made base hull assets", 5, resolvedBaseDrawables.size)

      // 3. Verify zero proxy-error dead ends & 0 Shards charged offline or with unconfigured proxy
      val thrustSlot = statSlots[3].second
      runBlocking {
        val offlineRes =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = thrustSlot,
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            isInMatch = false,
            isNetworkOnline = false,
            availableShards = 50L,
            proxyUrl = "",
            clientHook = HttpProxyRiftFrameForgeClient,
          )
        assertTrue(
          "Offline Rift Frame forge must load pre-made Thrust hull locally with 0 Shards charged",
          offlineRes is RiftFrameForgeOutcome.Success &&
            offlineRes.usedLocalStatHull &&
            offlineRes.shardsSpent == 0L &&
            offlineRes.remainingShards == 50L &&
            offlineRes.statHullArchetype == RiftFrameStatHullArchetype.THRUST &&
            !offlineRes.statusMessage.contains("not configured", ignoreCase = true),
        )
      }
      RiftFrameForgedHullCache.clearAllForTests(context)

      // 4. Verify Overwatch contrast guard guarantees clear hue/luminance separation for Rift Frame across all Rift Core flux types
      HubHarnessedRiftType.entries.forEach { riftType ->
        val fluxPrimary = androidx.compose.ui.graphics.Color(riftType.primaryFluxHex)
        val fluxSecondary = androidx.compose.ui.graphics.Color(riftType.secondaryFluxHex)
        val guarded =
          HubOverwatchAccentContrastGuard.resolveContrastingRiftFrameAccent(
            candidateAccent = fluxPrimary,
            overwatchFluxPrimary = fluxPrimary,
            overwatchFluxSecondary = fluxSecondary,
            skinPaletteCandidates = listOf(fluxPrimary, androidx.compose.ui.graphics.Color(0xFFFACC15), androidx.compose.ui.graphics.Color(0xFF00F5D4)),
          )
        assertTrue("Clashing Rift Frame accent vs ${riftType.displayName} must be adjusted", guarded.contrastAdjusted)
        assertFalse(
          "Resolved Rift Frame accent must not clash with ${riftType.displayName} flux tubes",
          HubOverwatchAccentContrastGuard.isClashingWithFlux(guarded.resolvedAccent, fluxPrimary, fluxSecondary),
        )
      }
      val riftFramePalette =
        HubDynamicHudAccentPolicy.resolveHubAccentPalette(
          shipId = 10,
          trimStyleId = 0,
          dynamicEnabled = true,
        )
      assertFalse(
        "Rift Frame primary trim must maintain contrast against Overwatch flux tubes",
        HubOverwatchAccentContrastGuard.isClashingWithFlux(
          riftFramePalette.primaryTrim,
          riftFramePalette.fluxTubePrimaryColor,
          riftFramePalette.fluxTubeSecondaryColor,
        ),
      )

      // 5. Full 960x540 Compose UI verification: live stat-hull switching, offline 1-tap zero-Shard apply,
      //    Low Graphics procedural fallback, top-left HELM label, 5-bay dock lock, and Subspace Comms untouched
      val sampleInstances = buildSampleOverwatchInstances()
      val samplePilots = buildSamplePilots()
      val sampleSyndicates = buildSampleSyndicates()
      val sampleLeaderboard = buildSampleLeaderboard()
      var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
      var activeSlot by mutableStateOf(statSlots[0].second) // MAX_FLUX highest
      var shardBalance by mutableStateOf(120L)
      var capturedDensity = 2f

      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "RIFT FRAME",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "1820",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_449",
              syndicateTag = "NOVA",
              syndicateName = "SOLAR NOVA",
              activeShipId = 10,
              bestShipId = 10,
              riftShards = shardBalance,
              unreadCommsCount = 2,
              currentUserId = "pilot_449",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              activeCustomSlotId = "Frame A",
              activeCustomSlot = activeSlot,
              onSaveCustomSlot = { activeSlot = it },
              liveResonance = 1820,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = false, // Offline mode — zero proxy error dead ends!
              cloudSyncHealth = CloudSyncHealth(isConnected = false, statusLabel = "OFFLINE"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      // Verify top-left calm Helm cue & >= 48dp touch bounds on HUB_MAIN (zero HELM/HELI text)
      val helmTrigger =
        composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().first()
      val hDens = helmTrigger.layoutInfo.density.density.coerceAtLeast(0.5f)
      assertTrue("Top-left Helm trigger must be >= 48dp", helmTrigger.size.width / hDens >= 47.5f && helmTrigger.size.height / hDens >= 47.5f)
      assertAllVisibleTagsInsideRoot(listOf("hub_top_left_helm_cue"))
      assertTrue(
        "Top-left Helm trigger must not display legacy HELM/HELI text label",
        composeTestRule.onAllNodesWithTag("hub_top_left_helm_label", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )

      val dockDriftTolPx = 1.5f * capturedDensity
      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
          val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }

      // Open Hangar -> Ship 10 -> Rift Frame Drydock -> verify pre-made MAX_FLUX stat hull renders immediately
      clickFirstTag("nexus_node_hangar_deck")
      clickFirstTag("hangar_bay_ship_10")
      clickFirstTag("overwatch_customize_rift_frame_btn")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hub_top_left_helm_cue",
          "overwatch_rift_frame_drydock",
          "rift_frame_stat_hull_MAX_FLUX",
          "rift_frame_stat_hull_base_layer",
          "rift_frame_stat_hull_flux_layer",
        ),
      )

      // Update highest stat to MAX_SPEED -> live Drydock hull swaps immediately to MAX_SPEED pre-made hull
      activeSlot = statSlots[2].second
      settleUi()
      assertAllVisibleTagsInsideRoot(
        listOf(
          "rift_frame_stat_hull_MAX_SPEED",
          "rift_frame_stat_hull_base_layer",
          "rift_frame_stat_hull_flux_layer",
        ),
      )

      // Open FORGE HULL tab offline -> 1-tap equip works cleanly with 0 Shards charged & zero proxy error
      clickFirstTag("sub_screen_tab_2")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "rift_frame_forge_stage_bay",
          "rift_frame_stat_hull_badge",
          "rift_frame_forge_hull_btn",
          "rift_frame_forge_status_banner",
        ),
      )
      clickFirstTag("rift_frame_forge_hull_btn")
      val statusNode =
        composeTestRule.onAllNodesWithTag("rift_frame_forge_status_banner", useUnmergedTree = true).fetchSemanticsNodes().first()
      val statusText = statusNode.config[SemanticsProperties.Text].joinToString(" ") { it.text }
      assertFalse("Offline stat-hull equip must never show a proxy-unconfigured error (got '$statusText')", statusText.contains("not configured", ignoreCase = true))
      assertTrue("Offline stat-hull equip must confirm 0 Shards charged (got '$statusText')", statusText.contains("0 Shards", ignoreCase = true))
      assertEquals("Shard balance must remain untouched (0 Shards charged on local fallback)", 120L, shardBalance)

      // Toggle Low Graphics ON -> procedural Rift Frame fallback activates cleanly
      composeTestRule.runOnUiThread { RiftSpriteBaker.setLowGraphicsModeEnabled(true) }
      settleUi()
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_procedural_fallback_layer"))
      composeTestRule.runOnUiThread { RiftSpriteBaker.setLowGraphicsModeEnabled(false) }
      settleUi()

      // Verify 5-bay bottom dock unshifted and Subspace Comms 100% untouched
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "5-bay bottom dock '$dockTag' must remain unshifted on Build #449",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(previousLowGraphics)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameStatHullResolver.clearCacheForTests()
      RiftFrameShardForgeService.resetForTests()
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-xhdpi")
  fun riftFrameVisibleWeaponPickerStatHullsAndCalmHelmCue_build450() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val previousLowGraphics = RiftSpriteBaker.lowGraphicsMode

    // 1. Dynamic version lockstep, cumulative changelog (BUILD #1..#450), and Build #450 policy invariants
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 450", CURRENT_RIFT_BUILD_VERSION >= 450)
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", CURRENT_RIFT_BUILD_VERSION, BuildConfig.VERSION_CODE)
    assertEquals("BuildConfig.VERSION_NAME must match 1.0.<build>", "1.0.$CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_NAME)
    assertEquals("Top changelog entry must match CURRENT_RIFT_BUILD_VERSION", CURRENT_RIFT_BUILD_VERSION, RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals(
      "Exactly one changelog entry may carry LATEST RELEASE badge",
      1,
      RIFT_FULL_CHANGELOG.count { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue("BUILD #1 history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("BUILD #449 history must remain intact", RIFT_FULL_CHANGELOG.any { it.buildNumber == 449 })
    assertTrue("BUILD #450 entry must exist", RIFT_FULL_CHANGELOG.any { it.buildNumber == 450 })
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_VISIBLE_SEVEN_WEAPON_PICKER_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_FRAME_AE_STAT_HULL_MAPPING_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.TOP_LEFT_HELM_CALM_ROTATING_CUE_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.TOP_LEFT_HELM_TEXT_LABEL_REMOVED)
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_PREMADE_STAT_HULLS_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.OVERWATCH_RIFT_FRAME_ACCENT_CONTRAST_GUARD_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT)

    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameStatHullResolver.clearCacheForTests()
      RiftFrameShardForgeService.resetForTests()
      HubDynamicHudAccentPolicy.resetForTests(context)
      HubCockpitShellAccentCache.clearForTests()

      // 2. Verify Frame A..E deterministic Option 1 stat-hull mapping on tied/zeroed builds AND highest-stat overrides
      val frameDefaultExpectations =
        listOf(
          "Frame A" to RiftFrameStatHullArchetype.MAX_SPEED,
          "Frame B" to RiftFrameStatHullArchetype.MAX_FLUX,
          "Frame C" to RiftFrameStatHullArchetype.REGEN,
          "Frame D" to RiftFrameStatHullArchetype.THRUST,
          "Frame E" to RiftFrameStatHullArchetype.TURN,
        )
      frameDefaultExpectations.forEach { (slotId, expectedArch) ->
        val equalSlot =
          CustomShipLoadoutSlot(
            slotId = slotId,
            maxFluxPts = 10,
            rechargePts = 10,
            speedPts = 10,
            thrustPts = 10,
            turnPts = 10,
          )
        assertEquals(
          "Balanced $slotId must map deterministically to Option 1 hull $expectedArch",
          expectedArch,
          RiftFrameStatHullResolver.resolveHighestStatArchetype(equalSlot),
        )
        val localLayers = RiftFrameStatHullResolver.resolveLocalStatHullLayers(context, expectedArch, slotId = slotId, lowGraphics = false)
        assertTrue(
          "Option 1 hull $expectedArch must load local 2-layer textures instantly",
          localLayers != null && localLayers.baseHull.width > 0 && localLayers.fluxLayer.width > 0,
        )
        assertEquals(
          "Low Graphics must return null for $expectedArch so procedural fallback takes over",
          null,
          RiftFrameStatHullResolver.resolveLocalStatHullLayers(context, expectedArch, slotId = slotId, lowGraphics = true),
        )
      }

      // Highest allocated stat must override Frame A default cleanly
      val regenOverride = CustomShipLoadoutSlot(slotId = "Frame A", maxFluxPts = 8, rechargePts = 30, speedPts = 10, thrustPts = 8, turnPts = 8)
      assertEquals(RiftFrameStatHullArchetype.REGEN, RiftFrameStatHullResolver.resolveHighestStatArchetype(regenOverride))

      // Offline fallback charges 0 Shards and never emits an unconfigured proxy dead end
      runBlocking {
        val offlineRes =
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame C",
            slot = CustomShipLoadoutSlot(slotId = "Frame C", maxFluxPts = 10, rechargePts = 10, speedPts = 10, thrustPts = 10, turnPts = 10),
            riftType = HubHarnessedRiftType.CHRONO_RIFT,
            isInMatch = false,
            isNetworkOnline = false,
            availableShards = 75L,
            proxyUrl = "",
            clientHook = HttpProxyRiftFrameForgeClient,
          )
        assertTrue(
          "Offline Frame C forge must load pre-made Regen hull locally with 0 Shards charged",
          offlineRes is RiftFrameForgeOutcome.Success &&
            offlineRes.usedLocalStatHull &&
            offlineRes.shardsSpent == 0L &&
            offlineRes.remainingShards == 75L &&
            offlineRes.statHullArchetype == RiftFrameStatHullArchetype.REGEN &&
            !offlineRes.statusMessage.contains("not configured", ignoreCase = true),
        )
      }
      RiftFrameForgedHullCache.clearAllForTests(context)

      // 3. Verify Overwatch contrast guard maintains smooth, clear hue/luminance separation for Rift Frame
      val rfPalette = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 10, trimStyleId = 0, dynamicEnabled = true)
      assertFalse(
        "Rift Frame accent must stay clearly separated from Overwatch flux tubes",
        HubOverwatchAccentContrastGuard.isClashingWithFlux(
          rfPalette.primaryTrim,
          rfPalette.fluxTubePrimaryColor,
          rfPalette.fluxTubeSecondaryColor,
        ),
      )

      // 4. Full 960x540 Compose UI verification:
      //    - Top-left Helm cue has zero HELM/HELI text & >= 48dp bounds
      //    - All 7 roster Primary and 7 roster Secondary weapons visible up front with point costs, role tags, and >= 48dp touch targets
      //    - 5-bay bottom dock unshifted & Subspace Comms untouched
      val sampleInstances = buildSampleOverwatchInstances()
      val samplePilots = buildSamplePilots()
      val sampleSyndicates = buildSampleSyndicates()
      val sampleLeaderboard = buildSampleLeaderboard()
      var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
      var activeSlot by mutableStateOf(CustomShipLoadoutSlot(slotId = "Frame A", maxFluxPts = 10, rechargePts = 10, speedPts = 22, thrustPts = 8, turnPts = 8))
      var shardBalance by mutableStateOf(150L)
      var capturedDensity = 2f

      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "RIFT FRAME",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "1820",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_450",
              syndicateTag = "NOVA",
              syndicateName = "SOLAR NOVA",
              activeShipId = 10,
              bestShipId = 10,
              riftShards = shardBalance,
              unreadCommsCount = 2,
              currentUserId = "pilot_450",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              activeCustomSlotId = activeSlot.slotId,
              activeCustomSlot = activeSlot,
              onSaveCustomSlot = { activeSlot = it },
              liveResonance = 1820,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = false,
              cloudSyncHealth = CloudSyncHealth(isConnected = false, statusLabel = "OFFLINE"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      fun assertCalmHelmCueNoText(stageName: String) {
        val triggerNode =
          composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = false).fetchSemanticsNodes().first()
        val dens = triggerNode.layoutInfo.density.density.coerceAtLeast(0.5f)
        assertTrue(
          "$stageName: top-left Helm trigger must be >= 48dp (was ${triggerNode.size.width / dens}x${triggerNode.size.height / dens}dp)",
          triggerNode.size.width / dens >= 47.5f && triggerNode.size.height / dens >= 47.5f,
        )
        val mergedTexts =
          (if (SemanticsProperties.Text in triggerNode.config) triggerNode.config[SemanticsProperties.Text] else emptyList())
            .joinToString(" ") { it.text }
        assertFalse("$stageName: top-left trigger must NOT contain HELM text (got '$mergedTexts')", mergedTexts.contains("HELM", ignoreCase = true))
        assertFalse("$stageName: top-left trigger must NOT contain HELI text (got '$mergedTexts')", mergedTexts.contains("HELI", ignoreCase = true))
        assertTrue(
          "$stageName: legacy hub_top_left_helm_label must not exist",
          composeTestRule.onAllNodesWithTag("hub_top_left_helm_label", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
        )
        assertAllVisibleTagsInsideRoot(listOf("hub_top_left_helm_cue"))
      }

      assertCalmHelmCueNoText("HUB_MAIN")

      val dockDriftTolPx = 1.5f * capturedDensity
      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
          val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }

      // Navigate Hangar -> Ship 10 -> Rift Frame Customizer
      clickFirstTag("nexus_node_hangar_deck")
      clickFirstTag("hangar_bay_ship_10")
      clickFirstTag("overwatch_customize_rift_frame_btn")
      assertCalmHelmCueNoText("RIFT_FRAME_BAY")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "rift_frame_left_loadout_bay",
          "rift_frame_budget_summary",
          "rift_frame_weapon_tab_pri",
          "rift_frame_weapon_tab_sec",
          "rift_frame_visible_weapon_grid",
          "rift_frame_stat_hull_MAX_SPEED",
        ),
      )

      // Verify ALL 7 roster Primary weapons are visible up front with >= 48dp height, point costs, and role tags
      com.example.ui.RiftFrameVisibleWeaponCatalog.PRIMARY_SEVEN_ROSTER_IDS.forEach { priId ->
        val tag = "rift_frame_pri_${priId.lowercase(java.util.Locale.US)}"
        assertAllVisibleTagsInsideRoot(listOf(tag))
        val cardNode = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = false).fetchSemanticsNodes().first()
        val cDens = cardNode.layoutInfo.density.density.coerceAtLeast(0.5f)
        assertTrue(
          "Primary card '$tag' must meet >= 48dp touch height (was ${cardNode.size.height / cDens}dp)",
          cardNode.size.height / cDens >= 47.5f,
        )
        val cardText =
          (if (SemanticsProperties.Text in cardNode.config) cardNode.config[SemanticsProperties.Text] else emptyList())
            .joinToString(" ") { it.text }
        assertTrue("Primary card '$tag' must display point cost (got '$cardText')", cardText.contains("P"))
        assertTrue("Primary card '$tag' must display role tag separator (got '$cardText')", cardText.contains("•"))
      }

      // Switch to SECONDARY tab -> verify ALL 7 roster Secondary weapons are visible up front with >= 48dp height, point costs, and role tags
      clickFirstTag("rift_frame_weapon_tab_sec")
      com.example.ui.RiftFrameVisibleWeaponCatalog.SECONDARY_SEVEN_ROSTER_IDS.forEach { secId ->
        val tag = "rift_frame_sec_${secId.lowercase(java.util.Locale.US)}"
        assertAllVisibleTagsInsideRoot(listOf(tag))
        val cardNode = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = false).fetchSemanticsNodes().first()
        val cDens = cardNode.layoutInfo.density.density.coerceAtLeast(0.5f)
        assertTrue(
          "Secondary card '$tag' must meet >= 48dp touch height (was ${cardNode.size.height / cDens}dp)",
          cardNode.size.height / cDens >= 47.5f,
        )
        val cardText =
          (if (SemanticsProperties.Text in cardNode.config) cardNode.config[SemanticsProperties.Text] else emptyList())
            .joinToString(" ") { it.text }
        assertTrue("Secondary card '$tag' must display point cost (got '$cardText')", cardText.contains("P"))
        assertTrue("Secondary card '$tag' must display role tag separator (got '$cardText')", cardText.contains("•"))
      }

      // Tap a Secondary weapon -> Overwatch inspect opens & installs cleanly
      clickFirstTag("rift_frame_sec_mine")
      assertAllVisibleTagsInsideRoot(listOf("overwatch_weapon_inspect", "overwatch_bottom_scoop_install_btn"))
      clickFirstTag("overwatch_bottom_scoop_install_btn")
      assertEquals("MINE", activeSlot.secondaryType)

      // Verify 5-bay bottom dock unshifted & Subspace Comms 100% untouched
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "5-bay bottom dock '$dockTag' must remain unshifted on Build #450",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(previousLowGraphics)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameStatHullResolver.clearCacheForTests()
      RiftFrameShardForgeService.resetForTests()
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w960dp-h540dp-land-mdpi")
  fun riftFrameLiveArtSyncHangarSlotFixAndCoreSwitching_build451() {
    // 1. Dynamic version lockstep (>= 451), cumulative changelog BUILD #1..#451, and Build #451 policy flags
    assertTrue(
      "CURRENT_RIFT_BUILD_VERSION must be >= 451 (was $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 451,
    )
    assertEquals("BuildConfig.VERSION_CODE must match CURRENT_RIFT_BUILD_VERSION", CURRENT_RIFT_BUILD_VERSION, BuildConfig.VERSION_CODE)
    assertEquals("BuildConfig.VERSION_NAME must match 1.0.<CURRENT_RIFT_BUILD_VERSION>", "1.0.$CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_NAME)
    assertEquals("Latest changelog entry must match CURRENT_RIFT_BUILD_VERSION", CURRENT_RIFT_BUILD_VERSION, RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals("Latest changelog entry must carry LATEST RELEASE badge", "LATEST RELEASE", RIFT_FULL_CHANGELOG.first().badgeLabel)
    assertTrue("Only the latest changelog entry may carry LATEST RELEASE", RIFT_FULL_CHANGELOG.drop(1).none { it.badgeLabel == "LATEST RELEASE" })
    assertTrue("BUILD #1 must be preserved", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue("BUILD #450 must be preserved", RIFT_FULL_CHANGELOG.any { it.buildNumber == 450 })
    assertTrue("BUILD #451 must exist", RIFT_FULL_CHANGELOG.any { it.buildNumber == 451 })
    assertTrue(
      "Build #451 policy flags must all be enabled",
      HubUnifiedLayoutPolicy.RIFT_FRAME_HANGAR_SLOT_PURE_STAT_HULL_ENABLED &&
        HubUnifiedLayoutPolicy.RIFT_FRAME_MAIN_STAGE_LEGACY_STITCHED_REMOVED &&
        HubUnifiedLayoutPolicy.RIFT_FRAME_LIVE_CORE_WEAPON_STAT_SYNC_ENABLED &&
        HubUnifiedLayoutPolicy.RIFT_FRAME_CENTRAL_CORE_DIAMETER_FRAC == 0.40f &&
        HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val previousLowGraphics = RiftSpriteBaker.lowGraphicsMode
    try {
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameStatHullResolver.clearCacheForTests()
      HubStageShipArtworkCache.clearForTests()
      RiftFrameShardForgeService.resetForTests()

      // 2. Verify every Option 1 stat-hull archetype resolves ONLY pure ship_rift_frame_* drawables (NEVER unrelated ships!)
      val forbiddenShipTokens = listOf("pulsar", "quasar", "orion", "umbra", "solaris", "manta", "eclipse")
      val resolvedStageDrawables = mutableSetOf<String>()
      RiftFrameStatHullArchetype.entries.forEach { arch ->
        val allCandidates = arch.baseDrawableCandidates + arch.fluxDrawableCandidates
        allCandidates.forEach { name ->
          assertTrue("Archetype ${arch.name} candidate '$name' must start with ship_rift_frame_", name.startsWith("ship_rift_frame_"))
          forbiddenShipTokens.forEach { token ->
            assertFalse("Archetype ${arch.name} must never reference unrelated ship '$token' (got '$name')", name.contains(token, ignoreCase = true))
          }
        }
        val bestRes = RiftFrameStatHullResolver.resolveBestResourceName(context, arch.baseDrawableCandidates)
        assertNotNull("Archetype ${arch.name} must resolve an on-disk drawable", bestRes)
        assertTrue("Resolved drawable '$bestRes' must be a pure Rift Frame drawable", bestRes!!.startsWith("ship_rift_frame_"))

        // Activate slot tuned for this stat archetype and verify Main Hub HubStageShipArtworkCache uses Option 1 (no stitched ship-7 swap)
        val tunedSlot =
          when (arch) {
            RiftFrameStatHullArchetype.MAX_FLUX -> CustomShipLoadoutSlot(slotId = "Frame B", maxFluxPts = 28, rechargePts = 8, speedPts = 8, thrustPts = 8, turnPts = 8)
            RiftFrameStatHullArchetype.REGEN -> CustomShipLoadoutSlot(slotId = "Frame C", maxFluxPts = 8, rechargePts = 28, speedPts = 8, thrustPts = 8, turnPts = 8)
            RiftFrameStatHullArchetype.MAX_SPEED -> CustomShipLoadoutSlot(slotId = "Frame A", maxFluxPts = 8, rechargePts = 8, speedPts = 28, thrustPts = 8, turnPts = 8)
            RiftFrameStatHullArchetype.THRUST -> CustomShipLoadoutSlot(slotId = "Frame D", maxFluxPts = 8, rechargePts = 8, speedPts = 8, thrustPts = 28, turnPts = 8)
            RiftFrameStatHullArchetype.TURN -> CustomShipLoadoutSlot(slotId = "Frame E", maxFluxPts = 8, rechargePts = 8, speedPts = 8, thrustPts = 8, turnPts = 28)
          }
        RiftFrameStatHullResolver.updateActiveSlotSnapshot(tunedSlot)
        val stageEntry = HubStageShipArtworkCache.resolveStageArtwork(context, shipId = 10, trimStyleOverride = 0, lowGraphics = false)
        assertNotNull("HubStageShipArtworkCache must resolve Option 1 hull for ${arch.name}", stageEntry)
        assertEquals("Stage entry statArchetype must match ${arch.name}", arch, stageEntry!!.statArchetype)
        assertTrue(
          "Stage entry must resolve pure ship_rift_frame_* (never ship_solaris / ship-7 swap); got '${stageEntry.resolvedDrawableName}'",
          stageEntry.resolvedDrawableName.startsWith("ship_rift_frame_"),
        )
        assertTrue("Rift Frame open central socket radiusFrac must reserve ~40% diameter (>= 0.18f)", stageEntry.coreSocket.radiusFrac >= 0.18f)
        resolvedStageDrawables.add(stageEntry.resolvedDrawableName)
      }
      assertEquals("All 5 Option 1 stat hulls must resolve 5 distinct pure Rift Frame base drawables", 5, resolvedStageDrawables.size)

      // 3. Verify reactive Rift Core switching across ALL 8 Rift Cores + Overwatch Contrast Guard + Low Graphics fallback
      HubHarnessedRiftType.entries.forEach { coreOpt ->
        val revBefore = RiftFrameStatHullResolver.liveRigRevision
        RiftFrameStatHullResolver.selectRiftCoreForSlot("Frame A", coreOpt)
        assertEquals("Active Rift Core must update immediately to ${coreOpt.name}", coreOpt, RiftFrameStatHullResolver.activeRiftCore)
        assertEquals(
          "HubRiftCoreFluxResolver ship 10 must sync live to ${coreOpt.name}",
          coreOpt,
          HubRiftCoreFluxResolver.resolveHarnessedRiftForShip(10),
        )
        assertTrue("liveRigRevision must increment on Rift Core change", RiftFrameStatHullResolver.liveRigRevision > revBefore)
        val palette = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 10, trimStyleId = 0, dynamicEnabled = true)
        assertEquals("Hub dynamic accent palette harnessedRift must match ${coreOpt.name}", coreOpt, palette.harnessedRift)
        assertFalse(
          "Overwatch contrast guard must maintain clear separation for ${coreOpt.name}",
          HubOverwatchAccentContrastGuard.isClashingWithFlux(
            palette.primaryTrim,
            palette.fluxTubePrimaryColor,
            palette.fluxTubeSecondaryColor,
          ),
        )
      }

      // Low Graphics fallback must bypass raster artwork cleanly
      assertNull(
        "Low Graphics must return null stage artwork so procedural fallback renders",
        HubStageShipArtworkCache.resolveStageArtwork(context, shipId = 10, trimStyleOverride = 0, lowGraphics = true),
      )
      assertNull(
        "Low Graphics must return null local stat-hull layers so procedural fallback renders",
        RiftFrameStatHullResolver.resolveLocalStatHullLayers(context, RiftFrameStatHullArchetype.MAX_FLUX, lowGraphics = true),
      )

      // 4. Full 960x540 Compose UI verification: Main Hub stage, Hangar slot, Rift Frame CORE/PRI/SEC live switching, dock lock & Subspace Comms untouched
      RiftFrameStatHullResolver.clearCacheForTests()
      val sampleInstances = buildSampleOverwatchInstances()
      val samplePilots = buildSamplePilots()
      val sampleSyndicates = buildSampleSyndicates()
      val sampleLeaderboard = buildSampleLeaderboard()
      var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
      var activeSlot by mutableStateOf(
        CustomShipLoadoutSlot(
          slotId = "Frame A",
          maxFluxPts = 10,
          rechargePts = 10,
          speedPts = 22,
          thrustPts = 8,
          turnPts = 8,
          primaryArchetype = "RAIL_LASER",
          secondaryType = "BLINK",
        ),
      )
      var capturedDensity = 1f

      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "RIFT FRAME",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "1820",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_451",
              syndicateTag = "NOVA",
              syndicateName = "SOLAR NOVA",
              activeShipId = 10,
              bestShipId = 10,
              riftShards = 150L,
              unreadCommsCount = 1,
              currentUserId = "pilot_451",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              activeCustomSlotId = activeSlot.slotId,
              activeCustomSlot = activeSlot,
              onSaveCustomSlot = { activeSlot = it },
              liveResonance = 1820,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = false,
              cloudSyncHealth = CloudSyncHealth(isConnected = false, statusLabel = "OFFLINE"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      // Main Hub stage canvas must reflect Option 1 MAX_SPEED hull + UNSTABLE_RIFT + RAIL_LASER + BLINK
      val mainCanvasNode1 =
        composeTestRule.onAllNodesWithTag("hub_charged_ship_live_canvas", useUnmergedTree = true).fetchSemanticsNodes().first()
      val state1 = mainCanvasNode1.config.getOrNull(SemanticsProperties.StateDescription).orEmpty()
      assertTrue("Main Hub canvas must sync MAX_SPEED|UNSTABLE_RIFT|RAIL_LASER|BLINK (got '$state1')", state1.contains("MAX_SPEED|UNSTABLE_RIFT|RAIL_LASER|BLINK"))

      val dockDriftTolPx = 1.5f * capturedDensity
      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { tag ->
          val node = composeTestRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }

      // Open Hangar Deck -> verify Rift Frame slot displays pure MAX_SPEED stat-hull artwork + active core tag
      clickFirstTag("nexus_node_hangar_deck")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "hangar_bay_ship_10",
          "hangar_ship_sprite_10",
          "rift_frame_stat_hull_MAX_SPEED",
          "rift_frame_core_UNSTABLE_RIFT",
        ),
      )

      // Enter Rift Frame Customizer -> switch to CORE tab, select CHRONO_RIFT, then equip NANITES primary & MINE secondary + MAX_FLUX stat focus
      clickFirstTag("hangar_bay_ship_10")
      clickFirstTag("overwatch_customize_rift_frame_btn")
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_weapon_tab_pri", "rift_frame_weapon_tab_sec", "rift_frame_weapon_tab_core"))
      clickFirstTag("rift_frame_weapon_tab_core")
      HubHarnessedRiftType.entries.forEach { coreOpt ->
        assertAllVisibleTagsInsideRoot(listOf("rift_frame_loadout_core_${coreOpt.name}"))
      }
      clickFirstTag("rift_frame_loadout_core_CHRONO_RIFT")
      assertEquals(HubHarnessedRiftType.CHRONO_RIFT, RiftFrameStatHullResolver.activeRiftCore)

      // Update active slot stats & weapons (simulating player customization) -> verify live Hangar & Main Hub artwork sync!
      activeSlot =
        activeSlot.copy(
          maxFluxPts = 28,
          speedPts = 8,
          primaryArchetype = "NANITES",
          secondaryType = "MINE",
        )
      settleUi()

      // Return to Hangar Deck -> Rift Frame slot must now reflect MAX_FLUX hull + CHRONO_RIFT core immediately
      clickFirstTag("nexus_node_hangar_deck")
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_stat_hull_MAX_FLUX", "rift_frame_core_CHRONO_RIFT"))
      val hangarSlotNode =
        composeTestRule.onAllNodesWithTag("rift_frame_stat_hull_MAX_FLUX", useUnmergedTree = true).fetchSemanticsNodes().first()
      val hangarSlotState = hangarSlotNode.config.getOrNull(SemanticsProperties.StateDescription).orEmpty()
      assertTrue(
        "Hangar Rift Frame slot must sync MAX_FLUX|CHRONO_RIFT|NANITES|MINE (got '$hangarSlotState')",
        hangarSlotState.contains("MAX_FLUX|CHRONO_RIFT|NANITES|MINE"),
      )

      // Return to Main Hub -> Main Hub stage canvas must reflect MAX_FLUX|CHRONO_RIFT|NANITES|MINE immediately
      clickFirstTag("nexus_scoop_window_identifier")
      val mainCanvasNode2 =
        composeTestRule.onAllNodesWithTag("hub_charged_ship_live_canvas", useUnmergedTree = true).fetchSemanticsNodes().first()
      val state2 = mainCanvasNode2.config.getOrNull(SemanticsProperties.StateDescription).orEmpty()
      assertTrue(
        "Main Hub stage must live-sync MAX_FLUX|CHRONO_RIFT|NANITES|MINE (got '$state2')",
        state2.contains("MAX_FLUX|CHRONO_RIFT|NANITES|MINE"),
      )

      // Verify 5-bay bottom dock unshifted & Subspace Comms 100% untouched
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "5-bay bottom dock '$dockTag' must remain unshifted on Build #451",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(previousLowGraphics)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameStatHullResolver.clearCacheForTests()
      HubStageShipArtworkCache.clearForTests()
      RiftFrameShardForgeService.resetForTests()
    }
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-xxhdpi")
  fun riftFrameDedicatedHullMappingAndPreviewSync_build452() {
    assertTrue(
      "Build #452 version lockstep must be >= 452 (got $CURRENT_RIFT_BUILD_VERSION)",
      CURRENT_RIFT_BUILD_VERSION >= 452,
    )
    assertEquals(CURRENT_RIFT_BUILD_VERSION, RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals(1, RIFT_FULL_CHANGELOG.count { it.badgeLabel == "LATEST RELEASE" })
    assertTrue("BUILD #1 must remain preserved in changelog", RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 })
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_DEDICATED_HULL_MAPPING_ALL_SURFACES_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_DRYDOCK_STALE_FRAME_B_LOCK_FIXED)
    assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_MULTITONE_STAT_HULL_SKINNING_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.TOP_LEFT_HELM_CALM_ROTATING_CUE_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.TOP_LEFT_HELM_TEXT_LABEL_REMOVED)
    assertTrue(HubUnifiedLayoutPolicy.OVERWATCH_RIFT_FRAME_ACCENT_CONTRAST_GUARD_ENABLED)
    assertTrue(HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT)

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val previousLowGraphics = RiftSpriteBaker.lowGraphicsMode
    RiftSpriteBaker.setLowGraphicsModeEnabled(false)
    RiftFrameForgedHullCache.clearAllForTests(context)
    RiftFrameStatHullResolver.clearCacheForTests()
    HubStageShipArtworkCache.clearForTests()
    RiftFrameShardForgeService.resetForTests()

    try {
      // 1. Verify all 5 dedicated Option 1 stat-hull archetypes resolve pure ship_rift_frame_* drawables,
      //    apply multi-tone armor skinning cleanly (distinct trim 0 vs trim 2, zero flat wash), and return null in Low Graphics
      val unrelatedRosterTokens = listOf("pulsar", "quasar", "orion", "umbra", "solaris", "manta", "eclipse")
      RiftFrameStatHullArchetype.entries.forEach { archetype ->
        val resolvedName =
          RiftFrameStatHullResolver.resolveBestResourceName(context, archetype.baseDrawableCandidates).orEmpty()
        assertTrue(
          "Archetype ${archetype.name} must resolve dedicated ship_rift_frame_* asset (got '$resolvedName')",
          resolvedName.startsWith("ship_rift_frame_"),
        )
        unrelatedRosterTokens.forEach { token ->
          assertFalse(
            "Archetype ${archetype.name} must never resolve signature ship '$token'",
            resolvedName.contains(token, ignoreCase = true),
          )
        }
        val trim0 =
          RiftFrameStatHullResolver.resolveLocalStatHullLayers(
            context = context,
            archetype = archetype,
            slotId = "Frame A",
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            lowGraphics = false,
            trimStyleOverride = 0,
          )
        val trim2 =
          RiftFrameStatHullResolver.resolveLocalStatHullLayers(
            context = context,
            archetype = archetype,
            slotId = "Frame A",
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            lowGraphics = false,
            trimStyleOverride = 2,
          )
        assertNotNull("Trim 0 local stat hull must load for ${archetype.name}", trim0)
        assertNotNull("Trim 2 multi-tone local stat hull must load for ${archetype.name}", trim2)
        assertTrue("Trim 0 and Trim 2 cache keys must differ", trim0!!.cacheKey != trim2!!.cacheKey)
        assertNull(
          "Low Graphics must return null for procedural fallback on ${archetype.name}",
          RiftFrameStatHullResolver.resolveLocalStatHullLayers(
            context = context,
            archetype = archetype,
            slotId = "Frame A",
            lowGraphics = true,
            trimStyleOverride = 2,
          ),
        )
      }

      // 2. Verify Main Hub artwork cache uses dedicated pure Rift Frame hull with ~40% open core socket (radiusFrac >= 0.18f)
      val stageArt = HubStageShipArtworkCache.resolveStageArtwork(context, shipId = 10, trimStyleOverride = 2, lowGraphics = false)
      assertNotNull("Rift Frame Main Hub stage artwork must load cleanly", stageArt)
      assertTrue(
        "Rift Frame stage artwork must resolve pure ship_rift_frame_* drawable (got '${stageArt!!.resolvedDrawableName}')",
        stageArt.resolvedDrawableName.startsWith("ship_rift_frame_"),
      )
      assertTrue(
        "Rift Frame stage artwork must preserve ~40% open central core socket (radiusFrac=${stageArt.coreSocket.radiusFrac})",
        stageArt.coreSocket.radiusFrac >= 0.18f,
      )

      // 3. Seed a stale FRAME B local cache entry in RiftFrameForgedHullCache (reproducing the historical stale Frame B lock!)
      val frameBSlot =
        CustomShipLoadoutSlot(
          slotId = "Frame B",
          maxFluxPts = 26,
          rechargePts = 12,
          speedPts = 10,
          thrustPts = 10,
          turnPts = 10,
          primaryArchetype = "HEAVY_PLASMA",
          secondaryType = "SIEGE_WARHEAD",
        )
      val frameBSpec = RiftFrameShardForgeService.buildSpec("Frame B", frameBSlot, HubHarnessedRiftType.GRAVITY_RIFT)
      val frameBLayers =
        RiftFrameStatHullResolver.resolveLocalStatHullLayers(
          context = context,
          archetype = RiftFrameStatHullArchetype.MAX_FLUX,
          slotId = "Frame B",
          riftType = HubHarnessedRiftType.GRAVITY_RIFT,
          lowGraphics = false,
          trimStyleOverride = 0,
        )!!
      RiftFrameForgedHullCache.activateLocalStatHullForSlot(context, "Frame B", frameBSpec, frameBLayers)

      // Also verify offline / unconfigured proxy forge succeeds locally with 0 Shards charged and zero dead ends
      RiftFrameShardForgeService.proxyUrlOverrideForTests = ""
      val frameASlot =
        CustomShipLoadoutSlot(
          slotId = "Frame A",
          maxFluxPts = 12,
          rechargePts = 12,
          speedPts = 24,
          thrustPts = 10,
          turnPts = 10,
          primaryArchetype = "RAIL_LASER",
          secondaryType = "BLINK",
        )
      val offlineOutcome =
        kotlinx.coroutines.runBlocking {
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = frameASlot,
            riftType = HubHarnessedRiftType.UNSTABLE_RIFT,
            isInMatch = false,
            isNetworkOnline = false,
            availableShards = 50L,
          )
        }
      assertTrue("Offline forge must succeed via local stat hull without proxy dead end", offlineOutcome is RiftFrameForgeOutcome.Success)
      val offlineSuccess = offlineOutcome as RiftFrameForgeOutcome.Success
      assertEquals("Offline stat-hull fallback must charge 0 Shards", 0L, offlineSuccess.shardsSpent)
      assertTrue("Offline stat-hull fallback must report usedLocalStatHull=true", offlineSuccess.usedLocalStatHull)

      // 4. Verify Overwatch contrast guard maintains clear hue/luminance separation across Rift Cores
      HubHarnessedRiftType.entries.forEach { coreOpt ->
        RiftFrameStatHullResolver.selectRiftCoreForSlot("Frame A", coreOpt)
        val palette = HubDynamicHudAccentPolicy.resolveHubAccentPalette(shipId = 10, trimStyleId = 2, dynamicEnabled = true)
        assertFalse(
          "Overwatch contrast guard must separate colliding accents for ${coreOpt.name}",
          HubOverwatchAccentContrastGuard.isClashingWithFlux(
            palette.primaryTrim,
            palette.fluxTubePrimaryColor,
            palette.fluxTubeSecondaryColor,
          ),
        )
      }
      RiftFrameStatHullResolver.clearCacheForTests()

      // 5. Render full 960x540 NexusAiConsoleModal and verify live preview sync across Main Hub, Hangar, Loadout, Forge Hull & Drydock
      val localPrefs = com.example.data.LocalPilotPrefs(context)
      localPrefs.setCustomSlotUnlocked("Frame B", true, "pilot_452")
      localPrefs.setEquippedShipCosmeticId("HULL_TRIM", 10, 2, "pilot_452")

      val sampleInstances = buildSampleOverwatchInstances()
      val samplePilots = buildSamplePilots()
      val sampleSyndicates = buildSampleSyndicates()
      val sampleLeaderboard = buildSampleLeaderboard()
      var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
      var activeSlotId by mutableStateOf("Frame A")
      var slotMap by
        mutableStateOf(
          mapOf(
            "Frame A" to frameASlot,
            "Frame B" to frameBSlot,
          ),
        )
      var capturedDensity = 1f

      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        val currentSlot = slotMap[activeSlotId] ?: frameASlot
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "RIFT FRAME",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "2500",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_452",
              syndicateTag = "NOVA",
              syndicateName = "SOLAR NOVA",
              activeShipId = 10,
              bestShipId = 10,
              riftShards = 60L,
              unreadCommsCount = 1,
              currentUserId = "pilot_452",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              activeCustomSlotId = activeSlotId,
              activeCustomSlot = currentSlot,
              onUnlockOrSelectFrameSlotId = { targetSlot ->
                val norm = localPrefs.normalizeCustomSlotId(targetSlot)
                activeSlotId = norm
                true to "Switched to $norm"
              },
              onSaveCustomSlot = { updated ->
                val norm = localPrefs.normalizeCustomSlotId(updated.slotId)
                slotMap = slotMap + (norm to updated.copy(slotId = norm))
              },
              liveResonance = 2500,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = false,
              cloudSyncHealth = CloudSyncHealth(isConnected = false, statusLabel = "OFFLINE"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      // Capture Main Hub 5-bay bottom dock baseline
      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { dockTag ->
          val node = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }
      val dockDriftTolPx = 1.5f * capturedDensity

      // Verify calm top-left Helm cue (no HELM/HELI text label, >= 48dp touch target)
      assertAllVisibleTagsInsideRoot(listOf("hub_top_left_helm_cue"))
      val helmCueNode =
        composeTestRule.onAllNodesWithTag("hub_top_left_helm_cue", useUnmergedTree = true).fetchSemanticsNodes().first()
      val minTouchPx = 47.5f * capturedDensity
      assertTrue(
        "Top-left Helm cue must keep >= 48dp touch target",
        helmCueNode.size.width >= minTouchPx && helmCueNode.size.height >= minTouchPx,
      )
      assertTrue(
        "Top-left Helm cue must NOT show HELM or HELI text label",
        composeTestRule.onAllNodesWithText("HELM", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithText("HELI", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )

      // Main Hub must reflect Frame A (MAX_SPEED), NEVER locked to stale Frame B!
      val mainCanvas1 =
        composeTestRule.onAllNodesWithTag("hub_charged_ship_live_canvas", useUnmergedTree = true).fetchSemanticsNodes().first()
      val mainState1 = mainCanvas1.config.getOrNull(SemanticsProperties.StateDescription).orEmpty()
      assertTrue(
        "Main Hub stage must show Frame A|MAX_SPEED|UNSTABLE_RIFT|RAIL_LASER|BLINK (got '$mainState1')",
        mainState1.contains("Frame A|MAX_SPEED|UNSTABLE_RIFT|RAIL_LASER|BLINK"),
      )

      // Open Hangar Deck -> Hangar Rift Frame slot must reflect Frame A|MAX_SPEED (never stale Frame B!)
      clickFirstTag("nexus_node_hangar_deck")
      assertAllVisibleTagsInsideRoot(listOf("hangar_bay_ship_10", "rift_frame_stat_hull_MAX_SPEED"))
      val hangarSlotState1 =
        composeTestRule
          .onAllNodesWithTag("rift_frame_stat_hull_MAX_SPEED", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
          .config
          .getOrNull(SemanticsProperties.StateDescription)
          .orEmpty()
      assertTrue(
        "Hangar Rift Frame slot must show Frame A|MAX_SPEED (never stale Frame B) (got '$hangarSlotState1')",
        hangarSlotState1.contains("Frame A|MAX_SPEED|UNSTABLE_RIFT|RAIL_LASER|BLINK"),
      )

      // Open Rift Frame Customizer -> right-hand Overwatch drydock must start on Frame A (NEVER locked to stale Frame B!)
      clickFirstTag("hangar_bay_ship_10")
      clickFirstTag("overwatch_customize_rift_frame_btn")
      assertAllVisibleTagsInsideRoot(
        listOf(
          "overwatch_rift_frame_drydock",
          "overwatch_drydock_frame_title",
          "overwatch_drydock_hull_sync_badge",
          "overwatch_drydock_ship_preview",
        ),
      )
      val drydockStateA =
        composeTestRule
          .onAllNodesWithTag("overwatch_rift_frame_drydock", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
          .config
          .getOrNull(SemanticsProperties.StateDescription)
          .orEmpty()
      assertTrue(
        "Right-hand Overwatch drydock must show Frame A|MAX_SPEED|UNSTABLE_RIFT|RAIL_LASER|BLINK (got '$drydockStateA')",
        drydockStateA.contains("DRYDOCK|Frame A|MAX_SPEED|UNSTABLE_RIFT|RAIL_LASER|BLINK"),
      )

      // Switch to Frame B -> right-hand drydock must dynamically update to Frame B|MAX_FLUX|HEAVY_PLASMA|SIEGE_WARHEAD
      clickFirstTag("rift_frame_slot_B")
      val drydockStateB =
        composeTestRule
          .onAllNodesWithTag("overwatch_rift_frame_drydock", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
          .config
          .getOrNull(SemanticsProperties.StateDescription)
          .orEmpty()
      assertTrue(
        "Right-hand drydock must update to Frame B|MAX_FLUX|HEAVY_PLASMA|SIEGE_WARHEAD (got '$drydockStateB')",
        drydockStateB.contains("DRYDOCK|Frame B|MAX_FLUX|") &&
          drydockStateB.contains("|HEAVY_PLASMA|SIEGE_WARHEAD"),
      )

      // Switch back to Frame A -> switch Core to CHRONO_RIFT -> update weapons & stats -> verify Forge Hull, Drydock, Hangar & Main Hub sync!
      clickFirstTag("rift_frame_slot_A")
      clickFirstTag("rift_frame_weapon_tab_core")
      clickFirstTag("rift_frame_loadout_core_CHRONO_RIFT")
      slotMap =
        slotMap + (
          "Frame A" to
            frameASlot.copy(
              maxFluxPts = 28,
              speedPts = 8,
              primaryArchetype = "NANITES",
              secondaryType = "MINE",
            )
          )
      settleUi()

      // Switch to Forge Hull tab (tab 2) -> verify right-hand drydock stays synced to Frame A|MAX_FLUX|CHRONO_RIFT|NANITES|MINE
      clickFirstTag("sub_screen_tab_2")
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_forge_stage_bay", "overwatch_rift_frame_drydock"))
      val drydockStateForge =
        composeTestRule
          .onAllNodesWithTag("overwatch_rift_frame_drydock", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
          .config
          .getOrNull(SemanticsProperties.StateDescription)
          .orEmpty()
      assertTrue(
        "Forge Hull tab drydock must stay synced to Frame A|MAX_FLUX|CHRONO_RIFT|NANITES|MINE (got '$drydockStateForge')",
        drydockStateForge.contains("DRYDOCK|Frame A|MAX_FLUX|CHRONO_RIFT|NANITES|MINE"),
      )

      // Verify Low Graphics procedural fallback renders cleanly with zero crash
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      settleUi()
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_procedural_fallback_layer"))
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      settleUi()

      // Return to Hangar & Main Hub -> verify dedicated hull + Core + weapon + stat sync everywhere
      clickFirstTag("nexus_node_hangar_deck")
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_stat_hull_MAX_FLUX", "rift_frame_core_CHRONO_RIFT"))
      clickFirstTag("nexus_scoop_window_identifier")
      val mainState2 =
        composeTestRule
          .onAllNodesWithTag("hub_charged_ship_live_canvas", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
          .config
          .getOrNull(SemanticsProperties.StateDescription)
          .orEmpty()
      assertTrue(
        "Main Hub stage must sync Frame A|MAX_FLUX|CHRONO_RIFT|NANITES|MINE (got '$mainState2')",
        mainState2.contains("Frame A|MAX_FLUX|CHRONO_RIFT|NANITES|MINE"),
      )

      // Verify 5-bay bottom dock unshifted & Subspace Comms 100% untouched
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "5-bay bottom dock '$dockTag' must remain unshifted on Build #452",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(previousLowGraphics)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameStatHullResolver.clearCacheForTests()
      HubStageShipArtworkCache.clearForTests()
      RiftFrameShardForgeService.resetForTests()
    }
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-xxhdpi")
  fun animatedTopLeftHelmGearRingAndGreenRiftPortal_build453() {
    // 1. Dynamic version lockstep & changelog completeness
    assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 453", CURRENT_RIFT_BUILD_VERSION >= 453)
    assertEquals(CURRENT_RIFT_BUILD_VERSION, RIFT_FULL_CHANGELOG.first().buildNumber)
    assertEquals("LATEST RELEASE", RIFT_FULL_CHANGELOG.first().badgeLabel)
    assertEquals(
      "Only one entry may carry LATEST RELEASE badge",
      1,
      RIFT_FULL_CHANGELOG.count { it.badgeLabel == "LATEST RELEASE" },
    )
    assertTrue(
      "Complete changelog history down to BUILD #1 must remain preserved",
      RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } && RIFT_FULL_CHANGELOG.any { it.buildNumber == 452 },
    )

    // 2. Policy flags & calm non-strobing continuous rotation timings
    assertTrue(
      "Stray side gear beside top-left Rift Hub gear housing must be removed",
      HubUnifiedLayoutPolicy.TOP_LEFT_HELM_STRAY_SIDE_GEAR_REMOVED,
    )
    assertTrue(
      "Top-left armored toothed gear ring must be animated",
      HubUnifiedLayoutPolicy.TOP_LEFT_HELM_ANIMATED_ARMORED_GEAR_RING_ENABLED,
    )
    assertTrue(
      "Top-left swirling green Rift portal inside the gear ring must be animated",
      HubUnifiedLayoutPolicy.TOP_LEFT_HELM_ANIMATED_GREEN_RIFT_PORTAL_ENABLED,
    )
    assertTrue(
      "Gear ring rotation must be calm and non-strobing (>= 16s per revolution)",
      HubUnifiedLayoutPolicy.TOP_LEFT_HELM_GEAR_ROTATION_DURATION_MS >= 16_000,
    )
    assertTrue(
      "Green Rift portal swirl must be calm and non-strobing (>= 8s per revolution)",
      HubUnifiedLayoutPolicy.TOP_LEFT_HELM_PORTAL_RIFT_SWIRL_DURATION_MS >= 8_000,
    )
    assertTrue(
      "HELM/HELI text label must remain removed",
      HubUnifiedLayoutPolicy.TOP_LEFT_HELM_TEXT_LABEL_REMOVED,
    )
    assertTrue(
      "Subspace Comms must remain excluded from unified layout",
      HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT,
    )

    // 3. Cutout-safe >= 48dp hitbox geometry on 960x540 landscape viewport
    val phoneGeom = HubResponsiveStageLayout.computeOverwatchShellGeometry(960f, 540f)
    val helmHitbox =
      HubResponsiveStageLayout.computeTopLeftHelmHitbox(
        shellGeom = phoneGeom,
        topBarHeightDp = 65f,
        cutoutLeftDp = 28f,
      )
    assertTrue("Top-left Helm hitbox width must be >= cutout + 48dp (76dp)", helmHitbox.widthDp >= 76f)
    assertTrue("Top-left Helm hitbox height must be >= 48dp", helmHitbox.heightDp >= 48f)
    assertTrue(
      "Top-left Helm hitbox must remain strictly clear of Pilot Dossier pocket",
      helmHitbox.rightDp <= phoneGeom.topLeftPocketLeftDp,
    )

    // 4. Live 960x540 Compose render: verify unified gear-and-rift portal, zero stray side gear,
    //    zero HELM/HELI text, tap-to-open Helm Systems, unshifted 5-bay bottom dock, and untouched Subspace Comms
    val sampleInstances = buildSampleOverwatchInstances()
    val samplePilots = buildSamplePilots()
    val sampleSyndicates = buildSampleSyndicates()
    val sampleLeaderboard = buildSampleLeaderboard()
    var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
    var capturedDensity = 1f

    composeTestRule.setContent {
      capturedDensity = LocalDensity.current.density
      MyApplicationTheme {
        DeviceAwareModalAutoScaler(bypassScaling = false) {
          NexusAiConsoleModal(
            messages = emptyList<NexusChatMessage>(),
            streamState = NexusStreamState.Idle,
            lastFailedQuestion = null,
            activeShipSummary = "PULSAR",
            pilotLevel = 1,
            pointBudget = 100,
            highestBountySummary = "1800",
            onSendQuestion = {},
            onRetryLastQuestion = {},
            onClearHistory = {},
            onCloseModal = {},
            callsign = "VANGUARD_453",
            syndicateTag = "NOVA",
            syndicateName = "SOLAR NOVA",
            activeShipId = 1,
            bestShipId = 1,
            riftShards = 60L,
            unreadCommsCount = 1,
            currentUserId = "pilot_453",
            totalOnlinePilots = 2,
            syndicateOnlineCount = 1,
            strikeWingOnlineCount = 1,
            onlineHumanPilots = samplePilots,
            isInMatch = false,
            activeNode = activeNode,
            onSelectNode = { activeNode = it },
            onSelectNexusLobby = {},
            liveResonance = 1800,
            isGoogleAuthenticated = true,
            overwatchInstances = sampleInstances,
            selectedOverwatchKey = "SECTOR_CONVERGENCE",
            isNetworkOnline = false,
            cloudSyncHealth = CloudSyncHealth(isConnected = false, statusLabel = "OFFLINE"),
            syndicateDirectory = sampleSyndicates,
            cloudLeaderboard = sampleLeaderboard,
            showStartupWelcomePrompt = false,
            onDismissStartupWelcomePrompt = {},
          )
        }
      }
    }
    settleUi()

    // Capture Main Hub 5-bay bottom dock baseline
    val mainDockCenters =
      HUB_BOTTOM_DOCK_TAGS.associateWith { dockTag ->
        val node = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
      }
    val dockDriftTolPx = 1.5f * capturedDensity
    val minTouchPx = 47.5f * capturedDensity

    // Verify Main Hub top-left animated armored gear ring + swirling green Rift portal
    assertAllVisibleTagsInsideRoot(listOf("nexus_node_helm_systems", "hub_top_left_helm_cue"))
    val helmButtonNode =
      composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().first()
    val helmCueNode =
      composeTestRule.onAllNodesWithTag("hub_top_left_helm_cue", useUnmergedTree = true).fetchSemanticsNodes().first()
    assertTrue(
      "Top-left Helm gear/portal touch target must be >= 48dp x 48dp",
      helmButtonNode.size.width >= minTouchPx && helmButtonNode.size.height >= minTouchPx,
    )
    assertTrue(
      "Animated gear/portal canvas must fill the top-left Helm housing without a stray offset side box",
      abs(helmCueNode.size.width - helmButtonNode.size.width) <= 2f * capturedDensity &&
        abs(helmCueNode.size.height - helmButtonNode.size.height) <= 2f * capturedDensity,
    )
    val mainPortalState = helmCueNode.config.getOrNull(SemanticsProperties.StateDescription).orEmpty()
    assertTrue(
      "Main Hub top-left cue must expose rotating armored gear + swirling green rift + no side gear (got '$mainPortalState')",
      mainPortalState.contains("HELM_GEAR_PORTAL|ROTATING_ARMORED_GEAR|GREEN_SWIRLING_RIFT|NO_SIDE_GEAR|"),
    )
    assertTrue(
      "Top-left trigger must NOT render HELM/HELI text label or legacy label tag",
      composeTestRule.onAllNodesWithTag("hub_top_left_helm_label", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithText("HELM", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithText("HELI", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )

    // Tapping the top-left animated gear-and-rift portal opens Helm Systems
    clickFirstTag("nexus_node_helm_systems")
    assertAllVisibleTagsInsideRoot(
      listOf("helm_left_systems_bay", "sub_screen_tab_0", "hub_top_left_helm_cue"),
    )
    val subBayPortalState =
      composeTestRule
        .onAllNodesWithTag("hub_top_left_helm_cue", useUnmergedTree = true)
        .fetchSemanticsNodes()
        .first()
        .config
        .getOrNull(SemanticsProperties.StateDescription)
        .orEmpty()
    assertTrue(
      "Sub-bay top-left portal must keep rotating armored gear + swirling green rift + no side gear (got '$subBayPortalState')",
      subBayPortalState.contains("HELM_GEAR_PORTAL|ROTATING_ARMORED_GEAR|GREEN_SWIRLING_RIFT|NO_SIDE_GEAR|"),
    )

    // Verify 5-bay bottom dock unshifted & Subspace Comms completely untouched
    HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
      val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
      val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
      val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
      val base = mainDockCenters.getValue(dockTag)
      assertTrue(
        "5-bay bottom dock '$dockTag' must remain unshifted on Build #453",
        abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
      )
    }
    clickFirstTag("nexus_node_subspace_comms")
    assertTrue(
      "Subspace Comms must remain completely untouched",
      composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
        composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
    )
    assertNoBannedCopyOrEmojis()
  }

  @Test
  @Config(qualifiers = "w960dp-h540dp-land-xxhdpi")
  fun riftFrameDotCleanupHullSyncAndHelmGearCutouts_build454() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val previousLowGraphics = RiftSpriteBaker.lowGraphicsMode
    RiftFrameForgedHullCache.clearAllForTests(context)
    RiftFrameStatHullResolver.clearCacheForTests()
    HubStageShipArtworkCache.clearForTests()
    RiftFrameShardForgeService.resetForTests()
    RiftSpriteBaker.setLowGraphicsModeEnabled(false)
    try {
      // 1. Dynamic version lockstep & changelog preservation
      assertTrue("CURRENT_RIFT_BUILD_VERSION must be >= 454", CURRENT_RIFT_BUILD_VERSION >= 454)
      assertEquals(CURRENT_RIFT_BUILD_VERSION, BuildConfig.VERSION_CODE)
      assertEquals("1.0.$CURRENT_RIFT_BUILD_VERSION", BuildConfig.VERSION_NAME)
      assertEquals(CURRENT_RIFT_BUILD_VERSION, RIFT_FULL_CHANGELOG.first().buildNumber)
      assertEquals("LATEST RELEASE", RIFT_FULL_CHANGELOG.first().badgeLabel)
      assertEquals(
        "Only one entry may carry LATEST RELEASE badge",
        1,
        RIFT_FULL_CHANGELOG.count { it.badgeLabel == "LATEST RELEASE" },
      )
      assertTrue(
        "Complete changelog history down to BUILD #1 must remain preserved",
        RIFT_FULL_CHANGELOG.any { it.buildNumber == 1 } && RIFT_FULL_CHANGELOG.any { it.buildNumber == 453 },
      )

      // 2. Policy flags for Build #454
      assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_STRAY_HARDPOINT_DOTS_REMOVED)
      assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_THREE_STAGE_CALM_CORE_ENABLED)
      assertTrue(HubUnifiedLayoutPolicy.RIFT_FRAME_MISMATCHED_FLUX_OVERLAY_PURGED)
      assertTrue(HubUnifiedLayoutPolicy.TOP_LEFT_HELM_GEAR_MECHANICAL_CUTOUTS_ENABLED)
      assertTrue(HubUnifiedLayoutPolicy.TOP_LEFT_HELM_MULTI_LAYER_PORTAL_DEPTH_ENABLED)
      assertTrue(HubUnifiedLayoutPolicy.TOP_LEFT_HELM_TEXT_LABEL_REMOVED)
      assertTrue(HubUnifiedLayoutPolicy.SUBSPACE_COMMS_EXCLUDED_FROM_UNIFIED_LAYOUT)

      // 3. All 5 stat-hull archetypes resolve pure ship_rift_frame_* assets with zero mismatched purple ghost flux overlay
      RiftFrameStatHullArchetype.entries.forEach { archetype ->
        assertTrue(
          "Archetype ${archetype.name} must NOT include mismatched ship_rift_frame_layer2_flux_3d overlay",
          !archetype.fluxDrawableCandidates.contains("ship_rift_frame_layer2_flux_3d"),
        )
        val bestBase = RiftFrameStatHullResolver.resolveBestResourceName(context, archetype.baseDrawableCandidates).orEmpty()
        assertTrue(
          "Archetype ${archetype.name} must resolve pure ship_rift_frame_* base hull (got '$bestBase')",
          bestBase.startsWith("ship_rift_frame_"),
        )
        val localLayers =
          RiftFrameStatHullResolver.resolveLocalStatHullLayers(
            context = context,
            archetype = archetype,
            slotId = "Frame A",
            riftType = HubHarnessedRiftType.UNSTABLE_RIFT,
            lowGraphics = false,
            trimStyleOverride = 0,
          )
        assertNotNull("Archetype ${archetype.name} must load local stat-hull layers instantly", localLayers)
        val expectedDistinctFlux =
          archetype == RiftFrameStatHullArchetype.MAX_FLUX || archetype == RiftFrameStatHullArchetype.THRUST
        assertEquals(
          "Archetype ${archetype.name} distinct flux alignment flag mismatch",
          expectedDistinctFlux,
          localLayers!!.hasDistinctFluxLayer,
        )
      }

      // 4. Zero unconfigured-proxy blockers & 0 Shards charged on local stat-hull fallback
      val frameASlot =
        CustomShipLoadoutSlot(
          slotId = "Frame A",
          maxFluxPts = 12,
          rechargePts = 12,
          speedPts = 28,
          thrustPts = 14,
          turnPts = 12,
          primaryArchetype = "RAIL_LASER",
          secondaryType = "BLINK",
        )
      RiftFrameStatHullResolver.updateActiveSlotSnapshot(frameASlot)
      RiftFrameStatHullResolver.selectRiftCoreForSlot("Frame A", HubHarnessedRiftType.PHASE_RIFT)
      val offlineOutcome =
        kotlinx.coroutines.runBlocking {
          RiftFrameShardForgeService.executeForge(
            context = context,
            slotId = "Frame A",
            slot = frameASlot,
            riftType = HubHarnessedRiftType.PHASE_RIFT,
            isInMatch = false,
            isNetworkOnline = false,
            availableShards = 60L,
            proxyUrl = "",
          )
        }
      assertTrue("Offline/unconfigured proxy must resolve locally without blocking", offlineOutcome is RiftFrameForgeOutcome.Success)
      val successOutcome = offlineOutcome as RiftFrameForgeOutcome.Success
      assertEquals("Local stat-hull fallback must charge 0 Shards", 0L, successOutcome.shardsSpent)
      assertEquals(60L, successOutcome.remainingShards)
      assertTrue(successOutcome.usedLocalStatHull)
      assertEquals(RiftFrameStatHullArchetype.MAX_SPEED, successOutcome.statHullArchetype)

      val stageArt =
        HubStageShipArtworkCache.resolveStageArtwork(
          context = context,
          shipId = 10,
          trimStyleOverride = 0,
          lowGraphics = false,
        )
      assertNotNull("Main Hub Rift Frame stage artwork must resolve", stageArt)
      assertTrue(
        "Main Hub Rift Frame stage artwork must resolve pure ship_rift_frame_* (got '${stageArt!!.resolvedDrawableName}')",
        stageArt.resolvedDrawableName.startsWith("ship_rift_frame_"),
      )

      // 5. Live 960x540 Compose render: verify Rift Frame dot cleanup + 3-stage calm core + Helm gear cutouts & portal depth
      val sampleInstances = buildSampleOverwatchInstances()
      val samplePilots = buildSamplePilots()
      val sampleSyndicates = buildSampleSyndicates()
      val sampleLeaderboard = buildSampleLeaderboard()
      var activeNode by mutableStateOf(NexusCoreNode.ORBITAL_HUB)
      var capturedDensity = 1f

      composeTestRule.setContent {
        capturedDensity = LocalDensity.current.density
        MyApplicationTheme {
          DeviceAwareModalAutoScaler(bypassScaling = false) {
            NexusAiConsoleModal(
              messages = emptyList<NexusChatMessage>(),
              streamState = NexusStreamState.Idle,
              lastFailedQuestion = null,
              activeShipSummary = "RIFT FRAME",
              pilotLevel = 1,
              pointBudget = 100,
              highestBountySummary = "2500",
              onSendQuestion = {},
              onRetryLastQuestion = {},
              onClearHistory = {},
              onCloseModal = {},
              callsign = "VANGUARD_454",
              syndicateTag = "NOVA",
              syndicateName = "SOLAR NOVA",
              activeShipId = 10,
              bestShipId = 10,
              riftShards = 60L,
              unreadCommsCount = 1,
              currentUserId = "pilot_454",
              totalOnlinePilots = 2,
              syndicateOnlineCount = 1,
              strikeWingOnlineCount = 1,
              onlineHumanPilots = samplePilots,
              isInMatch = false,
              activeNode = activeNode,
              onSelectNode = { activeNode = it },
              onSelectNexusLobby = {},
              activeCustomSlotId = "Frame A",
              activeCustomSlot = frameASlot,
              liveResonance = 2500,
              isGoogleAuthenticated = true,
              overwatchInstances = sampleInstances,
              selectedOverwatchKey = "SECTOR_CONVERGENCE",
              isNetworkOnline = false,
              cloudSyncHealth = CloudSyncHealth(isConnected = false, statusLabel = "OFFLINE"),
              syndicateDirectory = sampleSyndicates,
              cloudLeaderboard = sampleLeaderboard,
              showStartupWelcomePrompt = false,
              onDismissStartupWelcomePrompt = {},
            )
          }
        }
      }
      settleUi()

      val mainDockCenters =
        HUB_BOTTOM_DOCK_TAGS.associateWith { dockTag ->
          val node = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
          (node.positionInRoot.x + node.size.width * 0.5f) to (node.positionInRoot.y + node.size.height * 0.5f)
        }
      val dockDriftTolPx = 1.5f * capturedDensity
      val minTouchPx = 47.5f * capturedDensity

      // Main Hub Rift Frame stage: 3-stage calm Rift core & zero stray hard-point dots
      val hubCanvasState =
        composeTestRule
          .onAllNodesWithTag("hub_charged_ship_live_canvas", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
          .config
          .getOrNull(SemanticsProperties.StateDescription)
          .orEmpty()
      assertTrue(
        "Main Hub Rift Frame must render MAX_SPEED stat hull with 3STAGE_CALM_RIFT|NO_HARDPOINT_DOTS (got '$hubCanvasState')",
        hubCanvasState.contains("Frame A|MAX_SPEED|PHASE_RIFT|") &&
          hubCanvasState.contains("|3STAGE_CALM_RIFT|NO_HARDPOINT_DOTS"),
      )

      // Top-left Helm Systems gear: mechanical cutouts, multi-layered swirling green portal, >= 48dp touch target, zero HELM/HELI text
      val helmBtn =
        composeTestRule.onAllNodesWithTag("nexus_node_helm_systems", useUnmergedTree = true).fetchSemanticsNodes().first()
      val helmCue =
        composeTestRule.onAllNodesWithTag("hub_top_left_helm_cue", useUnmergedTree = true).fetchSemanticsNodes().first()
      assertTrue(
        "Top-left Helm trigger must keep >= 48dp touch target",
        helmBtn.size.width >= minTouchPx && helmBtn.size.height >= minTouchPx,
      )
      val helmPortalState = helmCue.config.getOrNull(SemanticsProperties.StateDescription).orEmpty()
      assertTrue(
        "Top-left Helm cue must expose GEAR_CUTOUTS|MULTI_LAYER_PORTAL with zero side gear (got '$helmPortalState')",
        helmPortalState.contains("HELM_GEAR_PORTAL|ROTATING_ARMORED_GEAR|GREEN_SWIRLING_RIFT|NO_SIDE_GEAR|GEAR_CUTOUTS|MULTI_LAYER_PORTAL|"),
      )
      assertTrue(
        "Top-left Helm trigger must have zero HELM or HELI text labels",
        composeTestRule.onAllNodesWithText("HELM", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithText("HELI", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )

      // Hangar Deck: Rift Frame slot renders active MAX_SPEED stat hull, 3-stage calm Rift core, and zero hard-point dots
      clickFirstTag("nexus_node_hangar_deck")
      assertAllVisibleTagsInsideRoot(
        listOf("hangar_bay_ship_10", "rift_frame_stat_hull_MAX_SPEED", "rift_frame_core_PHASE_RIFT"),
      )
      val hangarSlotState =
        composeTestRule
          .onAllNodesWithTag("rift_frame_stat_hull_MAX_SPEED", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
          .config
          .getOrNull(SemanticsProperties.StateDescription)
          .orEmpty()
      assertTrue(
        "Hangar Rift Frame slot must expose 3STAGE_CALM_RIFT|NO_HARDPOINT_DOTS (got '$hangarSlotState')",
        hangarSlotState.contains("Frame A|MAX_SPEED|PHASE_RIFT|") &&
          hangarSlotState.contains("|3STAGE_CALM_RIFT|NO_HARDPOINT_DOTS"),
      )

      // Verify Low Graphics procedural fallback works cleanly
      RiftSpriteBaker.setLowGraphicsModeEnabled(true)
      settleUi()
      assertAllVisibleTagsInsideRoot(listOf("rift_frame_procedural_fallback_layer"))
      RiftSpriteBaker.setLowGraphicsModeEnabled(false)
      settleUi()

      // Tap top-left Helm gear -> Helm Systems opens cleanly with cutouts + multi-layer portal preserved
      clickFirstTag("nexus_node_helm_systems")
      assertAllVisibleTagsInsideRoot(listOf("helm_left_systems_bay", "hub_top_left_helm_cue"))
      val subBayHelmState =
        composeTestRule
          .onAllNodesWithTag("hub_top_left_helm_cue", useUnmergedTree = true)
          .fetchSemanticsNodes()
          .first()
          .config
          .getOrNull(SemanticsProperties.StateDescription)
          .orEmpty()
      assertTrue(
        "Sub-bay Helm gear must keep GEAR_CUTOUTS|MULTI_LAYER_PORTAL (got '$subBayHelmState')",
        subBayHelmState.contains("|GEAR_CUTOUTS|MULTI_LAYER_PORTAL|"),
      )

      // 5-bay bottom dock unshifted & Subspace Comms completely untouched
      HUB_BOTTOM_DOCK_TAGS.forEach { dockTag ->
        val bayNode = composeTestRule.onAllNodesWithTag(dockTag, useUnmergedTree = true).fetchSemanticsNodes().first()
        val cx = bayNode.positionInRoot.x + bayNode.size.width * 0.5f
        val cy = bayNode.positionInRoot.y + bayNode.size.height * 0.5f
        val base = mainDockCenters.getValue(dockTag)
        assertTrue(
          "5-bay bottom dock '$dockTag' must remain unshifted on Build #454",
          abs(cx - base.first) <= dockDriftTolPx && abs(cy - base.second) <= dockDriftTolPx,
        )
      }
      clickFirstTag("nexus_node_subspace_comms")
      assertTrue(
        "Subspace Comms must remain completely untouched",
        composeTestRule.onAllNodesWithTag("sub_screen_two_tab_bar", useUnmergedTree = true).fetchSemanticsNodes().isEmpty() &&
          composeTestRule.onAllNodesWithTag("hub_cockpit_perimeter_frame", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
      )
      assertNoBannedCopyOrEmojis()
    } finally {
      RiftSpriteBaker.setLowGraphicsModeEnabled(previousLowGraphics)
      RiftFrameForgedHullCache.clearAllForTests(context)
      RiftFrameStatHullResolver.clearCacheForTests()
      HubStageShipArtworkCache.clearForTests()
      RiftFrameShardForgeService.resetForTests()
    }
  }

  companion object {
    private val HUB_BOTTOM_DOCK_TAGS =
      listOf(
        "nexus_node_resonance",
        "nexus_node_hangar_deck",
        "nexus_top_wing",
        "nexus_top_syn",
        "nexus_node_subspace_comms",
      )

    private val HUB_MAIN_CORE_TAGS =
      listOf(
        "nexus_top_callsign",
        "nexus_scoop_window_identifier",
        "nexus_node_helm_systems",
        "hub_charged_ship_showcase",
        "nexus_overwatch_terminal_readout",
      ) + HUB_BOTTOM_DOCK_TAGS

    private val LEGACY_HUD_FORBIDDEN_PATTERNS =
      listOf(
        Regex("\\bSAFE\\s+HARBOR\\b", RegexOption.IGNORE_CASE),
        Regex("\\bSTAR\\s+FORGE\\b", RegexOption.IGNORE_CASE),
        Regex("\\bRIFT\\s+IN\\b", RegexOption.IGNORE_CASE),
        Regex("\\bRIFT\\s+OUT\\b", RegexOption.IGNORE_CASE),
      )

    private val BANNED_COPY_PATTERNS =
      listOf(
        Regex("\\bNEXUS\\s+HUB\\b", RegexOption.IGNORE_CASE),
        Regex("\\bNEXUS\\s+AI\\b", RegexOption.IGNORE_CASE),
        Regex("\\bNEXUS\\s+STATION\\b", RegexOption.IGNORE_CASE),
        Regex("\\bHVT\\b", RegexOption.IGNORE_CASE),
        Regex("\\bHIGH-VALUE\\s+TARGET", RegexOption.IGNORE_CASE),
        Regex("\\bDYSON\\b", RegexOption.IGNORE_CASE),
        Regex("\\bBOUNTY\\b", RegexOption.IGNORE_CASE),
        Regex("\\bBTY\\b", RegexOption.IGNORE_CASE),
        Regex("\\bCLANS\\b", RegexOption.IGNORE_CASE),
        Regex("\\bDOOMSDAY\\b", RegexOption.IGNORE_CASE),
        Regex("HOW\\s+TO\\?", RegexOption.IGNORE_CASE),
        Regex("\\bSTRIKE\\s+WING\\b", RegexOption.IGNORE_CASE),
        Regex("\\bPILOT\\s+LEVEL\\b", RegexOption.IGNORE_CASE),
        Regex("\\bSAFE\\s+HARBOR\\b", RegexOption.IGNORE_CASE),
        Regex("\\bSTAR\\s+FORGE\\b", RegexOption.IGNORE_CASE),
        Regex("\\bRIFT\\s+IN\\b", RegexOption.IGNORE_CASE),
        Regex("\\bRIFT\\s+OUT\\b", RegexOption.IGNORE_CASE),
      )
  }
}

```

### FILE: app/src/test/java/com/example/base/FirestoreEmulatorTestBase.kt
```
package com.example.base

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@LooperMode(LooperMode.Mode.INSTRUMENTATION_TEST)
abstract class FirestoreEmulatorTestBase {

  protected lateinit var firestore: FirebaseFirestore
  protected lateinit var auth: FirebaseAuth
  protected lateinit var databaseId: String

  @Before
  open fun setUpFirebase() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val resId =
      context.resources.getIdentifier("firestore_database_id", "string", context.packageName)
    databaseId = if (resId != 0) context.getString(resId) else "demo-database"

    val app =
      if (FirebaseApp.getApps(context).isEmpty()) {
        val newApp =
          FirebaseApp.initializeApp(
            context,
            FirebaseOptions.Builder()
              .setApplicationId("com.game.rift")
              .setProjectId(PROJECT_ID)
              .setApiKey("fake-api-key-for-emulator")
              .build(),
          )
        val newFirestore = FirebaseFirestore.getInstance(newApp, databaseId)
        newFirestore.useEmulator(EMULATOR_HOST, FIRESTORE_PORT)
        newFirestore.firestoreSettings =
          FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
            .build()

        val newAuth = FirebaseAuth.getInstance(newApp)
        newAuth.useEmulator(EMULATOR_HOST, AUTH_PORT)
        newApp
      } else {
        FirebaseApp.getInstance()
      }

    val emulatorAvailable = try {
      java.net.Socket().use { socket ->
        socket.connect(java.net.InetSocketAddress(EMULATOR_HOST, FIRESTORE_PORT), 500)
        true
      }
    } catch (_: Exception) {
      false
    }
    org.junit.Assume.assumeTrue(
      "Firestore emulator is not running on $EMULATOR_HOST:$FIRESTORE_PORT",
      emulatorAvailable,
    )

    firestore = FirebaseFirestore.getInstance(app, databaseId)
    auth = FirebaseAuth.getInstance(app)
  }

  @After
  open fun tearDownFirebase() {
    if (::auth.isInitialized) {
      auth.signOut()
    }
  }

  protected suspend fun signInTestUser(email: String): String =
    withContext(Dispatchers.IO) {
      withTimeout(AUTH_TIMEOUT_MS) {
        val result =
          try {
            auth.signInWithEmailAndPassword(email, DEFAULT_PASSWORD).await()
          } catch (unused: Exception) {
            auth.createUserWithEmailAndPassword(email, DEFAULT_PASSWORD).await()
          }
        checkNotNull(result.user?.uid) { "User auth failed" }
      }
    }

  protected fun Throwable.unwrapFirestoreException(): FirebaseFirestoreException? {
    var current: Throwable? = this
    while (current != null) {
      if (current is FirebaseFirestoreException) return current
      current = current.cause
    }
    return null
  }

  private companion object {
    const val EMULATOR_HOST = "127.0.0.1"
    const val FIRESTORE_PORT = 8085
    const val AUTH_PORT = 9099
    const val PROJECT_ID = "demo-no-project"
    const val DEFAULT_PASSWORD = "password123"
    const val AUTH_TIMEOUT_MS = 5000L
  }
}

```

### FILE: app/src/test/java/com/example/data/RiftRepositoryRuleTest.kt
```
package com.example.data

import com.example.base.FirestoreEmulatorTestBase
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@Config(sdk = [36])
@LooperMode(LooperMode.Mode.INSTRUMENTATION_TEST)
class RiftRepositoryRuleTest : FirestoreEmulatorTestBase() {

  @Test
  fun saveAndObservePilotDossier_authenticatedOwner_succeeds() = runBlocking {
    val uid = signInTestUser(ALICE_EMAIL)
    val repo = RiftRepository(firestore)

    val saveResult =
      withTimeout(DEFAULT_TIMEOUT_MS) {
        repo.savePilotDossier(
          PilotDossier(
            userId = uid,
            callsign = "VIPER_ACE",
            preferredShipId = 2L,
            preferredFoundry = "Independent",
            preferredMode = "FFA",
            pvpKills = 8L,
            pvpDeaths = 2L,
            pvpBountyPeak = 640L,
            allTimeKills = 25L,
            allTimeDeaths = 5L,
            allTimeBountyPeak = 1100L,
            convergencesWon = 2L,
          )
        )
      }
    assertTrue("Expected dossier save to succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

    val emitted =
      withTimeout(FLOW_TIMEOUT_MS) {
        repo.observePilotDossier(uid).first { it != null && it.callsign == "VIPER_ACE" }
      }
    assertNotNull(emitted)
    assertEquals(8L, emitted?.pvpKills)
  }

  @Test
  fun getPilotDossier_crossUserAccess_failsWithPermissionDenied() = runBlocking {
    val aliceUid = signInTestUser(ALICE_EMAIL)
    val aliceRepo = RiftRepository(firestore)
    withTimeout(DEFAULT_TIMEOUT_MS) {
      aliceRepo.savePilotDossier(PilotDossier(userId = aliceUid, callsign = "ALICE_ACE")).getOrThrow()
    }

    signInTestUser(BOB_EMAIL)
    val bobRepo = RiftRepository(firestore)
    val result = withTimeout(DEFAULT_TIMEOUT_MS) { bobRepo.getPilotDossier(aliceUid) }
    assertTrue("Expected cross-user read to fail", result.isFailure)
    val ex = result.exceptionOrNull()?.unwrapFirestoreException()
    assertNotNull("Expected FirebaseFirestoreException", ex)
    assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, ex?.code)
  }

  @Test
  fun saveAndObserveLeaderboard_authenticatedUsers_succeeds() = runBlocking {
    val aliceUid = signInTestUser(ALICE_EMAIL)
    val repo = RiftRepository(firestore)

    val saveResult =
      withTimeout(DEFAULT_TIMEOUT_MS) {
        repo.saveLeaderboardEntry(
          LeaderboardEntry(
            userId = aliceUid,
            callsign = "ALICE_TOP",
            shipId = 4L,
            foundry = "Independent",
            pvpKills = 12L,
            pvpDeaths = 3L,
            pvpBounty = 950L,
            allTimeKills = 40L,
            allTimeDeaths = 8L,
            allTimeBounty = 1800L,
            convergencesWon = 3L,
          )
        )
      }
    assertTrue("Expected leaderboard save to succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

    val entries =
      withTimeout(FLOW_TIMEOUT_MS) {
        repo.observeLeaderboard().first { list -> list.any { it.id == aliceUid } }
      }
    assertTrue(entries.any { it.callsign == "ALICE_TOP" && it.pvpKills == 12L })
  }

  @Test
  fun observeLeaderboard_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
    auth.signOut()
    val repo = RiftRepository(firestore)

    try {
      withTimeout(FLOW_TIMEOUT_MS) { repo.observeLeaderboard().first() }
      fail("Expected unauthenticated leaderboard query to fail")
    } catch (e: Exception) {
      val firestoreEx = e.unwrapFirestoreException()
      assertNotNull("Expected nested FirebaseFirestoreException, got $e", firestoreEx)
      assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx?.code)
    }
  }

  @Test
  fun saveAndObserveLivePilotState_authenticatedOwner_succeeds() = runBlocking {
    val aliceUid = signInTestUser(ALICE_EMAIL)
    val repo = RiftRepository(firestore)

    val saveResult =
      withTimeout(DEFAULT_TIMEOUT_MS) {
        repo.saveLivePilotState(
          LivePilotState(
            userId = aliceUid,
            sectorId = "SECTOR_CONVERGENCE",
            callsign = "ALICE_ACE",
            syndicateTag = "AEX",
            armadaName = "SOLO",
            shipId = 9L,
            freq = 0L,
            x = 2400.0,
            y = 2100.0,
            vx = 180.0,
            vy = -60.0,
            angle = 1.2,
            weaponAngle = 1.2,
            isFiringPrimary = true,
            isAfterburning = false,
            isCloaked = false,
            energy = 2400L,
            maxEnergy = 2400L,
            bounty = 350L,
          )
        )
      }
    assertTrue("Expected live pilot state save to succeed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

    val pilots =
      withTimeout(FLOW_TIMEOUT_MS) {
        repo.observeSectorPilots("SECTOR_CONVERGENCE").first { list -> list.any { it.id == aliceUid } }
      }
    assertTrue(pilots.any { it.callsign == "ALICE_ACE" && it.shipId == 9L })
  }

  private companion object {
    const val ALICE_EMAIL = "alice_rift@test.com"
    const val BOB_EMAIL = "bob_rift@test.com"
    const val DEFAULT_TIMEOUT_MS = 15000L
    const val FLOW_TIMEOUT_MS = 10000L
  }
}

```

### FILE: build.gradle.kts
```
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

```

### FILE: docs/RIFT_Visual_And_Shader_Spec.md
```
# RIFT — Visual & Shader Architecture Specification
**Studio:** Threshold Dynamics Studio, LLC  
**Active Build Baseline:** Build #115 (`v1.0.115`)  
**Application ID / Namespace:** `com.game.rift` / `com.example`

---

## 1. Volumetric Spacetime Geometry & True-Centered Rift Cores
1. **Zero Rigid Lines, Spokes, Line-Attached Orbs, or Central Balls on Volumetric Entities:**
   - Playfield Rifts (`PLASMA_RIFT`, `REPULSOR_RIFT`, `GRAVITY_RIFT`, `PHASE_RIFT_A`, `PHASE_RIFT_B`), Unstable Merged Rifts, the `Rift Station` Safe-Zone perimeter, Eclipse Stasis containment domes, Stasis Brig jails, Rift Control zones, and the Outer Storm Border Wall **must never** render:
     - Solid jagged sawtooth perimeter polylines or polygon crag loops (`jaggedFractureRimPath`, `sharedFractureRimPath`).
     - Radial straight or curved spoke lines (including Safe-Zone radial stabilizer beams).
     - Orbs, dots, or circular nodes attached to lines or perimeter rings.
     - Central core balls/spheres (`throatR` solid circles), 6-node emitter circles, or circular meniscus droplet beads.
2. **True-Centered Rift Cores (`(cx, cy)` Lock):**
   - Every Playfield Rift and Unstable Merged Rift anchors its abyssal void throat (`0.0r .. 0.42r`) and volumetric storm-cloud focal center at the Rift's true geometric center `(cx, cy)`.
   - Never apply camera-relative or diagonal parallax offsets that shift the throat off-center inside the Rift.
   - At most, apply a subtle zero-mean organic breathing drift strictly bounded within `<= 0.025f * r`:
     - `dx = sin(t * 1.1f + seed) * 0.025f * r`
     - `dy = cos(t * 0.85f + seed) * 0.025f * r`
3. **2.5D Hard-Surface Entities Preserved:**
   - Crisp 2.5D 5-stop metallic and basalt styling applies strictly to `128x128` starfighter hulls, the `180px` (`5x` ship-scale) `Rift Station` hull structure, hexagonal `Supply Pods`, and `224x224` Space Obstacles (`ORBITAL_STATION`, `ASTEROID_STATION`, `CRYSTAL_ASTEROID`, `FLOATING_DEBRIS`), with zero solid-white ship hit-flashes.
   - All physical collision, swept weapon absorption, tidal crush, and convergence math in `RiftGameEngine.kt` remains untouched.

---

## 2. Volumetric Storm-Cloud Rifts, Fixed 4-Stop Palettes & Fractal Branching Lightning
1. **Volumetric Cloud Anatomy:**
   - Centered `#000000` -> `#02040A` abyssal void throat (`0.0r .. 0.42r`) smoothly feathered into multi-layered semi-translucent billowing storm clouds (`0.30r .. 1.08r`).
   - **API 33+ Hardware Canvas (`VOLUMETRIC_RIFT_AGSL`):** 3 octaves of Quintic-interpolated (`u * u * u * (u * (u * 6.0 - 15.0) + 10.0)`) domain-warped FBM cloud density inrotated 2D Cartesian coordinates, feathered smoothly at both inner and outer radii.
   - **API 24–32 & Offscreen Bitmap Icon Fallback:** Multi-layer feathered `RadialGradient` anisotropic cloud puffs rendered over a feathered `#000000` -> `#02040A` abyssal throat using pre-allocated `Paint`, `Path`, `Matrix`, and `RadialGradient` instances (zero per-frame heap allocations; all shared objects declared above `init {}` in `RiftSpriteBaker.kt` for `<clinit>` safety).
2. **Strict Fixed Color Palettes (Time-Shifting Strictly Within Range):**
   - `PLASMA_RIFT`: Deep Crimson `#991B1B` -> Hot Scarlet `#EF4444` -> Electric Magenta `#EC4899` -> Rose-White core `#FFE4E6`.
   - `REPULSOR_RIFT`: Pure Ice/Sky Blue ONLY — Deep Cobalt `#0369A1` -> Electric Sky `#0EA5E9` -> Ice Blue `#7DD3FC` -> White-Blue core `#F0F9FF` across sprite baker, arena world aura/particles, Star Forge, Codex, and radar blips (strictly zero `#00F5D4` mint/teal/green stops so `REPULSOR_RIFT` never looks like `PHASE_RIFT`).
   - `GRAVITY_RIFT`: Deep Indigo `#3730A3` -> Royal Violet `#7C3AED` -> Luminous Purple `#A855F7` -> Lavender-White core `#F3E8FF`.
   - `PHASE_RIFT_A` / `PHASE_RIFT_B`: Deep Teal `#0F766E` -> Turquoise `#06B6D4` -> Electric Mint-Cyan `#00F5D4` -> Pale Cyan-White core `#CCFBF1`.
   - `Unstable Merged Rift`: Swirling multi-color volumetric storm clouds (`#00F5D4`, `#38BDF8`, `#A855F7`, `#EC4899`) centered at `(cx, cy)` over an abyssal throat with multi-hue perimeter branching lightning.
3. **Fractal Branching Perimeter Lightning (`0.68r .. 1.06r`):**
   - `5..8` organic midpoint-displaced fractal electric lightning arcs curving tangentially and diagonally across the `0.68r .. 1.06r` storm tear boundary, each spawning `2..3` thinner forked sub-branches.
   - Drawn with `Paint.Cap.ROUND` and `Paint.Join.ROUND` in two passes:
     1. Wide soft-alpha colored plasma glow (`~0.055r` primary trunk / `~0.034r` fork).
     2. Crisp bright inner filament (`~0.014r` primary trunk / `~0.009r` fork).
   - `riftAnomalyIconBitmaps` bakes directly from the unified volumetric + fractal lightning renderer for 1:1 parity across Tactical Codex, Overwatch, and Star Forge.

---

## 3. Smooth, Box-Free, Non-Snapping Volumetric Outer Storm Wall
1. **Continuous World-Space Coordinates & Quintic FBM (`STORM_BOUNDARY_AGSL`):**
   - Samples continuous 2D Cartesian world-space coordinates `(worldX * scale, worldY * scale)` relative to `uCenter` rather than polar angle projections or un-smoothed integer grid cells.
   - Uses 3 octaves of Quintic-interpolated (`u * u * u * (u * (u * 6.0 - 15.0) + 10.0)`) rotated domain-warped FBM clouds with smooth radial `smoothstep` feathering across the `280px` perimeter band.
2. **Monotonic Elapsed Time:**
   - Driven exclusively by monotonic elapsed seconds (`(SystemClock.elapsedRealtimeNanos() - startElapsedNanos) * 1e-9f`) with zero `time % period` wraps or match-timer resets, preventing any animation snap when flying near the wall.
3. **Proximity & Sheet Lightning:**
   - Renders organic midpoint-displaced sheet lightning inside the storm cloud band plus live `220px` proximity branching lightning arcs toward nearby living ships.

---

## 4. True Deep-Space Playfield Background & Release SHA-1 Telemetry
1. **Zero Background Lines or Grid Artifacts:**
   - Zero sector grid crosshairs, coordinate rings, radar guide lines, linear parallax velocity streaks, megastructure wireframe arcs/ribs, polygonal micro-rock wireframe rims, or rectangular bitmap wrap seams.
2. **Atmospheric Multi-Plane Deep Space:**
   - Deep `#010308` -> `#040917` abyssal space gradient backdrop.
   - Soft feathered multi-plane volumetric nebula and spiral galaxy clouds (`#1E1B4B` indigo, `#3B0764` cosmic violet, `#083344` deep cyan, and stardust wisps) wrapped with full radius padding so clouds never pop at viewport edges.
   - Crisp 3-plane parallax pinpoint stars (`0.04x`, `0.09x`, `0.16x`) with natural stellar hues (blue-white `#DBEAFE`, pure white `#F8FAFC`, warm-gold `#FEF08A`).
   - Distant softly-lit celestial bodies (crescent moon and spiral galaxy) in ultra-deep parallax (`0.032x`–`0.048x`).
3. **GitHub Release Keystore SHA-1 Readout (`.github/workflows/build-apk.yml`):**
   - Extracts `RIFT_APK_SHA1` from `debug.keystore` via `keytool -list -v`, exports it to `$GITHUB_ENV`, and prints it directly in the GitHub Release notes for one-step Firebase Console registration.

```

### FILE: gradle.properties
```
# Project-wide Gradle settings.
# IDE (e.g. Android Studio) users:
# Gradle settings configured through the IDE *will override*
# any settings specified in this file.
# For more details on how to configure your build environment visit
# http://www.gradle.org/docs/current/userguide/build_environment.html
# Specifies the JVM arguments used for the daemon process.
# The setting is particularly useful for tweaking memory settings.
org.gradle.jvmargs=-Xmx4g -XX:+UseParallelGC -Dfile.encoding=UTF-8
# When configured, Gradle will run in incubating parallel mode.
# This option should only be used with decoupled projects. For more details, visit
# https://developer.android.com/r/tools/gradle-multi-project-decoupled-projects
org.gradle.parallel=true
# Kotlin code style for this project: "official" or "obsolete":
kotlin.code.style=official
# Enables namespacing of each library's R class so that its R class includes only the
# resources declared in the library itself and none from the library's dependencies,
# thereby reducing the size of the R class for that library
android.nonTransitiveRClass=true
org.gradle.caching=true
org.gradle.configuration-cache=true
# Set the maximum number of workers to 4 to avoid overloading the machine.
org.gradle.workers.max=4
# Set the Kotlin compiler execution strategy to in-process to avoid "Could not
# connect to Kotlin compile daemon" error.
kotlin.compiler.execution.strategy=in-process
# Allow the google-services plugin to work even if the google-services.json is not present.
googleServices.missing.passthrough=true

```

### FILE: gradle/libs.versions.toml
```
[versions]
agp = "9.1.1"
coreKtx = "1.18.0"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycleRuntimeKtx = "2.8.7"
lifecycleViewmodelCompose = "2.8.7"
lifecycleRuntimeCompose = "2.8.7"
activityCompose = "1.10.1"
kotlin = "2.2.10"
composeBom = "2024.09.00"
googleDevtoolsKsp = "2.3.5"
navigationCompose = "2.8.9"
roomRuntime = "2.7.0"
roomKtx = "2.7.0"
roomCompiler = "2.7.0"
kotlinxCoroutinesTest = "1.10.2"
core = "1.6.1"
runner = "1.6.2"
coilCompose = "2.7.0"
retrofit = "2.12.0"
converterMoshi = "2.12.0"
kotlinxCoroutinesAndroid = "1.10.2"
kotlinxCoroutinesCore = "1.10.2"
accompanistPermissions = "0.37.3"
playServicesLocation = "21.3.0"
cameraCamera2 = "1.5.0"
cameraLifecycle = "1.5.0"
cameraView = "1.5.0"
cameraCore = "1.5.0"
loggingInterceptor = "4.10.0"
okhttp = "4.10.0"
moshiKotlin = "1.15.2"
moshiKotlinCodegen = "1.15.2"
datastorePreferences = "1.1.7"
robolectric = "4.16.1"
firebaseBom = "34.17.0"
secretsGradlePlugin = "2.0.1"
googleServices = "4.5.0"
credentials = "1.5.0"
googleid = "1.1.1"
playAppUpdate = "2.1.0"


[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeCompose" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "roomRuntime" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "roomKtx" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "roomCompiler" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutinesTest" }
androidx-core = { group = "androidx.test", name = "core", version.ref = "core" }
androidx-runner = { group = "androidx.test", name = "runner", version.ref = "runner" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coilCompose" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
converter-moshi = { group = "com.squareup.retrofit2", name = "converter-moshi", version.ref = "converterMoshi" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "kotlinxCoroutinesAndroid" }
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "kotlinxCoroutinesCore" }
accompanist-permissions = { group = "com.google.accompanist", name = "accompanist-permissions", version.ref = "accompanistPermissions" }
play-services-location = { group = "com.google.android.gms", name = "play-services-location", version.ref = "playServicesLocation" }
androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "cameraCamera2" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "cameraLifecycle" }
androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "cameraView" }
androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "cameraCore" }
logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "loggingInterceptor" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
moshi-kotlin = { group = "com.squareup.moshi", name = "moshi-kotlin", version.ref = "moshiKotlin" }
moshi-kotlin-codegen = { group = "com.squareup.moshi", name = "moshi-kotlin-codegen", version.ref = "moshiKotlinCodegen" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastorePreferences" }
robolectric = { group = "org.robolectric", name = "robolectric", version.ref = "robolectric" }
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-ai = { group = "com.google.firebase", name = "firebase-ai" }
firebase-appcheck-recaptcha = { group = "com.google.firebase", name = "firebase-appcheck-recaptcha" }
firebase-appcheck-debug = { group = "com.google.firebase", name = "firebase-appcheck-debug" }
firebase-firestore = { group = "com.google.firebase", name = "firebase-firestore" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
androidx-credentials = { group = "androidx.credentials", name = "credentials", version.ref = "credentials" }
androidx-credentials-play-services = { group = "androidx.credentials", name = "credentials-play-services-auth", version.ref = "credentials" }
googleid = { group = "com.google.android.libraries.identity.googleid", name = "googleid", version.ref = "googleid" }
play-app-update = { group = "com.google.android.play", name = "app-update", version.ref = "playAppUpdate" }
play-app-update-ktx = { group = "com.google.android.play", name = "app-update-ktx", version.ref = "playAppUpdate" }


[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
google-devtools-ksp = { id = "com.google.devtools.ksp", version.ref = "googleDevtoolsKsp" }
secrets = { id = "com.google.android.libraries.mapsplatform.secrets-gradle-plugin", version.ref = "secretsGradlePlugin" }
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }

```

### FILE: settings.gradle.kts
```
pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "RIFT"

include(":app")

```
