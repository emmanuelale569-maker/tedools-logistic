package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.TedoolsConfig
import com.example.model.NewShipmentInput
import com.example.model.RiderInfo
import com.example.model.UserSession
import com.example.ui.StaffDetailUiState
import com.example.ui.StaffUiState
import com.example.ui.components.FactRow
import com.example.ui.components.RouteArrowRow
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TedoolsFooter
import com.example.ui.components.TedoolsTopBar
import com.example.ui.components.TimelineList
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDark
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedDark
import com.example.ui.theme.StatusTransitBlue
import com.example.ui.theme.WarmPeachSurface

@Composable
fun StaffLoginScreen(
  session: UserSession?,
  authBusy: Boolean,
  onSignIn: (email: String, password: String) -> Unit,
  onBack: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = BrandOrangeDark)
        Spacer(Modifier.width(6.dp))
        Text("Back to app", color = BrandOrangeDark, fontWeight = FontWeight.Bold)
      }

      SectionCard {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Default.AdminPanelSettings,
            contentDescription = null,
            tint = BrandOrangeDark,
          )
          Text("Tedools Staff Portal", style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = "For China & Nigeria warehouse admins and delivery riders. Use your assigned staff email and password.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (session != null && session.role == "customer") {
          Spacer(Modifier.height(12.dp))
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(StatusRedBg)
                .padding(12.dp)
          ) {
            Text(
              text = "You are currently logged into a customer email account. Sign in with a staff account below to access the staff portal.",
              color = StatusRedDark,
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Staff email") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("staff_email_input"),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text("Password") },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("staff_password_input"),
        )
        Spacer(Modifier.height(18.dp))
        Button(
          onClick = {
            if (email.isBlank() || password.length < 6) {
              onShowMessage("Enter your staff email and password.")
            } else {
              onSignIn(email, password)
            }
          },
          enabled = !authBusy,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("staff_login_submit"),
        ) {
          if (authBusy) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
          } else {
            Text("Log in")
          }
        }
      }

      TedoolsFooter()
    }
  }
}

@Composable
fun StaffDashboardScreen(
  session: UserSession,
  state: StaffUiState,
  onBackToApp: () -> Unit,
  onSignOut: () -> Unit,
  onOpenCreate: () -> Unit,
  onSearchOrFilterChange: (query: String, statusFilter: String) -> Unit,
  onOpenShipment: (String) -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val isAdmin = session.role == "admin"

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      // Header bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isAdmin) "Admin dashboard" else "My deliveries",
            style = MaterialTheme.typography.headlineSmall,
          )
          Text(
            text = session.name.ifBlank { session.email },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onRetry,
            modifier = Modifier.testTag("staff_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Refresh staff shipments",
              tint = BrandOrangeDark,
            )
          }
          OutlinedButton(
            onClick = onBackToApp,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = WarmPeachSurface,
                contentColor = BrandOrangeDark,
              ),
          ) {
            Text("App", fontWeight = FontWeight.Bold)
          }
          Button(
            onClick = onSignOut,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = StatusRedBg,
                contentColor = StatusRed,
              ),
          ) {
            Text("Log out", fontWeight = FontWeight.Bold)
          }
        }
      }

      Spacer(Modifier.height(8.dp))

      // 2x2 Stats grid
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatCard(
          label = "Total shipments",
          value = state.stats.total,
          accentColor = BrandOrange,
          modifier = Modifier.weight(1f),
        )
        StatCard(
          label = "In transit",
          value = state.stats.inTransit,
          accentColor = StatusTransitBlue,
          modifier = Modifier.weight(1f),
        )
      }
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatCard(
          label = "Delivered",
          value = state.stats.delivered,
          accentColor = StatusGreen,
          modifier = Modifier.weight(1f),
        )
        StatCard(
          label = "Delayed",
          value = state.stats.delayed,
          accentColor = StatusRed,
          modifier = Modifier.weight(1f),
        )
      }

      if (isAdmin) {
        Spacer(Modifier.height(14.dp))
        Button(
          onClick = onOpenCreate,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("staff_create_shipment_button"),
        ) {
          Icon(Icons.Default.Add, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("Create shipment")
        }
      }

      Spacer(Modifier.height(14.dp))

      // Search box + status filter chips
      OutlinedTextField(
        value = state.searchQuery,
        onValueChange = { onSearchOrFilterChange(it, state.statusFilter) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        placeholder = { Text("Search tracking, receiver, city…") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("staff_search_input"),
      )

      Spacer(Modifier.height(10.dp))

      val filters =
        listOf(
          "all" to "All",
          "pending" to "Pending",
          "in_transit" to "In transit",
          "delivered" to "Delivered",
          "delayed" to "Delayed",
        )
      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(filters) { (key, label) ->
          val selected = state.statusFilter == key
          FilterChip(
            selected = selected,
            onClick = { onSearchOrFilterChange(state.searchQuery, key) },
            label = { Text(label) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      when {
        state.isLoading -> {
          Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 42.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        }
        state.error != null -> {
          SectionCard {
            Text("Could not load shipments", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(state.error, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Button(
              onClick = onRetry,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
              Text("Retry")
            }
          }
        }
        state.shipments.isEmpty() -> {
          SectionCard {
            Text(
              text = "No shipments match your filter.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        else -> {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.shipments.forEach { s ->
              SectionCard(
                modifier = Modifier.clickable { onOpenShipment(s.id) }
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = s.trackingNumber,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  StatusBadge(s.status)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                  text = "${s.origin.ifBlank { "-" }} ➜ ${s.destination.ifBlank { "-" }}",
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "${s.receiverName.ifBlank { "-" }} · ${s.itemDescription.ifBlank { "-" }}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      TedoolsFooter()
    }
  }
}

@Composable
private fun StatCard(
  label: String,
  value: Int,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.width(5.dp)
            .height(38.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(accentColor)
      )
      Spacer(Modifier.width(12.dp))
      Column {
        Text(
          text = value.toString(),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun StaffShipmentDetailScreen(
  shipmentId: String,
  session: UserSession,
  detailState: StaffDetailUiState,
  onBack: () -> Unit,
  onRetry: () -> Unit,
  onAssignRider: (shipmentId: String, riderId: String?) -> Unit,
  onUpdateStatus: (shipmentId: String, status: String, location: String, note: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val isAdmin = session.role == "admin"

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = BrandOrangeDark)
        Spacer(Modifier.width(6.dp))
        Text("Back to shipments", color = BrandOrangeDark, fontWeight = FontWeight.Bold)
      }

      when (detailState) {
        StaffDetailUiState.Idle,
        StaffDetailUiState.Loading -> {
          Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        }
        is StaffDetailUiState.Error -> {
          SectionCard {
            Text("Could not load shipment", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(detailState.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            Button(
              onClick = onRetry,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
              Text("Retry")
            }
          }
        }
        is StaffDetailUiState.Loaded -> {
          val s = detailState.detail.shipment
          val events = detailState.detail.events
          val riders = detailState.riders

          var location by
            remember(s.id, events.size) {
              mutableStateOf(events.lastOrNull()?.location?.ifBlank { s.origin } ?: s.origin)
            }
          var note by remember(s.id, events.size) { mutableStateOf("") }

          SectionCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = s.trackingNumber,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
              )
              StatusBadge(s.status)
            }
            Spacer(Modifier.height(14.dp))
            RouteArrowRow(origin = s.origin, destination = s.destination)
            Spacer(Modifier.height(14.dp))

            FactRow("Item", s.itemDescription)
            FactRow("Weight", if (s.weightKg > 0) "${s.weightKg} kg" else "-")
            FactRow("Sender", "${s.senderName} · ${s.senderPhone}")
            FactRow("Receiver", "${s.receiverName} · ${s.receiverPhone}")
            FactRow(
              "Delivery",
              if (s.deliveryType == "carrier") {
                "Carrier · ${s.carrierName} ${s.carrierTrackingNumber}".trim()
              } else {
                "Tedools delivery"
              },
            )
            FactRow(
              "Freight charge",
              if (s.feeNgn > 0) {
                "${TedoolsConfig.formatNaira(s.feeNgn)} ${if (s.paid) "(paid)" else "(unpaid)"}"
              } else {
                "To be confirmed"
              },
            )

            if (isAdmin) {
              Spacer(Modifier.height(14.dp))
              val currentRiderName =
                riders.firstOrNull { it.id == s.riderId }?.name ?: "Unassigned"
              var riderMenuExpanded by remember { mutableStateOf(false) }

              Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                  value = currentRiderName,
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("Assigned rider") },
                  trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select rider")
                  },
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                Box(
                  modifier =
                    Modifier.matchParentSize().clickable { riderMenuExpanded = true }
                )
                DropdownMenu(
                  expanded = riderMenuExpanded,
                  onDismissRequest = { riderMenuExpanded = false },
                ) {
                  DropdownMenuItem(
                    text = { Text("Unassigned") },
                    onClick = {
                      riderMenuExpanded = false
                      onAssignRider(s.id, null)
                    },
                  )
                  riders.forEach { rider ->
                    DropdownMenuItem(
                      text = { Text(rider.name) },
                      onClick = {
                        riderMenuExpanded = false
                        onAssignRider(s.id, rider.id)
                      },
                    )
                  }
                }
              }
            }
          }

          Spacer(Modifier.height(14.dp))

          // Update Status Card
          SectionCard {
            Text(
              text = "Update status",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
              value = location,
              onValueChange = { location = it },
              label = { Text("Current location") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("staff_status_location_input"),
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(TedoolsConfig.PLACE_NAMES.take(10)) { place ->
                SuggestionChip(
                  onClick = { location = place },
                  label = { Text(place) },
                )
              }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
              value = note,
              onValueChange = { note = it },
              label = { Text("Note (optional)") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().testTag("staff_status_note_input"),
            )
            Spacer(Modifier.height(14.dp))

            // 2-column grid of status buttons
            val stepRows = TedoolsConfig.STEPS.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              stepRows.forEach { pair ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  pair.forEach { step ->
                    val isCurrent = s.status == step.key
                    Button(
                      onClick = { onUpdateStatus(s.id, step.key, location, note) },
                      shape = RoundedCornerShape(14.dp),
                      colors =
                        if (isCurrent) {
                          ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                          )
                        } else {
                          ButtonDefaults.buttonColors(
                            containerColor = WarmPeachSurface,
                            contentColor = BrandOrangeDark,
                          )
                        },
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                      modifier = Modifier.weight(1f).height(52.dp),
                    ) {
                      Text(
                        text = step.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                  if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                  }
                }
              }

              // Delayed status button
              Button(
                onClick = { onUpdateStatus(s.id, "delayed", location, note) },
                shape = RoundedCornerShape(14.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = if (s.status == "delayed") StatusRed else StatusRedBg,
                    contentColor = if (s.status == "delayed") Color.White else StatusRed,
                  ),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("staff_update_delayed"),
              ) {
                Text("Mark as Delayed", fontWeight = FontWeight.Bold)
              }
            }
          }

          Spacer(Modifier.height(14.dp))

          SectionCard {
            Text(
              text = "History",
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

@Composable
fun StaffCreateShipmentScreen(
  riders: List<RiderInfo>,
  isBusy: Boolean,
  onLoadRiders: () -> Unit,
  onBack: () -> Unit,
  onCreateShipment: (NewShipmentInput) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  LaunchedEffect(Unit) {
    onLoadRiders()
  }

  var senderName by remember { mutableStateOf("") }
  var senderPhone by remember { mutableStateOf("") }
  var receiverName by remember { mutableStateOf("") }
  var receiverPhone by remember { mutableStateOf("") }
  var origin by remember { mutableStateOf("Guangzhou") }
  var destination by remember { mutableStateOf("Lagos") }
  var itemDescription by remember { mutableStateOf("") }
  var weightText by remember { mutableStateOf("") }
  var feeText by remember { mutableStateOf("") }
  var deliveryType by remember { mutableStateOf("tedools") }
  var carrierName by remember { mutableStateOf(TedoolsConfig.CARRIERS.first()) }
  var carrierTracking by remember { mutableStateOf("") }
  var selectedRider by remember { mutableStateOf<RiderInfo?>(null) }

  var carrierMenuExpanded by remember { mutableStateOf(false) }
  var riderMenuExpanded by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = BrandOrangeDark)
        Spacer(Modifier.width(6.dp))
        Text("Back to shipments", color = BrandOrangeDark, fontWeight = FontWeight.Bold)
      }

      SectionCard {
        Text("New shipment", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
          value = senderName,
          onValueChange = { senderName = it },
          label = { Text("Sender name *") },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("create_sender_name"),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = senderPhone,
          onValueChange = { senderPhone = it },
          label = { Text("Sender phone") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = receiverName,
          onValueChange = { receiverName = it },
          label = { Text("Receiver name *") },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("create_receiver_name"),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = receiverPhone,
          onValueChange = { receiverPhone = it },
          label = { Text("Receiver phone") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = origin,
          onValueChange = { origin = it },
          label = { Text("Origin city *") },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("create_origin"),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(listOf("Guangzhou", "Shenzhen", "Lagos", "Abuja")) { city ->
            SuggestionChip(onClick = { origin = city }, label = { Text(city) })
          }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
          value = destination,
          onValueChange = { destination = it },
          label = { Text("Destination city *") },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("create_destination"),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(listOf("Lagos", "Abuja", "Port Harcourt", "Kano", "Ibadan", "Enugu")) { city ->
            SuggestionChip(onClick = { destination = city }, label = { Text(city) })
          }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
          value = itemDescription,
          onValueChange = { itemDescription = it },
          label = { Text("Item description *") },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("create_item_desc"),
        )
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = weightText,
            onValueChange = { weightText = it },
            label = { Text("Weight (kg)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = feeText,
            onValueChange = { feeText = it },
            label = { Text("Fee (NGN)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(Modifier.height(14.dp))
        Text(
          text = "Delivery type",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SegmentedTabButton(
            label = "Tedools",
            selected = deliveryType == "tedools",
            onClick = { deliveryType = "tedools" },
            modifier = Modifier.weight(1f),
          )
          SegmentedTabButton(
            label = "Carrier",
            selected = deliveryType == "carrier",
            onClick = { deliveryType = "carrier" },
            modifier = Modifier.weight(1f),
          )
        }

        if (deliveryType == "carrier") {
          Spacer(Modifier.height(12.dp))
          Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = carrierName,
              onValueChange = {},
              readOnly = true,
              label = { Text("Carrier name") },
              trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            )
            Box(modifier = Modifier.matchParentSize().clickable { carrierMenuExpanded = true })
            DropdownMenu(
              expanded = carrierMenuExpanded,
              onDismissRequest = { carrierMenuExpanded = false },
            ) {
              TedoolsConfig.CARRIERS.forEach { carrier ->
                DropdownMenuItem(
                  text = { Text(carrier) },
                  onClick = {
                    carrierName = carrier
                    carrierMenuExpanded = false
                  },
                )
              }
            }
          }
          Spacer(Modifier.height(10.dp))
          OutlinedTextField(
            value = carrierTracking,
            onValueChange = { carrierTracking = it },
            label = { Text("Carrier tracking number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Spacer(Modifier.height(12.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = selectedRider?.name ?: "Unassigned",
            onValueChange = {},
            readOnly = true,
            label = { Text("Assign rider") },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          )
          Box(modifier = Modifier.matchParentSize().clickable { riderMenuExpanded = true })
          DropdownMenu(
            expanded = riderMenuExpanded,
            onDismissRequest = { riderMenuExpanded = false },
          ) {
            DropdownMenuItem(
              text = { Text("Unassigned") },
              onClick = {
                selectedRider = null
                riderMenuExpanded = false
              },
            )
            riders.forEach { rider ->
              DropdownMenuItem(
                text = { Text(rider.name) },
                onClick = {
                  selectedRider = rider
                  riderMenuExpanded = false
                },
              )
            }
          }
        }

        Spacer(Modifier.height(18.dp))
        Button(
          onClick = {
            if (
              senderName.isBlank() ||
              receiverName.isBlank() ||
              origin.isBlank() ||
              destination.isBlank() ||
              itemDescription.isBlank()
            ) {
              onShowMessage("Please complete all required (*) fields.")
            } else {
              onCreateShipment(
                NewShipmentInput(
                  senderName = senderName.trim(),
                  senderPhone = senderPhone.trim(),
                  receiverName = receiverName.trim(),
                  receiverPhone = receiverPhone.trim(),
                  origin = origin.trim(),
                  destination = destination.trim(),
                  itemDescription = itemDescription.trim(),
                  weightKg = weightText.toDoubleOrNull() ?: 0.0,
                  feeNgn = feeText.toDoubleOrNull() ?: 0.0,
                  deliveryType = deliveryType,
                  carrierName = if (deliveryType == "carrier") carrierName else "",
                  carrierTrackingNumber = if (deliveryType == "carrier") carrierTracking.trim() else "",
                  riderId = selectedRider?.id,
                )
              )
            }
          },
          enabled = !isBusy,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("staff_create_submit_button"),
        ) {
          if (isBusy) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
          } else {
            Text("Create shipment")
          }
        }
      }

      TedoolsFooter()
    }
  }
}
