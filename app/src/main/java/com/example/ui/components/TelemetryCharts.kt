package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirportShuttle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.remote.EvPhotoResolver
import com.example.data.remote.FindEvHttp
import com.example.domain.model.ActiveEvConfig
import com.example.domain.model.ChargeCurvePoint
import com.example.domain.model.EvCategory
import com.example.domain.model.EvVehicle
import com.example.domain.model.PriceCurrency
import com.example.domain.model.RangeCycle
import com.example.domain.model.UnitSystem
import com.example.ui.theme.LocalVoltColors
import kotlinx.coroutines.launch

private fun categoryVectorIcon(category: EvCategory): ImageVector = when (category) {
  EvCategory.MOTORCYCLE_BIKE -> Icons.Filled.TwoWheeler
  EvCategory.PICKUP_TRUCK, EvCategory.HEAVY_LORRY -> Icons.Filled.LocalShipping
  EvCategory.BUS -> Icons.Filled.DirectionsBus
  EvCategory.VAN_MICRO -> Icons.Filled.AirportShuttle
  else -> Icons.Filled.DirectionsCar
}

@Composable
fun MetallicRedShadowBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val voltColors = LocalVoltColors.current
  val topGlow = remember(voltColors) {
    Brush.radialGradient(
      colors = listOf(
        voltColors.redShadowGlow.copy(alpha = 0.16f),
        voltColors.carbonSurface.copy(alpha = 0.55f),
        voltColors.voidBackground,
      ),
      center = Offset(180f, 120f),
      radius = 950f,
    )
  }
  val bottomGlow = remember(voltColors) {
    Brush.verticalGradient(
      colors = listOf(
        Color.Transparent,
        voltColors.redShadowGlow.copy(alpha = 0.08f),
        voltColors.voidBackground,
      ),
    )
  }
  Box(
    modifier = modifier
      .background(voltColors.voidBackground)
      .background(topGlow)
      .background(bottomGlow),
    content = content,
  )
}

@Composable
fun EvVehicleArtwork(
  vehicle: EvVehicle,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 14.dp,
  tintHex: String? = null,
) {
  val voltColors = LocalVoltColors.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val photoUrls by EvPhotoResolver.photoUrls.collectAsStateWithLifecycle()
  val resolvedUrl = remember(vehicle.id, vehicle.imageUrl, photoUrls) {
    photoUrls[vehicle.id] ?: EvPhotoResolver.currentUrlFor(vehicle)
  }

  LaunchedEffect(vehicle.id, resolvedUrl) {
    if (resolvedUrl.isNullOrBlank()) {
      EvPhotoResolver.resolveForVehicle(context, vehicle)
    }
  }

  var isLoading by remember(resolvedUrl) { mutableStateOf(!resolvedUrl.isNullOrBlank()) }
  var hasError by remember(resolvedUrl) { mutableStateOf(false) }

  val accentColor = parseColorHex(tintHex ?: vehicle.accentHex, voltColors.redShadowGlow)
  val overlayBrush = remember(accentColor, voltColors) {
    Brush.verticalGradient(
      colorStops = arrayOf(
        0.0f to Color.White.copy(alpha = 0.06f),
        0.52f to Color.Transparent,
        1.0f to voltColors.voidBackground.copy(alpha = 0.84f),
      ),
    )
  }
  val rimBrush = remember(accentColor, voltColors) {
    Brush.linearGradient(
      colors = listOf(
        Color.White.copy(alpha = 0.25f),
        voltColors.redShadowGlow.copy(alpha = 0.45f),
        accentColor.copy(alpha = 0.35f),
      ),
    )
  }
  val imageLoader = remember(context) { FindEvHttp.imageLoader(context) }

  Surface(
    color = voltColors.voidBackground,
    border = BorderStroke(1.dp, rimBrush),
    shape = RoundedCornerShape(cornerRadius),
    shadowElevation = 0.dp,
    modifier = modifier,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      if (!resolvedUrl.isNullOrBlank() && !hasError) {
        val request = remember(resolvedUrl, context) {
          ImageRequest.Builder(context)
            .data(resolvedUrl)
            .crossfade(true)
            .build()
        }
        AsyncImage(
          model = request,
          imageLoader = imageLoader,
          contentDescription = "${vehicle.brand} ${vehicle.model} real photograph",
          contentScale = ContentScale.Crop,
          onLoading = { isLoading = true },
          onSuccess = {
            isLoading = false
            hasError = false
          },
          onError = {
            isLoading = false
            hasError = true
            scope.launch {
              EvPhotoResolver.reportFailedUrl(context, vehicle, resolvedUrl)
            }
          },
          modifier = Modifier.fillMaxSize(),
        )
      }

      if (resolvedUrl.isNullOrBlank() || isLoading || hasError) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.radialGradient(
                colors = listOf(
                  voltColors.redShadowGlow.copy(alpha = 0.14f),
                  voltColors.carbonSurface,
                  voltColors.voidBackground,
                ),
              ),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(12.dp),
          ) {
            if (isLoading && !hasError) {
              CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = voltColors.redShadowGlow,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Loading ${vehicle.brand} ${vehicle.model}...",
                style = MaterialTheme.typography.labelSmall,
                color = voltColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            } else {
              Icon(
                imageVector = categoryVectorIcon(vehicle.category),
                contentDescription = "${vehicle.brand} ${vehicle.model}",
                tint = voltColors.textMuted,
                modifier = Modifier.size(30.dp),
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "${vehicle.brand} ${vehicle.model}",
                style = MaterialTheme.typography.labelSmall,
                color = voltColors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(overlayBrush),
      )
    }
  }
}

@Composable
fun VoltGlassCard(
  modifier: Modifier = Modifier,
  borderColor: Color = LocalVoltColors.current.borderSubtle,
  backgroundColor: Color = LocalVoltColors.current.carbonSurface,
  content: @Composable ColumnScope.() -> Unit,
) {
  val voltColors = LocalVoltColors.current
  val glossBrush = remember(voltColors) {
    Brush.verticalGradient(
      colorStops = arrayOf(
        0.0f to Color.White.copy(alpha = 0.09f),
        0.24f to voltColors.slateGlass.copy(alpha = 0.30f),
        0.78f to Color.Black.copy(alpha = 0.14f),
        1.0f to voltColors.redShadowGlow.copy(alpha = 0.06f),
      ),
    )
  }
  val borderBrush = remember(borderColor, voltColors) {
    Brush.linearGradient(
      colors = listOf(
        Color.White.copy(alpha = 0.26f),
        borderColor.copy(alpha = 0.72f),
        voltColors.redShadowGlow.copy(alpha = 0.28f),
      ),
    )
  }
  Surface(
    color = backgroundColor,
    border = BorderStroke(1.dp, borderBrush),
    shape = RoundedCornerShape(18.dp),
    shadowElevation = 0.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .background(glossBrush)
        .padding(16.dp),
      content = content,
    )
  }
}

@Composable
fun VoltSpecLogoCrest(
  size: Dp = 34.dp,
  modifier: Modifier = Modifier,
) {
  val voltColors = LocalVoltColors.current
  Surface(
    color = voltColors.orangeCrest,
    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.45f)),
    shape = RoundedCornerShape(size * 0.30f),
    shadowElevation = 0.dp,
    modifier = modifier.size(size),
  ) {
    Image(
      painter = painterResource(id = R.drawable.ic_brand_crest),
      contentDescription = "Find EV Orange Emblem",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

fun safeOpenExternalUrl(context: Context, url: String) {
  val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
  try {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(context, "Unable to open browser for $normalized", Toast.LENGTH_SHORT).show()
  }
}

@Composable
fun TelemetryPill(
  text: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = accentColor.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.48f)),
    shape = RoundedCornerShape(8.dp),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = accentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun UnitAndCycleBar(
  rangeCycle: RangeCycle,
  unitSystem: UnitSystem,
  priceCurrency: PriceCurrency = PriceCurrency.USD,
  onCycleSelected: (RangeCycle) -> Unit,
  onToggleUnit: () -> Unit,
  onToggleCurrency: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val voltColors = LocalVoltColors.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RangeCycle.entries.forEach { cycle ->
      val selected = cycle == rangeCycle
      Surface(
        color = if (selected) voltColors.redShadowGlow.copy(alpha = 0.20f) else voltColors.slateGlass,
        border = BorderStroke(
          1.dp,
          if (selected) voltColors.redShadowGlow else voltColors.borderSubtle,
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .clip(RoundedCornerShape(10.dp))
          .clickable { onCycleSelected(cycle) }
          .testTag("cycle_${cycle.name.lowercase()}"),
      ) {
        Text(
          text = cycle.label,
          style = MaterialTheme.typography.labelMedium,
          color = if (selected) voltColors.redShadowGlow else voltColors.textSecondary,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
      }
    }

    Surface(
      color = voltColors.slateGlass,
      border = BorderStroke(1.dp, voltColors.emeraldWinner.copy(alpha = 0.45f)),
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier
        .clip(RoundedCornerShape(10.dp))
        .clickable { onToggleUnit() }
        .testTag("unit_toggle_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.SwapHoriz,
          contentDescription = "Switch metric or imperial units",
          tint = voltColors.emeraldWinner,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = unitSystem.label,
          style = MaterialTheme.typography.labelMedium,
          color = voltColors.emeraldWinner,
        )
      }
    }

    Surface(
      color = if (priceCurrency == PriceCurrency.INR) voltColors.amberPower.copy(alpha = 0.18f) else voltColors.slateGlass,
      border = BorderStroke(
        1.dp,
        if (priceCurrency == PriceCurrency.INR) voltColors.amberPower else voltColors.cyanAccent.copy(alpha = 0.45f),
      ),
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier
        .clip(RoundedCornerShape(10.dp))
        .clickable { onToggleCurrency() }
        .testTag("currency_toggle_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.CurrencyExchange,
          contentDescription = "Switch price currency between USD and INR",
          tint = if (priceCurrency == PriceCurrency.INR) voltColors.amberPower else voltColors.cyanAccent,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "${priceCurrency.symbol} ${priceCurrency.label}",
          style = MaterialTheme.typography.labelMedium,
          color = if (priceCurrency == PriceCurrency.INR) voltColors.amberPower else voltColors.cyanAccent,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

data class CurveSeries(
  val label: String,
  val color: Color,
  val points: List<ChargeCurvePoint>,
)

@Composable
fun DcChargingCurveCanvas(
  seriesList: List<CurveSeries>,
  modifier: Modifier = Modifier,
) {
  val voltColors = LocalVoltColors.current
  val maxPower = (seriesList.flatMap { it.points }.maxOfOrNull { it.powerKw } ?: 350)
    .coerceAtLeast(100)
  val chartTopPower = ((maxPower + 49) / 50) * 50

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      seriesList.forEach { series ->
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(series.color),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = series.label,
            style = MaterialTheme.typography.bodySmall,
            color = voltColors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(10.dp))

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(180.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(voltColors.voidBackground.copy(alpha = 0.78f))
        .padding(12.dp),
    ) {
      Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
        val w = size.width
        val h = size.height
        val gridLines = 4
        for (i in 0..gridLines) {
          val y = h * (i.toFloat() / gridLines)
          drawLine(
            color = Color(0xFF2B303A),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        seriesList.forEach { series ->
          val pts = series.points.sortedBy { it.socPercent }
          if (pts.size >= 2) {
            val path = Path()
            val fillPath = Path()
            pts.forEachIndexed { idx, pt ->
              val x = ((pt.socPercent.coerceIn(0, 100)) / 100f) * w
              val y = h - ((pt.powerKw.toFloat() / chartTopPower.toFloat()).coerceIn(0f, 1f) * h)
              if (idx == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
              } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
              }
            }
            val lastX = ((pts.last().socPercent.coerceIn(0, 100)) / 100f) * w
            fillPath.lineTo(lastX, h)
            fillPath.close()

            if (seriesList.size == 1) {
              drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                  colors = listOf(series.color.copy(alpha = 0.28f), Color.Transparent),
                ),
              )
            }

            drawPath(
              path = path,
              color = series.color,
              style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
              ),
            )

            pts.forEach { pt ->
              val x = ((pt.socPercent.coerceIn(0, 100)) / 100f) * w
              val y = h - ((pt.powerKw.toFloat() / chartTopPower.toFloat()).coerceIn(0f, 1f) * h)
              drawCircle(
                color = series.color,
                radius = 3.5.dp.toPx(),
                center = Offset(x, y),
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("5% SoC", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
        Text("50% SoC", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
        Text("90% SoC (Peak ${chartTopPower}kW)", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
      }
    }
  }
}

@Composable
fun AnimatedSpecBar(
  label: String,
  valueText: String,
  fraction: Float,
  accentColor: Color,
  isLeader: Boolean = false,
) {
  val voltColors = LocalVoltColors.current
  val animatedFraction by animateFloatAsState(
    targetValue = fraction.coerceIn(0.05f, 1f),
    animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
    label = "spec_bar",
  )

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = voltColors.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (isLeader) {
          TelemetryPill(
            text = "BEST",
            accentColor = voltColors.emeraldWinner,
            modifier = Modifier.padding(end = 6.dp),
          )
        }
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelMedium,
          color = if (isLeader) voltColors.emeraldWinner else MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .clip(RoundedCornerShape(4.dp))
        .background(voltColors.voidBackground),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(animatedFraction)
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(
            Brush.horizontalGradient(
              colors = listOf(accentColor.copy(alpha = 0.65f), accentColor),
            ),
          ),
      )
    }
  }
}

@Composable
fun ComparisonDockBar(
  slots: List<ActiveEvConfig>,
  onOpenCompare: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val voltColors = LocalVoltColors.current
  AnimatedVisibility(
    visible = slots.isNotEmpty(),
    enter = slideInVertically { it } + fadeIn(),
    exit = slideOutVertically { it } + fadeOut(),
    modifier = modifier,
  ) {
    Surface(
      color = voltColors.elevatedSlate.copy(alpha = 0.96f),
      border = BorderStroke(1.dp, voltColors.redShadowGlow.copy(alpha = 0.50f)),
      shape = RoundedCornerShape(18.dp),
      shadowElevation = 0.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "COMPARE QUEUE (${slots.size}/3)",
            style = MaterialTheme.typography.labelSmall,
            color = voltColors.redShadowGlow,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = slots.joinToString(" • ") { "${it.vehicle.brand} ${it.vehicle.model}" },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Button(
          onClick = onOpenCompare,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (slots.size >= 2) voltColors.emeraldWinner else voltColors.redShadowGlow,
            contentColor = voltColors.voidBackground,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.testTag("dock_compare_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.CompareArrows,
            contentDescription = "Open comparison",
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (slots.size >= 2) "Compare" else "Pick +1",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

fun parseColorHex(hex: String, fallback: Color = Color(0xFFFF6B74)): Color =
  try {
    Color(android.graphics.Color.parseColor(hex))
  } catch (_: Exception) {
    fallback
  }
