package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.SystemClock
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object NetworkConnectivityMonitor {
  fun isCurrentlyOnline(context: Context): Boolean {
    return try {
      val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
      val activeNet = cm.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(activeNet) ?: return false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
      false
    }
  }

  fun observeOnlineState(context: Context): Flow<Boolean> =
    callbackFlow {
        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
          trySend(false)
          awaitClose {}
          return@callbackFlow
        }
        trySend(isCurrentlyOnline(appContext))
        val callback =
          object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
              trySend(isCurrentlyOnline(appContext))
            }

            override fun onLost(network: Network) {
              trySend(isCurrentlyOnline(appContext))
            }

            override fun onCapabilitiesChanged(
              network: Network,
              networkCapabilities: NetworkCapabilities,
            ) {
              val hasNet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
              trySend(hasNet || isCurrentlyOnline(appContext))
            }
          }
        val registered =
          try {
            val req =
              NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, callback)
            true
          } catch (_: Exception) {
            false
          }
        awaitClose {
          if (registered) {
            runCatching { cm.unregisterNetworkCallback(callback) }
          }
        }
      }
      .distinctUntilChanged()
}

typealias LiveCalibrationBroadcast = RiftRepository.LiveCalibrationBroadcast

class RiftRepository(private val dbProvider: () -> FirebaseFirestore) {
  private val remoteSeenElapsedMsByUid = ConcurrentHashMap<String, Long>()
  private val remoteLastServerMsByUid = ConcurrentHashMap<String, Long>()
  private val knownExistingPilotDocUids = ConcurrentHashMap.newKeySet<String>()
  private val knownExistingDossierUids = ConcurrentHashMap.newKeySet<String>()
  private val lastSavedDossierByUid = ConcurrentHashMap<String, PilotDossier>()
  private val knownExistingLeaderboardUids = ConcurrentHashMap.newKeySet<String>()
  private val lastSavedLeaderboardByUid = ConcurrentHashMap<String, LeaderboardEntry>()
  private val pilotSnapshotSeqGen = AtomicLong(1L)
  private val _cloudSyncHealth = MutableStateFlow(CloudSyncHealth())
  val cloudSyncHealth: StateFlow<CloudSyncHealth> = _cloudSyncHealth.asStateFlow()

  data class LiveCalibrationBroadcast(
    val customGameId: String = "",
    val authorCallsign: String = "",
    val payloadJson: String = "",
    val updatedAtMs: Long = 0L,
  )

  constructor(db: FirebaseFirestore) : this({ db })

  constructor(context: Context) : this({
    val appContext = context.applicationContext
    val db =
      FirebaseFirestore.getInstance(
        appContext.getString(R.string.firestore_database_id)
      )
    try {
      db.firestoreSettings =
        FirebaseFirestoreSettings.Builder()
          .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
          .build()
    } catch (_: Exception) {
      // Settings already applied on this instance
    }
    db
  })

  private val db: FirebaseFirestore by lazy { dbProvider() }

  private val firestore: FirebaseFirestore?
    get() = runCatching { db }.getOrNull()

  private val auth = Firebase.auth

  private fun markHeartbeatSuccess() {
    val now = System.currentTimeMillis()
    val prev = _cloudSyncHealth.value
    _cloudSyncHealth.value =
      prev.copy(
        isConnected = true,
        lastHeartbeatOkMs = now,
        statusLabel = "LIVE SYNC OK",
        lastError = null,
      )
  }

  private fun markSnapshotSuccess() {
    val now = System.currentTimeMillis()
    val prev = _cloudSyncHealth.value
    _cloudSyncHealth.value =
      prev.copy(
        isConnected = true,
        lastSnapshotOkMs = now,
        statusLabel = "LIVE SYNC OK",
        lastError = null,
      )
  }

  private fun markSyncError(error: Throwable) {
    val prev = _cloudSyncHealth.value
    val msg = (error.message ?: error.javaClass.simpleName).take(72)
    _cloudSyncHealth.value =
      prev.copy(
        isConnected = false,
        statusLabel = "SYNC RETRYING",
        lastError = msg,
      )
  }

  private fun requireUserId(): String {
    val uid = auth.currentUser?.uid?.trim()
    if (uid.isNullOrEmpty() || uid.startsWith("dev_")) {
      throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }
    return uid
  }

  private fun isAuthenticatedNonGuest(): Boolean {
    val uid = auth.currentUser?.uid?.trim()
    return !uid.isNullOrEmpty() && !uid.startsWith("dev_")
  }

  private fun sanitizeCallsign(raw: String): String {
    val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\- ]"), "")
    return when {
      cleaned.length < 2 -> "PILOT_01"
      cleaned.length > 24 -> cleaned.take(24)
      else -> cleaned
    }
  }

  private fun sanitizeSyndicateTag(raw: String): String {
    val cleanedFull =
      raw
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
    if (cleanedFull.isEmpty() || cleanedFull in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
      return ""
    }
    val trimmed = cleanedFull.take(3)
    return if (trimmed in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) "" else trimmed
  }

  private fun isReservedOrGhostSyndicateName(rawName: String): Boolean {
    val clean = rawName.trim()
    if (clean.isEmpty()) return true
    return clean.equals("Rift Drifters", ignoreCase = true) ||
      clean.equals("Guest Tracking Framework", ignoreCase = true) ||
      clean.equals("GUE Syndicate", ignoreCase = true) ||
      clean.equals("GUES Syndicate", ignoreCase = true) ||
      clean.equals("NOV Syndicate", ignoreCase = true) ||
      clean.equals("NOVA VANGUARD", ignoreCase = true) ||
      clean.contains("Guest", ignoreCase = true) ||
      clean.contains("Kestrel", ignoreCase = true) ||
      clean.contains("Aurelia", ignoreCase = true) ||
      clean.contains("Vortex", ignoreCase = true) ||
      clean.contains("Rustweld", ignoreCase = true)
  }

  private fun sanitizeArmadaTag(raw: String): String {
    return raw.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14)
  }

  private fun sanitizeFoundry(raw: String): String {
    val clean = raw.trim()
    return if (clean.isEmpty()) "Independent" else clean.take(32)
  }

  fun sanitizeSectorMode(raw: String): String {
    val trimmed = raw.trim()
    val withoutLegacyOne =
      when (trimmed.uppercase(Locale.US)) {
        "SECTOR_CONVERGENCE_1" -> "SECTOR_CONVERGENCE"
        "FLUX_CORE_1" -> "FLUX_CORE"
        "RIFT_SKIRMISH_1" -> "RIFT_SKIRMISH"
        "STASIS_BREACH_1" -> "STASIS_BREACH"
        "RIFT_CONTROL_1" -> "RIFT_CONTROL"
        "SYNDICATE_WARS_1" -> "SYNDICATE_WARS"
        "RIFT_LOBBY" -> "NEXUS_LOBBY"
        else -> trimmed
      }
    val allowed =
      setOf(
        "FFA",
        "SECTOR_CONVERGENCE",
        "SECTOR_CONVERGENCE_2",
        "RIFT_SKIRMISH",
        "RIFT_CONTROL",
        "FLUX_CORE",
        "STASIS_BREACH",
        "SYNDICATE_WARS",
        "NEXUS_LOBBY",
        "RIFT_LOBBY",
        "warzone_10v10",
        "ranked_3v3",
        "ranked_5v5",
      )
    return when {
      withoutLegacyOne in allowed -> withoutLegacyOne
      withoutLegacyOne.uppercase(Locale.US) in allowed -> withoutLegacyOne.uppercase(Locale.US)
      withoutLegacyOne.startsWith("CUSTOM_") &&
        withoutLegacyOne.length <= 30 &&
        withoutLegacyOne.matches(Regex("^CUSTOM_[A-Za-z0-9_\\-]{1,23}$")) -> withoutLegacyOne
      else -> "SECTOR_CONVERGENCE"
    }
  }

  private fun sanitizeMode(raw: String): String = sanitizeSectorMode(raw)

  suspend fun getPilotDossier(userId: String = requireUserId()): Result<PilotDossier?> = runCatching {
    val callerUid = requireUserId()
    val resolvedUid = userId.trim().ifEmpty { callerUid }
    if (resolvedUid.startsWith("dev_")) {
      return@runCatching null
    }
    val path = "users/$resolvedUid"
    try {
      val snapshot = db.collection("users").document(resolvedUid).get().await()
      markSnapshotSuccess()
      if (snapshot.exists()) {
        val parsed =
          snapshot.toObject(PilotDossier::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        if (snapshot.getTimestamp("createdAt") != null) {
          knownExistingDossierUids.add(resolvedUid)
          if (parsed != null) {
            lastSavedDossierByUid[resolvedUid] = parsed
          }
        }
        parsed
      } else {
        null
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.GET, path)
      }
      throw e
    }
  }

  fun observePilotDossier(userId: String): Flow<PilotDossier?> {
    val path = "users/$userId"
    return db.collection("users")
      .document(userId)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        if (snapshot.exists()) {
          val parsed =
            snapshot.toObject(PilotDossier::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          if (snapshot.getTimestamp("createdAt") != null) {
            knownExistingDossierUids.add(userId)
            if (parsed != null) {
              lastSavedDossierByUid[userId] = parsed
            }
          }
          parsed
        } else {
          null
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest() && auth.currentUser?.uid == userId) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.GET, path)
        }
        throw error
      }
  }

  private fun isSameDossierContent(a: PilotDossier, b: PilotDossier): Boolean =
    a.callsign == b.callsign &&
      a.syndicateTag == b.syndicateTag &&
      a.syndicateName == b.syndicateName &&
      a.preferredShipId == b.preferredShipId &&
      a.preferredFoundry == b.preferredFoundry &&
      a.preferredMode == b.preferredMode &&
      a.pvpKills == b.pvpKills &&
      a.pvpDeaths == b.pvpDeaths &&
      a.pvpBountyPeak == b.pvpBountyPeak &&
      a.allTimeKills == b.allTimeKills &&
      a.allTimeDeaths == b.allTimeDeaths &&
      a.allTimeBountyPeak == b.allTimeBountyPeak &&
      a.convergencesWon == b.convergencesWon

  private fun isSameLeaderboardContent(a: LeaderboardEntry, b: LeaderboardEntry): Boolean =
    a.callsign == b.callsign &&
      a.shipId == b.shipId &&
      a.syndicateTag == b.syndicateTag &&
      a.armadaTag == b.armadaTag &&
      a.armadaTierSize == b.armadaTierSize &&
      a.foundry == b.foundry &&
      a.pvpKills == b.pvpKills &&
      a.pvpDeaths == b.pvpDeaths &&
      a.pvpBounty == b.pvpBounty &&
      a.allTimeKills == b.allTimeKills &&
      a.allTimeDeaths == b.allTimeDeaths &&
      a.allTimeBounty == b.allTimeBounty &&
      a.convergencesWon == b.convergencesWon

  suspend fun savePilotDossier(dossier: PilotDossier): Result<Unit> = runCatching {
    val uid = requireUserId()
    val docRef = db.collection("users").document(uid)
    val safeCallsign = sanitizeCallsign(dossier.callsign)
    val safeSynTag = sanitizeSyndicateTag(dossier.syndicateTag)
    val safeSynName =
      dossier.syndicateName
        .trim()
        .take(48)
        .let { if (safeSynTag.isEmpty() || isReservedOrGhostSyndicateName(it)) "Unaffiliated" else it }
    val safeShipId = dossier.preferredShipId.coerceIn(1L, 10L)
    val safeFoundry = sanitizeFoundry(dossier.preferredFoundry)
    val safeMode = sanitizeMode(dossier.preferredMode)
    val explicitUnaffiliated =
      safeSynTag.isEmpty() && dossier.syndicateName.trim().equals("Unaffiliated", ignoreCase = true)

    fun buildMergedDossier(existingObj: PilotDossier?): PilotDossier {
      val mergedCallsign =
        if (safeCallsign == "COMMANDER" || safeCallsign == "PILOT_01") {
          existingObj?.callsign?.takeIf { it.isNotBlank() && it != "COMMANDER" } ?: safeCallsign
        } else {
          safeCallsign
        }
      val existingCleanTag = existingObj?.syndicateTag?.let { sanitizeSyndicateTag(it) }.orEmpty()
      val mergedSynTag =
        when {
          safeSynTag.isNotEmpty() -> safeSynTag
          explicitUnaffiliated -> ""
          else -> existingCleanTag
        }
      val existingCleanName =
        existingObj
          ?.syndicateName
          ?.take(48)
          ?.takeIf { !isReservedOrGhostSyndicateName(it) }
          .orEmpty()
      val mergedSynName =
        when {
          mergedSynTag.isEmpty() -> "Unaffiliated"
          safeSynTag.isNotEmpty() && !isReservedOrGhostSyndicateName(safeSynName) -> safeSynName
          existingCleanName.isNotEmpty() -> existingCleanName
          else -> "$mergedSynTag Syndicate"
        }
      return PilotDossier(
        userId = uid,
        callsign = mergedCallsign,
        syndicateTag = mergedSynTag,
        syndicateName = mergedSynName,
        preferredShipId = safeShipId,
        preferredFoundry = safeFoundry,
        preferredMode = safeMode,
        pvpKills = kotlin.math.max(existingObj?.pvpKills ?: 0L, dossier.pvpKills.coerceAtLeast(0L)),
        pvpDeaths = kotlin.math.max(existingObj?.pvpDeaths ?: 0L, dossier.pvpDeaths.coerceAtLeast(0L)),
        pvpBountyPeak = kotlin.math.max(existingObj?.pvpBountyPeak ?: 100L, dossier.pvpBountyPeak.coerceAtLeast(0L)),
        allTimeKills = kotlin.math.max(existingObj?.allTimeKills ?: 0L, dossier.allTimeKills.coerceAtLeast(0L)),
        allTimeDeaths = kotlin.math.max(existingObj?.allTimeDeaths ?: 0L, dossier.allTimeDeaths.coerceAtLeast(0L)),
        allTimeBountyPeak = kotlin.math.max(existingObj?.allTimeBountyPeak ?: 100L, dossier.allTimeBountyPeak.coerceAtLeast(0L)),
        convergencesWon = kotlin.math.max(existingObj?.convergencesWon ?: 0L, dossier.convergencesWon.coerceAtLeast(0L)),
      )
    }

    fun buildUpdatePayload(merged: PilotDossier): Map<String, Any> =
      mapOf(
        "callsign" to merged.callsign,
        "syndicateTag" to merged.syndicateTag,
        "syndicateName" to merged.syndicateName,
        "preferredShipId" to merged.preferredShipId,
        "preferredFoundry" to merged.preferredFoundry,
        "preferredMode" to merged.preferredMode,
        "pvpKills" to merged.pvpKills,
        "pvpDeaths" to merged.pvpDeaths,
        "pvpBountyPeak" to merged.pvpBountyPeak,
        "allTimeKills" to merged.allTimeKills,
        "allTimeDeaths" to merged.allTimeDeaths,
        "allTimeBountyPeak" to merged.allTimeBountyPeak,
        "convergencesWon" to merged.convergencesWon,
        "updatedAt" to FieldValue.serverTimestamp(),
      )

    suspend fun saveWithFullReadAndRepair() {
      val existingSnap = docRef.get().await()
      if (!existingSnap.exists() || existingSnap.getTimestamp("createdAt") == null) {
        val createdSnapshot =
          PilotDossier(
            userId = uid,
            callsign = safeCallsign,
            syndicateTag = safeSynTag,
            syndicateName = safeSynName,
            preferredShipId = safeShipId,
            preferredFoundry = safeFoundry,
            preferredMode = safeMode,
            pvpKills = dossier.pvpKills.coerceAtLeast(0L),
            pvpDeaths = dossier.pvpDeaths.coerceAtLeast(0L),
            pvpBountyPeak = dossier.pvpBountyPeak.coerceAtLeast(0L),
            allTimeKills = dossier.allTimeKills.coerceAtLeast(0L),
            allTimeDeaths = dossier.allTimeDeaths.coerceAtLeast(0L),
            allTimeBountyPeak = dossier.allTimeBountyPeak.coerceAtLeast(0L),
            convergencesWon = dossier.convergencesWon.coerceAtLeast(0L),
          )
        val createPayload =
          mapOf(
            "userId" to uid,
            "callsign" to createdSnapshot.callsign,
            "syndicateTag" to createdSnapshot.syndicateTag,
            "syndicateName" to createdSnapshot.syndicateName,
            "preferredShipId" to createdSnapshot.preferredShipId,
            "preferredFoundry" to createdSnapshot.preferredFoundry,
            "preferredMode" to createdSnapshot.preferredMode,
            "pvpKills" to createdSnapshot.pvpKills,
            "pvpDeaths" to createdSnapshot.pvpDeaths,
            "pvpBountyPeak" to createdSnapshot.pvpBountyPeak,
            "allTimeKills" to createdSnapshot.allTimeKills,
            "allTimeDeaths" to createdSnapshot.allTimeDeaths,
            "allTimeBountyPeak" to createdSnapshot.allTimeBountyPeak,
            "convergencesWon" to createdSnapshot.convergencesWon,
            "createdAt" to (existingSnap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(createPayload).await()
        knownExistingDossierUids.add(uid)
        lastSavedDossierByUid[uid] = createdSnapshot
      } else {
        val existingObj =
          existingSnap.toObject(PilotDossier::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val merged = buildMergedDossier(existingObj)
        docRef.update(buildUpdatePayload(merged)).await()
        knownExistingDossierUids.add(uid)
        lastSavedDossierByUid[uid] = merged
      }
    }

    try {
      if (uid in knownExistingDossierUids) {
        val cached = lastSavedDossierByUid[uid]
        val merged = buildMergedDossier(cached)
        if (cached != null && isSameDossierContent(cached, merged)) {
          markHeartbeatSuccess()
          return@runCatching
        }
        try {
          // Single-round-trip fast path with zero pre-write Firestore reads
          docRef.update(buildUpdatePayload(merged)).await()
          lastSavedDossierByUid[uid] = merged
        } catch (updateErr: Exception) {
          if (updateErr is CancellationException) throw updateErr
          if (updateErr is FirebaseFirestoreException && updateErr.code != FirebaseFirestoreException.Code.NOT_FOUND) {
            throw updateErr
          }
          knownExistingDossierUids.remove(uid)
          lastSavedDossierByUid.remove(uid)
          saveWithFullReadAndRepair()
        }
      } else {
        saveWithFullReadAndRepair()
      }
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  suspend fun saveLeaderboardEntry(entry: LeaderboardEntry): Result<Unit> = runCatching {
    val uid = requireUserId()
    val safeSyndicateTag = sanitizeSyndicateTag(entry.syndicateTag)
    if (safeSyndicateTag == "RFT" || safeSyndicateTag == "BOT" || entry.callsign.contains("[BOT]", ignoreCase = true)) {
      return@runCatching
    }
    val docRef = db.collection("leaderboard").document(uid)
    val safeCallsign = sanitizeCallsign(entry.callsign)
    val safeShipId = entry.shipId.coerceIn(1L, 10L)
    val safeFoundry = sanitizeFoundry(entry.foundry)
    val safeArmadaTag = sanitizeArmadaTag(entry.armadaTag).take(14).ifEmpty { "SOLO" }
    val safeArmadaTierSize = entry.armadaTierSize.coerceIn(1, 5)

    fun buildMergedLeaderboard(existingObj: LeaderboardEntry?): LeaderboardEntry {
      val mergedCallsign =
        if (safeCallsign == "COMMANDER" || safeCallsign == "PILOT_01") {
          existingObj?.callsign?.takeIf { it.isNotBlank() && it != "COMMANDER" } ?: safeCallsign
        } else {
          safeCallsign
        }
      return LeaderboardEntry(
        userId = uid,
        callsign = mergedCallsign,
        shipId = safeShipId,
        syndicateTag = safeSyndicateTag,
        armadaTag = safeArmadaTag,
        armadaTierSize = safeArmadaTierSize,
        foundry = safeFoundry,
        pvpKills = kotlin.math.max(existingObj?.pvpKills ?: 0L, entry.pvpKills.coerceAtLeast(0L)),
        pvpDeaths = kotlin.math.max(existingObj?.pvpDeaths ?: 0L, entry.pvpDeaths.coerceAtLeast(0L)),
        pvpBounty = kotlin.math.max(existingObj?.pvpBounty ?: 100L, entry.pvpBounty.coerceAtLeast(0L)),
        allTimeKills = kotlin.math.max(existingObj?.allTimeKills ?: 0L, entry.allTimeKills.coerceAtLeast(0L)),
        allTimeDeaths = kotlin.math.max(existingObj?.allTimeDeaths ?: 0L, entry.allTimeDeaths.coerceAtLeast(0L)),
        allTimeBounty = kotlin.math.max(existingObj?.allTimeBounty ?: 100L, entry.allTimeBounty.coerceAtLeast(0L)),
        convergencesWon = kotlin.math.max(existingObj?.convergencesWon ?: 0L, entry.convergencesWon.coerceAtLeast(0L)),
      )
    }

    fun buildUpdatePayload(merged: LeaderboardEntry): Map<String, Any> =
      mapOf(
        "callsign" to merged.callsign,
        "shipId" to merged.shipId,
        "syndicateTag" to merged.syndicateTag,
        "armadaTag" to merged.armadaTag,
        "armadaTierSize" to merged.armadaTierSize,
        "foundry" to merged.foundry,
        "pvpKills" to merged.pvpKills,
        "pvpDeaths" to merged.pvpDeaths,
        "pvpBounty" to merged.pvpBounty,
        "allTimeKills" to merged.allTimeKills,
        "allTimeDeaths" to merged.allTimeDeaths,
        "allTimeBounty" to merged.allTimeBounty,
        "convergencesWon" to merged.convergencesWon,
        "updatedAt" to FieldValue.serverTimestamp(),
      )

    suspend fun saveWithFullReadAndRepair() {
      val existingSnap = docRef.get().await()
      if (!existingSnap.exists() || existingSnap.getTimestamp("createdAt") == null) {
        val createdSnapshot =
          LeaderboardEntry(
            userId = uid,
            callsign = safeCallsign,
            shipId = safeShipId,
            syndicateTag = safeSyndicateTag,
            armadaTag = safeArmadaTag,
            armadaTierSize = safeArmadaTierSize,
            foundry = safeFoundry,
            pvpKills = entry.pvpKills.coerceAtLeast(0L),
            pvpDeaths = entry.pvpDeaths.coerceAtLeast(0L),
            pvpBounty = entry.pvpBounty.coerceAtLeast(0L),
            allTimeKills = entry.allTimeKills.coerceAtLeast(0L),
            allTimeDeaths = entry.allTimeDeaths.coerceAtLeast(0L),
            allTimeBounty = entry.allTimeBounty.coerceAtLeast(0L),
            convergencesWon = entry.convergencesWon.coerceAtLeast(0L),
          )
        val createPayload =
          mapOf(
            "userId" to uid,
            "visibility" to "public",
            "callsign" to createdSnapshot.callsign,
            "shipId" to createdSnapshot.shipId,
            "syndicateTag" to createdSnapshot.syndicateTag,
            "armadaTag" to createdSnapshot.armadaTag,
            "armadaTierSize" to createdSnapshot.armadaTierSize,
            "foundry" to createdSnapshot.foundry,
            "pvpKills" to createdSnapshot.pvpKills,
            "pvpDeaths" to createdSnapshot.pvpDeaths,
            "pvpBounty" to createdSnapshot.pvpBounty,
            "allTimeKills" to createdSnapshot.allTimeKills,
            "allTimeDeaths" to createdSnapshot.allTimeDeaths,
            "allTimeBounty" to createdSnapshot.allTimeBounty,
            "convergencesWon" to createdSnapshot.convergencesWon,
            "createdAt" to (existingSnap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(createPayload).await()
        knownExistingLeaderboardUids.add(uid)
        lastSavedLeaderboardByUid[uid] = createdSnapshot
      } else {
        val existingObj =
          existingSnap.toObject(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val merged = buildMergedLeaderboard(existingObj)
        docRef.update(buildUpdatePayload(merged)).await()
        knownExistingLeaderboardUids.add(uid)
        lastSavedLeaderboardByUid[uid] = merged
      }
    }

    try {
      if (uid in knownExistingLeaderboardUids) {
        val cached = lastSavedLeaderboardByUid[uid]
        val merged = buildMergedLeaderboard(cached)
        if (cached != null && isSameLeaderboardContent(cached, merged)) {
          markHeartbeatSuccess()
          return@runCatching
        }
        try {
          // Single-round-trip fast path with zero pre-write Firestore reads
          docRef.update(buildUpdatePayload(merged)).await()
          lastSavedLeaderboardByUid[uid] = merged
        } catch (updateErr: Exception) {
          if (updateErr is CancellationException) throw updateErr
          if (updateErr is FirebaseFirestoreException && updateErr.code != FirebaseFirestoreException.Code.NOT_FOUND) {
            throw updateErr
          }
          knownExistingLeaderboardUids.remove(uid)
          lastSavedLeaderboardByUid.remove(uid)
          saveWithFullReadAndRepair()
        }
      } else {
        saveWithFullReadAndRepair()
      }
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  fun observeLeaderboard(): Flow<List<LeaderboardEntry>> {
    val path = "leaderboard"
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .limit(150)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val callerUid = auth.currentUser?.uid?.trim()
        if (!callerUid.isNullOrEmpty()) {
          snapshot.documents.firstOrNull { it.id == callerUid && it.getTimestamp("createdAt") != null }?.let { ownDoc ->
            knownExistingLeaderboardUids.add(callerUid)
            ownDoc.toObject(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.let { ownEntry ->
              lastSavedLeaderboardByUid.putIfAbsent(callerUid, ownEntry)
            }
          }
        }
        snapshot
          .toObjects(
            LeaderboardEntry::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          .filter { entry ->
            val cleanUid = entry.userId.ifBlank { entry.id }.trim()
            val rawUpperTag = entry.syndicateTag.trim().uppercase(Locale.US)
            cleanUid.isNotEmpty() &&
              !cleanUid.startsWith("dev_") &&
              !cleanUid.startsWith("drifter_") &&
              rawUpperTag != "BOT" &&
              rawUpperTag != "RFT" &&
              !entry.callsign.contains("[BOT]", ignoreCase = true)
          }
          .map { entry ->
            entry.copy(syndicateTag = sanitizeSyndicateTag(entry.syndicateTag))
          }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun saveLivePilotState(state: LivePilotState): Result<Unit> = runCatching {
    val uid = requireUserId()
    val docRef = db.collection("sector_pilots").document(uid)
    val safeCallsign = sanitizeCallsign(state.callsign)
    val safeSyndicateTag = sanitizeSyndicateTag(state.syndicateTag)
    val safeArmadaName = sanitizeArmadaTag(state.armadaName).take(14)
    val safeSector = sanitizeMode(state.sectorId)
    val safeShip = state.shipId.coerceIn(1L, 10L)
    val safeFreq = state.freq.coerceIn(0L, 99L)
    val safeSecondaryType =
      state.secondaryType
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(28)
        .ifEmpty { "NONE" }
    val safePing =
      if (state.lastPingType in listOf("NONE", "ATTACK", "DEFEND", "CONVERGENCE")) {
        state.lastPingType
      } else {
        "NONE"
      }

    val updatePayload =
      mapOf(
        "visibility" to "public",
        "sectorId" to safeSector,
        "callsign" to safeCallsign,
        "syndicateTag" to safeSyndicateTag,
        "armadaName" to safeArmadaName,
        "shipId" to safeShip,
        "freq" to safeFreq,
        "x" to state.x.coerceIn(-100000.0, 100000.0),
        "y" to state.y.coerceIn(-100000.0, 100000.0),
        "vx" to state.vx.coerceIn(-5000.0, 5000.0),
        "vy" to state.vy.coerceIn(-5000.0, 5000.0),
        "angle" to state.angle.coerceIn(-100.0, 100.0),
        "weaponAngle" to state.weaponAngle.coerceIn(-100.0, 100.0),
        "isFiringPrimary" to state.isFiringPrimary,
        "isAfterburning" to state.isAfterburning,
        "isCloaked" to state.isCloaked,
        "isRespawning" to state.isRespawning,
        "isInStasisBrig" to state.isInStasisBrig,
        "secondarySeq" to state.secondarySeq.coerceIn(0L, 100_000_000L),
        "secondaryType" to safeSecondaryType,
        "secondaryAim" to state.secondaryAim.coerceIn(-100.0, 100.0),
        "energy" to state.energy.coerceIn(0L, 10000L),
        "maxEnergy" to state.maxEnergy.coerceIn(100L, 10000L),
        "bounty" to state.bounty.coerceIn(0L, 100000000L),
        "liveResonance" to state.liveResonance.coerceIn(0L, 1_000_000L),
        "lastPingType" to safePing,
        "lastPingX" to state.lastPingX.coerceIn(-100000.0, 100000.0),
        "lastPingY" to state.lastPingY.coerceIn(-100000.0, 100000.0),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

    suspend fun initializeOrRepairPilotDoc() {
      val existingSnap = runCatching { docRef.get().await() }.getOrNull()
      val preservedCreatedAt =
        if (existingSnap != null && existingSnap.exists()) {
          existingSnap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
        } else {
          FieldValue.serverTimestamp()
        }
      val fullPayload =
        updatePayload +
          mapOf(
            "userId" to uid,
            "createdAt" to preservedCreatedAt,
          )
      docRef.set(fullPayload).await()
      knownExistingPilotDocUids.add(uid)
    }

    try {
      if (uid in knownExistingPilotDocUids) {
        try {
          // Single-round-trip fast path for combat & lobby heartbeats
          docRef.update(updatePayload).await()
        } catch (updateErr: Exception) {
          if (updateErr is CancellationException) throw updateErr
          knownExistingPilotDocUids.remove(uid)
          initializeOrRepairPilotDoc()
        }
      } else {
        initializeOrRepairPilotDoc()
      }
      val nowElapsed = SystemClock.elapsedRealtime()
      remoteSeenElapsedMsByUid[uid] = nowElapsed
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  private fun DocumentSnapshot.toLivePilotStateSafe(syncSeq: Long): LivePilotState? {
    if (!exists()) return null
    val docUid = (getString("userId")?.trim()?.takeIf { it.isNotEmpty() } ?: id.trim())
    if (docUid.isEmpty()) return null
    val angleVal = (get("angle") as? Number)?.toDouble() ?: 0.0
    val weaponAngleVal = (get("weaponAngle") as? Number)?.toDouble() ?: angleVal
    val firingVal =
      getBoolean("isFiringPrimary")
        ?: getBoolean("firingPrimary")
        ?: false
    val afterburnVal =
      getBoolean("isAfterburning")
        ?: getBoolean("afterburning")
        ?: false
    val cloakedVal =
      getBoolean("isCloaked")
        ?: getBoolean("cloaked")
        ?: false
    val respawningVal =
      getBoolean("isRespawning")
        ?: getBoolean("respawning")
        ?: false
    val brigVal =
      getBoolean("isInStasisBrig")
        ?: getBoolean("inStasisBrig")
        ?: false
    return LivePilotState(
      id = id,
      userId = docUid,
      visibility = getString("visibility") ?: "public",
      sectorId = getString("sectorId") ?: "NEXUS_LOBBY",
      callsign = getString("callsign") ?: "PILOT",
      syndicateTag = sanitizeSyndicateTag(getString("syndicateTag").orEmpty()),
      armadaName = sanitizeArmadaTag(getString("armadaName").orEmpty()).take(14),
      shipId = ((get("shipId") as? Number)?.toLong() ?: 1L).coerceIn(1L, 10L),
      freq = ((get("freq") as? Number)?.toLong() ?: 0L).coerceIn(0L, 99L),
      x = (get("x") as? Number)?.toDouble() ?: 2000.0,
      y = (get("y") as? Number)?.toDouble() ?: 2000.0,
      vx = (get("vx") as? Number)?.toDouble() ?: 0.0,
      vy = (get("vy") as? Number)?.toDouble() ?: 0.0,
      angle = angleVal,
      weaponAngle = weaponAngleVal,
      isFiringPrimary = firingVal,
      isAfterburning = afterburnVal,
      isCloaked = cloakedVal,
      isRespawning = respawningVal,
      isInStasisBrig = brigVal,
      secondarySeq = (get("secondarySeq") as? Number)?.toLong() ?: 0L,
      secondaryType = getString("secondaryType") ?: "NONE",
      secondaryAim = (get("secondaryAim") as? Number)?.toDouble() ?: weaponAngleVal,
      energy = (get("energy") as? Number)?.toLong() ?: 2400L,
      maxEnergy = (get("maxEnergy") as? Number)?.toLong() ?: 2400L,
      bounty = (get("bounty") as? Number)?.toLong() ?: 100L,
      liveResonance = (get("liveResonance") as? Number)?.toLong() ?: 0L,
      lastPingType = getString("lastPingType") ?: "NONE",
      lastPingX = (get("lastPingX") as? Number)?.toDouble() ?: 0.0,
      lastPingY = (get("lastPingY") as? Number)?.toDouble() ?: 0.0,
      createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
      updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
      localSyncSeq = syncSeq,
    )
  }

  private fun recordPilotSnapshotActivity(
    snapshot: QuerySnapshot,
    nowWallMs: Long,
    nowElapsedMs: Long,
    initialSkewWindowMs: Long = 90_000L,
  ) {
    for (change in snapshot.documentChanges) {
      val docId =
        (change.document.getString("userId")?.trim()?.takeIf { it.isNotEmpty() }
            ?: change.document.id.trim())
      if (docId.isEmpty()) continue
      val serverMs =
        change.document
          .getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.toDate()
          ?.time
      when (change.type) {
        DocumentChange.Type.ADDED -> {
          val previousElapsed = remoteSeenElapsedMsByUid[docId]
          val withinSkewSafeBootWindow =
            serverMs == null || kotlin.math.abs(nowWallMs - serverMs) <= initialSkewWindowMs
          if (previousElapsed != null || withinSkewSafeBootWindow) {
            remoteSeenElapsedMsByUid[docId] = nowElapsedMs
            if (serverMs != null) {
              remoteLastServerMsByUid[docId] = serverMs
            }
          }
        }
        DocumentChange.Type.MODIFIED -> {
          remoteSeenElapsedMsByUid[docId] = nowElapsedMs
          if (serverMs != null) {
            remoteLastServerMsByUid[docId] = serverMs
          }
        }
        DocumentChange.Type.REMOVED -> {
          // Keep monotonic seen timestamp across sector query transitions unless truly expired
        }
      }
    }
    for (doc in snapshot.documents) {
      val docId =
        (doc.getString("userId")?.trim()?.takeIf { it.isNotEmpty() } ?: doc.id.trim())
      if (docId.isEmpty()) continue
      val serverMs =
        doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?.toDate()
          ?.time
      if (serverMs != null) {
        val prevServerMs = remoteLastServerMsByUid[docId]
        if (prevServerMs != null && serverMs != prevServerMs) {
          remoteLastServerMsByUid[docId] = serverMs
          remoteSeenElapsedMsByUid[docId] = nowElapsedMs
        } else if (prevServerMs == null && kotlin.math.abs(nowWallMs - serverMs) <= initialSkewWindowMs) {
          remoteLastServerMsByUid[docId] = serverMs
          remoteSeenElapsedMsByUid.putIfAbsent(docId, nowElapsedMs)
        }
      } else {
        remoteSeenElapsedMsByUid[docId] = nowElapsedMs
      }
    }
  }

  private fun isPilotFreshEnough(
    uid: String,
    nowElapsedMs: Long,
    activeElapsedTtlMs: Long = 75_000L,
  ): Boolean {
    if (uid.isEmpty()) return false
    val seenElapsed = remoteSeenElapsedMsByUid[uid] ?: return false
    return (nowElapsedMs - seenElapsed) <= activeElapsedTtlMs
  }

  fun observeSectorPilots(sectorId: String): Flow<List<LivePilotState>> {
    val path = "sector_pilots"
    val safeSector = sanitizeMode(sectorId)
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .whereEqualTo("sectorId", safeSector)
      .limit(40)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val syncSeq = pilotSnapshotSeqGen.incrementAndGet()
        recordPilotSnapshotActivity(snapshot, nowWallMs, nowElapsedMs)
        snapshot.documents
          .mapNotNull { doc -> doc.toLivePilotStateSafe(syncSeq) }
          .filter { state ->
            val cleanUid = state.userId.ifBlank { state.id }.trim()
            val rawUpperTag = state.syndicateTag.trim().uppercase(Locale.US)
            cleanUid.isNotEmpty() &&
              !cleanUid.startsWith("dev_", ignoreCase = true) &&
              !cleanUid.startsWith("bot_", ignoreCase = true) &&
              rawUpperTag != "BOT" &&
              !state.callsign.contains("[BOT]", ignoreCase = true) &&
              isPilotFreshEnough(cleanUid, nowElapsedMs)
          }
          .sortedWith(
            compareByDescending<LivePilotState> { it.liveResonance }
              .thenByDescending { it.bounty }
          )
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  fun observeAllOnlineHumanPilots(): Flow<List<LivePilotState>> {
    val path = "sector_pilots"
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .limit(120)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val syncSeq = pilotSnapshotSeqGen.incrementAndGet()
        recordPilotSnapshotActivity(snapshot, nowWallMs, nowElapsedMs)
        snapshot.documents
          .mapNotNull { doc -> doc.toLivePilotStateSafe(syncSeq) }
          .filter { state ->
            val cleanUid = state.userId.ifBlank { state.id }.trim()
            val rawUpperTag = state.syndicateTag.trim().uppercase(Locale.US)
            cleanUid.isNotEmpty() &&
              !cleanUid.startsWith("dev_", ignoreCase = true) &&
              !cleanUid.startsWith("bot_", ignoreCase = true) &&
              rawUpperTag != "BOT" &&
              !state.callsign.contains("[BOT]", ignoreCase = true) &&
              isPilotFreshEnough(cleanUid, nowElapsedMs)
          }
          .sortedWith(
            compareByDescending<LivePilotState> { it.liveResonance }
              .thenByDescending { it.bounty }
          )
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun postSectorCombatEvent(event: SectorCombatEvent): Result<Unit> = runCatching {
    val uid = requireUserId()
    val targetClean = event.targetUid.trim().take(128)
    if (targetClean.isEmpty() || targetClean == uid) return@runCatching
    val now = event.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
    val rawId = event.id.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    val docId =
      if (rawId.matches(Regex("^ce_\\d{13}_.*$"))) {
        rawId
      } else {
        buildSortableEventDocId("ce", now, uid.take(8))
      }
    val docRef = db.collection("sector_combat_events").document(docId)
    val safeType =
      when (event.eventType.trim().uppercase(Locale.US)) {
        "ELIMINATED" -> "ELIMINATED"
        "BOT_HIT" -> "BOT_HIT"
        "BOT_ELIMINATED" -> "BOT_ELIMINATED"
        else -> "HIT"
      }
    val payload =
      mapOf(
        "senderUid" to uid,
        "targetUid" to targetClean,
        "sectorId" to sanitizeMode(event.sectorId),
        "eventType" to safeType,
        "damage" to event.damage.coerceIn(0L, 25000L),
        "bountyAward" to event.bountyAward.coerceIn(0L, 100_000_000L),
        "weaponLabel" to event.weaponLabel.trim().take(48),
        "senderCallsign" to sanitizeCallsign(event.senderCallsign),
        "senderTag" to sanitizeArmadaTag(event.senderTag).take(14),
        "senderShipId" to event.senderShipId.coerceIn(1L, 10L),
        "createdAtMs" to now,
        "createdAt" to FieldValue.serverTimestamp(),
      )
    try {
      docRef.set(payload).await()
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  fun observeSectorCombatEvents(sectorId: String): Flow<List<SectorCombatEvent>> {
    val path = "sector_combat_events"
    val safeSector = sanitizeMode(sectorId)
    val seenFreshEventElapsedById = ConcurrentHashMap<String, Long>()
    val ignoredInitialHistoricalIds = ConcurrentHashMap.newKeySet<String>()
    var initialBatchProcessed = false
    return db.collection(path)
      .whereEqualTo("sectorId", safeSector)
      .orderBy(FieldPath.documentId(), Query.Direction.DESCENDING)
      .limit(64)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        if (!initialBatchProcessed) {
          initialBatchProcessed = true
          for (doc in snapshot.documents) {
            val id = doc.id
            val serverMs = doc.getTimestamp("createdAt")?.toDate()?.time
            val clientMs = doc.getLong("createdAtMs") ?: nowWallMs
            val isJustEmitted =
              serverMs == null ||
                kotlin.math.abs(nowWallMs - serverMs) <= 8_000L ||
                kotlin.math.abs(nowWallMs - clientMs) <= 8_000L
            if (isJustEmitted) {
              seenFreshEventElapsedById[id] = nowElapsedMs
            } else {
              ignoredInitialHistoricalIds.add(id)
            }
          }
        } else {
          for (change in snapshot.documentChanges) {
            val id = change.document.id
            if (change.type == DocumentChange.Type.ADDED && id !in ignoredInitialHistoricalIds) {
              seenFreshEventElapsedById[id] = nowElapsedMs
            } else if (change.type == DocumentChange.Type.REMOVED) {
              seenFreshEventElapsedById.remove(id)
            }
          }
        }
        snapshot
          .toObjects(
            SectorCombatEvent::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          .filter { evt ->
            val seenElapsed = seenFreshEventElapsedById[evt.id]
            seenElapsed != null && (nowElapsedMs - seenElapsed) <= 30_000L
          }
          .sortedBy { seenFreshEventElapsedById[it.id] ?: 0L }
          .takeLast(48)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun saveSectorInstanceState(state: SectorInstanceState): Result<Unit> = runCatching {
    val uid = requireUserId()
    val safeSector = sanitizeMode(state.sectorId)
    if (safeSector == "NEXUS_LOBBY") return@runCatching
    val docRef = db.collection("sector_instances").document(safeSector)
    val payload =
      mapOf(
        "sectorId" to safeSector,
        "hostUid" to uid,
        "fluxCarrierUid" to state.fluxCarrierUid.trim().take(128),
        "fluxOrbX" to state.fluxOrbX.coerceIn(-100000.0, 100000.0),
        "fluxOrbY" to state.fluxOrbY.coerceIn(-100000.0, 100000.0),
        "fluxOrbVx" to state.fluxOrbVx.coerceIn(-5000.0, 5000.0),
        "fluxOrbVy" to state.fluxOrbVy.coerceIn(-5000.0, 5000.0),
        "fluxTier" to state.fluxTier.coerceIn(0L, 10L),
        "fluxHoldSec" to state.fluxHoldSec.coerceIn(0.0, 3600.0),
        "rcWestScore" to state.rcWestScore.coerceIn(0.0, 1000.0),
        "rcEastScore" to state.rcEastScore.coerceIn(0.0, 1000.0),
        "rcTimerSec" to state.rcTimerSec.coerceIn(0.0, 600.0),
        "rcAlphaCtrl" to state.rcAlphaCtrl.coerceIn(-30.0, 30.0),
        "rcAlphaLock" to state.rcAlphaLock.coerceIn(-1L, 2L),
        "rcOmegaCtrl" to state.rcOmegaCtrl.coerceIn(-30.0, 30.0),
        "rcOmegaLock" to state.rcOmegaLock.coerceIn(-1L, 2L),
        "sbTimerSec" to state.sbTimerSec.coerceIn(0.0, 600.0),
        "sbWestCaps" to state.sbWestCaps.coerceIn(0L, 10000L),
        "sbEastCaps" to state.sbEastCaps.coerceIn(0L, 10000L),
        "sbWestCoreHp" to state.sbWestCoreHp.coerceIn(0.0, 250000.0),
        "sbEastCoreHp" to state.sbEastCoreHp.coerceIn(0.0, 250000.0),
        "jailedUidsCsv" to state.jailedUidsCsv.take(640),
        "updatedAtMs" to (state.updatedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    try {
      docRef.set(payload).await()
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  fun observeSectorInstanceState(sectorId: String): Flow<SectorInstanceState?> {
    val safeSector = sanitizeMode(sectorId)
    val path = "sector_instances/$safeSector"
    return db.collection("sector_instances")
      .document(safeSector)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        if (snapshot.exists()) {
          snapshot.toObject(
            SectorInstanceState::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        } else {
          null
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.GET, path)
        }
        throw error
      }
  }

  suspend fun findRealSwornPilotByCallsign(
    rawCallsign: String,
    excludeUid: String = "",
  ): FriendPilotEntry? {
    if (!isAuthenticatedNonGuest()) return null
    val targetClean =
      rawCallsign
        .trim()
        .uppercase(Locale.US)
        .replace(Regex("[^A-Z0-9_\\-]"), "")
        .take(14)
    if (targetClean.length < 2 || UgcModeration.containsProfanity(targetClean)) return null
    val nowMs = System.currentTimeMillis()

    try {
      val liveSnap = db.collection("sector_pilots").whereEqualTo("visibility", "public").get().await()
      val liveMatch =
        liveSnap
          .toObjects(LivePilotState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .firstOrNull { st ->
            val uid = st.userId.ifBlank { st.id }.trim()
            val tag = st.syndicateTag.trim().uppercase(Locale.US)
            uid.isNotEmpty() &&
              uid != excludeUid &&
              !uid.startsWith("dev_", ignoreCase = true) &&
              !uid.startsWith("drifter_", ignoreCase = true) &&
              !uid.startsWith("bot_", ignoreCase = true) &&
              tag != "BOT" &&
              tag != "RFT" &&
              !st.callsign.contains("[BOT]", ignoreCase = true) &&
              st.callsign.trim().equals(targetClean, ignoreCase = true)
          }

      if (liveMatch != null) {
        val uid = liveMatch.userId.ifBlank { liveMatch.id }.trim()
        val updatedMs = liveMatch.updatedAt?.toDate()?.time
        val nowElapsed = SystemClock.elapsedRealtime()
        val isOnlineNow =
          isPilotFreshEnough(uid, nowElapsed) ||
            updatedMs == null ||
            kotlin.math.abs(nowMs - updatedMs) <= 120_000L
        val sectorTitle =
          when {
            liveMatch.sectorId == "SECTOR_CONVERGENCE" || liveMatch.sectorId == "FFA" -> "Sector Convergence"
            liveMatch.sectorId == "SECTOR_CONVERGENCE_2" -> "Sector Convergence #07"
            liveMatch.sectorId == "RIFT_SKIRMISH" -> "Rift Skirmish"
            liveMatch.sectorId == "RIFT_CONTROL" -> "Rift Control"
            liveMatch.sectorId == "FLUX_CORE" -> "Flux Core"
            liveMatch.sectorId == "STASIS_BREACH" -> "Stasis Breach"
            liveMatch.sectorId == "SYNDICATE_WARS" -> "Syndicate Wars"
            liveMatch.sectorId == "NEXUS_LOBBY" -> "Rift Hub"
            liveMatch.sectorId.startsWith("CUSTOM_") -> "Custom Rift"
            else -> "Sector Orbit"
          }
        return FriendPilotEntry(
          uid = uid,
          callsign = liveMatch.callsign.trim().uppercase(Locale.US),
          syndicateTag = sanitizeSyndicateTag(liveMatch.syndicateTag),
          shipId = liveMatch.shipId.toInt().coerceIn(1, 10),
          statusText = if (isOnlineNow) "Online in $sectorTitle" else "Last seen in $sectorTitle",
          isOnline = isOnlineNow,
          currentArmadaName = sanitizeArmadaTag(liveMatch.armadaName),
          currentArmadaCount = if (liveMatch.armadaName.isNotBlank()) 2 else 1,
          bounty = liveMatch.liveResonance.toInt().coerceAtLeast(liveMatch.bounty.toInt().coerceAtLeast(100)),
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {}

    try {
      val lbSnap =
        db.collection("leaderboard")
          .whereEqualTo("visibility", "public")
          .get()
          .await()
      val lbMatch =
        lbSnap
          .toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .firstOrNull { entry ->
            val uid = entry.userId.ifBlank { entry.id }.trim()
            val tag = entry.syndicateTag.trim().uppercase(Locale.US)
            uid.isNotEmpty() &&
              uid != excludeUid &&
              !uid.startsWith("dev_", ignoreCase = true) &&
              !uid.startsWith("drifter_", ignoreCase = true) &&
              !uid.startsWith("bot_", ignoreCase = true) &&
              tag != "BOT" &&
              tag != "RFT" &&
              !entry.callsign.contains("[BOT]", ignoreCase = true) &&
              entry.callsign.trim().equals(targetClean, ignoreCase = true)
          }

      if (lbMatch != null) {
        val uid = lbMatch.userId.ifBlank { lbMatch.id }.trim()
        val armada = sanitizeArmadaTag(lbMatch.armadaTag).let { if (it == "SOLO") "" else it }
        return FriendPilotEntry(
          uid = uid,
          callsign = lbMatch.callsign.trim().uppercase(Locale.US),
          syndicateTag = sanitizeSyndicateTag(lbMatch.syndicateTag),
          shipId = lbMatch.shipId.toInt().coerceIn(1, 10),
          statusText = "Sworn Pilot Archive • Peak ${lbMatch.allTimeBounty}",
          isOnline = false,
          currentArmadaName = armada,
          currentArmadaCount = lbMatch.armadaTierSize.coerceIn(1, 5),
          bounty = lbMatch.allTimeBounty.toInt().coerceAtLeast(100),
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {}

    return null
  }

  fun observeCloudSyndicates(): Flow<List<SyndicateInfo>> {
    val path = "syndicates"
    return db.collection(path)
      .whereEqualTo("isCustom", true)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val dedupedByTag = linkedMapOf<String, SyndicateInfo>()
        snapshot
          .toObjects(
            SyndicateInfo::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          .forEach { syn ->
            val cleanTag = sanitizeSyndicateTag(syn.tag)
            val normalized = syn.copy(tag = cleanTag)
            if (
              cleanTag.length in 1..3 &&
                cleanTag !in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS &&
                normalized.isCustom &&
                normalized.isRealPlayerFoundedSyndicate() &&
                !isReservedOrGhostSyndicateName(normalized.name)
            ) {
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
          }
        dedupedByTag.values.toList()
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun saveCloudSyndicate(syndicate: SyndicateInfo): Result<Unit> = runCatching {
    val uid = requireUserId()
    val cleanTag = sanitizeSyndicateTag(syndicate.tag)
    if (cleanTag.length !in 1..3 || cleanTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
      throw IllegalArgumentException("Syndicate tag must be a valid 1 to 3 character human Syndicate tag.")
    }
    val cleanName = syndicate.name.trim().take(36).ifEmpty { "$cleanTag Syndicate" }
    if (isReservedOrGhostSyndicateName(cleanName)) {
      throw IllegalArgumentException("Syndicate name is reserved.")
    }
    val docRef = db.collection("syndicates").document(cleanTag)
    try {
      val existingSnap = docRef.get().await()
      if (!existingSnap.exists()) {
        val createPayload =
          mapOf(
            "ownerId" to uid,
            "tag" to cleanTag,
            "name" to cleanName,
            "foundryOrigin" to sanitizeFoundry(syndicate.foundryOrigin),
            "motto" to syndicate.motto.trim().take(64).ifEmpty { "Independent Rift Syndicate" },
            "memberCount" to syndicate.memberCount.coerceAtLeast(1),
            "combinedBounty" to syndicate.combinedBounty.coerceAtLeast(100L),
            "isCustom" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(createPayload).await()
      } else {
        val updatePayload =
          mapOf(
            "name" to cleanName,
            "foundryOrigin" to sanitizeFoundry(syndicate.foundryOrigin),
            "motto" to syndicate.motto.trim().take(64).ifEmpty { "Independent Rift Syndicate" },
            "memberCount" to syndicate.memberCount.coerceAtLeast(1),
            "combinedBounty" to syndicate.combinedBounty.coerceAtLeast(100L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.update(updatePayload).await()
      }
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  suspend fun saveCloudSyndicateMeta(meta: CloudSyndicateMeta): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val cleanTag = sanitizeSyndicateTag(meta.tag)
    if (cleanTag.isEmpty() || cleanTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) return false
    val uid = auth.currentUser?.uid?.trim().orEmpty()
    val packedTokens = mutableListOf<String>()
    if (meta.inviteOnly) {
      packedTokens.add("__INVITE_ONLY__")
    }
    meta.officerCallsigns
      .map { it.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").take(14) }
      .filter { it.isNotEmpty() }
      .take(10)
      .forEach { packedTokens.add("__OFF_$it") }
    meta.invitedGuests
      .map { it.trim().take(20) }
      .filter { it.isNotEmpty() && !it.startsWith("__") }
      .take(18)
      .forEach { packedTokens.add(it) }
    val payload =
      mapOf(
        "tag" to cleanTag,
        "ownerId" to meta.ownerId.ifBlank { uid },
        "crestJson" to meta.crestJson.take(4096),
        "customChannelsJson" to JSONArray(meta.customChannels.take(5)).toString(),
        "invitedGuestsCsv" to packedTokens.joinToString(",").take(1024),
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document("syndicate_meta_$cleanTag")
        .set(payload)
        .await()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  fun observeCloudSyndicateMeta(tag: String): Flow<CloudSyndicateMeta?> = callbackFlow {
    val cleanTag = sanitizeSyndicateTag(tag)
    val fs = firestore
    if (fs == null || cleanTag.isEmpty() || cleanTag in LocalPilotPrefs.NON_PLAYER_SYNDICATE_TAGS) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val reg =
      fs.collection("global_state")
        .document("syndicate_meta_$cleanTag")
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            val channelsRaw = snapshot.getString("customChannelsJson") ?: "[]"
            val parsedChannels = mutableListOf<String>()
            try {
              val arr = JSONArray(channelsRaw)
              for (i in 0 until arr.length()) {
                val ch = arr.optString(i, "").trim()
                if (ch.isNotEmpty()) parsedChannels.add(ch)
              }
            } catch (_: Exception) {}
            val guestsCsv = snapshot.getString("invitedGuestsCsv") ?: ""
            val rawTokens = guestsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val isInviteOnly = rawTokens.any { it.equals("__INVITE_ONLY__", ignoreCase = true) }
            val officers =
              rawTokens
                .filter { it.startsWith("__OFF_", ignoreCase = true) }
                .map { it.substring(6).trim().uppercase(Locale.US) }
                .filter { it.isNotEmpty() }
                .toSet()
            val guests = rawTokens.filterNot { it.startsWith("__") }.toSet()
            trySend(
              CloudSyndicateMeta(
                tag = snapshot.getString("tag") ?: cleanTag,
                ownerId = snapshot.getString("ownerId") ?: "",
                crestJson = snapshot.getString("crestJson") ?: "",
                customChannels = parsedChannels.ifEmpty { listOf("#general") },
                invitedGuests = guests,
                inviteOnly = isInviteOnly,
                officerCallsigns = officers,
                updatedAtMs = snapshot.getLong("updatedAtMs") ?: 0L,
              )
            )
          } else {
            trySend(null)
          }
        }
    awaitClose { reg.remove() }
  }

  suspend fun saveCloudPilotProgression(payloadJson: String): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val uid = auth.currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty() || payloadJson.length < 2) return false
    val payload =
      mapOf(
        "ownerId" to uid,
        "payloadJson" to payloadJson.take(16384),
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document("pilot_prog_$uid")
        .set(payload)
        .await()
      markHeartbeatSuccess()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  fun observeCloudPilotProgression(uid: String): Flow<String?> = callbackFlow {
    val cleanUid = uid.trim()
    val fs = firestore
    if (fs == null || cleanUid.isEmpty() || cleanUid.startsWith("dev_") || cleanUid.startsWith("drifter_")) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val reg =
      fs.collection("global_state")
        .document("pilot_prog_$cleanUid")
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            trySend(snapshot.getString("payloadJson"))
          } else {
            trySend(null)
          }
        }
    awaitClose { reg.remove() }
  }

  fun observeSectorComms(): Flow<List<SyndicateChatMessage>> {
    val path = "sector_comms"
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .orderBy(FieldPath.documentId(), Query.Direction.DESCENDING)
      .limit(160)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        snapshot
          .toObjects(
            SyndicateChatMessage::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
          .map { msg ->
            msg.copy(senderSyndicateTag = sanitizeSyndicateTag(msg.senderSyndicateTag))
          }
          .sortedBy { it.createdAt?.toDate()?.time ?: it.createdAtMs }
          .takeLast(160)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun postSectorCommMessage(msg: SyndicateChatMessage): Result<Unit> = runCatching {
    val uid = requireUserId()
    val rawId = msg.id.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    val docId =
      if (rawId.matches(Regex("^comm_\\d{13}_.*$"))) {
        rawId
      } else {
        buildSortableEventDocId("comm", msg.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis())
      }
    val docRef = db.collection("sector_comms").document(docId)
    val safeLabel = msg.timestampLabel.trim().uppercase(Locale.US).take(24).ifEmpty { "#SECTOR-LOUNGE" }
    val safeObjective =
      (if (
        msg.armadaObjective.startsWith("BUILD|", ignoreCase = true) ||
          msg.armadaObjective.startsWith("ROOM|", ignoreCase = true) ||
          msg.armadaObjective.startsWith("BUG|", ignoreCase = true)
      ) {
        msg.armadaObjective.trim()
      } else {
        UgcModeration.sanitizeUgcText(msg.armadaObjective)
      }).take(120)

    val payload =
      mapOf(
        "senderUid" to uid,
        "visibility" to "public",
        "senderCallsign" to sanitizeCallsign(msg.senderCallsign),
        "senderSyndicateTag" to sanitizeSyndicateTag(msg.senderSyndicateTag),
        "timestampLabel" to safeLabel,
        "messageText" to UgcModeration.sanitizeUgcText(msg.messageText).take(240),
        "isArmadaRecruitBanner" to msg.isArmadaRecruitBanner,
        "armadaName" to sanitizeArmadaTag(msg.armadaName).take(14),
        "armadaCurrentSize" to msg.armadaCurrentSize.coerceIn(1, 5),
        "armadaMaxSize" to msg.armadaMaxSize.coerceIn(1, 5),
        "armadaObjective" to safeObjective,
        "requestSent" to msg.requestSent,
        "createdAtMs" to msg.createdAtMs.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
      )
    try {
      docRef.set(payload).await()
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  suspend fun submitBugReportToCloud(report: SectorBugReport): Result<Unit> = runCatching {
    val now = report.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
    val rawId = report.id.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    val docId = rawId.ifEmpty { "bug_$now" }
    val safeDesc = UgcModeration.sanitizeUgcText(report.description).trim().take(220)
    if (safeDesc.isEmpty()) return@runCatching
    val safeCat = report.category.trim().uppercase(Locale.US).take(24).ifEmpty { "PHYSICS / COLLISION" }

    val fs = firestore
    if (fs != null && isAuthenticatedNonGuest()) {
      val uid = requireUserId()
      val reportPayload =
        mapOf(
          "reporterUid" to uid,
          "reporterCallsign" to sanitizeCallsign(report.reporterCallsign),
          "syndicateTag" to sanitizeSyndicateTag(report.syndicateTag),
          "category" to safeCat,
          "description" to safeDesc,
          "buildVersion" to report.buildVersion,
          "activeMode" to report.activeMode.take(32),
          "activeShipId" to report.activeShipId.coerceIn(1, 10),
          "screenDpSummary" to report.screenDpSummary.take(40),
          "createdAtMs" to now,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      try {
        fs.collection("sector_bug_reports").document(docId).set(reportPayload).await()
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {}
    }

    if (isAuthenticatedNonGuest()) {
      val commCard =
        SyndicateChatMessage(
          id = buildSortableEventDocId("comm", now, "bug"),
          senderUid = requireUserId(),
          senderCallsign = report.reporterCallsign,
          senderSyndicateTag = report.syndicateTag,
          timestampLabel = "#BUG-REPORTS",
          messageText = "[$safeCat] $safeDesc",
          isArmadaRecruitBanner = false,
          armadaName = "",
          armadaCurrentSize = 1,
          armadaMaxSize = 5,
          armadaObjective = "BUG|$safeCat|v${report.buildVersion}|${report.activeMode.take(24)}".take(120),
          createdAtMs = now,
        )
      postSectorCommMessage(commCard).getOrThrow()
    }
  }

  private fun calibrationDocIdForRoom(customGameId: String): String {
    val trimmed = customGameId.trim()
    if (
      trimmed.isEmpty() ||
        trimmed.equals("global_custom", ignoreCase = true) ||
        trimmed.equals("custom", ignoreCase = true)
    ) {
      return "custom_game_calibration"
    }
    val roomToken = sanitizeCustomRoomCode(trimmed.substringAfterLast('_')).ifEmpty { "default" }
    return "custom_calib_$roomToken"
  }

  suspend fun broadcastCustomGameCalibration(
    customGameId: String,
    authorCallsign: String,
    payloadJson: String,
  ): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val safeGameId = customGameId.trim().take(40).ifEmpty { "custom" }
    val safeAuthor = sanitizeCallsign(authorCallsign)
    val docId = calibrationDocIdForRoom(safeGameId)
    val payload =
      mapOf(
        "customGameId" to safeGameId,
        "authorCallsign" to safeAuthor,
        "payloadJson" to payloadJson.take(16384),
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document(docId)
        .set(payload)
        .await()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  fun observeCustomGameCalibration(): Flow<LiveCalibrationBroadcast?> =
    observeCustomGameCalibrationForRoom("custom")

  fun observeCustomGameCalibrationForRoom(customGameId: String): Flow<LiveCalibrationBroadcast?> = callbackFlow {
    val fs = firestore
    if (fs == null || !isAuthenticatedNonGuest()) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val docId = calibrationDocIdForRoom(customGameId)
    val reg =
      fs.collection("global_state")
        .document(docId)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            val broadcast =
              LiveCalibrationBroadcast(
                customGameId = snapshot.getString("customGameId") ?: "",
                authorCallsign = snapshot.getString("authorCallsign") ?: "",
                payloadJson = snapshot.getString("payloadJson") ?: "",
                updatedAtMs = snapshot.getLong("updatedAtMs") ?: 0L,
              )
            trySend(broadcast)
          } else {
            trySend(null)
          }
        }
    awaitClose { reg.remove() }
  }

  suspend fun saveSectorWorldStateJson(sectorId: String, payloadJson: String): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val uid = auth?.currentUser?.uid ?: return false
    val safeSector = sanitizeMode(sectorId)
    if (safeSector.equals("NEXUS_LOBBY", ignoreCase = true)) return false
    val payload =
      mapOf(
        "ownerId" to uid,
        "sectorId" to safeSector,
        "payloadJson" to payloadJson.take(15500),
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document("sector_world_$safeSector")
        .set(payload)
        .await()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  fun observeSectorWorldStateJson(sectorId: String): Flow<String?> = callbackFlow {
    val fs = firestore
    val safeSector = sanitizeMode(sectorId)
    if (fs == null || !isAuthenticatedNonGuest() || safeSector.equals("NEXUS_LOBBY", ignoreCase = true)) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val reg =
      fs.collection("global_state")
        .document("sector_world_$safeSector")
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            trySend(snapshot.getString("payloadJson"))
          } else {
            trySend(null)
          }
        }
    awaitClose { reg.remove() }
  }

  private fun sanitizeCustomRoomCode(raw: String): String =
    raw.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "").take(8)

  private fun sanitizeCustomBaseMode(raw: String): String {
    val clean = raw.trim().uppercase(Locale.US)
    val allowed =
      setOf(
        "SECTOR_CONVERGENCE",
        "RIFT_SKIRMISH",
        "FLUX_CORE",
        "STASIS_BREACH",
        "RIFT_CONTROL",
        "SYNDICATE_WARS",
      )
    return if (clean in allowed) clean else "SECTOR_CONVERGENCE"
  }

  private val customScaleSuffixRegex =
    Regex(
      """\s*\{DT(\d{1,3})FC(\d{1,3})(?:BC(\d{1,2}))?(?:BS(\d))?(?:SC(\d{1,3}))?\}\s*$""",
      RegexOption.IGNORE_CASE,
    )

  private fun DocumentSnapshot.toCloudCustomGameRoomSafe(): CloudCustomGameRoom? {
    if (!exists()) return null
    val rawVisibility = getString("visibility")?.trim()?.lowercase(Locale.US) ?: ""
    if (rawVisibility == "deleted") return null
    val code = sanitizeCustomRoomCode(getString("roomCode") ?: id)
    if (code.length !in 4..8) return null
    val priv = getBoolean("privateRoom") ?: (rawVisibility == "private")
    val defaultInst = "${if (priv) "priv" else "pub"}_$code"
    val inst =
      (getString("instanceId")?.trim()?.replace(Regex("[^a-zA-Z0-9_\\-]"), "")?.take(23))
        ?.takeIf { it.length >= 4 }
        ?: defaultInst
    val rawTitle = (getString("title")?.trim()?.take(48))?.takeIf { it.length >= 2 } ?: "CUSTOM RIFT [$code]"
    val scaleMatch = customScaleSuffixRegex.find(rawTitle)
    val botsOn = getBoolean("botsEnabled") ?: true
    val parsedDtPct =
      scaleMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { snapCustomFivePercentScale(it) }
        ?: ((get("damageTakenScalePct") as? Number)?.toInt()?.let { snapCustomFivePercentScale(it) } ?: 100)
    val parsedFcPct =
      scaleMatch?.groupValues?.getOrNull(2)?.toIntOrNull()?.let { snapCustomFivePercentScale(it) }
        ?: ((get("weaponFluxCostScalePct") as? Number)?.toInt()?.let { snapCustomFivePercentScale(it) } ?: 100)
    val parsedBotCount =
      scaleMatch?.groupValues?.getOrNull(3)?.takeIf { it.isNotEmpty() }?.toIntOrNull()?.coerceIn(0, 19)
        ?: (if (botsOn) 12 else 0)
    val parsedBotSkill =
      scaleMatch?.groupValues?.getOrNull(4)?.takeIf { it.isNotEmpty() }?.toIntOrNull()?.coerceIn(0, 3) ?: 1
    val parsedScoreCap =
      scaleMatch?.groupValues?.getOrNull(5)?.takeIf { it.isNotEmpty() }?.toIntOrNull()?.coerceIn(5, 500) ?: 50
    val displayTitle =
      rawTitle.replace(customScaleSuffixRegex, "").trim().ifBlank { "CUSTOM RIFT [$code]" }
    return CloudCustomGameRoom(
      id = id,
      roomCode = code,
      instanceId = inst,
      hostUid = getString("hostUid") ?: "",
      hostCallsign = sanitizeCallsign(getString("hostCallsign") ?: "PILOT"),
      title = displayTitle,
      visibility = rawVisibility.ifBlank { if (priv) "private" else "public" },
      privateRoom = priv,
      baseMode = sanitizeCustomBaseMode(getString("baseMode") ?: "SECTOR_CONVERGENCE"),
      teamSizeBracket = ((get("teamSizeBracket") as? Number)?.toInt() ?: 5).coerceIn(1, 20),
      matchDurationMinutes = ((get("matchDurationMinutes") as? Number)?.toInt() ?: 10).coerceIn(0, 120),
      allowArmadasInFfa = getBoolean("allowArmadasInFfa") ?: true,
      botsEnabled = botsOn && parsedBotCount > 0,
      bulletSizeMult = ((get("bulletSizeMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 4.0),
      damageMult = ((get("damageMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 4.0),
      speedMult = ((get("speedMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 3.0),
      healthMult = ((get("healthMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 4.0),
      rechargeMult = ((get("rechargeMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.25, 4.0),
      crateSpawnMult = ((get("crateSpawnMult") as? Number)?.toDouble() ?: 1.0).coerceIn(0.0, 4.0),
      damageTakenScalePct = parsedDtPct,
      weaponFluxCostScalePct = parsedFcPct,
      botCount = parsedBotCount,
      botSkillLevel = parsedBotSkill,
      scoreCap = parsedScoreCap,
      createdAtMs = (get("createdAtMs") as? Number)?.toLong() ?: 0L,
      createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
      updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
    )
  }

  suspend fun saveCustomGameRoom(room: CloudCustomGameRoom): Result<Unit> = runCatching {
    val uid = requireUserId()
    val cleanCode = sanitizeCustomRoomCode(room.roomCode)
    if (cleanCode.length !in 4..8) {
      throw IllegalArgumentException("Custom game Join Code must be 4 to 8 uppercase characters.")
    }
    val priv = room.privateRoom
    val cleanVis = if (priv) "private" else "public"
    val fallbackInst = "${if (priv) "priv" else "pub"}_$cleanCode"
    val cleanInst =
      room.instanceId
        .trim()
        .replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        .take(23)
        .let { if (it.length >= 4) it else fallbackInst }
    val safeCallsign = sanitizeCallsign(room.hostCallsign)
    val dtPct = snapCustomFivePercentScale(room.damageTakenScalePct)
    val fcPct = snapCustomFivePercentScale(room.weaponFluxCostScalePct)
    val cleanBotCount = if (!room.botsEnabled) 0 else room.botCount.coerceIn(0, 19)
    val cleanBotSkill = room.botSkillLevel.coerceIn(0, 3)
    val cleanScoreCap = room.scoreCap.coerceIn(5, 500)
    val hasNonDefaultRules =
      dtPct != 100 || fcPct != 100 || cleanBotCount != 12 || cleanBotSkill != 1 || cleanScoreCap != 50
    val scaleTag =
      if (hasNonDefaultRules) {
        " {DT${dtPct}FC${fcPct}BC${cleanBotCount}BS${cleanBotSkill}SC${cleanScoreCap}}"
      } else {
        ""
      }
    val strippedTitle =
      UgcModeration.sanitizeUgcText(room.title.replace(customScaleSuffixRegex, ""))
        .trim()
        .let { if (it.length >= 2) it else "$safeCallsign RIFT [$cleanCode]" }
    val maxBaseTitleLen = (48 - scaleTag.length).coerceAtLeast(8)
    val safeTitle = (strippedTitle.take(maxBaseTitleLen).trimEnd() + scaleTag).take(48)
    val safeBaseMode = sanitizeCustomBaseMode(room.baseMode)
    val nowMs = room.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
    val docRef = db.collection("custom_games").document(cleanCode)
    val resolvedHostUid = room.hostUid.trim().ifBlank { uid }

    val mutablePayload =
      mapOf(
        "instanceId" to cleanInst,
        "hostUid" to resolvedHostUid,
        "hostCallsign" to safeCallsign,
        "title" to safeTitle,
        "visibility" to cleanVis,
        "privateRoom" to priv,
        "baseMode" to safeBaseMode,
        "teamSizeBracket" to room.teamSizeBracket.coerceIn(1, 20),
        "matchDurationMinutes" to room.matchDurationMinutes.coerceIn(0, 120),
        "allowArmadasInFfa" to room.allowArmadasInFfa,
        "botsEnabled" to room.botsEnabled,
        "bulletSizeMult" to room.bulletSizeMult.coerceIn(0.25, 4.0),
        "damageMult" to room.damageMult.coerceIn(0.25, 4.0),
        "speedMult" to room.speedMult.coerceIn(0.25, 3.0),
        "healthMult" to room.healthMult.coerceIn(0.25, 4.0),
        "rechargeMult" to room.rechargeMult.coerceIn(0.25, 4.0),
        "crateSpawnMult" to room.crateSpawnMult.coerceIn(0.0, 4.0),
        "createdAtMs" to nowMs.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

    try {
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val createPayload =
          mutablePayload +
            mapOf(
              "roomCode" to cleanCode,
              "hostUid" to uid,
              "createdAt" to FieldValue.serverTimestamp(),
            )
        docRef.set(createPayload).await()
      } else if (existing.getString("hostUid") == uid) {
        docRef.update(mutablePayload).await()
      } else {
        throw IllegalStateException("Join Code [$cleanCode] is already in use by another pilot.")
      }
      markHeartbeatSuccess()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.WRITE, docRef.path)
      }
      throw e
    }
  }

  fun observePublicCustomGames(): Flow<List<CloudCustomGameRoom>> {
    val path = "custom_games"
    return db.collection(path)
      .whereEqualTo("visibility", "public")
      .whereEqualTo("privateRoom", false)
      .snapshots()
      .map { snapshot ->
        markSnapshotSuccess()
        val nowWallMs = System.currentTimeMillis()
        snapshot.documents
          .mapNotNull { doc -> doc.toCloudCustomGameRoomSafe() }
          .filter { room ->
            !room.visibility.equals("deleted", ignoreCase = true) &&
              run {
                val updatedMs = room.updatedAt?.toDate()?.time ?: room.createdAtMs
                updatedMs <= 0L || kotlin.math.abs(nowWallMs - updatedMs) <= 6L * 3600_000L
              }
          }
          .sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAtMs }
          .take(40)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && isAuthenticatedNonGuest()) {
          markSyncError(exceptionToLog)
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
  }

  suspend fun getCustomGameByJoinCode(rawCode: String): Result<CloudCustomGameRoom?> = runCatching {
    requireUserId()
    val cleanCode = sanitizeCustomRoomCode(rawCode)
    if (cleanCode.length !in 4..8) {
      return@runCatching null
    }
    val docRef = db.collection("custom_games").document(cleanCode)
    try {
      val snap = docRef.get().await()
      markSnapshotSuccess()
      if (snap.exists()) snap.toCloudCustomGameRoomSafe() else null
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (isAuthenticatedNonGuest()) {
        markSyncError(e)
        handleFirestoreError(e, OperationType.GET, docRef.path)
      }
      throw e
    }
  }

  suspend fun deleteCustomGameRoom(instanceId: String, requesterUid: String): Boolean {
    val cleanInst = instanceId.trim()
    if (cleanInst.isBlank()) return false
    val uid = requesterUid.trim().ifBlank { runCatching { requireUserId() }.getOrDefault("") }
    val derivedCode = sanitizeCustomRoomCode(cleanInst.substringAfterLast('_'))
    val targetDocId = if (derivedCode.length in 4..8) derivedCode else cleanInst
    val docRef = db.collection("custom_games").document(targetDocId)
    val softDeletePayload =
      mapOf(
        "visibility" to "deleted",
        "privateRoom" to true,
        "deletedAtMs" to System.currentTimeMillis(),
        "deletedByUid" to uid,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return try {
      docRef.delete().await()
      markHeartbeatSuccess()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (e: FirebaseFirestoreException) {
      // Fallback to soft-delete merge when hard delete is blocked by Firestore security rules
      try {
        docRef.set(softDeletePayload, SetOptions.merge()).await()
        markHeartbeatSuccess()
        true
      } catch (mergeErr: CancellationException) {
        throw mergeErr
      } catch (mergeErr: Exception) {
        if (isAuthenticatedNonGuest()) {
          markSyncError(mergeErr)
          handleFirestoreError(mergeErr, OperationType.WRITE, docRef.path)
        }
        false
      }
    } catch (e: Exception) {
      // Also attempt soft-delete merge if a security/permission exception was wrapped
      val isPermissionDenied =
        e.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true ||
          e.cause is FirebaseFirestoreException
      if (isPermissionDenied) {
        try {
          docRef.set(softDeletePayload, SetOptions.merge()).await()
          markHeartbeatSuccess()
          true
        } catch (mergeErr: CancellationException) {
          throw mergeErr
        } catch (mergeErr: Exception) {
          if (isAuthenticatedNonGuest()) {
            markSyncError(mergeErr)
            handleFirestoreError(mergeErr, OperationType.WRITE, docRef.path)
          }
          false
        }
      } else {
        if (isAuthenticatedNonGuest()) {
          markSyncError(e)
          handleFirestoreError(e, OperationType.DELETE, docRef.path)
        }
        false
      }
    }
  }

  suspend fun saveCloudRsiGateMode(mode: RsiTelemetryMode): Boolean {
    if (!isAuthenticatedNonGuest()) return false
    val fs = firestore ?: return false
    val uid = auth.currentUser?.uid?.trim().orEmpty()
    if (uid.isEmpty()) return false
    val payload =
      mapOf(
        "mode" to mode.name,
        "updatedByUid" to uid,
        "updatedAtMs" to System.currentTimeMillis(),
      )
    return try {
      fs.collection("global_state")
        .document("rsi_telemetry_config")
        .set(payload)
        .await()
      markHeartbeatSuccess()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
  }

  suspend fun fetchCloudRsiGateMode(): RsiTelemetryMode? {
    val fs = firestore ?: return null
    return try {
      val snap =
        fs.collection("global_state")
          .document("rsi_telemetry_config")
          .get()
          .await()
      if (!snap.exists()) return null
      val rawMode = snap.getString("mode")?.trim()?.uppercase(Locale.US).orEmpty()
      if (rawMode.isEmpty()) return null
      runCatching { RsiTelemetryMode.valueOf(rawMode) }.getOrNull()
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      null
    }
  }

  companion object {
    internal fun buildSortableEventDocId(
      prefix: String,
      timestampMs: Long,
      salt: String = "",
    ): String {
      val cleanPrefix = prefix.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "").ifEmpty { "evt" }
      val paddedTs = timestampMs.coerceAtLeast(0L).toString().padStart(13, '0')
      val cleanSalt = salt.trim().replace(Regex("[^a-zA-Z0-9_-]"), "").take(16)
      val rand = (100..999).random()
      return if (cleanSalt.isNotEmpty()) "${cleanPrefix}_${paddedTs}_${cleanSalt}_${rand}"
      else "${cleanPrefix}_${paddedTs}_${rand}"
    }
  }
}

data class RiftTelemetryUploadResult(
  val ok: Boolean,
  val quotaPause: Boolean,
  val detail: String,
)

object RiftTelemetryUploader {
  @Volatile var lastUploadDetail: String = ""

  internal fun classifyWebhookResponse(
    finalCode: Int,
    responseBody: String,
  ): RiftTelemetryUploadResult {
    val parsed = runCatching { JSONObject(responseBody) }.getOrNull()
    if (parsed != null) {
      if (parsed.optBoolean("quotaPause", false)) {
        val err = parsed.optString("error", "").trim()
        val detail =
          if (err.isBlank() || err.equals("quota_paused", ignoreCase = true)) {
            "ERR: QUOTA_PAUSED"
          } else {
            "ERR: QUOTA_PAUSED (${err.uppercase(Locale.US).take(26)})"
          }
        return RiftTelemetryUploadResult(
          ok = false,
          quotaPause = true,
          detail = detail,
        )
      }
      if (parsed.optBoolean("ok", false)) {
        val modeLabel = parsed.optString("mode", "saved").trim().ifEmpty { "saved" }.uppercase(Locale.US)
        return RiftTelemetryUploadResult(
          ok = true,
          quotaPause = false,
          detail = "OK ($modeLabel)",
        )
      }
      val err = parsed.optString("error", "").trim()
      if (err.isNotEmpty()) {
        val lowerErr = err.lowercase(Locale.US)
        val looksQuota =
          lowerErr.contains("quota") ||
            lowerErr.contains("rate") ||
            lowerErr.contains("exceeded")
        if (looksQuota) {
          return RiftTelemetryUploadResult(
            ok = false,
            quotaPause = true,
            detail = "ERR: QUOTA_PAUSED",
          )
        }
        val looksUnauthorized =
          lowerErr.contains("unauthorized") ||
            lowerErr.contains("invalid_token") ||
            lowerErr.contains("bad token") ||
            lowerErr.contains("forbidden")
        if (looksUnauthorized) {
          return RiftTelemetryUploadResult(
            ok = false,
            quotaPause = false,
            detail = "ERR: UNAUTHORIZED",
          )
        }
        return RiftTelemetryUploadResult(
          ok = false,
          quotaPause = false,
          detail = "ERR: ${err.uppercase(Locale.US).take(42)}",
        )
      }
      if (finalCode in 200..299) {
        return RiftTelemetryUploadResult(
          ok = false,
          quotaPause = false,
          detail = "ERR: WEBHOOK_REJECTED (HTTP $finalCode)",
        )
      }
    }

    if (finalCode == 429 || finalCode == 503) {
      return RiftTelemetryUploadResult(
        ok = false,
        quotaPause = true,
        detail = "ERR: QUOTA_PAUSED (HTTP $finalCode)",
      )
    }
    if (finalCode == 401) {
      return RiftTelemetryUploadResult(
        ok = false,
        quotaPause = false,
        detail = "ERR: UNAUTHORIZED",
      )
    }
    if (finalCode == 403) {
      return RiftTelemetryUploadResult(
        ok = false,
        quotaPause = false,
        detail = "HTTP 403",
      )
    }
    if (finalCode == 404) {
      return RiftTelemetryUploadResult(
        ok = false,
        quotaPause = false,
        detail = "HTTP 404",
      )
    }

    val lower = responseBody.lowercase(Locale.US)
    val looksLikeQuota =
      lower.contains("quota") ||
        lower.contains("rate limit") ||
        lower.contains("too many times") ||
        lower.contains("exceeded")
    if (looksLikeQuota) {
      return RiftTelemetryUploadResult(
        ok = false,
        quotaPause = true,
        detail = "ERR: QUOTA_PAUSED",
      )
    }
    val looksLikeUnauthorized =
      lower.contains("unauthorized") ||
        lower.contains("accounts.google.com") ||
        lower.contains("servicelogin") ||
        lower.contains("access denied")
    if (looksLikeUnauthorized) {
      return RiftTelemetryUploadResult(
        ok = false,
        quotaPause = false,
        detail = "ERR: UNAUTHORIZED",
      )
    }
    if (finalCode in 400..599) {
      return RiftTelemetryUploadResult(
        ok = false,
        quotaPause = false,
        detail = "HTTP $finalCode",
      )
    }
    return RiftTelemetryUploadResult(
      ok = false,
      quotaPause = false,
      detail = "ERR: NON_JSON_RESPONSE (HTTP $finalCode)",
    )
  }

  suspend fun uploadSessionToGoogleDriveDetailed(
    uid: String,
    payloadJson: String,
    webhookUrl: String = com.example.BuildConfig.RIFT_TELEMETRY_WEBHOOK_URL,
    token: String = com.example.BuildConfig.RIFT_TELEMETRY_TOKEN,
  ): RiftTelemetryUploadResult =
    withContext(Dispatchers.IO) {
      val cleanUrl = webhookUrl.trim()
      val cleanToken = token.trim()
      val cleanPayload = payloadJson.trim()
      if (cleanUrl.isBlank()) {
        return@withContext RiftTelemetryUploadResult(ok = false, quotaPause = false, detail = "ERR: NO_WEBHOOK_URL")
          .also { lastUploadDetail = it.detail }
      }
      if (cleanToken.isBlank()) {
        return@withContext RiftTelemetryUploadResult(ok = false, quotaPause = false, detail = "ERR: UNAUTHORIZED")
          .also { lastUploadDetail = it.detail }
      }
      if (cleanPayload.isBlank()) {
        return@withContext RiftTelemetryUploadResult(ok = false, quotaPause = false, detail = "ERR: EMPTY_PAYLOAD")
          .also { lastUploadDetail = it.detail }
      }
      var postConn: HttpURLConnection? = null
      var followConn: HttpURLConnection? = null
      try {
        val body =
          JSONObject()
            .apply {
              put("token", cleanToken)
              put("uid", uid.trim().take(64))
              put("payload", cleanPayload)
            }
            .toString()

        postConn =
          (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 7000
            readTimeout = 9000
            instanceFollowRedirects = false
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
          }
        OutputStreamWriter(postConn.outputStream, Charsets.UTF_8).use { writer ->
          writer.write(body)
          writer.flush()
        }

        val initialCode = postConn.responseCode
        val finalCode: Int
        val responseBody: String
        if (initialCode in listOf(301, 302, 303, 307, 308)) {
          val location = postConn.getHeaderField("Location")?.trim().orEmpty()
          postConn.disconnect()
          postConn = null
          if (location.isBlank()) {
            return@withContext RiftTelemetryUploadResult(
              ok = false,
              quotaPause = false,
              detail = "HTTP $initialCode (MISSING_REDIRECT)",
            ).also { lastUploadDetail = it.detail }
          }
          followConn =
            (URL(location).openConnection() as HttpURLConnection).apply {
              requestMethod = "GET"
              connectTimeout = 7000
              readTimeout = 9000
              instanceFollowRedirects = true
              setRequestProperty("Accept", "application/json")
            }
          finalCode = followConn.responseCode
          responseBody = readResponseBodySafe(followConn, finalCode)
        } else {
          finalCode = initialCode
          responseBody = readResponseBodySafe(postConn, initialCode)
        }

        classifyWebhookResponse(finalCode, responseBody).also { lastUploadDetail = it.detail }
      } catch (e: CancellationException) {
        throw e
      } catch (ex: Throwable) {
        val exName = ex.javaClass.simpleName.ifBlank { "ERROR" }.uppercase(Locale.US)
        RiftTelemetryUploadResult(
          ok = false,
          quotaPause = false,
          detail = "NET: $exName",
        ).also { lastUploadDetail = it.detail }
      } finally {
        runCatching { postConn?.disconnect() }
        runCatching { followConn?.disconnect() }
      }
    }

  suspend fun uploadSessionToGoogleDrive(
    uid: String,
    payloadJson: String,
    webhookUrl: String = com.example.BuildConfig.RIFT_TELEMETRY_WEBHOOK_URL,
    token: String = com.example.BuildConfig.RIFT_TELEMETRY_TOKEN,
  ): Pair<Boolean, Boolean> {
    val res = uploadSessionToGoogleDriveDetailed(uid, payloadJson, webhookUrl, token)
    return res.ok to res.quotaPause
  }

  private fun readResponseBodySafe(conn: HttpURLConnection, code: Int): String {
    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
    if (stream == null) return ""
    return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
      val sb = StringBuilder()
      var line = reader.readLine()
      while (line != null && sb.length < 16_384) {
        sb.append(line)
        line = reader.readLine()
      }
      sb.toString()
    }
  }
}
