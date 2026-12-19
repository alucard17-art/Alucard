package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiFixRule
import com.example.ai.AiRepairPlan
import com.example.ai.AiRepairRecord
import com.example.ai.InstructorFeedbackReport
import com.example.data.DentalTool
import com.example.data.ProcedureResult
import com.example.data.ProgressionEvaluator
import com.example.data.PromotionEvent
import com.example.data.QualityPreset
import com.example.data.UserPreferences
import com.example.data.UserProgressionState
import com.example.engine3d.CameraPreset
import com.example.engine3d.Dental3DViewport
import com.example.engine3d.FeedbackTone
import com.example.engine3d.MouthZone
import com.example.engine3d.SimulationSnapshot
import com.example.engine3d.TechniqueIndicator
import com.example.ui.theme.ClinicalMint
import com.example.ui.theme.ClinicalTeal
import com.example.ui.theme.OrAmberWarn
import com.example.ui.theme.OrDangerRed
import com.example.ui.theme.OrDeepBg
import com.example.ui.theme.OrMintGlow
import com.example.ui.theme.OrSuccessGreen
import com.example.ui.theme.OrSurface
import com.example.ui.theme.OrSurfaceElevated
import com.example.viewmodel.SimulatorViewModel
import kotlin.math.roundToInt

@Composable
fun SimulatorScreen(
    clinicalCase: com.example.data.ClinicalCase,
    preferences: UserPreferences,
    progression: UserProgressionState,
    latestPromotion: PromotionEvent?,
    viewModel: SimulatorViewModel,
    onToggleSound: (Boolean) -> Unit,
    onToggleShowFullMouth: (Boolean) -> Unit,
    onApplyPreset: (QualityPreset) -> Unit,
    onUpdatePreferences: ((UserPreferences) -> UserPreferences) -> Unit,
    onResetPreferences: () -> Unit,
    onLearnAiFixRule: (AiFixRule) -> Unit,
    onClearLearnedAiFixes: () -> Unit,
    onProcedureCompleted: (ProcedureResult) -> Unit,
    onResultConfirmed: (ProcedureResult) -> Unit,
    onContinueNextCase: (ProcedureResult) -> Unit,
    onNavigateBack: () -> Unit
) {
    var showRationale by remember(clinicalCase.id) { mutableStateOf(false) }
    var showAiDialog by remember(clinicalCase.id) { mutableStateOf(false) }
    var showRepairDialog by remember(clinicalCase.id) { mutableStateOf(false) }
    var showSettingsOverlay by remember(clinicalCase.id) { mutableStateOf(false) }

    // Master & individual HUD retraction states (independently collapsible or all together)
    var isCleanModeAllCollapsed by remember(clinicalCase.id) { mutableStateOf(preferences.startInCleanMode) }
    var isHeaderCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }
    var isStepGuideCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }
    var isTelemetryCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }
    var isCameraBarsCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }
    var isZoomCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }
    var isRightDockCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }
    var isFeedbackCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }
    var isTiltCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }
    var isToolTrayCollapsed by remember(clinicalCase.id) { mutableStateOf(false) }

    var tiltSliderValue by remember(clinicalCase.id) { mutableFloatStateOf(0f) }
    var selectedCameraPreset by remember(clinicalCase.id) {
        mutableStateOf<CameraPreset?>(
            if (clinicalCase.procedureType == com.example.data.ProcedureType.CLEANING) CameraPreset.FRONT else null
        )
    }

    LaunchedEffect(clinicalCase.id) {
        viewModel.startCase(
            clinicalCase = clinicalCase,
            preferences = preferences,
            onLearnAiFixRule = onLearnAiFixRule
        )
    }

    LaunchedEffect(preferences) {
        viewModel.syncPreferences(preferences)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopSessionMedia()
        }
    }

    val activeCase by viewModel.activeCase.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val activeTool by viewModel.activeTool.collectAsStateWithLifecycle()
    val isCameraMode by viewModel.isCameraMode.collectAsStateWithLifecycle()
    val elapsedSeconds by viewModel.elapsedSeconds.collectAsStateWithLifecycle()
    val completedResult by viewModel.completedResult.collectAsStateWithLifecycle()
    val instructorReport by viewModel.instructorReport.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val activeMouthZone by viewModel.activeMouthZone.collectAsStateWithLifecycle()
    val aiRepairBanner by viewModel.aiRepairBanner.collectAsStateWithLifecycle()
    val lastRepairPlan by viewModel.lastRepairPlan.collectAsStateWithLifecycle()
    val aiRepairLog by viewModel.aiRepairLog.collectAsStateWithLifecycle()
    val isRepairingError by viewModel.isRepairingError.collectAsStateWithLifecycle()

    LaunchedEffect(aiRepairBanner) {
        if (aiRepairBanner != null) {
            kotlinx.coroutines.delay(4500L)
            viewModel.dismissAiRepairBanner()
        }
    }

    LaunchedEffect(completedResult?.attemptId) {
        completedResult?.let { onProcedureCompleted(it) }
    }

    BackHandler {
        when {
            showSettingsOverlay -> showSettingsOverlay = false
            showRepairDialog -> showRepairDialog = false
            showAiDialog -> showAiDialog = false
            else -> onNavigateBack()
        }
    }

    val indicatorColor by animateColorAsState(
        targetValue = when (snapshot.techniqueIndicator) {
            TechniqueIndicator.OPTIMAL -> OrSuccessGreen
            TechniqueIndicator.ANGLE_WARNING -> OrAmberWarn
            TechniqueIndicator.PRESSURE_WARNING, TechniqueIndicator.TISSUE_DANGER -> OrDangerRed
            TechniqueIndicator.READY -> Color(0xFF38BDF8)
        },
        label = "indicatorColor"
    )

    val currentStep = activeCase.steps.getOrNull(snapshot.currentStepIndex)
        ?: activeCase.steps.last()
    val autoHideActive = preferences.autoRetractHudOnTouch && snapshot.isTouchingSurface
    val masterShow = !isCleanModeAllCollapsed && !autoHideActive
    val animateUi = preferences.uiAnimationsEnabled

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrDeepBg)
    ) {
        // Real 3D OpenGL ES 2.0 Viewport
        Dental3DViewport(
            simState = viewModel.simState,
            haptics = viewModel.haptics,
            audio = viewModel.audio,
            renderScale = preferences.renderScale,
            onStepCompleted = { nextStep -> viewModel.onStepCompletedFromEngine(nextStep) },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle color-coded peripheral warning frame when angle or pressure is wrong
        if (snapshot.techniqueIndicator == TechniqueIndicator.ANGLE_WARNING ||
            snapshot.techniqueIndicator == TechniqueIndicator.PRESSURE_WARNING ||
            snapshot.techniqueIndicator == TechniqueIndicator.TISSUE_DANGER
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(3.dp, indicatorColor.copy(alpha = 0.72f))
            )
        }

        val integrityPct = (snapshot.tissueIntegrity * 100).roundToInt()

        // Always-available Compact Corner Strip when Clean Mode / Auto-Retract / Header Hidden is active
        val showCornerMiniBar = !masterShow || !preferences.hudShowHeaderBar || isHeaderCollapsed
        RetractablePanel(
            visible = showCornerMiniBar,
            animate = animateUi,
            enter = fadeIn() + slideInHorizontally { -it },
            exit = fadeOut() + slideOutHorizontally { -it },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = OrSurface.copy(alpha = 0.88f),
                    shape = CircleShape,
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sim_back_collapsed_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a clínica",
                            tint = Color.White
                        )
                    }
                }

                Surface(
                    color = OrSurface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(1.2.dp, OrMintGlow.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                        .clickable {
                            if (isCleanModeAllCollapsed) {
                                isCleanModeAllCollapsed = false
                            } else {
                                isHeaderCollapsed = false
                            }
                        }
                        .testTag("toggle_clean_mode_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(indicatorColor)
                        )
                        Column {
                            Text(
                                text = "Paso ${(snapshot.currentStepIndex + 1).coerceAtMost(activeCase.steps.size)}/${activeCase.steps.size} · ${currentStep.requiredTool.shortName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = OrMintGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isCleanModeAllCollapsed) "Mostrar paneles" else "Ver barra superior",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCDE5EE)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = "Mostrar paneles",
                            tint = OrMintGlow,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    color = OrSurface.copy(alpha = 0.88f),
                    shape = CircleShape,
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                ) {
                    IconButton(
                        onClick = { showSettingsOverlay = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sim_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Abrir configuración",
                            tint = OrMintGlow
                        )
                    }
                }
            }
        }

        // Top Clinical HUD Stack (Master + Individual Collapse Controls)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Header Bar
            RetractablePanel(
                visible = masterShow && preferences.hudShowHeaderBar && !isHeaderCollapsed,
                animate = animateUi,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = OrSurface.copy(alpha = 0.88f),
                            shape = CircleShape,
                            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sim_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver a clínica",
                                    tint = Color.White
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeCase.patientName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activeCase.toothNotation} · ${formatSeconds(elapsedSeconds)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9EB6C2),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Master Clean Mode toggle ("Retraer todo")
                        Surface(
                            color = Color(0xFF103542),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, OrMintGlow.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable { isCleanModeAllCollapsed = true }
                                .testTag("toggle_clean_mode_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VisibilityOff,
                                    contentDescription = "Retraer todo para operar limpio",
                                    tint = OrMintGlow,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Limpiar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrMintGlow
                                )
                            }
                        }

                        // Settings Gear Button
                        Surface(
                            color = OrSurface.copy(alpha = 0.88f),
                            shape = CircleShape,
                            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        ) {
                            IconButton(
                                onClick = { showSettingsOverlay = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sim_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "Abrir ajustes del simulador",
                                    tint = OrMintGlow
                                )
                            }
                        }

                        Surface(
                            color = OrSurface.copy(alpha = 0.88f),
                            shape = CircleShape,
                            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        ) {
                            IconButton(
                                onClick = {
                                    tiltSliderValue = 0f
                                    viewModel.startCase(
                                        clinicalCase = clinicalCase,
                                        preferences = preferences,
                                        onLearnAiFixRule = onLearnAiFixRule
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sim_restart_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Reiniciar caso",
                                    tint = Color.White
                                )
                            }
                        }

                        Surface(
                            color = OrSurface.copy(alpha = 0.88f),
                            shape = CircleShape,
                            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        ) {
                            IconButton(
                                onClick = { onToggleSound(!preferences.soundEnabled) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sim_sound_button")
                            ) {
                                Icon(
                                    imageVector = if (preferences.soundEnabled) {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    },
                                    contentDescription = if (preferences.soundEnabled) "Silenciar sonido" else "Activar sonido",
                                    tint = if (preferences.soundEnabled) OrMintGlow else Color(0xFF9EB6C2)
                                )
                            }
                        }

                        Surface(
                            color = OrSurface.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.5.dp, indicatorColor.copy(alpha = 0.75f), RoundedCornerShape(50))
                                .clickable { isHeaderCollapsed = true }
                                .testTag("collapse_header_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(indicatorColor)
                                )
                                Text(
                                    text = "$integrityPct%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Filled.ExpandLess,
                                    contentDescription = "Retraer barra superior",
                                    tint = Color(0xFF9EB6C2),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showCornerMiniBar && masterShow) {
                Spacer(modifier = Modifier.height(44.dp))
            }

            // 2. Step Guide Card (individually collapsible)
            if (masterShow && preferences.hudShowStepGuide) {
                if (isStepGuideCollapsed) {
                    Surface(
                        color = OrSurface.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, OrMintGlow.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .clickable { isStepGuideCollapsed = false }
                            .testTag("expand_step_guide_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Paso ${(snapshot.currentStepIndex + 1).coerceAtMost(activeCase.steps.size)}/${activeCase.steps.size}: ${currentStep.title} (${(snapshot.stepProgress * 100).roundToInt()}%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = OrMintGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = "Desplegar guía del paso",
                                tint = OrMintGlow,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        color = OrSurface.copy(alpha = 0.90f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.12f), MaterialTheme.shapes.medium)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                activeCase.steps.forEachIndexed { idx, _ ->
                                    val isDone = idx < snapshot.currentStepIndex
                                    val isCurrent = idx == snapshot.currentStepIndex
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                when {
                                                    isDone -> OrSuccessGreen
                                                    isCurrent -> OrMintGlow
                                                    else -> Color.White.copy(alpha = 0.16f)
                                                }
                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Paso ${(snapshot.currentStepIndex + 1).coerceAtMost(activeCase.steps.size)}/${activeCase.steps.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF9EB6C2)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentStep.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OrMintGlow,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = OrSurfaceElevated,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .clickable { showRationale = !showRationale }
                                            .testTag("toggle_rationale_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Info,
                                                contentDescription = "Base clínica",
                                                tint = Color(0xFF7DD3FC),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "¿Por qué?",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFE0F2FE)
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color(0xFF103542),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .border(1.dp, OrMintGlow.copy(alpha = 0.45f), RoundedCornerShape(50))
                                            .clickable { isStepGuideCollapsed = true }
                                            .testTag("collapse_hud_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ChevronLeft,
                                                contentDescription = "Retraer guía",
                                                tint = OrMintGlow,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Retraer",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OrMintGlow
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = currentStep.instruction,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2EFF4)
                            )

                            Surface(
                                color = Color(0xFF0E2C36),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, OrMintGlow.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Build,
                                            contentDescription = null,
                                            tint = OrMintGlow,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Herramienta: ${currentStep.requiredTool.displayName}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OrMintGlow
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.TouchApp,
                                            contentDescription = null,
                                            tint = Color(0xFFA7F3EC),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${currentStep.gestureCoach} · Meta: ${currentStep.requiredTool.optimalAngleGuide}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFA7F3EC)
                                        )
                                    }
                                }
                            }

                            RetractablePanel(visible = showRationale, animate = animateUi) {
                                Surface(
                                    color = Color(0xFF0C2D38),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Base clínica: ${currentStep.clinicalRationale}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFD5EFF7),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { snapshot.stepProgress },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = OrMintGlow,
                                    trackColor = Color.White.copy(alpha = 0.14f)
                                )
                                Text(
                                    text = "${(snapshot.stepProgress * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // 3. Telemetry Chip & Camera Bars Row (individually collapsible)
            if (masterShow && (preferences.hudShowTelemetry || preferences.hudShowCameraBars)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (preferences.hudShowTelemetry) {
                        if (isTelemetryCollapsed) {
                            Surface(
                                color = OrSurface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .border(1.dp, indicatorColor.copy(alpha = 0.6f), RoundedCornerShape(50))
                                    .clickable { isTelemetryCollapsed = false }
                                    .testTag("toggle_telemetry_collapse")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(indicatorColor)
                                    )
                                    Text(
                                        text = "${snapshot.currentAngleDeg}°",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        } else {
                            TechniqueTelemetryChip(
                                snapshot = snapshot,
                                indicatorColor = indicatorColor,
                                onCollapse = { isTelemetryCollapsed = true }
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (preferences.hudShowCameraBars) {
                        Surface(
                            color = OrSurface.copy(alpha = 0.86f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                                .clickable { isCameraBarsCollapsed = !isCameraBarsCollapsed }
                                .testTag("toggle_camera_bars_collapse")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isCameraBarsCollapsed) "Vistas" else "Ocultar vistas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCDE5EE)
                                )
                                Icon(
                                    imageVector = if (isCameraBarsCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                    contentDescription = "Alternar barras de vistas de cámara",
                                    tint = OrMintGlow,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. 5-Angle Clinical Camera Views + Mouth Zones (individually collapsible)
            RetractablePanel(
                visible = masterShow && preferences.hudShowCameraBars && !isCameraBarsCollapsed,
                animate = animateUi
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        items(CameraPreset.entries) { preset ->
                            val isPresetSelected = activeMouthZone == null && selectedCameraPreset == preset
                            Surface(
                                color = if (isPresetSelected) Color(0xFF134E5E) else OrSurface.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (isPresetSelected) OrMintGlow else Color.White.copy(alpha = 0.16f),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable {
                                        selectedCameraPreset = preset
                                        viewModel.setCameraPreset(preset)
                                    }
                                    .testTag("camera_preset_${preset.name.lowercase()}")
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isPresetSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isPresetSelected) OrMintGlow else Color(0xFFD9EEF5),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        items(MouthZone.entries) { zone ->
                            val isSelected = activeMouthZone == zone
                            Surface(
                                color = if (isSelected) OrMintGlow else OrSurface.copy(alpha = 0.84f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (isSelected) OrMintGlow else Color.White.copy(alpha = 0.14f),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable {
                                        selectedCameraPreset = null
                                        viewModel.setMouthZone(zone)
                                    }
                                    .testTag("zone_${zone.name.lowercase()}")
                            ) {
                                Text(
                                    text = zone.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OrDeepBg else Color(0xFFCDE5EE),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Floating Zoom Controls (+ / Focus Target / -) on Middle-Left (individually collapsible)
        if (masterShow && preferences.hudShowZoomControls) {
            if (isZoomCollapsed) {
                Surface(
                    color = OrSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .border(1.dp, OrMintGlow.copy(alpha = 0.4f), RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                        .clickable { isZoomCollapsed = false }
                        .testTag("expand_zoom_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ZoomIn,
                            contentDescription = "Desplegar controles de zoom",
                            tint = OrMintGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Surface(
                    color = OrSurface.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.zoomIn() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("zoom_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ZoomIn,
                                contentDescription = "Acercar cámara",
                                tint = OrMintGlow
                            )
                        }
                        IconButton(
                            onClick = { viewModel.focusTargetTooth() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("focus_target_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CenterFocusStrong,
                                contentDescription = "Enfocar pieza tratada",
                                tint = Color(0xFFD9EEF5)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.zoomOut() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("zoom_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ZoomOut,
                                contentDescription = "Alejar cámara",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = { isZoomCollapsed = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("collapse_zoom_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChevronLeft,
                                contentDescription = "Retraer controles de zoom",
                                tint = Color(0xFF9EB6C2)
                            )
                        }
                    }
                }
            }
        }

        // 6. Floating Right Dock (Instructor IA, Arreglar, Boca Real, Nervios, Cámara/Rotar)
        if (masterShow && preferences.hudShowRightDock) {
            if (isRightDockCollapsed) {
                Surface(
                    color = OrSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .border(1.dp, OrMintGlow.copy(alpha = 0.4f), RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                        .clickable { isRightDockCollapsed = false }
                        .testTag("expand_right_dock_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "Desplegar panel lateral derecho",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = OrMintGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Surface(
                        color = OrSurface.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                            .clickable { isRightDockCollapsed = true }
                            .testTag("collapse_right_dock_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Ocultar",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9EB6C2)
                            )
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Retraer panel lateral",
                                tint = Color(0xFF9EB6C2),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFF103542),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .border(1.dp, OrMintGlow.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .clickable {
                                showAiDialog = true
                                viewModel.askInstructor(null)
                            }
                            .testTag("instructor_ai_button")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Psychology,
                                contentDescription = "Consultar Instructor IA",
                                tint = OrMintGlow,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Instructor",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    val hasRecentFriction = (snapshot.angleWarningCount + snapshot.excessiveForceCount + snapshot.wrongToolCount) > 0
                    Surface(
                        color = if (hasRecentFriction) Color(0xFF0E4A3E) else OrSurface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (hasRecentFriction) OrSuccessGreen else OrMintGlow.copy(alpha = 0.45f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { showRepairDialog = true }
                            .testTag("quick_ai_repair_button")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Healing,
                                contentDescription = "Reportar o reparar error con IA",
                                tint = if (hasRecentFriction) OrSuccessGreen else OrMintGlow,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (snapshot.activeStabilizersCount > 0) "IA (${snapshot.activeStabilizersCount})" else "Arreglar",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        color = if (preferences.showFullMouth) OrMintGlow else OrSurface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (preferences.showFullMouth) OrMintGlow else Color.White.copy(alpha = 0.2f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onToggleShowFullMouth(!preferences.showFullMouth) }
                            .testTag("mouth_view_toggle")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Face,
                                contentDescription = "Alternar vista boca completa o solo dientes",
                                tint = if (preferences.showFullMouth) OrDeepBg else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (preferences.showFullMouth) "Boca Real" else "Solo Dientes",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (preferences.showFullMouth) OrDeepBg else Color.White
                            )
                        }
                    }

                    Surface(
                        color = if (snapshot.showInternalAnatomy) Color(0xFFFACC15) else OrSurface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (snapshot.showInternalAnatomy) Color(0xFFFACC15) else Color.White.copy(alpha = 0.2f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.toggleInternalAnatomy() }
                            .testTag("internal_anatomy_toggle")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Biotech,
                                contentDescription = "Alternar vista de nervios y anatomía interna",
                                tint = if (snapshot.showInternalAnatomy) OrDeepBg else Color(0xFFFACC15),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (snapshot.showInternalAnatomy) "Nervios ON" else "Nervios",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (snapshot.showInternalAnatomy) OrDeepBg else Color.White
                            )
                        }
                    }

                    Surface(
                        color = if (isCameraMode) OrMintGlow else OrSurface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (isCameraMode) OrMintGlow else Color.White.copy(alpha = 0.2f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.toggleCameraMode() }
                            .testTag("camera_mode_toggle")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isCameraMode) Icons.Filled.Cameraswitch else Icons.Filled.PanTool,
                                contentDescription = "Alternar cámara o herramienta",
                                tint = if (isCameraMode) OrDeepBg else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isCameraMode) "Cámara 3D" else "Rotar 3D",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCameraMode) OrDeepBg else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Bottom Controls: Feedback Banner, Tilt Control, Instrument Tray (each individually collapsible)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RetractablePanel(visible = aiRepairBanner != null && masterShow, animate = animateUi) {
                aiRepairBanner?.let { msg ->
                    Surface(
                        color = Color(0xFF064E3B).copy(alpha = 0.95f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .border(1.dp, OrSuccessGreen, RoundedCornerShape(16.dp))
                            .clickable { viewModel.dismissAiRepairBanner() }
                            .testTag("ai_repair_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFECFDF5),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (snapshot.showInternalAnatomy && masterShow) {
                Surface(
                    color = Color(0xFF1E1B12).copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .border(1.dp, Color(0xFFFACC15).copy(alpha = 0.7f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Biotech,
                            contentDescription = null,
                            tint = Color(0xFFFACC15),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (snapshot.requiresNerveAnatomy) {
                                "Caso neurovascular: Dentina · Pulpa · Nervio Alveolar"
                            } else {
                                "Vista interna: Dentina · Pulpa · Nervio Alveolar"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFEF08A)
                        )
                    }
                }
            }

            // 7. Bottom Feedback Banner (individually collapsible)
            if (masterShow && preferences.hudShowFeedbackBanner) {
                if (isFeedbackCollapsed) {
                    Surface(
                        color = OrSurface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                            .clickable { isFeedbackCollapsed = false }
                            .testTag("expand_feedback_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Indicaciones",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCDE5EE)
                            )
                            Icon(
                                imageVector = Icons.Filled.ExpandLess,
                                contentDescription = "Mostrar indicaciones",
                                tint = OrMintGlow,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                } else {
                    val feedbackBg = when (snapshot.feedbackTone) {
                        FeedbackTone.GOOD -> Color(0xFF064E3B).copy(alpha = 0.92f)
                        FeedbackTone.WARNING -> Color(0xFF78350F).copy(alpha = 0.94f)
                        FeedbackTone.DANGER -> Color(0xFF7F1D1D).copy(alpha = 0.95f)
                        FeedbackTone.NEUTRAL -> OrSurface.copy(alpha = 0.90f)
                    }
                    val feedbackBorder = when (snapshot.feedbackTone) {
                        FeedbackTone.GOOD -> OrSuccessGreen
                        FeedbackTone.WARNING -> OrAmberWarn
                        FeedbackTone.DANGER -> OrDangerRed
                        FeedbackTone.NEUTRAL -> Color.White.copy(alpha = 0.16f)
                    }

                    Surface(
                        color = feedbackBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .border(1.dp, feedbackBorder.copy(alpha = 0.8f), RoundedCornerShape(50))
                            .clickable { isFeedbackCollapsed = true }
                            .testTag("collapse_feedback_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (snapshot.feedbackTone == FeedbackTone.WARNING || snapshot.feedbackTone == FeedbackTone.DANGER) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = feedbackBorder,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = snapshot.feedbackText.ifEmpty { activeTool.gestureHint },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = "Retraer indicaciones",
                                tint = Color.White.copy(alpha = 0.65f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 8. Tool Tilt Slider (individually collapsible)
            if (masterShow && preferences.hudShowTiltSlider) {
                if (isTiltCollapsed) {
                    Surface(
                        color = OrSurface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                            .clickable { isTiltCollapsed = false }
                            .testTag("expand_tilt_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Inclinación ${snapshot.currentAngleDeg}°",
                                style = MaterialTheme.typography.labelSmall,
                                color = indicatorColor
                            )
                            Icon(
                                imageVector = Icons.Filled.ExpandLess,
                                contentDescription = "Mostrar barra de inclinación",
                                tint = OrMintGlow,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        color = OrSurface.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Inclinación",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9EB6C2)
                            )
                            Slider(
                                value = tiltSliderValue,
                                onValueChange = {
                                    tiltSliderValue = it
                                    viewModel.setToolTiltOffset(it)
                                },
                                valueRange = -25f..35f,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tool_tilt_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = OrMintGlow,
                                    activeTrackColor = OrMintGlow,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                            Text(
                                text = "${snapshot.currentAngleDeg}°",
                                style = MaterialTheme.typography.labelMedium,
                                color = indicatorColor
                            )
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = "Retraer inclinación",
                                tint = Color(0xFF9EB6C2),
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { isTiltCollapsed = true }
                                    .testTag("collapse_tilt_button")
                            )
                        }
                    }
                }
            }

            // 9. Bottom Tactile Instrument Tray (individually collapsible)
            if (masterShow && preferences.hudShowToolTray) {
                if (isToolTrayCollapsed) {
                    Surface(
                        color = OrSurface.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, OrMintGlow.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clickable { isToolTrayCollapsed = false }
                            .testTag("expand_tool_tray_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = toolIcon(activeTool),
                                contentDescription = null,
                                tint = OrMintGlow,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${activeTool.shortName} · Ver instrumentos",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Filled.ExpandLess,
                                contentDescription = "Mostrar bandeja de instrumentos",
                                tint = OrMintGlow,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(activeCase.tools, key = { it.id }) { tool ->
                                val isSelected = tool == activeTool && !isCameraMode
                                val isRecommended = preferences.guidedMode && currentStep.requiredTool == tool
                                val stepOrder = activeCase.steps.indexOfFirst { it.requiredTool == tool }
                                    .takeIf { it >= 0 }?.plus(1)
                                InstrumentTrayChip(
                                    tool = tool,
                                    stepOrder = stepOrder,
                                    isSelected = isSelected,
                                    isRecommended = isRecommended,
                                    onClick = { viewModel.selectTool(tool) }
                                )
                            }
                        }
                        Surface(
                            color = OrSurface.copy(alpha = 0.88f),
                            shape = CircleShape,
                            modifier = Modifier
                                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                .clickable { isToolTrayCollapsed = true }
                                .testTag("collapse_tool_tray_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = "Retraer instrumentos",
                                tint = Color(0xFF9EB6C2),
                                modifier = Modifier.padding(8.dp).size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Interactive AI Dental Instructor Overlay
        if (showAiDialog && completedResult == null) {
            InstructorAiOverlayDialog(
                report = instructorReport,
                isLoading = isAiLoading,
                onAskQuestion = { q -> viewModel.askInstructor(q) },
                onOpenRepair = {
                    showAiDialog = false
                    showRepairDialog = true
                },
                onDismiss = { showAiDialog = false }
            )
        }

        // AI Error Diagnosis & Self-Healing Overlay
        if (showRepairDialog && completedResult == null) {
            AiErrorRepairDialog(
                snapshot = snapshot,
                learnedRules = preferences.learnedAiFixes,
                lastPlan = lastRepairPlan,
                repairLog = aiRepairLog,
                isRepairing = isRepairingError,
                onRunRepair = { desc ->
                    tiltSliderValue = 0f
                    viewModel.reportAndRepairError(desc, onLearnAiFixRule)
                },
                onClearRules = onClearLearnedAiFixes,
                onDismiss = { showRepairDialog = false }
            )
        }

        // Clinical Debrief Result Overlay when procedure finishes
        completedResult?.let { result ->
            ProcedureDebriefOverlay(
                result = result,
                severityLevel = clinicalCase.severityLevel,
                progression = progression,
                latestPromotion = latestPromotion,
                instructorReport = instructorReport,
                onRetry = {
                    tiltSliderValue = 0f
                    viewModel.startCase(
                        clinicalCase = clinicalCase,
                        preferences = preferences,
                        onLearnAiFixRule = onLearnAiFixRule
                    )
                },
                onContinueNextCase = { onContinueNextCase(result) },
                onFinishAndRecord = { onResultConfirmed(result) }
            )
        }

        // In-Simulator Settings Overlay (dismissible without leaving case)
        if (showSettingsOverlay && completedResult == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF040B0E).copy(alpha = 0.78f))
            ) {
                SettingsScreen(
                    preferences = preferences,
                    onApplyPreset = onApplyPreset,
                    onUpdatePreferences = onUpdatePreferences,
                    onResetDefaults = onResetPreferences,
                    onCloseOverlay = { showSettingsOverlay = false }
                )
            }
        }
    }
}

@Composable
private fun RetractablePanel(
    visible: Boolean,
    animate: Boolean,
    enter: EnterTransition = fadeIn() + expandVertically(),
    exit: ExitTransition = fadeOut() + shrinkVertically(),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (animate) {
        AnimatedVisibility(
            visible = visible,
            enter = enter,
            exit = exit,
            modifier = modifier
        ) {
            content()
        }
    } else if (visible) {
        Box(modifier = modifier) {
            content()
        }
    }
}

@Composable
private fun TechniqueTelemetryChip(
    snapshot: SimulationSnapshot,
    indicatorColor: Color,
    onCollapse: () -> Unit
) {
    val statusLabel = when (snapshot.techniqueIndicator) {
        TechniqueIndicator.READY -> "Listo"
        TechniqueIndicator.OPTIMAL -> "Técnica Óptima"
        TechniqueIndicator.ANGLE_WARNING -> "Ángulo Incorrecto"
        TechniqueIndicator.PRESSURE_WARNING -> "Presión Excesiva"
        TechniqueIndicator.TISSUE_DANGER -> "Riesgo Tisular"
    }
    val pressurePct = (snapshot.pressureLevel * 100).roundToInt()

    Surface(
        color = OrSurface.copy(alpha = 0.90f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .border(1.dp, indicatorColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .clickable(onClick = onCollapse)
            .testTag("toggle_telemetry_collapse")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(indicatorColor)
            )
            Text(
                text = "$statusLabel · ${snapshot.currentAngleDeg}° · F:$pressurePct%",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
            Icon(
                imageVector = Icons.Filled.ExpandLess,
                contentDescription = "Retraer telemetría",
                tint = Color(0xFF9EB6C2),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun InstrumentTrayChip(
    tool: DentalTool,
    stepOrder: Int?,
    isSelected: Boolean,
    isRecommended: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        isSelected -> OrMintGlow
        isRecommended -> Color(0xFF133B44)
        else -> OrSurface.copy(alpha = 0.92f)
    }
    val borderColor = when {
        isSelected -> OrMintGlow
        isRecommended -> OrMintGlow.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.16f)
    }
    val contentColor = if (isSelected) OrDeepBg else Color.White
    val prefix = if (stepOrder != null) "$stepOrder. " else ""

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("tool_${tool.id}")
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = toolIcon(tool),
                contentDescription = tool.displayName,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = "$prefix${tool.shortName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor
                )
                if (isRecommended && !isSelected) {
                    Text(
                        text = "Usar ahora",
                        style = MaterialTheme.typography.labelSmall,
                        color = OrMintGlow
                    )
                }
            }
        }
    }
}

@Composable
private fun InstructorAiOverlayDialog(
    report: InstructorFeedbackReport?,
    isLoading: Boolean,
    onAskQuestion: (String?) -> Unit,
    onOpenRepair: () -> Unit,
    onDismiss: () -> Unit
) {
    var questionText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040B0E).copy(alpha = 0.82f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = OrSurface),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .border(1.dp, OrMintGlow.copy(alpha = 0.45f), MaterialTheme.shapes.extraLarge)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = OrMintGlow
                        )
                        Column {
                            Text(
                                text = "Instructor Clínico IA",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Evaluación de técnica en vivo",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9EB6C2)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar instructor",
                            tint = Color.White
                        )
                    }
                }

                // Required Firebase / sample mode notice
                Surface(
                    color = Color(0xFF78350F).copy(alpha = 0.35f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, OrAmberWarn.copy(alpha = 0.55f), MaterialTheme.shapes.small)
                ) {
                    Text(
                        text = report?.noticeBanner
                            ?: "Modo de muestra (sin Firebase): las respuestas en vivo de Gemini requieren habilitar Firebase AI Logic.",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(10.dp)
                    )
                }

                if (isLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = OrMintGlow,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Analizando ángulo, fuerza y tejido...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                } else if (report != null) {
                    InstructorInfoBlock(
                        title = "Lo que estás haciendo bien",
                        body = report.whatIsGood,
                        accent = OrSuccessGreen
                    )
                    InstructorInfoBlock(
                        title = "Qué debes corregir",
                        body = report.whatNeedsCorrection,
                        accent = OrAmberWarn
                    )
                    InstructorInfoBlock(
                        title = "Indicación del instructor",
                        body = report.nextActionTip,
                        accent = OrMintGlow
                    )
                    report.answerToQuestion?.let { ans ->
                        InstructorInfoBlock(
                            title = "Respuesta a tu pregunta",
                            body = ans,
                            accent = Color(0xFF38BDF8)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val quickPrompts = listOf(
                        "Evaluar técnica",
                        "¿Cómo mejoro el ángulo?",
                        "¿Por qué hubo alerta de presión?",
                        "Consejo en infección"
                    )
                    items(quickPrompts) { prompt ->
                        Surface(
                            color = OrSurfaceElevated,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, OrMintGlow.copy(alpha = 0.35f), RoundedCornerShape(50))
                                .clickable {
                                    if (prompt == "Evaluar técnica") onAskQuestion(null)
                                    else onAskQuestion(prompt)
                                }
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD9EEF5),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        placeholder = {
                            Text(
                                text = "Pregunta al instructor...",
                                color = Color(0xFF8AA4B1)
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = OrMintGlow,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = OrMintGlow,
                        shape = CircleShape,
                        modifier = Modifier.clickable {
                            val q = questionText.trim()
                            if (q.isNotEmpty()) {
                                onAskQuestion(q)
                                questionText = ""
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Enviar pregunta",
                            tint = OrDeepBg,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenRepair,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("instructor_open_repair_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Healing,
                        contentDescription = null,
                        tint = OrSuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("¿Viste un error o fallo? Arreglar con IA", color = OrMintGlow)
                }
            }
        }
    }
}

@Composable
private fun AiErrorRepairDialog(
    snapshot: SimulationSnapshot,
    learnedRules: Set<AiFixRule>,
    lastPlan: AiRepairPlan?,
    repairLog: List<AiRepairRecord>,
    isRepairing: Boolean,
    onRunRepair: (String?) -> Unit,
    onClearRules: () -> Unit,
    onDismiss: () -> Unit
) {
    var errorReportText by remember { mutableStateOf("") }
    val quickIssues = listOf(
        "El paso no avanza",
        "Cámara o boca mal enfocada",
        "Ángulo de herramienta falla",
        "Presión muy sensible",
        "Herramienta bloqueada",
        "Nervios o raíz no se ven bien"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040B0E).copy(alpha = 0.84f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = OrSurface),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .border(1.dp, OrSuccessGreen.copy(alpha = 0.5f), MaterialTheme.shapes.extraLarge)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Healing,
                            contentDescription = null,
                            tint = OrSuccessGreen
                        )
                        Column {
                            Text(
                                text = "Auto-Reparación IA",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Corrige fallos al instante y evita que se repitan",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9EB6C2)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar reparación IA",
                            tint = Color.White
                        )
                    }
                }

                // Live Self-Healing Telemetry Summary
                Surface(
                    color = Color(0xFF0C232C),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vigilancia automática activa",
                                style = MaterialTheme.typography.labelMedium,
                                color = OrMintGlow
                            )
                            Text(
                                text = "Auto-correcciones en sesión: ${snapshot.aiRepairedCount} · Reglas permanentes: ${learnedRules.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD5E6EC)
                            )
                        }
                        if (learnedRules.isNotEmpty()) {
                            Surface(
                                color = OrSurfaceElevated,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.clickable { onClearRules() }
                            ) {
                                Text(
                                    text = "Restablecer",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF9EB6C2),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "¿Qué problema detectaste?",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickIssues) { issue ->
                        Surface(
                            color = OrSurfaceElevated,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, OrMintGlow.copy(alpha = 0.4f), RoundedCornerShape(50))
                                .clickable { onRunRepair(issue) }
                                .testTag("quick_issue_${issue.hashCode()}")
                        ) {
                            Text(
                                text = issue,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD9EEF5),
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = errorReportText,
                    onValueChange = { errorReportText = it },
                    placeholder = {
                        Text(
                            text = "Describe el error si viste otro fallo...",
                            color = Color(0xFF8AA4B1)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OrSuccessGreen,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onRunRepair(errorReportText.trim().ifEmpty { null })
                        errorReportText = ""
                    },
                    enabled = !isRepairing,
                    colors = ButtonDefaults.buttonColors(containerColor = OrSuccessGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_repair_submit_button")
                ) {
                    if (isRepairing) {
                        CircularProgressIndicator(
                            color = OrDeepBg,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (isRepairing) "Diagnosticando..." else "Diagnosticar y Arreglar Ahora",
                        color = OrDeepBg,
                        fontWeight = FontWeight.Bold
                    )
                }

                lastPlan?.let { plan ->
                    InstructorInfoBlock(
                        title = "Diagnóstico y solución aplicada",
                        body = "${plan.diagnosisSummary}\n${plan.confirmationMessage}",
                        accent = OrSuccessGreen
                    )
                }

                if (learnedRules.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Correcciones permanentes activas",
                            style = MaterialTheme.typography.labelMedium,
                            color = OrMintGlow
                        )
                        learnedRules.forEach { rule ->
                            Surface(
                                color = Color(0xFF0A2A27),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, OrSuccessGreen.copy(alpha = 0.35f), MaterialTheme.shapes.small)
                            ) {
                                Row(
                                    modifier = Modifier.padding(9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = OrSuccessGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = rule.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                        Text(
                                            text = rule.preventionSummary,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFA7F3D0)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (repairLog.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Registro reciente de reparaciones",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF9EB6C2)
                        )
                        repairLog.take(3).forEach { rec ->
                            Text(
                                text = "• [${rec.sourceLabel}] ${rec.summary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD5E6EC)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstructorInfoBlock(title: String, body: String, accent: Color) {
    Surface(
        color = Color(0xFF0C232C),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.35f), MaterialTheme.shapes.small)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE2EFF4)
            )
        }
    }
}

@Composable
private fun ProcedureDebriefOverlay(
    result: ProcedureResult,
    severityLevel: Int,
    progression: UserProgressionState,
    latestPromotion: PromotionEvent?,
    instructorReport: InstructorFeedbackReport?,
    onRetry: () -> Unit,
    onContinueNextCase: () -> Unit,
    onFinishAndRecord: () -> Unit
) {
    val xpGained = remember(result.attemptId) {
        ProgressionEvaluator.calculateXpEarned(result, severityLevel)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040B0E).copy(alpha = 0.86f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = OrSurface),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .border(1.dp, OrMintGlow.copy(alpha = 0.4f), MaterialTheme.shapes.extraLarge)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Informe Clínico Final",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "${result.caseTitle} · ${result.patientName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9EB6C2)
                        )
                    }

                    Surface(
                        color = OrSuccessGreen.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, OrSuccessGreen.copy(alpha = 0.6f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = "+$${result.feeEarnedUsd} USD",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF6EE7B7),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Big Accuracy Score + Stars
                Surface(
                    color = OrSurfaceElevated,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PRECISIÓN GLOBAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9EB6C2)
                            )
                            Text(
                                text = "${result.accuracyScore}%",
                                style = MaterialTheme.typography.displaySmall,
                                color = OrMintGlow
                            )
                            Text(
                                text = "Tiempo: ${formatSeconds(result.elapsedSeconds)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9EB6C2)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(3) { idx ->
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (idx < result.stars) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }

                // 4 Precision Breakdown Bars
                MetricProgressRow("Preservación Tisular", result.tissueIntegrity, ClinicalMint)
                MetricProgressRow("Control de Presión", result.pressureControl, Color(0xFF38BDF8))
                MetricProgressRow("Angulación Instrumental", result.angleControl, Color(0xFFA78BFA))
                MetricProgressRow("Secuencia Clínica", result.sequenceScore, OrSuccessGreen)

                // Career Rank & Unlock Progression Summary
                Surface(
                    color = if (latestPromotion != null) Color(0xFF064E3B).copy(alpha = 0.72f) else OrSurfaceElevated,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (latestPromotion != null) OrSuccessGreen else OrMintGlow.copy(alpha = 0.4f),
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (latestPromotion != null) {
                                    "¡Ascenso: ${latestPromotion.newRank.title}!"
                                } else {
                                    progression.currentRank.badge
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (latestPromotion != null) Color(0xFF6EE7B7) else OrMintGlow
                            )
                            Text(
                                text = "+$xpGained XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                        if (latestPromotion?.newlyUnlockedLevel != null) {
                            Text(
                                text = "¡Nuevo nivel desbloqueado: ${latestPromotion.newlyUnlockedLevel.title}! Ahora puedes atender casos más complejos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1FAE5)
                            )
                        } else {
                            LinearProgressIndicator(
                                progress = { progression.progressToNextRankFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = OrMintGlow,
                                trackColor = Color.White.copy(alpha = 0.14f)
                            )
                            Text(
                                text = progression.nextRankHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCEE3EC)
                            )
                        }
                    }
                }

                Text(
                    text = "Evaluación Técnica y Puntos de Mejora",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    result.clinicalFeedback.forEach { tip ->
                        Surface(
                            color = Color(0xFF0C232C),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = OrMintGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFDCEBF0)
                                )
                            }
                        }
                    }
                }

                instructorReport?.let { rep ->
                    Surface(
                        color = Color(0xFF78350F).copy(alpha = 0.30f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, OrAmberWarn.copy(alpha = 0.45f), MaterialTheme.shapes.small)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Resumen del Instructor IA (Muestra)",
                                style = MaterialTheme.typography.labelMedium,
                                color = OrMintGlow
                            )
                            Text(
                                text = "${rep.whatIsGood} ${rep.whatNeedsCorrection}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2EFF4)
                            )
                            Text(
                                text = rep.noticeBanner,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDE68A)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRetry,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("debrief_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Repetir", color = Color.White)
                        }

                        Button(
                            onClick = onContinueNextCase,
                            colors = ButtonDefaults.buttonColors(containerColor = ClinicalTeal),
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("debrief_next_case_button")
                        ) {
                            Text("Siguiente Caso", color = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onFinishAndRecord,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("debrief_finish_button")
                    ) {
                        Text("Volver a Clínica", color = Color(0xFF9EB6C2))
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricProgressRow(label: String, score: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD5E6EC)
            )
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = Color.White.copy(alpha = 0.12f)
        )
    }
}

private fun toolIcon(tool: DentalTool): ImageVector = when (tool) {
    DentalTool.EXPLORER -> Icons.Filled.Search
    DentalTool.ULTRASONIC_SCALER -> Icons.Filled.CleaningServices
    DentalTool.AIR_WATER_SYRINGE -> Icons.Filled.Air
    DentalTool.POLISHING_CUP -> Icons.Filled.AutoFixHighFallback()
    DentalTool.HIGH_SPEED_DRILL -> Icons.Filled.Build
    DentalTool.ETCH_GEL -> Icons.Filled.Science
    DentalTool.BONDING_APPLICATOR -> Icons.Filled.WaterDrop
    DentalTool.COMPOSITE_APPLICATOR -> Icons.Filled.Healing
    DentalTool.CURING_LIGHT -> Icons.Filled.FlashlightOn
    DentalTool.ANESTHESIA_SYRINGE -> Icons.Filled.Colorize
    DentalTool.SYNDESMOTOME -> Icons.Filled.ContentCut
    DentalTool.STRAIGHT_ELEVATOR -> Icons.Filled.MedicalServices
    DentalTool.EXTRACTION_FORCEPS -> Icons.Filled.MedicalServices
    DentalTool.HEMOSTATIC_GAUZE -> Icons.Filled.Healing
    DentalTool.SCALPEL_LANCET -> Icons.Filled.ContentCut
    DentalTool.ANTISEPTIC_IRRIGATION -> Icons.Filled.WaterDrop
    DentalTool.SURGICAL_CURETTE -> Icons.Filled.MedicalServices
    DentalTool.ANTIBIOTIC_DRESSING -> Icons.Filled.Healing
}

private fun Icons.Filled.AutoFixHighFallback(): ImageVector = Icons.Filled.Star

private fun formatSeconds(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "%02d:%02d".format(m, s)
}
