package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.ClinicHubScreen
import com.example.ui.screens.ClinicalHistoryScreen
import com.example.ui.screens.DentalAtlasScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.theme.OdontoSimTheme
import com.example.viewmodel.ClinicViewModel
import com.example.viewmodel.SimulatorViewModel

private const val ROUTE_CLINIC = "clinic"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_ATLAS = "atlas"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_SIMULATOR = "simulator/{caseId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OdontoSimTheme {
                OdontoSimApp()
            }
        }
    }
}

@Composable
fun OdontoSimApp(
    clinicViewModel: ClinicViewModel = viewModel(),
    simulatorViewModel: SimulatorViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_CLINIC

    val preferences by clinicViewModel.preferences.collectAsStateWithLifecycle()
    val shiftState by clinicViewModel.shiftState.collectAsStateWithLifecycle()
    val aiLevelNotice by clinicViewModel.aiLevelNotice.collectAsStateWithLifecycle()
    val isGeneratingLevel by clinicViewModel.isGeneratingLevel.collectAsStateWithLifecycle()
    val lockFeedbackMessage by clinicViewModel.lockFeedbackMessage.collectAsStateWithLifecycle()
    val latestPromotion by clinicViewModel.latestPromotion.collectAsStateWithLifecycle()

    val showMainNav = currentRoute == ROUTE_CLINIC ||
        currentRoute == ROUTE_HISTORY ||
        currentRoute == ROUTE_ATLAS ||
        currentRoute == ROUTE_SETTINGS
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 640

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showMainNav && !isWideScreen) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == ROUTE_CLINIC,
                        onClick = {
                            navController.navigate(ROUTE_CLINIC) {
                                popUpTo(ROUTE_CLINIC) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_CLINIC) Icons.Filled.MedicalServices else Icons.Outlined.MedicalServices,
                                contentDescription = "Clínica"
                            )
                        },
                        label = { Text("Clínica") },
                        modifier = Modifier.testTag("nav_clinic")
                    )
                    NavigationBarItem(
                        selected = currentRoute == ROUTE_HISTORY,
                        onClick = {
                            navController.navigate(ROUTE_HISTORY) {
                                popUpTo(ROUTE_CLINIC)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_HISTORY) Icons.Filled.History else Icons.Outlined.History,
                                contentDescription = "Historial Clínico"
                            )
                        },
                        label = { Text("Historial") },
                        modifier = Modifier.testTag("nav_history")
                    )
                    NavigationBarItem(
                        selected = currentRoute == ROUTE_ATLAS,
                        onClick = {
                            navController.navigate(ROUTE_ATLAS) {
                                popUpTo(ROUTE_CLINIC)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_ATLAS) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = "Atlas Dental"
                            )
                        },
                        label = { Text("Atlas") },
                        modifier = Modifier.testTag("nav_atlas")
                    )
                    NavigationBarItem(
                        selected = currentRoute == ROUTE_SETTINGS,
                        onClick = {
                            navController.navigate(ROUTE_SETTINGS) {
                                popUpTo(ROUTE_CLINIC)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = "Ajustes"
                            )
                        },
                        label = { Text("Ajustes") },
                        modifier = Modifier.testTag("nav_settings")
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize()) {
            if (showMainNav && isWideScreen) {
                NavigationRail {
                    NavigationRailItem(
                        selected = currentRoute == ROUTE_CLINIC,
                        onClick = {
                            navController.navigate(ROUTE_CLINIC) {
                                popUpTo(ROUTE_CLINIC) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_CLINIC) Icons.Filled.MedicalServices else Icons.Outlined.MedicalServices,
                                contentDescription = "Clínica"
                            )
                        },
                        label = { Text("Clínica") }
                    )
                    NavigationRailItem(
                        selected = currentRoute == ROUTE_HISTORY,
                        onClick = {
                            navController.navigate(ROUTE_HISTORY) {
                                popUpTo(ROUTE_CLINIC)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_HISTORY) Icons.Filled.History else Icons.Outlined.History,
                                contentDescription = "Historial"
                            )
                        },
                        label = { Text("Historial") }
                    )
                    NavigationRailItem(
                        selected = currentRoute == ROUTE_ATLAS,
                        onClick = {
                            navController.navigate(ROUTE_ATLAS) {
                                popUpTo(ROUTE_CLINIC)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_ATLAS) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = "Atlas"
                            )
                        },
                        label = { Text("Atlas") }
                    )
                    NavigationRailItem(
                        selected = currentRoute == ROUTE_SETTINGS,
                        onClick = {
                            navController.navigate(ROUTE_SETTINGS) {
                                popUpTo(ROUTE_CLINIC)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = "Ajustes"
                            )
                        },
                        label = { Text("Ajustes") }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_CLINIC
                ) {
                    composable(ROUTE_CLINIC) {
                        ClinicHubScreen(
                            shiftState = shiftState,
                            preferences = preferences,
                            aiLevelNotice = aiLevelNotice,
                            isGeneratingLevel = isGeneratingLevel,
                            lockFeedbackMessage = lockFeedbackMessage,
                            latestPromotion = latestPromotion,
                            onStartCase = { caseId ->
                                navController.navigate("simulator/$caseId")
                            },
                            onStartPractice = { type, level ->
                                val practice = clinicViewModel.launchPracticeCase(type, level)
                                if (practice != null) {
                                    navController.navigate("simulator/${practice.id}")
                                }
                            },
                            onSelectKnowledgeLevel = { level ->
                                clinicViewModel.selectKnowledgeLevel(level)
                            },
                            onSelectDay = { day -> clinicViewModel.switchToDay(day) },
                            onAdvanceNextDay = { clinicViewModel.advanceToNextDay() },
                            onGenerateAiDay = { clinicViewModel.generateAiDynamicDay() },
                            onDismissAiNotice = { clinicViewModel.dismissAiNotice() },
                            onDismissLockFeedback = { clinicViewModel.dismissLockFeedback() },
                            onDismissPromotion = { clinicViewModel.dismissPromotion() },
                            onAddEmergencyCase = { clinicViewModel.addEmergencyCase() },
                            onToggleGuidedMode = { clinicViewModel.setGuidedMode(it) },
                            onToggleHaptics = { clinicViewModel.setHapticsEnabled(it) },
                            onToggleSound = { clinicViewModel.setSoundEnabled(it) },
                            onToggleShowFullMouth = { clinicViewModel.setShowFullMouth(it) },
                            onOpenHistory = {
                                navController.navigate(ROUTE_HISTORY) {
                                    popUpTo(ROUTE_CLINIC)
                                    launchSingleTop = true
                                }
                            },
                            contentPadding = innerPadding
                        )
                    }
                    composable(ROUTE_HISTORY) {
                        ClinicalHistoryScreen(
                            historyEntries = shiftState.clinicalHistory,
                            progression = shiftState.progression,
                            onPracticeSimilar = { type, level ->
                                val safeLevel = if (shiftState.progression.isKnowledgeLevelUnlocked(level)) {
                                    level
                                } else {
                                    shiftState.progression.maxUnlockedKnowledgeLevel
                                }
                                val practice = clinicViewModel.launchPracticeCase(type, safeLevel)
                                if (practice != null) {
                                    navController.navigate("simulator/${practice.id}")
                                }
                            },
                            onGoToClinic = {
                                navController.navigate(ROUTE_CLINIC) {
                                    popUpTo(ROUTE_CLINIC) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            contentPadding = innerPadding
                        )
                    }
                    composable(ROUTE_ATLAS) {
                        DentalAtlasScreen(contentPadding = innerPadding)
                    }
                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            onApplyPreset = { clinicViewModel.applyQualityPreset(it) },
                            onUpdatePreferences = { clinicViewModel.updatePreferences(it) },
                            onResetDefaults = { clinicViewModel.resetPreferencesToDefaults() },
                            contentPadding = innerPadding
                        )
                    }
                    composable(
                        route = ROUTE_SIMULATOR,
                        arguments = listOf(navArgument("caseId") { type = NavType.StringType })
                    ) { entry ->
                        val caseId = entry.arguments?.getString("caseId") ?: ""
                        val clinicalCase = clinicViewModel.findCaseById(caseId)
                            ?: shiftState.dayCases.first()
                        SimulatorScreen(
                            clinicalCase = clinicalCase,
                            preferences = preferences,
                            progression = shiftState.progression,
                            latestPromotion = latestPromotion,
                            viewModel = simulatorViewModel,
                            onToggleSound = { clinicViewModel.setSoundEnabled(it) },
                            onToggleShowFullMouth = { clinicViewModel.setShowFullMouth(it) },
                            onApplyPreset = { clinicViewModel.applyQualityPreset(it) },
                            onUpdatePreferences = { clinicViewModel.updatePreferences(it) },
                            onResetPreferences = { clinicViewModel.resetPreferencesToDefaults() },
                            onLearnAiFixRule = { clinicViewModel.learnAiFixRule(it) },
                            onClearLearnedAiFixes = { clinicViewModel.clearLearnedAiFixes() },
                            onProcedureCompleted = { result ->
                                clinicViewModel.recordCaseResult(result)
                            },
                            onResultConfirmed = { result ->
                                clinicViewModel.recordCaseResult(result)
                                navController.popBackStack()
                            },
                            onContinueNextCase = { result ->
                                val nextCase = clinicViewModel.recordAndGetNextCase(result, clinicalCase)
                                navController.navigate("simulator/${nextCase.id}") {
                                    popUpTo("simulator/$caseId") { inclusive = true }
                                }
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
