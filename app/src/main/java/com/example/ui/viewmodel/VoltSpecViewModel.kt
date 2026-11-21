package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.catalog.GlobalEvCatalog
import com.example.data.repository.EvVisionAnalysis
import com.example.data.repository.FirebaseAiRepository
import com.example.data.repository.GarageRepository
import com.example.data.repository.LocalGarageStore
import com.example.domain.model.ActiveEvConfig
import com.example.domain.model.BatteryTier
import com.example.domain.model.CountryRegistry
import com.example.domain.model.EvCategory
import com.example.domain.model.EvRegion
import com.example.domain.model.EvSegment
import com.example.domain.model.EvVehicle
import com.example.domain.model.LaunchStatus
import com.example.domain.model.PriceCurrency
import com.example.domain.model.RangeCycle
import com.example.domain.model.SavedComparison
import com.example.domain.model.SavedEvConfig
import com.example.domain.model.UnitSystem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "VoltSpecViewModel"

sealed interface StreamUiState<out T> {
  data object Loading : StreamUiState<Nothing>
  data class Success<T>(val data: T) : StreamUiState<T>
  data class Error(val message: String) : StreamUiState<Nothing>
}

sealed interface VisionUiState {
  data object Idle : VisionUiState
  data object Loading : VisionUiState
  data class Success(val analysis: EvVisionAnalysis) : VisionUiState
  data class Error(val message: String) : VisionUiState
}

sealed interface ImageGenUiState {
  data object Idle : ImageGenUiState
  data object Loading : ImageGenUiState
  data class Success(val bitmap: Bitmap, val promptUsed: String) : ImageGenUiState
  data class Error(val message: String) : ImageGenUiState
}

sealed interface EvLookupUiState {
  data object Idle : EvLookupUiState
  data object Loading : EvLookupUiState
  data class Success(val vehicle: EvVehicle) : EvLookupUiState
  data class Error(val message: String) : EvLookupUiState
}

sealed interface AiTextUiState {
  data object Idle : AiTextUiState
  data object Loading : AiTextUiState
  data class Streaming(val text: String) : AiTextUiState
  data class Success(val text: String) : AiTextUiState
  data class Error(val message: String) : AiTextUiState
}

data class AdvisorMessage(
  val id: Long,
  val isUser: Boolean,
  val text: String,
  val isStreaming: Boolean = false,
)

data class CatalogFilterState(
  val searchQuery: String = "",
  val category: EvCategory = EvCategory.ALL,
  val selectedCountry: String = "All Countries",
  val groupByCountry: Boolean = true,
  val region: EvRegion = EvRegion.ALL,
  val segment: EvSegment = EvSegment.ALL,
  val launchStatusFilter: LaunchStatus? = null,
  val only800Volt: Boolean = false,
  val chemistryFilter: String = "All",
)

class VoltSpecViewModel(
  private val garageRepository: GarageRepository?,
  private val localGarageStore: LocalGarageStore?,
  private val aiRepository: FirebaseAiRepository,
  private val currentUserId: String,
) : ViewModel() {

  private val starterCatalog = GlobalEvCatalog.starterCatalog()
  private val _baseCatalog = MutableStateFlow(starterCatalog)
  private val _aiAddedVehicles = MutableStateFlow<List<EvVehicle>>(emptyList())
  private val _filterState = MutableStateFlow(CatalogFilterState())
  val filterState: StateFlow<CatalogFilterState> = _filterState.asStateFlow()

  private val _rangeCycle = MutableStateFlow(RangeCycle.WLTP)
  val rangeCycle: StateFlow<RangeCycle> = _rangeCycle.asStateFlow()

  private val _unitSystem = MutableStateFlow(UnitSystem.METRIC)
  val unitSystem: StateFlow<UnitSystem> = _unitSystem.asStateFlow()

  private val _priceCurrency = MutableStateFlow(PriceCurrency.USD)
  val priceCurrency: StateFlow<PriceCurrency> = _priceCurrency.asStateFlow()

  val allVehicles: StateFlow<List<EvVehicle>> = combine(_aiAddedVehicles, _baseCatalog) { extra, base ->
    extra + base
  }.stateIn(viewModelScope, SharingStarted.Eagerly, starterCatalog)

  init {
    viewModelScope.launch {
      val fullCatalog = withContext(Dispatchers.Default) {
        GlobalEvCatalog.defaultCatalog()
      }
      _baseCatalog.value = fullCatalog
    }
  }

  val availableCountries: StateFlow<List<Pair<String, Int>>> = allVehicles
    .map { list ->
      list.groupingBy { CountryRegistry.primaryCountry(it.country) }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { it.key to it.value }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

  val filteredVehicles: StateFlow<List<EvVehicle>> = combine(allVehicles, _filterState) { list, filter ->
    list.filter { ev ->
      val queryMatch = if (filter.searchQuery.isBlank()) {
        true
      } else {
        val lifecycle = ev.resolvedLifecycle()
        "${ev.brand} ${ev.model} ${ev.country} ${ev.category.label} ${ev.tagline} ${lifecycle.inventedLocation} ${lifecycle.manufacturedLocation}".contains(filter.searchQuery, ignoreCase = true) ||
          ev.trims.any { it.name.contains(filter.searchQuery, ignoreCase = true) || it.battery.chemistry.contains(filter.searchQuery, ignoreCase = true) }
      }
      val categoryMatch = filter.category == EvCategory.ALL || ev.category == filter.category
      val countryMatch = filter.selectedCountry == "All Countries" ||
        CountryRegistry.primaryCountry(ev.country).equals(filter.selectedCountry, ignoreCase = true)
      val regionMatch = filter.region == EvRegion.ALL || ev.region == filter.region
      val segmentMatch = filter.segment == EvSegment.ALL || ev.segment == filter.segment
      val statusMatch = filter.launchStatusFilter == null || ev.launchStatus == filter.launchStatusFilter
      val voltMatch = !filter.only800Volt || ev.trims.any { it.battery.architectureVolts >= 800 }
      val chemMatch = filter.chemistryFilter == "All" || ev.trims.any {
        it.battery.chemistry.contains(filter.chemistryFilter, ignoreCase = true)
      }
      queryMatch && categoryMatch && countryMatch && regionMatch && segmentMatch && statusMatch && voltMatch && chemMatch
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), starterCatalog)

  private val _activeConfig = MutableStateFlow(defaultConfigFor(starterCatalog.first()))
  val activeConfig: StateFlow<ActiveEvConfig> = _activeConfig.asStateFlow()

  private val _compareSlots = MutableStateFlow<List<ActiveEvConfig>>(
    listOfNotNull(
      starterCatalog.firstOrNull { it.id == "lucid_air" }?.let(::defaultConfigFor),
      starterCatalog.firstOrNull { it.id == "porsche_taycan" }?.let(::defaultConfigFor),
      starterCatalog.firstOrNull { it.id == "xiaomi_su7" }?.let(::defaultConfigFor),
    ),
  )
  val compareSlots: StateFlow<List<ActiveEvConfig>> = _compareSlots.asStateFlow()

  private val _differencesOnly = MutableStateFlow(false)
  val differencesOnly: StateFlow<Boolean> = _differencesOnly.asStateFlow()

  private val _statusBanner = MutableStateFlow<String?>(null)
  val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

  // AI States
  private val _visionUiState = MutableStateFlow<VisionUiState>(VisionUiState.Idle)
  val visionUiState: StateFlow<VisionUiState> = _visionUiState.asStateFlow()

  private val _imageGenUiState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
  val imageGenUiState: StateFlow<ImageGenUiState> = _imageGenUiState.asStateFlow()

  private val _studioPrefillPrompt = MutableStateFlow("")
  val studioPrefillPrompt: StateFlow<String> = _studioPrefillPrompt.asStateFlow()

  private val _evLookupUiState = MutableStateFlow<EvLookupUiState>(EvLookupUiState.Idle)
  val evLookupUiState: StateFlow<EvLookupUiState> = _evLookupUiState.asStateFlow()

  private val _compareVerdictState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
  val compareVerdictState: StateFlow<AiTextUiState> = _compareVerdictState.asStateFlow()
  private var verdictJob: Job? = null

  private val _advisorMessages = MutableStateFlow<List<AdvisorMessage>>(
    listOf(
      AdvisorMessage(
        id = 1L,
        isUser = false,
        text = "Welcome to Find EV Super Hub & AI Advisor. Ask me anything about EV engineering—cars, bikes, trucks, lorries, buses, battery chemistries, fast-charging physics, or factory origin.",
      ),
    ),
  )
  val advisorMessages: StateFlow<List<AdvisorMessage>> = _advisorMessages.asStateFlow()
  private var advisorJob: Job? = null

  // Garage Streams (uses LocalGarageStore when Sign-In is disabled; Firestore when signed in)
  val savedConfigsState: StateFlow<StreamUiState<List<SavedEvConfig>>> =
    if (currentUserId.isNotBlank() && garageRepository != null) {
      garageRepository.observeSavedConfigs(currentUserId)
        .map<List<SavedEvConfig>, StreamUiState<List<SavedEvConfig>>> { StreamUiState.Success(it) }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val root = firestoreError ?: error
          Log.w(TAG, "Error observing saved configs", root)
          emit(StreamUiState.Error(root.message ?: "Failed to load saved configurations."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StreamUiState.Loading)
    } else {
      (localGarageStore?.configs ?: MutableStateFlow(emptyList()))
        .map<List<SavedEvConfig>, StreamUiState<List<SavedEvConfig>>> { StreamUiState.Success(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, StreamUiState.Success(emptyList()))
    }

  val savedComparisonsState: StateFlow<StreamUiState<List<SavedComparison>>> =
    if (currentUserId.isNotBlank() && garageRepository != null) {
      garageRepository.observeSavedComparisons(currentUserId)
        .map<List<SavedComparison>, StreamUiState<List<SavedComparison>>> { StreamUiState.Success(it) }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val root = firestoreError ?: error
          Log.w(TAG, "Error observing saved comparisons", root)
          emit(StreamUiState.Error(root.message ?: "Failed to load saved comparisons."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StreamUiState.Loading)
    } else {
      (localGarageStore?.comparisons ?: MutableStateFlow(emptyList()))
        .map<List<SavedComparison>, StreamUiState<List<SavedComparison>>> { StreamUiState.Success(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, StreamUiState.Success(emptyList()))
    }

  fun clearBanner() {
    _statusBanner.value = null
  }

  fun updateSearchQuery(query: String) {
    _filterState.update { it.copy(searchQuery = query) }
  }

  fun updateCategory(category: EvCategory) {
    _filterState.update { it.copy(category = category) }
  }

  fun updateSelectedCountry(country: String) {
    _filterState.update { it.copy(selectedCountry = country) }
  }

  fun toggleGroupByCountry() {
    _filterState.update { it.copy(groupByCountry = !it.groupByCountry) }
  }

  fun updateRegion(region: EvRegion) {
    _filterState.update { it.copy(region = region) }
  }

  fun updateSegment(segment: EvSegment) {
    _filterState.update { it.copy(segment = segment) }
  }

  fun toggleOnly800Volt() {
    _filterState.update { it.copy(only800Volt = !it.only800Volt) }
  }

  fun updateChemistryFilter(chem: String) {
    _filterState.update { it.copy(chemistryFilter = chem) }
  }

  fun updateLaunchStatusFilter(status: LaunchStatus?) {
    _filterState.update { it.copy(launchStatusFilter = status) }
  }

  fun setRangeCycle(cycle: RangeCycle) {
    _rangeCycle.value = cycle
  }

  fun toggleUnitSystem() {
    _unitSystem.update {
      if (it == UnitSystem.METRIC) UnitSystem.IMPERIAL else UnitSystem.METRIC
    }
  }

  fun togglePriceCurrency() {
    _priceCurrency.update {
      if (it == PriceCurrency.USD) PriceCurrency.INR else PriceCurrency.USD
    }
  }

  fun setPriceCurrency(currency: PriceCurrency) {
    _priceCurrency.value = currency
  }

  fun setDifferencesOnly(enabled: Boolean) {
    _differencesOnly.value = enabled
  }

  fun openConfigurator(vehicle: EvVehicle) {
    _activeConfig.value = defaultConfigFor(vehicle)
  }

  fun openConfiguratorById(vehicleId: String): Boolean {
    val found = GlobalEvCatalog.findById(vehicleId, _aiAddedVehicles.value) ?: return false
    _activeConfig.value = defaultConfigFor(found)
    return true
  }

  fun selectTrim(trimId: String) {
    _activeConfig.update { cfg ->
      val trim = cfg.vehicle.trims.firstOrNull { it.id == trimId } ?: return@update cfg
      cfg.copy(trim = trim)
    }
  }

  fun selectBatteryTier(tier: BatteryTier) {
    _activeConfig.update { cfg ->
      val trim = cfg.vehicle.trims.firstOrNull { it.batteryTier == tier } ?: return@update cfg
      cfg.copy(trim = trim)
    }
  }

  fun selectPaint(paintName: String) {
    _activeConfig.update { cfg ->
      val paint = cfg.vehicle.paints.firstOrNull { it.name == paintName } ?: return@update cfg
      cfg.copy(paint = paint)
    }
  }

  fun selectWheel(sizeInches: Int) {
    _activeConfig.update { cfg ->
      val wheel = cfg.vehicle.wheels.firstOrNull { it.sizeInches == sizeInches } ?: return@update cfg
      cfg.copy(wheel = wheel)
    }
  }

  fun selectInterior(interiorName: String) {
    _activeConfig.update { cfg ->
      val interior = cfg.vehicle.interiors.firstOrNull { it.name == interiorName } ?: return@update cfg
      cfg.copy(interior = interior)
    }
  }

  fun toggleVehicleInCompare(vehicle: EvVehicle) {
    val existingIndex = _compareSlots.value.indexOfFirst { it.vehicle.id == vehicle.id }
    if (existingIndex >= 0) {
      _compareSlots.update { list -> list.toMutableList().apply { removeAt(existingIndex) } }
      _compareVerdictState.value = AiTextUiState.Idle
      _statusBanner.value = "Removed ${vehicle.brand} ${vehicle.model} from Compare"
    } else {
      addConfigToCompare(defaultConfigFor(vehicle))
    }
  }

  fun addConfigToCompare(config: ActiveEvConfig) {
    _compareVerdictState.value = AiTextUiState.Idle
    _compareSlots.update { current ->
      val existingIdx = current.indexOfFirst { it.vehicle.id == config.vehicle.id }
      if (existingIdx >= 0) {
        current.toMutableList().apply { set(existingIdx, config) }.also {
          _statusBanner.value = "Updated ${config.vehicle.brand} ${config.vehicle.model} trim in Compare"
        }
      } else if (current.size < 3) {
        _statusBanner.value = "Added ${config.vehicle.brand} ${config.vehicle.model} to Compare (${current.size + 1}/3)"
        current + config
      } else {
        _statusBanner.value = "Replaced slot 3 with ${config.vehicle.brand} ${config.vehicle.model}"
        current.dropLast(1) + config
      }
    }
  }

  fun setCompareSlot(index: Int, config: ActiveEvConfig) {
    _compareVerdictState.value = AiTextUiState.Idle
    _compareSlots.update { current ->
      val mutable = current.toMutableList()
      if (index in mutable.indices) {
        mutable[index] = config
      } else if (mutable.size < 3) {
        mutable.add(config)
      }
      mutable
    }
  }

  fun setCompareSlotBatteryTier(index: Int, tier: BatteryTier) {
    _compareVerdictState.value = AiTextUiState.Idle
    _compareSlots.update { current ->
      val existing = current.getOrNull(index) ?: return@update current
      val matchingTrim = existing.vehicle.trims.firstOrNull { it.batteryTier == tier } ?: return@update current
      current.toMutableList().apply { set(index, existing.copy(trim = matchingTrim)) }
    }
  }

  fun removeCompareSlot(index: Int) {
    _compareVerdictState.value = AiTextUiState.Idle
    _compareSlots.update { current ->
      if (index in current.indices) {
        current.toMutableList().apply { removeAt(index) }
      } else {
        current
      }
    }
  }

  fun generateComparisonAiVerdict() {
    val slots = _compareSlots.value
    if (slots.size < 2) return
    verdictJob?.cancel()
    verdictJob = viewModelScope.launch {
      _compareVerdictState.value = AiTextUiState.Loading
      try {
        var finalOutput = ""
        aiRepository.streamComparisonVerdict(slots, _rangeCycle.value, _unitSystem.value).collect { partial ->
          finalOutput = partial
          _compareVerdictState.value = AiTextUiState.Streaming(partial)
        }
        _compareVerdictState.value = AiTextUiState.Success(finalOutput)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "AI comparison verdict failed", e)
        _compareVerdictState.value = AiTextUiState.Error(e.localizedMessage ?: "Could not generate AI comparison verdict.")
      }
    }
  }

  fun sendAdvisorPrompt(question: String) {
    val trimmed = question.trim()
    if (trimmed.isEmpty()) return
    advisorJob?.cancel()

    val userMsgId = System.currentTimeMillis()
    val aiMsgId = userMsgId + 1
    val historyPairs = _advisorMessages.value.map { it.isUser to it.text } + (true to trimmed)

    _advisorMessages.update {
      it + AdvisorMessage(userMsgId, isUser = true, text = trimmed) +
        AdvisorMessage(aiMsgId, isUser = false, text = "Analyzing global EV specs...", isStreaming = true)
    }

    advisorJob = viewModelScope.launch {
      try {
        var finalText = ""
        aiRepository.streamEvAdvisorReply(historyPairs, trimmed).collect { partial ->
          finalText = partial
          _advisorMessages.update { msgs ->
            msgs.map { if (it.id == aiMsgId) it.copy(text = partial, isStreaming = true) else it }
          }
        }
        _advisorMessages.update { msgs ->
          msgs.map { if (it.id == aiMsgId) it.copy(text = finalText, isStreaming = false) else it }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "AI Advisor stream failed", e)
        _advisorMessages.update { msgs ->
          msgs.map {
            if (it.id == aiMsgId) {
              it.copy(
                text = "Error: ${e.localizedMessage ?: "AI Advisor request failed. Please try again."}",
                isStreaming = false,
              )
            } else {
              it
            }
          }
        }
      }
    }
  }

  fun saveActiveConfigToGarage(notes: String? = null) {
    val cfg = _activeConfig.value
    viewModelScope.launch {
      try {
        val model = SavedEvConfig(
          userId = currentUserId.ifBlank { "local_tester" },
          evId = cfg.vehicle.id,
          brand = cfg.vehicle.brand,
          model = cfg.vehicle.model,
          trimId = cfg.trim.id,
          trimName = cfg.trim.name,
          paintName = cfg.paint.name,
          paintHex = cfg.paint.hexColor,
          wheelSizeInches = cfg.wheel.sizeInches,
          interiorName = cfg.interior.name,
          estimatedRangeWltpKm = cfg.effectiveRangeKm(RangeCycle.WLTP),
          batteryChemistry = cfg.trim.battery.chemistry,
          batteryKwh = cfg.trim.battery.usableKwh,
          peakDcKw = cfg.trim.charging.peakDcKw,
          priceUsd = cfg.totalPriceUsd,
          notes = notes?.takeIf { it.isNotBlank() },
        )
        if (currentUserId.isNotBlank() && garageRepository != null) {
          garageRepository.saveConfig(model)
        } else {
          localGarageStore?.saveConfig(model)
        }
        _statusBanner.value = "Saved ${cfg.vehicle.brand} ${cfg.vehicle.model} (${cfg.trim.name}) to Garage"
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _statusBanner.value = e.localizedMessage ?: "Could not save configuration."
      }
    }
  }

  fun deleteSavedConfig(configId: String) {
    viewModelScope.launch {
      try {
        if (currentUserId.isNotBlank() && garageRepository != null) {
          garageRepository.deleteConfig(configId)
        } else {
          localGarageStore?.deleteConfig(configId)
        }
        _statusBanner.value = "Configuration removed from Garage"
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _statusBanner.value = e.localizedMessage ?: "Failed to delete configuration."
      }
    }
  }

  fun loadSavedConfigIntoConfigurator(saved: SavedEvConfig): Boolean {
    val vehicle = GlobalEvCatalog.findById(saved.evId, _aiAddedVehicles.value) ?: return false
    val trim = vehicle.trims.firstOrNull { it.id == saved.trimId } ?: vehicle.trims.first()
    val paint = vehicle.paints.firstOrNull { it.name == saved.paintName } ?: vehicle.paints.first()
    val wheel = vehicle.wheels.firstOrNull { it.sizeInches == saved.wheelSizeInches } ?: vehicle.wheels.first()
    val interior = vehicle.interiors.firstOrNull { it.name == saved.interiorName } ?: vehicle.interiors.first()
    _activeConfig.value = ActiveEvConfig(vehicle, trim, paint, wheel, interior)
    return true
  }

  fun saveCurrentComparison(customTitle: String? = null) {
    val slots = _compareSlots.value
    if (slots.size !in 2..3) {
      _statusBanner.value = "Select 2 or 3 EVs before saving a comparison."
      return
    }
    val title = customTitle?.takeIf { it.isNotBlank() }
      ?: slots.joinToString(" vs ") { "${it.vehicle.brand} ${it.vehicle.model}" }.take(95)
    viewModelScope.launch {
      try {
        val model = SavedComparison(
          userId = currentUserId.ifBlank { "local_tester" },
          title = title,
          slotKeys = slots.map { it.slotKey },
          slotLabels = slots.map { "${it.vehicle.brand} ${it.vehicle.model} ${it.trim.name}" },
          rangeCycle = _rangeCycle.value.name,
        )
        if (currentUserId.isNotBlank() && garageRepository != null) {
          garageRepository.saveComparison(model)
        } else {
          localGarageStore?.saveComparison(model)
        }
        _statusBanner.value = "Saved comparison \"$title\" to Garage"
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _statusBanner.value = e.localizedMessage ?: "Failed to save comparison."
      }
    }
  }

  fun loadSavedComparison(saved: SavedComparison): Boolean {
    val resolved = saved.slotKeys.mapNotNull { key -> decodeSlotKey(key) }
    if (resolved.size < 2) {
      _statusBanner.value = "Some vehicles in that preset are unavailable."
      return false
    }
    _compareSlots.value = resolved.take(3)
    runCatching { RangeCycle.valueOf(saved.rangeCycle) }.getOrNull()?.let { _rangeCycle.value = it }
    return true
  }

  fun deleteSavedComparison(comparisonId: String) {
    viewModelScope.launch {
      try {
        if (currentUserId.isNotBlank() && garageRepository != null) {
          garageRepository.deleteComparison(comparisonId)
        } else {
          localGarageStore?.deleteComparison(comparisonId)
        }
        _statusBanner.value = "Saved comparison deleted"
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _statusBanner.value = e.localizedMessage ?: "Failed to delete comparison."
      }
    }
  }

  fun prepareAiStudioFromActiveConfig() {
    val cfg = _activeConfig.value
    _studioPrefillPrompt.value =
      "Photorealistic automotive studio shot of a ${cfg.vehicle.year} ${cfg.vehicle.brand} ${cfg.vehicle.model} ${cfg.trim.name} (${cfg.vehicle.category.label}) " +
      "finished in ${cfg.paint.name}, wearing ${cfg.wheel.name} wheels, parked in a sleek dark midnight sapphire wind tunnel with soft sky-blue rim lighting"
  }

  fun analyzeEvPhoto(bitmap: Bitmap, question: String) {
    viewModelScope.launch {
      _visionUiState.value = VisionUiState.Loading
      val result = aiRepository.analyzeEvImage(bitmap, question)
      _visionUiState.value = result.fold(
        onSuccess = { VisionUiState.Success(it) },
        onFailure = { VisionUiState.Error(it.message ?: "Image analysis failed.") },
      )
    }
  }

  fun generateOrEditEvRender(prompt: String, referenceBitmap: Bitmap?, styleTag: String = "") {
    if (prompt.isBlank()) {
      _imageGenUiState.value = ImageGenUiState.Error("Enter a visual prompt to create or edit an EV render.")
      return
    }
    viewModelScope.launch {
      _imageGenUiState.value = ImageGenUiState.Loading
      val result = aiRepository.generateOrEditEvImage(prompt, referenceBitmap, styleTag)
      _imageGenUiState.value = result.fold(
        onSuccess = { ImageGenUiState.Success(it, prompt) },
        onFailure = { ImageGenUiState.Error(it.message ?: "Image generation failed.") },
      )
    }
  }

  fun lookupGlobalEv(query: String) {
    if (query.isBlank()) return
    viewModelScope.launch {
      _evLookupUiState.value = EvLookupUiState.Loading
      val result = aiRepository.lookupGlobalEvModel(query.trim())
      _evLookupUiState.value = result.fold(
        onSuccess = { newVehicle ->
          _aiAddedVehicles.update { listOf(newVehicle) + it.filterNot { v -> v.brand.equals(newVehicle.brand, true) && v.model.equals(newVehicle.model, true) } }
          EvLookupUiState.Success(newVehicle)
        },
        onFailure = { EvLookupUiState.Error(it.message ?: "EV lookup failed.") },
      )
    }
  }

  fun resetLookupState() {
    _evLookupUiState.value = EvLookupUiState.Idle
  }

  fun lookupAndSetCompareSlot(query: String, slotIndex: Int) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      _evLookupUiState.value = EvLookupUiState.Loading
      val result = aiRepository.lookupGlobalEvModel(trimmed)
      result.fold(
        onSuccess = { newVehicle ->
          _aiAddedVehicles.update {
            listOf(newVehicle) + it.filterNot { v -> v.brand.equals(newVehicle.brand, true) && v.model.equals(newVehicle.model, true) }
          }
          _evLookupUiState.value = EvLookupUiState.Success(newVehicle)
          setCompareSlot(slotIndex, defaultConfigFor(newVehicle))
          val suffix = if (newVehicle.launchStatus == LaunchStatus.COMING_SOON) " (Coming Soon)" else ""
          _statusBanner.value = "Added ${newVehicle.brand} ${newVehicle.model}$suffix to Compare Slot ${slotIndex + 1}"
        },
        onFailure = { err ->
          _evLookupUiState.value = EvLookupUiState.Error(err.message ?: "EV lookup failed.")
          _statusBanner.value = err.message ?: "Could not fetch \"$trimmed\""
        },
      )
    }
  }

  private fun decodeSlotKey(slotKey: String): ActiveEvConfig? {
    val parts = slotKey.split("|")
    val evId = parts.getOrNull(0) ?: return null
    val vehicle = GlobalEvCatalog.findById(evId, _aiAddedVehicles.value) ?: return null
    val trim = vehicle.trims.firstOrNull { it.id == parts.getOrNull(1) } ?: vehicle.trims.first()
    val paint = vehicle.paints.firstOrNull { it.name == parts.getOrNull(2) } ?: vehicle.paints.first()
    val wheelSize = parts.getOrNull(3)?.toIntOrNull()
    val wheel = vehicle.wheels.firstOrNull { it.sizeInches == wheelSize } ?: vehicle.wheels.first()
    val interior = vehicle.interiors.firstOrNull { it.name == parts.getOrNull(4) } ?: vehicle.interiors.first()
    return ActiveEvConfig(vehicle, trim, paint, wheel, interior)
  }

  companion object {
    fun defaultConfigFor(vehicle: EvVehicle): ActiveEvConfig = ActiveEvConfig(
      vehicle = vehicle,
      trim = vehicle.flagshipTrim(),
      paint = vehicle.paints.first(),
      wheel = vehicle.wheels.first(),
      interior = vehicle.interiors.first(),
    )

    fun provideFactory(currentUserId: String = ""): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val repo = if (currentUserId.isNotBlank()) {
          runCatching {
            val databaseId = app.getString(R.string.firestore_database_id)
            GarageRepository(FirebaseFirestore.getInstance(databaseId))
          }.getOrNull()
        } else {
          null
        }
        VoltSpecViewModel(
          garageRepository = repo,
          localGarageStore = LocalGarageStore(app),
          aiRepository = FirebaseAiRepository(),
          currentUserId = currentUserId,
        )
      }
    }
  }
}
