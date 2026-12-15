package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SavedShipmentRef
import com.example.model.UserSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "tedools_prefs")

class LocalStore(private val context: Context) {
  private object Keys {
    val SESSION_JSON = stringPreferencesKey("session_json")
    val SAVED_LOCAL = stringPreferencesKey("saved_local")
    val RECENT_NUMS = stringPreferencesKey("recent_nums")
    val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
  }

  suspend fun isOnboardingDone(): Boolean =
    context.dataStore.data.map { it[Keys.ONBOARDING_DONE] ?: false }.first()

  suspend fun setOnboardingDone(done: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.ONBOARDING_DONE] = done }
  }

  suspend fun getSession(): UserSession? {
    val raw = context.dataStore.data.map { it[Keys.SESSION_JSON] }.first() ?: return null
    return try {
      val o = JSONObject(raw)
      UserSession(
        id = o.optString("id"),
        email = o.optString("email"),
        name = o.optString("name"),
        phone = o.optString("phone"),
        address = o.optString("address"),
        role = o.optString("role", "customer"),
        accessToken = o.optString("accessToken"),
        refreshToken = o.optString("refreshToken"),
      ).takeIf { it.id.isNotBlank() && it.accessToken.isNotBlank() }
    } catch (_: Exception) {
      null
    }
  }

  suspend fun saveSession(session: UserSession?) {
    context.dataStore.edit { prefs ->
      if (session == null) {
        prefs.remove(Keys.SESSION_JSON)
      } else {
        val o =
          JSONObject().apply {
            put("id", session.id)
            put("email", session.email)
            put("name", session.name)
            put("phone", session.phone)
            put("address", session.address)
            put("role", session.role)
            put("accessToken", session.accessToken)
            put("refreshToken", session.refreshToken)
          }
        prefs[Keys.SESSION_JSON] = o.toString()
      }
    }
  }

  suspend fun getLocalSaved(): List<SavedShipmentRef> {
    val raw = context.dataStore.data.map { it[Keys.SAVED_LOCAL] }.first() ?: return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          add(
            SavedShipmentRef(
              trackingNumber = o.optString("trackingNumber"),
              notify = o.optBoolean("notify", true),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  suspend fun saveLocalSaved(items: List<SavedShipmentRef>) {
    context.dataStore.edit { prefs ->
      val arr = JSONArray()
      items.forEach { item ->
        arr.put(
          JSONObject().apply {
            put("trackingNumber", item.trackingNumber)
            put("notify", item.notify)
          }
        )
      }
      prefs[Keys.SAVED_LOCAL] = arr.toString()
    }
  }

  suspend fun getRecentNumbers(): List<String> {
    val raw = context.dataStore.data.map { it[Keys.RECENT_NUMS] }.first() ?: return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val v = arr.optString(i)
          if (v.isNotBlank()) add(v)
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  suspend fun addRecentNumber(number: String) {
    val current = getRecentNumbers().filter { it != number }
    val updated = (listOf(number) + current).take(8)
    context.dataStore.edit { prefs ->
      val arr = JSONArray()
      updated.forEach { arr.put(it) }
      prefs[Keys.RECENT_NUMS] = arr.toString()
    }
  }

  suspend fun mergeRecentNumbers(numbers: List<String>): List<String> {
    if (numbers.isEmpty()) return getRecentNumbers()
    val current = getRecentNumbers()
    val merged = (current + numbers).distinct().take(8)
    if (merged != current) {
      context.dataStore.edit { prefs ->
        val arr = JSONArray()
        merged.forEach { arr.put(it) }
        prefs[Keys.RECENT_NUMS] = arr.toString()
      }
    }
    return merged
  }
}
