package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.config.TedoolsConfig
import com.example.firebase.AiUiState
import com.example.model.TrackResult
import com.example.ui.TrackUiState
import com.example.ui.components.FactRow
import com.example.ui.components.RouteArrowRow
import com.example.ui.components.RouteMapCanvas
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StepProgressBar
import com.example.ui.components.TedoolsFooter
import com.example.ui.components.TedoolsTopBar
import com.example.ui.components.TimelineList
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.BrandOrangeDark
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenBorder
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedDark
import com.example.ui.theme.WarmPeachSurface
import kotlinx.coroutines.delay

@Composable
fun TrackResultScreen(
  state: TrackUiState,
  savedNumbers: Set<String>,
  isRefreshing: Boolean,
  lastSyncedAtMillis: Long?,
  aiInsightState: AiUiState,
  onExplainWithAi: (TrackResult) -> Unit,
  onOpenAiChat: () -> Unit,
  onBack: () -> Unit,
  onRetry: () -> Unit,
  onRefreshLive: () -> Unit,
  onToggleSaved: (String) -> Unit,
  onPayWaybill: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  val foundShipment = (state as? TrackUiState.Found)?.result?.shipment
  val isDelivered = foundShipment?.status == "delivered"

  LaunchedEffect(foundShipment?.trackingNumber, isDelivered) {
    if (foundShipment != null && !isDelivered) {
      while (true) {
        delay(12_000L)
        onRefreshLive()
      }
    }
  }

  LaunchedEffect(lastSyncedAtMillis) {
    if (lastSyncedAtMillis != null) {
      nowMillis = System.currentTimeMillis()
      while (true) {
        delay(5_000L)
        nowMillis = System.currentTimeMillis()
      }
    }
  }

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      TextButton(
        onClick = onBack,
        modifier = Modifier.testTag("track_back_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = BrandOrangeDark)
        Spacer(Modifier.padding(horizontal = 4.dp))
        Text("Back", color = BrandOrangeDark, fontWeight = FontWeight.Bold)
      }

      when (state) {
        TrackUiState.Idle,
        TrackUiState.Loading -> {
          Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.height(12.dp))
              Text("Loading...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }

        is TrackUiState.NotFound -> {
          SectionCard {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("Package not found", style = MaterialTheme.typography.titleLarge)
              Spacer(Modifier.height(8.dp))
              Text(
                text = "We could not find ${state.query}. Check the number and try again.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(Modifier.height(18.dp))
              Button(
                onClick = onBack,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp),
              ) {
                Text("Try another number")
              }
            }
          }
        }

        is TrackUiState.Error -> {
          SectionCard {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("Could not load tracking", style = MaterialTheme.typography.titleLarge)
              Spacer(Modifier.height(8.dp))
              Text(
                text = state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(Modifier.height(18.dp))
              Button(
                onClick = onRetry,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp),
              ) {
                Text("Retry")
              }
            }
          }
        }

        is TrackUiState.Found -> {
          val s = state.result.shipment
          val events = state.result.events
          val isSaved = savedNumbers.contains(s.trackingNumber)
          val delayedNote = events.lastOrNull { it.status == "delayed" }?.note
          val liveTransition = rememberInfiniteTransition(label = "live_dot")
          val liveDotAlpha by
            liveTransition.animateFloat(
              initialValue = 1f,
              targetValue = 0.25f,
              animationSpec =
                infiniteRepeatable(
                  animation = tween(900),
                  repeatMode = RepeatMode.Reverse,
                ),
              label = "live_alpha",
            )

          SectionCard {
            // Real-time live status bar
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = CircleShape,
                color = if (isDelivered) StatusGreenBg else WarmPeachSurface,
                border = BorderStroke(1.dp, if (isDelivered) StatusGreenBorder else com.example.ui.theme.WarmBorder),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(8.dp)
                        .alpha(if (isDelivered) 1f else liveDotAlpha)
                        .clip(CircleShape)
                        .background(if (isDelivered) StatusGreen else com.example.ui.theme.BrandEmber)
                  )
                  Text(
                    text =
                      if (isDelivered) "Delivered"
                      else if (state.result.source == "carrier") {
                        "LIVE · ${s.carrierName.ifBlank { "Carrier" }}"
                      } else {
                        "LIVE · Real-time"
                      },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isDelivered) StatusGreen else BrandOrangeDark,
                  )
                }
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                val syncLabel = TedoolsConfig.formatElapsedSince(lastSyncedAtMillis, nowMillis)
                if (syncLabel.isNotBlank()) {
                  Text(
                    text = syncLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(
                  onClick = onRefreshLive,
                  enabled = !isRefreshing,
                  modifier = Modifier.size(48.dp).testTag("track_refresh_button"),
                ) {
                  if (isRefreshing) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(18.dp),
                      strokeWidth = 2.dp,
                      color = BrandOrangeDark,
                    )
                  } else {
                    Icon(
                      imageVector = Icons.Default.Refresh,
                      contentDescription = "Refresh live tracking",
                      tint = BrandOrangeDark,
                    )
                  }
                }
              }
            }

            Spacer(Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Tracking number",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = s.trackingNumber,
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
              StatusBadge(s.status)
            }

            Spacer(Modifier.height(14.dp))
            RouteArrowRow(origin = s.origin, destination = s.destination)
            Spacer(Modifier.height(14.dp))
            StepProgressBar(status = s.status, events = events)

            if (s.status == "delayed") {
              Spacer(Modifier.height(12.dp))
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StatusRedBg)
                    .padding(12.dp)
              ) {
                Text(
                  text = "Delayed. ${delayedNote?.ifBlank { "We will update you soon." } ?: "We will update you soon."}",
                  color = StatusRedDark,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }

            Spacer(Modifier.height(14.dp))
            FactRow("Item", s.itemDescription)
            FactRow("Weight", if (s.weightKg > 0) "${s.weightKg} kg" else "-")
            FactRow("Receiver", s.receiverName)
            FactRow(
              "Freight charge",
              if (s.feeNgn > 0) {
                "${TedoolsConfig.formatNaira(s.feeNgn)} ${if (s.paid) "(paid)" else "(unpaid)"}"
              } else {
                "To be confirmed"
              },
            )

            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              if (s.feeNgn > 0 && !s.paid) {
                Button(
                  onClick = { onPayWaybill(s.trackingNumber) },
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth().height(54.dp).testTag("pay_waybill_button"),
                ) {
                  Text("Pay waybill")
                }
              }

              if (isSaved) {
                OutlinedButton(
                  onClick = { onToggleSaved(s.trackingNumber) },
                  shape = RoundedCornerShape(16.dp),
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      containerColor = WarmPeachSurface,
                      contentColor = BrandOrangeDark,
                    ),
                  modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_shipment_button"),
                ) {
                  Text("✓ Saved to My Shipments", fontWeight = FontWeight.Bold)
                }
              } else {
                Button(
                  onClick = { onToggleSaved(s.trackingNumber) },
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_shipment_button"),
                ) {
                  Text("Save to My Shipments")
                }
              }

              OutlinedButton(
                onClick = {
                  openWhatsApp(
                    context,
                    "Hello Tedools Global Logistics, I need help with ${s.trackingNumber}",
                  )
                },
                shape = RoundedCornerShape(16.dp),
                colors =
                  ButtonDefaults.outlinedButtonColors(
                    containerColor = WarmPeachSurface,
                    contentColor = BrandOrangeDark,
                  ),
                modifier = Modifier.fillMaxWidth().height(54.dp),
              ) {
                Text("Contact Support", fontWeight = FontWeight.Bold)
              }
            }
          }

          Spacer(Modifier.height(14.dp))
          SectionCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = null,
                  tint = BrandOrangeDark,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "AI shipment summary",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
              TextButton(onClick = onOpenAiChat) {
                Text("Ask AI", color = BrandOrangeDark, fontWeight = FontWeight.Bold)
              }
            }
            Spacer(Modifier.height(8.dp))
            when (aiInsightState) {
              AiUiState.Idle -> {
                OutlinedButton(
                  onClick = { onExplainWithAi(state.result) },
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      containerColor = WarmPeachSurface,
                      contentColor = BrandOrangeDark,
                    ),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("track_ai_explain_button"),
                ) {
                  Text("Explain status & next steps", fontWeight = FontWeight.Bold)
                }
              }
              AiUiState.Loading -> {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.padding(vertical = 8.dp),
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text("Analyzing shipment with Gemini...", style = MaterialTheme.typography.bodyMedium)
                }
              }
              is AiUiState.Streaming -> {
                Text(text = aiInsightState.text, style = MaterialTheme.typography.bodyMedium)
              }
              is AiUiState.Success -> {
                Text(text = aiInsightState.text, style = MaterialTheme.typography.bodyMedium)
              }
              is AiUiState.Error -> {
                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .background(StatusRedBg)
                      .padding(10.dp)
                ) {
                  Text(
                    text = aiInsightState.message,
                    color = StatusRedDark,
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                  onClick = { onExplainWithAi(state.result) },
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth().height(46.dp),
                ) {
                  Text("Retry AI summary")
                }
              }
            }
          }

          Spacer(Modifier.height(14.dp))
          SectionCard {
            Text(
              text = "Route map",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            RouteMapCanvas(shipment = s, events = events)
          }

          Spacer(Modifier.height(14.dp))
          SectionCard {
            Text(
              text = "Tracking progress",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            TimelineList(events = events, showPendingSteps = true)
          }
        }
      }

      TedoolsFooter()
    }
  }
}
