package com.example.data

import com.example.config.TedoolsConfig
import com.example.model.NewShipmentInput
import com.example.model.RiderInfo
import com.example.model.SavedShipmentRef
import com.example.model.Shipment
import com.example.model.SignUpResult
import com.example.model.TrackResult
import com.example.model.TrackingEvent
import com.example.model.UserSession
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class SupabaseClient(
  private val localStore: LocalStore,
) {
  private val client =
    OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .writeTimeout(25, TimeUnit.SECONDS)
      .build()

  private val jsonMedia = "application/json; charset=utf-8".toMediaType()

  private suspend fun execute(
    url: String,
    method: String = "GET",
    body: String? = null,
    useUserToken: Boolean = true,
    extraHeaders: Map<String, String> = emptyMap(),
    allowRetryRefresh: Boolean = true,
  ): Pair<Int, String> =
    withContext(Dispatchers.IO) {
      val session = if (useUserToken) localStore.getSession() else null
      val bearer = session?.accessToken?.takeIf { it.isNotBlank() } ?: TedoolsConfig.SUPABASE_ANON_KEY

      val reqBuilder =
        Request.Builder()
          .url(url)
          .header("apikey", TedoolsConfig.SUPABASE_ANON_KEY)
          .header("Authorization", "Bearer $bearer")
          .header("Accept", "application/json")

      extraHeaders.forEach { (k, v) -> reqBuilder.header(k, v) }

      val reqBody = body?.toRequestBody(jsonMedia)
      when (method.uppercase()) {
        "GET" -> reqBuilder.get()
        "POST" -> reqBuilder.post(reqBody ?: "{}".toRequestBody(jsonMedia))
        "PATCH" -> reqBuilder.patch(reqBody ?: "{}".toRequestBody(jsonMedia))
        "DELETE" -> reqBuilder.delete(reqBody)
      }

      val response = client.newCall(reqBuilder.build()).execute()
      val code = response.code
      val respBody = response.body?.string().orEmpty()
      response.close()

      if (code == 401 && allowRetryRefresh && session != null && session.refreshToken.isNotBlank()) {
        val refreshed = refreshTokenInternal(session)
        if (refreshed != null) {
          return@withContext execute(
            url = url,
            method = method,
            body = body,
            useUserToken = useUserToken,
            extraHeaders = extraHeaders,
            allowRetryRefresh = false,
          )
        }
      }
      code to respBody
    }

  private fun parseError(body: String, fallback: String): String {
    if (body.isBlank()) return fallback
    return try {
      val o = JSONObject(body)
      o.optString("msg").takeIf { it.isNotBlank() }
        ?: o.optString("error_description").takeIf { it.isNotBlank() }
        ?: o.optString("message").takeIf { it.isNotBlank() }
        ?: o.optString("error").takeIf { it.isNotBlank() }
        ?: fallback
    } catch (_: Exception) {
      fallback
    }
  }

  private suspend fun refreshTokenInternal(session: UserSession): UserSession? {
    return try {
      val payload = JSONObject().put("refresh_token", session.refreshToken).toString()
      val (code, body) =
        execute(
          url = "${TedoolsConfig.SUPABASE_URL}/auth/v1/token?grant_type=refresh_token",
          method = "POST",
          body = payload,
          useUserToken = false,
          allowRetryRefresh = false,
        )
      if (code !in 200..299) {
        localStore.saveSession(null)
        return null
      }
      val o = JSONObject(body)
      val accessToken = o.optString("access_token")
      val refreshToken = o.optString("refresh_token", session.refreshToken)
      if (accessToken.isBlank()) return null
      val updated = session.copy(accessToken = accessToken, refreshToken = refreshToken)
      localStore.saveSession(updated)
      updated
    } catch (_: Exception) {
      null
    }
  }

  suspend fun signUp(
    email: String,
    password: String,
    name: String,
    phone: String,
  ): SignUpResult {
    val payload =
      JSONObject().apply {
        put("email", email)
        put("password", password)
        put(
          "data",
          JSONObject().apply {
            put("full_name", name)
            put("phone", phone)
          },
        )
      }
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/auth/v1/signup",
        method = "POST",
        body = payload.toString(),
        useUserToken = false,
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not create account."))
    }
    val o = JSONObject(body)
    val accessToken = o.optString("access_token")
    if (accessToken.isBlank()) {
      return SignUpResult.NeedsEmailConfirmation
    }
    val refreshToken = o.optString("refresh_token")
    val userObj = o.optJSONObject("user") ?: JSONObject()
    val userId = userObj.optString("id")
    val profile = fetchProfile(userId, accessToken)
    val session =
      UserSession(
        id = userId,
        email = userObj.optString("email", email),
        name = profile?.optString("full_name").orEmpty().ifBlank { name },
        phone = profile?.optString("phone").orEmpty().ifBlank { phone },
        address = profile?.optString("address").orEmpty(),
        role = profile?.optString("role").orEmpty().ifBlank { "customer" },
        accessToken = accessToken,
        refreshToken = refreshToken,
      )
    localStore.saveSession(session)
    return SignUpResult.LoggedIn(session)
  }

  suspend fun signIn(email: String, password: String): UserSession {
    val payload =
      JSONObject().apply {
        put("email", email)
        put("password", password)
      }
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/auth/v1/token?grant_type=password",
        method = "POST",
        body = payload.toString(),
        useUserToken = false,
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Wrong email or password."))
    }
    val o = JSONObject(body)
    val accessToken = o.optString("access_token")
    val refreshToken = o.optString("refresh_token")
    val userObj = o.optJSONObject("user") ?: JSONObject()
    val userId = userObj.optString("id")
    val profile = fetchProfile(userId, accessToken)
    val meta = userObj.optJSONObject("user_metadata")
    val session =
      UserSession(
        id = userId,
        email = userObj.optString("email", email),
        name = profile?.optString("full_name").orEmpty().ifBlank { meta?.optString("full_name").orEmpty() },
        phone = profile?.optString("phone").orEmpty().ifBlank { meta?.optString("phone").orEmpty() },
        address = profile?.optString("address").orEmpty(),
        role = profile?.optString("role").orEmpty().ifBlank { "customer" },
        accessToken = accessToken,
        refreshToken = refreshToken,
      )
    localStore.saveSession(session)
    return session
  }

  suspend fun signOut() {
    val session = localStore.getSession()
    if (session != null) {
      try {
        execute(
          url = "${TedoolsConfig.SUPABASE_URL}/auth/v1/logout",
          method = "POST",
          body = "{}",
          useUserToken = true,
          allowRetryRefresh = false,
        )
      } catch (_: Exception) {
        // Always clear local session even if logout network call fails
      }
    }
    localStore.saveSession(null)
  }

  private suspend fun fetchProfile(userId: String, tokenOverride: String? = null): JSONObject? {
    if (userId.isBlank()) return null
    val url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/profiles?id=eq.${enc(userId)}&select=*"
    val (code, body) =
      if (tokenOverride != null) {
        execute(
          url = url,
          method = "GET",
          useUserToken = false,
          extraHeaders = mapOf("Authorization" to "Bearer $tokenOverride"),
        )
      } else {
        execute(url = url, method = "GET")
      }
    if (code !in 200..299 || body.isBlank()) return null
    return try {
      val arr = JSONArray(body)
      if (arr.length() > 0) arr.getJSONObject(0) else null
    } catch (_: Exception) {
      null
    }
  }

  suspend fun refreshProfile(session: UserSession): UserSession {
    val profile = fetchProfile(session.id) ?: return session
    val updated =
      session.copy(
        name = profile.optString("full_name", session.name),
        phone = profile.optString("phone", session.phone),
        address = profile.optString("address", session.address),
        role = profile.optString("role", session.role).ifBlank { session.role },
      )
    localStore.saveSession(updated)
    return updated
  }

  suspend fun updateProfile(name: String, phone: String, address: String): UserSession {
    val session = localStore.getSession() ?: throw IllegalStateException("Please log in first.")
    val payload =
      JSONObject().apply {
        put("full_name", name)
        put("phone", phone)
        put("address", address)
      }
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/profiles?id=eq.${enc(session.id)}",
        method = "PATCH",
        body = payload.toString(),
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not save profile."))
    }
    val updated = session.copy(name = name, phone = phone, address = address)
    localStore.saveSession(updated)
    return updated
  }

  suspend fun trackTedools(normalizedNumber: String): TrackResult? {
    val payload = JSONObject().put("p_tracking", normalizedNumber).toString()
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/rpc/track_shipment",
        method = "POST",
        body = payload,
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not look up shipment."))
    }
    val trimmed = body.trim()
    if (trimmed.isEmpty() || trimmed == "null") return null
    val o = JSONObject(trimmed)
    val shipObj = o.optJSONObject("shipment") ?: return null
    val shipment = mapShipment(shipObj)
    val eventsArr = o.optJSONArray("events") ?: JSONArray()
    val events = mapEvents(eventsArr).sortedBy { it.at }
    return TrackResult(source = "tedools", shipment = shipment, events = events)
  }

  suspend fun trackCarrier(number: String): TrackResult? {
    if (number.startsWith("TDL-", ignoreCase = true)) return null
    return try {
      val payload =
        JSONObject().apply {
          put("provider", TedoolsConfig.CARRIER_PROVIDER)
          put("trackingNumber", number)
        }
      val (code, body) =
        execute(
          url = TedoolsConfig.CARRIER_PROXY_URL,
          method = "POST",
          body = payload.toString(),
          useUserToken = false,
        )
      if (code !in 200..299 || body.isBlank()) return null
      val o = JSONObject(body)
      val shipObj = o.optJSONObject("shipment") ?: return null
      val shipment = mapCarrierShipment(shipObj)
      val eventsArr = o.optJSONArray("events") ?: JSONArray()
      val events = mapEvents(eventsArr).sortedBy { it.at }
      TrackResult(source = "carrier", shipment = shipment, events = events)
    } catch (_: Exception) {
      null
    }
  }

  suspend fun verifyPayment(reference: String, trackingNumber: String): Boolean {
    val payload =
      JSONObject().apply {
        put("reference", reference)
        put("tracking_number", trackingNumber)
      }
    val (code, body) =
      execute(
        url = TedoolsConfig.VERIFY_PAYMENT_URL,
        method = "POST",
        body = payload.toString(),
        useUserToken = false,
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not verify payment."))
    }
    val o = JSONObject(body)
    if (!o.optBoolean("ok", false)) {
      throw IllegalStateException(
        o.optString("error").ifBlank { "We could not confirm the payment. Please contact support." }
      )
    }
    return true
  }

  suspend fun getSavedRefs(userId: String): List<SavedShipmentRef> {
    val (code, body) =
      execute(
        url =
          "${TedoolsConfig.SUPABASE_URL}/rest/v1/saved_shipments?user_id=eq.${enc(userId)}&select=tracking_number,notify&order=created_at.desc",
        method = "GET",
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not load saved shipments."))
    }
    val arr = JSONArray(body)
    return buildList {
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        add(
          SavedShipmentRef(
            trackingNumber = o.optString("tracking_number"),
            notify = o.optBoolean("notify", true),
          )
        )
      }
    }
  }

  suspend fun upsertSavedRefs(userId: String, refs: List<SavedShipmentRef>) {
    if (refs.isEmpty()) return
    val arr = JSONArray()
    refs.forEach { ref ->
      arr.put(
        JSONObject().apply {
          put("user_id", userId)
          put("tracking_number", ref.trackingNumber)
          put("notify", ref.notify)
        }
      )
    }
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/saved_shipments?on_conflict=user_id,tracking_number",
        method = "POST",
        body = arr.toString(),
        extraHeaders = mapOf("Prefer" to "resolution=ignore-duplicates"),
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not save shipment."))
    }
  }

  suspend fun removeSavedRef(userId: String, trackingNumber: String) {
    val (code, body) =
      execute(
        url =
          "${TedoolsConfig.SUPABASE_URL}/rest/v1/saved_shipments?user_id=eq.${enc(userId)}&tracking_number=eq.${enc(trackingNumber)}",
        method = "DELETE",
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not remove shipment."))
    }
  }

  suspend fun setSavedNotify(userId: String, trackingNumber: String, notify: Boolean) {
    val payload = JSONObject().put("notify", notify).toString()
    val (code, body) =
      execute(
        url =
          "${TedoolsConfig.SUPABASE_URL}/rest/v1/saved_shipments?user_id=eq.${enc(userId)}&tracking_number=eq.${enc(trackingNumber)}",
        method = "PATCH",
        body = payload,
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not update alert preference."))
    }
  }

  suspend fun listShipments(): List<Shipment> {
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/shipments?select=*&order=created_at.desc",
        method = "GET",
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not load shipments."))
    }
    val arr = JSONArray(body)
    return buildList {
      for (i in 0 until arr.length()) {
        add(mapShipment(arr.getJSONObject(i)))
      }
    }
  }

  suspend fun getShipmentDetail(id: String): TrackResult? {
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/shipments?id=eq.${enc(id)}&select=*",
        method = "GET",
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not load shipment."))
    }
    val arr = JSONArray(body)
    if (arr.length() == 0) return null
    val shipment = mapShipment(arr.getJSONObject(0))
    val (_, evBody) =
      execute(
        url =
          "${TedoolsConfig.SUPABASE_URL}/rest/v1/shipment_events?shipment_id=eq.${enc(id)}&select=*&order=created_at.asc",
        method = "GET",
      )
    val events =
      try {
        mapEvents(JSONArray(evBody))
      } catch (_: Exception) {
        emptyList()
      }
    return TrackResult(source = "tedools", shipment = shipment, events = events)
  }

  suspend fun listRiders(): List<RiderInfo> {
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/profiles?role=eq.rider&select=id,full_name",
        method = "GET",
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not load riders."))
    }
    val arr = JSONArray(body)
    return buildList {
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        add(
          RiderInfo(
            id = o.optString("id"),
            name = o.optString("full_name").ifBlank { "Rider" },
          )
        )
      }
    }
  }

  suspend fun createShipment(input: NewShipmentInput): Shipment {
    val payload =
      JSONObject().apply {
        put("sender_name", input.senderName)
        put("sender_phone", input.senderPhone)
        put("receiver_name", input.receiverName)
        put("receiver_phone", input.receiverPhone)
        put("origin", input.origin)
        put("destination", input.destination)
        put("item_description", input.itemDescription)
        put("weight_kg", input.weightKg)
        put("fee_ngn", input.feeNgn)
        put("delivery_type", input.deliveryType)
        put(
          "carrier_name",
          if (input.deliveryType == "carrier" && input.carrierName.isNotBlank()) input.carrierName
          else JSONObject.NULL,
        )
        put(
          "carrier_tracking_number",
          if (input.deliveryType == "carrier" && input.carrierTrackingNumber.isNotBlank())
            input.carrierTrackingNumber
          else JSONObject.NULL,
        )
        put("rider_id", input.riderId?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
      }
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/shipments",
        method = "POST",
        body = payload.toString(),
        extraHeaders = mapOf("Prefer" to "return=representation"),
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not create shipment."))
    }
    val arr = JSONArray(body)
    return mapShipment(arr.getJSONObject(0))
  }

  suspend fun updateStatus(id: String, status: String, location: String, note: String) {
    val payload =
      JSONObject().apply {
        put("p_id", id)
        put("p_status", status)
        put("p_location", location)
        put("p_note", note)
      }
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/rpc/update_shipment_status",
        method = "POST",
        body = payload.toString(),
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not update status."))
    }
  }

  suspend fun assignRider(id: String, riderId: String?) {
    val payload =
      JSONObject().apply {
        put("rider_id", riderId?.takeIf { it.isNotBlank() } ?: JSONObject.NULL)
      }
    val (code, body) =
      execute(
        url = "${TedoolsConfig.SUPABASE_URL}/rest/v1/shipments?id=eq.${enc(id)}",
        method = "PATCH",
        body = payload.toString(),
      )
    if (code !in 200..299) {
      throw IllegalStateException(parseError(body, "Could not assign rider."))
    }
  }

  private fun mapShipment(r: JSONObject): Shipment =
    Shipment(
      id = r.optString("id"),
      trackingNumber = r.optString("tracking_number"),
      senderName = r.optString("sender_name"),
      senderPhone = r.optString("sender_phone"),
      receiverName = r.optString("receiver_name"),
      receiverPhone = r.optString("receiver_phone"),
      origin = r.optString("origin"),
      destination = r.optString("destination"),
      itemDescription = r.optString("item_description"),
      weightKg = r.optDouble("weight_kg", 0.0).let { if (it.isNaN()) 0.0 else it },
      feeNgn = r.optDouble("fee_ngn", 0.0).let { if (it.isNaN()) 0.0 else it },
      paid = r.optBoolean("paid", false),
      deliveryType = r.optString("delivery_type", "tedools"),
      carrierName = r.optString("carrier_name").takeIf { it != "null" }.orEmpty(),
      carrierTrackingNumber = r.optString("carrier_tracking_number").takeIf { it != "null" }.orEmpty(),
      status = r.optString("status", "received_china"),
      riderId = r.optString("rider_id").takeIf { it.isNotBlank() && it != "null" },
      createdAt = r.optString("created_at"),
      updatedAt = r.optString("updated_at"),
    )

  private fun mapCarrierShipment(r: JSONObject): Shipment =
    Shipment(
      id = r.optString("id"),
      trackingNumber = r.optString("trackingNumber"),
      senderName = r.optString("senderName"),
      senderPhone = r.optString("senderPhone"),
      receiverName = r.optString("receiverName"),
      receiverPhone = r.optString("receiverPhone"),
      origin = r.optString("origin"),
      destination = r.optString("destination"),
      itemDescription = r.optString("itemDescription"),
      weightKg = r.optDouble("weightKg", 0.0).let { if (it.isNaN()) 0.0 else it },
      feeNgn = r.optDouble("feeNgn", 0.0).let { if (it.isNaN()) 0.0 else it },
      paid = r.optBoolean("paid", false),
      deliveryType = "carrier",
      carrierName = r.optString("carrierName"),
      carrierTrackingNumber = r.optString("trackingNumber"),
      status = r.optString("status", "in_transit"),
      riderId = null,
      createdAt = r.optString("createdAt"),
      updatedAt = r.optString("updatedAt"),
    )

  private fun mapEvents(arr: JSONArray): List<TrackingEvent> =
    buildList {
      for (i in 0 until arr.length()) {
        val e = arr.getJSONObject(i)
        add(
          TrackingEvent(
            status = e.optString("status"),
            location = e.optString("location").takeIf { it != "null" }.orEmpty(),
            note = e.optString("note").takeIf { it != "null" }.orEmpty(),
            at = e.optString("at").ifBlank { e.optString("created_at") },
          )
        )
      }
    }

  private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")
}
