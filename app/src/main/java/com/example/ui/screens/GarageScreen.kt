package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.domain.model.PriceCurrency
import com.example.domain.model.RangeCycle
import com.example.domain.model.SavedComparison
import com.example.domain.model.SavedEvConfig
import com.example.domain.model.UnitFormatter
import com.example.domain.model.UnitSystem
import androidx.compose.ui.graphics.Color
import com.example.ui.auth.signOutUser
import com.example.ui.components.MetallicRedShadowBackdrop
import com.example.ui.components.TelemetryPill
import com.example.ui.components.UnitAndCycleBar
import com.example.ui.components.VoltGlassCard
import com.example.ui.components.parseColorHex
import com.example.ui.theme.LocalVoltColors
import com.example.ui.viewmodel.StreamUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun GarageScreen(
  savedConfigsState: StreamUiState<List<SavedEvConfig>>,
  savedComparisonsState: StreamUiState<List<SavedComparison>>,
  rangeCycle: RangeCycle,
  unitSystem: UnitSystem,
  priceCurrency: PriceCurrency = PriceCurrency.USD,
  onCycleSelected: (RangeCycle) -> Unit,
  onToggleUnit: () -> Unit,
  onToggleCurrency: () -> Unit = {},
  onLoadSavedConfig: (SavedEvConfig) -> Unit,
  onDeleteSavedConfig: (String) -> Unit,
  onLoadSavedComparison: (SavedComparison) -> Unit,
  onDeleteSavedComparison: (String) -> Unit,
  onExploreClick: () -> Unit,
) {
  val voltColors = LocalVoltColors.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val user = Firebase.auth.currentUser

  MetallicRedShadowBackdrop(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Transparent),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
    item {
      Column {
        Text(
          text = "CLOUD GARAGE & TELEMETRY PROFILE",
          style = MaterialTheme.typography.labelSmall,
          color = voltColors.cyanAccent,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "My Garage",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
    }

    // Account Card
    item {
      VoltGlassCard(borderColor = voltColors.cyanAccent.copy(alpha = 0.35f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            Surface(
              color = voltColors.cyanAccent.copy(alpha = 0.16f),
              shape = CircleShape,
              modifier = Modifier.size(46.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Person,
                  contentDescription = "Signed in account",
                  tint = voltColors.cyanAccent,
                )
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = user?.displayName?.takeIf { it.isNotBlank() } ?: "Find EV Explorer",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = user?.email ?: "Synced via Cloud Firestore",
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          OutlinedButton(
            onClick = { signOutUser(credentialManager, scope) },
            border = BorderStroke(1.dp, voltColors.crimsonAlert.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Logout,
              contentDescription = "Sign out",
              tint = voltColors.crimsonAlert,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Sign Out", color = voltColors.crimsonAlert)
          }
        }
      }
    }

    // Telemetry Preferences
    item {
      VoltGlassCard {
        Text(
          text = "Global Telemetry Defaults",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(10.dp))
        UnitAndCycleBar(
          rangeCycle = rangeCycle,
          unitSystem = unitSystem,
          priceCurrency = priceCurrency,
          onCycleSelected = onCycleSelected,
          onToggleUnit = onToggleUnit,
          onToggleCurrency = onToggleCurrency,
        )
      }
    }

    // Saved Builds Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Saved EV Configurations",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (savedConfigsState is StreamUiState.Success) {
          TelemetryPill(
            text = "${savedConfigsState.data.size} Saved",
            accentColor = voltColors.cyanAccent,
          )
        }
      }
    }

    when (savedConfigsState) {
      is StreamUiState.Loading -> {
        item {
          LoadingGarageCard("Syncing saved EV builds from Firestore...")
        }
      }

      is StreamUiState.Error -> {
        item {
          ErrorGarageCard(savedConfigsState.message)
        }
      }

      is StreamUiState.Success -> {
        if (savedConfigsState.data.isEmpty()) {
          item {
            VoltGlassCard {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(145.dp)
                  .clip(RoundedCornerShape(12.dp)),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_garage_empty),
                  contentDescription = "Empty cloud garage illustration",
                  modifier = Modifier.fillMaxSize(),
                  contentScale = ContentScale.Crop,
                )
              }
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "Your Cloud Garage Is Empty",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Open any EV in Explore, customize paint, wheels, trim & interior, and tap Save to Garage.",
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textSecondary,
              )
              Spacer(modifier = Modifier.height(10.dp))
              OutlinedButton(
                onClick = onExploreClick,
                border = BorderStroke(1.dp, voltColors.cyanAccent),
              ) {
                Icon(
                  imageVector = Icons.Filled.ElectricCar,
                  contentDescription = "Explore EVs",
                  tint = voltColors.cyanAccent,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Browse Global EVs", color = voltColors.cyanAccent)
              }
            }
          }
        } else {
          items(savedConfigsState.data, key = { it.id }) { saved ->
            SavedConfigCard(
              saved = saved,
              unitSystem = unitSystem,
              priceCurrency = priceCurrency,
              onClick = { onLoadSavedConfig(saved) },
              onDelete = { onDeleteSavedConfig(saved.id) },
            )
          }
        }
      }
    }

    // Saved Comparisons Header
    item {
      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Saved 2–3 EV Comparisons",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (savedComparisonsState is StreamUiState.Success) {
          TelemetryPill(
            text = "${savedComparisonsState.data.size} Presets",
            accentColor = voltColors.emeraldWinner,
          )
        }
      }
    }

    when (savedComparisonsState) {
      is StreamUiState.Loading -> {
        item {
          LoadingGarageCard("Syncing saved comparison matrices...")
        }
      }

      is StreamUiState.Error -> {
        item {
          ErrorGarageCard(savedComparisonsState.message)
        }
      }

      is StreamUiState.Success -> {
        if (savedComparisonsState.data.isEmpty()) {
          item {
            VoltGlassCard {
              Text(
                text = "No Saved Comparison Presets Yet",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Select 2–3 EVs in the Compare matrix and tap Save to store your side-by-side matchup.",
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textSecondary,
              )
            }
          }
        } else {
          items(savedComparisonsState.data, key = { it.id }) { comparison ->
            SavedComparisonCard(
              saved = comparison,
              onClick = { onLoadSavedComparison(comparison) },
              onDelete = { onDeleteSavedComparison(comparison.id) },
            )
          }
        }
      }
    }
    }
  }
}

@Composable
private fun SavedConfigCard(
  saved: SavedEvConfig,
  unitSystem: UnitSystem,
  priceCurrency: PriceCurrency,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val voltColors = LocalVoltColors.current
  val swatchColor = parseColorHex(saved.paintHex, voltColors.cyanAccent)
  Surface(
    color = voltColors.carbonSurface,
    border = BorderStroke(1.dp, voltColors.borderSubtle),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("saved_config_${saved.id}"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(swatchColor),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${saved.brand} ${saved.model}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${saved.trimName} • ${saved.paintName} • ${saved.wheelSizeInches}\"",
          style = MaterialTheme.typography.bodySmall,
          color = voltColors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          TelemetryPill(
            text = UnitFormatter.formatDistance(saved.estimatedRangeWltpKm, unitSystem),
            accentColor = voltColors.cyanAccent,
          )
          TelemetryPill(
            text = "${saved.peakDcKw} kW DC",
            accentColor = voltColors.emeraldWinner,
          )
          TelemetryPill(
            text = UnitFormatter.formatPrice(saved.priceUsd, priceCurrency),
            accentColor = voltColors.amberPower,
          )
        }
        saved.notes?.let { note ->
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "\"$note\"",
            style = MaterialTheme.typography.bodySmall,
            color = voltColors.textMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier
          .size(48.dp)
          .testTag("delete_config_${saved.id}"),
      ) {
        Icon(
          imageVector = Icons.Filled.DeleteOutline,
          contentDescription = "Delete saved configuration",
          tint = voltColors.crimsonAlert,
        )
      }
    }
  }
}

@Composable
private fun SavedComparisonCard(
  saved: SavedComparison,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val voltColors = LocalVoltColors.current
  Surface(
    color = voltColors.carbonSurface,
    border = BorderStroke(1.dp, voltColors.emeraldWinner.copy(alpha = 0.35f)),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("saved_comparison_${saved.id}"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = voltColors.emeraldWinner.copy(alpha = 0.14f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.CompareArrows,
            contentDescription = "Saved EV comparison",
            tint = voltColors.emeraldWinner,
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = saved.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = saved.slotLabels.joinToString(" • "),
          style = MaterialTheme.typography.bodySmall,
          color = voltColors.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        TelemetryPill(
          text = "${saved.slotKeys.size} EVs • ${saved.rangeCycle}",
          accentColor = voltColors.emeraldWinner,
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier
          .size(48.dp)
          .testTag("delete_comparison_${saved.id}"),
      ) {
        Icon(
          imageVector = Icons.Filled.DeleteOutline,
          contentDescription = "Delete saved comparison",
          tint = voltColors.crimsonAlert,
        )
      }
    }
  }
}

@Composable
private fun LoadingGarageCard(message: String) {
  val voltColors = LocalVoltColors.current
  VoltGlassCard {
    Row(verticalAlignment = Alignment.CenterVertically) {
      CircularProgressIndicator(
        modifier = Modifier.size(20.dp),
        color = voltColors.cyanAccent,
        strokeWidth = 2.dp,
      )
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = voltColors.textSecondary,
      )
    }
  }
}

@Composable
private fun ErrorGarageCard(message: String) {
  val voltColors = LocalVoltColors.current
  VoltGlassCard(borderColor = voltColors.crimsonAlert.copy(alpha = 0.6f)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Filled.ErrorOutline,
        contentDescription = "Firestore error",
        tint = voltColors.crimsonAlert,
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = voltColors.crimsonAlert,
      )
    }
  }
}
