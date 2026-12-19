package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiFixRule
import com.example.ai.DentalInstructorAiRepository
import com.example.ai.PlaceholderDentalInstructorAiRepository
import com.example.data.ClinicShiftState
import com.example.data.ClinicalCase
import com.example.data.ClinicalCaseGenerator
import com.example.data.ClinicalHistoryCodec
import com.example.data.ClinicalHistoryEntry
import com.example.data.KnowledgeLevel
import com.example.data.PreferencesRepository
import com.example.data.ProcedureResult
import com.example.data.ProcedureType
import com.example.data.ProgressionEvaluator
import com.example.data.ProgressionRecord
import com.example.data.PromotionEvent
import com.example.data.QualityPreset
import com.example.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClinicViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val aiRepository: DentalInstructorAiRepository = PlaceholderDentalInstructorAiRepository()

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPreferences()
    )

    private val levelDayScheduleCache = mutableMapOf<Pair<KnowledgeLevel, Int>, List<ClinicalCase>>(
        (KnowledgeLevel.BEGINNER to 1) to ClinicalCaseGenerator.generateScheduleForLevel(KnowledgeLevel.BEGINNER, 1)
    )
    private val levelDayCompletionsCache = mutableMapOf<Pair<KnowledgeLevel, Int>, Map<String, ProcedureResult>>()
    private val maxUnlockedDayByLevel = mutableMapOf(
        KnowledgeLevel.BEGINNER to 1,
        KnowledgeLevel.INTERMEDIATE to 1,
        KnowledgeLevel.ADVANCED to 1
    )
    private val practiceCasesCache = mutableMapOf<String, ClinicalCase>()
    private val seenPatientTypeKeys = mutableSetOf<String>()
    private val recordedAttemptIds = mutableSetOf<Long>()
    private var progressionRecord = ProgressionRecord()

    private val _shiftState = MutableStateFlow(
        ClinicShiftState(
            currentKnowledgeLevel = KnowledgeLevel.BEGINNER,
            currentDay = 1,
            maxUnlockedDay = 1,
            dayCases = levelDayScheduleCache.getValue(KnowledgeLevel.BEGINNER to 1),
            progression = ProgressionEvaluator.evaluateState(progressionRecord)
        )
    )
    val shiftState: StateFlow<ClinicShiftState> = _shiftState.asStateFlow()

    private val _aiLevelNotice = MutableStateFlow<String?>(null)
    val aiLevelNotice: StateFlow<String?> = _aiLevelNotice.asStateFlow()

    private val _isGeneratingLevel = MutableStateFlow(false)
    val isGeneratingLevel: StateFlow<Boolean> = _isGeneratingLevel.asStateFlow()

    private val _lockFeedbackMessage = MutableStateFlow<String?>(null)
    val lockFeedbackMessage: StateFlow<String?> = _lockFeedbackMessage.asStateFlow()

    private val _latestPromotion = MutableStateFlow<PromotionEvent?>(null)
    val latestPromotion: StateFlow<PromotionEvent?> = _latestPromotion.asStateFlow()

    init {
        viewModelScope.launch {
            val savedPrefs = prefsRepo.preferencesFlow.first()
            val savedProg = prefsRepo.progressionFlow.first()
            val savedHistory = prefsRepo.clinicalHistoryFlow.first()
            progressionRecord = savedProg
            val progState = ProgressionEvaluator.evaluateState(savedProg)

            val savedLevel = KnowledgeLevel.fromLevel(savedPrefs.selectedKnowledgeLevel)
            val safeLevel = if (progState.isKnowledgeLevelUnlocked(savedLevel)) {
                savedLevel
            } else {
                progState.maxUnlockedKnowledgeLevel
            }

            _shiftState.update {
                it.copy(
                    totalEarningsUsd = savedProg.totalEarningsUsd,
                    totalPatientsTreated = savedProg.totalPatientsTreated,
                    progression = progState,
                    clinicalHistory = savedHistory
                )
            }
            if (safeLevel != _shiftState.value.currentKnowledgeLevel) {
                switchToKnowledgeLevelAndDay(safeLevel, 1)
            }
        }
    }

    fun findCaseById(caseId: String): ClinicalCase? {
        return practiceCasesCache[caseId]
            ?: _shiftState.value.dayCases.firstOrNull { it.id == caseId }
            ?: levelDayScheduleCache.values.flatten().firstOrNull { it.id == caseId }
    }

    fun checkLevelUnlockedOrNotify(level: KnowledgeLevel): Boolean {
        val prog = _shiftState.value.progression
        if (prog.isKnowledgeLevelUnlocked(level)) {
            _lockFeedbackMessage.value = null
            return true
        }
        _lockFeedbackMessage.value = ProgressionEvaluator.buildUnlockRequirementMessage(level, prog)
        return false
    }

    fun selectKnowledgeLevel(level: KnowledgeLevel) {
        if (!checkLevelUnlockedOrNotify(level)) return
        viewModelScope.launch { prefsRepo.setSelectedKnowledgeLevel(level.level) }
        switchToKnowledgeLevelAndDay(level, 1)
    }

    fun launchPracticeCase(
        type: ProcedureType,
        level: KnowledgeLevel = _shiftState.value.currentKnowledgeLevel
    ): ClinicalCase? {
        if (!checkLevelUnlockedOrNotify(level)) return null
        val practice = ClinicalCaseGenerator.generatePracticeCase(type, level.level)
        practiceCasesCache[practice.id] = practice
        return practice
    }

    fun recordCaseResult(result: ProcedureResult) {
        if (!recordedAttemptIds.add(result.attemptId)) return

        val matchedCase = findCaseById(result.caseId)
            ?: ClinicalCaseGenerator.generatePracticeCase(
                result.procedureType,
                _shiftState.value.currentKnowledgeLevel.level
            )

        val (updatedRecord, promotion) = ProgressionEvaluator.recordOutcome(
            current = progressionRecord,
            result = result,
            clinicalCase = matchedCase
        )
        progressionRecord = updatedRecord
        val newProgState = ProgressionEvaluator.evaluateState(updatedRecord)
        if (promotion != null) {
            _latestPromotion.value = promotion
        }

        val newHistoryEntry = ClinicalHistoryCodec.createEntry(result, matchedCase)
        val updatedHistory = (listOf(newHistoryEntry) + _shiftState.value.clinicalHistory).take(80)

        viewModelScope.launch {
            prefsRepo.saveProgressionRecord(updatedRecord)
            prefsRepo.saveClinicalHistory(updatedHistory)
        }

        if (practiceCasesCache.containsKey(result.caseId)) {
            _shiftState.update { current ->
                current.copy(
                    totalEarningsUsd = updatedRecord.totalEarningsUsd,
                    totalPatientsTreated = updatedRecord.totalPatientsTreated,
                    allHistoryScores = current.allHistoryScores + result.accuracyScore,
                    progression = newProgState,
                    clinicalHistory = updatedHistory
                )
            }
            return
        }

        _shiftState.update { current ->
            val key = current.currentKnowledgeLevel to current.currentDay
            val previousBest = current.completedByCaseId[result.caseId]

            val updatedMap = current.completedByCaseId.toMutableMap()
            if (previousBest == null || result.accuracyScore >= previousBest.accuracyScore) {
                updatedMap[result.caseId] = result
            }
            levelDayCompletionsCache[key] = updatedMap

            val allDone = current.dayCases.isNotEmpty() && updatedMap.size >= current.dayCases.size
            val curMax = maxUnlockedDayByLevel[current.currentKnowledgeLevel] ?: 1
            val nextUnlocked = if (allDone && current.currentDay >= curMax) {
                current.currentDay + 1
            } else {
                curMax
            }
            maxUnlockedDayByLevel[current.currentKnowledgeLevel] = nextUnlocked

            current.copy(
                maxUnlockedDay = nextUnlocked,
                totalEarningsUsd = updatedRecord.totalEarningsUsd,
                totalPatientsTreated = updatedRecord.totalPatientsTreated,
                completedByCaseId = updatedMap,
                allHistoryScores = current.allHistoryScores + result.accuracyScore,
                progression = newProgState,
                clinicalHistory = updatedHistory
            )
        }
    }

    fun recordAndGetNextCase(result: ProcedureResult, completedCase: ClinicalCase): ClinicalCase {
        recordCaseResult(result)
        val newlyUnlocked = _latestPromotion.value?.newlyUnlockedLevel
        _latestPromotion.value = null

        if (practiceCasesCache.containsKey(completedCase.id)) {
            val allTypes = ProcedureType.entries
            val nextIdx = (allTypes.indexOf(completedCase.procedureType) + 1) % allTypes.size
            val targetLevel = newlyUnlocked ?: completedCase.knowledgeLevel
            return launchPracticeCase(allTypes[nextIdx], targetLevel)
                ?: ClinicalCaseGenerator.generatePracticeCase(allTypes[nextIdx], 1).also {
                    practiceCasesCache[it.id] = it
                }
        }

        if (newlyUnlocked != null && newlyUnlocked.level > _shiftState.value.currentKnowledgeLevel.level) {
            selectKnowledgeLevel(newlyUnlocked)
            return _shiftState.value.dayCases.first()
        }

        val stateAfter = _shiftState.value
        val nextPending = stateAfter.dayCases.firstOrNull {
            it.id != completedCase.id && !stateAfter.completedByCaseId.containsKey(it.id)
        }
        if (nextPending != null) {
            return nextPending
        }
        advanceToNextDay()
        return _shiftState.value.dayCases.first()
    }

    fun advanceToNextDay() {
        val current = _shiftState.value
        switchToKnowledgeLevelAndDay(current.currentKnowledgeLevel, current.currentDay + 1)
    }

    fun switchToDay(dayNumber: Int) {
        switchToKnowledgeLevelAndDay(_shiftState.value.currentKnowledgeLevel, dayNumber)
    }

    fun generateAiDynamicDay() {
        val current = _shiftState.value
        val level = current.currentKnowledgeLevel
        val nextDay = (maxUnlockedDayByLevel[level] ?: current.currentDay) + 1
        current.dayCases.forEach { seenPatientTypeKeys.add("${it.patientName}:${it.procedureType.id}") }

        viewModelScope.launch {
            _isGeneratingLevel.value = true
            try {
                val batch = aiRepository.generateLevelCases(
                    knowledgeLevel = level,
                    dayNumber = nextDay,
                    avoidPatientTypeKeys = seenPatientTypeKeys
                )
                val key = level to nextDay
                levelDayScheduleCache[key] = batch.cases
                maxUnlockedDayByLevel[level] = maxOf(maxUnlockedDayByLevel[level] ?: 1, nextDay)
                _aiLevelNotice.value = batch.noticeBanner
                switchToKnowledgeLevelAndDay(level, nextDay)
            } finally {
                _isGeneratingLevel.value = false
            }
        }
    }

    fun dismissAiNotice() {
        _aiLevelNotice.value = null
    }

    fun dismissLockFeedback() {
        _lockFeedbackMessage.value = null
    }

    fun dismissPromotion() {
        _latestPromotion.value = null
    }

    private fun switchToKnowledgeLevelAndDay(level: KnowledgeLevel, dayNumber: Int) {
        val key = level to dayNumber
        val cases = levelDayScheduleCache.getOrPut(key) {
            ClinicalCaseGenerator.generateScheduleForLevel(
                level = level,
                dayNumber = dayNumber,
                avoidKeys = seenPatientTypeKeys,
                seedSalt = (dayNumber * 97L)
            )
        }
        val completions = levelDayCompletionsCache[key] ?: emptyMap()
        val maxDay = maxOf(maxUnlockedDayByLevel[level] ?: 1, dayNumber)
        maxUnlockedDayByLevel[level] = maxDay
        _shiftState.update { current ->
            current.copy(
                currentKnowledgeLevel = level,
                currentDay = dayNumber,
                maxUnlockedDay = maxDay,
                dayCases = cases,
                completedByCaseId = completions
            )
        }
    }

    fun addEmergencyCase() {
        _shiftState.update { current ->
            val extra = ClinicalCaseGenerator.generateEmergencyCase(
                dayNumber = current.currentDay,
                existingCount = current.dayCases.size,
                level = current.currentKnowledgeLevel
            )
            val updatedCases = current.dayCases + extra
            levelDayScheduleCache[current.currentKnowledgeLevel to current.currentDay] = updatedCases
            current.copy(dayCases = updatedCases)
        }
    }

    fun setGuidedMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setGuidedMode(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    }

    fun setShowFullMouth(showFullMouth: Boolean) {
        viewModelScope.launch { prefsRepo.setShowFullMouth(showFullMouth) }
    }

    fun learnAiFixRule(rule: AiFixRule) {
        viewModelScope.launch { prefsRepo.addLearnedAiFix(rule) }
    }

    fun clearLearnedAiFixes() {
        viewModelScope.launch { prefsRepo.clearLearnedAiFixes() }
    }

    fun applyQualityPreset(preset: QualityPreset) {
        val next = preferences.value.withQualityPreset(preset)
        viewModelScope.launch { prefsRepo.savePreferences(next) }
    }

    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        val next = transform(preferences.value)
        viewModelScope.launch { prefsRepo.savePreferences(next) }
    }

    fun resetPreferencesToDefaults() {
        val preservedFixes = preferences.value.learnedAiFixes
        val preservedLevel = preferences.value.selectedKnowledgeLevel
        val reset = UserPreferences(
            selectedKnowledgeLevel = preservedLevel,
            learnedAiFixes = preservedFixes
        )
        viewModelScope.launch { prefsRepo.savePreferences(reset) }
    }
}
