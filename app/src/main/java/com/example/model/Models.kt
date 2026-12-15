package com.example.model

data class Shipment(
  val id: String = "",
  val trackingNumber: String,
  val senderName: String = "",
  val senderPhone: String = "",
  val receiverName: String = "",
  val receiverPhone: String = "",
  val origin: String = "",
  val destination: String = "",
  val itemDescription: String = "",
  val weightKg: Double = 0.0,
  val feeNgn: Double = 0.0,
  val paid: Boolean = false,
  val deliveryType: String = "tedools",
  val carrierName: String = "",
  val carrierTrackingNumber: String = "",
  val status: String = "received_china",
  val riderId: String? = null,
  val createdAt: String = "",
  val updatedAt: String = "",
)

data class TrackingEvent(
  val status: String,
  val location: String,
  val note: String,
  val at: String,
)

data class TrackResult(
  val source: String, // "tedools" | "carrier"
  val shipment: Shipment,
  val events: List<TrackingEvent>,
)

data class SavedShipmentRef(
  val trackingNumber: String,
  val notify: Boolean,
)

data class SavedShipmentItem(
  val trackingNumber: String,
  val notify: Boolean,
  val source: String,
  val shipment: Shipment,
  val events: List<TrackingEvent>,
)

data class AlertItem(
  val trackingNumber: String,
  val destination: String,
  val status: String,
  val location: String,
  val note: String,
  val at: String,
)

data class UserSession(
  val id: String,
  val email: String,
  val name: String,
  val phone: String,
  val address: String,
  val role: String,
  val accessToken: String,
  val refreshToken: String,
)

sealed interface SignUpResult {
  data class LoggedIn(val session: UserSession) : SignUpResult
  data object NeedsEmailConfirmation : SignUpResult
}

data class RiderInfo(
  val id: String,
  val name: String,
)

data class AdminStats(
  val total: Int = 0,
  val inTransit: Int = 0,
  val delivered: Int = 0,
  val delayed: Int = 0,
  val pending: Int = 0,
)

data class NewShipmentInput(
  val senderName: String,
  val senderPhone: String,
  val receiverName: String,
  val receiverPhone: String,
  val origin: String,
  val destination: String,
  val itemDescription: String,
  val weightKg: Double,
  val feeNgn: Double,
  val deliveryType: String,
  val carrierName: String,
  val carrierTrackingNumber: String,
  val riderId: String?,
)

data class CustomerPrefill(
  val name: String = "",
  val email: String = "",
  val phone: String = "",
  val address: String = "",
)

