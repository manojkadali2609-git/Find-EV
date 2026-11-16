package com.example.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.remote.EvPhotoResolver
import com.example.ui.auth.AuthScreen
import com.example.ui.components.ComparisonDockBar
import com.example.ui.components.MetallicRedShadowBackdrop
import com.example.ui.screens.AiLabScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.ConfiguratorScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.theme.LocalVoltColors
import com.example.ui.viewmodel.VoltSpecViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object VoltRoutes {
  const val EXPLORE = "explore"
  const val COMPARE = "compare"
  const val AI_LAB = "ai_lab"
  const val GARAGE = "garage"
  const val CONFIGURATOR = "configurator"
}

private data class NavTab(
  val route: String,
  val labelRes: Int,
  val icon: ImageVector,
  val testTag: String,
)

private val TopTabs = listOf(
  NavTab(VoltRoutes.EXPLORE, R.string.nav_explore, Icons.Filled.ElectricCar, "nav_explore"),
  NavTab(VoltRoutes.COMPARE, R.string.nav_compare, Icons.Filled.CompareArrows, "nav_compare"),
  NavTab(VoltRoutes.AI_LAB, R.string.nav_ai_lab, Icons.Filled.AutoAwesome, "nav_ai_lab"),
  NavTab(VoltRoutes.GARAGE, R.string.nav_garage, Icons.Filled.Garage, "nav_garage"),
)

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { auth ->
    trySend(auth.currentUser)
  }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun VoltSpecApp() {
  val currentUser by remember { Firebase.auth.authStateFlow() }
    .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

  val activeUser = currentUser
  if (activeUser == null) {
    AuthScreen(onAuthSuccess = {})
  } else {
    key(activeUser.uid) {
      val vm: VoltSpecViewModel = viewModel(
        key = activeUser.uid,
        factory = VoltSpecViewModel.provideFactory(activeUser.uid),
      )
      AuthenticatedVoltSpecShell(viewModel = vm)
    }
  }
}

@Composable
private fun AuthenticatedVoltSpecShell(viewModel: VoltSpecViewModel) {
  val voltColors = LocalVoltColors.current
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: VoltRoutes.EXPLORE
  val snackbarHostState = remember { SnackbarHostState() }

  val context = LocalContext.current
  val vehicles by viewModel.filteredVehicles.collectAsStateWithLifecycle()
  val allVehicles by viewModel.allVehicles.collectAsStateWithLifecycle()
  val availableCountries by viewModel.availableCountries.collectAsStateWithLifecycle()
  val filterState by viewModel.filterState.collectAsStateWithLifecycle()
  val rangeCycle by viewModel.rangeCycle.collectAsStateWithLifecycle()
  val unitSystem by viewModel.unitSystem.collectAsStateWithLifecycle()
  val priceCurrency by viewModel.priceCurrency.collectAsStateWithLifecycle()
  val activeConfig by viewModel.activeConfig.collectAsStateWithLifecycle()
  val compareSlots by viewModel.compareSlots.collectAsStateWithLifecycle()
  val differencesOnly by viewModel.differencesOnly.collectAsStateWithLifecycle()
  val compareVerdictState by viewModel.compareVerdictState.collectAsStateWithLifecycle()
  val advisorMessages by viewModel.advisorMessages.collectAsStateWithLifecycle()
  val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
  val evLookupUiState by viewModel.evLookupUiState.collectAsStateWithLifecycle()
  val visionUiState by viewModel.visionUiState.collectAsStateWithLifecycle()
  val imageGenUiState by viewModel.imageGenUiState.collectAsStateWithLifecycle()
  val studioPrefillPrompt by viewModel.studioPrefillPrompt.collectAsStateWithLifecycle()
  val savedConfigsState by viewModel.savedConfigsState.collectAsStateWithLifecycle()
  val savedComparisonsState by viewModel.savedComparisonsState.collectAsStateWithLifecycle()

  LaunchedEffect(allVehicles.size) {
    if (allVehicles.isNotEmpty()) {
      EvPhotoResolver.prewarmCatalog(context.applicationContext, allVehicles)
    }
  }

  LaunchedEffect(statusBanner) {
    val msg = statusBanner
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearBanner()
    }
  }

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  val compareIds = remember(compareSlots) { compareSlots.map { it.vehicle.id }.toSet() }
  val showCompareDock = currentRoute == VoltRoutes.EXPLORE || currentRoute == VoltRoutes.CONFIGURATOR

  MetallicRedShadowBackdrop(modifier = Modifier.fillMaxSize()) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize(),
    ) {
    val useNavigationRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavigationRail) {
        NavigationRail(
          containerColor = voltColors.carbonSurface,
          contentColor = voltColors.cyanAccent,
          modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding(),
        ) {
          TopTabs.forEach { tab ->
            val selected = currentRoute == tab.route ||
              (tab.route == VoltRoutes.EXPLORE && currentRoute == VoltRoutes.CONFIGURATOR)
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(tab.route) },
              icon = {
                TabIconWithBadge(
                  tab = tab,
                  compareCount = compareSlots.size,
                )
              },
              label = { Text(stringResource(tab.labelRes)) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = voltColors.cyanAccent,
                selectedTextColor = voltColors.cyanAccent,
                indicatorColor = voltColors.cyanAccent.copy(alpha = 0.16f),
                unselectedIconColor = voltColors.textSecondary,
                unselectedTextColor = voltColors.textSecondary,
              ),
              modifier = Modifier.testTag(tab.testTag),
            )
          }
        }
      }

      Scaffold(
        containerColor = voltColors.voidBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          Column(modifier = Modifier.fillMaxWidth()) {
            if (showCompareDock) {
              ComparisonDockBar(
                slots = compareSlots,
                onOpenCompare = { navigateToTab(VoltRoutes.COMPARE) },
              )
            }
            if (!useNavigationRail && currentRoute != VoltRoutes.CONFIGURATOR) {
              NavigationBar(
                containerColor = voltColors.carbonSurface,
                contentColor = voltColors.cyanAccent,
                windowInsets = WindowInsets.navigationBars,
              ) {
                TopTabs.forEach { tab ->
                  val selected = currentRoute == tab.route
                  NavigationBarItem(
                    selected = selected,
                    onClick = { navigateToTab(tab.route) },
                    icon = {
                      TabIconWithBadge(
                        tab = tab,
                        compareCount = compareSlots.size,
                      )
                    },
                    label = { Text(stringResource(tab.labelRes)) },
                    colors = NavigationBarItemDefaults.colors(
                      selectedIconColor = voltColors.cyanAccent,
                      selectedTextColor = voltColors.cyanAccent,
                      indicatorColor = voltColors.cyanAccent.copy(alpha = 0.16f),
                      unselectedIconColor = voltColors.textSecondary,
                      unselectedTextColor = voltColors.textSecondary,
                    ),
                    modifier = Modifier.testTag(tab.testTag),
                  )
                }
              }
            }
          }
        },
        modifier = Modifier.weight(1f),
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(innerPadding),
        ) {
          NavHost(
            navController = navController,
            startDestination = VoltRoutes.EXPLORE,
            enterTransition = {
              fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing)) +
                slideIntoContainer(
                  AnimatedContentTransitionScope.SlideDirection.Start,
                  tween(300, easing = FastOutSlowInEasing),
                ) { it / 14 }
            },
            exitTransition = {
              fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
              fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing))
            },
            popExitTransition = {
              fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                slideOutOfContainer(
                  AnimatedContentTransitionScope.SlideDirection.End,
                  tween(280, easing = FastOutSlowInEasing),
                ) { it / 14 }
            },
          ) {
            composable(VoltRoutes.EXPLORE) {
              ExploreScreen(
                vehicles = vehicles,
                availableCountries = availableCountries,
                filterState = filterState,
                rangeCycle = rangeCycle,
                unitSystem = unitSystem,
                priceCurrency = priceCurrency,
                compareIds = compareIds,
                evLookupUiState = evLookupUiState,
                onSearchChange = viewModel::updateSearchQuery,
                onCategorySelected = viewModel::updateCategory,
                onCountrySelected = viewModel::updateSelectedCountry,
                onToggleGroupByCountry = viewModel::toggleGroupByCountry,
                onLaunchStatusSelected = viewModel::updateLaunchStatusFilter,
                onSegmentSelected = viewModel::updateSegment,
                onToggle800Volt = viewModel::toggleOnly800Volt,
                onChemistrySelected = viewModel::updateChemistryFilter,
                onCycleSelected = viewModel::setRangeCycle,
                onToggleUnit = viewModel::toggleUnitSystem,
                onToggleCurrency = viewModel::togglePriceCurrency,
                onOpenConfigurator = { ev ->
                  viewModel.openConfigurator(ev)
                  navController.navigate(VoltRoutes.CONFIGURATOR)
                },
                onToggleCompare = viewModel::toggleVehicleInCompare,
                onLookupGlobalEv = viewModel::lookupGlobalEv,
                onResetLookup = viewModel::resetLookupState,
              )
            }

            composable(VoltRoutes.CONFIGURATOR) {
              ConfiguratorScreen(
                config = activeConfig,
                rangeCycle = rangeCycle,
                unitSystem = unitSystem,
                priceCurrency = priceCurrency,
                onBack = { navController.popBackStack() },
                onSelectTrim = viewModel::selectTrim,
                onSelectBatteryTier = viewModel::selectBatteryTier,
                onSelectPaint = viewModel::selectPaint,
                onSelectWheel = viewModel::selectWheel,
                onSelectInterior = viewModel::selectInterior,
                onCycleSelected = viewModel::setRangeCycle,
                onToggleUnit = viewModel::toggleUnitSystem,
                onToggleCurrency = viewModel::togglePriceCurrency,
                onSaveToGarage = viewModel::saveActiveConfigToGarage,
                onAddToCompare = { viewModel.addConfigToCompare(activeConfig) },
                onRenderInAiStudio = {
                  viewModel.prepareAiStudioFromActiveConfig()
                  navigateToTab(VoltRoutes.AI_LAB)
                },
              )
            }

            composable(VoltRoutes.COMPARE) {
              CompareScreen(
                slots = compareSlots,
                allVehicles = allVehicles,
                rangeCycle = rangeCycle,
                unitSystem = unitSystem,
                priceCurrency = priceCurrency,
                differencesOnly = differencesOnly,
                compareVerdictState = compareVerdictState,
                evLookupUiState = evLookupUiState,
                onCycleSelected = viewModel::setRangeCycle,
                onToggleUnit = viewModel::toggleUnitSystem,
                onToggleCurrency = viewModel::togglePriceCurrency,
                onToggleDifferencesOnly = viewModel::setDifferencesOnly,
                onSetSlot = viewModel::setCompareSlot,
                onSetSlotBatteryTier = viewModel::setCompareSlotBatteryTier,
                onRemoveSlot = viewModel::removeCompareSlot,
                onSaveComparison = { viewModel.saveCurrentComparison() },
                onGenerateAiVerdict = viewModel::generateComparisonAiVerdict,
                onLookupAndAddToCompare = viewModel::lookupAndSetCompareSlot,
                onResetLookup = viewModel::resetLookupState,
                onOpenConfigurator = { ev ->
                  viewModel.openConfigurator(ev)
                  navController.navigate(VoltRoutes.CONFIGURATOR)
                },
              )
            }

            composable(VoltRoutes.AI_LAB) {
              AiLabScreen(
                visionUiState = visionUiState,
                imageGenUiState = imageGenUiState,
                advisorMessages = advisorMessages,
                studioPrefillPrompt = studioPrefillPrompt,
                onAnalyzePhoto = viewModel::analyzeEvPhoto,
                onGenerateOrEditImage = viewModel::generateOrEditEvRender,
                onSendAdvisorPrompt = viewModel::sendAdvisorPrompt,
                onOpenMatchedCatalogEv = { evId ->
                  if (viewModel.openConfiguratorById(evId)) {
                    navController.navigate(VoltRoutes.CONFIGURATOR)
                  }
                },
                onAddMatchedEvToCompare = { evId ->
                  allVehicles.firstOrNull { it.id == evId }?.let { ev ->
                    viewModel.addConfigToCompare(VoltSpecViewModel.defaultConfigFor(ev))
                    navigateToTab(VoltRoutes.COMPARE)
                  }
                },
              )
            }

            composable(VoltRoutes.GARAGE) {
              GarageScreen(
                savedConfigsState = savedConfigsState,
                savedComparisonsState = savedComparisonsState,
                rangeCycle = rangeCycle,
                unitSystem = unitSystem,
                priceCurrency = priceCurrency,
                onCycleSelected = viewModel::setRangeCycle,
                onToggleUnit = viewModel::toggleUnitSystem,
                onToggleCurrency = viewModel::togglePriceCurrency,
                onLoadSavedConfig = { saved ->
                  if (viewModel.loadSavedConfigIntoConfigurator(saved)) {
                    navController.navigate(VoltRoutes.CONFIGURATOR)
                  }
                },
                onDeleteSavedConfig = viewModel::deleteSavedConfig,
                onLoadSavedComparison = { savedComp ->
                  if (viewModel.loadSavedComparison(savedComp)) {
                    navigateToTab(VoltRoutes.COMPARE)
                  }
                },
                onDeleteSavedComparison = viewModel::deleteSavedComparison,
                onExploreClick = { navigateToTab(VoltRoutes.EXPLORE) },
              )
            }
          }
        }
      }
    }
    }
  }
}

@Composable
private fun TabIconWithBadge(
  tab: NavTab,
  compareCount: Int,
) {
  val voltColors = LocalVoltColors.current
  val label = stringResource(tab.labelRes)
  if (tab.route == VoltRoutes.COMPARE && compareCount > 0) {
    BadgedBox(
      badge = {
        Badge(
          containerColor = voltColors.emeraldWinner,
          contentColor = voltColors.voidBackground,
        ) {
          Text(compareCount.toString())
        }
      },
    ) {
      Icon(imageVector = tab.icon, contentDescription = label)
    }
  } else {
    Icon(imageVector = tab.icon, contentDescription = label)
  }
}
