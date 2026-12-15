package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.firebase.GoogleSignInButton
import com.example.ui.components.SectionCard
import com.example.ui.theme.BrandEmber
import com.example.ui.theme.BrandOrangeDark
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmPeachSurface

@Composable
fun WelcomeScreen(
  onGoogleSignedIn: () -> Unit,
  onUseEmailLogin: () -> Unit,
  onStaffLogin: () -> Unit,
  onContinueAsGuest: () -> Unit,
  onAuthError: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFFFFEDE2), MaterialTheme.colorScheme.background),
            endY = 720f,
          )
        )
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .verticalScroll(scrollState)
          .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(Modifier.height(10.dp))

      Image(
        painter = painterResource(R.drawable.tedools_logo),
        contentDescription = "Tedools Global Logistics logo",
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(92.dp)
            .clip(CircleShape)
            .border(3.dp, WarmBorder, CircleShape),
      )

      Spacer(Modifier.height(14.dp))

      Text(
        text = "Welcome to Tedools",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = "Track your cargo from China to Nigeria in real time with saved delivery details.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(Modifier.height(18.dp))

      SectionCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          WelcomeFeatureRow(
            icon = Icons.Default.VerifiedUser,
            title = "1-tap Google Account",
            subtitle = "Create your account instantly with Google — no long signup forms.",
          )
          WelcomeFeatureRow(
            icon = Icons.Default.BookmarkAdded,
            title = "Details saved automatically",
            subtitle = "Your name, phone, Nigeria delivery address, and packages stay backed up.",
          )
          WelcomeFeatureRow(
            icon = Icons.Default.LocalShipping,
            title = "Live China → Nigeria tracking",
            subtitle = "Follow every milestone from Guangzhou & Shenzhen to your doorstep.",
          )
        }
      }

      Spacer(Modifier.height(18.dp))

      GoogleSignInButton(
        onAuthSuccess = onGoogleSignedIn,
        onAuthError = onAuthError,
        label = "Continue with Google",
      )

      Spacer(Modifier.height(10.dp))

      OutlinedButton(
        onClick = onUseEmailLogin,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, WarmBorder),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
          ),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("welcome_email_login_button"),
      ) {
        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(8.dp))
        Text("Sign in or create account with Email", fontWeight = FontWeight.Bold)
      }

      Spacer(Modifier.height(14.dp))

      Surface(
        onClick = onStaffLogin,
        shape = RoundedCornerShape(16.dp),
        color = WarmPeachSurface,
        border = BorderStroke(1.dp, WarmBorder),
        modifier = Modifier.fillMaxWidth().testTag("welcome_staff_login_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(shape = CircleShape, color = BrandEmber, modifier = Modifier.size(36.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Staff Section",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = BrandOrangeDark,
            )
            Text(
              text = "Warehouse admins & delivery riders sign in here",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      TextButton(
        onClick = onContinueAsGuest,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("welcome_skip_button"),
      ) {
        Text(
          text = "Skip for now & track a package",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@Composable
private fun WelcomeFeatureRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = CircleShape,
      color = WarmPeachSurface,
      modifier = Modifier.size(36.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = BrandEmber,
          modifier = Modifier.size(19.dp),
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
