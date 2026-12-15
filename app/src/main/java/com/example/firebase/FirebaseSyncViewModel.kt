package com.example.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.SavedShipmentItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface FirestoreUiState<out T> {
  data object Loading : FirestoreUiState<Nothing>
  data class Success<T>(val data: T) : FirestoreUiState<T>
  data class Error(val message: String) : FirestoreUiState<Nothing>
}

class FirebaseSyncViewModel(
  private val repository: FirestoreRepository,
  private val currentUserId: String,
) : ViewModel() {

  val profileState: StateFlow<FirestoreUiState<FirestoreUserProfile?>> =
    repository
      .observeUserProfile(currentUserId)
      .map<FirestoreUserProfile?, FirestoreUiState<FirestoreUserProfile?>> {
        FirestoreUiState.Success(it)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing profile", rootError)
        emit(FirestoreUiState.Error(rootError.localizedMessage ?: "Failed to load cloud profile"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FirestoreUiState.Loading,
      )

  val savedShipmentsState: StateFlow<FirestoreUiState<List<FirestoreSavedShipment>>> =
    repository
      .observeSavedShipments(currentUserId)
      .map<List<FirestoreSavedShipment>, FirestoreUiState<List<FirestoreSavedShipment>>> {
        FirestoreUiState.Success(it)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing saved shipments", rootError)
        emit(FirestoreUiState.Error(rootError.localizedMessage ?: "Failed to observe cloud shipments"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FirestoreUiState.Loading,
      )

  val trackingHistoryState: StateFlow<FirestoreUiState<List<FirestoreTrackingHistory>>> =
    repository
      .observeTrackingHistory(currentUserId)
      .map<List<FirestoreTrackingHistory>, FirestoreUiState<List<FirestoreTrackingHistory>>> {
        FirestoreUiState.Success(it)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing tracking history", rootError)
        emit(FirestoreUiState.Error(rootError.localizedMessage ?: "Failed to load history"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FirestoreUiState.Loading,
      )

  fun ensureInitialized(displayName: String, email: String) {
    viewModelScope.launch {
      repository.ensureUserProfile(currentUserId, displayName, email)
    }
  }

  fun syncSavedFromApp(items: List<SavedShipmentItem>) {
    if (items.isEmpty()) return
    viewModelScope.launch {
      items.forEach { item ->
        repository.saveShipment(
          userId = currentUserId,
          trackingNumber = item.trackingNumber,
          notifyEnabled = item.notify,
          origin = item.shipment.origin,
          destination = item.shipment.destination,
          lastStatus = item.shipment.status,
        )
      }
    }
  }

  fun saveShipment(
    trackingNumber: String,
    notifyEnabled: Boolean = true,
    origin: String = "",
    destination: String = "",
    lastStatus: String = "",
    onResult: (Result<Unit>) -> Unit = {},
  ) {
    viewModelScope.launch {
      val result =
        repository.saveShipment(
          userId = currentUserId,
          trackingNumber = trackingNumber,
          notifyEnabled = notifyEnabled,
          origin = origin,
          destination = destination,
          lastStatus = lastStatus,
        )
      onResult(result)
    }
  }

  fun setNotify(
    trackingNumber: String,
    notifyEnabled: Boolean,
    onResult: (Result<Unit>) -> Unit = {},
  ) {
    viewModelScope.launch {
      val result = repository.setNotify(currentUserId, trackingNumber, notifyEnabled)
      onResult(result)
    }
  }

  fun removeSavedShipment(
    trackingNumber: String,
    onResult: (Result<Unit>) -> Unit = {},
  ) {
    viewModelScope.launch {
      val result = repository.removeSavedShipment(currentUserId, trackingNumber)
      onResult(result)
    }
  }

  fun upsertProfile(
    displayName: String,
    email: String,
    phone: String,
    address: String,
    onResult: (Result<Unit>) -> Unit = {},
  ) {
    viewModelScope.launch {
      val result =
        repository.upsertUserProfile(
          userId = currentUserId,
          displayName = displayName,
          email = email,
          phone = phone,
          address = address,
        )
      onResult(result)
    }
  }

  fun recordTrackingHistory(trackingNumber: String) {
    viewModelScope.launch {
      repository.recordTrackingHistory(currentUserId, trackingNumber)
    }
  }

  private companion object {
    const val TAG = "FirebaseSyncVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
