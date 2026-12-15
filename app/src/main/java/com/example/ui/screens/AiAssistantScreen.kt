package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.firebase.AiChatMessage
import com.example.firebase.AiUiState
import com.example.ui.components.SectionCard
import com.example.ui.components.TedoolsTopBar
import com.example.ui.theme.BrandEmber
import com.example.ui.theme.BrandOrangeDark
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedDark
import com.example.ui.theme.WarmPeachSurface

@Composable
fun AiAssistantScreen(
  messages: List<AiChatMessage>,
  chatState: AiUiState,
  onSendMessage: (String) -> Unit,
  onResetChat: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var input by remember { mutableStateOf("") }
  val listState = rememberLazyListState()
  val isBusy = chatState is AiUiState.Loading || chatState is AiUiState.Streaming

  val starterPrompts = remember {
    listOf(
      "How does China consolidation work?",
      "What items are prohibited or restricted?",
      "How long does air vs sea shipping take?",
      "How do I prepare for warehouse pickup?",
    )
  }

  LaunchedEffect(messages.size, chatState) {
    val totalCount = messages.size + if (chatState !is AiUiState.Idle) 1 else 0
    if (totalCount > 0) {
      listState.animateScrollToItem(totalCount - 1)
    }
  }

  val submit = {
    val clean = input.trim()
    if (clean.isNotEmpty() && !isBusy) {
      input = ""
      onSendMessage(clean)
    }
  }

  Column(modifier = modifier.fillMaxSize().statusBarsPadding()) {
    TedoolsTopBar(onOrangeHero = false)

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TextButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = BrandOrangeDark)
        Spacer(Modifier.width(6.dp))
        Text("Back", color = BrandOrangeDark, fontWeight = FontWeight.Bold)
      }
      if (messages.isNotEmpty()) {
        TextButton(onClick = onResetChat) {
          Icon(Icons.Default.Refresh, contentDescription = null, tint = BrandOrangeDark)
          Spacer(Modifier.width(4.dp))
          Text("New chat", color = BrandOrangeDark)
        }
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
      contentPadding = PaddingValues(vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (messages.isEmpty() && chatState is AiUiState.Idle) {
        item {
          SectionCard {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = WarmPeachSurface,
                modifier = Modifier.size(40.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = BrandEmber,
                  )
                }
              }
              Column {
                Text(
                  text = "Tedools AI Shipping Advisor",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Powered by Gemini via Firebase AI Logic",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(Modifier.height(10.dp))
            Text(
              text =
                "Ask about consolidating China parcels, restricted cargo, customs clearance, transit times, or preparing your pickup.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      items(messages, key = { it.id }) { msg ->
        ChatBubbleRow(isUser = msg.isUser, text = msg.text)
      }

      when (chatState) {
        AiUiState.Loading -> {
          item {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              horizontalArrangement = Arrangement.Start,
            ) {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = BrandEmber,
                  )
                  Text("Thinking...", style = MaterialTheme.typography.bodyMedium)
                }
              }
            }
          }
        }
        is AiUiState.Streaming -> {
          item {
            ChatBubbleRow(isUser = false, text = chatState.text)
          }
        }
        is AiUiState.Error -> {
          item {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(StatusRedBg)
                  .padding(12.dp)
            ) {
              Text(
                text = chatState.message,
                color = StatusRedDark,
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
        }
        else -> Unit
      }
    }

    if (messages.isEmpty() && !isBusy) {
      LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(starterPrompts) { prompt ->
          SuggestionChip(
            onClick = { onSendMessage(prompt) },
            label = { Text(prompt) },
          )
        }
      }
    }

    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = input,
          onValueChange = { input = it },
          placeholder = { Text("Ask Tedools AI…") },
          maxLines = 3,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
          keyboardActions = KeyboardActions(onSend = { submit() }),
          shape = RoundedCornerShape(22.dp),
          modifier = Modifier.weight(1f).testTag("ai_chat_input"),
        )
        Surface(
          shape = CircleShape,
          color = if (input.isNotBlank() && !isBusy) BrandEmber else MaterialTheme.colorScheme.outline,
        ) {
          IconButton(
            onClick = submit,
            enabled = input.isNotBlank() && !isBusy,
            modifier = Modifier.size(48.dp).testTag("ai_chat_send_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = "Send question",
              tint = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChatBubbleRow(isUser: Boolean, text: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = if (isUser) BrandEmber else MaterialTheme.colorScheme.surface,
      border =
        if (isUser) null
        else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.widthIn(max = 310.dp),
    ) {
      Text(
        text = text,
        color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      )
    }
  }
}
