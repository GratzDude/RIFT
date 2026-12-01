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
        summary = "Visual-test per-ship prismatic nova burst.",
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
        name = "Standard Faction Trim",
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
        summary = "Visual-test per-ship obsidian plating with cryogenic ice-cyan edges.",
        freeAtLevel = 999,
        shardCost = 70L,
        accentColorHex = 0xFF00F5D4.toInt(),
        freeAtResonance = 0,
      ),
    )

  private val commercialHullTrims: List<CosmeticCatalogItem> =
    listOf(
      CosmeticCatalogItem(
        id = 2,
        category = "HULL_TRIM",
        name = "Sovereign Solar Gold",
        summary = "Regal gilded auric bevels over deep gunmetal hull armor.",
        freeAtLevel = 999,
        shardCost = 100L,
        accentColorHex = 0xFFFACC15.toInt(),
        freeAtResonance = 0,
      ),
      CosmeticCatalogItem(
        id = 3,
        category = "HULL_TRIM",
        name = "Rift Singularity Violet",
        summary = "Faceted amethyst crystal trim with pulsing ultraviolet phase conduits.",
        freeAtLevel = 999,
        shardCost = 130L,
        accentColorHex = 0xFFA855F7.toInt(),
        freeAtResonance = 0,
      ),
      CosmeticCatalogItem(
        id = 4,
        category = "HULL_TRIM",
        name = "Crimson Forge Anodized",
        summary = "Anodized crimson battle armor with molten reactor edge bevels.",
        freeAtLevel = 999,
        shardCost = 150L,
        accentColorHex = 0xFFEF4444.toInt(),
        freeAtResonance = 0,
      ),
      CosmeticCatalogItem(
        id = 5,
        category = "HULL_TRIM",
        name = "Cryo-Titanium Stealth",
        summary = "Brushed cryo-titanium stealth plating with sky-ice phase seams.",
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
        summary = "Visual-test per-ship obsidian-cyan crown halo.",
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

    fun synthesizeFromPrompt(rawPrompt: String, nextBuffTypeIndex: Int): SpecialBuffRegistryEntry {
      val clean = rawPrompt.trim().ifEmpty { "Gravity Rift slow violet orb that pulls nearby enemies inward for 3 seconds, 2 charges" }
      val lower = clean.lowercase(Locale.US)
      val hash = abs(clean.hashCode() + nextBuffTypeIndex * 4999)

      val effect =
        when {
          lower.contains("pull") || lower.contains("vortex") || lower.contains("gravity") || lower.contains("black hole") ->
            CustomBuffEffect.PULL
          lower.contains("push") || lower.contains("knock") || lower.contains("repel") || lower.contains("shockwave") ->
            CustomBuffEffect.PUSH
          lower.contains("emp") || lower.contains("drain") || lower.contains("ion") || lower.contains("disable") ->
            CustomBuffEffect.EMP
          lower.contains("slow") || lower.contains("cryo") || lower.contains("frost") || lower.contains("snare") || lower.contains("ice") ->
            CustomBuffEffect.SLOW
          lower.contains("wall") || lower.contains("barrier") || lower.contains("bulkhead") || lower.contains("shield") ->
            CustomBuffEffect.BARRIER
          lower.contains("speed") || lower.contains("boost") || lower.contains("dash") || lower.contains("surge") || lower.contains("turbo") ->
            CustomBuffEffect.SPEED_BOOST
          lower.contains("clone") || lower.contains("decoy") || lower.contains("phantom") || lower.contains("holo") ->
            CustomBuffEffect.CLONE
          else -> CustomBuffEffect.NONE
        }

      val aim =
        if (effect in setOf(CustomBuffEffect.SPEED_BOOST, CustomBuffEffect.CLONE) && lower.contains("instant")) {
          BuffAimMode.TAP_INSTANT
        } else {
          BuffAimMode.AIM_DIRECTIONAL
        }

      val strokeHex =
        when {
          lower.contains("violet") || lower.contains("purple") || effect == CustomBuffEffect.PULL -> "#C084FC"
          lower.contains("cyan") || lower.contains("frost") || lower.contains("ice") || effect == CustomBuffEffect.EMP -> "#22D3EE"
          lower.contains("emerald") || lower.contains("green") || effect == CustomBuffEffect.CLONE -> "#34D399"
          lower.contains("crimson") || lower.contains("red") || lower.contains("rose") -> "#FB7185"
          lower.contains("amber") || lower.contains("solar") || lower.contains("gold") || effect == CustomBuffEffect.PUSH -> "#FACC15"
          else -> "#FB923C"
        }

      val calledMatch = Regex("(?i)called\\s+([a-z0-9][a-z0-9 \\-]{2,18}?)(?:\\s+that|\\s+which|,|$)").find(clean)
      val officialName =
        (calledMatch?.groupValues?.getOrNull(1)?.trim()?.uppercase(Locale.US)
          ?: when (effect) {
            CustomBuffEffect.PULL -> "GRAVITY WELL"
            CustomBuffEffect.PUSH -> "SOLAR PULSE"
            CustomBuffEffect.EMP -> "ION LANCE"
            CustomBuffEffect.SLOW -> "CRYO WEB"
            CustomBuffEffect.BARRIER -> "AEGIS WALL"
            CustomBuffEffect.SPEED_BOOST -> "HYPER DRIVE"
            CustomBuffEffect.CLONE -> "MIRAGE CLONE"
            CustomBuffEffect.NONE -> "PLASMA ORB"
          }).take(20)

      val shortLabel = officialName.split(" ").firstOrNull()?.take(8)?.ifEmpty { "FORGED" } ?: "FORGED"

      val chargesMatch = Regex("(\\d+)\\s*charge").find(lower)
      val charges = (chargesMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: (2 + (hash % 2))).coerceIn(1, 8)

      val secMatch = Regex("(\\d+(?:\\.\\d+)?)\\s*(?:second|sec|s\\b)").find(lower)
      val duration = (secMatch?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: 3.0f).coerceIn(0.8f, 10.0f)

      val dmgMatch = Regex("(\\d{2,4})\\s*(?:damage|dmg|flux)").find(lower)
      val dmg = (dmgMatch?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: if (effect == CustomBuffEffect.BARRIER) 0f else 440f).coerceIn(0f, 2000f)

      val speed =
        when {
          lower.contains("fast") || lower.contains("lance") -> 920f
          lower.contains("slow") -> 340f
          else -> 580f
        }
      val radius =
        when {
          lower.contains("wide") || lower.contains("large") -> 300f
          else -> 230f
        }
      val bounces = if (lower.contains("bounce")) 3 else 2
      val idSlug =
        "FORGED_" +
          officialName.replace(Regex("[^A-Z0-9]"), "_").trim('_').ifEmpty { "BUFF" } +
          "_$nextBuffTypeIndex"
      val summary =
        "${effect.label} • ${charges}x Charges • ${String.format(Locale.US, "%.1fs", duration)} • ${dmg.toInt()} Flux DMG (${radius.toInt()}px)."

      return SpecialBuffRegistryEntry(
        id = idSlug,
        buffTypeIndex = nextBuffTypeIndex.coerceAtLeast(11),
        officialName = officialName,
        shortLabel = shortLabel,
        chargesPerPickup = charges,
        aimMode = aim,
        strokeColorHex = strokeHex,
        fillColorArgb = fillColorFromStroke(strokeHex),
        summary = summary,
        isCustomForged = true,
        projectileSpeed = speed,
        flightDuration = duration,
        damage = dmg,
        blastRadius = radius,
        specialEffect = effect,
        wallBounces = bounces,
        promptUsed = clean.take(160),
      )
    }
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
        damagePerBolt = 105f,
        cooldown = 0.15f,
        fluxCost = 14f,
        speed = 980f,
        spreadRad = 0f,
        bounces = 0,
        isParallel = false,
        summary = "Fast single-bolt repeater (14 Flux • 105 DMG • 0 Bounces)",
      ),
    "ION_NEEDLER" to
      PrimaryWeaponStats(
        id = "ION_NEEDLER",
        title = "Ion Needler",
        shortLabel = "NEEDLER",
        pointCost = 10,
        streams = 2,
        damagePerBolt = 53f,
        cooldown = 0.13f,
        fluxCost = 13f,
        speed = 960f,
        spreadRad = 0.04f,
        bounces = 0,
        isParallel = false,
        summary = "Rapid twin-stream ion bolts (13 Flux • 2x53 DMG • 0 Bounces)",
      ),
    "TWIN_SCATTER" to
      PrimaryWeaponStats(
        id = "TWIN_SCATTER",
        title = "Scatter Blaster",
        shortLabel = "SCATTER",
        pointCost = 10,
        streams = 4,
        damagePerBolt = 36f,
        cooldown = 0.17f,
        fluxCost = 16f,
        speed = 900f,
        spreadRad = 0.095f,
        bounces = 0,
        isParallel = false,
        summary = "Wide 4-bolt close-quarters spread (16 Flux • 4x36 DMG • 0 Bounces)",
      ),
    "ANGLED_PULSE" to
      PrimaryWeaponStats(
        id = "ANGLED_PULSE",
        title = "Ricochet Pulse",
        shortLabel = "RICOCHET",
        pointCost = 12,
        streams = 2,
        damagePerBolt = 62f,
        cooldown = 0.16f,
        fluxCost = 15f,
        speed = 940f,
        spreadRad = 0.045f,
        bounces = 1,
        isParallel = false,
        summary = "1-Bounce bank-shot twin cannons (15 Flux • 2x62 DMG • 1 Bounce • +10% Bank Bonus)",
      ),
    "TRI_PRISM" to
      PrimaryWeaponStats(
        id = "TRI_PRISM",
        title = "Tri-Prism Splitter",
        shortLabel = "PRISM",
        pointCost = 12,
        streams = 3,
        damagePerBolt = 41f,
        cooldown = 0.16f,
        fluxCost = 16f,
        speed = 960f,
        spreadRad = 0.055f,
        bounces = 0,
        isParallel = false,
        summary = "3-stream prism suppression volley (16 Flux • 3x41 DMG • 0 Bounces)",
      ),
    "HEAVY_PLASMA" to
      PrimaryWeaponStats(
        id = "HEAVY_PLASMA",
        title = "Heavy Twin Plasma",
        shortLabel = "PLASMA",
        pointCost = 12,
        streams = 2,
        damagePerBolt = 96f,
        cooldown = 0.21f,
        fluxCost = 26f,
        speed = 880f,
        spreadRad = 0.05f,
        bounces = 0,
        isParallel = false,
        summary = "High-caliber twin siege bolts (26 Flux • 2x96 DMG • 0 Bounces)",
      ),
    "SNIPER_RAIL" to
      PrimaryWeaponStats(
        id = "SNIPER_RAIL",
        title = "1-Bounce Rail-Laser",
        shortLabel = "RAILGUN",
        pointCost = 15,
        streams = 1,
        damagePerBolt = 135f,
        cooldown = 0.18f,
        fluxCost = 18f,
        speed = 1280f,
        spreadRad = 0f,
        bounces = 1,
        isParallel = false,
        summary = "1,280 px/s rail-laser (18 Flux • 135 DMG • 1 Wall Bounce • +10% Bank Bonus)",
      ),
    "PARALLEL_AUTOCANNON" to
      PrimaryWeaponStats(
        id = "PARALLEL_AUTOCANNON",
        title = "Parallel Autocannon",
        shortLabel = "AUTOCANNON",
        pointCost = 15,
        streams = 2,
        damagePerBolt = 61f,
        cooldown = 0.13f,
        fluxCost = 16f,
        speed = 1000f,
        spreadRad = 0.025f,
        bounces = 0,
        isParallel = true,
        summary = "Parallel dogfighter twin stream (16 Flux • 2x61 DMG • 0 Bounces)",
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
          "4-Bolt Multi-Fan Toggle",
          "MULTI",
          15,
          "Toggle • 0 Flux",
          "Permanently toggles 4-bolt Multi-Fan mode on Secondary button at 0 Flux cost.",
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
          "Unleashes 5 zig-zagging hunter micro-drones (130 DMG each) that weave onto hostile hulls.",
        ),
        SecondaryAbilityOption(
          "SHATTER_CONE",
          "Shatter Cone (2x7 Shards)",
          "SHATTER",
          22,
          "380 Flux • 0.85s CD",
          "Unleashes 2 staggered waves of 7 bouncing plasma shards (65 DMG each, 1 wall bounce).",
        ),
        SecondaryAbilityOption(
          "CHAKRAM",
          "Chakram Ricochet Saw-Disc",
          "CHAKRAM",
          22,
          "400 Flux • 0.90s CD",
          "8-blade kinetic plasma saw-disc (420 DMG • 4 Wall Bounces) that caroms around corners with +10% bank bonus.",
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
          "Continuous non-penetrating thermal cutting beam dealing 210 DMG every 0.5s; tap again to shut off.",
        ),
        SecondaryAbilityOption(
          "PLASMA_SHIELD",
          "Toggleable Plasma Shield Aura",
          "PLASMA",
          22,
          "Toggle • 85 Flux/s",
          "Ignites a superheated 210px crimson-orange corona around your hull dealing 170 DPS to nearby enemies while draining Flux.",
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

    fun getAllAvailableSecondaryOptions(): List<SecondaryAbilityOption> {
      val customOptions =
        RiftCodex.getCustomForgedBuffs().map { entry ->
          SecondaryAbilityOption(
            id = entry.id,
            title = "${entry.officialName} (Forged Crate)",
            shortLabel = entry.shortLabel,
            pointCost = 22,
            fluxAndCdLabel = "420 Flux • 1.40s CD",
            summary = entry.summary,
          )
        }
      return SECONDARY_OPTIONS + customOptions
    }

    fun getPrimaryPointCost(archetype: String): Int =
      PRIMARY_OPTIONS.firstOrNull { it.id == normalizeLegacyPrimaryCode(archetype) }?.pointCost ?: 0

    fun getSecondaryPointCost(secType: String): Int {
      val norm = normalizeLegacySecondaryCode(secType)
      SECONDARY_OPTIONS.firstOrNull { it.id == norm }?.let { return it.pointCost }
      if (RiftCodex.getBuffRegistryEntry(norm)?.isCustomForged == true) return 22
      return 0
    }

    fun normalizeLegacyPrimaryCode(rawCode: String): String =
      when (rawCode.trim().uppercase(Locale.US)) {
        "QUAD_PULSE" -> "TRI_PRISM"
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
            primaryArchetype = "ION_NEEDLER",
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
          if (
            SECONDARY_OPTIONS.any { it.id == rawSec } ||
              RiftCodex.getBuffRegistryEntry(rawSec)?.isCustomForged == true ||
              rawSec.startsWith("FORGED_") ||
              rawSec.startsWith("CUSTOM_")
          ) {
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

  const val BASE_RECHARGE = 240f
  const val RECHARGE_PER_PT = 8f

  val PRIMARY_WEAPON_STATS: Map<String, PrimaryWeaponStats> = CANONICAL_PRIMARY_WEAPON_STATS

  fun getPrimaryWeaponStats(id: String): PrimaryWeaponStats {
    val norm = CustomShipLoadoutSlot.normalizeLegacyPrimaryCode(id)
    return PRIMARY_WEAPON_STATS[norm] ?: PRIMARY_WEAPON_STATS.getValue("LIGHT_PULSE")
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
          summary = "Unleashes a 2-wave 60° cone of 7 bouncing plasma shards (65 DMG each, 1 wall bounce) at 0 Flux cost.",
          isCustomForged = false,
          projectileSpeed = 860f,
          flightDuration = 1.2f,
          damage = 65f,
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
          summary = "Deploys 5 zig-zagging hunter micro-drones (130 DMG each) that weave onto hostile hulls at 0 Flux cost.",
          isCustomForged = false,
          projectileSpeed = 560f,
          flightDuration = 6.5f,
          damage = 130f,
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
          summary = "Toggleable continuous plasma lance (105 Flux/s) that stops on first target or obstacle hit, deals 210 DMG every 0.5s, scales wider/longer with stacks, and clears on toggle off.",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 12.0f,
          damage = 210f,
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
          summary = "Launches a high-spin 8-blade kinetic plasma saw-disc (420 Flux damage, 4 wall/barrier bounces, +10% bank bonus) that caroms down corridors at 0 Flux cost.",
          isCustomForged = false,
          projectileSpeed = 760f,
          flightDuration = 3.4f,
          damage = 420f,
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
          summary = "Toggleable superheated crimson-orange corona (85 Flux/s) around your hull dealing 170 DPS to nearby enemies (stacks up to 3x radius & damage).",
          isCustomForged = false,
          projectileSpeed = 0f,
          flightDuration = 12.0f,
          damage = 170f,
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
    return BUFF_REGISTRY[norm] ?: BUFF_REGISTRY[idOrAlias]
  }

  fun getBuffRegistryByIndex(index: Int): SpecialBuffRegistryEntry? {
    return BUFF_REGISTRY.values.firstOrNull { it.buffTypeIndex == index }
  }

  fun getCustomForgedBuffs(): List<SpecialBuffRegistryEntry> {
    return BUFF_REGISTRY.values.filter { it.isCustomForged }.sortedBy { it.buffTypeIndex }
  }

  fun nextCustomBuffTypeIndex(): Int {
    val maxExisting = BUFF_REGISTRY.values.maxOfOrNull { it.buffTypeIndex } ?: 19
    return max(20, maxExisting + 1)
  }

  fun registerCustomBuff(entry: SpecialBuffRegistryEntry) {
    val safeEntry =
      if (entry.isCustomForged && entry.buffTypeIndex <= 19) {
        entry.copy(buffTypeIndex = nextCustomBuffTypeIndex())
      } else {
        entry
      }
    BUFF_REGISTRY[safeEntry.id] = safeEntry
    RiftSpriteBaker.invalidateCustomBuffIcon(safeEntry.buffTypeIndex)
  }

  fun removeCustomBuff(id: String) {
    val removed = BUFF_REGISTRY.remove(id)
    if (removed != null) {
      RiftSpriteBaker.invalidateCustomBuffIcon(removed.buffTypeIndex)
    }
  }

  fun resetBuffRegistryToDefaults(preserveCustomForged: Boolean = true) {
    val preserved = if (preserveCustomForged) getCustomForgedBuffs() else emptyList()
    BUFF_REGISTRY.clear()
    BUFF_REGISTRY.putAll(createCoreBuffRegistry())
    for (custom in preserved) {
      BUFF_REGISTRY[custom.id] = custom
    }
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
          SecondaryTuple("4-Bolt Multi-Fan Toggle (0 Flux)", "MULTI FAN", 0f, 0.25f, 0f, 0, 0f)
        "PHASE_DASH" ->
          SecondaryTuple("Phase Dash + +35% Overcharge", "PHASE DASH", 320f, 0.65f, 0f, 0, 0f)
        "MINE" ->
          SecondaryTuple("Magnetic Proximity Mines (280 Flux • Max 6)", "PROX MINE", 280f, 0.85f, 620f, 0, 0f)
        "SHATTER_CONE" ->
          SecondaryTuple("Shatter Cone (2x7 Shards)", "SHATTER", 380f, 0.85f, 65f, 1, 260f)
        "CHAKRAM" ->
          SecondaryTuple("Chakram Ricochet Saw-Disc (4 Bounces)", "CHAKRAM", 400f, 0.90f, 420f, 4, 140f)
        "HOLO_PHANTOM" ->
          SecondaryTuple("Holo Phantom Projection (6.5s)", "PHANTOM", 400f, 3.5f, 0f, 0, 0f)
        "SWARM_DRONES" ->
          SecondaryTuple("5-Drone Hunter Swarm", "SWARM", 440f, 1.8f, 130f, 0, 0f)
        "TRACTOR_BEAM" ->
          SecondaryTuple("Tractor Web (75 Flux/s)", "TRACTOR", 0f, 0.35f, 0f, 0, 0f)
        "LANCE_BEAM" ->
          SecondaryTuple("Toggleable Plasma Lance (105 Flux/s)", "LANCE", 0f, 0.35f, 210f, 0, 0f)
        "CLOAK_EMP" ->
          SecondaryTuple("Stealth Cloak + 0-Flux Decloak EMP", "CLOAK", 0f, 4.5f, 0f, 0, 0f)
        "SIEGE" ->
          SecondaryTuple("Siege Warhead (Air-Burst)", "SIEGE", 520f, 1.25f, 780f, 1, 320f)
        "INTERDICTOR_DOME" ->
          SecondaryTuple("Two-Way Stasis (320 Flux • 6.0s)", "STASIS", 320f, 8.5f, 0f, 0, 0f)
        "PLASMA_SHIELD" ->
          SecondaryTuple("Toggleable Plasma Shield (85 Flux/s)", "PLASMA", 0f, 0.35f, 170f, 0, 0f)
        "FLUX_REGEN_AOE" ->
          SecondaryTuple("Flux Conduit Field (320 Flux • 8.0s)", "CONDUIT", 320f, 9.0f, 0f, 0, 0f)
        else -> {
          val customForged = getBuffRegistryEntry(normSec)?.takeIf { it.isCustomForged }
          if (customForged != null) {
            SecondaryTuple(
              "${customForged.officialName} (Forged)",
              customForged.shortLabel,
              420f,
              1.40f,
              customForged.damage,
              customForged.wallBounces,
              140f,
            )
          } else {
            SecondaryTuple("Pure Hull Focus (No Secondary)", "NONE", 0f, 0f, 0f, 0, 0f)
          }
        }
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
        effectSummary = "Swept full-disc weapon absorption across 0.92x visible radius (+14px per primary bolt, +32px per warhead, +14px per drone/phantom) up to 440px max with crackling rim lightning. At >= 260px swollen mass, drags nearby Crystal Asteroids, Orbital/Asteroid Stations, Debris, and Stasis Barriers into the core (950/s tidal crush damage -> implosion + Supply Crate + 20.0s respawn + 16-bolt 360° Overload Nova on Stations).",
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
    val needler = getPrimaryWeaponStats("ION_NEEDLER")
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
        tacticalLore = "Agile assault striker firing parallel twin autocannons with an instant 0-Flux 4-Bolt Multi-Fan toggle on the Secondary button.",
        silhouetteDesc = "Predatory twin-boom manta frame with bronze fangs and a split electric-cyan core.",
        weaponSummary = "PRI: ${auto.shortLabel} (${auto.fluxCost.toInt()} Flux) • SEC: 4-BOLT MULTI-FAN TOGGLE (0 Flux)",
        primaryTitle = auto.title,
        secondaryTitle = "4-Bolt Multi-Fan Toggle (0 Flux • 0.25s CD)",
        primaryShortLabel = auto.shortLabel,
        secondaryShortLabel = "MULTI FAN",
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
      // 6. Umbra (Recon Disruptor — 100 Pts)
      ShipSpec(
        id = 6,
        name = "Umbra",
        role = "Recon Disruptor",
        tacticalLore = "Cloaks invisibly (36 Flux/s, 20 Flux entry, 50% cloaked AB drain, 4.5s CD) and unleashes a 0-Flux 360° EMP burst on decloak (-25% Max Flux capped at 650 + 2.0s recharge freeze).",
        silhouetteDesc = "Wide stingray hydrofoil with gold-plated arc emitters and a pulsing V-cyan capacitor.",
        weaponSummary = "PRI: ${needler.shortLabel} (${needler.fluxCost.toInt()} Flux) • SEC: CLOAK (36/s • 4.5s CD) + 0-Flux Decloak EMP (Cap 650)",
        primaryTitle = needler.title,
        secondaryTitle = "Stealth Cloak (36 Flux/s • 4.5s CD) + 0-Flux Decloak EMP (25% Cap 650 • 2.0s Freeze)",
        primaryShortLabel = needler.shortLabel,
        secondaryShortLabel = "CLOAK",
        turnPts = 20,
        speedPts = 20,
        rechargePts = 13,
        thrustPts = 6,
        maxFluxPts = 6,
        primaryPts = needler.pointCost,
        secondaryPts = 25,
        maxFlux = computeMaxFlux(6),
        rechargeRate = computeRecharge(13),
        topSpeed = computeTopSpeed(20),
        afterburnerSpeed = computeTopSpeed(20) * 1.32f,
        thrust = computeThrust(6),
        turnRate = computeTurnRate(20),
        primaryCost = needler.fluxCost,
        primaryCooldown = needler.cooldown,
        primaryDamage = needler.damagePerBolt,
        primarySpeed = needler.speed,
        primaryStreams = needler.streams,
        primarySpreadRad = needler.spreadRad,
        primaryBounces = needler.bounces,
        isParallelTwin = needler.isParallel,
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
        effectSummary = "Loads +1 Swarm charge (up to 3) into your Special Buff Button. Launches 5 zig-zagging hunter micro-drones (130 Flux each) at 0 Flux cost!",
        tacticalNote = "Unleash all 5 weaving micro-drones down corridors to overwhelm evasive interceptors!",
      ),
      PowerUpCodexEntry(
        id = "special_shatter_cone",
        buffTypeIndex = 1,
        title = "SHATTER CONE (+2 CHARGES • 0 FLUX)",
        dropRatePercent = 7,
        category = "BUCKET A: SPECIAL BUFF SLOT (0 FLUX)",
        effectSummary = "Loads +2 Shatter Cone charges (up to 4) into your Special Buff Button. Unleashes 2 staggered waves of 7 bouncing shards (65 DMG each, 1 bounce)!",
        tacticalNote = "Bank close-quarters shard waves around corners for +10% ricochet damage!",
      ),
      PowerUpCodexEntry(
        id = "special_chakram",
        buffTypeIndex = 15,
        title = "CHAKRAM (+2 CHARGES • 4 BOUNCES)",
        dropRatePercent = 8,
        category = "BUCKET A: SPECIAL BUFF SLOT (0 FLUX)",
        effectSummary = "Loads +2 Chakram charges (up to 4) into your Special Buff Button. Hurls an 8-blade kinetic plasma saw-disc (420 Flux damage) that bounces up to 4 times off walls and barriers!",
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
        effectSummary = "Fires a continuous non-penetrating plasma lance (105 Flux/s) that stops on first ship or obstacle hit, deals 210 DMG every 0.5s, scales wider/longer per stack, and clears on toggle off.",
        tacticalNote = "Stack Lance crates before activating for a wide, long-reach thermal cutting beam!",
      ),
      PowerUpCodexEntry(
        id = "special_plasma_shield",
        buffTypeIndex = 16,
        title = "PLASMA SHIELD (TOGGLE • 85 FLUX/S)",
        dropRatePercent = 7,
        category = "BUCKET A: SPECIAL BUFF SLOT (ACTIVE TOGGLE)",
        effectSummary = "Ignites a pulsing crimson-orange plasma corona (210px..270px) around your hull dealing 170 DPS to nearby enemies while draining 85 Flux/s (auto-disables at 150 Flux).",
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
