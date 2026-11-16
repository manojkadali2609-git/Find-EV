package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AirportShuttle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.CountryRegistry
import com.example.domain.model.EvCategory
import com.example.domain.model.EvSegment
import com.example.domain.model.EvVehicle
import com.example.domain.model.LaunchStatus
import com.example.domain.model.PriceCurrency
import com.example.domain.model.RangeCycle
import com.example.domain.model.UnitFormatter
import com.example.domain.model.UnitSystem
import com.example.ui.components.EvVehicleArtwork
import com.example.ui.components.MetallicRedShadowBackdrop
import com.example.ui.components.TelemetryPill
import com.example.ui.components.UnitAndCycleBar
import com.example.ui.components.VoltGlassCard
import com.example.ui.components.VoltSpecLogoCrest
import com.example.ui.components.parseColorHex
import com.example.ui.components.safeOpenExternalUrl
import com.example.ui.theme.LocalVoltColors
import com.example.ui.viewmodel.CatalogFilterState
import com.example.ui.viewmodel.EvLookupUiState

@Composable
fun ExploreScreen(
  vehicles: List<EvVehicle>,
  availableCountries: List<Pair<String, Int>>,
  filterState: CatalogFilterState,
  rangeCycle: RangeCycle,
  unitSystem: UnitSystem,
  priceCurrency: PriceCurrency = PriceCurrency.USD,
  compareIds: Set<String>,
  evLookupUiState: EvLookupUiState,
  onSearchChange: (String) -> Unit,
  onCategorySelected: (EvCategory) -> Unit,
  onCountrySelected: (String) -> Unit,
  onToggleGroupByCountry: () -> Unit,
  onLaunchStatusSelected: (LaunchStatus?) -> Unit = {},
  onSegmentSelected: (EvSegment) -> Unit,
  onToggle800Volt: () -> Unit,
  onChemistrySelected: (String) -> Unit,
  onCycleSelected: (RangeCycle) -> Unit,
  onToggleUnit: () -> Unit,
  onToggleCurrency: () -> Unit = {},
  onOpenConfigurator: (EvVehicle) -> Unit,
  onToggleCompare: (EvVehicle) -> Unit,
  onLookupGlobalEv: (String) -> Unit,
  onResetLookup: () -> Unit,
) {
  val voltColors = LocalVoltColors.current
  var showLookupDialog by remember { mutableStateOf(false) }

  val groupedByCountry = remember(vehicles) {
    vehicles.groupBy { CountryRegistry.primaryCountry(it.country) }
      .toList()
      .sortedByDescending { it.second.size }
  }

  MetallicRedShadowBackdrop(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Transparent),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
    item(key = "hero_banner", contentType = "hero") {
      val spotlightEv = vehicles.firstOrNull()
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(182.dp)
          .clip(RoundedCornerShape(22.dp))
          .clickable { spotlightEv?.let(onOpenConfigurator) },
      ) {
        if (spotlightEv != null) {
          EvVehicleArtwork(
            vehicle = spotlightEv,
            cornerRadius = 22.dp,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.radialGradient(
                  colors = listOf(voltColors.redShadowGlow.copy(alpha = 0.25f), voltColors.carbonSurface, voltColors.voidBackground),
                ),
              ),
          )
        }
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.04f), Color.Transparent, voltColors.voidBackground.copy(alpha = 0.94f)),
              ),
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              VoltSpecLogoCrest(size = 28.dp)
              Spacer(modifier = Modifier.width(8.dp))
              TelemetryPill(text = "FIND EV • ${vehicles.size} WORLD EVs", accentColor = voltColors.orangeCrest)
            }
            Surface(
              color = voltColors.slateGlass.copy(alpha = 0.94f),
              border = BorderStroke(1.dp, voltColors.emeraldWinner.copy(alpha = 0.65f)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { showLookupDialog = true }
                .testTag("ai_ev_lookup_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.AutoAwesome,
                  contentDescription = "AI global EV lookup",
                  tint = voltColors.emeraldWinner,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "AI Add Any EV",
                  style = MaterialTheme.typography.labelSmall,
                  color = voltColors.emeraldWinner,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Cars, Bikes, Trucks, Lorries & Buses",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Deep specs beyond OEM brochures • India & global catalog • Coming Soon tracker.",
            style = MaterialTheme.typography.bodySmall,
            color = voltColors.textSecondary,
          )
        }
      }
    }

    item {
      OutlinedTextField(
        value = filterState.searchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text("Search any car, bike, lorry, bus, factory city, or country...", color = voltColors.textMuted) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "Search vehicles",
            tint = voltColors.cyanAccent,
          )
        },
        trailingIcon = {
          if (filterState.searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Clear search",
                tint = voltColors.textSecondary,
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = voltColors.carbonSurface,
          unfocusedContainerColor = voltColors.carbonSurface,
          focusedBorderColor = voltColors.cyanAccent,
          unfocusedBorderColor = voltColors.borderSubtle,
          focusedTextColor = MaterialTheme.colorScheme.onSurface,
          unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("explore_search_input"),
      )
    }

    item {
      UnitAndCycleBar(
        rangeCycle = rangeCycle,
        unitSystem = unitSystem,
        priceCurrency = priceCurrency,
        onCycleSelected = onCycleSelected,
        onToggleUnit = onToggleUnit,
        onToggleCurrency = onToggleCurrency,
      )
    }

    // Vehicle Category Selector (Cars, Bikes, Trucks, Lorries, Buses, Vans/Micro)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EvCategory.entries.forEach { cat ->
            val selected = filterState.category == cat
            FilterChip(
              selected = selected,
              onClick = { onCategorySelected(cat) },
              label = { Text(cat.label) },
              leadingIcon = {
                Icon(
                  imageVector = iconForCategory(cat),
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = voltColors.cyanAccent.copy(alpha = 0.2f),
                selectedLabelColor = voltColors.cyanAccent,
                selectedLeadingIconColor = voltColors.cyanAccent,
                containerColor = voltColors.carbonSurface,
                labelColor = voltColors.textSecondary,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = voltColors.borderSubtle,
                selectedBorderColor = voltColors.cyanAccent,
              ),
              modifier = Modifier.testTag("category_${cat.name.lowercase()}"),
            )
          }
        }

        // Country-Wise Split Chips
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = filterState.groupByCountry,
            onClick = onToggleGroupByCountry,
            label = { Text("Split by Country") },
            leadingIcon = {
              Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(15.dp))
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = voltColors.violetAccent.copy(alpha = 0.22f),
              selectedLabelColor = voltColors.violetAccent,
              selectedLeadingIconColor = voltColors.violetAccent,
              containerColor = voltColors.carbonSurface,
              labelColor = voltColors.textSecondary,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = filterState.groupByCountry,
              borderColor = voltColors.borderSubtle,
              selectedBorderColor = voltColors.violetAccent,
            ),
            modifier = Modifier.testTag("toggle_group_by_country"),
          )

          val allSelected = filterState.selectedCountry == "All Countries"
          FilterChip(
            selected = allSelected,
            onClick = { onCountrySelected("All Countries") },
            label = { Text("🌐 All Countries") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = voltColors.emeraldWinner.copy(alpha = 0.2f),
              selectedLabelColor = voltColors.emeraldWinner,
              containerColor = voltColors.carbonSurface,
              labelColor = voltColors.textSecondary,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = allSelected,
              borderColor = voltColors.borderSubtle,
              selectedBorderColor = voltColors.emeraldWinner,
            ),
          )

          availableCountries.forEach { (countryName, count) ->
            val selected = filterState.selectedCountry.equals(countryName, ignoreCase = true)
            val flag = CountryRegistry.flagFor(countryName)
            FilterChip(
              selected = selected,
              onClick = { onCountrySelected(if (selected) "All Countries" else countryName) },
              label = { Text("$flag $countryName ($count)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = voltColors.emeraldWinner.copy(alpha = 0.2f),
                selectedLabelColor = voltColors.emeraldWinner,
                containerColor = voltColors.carbonSurface,
                labelColor = voltColors.textSecondary,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = voltColors.borderSubtle,
                selectedBorderColor = voltColors.emeraldWinner,
              ),
              modifier = Modifier.testTag("country_chip_${countryName.lowercase().replace(" ", "_")}"),
            )
          }
        }

        // Launch Status & Voltage & Chemistry Quick Filters
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = filterState.launchStatusFilter == LaunchStatus.RELEASED,
            onClick = {
              onLaunchStatusSelected(if (filterState.launchStatusFilter == LaunchStatus.RELEASED) null else LaunchStatus.RELEASED)
            },
            label = { Text("Launched Now") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = voltColors.emeraldWinner.copy(alpha = 0.2f),
              selectedLabelColor = voltColors.emeraldWinner,
              containerColor = voltColors.carbonSurface,
              labelColor = voltColors.textSecondary,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = filterState.launchStatusFilter == LaunchStatus.RELEASED,
              borderColor = voltColors.borderSubtle,
              selectedBorderColor = voltColors.emeraldWinner,
            ),
          )
          FilterChip(
            selected = filterState.launchStatusFilter == LaunchStatus.COMING_SOON,
            onClick = {
              onLaunchStatusSelected(if (filterState.launchStatusFilter == LaunchStatus.COMING_SOON) null else LaunchStatus.COMING_SOON)
            },
            label = { Text("Coming Soon") },
            leadingIcon = {
              Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(15.dp))
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = voltColors.orangeCrest.copy(alpha = 0.22f),
              selectedLabelColor = voltColors.orangeCrest,
              selectedLeadingIconColor = voltColors.orangeCrest,
              containerColor = voltColors.carbonSurface,
              labelColor = voltColors.textSecondary,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = filterState.launchStatusFilter == LaunchStatus.COMING_SOON,
              borderColor = voltColors.borderSubtle,
              selectedBorderColor = voltColors.orangeCrest,
            ),
          )

          FilterChip(
            selected = filterState.only800Volt,
            onClick = onToggle800Volt,
            label = { Text("800V+ Ultra-Fast") },
            leadingIcon = {
              Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = voltColors.amberPower.copy(alpha = 0.2f),
              selectedLabelColor = voltColors.amberPower,
              selectedLeadingIconColor = voltColors.amberPower,
              containerColor = voltColors.carbonSurface,
              labelColor = voltColors.textSecondary,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = filterState.only800Volt,
              borderColor = voltColors.borderSubtle,
              selectedBorderColor = voltColors.amberPower,
            ),
          )

          listOf("All", "NMC", "LFP", "NCA").forEach { chem ->
            val selected = filterState.chemistryFilter == chem
            FilterChip(
              selected = selected,
              onClick = { onChemistrySelected(chem) },
              label = { Text(if (chem == "All") "All Chemistries" else chem) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = voltColors.cyanAccent.copy(alpha = 0.18f),
                selectedLabelColor = voltColors.cyanAccent,
                containerColor = voltColors.carbonSurface,
                labelColor = voltColors.textSecondary,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = voltColors.borderSubtle,
                selectedBorderColor = voltColors.cyanAccent,
              ),
            )
          }
        }
      }
    }

    if (vehicles.isEmpty()) {
      item(key = "empty_lookup_card", contentType = "empty_state") {
        VoltGlassCard {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Filled.ElectricCar,
              contentDescription = "No matching EVs",
              tint = voltColors.cyanAccent,
              modifier = Modifier.size(40.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Not in Local Filters — Fetch Any EV Worldwide",
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Use Find EV AI Lookup to synthesize specs, origin, factories, official site & Coming Soon status for any EV car, bike, truck, lorry, or bus.",
              style = MaterialTheme.typography.bodySmall,
              color = voltColors.textSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
              onClick = { showLookupDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = voltColors.cyanAccent,
                contentColor = voltColors.voidBackground,
              ),
            ) {
              Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Lookup \"${filterState.searchQuery.ifBlank { "Any EV" }}\"")
            }
          }
        }
      }
    } else if (filterState.groupByCountry) {
      groupedByCountry.forEach { (countryName, countryVehicles) ->
        item(key = "country_header_$countryName", contentType = "country_header") {
          CountrySectionHeader(
            countryName = countryName,
            vehicleCount = countryVehicles.size,
            modifier = Modifier.animateItem(),
          )
        }
        items(countryVehicles, key = { it.id }, contentType = { "ev_card" }) { ev ->
          EvCatalogCard(
            vehicle = ev,
            rangeCycle = rangeCycle,
            unitSystem = unitSystem,
            priceCurrency = priceCurrency,
            inCompare = ev.id in compareIds,
            onOpenConfigurator = { onOpenConfigurator(ev) },
            onToggleCompare = { onToggleCompare(ev) },
            modifier = Modifier.animateItem(),
          )
        }
      }
    } else {
      items(vehicles, key = { it.id }, contentType = { "ev_card" }) { ev ->
        EvCatalogCard(
          vehicle = ev,
          rangeCycle = rangeCycle,
          unitSystem = unitSystem,
          priceCurrency = priceCurrency,
          inCompare = ev.id in compareIds,
          onOpenConfigurator = { onOpenConfigurator(ev) },
          onToggleCompare = { onToggleCompare(ev) },
          modifier = Modifier.animateItem(),
        )
      }
    }
  }

  if (showLookupDialog) {
    AiEvLookupDialog(
      initialQuery = filterState.searchQuery,
      lookupState = evLookupUiState,
      onDismiss = {
        onResetLookup()
        showLookupDialog = false
      },
      onSearch = onLookupGlobalEv,
      onOpenVehicle = { vehicle ->
        onResetLookup()
        showLookupDialog = false
        onOpenConfigurator(vehicle)
      },
    )
  }
  }
}

@Composable
private fun CountrySectionHeader(
  countryName: String,
  vehicleCount: Int,
  modifier: Modifier = Modifier,
) {
  val voltColors = LocalVoltColors.current
  val flag = CountryRegistry.flagFor(countryName)
  Surface(
    color = voltColors.slateGlass.copy(alpha = 0.78f),
    border = BorderStroke(1.dp, voltColors.borderSubtle),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = flag, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = countryName,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      TelemetryPill(
        text = "$vehicleCount EV${if (vehicleCount == 1) "" else "s"}",
        accentColor = voltColors.violetAccent,
      )
    }
  }
}

@Composable
private fun EvCatalogCard(
  vehicle: EvVehicle,
  rangeCycle: RangeCycle,
  unitSystem: UnitSystem,
  priceCurrency: PriceCurrency,
  inCompare: Boolean,
  onOpenConfigurator: () -> Unit,
  onToggleCompare: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val voltColors = LocalVoltColors.current
  val context = LocalContext.current
  val flagshipTrim = vehicle.flagshipTrim()
  val lifecycle = vehicle.resolvedLifecycle()
  val accent = parseColorHex(vehicle.accentHex, voltColors.cyanAccent)
  val isComingSoon = vehicle.launchStatus == LaunchStatus.COMING_SOON
  val borderColor by animateColorAsState(
    targetValue = when {
      inCompare -> voltColors.emeraldWinner.copy(alpha = 0.78f)
      isComingSoon -> voltColors.orangeCrest.copy(alpha = 0.65f)
      else -> voltColors.borderSubtle
    },
    animationSpec = tween(260),
    label = "card_border",
  )
  val cardGloss = remember {
    Brush.verticalGradient(
      colorStops = arrayOf(
        0.0f to Color.White.copy(alpha = 0.08f),
        0.24f to Color.White.copy(alpha = 0.02f),
        1.0f to Color.Black.copy(alpha = 0.14f),
      ),
    )
  }
  val rangeKm = when (rangeCycle) {
    RangeCycle.WLTP -> flagshipTrim.range.wltpKm
    RangeCycle.EPA -> flagshipTrim.range.epaKm
    RangeCycle.CLTC -> flagshipTrim.range.cltcKm
  }

  Surface(
    color = voltColors.carbonSurface,
    border = BorderStroke(1.dp, borderColor),
    shape = RoundedCornerShape(18.dp),
    shadowElevation = 0.dp,
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable { onOpenConfigurator() }
      .testTag("ev_card_${vehicle.id}"),
  ) {
    Column(
      modifier = Modifier
        .background(cardGloss)
        .padding(16.dp),
    ) {
      if (isComingSoon) {
        Surface(
          color = voltColors.orangeCrest.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, voltColors.orangeCrest.copy(alpha = 0.6f)),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = "Coming Soon",
              tint = voltColors.orangeCrest,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "COMING SOON • NOT YET LAUNCHED OFFICIALLY (${vehicle.expectedLaunchWindow.ifBlank { "Expected ${vehicle.year}" }})",
              style = MaterialTheme.typography.labelSmall,
              color = voltColors.orangeCrest,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accent),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${CountryRegistry.flagFor(vehicle.country)} ${vehicle.country.uppercase()} • ${vehicle.category.label.uppercase()}",
              style = MaterialTheme.typography.labelSmall,
              color = voltColors.textMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (vehicle.isAiGenerated) {
              Spacer(modifier = Modifier.width(6.dp))
              TelemetryPill(text = "AI", accentColor = voltColors.emeraldWinner)
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${vehicle.brand} ${vehicle.model}",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${flagshipTrim.name} • ${vehicle.trims.size} trim${if (vehicle.trims.size > 1) "s" else ""}",
            style = MaterialTheme.typography.bodySmall,
            color = accent,
          )
        }

        Column(horizontalAlignment = Alignment.End) {
          val altCurrency = if (priceCurrency == PriceCurrency.USD) PriceCurrency.INR else PriceCurrency.USD
          Text(
            text = UnitFormatter.formatPrice(flagshipTrim.priceUsd, priceCurrency),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = UnitFormatter.formatPrice(flagshipTrim.priceUsd, altCurrency),
            style = MaterialTheme.typography.labelSmall,
            color = voltColors.textMuted,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Surface(
            color = if (inCompare) voltColors.emeraldWinner.copy(alpha = 0.2f) else voltColors.slateGlass,
            border = BorderStroke(
              1.dp,
              if (inCompare) voltColors.emeraldWinner else voltColors.borderSubtle,
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .clickable { onToggleCompare() }
              .testTag("compare_toggle_${vehicle.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = if (inCompare) Icons.Filled.Check else Icons.Filled.Add,
                contentDescription = if (inCompare) "In Compare" else "Add to Compare",
                tint = if (inCompare) voltColors.emeraldWinner else voltColors.cyanAccent,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (inCompare) "Added" else "Compare",
                style = MaterialTheme.typography.labelSmall,
                color = if (inCompare) voltColors.emeraldWinner else voltColors.cyanAccent,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = vehicle.tagline,
        style = MaterialTheme.typography.bodySmall,
        color = voltColors.textSecondary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(
            imageVector = Icons.Filled.Factory,
            contentDescription = "Manufacturing plant",
            tint = voltColors.violetAccent,
            modifier = Modifier.size(13.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "Made in ${lifecycle.manufacturedLocation}",
            style = MaterialTheme.typography.labelSmall,
            color = voltColors.violetAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          color = voltColors.cyanAccent.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, voltColors.cyanAccent.copy(alpha = 0.45f)),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { safeOpenExternalUrl(context, vehicle.resolvedOfficialUrl()) }
            .testTag("official_site_chip_${vehicle.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Official Site",
              style = MaterialTheme.typography.labelSmall,
              color = voltColors.cyanAccent,
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
              imageVector = Icons.Filled.OpenInNew,
              contentDescription = "Open official site",
              tint = voltColors.cyanAccent,
              modifier = Modifier.size(12.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      Box(
        modifier = Modifier.fillMaxWidth(),
      ) {
        EvVehicleArtwork(
          vehicle = vehicle,
          cornerRadius = 14.dp,
          modifier = Modifier
            .fillMaxWidth()
            .height(152.dp),
        )
        TelemetryPill(
          text = "Low-End • Mid-Range • High-End Packs",
          accentColor = voltColors.redShadowGlow,
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(8.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        TelemetryPill(
          text = "${flagshipTrim.battery.architectureVolts}V",
          accentColor = if (flagshipTrim.battery.architectureVolts >= 800) voltColors.amberPower else voltColors.textSecondary,
        )
        TelemetryPill(
          text = flagshipTrim.battery.chemistry,
          accentColor = voltColors.cyanAccent,
        )
        TelemetryPill(
          text = "${flagshipTrim.charging.tenToEightyMinutes}m Fast Charge",
          accentColor = voltColors.emeraldWinner,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(voltColors.voidBackground.copy(alpha = 0.65f))
          .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        MetricMini("${rangeCycle.label} Range", UnitFormatter.formatDistance(rangeKm, unitSystem), voltColors.emeraldWinner)
        MetricMini("Peak Charge", "${flagshipTrim.charging.peakDcKw} kW", voltColors.amberPower)
        MetricMini("Battery", "${flagshipTrim.battery.usableKwh} kWh", voltColors.cyanAccent)
        MetricMini("Top Speed", UnitFormatter.formatSpeed(flagshipTrim.topSpeedKmh, unitSystem), MaterialTheme.colorScheme.onSurface)
      }
    }
  }
}

private fun iconForCategory(cat: EvCategory): ImageVector = when (cat) {
  EvCategory.ALL -> Icons.Filled.Public
  EvCategory.CAR -> Icons.Filled.DirectionsCar
  EvCategory.MOTORCYCLE_BIKE -> Icons.Filled.TwoWheeler
  EvCategory.PICKUP_TRUCK -> Icons.Filled.LocalShipping
  EvCategory.HEAVY_LORRY -> Icons.Filled.LocalShipping
  EvCategory.BUS -> Icons.Filled.DirectionsBus
  EvCategory.VAN_MICRO -> Icons.Filled.AirportShuttle
}

@Composable
private fun MetricMini(label: String, value: String, valueColor: Color) {
  val voltColors = LocalVoltColors.current
  Column {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium,
      color = valueColor,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun AiEvLookupDialog(
  initialQuery: String,
  lookupState: EvLookupUiState,
  onDismiss: () -> Unit,
  onSearch: (String) -> Unit,
  onOpenVehicle: (EvVehicle) -> Unit,
) {
  val voltColors = LocalVoltColors.current
  var query by remember { mutableStateOf(initialQuery) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = voltColors.carbonSurface,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = voltColors.cyanAccent)
        Spacer(modifier = Modifier.width(8.dp))
        Text("AI Lookup: Any EV Worldwide", style = MaterialTheme.typography.titleLarge)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Search any electric car, motorcycle, scooter, pickup truck, heavy lorry, or bus worldwide (e.g., Zeekr 001, Stark VARG, Scania 45R Electric, BYD K9 Bus, Tata Tiago.ev, LiveWire S2).",
          style = MaterialTheme.typography.bodySmall,
          color = voltColors.textSecondary,
        )
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          label = { Text("Vehicle Make & Model") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("ai_lookup_input"),
        )
        AnimatedVisibility(
          visible = lookupState is EvLookupUiState.Loading,
          enter = fadeIn() + expandVertically(),
          exit = fadeOut() + shrinkVertically(),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = voltColors.cyanAccent)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Synthesizing full specs, factory plants & lifecycle...", style = MaterialTheme.typography.bodySmall)
          }
        }
        if (lookupState is EvLookupUiState.Error) {
          Text(
            text = lookupState.message,
            style = MaterialTheme.typography.bodySmall,
            color = voltColors.crimsonAlert,
          )
        }
        if (lookupState is EvLookupUiState.Success) {
          val found = lookupState.vehicle
          val foundContext = LocalContext.current
          val isSoon = found.launchStatus == LaunchStatus.COMING_SOON
          Surface(
            color = if (isSoon) voltColors.orangeCrest.copy(alpha = 0.14f) else voltColors.emeraldWinner.copy(alpha = 0.12f),
            border = BorderStroke(
              1.dp,
              if (isSoon) voltColors.orangeCrest.copy(alpha = 0.55f) else voltColors.emeraldWinner.copy(alpha = 0.45f),
            ),
            shape = RoundedCornerShape(12.dp),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              if (isSoon) {
                TelemetryPill(
                  text = "COMING SOON • NOT YET LAUNCHED OFFICIALLY",
                  accentColor = voltColors.orangeCrest,
                )
                Spacer(modifier = Modifier.height(6.dp))
              }
              Text(
                text = "Added: ${CountryRegistry.flagFor(found.country)} ${found.brand} ${found.model}",
                style = MaterialTheme.typography.titleSmall,
                color = if (isSoon) voltColors.orangeCrest else voltColors.emeraldWinner,
              )
              Text(
                text = "${found.category.label} • ${found.resolvedLifecycle().manufacturedLocation}",
                style = MaterialTheme.typography.labelSmall,
                color = voltColors.cyanAccent,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = found.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textSecondary,
              )
              Spacer(modifier = Modifier.height(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = { onOpenVehicle(found) },
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Filled.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Specs & Study")
                }
                OutlinedButton(
                  onClick = { safeOpenExternalUrl(foundContext, found.resolvedOfficialUrl()) },
                ) {
                  Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSearch(query) },
        enabled = query.isNotBlank() && lookupState !is EvLookupUiState.Loading,
        colors = ButtonDefaults.buttonColors(
          containerColor = voltColors.cyanAccent,
          contentColor = voltColors.voidBackground,
        ),
      ) {
        Text("Fetch Full Specs")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Close")
      }
    },
  )
}
