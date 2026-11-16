package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.EvEducationHub
import com.example.ui.components.MetallicRedShadowBackdrop
import com.example.ui.components.TelemetryPill
import com.example.ui.components.VoltGlassCard
import com.example.ui.theme.LocalVoltColors
import com.example.ui.viewmodel.AdvisorMessage
import com.example.ui.viewmodel.ImageGenUiState
import com.example.ui.viewmodel.VisionUiState

@Composable
fun AiLabScreen(
  visionUiState: VisionUiState,
  imageGenUiState: ImageGenUiState,
  advisorMessages: List<AdvisorMessage>,
  studioPrefillPrompt: String,
  initialMode: Int = 0,
  onAnalyzePhoto: (Bitmap, String) -> Unit,
  onGenerateOrEditImage: (String, Bitmap?, String) -> Unit,
  onSendAdvisorPrompt: (String) -> Unit,
  onOpenMatchedCatalogEv: (String) -> Unit,
  onAddMatchedEvToCompare: (String) -> Unit,
) {
  val voltColors = LocalVoltColors.current
  val context = LocalContext.current
  var selectedMode by remember(initialMode) { mutableIntStateOf(initialMode) }

  var pickedVisionBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var visionQuestion by remember { mutableStateOf("") }

  var studioPrompt by remember { mutableStateOf("") }
  var studioReferenceBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var selectedStyle by remember { mutableStateOf("Photorealistic Studio") }

  var advisorInput by remember { mutableStateOf("") }

  LaunchedEffect(studioPrefillPrompt) {
    if (studioPrefillPrompt.isNotBlank()) {
      studioPrompt = studioPrefillPrompt
      selectedMode = 2
    }
  }

  val visionPhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      pickedVisionBitmap = decodeBitmapFromUri(context, uri)
    }
  }

  val studioReferencePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      studioReferenceBitmap = decodeBitmapFromUri(context, uri)
    }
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
        Column {
          Text(
            text = "SUPER EV ACADEMY & MULTIMODAL AI",
            style = MaterialTheme.typography.labelSmall,
            color = voltColors.redShadowGlow,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Find EV Super Hub & AI",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Master EV battery physics, 800V charging, motors, plus Vision inspection, Studio rendering & live AI Advisor.",
            style = MaterialTheme.typography.bodySmall,
            color = voltColors.textSecondary,
          )
        }
      }

      // 4-Mode Segmented Switcher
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
              .horizontalScroll(rememberScrollState())
              .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ModeSegmentButton(
              label = "EV Hub",
              icon = Icons.Filled.MenuBook,
              selected = selectedMode == 0,
              accent = voltColors.redShadowGlow,
              modifier = Modifier
                .width(104.dp)
                .testTag("ai_mode_hub"),
              onClick = { selectedMode = 0 },
            )
            ModeSegmentButton(
              label = "Vision",
              icon = Icons.Filled.DocumentScanner,
              selected = selectedMode == 1,
              accent = voltColors.cyanAccent,
              modifier = Modifier
                .width(100.dp)
                .testTag("ai_mode_vision"),
              onClick = { selectedMode = 1 },
            )
            ModeSegmentButton(
              label = "Studio",
              icon = Icons.Filled.AutoAwesome,
              selected = selectedMode == 2,
              accent = voltColors.amberPower,
              modifier = Modifier
                .width(100.dp)
                .testTag("ai_mode_studio"),
              onClick = { selectedMode = 2 },
            )
            ModeSegmentButton(
              label = "Advisor",
              icon = Icons.Filled.Psychology,
              selected = selectedMode == 3,
              accent = voltColors.violetAccent,
              modifier = Modifier
                .width(104.dp)
                .testTag("ai_mode_advisor"),
              onClick = { selectedMode = 3 },
            )
          }
        }
      }

      item {
        AnimatedContent(
          targetState = selectedMode,
          transitionSpec = {
            (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 16 })
              .togetherWith(fadeOut(tween(180)))
          },
          label = "ai_lab_mode",
        ) { mode ->
          when (mode) {
            0 -> EvEducationHubSection(
              onAskAiTopic = { prompt ->
                onSendAdvisorPrompt(prompt)
                selectedMode = 3
              },
            )

            1 -> VisionAnalyzerSection(
              pickedBitmap = pickedVisionBitmap,
              question = visionQuestion,
              visionUiState = visionUiState,
              onPickPhoto = {
                visionPhotoPicker.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
              },
              onClearPhoto = { pickedVisionBitmap = null },
              onQuestionChange = { visionQuestion = it },
              onAnalyze = {
                pickedVisionBitmap?.let { bmp -> onAnalyzePhoto(bmp, visionQuestion) }
              },
              onOpenMatchedCatalogEv = onOpenMatchedCatalogEv,
              onAddMatchedEvToCompare = onAddMatchedEvToCompare,
            )

            2 -> ConceptStudioSection(
              prompt = studioPrompt,
              selectedStyle = selectedStyle,
              referenceBitmap = studioReferenceBitmap,
              imageGenUiState = imageGenUiState,
              onPromptChange = { studioPrompt = it },
              onStyleSelected = { selectedStyle = it },
              onPickReference = {
                studioReferencePicker.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
              },
              onClearReference = { studioReferenceBitmap = null },
              onUseOutputAsReference = { generated ->
                studioReferenceBitmap = generated
              },
              onGenerateOrEdit = {
                onGenerateOrEditImage(studioPrompt, studioReferenceBitmap, selectedStyle)
              },
            )

            else -> AdvisorChatSection(
              messages = advisorMessages,
              input = advisorInput,
              onInputChange = { advisorInput = it },
              onSend = { prompt ->
                onSendAdvisorPrompt(prompt)
                if (prompt == advisorInput) advisorInput = ""
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EvEducationHubSection(
  onAskAiTopic: (String) -> Unit,
) {
  val voltColors = LocalVoltColors.current
  var expandedId by remember { mutableStateOf(EvEducationHub.modules.firstOrNull()?.id) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    VoltGlassCard(borderColor = voltColors.redShadowGlow.copy(alpha = 0.55f)) {
      Text("FIND EV ENCYCLOPEDIA", style = MaterialTheme.typography.labelSmall, color = voltColors.redShadowGlow)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Everything You Need to Master Electric Vehicles",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Explore electrochemistry, 400V vs 800V+ physics, motor rotors, SiC inverters, charging curves, aero drag, and closed-loop recycling.",
        style = MaterialTheme.typography.bodySmall,
        color = voltColors.textSecondary,
      )
    }

    EvEducationHub.modules.forEach { mod ->
      val expanded = expandedId == mod.id
      VoltGlassCard(
        borderColor = if (expanded) voltColors.redShadowGlow.copy(alpha = 0.65f) else voltColors.borderSubtle,
        modifier = Modifier.clickable {
          expandedId = if (expanded) null else mod.id
        },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TelemetryPill(text = mod.categoryBadge, accentColor = voltColors.redShadowGlow)
          Text(
            text = if (expanded) "Hide" else "Study",
            style = MaterialTheme.typography.labelSmall,
            color = voltColors.cyanAccent,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = mod.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = mod.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = voltColors.textSecondary,
        )

        if (expanded) {
          Spacer(modifier = Modifier.height(10.dp))
          mod.keyTakeaways.forEach { bullet ->
            Row(
              modifier = Modifier.padding(vertical = 3.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Text("• ", color = voltColors.redShadowGlow, fontWeight = FontWeight.Bold)
              Text(bullet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Surface(
            color = voltColors.voidBackground.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, voltColors.borderSubtle),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = mod.deepDiveText,
              style = MaterialTheme.typography.bodySmall,
              color = voltColors.textSecondary,
              modifier = Modifier.padding(10.dp),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedButton(
            onClick = { onAskAiTopic(mod.askAiPrompt) },
            border = BorderStroke(1.dp, voltColors.violetAccent.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.Psychology, contentDescription = null, tint = voltColors.violetAccent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Ask AI Tutor to Deep-Dive This Topic", color = voltColors.violetAccent)
          }
        }
      }
    }
  }
}

@Composable
private fun ModeSegmentButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  accent: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val voltColors = LocalVoltColors.current
  Surface(
    color = if (selected) accent.copy(alpha = 0.16f) else Color.Transparent,
    border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.6f)) else null,
    shape = RoundedCornerShape(10.dp),
    modifier = modifier
      .height(48.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxSize(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (selected) accent else voltColors.textSecondary,
        modifier = Modifier.size(17.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) accent else voltColors.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun VisionAnalyzerSection(
  pickedBitmap: Bitmap?,
  question: String,
  visionUiState: VisionUiState,
  onPickPhoto: () -> Unit,
  onClearPhoto: () -> Unit,
  onQuestionChange: (String) -> Unit,
  onAnalyze: () -> Unit,
  onOpenMatchedCatalogEv: (String) -> Unit,
  onAddMatchedEvToCompare: (String) -> Unit,
) {
  val voltColors = LocalVoltColors.current
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    VoltGlassCard(borderColor = voltColors.cyanAccent.copy(alpha = 0.35f)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Any EV Photo Inspection",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        TelemetryPill(text = "gemini-4-argon", accentColor = voltColors.cyanAccent)
      }
      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(voltColors.voidBackground)
          .clickable(onClick = onPickPhoto),
        contentAlignment = Alignment.Center,
      ) {
        if (pickedBitmap != null) {
          Image(
            bitmap = pickedBitmap.asImageBitmap(),
            contentDescription = "Selected EV photo for analysis",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
          )
          IconButton(
            onClick = onClearPhoto,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(8.dp)
              .size(40.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(voltColors.voidBackground.copy(alpha = 0.78f)),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "Clear selected photo",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        } else {
          Image(
            painter = painterResource(id = R.drawable.img_ai_vision_backdrop),
            contentDescription = "AI EV vision scanner preview",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    voltColors.voidBackground.copy(alpha = 0.35f),
                    voltColors.voidBackground.copy(alpha = 0.88f),
                  ),
                ),
              ),
          )
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.AddPhotoAlternate,
              contentDescription = "Select EV photo",
              tint = voltColors.cyanAccent,
              modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Upload Car, Bike, Lorry, Bus or Pack Photo",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Identifies country origin, plant, chemistry, charging & history",
              style = MaterialTheme.typography.bodySmall,
              color = voltColors.textSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = question,
        onValueChange = onQuestionChange,
        label = { Text("Optional engineering question") },
        placeholder = { Text("e.g., Where was it made and what charging curve does it have?") },
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = voltColors.cyanAccent,
          unfocusedBorderColor = voltColors.borderSubtle,
          focusedContainerColor = voltColors.voidBackground,
          unfocusedContainerColor = voltColors.voidBackground,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("vision_question_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onPickPhoto,
          border = BorderStroke(1.dp, voltColors.borderSubtle),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .height(50.dp)
            .testTag("pick_vision_photo_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.AddPhotoAlternate,
            contentDescription = "Pick photo",
            tint = voltColors.cyanAccent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (pickedBitmap == null) "Pick Photo" else "Change")
        }

        Button(
          onClick = onAnalyze,
          enabled = pickedBitmap != null && visionUiState !is VisionUiState.Loading,
          colors = ButtonDefaults.buttonColors(
            containerColor = voltColors.cyanAccent,
            contentColor = voltColors.voidBackground,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("analyze_photo_button"),
        ) {
          if (visionUiState is VisionUiState.Loading) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              color = voltColors.voidBackground,
              strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Analyzing...")
          } else {
            Icon(
              imageVector = Icons.Filled.DocumentScanner,
              contentDescription = "Analyze photo",
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Analyze EV Photo", fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    when (visionUiState) {
      is VisionUiState.Idle -> Unit
      is VisionUiState.Loading -> {
        VoltGlassCard(borderColor = voltColors.cyanAccent.copy(alpha = 0.45f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              color = voltColors.cyanAccent,
              strokeWidth = 2.5.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Running Multimodal EV Vision Inspection",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Detecting category, origin country, plant, chemistry & ADAS cues...",
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textSecondary,
              )
            }
          }
        }
      }

      is VisionUiState.Error -> {
        VoltGlassCard(borderColor = voltColors.crimsonAlert.copy(alpha = 0.6f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.ErrorOutline,
              contentDescription = "Vision error",
              tint = voltColors.crimsonAlert,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = visionUiState.message,
              style = MaterialTheme.typography.bodyMedium,
              color = voltColors.crimsonAlert,
            )
          }
          if (pickedBitmap != null) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
              onClick = onAnalyze,
              border = BorderStroke(1.dp, voltColors.crimsonAlert.copy(alpha = 0.6f)),
            ) {
              Text("Retry Analysis", color = voltColors.crimsonAlert)
            }
          }
        }
      }

      is VisionUiState.Success -> {
        val res = visionUiState.analysis
        VoltGlassCard(borderColor = voltColors.emeraldWinner.copy(alpha = 0.55f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = res.vehicleCategory.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = voltColors.emeraldWinner,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = res.identifiedVehicle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            TelemetryPill(
              text = "${res.confidence} Confidence",
              accentColor = voltColors.emeraldWinner,
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = res.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )

          Spacer(modifier = Modifier.height(12.dp))
          InsightSubCard(
            icon = Icons.Filled.Factory,
            tint = voltColors.violetAccent,
            title = "Invention & Manufacturing Origin",
            body = res.originAndManufacturing,
          )
          Spacer(modifier = Modifier.height(8.dp))
          InsightSubCard(
            icon = Icons.Filled.HistoryEdu,
            tint = voltColors.amberPower,
            title = "Lifecycle & Historical Context",
            body = res.lifecycleAndHistory,
          )
          Spacer(modifier = Modifier.height(8.dp))
          InsightSubCard(
            icon = Icons.Filled.Bolt,
            tint = voltColors.cyanAccent,
            title = "Battery & Charging Architecture",
            body = res.batteryAndChargingInsight,
          )
          Spacer(modifier = Modifier.height(8.dp))
          InsightSubCard(
            icon = Icons.Filled.DirectionsCar,
            tint = voltColors.amberPower,
            title = "Exterior, Wheels & Aerodynamics",
            body = res.exteriorAndAeroNotes,
          )
          Spacer(modifier = Modifier.height(8.dp))
          InsightSubCard(
            icon = Icons.Filled.Shield,
            tint = voltColors.emeraldWinner,
            title = "Safety & ADAS Hardware",
            body = res.safetyAndTechNotes,
          )

          if (res.matchingCatalogId != "none" && res.matchingCatalogId.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { onOpenMatchedCatalogEv(res.matchingCatalogId) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = voltColors.cyanAccent,
                  contentColor = voltColors.voidBackground,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Filled.Tune,
                  contentDescription = "Configure matched EV",
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Configure Match", fontWeight = FontWeight.Bold)
              }
              OutlinedButton(
                onClick = { onAddMatchedEvToCompare(res.matchingCatalogId) },
                border = BorderStroke(1.dp, voltColors.emeraldWinner.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CompareArrows,
                  contentDescription = "Add matched EV to compare",
                  tint = voltColors.emeraldWinner,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Compare", color = voltColors.emeraldWinner)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ConceptStudioSection(
  prompt: String,
  selectedStyle: String,
  referenceBitmap: Bitmap?,
  imageGenUiState: ImageGenUiState,
  onPromptChange: (String) -> Unit,
  onStyleSelected: (String) -> Unit,
  onPickReference: () -> Unit,
  onClearReference: () -> Unit,
  onUseOutputAsReference: (Bitmap) -> Unit,
  onGenerateOrEdit: () -> Unit,
) {
  val voltColors = LocalVoltColors.current
  val styles = listOf("Photorealistic Studio", "Wind Tunnel Aero", "Alpine Pass Action", "Technical Cutaway")
  val presets = listOf(
    "Sleek 900V electric hyper-sedan in midnight sapphire paint with glowing sky-blue aero accents",
    "Futuristic Indian electric superbike motorcycle with exposed titanium battery exoskeleton and carbon wheels",
    "Aerodynamic Class 8 heavy electric semi lorry tractor hauling cargo on a twilight expressway",
    "Zero-emission panoramic double-decker electric city transit bus in a rain-slicked futuristic metropolis",
    "Repaint this vehicle in satin emerald green with bronze forged aero wheels and dark smoked Matrix LED headlights",
  )

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    VoltGlassCard(borderColor = voltColors.amberPower.copy(alpha = 0.35f)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (referenceBitmap == null) "Create Any EV Concept" else "Edit Reference Photo",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        TelemetryPill(text = "gemini-nano-banana-2.1", accentColor = voltColors.amberPower)
      }
      Spacer(modifier = Modifier.height(10.dp))

      Surface(
        color = voltColors.voidBackground,
        border = BorderStroke(1.dp, voltColors.borderSubtle),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onPickReference),
      ) {
        if (referenceBitmap != null) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(170.dp),
          ) {
            Image(
              bitmap = referenceBitmap.asImageBitmap(),
              contentDescription = "Reference photo for EV image editing",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            Surface(
              color = voltColors.voidBackground.copy(alpha = 0.8f),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            ) {
              Text(
                text = "EDIT MODE: REFERENCE ATTACHED",
                style = MaterialTheme.typography.labelSmall,
                color = voltColors.amberPower,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            IconButton(
              onClick = onClearReference,
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(voltColors.voidBackground.copy(alpha = 0.8f)),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove reference photo",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        } else {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.AddPhotoAlternate,
              contentDescription = "Attach optional reference photo to edit",
              tint = voltColors.amberPower,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Attach Reference Photo (Optional for Image Editing)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Leave blank to create cars, bikes, lorries, or buses from text; attach a photo to edit paint, wheels & lighting.",
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textSecondary,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (referenceBitmap == null) {
        Text("Render Atmosphere", style = MaterialTheme.typography.labelSmall, color = voltColors.textMuted)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          styles.forEach { styleName ->
            FilterChip(
              selected = selectedStyle == styleName,
              onClick = { onStyleSelected(styleName) },
              label = { Text(styleName) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = voltColors.slateGlass,
                labelColor = voltColors.textSecondary,
                selectedContainerColor = voltColors.cyanAccent.copy(alpha = 0.2f),
                selectedLabelColor = voltColors.cyanAccent,
              ),
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
      }

      OutlinedTextField(
        value = prompt,
        onValueChange = onPromptChange,
        label = {
          Text(
            if (referenceBitmap == null) "Describe the EV concept to generate"
            else "Describe edits to apply to your EV photo",
          )
        },
        placeholder = { Text("e.g., 900V electric superbike or futuristic Class 8 e-lorry...") },
        minLines = 3,
        maxLines = 5,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = voltColors.amberPower,
          unfocusedBorderColor = voltColors.borderSubtle,
          focusedContainerColor = voltColors.voidBackground,
          unfocusedContainerColor = voltColors.voidBackground,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("studio_prompt_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "Multi-Vehicle Studio Presets",
        style = MaterialTheme.typography.labelSmall,
        color = voltColors.textMuted,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val labels = listOf("Hyper-Sedan", "Electric Superbike", "Class 8 E-Lorry", "Metro E-Bus", "Emerald Edit")
        presets.forEachIndexed { idx, presetText ->
          FilterChip(
            selected = prompt == presetText,
            onClick = { onPromptChange(presetText) },
            label = { Text(labels[idx]) },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = voltColors.slateGlass,
              labelColor = voltColors.textSecondary,
              selectedContainerColor = voltColors.amberPower.copy(alpha = 0.2f),
              selectedLabelColor = voltColors.amberPower,
            ),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Button(
        onClick = onGenerateOrEdit,
        enabled = prompt.isNotBlank() && imageGenUiState !is ImageGenUiState.Loading,
        colors = ButtonDefaults.buttonColors(
          containerColor = voltColors.amberPower,
          contentColor = voltColors.voidBackground,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("generate_ev_image_button"),
      ) {
        if (imageGenUiState is ImageGenUiState.Loading) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = voltColors.voidBackground,
            strokeWidth = 2.dp,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Rendering EV Concept...")
        } else {
          Icon(
            imageVector = if (referenceBitmap == null) Icons.Filled.AutoAwesome else Icons.Filled.Brush,
            contentDescription = "Generate or edit image",
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (referenceBitmap == null) "Generate Concept Render" else "Apply AI Photo Edit",
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    when (imageGenUiState) {
      is ImageGenUiState.Idle -> Unit
      is ImageGenUiState.Loading -> {
        VoltGlassCard(borderColor = voltColors.amberPower.copy(alpha = 0.45f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              color = voltColors.amberPower,
              strokeWidth = 2.5.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Synthesizing High-Resolution Render",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Model gemini-nano-banana-2.1 is rendering (typically 15–45 seconds)...",
                style = MaterialTheme.typography.bodySmall,
                color = voltColors.textSecondary,
              )
            }
          }
        }
      }

      is ImageGenUiState.Error -> {
        VoltGlassCard(borderColor = voltColors.crimsonAlert.copy(alpha = 0.6f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.ErrorOutline,
              contentDescription = "Generation error",
              tint = voltColors.crimsonAlert,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = imageGenUiState.message,
              style = MaterialTheme.typography.bodyMedium,
              color = voltColors.crimsonAlert,
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedButton(
            onClick = onGenerateOrEdit,
            border = BorderStroke(1.dp, voltColors.crimsonAlert.copy(alpha = 0.6f)),
          ) {
            Text("Retry Generation", color = voltColors.crimsonAlert)
          }
        }
      }

      is ImageGenUiState.Success -> {
        VoltGlassCard(borderColor = voltColors.cyanAccent.copy(alpha = 0.55f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Generated Studio Render",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            TelemetryPill(text = "Nano Banana 2.1", accentColor = voltColors.cyanAccent)
          }
          Spacer(modifier = Modifier.height(10.dp))
          Image(
            bitmap = imageGenUiState.bitmap.asImageBitmap(),
            contentDescription = "Generated EV concept render",
            modifier = Modifier
              .fillMaxWidth()
              .height(250.dp)
              .clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = imageGenUiState.promptUsed,
            style = MaterialTheme.typography.bodySmall,
            color = voltColors.textSecondary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedButton(
            onClick = { onUseOutputAsReference(imageGenUiState.bitmap) },
            border = BorderStroke(1.dp, voltColors.amberPower.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(
              imageVector = Icons.Filled.Brush,
              contentDescription = "Edit this generated render",
              tint = voltColors.amberPower,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Use This Render as Edit Reference", color = voltColors.amberPower)
          }
        }
      }
    }
  }
}

@Composable
private fun AdvisorChatSection(
  messages: List<AdvisorMessage>,
  input: String,
  onInputChange: (String) -> Unit,
  onSend: (String) -> Unit,
) {
  val voltColors = LocalVoltColors.current
  val quickQuestions = listOf(
    "Compare LFP vs NMC 811 for heavy electric lorries & buses",
    "Which countries lead electric motorcycle & scooter manufacturing?",
    "Explain the lifecycle of an EV battery from mining to recycling",
  )

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    VoltGlassCard(borderColor = voltColors.violetAccent.copy(alpha = 0.45f)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Live EV Engineering Advisor",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        TelemetryPill(text = "gemini-3.8-flash", accentColor = voltColors.violetAccent)
      }
      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        quickQuestions.forEach { q ->
          Surface(
            color = voltColors.slateGlass,
            border = BorderStroke(1.dp, voltColors.violetAccent.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSend(q) },
          ) {
            Text(
              text = q,
              style = MaterialTheme.typography.labelSmall,
              color = voltColors.violetAccent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        messages.forEach { msg ->
          Surface(
            color = if (msg.isUser) voltColors.cyanAccent.copy(alpha = 0.14f) else voltColors.voidBackground.copy(alpha = 0.8f),
            border = BorderStroke(
              1.dp,
              if (msg.isUser) voltColors.cyanAccent.copy(alpha = 0.45f) else voltColors.borderSubtle,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = if (msg.isUser) "YOU" else if (msg.isStreaming) "FIND EV AI (STREAMING)" else "FIND EV AI",
                style = MaterialTheme.typography.labelSmall,
                color = if (msg.isUser) voltColors.cyanAccent else voltColors.violetAccent,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = msg.text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = input,
          onValueChange = onInputChange,
          placeholder = { Text("Ask about any EV, plant, battery, lorry, or bike...") },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = voltColors.violetAccent,
            unfocusedBorderColor = voltColors.borderSubtle,
            focusedContainerColor = voltColors.voidBackground,
            unfocusedContainerColor = voltColors.voidBackground,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("advisor_chat_input"),
        )
        Button(
          onClick = { onSend(input) },
          enabled = input.isNotBlank(),
          colors = ButtonDefaults.buttonColors(
            containerColor = voltColors.violetAccent,
            contentColor = voltColors.voidBackground,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .height(52.dp)
            .testTag("advisor_send_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Send prompt to AI Advisor",
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun InsightSubCard(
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
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = tint,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = tint,
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = body.ifBlank { "No specific visual telemetry observed." },
        style = MaterialTheme.typography.bodySmall,
        color = voltColors.textSecondary,
      )
    }
  }
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? =
  try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      val source = ImageDecoder.createSource(context.contentResolver, uri)
      ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
        decoder.isMutableRequired = true
      }
    } else {
      @Suppress("DEPRECATION")
      MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    }
  } catch (_: Exception) {
    null
  }
