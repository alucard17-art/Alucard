package com.example.ai

import com.example.data.ClinicalCase
import com.example.data.ClinicalCaseGenerator
import com.example.data.KnowledgeLevel
import com.example.data.ProcedureStep
import com.example.data.ProcedureType
import com.example.engine3d.SimulationSnapshot
import com.example.engine3d.TechniqueIndicator
import kotlinx.coroutines.delay

enum class AiFixRule(
    val id: String,
    val title: String,
    val preventionSummary: String
) {
    AUTO_CALIBRATE_ANGLE(
        id = "auto_calibrate_angle",
        title = "Auto-calibración angular",
        preventionSummary = "Estabiliza el ángulo del instrumento para evitar desviaciones repetidas."
    ),
    PRESSURE_DAMPENING(
        id = "pressure_dampening",
        title = "Amortiguación de presión",
        preventionSummary = "Suaviza picos bruscos de velocidad/fuerza al trabajar sobre el diente."
    ),
    AUTO_SYNC_STEP_TOOL(
        id = "auto_sync_step_tool",
        title = "Sincronización paso/herramienta",
        preventionSummary = "Selecciona automáticamente la herramienta requerida al cambiar o desbloquear un paso."
    ),
    SAFE_FRAMING_LOCK(
        id = "safe_framing_lock",
        title = "Encuadre 3D estable",
        preventionSummary = "Recalibra el zoom y la orientación de la boca para que nada quede fuera de cuadro."
    ),
    NERVE_ANATOMY_GUARD(
        id = "nerve_anatomy_guard",
        title = "Guardia neurovascular",
        preventionSummary = "Muestra nervios y cámara pulpar automáticamente ante proximidad profunda o alertas."
    );

    companion object {
        fun serialize(rules: Set<AiFixRule>): String =
            rules.joinToString(",") { it.id }

        fun deserialize(raw: String): Set<AiFixRule> {
            if (raw.isBlank()) return emptySet()
            val byId = entries.associateBy { it.id }
            return raw.split(",").mapNotNull { byId[it.trim()] }.toSet()
        }
    }
}

enum class AiRepairAction {
    ALIGN_OPTIMAL_ANGLE,
    SELECT_REQUIRED_TOOL,
    FOCUS_AND_RESET_CAMERA,
    REPAIR_STEP_AND_MESH,
    ENABLE_ANGLE_STABILIZER,
    ENABLE_PRESSURE_DAMPENING,
    CALIBRATE_MOUTH_VIEW,
    SHOW_NERVE_ANATOMY,
    RESTORE_FALSE_PENALTY_INTEGRITY
}

data class AiRepairPlan(
    val diagnosisSummary: String,
    val appliedActions: List<AiRepairAction>,
    val learnedRule: AiFixRule?,
    val confirmationMessage: String
)

data class AiRepairRecord(
    val timestampMs: Long,
    val sourceLabel: String,
    val summary: String,
    val ruleSaved: AiFixRule? = null
)

data class InstructorFeedbackReport(
    val isPlaceholderMode: Boolean,
    val noticeBanner: String,
    val whatIsGood: String,
    val whatNeedsCorrection: String,
    val nextActionTip: String,
    val answerToQuestion: String? = null
)

data class GeneratedLevelBatch(
    val isPlaceholderMode: Boolean,
    val noticeBanner: String,
    val cases: List<ClinicalCase>
)

interface DentalInstructorAiRepository {
    suspend fun evaluateLiveTechnique(
        clinicalCase: ClinicalCase,
        currentStep: ProcedureStep,
        snapshot: SimulationSnapshot,
        userQuestion: String? = null
    ): InstructorFeedbackReport

    suspend fun generateLevelCases(
        knowledgeLevel: KnowledgeLevel,
        dayNumber: Int,
        avoidPatientTypeKeys: Set<String>
    ): GeneratedLevelBatch

    suspend fun diagnoseAndRepairError(
        clinicalCase: ClinicalCase,
        currentStep: ProcedureStep,
        snapshot: SimulationSnapshot,
        errorDescription: String?,
        activeRules: Set<AiFixRule>
    ): AiRepairPlan
}

/**
 * Fallback placeholder instructor used when Firebase AI Logic is not enabled.
 * Generates varied non-repetitive procedural levels offline (without Internet),
 * evaluates technique, and executes deterministic simulator self-healing & learned fixes.
 */
class PlaceholderDentalInstructorAiRepository : DentalInstructorAiRepository {

    override suspend fun evaluateLiveTechnique(
        clinicalCase: ClinicalCase,
        currentStep: ProcedureStep,
        snapshot: SimulationSnapshot,
        userQuestion: String?
    ): InstructorFeedbackReport {
        delay(180L)

        val notice = "Modo sin conexión / muestra (sin Firebase): las respuestas en vivo de Gemini requieren habilitar Firebase AI Logic. Mostrando evaluación de muestra según tu telemetría actual."

        val goodPart = buildString {
            if (snapshot.tissueIntegrity >= 0.90f) {
                append("Excelente preservación de tejidos sanos (${(snapshot.tissueIntegrity * 100).toInt()}%). ")
            } else {
                append("Avance completado al ${(snapshot.stepProgress * 100).toInt()}% en ${currentStep.title}. ")
            }
            if (snapshot.excessiveForceCount == 0) {
                append("Control de fuerza suave y sin trauma térmico.")
            } else {
                append("Buena intención clínica; mantén la calma en cada pasada.")
            }
        }

        val correctionPart = when {
            snapshot.techniqueIndicator == TechniqueIndicator.ANGLE_WARNING || snapshot.angleWarningCount > 0 ->
                "Ajusta tu ángulo de trabajo: actualmente marca ${snapshot.currentAngleDeg}°. Para ${currentStep.requiredTool.shortName}, busca ${currentStep.requiredTool.optimalAngleGuide}."
            snapshot.techniqueIndicator == TechniqueIndicator.PRESSURE_WARNING || snapshot.excessiveForceCount > 0 ->
                "Presión o velocidad demasiado alta (${snapshot.excessiveForceCount} alertas). Desliza con toques más ligeros para evitar lesionar esmalte o encía."
            snapshot.techniqueIndicator == TechniqueIndicator.TISSUE_DANGER || snapshot.healthyDamageCount > 0 ->
                "Cuidado con la zona anatómica: estás tocando tejido sano periférico o saltando un paso previo (anestesia/luxación)."
            snapshot.wrongToolCount > 0 ->
                "Verifica el instrumental: el paso actual requiere ${currentStep.requiredTool.displayName}."
            else ->
                "Sin errores críticos registrados hasta ahora. Mantén este mismo ritmo y angulación."
        }

        val nextTip = "${currentStep.gestureCoach}. (${currentStep.clinicalRationale})"

        val answer = if (!userQuestion.isNullOrBlank()) {
            when {
                userQuestion.contains("ángulo", ignoreCase = true) ->
                    "[Muestra] Con ${currentStep.requiredTool.displayName}, el ángulo ideal es ${currentStep.requiredTool.optimalAngleGuide}. Usa el deslizador inferior de Inclinación para alinear el instrumento en 3D."
                userQuestion.contains("presión", ignoreCase = true) || userQuestion.contains("fuerza", ignoreCase = true) ->
                    "[Muestra] Cuando deslizas muy rápido o aprietas fuera de la lesión, el tejido sano recibe trauma mecánico o térmico. Realiza pasadas cortas y suaves."
                userQuestion.contains("infección", ignoreCase = true) || clinicalCase.procedureType == ProcedureType.INFECTION_DRAINAGE ->
                    "[Muestra] En infecciones y abscesos nunca pinches con anestesia directo en el pus; anestesia el borde sano, incide en el punto más blando, lava con clorhexidina y deja drenaje."
                else ->
                    "[Muestra] Para «$userQuestion»: enfócate ahora en ${currentStep.title} usando ${currentStep.requiredTool.displayName}. ${currentStep.gestureCoach}."
            }
        } else {
            null
        }

        return InstructorFeedbackReport(
            isPlaceholderMode = true,
            noticeBanner = notice,
            whatIsGood = goodPart,
            whatNeedsCorrection = correctionPart,
            nextActionTip = nextTip,
            answerToQuestion = answer
        )
    }

    override suspend fun generateLevelCases(
        knowledgeLevel: KnowledgeLevel,
        dayNumber: Int,
        avoidPatientTypeKeys: Set<String>
    ): GeneratedLevelBatch {
        delay(120L)
        val cases = ClinicalCaseGenerator.generateScheduleForLevel(
            level = knowledgeLevel,
            dayNumber = dayNumber,
            avoidKeys = avoidPatientTypeKeys,
            seedSalt = System.nanoTime()
        )
        return GeneratedLevelBatch(
            isPlaceholderMode = true,
            noticeBanner = "Generación sin Internet (modo muestra): casos variados generados localmente para ${knowledgeLevel.badge}. Habilita Firebase AI Logic para generación dinámica con Gemini.",
            cases = cases
        )
    }

    override suspend fun diagnoseAndRepairError(
        clinicalCase: ClinicalCase,
        currentStep: ProcedureStep,
        snapshot: SimulationSnapshot,
        errorDescription: String?,
        activeRules: Set<AiFixRule>
    ): AiRepairPlan {
        delay(90L)
        val desc = errorDescription?.lowercase().orEmpty()

        return when {
            desc.contains("paso") || desc.contains("avanza") || desc.contains("bloque") || desc.contains("traba") -> {
                AiRepairPlan(
                    diagnosisSummary = "Detecté un bloqueo o desincronización en «${currentStep.title}» (${(snapshot.stepProgress * 100).toInt()}% completado).",
                    appliedActions = listOf(
                        AiRepairAction.REPAIR_STEP_AND_MESH,
                        AiRepairAction.SELECT_REQUIRED_TOOL,
                        AiRepairAction.FOCUS_AND_RESET_CAMERA,
                        AiRepairAction.RESTORE_FALSE_PENALTY_INTEGRITY
                    ),
                    learnedRule = AiFixRule.AUTO_SYNC_STEP_TOOL,
                    confirmationMessage = "Paso sincronizado con ${currentStep.requiredTool.displayName} y avance desbloqueado de forma permanente."
                )
            }
            desc.contains("cámara") || desc.contains("camara") || desc.contains("zoom") || desc.contains("boca") ||
                desc.contains("lejos") || desc.contains("cerca") || desc.contains("labio") || desc.contains("diente") ||
                desc.contains("visual") || desc.contains("mal") -> {
                AiRepairPlan(
                    diagnosisSummary = "Encuadre 3D o visibilidad anatómica desajustada en ${clinicalCase.toothNotation}.",
                    appliedActions = listOf(
                        AiRepairAction.FOCUS_AND_RESET_CAMERA,
                        AiRepairAction.CALIBRATE_MOUTH_VIEW,
                        AiRepairAction.REPAIR_STEP_AND_MESH
                    ),
                    learnedRule = AiFixRule.SAFE_FRAMING_LOCK,
                    confirmationMessage = "Vista 3D reenfocada en ${clinicalCase.toothNotation} con encuadre estable guardado."
                )
            }
            desc.contains("nervio") || desc.contains("pulpa") || desc.contains("raíz") || desc.contains("raiz") ||
                desc.contains("dolor") -> {
                AiRepairPlan(
                    diagnosisSummary = "El procedimiento está cerca de estructuras neurovasculares internas; activando guía visual interna.",
                    appliedActions = listOf(
                        AiRepairAction.SHOW_NERVE_ANATOMY,
                        AiRepairAction.ENABLE_PRESSURE_DAMPENING,
                        AiRepairAction.FOCUS_AND_RESET_CAMERA
                    ),
                    learnedRule = AiFixRule.NERVE_ANATOMY_GUARD,
                    confirmationMessage = "Anatomía interna y guardia neurovascular activadas para evitar lesiones pulpares."
                )
            }
            desc.contains("ángulo") || desc.contains("angulo") || desc.contains("inclin") ||
                snapshot.techniqueIndicator == TechniqueIndicator.ANGLE_WARNING || snapshot.angleWarningCount > 0 -> {
                AiRepairPlan(
                    diagnosisSummary = "Desviación angular detectada (${snapshot.currentAngleDeg}°) frente al rango óptimo (${currentStep.requiredTool.optimalAngleGuide}).",
                    appliedActions = listOf(
                        AiRepairAction.ALIGN_OPTIMAL_ANGLE,
                        AiRepairAction.ENABLE_ANGLE_STABILIZER,
                        AiRepairAction.SELECT_REQUIRED_TOOL
                    ),
                    learnedRule = AiFixRule.AUTO_CALIBRATE_ANGLE,
                    confirmationMessage = "Ángulo recalibrado para ${currentStep.requiredTool.shortName} con estabilizador permanente."
                )
            }
            desc.contains("presión") || desc.contains("presion") || desc.contains("fuerza") || desc.contains("sensible") ||
                snapshot.techniqueIndicator == TechniqueIndicator.PRESSURE_WARNING || snapshot.excessiveForceCount > 0 -> {
                AiRepairPlan(
                    diagnosisSummary = "Picos de presión o sensibilidad excesiva detectados (${snapshot.excessiveForceCount} alertas).",
                    appliedActions = listOf(
                        AiRepairAction.ENABLE_PRESSURE_DAMPENING,
                        AiRepairAction.RESTORE_FALSE_PENALTY_INTEGRITY
                    ),
                    learnedRule = AiFixRule.PRESSURE_DAMPENING,
                    confirmationMessage = "Amortiguación de presión activada y guardada para evitar alertas bruscas."
                )
            }
            desc.contains("herramienta") || desc.contains("instrumento") || snapshot.wrongToolCount > 0 -> {
                AiRepairPlan(
                    diagnosisSummary = "Desfase de instrumental: el paso actual requiere ${currentStep.requiredTool.displayName}.",
                    appliedActions = listOf(
                        AiRepairAction.SELECT_REQUIRED_TOOL,
                        AiRepairAction.ALIGN_OPTIMAL_ANGLE
                    ),
                    learnedRule = AiFixRule.AUTO_SYNC_STEP_TOOL,
                    confirmationMessage = "Herramienta correcta equipada y sincronización automática guardada."
                )
            }
            else -> {
                val chosenRule = when {
                    !activeRules.contains(AiFixRule.AUTO_SYNC_STEP_TOOL) -> AiFixRule.AUTO_SYNC_STEP_TOOL
                    !activeRules.contains(AiFixRule.AUTO_CALIBRATE_ANGLE) -> AiFixRule.AUTO_CALIBRATE_ANGLE
                    !activeRules.contains(AiFixRule.PRESSURE_DAMPENING) -> AiFixRule.PRESSURE_DAMPENING
                    else -> AiFixRule.SAFE_FRAMING_LOCK
                }
                AiRepairPlan(
                    diagnosisSummary = if (errorDescription.isNullOrBlank()) {
                        "Revisión preventiva completa ejecutada en ${currentStep.title}."
                    } else {
                        "Diagnóstico aplicado al reporte «$errorDescription»: recalibrando estado 3D, herramienta y tolerancias."
                    },
                    appliedActions = listOf(
                        AiRepairAction.REPAIR_STEP_AND_MESH,
                        AiRepairAction.SELECT_REQUIRED_TOOL,
                        AiRepairAction.ALIGN_OPTIMAL_ANGLE,
                        AiRepairAction.FOCUS_AND_RESET_CAMERA,
                        AiRepairAction.ENABLE_ANGLE_STABILIZER,
                        AiRepairAction.ENABLE_PRESSURE_DAMPENING,
                        AiRepairAction.RESTORE_FALSE_PENALTY_INTEGRITY
                    ),
                    learnedRule = chosenRule,
                    confirmationMessage = "Simulador recalibrado y regla preventiva «${chosenRule.title}» activada."
                )
            }
        }
    }
}
