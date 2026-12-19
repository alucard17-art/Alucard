package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiFixRule
import com.example.ai.AiRepairAction
import com.example.ai.AiRepairPlan
import com.example.ai.AiRepairRecord
import com.example.ai.DentalInstructorAiRepository
import com.example.ai.InstructorFeedbackReport
import com.example.ai.PlaceholderDentalInstructorAiRepository
import com.example.audio.DentalAudioEngine
import com.example.data.ClinicalCase
import com.example.data.ClinicalCaseGenerator
import com.example.data.DentalTool
import com.example.data.ProcedureResult
import com.example.data.ProcedureType
import com.example.data.UserPreferences
import com.example.engine3d.CameraPreset
import com.example.engine3d.DentalSimulationState
import com.example.engine3d.FeedbackTone
import com.example.engine3d.MouthZone
import com.example.engine3d.SimulationSnapshot
import com.example.haptics.DentalHapticsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

class SimulatorViewModel(application: Application) : AndroidViewModel(application) {

    val haptics = DentalHapticsManager(application)
    val audio = DentalAudioEngine()
    val simState = DentalSimulationState()

    private val aiInstructor: DentalInstructorAiRepository = PlaceholderDentalInstructorAiRepository()

    private val _activeCase = MutableStateFlow(ClinicalCaseGenerator.generateDaySchedule(1).first())
    val activeCase: StateFlow<ClinicalCase> = _activeCase.asStateFlow()

    private val _snapshot = MutableStateFlow(SimulationSnapshot())
    val snapshot: StateFlow<SimulationSnapshot> = _snapshot.asStateFlow()

    private val _activeTool = MutableStateFlow(DentalTool.EXPLORER)
    val activeTool: StateFlow<DentalTool> = _activeTool.asStateFlow()

    private val _isCameraMode = MutableStateFlow(false)
    val isCameraMode: StateFlow<Boolean> = _isCameraMode.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private val _completedResult = MutableStateFlow<ProcedureResult?>(null)
    val completedResult: StateFlow<ProcedureResult?> = _completedResult.asStateFlow()

    private val _instructorReport = MutableStateFlow<InstructorFeedbackReport?>(null)
    val instructorReport: StateFlow<InstructorFeedbackReport?> = _instructorReport.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _activeMouthZone = MutableStateFlow<MouthZone?>(null)
    val activeMouthZone: StateFlow<MouthZone?> = _activeMouthZone.asStateFlow()

    private val _aiRepairBanner = MutableStateFlow<String?>(null)
    val aiRepairBanner: StateFlow<String?> = _aiRepairBanner.asStateFlow()

    private val _lastRepairPlan = MutableStateFlow<AiRepairPlan?>(null)
    val lastRepairPlan: StateFlow<AiRepairPlan?> = _lastRepairPlan.asStateFlow()

    private val _aiRepairLog = MutableStateFlow<List<AiRepairRecord>>(emptyList())
    val aiRepairLog: StateFlow<List<AiRepairRecord>> = _aiRepairLog.asStateFlow()

    private val _isRepairingError = MutableStateFlow(false)
    val isRepairingError: StateFlow<Boolean> = _isRepairingError.asStateFlow()

    private var learnedRulesCache: Set<AiFixRule> = emptySet()
    private var autoLearnRuleCallback: ((AiFixRule) -> Unit)? = null
    private var tickerJob: Job? = null
    private var startTimeMs: Long = 0L
    private var resultRecorded = false
    private var watchdogTickCounter = 0

    private var autoFocusOnStepFlag: Boolean = false

    fun startCase(
        clinicalCase: ClinicalCase,
        preferences: UserPreferences,
        onLearnAiFixRule: ((AiFixRule) -> Unit)? = null
    ) {
        _activeCase.value = clinicalCase
        _completedResult.value = null
        _instructorReport.value = null
        _lastRepairPlan.value = null
        _aiRepairBanner.value = null
        resultRecorded = false
        watchdogTickCounter = 0
        learnedRulesCache = preferences.learnedAiFixes
        if (onLearnAiFixRule != null) {
            autoLearnRuleCallback = onLearnAiFixRule
        }

        haptics.enabled = preferences.hapticsEnabled
        audio.enabled = preferences.soundEnabled
        audio.start()

        applyRuntimePreferences(preferences)
        simState.isCameraMode = false
        _isCameraMode.value = false
        simState.reset(
            type = clinicalCase.procedureType,
            toothIdx = clinicalCase.targetToothIndex,
            severity = clinicalCase.severityLevel,
            periapicalLesion = clinicalCase.hasPeriapicalLesion,
            requiresNerveAnatomy = clinicalCase.requiresNerveAnatomy
        )
        simState.applyLearnedFixRules(preferences.learnedAiFixes)
        _activeMouthZone.value = null
        _activeTool.value = simState.activeTool

        startTimeMs = System.currentTimeMillis()
        _elapsedSeconds.value = 0
        startTelemetryTicker()
    }

    fun syncPreferences(preferences: UserPreferences) {
        haptics.enabled = preferences.hapticsEnabled
        audio.enabled = preferences.soundEnabled
        applyRuntimePreferences(preferences)
        learnedRulesCache = preferences.learnedAiFixes
        simState.applyLearnedFixRules(preferences.learnedAiFixes)
    }

    private fun applyRuntimePreferences(preferences: UserPreferences) {
        simState.guidedMode = preferences.guidedMode
        simState.showFullMouth = preferences.showFullMouth
        simState.targetFps = preferences.targetFps
        simState.shaderQuality = preferences.shaderQuality
        simState.particleQuality = preferences.particleQuality
        simState.mouthDetailLevel = preferences.mouthDetailLevel
        simState.show3dGuideBeacon = preferences.show3dGuideBeacon
        simState.cameraSensitivity = preferences.cameraSensitivity
        simState.touchAssistEasy = preferences.touchAssistEasy
        simState.toolSpeedMultiplier = preferences.toolSpeedMultiplier
        autoFocusOnStepFlag = preferences.autoFocusToothOnStep
    }

    fun stopSessionMedia() {
        tickerJob?.cancel()
        audio.stop()
    }

    fun selectTool(tool: DentalTool) {
        simState.activeTool = tool
        _activeTool.value = tool
        simState.isCameraMode = false
        _isCameraMode.value = false
        haptics.pulseSoftAction()
    }

    fun toggleCameraMode() {
        val next = !simState.isCameraMode
        simState.isCameraMode = next
        _isCameraMode.value = next
    }

    fun toggleInternalAnatomy() {
        simState.toggleInternalAnatomy()
        _snapshot.value = simState.computeSnapshot()
        haptics.pulseSoftAction()
    }

    fun setCameraPreset(preset: CameraPreset) {
        _activeMouthZone.value = null
        simState.applyCameraPreset(preset)
        haptics.pulseSoftAction()
    }

    fun setMouthZone(zone: MouthZone) {
        _activeMouthZone.value = zone
        simState.applyMouthZone(zone)
        haptics.pulseSoftAction()
    }

    fun zoomIn() {
        simState.adjustZoom(-0.85f)
        haptics.pulseSoftAction()
    }

    fun zoomOut() {
        simState.adjustZoom(0.85f)
        haptics.pulseSoftAction()
    }

    fun focusTargetTooth() {
        _activeMouthZone.value = null
        simState.focusOnTargetTooth()
        haptics.pulseSoftAction()
    }

    fun setToolTiltOffset(offsetDeg: Float) {
        simState.toolTiltOffsetDeg = offsetDeg.coerceIn(-35f, 45f)
    }

    fun askInstructor(question: String? = null) {
        val c = _activeCase.value
        val snap = simState.computeSnapshot()
        val step = c.steps.getOrNull(snap.currentStepIndex) ?: c.steps.last()
        viewModelScope.launch {
            _isAiLoading.value = true
            try {
                _instructorReport.value = aiInstructor.evaluateLiveTechnique(
                    clinicalCase = c,
                    currentStep = step,
                    snapshot = snap,
                    userQuestion = question
                )
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    fun onStepCompletedFromEngine(newStepIndex: Int) {
        val totalSteps = _activeCase.value.steps.size
        if (newStepIndex >= totalSteps) {
            finalizeProcedure()
        } else {
            _activeTool.value = simState.activeTool
            if (autoFocusOnStepFlag) {
                simState.focusOnTargetTooth()
            }
        }
    }

    fun dismissAiRepairBanner() {
        _aiRepairBanner.value = null
    }

    fun reportAndRepairError(
        errorDescription: String? = null,
        onLearnRule: ((AiFixRule) -> Unit)? = autoLearnRuleCallback
    ) {
        val c = _activeCase.value
        val snap = simState.computeSnapshot()
        val step = c.steps.getOrNull(snap.currentStepIndex) ?: c.steps.last()
        viewModelScope.launch {
            _isRepairingError.value = true
            try {
                val plan = aiInstructor.diagnoseAndRepairError(
                    clinicalCase = c,
                    currentStep = step,
                    snapshot = snap,
                    errorDescription = errorDescription,
                    activeRules = learnedRulesCache
                )
                executeRepairPlan(plan, step.requiredTool, onLearnRule)
                _lastRepairPlan.value = plan
                _aiRepairBanner.value = "IA reparó: ${plan.confirmationMessage}"
                appendRepairRecord(
                    sourceLabel = if (errorDescription.isNullOrBlank()) "Diagnóstico IA" else "Reporte de usuario",
                    summary = plan.confirmationMessage,
                    ruleSaved = plan.learnedRule
                )
            } finally {
                _isRepairingError.value = false
            }
        }
    }

    private fun executeRepairPlan(
        plan: AiRepairPlan,
        requiredTool: DentalTool,
        onLearnRule: ((AiFixRule) -> Unit)?
    ) {
        plan.appliedActions.forEach { action ->
            when (action) {
                AiRepairAction.ALIGN_OPTIMAL_ANGLE -> {
                    simState.toolTiltOffsetDeg = 0f
                    simState.currentAngleDeg = optimalAngleForTool(requiredTool)
                }
                AiRepairAction.SELECT_REQUIRED_TOOL -> {
                    simState.isCameraMode = false
                    _isCameraMode.value = false
                    simState.activeTool = requiredTool
                    _activeTool.value = requiredTool
                }
                AiRepairAction.FOCUS_AND_RESET_CAMERA -> {
                    _activeMouthZone.value = null
                    simState.focusOnTargetTooth()
                }
                AiRepairAction.REPAIR_STEP_AND_MESH -> {
                    simState.sanitizeAndSelfHeal(requiredTool)
                }
                AiRepairAction.ENABLE_ANGLE_STABILIZER -> {
                    simState.aiAngleStabilizer = true
                    simState.toolTiltOffsetDeg = 0f
                }
                AiRepairAction.ENABLE_PRESSURE_DAMPENING -> {
                    simState.aiPressureDampening = true
                }
                AiRepairAction.CALIBRATE_MOUTH_VIEW -> {
                    if (simState.showFullMouth) {
                        simState.applyMouthZone(MouthZone.FULL_ARCH)
                    } else {
                        simState.focusOnTargetTooth()
                    }
                }
                AiRepairAction.SHOW_NERVE_ANATOMY -> {
                    simState.nerveAnatomyGuard = true
                    simState.showInternalAnatomy = true
                }
                AiRepairAction.RESTORE_FALSE_PENALTY_INTEGRITY -> {
                    if (simState.tissueIntegrity < 0.88f) {
                        simState.tissueIntegrity = (simState.tissueIntegrity + 0.12f).coerceAtMost(0.96f)
                    }
                }
            }
        }
        plan.learnedRule?.let { rule ->
            learnedRulesCache = learnedRulesCache + rule
            simState.applyLearnedFixRules(learnedRulesCache)
            onLearnRule?.invoke(rule)
        }
        simState.aiRepairedCount++
        simState.lastAutoRepairSummary = plan.confirmationMessage
        simState.setFeedback("IA corrigió el error: ${plan.confirmationMessage}", FeedbackTone.GOOD)
        _snapshot.value = simState.computeSnapshot()
        haptics.pulseStepComplete()
    }

    private fun appendRepairRecord(sourceLabel: String, summary: String, ruleSaved: AiFixRule?) {
        val entry = AiRepairRecord(
            timestampMs = System.currentTimeMillis(),
            sourceLabel = sourceLabel,
            summary = summary,
            ruleSaved = ruleSaved
        )
        _aiRepairLog.value = (listOf(entry) + _aiRepairLog.value).take(12)
    }

    private fun runAutoWatchdog(currentStepTool: DentalTool) {
        val healedSummary = simState.sanitizeAndSelfHeal(currentStepTool)
        if (healedSummary != null) {
            _activeTool.value = simState.activeTool
            _aiRepairBanner.value = "IA auto-corrigió: $healedSummary"
            appendRepairRecord("Auto-Watchdog 3D", healedSummary, null)
        }

        if (simState.angleWarningEvents >= 2 && !simState.aiAngleStabilizer) {
            simState.aiAngleStabilizer = true
            simState.toolTiltOffsetDeg = 0f
            learnedRulesCache = learnedRulesCache + AiFixRule.AUTO_CALIBRATE_ANGLE
            autoLearnRuleCallback?.invoke(AiFixRule.AUTO_CALIBRATE_ANGLE)
            val msg = "IA detectó fallos repetidos de ángulo y activó estabilizador permanente."
            _aiRepairBanner.value = msg
            appendRepairRecord("Auto-Prevención IA", msg, AiFixRule.AUTO_CALIBRATE_ANGLE)
        }

        if (simState.excessiveForceEvents >= 2 && !simState.aiPressureDampening) {
            simState.aiPressureDampening = true
            learnedRulesCache = learnedRulesCache + AiFixRule.PRESSURE_DAMPENING
            autoLearnRuleCallback?.invoke(AiFixRule.PRESSURE_DAMPENING)
            val msg = "IA activó amortiguación de presión para evitar trauma en futuros trazos."
            _aiRepairBanner.value = msg
            appendRepairRecord("Auto-Prevención IA", msg, AiFixRule.PRESSURE_DAMPENING)
        }

        if (simState.wrongToolEvents >= 2 && !simState.autoSyncStepTool) {
            simState.autoSyncStepTool = true
            simState.activeTool = currentStepTool
            _activeTool.value = currentStepTool
            learnedRulesCache = learnedRulesCache + AiFixRule.AUTO_SYNC_STEP_TOOL
            autoLearnRuleCallback?.invoke(AiFixRule.AUTO_SYNC_STEP_TOOL)
            val msg = "IA sincronizó ${currentStepTool.shortName} y activó cambio automático en errores."
            _aiRepairBanner.value = msg
            appendRepairRecord("Auto-Prevención IA", msg, AiFixRule.AUTO_SYNC_STEP_TOOL)
        }

        if (simState.pulpAlertFlash > 0.35f && !simState.nerveAnatomyGuard) {
            simState.nerveAnatomyGuard = true
            simState.showInternalAnatomy = true
            learnedRulesCache = learnedRulesCache + AiFixRule.NERVE_ANATOMY_GUARD
            autoLearnRuleCallback?.invoke(AiFixRule.NERVE_ANATOMY_GUARD)
            val msg = "IA mostró nervios y pulpa automáticamente por riesgo térmico profundo."
            _aiRepairBanner.value = msg
            appendRepairRecord("Auto-Prevención IA", msg, AiFixRule.NERVE_ANATOMY_GUARD)
        }
    }

    private fun startTelemetryTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                if (_completedResult.value == null) {
                    watchdogTickCounter++
                    if (watchdogTickCounter % 8 == 0) {
                        val c = _activeCase.value
                        val step = c.steps.getOrNull(simState.currentStepIndex) ?: c.steps.last()
                        runAutoWatchdog(step.requiredTool)
                    }
                }
                val snap = simState.computeSnapshot()
                if (snap != _snapshot.value) {
                    _snapshot.value = snap
                }
                if (_activeTool.value != simState.activeTool) {
                    _activeTool.value = simState.activeTool
                }
                if (_completedResult.value == null) {
                    val elapsed = ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()
                    if (elapsed != _elapsedSeconds.value) {
                        _elapsedSeconds.value = elapsed
                    }
                    if (snap.isProcedureComplete && !resultRecorded) {
                        finalizeProcedure()
                    }
                }
                delay(if (simState.isTouchingSurface) 50L else 95L)
            }
        }
    }

    private fun finalizeProcedure() {
        if (resultRecorded) return
        resultRecorded = true

        val snap = simState.computeSnapshot()
        val c = _activeCase.value
        val elapsed = max(1, ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt())

        val tissueScore = (snap.tissueIntegrity * 100f).roundToInt().coerceIn(30, 100)
        val penaltyMultiplier = 3 + c.severityLevel
        val pressurePenalty = (snap.excessiveForceCount * penaltyMultiplier).coerceAtMost(35)
        val anglePenalty = (snap.angleWarningCount * penaltyMultiplier).coerceAtMost(35)
        val sequencePenalty = (snap.wrongToolCount * 5).coerceAtMost(25)

        val pressureControl = (100 - pressurePenalty).coerceIn(40, 100)
        val angleControl = (100 - anglePenalty).coerceAtMost(100).coerceIn(40, 100)
        val sequenceScore = (100 - sequencePenalty).coerceIn(50, 100)

        val accuracy = (
            tissueScore * 0.35f +
                pressureControl * 0.25f +
                angleControl * 0.25f +
                sequenceScore * 0.15f
            ).roundToInt().coerceIn(40, 100)

        val stars = when {
            accuracy >= 88 -> 3
            accuracy >= 70 -> 2
            else -> 1
        }

        val feeEarned = (c.feeUsd * (0.65f + 0.45f * (accuracy / 100f))).roundToInt()
        val feedback = buildFeedbackList(c.procedureType, snap, tissueScore, pressureControl, angleControl)
        val technicalErrors = buildTechnicalErrorsList(c.procedureType, snap)

        _completedResult.value = ProcedureResult(
            procedureType = c.procedureType,
            caseId = c.id,
            caseTitle = c.title,
            patientName = c.patientName,
            accuracyScore = accuracy,
            tissueIntegrity = tissueScore,
            pressureControl = pressureControl,
            angleControl = angleControl,
            sequenceScore = sequenceScore,
            stars = stars,
            elapsedSeconds = elapsed,
            feeEarnedUsd = feeEarned,
            clinicalFeedback = feedback,
            diagnosis = c.diagnosis,
            toothNotation = c.toothNotation,
            knowledgeLevel = c.knowledgeLevel,
            excessiveForceCount = snap.excessiveForceCount,
            angleWarningCount = snap.angleWarningCount,
            wrongToolCount = snap.wrongToolCount,
            healthyDamageCount = snap.healthyDamageCount,
            technicalErrors = technicalErrors
        )

        // Automatically prepare the AI instructor post-op evaluation summary
        askInstructor(null)
    }

    private fun buildTechnicalErrorsList(
        type: ProcedureType,
        snap: SimulationSnapshot
    ): List<String> {
        val errors = mutableListOf<String>()
        if (snap.excessiveForceCount > 0) {
            errors.add("Presión o velocidad excesiva (${snap.excessiveForceCount}x)")
        }
        if (snap.angleWarningCount > 0) {
            val context = when (type) {
                ProcedureType.CLEANING -> "cavitador fuera de 10°–20°"
                ProcedureType.FILLING -> "turbina/LED fuera de 80°–90°"
                ProcedureType.EXTRACTION -> "elevador fuera de 25°–50°"
                ProcedureType.INFECTION_DRAINAGE -> "bisturí fuera de 35°–55°"
            }
            errors.add("Ángulo incorrecto: $context (${snap.angleWarningCount}x)")
        }
        if (snap.wrongToolCount > 0) {
            errors.add("Herramienta fuera de secuencia (${snap.wrongToolCount}x)")
        }
        if (snap.healthyDamageCount > 0) {
            errors.add("Contacto o lesión en tejido sano (${snap.healthyDamageCount}x)")
        }
        return errors
    }

    private fun buildFeedbackList(
        type: ProcedureType,
        snap: SimulationSnapshot,
        tissueScore: Int,
        pressureControl: Int,
        angleControl: Int
    ): List<String> {
        val list = mutableListOf<String>()
        if (snap.excessiveForceCount > 0) {
            list.add(
                "Control de presión (-${(100 - pressureControl)} pts): Detectamos ${snap.excessiveForceCount} picos de fuerza excesiva. Realiza pasadas ligeras y continuas para evitar trauma térmico o mecánico."
            )
        } else {
            list.add("Excelente control táctil: mantuviste una presión suave y constante en todo el procedimiento.")
        }

        if (snap.angleWarningCount > 0) {
            val angleTip = when (type) {
                ProcedureType.CLEANING -> "mantén la punta del cavitador entre 10° y 20° paralela al esmalte."
                ProcedureType.FILLING -> "mantén la turbina y lámpara LED entre 80° y 90° sobre la fosa oclusal."
                ProcedureType.EXTRACTION -> "ajusta el elevador recto entre 25° y 50° dentro del surco gingival."
                ProcedureType.INFECTION_DRAINAGE -> "inclina el bisturí entre 35° y 55° sobre el punto más fluctuante del absceso."
            }
            list.add(
                "Corrección de ángulo (-${(100 - angleControl)} pts): Se registraron ${snap.angleWarningCount} desviaciones angulares; $angleTip"
            )
        } else {
            list.add("Angulación clínica precisa: respetaste el eje de trabajo recomendado en cada instrumento.")
        }

        if (snap.healthyDamageCount > 0 || tissueScore < 90) {
            list.add(
                "Preservación tisular: Evita contactar tejido sano periférico, pinchar dentro del pus o instrumentar antes de completar la anestesia previa."
            )
        } else {
            list.add("Tejidos sanos preservados al ${tissueScore}% sin iatrogenia en piezas vecinas.")
        }

        return list
    }

    private fun optimalAngleForTool(tool: DentalTool): Int = when (tool) {
        DentalTool.EXPLORER, DentalTool.ULTRASONIC_SCALER -> 15
        DentalTool.AIR_WATER_SYRINGE -> 45
        DentalTool.POLISHING_CUP -> 20
        DentalTool.HIGH_SPEED_DRILL -> 85
        DentalTool.ETCH_GEL, DentalTool.BONDING_APPLICATOR, DentalTool.COMPOSITE_APPLICATOR -> 75
        DentalTool.CURING_LIGHT -> 88
        DentalTool.ANESTHESIA_SYRINGE -> 32
        DentalTool.SYNDESMOTOME -> 22
        DentalTool.STRAIGHT_ELEVATOR -> 38
        DentalTool.EXTRACTION_FORCEPS -> 12
        DentalTool.HEMOSTATIC_GAUZE -> 45
        DentalTool.SCALPEL_LANCET -> 45
        DentalTool.ANTISEPTIC_IRRIGATION -> 45
        DentalTool.SURGICAL_CURETTE -> 65
        DentalTool.ANTIBIOTIC_DRESSING -> 40
    }

    override fun onCleared() {
        stopSessionMedia()
        super.onCleared()
    }
}
