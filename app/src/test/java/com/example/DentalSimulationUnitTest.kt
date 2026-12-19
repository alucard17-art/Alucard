package com.example

import com.example.ai.AiFixRule
import com.example.ai.AiRepairAction
import com.example.ai.PlaceholderDentalInstructorAiRepository
import com.example.data.ClinicalCaseGenerator
import com.example.data.ClinicalHistoryCodec
import com.example.data.ClinicalRank
import com.example.data.DentalTool
import com.example.data.KnowledgeLevel
import com.example.data.ProcedureResult
import com.example.data.ProcedureType
import com.example.data.ProgressionEvaluator
import com.example.data.ProgressionRecord
import com.example.data.QualityPreset
import com.example.data.UserPreferences
import com.example.engine3d.CameraPreset
import com.example.engine3d.DentalSimulationState
import com.example.engine3d.MouthZone
import com.example.engine3d.TechniqueIndicator
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DentalSimulationUnitTest {

    @Test
    fun progressionStartsAsStudentAndUnlocksSpecialistWithTechnicalPerformance() {
        var record = ProgressionRecord()
        val initial = ProgressionEvaluator.evaluateState(record)
        assertEquals(ClinicalRank.STUDENT, initial.currentRank)
        assertTrue(initial.isKnowledgeLevelUnlocked(KnowledgeLevel.BEGINNER))
        assertFalse(initial.isKnowledgeLevelUnlocked(KnowledgeLevel.INTERMEDIATE))
        assertFalse(initial.isKnowledgeLevelUnlocked(KnowledgeLevel.ADVANCED))

        // Poor technical performance (< 65%) keeps user at STUDENT
        val beginnerCase = ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.BEGINNER, 1).first()
        val poorResult = ProcedureResult(
            procedureType = beginnerCase.procedureType,
            caseId = beginnerCase.id,
            caseTitle = beginnerCase.title,
            patientName = beginnerCase.patientName,
            accuracyScore = 52,
            tissueIntegrity = 55,
            pressureControl = 50,
            angleControl = 48,
            sequenceScore = 60,
            stars = 1,
            elapsedSeconds = 95,
            feeEarnedUsd = 100,
            clinicalFeedback = emptyList(),
            attemptId = 1L
        )
        val (recAfterPoor, promoPoor) = ProgressionEvaluator.recordOutcome(record, poorResult, beginnerCase)
        record = recAfterPoor
        assertNull(promoPoor)
        assertEquals(ClinicalRank.STUDENT, ProgressionEvaluator.evaluateState(record).currentRank)

        // High technical performance promotes through PRACTITIONER -> RESIDENT (unlocks INTERMEDIATE)
        repeat(3) { idx ->
            val goodResult = ProcedureResult(
                procedureType = ProcedureType.CLEANING,
                caseId = "beg_$idx",
                caseTitle = "Profilaxis",
                patientName = "Paciente",
                accuracyScore = 94,
                tissueIntegrity = 96,
                pressureControl = 95,
                angleControl = 93,
                sequenceScore = 100,
                stars = 3,
                elapsedSeconds = 60,
                feeEarnedUsd = 140,
                clinicalFeedback = emptyList(),
                attemptId = 10L + idx
            )
            record = ProgressionEvaluator.recordOutcome(record, goodResult, beginnerCase).first
        }

        val afterBeginner = ProgressionEvaluator.evaluateState(record)
        assertEquals(ClinicalRank.RESIDENT, afterBeginner.currentRank)
        assertTrue(afterBeginner.isKnowledgeLevelUnlocked(KnowledgeLevel.INTERMEDIATE))
        assertFalse(afterBeginner.isKnowledgeLevelUnlocked(KnowledgeLevel.ADVANCED))

        // Completing 2+ INTERMEDIATE cases with high technical scores promotes to SPECIALIST (unlocks ADVANCED)
        val interCase = ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.INTERMEDIATE, 1).first()
        var lastPromo = null as com.example.data.PromotionEvent?
        repeat(3) { idx ->
            val interResult = ProcedureResult(
                procedureType = ProcedureType.INFECTION_DRAINAGE,
                caseId = "int_$idx",
                caseTitle = "Absceso",
                patientName = "Paciente",
                accuracyScore = 95,
                tissueIntegrity = 96,
                pressureControl = 95,
                angleControl = 94,
                sequenceScore = 100,
                stars = 3,
                elapsedSeconds = 75,
                feeEarnedUsd = 260,
                clinicalFeedback = emptyList(),
                attemptId = 30L + idx
            )
            val pair = ProgressionEvaluator.recordOutcome(record, interResult, interCase)
            record = pair.first
            if (pair.second != null) lastPromo = pair.second
        }

        val specialistState = ProgressionEvaluator.evaluateState(record)
        assertEquals(ClinicalRank.SPECIALIST, specialistState.currentRank)
        assertTrue(specialistState.isKnowledgeLevelUnlocked(KnowledgeLevel.ADVANCED))
        assertNotNull(lastPromo)
        assertEquals(KnowledgeLevel.ADVANCED, lastPromo?.newlyUnlockedLevel)

        // Verify per-procedure stats serialization round-trip
        val raw = ProgressionEvaluator.serializeStats(record.procedureStats)
        val restored = ProgressionEvaluator.deserializeStats(raw)
        assertEquals(record.procedureStats[ProcedureType.INFECTION_DRAINAGE]?.completedCount, restored[ProcedureType.INFECTION_DRAINAGE]?.completedCount)
        assertEquals(record.procedureStats[ProcedureType.CLEANING]?.bestScore, restored[ProcedureType.CLEANING]?.bestScore)
    }

    @Test
    fun dayGeneratorCreatesProgressiveDaysAndEmergencies() {
        val day1 = ClinicalCaseGenerator.generateDaySchedule(1)
        val day3 = ClinicalCaseGenerator.generateDaySchedule(3)
        val emergency = ClinicalCaseGenerator.generateEmergencyCase(dayNumber = 3, existingCount = day3.size)

        assertEquals(4, day1.size)
        assertTrue(day1.any { it.procedureType == ProcedureType.INFECTION_DRAINAGE })
        assertEquals(5, day3.size)
        assertTrue(day3.all { it.severityLevel >= 2 })
        assertTrue(emergency.isEmergency)
        assertTrue(emergency.feeUsd > 120)
    }

    @Test
    fun schedulesAreSeparatedByKnowledgeLevelAndIncludeRequiredTools() {
        val beginner = ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.BEGINNER, dayNumber = 1)
        val intermediate = ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.INTERMEDIATE, dayNumber = 1)
        val advanced = ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.ADVANCED, dayNumber = 1)

        assertTrue(beginner.all { it.knowledgeLevel == KnowledgeLevel.BEGINNER })
        assertTrue(intermediate.all { it.knowledgeLevel == KnowledgeLevel.INTERMEDIATE })
        assertTrue(advanced.all { it.knowledgeLevel == KnowledgeLevel.ADVANCED })
        assertNotEquals(beginner.first().id, advanced.first().id)
        assertTrue(beginner.all { it.tools.isNotEmpty() && it.steps.isNotEmpty() })
        assertTrue(advanced.all { it.severityLevel >= 2 })
    }

    @Test
    fun offlineAiLevelGeneratorCreatesNonRepetitiveCasesWithNotice() = runTest {
        val repo = PlaceholderDentalInstructorAiRepository()
        val firstDay = ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.INTERMEDIATE, 1)
        val avoidKeys = firstDay.map { "${it.patientName}:${it.procedureType.id}" }.toSet()

        val batch = repo.generateLevelCases(
            knowledgeLevel = KnowledgeLevel.INTERMEDIATE,
            dayNumber = 2,
            avoidPatientTypeKeys = avoidKeys
        )

        assertTrue(batch.isPlaceholderMode)
        assertTrue(batch.noticeBanner.contains("Firebase", ignoreCase = true))
        assertTrue(batch.cases.isNotEmpty())
        assertTrue(batch.cases.all { it.knowledgeLevel == KnowledgeLevel.INTERMEDIATE })
    }

    @Test
    fun practiceGeneratorBuildsInfectionCaseWith5Steps() {
        val practice = ClinicalCaseGenerator.generatePracticeCase(ProcedureType.INFECTION_DRAINAGE, severity = 3)
        assertEquals(ProcedureType.INFECTION_DRAINAGE, practice.procedureType)
        assertEquals(5, practice.steps.size)
        assertEquals(DentalTool.ANESTHESIA_SYRINGE, practice.steps.first().requiredTool)
        assertEquals(DentalTool.ANTIBIOTIC_DRESSING, practice.steps.last().requiredTool)
    }

    @Test
    fun simulationStateTracksProgressPenaltiesAndMouthViewFlag() {
        val state = DentalSimulationState()
        state.showFullMouth = true
        assertTrue(state.showFullMouth)

        state.reset(ProcedureType.FILLING, toothIdx = 1, severity = 2)

        assertEquals(1, state.targetToothIndex)
        assertEquals(2, state.severityLevel)
        assertEquals(DentalTool.HIGH_SPEED_DRILL, state.activeTool)

        // Simulate completing all 7 realistic filling stages
        for (i in state.cariesRemaining.indices) state.cariesRemaining[i] = 0f
        state.etchGelLevel = 1f
        state.etchRinsedLevel = 1f
        state.bondingLevel = 1f
        state.compositeLevel = 1f
        state.curingLevel = 1f
        state.fillingPolishLevel = 1f
        state.currentStepIndex = 6

        val snap = state.computeSnapshot()
        assertTrue(snap.isProcedureComplete)
        assertEquals(1f, snap.stepProgress, 0.01f)
        assertEquals(TechniqueIndicator.READY, snap.techniqueIndicator)
    }

    @Test
    fun infectionDrainageSimulationCompletesAllFiveStages() {
        val state = DentalSimulationState()
        state.reset(ProcedureType.INFECTION_DRAINAGE, toothIdx = 1, severity = 2)

        assertEquals(DentalTool.ANESTHESIA_SYRINGE, state.activeTool)
        assertEquals(1f, state.abscessSwelling, 0.01f)

        state.anesthesiaLevel = 1f
        state.pusDrainProgress = 1f
        state.antisepticWashLevel = 1f
        state.curettageProgress = 1f
        state.drainPlacedLevel = 1f
        state.currentStepIndex = 4

        val snap = state.computeSnapshot()
        assertTrue(snap.isProcedureComplete)
        assertEquals(1f, snap.stepProgress, 0.01f)
    }

    @Test
    fun extractionRequiresPriorAnesthesiaAndLuxationAndCompletes6Steps() {
        val extCase = ClinicalCaseGenerator.generatePracticeCase(ProcedureType.EXTRACTION, severity = 2)
        assertEquals(6, extCase.steps.size)
        assertEquals(DentalTool.SYNDESMOTOME, extCase.steps[1].requiredTool)
        assertEquals(DentalTool.SURGICAL_CURETTE, extCase.steps[4].requiredTool)

        val cleanCase = ClinicalCaseGenerator.generatePracticeCase(ProcedureType.CLEANING, severity = 1)
        assertEquals(5, cleanCase.steps.size)
        assertEquals(DentalTool.SURGICAL_CURETTE, cleanCase.steps[2].requiredTool)

        val state = DentalSimulationState()
        state.reset(ProcedureType.EXTRACTION, toothIdx = 2, severity = 1, periapicalLesion = true)
        assertFalse(state.isToothExtracted)
        assertTrue(state.hasPeriapicalLesion)
        assertEquals(DentalTool.ANESTHESIA_SYRINGE, state.activeTool)

        state.anesthesiaLevel = 1f
        state.syndesmotomyLevel = 1f
        state.luxationLevel = 1f
        state.forcepsExtractionProgress = 1f
        state.isToothExtracted = true
        state.socketCurettageProgress = 1f
        state.gauzeProgress = 1f
        state.currentStepIndex = 5
        assertTrue(state.computeSnapshot().isProcedureComplete)
    }

    @Test
    fun placeholderInstructorReturnsMarkedSampleNotice() = runTest {
        val repo = PlaceholderDentalInstructorAiRepository()
        val c = ClinicalCaseGenerator.generatePracticeCase(ProcedureType.INFECTION_DRAINAGE, 2)
        val state = DentalSimulationState()
        state.reset(c.procedureType, c.targetToothIndex, c.severityLevel)

        val report = repo.evaluateLiveTechnique(
            clinicalCase = c,
            currentStep = c.steps.first(),
            snapshot = state.computeSnapshot(),
            userQuestion = "¿Cómo manejo una infección?"
        )
        assertTrue(report.isPlaceholderMode)
        assertTrue(report.noticeBanner.contains("Firebase", ignoreCase = true))
        assertTrue(report.answerToQuestion?.contains("Muestra", ignoreCase = true) == true)
    }

    @Test
    fun cameraZoomAndFiveClinicalViewsFocusCorrectly() {
        val state = DentalSimulationState()
        state.reset(ProcedureType.FILLING, toothIdx = 2, severity = 2)

        state.adjustZoom(-20f)
        assertEquals(DentalSimulationState.MIN_ZOOM, state.targetZoom, 0.001f)

        state.adjustZoom(30f)
        assertEquals(DentalSimulationState.MAX_ZOOM, state.targetZoom, 0.001f)

        // Verify all 5 anatomical camera views: Frente, Lat. Izq., Lat. Der., Arriba, Abajo
        assertEquals(5, CameraPreset.entries.size)
        state.applyCameraPreset(CameraPreset.FRONT)
        assertEquals(0f, state.targetYawDeg, 0.001f)

        state.applyCameraPreset(CameraPreset.LEFT_SIDE)
        assertTrue(state.targetYawDeg < -50f)

        state.applyCameraPreset(CameraPreset.RIGHT_SIDE)
        assertTrue(state.targetYawDeg > 50f)

        state.applyCameraPreset(CameraPreset.TOP)
        assertTrue(state.targetPitchDeg > 60f)

        state.applyCameraPreset(CameraPreset.BOTTOM)
        assertTrue(state.targetPitchDeg < -50f)
        assertTrue(state.targetLookAtY > 1.5f)
        assertNull(state.sanitizeAndSelfHeal())

        state.applyMouthZone(MouthZone.LEFT_MOLARS)
        assertEquals(MouthZone.LEFT_MOLARS.lookX, state.targetLookAtX, 0.001f)
        assertEquals(MouthZone.LEFT_MOLARS.zoom, state.targetZoom, 0.001f)

        state.applyMouthZone(MouthZone.UPPER_PALATE)
        assertTrue(state.targetLookAtY > 1.5f)
        assertTrue(state.targetPitchDeg < -40f)

        state.focusOnTargetTooth()
        assertEquals(1.45f, state.targetLookAtX, 0.001f)
        assertEquals(-0.37f, state.targetLookAtZ, 0.001f)
        assertEquals(2.7f, state.targetZoom, 0.001f)
    }

    @Test
    fun clinicalHistoryCodecPreservesDiagnosisScoreAndTechnicalErrors() {
        val clinicalCase = ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.INTERMEDIATE, 1)
            .first { it.procedureType == ProcedureType.INFECTION_DRAINAGE }

        val result = ProcedureResult(
            procedureType = clinicalCase.procedureType,
            caseId = clinicalCase.id,
            caseTitle = clinicalCase.title,
            patientName = clinicalCase.patientName,
            diagnosis = clinicalCase.diagnosis,
            toothNotation = clinicalCase.toothNotation,
            knowledgeLevel = clinicalCase.knowledgeLevel,
            accuracyScore = 81,
            tissueIntegrity = 79,
            pressureControl = 74,
            angleControl = 86,
            sequenceScore = 90,
            stars = 2,
            elapsedSeconds = 88,
            feeEarnedUsd = 220,
            excessiveForceCount = 2,
            angleWarningCount = 1,
            wrongToolCount = 1,
            healthyDamageCount = 0,
            technicalErrors = listOf(
                "Exceso de presión (2x): riesgo de trauma al 100% en tejido",
                "Inclinación incorrecta (1x): ángulo fuera de tolerancia",
                "Cambio de instrumental erróneo (1x)"
            ),
            clinicalFeedback = listOf("Buen drenaje tras corregir la presión."),
            attemptId = 9001L
        )

        val entry = ClinicalHistoryCodec.createEntry(result, clinicalCase, timestampMs = 1700000000000L)
        assertEquals(clinicalCase.diagnosis, entry.diagnosis)
        assertEquals(81, entry.accuracyScore)
        assertEquals(4, entry.totalErrorCount)

        val encoded = ClinicalHistoryCodec.serialize(listOf(entry))
        val decoded = ClinicalHistoryCodec.deserialize(encoded)

        assertEquals(1, decoded.size)
        val restored = decoded.first()
        assertEquals(9001L, restored.attemptId)
        assertEquals(clinicalCase.diagnosis, restored.diagnosis)
        assertEquals(clinicalCase.toothNotation, restored.toothNotation)
        assertEquals(KnowledgeLevel.INTERMEDIATE, restored.knowledgeLevel)
        assertEquals(81, restored.accuracyScore)
        assertEquals(4, restored.totalErrorCount)
        assertEquals(3, restored.technicalErrors.size)
        assertTrue(restored.technicalErrors.first().contains("100%"))
        assertEquals(listOf("Buen drenaje tras corregir la presión."), restored.clinicalFeedback)
    }

    @Test
    fun internalNerveAnatomyIsHiddenByDefaultAndEnabledForSevereNerveCases() {
        val beginnerCases = ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.BEGINNER, dayNumber = 1)
        assertTrue(beginnerCases.none { it.requiresNerveAnatomy })

        val deepCaries = ClinicalCaseGenerator.generatePracticeCase(ProcedureType.FILLING, severity = 3)
        assertTrue(deepCaries.requiresNerveAnatomy)

        val severeAbscess = ClinicalCaseGenerator.generatePracticeCase(ProcedureType.INFECTION_DRAINAGE, severity = 3)
        assertTrue(severeAbscess.requiresNerveAnatomy)

        val state = DentalSimulationState()
        state.reset(ProcedureType.CLEANING, toothIdx = 1, severity = 1, requiresNerveAnatomy = false)
        assertFalse(state.requiresNerveAnatomy)
        assertFalse(state.showInternalAnatomy)
        assertFalse(state.computeSnapshot().showInternalAnatomy)

        state.toggleInternalAnatomy()
        assertTrue(state.showInternalAnatomy)
        assertTrue(state.computeSnapshot().showInternalAnatomy)

        state.reset(
            ProcedureType.FILLING,
            toothIdx = 1,
            severity = 3,
            requiresNerveAnatomy = deepCaries.requiresNerveAnatomy
        )
        assertTrue(state.requiresNerveAnatomy)
        assertTrue(state.showInternalAnatomy)
    }

    @Test
    fun selfHealingFixesCorruptedCameraStuckStepAndPersistsLearnedRules() = runTest {
        val state = DentalSimulationState()
        state.reset(ProcedureType.FILLING, toothIdx = 1, severity = 2)

        // Simulate runtime NaN/corrupted camera & stuck caries step despite completion
        state.targetZoom = Float.NaN
        state.cameraLookAtX = 99f
        for (i in state.cariesRemaining.indices) state.cariesRemaining[i] = 0f

        val fixSummary = state.sanitizeAndSelfHeal(DentalTool.HIGH_SPEED_DRILL)
        assertNotNull(fixSummary)
        assertTrue(state.targetZoom.isFinite())
        assertTrue(state.targetZoom in DentalSimulationState.MIN_ZOOM..DentalSimulationState.MAX_ZOOM)
        assertEquals(1, state.currentStepIndex)
        assertEquals(DentalTool.ETCH_GEL, state.activeTool)
        assertTrue(state.aiRepairedCount >= 1)

        // Verify AI error diagnosis for reported issues returns concrete repair actions + learned rule
        val repo = PlaceholderDentalInstructorAiRepository()
        val c = ClinicalCaseGenerator.generatePracticeCase(ProcedureType.FILLING, 2)
        val plan = repo.diagnoseAndRepairError(
            clinicalCase = c,
            currentStep = c.steps[state.currentStepIndex],
            snapshot = state.computeSnapshot(),
            errorDescription = "El ángulo de herramienta falla mucho",
            activeRules = emptySet()
        )
        assertTrue(plan.appliedActions.contains(AiRepairAction.ALIGN_OPTIMAL_ANGLE))
        assertTrue(plan.appliedActions.contains(AiRepairAction.ENABLE_ANGLE_STABILIZER))
        assertEquals(AiFixRule.AUTO_CALIBRATE_ANGLE, plan.learnedRule)

        // Verify learned AI fix rules serialize/deserialize and apply to state
        val rules = setOf(AiFixRule.AUTO_CALIBRATE_ANGLE, AiFixRule.PRESSURE_DAMPENING, AiFixRule.AUTO_SYNC_STEP_TOOL)
        val encoded = AiFixRule.serialize(rules)
        val decoded = AiFixRule.deserialize(encoded)
        assertEquals(rules, decoded)

        state.applyLearnedFixRules(decoded)
        assertTrue(state.aiAngleStabilizer)
        assertTrue(state.aiPressureDampening)
        assertTrue(state.autoSyncStepTool)
        assertEquals(3, state.computeSnapshot().activeStabilizersCount)
    }

    @Test
    fun qualityPresetsAndHudPreferencesConfigureFluidityProperly() {
        val base = UserPreferences()
        assertEquals(QualityPreset.MEDIUM, base.qualityPreset)
        assertTrue(base.touchAssistEasy)
        assertTrue(base.hudShowHeaderBar)
        assertTrue(base.hudShowStepGuide)
        assertTrue(base.hudShowTelemetry)
        assertTrue(base.hudShowCameraBars)
        assertTrue(base.hudShowZoomControls)
        assertTrue(base.hudShowRightDock)
        assertTrue(base.hudShowFeedbackBanner)
        assertTrue(base.hudShowTiltSlider)
        assertTrue(base.hudShowToolTray)

        val low = base.withQualityPreset(QualityPreset.LOW)
        assertEquals(QualityPreset.LOW, low.qualityPreset)
        assertEquals(0.55f, low.renderScale, 0.001f)
        assertEquals(30, low.targetFps)
        assertEquals(0, low.shaderQuality)
        assertEquals(1, low.particleQuality)
        assertFalse(low.uiAnimationsEnabled)
        assertTrue(low.touchAssistEasy)

        val medium = low.withQualityPreset(QualityPreset.MEDIUM)
        assertEquals(QualityPreset.MEDIUM, medium.qualityPreset)
        assertEquals(0.78f, medium.renderScale, 0.001f)
        assertEquals(45, medium.targetFps)
        assertEquals(1, medium.shaderQuality)
        assertTrue(medium.uiAnimationsEnabled)

        val high = medium.withQualityPreset(QualityPreset.HIGH)
        assertEquals(QualityPreset.HIGH, high.qualityPreset)
        assertEquals(1.0f, high.renderScale, 0.001f)
        assertEquals(60, high.targetFps)
        assertEquals(2, high.shaderQuality)
        assertEquals(2, high.particleQuality)
        assertEquals(2, high.mouthDetailLevel)
        assertTrue(high.showFullMouth)
        assertTrue(high.uiAnimationsEnabled)

        val custom = high.withQualityPreset(QualityPreset.CUSTOM)
        assertEquals(QualityPreset.CUSTOM, custom.qualityPreset)
        assertEquals(1.0f, custom.renderScale, 0.001f)
    }

    @Test
    fun simulationStateExposesFluidityDefaultsAndTouchingSurfaceSnapshot() {
        val state = DentalSimulationState()
        assertEquals(60, state.targetFps)
        assertEquals(1, state.shaderQuality)
        assertEquals(2, state.particleQuality)
        assertTrue(state.touchAssistEasy)
        assertTrue(state.show3dGuideBeacon)
        assertEquals(1.15f, state.cameraSensitivity, 0.001f)
        assertEquals(1.15f, state.toolSpeedMultiplier, 0.001f)
        assertEquals(1.45f, DentalSimulationState.MIN_ZOOM, 0.001f)

        state.reset(ProcedureType.CLEANING, toothIdx = 1, severity = 1)
        assertFalse(state.computeSnapshot().isTouchingSurface)

        state.isTouchingSurface = true
        assertTrue(state.computeSnapshot().isTouchingSurface)

        state.isTouchingSurface = false
        assertFalse(state.computeSnapshot().isTouchingSurface)
    }
}
