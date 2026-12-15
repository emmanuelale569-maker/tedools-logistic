package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.config.BadgeTone
import com.example.config.TedoolsConfig
import com.example.model.Shipment
import com.example.model.TrackingEvent
import com.example.ui.theme.BrandEmber
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandWarm
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusOrange
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusTransitBlue
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmPeachSurface
import com.example.ui.theme.WarmWhite
import com.example.ui.theme.WhatsAppGreen
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

fun openWhatsApp(
  context: Context,
  message: String = "Hello Tedools Global Logistics, I need help.",
) {
  val url =
    "https://wa.me/${TedoolsConfig.WHATSAPP_NUMBER}?text=${Uri.encode(message)}"
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
  context.startActivity(intent)
}

@Composable
fun TedoolsTopBar(
  onOrangeHero: Boolean,
  modifier: Modifier = Modifier,
  accountChipLabel: String? = null,
  isAccountSignedIn: Boolean = false,
  onAccountClick: (() -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Image(
      painter = painterResource(R.drawable.tedools_logo),
      contentDescription = "Tedools logo",
      contentScale = ContentScale.Crop,
      modifier =
        Modifier.size(48.dp)
          .clip(CircleShape)
          .border(
            width = 1.5.dp,
            color = if (onOrangeHero) Color.White.copy(alpha = 0.4f) else WarmBorder,
            shape = CircleShape,
          ),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text =
          buildAnnotatedString {
            withStyle(
              SpanStyle(
                color = if (onOrangeHero) Color.White else MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.ExtraBold,
              )
            ) {
              append("Tedools ")
            }
            withStyle(
              SpanStyle(
                color = if (onOrangeHero) Color.White else BrandEmber,
                fontWeight = FontWeight.ExtraBold,
              )
            ) {
              append("Global")
            }
          },
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = stringResource(R.string.brand_subtitle),
        style = MaterialTheme.typography.labelSmall,
        letterSpacing = 2.4.sp,
        color =
          if (onOrangeHero) Color.White.copy(alpha = 0.9f)
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (accountChipLabel != null && onAccountClick != null) {
      Surface(
        onClick = onAccountClick,
        shape = CircleShape,
        color =
          if (onOrangeHero) Color.White.copy(alpha = 0.22f)
          else WarmPeachSurface,
        border =
          androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color =
              if (onOrangeHero) Color.White.copy(alpha = 0.35f)
              else WarmBorder,
          ),
        modifier = Modifier.testTag("topbar_account_chip"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Box(
            modifier =
              Modifier.size(8.dp)
                .clip(CircleShape)
                .background(if (isAccountSignedIn) StatusGreen else BrandEmber)
          )
          Icon(
            imageVector = Icons.Default.Person,
            contentDescription = accountChipLabel,
            tint = if (onOrangeHero) Color.White else BrandEmber,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = accountChipLabel,
            color = if (onOrangeHero) Color.White else InkDark,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
  val info = TedoolsConfig.badgeFor(status)
  val bg =
    when (info.tone) {
      BadgeTone.Green -> StatusGreen
      BadgeTone.Red -> StatusRed
      BadgeTone.Orange -> StatusOrange
      BadgeTone.Blue -> StatusTransitBlue
    }
  Surface(
    modifier = modifier,
    color = bg,
    shape = CircleShape,
  ) {
    Text(
      text = info.text,
      color = Color.White,
      style = MaterialTheme.typography.labelSmall,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun RouteArrowRow(origin: String, destination: String, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = origin.ifBlank { "-" },
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Box(modifier = Modifier.weight(1f).height(20.dp), contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxWidth().height(4.dp)) {
        drawLine(
          color = BrandOrange,
          start = Offset(0f, size.height / 2f),
          end = Offset(size.width - 28f, size.height / 2f),
          strokeWidth = 6f,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f),
          cap = StrokeCap.Round,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = BrandOrange,
        modifier = Modifier.align(Alignment.CenterEnd).size(18.dp),
      )
    }
    Text(
      text = destination.ifBlank { "-" },
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun StepProgressBar(
  status: String,
  events: List<TrackingEvent>,
  modifier: Modifier = Modifier,
) {
  val isDelayed = status == "delayed"
  val isDelivered = status == "delivered"
  val idx =
    if (isDelayed) {
      val maxPast =
        events
          .filter { it.status != "delayed" }
          .maxOfOrNull { TedoolsConfig.stepIndex(it.status) } ?: -1
      maxPast
    } else {
      TedoolsConfig.stepIndex(status)
    }
  val label = if (isDelayed) "Delayed" else TedoolsConfig.statusLabel(status)
  val stepNumber = max(idx + 1, 1)
  val totalSteps = TedoolsConfig.STEPS.size

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      for (i in 0 until totalSteps) {
        val active = i <= idx
        val activeBrush =
          when {
            !active -> Brush.horizontalGradient(listOf(WarmBorder, WarmBorder))
            isDelayed -> Brush.horizontalGradient(listOf(StatusRed, StatusRed))
            isDelivered -> Brush.horizontalGradient(listOf(StatusGreen, StatusGreen))
            else -> Brush.horizontalGradient(listOf(BrandWarm, BrandEmber))
          }
        Box(
          modifier =
            Modifier.weight(1f)
              .height(8.dp)
              .clip(CircleShape)
              .background(activeBrush)
        )
      }
    }
    Spacer(Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Step $stepNumber of $totalSteps",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun RouteMapCanvas(
  shipment: Shipment,
  events: List<TrackingEvent>,
  modifier: Modifier = Modifier,
) {
  val originCoord = TedoolsConfig.locate(shipment.origin)
  val destCoord = TedoolsConfig.locate(shipment.destination)
  val pulseTransition = rememberInfiniteTransition(label = "live_marker")
  val pulseScale by
    pulseTransition.animateFloat(
      initialValue = 1.0f,
      targetValue = 1.65f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1300),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_scale",
    )

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(236.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(WarmPeachSurface),
    contentAlignment = Alignment.Center,
  ) {
    if (originCoord == null || destCoord == null) {
      Text(
        text = "Route map is not available for these locations.",
        style = MaterialTheme.typography.bodyMedium,
        color = InkMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(16.dp),
      )
    } else {
      val lastLocated = events.lastOrNull { TedoolsConfig.locate(it.location) != null }
      val curCoord =
        if (shipment.status == "delivered") destCoord
        else TedoolsConfig.locate(lastLocated?.location) ?: originCoord

      val labelColor = InkDark.toArgb()
      val strokeColor = Color.White.toArgb()

      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pad = min(w, h) * 0.22f

        // Background + subtle grid
        drawRect(color = WarmWhite)
        val gridStep = 70f
        var gx = 0f
        while (gx <= w) {
          drawLine(
            color = WarmBorder.copy(alpha = 0.65f),
            start = Offset(gx, 0f),
            end = Offset(gx, h),
            strokeWidth = 2f,
          )
          gx += gridStep
        }
        var gy = 0f
        while (gy <= h) {
          drawLine(
            color = WarmBorder.copy(alpha = 0.65f),
            start = Offset(0f, gy),
            end = Offset(w, gy),
            strokeWidth = 2f,
          )
          gy += gridStep
        }

        val k = cos(((originCoord.first + destCoord.first) / 2.0) * Math.PI / 180.0)
        val pts = listOf(originCoord, destCoord, curCoord)
        val lats = pts.map { it.first }
        val lons = pts.map { it.second * k }
        val minLat = lats.min()
        val maxLat = lats.max()
        val minLon = lons.min()
        val maxLon = lons.max()
        val spanLon = max(maxLon - minLon, 0.5)
        val spanLat = max(maxLat - minLat, 0.5)
        val scale = min((w - 2 * pad) / spanLon.toFloat(), (h - 2 * pad) / spanLat.toFloat())
        val midLon = (maxLon + minLon) / 2.0
        val midLat = (maxLat + minLat) / 2.0

        fun project(p: Pair<Double, Double>): Offset {
          val x = w / 2f + ((p.second * k - midLon) * scale).toFloat()
          val y = h / 2f - ((p.first - midLat) * scale).toFloat()
          return Offset(x, y)
        }

        val pO = project(originCoord)
        val pD = project(destCoord)
        val pC = project(curCoord)

        // Completed leg
        drawLine(
          color = BrandWarm,
          start = pO,
          end = pC,
          strokeWidth = 10f,
          cap = StrokeCap.Round,
        )
        // Remaining dotted leg
        drawLine(
          color = BrandWarm.copy(alpha = 0.7f),
          start = pC,
          end = pD,
          strokeWidth = 8f,
          cap = StrokeCap.Round,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 22f), 0f),
        )

        // Origin marker
        drawCircle(color = Color.White, radius = 20f, center = pO)
        drawCircle(color = InkDark, radius = 14f, center = pO)

        // Destination marker
        drawCircle(color = Color.White, radius = 20f, center = pD)
        drawCircle(color = StatusGreen, radius = 14f, center = pD)

        // Pulsing live position marker if not delivered
        if (shipment.status != "delivered") {
          drawCircle(color = BrandEmber.copy(alpha = 0.22f), radius = 28f * pulseScale, center = pC)
          drawCircle(color = Color.White, radius = 22f, center = pC)
          drawCircle(color = BrandEmber, radius = 16f, center = pC)
        }

        val textStrokePaint =
          Paint().apply {
            isAntiAlias = true
            textSize = 32f
            textAlign = Paint.Align.CENTER
            style = Paint.Style.STROKE
            strokeWidth = 9f
            color = strokeColor
            isFakeBoldText = true
          }
        val textFillPaint =
          Paint().apply {
            isAntiAlias = true
            textSize = 32f
            textAlign = Paint.Align.CENTER
            style = Paint.Style.FILL
            color = labelColor
            isFakeBoldText = true
          }

        drawContext.canvas.nativeCanvas.apply {
          drawText(shipment.origin, pO.x, pO.y + 52f, textStrokePaint)
          drawText(shipment.origin, pO.x, pO.y + 52f, textFillPaint)
          drawText(shipment.destination, pD.x, pD.y - 30f, textStrokePaint)
          drawText(shipment.destination, pD.x, pD.y - 30f, textFillPaint)
        }
      }

      // Legend pill at bottom
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.92f),
        border = androidx.compose.foundation.BorderStroke(1.dp, WarmBorder),
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LegendDotLabel(color = InkDark, label = "Origin")
          if (shipment.status != "delivered") {
            LegendDotLabel(color = BrandEmber, label = "Live")
          }
          LegendDotLabel(color = StatusGreen, label = "Destination")
        }
      }
    }
  }
}

@Composable
private fun LegendDotLabel(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkDark)
  }
}

@Composable
fun TimelineList(
  events: List<TrackingEvent>,
  showPendingSteps: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val maxIdx = events.maxOfOrNull { TedoolsConfig.stepIndex(it.status) } ?: -1
  val todoSteps =
    if (showPendingSteps) {
      TedoolsConfig.STEPS.filterIndexed { index, _ -> index > maxIdx }
    } else {
      emptyList()
    }
  val totalRows = events.size + todoSteps.size

  Column(modifier = modifier.fillMaxWidth()) {
    events.forEachIndexed { index, event ->
      val isDelayed = event.status == "delayed"
      val isLastRow = index == totalRows - 1
      val isLastCompleted = index == events.lastIndex
      TimelineItemRow(
        title = TedoolsConfig.statusLabel(event.status),
        subtitle1 = TedoolsConfig.formatIsoDate(event.at),
        subtitle2 = "Location: ${event.location.ifBlank { "-" }}",
        note = event.note,
        dotColor = if (isDelayed) StatusRed else BrandOrange,
        highlightRing = isLastCompleted,
        dimmed = false,
        showLineBelow = !isLastRow,
      )
    }

    todoSteps.forEachIndexed { index, step ->
      val isLastRow = index == todoSteps.lastIndex
      TimelineItemRow(
        title = step.label,
        subtitle1 = "Pending",
        subtitle2 = null,
        note = "",
        dotColor = WarmBorder,
        highlightRing = false,
        dimmed = true,
        showLineBelow = !isLastRow,
        isPendingDot = true,
      )
    }
  }
}

@Composable
private fun TimelineItemRow(
  title: String,
  subtitle1: String,
  subtitle2: String?,
  note: String,
  dotColor: Color,
  highlightRing: Boolean,
  dimmed: Boolean,
  showLineBelow: Boolean,
  isPendingDot: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Box(
        modifier =
          Modifier.size(24.dp)
            .clip(CircleShape)
            .background(
              if (highlightRing) BrandWarm.copy(alpha = 0.22f) else Color.Transparent
            ),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.size(if (isPendingDot) 16.dp else 18.dp)
              .clip(CircleShape)
              .background(if (isPendingDot) MaterialTheme.colorScheme.surface else dotColor)
              .border(
                width = if (isPendingDot) 2.5.dp else 3.dp,
                color = if (isPendingDot) WarmBorder else WarmPeachSurface,
                shape = CircleShape,
              )
        )
      }
      if (showLineBelow) {
        Box(
          modifier = Modifier.width(3.dp).height(44.dp).background(WarmBorder)
        )
      }
    }
    Column(
      modifier = Modifier.weight(1f).padding(bottom = if (showLineBelow) 14.dp else 0.dp)
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color =
          if (dimmed) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
          else MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle1,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (dimmed) 0.65f else 1f),
      )
      if (!subtitle2.isNullOrBlank()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = BrandOrange,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = subtitle2.removePrefix("Location: "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      if (note.isNotBlank()) {
        Text(
          text = note,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(top = 3.dp),
        )
      }
    }
  }
}

@Composable
fun FactRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(end = 12.dp),
    )
    Text(
      text = value.ifBlank { "-" },
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.End,
      modifier = Modifier.weight(1f, fill = false),
    )
  }
}

@Composable
fun SectionCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      content()
    }
  }
}

@Composable
fun TedoolsFooter(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.fillMaxWidth().padding(top = 14.dp, bottom = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    HorizontalDivider(thickness = 3.dp, color = BrandWarm)
    Spacer(Modifier.height(16.dp))
    Image(
      painter = painterResource(R.drawable.tedools_logo),
      contentDescription = null,
      modifier = Modifier.size(40.dp).clip(CircleShape),
    )
    Spacer(Modifier.height(8.dp))
    Text(
      text = TedoolsConfig.APP_NAME,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = stringResource(R.string.powered_by),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
fun WhatsAppFab(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  FloatingActionButton(
    onClick = onClick,
    containerColor = WhatsAppGreen,
    contentColor = Color.White,
    shape = CircleShape,
    modifier = modifier.size(56.dp).testTag("whatsapp_support_fab"),
  ) {
    Icon(
      imageVector = Icons.Rounded.Chat,
      contentDescription = stringResource(R.string.contact_support),
      modifier = Modifier.size(26.dp),
    )
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PaystackCheckoutDialog(
  email: String,
  amountNgn: Double,
  trackingNumber: String,
  publicKey: String,
  onSuccessReference: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val amountKobo = (amountNgn * 100.0).toLong()
  val reference = "TDL${System.currentTimeMillis()}"
  val safeEmail = email.replace("'", "")
  val safeTracking = trackingNumber.replace("'", "")

  val html =
    """
    <!DOCTYPE html>
    <html>
    <head>
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <script src="https://js.paystack.co/v1/inline.js"></script>
      <style>
        body { font-family: sans-serif; display: flex; align-items: center; justify-content: center; height: 100vh; margin: 0; background: #fffaf5; color: #1c1511; }
        .box { text-align: center; padding: 24px; }
      </style>
    </head>
    <body>
      <div class="box" id="msg">Opening secure Paystack checkout…</div>
      <script>
        function startPay() {
          if (typeof PaystackPop === 'undefined') {
            document.getElementById('msg').innerText = 'Could not load Paystack checkout. Check your connection.';
            return;
          }
          var handler = PaystackPop.setup({
            key: '$publicKey',
            email: '$safeEmail',
            amount: $amountKobo,
            currency: 'NGN',
            ref: '$reference',
            metadata: { tracking_number: '$safeTracking' },
            callback: function(response) {
              if (window.PaystackAndroid) {
                window.PaystackAndroid.onSuccess(response.reference);
              }
            },
            onClose: function() {
              if (window.PaystackAndroid) {
                window.PaystackAndroid.onCancel();
              }
            }
          });
          handler.openIframe();
        }
        window.onload = startPay;
      </script>
    </body>
    </html>
    """.trimIndent()

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Pay Waybill",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "$trackingNumber · ${TedoolsConfig.formatNaira(amountNgn)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close checkout")
          }
        }
        HorizontalDivider()
        AndroidView(
          modifier = Modifier.fillMaxSize(),
          factory = { ctx ->
            WebView(ctx).apply {
              settings.javaScriptEnabled = true
              settings.domStorageEnabled = true
              webChromeClient = WebChromeClient()
              webViewClient = WebViewClient()
              addJavascriptInterface(
                object {
                  @JavascriptInterface
                  fun onSuccess(ref: String) {
                    post { onSuccessReference(ref) }
                  }

                  @JavascriptInterface
                  fun onCancel() {
                    post { onDismiss() }
                  }
                },
                "PaystackAndroid",
              )
              loadDataWithBaseURL("https://checkout.paystack.com", html, "text/html", "UTF-8", null)
            }
          },
        )
      }
    }
  }
}
