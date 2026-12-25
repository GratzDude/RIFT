# RIFT — Codebase Snapshot (RIFT-codebase-3-ui-hub • Part 2 • Build #428 • v1.0.428 • CI Run #400)

## Source Code Files (Continued)

### FILE: app/src/main/java/com/example/ui/RiftChangelogModal.kt
```
package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val CURRENT_RIFT_BUILD_VERSION = 428

data class RiftVersionLogEntry(
  val buildNumber: Int,
  val versionTag: String,
  val releaseDate: String,
  val headline: String,
  val badgeLabel: String,
  val accentColorHex: String,
  val highlights: List<String>,
)

val RIFT_FULL_CHANGELOG: List<RiftVersionLogEntry> =
  listOf(
    RiftVersionLogEntry(
      buildNumber = 428,
      versionTag = "v1.0.428 // BUILD #428",
      releaseDate = "Dec 25, 2026",
      headline = "Unified Full-Bleed Sub-Screen Coordinate Frame (Legacy Camera-Cutout Shift Removed)",
      badgeLabel = "LATEST RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Removed the legacy safeDrawing window-inset shift that offset every non-main Hub screen away from the full-bleed cockpit shell on phones with display cutouts or gesture bars.",
          "Removed legacy displayCutout text padding drift from the top header rail so Pilot Dossier, RIFT HUB / RETURN TO HUB, and the dynamic top-right Overwatch readout stay identically centered across Main Hub, Resonance, Hangar Deck, Active Rifts, Syndicates, Squadron, Pilot Dossier, and Helm Systems.",
          "Locked all 5 bottom dock bays (RESONANCE, HANGAR, SQUADRON, SYNDICATES, SUBSPACE COMMS) and all sub-screen controls onto the exact Main Hub coordinate frame across curved/cutout phones and 8.8-inch tablets.",
          "Preserved the full-button 48dp top-left Helm Systems corner hitbox without shifting sibling bays, kept Subspace Comms untouched, and retained every Build #427 Hangar Deck and Overwatch lens refinement.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 427,
      versionTag = "v1.0.427 // BUILD #427",
      releaseDate = "Dec 25, 2026",
      headline = "Global Button & Text Alignment Pass Across Top Rail, 5-Bay Dock & Hangar Deck",
      badgeLabel = "GLOBAL ALIGNMENT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Centered all 5 bottom dock bays (RESONANCE, HANGAR, SQUADRON, SYNDICATES, SUBSPACE COMMS) horizontally and vertically inside their recessed slots across the main Rift Hub and every non-Comms screen, keeping the Subspace Comms unread badge cleanly inset off the upper-right bay seam.",
          "Centered all 3 top header rail bays (pilot callsign / PILOT DOSSIER, RIFT HUB / RETURN TO HUB, and the dynamic top-right Overwatch readout) with balanced symmetric padding, tight monospace line heights, and zero edge crowding or clipping.",
          "Aligned Hangar Deck cosmetics so SKINS, FINISH, and HALOS use equal-width centered tabs and the EQUIP, ACTIVE, and BUY controls sit flush inside each cosmetic row with zero floating gap.",
          "Refined the right-side Overwatch lens so the active ship hull clears its title and Resonance readout, PRIMARY and SECONDARY point lines fit cleanly without awkward truncation, and the CHARGE / CHARGED button sits centered inside its reticle brackets.",
          "Preserved Subspace Comms untouched alongside the full-bleed cockpit shell, two-tone ship bulkhead accents, Rift-core flux tubes, neutral text contrast, and 48dp minimum touch targets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 426,
      versionTag = "v1.0.426 // BUILD #426",
      releaseDate = "Dec 25, 2026",
      headline = "Flat Upright Non-Comms Typography, Centered Bottom Dock & Hangar Cleanup",
      badgeLabel = "FLAT UPRIGHT & DOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Flattened all non-Comms screens (Hub, Resonance, Hangar Deck, Active Rifts, Syndicates, Squadron, Pilot Dossier, Helm Systems, Rift Frame, and Shard Store) by removing the former +/-9.5-degree perspective wing tilt so every header, tab, button, badge, and readout renders completely upright.",
          "Re-centered all 5 bottom dock bay anchors (Resonance, Hangar, Squadron, Syndicates, Subspace Comms) to the exact pixel centers of the cockpit shell glass bays and matched dock height, line-height, and balanced inner padding for zero horizontal or vertical offset.",
          "Decluttered Hangar Deck across all 3 zones: removed legacy inner chord margins on the 8-ship roster and middle Cosmetics columns, widened clearance from the right-side Overwatch ring tubes and corner node, and tightened the active ship preview, weapon sockets, and 5 stat tiles inside the Overwatch lens for zero clipping or text collisions.",
          "Subspace Comms remains completely untouched; preserved 8-ship 100-point parity, >= 48dp touch targets, neutral high-contrast text, 2-tone ship/skin bulkhead accents, Rift-Core flux tubes, zero per-frame allocations, instant pause/stop silence, and full Build #1..#425 history.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 425,
      versionTag = "v1.0.425 // BUILD #425",
      releaseDate = "Dec 25, 2026",
      headline = "Locked Hub Chrome, Real Right-Ring Overwatch & 3-Zone Stage",
      badgeLabel = "3-ZONE LOCKED CHROME",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Deleted the centered circular sub-bay overlay and cyan aperture hairline completely; only the real right-side Overwatch glass ring built into the cockpit shell renders across Hub and every non-Comms sub-screen.",
          "Locked the global Hub chrome permanently across Hub, Hangar Deck, Resonance, Squadron, Syndicates, Pilot Dossier, Active Rifts, Helm Systems, Rift Frame, and Shard Store — keeping top-left Helm Systems, top-left Pilot Dossier callsign, top-center RIFT HUB, and the bottom 5-bay dock always visible and unclipped.",
          "Dynamic top-right bay title above the right-side Overwatch ring now updates cleanly per screen (LEADERBOARDS, HANGAR DECK, SQUADRON, SYNDICATES, PILOT DOSSIER, ACTIVE RIFTS, HELM SYSTEMS, RIFT FRAME, SHARD STORE) while right-side content sits strictly clipped inside the Overwatch glass opening.",
          "Enforced the 3-zone open-stage layout across every non-Comms screen: Zone 1 (Left Stage), Zone 2 (Middle Open Stage strictly left of the Overwatch ring tubes and corner node), and Zone 3 (Right-Side Overwatch Ring) — including Resonance transparent quest cards, connected Resonance progression flowchart, and in-ring status summaries.",
          "Subspace Comms remains completely untouched; preserved all >= 48dp touch targets, canonical RIFT terminology, zero per-frame allocations, and Build #1..#424 history intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 424,
      versionTag = "v1.0.424 // BUILD #424",
      releaseDate = "Dec 24, 2026",
      headline = "Hangar Deck Open-Stage Redesign & Locked Overwatch Controls",
      badgeLabel = "HANGAR OPEN STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Hangar Deck Open-Stage Left Wing: Removed heavy opaque side-panel boxes and nested card chrome so the charged hull Inspect band, 8-ship cosmic roster (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, Rift Frame), and Compare Ships/Weapons bar sit cleanly on the open cockpit stage backdrop.",
          "Open-Stage Cosmetics Right Wing: Redesigned Cosmetics (Skins, Finish, Halos), Live Resonance and Rift Shard counters, animated cosmetic previews, and Equip/Buy actions directly onto the open outer stage using zero-allocation drawWithCache rendering.",
          "Locked Overwatch & Cockpit Invariants: Kept the live charged ship preview, Tap for Live Duel, Primary/Secondary selectors, 5 stat tiles (Max Flux, Regen, Max Spd, Thrust, Turn), bottom Charged button, < RIFT HUB / HANGAR DECK header, Active Rifts link, live top-left Helm Systems trigger, >= 48dp touch targets, neutral high-contrast text, 2-tone ship/skin bulkhead accents, Rift-Core flux tubes, instant pause/stop silence, and Subspace Comms untouched.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 423,
      versionTag = "v1.0.423 // BUILD #423",
      releaseDate = "Dec 24, 2026",
      headline = "Squadron Open-Stage Redesign & Locked 5-Slot Formation",
      badgeLabel = "SQUADRON OPEN STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Squadron Open-Stage Left Wing: Removed heavy opaque side-panel boxes on Squadron so LFG Ping, filter/sort tabs (All, Syndicate, Friends, Sort: Rank/Act), callsign search and + Friend input, and the live online pilot list sit cleanly over the open cockpit backdrop.",
          "Open-Stage 5-Slot Formation Right Wing: Placed the 5-Slot Formation header, Roster > / Leave trigger, live pilot ship showcase, Squadron Avg readout, Voice On/Off toggle, and Slots 1–5 cleanly on the open outer stage without clipping the circular Overwatch ring.",
          "Preserved Cockpit, Touch & Audio Invariants: Locked every Squadron control, input, and return trigger at >= 48dp touch bounds with neutral high-contrast text, v5 full-bleed cockpit shell, live top-left Helm Systems trigger, 2-tone ship/skin bulkhead accents, Rift-Core flux tubes, instant pause/stop silence, and Subspace Comms untouched.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 422,
      versionTag = "v1.0.422 // BUILD #422",
      releaseDate = "Dec 24, 2026",
      headline = "Syndicates Open-Stage Redesign & Locked Citadel Controls",
      badgeLabel = "SYNDICATES OPEN STAGE",
      accentColorHex = "#FFD700",
      highlights =
        listOf(
          "Syndicates Open-Stage Left Wing: Removed heavy opaque side-panel boxes on Syndicates so War Standings, trophy and record readout, live search bar, pending invitations, and chartered Syndicate entries sit directly over the open cockpit stage backdrop.",
          "Open-Stage Citadel & Roster Right Wing: Placed Citadel header, Leave trigger, live Syndicate Crest preview, Customize Crest, Open Join toggle, Invite Pilot by Callsign input/action, Charter form, and Member Roster cleanly on the open outer stage without clipping the Overwatch ring.",
          "Unified Cockpit, Touch & Audio Invariants: Standardized open-stage wing headers with guaranteed >= 48dp touch bounds across Helm Systems and Syndicates while preserving neutral high-contrast text, v5 full-bleed cockpit shell, 2-tone ship/skin bulkhead accents, Rift-Core flux tubes, 960x540 framing, instant pause/stop silence, and Subspace Comms untouched.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 421,
      versionTag = "v1.0.421 // BUILD #421",
      releaseDate = "Dec 24, 2026",
      headline = "Helm Systems & Tactical Codex Open-Stage Redesign",
      badgeLabel = "HELM SYSTEMS OPEN STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Helm Systems Open-Stage Left Wing: Removed heavy opaque side-panel boxes on Helm Systems so Controls, Audio (3-Track Synth Deck & Combat SFX pads), System (Graphics, Brightness, Ship Art Set, Tutorial, Cloud Sync, Update, Switch Account), deadzone/sensitivity steppers, Reposition Arena HUD, Minimap, Bottom Flux Bar, Patch Log, Practice/Guide, Target Assist toggle, and Dynamic HUD Accents toggle sit cleanly on the open cockpit backdrop.",
          "Open-Stage Tactical Codex Wing: Redesigned the right wing into open-stage hairline-ruled rows for Basics, Modes, Buffs, and Rifts without clipping the Overwatch ring, preserving every inspect action and >= 48dp touch target.",
          "Preserved Cockpit, Touch & Audio Invariants: Upgraded stepper rows to zero-allocation open-stage hairlines with neutral high-contrast text while keeping the v5 full-bleed cockpit shell, 2-tone ship/skin bulkhead accents, Rift-Core flux tubes, 960x540 framing, instant pause/stop audio silence, and Subspace Comms completely untouched.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 420,
      versionTag = "v1.0.420 // BUILD #420",
      releaseDate = "Dec 24, 2026",
      headline = "Pilot Dossier Open-Stage Redesign & Locked Identity/Telemetry Controls",
      badgeLabel = "PILOT DOSSIER OPEN STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Pilot Dossier Open-Stage Left Identity Wing: Removed heavy opaque side-panel boxes on Pilot Dossier so pilot callsign, Conduit rank tier badge, rank progress filament bar, Live/Peak/Start Resonance readout, and locked account actions (Rename Callsign, Switch Account, Reset Record) sit cleanly over the open cockpit stage backdrop alongside the live top-left Helm Systems trigger.",
          "Open-Stage Career, Hulls & Telemetry Wing: Redesigned the right wing into open-stage hairline-ruled sections for Career (Match Record, Ship Survival Duration, Peak Resonance Sortie & Executioner with All-Time/PvP filters, Syndicate Service Record), Hulls (all 8 hulls Per-Ship Resonance & Sector Hall of Fame), and Telemetry (Survival Sheet, HTML/CSV/JSON exports, Drive telemetry) without clipping the Overwatch ring.",
          "Preserved Cockpit, Touch & Audio Invariants: Kept every existing button, tab, and return-to-Hub trigger locked in place with >= 48dp touch targets, neutral high-contrast text, full-bleed v5 cockpit shell, 2-tone ship/skin bulkhead accents, Rift-Core flux tubes, zero per-frame allocations, instant pause/stop audio silence, and Subspace Comms completely untouched.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 419,
      versionTag = "v1.0.419 // BUILD #419",
      releaseDate = "Dec 24, 2026",
      headline = "Active Rifts Open-Stage Redesign & Locked Custom Browser Controls",
      badgeLabel = "ACTIVE RIFTS OPEN STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Active Rifts Open-Stage Left Wing: Removed heavy opaque side-panel boxes on Active Rifts so The Conduit (0/10) and all Ranked PvP Rifts (Convergence, Flux Core, Rift Skirmish, Rift Control, Stasis Breach, Syndicate Wars, Fracture) sit directly on the open cockpit stage backdrop with clean hairline dividers, neutral high-contrast text, and the top-left Helm Systems trigger live.",
          "Open-Stage Custom Rifts Browser & Creator: Redesigned the right wing into flush-slot open-stage controls for Public Browser, Create Rift, 6-character Room Code entry, Join button, live custom room rows, and rule steppers while keeping every existing button, tab, route, and >= 48dp touch target locked in place around the unclipped Overwatch ring.",
          "Preserved Full Cockpit & Audio Invariants: Kept Subspace Comms completely untouched alongside the full-bleed v5 cockpit shell, 2-tone ship/skin bulkhead accents, Rift-Core flux tubes, neutral text colors, 960x540 framing, zero per-frame allocations, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 418,
      versionTag = "v1.0.418 // BUILD #418",
      releaseDate = "Dec 24, 2026",
      headline = "Resonance Open-Stage Redesign, Leaderboard Overwatch & Flush-Slot Stage Layout",
      badgeLabel = "RESONANCE OPEN STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Resonance Open-Stage Composition & Top-Left Helm Trigger: Replaced heavy opaque left/right card boxes on Resonance with open-stage flush-slot rows directly over the cockpit backdrop — placing Conduit rank progress and active Daily Directives (Brief, Claim, Reroll, Standings) on the open left stage, the full Conduit Track tier ladder and Frame milestones along the open outer right stage band, and keeping the top-left Helm Systems trigger, full-bleed cockpit shell, 2-tone ship/skin bulkheads, and Rift-Core flux tubes active.",
          "Leaderboard Overwatch Crown Header & Ring Standings: Added a dedicated LEADERBOARDS crown indicator directly above the Overwatch ring on Resonance while keeping the locked < RIFT HUB / RESONANCE return bay, Global Top / By Ship / Syndicates tabs, pilot rows, and Close action cleanly framed with >= 48dp touch targets.",
          "Unified Open-Stage Flush-Slot Discipline (Excluding Subspace Comms): Applied matching edge-feathered, hairline-ruled open-stage framing across Hangar, Rift Frame, Squadron, Syndicates, Active Rifts / The Conduit, Helm Systems, Pilot Dossier, Shard Store, Live Sector, in-Rift settings, and Changelog while leaving Subspace Comms completely untouched and preserving neutral high-contrast text, 5-bay dock order, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 417,
      versionTag = "v1.0.417 // BUILD #417",
      releaseDate = "Dec 24, 2026",
      headline = "Locked Primary Button Positions & Unified Hub-Matched Screen Layouts",
      badgeLabel = "UNIFIED LOCKED LAYOUT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Unified Hub-Matched Rail, Stage & Dock Framing (Excluding Subspace Comms): Wrapped all non-Comms Hub sub-screens (Hangar, Rift Frame, Resonance, Squadron, Syndicates, Active Rifts / The Conduit, Helm Systems, Pilot Dossier, Shard Store, Live Sector) and Changelog inside consistent Hub-matched top-rail summary headers, recessed dark-slate cockpit stages, and unified dock containers driven by the active ship/skin trim while leaving Subspace Comms untouched.",
          "Locked Primary Button Anchors & 100% Data Preservation: Kept every screen's primary navigation, Charge, Launch, Compare, Back, Acknowledge, and Settings action buttons locked in their exact anchors while preserving all telemetry, lists, tabs, daily directives, and build history with neutral high-contrast text and single-line ellipsized labels.",
          "Full >= 48dp Touch-Target & Settings Parity: Enforced >= 48dp touch targets across Changelog filter tabs, unified top-rail action buttons, and Pilot/Conduit rows while keeping persisted Target Assist toggles (Helm + in-Rift), persisted Dynamic HUD Accents neutral-revert toggle, Practice / Guide inside Helm Systems, top-left Helm Systems trigger, tap-ship Hangar, 5-bay dock order, and instant pause/stop audio silence intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 416,
      versionTag = "v1.0.416 // BUILD #416",
      releaseDate = "Dec 24, 2026",
      headline = "Clean Upper Space Backdrop & Left-Stage Charged Ship Clearance",
      badgeLabel = "STAGE CLEARANCE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Zero Upper-Stage Backdrop Seam Line: Removed the horizontal trim hairline and full-width rectangular washes drawn across the open space backdrop beneath the top bays in HubFullPerimeterCockpitFrameOverlay, relying strictly on pixel-accurate 2-tone bulkhead shell tinting and opaque armor accents so the upper viewport stays completely seamless across 960x540 phones, Studio previews, and 8.8-inch tablets.",
          "Restored Left-Stage Charged Ship Vertical Clearance: Re-balanced left-stage ship sizing and vertical safe-band centering on both widescreen phones and 8.8-inch tablets so the currently charged ship floats cleanly with generous breathing room above the 5-bay bottom dock and below the top-left Helm Systems trigger with zero edge clipping.",
          "Preserved Full Hub & Engine Invariants: Kept the top-left full-button Helm Systems trigger, tap-ship Hangar, 5-bay dock order (RESONANCE | HANGAR | SQUADRON | SYNDICATES | SUBSPACE COMMS), Rift-Core flux tubes, live corner Rift cutout, 2-tone skin-driven bulkheads, neutral high-contrast text, persisted Dynamic HUD Accents and Target Assist toggles, Low Graphics fallback, and instant pause/stop audio silence intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 415,
      versionTag = "v1.0.415 // BUILD #415",
      releaseDate = "Dec 24, 2026",
      headline = "Rift-Core Flux Tubes, Live Corner Rift Cutout & 2-Tone Skin-Driven Bulkheads",
      badgeLabel = "CORNER RIFT & 2-TONE SKIN",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "2-Tone Dominant Skin Bulkhead Accents: Added cached HSV dominant-color extraction over each charged ship's equipped armor skin (excluding the central Rift Core socket) to drive outer cockpit bulkheads — top bays, side rails, corner brackets, and 5 bottom dock rims — with 2 high-contrast, calm low-glare tones while preserving dark metal seams and strictly neutral high-contrast text across all Hub and in-Rift screens.",
          "Live Corner Rift Cutout & Shader Replacement: Punched out the static upper-right corner Rift graphic on the Overwatch cockpit frame cleanly along its exact circular bevel and replaced it with the live swirling Rift Core view of the currently charged ship (with calm lifecycle-pausing motion, zero per-frame allocations, and a matching Low Graphics procedural Rift fallback).",
          "Exact Rift-Core-Matched Overwatch Flux Tubes: Aligned all 8 harnessed Rift Core flux palettes 1:1 with each ship's real core vortex across the Overwatch ring flux tubes, upper-right conduit, and lower-right energy cell, keeping them invariant across armor skin swaps and preserving the persisted Helm Dynamic HUD Accents neutral-revert toggle, Target Assist OFF toggles, top-left Helm hitbox, tap-ship Hangar, 5-bay dock order, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 414,
      versionTag = "v1.0.414 // BUILD #414",
      releaseDate = "Dec 24, 2026",
      headline = "Tap-Ship Hangar, Full Top-Left Helm Hitbox, Practice in Helm & Reordered 5-Bay Dock",
      badgeLabel = "TAP-SHIP & 5-BAY DOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Tap-Ship Hangar & Uncluttered Left Stage: Removed the standalone HANGAR button from the Rift Hub stage on both widescreen phones and 8.8-inch tablets so the currently charged ship owns the open left viewport cleanly, with tapping the ship itself opening the Hangar directly (accessible contentDescription = Open Hangar, >= 48dp touch target, calm non-strobing feedback).",
          "Full-Button Top-Left Helm Systems Hitbox: Moved the top-left Helm Systems corner hitbox to the Hub root layer above the top rail and stage body, expanding it across the entire visible v5 gear/rift button (including its lower half below y=86px and outer curved-phone safe-edge padding anchored at 0,0) while keeping clean separation from the Pilot Dossier pocket and charged ship.",
          "Practice / Guide Inside Helm Systems & Reordered 5-Bay Bottom Dock: Relocated Practice / Guide (Range & Tutorial) to a full-width >= 48dp control inside Helm Systems and ordered the 5 bottom dock bays cleanly left-to-right as RESONANCE | HANGAR | SQUADRON | SYNDICATES | SUBSPACE COMMS (with the unread comms pill inset inside bay 5), preserving multi-tone bulkhead accents, Rift-Core flux tubes, neutral text, Target Assist & Dynamic HUD Accents toggles, Low Graphics fallback, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 413,
      versionTag = "v1.0.413 // BUILD #413",
      releaseDate = "Dec 24, 2026",
      headline = "Multi-Tone Bulkhead Skin Accents & Rift-Core-Driven Overwatch Flux Tubes",
      badgeLabel = "MULTI-TONE BULKHEAD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Decoupled Multi-Tone Cockpit Bulkhead Accents: Split cockpit bulkhead tinting across three distinct ship-and-skin zones — subtle anodized primary armor plate highlights, contrasting secondary metallic bevels (top pockets, corner brackets, side rails, 5 bottom bay rims, and top-left Helm Systems gear rim), and crisp outer perimeter edge rims — eliminating flat single-color washes while keeping dark panel seams razor-sharp and all Hub and in-Rift text colors strictly neutral and high-contrast.",
          "Rift-Core-Driven Overwatch Flux Tubes: Isolated the Overwatch ring flux tubes, energy segments, upper-right Rift conduit, and lower-right energy cell behind a dedicated Rift Core resolver driven strictly by your locked-in ship's harnessed Rift (Phase, Gravity, Repulsor, Void, Chrono, Kinetic, Stasis, or Unstable Rift) with calm non-strobing lighting and zero per-frame allocations.",
          "Instant Neutral Revert & Full Hub Parity: Preserved the persisted Dynamic HUD Accents toggle in Helm Systems for immediate neutral frame/flux restoration, persisted >= 48dp Target Assist OFF toggles in both Helm Systems and in-Rift playfield settings, v5 top-left corner Helm Systems icon alignment, Low Graphics procedural fallback, Subspace Comms ring suppression, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 412,
      versionTag = "v1.0.412 // BUILD #412",
      releaseDate = "Dec 24, 2026",
      headline = "Top-Left Corner Helm Systems Hitbox & Clean Left Stage Beneath Hangar",
      badgeLabel = "V5 HELM ICON & STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Top-Left Corner Helm Systems Icon Hitbox: Added a transparent, accessible >= 48dp circular clickable hitbox (contentDescription = Helm Systems) anchored directly over the cockpit border's top-left corner gear/rift icon, respecting display cutouts and staying cleanly separated from the top-left Pilot Dossier bay, top-center Rift Hub header, and top-right Convergence bay across 960x540 phones and 8.8-inch tablets.",
          "Clean Left Stage Around Ship & Hangar: Removed the duplicate stage Helm Systems button from beneath Hangar and rebalanced vertical spacing between the locked-in ship title/Resonance readout, live ship showcase, and Hangar button on both widescreen phones and 8.8-inch tablets.",
          "Full Helm Systems & Cockpit Parity Preserved: Clicking the top-left Helm Systems corner hitbox opens the complete Helm Systems terminal (persisted Target Assist toggle, Dynamic HUD Accents toggle, Audio Synth Deck, Codex, and background brightness slider) while keeping frame-trim accents, harnessed-Rift Overwatch flux tubes, neutral high-contrast text, Subspace Comms ring suppression, Low Graphics procedural gear fallback, and instant pause/stop audio silence intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 411,
      versionTag = "v1.0.411 // BUILD #411",
      releaseDate = "Dec 24, 2026",
      headline = "Frame Trim & Overwatch Flux-Tube Accents Driven by Ship, Skin & Harnessed Rift",
      badgeLabel = "FRAME TRIM & FLUX TUBES",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Pixel-Accurate Cockpit Border Trim Accents (Ship & Armor Skin): Added cached, zero-per-frame-allocation border trim re-accenting across the cockpit top pockets, side rails, corner brackets, and 5 bottom bay rims so metallic trim shifts calmly to match your active locked-in ship and equipped armor skin while keeping dark gunmetal seams untouched and every Hub and in-Rift text color strictly neutral and high-contrast.",
          "Harnessed-Rift Overwatch Flux Tubes, Upper-Right Conduit & Lower-Right Energy Cell: Extended Rift-driven energy re-accenting directly into the Overwatch ring's glowing flux tubes, upper-right Rift conduit, and lower-right energy cell so each hull's harnessed Rift (Phase, Gravity, Repulsor, Void, Chrono, Kinetic, Stasis, or Unstable Rift) illuminates the Overwatch assembly calmly with zero strobing and zero asset edits.",
          "Instant Neutral Revert & Persisted Toggles: Kept the persisted Dynamic HUD Accents toggle in Helm Systems to immediately restore the untouched neutral cockpit shell when OFF, preserved persisted >= 48dp Target Assist OFF toggles in both Helm Systems and in-Rift playfield settings, and maintained full Build #410 crisp ship scaling, 960x540 framing, Low Graphics fallback, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 410,
      versionTag = "v1.0.410 // BUILD #410",
      releaseDate = "Dec 24, 2026",
      headline = "Crisp Hub Ship Art Scaling, Edge-Preserving De-Grain & High-Quality Filtering",
      badgeLabel = "CRISP HUB SHIP ART",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Full Un-Downsampled Hub Ship Decode & De-Grain Polish: Upgraded the Rift Hub left-stage ship renderer to decode full un-downsampled drawable-nodpi hull art for all 8 ships (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) with cached interior edge-preserving de-grain and premultiplied-alpha Mitchell-Netravali bicubic supersampling so armor plates render smoothly without grain or jaggy edges across phones, Studio previews, and 8.8-inch tablets.",
          "Removed Grainy Normal-Map Micro-Speckling & Pixelated Edge Fringe: Bypassed the high-frequency Sobel normal-map relight shader and 1.016x silhouette edge overlay on the Hub stage while compositing the foremost armor hull and soft cast shadow with FilterQuality.High, mipmaps, and zero per-frame Canvas allocations above the calm recessed swirling Rift Core.",
          "Preserved Full Hub & Cockpit Parity: Kept real pilot callsign top-left, Convergence centered above the 1:1 circular Overwatch ring, Helm Systems directly under Hangar, frame-only dynamic accents with Rift-driven flux tubes, persisted Target Assist and Dynamic HUD Accents toggles, Subspace Comms ring hiding, Low Graphics fallback, and instant pause/stop audio silence without modifying any image assets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 409,
      versionTag = "v1.0.409 // BUILD #409",
      releaseDate = "Dec 24, 2026",
      headline = "Frame-Only Dynamic Hull/Skin Trim, Rift-Driven Overwatch Flux Tubes & Target Assist Toggles",
      badgeLabel = "RIFT FLUX TUBES & TRIM",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Frame & Overwatch-Only Dynamic Trim (Neutral Text Locked): Restricted dynamic ship-and-skin accent tinting strictly to cockpit frame and Overwatch trim accents while locking all Rift Hub, header, Helm, and 5-bay bottom dock text colors to crisp neutral high-contrast tones.",
          "Smooth Rift-Driven Overwatch Flux Tubes: Added calm, non-strobing segmented flux tube energy arcs around the Overwatch ring that transition smoothly to match the Rift harnessed by your locked-in hull (Phase Rift, Gravity Rift, Repulsor Rift, Void Rift, Chrono Rift, Kinetic Rift, Stasis Rift, or Unstable Rift) with dark metallic seams preserved and zero per-frame Canvas allocations.",
          "Persisted Dynamic HUD Accents & Target Assist Toggles: Kept >= 48dp persisted Target Assist ON/OFF toggles in both Helm Systems and the live in-Rift playfield settings menu alongside a persisted Dynamic HUD Accents toggle in Helm Systems that disables both dynamic frame tinting and Rift-driven flux tubes immediately back to neutral cockpit lighting.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 408,
      versionTag = "v1.0.408 // BUILD #408",
      releaseDate = "Dec 23, 2026",
      headline = "Target Assist Toggles (Helm + In-Rift) & Calm Dynamic Hull/Skin HUD Accents",
      badgeLabel = "HUD ACCENTS & TARGET ASSIST",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Persisted Target Assist Toggles in Helm Systems & In-Rift Settings: Surfaced clean >= 48dp Target Assist ON/OFF toggles directly in Helm Systems and the in-Rift playfield settings menu backed by shared persistence so pilots can disable or re-enable Target Assist instantly from the Hub or mid-match.",
          "Calm Dynamic Hull/Skin HUD Accents & Instant Neutral Fallback Toggle: Added an 8-ship and armor-skin palette mapper with a low-glare saturation/luminance clamp and zero strobing that softly tints Hub cockpit trim to match your locked-in hull and equipped skin, paired with a persisted HUD Accents toggle in Helm Systems to return immediately to the neutral frame look.",
          "Preserved Full Hub & Arena Parity: Kept real pilot callsign top-left, Convergence centered above the circular Overwatch ring, Helm Systems directly under Hangar, Subspace Comms ring hiding, Low Graphics fallback, 960x540 framing, zero per-frame Canvas allocations, canonical RIFT copy, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 407,
      versionTag = "v1.0.407 // BUILD #407",
      releaseDate = "Dec 23, 2026",
      headline = "Circular Overwatch Cutout & Lower-Arc Seam Fix Across Phone and Tablet Viewports",
      badgeLabel = "CIRCULAR CUTOUT FIX",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Eliminated Straight Horizontal Lower-Arc Cutout Line: Shifted the Overwatch ring and 5-bay bottom dock slice boundary down to the exact y=642 transparent gap below the ring's curved gold lower arc and Flux Capacitor assembly so the lower curve meets the bottom dock smoothly with zero flat horizontal slicing or dark rectangular seam patches.",
          "True Circular CircleShape Overwatch Aperture Bounds: Locked the live Overwatch ring container and aperture canvas to strict 1:1 CircleShape bounds matching the 485px circular inner opening across 960x540 phones, ultrawide displays, and 8.8-inch tablets without touching any bundled drawable assets.",
          "Preserved Full Hub Layout Parity & Guardrails: Kept real pilot callsign top-left, Convergence centered directly above the ring, Helm Systems beneath Hangar, inset Subspace Comms unread badge, Subspace Comms ring hiding, Low Graphics fallback, >= 48dp touch targets, calm non-strobing motion, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 406,
      versionTag = "v1.0.406 // BUILD #406",
      releaseDate = "Dec 23, 2026",
      headline = "Finalized v4 Cockpit Shell Commit, Zero Step Misalignment & Hub Scale Parity",
      badgeLabel = "V4 SHELL PARITY",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "v4 Full-Resolution Cockpit Shell & Clean Repository Root: Deployed the updated 2688x1512 transparent-center v4 bg_hub_overwatch_cockpit_shell_3d WebP asset into drawable-nodpi with lossless alpha and removed the leftover v3 root ZIP archive.",
          "Zero Horizontal Step Misalignment & Expanded v4 Ring Aperture: Re-indexed the top-rail slice bridges and left armor pillar to match the v4 diagonal strut and sleeker 483px circular Overwatch aperture at uniform 1:1 scale, eliminating top-left and top-right step seams across 960x540 phones, ultrawide displays, and 8.8-inch tablets.",
          "Hub Scale Parity & Hardened Guardrails: Kept the circular Overwatch ring expanding cleanly down to the 5-bay dock with zero lower-seam patches, all 8 controls centered at >= 48dp touch targets, real pilot callsign top-left, Convergence above the ring, Helm Systems beneath Hangar, Subspace Comms ring hiding, Low Graphics fallback, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 405,
      versionTag = "v1.0.405 // BUILD #405",
      releaseDate = "Dec 23, 2026",
      headline = "Expanded 1:1 Tablet Overwatch Ring, Removed Lower-Seam Patch & Tightened Left Stage",
      badgeLabel = "TABLET RING EXPANSION",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Full-Height 1:1 Tablet Overwatch Ring Expansion: Expanded the circular Overwatch ring on 8.8-inch tablets to fill the full vertical right-stage span down to the 5-bay dock while staying a true 1:1 circle on both tablets and wide phones.",
          "Removed Stray Lower-Seam Patch & Compacted Floating Top Labels: Removed the dark rectangular lower-right bezel connector beneath the Overwatch ring so the transparent cockpit shell and live starfield show cleanly, while compacting the top-left pilot pocket, top-center Rift Hub header, and top-right Convergence block dynamically above the ring.",
          "Balanced Tablet Left-Stage Spacing & Dock Guardrails: Tightened vertical spacing between the active ship, its readout, Hangar, and Helm Systems on tablets to remove oversized gaps while preserving >= 48dp bottom dock buttons, inset Subspace Comms badge, Low Graphics fallback, and Subspace Comms ring hiding.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 404,
      versionTag = "v1.0.404 // BUILD #404",
      releaseDate = "Dec 23, 2026",
      headline = "Committed v3 Overwatch Cockpit Shell & Locked All 8 Button Dead-Centers",
      badgeLabel = "V3 COCKPIT DEAD-CENTERS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Clean v3 Overwatch Cockpit Shell Integration: Wired the updated 1344x756 bg_hub_overwatch_cockpit_shell_3d border edge-to-edge while removing legacy top-pocket box overlays and stray webbing/bottom-bay clipping so every gold bezel and dark-glass bay renders intact.",
          "Exact 8-Button Physical Dead-Center Lock: Anchored Top-Left Pilot Dossier (21.2%, 5.7%), Top-Center Rift Hub (50.0%, 5.7%), Top-Right Convergence (78.8%, 5.7%), and all 5 bottom dock bays (11.6%, 30.1%, 50.0%, 69.9%, 88.4% at 91.3% H) directly at their measured cockpit dead-centers with >= 48dp touch targets.",
          "1:1 Circular Overwatch Ring & Centered Telemetry: Kept the right-stage Overwatch ring and top-right Unstable Rift node locked to a true 1:1 circle directly beneath Convergence, with centered single-line typography, inset Subspace Comms unread badge, and Helm Systems directly beneath Hangar.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 403,
      versionTag = "v1.0.403 // BUILD #403",
      releaseDate = "Dec 23, 2026",
      headline = "Floated Top Pockets from Convergence Scale, Trimmed Ring Webbing & Removed Bottom Bulkhead Strip",
      badgeLabel = "FLOATING TOP POCKETS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Convergence-Driven Floating Top Pockets: Measured the top-right Convergence header as the unified size and typography reference across phone, ultrawide, and tablet viewports so the top-left pilot callsign pocket and top-center Rift Hub pocket float cleanly above the outer cockpit frame with zero text or bezel clipping.",
          "Clean Circular Overwatch Ring Webbing Trim: Applied a zero-allocation cached circular clip mask to the Overwatch ring overlay to shear off the top-left and bottom-left conduit webbing spurs while preserving the 1:1 circular ring rim and top-right Unstable Rift node.",
          "Removed Bottom Bulkhead Strip & Double-Seam Line: Cropped out the 3-tick horizontal metal bulkhead strip between the Overwatch ring bottom and the 5 bottom dock buttons in both the integrated shell and Low Graphics procedural fallback, giving the ring full vertical clearance while keeping all 5 bottom buttons >= 48dp.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 402,
      versionTag = "v1.0.402 // BUILD #402",
      releaseDate = "Dec 23, 2026",
      headline = "Locked 1:1 Circular Overwatch Ring, Anchored Top Letterboxes & Centered Active Rift Over Ring",
      badgeLabel = "1:1 OVERWATCH RING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True 1:1 Circular Overwatch Shell Rendering: Upgraded the integrated bg_hub_overwatch_cockpit_shell_3d overlay to aspect-preserving multi-slice rendering so the Overwatch ring and top-right Unstable Rift node always stay a crisp 1:1 circle on both ultrawide phones and 8.8-inch tablets with zero oval stretching.",
          "Adaptive Phone & Tablet Right-Stage Anchoring: Anchored the circular Overwatch ring flush to the right stage so 8.8-inch 16:10 tablets showcase the ring across the right half of the screen while 20:9 ultrawide phones open generous left-stage breathing room for the Charged Ship, Hangar, and Helm Systems stack.",
          "Letterbox-Locked Top Pockets & Dynamic Active Rift Alignment: Anchored the pilot callsign / Pilot Dossier inside the top-left letterbox, centered Rift Hub and live build status inside the top-center letterbox, and dynamically centered the active Rift name and telemetry directly above the Overwatch ring across every screen aspect ratio.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 401,
      versionTag = "v1.0.401 // BUILD #401",
      releaseDate = "Dec 23, 2026",
      headline = "Removed Robolectric Network Test Blocker & Hardened Offline CI Test Harness",
      badgeLabel = "OFFLINE CI HARNESS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Removed Unused ExampleRobolectricTest Blocker: Deleted the legacy template ExampleRobolectricTest suite and added an explicit test-runner exclusion in app/build.gradle.kts so CI never invokes stubbed template Robolectric runners or triggers unwanted remote Maven artifact fetches.",
          "Hardened Offline Robolectric Cache Resolution: Extended local Robolectric cache discovery across environment, user-home, and container Maven caches so RiftAuditConsistencyTest and RiftViewportSmokeTest execute deterministically offline with zero failures.",
          "Verified Full Lockstep & Release Integrity: Synchronized Build #401 across Gradle, changelog, and viewport smoke tests while preserving all Rift Hub Overwatch Cockpit Shell visuals, 8-ship 100-point parity, calm lighting, >= 48dp touch targets, and instant pause/stop audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 400,
      versionTag = "v1.0.400 // BUILD #400",
      releaseDate = "Dec 23, 2026",
      headline = "Switched Rift Hub Border to Overwatch Cockpit Shell & Purged Legacy Border Asset",
      badgeLabel = "OVERWATCH SHELL",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Purged Old Perimeter Border Asset & Stray Archive: Removed the retired bg_hub_cockpit_perimeter_frame_3d drawable and cleared the root archive so bg_hub_overwatch_cockpit_shell_3d is the single authoritative Rift Hub cockpit frame.",
          "Full-Bleed Overwatch Cockpit Shell Wiring: Rewired every Rift Hub frame reference, cache lookup, and diagnostic log to bg_hub_overwatch_cockpit_shell_3d, rendering edge-to-edge above the space backdrop and below interactive controls across Rift Hub and all non-Comms sub-screens while suppressing legacy borders, standalone top plates, separate bottom dock slabs, and duplicate Overwatch bezels (preserving Low Graphics fallback and full-width SUBSPACE COMMS).",
          "Preserved Live Hub Layout & Verification Guardrails: Kept the real pilot callsign top-left, active Rift pocket top-right untouched, HELM SYSTEMS directly beneath HANGAR, >= 48dp touch targets, calm non-strobing motion, and instant pause/stop audio silence, verified by updated viewport smoke tests.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 399,
      versionTag = "v1.0.399 // BUILD #399",
      releaseDate = "Dec 23, 2026",
      headline = "Practice Rift Crate Conservation Lock & Deterministic Audit Verification",
      badgeLabel = "CRATE CONSERVATION",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Closed Crate Conservation on Practice Rift Entry: Reset the Practice Rift ship roster before arena crate generation and enforced the 12-buff floor when placing the guaranteed near-spawn Practice Supply Pod so entry crates never overflow the closed budget or pop on the first simulation tick.",
          "Deterministic Crate-Economy Audit Coverage: Hardened the closed crate economy, Plasma Rift drop, Practice floor, and bot anti-hoard audit check so random spawn overlap cannot masquerade as vanished playfield crates while asserting zero unaccounted mid-flight crate loss.",
          "Preserved Rift Hub Lockstep & Release Integrity: Kept the real pilot callsign top-left (never a ship name or Horizon), active Rift pocket top-right untouched, Helm Systems directly under Hangar, >= 48dp touch targets, calm non-strobing lighting, and instant pause/stop audio silence across debug and release builds.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 398,
      versionTag = "v1.0.398 // BUILD #398",
      releaseDate = "Dec 23, 2026",
      headline = "Build-Keyed Perimeter Frame Cache, HORIZON/Ship Callsign Guard & Hub Draw-Order Lock",
      badgeLabel = "PERIMETER CACHE LOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Build-Keyed Perimeter Frame Cache & Transient Null Recovery: Keyed HubPerimeterFrameValidationCache on resource ID, resource entry name, and build version so stale cross-build cache entries cannot mask bg_hub_cockpit_perimeter_frame_3d, and updated rememberHubValidatedPerimeterFrameState to recover automatically if a cold-start frame ever returns null while keeping Low Graphics fallback and full-width SUBSPACE COMMS intact.",
          "Locked Pilot Callsign Guard Against HORIZON & Ship Names: Hardened resolveHubPilotIdentityLabel and OrbitalHubSpatialStage to reject HORIZON, ephemeral Drifter/RFT placeholders, and all 8 ship names while preferring the live authenticated, engine, Squadron leader, and persisted pilot callsign and Syndicate tag in the top-left pocket.",
          "Verified Hub Layout & Regression Coverage: Kept top-right CONVERGENCE untouched, HELM SYSTEMS directly beneath HANGAR, >= 48dp touch targets, calm non-strobing motion, and suppressed legacy borders/plates/dock slabs/Overwatch bezels whenever the integrated frame is active, backed by Build #398 regression tests.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 397,
      versionTag = "v1.0.397 // BUILD #397",
      releaseDate = "Dec 22, 2026",
      headline = "Non-Poisoning Perimeter Frame Cache, Enforced Full-Bleed Bounds & Hardened Overlay Tests",
      badgeLabel = "NON-POISONING CACHE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Zero Negative-Cache Lock-In & Premultiplied ARGB_8888 Decode: Restricted HubPerimeterFrameValidationCache to cache strictly verified non-null active perimeter frame bitmaps with inPremultiplied enabled, guaranteeing transient decode glitches or fallback states can never permanently lock out bg_hub_cockpit_perimeter_frame_3d.",
          "Enforced Full-Bleed Overlay Bounds & Explicit Z-Order Ladder: Enforced fillMaxSize() inside HubFullPerimeterCockpitFrameOverlay across both active and Low Graphics fallback paths and anchored NexusSpaceGlView at zIndex(0f) strictly beneath the perimeter frame (0.5f) and interactive Hub controls (1f).",
          "Preserved Live Layout Wins & Hardened Build Guardrails: Kept the real pilot callsign top-left, active Rift pocket top-right untouched, HELM SYSTEMS directly beneath HANGAR, >= 48dp touch targets, calm non-strobing motion, and full-width SUBSPACE COMMS without the Overwatch ring, while verifying resilient perimeter active/fallback/alpha checks and Build #397 lockstep.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 396,
      versionTag = "v1.0.396 // BUILD #396",
      releaseDate = "Dec 22, 2026",
      headline = "Forced Visible Integrated Perimeter Frame, Audited Overlay Gates & Hardened Viewport Tests",
      badgeLabel = "OVERLAY GATE LOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Forced Direct Full-Bleed Perimeter Frame Rendering: Removed the offscreen graphicsLayer and hubStageAlpha fade gate on HubFullPerimeterCockpitFrameOverlay so bg_hub_cockpit_perimeter_frame_3d renders visibly edge-to-edge across all four edges at full opacity above the space backdrop and below interactive controls across Rift Hub and all non-Comms sub-screens.",
          "Live Graphics-Tier Reactivity & Decode Resilience: Synced RiftSpriteBaker.initHubAssetContext and observed RiftSpriteBaker.spriteVisualRevision inside rememberHubValidatedPerimeterFrameState so Low Graphics toggles in Helm Systems immediately switch between the integrated perimeter frame and procedural fallback, and added recycled-bitmap guarding plus BitmapDrawable fallback inside HubPerimeterFrameValidationCache.",
          "Preserved Live Hub Layout & Hardened Viewport Guardrails: Kept the real pilot callsign top-left, active Rift pocket top-right untouched, HELM SYSTEMS directly beneath HANGAR, >= 48dp touch targets, calm non-strobing motion, and full-width SUBSPACE COMMS without the Overwatch ring, while hardening viewport tests with resilient perimeter-frame active, fallback, and alpha checks.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 395,
      versionTag = "v1.0.395 // BUILD #395",
      releaseDate = "Dec 22, 2026",
      headline = "Single Root Perimeter Frame State, Hardened Alpha Validation Gate & Pilot Callsign Binding",
      badgeLabel = "SINGLE FRAME STATE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Hardened Perimeter Frame Validation Gate: Synchronized HubPerimeterFrameValidationCache, eliminated permanent null-cache poisoning on transient decode exceptions, added software ARGB_8888 hardware-bitmap guarding plus openRawResource stream fallback, and sampled the exact 1344x756 center, left viewport, and integrated Overwatch aperture center (alpha = 0).",
          "Single Shared Root Perimeter Frame State: Resolved bg_hub_cockpit_perimeter_frame_3d once at the Rift Hub root (observing graphics-tier updates) and passed one HubValidatedPerimeterFrameState down into the perimeter overlay, Orbital Hub stage, top bar, 5-bay bottom dock, and terminal deck so legacy procedural outer borders, standalone top plates, separate bottom dock slabs, and duplicate Overwatch ring bezels stay suppressed everywhere except Low Graphics fallback and full-width SUBSPACE COMMS.",
          "Pilot Callsign Top-Left Pocket Binding Guard: Added resolveHubPilotIdentityLabel so the top-left Pilot Dossier pocket always displays the pilot's real callsign (and Syndicate tag when active), never defaulting to blank or any ship name such as PULSAR, while keeping the top-right active Rift pocket untouched and HELM SYSTEMS directly underneath HANGAR.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 394,
      versionTag = "v1.0.394 // BUILD #394",
      releaseDate = "Dec 22, 2026",
      headline = "Pilot Dossier Top-Left Pocket, Helm Systems Under Hangar & Forced Integrated Overwatch Border",
      badgeLabel = "INTEGRATED FRAME LOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Fixed Top-Left Pocket & Preserved Top-Right Pocket: Restored the pilot callsign and PILOT DOSSIER label flush inside the widened top-left HUD pocket (never showing the ship name) while leaving the top-right active Rift name and compact telemetry pocket untouched.",
          "Seated HELM SYSTEMS Directly Underneath HANGAR: Positioned HELM SYSTEMS (AUDIO & CODEX) directly underneath HANGAR in the left-stage stack across both widescreen phones and 8.8-inch tablets with >= 48dp touch targets and single-line ellipsis safety.",
          "Forced Integrated Overwatch Border & Purged Legacy Chrome: Resolved the unpacked bg_hub_cockpit_perimeter_frame_3d directly at compile time so the integrated right-side Overwatch ring renders full-bleed across Rift Hub and all non-Comms Hub sub-screens while completely suppressing the legacy procedural outer border, standalone top plate, separate bottom dock slabs, duplicate procedural Overwatch bezel, and legacy terminal frame borders (preserving Low Graphics fallback and full-width SUBSPACE COMMS).",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 393,
      versionTag = "v1.0.393 // BUILD #393",
      releaseDate = "Dec 22, 2026",
      headline = "Recovery Build Lockstep: Top-Corner HELM SYSTEMS & Rift Name Swap with Integrated Overwatch Frame",
      badgeLabel = "OVERWATCH LOCKSTEP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Top-Corner Pocket Swap Locked In: Confirmed HELM SYSTEMS (AUDIO & CODEX) flush in the top-left pocket, RIFT HUB + SYNCED + v1.0.393 centered in the top-center pocket, and the active Rift name (such as CONVERGENCE) with compact telemetry flush in the top-right pocket using single-line ellipsis and symmetric safe-cutout padding with zero hover boxes or clipping.",
          "Integrated Overwatch Perimeter Frame & Clean SUBSPACE COMMS: Confirmed bg_hub_cockpit_perimeter_frame_3d renders full-bleed across Rift Hub and all non-Comms Hub sub-screens while suppressing the Overwatch ring inside SUBSPACE COMMS for full-width reading and chat space, and suppressing the duplicate procedural Overwatch bezel whenever the integrated frame is active.",
          "Preserved Calm Hub Polish & Lockstep Build: Preserved NNN / NNN kills/deaths without the small blue icon, calm flash-free buttons and highlight-free 360-degree ship spin/tilt with zero dark stage disc, Intel-gated ENTER RIFT, centered 5-bay bottom dock with inset SUBSPACE COMMS badge, and >= 48dp touch targets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 392,
      versionTag = "v1.0.392 // BUILD #392",
      releaseDate = "Dec 22, 2026",
      headline = "Top-Corner HELM SYSTEMS & Active Rift Slot Swap with Integrated Overwatch Frame",
      badgeLabel = "OVERWATCH FRAME SWAP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Swapped Top-Corner Command Pockets: Seated HELM SYSTEMS (AUDIO & CODEX) flush inside the widened top-left pocket, kept RIFT HUB + SYNCED + v1.0.392 centered in the top-center pocket, and anchored the active Rift name (such as CONVERGENCE) with compact timer, Resonance, and pilot telemetry flush inside the top-right pocket with zero hover boxes or clipping on phones and 8.8-inch tablets.",
          "Integrated Overwatch Perimeter Frame Across Hub & Sub-Screens: Rendered the unpacked 2688x1512 / 1344x756 bg_hub_cockpit_perimeter_frame_3d with its integrated right-side Overwatch circular housing full-bleed across Rift Hub and all Hub sub-screens while suppressing the Overwatch ring inside SUBSPACE COMMS for full-width reading and chat space.",
          "Zero Duplicate Procedural Overwatch Bezel & Balanced Stage: Suppressed the legacy duplicate procedural Overwatch ring bezel whenever the integrated frame is active (preserving Low Graphics and missing-drawable fallback), anchored live radar and Intel-gated ENTER RIFT directly inside the circular ring aperture, and positioned Pilot Dossier cleanly beside HANGAR while keeping 360-degree ship spin/tilt and NNN / NNN kills/deaths intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 391,
      versionTag = "v1.0.391 // BUILD #391",
      releaseDate = "Dec 22, 2026",
      headline = "Calm Flash-Free Hub Interaction, NNN / NNN Kills/Deaths Readouts, Larger Balanced Ship & Centered Stage",
      badgeLabel = "CALM STAGE POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Calm Flash-Free Buttons & Highlight-Free Ship Spin/Tilt: Removed the Android ripple snow/flash effect on Rift Hub buttons, stripped the transparent highlight box when grabbing, spinning, or tilting the stage ship, and smoothed out rapid scanline/surge flicker for steady, photosensitivity-safe interaction.",
          "Clean NNN / NNN Kills / Deaths Readouts: Replaced decimal ratio formatting with direct Kills / Deaths counters (NNN / NNN) next to both the stage ship Resonance readout and the bottom RESONANCE dock bay, and removed the small blue mark beside both counters.",
          "Centered Middle Stage & Larger Dynamically Balanced Ship: Centered the middle-stage ship name, HANGAR button, and Rift mode header (CONVERGENCE) horizontally on widescreen phones, scaled the Rift Hub ship noticeably larger, and applied a dynamic viewport-driven outward horizontal offset so phones and 8.8-inch tablets stay cleanly balanced with zero clipping or Overwatch ring overlap.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 390,
      versionTag = "v1.0.390 // BUILD #390",
      releaseDate = "Dec 22, 2026",
      headline = "360-Degree 2D Stage Ship Spin with Tilt, Clean Floating Backdrop & Restored Ratio Readouts",
      badgeLabel = "360 STAGE SPIN",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "360-Degree 2D Ship Rotation with 3-Layer Tilt: Dragging the active ship on the Rift Hub stage now smoothly rotates it a full 360 degrees in 2D alongside the existing 3-layer grab-and-tilt depth and calm damped spring-back, reusing pre-allocated state with zero rapid flashing.",
          "Stage Disc Removed for Pure Space Float: Stripped the dark circular stage pad and aura disc beneath the Hub ship so the hull floats cleanly over the calm nebula and starfield backdrop.",
          "Restored Combat Ratio Readouts: Restored the active ship's combat ratio directly beside its Resonance readout on the stage and restored the account-wide combat ratio beside the Resonance readout inside the bottom dock while preserving Intel-gated ENTER RIFT and all 5 centered bottom bays.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 389,
      versionTag = "v1.0.389 // BUILD #389",
      releaseDate = "Dec 22, 2026",
      headline = "Grab-and-Tilt 3-Layer Stage Ship Rig, Calm Motion & Polished Hub Layout",
      badgeLabel = "STAGE TILT RIG",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Grab-and-Tilt Stage Ship Inspection: You can now press and drag the active 3 o'clock ship on the Rift Hub stage to tilt it smoothly in 3D, with a calm damped spring return back to neutral on release while quick taps continue opening the Hangar.",
          "Subtle 3-Layer Depth & Grounded Shadow Rim: Tilting shifts the hull outline, recessed swirling Rift Core, and normal-mapped armor plate by distinct depth weights above a soft grounded floor shadow and calm rim glow, with zero rapid flashing or per-frame heap allocations.",
          "Polished Top Bar, Responsive Phone/Tablet Stage & Intel-Gated Enter Rift: Preserves the icon-free widened top bar pockets with zero hover boxes or K/D clutter, middle-column phone vs. vertical-stack 8.8-inch tablet stage alignment, in-ring Intel-gated ENTER RIFT, and 5 centered bottom dock bays with the inset Subspace Comms badge.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 388,
      versionTag = "v1.0.388 // BUILD #388",
      releaseDate = "Dec 22, 2026",
      headline = "Clean Top Bar Pockets, Responsive Phone/Tablet Hub Stage & Intel-Gated Enter Rift",
      badgeLabel = "RESPONSIVE HUB STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Clean Top Bar & Widened Flush Pockets: Removed the small emblem beside RIFT HUB (re-centering RIFT HUB and its live version line), stripped the small icons beside Pilot Dossier and HELM SYSTEMS, removed K/D ratio counters from the main Rift Hub, and widened all three top text pockets slightly with zero hover windows or clipping.",
          "Aspect-Responsive Phone & Tablet Hub Stage: On widescreen phones, the active ship name, HANGAR button, and Rift mode header (CONVERGENCE) now sit cleanly in the middle between the live 3:00 ship and the Overwatch ring; on squarer 8.8-inch tablets, they stack above and below with balanced spacing and zero clipping.",
          "Intel-Gated In-Ring Enter Rift: ENTER RIFT now stays hidden by default to keep the Hub clean and surfaces alongside Rift Intel directly inside the Overwatch ring when tapping CONVERGENCE, while preserving all 5 centered bottom dock bays and the inset Subspace Comms badge.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 387,
      versionTag = "v1.0.387 // BUILD #387",
      releaseDate = "Dec 22, 2026",
      headline = "Flush Top-Slot HUD Border Integration & Floating Hover Window Removal",
      badgeLabel = "FLUSH TOP SLOTS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Removed Floating Top Hover Overlays: Stripped procedural dark-glass hover cards and reverted the enlarged top-center RIFT HUB box back into the native center recess of bg_hub_cockpit_perimeter_frame_3d so Pilot Dossier, RIFT HUB, and HELM SYSTEMS sit completely flush inside the widened border pockets.",
          "Exact Proportional Top-Recess Anchoring: Seated top-left Pilot Dossier (0.0327..0.2574, midX=0.1451, midY=0.0767), top-center RIFT HUB (0.3958..0.6034, midX=0.4996, midY=0.0582, routing straight to Rift Modes), and top-right HELM SYSTEMS (0.7418..0.9665, midX=0.8542, midY=0.0767) directly inside the full-bleed HUD Border with safe-cutout padding applied solely to interactive text.",
          "Verified Full-Suite Viewport Containment & Lockstep: Preserved 5-bay bottom dock midpoint centering, inset Subspace Comms badge, left-stage exploding-ship battle marks and Hangar, right-stage Convergence, Overwatch ring, and Enter Rift across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 386,
      versionTag = "v1.0.386 // BUILD #386",
      releaseDate = "Dec 22, 2026",
      headline = "Expanded Top HUD Border Pockets, Exploding-Ship Battle Marks & Exact Top/Bottom Bay Midpoint Anchoring",
      badgeLabel = "POCKET ANCHORED",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Expanded Gunmetal-and-Gold Top HUD Pockets: Widened the top-left Pilot Dossier, top-center RIFT HUB, and top-right HELM SYSTEMS dark-glass pockets to seamlessly house locked-in text sizes without crowding or border spill while keeping centered RIFT HUB routed directly to Rift Modes.",
          "Simplified Exploding-Ship Battle Ratio Indicators: Replaced overly detailed miniature K/D crests beside Pilot Dossier and ship ratio readouts with a crisp, high-contrast zero-GC vector exploding-ship battle indicator readable at 24dp with zero new raster assets.",
          "Exact Full-Bleed Top & 5-Bay Bottom Midpoint Anchoring: Removed asymmetric outer safeDrawing drift on the full-bleed Hub main stage and mathematically anchored all 5 bottom dock bays (RESONANCE, SQUADRON, SYNDICATES, SUBSPACE COMMS, PRACTICE / GUIDE) to the exact measured midpoints of the 2688x1512 HUD Border with the Subspace Comms badge cleanly inset inside its bay.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 385,
      versionTag = "v1.0.385 // BUILD #385",
      releaseDate = "Dec 21, 2026",
      headline = "Locked 2688x1512 Full-Bleed HUD Border Active & Complete Legacy Chrome Suppression",
      badgeLabel = "BORDER LOCKED",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Native 2688x1512 Full-Bleed HUD Border Locked Active: Decoded bg_hub_cockpit_perimeter_frame_3d at full native 2688x1512 resolution (inSampleSize = 1) with transparent-center validation and zero landscape-only rejection, rendering edge-to-edge behind live Compose controls across phones and 8.8-inch tablets.",
          "Suppressed Competing Top-Rail & Bottom-Dock Procedural Chrome: Bypassed procedural chamfered pod borders on Pilot Dossier and HELM SYSTEMS as well as bottom-dock strips, divider seams, and bay fills whenever the HUD Border is active and Low Graphics is off, keeping safe-area insets strictly on interactive controls.",
          "Tightened 5-Bay Alignment & Viewport Smoke Verification: Aligned the 5 transparent bottom dock bays cleanly inside the 2688x1512 frame's recessed gunmetal bays with the inset Subspace Comms badge, and locked RiftViewportSmokeTest to assert non-null active 2688x1512 HUD Border resolution across both 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 384,
      versionTag = "v1.0.384 // BUILD #384",
      releaseDate = "Dec 21, 2026",
      headline = "Hard-Purged Legacy Hub Plate/Dock Images, Strict HUD Border Fallback Gate & Explicit Asset Diagnostics",
      badgeLabel = "CHROME PURGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Hard-Purged Legacy Hub Images & Procedural Overlays: Removed all active draw calls to standalone top plate and bottom panel images (ic_hub_top_rift_hub_plate_3d and ic_hub_cockpit_bottom_panel_3d), competing procedural header plates, and bottom-dock bay fill/glow boxes from the Rift Hub render path.",
          "Strict HUD Border Full-Bleed Wiring & Explicit Asset Diagnostics: Wired bg_hub_cockpit_perimeter_frame_3d full-bleed across all four edges behind safe-inset interactive controls with explicit bitmap resolution, dimension, sample-size, and alpha diagnostics, hard-gating the calm minimal perimeter fallback strictly to Low Graphics or a null/invalid HUD Border bitmap.",
          "Clean Transparent 5-Bay Dock Touch Targets: Converted all 5 bottom dock bays (RESONANCE, SQUADRON, SYNDICATES, SUBSPACE COMMS, PRACTICE / GUIDE) into clean transparent >= 48dp touch targets with centered labels and the inset Subspace Comms unread badge while preserving top-center RIFT HUB -> Rift Modes routing and dedicated left/right vertical stage slots.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 383,
      versionTag = "v1.0.383 // BUILD #383",
      releaseDate = "Dec 21, 2026",
      headline = "Authoritative HUD Perimeter Wire-Up, Legacy Chrome Purge & Dedicated Rift Hub Vertical Slots",
      badgeLabel = "HUD BORDER LOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Authoritative Full-Bleed HUD Border & Legacy Chrome Purge: Rendered bg_hub_cockpit_perimeter_frame_3d full-bleed behind live Compose chrome and hard-bypassed procedural perimeter lines, standalone top plate graphics, standalone bottom-dock strip graphics, and outer dock bay glow halos whenever the perimeter frame is active while preserving calm non-strobing Low Graphics fallback.",
          "Locked Top Rail & Direct RIFT HUB Modes Entry: Wired tapping the centered RIFT HUB header on the main screen directly into Rift Modes, removed the separate bottom-middle RIFT MODES button, and kept Pilot Dossier in top-left and HELM SYSTEMS in top-right inside symmetric safe-cutout insets.",
          "Dedicated Left & Right Stage Vertical Slot Lock: Stacked ship name, historic ratio (without literal K/D text), and Resonance above the live 3:00 ship with HANGAR below on the left stage, and stacked CONVERGENCE above the right-shifted circular Overwatch ring with ENTER RIFT below on the right stage while preserving centered 5-bay dock alignment and the inset Subspace Comms unread badge (top = 8dp, end = 14dp).",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 382,
      versionTag = "v1.0.382 // BUILD #382",
      releaseDate = "Dec 21, 2026",
      headline = "Unified Top-Bar Safe-Cutout Padding Across Authored & Procedural Perimeter Frame Fallbacks",
      badgeLabel = "PERIMETER PADDING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Consistent 24dp Safe-Cutout Corner Padding in All Frame Modes: Unified TwinStageTopHeaderBar outer horizontal padding to 14dp (24dp total with 10dp corner shoulder padding) and twin-stage body padding to 12dp across both authored perimeter frames and the procedural full-perimeter cockpit housing fallback so Pilot Dossier and HELM SYSTEMS always stay symmetrically inset across 8.8-inch 16:10 tablet and 960x540 phone viewports.",
          "Eliminated Competing Stretched Top Plate Bitmap in Fallback Mode: Removed the stretched standalone top-plate image branch when procedural perimeter fallback is active so the unified procedural top housing renders cleanly without duplicate plate seams.",
          "Hardened Perimeter Frame Guardrail Verification: Updated RiftViewportSmokeTest to validate both active authored landscape perimeter decoding and safe procedural fallback when a non-landscape or opaque drawable is rejected by HubPerimeterFrameValidationCache.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 381,
      versionTag = "v1.0.381 // BUILD #381",
      releaseDate = "Dec 21, 2026",
      headline = "Unified Top RIFT HUB Plate, Main-Screen Shard Store Removal & High-Clarity HUD Icon Floor",
      badgeLabel = "UNIFIED TOP BAR",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Main Rift Hub Shard Store Cleanup: Removed the Shard Store (999) readout and button from the main Rift Hub top bar and landing surface while keeping Rift Billing, tester treasury invariants, and Shard Store bay modals intact.",
          "Unified Top RIFT HUB Plate Hierarchy: Nested Pilot Dossier (left, weight 1f), RIFT HUB / SYNCED • v1.0.381 (center, wrapContentWidth), and HELM SYSTEMS / AUDIO & CODEX (right, weight 1f) inside one widened top RIFT HUB plate Row with safeDrawing/displayCutout horizontal padding on the inner Row only while bg_hub_cockpit_perimeter_frame_3d stays full-bleed.",
          "Icon Legibility Floor & Comms Badge Clearance: Scaled ic_hub_helm_systems_3d, ic_hub_account_kd_crest_3d, ic_hub_ship_kd_crest_3d, and ic_hub_rift_shard_3d (where still used in Daily Directives) to 22dp-26dp inside subtle dark contrast badges rendered at FilterQuality.High, and inset the Subspace Comms unread badge cleanly to top = 8dp, end = 14dp while preserving centered 5-bay dock alignment and left-flank ship telemetry.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 380,
      versionTag = "v1.0.380 // BUILD #380",
      releaseDate = "Dec 21, 2026",
      headline = "Helm Systems Unclipped Auto-Fit, Symmetric Top Cutout Padding, Clean Hangar Brackets & 5-Bay Dock Polish",
      badgeLabel = "HELM AUTO-FIT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Zero-Clip HELM SYSTEMS & Top-Bar Auto-Fit: Measured the real HELM SYSTEMS pod width via BoxWithConstraints with fontScale-aware monospace sizing, weighted text layout, and 10dp symmetric corner shoulder padding plus displayCutout mirroring so the full HELM SYSTEMS title (including the leading H), AUDIO & CODEX, Pilot Dossier, and Shard Store never clip while bg_hub_cockpit_perimeter_frame_3d stays full-bleed.",
          "Unified Left-Flank HANGAR Framing & Right-Flank Balance: Upgraded the left-flank HANGAR button to crisp inward-angled reticle brackets matching CONVERGENCE, RIFT MODES, and ENTER RIFT while removing the orphaned underline framing bar.",
          "Font-Scale-Safe 5-Bay Dock Centering & Comms Badge Clearance: Applied fontScale-aware monospace auto-sizing across all five bottom dock bays with horizontal and vertical centering inside measured bay bounds (>= 48dp touch targets) and the Subspace Comms unread badge cleanly inset at top = 6dp, end = 12dp.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 379,
      versionTag = "v1.0.379 // BUILD #379",
      releaseDate = "Dec 21, 2026",
      headline = "Rift Hub Alignment Cleanup: 5-Bay Dock Centering, Comms Badge Inset, Enter Rift & Cutout Symmetry",
      badgeLabel = "HUB ALIGNMENT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Symmetric 5-Bay Bottom Dock Centering & Comms Badge Inset: Balanced top and bottom recessed bay padding across RESONANCE, SQUADRON, SYNDICATES, SUBSPACE COMMS, and PRACTICE / GUIDE so auto-fitted single-line titles and subtitles center cleanly both horizontally and vertically (>= 48dp touch targets) with the Subspace Comms unread badge cleanly inset at top = 6dp, end = 12dp off the seam.",
          "Matched Right-Flank CONVERGENCE & ENTER RIFT Brackets: Unified CONVERGENCE telemetry and ENTER RIFT to matched 142dp x 50dp dimensions with matching inward-angled reticle brackets, symmetric 8dp top/bottom rail clearance, and increased radial separation from the Overwatch ring across 960x540 phone and 8.8-inch tablet layouts.",
          "Symmetric Display-Cutout Header Padding & Full-Bleed Frame: Added symmetric horizontal displayCutout mirroring and 8dp shoulder padding on top-left Pilot Dossier/Shard Store and top-right Helm Systems clusters while keeping the full-perimeter cockpit frame edge-to-edge across all 4 borders.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 378,
      versionTag = "v1.0.378 // BUILD #378",
      releaseDate = "Dec 21, 2026",
      headline = "Pre-Match Countdown Spatial Rift Physics Guard & Deterministic Audit Verification",
      badgeLabel = "COUNTDOWN GUARD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Countdown-Lock Playfield Rift Physics Guard: Paused Gravity, Repulsor, Plasma, Phase, and Unstable Rift physics forces, warping, and damage during the 3.5-second pre-match countdown lock while keeping calm visual swirl rotation active so spawned ships never receive stray velocity before weapons go hot.",
          "Deterministic Countdown & Bounds Regression Coverage: Hardened build301 countdown-lock verification with explicit adjacent Gravity and Repulsor Rift proximity checks and added Build #378 lockstep verification while keeping all Build #377 Rift Hub layout upgrades intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 377,
      versionTag = "v1.0.377 // BUILD #377",
      releaseDate = "Dec 21, 2026",
      headline = "Clean Top Bar, Ship Historic Ratio, Auto-Fit 5-Bay Dock & Overwatch Clearance",
      badgeLabel = "CLEAN TOP BAR",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Streamlined Top Bar & Symmetric Cutout Insets: Removed redundant top-bar RESONANCE and PATCH LOG triggers (keeping Patch Log inside Helm Systems and Resonance in the bottom dock), preserved the single centered RIFT HUB header, and balanced Pilot Dossier, Shard Store, and Helm Systems symmetrically inside safe-cutout insets without cropping the perimeter frame.",
          "Restored Ship Historic Ratio Without Literal K/D Text: Restored the active hull's historic eliminations/losses ratio directly beside the ship combat crest and Resonance readout inside the left-flank ship stack (with zero literal K/D text), while keeping the hull identity and HANGAR left-flanked and RIFT MODES centered above SYNDICATES.",
          "Auto-Fit 5-Bay Dock & Overwatch Clearance: Preserved auto-fit horizontal and vertical centering across all five bottom dock bays with >= 48dp touch targets, clean inset placement for the Subspace Comms unread badge, and unclipped CONVERGENCE Rift Intel and ENTER RIFT clearance.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 376,
      versionTag = "v1.0.376 // BUILD #376",
      releaseDate = "Dec 21, 2026",
      headline = "Center 5-Bay Dock Text, Left-Flank Ship & Hangar, Right-Shifted Overwatch & Centered Rift Modes",
      badgeLabel = "DOCK & STAGE LAYOUT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Centered 5-Bay Dock Typography & Comms Badge Inset: Re-centered all five bottom dock bays (RESONANCE, SQUADRON, SYNDICATES, SUBSPACE COMMS, PRACTICE / GUIDE) horizontally and vertically inside each measured bay with auto-fit single-line text sizing, >= 48dp touch targets, and the Subspace Comms unread badge cleanly inset at top = 6dp, end = 12dp off the seam.",
          "Left-Flank Ship Identity & Hangar Pairing: Moved the active charged ship title/crest and HANGAR button into the open left flank beside the live 3:00 ship visual to eliminate dead left margin while keeping zero overlap and >= 48dp touch targets.",
          "Further Right-Shifted Overwatch Ring & Centered RIFT MODES: Shifted the Overwatch ring further right inside the right half (~32dp past midpoint) with unclipped CONVERGENCE telemetry and ENTER RIFT, and relocated RIFT MODES to bottom-center directly above SYNDICATES with clean vertical clearance from both the ring and bottom dock.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 375,
      versionTag = "v1.0.375 // BUILD #375",
      releaseDate = "Dec 21, 2026",
      headline = "Dynamic 5-Bay Text Fitting, Right-Shifted Overwatch & Full-Bevel Top Bar",
      badgeLabel = "DYNAMIC TEXT FIT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Dynamic 5-Bay Inner Bounds & Auto-Sized Text: Measured each bottom dock bay's real inner bounds inside the perimeter frame bevels via BoxWithConstraints so RESONANCE, SQUADRON, SYNDICATES, SUBSPACE COMMS, and PRACTICE / GUIDE auto-scale title and subtitle typography cleanly up or down, stay horizontally centered and vertically middle-aligned with >= 48dp touch targets, and anchor the Subspace Comms unread badge cleanly inside its inner bay box off the seam.",
          "Right-Shifted Overwatch Ring & Clean Left Stage: Shifted the circular Overwatch ring further right inside the right half (~18dp past midpoint) to open clear breathing room beside the left-stage ship while keeping CONVERGENCE, RIFT MODES, and ENTER RIFT flush-aligned with >= 6dp radial clearance, unclipped in-ring Rift Intel, and zero boxy corner ticks around HANGAR.",
          "Full-Bevel Top Bar Auto-Sizing & Symmetric Safe-Cutout Padding: Distributed PILOT DOSSIER, RESONANCE, SHARD STORE, PATCH LOG, and HELM SYSTEMS evenly inside the upper frame bevels with single-line auto-sized text, safeDrawing horizontal cutout insets, and a single centered RIFT HUB header inside the top recess.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 374,
      versionTag = "v1.0.374 // BUILD #374",
      releaseDate = "Dec 21, 2026",
      headline = "Snap 5-Bay Dock & Comms Badge to Perimeter Frame, Dedupe Top Header",
      badgeLabel = "DOCK & HEADER POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Snapped 5-Bay Bottom Dock Alignment & Comms Badge Inset: Tuned the 5-bay dock side wing insets (3.2%), inter-bay divider spacing (10dp), and vertical centering inside the 2048x1152 perimeter frame recesses, and seated the Subspace Comms unread badge cleanly inside Bay 4 at top = 8dp, end = 12dp well off the upper-right seam with >= 48dp touch targets.",
          "Deduplicated Top Header Plate & Clean HANGAR Action: Omitted any competing top header plate node whenever the full-perimeter frame is active so RIFT HUB renders once inside the top recess with symmetric safe-cutout padding on both top-left and top-right clusters, and removed boxy corner debug ticks from the HANGAR button.",
          "Tightened Right-Flank RIFT MODES & ENTER RIFT Stack: Tightened vertical pairing between RIFT MODES (120dp) and ENTER RIFT (160dp) to 6dp beside the Overwatch ring while keeping clear radial separation and crisp CONVERGENCE Rift Intel legibility across phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 373,
      versionTag = "v1.0.373 // BUILD #373",
      releaseDate = "Dec 21, 2026",
      headline = "Rift Hub Alignment Polish, Comms Badge Clearance & Symmetry Verification",
      badgeLabel = "SYMMETRY POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Subspace Comms Unread Badge & 5-Bay Dock Clearance: Added dedicated top label breathing room inside the Subspace Comms bay whenever the Alignment.TopEnd (6dp top, 10dp end) unread badge is active so all five bottom dock bays stay symmetrically centered inside the cockpit frame with >= 48dp touch targets and zero seam or text crowding.",
          "Symmetric Top-Corner Safe-Cutout & Right-Flank Balance Verification: Verified mirror-symmetric safe-cutout insets across both top-left and top-right header clusters (including Patch Log and Helm Systems >= 48dp touch targets) while keeping the 2048x1152 perimeter frame full-bleed edge-to-edge.",
          "Locked Right-Flank & Viewport Symmetry Regression Suite: Expanded phone (960x540) and 8.8-inch tablet Robolectric smoke tests to assert exact top/bottom vertical symmetry between CONVERGENCE and ENTER RIFT, 10dp RIFT MODES spacing, balanced left/right bottom dock bay framing, and unclipped in-ring Rift Intel.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 372,
      versionTag = "v1.0.372 // BUILD #372",
      releaseDate = "Dec 21, 2026",
      headline = "Rift Hub Alignment, Comms Badge Inset, Corner Padding & Right-Flank Balance",
      badgeLabel = "HUB ALIGNMENT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Subspace Comms Unread Badge Inset & 5-Bay Dock Alignment: Seated the Subspace Comms unread badge cleanly inside its bay at Alignment.TopEnd (6dp top, 10dp end) well clear of the top and right bay seams, while keeping all five bottom dock bays centered inside the cockpit frame with >= 48dp touch targets.",
          "Symmetric Safe-Cutout Corner Padding on Top Header Clusters: Added matching symmetric safe-cutout horizontal shoulder padding to both top-left (Callsign, Resonance, Shard Store) and top-right (Patch Log, Helm Systems) header clusters while preserving full-bleed edge-to-edge rendering of the perimeter frame.",
          "Balanced Right-Flank RIFT MODES, ENTER RIFT & CONVERGENCE Spacing: Harmonized top/bottom margins (8dp), right-rail alignment (6dp), and 10dp vertical spacing between RIFT MODES and ENTER RIFT beside the Overwatch ring with generous radial clearance and unclipped CONVERGENCE telemetry and in-ring Rift Intel across phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 371,
      versionTag = "v1.0.371 // BUILD #371",
      releaseDate = "Dec 21, 2026",
      headline = "Landscape 16:9 Rift Hub Perimeter Frame Across Phones & Tablets",
      badgeLabel = "PERIMETER FRAME",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Live 16:9 Perimeter Frame Active Across Phones & Tablets: Wired the landscape 2048x1152 bg_hub_cockpit_perimeter_frame_3d cockpit frame at full resolution (inSampleSize=1) full-bleed across all four edges above the live space backdrop and below safe-inset interactive controls, with automatic Low Graphics procedural fallback.",
          "Multi-Aspect Top Bar & 5-Bay Bottom Dock Alignment: Tuned top header horizontal framing, twin-stage body side clearance, and 5-bay bottom dock side rails and inter-bay strut spacing so all five transparent >= 48dp touch targets and the inset Subspace Comms unread badge sit cleanly inside the frame recesses across 960x540 phones, curved-corner cutouts, and 8.8-inch tablets while bypassing standalone top plate and bottom strip artwork.",
          "Verified Perimeter Decode & Viewport Regression Coverage: Hardened perimeter cache status tracking across High/Low Graphics toggles and added strict Robolectric assertions verifying DECODED_VALID_PERIMETER_FRAME (2048x1152, sample=1), 5 bottom bays, CONVERGENCE Rift Intel ring clearance, ENTER RIFT, and RIFT MODES across phone and tablet viewports.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 370,
      versionTag = "v1.0.370 // BUILD #370",
      releaseDate = "Dec 21, 2026",
      headline = "Perimeter Frame Safe Decode, Legacy Chrome Bypass & Tighter Rift Intel Padding",
      badgeLabel = "HUB FRAME FIX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Safe Bounds/SampleSize Perimeter Frame Decode & Diagnostics: Hardened bg_hub_cockpit_perimeter_frame_3d decoding with two-pass inJustDecodeBounds and power-of-two inSampleSize downsampling (capped <= 2048px, ARGB_8888) plus landscape transparent-center validation and explicit diagnostic status logging so oversized assets never hit texture limits and opaque/portrait assets fall back cleanly without covering the space backdrop.",
          "Full Legacy Chrome Bypass & Transparent Bottom Bays: Ensured that whenever a valid perimeter frame bitmap is active in High Graphics, standalone top plate, standalone bottom panel, dividers, and procedural button fills/borders/glows are completely bypassed so all five bottom bays act as clean transparent >= 48dp touch targets with centered labels and the Subspace Comms unread badge cleanly inset at TopEnd (4dp/6dp).",
          "Wider In-Ring Convergence Rift Intel Padding: Tightened the circular Rift Intel overlay diameter and expanded its horizontal and vertical inner padding so the mode title, objective, pilot count, Rift K/D, and ship Resonance rows stay cleanly clear of the circular Overwatch bezel across phone and tablet viewports.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 369,
      versionTag = "v1.0.369 // BUILD #369",
      releaseDate = "Dec 21, 2026",
      headline = "Rifts, Explosions & Warp-In VFX Polish (Zero-GC & Seizure-Safe)",
      badgeLabel = "VFX POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Calm 3-Stage Radial Playfield Rifts & Dark Contrast Under-Rim: Refined both the API 33+ AGSL volumetric Rift shader and the API 24-32 feathered Canvas fallback in lockstep with a monotonic elapsedRealtimeNanos clock, layering a tight inner abyssal vortex, luminous inner collar, smooth mid-band swirl, soft outer falloff rim, and dark #02040A contrast under-rim so ships, projectiles, and objectives stay crisp over nebula backdrops.",
          "Readable 3-Beat Explosions & Clutter-Free Ember Tails: Upgraded live detonations with zero-allocation pre-allocated paints to pair a brief radius-capped centered core bloom, one expanding Hermite-tapered shockwave ring over a dark contrast under-rim, and short velocity-aligned spark/ember streaks with zero full-screen whiteout or rapid strobing.",
          "Anchored Space-Time Ripple Rings & Clean Low Graphics Fallback: Added calm outward space-time ripple rings across warp-in signatures, paired Phase Rift links (including Fracture NW/SE portals), and Emergence Shield drop-ins, while gating heavy AGSL/lightning/multi-ring passes cleanly in Low Graphics with zero per-frame allocations.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 368,
      versionTag = "v1.0.368 // BUILD #368",
      releaseDate = "Dec 21, 2026",
      headline = "Perimeter Frame Visibility, Right-Flank Control Alignment & Dock Scoop Polish",
      badgeLabel = "PERIMETER & DOCK POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Full-Perimeter Canopy Frame Visibility: Elevated the full-bleed Hub perimeter frame layer strictly above the space backdrop and below interactive controls outside safe-area insets, and strengthened the 4-sided machined-armor fallback rails and corner gussets so all four edges read unmistakably while remaining ready for a transparent-center landscape perimeter frame.",
          "Symmetrically Aligned Right-Flank Controls & Crisp In-Ring Intel: Matched the right-flank rail and widths of CONVERGENCE and ENTER RIFT while pairing RIFT MODES cleanly above ENTER RIFT with generous radial clearance from the Overwatch ring, preserving tappable in-ring Rift Intel with larger unclipped rows.",
          "Refined 5-Bay Dock Scoops & Larger Hub Captions: Deepened the subtle concave top-edge scoops between bottom dock bays, kept the Subspace Comms unread badge cleanly inset at the upper-right interior, and stepped up the smallest Hub telemetry and subtitle labels across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 367,
      versionTag = "v1.0.367 // BUILD #367",
      releaseDate = "Dec 21, 2026",
      headline = "Full-Height Overwatch Ring, Right-Docked Controls, Perimeter Frame & Upper-Right Comms Badge",
      badgeLabel = "FULL-HEIGHT OVERWATCH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Expanded Full-Height Overwatch Ring & Right-Docked Controls: Moved the live timer, Resonance, and pilot-count telemetry row plus tappable CONVERGENCE header and ENTER RIFT / RIFT MODES buttons to the right flank of the right half, allowing the circular Overwatch aperture to expand across the available vertical span without crossing the center screen midpoint or colliding with controls.",
          "Tightened In-Ring Rift Intel Overlay: Refined spacing and circular safe margins inside the enlarged Overwatch ring so LIVE PILOTS, RIFT K/D, ship Resonance, and the concise mode objective remain crisp and unclipped when tapping CONVERGENCE.",
          "Full-Perimeter Frame Draw Order & Upper-Right Comms Badge: Kept the full-bleed perimeter cockpit frame layered above the space backdrop and below interactive chrome (suppressing legacy top/bottom strips when a valid landscape perimeter asset is active while maintaining a 4-sided machined-armor fallback) and seated the Subspace Comms unread badge cleanly inside the upper-right interior of its bay.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 366,
      versionTag = "v1.0.366 // BUILD #366",
      releaseDate = "Dec 20, 2026",
      headline = "Full-Bleed Perimeter Hub Frame, Inset Comms Badge & High-Contrast Hub Typography",
      badgeLabel = "FULL-BLEED FRAME & TYPE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Full-Bleed Perimeter Cockpit Frame Draw Order: Hoisted the Rift Hub perimeter frame overlay to the full-bleed root viewport outside safe-area insets so bg_hub_cockpit_perimeter_frame_3d (and the upgraded machined-armor canopy fallback when Low Graphics is active or the asset is unavailable) spans edge-to-edge behind live Compose chrome without thin-margin clipping or central viewport occlusion.",
          "Cleanly Inset Subspace Comms Badge: Repositioned the Subspace Comms unread count pill downward and inward inside the bay bounds so it stays well clear of the upper dock seam and labels while preserving 48dp+ touch targets across all five bottom dock bays.",
          "Readable Hub Typography & Overwatch Clearance: Stepped up the smallest Hub captions, top-bar status lines, telemetry counters, in-ring Rift Intel labels, and bottom dock subtitles with single-line ellipsis protection across 960x540 phone and 8.8-inch tablet layouts while preserving CONVERGENCE breathing room, ENTER RIFT ring clearance, and the bottom-right RIFT modes trigger.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 365,
      versionTag = "v1.0.365 // BUILD #365",
      releaseDate = "Dec 20, 2026",
      headline = "Full-Perimeter Rift Hub Frame, Edge-to-Edge Dock Scoops & Scaled Hub Typography",
      badgeLabel = "PERIMETER FRAME & DOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Full-Perimeter Rift Hub Cockpit Frame: Wired bg_hub_cockpit_perimeter_frame_3d edge-to-edge around the Rift Hub with cached aspect/alpha validation and a continuous machined-armor Low Graphics and fallback perimeter housing so the top header bay, side canopy rails, and bottom 5-bay dock unite seamlessly without detached ends.",
          "Wider Edge-to-Edge 5-Bay Dock with Top-Edge Scoops: Expanded the continuous bottom cockpit dock edge-to-edge with subtle concave top-edge scoops between bays (zero whole-button cutouts), wider bay capacity for larger labels, an inset Subspace Comms unread pill, and 48dp+ touch targets.",
          "Enhanced Overwatch Clearance, Rift Intel & High-Contrast Hub Typography: Widened horizontal and vertical breathing room around CONVERGENCE (preserving tap-to-toggle in-ring Rift Intel) and ENTER RIFT plus the bottom-right RIFT modes trigger, while scaling up the smallest Hub captions, telemetry counts, and dock labels across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 364,
      versionTag = "v1.0.364 // BUILD #364",
      releaseDate = "Dec 20, 2026",
      headline = "Bottom Dock Top-Edge Scoops, Overwatch Ring Clearance & Scaled Hub Typography",
      badgeLabel = "DOCK SCOOPS & CLEARANCE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Unified 5-Bay Cockpit Dock with Top-Edge Scoops: Restored the bottom utility dock as one continuous cockpit bar with subtle concave top-edge scoops and hairline seams between bays instead of cut-out boxes, keeping full-height 48dp+ touch targets and the inset unread comms pill.",
          "Generous CONVERGENCE & ENTER RIFT Ring Clearance: Separated the CONVERGENCE telemetry header above the Overwatch bezel with wider horizontal and vertical breathing room and pushed ENTER RIFT and its inward-angled brackets completely clear of the bottom ring arc while keeping the RIFT modes trigger aligned bottom-right.",
          "Scaled High-Contrast Hub Typography: Increased font sizes across top-bar pods, RIFT HUB header status, Overwatch telemetry, in-ring Rift Intel cards, bottom dock titles and subtitles, and call-to-action buttons with single-line ellipsis safety across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 363,
      versionTag = "v1.0.363 // BUILD #363",
      releaseDate = "Dec 20, 2026",
      headline = "Rift Hub Lockstep Polish: Flipped Dock Scoops, Bay Notches, Ring Math & In-Ring Rift Intel",
      badgeLabel = "HUB DOCK & INTEL",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Bottom 5-Bay Cockpit Dock Overhaul: Flipped the bottom dock side scoops upward toward the outer tip edge, purged outer neon and pastel glow halos across all five bays, and added stepped dark-metal cutouts and dividers between Resonance, Squadron, Syndicates, Subspace Comms, and Practice / Guide with inset unread badge and unclipped 48dp+ touch targets.",
          "Clean Top Header Plate & Crest Badges: Removed raw account lifetime K/D and per-ship K/D numbers while keeping the Rift Shard, account crest, ship crest, and Helm Systems pilot helmet badges rendered at FilterQuality.High, and doubled the centered RIFT HUB header plate scale with live dynamic v1.0.363 Compose text.",
          "Overwatch Ring Math, In-Ring Rift Intel & Controls: Replaced LIVE SECTOR with live match timer, Resonance, and pilot count directly above CONVERGENCE, enlarged the right-half Overwatch ring into the reclaimed bottom space, angled ENTER RIFT top corners inward away from the ring, added the experimental RIFT selector trigger bottom-right, matched HANGAR label scale to the ship title, and wired CONVERGENCE tap to toggle the in-ring Rift Intel overlay.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 362,
      versionTag = "v1.0.362 // BUILD #362",
      releaseDate = "Dec 20, 2026",
      headline = "New Rift Hub 3D Badges, Pilot Helmet Icon & 5-Bay Cockpit Bottom Dock Frame",
      badgeLabel = "HUB BADGES & 5-BAY DOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Armored 3D Hub Badges & Pilot Helmet: Wired the bright armored Rift Shard icon into Shard Store, the crossed-blades account crest beside the top-bar account K/D ratio (removing raw K/D text), the double-chevron hull crest beside per-ship lifetime K/D beneath the ship name (removing raw K/D text), and the pilot helmet badge into Helm Systems with automatic Low Graphics procedural fallbacks.",
          "Full-Width 5-Bay Cockpit Bottom Dock Frame: Wired the machined 5-bay armored cockpit panel behind Resonance, Squadron, Syndicates, Subspace Comms, and Practice / Guide with each wider-than-tall clickable bay aligned cleanly inside its recessed dark glass window, centered live Compose labels, an inset unread comms badge, and seamless procedural fallback in Low Graphics mode.",
          "Viewport & Build #362 Verification: Verified all 5 bottom dock bays, top-bar badges, left-stage hull preview, and right-stage Overwatch ring stay unclipped, non-overlapping, and >= 48dp across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 361,
      versionTag = "v1.0.361 // BUILD #361",
      releaseDate = "Dec 20, 2026",
      headline = "Rift Hub Left-Stage Symmetry, Top Account Telemetry & Clean Hull Labels",
      badgeLabel = "LEFT-STAGE SYMMETRY",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Top Bar Live Account Resonance & K/D: Added a compact interactive telemetry pod between Pilot Dossier and Shard Store displaying live total Resonance (with Resonance crest icon) and account-wide K/D while maintaining 48dp+ touch targets, safe cutout padding, and zero overlap with the centered RIFT HUB plate.",
          "Clean Left-Stage Hull Telemetry & Hangar CTA: Removed the redundant HANGAR DECK - CHARGED eyebrow and EDIT SHIP - CUSTOMIZE copy on the left stage, placing active ship Resonance and lifetime ship K/D directly beneath the ship name above the 3:00 hull preview and streamlining the bottom trigger to HANGAR.",
          "Equalized Twin-Stage Vertical Clearance & Build #361 Verification: Matched the vertical spacing from the top header to the ship-name block with the spacing from the bottom Hangar trigger to the bottom dock, verified unclipped and non-overlapping across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 360,
      versionTag = "v1.0.360 // BUILD #360",
      releaseDate = "Dec 20, 2026",
      headline = "Rift Hub Twin-Stage Centering, Taller Cutout Dock, Ring Scaling & Top Plate Polish",
      badgeLabel = "HUB STAGE POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True 50/50 Twin-Stage Centering & Expanded Overwatch Ring: Split the Rift Hub stage evenly at the horizontal midpoint so the 3:00 Charged Ship centers cleanly inside the left half and the upscaled Overwatch ring centers inside the right half with CONVERGENCE seated in the top ring opening, ENTER RIFT seated in the bottom scoop, the redundant ACTIVE RIFTS line removed, and compact timer/Resonance/pilot telemetry placed directly beneath ENTER RIFT.",
          "Enlarged Text-Free Top RIFT HUB Plate & Live Version Text: Scaled up the top-center RIFT HUB armored plate housing to balance both top corner clusters cleanly with live Compose RIFT HUB and dynamic SYNCED/OFFLINE v1.0.360 text centered inside the beveled glass window.",
          "Taller Chamfered Cutout Bottom Dock & Unclipped Labels: Raised the 5-button bottom cockpit dock height with sculpted chamfered cutout slots (removing boxy rectangular backing slabs), generous padding, unclipped centered labels across all five bays, and an inset unread badge inside SUBSPACE COMMS.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 359,
      versionTag = "v1.0.359 // BUILD #359",
      releaseDate = "Dec 20, 2026",
      headline = "Live Compose Rift Hub Header Text & Text-Free Armored Plate",
      badgeLabel = "LIVE HEADER TEXT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Text-Free Top Armored Header Housing: Replaced reliance on baked-in raster text inside the top-center RIFT HUB plate with a 100%-opaque chamfered recessed glass center mask framed by the machined outer titanium wings, paired with a matching text-free procedural armored housing in Low Graphics mode.",
          "Live Dynamic Compose Version & Sync Text: Centered live Compose RIFT HUB, SYNCED/OFFLINE status, and dynamic v1.0.359 version overlays directly inside the recessed glass aperture so every future build updates automatically without re-exporting art.",
          "Preserved Layout Clearance & Build #359 Verification: Kept the 48dp+ nexus_scoop_window_identifier touch target and non-overlapping clearance above the Live Sector header and Overwatch ring verified across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 358,
      versionTag = "v1.0.358 // BUILD #358",
      releaseDate = "Dec 20, 2026",
      headline = "Nightshoal Visual Polish: Calm Backdrop, Zero-GC Shaders & Loading Tip Cohesion",
      badgeLabel = "NIGHTSHOAL POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Calm Backdrop & Unified Brightness Control: Kept procedural mid-ground dust and asteroid clutter disabled over the authored deep nebula while preserving moving distant stars, dialed back secondary contrast haze glare so ships and ordnance pop cleanly, and wired Helm Background Brightness across Standard Rifts, Fracture, and Rift Ignition.",
          "Lightweight Zero-GC Shader Discipline: Replaced the remaining wall-clock fallback with monotonic elapsedRealtimeNanos() timing, removed per-frame ship list allocation, and calmed Storm Wall, Rift Station Sanctuary, and Stasis Dome AGSL vein frequencies for smooth, non-strobing energy gradients.",
          "Cohesive Rift Transition Tip Strip & Build #358 Verification: Added a non-blocking atmospheric sector-transition progress strip with live percentage readout and concise single-line canonical RIFT tactical tips, verified with Build #358 lockstep regression tests.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 357,
      versionTag = "v1.0.357 // BUILD #357",
      releaseDate = "Dec 20, 2026",
      headline = "Rift Hub Top Header Plate & 5-Bay Cockpit Bottom Panel",
      badgeLabel = "HUB CHROME PLATES",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Top-Center RIFT HUB Header Plate: Wired the machined 3D metallic top header plate behind the universal RIFT HUB return button with clean FillBounds framing, a recessed glass backing for live build/sync status, and automatic fallback to the procedural header frame in Low Graphics mode.",
          "5-Bay Cockpit Bottom Dock Panel: Wired the 5-bay machined metallic cockpit bottom panel behind Resonance, Squadron, Syndicates, Subspace Comms, and Practice / Guide with centered single-line typography, unread comms badge support, full 48dp+ touch targets, and clean Low Graphics fallback.",
          "Preserved Twin-Stage Balance & Build #357 Verification: Kept the 3:00 left-stage Charged Ship, enlarged right-stage Overwatch window, raised Live Sector header, and safe corner insets verified unclipped and non-overlapping across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 356,
      versionTag = "v1.0.356 // BUILD #356",
      releaseDate = "Dec 20, 2026",
      headline = "Maximized Overwatch Ring & Tight Vertical Fit on Rift Hub",
      badgeLabel = "OVERWATCH FIT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Tight Upper Live Sector Label Fit: Shifted the Live Sector Feed / mode label right underneath the top RIFT HUB header with a top-anchored reticle plate inside its full 48dp+ touch target, eliminating excess vertical dead air above the Overwatch portal.",
          "Maximized Circular Overwatch Window: Reclaimed vertical inter-band margins across the Rift Hub and widened the right stage to enlarge the circular Overwatch window cleanly between the upper sector label and the lower ENTER RIFT and pilot-count row with zero overlap against the 5-button bottom dock.",
          "Preserved 3:00 Ship Stage, Safe Insets & Build #356 Verification: Kept the 3:00 left-stage Charged Ship, displayCutout-safe corner header insets, 48dp+ touch targets, and all navigation controls verified unclipped and non-overlapping across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 355,
      versionTag = "v1.0.355 // BUILD #355",
      releaseDate = "Dec 20, 2026",
      headline = "Centered Bottom Dock Text, Raised Overwatch Header & Safe-Inset Corners",
      badgeLabel = "CENTERED HUB DOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Centered 5-Button Bottom Dock Typography: Centered title and subtitle labels inside Resonance, Squadron, Syndicates, Subspace Comms, and Practice / Guide with balanced alignment, single-line ellipsis safety, and full 48dp+ touch targets.",
          "Raised Live Sector Label Above Overwatch Ring: Moved the Live Sector Feed / mode label into a dedicated non-overlapping row cleanly above the circular Overwatch portal with breathing room beneath the top-center RIFT HUB button.",
          "Safe-Cutout Corner Header Insets & Build #355 Verification: Pulled the top-left Pilot Dossier / Shard Store and top-right Patch Log / Helm Systems clusters slightly inward with displayCutout-aware horizontal padding without shrinking the 960x540 stage, verified across phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 354,
      versionTag = "v1.0.354 // BUILD #354",
      releaseDate = "Dec 20, 2026",
      headline = "3:00 Roster Ship Heading, Expanded Overwatch Window & Bold Lower-Rim CTA",
      badgeLabel = "3:00 ROSTER HUB",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Consistent 3:00 Ship Heading Across All 8 Hulls: Added per-hull 3:00 heading resolution on the Rift Hub left stage so Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame all orient horizontally along +X without clipping stage bounds or overlapping HANGAR DECK or EDIT SHIP.",
          "Expanded Right-Stage Overwatch Window & Bold Lower-Rim ENTER RIFT Trigger: Shifted twin-stage balance to 0.42/0.58 and tightened vertical margins to enlarge the circular Overwatch portal cleanly below the top-center RIFT HUB button while anchoring a bolder ENTER RIFT trigger tightly beneath the lower rim with zero text overlap.",
          "Preserved 5-Button Dock & Build #354 Verification: Kept the 5-button bottom dock (Resonance, Squadron, Syndicates, Subspace Comms, Practice / Guide) and all 48dp+ touch targets verified unclipped and non-overlapping across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 353,
      versionTag = "v1.0.353 // BUILD #353",
      releaseDate = "Dec 20, 2026",
      headline = "Raised Overwatch Ring Clear of Bottom Text & 3:00 Ship Orientation",
      badgeLabel = "3:00 HUB HEADING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Raised Circular Overwatch Ring Above Bottom Controls: Shifted the right-stage Overwatch portal upward into the open upper space and placed the live timer telemetry and ENTER RIFT trigger in a dedicated non-overlapping row cleanly beneath the ring.",
          "3:00 Charged Ship Orientation on Rift Hub: Oriented the left-stage active Charged Ship preview horizontally with its nose pointing cleanly toward 3:00 (0 radians / +X) across all 8 hulls without clipping or overlapping HANGAR DECK or EDIT SHIP.",
          "Aligned Twin-Stage Baseline & Build #353 Verification: Aligned EDIT SHIP and ENTER RIFT along one clean horizontal baseline above the 5-button bottom dock and verified zero overlap or clipping at 960x540 phone and 8.8-inch tablet sizes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 352,
      versionTag = "v1.0.352 // BUILD #352",
      releaseDate = "Dec 20, 2026",
      headline = "Enlarged Rift Hub Overwatch Window & Tightened Twin-Stage Balance",
      badgeLabel = "OVERWATCH BALANCE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Enlarged Circular Overwatch Portal: Expanded the right-stage weight and Overwatch window diameter so the live arena portal fills noticeably more vertical and horizontal space while keeping clean clearance below the top-center RIFT HUB return button and above the 5-button bottom dock.",
          "Refined 4:30 Ship Framing & Lower-Rim ENTER RIFT Anchor: Shifted the left-stage 4:30 Charged Ship slightly inward toward the center split without crossing the center lane or overlapping HANGAR DECK or EDIT SHIP, and anchored the ENTER RIFT trigger cleanly to the enlarged ring's lower rim.",
          "Preserved Hub Controls & Build #352 Verification: Kept all navigation testTags, 48dp+ touch targets, live calm swirling core, multi-tone armor skins, and zero per-frame allocations verified unclipped and non-overlapping across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 351,
      versionTag = "v1.0.351 // BUILD #351",
      releaseDate = "Dec 20, 2026",
      headline = "Rift Hub Left-Stage Charged Ship Oriented to 4:30 Clock Heading",
      badgeLabel = "4:30 HUB HEADING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "4:30 Hero Hull Orientation on Rift Hub: Rotated the active Charged Ship showcase on the left stage so its nose aims cleanly toward 4:30 on a clock face (45 degrees downward-right from 3 o'clock / 135 degrees clockwise from 12 o'clock) across all 8 hulls without clipping or overlapping HANGAR DECK or EDIT SHIP.",
          "Live Core, Armor Skins & Zero Per-Frame Allocations: Preserved the live calm swirling Rift Core, multi-tone armor skin rendering, smooth high-quality bitmap filtering, Low Graphics procedural fallback, and zero per-frame Canvas allocations.",
          "Preserved 5-Button Dock & Build #351 Verification: Kept the 5-button bottom Hub dock, universal top-center RIFT HUB return button, right-stage Overwatch portal with ENTER RIFT, and verified unclipped non-overlapping layout at 960x540 phone and 8.8-inch tablet sizes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 350,
      versionTag = "v1.0.350 // BUILD #350",
      releaseDate = "Dec 20, 2026",
      headline = "Bottom 5-Button Rift Hub Dock, Cleaner Left Ship Stage & Overwatch Rim CTA",
      badgeLabel = "5-BUTTON DOCK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Single Horizontal 5-Button Bottom Dock: Replaced the 2x3 left-side card grid with a dedicated 5-button bottom Hub dock (Resonance, Squadron, Syndicates, Subspace Comms with compact unread badge, and Practice / Guide), each at 48dp+ touch height with single-line labels and ellipsis safety.",
          "Cleaner Left Charged Ship Stage & Subtle Top Metadata: Upscaled the active Charged Ship preview in open space with a concise HANGAR DECK header and EDIT SHIP / CUSTOMIZE action (zero stacked multi-line stat clutter), while moving sync and Patch Log metadata into subtle top-header status so the 5 dock buttons own the bottom edge.",
          "Anchored Overwatch Rim CTA & Build #350 Verification: Preserved the top-center universal RIFT HUB return button, top-left Pilot Dossier and Shard Store, top-right Helm Systems, and lower-rim ENTER RIFT CTA on the always-open circular Overwatch portal, verified unclipped and non-overlapping at 960x540 phone and 8.8-inch tablet sizes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 349,
      versionTag = "v1.0.349 // BUILD #349",
      releaseDate = "Dec 20, 2026",
      headline = "Upscaled Active Charged Ship Showcase on Rift Hub & Clean Open-Space Left Stage",
      badgeLabel = "OPEN SHIP STAGE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Clean Open-Space Left Stage: Removed the extra Hangar launch pad platform and boxed card backdrop above the quick-open bay cards on the main Rift Hub so the active Charged Ship floats cleanly over deep space.",
          "Upscaled Live Charged Ship Preview: Scaled up the active Charged Ship showcase with smooth high-quality bitmap filtering, live calm swirling core animation, multi-tone armor skin rendering, and zero per-frame allocations while keeping zero clipping or overlap with the 2x3 quick-open bay rows.",
          "Preserved Command Bridge & Build #349 Lockstep: Kept the top-center universal RIFT HUB return button, right-stage always-open circular Overwatch portal with ENTER RIFT, bottom utility dock, and verified zero clipping or overlap across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 348,
      versionTag = "v1.0.348 // BUILD #348",
      releaseDate = "Dec 20, 2026",
      headline = "Twin-Stage Rift Hub Redesign, Left Info/Nav Drawer & Universal RIFT HUB Header Button",
      badgeLabel = "TWIN-STAGE HUB",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Universal RIFT HUB Return Header: Replaced the top-center OVERWATCH label with a universal RIFT HUB return button (48dp+ touch height) that anchors the top command bridge and returns pilots smoothly to the main Hub from any sub-bay.",
          "Variation 2 Twin-Stage Command Bridge: Rebuilt the Rift Hub around a balanced twin-stage deck with Pilot Dossier and Shard Store on the top-left, Helm Systems with a precision gear glyph on the top-right, a Left Stage pairing the Live Charged Ship showcase (with calm swirling core) above a compact 2x3 quick-open drawer for Hangar Deck, Resonance, Squadron, Syndicates, Subspace Comms, and Practice / Guide, and a Right Stage featuring the always-open circular Overwatch portal with live telemetry and an anchored bottom-rim ENTER RIFT button.",
          "Unified Bottom Utility Dock & Viewport Verification: Consolidated hub status telemetry, Conduit Rank, online counts, and Patch Log access into one evenly spaced bottom utility dock with zero loose floating edge labels, and verified zero clipping or overlap across 960x540 phone and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 347,
      versionTag = "v1.0.347 // BUILD #347",
      releaseDate = "Dec 19, 2026",
      headline = "Lower Default Nebula Brightness, Helm Brightness Slider & Dark Shot Halos",
      badgeLabel = "DIMMED NEBULA",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Persisted Background Brightness Slider in Helm Systems: Added a saved BACKGROUND BRIGHTNESS slider (25% to 100%, default 62%) inside Helm Systems Display & Graphics backed by background_brightness in device preferences with full 48dp touch height, immediate live preview, and clean default reset.",
          "Calibrated Nebula Dimming & Center Contrast Pass: Wired the authored deep nebula backdrop opacity directly to Background Brightness with a subtle edge-faded dark center-weighted contrast pass so bright dust bands never wash out ships or projectiles while keeping moving multi-plane stars and Low Graphics procedural fallback intact.",
          "Zero-Allocation Dark Shot Under-Halos & Build #347 Lockstep: Added pre-allocated dark under-halos behind primary bolts, station fire, warheads, mines, missiles, chakrams, and swarm drones for crisp separation over bright space clouds with zero per-frame allocations inside onDraw, and locked Build #347 while preserving BUILD #1 through BUILD #347.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 346,
      versionTag = "v1.0.346 // BUILD #346",
      releaseDate = "Dec 19, 2026",
      headline = "Lifted Background Haze Veil Over Authored Nebula, Moving Stars & Lockstep Build",
      badgeLabel = "CLEAR NEBULA",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Lifted Milky Haze Veil & Desaturated Wash: Removed the full-screen dark distance-haze rectangle and heavy desaturation color filter sitting over the authored deep nebula backdrop so the cosmic artwork reads clearly and naturally with deep blacks and zero smoky film.",
          "Preserved Moving Multi-Plane Stars & Procedural Fallback: Kept the 3-plane parallax pinpoint starfield gliding smoothly over the nebula for depth while preserving the full procedural deep-space gradient, celestial bodies, volumetric nebula stamps, and mid-ground depth layers whenever Low Graphics is enabled or optional art is absent.",
          "Zero-Allocation Clarity & Build #346 Lockstep: Kept all 8 ships, multi-tone armor skins, swirling Rift Cores, Target Assist, and non-strobing effects sharp with zero per-frame allocations inside onDraw, and locked Build #346 while preserving BUILD #1 through BUILD #346.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 345,
      versionTag = "v1.0.345 // BUILD #345",
      releaseDate = "Dec 19, 2026",
      headline = "Stripped Mid-Ground Procedural Patches Over Seamless Nebula & Lockstep Build",
      badgeLabel = "CLEAN NEBULA",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Clean Open Space Over Authored Nebula: Skipped the procedural mid-ground dust ovals, rotating 7-sided asteroid polygon patches, and background celestial stamps whenever the seamless authored deep nebula backdrop is active in High Graphics mode, leaving pure, patch-free space beneath the multi-plane pinpoint starfield.",
          "Preserved Full Procedural Fallback & Low Graphics Mode: Kept the deep-space gradient, multi-plane stars, and complete procedural nebula, celestial, dust, and deep-asteroid fallback active whenever optional background art is absent, and ensured Low Graphics mode always falls back cleanly to lightweight procedural space.",
          "Build #345 Lockstep & Governance Parity: Kept the mid-ground asteroid bitmap permanently bypassed, preserved all 8 ships' multi-layer sprites, multi-tone armor skinning, swirling Rift Cores, Target Assist, and non-strobing Burn brightening, and added Build #345 unit tests preserving BUILD #1 through BUILD #345.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 344,
      versionTag = "v1.0.344 // BUILD #344",
      releaseDate = "Dec 19, 2026",
      headline = "Aspect-Preserved Elliptical Nebula Backdrop, Contrast Tuning & Governance Lockstep",
      badgeLabel = "NEBULA ASPECT FIX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Native Widescreen Aspect Preservation & Elliptical Edge Feathering: Updated bg_arena_parallax_deep_3d decoding to preserve its native widescreen aspect ratio (up to 1280px) instead of squashing to a square, paired with a one-time aspect-matched elliptical radial edge feather so all four borders melt invisibly into deep space with zero seams.",
          "Low-Luminance Foreground Contrast Calibration: Tuned the deep nebula backdrop opacity, saturation, and calm dark distance-haze veil so the central galactic glow stays atmospheric while keeping all 8 ships, Rift Cores, Target Assist lead reticles, and warp-in ripples sharp and seizure-safe.",
          "Bypassed Tiled Asteroid Layer & Build #344 Lockstep: Kept the tiled mid-ground asteroid bitmap permanently bypassed so procedural dust drifts and rotating deep-space asteroid silhouettes stay seam-free, preserved clean Low Graphics procedural fallback, and locked Build #344 while preserving BUILD #1 through BUILD #344.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 343,
      versionTag = "v1.0.343 // BUILD #343",
      releaseDate = "Dec 19, 2026",
      headline = "Seamless Nebula Backdrop Fix, Removed Tiled Asteroid Seams & Governance Lockstep",
      badgeLabel = "SEAMLESS NEBULA",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Seamless Edge-Feathered Nebula Backdrop: Replaced grid-tiled deep background drawing with a single oversized, pre-feathered, low-luminance deep-space nebula backdrop with gentle bounded camera parallax so zero quadrant seams or rectangular borders appear across any screen aspect ratio while keeping ships, Rift Cores, and warp-in ripples crisp.",
          "Removed Tiled Mid-Ground Asteroid Seams: Bypassed the tiled mid-ground asteroid bitmap pass so cross-seamed asteroid blocks never appear on the playfield, allowing the seamless procedural cosmic dust drifts and rotating deep-space asteroid silhouettes to render cleanly beneath combat.",
          "Safe Procedural Fallback & Build #343 Lockstep: Preserved clean fallback to the procedural deep-space gradient, multi-plane starfield, and volumetric nebula stamps whenever optional art is absent or Low Graphics is active, updated background art regression tests, and locked Build #343 while preserving BUILD #1 through BUILD #343.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 342,
      versionTag = "v1.0.342 // BUILD #342",
      releaseDate = "Dec 19, 2026",
      headline = "Dynamic Background Art Resource Verification & CI Lockstep",
      badgeLabel = "BG ART CI FIX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Dynamic Authored Background Art Check: Updated the Build #340 background art unit test to check whether bg_arena_parallax_deep_3d and bg_arena_asteroids_mid_3d exist in app resources, verifying valid cached non-recycled bitmaps when present and safe null procedural fallback when absent.",
          "Preserved Low Graphics Bypass & Caching: Kept repeated-call caching assertions and confirmed both authored parallax background lookups return null whenever Low Graphics mode is enabled.",
          "Build #342 Version Lockstep & Parity Preservation: Added Build #342 lockstep tests preserving BUILD #1 through BUILD #342 while keeping the 8-ship roster, Quasar hull centering and scale, Build #339 warp ripples, Build #340 parallax background art, and Build #341 persisted Target Assist toggle intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 341,
      versionTag = "v1.0.341 // BUILD #341",
      releaseDate = "Dec 19, 2026",
      headline = "Toggleable Target Assist Lead-Intercept Reticle & Persisted Setting",
      badgeLabel = "TARGET ASSIST",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Persisted Target Assist Toggle in Helm Systems: Added a saved ON/OFF TARGET ASSIST switch under Helm Systems (Controls/Display) backed by target_assist_enabled in device preferences, defaulting to ON, resetting cleanly with defaults, and featuring a full 48dp touch target.",
          "Velocity-Aware Lead-Intercept Reticle: When Target Assist is ON during live combat, the arena selects the single best active hostile in your forward aim cone (or active missile lock) while skipping cloaked ships and targets inside Rift Station Sanctuary. It solves quadratic intercept time with safe zero-speed and warping clamps to draw a calm, non-strobing lead reticle ring, bracket ticks, and faint hull connector line, plus a steady gold lock-confirmed outer ring when seeking ordnance is active.",
          "Zero Garbage Collection & Complete Bypass When Off: Built all intercept math and reticle drawing with pre-allocated Paint, RectF, and scalar state (zero per-frame allocations inside onDraw). Toggling Target Assist OFF skips both math and rendering immediately, with Build #341 unit tests verifying toggle persistence, reset behavior, and safe intercept math.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 340,
      versionTag = "v1.0.340 // BUILD #340",
      releaseDate = "Dec 19, 2026",
      headline = "Authored Playfield Background Art, Parallax Depth & Procedural Fallback",
      badgeLabel = "PARALLAX BG ART",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Cached Optional Background Art Lookup: Added cached drawable lookups for optional deep-space background art (bg_arena_parallax_deep_3d) and mid-ground drifting asteroid art (bg_arena_asteroids_mid_3d), safely caching missing lookups and clearing cleanly when Low Graphics mode or display targets change.",
          "Low-Luminance Tiled Parallax Depth & Haze: Added overlapping, desaturated top-down parallax rendering for authored deep and mid-ground background layers with a calm dark distance-haze veil using pre-allocated Paint, ColorMatrixColorFilter, Matrix, and RectF objects with zero per-frame garbage inside onDraw.",
          "Seamless Procedural Fallback & Parity Preservation: When either optional background image is absent or Low Graphics is active, the arena falls back cleanly to the procedural nebula, cosmic dust banks, deep-space asteroid silhouettes, and pinpoint starfield while preserving the 8-ship roster, identical center-based combat hitboxes, and Build #340 regression tests.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 339,
      versionTag = "v1.0.339 // BUILD #339",
      releaseDate = "Dec 18, 2026",
      headline = "Multi-Plane Parallax Depth Field & Space-Time Warp-In Ripples",
      badgeLabel = "PARALLAX & WARP RIPPLES",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Multi-Plane Deep-Space Parallax Field: Added a muted mid-ground depth plane behind stars and far beneath foreground ships featuring 14 slow-drifting cosmic dust banks and 18 rotating 7-sided deep-space asteroid silhouettes with subtle top-left rim highlights, all pre-allocated with zero per-frame garbage and cleanly skipped in Low Graphics mode.",
          "Space-Time Warp-In Ripples & Portal Lensing Rims: Added a smooth, non-strobing space-time warp ripple helper featuring a radial dark-indigo portal pocket bloom, expanding shockwave and chromatic refraction rims, and three rotating lensing arcs layered beneath all ship warp-in animations and active Playfield Rift arrivals and transits.",
          "Preserved Parity & Build #339 Regression Suite: Maintained the 8-ship roster with 100-point parity and identical center-based combat hitboxes, Quasar's Build #338 full-hull centering and Pulsar-matched playfield scale, multi-tone armor-only skins, and added Build #339 unit tests verifying version lockstep and ripple rendering across progress states.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 338,
      versionTag = "v1.0.338 // BUILD #338",
      releaseDate = "Dec 16, 2026",
      headline = "Quasar Full-Hull Centering, Exact Pulsar Scale & Aligned Playfield Core",
      badgeLabel = "QUASAR HULL & SCALE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Quasar Full-Hull Silhouette Centering: Centered Quasar (ship #4) by its complete visible opaque hull silhouette rather than its rear-biased core socket so Quasar sits dead-center in the Hangar ring and keeps its forward hammerhead cleanly inside the circular playfield hitbox.",
          "Aligned Swirling Core & Flush Rear Thrusters: Mapped Quasar's swirling Rift Core and collar glow directly to its true rear-central circular core aperture on both Hangar previews and the live playfield, and aligned Quasar's rear thruster offsets flush against its hull-centered stern nozzles with zero gaps.",
          "Exact Pulsar Playfield Scale Without Oversizing: Removed extra per-ship hull-span inflation so Quasar and all 8 ships share Pulsar's exact playfield visual scale, identical center-based combat hitboxes, preserved multi-tone armor-only skins, and verified Build #338 regression tests.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 337,
      versionTag = "v1.0.337 // BUILD #337",
      releaseDate = "Dec 16, 2026",
      headline = "Quasar Playfield Padding Trim & Pulsar-Matched Hull Footprint",
      badgeLabel = "QUASAR TRIM & FOOTPRINT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Zero-Gap Quasar Trim & Flush Rear Thrusters: Stripped faint perimeter halo pixels and detached tiny speck islands around Quasar (ship #4) while preserving its centered circular core socket, and anchored Quasar's rear thruster flames directly against its engine nozzles so there is no transparent gap behind the hull.",
          "Pulsar-Matched Visible Hull Footprint: Normalized Quasar's visible opaque hull size on the playfield to match Pulsar's arena silhouette proportion across both the relightable sprite renderer and live arena ship layers while keeping combat hitboxes identical and center-based across all 8 ships.",
          "Preserved Multi-Tone Skins & Verified Regression Suite: Kept multi-tone armor-only skin coloring across Skins 1-5, Low Graphics fallback parity, smooth non-strobing lighting, and added Build #337 unit tests covering stray-speck trimming, footprint normalization, and equal roster hitboxes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 336,
      versionTag = "v1.0.336 // BUILD #336",
      releaseDate = "Dec 16, 2026",
      headline = "Quasar Core-Socket Centering & Multi-Tone Armor-Only Skin Coloring",
      badgeLabel = "QUASAR SOCKET & MULTI-TONE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Quasar Core-Socket Centering: Re-centered Quasar (ship #4) directly onto its circular central core socket with premultiplied bilinear framing so Quasar rotates and sits smoothly without off-center wobble in Hangar previews, the live arena, and The Conduit.",
          "Multi-Tone Armor-Only Skin Coloring: Upgraded armor skin recoloring across Skins 1-5 to separate neutral metallic chassis, primary armor plates, secondary weathered sub-armor panels, and contrasting trim bevels while keeping dark hull seams and bright central Rift Cores untouched with zero flat single-hue wash.",
          "Unit Test Verification & Zero Warnings: Added Build #336 regression tests covering Quasar core-socket centering, multi-tone skin separation, and non-armor seam/core contrast preservation alongside zero-warning compilation.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 335,
      versionTag = "v1.0.335 // BUILD #335",
      releaseDate = "Dec 16, 2026",
      headline = "Unified Playfield Ship Scale Matching Pulsar Across All 8 Ships",
      badgeLabel = "PULSAR ARENA SCALE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Pulsar-Matched Arena Visual Scale Across All 8 Ships: Standardized playfield visual sizing for Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame to match Pulsar's exact 1.38x arena scale across player ships, allied and hostile bots, and both High and Low Graphics modes while keeping Hangar, Hub, and The Conduit previews unchanged.",
          "Aligned Live Hull FX & Identical Center Hitboxes: Scaled live arena thruster plumes and core collar accents to stay anchored to each enlarged hull while preserving identical center-based combat hitboxes, smooth non-strobing lighting, and zero per-frame render allocations.",
          "Unit Test Verification: Added Build #335 regression tests confirming all 8 ships render at Pulsar's exact playfield visual scale, non-ship arena props retain their 1.0x scale, armor skin recoloring protects central Rift Cores, and combat hitboxes remain equal across the entire roster.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 334,
      versionTag = "v1.0.334 // BUILD #334",
      releaseDate = "Dec 15, 2026",
      headline = "True Solaris & Rift Frame Sprite Unswap and Obsidian Ice Cyan Skin Wing Removal",
      badgeLabel = "SOLARIS UNSWAP & SKIN FIX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True Solaris & Rift Frame Sprite Unswap: Upgraded vertical-centroid silhouette and color-balance matching so Solaris (ship #7) always loads the three-lobed tripod ship with aligned rear thrusters and Rift Frame (ship #10) always loads the modular patchwork ship across the Hangar roster, center stage, previews, and live arena.",
          "Obsidian Ice Cyan Extra Wings Removed Across All Ships: Disabled the extra flowing nanocore wings on the Obsidian Ice Cyan skin (skin #1) inside the ship renderer so all 8 ships preserve their clean authored silhouette, multi-tone armor colors, and calm central Rift Core swirl with zero extra wing overlays.",
          "Unit Test Coverage & Zero-Allocation Render Verification: Added regression tests verifying distinct unswapped Solaris and Rift Frame sprite resolution and zero extra wing pixels rendered for Obsidian Ice Cyan across all 8 ships.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 333,
      versionTag = "v1.0.333 // BUILD #333",
      releaseDate = "Dec 15, 2026",
      headline = "Unswapped Solaris & Rift Frame Hulls and Stripped Cyan Ice Wing Tinting",
      badgeLabel = "SOLARIS & WING CLEANUP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Solaris & Rift Frame Hull Unswap: Fixed the swapped asset resolution between Solaris (ship #7) and Rift Frame (ship #10) so Solaris always loads the symmetric three-lobed tripod ship with its matching core socket and Rift Frame always loads the asymmetric modular patchwork ship across the Hangar roster, center stage, live arena, and all previews.",
          "Zero Cyan Ice Wing Tinting: Removed cyan-ice wing trim, outline, and bevel tints from procedural ship fallbacks and multi-tone armor skin post-processing so no cyan ice wings appear on any ship hull.",
          "Strict Armor-Only Skin Recoloring: Kept authored armor skin recoloring strictly on hull armor plates while preserving dark panel seams, central Rift Core sockets, and zero per-frame allocations.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 332,
      versionTag = "v1.0.332 // BUILD #332",
      releaseDate = "Dec 15, 2026",
      headline = "Canonical 8-Ship Containment Set, Open Rift Core Sockets & Low-Graphics Procedural Fallback",
      badgeLabel = "CANONICAL 8-SHIP SET",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Single Canonical 8-Ship Set Only: Standardized standard and high-graphics ship rendering exclusively onto the canonical 8-ship set across Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame with high-quality filtering and zero alternate-set or cross-ship substitution.",
          "Open Containment-Ring Rift Core Framing: Positioned the live procedural swirling Rift Core cleanly inside each hull's open circular containment socket beneath the normal-mapped armor bezel across the live arena, Hangar previews, and The Conduit previews with smooth, non-strobing lighting and zero per-frame allocations.",
          "Strict Low-Graphics Procedural Fallback: Retired alternate ship art sets and extra overlay layers so procedural ship geometry runs strictly when Low Graphics mode is enabled or when a ship drawable is absent.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 331,
      versionTag = "v1.0.331 // BUILD #331",
      releaseDate = "Dec 14, 2026",
      headline = "Clean Non-Stacked Ship Hulls, Set 3 Ship Mapping & Centered Rift Core Sockets",
      badgeLabel = "CORE SOCKET CENTERING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Single-Pass Authored Hull Rendering (Zero Stacking): Removed the multi-step silhouette extrusion loop from authored ship sets and added hull-alignment verification on Set 1 flux overlays so 1-CHUNKY ARCADE, 2-CONTAINMENT RING, and 3-LIGHTNING RIFT CORE hulls render crisply without doubled silhouettes or mismatched overlay ships.",
          "Centered Set 1 Rift Core Sockets: Upgraded core socket detection to locate each hull's interior dark core opening and calibrated all 8 Set 1 default socket centers so the swirling Rift Core sits cleanly inside every ship's core bay across Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame.",
          "Strict Set 3 Mapping & Calm Core Breathing: Locked 3-LIGHTNING RIFT CORE to strict per-ship asset mapping with zero Layer-2 flux overlays, calm seizure-safe core breathing during cruise and Burn, and procedural hulls preserved exclusively for Low Graphics mode.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 330,
      versionTag = "v1.0.330 // BUILD #330",
      releaseDate = "Dec 14, 2026",
      headline = "Strict Ship-Set Isolation, Clean 3-Lightning Rift Core & Unified Hangar Previews",
      badgeLabel = "STRICT SET ISOLATION",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Strict Per-Set Ship Cache & Resource Isolation: Keyed ship sprite, relight bundle, and base/flux caches strictly by the active Ship Art Set with immediate cache flushing and revision bumps so switching between 1-CHUNKY ARCADE, 2-CONTAINMENT RING, and 3-LIGHTNING RIFT CORE never bleeds sprites or overlays across sets, while Low Graphics stays strictly on procedural hulls.",
          "Clean 3-Lightning Rift Core Cutout & Calm Core Breathing: Added automatic dark-background cutout handling and skin recoloring for Set 3 ship sprites, blocked all Layer-2 flux overlays on Set 3, and tuned Set 3 to a calm, seizure-safe Rift Core breathing pulse during cruise and Afterburner Burn.",
          "Unified Hangar Roster, Cosmetics & Compare Previews: Updated Hangar roster cards, Compare ship pairs, Halo cosmetic previews, and compact ship emblems to track the active Ship Art Set and visual revision with unified live ship rendering and clean framing across all 8 hulls.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 329,
      versionTag = "v1.0.329 // BUILD #329",
      releaseDate = "Dec 14, 2026",
      headline = "3-Set Live Ship Art Selector (Chunky Arcade, Containment Ring & Lightning Rift Core) & Low-Graphics Procedural Fallback",
      badgeLabel = "3-SET ART SELECTOR",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Live 3-Set Ship Art Selector in Helm Systems: Added a persistent SHIP ART SET selector under Helm Systems > System so you can switch live between 1-CHUNKY ARCADE, 2-CONTAINMENT RING, and 3-LIGHTNING RIFT CORE with instant Hangar and arena refresh, while procedural ships stay reserved automatically for Low Graphics mode.",
          "Set-Matched Rift Core Sockets & Seizure-Safe Rendering: Wired all 3 ship art sets through the sprite baker and playfield renderer with per-ship ~20% rift sockets on Set 1, centered 0.215 containment ring vortices on Set 2, and calm non-strobing Rift Core breathing pulses on Set 3 that let baked hull lightning shine cleanly during cruise and Burn.",
          "56-Sprite CI Asset Auto-Filer Allowlist: Expanded the build workflow allowlist to preserve all 56 ship art sprites across Set 1, Set 2, and Set 3 across all 8 cosmic hulls while continuing to purge unlisted legacy sprites.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 328,
      versionTag = "v1.0.328 // BUILD #328",
      releaseDate = "Dec 14, 2026",
      headline = "Per-Ship ~20% Rift Core Socket Centers, Distinct Void/Kinetic/Stasis Rift Rendering & Dynamic Growth",
      badgeLabel = "PER-SHIP CORE SOCKETS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Per-Ship ~20% Containment Core Socket Alignment Across All 8 Hulls: Calibrated zero-allocation per-ship core socket centers and radius fractions (~0.115-0.130) so each hull's live swirling Rift Core sits cleanly inside its unique socket — slightly forward-of-center on Pulsar, forward near the prow on Quasar, aft-of-center on Orion, aft-seated on Umbra, central-stern on Solaris, lower-mid offset on Manta, forward-between-prongs on Eclipse, and aft-of-center on Rift Frame.",
          "Clean 2-Layer Ship Compositing & Seizure-Safe Afterburner Flux Surge: Layered each ship's base hull, skin-recolorable Layer 2 rift flux harness, and live swirling Rift Core in lockstep with smooth, steady Layer 2 brightening during Afterburner Burn without rapid flashing, strobing, or per-frame allocations.",
          "Verified Distinct Void, Kinetic & Stasis Rifts & Version 328 Lockstep: Locked Build #328 version consistency and added automated unit tests validating all 8 per-ship ~20% core socket coordinates, zero-allocation socket lookups, 2-layer Afterburner rendering, and dynamic Void/Kinetic/Stasis Rift growth.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 327,
      versionTag = "v1.0.327 // BUILD #327",
      releaseDate = "Dec 14, 2026",
      headline = "Distinct Void/Kinetic/Stasis Rifts, Dynamic Rift Growth, Main-Hub Ship Core & Faster Center Rift",
      badgeLabel = "DISTINCT RIFTS & CORE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True-Centered Ship Rift Cores & Faster Full-Aperture Vortex: Locked all 8 containment-ring hulls cleanly to center (0.50, 0.50) at 0.215 radius so swirling ship cores never drift off-center during rotation, boosted core vortex spin (~1.8x) and turbulence smoothly without strobing, and accelerated the central Hub Rift portal swirl (~2.2x) and 0.94r storm-cloud aperture.",
          "Distinct Void, Kinetic & Stasis Playfield Rifts with Dynamic Growth: Wired all playfield rifts through dynamic effect-driven scaling so rifts visibly expand while active and settle calmly when idle, giving Void Rift deep void-indigo/neon-violet/hot-magenta styling and a 2S CLOAK banner, Kinetic Rift copper-bronze/seafoam-aqua/lime-gold styling and a 2X SLINGSHOT banner, and Stasis Rift titanium-slate/amethyst/ice-cyan styling and a +5 BOUNCE TRAP banner.",
          "Live Swirling Rift Core on Main Hub & Hangar Ship Cards: Upgraded the Main Rift Hub docked ship pod and Hangar/Cosmetic/Store ship cards to render through the live 2-layer ship renderer with continuously swirling central Rift Cores and active flux harnesses.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 326,
      versionTag = "v1.0.326 // BUILD #326",
      releaseDate = "Dec 14, 2026",
      headline = "Align Thruster-Guard Tests with All-8 2-Layer Ship Assets & Lock Green Build",
      badgeLabel = "2-LAYER ALL-8",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "All-8 Ship 2-Layer Thruster-Guard Parity: Updated legacy unit tests that previously assumed Umbra, Solaris, Manta, Eclipse, and Rift Frame used procedural-only hulls so thruster suppression matches live 2-layer asset availability across all 8 ships in High Graphics while keeping procedural thruster plumes in Low Graphics.",
          "Locked Build 326 Version Consistency & Full Test Suite Verification: Synchronized versionCode 326, versionName 1.0.326, and the append-only patch log with automated checks covering all 8 unpacked 2-layer ships and full debug assembly verification.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 325,
      versionTag = "v1.0.325 // BUILD #325",
      releaseDate = "Dec 14, 2026",
      headline = "2-Layer Asset Allowlist, Legacy Stacked Pulsar Purge, Multi-Tone Zone Skins & Swirling Center Rift Core",
      badgeLabel = "2-LAYER SHIPS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "24-Sprite 2-Layer CI Asset Allowlist & Legacy Purge: Updated the asset auto-filer allowlist to preserve all 24 canonical 2-layer ship sprites across all 8 hulls (Layer 1 base, Layer 2 flux harness, and composite preview), purge stale 3-layer and numeric legacy sprites so old artwork never stacks, and resize transparent ship images cleanly to 256x256 lossless WebP without double-rotating.",
          "Clean 2-Layer Decoding & Centered Core Socket Detection: Removed legacy 3-layer fallback stacking in ship decoding so missing 2-layer hulls render cleanly with procedural hulls until unpacked, and updated hollow core socket detection to locate centered open containment rings up to 0.26 radius.",
          "True 3-Zone Multi-Tone Layer-1 Skins: Upgraded Skins 1-5 to independently recolor primary armor plates, contrasting secondary trim/bevels, and neutral metallic plating while keeping dark panel seams crisp and allowing bright Layer-1 armor plates to recolor cleanly.",
          "Live Swirling Center Rift Core Across All 8 Hulls: Added continuous seizure-safe volumetric Rift Core rotation inside each authored ship's open center socket between Layer 1 armor and Layer 2 flux, mapped to each ship's signature Rift palette on Skin 0 and the equipped skin palette on Skins 1-5.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 324,
      versionTag = "v1.0.324 // BUILD #324",
      releaseDate = "Dec 13, 2026",
      headline = "2-Layer Ship Assets, Smooth Burn Flux Surge, Void/Kinetic/Stasis Rifts & Dynamic Rift Growth",
      badgeLabel = "2-LAYER RIFTS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "2-Layer Ship Asset & Dual-Layer Skin Pipeline for All 8 Hulls: Wired canonical Layer 1 base hull and Layer 2 rift flux harness assets across all 8 cosmic hulls (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) with skin recoloring on both layers, High Graphics priority, and clean procedural fallback in Low Graphics.",
          "Seizure-Safe Smooth Burn Flux Surge: Replaced rapid flickers with calm idle flux breathing and a smooth Layer 2 rift flux harness brightness surge during Afterburner Burn, keeping hull lighting steady with zero per-frame allocations.",
          "New Playfield Rifts — Void Rift, Kinetic Rift & Stasis Rift: Added Void Rift (entering grants a 2.0-second cloak on a 15.0-second cooldown without blocking entry, requiring full exit and re-entry to re-trigger), Kinetic Rift (pulls ships and shots inward like Gravity Rift, then launches shots out at 2x speed along their incoming path and blasts ships out at 2x speed), and Stasis Rift (ships fly through freely while main attack bullets get trapped inside with +5 bounces and swell the rift whenever a player takes damage inside from bouncing shots, capped strictly below Gravity Rift max size).",
          "Unified Dynamic Rift Growth Across All Playfield Rifts: Every playfield rift now smoothly expands as it actively exerts its effect (pulling, launching, trapping, cloaking, warping, or shifting time) up to a safe cap and calmly settles back to baseline when idle.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 323,
      versionTag = "v1.0.323 // BUILD #323",
      releaseDate = "Dec 13, 2026",
      headline = "Fix Build 302 Quasar 3-Layer Test Assertion & Version Lockstep",
      badgeLabel = "QUASAR TEST SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Updated Legacy Ship Sprite Assertions for Active Quasar & Orion 3-Layer Assets: Updated stale unit test expectations from earlier Pulsar-only builds so Quasar (shipId 4) and Orion (shipId 5) are verified as authored 3-layer hulls in High Graphics with clean procedural fallback in Low Graphics, while procedural hulls (shipIds 6-10) continue verifying null authored armor layers and active procedural thrusters.",
          "Locked Build 323 Version Consistency & Quasar Authored Armor Verification: Synchronized versionCode 323, versionName 1.0.323, and the append-only patch log with a new automated test confirming Quasar 256x256 sprite decoding and authored armor layer availability.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 322,
      versionTag = "v1.0.322 // BUILD #322",
      releaseDate = "Dec 13, 2026",
      headline = "Allow Quasar & Orion 3-Layer Drawables in CI NoDPI Purge List",
      badgeLabel = "NODPI ALLOWLIST",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Whitelisted Quasar & Orion 3-Layer Ship Sprites in CI Asset Filing: Expanded ALLOWED_NODPI_SHIP_SPRITES in the build workflow so unpacked Pulsar, Quasar, and Orion Layer 1 outline, Layer 2 armor, Layer 3 core, composite, and numeric fallback WebP sprites remain preserved in drawable-nodpi while stale or duplicate ship assets in density buckets are still purged automatically.",
          "Locked Build 322 Version Consistency & Automated Allowlist Guard: Synchronized versionCode 322, versionName 1.0.322, and the append-only patch log with a unit test verifying both version lockstep and Quasar/Orion 3-layer sprite preservation in the CI workflow.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 321,
      versionTag = "v1.0.321 // BUILD #321",
      releaseDate = "Dec 13, 2026",
      headline = "3-Layer Authored Ship Rendering for Quasar & Orion (Slugs & Layer 3 Core Sync)",
      badgeLabel = "3-LAYER SLUGS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Expanded 3-Layer Authored Ship Pipeline to Pulsar, Quasar & Orion: Generalized the Layer 1 outline, Layer 2 sculpted armor, Layer 3 core/conduit glow, and core socket caches across ship IDs 1 (Pulsar), 4 (Quasar), and 5 (Orion) using canonical slug lookups and a composite Long-keyed Layer 3 glow cache with clean skin tinting across Skins 1-5.",
          "Unified Playfield 3-Layer Rendering & Burn-Only Layer 3 Surge: Generalized authored Layer 3 rendering and live overlays in the playfield entity renderer so Quasar and Orion share Pulsar's calm normal-mapped Layer 1+2 relief, Burn-only Layer 3 brightness surge, and automatic procedural thruster suppression whenever their authored 3-layer assets are active.",
          "Zero-Regression Compatibility & Clean Procedural Fallback: Preserved backwards-compatible Pulsar wrappers and O(1) resource presence checks so hulls seamlessly fall back to procedural rendering and live rear thrusters in Low Graphics mode or whenever authored drawables are not yet unpacked.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 320,
      versionTag = "v1.0.320 // BUILD #320",
      releaseDate = "Dec 13, 2026",
      headline = "Top-Left Active Rifts Trigger, Clean Hangar Stage, Compact Stat Compare & Quasar Layer Support",
      badgeLabel = "HANGAR & QUASAR",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Top-Left Hangar ACTIVE RIFTS Action: Placed a dedicated 48dp ACTIVE RIFTS trigger right next to the top-left Charged Ship header in the Hangar so pilots can jump straight to the Active Rifts mode selector without leaving the Hangar or dropping into a random match, while keeping HANGAR DECK centered above the Overwatch ring.",
          "Clean Stationary Hangar Center Stage: Removed pinch-to-zoom, panning, and 360-degree drag-spin gestures from the Hangar close-up aperture so every hull stays crisp, centered, and stationary with a single clean tap toggle into Live Duel.",
          "Compact Circular Overwatch Stat Comparison: Tightened vertical padding, row spacing, and comparison bar thickness in both single-stat and head-to-head hull compare views inside the circular Overwatch lens while preserving 48dp stat switcher touch targets.",
          "Quasar Authored 3-Layer Sprite Support with Armor-Only Skin Recoloring: Extended the ship sprite baker to support authored Quasar Layer 1 outline, Layer 2 armor, and Layer 3 core/energy drawables with crisp bilinear filtering and seamless procedural fallback, ensuring Skins 1-5 recolor armor plates only without tinting core or energy channels.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 319,
      versionTag = "v1.0.319 // BUILD #319",
      releaseDate = "Dec 13, 2026",
      headline = "Static 3-Layer Ship Relief, Burn-Only Layer 3 Glow & Top-Aligned Hangar Enter Rift",
      badgeLabel = "3-LAYER RELIEF",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Static 3-Layer Pulsar Stack with Burn-Only Layer 3 Brightness Surge: Restored Pulsar's clean static Layer 1 outline, sculpted normal-mapped Layer 2 armor, and cached original Layer 3 core/accent glow across all 6 skins with zero accent-wash pulses, swirling core overrides, or full-hull SCREEN brightness washes—brightening Layer 3 exclusively when Burn / Afterburner is engaged.",
          "Crisper 2.5D Surface Relief & Calm Ambient Contrast Across All Hulls: Sharpened carapace dome bevels and recessed panel-seam grooves in the normal-map baker while tuning directional PBR shading to calm resting contrast so every ship reads cleanly without over-brightening in both Hangar close-up and live arena combat.",
          "Top-Aligned Hangar ENTER RIFT > to Active Rifts: Moved the Hangar ENTER RIFT > action out of the bottom scoop into the top Charged Ship header bar beside HANGAR DECK with a 48dp touch target, wiring it straight to the Active Rifts mode selection view while keeping the bottom inspection stage focused on CHARGE / CHARGED.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 318,
      versionTag = "v1.0.318 // BUILD #318",
      releaseDate = "Dec 13, 2026",
      headline = "Hangar UI Identity, Anti-Slop Clutter Cleanup & Multi-Screen Cohesion",
      badgeLabel = "HANGAR IDENTITY",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Cleaner Left-Wing Hangar Roster Hierarchy: Reserved full targeting corner ticks and stronger contrast feathers strictly for the currently selected or compared ship while quieting unselected tiles, keeping the flipped hero ship pod, distinct violet-cyan Rift Frame 100-PT Builder cue, and pinned bottom-left COMPARE pod crisp across phone and tablet viewports.",
          "Decluttered Right-Wing Cosmetics Bay: Eliminated nested box-in-box styling on unpreviewed rows and active badges, reserving full highlight framing strictly for previewed or equipped cosmetics while keeping the SKINS, FINISH, and HALOS tabs, section order, and 48dp action pills sharp and legible.",
          "Sharper Center Overwatch Readability & Affordances: Removed dead 1dp compare spacers in ship and weapon inspection, refined stat tile typography hierarchy, widened chord-safe weapon sockets, calmed read-only weapon telemetry cells, and aligned hull/weapon comparison headers with zero bezel clipping across 960x540 phone and 8.8-inch tablet displays.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 317,
      versionTag = "v1.0.317 // BUILD #317",
      releaseDate = "Dec 13, 2026",
      headline = "Static 3-Layer Ship Rendering with Smooth Burn Brightness Surge",
      badgeLabel = "HANGAR IDENTITY",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Crisp Static 3-Layer Authored Ship Rendering: Replaced heavy normal-map over-brightening in authored ship rendering with direct, unwashed static 3-layer artwork (beveled silhouette chassis depth, crisp armor plate bitmap, and calm core/accent finish) so hull contours stay sharp and readable at playfield scale.",
          "Smooth Burn / Afterburner Brightness Surge: Added a zero-allocation, non-strobing screen-blended top/accent highlight surge over the ship silhouette whenever Burn / Afterburner is active or speed exceeds 78% of cruise, giving a clear, readable brightness surge in both arena combat and Hangar inspection.",
          "Version Lockstep & Audit Coverage: Synchronized versionCode 317, versionName 1.0.317, and CURRENT_RIFT_BUILD_VERSION while adding unit test verification for idle vs. Burn rendering and preserving all historical build notes from Build #1 onward.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 316,
      versionTag = "v1.0.316 // BUILD #316",
      releaseDate = "Dec 13, 2026",
      headline = "Calm Pulsar Accent Pulse, Toned Brightness, Sharper Sculpted Relief & Hangar Pinch-to-Zoom",
      badgeLabel = "PULSAR & HANGAR",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Calm Pulsar Accent Pulse & Balanced Metallic Lighting: Removed jagged lightning bolts across Pulsar's hull, lowered orbital key/fill lighting and specular rim sheen so metallic armor never washes out, kept the spinning Rift Core vortex intact inside its containment ring, and added a gentle slow-breathing accent-color trim pulse masked cleanly to Pulsar's armor silhouette.",
          "Sharpened Topographic Shell Relief: Boosted authored hull bevel slope response and deepened panel-seam grooves in normal-map baking while restraining base specular luster so Pulsar's raised tortoise-shell armor contours read with crisp 3D depth.",
          "Hangar Pinch-to-Zoom & Pan Inspection: Replaced the Hangar close-up 360-degree drag-spin with smooth pinch-to-zoom (1.0x to 3.2x), proportionally clamped panning, double-tap or zoomed single-tap reset back to centered 1.0x, automatic reset when changing ships or exiting the Hangar, and an updated PINCH ZOOM & PAN top hint.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 315,
      versionTag = "v1.0.315 // BUILD #315",
      releaseDate = "Dec 12, 2026",
      headline = "Deterministic Siege Re-Tap Detonation Audit Test & Build Lockstep",
      badgeLabel = "AUDIT LOCKSTEP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Isolated Quasar Siege Air-Burst Audit Test: Hardened the Build #239 Siege Warhead launch, 0.22-second minimum flight guard, and mid-air re-tap detonation test by clearing interfering bots, decoys, anomalies, and obstacles while resetting Quasar's timers and tracking the launched Siege warhead cleanly through detonation.",
          "Version Lockstep & Cumulative Changelog Sync: Advanced versionCode 315, versionName 1.0.315, and CURRENT_RIFT_BUILD_VERSION in 1:1 lockstep while preserving all historical build notes from Build #1 onward.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 314,
      versionTag = "v1.0.314 // BUILD #314",
      releaseDate = "Dec 12, 2026",
      headline = "5s Flip Cooldown & 5% Flux Cost, Gradual Brake, Pulsar Relief/Scale/Lightning & Quasar .GLB Purge",
      badgeLabel = "PULSAR & BALANCE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "180-Degree Flip Balance & Gradual Retro-Brake: Updated the 180-degree flip cooldown to 5.0 seconds with a 5% max-Flux activation cost, and tuned manual retro-braking to a smooth, gradual coast/deceleration over roughly 1.1 to 1.3 seconds from cruise speed instead of an abrupt stop.",
          "Pulsar Topographic Shell Relief, Tighter Rift Core & Jagged Flux Lightning: Added a multi-terrace silhouette-molded tortoise-shell relief height field with panel-seam grooves to normal-map baking, tightened Pulsar's swirling Rift Core to 0.86x socket radius with a ~0.32x inner abyssal throat, and upgraded Pulsar's silhouette-clamped lightning into unmistakable jagged flux bolts and branches across its body, twin railgun prongs, and swept wings.",
          "1.38x Pulsar Playfield Scale & Quasar .GLB Test Purge: Scaled Pulsar's live playfield visual hull size by 1.38x to match procedural ship presence while preserving uniform hitbox parity, added live playfield core and lightning overlay parity, and removed the temporary Quasar .glb test override so Quasar renders with its standard procedural hull.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 313,
      versionTag = "v1.0.313 // BUILD #313",
      releaseDate = "Dec 12, 2026",
      headline = "Quasar 3D .GLB Audit Test Compatibility & Build Version Lockstep",
      badgeLabel = "AUDIT LOCKSTEP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Quasar .GLB Sprite Path Compatibility in Build #297 Consistency Test: Updated the hull sprite audit check so Pulsar (authored 2.5D layers) and Quasar (3D .glb cached rasterization path with procedural fallback) are both permitted to use their dedicated sprite pipelines while Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame continue to verify strict procedural default generation.",
          "Version Lockstep & Cumulative Changelog Sync: Synchronized versionCode 313, versionName 1.0.313, and CURRENT_RIFT_BUILD_VERSION while preserving all historical build notes from Build #1 onward.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 312,
      versionTag = "v1.0.312 // BUILD #312",
      releaseDate = "Dec 12, 2026",
      headline = "Crisp Overwatch-Ring Lightning on Pulsar & Layer-1 Silhouette Bounds Clamping",
      badgeLabel = "PULSAR LIGHTNING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Stripped Thick Marker Smear to Crisp Overwatch-Ring Filaments: Removed the wide marker outer stroke on Pulsar's primary and sister lightning strands, replacing it with a delicate low-alpha tinted halo, crisp electric mid-tone filament, razor-thin bright core, and fine 3-segment diagonal forks that surge smoothly during Burn / Afterburner.",
          "Cached Layer-1 Silhouette Bounds Clamping: Built a once-per-bitmap 1px-dilated silhouette mask from Pulsar's Layer-1 outline and armor plate so a zero-allocation 5-step binary search clamps every jagged bolt vertex, sister filament, and diagonal fork strictly inside Pulsar's outer silhouette.",
          "Forward-Swept Wing Spar Alignment: Aligned Pulsar's wing lightning conduits directly along its forward-swept wing spars so arcs trace cleanly across the hull armor with zero drift into open space.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 311,
      versionTag = "v1.0.311 // BUILD #311",
      releaseDate = "Dec 12, 2026",
      headline = "Concurrent Quasar 3D .GLB Mesh Loader & Cached Top-Down 2.5D Shaded Rasterizer",
      badgeLabel = "QUASAR 3D GLB",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Automated CI .GLB Ship Model Routing: Extended the build workflow asset filer to unpack uploaded ship_*_3d.glb 3D models from zips, incoming-assets, or the repository root straight into app/src/main/assets/models/ships/ while keeping drawable-nodpi image filing untouched and removing temporary archives.",
          "Binary glTF 2.0 Parser & Cached 256x256 2.5D Rasterizer for Quasar: Added a built-in binary glTF 2.0 (.glb) mesh loader and depth-buffered software rasterizer that projects Quasar's 3D hull at a 16-degree elevated top-down tilt once at cache-bake time with directional key lighting, metallic rim highlights, crisp sky-cyan/amber silhouette contour, and a glowing central Rift Core.",
          "Concurrent Pipeline Alongside Pulsar: Wired Quasar's cached .glb sprite into the High Graphics sprite path with clean Low Graphics cache invalidation and procedural fallback while keeping Pulsar's decoupled 2.5D armor layer, pixel-exact core socket, jagged rail lightning, and Quasar's live procedural thruster plumes 100% intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 310,
      versionTag = "v1.0.310 // BUILD #310",
      releaseDate = "Dec 12, 2026",
      headline = "Pixel-Exact Pulsar Core Socket Detection, Socket-Anchored Jagged Lightning & Sculpted 2.5D/3D Hull Depth",
      badgeLabel = "PULSAR CORE SOCKET",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Pixel-Exact Pulsar Core Socket Detection: Automatically locates the transparent central core cutout on Pulsar's armor plate at decode time so the swirling volumetric Rift Core and skin-tint core mask align directly inside the real hull cavity with zero forward drift.",
          "Socket-Anchored Jagged Lightning Conduits: Anchored all four 16-segment midpoint-displaced railgun and wing lightning bolts to the true perimeter of Pulsar's rear-mid core socket, arcing outward along both forward rail prongs and swept wings with surging Burn / Afterburner forks.",
          "Sculpted 2.5D/3D Hull Depth & Bevel Sheen: Upgraded Pulsar's normal-map relief, added a 6-slice dark-gunmetal-to-cyan-bevel 3D chassis thickness stack visible even at rest and during bank/pitch, and added a recessed inner-socket shadow well with directional metallic rim sheen.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 309,
      versionTag = "v1.0.309 // BUILD #309",
      releaseDate = "Dec 12, 2026",
      headline = "Calm Hull & Core Brightness + Overwatch-Style Midpoint-Displaced Jagged Lightning on Pulsar",
      badgeLabel = "CALM GLOW & BOLTS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Rich, Non-Glaring Armor Relighting & Deep Abyssal Core: Tuned down authored hull normal-map bevels, specular intensity, orbital key/fill lighting, and central swirling Rift Core glow so Pulsar's dark gunmetal seams and color-separated plates stay crisp without white/pink glare.",
          "Overwatch-Ring 16-Step Midpoint-Displaced Jagged Lightning on Pulsar: Replaced smooth rail curves with a zero-allocation 16-segment midpoint-displaced bolt solver featuring 3-pass outer sheath, electric body, and white-ice core strokes, intertwined sister strands, and 3-segment diagonal forks across Pulsar's twin railgun prongs and swept wings.",
          "Calm Alternating Cruise Waves vs. Full Burn Surge: Kept rail and wing arcs crackling calmly in alternating pulses at cruise while surging brighter with fuller fork reach across all four conduits whenever Burn / Afterburner engages.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 308,
      versionTag = "v1.0.308 // BUILD #308",
      releaseDate = "Dec 12, 2026",
      headline = "Purge Layer 3, Procedural Swirling Core + Burn-Reactive Rail Lightning & Consistent Top Hint",
      badgeLabel = "LAYER 3 PURGE & FX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Layer 3 Core FX Purged Across CI & Sprite Baker: Removed the static Layer 3 bitmap from the build workflow allowlist and sprite baker so Pulsar renders purely from its solid Layer 2 armor plate paired with live procedural energy effects.",
          "Centered Swirling Rift Core & Burn-Reactive Rail Lightning: Locked the continuous 360-degree swirling Rift Core strictly to the center of Pulsar's open core socket with zero off-center drift, and added smooth repeating branching lightning arcs surging along Pulsar's twin railgun prongs and swept wing conduits that brighten noticeably during Burn / Afterburner.",
          "Smooth 360-Degree Turntable Inspection & Consistent Two-Line Top Hint: Bounded vertical close-up tilt so Pulsar never squashes paper-thin edge-on while spinning, and unified the Live Duel top banner (\"TAP TO INSPECT\" over \"LIVE DUEL\") to match the Close-Up two-line hint format.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 307,
      versionTag = "v1.0.307 // BUILD #307",
      releaseDate = "Dec 12, 2026",
      headline = "True 3D Hull Volume on Tilt & Enlarged Close-Up Ship Scale for Pulsar",
      badgeLabel = "3D VOLUME & SCALE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True 3D Perspective & 8-Step Volumetric Hull Extrusion: Brought the 3D ship camera closer (-4.4) for bold perspective foreshortening and upgraded tilted hull rendering to a zero-allocation 8-layer extruded wall stack (deep gunmetal to cyan-gold metallic bevels) plus a tilt-shifted 3D swirling Rift Core dome while keeping rail lightning locked to the armor.",
          "Enlarged Close-Up Presence for Pulsar: Expanded the Hangar close-up aperture and applied a 1.34x authored hull scale boost so Pulsar's twin-prong railgun and wings fill the circular close-up lens as boldly as Orion while keeping clean margins below \"DRAG SPIN 360°\" and above the hull header.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 306,
      versionTag = "v1.0.306 // BUILD #306",
      releaseDate = "Dec 12, 2026",
      headline = "Hangar Close-Up Two-Line Top Hint, Clean Under-Ship Space & Enlarged Ship Sprite",
      badgeLabel = "CLOSE-UP POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Two-Line Close-Up Top Hint: Replaced the single-line close-up banner at the top of the Hangar Overwatch aperture with a centered two-line stack showing \"TAP FOR DUEL\" above \"DRAG SPIN 360°\".",
          "Clean Under-Ship Aperture & +42% Larger Close-Up Ship Sprite: Removed the role and 100 PTS subtitle line directly below the hull and expanded the close-up ship render size into the reclaimed space with clean margins above the hull name and weapon sockets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 305,
      versionTag = "v1.0.305 // BUILD #305",
      releaseDate = "Dec 12, 2026",
      headline = "Tap-to-Arm Press-Any-Controller-Button Remapping",
      badgeLabel = "PRESS-ANY-BUTTON",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Live Tap-to-Arm Controller Binding Capture: Replaced the fixed button chip picker in Helm Systems -> Controls with direct press-any-button capture across all 8 action slots (Primary Fire, Secondary Attack, Buff Attack, Flip, Overcharge, Repel, Brake, and Burn / Afterburner).",
          "Full Physical Input Intercept Without Firing: Armed slots highlight in gold and cyan with \"PRESS ANY BUTTON...\" and a 48dp Cancel button while capturing physical face buttons, bumpers, analog L2/R2 triggers, L3/R3 stick clicks, and D-Pad hat directions cleanly with a confirmation chime and zero accidental weapon discharge.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 304,
      versionTag = "v1.0.304 // BUILD #304",
      releaseDate = "Dec 12, 2026",
      headline = "Clean 180-Degree Flip Labeling & Unified Burn / Afterburner Stick Travel + Dedicated Button",
      badgeLabel = "CLEAN FLIP & BURN",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Clean Flip Maneuver Terminology: Simplified the Helm Systems controller slot from \"FLIP (IMMELMAN)\" to \"FLIP\" (180-degree flip turn and velocity reversal) and updated in-flight combat popups to \"180° FLIP\".",
          "Unified Burn / Afterburner Controls: Renamed the controller boost slot to \"BURN / AFTERBURNER\" (triggered above 80% left-stick push or by holding the bound button) and ensured pushing past 80% left-stick travel or holding the Burn button immediately clears retro-braking, engages full Burn thrust, and drains Flux safely above the self-drain floor.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 303,
      versionTag = "v1.0.303 // BUILD #303",
      releaseDate = "Dec 12, 2026",
      headline = "Continuous 360-Degree Swirling Volumetric Rift Core & True Spherical 3D Normal-Mapped Hull Volume (Pulsar)",
      badgeLabel = "VORTEX CORE & 3D",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Continuous 360-Degree Volumetric Rift Core Vortex: Replaced the back-and-forth core rotation wiggle with a zero-allocation, continuously swirling volumetric Rift Core vortex centered cleanly inside Pulsar's open armor socket (with full skin-matched palettes across Skins 0-5 and deep abyssal throat on both API 33+ hardware shaders and API 24-32 fallback).",
          "Hull-Locked Rail Lightning Overlay: Locked Layer-3 rail lightning at 0 degrees relative to the hull transform so Pulsar's twin accelerator rail arcs stay 100% aligned along the rails while breathing smoothly with seizure-safe energy flow.",
          "True 4-Step 3D Hull Volume & Orbital Normal-Mapped Relighting: Upgraded authored ship relighting to build normal-spec bundles directly from the decoupled armor layer (3.85 bevel strength, 0.78 specular) with 4 stepped gunmetal-to-cyan extruded thickness layers and dual tilt-reactive orbital point lights that sweep metallic catchlights across Pulsar as it tilts 360 degrees.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 302,
      versionTag = "v1.0.302 // BUILD #302",
      releaseDate = "Dec 12, 2026",
      headline = "Spherical 3D Hull Depth & Decoupled Animated Rift Core Layer for Authored Ships (Pulsar)",
      badgeLabel = "3D DEPTH & LAYERS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Decoupled Armor & Rift Core Sprite Caching: Added dedicated cached Layer-2 armor and Layer-3 Rift Core bitmap pipelines for authored Pulsar sprites so Skins 1-5 recolor armor plates and borders cleanly without muddying the swirling Rift Core, while harmonizing core energy arcs and falling back smoothly to single-sprite rendering in Low Graphics mode or on procedural hulls.",
          "Spherical 3D Volume, Rim Depth & Deeper Bevel Catchlights: Upgraded authored ship normal-spec bevel depth (3.35 bevel strength, >= 0.72 specular) and added zero-allocation 3D hull-thickness depth rim extrusion plus tilt-reactive spherical specular sheen during 360-degree Hangar drag-tilt, banking, and Immelman rolls.",
          "Independently Animated Rift Core Layer: Split authored Pulsar rendering into a locked 3D Armor base pass and a decoupled Layer-3 Rift Core pass that gently swirls and pulses inside the exact same 3D perspective transform while skipping redundant procedural core rings.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 301,
      versionTag = "v1.0.301 // BUILD #301",
      releaseDate = "Dec 12, 2026",
      headline = "Build #298 & #299 Complete — Authored Thruster Guard, Hangar Clarity, Countdown Lock, Bounds Clamp, Triangular Control & Banner Separation",
      badgeLabel = "THRUSTERS & BOUNDS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Build #298 — Authored Ship Thruster Suppression & Hangar Clipping Fix: Added a centralized authored-sprite guard so procedural rear thruster plumes are suppressed on authored Pulsar sprites across Hangar, Overwatch, Squadron, and Arena views while preserving procedural plumes on procedural hulls and Low Graphics mode. Expanded Hangar hero subtitle room (2-line role summary with clean line height), tuned roster tile sizing, and refined the right-side Cosmetics bay spacing and bottom scroll padding so titles, status pills, and prices never clip.",
          "Build #299 — Strict Countdown Lock, Arena Perimeter Clamp & 5.5s Objective Respawns: Locked all movement, maneuvers (Overcharge, Flip, Immelman Flip), and weapons across both engine physics and touch/gamepad inputs during the 3.5-second Pre-Match Objective Splash and Skirmish Ready-Up countdowns. Added an unconditional post-step radial arena bounds clamp for every alive ship across all modes (including Fracture and Rift Ignition) so ships can never escape the playfield, and increased team objective respawns (Rift Control, Fracture, Flux Core, Stasis Breach) to 5.5 seconds.",
          "Build #299 — Equilateral Triangular Rift Control & Non-Overlapping HUD Banners: Converted Rift Control ALPHA, CENTER, and OMEGA beacons from a flat horizontal line into a centered equilateral triangle with subtle zero-allocation arena tether lines, and synchronized vertical HUD offsets so the top mode bar, Fracture Anchor pill, Ready-Up banner, Conduit Rank Achieved alert, Tactical Toasts, Quick Ship bar, and Pre-Match Objective Splash never overlap.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 300,
      versionTag = "v1.0.300 // BUILD #300",
      releaseDate = "Dec 12, 2026",
      headline = "Full Controller Button Remapping, Aim-Only Right Stick, Progressive Retro-Brake & 180-Degree Immelman Flip",
      badgeLabel = "CONTROLS & IMMELMAN",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Full 8-Action Hardware Controller Remapping: Expanded gamepad customization in Helm Systems so every combat and flight action (Primary Fire on R1, Secondary Attack on R2, Buff Attack on L1, 180-degree Immelman Flip on L2, Overcharge on A, Repel on B, Progressive Brake on X, and Afterburner on L3) can be mapped independently to any face button, bumper, trigger, stick click, or D-Pad direction with full SharedPreferences persistence and clean defaults reset.",
          "Right-Stick Aim Without Auto-Shoot: Added a Right Stick Aim Mode toggle defaulting to Aim Only (explicit Primary Fire via R1) so deflecting the Right Stick smoothly aims turret weapons and displays the live aim telegraph cone without auto-firing, while still letting pilots opt into Auto-Fire in Helm Systems.",
          "Smooth Progressive Retro-Brake & 180-Degree Immelman Flip: Upgraded Retro-Brake to smoothly decelerate ship velocity down to a full stop over ~0.35 seconds using exponential and linear retro-thrust damping, and added the 180-degree Immelman Flip maneuver (half-roll + 180-degree heading reversal redirecting 72% momentum into the reverse vector on a crisp 1.2-second cooldown) wired to both the HUD FLIP button and L2.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 299,
      versionTag = "v1.0.299 // BUILD #299",
      releaseDate = "Dec 12, 2026",
      headline = "Countdown Movement & Fire Lock, Arena Bounds Containment & Objective Flow Polish",
      badgeLabel = "COUNTDOWN & BOUNDS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Pre-Round Countdown Lock & Arena Containment: Ensured clean round countdown readiness, strict arena perimeter containment, objective respawn pacing, and clear HUD banner separation across all arena modes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 298,
      versionTag = "v1.0.298 // BUILD #298",
      releaseDate = "Dec 12, 2026",
      headline = "Authored Pulsar Thruster Separation & Hangar Telemetry Clarity",
      badgeLabel = "PULSAR & HANGAR",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Clean Authored Pulsar Silhouette: Suppressed overlapping procedural thruster plume cones on Pulsar in High Graphics arena flight so the authored ship sprite renders cleanly without exhaust clash while keeping procedural plumes active on procedural hulls.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 297,
      versionTag = "v1.0.297 // BUILD #297",
      releaseDate = "Dec 12, 2026",
      headline = "Purge Non-Pulsar Ship Assets, Procedural Fleet Defaults & Pulsar Authored Asset Test",
      badgeLabel = "PULSAR TEST",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Purged Retired Ship Drawables in CI: Restricted the build asset allowlist to the active Pulsar test files (ship_pulsar_3d and its 3 layer test drawables), automatically removing all non-Pulsar ship drawables across drawable-nodpi, drawable, and all density buckets.",
          "Procedural Fleet Defaults & Pulsar-Only Authored Asset Decoding: Restored canonical 1:1 ship slugs across all 8 hulls, enabled authored bitmap decoding exclusively for Pulsar in High Graphics mode (with automatic layer-2 armor + layer-3 core FX compositing fallback and luminance-preserving skin recoloring across skins 1 through 5), routed all other 7 starfighters directly to clean procedural hull generation, and flushed all sprite, relight, and drawable caches on initialization and visual refresh.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 296,
      versionTag = "v1.0.296 // BUILD #296",
      releaseDate = "Dec 11, 2026",
      headline = "Exact 8-Ship Sprite Remap & Cache Invalidation",
      badgeLabel = "SPRITE REMAP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Exact 8-Ship Sprite Remap: Mapped every starfighter to its assigned artwork slug (Pulsar -> pulsar, Quasar -> rift_frame, Orion -> eclipse, Umbra -> orion, Solaris -> umbra, Manta -> solaris, Eclipse -> quasar, and Rift Frame -> manta, with pulsar fallback) while decoding strictly ship_<slug>_3d in High Graphics mode and preserving clean Low Graphics procedural rendering.",
          "Multi-Tone Skins & Full Sprite Cache Invalidation: Preserved each hull's central Rift Core and dark panel seams across skins 1 through 5, verified clean sprite and relight cache clearing on initialization and visual or skin updates, and added unit test lockstep coverage for all 8 remapped hulls.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 295,
      versionTag = "v1.0.295 // BUILD #295",
      releaseDate = "Dec 11, 2026",
      headline = "Ship Sprite Sync Verification, Multi-Tone Skins, Immelmann FLIP & Exact Nozzle FX",
      badgeLabel = "NOZZLE & SYNC",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Re-Anchored Rear Nozzle Thrusters for All 8 Updated Starfighter Sprites: Aligned every ship's live exhaust plumes and hull-native flame colors directly to the exact rear engine nozzles of the newly replaced 8-ship artwork (4-nozzle twin inner and outboard wing-pod thrusters on Pulsar, and custom-measured tri-thruster arrays on Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) with sleek cruise sizing, smooth Afterburner expansion, calm seizure-safe breathing, and zero per-frame allocations.",
          "Verified 1:1 Ship Sprite Sync, Multi-Tone Skins & Clean Rift Core: Confirmed strict 1:1 decoding of all 8 canonical starfighter sprites in High Graphics mode with 4-role multi-tone skin recoloring across skins 1 through 5 preserving each central Rift Core and dark panel seams, complete sprite and relight cache flushing on visual or skin updates, unobstructed Rift Cores with zero overlay lines or opaque circles, and clean Low Graphics procedural fallback.",
          "Locked-In Vertical Immelmann FLIP & Classic Retro-Brake: Confirmed smooth retro-brake deceleration without abrupt reverse jumps alongside the 260 Flux (1.0 Flux drain floor) and persistent 15-second cooldown vertical Immelmann climb-and-roll turnaround with pre-allocated 3D foreshortening and shadow depth.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 294,
      versionTag = "v1.0.294 // BUILD #294",
      releaseDate = "Dec 11, 2026",
      headline = "Purge Old Ship Sprites & Lock New Authored 8-Ship Set",
      badgeLabel = "PURGE OLD SHIPS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Strict Authored Ship Allowlist & Old Sprite Purge in CI: Updated the build asset pipeline to keep only the 8 canonical starfighter sprites (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame, plus ship_10_3d fallback) in drawable-nodpi while automatically purging any legacy or duplicate ship_* files across drawable-nodpi, drawable, and all density buckets.",
          "Locked 1:1 Ship Sprite Decoding & Multi-Tone Skins: Removed legacy skin-drawable overrides from the ship decoder so High Graphics mode loads strictly the new 1:1 ship_<slug>_3d artwork (with ship_10_3d fallback only for Rift Frame), applies 4-role multi-tone skin recoloring across skins 1 through 5 preserving each central Rift Core and dark panel seams, flushes sprite and relight caches on visual/skin updates, and preserves clean Low Graphics procedural fallback.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 293,
      versionTag = "v1.0.293 // BUILD #293",
      releaseDate = "Dec 11, 2026",
      headline = "Full Ship Sprite Sync, Multi-Tone Skins, Immelmann FLIP & Nozzle FX",
      badgeLabel = "FULL SPRITE SYNC",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Full 1:1 Ship Sprite Sync & Complete Cache Invalidation: Verified strict 1:1 canonical sprite resolution across all 8 cosmic hulls (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) in High Graphics mode with crisp outlines, 4-role multi-tone skin recoloring across skins 1 through 5 preserving each central Rift Core and dark panel seams, complete drawable and relight cache flushing on visual or skin updates, and clean Low Graphics procedural fallback.",
          "Locked-In Vertical Immelmann FLIP & Retro-Brake Handling: Confirmed classic retro-brake deceleration with instant hull level-out and zero abrupt reverse jumps alongside the 260 Flux (1.0 Flux drain floor) / persistent 15-second cooldown vertical Immelmann climb-and-roll turnaround.",
          "Zero-Allocation 3D Flip Projection, Clean Rift Core & Aligned Rear Nozzles: Verified pre-allocated 3D climb/pitch foreshortening, roll, and shadow depth during maneuvers without rapid strobing, unobstructed central Rift Cores free of overlay lines or opaque circles, and sleek 1:1 nozzle-aligned rear thruster plumes with smooth Afterburner expansion.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 292,
      versionTag = "v1.0.292 // BUILD #292",
      releaseDate = "Dec 11, 2026",
      headline = "1:1 Ship Sprite Mapping, Multi-Tone Skins, Immelmann FLIP & Exact Nozzle Thrusters",
      badgeLabel = "1:1 SHIP SYNC",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "1:1 Canonical Ship Sprite Mapping & Multi-Tone Skins: Aligned all 8 starfighters 1:1 to their exact artwork files (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) in High Graphics mode with crisp outlines, 4-role multi-tone skin recoloring across skins 1 through 5 preserving each central Rift Core and dark panel seams, instant sprite and relight cache refresh, and clean Low Graphics procedural fallback.",
          "True Vertical Immelmann FLIP & Crisp Retro-Brake: Preserved classic retro-brake deceleration with instant hull level-out and zero sudden reverse jump, while keeping FLIP locked at 260 Flux (safe 1.0 Flux drain floor) and persistent 15-second cooldown driving a smooth 3D vertical climb-and-roll turnaround.",
          "1:1 Sprite-Aligned Rear Nozzle Thrusters & Clean Rift Core: Re-anchored every starfighter's rear thruster flames directly onto the new 1:1 sprite exhaust nozzles (twin, tri, quad, and 6-bank arrays) with smooth Afterburner expansion, true 3D climb/roll foreshortening and shadow depth, zero lines or opaque circles across the central Rift Core, nose, or wings, and zero per-frame render allocations.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 291,
      versionTag = "v1.0.291 // BUILD #291",
      releaseDate = "Dec 11, 2026",
      headline = "New Colorful Lightning & Rift Core Ship Sprites, Multi-Tone Skins & Zero Core Overlays",
      badgeLabel = "NEW CORE SPRITES",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "New Colorful Lightning & Rift Core Ship Sprites: Wired all 8 upgraded high-detail starfighter sprites at full crispness in High Graphics mode without blur halos or single-color washes, while keeping Low Graphics mode falling back cleanly to procedural hulls.",
          "4-Role Multi-Tone Ship Skin Mapping & Instant Cache Refresh: Upgraded Ship Skins 1 through 5 to preserve each ship's glowing central Rift Core and crisp dark panel seams while remapping gunmetal armor, primary plates, contrasting bevels, and neon lightning arcs into distinct multi-tone palettes and flushing sprite caches on every visual or skin update.",
          "Unobstructed Rift Core & Aligned Rear Nozzles: Removed opaque dark circles and line overlays from the central Rift Core, nose, and wings—keeping only a subtle, seizure-safe calm breathing core glow paired with rear exhaust plumes anchored cleanly to every new hull's engine nozzles.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 290,
      versionTag = "v1.0.290 // BUILD #290",
      releaseDate = "Dec 11, 2026",
      headline = "True Vertical Immelmann FLIP, Sprite-Aligned Nozzle Thrusters & 360 Spherical Close-Up",
      badgeLabel = "VERTICAL IMMELMANN",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "True Vertical Immelmann FLIP & Crisp Retro-Brake: Reworked the 260 Flux / 15-second cooldown FLIP maneuver into a pure vertical-plane Immelmann half-loop with inverted roll-out, steeper 3D vertical climb foreshortening, higher altitude lift, and deeper shadow separation—eliminating flat 2D turntable spin while keeping classic full-stop retro-brake behavior intact.",
          "Sprite-Exact Rear Nozzle Thrusters & Clean Nested Rift Core: Re-anchored every starfighter's rear thruster plumes directly onto its real exhaust nozzle bells across all 8 hulls (removing phantom center flames on twin- and quad-nozzle hulls), with sleek cruise flames that expand cleanly on Afterburner and a calm, seizure-safe central Rift Core nested cleanly inside each hull's reactor collar.",
          "360-Degree Spherical Hangar Close-Up Inspection: Upgraded the Hangar ship close-up to full multi-axis spherical drag rotation (both horizontal turn and vertical 360-degree pitch tilt, double-tap to reset) while keeping live hull animations continuous across Ship Skin switches with zero per-frame allocations.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 289,
      versionTag = "v1.0.289 // BUILD #289",
      releaseDate = "Dec 11, 2026",
      headline = "True 3D Perspective Turn & FLIP Motion, Aligned Thruster Plumes & Calm Rift Core",
      badgeLabel = "3D PERSPECTIVE FLIP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "True 3D Perspective Turn & Immelmann FLIP: Upgraded the 260 Flux / 15-second cooldown FLIP maneuver to a smooth 0.50-second 3D perspective turnaround with real 3D camera roll, pitch foreshortening, altitude lift, and projected shadow separation while keeping classic retro-brake stops intact.",
          "Aligned Rear Thruster Plumes Across All 8 Hulls: Anchored rear exhaust cones cleanly to each starfighter's engine nozzles with sleek proportional cruise flames that visibly expand in length and bloom during boost and afterburner flight.",
          "Seizure-Safe Layered Rift Core & Build 289 Lockstep: Kept the central Rift Core crisp and smoothly animated with zero hull line overlays or rapid strobing, locked version 1.0.289 across Gradle and the cumulative changelog, and verified full unit test coverage.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 288,
      versionTag = "v1.0.288 // BUILD #288",
      releaseDate = "Dec 11, 2026",
      headline = "Continuous Live Hangar Close-Up Animation Across Skin & Hull Switches",
      badgeLabel = "LIVE SKIN CLOCK",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Live Animation Preserved When Switching Ship Skins: Fixed a frame-clock state mismatch in the Hangar ship close-up so tapping any Ship Skin or switching starfighters keeps the ship's central Rift Core, thrusters, and gentle bank sway animating smoothly in place without ever freezing or requiring a toggle to Live Duel.",
          "Zero-Allocation Draw-Phase Frame Reads: Read the persistent frame clock directly inside the Hangar close-up Canvas draw pass for crisp, uninterrupted refresh-rate motion with zero extra layout churn.",
          "Build 288 Version Lockstep & Automated Audit: Locked version 1.0.288 across Gradle, the cumulative changelog, and unit test verification.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 287,
      versionTag = "v1.0.287 // BUILD #287",
      releaseDate = "Dec 11, 2026",
      headline = "Clean Layered Rift Core, Skin Separation, Zero Hull Line Overlays & 3D FLIP Perspective",
      badgeLabel = "LAYERED RIFT CORE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Zero Hull, Nose & Wing Line Overlays: Removed all straight, zig-zag, and crossbar line overlays drawn over ship noses, wings, and hulls so every starfighter silhouette and artwork detail reads cleanly.",
          "Clean Layered Central Rift Core & Calm Seizure-Safe Pulse: Rebuilt the central Rift Core layer with a recessed dark singularity center, smooth counter-rotating vortex bands, and calm gentle breathing scaled to each hull and Ship Skin with zero per-frame allocations and zero rapid strobing.",
          "Crisp Skin Separation & 3D FLIP Perspective Motion: Tightened central core and metallic seam protection across Ship Skins 1 through 5 without washing out multi-tone details, and added synchronized 3D roll, pitch foreshortening, and perspective skew during turns and Immelmann FLIP maneuvers.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 286,
      versionTag = "v1.0.286 // BUILD #286",
      releaseDate = "Dec 11, 2026",
      headline = "Clean Hangar Ship Close-Up (Halo Ring Removed) & Refined Header Fit Spacing",
      badgeLabel = "CLEAN CLOSE-UP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Halo-Free Hangar Ship Close-Up: Removed the Resonance Halo ring from the circular Hangar ship close-up preview so every hull's live animations, skins, and silhouette stand out cleanly with zero visual clutter.",
          "Refined Close-Up Fit & Header Spacing: Balanced the live close-up ship framing clear of both the top toggle pill and lower telemetry block across phones and tablets, and spaced the ship name, CHARGED badge, and Resonance readout with single-line ellipsis guards so labels never collide or overlap.",
          "Build 286 Lockstep & Automated Verification: Locked version 1.0.286 across Gradle and the cumulative changelog with automated consistency test coverage.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 285,
      versionTag = "v1.0.285 // BUILD #285",
      releaseDate = "Dec 11, 2026",
      headline = "Seizure-Safe Calm Ship Hulls, Fluid Core/Accent/Lightning FX, 3D Immelmann FLIP & Close-Up Polish",
      badgeLabel = "CALM HULL FX",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Seizure-Safe Calm Hulls & Shield Transitions: Eliminated rapid high-frequency strobing and sharp brightness flickers across all eight ships, thruster plumes, the Hex Emergence Shield fade-out, proximity mines, and wing lightning, keeping hulls calm and steady with only slow gentle breathing.",
          "Lively Swirling Rift Cores & Fluid Rift/Flux Lightning: Focused live ship motion into smooth counter-rotating central Rift Core rings, steady hull accent channels, and graceful traveling-wave Rift and Flux lightning arcs across all eight playable hulls and all five Ship Skins with zero per-frame allocations.",
          "3D Immelmann FLIP Elevation, Retro Brake & Drag-Safe 360-Degree Close-Up: Added explicit half-loop climb tracking for the 260 Flux / 15-second cooldown Immelmann FLIP alongside classic retro-brake stops, and guarded Hangar 360-degree ship rotation against accidental taps while keeping the target hull label-free.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 284,
      versionTag = "v1.0.284 // BUILD #284",
      releaseDate = "Dec 10, 2026",
      headline = "Retro Brake Restoration, 3D Immelmann FLIP Arc, Clean Ship Close-Up & Target Label Cleanup",
      badgeLabel = "IMMELMANN & CLOSE-UP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Classic Retro Brake & True 3D Immelmann FLIP Arc: Restored crisp retro-brake momentum control independent of FLIP, and upgraded the 260 Flux / 15-second cooldown FLIP maneuver into a smooth 3D Immelmann half-loop that climbs, rolls, and arcs gracefully into reverse instead of snapping backwards instantaneously.",
          "2.5D Immelmann Depth Rendering Across All 8 Hulls: Added zero-allocation altitude scale lift, dynamic ground-shadow separation, and specular wing-ridge roll glints during steep banking and Immelmann loops across all eight ships and all skins while honoring Low Graphics mode.",
          "Interactive 360-Degree Hangar Close-Up & Clean Target Hull: Fixed Hangar ship inspection to open cleanly into an aperture-fitted live-animated 360-degree draggable Close-Up with effortless toggling to Live Duel, and removed the floating text label above the tactical target hull.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 283,
      versionTag = "v1.0.283 // BUILD #283",
      releaseDate = "Dec 10, 2026",
      headline = "FLIP Maneuver Hardening, All-8-Hull FX Audit & Version Lockstep Verification",
      badgeLabel = "FLIP & 8-HULL FX",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "FLIP Maneuver Safeguards & Death Cleanup: Hardened the 180-degree FLIP maneuver (260 Flux cost, 0.45-second rotation sweep, persistent 15-second cooldown) so active flip timers clear cleanly across all elimination paths while the 15-second cooldown continues ticking uninterrupted through respawn.",
          "All-8-Ship & All-Skin Live Hull FX Lock-In: Verified zero-allocation reactive thruster plumes, swirling central Rift Core rings, and bespoke hull accents across all eight playable ships (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) and all skins in both standard and Low Graphics modes.",
          "Automated Build Audit & Changelog Lockstep: Added full automated unit and Canvas rendering tests covering FLIP Flux guards, Safe Zone blocking, 15-second persistent cooldown, 180-degree roll kinematics, all-8-hull live FX rendering, and cumulative BUILD #1 through BUILD #283 changelog integrity.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 282,
      versionTag = "v1.0.282 // BUILD #282",
      releaseDate = "Dec 10, 2026",
      headline = "Live Hull Animations for All 8 Ships Across All Skins & FLIP 180-Degree Maneuver",
      badgeLabel = "ALL-HULL FX & FLIP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Live Hull Animations Across All 8 Ships & All Skins: Extended zero-allocation live hull FX to every playable ship (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) across all five Ship Skins in Hangar previews and active Arena combat, with hull-tailored rear thruster plumes, counter-rotating central Rift Core rings, and bespoke prow and wing energy effects.",
          "New 180-Degree FLIP Combat Maneuver: Added a dedicated FLIP cockpit button beside Overcharge that spends 260 Flux on a persistent 15-second cooldown to execute a rapid 0.45-second 180-degree Immelmann turn with 2.5D roll animation, reverse velocity impulse, and real-time cooldown progress ring.",
          "2.5D Roll & Low-Graphics Parity: Added lateral foreshortening during banking and FLIP rolls alongside lightweight 2-pass Low Graphics thruster and core rendering with zero per-frame Canvas allocations.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 281,
      versionTag = "v1.0.281 // BUILD #281",
      releaseDate = "Dec 10, 2026",
      headline = "Enlarged Live-Animated Hangar Ship Close-Up & Pulsar Live Hull FX Wiring",
      badgeLabel = "PULSAR CLOSE-UP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Enlarged Live-Animated Hangar Close-Up: Replaced the compact static Hangar close-up image with a large, zero-allocation live Canvas preview (174dp on phones, 208dp on tablets) animated smoothly at screen refresh rate so Pulsar's tri-thruster plasma plumes, swirling central Rift Core, twin-prong rail-laser prow arcs, and active Resonance Halos animate live right inside the Overwatch lens.",
          "Hangar Mini-Rift Pulsar FX Wiring: Connected each inspected hull's live velocity and Phase Dash state into the Hangar mini-Rift duel renderer while keeping the Stock Fish tactical target clean so Pulsar's thruster plumes, Rift Core surge, and rail-laser sparks respond dynamically in real time.",
          "Live Arena Combat Pulsar FX Integration: Wired real-time flight speed, Afterburner, Hyper Surge, Phase Dash, and Phase Shield state into active arena rendering so Pulsar's tri-thruster exhaust, swirling central core, and forward rail arcs react dynamically during live combat and Hub Overwatch.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 280,
      versionTag = "v1.0.280 // BUILD #280",
      releaseDate = "Dec 10, 2026",
      headline = "Pulsar Sprite Auto-Filing Pipeline & Zero-GC Live Pulsar Hull FX",
      badgeLabel = "PULSAR HULL FX",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Automatic Pulsar 3D Sprite Pipeline: Added an explicit asset-filing mapping so uploaded 1796947609896 artwork (loose or archived) automatically strips black backgrounds, centers on a 256x256 canvas, rotates nose-up art 90 degrees clockwise to nose-right, exports lossless ship_pulsar_3d.webp, and cleans up the source upload.",
          "Zero-Allocation Live Pulsar Hull FX: Added pre-allocated Canvas rendering for Pulsar featuring speed- and afterburner-reactive rear tri-thruster plasma plumes, a swirling counter-rotating violet-cyan central Rift Core ring that surges during Phase Shield or Afterburner, and twin-prong forward rail-laser energy channels with crackling gap sparks.",
          "Low-Graphics Parity & Version Lockstep: Added simplified 2-pass thruster plumes and a lightweight central core ring when Low Graphics mode is active, kept all existing renderer callers source-compatible, and verified full BUILD #1 through BUILD #280 changelog and Canvas test coverage.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 279,
      versionTag = "v1.0.279 // BUILD #279",
      releaseDate = "Dec 10, 2026",
      headline = "Multi-Tone Ship Skins, Stock Fish Tactical Target Hull & Hangar UX Refinement",
      badgeLabel = "SKINS & STOCK FISH",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Multi-Tone Color-Separated Ship Skins: Upgraded all five Ship Skins (Obsidian Ice-Cyan, Sovereign Solar Gold, Rift Singularity Violet, Crimson Forge Anodized, and Cryo-Titanium Stealth) to separate metallic armor plating, primary colored panels, and contrasting secondary trims so hulls retain sharp depth, recessed seams, and glowing central Rift Cores instead of flat single-color washes.",
          "Stock Fish Tactical Target Hull Restored: The Hangar and Conduit live mini-duel now pits your inspected hull against the dedicated Stock Fish tactical target hull with a crisp overhead label, training pulse bolts, and centered Kill Finisher bursts directly on target.",
          "Hangar Readability, Auto-Close-Up & One-Tap Actions: Raised Hangar and Weapon Intel typography to at least 9.0sp, highlighted Rift Frame with a violet 100-PT BUILDER accent, added an ENTER RIFT > shortcut beside CHARGED, auto-switched to Close-Up when previewing skins or halos, and added a 1-tap VS CHARGED button in Compare.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 278,
      versionTag = "v1.0.278 // BUILD #278",
      releaseDate = "Dec 10, 2026",
      headline = "Zero-GC Bounce Trajectory, PBR Relight Fast-Path & Combat FPS Optimization",
      badgeLabel = "FPS & ZERO-GC TRAJ",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Zero-Allocation Aim Trajectory & Plasma Shield Aura: Rebuilt ricochet and Phase Rift warp preview calculations to reuse pooled trajectory buffers and primitive raycast scratch state, and eliminated per-tick target list copies inside the Plasma Shield corona so intense firefights stay silky-smooth.",
          "Faster 2.5D Sprite Relighting & Overwatch Light Budgeting: Raised the dynamic relight fast-path cutoff so unlit sprites skip unnecessary shader passes and redundant paint mutations, capped wide Hub Overwatch scenes to 8 point lights, and culled tiny sub-pixel wing plumes and obstacle sparks when zoomed all the way out.",
          "Adaptive 60Hz Frame-Pacing Fallback: When Max Refresh Rate is enabled and sustained combat dips below 68 FPS, rendering now smoothly steps down to steady 60Hz pacing to eliminate thermal stutter and automatically recovers once frame stability returns.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 277,
      versionTag = "v1.0.277 // BUILD #277",
      releaseDate = "Dec 10, 2026",
      headline = "Telemetry Error Detail Diagnostics & 5Hz / 6-Sector Bot Peripheral Pacing",
      badgeLabel = "TELEMETRY & 5HZ BOTS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Explicit Telemetry Upload Error Diagnostics: Google Drive telemetry webhook failures now classify and report exact diagnostic error strings (including ERR: UNAUTHORIZED, HTTP 403, HTTP 404, and ERR: QUOTA_PAUSED) instead of generic retry prompts while keeping Live Resonance, leaderboard, and progression sync untouched.",
          "Zero-Allocation 5Hz / 6-Sector Bot Peripheral Pacing: Added a 6-bit primitive peripheral sector threat mask to the 0.20-second (5 Hz), 60-degree 6-sector bot scanning cadence so AI pilots track peripheral threats smoothly without resetting committed aim or maneuver focus locks.",
          "Cumulative Audit & Version Lockstep: Verified dynamic version lockstep, full BUILD #1 through BUILD #277 changelog preservation, telemetry response classification, and zero-allocation bot scan cadence across the full test suite.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 276,
      versionTag = "v1.0.276 // BUILD #276",
      releaseDate = "Dec 10, 2026",
      headline = "RIFT AI & Tactical Codex Sync, 0.20s 6-Sector Bot Attention Pacing & Replay/Leave Polish",
      badgeLabel = "AI & CODEX SYNC",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Zero-GC 0.20s 6-Sector Bot Peripheral Pacing: AI pilots now sweep peripheral threats across six 60-degree sectors on a smooth 0.20-second cadence while maintaining steady focus-lock decision windows, eliminating frame-to-frame micro-jitter while preserving honest 100-point hull parity.",
          "RIFT AI & Tactical Codex Ground-Truth Sync: Updated #rift-ai knowledge and Tactical Codex cards to accurately document all 8 cosmic hulls at 100-point parity, The Conduit 10-mission solo floor progression, clickable Daily Directives Overwatch mission briefs, true Leave Rift conditional penalty readouts, the 3.5-second Pre-Match Objective Splash, and Post-Match Kudos, Pilot Stats, Play Again, and Return to Hub.",
          "Clean Exit & Replay State Lockstep: Verified Leave Rift and Play Again transitions keep match membership, objective splash countdowns, post-match summary visibility, and Kudos commendation state synchronized with zero per-frame allocations.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 275,
      versionTag = "v1.0.275 // BUILD #275",
      releaseDate = "Dec 10, 2026",
      headline = "Post-Match Kudos, Complete Video Match Flow & Smooth Remote Sync Deduplication",
      badgeLabel = "POST-MATCH KUDOS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "One-Tap Post-Match Kudos Commendations: The post-match Pilot Stats table now includes an accessible KUDOS button beside every other pilot so you can commend standout teammates or rivals once per match with immediate confirmation toast, while PLAY AGAIN cleanly resets commendations and restarts the match.",
          "Smoother Remote Pilot Motion & Ongoing-Sector Rejoin: Unchanged remote kinematic heartbeats now refresh presence without resetting Hermite interpolation progress or snapping ships backward, and ongoing-sector rejoin restores the active arena seed, match clock, bots, Playfield Rifts, and crates seamlessly.",
          "Complete Match Flow & True Leave-Rift Exit Verified: Preserves the non-blocking 3.5-second Pre-Match Objective Splash across all modes, standout post-match awards (Most Eliminations, Most Damage, Top Resonance), and clean Leave-Rift Hub exit with dynamic team abandonment penalty callouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 274,
      versionTag = "v1.0.274 // BUILD #274",
      releaseDate = "Dec 10, 2026",
      headline = "True Leave-Rift Exit & Penalty Callout, Pre-Match Objective Splash & Post-Match Play Again Summary",
      badgeLabel = "LEAVE & PLAY AGAIN",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "True Leave-Rift Exit & Clear Penalty Callout: Tapping LEAVE RIFT from the In-Rift Hub pop-up now cleanly exits your active match back into the Rift Hub, syncs your Hub presence immediately, and shows the exact conditional penalty right on the button and exit toast (early team abandonment penalty only when leaving an active team ranked match with other real pilots, or explicit no-penalty exit for solo, free-for-all, and practice).",
          "Non-Blocking Pre-Match Objective Splash: Deploying into any Ranked Rift, Custom Rift, or Conduit mission now flashes a crisp 3.5-second centered objective card with the mode title, clear 1-line win condition, and live engaging countdown without blocking flight controls.",
          "Upgraded Post-Match Summary With Pilot Stats & Play Again: Match conclusion now features standout callout pills (Most Eliminations, Most Damage, Top Resonance), a toggleable Pilot Stats table (Pilot, Hull, K/D, Damage, Resonance), and instant PLAY AGAIN or RETURN TO HUB actions.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 273,
      versionTag = "v1.0.273 // BUILD #273",
      releaseDate = "Dec 9, 2026",
      headline = "The Conduit, Clickable Daily Directives Overwatch Brief, Pilot Dossier & HUD Polish",
      badgeLabel = "CONDUIT & DIRECTIVES",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Clickable Daily Directives Overwatch Brief: Every Daily Directive card in the Resonance Conduit bay now opens a plain-English mission brief right in the center Overwatch display showing the slot progress, Shard reward, objective overview, and in-match tips while keeping CLAIM and REROLL controls independent.",
          "The Conduit Solo Progression & Floor Lock Verified: Confirmed the 10-mission zero-PvP-risk solo track protects rookies with up to 100 overall Resonance floor (+10 per mission) and 20 per-ship floor (+2 per mission), grants veterans above 100 Resonance a one-time permission clear with zero farming, and keeps replays reward-free.",
          "Pilot Dossier Readability & Combat HUD Polish: Standardized remaining Dossier service-record and telemetry sub-labels to 9.0sp+ for crisp phone legibility while preserving the 0.8x default playfield zoom, compact joystick-safe Squadron stack, draggable bottom-center minimap, and 1:1 buff bar icon parity.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 272,
      versionTag = "v1.0.272 // BUILD #272",
      releaseDate = "Dec 9, 2026",
      headline = "Buff Bar Icon Parity, Clean Multi-Shot Readout, Overcharge Timer Removal & HUD Frame-Pacing Polish",
      badgeLabel = "BUFF BAR & PACING",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "1:1 Buff Bar Icon Parity & Clean Multi-Shot Readout: Upgraded the static buff pill to render baked buff artwork directly at crisp 16dp with high-quality filtering so every badge matches its pickup icon 1:1, dropped the noisy shot-count suffix from MULTI, and kept the pill completely hidden when no persistent buffs are active.",
          "Removed Redundant Overcharge Countdown Pill: Cleared the extra floating Overcharge timer badge above the buff bar so the bottom HUD stays clean and unobstructed during combat.",
          "Smoother HUD Frame Pacing: Removed tap-enlarge spring animation churn from the buff bar, switched static buff badges to skip unnecessary combat-frame recompositions, and replaced wall-clock lookups across HUD pulse effects with deterministic tick-driven phasing.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 271,
      versionTag = "v1.0.271 // BUILD #271",
      releaseDate = "Dec 9, 2026",
      headline = "0.8x Default Playfield Zoom & Compact Left-Joystick-Safe Squadron Stack",
      badgeLabel = "0.8X ZOOM & STACK",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "0.8x Default Playfield Zoom: Changed the default arena camera zoom from 1.0x to 0.8x for wider tactical situational awareness right out of the hangar, preserving your custom zoom adjustments (0.35x to 2.20x) across sessions and cleanly restoring 0.8x on layout or full calibration resets.",
          "Compact Left-Joystick-Safe Squadron Stack: Slimmed allied teammate cards to 118dp wide with tight vertical padding and spacing positioned cleanly above the left flight stick path with smooth scrolling when needed, eliminating accidental thumb overlap while keeping every teammate readout phone-readable.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 270,
      versionTag = "v1.0.270 // BUILD #270",
      releaseDate = "Dec 9, 2026",
      headline = "Floating Draggable Bottom-Center Minimap, Top-Left Hub/Ship Cluster & Compact Paid-Shard Wings",
      badgeLabel = "FLOATING MINIMAP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Floating 0.8x Draggable Bottom-Center Minimap & Hide Toggle: Replaced the top-left corner minimap with a compact 0.8x circular tactical radar anchored at bottom center that you can drag anywhere on screen (position persists across matches and resets with layout reset) and show or hide anytime via the MINIMAP toggle inside the In-Rift Hub pop-up.",
          "Clean Top-Left Hub, Ship & Resonance Cluster: Moved the winged Rift Hub crest to the top-left corner with your Live Resonance and overall K/D directly beneath it, and placed the Change Ship button immediately to its right with your active Ship Resonance and per-ship K/D neatly aligned underneath.",
          "Compact Paid-Shard-Only Side Wings: Restricted flowing smoke plumes and wispy branching lightning exclusively to the paid Rift Shard hull skin—never on default or Live Resonance reward skins—halving plume length and anchoring emitters at the outer wingtips so they sweep gracefully outward from the flanks without obscuring the hull.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 269,
      versionTag = "v1.0.269 // BUILD #269",
      releaseDate = "Dec 8, 2026",
      headline = "Side-Swept Paid Shard Wings (Playfield & Hangar), Corner-Fill Slide-Out Minimap & Exact Hub Crest",
      badgeLabel = "SIDE WINGS & RADAR",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Side-Swept Paid Rift Shard Nanocore Wings (Arena & Hangar): Re-anchored paid skin wing emitters directly onto the left and right hull flanks so wispy feathered smoke plumes and branching lightning tendrils flare laterally outward with a ~32-degree backward starfighter wing sweep—live in arena combat, Hangar mini-rift duels, and static hull close-up inspection.",
          "Corner-Fill Slide-Out Tactical Minimap: Refitted the top-left circular minimap flush into the screen corner with zero dead corner gap; tapping now smoothly slides the full circular minimap outward at true 1:1 scale instead of zooming and slides cleanly back on second tap or after 3.5 seconds.",
          "Exact Winged Vortex Rift Hub Crest: Replaced the custom-drawn Hub button below SHIP and the In-Rift Hub pop-up emblem with the exact live-animated winged Rift vortex crest on an edge-free 48dp+ touch target.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 268,
      versionTag = "v1.0.268 // BUILD #268",
      releaseDate = "Dec 8, 2026",
      headline = "Always-On Corner Minimap, Winged Hub Crest, In-Rift Hub Pop-Up & Paid Shard Wings",
      badgeLabel = "HUB POP-UP & RADAR",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Always-On Top-Left 1/3-Circle Corner Minimap: Removed the legacy bottom-center circular radar, hide toggle gating, and outer corner Flux arc so the top-left 120-degree minimap stays always on and vividly populated with arena bounds, range rings, crosshairs, Safe Zone, Playfield Rifts, mode objectives, and ship blips using zero per-frame allocations.",
          "Winged Orbital Rift Hub Crest & In-Rift Hub Pop-Up: Replaced the Hub button below SHIP with a winged gold-and-slate orbital crest opening a translucent obsidian In-Rift Hub pop-up featuring a conditional LEAVE RIFT button (showing dynamic Live Resonance deduction only in active team ranked matches with other real human pilots) and quick in-rift toggles for Playfield Scale, Ship Flux Ring, Screen Edge Flux Glow, Bottom Flux Bar, and Music.",
          "Vivid Paid Rift Shard Flowing Nanocore Wings: Enhanced feathered smoke/plasma wing plumes and branching jagged lightning arcs across all 5 Rift Shard skins with zero-allocation rendering in both live arena play and Hangar/Overwatch previews.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 267,
      versionTag = "v1.0.267 // BUILD #267",
      releaseDate = "Dec 8, 2026",
      headline = "Paid Rift Shard Flowing Nanocore Wings (Smoke Plumes & Lightning), Corner Minimap & Rift Hub Orb",
      badgeLabel = "WINGS & RADAR PASS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Flowing Nanocore Wings for Equipped Rift Shard Skins: Added zero-allocation feathered smoke/plasma wing plumes and wispy branching lightning filaments trailing behind rear wing-root emitters beneath active non-cloaked hulls for all 5 paid skin palettes (Obsidian Ice-Cyan, Sovereign Solar Gold, Rift Singularity Violet, Crimson Forge Anodized, and Cryo-Titanium) while keeping hull silhouettes and central Rift Cores sharp on top.",
          "Refined 120-Degree Corner Minimap & Circular Rift Hub Orb: Maximized the centered circular arena projection inside the top-left 1/3-circle dome with zero per-frame Canvas allocations and verified the 48dp circular obsidian and cyan-gold Rift Hub orb button cleanly below SHIP without overlapping telemetry rows.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 266,
      versionTag = "v1.0.266 // BUILD #266",
      releaseDate = "Dec 8, 2026",
      headline = "Live Working Ship Skins (Dedicated Overlays, Silhouette-Preserving Recolor & Cache Flush)",
      badgeLabel = "LIVE SHIP SKINS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Instant Ship Skin Switching & Cache Invalidation: Updating your active Ship Skin now immediately flushes cached ship sprites and 2.5D relighting bundles so Obsidian Ice-Cyan, Sovereign Solar Gold, Rift Singularity Violet, Crimson Forge Anodized, and Cryo-Titanium skins take effect live across the Hangar, HUD, and arena.",
          "Dedicated Skin Drawable Support & Silhouette-Preserving Color Layer: Authored ship rendering now checks for dedicated per-skin drawables first and applies a midtone-focused metallic color layer when falling back to the base hull—keeping transparent silhouettes, dark panel seams, and bright central Rift Core highlights intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 265,
      versionTag = "v1.0.265 // BUILD #265",
      releaseDate = "Dec 8, 2026",
      headline = "Top-Left 1/3-Circle Corner Minimap Alignment & Circular Rift Hub Orb Button",
      badgeLabel = "RADAR & HUB ORB",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Centered 120-Degree Corner Minimap Projection: Inscribed the circular arena cleanly inside the top-left 1/3-circle dome with aligned concentric range rings, crosshairs, Safe Zone, Playfield Rifts, mode objectives, ship blips, outer Flux arc, and cached Canvas paths/rects for zero per-frame allocations.",
          "Restored Circular Rift Hub Orb Button: Replaced the plain text HUB chip with a 48dp circular obsidian and cyan-gold orbital ring Rift Hub emblem featuring an inner hexagonal portal core and crisp HUB sub-label nested cleanly below SHIP without overlapping telemetry rows.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 264,
      versionTag = "v1.0.264 // BUILD #264",
      releaseDate = "Dec 8, 2026",
      headline = "Stasis Breach Unit Test Match-Joined State Fix & Green CI Suite Lockstep",
      badgeLabel = "TEST FIX & CI GREEN",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Stasis Breach Test Live-Match Alignment: Updated the Stasis Breach capture and breakout verification test to enter the joined-match simulation state before stepping projectile collisions so automated verification runs cleanly end-to-end.",
          "Build #264 Version Lockstep & Cumulative History Check: Added full Build #1 through Build #264 changelog integrity and version lockstep coverage while preserving all Build #260-#263 Overcharge, Squadron voice, and HUD features untouched.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 263,
      versionTag = "v1.0.263 // BUILD #263",
      releaseDate = "Dec 8, 2026",
      headline = "Overcharge Timing Tune (15s Active Burst, 45s Persistent Cooldown) & RIFT AI Knowledge Sync",
      badgeLabel = "OVERCHARGE 15S/45S",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Snappier 15s / 45s Overcharge Cadence: Tuned Overcharge from 30s active / 180s cooldown to a crisp 15s active burst with a 45s persistent cooldown while preserving +15% base stats, -50% passive Flux regeneration, and anti-cheese cooldown persistence across death and respawn.",
          "Synced Combat-Arc Countdown Rings & RIFT AI Ground Truth: Updated the right-joystick OVERCHARGE button's active and cooldown radial progress arcs to 15s and 45s, updated activation callouts to 15S, and documented Overcharge mechanics in #rift-ai.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 262,
      versionTag = "v1.0.262 // BUILD #262",
      releaseDate = "Dec 8, 2026",
      headline = "Overcharge Tactical Ability (+15% Base Stats for 30s, -50% Flux Regen & Persistent 180s Cooldown)",
      badgeLabel = "OVERCHARGE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Overcharge Tactical Ability: Added an activatable 30-second Overcharge burst that amplifies your starfighter's Max Flux, base Flux recharge, top speed, afterburner speed, thrust acceleration, turn responsiveness, primary weapon damage, and secondary/bomb damage by +15%, while reducing passive Flux regeneration by -50% for high-stakes risk/reward play.",
          "Anti-Cheese 180s Persistent Cooldown: Overcharge carries a 3-minute cooldown that continues ticking down through elimination and respawn—being destroyed ends the active 30s burst immediately without resetting the remaining cooldown.",
          "Combat-Arc Overcharge Ring, Hull Aura & HUD Badge: Added a dedicated circular OVERCHARGE button on the right-joystick combat arc with bright cyan-gold ready styling, a golden-amber 30s countdown ring, a dimmed locked cooldown timer, a pulsing cyan-gold overdrive aura around overcharged hulls, and a compact active HUD countdown badge.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 261,
      versionTag = "v1.0.261 // BUILD #261",
      releaseDate = "Dec 8, 2026",
      headline = "Squadron Voice Status Indicator & Rift Leaderboard Column Headers",
      badgeLabel = "VOICE STATUS & HEADERS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Squadron Voice Status Indicator: Added a single-line voice status readout (VOICE: ACTIVE, VOICE: MUTED, or VOICE: DEAFENED) directly above the in-match Squadron Mute and Deafen controls so you can confirm your voice state at a glance.",
          "Rift Leaderboard Column Headers: Added crisp, color-coded PILOT / HULL, K/D, and RESONANCE column headers directly below the Rift Leaderboard divider so team splits and solo rankings stay neatly aligned across every row.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 260,
      versionTag = "v1.0.260 // BUILD #260",
      releaseDate = "Dec 8, 2026",
      headline = "In-Match Squadron Mute & Deafen Controls, Compact Larger-Text Squadron Cards & Phone-Readable HUD",
      badgeLabel = "SQUADRON VOICE & HUD",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "In-Match Squadron Voice Controls: Added quick-access MUTE/UNMUTE and DEAFEN/UNDEAFEN buttons directly above the in-match Squadron list whenever you fly with a Squadron, and removed the unused voice chat section from Subspace Comms.",
          "Compact Larger-Text Squadron Cards: Narrowed the Squadron flux stack to 138dp with larger callsigns, Resonance readouts, ship labels, and thicker Flux bars so teammates remain easy to read without crowding the left flank.",
          "Balanced Phone-Readable HUD Typography: Scaled up the top mode banner, Rift Control tug-of-war bar, top-left corner radar controls, kill-feed rows, bottom Flux bar, and static upgrade badge for clear readability on handheld screens.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 259,
      versionTag = "v1.0.259 // BUILD #259",
      releaseDate = "Dec 8, 2026",
      headline = "Nanites Weapon Graphic, 1/3-Circle Corner Radar, Static Buff Pill & Larger Leaderboard Text",
      badgeLabel = "NANITES & RADAR HUD",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Nanites Weapon Graphic & Clean Weapon Roster: Assigned the authored Ion Needler 3D weapon emblem to Nanites across Umbra and the Rift Frame drydock, retired the duplicate Ion Needler entry, and normalized legacy saved Frame loadouts directly to Nanites.",
          "1/3-Circle Top-Left Radar & Control Swap: Expanded the top-left corner radar into a true 120-degree 1/3-circle dome showing the arena ring, Safe Zone, Playfield Rifts, mode objectives, and ship blips, while moving the SHIP button to the top rim and HUB to the lower rim.",
          "Single Static-Only Buff Pill: Consolidated active persistent ship upgrades (Multi, Bounce, Overclock, Thrust, Agility, Recharge, Max Flux, Aegis, Magnet, and EMP Lock) into one clean glass pill that stays hidden when empty and excludes temporary attack charges.",
          "Larger Rift Leaderboard Text: Scaled up Rift Leaderboard titles, team headers, callsigns, hull labels, K/D counters, and Resonance readouts with generous row padding for effortless at-a-glance readability.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 258,
      versionTag = "v1.0.258 // BUILD #258",
      releaseDate = "Dec 7, 2026",
      headline = "Expandable Top-Left Corner Radar, Per-Ship K/D, In-Place Quick-Ship Bar & Rift Leaderboard",
      badgeLabel = "CORNER RADAR & LEADERBOARD",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Expandable Top-Left Corner Radar: Anchored a tap-to-expand quarter-circle corner radar in the top-left HUD that scales smoothly outward and auto-collapses after 3.5 seconds, with curved rim controls for HUB, SHIP, Overall Resonance + Overall K/D, and Ship Resonance + Per-Ship K/D.",
          "Per-Ship K/D Tracking & Persistence: Added per-hull elimination and death counters stored locally per pilot and updated live in combat, displayed in gold directly alongside your active hull Resonance.",
          "In-Place Quick-Ship Bar: Tapping the top-left SHIP button opens a centered top hull picker with all 8 starfighters so you can switch hulls instantly at full Flux without leaving your active Rift.",
          "Kill-Feed Rift Leaderboard: Made the top-right kill feed tappable to open a translucent mode-specific Rift Leaderboard showing live match scores, timers, team splits or solo rankings, callsigns, hulls, K/D, and Resonance.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 257,
      versionTag = "v1.0.257 // BUILD #257",
      releaseDate = "Dec 7, 2026",
      headline = "Live-Reactive Static Current-Ship Sprite Icon in Top-Left HUD Ship Badge",
      badgeLabel = "HUD SHIP REACTIVITY",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Instant Ship & Skin HUD Reactivity: Passed active ship ID, active hull skin style, visual forge revision, and frame tick directly into the top-left HUD pill so the static 20dp ship sprite badge immediately updates whenever you switch ships, swap skins, or customize Rift Frame mid-match with zero per-frame allocations.",
          "Consistent Active Ship Visibility: Kept the crisp static current-ship sprite visible inside both the quick-change Ship button and the locked-match ship badge alongside Ship Resonance and K/D telemetry.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 256,
      versionTag = "v1.0.256 // BUILD #256",
      releaseDate = "Dec 7, 2026",
      headline = "Static Current-Ship Sprite Icon in Top-Left HUD Ship Badge",
      badgeLabel = "HUD SHIP SPRITE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Static Current-Ship HUD Icon: Replaced the generic swap arrows inside the top-left HUD ship badge with a crisp, static sprite of the exact starfighter you are currently flying—including your active ship skin and custom Rift Frame visual recipe—memoized for zero per-frame allocations.",
          "Always-Visible Active Hull Readout: Kept the static ship sprite icon visible inside the top-left HUD pill both when quick ship switching is unlocked and during ship-locked competitive modes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 255,
      versionTag = "v1.0.255 // BUILD #255",
      releaseDate = "Dec 7, 2026",
      headline = "Unified Emerald-to-Amber-to-Crimson Flux Ring Colors Across Ships, Minimap & Screen Edge",
      badgeLabel = "FLUX RING COLORS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Smooth On-Ship Flux Ring Blending: Replaced the stepped cyan and blue color buckets on player and allied ship Flux rings with continuous zero-allocation Emerald Green (high Flux) -> Amber (mid Flux) -> Crimson Red (low Flux or idle drain) interpolation matching the Screen-Edge Flux Glow.",
          "1:1 Minimap Flux Ring Parity: Updated the circular radar minimap Flux ring (both AGSL shader and Canvas fallback arcs) to use the exact same Emerald-to-Amber-to-Crimson progression so your ship ring, minimap ring, and screen-edge glow stay visually synchronized at every Flux level.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 254,
      versionTag = "v1.0.254 // BUILD #254",
      releaseDate = "Dec 7, 2026",
      headline = "Independent Bottom Flux Bar Toggle in Helm Systems for Modular Flux Indicators",
      badgeLabel = "BOTTOM FLUX TOGGLE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Independent Bottom Flux Bar Toggle: Added a persisted Bottom Flux Bar toggle in Helm Systems (Controls -> HUD Layout & Sizing) so pilots can independently show or hide the unified bottom Flux bar when the minimap is hidden.",
          "Zero-Height Clean Omission: When the minimap is hidden and the Bottom Flux Bar is toggled off, the bottom Flux bar collapses cleanly to 0dp so pilots can fly with just the circular Ship Flux Ring, Screen-Edge Flux Glow, or any custom combination.",
          "Full Persistence & Layout Reset: Saved the Bottom Flux Bar preference alongside other HUD toggles and wired it to reset cleanly back to ON whenever HUD layout offsets or all settings are reset.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 253,
      versionTag = "v1.0.253 // BUILD #253",
      releaseDate = "Dec 7, 2026",
      headline = "90% Screen Startup Briefing & Enlarged Hub Guided Tutorial Text",
      badgeLabel = "SPLASH & GUIDE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "90% Screen Startup Welcome Briefing: Expanded the startup Quick Pilot Briefing stage to fill roughly 90% of the viewport with centered scrollable content and proportionally enlarged title, kicker, briefing bullets, and Skip / Tutorial buttons for effortless readability on phones and tablets.",
          "Enlarged Hub Guided Tutorial Coachmark: Widened the 6-step Hub Guided Tutorial card within safe viewport margins and scaled up the step indicator, gold headline, 5-line body explanations, and Back / Skip to Flight / Next action button labels on full 48dp touch targets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 252,
      versionTag = "v1.0.252 // BUILD #252",
      releaseDate = "Dec 6, 2026",
      headline = "Circular Flux Rings on Allied Ships, 1/2-Screen Between-Round Announcements & Match-End Summary Screen",
      badgeLabel = "ROUND & MATCH END",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Circular Allied Flux Rings: Replaced the floating rectangular Flux bar above friendly teammates with the same zero-allocation circular plasma Flux arc ring used on your own ship whenever the Ship Flux Ring setting is enabled.",
          "Half-Screen Between-Round Announcements: Expanded round-end announcements into a bold centered tactical card displaying the round winner, series scoreline, live next-round countdown, and progress bar while suppressing overlapping top-center banners.",
          "Dedicated Match-End Summary Screen: Added a full Match-End Summary overlay across Rift Skirmish, Syndicate Wars, Stasis Breach, Rift Control, Fracture, Rift Ignition, Flux Core, and timed Sector Convergence matches showing Victory or Concluded status, final scoreline, personal K/D, ship flown, Live Resonance, and Continue / Rift Hub actions.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 251,
      versionTag = "v1.0.251 // BUILD #251",
      releaseDate = "Dec 6, 2026",
      headline = "Compact Top-Left HUD Pill Fix with Two-Row Live Resonance, Hub, Change Ship, Ship Resonance & Gold K/D",
      badgeLabel = "COMPACT TOP HUD",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Compact Top-Left HUD Anchoring: Fixed the top-left combat HUD pill so it wraps tightly to its content in the top-left corner instead of stretching across the full width of the screen.",
          "Clean Row 1 Layout: Paired Live Account Resonance with its Resonance crest icon on the left, a crisp 20dp gap in the middle, and the compact cyan-and-slate HUB button on the right with full touch sizing.",
          "Clean Row 2 Telemetry: Placed the quick Change Ship button (whenever ship switching is unlocked), Ship Resonance with crest icon, and gold Kills/Deaths counter directly beneath Row 1 inside the compact top-left pill.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 250,
      versionTag = "v1.0.250 // BUILD #250",
      releaseDate = "Dec 6, 2026",
      headline = "Ship Graphic Remap, Bigger Hangar Ship Sprites, 2x Compare Button & Cleaner Overwatch Selection",
      badgeLabel = "HANGAR & SLUGS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Remapped Cosmic Hull Artwork: Updated canonical ship graphic assignments across the 8-hull roster (Pulsar -> pulsar, Quasar -> rift_frame, Orion -> eclipse, Umbra -> orion, Solaris -> umbra, Manta -> solaris, Eclipse -> quasar, Rift Frame -> manta) with full sprite cache invalidation.",
          "Bigger Hangar Ship Sprites & 2x Compare Pod: Enlarged spinning 2.5D ship previews across the Hangar roster and Charged Ship card, and doubled the footprint and preview icons of the bottom-left COMPARE button while preserving full unclipped visibility on phones and tablets.",
          "Streamlined Overwatch Inspection: Removed the inline Compare toggle buttons from Overwatch ship and weapon inspection views so hull and weapon telemetry stays uncluttered and comparison launches cleanly from the enlarged Hangar COMPARE pod.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 249,
      versionTag = "v1.0.249 // BUILD #249",
      releaseDate = "Dec 6, 2026",
      headline = "Purge Legacy Skin1 & Duplicate Numbered Ship Drawables, Unify Canonical Ship Slug Resolution & Flush Ship Caches",
      badgeLabel = "ASSET CLEANUP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Canonical Ship Slug Lookup: Simplified authored ship sprite resolution strictly to ship_<slug>_3d (plus ship_10_3d fallback for Rift Frame) so legacy cyan skin1 drawables can never override the 8 cosmic hulls.",
          "Automated Legacy Ship Drawable Purge: Expanded the build workflow asset filer to remove legacy drawable-nodpi skin1 files and duplicate numbered ship drawables (retaining ship_10_3d.webp fallback) alongside any stale density-bucket duplicates outside drawable-nodpi.",
          "Complete Ship & Resource Cache Flush: Confirmed ship sprite, relight bundle, 3D hub asset, authored presence, and resource ID caches flush cleanly on initialization and visual invalidation.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 248,
      versionTag = "v1.0.248 // BUILD #248",
      releaseDate = "Dec 6, 2026",
      headline = "Authored Ship Sprite Color & Outline Preservation, Cache Invalidation & Hangar/Overwatch Reactivity",
      badgeLabel = "SPRITE CLARITY",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "True Authored Ship Palettes & Neon Outlines: Removed the SRC_ATOP color-wash overlay previously smeared onto decoded authored ship hulls so every ship keeps its authored colors, central Rift Core, and signature outer outline crisp and intact.",
          "Clean Sprite Cache Invalidation: Ensured ship sprite and relight caches clear cleanly whenever hub assets initialize or invalidate, advancing visual revisions so stale cached hulls are never reused after asset updates.",
          "Reactive Hangar & Overwatch Ship Previews: Keyed ship roster tiles, Charged Ship previews, Squadron slots, Conduit ship cards, and Overwatch previews on both spriteVisualRevision and customShip9Version so newly decoded authored ships appear immediately.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 247,
      versionTag = "v1.0.247 // BUILD #247",
      releaseDate = "Dec 6, 2026",
      headline = "Clean Minimap Console, Two-Row Top-Left Telemetry & Hub Pill, and Crisp Authored Ship Sprites",
      badgeLabel = "HUD & SHIP CLARITY",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Clean Bottom Minimap Console: Removed the left and right flanking wing pills beside the circular radar minimap so the bottom combat deck stays streamlined with only the circular radar (or the single Flux bar when the minimap is hidden).",
          "Two-Row Top-Left Resonance, Hub & Quick Ship Pill: Rebuilt the top-left HUD pill with Live Account Resonance and a cyan-slate Rift Hub button across the top row, stacked cleanly above a second row holding the context-aware Quick Ship Change button, Ship Resonance, and gold Kills/Deaths counter, with the vertical Squadron Flux stack anchored cleanly below.",
          "Crisp Authored Ship Sprites & Asset Pipeline Guard: Removed the artificial outer rim blur and brightness washout filter from playfield ship sprites so authored neon silhouettes, metallic hulls, and central Rift Cores render at full sharpness, and added a workflow guard to clear any stale density-bucket ship duplicates outside drawable-nodpi.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 246,
      versionTag = "v1.0.246 // BUILD #246",
      releaseDate = "Dec 6, 2026",
      headline = "6-Second Round-End Summary Toast, Skirmish Last-Kill Fix, Stasis Detained Fire Lock, Swarm Core Targeting & Rift Ignition Clarity",
      badgeLabel = "ROUND TOAST & AI",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "6-Second Round-End Winner & Prep Toast: Added a non-blocking top-center 6.0-second round summary toast across Rift Skirmish, Syndicate Wars, and Rift Ignition showing the winning side, updated series score, and a live countdown to the next round.",
          "Skirmish Last-Kill Resolution & Clean Round Reset: Fixed Skirmish and Syndicate Wars round checks so eliminating the final living enemy immediately awards the round, clears spectating, and resets all fighters alive for the next round without stalling.",
          "Stasis Vault Detained Fire Lock & Swarm Core Targeting: Locked primary weapons, secondary ordnance, and ship specials for pilots detained inside a Stasis Vault so allies must breach the Vault Core to free them, and upgraded Swarm Drones to target the nearest active enemy ship, Fracture Capacitor, or Stasis Vault Core.",
          "Rift Ignition Ring Clarity & Bot Gap Navigation: Added luminous gateway chevrons, Core Socket docking beacons, and a glowing Core Start Pad launch marker in Rift Ignition, upgraded bot AI with 3-step tangential wall-gap avoidance, and balanced Phase Dash while carrying the Ignition Core.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 245,
      versionTag = "v1.0.245 // BUILD #245",
      releaseDate = "Dec 6, 2026",
      headline = "HUD Declutter, Top-Left Hull & Rift Control Pill, Vertical Squadron Flux Stack, Alive Spectate Timer, 1.25x Ship Scale & Flux Ring / Edge Glow Toggles",
      badgeLabel = "HUD & 1.25X SCALE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Top-Left Hull & Rift Control Pill + Leave Rift Confirmation: Added a crisp top-left cockpit pill showing Live Account Resonance, Charged Ship Name, Ship Resonance, a context-aware Quick Ship Change button (visible only when ship switching is unlocked), and a Main Menu button that opens a Leave Rift confirmation dialog before returning to Rift Hub orbit.",
          "Vertical Squadron / Team Flux Pills & Alive/Dead Spectating: Replaced the old bottom-right spectator card with a compact vertical stack of allied Squadron Flux pills displaying pilot callsign, live Resonance, ship name, ship Resonance, and a live Flux bar. Tapping any teammate pill spectates that ally while dead or while alive (using a configurable 1s to 15s countdown that snaps back cleanly on expiry or teammate loss).",
          "Decluttered Bottom Console & High-Signal Minimap: Stripped Speed, Sector, Syndicate tag, and Solo clutter from the bottom minimap wings so K/D and Resonance stay crisp, and filtered the circular radar minimap to focus strictly on ships, allies, carriers, Safe Zone, and active mode objectives.",
          "1.25x Ship Visual Scale & Optional Flux Indicators: Enlarged rendered ship visuals by 1.25x without altering flight or weapon hitboxes, and added Helm Systems Controls settings for an optional circular Ship Flux Ring, a smooth Green-to-Amber-to-Red Screen-Edge Flux Glow, and the Team Spectate (Alive) timer.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 244,
      versionTag = "v1.0.244 // BUILD #244",
      releaseDate = "Dec 6, 2026",
      headline = "Solo Rift Bot/World Cloud Sync Pause & Convergence Multi-Pilot World / Identity Continuity",
      badgeLabel = "SOLO & CONVERGENCE SYNC",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Solo Bot & World Cloud Sync Pause: Added real-pilot sector detection so periodic bot, arena, and match-instance cloud writes pause automatically whenever a pilot is flying solo with no other real pilots in the Rift (excluding custom lobbies), then resume instantaneously the moment another human pilot joins the sector.",
          "Convergence Multi-Pilot World & Identity Continuity: Hardened solo-to-multi-pilot host handoff and cached ongoing Convergence restoration (including rejoin) across canonical sector keys so incoming pilots inherit the live host arena seed, clock, and bots while preserving real authenticated callsigns and Syndicate tags without guest fallbacks.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 243,
      versionTag = "v1.0.243 // BUILD #243",
      releaseDate = "Dec 6, 2026",
      headline = "Convergence Ongoing World Join Sync & Authenticated Remote Pilot Identity / Presence",
      badgeLabel = "CONVERGENCE SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Ongoing Convergence World Join Sync: Normalized all Convergence sector aliases onto a single canonical sector channel so pilots joining or rejoining an active Convergence arena hydrate directly into the live host world seed, match clock, and active combatants instead of overwriting the sector with a fresh bot wave.",
          "Authenticated Remote Pilot Identity & Presence Hardening: Matched live remote pilots cleanly by account ID, prevented guest fallback packets from overwriting real pilot callsigns or Syndicate tags, and ensured authenticated non-guest pilots always broadcast their sworn callsign and true Syndicate affiliation (or blank when unaffiliated).",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 242,
      versionTag = "v1.0.242 // BUILD #242",
      releaseDate = "Dec 6, 2026",
      headline = "Seamless Procedural Counter-Rotating Rings in Rift Ignition (Zero Rotating Bitmap Seams or Baked Arrows)",
      badgeLabel = "SEAMLESS RINGS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Seamless 2.5D Procedural Counter-Rotating Rings: Replaced rotating outer and inner ring bitmap overlays in Rift Ignition with clean, zero-allocation procedural 2.5D beveled gunmetal-and-neon ring arcs (cyan-blue outer ring and teal-cyan inner ring), completely eliminating rotating cutout seam lines and baked-in concept arrows across the playfield.",
          "1:1 Visual-to-Physics Ring Gap Parity: Locked the procedural outer and inner ring arc openings directly to the engine's half-step gap centers (60, 180, and 300 degrees offset from each ring's rotation angle) with bright bulkhead end-caps so every ship flight line, projectile bank shot, and directional Flux Core hockey pass matches the drawn barriers 1:1.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 241,
      versionTag = "v1.0.241 // BUILD #241",
      releaseDate = "Dec 6, 2026",
      headline = "Consciousness & Tactical Flow Bot AI Overhaul, Fracture Multi-Waypoint Navigation & Rift Ignition Active Rifts / Codex / Ring-Gap Sync",
      badgeLabel = "CONSCIOUSNESS AI",
      accentColorHex = "#F59E0B",
      highlights =
        listOf(
          "Rift Ignition Ring-Gap 1:1 Alignment & Gap-Lead AI: Aligned Rift Ignition's physics ring gap centers (60, 180, and 300 degrees offset from each ring's rotation angle) 1:1 with the rotating station ring visuals, and upgraded Installer carrier bots with predictive Gap-Lead timing so ships glide smoothly through opening gaps instead of trailing behind rotating walls.",
          "Consciousness & Tactical Flow Bot AI + Fracture Multi-Stage Waypoint Routing: Extended 5-ray whisker steering to 180px/360px/540px lookahead with strong center-block avoidance and tangential wall-sliding, replaced wall-clock patrol angles with monotonic simulation time, and overhauled Fracture bot AI with Home Capacitor peel defense and 3-stage corridor/Phase Rift routing into the enemy Capacitor breach.",
          "Rift Ignition Across Active Rifts, Hub Overwatch, Syndicate Wars & Tactical Codex: Exposed Rift Ignition (3v3 / 5v5 / 10v10) inside Active Rifts, Hub Overwatch quick-zone lenses, Syndicate War format selection, and Tactical Codex with full Best-of-5 alternating Attack/Defense and CORE PASS guidance.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 240,
      versionTag = "v1.0.240 // BUILD #240",
      releaseDate = "Dec 5, 2026",
      headline = "Rift Ignition Mode: Best-of-5 Alternating Attack/Defense, Counter-Rotating Rings & Directional Hockey-Pass Core",
      badgeLabel = "RIFT IGNITION",
      accentColorHex = "#F59E0B",
      highlights =
        listOf(
          "Rift Ignition Best-of-5 Mode (3v3 / 5v5 / 10v10): Added the new 4200f Rift Ignition station assault mode featuring 90-second alternating Attack (Installers) and Defense (Interceptors) rounds where sides swap every round until a squad claims 3 round wins.",
          "Counter-Rotating Station Rings & Bank-Shot Physics: Built two concentric counter-rotating station ring barriers centered on the upper Installation Core Socket (outer ring rotating clockwise with 3 wide choke gaps, inner containment ring rotating counter-clockwise with 3 phase-offset chamber openings) with full ship, bullet, bomb (+10% bank-shot bonus), and Flux Core collision across both High and Low Graphics.",
          "Physical Carry Installation & Directional Hockey-Pass Core: Carrying the Flux Core from the bottom start pad into the top 220px Installation Core Socket wins the round for Installers, while carrier elimination resets the Core to the start pad. Added a dedicated CORE PASS drag-to-aim-and-release HUD button with a glowing Flux Core ring icon that launches crisp elastic wall-bouncing passes while strictly deflecting uncarried shots off the top socket rim.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 239,
      versionTag = "v1.0.239 // BUILD #239",
      releaseDate = "Dec 5, 2026",
      headline = "Mobile Flux Conduit, Instant Retro-Brake, Tactical Flow Bot AI, Stasis Vault Breakout, Flux Core Transfer & 3-Point Rift Control",
      badgeLabel = "FRACTURE OPEN",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Mobile Solaris Flux Conduit & Umbra EMP Clarity: Solaris's active Flux Conduit now follows its owning ship while alive outside Rift Station Sanctuary (keeping 240px radius, +110 Flux/s for 8.0s, and 0.40x scaling inside Fracture's +35% Center Flux Ring). Umbra displays a subtle 220px EMP pulse radius ring while cloaked alongside clear CLOAK / EMP (0F DRAIN + 2.0s REGEN LOCK) HUD readouts.",
          "Instant Retro-Brake & Gamepad Siege Trigger Guard: Tapping Retro-Brake now brings a drifting ship to an immediate crisp full stop with shockwave feedback. Quasar's Siege Warhead enforces a 0.22s minimum flight guard paired with gamepad analog trigger hysteresis (> 0.55 press / < 0.25 release) so a single trigger pull never double-fires launch and immediate air-burst.",
          "Consciousness & Tactical Flow Bot AI: Upgraded AI pilots with Spotlight vs. Floodlight target locks (0.65s-1.35s focus hold to eliminate aim wobble), 5-ray whisker feelers (-55 to +55 deg) against walls and Fracture's 384x384 alpha mask, 0.45s stall unstick impulses, Fracture lane-role routing through open breach corridors and NW/SE Phase Rifts, and split beacon defense/flanking in Rift Control.",
          "Stasis Breach Vault Breakout, Detained Spectating & Placement Guard: Stasis Vault Core HP now scales dynamically with Detained count (14,000 + 2,500 per Detained pilot), both Detained pilots inside and surviving teammates outside can fire on the opposing Vault to trigger a full-team breakout, Detained pilots automatically spectate living teammates until breakout, and Eclipse Stasis Domes and Solaris Flux Conduits cannot anchor over a Stasis Vault perimeter.",
          "Flux Core Direct Transfer & 3-Point Rift Control Tug-of-War: Eliminating the Flux Core carrier within 280px outside Rift Station Sanctuary transfers possession directly to the killer at Overcharge Tier 1 (otherwise dropping the Core stationary with 0.5s pickup immunity, while Sanctuary entry still ejects at 1,650 px/s). Rift Control now features a central RIFT CENTER beacon between Alpha and Omega where holding 2 points breaks stalemates cleanly and locking both Alpha and Omega triggers immediate victory.",
          "The Conduit Overwatch Lens Fit & RIFT AI Sync: Tightened The Conduit mission brief padding, preview height, and scroll bounds so every mission fits cleanly inside the circular Overwatch lens on phones without clipping, and synchronized RIFT AI's tactical ruleset with all Build #239 mechanics.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 238,
      versionTag = "v1.0.238 // BUILD #238",
      releaseDate = "Dec 5, 2026",
      headline = "Universal 4200f Fracture (3v3/5v5/10v10), 384x384 High-Res Alpha-Mask Grid, Ringless Phase Rifts & Clean Blue Rift Centerpiece",
      badgeLabel = "UNIVERSAL FRACTURE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Universal 4200f Fracture Across 3v3, 5v5 & 10v10: Unlocked 3v3, 5v5, and 10v10 team brackets across Fracture ranked queues, custom lobbies, Hub Overwatch, and dynamic bot replacement while locking the full 4200f arena footprint (4072f outer hull) across every bracket.",
          "384x384 High-Res Cutout Alpha-Mask Collision: Upgraded Fracture's cached station alpha-mask grid from 256x256 to 384x384 so bulkhead collision edges align sharply with the 3072x3072 ruined station artwork while keeping the wide-open center ring, West and East Capacitor bays, NW and SE Phase Rifts, and Team Gate spawns permanently open.",
          "Ringless Phase Rifts & Clean Blue Rift Centerpiece: Stripped outer stabilizer rings and rotating bracket arcs from the NW and SE Phase Rifts so they tear directly through the ruined station as raw spacetime vortices, and cleaned up the swirling Blue Rift Core inside the 560f center Flux Control Ring by removing redundant inner halos and ring strokes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 237,
      versionTag = "v1.0.237 // BUILD #237",
      releaseDate = "Dec 5, 2026",
      headline = "The Conduit 10-Mission Solo Track, Resonance Floor Protections & Strict Syndicate Wars Squadron Gate",
      badgeLabel = "THE CONDUIT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "The Conduit 10-Mission Solo Training Track: Added a dedicated THE CONDUIT entry inside Active Rifts that opens a 10-mission solo progression track across Orion, Pulsar, Quasar, Umbra, Solaris, Manta, Eclipse, Rift hazards, Squadron tactics, and Rift Frame, complete with a live 1:1 weapon preview and plain-English tactical brief inside the center Overwatch lens.",
          "Zero-Farming Resonance Floor Protections: Each first-time Conduit mission unlock raises your protected Live Resonance floor by +10 (up to 100 at Mission 10) and your per-ship floor by +2 (up to 20 per hull), bumping under-floor pilots and shielding them from PvP losses below their unlocked floor while leaving 0-mission pilots able to drop to 0, granting pilots above 100 Live Resonance a one-time Resonance Permission Completed badge with zero extra Resonance farming, and allowing free 0-reward practice replays anytime.",
          "Strict Syndicate Wars Same-Syndicate Squadron Gate & War Format Selector: Locked Syndicate Wars in Active Rifts until you belong to a player-founded Syndicate and have at least 2 same-Syndicate pilots in your active Squadron with zero outside members, displaying a clear plain-English lock requirement when locked and exposing the 6-mode War Format selector when ready.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 236,
      versionTag = "v1.0.236 // BUILD #236",
      releaseDate = "Dec 5, 2026",
      headline = "2x Fracture Scale (4200f), Wide-Open Center Ring with Blue Rift Core, Exact Capacitor Bay Alignment, Crate Clear-Zones & Stasis/Conduit Anti-Exploit Balance",
      badgeLabel = "2X FRACTURE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "2x Fracture Arena Footprint & Exact Landmark Alignment: Doubled Fracture's playfield radius to 4200f (4072f outer hull containment, 560f Center Flux Ring, 230f West and East Capacitors seated at +/-0.813R, 185f offset NW/SE Phase Rifts, and +/-0.635R team gate spawns) to open up corridor skirmishes and stop cross-map sniping.",
          "Wide-Open Center Ring with Blue Rift Centerpiece & Crate Clear-Zones: Cleared all perimeter walls around the 560f center ring (1.48x circular clearance in both High-Graphics alpha-mask and Low-Graphics fallback), rendered the swirling Blue Rift Core at true center, and barred supply crates from spawning on bulkheads, Phase Rifts, Capacitors, or inside the Center Ring.",
          "Eclipse Stasis & Solaris Conduit Anti-Exploit Balance: Blocked Eclipse Stasis Dome placement over Fracture Capacitors, enforced strict two-way Stasis boundary blocking across beams, splash, Plasma Shield, and Capacitor damage so pilots cannot shoot out of Stasis safety, and scaled Solaris Flux Conduit healing to 40% inside the +35% Center Flux Ring while preserving 100% rate outside.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 235,
      versionTag = "v1.0.235 // BUILD #235",
      releaseDate = "Dec 5, 2026",
      headline = "Cutout Fracture Station Playfield Asset with SubSpace 1:1 Alpha-Mask Collision & Clean Low-Graphics Fallback",
      badgeLabel = "STATION MASK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "1:1 Cutout Alpha-Mask Collision Grid: Added a cached 256x256 alpha-mask collision sampler in RiftGameEngine that reads opaque bulkhead pixels from the authored cutout Fracture station playfield asset once per load while keeping the Center Flux Ring, West and East Capacitor pockets, NW and SE Phase Rifts, and Team Gate spawns permanently open and flyable.",
          "Zero-Allocation High-Graphics Asset Rendering & Low-Graphics Fallback: Wired cached decoding and drawing of bg_arena_fracture_station_3d in RiftArenaView so High Graphics renders the authored cutout station with live Capacitor rings, Center Flux Ring, and linked Phase Rift overlays on top, while Low Graphics switches cleanly to the 6-bulkhead procedural playfield and outer containment collar.",
          "Ship, Projectile, Radar Parity & Lockstep Verification: Synced wall collisions, ship elastic bounces, weapon ricochets, trajectory previews, and tactical radar baking to the active alpha-mask grid in High Graphics without phantom fallback boxes, and added Build #235 alpha-mask, fallback, and Build #1..#235 changelog verification.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 234,
      versionTag = "v1.0.234 // BUILD #234",
      releaseDate = "Dec 5, 2026",
      headline = "Purge Legacy Fracture Station Clutter & Rebuild Clean SubSpace-Inspired 3v3 Fracture Playfield",
      badgeLabel = "CLEAN RESET",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Purged Legacy Corridor & Ring Clutter: Removed the crowded concentric deck rings, radial truss spokes, arc-bracket noise, alpha-mask compatibility hook, and 16-block Trench Wars ring layout from Fracture in favor of wide zero-friction SubSpace momentum lanes over clean deep-space starfields.",
          "Clean Symmetric 6-Bulkhead 3v3 Playfield: Rebuilt Fracture around 6 mirror-symmetric solid 2.5D beveled bulkhead cover walls (4 central choke-flank plates flanking North/South approaches to the 310f Center Flux Ring plus 2 forward base-shield plates guarding the West and East 25,000 HP Capacitors at +/-0.68R) with 1:1 collision-to-visual parity and one crisp circular Outer Station Containment Collar.",
          "Uncluttered World Labels & Lockstep Verification: Tightened world overhead labels to compact WEST CORE / EAST CORE, FLUX RING +35% / CONTESTED, and PHASE A / PHASE B callouts with zero per-frame Canvas allocations, preserved the 3.5-second Capacitor victory celebration hold, and added Build #234 deterministic layout and Build #1..#234 changelog verification.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 233,
      versionTag = "v1.0.233 // BUILD #233",
      releaseDate = "Dec 5, 2026",
      headline = "Fracture Trench Wars Playfield: Hard Bulkhead Barriers, Corridor Lanes, Breach Openings & Interstitial Space Bays",
      badgeLabel = "TRENCH PASS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Single-Source Trench Wars Bulkheads, Corridors & Breaches: Unified Fracture's compact 3v3 2100f station layout under a single radial and angular specification in RiftGameEngine so all 16 solid inner and outer bulkhead barriers, concentric corridor lanes, cardinal cross-lanes, breach openings, and dark interstitial space bays match 1:1 between physics collision and rendering.",
          "Clean 2.5D Trench Wars Rendering & Zero-Allocation Canvas Pass: Removed leftover wireframe mask overlay draw code and rendered dark-gunmetal corridor lanes with West Cyan and East Amber conduits, solid 2.5D beveled bulkhead plates (#030712 outer border, #CBD5E1 top-left specular bevel, rivets, containment trim, and gold corner brackets), circular outer hull collar, West/East 25,000 HP Capacitors, center +35% Flux ring, and tethered North/South Phase Rifts with zero per-frame allocations.",
          "3.5-Second Capacitor Victory Hold & Lockstep Verification: Preserved the 3.5-second Capacitor destruction celebration hold, zero outer Rift storm wall in Fracture, and added deterministic Build #233 layout and Build #1..#233 changelog lockstep test coverage.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 232,
      versionTag = "v1.0.232 // BUILD #232",
      releaseDate = "Dec 5, 2026",
      headline = "Skirmish Round-End Camera & Backdrop Continuity Fix: Simultaneous Trade & Ready-Up Void Guard",
      badgeLabel = "SKIRMISH & CAMERA",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Skirmish Simultaneous Trade & Ready-Up State Continuity: Guarded Rift Skirmish round-end and between-round Ready-Up transitions so simultaneous final eliminations resolve cleanly, stale spectator targets, death linger timers, nanite stacks, and lingering velocities clear immediately, and all ships stay staged alive at valid West/East gate positions with zero respawn trap.",
          "Uninterrupted Starfield & Arena Backdrop Framing: Hardened arena camera targeting with zero-allocation ready-up locking and finite arena-envelope bounds checks so the deep-space starfield, nebula, and arena containment visuals never blank out or frame an empty void when switching out of a death or empty spectator state.",
          "Deterministic Skirmish Transition & Lockstep Verification: Added automated unit coverage for simultaneous-trade round transitions, ready-up camera recovery, countdown arming, and Build #1..#232 version lockstep.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 231,
      versionTag = "v1.0.231 // BUILD #231",
      releaseDate = "Dec 5, 2026",
      headline = "Compact 3v3 Fracture Footprint, Single-Source Trench Wars Bulkheads with Interstitial Breaches, Optional Wireframe/Bulkhead Asset Layering & 3.5s Capacitor Victory Hold",
      badgeLabel = "FRACTURE 3V3",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Compact 3v3 Fracture Footprint & Roster Lock: Locked Fracture to 3v3 teams (3 West vs 3 East) on a tight 2100f base arena radius so Outer/Inner/Middle corridors, starry interstitial space breaches, offset North/South Phase Rifts, and West/East 25,000 HP Capacitors sit at crisp 3v3 combat spacing.",
          "Single-Source Trench Wars Bulkheads & Zero-Allocation Asset Layering: Kept 1:1 physics-to-visual Trench Wars bulkheads with wide interstitial breach openings, added a cached zero-allocation High-Graphics overlay hook for bg_arena_fracture_wireframe_mask aligned 1:1 over the 2.5D station decks, and extended the CI asset auto-filer for bg_arena_fracture_wireframe_mask* and fracture_bulkhead_* assets.",
          "3.5-Second Capacitor Victory Hold & Lockstep Verification: Preserved the 3.5-second Capacitor destruction celebration hold before resetting and verified all corridors, breach bays, outer hull containment, and Build #1..#231 changelog continuity.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 230,
      versionTag = "v1.0.230 // BUILD #230",
      releaseDate = "Dec 4, 2026",
      headline = "Pure 2.5D Procedural Trench Wars Fracture Arena, Hard-Lined Bulkheads with Interstitial Space Breaches & Decisive Capacitor Victory Hold",
      badgeLabel = "TRENCH WARS 2.5D",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Concentric Trench Wars Fracture Architecture & Interstitial Space Breaches: Rebuilt the Fracture station layout with an Outer Armored Corridor, starry Interstitial Space bays, a Ruined Outer Bulkhead Ring with wide breach openings for flanking and +10% bank shots, an Inner Armored Corridor, an Inner Ruined Bulkhead Ring with cardinal and diagonal breaches into the Control Center, and an open Horizontal Middle Corridor linking Capacitor A and Capacitor B.",
          "Pure Resolution-Independent 2.5D Station Rendering: Removed the raster station bitmap completely in Fracture so both High and Low Graphics render crisp 1:1 world-scale dark-gunmetal corridor decks, West cyan and East amber power conduits, dark starry interstitial space rings, a hard-lined outer hull collar, and beveled 2.5D bulkheads with specular highlights and gold corner brackets.",
          "Decisive 3.5-Second Capacitor Victory Celebration Hold: Added a 3.5-second post-match hold when either Capacitor reaches 0 HP—freezing Capacitor damage and match timer ticks so the explosion, dual shockwaves, and Fracture Victory banner register cleanly before resetting Capacitors and respawning teams at their gates.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 229,
      versionTag = "v1.0.229 // BUILD #229",
      releaseDate = "Dec 4, 2026",
      headline = "Fracture MOBA Full Gameplay Loop: Bulkhead Collision, Capacitor Combat Reach, Fracture Bot AI & Live Capacitor HUD",
      badgeLabel = "FRACTURE LOOP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True Fracture Bulkhead Collision & Capacitor Combat Reach: Prioritized solid Fracture bulkhead collision checks ahead of open-corridor lane checks so every inner and outer bulkhead blocks ships and projectiles cleanly, and tightened ship-vs-Capacitor core push-out radius so pilots can fly inside the outer containment ring to fire, ram, and burn down the opposing 25,000 HP Capacitor.",
          "Dedicated Fracture MOBA Bot Objective AI: Added a dedicated Fracture bot brain so AI squads actively contest the center +35% Flux control ring, push and fire ordnance onto the opposing team's Capacitor, and engage nearby enemy defenders across lanes.",
          "Live Capacitor % Top Banner & Uncluttered Center Ring: Updated the Fracture top status banner to show live friendly vs enemy Capacitor health percentages alongside match time and +35% hold status, and removed the lower center ship-count sub-label that sat above the circular minimap.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 228,
      versionTag = "v1.0.228 // BUILD #228",
      releaseDate = "Dec 4, 2026",
      headline = "Master 2048x2048 Fracture Station Artwork, Exact 1:1 Landmark Alignment & Non-Obscuring Live Tactical Overlays",
      badgeLabel = "2048 STATION ART",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Master 2048x2048 Circular Fracture Station Artwork: Replaced the legacy 1024x1024 Fracture texture with the full-resolution 2048x2048 weathered industrial station artwork featuring transparent circular outer framing, West cyan and East amber reactor hubs, broken inner armor arcs, middle bridge, center control core, and diagonal NW/SE Phase Rifts.",
          "1:1 Pixel-Aligned Fracture Landmarks & Inner-Ring Bulkheads: Aligned West/East MOBA Capacitors (+/-0.816 arenaRadius), offset NW/SE Phase Rifts (+/-0.398 arenaRadius), and inner broken-ring solid cover bulkheads (0.41 arenaRadius) dead-center over the master artwork while keeping Top, Middle, and Bottom lanes plus the Center Control Ring wide open.",
          "Full-Clarity Artwork Rendering with Live Tactical FX: Rendered the 2048x2048 Fracture artwork at full opacity in High Graphics without opaque procedural slabs covering it—layering crisp animated Capacitor HP rings, diagonal lightning energy pulses, clean center +35% Flux hold arcs, and translucent bulkhead boundary trims directly on top while keeping the full 2.5D procedural station for Low Graphics.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 227,
      versionTag = "v1.0.227 // BUILD #227",
      releaseDate = "Dec 4, 2026",
      headline = "Explicit Rich 2.5D Procedural Fracture Station, Subtle Station Artwork Underlay & Hard-Lined Bulkheads",
      badgeLabel = "2.5D DECKS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Subtle High-Graphics Station Artwork Underlay & Rich 2.5D Concentric Decks: Layered a subtle semi-transparent Fracture station artwork underlay beneath resolution-independent 2.5D concentric outer and inner station armor decks, deep shadowed lips, brushed mid-ring bands, metallic titanium rims, and West cyan / East amber power conduits leading cleanly into the center ring.",
          "Clean Center +35% Flux Control Ring: Replaced the heavy volumetric storm-coil overlay in the center lane with a crisp, unobstructed tactical control ring showing live West/East hold status, +35% Flux recharge aura, and pilot counts.",
          "True Hard-Lined 2.5D Beveled Bulkheads: Fixed wall bevel paint stroking and upgraded every solid Fracture bulkhead with offset drop shadows, gunmetal armor plates, recessed inner decks, hard dark outer borders, crisp top-left titanium specular edges, bottom-right shadow bevels, pulsating cyan-teal containment borders, and gold corner brackets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 226,
      versionTag = "v1.0.226 // BUILD #226",
      releaseDate = "Dec 4, 2026",
      headline = "Resolution-Independent 2.5D Procedural Fracture Station, Hard-Lined Bulkhead Borders & Minimap Chevron Clearance",
      badgeLabel = "2.5D STATION",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Resolution-Independent 2.5D Procedural Fracture Station: Replaced the stretched full-arena station bitmap with crisp world-scale procedural ruined station architecture—featuring layered brushed gunmetal and titanium outer hull bands, recessed radial and concentric deck lines, inner station deck plating, and West cyan / East amber power conduits leading toward the center control ring with zero pixelation across 3v3, 5v5, and 10v10 arenas.",
          "Hard-Lined 2.5D Bulkhead Borders & 3-Lane Collider Alignment: Upgraded every solid Fracture bulkhead and outer hull boundary with deep drop shadows, brushed gunmetal armor plates, recessed deck ribs, hard dark outer borders, metallic specular top-left highlights, and pulsating cyan-teal/amber corner brackets aligned cleanly with the 3-lane circular corridor colliders.",
          "Minimap Top-Edge Chevron Clearance: Raised the off-screen tactical chevron floor clearance from 116dp to 154dp so enemy Capacitor and objective chevrons stay cleanly above the 132dp circular minimap bezel.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 225,
      versionTag = "v1.0.225 // BUILD #225",
      releaseDate = "Dec 4, 2026",
      headline = "Single Flux Bar Only When Minimap Hidden, 3-Lane Circular Fracture Corridors & Pulsating Boundary Energy Trim",
      badgeLabel = "3-LANE FRACTURE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Single Bottom Flux Bar Only When Minimap Is Hidden: Removed duplicate horizontal left/right Flux bars whenever the circular minimap is visible (since the radar already displays the live plasma Flux ring), and kept the single unified horizontal Flux bar exclusively when the minimap is hidden.",
          "True 3-Lane Circular Fracture Corridors & Outer Station Hull Containment: Replaced opaque-deck alpha-mask blocking with a clean multi-lane circular station corridor and bulkhead model—keeping the center control ring, middle cross-map lane, inner and outer 360-degree circular corridors, and all four cardinal connectors wide open while enforcing solid outer station hull containment (arenaRadius - 64px) and solid cover bulkheads with zero outer Rift storm wall.",
          "Pulsating Fracture Boundary & Bulkhead Energy Trim: Added subtle, zero-allocation pulsating cyan-teal and gold boundary energy rings, micro-arcs, and bulkhead corner trims over both High-Graphics station artwork and Low-Graphics bulkheads so pilots can immediately read solid hull boundaries versus open flyable lanes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 224,
      versionTag = "v1.0.224 // BUILD #224",
      releaseDate = "Dec 4, 2026",
      headline = "Fracture MOBA Patch: Capacitor Destruction Win Check, Static Offset Phase Rifts, Zero Center Point Ticks & No Outer Storm Wall",
      badgeLabel = "FRACTURE MOBA",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Static Offset Phase Rifts & Zero Random Rifts in Fracture: Disabled random Playfield Rift spawning, respawning, and Unstable Rift convergence merges during Fracture so only the static offset North (top-left) and South (bottom-right) linked Phase Rifts remain clear of cross-map push lanes.",
          "Hardened Fracture MOBA Capacitor & Outer Storm Wall Invariants: Verified enemy bullets, bombs, splash blasts, drones, beams, and ship rams damage the opposing team's 25,000 HP Capacitor with instant victory resolution (+85 Rift Shards & +30 Resonance) and clean HP reset, added an enemy Capacitor tactical waypoint, kept center ring control strictly at +35% Flux recharge with zero point ticking, and removed outer storm wall clamping across both local and remote ships in Fracture.",
          "Clean World Overhead Labels & Thrust-Stick Clearance: Reinforced the 24dp off-screen banner guard and added lower-left thrust-stick plus top/bottom HUD bar clearance for on-screen world banners so labels never overlap flight controls or Flux bars.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 223,
      versionTag = "v1.0.223 // BUILD #223",
      releaseDate = "Dec 4, 2026",
      headline = "Fracture MOBA Capacitor Mode, New Station Artwork + Pixel-Masked Solid Barriers, Offset Phase Rifts & No Outer Storm Wall",
      badgeLabel = "FRACTURE MOBA",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Fracture MOBA Team Capacitors & Center Flux Control Point: Added 25,000 HP West (cyan) and East (amber) Team Capacitors with health rings, overhead bars, and full weapon/drone/ship damage support—destroying the opposing Capacitor wins the Fracture match (+85 Rift Shards & +30 Resonance), while holding the center control ring provides the +35% Flux recharge benefit with zero passive score ticking.",
          "Offset Linked Phase Rifts & No Outer Storm Wall: Moved Fracture's linked Phase Rifts offset left (top) and offset right (bottom) with a diagonal energy tether away from direct lanes, and removed the outer Rift storm wall boundary physics and lightning in Fracture mode.",
          "2048px Station Artwork, Pixel-Masked Solid Barriers & Off-Screen Banner Guard: Upgraded bg_arena_ auto-filing to 2048px, backed High-Graphics Fracture station artwork with a 160x160 alpha-masked collision grid carving open lanes, Capacitors, Phase Rifts, and the center ring (with procedural bulkhead fallback in Low Graphics), and restricted overhead banner clamping strictly to banners on or within 24dp of the screen.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 222,
      versionTag = "v1.0.222 // BUILD #222",
      releaseDate = "Dec 4, 2026",
      headline = "Active-Match Overwatch Title & Telemetry Sync + 1:1 Ship-Centered Anti-Cheat Camera Lock in Team Matches",
      badgeLabel = "OVERWATCH LOCK",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Active-Match Overwatch Priority & Live Telemetry: Returning to the Rift Hub during any live match—including Fracture, Rift Skirmish, Rift Control, Stasis Breach, Syndicate Wars, or a Custom Rift—now locks the central Overwatch readout to your actual active match title, team format badge, human pilot count, Resonance average, and live match clock instead of falling back to Convergence.",
          "Public Spectating Privacy Preserved: Unjoined pilots browsing the Hub still only spectate public Convergence, Flux Core, and their own eligible Custom Rifts so outsiders can never scout active ranked team matches.",
          "1:1 Ship-Centered Anti-Cheat Camera Lock in Team Matches: While deployed in any ranked team match, opening the Rift Hub now locks the circular Overwatch lens to your exact 1:1 live playfield zoom centered on your own ship and disables pinch-zoom and panning so pilots can never zoom out to expose enemy team positions across the arena, while full-arena zoom and pan remain intact for unjoined Overwatch and free-for-all modes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 221,
      versionTag = "v1.0.221 // BUILD #221",
      releaseDate = "Dec 4, 2026",
      headline = "Real Physical Fracture Lane Barriers, Crisp In-Engine Station Geometry, Banner Margin Clamp & Clean Single Flux Bar",
      badgeLabel = "FRACTURE BARRIERS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Real Physical Fracture Lane Barriers & Clean Rebuilds: Hardened Fracture station generation to clear stale permanent barriers on every rebuild and keep all 3 concentric armor ring tiers registered as solid colliders for ships, shots, bombs, and drones across 3v3, 5v5, and 10v10 arenas.",
          "Crisp 1:1 In-Engine Fracture Station Geometry: Removed the stretched full-arena background image over deep space and rendered every solid metallic gunmetal bulkhead directly over the starfield in both High and Low Graphics modes with specular bevels, glowing teal trim, hit flashes, and scorched breach edges.",
          "Screen-Edge Banner Clamping & Clean Single Flux Bar: Clamped in-match world overhead banners inside horizontal and vertical screen margins in addition to guarding the lower-right combat cluster so labels never clip off screen edges, and removed duplicate left/right Flux bar tags when the circular minimap is hidden.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 220,
      versionTag = "v1.0.220 // BUILD #220",
      releaseDate = "Dec 4, 2026",
      headline = "Fracture Arena Art & Overwatch Support, Single Flux Bar When Minimap Hidden, Nanites Telemetry & Banner Clearance",
      badgeLabel = "FRACTURE ART & HUD",
      accentColorHex = "#2DD4BF",
      highlights =
        listOf(
          "Fracture High-Graphics Station Backdrop & Asset Auto-Filer: Enabled 1024px bg_arena_ artwork auto-filing and added lazy cached rendering for the ruined concentric-ring Rift Station over deep space beneath live Phase Rifts, energy tether, and contested center ring, with automatic procedural bulkhead fallback in Low Graphics mode.",
          "Live Fracture Overwatch & World Label Clearance: Added Fracture to Hub Overwatch so inspecting Fracture renders its live ruined station arena and FRACTURE header, and clamped in-match world overhead banners away from the lower-right combat cluster so labels stay clear of REPEL, BOMB, and GUNS.",
          "Single Unified Bottom Flux Bar When Minimap Is Hidden: Switched the bottom console to a single sleek horizontal Flux bar with centered numeric readout and 3-tier recharge indicator whenever the circular minimap is hidden, while preserving mirrored flanking bars when the minimap is shown.",
          "Umbra Nanites Telemetry & Weapon Compare Header Fix: Mapped Umbra directly to canonical Nanites weapon stats (2x26 volley, 371/s direct + 108/s capped DoT DPS with full stacking explanation) across Weapon Intel and Compare, and constrained the Compare header inside the circular Overwatch chord so titles never clip the rim.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 219,
      versionTag = "v1.0.219 // BUILD #219",
      releaseDate = "Dec 3, 2026",
      headline = "Umbra Nanites Primary (Stacking Damage Over Time with Capped DPS) & Rift Frame Parity",
      badgeLabel = "UMBRA NANITES",
      accentColorHex = "#C084FC",
      highlights =
        listOf(
          "Umbra Nanites Primary & Rift Frame Parity: Added the Nanites primary weapon (12 Pts, 14 Flux, 2x26 hit damage, 0.14s cooldown, 980 px/s) to both Umbra and the modular Rift Frame arsenal while maintaining exact 100-Point Parity and Umbra's Stealth Cloak + 0-Flux Decloak EMP secondary.",
          "Stacking Nanites Burn with Hard DPS Cap: Each unshielded Nanites hit adds +1 stack up to a hard cap of 6 stacks, ticking every 0.50s for 18 DPS per stack (108 max DoT DPS over 3.5s) and refreshing the target's 1.50s 25% Under Fire recharge tier while burning.",
          "Zero-Allocation Cleanup & RIFT AI Sync: Cleared active Nanites stacks cleanly on timer expiry, elimination, or respawn, synced #rift-ai documentation with Umbra's Nanites mechanics, and verified stack capping and DoT math in unit tests.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 218,
      versionTag = "v1.0.218 // BUILD #218",
      releaseDate = "Dec 3, 2026",
      headline = "Fracture Top HUD Readout, +35% Flux Anchor Indicator, Tactical Codex & RIFT AI Sync",
      badgeLabel = "FRACTURE HUD & CODEX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Fracture Top HUD & Scoreboard Readout: Added dedicated Fracture match telemetry to the top HUD banner showing your team score, bracket, countdown timer, live YOUR HOLD / ENEMY HOLD / CONTESTED / NEUTRAL center status, and enemy score.",
          "Live +35% Flux Anchor Indicator: Displayed a pulsing FRACTURE ANCHOR • +35% FLUX pill directly beneath the top banner whenever your hull is receiving the contested center ring recharge boost, with automatic clearance above tactical toasts.",
          "Tactical Codex & RIFT AI Sync: Added Fracture Mode to the Tactical Codex MODES tab and updated RIFT AI ground truth with both Fracture Mode rules and the always-visible mirrored bottom-console Flux bars.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 217,
      versionTag = "v1.0.217 // BUILD #217",
      releaseDate = "Dec 3, 2026",
      headline = "Fracture Mode: Ruined Concentric Rift Station, Linked Phase Rifts & Contested Center Flux Ring",
      badgeLabel = "FRACTURE MODE",
      accentColorHex = "#2DD4BF",
      highlights =
        listOf(
          "Fracture Mode (3v3 / 5v5 / 10v10 • 4M): Launched the seventh canonical ranked mode inside a ruined concentric-ring Rift Station with flyable bulkhead gaps for close-quarters cover and +10% bank-shot angles, racing to 1,000 points.",
          "Linked North & South Phase Rifts: Placed permanent opposing Phase Rifts at the North and South outer lanes that warp ships, decoys, Swarm Drones, primary bolts, bombs, and aim bounce previews across the split station with full momentum preserved.",
          "Contested Center Flux Hold Ring (+35% Flux): Replaced the central sanctuary with an open contested hold zone that scores points for the uncontested holding team and grants +35% Flux recharge to allies defending inside the ring, fully wired into Active Rifts and Custom Rifts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 216,
      versionTag = "v1.0.216 // BUILD #216",
      releaseDate = "Dec 3, 2026",
      headline = "Mirrored Bottom Flux Bars (Minimap On/Off), Playfield Copy Continuity, Ongoing-Rift Rejoin Sync & Solo Cloud Throttling",
      badgeLabel = "MIRRORED FLUX HUD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Always-Visible Mirrored Bottom Flux Bars: Added a symmetric pair of mirrored obsidian-glass Flux bars directly below Active Powerups and above the bottom console—filling outward from the center with live Flux emblems, numeric readouts, color thresholds, and 3-tier Combat Flux Recharge indicators whether the circular minimap is shown or hidden.",
          "Playfield HUD Continuity & Clearance: Standardized the Sanctuary status banner tag and clearance above the dual Flux bars, updated Rift Skirmish HUD metadata, and verified both minimap-visible and minimap-hidden HUD states with zero clipping or toast overlap in the viewport smoke suite.",
          "Ongoing-Rift Rejoin & Authoritative Crate Sync: Extended the join host-election grace window to 3.2 seconds, gated world publishing on initial sector sync, exported up to 40 live playfield Supply Crates inside host snapshots, scoped Custom Rift physics listeners per room, and throttled solo cloud writes until another pilot joins.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 215,
      versionTag = "v1.0.215 // BUILD #215",
      releaseDate = "Dec 3, 2026",
      headline = "In-Match HUD, Calibration & Respawn Legacy Copy Cleanup and Smoke Harness Guard",
      badgeLabel = "HUD & SMOKE GUARD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Live HUD, Calibration & Respawn Copy Sweep: Standardized the wall-bounce buff pill label to BOUNCE and verified zero legacy sanctuary, helm-drag, or respawn copy remains across the live HUD overlay, calibration bar, and arena canvas.",
          "Automated Copy Regression Guard: Expanded the viewport smoke test harness to verify rendered HUD Sanctuary banners, Calibration drag return controls, and latest changelog entries remain completely free of retired legacy terminology.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 214,
      versionTag = "v1.0.214 // BUILD #214",
      releaseDate = "Dec 3, 2026",
      headline = "Hangar Always-On Orion Preview, Plasma Shield 220/s Telemetry, 48dp Stat-Switcher Targets & Rift Frame 3-Pair Compare Icons",
      badgeLabel = "HANGAR & PREVIEW",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Always-On Orion Hangar Preview: Locked Orion's Multi-Fan stream permanently active across every Hangar Mini-Rift preview tick and reset so its 4-bolt spread matches live arena combat 1:1.",
          "Weapon Telemetry & 48dp Stat Switcher: Updated Plasma Shield damage telemetry to 220/s to match live thermal corona output and expanded the 5-stat Overwatch compare switcher tabs (Flux, Regen, Speed, Thrust, Turn) to full 48dp touch targets.",
          "Live Rift Frame 3-Pair Compare Icons: Wired the bottom-left Hangar Compare launcher pod to display your active Rift Frame primary and secondary weapon icons whenever Ship #10 is part of the compared pair.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 213,
      versionTag = "v1.0.213 // BUILD #213",
      releaseDate = "Dec 3, 2026",
      headline = "Restore Permanent MegaFat Bullets 5m FFA Pre-Launch Test Rift & In-Match HUD / Calibration / Respawn Copy Cleanup",
      badgeLabel = "HUD & TEST RIFT",
      accentColorHex = "#FF3E8E",
      highlights =
        listOf(
          "Permanent Pre-Launch Test Custom Rift: Restored MegaFat Bullets 5m FFA as a permanent, non-deletable public test room preserved across startup and cloud room sync.",
          "Sanctuary, Skirmish & Tutorial Copy Cleanup: Updated in-match Sanctuary status, lockout, eviction, and respawn reconstruction banners, renamed sidelined spectator status to Skirmish Round Sidelined, matched the Practice top-bar button to Exit Tutorial vs Exit Rift, and updated the HUD drag return button to Lock & Return to Helm.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 212,
      versionTag = "v1.0.212 // BUILD #212",
      releaseDate = "Dec 2, 2026",
      headline = "Active Rifts & Custom Rifts Full UX Overhaul (Canonical Emblems, Live Team-Size Selectors, Creator Delete, Room Title & Readable Type)",
      badgeLabel = "ACTIVE RIFTS UX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Canonical Ranked Mode Emblems & Interactive Picker: Mapped every Ranked mode to its true canvas emblem across all 6 modes in canonical order, decoupled left-wing inspection from active matchmaking mode, and enlarged team-size selector chips with live 2v2..5v5 and 3v3 / 5v5 switches inside both the left wing and Center Overwatch.",
          "Custom Rifts Browser & Creator Delete Flow: Scoped the 6-character room code bar strictly to the Public Browser tab, reset scroll state and dismissed open modifier dials on tab switches, added a confirmed crimson DELETE control for rooms you created, and scrubbed stale mode descriptions.",
          "Create Rift Room Naming, Team Size & Rule Fixes: Added an editable Room Name field and conditional Team Size chips inside Create Rift, fixed the Score Cap 25 preset step bug, eliminated the silent 125% health modifier override, and enlarged Active Rifts typography across phones and tablets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 211,
      versionTag = "v1.0.211 // BUILD #211",
      releaseDate = "Dec 2, 2026",
      headline = "Custom Rift Ownership (Host UID), Creator Delete Pipeline (Cloud + Local) & Remove Hardcoded Sample Room",
      badgeLabel = "CUSTOM RIFT OPS",
      accentColorHex = "#FF3E8E",
      highlights =
        listOf(
          "Custom Rift Host Ownership: Stamped every published Custom Rift with its creator's authenticated host UID across cloud models, engine configs, and repository persistence so pilots can manage rooms they host.",
          "Cloud & Local Creator Delete Pipeline: Added instant local and Firestore room deletion with soft-delete tombstoning fallback and deleted-room sync filtering so removed Custom Rifts disappear cleanly without reappearing from snapshots.",
          "Clean Empty Browser Default: Removed the legacy hardcoded sample Custom Rift room on engine startup so the Public Browser reflects only real player-created and cloud-synced rooms.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 210,
      versionTag = "v1.0.210 // BUILD #210",
      releaseDate = "Dec 2, 2026",
      headline = "#rift-ai Cloud & Offline Sync for Enter/Exit Rift, Charge/Charged & 3-Tab Hangar Compare Workbench",
      badgeLabel = "RIFT AI SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Cloud & Offline #rift-ai Sync: Standardized all RIFT AI cloud and local tactical guidance to Enter Rift / Exit Rift and documented Hangar Charge / Charged hull selection, the 3-Tab Overwatch Compare Workbench (Ships, Primary, Secondary), the 5-stat quick switcher, and the unified Cosmetics order.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 209,
      versionTag = "v1.0.209 // BUILD #209",
      releaseDate = "Dec 2, 2026",
      headline = "Unified 3-Tab Overwatch Compare Workbench (Ships / Primary / Secondary), Hangar Bezel Framing Polish, Hub Enter/Exit Rift & Smoke Tests",
      badgeLabel = "3-TAB COMPARE",
      accentColorHex = "#FFD700",
      highlights =
        listOf(
          "Unified 3-Tab Overwatch Compare Workbench: Tapping Hangar Compare now opens a circular Ships / Primary / Secondary picker with a Solar Gold top launch button, clean #1/#2 selection badges, < PICK AGAIN return flow, explicit hull stat units, canonical weapon owner hull labels, and a 5-stat quick switcher.",
          "Hangar Bezel Framing & Enter/Exit Rift Pass: Padded the upper inspect hint inside the safe arc, centered static hull close-ups with role and 100 PTS badges, anchored Kill Finisher and Resonance Halo previews in the upper arena center, and replaced all remaining Rift Hub, Matchmaking, and Dialog launch/exit labels with Enter Rift / Exit Rift.",
          "Viewport Regression Guards: Updated phone and tablet viewport smoke tests to exercise the full 3-tab Compare Workbench and banned legacy launch/exit copy permanently.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 208,
      versionTag = "v1.0.208 // BUILD #208",
      releaseDate = "Dec 2, 2026",
      headline = "Enter Rift / Exit Rift Pass, Visual 3-Pair Hangar Compare Launcher, Unified Cosmetics Order & Copy Scrub",
      badgeLabel = "ENTER RIFT & HANGAR",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Visual 3-Pair Hangar Compare Launcher & Clean Roster: Tightened the Charged Ship hero card for extra roster breathing room, replaced ASCII compare prefixes with clean #1/#2 badges, added a violet CUSTOM tag on Rift Frame, and upgraded the bottom-left Compare button with miniature Ship, Primary, and Secondary icon pairs.",
          "Unified Cosmetics Order & Contrast: Sorted Skins, Finish, and Halos consistently from Standard Issue -> Universal Live Resonance Unlocks (All Ships) -> Paid Per-Ship Exclusives with clear section headers, enlarged 9.0sp labels, and explicit locked Resonance thresholds when previewed.",
          "Canonical Roster & Callsign Hygiene: Scrubbed legacy ship and drifter callsigns in LocalPilotPrefs and aligned Build #206/#207 release notes to Obsidian Ice-Cyan and Manta.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 207,
      versionTag = "v1.0.207 // BUILD #207",
      releaseDate = "Dec 2, 2026",
      headline = "Codex & Hangar Role Continuity, Paid-Only Shard Store, Universal Earned Skins, 8-Hull Survival Sheet & Subspace Comms Sync",
      badgeLabel = "RULES CONTINUITY",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Codex & Controls Continuity: Removed the obsolete Multi-Shot Toggle gamepad slot, clarified Hologram Decoy and zero-gravity drift thrust copy, and aligned Chrono Rift accents to Amber-Gold.",
          "Paid-Only Shard Store & Universal Earned Skins: Updated Orion, Solaris, and Manta role summaries in Hangar Deck, filtered Shard Store skins strictly to paid per-ship cosmetics, and wired universal Live-Resonance skin persistence across all ships.",
          "8-Hull Survival Sheet & Subspace Comms Sync: Scoped the Pilot Dossier Survival Sheet and stat comparison headers to the 8-ship cosmic roster and updated Subspace Comms #rules and Low Flux tactical quick-pings.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 206,
      versionTag = "v1.0.206 // BUILD #206",
      releaseDate = "Dec 2, 2026",
      headline = "Always-On Orion Multi-Fan, Streamlined HUD, Three Universal Live-Resonance Ship Skins & Engine Copy Scrub",
      badgeLabel = "ORION & SKINS",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "Always-On Orion Multi-Fan & Cleaner HUD: Locked Orion's 4-bolt Multi-Fan permanently active, removed the standalone Multi-Shot HUD toggle button, and illuminated Orion's Secondary button in Solar Gold showing FAN or 5X FAN.",
          "Three Universal Live-Resonance Ship Skins: Added Sovereign Solar Gold (350), Rift Singularity Violet (850), and Crimson Forge Anodized (1400) as free Live-Resonance earned skins across every hull while keeping Obsidian Ice-Cyan as the paid per-ship skin.",
          "Engine Copy & Default Alignment: Replaced legacy bot callsigns, refreshed Practice Rift tutorial objectives for Crystal Asteroids and Rift Station Sanctuary, and aligned Stasis Breach Vault Core defaults to 6,000 Flux.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 205,
      versionTag = "v1.0.205 // BUILD #205",
      releaseDate = "Dec 2, 2026",
      headline = "Total #rift-ai Rules Register Sync (Cloud + Offline) & Model/Repository Banned-Copy Purge",
      badgeLabel = "RIFT AI SYNC",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Unified #rift-ai Ground Truth: Synchronized both the cloud system prompt and all offline tactical advisor responses to the live 8-ship cosmic roster, 3-tier Flux recharge, 5 Playfield Rifts, Closed 2x Supply Crate economy, and fair progression rules.",
          "Clean Data Models & Presence Defaults: Replaced legacy placeholder defaults across pilot profiles, syndicate fields, Stasis Breach core health, and friend presence labels with current Rift Hub terminology.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 204,
      versionTag = "v1.0.204 // BUILD #204",
      releaseDate = "Dec 2, 2026",
      headline = "Helm Systems & Tactical Codex Readability, Section Headers, HUD Text Relocation, Stale-Dial Auto-Dismiss & Live Rule Sync",
      badgeLabel = "HELM & CODEX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Readable Helm Systems & HUD Text Relocation: Enlarged tab labels, toggles, buttons, and helper text across Controls, Audio, and System, grouped controls under clear section headers, and moved HUD Text scaling into Controls under HUD Layout & Sizing.",
          "Stale-Dial Auto-Dismiss & Streamlined 4-Tab Codex: Switching Helm Systems or Tactical Codex tabs now automatically clears any active radial dial or center inspection card, and removed the redundant Codex Ships tab since Hangar Deck already serves as the live 3D ship showcase.",
          "Live Rule Codex Sync & Larger Center Inspection Stage: Updated Tactical Codex entries to match live 3-tier Flux regeneration, universal Secondary drag-to-aim, Emergence Shield windows, Closed 2x Supply Crate Economy, Eclipse Stasis Domes, Crystal Asteroids, and enlarged center Overwatch info-stage typography.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 203,
      versionTag = "v1.0.203 // BUILD #203",
      releaseDate = "Dec 2, 2026",
      headline = "Pilot Dossier Reorganization (Identity Left + 3-Tab Right: Career / Hulls / Telemetry), Enlarged Typography & Live Drive Diagnostics",
      badgeLabel = "DOSSIER REORG",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Focused Left Identity Bay: Streamlined the left Dossier bay to spotlight Callsign, Conduit Rank Tier, Live/Peak/Start Resonance, and Account & Identity actions with larger, crisper typography.",
          "Dedicated 3-Tab Right Career Bay: Organized Pilot Dossier data into Career, Hulls, and Telemetry tabs with automatic scroll reset, merged per-ship Resonance progress bars beside spinning 32dp ship previews, and readable labels across phones and tablets.",
          "Live Google Drive Upload Diagnostics: Moved the Architect RSI Telemetry control card into the Telemetry tab and wired TEST UPLOAD TO DRIVE to surface exact uploaded, paused, or failure details inline.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 202,
      versionTag = "v1.0.202 // BUILD #202",
      releaseDate = "Dec 2, 2026",
      headline = "Closed Supply Crate Economy & Bot Anti-Hoard Fix, Visible On-Death Crate Drops & Google Drive Upload Diagnostics",
      badgeLabel = "CRATE ECONOMY",
      accentColorHex = "#10B981",
      highlights =
        listOf(
          "Closed Supply Crate Economy & Practice Floor: Added a 12-crate Practice Rift floor, prevented existing playfield crates from vanishing when ships pick up buffs, eliminated duplicate respawn timers, and ensured Crystal Asteroid shatters always drop a visible Supply Pod.",
          "Visible On-Death Drops & Bot Anti-Hoard: Eliminated ships—including Plasma Rift shear kills—now drop their first released crate right beside their wreckage with an emerald ring, while bots skip extra crates once holding 2 buffs unless low on Flux and actively trigger Chakram, Plasma Shield, and Flux Regen AOE.",
          "Detailed Google Drive Diagnostics: Upgraded RiftTelemetryUploader with structured upload results reporting exact configuration, HTTP, redirect, quota, or network causes without exposing secret tokens.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 201,
      versionTag = "v1.0.201 // BUILD #201",
      releaseDate = "Dec 2, 2026",
      headline = "CI Telemetry Secret Injection, Architect Drive Control in Pilot Dossier & Full RSI + Combat Continuity Tests",
      badgeLabel = "RSI & CI SECRETS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Build-Time CI Telemetry Secret Injection: Wired RIFT_TELEMETRY_WEBHOOK_URL and RIFT_TELEMETRY_TOKEN securely from GitHub Actions secrets into BuildConfig during APK and AAB builds without exposing credentials in logs or source files.",
          "Architect RSI Telemetry Control in Pilot Dossier: Added an Architect-only RSI Telemetry card inside Pilot Dossier with cloud-synced AUTO, ON, and OFF controls, live outbox and daily upload status, and a one-tap TEST UPLOAD TO DRIVE button.",
          "Automated Combat & RSI Regression Tests: Added deterministic unit tests covering 3-tier Flux regeneration, closed 2x-ships supply buff conservation, Flux Core entity-ID attribution, multiplayer bot damage sync, dead-tap rage clustering, next-launch outbox sealing, and automatic free-tier quota backoff.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 200,
      versionTag = "v1.0.200 // BUILD #200",
      releaseDate = "Dec 2, 2026",
      headline = "Live Dead-Tap & Tap-String Capture (Hub + Comms), Combat Ergonomics, FPS/Netcode Health & Next-Launch Drive Flush",
      badgeLabel = "NEXT-LAUNCH RSI",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "Root-Level Dead-Tap & Tap-String Capture: Elevated non-blocking tap instrumentation across both the Orbital Hub and Subspace Comms deck, comparing UI state 220ms after each tap to flag dead taps, rapid repeat taps, and compact 6-tap navigation trails with zero chat text or personal data.",
          "Zero-Allocation Combat Ergonomics & FPS Telemetry: Added primitive frame-rate, low-FPS percentage, right-cluster miss-tap, secondary drag-aim vs quick-tap vs cancel, HUD layout drift, and netcode snap-back/stall snapshot drains on life end, Hub return, and app pause.",
          "Foreground Next-Launch Google Drive Flush: Wired RiftViewModel and MainActivity to seal the previous session locally, check the cloud Architect mode switch, and flush one compact JSON snapshot to Google Drive on next launch with automatic midnight Pacific backoff.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 199,
      versionTag = "v1.0.199 // BUILD #199",
      releaseDate = "Dec 2, 2026",
      headline = "RSI Per-Life Balance Schema, Dead-Tap/Rage-Tap Engine, Local Session Outbox, Auto Free-Tier Failsafe & Google Drive Transport",
      badgeLabel = "RSI SCHEMA & DRIVE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Per-Life Combat Balance Schema: Expanded CompletedShipLifeRecord and RiftGameEngine with primary/secondary loadouts, Rift Frame build codes, shot accuracy, PvP vs bot eliminations, bank-shot hits, duel duration, 3-tier Flux regen splits, Flux starvation time, killer attribution, and Resonance brackets.",
          "Dead-Tap Clustering & Local-First Session Outbox: Added rolling 6-tap trail recording, 1.8-second repeat-tap clustering, a 26 KB capped previous-session outbox, and upgraded Pilot Dossier CSV, JSON, and HTML exports.",
          "Google Drive Uploader & Automatic Free-Tier Failsafe: Added an Apps Script HTTPS uploader with redirect handling, a single-read cloud mode switch, multiplayer bot combat event validation, and automatic pause until midnight Pacific whenever active traffic or quota caps trip.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 198,
      versionTag = "v1.0.198 // BUILD #198",
      releaseDate = "Dec 2, 2026",
      headline = "Single-Source Playfield Entity Renderer & Full Purge of Duplicated Hangar Mini-Playfield Graphics",
      badgeLabel = "1:1 RENDER PARITY",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Single-Source Entity Renderer (RiftPlayfieldEntityRenderer): Extracted one zero-allocation Android Canvas renderer for all 8 primary weapon archetypes, Siege/Mine/Chakram/Swarm/Shatter ordnance, API 33+ volumetric Stasis Containment Domes with contact ingress plumes and fractal lightning, Flux Conduits, Plasma Shield coronas, Lance beams, Tractor webs, Hex Emergence shields, directional shield impact ripples, Resonance leader halos, and Kill Finishers.",
          "Live Arena Weapon Parity & Cleanup: Wired RiftArenaView directly to RiftPlayfieldEntityRenderer for primary bolts, secondaries, volumetric containment fields, and combat effects, resolving legacy Solaris and custom Rift Frame primary visual parity on the live playfield.",
          "Hangar Overwatch 1:1 Native World-Space Rendering: Purged all duplicated Compose projectile, dome, beam, field, and target-dummy renderers from HangarOverwatchLiveMiniRift; the preview now pits the selected hull against a real hostile roster ship inside a unified world-space native Canvas call using the exact live playfield renderer.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 197,
      versionTag = "v1.0.197 // BUILD #197",
      releaseDate = "Dec 1, 2026",
      headline = "1:1 Playfield Parity for Hangar & Rift Frame Overwatch Preview Duels: Canonical Bolts, Volumetric Stasis Dome & All 15 Secondaries",
      badgeLabel = "PREVIEW PREP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "1:1 Canonical Primary Physics & Elongated Plasma Bolts: Refactored Overwatch preview duels to read real ShipSpec stream counts, spread angles, parallel twin offsets, bounce counts, and velocities across all 8 primary archetypes (including Phase Dash +35% Overcharged rail streaks, Orion parallel rails / 4-bolt multi-fan, Solaris Tri-Prism triad, and live Rift Frame swaps).",
          "Volumetric Stasis Dome & All 15 Secondary Abilities: Upgraded Eclipse Stasis Dome to render the playfield's exact volumetric storm-cloud ring and fractal perimeter lightning arcs with live two-way bullet ricochets, plus authentic 1:1 visuals for Flux Conduit, Umbra 18% Cloak + Decloak EMP, Quasar Siege air-bursts, Manta 165px magnetic mines, Swarm Drones, staggered 2x7 Shatter Cones, Chakram, Tractor Web, Lance Beam, Plasma Shield corona, and Holo Phantom decoy.",
          "Zero-Allocation Directional Shield Ripples: Replaced legacy solid-white hit flashes on the Target Bot with directional cyan/amber impact shield ripples matching live arena combat.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 196,
      versionTag = "v1.0.196 // BUILD #196",
      releaseDate = "Dec 1, 2026",
      headline = "Helm Systems Tab Reorganization: Display, Graphics, FPS, Arena Zoom & HUD Text Moved Into System Tab",
      badgeLabel = "HELM TAB CLEANUP",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Dedicated Display & Graphics Section in System: Moved Graphics Mode (High 3D Assets vs Low Procedural), Quality Tier (Battery / Balanced / High), Frame Pacing (Max Hz / 60 Hz), Arena Zoom, and HUD Text Scale into a clean Display & Graphics section at the top of Helm Systems -> System.",
          "Pure Audio & Synth Deck Tab: Stripped all display and graphics toggles out of Helm Systems -> Audio so the Audio tab focuses strictly on Music & SFX mix sliders, BPM, the 3-Track Procedural Synth Deck, Combat SFX Prompt Forge, Reset Synth, and SFX audition pads.",
          "Clean Tab Scroll & Viewport Coverage: Added per-tab scroll reset when switching between Controls, Audio, and System, and verified zero clipping across phone 960x540 and 8.8-inch tablet layouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 195,
      versionTag = "v1.0.195 // BUILD #195",
      releaseDate = "Dec 1, 2026",
      headline = "3-Tier Combat Flux Regen (100% / 50% / 25%), Flux Core & Multiplayer Bot Damage Continuity & Closed 2x-Ships Supply Buff Economy",
      badgeLabel = "COMBAT & BUFF ECON",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "3-Tier Combat Flux Regeneration: Ships now recharge at 100% rate when idle, drop to 50% for 0.85s after firing primary weapons, and drop to 25% for 1.50s when taking effective fire, with Flux Core carrier recharge bonus capped at +25% at Tier 10.",
          "Flux Core Entity-ID & Multiplayer Bot Sync: Eliminated Flux Core carrier ship-type aliasing via strict entity-ID matching, added non-host bot damage/elimination relay events with stale-snapshot protection, reduced bot Emergence Shield to 2.5s, and added cyan SHIELDED hit readouts.",
          "Closed 2x-Ships Supply Buff Conservation: Enforced a closed arena buff budget of 2x active ships so collected buffs count against playfield supply crates and destroyed ships immediately release their held buffs back into the arena as fresh crates.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 194,
      versionTag = "v1.0.194 // BUILD #194",
      releaseDate = "Dec 1, 2026",
      headline = "Universal Secondary & Special Drag-to-Aim (Live 360-Degree Beam Steering) & Authored Weapon Icons in Every Combat Circle",
      badgeLabel = "AIM & ICON BUTTONS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Universal Drag-to-Aim & Live Beam Sweeping: Dragging the Secondary or Special combat circle now aims every directional weapon with custom arena telegraphs, and dragging Lance Beam or Tractor Web immediately fires and sweeps the active beam 360 degrees while a crisp tap toggles it ON or OFF.",
          "Authored Weapon Art Inside Every Combat Circle: Primary Fire, Secondary, Special, Repel, Multi, and Brake circular controls now render crisp authored weapon and thruster artwork centered inside each ring with compact Flux cost, cooldown sweep arcs, and active toggle indicators.",
          "Zero-Allocation Playfield HUD Rendering: Pre-allocated draw rects and bitmap paints keep arena combat smooth with zero per-frame allocations inside onDraw.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 193,
      versionTag = "v1.0.193 // BUILD #193",
      releaseDate = "Dec 1, 2026",
      headline = "Practice Rift Pause Bots HUD Control, 8-Hull Quick-Swap Bar & 1-Tap Practice Rift / Guided Tutorial Launcher",
      badgeLabel = "PRACTICE RANGE",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "Practice Rift Pause Bots HUD Toggle: Added a 48dp PAUSE BOTS / BOTS PAUSED toggle beside + ADD BOT and - CLEAR BOTS so pilots can freeze range targets in place for exact weapon testing.",
          "8-Hull Cosmic Quick-Swap Bar: Synced the Practice Rift top quick-swap bar directly to the 8 active cosmic hulls (Pulsar, Quasar, Orion, Umbra, Solaris, Mantis, Eclipse, and Rift Frame) with instant full Flux refill.",
          "1-Tap Lower-Left Practice / Guide Launcher: Upgraded the lower-left Hub pod to PRACTICE / GUIDE, opening an Overwatch launcher with direct PRACTICE RIFT >> entry (auto-spawning a live range bot without tutorial popups) alongside GUIDED TUTORIAL >>.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 192,
      versionTag = "v1.0.192 // BUILD #192",
      releaseDate = "Dec 1, 2026",
      headline = "Tactical Secondary & Crate Damage Rebalance, Practice Rift Bot Pause Engine & Live Lance / Tractor Aim Steering",
      badgeLabel = "SWARM & RANGE ENGINE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Secondary & Crate Damage Rebalance: Raised Swarm Drones to 220 DMG per drone at 620 px/s speed, Shatter Cone to 85 DMG per pellet, Chakram Disc to 520 DMG, Lance Beam to 260 DMG every 0.5s (+45 per stack), and Plasma Shield Corona to 220 DPS.",
          "Practice Rift Stationary Target Engine: Added toggleable practiceBotsPaused simulation freezes so target bots hold still while taking full damage, plus automatic target bot spawning outside Sanctuary on free Practice Rift entry.",
          "Continuous 360-Degree Beam Aim Steering: Added per-ship beamAimAngle / beamAimActive tracking so active Lance Beams and Tractor Webs follow live secondary, special, or right-stick aiming vectors.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 191,
      versionTag = "v1.0.191 // BUILD #191",
      releaseDate = "Dec 1, 2026",
      headline = "Independent Minimap, Stick & Button HUD Scaling, Minimap Hide Toggle & Hardware Controller Stick Sensitivity",
      badgeLabel = "HUD & STICK TUNING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Independent HUD Scaling Controls: Decoupled Minimap Scale (0.50x-1.40x), Left Stick Scale (0.70x-1.40x), and HUD Button Scale (0.70x-1.40x) so shrinking the radar minimap never shrinks BRAKE, MULTI, fire, bomb, utility buttons, or the active buff strip.",
          "Zero-Footprint Minimap Hide Toggle: Added a dedicated MINIMAP: ON / HIDE toggle in Helm Systems -> Controls that removes the circular radar from live arena combat while keeping it visible during HUD drag repositioning.",
          "Hardware Controller Stick Sensitivity: Added a persisted PAD STICK SENS multiplier (0.60x-1.80x) applied after analog deadzone remapping on both left movement and right aim sticks for Bluetooth and USB gamepads, alongside renamed TOUCH STICK SENS controls.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 190,
      versionTag = "v1.0.190 // BUILD #190",
      releaseDate = "Dec 1, 2026",
      headline = "Playfield Readability Pass: High-Contrast Ship Pop, Stripped Orbiting Buff Rings & Compact Active-Only Buff Bar",
      badgeLabel = "PLAYFIELD CLARITY",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "High-Contrast Ship Pop Against Deep Space: Added one-time ColorMatrix midtone lift and a crisp 2.5px team/class silhouette rim glow when caching authored ship sprites so allied and hostile fighters stand out immediately.",
          "Clean Fighter Silhouettes & Calmer Obstacles: Stripped orbiting passive buff rings, Aegis arcs, Magnet tethers, and heavy concentric under-ship rings from playfield ships while keeping the 5s Hex Emergence Shield, active Plasma Shield Corona, Phase Dash trail, and #1 Leader Crown, and tuned obstacle opacity to alpha 228.",
          "Compact Dynamic Active-Only Buff Bar: Replaced the static permanent upgrade bar with slim 22dp translucent pills showing only buffs currently active on your ship, rendering zero bar chrome when no buffs are active.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 189,
      versionTag = "v1.0.189 // BUILD #189",
      releaseDate = "Dec 1, 2026",
      headline = "Snappy 5.5-9.0s TTK Combat Rebalance & Anti-Stuck / Decisive Bot AI Overhaul",
      badgeLabel = "TTK & BOT AI",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "5.5-9.0s Sweet-Spot TTK Rebalance: Raised damage across all 8 canonical primary weapons (+28-30% per bolt, including 175 DMG Rail-Laser and 2x78 DMG Parallel Autocannon) and trimmed passive Flux recharge (210 base + 7 per point) for decisive, skillful dogfights.",
          "Anti-Stuck Stall Detector & Sanctuary Ping-Pong Fix: Added an active 1-second zero-GC stall detector that pushes pinned bots smoothly into open space, replaced low-Flux Sanctuary retreat diving with open-space disengagement outside the ban perimeter, and added tangent emergence out of Sanctuary.",
          "Decisive Duel Commitment & Automated Verification: Prevented bots from peeling off mid-range dogfights to chase distant crates and added unit tests verifying the new weapon values, low-Flux disengagement, and stall recovery.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 188,
      versionTag = "v1.0.188 // BUILD #188",
      releaseDate = "Dec 1, 2026",
      headline = "Active Rifts Direct Mode Launch CTA & Larger Readable Hub Tutorial Coachmark Typography",
      badgeLabel = "ACTIVE RIFTS & GUIDE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Direct Active Rifts Mode Launch in Overwatch: Added a glowing 48dp RIFT IN >> launch button (or disabled SYNDICATE REQUIRED state when unenlisted) directly inside the Active Rifts mode inspect card, wired straight into live ranked deployment and scrubbed legacy copy to Sanctuary and Stasis Vault.",
          "Larger High-Contrast Hub Tutorial Coachmark: Widened the 6-step Hub Guide card with a crisp dark backdrop, cyan border, 14.5sp gold titles, 11.8sp SemiBold body copy, and 10.5sp 48dp navigation buttons for effortless phone readability.",
          "Viewport Smoke Coverage: Expanded the Active Rifts smoke test to inspect Rift Skirmish and verify the RIFT IN >> CTA renders inside root bounds with zero clipping or banned terms.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 187,
      versionTag = "v1.0.187 // BUILD #187",
      releaseDate = "Dec 1, 2026",
      headline = "Remove Star Forge Buttons from Helm Systems, Add Inline Combat SFX Prompt Forge & Scrub #rift-ai Starter Chips",
      badgeLabel = "AUDIO & AI POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Inline Combat SFX Prompt Forge & Synth Reset in Helm Systems: Removed the legacy FULL AUDIO SYNTH STUDIO and STAR FORGE 1:1 buttons from Helm Systems, expanded TUTORIAL to full width, and added an inline Combat SFX Prompt Forge row plus one-tap RESET SYNTH directly inside the 3-Track Procedural Synth Deck.",
          "#rift-ai Starter Chips & Welcome Scrub: Replaced legacy Suppressor and Disruptor references in #rift-ai starter chips and telemetry banner with Pulsar's 1-Bounce Rail-Laser and Umbra EMP.",
          "Viewport Smoke Test Verification: Added full root-bounds and zero-clipping assertions for the inline SFX prompt input, Forge SFX button, and Reset Synth control in Helm Systems -> Audio.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 186,
      versionTag = "v1.0.186 // BUILD #186",
      releaseDate = "Dec 1, 2026",
      headline = "Unblock Green CI (128px Authored Icon Test Parity), Retire NexusForgeModal & Unmount Star Forge Routing",
      badgeLabel = "STAR FORGE RETIRED",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "128px Authored Icon CI Parity: Updated Build #168 unit test assertions to accept both authored 128x128 WebP icons and procedural 68x68 fallback icons, validated Solaris's dedicated authored Flux Conduit secondary icon, and ensured historical build-version assertions remain forward-compatible.",
          "Retired NexusForgeModal & Unmounted Star Forge Routing: Retired NexusForgeModal.kt cleanly, removed Star Forge state variables, modal scaling bypass, and gamepad shortcuts from MainActivity, and routed any legacy Forge or Audio Synth callbacks cleanly into Helm Systems.",
          "Updated Viewport Smoke Harness: Replaced the retired Star Forge bypass smoke test with virtualViewportScalerAndChangelog_verifyDensityAndDismissal and verified Helm Systems -> Audio Synth Deck and Graphics Mode controls inside root bounds.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 185,
      versionTag = "v1.0.185 // BUILD #185",
      releaseDate = "Nov 30, 2026",
      headline = "#rift-ai Ground-Truth Factual Sync, 8-Ship / Sanctuary Copy Scrub & Live Sprite-Revision Composable Keys",
      badgeLabel = "GROUND-TRUTH SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "#rift-ai Ground-Truth Factual Sync: Synchronized every ship weapon, bounce count, secondary ability, 13-crate instant enhancer, 15.0s Rift Station Sanctuary eviction/lockout timer, and Helm Systems section in RiftNexusKnowledge 1:1 with ShipSpecs and RiftCalibrationState, removing stale Solaris Proximity Flak and 25.0s Sanctuary drift.",
          "8-Ship, Modular Rift Frame, Sanctuary & Stasis Vault Copy Scrub: Updated Auth Screen feature highlights, Pilot Dossier resonance breakdowns, Arena Modes subtitles, and Tactical Codex cards to reflect the 8-Ship Cosmic Roster, Modular Rift Frame, Rift Station Sanctuary, and Stasis Vault with zero legacy terms.",
          "Reactive Sprite-Revision Composable Keys: Wired RiftSpriteBaker.spriteVisualRevision into BuffIconPreview and ShipSpritePreview so Codex, Hangar, and HUD icons refresh immediately when toggling HIGH / LOW GRAPHICS or finishing off-main-thread asset loading.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 184,
      versionTag = "v1.0.184 // BUILD #184",
      releaseDate = "Nov 30, 2026",
      headline = "Live Asset Reactivity, 100% Authored Obstacle / Crate / Weapon Rendering, Low-Graphics Cache Fix & Multiplayer Ongoing-World Join Guard",
      badgeLabel = "ASSET & SYNC POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Reactive Sprite Revision & Instant Asset Refresh: Converted RiftSpriteBaker.spriteVisualRevision and customShip9Version into Compose snapshot state and wired AuthScreen's radar showcase to observe live asset updates so newly decoded DS9 station, 8 cosmic ship hulls, crates, and weapons appear immediately without restart.",
          "100% Authored 3D Obstacles, 128px Icons & Full Low-Graphics Cache Flush: Upgraded authored crate and weapon icon decoding to 128px (including Native Multi and Flux Conduit), added rotated 90-degree / 180-degree authored fallback for arena obstacle variants 2 and 3 plus matching normal/specular bundles, and flushed customBuffIconCache and drawableResIdCache on HIGH / LOW GRAPHICS toggles.",
          "Multiplayer Ongoing-World Join Grace Guard & Bot Max-Flux Sync: Added a 2.5-second join grace window in isLocalObjectiveHost so newly joining pilots with lower UIDs listen for the active host's ongoing sector snapshot instead of overwriting live seeds, bots, or Rifts, and synced bot maxFlux whenever a host-synced bot swaps hull class.",
          "Auth Sanctuary Polish: Updated the Auth Screen radar badge to RIFT STATION • SANCTUARY and added Build #184 regression tests.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 183,
      versionTag = "v1.0.183 // BUILD #183",
      releaseDate = "Nov 30, 2026",
      headline = "Purge Custom Buff Creator Engine Paths, Clean Up Dead Star Forge Hooks & Sync #rift-ai Knowledge",
      badgeLabel = "BUFF CLEANUP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Purged Custom Buff Creator Engine Paths: Removed mutable custom-forged buff registration, prompt buff synthesis, equipAndTestCustomForgedBuff, custom Supply Crate roll overrides, and dead CUSTOM_ORB projectile/special branches so all Supply Crates roll strictly from the canonical 13-Crate Pool and Rift Frame exposes strictly the 15 official non-redundant secondaries.",
          "Cleaned Up Dead Star Forge Hooks in Overwatch Hub: Removed remaining Star Forge navigation pills, CODEX & FORGE subtitle text, and dead full-screen forge stage branches from the Overwatch Hub while routing legacy callbacks cleanly to Helm Systems.",
          "Synced #rift-ai Ground-Truth Knowledge: Updated the RIFT AI system prompt and live telemetry snapshot to remove all retired Star Forge and custom-forged buff references while documenting the embedded 3-Track Procedural Music & Combat SFX Synth Deck, HIGH / LOW GRAPHICS toggle, 8-Ship Cosmic Roster, 13-Crate Pool, 5 Playfield Rifts including Chrono Rift, smooth Hermite netcode, and ongoing Rift world sync.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 182,
      versionTag = "v1.0.182 // BUILD #182",
      releaseDate = "Nov 30, 2026",
      headline = "Retire Star Forge UI & Routing, Expand Procedural Audio & SFX Synth Deck in Helm Systems",
      badgeLabel = "STAR FORGE RETIRED",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Star Forge Retirement Milestone: Consolidated Rift Frame customization inside Hangar -> Rift Frame and brought procedural music and combat SFX synthesis directly into Helm Systems -> Audio.",
          "Preserved Full Procedural Audio & Graphics Pipeline: Kept all 3-Track Procedural Music & Combat SFX Synthesizer capabilities and the HIGH / LOW GRAPHICS display toggle accessible inside Helm Systems.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 181,
      versionTag = "v1.0.181 // BUILD #181",
      releaseDate = "Nov 30, 2026",
      headline = "Cosmic Ship Asset Slugs, High / Low Graphics Toggle (Procedural Fallback Mode) & Smart Auto-Cutout CI Asset Pipeline",
      badgeLabel = "ASSET PIPELINE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "High / Low Graphics Mode Toggle in Helm Systems: Added a persisted GRAPHICS MODE switch in Helm Systems (HIGH • 3D ASSETS vs. LOW • PROCEDURAL) that seamlessly toggles between authored 3D ship and arena art with 2.5D relighting and lightweight procedural graphics for maximum FPS on older devices.",
          "Cosmic Ship Asset Slugs & Skin Tint Fallback: Updated the sprite pipeline to match the 8-Ship Cosmic Roster slugs (pulsar, quasar, orion, umbra, solaris, manta, eclipse, rift_frame) and apply subtle trim tints to base authored hulls whenever a dedicated skin asset is not yet bundled.",
          "Smart Auto-Cutout & Nose-Right CI Asset Pipeline: Upgraded the GitHub Actions drawable-nodpi auto-filer to accept raw JPG/JPEG and black-background drops, flood-fill remove outer backgrounds, square-crop, resize, rotate ships to nose-right, and save lossless WebP while leaving pre-cutout transparent PNG/WebP packs completely untouched.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 180,
      versionTag = "v1.0.180 // BUILD #180",
      releaseDate = "Nov 30, 2026",
      headline = "Persistent Ongoing Rift World Sync — Host-Authoritative Shared Arena Seed, Live Bots, Match Clock & Playfield Rifts",
      badgeLabel = "ONGOING WORLD SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Persistent Ongoing Sector World Snapshots: Added a Firestore ongoing world channel storing the host's active arena seed, match elapsed clock, up to 20 live AI bots, and all active Playfield Rifts so every pilot in a Rift shares the exact same asteroid cover, bots, and anomalies.",
          "Sticky Host Election: Pilots joining or rejoining an ongoing Rift respect the existing active host while snapshots remain live, preventing host stealing and eliminating bot respawn storms in Rift Station Sanctuary on rejoin.",
          "Smooth Host-Synced Bot Kinematics & All-Mode Coverage: Non-host devices smoothly interpolate host-authoritative AI bots and Playfield Rifts across all joined modes including Rift Convergence and Custom Rifts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 179,
      versionTag = "v1.0.179 // BUILD #179",
      releaseDate = "Nov 30, 2026",
      headline = "Butter-Smooth Zero-Jitter Remote Player Interpolation, Unchanged-Packet Deduplication & Clean 95ms Heartbeat Pipeline",
      badgeLabel = "SMOOTH NETCODE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Cubic Hermite Spline Remote Interpolation: Replaced jittery spring resets with smooth Hermite curve interpolation, adaptive arrival timing, bounded dead-reckoning, and smooth heading/aim slerp while skipping redundant local speed clamping on remote ships.",
          "Unchanged-Packet Deduplication & Out-of-Order Drop: Ignored duplicate or older remote kinematic packets so local heartbeat echoes never snap or stall remote pilot motion.",
          "Clean 95ms Heartbeat Pipeline: Filtered out the local user before updating remote pilots, removed redundant cosmetic resyncs from the hot heartbeat loop, and guarded sector updates so they fire only on sector changes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 178,
      versionTag = "v1.0.178 // BUILD #178",
      releaseDate = "Nov 30, 2026",
      headline = "Chrono Rift Codex Entry, Full #rift-ai Ground-Truth Sync & Continuity Audit Lock",
      badgeLabel = "GROUND-TRUTH SYNC",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "Chrono Rift Codex Entry: Added the official Amber-Gold Chrono Rift entry to the Rift Anomalies Codex detailing 45% projectile bullet-time, 0.55x lifetime decay, and 1.5x Secondary cooldown acceleration.",
          "Complete #rift-ai Ground-Truth Synchronization: Rewrote the RIFT AI knowledge base and live telemetry snapshot to reflect the 8-Ship Cosmic Roster, 13-Crate Supply Pool, 5 Playfield Rifts, 5.0s Hexagonal Emergence Shield, and official RIFT nomenclature with zero stale terms.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 177,
      versionTag = "v1.0.177 // BUILD #177",
      releaseDate = "Nov 30, 2026",
      headline = "Chrono Rift — 5th Playfield Rift with Amber-Gold Temporal Dilation, 45% Projectile Bullet-Time & 1.5x Cooldown Acceleration",
      badgeLabel = "CHRONO RIFT",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "Amber-Gold Chrono Rift Anomaly: Added Chrono Rift as the 5th live Playfield Rift with a volumetric amber-gold storm core, soft 1.45x outer temporal field ring, warm scene lighting, and Unstable Rift convergence support.",
          "45% Bullet-Time & 1.5x Secondary Cooldowns: Lasers, non-mine warheads, and Swarm Drones entering the Chrono field slow to 45% speed (0.55x lifetime decay) while ships maneuver at 100% speed and recharge Secondary abilities 1.5x faster.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 176,
      versionTag = "v1.0.176 // BUILD #176",
      releaseDate = "Nov 30, 2026",
      headline = "5-Second Hexagonal Emergence Shield Dome, 2x4 Hangar Grid, Unclipped Rift Frame Badges & < HANGAR Back-Nav",
      badgeLabel = "HEX SHIELD & UI",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "5.0-Second Hexagonal Emergence Shield Dome: Added a zero-GC translucent cyan-blue honeycomb energy dome and 360-to-0 countdown ring around ships emerging from Rift Station Sanctuary or respawning.",
          "2x4 Cosmic Hangar & Unclipped Rift Frame Tiles: Updated Hangar role summaries for the 8-ship cosmic roster, increased Rift Frame weapon tile height to 82dp with crisp 30dp icons and zero font-padding clipping, and added Solaris prismatic bolts plus calibrated 135px Phase Dash in Mini-Rift.",
          "Direct < HANGAR Top-Scoop Back Navigation & Clean Arena Labels: Tapping the top scoop during Hangar Weapon Intel or Compare prompts now returns directly to the ship inside Hangar, and arena banners now use Rift Station Sanctuary, Stasis Vault, Detained, and Tractor Web.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 175,
      versionTag = "v1.0.175 // BUILD #175",
      releaseDate = "Nov 30, 2026",
      headline = "Zero-Redundancy 13-Crate Pool, Fixed +750 Flux Surge & 15-Secondary Rift Frame Parity",
      badgeLabel = "13-CRATE POOL",
      accentColorHex = "#C084FC",
      highlights =
        listOf(
          "Zero-Redundancy 13-Crate Supply Pool: Streamlined Supply Pod drops into 7 unique deployable weapons (Swarm Drones, Shatter Cone, Chakram, Tractor Web, Thermal Lance, Plasma Shield, Holo Phantom) and 6 instant hull enhancers totaling 100% drop weight.",
          "Balanced Toggle Economy & +750 Flux Surge: Fixed Flux Surge to an instant +750 Flux burst, tuned Tractor Web (75F/s), Thermal Lance (105F/s), and Plasma Shield (85F/s) drains, and aligned Rift Frame to 15 unique Secondary modules.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 174,
      versionTag = "v1.0.174 // BUILD #174",
      releaseDate = "Nov 30, 2026",
      headline = "8-Ship Cosmic Roster, Single-Source-of-Truth 8-18s TTK Parity, +10% Bank-Shot Bonus & 5.0s Immune Emergence Shield",
      badgeLabel = "COSMIC ROSTER & TTK",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "8-Ship Cosmic Roster: Focused the fleet into 8 distinct starfighters (Pulsar, Quasar, Orion, Umbra, Solaris, Manta, Eclipse, and Rift Frame) while preserving full profile and sprite compatibility.",
          "8-18s TTK Parity & +10% Bank-Shot Bonus: Unified weapon stats across all hulls for competitive 8 to 18 second engagements, added a +10% damage bonus on ricocheted shots, and upgraded emergence immunity to a full 5.0 seconds.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 173,
      versionTag = "v1.0.173 // BUILD #173",
      releaseDate = "Nov 30, 2026",
      headline = "Click-Only 2-Column Rift Frame Sidebar, Overwatch Install & Top-Scoop Reset, and 2-Primary / 2-Secondary Side-by-Side Weapon Compare",
      badgeLabel = "WEAPON COMPARE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Click-Only 2-Column Rift Frame Weapon Grid: Replaced long-press drag-and-drop and oversized single-column cards with a crisp 2-column icon grid showing 6 to 8 Primary or Secondary weapons at once, paired with a pinned bottom-left COMPARE (N/2) button.",
          "Overwatch INSTALL Bottom Scoop & < RIFT FRAME Top-Scoop Cancel: Tapping any Rift Frame weapon now opens its full Weapon Intel view in Overwatch with an INSTALL button in the bottom scoop and a < RIFT FRAME reset control in the top scoop that returns to the Drydock without installing.",
          "Side-by-Side 2-Primary & 2-Secondary Weapon Comparison: Added head-to-head Primary and Secondary weapon comparison inside Overwatch with green winner highlights across points, DPS, volley damage, speed, cooldown, Flux cost, bounces, and tactical specs.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 172,
      versionTag = "v1.0.172 // BUILD #172",
      releaseDate = "Nov 30, 2026",
      headline = "Unified Rift-Frame-Style Overwatch for All 10 Hulls, True 1:1 Scaled Mini-Rift (Zero Tail Line), Tap-to-Toggle Cosmetic Close-Up & Weapon Intel Popover",
      badgeLabel = "OVERWATCH PARITY",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "True 1:1 World-Scaled Mini-Rift & Static Cosmetic Close-Up: Removed the artificial tail rod behind ships in the Overwatch Mini-Rift, unified all hulls, domes, dashes, mines, and projectiles to one real arena world scale, and added tap-to-toggle static non-spinning hull close-up inspection for skins and halos.",
          "Unified Socket & 100-Point Telemetry Across All 10 Hulls: Matched all 10 ships in Hangar Overwatch to Rift Frame's tappable Primary and Secondary weapon sockets plus 5 chord-safe hull stat tiles with point costs displayed right under every value.",
          "Tappable Weapon & Ability Intel View: Tapping any Primary or Secondary weapon socket now opens live Overwatch Weapon Intel showing real DPS, volley damage, cooldown, shot speed, Flux cost and drain, wall bounces, and tactical descriptions.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 171,
      versionTag = "v1.0.171 // BUILD #171",
      releaseDate = "Nov 30, 2026",
      headline = "Calibrated 1.0x Overwatch Rift Storm Wall Framing (0.910 Sweet Spot Inside Bezel With Zero Dark Gap)",
      badgeLabel = "STORM WALL FIT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Calibrated 1.0x Overwatch Storm Wall Framing: Tuned the circular Overwatch base scale to the 0.910 sweet spot so the full bright cyan volumetric Rift Storm Wall core and sheet lightning remain 100% visible inside the metal bezel opening while its outer glow meets the inner gold rim with zero dark border gap.",
          "Top & Bottom Scoop Clearance: Kept the storm centerline cleanly clear of both the 12 o'clock and 6 o'clock Overwatch scoops while preserving the tightened zoomed pan clamp and clean inner lens from Build #170.",
          "Automated Scale Verification: Added unit test assertions locking the calibrated 0.910 Overwatch storm-wall scale alongside forward-compatible Build #170/#171 version lockstep checks.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 170,
      versionTag = "v1.0.170 // BUILD #170",
      releaseDate = "Nov 30, 2026",
      headline = "Clean Overwatch Lens Without Floating Inner Arcs, Flush 360-Degree Rift Storm Wall Rim & Localized Unstable Rift World Label",
      badgeLabel = "OVERWATCH LENS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Clean Overwatch Optical Aperture: Removed the two floating cyan-blue inner meniscus highlight lines inside the Overwatch window and widened the circular clip aperture cleanly right behind the inner gold rim without intruding into the top or bottom scoops.",
          "Flush 360-Degree Rift Storm Wall & Tighter Zoom Panning: Updated the 1.0x Overwatch base scale so the volumetric Rift Storm Wall extends all the way to the circular Overwatch frame with zero dark border gap, and tightened zoomed pan overshoot so space never drags awkwardly past the storm rim.",
          "Consistent Unstable Rift World Banner: Updated the in-arena Unstable Rift overhead warning to clearly read CLEAR RIFT CORE • 3X SHOCKWAVE, matching the localized core detonation and diminishing outer shockwave rules.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 169,
      versionTag = "v1.0.169 // BUILD #169",
      releaseDate = "Nov 29, 2026",
      headline = "Chord-Safe Zero-Clip Overwatch Telemetry, Right-Side Live-Preview Cosmetics Lists & 1:1 Authentic In-Game Weapons in Mini-Rift",
      badgeLabel = "HANGAR & COSMETICS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Chord-Safe Zero-Clip Overwatch Telemetry: Tapered the bottom stat grid inside the circular Overwatch lens (90% width on the upper row, 76% width on the lower row) with extra bottom clearance on Ships 1 through 9 so MAX SPD, THRUST, and TURN never clip against the circular bezel on phones or tablets.",
          "Right-Side Live-Preview Cosmetics Bay: Replaced the center-hijacking cosmetics carousel with a 3-tab right-side list (Skins, Finishers, Halos) featuring live animated mini-previews in every row, instant equip and Shard unlock controls, and live full-scale previewing inside the Overwatch Mini-Rift without ever hiding ship stats.",
          "1:1 Authentic In-Game Ordnance & Finisher Preview in Mini-Rift: Upgraded the Overwatch Mini-Rift to fire every hull's authentic primary weapon geometry plus true Siege, Proximity, Cluster, Bouncer, Mine, Phase Dash, Cloak EMP, Stasis Dome, Stasis Barrier, Chakram, Hunter Drone, Tractor Beam, Lance Beam, Plasma Shield, and Flux Conduit effects, with instant Kill Finisher detonation previews when browsing Finishers.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 168,
      versionTag = "v1.0.168 // BUILD #168",
      releaseDate = "Nov 29, 2026",
      headline = "Bespoke Supply Crate & Rift Frame Secondary Icons, In-Arena HUD 999 / MAG / AEG / Flux Conduit Radar Parity & Version-Test Hardening",
      badgeLabel = "ICONS & HUD PARITY",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Bespoke Pre-Baked Icons for Crates 16..19 & Rift Frame Secondary Parity: Added dedicated vector emblems for Plasma Shield, Flux Conduit, Magnet Field, and Aegis Plating across Supply Crates, Codex cards, HUD badges, and the Rift Frame Secondary picker.",
          "In-Arena HUD & Radar Parity: Aligned the bottom-right in-arena Rift Shards display to 999 in tester mode, surfaced live Plasma Shield ON plus Magnet Field (MAG) and Aegis Plating (AEG) badges in the powerup dock, and rendered allied and hostile Flux Conduit fields directly on the circular radar minimap.",
          "Rift Frame Secondary Copy & Regression Hardening: Added crisp four-word Rift Frame secondary descriptions for Plasma Shield and Flux Conduit, relaxed historical build-number assertions to forward-compatible bounds, and added automated verification for Builds #166 through #168.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 167,
      versionTag = "v1.0.167 // BUILD #167",
      releaseDate = "Nov 29, 2026",
      headline = "1:1 Live Bot-vs-Bot Bounded Mini-Rift in Overwatch, Dark Gunmetal Target Hull & Safe-Zone Bot Respawn Buffer",
      badgeLabel = "MINI-RIFT & SAFE EXIT",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "1:1 Live Bot-vs-Bot Bounded Mini-Rift in Overwatch: Replaced the old split animation with a full-circle deep-space mini-Rift inside Ship Inspect and Cosmetics Picker where the selected fighter battles a live training bot at true playfield scale with real Newtonian drift, bouncing shots, class abilities, active Hull Skins, Leader Halos, and Kill Finisher detonations.",
          "Dark Gunmetal Tactical Target Hull Sprite: Added a distinct 128x128 brushed-gunmetal stock training hull with amber calibration chevrons and twin thrusters so players can clearly read how each fighter's primary and secondary weapons land and bounce.",
          "Safe-Zone Bot Respawn & Emergence Non-Aggression Buffer: Bots eliminated in Convergence and Flux Core now respawn inside the Safe Zone, steer cleanly outward without firing, and respect a half-Safe-Zone-width emergence buffer where bots never target or shoot ships exiting safety.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 166,
      versionTag = "v1.0.166 // BUILD #166",
      releaseDate = "Nov 29, 2026",
      headline = "Phone-Readable Hangar & Rift Frame Scale, 3-Slot Cosmetics Carousel, Ship & Stat Compare, and Radial Stat Dials",
      badgeLabel = "HANGAR & RADIAL STATS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Phone-Readable Hangar Deck & 2-Ship / Single-Stat Compare: Flipped the top Charged Ship hero card with enlarged text on the left and a larger hull preview on the right, packed the 2x5 ship roster cleanly with zero selection jump, and added a bottom-left COMPARE button plus tappable 2-line stat tiles that rank all 10 ships or compare any two hulls side-by-side.",
          "3-Slot Cosmetics Loadout Bay & Overwatch Carousel: Simplified the right cosmetics wing into three zero-scroll loadout slot cards (Hull Skin, Kill Finisher, Leader Halo) that open a live Overwatch carousel with instant preview, equip, and Rift Shard unlock controls.",
          "Rift Frame < HANGAR Top Scoop, Bottom DONE Scoop & 270-Degree Radial Stat Dials: Replaced Rift Frame's tiny horizontal sliders with five large 2-line stat buttons wired directly to the 270-degree radial dial, added contextual bottom-scoop DONE controls, and routed Rift Frame's top scoop straight back to Hangar Deck.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 165,
      versionTag = "v1.0.165 // BUILD #165",
      releaseDate = "Nov 29, 2026",
      headline = "4 New Supply Crates (Plasma Shield, Magnet Field, Aegis Plating, Flux Conduit) & Universal Aimable Secondaries",
      badgeLabel = "4 CRATES & AIMING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Four New Tactical Supply Crates (20-Crate Pool Rebalanced to 100%): Added Plasma Shield (toggleable crimson-orange damage corona), Flux Conduit (240px allied Flux recharge field), Magnet Field (up to 3x crate pickup reach and pull tethers), and Aegis Plating (10% / 18% / 25% incoming damage reduction until death).",
          "Universal Drag-to-Aim Secondaries & Special Crates: Every directional Secondary and Special Crate — including Phase Dash, Stasis Dome, Flux Conduit, Proximity Mine, Stasis Barrier, Holo Phantom, and Hyper Surge — now supports touch drag aiming and live world-space dashed projection ghosts.",
          "Keep-Caster-Inside Field Projection: Dragging Stasis Dome or Flux Conduit projects the field center outward while keeping your ship safely inside its rim, with zero per-frame render allocations and full regression test coverage.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 164,
      versionTag = "v1.0.164 // BUILD #164",
      releaseDate = "Nov 29, 2026",
      headline = "Localized Unstable Rift Detonation (1x Core Insta-Kill + 3x Shockwave) & Safe Harbor Message Removal",
      badgeLabel = "LOCALIZED RIFTS",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "Localized Unstable Rift Blast Bands: Replaced arena-wide elimination with a 1x Rift-radius lethal core insta-kill and a 3x diminishing shockwave that deals distance-scaled Flux damage and outward knockback while shattering nearby Crystal Asteroids.",
          "Clearer Convergence HUD & Alerts: Removed Safe Harbor shelter instructions from the Unstable Rift HUD banner, merge broadcast, local elimination toast, and Codex entry so pilots focus on clearing the local core and shockwave.",
          "Three-Band Detonation Verification: Updated automated engine tests to verify lethal 1x core kills, survivable diminishing 2x shockwave hits, zero damage beyond 3x radius, and 20-second Crystal Asteroid respawns.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 163,
      versionTag = "v1.0.163 // BUILD #163",
      releaseDate = "Nov 29, 2026",
      headline = "Clean Resonance Crystal Replacement & Exact 6-Sided Hex-Clipped Overwatch Ring Gems",
      badgeLabel = "CRYSTAL & HEX FIT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Zero Old Blue Crystal on the Resonance Hub Badge: Replaced the oval overlay with pixel-level blue-crystal cutout and metallic glare neutralization inside the tuning-fork chamber, then seated a tight-trimmed purple-cyan Resonance shard cleanly in the gold cradle.",
          "Exact 6-Sided Hex-Clipped Overwatch Ring Gems: Neutralized old blue spill around all six bezel mounts and clipped core-cropped Resonance shards strictly inside each 6-sided cavity with recessed inner shadows, cut-gem facet highlights, and flush seating grooves across both authored and procedural ring art.",
          "Opaque-Bounds Trim Helper & Regression Verification: Added a shared opaque-bounds bitmap trimmer to eliminate transparent padding drift and added unit tests verifying tight bounds, Hub Resonance badge, Overwatch outer ring compositing, and Build #163 version lockstep.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 162,
      versionTag = "v1.0.162 // BUILD #162",
      releaseDate = "Nov 29, 2026",
      headline = "Pre-Launch Hangar Mini-Playfield Orientation, Single-Charge Drydock & Per-Ship Cosmetic Cloud Sync",
      badgeLabel = "HANGAR POLISH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Mini-Playfield Orientation & Twinfang Multi-Fire Showcase: Removed the extra 90-degree ship rotation so every hull faces straight right toward the target drone, and enabled Twinfang's native 4-bolt fan burst preview in the Overwatch mini-playfield.",
          "Accurate Twinfang & Disruptor Secondary Telemetry: Updated Ship Inspect telemetry to report Twinfang's 0-Flux 4X Multi-Fire toggle and Disruptor's live Cloak Flux drain rate plus 0-Flux EMP cooldown.",
          "Single-Charge Rift Frame Drydock & Cloud Cosmetic Sync: Removed redundant inner Charge buttons in the Rift Frame wing and Overwatch drydock so the bottom scoop remains the single Charge control, and wired per-ship Hangar cosmetic purchases and equips directly to cloud sync and prize audio feedback.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 161,
      versionTag = "v1.0.161 // BUILD #161",
      releaseDate = "Nov 29, 2026",
      headline = "Hangar Deck Overhaul, Split Live Overwatch Mini-Playfield, Per-Ship Cosmetics & Top-Scoop Hub Return",
      badgeLabel = "HANGAR OVERHAUL",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Redesigned Hangar Deck & Seamless Rift Frame Flow: Placed the Charged Ship hero card above a fixed 2-column All-10 ship roster on the left wing, mounted live per-ship Cosmetics (Skins, Finishers, and Halos with zero Warp tab) on the right wing across Hangar and Rift Frame, and added a direct Customize swap on Ship 10 with a quick back-to-ships toggle.",
          "Split Live Mini-Playfield & Real-Unit Telemetry: Replaced idle ship spin and abstract bars inside Overwatch Ship Inspect with a live mini-playfield demonstrating each ship's primary fire, secondary ability, and previewed cosmetics above real-unit weapon and physics telemetry (Max Flux, Regen, Afterburner Speed and Drain, Max Speed, Thrust, and Turn Rate), anchored with a bottom-scoop Charge button.",
          "Top-Scoop Hub Navigation, Convergence Polish & 999 Tester Treasury: Made the enlarged top scoop a tappable return-to-Hub control across all side bays, removed redundant top-left back buttons, shortened Sector Convergence labels to Convergence, swapped the Hub Shard pod to the Shard Bundle emblem with 999 balance, added Pilot Dossier edge padding and 50-Shard rename badge, and synced the viewport smoke harness.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 160,
      versionTag = "v1.0.160 // BUILD #160",
      releaseDate = "Nov 29, 2026",
      headline = "Per-Ship Paid Cosmetic Storage & Sync, 80% Scaled Utility Costs & Universal Crystal Swap",
      badgeLabel = "PER-SHIP & CRYSTALS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Per-Ship Paid Cosmetics & Cloud Sync: Added per-ship ownership and equip storage for paid Skins, Finishers, and Halos while keeping earned Resonance rewards universal across all 10 hulls, preserved per-ship purchases through telemetry resets, removed Warp cosmetic persistence, and synced per-ship cosmetics across cloud saves and live combat.",
          "80% Downscaled Callsign, Forge & Daily Sweep Costs: Scaled subsequent callsign renames from 250 to 50 Rift Shards (first rename remains free), Hull Forge redesigns from 150 to 30 Shards, default starting balances from 150 to 30 Shards, and the Daily Directives sweep bonus from 100 to 20 Shards.",
          "Universal Resonance Crystal & Shard Icon Swap: Unified the jagged Resonance crystal across the Resonance crest, Hub Resonance badge, and all six Overwatch outer ring sockets while routing the Hub Shard icon through the Shard Store bundle artwork.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 159,
      versionTag = "v1.0.159 // BUILD #159",
      releaseDate = "Nov 29, 2026",
      headline = "80% Rift Shard Economy Downscale, Zero-Base Ephemeral Bots, Warp Removal & Rift Frame Defaults",
      badgeLabel = "ECONOMY & BOTS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "80% Rift Shard Economy Downscale: Scaled the dormant tester balance to 999 Rift Shards, fresh-start balances to 30 Rift Shards, Shard Store packs to 50 through 1,000 total Shards at existing prices, Daily Directives to 8/10/12 Shards (+20 sweep), and the Frame B unlock to 50 Rift Shards.",
          "Zero-Base Ephemeral Bot Resonance & Anti-Farm Cap: Removed seeded bot Resonance tiers so every AI bot spawns at 0 Resonance across all modes and Overwatch previews, earns Resonance only inside its active Rift, resets to 0 on new matches, floors at 0 on elimination, and grants tightly capped 1 to 6 Resonance to human attackers.",
          "Warp Cosmetic Removal, Earned + Visual-Test Cosmetics & Default Naming: Removed Warp cosmetics completely, paired earned Resonance Kill Finishers and Leader Halos plus Ship Skins with one paid visual-test cosmetic per category while commercial packs stay disabled, shortened Sector Convergence to Convergence, and defaulted all five Rift Frame slots to Rift Frame until renamed.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 158,
      versionTag = "v1.0.158 // BUILD #158",
      releaseDate = "Nov 29, 2026",
      headline = "Final Terminology Cleanup, Zero-Exception Copy Guard & Overwatch Scoop Bounds Verification",
      badgeLabel = "TERMINOLOGY & SMOKE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Squadron Directive & Hyper Surge Terminology Cleanup: Updated the 10-elimination daily directive title to Squadron Vanguard and aligned Hyper Surge tactical notes to High-Resonance Targets for consistent phrasing across every Hub and Codex bay.",
          "Zero-Exception UI Copy & Tester Treasury Verification: Removed the temporary copy-scanner exemption in the automated smoke harness, added regression checks against legacy target wording, and verified the 999,999 tester Rift Shards readout directly on the live Rift Hub.",
          "Overwatch Top & Bottom Scoop Viewport Bounds Guard: Expanded automated phone (960x540) and 8.8-inch tablet (16:10) smoke checks to verify both upper and lower circular Overwatch scoop readouts remain completely unclipped inside screen bounds.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 157,
      versionTag = "v1.0.157 // BUILD #157",
      releaseDate = "Nov 29, 2026",
      headline = "Newest-First Index-Free Cloud Streams, Combat Listener Gating & Off-Main-Thread Asset Boot",
      badgeLabel = "CLOUD STREAMS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Newest-First Combat & Subspace Comms Streams Without Composite Indexes: Added chronological sortable document IDs and descending document-ID ordering across live combat events, Subspace Comms, and bug report cards so active sectors always receive the latest traffic with zero custom Firestore composite indexes.",
          "Combat-Idle Non-Combat Listener Gating With Instant Cache Fallback: Automatically pauses background Leaderboard, Syndicate directory, Subspace Comms, and Public Custom Game Firestore listeners during active Rift dogfights while preserving cached Hub state with zero flicker when returning to the Rift Hub.",
          "Off-Main-Thread Startup Asset Initialization: Moved Rift Station and Supply Pod asset loading onto a background worker thread and trimmed artificial splash waits for faster cold startup on phones and tablets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 156,
      versionTag = "v1.0.156 // BUILD #156",
      releaseDate = "Nov 29, 2026",
      headline = "Automated Phone & Tablet Viewport Smoke Harness, Wing Clipping Fix & Blocking Pre-Publish Test Gate",
      badgeLabel = "CI SMOKE HARNESS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Automated Multi-Viewport UI Smoke Harness: Added deterministic Robolectric Compose UI tests covering both 960x540 phone and 16:10 8.8-inch tablet layouts across the Welcome briefing, 6-step Hub guide, Hangar, Rift Frame Drydock, Resonance, Active Rifts, Subspace Comms, Squadron, Syndicates, Pilot Dossier, Rift Shards, Helm Systems, Codex, Patch Log, 1:1 Star Forge density bypass, and background audio silence.",
          "Phone Wing Width Clamping Fix: Tightened tablet layout detection and bounded Hub side-wing width against the Overwatch ring radius so left and right corner pods stay completely inside the viewport with zero horizontal clipping on phones and tablets.",
          "Blocking Pre-Publish CI Test Gate: Updated the GitHub build pipeline to run the full unit and viewport smoke test suite before compiling release bundles, halting publication on any failure and attaching the test output tail to the build summary.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 155,
      versionTag = "v1.0.155 // BUILD #155",
      releaseDate = "Nov 29, 2026",
      headline = "Asset-First 2.5D Ship, Obstacle & Station Relighting Loader & High-CCU Cloud Fanout Guardrails",
      badgeLabel = "ASSET & CLOUD SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Asset-First 2.5D Starfighter, Obstacle, Station & Emblem Loader: Upgraded the sprite pipeline to load authored drawable-nodpi artwork first for all 10 starfighter hulls and skins, Space Obstacles, Rift Station Safe Harbor, Supply Pods, and weapon or buff emblems, with automatic hostile tinting and seamless fallback to existing procedural artwork.",
          "Authored Tangent-Space Normal & Specular Map Relighting: Paired authored color sprites with matched normal and specular maps using opaque premultiply-safe packing for the 160-slot 2.5D relighting shader, preserving live weapon-flash and Rift lighting reflections without clipping.",
          "High-CCU Cloud Fanout & Read Guardrails: Eliminated redundant pre-write Firestore reads and no-op profile or leaderboard writes, added single-index-safe query limits across live sector and comms feeds, paused the global online pilot directory while actively fighting inside a Rift, and slowed idle Rift Hub presence heartbeats to cut cloud read and write load at scale.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 154,
      versionTag = "v1.0.154 // BUILD #154",
      releaseDate = "Nov 29, 2026",
      headline = "Expanded Tablet-to-GitHub 3D & Normal-Map Asset Auto-Filer With AAPT2 Resource Sanitization",
      badgeLabel = "ASSET AUTO-FILER",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Expanded Tablet-to-GitHub 3D & 2.5D Normal-Map Auto-Filer: Widened the automated drawable-nodpi GitHub workflow unpacker across both zip archives and loose uploads in incoming-assets and the repository root to file authored Hub icons and backgrounds (ic_hub_*, bg_hub_*), 2.5D starfighter hulls and skins (ship_*), Space Obstacles (obs_*), Rift Station Safe Harbor art (station_*), Supply Pods (pod_*), weapon and buff emblems (wpn_*, buff_*), and matched tangent-space normal and specular maps (*_nrm, *_spec).",
          "AAPT2-Safe Drawable Name Sanitization & Mobile Zip Hygiene: Added automatic stem normalization (lowercase a-z, 0-9, and single underscores, safe prefixing for leading digits or reserved keywords) plus zero-byte and mobile/macOS metadata skipping (__MACOSX, .DS_Store, ._*) so browser and tablet asset drops never trigger Android resource merger failures.",
          "Expanded Asset Zip Cleanup & Live Drive Manifest Categorization: Added automatic post-extraction cleanup for *rift_assets*.zip, *ship_assets*.zip, and *normal_assets*.zip alongside *drawable_nodpi*.zip, *3d_assets*.zip, and *3d_drawables*.zip, and annotated normal/specular vs. color drawables in the synced Google Drive slice index.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 153,
      versionTag = "v1.0.153 // BUILD #153",
      releaseDate = "Nov 29, 2026",
      headline = "Clean Un-Layered Overwatch Crystals, Jagged Triad-Bounded Side Lightning, Exact Resonance Lightning Crystal Symbol Everywhere, Purple Rift Shard Count, Top-Left Dossier Cleanup & Hub vs. In-Rift Pilot Counts",
      badgeLabel = "OVERWATCH CRYSTALS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Clean Un-Layered Overwatch Crystals: Removed the overlapping procedural cross-glint lines over the six Overwatch bezel crystals so the authored 3D faceted sapphire-cyan crystals show cleanly with only a subtle radial breathing glow.",
          "Jagged Triad-Bounded Side Conduit Lightning: Replaced smooth sine arcs and corner trench spurs with authentic 16-step jagged, midpoint-displaced forked electric filaments and a crackling sister strand locked strictly between the three left crystals and three right crystals, saving full-ring cyan and solar-gold surges for ship charging.",
          "Exact Resonance Lightning Crystal Symbol Everywhere: Unified every Resonance icon across the Hub cards, Overwatch readouts, and in-match HUD to use the upright faceted sapphire-cyan lightning crystal with reactive refresh on startup.",
          "Purple Rift Shard Balance & Clean Top-Left Dossier Pod: Styled the bottom-left Rift Shard readout in vivid amethyst purple to match the jagged gem, and simplified the top-left pod subtitle to PILOT DOSSIER while keeping your live Conduit Rank featured on the RESONANCE wing card.",
          "Split Hub vs. In-Rift Live Pilot Counts: Separated live pilot counts on Screen 1 so SUBSPACE COMMS reports pilots currently online in the Rift Hub while ACTIVE RIFTS reports only pilots actively flying inside live Rifts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 152,
      versionTag = "v1.0.152 // BUILD #152",
      releaseDate = "Nov 29, 2026",
      headline = "Ultra-Slim Option B Open Concave U-Scoop Overwatch Frame, Anchored Top & Bottom Scoop Pocket Readouts, Slim-Channel Resonance Conduit Lightning & Welcome Reticle Polish",
      badgeLabel = "SLIM U-SCOOP RING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Ultra-Slim Open U-Scoop Overwatch Frame: Expanded the circular Overwatch playfield window to fill the 87.2% inner aperture of the ultra-slim machined bezel, keeping the live arena and storm wall tucked cleanly behind the burnished-gold inner lip with open concave U-scoop pockets at 12 and 6 o'clock.",
          "Anchored Top & Bottom U-Scoop Pocket Readouts: Positioned the two-line OVERWATCH header (or active RIFT HUB window title) dead-center inside the open top U-scoop pocket above the gold arch, and floated the live timer, average Resonance, active pilot count, and 1x zoom reset cleanly inside the open bottom U-scoop pocket below the lower arch.",
          "Slim-Channel Crystal Facets & Conduit Lightning: Re-aligned all six hexagonal Resonance crystals and their diamond-facet glints along the slim side channel, tightening the pulsing multi-layer sapphire-cyan lightning arcs inside the recessed groove while keeping both scoops clear until a full-ring ship charge surge.",
          "Welcome Briefing Reticle Polish: Removed duplicate inner corner brackets on the Welcome briefing Tutorial button so its edges never collide with the outer Welcome frame.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 151,
      versionTag = "v1.0.151 // BUILD #151",
      releaseDate = "Nov 29, 2026",
      headline = "True 1:1 Un-Warped Scoop 1 Overwatch Frame, Split Top & Bottom Scoop Readouts, Resonance-Matched Crystal Facets & Conduit Lightning, and Enlarged 46dp Jagged Rift Shard",
      badgeLabel = "CRYSTALS & SHARD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True 1:1 Un-Warped Scoop 1 Overwatch Frame: Upgraded the Hub artwork pipeline to decode the Overwatch outer frame at high resolution and draw it at a crisp 1:1 square fit, matching the live circular playfield cleanly to the inner gold lip so storm walls never bleed into the top or bottom scoops.",
          "Split Top & Bottom Scoop Readouts: Anchored the two-line OVERWATCH header (or active RIFT HUB window title) dead-center inside the 12 o'clock concave notch, and moved the live countdown timer, average Resonance, active pilot count, and 1x zoom reset directly onto the recessed 6 o'clock dark gunmetal plate.",
          "Resonance-Matched Crystal Facets & Pulsing Conduit Lightning: Locked all six glowing sapphire-cyan crystals to their exact bezel mounts with diamond-facet cross-glints and multi-layer sapphire-cyan lightning arcs rippling along the recessed left and right conduit trenches—surging full-ring in cyan and solar gold whenever you charge a ship.",
          "Enlarged Vivid Jagged Rift Shard Button: Enlarged the bottom-left Rift Shard emblem to 46dp with a tight dark-indigo and cyan radial contrast halo behind the gem and crisp white-ice balance numbers directly beneath.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 150,
      versionTag = "v1.0.150 // BUILD #150",
      releaseDate = "Nov 29, 2026",
      headline = "Stationary Scooped Overwatch Frame with Crystal Lightning, Universal Scoop Window Identifier, Single Jagged Rift Shard, Hub-First Startup & Plain-English Welcome/Tutorial",
      badgeLabel = "SCOOP HUB & WELCOME",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Stationary Scooped Overwatch Frame & Side-Crystal Lightning: Locked the circular Overwatch bezel into a stationary machined frame with symmetrical 12 and 6 o'clock recessed scoops and 6 glowing sapphire-cyan crystals on the left and right arcs that fire subtle intermittent cyan lightning arcs — surging with high-voltage cyan and gold lightning whenever you charge a ship.",
          "Universal Top-Scoop Window Identifier: Anchored the centered OVERWATCH readout directly over the 12 o'clock scoop on the Main Rift Hub and Overwatch Inspect views, and added a clean two-line RIFT HUB window identifier in the same top scoop for Hangar Deck, Rift Frame, Resonance, Shard Store, Pilot Dossier, Syndicates, Squadron, Active Rifts, and Helm Systems.",
          "Single Jagged Rift Shard Button: Replaced the bottom-left Shard Store text stack with a dedicated single jagged Rift Shard crystal emblem with subtle animated inner cyan/magenta shimmer and your live shard balance directly underneath.",
          "Hub-First Startup & Plain-English Welcome/Tutorial: All pilots now launch directly into the Main Rift Hub instead of being forced into Practice Rift. Drifters and first-time Sworn Pilots receive a clear floating Welcome briefing with Tutorial and Skip options, and the 6-step Hub Guide now uses straightforward plain-English explanations of drift flight, Flux, Rifts, Resonance, balanced 100-point ships, and Daily Directives.",
          "Newest-Wins Asset Auto-Filer & Zip Cleanup: Updated the GitHub build pipeline to unpack uploaded 3D Hub asset zips oldest-to-newest so newer art always wins, automatically remove unpacked asset zips from both incoming-assets and repo root, and rebase safely before pushing.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 149,
      versionTag = "v1.0.149 // BUILD #149",
      releaseDate = "Nov 28, 2026",
      headline = "Screen 1 Authored 3D Drawable Pipeline, GitHub Auto-Filer, Stationary Hangar Launch Pad, Animated 2-Layer Slim Overwatch Bezel & Inward Corner Pods",
      badgeLabel = "3D HUB ASSETS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Authored 3D Asset-First Pipeline & Dark-Metallic Fallbacks: Added an asset-first Hub loader that automatically decodes authored high-DPI PNG or WebP artwork from drawable-nodpi for Hangar Pad, Resonance, Subspace Comms, Active Rifts, Shard Store, and the 2-layer Overwatch bezel, falling back cleanly to dark-gunmetal, burnished-gold, and sapphire-cyan hard-surface 3D renders with zero white washout or outer 2D circles.",
          "GitHub Auto-Filer & Google Drive Asset Inventory: Added an automatic workflow step that unpacks uploaded 3D Hub asset zips or image files directly into drawable-nodpi and updates the Google Drive slice index with a live Drawable-Nodpi Binary Assets inventory.",
          "Stationary Hangar Launch Pad & Orbiting Flux Purge: Replaced the spinning Hangar Deck ship and orbiting Flux icon ring with a stationary upward-pointing docked hull resting over a grounded contact shadow on a 3D launch pad, removed colored background haze behind Hub hero icons, and enlarged Hub station emblems.",
          "Animated 2-Layer Slim Overwatch Bezel & Inward Corner Pods: Replaced the multi-line 2D Overwatch bezel with an 86.5%-open machined metallic outer clamp frame layered over a slow counter-rotating inner vernier ring and pulsing cyan optical meniscus, and tucked both Hub wings and all four phone/tablet corner pods inward along the circular Overwatch curve.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 148,
      versionTag = "v1.0.148 // BUILD #148",
      releaseDate = "Nov 28, 2026",
      headline = "Screen 1 Main Rift Hub Redesign, Tactile 3D Menu Icons & Full Divider Purge",
      badgeLabel = "HUB CROWN & CLEANUP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Tactile 3D Sculpted Hub Icons: Replaced the flat 2D circular menu drawings for Resonance, Subspace Comms, Active Rifts, and Shard Store with cached 192x192 procedural 3D raymarched emblems featuring 3/4 tilted depth, glossy clearcoat highlights, vibrant shadow ramps, emissive cores, crisp outer ink contours, and soft drop shadows prewarmed at startup.",
          "Centered Overwatch Crown & Full Divider Purge: Removed the cockpit visor horizon hairlines, corner-pod laser filaments, unselected card underlines, Hub-stage sector chevrons, top-right launch badge, and top-left Switch Account shortcut, centering a clean 3-line OVERWATCH crown directly above the full-height circular Overwatch ring.",
          "Decluttered 4-Station Hub Wings & Balanced Corner Pods: Enlarged the 4 primary Hub station icons, removed redundant filler subtitles, added live ship Resonance beneath Hangar Deck, displayed live online pilot counts on Subspace Comms and Active Rifts, paired Tutorial with Shard Store on the bottom-left pod, aligned Helm Systems cleanly top-right, and simplified Syndicates and Squadron readouts on the bottom-right pod.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 147,
      versionTag = "v1.0.147 // BUILD #147",
      releaseDate = "Nov 28, 2026",
      headline = "Live Host Broadcast Physics Wiring, Numberless Accessible Tutorial & Spectator HUD Controls, Squadron/Syndicate Sync & Unit Test Alignment",
      badgeLabel = "HOST PHYSICS & HUD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "End-to-End Host Broadcast Physics Wiring: Persisted the Custom Rift Host Broadcast Physics toggle across sessions and wired it directly into RiftViewModel room publication so LIVE custom rooms automatically broadcast Star Forge physics calibration and 5%-step damage/flux scales to joining pilots while LOCAL rooms keep overrides strictly local.",
          "Numberless Tutorial Hull Switcher, Accessible HUD Controls & Accurate Convergence Warnings: Replaced numeric hull indices in the Practice Tutorial bar with numberless 3-letter hull callouts (VIP through FRM), expanded tutorial and Ally Spectator selector hit targets to 48dp minimum without enlarging visual bar silhouettes, and updated Unstable Rift warnings to reflect lethal convergence outside Safe Harbor.",
          "Squadron/Syndicate Sync & Green Consistency Suite: Replaced remaining legacy roster copy with Squadron wording, preserved Syndicate tags and names during engine JSON stats sync, and aligned the full Robolectric engine consistency test suite with active match physics, tester Shard balances, the 16-crate drop table, lethal Unstable Rift convergence, and host broadcast toggle behavior.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 146,
      versionTag = "v1.0.146 // BUILD #146",
      releaseDate = "Nov 28, 2026",
      headline = "Automatic Google Drive Live Codebase, Commit Diff & Zero-Truncation Slice Sync",
      badgeLabel = "DRIVE LIVE SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Zero-Truncation Live Codebase Slicing: Added an automated Google Drive sync step in GitHub Actions that packages all clean repository text sources into line-accurate slices capped at 155 KB each, splitting large Kotlin files cleanly on newline boundaries with exact part and line-range headers while strictly excluding keystores, signing certificates, and Firebase or local secret configs.",
          "Automated Build Summary, Commit Diff & Slice Index: Configured two-commit checkout history so every workflow run publishes a concise build summary with Gradle log status and commit diff alongside a full slice index mapping every source file to its exact slice filenames and line ranges.",
          "Resilient Batched Webhook Sync & Stale Pruning: Implemented URL normalization, secret-safe logging, batched HTTPS webhook uploads with Apps Script redirect handling, automatic pruning of stale slice files on final batch success, and non-blocking execution so APK and Play Store AAB releases always complete uninterrupted.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 145,
      versionTag = "v1.0.145 // BUILD #145",
      releaseDate = "Nov 28, 2026",
      headline = "4-Volume Auto-Rollover GitHub Codebase Snapshot Bundler & Final Legacy Modal Retirement",
      badgeLabel = "4-VOLUME SNAPSHOT & CLEANUP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "4-Volume Auto-Rollover GitHub Codebase Snapshot Bundler: Upgraded the GitHub Actions snapshot workflow to split repository codebases into 4 domain volumes (Core & Data with build log and full repository manifest, Engine, Hub UI, and Forge & HUD UI) with automatic 1.4 MB part rollover, strict exclusion of keystores, signing certificates, and Firebase/local secret configs, and automatic cleanup of the legacy single-file snapshot asset across the snapshot branch, workflow artifacts, and latest GitHub Release.",
          "Final Legacy Modal Retirement: Retired the remaining unmounted SyndicatesModal and CodexModal standalone files cleanly in place now that Syndicates, 5-Slot Squadron management, and the Rift Codex run live inside the spatial Rift Hub side bays and circular Overwatch lens, leaving zero dead modal code or unused imports.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 144,
      versionTag = "v1.0.144 // BUILD #144",
      releaseDate = "Nov 28, 2026",
      headline = "Drifter & Multi-Account Reset Isolation, Secondary Account Tutorial Fix, Scoped Squadron Stats & Settings/Shard Modal Retirement",
      badgeLabel = "MULTI-ACCOUNT & MODAL CLEANUP",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Drifter & Multi-Account Reset Isolation: Resolved active Drifter device UIDs inside local pilot resets and telemetry wipes, re-seeded Rift Drifters affiliation while preserving active callsigns, removed the shared charged-ship clear from MainActivity, preserved permanent Frame B ownership across resets, stamped progression timestamps, and pushed cloud progression so stale cloud snapshots cannot overwrite a reset.",
          "Secondary Account Tutorial Fix & UID-Scoped Squadron Stats: Scoped first-time flight tutorial career checks, startup sprite prewarming, tutorial completion flags, and Squadron tier elimination/peak counters strictly by pilot UID, and routed Squadron and Private Rift recruitment posts directly to #squadron-lfg.",
          "Legacy Settings & Shard Store Modal Retirement: Retired the unmounted standalone SettingsModal and RiftShardsStoreModal implementations now that Helm Systems and the Rift Shard Store run live inside the spatial Rift Hub and circular Overwatch stage, eliminating dead legacy code while keeping full compilation safety.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 143,
      versionTag = "v1.0.143 // BUILD #143",
      releaseDate = "Nov 28, 2026",
      headline = "Multi-Account Reset Isolation, UID-Scoped Squadron & Friends, Daily Directive Hull Resonance Hydration & Cloud Syndicate Leave Sync",
      badgeLabel = "RESET ISOLATION & CLOUD LEAVE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Non-Destructive Multi-Account Reset & Legacy Guards: Replaced full preference clears during local pilot resets and telemetry wipes with strict per-UID key cleanup that preserves other Google accounts, custom Syndicate directories, pilot callsigns, and permanent Frame B and Ship Skin Shard unlocks, while guarding legacy unscoped reads and writes across Shards, peak Resonance, custom Frame loadouts, and customization points.",
          "UID-Scoped Squadron, Friends & Hub Ship Charge: Scoped active Squadron tags, verified Friends lists, Syndicate roster lookups, and Hub Charged Ship preferences strictly by pilot UID so switching accounts on a shared device never leaks another pilot's Squadron, Friends, or preferred ship.",
          "Daily Directive Hull Resonance Hydration & Cloud Syndicate Leave Sync: Credited Daily Directive and Daily Sweep Resonance rewards to the active pilot's hull with immediate engine per-ship Resonance, Frame slot, and cosmetic refresh, enabled 1-character Syndicate cloud charters, and persisted explicit Syndicate leaves to Unaffiliated across both cloud Dossiers and cross-device progression snapshots.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 142,
      versionTag = "v1.0.142 // BUILD #142",
      releaseDate = "Nov 28, 2026",
      headline = "UID-Scoped Syndicate Persistence, Multi-Account Isolation & End-to-End Cloud Progression Sync",
      badgeLabel = "SYNDICATE UID & CLOUD SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "UID-Scoped Syndicates & Multi-Account Isolation: Scoped Syndicate creation, 15-day lock checks, roster lookups, Syndicate service history, Peak Sortie snapshots, combat stats, and preferred ship storage strictly by pilot UID so secondary Google accounts on the same device never inherit or overwrite another pilot's Syndicate membership or career records.",
          "Session-Safe Cloud Progression Sync: Added process session instance IDs and per-pilot progression timestamps to cloud progression exports and merges so Firestore self-echoes never revert live Resonance drops or Drydock edits, while newer device snapshots cleanly sync per-ship Resonance, Frame loadouts, and verified cosmetics alongside monotonic career totals and permanent Shard unlock unions.",
          "Live End-to-End Cloud Progression Pipeline: Wired a conflated 1.2-second paced cloud progression writer and live Firestore stream through the ViewModel, MainActivity, and Star Forge cosmetic turntable, preserving real Syndicate names on cloud Dossiers and preventing cached cloud snapshots from reverting deliberate Syndicate leaves.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 141,
      versionTag = "v1.0.141 // BUILD #141",
      releaseDate = "Nov 28, 2026",
      headline = "Rift Frame Drydock Canonical Weapon Subtitles, Pure-Light Buff Preview Hoisting & Cleanup Pass 1",
      badgeLabel = "DRYDOCK SUBTITLES & MODAL RETIREMENT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Canonical Rift Frame Weapon Subtitles: Replaced legacy weapon and ability identifiers in the Rift Frame Drydock with exact canonical mappings across all 9 Primary weapons and all 23 Secondary abilities, with parenthetical-safe fallback phrasing for forged supply crate abilities.",
          "Pure-Light Buff Preview & Sprite Helper Hoisting: Moved BuffIconPreview and ShipSpritePreview into the live Hub deck module and upgraded BuffIconPreview from a boxed dark frame to a borderless radial light halo matching the 3D cockpit projection style.",
          "Legacy Standalone Modal Cleanup (Pass 1): Retired the unused standalone Codex, Pilot Dossier, and Hangar modal implementations now that all three decks run live inside the spatial Rift Hub and circular Overwatch stage, reducing dead code while keeping full compatibility.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 140,
      versionTag = "v1.0.140 // BUILD #140",
      releaseDate = "Nov 27, 2026",
      headline = "End-to-End Live Routing Fixes, UGC Block/Report Safety, Squadron Slot Management, Helm HUD Drag & 2.5D Quality Sync, Syndicate Invites & Dossier/Codex Surfacing",
      badgeLabel = "ROUTING, UGC & DOSSIER",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Subspace Comms Routing & UGC Pilot Safety: Fixed shared build Ask AI routing to open #rift-ai directly, unified #squadron-lfg and #strike-lfg channel keys, filtered blocked pilots out of Comms and Squadron lists, and added borderless 48dp Block/Unblock and Report safety controls inside circular Overwatch Pilot Inspect.",
          "Live Squadron Slot Management & Helm Controls Upgrade: Replaced dead Squadron slot clicks with leader Squadron Tag renaming, wingmate removal confirmation, and open-slot invite guidance; synced Helm Graphics Quality tiers directly to live 2.5D point-light relighting, fixed Tactical Codex to open on Basics, and added Reposition Arena HUD with clean return to Helm Controls.",
          "Syndicate Invites, Dossier Peak Sortie & Codex Obstacles: Wired real pilot eliminations, Sworn Pilot and 15-day transfer cooldown guards, cloud-synced Invite-Only controls, and live incoming Syndicate invites; surfaced Peak Resonance Sortie with Executioner telemetry and Syndicate Service Records in Pilot Dossier, plus Crystal Asteroids and Armed Orbital Stations in Tactical Codex.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 139,
      versionTag = "v1.0.139 // BUILD #139",
      releaseDate = "Nov 27, 2026",
      headline = "Pure-Light Cockpit Reticle Polish for Overwatch Rift Frame Drydock Sockets, Laser Stat Filaments & Hub Guide Hologram",
      badgeLabel = "COCKPIT RETICLES & FILAMENTS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Pure-Light Rift Frame Drydock Sockets: Replaced the boxed Primary and Mod/Buff drop sockets inside the circular Overwatch Drydock with open 4-corner glowing cockpit targeting reticles and radial gold hover blooms while preserving exact drag-and-drop hit-testing.",
          "Laser Stat Filaments in Drydock: Upgraded all five 100-Point hull allocation bars (Flux, Regen, Speed, Thrust, and Turn) from boxy rectangles to sleek luminous laser filaments with glowing endpoint beads and identical tap-and-drag budget scrubbing.",
          "Borderless Hub Guide Hologram: Restyled the 6-step Hub Guided Tour coachmark from an opaque rounded card into a floating 3D cockpit hologram with an elliptical radial legibility feather, pulsing corner targeting brackets, tapered top and bottom laser hairlines, and 48dp borderless reticle actions.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 138,
      versionTag = "v1.0.138 // BUILD #138",
      releaseDate = "Nov 27, 2026",
      headline = "Full-Screen Deep-Space Cockpit Canopy Backdrop, 1.28x Hero Spotlight Blossom, Equator Chord Clearance, Pure-Light Overwatch Reticles & 2.5D Skinned Store Hulls",
      badgeLabel = "DEEP-SPACE CANOPY & SPOTLIGHTS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Full-Screen Live Deep-Space Cockpit Backdrop & Optical Visor Collar: Expanded the live starfield, feathered nebulae, crescent moon, and spiral galaxy edge-to-edge behind the entire Rift Hub with gentle ambient drift, stripped opaque dark backdrop slabs in favor of translucent pilot-helmet visor horizon hairlines and a soft corner vignette, and lightened the circular Overwatch bezel into a translucent optical glass collar with calibrated 72-tick vernier markings.",
          "1.28x Hero Spotlight Blossom & Equator Chord Clearance: Enlarged Hub station art and active spotlights across Hangar, Ranked Modes, Tactical Codex, Conduit Rank Track, Rift Frame Cosmetics, and Shard Packs with smooth scale-up animations while compacting unfocused peers for full-wing simultaneous visibility, and added inner equator clearance below sub-bay headers so content never overlaps the circular Overwatch ring.",
          "Pure-Light Overwatch Reticles & Live 2.5D Skinned Store Hulls: Converted remaining boxed action pills inside circular Overwatch prompts into borderless glowing targeting reticles with accessible 48dp targets, and upgraded Shard Store and Rift Frame ship skin previews from flat color swatches to live spinning 256x256 normal-mapped 2.5D starfighters.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 137,
      versionTag = "v1.0.137 // BUILD #137",
      releaseDate = "Nov 27, 2026",
      headline = "3D Cockpit Holographic HUD Overhaul: Inward-Tilted Canopy Perspective, Zero Bounding Boxes, Chord-Aware Space Reclamation & Dynamic Spotlight Enlargement",
      badgeLabel = "3D COCKPIT HUD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Inward-Tilted 3D Starfighter Cockpit HUD & Chord-Aware Expansion: Tilted both flanking Hub and side-bay wings inward in 3D cockpit perspective while automatically flattening during Rift Frame drag-and-drop for exact socket alignment, and reclaimed open upper and lower chord space around the circular Overwatch lens for wider wings and crisp untruncated sector readouts.",
          "100% Bounding-Box & Dark-Slab Purge: Replaced dark glass rectangles, closed borders, vertical equator dividers, and boxed corner tags across Hub stations, canopy pods, tabs, inputs, and sub-bays with edge-free radial legibility feathers, open targeting reticles, and tapered laser underlines.",
          "Dynamic Spotlight Enlargement & Full 5-Ship Hangar Fit: Enlarged the four primary Rift Hub stations and active Hangar, Mode, Rank, Cosmetic, and Store spotlights while compacting unfocused peer entries so all five hulls per Hangar wing fit cleanly on screen without bottom-edge clipping.",
          "Pure Radial Overwatch Workbenches & Dial-First Controls: Removed the redundant straight slider bar from the Overwatch dial workbench so adjustments flow purely through the 270-degree cockpit dial and borderless reticle presets, upgraded Leaderboards to borderless tapered light sweeps, and turned Helm controls into clean dial-first rows without bracket clutter.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 136,
      versionTag = "v1.0.136 // BUILD #136",
      releaseDate = "Nov 27, 2026",
      headline = "Goliath Airborne 0-Flux Detonate Button & Instant Tap, Zero-Legacy-Track Scrub in Rift AI & Star Forge, and Gemini 4 Hydrogen + Offline Rift AI Fallback",
      badgeLabel = "GOLIATH DETONATE & RIFT AI",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Goliath Airborne 0-Flux Detonate Visual & Instant Finger-Down Air-Burst: Added zero-allocation airborne Siege Bomb detection in the arena overlay so the Secondary button stays at full active opacity, glows blazing solar-orange, displays DETONATE with a 0 Flux badge even during reload cooldown or at zero Flux, and detonates immediately on finger-down without entering aim-drag mode.",
          "Rift AI Ground-Truth Knowledge & Telemetry Scrub: Removed all remaining legacy progression references from the Subspace Comms #rift-ai system prompt and live telemetry snapshot, emitting Conduit Rank Tier, Next Tier Threshold, Starting Match Resonance, Live and Peak Resonance, 10-Hull Resonance breakdowns, Goliath 0-Flux air-burst detonation, and post-life Ranked Accuracy Resonance callouts.",
          "Star Forge Minimap Console Copy Polish: Updated the Circular Radar & Telemetry target subtitle in Star Forge to reference the Conduit Rank bar cleanly while keeping all saved target keys intact.",
          "Rift AI Gemini 4 Hydrogen Primary With Cloud & Offline Fallback: Upgraded #rift-ai streaming to use gemini-4-hydrogen primary with automatic gemini-3.8-flash cloud retry and a complete on-device tactical responder so offline Drifter sessions and unprovisioned sideload builds always receive instant, accurate RIFT tactical answers.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 135,
      versionTag = "v1.0.135 // BUILD #135",
      releaseDate = "Nov 27, 2026",
      headline = "100% Resonance Progression Purge Across Pilot Dossier, Arena HUD, Engine & Telemetry Exports + Post-Life Accuracy Resonance Callout",
      badgeLabel = "RESONANCE ONLY & TELEMETRY",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Pilot Dossier Conduit Rank Tier & 10-Ship Resonance Breakdown: Replaced the legacy Pilot Level badge and 5-XP progression tracks in the live Pilot Dossier side-bay with an active Conduit Rank Tier badge, smooth tier progress bar with plain-English next-tier thresholds, a Live, Peak, and Starting Match Resonance readout, and a 10-Ship Resonance Breakdown across all 10 numberless hulls including Rift Frame.",
          "Arena HUD Conduit Rank Tier Promotion Banner & Console Progress Bar: Replaced legacy Pilot Level HUD banners and XP bar wiring with real-time Conduit Rank Tier promotion detection driven by Live Resonance, displaying a clickable top-center promotion pill with the Resonance crest icon and wiring the bottom-right console progress bar to active Conduit tier progress.",
          "Engine Legacy XP Neutralization & Post-Life Accuracy Resonance Callout: Disabled legacy XP accumulation, level-up state mutations, and milestone Shard payouts in the engine while keeping binary-compatible method signatures, and surfaced Ranked post-life Accuracy Resonance adjustments (+4 ACC at 45%+ accuracy or -2 ACC below 15% with 8+ shots fired) directly on hull loss.",
          "Resonance-Only Telemetry Exports & Migration Cleanup: Removed legacy Pilot Level and XP fields from HTML, CSV, and JSON telemetry exports as well as legacy level-seeded Resonance migration, stamping dynamic Build #135 metadata and exporting Live Resonance, Peak Resonance, Conduit Rank Tier, Starting Match Resonance, and 10-Hull Resonance breakdowns.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 134,
      versionTag = "v1.0.134 // BUILD #134",
      releaseDate = "Nov 27, 2026",
      headline = "Auth & Star Forge Copy Polish, Accessible Emoji-Free HUD Drag Banner With Full 17-Offset Reset & Rift AI Build #134 Ground-Truth Sync",
      badgeLabel = "COPY SCRUB & RIFT AI SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Auth Feature & Console Copy Polish: Updated the sign-in feature showcase line to highlight 100-Point Parity, Drag-and-Drop Rift Frame, and Normal-Lit 2.5D Hulls, and updated the console title string to RIFT HUB // LIVE OVERWATCH while keeping every resource key intact.",
          "Accessible Emoji-Free HUD Drag Banner & Complete 17-Offset Reset: Stripped all Unicode icon glyphs and legacy console labels from the live Arena HUD drag banner, upgraded Lock & Return to Star Forge and Reset HUD Offsets to full 48dp minimum touch targets, and added Spectator Box and Tactical Warning Banner offsets so Reset HUD Offsets restores all 17 persisted HUD elements.",
          "Star Forge Target & Preset Nomenclature Polish: Updated Star Forge HUD target titles, subtitles, and preset prompts for the Rift Hub Button, Tactical Kill Feed, and Teammate Spectator Switcher to canonical Rift Hub, Solar Gold Resonance, and Squadron terminology without altering saved target keys.",
          "Rift AI Build #134 Ground-Truth Knowledge & Telemetry Sync: Synchronized the Subspace Comms #rift-ai system prompt and live telemetry snapshot with dynamic build stamping, the 960x540 borderless 4-shelf Rift Hub, Overwatch Rift Frame Drydock and circular workbenches, strict Live-Resonance vs. Shard Store Frame A-E and cosmetic activation gates, 160-slot 256x256 normal-mapped 2.5D relighting with multiplayer cosmetic sync, and complete arena combat mechanics.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 133,
      versionTag = "v1.0.133 // BUILD #133",
      releaseDate = "Nov 26, 2026",
      headline = "160-Slot Full-Arena 2.5D Ship Relighting Pool, Live Multiplayer Cosmetic Sync & Overwatch Workbench Polish",
      badgeLabel = "160-SLOT RELIGHT & MP COSMETICS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "160-Slot Hardware 2.5D Point-Light Shader Pool: Expanded the pre-allocated hardware normal-mapped point-light shader pool from 48 to 160 slots with zero per-frame allocations so the rotating Rift Station, Space Obstacles, Supply Pods, and all 20 starfighters retain crisp per-pixel metallic bevel and specular relighting simultaneously even at wide Overwatch and arena zoom.",
          "Live Multiplayer Cosmetic Synchronization & Resonance Gate Validation: Added Firestore-safe outbound and inbound multiplayer cosmetic synchronization across Ship Skins 0 through 5, Kill Finishers 0 through 4, Warp Signatures 0 through 3, and Resonance Leader Halos 0 through 3, validating Ranked cosmetics against each remote pilot's active Live Resonance, triggering arrival Warp Signatures on spawn and respawn, and applying Resonance-gated cosmetics to backfill bots.",
          "Overwatch Sector Switcher Visibility & Circular Bezel Clearance: Hid the top-left live sector switcher whenever an Overwatch circular workbench, Rift Frame Drydock, or inspect stage is open, and computed its maximum width from exact upper-left circular bezel chord geometry so the readout never touches the radar collar.",
          "Enlarged 10-Hull Overwatch Cosmetic Showcase & Drydock Chord Fit: Upgraded Overwatch cosmetic inspection with a 108dp/118dp spinning 2.5D starfighter centerpiece, a live 10-hull switcher cycling across all 10 ships including Rift Frame, single-line plain-English status notes with Resonance crest icons, and tightened Rift Frame Drydock spacing with a compact Charge Rift Frame pill seated cleanly inside the circular bottom chord.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 132,
      versionTag = "v1.0.132 // BUILD #132",
      releaseDate = "Nov 26, 2026",
      headline = "Normal-Mapped 2.5D Metallic & Specular Point-Light Relighting Across Ships, Rift Station, Supply Pods & Space Obstacles",
      badgeLabel = "2.5D NORMAL RELIGHTING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "2.5D Tangent-Space Normal & Specular Baker: Added multi-radius bevel and armor-detail normal and metallic specular map generation with premultiply-safe opaque channels and background startup prewarming for all 10 starfighter hulls across Skins 0 through 5, the 180px Rift Station, Supply Pods, and all 16 Space Obstacle variants.",
          "Hardware AGSL Metallic Point-Light Shader & Multi-Device Fallback: Added a 48-slot GPU point-light relighting shader pipeline with counter-rotated local light vectors, Lambertian metallic bounce, crisp Blinn-Phong bevel catchlights, smooth highlight roll-off with zero flat-white washout, and a zero-allocation additive radial crescent fallback for older Android devices.",
          "Live Arena Multi-Light Collector & Hardware Relighting: Wired zero-allocation scene light collection across Playfield Rifts, Unstable Merged Rifts, Rift Station Safe Harbor, the Flux Core orb, explosions, Kill Finisher bursts, and airborne Goliath Siege Bombs to relight nearby starfighters, the rotating Rift Station, Supply Pods, and Space Obstacles while keeping all weapon projectile graphics untouched.",
          "1:1 Star Forge Playfield Studio & Turntable Relighting Parity: Connected live normal-mapped metallic point-light relighting to the 1:1 Star Forge Playfield Studio and interactive ship and specimen turntables so Rim Light Depth and Glow Intensity adjustments preview in real time.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 131,
      versionTag = "v1.0.131 // BUILD #131",
      releaseDate = "Nov 26, 2026",
      headline = "Dead Legacy Modal Purge, Exhaustive Hub Routing, Unified Squadron Nomenclature & Resonance-Gated Bot Arena Cosmetics",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Dead Standalone Hub Modal Branch Purge: Removed over 1,000 lines of unreachable duplicate standalone modal rendering branches in MainActivity while keeping OrbitalHubSpatialStage, full-screen Subspace Comms, 1:1 Star Forge, and all live cockpit overlays intact with exhaustive NexusCoreNode routing.",
          "Legacy Convergence Gate Deck Cleanup: Removed the unreachable ConvergenceGateZeroScrollDeck and its exclusive private helpers in NexusAiConsoleModal while preserving all live Orbital Hub shelves, circular Overwatch workbenches, guided tutorial coachmarks, and Subspace Comms channels.",
          "Unified Squadron & Rift Station Nomenclature Polish: Updated the Auth screen competitive briefing line to Solo, Syndicate, and Squadron, updated RiftGameEngine formation tier labels to 2-Pilot through 5-Pilot Squadron, aligned Squadron Wars eligibility and profile reset notices, and renamed the legacy bot callsign to RIFT 7.",
          "Resonance-Gated Bot Arena Cosmetics in Live 2.5D Matches: Equipped AI bots in live matches and Overwatch feeds with deterministic Ship Skins 0 through 5 (Cadet bots mostly standard trim, Regular, Veteran, and Ace bots varied across Skins 1 through 5) alongside Live Resonance-gated Warp Signatures, Kill Finishers, and Resonance Leader Halos strictly matching RiftProgressionCatalog Resonance thresholds.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 130,
      versionTag = "v1.0.130 // BUILD #130",
      releaseDate = "Nov 26, 2026",
      headline = "Star Forge Ranked & Frame Economy Sync, Full 6-Skin Turntable Cycling, Direct Overwatch Drydock Build Loading, Post-Wipe Tester Shard Retention & Rift AI Telemetry Polish",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Star Forge Ranked Cosmetic & Frame C-E Economy Gate Fix: Closed the legacy unlock leak inside Star Forge so Ranked Kill Finishers, Warp Signatures, and Resonance Leader Halos activate strictly from current Live Resonance with Resonance crest readouts and zero Shard purchase buttons, while Frame B unlocks permanently for 250 Rift Shards and Frame C (650), Frame D (1100), and Frame E (1600) activate strictly from Live Resonance with non-destructive fallback to Frame A.",
          "Full 6-Skin Star Forge Turntable Preview & Ownership Sync: Widened Star Forge hull skin clamping from 0..3 to 0..5 across all 10 starfighters including Rift Frame so Skin 4 (Crimson Forge Anodized) and Skin 5 (Cryo-Titanium Stealth) preview, cycle, and equip cleanly, gated strictly by persisted Rift Shard ownership in lockstep with the Shard Store.",
          "Direct Overwatch Drydock Routing for Shared Builds: Tapping Load Into Bay on any shared build card in Subspace Comms #shipwright-meta now clamps the 100-Point loadout, charges Rift Frame as the active hull, closes Subspace Comms, and opens the Orbital Hub directly inside the interactive Overwatch Rift Frame Drydock.",
          "Post-Wipe Tester Shard Retention & Plain-English Rift AI Telemetry: Preserved the 999,999 tester Rift Shard balance immediately across local profile, dossier, and fresh-start telemetry wipes while live Play Billing is dormant, and replaced all remaining abbreviated Resonance unit suffixes and special glyphs in Rift AI live snapshots with full plain-English Resonance readouts.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 129,
      versionTag = "v1.0.129 // BUILD #129",
      releaseDate = "Nov 26, 2026",
      headline = "Overwatch Drydock Bottom-Chord Clearance, Unoccluded Live Sector Switcher & Bezel Margin, Enlarged 10-Hull Cosmetic Showcase, 2.5D Skinned Ship Store Previews & 2-Line Shard Pack Bonuses, and Star Forge 6-Skin Parity",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Overwatch Drydock Chord Clearance & Live Sector Switcher Visibility: Compacted the Rift Frame Drydock header, weapon sockets, and five 100-Point hull sliders so the centered Charge Rift Frame pill sits cleanly above the circular bottom chord without clipping; hid the top-left live sector switcher whenever any Overwatch workbench or inspect overlay covers the live feed, and widened its upper-left circular bezel safety margin.",
          "Enlarged 10-Hull Overwatch Cosmetic Showcase: Enlarged the spinning 2.5D Overwatch cosmetic ship centerpiece, added a live 10-hull switcher cycling across Ships 1 through 10 (including Rift Frame) when previewing Ship Skins, Kill Finishers, Warp Signatures, or Resonance Leader Halos, and condensed item notes to a clean single-line status with unclipped Equip and Shard Unlock pills.",
          "Shard Store 2.5D Skinned Ship Previews, 2-Line Shard Pack Bonuses & Untruncated Subtitles: Replaced flat cosmetic dots on Ship Skins 0 through 5 with live 256x256 2.5D skinned starfighter sprites and crisp untruncated descriptions, formatted real-money Shard Packs with clean Line 1 Shard totals and Line 2 bonus breakdowns beside USD prices, and mapped all nine Primary Weapon cards to untruncated plain-English subtitles.",
          "Star Forge 6-Skin Turntable Parity & Calibration Unit Polish: Expanded Star Forge turntable skin clamping and previews to all six Ship Skins (0 through 5) across all 10 hulls using unified Live-Resonance and Shard Store unlock gating, and replaced remaining abbreviated Resonance unit suffixes in Calibration parameter metadata with full plain-English Resonance labels.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 128,
      versionTag = "v1.0.128 // BUILD #128",
      releaseDate = "Nov 26, 2026",
      headline = "Shard Store Paid Skin & Live-Resonance Gate Fix, Pre-Auth 960x540 Viewport Lock, Hangar Charged Badges & Frame Economy Alignment, Unclipped Port Pilot Pod & Stacked Ship 10 Overwatch Actions, and Cloud Cosmetic Sync",
      badgeLabel = "PAID SKINS & VIEWPORT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Shard Store Paid Skin & Live-Resonance Gate Fix: Fixed the Shard Store unlock check so Ship Skins 1 through 5 require a persisted Rift Shard purchase per pilot rather than unlocking automatically at 0 Resonance, while Ranked Kill Finishers, Warp Signatures, and Resonance Leader Halos activate strictly from current Live Resonance without ever deducting Rift Shards.",
          "Pre-Auth & Update Chrome 960x540 Viewport Lock: Wrapped the startup loading screen, Google and Drifter sign-in screen, and update banner inside the 960x540 virtual viewport scaler with fontScale = 1f protection so pre-auth layouts stay crisp across compact phones, ultrawide phones, and tablets while keeping the live Arena view edge-to-edge.",
          "Hangar Charged Badges & Live-Resonance Frame Economy: Updated Hangar hull status chips from Locked to Charged, gated Frame B strictly to its permanent 250-Shard unlock, gated Frame C (650), Frame D (1100), and Frame E (1600) strictly by active Live Resonance with zero Shard prices and automatic non-destructive fallback to Frame A, and paired Live Resonance readouts with the Resonance crest icon.",
          "Unclipped Port Pilot Pod, Stacked Ship 10 Overwatch Actions & Cloud Cosmetic Sync: Added clean text ellipsis clearance before the Port Pilot Pod account divider, moved Customize Rift Frame onto its own centered pill row above Charge and Close inside the Ship 10 Overwatch inspect lens so buttons never crowd the circular chord, and persisted paid Frame B, Ship Skins 1 through 5, and equipped cosmetics in cloud progression JSON.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 127,
      versionTag = "v1.0.127 // BUILD #127",
      releaseDate = "Nov 26, 2026",
      headline = "Unclipped Overwatch Drydock & Ship Inspect Lens, Strict Live-Resonance & Shard Store Unlock Gating, 6-Mode Custom Arena Grid, Untruncated Hub Readouts & Squadron Copy Polish",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Unclipped Overwatch Rift Frame Drydock & Ship Inspect: Removed the redundant Firepower stat bar from the Overwatch Rift Frame Drydock so Primary Weapon selection stays controlled by the drag-and-drop Primary socket while all five 100-Point hull sliders (Flux, Regen, Speed, Thrust, Turn) and the Charge Rift Frame button fit cleanly inside the circular bezel; consolidated Ship Inspect actions (Customize, Charge with orbiting Flux icon, and Close) onto a single compact horizontal row.",
          "Strict Live-Resonance & Shard Store Unlock Gating: Locked Frame B and non-default Ship Skins strictly behind persisted Rift Shard Store purchases per pilot, and gated Frame C through Frame E plus ranked Kill Finishers, Warp Signatures, and Resonance Leader Halos strictly by active Live Resonance with automatic fallback to Frame A and default cosmetics while preserving saved loadouts.",
          "6-Mode Custom Arena Grid & Untruncated Hub Readouts: Replaced the cycling Custom Rifts base-mode button with a 2x3 holographic chip grid covering all six modes (FFA, Skirmish, Flux Core, Breach, Control, Syn Wars), computed true circular chord clearance for the top-left Overwatch match selector, and rebalanced corner pod and return bar spacing so callsigns, 999,999 Shard balances, Shard Store labels, and Hangar/Rift Frame headers render without truncation.",
          "Unified Squadron Nomenclature: Replaced remaining Strike Wing and Armada status messages across Sector Convergence subtitles and live roster notifications with unified Squadron terminology.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 126,
      versionTag = "v1.0.126 // BUILD #126",
      releaseDate = "Nov 26, 2026",
      headline = "Live Firebase AI Logic (Gemini) Integration, Overwatch 270-Degree Slider Workbench, Embedded 3-Track Audio Synth & SFX Deck, 6 Distinct Ranked Emblems & Borderless Sub-Bays",
      badgeLabel = "GEMINI AI & SLIDERS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Live Firebase AI Logic (Gemini) & App Check Integration: Connected Subspace Comms #rift-ai directly to Firebase AI Logic (gemini-3.8-flash) with App Check attestation, real-time token streaming, 60-second coroutine timeout handling, multi-turn chat memory, and live ground-truth RIFT telemetry.",
          "Overwatch Interactive Slider & Dial Workbench: Tapping any Helm Systems control (Touch Deadzone, Sensitivity, Gamepad Deadzones, HUD Scale, HUD Opacity, Arena Zoom, HUD Text Scale, Volumes, BPM) or Custom Rift rule (Damage Taken, Weapon Flux Cost, Bot Count, Bot Skill, Time Limit, Score Cap, Physics Multipliers) now opens a sleek 270-degree circular arc dial and touch-drag track inside Overwatch with live value readout, quick preset chips, and instant Reset Default.",
          "Embedded 3-Track Procedural Music & SFX Synth Deck: Surfaced Track A, Track B, and Track C live switching, all 5 synthesizer archetypes (Dark Synthwave, Industrial Bass, Deep-Space Pad, Arcade Chiptune, Singularity Drive), natural-language prompt track synthesis, and 4 instant weapon and UI SFX audition triggers directly inside Helm Systems Audio.",
          "Distinct Ranked Mode Emblems, Custom Rifts & Borderless Sub-Bays: Upgraded all 6 Ranked Modes with unique custom emblems, added clear Visibility and Base Mode headers, brightened the 6-Character Room Code input placeholder, added a Host Broadcast Physics toggle inside Create Rift, stripped remaining octagonal pod borders across Hub and Sub-Bays, and refined Subspace Comms #rift-ai prompt chips and TRANSMIT contrast.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 125,
      versionTag = "v1.0.125 // BUILD #125",
      releaseDate = "Nov 26, 2026",
      headline = "Interactive Drag-and-Drop Overwatch Rift Frame Drydock, Vertical Visual Weapon & Buff Cards, Unified Orbital Hub Hangar Routing & Borderless Holographic Hub Pods",
      badgeLabel = "DRAG-AND-DROP DRYDOCK",
      accentColorHex = "#C084FC",
      highlights =
        listOf(
          "True Drag-and-Drop Overwatch Rift Frame Drydock: Opening the Rift Frame bay now centers Ship 10 inside Overwatch with an animated 100-Point Allocation Ring, glowing Primary Mount and Secondary/Buff drop sockets, a floating drag ghost icon across the Hub, and 6 horizontal touch-draggable stat allocation bars (Fire, Flux, Regen, Speed, Thrust, Turn).",
          "Vertical Visual Weapon & Buff Cards: Replaced legacy Rift Frame stat steppers and text rows with tall vertical holographic cards displaying pre-baked custom Primary Weapon and Secondary/Buff hardware icons, full untruncated titles, and plain-English descriptions supporting both drag-to-socket and tap-to-equip.",
          "Unified Orbital Hub Routing & Borderless Hub Pods: Eliminated legacy standalone Hangar modal routing across gamepad Start, Conduit Frame shortcuts, and Hangar entry points so all Hangar and Rift Frame sessions stay unified inside the Orbital Hub, and stripped heavy octagonal borders from Hub pods and Overwatch inspect bays.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 124,
      versionTag = "v1.0.124 // BUILD #124",
      releaseDate = "Nov 26, 2026",
      headline = "256x256 PBR-Lite 2.5D Starfighters & Playfield Objects, Live Arena & Overwatch Cosmetics (Skins 0..5, Finishers, Warps, Halos), Dynamic Rift Rim Relighting & Seamless 360-Degree Storm Wall",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "256x256 PBR-Lite 2.5D Ships (Skins 0..5) & Playfield Objects: Upgraded all 10 starfighter sprites with stepped sub-chassis contact ambient occlusion, directional top-left anisotropic metallic armor, Blinn-Phong specular bevel catchlights, recessed ion thruster bells, polarized curved canopy glass, and distinct hull veins across all 6 Ship Skins; enhanced the 384x384 Rift Station, 160x160 Supply Pod, and 224x224 asteroids and stations to match.",
          "Seamless 360-Degree Outer Storm Wall: Eliminated the East horizontal seam and dark outer clip band by switching the Outer Storm Wall shader to a viewport-clamped fill pass with quadratic outer cloud feathering into deep space.",
          "Live Arena & Overwatch Cosmetics + Dynamic Rift Rim Relighting: Wired Ship Skins 0..5, Warp Signatures 0..3, Kill Finishers 0..4, and Resonance Leader Halos 0..3 into live Arena combat and animated Overwatch previews with 256px ship atlases, added dynamic 2.5D Rift and Rift Station rim relighting on nearby ships, replaced APEX ACE with NOVA ACE, and ensured clean [BOT] callsign spacing.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 123,
      versionTag = "v1.0.123 // BUILD #123",
      releaseDate = "Nov 26, 2026",
      headline = "Drag-and-Drop Overwatch Rift Frame Drydock, 9 Primary & 23 Secondary Hardware Weapon Icons, Full 6-Skin Caching (0..5), Borderless Holographic Hub Pods, Overwatch Slider Workbench & 5x2 Gamepad Grid",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Drag-and-Drop Overwatch Rift Frame Drydock & Pre-Baked Weapon Emblems: Added cached 68x68 hardware-styled ordnance icons across all 9 Primary Weapons and all 23 Secondary abilities; rebuilt Rift Frame customization into a 3-zone Drydock with Primary Weapons on the left shelf, a Secondaries and Cosmetics switcher on the right shelf, and a live Ship 10 Overwatch Drydock featuring Primary Mount and Secondary Bay drop sockets plus 5 touch-draggable 100-Point hull stat bars.",
          "Full 0..5 Ship Skin Palette Caching & Borderless Holographic Hub Corner Pods: Upgraded all 10 starfighters (including Ship 10 Rift Frame) to bake and cache all six Ship Skins (Standard Faction Trim, Obsidian Ice-Cyan, Sovereign Solar Gold, Rift Singularity Violet, Crimson Forge Anodized, and Cryo-Titanium Stealth) at 256x256, and replaced octagonal corner pod boxes with cohesive borderless holographic projection bars.",
          "Overwatch Interactive Slider Workbench & Unclipped 5x2 Gamepad Remap Grid: Wired Helm Controls, Display & Audio sliders, and all 11 Custom Rift match rule rows into a live draggable Overwatch Parameter Workbench with fine-tune steppers and quick presets, and organized all 10 hardware Gamepad remap buttons into a clean unclipped 5x2 grid.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 122,
      versionTag = "v1.0.122 // BUILD #122",
      releaseDate = "Nov 25, 2026",
      headline = "Full-Game 2-Phase Guided Tutorial (Hub Windows, Drydock & Arena), Real .HTML File & WebView Telemetry Sheet, Zero-Match 0% Accuracy Fix, Complete 6-Mode Untruncated Codex & Syndicate/Comms Polish",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "2-Phase Guided Tutorial Across Hub, Drydock & Live Flight: Added a 6-step interactive Hub & Drydock Coachmark Tour covering Overwatch zoom and live sector switching, Resonance Leaderboards, Hangar ship charging and 100-Point parity, Rift Frame Drag-and-Drop Drydock, Syndicates and 5-slot Squadrons, and Active Rifts before launching directly into Live Flight Training; cleaned up Tutorial HUD chrome with bracket-free Exit Tutorial, 999K tester Shards badge, and non-overlapping Rift Station Safe Harbor status.",
          "Real .HTML File Export, WebView Telemetry Sheet & Zero-Match 0% Accuracy Fix: Replaced raw HTML text sharing with a live interactive dark-glass WebView Telemetry Sheet plus real Downloads .html file export and browser/file-sheet opening; zeroed all scoped and unscoped career shot/match counters and Hub tap telemetry on account reset so fresh 0-match profiles accurately display 0% accuracy; and tagged specific Hub control regions in tap telemetry.",
          "Complete 6-Mode Untruncated Codex & Unaffiliated Syndicate/Squadron/Comms Polish: Eliminated 36-character mid-word Codex truncations across all 5 tabs, added Syndicate Wars so all 6 Competitive Modes appear with custom vector emblems, enabled immediate Syndicate chartering for Unaffiliated [RFT] pilots, surfaced Squadron Leave controls cleanly, and prevented Online pilot count overlap on #rift-ai prompt chips.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 121,
      versionTag = "v1.0.121 // BUILD #121",
      releaseDate = "Nov 25, 2026",
      headline = "256x256 2.5D Normal-Relighted Starfighters & Playfield Objects, 6 Live Ship Skins, Arena & Overwatch Cosmetics, and Seamless East Storm Wall Fix",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "256x256 2.5D Normal-Relighted Starfighters & Playfield Structures: Quadrupled starfighter sprite resolution across all 10 ships (including modular Ship 10 Rift Frame) with stepped dark-gunmetal sub-chassis ambient occlusion, directional key-lit metallic armor bevels, micro-etched panel seams and rivets, recessed ion exhaust bells, and polarized glass canopies; upgraded the Rift Station to 384x384, Supply Pods to 160x160, and 224x224 Space Obstacles with deeper sculpted basalt craters, glowing crystal veins, and illuminated station viewports.",
          "Six Distinct Ship Skins & Live Arena + Overwatch Cosmetics: Implemented all six Ship Skins (Standard Faction Trim, Obsidian Ice-Cyan, Sovereign Solar Gold, Rift Singularity Violet, Crimson Forge Anodized, and Cryo-Titanium Stealth) across Ships 1 through 10, plus live in-arena and Overwatch circular aperture previews for all five Kill Finishers, four Warp Signatures, four Rift Leader Resonance Halos, and dynamic 2.5D hull rim relighting near active Rifts and the Rift Station.",
          "Seamless East Outer Storm Wall & Bot Nametag Polish: Eliminated the hard outer clip ring on the East Outer Storm Wall by replacing fixed-stroke ring clipping with viewport-clamped full-band volumetric cloud feathering, and standardized clean single-space bot nametag formatting.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 120,
      versionTag = "v1.0.120 // BUILD #120",
      releaseDate = "Nov 25, 2026",
      headline = "Drag-and-Drop Overwatch Rift Frame Drydock, 9 Custom Primary & 23 Secondary Weapon Icons, Overwatch Interactive Slider Workbench & 5x2 Gamepad Remap Grid",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Pre-Baked Primary & Secondary Weapon Emblems: Added cached 68x68 hardware-styled ordnance icons across all 9 Primary Weapons and all 23 Secondary and Crate-derived abilities with glowing radial halos, gunmetal hexagonal capsules, and custom vector glyphs.",
          "Drag-and-Drop Overwatch Rift Frame Drydock: Rebuilt Rift Frame customization around a 3-zone Drydock with Primary Weapons on the left shelf, a Secondaries and Cosmetics switcher on the right shelf with distinct procedural livery/effect emblems, and a live Ship 10 Overwatch Drydock featuring Primary Mount and Secondary Bay drop-sockets plus 5 touch-draggable 100-Point hull stat bars.",
          "Overwatch Interactive Slider Workbench & 5x2 Gamepad Grid: Added an interactive Overwatch slider workbench with smooth dragging, fine-tune steppers, and instant presets for Helm Controls, Audio & Display, and Custom Rift match rules; upgraded Helm toggles to borderless holographic shelves; brightened the 6-character room code prompt with explicit Visibility and Base Mode labels; and arranged all 10 Gamepad remap buttons into a non-clipping 5x2 grid.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 119,
      versionTag = "v1.0.119 // BUILD #119",
      releaseDate = "Nov 25, 2026",
      headline = "960x540 Virtual Reference Viewport, Borderless Holographic Projection Shelves, Front-and-Center Resonance Leaderboards, Live-Resonance Ranked Economy & Hangar/Conduit Polish",
      badgeLabel = "HUB & LEADERBOARDS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "960x540 Virtual Reference Viewport & Unified Proportions: Standardized UI scaling on a 960x540 landscape reference viewport across Rift Hub, side bays, modals, and combat HUD while keeping full-screen Star Forge native-pixel sharp, capping the central Overwatch bezel width on 16:10 and 4:3 tablets, and unifying crisp logical typography across phones and tablets.",
          "Borderless Holographic Shelves, Resonance Hub Shelf & Live Overwatch Leaderboards: Replaced boxed rectangular card borders with open dark-glass holographic projection shelves anchored toward Overwatch; promoted Resonance onto the main Rift Hub left wing; and added live Global Top, By Ship, and Syndicates leaderboards directly inside the circular Overwatch aperture.",
          "Live-Resonance Ranked Economy & Hangar/Conduit Cleanup: Locked Frame C, D, and E plus Kill Finishers, Warp Signatures, and Rift Leader Halos strictly to active Live Resonance with non-destructive Frame A fallback on de-rank; dedicated the Shard Store to Frame B and five permanent Ship Skins; restored accurate role descriptions for all 10 ships; replaced Locked ship badges with Charged; and removed duplicate prompt buttons.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 118,
      versionTag = "v1.0.118 // BUILD #118",
      releaseDate = "Nov 25, 2026",
      headline = "Instant Dossier Reset Refresh, Canonical Bot Skill Tiers, Unified Side-Bay Custom Rift Rules, Zero-Warning Build, Rift AI Ground-Truth Sync & Exact Snapshot Version Stamp",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Instant Dossier Reset Refresh: Added live refresh nonces across both Pilot Dossier side bays so confirming Reset Pilot Record clears Pilot Level, all 5 XP progression bars, match records, survival duration metrics, and hub tap telemetry immediately on screen without closing the Dossier bay.",
          "Canonical Bot Skill Labels & Unified Side-Bay Custom Rift Rules: Corrected Custom Rifts bot difficulty labels to Cadet, Regular, Veteran, and Ace to match live match rules; removed the legacy Full Gate escape button so all custom matches stay inside the Orbital Hub side bays; and added Ship Speed, Weapon Damage, Flux Regen, Supply Pod Rate, and Allow Squadrons in FFA controls directly to Create Rift.",
          "Zero-Warning Exhaustive Handling, Rift AI Ground-Truth Sync & Exact Snapshot Stamp: Cleaned up redundant ranked-mode fallback logic for a zero-warning release Kotlin compile; updated Rift AI system instructions and live telemetry snapshots with the dynamic build number, 4-card Rift Hub layout, pure Ice-Blue Repulsor Rift, and volumetric storm-cloud Rift rules; and stamped exact app versionCode and versionName values into the CI codebase snapshot header and commit message.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 117,
      versionTag = "v1.0.117 // BUILD #117",
      releaseDate = "Nov 25, 2026",
      headline = "Live Pilot Dossier 5-XP & Stats, Syndicates & 5-Slot Squadron, Public Custom Rifts Browser, Helm Controls & Display Split, 10-Ship Codex, Star Forge 1:1 Default & Pure Ice-Blue Repulsor Rift",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Pilot Dossier 5-XP Progression, Full Career Stats & Hub Tap Telemetry: Surfaced Pilot Level 1 to 100 and all 5 live XP bars (Combat XP, Survival XP, Objective XP, Support & Crates XP, and Daily Directives XP), complete match record (Matches Played, Wins, Losses, Win %, Eliminations, Deaths, Assists, Accuracy, Survival Average/Last/Max, Crate Pickups, and Rift Captures), 1st-Free vs 250 Rift Shard Rename Callsign indicator, and Rift Hub tap telemetry recording across HTML, CSV, and JSON exports.",
          "Syndicates Roster Controls, Overwatch Crest Builder & 5-Slot Squadron Overhaul: Upgraded Syndicates with live search across real-player Syndicates, online member indicators, Leader/Officer/Pilot promotion and removal controls, Open vs Invite-Only toggle, War Standings, and an inline Overwatch Crest Builder; rebuilt Squadron around a 5-Slot Vertical Card formation with Average Resonance, Squadron Voice toggle, Friend Search, Pending Invites, and synced Subspace Team Voice Mute & Push-to-Talk controls.",
          "Live Public Custom Rifts Browser, Helm Controls vs Display Split, Clean 10-Ship Codex, Tutorial Layout & Pure Ice-Blue Repulsor Rift: Streamlined Active Rifts around Overwatch mode staging plus a live Public Custom Rifts browser, 6-character room codes, and 5%-stepped custom match rules (Damage Taken, Weapon Flux Cost, Bot Count, Bot Skill, Time Limit, Score Cap, and Bullet Scale); split Helm Systems into live Controls (Fixed/Floating stick, Deadzone, Sensitivity, Swap Left/Right, Gamepad Remapping), Audio & Display (60Hz vs Max Hz and Graphics Tier), and System (Star Forge 1:1 Studio); stripped Codex ship numbers with inspect-only previews and animated volumetric Rift previews; moved the Tutorial briefing card cleanly below the + ADD BOT and - CLEAR BOTS controls; and locked Repulsor Rifts strictly to pure Ice and Sky Blue.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 116,
      versionTag = "v1.0.116 // BUILD #116",
      releaseDate = "Nov 25, 2026",
      headline = "Vertical Card Rift Hub & Hangar, 6-Stat Ship Inspect, Exact 100-Point Rift Frame + Halos, Conduit Rank Track & Real-Money Shard Store",
      badgeLabel = "HUB, RIFT FRAME & SHARD STORE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Vertical Card Standard & Rift Hub Cleanup: Rebuilt all 4 Rift Hub module cards (Hangar Deck, Rift Frame, Subspace Comms, Active Rifts) in a clean top-visual, full uppercase title, and short plain-English description layout inside OrbitalHubSpatialStage; removed the duplicate Active Rifts button under Rift In; cleaned up corner pods so full callsigns and 999,999 Shard balances fit without squeezing; and moved account switching to a clean icon trigger.",
          "10-Ship Vertical Hangar, 6-Stat Ship Inspect & 100-Point Rift Frame Overhaul: Rebuilt Hangar left/right bays with Vertical Cards, numberless ship names, Solar Gold Best Ship frames, and Electric Cyan Charged ship rings; upgraded Overwatch Ship Inspect to show all 6 core stats (Firepower, Flux Pool, Flux Regen, Top Speed, Thrust, and Turn Rate) plus a direct Customize Frame action on Ship #10; fixed Rift Frame weapon switching so selecting costlier Primary or Secondary weapons automatically clamps hull stat allocations within the exact 100-point budget; added Frame Rename, Reset Points, and full Halos cosmetics alongside Trim, Finish, and Warp tabs with Rift Shard gem icons replacing all 'S' text.",
          "Distinct Conduit Rank Track vs Dedicated Real-Money Shard Store: Separated Rift Conduit's right bay into a pure Conduit Rank and Frame milestone progression track, and upgraded the Shard Store right bay with all 4 real-money Rift Shard packs ($1.99 to $29.99) wired directly into Google Play Billing verification and the Tester Treasury.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 115,
      versionTag = "v1.0.115 // BUILD #115",
      releaseDate = "Nov 25, 2026",
      headline = "Pilot Dossier 5-XP & Career Stats, Syndicates & 5-Slot Squadron Overhaul, Live Public Custom Rifts Browser, Split Helm Controls & Display, Full 10-Ship Codex, Star Forge 1:1 Default & Pure Ice-Blue Repulsor Rift",
      badgeLabel = "DOSSIER, SYNDICATES & CUSTOM RIFTS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Pilot Dossier 5-XP Progression, Full Career Stats & Hub Tap Telemetry: Added Pilot Level 1 to 100 progression with all 5 dedicated XP tracks (Combat XP, Survival XP, Objective XP, Support & Crates XP, and Daily Directives XP) synced monotonically across local and cloud storage, surfaced Matches Played, Wins, Losses, Win Percentage, Eliminations, Deaths, Assists, Accuracy, Ship Survival Duration, Crate Pickups, and Rift Captures, updated Rename Callsign to show 1ST FREE or 250 Rift Shards with the crystal icon, and added non-text Rift Hub tap coordinates to filterable HTML, CSV, and JSON telemetry exports.",
          "Syndicates, 5-Slot Squadron Formation & Subspace Comms Voice Controls: Upgraded Syndicates with live search, Leader/Officer/Pilot roster roles, online status dots, Resonance contributions, Open vs Invite-Only recruitment toggles, War Standings, and an inline Overwatch Crest editor restricted to player-founded Syndicates; rebuilt Squadron around a 5-Slot Vertical Card formation with Average Resonance, Squadron Voice toggle, Friend Search, Pending Invites, and Overwatch pilot inspection; and added unread message badges plus Team Voice mute and push-to-talk controls.",
          "Live Public Custom Rifts Browser, Helm Controls vs Display Split, Star Forge 1:1 Default, Clean Codex & Pure Ice-Blue Repulsor Rift: Removed duplicate per-card launch buttons in Active Rifts, added a live Public Custom Rifts browser alongside 6-character room codes and 5%-stepped Damage Taken, Weapon Flux Cost, Bot Count, Bot Skill, Time Limit, and Score Cap rules, split Helm Systems into live Controls (Fixed/Floating stick, Deadzone, Sensitivity, Swap Left/Right) and System & Display (Graphics tier, 60Hz vs Max Hz), defaulted Star Forge to the 1:1 Playfield Studio, added Clear Bots and Rift Hub controls in Tutorial, and locked Repulsor Rifts strictly to pure Ice and Sky Blue.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 114,
      versionTag = "v1.0.114 // BUILD #114",
      releaseDate = "Nov 25, 2026",
      headline = "Vertical Card Standard Across Rift Hub, Duplicate Button Purge, 6-Stat Hangar Inspect, 100-Point Rift Frame Weapon-Switch Parity & Real-Money Shard Store",
      badgeLabel = "HUB, RIFT FRAME & SHARD STORE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Vertical Card Standard & Rift Hub De-Duplication: Standardized Rift Hub modules, Hangar ships, Rift Frame cosmetics, Squadron slots, and Codex cards to a clean top-visual, full-title, short plain-English subtitle layout; removed duplicate Active Rifts and outer corner Cancel/Confirm buttons; displayed the active Charged or Best 2.5D starfighter beside Rift In; and restored full untruncated Syndicate and Squadron uplink labels.",
          "6-Stat Hangar Ship Inspect & Non-Closing Flux Charge Lock: Removed numeric prefixes from all 10 starfighter names (Viper through Rift Frame), styled Best Ship cards in Solar Gold and Selected/Charged cards in Electric Cyan, surfaced all 6 core performance bars (Firepower, Flux Pool, Flux Regen, Top Speed, Thrust, and Turn Rate) inside Overwatch Ship Inspect, and updated Charge to lock your active ship with orbiting Flux icons without closing the Hangar.",
          "100-Point Rift Frame Weapon-Switch Fix & Dedicated Real-Money Shard Store: Fixed Rift Frame weapon switching so selecting costlier Primary or Secondary weapons automatically clamps hull stat allocations within the 100-point budget instead of failing when 100/100 points are in use, added Frame Rename and Reset controls plus Rift Shard crystal icons on all prices, kept Rift Conduit focused strictly on Conduit Rank rewards and Daily Directives, and restored real-money Rift Shard packs and Frame Bay B-E unlocks in the Shard Store.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 113,
      versionTag = "v1.0.113 // BUILD #113",
      releaseDate = "Nov 24, 2026",
      headline = "Volumetric Storm-Cloud & Color-Shifting Branching Lightning Rifts, True Centered Rift Cores, Smooth Box-Free Outer Storm Wall, Line-Free Deep Space & GitHub APK SHA-1 Readout",
      badgeLabel = "VOLUMETRIC RIFTS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True-Centered Volumetric Storm-Cloud Rifts & Color-Shifting Fractal Lightning: Locked every Rift core and abyssal void throat to its true geometric center, removed all jagged perimeter polylines, radial spoke lines, line-attached orbs, and central balls, and upgraded Plasma, Repulsor, Gravity, Phase, and Unstable Merged Rifts with Quintic FBM volumetric storm clouds on API 33+, multi-layer feathered radial cloud puffs on API 24-32, and midpoint-displaced branching lightning shifting smoothly within each Rift's fixed palette.",
          "Smooth Box-Free Non-Snapping Outer Storm Wall & Safe-Zone / Stasis Containment: Rebuilt the 280px Outer Storm Border Wall, Rift Station Safe-Zone perimeter, and Stasis domes with continuous 2D world-space Quintic-smoothed FBM clouds, soft radial feathering, and monotonic elapsed-second timing so flying near the perimeter never shows grid boxes or animation resets while preserving live 220px proximity lightning strikes.",
          "Line-Free True Deep-Space Backdrop & GitHub Release SHA-1 Output: Removed all sector grid crosshairs, coordinate rings, megastructure wireframe lines, micro-rock wireframe rims, and nebula wrap seams in favor of deep #010308 to #040917 space, multi-plane feathered indigo/violet/cyan nebulae, 3-plane pinpoint stars, distant softly-lit celestial bodies, and automatic RIFT_APK_SHA1 fingerprint output in GitHub Releases.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 112,
      versionTag = "v1.0.112 // BUILD #112",
      releaseDate = "Nov 24, 2026",
      headline = "Google Sign-In OAuth Registration, Firestore Named Database Provisioning & Credential Manager Reliability",
      badgeLabel = "GOOGLE SIGN-IN & CLOUD SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Registered com.game.rift Signing Fingerprints & Web Client ID: Provisioned Firebase Auth Google Sign-In and the named Firestore database for com.game.rift with both the AI Studio debug certificate and Google Play App Signing certificate plus default_web_client_id.",
          "Reliable Credential Manager Activity Context & Non-Blocking Sign-In: Unwrapped host Activity context for CredentialManager.getCredential across AuthScreen and Helm Systems account linking, removed premature pre-flight connectivity blocks on virtualized networks, and cleared Drifter guest state automatically upon Google login.",
          "Guarded Debug App Check & Deployed Firestore Security Rules: Restricted DebugAppCheckProviderFactory installation strictly to runs with an injected debug token so unattested debug builds never reject Auth or Firestore requests, and deployed verified Firestore security rules.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 111,
      versionTag = "v1.0.111 // BUILD #111",
      releaseDate = "Nov 24, 2026",
      headline = "Unified Volumetric Storm-Cloud Rifts, Fracture Lightning & Zero Central or Spinning Balls Anywhere",
      badgeLabel = "VOLUMETRIC RIFTS & ZERO CENTER BALLS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Zero Central or Orbiting Balls & Collarless Rift Tears: Removed all central balls, orbs, cores, emitter node dots, circular droplet beads, flat curved pinwheel blades, and segmented metallic Rift collars across Plasma, Repulsor, Gravity, Phase, and Unstable Merged Rifts, Safe Zone, Stasis bubbles and jails, Star Forge previews, Tactical Codex icons, and the Outer Rift Wall while keeping 2.5D metallic and basalt hull detail on starfighters, Rift Station, Supply Pods, and 224x224 sector obstacles.",
          "Unified Volumetric Storm-Cloud Turbulence & Fracture Lightning: Unified Playfield Rifts, Unstable Merged Rifts, Stasis containment rims, Safe Zone storm rims, and the Outer Rift Wall around multi-octave volumetric storm-cloud turbulence, jagged spacetime fracture rims, and branching plasma lightning veins using GPU AGSL shaders on API 33+ and zero-allocation multi-octave volumetric Canvas rendering on API 24-32.",
          "Continuous Non-Snapping Monotonic Motion: Replaced modular wraparound timers and angular discontinuity seams with continuous monotonic elapsed-time phases and seamless 2D directional coordinates so approaching the Outer Rift Wall or inspecting any Rift, Stasis dome, or Star Forge preview animates smoothly with zero periodic snapping or resets.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 110,
      versionTag = "v1.0.110 // BUILD #110",
      releaseDate = "Nov 23, 2026",
      headline = "Spacetime-Tear Playfield Rifts, Full-Width Side-Bay Selectors, Overwatch Info Stage, Complete Tactical Codex, Shard Store & Merged Tutorial",
      badgeLabel = "SPACETIME RIFTS, OVERWATCH INFO STAGE & CODEX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Spacetime-Tear Playfield Rifts & Stepped Multi-Layer Parallax: Upgraded Gravity, Repulsor, Phase, Plasma, and Unstable Merged Rifts into volatile spacetime tears with deep #02040A-to-#000000 abyssal event horizons, counter-drifting billowing storm turbulence shelves across 0.14x/0.36x/0.68x/1.00x parallax planes, jagged spacetime fracture rim teeth paired with segmented 5-stop metallic collars, forked rim-to-throat lightning bolts, and crisp optical meniscus highlights matching the arena boundary storm and Star Forge core.",
          "Full-Width Side-Bay Selectors, Scaled Typography & Single Action Controls: Expanded left and right flanking side-bay decks across 100% of available horizontal width from safe-drawing screen edges to the central Overwatch bezel, scaled selector and readout typography up for clear mobile legibility, replaced text badges with Resonance crest icons across arena ship labels, HUD kill feeds, matchmaking, and modals, and eliminated duplicate exit, launch, and Flux charge buttons.",
          "Overwatch Information Stage, Complete 5-Section Tactical Codex & Full Shard Store: Wired side-bay selectors across Hangar, Rift Frame, Game Modes, Rift Conduit, Shard Store, and Helm Systems so selecting ships, modules, modes, supply buffs, rifts, Rift Station obstacles, cosmetics, or codex entries renders rich visual and plain-English inspection cards inside the central Overwatch stage, expanded the Tactical Codex to cover all gameplay systems, and exposed the full Shard Store from the top Shard readout.",
          "Merged Solo Tutorial With Accidental-Exit Confirmation Guard: Unified legacy guide and practice triggers into a single Tutorial launch action across the Rift Hub and Helm Systems, and added an explicit Exit Tutorial confirmation prompt on controller B, system Back, and HUD exit taps so accidental button presses never drop pilots out of flight training.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 109,
      versionTag = "v1.0.109 // BUILD #109",
      releaseDate = "Nov 23, 2026",
      headline = "Abyssal Dark-Core Contrast & Stepped Multi-Layer Parallax on Playfield Rifts",
      badgeLabel = "ABYSSAL RIFTS & PARALLAX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Abyssal Dark-Core Event-Horizon Contrast: Deepened the interior funnel and central singularity throat across Gravity, Repulsor, Phase, Plasma, and Unstable Merged Rifts to a multi-stop abyssal void (#02040A trench to #000000 core) so containment rims, electric rim arcs, and glowing plasma filaments stand out with sharp contrast and zero washed-out centers or white ship hit-flashes.",
          "Stepped Multi-Layer Camera Parallax & Distinct Swirl Depth: Added zero-allocation stepped parallax offsets across outer containment collars, upper sub-collar shear trenches, mid-depth swirl and ingress plume bands, and deep abyssal throats driven smoothly by viewport/camera position and distinct rotational rates across the 2.5D arena, Overwatch, Star Forge, and Tactical Codex.",
          "Zero-Impact Physics Separation: Kept all stepped Rift depth offsets strictly visual with zero changes to physical collision radii, 0.92x swept weapon absorption, >= 260px Gravity Rift tidal crush (950/s), or 10.0s Unstable Rift convergence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 108,
      versionTag = "v1.0.108 // BUILD #108",
      releaseDate = "Nov 22, 2026",
      headline = "Unified com.game.rift Package Identity, Firebase App Provisioning & CI Google Sign-In Pipeline",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Unified com.game.rift Package Identity & Version Code 108: Updated defaultConfig.applicationId directly to com.game.rift with versionCode = 108 and versionName = 1.0.108 in app/build.gradle.kts (synced 1:1 with CURRENT_RIFT_BUILD_VERSION = 108), privacy.html, and FirestoreEmulatorTestBase while keeping Kotlin namespace = com.example intact.",
          "Firebase & Google Cloud OAuth Provisioning for com.game.rift: Provisioned the com.game.rift Android client (1:65019105126:android:25130544cd475e527cc2a7) and Web OAuth Client (client_type 3) in Firebase project gen-lang-client-0921275231 alongside named Firestore Enterprise database ai-studio-android-e89169ef-97d3-4e29-8d52-8ef180c62ff3.",
          "GitHub Actions Cloud Auth & Multi-Client Config Support: Updated .github/workflows/build-apk.yml to materialize app/google-services.json from GOOGLE_SERVICES_JSON (or RIFT_FIREBASE_API_KEY + RIFT_WEB_CLIENT_ID), preserve multi-client google-services.json entries without corrupting mobilesdk_app_id, bind the provisioned Firestore database ID instead of (default), and keep google-services.json excluded from public codebase snapshots.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 107,
      versionTag = "v1.0.107 // BUILD #107",
      releaseDate = "Nov 22, 2026",
      headline = "RIFT_WEB_CLIENT_ID Workflow Injection & Explicit Google Sign-In Status Feedback",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "RIFT_WEB_CLIENT_ID Build Workflow Fallback Injection: Bound RIFT_WEB_CLIENT_ID from repository secrets in .github/workflows/build-apk.yml and wrote default_web_client_id into app/src/main/res/values/auth_fallback.xml (falling back to 000000000000-placeholder.apps.googleusercontent.com only when RIFT_WEB_CLIENT_ID is empty) while enforcing versionCode >= 107.",
          "Clear Plain-English Google Sign-In Feedback on Cancel or Failure: Updated onGoogleSignInClicked and AuthScreen so cancelled, dismissed, unconfigured, or failed Google Sign-In attempts always reset isLoading to false and display an explicit plain-English status message in auth_error_text instead of failing silently.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 106,
      versionTag = "v1.0.106 // BUILD #106",
      releaseDate = "Nov 22, 2026",
      headline = "Google Play Console com.game.rift Package Alignment, Version Code 106 & Startup Crash Guard",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Google Play Console com.game.rift Package Alignment: Restored applicationId = com.game.rift and aligned all google-services.json package_name entries to com.game.rift during the GitHub release build step so RIFT-release.aab and RIFT.apk match the active Google Play Console listing without package-name or content-provider-authority conflicts.",
          "Version Code 106 Synchronization: Incremented versionCode to 106 and versionName to 1.0.106 in app/build.gradle.kts synced 1:1 with CURRENT_RIFT_BUILD_VERSION = 106 and enforced versionCode >= 106 in CI.",
          "Preserved Safe Firebase & First-Launch Crash Guard: Kept RiftApplication registered in AndroidManifest.xml with early fallback FirebaseOptions initialization, uncaught exception and coroutine startup guards across RiftApplication and MainActivity, and android.hardware.screen.landscape marked optional (android:required=false) so launching on tester phones never closes immediately.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 105,
      versionTag = "v1.0.105 // BUILD #105",
      releaseDate = "Nov 22, 2026",
      headline = "GitHub Firebase Startup Crash Fix, Preserved Package Identity & Optional Landscape Feature Flag",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Early Safe Firebase & Uncaught Exception Guard: Added RiftApplication registered in AndroidManifest.xml so FirebaseApp initializes early with format-valid fallback FirebaseOptions (applicationId, apiKey, projectId, and gcmSenderId) before any FirebaseAuth, FirebaseFirestore, RiftRepository, or RiftViewModel call runs on builds without google-services.json, paired with process-wide uncaught exception and coroutine startup guards in RiftApplication and MainActivity.",
          "Preserved Package Identity Across GitHub Releases: Stopped overwriting applicationId to com.game.rift in .github/workflows/build-apk.yml so GitHub APK and Play Store AAB builds preserve applicationId = com.aistudio.riftarena.vxpqzm and match Google Play Console and Firebase resources cleanly.",
          "Optional Landscape Hardware Feature Declaration: Added android.hardware.screen.landscape with android:required=false in AndroidManifest.xml so Google Play Console does not treat landscape sensor orientation as a restrictive hardware requirement.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 104,
      versionTag = "v1.0.104 // BUILD #104",
      releaseDate = "Nov 22, 2026",
      headline = "Play Console Version Code 104 Sync & Defensive First-Launch Crash Protection",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Play Console Version Code 104 Build Pipeline Fix: Removed the release workflow override that replaced app/build.gradle.kts versionCode and versionName with the workflow run number (73), ensuring RIFT-release.aab and RIFT.apk retain versionCode 104 (v1.0.104) for clean Google Play Console uploads.",
          "Release Package Firebase Resource Alignment: Aligned the release package identifier in CI Google Services processing so Play Store and direct APK builds bundle matching Firebase initialization resources without duplicate string conflicts.",
          "Defensive Startup & First-Launch Crash Protection: Guarded MainActivity window setup, Firebase Auth / App Check initialization, Credential Manager, audio synthesizer boot, sprite prewarming, and saved profile hydration with safe try/catch fallbacks so device-specific runtime errors on first launch never close the app.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 103,
      versionTag = "v1.0.103 // BUILD #103",
      releaseDate = "Nov 22, 2026",
      headline = "4-Card Rift Hub, Tall Clickable Info Pills, Scrollable Side-Bays, Rift Frame, Star Forge Shader/Splat Lab in Helm Systems, Option #1 Overwatch Inspector, Custom 5% Adjusters & Survival Telemetry",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "4-Card Rift Hub, ~2x Taller Clickable Info Pills & Vertically Scrollable Side-Bays: Streamlined Rift Hub peripheral hardware cards from 6 to 4 (Hangar Deck and Rift Frame on the left wing; Subspace Comms and Active Rifts on the right wing), doubled the height of the top and bottom info pills with direct click-through triggers (Callsign to Pilot Dossier, Resonance to Rift Conduit Rank & Daily Directives, Rift Shards to Shard Store, and Syndicate / Squadron to Syndicate & Squadron with Resonance/Activity sorting), made flanking side-bays vertically scrollable beside the 1.0x to 6.0x Overwatch viewport, renamed All Modes to Active Rifts, kept Subspace Comms full-screen with the old multi-tab top bar stripped out, and kept CHARGE [Flux icon] locking ships without auto-launching.",
          "Clean Hangar Ship Names, Dedicated Rift Frame Bay & Star Forge Shader/Splat Lab in Helm Systems: Stripped numeric prefixes from ship names across Hangar, Overwatch prompts, and Dossier (displaying VIPER, BASTION, and RIFT FRAME cleanly), wired Rift Frame from both the left-wing Hub card and Ship #10 in Hangar to the Frame A-E 100-Point loadout and Resonance-unlocked cosmetic buff bays, relocated Developer Star Forge 1:1 into Helm Systems alongside audio/display controls, cloud sync health, update check, account switcher, and Tactical Codex, and expanded Star Forge with AGSL shader and soft Gaussian/splat tuning controls on the 1:1 playfield (180px safe-zone core) with single-tap clean exit back to Rift Hub.",
          "Option #1 Overwatch Readout & Tappable Match Inspector: Removed RIFT-01, RIFT #01/#02/#03, and [FAV] tags from Overwatch, cycling strictly between public Sector Convergence, public Flux Core, and your own eligible Custom Game via top-left up/down chevrons with Line 1 match name and Line 2 MM:SS LEFT, Resonance crest value, and real human pilot count; tapping the Overwatch readout opens scrollable match intel on the left and every real human pilot in that Rift on the right with tap-to-inspect circular Overwatch dossiers and Squad Up.",
          "Custom Game 5% Damage Taken & Weapon Flux Cost Adjusters + Filterable Browser HTML Survival Spreadsheet: Added 5%-increment Damage Taken and Weapon Flux Cost sandbox scale adjusters (0% to 100%, default 100%) strictly inside Custom Games, tracked per-ship and session alive durations from spawn to elimination or match end across all 10 hulls and AI bots, and added an interactive filterable HTML telemetry spreadsheet plus 1-click CSV/JSON export in Pilot Dossier.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 102,
      versionTag = "v1.0.102 // BUILD #102",
      releaseDate = "Nov 21, 2026",
      headline = "True Top-to-Bottom Overwatch, Terminal Readout, Filtered Public/Custom Overwatch, Non-Launching Ship Charge & Clean Full-Screen Subspace Comms",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "True Top-to-Bottom Edge-to-Edge Overwatch Stage & Open-Corner Hardware Ergonomics: Removed horizontal bars and dead vertical padding above and below Overwatch so the live circular Overwatch radar viewport (1.0x to 6.0x pinch-to-zoom, drag pan, double-tap reset, gunmetal/cyan #091528, #00F5D4, and #38BDF8 bezel, 72 calibrated degree ticks, and top-left optical specular meniscus highlight) spans top-to-bottom across phones and 8.8-inch tablets with >= 48dp touch targets.",
          "Terminal-Style Top-Left Overwatch Readout, Up/Down Chevrons & Strict Public/Custom Match Filter: Framed crisp monospace terminal telemetry between simple up and down chevrons in the upper-left open space outside Overwatch showing active game mode/name, live 1-hour reset or match countdown, average Resonance, and real human player count, placed Rift In opposite in the upper-right open space, placed contextual Back/Cancel and Charge/Confirm controls in the lower-left and lower-right open spaces, and filtered Overwatch strictly to public Sector Convergence, public Flux Core, and your own active Custom Game only when its base mode is Sector Convergence or Flux Core.",
          "Non-Launching CHARGE [Flux Icon] Ship Lock Returning Cleanly to Rift Hub: Tapping CHARGE [Flux icon] (matched 1:1 to CHARGE text scale) locks that ship across all game modes with orbiting Flux icons and dissolves cleanly back to the Rift Hub without automatically launching into the match currently shown in Overwatch.",
          "Unified Side-Bay & Circular Overwatch Glass Prompt Flow + Clean Full-Screen Subspace Comms Header: Routed all non-full-screen Hub views (Hangar, Squadron, Syndicate, Game Mode Selector, Rift Conduit, Pilot Dossier, and Helm Systems / Tactical Codex) into flanking side-bays and circular Overwatch glass prompts with a persistent top-left Rift Hub return button, while keeping Subspace Comms full-screen and stripping out the old top multi-tab navigation bar.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 101,
      versionTag = "v1.0.101 // BUILD #101",
      releaseDate = "Nov 21, 2026",
      headline = "Edge-to-Edge Overwatch Rift Hub, Digitizing Side-Bays, Circular Glass Prompts & Charge Flux Ship Lock",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Edge-to-Edge Overwatch Centerpiece & Sculpted Gunmetal/Cyan Hardware Terminal: Expanded the live circular Overwatch stage (1.0x to 6.0x pinch-to-zoom, drag pan, double-tap reset, Favorite pin, Highest Combined Resonance default, Rift In, and All Modes) edge-to-edge across the full viewport with zero outer margin frame, framed by a sculpted gunmetal and cyan radar bezel (#091528 and #0B192E with #00F5D4 and #38BDF8 accents), 72 calibrated degree ticks, radial reticle lines, top-left specular meniscus highlights, >= 48dp hardware bays in deep abyssal slate (#02050B, #030711, and #060D1A), and an anchored top-left Rift Hub return trigger.",
          "Digitizing 10-Ship Hangar Side-Bays, Circular Glass Ship Prompt & Charge Flux Orbiting Lock: Tapping Hangar Deck smoothly digitizes the flanking bays beside Overwatch into 10 slowly spinning 2.5D ships (5 on the left and 5 on the right). Tapping any ship opens a circular glass stats prompt confined inside the Overwatch lens with a CHARGE [Flux icon] button matched 1:1 to the CHARGE text scale that locks that ship across all game modes until another ship is charged, rings the ship with rotating Flux icons, and carries that charged ship with its orbiting Flux icons back into the Rift Hub view.",
          "Clean Squadron & Syndicate Split, Circular Pilot Dossier & Playfield-Style Right Formation: Split Squadron and Syndicate into dedicated Rift Hub hardware bays. Tapping Squadron digitizes the left bay into a filterable online pilot roster (All, Syndicate, and Friends) displaying each pilot's Best Ship 2.5D graphic before their callsign, opens a circular glass dossier with Squad Up controls inside Overwatch when a pilot is tapped, and renders locked-in 2.5D ship graphics on the right with ship Resonance above and callsign below matching 2.5D playfield style.",
          "Digitizing Game Mode Selector Flanking Bays & Full-Screen Subspace Comms With Voice Controls: Wired All Modes into smooth digitizing flanking bays beside Overwatch for all 6 competitive modes, Public Custom Game rooms, and 6-character Private Join Codes in plain-English Rift terminology, while keeping Subspace Comms full-screen with Rift AI and runtime-permission Team Match and Squadron voice chat controls preserved.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 100,
      versionTag = "v1.0.100 // BUILD #100",
      releaseDate = "Nov 21, 2026",
      headline = "Overwatch-Anchored Radial 2.5D/3D Rift Hub UI Redesign & Multi-Device Touch Polish",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Expanded Dimensional Overwatch Centerpiece & 72-Tick Vernier Bezel: Enlarged the live circular Overwatch viewport (1.0x to 6.0x pinch-to-zoom, drag pan, double-tap reset, Favorite pin, and Highest Combined Resonance default) inside a precision multi-stepped 3D titanium collar with 72 radial azimuth ticks, 4 optical lock clamps, inward-rippling polar matrix rings, meniscus specular and chromatic dispersion highlights, and arc-contoured top sector selector and bottom Rift In / All Modes cradles.",
          "Orbital C-Arc Wing Geometry & Concave-Contoured 2.5D/3D Module Plates: Staggered and arc-contoured the six surrounding Rift Hub module plates (Ships & Builds, Star Forge, Comms & Rift AI, Rift Conduit, Syndicate & Squadron, and Pilot Dossier) around the circular Overwatch equator with concave inner bezels, under-chassis ambient occlusion shadows, stepped obsidian readout wells, illuminated coupling manifolds, and 24-tick 3D turret emblem sockets.",
          "Concentric Radial Bridge Chassis & Sculpted Internal Hub Decks: Anchored the Rift Hub bridge backdrop directly to the Overwatch center with polar astrogation gridlines, dual beveled bulkhead rings, and six dual-walled plasma power conduits, while upgrading Convergence Gate and Subspace Comms & Rift AI panels to matching multi-layered 2.5D hardware bevels.",
          "Universal >= 48dp Touch Targets & Phone / 8.8-Inch Tablet Fit: Tuned responsive wing-to-center proportions, cradle widths, and >= 48dp interactive hit targets via BoxWithConstraints and WindowInsets.safeDrawing so compact phones, ultrawide phones, foldables, and 8.8-inch tablets render with generous clearance and zero clipping.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 99,
      versionTag = "v1.0.99 // BUILD #99",
      releaseDate = "Nov 21, 2026",
      headline = "Sculpted 2.5D/3D Rift Hub Redesign Framing the Dimensional Overwatch Centerpiece",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Dimensional Overwatch Centerpiece Bezel & Zero-Overlap 3-Tier Bay: Framed the live circular Overwatch viewport (1.0x to 6.0x pinch-to-zoom, drag pan, double-tap reset, Favorite pin, and Highest Combined Resonance default) inside a dedicated 3-tier bay with a sculpted titanium collar, 36 radial azimuth ticks, optical meniscus specular rim highlights, top instance selector bridge, and bottom Rift In plus All Modes launch actuators.",
          "Sculpted 2.5D/3D Radial-Coupled Bridge Module Plates: Replaced flat rectangular Rift Hub cards with six contoured multi-layer hardware plates (Ships & Builds, Star Forge, Comms & Rift AI, Rift Conduit, Syndicate & Squadron, and Pilot Dossier) featuring 3D turret emblem sockets, beveled specular rims, illuminated Overwatch coupling conduits, and distinct non-duplicated live readouts.",
          "Armored Top Command Crown & >= 48dp Touch Ergonomics: Redesigned the Rift Hub top command bar with recessed dark-glass telemetry wells, tactile beveled hardware switches for Pilot Dossier, Switch Account, Rift Conduit, Syndicate, Squadron, Guide, Helm Systems, Rift Out, and Practice Rift, and generous >= 48dp touch targets throughout.",
          "Responsive Multi-Form-Factor Bridge Scaling: Tuned Rift Hub wing-to-viewport proportions, typography, and spacing via BoxWithConstraints and WindowInsets.safeDrawing so both compact landscape phones and 8.8-inch tablets render with crisp hierarchy and zero clipping.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 98,
      versionTag = "v1.0.98 // BUILD #98",
      releaseDate = "Nov 21, 2026",
      headline = "2.5D Arena & HUD Team Readability, Destructive Action Confirmation Guards & In-Place Pill Controls",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "2.5D Grounded Tactical Rings & Allied Overhead Flux Bars: Added perspective-grounded under-ship tactical rings in the 2.5D arena featuring an Emerald-Cyan dual ring and forward heading chevron for your ship, Sky-Blue rings and overhead Flux micro-bars for allied ships, and Crimson-Coral rings with Solar-Gold leader accents for enemy ships.",
          "Relative Your Team vs Enemy Team Scoreboards & Off-Screen Edge Chevrons: Updated the top ranked mode banner and Rift Control tug-of-war bar to display Your Team in Sky-Blue on the left and Enemy Team in Crimson on the right relative to your frequency, paired with HUD-safe off-screen directional chevrons and distance readouts for allies and active mode objectives.",
          "Confirmation Guards on Reset Pilot & Switch Account: Added confirmation dialogs before executing Reset Pilot in Pilot Dossier or Switch Account in Rift Hub and Helm Systems to prevent accidental single-tap progress resets or account sign-outs.",
          "In-Place Ship & Frame Pill Controls Plus Unified Callsign Rename: Kept Hangar ship selection always valid without deselecting on re-tap, made Frame A to E pills on Ship 10 interactive in place, made the Convergence Gate Ship pill selectable in place across all 10 hulls, and unified Callsign rename rules across Hangar and Pilot Dossier (first rename free per account, 250 Rift Shards thereafter).",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 97,
      versionTag = "v1.0.97 // BUILD #97",
      releaseDate = "Nov 20, 2026",
      headline = "Smooth Rift Hub Card Transitions, Squadron Sorting, Live Multi-Player Combat Sync & Cloud Custom Game Directory",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Smooth Rift Hub 6-Card Slide & Fade Transitions: Added directional slide and fade transitions when entering, exiting, or switching directly between the 6 Rift Hub cards (Ships, Forge, Comms, Conduit, Syndicate, and Dossier) via quick-switch header pills without occluding the live Overwatch aperture.",
          "Squadron Management Sorting by Activity or Resonance: Added interactive Activity and Resonance sort toggles in Squadron Command so pilots can organize Squadron members and linked Sworn Pilots by live combat/online status or Resonance level with real-time Resonance badges.",
          "Continuous Real-Time Multi-Player Position, Weapon & Hit Sync: Fixed a timestamp merge bug where initial null server timestamps froze remote pilots at Rift Station Safe Harbor, replaced concurrent presence writes with a single-flight conflated ~9Hz telemetry channel, and added reflection-safe pilot deserialization plus deduplicated HIT combat reconciliation.",
          "Cloud Public Custom Game List & 6-Character Private Join Codes: Added Firestore-synced custom game rooms (/custom_games/{roomCode}) with deterministic sector IDs, a live Public Custom Game List in Convergence Gate and Overwatch, and instant Private Custom Game lookup and entry via 6-character Join Codes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 96,
      versionTag = "v1.0.96 // BUILD #96",
      releaseDate = "Nov 20, 2026",
      headline = "Official RIFT Winged Vortex Crest Adaptive & Multi-Density App Icon",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "High-Definition RIFT Winged Vortex Crest Adaptive Icon: Installed the official gunmetal, gold, and cyan-magenta swirling vortex crest artwork inside the 66dp Material You safe zone of ic_launcher_foreground.xml over a seamless #03060B deep-space background.",
          "Full Multi-Density Square & Circular PNG Launcher Suite: Generated crisp PNG32 ic_launcher.png and circular-masked RGBA ic_launcher_round.png icons across mdpi, hdpi, xhdpi, xxhdpi, and xxxhdpi densities for universal Android launcher and Play Store compatibility.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 95,
      versionTag = "v1.0.95 // BUILD #95",
      releaseDate = "Nov 20, 2026",
      headline = "Rift Hub Card Refinement, Rift AI & Squadron Naming Standardization, and Direct Rift In Mode Flow",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Refined 6-Card Rift Hub Layout: Top-left Hangar Deck displays the active or locked ship name beneath the title, overlays the pilot's Best Ship (or Ship #1 if none), and shows strictly BEST or LOCKED in the top-right badge; middle-left Starforge features a plain-English sub-label; bottom-left Subspace Comms hosts live chat and Rift AI.",
          "Clean Right-Dock Telemetry & Syndicate Identity: Top-right Rift Conduit shows Conduit Rank alongside the Resonance crest icon without redundant Shard counts; middle-right displays the pilot's active Syndicate name with Squadron status; bottom-right anchors Pilot Dossier.",
          "Rift Hub, Rift AI & Squadron Terminology Standardization: Standardized all hub headers, navigation pills, Subspace Comms channels, tactical pings, and fleet invites on Rift Hub, Rift AI, Rift Station, and Squadron in plain English.",
          "Streamlined Rift In Mode Selection Flow: Consolidated Overwatch around a single clean Rift In action that opens the scrollable Convergence Gate mode list with Sector Convergence at the top, entering the chosen Rift directly with the ship indicated on Hangar Deck (BEST or LOCKED).",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 94,
      versionTag = "v1.0.94 // BUILD #94",
      releaseDate = "Nov 20, 2026",
      headline = "Droplet Reaction Visuals: Inward-Blooming Ingress Plumes, Reactive Precipitates & Filament Trails, and Refractive Lens Meniscus Rims",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Localized Inward-Blooming Plasma Ingress Plumes: Playfield Rifts, Unstable Merged Rifts, Eclipse Stasis spheres, Stasis Breach containment domes, Rift Control capture zones, Rift Station Safe Harbor, Star Forge stage fields, and Codex previews now emit localized teardrop and bifurcated plasma plumes blooming inward along discrete angular ingress vectors.",
          "Reactive Crystalline Precipitates & Glowing Filament Trails: Gravity Rift and Unstable Rift projectile, ship-debris, and obstacle absorptions, Stasis dome reflections, Rift plasma or slingshot contacts, and outer Storm Wall strikes now nucleate faceted crystalline precipitate clusters and curved cyan, gold, and violet plasma filament trails along the reaction wake with zero solid white ship hit-flashes.",
          "Refractive Lens & Optical Meniscus Rim Highlights: Added crisp top-left optical meniscus specular crescents, counter-lit internal caustic refraction arcs, and gravitational throat lensing highlights across circular Rift collars, Stasis and Rift Control containment rims, Flux Core orbs, Rift Station Safe Harbor, Star Forge circular cores, and the Rift Hub Overwatch aperture, paired with plain-English Star Core and Resonance labels.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 93,
      versionTag = "v1.0.93 // BUILD #93",
      releaseDate = "Nov 20, 2026",
      headline = "Per-Account Callsign Isolation, Cross-Device Cloud Callsign Carry-Over, Live Matchmaking Queue ViewModel & Plain-English Resonance Targets",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Strict Per-Account Callsign Isolation Across Shared Devices: Signed-in Sworn Pilot accounts now read and write callsigns and initial callsign flags strictly under per-UID keys without inheriting unscoped callsigns from previous accounts, and switching accounts or signing out automatically clears unscoped callsign state.",
          "Automatic Multi-Device Cloud Callsign Carry-Over: Signing into a Google account on another phone or tablet automatically syncs that pilot's saved cloud dossier callsign onto the device and active starfighter unless the pilot explicitly renamed their callsign during the current session.",
          "Live Matchmaking Queue ViewModel & Lobby Pilot Roster: Added a dedicated MatchmakingQueueViewModel managing ranked queue status transitions (Balanced +/- 250 RES window -> Open Resonance Bracket -> Match Locked / Cancelled / Timed Out), Strike Wing Resonance averages, live lobby pilot chips, and the 15.0-second ceiling.",
          "Switch Account Reset & Plain-English Resonance Target Wording: Wired Switch Account in Rift Hub and Helm Systems to cleanly cancel active queues, scrub unscoped session callsign keys, and return to the Auth Command Tablet, while standardizing Subspace Comms, Rift AI, and Syndicate Citadel on plain-English Resonance target phrasing.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 92,
      versionTag = "v1.0.92 // BUILD #92",
      releaseDate = "Nov 20, 2026",
      headline = "RIFT Title Artwork Loading Screen, Automatic On-Open Update Checker, Prominent Switch Account Flow & Complete Plain-English Resonance Scrub",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Full-Screen RIFT Title Artwork Loading Screen & Auth Backdrop: Bundled high-definition RIFT title key art (metallic neon-trimmed RIFT emblem over a crackling purple-cyan plasma rift sphere with dogfighting starfighters) as a crisp responsive startup loading screen with plain-English initialization progress, echoed across the Auth Command Tablet backdrop.",
          "Automatic On-Open Update Check (Play Store + Sideload Releases): Added automatic launch-time update checking that triggers official Google Play In-App Updates on Play Store installs and checks GitHub Releases (GratzDude/RIFT) on direct APK installs with a non-blocking update banner and 1-tap release download link, plus manual update check controls in Helm Systems.",
          "Prominent Switch Account Button in Rift Hub & Helm Systems: Surfaced a dedicated Switch Account button in the Rift Hub top bar and at the top of Helm Systems (Audio & Account) that clears Google credentials, signs out of Firebase, resets Drifter guest bypass, and returns cleanly to the Auth screen for both Sworn Pilots and Drifters.",
          "Final Plain-English Resonance Scrub Across Comms, AI & Modals: Replaced remaining legacy HVT, Bounty/BTY, and Dyson phrasing across Subspace Comms quick pings, Rift AI starter chips and telemetry, Syndicate Citadel, Pilot Dossier, Helm Systems previews, and arena ship labels with plain-English Resonance and Rift Leader terminology.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 91,
      versionTag = "v1.0.91 // BUILD #91",
      releaseDate = "Nov 20, 2026",
      headline = "Silk-Smooth Remote Ship Motion: C1-Continuous Velocity Dead-Reckoning, Critically Damped Frame Smoothing & 95ms Active-Match Heartbeats",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "C1-Continuous Target & Error-Offset Tracking (Zero Packet Snapping): Incoming remote pilot heartbeats now update smooth target coordinates, velocity, heading, and turret aim while capturing continuous positional and velocity offsets relative to the live ship state so packet arrivals never yank coordinates or cause short-distance micro-hops.",
          "Closed-Form Critically Damped Dead-Reckoning Every Frame: Remote human ships integrate velocity continuously every simulation frame (x += vx * dt, y += vy * dt) paired with closed-form critically damped spring-damper decay (omega = 14.5 rad/s, zero overshoot), shortest-arc heading/aim smoothing, post-bounce offset alignment, and safe arenaRadius clamping, snapping immediately only on large warps (> 650px), fresh spawn/respawn, or sector entry.",
          "95ms Active-Match Heartbeats & Instant Burst Sync: Tightened active combat and matchmaking queue heartbeat cadence to 95ms (keeping 1,200ms in unjoined hub orbit) and wired instant out-of-band heartbeat pushes on spawn/respawn, afterburner ignition/release, manual brake engagement, Phase Dash, Hyper Surge / speed boosts, secondary ability fire, and sector changes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 90,
      versionTag = "v1.0.90 // BUILD #90",
      releaseDate = "Nov 20, 2026",
      headline = "Rift Hub & Rift Station Rebrand, Cohesive Rift & Star Forge Visuals, Account/Drifter Switcher, Context-Aware Strike Wing Invites, Per-UID Cloud Resonance & Level Persistence, Above-Average Resonance Glow, Team Voice & Adaptive Bot Resonance",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Rift Hub, Rift Station, Rift In / Rift Out & Plain-English Scrub: Standardized nomenclature across Auth, Rift Hub, Rift Station, Rift AI, Hangar, Star Forge, Pilot Dossier, Syndicates, Rift Conduit, Codex, and 2.5D HUD with plain-English labels and zero HVT, Dyson, Bounty/BTY, or developer jargon.",
          "In-App Account & Drifter Switcher + Context-Aware Strike Wing Invites: Added instant in-app switching between Google accounts, Sworn Pilot, and Drifter without uninstalling, plus real-time Strike Wing invites displaying a centered modal in Rift Hub, a compact top-left banner in public FFA Rifts, and automatic rejection during team matches.",
          "Per-UID Resonance & Pilot Level Persistence + Cloud Progression Sync: Isolated all 5 XP sources, Pilot Level, per-ship Resonance (1..10), Live/Peak Resonance, Rift Shards, combat stats, and Frame A-E loadouts per Sworn UID so swapping to Drifter or switching accounts never resets progression, backed by monotonic Firestore cloud sync.",
          "Above-Average Resonance Glow & Cohesive Rift / Star Core Visuals: Replaced HVT ship labels with a dynamic golden-cyan halo on every pilot above the active match's average Resonance, and unified Playfield Rifts and the central Star Forge Star Core with multi-layered swirling plasma filaments matching the outer Rift storm wall and Stasis spheres.",
          "Persisted Discord-Style Subspace Comms, Team Voice Chat, Adaptive Bot Skill & Hub Tap Telemetry: Persisted Subspace Comms locally and via Firestore across restarts, added runtime-permission Team Voice mic controls and speaking status in team matches and Strike Wing comms, scaled AI bot Resonance and combat skill dynamically to player Resonance with aggregated cloud bot telemetry, and added non-text Rift Hub screen tap logging.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 89,
      versionTag = "v1.0.89 // BUILD #89",
      releaseDate = "Nov 20, 2026",
      headline = "Smooth Per-Frame Remote Ship Dead-Reckoning, 110ms Active Combat Heartbeats & Post-Death Instance Sync Stability",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Smooth Per-Frame Remote Ship Dead-Reckoning & Damped Interpolation: Replaced snapshot step-snapping on remote human ships with continuous per-frame velocity dead-reckoning (x += vx * dt, y += vy * dt) paired with frame-rate-independent damped position, velocity, heading, and turret-aim blending toward extrapolated network targets, snapping immediately only on large jumps (> 550px), sector entry, or respawn while clamping inside arenaRadius.",
          "110ms Active-Combat Heartbeats & Zero-Latency Lifecycle Broadcasts: Tightened active combat and matchmaking queue heartbeat cadence to 110ms (1,200ms in hub orbit) and wired instant out-of-band heartbeats on local ship elimination, respawn completion, match deployment, and round transitions.",
          "Post-Death & Round-Transition Rift Instance Sync Stability: Locked activeSectorInstanceOverride, currentCustomGame, activeRankedMode, and activeMatchSectorTag() across ship eliminations, respawns, Hangar hull swaps, and round resets while holding remote human respawns for authoritative spawn coordinates and safeguarding active sector pilots against stale lobby snapshot overwrites.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 88,
      versionTag = "v1.0.88 // BUILD #88",
      releaseDate = "Nov 19, 2026",
      headline = "Real-Time Multi-Device Presence & PvP Roster Sync Fix, Purge [GUE]/[NOV] Ghost Syndicates & Full Resonance Copy Scrub",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Monotonic Multi-Device Presence & Combat Event Sync: Switched remote pilot freshness and combat event stream tracking in RiftRepository to monotonic SystemClock.elapsedRealtime() so cross-device clock skew and server timestamp resolution never drop active pilots after 45s or across app restarts.",
          "Instant Sector Alignment & Global Subspace Comms: Deploying into a match, leaving a match, restoring a suspended match, or opening Subspace Comms immediately aligns viewModel.setActiveSector(...) and fires pushLivePilotHeartbeatNow() so connected devices share canonical sector IDs, live combat events, and Subspace Comms.",
          "Zero-Wipe In-Place PvP Roster Updates: Remote pilots joining or updating in an active match now spawn and update cleanly in-place via replaceBotWithHuman without calling rebuildRosterForMode or resetting arena obstacles, timers, or local ship state.",
          "Human-Founded Syndicates Only (Purged [GUE] & [NOV] Ghosts): Added GUE, GUES, GUEST, NOV, and NOVA to reserved Syndicate tag filters, stopped truncating default GUEST tags into [GUE]/[GUES], removed preset NOVA VANGUARD defaults, and purged non-human Syndicate entries across local storage and cloud directory streams deduplicated by uppercase 1-3 char tag.",
          "100% Resonance Terminology Scrub: Replaced all remaining user-facing Bounty and BTY copy across Pilot Dossier, Syndicate Citadel, Rift Conduit, NEXUS AI Knowledge, Achievement descriptions, and 2.5D combat Kill Feed / FCT callouts with Resonance (RES).",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 87,
      versionTag = "v1.0.87 // BUILD #87",
      releaseDate = "Nov 19, 2026",
      headline = "Multi-Device Live Online Sync, 5 Combat & Ranked Mode Fixes, Animated Minimap Flux Symbol, Chakram Disc & All Crate Buffs on Rift Frame",
      badgeLabel = "PREVIOUS BUILD",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Multi-Device Live Online Presence, Matchmaking & Synchronized PvP Combat (RiftModels, RiftRepository, RiftViewModel, RiftGameEngine, MainActivity, firestore.rules): Aligned /sector_pilots list queries and security rules on visibility == 'public', added @PropertyName annotations on is-prefixed LivePilotState booleans, upgraded cloudReadyFlow with a reactive FirebaseAuth.AuthStateListener, fast-path single-write sector_pilots heartbeats (220ms active / 1.2s lobby) with self-healing schema fallback, canonical Overwatch & Resonance Matchmaking sector keys, deterministic cross-device West/East team placement, velocity dead-reckoning + remote secondary ability replication, real-time /sector_combat_events PvP hit/kill sync, /sector_instances Flux Core / Rift Control / Stasis Breach objective host sync, and live CloudSyncHealth diagnostics in NEXUS and Helm Systems.",
          "Station 10-Hit Defense Nova & Unstable Rift 10s Convergence Alert (RiftGameEngine, RiftHudOverlay, RiftArenaView): Restored Orbital and Asteroid Stations so shooting a station only increments that individual station's 1..10 counter and fires its 16-bolt 360-degree Station Defense Nova strictly on the 10th hit with zero per-shot salvo or neighbor cascade fire; added warp audio, trauma, and a top-priority pulsing 10.0s UNSTABLE RIFT CONVERGENCE countdown banner whenever two Playfield Rifts merge.",
          "Stasis Breach 3:00 Capture Scoring & AI Pathing, Rift Control 15s Lock & Live Timer, and Deathmatch Alive Counters (RiftGameEngine, RiftHudOverlay): Added forward lane spawns outside Stasis Jail spheres and AI Stasis Jail ray avoidance so bots engage immediately, plus a 3:00 Stasis Breach timer tracking team and personal Stasis Captures (instant win on Total Stasis Lockdown of all 10 enemies); wired live frameTick recomposition and a 15-second capture lock into RiftControlTugOfWarHudBar; added live WEST X/N ALIVE | EAST Y/N ALIVE counters to Rift Skirmish and Syndicate Wars.",
          "Animated Minimap Flux Symbol, Chakram Bouncing Disc Buff & All Crate Buffs on Rift Frame (RiftHudOverlay, ShipSpecs, RiftSpriteBaker, RiftArenaView, HangarModal, CodexModal): Replaced the plain leading dot on the circular minimap Flux gauge with a continuously spinning 3D Swirling Plasma Toroid Flux symbol; added the 8-slice spiked pizza-colored CHAKRAM disc Supply Crate buff (buffTypeIndex = 15, 4 ricochets, 560 Flux cleave); unlocked every Supply Crate buff as an equippable Rift Frame Secondary within the 100-Point Parity system.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 86,
      versionTag = "v1.0.86 // BUILD #86",
      releaseDate = "Nov 19, 2026",
      headline = "Flux Core Minimap Yellow-Dot Clarity — Suppress HVT Yellow/Gold Minimap Rings During Flux Core",
      badgeLabel = "ARCHIVED RELEASE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Flux Core Minimap Yellow-Dot Clarity (RiftHudOverlay): Suppressed HVT yellow/gold minimap pulse rings on ships inside CircularRadarMinimap whenever engine.isFluxCoreRulesActive() is true so the Flux Core orb / carrier remains the sole yellow/gold indicator on the minimap, while preserving HVT minimap indicators intact across all non-Flux-Core modes.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 85,
      versionTag = "v1.0.85 // BUILD #85",
      releaseDate = "Nov 19, 2026",
      headline = "Canonical 3D Swirling Plasma Toroid Flux Icon Inside the Flux Core Orb, Carrier Containment Ring & 1:1 Star Forge Previews",
      badgeLabel = "FLUX CORE ICON",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Canonical Flux Icon Inside the Live Flux Core Orb & Carrier Containment Indicator (RiftArenaView): Replaced the plain circle core inside drawFreeFluxCoreOrb with the canonical 3D Swirling Plasma Toroid / Tri-Arc Vortex Coil Flux icon (RiftSpriteBaker.drawFluxPrismIcon) centered and rotating cleanly inside the Flux Core's cyan capture ring, golden containment collar, pulsing containment aura, and FLUX CORE callout, and added an orbiting canonical Flux Core orb on the Flux Core carrier ship's containment ring.",
          "1:1 Star Forge Playfield & Element Inspector Parity for Flux Core (NexusForgeModal): Updated both the 1:1 Star Forge playfield Flux Core specimen and the Element Reforge Inspector preview (ForgeElementTarget.FLUX_CORE_ORB) via drawFluxCoreOrbSpecimen to render the exact same canonical 3D Swirling Plasma Toroid Flux icon, capture ring, containment collar, and pulsing aura 1:1 with live playfield rendering.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 84,
      versionTag = "v1.0.84 // BUILD #84",
      releaseDate = "Nov 19, 2026",
      headline = "Clean Single-Action Exit From 1:1 Star Forge to NEXUS Hub & Center Shifting Multicolored Dyson Sun Emitting Holographic 'STAR FORGE' Graphic Letters",
      badgeLabel = "DYSON SUN & HUB",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Clean Single-Action Exit From 1:1 Star Forge Back to NEXUS Hub (NexusForgeModal, MainActivity): Wired the 1:1 STAR FORGE top-bar [< NEXUS HUB] exit control, 120Hz Test Flight HUD/bar exit controls, and system Back navigation to exit STAR FORGE straight back to the NEXUS Hub (ORBITAL_HUB) in a single action without dropping into an intermediate sub-tab view, while ensuring Back inside 1:1 STAR FORGE cleanly dismisses any open glass overlay or Test Flight session first and clears all overlay flags on exit.",
          "Center Shifting Multicolored Dyson Sun & Upward Holographic 'STAR FORGE' Graphic Letters (NexusForgeModal): Upgraded the Safe-Zone center (4000, 4000) 180px Dyson Sun centerpiece on the 1:1 STAR FORGE playfield with a continuously phase-shifting multicolored stellar photosphere, solar prominences, and 3D-occluded counter-rotating 5-stop metallic Dyson rings emitting upward volumetric projector rays, rising plasma motes, and custom beveled 3D holographic vector graphic letters spelling 'STAR FORGE', preserving 1-tap access to the Glass Dyson Creation Overlay without mutating live ranked state.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 83,
      versionTag = "v1.0.83 // BUILD #83",
      releaseDate = "Nov 19, 2026",
      headline = "1:1 Dyson Sun Star Forge & Supply Crate Buff Studio, Smooth Circular 2.5D Metallic Rifts & Nexus Station, Per-Ship Solar-Gold Resonance & Distinct Hangar Borders, 15s Resonance Matchmaking & Rift In, Plain-English Auth + Offline/Online Sync & Dynamic Aspect-Ratio Scaling",
      badgeLabel = "DYSON FORGE & RES",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Plain-English Auth Screen, Tagline #2 & Seamless Offline/Online Multi-Device Sync (AuthScreen, strings.xml, RiftRepository, RiftViewModel, MainActivity, NexusAiConsoleModal): Rewrote the Auth screen in welcoming plain English featuring Tagline #2 ('Master the Rifts. Build Your Resonance. Rule the Sector.'), 'NEXUS STATION • LIVE SAFE HARBOR', and a live ONLINE / OFFLINE connectivity badge powered by NetworkConnectivityMonitor; enabled instant offline startup and Drifter/cached-pilot entry without network hangs, and implemented local-monotonic-time presence tracking in RiftRepository + active-sector initialization in RiftViewModel so online players sync reliably across devices regardless of device clock skew.",
          "Full-Screen 1:1 Dyson Sun Star Forge & Clickable Playfield + 15 Supply Crate Buff Specimens (NexusForgeModal, RiftSpriteBaker, MainActivity): Routed STAR FORGE directly into the unscaled 1:1 Playfield Forge centered on a 180px Dyson Sun with rotating 5-stop metallic Dyson rings emitting 'STAR FORGE' that opens the Glass Dyson Creation Overlay on tap; staged every playfield object (Nexus Station, Rifts, Space Obstacles, Barriers, Ships, Weapons, Flux Core) plus all 15 Supply Crate buffs as individually clickable 1:1 specimens with live glass inspectors, while isolating [120HZ TEST FLIGHT] onto a dedicated sandbox engine so ranked live state is never mutated.",
          "Smooth Circular 2.5D Metallic-Collared Rifts & Unified Nexus Station Naming (RiftSpriteBaker, RiftArenaView, CodexModal, RiftNexusKnowledge): Re-engineered Gravity, Repulsor, Phase, and Unstable Rift rendering into smooth circular 2.5D spatial wells framed by high-definition 5-stop metallic collars, specular arcs, and concentric plasma depth lenses, and unified all Safe-Zone central station naming and Codex/AI references to Nexus Station.",
          "Per-Ship & Overall Solar-Gold Resonance, Distinct Hangar Borders, 'Rift In' & <=15s Resonance Matchmaking (LocalPilotPrefs, RiftGameEngine, RiftArenaView, HangarModal, NexusAiConsoleModal, RiftHudOverlay, MainActivity): Replaced playfield/HUD bounty telemetry with Solar-Gold Resonance backed by persisted per-ship Resonance (Hulls 1-10) earned from combat performance, Kills/Assists, and objective captures; removed legacy hull crown text in Hangar Deck in favor of per-ship Solar-Gold Resonance badges and visually distinct Best Ship (Solar-Gold Harmonic Crown double-bezel) vs Selected/Locked (Cyan NEXUS Conduit) borders; updated the Hub deployment CTA to 'Rift In'; and added Resonance-based team matchmaking capped at a hard 15.0s maximum queue (widening to mismatched opponents after 7.5s or cancelling cleanly with 'No other available teams' at 15.0s).",
          "Dynamic Multi-Resolution & Aspect-Ratio Scaling (MainActivity, AuthScreen, NexusAiConsoleModal, RiftHudOverlay): Upgraded DeviceAwareModalAutoScaler and responsive cockpit/Auth layouts to adapt cleanly across ultra-wide phones, standard handsets, foldables, and tablets while bypassing scaling for the 1:1 native-pixel Star Forge stage.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 82,
      versionTag = "v1.0.82 // BUILD #82",
      releaseDate = "Nov 19, 2026",
      headline = "NEXUS Hub 2-Line Module Cards, Codex Sub-Deck in Helm Systems, Enlarged Clickable Top Bar, Unified Syndicate Terminology & Active-Match-Safe How-To-Play Tutorial Routing",
      badgeLabel = "HUB & CODEX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Codex Sub-Deck in Helm Systems & Streamlined 2-Line Hub Module Cards (SettingsModal, NexusAiConsoleModal, MainActivity): Added a dedicated [CODEX] sub-deck tab inside HELM SYSTEMS rendering CodexModal and routed all Codex launches to HELM SYSTEMS; renamed the bottom-right Hub card to PILOT DOSSIER (opening straight into Pilot Dossier), renamed the middle-right card to two-line SYNDICATE / STRIKE WING, and removed the third secondaryDetail line across all 6 SciFiTabletModuleCard modules so each card showcases only its metallic emblem, bold title, and primary live telemetry.",
          "Unified Syndicate & Strike Wing Terminology (NexusAiConsoleModal): Purged all legacy group wording across NEXUS Hub cards, Syndicate Wars mode descriptions, and Syndicate server channel badges in favor of Syndicate and Strike Wing terminology.",
          "Enlarged Clickable NEXUS Top Bar & Safe [? HOW TO PLAY] Practice Rift Routing (NexusAiConsoleModal, MainActivity): Enlarged top-bar telemetry typography and wired clickable quick-navigation segments (Callsign -> Pilot Dossier, Resonance -> Rift Conduit, Rift Shards -> Rift Conduit, SYN -> Syndicate Citadel Syndicates, WING -> Syndicate Citadel Strike Wing, ONLINE -> Subspace Comms); routed [? HOW TO PLAY] directly into the 8-step in-arena Practice Rift tutorial with active-match suspension/restoration and explicit LEAVE MATCH warp-off confirmation so active matches are never falsely terminated.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 81,
      versionTag = "v1.0.81 // BUILD #81",
      releaseDate = "Nov 19, 2026",
      headline = "Instant SurfaceSyncGroup Startup & Landscape Window Sync, Off-Main-Thread Sprite Prewarming & Asynchronous SFX WAV Synthesis",
      badgeLabel = "STARTUP SYNC",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Zero-Stall SurfaceSyncGroup First-Frame Commit & Landscape Window Sync (MainActivity, AndroidManifest, themes.xml, colors.xml): Eliminated the 1,000ms SurfaceSyncGroup startup timeout (wmsSync-VRI[MainActivity] & VRI[MainActivity]) by configuring an immediate #060D1A window background, invoking enableEdgeToEdge() before super.onCreate, avoiding redundant mid-launch orientation/inset transactions, and committing lightweight initial Choreographer frames before mounting heavy cockpit surfaces.",
          "Off-Main-Thread Procedural Sprite & Emblem Prewarming (RiftSpriteBaker, MainActivity): Added thread-safe cache synchronization and prewarmStartupAssets(...) executed on Dispatchers.Default right after Frame #1 commits—pre-baking all ship hulls, spacetime-tear Rifts, DS9 Safe-Zone station, 16 224x224 Space Obstacle variants, and all 6 192x192 NEXUS Hub metallic module emblems off the UI thread.",
          "Asynchronous Procedural SFX WAV Synthesis & SoundPool Loading (RiftSoundSynthesizer): Offloaded all 12 procedural combat WAV file syntheses, cache writes, and SoundPool.load calls onto a dedicated background daemon executor with synchronized lifecycle release safety, while preserving immediate background/minimized audio silence.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 80,
      versionTag = "v1.0.80 // BUILD #80",
      releaseDate = "Nov 19, 2026",
      headline = "Spacetime-Tear Playfield & Unstable Rifts, Any-Rift Insta-Kill Convergence, Supply Pod Hazard Clearance, Station Counter-Attack Attribution, Disruptor Needler & Full Zero-Flash Purge",
      badgeLabel = "SPACETIME RIFTS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Cohesive Spacetime-Tear Rifts & Zero Solid-White Hit Sprites (RiftSpriteBaker, CodexModal): Upgraded all Playfield Rifts and Unstable Merged Rifts into volatile spacetime tears featuring dark abyssal storm interiors, multi-layered plasma storm turbulence matching the outer storm boundary, jagged angular fracture rims, branching rim lightning arcs, calm Unstable Rift spin speed, and re-baked riftAnomalyIconBitmaps—while removing flashShipBitmaps, customShip9FlashBitmap, and bakeSolidWhiteFlashBitmap so ships never flash solid white.",
          "Any-Rift Convergence Into 10.0s Insta-Kill Unstable Rift + Resonance Loss (RiftGameEngine, ShipSpecs, CodexModal): Enabled ANY two overlapping active Playfield Rifts (including Paired Phase Rifts) to fuse into a calm-spinning 10.0s Unstable Rift broadcasting 'UNSTABLE RIFT CONVERGENCE // RETURN TO SAFE ZONE'; at 0.0s detonation, all ships outside the Safe Zone are insta-killed and lose -25 Live Resonance (floored at 0).",
          "Supply Pod Hazard Clearance & Station Counter-Attack Trigger Credit/Penalty (RiftGameEngine): Guaranteed Supply Crates never spawn overlapping obstacles, placed Stasis Barriers, or active Playfield Rifts; tracked triggeredByShipId on all station retaliatory, cascade, and overload defense bolts—awarding 10% of normal kill Bounty & Live Resonance when a station counter-attack you triggered eliminates an enemy, and applying a Bounty & Live Resonance penalty if you die to a station attack triggered by your own fire.",
          "Disruptor Needler Naming & Unstable Rift Codex Sync (ShipSpecs, CodexModal): Standardized Disruptor's primary weapon title to 'Needler' across ship specs and custom Frame hardpoints, and synchronized all Unstable Rift codex copy with zero legacy blast terminology.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 79,
      versionTag = "v1.0.79 // BUILD #79",
      releaseDate = "Nov 19, 2026",
      headline = "In-Arena First-Time Sworn & Drifter Practice Rift Tutorial With Manual Skip/Next, Jumping Golden Rift Outline Highlighter & Stationary Top-Left Add Bot",
      badgeLabel = "PRACTICE BRIEFING",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Direct-to-Practice-Rift Entry for Every [RFT] Drifter & First-Time Sworn Pilot (MainActivity, LocalPilotPrefs, RiftGameEngine): Bypassed NEXUS on entry for every [RFT] Drifter session and first-time Sworn Pilot commission, zoning directly into a zero-bot, zero-remote solo Practice Rift with zero career/Resonance/Bounty/Directive mutations and zero Safe-Zone eviction or Anti-AFK Flux drain.",
          "Manual-Only 8-Step In-Arena Practice Rift Briefing (RiftGameEngine, RiftHudOverlay): Retired the legacy practice_flight_checklist strip and added a crisp #060D1A Sci-Fi Tablet tutorial panel featuring strictly manual [SKIP] and [NEXT] controls walking through Left Stick Drift & Boost, Right Stick & Shared Flux Ring, Supply Pod Buff Crates, Destructible Obstacles & Stations, Active Playfield Rifts, Center Safe-Zone Harbor, Free Flight Practice, and AI Combat Sparring / NEXUS Exit.",
          "Jumping Golden Rift-Styled Target Outline & Offscreen Directional Pointer (RiftArenaView, RiftHudOverlay): Added a rotating multi-arc Golden Rift outline (#FFD700 / #FACC15) with harmonic lock-in pulse and corner chevrons that jumps cleanly across Left Stick, Right Stick + Shared Flux Ring, nearest Supply Pod, nearest Obstacle, nearest Playfield Rift, Safe-Zone Harbor, and the top-left [+ ADD BOT] button—paired with a golden cockpit edge pointer whenever a world target is offscreen.",
          "Stationary Non-Jumping Top-Left [+ ADD BOT] Spawner (RiftHudOverlay, RiftGameEngine): Added a fixed top-left [+ ADD BOT] button inside Practice Rift that deploys live sparring AI bots on demand without mutating career stats or shifting layout coordinates.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 78,
      versionTag = "v1.0.78 // BUILD #78",
      releaseDate = "Nov 19, 2026",
      headline = "3 New & Stacked Buff Crates (Tractor Beam, Proximity-Lock Infinite Missile, Continuous Lance Beam), Mode-Specific AI Bot Brains, Deathmatch-Only Spectating & 1v1 Escalation With 10s Ready-Up",
      badgeLabel = "BUFFS & 1V1 DUEL",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Smooth Beveled Buff Pods & Stacked Crate Scaling (RiftSpriteBaker, RiftArenaView, RiftGameEngine, ShipSpecs): Smoothed Supply Pod housings and buff badges with rounded bevels, calm radial powerup glows, and non-spiky iconography; stacking N Barrier crates deploys N distinct wall segments, N Nova crates unleash N staggered 360-degree Nova waves, and additional Lance stacks scale beam width and range.",
          "3 New Special Buff Crates (RiftGameEngine, RiftArenaView, RiftSpriteBaker, ShipSpecs): Added Toggleable Tractor Beam (gravimetric laser web slowing and pulling a caught hull toward your ship while draining Flux; tap again to shut off and clear), Proximity-Lock Infinite Missile (infinite duration and bounces with a visible influence radius that locks onto entering hulls and dynamically transfers lock when another ship enters), and Toggleable Continuous Lance Beam (drains Flux, stops on first ship or obstacle hit without penetrating, ticks damage every 0.5s, scales wider/longer with stacks, and clears on toggle off).",
          "Mode-Specific AI Bot Brains & Deathmatch-Only Spectating (RiftGameEngine): Implemented dedicated tactical AI brains for Sector Convergence (HVT and crate hunting with safe positioning), Flux Core (loose-core sprints, carrier intercepts, and carrier kiting/crate runs avoiding Safe Zone), Stasis Breach (imprisoned bots firing on the brig core to break out while free bots hunt/defend), Rift Control (pushing Alpha/Omega capture zones and contesting enemies), and Rift Skirmish / Syndicate Wars (squad coordination, low-Flux caution, and focus-fire), while restricting teammate spectating strictly to round-based Deathmatch.",
          "1v1 Deathmatch Escalation & 10-Second Between-Round Ready-Up (RiftGameEngine, RiftArenaView, RiftSoundSynthesizer, RiftHudOverlay): Narrowing a Deathmatch round to 1v1 triggers an unobtrusive Rift convergence alert, smoothly cross-blends the playfield into the bioluminescent abyssal-garden state, and slews music tempo up to 180 BPM; enforced a 10.0s Ready-Up countdown between rounds that smoothly restores visuals, tempo, and round staging.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 76,
      versionTag = "v1.0.76 // BUILD #76",
      releaseDate = "Nov 18, 2026",
      headline = "Live Online Player Visibility, Ship-Style Directional Obstacle Hit Ripples + Retaliatory & Cascading Station Counter-Attacks, and Vertical Animated Instrument Hub Cards",
      badgeLabel = "STATION SALVOS & HUB",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Live Online Player Visibility & Instant Match Heartbeat Sync (MainActivity): Unified sectorPilotsState and allOnlineHumansState into a deduplicated live pilot stream fed into RiftGameEngine.updateRemotePilots across active matches and Hub Overwatch, paired with immediate syncNativeLiveState heartbeats upon Ranked deployment, Custom Rift join/create, NEXUS_LOBBY presence, and match exit.",
          "Retaliatory & Cascading Station Defense Counter-Attacks (RiftGameEngine): Added lastHitAngle and lastAttackerShipId on WallRect plus triggerStationAttackResponse(...) — firing a targeted 5-bolt retaliatory NOVA_BOLT defense salvo (-0.12..+0.12 rad spread, speedMult/damageMult scaled) on primary bullet, bomb/explosion AoE, Seeker Torpedo, and Swarm Drone impacts, chaining up to 2 neighboring stations within 1,400px for 3-bolt cascading defense bursts, and unleashing the 16-bolt 360° Overload Defense Nova every 10 hits.",
          "Ship-Style Directional Impact Ripples on Obstacles (RiftArenaView): Removed obstacleHitFlashPaint white-washing completely in drawSpaceObstacle3D and replaced it with expanding directional impact ripple arcs and radial armor sparks centered on the impact rim at lastHitAngle.",
          "Vertical Animated Instrument Readout Hub Cards (NexusAiConsoleModal): Restyled SciFiTabletModuleCard into a vertical stack featuring a top ~50% slow-moving animated instrument Canvas (16s orbital sweep arc, calibrated 24-tick ring, and subtle reticle pulse) framing the inset metallic RiftSpriteBaker emblem above full-width unclipped 2–3 word bold titles, status pills, and live pilot telemetry.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 75,
      versionTag = "v1.0.75 // BUILD #75",
      releaseDate = "Nov 18, 2026",
      headline = "RiftSpriteBaker Static Initialization Order Fix (AuthScreen & Startup Crash Resolution)",
      badgeLabel = "BAKER INIT FIX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Resolved a startup ExceptionInInitializerError in AuthSafeHarborRadarShowcase caused by Kotlin top-to-bottom object <clinit> ordering in RiftSpriteBaker, where buildRiftAnomalyIconMap() invoked draw3dPlayfieldRiftColors() before sharedRiftFillPaint, sharedRiftStrokePaint, sharedRiftRibbonPath, sharedRiftSpinePath, and sharedRiftArcRect were initialized.",
          "Hoisted all reusable Paint, Path, RectF, and sprite cache instances to the top of RiftSpriteBaker ahead of init {}, unified deterministic Bitmap baking inside init {}, and skipped redundant full-sprite re-bakes in RiftVisualForgeState when all recipes are already at factory default.",
          "Hardened RiftSoundSynthesizer to automatically release superseded synthesizer instances and pace non-blocking AudioTrack sinks, verified across ExampleRobolectricTest and the full 14-test RiftAuditConsistencyTest suite.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 74,
      versionTag = "v1.0.74 // BUILD #74",
      releaseDate = "Nov 18, 2026",
      headline = "Inner Sub-Modal #060D1A Sci-Fi Tablet Restyle, Enlarged Readable Typography (9.5sp–14sp) & Unified Custom Resonance/Shard/Flux Iconography Across Hangar, Conduit, Citadel, Dossier & Helm Systems",
      badgeLabel = "TABLET MODALS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Unified all inner sub-modals (HangarModal, RiftShardsStoreModal, SyndicatesModal + ArmadaFleetModal, DossierModal, and SettingsModal) into the #060D1A / #081224 Sci-Fi Command Tablet shell with 1.dp #38BDF8 / #00F5D4 / #FACC15 borders, retiring legacy brown #1A1405 header/vault pills and semi-transparent #99111C2D containers.",
          "Enlarged sub-modal typography from tiny 7.sp–8.8.sp micro-labels up to crisp, high-contrast 9.5.sp–14.sp hierarchy across HANGAR DECK ship cards & 100-Pt Rift Frame builder, RIFT CONDUIT Daily Directives & Cosmetic cards, SYNDICATE CITADEL (36.dp–44.dp forged Crests & 1–5 Strike Wing rows), PILOT DOSSIER Hall of Fame & Executioner telemetry, and HELM SYSTEMS audio/display/gamepad presets.",
          "Standardized custom ResonanceCrestIcon, RiftShardGemIcon, and FluxEmblem readouts across all 5 sub-modals — eliminating plain RES badges, decorative unicode stars/arrows, and duplicate diamond glyphs beside prismatic Rift Shard gems while preserving 100% of Composable signatures and testTags.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 73,
      versionTag = "v1.0.73 // BUILD #73",
      releaseDate = "Nov 18, 2026",
      headline = "Live Playfield Visual Overhaul: 224x224 5-Stop Metallic & Basalt Obstacles in RiftArenaView, App-Icon Ribbon Playfield Rifts, Contained 3D Supply Pods & Multi-Plane Mode-Tinted Deep-Space Parallax",
      badgeLabel = "PLAYFIELD 3D",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Replaced raw rectangular box obstacles in RiftArenaView.drawSpaceObstacle3D with crisp 224x224 5-stop metallic & basalt sprites (RiftSpriteBaker.getSpaceObstacleBitmap across 4 seed variants) for Concentric Twin-Ring Orbital Stations, Craggy Basalt Asteroid Hangar Outposts, Rift-Veined Basalt Asteroids, and Sheared Starship Hull Debris — complete with 2.5D camera-offset drop shadows, specular hit-flash pulses, dynamic point-light rim arcs, circular Flux integrity rings, and 10-segment Station Defense Nova gauges.",
          "Upgraded draw3dPlayfieldRiftColors to the official NEXUS App-Icon Ribbon Vortex aesthetic: 5 wide curved spiral plasma ribbons separated by #02040A event-horizon void lanes inside a beveled 16-tick metallic containment collar, synced 1:1 across the live arena, Hub Overwatch, Codex, and STAR FORGE.",
          "Replaced oversized fuzzy green Supply Crate glow blobs with rotating 3D hexagonal Gunmetal/Emerald Containment Supply Pods (supplyPodFrameBitmap wired 1:1 into STAR FORGE), upgraded barrier endcap pylons to 5-stop beveled hexagonal emitters, and added mode-tinted volumetric nebulae + distant Orbital Ring Megastructure & 28 Deep-Parallax Micro-Asteroid planes in RiftArenaView.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 72,
      versionTag = "v1.0.72 // BUILD #72",
      releaseDate = "Nov 18, 2026",
      headline = "Gameplay-Honest Sci-Fi Tablet AuthScreen, Codex Field Manual & #nexus-ai Ground-Truth Sync (5x DS9 Station, 440px Gravity Rift Implosion & Pinch-to-Zoom Overwatch) + Play Console privacy.html Sync",
      badgeLabel = "TABLET AUTH & CODEX",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Rebuilt AuthScreen in the unified #060D1A Sci-Fi Command Tablet aesthetic (retiring the legacy NexusSpaceGlView 3D splash view in favor of a live circular Safe-Harbor radar schematic showcasing real 128x128 ship sprites + the 5x DS9 Safe-Zone Station sprite, animated 3-Tier Winged Vortex Crest, enlarged typography, and zero emojis).",
          "Synchronized ShipSpecs (RIFT_ANOMALIES_CODEX), CodexModal, RiftNexusKnowledge, and NexusAiViewModel (#nexus-ai) with exact current physics & Hub architecture: 5x (180px) DS9 Safe-Zone Station with Ops Holo-Ring in STAR FORGE, 440px Gravity Rift swept weapon growth (0.92x disc, +18px/+40px/+14px) + >= 260px 950/s Asteroid/Station Tidal Implosion + 360° Overload Nova, and the 6-card NEXUS Tablet Hub with 1.0x..6.0x Pinch-to-Zoom Highest-Resonance Overwatch.",
          "Updated privacy.html to reflect NEXUS (Threshold Dynamics Studio, LLC), Play Console package com.aistudio.riftarena.vxpqzm, Google Sworn Pilot cloud sync vs. strictly local-only [RFT] Drifter sessions, and UGC reporting/blocking controls.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 71,
      versionTag = "v1.0.71 // BUILD #71",
      releaseDate = "Nov 18, 2026",
      headline = "6 Large NEXUS-Station Metallic Hub Module Graphics, Bold 2–3 Word Card Titles + Live Telemetry, Enlarged Hub Typography, Clean 1.0x Overwatch Labels & Firestore liveResonance Sync",
      badgeLabel = "METALLIC CARDS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Upgraded all 6 NEXUS Sci-Fi Tablet cards with large 192x192 5-stop metallic NEXUS-station-styled graphics (bakeNexusHubModuleEmblem in RiftSpriteBaker), bold 2–3 word titles (SHIPS & BUILDS, RANKS & QUESTS, SKINS & AUDIO, CHAT & NEXUS AI, CLANS & SQUADS, STATS & CODEX), enlarged typography across the Top Bar / Cards / Overwatch pills, and live per-card pilot telemetry.",
          "Decluttered 1.0x Hub Overwatch by hiding world text/nametags below 1.55x zoom (fading them in smoothly as you pinch-zoom closer), and whitelisted liveResonance, RIFT_CONTROL, NEXUS_LOBBY, and CUSTOM_* across RiftRepository and firestore.rules.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 70,
      versionTag = "v1.0.70 // BUILD #70",
      releaseDate = "Nov 18, 2026",
      headline = "Strict Minimized/Background Audio & Render Silence + Interactive Pinch-to-Zoom & Pan Round Overwatch Aperture",
      badgeLabel = "AUDIO & ZOOM",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Added strict Activity & window lifecycle audio/render suspension (MainActivity onResume/onPause/onStop + Compose LifecycleEventObserver + RiftSoundSynthesizer.setAppForeground + RiftArenaView.onWindowVisibilityChanged) so AudioTrack procedural battle music and SoundPool SFX pause, flush, and stay 100% silent whenever the app is minimized, backgrounded, or screen-locked, resuming cleanly on return.",
          "Added smooth 2-finger pinch-to-zoom (1.0x .. 6.0x anchored to pinch centroid), 1-finger drag panning (clamped within arenaRadius), circular canvas clipping, and double-tap / [1.0x] reset to the NEXUS Hub's Round Overwatch Aperture, plus quieted background FLUX_CORE bot pickup toasts during unjoined Hub Overwatch.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 69,
      versionTag = "v1.0.69 // BUILD #69",
      releaseDate = "Nov 17, 2026",
      headline = "Round Rippling Dynamic-Lit Digitization Into Full-Playfield Highest-Resonance Live Overwatch (RIFT # + Favorite Quick Zone-In) & 5x DS9 Metallic Safe-Zone Station in STAR FORGE",
      badgeLabel = "HUB OVERWATCH",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Upgraded the Safe-Zone center (SECTOR CONVERGENCE & FLUX CORE) to a 5x ship-scale (180px world radius) Deep Space Nine (DS9) metallic station sprite built with 5-stop ship armor shading, 6 curved docking pylons, inner promenade windows, and a shrunk revolving cyan/gold holographic ring around Ops, wired live into STAR FORGE.",
          "Replaced the static ORBITAL_HUB 3D station scene with a Round Rippling Dynamic-Lit Digitized Aperture looking straight down at full-playfield scale into a live active match (RiftArenaView Orbital Overwatch), auto-selecting the pilot's [FAV] Rift or the active game with the Highest Combined Pilot Resonance (Game Type • RIFT #XX • Combined RES), with < / > instance switching and 1-tap [QUICK ZONE IN].",
          "Added liveResonance telemetry to LivePilotState cloud heartbeats and persistent favorite_overwatch_rift_key storage in LocalPilotPrefs, while pausing Hub Overwatch simulation and rendering cleanly whenever sub-modals are open or the pilot deploys into combat.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 68,
      versionTag = "v1.0.68 // BUILD #68",
      releaseDate = "Nov 17, 2026",
      headline = "Sci-Fi Tablet Terminal Digitizing Inward Into Abyssal-Garden 3D Safe-Zone Station Holding Back Outer Storm Space + Persistent Gravity Rift Mass Fix",
      badgeLabel = "TABLET SHELL",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Rebuilt the NEXUS opening screen as a unified #060D1A Sci-Fi Command Tablet whose center viewport digitizes inward (dissolving holographic grid cells, voxel matrix tiles, and stepped depth telemetry) directly into the 3D Safe-Zone Sanctuary.",
          "Replaced the tie-dye center vortex in NexusSpaceGlView (GLES30 VSYNC) with an abyssal-garden 3D Safe-Zone Sanctuary: calm volumetric #020814 abyssal space with angled light shafts and caustic shimmer inside, anchored by the 3D Multi-Ring NEXUS Orbital Station projecting 8 golden-cyan 3D stabilizer beams + 8 outward-bracing emitter chevrons to hold a 3D Containment Shield Ring open against dark encroaching outer storm clouds, with real 128x128 Playfield ships patrolling and an unobstructed lower-center [ PLAY // ENTER THE RIFT ] trigger.",
          "Fixed the frameTick calibration sync bug in MainActivity.kt and RiftCalibrationState.kt that was resetting grown Gravity Rifts and Unstable Rifts back to 180px every 0.35s.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 67,
      versionTag = "v1.0.67 // BUILD #67",
      releaseDate = "Nov 17, 2026",
      headline = "Google Play Console Release Version Sync (versionCode 67 / v1.0.67)",
      badgeLabel = "PLAY CONSOLE SYNC",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Incremented Android release versionCode to 67 (v1.0.67) in 1:1 sync with CURRENT_RIFT_BUILD_VERSION for Google Play Console publishing while preserving com.aistudio.riftarena.vxpqzm and all BUILD #66 Breached-Terminal NEXUS, 3-Tier Winged Vortex Crest, Safe-Harbor 3D Station, and Gravity Rift systems intact.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 66,
      versionTag = "v1.0.66 // BUILD #66",
      releaseDate = "Nov 17, 2026",
      headline = "Breached-Terminal NEXUS Hub + Giant Center PLAY Rift, 3-Tier Winged Vortex Crest, [? HOW TO PLAY] Schematic, Safe-Harbor 3D Station, Seamless Storm Wall & Gravity Rift Implosion",
      badgeLabel = "BREACHED NEXUS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Rebuilt the NEXUS main screen as a full-screen #060D1A Tactical Cockpit Terminal physically punched open at center (~52% width) by a colossal VSYNC-smooth GLES30 Rift Singularity with real 128x128 Playfield ships banking into the breach, bold PLAY // ENTER THE RIFT callout, and plain-English Left/Right Tactical Terminal Columns.",
          "Added the official 3-Tier Gunmetal & Solar-Gold Winged Vortex Crest across ic_launcher_foreground.xml (108dp vector adaptive icon inside the 66dp safe zone) and live-spinning NexusMergedBrandEmblem, paired with crisp ResonanceCrestIcon and RiftShardGemIcon header readouts.",
          "Added the zero-cartoon 3-Panel Animated Vector [? HOW TO PLAY] Cockpit Schematic (1. LEFT STICK: DRIFT & BOOST, 2. RIGHT STICK: SHARED FLUX, 3. RIFTS & SAFE HARBOR in <= 6 words per caption, auto-shown once for first-time pilots) plus a dismissible live 3-step Flight Checklist inside PRACTICE RIFT.",
          "Reforged the Safe Zone (active strictly in SECTOR CONVERGENCE & FLUX CORE) into a calm sanctuary anchored by the multi-ring 3D NEXUS Orbital Station projecting 8 golden-cyan stabilizer beams to brace the outer shield rim against inward-pressing volatile Rift tendrils, and eliminated the West ±π seam in STORM_BOUNDARY_AGSL using seamless 2D world-space direction vectors.",
          "Upgraded Gravity Rifts to absorb weapons across 0.92x visible physicalRadius via swept segment checks (+18px bullet, +40px bomb/torpedo, +14px drone/phantom up to 440px with violet accretion pulses & crackling rim lightning), and enabled swollen (>= 260px) Gravity Rifts to drag Asteroids, Orbital/Asteroid Stations, Debris, and Stasis Barriers straight into the core with zero minStop brake—dealing 950/s tidal crush damage on circular integrity rings until implosion (+ Supply Crate, 20s respawn, and 360° overload Station Defense Nova).",
          "Standardized explicit precision highp float and precision highp int qualifiers across all OpenGL ES 3.0 vertex/fragment shaders and even-aligned 0.62x linear fboPlasma dimensions for 100% mobile GPU link reliability.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 65,
      versionTag = "v1.0.65 // BUILD #65",
      releaseDate = "Nov 17, 2026",
      headline = "Choreographer Hardware VSYNC & Paused Background Arena, 3D Station Holographic Text Ring, Inward-Sucking Feathered Rift Throats, Minimal Top Bar & Ephemeral Solo PRACTICE RIFT",
      badgeLabel = "VSYNC & PRACTICE",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Replaced manual render-thread sleep timing in NexusSpaceGlView with Choreographer hardware VSYNC pacing (eglSwapInterval(1) + EMA dt smoothing), split-res 0.62x linear plasma FBO upsampled with full 1.0x crisp starlight/station/ships, projection-dirty Compose gating, and 100% paused background RiftArenaView while NEXUS is open.",
          "Added a 3D Station-Projected Revolving Cylindrical Holographic Text Ring (\"NEXUS // SUBSPACE COMMS & AI • [N] ONLINE\") rendered on a 64-segment 3D cylinder with 2-pass GL_CULL_FACE hardware depth occlusion passing physically in front of and behind the command spire, leaving the center station uncovered by 2D text.",
          "Reforged all 7 surrounding Rifts into inward-sucking gravitational vortex throats that pull surrounding Ring-Space plasma spirals into feathered 0.42..0.88 polar FBM event horizons dissolving into pure #000000 button-text cores with zero sharp circular sticker edges.",
          "Streamlined the NEXUS top horizon bar (SYN / WING / ONLINE telemetry on the left; PRACTICE RIFT > on the right) and introduced the on-demand ephemeral solo PRACTICE RIFT flight sandbox (0 AI bots, 0 remote players, 0 career/Resonance/Bounty/Directive stat mutations, disabled Anti-AFK drain, 1-tap 1-10 HUD hull hot-swap with Flux refill, and instant teardown upon returning to NEXUS).",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 64,
      versionTag = "v1.0.64 // BUILD #64",
      releaseDate = "Nov 17, 2026",
      headline = "Haze-Free High-Contrast 3D NEXUS Station, Full-Screen Ring-Space Rift Tapestry with Subtle Starlight & Zero Rift Bobbing",
      badgeLabel = "RING SPACE 3D",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Removed all gamma washout, quarter-res bloom fog, and UI gradient veils over the central 3D NEXUS Orbital Space Station and live Playfield ship traffic, upgrading to half-res high-threshold (>1.05) HDR bloom and crisp Blinn-Phong metallic contrast.",
          "Extended swirling logarithmic Rift spiral arms and domain-warped Ring-Space FBM plasma currents edge-to-edge across 100% of the background so all 7 Rifts interweave across the heart of the NEXUS with subtle multi-depth starlight shining through.",
          "Eliminated vertical Rift bobbing and autonomous camera wobble so all 7 round 3D Rifts and the central 3D Station hold rock-steady coordinates while preserving 1-finger 3D look-around parallax.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 63,
      versionTag = "v1.0.63 // BUILD #63",
      releaseDate = "Nov 17, 2026",
      headline = "3D Jita-Style Central NEXUS Space Station + Live Real-Ship Traffic, Deep #010308 Dark Space, 7 Round Outward-Bleeding 3D Rifts, Merged NEXUS Brand Emblem, Custom Resonance & Shard Icons & Cloud Identity Sync",
      badgeLabel = "3D STATION & ICONS",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Upgraded NexusSpaceGlView (OpenGL ES 3.0 + hardware depth buffer) to deep #010308 Abyssal Dark Space anchored by a central 3D rotating Jita-style multi-ring NEXUS Orbital Space Station (SUBSPACE COMMS & #nexus-ai) and live 3D-projected real Playfield ship traffic (max(5, onlineHumanPilots.size)) banking along undocking/docking corridors and warping through surrounding Rifts.",
          "Reforged the 7 surrounding module portals (CONVERGENCE GATE through HELM SYSTEMS) into round (~1:1) Playfield-spirit 3D Singularities that bleed logarithmic swirling plasma arms outward into dark space around pure #000000 event-horizon button-text cores with >85% reduced pulse.",
          "Unified the Tri-Concept NEXUS Brand Emblem (Winged-N + 3D Ring-Space Gyro + Swirling Singularity) across AuthScreen, NEXUS, HUD, and Changelog; added the custom Solar-Gold & Cyan Harmonic Winged Tuning Crest Resonance icon and single jewel-grade 3D Faceted Prismatic Gem Rift Shard icon (eliminating plain RES and duplicate ❖ text); enforced Always-NEXUS boot; and fixed Sworn Pilot Firestore callsign/tag sync so returning Google pilots never see a false callsign modal or [RFT]/[GUEST] tags.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 62,
      versionTag = "v1.0.62 // BUILD #62",
      releaseDate = "Nov 17, 2026",
      headline = "Native OpenGL ES 3.0 3D Volumetric NEXUS Space, Multi-Pass HDR Bloom & 8 Crackling Spacetime Rift Tears with Pure #000000 Cores",
      badgeLabel = "GLES30 PIPELINE",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Built NexusSpaceGlView on native OpenGL ES 3.0 (TextureView + EGL14 + GLES30) rendering raymarched 3D FBM volumetric NEXUS space, 260 3D parallax GL_POINTS space motes, half-resolution bright-pass HDR Gaussian bloom, and ACES filmic tone-mapping.",
          "Removed all 2D circles, obstacle sprites, and mechanical Hub station graphics in favor of 8 crackling jagged 3D Spacetime Rift Tears ripped directly into volumetric space (central primary multicolored NEXUS Tear + 7 surrounding module Tears) with gravitational ray-pinch lensing and branching electric lightning.",
          "Enforced strict pure #000000 void interiors (alpha-masked against both 3D space motes and HDR bloom) holding crisp diegetic button text projected 1:1 in 3D perspective, with 1-finger 3D look-around sway, 3D camera dive transitions, and matching OpenGL ES 3.0 Splash & Rift Tear brand emblem on AuthScreen.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 61,
      versionTag = "v1.0.61 // BUILD #61",
      releaseDate = "Nov 16, 2026",
      headline = "GPU AGSL Rift-Cloud Storm Boundary & Proximity Lightning, Wall-less 3D Nexus Safe-Zone Rift, Unstable Rift & Swarm Shaders + Regression Suite",
      badgeLabel = "AGSL STORM & SAFE RIFT",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Upgraded the outer circular arenaRadius perimeter with a native GPU AGSL RuntimeShader (and multi-octave procedural fallback) billowing 3D Rift Storm Cloud Wall that bleeds mist inward and strikes live branching plasma lightning arcs onto any ship within 220px.",
          "Rebuilt the central Safe Zone (active only in SECTOR CONVERGENCE and FLUX CORE) as a wall-less circular 3D Dimensional Rift Aperture looking down into the glowing rotating Nexus Hub Station with crisp zoom-compensated world overhead banners.",
          "Added multicolored 3D Unstable Rift convergence rendering + live countdown ring, 5-drone zig-zagging Swarm fuselage shaders, circular Asteroid Flux integrity rings, 10-segment Station Nova charge arcs, BARRIER xN stack callouts, #nexus-ai telemetry sync, and full Stage 5 regression unit tests.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 60,
      versionTag = "v1.0.60 // BUILD #60",
      releaseDate = "Nov 16, 2026",
      headline = "Wall-less Circular Safe-Zone Physics, Unstable Rift 10.0s Doomsday Merge, 5-Drone Swarm, Destructible Asteroids, 10-Hit Station Novas & Stacked Anti-Bleed Barriers",
      badgeLabel = "COMBAT & RIFTS",
      accentColorHex = "#FACC15",
      highlights =
        listOf(
          "Removed Safe-Zone box walls in favor of a wall-less circular Safe-Zone Rift active strictly in SECTOR CONVERGENCE and FLUX CORE (with Open-Space Anti-AFK Flux drain restricted to those two modes), and tied Seeker/Missile/Bomb/Swarm speeds and turn rates directly to Custom Game speedMult.",
          "Added live overlapping Rift fusion into a 10.0s Unstable Rift that detonates a 75% Max Flux Doomsday blast shattering nearby asteroids, Max-Size 420px Gravity Rift obstacle/barrier pull, Repulsor inner-core supersonic slingshot, and fast predictive Seeker lead-homing.",
          "Added the 5-Drone zig-zagging SWARM Special Buff (0 Flux), 2,400-Flux destructible Crystal Asteroids (dropping a Supply Crate + 20s respawn), 10-Hit Orbital/Asteroid Station 360° 16-bolt Defense Novas, N× Stasis Barrier stacking, and exact swept segment raycasting fixing point-blank barrier bleed.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 59,
      versionTag = "v1.0.59 // BUILD #59",
      releaseDate = "Nov 16, 2026",
      headline = "STAR FORGE Full-Screen 1:1 Playfield Studio, 95% Glass Tap-to-Edit AGSL Inspector & Independent Spectator HUD Wiring",
      badgeLabel = "STAR FORGE 1:1",
      accentColorHex = "#C084FC",
      highlights =
        listOf(
          "Rebuilt STAR FORGE's Playfield Studio into an edge-to-edge 1:1 Frozen Playfield Showcase with Scenic Camera Bookmarks, true world-scale 3D AGSL/FBM Safe Zone Nexus Aperture, Playfield Rift Storm Wall, Eclipse Stasis, obstacles, Rifts, ordnance, and live 120Hz Test Flight.",
          "Added a 95% Obsidian-Glass Tap-to-Edit Element Reforge Inspector across all 36 World & HUD targets with GPU AGSL/FBM shader turbulence, rim-light depth, detail density, palette swatches, and bound engine physics sliders.",
          "Separated HUD_SPECTATOR_BOX onto its own persisted spectatorBoxOffset independent of toastContainerOffset and wired forged VisualElementRecipes live across Top Bar, Spectator Switcher, Kill Feed, Buff Strip, Tactical Alert Banner, Retro-Brake, and Multi-Shot HUD controls.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 58,
      versionTag = "v1.0.58 // BUILD #58",
      releaseDate = "Nov 16, 2026",
      headline = "NEXUS Ring-Space 3D Shader Overhaul, Central Nexus Hub Station & 7 Living 3D Rifts",
      badgeLabel = "RING SPACE 3D",
      accentColorHex = "#00F5D4",
      highlights =
        listOf(
          "Rebranded outer game identity to NEXUS (developed by Threshold Dynamics Studio, LLC) with a 3D Singularity-Wing emblem while keeping all in-world Rifts, Rift Control, Rift Shards (❖), and Rift Frame systems intact.",
          "Rebuilt NEXUS CORE with a GPU AGSL RuntimeShader 3D Ring-Space containment sphere (with FBM fallback on API 24-32), a rotating 3D NEXUS HUB Orbital Station at center, and 7 frameless swirling 3D Rifts with zero rectangular node boxes or wireframe lines.",
          "Streamlined match staging in CONVERGENCE GATE so every Ranked Mode and 6-character Custom Rift transitions cleanly into HANGAR DECK hull selection before entering the Rift.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 57,
      versionTag = "v1.0.57 // BUILD #57",
      releaseDate = "Nov 15, 2026",
      headline = "Cloud SUBSPACE COMMS Hub, Resonance Conduit & 95% Glass Terminals",
      badgeLabel = "SUBSPACE COMMS",
      accentColorHex = "#38BDF8",
      highlights =
        listOf(
          "Launched live Firestore-synced SUBSPACE COMMS with #announcements ([DEV // ARCHITECT] badge), #bug-reports cloud telemetry, #shipwright-meta clickable Rift Frame cards, #strike-lfg room/wing invites, and Live Online Pilot Roster.",
          "Added RIFT CONDUIT Live & Peak Resonance progression (100-500 Starting Bounty scaling), 3 Daily ❖ Directives, and all 10 hulls unlocked from 0 Resonance.",
          "Added 6-character Private & Public Custom Rift Gate room codes, MegaFat Bullets custom sandbox rule, and cloud-synced Syndicate Crests and verified Sworn Pilot Strike Wing lookup.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 56,
      versionTag = "v1.0.56 // BUILD #56",
      releaseDate = "Nov 15, 2026",
      headline = "STAR FORGE Studio, 10-Ship 100-Pt Parity & 3D Playfield Rifts",
      badgeLabel = "STAR FORGE",
      accentColorHex = "#A855F7",
      highlights =
        listOf(
          "Launched STAR FORGE across Ship & Cosmetic Turntable, Track A-C Soundtrack & SFX Lab (60-180 BPM), Custom Buff Forge, Syndicate Crest Forge, and Interactive Playfield & HUD Studio.",
          "Added 10th Ship parity (Eclipse 6.0s Stasis & Disruptor Cloak/EMP rebalance), 8,000 Flux Stasis Breach Jail Cores, and Graphical Dual-Rift Tug-of-War HUD.",
          "Added Living-Teammate Spectator switcher, pure vector FluxEmblem HUD readouts, and 100% real-player Syndicate War ladders.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 47,
      versionTag = "v1.0.47 // BUILD #47",
      releaseDate = "Nov 15, 2026",
      headline = "NEXUS Boot Flow, 3D Rifts, Fixed Action Buttons & Procedural Battle Music",
      badgeLabel = "CORE ARENA",
      accentColorHex = "#60A5FA",
      highlights =
        listOf(
          "Updated boot flow to enter Unjoined NEXUS Orbit first until explicit mode deployment.",
          "Upgraded circular minimap Flux capacitor arc, fixed combat action buttons, and 4-layer 3D singularities.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 30,
      versionTag = "v1.0.30 // BUILD #30",
      releaseDate = "Nov 14, 2026",
      headline = "Rift Control Tug-of-War, Custom 10-Rule Sandbox & Pre-Match Ship Lock",
      badgeLabel = "MODES & SANDBOX",
      accentColorHex = "#A78BFA",
      highlights =
        listOf(
          "Added Rift Control 2-Rift Tug-of-War, Custom Game 10-Rule Sandbox cloner, and 128x128 3D metallic ship sprites.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 20,
      versionTag = "v1.0.20 // BUILD #20",
      releaseDate = "Nov 13, 2026",
      headline = "Native Twin-Stick Controller Support & UGC Safety Filters",
      badgeLabel = "CONTROLLER",
      accentColorHex = "#FFD700",
      highlights =
        listOf(
          "Added Bluetooth & USB Gamepad twin-stick flight/turret controls, Pilot Reporting/Blocking, and persistent release signing.",
        ),
    ),
    RiftVersionLogEntry(
      buildNumber = 1,
      versionTag = "v1.0.1 // BUILD #1",
      releaseDate = "Nov 10, 2026",
      headline = "NEXUS Core Newtonian RIFT Engine & Landscape Touch HUD Launch",
      badgeLabel = "FOUNDATION",
      accentColorHex = "#00E676",
      highlights =
        listOf(
          "Launched zero-friction Newtonian drift, >80% Afterburner ignition, Unified Flux defense/weapon pool, Paired Phase Rifts, and Firestore telemetry.",
        ),
    ),
  )

private enum class ChangelogFilter { ALL_VERSIONS, NEW_ONLY }

@Composable
fun RiftChangelogModal(
  lastSeenBuild: Int,
  onAcknowledgeAndContinue: () -> Unit,
) {
  BackHandler { onAcknowledgeAndContinue() }
  val hasNew = lastSeenBuild in 1 until CURRENT_RIFT_BUILD_VERSION
  val isFreshOrUpdated = lastSeenBuild < CURRENT_RIFT_BUILD_VERSION
  var selectedFilter by remember(lastSeenBuild) { mutableStateOf(ChangelogFilter.ALL_VERSIONS) }

  val newUpdates =
    remember(lastSeenBuild) {
      when {
        lastSeenBuild <= 0 -> listOf(RIFT_FULL_CHANGELOG.first())
        lastSeenBuild < CURRENT_RIFT_BUILD_VERSION ->
          RIFT_FULL_CHANGELOG.filter { it.buildNumber > lastSeenBuild }
        else -> emptyList()
      }
    }
  val previousUpdates =
    remember(lastSeenBuild) {
      when {
        lastSeenBuild <= 0 -> RIFT_FULL_CHANGELOG.drop(1)
        lastSeenBuild < CURRENT_RIFT_BUILD_VERSION ->
          RIFT_FULL_CHANGELOG.filter { it.buildNumber <= lastSeenBuild }
        else -> RIFT_FULL_CHANGELOG
      }
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF02050B))
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .testTag("rift_changelog_modal"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.fillMaxSize()
          .border(
            1.dp,
            Brush.horizontalGradient(listOf(Color(0x6638BDF8), Color(0x44475569), Color(0x6600F5D4))),
            RoundedCornerShape(12.dp),
          ),
      color = Color(0xDC040914),
      shape = RoundedCornerShape(12.dp),
      tonalElevation = 4.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Open-stage flush-slot top rail with locked Acknowledge & Continue anchor on the right
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .drawWithCache {
                val railScrim = Brush.verticalGradient(listOf(Color(0x52091528), Color(0x28050B16)))
                val ruleBrush = Brush.horizontalGradient(listOf(Color(0x8838BDF8), Color(0x44475569), Color(0x8800F5D4)))
                val ruleStroke = 1.dp.toPx()
                onDrawBehind {
                  drawRect(brush = railScrim)
                  val yB = size.height - ruleStroke * 0.5f
                  drawLine(brush = ruleBrush, start = Offset(0f, yB), end = Offset(size.width, yB), strokeWidth = ruleStroke)
                }
              }
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("changelog_top_rail"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            NexusMergedBrandEmblem(modifier = Modifier.size(30.dp))
            Column {
              Text(
                text = "RIFT // SECTOR TRANSMISSION & VERSION LOG",
                color = Color(0xFFF8FAFC),
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  if (hasNew) {
                    "CURRENT VERSION: v1.0.$CURRENT_RIFT_BUILD_VERSION (BUILD #$CURRENT_RIFT_BUILD_VERSION) • Changes since Build #$lastSeenBuild • Threshold Dynamics Studio, LLC"
                  } else {
                    "CURRENT VERSION: v1.0.$CURRENT_RIFT_BUILD_VERSION (BUILD #$CURRENT_RIFT_BUILD_VERSION) • Threshold Dynamics Studio, LLC"
                  },
                color = Color(0xFF00F5D4),
                fontSize = 10.4.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Button(
            onClick = onAcknowledgeAndContinue,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00F5D4),
                contentColor = Color(0xFF030B14),
              ),
            shape = RoundedCornerShape(9.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 48.dp).testTag("changelog_btn_continue"),
          ) {
            Text(
              text = "[ACKNOWLEDGE & CONTINUE]",
              fontSize = 12.sp,
              fontWeight = FontWeight.ExtraBold,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Open-stage flush-slot filter & summary dock (locked tabs, >= 48dp touch targets)
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .drawWithCache {
                val dockScrim = Brush.horizontalGradient(listOf(Color(0x36061020), Color(0x1E061020), Color.Transparent))
                val ruleStroke = 1.dp.toPx()
                onDrawBehind {
                  drawRect(brush = dockScrim)
                  val yB = size.height - ruleStroke * 0.5f
                  drawLine(color = Color(0x40475569), start = Offset(0f, yB), end = Offset(size.width, yB), strokeWidth = ruleStroke)
                }
              }
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("changelog_filter_dock"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FilterTabPill(
              label = "ALL VERSIONS (${RIFT_FULL_CHANGELOG.size})",
              selected = selectedFilter == ChangelogFilter.ALL_VERSIONS,
              accentColor = Color(0xFF00F5D4),
              testTag = "changelog_tab_all",
              onClick = { selectedFilter = ChangelogFilter.ALL_VERSIONS },
            )
            if (hasNew) {
              FilterTabPill(
                label = "NEW SINCE LAST VISIT (${newUpdates.size})",
                selected = selectedFilter == ChangelogFilter.NEW_ONLY,
                accentColor = Color(0xFFFFD700),
                testTag = "changelog_tab_new",
                onClick = { selectedFilter = ChangelogFilter.NEW_ONLY },
              )
            }
          }
          Text(
            text = "LATEST: BUILD #$CURRENT_RIFT_BUILD_VERSION",
            color = Color(0xFFF8FAFC),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // Open-stage changelog container preserving 100% of BUILD #1..CURRENT history
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .padding(horizontal = 2.dp, vertical = 2.dp)
              .testTag("changelog_stage_container"),
        ) {
          LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("changelog_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
          ) {
            if (isFreshOrUpdated && newUpdates.isNotEmpty()) {
              items(items = newUpdates, key = { "new_${it.buildNumber}" }) { entry ->
                VersionLogCard(
                  entry = entry,
                  statusBadge =
                    if (entry.buildNumber == CURRENT_RIFT_BUILD_VERSION) "LATEST BUILD" else "NEW UPDATE",
                  highlighted = true,
                )
              }
            }
            if (selectedFilter == ChangelogFilter.ALL_VERSIONS && previousUpdates.isNotEmpty()) {
              items(items = previousUpdates, key = { "prev_${it.buildNumber}" }) { entry ->
                VersionLogCard(
                  entry = entry,
                  statusBadge =
                    if (entry.buildNumber == CURRENT_RIFT_BUILD_VERSION) "LATEST BUILD" else "ARCHIVED",
                  highlighted = entry.buildNumber == CURRENT_RIFT_BUILD_VERSION,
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
private fun FilterTabPill(
  label: String,
  selected: Boolean,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(if (selected) accentColor.copy(alpha = 0.22f) else Color(0xFF102038))
        .border(
          if (selected) 1.5.dp else 1.dp,
          if (selected) accentColor else Color(0x4D64748B),
          RoundedCornerShape(8.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) Color(0xFFF8FAFC) else Color(0xFFCBD5E1),
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Monospace,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun VersionLogCard(entry: RiftVersionLogEntry, statusBadge: String, highlighted: Boolean) {
  val accentColor =
    remember(entry.accentColorHex) {
      val cleaned = entry.accentColorHex.removePrefix("#")
      val v = cleaned.toLongOrNull(16) ?: 0x00F5D4L
      if (cleaned.length <= 6) Color(0xFF000000L or v) else Color(v)
    }
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .drawWithCache {
          val scrimBrush =
            Brush.horizontalGradient(
              listOf(
                if (highlighted) Color(0x460B182C) else Color(0x2E071121),
                if (highlighted) Color(0x28091528) else Color(0x16071121),
                Color.Transparent,
              ),
            )
          val barW = if (highlighted) 2.5.dp.toPx() else 1.5.dp.toPx()
          val ruleStroke = 1.dp.toPx()
          onDrawBehind {
            drawRect(brush = scrimBrush)
            drawRect(
              color = if (highlighted) accentColor.copy(alpha = 0.85f) else Color(0x55475569),
              topLeft = Offset(0f, 4.dp.toPx()),
              size = Size(barW, (size.height - 8.dp.toPx()).coerceAtLeast(4f)),
            )
            val yB = size.height - ruleStroke * 0.5f
            drawLine(
              color = if (highlighted) accentColor.copy(alpha = 0.42f) else Color(0x33334155),
              start = Offset(0f, yB),
              end = Offset(size.width, yB),
              strokeWidth = ruleStroke,
            )
          }
        }
        .padding(start = 12.dp, end = 10.dp, top = 9.dp, bottom = 9.dp)
        .testTag("changelog_card_build_${entry.buildNumber}"),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "${entry.versionTag} • ${entry.releaseDate} • ${entry.badgeLabel}",
        color = accentColor,
        fontSize = 10.8.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(end = 8.dp),
      )
      Text(
        text = statusBadge,
        color = if (highlighted) Color(0xFF00F5D4) else Color(0xFF94A3B8),
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Monospace,
        maxLines = 1,
        softWrap = false,
      )
    }
    Text(
      text = entry.headline,
      color = Color(0xFFF8FAFC),
      fontSize = 13.5.sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.SansSerif,
    )
    entry.highlights.forEach { bullet ->
      Text(
        text = "> $bullet",
        color = Color(0xFFD5E6F7),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFamily = FontFamily.SansSerif,
      )
    }
  }
}

```

### FILE: app/src/main/java/com/example/ui/RiftHubCardsAndStoreBays.kt
```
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


```

### FILE: app/src/main/java/com/example/ui/RiftLiveSubBays.kt
```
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

```
