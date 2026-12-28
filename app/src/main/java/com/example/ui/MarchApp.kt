package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.ActiveSimulationScreen
import com.example.ui.screens.DebriefScreen
import com.example.ui.screens.FieldToolsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LetterDetailScreen
import com.example.ui.screens.ProtocolHomeScreen
import com.example.ui.screens.SimulatorSetupScreen
import com.example.ui.theme.MarchTheme
import com.example.viewmodel.AppDestination
import com.example.viewmodel.MarchViewModel
import com.example.viewmodel.RootTab

private data class NavTabItem(
    val tab: RootTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavTabItem(RootTab.PROTOCOL, R.string.nav_protocol, Icons.Filled.Shield, Icons.Outlined.Shield),
    NavTabItem(RootTab.SIMULATOR, R.string.nav_simulator, Icons.Filled.MedicalServices, Icons.Outlined.MedicalServices),
    NavTabItem(RootTab.TOOLS, R.string.nav_tools, Icons.Filled.Timer, Icons.Outlined.Timer),
    NavTabItem(RootTab.HISTORY, R.string.nav_history, Icons.Filled.Analytics, Icons.Outlined.Analytics)
)

@Composable
fun MarchApp(viewModel: MarchViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val activePhase by viewModel.activeCarePhase.collectAsStateWithLifecycle()
    val completedSteps by viewModel.completedProtocolSteps.collectAsStateWithLifecycle()
    val quickCheckAnswers by viewModel.quickCheckAnswers.collectAsStateWithLifecycle()
    val generatorConfig by viewModel.generatorConfig.collectAsStateWithLifecycle()
    val simState by viewModel.simulationState.collectAsStateWithLifecycle()
    val history by viewModel.debriefHistory.collectAsStateWithLifecycle()
    val tourniquets by viewModel.tourniquets.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()

    val showChrome = destination is AppDestination.Tabs
    val hasActiveSim = simState != null && simState?.isFinished == false

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp && showChrome

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MarchTheme.colors.textMuted,
                                    unselectedTextColor = MarchTheme.colors.textMuted
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes), style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MarchTheme.colors.textMuted,
                                    unselectedTextColor = MarchTheme.colors.textMuted
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val dest = destination) {
                        is AppDestination.Tabs -> {
                            when (selectedTab) {
                                RootTab.PROTOCOL -> ProtocolHomeScreen(
                                    activeCarePhase = activePhase,
                                    completedSteps = completedSteps,
                                    isDarkMode = prefs.darkMode,
                                    hasActiveSimulation = hasActiveSim,
                                    onSelectCarePhase = viewModel::setCarePhase,
                                    onOpenLetter = viewModel::openLetter,
                                    onOpenSimulator = { viewModel.selectTab(RootTab.SIMULATOR) },
                                    onResumeSimulation = viewModel::resumeActiveSimulationIfAny,
                                    onToggleDarkMode = viewModel::toggleDarkMode
                                )
                                RootTab.SIMULATOR -> SimulatorSetupScreen(
                                    config = generatorConfig,
                                    hasActiveSimulation = hasActiveSim,
                                    onUpdateEnvironment = viewModel::updateEnvironment,
                                    onUpdatePhase = viewModel::updateGeneratorPhase,
                                    onUpdateDifficulty = viewModel::updateDifficulty,
                                    onUpdateVictimCount = viewModel::updateVictimCount,
                                    onGenerateAndStart = viewModel::generateAndStartCase,
                                    onResumeActive = viewModel::resumeActiveSimulationIfAny,
                                    onStartPreset = viewModel::startPresetCase
                                )
                                RootTab.TOOLS -> FieldToolsScreen(
                                    tourniquets = tourniquets,
                                    nowMillis = nowMillis,
                                    onAddTourniquet = viewModel::addTourniquet,
                                    onToggleReassessed = viewModel::toggleTourniquetReassessed,
                                    onToggleRemoved = viewModel::markTourniquetRemoved,
                                    onDeleteTourniquet = viewModel::deleteTourniquet
                                )
                                RootTab.HISTORY -> HistoryScreen(
                                    history = history,
                                    isDarkMode = prefs.darkMode,
                                    defaultDifficulty = prefs.defaultDifficulty,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onUpdateDefaultDifficulty = viewModel::setDefaultDifficulty,
                                    onOpenDebrief = viewModel::openDebrief,
                                    onClearHistory = viewModel::clearHistory,
                                    onStartTraining = { viewModel.selectTab(RootTab.SIMULATOR) }
                                )
                            }
                        }
                        is AppDestination.LetterDetail -> LetterDetailScreen(
                            letter = dest.letter,
                            activeCarePhase = activePhase,
                            completedSteps = completedSteps,
                            quickCheckAnswers = quickCheckAnswers,
                            onToggleStep = viewModel::toggleProtocolStep,
                            onResetChecklist = { viewModel.resetLetterChecklist(dest.letter) },
                            onSelectCarePhase = viewModel::setCarePhase,
                            onAnswerQuickCheck = viewModel::answerQuickCheck,
                            onBack = viewModel::navigateBack
                        )
                        is AppDestination.ActiveSimulation -> {
                            val currentSim = simState
                            if (currentSim != null) {
                                ActiveSimulationScreen(
                                    state = currentSim,
                                    onSelectVictim = viewModel::selectVictim,
                                    onSelectStep = viewModel::selectSimulationStep,
                                    onSelectDiagnosis = viewModel::selectDiagnosisOption,
                                    onSelectIntervention = viewModel::selectInterventionOption,
                                    onSubmitDecision = viewModel::submitCurrentDecision,
                                    onNextStepOrFinish = viewModel::advanceToNextPendingStepOrFinish,
                                    onFinishEarly = viewModel::finishSimulation,
                                    onBack = viewModel::navigateBack
                                )
                            } else {
                                viewModel.navigateBack()
                            }
                        }
                        is AppDestination.Debrief -> {
                            val record = history.find { it.id == dest.debriefId } ?: history.firstOrNull()
                            if (record != null) {
                                DebriefScreen(
                                    debrief = record,
                                    onNewCase = {
                                        viewModel.selectTab(RootTab.SIMULATOR)
                                    },
                                    onBackToHistory = viewModel::navigateBack
                                )
                            } else {
                                viewModel.navigateBack()
                            }
                        }
                    }
                }
            }
        }
    }
}
