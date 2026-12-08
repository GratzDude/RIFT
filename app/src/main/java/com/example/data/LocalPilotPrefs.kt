package com.example.data

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.hypot
import org.json.JSONArray
import org.json.JSONObject

class LocalPilotPrefs(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val userSettingsPrefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(USER_SETTINGS_PREFS_NAME, Context.MODE_PRIVATE)
  private val chargedShipPrefs: SharedPreferences =
    context.applicationContext.getSharedPreferences("rift_hub_charged_ship_prefs", Context.MODE_PRIVATE)

  /**
   * Returns a permanent device-bound UID stored in local storage so guest stats and leaderboard
   * identity follow the player forever across app launches without requiring Google OAuth popups.
   */
  fun getOrCreatePermanentDeviceUid(): String {
    val existing = prefs.getString(KEY_DEVICE_UID, null)
    if (!existing.isNullOrBlank()) return existing
    val generated = "dev_" + UUID.randomUUID().toString().replace("-", "").take(16)
    prefs.edit().putString(KEY_DEVICE_UID, generated).apply()
    return generated
  }

  fun isGuestBypassEnabled(): Boolean = prefs.getBoolean(KEY_GUEST_BYPASS, false)

  fun isLowGraphicsMode(): Boolean = userSettingsPrefs.getBoolean(KEY_LOW_GRAPHICS_MODE, false)

  fun setLowGraphicsMode(enabled: Boolean) {
    userSettingsPrefs.edit().putBoolean(KEY_LOW_GRAPHICS_MODE, enabled).apply()
  }

  fun setGuestBypassEnabled(enabled: Boolean) {
    val editor = prefs.edit().putBoolean(KEY_GUEST_BYPASS, enabled)
    if (enabled) {
      editor.putString(KEY_SYNDICATE_TAG, "RFT")
      editor.putString(KEY_SYNDICATE_NAME, "Rift Drifters")
    } else {
      val rawTag = (prefs.getString(KEY_SYNDICATE_TAG, "") ?: "").trim().uppercase(Locale.US)
      if (rawTag in NON_PLAYER_SYNDICATE_TAGS) {
        editor.putString(KEY_SYNDICATE_TAG, "")
        editor.putString(KEY_SYNDICATE_NAME, "Unaffiliated")
      }
    }
    editor.apply()
  }

  fun isSwornPilot(isGoogleAuthenticated: Boolean): Boolean =
    isGoogleAuthenticated && !isGuestBypassEnabled()

  fun generateRandomDrifterCallsign(): String = DRIFTER_NAMES.random()

  fun isDrifterOrEphemeralUid(uid: String? = null): Boolean {
    val clean = uid?.trim().orEmpty()
    if (
      clean.startsWith("drifter_", ignoreCase = true) ||
        clean.startsWith("dev_", ignoreCase = true) ||
        clean.startsWith("guest_", ignoreCase = true)
    ) {
      return true
    }
    return isGuestBypassEnabled() && clean.isEmpty()
  }

  private fun canUseLegacyUnscopedFallback(uid: String?): Boolean {
    if (isDrifterOrEphemeralUid(uid)) return false
    val clean = uid?.trim().orEmpty()
    if (clean.isEmpty()) return !isGuestBypassEnabled()
    val owner = prefs.getString(KEY_PRIMARY_SWORN_UID, null)?.trim().orEmpty()
    if (owner.isEmpty()) {
      prefs.edit().putString(KEY_PRIMARY_SWORN_UID, clean).apply()
      return true
    }
    return owner == clean
  }

  /**
   * Starts a brand-new ephemeral Drifter session on launch or in-app swap:
   * assigns a fresh session UID, locks Drifter tag to [RFT], and picks a random Drifter callsign
   * WITHOUT touching any Sworn Pilot UID-scoped or unscoped progression keys.
   */
  fun startFreshDrifterSession(): String {
    val freshUid = "drifter_" + UUID.randomUUID().toString().replace("-", "").take(12)
    val randomCallsign = generateRandomDrifterCallsign()
    prefs
      .edit()
      .putString(KEY_DEVICE_UID, freshUid)
      .putBoolean(KEY_GUEST_BYPASS, true)
      .putString(KEY_DRIFTER_CALLSIGN, randomCallsign)
      .putString("${KEY_CALLSIGN}_$freshUid", randomCallsign)
      .putString("${KEY_SYNDICATE_TAG}_$freshUid", "RFT")
      .putString("${KEY_SYNDICATE_NAME}_$freshUid", "Rift Drifters")
      .putString("${KEY_ARMADA_NAME}_$freshUid", "")
      .putLong("${KEY_PVP_KILLS}_$freshUid", 0L)
      .putLong("${KEY_PVP_DEATHS}_$freshUid", 0L)
      .putLong("${KEY_PVP_BOUNTY_PEAK}_$freshUid", 100L)
      .putLong("${KEY_ALL_KILLS}_$freshUid", 0L)
      .putLong("${KEY_ALL_DEATHS}_$freshUid", 0L)
      .putLong("${KEY_ALL_BOUNTY_PEAK}_$freshUid", 100L)
      .putLong("${KEY_CONVERGENCES_WON}_$freshUid", 0L)
      .putLong("${KEY_HVT_ELIMINATIONS}_$freshUid", 0L)
      .putLong("${KEY_GREENS_COLLECTED}_$freshUid", 0L)
      .apply()
    return randomCallsign
  }

  fun getShortPilotTag(uid: String): String {
    val clean = uid.trim().ifEmpty { getOrCreatePermanentDeviceUid() }
    val alphabet = "0123456789ABCDEFGHJKLMNPQRSTUVWXYZ"
    var h = clean.hashCode().toLong() and 0xFFFFFFFFL
    if (h == 0L) h = 0x5A3C91L
    val sb = StringBuilder(6)
    for (i in 0 until 6) {
      val idx = ((h xor (i * 31L)) % alphabet.length).toInt().let { if (it < 0) -it else it }
      sb.append(alphabet[idx % alphabet.length])
      h = (h * 1664525L + 1013904223L) and 0xFFFFFFFFL
    }
    return "#RFT-$sb"
  }

  /**
   * Clears unscoped callsign and initial-choice markers when switching accounts or signing out so
   * another Google account on the same tablet never inherits a previous pilot's callsign.
   */
  fun clearUnscopedCallsignOnAccountSwitch() {
    prefs
      .edit()
      .remove(KEY_CALLSIGN)
      .remove(KEY_INITIAL_CALLSIGN_CHOSEN)
      .apply()
  }

  fun getCallsign(uid: String? = null): String {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) {
      val drifterName =
        (if (!uid.isNullOrBlank()) prefs.getString(uidKey(KEY_CALLSIGN, uid), null) else null)
          ?: prefs.getString(KEY_DRIFTER_CALLSIGN, null)
      if (!drifterName.isNullOrBlank() && drifterName != "COMMANDER") return drifterName
      return generateRandomDrifterCallsign().also {
        val ed = prefs.edit().putString(KEY_DRIFTER_CALLSIGN, it)
        if (!uid.isNullOrBlank()) ed.putString(uidKey(KEY_CALLSIGN, uid), it)
        ed.apply()
      }
    }
    fun isChosenSwornName(s: String?): Boolean {
      if (s.isNullOrBlank()) return false
      val u = s.trim().uppercase(Locale.US)
      return u != "COMMANDER" && !u.startsWith("RFT-") && !u.startsWith("#RFT")
    }
    // Signed-in Sworn Pilot: strictly read uid-scoped callsign only (zero unscoped fallback or copy)
    if (!uid.isNullOrBlank()) {
      val perUid = prefs.getString(uidKey(KEY_CALLSIGN, uid), null)
      return perUid?.takeIf { isChosenSwornName(it) } ?: "COMMANDER"
    }
    val global = prefs.getString(KEY_CALLSIGN, null)
    return global?.takeIf { isChosenSwornName(it) } ?: "COMMANDER"
  }

  fun setCallsign(rawCallsign: String, uid: String? = null): String {
    val sanitizedRaw =
      rawCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    val cleaned =
      if (sanitizedRaw.isEmpty() || UgcModeration.containsProfanity(sanitizedRaw)) {
        if (isGuestBypassEnabled()) generateRandomDrifterCallsign() else "COMMANDER"
      } else {
        sanitizedRaw
      }
    val editor = prefs.edit()
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) {
      editor.putString(KEY_DRIFTER_CALLSIGN, cleaned)
      if (!uid.isNullOrBlank()) {
        editor.putString(uidKey(KEY_CALLSIGN, uid), cleaned)
      }
    } else if (!uid.isNullOrBlank()) {
      editor.putString(uidKey(KEY_CALLSIGN, uid), cleaned)
      editor.remove(KEY_CALLSIGN)
    } else {
      editor.putString(KEY_CALLSIGN, cleaned)
    }
    editor.apply()
    return cleaned
  }

  fun getCallsignChangeCount(uid: String? = null): Int =
    if (!uid.isNullOrBlank()) {
      prefs.getInt(uidKey(KEY_CALLSIGN_CHANGE_COUNT, uid), 0)
    } else {
      prefs.getInt(KEY_CALLSIGN_CHANGE_COUNT, 0)
    }

  fun incrementCallsignChangeCount(uid: String? = null) {
    val next = getCallsignChangeCount(uid) + 1
    val ed = prefs.edit()
    if (!uid.isNullOrBlank()) {
      ed.putInt(uidKey(KEY_CALLSIGN_CHANGE_COUNT, uid), next)
    } else {
      ed.putInt(KEY_CALLSIGN_CHANGE_COUNT, next)
    }
    ed.apply()
  }

  fun hasChosenInitialCallsign(uid: String? = null): Boolean {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) return false
    val explicitChosen =
      if (!uid.isNullOrBlank()) {
        prefs.getBoolean(uidKey(KEY_INITIAL_CALLSIGN_CHOSEN, uid), false)
      } else {
        prefs.getBoolean(KEY_INITIAL_CALLSIGN_CHOSEN, false)
      }
    if (explicitChosen) return true
    val existing = getCallsign(uid)
    val upper = existing.trim().uppercase(Locale.US)
    if (upper.isNotBlank() && upper != "COMMANDER" && !upper.startsWith("RFT-") && !upper.startsWith("#RFT")) {
      setHasChosenInitialCallsign(true, uid)
      return true
    }
    return false
  }

  fun setHasChosenInitialCallsign(chosen: Boolean, uid: String? = null) {
    val editor = prefs.edit()
    if (!uid.isNullOrBlank()) {
      editor.putBoolean(uidKey(KEY_INITIAL_CALLSIGN_CHOSEN, uid), chosen)
      editor.remove(KEY_INITIAL_CALLSIGN_CHOSEN)
    } else {
      editor.putBoolean(KEY_INITIAL_CALLSIGN_CHOSEN, chosen)
    }
    editor.apply()
  }

  /**
   * Changes a Sworn Pilot's callsign:
   * - 1st change (`getCallsignChangeCount(uid) == 0`) is FREE (0 Rift Shards).
   * - Subsequent changes cost 250 Rift Shards.
   * Returns Triple(success, resultCallsignOrErrorMessage, updatedShards).
   */
  fun changeSwornPilotCallsign(
    newCallsign: String,
    currentShards: Long,
    uid: String? = null,
  ): Triple<Boolean, String, Long> {
    if (isGuestBypassEnabled()) {
      return Triple(false, "Drifters use temporary [RFT] callsigns. Sign in to claim a permanent name.", currentShards)
    }
    val sanitized =
      newCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    if (sanitized.length < 3) {
      return Triple(false, "Callsign must be 3 to 14 characters.", currentShards)
    }
    if (UgcModeration.containsProfanity(sanitized)) {
      return Triple(false, "Callsign contains blocked words.", currentShards)
    }
    val currentName = getCallsign(uid)
    if (sanitized.equals(currentName, ignoreCase = true) && hasChosenInitialCallsign(uid)) {
      return Triple(true, sanitized, currentShards)
    }
    val changeCount = getCallsignChangeCount(uid)
    val cost = if (changeCount == 0) 0L else 50L
    if (currentShards < cost) {
      return Triple(false, "Need 50 Rift Shards to change callsign.", currentShards)
    }
    val nextShards = (currentShards - cost).coerceAtLeast(0L)
    if (cost > 0L) {
      setRiftShards(nextShards, uid)
    }
    val saved = setCallsign(sanitized, uid)
    incrementCallsignChangeCount(uid)
    setHasChosenInitialCallsign(true, uid)
    return Triple(true, saved, nextShards)
  }

  fun sanitizeSyndicateTag(raw: String): String {
    val cleanedFull =
      raw
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
    if (cleanedFull.isEmpty() || cleanedFull in NON_PLAYER_SYNDICATE_TAGS) {
      return ""
    }
    val trimmed = cleanedFull.take(3)
    return if (trimmed in NON_PLAYER_SYNDICATE_TAGS) "" else trimmed
  }

  fun isGhostSyndicateName(rawName: String): Boolean {
    val clean = rawName.trim()
    if (clean.isEmpty()) return true
    return clean.equals("Rift Drifters", ignoreCase = true) ||
      clean.equals("Guest Tracking Framework", ignoreCase = true) ||
      clean.equals("GUE Syndicate", ignoreCase = true) ||
      clean.equals("GUES Syndicate", ignoreCase = true) ||
      clean.equals("NOV Syndicate", ignoreCase = true) ||
      clean.equals("NOVA VANGUARD", ignoreCase = true) ||
      clean.contains("Kestrel", ignoreCase = true) ||
      clean.contains("Aurelia", ignoreCase = true) ||
      clean.contains("Vortex", ignoreCase = true) ||
      clean.contains("Rustweld", ignoreCase = true)
  }

  fun isHumanFoundedSyndicateRecord(syn: SyndicateInfo): Boolean {
    if (!syn.isCustom) return false
    if (!syn.isRealPlayerFoundedSyndicate()) return false
    val cleanTag = sanitizeSyndicateTag(syn.tag)
    if (cleanTag.length !in 1..3 || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return false
    val cleanOwner = syn.ownerId.trim()
    if (
      cleanOwner.isEmpty() ||
        cleanOwner.startsWith("dev_", ignoreCase = true) ||
        cleanOwner.startsWith("drifter_", ignoreCase = true) ||
        cleanOwner.startsWith("guest_", ignoreCase = true) ||
        cleanOwner.startsWith("bot_", ignoreCase = true)
    ) {
      return false
    }
    if (isGhostSyndicateName(syn.name)) return false
    return true
  }

  fun getSyndicateTag(uid: String? = null): String {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) return "RFT"
    val fallbackTag = if (canUseLegacyUnscopedFallback(uid)) (prefs.getString(KEY_SYNDICATE_TAG, "") ?: "") else ""
    val fallbackName = if (canUseLegacyUnscopedFallback(uid)) (prefs.getString(KEY_SYNDICATE_NAME, "") ?: "") else ""
    val raw = (prefs.getString(uidKey(KEY_SYNDICATE_TAG, uid), fallbackTag) ?: "").trim().uppercase(Locale.US)
    val rawName = (prefs.getString(uidKey(KEY_SYNDICATE_NAME, uid), fallbackName) ?: "").trim()
    val clean = sanitizeSyndicateTag(raw)
    if (clean.isEmpty() || raw in NON_PLAYER_SYNDICATE_TAGS || isGhostSyndicateName(rawName)) {
      if (raw.isNotEmpty() || (rawName.isNotEmpty() && !rawName.equals("Unaffiliated", ignoreCase = true))) {
        val ed =
          prefs
            .edit()
            .putString(uidKey(KEY_SYNDICATE_TAG, uid), "")
            .putString(uidKey(KEY_SYNDICATE_NAME, uid), "Unaffiliated")
        if (canUseLegacyUnscopedFallback(uid)) {
          ed.putString(KEY_SYNDICATE_TAG, "").putString(KEY_SYNDICATE_NAME, "Unaffiliated")
        }
        ed.apply()
      }
      return ""
    }
    return clean
  }

  fun getSyndicateName(uid: String? = null): String {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) return "Rift Drifters"
    val tag = getSyndicateTag(uid)
    if (tag.isBlank()) return "Unaffiliated"
    val fallbackName =
      if (canUseLegacyUnscopedFallback(uid)) (prefs.getString(KEY_SYNDICATE_NAME, "Unaffiliated") ?: "Unaffiliated")
      else "Unaffiliated"
    val raw = (prefs.getString(uidKey(KEY_SYNDICATE_NAME, uid), fallbackName) ?: "Unaffiliated").trim()
    return if (isGhostSyndicateName(raw)) {
      val ed =
        prefs
          .edit()
          .putString(uidKey(KEY_SYNDICATE_TAG, uid), "")
          .putString(uidKey(KEY_SYNDICATE_NAME, uid), "Unaffiliated")
      if (canUseLegacyUnscopedFallback(uid)) {
        ed.putString(KEY_SYNDICATE_TAG, "").putString(KEY_SYNDICATE_NAME, "Unaffiliated")
      }
      ed.apply()
      "Unaffiliated"
    } else {
      raw
    }
  }

  fun hasExplicitSyndicateDecision(uid: String? = null): Boolean =
    prefs.contains(uidKey(KEY_SYNDICATE_TAG, uid)) ||
      (canUseLegacyUnscopedFallback(uid) && prefs.contains(KEY_SYNDICATE_TAG))

  fun getSyndicateLockUntilMs(uid: String? = null): Long {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_SYNDICATE_LOCK_UNTIL_MS, 0L) else 0L
    return prefs.getLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), fallback)
  }

  fun getRemainingSyndicateLockDays(nowMs: Long = System.currentTimeMillis(), uid: String? = null): Int {
    val lockUntil = getSyndicateLockUntilMs(uid)
    if (lockUntil <= nowMs) return 0
    val diffMs = lockUntil - nowMs
    return ceil(diffMs.toDouble() / (24.0 * 3600.0 * 1000.0)).toInt()
  }

  fun getRemainingSyndicateLockFormatted(nowMs: Long = System.currentTimeMillis(), uid: String? = null): String {
    val lockUntil = getSyndicateLockUntilMs(uid)
    if (lockUntil <= nowMs) return "00d 00h"
    val diffMs = lockUntil - nowMs
    val totalHours = ceil(diffMs.toDouble() / (3600.0 * 1000.0)).toInt()
    val days = totalHours / 24
    val hours = totalHours % 24
    return String.format(Locale.US, "%02dd %02dh", days, hours)
  }

  fun joinOfficialSyndicate(
    tag: String,
    name: String,
    apply15DayLock: Boolean = true,
    role: String = "Pilot",
    uid: String? = null,
  ): Boolean {
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(uid)) return false
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || isGhostSyndicateName(name)) {
      return false
    }
    if (apply15DayLock && getRemainingSyndicateLockDays(uid = uid) > 0) {
      return false
    }
    val now = System.currentTimeMillis()
    val cleanName = name.trim().take(28).ifEmpty { "$cleanTag Syndicate" }
    val lockUntil =
      if (apply15DayLock) {
        now + FIFTEEN_DAYS_MS
      } else {
        getSyndicateLockUntilMs(uid)
      }
    val ed =
      prefs
        .edit()
        .putString(uidKey(KEY_SYNDICATE_TAG, uid), cleanTag)
        .putString(uidKey(KEY_SYNDICATE_NAME, uid), cleanName)
        .putLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), lockUntil)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putString(KEY_SYNDICATE_TAG, cleanTag)
        .putString(KEY_SYNDICATE_NAME, cleanName)
        .putLong(KEY_SYNDICATE_LOCK_UNTIL_MS, lockUntil)
    }
    ed.apply()
    if (apply15DayLock) {
      touchProgUpdatedAtMs(uid, now)
    }
    appendSyndicateServiceTransition(
      newTag = cleanTag,
      newName = cleanName,
      newRole = role,
      nowMs = now,
      uid = uid,
    )
    return true
  }

  fun leaveSyndicate(uid: String? = null): Boolean {
    if (getRemainingSyndicateLockDays(uid = uid) > 0) {
      return false
    }
    val now = System.currentTimeMillis()
    val lockUntil = now + FIFTEEN_DAYS_MS
    val ed =
      prefs
        .edit()
        .putString(uidKey(KEY_SYNDICATE_TAG, uid), "")
        .putString(uidKey(KEY_SYNDICATE_NAME, uid), "Unaffiliated")
        .putLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), lockUntil)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putString(KEY_SYNDICATE_TAG, "")
        .putString(KEY_SYNDICATE_NAME, "Unaffiliated")
        .putLong(KEY_SYNDICATE_LOCK_UNTIL_MS, lockUntil)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid, now)
    appendSyndicateServiceTransition(
      newTag = "UNAFFILIATED",
      newName = "Unaffiliated",
      newRole = "Pilot",
      nowMs = now,
      uid = uid,
    )
    return true
  }

  fun getCameraZoom(): Float {
    val fallback = prefs.getFloat(KEY_CAMERA_ZOOM, 1.0f)
    return userSettingsPrefs.getFloat(KEY_CAMERA_ZOOM, fallback).coerceIn(0.5f, 1.5f)
  }

  fun setCameraZoom(zoom: Float) {
    val clamped = zoom.coerceIn(0.5f, 1.5f)
    userSettingsPrefs.edit().putFloat(KEY_CAMERA_ZOOM, clamped).apply()
  }

  // Active Named Squadron (SOLO = "", or up-to-14-char Squadron tag e.g. "ASTRAL_FLEET")
  fun getActiveArmadaName(uid: String? = null): String {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_ARMADA_NAME, "") ?: "" else ""
    return prefs.getString(uidKey(KEY_ARMADA_NAME, uid), fallback) ?: ""
  }

  fun setActiveArmadaName(armadaName: String, uid: String? = null) {
    val rawClean = armadaName.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
    val clean = if (UgcModeration.containsProfanity(rawClean)) "APEX_5" else rawClean
    val ed = prefs.edit().putString(uidKey(KEY_ARMADA_NAME, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_ARMADA_NAME, clean)
    }
    ed.apply()
  }

  fun getMySyndicateRoster(
    currentUid: String,
    callsign: String,
    shipId: Int,
    bounty: Long,
    kills: Long,
  ): List<SyndicateMemberEntry> {
    val scopedUid = currentUid.ifBlank { null }
    if (isGuestBypassEnabled() || isDrifterOrEphemeralUid(scopedUid)) return emptyList()
    val tag = getSyndicateTag(scopedUid)
    if (tag.uppercase(Locale.US) in NON_PLAYER_SYNDICATE_TAGS) {
      return emptyList()
    }
    val officers = getSyndicateOfficers(tag)
    val isFounder =
      getAllSyndicates().any {
        it.tag.equals(tag, ignoreCase = true) &&
          (it.ownerId.isBlank() || it.ownerId == currentUid)
      } || getSyndicateServiceHistory(scopedUid).lastOrNull { it.isActive }?.role?.contains("Founder", ignoreCase = true) == true
    val localRole =
      when {
        isFounder -> "Leader"
        officers.any { it.equals(callsign, ignoreCase = true) } -> "Officer"
        else -> "Pilot"
      }
    val localEntry =
      SyndicateMemberEntry(
        uid = currentUid,
        callsign = callsign,
        tag = tag,
        shipId = shipId,
        shipName = cleanShipNameForId(shipId),
        role = localRole,
        bountyContribution = bounty.coerceAtLeast(getAllTimeBountyPeak(scopedUid)),
        kills = kills,
        isOnline = true,
        isLocalPlayer = true,
      )
    val ownerUid =
      getAllSyndicates().firstOrNull { it.tag.equals(tag, ignoreCase = true) }?.ownerId.orEmpty()
    val kickedMembers = getKickedSyndicateMembers(tag)
    val realSyndicateFriends =
      getFriendsList(scopedUid)
        .filter {
          it.syndicateTag.equals(tag, ignoreCase = true) &&
            !it.callsign.equals(callsign, ignoreCase = true) &&
            kickedMembers.none { kicked -> kicked.equals(it.callsign, ignoreCase = true) }
        }
        .map { friend ->
          val friendRole =
            when {
              ownerUid.isNotBlank() && friend.uid == ownerUid -> "Leader"
              officers.any { it.equals(friend.callsign, ignoreCase = true) } -> "Officer"
              else -> "Pilot"
            }
          SyndicateMemberEntry(
            uid = friend.uid,
            callsign = friend.callsign,
            tag = tag,
            shipId = friend.shipId,
            shipName = cleanShipNameForId(friend.shipId),
            role = friendRole,
            bountyContribution = friend.bounty.toLong(),
            kills = 0L,
            isOnline = friend.isOnline,
            isLocalPlayer = false,
          )
        }
    return listOf(localEntry) + realSyndicateFriends
  }

  fun getSyndicateMembers(
    currentUid: String,
    callsign: String,
    shipId: Int,
    bounty: Long,
    kills: Long,
  ): List<SyndicateMemberEntry> =
    getMySyndicateRoster(currentUid, callsign, shipId, bounty, kills)

  fun getPreferredShipId(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_SHIP_ID, 1) else 1
    return prefs.getInt(uidKey(KEY_SHIP_ID, uid), fallback).coerceIn(1, 10)
  }

  fun setPreferredShipId(shipId: Int, uid: String? = null) {
    val clamped = shipId.coerceIn(1, 10)
    val ed = prefs.edit().putInt(uidKey(KEY_SHIP_ID, uid), clamped)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_SHIP_ID, clamped)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getLastShipId(uid: String? = null): Int = getPreferredShipId(uid)

  fun setLastShipId(shipId: Int, uid: String? = null) = setPreferredShipId(shipId, uid)

  /**
   * Always-NEXUS Boot Law:
   * Cold boot and post-auth entry always open straight into unjoined NEXUS CORE.
   */
  fun getBootToNexusHub(): Boolean = true

  fun setBootToNexusHub(@Suppress("UNUSED_PARAMETER") enabled: Boolean) {
    prefs.edit().putBoolean(KEY_BOOT_TO_NEXUS_HUB, true).apply()
    userSettingsPrefs.edit().putBoolean(KEY_BOOT_TO_NEXUS_HUB, true).apply()
  }

  fun getSfxEnabled(): Boolean = userSettingsPrefs.getBoolean(KEY_SFX_ENABLED, true)

  fun setSfxEnabled(enabled: Boolean) {
    userSettingsPrefs.edit().putBoolean(KEY_SFX_ENABLED, enabled).apply()
  }

  fun getMusicEnabled(): Boolean {
    val fallback = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
    return userSettingsPrefs.getBoolean(KEY_MUSIC_ENABLED, fallback)
  }

  fun setMusicEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    userSettingsPrefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
  }

  fun getMusicBpm(): Int =
    userSettingsPrefs.getInt(KEY_MUSIC_BPM, 118).coerceIn(60, 180)

  fun setMusicBpm(bpm: Int) {
    userSettingsPrefs.edit().putInt(KEY_MUSIC_BPM, bpm.coerceIn(60, 180)).apply()
  }

  fun getMusicVolume(): Float =
    userSettingsPrefs.getFloat(KEY_MUSIC_VOLUME, 0.70f).coerceIn(0f, 1f)

  fun setMusicVolume(vol: Float) {
    userSettingsPrefs.edit().putFloat(KEY_MUSIC_VOLUME, vol.coerceIn(0f, 1f)).apply()
  }

  fun getSfxVolume(): Float =
    userSettingsPrefs.getFloat(KEY_SFX_VOLUME, 0.85f).coerceIn(0f, 1f)

  fun setSfxVolume(vol: Float) {
    userSettingsPrefs.edit().putFloat(KEY_SFX_VOLUME, vol.coerceIn(0f, 1f)).apply()
  }

  fun getMusicArchetypeId(): String =
    (userSettingsPrefs.getString(KEY_MUSIC_ARCHETYPE_ID, "DARK_SYNTHWAVE") ?: "DARK_SYNTHWAVE")
      .trim()
      .ifEmpty { "DARK_SYNTHWAVE" }

  fun setMusicArchetypeId(id: String) {
    val clean = id.trim().uppercase(Locale.US).ifEmpty { "DARK_SYNTHWAVE" }
    userSettingsPrefs.edit().putString(KEY_MUSIC_ARCHETYPE_ID, clean).apply()
  }

  fun getMusicForgePrompt(): String =
    userSettingsPrefs.getString(KEY_MUSIC_FORGE_PROMPT, "") ?: ""

  fun setMusicForgePrompt(prompt: String) {
    userSettingsPrefs.edit().putString(KEY_MUSIC_FORGE_PROMPT, prompt.trim().take(180)).apply()
  }

  /**
   * Best Ship Calculator:
   * Returns the ship ID (1..10) with the highest earned per-ship Resonance,
   * tie-breaking with PvP/All-Time Peak Snapshots and fallbackShipId (1..10).
   */
  fun getBestShipId(uid: String? = null, fallbackShipId: Int = getLastShipId()): Int {
    ensureShipResonancesMigrated(uid)
    var topShipId = -1
    var topShipRes = 0
    for (id in 1..10) {
      val res = getShipResonanceRaw(id, uid)
      if (res > topShipRes) {
        topShipRes = res
        topShipId = id
      }
    }
    if (topShipId in 1..10 && topShipRes > 0) {
      return topShipId
    }
    val pvpSnap = getPvpPeakBountySnapshot(uid)
    val allSnap = getAllTimePeakBountySnapshot(uid)
    val bestSnap =
      when {
        pvpSnap != null && allSnap != null ->
          if (pvpSnap.bountyReached >= allSnap.bountyReached) pvpSnap else allSnap
        pvpSnap != null -> pvpSnap
        allSnap != null -> allSnap
        else -> null
      }
    val resolvedId = bestSnap?.shipId?.takeIf { it in 1..10 } ?: fallbackShipId.takeIf { it in 1..10 } ?: getLastShipId()
    return resolvedId.coerceIn(1, 10)
  }

  fun getPreferredMode(): String = prefs.getString(KEY_MODE, "SECTOR_CONVERGENCE") ?: "SECTOR_CONVERGENCE"

  fun setPreferredMode(mode: String) {
    val clean = mode.trim().uppercase(Locale.US).ifEmpty { "SECTOR_CONVERGENCE" }
    prefs.edit().putString(KEY_MODE, clean).apply()
  }

  fun getPvpKills(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_PVP_KILLS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_PVP_KILLS, 0L) else 0L)

  fun getPvpDeaths(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_PVP_DEATHS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_PVP_DEATHS, 0L) else 0L)

  fun getPvpBountyPeak(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_PVP_BOUNTY_PEAK, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_PVP_BOUNTY_PEAK, 100L) else 100L)

  fun getAllTimeKills(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_ALL_KILLS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_ALL_KILLS, 0L) else 0L)

  fun getAllTimeDeaths(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_ALL_DEATHS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_ALL_DEATHS, 0L) else 0L)

  fun getAllTimeBountyPeak(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_ALL_BOUNTY_PEAK, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_ALL_BOUNTY_PEAK, 100L) else 100L)

  fun getConvergencesWon(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_CONVERGENCES_WON, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_CONVERGENCES_WON, 0L) else 0L)

  fun getPublicGameWins(uid: String? = null): Long = getConvergencesWon(uid)

  fun getHvtEliminations(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_HVT_ELIMINATIONS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_HVT_ELIMINATIONS, 0L) else 0L)

  fun getGreensCollected(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_GREENS_COLLECTED, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_GREENS_COLLECTED, 0L) else 0L)

  // 5 XP Earning Sources & Pilot Level Progression (Levels 1..100) persisted per UID
  private fun uidKey(baseKey: String, uid: String? = null): String {
    val activeUid = uid?.takeIf { it.isNotBlank() } ?: getOrCreatePermanentDeviceUid()
    return "${baseKey}_$activeUid"
  }

  fun getXpFromBuffs(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_BUFFS, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_BUFFS, 0L) else 0L)

  fun getXpFromDamage(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_DAMAGE, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_DAMAGE, 0L) else 0L)

  fun getXpFromAccuracy(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_ACCURACY, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_ACCURACY, 0L) else 0L)

  fun getXpFromBountyEarned(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_BOUNTY_EARNED, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_BOUNTY_EARNED, 0L) else 0L)

  fun getXpFromBountyKilled(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_XP_BOUNTY_KILLED, uid), if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_XP_BOUNTY_KILLED, 0L) else 0L)

  fun getCombatXp(uid: String? = null): Long = getXpFromDamage(uid)

  fun getSurvivalXp(uid: String? = null): Long = getXpFromBountyEarned(uid)

  fun getObjectiveXp(uid: String? = null): Long = getXpFromBountyKilled(uid)

  fun getSupportCratesXp(uid: String? = null): Long = getXpFromBuffs(uid)

  fun getDailyDirectivesXp(uid: String? = null): Long = getXpFromAccuracy(uid)

  @Suppress("UNUSED_PARAMETER")
  fun awardDailyDirectivesXp(amount: Long, uid: String? = null) {
    // Progression uses Live Resonance & Daily Directives; legacy XP accumulation is disabled.
  }

  fun getMatchesPlayed(uid: String? = null): Long {
    val raw = prefs.getLong(uidKey(KEY_MATCHES_PLAYED, uid), 0L).coerceAtLeast(0L)
    val wins = getConvergencesWon(uid)
    val losses = prefs.getLong(uidKey(KEY_MATCHES_LOST, uid), 0L).coerceAtLeast(0L)
    return kotlin.math.max(raw, wins + losses)
  }

  fun getMatchesLost(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_MATCHES_LOST, uid), 0L).coerceAtLeast(0L)

  fun getCareerAssists(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_CAREER_ASSISTS, uid), 0L).coerceAtLeast(0L)

  fun getCareerShotsFired(uid: String? = null): Long {
    val raw = prefs.getLong(uidKey(KEY_CAREER_SHOTS_FIRED, uid), 0L).coerceAtLeast(0L)
    val snapFired = (getAllTimePeakBountySnapshot(uid)?.shotsFired ?: 0).toLong().coerceAtLeast(0L)
    return kotlin.math.max(raw, snapFired)
  }

  fun getCareerShotsHit(uid: String? = null): Long {
    val raw = prefs.getLong(uidKey(KEY_CAREER_SHOTS_HIT, uid), 0L).coerceAtLeast(0L)
    val snapHit = (getAllTimePeakBountySnapshot(uid)?.shotsHit ?: 0).toLong().coerceAtLeast(0L)
    return kotlin.math.max(raw, snapHit).coerceAtMost(getCareerShotsFired(uid))
  }

  fun getRiftCaptures(uid: String? = null): Long =
    prefs.getLong(uidKey(KEY_RIFT_CAPTURES, uid), 0L).coerceAtLeast(0L)

  fun recordExtraCareerCounters(
    addMatchesPlayed: Long = 0L,
    addMatchesLost: Long = 0L,
    addAssists: Long = 0L,
    addShotsFired: Long = 0L,
    addShotsHit: Long = 0L,
    addRiftCaptures: Long = 0L,
    uid: String? = null,
  ) {
    val nextPlayed = (getMatchesPlayed(uid) + addMatchesPlayed.coerceAtLeast(0L)).coerceAtLeast(0L)
    val nextLost = (getMatchesLost(uid) + addMatchesLost.coerceAtLeast(0L)).coerceAtLeast(0L)
    val nextAssists = (getCareerAssists(uid) + addAssists.coerceAtLeast(0L)).coerceAtLeast(0L)
    val nextFired = (getCareerShotsFired(uid) + addShotsFired.coerceAtLeast(0L)).coerceAtLeast(0L)
    val nextHit = (getCareerShotsHit(uid) + addShotsHit.coerceAtLeast(0L)).coerceIn(0L, nextFired)
    val nextCaps = (getRiftCaptures(uid) + addRiftCaptures.coerceAtLeast(0L)).coerceAtLeast(0L)
    prefs
      .edit()
      .putLong(uidKey(KEY_MATCHES_PLAYED, uid), kotlin.math.max(nextPlayed, getConvergencesWon(uid) + nextLost))
      .putLong(uidKey(KEY_MATCHES_LOST, uid), nextLost)
      .putLong(uidKey(KEY_CAREER_ASSISTS, uid), nextAssists)
      .putLong(uidKey(KEY_CAREER_SHOTS_FIRED, uid), nextFired)
      .putLong(uidKey(KEY_CAREER_SHOTS_HIT, uid), nextHit)
      .putLong(uidKey(KEY_RIFT_CAPTURES, uid), nextCaps)
      .apply()
  }

  fun getPilotCareerStatsSummary(uid: String? = null): PilotCareerStatsSummary {
    val totalXp = getTotalXp(uid)
    val level = computeLevelFromTotalXp(totalXp)
    val (intoLvl, spanLvl, fracLvl) = getXpProgressInLevel(totalXp)
    val wins = getConvergencesWon(uid)
    val losses = getMatchesLost(uid)
    val played = kotlin.math.max(getMatchesPlayed(uid), wins + losses)
    val winPct = if (played > 0L) ((wins.toDouble() / played.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
    val rawFired = getCareerShotsFired(uid)
    val rawHit = getCareerShotsHit(uid)
    val elims = getAllTimeKills(uid)
    val deaths = getAllTimeDeaths(uid)
    val hasAnyCareerActivity = played > 0L || elims > 0L || deaths > 0L || totalXp > 0L
    val fired = if (rawFired <= 0L || !hasAnyCareerActivity) 0L else rawFired
    val hit = if (fired <= 0L) 0L else rawHit.coerceIn(0L, fired)
    val accPct = if (fired > 0L) ((hit.toDouble() / fired.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
    return PilotCareerStatsSummary(
      pilotLevel = level,
      totalXp = totalXp,
      xpIntoLevel = intoLvl,
      xpSpanForLevel = spanLvl,
      levelProgressFraction = fracLvl,
      combatXp = getCombatXp(uid),
      survivalXp = getSurvivalXp(uid),
      objectiveXp = getObjectiveXp(uid),
      supportCratesXp = getSupportCratesXp(uid),
      dailyDirectivesXp = getDailyDirectivesXp(uid),
      matchesPlayed = played,
      wins = wins,
      losses = losses,
      winPercent = winPct,
      eliminations = getAllTimeKills(uid),
      deaths = getAllTimeDeaths(uid),
      assists = getCareerAssists(uid),
      shotsFired = fired,
      shotsHit = hit,
      accuracyPercent = accPct,
      cratePickups = getGreensCollected(uid),
      riftCaptures = getRiftCaptures(uid),
    )
  }

  fun getTotalXp(uid: String? = null): Long =
    getXpFromBuffs(uid) +
      getXpFromDamage(uid) +
      getXpFromAccuracy(uid) +
      getXpFromBountyEarned(uid) +
      getXpFromBountyKilled(uid)

  fun getPilotLevel(uid: String? = null): Int =
    computeLevelFromTotalXp(getTotalXp(uid))

  @Suppress("UNUSED_PARAMETER")
  fun getCustomizationPointsTotal(uid: String? = null): Int = 100

  fun getSpentCustomizationPoints(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_SPENT_CUSTOM_POINTS, 0) else 0
    return prefs.getInt(uidKey(KEY_SPENT_CUSTOM_POINTS, uid), fallback)
      .coerceIn(0, getCustomizationPointsTotal(uid))
  }

  fun setSpentCustomizationPoints(points: Int, uid: String? = null) {
    val clamped = points.coerceIn(0, 100)
    val ed = prefs.edit().putInt(uidKey(KEY_SPENT_CUSTOM_POINTS, uid), clamped)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_SPENT_CUSTOM_POINTS, clamped)
    }
    ed.apply()
  }

  fun getRiftShards(uid: String? = null): Long {
    val defaultSeed = RiftBillingManager.effectiveShardBalance(30L)
    val scopedKey = uidKey(KEY_RIFT_SHARDS, uid)
    if (!uid.isNullOrBlank() && prefs.contains(scopedKey)) {
      return prefs.getLong(scopedKey, defaultSeed)
    }
    if (canUseLegacyUnscopedFallback(uid) && prefs.contains(KEY_RIFT_SHARDS)) {
      return prefs.getLong(KEY_RIFT_SHARDS, defaultSeed)
    }
    return defaultSeed
  }

  fun setRiftShards(shards: Long, uid: String? = null) {
    val clean = shards.coerceAtLeast(0L)
    val ed = prefs.edit().putLong(uidKey(KEY_RIFT_SHARDS, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putLong(KEY_RIFT_SHARDS, clean)
    }
    ed.apply()
  }

  fun getHighestMilestoneLevelClaimed(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_HIGHEST_MILESTONE_LVL, 0) else 0
    return prefs.getInt(uidKey(KEY_HIGHEST_MILESTONE_LVL, uid), fallback)
  }

  fun getUnlockedExtraSlots(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_UNLOCKED_EXTRA_SLOTS, 0) else 0
    return prefs.getInt(uidKey(KEY_UNLOCKED_EXTRA_SLOTS, uid), fallback)
  }

  fun setUnlockedExtraSlots(slots: Int, uid: String? = null) {
    val clean = slots.coerceAtLeast(0)
    val ed = prefs.edit().putInt(uidKey(KEY_UNLOCKED_EXTRA_SLOTS, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_UNLOCKED_EXTRA_SLOTS, clean)
    }
    ed.apply()
  }

  fun getAiShipDesignTokens(uid: String? = null): Int {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_AI_DESIGN_TOKENS, 0) else 0
    return prefs.getInt(uidKey(KEY_AI_DESIGN_TOKENS, uid), fallback)
  }

  fun setAiShipDesignTokens(tokens: Int, uid: String? = null) {
    val clean = tokens.coerceAtLeast(0)
    val ed = prefs.edit().putInt(uidKey(KEY_AI_DESIGN_TOKENS, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_AI_DESIGN_TOKENS, clean)
    }
    ed.apply()
  }

  // Custom Modular Ship Loadout Slots (Frame A through Frame E) with seamless legacy migration
  fun normalizeCustomSlotId(rawSlotId: String?): String =
    when (rawSlotId?.trim()?.uppercase(Locale.US)) {
      "FRAME B", "9B", "B" -> "Frame B"
      "FRAME C", "9C", "C" -> "Frame C"
      "FRAME D", "9D", "D" -> "Frame D"
      "FRAME E", "9E", "E" -> "Frame E"
      else -> "Frame A"
    }

  private fun legacySlotKeySuffix(cleanSlotId: String): String =
    when (cleanSlotId) {
      "Frame B" -> "9B"
      "Frame C" -> "9C"
      "Frame D" -> "9D"
      "Frame E" -> "9E"
      else -> "9A"
    }

  private fun isPersistedUnlockFlag(baseKey: String, uid: String?): Boolean {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getBoolean(baseKey, false) else false
    return if (!uid.isNullOrBlank()) {
      prefs.getBoolean(uidKey(baseKey, uid), fallback)
    } else {
      fallback
    }
  }

  fun getActiveCustomSlotId(uid: String? = null): String {
    val fallback =
      if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_ACTIVE_CUSTOM_SLOT_ID, "Frame A")
      else "Frame A"
    val raw =
      (if (!uid.isNullOrBlank()) prefs.getString(uidKey(KEY_ACTIVE_CUSTOM_SLOT_ID, uid), fallback) else fallback)
        ?: "Frame A"
    val clean = normalizeCustomSlotId(raw)
    return if (isCustomSlotUnlocked(clean, uid)) clean else "Frame A"
  }

  fun setActiveCustomSlotId(slotId: String, uid: String? = null) {
    val requested = normalizeCustomSlotId(slotId)
    val clean = if (isCustomSlotUnlocked(requested, uid)) requested else "Frame A"
    val ed = prefs.edit().putString(uidKey(KEY_ACTIVE_CUSTOM_SLOT_ID, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_ACTIVE_CUSTOM_SLOT_ID, clean)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun isCustomSlotUnlocked(slotId: String, uid: String? = null): Boolean {
    val norm = normalizeCustomSlotId(slotId)
    if (norm == "Frame A") return true
    val gate = com.example.engine.RiftProgressionCatalog.getFrameSlotGate(norm)
    return when (norm) {
      "Frame B" ->
        isPersistedUnlockFlag(KEY_SLOT_B_UNLOCKED, uid) ||
          isPersistedUnlockFlag("cosmetic_unlocked_FRAME_SLOT_PURCHASE_2", uid)
      "Frame C",
      "Frame D",
      "Frame E" -> getLiveResonance(uid) >= gate.freeAtResonance
      else -> false
    }
  }

  fun setCustomSlotUnlocked(slotId: String, unlocked: Boolean, uid: String? = null) {
    val norm = normalizeCustomSlotId(slotId)
    if (norm != "Frame B") return
    val ed =
      prefs
        .edit()
        .putBoolean(uidKey(KEY_SLOT_B_UNLOCKED, uid), unlocked)
        .putBoolean(uidKey("cosmetic_unlocked_FRAME_SLOT_PURCHASE_2", uid), unlocked)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putBoolean(KEY_SLOT_B_UNLOCKED, unlocked)
        .putBoolean("cosmetic_unlocked_FRAME_SLOT_PURCHASE_2", unlocked)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getCustomShipSlot(slotId: String, uid: String? = null): com.example.engine.CustomShipLoadoutSlot {
    val cleanId = normalizeCustomSlotId(slotId)
    val baseKey = "${KEY_CUSTOM_SLOT_PREFIX}_$cleanId"
    val legacyBaseKey = "${KEY_CUSTOM_SLOT_PREFIX}_${legacySlotKeySuffix(cleanId)}"
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    val fallbackBase = if (allowLegacy) prefs.getString(baseKey, null) else null
    val fallbackLegacy = if (allowLegacy) prefs.getString(legacyBaseKey, null) else null
    val raw =
      prefs.getString(uidKey(baseKey, uid), fallbackBase)
        ?: prefs.getString(uidKey(legacyBaseKey, uid), fallbackLegacy)
    return com.example.engine.CustomShipLoadoutSlot.fromJsonString(raw, cleanId)
  }

  fun saveCustomShipSlot(slot: com.example.engine.CustomShipLoadoutSlot, uid: String? = null) {
    val cleanId = normalizeCustomSlotId(slot.slotId)
    val normalizedSlot = slot.copy(slotId = cleanId)
    val baseKey = "${KEY_CUSTOM_SLOT_PREFIX}_$cleanId"
    val json = normalizedSlot.toJsonString()
    val ed = prefs.edit().putString(uidKey(baseKey, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(baseKey, json)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun savePilotProgression(
    uid: String? = null,
    xpFromBuffs: Long,
    xpFromDamage: Long,
    xpFromAccuracy: Long,
    xpFromBountyEarned: Long,
    xpFromBountyKilled: Long,
    riftShards: Long,
    highestMilestoneLevelClaimed: Int,
  ) {
    val cleanShards = riftShards.coerceAtLeast(0L)
    val nextBuffs = kotlin.math.max(getXpFromBuffs(uid), xpFromBuffs)
    val nextDmg = kotlin.math.max(getXpFromDamage(uid), xpFromDamage)
    val nextAcc = kotlin.math.max(getXpFromAccuracy(uid), xpFromAccuracy)
    val nextEarned = kotlin.math.max(getXpFromBountyEarned(uid), xpFromBountyEarned)
    val nextKilled = kotlin.math.max(getXpFromBountyKilled(uid), xpFromBountyKilled)
    val nextMilestone = kotlin.math.max(getHighestMilestoneLevelClaimed(uid), highestMilestoneLevelClaimed)
    val ed =
      prefs
        .edit()
        .putLong(uidKey(KEY_XP_BUFFS, uid), nextBuffs)
        .putLong(uidKey(KEY_XP_DAMAGE, uid), nextDmg)
        .putLong(uidKey(KEY_XP_ACCURACY, uid), nextAcc)
        .putLong(uidKey(KEY_XP_BOUNTY_EARNED, uid), nextEarned)
        .putLong(uidKey(KEY_XP_BOUNTY_KILLED, uid), nextKilled)
        .putLong(uidKey(KEY_RIFT_SHARDS, uid), cleanShards)
        .putInt(uidKey(KEY_HIGHEST_MILESTONE_LVL, uid), nextMilestone)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putLong(KEY_XP_BUFFS, nextBuffs)
        .putLong(KEY_XP_DAMAGE, nextDmg)
        .putLong(KEY_XP_ACCURACY, nextAcc)
        .putLong(KEY_XP_BOUNTY_EARNED, nextEarned)
        .putLong(KEY_XP_BOUNTY_KILLED, nextKilled)
        .putLong(KEY_RIFT_SHARDS, cleanShards)
        .putInt(KEY_HIGHEST_MILESTONE_LVL, nextMilestone)
    }
    ed.apply()
  }

  @Suppress("UNUSED_PARAMETER")
  fun claimPendingMilestoneShards(currentLevel: Int, uid: String? = null): Long = 0L

  fun isCosmeticUnlocked(
    category: String,
    itemId: Int,
    @Suppress("UNUSED_PARAMETER") pilotLevel: Int = getPilotLevel(),
    uid: String? = null,
  ): Boolean {
    val cat = category.trim().uppercase(Locale.US)
    if (cat == "WARP_SIGNATURE") return itemId == 0
    if (cat == "FRAME_SLOT_PURCHASE") {
      return when (itemId) {
        0, 1 -> true
        2 ->
          isPersistedUnlockFlag(KEY_SLOT_B_UNLOCKED, uid) ||
            isPersistedUnlockFlag("cosmetic_unlocked_FRAME_SLOT_PURCHASE_2", uid)
        else -> false
      }
    }
    if (itemId <= 0) return true
    return when (cat) {
      "HULL_TRIM",
      "SHIP_SKIN",
      "SHIP_SKIN_PURCHASE" -> {
        val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HULL_TRIM", itemId)
        if (item != null && item.shardCost <= 0L) {
          getLiveResonance(uid) >= item.freeAtResonance
        } else {
          isPersistedUnlockFlag("cosmetic_unlocked_SHIP_SKIN_PURCHASE_$itemId", uid) ||
            isPersistedUnlockFlag("cosmetic_unlocked_HULL_TRIM_$itemId", uid)
        }
      }
      "KILL_FINISHER",
      "HVT_HALO" -> {
        val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, itemId)
        item != null && item.shardCost <= 0L && getLiveResonance(uid) >= item.freeAtResonance
      }
      else -> isPersistedUnlockFlag("cosmetic_unlocked_${cat}_$itemId", uid)
    }
  }

  fun setCosmeticUnlocked(
    category: String,
    itemId: Int,
    unlocked: Boolean = true,
    uid: String? = null,
  ) {
    val cat = category.trim().uppercase(Locale.US)
    if (cat == "WARP_SIGNATURE") return
    val ed = prefs.edit()
    when {
      cat == "FRAME_SLOT_PURCHASE" && itemId == 2 -> {
        val purchaseKey = "cosmetic_unlocked_FRAME_SLOT_PURCHASE_2"
        ed
          .putBoolean(uidKey(purchaseKey, uid), unlocked)
          .putBoolean(uidKey(KEY_SLOT_B_UNLOCKED, uid), unlocked)
        if (canUseLegacyUnscopedFallback(uid)) {
          ed
            .putBoolean(purchaseKey, unlocked)
            .putBoolean(KEY_SLOT_B_UNLOCKED, unlocked)
        }
      }
      cat == "HULL_TRIM" || cat == "SHIP_SKIN" || cat == "SHIP_SKIN_PURCHASE" -> {
        val skinKey = "cosmetic_unlocked_SHIP_SKIN_PURCHASE_$itemId"
        val trimKey = "cosmetic_unlocked_HULL_TRIM_$itemId"
        ed
          .putBoolean(uidKey(skinKey, uid), unlocked)
          .putBoolean(uidKey(trimKey, uid), unlocked)
        if (canUseLegacyUnscopedFallback(uid)) {
          ed
            .putBoolean(skinKey, unlocked)
            .putBoolean(trimKey, unlocked)
        }
      }
      else -> {
        val baseKey = "cosmetic_unlocked_${cat}_$itemId"
        ed.putBoolean(uidKey(baseKey, uid), unlocked)
        if (canUseLegacyUnscopedFallback(uid)) {
          ed.putBoolean(baseKey, unlocked)
        }
      }
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getEquippedCosmeticId(category: String, uid: String? = null): Int {
    val cat = category.trim().uppercase(Locale.US)
    if (cat == "WARP_SIGNATURE") return 0
    val baseKey = "cosmetic_equipped_$cat"
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(baseKey, 0) else 0
    val rawId =
      (if (!uid.isNullOrBlank()) prefs.getInt(uidKey(baseKey, uid), fallback) else fallback)
        .coerceAtLeast(0)
    if (rawId <= 0) return 0
    return if (isCosmeticUnlocked(cat, rawId, uid = uid)) rawId else 0
  }

  fun setEquippedCosmeticId(category: String, itemId: Int, uid: String? = null) {
    val cat = category.trim().uppercase(Locale.US)
    if (cat == "WARP_SIGNATURE") return
    val baseKey = "cosmetic_equipped_$cat"
    val cleanId = itemId.coerceAtLeast(0)
    val ed = prefs.edit().putInt(uidKey(baseKey, uid), cleanId)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(baseKey, cleanId)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  private fun normalizeCosmeticCategoryKey(category: String): String =
    when (val cat = category.trim().uppercase(Locale.US)) {
      "SHIP_SKIN", "SHIP_SKIN_PURCHASE" -> "HULL_TRIM"
      else -> cat
    }

  fun isShipCosmeticUnlocked(
    category: String,
    itemId: Int,
    shipId: Int,
    uid: String? = null,
  ): Boolean {
    val cat = normalizeCosmeticCategoryKey(category)
    val sid = shipId.coerceIn(1, 10)
    if (cat == "WARP_SIGNATURE") return itemId == 0
    if (itemId <= 0) return true
    val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, itemId)
    if (
      item != null &&
        item.shardCost <= 0L &&
        com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory(cat)
    ) {
      return getLiveResonance(uid) >= item.freeAtResonance
    }
    return isPersistedUnlockFlag("cosmetic_ship_${sid}_${cat}_$itemId", uid)
  }

  fun setShipCosmeticUnlocked(
    category: String,
    itemId: Int,
    shipId: Int,
    unlocked: Boolean = true,
    uid: String? = null,
  ) {
    val cat = normalizeCosmeticCategoryKey(category)
    if (cat == "WARP_SIGNATURE" || itemId <= 0) return
    val sid = shipId.coerceIn(1, 10)
    val baseKey = "cosmetic_ship_${sid}_${cat}_$itemId"
    val ed = prefs.edit().putBoolean(uidKey(baseKey, uid), unlocked)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putBoolean(baseKey, unlocked)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getEquippedShipCosmeticId(
    category: String,
    shipId: Int,
    uid: String? = null,
  ): Int {
    val cat = normalizeCosmeticCategoryKey(category)
    if (cat == "WARP_SIGNATURE") return 0
    val sid = shipId.coerceIn(1, 10)
    val perShipBaseKey = "cosmetic_ship_${sid}_equipped_$cat"
    val scopedPerShipKey = uidKey(perShipBaseKey, uid)
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    val hasPerShipKey =
      (!uid.isNullOrBlank() && prefs.contains(scopedPerShipKey)) ||
        (allowLegacy && prefs.contains(perShipBaseKey))
    val rawId =
      if (hasPerShipKey) {
        val fallback = if (allowLegacy) prefs.getInt(perShipBaseKey, 0) else 0
        (if (!uid.isNullOrBlank()) prefs.getInt(scopedPerShipKey, fallback) else fallback)
          .coerceAtLeast(0)
      } else if (com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory(cat)) {
        val univBaseKey = "cosmetic_equipped_$cat"
        val univFallback = if (allowLegacy) prefs.getInt(univBaseKey, 0) else 0
        val univId =
          (if (!uid.isNullOrBlank()) prefs.getInt(uidKey(univBaseKey, uid), univFallback) else univFallback)
            .coerceAtLeast(0)
        val univItem = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, univId)
        if (univId > 0 && univItem != null && univItem.shardCost <= 0L) univId else 0
      } else {
        0
      }
    if (rawId <= 0) return 0
    return if (isShipCosmeticUnlocked(cat, rawId, sid, uid)) rawId else 0
  }

  fun setEquippedShipCosmeticId(
    category: String,
    itemId: Int,
    shipId: Int,
    uid: String? = null,
  ) {
    val cat = normalizeCosmeticCategoryKey(category)
    if (cat == "WARP_SIGNATURE") return
    val sid = shipId.coerceIn(1, 10)
    val cleanId = itemId.coerceAtLeast(0)
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, cleanId)
    val isUniversalEarned =
      com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory(cat) &&
        (cleanId == 0 || (item != null && item.shardCost <= 0L))

    val ed = prefs.edit()
    val perShipBaseKey = "cosmetic_ship_${sid}_equipped_$cat"
    ed.putInt(uidKey(perShipBaseKey, uid), cleanId)
    if (allowLegacy) {
      ed.putInt(perShipBaseKey, cleanId)
    }
    if (isUniversalEarned) {
      val univBaseKey = "cosmetic_equipped_$cat"
      ed.putInt(uidKey(univBaseKey, uid), cleanId)
      if (allowLegacy) {
        ed.putInt(univBaseKey, cleanId)
      }
      if (cleanId > 0) {
        for (otherSid in 1..10) {
          if (otherSid == sid) continue
          val otherBaseKey = "cosmetic_ship_${otherSid}_equipped_$cat"
          val otherScopedKey = uidKey(otherBaseKey, uid)
          val otherPresent =
            (!uid.isNullOrBlank() && prefs.contains(otherScopedKey)) ||
              (allowLegacy && prefs.contains(otherBaseKey))
          if (otherPresent) {
            val otherFallback = if (allowLegacy) prefs.getInt(otherBaseKey, 0) else 0
            val otherId =
              (if (!uid.isNullOrBlank()) prefs.getInt(otherScopedKey, otherFallback) else otherFallback)
                .coerceAtLeast(0)
            val otherItem = com.example.engine.RiftProgressionCatalog.getCosmeticItem(cat, otherId)
            val otherIsPaid = otherId > 0 && otherItem != null && otherItem.shardCost > 0L
            if (!otherIsPaid) {
              ed.putInt(otherScopedKey, cleanId)
              if (allowLegacy) ed.putInt(otherBaseKey, cleanId)
            }
          }
        }
      }
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun unlockOrEquipShipCosmetic(
    shipId: Int,
    item: com.example.engine.CosmeticCatalogItem,
    liveResonance: Int,
    currentShards: Long,
    uid: String? = null,
  ): Triple<Boolean, String, Long> {
    val cat = normalizeCosmeticCategoryKey(item.category)
    val sid = shipId.coerceIn(1, 10)
    if (cat == "WARP_SIGNATURE") {
      return Triple(false, "WARP COSMETICS REMOVED", currentShards)
    }
    if (item.id <= 0) {
      setEquippedShipCosmeticId(cat, 0, sid, uid)
      return Triple(true, "EQUIPPED ${item.name.uppercase(Locale.US)}", currentShards)
    }
    val isUniversalEarned =
      item.shardCost <= 0L && com.example.engine.RiftProgressionCatalog.isRankedCosmeticCategory(cat)
    if (isUniversalEarned) {
      return if (liveResonance >= item.freeAtResonance) {
        setEquippedShipCosmeticId(cat, item.id, sid, uid)
        Triple(true, "EQUIPPED ${item.name.uppercase(Locale.US)}", currentShards)
      } else {
        Triple(false, "ACTIVE AT ${item.freeAtResonance} LIVE RESONANCE", currentShards)
      }
    }
    if (isShipCosmeticUnlocked(cat, item.id, sid, uid)) {
      setEquippedShipCosmeticId(cat, item.id, sid, uid)
      return Triple(true, "EQUIPPED ${item.name.uppercase(Locale.US)}", currentShards)
    }
    return if (item.shardCost > 0L && RiftBillingManager.canAffordShardSpend(currentShards, item.shardCost)) {
      val updatedShards = RiftBillingManager.computeBalanceAfterSpend(currentShards, item.shardCost)
      setRiftShards(updatedShards, uid)
      setShipCosmeticUnlocked(cat, item.id, sid, true, uid)
      setEquippedShipCosmeticId(cat, item.id, sid, uid)
      val spendNote =
        if (RiftBillingManager.TESTER_INFINITE_SHARDS_ACTIVE) {
          "TESTER 0 SHARDS DEPLETED"
        } else {
          "-${item.shardCost} SHARDS"
        }
      Triple(true, "UNLOCKED & EQUIPPED ${item.name.uppercase(Locale.US)} ($spendNote)", updatedShards)
    } else {
      Triple(false, "REQUIRES ${item.shardCost} RIFT SHARDS", currentShards)
    }
  }

  // =========================================================================
  // RIFT CONDUIT PER-SHIP & OVERALL RESONANCE + 3 DAILY DIRECTIVES (250 SHARDS / DAY)
  // =========================================================================
  private fun shipResonanceBaseKey(shipId: Int): String =
    "${KEY_SHIP_RESONANCE_PREFIX}${shipId.coerceIn(1, 10)}"

  private fun getShipResonanceRaw(shipId: Int, uid: String? = null): Int {
    val base = shipResonanceBaseKey(shipId)
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(base, 0) else 0
    return prefs.getInt(uidKey(base, uid), fallback).coerceAtLeast(0)
  }

  private fun ensureShipResonancesMigrated(uid: String? = null) {
    ensureResonanceMigrated(uid)
    val migKey = uidKey(KEY_SHIP_RESONANCE_MIGRATED, uid)
    if (prefs.getBoolean(migKey, false)) return
    var sum = 0
    for (id in 1..10) {
      sum += getShipResonanceRaw(id, uid)
    }
    val fallbackLive = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_LIVE_RESONANCE, 0) else 0
    val existingLive =
      prefs
        .getInt(uidKey(KEY_LIVE_RESONANCE, uid), fallbackLive)
        .coerceAtLeast(0)
    val ed = prefs.edit().putBoolean(migKey, true)
    if (sum == 0 && existingLive > 0) {
      val seedShipId = getLastShipId(uid).coerceIn(1, 10)
      val base = shipResonanceBaseKey(seedShipId)
      ed.putInt(uidKey(base, uid), existingLive)
      if (canUseLegacyUnscopedFallback(uid)) {
        ed.putInt(base, existingLive)
      }
    }
    ed.apply()
  }

  fun getShipResonance(shipId: Int, uid: String? = null): Int {
    ensureShipResonancesMigrated(uid)
    val cleanId = shipId.coerceIn(1, 10)
    val raw = getShipResonanceRaw(cleanId, uid)
    val floor = getConduitShipResonanceFloor(cleanId, uid)
    return kotlin.math.max(raw, floor)
  }

  fun getAllShipResonances(uid: String? = null): Map<Int, Int> {
    ensureShipResonancesMigrated(uid)
    val out = LinkedHashMap<Int, Int>(10)
    for (id in 1..10) {
      out[id] = getShipResonance(id, uid)
    }
    return out
  }

  private fun shipKillsBaseKey(shipId: Int): String =
    "${KEY_SHIP_KILLS_PREFIX}${shipId.coerceIn(1, 10)}"

  private fun shipDeathsBaseKey(shipId: Int): String =
    "${KEY_SHIP_DEATHS_PREFIX}${shipId.coerceIn(1, 10)}"

  fun getShipKills(shipId: Int, uid: String? = null): Int {
    val base = shipKillsBaseKey(shipId)
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(base, 0) else 0
    return prefs.getInt(uidKey(base, uid), fallback).coerceAtLeast(0)
  }

  fun getShipDeaths(shipId: Int, uid: String? = null): Int {
    val base = shipDeathsBaseKey(shipId)
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(base, 0) else 0
    return prefs.getInt(uidKey(base, uid), fallback).coerceAtLeast(0)
  }

  fun recordShipKillOrDeath(shipId: Int, isKill: Boolean, uid: String? = null): Int {
    val cleanId = shipId.coerceIn(1, 10)
    val base = if (isKill) shipKillsBaseKey(cleanId) else shipDeathsBaseKey(cleanId)
    val current = if (isKill) getShipKills(cleanId, uid) else getShipDeaths(cleanId, uid)
    val next = (current + 1).coerceAtLeast(0)
    val ed = prefs.edit().putInt(uidKey(base, uid), next)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(base, next)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
    return next
  }

  fun setShipResonance(shipId: Int, value: Int, uid: String? = null): Pair<Int, Int> {
    ensureShipResonancesMigrated(uid)
    val cleanId = shipId.coerceIn(1, 10)
    val shipFloor = getConduitShipResonanceFloor(cleanId, uid)
    val overallFloor = getConduitOverallResonanceFloor(uid)
    val effectiveVal = value.coerceAtLeast(shipFloor)
    val storedRawVal = if (value <= shipFloor && shipFloor > 0) 0 else effectiveVal
    val base = shipResonanceBaseKey(cleanId)
    val edShip = prefs.edit().putInt(uidKey(base, uid), storedRawVal)
    if (canUseLegacyUnscopedFallback(uid)) {
      edShip.putInt(base, storedRawVal)
    }
    edShip.apply()
    var sumRaw = 0
    for (id in 1..10) {
      sumRaw += if (id == cleanId) storedRawVal else getShipResonanceRaw(id, uid)
    }
    val totalLive = kotlin.math.max(sumRaw, overallFloor)
    val nextPeak = kotlin.math.max(getPeakResonance(uid), totalLive)
    val edTot =
      prefs
        .edit()
        .putInt(uidKey(KEY_LIVE_RESONANCE, uid), totalLive)
        .putInt(uidKey(KEY_PEAK_RESONANCE, uid), nextPeak)
    if (canUseLegacyUnscopedFallback(uid)) {
      edTot.putInt(KEY_LIVE_RESONANCE, totalLive).putInt(KEY_PEAK_RESONANCE, nextPeak)
    }
    edTot.apply()
    touchProgUpdatedAtMs(uid)
    return effectiveVal to totalLive
  }

  fun applyShipResonanceDelta(shipId: Int, delta: Int, uid: String? = null): Triple<Int, Int, Int> {
    ensureShipResonancesMigrated(uid)
    val cleanId = shipId.coerceIn(1, 10)
    val shipFloor = getConduitShipResonanceFloor(cleanId, uid)
    val overallFloor = getConduitOverallResonanceFloor(uid)
    val currentShipRes = getShipResonance(cleanId, uid)
    val rawNextShip = currentShipRes + delta
    val effectiveShipRes = rawNextShip.coerceAtLeast(shipFloor)
    val storedRawShip = if (rawNextShip <= shipFloor && shipFloor > 0) 0 else effectiveShipRes
    val base = shipResonanceBaseKey(cleanId)
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    val edShip = prefs.edit().putInt(uidKey(base, uid), storedRawShip)
    if (allowLegacy) {
      edShip.putInt(base, storedRawShip)
    }
    edShip.apply()

    val currentLive = getLiveResonance(uid)
    var sumRaw = 0
    for (id in 1..10) {
      sumRaw += if (id == cleanId) storedRawShip else getShipResonanceRaw(id, uid)
    }
    val totalLive =
      if (overallFloor > 0) {
        kotlin.math.max((currentLive + delta).coerceAtLeast(overallFloor), sumRaw)
      } else {
        sumRaw.coerceAtLeast(0)
      }
    val nextPeak = kotlin.math.max(getPeakResonance(uid), totalLive)
    val edTot =
      prefs
        .edit()
        .putInt(uidKey(KEY_LIVE_RESONANCE, uid), totalLive)
        .putInt(uidKey(KEY_PEAK_RESONANCE, uid), nextPeak)
    if (allowLegacy) {
      edTot.putInt(KEY_LIVE_RESONANCE, totalLive).putInt(KEY_PEAK_RESONANCE, nextPeak)
    }
    edTot.apply()
    touchProgUpdatedAtMs(uid)
    return Triple(effectiveShipRes, totalLive, nextPeak)
  }

  private fun ensureResonanceMigrated(uid: String? = null) {
    val scopedKey = uidKey(KEY_RESONANCE_MIGRATED, uid)
    if (prefs.getBoolean(scopedKey, false)) return
    val hasLiveKey =
      prefs.contains(uidKey(KEY_LIVE_RESONANCE, uid)) ||
        (canUseLegacyUnscopedFallback(uid) && prefs.contains(KEY_LIVE_RESONANCE))
    val careerKills = getAllTimeKills(uid)
    val careerWins = getConvergencesWon(uid)
    if (!hasLiveKey && (careerKills > 0L || careerWins > 0L)) {
      val seeded = (careerKills * 6L + careerWins * 25L).coerceIn(0L, 1500L).toInt()
      val ed =
        prefs
          .edit()
          .putInt(uidKey(KEY_LIVE_RESONANCE, uid), seeded)
          .putInt(uidKey(KEY_PEAK_RESONANCE, uid), seeded)
          .putBoolean(scopedKey, true)
      if (canUseLegacyUnscopedFallback(uid)) {
        ed.putInt(KEY_LIVE_RESONANCE, seeded).putInt(KEY_PEAK_RESONANCE, seeded)
      }
      ed.apply()
    } else {
      prefs.edit().putBoolean(scopedKey, true).apply()
    }
  }

  fun getLiveResonance(uid: String? = null): Int {
    ensureShipResonancesMigrated(uid)
    var sum = 0
    for (id in 1..10) {
      sum += getShipResonanceRaw(id, uid)
    }
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_LIVE_RESONANCE, 0) else 0
    val rawLive =
      prefs
        .getInt(uidKey(KEY_LIVE_RESONANCE, uid), fallback)
        .coerceAtLeast(0)
    val overallFloor = getConduitOverallResonanceFloor(uid)
    return kotlin.math.max(kotlin.math.max(sum, rawLive), overallFloor)
  }

  fun setLiveResonance(value: Int, uid: String? = null) {
    ensureShipResonancesMigrated(uid)
    val overallFloor = getConduitOverallResonanceFloor(uid)
    val clean = value.coerceAtLeast(overallFloor)
    var sum = 0
    for (id in 1..10) {
      sum += getShipResonanceRaw(id, uid)
    }
    val ed = prefs.edit()
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    if (clean > sum && overallFloor == 0) {
      val diff = clean - sum
      val targetShip = getBestShipId(uid, getLastShipId(uid)).coerceIn(1, 10)
      val base = shipResonanceBaseKey(targetShip)
      val updatedShipRes = getShipResonanceRaw(targetShip, uid) + diff
      ed.putInt(uidKey(base, uid), updatedShipRes)
      if (allowLegacy) ed.putInt(base, updatedShipRes)
    } else if (clean < sum && sum > 0) {
      var remainingDrop = sum - clean
      val activeShip = getLastShipId(uid).coerceIn(1, 10)
      val activeRes = getShipResonanceRaw(activeShip, uid)
      val dropActive = kotlin.math.min(activeRes, remainingDrop)
      if (dropActive > 0) {
        val base = shipResonanceBaseKey(activeShip)
        ed.putInt(uidKey(base, uid), activeRes - dropActive)
        if (allowLegacy) ed.putInt(base, activeRes - dropActive)
        remainingDrop -= dropActive
      }
      if (remainingDrop > 0) {
        for (id in 1..10) {
          if (id == activeShip || remainingDrop <= 0) continue
          val r = getShipResonanceRaw(id, uid)
          val d = kotlin.math.min(r, remainingDrop)
          if (d > 0) {
            val base = shipResonanceBaseKey(id)
            ed.putInt(uidKey(base, uid), r - d)
            if (allowLegacy) ed.putInt(base, r - d)
            remainingDrop -= d
          }
        }
      }
    }
    val nextPeak = kotlin.math.max(getPeakResonance(uid), clean)
    ed
      .putInt(uidKey(KEY_LIVE_RESONANCE, uid), clean)
      .putInt(uidKey(KEY_PEAK_RESONANCE, uid), nextPeak)
    if (allowLegacy) {
      ed.putInt(KEY_LIVE_RESONANCE, clean).putInt(KEY_PEAK_RESONANCE, nextPeak)
    }
    ed.apply()
    touchProgUpdatedAtMs(uid)
  }

  fun getPeakResonance(uid: String? = null): Int {
    ensureResonanceMigrated(uid)
    val fallbackPeak = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_PEAK_RESONANCE, 0) else 0
    val fallbackLive = if (canUseLegacyUnscopedFallback(uid)) prefs.getInt(KEY_LIVE_RESONANCE, 0) else 0
    val rawPeak =
      prefs
        .getInt(uidKey(KEY_PEAK_RESONANCE, uid), fallbackPeak)
        .coerceAtLeast(0)
    val live =
      prefs
        .getInt(uidKey(KEY_LIVE_RESONANCE, uid), fallbackLive)
        .coerceAtLeast(0)
    return kotlin.math.max(kotlin.math.max(rawPeak, live), getConduitOverallResonanceFloor(uid))
  }

  fun setPeakResonance(value: Int, uid: String? = null) {
    ensureResonanceMigrated(uid)
    val clean = kotlin.math.max(getPeakResonance(uid), value.coerceAtLeast(0))
    val ed = prefs.edit().putInt(uidKey(KEY_PEAK_RESONANCE, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_PEAK_RESONANCE, clean)
    }
    ed.apply()
  }

  fun applyResonanceDelta(delta: Int, uid: String? = null): Pair<Int, Int> {
    val activeShip = getLastShipId(uid).coerceIn(1, 10)
    val (_, nextLive, nextPeak) = applyShipResonanceDelta(activeShip, delta, uid)
    return nextLive to nextPeak
  }

  // =========================================================================
  // THE CONDUIT — 10-MISSION SOLO PVE TRACK & RESONANCE FLOOR RULES
  // =========================================================================
  private fun conduitMissionKey(missionNumber: Int): String =
    "${KEY_CONDUIT_MISSION_COMPLETED_PREFIX}${missionNumber.coerceIn(1, CONDUIT_MISSIONS.size)}"

  fun isConduitMissionCompleted(missionNumber: Int, uid: String? = null): Boolean {
    if (missionNumber !in 1..CONDUIT_MISSIONS.size) return false
    val base = conduitMissionKey(missionNumber)
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getBoolean(base, false) else false
    return prefs.getBoolean(uidKey(base, uid), fallback)
  }

  fun getCompletedConduitMissionNumbers(uid: String? = null): Set<Int> {
    val done = LinkedHashSet<Int>(CONDUIT_MISSIONS.size)
    for (m in 1..CONDUIT_MISSIONS.size) {
      if (isConduitMissionCompleted(m, uid)) {
        done.add(m)
      }
    }
    return done
  }

  fun getCompletedConduitMissionCount(uid: String? = null): Int =
    getCompletedConduitMissionNumbers(uid).size

  fun isConduitResonancePermissionCompleted(uid: String? = null): Boolean {
    val fallback =
      if (canUseLegacyUnscopedFallback(uid)) {
        prefs.getBoolean(KEY_CONDUIT_RESONANCE_PERMISSION_COMPLETED, false)
      } else {
        false
      }
    return prefs.getBoolean(uidKey(KEY_CONDUIT_RESONANCE_PERMISSION_COMPLETED, uid), fallback)
  }

  fun getActiveConduitMissionNumber(uid: String? = null): Int {
    val fallback =
      if (canUseLegacyUnscopedFallback(uid)) {
        prefs.getInt(KEY_CONDUIT_ACTIVE_MISSION_NUMBER, 0)
      } else {
        0
      }
    return prefs.getInt(uidKey(KEY_CONDUIT_ACTIVE_MISSION_NUMBER, uid), fallback).coerceIn(0, CONDUIT_MISSIONS.size)
  }

  fun setActiveConduitMissionNumber(missionNumber: Int, uid: String? = null) {
    val clean = missionNumber.coerceIn(0, CONDUIT_MISSIONS.size)
    val ed = prefs.edit().putInt(uidKey(KEY_CONDUIT_ACTIVE_MISSION_NUMBER, uid), clean)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putInt(KEY_CONDUIT_ACTIVE_MISSION_NUMBER, clean)
    }
    ed.apply()
  }

  /**
   * Overall Live Resonance floor unlocked by The Conduit:
   * +10 per first-time cleared mission up to 100 max at Mission 10 (0 if no missions completed).
   */
  fun getConduitOverallResonanceFloor(uid: String? = null): Int =
    (getCompletedConduitMissionCount(uid) * CONDUIT_OVERALL_FLOOR_PER_MISSION)
      .coerceIn(0, CONDUIT_OVERALL_FLOOR_MAX)

  /**
   * Per-ship Resonance floor unlocked by The Conduit:
   * +2 per first-time cleared mission up to 20 max per hull (0 if no missions completed).
   */
  fun getConduitShipResonanceFloor(
    @Suppress("UNUSED_PARAMETER") shipId: Int,
    uid: String? = null,
  ): Int =
    (getCompletedConduitMissionCount(uid) * CONDUIT_SHIP_FLOOR_PER_MISSION)
      .coerceIn(0, CONDUIT_SHIP_FLOOR_MAX)

  /**
   * Records a Conduit solo mission victory.
   * - First-time completion advances the overall floor (+10 up to 100) and per-ship floor (+2 up to 20).
   * - Pilots below the newly unlocked floor are bumped up to that floor and protected from PvP drops below it.
   * - Pilots already > 100 Live Resonance receive ZERO bonus farming, lock in the 100/20 floor, and receive the
   *   one-time `conduitResonancePermissionCompleted` marker upon completing all 10 missions.
   * - Replaying an already-completed mission is always permitted for practice and awards 0 Resonance.
   */
  fun recordConduitMissionCompletion(
    missionNumber: Int,
    uid: String? = null,
  ): ConduitMissionCompletionResult {
    ensureShipResonancesMigrated(uid)
    val mission = getConduitMission(missionNumber)
    val cleanNum = mission.missionNumber
    val shipId = mission.requiredShipId.coerceIn(1, 10)
    if (isConduitMissionCompleted(cleanNum, uid)) {
      return ConduitMissionCompletionResult(
        missionNumber = cleanNum,
        isFirstTimeCompletion = false,
        grantedResonanceDelta = 0,
        overallFloor = getConduitOverallResonanceFloor(uid),
        shipFloor = getConduitShipResonanceFloor(shipId, uid),
        liveResonanceAfter = getLiveResonance(uid),
        shipResonanceAfter = getShipResonance(shipId, uid),
        resonancePermissionCompleted = isConduitResonancePermissionCompleted(uid),
      )
    }

    val liveBefore = getLiveResonance(uid)
    val allowLegacy = canUseLegacyUnscopedFallback(uid)
    val missionBaseKey = conduitMissionKey(cleanNum)
    val edDone = prefs.edit().putBoolean(uidKey(missionBaseKey, uid), true)
    if (allowLegacy) {
      edDone.putBoolean(missionBaseKey, true)
    }
    edDone.apply()

    val completedCount = getCompletedConduitMissionCount(uid)
    val newOverallFloor = getConduitOverallResonanceFloor(uid)
    val newShipFloor = getConduitShipResonanceFloor(shipId, uid)
    val edUpdate = prefs.edit()

    if (liveBefore > CONDUIT_OVERALL_FLOOR_MAX) {
      // Veteran pilot already above 100 Live Resonance: zero Resonance farming; grant one-time marker on track clear.
      if (completedCount >= CONDUIT_MISSIONS.size) {
        edUpdate.putBoolean(uidKey(KEY_CONDUIT_RESONANCE_PERMISSION_COMPLETED, uid), true)
        if (allowLegacy) {
          edUpdate.putBoolean(KEY_CONDUIT_RESONANCE_PERMISSION_COMPLETED, true)
        }
      }
    } else {
      val bumpedLive = kotlin.math.max(liveBefore, newOverallFloor)
      val nextPeak = kotlin.math.max(getPeakResonance(uid), bumpedLive)
      edUpdate
        .putInt(uidKey(KEY_LIVE_RESONANCE, uid), bumpedLive)
        .putInt(uidKey(KEY_PEAK_RESONANCE, uid), nextPeak)
      if (allowLegacy) {
        edUpdate
          .putInt(KEY_LIVE_RESONANCE, bumpedLive)
          .putInt(KEY_PEAK_RESONANCE, nextPeak)
      }
    }
    edUpdate.apply()
    touchProgUpdatedAtMs(uid)

    val liveAfter = getLiveResonance(uid)
    val grantedDelta = (liveAfter - liveBefore).coerceAtLeast(0)
    return ConduitMissionCompletionResult(
      missionNumber = cleanNum,
      isFirstTimeCompletion = true,
      grantedResonanceDelta = grantedDelta,
      overallFloor = newOverallFloor,
      shipFloor = newShipFloor,
      liveResonanceAfter = liveAfter,
      shipResonanceAfter = getShipResonance(shipId, uid),
      resonancePermissionCompleted = isConduitResonancePermissionCompleted(uid),
    )
  }

  private fun currentUtcDayIndex(): Long = System.currentTimeMillis() / 86_400_000L

  private fun ensureDailyDirectivesCurrentForToday(uid: String? = null): Long {
    val today = currentUtcDayIndex()
    val dayKey = uidKey(KEY_DAILY_DIRECTIVES_UTC_DAY, uid)
    val savedDay = prefs.getLong(dayKey, -1L)
    if (savedDay != today) {
      val ed = prefs.edit().putLong(dayKey, today)
      for (slot in 0..2) {
        ed.putInt(uidKey("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}$slot", uid), 0)
        ed.putBoolean(uidKey("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}$slot", uid), false)
        ed.putInt(uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}$slot", uid), 0)
      }
      ed.putBoolean(uidKey(KEY_DAILY_DIRECTIVE_REROLL_USED, uid), false)
      ed.putBoolean(uidKey(KEY_DAILY_SWEEP_CLAIMED, uid), false)
      ed.apply()
    }
    return today
  }

  fun getDailyDirectives(uid: String? = null): List<com.example.engine.DailyConduitDirective> {
    val today = ensureDailyDirectivesCurrentForToday(uid)
    val salts =
      intArrayOf(
        prefs.getInt(uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}0", uid), 0),
        prefs.getInt(uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}1", uid), 0),
        prefs.getInt(uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}2", uid), 0),
      )
    val baseList = com.example.engine.RiftProgressionCatalog.generateDailyDirectivesForDay(today, salts)
    return baseList.map { dir ->
      val prog =
        prefs
          .getInt(uidKey("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}${dir.slotIndex}", uid), 0)
          .coerceIn(0, dir.targetValue)
      val isClaimed =
        prefs.getBoolean(uidKey("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}${dir.slotIndex}", uid), false)
      dir.copy(progressValue = prog, claimed = isClaimed)
    }
  }

  fun recordDailyDirectiveProgress(
    metric: com.example.engine.DailyDirectiveMetric,
    amount: Int,
    isAbsolutePeak: Boolean = false,
    uid: String? = null,
  ) {
    if (amount <= 0) return
    val current = getDailyDirectives(uid)
    val ed = prefs.edit()
    var mutated = false
    for (dir in current) {
      if (dir.metric == metric && !dir.claimed) {
        val nextProg =
          if (isAbsolutePeak) {
            kotlin.math.max(dir.progressValue, amount).coerceAtMost(dir.targetValue)
          } else {
            (dir.progressValue + amount).coerceAtMost(dir.targetValue)
          }
        if (nextProg != dir.progressValue) {
          ed.putInt(uidKey("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}${dir.slotIndex}", uid), nextProg)
          mutated = true
        }
      }
    }
    if (mutated) {
      ed.apply()
    }
  }

  fun canRerollDailyDirectiveToday(uid: String? = null): Boolean {
    ensureDailyDirectivesCurrentForToday(uid)
    return !prefs.getBoolean(uidKey(KEY_DAILY_DIRECTIVE_REROLL_USED, uid), false)
  }

  fun rerollDailyDirective(slotIndex: Int, uid: String? = null): Boolean {
    if (slotIndex !in 0..2) return false
    ensureDailyDirectivesCurrentForToday(uid)
    if (!canRerollDailyDirectiveToday(uid)) return false
    val dir = getDailyDirectives(uid).firstOrNull { it.slotIndex == slotIndex } ?: return false
    if (dir.claimed) return false
    val saltKey = uidKey("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}$slotIndex", uid)
    val nextSalt = prefs.getInt(saltKey, 0) + 1
    prefs
      .edit()
      .putInt(saltKey, nextSalt)
      .putInt(uidKey("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}$slotIndex", uid), 0)
      .putBoolean(uidKey(KEY_DAILY_DIRECTIVE_REROLL_USED, uid), true)
      .apply()
    return true
  }

  fun claimDailyDirectiveReward(slotIndex: Int, uid: String? = null): Pair<Long, Int>? {
    if (slotIndex !in 0..2) return null
    val dir = getDailyDirectives(uid).firstOrNull { it.slotIndex == slotIndex } ?: return null
    if (!dir.isComplete || dir.claimed) return null
    val nextShards = getRiftShards(uid) + dir.shardReward
    setRiftShards(nextShards, uid)
    applyResonanceDelta(dir.resonanceReward, uid)
    awardDailyDirectivesXp(120L, uid)
    prefs
      .edit()
      .putBoolean(uidKey("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}$slotIndex", uid), true)
      .apply()
    return dir.shardReward to dir.resonanceReward
  }

  fun isDailySweepBonusClaimed(uid: String? = null): Boolean {
    ensureDailyDirectivesCurrentForToday(uid)
    return prefs.getBoolean(uidKey(KEY_DAILY_SWEEP_CLAIMED, uid), false)
  }

  fun claimDailySweepBonus(uid: String? = null): Pair<Long, Int>? {
    val all = getDailyDirectives(uid)
    if (all.size < 3 || all.any { !it.claimed } || isDailySweepBonusClaimed(uid)) return null
    val sweepShards = 20L
    val sweepRes = 25
    setRiftShards(getRiftShards(uid) + sweepShards, uid)
    applyResonanceDelta(sweepRes, uid)
    awardDailyDirectivesXp(240L, uid)
    prefs.edit().putBoolean(uidKey(KEY_DAILY_SWEEP_CLAIMED, uid), true).apply()
    return sweepShards to sweepRes
  }

  // Adaptive Squadron Tier Kills (1 = SOLO, 2 = 2-Pilot, 3 = 3-Pilot, 4 = 4-Pilot, 5 = 5-Pilot Squadron)
  fun getArmadaTierKills(tierSize: Int, uid: String? = null): Long {
    val clamped = tierSize.coerceIn(1, 5)
    val baseKey = "armada_tier_${clamped}_kills"
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(baseKey, 0L) else 0L
    return prefs.getLong(uidKey(baseKey, uid), fallback)
  }

  fun getArmadaTierBountyPeak(tierSize: Int, uid: String? = null): Long {
    val clamped = tierSize.coerceIn(1, 5)
    val baseKey = "armada_tier_${clamped}_bounty"
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(baseKey, 100L) else 100L
    return prefs.getLong(uidKey(baseKey, uid), fallback)
  }

  fun recordArmadaTierStat(tierSize: Int, addKills: Long, currentBounty: Long, uid: String? = null) {
    val clamped = tierSize.coerceIn(1, 5)
    val killsBaseKey = "armada_tier_${clamped}_kills"
    val bountyBaseKey = "armada_tier_${clamped}_bounty"
    val newKills = getArmadaTierKills(clamped, uid) + addKills
    val newPeak = kotlin.math.max(getArmadaTierBountyPeak(clamped, uid), currentBounty)
    val ed =
      prefs
        .edit()
        .putLong(uidKey(killsBaseKey, uid), newKills)
        .putLong(uidKey(bountyBaseKey, uid), newPeak)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putLong(killsBaseKey, newKills).putLong(bountyBaseKey, newPeak)
    }
    ed.apply()
  }

  fun saveCombatStats(
    pvpKills: Long,
    pvpDeaths: Long,
    pvpBountyPeak: Long,
    allTimeKills: Long,
    allTimeDeaths: Long,
    allTimeBountyPeak: Long,
    convergencesWon: Long,
    hvtEliminations: Long,
    greensCollected: Long,
    uid: String? = null,
  ) {
    val ed =
      prefs
        .edit()
        .putLong(uidKey(KEY_PVP_KILLS, uid), pvpKills)
        .putLong(uidKey(KEY_PVP_DEATHS, uid), pvpDeaths)
        .putLong(uidKey(KEY_PVP_BOUNTY_PEAK, uid), pvpBountyPeak)
        .putLong(uidKey(KEY_ALL_KILLS, uid), allTimeKills)
        .putLong(uidKey(KEY_ALL_DEATHS, uid), allTimeDeaths)
        .putLong(uidKey(KEY_ALL_BOUNTY_PEAK, uid), allTimeBountyPeak)
        .putLong(uidKey(KEY_CONVERGENCES_WON, uid), convergencesWon)
        .putLong(uidKey(KEY_HVT_ELIMINATIONS, uid), hvtEliminations)
        .putLong(uidKey(KEY_GREENS_COLLECTED, uid), greensCollected)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed
        .putLong(KEY_PVP_KILLS, pvpKills)
        .putLong(KEY_PVP_DEATHS, pvpDeaths)
        .putLong(KEY_PVP_BOUNTY_PEAK, pvpBountyPeak)
        .putLong(KEY_ALL_KILLS, allTimeKills)
        .putLong(KEY_ALL_DEATHS, allTimeDeaths)
        .putLong(KEY_ALL_BOUNTY_PEAK, allTimeBountyPeak)
        .putLong(KEY_CONVERGENCES_WON, convergencesWon)
        .putLong(KEY_HVT_ELIMINATIONS, hvtEliminations)
        .putLong(KEY_GREENS_COLLECTED, greensCollected)
    }
    ed.apply()
  }

  private fun isVerifiedRealFriend(entry: FriendPilotEntry): Boolean {
    val cleanUid = entry.uid.trim()
    val cleanCallsign = entry.callsign.trim()
    val cleanTag = entry.syndicateTag.trim().uppercase(Locale.US)
    if (cleanUid.isBlank() || cleanCallsign.length < 2) return false
    if (
      cleanUid.startsWith("friend_custom_", ignoreCase = true) ||
        cleanUid.startsWith("bot_", ignoreCase = true) ||
        cleanUid.startsWith("drifter_", ignoreCase = true) ||
        cleanUid.startsWith("dev_", ignoreCase = true)
    ) {
      return false
    }
    if (cleanTag == "BOT" || cleanTag == "RFT") return false
    if (cleanCallsign.contains("[BOT]", ignoreCase = true)) return false
    if (
      entry.statusText.contains("Sector B4", ignoreCase = true) ||
        entry.statusText.contains("Sector E5", ignoreCase = true)
    ) {
      return false
    }
    return true
  }

  private fun persistVerifiedFriendsList(list: List<FriendPilotEntry>, uid: String? = null) {
    val arr = JSONArray()
    for (f in list) {
      if (!isVerifiedRealFriend(f)) continue
      arr.put(
        JSONObject().apply {
          put("uid", f.uid)
          put("callsign", f.callsign)
          put("syndicateTag", f.syndicateTag)
          put("shipId", f.shipId.coerceIn(1, 10))
          put("statusText", f.statusText)
          put("isOnline", f.isOnline)
          put("currentArmadaName", f.currentArmadaName)
          put("currentArmadaCount", f.currentArmadaCount.coerceIn(1, 5))
          put("bounty", f.bounty.coerceAtLeast(100))
        }
      )
    }
    val json = arr.toString()
    val ed = prefs.edit().putString(uidKey(KEY_CUSTOM_FRIENDS_JSON, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_CUSTOM_FRIENDS_JSON, json)
    }
    ed.apply()
  }

  fun saveVerifiedFriendsList(list: List<FriendPilotEntry>, uid: String? = null) {
    persistVerifiedFriendsList(list, uid)
  }

  fun getFriendsList(uid: String? = null): List<FriendPilotEntry> {
    val fallback =
      if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_CUSTOM_FRIENDS_JSON, "[]") ?: "[]" else "[]"
    val customRaw = prefs.getString(uidKey(KEY_CUSTOM_FRIENDS_JSON, uid), fallback) ?: "[]"
    val verifiedList = mutableListOf<FriendPilotEntry>()
    var purgedStale = false
    try {
      val arr = JSONArray(customRaw)
      for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        val entry =
          FriendPilotEntry(
            uid = obj.optString("uid", "").trim(),
            callsign = obj.optString("callsign", "").trim(),
            syndicateTag = sanitizeSyndicateTag(obj.optString("syndicateTag", "")),
            shipId = obj.optInt("shipId", 1).coerceIn(1, 10),
            statusText = obj.optString("statusText", "Verified Sworn Pilot"),
            isOnline = obj.optBoolean("isOnline", false),
            currentArmadaName = obj.optString("currentArmadaName", "").take(14),
            currentArmadaCount = obj.optInt("currentArmadaCount", 1).coerceIn(1, 5),
            bounty = obj.optInt("bounty", 100).coerceAtLeast(100),
          )
        if (isVerifiedRealFriend(entry) && verifiedList.none { it.uid == entry.uid }) {
          verifiedList.add(entry)
        } else {
          purgedStale = true
        }
      }
    } catch (_: Exception) {}

    if (purgedStale) {
      persistVerifiedFriendsList(verifiedList, uid)
    }
    return verifiedList
  }

  fun saveVerifiedFriendPilot(entry: FriendPilotEntry, uid: String? = null) {
    if (!isVerifiedRealFriend(entry)) return
    val current = getFriendsList(uid).toMutableList()
    val existingIdx =
      current.indexOfFirst {
        it.uid == entry.uid || it.callsign.equals(entry.callsign, ignoreCase = true)
      }
    if (existingIdx >= 0) {
      current[existingIdx] = entry
    } else {
      current.add(entry)
    }
    persistVerifiedFriendsList(current, uid)
  }

  fun removeFriendPilot(uidOrCallsign: String, uid: String? = null) {
    val clean = uidOrCallsign.trim()
    if (clean.isEmpty()) return
    val remaining =
      getFriendsList(uid).filterNot {
        it.uid == clean || it.callsign.equals(clean, ignoreCase = true)
      }
    persistVerifiedFriendsList(remaining, uid)
  }

  fun removeFriend(uidOrCallsign: String, uid: String? = null) {
    removeFriendPilot(uidOrCallsign, uid)
  }

  /**
   * Returns an already-verified Sworn Pilot friend matching [rawCallsign], or null.
   * Never fabricates fake local pilots; new pilot discovery goes through Firestore lookup.
   */
  fun addFriendByCallsign(rawCallsign: String, uid: String? = null): FriendPilotEntry? {
    val clean =
      rawCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    if (clean.length < 2 || UgcModeration.containsProfanity(clean)) return null
    return getFriendsList(uid).firstOrNull { it.callsign.equals(clean, ignoreCase = true) }
  }

  fun getAllSyndicates(): List<SyndicateInfo> {
    val customRaw = prefs.getString(KEY_CUSTOM_SYNDICATES_JSON, "[]") ?: "[]"
    val dedupedByTag = linkedMapOf<String, SyndicateInfo>()
    var purgedStaleEntries = false
    try {
      val arr = JSONArray(customRaw)
      for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        val parsedTag = sanitizeSyndicateTag(obj.optString("tag", ""))
        val parsedOwner = obj.optString("ownerId", "").trim()
        val syn =
          SyndicateInfo(
            id = obj.optString("id", "syn_custom_$i"),
            ownerId = parsedOwner,
            tag = parsedTag,
            name = obj.optString("name", "$parsedTag Syndicate").trim(),
            foundryOrigin = obj.optString("foundryOrigin", "Player Founded Syndicate"),
            motto = obj.optString("motto", "Forged in the Convergence"),
            memberCount = obj.optInt("memberCount", 1).coerceAtLeast(1),
            combinedBounty = obj.optLong("combinedBounty", 100L).coerceAtLeast(100L),
            isCustom = obj.optBoolean("isCustom", false),
          )
        if (isHumanFoundedSyndicateRecord(syn)) {
          val existing = dedupedByTag[parsedTag]
          if (existing == null) {
            dedupedByTag[parsedTag] = syn
          } else {
            purgedStaleEntries = true
            dedupedByTag[parsedTag] =
              existing.copy(
                memberCount = kotlin.math.max(existing.memberCount, syn.memberCount),
                combinedBounty = kotlin.math.max(existing.combinedBounty, syn.combinedBounty),
              )
          }
        } else {
          purgedStaleEntries = true
        }
      }
    } catch (_: Exception) {}

    val cleanedList = dedupedByTag.values.toList()
    if (purgedStaleEntries) {
      persistSyndicatesJson(cleanedList)
    }
    return cleanedList
  }

  private fun persistSyndicatesJson(list: Collection<SyndicateInfo>) {
    val dedupedByTag = linkedMapOf<String, SyndicateInfo>()
    for (syn in list) {
      val cleanTag = sanitizeSyndicateTag(syn.tag)
      val normalized = syn.copy(tag = cleanTag)
      if (!isHumanFoundedSyndicateRecord(normalized)) continue
      val existing = dedupedByTag[cleanTag]
      dedupedByTag[cleanTag] =
        if (existing != null) {
          normalized.copy(
            memberCount = kotlin.math.max(existing.memberCount, normalized.memberCount),
            combinedBounty = kotlin.math.max(existing.combinedBounty, normalized.combinedBounty),
          )
        } else {
          normalized
        }
    }
    val arr = JSONArray()
    for (syn in dedupedByTag.values) {
      arr.put(
        JSONObject().apply {
          put("id", syn.id)
          put("ownerId", syn.ownerId)
          put("tag", syn.tag)
          put("name", syn.name)
          put("foundryOrigin", syn.foundryOrigin)
          put("motto", syn.motto)
          put("memberCount", syn.memberCount)
          put("combinedBounty", syn.combinedBounty)
          put("isCustom", true)
        }
      )
    }
    prefs.edit().putString(KEY_CUSTOM_SYNDICATES_JSON, arr.toString()).apply()
  }

  fun getSyndicatesList(): List<SyndicateInfo> = getAllSyndicates()

  fun mergeCloudSyndicates(cloudSyndicates: List<SyndicateInfo>) {
    val mergedByTag = linkedMapOf<String, SyndicateInfo>()
    for (local in getAllSyndicates()) {
      if (isHumanFoundedSyndicateRecord(local)) {
        mergedByTag[local.tag.uppercase(Locale.US)] = local
      }
    }
    for (cloud in cloudSyndicates) {
      val cleanTag = sanitizeSyndicateTag(cloud.tag)
      val normalized =
        cloud.copy(
          id = cloud.id.ifBlank { "syn_cloud_$cleanTag" },
          tag = cleanTag,
          isCustom = cloud.isCustom,
        )
      if (isHumanFoundedSyndicateRecord(normalized)) {
        val existing = mergedByTag[cleanTag]
        mergedByTag[cleanTag] =
          if (existing != null) {
            normalized.copy(
              memberCount = kotlin.math.max(existing.memberCount, normalized.memberCount),
              combinedBounty = kotlin.math.max(existing.combinedBounty, normalized.combinedBounty),
            )
          } else {
            normalized
          }
      }
    }
    persistSyndicatesJson(mergedByTag.values)
  }

  fun createCustomSyndicate(
    tag: String,
    name: String,
    motto: String,
    ownerUid: String = "",
  ): Result<SyndicateInfo> {
    val cleanOwner = ownerUid.trim()
    if (
      isGuestBypassEnabled() ||
        cleanOwner.isEmpty() ||
        cleanOwner.startsWith("dev_") ||
        cleanOwner.startsWith("drifter_") ||
        cleanOwner.startsWith("guest_") ||
        cleanOwner.startsWith("bot_")
    ) {
      return Result.failure(
        IllegalStateException("Only Google-authenticated Sworn Pilots can found Syndicates.")
      )
    }
    val now = System.currentTimeMillis()
    val remainingDays = getRemainingSyndicateLockDays(nowMs = now, uid = cleanOwner)
    if (remainingDays > 0) {
      return Result.failure(
        IllegalStateException(
          "15-Day Syndicate Lock active (${getRemainingSyndicateLockFormatted(nowMs = now, uid = cleanOwner)} remaining)."
        )
      )
    }

    val rawCleanedTag = tag.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "")
    if (rawCleanedTag in NON_PLAYER_SYNDICATE_TAGS) {
      return Result.failure(IllegalArgumentException("[$rawCleanedTag] is a reserved system tag."))
    }
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.length !in 1..3) {
      return Result.failure(IllegalArgumentException("Syndicate Tag must be 1 to 3 characters."))
    }
    if (cleanTag in NON_PLAYER_SYNDICATE_TAGS) {
      return Result.failure(IllegalArgumentException("[$cleanTag] is a reserved system tag."))
    }
    if (UgcModeration.containsProfanity(cleanTag)) {
      return Result.failure(IllegalArgumentException("Syndicate Tag contains prohibited language."))
    }
    val cleanName = name.trim().replace(Regex("[^a-zA-Z0-9 _\\-]"), "").take(26)
    if (cleanName.length < 3 || isGhostSyndicateName(cleanName)) {
      return Result.failure(IllegalArgumentException("Syndicate Name must be a unique 3+ character name."))
    }
    if (UgcModeration.containsProfanity(cleanName)) {
      return Result.failure(IllegalArgumentException("Syndicate Name contains prohibited language."))
    }

    val existing = getAllSyndicates()
    if (existing.any { it.tag.equals(cleanTag, ignoreCase = true) }) {
      return Result.failure(IllegalArgumentException("Tag [$cleanTag] is already registered."))
    }

    val cleanMotto =
      UgcModeration.sanitizeUgcText(motto.trim().take(60)).ifEmpty { "Forged in the RIFT Convergence" }

    val newSyndicate =
      SyndicateInfo(
        id = "syn_custom_$now",
        ownerId = cleanOwner,
        tag = cleanTag,
        name = cleanName,
        foundryOrigin = "Sworn Pilot Syndicate",
        motto = cleanMotto,
        memberCount = 1,
        combinedBounty = getAllTimeBountyPeak(cleanOwner).coerceAtLeast(100L),
        isCustom = true,
      )

    persistSyndicatesJson(existing + newSyndicate)
    joinOfficialSyndicate(cleanTag, cleanName, apply15DayLock = true, role = "Founder / Commander", uid = cleanOwner)
    return Result.success(newSyndicate)
  }

  fun getSyndicateCrestJson(tag: String = getSyndicateTag()): String? {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return null
    return prefs.getString("${KEY_SYNDICATE_CREST_PREFIX}$cleanTag", null)?.takeIf { it.isNotBlank() }
  }

  fun setSyndicateCrestJson(tag: String, crestJson: String) {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return
    if (crestJson.isBlank()) return
    prefs.edit().putString("${KEY_SYNDICATE_CREST_PREFIX}$cleanTag", crestJson.trim()).apply()
  }

  fun isSyndicateInviteOnly(tag: String = getSyndicateTag()): Boolean {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return false
    return prefs.getBoolean("${KEY_SYNDICATE_INVITE_ONLY_PREFIX}$cleanTag", false)
  }

  fun setSyndicateInviteOnly(tag: String, inviteOnly: Boolean) {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return
    prefs.edit().putBoolean("${KEY_SYNDICATE_INVITE_ONLY_PREFIX}$cleanTag", inviteOnly).apply()
  }

  fun getSyndicateOfficers(tag: String = getSyndicateTag()): Set<String> {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return emptySet()
    val raw = prefs.getString("${KEY_SYNDICATE_OFFICERS_PREFIX}$cleanTag", "") ?: ""
    return raw.split(",").map { it.trim().uppercase(Locale.US) }.filter { it.isNotEmpty() }.toSet()
  }

  fun toggleSyndicateOfficer(tag: String, callsign: String): Boolean {
    val cleanTag = sanitizeSyndicateTag(tag)
    val cleanCallsign = callsign.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
    if (cleanTag.isEmpty() || cleanCallsign.isEmpty()) return false
    val current = getSyndicateOfficers(cleanTag).toMutableSet()
    val nowOfficer =
      if (current.any { it.equals(cleanCallsign, ignoreCase = true) }) {
        current.removeAll { it.equals(cleanCallsign, ignoreCase = true) }
        false
      } else {
        current.add(cleanCallsign)
        true
      }
    prefs.edit().putString("${KEY_SYNDICATE_OFFICERS_PREFIX}$cleanTag", current.take(10).joinToString(",")).apply()
    return nowOfficer
  }

  fun getKickedSyndicateMembers(tag: String = getSyndicateTag()): Set<String> {
    val cleanTag = sanitizeSyndicateTag(tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return emptySet()
    val raw = prefs.getString("syndicate_kicked_members_$cleanTag", "") ?: ""
    return raw.split(",").map { it.trim().uppercase(Locale.US) }.filter { it.isNotEmpty() }.toSet()
  }

  fun kickSyndicateMember(tag: String, callsign: String) {
    val cleanTag = sanitizeSyndicateTag(tag)
    val cleanCallsign = callsign.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
    if (cleanTag.isEmpty() || cleanCallsign.isEmpty()) return
    val officers = getSyndicateOfficers(cleanTag).filterNot { it.equals(cleanCallsign, ignoreCase = true) }
    val kicked = (getKickedSyndicateMembers(cleanTag) + cleanCallsign).take(30)
    prefs
      .edit()
      .putString("${KEY_SYNDICATE_OFFICERS_PREFIX}$cleanTag", officers.joinToString(","))
      .putString("syndicate_kicked_members_$cleanTag", kicked.joinToString(","))
      .apply()
    revokeGuestFromSyndicateChannels(cleanTag, cleanCallsign)
  }

  fun mergeCloudSyndicateMeta(meta: CloudSyndicateMeta) {
    val cleanTag = sanitizeSyndicateTag(meta.tag)
    if (cleanTag.isEmpty() || cleanTag in NON_PLAYER_SYNDICATE_TAGS) return
    if (meta.customChannels.isNotEmpty()) {
      setSyndicateCustomChannels(cleanTag, meta.customChannels)
    }
    val sanitizedGuests =
      meta.invitedGuests
        .map { it.trim().take(20) }
        .filter { it.isNotEmpty() && !it.startsWith("__") }
    val sanitizedOfficers =
      meta.officerCallsigns
        .map { it.trim().uppercase(Locale.US).take(14) }
        .filter { it.isNotEmpty() }
    prefs
      .edit()
      .putString("${KEY_SYNDICATE_GUESTS_PREFIX}$cleanTag", sanitizedGuests.joinToString(","))
      .putBoolean("${KEY_SYNDICATE_INVITE_ONLY_PREFIX}$cleanTag", meta.inviteOnly)
      .putString("${KEY_SYNDICATE_OFFICERS_PREFIX}$cleanTag", sanitizedOfficers.joinToString(","))
      .apply()
    if (meta.crestJson.isNotBlank()) {
      setSyndicateCrestJson(cleanTag, meta.crestJson)
    }
  }

  fun getAllTimePeakBountySnapshot(uid: String? = null): PeakBountyRunSnapshot? {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_ALL_TIME_PEAK_SNAPSHOT, null) else null
    val raw = prefs.getString(uidKey(KEY_ALL_TIME_PEAK_SNAPSHOT, uid), fallback)
    return PeakBountyRunSnapshot.fromJsonString(raw)
  }

  fun saveAllTimePeakBountySnapshot(snapshot: PeakBountyRunSnapshot, uid: String? = null) {
    val json = snapshot.toJsonString()
    val ed = prefs.edit().putString(uidKey(KEY_ALL_TIME_PEAK_SNAPSHOT, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_ALL_TIME_PEAK_SNAPSHOT, json)
    }
    ed.apply()
  }

  fun getPvpPeakBountySnapshot(uid: String? = null): PeakBountyRunSnapshot? {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_PVP_PEAK_SNAPSHOT, null) else null
    val raw = prefs.getString(uidKey(KEY_PVP_PEAK_SNAPSHOT, uid), fallback)
    return PeakBountyRunSnapshot.fromJsonString(raw)
  }

  fun savePvpPeakBountySnapshot(snapshot: PeakBountyRunSnapshot, uid: String? = null) {
    val json = snapshot.toJsonString()
    val ed = prefs.edit().putString(uidKey(KEY_PVP_PEAK_SNAPSHOT, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_PVP_PEAK_SNAPSHOT, json)
    }
    ed.apply()
  }

  /**
   * Evaluates a completed (or live milestone) life snapshot against historical All-Time and PvP-Only
   * peak bounty snapshots, saving whenever it sets or updates the record (including Executioner telemetry on death).
   */
  fun maybeRecordPeakBountySnapshot(
    snapshot: PeakBountyRunSnapshot,
    hadPvp: Boolean,
    isFinalizedLifeEnd: Boolean = true,
    uid: String? = null,
  ) {
    val existingAll = getAllTimePeakBountySnapshot(uid)
    val shouldSaveAll =
      existingAll == null ||
        snapshot.bountyReached > existingAll.bountyReached ||
        (isFinalizedLifeEnd &&
          snapshot.bountyReached == existingAll.bountyReached &&
          existingAll.executioner.killerCallsign.isBlank() &&
          !existingAll.executioner.survivedToConvergence)
    if (shouldSaveAll) {
      saveAllTimePeakBountySnapshot(snapshot, uid)
    }

    if (hadPvp || snapshot.pvpKills > 0) {
      val existingPvp = getPvpPeakBountySnapshot(uid)
      val shouldSavePvp =
        existingPvp == null ||
          snapshot.bountyReached > existingPvp.bountyReached ||
          (isFinalizedLifeEnd &&
            snapshot.bountyReached == existingPvp.bountyReached &&
            existingPvp.executioner.killerCallsign.isBlank() &&
            !existingPvp.executioner.survivedToConvergence)
      if (shouldSavePvp) {
        savePvpPeakBountySnapshot(snapshot, uid)
      }
    }
  }

  fun getSyndicateServiceHistory(uid: String? = null): List<SyndicateServiceEntry> {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getString(KEY_SYNDICATE_HISTORY_JSON, null) else null
    val raw = prefs.getString(uidKey(KEY_SYNDICATE_HISTORY_JSON, uid), fallback)
    val parsed = mutableListOf<SyndicateServiceEntry>()
    var mutated = false
    if (!raw.isNullOrBlank()) {
      try {
        val arr = JSONArray(raw)
        for (i in 0 until arr.length()) {
          val entry = SyndicateServiceEntry.fromJson(arr.getJSONObject(i))
          val cleanTag = sanitizeSyndicateTag(entry.syndicateTag)
          val cleanName = if (cleanTag.isEmpty() || isGhostSyndicateName(entry.syndicateName)) "Unaffiliated" else entry.syndicateName
          val normalized =
            if (cleanTag != entry.syndicateTag || cleanName != entry.syndicateName) {
              mutated = true
              entry.copy(syndicateTag = cleanTag, syndicateName = cleanName)
            } else {
              entry
            }
          parsed.add(normalized)
        }
      } catch (_: Exception) {}
    }
    if (mutated && parsed.isNotEmpty()) {
      saveSyndicateServiceHistory(parsed, uid)
    }
    if (parsed.isEmpty()) {
      val currentTag = getSyndicateTag(uid)
      val currentName = getSyndicateName(uid)
      val isCustomFounder =
        currentTag.isNotEmpty() &&
          getAllSyndicates().any {
            it.isCustom &&
              it.tag.equals(currentTag, ignoreCase = true) &&
              (uid.isNullOrBlank() || it.ownerId.isBlank() || it.ownerId == uid)
          }
      val commissionFallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_FIRST_COMMISSION_MS, 0L) else 0L
      val joinedMs =
        prefs.getLong(uidKey(KEY_FIRST_COMMISSION_MS, uid), commissionFallback).let { existingMs ->
          if (existingMs > 0L) {
            existingMs
          } else {
            val now = System.currentTimeMillis()
            val ed = prefs.edit().putLong(uidKey(KEY_FIRST_COMMISSION_MS, uid), now)
            if (canUseLegacyUnscopedFallback(uid)) {
              ed.putLong(KEY_FIRST_COMMISSION_MS, now)
            }
            ed.apply()
            now
          }
        }
      val seed =
        SyndicateServiceEntry(
          syndicateTag = currentTag,
          syndicateName = currentName,
          role = if (isCustomFounder) "Founder / Commander" else "Pilot",
          joinedTimestamp = joinedMs,
          leftTimestamp = 0L,
          totalKills = getAllTimeKills(uid),
          peakBountyAchieved = getAllTimeBountyPeak(uid),
          publicGameWins = getConvergencesWon(uid),
        )
      saveSyndicateServiceHistory(listOf(seed), uid)
      return listOf(seed)
    }
    return parsed
  }

  fun saveSyndicateServiceHistory(entries: List<SyndicateServiceEntry>, uid: String? = null) {
    val arr = JSONArray()
    entries.forEach { arr.put(it.toJson()) }
    val json = arr.toString()
    val ed = prefs.edit().putString(uidKey(KEY_SYNDICATE_HISTORY_JSON, uid), json)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putString(KEY_SYNDICATE_HISTORY_JSON, json)
    }
    ed.apply()
  }

  private fun appendSyndicateServiceTransition(
    newTag: String,
    newName: String,
    newRole: String,
    nowMs: Long = System.currentTimeMillis(),
    uid: String? = null,
  ) {
    val currentList = getSyndicateServiceHistory(uid).toMutableList()
    val activeIdx = currentList.indexOfLast { it.leftTimestamp <= 0L }
    if (activeIdx >= 0) {
      val active = currentList[activeIdx]
      if (active.syndicateTag.equals(newTag, ignoreCase = true) && active.role == newRole) {
        return
      }
      currentList[activeIdx] = active.copy(leftTimestamp = nowMs)
    }
    currentList.add(
      SyndicateServiceEntry(
        syndicateTag = newTag,
        syndicateName = newName,
        role = newRole,
        joinedTimestamp = nowMs,
        leftTimestamp = 0L,
        totalKills = 0L,
        peakBountyAchieved = 100L,
        publicGameWins = 0L,
      )
    )
    saveSyndicateServiceHistory(currentList, uid)
  }

  fun recordSyndicateContribution(
    addKills: Long = 0L,
    currentBounty: Long = 100L,
    addPublicWins: Long = 0L,
    uid: String? = null,
  ) {
    val currentList = getSyndicateServiceHistory(uid).toMutableList()
    val activeIdx = currentList.indexOfLast { it.leftTimestamp <= 0L }
    if (activeIdx >= 0) {
      val active = currentList[activeIdx]
      currentList[activeIdx] =
        active.copy(
          totalKills = (active.totalKills + addKills).coerceAtLeast(0L),
          peakBountyAchieved = kotlin.math.max(active.peakBountyAchieved, currentBounty),
          publicGameWins = (active.publicGameWins + addPublicWins).coerceAtLeast(0L),
        )
      saveSyndicateServiceHistory(currentList, uid)
    }
  }

  fun getPlayfieldTextScale(): Float {
    val fallback = prefs.getFloat(KEY_PLAYFIELD_TEXT_SCALE, 1.0f)
    return userSettingsPrefs.getFloat(KEY_PLAYFIELD_TEXT_SCALE, fallback).coerceIn(0.75f, 1.75f)
  }

  fun setPlayfieldTextScale(scale: Float) {
    val clamped = scale.coerceIn(0.75f, 1.75f)
    userSettingsPrefs.edit().putFloat(KEY_PLAYFIELD_TEXT_SCALE, clamped).apply()
  }

  fun getLastSeenChangelogBuild(): Int = userSettingsPrefs.getInt(KEY_LAST_SEEN_CHANGELOG_BUILD, 0)

  fun setLastSeenChangelogBuild(buildNumber: Int) {
    userSettingsPrefs.edit().putInt(KEY_LAST_SEEN_CHANGELOG_BUILD, buildNumber).apply()
  }

  fun getBlockedPilotUids(): Set<String> {
    val raw = prefs.getString(KEY_BLOCKED_PILOT_UIDS, "") ?: ""
    return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
  }

  fun blockPilot(uid: String) {
    if (uid.isBlank()) return
    val next = getBlockedPilotUids() + uid.trim()
    prefs.edit().putString(KEY_BLOCKED_PILOT_UIDS, next.joinToString(",")).apply()
  }

  fun unblockPilot(uid: String) {
    val next = getBlockedPilotUids() - uid.trim()
    prefs.edit().putString(KEY_BLOCKED_PILOT_UIDS, next.joinToString(",")).apply()
  }

  fun reportPilot(uid: String, callsign: String, reason: String = "In-Game Comms / Conduct"): Int {
    val raw = prefs.getString(KEY_REPORTED_PILOTS_JSON, "[]") ?: "[]"
    val arr =
      try {
        JSONArray(raw)
      } catch (_: Exception) {
        JSONArray()
      }
    arr.put(
      JSONObject().apply {
        put("uid", uid)
        put("callsign", callsign)
        put("reason", reason)
        put("timestampMs", System.currentTimeMillis())
      }
    )
    prefs.edit().putString(KEY_REPORTED_PILOTS_JSON, arr.toString()).apply()
    return arr.length()
  }

  /**
   * Returns up to 5 private custom channels for [syndicateTag], always starting with "#general" at index 0.
   * Defaults to listOf("#general", "#tactics", "#war-room").
   */
  fun getSyndicateCustomChannels(syndicateTag: String = getSyndicateTag()): List<String> {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    if (cleanTag.isEmpty() || cleanTag == "SOLO") {
      return listOf("#general", "#tactics", "#war-room")
    }
    val raw = prefs.getString("${KEY_SYNDICATE_CHANNELS_PREFIX}$cleanTag", null)
    if (raw.isNullOrBlank()) {
      return listOf("#general", "#tactics", "#war-room")
    }
    val parsed = mutableListOf<String>()
    try {
      val arr = JSONArray(raw)
      for (i in 0 until arr.length()) {
        val ch = normalizeChannelName(arr.optString(i, ""))
        if (ch.isNotEmpty() && parsed.none { it.equals(ch, ignoreCase = true) }) {
          parsed.add(ch)
        }
      }
    } catch (_: Exception) {}
    parsed.removeAll { it.equals("#general", ignoreCase = true) }
    parsed.add(0, "#general")
    return parsed.take(5)
  }

  /**
   * Saves up to 5 clean `#channel-name` strings for [syndicateTag], always keeping `"#general"` at index 0.
   */
  fun setSyndicateCustomChannels(syndicateTag: String, channels: List<String>) {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    if (cleanTag.isEmpty()) return
    val sanitized = mutableListOf("#general")
    for (raw in channels) {
      val norm = normalizeChannelName(raw)
      if (norm.isNotEmpty() && sanitized.none { it.equals(norm, ignoreCase = true) }) {
        sanitized.add(norm)
      }
      if (sanitized.size >= 5) break
    }
    val arr = JSONArray()
    sanitized.forEach { arr.put(it) }
    prefs.edit().putString("${KEY_SYNDICATE_CHANNELS_PREFIX}$cleanTag", arr.toString()).apply()
  }

  private fun normalizeChannelName(raw: String): String {
    val stripped =
      raw
        .trim()
        .lowercase(Locale.US)
        .removePrefix("#")
        .replace(Regex("[^a-z0-9_-]"), "-")
        .replace(Regex("-+"), "-")
        .trim('-')
        .take(18)
    return if (stripped.isEmpty()) "" else "#$stripped"
  }

  fun getSyndicateInvitedGuests(syndicateTag: String = getSyndicateTag()): Set<String> {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    if (cleanTag.isEmpty() || cleanTag == "SOLO") return emptySet()
    val raw = prefs.getString("${KEY_SYNDICATE_GUESTS_PREFIX}$cleanTag", "") ?: ""
    return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("__") }.toSet()
  }

  fun inviteGuestToSyndicateChannels(syndicateTag: String, guestCallsign: String) {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    val cleanGuest = guestCallsign.trim().take(20)
    if (cleanTag.isEmpty() || cleanTag == "SOLO" || cleanGuest.isEmpty()) return
    val existing = getSyndicateInvitedGuests(cleanTag).toMutableList()
    if (existing.none { it.equals(cleanGuest, ignoreCase = true) }) {
      existing.add(cleanGuest)
      prefs.edit().putString("${KEY_SYNDICATE_GUESTS_PREFIX}$cleanTag", existing.joinToString(",")).apply()
    }
  }

  fun revokeGuestFromSyndicateChannels(syndicateTag: String, guestCallsign: String) {
    val cleanTag = syndicateTag.trim().uppercase(Locale.US)
    val cleanGuest = guestCallsign.trim()
    if (cleanTag.isEmpty() || cleanGuest.isEmpty()) return
    val remaining =
      getSyndicateInvitedGuests(cleanTag).filterNot { it.equals(cleanGuest, ignoreCase = true) }
    prefs.edit().putString("${KEY_SYNDICATE_GUESTS_PREFIX}$cleanTag", remaining.joinToString(",")).apply()
  }

  fun canAccessSyndicateChannels(
    pilotSyndicateTag: String,
    pilotCallsign: String,
    targetSyndicateTag: String,
  ): Boolean {
    if (isGuestBypassEnabled()) return false
    val targetClean = sanitizeSyndicateTag(targetSyndicateTag)
    if (targetClean.isEmpty() || targetClean in NON_PLAYER_SYNDICATE_TAGS) return false
    val pilotClean = sanitizeSyndicateTag(pilotSyndicateTag)
    if (pilotClean == targetClean) return true
    return getSyndicateInvitedGuests(targetClean).any {
      it.equals(pilotCallsign.trim(), ignoreCase = true)
    }
  }

  fun getSyndicateWarRecord(tag: String = getSyndicateTag()): SyndicateWarRecord {
    val cleanTag = tag.trim().uppercase(Locale.US).ifEmpty { "SOLO" }
    val raw = prefs.getString(KEY_SYNDICATE_WAR_RECORDS_JSON, "{}") ?: "{}"
    try {
      val root = JSONObject(raw)
      val obj = root.optJSONObject(cleanTag)
      if (obj != null) {
        return SyndicateWarRecord.fromJson(cleanTag, obj)
      }
    } catch (_: Exception) {}
    return SyndicateWarRecord(cleanTag, warTrophies = 1000, warWins = 0, warLosses = 0, warStreak = 0)
  }

  fun recordSyndicateWarOutcome(
    tag: String = getSyndicateTag(),
    won: Boolean,
    trophyDelta: Int = if (won) 25 else -15,
  ): SyndicateWarRecord {
    val cleanTag = tag.trim().uppercase(Locale.US).ifEmpty { "SOLO" }
    val current = getSyndicateWarRecord(cleanTag)
    val signedDelta = if (won) kotlin.math.abs(trophyDelta) else -kotlin.math.abs(trophyDelta)
    val updated =
      SyndicateWarRecord(
        tag = cleanTag,
        warTrophies = (current.warTrophies + signedDelta).coerceAtLeast(0),
        warWins = current.warWins + (if (won) 1 else 0),
        warLosses = current.warLosses + (if (won) 0 else 1),
        warStreak = if (won) current.warStreak + 1 else 0,
      )
    val raw = prefs.getString(KEY_SYNDICATE_WAR_RECORDS_JSON, "{}") ?: "{}"
    val root =
      try {
        JSONObject(raw)
      } catch (_: Exception) {
        JSONObject()
      }
    root.put(cleanTag, updated.toJson())
    prefs.edit().putString(KEY_SYNDICATE_WAR_RECORDS_JSON, root.toString()).apply()
    return updated
  }

  /**
   * Master Fresh-Start Wipe:
   * Clears all combat stats, 5 XP sources, peak snapshots, Squadron tiers, active Squadron,
   * custom friends, custom Syndicates, Syndicate service history, custom Syndicate channels/guests/crests,
   * Syndicate War Trophy records, and custom modular ship slots (Frame A..E) while resetting Rift Shards
   * to RiftBillingManager.effectiveShardBalance(150L).
   * Preserves Sworn Pilot callsigns and all user audio/BPM/Music Forge preferences in userSettingsPrefs.
   */
  private fun unscopedLegacyPilotKeys(): Set<String> {
    val keys = linkedSetOf(
      KEY_SYNDICATE_TAG,
      KEY_SYNDICATE_NAME,
      KEY_SYNDICATE_LOCK_UNTIL_MS,
      KEY_ARMADA_NAME,
      KEY_CUSTOM_FRIENDS_JSON,
      KEY_SHIP_ID,
      KEY_MODE,
      KEY_SYNDICATE_WAR_RECORDS_JSON,
      KEY_PVP_KILLS,
      KEY_PVP_DEATHS,
      KEY_PVP_BOUNTY_PEAK,
      KEY_ALL_KILLS,
      KEY_ALL_DEATHS,
      KEY_ALL_BOUNTY_PEAK,
      KEY_CONVERGENCES_WON,
      KEY_HVT_ELIMINATIONS,
      KEY_GREENS_COLLECTED,
      KEY_XP_BUFFS,
      KEY_XP_DAMAGE,
      KEY_XP_ACCURACY,
      KEY_XP_BOUNTY_EARNED,
      KEY_XP_BOUNTY_KILLED,
      KEY_RIFT_SHARDS,
      KEY_HIGHEST_MILESTONE_LVL,
      KEY_SPENT_CUSTOM_POINTS,
      KEY_UNLOCKED_EXTRA_SLOTS,
      KEY_AI_DESIGN_TOKENS,
      KEY_ACTIVE_CUSTOM_SLOT_ID,
      KEY_SLOT_B_UNLOCKED,
      KEY_SLOT_C_UNLOCKED,
      KEY_SLOT_D_UNLOCKED,
      KEY_SLOT_E_UNLOCKED,
      KEY_ALL_TIME_PEAK_SNAPSHOT,
      KEY_PVP_PEAK_SNAPSHOT,
      KEY_SYNDICATE_HISTORY_JSON,
      KEY_FIRST_COMMISSION_MS,
      KEY_LIVE_RESONANCE,
      KEY_PEAK_RESONANCE,
      KEY_RESONANCE_MIGRATED,
      KEY_SHIP_RESONANCE_MIGRATED,
      KEY_DAILY_DIRECTIVES_UTC_DAY,
      KEY_DAILY_DIRECTIVE_REROLL_USED,
      KEY_DAILY_SWEEP_CLAIMED,
      KEY_SWORN_PRACTICE_TUTORIAL_DONE,
      KEY_RECENT_SHIP_LIVES_JSON,
      KEY_MATCHES_PLAYED,
      KEY_MATCHES_LOST,
      KEY_CAREER_ASSISTS,
      KEY_CAREER_SHOTS_FIRED,
      KEY_CAREER_SHOTS_HIT,
      KEY_RIFT_CAPTURES,
      KEY_PROG_UPDATED_AT_MS,
      KEY_CONDUIT_RESONANCE_PERMISSION_COMPLETED,
      KEY_CONDUIT_ACTIVE_MISSION_NUMBER,
      "cosmetic_unlocked_FRAME_SLOT_PURCHASE_2",
      "cosmetic_equipped_HULL_TRIM",
      "cosmetic_equipped_KILL_FINISHER",
      "cosmetic_equipped_WARP_SIGNATURE",
      "cosmetic_equipped_HVT_HALO",
    )
    for (m in 1..CONDUIT_MISSIONS.size) {
      keys.add("${KEY_CONDUIT_MISSION_COMPLETED_PREFIX}$m")
    }
    for (slot in 0..2) {
      keys.add("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}$slot")
      keys.add("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}$slot")
      keys.add("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}$slot")
    }
    for (tier in 1..5) {
      keys.add("armada_tier_${tier}_kills")
      keys.add("armada_tier_${tier}_bounty")
    }
    for (skinId in 0..5) {
      keys.add("cosmetic_unlocked_HULL_TRIM_$skinId")
      keys.add("cosmetic_unlocked_SHIP_SKIN_PURCHASE_$skinId")
    }
    for (finId in 0..5) {
      keys.add("cosmetic_unlocked_KILL_FINISHER_$finId")
    }
    for (styleId in 0..4) {
      keys.add("cosmetic_unlocked_WARP_SIGNATURE_$styleId")
      keys.add("cosmetic_unlocked_HVT_HALO_$styleId")
    }
    for (shipId in 1..10) {
      keys.add("${KEY_SHIP_KILLS_PREFIX}$shipId")
      keys.add("${KEY_SHIP_DEATHS_PREFIX}$shipId")
      for (cat in listOf("HULL_TRIM", "KILL_FINISHER", "HVT_HALO")) {
        keys.add("cosmetic_ship_${shipId}_equipped_$cat")
      }
      for (skinId in 1..5) {
        keys.add("cosmetic_ship_${shipId}_HULL_TRIM_$skinId")
      }
      for (finId in 1..5) {
        keys.add("cosmetic_ship_${shipId}_KILL_FINISHER_$finId")
      }
      for (haloId in 1..4) {
        keys.add("cosmetic_ship_${shipId}_HVT_HALO_$haloId")
      }
      keys.add(shipResonanceBaseKey(shipId))
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_lives")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_total")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_last")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_max")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_min")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_pilot_best")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_lives")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_total")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_last")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_max")
      keys.add("${KEY_SHIP_SURVIVAL_PREFIX}${shipId}_bot_best")
      keys.add("ship_survival_${shipId}_pilot_lives")
      keys.add("ship_survival_${shipId}_pilot_sec")
      keys.add("ship_survival_${shipId}_pilot_last")
      keys.add("ship_survival_${shipId}_pilot_max")
      keys.add("ship_survival_${shipId}_pilot_min")
      keys.add("ship_survival_${shipId}_bot_lives")
      keys.add("ship_survival_${shipId}_bot_sec")
      keys.add("ship_survival_${shipId}_bot_last")
      keys.add("ship_survival_${shipId}_bot_max")
    }
    keys.add("${KEY_SHIP_SURVIVAL_PREFIX}overall_lives")
    keys.add("${KEY_SHIP_SURVIVAL_PREFIX}overall_total")
    keys.add("${KEY_SHIP_SURVIVAL_PREFIX}overall_last")
    keys.add("${KEY_SHIP_SURVIVAL_PREFIX}overall_max")
    keys.add("ship_survival_overall_pilot_lives")
    keys.add("ship_survival_overall_pilot_sec")
    keys.add("ship_survival_overall_bot_lives")
    keys.add("ship_survival_overall_bot_sec")
    for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
      keys.add("${KEY_CUSTOM_SLOT_PREFIX}_$slotId")
      keys.add("${KEY_CUSTOM_SLOT_PREFIX}_${legacySlotKeySuffix(slotId)}")
    }
    return keys
  }

  private fun clearChargedShipForPilot(resolvedUid: String, clearUnscoped: Boolean) {
    val cleanUid = resolvedUid.trim()
    val ed = chargedShipPrefs.edit()
    if (cleanUid.isNotEmpty()) {
      ed.remove("hub_charged_ship_$cleanUid")
      ed.remove("charged_ship_$cleanUid")
    }
    if (clearUnscoped) {
      ed.remove("hub_charged_ship")
      ed.remove("hub_charged_ship_local")
      ed.remove("charged_ship_local")
    }
    ed.apply()
  }

  fun wipeAllStatsArmadasAndSyndicates(uid: String? = null) {
    val resolvedUid =
      uid?.trim()?.takeIf { it.isNotEmpty() }
        ?: if (isGuestBypassEnabled()) getOrCreatePermanentDeviceUid().trim() else ""
    val hasUid = resolvedUid.isNotEmpty()
    val scopedUidArg: String? = if (hasUid) resolvedUid else null
    val clearUnscoped = resolvedUid.isEmpty() || canUseLegacyUnscopedFallback(resolvedUid)
    val isDrifter = hasUid && isDrifterOrEphemeralUid(resolvedUid)
    val preservedCallsign =
      if (isDrifter || !isGuestBypassEnabled()) getCallsign(scopedUidArg) else null
    val preservedChangeCount = getCallsignChangeCount(scopedUidArg)
    val preservedChosenFlag = hasChosenInitialCallsign(scopedUidArg)
    val protectedGlobalKeys = setOf(KEY_PRIMARY_SWORN_UID, KEY_CUSTOM_SYNDICATES_JSON, KEY_DEVICE_UID, KEY_GUEST_BYPASS)
    val unscopedKeys = if (clearUnscoped) unscopedLegacyPilotKeys() else emptySet()

    val editor = prefs.edit()
    val uidSuffix = if (hasUid) "_$resolvedUid" else ""
    val overallSurvivalPrefix = if (hasUid) "${KEY_SHIP_SURVIVAL_PREFIX}overall_${resolvedUid}_" else ""
    for (key in prefs.all.keys) {
      if (key in protectedGlobalKeys) continue
      val matchesTargetUid =
        hasUid && (key.endsWith(uidSuffix) || key.startsWith(overallSurvivalPrefix))
      val matchesLegacyUnscoped = clearUnscoped && key in unscopedKeys
      if (matchesTargetUid || matchesLegacyUnscoped) {
        editor.remove(key)
      }
    }

    fun putScopedLong(baseKey: String, value: Long) {
      if (hasUid) editor.putLong(uidKey(baseKey, scopedUidArg), value)
      if (clearUnscoped) editor.putLong(baseKey, value)
    }

    fun putScopedInt(baseKey: String, value: Int) {
      if (hasUid) editor.putInt(uidKey(baseKey, scopedUidArg), value)
      if (clearUnscoped) editor.putInt(baseKey, value)
    }

    fun putScopedBoolean(baseKey: String, value: Boolean) {
      if (hasUid) editor.putBoolean(uidKey(baseKey, scopedUidArg), value)
      if (clearUnscoped) editor.putBoolean(baseKey, value)
    }

    fun putScopedString(baseKey: String, value: String) {
      if (hasUid) editor.putString(uidKey(baseKey, scopedUidArg), value)
      if (clearUnscoped) editor.putString(baseKey, value)
    }

    // Combat stats
    putScopedLong(KEY_PVP_KILLS, 0L)
    putScopedLong(KEY_PVP_DEATHS, 0L)
    putScopedLong(KEY_PVP_BOUNTY_PEAK, 100L)
    putScopedLong(KEY_ALL_KILLS, 0L)
    putScopedLong(KEY_ALL_DEATHS, 0L)
    putScopedLong(KEY_ALL_BOUNTY_PEAK, 100L)
    putScopedLong(KEY_CONVERGENCES_WON, 0L)
    putScopedLong(KEY_HVT_ELIMINATIONS, 0L)
    putScopedLong(KEY_GREENS_COLLECTED, 0L)
    putScopedLong(KEY_MATCHES_PLAYED, 0L)
    putScopedLong(KEY_MATCHES_LOST, 0L)
    putScopedLong(KEY_CAREER_ASSISTS, 0L)
    putScopedLong(KEY_CAREER_SHOTS_FIRED, 0L)
    putScopedLong(KEY_CAREER_SHOTS_HIT, 0L)
    putScopedLong(KEY_RIFT_CAPTURES, 0L)

    // Progression & Rift Shards
    val effectiveShards = RiftBillingManager.effectiveShardBalance(30L)
    putScopedLong(KEY_XP_BUFFS, 0L)
    putScopedLong(KEY_XP_DAMAGE, 0L)
    putScopedLong(KEY_XP_ACCURACY, 0L)
    putScopedLong(KEY_XP_BOUNTY_EARNED, 0L)
    putScopedLong(KEY_XP_BOUNTY_KILLED, 0L)
    putScopedLong(KEY_RIFT_SHARDS, effectiveShards)
    putScopedInt(KEY_HIGHEST_MILESTONE_LVL, 1)
    putScopedInt(KEY_SPENT_CUSTOM_POINTS, 0)
    putScopedInt(KEY_UNLOCKED_EXTRA_SLOTS, 0)
    putScopedInt(KEY_AI_DESIGN_TOKENS, 0)
    putScopedInt(KEY_LIVE_RESONANCE, 0)
    putScopedInt(KEY_PEAK_RESONANCE, 0)
    putScopedBoolean(KEY_RESONANCE_MIGRATED, true)
    putScopedBoolean(KEY_SHIP_RESONANCE_MIGRATED, true)
    for (shipId in 1..10) {
      putScopedInt("${KEY_SHIP_KILLS_PREFIX}$shipId", 0)
      putScopedInt("${KEY_SHIP_DEATHS_PREFIX}$shipId", 0)
    }
    putScopedLong(KEY_DAILY_DIRECTIVES_UTC_DAY, -1L)
    putScopedBoolean(KEY_DAILY_DIRECTIVE_REROLL_USED, false)
    putScopedBoolean(KEY_DAILY_SWEEP_CLAIMED, false)
    for (slot in 0..2) {
      putScopedInt("${KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX}$slot", 0)
      putScopedBoolean("${KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX}$slot", false)
      putScopedInt("${KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX}$slot", 0)
    }

    for (tier in 1..5) {
      putScopedLong("armada_tier_${tier}_kills", 0L)
      putScopedLong("armada_tier_${tier}_bounty", 100L)
    }
    if (clearUnscoped) {
      editor.putString(KEY_SYNDICATE_WAR_RECORDS_JSON, "{}")
    }

    // Active Squadron, verified Friends, Syndicate membership & Frame slots (never wipes KEY_CUSTOM_SYNDICATES_JSON)
    putScopedString(KEY_ARMADA_NAME, "")
    putScopedString(KEY_CUSTOM_FRIENDS_JSON, "[]")
    putScopedString(KEY_SYNDICATE_HISTORY_JSON, "[]")
    putScopedLong(KEY_SYNDICATE_LOCK_UNTIL_MS, 0L)
    if (isDrifter) {
      editor.putString("${KEY_SYNDICATE_TAG}_$resolvedUid", "RFT")
      editor.putString("${KEY_SYNDICATE_NAME}_$resolvedUid", "Rift Drifters")
    } else {
      putScopedString(KEY_SYNDICATE_TAG, "")
      putScopedString(KEY_SYNDICATE_NAME, "Unaffiliated")
    }
    putScopedBoolean(KEY_SLOT_B_UNLOCKED, false)
    putScopedBoolean(KEY_SLOT_C_UNLOCKED, false)
    putScopedBoolean(KEY_SLOT_D_UNLOCKED, false)
    putScopedBoolean(KEY_SLOT_E_UNLOCKED, false)
    putScopedString(KEY_ACTIVE_CUSTOM_SLOT_ID, "Frame A")
    putScopedBoolean(KEY_SWORN_PRACTICE_TUTORIAL_DONE, false)

    if (!preservedCallsign.isNullOrBlank() && preservedCallsign != "COMMANDER") {
      if (hasUid) editor.putString(uidKey(KEY_CALLSIGN, scopedUidArg), preservedCallsign)
      if (clearUnscoped && !isDrifter) editor.putString(KEY_CALLSIGN, preservedCallsign)
    }
    if (!isDrifter) {
      if (hasUid) {
        editor.putInt(uidKey(KEY_CALLSIGN_CHANGE_COUNT, scopedUidArg), preservedChangeCount)
        editor.putBoolean(uidKey(KEY_INITIAL_CALLSIGN_CHOSEN, scopedUidArg), preservedChosenFlag)
      }
      if (clearUnscoped) {
        editor.putInt(KEY_CALLSIGN_CHANGE_COUNT, preservedChangeCount)
        editor.putBoolean(KEY_INITIAL_CALLSIGN_CHOSEN, preservedChosenFlag)
      }
    }
    editor.apply()

    // Reset Custom Modular Ship Slots (Frame A through Frame E) to default state for target pilot
    for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
      saveCustomShipSlot(com.example.engine.CustomShipLoadoutSlot.defaultSlot(slotId), scopedUidArg)
    }

    clearHubTapTelemetryHistory()
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_BUFFER, "").apply()
    clearChargedShipForPilot(resolvedUid, clearUnscoped)
  }

  /**
   * Resets local pilot progression, combat stats, Syndicate/Squadron affiliation, and verified Friends
   * for the specified [uid] without wiping other Google accounts on shared devices.
   * Preserves permanent Shard purchases (Frame B and Ship Skins 1..5), the target pilot's callsign,
   * rename counter, initial callsign flag, custom Syndicate directory, and user audio/visual settings.
   */
  fun resetAllLocalPilotData(uid: String? = null) {
    val resolvedUid =
      uid?.trim()?.takeIf { it.isNotEmpty() }
        ?: if (isGuestBypassEnabled()) getOrCreatePermanentDeviceUid().trim() else ""
    val hasUid = resolvedUid.isNotEmpty()
    val scopedUidArg: String? = if (hasUid) resolvedUid else null
    val clearUnscoped = resolvedUid.isEmpty() || canUseLegacyUnscopedFallback(resolvedUid)
    val guestBypass = isGuestBypassEnabled()
    val isDrifter = hasUid && isDrifterOrEphemeralUid(resolvedUid)
    val preservedCallsign =
      if (isDrifter || !guestBypass) getCallsign(scopedUidArg) else null
    val preservedChangeCount = getCallsignChangeCount(scopedUidArg)
    val preservedChosenFlag = if (!guestBypass && !isDrifter) hasChosenInitialCallsign(scopedUidArg) else false
    val preservedFrameBOwned =
      !isDrifter &&
        (isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, scopedUidArg) ||
          isCustomSlotUnlocked("Frame B", scopedUidArg))
    val preservedOwnedHullSkins =
      if (!isDrifter) {
        (1..5).filter { skinId -> isCosmeticUnlocked("HULL_TRIM", skinId, 1, scopedUidArg) }
      } else {
        emptyList()
      }
    val preservedPerShipPaid =
      if (!isDrifter) {
        buildList {
          for (sid in 1..10) {
            for (skinId in 1..5) {
              val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HULL_TRIM", skinId)
              if (
                item != null &&
                  com.example.engine.RiftProgressionCatalog.isPaidPerShipCosmetic(item) &&
                  isShipCosmeticUnlocked("HULL_TRIM", skinId, sid, scopedUidArg)
              ) {
                add(Triple(sid, "HULL_TRIM", skinId))
              }
            }
            if (isShipCosmeticUnlocked("KILL_FINISHER", 5, sid, scopedUidArg)) {
              add(Triple(sid, "KILL_FINISHER", 5))
            }
            if (isShipCosmeticUnlocked("HVT_HALO", 4, sid, scopedUidArg)) {
              add(Triple(sid, "HVT_HALO", 4))
            }
          }
        }
      } else {
        emptyList()
      }

    val protectedGlobalKeys = setOf(KEY_PRIMARY_SWORN_UID, KEY_CUSTOM_SYNDICATES_JSON, KEY_DEVICE_UID, KEY_GUEST_BYPASS)
    val unscopedKeys = if (clearUnscoped) unscopedLegacyPilotKeys() else emptySet()
    val uidSuffix = if (hasUid) "_$resolvedUid" else ""
    val overallSurvivalPrefix = if (hasUid) "${KEY_SHIP_SURVIVAL_PREFIX}overall_${resolvedUid}_" else ""

    val editor = prefs.edit()
    for (key in prefs.all.keys) {
      if (key in protectedGlobalKeys) continue
      val matchesTargetUid =
        hasUid && (key.endsWith(uidSuffix) || key.startsWith(overallSurvivalPrefix))
      val matchesLegacyUnscoped = clearUnscoped && key in unscopedKeys
      if (matchesTargetUid || matchesLegacyUnscoped) {
        editor.remove(key)
      }
    }
    editor.apply()

    clearChargedShipForPilot(resolvedUid, clearUnscoped)
    clearHubTapTelemetryHistory()
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_BUFFER, "").apply()
    getOrCreatePermanentDeviceUid()
    setRiftShards(RiftBillingManager.effectiveShardBalance(30L), scopedUidArg)

    if (isDrifter) {
      val drifterEditor =
        prefs
          .edit()
          .putString("${KEY_SYNDICATE_TAG}_$resolvedUid", "RFT")
          .putString("${KEY_SYNDICATE_NAME}_$resolvedUid", "Rift Drifters")
      if (!preservedCallsign.isNullOrBlank()) {
        drifterEditor.putString("${KEY_CALLSIGN}_$resolvedUid", preservedCallsign)
      }
      drifterEditor.apply()
    } else {
      // Restore permanent Shard purchases (Frame B and per-ship paid cosmetics) for this Sworn Pilot
      if (preservedFrameBOwned) {
        setCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, true, scopedUidArg)
        setCustomSlotUnlocked("Frame B", true, scopedUidArg)
      }
      for (skinId in preservedOwnedHullSkins) {
        setCosmeticUnlocked("HULL_TRIM", skinId, true, scopedUidArg)
        setCosmeticUnlocked("SHIP_SKIN_PURCHASE", skinId, true, scopedUidArg)
      }
      for ((sid, cat, itemId) in preservedPerShipPaid) {
        setShipCosmeticUnlocked(cat, itemId, sid, true, scopedUidArg)
      }

      if (!guestBypass) {
        val restoreEditor = prefs.edit()
        if (!preservedCallsign.isNullOrBlank() && preservedCallsign != "COMMANDER") {
          if (hasUid) restoreEditor.putString(uidKey(KEY_CALLSIGN, scopedUidArg), preservedCallsign)
          if (clearUnscoped) restoreEditor.putString(KEY_CALLSIGN, preservedCallsign)
        }
        if (hasUid) {
          restoreEditor.putInt(uidKey(KEY_CALLSIGN_CHANGE_COUNT, scopedUidArg), preservedChangeCount)
          restoreEditor.putBoolean(uidKey(KEY_INITIAL_CALLSIGN_CHOSEN, scopedUidArg), preservedChosenFlag)
        }
        if (clearUnscoped) {
          restoreEditor.putInt(KEY_CALLSIGN_CHANGE_COUNT, preservedChangeCount)
          restoreEditor.putBoolean(KEY_INITIAL_CALLSIGN_CHOSEN, preservedChosenFlag)
        }
        restoreEditor.apply()
      }
    }

    touchProgUpdatedAtMs(scopedUidArg)
  }

  private fun cleanShipNameForId(shipId: Int): String =
    when (shipId) {
      1 -> "Pulsar"
      4 -> "Quasar"
      5 -> "Orion"
      6 -> "Umbra"
      7 -> "Solaris"
      8 -> "Manta"
      9 -> "Eclipse"
      else -> "Rift Frame"
    }

  fun getFavoriteOverwatchRiftKey(): String =
    (userSettingsPrefs.getString("favorite_overwatch_rift_key", "") ?: "").trim()

  fun setFavoriteOverwatchRiftKey(key: String) {
    userSettingsPrefs.edit().putString("favorite_overwatch_rift_key", key.trim()).apply()
  }

  fun hasCompletedSwornPracticeTutorial(uid: String? = null): Boolean {
    if (isGuestBypassEnabled()) return false
    return if (!uid.isNullOrBlank()) {
      val fallback =
        if (canUseLegacyUnscopedFallback(uid)) {
          prefs.getBoolean(KEY_SWORN_PRACTICE_TUTORIAL_DONE, false)
        } else {
          false
        }
      prefs.getBoolean(uidKey(KEY_SWORN_PRACTICE_TUTORIAL_DONE, uid), fallback)
    } else {
      prefs.getBoolean(KEY_SWORN_PRACTICE_TUTORIAL_DONE, false)
    }
  }

  fun setCompletedSwornPracticeTutorial(completed: Boolean, uid: String? = null) {
    if (isGuestBypassEnabled()) return
    val editor = prefs.edit()
    if (!uid.isNullOrBlank()) {
      editor.putBoolean(uidKey(KEY_SWORN_PRACTICE_TUTORIAL_DONE, uid), completed)
    }
    if (uid.isNullOrBlank() || canUseLegacyUnscopedFallback(uid)) {
      editor.putBoolean(KEY_SWORN_PRACTICE_TUTORIAL_DONE, completed)
    }
    editor.apply()
  }

  /**
   * Returns true whenever entry should bypass NEXUS and deploy directly into the solo Practice Rift:
   * - Every [RFT] Drifter session (!isGoogleAuthenticated || isGuestBypassEnabled())
   * - First-time Sworn Pilots (!hasCompletedSwornPracticeTutorial(uid))
   */
  fun shouldAutoEnterPracticeRiftOnEntry(
    isGoogleAuthenticated: Boolean,
    uid: String? = null,
  ): Boolean {
    if (!isGoogleAuthenticated || isGuestBypassEnabled()) return true
    return !hasCompletedSwornPracticeTutorial(uid)
  }

  fun getProgUpdatedAtMs(uid: String? = null): Long {
    val fallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_PROG_UPDATED_AT_MS, 0L) else 0L
    return prefs.getLong(uidKey(KEY_PROG_UPDATED_AT_MS, uid), fallback).coerceAtLeast(0L)
  }

  private fun touchProgUpdatedAtMs(uid: String? = null, timestampMs: Long = System.currentTimeMillis()): Long {
    val cleanTs = timestampMs.coerceAtLeast(0L)
    val ed = prefs.edit().putLong(uidKey(KEY_PROG_UPDATED_AT_MS, uid), cleanTs)
    if (canUseLegacyUnscopedFallback(uid)) {
      ed.putLong(KEY_PROG_UPDATED_AT_MS, cleanTs)
    }
    ed.apply()
    return cleanTs
  }

  fun exportCloudProgressionJson(uid: String): String {
    if (uid.isBlank() || isDrifterOrEphemeralUid(uid)) return ""
    val existingProgTs = getProgUpdatedAtMs(uid)
    val localProgUpdatedAtMs =
      if (existingProgTs > 0L) existingProgTs else touchProgUpdatedAtMs(uid, System.currentTimeMillis())
    val obj = JSONObject()
    obj.put("uid", uid)
    obj.put("sessionInstanceId", SESSION_INSTANCE_ID)
    obj.put("progUpdatedAtMs", localProgUpdatedAtMs)
    obj.put("xpBuffs", getXpFromBuffs(uid))
    obj.put("xpDamage", getXpFromDamage(uid))
    obj.put("xpAccuracy", getXpFromAccuracy(uid))
    obj.put("xpEarned", getXpFromBountyEarned(uid))
    obj.put("xpKilled", getXpFromBountyKilled(uid))
    obj.put("liveRes", getLiveResonance(uid))
    obj.put("peakRes", getPeakResonance(uid))
    obj.put("shards", getRiftShards(uid))
    obj.put("milestoneLvl", getHighestMilestoneLevelClaimed(uid))
    obj.put("extraSlots", getUnlockedExtraSlots(uid))
    obj.put("shipId", getPreferredShipId(uid))
    obj.put("activeSlot", getActiveCustomSlotId(uid))
    obj.put("pvpKills", getPvpKills(uid))
    obj.put("pvpDeaths", getPvpDeaths(uid))
    obj.put("pvpPeak", getPvpBountyPeak(uid))
    obj.put("allKills", getAllTimeKills(uid))
    obj.put("allDeaths", getAllTimeDeaths(uid))
    obj.put("allPeak", getAllTimeBountyPeak(uid))
    obj.put("wins", getConvergencesWon(uid))
    obj.put("hvts", getHvtEliminations(uid))
    obj.put("greens", getGreensCollected(uid))
    obj.put("matchesPlayed", getMatchesPlayed(uid))
    obj.put("matchesLost", getMatchesLost(uid))
    obj.put("assists", getCareerAssists(uid))
    obj.put("shotsFired", getCareerShotsFired(uid))
    obj.put("shotsHit", getCareerShotsHit(uid))
    obj.put("riftCaptures", getRiftCaptures(uid))
    val shipResObj = JSONObject()
    for (id in 1..10) {
      shipResObj.put(id.toString(), getShipResonance(id, uid))
    }
    obj.put("shipRes", shipResObj)
    val slotsObj = JSONObject()
    for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
      slotsObj.put(slotId, getCustomShipSlot(slotId, uid).toJsonString())
    }
    obj.put("slots", slotsObj)
    obj.put(
      "frameBPurchased",
      isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, uid) || isCustomSlotUnlocked("Frame B", uid),
    )
    val ownedHullSkinsArr = JSONArray()
    for (skinId in 1..5) {
      if (isCosmeticUnlocked("HULL_TRIM", skinId, 1, uid)) {
        ownedHullSkinsArr.put(skinId)
      }
    }
    obj.put("ownedHullSkins", ownedHullSkinsArr)
    val equippedCosmeticsObj =
      JSONObject().apply {
        put("HULL_TRIM", getEquippedCosmeticId("HULL_TRIM", uid))
        put("KILL_FINISHER", getEquippedCosmeticId("KILL_FINISHER", uid))
        put("WARP_SIGNATURE", 0)
        put("HVT_HALO", getEquippedCosmeticId("HVT_HALO", uid))
      }
    obj.put("equippedCosmetics", equippedCosmeticsObj)
    val ownedPerShipObj = JSONObject()
    val equippedPerShipObj = JSONObject()
    for (sid in 1..10) {
      val ownedList = JSONArray()
      for (skinId in 1..5) {
        val item = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HULL_TRIM", skinId)
        if (
          item != null &&
            com.example.engine.RiftProgressionCatalog.isPaidPerShipCosmetic(item) &&
            isShipCosmeticUnlocked("HULL_TRIM", skinId, sid, uid)
        ) {
          ownedList.put("HULL_TRIM:$skinId")
        }
      }
      if (isShipCosmeticUnlocked("KILL_FINISHER", 5, sid, uid)) {
        ownedList.put("KILL_FINISHER:5")
      }
      if (isShipCosmeticUnlocked("HVT_HALO", 4, sid, uid)) {
        ownedList.put("HVT_HALO:4")
      }
      if (ownedList.length() > 0) {
        ownedPerShipObj.put(sid.toString(), ownedList)
      }
      val shipEquip =
        JSONObject().apply {
          put("HULL_TRIM", getEquippedShipCosmeticId("HULL_TRIM", sid, uid))
          put("KILL_FINISHER", getEquippedShipCosmeticId("KILL_FINISHER", sid, uid))
          put("HVT_HALO", getEquippedShipCosmeticId("HVT_HALO", sid, uid))
        }
      equippedPerShipObj.put(sid.toString(), shipEquip)
    }
    obj.put("ownedPerShipCosmetics", ownedPerShipObj)
    obj.put("equippedPerShipCosmetics", equippedPerShipObj)
    val lockFallback = if (canUseLegacyUnscopedFallback(uid)) prefs.getLong(KEY_SYNDICATE_LOCK_UNTIL_MS, 0L) else 0L
    val lockUntilMs = prefs.getLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), lockFallback).coerceAtLeast(0L)
    obj.put("syndicateDecisionMade", hasExplicitSyndicateDecision(uid))
    obj.put("syndicateTag", getSyndicateTag(uid))
    obj.put("syndicateName", getSyndicateName(uid))
    obj.put("syndicateLockUntilMs", lockUntilMs)
    obj.put("shipSurvival", exportShipSurvivalJsonObject(uid))
    obj.put("updatedAtMs", localProgUpdatedAtMs)
    return obj.toString()
  }

  fun mergeCloudProgressionJson(uid: String, rawJson: String): Boolean {
    if (uid.isBlank() || isDrifterOrEphemeralUid(uid) || rawJson.isBlank()) return false
    return try {
      val obj = JSONObject(rawJson)
      if (obj.optString("sessionInstanceId") == SESSION_INSTANCE_ID) {
        return false
      }

      val localUpdatedAtMs = getProgUpdatedAtMs(uid)
      val cloudUpdatedAtMs =
        obj.optLong("progUpdatedAtMs", 0L).let { if (it > 0L) it else obj.optLong("updatedAtMs", 0L) }
      val adoptNewerCloudState = localUpdatedAtMs == 0L || cloudUpdatedAtMs > localUpdatedAtMs

      val mergedXpBuffs = kotlin.math.max(getXpFromBuffs(uid), obj.optLong("xpBuffs", 0L))
      val mergedXpDamage = kotlin.math.max(getXpFromDamage(uid), obj.optLong("xpDamage", 0L))
      val mergedXpAcc = kotlin.math.max(getXpFromAccuracy(uid), obj.optLong("xpAccuracy", 0L))
      val mergedXpEarned = kotlin.math.max(getXpFromBountyEarned(uid), obj.optLong("xpEarned", 0L))
      val mergedXpKilled = kotlin.math.max(getXpFromBountyKilled(uid), obj.optLong("xpKilled", 0L))
      val mergedShards = kotlin.math.max(getRiftShards(uid), obj.optLong("shards", 0L))
      val mergedMilestone = kotlin.math.max(getHighestMilestoneLevelClaimed(uid), obj.optInt("milestoneLvl", 1))
      savePilotProgression(
        uid = uid,
        xpFromBuffs = mergedXpBuffs,
        xpFromDamage = mergedXpDamage,
        xpFromAccuracy = mergedXpAcc,
        xpFromBountyEarned = mergedXpEarned,
        xpFromBountyKilled = mergedXpKilled,
        riftShards = mergedShards,
        highestMilestoneLevelClaimed = mergedMilestone,
      )
      setUnlockedExtraSlots(kotlin.math.max(getUnlockedExtraSlots(uid), obj.optInt("extraSlots", 0)), uid)

      // Permanent Shard unlocks always merge via union (local || cloud).
      val localFrameBOwned =
        isCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, 1, uid) || isCustomSlotUnlocked("Frame B", uid)
      val cloudFrameBOwned = obj.optBoolean("frameBPurchased", false)
      if (localFrameBOwned || cloudFrameBOwned) {
        setCosmeticUnlocked("FRAME_SLOT_PURCHASE", 2, true, uid)
        setCustomSlotUnlocked("Frame B", true, uid)
      }

      val ownedSkinsArr = obj.optJSONArray("ownedHullSkins")
      if (ownedSkinsArr != null) {
        for (idx in 0 until ownedSkinsArr.length()) {
          val skinId = ownedSkinsArr.optInt(idx, 0)
          if (skinId in 1..5) {
            setCosmeticUnlocked("HULL_TRIM", skinId, true, uid)
          }
        }
      }

      val ownedPerShipObj = obj.optJSONObject("ownedPerShipCosmetics")
      if (ownedPerShipObj != null) {
        for (sid in 1..10) {
          val arr = ownedPerShipObj.optJSONArray(sid.toString()) ?: continue
          for (idx in 0 until arr.length()) {
            val token = arr.optString(idx, "").trim()
            val parts = token.split(":")
            if (parts.size == 2) {
              val cat = normalizeCosmeticCategoryKey(parts[0])
              val itemId = parts[1].toIntOrNull() ?: 0
              if (itemId > 0 && cat != "WARP_SIGNATURE") {
                setShipCosmeticUnlocked(cat, itemId, sid, true, uid)
              }
            }
          }
        }
      }

      val cloudLive = obj.optInt("liveRes", 0).coerceAtLeast(0)
      val cloudPeak = obj.optInt("peakRes", 0).coerceAtLeast(0)
      val allowLegacy = canUseLegacyUnscopedFallback(uid)

      if (adoptNewerCloudState) {
        val shipResObj = obj.optJSONObject("shipRes")
        var adoptedTotalRes = 0
        if (shipResObj != null) {
          val ed = prefs.edit()
          for (id in 1..10) {
            val cloudR = shipResObj.optInt(id.toString(), 0).coerceAtLeast(0)
            adoptedTotalRes += cloudR
            val base = shipResonanceBaseKey(id)
            ed.putInt(uidKey(base, uid), cloudR)
            if (allowLegacy) ed.putInt(base, cloudR)
          }
          ed.putBoolean(uidKey(KEY_SHIP_RESONANCE_MIGRATED, uid), true)
          ed.putBoolean(uidKey(KEY_RESONANCE_MIGRATED, uid), true)
          ed.putInt(uidKey(KEY_LIVE_RESONANCE, uid), adoptedTotalRes)
          if (allowLegacy) ed.putInt(KEY_LIVE_RESONANCE, adoptedTotalRes)
          ed.apply()
          if (adoptedTotalRes == 0 && cloudLive > 0) {
            setLiveResonance(cloudLive, uid)
          }
        } else {
          setLiveResonance(cloudLive, uid)
        }

        val cloudShipId = obj.optInt("shipId", 0)
        if (cloudShipId in 1..10) {
          setPreferredShipId(cloudShipId, uid)
        }

        val slotsObj = obj.optJSONObject("slots")
        if (slotsObj != null) {
          for (slotId in com.example.engine.CustomShipLoadoutSlot.ALL_SLOT_IDS) {
            val slotJson = slotsObj.optString(slotId, "")
            if (slotJson.isNotBlank()) {
              saveCustomShipSlot(com.example.engine.CustomShipLoadoutSlot.fromJsonString(slotJson, slotId), uid)
            }
          }
        }

        val cloudActiveSlot = obj.optString("activeSlot", "")
        if (cloudActiveSlot.isNotBlank()) {
          setActiveCustomSlotId(cloudActiveSlot, uid)
        }

        val resultingLiveRes = getLiveResonance(uid)
        val equippedObj = obj.optJSONObject("equippedCosmetics")
        if (equippedObj != null) {
          val prevHullTrim = getEquippedCosmeticId("HULL_TRIM", uid)
          val cloudHullTrim = equippedObj.optInt("HULL_TRIM", 0).coerceIn(0, 5)
          val validHullTrim =
            if (cloudHullTrim == 0 || isCosmeticUnlocked("HULL_TRIM", cloudHullTrim, 1, uid)) {
              cloudHullTrim
            } else {
              0
            }
          setEquippedCosmeticId("HULL_TRIM", validHullTrim, uid)
          if (validHullTrim != prevHullTrim) {
            com.example.engine.RiftSpriteBaker.activeHullTrimStyle = validHullTrim
          }

          val cloudKillFinisher = equippedObj.optInt("KILL_FINISHER", 0).coerceIn(0, 5)
          val killFinItem = com.example.engine.RiftProgressionCatalog.getCosmeticItem("KILL_FINISHER", cloudKillFinisher)
          val validKillFinisher =
            if (
              cloudKillFinisher == 0 ||
                (killFinItem != null &&
                  killFinItem.shardCost <= 0L &&
                  com.example.engine.RiftProgressionCatalog.isRankedCosmeticActive(killFinItem, resultingLiveRes))
            ) {
              cloudKillFinisher
            } else {
              0
            }
          setEquippedCosmeticId("KILL_FINISHER", validKillFinisher, uid)

          val cloudHvtHalo = equippedObj.optInt("HVT_HALO", 0).coerceIn(0, 4)
          val haloItem = com.example.engine.RiftProgressionCatalog.getCosmeticItem("HVT_HALO", cloudHvtHalo)
          val validHvtHalo =
            if (
              cloudHvtHalo == 0 ||
                (haloItem != null &&
                  haloItem.shardCost <= 0L &&
                  com.example.engine.RiftProgressionCatalog.isRankedCosmeticActive(haloItem, resultingLiveRes))
            ) {
              cloudHvtHalo
            } else {
              0
            }
          setEquippedCosmeticId("HVT_HALO", validHvtHalo, uid)
        }

        val equippedPerShipObj = obj.optJSONObject("equippedPerShipCosmetics")
        if (equippedPerShipObj != null) {
          for (sid in 1..10) {
            val shipEq = equippedPerShipObj.optJSONObject(sid.toString()) ?: continue
            val trimId = shipEq.optInt("HULL_TRIM", 0).coerceIn(0, 5)
            val validTrim = if (trimId == 0 || isShipCosmeticUnlocked("HULL_TRIM", trimId, sid, uid)) trimId else 0
            setEquippedShipCosmeticId("HULL_TRIM", validTrim, sid, uid)

            val finId = shipEq.optInt("KILL_FINISHER", 0).coerceIn(0, 5)
            val validFin = if (finId == 0 || isShipCosmeticUnlocked("KILL_FINISHER", finId, sid, uid)) finId else 0
            setEquippedShipCosmeticId("KILL_FINISHER", validFin, sid, uid)

            val haloId = shipEq.optInt("HVT_HALO", 0).coerceIn(0, 4)
            val validHalo = if (haloId == 0 || isShipCosmeticUnlocked("HVT_HALO", haloId, sid, uid)) haloId else 0
            setEquippedShipCosmeticId("HVT_HALO", validHalo, sid, uid)
          }
        }

        if (obj.optBoolean("syndicateDecisionMade", false) || obj.has("syndicateTag")) {
          val rawCloudSynTag = sanitizeSyndicateTag(obj.optString("syndicateTag", ""))
          val validCloudSynTag =
            if (rawCloudSynTag.length in 1..3 && rawCloudSynTag !in NON_PLAYER_SYNDICATE_TAGS) {
              rawCloudSynTag
            } else {
              ""
            }
          val rawCloudSynName = obj.optString("syndicateName", "").trim().take(48)
          val validCloudSynName =
            when {
              validCloudSynTag.isEmpty() -> "Unaffiliated"
              rawCloudSynName.isNotEmpty() && !isGhostSyndicateName(rawCloudSynName) -> rawCloudSynName
              else -> "$validCloudSynTag Syndicate"
            }
          val localLockFallback = if (allowLegacy) prefs.getLong(KEY_SYNDICATE_LOCK_UNTIL_MS, 0L) else 0L
          val localLockMs = prefs.getLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), localLockFallback).coerceAtLeast(0L)
          val cloudLockUntilMs = obj.optLong("syndicateLockUntilMs", 0L).coerceAtLeast(0L)
          val mergedLockMs = kotlin.math.max(localLockMs, cloudLockUntilMs)
          val synEd =
            prefs
              .edit()
              .putString(uidKey(KEY_SYNDICATE_TAG, uid), validCloudSynTag)
              .putString(uidKey(KEY_SYNDICATE_NAME, uid), validCloudSynName)
              .putLong(uidKey(KEY_SYNDICATE_LOCK_UNTIL_MS, uid), mergedLockMs)
          if (allowLegacy) {
            synEd
              .putString(KEY_SYNDICATE_TAG, validCloudSynTag)
              .putString(KEY_SYNDICATE_NAME, validCloudSynName)
              .putLong(KEY_SYNDICATE_LOCK_UNTIL_MS, mergedLockMs)
          }
          synEd.apply()
        }
      }

      // Peak Resonance, career totals, and ship survival always merge monotonically via max(local, cloud).
      val currentLive = getLiveResonance(uid)
      val bestPeak = kotlin.math.max(getPeakResonance(uid), kotlin.math.max(currentLive, cloudPeak))
      val edPeak = prefs.edit().putInt(uidKey(KEY_PEAK_RESONANCE, uid), bestPeak)
      if (allowLegacy) {
        edPeak.putInt(KEY_PEAK_RESONANCE, bestPeak)
      }
      edPeak.apply()

      saveCombatStats(
        pvpKills = kotlin.math.max(getPvpKills(uid), obj.optLong("pvpKills", 0L)),
        pvpDeaths = kotlin.math.max(getPvpDeaths(uid), obj.optLong("pvpDeaths", 0L)),
        pvpBountyPeak = kotlin.math.max(getPvpBountyPeak(uid), obj.optLong("pvpPeak", 100L)),
        allTimeKills = kotlin.math.max(getAllTimeKills(uid), obj.optLong("allKills", 0L)),
        allTimeDeaths = kotlin.math.max(getAllTimeDeaths(uid), obj.optLong("allDeaths", 0L)),
        allTimeBountyPeak = kotlin.math.max(getAllTimeBountyPeak(uid), obj.optLong("allPeak", 100L)),
        convergencesWon = kotlin.math.max(getConvergencesWon(uid), obj.optLong("wins", 0L)),
        hvtEliminations = kotlin.math.max(getHvtEliminations(uid), obj.optLong("hvts", 0L)),
        greensCollected = kotlin.math.max(getGreensCollected(uid), obj.optLong("greens", 0L)),
        uid = uid,
      )
      val mergedPlayed = kotlin.math.max(getMatchesPlayed(uid), obj.optLong("matchesPlayed", 0L))
      val mergedLost = kotlin.math.max(getMatchesLost(uid), obj.optLong("matchesLost", 0L))
      val mergedAssists = kotlin.math.max(getCareerAssists(uid), obj.optLong("assists", 0L))
      val mergedFired = kotlin.math.max(getCareerShotsFired(uid), obj.optLong("shotsFired", 0L))
      val mergedHit = kotlin.math.max(getCareerShotsHit(uid), obj.optLong("shotsHit", 0L)).coerceAtMost(mergedFired)
      val mergedCaps = kotlin.math.max(getRiftCaptures(uid), obj.optLong("riftCaptures", 0L))
      prefs
        .edit()
        .putLong(uidKey(KEY_MATCHES_PLAYED, uid), kotlin.math.max(mergedPlayed, getConvergencesWon(uid) + mergedLost))
        .putLong(uidKey(KEY_MATCHES_LOST, uid), mergedLost)
        .putLong(uidKey(KEY_CAREER_ASSISTS, uid), mergedAssists)
        .putLong(uidKey(KEY_CAREER_SHOTS_FIRED, uid), mergedFired)
        .putLong(uidKey(KEY_CAREER_SHOTS_HIT, uid), mergedHit)
        .putLong(uidKey(KEY_RIFT_CAPTURES, uid), mergedCaps)
        .apply()

      obj.optJSONObject("shipSurvival")?.let { survObj ->
        mergeShipSurvivalJsonObject(uid, survObj)
      }

      val resolvedProgTs = kotlin.math.max(localUpdatedAtMs, cloudUpdatedAtMs)
      if (resolvedProgTs > 0L) {
        touchProgUpdatedAtMs(uid, resolvedProgTs)
      }
      true
    } catch (_: Exception) {
      false
    }
  }

  private fun survivalKey(suffix: String, shipId: Int, uid: String?): String =
    uidKey("${KEY_SHIP_SURVIVAL_PREFIX}${shipId.coerceIn(1, 10)}_$suffix", uid)

  fun recordCompletedShipLife(record: CompletedShipLifeRecord, uid: String? = null) {
    val cleanDuration = record.aliveDurationSec.coerceIn(0f, 86_400f)
    if (cleanDuration < 0.25f) return
    val sid = record.shipId.coerceIn(1, 10)
    val ed = prefs.edit()
    if (record.isLocalPilot) {
      val prevLives = prefs.getInt(survivalKey("pilot_lives", sid, uid), 0).coerceAtLeast(0)
      val prevTotal = prefs.getFloat(survivalKey("pilot_total", sid, uid), 0f).coerceAtLeast(0f)
      val prevMax = prefs.getFloat(survivalKey("pilot_max", sid, uid), 0f).coerceAtLeast(0f)
      val prevMin = prefs.getFloat(survivalKey("pilot_min", sid, uid), 0f).coerceAtLeast(0f)
      val nextLives = prevLives + 1
      val nextTotal = prevTotal + cleanDuration
      val nextMax = kotlin.math.max(prevMax, cleanDuration)
      val nextMin = if (prevLives == 0 || prevMin <= 0f) cleanDuration else kotlin.math.min(prevMin, cleanDuration)
      ed.putInt(survivalKey("pilot_lives", sid, uid), nextLives)
      ed.putFloat(survivalKey("pilot_total", sid, uid), nextTotal)
      ed.putFloat(survivalKey("pilot_last", sid, uid), cleanDuration)
      ed.putFloat(survivalKey("pilot_max", sid, uid), nextMax)
      ed.putFloat(survivalKey("pilot_min", sid, uid), nextMin)

      val overallKeyPrefix = uidKey("${KEY_SHIP_SURVIVAL_PREFIX}overall", uid)
      val prevOverallLives = prefs.getInt("${overallKeyPrefix}_lives", 0).coerceAtLeast(0)
      val prevOverallTotal = prefs.getFloat("${overallKeyPrefix}_total", 0f).coerceAtLeast(0f)
      val prevOverallMax = prefs.getFloat("${overallKeyPrefix}_max", 0f).coerceAtLeast(0f)
      ed.putInt("${overallKeyPrefix}_lives", prevOverallLives + 1)
      ed.putFloat("${overallKeyPrefix}_total", prevOverallTotal + cleanDuration)
      ed.putFloat("${overallKeyPrefix}_last", cleanDuration)
      ed.putFloat("${overallKeyPrefix}_max", kotlin.math.max(prevOverallMax, cleanDuration))
    } else if (!record.isHuman) {
      val prevBotLives = prefs.getInt(survivalKey("bot_lives", sid, uid), 0).coerceAtLeast(0)
      val prevBotTotal = prefs.getFloat(survivalKey("bot_total", sid, uid), 0f).coerceAtLeast(0f)
      val prevBotMax = prefs.getFloat(survivalKey("bot_max", sid, uid), 0f).coerceAtLeast(0f)
      ed.putInt(survivalKey("bot_lives", sid, uid), prevBotLives + 1)
      ed.putFloat(survivalKey("bot_total", sid, uid), prevBotTotal + cleanDuration)
      ed.putFloat(survivalKey("bot_last", sid, uid), cleanDuration)
      ed.putFloat(survivalKey("bot_max", sid, uid), kotlin.math.max(prevBotMax, cleanDuration))
    }

    val savedRecord =
      record.copy(
        shipId = sid,
        shipName = record.shipName.trim().ifBlank { cleanShipNameForId(sid) },
        aliveDurationSec = cleanDuration,
      )
    val recentKey = uidKey(KEY_RECENT_SHIP_LIVES_JSON, uid)
    val existingRecent = getRecentCompletedShipLives(uid).toMutableList()
    existingRecent.add(0, savedRecord)
    val trimmed = existingRecent.take(60)
    val arr = JSONArray()
    trimmed.forEach { arr.put(it.toJson()) }
    ed.putString(recentKey, arr.toString())
    ed.apply()
    appendLifeToActiveRsiSession(savedRecord)
  }

  fun getRecentCompletedShipLives(uid: String? = null): List<CompletedShipLifeRecord> {
    val raw = prefs.getString(uidKey(KEY_RECENT_SHIP_LIVES_JSON, uid), "[]") ?: "[]"
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(CompletedShipLifeRecord.fromJson(obj))
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun getShipSurvivalEntry(shipId: Int, uid: String? = null): ShipSurvivalTelemetryEntry {
    val sid = shipId.coerceIn(1, 10)
    val pLives = prefs.getInt(survivalKey("pilot_lives", sid, uid), 0).coerceAtLeast(0)
    val pTotal = prefs.getFloat(survivalKey("pilot_total", sid, uid), 0f).coerceAtLeast(0f)
    val pLast = prefs.getFloat(survivalKey("pilot_last", sid, uid), 0f).coerceAtLeast(0f)
    val pMax = prefs.getFloat(survivalKey("pilot_max", sid, uid), 0f).coerceAtLeast(0f)
    val pMin = prefs.getFloat(survivalKey("pilot_min", sid, uid), 0f).coerceAtLeast(0f)
    val bLives = prefs.getInt(survivalKey("bot_lives", sid, uid), 0).coerceAtLeast(0)
    val bTotal = prefs.getFloat(survivalKey("bot_total", sid, uid), 0f).coerceAtLeast(0f)
    val bLast = prefs.getFloat(survivalKey("bot_last", sid, uid), 0f).coerceAtLeast(0f)
    val bMax = prefs.getFloat(survivalKey("bot_max", sid, uid), 0f).coerceAtLeast(0f)
    return ShipSurvivalTelemetryEntry(
      shipId = sid,
      shipName = cleanShipNameForId(sid),
      completedLives = pLives,
      totalAliveSec = pTotal,
      avgSurvivalSec = if (pLives > 0) pTotal / pLives.toFloat() else 0f,
      lastSurvivalSec = pLast,
      maxSurvivalSec = pMax,
      minSurvivalSec = pMin,
      botCompletedLives = bLives,
      botTotalAliveSec = bTotal,
      botAvgSurvivalSec = if (bLives > 0) bTotal / bLives.toFloat() else 0f,
      botLastSurvivalSec = bLast,
      botMaxSurvivalSec = bMax,
    )
  }

  fun getPilotSurvivalTelemetrySummary(uid: String? = null): PilotSurvivalTelemetrySummary {
    val entries = listOf(1, 4, 5, 6, 7, 8, 9, 10).map { getShipSurvivalEntry(it, uid) }
    val pLives = entries.sumOf { it.completedLives }
    val pTotal = entries.map { it.totalAliveSec }.sum()
    val overallPrefix = uidKey("${KEY_SHIP_SURVIVAL_PREFIX}overall", uid)
    val pLast = prefs.getFloat("${overallPrefix}_last", entries.maxOfOrNull { it.lastSurvivalSec } ?: 0f).coerceAtLeast(0f)
    val pMax = kotlin.math.max(
      prefs.getFloat("${overallPrefix}_max", 0f).coerceAtLeast(0f),
      entries.maxOfOrNull { it.maxSurvivalSec } ?: 0f,
    )
    val bLives = entries.sumOf { it.botCompletedLives }
    val bTotal = entries.map { it.botTotalAliveSec }.sum()
    val bMax = entries.maxOfOrNull { it.botMaxSurvivalSec } ?: 0f
    return PilotSurvivalTelemetrySummary(
      pilotCompletedLives = pLives,
      pilotTotalAliveSec = pTotal,
      pilotAvgSurvivalSec = if (pLives > 0) pTotal / pLives.toFloat() else 0f,
      pilotLastSurvivalSec = pLast,
      pilotMaxSurvivalSec = pMax,
      botCompletedLives = bLives,
      botTotalAliveSec = bTotal,
      botAvgSurvivalSec = if (bLives > 0) bTotal / bLives.toFloat() else 0f,
      botMaxSurvivalSec = bMax,
      perShip = entries,
      recentLives = getRecentCompletedShipLives(uid),
    )
  }

  private fun exportShipSurvivalJsonObject(uid: String): JSONObject {
    val summary = getPilotSurvivalTelemetrySummary(uid)
    val root = JSONObject()
    root.put("pilotLives", summary.pilotCompletedLives)
    root.put("pilotTotalSec", summary.pilotTotalAliveSec.toDouble())
    root.put("pilotAvgSec", summary.pilotAvgSurvivalSec.toDouble())
    root.put("pilotLastSec", summary.pilotLastSurvivalSec.toDouble())
    root.put("pilotMaxSec", summary.pilotMaxSurvivalSec.toDouble())
    root.put("botLives", summary.botCompletedLives)
    root.put("botTotalSec", summary.botTotalAliveSec.toDouble())
    root.put("botAvgSec", summary.botAvgSurvivalSec.toDouble())
    val shipsObj = JSONObject()
    for (entry in summary.perShip) {
      if (entry.completedLives > 0 || entry.botCompletedLives > 0) {
        shipsObj.put(
          entry.shipId.toString(),
          JSONObject().apply {
            put("pLives", entry.completedLives)
            put("pTotal", entry.totalAliveSec.toDouble())
            put("pLast", entry.lastSurvivalSec.toDouble())
            put("pMax", entry.maxSurvivalSec.toDouble())
            put("pMin", entry.minSurvivalSec.toDouble())
            put("bLives", entry.botCompletedLives)
            put("bTotal", entry.botTotalAliveSec.toDouble())
            put("bMax", entry.botMaxSurvivalSec.toDouble())
          },
        )
      }
    }
    root.put("ships", shipsObj)
    return root
  }

  private fun mergeShipSurvivalJsonObject(uid: String, survObj: JSONObject) {
    val shipsObj = survObj.optJSONObject("ships") ?: return
    val ed = prefs.edit()
    var totalPilotLives = 0
    var totalPilotSec = 0f
    var bestPilotMax = 0f
    for (sid in 1..10) {
      val sObj = shipsObj.optJSONObject(sid.toString())
      val cur = getShipSurvivalEntry(sid, uid)
      if (sObj != null) {
        val cLives = sObj.optInt("pLives", 0).coerceAtLeast(0)
        val cTotal = sObj.optDouble("pTotal", 0.0).toFloat().coerceAtLeast(0f)
        val cLast = sObj.optDouble("pLast", 0.0).toFloat().coerceAtLeast(0f)
        val cMax = sObj.optDouble("pMax", 0.0).toFloat().coerceAtLeast(0f)
        val cMin = sObj.optDouble("pMin", 0.0).toFloat().coerceAtLeast(0f)
        if (cLives > cur.completedLives) {
          ed.putInt(survivalKey("pilot_lives", sid, uid), cLives)
          ed.putFloat(survivalKey("pilot_total", sid, uid), kotlin.math.max(cur.totalAliveSec, cTotal))
          if (cur.lastSurvivalSec <= 0f && cLast > 0f) {
            ed.putFloat(survivalKey("pilot_last", sid, uid), cLast)
          }
        }
        val mergedMax = kotlin.math.max(cur.maxSurvivalSec, cMax)
        if (mergedMax > 0f) ed.putFloat(survivalKey("pilot_max", sid, uid), mergedMax)
        val mergedMin =
          when {
            cur.minSurvivalSec > 0f && cMin > 0f -> kotlin.math.min(cur.minSurvivalSec, cMin)
            cur.minSurvivalSec > 0f -> cur.minSurvivalSec
            else -> cMin
          }
        if (mergedMin > 0f) ed.putFloat(survivalKey("pilot_min", sid, uid), mergedMin)

        val bLives = sObj.optInt("bLives", 0).coerceAtLeast(0)
        val bTotal = sObj.optDouble("bTotal", 0.0).toFloat().coerceAtLeast(0f)
        val bMax = sObj.optDouble("bMax", 0.0).toFloat().coerceAtLeast(0f)
        if (bLives > cur.botCompletedLives) {
          ed.putInt(survivalKey("bot_lives", sid, uid), bLives)
          ed.putFloat(survivalKey("bot_total", sid, uid), kotlin.math.max(cur.botTotalAliveSec, bTotal))
        }
        if (bMax > cur.botMaxSurvivalSec) {
          ed.putFloat(survivalKey("bot_max", sid, uid), bMax)
        }
        totalPilotLives += kotlin.math.max(cur.completedLives, cLives)
        totalPilotSec += kotlin.math.max(cur.totalAliveSec, cTotal)
        bestPilotMax = kotlin.math.max(bestPilotMax, mergedMax)
      } else {
        totalPilotLives += cur.completedLives
        totalPilotSec += cur.totalAliveSec
        bestPilotMax = kotlin.math.max(bestPilotMax, cur.maxSurvivalSec)
      }
    }
    val overallPrefix = uidKey("${KEY_SHIP_SURVIVAL_PREFIX}overall", uid)
    if (totalPilotLives > prefs.getInt("${overallPrefix}_lives", 0)) {
      ed.putInt("${overallPrefix}_lives", totalPilotLives)
      ed.putFloat("${overallPrefix}_total", totalPilotSec)
    }
    if (bestPilotMax > prefs.getFloat("${overallPrefix}_max", 0f)) {
      ed.putFloat("${overallPrefix}_max", bestPilotMax)
    }
    ed.apply()
  }

  fun exportSurvivalTelemetryCsv(
    callsign: String,
    liveResonance: Int,
    uid: String? = null,
  ): String {
    val buildVer = com.example.ui.CURRENT_RIFT_BUILD_VERSION
    val summary = getPilotSurvivalTelemetrySummary(uid)
    val peakResonance = kotlin.math.max(liveResonance, getPeakResonance(uid))
    val conduitRankTier =
      com.example.engine.RiftProgressionCatalog.getConduitTierForResonance(liveResonance).title
    val startingMatchResonance =
      com.example.engine.RiftProgressionCatalog.computeStartingBountyForResonance(liveResonance)
    val sb = StringBuilder()
    sb.appendLine("# RIFT SHIP SURVIVAL & COMBAT TELEMETRY EXPORT (BUILD #$buildVer)")
    sb.appendLine(
      "# Pilot,${callsign.replace(",", " ")},LiveResonance,$liveResonance,PeakResonance,$peakResonance,ConduitRankTier,$conduitRankTier,StartingMatchResonance,$startingMatchResonance,PilotLives,${summary.pilotCompletedLives},PilotAvgSec,${String.format(java.util.Locale.US, "%.2f", summary.pilotAvgSurvivalSec)},BotLives,${summary.botCompletedLives},BotAvgSec,${String.format(java.util.Locale.US, "%.2f", summary.botAvgSurvivalSec)}"
    )
    sb.appendLine()
    sb.appendLine("Section,ShipId,ShipName,PilotLives,PilotAvgSec,PilotLastSec,PilotMaxSec,PilotMinSec,PilotTotalSec,BotLives,BotAvgSec,BotMaxSec,ShipResonance")
    for (entry in summary.perShip) {
      val res = getShipResonance(entry.shipId, uid)
      sb.appendLine(
        java.lang.String.format(
          java.util.Locale.US,
          "PER_SHIP,%d,%s,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%d,%.2f,%.2f,%d",
          entry.shipId,
          entry.shipName,
          entry.completedLives,
          entry.avgSurvivalSec,
          entry.lastSurvivalSec,
          entry.maxSurvivalSec,
          entry.minSurvivalSec,
          entry.totalAliveSec,
          entry.botCompletedLives,
          entry.botAvgSurvivalSec,
          entry.botMaxSurvivalSec,
          res,
        )
      )
    }
    sb.appendLine()
    sb.appendLine("RecentLifeTimestampMs,Actor,Callsign,ShipId,ShipName,Mode,CustomGame,DamageTakenScalePct,WeaponFluxCostScalePct,AliveSec,EndReason,Elims,DamageDealt,DamageTaken,AccuracyPct,RiftFrameBuild,KillerShip")
    for (rec in summary.recentLives) {
      val actor = when {
        rec.isLocalPilot -> "PILOT"
        rec.isHuman -> "REMOTE_PILOT"
        else -> "AI_BOT"
      }
      sb.appendLine(
        java.lang.String.format(
          java.util.Locale.US,
          "%d,%s,%s,%d,%s,%s,%s,%d,%d,%.2f,%s,%d,%.1f,%.1f,%d,%s,%s",
          rec.timestampMs,
          actor,
          rec.callsign.replace(",", " "),
          rec.shipId,
          rec.shipName,
          rec.modeId,
          if (rec.isCustomGame) "YES" else "NO",
          rec.damageTakenScalePct,
          rec.weaponFluxCostScalePct,
          rec.aliveDurationSec,
          rec.endReason,
          rec.killsInLife,
          rec.damageDealtInLife,
          rec.damageTakenInLife,
          rec.accuracyPct,
          rec.riftFrameBuildCode.replace(",", " "),
          rec.killerShipName.replace(",", " "),
        )
      )
    }
    val hubTaps = getHubTapTelemetryHistory()
    sb.appendLine()
    sb.appendLine("HubTapTimestampMs,TapXNorm,TapYNorm,ActiveHubView,TargetControlTag,IsDeadTap,RageCount,TapSequence")
    for (tap in hubTaps) {
      sb.appendLine(
        java.lang.String.format(
          java.util.Locale.US,
          "%d,%.3f,%.3f,%s,%s,%s,%d,%s",
          tap.timestampMs,
          tap.tapXNorm,
          tap.tapYNorm,
          tap.activeHubView.replace(",", " "),
          tap.targetControlTag.replace(",", " "),
          if (tap.isDeadTap) "YES" else "NO",
          tap.rageRepeatCount,
          tap.tapSequenceString.replace(",", ";"),
        )
      )
    }
    return sb.toString()
  }

  fun exportSurvivalTelemetryJson(
    callsign: String,
    liveResonance: Int,
    uid: String? = null,
  ): String {
    val buildVer = com.example.ui.CURRENT_RIFT_BUILD_VERSION
    val summary = getPilotSurvivalTelemetrySummary(uid)
    val career = getPilotCareerStatsSummary(uid)
    val hubTaps = getHubTapTelemetryHistory()
    val peakResonance = kotlin.math.max(liveResonance, getPeakResonance(uid))
    val conduitRankTier =
      com.example.engine.RiftProgressionCatalog.getConduitTierForResonance(liveResonance).title
    val startingMatchResonance =
      com.example.engine.RiftProgressionCatalog.computeStartingBountyForResonance(liveResonance)
    val root = JSONObject()
    root.put("schemaVersion", buildVer)
    root.put("buildTag", "BUILD #$buildVer")
    root.put("exportedAtMs", System.currentTimeMillis())
    root.put("callsign", callsign)
    root.put("liveResonance", liveResonance)
    root.put("peakResonance", peakResonance)
    root.put("conduitRankTier", conduitRankTier)
    root.put("startingMatchResonance", startingMatchResonance)
    val perShipResObj = JSONObject()
    for (entry in summary.perShip) {
      perShipResObj.put(entry.shipName, getShipResonance(entry.shipId, uid))
    }
    root.put("perShipResonance", perShipResObj)
    root.put("matchesPlayed", career.matchesPlayed)
    root.put("wins", career.wins)
    root.put("losses", career.losses)
    root.put("winPercent", career.winPercent)
    root.put("eliminations", career.eliminations)
    root.put("deaths", career.deaths)
    root.put("assists", career.assists)
    root.put("accuracyPercent", career.accuracyPercent)
    root.put("cratePickups", career.cratePickups)
    root.put("riftCaptures", career.riftCaptures)
    root.put("pilotCompletedLives", summary.pilotCompletedLives)
    root.put("pilotTotalAliveSec", summary.pilotTotalAliveSec.toDouble())
    root.put("pilotAvgSurvivalSec", summary.pilotAvgSurvivalSec.toDouble())
    root.put("pilotLastSurvivalSec", summary.pilotLastSurvivalSec.toDouble())
    root.put("pilotMaxSurvivalSec", summary.pilotMaxSurvivalSec.toDouble())
    root.put("botCompletedLives", summary.botCompletedLives)
    root.put("botTotalAliveSec", summary.botTotalAliveSec.toDouble())
    root.put("botAvgSurvivalSec", summary.botAvgSurvivalSec.toDouble())
    root.put("botMaxSurvivalSec", summary.botMaxSurvivalSec.toDouble())
    val shipsArr = JSONArray()
    for (entry in summary.perShip) {
      shipsArr.put(
        JSONObject().apply {
          put("shipId", entry.shipId)
          put("shipName", entry.shipName)
          put("shipResonance", getShipResonance(entry.shipId, uid))
          put("completedLives", entry.completedLives)
          put("avgSurvivalSec", entry.avgSurvivalSec.toDouble())
          put("lastSurvivalSec", entry.lastSurvivalSec.toDouble())
          put("maxSurvivalSec", entry.maxSurvivalSec.toDouble())
          put("minSurvivalSec", entry.minSurvivalSec.toDouble())
          put("totalAliveSec", entry.totalAliveSec.toDouble())
          put("botCompletedLives", entry.botCompletedLives)
          put("botAvgSurvivalSec", entry.botAvgSurvivalSec.toDouble())
          put("botMaxSurvivalSec", entry.botMaxSurvivalSec.toDouble())
        }
      )
    }
    root.put("perShip", shipsArr)
    val recentArr = JSONArray()
    summary.recentLives.forEach { recentArr.put(it.toJson()) }
    root.put("recentCompletedLives", recentArr)
    val tapsArr = JSONArray()
    hubTaps.forEach { tapsArr.put(it.toJson()) }
    root.put("hubTapTelemetry", tapsArr)
    root.put("rsiGateStatus", evaluateRsiGateStatus().toJson())
    return root.toString(2)
  }

  fun exportSurvivalTelemetryHtmlSpreadsheet(
    callsign: String,
    liveResonance: Int,
    uid: String? = null,
  ): String {
    val buildVer = com.example.ui.CURRENT_RIFT_BUILD_VERSION
    val summary = getPilotSurvivalTelemetrySummary(uid)
    val career = getPilotCareerStatsSummary(uid)
    val hubTaps = getHubTapTelemetryHistory()
    val peakResonance = kotlin.math.max(liveResonance, getPeakResonance(uid))
    val conduitRankTier =
      com.example.engine.RiftProgressionCatalog.getConduitTierForResonance(liveResonance).title
    val startingMatchResonance =
      com.example.engine.RiftProgressionCatalog.computeStartingBountyForResonance(liveResonance)
    fun esc(raw: String): String =
      raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
    val fmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
    val nowStr = fmt.format(java.util.Date())
    val sb = StringBuilder()
    sb.appendLine("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\"/>")
    sb.appendLine("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"/>")
    sb.appendLine("<title>Rift Full Telemetry Sheet - ${esc(callsign)}</title>")
    sb.appendLine("<style>")
    sb.appendLine("body{background:#02050B;color:#E2E8F0;font-family:ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;margin:0;padding:16px;}")
    sb.appendLine("h1{color:#00F5D4;font-size:17px;margin:0 0 4px 0;letter-spacing:1px;}")
    sb.appendLine("h2{color:#38BDF8;font-size:13px;margin:16px 0 8px 0;letter-spacing:0.8px;}")
    sb.appendLine(".sub{color:#94A3B8;font-size:11px;margin-bottom:12px;}")
    sb.appendLine(".kpis{display:grid;grid-template-columns:repeat(auto-fit,minmax(145px,1fr));gap:8px;margin-bottom:14px;}")
    sb.appendLine(".kpi{background:#091528;border:1px solid #1E3A5F;border-radius:8px;padding:9px;}")
    sb.appendLine(".kpi .lbl{color:#94A3B8;font-size:10px;}")
    sb.appendLine(".kpi .val{color:#FFD700;font-size:15px;font-weight:800;margin-top:3px;}")
    sb.appendLine(".filters{display:flex;flex-wrap:wrap;gap:8px;align-items:center;background:#081426;border:1px solid #284B73;border-radius:8px;padding:9px 10px;margin-bottom:14px;}")
    sb.appendLine(".filters label{color:#94A3B8;font-size:10px;font-weight:700;display:flex;align-items:center;gap:5px;}")
    sb.appendLine(".filters select,.filters input,.filters button{background:#040A16;color:#E2E8F0;border:1px solid #38BDF8;border-radius:6px;padding:5px 8px;font-family:inherit;font-size:11px;}")
    sb.appendLine(".filters button{background:#0B253A;color:#00F5D4;font-weight:800;cursor:pointer;}")
    sb.appendLine(".count{color:#00F5D4;font-size:11px;font-weight:700;margin-left:auto;}")
    sb.appendLine("table{width:100%;border-collapse:collapse;background:#060D1A;border:1px solid #1E3A5F;font-size:11px;}")
    sb.appendLine("th{background:#0D1F38;color:#00F5D4;text-align:left;padding:7px 8px;border-bottom:1px solid #38BDF8;position:sticky;top:0;}")
    sb.appendLine("td{padding:6px 8px;border-bottom:1px solid #13233A;color:#E2E8F0;}")
    sb.appendLine("tr:nth-child(even) td{background:#081224;}")
    sb.appendLine(".num{text-align:right;font-variant-numeric:tabular-nums;}")
    sb.appendLine(".warn{color:#FB7185;font-weight:700;}")
    sb.appendLine(".good{color:#34D399;font-weight:700;}")
    sb.appendLine("</style></head><body>")
    sb.appendLine("<h1>RIFT FULL PILOT, SURVIVAL &amp; HUB TAP TELEMETRY SHEET (BUILD #$buildVer)</h1>")
    sb.appendLine("<div class=\"sub\">PILOT: ${esc(callsign)} &bull; CONDUIT TIER: ${esc(conduitRankTier)} &bull; LIVE RESONANCE: $liveResonance &bull; PEAK RESONANCE: $peakResonance &bull; START RESONANCE: $startingMatchResonance &bull; GENERATED: ${esc(nowStr)}</div>")
    sb.appendLine("<div class=\"kpis\">")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">CONDUIT RANK TIER</div><div class=\"val\">${esc(conduitRankTier)}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">LIVE / PEAK / START RESONANCE</div><div class=\"val\">$liveResonance / $peakResonance / $startingMatchResonance</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">PILOT AVG SURVIVAL</div><div class=\"val\">${formatSurvivalDurationSec(summary.pilotAvgSurvivalSec)}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">LATEST COMPLETED LIFE</div><div class=\"val\">${formatSurvivalDurationSec(summary.pilotLastSurvivalSec)}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">LONGEST PILOT LIFE</div><div class=\"val\">${formatSurvivalDurationSec(summary.pilotMaxSurvivalSec)}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">MATCHES / WIN %</div><div class=\"val\">${career.matchesPlayed} (${career.winPercent}%)</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">ELIMS / DEATHS / ASSISTS</div><div class=\"val\">${career.eliminations} / ${career.deaths} / ${career.assists}</div></div>")
    sb.appendLine("<div class=\"kpi\"><div class=\"lbl\">ACCURACY / CRATES / CAPS</div><div class=\"val\">${career.accuracyPercent}% &bull; ${career.cratePickups} &bull; ${career.riftCaptures}</div></div>")
    sb.appendLine("</div>")
    sb.appendLine("<div class=\"filters\">")
    sb.appendLine("<label>HULL <select id=\"fHull\" onchange=\"applyFilters()\"><option value=\"ALL\">ALL HULLS</option>")
    for (entry in summary.perShip) {
      sb.appendLine("<option value=\"${esc(entry.shipName.uppercase(java.util.Locale.US))}\">${esc(entry.shipName)}</option>")
    }
    sb.appendLine("</select></label>")
    sb.appendLine("<label>ACTOR <select id=\"fActor\" onchange=\"applyFilters()\"><option value=\"ALL\">ALL ACTORS</option><option value=\"PILOT\">LOCAL PILOT</option><option value=\"BOT\">AI BOTS</option><option value=\"REMOTE\">REMOTE PILOTS</option></select></label>")
    sb.appendLine("<label>SESSION <select id=\"fSession\" onchange=\"applyFilters()\"><option value=\"ALL\">ALL SESSIONS</option><option value=\"PUBLIC\">PUBLIC RIFTS</option><option value=\"CUSTOM\">CUSTOM SANDBOX</option></select></label>")
    sb.appendLine("<label>HUB VIEW <select id=\"fHubView\" onchange=\"applyFilters()\"><option value=\"ALL\">ALL HUB VIEWS</option>")
    hubTaps.map { it.activeHubView.uppercase(java.util.Locale.US) }.distinct().sorted().forEach { v ->
      sb.appendLine("<option value=\"${esc(v)}\">${esc(v)}</option>")
    }
    sb.appendLine("</select></label>")
    sb.appendLine("<label>SEARCH <input id=\"fSearch\" type=\"text\" placeholder=\"Mode, callsign, control tag...\" oninput=\"applyFilters()\"/></label>")
    sb.appendLine("<button type=\"button\" onclick=\"resetFilters()\">RESET</button>")
    sb.appendLine("<span id=\"fCount\" class=\"count\">SHOWING ${summary.perShip.size} HULLS &bull; ${summary.recentLives.size} LIVES &bull; ${hubTaps.size} HUB TAPS</span>")
    sb.appendLine("</div>")
    sb.appendLine("<h2>PER-SHIP SURVIVAL &amp; RESONANCE BREAKDOWN (8 HULLS)</h2>")
    sb.appendLine("<table id=\"hullTable\"><thead><tr><th>HULL</th><th class=\"num\">RESONANCE</th><th class=\"num\">PILOT LIVES</th><th class=\"num\">AVG ALIVE</th><th class=\"num\">LAST LIFE</th><th class=\"num\">MAX LIFE</th><th class=\"num\">MIN LIFE</th><th class=\"num\">BOT LIVES</th><th class=\"num\">BOT AVG</th></tr></thead><tbody>")
    for (entry in summary.perShip) {
      val res = getShipResonance(entry.shipId, uid)
      val avgClass = when {
        entry.completedLives == 0 -> ""
        entry.avgSurvivalSec < 12f -> " warn"
        entry.avgSurvivalSec >= 30f -> " good"
        else -> ""
      }
      val hullKey = esc(entry.shipName.uppercase(java.util.Locale.US))
      sb.appendLine(
        "<tr data-hull=\"$hullKey\"><td>${esc(entry.shipName)}</td>" +
          "<td class=\"num\">$res</td>" +
          "<td class=\"num\">${entry.completedLives}</td>" +
          "<td class=\"num$avgClass\">${formatSurvivalDurationSec(entry.avgSurvivalSec)}</td>" +
          "<td class=\"num\">${formatSurvivalDurationSec(entry.lastSurvivalSec)}</td>" +
          "<td class=\"num\">${formatSurvivalDurationSec(entry.maxSurvivalSec)}</td>" +
          "<td class=\"num\">${formatSurvivalDurationSec(entry.minSurvivalSec)}</td>" +
          "<td class=\"num\">${entry.botCompletedLives}</td>" +
          "<td class=\"num\">${formatSurvivalDurationSec(entry.botAvgSurvivalSec)}</td></tr>"
      )
    }
    sb.appendLine("</tbody></table>")
    sb.appendLine("<h2>RECENT COMPLETED LIVES LOG (LATEST ${summary.recentLives.size})</h2>")
    sb.appendLine("<table id=\"lifeTable\"><thead><tr><th>TIME</th><th>ACTOR</th><th>HULL</th><th>MODE</th><th class=\"num\">DMG TAKEN %</th><th class=\"num\">FLUX COST %</th><th class=\"num\">ALIVE</th><th>END REASON</th><th class=\"num\">ELIMS</th><th class=\"num\">ACC %</th><th>FRAME BUILD</th><th>KILLER SHIP</th><th class=\"num\">DMG DEALT</th><th class=\"num\">DMG TAKEN</th></tr></thead><tbody>")
    for (rec in summary.recentLives) {
      val actor = when {
        rec.isLocalPilot -> "PILOT"
        rec.isHuman -> "REMOTE"
        else -> "BOT"
      }
      val sess = if (rec.isCustomGame) "CUSTOM" else "PUBLIC"
      val hullKey = esc(rec.shipName.uppercase(java.util.Locale.US))
      val tStr = fmt.format(java.util.Date(rec.timestampMs))
      val aliveCls = if (rec.aliveDurationSec < 12f) " warn" else if (rec.aliveDurationSec >= 30f) " good" else ""
      sb.appendLine(
        "<tr data-hull=\"$hullKey\" data-actor=\"$actor\" data-session=\"$sess\"><td>${esc(tStr)}</td><td>$actor (${esc(rec.callsign)})</td><td>${esc(rec.shipName)}</td>" +
          "<td>${esc(rec.modeId)}${if (rec.isCustomGame) " [CUSTOM]" else ""}</td>" +
          "<td class=\"num\">${rec.damageTakenScalePct}%</td>" +
          "<td class=\"num\">${rec.weaponFluxCostScalePct}%</td>" +
          "<td class=\"num$aliveCls\">${formatSurvivalDurationSec(rec.aliveDurationSec)}</td>" +
          "<td>${esc(rec.endReason)}</td>" +
          "<td class=\"num\">${rec.killsInLife}</td>" +
          "<td class=\"num\">${rec.accuracyPct}%</td>" +
          "<td>${esc(rec.riftFrameBuildCode.ifBlank { "-" })}</td>" +
          "<td>${esc(rec.killerShipName.ifBlank { "-" })}</td>" +
          "<td class=\"num\">${rec.damageDealtInLife.toInt()}</td>" +
          "<td class=\"num\">${rec.damageTakenInLife.toInt()}</td></tr>"
      )
    }
    sb.appendLine("</tbody></table>")
    sb.appendLine("<h2>RIFT HUB NON-TEXT TAP TELEMETRY (LATEST ${hubTaps.size})</h2>")
    sb.appendLine("<table id=\"tapTable\"><thead><tr><th>TIME</th><th>ACTIVE HUB VIEW</th><th>TARGET CONTROL TAG</th><th>DEAD TAP</th><th class=\"num\">RAGE</th><th>TAP SEQUENCE</th><th class=\"num\">TAP X (0..1)</th><th class=\"num\">TAP Y (0..1)</th></tr></thead><tbody>")
    for (tap in hubTaps) {
      val tStr = fmt.format(java.util.Date(tap.timestampMs))
      val vKey = esc(tap.activeHubView.uppercase(java.util.Locale.US))
      val deadCls = if (tap.isDeadTap) " warn" else ""
      sb.appendLine(
        "<tr data-hubview=\"$vKey\"><td>${esc(tStr)}</td><td>${esc(tap.activeHubView)}</td><td>${esc(tap.targetControlTag)}</td>" +
          "<td class=\"$deadCls\">${if (tap.isDeadTap) "YES" else "NO"}</td>" +
          "<td class=\"num$deadCls\">x${tap.rageRepeatCount}</td>" +
          "<td>${esc(tap.tapSequenceString.ifBlank { "-" })}</td>" +
          "<td class=\"num\">${String.format(java.util.Locale.US, "%.3f", tap.tapXNorm)}</td>" +
          "<td class=\"num\">${String.format(java.util.Locale.US, "%.3f", tap.tapYNorm)}</td></tr>"
      )
    }
    sb.appendLine("</tbody></table>")
    sb.appendLine("<script>")
    sb.appendLine("function applyFilters(){")
    sb.appendLine("var hull=document.getElementById('fHull').value;")
    sb.appendLine("var actor=document.getElementById('fActor').value;")
    sb.appendLine("var sess=document.getElementById('fSession').value;")
    sb.appendLine("var hv=document.getElementById('fHubView').value;")
    sb.appendLine("var q=(document.getElementById('fSearch').value||'').toUpperCase();")
    sb.appendLine("var hc=0,lc=0,tc=0;")
    sb.appendLine("var hRows=document.querySelectorAll('#hullTable tbody tr');")
    sb.appendLine("for(var i=0;i<hRows.length;i++){var r=hRows[i];var ok=(hull==='ALL'||r.getAttribute('data-hull')===hull)&&(q===''||r.textContent.toUpperCase().indexOf(q)>=0);r.style.display=ok?'':'none';if(ok)hc++;}")
    sb.appendLine("var lRows=document.querySelectorAll('#lifeTable tbody tr');")
    sb.appendLine("for(var j=0;j<lRows.length;j++){var lr=lRows[j];var okL=(hull==='ALL'||lr.getAttribute('data-hull')===hull)&&(actor==='ALL'||lr.getAttribute('data-actor')===actor)&&(sess==='ALL'||lr.getAttribute('data-session')===sess)&&(q===''||lr.textContent.toUpperCase().indexOf(q)>=0);lr.style.display=okL?'':'none';if(okL)lc++;}")
    sb.appendLine("var tRows=document.querySelectorAll('#tapTable tbody tr');")
    sb.appendLine("for(var k=0;k<tRows.length;k++){var tr=tRows[k];var okT=(hv==='ALL'||tr.getAttribute('data-hubview')===hv)&&(q===''||tr.textContent.toUpperCase().indexOf(q)>=0);tr.style.display=okT?'':'none';if(okT)tc++;}")
    sb.appendLine("document.getElementById('fCount').textContent='SHOWING '+hc+' HULLS \\u2022 '+lc+' LIVES \\u2022 '+tc+' HUB TAPS';")
    sb.appendLine("}")
    sb.appendLine("function resetFilters(){document.getElementById('fHull').value='ALL';document.getElementById('fActor').value='ALL';document.getElementById('fSession').value='ALL';document.getElementById('fHubView').value='ALL';document.getElementById('fSearch').value='';applyFilters();}")
    sb.appendLine("</script></body></html>")
    return sb.toString()
  }

  fun getPersistedCommsMessages(): List<SyndicateChatMessage> {
    val raw = userSettingsPrefs.getString(KEY_PERSISTED_COMMS_JSON, "[]") ?: "[]"
    val out = mutableListOf<SyndicateChatMessage>()
    try {
      val arr = JSONArray(raw)
      for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val label = o.optString("timestampLabel", "").trim()
        if (label.startsWith("#WING-") || label.startsWith("#VOICE-")) continue
        val id = o.optString("id", "").trim()
        if (id.isEmpty()) continue
        out.add(
          SyndicateChatMessage(
            id = id,
            senderUid = o.optString("senderUid", ""),
            senderCallsign = o.optString("senderCallsign", "PILOT"),
            senderSyndicateTag = sanitizeSyndicateTag(o.optString("senderSyndicateTag", "")),
            timestampLabel = label.ifEmpty { "#sector-lounge" },
            messageText = o.optString("messageText", ""),
            isArmadaRecruitBanner = o.optBoolean("isArmadaRecruitBanner", false),
            armadaName = o.optString("armadaName", ""),
            armadaCurrentSize = o.optInt("armadaCurrentSize", 1).coerceIn(1, 5),
            armadaMaxSize = o.optInt("armadaMaxSize", 5).coerceIn(1, 5),
            armadaObjective = o.optString("armadaObjective", ""),
            requestSent = o.optBoolean("requestSent", false),
            createdAtMs = o.optLong("createdAtMs", 0L),
          )
        )
      }
    } catch (_: Exception) {}
    return out
  }

  fun savePersistedCommsMessages(messages: List<SyndicateChatMessage>) {
    val filtered =
      messages
        .filter { m ->
          val lbl = m.timestampLabel.trim().uppercase(Locale.US)
          !lbl.startsWith("#WING-") && !lbl.startsWith("#VOICE-") && m.messageText.isNotBlank()
        }
        .distinctBy { it.id }
        .takeLast(120)
    val arr = JSONArray()
    for (m in filtered) {
      arr.put(
        JSONObject().apply {
          put("id", m.id)
          put("senderUid", m.senderUid)
          put("senderCallsign", m.senderCallsign)
          put("senderSyndicateTag", m.senderSyndicateTag)
          put("timestampLabel", m.timestampLabel)
          put("messageText", m.messageText)
          put("isArmadaRecruitBanner", m.isArmadaRecruitBanner)
          put("armadaName", m.armadaName)
          put("armadaCurrentSize", m.armadaCurrentSize)
          put("armadaMaxSize", m.armadaMaxSize)
          put("armadaObjective", m.armadaObjective)
          put("requestSent", m.requestSent)
          put("createdAtMs", m.createdAtMs)
        }
      )
    }
    userSettingsPrefs.edit().putString(KEY_PERSISTED_COMMS_JSON, arr.toString()).apply()
  }

  fun getLastReadCommsTimestampMs(): Long =
    userSettingsPrefs.getLong(KEY_LAST_READ_COMMS_MS, 0L).coerceAtLeast(0L)

  fun setLastReadCommsTimestampMs(timestampMs: Long = System.currentTimeMillis()) {
    userSettingsPrefs.edit().putLong(KEY_LAST_READ_COMMS_MS, timestampMs.coerceAtLeast(0L)).apply()
  }

  fun recordHubTapTelemetry(
    tapXNorm: Float,
    tapYNorm: Float,
    activeHubView: String,
    targetControlTag: String,
  ) {
    val cleanRecord =
      HubTapTelemetryRecord(
        timestampMs = System.currentTimeMillis(),
        tapXNorm = tapXNorm.coerceIn(0f, 1f),
        tapYNorm = tapYNorm.coerceIn(0f, 1f),
        activeHubView = activeHubView.trim().take(32).ifEmpty { "HUB_MAIN" },
        targetControlTag = targetControlTag.trim().take(40).ifEmpty { "BACKGROUND" },
      )
    val existing = getHubTapTelemetryHistory().toMutableList()
    existing.add(0, cleanRecord)
    val capped = existing.take(120)
    val arr = JSONArray()
    capped.forEach { arr.put(it.toJson()) }
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_HISTORY_JSON, arr.toString()).apply()
  }

  fun getHubTapTelemetryHistory(): List<HubTapTelemetryRecord> {
    val raw = userSettingsPrefs.getString(KEY_HUB_TAP_HISTORY_JSON, "[]") ?: "[]"
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(HubTapTelemetryRecord.fromJson(obj))
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun clearHubTapTelemetryHistory() {
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_HISTORY_JSON, "[]").apply()
  }

  fun recordRiftHubTap(xNorm: Float, yNorm: Float, nodeName: String, activeHubView: String = "HUB_MAIN") {
    recordHubTapTelemetry(
      tapXNorm = xNorm,
      tapYNorm = yNorm,
      activeHubView = activeHubView,
      targetControlTag = nodeName,
    )
    val entry =
      String.format(
        Locale.US,
        "%s:%.2f,%.2f",
        nodeName.take(10),
        xNorm.coerceIn(0f, 1f),
        yNorm.coerceIn(0f, 1f),
      )
    val existing =
      (userSettingsPrefs.getString(KEY_HUB_TAP_BUFFER, "") ?: "")
        .split(";")
        .filter { it.isNotBlank() }
        .toMutableList()
    existing.add(entry)
    val capped = existing.takeLast(24)
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_BUFFER, capped.joinToString(";")).apply()
  }

  fun drainRiftHubTapSummary(minCountToFlush: Int = 8): String? {
    val existing =
      (userSettingsPrefs.getString(KEY_HUB_TAP_BUFFER, "") ?: "")
        .split(";")
        .filter { it.isNotBlank() }
    if (existing.size < minCountToFlush) return null
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_BUFFER, "").apply()
    return existing.takeLast(12).joinToString(";").take(235)
  }

  // ==================== BUILD #199 RSI TELEMETRY GATE, DEAD-TAP ENGINE & LOCAL OUTBOX ====================

  private fun pacificDayStamp(nowMs: Long = System.currentTimeMillis()): Int {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"))
    cal.timeInMillis = nowMs
    return cal.get(Calendar.YEAR) * 10_000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH)
  }

  fun computeNextMidnightPacificMs(nowMs: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"))
    cal.timeInMillis = nowMs
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_YEAR, 1)
    return cal.timeInMillis
  }

  fun getRsiTelemetryMode(): RsiTelemetryMode {
    val raw = userSettingsPrefs.getString(KEY_RSI_TELEMETRY_MODE, RsiTelemetryMode.AUTO.name) ?: RsiTelemetryMode.AUTO.name
    return runCatching { RsiTelemetryMode.valueOf(raw.trim().uppercase(Locale.US)) }
      .getOrDefault(RsiTelemetryMode.AUTO)
  }

  fun setRsiTelemetryMode(mode: RsiTelemetryMode) {
    userSettingsPrefs.edit().putString(KEY_RSI_TELEMETRY_MODE, mode.name).apply()
  }

  fun getRsiDailyUploadCount(nowMs: Long = System.currentTimeMillis()): Int {
    val today = pacificDayStamp(nowMs)
    val storedDay = userSettingsPrefs.getInt(KEY_RSI_DAILY_UPLOAD_DAY, 0)
    if (storedDay != today) {
      userSettingsPrefs
        .edit()
        .putInt(KEY_RSI_DAILY_UPLOAD_DAY, today)
        .putInt(KEY_RSI_DAILY_UPLOAD_COUNT, 0)
        .apply()
      return 0
    }
    return userSettingsPrefs.getInt(KEY_RSI_DAILY_UPLOAD_COUNT, 0).coerceAtLeast(0)
  }

  fun tripRsiQuotaPauseUntilMidnightPt(reason: String, nowMs: Long = System.currentTimeMillis()) {
    val untilMs = computeNextMidnightPacificMs(nowMs)
    val cleanReason = reason.trim().take(64).ifEmpty { "AUTO-PAUSED UNTIL PT RESET" }
    userSettingsPrefs
      .edit()
      .putLong(KEY_RSI_QUOTA_PAUSED_UNTIL_MS, untilMs)
      .putString(KEY_RSI_LAST_UPLOAD_ERROR, cleanReason)
      .apply()
  }

  fun recordRsiUploadFailure(errorMsg: String) {
    userSettingsPrefs
      .edit()
      .putString(KEY_RSI_LAST_UPLOAD_ERROR, errorMsg.trim().take(96))
      .apply()
  }

  fun evaluateRsiGateStatus(
    nowMs: Long = System.currentTimeMillis(),
    activeOnlinePilots: Int = 1,
  ): RsiTelemetryGateStatus {
    val mode = getRsiTelemetryMode()
    val rawPausedUntil = userSettingsPrefs.getLong(KEY_RSI_QUOTA_PAUSED_UNTIL_MS, 0L)
    val isQuotaPaused = rawPausedUntil > nowMs
    val effectivePausedUntil = if (isQuotaPaused) rawPausedUntil else 0L
    val lastOkMs = userSettingsPrefs.getLong(KEY_RSI_LAST_UPLOAD_OK_MS, 0L).coerceAtLeast(0L)
    val lastErr = userSettingsPrefs.getString(KEY_RSI_LAST_UPLOAD_ERROR, "") ?: ""
    val hasPending = !peekPendingRsiOutboxJson().isNullOrBlank()
    val (allowed, reason) =
      when (mode) {
        RsiTelemetryMode.OFF -> false to "OFF BY ARCHITECT"
        RsiTelemetryMode.FORCE_ON ->
          if (isQuotaPaused) false to "AUTO-PAUSED UNTIL PT RESET"
          else true to ""
        RsiTelemetryMode.AUTO ->
          when {
            isQuotaPaused -> false to "AUTO-PAUSED UNTIL PT RESET"
            activeOnlinePilots > 25 -> false to "AUTO-PAUSED HIGH CONCURRENCY"
            else -> true to ""
          }
      }
    return RsiTelemetryGateStatus(
      mode = mode,
      isUploadAllowed = allowed,
      pausedReason = reason,
      pausedUntilMs = effectivePausedUntil,
      hasPendingSession = hasPending,
      lastUploadOkMs = lastOkMs,
      lastUploadError = lastErr,
    )
  }

  fun recordHubTapWithOutcome(
    tapXNorm: Float,
    tapYNorm: Float,
    activeHubView: String,
    targetControlTag: String,
    stateChanged: Boolean,
  ): HubTapTelemetryRecord {
    val nowMs = System.currentTimeMillis()
    val clampedX = tapXNorm.coerceIn(0f, 1f)
    val clampedY = tapYNorm.coerceIn(0f, 1f)
    val cleanView = activeHubView.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(24).ifEmpty { "HUB_MAIN" }
    val cleanTag = targetControlTag.trim().replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(32).ifEmpty { "BACKGROUND" }
    val existing = getHubTapTelemetryHistory().toMutableList()

    var priorClusterCount = 0
    for (prev in existing) {
      if (nowMs - prev.timestampMs > 1800L) break
      val dist = hypot((clampedX - prev.tapXNorm).toDouble(), (clampedY - prev.tapYNorm).toDouble()).toFloat()
      if (dist <= 0.045f) {
        priorClusterCount++
      }
    }
    val rageCount = (priorClusterCount + 1).coerceIn(1, 99)
    val isDeadTap = !stateChanged

    val recentChain = existing.take(5).reversed()
    val seqParts = mutableListOf<String>()
    var prevTs = recentChain.firstOrNull()?.timestampMs ?: nowMs
    for (item in recentChain) {
      val delta = (item.timestampMs - prevTs).coerceAtLeast(0L)
      prevTs = item.timestampMs
      val token =
        if (item.isDeadTap) {
          String.format(
            Locale.US,
            "%s:DEAD@%.2f,%.2fx%d(%dms)",
            item.activeHubView.take(14),
            item.tapXNorm,
            item.tapYNorm,
            item.rageRepeatCount,
            delta,
          )
        } else {
          String.format(
            Locale.US,
            "%s:%s(%dms)",
            item.activeHubView.take(14),
            item.targetControlTag.take(14),
            delta,
          )
        }
      seqParts.add(token)
    }
    val currentDelta = if (recentChain.isEmpty()) 0L else (nowMs - prevTs).coerceAtLeast(0L)
    val currentToken =
      if (isDeadTap) {
        String.format(
          Locale.US,
          "%s:DEAD@%.2f,%.2fx%d(%dms)",
          cleanView.take(14),
          clampedX,
          clampedY,
          rageCount,
          currentDelta,
        )
      } else {
        String.format(
          Locale.US,
          "%s:%s(%dms)",
          cleanView.take(14),
          cleanTag.take(14),
          currentDelta,
        )
      }
    seqParts.add(currentToken)
    val rawSeq = seqParts.joinToString("->")
    val tapSequence = if (rawSeq.length > 220) rawSeq.takeLast(220) else rawSeq

    val cleanRecord =
      HubTapTelemetryRecord(
        timestampMs = nowMs,
        tapXNorm = clampedX,
        tapYNorm = clampedY,
        activeHubView = cleanView,
        targetControlTag = cleanTag,
        stateChanged = stateChanged,
        isDeadTap = isDeadTap,
        rageRepeatCount = rageCount,
        tapSequenceString = tapSequence,
      )
    existing.add(0, cleanRecord)
    val capped = existing.take(120)
    val arr = JSONArray()
    capped.forEach { arr.put(it.toJson()) }
    userSettingsPrefs.edit().putString(KEY_HUB_TAP_HISTORY_JSON, arr.toString()).apply()
    appendTapToActiveRsiSession(cleanRecord)
    return cleanRecord
  }

  private fun readActiveRsiSessionJsonObject(): JSONObject {
    val raw = userSettingsPrefs.getString(KEY_RSI_ACTIVE_SESSION_JSON, null)
    if (raw.isNullOrBlank()) return JSONObject()
    return runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
  }

  private fun writeActiveRsiSessionJsonObject(obj: JSONObject) {
    val existingSid = userSettingsPrefs.getString(KEY_RSI_ACTIVE_SESSION_ID, "") ?: ""
    val activeSid = existingSid.ifBlank { SESSION_INSTANCE_ID }
    userSettingsPrefs
      .edit()
      .putString(KEY_RSI_ACTIVE_SESSION_ID, activeSid)
      .putString(KEY_RSI_ACTIVE_SESSION_JSON, obj.toString())
      .apply()
  }

  fun appendLifeToActiveRsiSession(record: CompletedShipLifeRecord) {
    val root = readActiveRsiSessionJsonObject()
    val prevArr = root.optJSONArray("lives") ?: JSONArray()
    val list = mutableListOf<JSONObject>()
    for (i in 0 until prevArr.length()) {
      prevArr.optJSONObject(i)?.let { list.add(it) }
    }
    list.add(record.toJson())
    val trimmed = if (list.size > 35) list.takeLast(35) else list
    val nextArr = JSONArray()
    trimmed.forEach { nextArr.put(it) }
    root.put("lives", nextArr)
    writeActiveRsiSessionJsonObject(root)
  }

  private fun appendTapToActiveRsiSession(record: HubTapTelemetryRecord) {
    val root = readActiveRsiSessionJsonObject()
    val prevArr = root.optJSONArray("taps") ?: JSONArray()
    val list = mutableListOf<JSONObject>()
    for (i in 0 until prevArr.length()) {
      prevArr.optJSONObject(i)?.let { list.add(it) }
    }
    list.add(record.toJson())
    val trimmed = if (list.size > 48) list.takeLast(48) else list
    val nextArr = JSONArray()
    trimmed.forEach { nextArr.put(it) }
    root.put("taps", nextArr)
    writeActiveRsiSessionJsonObject(root)
  }

  fun mergePerfSnapshotIntoActiveRsiSession(snap: RsiControlAndPerfSnapshot) {
    val root = readActiveRsiSessionJsonObject()
    val existing = RsiControlAndPerfSnapshot.fromJson(root.optJSONObject("perf"))
    val mergedAvgFps =
      when {
        existing.avgFps > 0f && snap.avgFps > 0f -> (existing.avgFps + snap.avgFps) * 0.5f
        snap.avgFps > 0f -> snap.avgFps
        else -> existing.avgFps
      }
    val mergedMinFps =
      when {
        existing.minFps > 0 && snap.minFps > 0 -> kotlin.math.min(existing.minFps, snap.minFps)
        snap.minFps > 0 -> snap.minFps
        else -> existing.minFps
      }
    val mergedLowFpsPct =
      when {
        existing.avgFps > 0f && snap.avgFps > 0f -> (existing.lowFpsPct + snap.lowFpsPct) * 0.5f
        snap.avgFps > 0f -> snap.lowFpsPct
        else -> existing.lowFpsPct
      }
    val mergedAbandoned =
      (existing.abandonedFlowsCsv.split(",") + snap.abandonedFlowsCsv.split(","))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(",")
        .take(120)

    val merged =
      RsiControlAndPerfSnapshot(
        combatMissTaps = existing.combatMissTaps + snap.combatMissTaps.coerceAtLeast(0),
        secondaryDragAims = existing.secondaryDragAims + snap.secondaryDragAims.coerceAtLeast(0),
        secondaryQuickTaps = existing.secondaryQuickTaps + snap.secondaryQuickTaps.coerceAtLeast(0),
        secondaryCancels = existing.secondaryCancels + snap.secondaryCancels.coerceAtLeast(0),
        avgFps = mergedAvgFps,
        minFps = mergedMinFps,
        lowFpsPct = mergedLowFpsPct,
        netSnapBacks = existing.netSnapBacks + snap.netSnapBacks.coerceAtLeast(0),
        netHostMigrations = existing.netHostMigrations + snap.netHostMigrations.coerceAtLeast(0),
        netStallEvents = existing.netStallEvents + snap.netStallEvents.coerceAtLeast(0),
        welcomeChoice = snap.welcomeChoice.ifBlank { existing.welcomeChoice },
        maxHubGuideStep = kotlin.math.max(existing.maxHubGuideStep, snap.maxHubGuideStep),
        maxPracticeStep = kotlin.math.max(existing.maxPracticeStep, snap.maxPracticeStep),
        abandonedFlowsCsv = mergedAbandoned,
        hudOverridesSummary = snap.hudOverridesSummary.ifBlank { existing.hudOverridesSummary },
        deviceModel = snap.deviceModel.ifBlank { existing.deviceModel },
        androidSdk = if (snap.androidSdk > 0) snap.androidSdk else existing.androidSdk,
        screenBucket = if (snap.deviceModel.isNotBlank() || snap.androidSdk > 0) snap.screenBucket else existing.screenBucket,
        lastNonFatalErrorTag = snap.lastNonFatalErrorTag.ifBlank { existing.lastNonFatalErrorTag },
      )
    root.put("perf", merged.toJson())
    writeActiveRsiSessionJsonObject(root)
  }

  private fun buildCappedOutboxBundleJson(
    callsign: String,
    uid: String,
    buildVersion: Int,
    activeObj: JSONObject,
    sealedAtMs: Long,
  ): String {
    val livesList = mutableListOf<JSONObject>()
    activeObj.optJSONArray("lives")?.let { arr ->
      for (i in 0 until arr.length()) {
        arr.optJSONObject(i)?.let { livesList.add(it) }
      }
    }
    val tapsList = mutableListOf<JSONObject>()
    activeObj.optJSONArray("taps")?.let { arr ->
      for (i in 0 until arr.length()) {
        arr.optJSONObject(i)?.let { tapsList.add(it) }
      }
    }
    val perfObj = activeObj.optJSONObject("perf") ?: RsiControlAndPerfSnapshot().toJson()

    fun encode(): String {
      val bundle = JSONObject()
      bundle.put("schemaVersion", 1)
      bundle.put("buildVersion", buildVersion)
      bundle.put("uid", uid.trim().take(64))
      bundle.put("callsign", callsign.trim().take(24))
      bundle.put("sealedAtMs", sealedAtMs)
      val lArr = JSONArray()
      livesList.forEach { lArr.put(it) }
      bundle.put("lives", lArr)
      val tArr = JSONArray()
      tapsList.forEach { tArr.put(it) }
      bundle.put("taps", tArr)
      bundle.put("perf", perfObj)
      return bundle.toString()
    }

    var encoded = encode()
    while (encoded.toByteArray(Charsets.UTF_8).size > 26_000 && (livesList.isNotEmpty() || tapsList.isNotEmpty())) {
      if (tapsList.size > livesList.size && tapsList.isNotEmpty()) {
        tapsList.removeAt(0)
      } else if (livesList.isNotEmpty()) {
        livesList.removeAt(0)
      } else if (tapsList.isNotEmpty()) {
        tapsList.removeAt(0)
      }
      encoded = encode()
    }
    return encoded
  }

  private fun hasAnyRsiSessionSamples(obj: JSONObject): Boolean {
    val livesCount = obj.optJSONArray("lives")?.length() ?: 0
    val tapsCount = obj.optJSONArray("taps")?.length() ?: 0
    val hasPerf = obj.optJSONObject("perf") != null
    return livesCount > 0 || tapsCount > 0 || hasPerf
  }

  fun sealPreviousSessionForNextLaunch(
    callsign: String,
    uid: String,
    buildVersion: Int,
    currentSessionId: String = SESSION_INSTANCE_ID,
  ): Boolean {
    val storedSid = userSettingsPrefs.getString(KEY_RSI_ACTIVE_SESSION_ID, "") ?: ""
    if (storedSid.isBlank() || storedSid == currentSessionId) {
      return false
    }
    val activeObj = readActiveRsiSessionJsonObject()
    if (!hasAnyRsiSessionSamples(activeObj)) {
      userSettingsPrefs
        .edit()
        .putString(KEY_RSI_ACTIVE_SESSION_ID, currentSessionId)
        .remove(KEY_RSI_ACTIVE_SESSION_JSON)
        .apply()
      return false
    }
    val payload =
      buildCappedOutboxBundleJson(
        callsign = callsign,
        uid = uid,
        buildVersion = buildVersion,
        activeObj = activeObj,
        sealedAtMs = System.currentTimeMillis(),
      )
    userSettingsPrefs
      .edit()
      .putString(KEY_RSI_PENDING_OUTBOX_JSON, payload)
      .putString(KEY_RSI_ACTIVE_SESSION_ID, currentSessionId)
      .remove(KEY_RSI_ACTIVE_SESSION_JSON)
      .apply()
    return true
  }

  fun sealCurrentSessionForManualFlush(
    callsign: String,
    uid: String,
    buildVersion: Int,
  ): Boolean {
    val activeObj = readActiveRsiSessionJsonObject()
    if (hasAnyRsiSessionSamples(activeObj)) {
      val payload =
        buildCappedOutboxBundleJson(
          callsign = callsign,
          uid = uid,
          buildVersion = buildVersion,
          activeObj = activeObj,
          sealedAtMs = System.currentTimeMillis(),
        )
      userSettingsPrefs
        .edit()
        .putString(KEY_RSI_PENDING_OUTBOX_JSON, payload)
        .putString(KEY_RSI_ACTIVE_SESSION_ID, SESSION_INSTANCE_ID)
        .remove(KEY_RSI_ACTIVE_SESSION_JSON)
        .apply()
      return true
    }
    if (!peekPendingRsiOutboxJson().isNullOrBlank()) {
      return true
    }
    val emptyProbe =
      buildCappedOutboxBundleJson(
        callsign = callsign,
        uid = uid,
        buildVersion = buildVersion,
        activeObj = JSONObject(),
        sealedAtMs = System.currentTimeMillis(),
      )
    userSettingsPrefs
      .edit()
      .putString(KEY_RSI_PENDING_OUTBOX_JSON, emptyProbe)
      .putString(KEY_RSI_ACTIVE_SESSION_ID, SESSION_INSTANCE_ID)
      .apply()
    return true
  }

  fun peekPendingRsiOutboxJson(): String? =
    userSettingsPrefs.getString(KEY_RSI_PENDING_OUTBOX_JSON, null)?.takeIf { it.isNotBlank() }

  fun clearPendingRsiOutboxOnAck(ackMs: Long = System.currentTimeMillis()) {
    val today = pacificDayStamp(ackMs)
    val prevCount = getRsiDailyUploadCount(ackMs)
    userSettingsPrefs
      .edit()
      .remove(KEY_RSI_PENDING_OUTBOX_JSON)
      .putLong(KEY_RSI_LAST_UPLOAD_OK_MS, ackMs)
      .putString(KEY_RSI_LAST_UPLOAD_ERROR, "")
      .putInt(KEY_RSI_DAILY_UPLOAD_DAY, today)
      .putInt(KEY_RSI_DAILY_UPLOAD_COUNT, prevCount + 1)
      .apply()
  }

  companion object {
    val NON_PLAYER_SYNDICATE_TAGS: Set<String> =
      setOf(
        "",
        "GUEST",
        "GUE",
        "GUES",
        "NOV",
        "NOVA",
        "RFT",
        "BOT",
        "SOLO",
        "FREE",
        "NONE",
        "UNAFFILIATED",
        "KSTL",
        "AURL",
        "VRTX",
        "RUST",
      )

    val DRIFTER_NAMES: List<String> =
      listOf(
        "SOLARIS",
        "DRIFTER",
        "NOMAD",
        "PHANTOM",
        "STRIDER",
        "SPECTRE",
        "NOVA",
        "COMET",
        "PULSAR",
        "QUASAR",
        "KESTREL",
        "CORSAIR",
        "RAVEN",
        "FALCON",
        "SHADOW",
        "VECTOR",
        "ZENITH",
        "CYPHER",
        "ASTRAL",
        "HORIZON",
      )

    private const val PREFS_NAME = "rift_permanent_pilot_prefs"
    private const val USER_SETTINGS_PREFS_NAME = "rift_user_settings"
    private const val KEY_PRIMARY_SWORN_UID = "primary_sworn_uid_v90"
    private const val KEY_DRIFTER_CALLSIGN = "drifter_ephemeral_callsign"
    private const val KEY_PERSISTED_COMMS_JSON = "persisted_subspace_comms_v90"
    private const val KEY_HUB_TAP_BUFFER = "rift_hub_tap_buffer_v90"
    private const val KEY_BLOCKED_PILOT_UIDS = "ugc_blocked_pilot_uids"
    private const val KEY_REPORTED_PILOTS_JSON = "ugc_reported_pilots_json"
    private const val KEY_DEVICE_UID = "permanent_device_uid"
    private const val KEY_GUEST_BYPASS = "guest_bypass_enabled"
    private const val KEY_CALLSIGN = "pilot_callsign"
    private const val KEY_CALLSIGN_CHANGE_COUNT = "pilot_callsign_change_count"
    private const val KEY_INITIAL_CALLSIGN_CHOSEN = "pilot_initial_callsign_chosen"
    private const val KEY_SYNDICATE_TAG = "syndicate_tag"
    private const val KEY_SYNDICATE_NAME = "syndicate_name"
    private const val KEY_SYNDICATE_LOCK_UNTIL_MS = "syndicate_lock_until_ms"
    private const val KEY_ARMADA_NAME = "active_armada_name"
    private const val KEY_CUSTOM_SYNDICATES_JSON = "custom_syndicates_json"
    private const val KEY_CUSTOM_FRIENDS_JSON = "custom_friends_json"
    private const val KEY_SHIP_ID = "preferred_ship_id"
    private const val KEY_MODE = "preferred_mode"
    private const val KEY_BOOT_TO_NEXUS_HUB = "boot_to_nexus_hub_v30"
    private const val KEY_SFX_ENABLED = "sfx_enabled"
    private const val KEY_MUSIC_ENABLED = "music_enabled"
    private const val KEY_MUSIC_BPM = "music_bpm"
    private const val KEY_MUSIC_VOLUME = "music_volume"
    private const val KEY_SFX_VOLUME = "sfx_volume"
    private const val KEY_MUSIC_ARCHETYPE_ID = "music_archetype_id"
    private const val KEY_MUSIC_FORGE_PROMPT = "music_forge_prompt"
    private const val KEY_SYNDICATE_CHANNELS_PREFIX = "syndicate_custom_channels_"
    private const val KEY_SYNDICATE_GUESTS_PREFIX = "syndicate_invited_guests_"
    private const val KEY_SYNDICATE_CREST_PREFIX = "syndicate_crest_json_"
    private const val KEY_SYNDICATE_WAR_RECORDS_JSON = "syndicate_war_records_json"
    private const val KEY_PVP_KILLS = "pvp_kills"
    private const val KEY_PVP_DEATHS = "pvp_deaths"
    private const val KEY_PVP_BOUNTY_PEAK = "pvp_bounty_peak"
    private const val KEY_ALL_KILLS = "all_time_kills"
    private const val KEY_ALL_DEATHS = "all_time_deaths"
    private const val KEY_ALL_BOUNTY_PEAK = "all_time_bounty_peak"
    private const val KEY_CONVERGENCES_WON = "convergences_won"
    private const val KEY_HVT_ELIMINATIONS = "hvt_eliminations"
    private const val KEY_GREENS_COLLECTED = "greens_collected"
    private const val KEY_CAMERA_ZOOM = "camera_zoom_level"
    private const val KEY_PLAYFIELD_TEXT_SCALE = "playfield_text_scale"
    private const val KEY_LAST_SEEN_CHANGELOG_BUILD = "last_seen_changelog_build"

    // Pilot Level (1..100), 5 XP Sources & Rift Shards Currency Keys
    private const val KEY_XP_BUFFS = "xp_source_buffs"
    private const val KEY_XP_DAMAGE = "xp_source_damage"
    private const val KEY_XP_ACCURACY = "xp_source_accuracy"
    private const val KEY_XP_BOUNTY_EARNED = "xp_source_bounty_earned"
    private const val KEY_XP_BOUNTY_KILLED = "xp_source_bounty_killed"
    private const val KEY_RIFT_SHARDS = "rift_shards_balance"
    private const val KEY_HIGHEST_MILESTONE_LVL = "highest_milestone_level_claimed"
    private const val KEY_SPENT_CUSTOM_POINTS = "spent_customization_points"
    private const val KEY_UNLOCKED_EXTRA_SLOTS = "unlocked_extra_hull_slots"
    private const val KEY_AI_DESIGN_TOKENS = "ai_ship_design_tokens"
    private const val KEY_ACTIVE_CUSTOM_SLOT_ID = "active_custom_slot_id"
    private const val KEY_SLOT_B_UNLOCKED = "custom_slot_9b_unlocked"
    private const val KEY_SLOT_C_UNLOCKED = "custom_slot_9c_unlocked"
    private const val KEY_SLOT_D_UNLOCKED = "custom_slot_9d_unlocked"
    private const val KEY_SLOT_E_UNLOCKED = "custom_slot_9e_unlocked"
    private const val KEY_CUSTOM_SLOT_PREFIX = "custom_ship_slot_json"
    private const val KEY_ALL_TIME_PEAK_SNAPSHOT = "all_time_peak_bounty_snapshot_json"
    private const val KEY_PVP_PEAK_SNAPSHOT = "pvp_peak_bounty_snapshot_json"
    private const val KEY_SYNDICATE_HISTORY_JSON = "syndicate_service_history_json"
    private const val KEY_FIRST_COMMISSION_MS = "pilot_first_commission_ms"
    private const val KEY_LIVE_RESONANCE = "conduit_live_resonance"
    private const val KEY_PEAK_RESONANCE = "conduit_peak_resonance"
    private const val KEY_RESONANCE_MIGRATED = "conduit_resonance_migrated_v57"
    private const val KEY_SHIP_RESONANCE_PREFIX = "conduit_ship_resonance_v83_"
    private const val KEY_SHIP_RESONANCE_MIGRATED = "conduit_ship_resonance_migrated_v83"
    private const val KEY_SHIP_KILLS_PREFIX = "ship_kills_"
    private const val KEY_SHIP_DEATHS_PREFIX = "ship_deaths_"
    private const val KEY_DAILY_DIRECTIVES_UTC_DAY = "daily_directives_utc_day"
    private const val KEY_DAILY_DIRECTIVE_PROGRESS_PREFIX = "daily_directive_prog_"
    private const val KEY_DAILY_DIRECTIVE_CLAIMED_PREFIX = "daily_directive_claimed_"
    private const val KEY_DAILY_DIRECTIVE_REROLL_SALT_PREFIX = "daily_directive_salt_"
    private const val KEY_DAILY_DIRECTIVE_REROLL_USED = "daily_directive_reroll_used"
    private const val KEY_DAILY_SWEEP_CLAIMED = "daily_directive_sweep_claimed"
    private const val KEY_SWORN_PRACTICE_TUTORIAL_DONE = "sworn_practice_tutorial_done_v79"
    private const val KEY_SHIP_SURVIVAL_PREFIX = "ship_survival_v103_"
    private const val KEY_RECENT_SHIP_LIVES_JSON = "recent_ship_lives_v103_json"
    private const val KEY_HUB_TAP_HISTORY_JSON = "rift_hub_tap_history_v115_json"
    private const val KEY_LAST_READ_COMMS_MS = "last_read_subspace_comms_ms_v115"
    private const val KEY_SYNDICATE_INVITE_ONLY_PREFIX = "syndicate_invite_only_v115_"
    private const val KEY_SYNDICATE_OFFICERS_PREFIX = "syndicate_officers_v115_"
    private const val KEY_MATCHES_PLAYED = "career_matches_played_v115"
    private const val KEY_MATCHES_LOST = "career_matches_lost_v115"
    private const val KEY_CAREER_ASSISTS = "career_assists_v115"
    private const val KEY_CAREER_SHOTS_FIRED = "career_shots_fired_v115"
    private const val KEY_CAREER_SHOTS_HIT = "career_shots_hit_v115"
    private const val KEY_RIFT_CAPTURES = "career_rift_captures_v115"
    private const val KEY_PROG_UPDATED_AT_MS = "pilot_prog_updated_at_ms"
    private const val KEY_LOW_GRAPHICS_MODE = "rift_low_graphics_mode"
    private const val KEY_RSI_TELEMETRY_MODE = "rsi_telemetry_mode_v199"
    private const val KEY_RSI_QUOTA_PAUSED_UNTIL_MS = "rsi_quota_paused_until_ms_v199"
    private const val KEY_RSI_LAST_UPLOAD_OK_MS = "rsi_last_upload_ok_ms_v199"
    private const val KEY_RSI_LAST_UPLOAD_ERROR = "rsi_last_upload_error_v199"
    private const val KEY_RSI_DAILY_UPLOAD_COUNT = "rsi_daily_upload_count_v199"
    private const val KEY_RSI_DAILY_UPLOAD_DAY = "rsi_daily_upload_day_v199"
    private const val KEY_RSI_ACTIVE_SESSION_ID = "rsi_active_session_id_v199"
    private const val KEY_RSI_ACTIVE_SESSION_JSON = "rsi_active_session_json_v199"
    private const val KEY_RSI_PENDING_OUTBOX_JSON = "rsi_pending_outbox_json_v199"
    private const val KEY_CONDUIT_MISSION_COMPLETED_PREFIX = "conduit_pve_mission_done_v237_"
    private const val KEY_CONDUIT_RESONANCE_PERMISSION_COMPLETED = "conduit_resonance_permission_completed_v237"
    private const val KEY_CONDUIT_ACTIVE_MISSION_NUMBER = "conduit_active_mission_number_v237"

    const val CONDUIT_OVERALL_FLOOR_PER_MISSION = 10
    const val CONDUIT_OVERALL_FLOOR_MAX = 100
    const val CONDUIT_SHIP_FLOOR_PER_MISSION = 2
    const val CONDUIT_SHIP_FLOOR_MAX = 20

    val CONDUIT_MISSIONS: List<ConduitMissionDefinition> =
      listOf(
        ConduitMissionDefinition(
          missionNumber = 1,
          title = "ORION DRIFT",
          requiredShipId = 5,
          requiredShipName = "ORION",
          roleTag = "ASSAULT STRIKER",
          accentHex = 0xFF00E5FFL,
          targetBotCount = 3,
          missionBriefing =
            "Clear 3 patrol drones in open space using smooth drift control and manual braking. Eliminate all 3 targets to finish the sortie.",
          shipAttackGuide =
            "Orion is an agile striker with twin forward cannons that always fire a free 4-bolt fan spread. Strafe around enemies to land all four bolts up close.",
          fluxTip =
            "Your Multi-Fan costs zero Flux, so save your Flux bar for short afterburner dodges and let recharge ramp back up between volleys.",
          scenarioModeId = "SECTOR_CONVERGENCE",
        ),
        ConduitMissionDefinition(
          missionNumber = 2,
          title = "PULSAR INTERCEPT",
          requiredShipId = 1,
          requiredShipName = "PULSAR",
          roleTag = "INTERCEPTOR",
          accentHex = 0xFF38BDF8L,
          targetBotCount = 3,
          missionBriefing =
            "Chase down 3 fast scout hulls by banking rail shots off bulkheads and blinking through tight angles. Eliminate all 3 scouts to win.",
          shipAttackGuide =
            "Pulsar is the fastest hull in the fleet. Its primary rail-laser bounces once off walls for bonus damage, and Phase Dash blinks forward with a short shield plus +35% damage on your next shot.",
          fluxTip =
            "Never spend your last 320 Flux on regular shots—keep enough in reserve for Phase Dash so you can escape or finish a wounded target.",
          scenarioModeId = "SECTOR_CONVERGENCE",
        ),
        ConduitMissionDefinition(
          missionNumber = 3,
          title = "QUASAR SIEGE",
          requiredShipId = 4,
          requiredShipName = "QUASAR",
          roleTag = "HEAVY VANGUARD",
          accentHex = 0xFFFFB300L,
          targetBotCount = 3,
          missionBriefing =
            "Break 3 armored defender hulls using heavy plasma pressure and timed Siege Warhead air-bursts. Destroy all 3 defenders to complete the mission.",
          shipAttackGuide =
            "Quasar carries the largest Flux pool and fires heavy twin plasma bolts. Launch a 1-bounce Siege Warhead down a lane, then tap Secondary again mid-flight to detonate it right beside dodging enemies.",
          fluxTip =
            "Quasar turns slowly, so hold good firing lanes and pause firing for a second after launching a Siege Warhead to recover your 520 Flux burst.",
          scenarioModeId = "FRACTURE",
        ),
        ConduitMissionDefinition(
          missionNumber = 4,
          title = "UMBRA AMBUSH",
          requiredShipId = 6,
          requiredShipName = "UMBRA",
          roleTag = "STEALTH RECON",
          accentHex = 0xFFB388FFL,
          targetBotCount = 3,
          missionBriefing =
            "Approach 3 target hulls under stealth cloak, disrupt their Flux with a close-range Decloak EMP, and finish them with stacking Nanites.",
          shipAttackGuide =
            "Umbra fires twin Nanite bolts that stack damage over time up to 6 stacks. Tap Secondary to turn invisible, then break cloak close to a rival for a free 360-degree EMP pulse that drains Flux and freezes recharge.",
          fluxTip =
            "Cloak drains Flux steadily while active, so drop cloak right before contact—the EMP burst costs zero Flux and sets up an easy Nanite finish.",
          scenarioModeId = "RIFT_SKIRMISH",
        ),
        ConduitMissionDefinition(
          missionNumber = 5,
          title = "SOLARIS ANCHOR",
          requiredShipId = 7,
          requiredShipName = "SOLARIS",
          roleTag = "FLEET SUPPORT",
          accentHex = 0xFF34D399L,
          targetBotCount = 3,
          missionBriefing =
            "Hold position against 3 aggressive raiders while sustaining nonstop weapon pressure inside your own Flux Conduit ring. Clear all 3 raiders to win.",
          shipAttackGuide =
            "Solaris fires a wide 3-stream Tri-Prism spread and deploys a glowing Flux Conduit field that rapidly refills Flux for you and nearby allies for 8 seconds.",
          fluxTip =
            "Drop your Flux Conduit before your bar drops below half so you can fire continuously while soaking incoming hits.",
          scenarioModeId = "RIFT_CONTROL",
        ),
        ConduitMissionDefinition(
          missionNumber = 6,
          title = "MANTA LOCKDOWN",
          requiredShipId = 8,
          requiredShipName = "MANTA",
          roleTag = "AREA DENIAL",
          accentHex = 0xFF66BB6AL,
          targetBotCount = 4,
          missionBriefing =
            "Control tight corridors against 4 rushing interceptors by laying Magnetic Proximity Mines and blasting close-range targets.",
          shipAttackGuide =
            "Manta has rapid thruster acceleration, a 4-bolt Scatter Blaster, and up to 6 Magnetic Proximity Mines that lunge at nearby enemies. It also starts with an extra Repel charge.",
          fluxTip =
            "Lay mines ahead of where pursuers are flying instead of chasing them, and save a Repel charge to knock rushers straight into your minefield.",
          scenarioModeId = "FRACTURE",
        ),
        ConduitMissionDefinition(
          missionNumber = 7,
          title = "ECLIPSE CONTAINMENT",
          requiredShipId = 9,
          requiredShipName = "ECLIPSE",
          roleTag = "ZONE INTERDICTOR",
          accentHex = 0xFFEC4899L,
          targetBotCount = 3,
          missionBriefing =
            "Use Two-Way Stasis Domes to cut off incoming lanes and clear 3 sharpshooter hulls with angled bank shots. Eliminate all 3 targets to clear the mission.",
          shipAttackGuide =
            "Eclipse fires 1-bounce angled pulse bolts and anchors a 6-second Stasis Dome that blocks all weapon fire crossing its boundary in either direction.",
          fluxTip =
            "Step outside the dome edge before firing—Stasis blocks shots both ways, making it ideal for resetting your Flux recharge safely under pressure.",
          scenarioModeId = "STASIS_BREACH",
        ),
        ConduitMissionDefinition(
          missionNumber = 8,
          title = "RIFT HAZARDS",
          requiredShipId = 1,
          requiredShipName = "PULSAR",
          roleTag = "PLAYFIELD RIFTS",
          accentHex = 0xFF2DD4BFL,
          targetBotCount = 4,
          missionBriefing =
            "Master live Playfield Rifts—ride Repulsor waves, flank through linked Phase Rifts, avoid Plasma cores, and defeat 4 sector raiders.",
          shipAttackGuide =
            "Playfield Rifts change every fight: Repulsor Rifts launch you to high speed, Gravity Rifts curve trajectories, and Phase Rifts teleport you and your shots across the map.",
          fluxTip =
            "Use Repulsor boosts and Phase Rift teleports for free repositioning instead of burning your Flux bar on long afterburner flights.",
          scenarioModeId = "FLUX_CORE",
        ),
        ConduitMissionDefinition(
          missionNumber = 9,
          title = "SQUADRON TACTICS",
          requiredShipId = 7,
          requiredShipName = "SOLARIS",
          roleTag = "OBJECTIVE COMMAND",
          accentHex = 0xFFFACC15L,
          targetBotCount = 4,
          missionBriefing =
            "Practice team objective pacing: hold the Center Flux Ring for +35% recharge, rotate through flank lanes, and clear 4 opposing objective defenders.",
          shipAttackGuide =
            "In Fracture and Rift Control, controlling key rings gives your entire Squadron a Flux advantage. Use Solaris to anchor outer corridors and keep teammates charged.",
          fluxTip =
            "Your Flux Conduit gives full strength in outer lanes and scales to 40% inside Fracture's +35% Center Ring, so anchor fights along flank approaches.",
          scenarioModeId = "FRACTURE",
        ),
        ConduitMissionDefinition(
          missionNumber = 10,
          title = "RIFT FRAME CAPSTONE",
          requiredShipId = 10,
          requiredShipName = "RIFT FRAME",
          roleTag = "CUSTOM 100-PT HULL",
          accentHex = 0xFF00F5D4L,
          targetBotCount = 5,
          missionBriefing =
            "Deploy your custom 100-Point Rift Frame into a 5-hull elite gauntlet. Defeat all 5 targets to finish The Conduit and lock in your 100 Live Resonance floor.",
          shipAttackGuide =
            "Rift Frame flies with the exact primary weapon, secondary ability, and 5 hull stat sliders you tuned in the Hangar Deck—all balanced to fair 100-Point parity.",
          fluxTip =
            "If your custom build runs dry mid-fight, shift a few points into Recharge or Max Flux inside the Rift Frame workbench and replay anytime to test changes.",
          scenarioModeId = "SECTOR_CONVERGENCE",
        ),
      )

    fun getConduitMission(missionNumber: Int): ConduitMissionDefinition =
      CONDUIT_MISSIONS.firstOrNull { it.missionNumber == missionNumber } ?: CONDUIT_MISSIONS.first()

    val SESSION_INSTANCE_ID: String = UUID.randomUUID().toString()

    const val FIFTEEN_DAYS_MS = 15L * 24L * 3600L * 1000L

    /**
     * Cumulative XP required to reach the start of Level [level] (1..100).
     * Level 1 starts at 0 XP; Level 2 requires 250 XP; each subsequent level step requires +50 XP more.
     */
    fun xpForLevelStart(level: Int): Long {
      val clamped = level.coerceIn(1, 100)
      if (clamped <= 1) return 0L
      val n = (clamped - 1).toLong()
      return n * 250L + (n * (n - 1L) / 2L) * 50L
    }

    /**
     * Computes Pilot Level (1..100) from cumulative total XP.
     */
    fun computeLevelFromTotalXp(totalXp: Long): Int {
      val cleanXp = totalXp.coerceAtLeast(0L)
      for (lvl in 100 downTo 1) {
        if (cleanXp >= xpForLevelStart(lvl)) {
          return lvl
        }
      }
      return 1
    }

    /**
     * Returns (xpIntoCurrentLevel, xpSpanForCurrentLevel, progressFraction 0f..1f).
     */
    fun getXpProgressInLevel(totalXp: Long): Triple<Long, Long, Float> {
      val cleanXp = totalXp.coerceAtLeast(0L)
      val lvl = computeLevelFromTotalXp(cleanXp)
      if (lvl >= 100) {
        val capXp = xpForLevelStart(100)
        return Triple(cleanXp - capXp, 0L, 1.0f)
      }
      val startXp = xpForLevelStart(lvl)
      val nextXp = xpForLevelStart(lvl + 1)
      val span = (nextXp - startXp).coerceAtLeast(1L)
      val into = (cleanXp - startXp).coerceAtLeast(0L)
      val frac = (into.toFloat() / span.toFloat()).coerceIn(0f, 1f)
      return Triple(into, span, frac)
    }
  }
}

data class ConduitMissionDefinition(
  val missionNumber: Int,
  val title: String,
  val requiredShipId: Int,
  val requiredShipName: String,
  val roleTag: String,
  val accentHex: Long,
  val targetBotCount: Int,
  val missionBriefing: String,
  val shipAttackGuide: String,
  val fluxTip: String,
  val scenarioModeId: String,
)

data class ConduitMissionCompletionResult(
  val missionNumber: Int,
  val isFirstTimeCompletion: Boolean,
  val grantedResonanceDelta: Int,
  val overallFloor: Int,
  val shipFloor: Int,
  val liveResonanceAfter: Int,
  val shipResonanceAfter: Int,
  val resonancePermissionCompleted: Boolean,
)

