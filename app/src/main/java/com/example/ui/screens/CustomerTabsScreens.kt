package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.config.TedoolsConfig
import com.example.firebase.FirestoreUiState
import com.example.firebase.FirestoreUserProfile
import com.example.firebase.GoogleSignInButton
import com.example.firebase.signOutGoogle
import com.example.model.AlertItem
import com.example.model.SavedShipmentItem
import com.example.model.UserSession
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TedoolsFooter
import com.example.ui.components.TedoolsTopBar
import com.example.ui.components.TimelineList
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.BrandEmber
import com.example.ui.theme.BrandOrangeDark
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmPeachSurface
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay

@Composable
fun MyShipmentsScreen(
  savedShipments: List<SavedShipmentItem>,
  isLoading: Boolean,
  firebaseUser: FirebaseUser?,
  onGoogleSignedIn: () -> Unit,
  onRefreshLive: () -> Unit,
  onOpenShipment: (String) -> Unit,
  onRemoveShipment: (String) -> Unit,
  onGoHome: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  LaunchedEffect(savedShipments.size) {
    if (savedShipments.any { it.shipment.status != "delivered" }) {
      while (true) {
        delay(20_000L)
        onRefreshLive()
      }
    }
  }

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "My Shipments",
          style = MaterialTheme.typography.headlineSmall,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (firebaseUser != null) {
            Surface(color = StatusGreen, shape = CircleShape) {
              Text(
                text = "Synced",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          IconButton(
            onClick = onRefreshLive,
            modifier = Modifier.size(48.dp).testTag("my_shipments_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Refresh saved shipments",
              tint = BrandOrangeDark,
            )
          }
        }
      }

      if (firebaseUser == null) {
        SectionCard {
          Text(
            text = "Keep your shipments saved across devices",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Continue with Google to automatically back up your saved waybills and tracking updates.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(12.dp))
          GoogleSignInButton(
            onAuthSuccess = onGoogleSignedIn,
            onAuthError = onShowMessage,
            label = "Continue with Google",
          )
        }
        Spacer(Modifier.height(14.dp))
      }

      if (isLoading && savedShipments.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      } else if (savedShipments.isEmpty()) {
        SectionCard {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text("No saved packages yet", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
              text = "Track a China-to-Nigeria package and tap \"Save to My Shipments\".",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Button(
              onClick = onGoHome,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth().height(54.dp),
            ) {
              Text("Track a package")
            }
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          savedShipments.forEach { item ->
            val lastEvent = item.events.lastOrNull()
            SectionCard(
              modifier = Modifier.clickable { onOpenShipment(item.trackingNumber) }
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = item.trackingNumber,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                StatusBadge(item.shipment.status)
              }
              Spacer(Modifier.height(8.dp))
              Text(
                text =
                  "${item.shipment.origin.ifBlank { "-" }} ➜ ${item.shipment.destination.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
              )
              if (lastEvent != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                  text =
                    "${TedoolsConfig.statusLabel(lastEvent.status)} · ${lastEvent.location} · ${
                      TedoolsConfig.formatIsoDate(lastEvent.at)
                    }",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(Modifier.height(12.dp))
              Button(
                onClick = { onRemoveShipment(item.trackingNumber) },
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = StatusRedBg,
                    contentColor = StatusRed,
                  ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(44.dp),
              ) {
                Text("Remove")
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
fun AlertsScreen(
  savedShipments: List<SavedShipmentItem>,
  alerts: List<AlertItem>,
  isLoading: Boolean,
  firebaseUser: FirebaseUser?,
  onGoogleSignedIn: () -> Unit,
  onRefreshLive: () -> Unit,
  onToggleNotify: (String, Boolean) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  LaunchedEffect(savedShipments.size) {
    if (savedShipments.any { it.shipment.status != "delivered" }) {
      while (true) {
        delay(20_000L)
        onRefreshLive()
      }
    }
  }

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Live Updates",
          style = MaterialTheme.typography.headlineSmall,
        )
        IconButton(
          onClick = onRefreshLive,
          modifier = Modifier.size(48.dp).testTag("alerts_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Refresh live updates",
            tint = BrandOrangeDark,
          )
        }
      }

      if (firebaseUser == null) {
        SectionCard {
          Text(
            text = "Save your alert settings",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Sign in with Google to keep shipment notifications synced to your account.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(12.dp))
          GoogleSignInButton(
            onAuthSuccess = onGoogleSignedIn,
            onAuthError = onShowMessage,
            label = "Continue with Google",
          )
        }
        Spacer(Modifier.height(14.dp))
      }

      if (isLoading && savedShipments.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      } else {
        SectionCard {
          Text(
            text = "Notify me about",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Spacer(Modifier.height(10.dp))
          if (savedShipments.isEmpty()) {
            Text(
              text = "Save a package to turn on alerts for it.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            savedShipments.forEachIndexed { idx, item ->
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.trackingNumber,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text =
                      "${item.shipment.origin.ifBlank { "-" }} ➜ ${item.shipment.destination.ifBlank { "-" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = item.notify,
                  onCheckedChange = { onToggleNotify(item.trackingNumber, it) },
                )
              }
              if (idx < savedShipments.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
              }
            }
          }
        }

        Spacer(Modifier.height(14.dp))

        SectionCard {
          Text(
            text = "Recent updates",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Spacer(Modifier.height(12.dp))
          if (alerts.isEmpty()) {
            Text(
              text = "No updates yet.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            val mappedEvents =
              alerts.map {
                com.example.model.TrackingEvent(
                  status = it.status,
                  location = "${it.trackingNumber} · ${it.location}",
                  note = it.note,
                  at = it.at,
                )
              }
            TimelineList(events = mappedEvents, showPendingSteps = false)
          }
        }
      }

      TedoolsFooter()
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  session: UserSession?,
  authBusy: Boolean,
  firebaseUser: FirebaseUser?,
  cloudProfileState: FirestoreUiState<FirestoreUserProfile?>?,
  recentNumbers: List<String>,
  onGoogleSignedIn: () -> Unit,
  onSaveAccountDetails: (name: String, email: String, phone: String, address: String) -> Unit,
  onSignIn: (email: String, password: String) -> Unit,
  onSignUp: (email: String, password: String, name: String, phone: String) -> Unit,
  onSignOutAll: () -> Unit,
  onTrackPackage: (String) -> Unit,
  onOpenStaff: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val scrollState = rememberScrollState()

  val isCustomerSignedIn = firebaseUser != null || session != null
  val cloudProfile = (cloudProfileState as? FirestoreUiState.Success)?.data

  Column(
    modifier = modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)
  ) {
    TedoolsTopBar(onOrangeHero = false)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      Text(
        text = "My Account",
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.padding(vertical = 8.dp),
      )

      if (!isCustomerSignedIn) {
        var showEmailForm by remember { mutableStateOf(false) }
        var isSignUp by remember { mutableStateOf(false) }
        var fullName by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }

        SectionCard {
          Text(
            text = "Sign in or create your account",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Create your account in one tap with Google so your name, phone, Nigeria delivery address, and packages stay saved effortlessly.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Spacer(Modifier.height(16.dp))

          GoogleSignInButton(
            onAuthSuccess = onGoogleSignedIn,
            onAuthError = onShowMessage,
            label = "Continue with Google",
          )

          Spacer(Modifier.height(14.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
            Text(
              text = "OR",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
          }

          Spacer(Modifier.height(10.dp))

          OutlinedButton(
            onClick = { showEmailForm = !showEmailForm },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, WarmBorder),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("toggle_email_auth_button"),
          ) {
            Text(
              text = if (showEmailForm) "Hide email & password" else "Use email & password",
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = if (showEmailForm) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = null,
            )
          }

          AnimatedVisibility(visible = showEmailForm) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                SegmentedTabButton(
                  label = "Log in",
                  selected = !isSignUp,
                  onClick = { isSignUp = false },
                  modifier = Modifier.weight(1f).testTag("auth_tab_login"),
                )
                SegmentedTabButton(
                  label = "Create account",
                  selected = isSignUp,
                  onClick = { isSignUp = true },
                  modifier = Modifier.weight(1f).testTag("auth_tab_signup"),
                )
              }

              Spacer(Modifier.height(14.dp))

              if (isSignUp) {
                OutlinedTextField(
                  value = fullName,
                  onValueChange = { fullName = it },
                  label = { Text("Full name") },
                  singleLine = true,
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                  value = phone,
                  onValueChange = { phone = it },
                  label = { Text("Phone / WhatsApp number") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
              }

              OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email address") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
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
                modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
              )
              Spacer(Modifier.height(16.dp))
              Button(
                onClick = {
                  if (email.isBlank() || password.length < 6) {
                    onShowMessage("Enter a valid email and a password of at least 6 characters.")
                  } else if (isSignUp && fullName.isBlank()) {
                    onShowMessage("Enter your full name.")
                  } else if (isSignUp) {
                    onSignUp(email, password, fullName, phone)
                  } else {
                    onSignIn(email, password)
                  }
                },
                enabled = !authBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("auth_submit_button"),
              ) {
                if (authBusy) {
                  CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                  )
                } else {
                  Text(if (isSignUp) "Create account" else "Log in")
                }
              }
            }
          }
        }
      } else {
        // Unified signed-in customer profile (Google and/or Email session)
        val effectiveEmail =
          firebaseUser?.email?.takeIf { it.isNotBlank() }
            ?: cloudProfile?.email?.takeIf { it.isNotBlank() }
            ?: session?.email.orEmpty()
        val initialName =
          cloudProfile?.displayName?.takeIf { it.isNotBlank() }
            ?: firebaseUser?.displayName?.takeIf { it.isNotBlank() }
            ?: session?.name.orEmpty()
        val initialPhone =
          cloudProfile?.phone?.takeIf { it.isNotBlank() }
            ?: session?.phone.orEmpty()
        val initialAddress =
          cloudProfile?.address?.takeIf { it.isNotBlank() }
            ?: session?.address.orEmpty()

        var name by remember(firebaseUser?.uid, session?.id, initialName) { mutableStateOf(initialName) }
        var phone by remember(firebaseUser?.uid, session?.id, initialPhone) { mutableStateOf(initialPhone) }
        var address by remember(firebaseUser?.uid, session?.id, initialAddress) { mutableStateOf(initialAddress) }

        SectionCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val initials =
              name
                .trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifBlank { "T" }
            Surface(
              shape = CircleShape,
              color = BrandEmber,
              modifier = Modifier.size(48.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = initials,
                  color = Color.White,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                )
              }
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = name.ifBlank { "Tedools Customer" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              if (effectiveEmail.isNotBlank()) {
                Text(
                  text = effectiveEmail,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Surface(color = StatusGreen, shape = CircleShape) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = "Saved",
                  color = Color.White,
                  style = MaterialTheme.typography.labelSmall,
                )
              }
            }
          }

          if (cloudProfileState is FirestoreUiState.Error) {
            Spacer(Modifier.height(8.dp))
            Text(
              text = cloudProfileState.message,
              style = MaterialTheme.typography.bodySmall,
              color = StatusRed,
            )
          }

          Spacer(Modifier.height(14.dp))
          Text(
            text = "Your contact and Nigeria delivery details below are saved automatically for faster bookings and receipts.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(12.dp))

          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full name") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("account_name_input"),
          )
          Spacer(Modifier.height(10.dp))
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone / WhatsApp number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("account_phone_input"),
          )
          Spacer(Modifier.height(10.dp))
          OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Default delivery address (Nigeria)") },
            minLines = 2,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("account_address_input"),
          )
          Spacer(Modifier.height(16.dp))
          Button(
            onClick = { onSaveAccountDetails(name, effectiveEmail, phone, address) },
            enabled = !authBusy,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_cloud_profile_button"),
          ) {
            if (authBusy) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
            } else {
              Text("Save my details", fontWeight = FontWeight.Bold)
            }
          }
        }

        if (recentNumbers.isNotEmpty()) {
          Spacer(Modifier.height(14.dp))
          SectionCard {
            Text(
              text = "Recent tracked packages",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              recentNumbers.forEach { num ->
                SuggestionChip(
                  onClick = { onTrackPackage(num) },
                  label = { Text(num, fontWeight = FontWeight.SemiBold) },
                )
              }
            }
          }
        }

        Spacer(Modifier.height(14.dp))
        OutlinedButton(
          onClick = { openWhatsApp(context) },
          shape = RoundedCornerShape(16.dp),
          colors =
            ButtonDefaults.outlinedButtonColors(
              containerColor = WarmPeachSurface,
              contentColor = BrandOrangeDark,
            ),
          modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
          Text("Contact Support on WhatsApp", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Button(
          onClick = {
            if (firebaseUser != null) {
              signOutGoogle(credentialManager, scope) {
                onSignOutAll()
              }
            } else {
              onSignOutAll()
            }
          },
          enabled = !authBusy,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = StatusRedBg,
              contentColor = StatusRed,
            ),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("google_sign_out_button"),
        ) {
          Text("Log out", fontWeight = FontWeight.Bold)
        }
      }

      // Dedicated Staff Portal Section (always clearly accessible for Admins & Riders)
      Spacer(Modifier.height(18.dp))
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = WarmPeachSurface,
            modifier = Modifier.size(42.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = null,
                tint = BrandOrangeDark,
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Tedools Staff Portal",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "For China & Nigeria warehouse admins and delivery riders",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(Modifier.height(14.dp))
        val isStaffSession = session != null && session.role != "customer"
        Button(
          onClick = onOpenStaff,
          shape = RoundedCornerShape(16.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = if (isStaffSession) BrandEmber else WarmPeachSurface,
              contentColor = if (isStaffSession) Color.White else BrandOrangeDark,
            ),
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("staff_login_nav_button"),
        ) {
          Text(
            text = if (isStaffSession) "Open Staff Dashboard" else "Staff Login",
            fontWeight = FontWeight.Bold,
          )
        }
      }

      TedoolsFooter()
    }
  }
}

@Composable
fun SegmentedTabButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    colors =
      if (selected) {
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        )
      } else {
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = BrandOrangeDark,
        )
      },
    border =
      if (selected) null
      else BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.height(52.dp),
  ) {
    Text(label, fontWeight = FontWeight.Bold)
  }
}
