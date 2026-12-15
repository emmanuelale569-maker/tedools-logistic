package com.example.config

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class StepDef(val key: String, val label: String)

enum class BadgeTone { Blue, Green, Orange, Red }

data class StatusBadgeInfo(val tone: BadgeTone, val text: String)

object TedoolsConfig {
  const val APP_NAME = "Tedools Global Logistics"
  const val SUPABASE_URL = "https://mbdyyqkssogkktjukzzq.supabase.co"
  const val SUPABASE_ANON_KEY = "sb_publishable_Uh1fZ-4IyLR8qti1KDDwZw_VIeIOesu"
  const val PAYSTACK_PUBLIC_KEY = "pk_live_10b51d8f7b803aaaf8ba3c9cfa7ac654810e683d"
  const val WHATSAPP_NUMBER = "2347042180376"
  const val CARRIER_PROVIDER = "17track"
  const val CARRIER_PROXY_URL = "https://mbdyyqkssogkktjukzzq.supabase.co/functions/v1/carrier-track"
  const val VERIFY_PAYMENT_URL = "https://mbdyyqkssogkktjukzzq.supabase.co/functions/v1/verify-payment"

  val STEPS =
    listOf(
      StepDef("received_china", "Received at China warehouse"),
      StepDef("shipped", "Shipped from China"),
      StepDef("in_transit", "In transit to Nigeria"),
      StepDef("arrived_ng", "Arrived in Nigeria"),
      StepDef("clearance", "Customs clearance"),
      StepDef("ready", "Ready for pickup or delivery"),
      StepDef("delivered", "Delivered"),
    )

  val STATUS_LABELS: Map<String, String> =
    STEPS.associate { it.key to it.label } + ("delayed" to "Delayed")

  val CARRIERS = listOf("DHL", "FedEx", "UPS", "GIG", "AliExpress")

  val PLACE_NAMES =
    listOf(
      "Guangzhou",
      "Shenzhen",
      "Yiwu",
      "Hong Kong",
      "Lagos",
      "Abuja",
      "Port Harcourt",
      "Kano",
      "Ibadan",
      "Enugu",
      "Kaduna",
      "Benin City",
      "Onitsha",
      "Owerri",
      "Warri",
      "Aba",
      "Ilorin",
      "Jos",
      "Abeokuta",
      "Asaba",
    )

  private val PLACES: Map<String, Pair<Double, Double>> =
    mapOf(
      "lagos" to (6.5244 to 3.3792),
      "ikeja" to (6.6018 to 3.3515),
      "lekki" to (6.4698 to 3.5852),
      "apapa" to (6.4488 to 3.3590),
      "murtala" to (6.5774 to 3.3212),
      "abuja" to (9.0765 to 7.3986),
      "kaduna" to (10.5105 to 7.4165),
      "port harcourt" to (4.8156 to 7.0498),
      "kano" to (12.0022 to 8.592),
      "ibadan" to (7.3775 to 3.947),
      "enugu" to (6.4584 to 7.5464),
      "jos" to (9.8965 to 8.8583),
      "benin" to (6.335 to 5.6037),
      "osogbo" to (7.7827 to 4.5418),
      "lokoja" to (7.8023 to 6.7333),
      "makurdi" to (7.7337 to 8.5214),
      "ilorin" to (8.4966 to 4.5421),
      "onitsha" to (6.1498 to 6.7857),
      "owerri" to (5.4836 to 7.0333),
      "abeokuta" to (7.1475 to 3.3619),
      "warri" to (5.5167 to 5.75),
      "aba" to (5.1066 to 7.3667),
      "asaba" to (6.1982 to 6.7319),
      "uyo" to (5.0377 to 7.9128),
      "calabar" to (4.9757 to 8.3417),
      "akure" to (7.2571 to 5.2058),
      "sokoto" to (13.0059 to 5.2476),
      "maiduguri" to (11.8311 to 13.1510),
      "shenzhen" to (22.5431 to 114.0579),
      "guangzhou" to (23.1291 to 113.2644),
      "yiwu" to (29.3067 to 120.0750),
      "foshan" to (23.0215 to 113.1214),
      "dongguan" to (23.0207 to 113.7518),
      "shanghai" to (31.2304 to 121.4737),
      "ningbo" to (29.8683 to 121.5440),
      "xiamen" to (24.4798 to 118.0894),
      "qingdao" to (36.0671 to 120.3826),
      "beijing" to (39.9042 to 116.4074),
      "hangzhou" to (30.2741 to 120.1551),
      "hong kong" to (22.3193 to 114.1694),
      "dubai" to (25.2048 to 55.2708),
      "london" to (51.5072 to -0.1276),
      "memphis" to (35.1495 to -90.049),
      "cologne" to (50.9375 to 6.9603),
      "leipzig" to (51.3397 to 12.3731),
    )

  fun locate(text: String?): Pair<Double, Double>? {
    if (text.isNullOrBlank()) return null
    val lower = text.lowercase(Locale.ROOT)
    val cityMatch = PLACES.entries.firstOrNull { lower.contains(it.key) }?.value
    if (cityMatch != null) return cityMatch
    return when {
      lower.contains("china") || lower == "cn" || lower.contains(", cn") -> 23.1291 to 113.2644
      lower.contains("nigeria") || lower == "ng" || lower.contains(", ng") -> 6.5244 to 3.3792
      else -> null
    }
  }

  fun stepIndex(status: String): Int {
    val direct = STEPS.indexOfFirst { it.key == status }
    if (direct >= 0) return direct
    val lower = status.lowercase(Locale.ROOT)
    return when {
      "deliv" in lower -> STEPS.indexOfFirst { it.key == "delivered" }
      "ready" in lower || "pickup" in lower -> STEPS.indexOfFirst { it.key == "ready" }
      "custom" in lower || "clear" in lower -> STEPS.indexOfFirst { it.key == "clearance" }
      "arriv" in lower || "nigeria" in lower || "lagos" in lower -> STEPS.indexOfFirst { it.key == "arrived_ng" }
      "transit" in lower || "flight" in lower || "depart" in lower -> STEPS.indexOfFirst { it.key == "in_transit" }
      "ship" in lower || "dispatch" in lower -> STEPS.indexOfFirst { it.key == "shipped" }
      "receiv" in lower || "warehouse" in lower || "china" in lower -> STEPS.indexOfFirst { it.key == "received_china" }
      else -> -1
    }
  }

  fun statusLabel(status: String): String =
    STATUS_LABELS[status] ?: status.replace("_", " ").replaceFirstChar { it.uppercase(Locale.ROOT) }

  fun badgeFor(status: String): StatusBadgeInfo =
    when (status) {
      "delivered" -> StatusBadgeInfo(BadgeTone.Green, "Delivered")
      "delayed" -> StatusBadgeInfo(BadgeTone.Red, "Delayed")
      "received_china" -> StatusBadgeInfo(BadgeTone.Orange, "At China warehouse")
      "ready" -> StatusBadgeInfo(BadgeTone.Green, "Ready for pickup")
      "clearance" -> StatusBadgeInfo(BadgeTone.Orange, "Customs clearance")
      else -> StatusBadgeInfo(BadgeTone.Blue, "In transit")
    }

  fun statusGroup(status: String): String =
    when (status) {
      "delivered" -> "delivered"
      "delayed" -> "delayed"
      "received_china" -> "pending"
      else -> "in_transit"
    }

  fun normalizeTrackingNumber(raw: String): String {
    val clean = raw.trim().uppercase(Locale.ROOT).replace(Regex("\\s+"), "")
    val match = Regex("^TDL-?(\\d{1,8})$").matchEntire(clean)
    return if (match != null) {
      "TDL-" + match.groupValues[1].padStart(6, '0')
    } else {
      clean
    }
  }

  fun formatNaira(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "NG"))
    nf.maximumFractionDigits = 0
    return "₦${nf.format(amount)}"
  }

  fun formatElapsedSince(timestampMs: Long?, nowMs: Long = System.currentTimeMillis()): String {
    if (timestampMs == null) return ""
    val diffSec = ((nowMs - timestampMs).coerceAtLeast(0L)) / 1000L
    return when {
      diffSec < 5 -> "Updated just now"
      diffSec < 60 -> "Updated ${diffSec}s ago"
      else -> "Updated ${diffSec / 60}m ago"
    }
  }

  fun formatIsoDate(iso: String): String {
    if (iso.isBlank()) return ""
    val patterns =
      listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd HH:mm:ss",
      )
    for (pattern in patterns) {
      try {
        val parser = SimpleDateFormat(pattern, Locale.US)
        if (pattern.endsWith("'Z'")) {
          parser.timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(iso)
        if (date != null) {
          val out = SimpleDateFormat("d MMM yyyy, h:mm a", Locale("en", "NG"))
          return out.format(date)
        }
      } catch (_: Exception) {
        // try next format
      }
    }
    return iso
  }
}
