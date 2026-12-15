package com.example.data

import com.example.config.TedoolsConfig
import com.example.model.AdminStats
import com.example.model.AlertItem
import com.example.model.NewShipmentInput
import com.example.model.RiderInfo
import com.example.model.SavedShipmentItem
import com.example.model.SavedShipmentRef
import com.example.model.Shipment
import com.example.model.SignUpResult
import com.example.model.TrackResult
import com.example.model.UserSession
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class TedoolsRepository(
  private val localStore: LocalStore,
  private val remote: SupabaseClient,
) {
  suspend fun getSession(): UserSession? = localStore.getSession()

  suspend fun refreshSessionProfile(): UserSession? {
    val current = localStore.getSession() ?: return null
    return try {
      remote.refreshProfile(current)
    } catch (_: Exception) {
      current
    }
  }

  suspend fun signUp(
    email: String,
    password: String,
    name: String,
    phone: String,
  ): SignUpResult {
    val result = remote.signUp(email, password, name, phone)
    if (result is SignUpResult.LoggedIn) {
      migrateLocalSaved(result.session.id)
    }
    return result
  }

  suspend fun signIn(email: String, password: String): UserSession {
    val session = remote.signIn(email, password)
    migrateLocalSaved(session.id)
    return session
  }

  suspend fun signOut() {
    remote.signOut()
  }

  suspend fun updateProfile(name: String, phone: String, address: String): UserSession =
    remote.updateProfile(name, phone, address)

  suspend fun getRecentNumbers(): List<String> = localStore.getRecentNumbers()

  suspend fun addRecentNumber(number: String) = localStore.addRecentNumber(number)

  suspend fun track(rawNumber: String): TrackResult? {
    val normalized = TedoolsConfig.normalizeTrackingNumber(rawNumber)
    if (normalized.isBlank()) return null
    val own = remote.trackTedools(normalized)
    if (own != null) {
      if (
        own.shipment.deliveryType == "carrier" && own.shipment.carrierTrackingNumber.isNotBlank()
      ) {
        val carrier = remote.trackCarrier(own.shipment.carrierTrackingNumber)
        if (carrier != null && carrier.events.isNotEmpty()) {
          return TrackResult(
            source = "carrier",
            shipment = own.shipment.copy(status = carrier.shipment.status),
            events = carrier.events,
          )
        }
      }
      return own
    }
    return remote.trackCarrier(normalized)
  }

  suspend fun verifyPayment(reference: String, trackingNumber: String): Boolean =
    remote.verifyPayment(reference, trackingNumber)

  private suspend fun migrateLocalSaved(userId: String) {
    val local = localStore.getLocalSaved()
    if (local.isEmpty()) return
    try {
      remote.upsertSavedRefs(userId, local)
      localStore.saveLocalSaved(emptyList())
    } catch (_: Exception) {
      // Keep local list if migration fails transiently
    }
  }

  suspend fun getSavedRefs(): List<SavedShipmentRef> {
    val session = localStore.getSession()
    return if (session != null) {
      remote.getSavedRefs(session.id)
    } else {
      localStore.getLocalSaved()
    }
  }

  suspend fun getSavedNumbers(): List<String> = getSavedRefs().map { it.trackingNumber }

  suspend fun saveTracking(rawNumber: String) {
    val n = TedoolsConfig.normalizeTrackingNumber(rawNumber)
    val session = localStore.getSession()
    if (session != null) {
      remote.upsertSavedRefs(session.id, listOf(SavedShipmentRef(n, true)))
    } else {
      val current = localStore.getLocalSaved()
      if (current.none { it.trackingNumber == n }) {
        localStore.saveLocalSaved(listOf(SavedShipmentRef(n, true)) + current)
      }
    }
  }

  suspend fun removeSaved(rawNumber: String) {
    val n = TedoolsConfig.normalizeTrackingNumber(rawNumber)
    val session = localStore.getSession()
    if (session != null) {
      remote.removeSavedRef(session.id, n)
    } else {
      val filtered = localStore.getLocalSaved().filter { it.trackingNumber != n }
      localStore.saveLocalSaved(filtered)
    }
  }

  suspend fun setNotify(rawNumber: String, notify: Boolean) {
    val n = TedoolsConfig.normalizeTrackingNumber(rawNumber)
    val session = localStore.getSession()
    if (session != null) {
      remote.setSavedNotify(session.id, n, notify)
    } else {
      val updated =
        localStore.getLocalSaved().map {
          if (it.trackingNumber == n) it.copy(notify = notify) else it
        }
      localStore.saveLocalSaved(updated)
    }
  }

  suspend fun getSavedShipments(): List<SavedShipmentItem> = coroutineScope {
    val refs = getSavedRefs()
    refs
      .map { ref ->
        async {
          val found =
            try {
              track(ref.trackingNumber)
            } catch (_: Exception) {
              null
            }
          SavedShipmentItem(
            trackingNumber = ref.trackingNumber,
            notify = ref.notify,
            source = found?.source ?: "unknown",
            shipment = found?.shipment ?: Shipment(trackingNumber = ref.trackingNumber),
            events = found?.events ?: emptyList(),
          )
        }
      }
      .awaitAll()
  }

  fun computeAlerts(saved: List<SavedShipmentItem>, limit: Int = 30): List<AlertItem> =
    saved
      .filter { it.notify }
      .flatMap { item ->
        item.events.map { ev ->
          AlertItem(
            trackingNumber = item.trackingNumber,
            destination = item.shipment.destination,
            status = ev.status,
            location = ev.location,
            note = ev.note,
            at = ev.at,
          )
        }
      }
      .sortedByDescending { it.at }
      .take(limit)

  suspend fun listShipments(query: String = "", statusFilter: String = "all"): List<Shipment> {
    val all = remote.listShipments()
    val q = query.trim().lowercase()
    return all
      .filter { statusFilter == "all" || TedoolsConfig.statusGroup(it.status) == statusFilter }
      .filter {
        q.isBlank() ||
          listOf(
              it.trackingNumber,
              it.senderName,
              it.receiverName,
              it.origin,
              it.destination,
              it.itemDescription,
            )
            .joinToString(" ")
            .lowercase()
            .contains(q)
      }
  }

  fun computeStats(shipments: List<Shipment>): AdminStats {
    val count = { g: String -> shipments.count { TedoolsConfig.statusGroup(it.status) == g } }
    return AdminStats(
      total = shipments.size,
      inTransit = count("in_transit"),
      delivered = count("delivered"),
      delayed = count("delayed"),
      pending = count("pending"),
    )
  }

  suspend fun getShipmentDetail(id: String): TrackResult? = remote.getShipmentDetail(id)

  suspend fun listRiders(): List<RiderInfo> = remote.listRiders()

  suspend fun createShipment(input: NewShipmentInput): Shipment = remote.createShipment(input)

  suspend fun updateStatus(id: String, status: String, location: String, note: String) =
    remote.updateStatus(id, status, location, note)

  suspend fun assignRider(id: String, riderId: String?) = remote.assignRider(id, riderId)
}
