package com.example.engine3d

import com.example.ai.AiFixRule
import com.example.data.DentalTool
import com.example.data.ProcedureType
import kotlin.math.abs

enum class CameraPreset(
    val label: String,
    val lookX: Float,
    val lookY: Float,
    val lookZ: Float,
    val yawDeg: Float,
    val pitchDeg: Float,
    val zoom: Float
) {
    FRONT("Frente", 0.0f, 0.72f, -0.25f, 0f, 5f, 4.9f),
    LEFT_SIDE("Lat. Izq.", -0.25f, 0.70f, -0.64f, -74f, 8f, 5.0f),
    RIGHT_SIDE("Lat. Der.", 0.25f, 0.70f, -0.64f, 74f, 8f, 5.0f),
    TOP("Arriba", 0.0f, 0.18f, -0.55f, 0f, 74f, 5.1f),
    BOTTOM("Abajo", 0.0f, 1.56f, -0.55f, 0f, -68f, 5.1f)
}

enum class MouthZone(
    val label: String,
    val lookX: Float,
    val lookY: Float,
    val lookZ: Float,
    val yawDeg: Float,
    val pitchDeg: Float,
    val zoom: Float
) {
    FULL_ARCH("Boca Completa", 0.0f, 0.72f, -0.25f, 0f, 5f, 5.2f),
    LEFT_MOLARS("Molares Izq.", -1.36f, 0.50f, -0.92f, -66f, 12f, 3.4f),
    CENTER_MOLAR("Molar 46", -1.69f, 0.28f, -0.84f, -50f, 38f, 2.7f),
    ANTERIOR_RIGHT("Anterior / Der.", 1.00f, 0.50f, -0.35f, 52f, 12f, 3.4f),
    UPPER_PALATE("Arcada Sup.", 0.0f, 1.56f, -0.55f, 0f, -68f, 5.1f)
}

enum class FeedbackTone {
    NEUTRAL, GOOD, WARNING, DANGER
}

enum class TechniqueIndicator {
    READY, OPTIMAL, ANGLE_WARNING, PRESSURE_WARNING, TISSUE_DANGER
}

data class SimulationSnapshot(
    val currentStepIndex: Int = 0,
    val stepProgress: Float = 0f,
    val tissueIntegrity: Float = 1f,
    val pressureLevel: Float = 0f,
    val currentAngleDeg: Int = 15,
    val toolTiltOffsetDeg: Float = 0f,
    val techniqueIndicator: TechniqueIndicator = TechniqueIndicator.READY,
    val feedbackText: String = "Selecciona una herramienta y desliza sobre el modelo 3D",
    val feedbackTone: FeedbackTone = FeedbackTone.NEUTRAL,
    val excessiveForceCount: Int = 0,
    val angleWarningCount: Int = 0,
    val wrongToolCount: Int = 0,
    val healthyDamageCount: Int = 0,
    val showInternalAnatomy: Boolean = false,
    val requiresNerveAnatomy: Boolean = false,
    val aiRepairedCount: Int = 0,
    val activeStabilizersCount: Int = 0,
    val isTouchingSurface: Boolean = false,
    val isProcedureComplete: Boolean = false
)

class DentalSimulationState(
    var procedureType: ProcedureType = ProcedureType.CLEANING
) {
    @Volatile var targetToothIndex: Int = 1
    @Volatile var severityLevel: Int = 1
    @Volatile var hasPeriapicalLesion: Boolean = false
    @Volatile var cameraYawDeg: Float = -18f
    @Volatile var cameraPitchDeg: Float = 32f
    @Volatile var cameraZoom: Float = 5.9f
    @Volatile var targetYawDeg: Float = -18f
    @Volatile var targetPitchDeg: Float = 32f
    @Volatile var targetZoom: Float = 5.9f
    @Volatile var cameraLookAtX: Float = 0f
    @Volatile var cameraLookAtY: Float = 0.30f
    @Volatile var cameraLookAtZ: Float = 0f
    @Volatile var targetLookAtX: Float = 0f
    @Volatile var targetLookAtY: Float = 0.30f
    @Volatile var targetLookAtZ: Float = 0f

    @Volatile var activeTool: DentalTool = DentalTool.EXPLORER
    @Volatile var isCameraMode: Boolean = false
    @Volatile var guidedMode: Boolean = true
    @Volatile var showFullMouth: Boolean = false
    @Volatile var requiresNerveAnatomy: Boolean = false
    @Volatile var showInternalAnatomy: Boolean = false
    @Volatile var currentStepIndex: Int = 0

    // Performance, Quality & Fluidity Controls (driven by Settings)
    @Volatile var targetFps: Int = 60
    @Volatile var shaderQuality: Int = 1
    @Volatile var particleQuality: Int = 2
    @Volatile var mouthDetailLevel: Int = 1
    @Volatile var show3dGuideBeacon: Boolean = true
    @Volatile var cameraSensitivity: Float = 1.15f
    @Volatile var touchAssistEasy: Boolean = true
    @Volatile var toolSpeedMultiplier: Float = 1.15f

    // Interactive cursor & angle in 3D space
    @Volatile var isTouchingSurface: Boolean = false
    @Volatile var toolPosX: Float = 0f
    @Volatile var toolPosY: Float = 1.6f
    @Volatile var toolPosZ: Float = 0.8f
    @Volatile var hoveredToothIndex: Int = -1
    @Volatile var toolAnimPhase: Float = 0f

    @Volatile var toolTiltOffsetDeg: Float = 0f
    @Volatile var currentAngleDeg: Int = 15
    @Volatile var techniqueIndicator: TechniqueIndicator = TechniqueIndicator.READY

    // --- Cleaning Procedure State (4 teeth x 5 calculus nodules = 20 nodules) ---
    val explorerCheckedZones = BooleanArray(4) { false }
    val calculusActive = BooleanArray(20) { true }
    val calculusIntegrity = FloatArray(20) { 1.0f }
    @Volatile var fineScaleProgress: Float = 0f
    @Volatile var debrisLevel: Float = 0f
    @Volatile var rinseProgress: Float = 0f
    @Volatile var polishProgress: Float = 0f
    @Volatile var gumInflammation: Float = 0.85f

    // --- Filling Procedure State ---
    val cariesRemaining = FloatArray(12) { 1.0f }
    @Volatile var enamelWearPenalty: Float = 0f
    @Volatile var pulpAlertFlash: Float = 0f
    @Volatile var etchGelLevel: Float = 0f
    @Volatile var etchRinsedLevel: Float = 0f
    @Volatile var bondingLevel: Float = 0f
    @Volatile var compositeLevel: Float = 0f
    @Volatile var curingLevel: Float = 0f
    @Volatile var fillingPolishLevel: Float = 0f

    // --- Extraction Procedure State ---
    @Volatile var anesthesiaLevel: Float = 0f
    @Volatile var numbingRipple: Float = 0f
    @Volatile var syndesmotomyLevel: Float = 0f
    @Volatile var luxationLevel: Float = 0f
    @Volatile var toothRockAngle: Float = 0f
    @Volatile var forcepsExtractionProgress: Float = 0f
    @Volatile var isToothExtracted: Boolean = false
    @Volatile var toothLiftY: Float = 0f
    @Volatile var socketCurettageProgress: Float = 0f
    @Volatile var socketBleeding: Float = 1.0f
    @Volatile var gauzeProgress: Float = 0f
    @Volatile var rockSignLast: Int = 0
    @Volatile var rockReversals: Int = 0

    // --- Infection / Abscess Drainage State ---
    @Volatile var abscessSwelling: Float = 1.0f
    @Volatile var pusDrainProgress: Float = 0f
    @Volatile var antisepticWashLevel: Float = 0f
    @Volatile var curettageProgress: Float = 0f
    @Volatile var drainPlacedLevel: Float = 0f

    // Telemetry & Scoring
    @Volatile var tissueIntegrity: Float = 1.0f
    @Volatile var currentPressure: Float = 0f
    @Volatile var excessiveForceEvents: Int = 0
    @Volatile var angleWarningEvents: Int = 0
    @Volatile var wrongToolEvents: Int = 0
    @Volatile var healthyDamageEvents: Int = 0
    @Volatile var feedbackText: String = ""
    @Volatile var feedbackTone: FeedbackTone = FeedbackTone.NEUTRAL
    @Volatile var feedbackTimestampMs: Long = 0L

    // AI Self-Healing & Learned Prevention Flags
    @Volatile var aiAngleStabilizer: Boolean = false
    @Volatile var aiPressureDampening: Boolean = false
    @Volatile var autoSyncStepTool: Boolean = false
    @Volatile var safeFramingLock: Boolean = false
    @Volatile var nerveAnatomyGuard: Boolean = false
    @Volatile var aiRepairedCount: Int = 0
    @Volatile var lastAutoRepairSummary: String? = null

    fun reset(
        type: ProcedureType,
        toothIdx: Int = 1,
        severity: Int = 1,
        periapicalLesion: Boolean = false,
        requiresNerveAnatomy: Boolean = false
    ) {
        procedureType = type
        targetToothIndex = toothIdx.coerceIn(0, 3)
        severityLevel = severity.coerceIn(1, 3)
        hasPeriapicalLesion = periapicalLesion
        this.requiresNerveAnatomy = requiresNerveAnatomy
        this.showInternalAnatomy = requiresNerveAnatomy
        currentStepIndex = 0
        isTouchingSurface = false
        hoveredToothIndex = -1
        toolTiltOffsetDeg = 0f
        techniqueIndicator = TechniqueIndicator.READY

        for (i in explorerCheckedZones.indices) explorerCheckedZones[i] = false
        for (i in calculusActive.indices) {
            calculusActive[i] = true
            calculusIntegrity[i] = 1.0f
        }
        fineScaleProgress = 0f
        debrisLevel = 0f
        rinseProgress = 0f
        polishProgress = 0f
        gumInflammation = if (severity >= 2) 0.95f else 0.80f

        for (i in cariesRemaining.indices) cariesRemaining[i] = 1.0f
        enamelWearPenalty = 0f
        pulpAlertFlash = 0f
        etchGelLevel = 0f
        etchRinsedLevel = 0f
        bondingLevel = 0f
        compositeLevel = 0f
        curingLevel = 0f
        fillingPolishLevel = 0f

        anesthesiaLevel = 0f
        numbingRipple = 0f
        syndesmotomyLevel = 0f
        luxationLevel = 0f
        toothRockAngle = 0f
        forcepsExtractionProgress = 0f
        isToothExtracted = false
        toothLiftY = 0f
        socketCurettageProgress = 0f
        socketBleeding = 1.0f
        gauzeProgress = 0f
        rockSignLast = 0
        rockReversals = 0

        abscessSwelling = 1.0f
        pusDrainProgress = 0f
        antisepticWashLevel = 0f
        curettageProgress = 0f
        drainPlacedLevel = 0f

        tissueIntegrity = 1.0f
        currentPressure = 0f
        excessiveForceEvents = 0
        angleWarningEvents = 0
        wrongToolEvents = 0
        healthyDamageEvents = 0

        val targetXs = floatArrayOf(-1.18f, -1.69f, 1.45f, -0.84f)
        val targetZs = floatArrayOf(-0.02f, -0.84f, -0.37f, 0.24f)
        val tx = targetXs[targetToothIndex]
        val tz = targetZs[targetToothIndex]

        when (type) {
            ProcedureType.CLEANING -> {
                activeTool = DentalTool.EXPLORER
                currentAngleDeg = 15
                applyCameraPreset(CameraPreset.FRONT)
                setFeedback("Toca el borde de la encía con la sonda para explorar", FeedbackTone.NEUTRAL)
            }
            ProcedureType.FILLING -> {
                activeTool = DentalTool.HIGH_SPEED_DRILL
                currentAngleDeg = 85
                targetLookAtX = tx * 0.78f
                targetLookAtY = 0.24f
                targetLookAtZ = tz * 0.78f
                targetYawDeg = if (tx < 0f) -22f else 22f
                targetPitchDeg = 68f
                targetZoom = 3.6f
                setFeedback("Desliza la turbina suavemente sobre la caries oscura", FeedbackTone.NEUTRAL)
            }
            ProcedureType.EXTRACTION -> {
                activeTool = DentalTool.ANESTHESIA_SYRINGE
                currentAngleDeg = 32
                targetLookAtX = tx * 0.78f
                targetLookAtY = 0.26f
                targetLookAtZ = tz * 0.78f
                targetYawDeg = if (tx < 0f) -42f else 42f
                targetPitchDeg = 24f
                targetZoom = 4.0f
                setFeedback("Aplica anestesia en la encía junto a la pieza marcada", FeedbackTone.NEUTRAL)
            }
            ProcedureType.INFECTION_DRAINAGE -> {
                activeTool = DentalTool.ANESTHESIA_SYRINGE
                currentAngleDeg = 32
                targetLookAtX = tx * 0.78f
                targetLookAtY = 0.16f
                targetLookAtZ = tz * 0.78f
                targetYawDeg = if (tx < 0f) -34f else 34f
                targetPitchDeg = 16f
                targetZoom = 4.0f
                setFeedback("Anestesia el borde SANO alrededor del absceso (no el centro)", FeedbackTone.NEUTRAL)
            }
        }
        cameraYawDeg = targetYawDeg
        cameraPitchDeg = targetPitchDeg
        cameraZoom = targetZoom
        cameraLookAtX = targetLookAtX
        cameraLookAtY = targetLookAtY
        cameraLookAtZ = targetLookAtZ
    }

    fun applyCameraPreset(preset: CameraPreset) {
        targetLookAtX = preset.lookX
        targetLookAtY = preset.lookY
        targetLookAtZ = preset.lookZ
        targetYawDeg = preset.yawDeg
        targetPitchDeg = preset.pitchDeg
        targetZoom = preset.zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
    }

    fun applyMouthZone(zone: MouthZone) {
        targetLookAtX = zone.lookX
        targetLookAtY = zone.lookY
        targetLookAtZ = zone.lookZ
        targetYawDeg = zone.yawDeg
        targetPitchDeg = zone.pitchDeg
        targetZoom = zone.zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
    }

    fun adjustZoom(delta: Float) {
        targetZoom = (targetZoom + delta).coerceIn(MIN_ZOOM, MAX_ZOOM)
    }

    fun focusOnTargetTooth() {
        val targetXs = floatArrayOf(-1.18f, -1.69f, 1.45f, -0.84f)
        val targetZs = floatArrayOf(-0.02f, -0.84f, -0.37f, 0.24f)
        if (procedureType == ProcedureType.CLEANING) {
            targetLookAtX = 0f
            targetLookAtY = 0.72f
            targetLookAtZ = -0.25f
            targetZoom = 4.8f
        } else {
            targetLookAtX = targetXs[targetToothIndex]
            targetLookAtY = 0.28f
            targetLookAtZ = targetZs[targetToothIndex]
            targetZoom = 2.7f
        }
    }

    fun toggleInternalAnatomy() {
        showInternalAnatomy = !showInternalAnatomy
    }

    fun applyLearnedFixRules(rules: Set<AiFixRule>) {
        aiAngleStabilizer = rules.contains(AiFixRule.AUTO_CALIBRATE_ANGLE)
        aiPressureDampening = rules.contains(AiFixRule.PRESSURE_DAMPENING)
        autoSyncStepTool = rules.contains(AiFixRule.AUTO_SYNC_STEP_TOOL)
        safeFramingLock = rules.contains(AiFixRule.SAFE_FRAMING_LOCK)
        nerveAnatomyGuard = rules.contains(AiFixRule.NERVE_ANATOMY_GUARD)
        if (nerveAnatomyGuard && (requiresNerveAnatomy || pulpAlertFlash > 0.1f)) {
            showInternalAnatomy = true
        }
        if (aiAngleStabilizer) {
            toolTiltOffsetDeg = 0f
        }
    }

    fun sanitizeAndSelfHeal(expectedToolForStep: DentalTool? = null): String? {
        val fixes = mutableListOf<String>()

        // 1. Heal any NaN/Infinite/out-of-bounds camera or tool values
        val camBroken = !cameraZoom.isFinite() || !targetZoom.isFinite() ||
            !cameraYawDeg.isFinite() || !targetYawDeg.isFinite() ||
            !cameraPitchDeg.isFinite() || !targetPitchDeg.isFinite() ||
            !cameraLookAtX.isFinite() || !cameraLookAtY.isFinite() || !cameraLookAtZ.isFinite() ||
            !toolPosX.isFinite() || !toolPosY.isFinite() || !toolPosZ.isFinite() ||
            !toolTiltOffsetDeg.isFinite() || !tissueIntegrity.isFinite() ||
            targetZoom < MIN_ZOOM - 0.5f || targetZoom > MAX_ZOOM + 0.5f

        if (camBroken) {
            targetZoom = (if (targetZoom.isFinite()) targetZoom else 6.1f).coerceIn(MIN_ZOOM, MAX_ZOOM)
            cameraZoom = targetZoom
            targetYawDeg = (if (targetYawDeg.isFinite()) targetYawDeg else 0f).coerceIn(-115f, 115f)
            cameraYawDeg = targetYawDeg
            targetPitchDeg = (if (targetPitchDeg.isFinite()) targetPitchDeg else 12f).coerceIn(-80f, 82f)
            cameraPitchDeg = targetPitchDeg
            targetLookAtX = (if (targetLookAtX.isFinite()) targetLookAtX else 0f).coerceIn(-3.0f, 3.0f)
            targetLookAtY = (if (targetLookAtY.isFinite()) targetLookAtY else 1.04f).coerceIn(-0.25f, 2.35f)
            targetLookAtZ = (if (targetLookAtZ.isFinite()) targetLookAtZ else -0.35f).coerceIn(-3.0f, 0.9f)
            cameraLookAtX = targetLookAtX
            cameraLookAtY = targetLookAtY
            cameraLookAtZ = targetLookAtZ
            toolPosX = 0f
            toolPosY = 1.6f
            toolPosZ = 0.8f
            toolTiltOffsetDeg = 0f
            if (!tissueIntegrity.isFinite()) tissueIntegrity = 1f
            fixes.add("Coordenadas 3D y cámara recalibradas")
        }

        // 2. Heal impossible extraction mesh state before anesthesia
        if (procedureType == ProcedureType.EXTRACTION &&
            currentStepIndex == 0 &&
            anesthesiaLevel < 0.4f &&
            (toothLiftY > 0.05f || abs(toothRockAngle) > 4f || isToothExtracted)
        ) {
            toothLiftY = 0f
            toothRockAngle = 0f
            forcepsExtractionProgress = 0f
            isToothExtracted = false
            fixes.add("Posición de pieza restaurada antes de anestesia")
        }

        // 3. Heal stuck step transitions if underlying work already hit completion threshold
        val stuckAdvanced = when (procedureType) {
            ProcedureType.CLEANING -> when {
                currentStepIndex == 0 && explorerCheckedZones.count { it } >= 4 -> {
                    currentStepIndex = 1
                    activeTool = DentalTool.ULTRASONIC_SCALER
                    true
                }
                currentStepIndex == 1 && calculusIntegrity.count { it <= 0.05f } >= 19 -> {
                    for (i in calculusIntegrity.indices) calculusIntegrity[i] = 0f
                    currentStepIndex = 2
                    activeTool = DentalTool.SURGICAL_CURETTE
                    true
                }
                currentStepIndex == 2 && fineScaleProgress >= 0.99f -> {
                    currentStepIndex = 3
                    activeTool = DentalTool.AIR_WATER_SYRINGE
                    true
                }
                currentStepIndex == 3 && rinseProgress >= 0.99f -> {
                    currentStepIndex = 4
                    activeTool = DentalTool.POLISHING_CUP
                    true
                }
                else -> false
            }
            ProcedureType.FILLING -> when {
                currentStepIndex == 0 && cariesRemaining.count { it <= 0.04f } >= cariesRemaining.size - 1 -> {
                    for (i in cariesRemaining.indices) cariesRemaining[i] = 0f
                    currentStepIndex = 1
                    activeTool = DentalTool.ETCH_GEL
                    true
                }
                currentStepIndex == 1 && etchGelLevel >= 0.99f -> {
                    currentStepIndex = 2
                    activeTool = DentalTool.AIR_WATER_SYRINGE
                    true
                }
                currentStepIndex == 2 && etchRinsedLevel >= 0.99f -> {
                    currentStepIndex = 3
                    activeTool = DentalTool.BONDING_APPLICATOR
                    true
                }
                currentStepIndex == 3 && bondingLevel >= 0.99f -> {
                    currentStepIndex = 4
                    activeTool = DentalTool.COMPOSITE_APPLICATOR
                    true
                }
                currentStepIndex == 4 && compositeLevel >= 0.99f -> {
                    currentStepIndex = 5
                    activeTool = DentalTool.CURING_LIGHT
                    true
                }
                currentStepIndex == 5 && curingLevel >= 0.99f -> {
                    currentStepIndex = 6
                    activeTool = DentalTool.POLISHING_CUP
                    true
                }
                else -> false
            }
            ProcedureType.EXTRACTION -> when {
                currentStepIndex == 0 && anesthesiaLevel >= 0.99f -> {
                    currentStepIndex = 1
                    activeTool = DentalTool.SYNDESMOTOME
                    true
                }
                currentStepIndex == 1 && syndesmotomyLevel >= 0.99f -> {
                    currentStepIndex = 2
                    activeTool = DentalTool.STRAIGHT_ELEVATOR
                    true
                }
                currentStepIndex == 2 && luxationLevel >= 0.99f -> {
                    currentStepIndex = 3
                    activeTool = DentalTool.EXTRACTION_FORCEPS
                    true
                }
                currentStepIndex == 3 && isToothExtracted -> {
                    currentStepIndex = 4
                    activeTool = DentalTool.SURGICAL_CURETTE
                    true
                }
                currentStepIndex == 4 && socketCurettageProgress >= 0.99f -> {
                    currentStepIndex = 5
                    activeTool = DentalTool.HEMOSTATIC_GAUZE
                    true
                }
                else -> false
            }
            ProcedureType.INFECTION_DRAINAGE -> when {
                currentStepIndex == 0 && anesthesiaLevel >= 0.99f -> {
                    currentStepIndex = 1
                    activeTool = DentalTool.SCALPEL_LANCET
                    true
                }
                currentStepIndex == 1 && pusDrainProgress >= 0.99f -> {
                    currentStepIndex = 2
                    activeTool = DentalTool.SURGICAL_CURETTE
                    true
                }
                currentStepIndex == 2 && curettageProgress >= 0.99f -> {
                    currentStepIndex = 3
                    activeTool = DentalTool.ANTISEPTIC_IRRIGATION
                    true
                }
                currentStepIndex == 3 && antisepticWashLevel >= 0.99f -> {
                    currentStepIndex = 4
                    activeTool = DentalTool.ANTIBIOTIC_DRESSING
                    true
                }
                else -> false
            }
        }
        if (stuckAdvanced) {
            fixes.add("Paso bloqueado sincronizado al siguiente instrumento")
        }

        // 4. Auto-sync tool if learned rule is active and user had wrong tool
        if (autoSyncStepTool && expectedToolForStep != null && !isCameraMode && activeTool != expectedToolForStep) {
            activeTool = expectedToolForStep
            fixes.add("Herramienta sincronizada automáticamente (${expectedToolForStep.shortName})")
        }

        // 5. Auto-show internal nerves if guard is active & pulp flashed
        if (nerveAnatomyGuard && pulpAlertFlash > 0.25f && !showInternalAnatomy) {
            showInternalAnatomy = true
            fixes.add("Vista interna de nervios activada por proximidad pulpar")
        }

        if (fixes.isEmpty()) return null
        val summary = fixes.joinToString(" · ")
        aiRepairedCount++
        lastAutoRepairSummary = summary
        setFeedback("IA Auto-Reparación: $summary", FeedbackTone.GOOD)
        return summary
    }

    companion object {
        const val MIN_ZOOM = 1.45f
        const val MAX_ZOOM = 12.0f
    }

    fun setFeedback(text: String, tone: FeedbackTone) {
        feedbackText = text
        feedbackTone = tone
        feedbackTimestampMs = System.currentTimeMillis()
    }

    fun computeSnapshot(): SimulationSnapshot {
        val (progress, complete) = when (procedureType) {
            ProcedureType.CLEANING -> {
                when (currentStepIndex) {
                    0 -> {
                        var explored = 0
                        for (b in explorerCheckedZones) if (b) explored++
                        (explored / 4f) to false
                    }
                    1 -> {
                        var cleaned = 0
                        for (c in calculusIntegrity) if (c <= 0.05f) cleaned++
                        (cleaned / calculusIntegrity.size.toFloat()) to false
                    }
                    2 -> fineScaleProgress.coerceIn(0f, 1f) to false
                    3 -> rinseProgress.coerceIn(0f, 1f) to false
                    4 -> polishProgress.coerceIn(0f, 1f) to (polishProgress >= 0.99f)
                    else -> 1f to true
                }
            }
            ProcedureType.FILLING -> {
                when (currentStepIndex) {
                    0 -> {
                        var sum = 0f
                        for (c in cariesRemaining) sum += (1f - c)
                        (sum / cariesRemaining.size).coerceIn(0f, 1f) to false
                    }
                    1 -> etchGelLevel.coerceIn(0f, 1f) to false
                    2 -> etchRinsedLevel.coerceIn(0f, 1f) to false
                    3 -> bondingLevel.coerceIn(0f, 1f) to false
                    4 -> compositeLevel.coerceIn(0f, 1f) to false
                    5 -> curingLevel.coerceIn(0f, 1f) to false
                    6 -> fillingPolishLevel.coerceIn(0f, 1f) to (fillingPolishLevel >= 0.99f)
                    else -> 1f to true
                }
            }
            ProcedureType.EXTRACTION -> {
                when (currentStepIndex) {
                    0 -> anesthesiaLevel.coerceIn(0f, 1f) to false
                    1 -> syndesmotomyLevel.coerceIn(0f, 1f) to false
                    2 -> luxationLevel.coerceIn(0f, 1f) to false
                    3 -> forcepsExtractionProgress.coerceIn(0f, 1f) to false
                    4 -> socketCurettageProgress.coerceIn(0f, 1f) to false
                    5 -> gauzeProgress.coerceIn(0f, 1f) to (gauzeProgress >= 0.99f)
                    else -> 1f to true
                }
            }
            ProcedureType.INFECTION_DRAINAGE -> {
                when (currentStepIndex) {
                    0 -> anesthesiaLevel.coerceIn(0f, 1f) to false
                    1 -> pusDrainProgress.coerceIn(0f, 1f) to false
                    2 -> curettageProgress.coerceIn(0f, 1f) to false
                    3 -> antisepticWashLevel.coerceIn(0f, 1f) to false
                    4 -> drainPlacedLevel.coerceIn(0f, 1f) to (drainPlacedLevel >= 0.99f)
                    else -> 1f to true
                }
            }
        }

        val decayedPressure = if (isTouchingSurface) currentPressure else abs(currentPressure) * 0.2f

        val activeStabilizers = listOf(
            aiAngleStabilizer,
            aiPressureDampening,
            autoSyncStepTool,
            safeFramingLock,
            nerveAnatomyGuard
        ).count { it }

        return SimulationSnapshot(
            currentStepIndex = currentStepIndex,
            stepProgress = progress,
            tissueIntegrity = tissueIntegrity.coerceIn(0.25f, 1f),
            pressureLevel = decayedPressure.coerceIn(0f, 1f),
            currentAngleDeg = currentAngleDeg,
            toolTiltOffsetDeg = toolTiltOffsetDeg,
            techniqueIndicator = if (isTouchingSurface) techniqueIndicator else TechniqueIndicator.READY,
            feedbackText = feedbackText,
            feedbackTone = feedbackTone,
            excessiveForceCount = excessiveForceEvents,
            angleWarningCount = angleWarningEvents,
            wrongToolCount = wrongToolEvents,
            healthyDamageCount = healthyDamageEvents,
            showInternalAnatomy = showInternalAnatomy,
            requiresNerveAnatomy = requiresNerveAnatomy,
            aiRepairedCount = aiRepairedCount,
            activeStabilizersCount = activeStabilizers,
            isTouchingSurface = isTouchingSurface,
            isProcedureComplete = complete
        )
    }
}
