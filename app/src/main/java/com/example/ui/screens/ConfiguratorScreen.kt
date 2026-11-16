package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.ActiveEvConfig
import com.example.domain.model.BatteryTier
import com.example.domain.model.CountryRegistry
import com.example.domain.model.LaunchStatus
import com.example.domain.model.PriceCurrency
import com.example.domain.model.RangeCycle
import com.example.domain.model.UnitFormatter
import com.example.domain.model.UnitSystem
import com.example.ui.components.CurveSeries
import com.example.ui.components.DcChargingCurveCanvas
import com.example.ui.components.EvVehicleArtwork
import com.example.ui.components.MetallicRedShadowBackdrop
import com.example.ui.components.TelemetryPill
import com.example.ui.components.UnitAndCycleBar
import com.example.ui.components.VoltGlassCard
import com.example.ui.components.parseColorHex
import com.example.ui.components.safeOpenExternalUrl
import com.example.ui.theme.LocalVoltColors

@Composable
fun ConfiguratorScreen(
  config: ActiveEvConfig,
  rangeCycle: RangeCycle,
  unitSystem: UnitSystem,
  priceCurrency: PriceCurrency = PriceCurrency.USD,
  onBack: () -> Unit,
  onSelectTrim: (String) -> Unit,
  onSelectBatteryTier: (BatteryTier) -> Unit,
  onSelectPaint: (String) -> Unit,
  onSelectWheel: (Int) -> Unit,
  onSelectInterior: (String) -> Unit,
  onCycleSelected: (RangeCycle) -> Unit,
  onToggleUnit: () -> Unit,
  onToggleCurrency: () -> Unit = {},
  onSaveToGarage: (String?) -> Unit,
  onAddToCompare: () -> Unit,
  onRenderInAiStudio: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val voltColors = LocalVoltColors.current
  val context = LocalContext.current
  val rawPaintColor = parseColorHex(config.paint.hexColor, voltColors.cyanAccent)
  val animatedPaintColor by animateColorAsState(
    targetValue = rawPaintColor,
    animationSpec = tween(420),
    label = "paint_glow",
  )

  var selectedSpecTab by remember { mutableIntStateOf(0) }
  var buildNotes by remember { mutableStateOf("") }
  val tabs = listOf(
    "Complete Dossier",
    "Deep Study",
    "Origin & Lifecycle",
    "Battery",
    "Charging",
    "Range & Aero",
    "Safety & ADAS",
    "Dimensions",
  )
  val lifecycle = config.vehicle.resolvedLifecycle()
  val deepStudies = remember(config.vehicle.id, config.trim.id) {
    config.vehicle.resolvedDeepStudy(config.trim)
  }
  val completeDossier = remember(config.vehicle.id, config.trim.id) {
    config.vehicle.resolvedCompleteDossier(config.trim)
  }

  MetallicRedShadowBackdrop(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Transparent),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("configurator_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Explore",
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }
          Column {
            Text(
              text = "${CountryRegistry.flagFor(config.vehicle.country)} ${config.vehicle.country.uppercase()} • ${config.vehicle.category.label.uppercase()}",
              style = MaterialTheme.typography.labelSmall,
              color = voltColors.cyanAccent,
            )
            Text(
              text = "${config.vehicle.brand} ${config.vehicle.model}",
              style = MaterialTheme.typography.headlineMedium,
            )
          }
        }
        val altCurrency = if (priceCurrency == PriceCurrency.USD) PriceCurrency.INR else PriceCurrency.USD
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = UnitFormatter.formatPrice(config.totalPriceUsd, priceCurrency),
            style = MaterialTheme.typography.titleLarge,
            color = voltColors.emeraldWinner,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = UnitFormatter.formatPrice(config.totalPriceUsd, altCurrency),
            style = MaterialTheme.typography.labelSmall,
            color = voltColors.textSecondary,
          )
        }
      }
    }

    // Coming Soon Unreleased Notice Banner (when applicable)
    if (config.vehicle.launchStatus == LaunchStatus.COMING_SOON) {
      item(key = "coming_soon_banner") {
        VoltGlassCard(
          borderColor = voltColors.orangeCrest,
          backgroundColor = voltColors.orangeCrest.copy(alpha = 0.12f),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = "Coming soon",
              tint = voltColors.orangeCrest,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "COMING SOON — NOT YET LAUNCHED OFFICIALLY",
              style = MaterialTheme.typography.labelLarge,
              color = voltColors.orangeCrest,
              fontWeight = FontWeight.Bold,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Timeline: ${config.vehicle.expectedLaunchWindow.ifBlank { "Expected ${config.vehicle.year}" }}. Figures reflect pre-production engineering specifications and manufacturer targets.",
            style = MaterialTheme.typography.bodySmall,
            color = voltColors.textSecondary,
          )
        }
      }
    }

    // Live Visual Cockpit Summary Card with Glossy Animated Paint Glow
    item {
      Surface(
        color = voltColors.carbonSurface,
        border = BorderStroke(1.dp, animatedPaintColor.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                colors = listOf(
                  Color.White.copy(alpha = 0.08f),
                  animatedPaintColor.copy(alpha = 0.20f),
                  voltColors.carbonSurface,
                ),
              ),
            )
            .padding(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            EvVehicleArtwork(
              vehicle = config.vehicle,
              tintHex = config.paint.hexColor,
              cornerRadius = 16.dp,
              modifier = Modifier
                .fillMaxWidth()
                .height(175.dp),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = config.trim.name,
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${config.paint.name} • ${config.wheel.name} • ${config.trim.batteryTier.label}",
                  style = MaterialTheme.typography.bodySmall,
                  color = voltColors.textSecondary,
                )
              }
              TelemetryPill(
                text = "${config.trim.battery.architectureVolts}V",
                accentColor = voltColors.amberPower,
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Factory,
                contentDescription = null,
                tint = voltColors.violetAccent,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Made in ${lifecycle.manufacturedLocation}",
                style = MaterialTheme.typography.labelSmall,
                color = voltColors.violetAccent,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              LiveStatBox(
                label = "${rangeCycle.label} Est.",
                value = UnitFormatter.formatDistance(config.effectiveRangeKm(rangeCycle), unitSystem),
                color = voltColors.emeraldWinner,
              )
              LiveStatBox(
                label = "Power",
                value = UnitFormatter.formatPower(config.trim.peakPowerKw, unitSystem),
                color = voltColors.cyanAccent,
              )
              LiveStatBox(
                label = "Fast Charge",
                value = "${config.trim.charging.tenToEightyMinutes} min",
                color = voltColors.amberPower,
              )
              LiveStatBox(
                label = "Top Speed",
                value = UnitFormatter.formatSpeed(config.trim.topSpeedKmh, unitSystem),
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        UnitAndCycleBar(
          rangeCycle = rangeCycle,
          unitSystem = unitSystem,
          priceCurrency = priceCurrency,
          onCycleSelected = onCycleSelected,
          onToggleUnit = onToggleUnit,
          onToggleCurrency = onToggleCurrency,
        )
        OutlinedButton(
          onClick = { safeOpenExternalUrl(context, config.vehicle.resolvedOfficialUrl()) },
          border = BorderStroke(1.dp, voltColors.cyanAccent.copy(alpha = 0.65f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = voltColors.cyanAccent),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .testTag("config_official_site_button"),
        ) {
          Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Visit ${config.vehicle.brand} Official Website for More Info",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    // Battery Pack Tier Switcher (Low-End, Mid-Range, High-End) & Drivetrain Selector
    item {
      VoltGlassCard {
        Text("BATTERY PACK TIER & POWERTRAIN", style = MaterialTheme.typography.labelSmall, color = voltColors.redShadowGlow)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BatteryTier.entries.forEach { tier ->
            val tierTrim = config.vehicle.trims.firstOrNull { it.batteryTier == tier }
            val active = config.trim.batteryTier == tier
            val tierAccent = when (tier) {
              BatteryTier.LOW_END -> voltColors.emeraldWinner
              BatteryTier.MID_RANGE -> voltColors.amberPower
              BatteryTier.HIGH_END -> voltColors.redShadowGlow
            }
            Surface(
              color = if (active) tierAccent.copy(alpha = 0.20f) else voltColors.voidBackground,
              border = BorderStroke(1.dp, if (active) tierAccent else voltColors.borderSubtle),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = tierTrim != null) { onSelectBatteryTier(tier) }
                .testTag("battery_tier_${tier.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = tier.shortLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) tierAccent else MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = tierTrim?.let { "${it.battery.usableKwh} kWh" } ?: "—",
                  style = MaterialTheme.typography.labelSmall,
                  color = voltColors.textSecondary,
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          config.vehicle.trims.forEach { trim ->
            val selected = trim.id == config.trim.id
            val tierColor = when (trim.batteryTier) {
              BatteryTier.LOW_END -> voltColors.emeraldWinner
              BatteryTier.MID_RANGE -> voltColors.amberPower
              BatteryTier.HIGH_END -> voltColors.redShadowGlow
            }
            Surface(
              color = if (selected) voltColors.redShadowGlow.copy(alpha = 0.14f) else voltColors.voidBackground,
              border = BorderStroke(
                1.dp,
                if (selected) voltColors.redShadowGlow else voltColors.borderSubtle,
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectTrim(trim.id) }
                .testTag("trim_option_${trim.id}"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    TelemetryPill(text = trim.batteryTier.shortLabel, accentColor = tierColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(trim.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                  }
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = "${trim.drivetrain} • ${trim.battery.usableKwh} kWh ${trim.battery.chemistry}",
                    style = MaterialTheme.typography.bodySmall,
                    color = voltColors.textSecondary,
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                  val altCurrency = if (priceCurrency == PriceCurrency.USD) PriceCurrency.INR else PriceCurrency.USD
                  Text(
                    text = UnitFormatter.formatPrice(trim.priceUsd, priceCurrency),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) voltColors.redShadowGlow else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = UnitFormatter.formatPrice(trim.priceUsd, altCurrency),
                    style = MaterialTheme.typography.labelSmall,
                    color = voltColors.textMuted,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Exterior Paint, Wheels & Interior Configurator
    item {
      VoltGlassCard {
        Text("EXTERIOR, WHEELS & INTERIOR", style = MaterialTheme.typography.labelSmall, color = voltColors.cyanAccent)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          config.vehicle.paints.forEach { paint ->
            val selected = paint.name == config.paint.name
            val swatch = parseColorHex(paint.hexColor)
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectPaint(paint.name) }
                .padding(4.dp)
                .testTag("paint_${paint.name}"),
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(swatch)
                  .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) voltColors.cyanAccent else voltColors.borderSubtle,
                    shape = CircleShape,
                  ),
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = paint.name.split(" ").first(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) voltColors.cyanAccent else voltColors.textSecondary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("WHEEL AERO PACKAGE", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          config.vehicle.wheels.forEach { wheel ->
            val selected = wheel.sizeInches == config.wheel.sizeInches
            Surface(
              color = if (selected) voltColors.emeraldWinner.copy(alpha = 0.16f) else voltColors.voidBackground,
              border = BorderStroke(
                1.dp,
                if (selected) voltColors.emeraldWinner else voltColors.borderSubtle,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectWheel(wheel.sizeInches) }
                .testTag("wheel_${wheel.sizeInches}"),
            ) {
              Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                  text = wheel.name,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) voltColors.emeraldWinner else MaterialTheme.colorScheme.onSurface,
                )
                val deltaPct = ((wheel.rangeMultiplier - 1.0) * 100).toInt()
                val rangeNote = if (deltaPct == 0) "Baseline Range" else if (deltaPct > 0) "+$deltaPct% Range" else "$deltaPct% Range"
                Text(
                  text = "$rangeNote • +${UnitFormatter.formatPrice(wheel.priceDeltaUsd, priceCurrency)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = voltColors.textSecondary,
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("CABIN & COCKPIT", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          config.vehicle.interiors.forEach { interior ->
            val selected = interior.name == config.interior.name
            Surface(
              color = if (selected) voltColors.cyanAccent.copy(alpha = 0.14f) else voltColors.voidBackground,
              border = BorderStroke(1.dp, if (selected) voltColors.cyanAccent else voltColors.borderSubtle),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectInterior(interior.name) },
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text("${interior.name} (${interior.seatingCapacity}-Seat)", style = MaterialTheme.typography.titleSmall)
                  Text(
                    text = if (interior.priceDeltaUsd == 0) "Included" else "+${UnitFormatter.formatPrice(interior.priceDeltaUsd, priceCurrency)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = voltColors.cyanAccent,
                  )
                }
                Text(interior.material, style = MaterialTheme.typography.bodySmall, color = voltColors.textSecondary)
                Text("${interior.displaySummary} • ${interior.audioSystem}", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
              }
            }
          }
        }
      }
    }

    // Engineering + Lifecycle Spec Tabs
    item {
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        tabs.forEachIndexed { idx, title ->
          val selected = selectedSpecTab == idx
          Surface(
            color = if (selected) voltColors.cyanAccent else voltColors.carbonSurface,
            border = BorderStroke(1.dp, if (selected) voltColors.cyanAccent else voltColors.borderSubtle),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .clickable { selectedSpecTab = idx }
              .testTag("spec_tab_$idx"),
          ) {
            Text(
              text = title,
              style = MaterialTheme.typography.labelLarge,
              color = if (selected) voltColors.voidBackground else voltColors.textSecondary,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
          }
        }
      }
    }

    item {
      AnimatedContent(
        targetState = selectedSpecTab,
        transitionSpec = {
          (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 18 })
            .togetherWith(fadeOut(tween(180)))
        },
        label = "spec_tab_anim",
      ) { tabIdx ->
        when (tabIdx) {
          0 -> VoltGlassCard(borderColor = voltColors.redShadowGlow.copy(alpha = 0.65f)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "COMPLETE TECHNICAL DOSSIER",
                style = MaterialTheme.typography.labelSmall,
                color = voltColors.redShadowGlow,
              )
              TelemetryPill(text = config.trim.batteryTier.shortLabel, accentColor = voltColors.cyanAccent)
            }
            Spacer(modifier = Modifier.height(10.dp))
            completeDossier.forEachIndexed { idx, (sectionTitle, sectionBody) ->
              LifecycleInfoBlock(
                icon = Icons.Filled.Engineering,
                tint = if (idx % 2 == 0) voltColors.redShadowGlow else voltColors.cyanAccent,
                title = sectionTitle,
                body = sectionBody,
              )
              Spacer(modifier = Modifier.height(8.dp))
            }
          }

          1 -> VoltGlassCard(borderColor = voltColors.orangeCrest.copy(alpha = 0.55f)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "DEEP EV ENGINEERING STUDY",
                style = MaterialTheme.typography.labelSmall,
                color = voltColors.orangeCrest,
              )
              TelemetryPill(text = "Beyond OEM Brochure", accentColor = voltColors.cyanAccent)
            }
            Spacer(modifier = Modifier.height(10.dp))
            deepStudies.forEachIndexed { idx, note ->
              LifecycleInfoBlock(
                icon = Icons.Filled.Engineering,
                tint = if (idx == 0) voltColors.orangeCrest else voltColors.cyanAccent,
                title = "Technical Analysis #${idx + 1}",
                body = note,
              )
              Spacer(modifier = Modifier.height(8.dp))
            }
          }

          2 -> VoltGlassCard(borderColor = voltColors.violetAccent.copy(alpha = 0.45f)) {
            Text("INVENTION, MANUFACTURING & COMPLETE LIFECYCLE", style = MaterialTheme.typography.labelSmall, color = voltColors.violetAccent)
            Spacer(modifier = Modifier.height(10.dp))

            LifecycleInfoBlock(
              icon = Icons.Filled.Science,
              tint = voltColors.cyanAccent,
              title = "Where Invented & Engineered",
              body = lifecycle.inventedLocation,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LifecycleInfoBlock(
              icon = Icons.Filled.Factory,
              tint = voltColors.emeraldWinner,
              title = "Where Made & Manufactured",
              body = lifecycle.manufacturedLocation,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LifecycleInfoBlock(
              icon = Icons.Filled.HistoryEdu,
              tint = voltColors.amberPower,
              title = "Planning & Concept Origin",
              body = lifecycle.planningAndConcept,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LifecycleInfoBlock(
              icon = Icons.Filled.AutoAwesome,
              tint = voltColors.violetAccent,
              title = "Start of Production & Updates",
              body = "${lifecycle.productionStart}\n\nEvolution: ${lifecycle.evolutionAndUpdates}",
            )
            Spacer(modifier = Modifier.height(8.dp))
            LifecycleInfoBlock(
              icon = Icons.Filled.Recycling,
              tint = voltColors.emeraldWinner,
              title = "End-of-Life, Second-Life & Recycling",
              body = lifecycle.endOfLifeAndRecycling,
            )

            if (lifecycle.timeline.isNotEmpty()) {
              Spacer(modifier = Modifier.height(12.dp))
              Text("CHRONOLOGICAL MILESTONES", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
              Spacer(modifier = Modifier.height(8.dp))
              lifecycle.timeline.forEach { milestone ->
                Row(
                  modifier = Modifier.padding(vertical = 5.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  TelemetryPill(
                    text = milestone.year,
                    accentColor = voltColors.cyanAccent,
                    modifier = Modifier.width(64.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = milestone.phase,
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = milestone.detail,
                      style = MaterialTheme.typography.bodySmall,
                      color = voltColors.textSecondary,
                    )
                  }
                }
              }
            }
          }

          3 -> VoltGlassCard {
            val b = config.trim.battery
            Text("BATTERY PACK ARCHITECTURE", style = MaterialTheme.typography.labelSmall, color = voltColors.cyanAccent)
            Spacer(modifier = Modifier.height(10.dp))
            SpecRow("Chemistry", b.chemistry)
            SpecRow("Cell Supplier", b.cellSupplier)
            SpecRow("Gross / Usable Capacity", "${b.grossKwh} / ${b.usableKwh} kWh")
            SpecRow("Voltage Architecture", "${b.architectureVolts} V")
            SpecRow("Cell Format", b.cellFormat)
            SpecRow("Module Layout", b.moduleLayout)
            SpecRow("Thermal Management", b.thermalManagement)
            SpecRow("Pack Warranty", b.warrantySummary)
          }

          4 -> VoltGlassCard {
            val c = config.trim.charging
            Text("DC & AC CHARGING TELEMETRY", style = MaterialTheme.typography.labelSmall, color = voltColors.amberPower)
            Spacer(modifier = Modifier.height(10.dp))
            DcChargingCurveCanvas(
              seriesList = listOf(
                CurveSeries(
                  label = "${config.vehicle.brand} ${config.vehicle.model} (${c.peakDcKw} kW Peak)",
                  color = voltColors.amberPower,
                  points = c.curvePoints,
                ),
              ),
            )
            Spacer(modifier = Modifier.height(12.dp))
            SpecRow("Peak Fast Charge", "${c.peakDcKw} kW")
            SpecRow("Average 10–80%", "${c.avgDcKw10To80} kW")
            SpecRow("10–80% Charge Time", "${c.tenToEightyMinutes} min")
            SpecRow("AC Onboard Charger", "${c.acOnboardKw} kW")
            SpecRow("Connector Standard", c.connectorStandard)
            SpecRow("Bidirectional V2L", c.bidirectionalV2L)
            SpecRow("V2H / V2G Support", if (c.bidirectionalV2H) "Supported" else "Not Fitted")
            SpecRow("Nav Pre-conditioning", if (c.preconditioningNav) "Automatic" else "Manual / None")
          }

          5 -> VoltGlassCard {
            val t = config.trim
            val r = t.range
            Text("RANGE CYCLES & AERODYNAMICS", style = MaterialTheme.typography.labelSmall, color = voltColors.emeraldWinner)
            Spacer(modifier = Modifier.height(10.dp))
            SpecRow("WLTP / IDC (Adjusted)", UnitFormatter.formatDistance(config.effectiveRangeKm(RangeCycle.WLTP), unitSystem))
            SpecRow("EPA (Adjusted)", UnitFormatter.formatDistance(config.effectiveRangeKm(RangeCycle.EPA), unitSystem))
            SpecRow("CLTC (Adjusted)", UnitFormatter.formatDistance(config.effectiveRangeKm(RangeCycle.CLTC), unitSystem))
            SpecRow("Real Highway Range", UnitFormatter.formatDistance(config.effectiveHighwayKm(), unitSystem))
            SpecRow("Energy Consumption", UnitFormatter.formatEfficiency(r.efficiencyWhPerKm, unitSystem))
            SpecRow("Drag Coefficient (Cd)", "${t.dragCoefficient}")
            SpecRow("Motor Architecture", t.motorType)
            SpecRow("Peak Output", UnitFormatter.formatPower(t.peakPowerKw, unitSystem))
            SpecRow("Peak Torque", UnitFormatter.formatTorque(t.torqueNm, unitSystem))
            SpecRow("Top Speed", UnitFormatter.formatSpeed(t.topSpeedKmh, unitSystem))
          }

          6 -> VoltGlassCard {
            val s = config.vehicle.safety
            Text("SAFETY & ADAS HARDWARE", style = MaterialTheme.typography.labelSmall, color = voltColors.cyanAccent)
            Spacer(modifier = Modifier.height(10.dp))
            SpecRow("Safety / Crash Rating", s.crashRatingSummary)
            SpecRow("Airbags", "${s.airbagCount}")
            SpecRow("Autonomy / Assist Tier", s.autonomousLevel)
            SpecRow("Compute Performance", "${s.computeTops} TOPS")
            SpecRow("Sensor / Safety Suite", s.adasHardware)
            SpecRow("Battery Armor", s.batteryProtection)
            Spacer(modifier = Modifier.height(10.dp))
            Text("ACTIVE SAFETY SYSTEMS", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
            Spacer(modifier = Modifier.height(6.dp))
            s.activeFeatures.forEach { feat ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 3.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Shield,
                  contentDescription = null,
                  tint = voltColors.emeraldWinner,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(feat, style = MaterialTheme.typography.bodySmall)
              }
            }
          }

          else -> VoltGlassCard {
            val d = config.vehicle.dimensions
            Text("DIMENSIONS, WEIGHT & CARGO", style = MaterialTheme.typography.labelSmall, color = voltColors.cyanAccent)
            Spacer(modifier = Modifier.height(10.dp))
            SpecRow("Length", UnitFormatter.formatLength(d.lengthMm, unitSystem))
            SpecRow("Width", UnitFormatter.formatLength(d.widthMm, unitSystem))
            SpecRow("Height", UnitFormatter.formatLength(d.heightMm, unitSystem))
            SpecRow("Wheelbase", UnitFormatter.formatLength(d.wheelbaseMm, unitSystem))
            SpecRow("Ground Clearance", UnitFormatter.formatLength(d.groundClearanceMm, unitSystem))
            SpecRow("Curb Weight", UnitFormatter.formatWeight(d.curbWeightKg, unitSystem))
            SpecRow("Cargo / Storage", UnitFormatter.formatVolume(d.cargoLiters, unitSystem))
            SpecRow("Front Trunk (Frunk)", if (d.frunkLiters > 0) UnitFormatter.formatVolume(d.frunkLiters, unitSystem) else "None")
            SpecRow("Turning Circle", "${d.turningCircleM} m")
            SpecRow("Max Towing / GCW", if (d.towingKg > 0) UnitFormatter.formatWeight(d.towingKg, unitSystem) else "Not Rated")
          }
        }
      }
    }

    // Actions
    item {
      VoltGlassCard {
        OutlinedTextField(
          value = buildNotes,
          onValueChange = { if (it.length <= 280) buildNotes = it },
          label = { Text("Build Notes (Optional)") },
          placeholder = { Text("e.g., Winter spec or fleet configuration") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { onSaveToGarage(buildNotes) },
            colors = ButtonDefaults.buttonColors(
              containerColor = voltColors.cyanAccent,
              contentColor = voltColors.voidBackground,
            ),
            modifier = Modifier.weight(1f).height(48.dp).testTag("save_to_garage_button"),
          ) {
            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save Build")
          }

          OutlinedButton(
            onClick = onAddToCompare,
            border = BorderStroke(1.dp, voltColors.emeraldWinner),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = voltColors.emeraldWinner),
            modifier = Modifier.weight(1f).height(48.dp).testTag("config_add_compare_button"),
          ) {
            Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("+ Compare")
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = onRenderInAiStudio,
          border = BorderStroke(1.dp, voltColors.amberPower),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = voltColors.amberPower),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("render_in_ai_studio_button"),
        ) {
          Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Visualize This Build in AI Studio")
        }
      }
    }
    }
  }
}

@Composable
private fun LifecycleInfoBlock(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  title: String,
  body: String,
) {
  val voltColors = LocalVoltColors.current
  Surface(
    color = voltColors.voidBackground.copy(alpha = 0.72f),
    border = BorderStroke(1.dp, voltColors.borderSubtle),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, color = tint)
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(body, style = MaterialTheme.typography.bodySmall, color = voltColors.textSecondary)
    }
  }
}

@Composable
private fun LiveStatBox(label: String, value: String, color: Color) {
  val voltColors = LocalVoltColors.current
  Column {
    Text(label, style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
    Spacer(modifier = Modifier.height(2.dp))
    Text(value, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun SpecRow(label: String, value: String) {
  val voltColors = LocalVoltColors.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = voltColors.textSecondary,
      modifier = Modifier.weight(0.44f),
    )
    Spacer(modifier = Modifier.width(10.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.weight(0.56f),
    )
  }
}
