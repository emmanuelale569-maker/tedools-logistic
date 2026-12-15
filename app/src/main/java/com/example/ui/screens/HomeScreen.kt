package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MarkunreadMailbox
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.PendingCounts
import com.example.ui.components.TedoolsFooter
import com.example.ui.components.TedoolsTopBar
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.BlackFridayAccent
import com.example.ui.theme.BlackFridayCta
import com.example.ui.theme.BlackFridayGoldBottom
import com.example.ui.theme.BlackFridayGoldTop
import com.example.ui.theme.BrandEmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.ServiceConsolEnd
import com.example.ui.theme.ServiceConsolStart
import com.example.ui.theme.ServiceDirectEnd
import com.example.ui.theme.ServiceDirectStart
import com.example.ui.theme.ServiceTrackEnd
import com.example.ui.theme.ServiceTrackStart
import com.example.ui.theme.ShortcutAmber
import com.example.ui.theme.ShortcutBlue
import com.example.ui.theme.ShortcutEmerald
import com.example.ui.theme.ShortcutOrange
import com.example.ui.theme.ShortcutPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.material.icons.filled.AdminPanelSettings
import com.example.firebase.GoogleSignInButton

private data class OfferSlide(
  val title: String,
  val subtitle: String,
  val gradientColors: List<Color>,
  val images: List<Int>,
)

@Composable
fun HomeScreen(
  recentNumbers: List<String>,
  pendingCounts: PendingCounts,
  customerName: String?,
  isSignedIn: Boolean,
  isStaff: Boolean,
  onTrack: (String) -> Unit,
  onConsolidate: () -> Unit,
  onDirectShipping: () -> Unit,
  onPickup: () -> Unit,
  onTransitInfo: () -> Unit,
  onProhibitedInfo: () -> Unit,
  onPayWaybill: () -> Unit,
  onAlerts: () -> Unit,
  onShipments: () -> Unit,
  onAskAi: () -> Unit,
  onOpenAccount: () -> Unit,
  onOpenStaff: () -> Unit,
  onGoogleSignedIn: () -> Unit,
  onAuthError: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()
  val scope = rememberCoroutineScope()
  val searchFocusRequester = remember { FocusRequester() }
  var query by remember { mutableStateOf("") }

  val slides = remember {
    listOf(
      OfferSlide(
        title = "Kitchen and home",
        subtitle = "Stock up. Save more.",
        gradientColors = listOf(Color(0xFF120A05), Color(0xFF2A1608), Color(0xFFA8601A)),
        images = listOf(R.drawable.bf_pot, R.drawable.bf_tumbler, R.drawable.bf_rack),
      ),
      OfferSlide(
        title = "Power and cooling",
        subtitle = "Beat the heat and the blackout.",
        gradientColors = listOf(Color(0xFF120A05), Color(0xFF2A1208), Color(0xFF9A3A14)),
        images = listOf(R.drawable.bf_pstation, R.drawable.bf_bfan, R.drawable.bf_fan),
      ),
      OfferSlide(
        title = "Gadgets and style",
        subtitle = "Gifts everyone will love.",
        gradientColors = listOf(Color(0xFF120A05), Color(0xFF241A08), Color(0xFF7A5A14)),
        images = listOf(R.drawable.bf_watch, R.drawable.bf_power, R.drawable.bf_glasses),
      ),
    )
  }

  val pagerState = rememberPagerState(pageCount = { slides.size })
  LaunchedEffect(pagerState) {
    while (true) {
      delay(3500)
      val next = (pagerState.currentPage + 1) % slides.size
      pagerState.animateScrollToPage(next)
    }
  }

  val submitTrack = {
    val clean = query.trim()
    if (clean.isNotEmpty()) {
      onTrack(clean)
    }
  }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(scrollState)
  ) {
    // Top hero gradient bleed matching the web app's Sky-Cargo-style home
    Box(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(330.dp)
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color(0xFFFF7A3D),
                    Color(0xFFFF5B3B),
                    MaterialTheme.colorScheme.background.copy(alpha = 0f),
                  )
              )
            )
      )

      Column(
        modifier = Modifier.fillMaxWidth().statusBarsPadding()
      ) {
        val firstName = customerName?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() }
        val chipLabel =
          when {
            isSignedIn && firstName != null -> "Hi, $firstName"
            isSignedIn -> "Account"
            else -> "Sign in"
          }
        TedoolsTopBar(
          onOrangeHero = true,
          accountChipLabel = chipLabel,
          isAccountSignedIn = isSignedIn,
          onAccountClick = onOpenAccount,
        )

        // Search pill + Track button
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            modifier = Modifier.weight(1f).height(52.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 6.dp,
          ) {
            Box(
              modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (query.isEmpty()) {
                Text(
                  text = stringResource(R.string.search_hint),
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFF9A8B80),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle =
                  TextStyle(
                    fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = InkDark,
                  ),
                cursorBrush = SolidColor(BrandEmber),
                keyboardOptions =
                  KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Search,
                  ),
                keyboardActions = KeyboardActions(onSearch = { submitTrack() }),
                modifier =
                  Modifier.fillMaxWidth()
                    .focusRequester(searchFocusRequester)
                    .testTag("tracking_search_input"),
              )
            }
          }

          Button(
            onClick = submitTrack,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = InkDark, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 22.dp),
            modifier = Modifier.height(52.dp).testTag("track_button"),
          ) {
            Text(
              text = stringResource(R.string.track_button),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }

        // Recent tracking numbers row
        if (recentNumbers.isNotEmpty()) {
          LazyRow(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            item {
              Text(
                text = "Recent:",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(vertical = 6.dp),
              )
            }
            items(recentNumbers) { num ->
              Surface(
                onClick = { onTrack(num) },
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.22f),
              ) {
                Text(
                  text = num,
                  color = Color.White,
                  style = MaterialTheme.typography.labelMedium,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
            }
          }
        }

        Spacer(Modifier.height(10.dp))

        // Black Friday horizontal pager banner
        HorizontalPager(
          state = pagerState,
          contentPadding = PaddingValues(horizontal = 16.dp),
          pageSpacing = 12.dp,
          modifier = Modifier.fillMaxWidth().height(178.dp),
        ) { page ->
          val slide = slides[page]
          Box(
            modifier =
              Modifier.fillMaxSize()
                .shadow(8.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(slide.gradientColors))
                .clickable {
                  openWhatsApp(
                    context,
                    "Hello Tedools, I saw your Black Friday offer: ${slide.title}",
                  )
                }
                .padding(horizontal = 16.dp, vertical = 14.dp)
          ) {
            Column(
              modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.52f),
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = "GLOBAL SUPER DISCOUNT",
                color = BlackFridayAccent,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp,
              )
              Text(
                text = "BLACK\nFRIDAY",
                style =
                  TextStyle(
                    brush = Brush.verticalGradient(listOf(BlackFridayGoldTop, BlackFridayGoldBottom)),
                    fontSize = 29.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                  ),
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = slide.subtitle,
                color = Color.White.copy(alpha = 0.92f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
              )
              Spacer(Modifier.height(8.dp))
              Surface(
                color = BlackFridayCta,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = "SHOP NOW",
                  color = Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Black,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
              }
            }

            // Layered circular product photos
            Box(modifier = Modifier.align(Alignment.CenterEnd).width(168.dp).fillMaxHeight()) {
              Image(
                painter = painterResource(slide.images[0]),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.size(86.dp)
                    .align(Alignment.TopStart)
                    .offset(x = 6.dp, y = 4.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, Color.White, CircleShape),
              )
              Image(
                painter = painterResource(slide.images[2]),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.size(72.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = 22.dp, y = (-2).dp)
                    .clip(CircleShape)
                    .border(2.5.dp, Color.White, CircleShape),
              )
              Image(
                painter = painterResource(slide.images[1]),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier.size(104.dp)
                    .align(Alignment.CenterEnd)
                    .offset(y = 6.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color.White, CircleShape),
              )
            }
          }
        }

        // Pager dots
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          repeat(slides.size) { index ->
            val selected = pagerState.currentPage == index
            Box(
              modifier =
                Modifier.padding(horizontal = 3.dp)
                  .height(7.dp)
                  .width(if (selected) 20.dp else 7.dp)
                  .clip(CircleShape)
                  .background(if (selected) BrandEmber else Color(0xFFD3D6E0))
            )
          }
        }
      }
    }

    // Service tiles grid (Consolidation service | Direct shipping + Tracking)
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(IntrinsicSize.Min),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      ServiceTileCard(
        title = "CONSOLIDATION\nSERVICE",
        brush = Brush.linearGradient(listOf(ServiceConsolStart, ServiceConsolEnd)),
        icon = Icons.Default.Warehouse,
        iconSize = 84.dp,
        onClick = onConsolidate,
        modifier = Modifier.weight(1.1f).height(216.dp).testTag("service_consolidation_card"),
      )
      Column(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ServiceTileCard(
          title = "DIRECT\nSHIPPING",
          brush = Brush.linearGradient(listOf(ServiceDirectStart, ServiceDirectEnd)),
          icon = Icons.Default.Inventory2,
          iconSize = 54.dp,
          onClick = onDirectShipping,
          modifier = Modifier.fillMaxWidth().weight(1f).testTag("service_direct_card"),
        )
        ServiceTileCard(
          title = "TRACKING",
          brush = Brush.linearGradient(listOf(ServiceTrackStart, ServiceTrackEnd)),
          icon = Icons.Default.LocalShipping,
          iconSize = 56.dp,
          onClick = {
            scope.launch {
              scrollState.animateScrollTo(0)
              searchFocusRequester.requestFocus()
            }
          },
          modifier = Modifier.fillMaxWidth().weight(1f).testTag("service_tracking_card"),
        )
      }
    }

    Spacer(Modifier.height(18.dp))

    // 5 Quick Shortcuts row
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      ShortcutCircleButton(
        label = "Pickup\nlocation",
        color = ShortcutBlue,
        icon = Icons.Default.LocationOn,
        onClick = onPickup,
        modifier = Modifier.weight(1f).testTag("shortcut_pickup"),
      )
      ShortcutCircleButton(
        label = "Transit\ntime",
        color = ShortcutOrange,
        icon = Icons.Default.AccessTime,
        onClick = onTransitInfo,
        modifier = Modifier.weight(1f).testTag("shortcut_transit"),
      )
      ShortcutCircleButton(
        label = "Prohibited\nitems",
        color = ShortcutPurple,
        icon = Icons.Default.WarningAmber,
        onClick = onProhibitedInfo,
        modifier = Modifier.weight(1f).testTag("shortcut_prohibited"),
      )
      ShortcutCircleButton(
        label = "Pay\nwaybill",
        color = ShortcutEmerald,
        icon = Icons.Default.CreditCard,
        onClick = onPayWaybill,
        modifier = Modifier.weight(1f).testTag("shortcut_pay"),
      )
      ShortcutCircleButton(
        label = "Help",
        color = ShortcutAmber,
        icon = Icons.Default.SupportAgent,
        onClick = { openWhatsApp(context) },
        modifier = Modifier.weight(1f).testTag("shortcut_help"),
      )
    }

    Spacer(Modifier.height(18.dp))

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
      if (!isSignedIn) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.WarmBorder),
          shadowElevation = 1.dp,
          modifier = Modifier.fillMaxWidth().testTag("home_google_signin_card"),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Save your shipments & details",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "Staff login",
                color = com.example.ui.theme.BrandOrangeDark,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier =
                  Modifier.clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenStaff)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("home_staff_link"),
              )
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Sign in or create an account with Google in 1 tap so your name, address, and packages stay saved.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            GoogleSignInButton(
              onAuthSuccess = onGoogleSignedIn,
              onAuthError = onAuthError,
              label = "Continue with Google",
            )
          }
        }
        Spacer(Modifier.height(14.dp))
      } else if (isStaff) {
        Surface(
          onClick = onOpenStaff,
          shape = RoundedCornerShape(16.dp),
          color = com.example.ui.theme.WarmPeachSurface,
          border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.WarmBorder),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("home_staff_dashboard_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Default.AdminPanelSettings,
              contentDescription = null,
              tint = com.example.ui.theme.BrandOrangeDark,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Staff Operations Portal",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = com.example.ui.theme.BrandOrangeDark,
              )
              Text(
                text = "Tap to manage waybills and live cargo updates",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = null,
              tint = com.example.ui.theme.BrandOrangeDark,
            )
          }
        }
        Spacer(Modifier.height(14.dp))
      }

      // Tedools AI Shipping Advisor Entry Card
      Surface(
        onClick = onAskAi,
        shape = RoundedCornerShape(16.dp),
        color = com.example.ui.theme.WarmPeachSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.WarmBorder),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("home_ask_ai_card"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = BrandEmber,
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Ask Tedools AI",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Shipping quotes, consolidation & customs help",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = com.example.ui.theme.BrandOrangeDark,
          )
        }
      }

      Spacer(Modifier.height(18.dp))

      Text(
        text = "Pending items",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 2.dp, bottom = 10.dp),
      )

      PendingActionRow(
        label = "Package update",
        count = pendingCounts.packageUpdates,
        icon = Icons.Default.MarkunreadMailbox,
        onClick = onAlerts,
        modifier = Modifier.testTag("pending_updates_row"),
      )
      Spacer(Modifier.height(10.dp))
      PendingActionRow(
        label = "Pending payment",
        count = pendingCounts.pendingPayments,
        icon = Icons.Default.CreditCard,
        onClick = onPayWaybill,
        modifier = Modifier.testTag("pending_payment_row"),
      )
      Spacer(Modifier.height(10.dp))
      PendingActionRow(
        label = "Ready for pickup",
        count = pendingCounts.readyForPickup,
        icon = Icons.Default.LocalShipping,
        onClick = onShipments,
        modifier = Modifier.testTag("pending_pickup_row"),
      )

      TedoolsFooter()
    }
  }
}

@Composable
private fun ServiceTileCard(
  title: String,
  brush: Brush,
  icon: ImageVector,
  iconSize: androidx.compose.ui.unit.Dp,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .background(brush)
        .clickable(onClick = onClick)
        .padding(14.dp)
  ) {
    Text(
      text = title,
      color = Color.White,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Black,
      lineHeight = 18.sp,
      modifier = Modifier.align(Alignment.TopStart),
    )
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = Color.White.copy(alpha = 0.34f),
      modifier = Modifier.align(Alignment.BottomEnd).size(iconSize).offset(x = 6.dp, y = 6.dp),
    )
  }
}

@Composable
private fun ShortcutCircleButton(
  label: String,
  color: Color,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.minimumInteractiveComponentSize().clickable(onClick = onClick).padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      shape = CircleShape,
      color = color,
      shadowElevation = 4.dp,
      modifier = Modifier.size(48.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = label.replace("\n", " "),
          tint = Color.White,
          modifier = Modifier.size(24.dp),
        )
      }
    }
    Spacer(Modifier.height(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.Center,
      lineHeight = 13.sp,
      color = MaterialTheme.colorScheme.onBackground,
    )
  }
}

@Composable
private fun PendingActionRow(
  label: String,
  count: Int,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth().minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = BrandEmber,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.weight(1f),
      )
      if (count > 0) {
        Surface(
          shape = CircleShape,
          color = BrandEmber,
        ) {
          Text(
            text = count.toString(),
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = Color(0xFFB8BCC8),
      )
    }
  }
}
