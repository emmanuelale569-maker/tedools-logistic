package com.example.firebase

import android.content.Context
import com.example.R
import com.example.config.TedoolsConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(expectedUid: String? = null): String {
    val uid =
      auth.currentUser?.uid
        ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    if (uid.isBlank()) {
      throw IllegalStateException("Authenticated user UID is blank.")
    }
    if (expectedUid != null) {
      check(uid == expectedUid) { "Signed-in user changed; refusing cross-user operation." }
    }
    return uid
  }

  private fun safeDocKey(raw: String): String {
    val sanitized = raw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)
    require(sanitized.isNotBlank()) { "Document key must not be blank." }
    return sanitized
  }

  fun observeUserProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
    val uid = requireUserId(userId)
    val path = "users/$uid"
    emitAll(
      db.collection("users")
        .document(uid)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              FirestoreUserProfile::class.java,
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
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  fun observeSavedShipments(userId: String): Flow<List<FirestoreSavedShipment>> = flow {
    val uid = requireUserId(userId)
    val path = "users/$uid/saved_shipments"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("saved_shipments")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestoreSavedShipment::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeTrackingHistory(userId: String): Flow<List<FirestoreTrackingHistory>> = flow {
    val uid = requireUserId(userId)
    val path = "users/$uid/tracking_history"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("tracking_history")
        .orderBy("searchedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
        .limit(8)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestoreTrackingHistory::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureUserProfile(
    userId: String,
    displayName: String,
    email: String,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId(userId)
      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val cleanName = displayName.trim().take(100).ifBlank { "Customer" }
        val cleanEmail = email.trim().take(160)
        val payload =
          buildMap<String, Any> {
            put("userId", uid)
            put("displayName", cleanName)
            if (cleanEmail.isNotEmpty()) put("email", cleanEmail)
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
          }
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun upsertUserProfile(
    userId: String,
    displayName: String,
    email: String,
    phone: String,
    address: String,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId(userId)
      val cleanName = displayName.trim().take(100).ifBlank { "Customer" }
      val cleanEmail = email.trim().take(160)
      val cleanPhone = phone.trim().take(40)
      val cleanAddress = address.trim().take(300)

      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val createPayload =
          buildMap<String, Any> {
            put("userId", uid)
            put("displayName", cleanName)
            if (cleanEmail.isNotEmpty()) put("email", cleanEmail)
            if (cleanPhone.isNotEmpty()) put("phone", cleanPhone)
            if (cleanAddress.isNotEmpty()) put("address", cleanAddress)
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
          }
        docRef.set(createPayload).await()
      } else {
        val updatePayload =
          buildMap<String, Any> {
            put("displayName", cleanName)
            put("phone", cleanPhone)
            put("address", cleanAddress)
            put("updatedAt", FieldValue.serverTimestamp())
          }
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun saveShipment(
    userId: String,
    trackingNumber: String,
    notifyEnabled: Boolean = true,
    origin: String = "",
    destination: String = "",
    lastStatus: String = "",
  ): Result<Unit> {
    val normalized = TedoolsConfig.normalizeTrackingNumber(trackingNumber)
    val docKey = safeDocKey(normalized)
    val path = "users/$userId/saved_shipments/$docKey"
    return try {
      val uid = requireUserId(userId)
      require(normalized.length in 2..64) { "Invalid tracking number length." }
      val cleanOrigin = origin.trim().take(120)
      val cleanDestination = destination.trim().take(120)
      val cleanStatus = lastStatus.trim().take(64)

      val docRef =
        db.collection("users").document(uid).collection("saved_shipments").document(docKey)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val createPayload =
          buildMap<String, Any> {
            put("userId", uid)
            put("trackingNumber", normalized)
            put("notifyEnabled", notifyEnabled)
            if (cleanOrigin.isNotEmpty()) put("origin", cleanOrigin)
            if (cleanDestination.isNotEmpty()) put("destination", cleanDestination)
            if (cleanStatus.isNotEmpty()) put("lastStatus", cleanStatus)
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
          }
        docRef.set(createPayload).await()
      } else {
        val updatePayload =
          buildMap<String, Any> {
            put("notifyEnabled", notifyEnabled)
            if (cleanOrigin.isNotEmpty()) put("origin", cleanOrigin)
            if (cleanDestination.isNotEmpty()) put("destination", cleanDestination)
            if (cleanStatus.isNotEmpty()) put("lastStatus", cleanStatus)
            put("updatedAt", FieldValue.serverTimestamp())
          }
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun setNotify(
    userId: String,
    trackingNumber: String,
    notifyEnabled: Boolean,
  ): Result<Unit> {
    val normalized = TedoolsConfig.normalizeTrackingNumber(trackingNumber)
    val docKey = safeDocKey(normalized)
    val path = "users/$userId/saved_shipments/$docKey"
    return try {
      val uid = requireUserId(userId)
      val docRef =
        db.collection("users").document(uid).collection("saved_shipments").document(docKey)
      docRef
        .update(
          mapOf(
            "notifyEnabled" to notifyEnabled,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun removeSavedShipment(
    userId: String,
    trackingNumber: String,
  ): Result<Unit> {
    val normalized = TedoolsConfig.normalizeTrackingNumber(trackingNumber)
    val docKey = safeDocKey(normalized)
    val path = "users/$userId/saved_shipments/$docKey"
    return try {
      val uid = requireUserId(userId)
      db.collection("users").document(uid).collection("saved_shipments").document(docKey).delete()
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun recordTrackingHistory(
    userId: String,
    trackingNumber: String,
  ): Result<Unit> {
    val normalized = TedoolsConfig.normalizeTrackingNumber(trackingNumber)
    val docKey = safeDocKey(normalized)
    val path = "users/$userId/tracking_history/$docKey"
    return try {
      val uid = requireUserId(userId)
      require(normalized.length in 2..64) { "Invalid tracking number length." }
      val docRef =
        db.collection("users").document(uid).collection("tracking_history").document(docKey)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        docRef
          .set(
            mapOf(
              "userId" to uid,
              "trackingNumber" to normalized,
              "searchedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        docRef.update(mapOf("searchedAt" to FieldValue.serverTimestamp())).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }
}
