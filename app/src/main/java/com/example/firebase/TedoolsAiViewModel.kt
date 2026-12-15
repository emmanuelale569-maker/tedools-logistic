package com.example.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.config.TedoolsConfig
import com.example.model.TrackResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "TedoolsAiVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

sealed interface AiUiState {
  data object Idle : AiUiState
  data object Loading : AiUiState
  data class Streaming(val text: String) : AiUiState
  data class Success(val text: String) : AiUiState
  data class Error(val message: String) : AiUiState
}

data class AiChatMessage(
  val id: Long,
  val isUser: Boolean,
  val text: String,
)

class TedoolsAiViewModel : ViewModel() {

  private val systemPrompt: Content by lazy {
    content {
      text(
        """
        You are the helpful, concise customer shipping advisor for Tedools Global Logistics.
        Tedools handles China-to-Nigeria logistics (Guangzhou/Shenzhen warehouses to Lagos, Abuja, Port Harcourt, Kano, and nationwide Nigeria), consolidation services, direct supplier shipping, customs clearance, waybill payments, and local pickups.
        Keep answers practical, clear, accurate, and easy to skim (short paragraphs or brief bullets).
        Never invent exact Naira pricing quotes, live tracking numbers, or guaranteed delivery dates—explain what affects transit time/pricing and invite the customer to confirm bespoke quotes on WhatsApp (+2347042180376) when needed.
        Prohibited or restricted items include weapons/ammunition, flammable/explosive materials, illegal drugs, counterfeit branded goods, and unapproved loose batteries/liquids.
        """.trimIndent()
      )
    }
  }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction = systemPrompt,
    )

  private val primaryModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private val _insightState = MutableStateFlow<AiUiState>(AiUiState.Idle)
  val insightState: StateFlow<AiUiState> = _insightState.asStateFlow()

  private val _insightTrackingNumber = MutableStateFlow<String?>(null)
  val insightTrackingNumber: StateFlow<String?> = _insightTrackingNumber.asStateFlow()

  private val _chatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
  val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

  private val _chatState = MutableStateFlow<AiUiState>(AiUiState.Idle)
  val chatState: StateFlow<AiUiState> = _chatState.asStateFlow()

  private val chatHistory = mutableListOf<Content>()
  private var messageSeq = 0L

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  fun clearInsightForNumber(trackingNumber: String?) {
    if (_insightTrackingNumber.value != trackingNumber) {
      _insightTrackingNumber.value = trackingNumber
      _insightState.value = AiUiState.Idle
    }
  }

  fun analyzeShipment(result: TrackResult) {
    val s = result.shipment
    val recentEvents =
      result.events.takeLast(5).joinToString("\n") { ev ->
        "- ${TedoolsConfig.statusLabel(ev.status)} at ${ev.location.ifBlank { "unknown" }} (${TedoolsConfig.formatIsoDate(ev.at)}) ${ev.note}".trim()
      }
    val feeStatus =
      if (s.feeNgn > 0) "${TedoolsConfig.formatNaira(s.feeNgn)} (${if (s.paid) "paid" else "unpaid"})"
      else "To be confirmed"

    val prompt =
      """
      Give a concise, helpful 3-4 sentence status summary and next-step guidance for this shipment:
      Tracking number: ${s.trackingNumber}
      Route: ${s.origin} to ${s.destination}
      Current status: ${TedoolsConfig.statusLabel(s.status)}
      Item: ${s.itemDescription.ifBlank { "General cargo" }}
      Weight: ${if (s.weightKg > 0) "${s.weightKg} kg" else "Not listed"}
      Freight charge: $feeStatus
      Recent tracking events:
      ${recentEvents.ifBlank { "No events recorded yet." }}
      """.trimIndent()

    viewModelScope.launch {
      _insightTrackingNumber.value = s.trackingNumber
      _insightState.value = AiUiState.Loading
      try {
        val fullText = runWithFallback { model ->
          _insightState.value = AiUiState.Loading
          val accumulated = StringBuilder()
          model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
              accumulated.append(delta)
              _insightState.value = AiUiState.Streaming(accumulated.toString())
            }
          }
          accumulated.toString()
        }
        if (fullText.isNotBlank()) {
          _insightState.value = AiUiState.Success(fullText)
        } else {
          _insightState.value = AiUiState.Error("Gemini returned an empty response.")
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Shipment insight timed out after fallback attempt", e)
        _insightState.value = AiUiState.Error("Request timed out. Please try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Shipment insight generation failed", e)
        _insightState.value = AiUiState.Error(e.localizedMessage ?: "Could not analyze shipment.")
      }
    }
  }

  fun sendChatMessage(rawMessage: String) {
    val userMessage = rawMessage.trim()
    if (userMessage.isEmpty()) return
    if (_chatState.value is AiUiState.Loading || _chatState.value is AiUiState.Streaming) return

    val updatedMessages =
      _chatMessages.value + AiChatMessage(id = ++messageSeq, isUser = true, text = userMessage)
    _chatMessages.value = updatedMessages
    _chatState.value = AiUiState.Loading

    viewModelScope.launch {
      try {
        val replyText = runWithFallback { model ->
          _chatState.value = AiUiState.Loading
          val chat = model.startChat(history = chatHistory.toList())
          val accumulated = StringBuilder()
          chat.sendMessageStream(userMessage).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
              accumulated.append(delta)
              _chatState.value = AiUiState.Streaming(accumulated.toString())
            }
          }
          accumulated.toString()
        }

        if (replyText.isNotBlank()) {
          chatHistory.add(content("user") { text(userMessage) })
          chatHistory.add(content("model") { text(replyText) })
          _chatMessages.value =
            _chatMessages.value + AiChatMessage(id = ++messageSeq, isUser = false, text = replyText)
          _chatState.value = AiUiState.Idle
        } else {
          _chatState.value = AiUiState.Error("Gemini returned an empty response.")
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Chat generation timed out after fallback attempt", e)
        _chatState.value = AiUiState.Error("Request timed out. Please try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Chat generation failed", e)
        _chatState.value = AiUiState.Error(e.localizedMessage ?: "Failed to generate reply.")
      }
    }
  }

  fun resetChat() {
    chatHistory.clear()
    _chatMessages.value = emptyList()
    _chatState.value = AiUiState.Idle
  }
}
