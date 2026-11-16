package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ActiveEvConfig
import com.example.domain.model.BatteryTier
import com.example.domain.model.CountryRegistry
import com.example.domain.model.EvCategory
import com.example.domain.model.EvVehicle
import com.example.domain.model.LaunchStatus
import com.example.domain.model.PriceCurrency
import com.example.domain.model.RangeCycle
import com.example.domain.model.UnitFormatter
import com.example.domain.model.UnitSystem
import com.example.ui.components.AnimatedSpecBar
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
import com.example.ui.viewmodel.AiTextUiState
import com.example.ui.viewmodel.EvLookupUiState
import com.example.ui.viewmodel.VoltSpecViewModel

private data class CompareMetricRow(
  val label: String,
  val values: List<String>,
  val winnerIndex: Int? = null,
)

@Composable
fun CompareScreen(
  slots: List<ActiveEvConfig>,
  allVehicles: List<EvVehicle>,
  rangeCycle: RangeCycle,
  unitSystem: UnitSystem,
  priceCurrency: PriceCurrency = PriceCurrency.USD,
  differencesOnly: Boolean,
  compareVerdictState: AiTextUiState,
  evLookupUiState: EvLookupUiState = EvLookupUiState.Idle,
  onCycleSelected: (RangeCycle) -> Unit,
  onToggleUnit: () -> Unit,
  onToggleCurrency: () -> Unit = {},
  onToggleDifferencesOnly: (Boolean) -> Unit,
  onSetSlot: (Int, ActiveEvConfig) -> Unit,
  onSetSlotBatteryTier: (Int, BatteryTier) -> Unit = { _, _ -> },
  onRemoveSlot: (Int) -> Unit,
  onSaveComparison: () -> Unit,
  onGenerateAiVerdict: () -> Unit,
  onLookupAndAddToCompare: (String, Int) -> Unit = { _, _ -> },
  onResetLookup: () -> Unit = {},
  onOpenConfigurator: (EvVehicle) -> Unit,
) {
  val voltColors = LocalVoltColors.current
  val context = LocalContext.current
  val slotColors = listOf(voltColors.cyanAccent, voltColors.emeraldWinner, voltColors.amberPower)
  var pickerTargetIndex by remember { mutableStateOf<Int?>(null) }

  val expandedSections = remember {
    mutableStateMapOf(
      "Origin, Manufacturing & Lifecycle" to true,
      "Range & Efficiency" to true,
      "Battery Pack & Chemistry" to true,
      "Charging Speeds & Standards" to true,
      "Powertrain & Performance" to true,
      "Safety & ADAS" to true,
      "Dimensions, Weight & Cargo" to true,
    )
  }

  MetallicRedShadowBackdrop(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Transparent),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("COMPARE MATRIX", style = MaterialTheme.typography.labelSmall, color = voltColors.cyanAccent)
          Text(
            text = "Side-by-Side EV Analysis",
            style = MaterialTheme.typography.headlineMedium,
          )
        }
        if (slots.size >= 2) {
          OutlinedButton(
            onClick = onSaveComparison,
            border = BorderStroke(1.dp, voltColors.emeraldWinner),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = voltColors.emeraldWinner),
            modifier = Modifier.height(44.dp).testTag("save_comparison_button"),
          ) {
            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save")
          }
        }
      }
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

    // 2-3 Slot Selector Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        for (idx in 0 until 3) {
          val cfg = slots.getOrNull(idx)
          val slotColor = slotColors[idx]
          if (cfg != null) {
            Surface(
              color = voltColors.carbonSurface,
              border = BorderStroke(1.dp, slotColor.copy(alpha = 0.55f)),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("compare_slot_$idx"),
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = CountryRegistry.flagFor(cfg.vehicle.country),
                    style = MaterialTheme.typography.bodySmall,
                  )
                  Row {
                    IconButton(
                      onClick = { pickerTargetIndex = idx },
                      modifier = Modifier.size(28.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = "Swap vehicle ${idx + 1}",
                        tint = slotColor,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    IconButton(
                      onClick = { onRemoveSlot(idx) },
                      modifier = Modifier.size(28.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Remove vehicle ${idx + 1}",
                        tint = voltColors.textMuted,
                        modifier = Modifier.size(15.dp),
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                EvVehicleArtwork(
                  vehicle = cfg.vehicle,
                  tintHex = cfg.paint.hexColor,
                  cornerRadius = 10.dp,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clickable { onOpenConfigurator(cfg.vehicle) },
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "${cfg.vehicle.brand} ${cfg.vehicle.model}",
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.clickable { onOpenConfigurator(cfg.vehicle) },
                )
                Text(
                  text = cfg.trim.name,
                  style = MaterialTheme.typography.labelSmall,
                  color = slotColor,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  BatteryTier.entries.forEach { tier ->
                    val isSelectedTier = cfg.trim.batteryTier == tier
                    val shortTag = when (tier) {
                      BatteryTier.LOW_END -> "Low"
                      BatteryTier.MID_RANGE -> "Mid"
                      BatteryTier.HIGH_END -> "High"
                    }
                    Surface(
                      color = if (isSelectedTier) slotColor.copy(alpha = 0.24f) else voltColors.voidBackground,
                      border = BorderStroke(1.dp, if (isSelectedTier) slotColor else voltColors.borderSubtle),
                      shape = RoundedCornerShape(6.dp),
                      modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onSetSlotBatteryTier(idx, tier) }
                        .testTag("compare_slot_${idx}_tier_${shortTag.lowercase()}"),
                    ) {
                      Text(
                        text = shortTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelectedTier) slotColor else voltColors.textMuted,
                        fontWeight = if (isSelectedTier) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 3.dp, horizontal = 4.dp),
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = if (cfg.vehicle.launchStatus == LaunchStatus.COMING_SOON) {
                    "Coming Soon"
                  } else {
                    "${cfg.trim.battery.usableKwh} kWh • ${UnitFormatter.formatPrice(cfg.totalPriceUsd, priceCurrency)}"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (cfg.vehicle.launchStatus == LaunchStatus.COMING_SOON) voltColors.orangeCrest else voltColors.textMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { safeOpenExternalUrl(context, cfg.vehicle.resolvedOfficialUrl()) }
                    .padding(vertical = 2.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.OpenInNew,
                    contentDescription = "Open official site",
                    tint = voltColors.cyanAccent,
                    modifier = Modifier.size(12.dp),
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = "Official Site",
                    style = MaterialTheme.typography.labelSmall,
                    color = voltColors.cyanAccent,
                  )
                }
              }
            }
          } else {
            Surface(
              color = voltColors.voidBackground,
              border = BorderStroke(1.dp, voltColors.borderSubtle),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .height(106.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { pickerTargetIndex = slots.size }
                .testTag("add_compare_slot_$idx"),
            ) {
              Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(Icons.Filled.Add, contentDescription = "Add EV to slot", tint = voltColors.cyanAccent)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Add EV", style = MaterialTheme.typography.labelSmall, color = voltColors.cyanAccent)
              }
            }
          }
        }
      }
    }

    if (slots.size < 2) {
      item {
        VoltGlassCard {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Filled.CompareArrows,
              contentDescription = null,
              tint = voltColors.cyanAccent,
              modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.compare_empty_title),
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.compare_empty_body),
              style = MaterialTheme.typography.bodySmall,
              color = voltColors.textSecondary,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = { pickerTargetIndex = slots.size },
              colors = ButtonDefaults.buttonColors(
                containerColor = voltColors.cyanAccent,
                contentColor = voltColors.voidBackground,
              ),
              modifier = Modifier.testTag("empty_compare_pick_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Select EV #${slots.size + 1}")
            }
          }
        }
      }
    } else {
      // AI Engineering Verdict Card (Streaming)
      item {
        VoltGlassCard(
          borderColor = voltColors.violetAccent.copy(alpha = 0.55f),
          modifier = Modifier.animateContentSize(spring()),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("AI ENGINEERING VERDICT", style = MaterialTheme.typography.labelSmall, color = voltColors.violetAccent)
              Text(
                text = "Live Battery, Charging & Heritage Analysis",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Button(
              onClick = onGenerateAiVerdict,
              enabled = compareVerdictState !is AiTextUiState.Loading && compareVerdictState !is AiTextUiState.Streaming,
              colors = ButtonDefaults.buttonColors(
                containerColor = voltColors.violetAccent,
                contentColor = voltColors.voidBackground,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("ai_compare_verdict_button"),
            ) {
              if (compareVerdictState is AiTextUiState.Loading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  color = voltColors.voidBackground,
                  strokeWidth = 2.dp,
                )
              } else {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
              }
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = when (compareVerdictState) {
                  is AiTextUiState.Idle -> "Analyze"
                  is AiTextUiState.Loading -> "Thinking"
                  is AiTextUiState.Streaming -> "Streaming"
                  else -> "Refresh"
                },
                fontWeight = FontWeight.Bold,
              )
            }
          }

          when (compareVerdictState) {
            is AiTextUiState.Idle -> {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Tap Analyze for a real-time Gemini engineering breakdown comparing chemistry durability, 10–80% DC plateau, factory heritage, and value.",
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textSecondary,
              )
            }
            is AiTextUiState.Loading -> {
              Spacer(modifier = Modifier.height(10.dp))
              Text("Evaluating telemetry curves and specifications...", style = MaterialTheme.typography.bodySmall, color = voltColors.cyanAccent)
            }
            is AiTextUiState.Streaming -> {
              Spacer(modifier = Modifier.height(10.dp))
              Text(compareVerdictState.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
            is AiTextUiState.Success -> {
              Spacer(modifier = Modifier.height(10.dp))
              Text(compareVerdictState.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
            is AiTextUiState.Error -> {
              Spacer(modifier = Modifier.height(8.dp))
              Text(compareVerdictState.message, style = MaterialTheme.typography.bodySmall, color = voltColors.crimsonAlert)
            }
          }
        }
      }

      // Differences Only Toggle
      item {
        Surface(
          color = voltColors.carbonSurface,
          border = BorderStroke(1.dp, voltColors.borderSubtle),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("Highlight Differences Only", style = MaterialTheme.typography.titleSmall)
              Text(
                "Hide identical specs across selected EVs",
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textMuted,
              )
            }
            Switch(
              checked = differencesOnly,
              onCheckedChange = onToggleDifferencesOnly,
              colors = SwitchDefaults.colors(
                checkedThumbColor = voltColors.voidBackground,
                checkedTrackColor = voltColors.cyanAccent,
              ),
              modifier = Modifier.testTag("differences_only_switch"),
            )
          }
        }
      }

      // Overlaid DC Charging Curves
      item {
        VoltGlassCard {
          Text("DC CHARGING CURVE OVERLAY", style = MaterialTheme.typography.labelSmall, color = voltColors.amberPower)
          Spacer(modifier = Modifier.height(8.dp))
          DcChargingCurveCanvas(
            seriesList = slots.mapIndexed { idx, cfg ->
              CurveSeries(
                label = "${cfg.vehicle.brand} ${cfg.vehicle.model}",
                color = slotColors[idx],
                points = cfg.trim.charging.curvePoints,
              )
            },
          )
        }
      }

      // Visual Bar Benchmarks
      item {
        VoltGlassCard {
          Text("HEAD-TO-HEAD BENCHMARKS", style = MaterialTheme.typography.labelSmall, color = voltColors.emeraldWinner)
          Spacer(modifier = Modifier.height(10.dp))

          val ranges = slots.map { it.effectiveRangeKm(rangeCycle) }
          val maxRange = (ranges.maxOrNull() ?: 1).coerceAtLeast(1)
          Text("${rangeCycle.label} Range", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
          Spacer(modifier = Modifier.height(6.dp))
          slots.forEachIndexed { idx, cfg ->
            AnimatedSpecBar(
              label = "${cfg.vehicle.brand} ${cfg.vehicle.model}",
              valueText = UnitFormatter.formatDistance(ranges[idx], unitSystem),
              fraction = ranges[idx].toFloat() / maxRange.toFloat(),
              accentColor = slotColors[idx],
              isLeader = ranges[idx] == maxRange,
            )
            Spacer(modifier = Modifier.height(8.dp))
          }

          Spacer(modifier = Modifier.height(6.dp))
          val peakDcs = slots.map { it.trim.charging.peakDcKw }
          val maxDc = (peakDcs.maxOrNull() ?: 1).coerceAtLeast(1)
          Text("Peak Fast Charging Power", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
          Spacer(modifier = Modifier.height(6.dp))
          slots.forEachIndexed { idx, cfg ->
            AnimatedSpecBar(
              label = "${cfg.vehicle.brand} ${cfg.vehicle.model}",
              valueText = "${peakDcs[idx]} kW",
              fraction = peakDcs[idx].toFloat() / maxDc.toFloat(),
              accentColor = slotColors[idx],
              isLeader = peakDcs[idx] == maxDc,
            )
            Spacer(modifier = Modifier.height(8.dp))
          }
        }
      }

      // Categorized Side-by-Side Matrix Sections
      val sections = buildCompareSections(slots, rangeCycle, unitSystem, priceCurrency)
      sections.forEach { (sectionTitle, rows) ->
        val filteredRows = if (differencesOnly) {
          rows.filter { it.values.distinct().size > 1 }
        } else {
          rows
        }
        if (filteredRows.isNotEmpty()) {
          item(key = "section_$sectionTitle") {
            val isExpanded = expandedSections[sectionTitle] ?: true
            VoltGlassCard {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { expandedSections[sectionTitle] = !isExpanded }
                  .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = sectionTitle.uppercase(),
                  style = MaterialTheme.typography.labelMedium,
                  color = voltColors.cyanAccent,
                  fontWeight = FontWeight.Bold,
                )
                Icon(
                  imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                  contentDescription = "Toggle $sectionTitle",
                  tint = voltColors.textSecondary,
                )
              }

              AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(spring()),
                exit = fadeOut() + shrinkVertically(),
              ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                  filteredRows.forEachIndexed { rowIdx, row ->
                    if (rowIdx > 0) {
                      Box(
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(1.dp)
                          .background(voltColors.borderSubtle.copy(alpha = 0.5f)),
                      )
                    }
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                      Text(
                        text = row.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = voltColors.textMuted,
                      )
                      Spacer(modifier = Modifier.height(4.dp))
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        row.values.forEachIndexed { colIdx, value ->
                          val isWinner = row.winnerIndex == colIdx && row.values.distinct().size > 1
                          Surface(
                            color = if (isWinner) voltColors.emeraldWinner.copy(alpha = 0.12f) else voltColors.voidBackground.copy(alpha = 0.55f),
                            border = BorderStroke(
                              1.dp,
                              if (isWinner) voltColors.emeraldWinner.copy(alpha = 0.5f) else Color.Transparent,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                          ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                              Text(
                                text = value,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isWinner) voltColors.emeraldWinner else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal,
                              )
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
  }

  pickerTargetIndex?.let { targetIndex ->
    CompareSlotPickerDialog(
      allVehicles = allVehicles,
      slotNumber = targetIndex + 1,
      priceCurrency = priceCurrency,
      lookupUiState = evLookupUiState,
      onDismiss = {
        onResetLookup()
        pickerTargetIndex = null
      },
      onSelected = { chosenConfig ->
        onSetSlot(targetIndex, chosenConfig)
        onResetLookup()
        pickerTargetIndex = null
      },
      onAiLookupAndAdd = { query ->
        onLookupAndAddToCompare(query, targetIndex)
      },
    )
  }
}

private fun buildCompareSections(
  slots: List<ActiveEvConfig>,
  rangeCycle: RangeCycle,
  unitSystem: UnitSystem,
  priceCurrency: PriceCurrency,
): List<Pair<String, List<CompareMetricRow>>> {
  fun maxIdx(values: List<Double>): Int? {
    val max = values.maxOrNull() ?: return null
    return if (values.count { it == max } == values.size) null else values.indexOf(max)
  }

  fun minIdx(values: List<Double>): Int? {
    val min = values.minOrNull() ?: return null
    return if (values.count { it == min } == values.size) null else values.indexOf(min)
  }

  val originSection = "Origin, Launch Status & Lifecycle" to listOf(
    CompareMetricRow("Launch Status", slots.map {
      if (it.vehicle.launchStatus == LaunchStatus.COMING_SOON) {
        "Coming Soon (${it.vehicle.expectedLaunchWindow.ifBlank { "Not Yet Launched" }})"
      } else {
        "Released (${it.vehicle.year})"
      }
    }),
    CompareMetricRow("Official Manufacturer Site", slots.map { it.vehicle.resolvedOfficialUrl() }),
    CompareMetricRow("Vehicle Category", slots.map { it.vehicle.category.label }),
    CompareMetricRow("Country of Origin", slots.map { "${CountryRegistry.flagFor(it.vehicle.country)} ${it.vehicle.country}" }),
    CompareMetricRow("Where Invented", slots.map { it.vehicle.resolvedLifecycle().inventedLocation }),
    CompareMetricRow("Manufacturing Plant", slots.map { it.vehicle.resolvedLifecycle().manufacturedLocation }),
    CompareMetricRow("Production Start", slots.map { it.vehicle.resolvedLifecycle().productionStart }),
    CompareMetricRow("End-of-Life & Recycling", slots.map { it.vehicle.resolvedLifecycle().endOfLifeAndRecycling }),
  )

  val rangeSection = "Range & Efficiency" to listOf(
    CompareMetricRow(
      label = "${rangeCycle.label} Range (Configured Wheels)",
      values = slots.map { UnitFormatter.formatDistance(it.effectiveRangeKm(rangeCycle), unitSystem) },
      winnerIndex = maxIdx(slots.map { it.effectiveRangeKm(rangeCycle).toDouble() }),
    ),
    CompareMetricRow(
      label = "WLTP / EPA / CLTC",
      values = slots.map {
        "${UnitFormatter.formatDistance(it.effectiveRangeKm(RangeCycle.WLTP), unitSystem)} / " +
          "${UnitFormatter.formatDistance(it.effectiveRangeKm(RangeCycle.EPA), unitSystem)} / " +
          UnitFormatter.formatDistance(it.effectiveRangeKm(RangeCycle.CLTC), unitSystem)
      },
    ),
    CompareMetricRow(
      label = "Real-World Highway",
      values = slots.map { UnitFormatter.formatDistance(it.effectiveHighwayKm(), unitSystem) },
      winnerIndex = maxIdx(slots.map { it.effectiveHighwayKm().toDouble() }),
    ),
    CompareMetricRow(
      label = "Efficiency",
      values = slots.map { UnitFormatter.formatEfficiency(it.trim.range.efficiencyWhPerKm, unitSystem) },
      winnerIndex = minIdx(slots.map { it.trim.range.efficiencyWhPerKm.toDouble() }),
    ),
  )

  val batterySection = "Battery Pack & Chemistry" to listOf(
    CompareMetricRow("Chemistry", slots.map { it.trim.battery.chemistry }),
    CompareMetricRow("Cell Supplier & Format", slots.map { "${it.trim.battery.cellSupplier} • ${it.trim.battery.cellFormat}" }),
    CompareMetricRow(
      label = "Usable / Gross Capacity",
      values = slots.map { "${it.trim.battery.usableKwh} / ${it.trim.battery.grossKwh} kWh" },
      winnerIndex = maxIdx(slots.map { it.trim.battery.usableKwh }),
    ),
    CompareMetricRow(
      label = "Voltage Architecture",
      values = slots.map { "${it.trim.battery.architectureVolts} V" },
      winnerIndex = maxIdx(slots.map { it.trim.battery.architectureVolts.toDouble() }),
    ),
    CompareMetricRow("Thermal System", slots.map { it.trim.battery.thermalManagement }),
    CompareMetricRow("Warranty", slots.map { it.trim.battery.warrantySummary }),
  )

  val chargingSection = "Charging Speeds & Standards" to listOf(
    CompareMetricRow(
      label = "Peak Fast Charge",
      values = slots.map { "${it.trim.charging.peakDcKw} kW" },
      winnerIndex = maxIdx(slots.map { it.trim.charging.peakDcKw.toDouble() }),
    ),
    CompareMetricRow(
      label = "Avg DC (10–80%)",
      values = slots.map { "${it.trim.charging.avgDcKw10To80} kW" },
      winnerIndex = maxIdx(slots.map { it.trim.charging.avgDcKw10To80.toDouble() }),
    ),
    CompareMetricRow(
      label = "10–80% Fast Charge Time",
      values = slots.map { "${it.trim.charging.tenToEightyMinutes} min" },
      winnerIndex = minIdx(slots.map { it.trim.charging.tenToEightyMinutes.toDouble() }),
    ),
    CompareMetricRow(
      label = "AC Onboard Charger",
      values = slots.map { "${it.trim.charging.acOnboardKw} kW" },
      winnerIndex = maxIdx(slots.map { it.trim.charging.acOnboardKw }),
    ),
    CompareMetricRow("Port & Bidirectional", slots.map { "${it.trim.charging.connectorStandard}\nV2L: ${it.trim.charging.bidirectionalV2L}" }),
  )

  val powertrainSection = "Powertrain & Performance" to listOf(
    CompareMetricRow("Drivetrain", slots.map { it.trim.drivetrain }),
    CompareMetricRow(
      label = "Peak Power",
      values = slots.map { UnitFormatter.formatPower(it.trim.peakPowerKw, unitSystem) },
      winnerIndex = maxIdx(slots.map { it.trim.peakPowerKw.toDouble() }),
    ),
    CompareMetricRow(
      label = "Peak Torque",
      values = slots.map { UnitFormatter.formatTorque(it.trim.torqueNm, unitSystem) },
      winnerIndex = maxIdx(slots.map { it.trim.torqueNm.toDouble() }),
    ),
    CompareMetricRow(
      label = "0–100 km/h Sprint",
      values = slots.map { "${it.trim.zeroToHundredSec} s" },
      winnerIndex = minIdx(slots.map { it.trim.zeroToHundredSec }),
    ),
    CompareMetricRow(
      label = "Top Speed",
      values = slots.map { UnitFormatter.formatSpeed(it.trim.topSpeedKmh, unitSystem) },
      winnerIndex = maxIdx(slots.map { it.trim.topSpeedKmh.toDouble() }),
    ),
    CompareMetricRow(
      label = "Drag Coefficient (Cd)",
      values = slots.map { "${it.trim.dragCoefficient}" },
      winnerIndex = minIdx(slots.map { it.trim.dragCoefficient }),
    ),
  )

  val safetySection = "Safety & ADAS" to listOf(
    CompareMetricRow("Safety / Crash Rating", slots.map { it.vehicle.safety.crashRatingSummary }),
    CompareMetricRow(
      label = "Airbags",
      values = slots.map { "${it.vehicle.safety.airbagCount}" },
      winnerIndex = maxIdx(slots.map { it.vehicle.safety.airbagCount.toDouble() }),
    ),
    CompareMetricRow("ADAS Autonomy & Hardware", slots.map { "${it.vehicle.safety.autonomousLevel}\n${it.vehicle.safety.adasHardware}" }),
    CompareMetricRow(
      label = "AI Compute",
      values = slots.map { "${it.vehicle.safety.computeTops} TOPS" },
      winnerIndex = maxIdx(slots.map { it.vehicle.safety.computeTops.toDouble() }),
    ),
    CompareMetricRow("Active Safety Suite", slots.map { it.vehicle.safety.activeFeatures.joinToString(" • ") }),
  )

  val dimensionsSection = "Dimensions, Weight & Cargo" to listOf(
    CompareMetricRow("L × W × H", slots.map {
      "${UnitFormatter.formatLength(it.vehicle.dimensions.lengthMm, unitSystem)} × " +
        "${UnitFormatter.formatLength(it.vehicle.dimensions.widthMm, unitSystem)} × " +
        UnitFormatter.formatLength(it.vehicle.dimensions.heightMm, unitSystem)
    }),
    CompareMetricRow("Wheelbase", slots.map { UnitFormatter.formatLength(it.vehicle.dimensions.wheelbaseMm, unitSystem) }),
    CompareMetricRow(
      label = "Curb Weight",
      values = slots.map { UnitFormatter.formatWeight(it.vehicle.dimensions.curbWeightKg, unitSystem) },
      winnerIndex = minIdx(slots.map { it.vehicle.dimensions.curbWeightKg.toDouble() }),
    ),
    CompareMetricRow(
      label = "Cargo + Frunk",
      values = slots.map {
        "${UnitFormatter.formatVolume(it.vehicle.dimensions.cargoLiters, unitSystem)} + " +
          UnitFormatter.formatVolume(it.vehicle.dimensions.frunkLiters, unitSystem)
      },
      winnerIndex = maxIdx(slots.map { (it.vehicle.dimensions.cargoLiters + it.vehicle.dimensions.frunkLiters).toDouble() }),
    ),
    CompareMetricRow("Seating & Interior", slots.map { "${it.interior.seatingCapacity} Seats • ${it.interior.name}" }),
    CompareMetricRow(
      label = "Configured Price (${priceCurrency.label})",
      values = slots.map { UnitFormatter.formatPrice(it.totalPriceUsd, priceCurrency) },
      winnerIndex = minIdx(slots.map { it.totalPriceUsd.toDouble() }),
    ),
    CompareMetricRow(
      label = "Dual Currency (USD / INR)",
      values = slots.map { UnitFormatter.formatBothPrices(it.totalPriceUsd) },
    ),
  )

  return listOf(
    originSection,
    rangeSection,
    batterySection,
    chargingSection,
    powertrainSection,
    safetySection,
    dimensionsSection,
  )
}

@Composable
private fun CompareSlotPickerDialog(
  allVehicles: List<EvVehicle>,
  slotNumber: Int,
  priceCurrency: PriceCurrency,
  lookupUiState: EvLookupUiState,
  onDismiss: () -> Unit,
  onSelected: (ActiveEvConfig) -> Unit,
  onAiLookupAndAdd: (String) -> Unit,
) {
  val voltColors = LocalVoltColors.current
  var selectedVehicle by remember { mutableStateOf<EvVehicle?>(null) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(EvCategory.ALL) }

  LaunchedEffect(lookupUiState) {
    if (lookupUiState is EvLookupUiState.Success) {
      onDismiss()
    }
  }

  val filteredVehicles = remember(allVehicles, searchQuery, selectedCategory) {
    val q = searchQuery.trim()
    allVehicles.filter { ev ->
      val catOk = selectedCategory == EvCategory.ALL || ev.category == selectedCategory
      val textOk = q.isBlank() ||
        "${ev.brand} ${ev.model} ${ev.country} ${ev.category.label} ${ev.launchStatus.label}".contains(q, ignoreCase = true) ||
        ev.trims.any { it.name.contains(q, ignoreCase = true) || it.battery.chemistry.contains(q, ignoreCase = true) }
      catOk && textOk
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = voltColors.carbonSurface,
    title = {
      Text(
        text = if (selectedVehicle == null) "Select or Search EV (Slot $slotNumber)" else "Choose ${selectedVehicle!!.model} Trim",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        if (selectedVehicle == null) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search EV, India/world model, bike, lorry...", color = voltColors.textMuted) },
            leadingIcon = {
              Icon(Icons.Filled.Search, contentDescription = "Search EV to compare", tint = voltColors.cyanAccent)
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = voltColors.textSecondary)
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = voltColors.voidBackground,
              unfocusedContainerColor = voltColors.voidBackground,
              focusedBorderColor = voltColors.cyanAccent,
              unfocusedBorderColor = voltColors.borderSubtle,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("compare_picker_search_input"),
          )

          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            EvCategory.entries.forEach { cat ->
              val isSelected = selectedCategory == cat
              FilterChip(
                selected = isSelected,
                onClick = { selectedCategory = cat },
                label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = voltColors.cyanAccent.copy(alpha = 0.2f),
                  selectedLabelColor = voltColors.cyanAccent,
                  containerColor = voltColors.voidBackground,
                  labelColor = voltColors.textSecondary,
                ),
              )
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
        }

        LazyColumn(
          modifier = Modifier.fillMaxWidth().height(310.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (selectedVehicle == null) {
            if (filteredVehicles.isEmpty() || searchQuery.isNotBlank()) {
              item(key = "ai_compare_search_cta", contentType = "cta") {
                val queryLabel = searchQuery.ifBlank { "Any EV Worldwide" }
                Surface(
                  color = voltColors.orangeCrest.copy(alpha = 0.14f),
                  border = BorderStroke(1.dp, voltColors.orangeCrest.copy(alpha = 0.55f)),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = searchQuery.isNotBlank() && lookupUiState !is EvLookupUiState.Loading) {
                      onAiLookupAndAdd(searchQuery)
                    }
                    .testTag("compare_picker_ai_lookup_button"),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    if (lookupUiState is EvLookupUiState.Loading) {
                      CircularProgressIndicator(modifier = Modifier.size(18.dp), color = voltColors.orangeCrest, strokeWidth = 2.dp)
                    } else {
                      Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = voltColors.orangeCrest, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = if (lookupUiState is EvLookupUiState.Loading) "AI Fetching \"$queryLabel\"..." else "AI Search Worldwide: \"$queryLabel\"",
                        style = MaterialTheme.typography.labelLarge,
                        color = voltColors.orangeCrest,
                      )
                      Text(
                        text = "Not in list or unreleased future EV? Fetch specs & add straight to Slot $slotNumber.",
                        style = MaterialTheme.typography.bodySmall,
                        color = voltColors.textSecondary,
                      )
                    }
                  }
                }
              }
            }

            items(filteredVehicles, key = { it.id }, contentType = { "ev_picker_item" }) { ev ->
              Surface(
                color = voltColors.voidBackground,
                border = BorderStroke(1.dp, if (ev.launchStatus == LaunchStatus.COMING_SOON) voltColors.orangeCrest.copy(alpha = 0.4f) else voltColors.borderSubtle),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    if (ev.trims.size == 1) {
                      onSelected(VoltSpecViewModel.defaultConfigFor(ev))
                    } else {
                      selectedVehicle = ev
                    }
                  },
              ) {
                val flagship = ev.flagshipTrim()
                Row(
                  modifier = Modifier.padding(10.dp),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  EvVehicleArtwork(
                    vehicle = ev,
                    cornerRadius = 10.dp,
                    modifier = Modifier.size(48.dp),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text("${CountryRegistry.flagFor(ev.country)} ${ev.brand} ${ev.model}", style = MaterialTheme.typography.titleSmall)
                    Text(
                      text = if (ev.launchStatus == LaunchStatus.COMING_SOON) {
                        "Coming Soon • Not Yet Launched • ${ev.category.label}"
                      } else {
                        "${ev.category.label} • ${flagship.battery.chemistry} • Low/Mid/High Packs"
                      },
                      style = MaterialTheme.typography.bodySmall,
                      color = if (ev.launchStatus == LaunchStatus.COMING_SOON) voltColors.orangeCrest else voltColors.textSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  TelemetryPill(
                    text = if (ev.launchStatus == LaunchStatus.COMING_SOON) "SOON" else "${flagship.battery.architectureVolts}V",
                    accentColor = if (ev.launchStatus == LaunchStatus.COMING_SOON) voltColors.orangeCrest else parseColorHex(ev.accentHex, voltColors.cyanAccent),
                  )
                }
              }
            }
          } else {
            val ev = selectedVehicle!!
            items(ev.trims, key = { it.id }, contentType = { "trim_picker_item" }) { trim ->
              val tierColor = when (trim.batteryTier) {
                BatteryTier.LOW_END -> voltColors.emeraldWinner
                BatteryTier.MID_RANGE -> voltColors.amberPower
                BatteryTier.HIGH_END -> voltColors.redShadowGlow
              }
              Surface(
                color = voltColors.voidBackground,
                border = BorderStroke(1.dp, tierColor.copy(alpha = 0.50f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    onSelected(
                      VoltSpecViewModel.defaultConfigFor(ev).copy(trim = trim),
                    )
                  },
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    TelemetryPill(text = trim.batteryTier.shortLabel, accentColor = tierColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(trim.name, style = MaterialTheme.typography.titleSmall)
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    "${trim.battery.usableKwh} kWh ${trim.battery.chemistry} • ${trim.charging.peakDcKw} kW DC • ${UnitFormatter.formatPrice(trim.priceUsd, priceCurrency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = voltColors.textSecondary,
                  )
                }
              }
            }
          }
        }
      }
    },
    dismissButton = {
      TextButton(
        onClick = {
          if (selectedVehicle != null) selectedVehicle = null else onDismiss()
        },
      ) {
        Text(if (selectedVehicle != null) "Back" else "Cancel")
      }
    },
    confirmButton = {},
  )
}
