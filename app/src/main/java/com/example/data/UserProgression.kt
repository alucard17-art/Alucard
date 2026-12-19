package com.example.data

import kotlin.math.roundToInt

enum class ClinicalRank(
    val tier: Int,
    val title: String,
    val badge: String,
    val minProcedures: Int,
    val minAvgTechnicalScore: Int,
    val minIntermediateCases: Int,
    val unlockedKnowledgeLevel: KnowledgeLevel,
    val unlockSummary: String
) {
    STUDENT(
        tier = 1,
        title = "Estudiante",
        badge = "Grado I · Estudiante",
        minProcedures = 0,
        minAvgTechnicalScore = 0,
        minIntermediateCases = 0,
        unlockedKnowledgeLevel = KnowledgeLevel.BEGINNER,
        unlockSummary = "Nivel Principiante disponible: profilaxis, empastes y abscesos iniciales."
    ),
    PRACTITIONER(
        tier = 2,
        title = "Practicante",
        badge = "Grado II · Practicante",
        minProcedures = 1,
        minAvgTechnicalScore = 65,
        minIntermediateCases = 0,
        unlockedKnowledgeLevel = KnowledgeLevel.BEGINNER,
        unlockSummary = "Has superado tu primer procedimiento con técnica segura."
    ),
    RESIDENT(
        tier = 3,
        title = "Residente",
        badge = "Grado III · Residente",
        minProcedures = 2,
        minAvgTechnicalScore = 72,
        minIntermediateCases = 0,
        unlockedKnowledgeLevel = KnowledgeLevel.INTERMEDIATE,
        unlockSummary = "Desbloquea Nivel Intermedio: caries dentinarias, exodoncias con lesión y abscesos agudos."
    ),
    ATTENDING(
        tier = 4,
        title = "Odontólogo Titular",
        badge = "Grado IV · Titular",
        minProcedures = 4,
        minAvgTechnicalScore = 78,
        minIntermediateCases = 1,
        unlockedKnowledgeLevel = KnowledgeLevel.INTERMEDIATE,
        unlockSummary = "Consistencia técnica demostrada en casos de complejidad intermedia."
    ),
    SPECIALIST(
        tier = 5,
        title = "Especialista",
        badge = "Grado V · Especialista",
        minProcedures = 6,
        minAvgTechnicalScore = 82,
        minIntermediateCases = 2,
        unlockedKnowledgeLevel = KnowledgeLevel.ADVANCED,
        unlockSummary = "Desbloquea Nivel Avanzado: caries cercanas a pulpa, fístulas y urgencias complejas."
    );

    fun nextRank(): ClinicalRank? = entries.firstOrNull { it.tier == tier + 1 }

    companion object {
        fun fromTier(tier: Int): ClinicalRank =
            entries.firstOrNull { it.tier == tier } ?: STUDENT
    }
}

data class ProcedureTrackStats(
    val completedCount: Int = 0,
    val bestScore: Int = 0,
    val sumScore: Int = 0
) {
    val averageScore: Int
        get() = if (completedCount == 0) 0 else (sumScore / completedCount.toFloat()).roundToInt()
}

data class ProgressionRecord(
    val totalXp: Int = 0,
    val totalPatientsTreated: Int = 0,
    val totalEarningsUsd: Int = 0,
    val intermediateCompleted: Int = 0,
    val advancedCompleted: Int = 0,
    val sumAccuracy: Int = 0,
    val sumTissue: Int = 0,
    val sumPressure: Int = 0,
    val sumAngle: Int = 0,
    val procedureStats: Map<ProcedureType, ProcedureTrackStats> = emptyMap(),
    val completedCaseIds: Set<String> = emptySet()
)

data class PromotionEvent(
    val previousRank: ClinicalRank,
    val newRank: ClinicalRank,
    val newlyUnlockedLevel: KnowledgeLevel?
)

data class UserProgressionState(
    val record: ProgressionRecord = ProgressionRecord(),
    val currentRank: ClinicalRank = ClinicalRank.STUDENT,
    val nextRank: ClinicalRank? = ClinicalRank.PRACTITIONER,
    val maxUnlockedKnowledgeLevel: KnowledgeLevel = KnowledgeLevel.BEGINNER,
    val averageAccuracy: Int = 0,
    val averageTissueIntegrity: Int = 0,
    val averagePressureControl: Int = 0,
    val averageAngleControl: Int = 0,
    val averageTechnicalScore: Int = 0,
    val progressToNextRankFraction: Float = 0f,
    val nextRankHint: String = "Completa 1 procedimiento con ≥ 65% de precisión técnica para ascender a Practicante."
) {
    fun isKnowledgeLevelUnlocked(level: KnowledgeLevel): Boolean =
        level.level <= maxUnlockedKnowledgeLevel.level
}

object ProgressionEvaluator {

    fun evaluateState(record: ProgressionRecord): UserProgressionState {
        val count = record.totalPatientsTreated
        val avgAcc = if (count == 0) 0 else (record.sumAccuracy / count.toFloat()).roundToInt()
        val avgTissue = if (count == 0) 0 else (record.sumTissue / count.toFloat()).roundToInt()
        val avgPressure = if (count == 0) 0 else (record.sumPressure / count.toFloat()).roundToInt()
        val avgAngle = if (count == 0) 0 else (record.sumAngle / count.toFloat()).roundToInt()
        val avgTech = if (count == 0) 0 else ((avgTissue + avgPressure + avgAngle) / 3f).roundToInt()

        val rank = determineRank(
            completedCount = count,
            intermediatePlusCount = record.intermediateCompleted + record.advancedCompleted,
            avgAccuracy = avgAcc,
            avgTechnicalScore = avgTech
        )
        val next = rank.nextRank()
        val maxUnlocked = rank.unlockedKnowledgeLevel

        val (fraction, hint) = if (next == null) {
            1f to "Rango máximo alcanzado: Especialista con acceso total a todos los casos complejos."
        } else {
            val procRatio = (count.toFloat() / next.minProcedures.coerceAtLeast(1)).coerceIn(0f, 1f)
            val techRatio = if (next.minAvgTechnicalScore == 0) 1f
            else (avgTech.toFloat() / next.minAvgTechnicalScore).coerceIn(0f, 1f)
            val interRatio = if (next.minIntermediateCases == 0) 1f
            else ((record.intermediateCompleted + record.advancedCompleted).toFloat() / next.minIntermediateCases).coerceIn(0f, 1f)

            val combined = (procRatio * 0.45f + techRatio * 0.40f + interRatio * 0.15f).coerceIn(0f, 0.99f)
            val detail = buildNextRankHint(
                next = next,
                completedCount = count,
                intermediatePlusCount = record.intermediateCompleted + record.advancedCompleted,
                avgTech = avgTech,
                avgAcc = avgAcc
            )
            combined to detail
        }

        return UserProgressionState(
            record = record,
            currentRank = rank,
            nextRank = next,
            maxUnlockedKnowledgeLevel = maxUnlocked,
            averageAccuracy = avgAcc,
            averageTissueIntegrity = avgTissue,
            averagePressureControl = avgPressure,
            averageAngleControl = avgAngle,
            averageTechnicalScore = avgTech,
            progressToNextRankFraction = fraction,
            nextRankHint = hint
        )
    }

    fun determineRank(
        completedCount: Int,
        intermediatePlusCount: Int,
        avgAccuracy: Int,
        avgTechnicalScore: Int
    ): ClinicalRank {
        var achieved = ClinicalRank.STUDENT
        for (candidate in ClinicalRank.entries) {
            val meetsProcedures = completedCount >= candidate.minProcedures
            val meetsAccuracy = avgAccuracy >= candidate.minAvgTechnicalScore
            val meetsTechnique = avgTechnicalScore >= (candidate.minAvgTechnicalScore - 4).coerceAtLeast(0)
            val meetsIntermediate = intermediatePlusCount >= candidate.minIntermediateCases
            if (meetsProcedures && meetsAccuracy && meetsTechnique && meetsIntermediate) {
                achieved = candidate
            }
        }
        return achieved
    }

    fun calculateXpEarned(result: ProcedureResult, severityLevel: Int): Int {
        val base = 60 + (severityLevel - 1) * 35
        val technicalBonus = ((result.accuracyScore * 0.8f) +
            (result.angleControl * 0.2f) +
            (result.pressureControl * 0.2f)).roundToInt()
        return (base + technicalBonus).coerceAtLeast(40)
    }

    fun recordOutcome(
        current: ProgressionRecord,
        result: ProcedureResult,
        clinicalCase: ClinicalCase
    ): Pair<ProgressionRecord, PromotionEvent?> {
        val prevState = evaluateState(current)
        val xpGain = calculateXpEarned(result, clinicalCase.severityLevel)

        val prevProc = current.procedureStats[result.procedureType] ?: ProcedureTrackStats()
        val updatedProc = prevProc.copy(
            completedCount = prevProc.completedCount + 1,
            bestScore = maxOf(prevProc.bestScore, result.accuracyScore),
            sumScore = prevProc.sumScore + result.accuracyScore
        )
        val updatedStatsMap = current.procedureStats.toMutableMap()
        updatedStatsMap[result.procedureType] = updatedProc

        val isIntermediate = clinicalCase.knowledgeLevel == KnowledgeLevel.INTERMEDIATE
        val isAdvanced = clinicalCase.knowledgeLevel == KnowledgeLevel.ADVANCED
        val isNewCaseId = !clinicalCase.id.startsWith("practice_") && result.caseId !in current.completedCaseIds

        val updatedRecord = current.copy(
            totalXp = current.totalXp + xpGain,
            totalPatientsTreated = current.totalPatientsTreated + 1,
            totalEarningsUsd = current.totalEarningsUsd + result.feeEarnedUsd,
            intermediateCompleted = current.intermediateCompleted + if (isIntermediate) 1 else 0,
            advancedCompleted = current.advancedCompleted + if (isAdvanced) 1 else 0,
            sumAccuracy = current.sumAccuracy + result.accuracyScore,
            sumTissue = current.sumTissue + result.tissueIntegrity,
            sumPressure = current.sumPressure + result.pressureControl,
            sumAngle = current.sumAngle + result.angleControl,
            procedureStats = updatedStatsMap,
            completedCaseIds = if (isNewCaseId) (current.completedCaseIds + result.caseId) else current.completedCaseIds
        )

        val nextState = evaluateState(updatedRecord)
        val promotion = if (nextState.currentRank.tier > prevState.currentRank.tier) {
            val unlocked = if (nextState.maxUnlockedKnowledgeLevel.level > prevState.maxUnlockedKnowledgeLevel.level) {
                nextState.maxUnlockedKnowledgeLevel
            } else {
                null
            }
            PromotionEvent(
                previousRank = prevState.currentRank,
                newRank = nextState.currentRank,
                newlyUnlockedLevel = unlocked
            )
        } else {
            null
        }

        return updatedRecord to promotion
    }

    fun buildUnlockRequirementMessage(targetLevel: KnowledgeLevel, state: UserProgressionState): String {
        val requiredRank = when (targetLevel) {
            KnowledgeLevel.BEGINNER -> ClinicalRank.STUDENT
            KnowledgeLevel.INTERMEDIATE -> ClinicalRank.RESIDENT
            KnowledgeLevel.ADVANCED -> ClinicalRank.SPECIALIST
        }
        val r = state.record
        val interPlus = r.intermediateCompleted + r.advancedCompleted
        val parts = mutableListOf<String>()
        if (r.totalPatientsTreated < requiredRank.minProcedures) {
            parts.add("${r.totalPatientsTreated}/${requiredRank.minProcedures} procedimientos")
        }
        if (state.averageAccuracy < requiredRank.minAvgTechnicalScore ||
            state.averageTechnicalScore < requiredRank.minAvgTechnicalScore - 4
        ) {
            parts.add("precisión técnica ${state.averageTechnicalScore}%/${requiredRank.minAvgTechnicalScore}%")
        }
        if (requiredRank.minIntermediateCases > 0 && interPlus < requiredRank.minIntermediateCases) {
            parts.add("$interPlus/${requiredRank.minIntermediateCases} casos en Nivel Intermedio")
        }
        val missing = if (parts.isEmpty()) "completa un caso más con buena técnica" else parts.joinToString(" · ")
        return "Nivel ${targetLevel.title} bloqueado: requiere rango ${requiredRank.title} ($missing)."
    }

    private fun buildNextRankHint(
        next: ClinicalRank,
        completedCount: Int,
        intermediatePlusCount: Int,
        avgTech: Int,
        avgAcc: Int
    ): String {
        val reqParts = mutableListOf<String>()
        if (completedCount < next.minProcedures) {
            reqParts.add("$completedCount/${next.minProcedures} casos")
        } else {
            reqParts.add("${next.minProcedures}/${next.minProcedures} casos ✓")
        }
        val effectiveTech = minOf(avgTech, avgAcc)
        if (next.minAvgTechnicalScore > 0) {
            reqParts.add("técnica $effectiveTech%/${next.minAvgTechnicalScore}%")
        }
        if (next.minIntermediateCases > 0) {
            reqParts.add("intermedios $intermediatePlusCount/${next.minIntermediateCases}")
        }
        val unlockNote = when (next) {
            ClinicalRank.RESIDENT -> " (Desbloquea Nivel Intermedio)"
            ClinicalRank.SPECIALIST -> " (Desbloquea Nivel Avanzado)"
            else -> ""
        }
        return "Meta ${next.title}$unlockNote: ${reqParts.joinToString(" · ")}"
    }

    fun serializeStats(stats: Map<ProcedureType, ProcedureTrackStats>): String {
        if (stats.isEmpty()) return ""
        return stats.entries.joinToString("|") { (type, s) ->
            "${type.id}:${s.completedCount}:${s.bestScore}:${s.sumScore}"
        }
    }

    fun deserializeStats(raw: String): Map<ProcedureType, ProcedureTrackStats> {
        if (raw.isBlank()) return emptyMap()
        val map = mutableMapOf<ProcedureType, ProcedureTrackStats>()
        raw.split("|").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size == 4) {
                val type = ProcedureType.entries.firstOrNull { it.id == parts[0] }
                val count = parts[1].toIntOrNull()
                val best = parts[2].toIntOrNull()
                val sum = parts[3].toIntOrNull()
                if (type != null && count != null && best != null && sum != null) {
                    map[type] = ProcedureTrackStats(count, best, sum)
                }
            }
        }
        return map
    }
}

object ClinicalHistoryCodec {
    private const val SEP_ENTRY = '\u001C'
    private const val SEP_FIELD = '\u001D'
    private const val SEP_LIST = '\u001E'
    private const val MAX_HISTORY_ENTRIES = 80

    fun createEntry(
        result: ProcedureResult,
        clinicalCase: ClinicalCase,
        timestampMs: Long = System.currentTimeMillis()
    ): ClinicalHistoryEntry {
        return ClinicalHistoryEntry(
            attemptId = result.attemptId,
            timestampMs = timestampMs,
            caseId = result.caseId,
            procedureType = result.procedureType,
            knowledgeLevel = clinicalCase.knowledgeLevel,
            caseTitle = result.caseTitle.ifBlank { clinicalCase.title },
            patientName = result.patientName.ifBlank { clinicalCase.patientName },
            toothNotation = result.toothNotation.ifBlank { clinicalCase.toothNotation },
            diagnosis = result.diagnosis.ifBlank { clinicalCase.diagnosis },
            accuracyScore = result.accuracyScore,
            tissueIntegrity = result.tissueIntegrity,
            pressureControl = result.pressureControl,
            angleControl = result.angleControl,
            sequenceScore = result.sequenceScore,
            stars = result.stars,
            elapsedSeconds = result.elapsedSeconds,
            feeEarnedUsd = result.feeEarnedUsd,
            excessiveForceCount = result.excessiveForceCount,
            angleWarningCount = result.angleWarningCount,
            wrongToolCount = result.wrongToolCount,
            healthyDamageCount = result.healthyDamageCount,
            technicalErrors = result.technicalErrors,
            clinicalFeedback = result.clinicalFeedback
        )
    }

    fun serialize(entries: List<ClinicalHistoryEntry>): String {
        if (entries.isEmpty()) return ""
        return entries.take(MAX_HISTORY_ENTRIES).joinToString(SEP_ENTRY.toString()) { e ->
            listOf(
                e.attemptId.toString(),
                e.timestampMs.toString(),
                escape(e.caseId),
                e.procedureType.id,
                e.knowledgeLevel.level.toString(),
                escape(e.caseTitle),
                escape(e.patientName),
                escape(e.toothNotation),
                escape(e.diagnosis),
                e.accuracyScore.toString(),
                e.tissueIntegrity.toString(),
                e.pressureControl.toString(),
                e.angleControl.toString(),
                e.sequenceScore.toString(),
                e.stars.toString(),
                e.elapsedSeconds.toString(),
                e.feeEarnedUsd.toString(),
                e.excessiveForceCount.toString(),
                e.angleWarningCount.toString(),
                e.wrongToolCount.toString(),
                e.healthyDamageCount.toString(),
                e.technicalErrors.joinToString(SEP_LIST.toString()) { escape(it) },
                e.clinicalFeedback.joinToString(SEP_LIST.toString()) { escape(it) }
            ).joinToString(SEP_FIELD.toString())
        }
    }

    fun deserialize(raw: String): List<ClinicalHistoryEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.split(SEP_ENTRY).mapNotNull { row ->
            if (row.isBlank()) return@mapNotNull null
            val f = row.split(SEP_FIELD)
            if (f.size < 23) return@mapNotNull null
            val procType = ProcedureType.entries.firstOrNull { it.id == f[3] } ?: return@mapNotNull null
            val attemptId = f[0].toLongOrNull() ?: return@mapNotNull null
            val timestampMs = f[1].toLongOrNull() ?: 0L
            val level = KnowledgeLevel.fromLevel(f[4].toIntOrNull() ?: 1)
            val errors = if (f[21].isEmpty()) emptyList() else f[21].split(SEP_LIST).filter { it.isNotEmpty() }.map { unescape(it) }
            val feedback = if (f[22].isEmpty()) emptyList() else f[22].split(SEP_LIST).filter { it.isNotEmpty() }.map { unescape(it) }

            ClinicalHistoryEntry(
                attemptId = attemptId,
                timestampMs = timestampMs,
                caseId = unescape(f[2]),
                procedureType = procType,
                knowledgeLevel = level,
                caseTitle = unescape(f[5]),
                patientName = unescape(f[6]),
                toothNotation = unescape(f[7]),
                diagnosis = unescape(f[8]),
                accuracyScore = f[9].toIntOrNull() ?: 0,
                tissueIntegrity = f[10].toIntOrNull() ?: 0,
                pressureControl = f[11].toIntOrNull() ?: 0,
                angleControl = f[12].toIntOrNull() ?: 0,
                sequenceScore = f[13].toIntOrNull() ?: 0,
                stars = f[14].toIntOrNull() ?: 1,
                elapsedSeconds = f[15].toIntOrNull() ?: 0,
                feeEarnedUsd = f[16].toIntOrNull() ?: 0,
                excessiveForceCount = f[17].toIntOrNull() ?: 0,
                angleWarningCount = f[18].toIntOrNull() ?: 0,
                wrongToolCount = f[19].toIntOrNull() ?: 0,
                healthyDamageCount = f[20].toIntOrNull() ?: 0,
                technicalErrors = errors,
                clinicalFeedback = feedback
            )
        }.take(MAX_HISTORY_ENTRIES)
    }

    private fun escape(text: String): String {
        return text
            .replace("%", "%25")
            .replace("\u001C", "%1C")
            .replace("\u001D", "%1D")
            .replace("\u001E", "%1E")
    }

    private fun unescape(text: String): String {
        return text
            .replace("%1E", "\u001E")
            .replace("%1D", "\u001D")
            .replace("%1C", "\u001C")
            .replace("%25", "%")
    }
}
