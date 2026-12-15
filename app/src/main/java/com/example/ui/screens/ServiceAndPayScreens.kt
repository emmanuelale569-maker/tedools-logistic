package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.config.TedoolsConfig
import com.example.model.CustomerPrefill
import com.example.model.UserSession
import com.example.ui.PaystackVerifyState
import com.example.ui.TrackUiState
import com.example.ui.components.PaystackCheckoutDialog
import com.example.ui.components.SectionCard
import com.example.ui.components.TedoolsFooter
import com.example.ui.components.TedoolsTopBar
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.BrandEmber
import com.example.ui.theme.BrandOrangeDark
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenBorder
import com.example.ui.theme.StatusRed
import com.example.ui.theme.WarmPeachSurface
import java.util.Calendar
import java.util.Locale

@Composable
fun ConsolidateScreen(
  prefill: CustomerPrefill = CustomerPrefill(),
  onBack: () -> Unit,
  onValidationError: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var parcels by remember { mutableStateOf("") }
  var name by remember(prefill.name) { mutableStateOf(prefill.name) }

  ServiceFormScaffold(
    title = "Consolidate parcels",
    intro = "Merge parcels from different suppliers at our China warehouse and ship them together to save cost.",
    onBack = onBack,
    modifier = modifier,
  ) {
    OutlinedTextField(
      value = parcels,
      onValueChange = { parcels = it },
      label = { Text("Tracking numbers (one per line)") },
      placeholder = { Text("Paste each parcel number") },
      minLines = 4,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("consolidate_parcels_input"),
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
      value = name,
      onValueChange = { name = it },
      label = { Text("Your name") },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("consolidate_name_input"),
    )
    Spacer(Modifier.height(18.dp))
    Button(
      onClick = {
        if (parcels.isBlank() || name.isBlank()) {
          onValidationError("Please enter your parcel numbers and name.")
        } else {
          val extra =
            buildString {
              if (prefill.phone.isNotBlank()) append("\nPhone: ${prefill.phone}")
              if (prefill.address.isNotBlank()) append("\nDelivery address: ${prefill.address}")
            }
          openWhatsApp(
            context,
            "Hello Tedools Global Logistics, I want to consolidate my parcels.\nParcels:\n${parcels.trim()}\nName: ${name.trim()}$extra",
          )
        }
      },
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("consolidate_submit_button"),
    ) {
      Text("Send on WhatsApp")
    }
  }
}

@Composable
fun DirectShippingScreen(
  prefill: CustomerPrefill = CustomerPrefill(),
  onBack: () -> Unit,
  onValidationError: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var items by remember { mutableStateOf("") }
  var name by remember(prefill.name) { mutableStateOf(prefill.name) }

  ServiceFormScaffold(
    title = "Direct shipping",
    intro = "Ship goods straight from your supplier in China to Nigeria.",
    onBack = onBack,
    modifier = modifier,
  ) {
    OutlinedTextField(
      value = items,
      onValueChange = { items = it },
      label = { Text("What are you shipping?") },
      placeholder = { Text("Items, quantity and supplier") },
      minLines = 4,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("direct_items_input"),
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
      value = name,
      onValueChange = { name = it },
      label = { Text("Your name") },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("direct_name_input"),
    )
    Spacer(Modifier.height(18.dp))
    Button(
      onClick = {
        if (items.isBlank() || name.isBlank()) {
          onValidationError("Please enter your items and name.")
        } else {
          val extra =
            buildString {
              if (prefill.phone.isNotBlank()) append("\nPhone: ${prefill.phone}")
              if (prefill.address.isNotBlank()) append("\nDelivery address: ${prefill.address}")
            }
          openWhatsApp(
            context,
            "Hello Tedools Global Logistics, I want direct shipping.\nItems: ${items.trim()}\nName: ${name.trim()}$extra",
          )
        }
      },
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("direct_submit_button"),
    ) {
      Text("Send on WhatsApp")
    }
  }
}

@Composable
fun BookPickupScreen(
  prefill: CustomerPrefill = CustomerPrefill(),
  onBack: () -> Unit,
  onValidationError: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var tracking by remember { mutableStateOf("") }
  var name by remember(prefill.name) { mutableStateOf(prefill.name) }
  var dateText by remember { mutableStateOf("") }
  var timeText by remember { mutableStateOf("") }

  val calendar = remember { Calendar.getInstance() }

  val openDatePicker = {
    DatePickerDialog(
      context,
      { _, y, m, d ->
        dateText = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
      },
      calendar.get(Calendar.YEAR),
      calendar.get(Calendar.MONTH),
      calendar.get(Calendar.DAY_OF_MONTH),
    ).show()
  }

  val openTimePicker = {
    TimePickerDialog(
      context,
      { _, h, min ->
        timeText = String.format(Locale.US, "%02d:%02d", h, min)
      },
      calendar.get(Calendar.HOUR_OF_DAY),
      calendar.get(Calendar.MINUTE),
      true,
    ).show()
  }

  ServiceFormScaffold(
    title = "Book a pickup",
    intro = "Tell us when you will collect your cargo and we will confirm on WhatsApp.",
    onBack = onBack,
    modifier = modifier,
  ) {
    OutlinedTextField(
      value = tracking,
      onValueChange = { tracking = it },
      label = { Text("Tracking number") },
      placeholder = { Text("TDL-000002") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("pickup_tracking_input"),
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
      value = name,
      onValueChange = { name = it },
      label = { Text("Your name") },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("pickup_name_input"),
    )
    Spacer(Modifier.height(12.dp))
    Box(modifier = Modifier.fillMaxWidth().clickable(onClick = openDatePicker)) {
      OutlinedTextField(
        value = dateText,
        onValueChange = {},
        readOnly = true,
        enabled = false,
        label = { Text("Pickup date") },
        placeholder = { Text("Select pickup date") },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("pickup_date_input"),
      )
    }
    Spacer(Modifier.height(12.dp))
    Box(modifier = Modifier.fillMaxWidth().clickable(onClick = openTimePicker)) {
      OutlinedTextField(
        value = timeText,
        onValueChange = {},
        readOnly = true,
        enabled = false,
        label = { Text("Time") },
        placeholder = { Text("Select pickup time") },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("pickup_time_input"),
      )
    }
    Spacer(Modifier.height(18.dp))
    Button(
      onClick = {
        if (tracking.isBlank() || name.isBlank() || dateText.isBlank() || timeText.isBlank()) {
          onValidationError("Please complete all pickup details.")
        } else {
          val phonePart = if (prefill.phone.isNotBlank()) "\nPhone: ${prefill.phone}" else ""
          openWhatsApp(
            context,
            "Hello Tedools Global Logistics, I want to book a pickup.\nTracking: ${tracking.trim()}\nName: ${name.trim()}$phonePart\nDate: $dateText at $timeText",
          )
        }
      },
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("pickup_submit_button"),
    ) {
      Text("Send on WhatsApp")
    }
  }
}

@Composable
fun InfoScreen(
  topic: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val isProhibited = topic == "prohibited"
  val title = if (isProhibited) "Prohibited items" else "Transit time"
  val body =
    if (isProhibited) {
      "Some goods cannot be shipped or need special approval. These are common examples. Please confirm with us before you buy."
    } else {
      "Delivery time depends on the shipping method, the season and customs clearance. Message us about your goods and we will give you the current estimate."
    }
  val prohibitedItems =
    if (isProhibited) {
      listOf(
        "Weapons and ammunition",
        "Flammable or explosive items",
        "Illegal drugs",
        "Counterfeit or fake branded goods",
        "Loose batteries and some liquids may need special handling",
      )
    } else {
      emptyList()
    }

  ServiceFormScaffold(
    title = title,
    intro = body,
    onBack = onBack,
    modifier = modifier,
  ) {
    if (prohibitedItems.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        prohibitedItems.forEach { item ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = null,
              tint = StatusRed,
            )
            Text(text = item, style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
      Spacer(Modifier.height(18.dp))
    }
    Button(
      onClick = {
        openWhatsApp(
          context,
          "Hello Tedools Global Logistics, I have a question about: $title",
        )
      },
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().height(54.dp),
    ) {
      Text("Ask us on WhatsApp")
    }
  }
}

@Composable
fun PayWaybillScreen(
  initialNumber: String?,
  payState: TrackUiState,
  verifyState: PaystackVerifyState,
  prefill: CustomerPrefill = CustomerPrefill(),
  onLookupNumber: (String) -> Unit,
  onVerifyReference: (reference: String, trackingNumber: String) -> Unit,
  onBack: () -> Unit,
  onBackToTracking: (String) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()
  var lookupQuery by remember(initialNumber) { mutableStateOf(initialNumber.orEmpty()) }
  var receiptEmail by remember(prefill.email) { mutableStateOf(prefill.email) }
  var showCheckout by remember { mutableStateOf(false) }

  LaunchedEffect(initialNumber) {
    if (!initialNumber.isNullOrBlank()) {
      onLookupNumber(initialNumber)
    }
  }

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = BrandOrangeDark)
        Spacer(Modifier.padding(horizontal = 4.dp))
        Text("Back", color = BrandOrangeDark, fontWeight = FontWeight.Bold)
      }

      if (initialNumber.isNullOrBlank()) {
        SectionCard {
          Text("Pay waybill", style = MaterialTheme.typography.headlineSmall)
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Enter your tracking number to see what you owe.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(14.dp))
          OutlinedTextField(
            value = lookupQuery,
            onValueChange = { lookupQuery = it },
            label = { Text("Tracking number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("pay_lookup_input"),
          )
          Spacer(Modifier.height(18.dp))
          Button(
            onClick = {
              if (lookupQuery.isBlank()) {
                onShowMessage("Enter a tracking number.")
              } else {
                onLookupNumber(lookupQuery.trim())
              }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("pay_lookup_continue"),
          ) {
            Text("Continue")
          }
        }
      }

      if (!initialNumber.isNullOrBlank() || payState !is TrackUiState.Idle) {
        Spacer(Modifier.height(12.dp))
        when (payState) {
          TrackUiState.Idle -> Unit
          TrackUiState.Loading -> {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          }

          is TrackUiState.NotFound -> {
            SectionCard {
              Text("Package not found", style = MaterialTheme.typography.titleLarge)
              Spacer(Modifier.height(6.dp))
              Text(
                text = "Check ${payState.query} and try again.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          is TrackUiState.Error -> {
            SectionCard {
              Text("Could not load waybill", style = MaterialTheme.typography.titleLarge)
              Spacer(Modifier.height(6.dp))
              Text(payState.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }

          is TrackUiState.Found -> {
            val s = payState.result.shipment
            val owe = !s.paid && s.feeNgn > 0
            val formattedAmt = TedoolsConfig.formatNaira(s.feeNgn)

            SectionCard {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    "Waybill",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(s.trackingNumber, style = MaterialTheme.typography.headlineSmall)
                }
                TextButton(onClick = { onBackToTracking(s.trackingNumber) }) {
                  Text("View tracking")
                }
              }

              Text(
                text = "${s.origin} to ${s.destination}. ${s.itemDescription}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Spacer(Modifier.height(14.dp))

              val boxBg = if (s.paid) StatusGreenBg else Color(0xFFFFF1E6)
              val boxBorder = if (s.paid) StatusGreenBorder else Color(0xFFF6C9A6)
              val amtColor = if (s.paid) StatusGreen else BrandEmber

              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(boxBg)
                    .border(2.dp, boxBorder, RoundedCornerShape(16.dp))
                    .padding(18.dp)
              ) {
                Text(
                  text =
                    when {
                      s.paid -> "Paid"
                      s.feeNgn > 0 -> "Amount due"
                      else -> "Charge not set yet"
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = if (s.feeNgn > 0) formattedAmt else "To be confirmed",
                  style = MaterialTheme.typography.displaySmall,
                  color = amtColor,
                )
              }

              Spacer(Modifier.height(14.dp))

              if (owe) {
                OutlinedTextField(
                  value = receiptEmail,
                  onValueChange = { receiptEmail = it },
                  label = { Text("Email for your receipt") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth().testTag("pay_email_input"),
                )
                Spacer(Modifier.height(14.dp))
                Button(
                  onClick = {
                    val emailClean = receiptEmail.trim()
                    if (!Regex("^\\S+@\\S+\\.\\S+$").matches(emailClean)) {
                      onShowMessage("Please enter a valid email address.")
                    } else {
                      showCheckout = true
                    }
                  },
                  enabled = verifyState !is PaystackVerifyState.Verifying,
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth().height(54.dp).testTag("pay_with_card_button"),
                ) {
                  if (verifyState is PaystackVerifyState.Verifying) {
                    CircularProgressIndicator(
                      color = MaterialTheme.colorScheme.onPrimary,
                      strokeWidth = 2.dp,
                    )
                  } else {
                    Text("Pay $formattedAmt with card")
                  }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                  text =
                    "Or pay by bank transfer, then send your proof so we mark this waybill as paid.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                  onClick = {
                    openWhatsApp(
                      context,
                      "Hello Tedools Global Logistics, I want to pay waybill ${s.trackingNumber} ($formattedAmt). Please send the payment details.",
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
                  Text("Get payment details on WhatsApp", fontWeight = FontWeight.Bold)
                }
              } else {
                Text(
                  text =
                    if (s.paid) "Thank you. This waybill is fully paid."
                    else "We will confirm the freight charge after your cargo is weighed.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            if (showCheckout) {
              PaystackCheckoutDialog(
                email = receiptEmail.trim(),
                amountNgn = s.feeNgn,
                trackingNumber = s.trackingNumber,
                publicKey = TedoolsConfig.PAYSTACK_PUBLIC_KEY,
                onSuccessReference = { reference ->
                  showCheckout = false
                  onVerifyReference(reference, s.trackingNumber)
                },
                onDismiss = { showCheckout = false },
              )
            }
          }
        }
      }

      TedoolsFooter()
    }
  }
}

@Composable
private fun ServiceFormScaffold(
  title: String,
  intro: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val scrollState = rememberScrollState()
  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = BrandOrangeDark)
        Spacer(Modifier.padding(horizontal = 4.dp))
        Text("Back", color = BrandOrangeDark, fontWeight = FontWeight.Bold)
      }
      SectionCard {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(6.dp))
        Text(
          text = intro,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        content()
      }
      TedoolsFooter()
    }
  }
}
