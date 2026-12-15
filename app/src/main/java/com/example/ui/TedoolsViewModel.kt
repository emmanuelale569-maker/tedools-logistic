package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.TedoolsConfig
import com.example.data.LocalStore
import com.example.data.SupabaseClient
import com.example.data.TedoolsRepository
import com.example.model.AdminStats
import com.example.model.AlertItem
import com.example.model.NewShipmentInput
import com.example.model.RiderInfo
import com.example.model.SavedShipmentItem
import com.example.model.Shipment
import com.example.model.SignUpResult
import com.example.model.TrackResult
import com.example.model.UserSession
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PendingCounts(
  val packageUpdates: Int = 0,
  val pendingPayments: Int = 0,
  val readyForPickup: Int = 0,
)

sealed interface TrackUiState {
  data object Idle : TrackUiState
  data object Loading : TrackUiState
  data class Found(val result: TrackResult) : TrackUiState
  data class NotFound(val query: String) : TrackUiState
  data class Error(val message: String) : TrackUiState
}

sealed interface PaystackVerifyState {
  data object Idle : PaystackVerifyState
  data object Verifying : PaystackVerifyState
  data object Verified : PaystackVerifyState
  data class Error(val message: String) : PaystackVerifyState
}

data class StaffUiState(
  val isLoading: Boolean = false,
  val shipments: List<Shipment> = emptyList(),
  val stats: AdminStats = AdminStats(),
  val searchQuery: String = "",
  val statusFilter: String = "all",
  val error: String? = null,
)

sealed interface StaffDetailUiState {
  data object Idle : StaffDetailUiState
  data object Loading : StaffDetailUiState
  data class Loaded(val detail: TrackResult, val riders: List<RiderInfo>) : StaffDetailUiState
  data class Error(val message: String) : StaffDetailUiState
}

class TedoolsViewModel(application: Application) : AndroidViewModel(application) {
  private val localStore = LocalStore(application.applicationContext)
  private val remote = SupabaseClient(localStore)
  private val repo = TedoolsRepository(localStore, remote)

  private val _session = MutableStateFlow<UserSession?>(null)
  val session: StateFlow<UserSession?> = _session.asStateFlow()

  private val _recentNumbers = MutableStateFlow<List<String>>(emptyList())
  val recentNumbers: StateFlow<List<String>> = _recentNumbers.asStateFlow()

  private val _savedShipments = MutableStateFlow<List<SavedShipmentItem>>(emptyList())
  val savedShipments: StateFlow<List<SavedShipmentItem>> = _savedShipments.asStateFlow()

  private val _savedLoading = MutableStateFlow(false)
  val savedLoading: StateFlow<Boolean> = _savedLoading.asStateFlow()

  private val _savedNumbers = MutableStateFlow<Set<String>>(emptySet())
  val savedNumbers: StateFlow<Set<String>> = _savedNumbers.asStateFlow()

  private val _alerts = MutableStateFlow<List<AlertItem>>(emptyList())
  val alerts: StateFlow<List<AlertItem>> = _alerts.asStateFlow()

  private val _pendingCounts = MutableStateFlow(PendingCounts())
  val pendingCounts: StateFlow<PendingCounts> = _pendingCounts.asStateFlow()

  private val _trackState = MutableStateFlow<TrackUiState>(TrackUiState.Idle)
  val trackState: StateFlow<TrackUiState> = _trackState.asStateFlow()

  private val _payState = MutableStateFlow<TrackUiState>(TrackUiState.Idle)
  val payState: StateFlow<TrackUiState> = _payState.asStateFlow()

  private val _paystackVerifyState = MutableStateFlow<PaystackVerifyState>(PaystackVerifyState.Idle)
  val paystackVerifyState: StateFlow<PaystackVerifyState> = _paystackVerifyState.asStateFlow()

  private val _authBusy = MutableStateFlow(false)
  val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

  private val _staffState = MutableStateFlow(StaffUiState())
  val staffState: StateFlow<StaffUiState> = _staffState.asStateFlow()

  private val _staffDetailState = MutableStateFlow<StaffDetailUiState>(StaffDetailUiState.Idle)
  val staffDetailState: StateFlow<StaffDetailUiState> = _staffDetailState.asStateFlow()

  private val _createShipmentBusy = MutableStateFlow(false)
  val createShipmentBusy: StateFlow<Boolean> = _createShipmentBusy.asStateFlow()

  private val _staffRiders = MutableStateFlow<List<RiderInfo>>(emptyList())
  val staffRiders: StateFlow<List<RiderInfo>> = _staffRiders.asStateFlow()

  private val _onboardingDone = MutableStateFlow<Boolean?>(null)
  val onboardingDone: StateFlow<Boolean?> = _onboardingDone.asStateFlow()

  private val _isRefreshingTracking = MutableStateFlow(false)
  val isRefreshingTracking: StateFlow<Boolean> = _isRefreshingTracking.asStateFlow()

  private val _lastTrackingSyncMillis = MutableStateFlow<Long?>(null)
  val lastTrackingSyncMillis: StateFlow<Long?> = _lastTrackingSyncMillis.asStateFlow()

  private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

  init {
    viewModelScope.launch {
      _onboardingDone.value = localStore.isOnboardingDone()
      _session.value = repo.getSession()
      _recentNumbers.value = repo.getRecentNumbers()
      refreshSavedShipments()
      val refreshed = repo.refreshSessionProfile()
      if (refreshed != null) {
        _session.value = refreshed
      }
    }
  }

  fun completeOnboarding() {
    _onboardingDone.value = true
    viewModelScope.launch {
      localStore.setOnboardingDone(true)
    }
  }

  private fun emitToast(message: String) {
    _toastEvents.tryEmit(message)
  }

  fun refreshSavedShipments(silent: Boolean = false) {
    viewModelScope.launch {
      if (!silent) _savedLoading.value = true
      try {
        val list = repo.getSavedShipments()
        _savedShipments.value = list
        _savedNumbers.value = list.map { it.trackingNumber }.toSet()
        _alerts.value = repo.computeAlerts(list)
        _pendingCounts.value =
          PendingCounts(
            packageUpdates = list.count { it.shipment.status != "delivered" },
            pendingPayments = list.count { it.shipment.feeNgn > 0 && !it.shipment.paid },
            readyForPickup = list.count { it.shipment.status == "ready" },
          )
      } catch (e: Exception) {
        if (!silent) emitToast(e.message ?: "Could not load saved shipments.")
      } finally {
        if (!silent) _savedLoading.value = false
      }
    }
  }

  fun syncCloudRefs(cloudRefs: List<com.example.model.SavedShipmentRef>) {
    viewModelScope.launch {
      if (cloudRefs.isEmpty()) return@launch
      val currentLocal = localStore.getLocalSaved()
      val merged =
        (cloudRefs + currentLocal)
          .distinctBy { TedoolsConfig.normalizeTrackingNumber(it.trackingNumber) }
      if (merged != currentLocal) {
        localStore.saveLocalSaved(merged)
        refreshSavedShipments(silent = true)
      }
    }
  }

  fun mergeCloudRecentNumbers(numbers: List<String>) {
    if (numbers.isEmpty()) return
    viewModelScope.launch {
      _recentNumbers.value = localStore.mergeRecentNumbers(numbers)
    }
  }

  fun loadTracking(rawNumber: String, silent: Boolean = false) {
    viewModelScope.launch {
      val clean = rawNumber.trim()
      if (clean.isBlank()) return@launch
      val currentFound = (_trackState.value as? TrackUiState.Found)?.result
      val samePackage =
        currentFound != null &&
          TedoolsConfig.normalizeTrackingNumber(clean) ==
            TedoolsConfig.normalizeTrackingNumber(currentFound.shipment.trackingNumber)
      if (silent && samePackage) {
        _isRefreshingTracking.value = true
      } else {
        _trackState.value = TrackUiState.Loading
      }
      try {
        val found = repo.track(clean)
        if (found == null) {
          if (!silent || !samePackage) {
            _trackState.value = TrackUiState.NotFound(clean)
          }
        } else {
          repo.addRecentNumber(found.shipment.trackingNumber)
          _recentNumbers.value = repo.getRecentNumbers()
          _trackState.value = TrackUiState.Found(found)
          _lastTrackingSyncMillis.value = System.currentTimeMillis()
        }
      } catch (e: Exception) {
        if (!silent || !samePackage) {
          _trackState.value = TrackUiState.Error(e.message ?: "Could not look up package.")
        }
      } finally {
        _isRefreshingTracking.value = false
      }
    }
  }

  fun toggleSaved(trackingNumber: String) {
    viewModelScope.launch {
      val norm = TedoolsConfig.normalizeTrackingNumber(trackingNumber)
      val currentlySaved = _savedNumbers.value.contains(norm)
      try {
        if (currentlySaved) {
          repo.removeSaved(norm)
          emitToast("Removed from My Shipments")
        } else {
          repo.saveTracking(norm)
          emitToast("Saved to My Shipments")
        }
        refreshSavedShipments()
      } catch (e: Exception) {
        emitToast(e.message ?: "Could not update saved shipments.")
      }
    }
  }

  fun removeSaved(trackingNumber: String) {
    viewModelScope.launch {
      try {
        repo.removeSaved(trackingNumber)
        emitToast("Removed")
        refreshSavedShipments()
      } catch (e: Exception) {
        emitToast(e.message ?: "Could not remove shipment.")
      }
    }
  }

  fun setNotify(trackingNumber: String, enabled: Boolean) {
    viewModelScope.launch {
      try {
        repo.setNotify(trackingNumber, enabled)
        emitToast(if (enabled) "Alerts on" else "Alerts off")
        refreshSavedShipments()
      } catch (e: Exception) {
        emitToast(e.message ?: "Could not update notification preference.")
      }
    }
  }

  fun loadPayWaybill(rawNumber: String) {
    viewModelScope.launch {
      val clean = rawNumber.trim()
      if (clean.isBlank()) {
        _payState.value = TrackUiState.Idle
        return@launch
      }
      _paystackVerifyState.value = PaystackVerifyState.Idle
      _payState.value = TrackUiState.Loading
      try {
        val found = repo.track(clean)
        if (found == null) {
          _payState.value = TrackUiState.NotFound(clean)
        } else {
          _payState.value = TrackUiState.Found(found)
        }
      } catch (e: Exception) {
        _payState.value = TrackUiState.Error(e.message ?: "Could not load waybill.")
      }
    }
  }

  fun verifyPaystackPayment(reference: String, trackingNumber: String) {
    viewModelScope.launch {
      _paystackVerifyState.value = PaystackVerifyState.Verifying
      emitToast("Payment received. Confirming...")
      try {
        repo.verifyPayment(reference, trackingNumber)
        _paystackVerifyState.value = PaystackVerifyState.Verified
        emitToast("Payment confirmed. Thank you!")
        loadPayWaybill(trackingNumber)
        refreshSavedShipments()
      } catch (e: Exception) {
        val msg = e.message ?: "We could not confirm the payment. Please contact support."
        _paystackVerifyState.value = PaystackVerifyState.Error(msg)
        emitToast(msg)
      }
    }
  }

  fun resetPaystackState() {
    _paystackVerifyState.value = PaystackVerifyState.Idle
  }

  fun signIn(email: String, password: String, onSuccess: (UserSession) -> Unit = {}) {
    viewModelScope.launch {
      _authBusy.value = true
      try {
        val s = repo.signIn(email.trim(), password)
        _session.value = s
        emitToast("Welcome!")
        refreshSavedShipments()
        onSuccess(s)
      } catch (e: Exception) {
        emitToast(e.message ?: "Wrong email or password.")
      } finally {
        _authBusy.value = false
      }
    }
  }

  fun signUp(email: String, password: String, name: String, phone: String) {
    viewModelScope.launch {
      _authBusy.value = true
      try {
        when (val result = repo.signUp(email.trim(), password, name.trim(), phone.trim())) {
          is SignUpResult.LoggedIn -> {
            _session.value = result.session
            emitToast("Welcome!")
            refreshSavedShipments()
          }
          SignUpResult.NeedsEmailConfirmation -> {
            emitToast("Check your email to confirm your account, then log in.")
          }
        }
      } catch (e: Exception) {
        emitToast(e.message ?: "Could not create account.")
      } finally {
        _authBusy.value = false
      }
    }
  }

  fun updateProfile(name: String, phone: String, address: String) {
    viewModelScope.launch {
      _authBusy.value = true
      try {
        val updated = repo.updateProfile(name.trim(), phone.trim(), address.trim())
        _session.value = updated
        emitToast("Details saved")
      } catch (e: Exception) {
        emitToast(e.message ?: "Could not save profile.")
      } finally {
        _authBusy.value = false
      }
    }
  }

  fun signOut() {
    viewModelScope.launch {
      _authBusy.value = true
      try {
        repo.signOut()
        _session.value = null
        refreshSavedShipments()
        emitToast("Logged out")
      } finally {
        _authBusy.value = false
      }
    }
  }

  fun loadStaffDashboard(
    query: String = _staffState.value.searchQuery,
    statusFilter: String = _staffState.value.statusFilter,
  ) {
    viewModelScope.launch {
      _staffState.value =
        _staffState.value.copy(
          isLoading = true,
          searchQuery = query,
          statusFilter = statusFilter,
          error = null,
        )
      try {
        val all = repo.listShipments("", "all")
        val stats = repo.computeStats(all)
        val filtered = repo.listShipments(query, statusFilter)
        _staffState.value =
          _staffState.value.copy(
            isLoading = false,
            shipments = filtered,
            stats = stats,
            error = null,
          )
      } catch (e: Exception) {
        _staffState.value =
          _staffState.value.copy(
            isLoading = false,
            error = e.message ?: "Could not load shipments.",
          )
      }
    }
  }

  fun updateStaffFilter(query: String, statusFilter: String) {
    loadStaffDashboard(query, statusFilter)
  }

  fun loadStaffShipmentDetail(id: String) {
    viewModelScope.launch {
      _staffDetailState.value = StaffDetailUiState.Loading
      try {
        val detail = repo.getShipmentDetail(id)
        if (detail == null) {
          _staffDetailState.value =
            StaffDetailUiState.Error("Shipment not found or not assigned to you.")
        } else {
          val riders =
            if (_session.value?.role == "admin") {
              try {
                repo.listRiders()
              } catch (_: Exception) {
                emptyList()
              }
            } else {
              emptyList()
            }
          _staffDetailState.value = StaffDetailUiState.Loaded(detail, riders)
        }
      } catch (e: Exception) {
        _staffDetailState.value =
          StaffDetailUiState.Error(e.message ?: "Could not load shipment.")
      }
    }
  }

  fun updateShipmentStatus(id: String, status: String, location: String, note: String) {
    viewModelScope.launch {
      if (location.isBlank()) {
        emitToast("Enter the current location")
        return@launch
      }
      try {
        repo.updateStatus(id, status, location.trim(), note.trim())
        emitToast("Status updated")
        loadStaffShipmentDetail(id)
        loadStaffDashboard()
      } catch (e: Exception) {
        emitToast(e.message ?: "Could not update status.")
      }
    }
  }

  fun assignRider(shipmentId: String, riderId: String?) {
    viewModelScope.launch {
      try {
        repo.assignRider(shipmentId, riderId)
        emitToast("Rider updated")
        loadStaffShipmentDetail(shipmentId)
        loadStaffDashboard()
      } catch (e: Exception) {
        emitToast(e.message ?: "Could not assign rider.")
      }
    }
  }

  fun loadRidersForCreate() {
    viewModelScope.launch {
      try {
        _staffRiders.value = repo.listRiders()
      } catch (_: Exception) {
        _staffRiders.value = emptyList()
      }
    }
  }

  fun createShipment(input: NewShipmentInput, onCreated: (Shipment) -> Unit) {
    viewModelScope.launch {
      _createShipmentBusy.value = true
      try {
        val created = repo.createShipment(input)
        emitToast("Created ${created.trackingNumber}")
        loadStaffDashboard()
        onCreated(created)
      } catch (e: Exception) {
        emitToast(e.message ?: "Could not create shipment.")
      } finally {
        _createShipmentBusy.value = false
      }
    }
  }
}
