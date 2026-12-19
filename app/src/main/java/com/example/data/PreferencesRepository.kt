package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ai.AiFixRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "odontosim_prefs")

enum class QualityPreset(val label: String, val subtitle: String) {
    LOW("Gama Baja", "Máxima fluidez en equipos básicos (55% res · 30 FPS)"),
    MEDIUM("Gama Media", "Equilibrio fluido y detalle clínico (78% res · 45 FPS)"),
    HIGH("Gama Alta", "Máxima nitidez y realismo (100% res · 60 FPS)"),
    CUSTOM("Personalizado", "Ajuste manual por característica")
}

data class UserPreferences(
    val guidedMode: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val showFullMouth: Boolean = false,
    val selectedKnowledgeLevel: Int = 1,
    val learnedAiFixes: Set<AiFixRule> = emptySet(),

    // Graphics & Performance
    val qualityPreset: QualityPreset = QualityPreset.MEDIUM,
    val renderScale: Float = 0.85f,          // 0.55f, 0.78f, 1.0f
    val targetFps: Int = 60,                 // 30, 45, 60
    val shaderQuality: Int = 1,              // 0 = Básico, 1 = Estándar, 2 = Ultra
    val particleQuality: Int = 2,            // 0 = Off, 1 = Reducidas, 2 = Completas
    val mouthDetailLevel: Int = 1,           // 0 = Solo dientes, 1 = Arcadas+Lengua, 2 = Boca y Rostro
    val show3dGuideBeacon: Boolean = true,
    val uiAnimationsEnabled: Boolean = true,

    // Camera, Touch Fluidity & Procedure Assistance
    val cameraSensitivity: Float = 1.15f,    // 0.6f .. 2.0f
    val touchAssistEasy: Boolean = true,
    val toolSpeedMultiplier: Float = 1.15f,  // 0.7f .. 1.8f
    val autoFocusToothOnStep: Boolean = false,

    // Retractable HUD & Clean Operating Viewport
    val autoRetractHudOnTouch: Boolean = false,
    val startInCleanMode: Boolean = false,
    val hudShowHeaderBar: Boolean = true,
    val hudShowStepGuide: Boolean = true,
    val hudShowTelemetry: Boolean = true,
    val hudShowCameraBars: Boolean = true,
    val hudShowZoomControls: Boolean = true,
    val hudShowRightDock: Boolean = true,
    val hudShowFeedbackBanner: Boolean = true,
    val hudShowTiltSlider: Boolean = true,
    val hudShowToolTray: Boolean = true
) {
    fun withQualityPreset(preset: QualityPreset): UserPreferences {
        return when (preset) {
            QualityPreset.LOW -> copy(
                qualityPreset = QualityPreset.LOW,
                renderScale = 0.55f,
                targetFps = 30,
                shaderQuality = 0,
                particleQuality = 1,
                mouthDetailLevel = if (showFullMouth) 1 else 0,
                uiAnimationsEnabled = false,
                touchAssistEasy = true
            )
            QualityPreset.MEDIUM -> copy(
                qualityPreset = QualityPreset.MEDIUM,
                renderScale = 0.78f,
                targetFps = 45,
                shaderQuality = 1,
                particleQuality = 1,
                mouthDetailLevel = if (showFullMouth) 2 else 1,
                uiAnimationsEnabled = true
            )
            QualityPreset.HIGH -> copy(
                qualityPreset = QualityPreset.HIGH,
                renderScale = 1.0f,
                targetFps = 60,
                shaderQuality = 2,
                particleQuality = 2,
                mouthDetailLevel = 2,
                showFullMouth = true,
                uiAnimationsEnabled = true
            )
            QualityPreset.CUSTOM -> copy(qualityPreset = QualityPreset.CUSTOM)
        }
    }
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val GUIDED_MODE = booleanPreferencesKey("guided_mode")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SHOW_FULL_MOUTH = booleanPreferencesKey("show_full_mouth")
        val KNOWLEDGE_LEVEL = intPreferencesKey("knowledge_level")
        val AI_LEARNED_FIXES = stringPreferencesKey("ai_learned_fixes")

        val QUALITY_PRESET = stringPreferencesKey("quality_preset")
        val RENDER_SCALE = floatPreferencesKey("render_scale")
        val TARGET_FPS = intPreferencesKey("target_fps")
        val SHADER_QUALITY = intPreferencesKey("shader_quality")
        val PARTICLE_QUALITY = intPreferencesKey("particle_quality")
        val MOUTH_DETAIL_LEVEL = intPreferencesKey("mouth_detail_level")
        val SHOW_3D_BEACON = booleanPreferencesKey("show_3d_beacon")
        val UI_ANIMATIONS_ENABLED = booleanPreferencesKey("ui_animations_enabled")

        val CAMERA_SENSITIVITY = floatPreferencesKey("camera_sensitivity")
        val TOUCH_ASSIST_EASY = booleanPreferencesKey("touch_assist_easy")
        val TOOL_SPEED_MULTIPLIER = floatPreferencesKey("tool_speed_multiplier")
        val AUTO_FOCUS_TOOTH_ON_STEP = booleanPreferencesKey("auto_focus_tooth_on_step")

        val AUTO_RETRACT_HUD_ON_TOUCH = booleanPreferencesKey("auto_retract_hud_on_touch")
        val START_IN_CLEAN_MODE = booleanPreferencesKey("start_in_clean_mode")
        val HUD_SHOW_HEADER_BAR = booleanPreferencesKey("hud_show_header_bar")
        val HUD_SHOW_STEP_GUIDE = booleanPreferencesKey("hud_show_step_guide")
        val HUD_SHOW_TELEMETRY = booleanPreferencesKey("hud_show_telemetry")
        val HUD_SHOW_CAMERA_BARS = booleanPreferencesKey("hud_show_camera_bars")
        val HUD_SHOW_ZOOM_CONTROLS = booleanPreferencesKey("hud_show_zoom_controls")
        val HUD_SHOW_RIGHT_DOCK = booleanPreferencesKey("hud_show_right_dock")
        val HUD_SHOW_FEEDBACK_BANNER = booleanPreferencesKey("hud_show_feedback_banner")
        val HUD_SHOW_TILT_SLIDER = booleanPreferencesKey("hud_show_tilt_slider")
        val HUD_SHOW_TOOL_TRAY = booleanPreferencesKey("hud_show_tool_tray")

        val PROG_XP = intPreferencesKey("prog_xp")
        val PROG_PATIENTS = intPreferencesKey("prog_patients")
        val PROG_EARNINGS = intPreferencesKey("prog_earnings")
        val PROG_INTERMEDIATE = intPreferencesKey("prog_intermediate")
        val PROG_ADVANCED = intPreferencesKey("prog_advanced")
        val PROG_SUM_ACCURACY = intPreferencesKey("prog_sum_accuracy")
        val PROG_SUM_TISSUE = intPreferencesKey("prog_sum_tissue")
        val PROG_SUM_PRESSURE = intPreferencesKey("prog_sum_pressure")
        val PROG_SUM_ANGLE = intPreferencesKey("prog_sum_angle")
        val PROG_PROC_STATS = stringPreferencesKey("prog_proc_stats")
        val PROG_COMPLETED_IDS = stringPreferencesKey("prog_completed_ids")
        val PROG_CLINICAL_HISTORY = stringPreferencesKey("prog_clinical_history")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val presetName = prefs[Keys.QUALITY_PRESET]
        val preset = QualityPreset.entries.firstOrNull { it.name == presetName } ?: QualityPreset.MEDIUM
        val showFull = prefs[Keys.SHOW_FULL_MOUTH] ?: false
        UserPreferences(
            guidedMode = prefs[Keys.GUIDED_MODE] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            showFullMouth = showFull,
            selectedKnowledgeLevel = (prefs[Keys.KNOWLEDGE_LEVEL] ?: 1).coerceIn(1, 3),
            learnedAiFixes = AiFixRule.deserialize(prefs[Keys.AI_LEARNED_FIXES].orEmpty()),
            qualityPreset = preset,
            renderScale = (prefs[Keys.RENDER_SCALE] ?: 0.85f).coerceIn(0.50f, 1.0f),
            targetFps = (prefs[Keys.TARGET_FPS] ?: 60).coerceIn(24, 60),
            shaderQuality = (prefs[Keys.SHADER_QUALITY] ?: 1).coerceIn(0, 2),
            particleQuality = (prefs[Keys.PARTICLE_QUALITY] ?: 2).coerceIn(0, 2),
            mouthDetailLevel = (prefs[Keys.MOUTH_DETAIL_LEVEL] ?: if (showFull) 2 else 1).coerceIn(0, 2),
            show3dGuideBeacon = prefs[Keys.SHOW_3D_BEACON] ?: true,
            uiAnimationsEnabled = prefs[Keys.UI_ANIMATIONS_ENABLED] ?: true,
            cameraSensitivity = (prefs[Keys.CAMERA_SENSITIVITY] ?: 1.15f).coerceIn(0.6f, 2.0f),
            touchAssistEasy = prefs[Keys.TOUCH_ASSIST_EASY] ?: true,
            toolSpeedMultiplier = (prefs[Keys.TOOL_SPEED_MULTIPLIER] ?: 1.15f).coerceIn(0.7f, 1.8f),
            autoFocusToothOnStep = prefs[Keys.AUTO_FOCUS_TOOTH_ON_STEP] ?: false,
            autoRetractHudOnTouch = prefs[Keys.AUTO_RETRACT_HUD_ON_TOUCH] ?: false,
            startInCleanMode = prefs[Keys.START_IN_CLEAN_MODE] ?: false,
            hudShowHeaderBar = prefs[Keys.HUD_SHOW_HEADER_BAR] ?: true,
            hudShowStepGuide = prefs[Keys.HUD_SHOW_STEP_GUIDE] ?: true,
            hudShowTelemetry = prefs[Keys.HUD_SHOW_TELEMETRY] ?: true,
            hudShowCameraBars = prefs[Keys.HUD_SHOW_CAMERA_BARS] ?: true,
            hudShowZoomControls = prefs[Keys.HUD_SHOW_ZOOM_CONTROLS] ?: true,
            hudShowRightDock = prefs[Keys.HUD_SHOW_RIGHT_DOCK] ?: true,
            hudShowFeedbackBanner = prefs[Keys.HUD_SHOW_FEEDBACK_BANNER] ?: true,
            hudShowTiltSlider = prefs[Keys.HUD_SHOW_TILT_SLIDER] ?: true,
            hudShowToolTray = prefs[Keys.HUD_SHOW_TOOL_TRAY] ?: true
        )
    }

    val progressionFlow: Flow<ProgressionRecord> = context.dataStore.data.map { prefs ->
        val rawIds = prefs[Keys.PROG_COMPLETED_IDS].orEmpty()
        val idsSet = if (rawIds.isBlank()) emptySet()
        else rawIds.split(",").filter { it.isNotBlank() }.toSet()

        ProgressionRecord(
            totalXp = prefs[Keys.PROG_XP] ?: 0,
            totalPatientsTreated = prefs[Keys.PROG_PATIENTS] ?: 0,
            totalEarningsUsd = prefs[Keys.PROG_EARNINGS] ?: 0,
            intermediateCompleted = prefs[Keys.PROG_INTERMEDIATE] ?: 0,
            advancedCompleted = prefs[Keys.PROG_ADVANCED] ?: 0,
            sumAccuracy = prefs[Keys.PROG_SUM_ACCURACY] ?: 0,
            sumTissue = prefs[Keys.PROG_SUM_TISSUE] ?: 0,
            sumPressure = prefs[Keys.PROG_SUM_PRESSURE] ?: 0,
            sumAngle = prefs[Keys.PROG_SUM_ANGLE] ?: 0,
            procedureStats = ProgressionEvaluator.deserializeStats(prefs[Keys.PROG_PROC_STATS].orEmpty()),
            completedCaseIds = idsSet
        )
    }

    val clinicalHistoryFlow: Flow<List<ClinicalHistoryEntry>> = context.dataStore.data.map { prefs ->
        ClinicalHistoryCodec.deserialize(prefs[Keys.PROG_CLINICAL_HISTORY].orEmpty())
    }

    suspend fun savePreferences(updated: UserPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GUIDED_MODE] = updated.guidedMode
            prefs[Keys.HAPTICS_ENABLED] = updated.hapticsEnabled
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.SHOW_FULL_MOUTH] = updated.showFullMouth
            prefs[Keys.KNOWLEDGE_LEVEL] = updated.selectedKnowledgeLevel.coerceIn(1, 3)

            prefs[Keys.QUALITY_PRESET] = updated.qualityPreset.name
            prefs[Keys.RENDER_SCALE] = updated.renderScale.coerceIn(0.50f, 1.0f)
            prefs[Keys.TARGET_FPS] = updated.targetFps.coerceIn(24, 60)
            prefs[Keys.SHADER_QUALITY] = updated.shaderQuality.coerceIn(0, 2)
            prefs[Keys.PARTICLE_QUALITY] = updated.particleQuality.coerceIn(0, 2)
            prefs[Keys.MOUTH_DETAIL_LEVEL] = updated.mouthDetailLevel.coerceIn(0, 2)
            prefs[Keys.SHOW_3D_BEACON] = updated.show3dGuideBeacon
            prefs[Keys.UI_ANIMATIONS_ENABLED] = updated.uiAnimationsEnabled

            prefs[Keys.CAMERA_SENSITIVITY] = updated.cameraSensitivity.coerceIn(0.6f, 2.0f)
            prefs[Keys.TOUCH_ASSIST_EASY] = updated.touchAssistEasy
            prefs[Keys.TOOL_SPEED_MULTIPLIER] = updated.toolSpeedMultiplier.coerceIn(0.7f, 1.8f)
            prefs[Keys.AUTO_FOCUS_TOOTH_ON_STEP] = updated.autoFocusToothOnStep

            prefs[Keys.AUTO_RETRACT_HUD_ON_TOUCH] = updated.autoRetractHudOnTouch
            prefs[Keys.START_IN_CLEAN_MODE] = updated.startInCleanMode
            prefs[Keys.HUD_SHOW_HEADER_BAR] = updated.hudShowHeaderBar
            prefs[Keys.HUD_SHOW_STEP_GUIDE] = updated.hudShowStepGuide
            prefs[Keys.HUD_SHOW_TELEMETRY] = updated.hudShowTelemetry
            prefs[Keys.HUD_SHOW_CAMERA_BARS] = updated.hudShowCameraBars
            prefs[Keys.HUD_SHOW_ZOOM_CONTROLS] = updated.hudShowZoomControls
            prefs[Keys.HUD_SHOW_RIGHT_DOCK] = updated.hudShowRightDock
            prefs[Keys.HUD_SHOW_FEEDBACK_BANNER] = updated.hudShowFeedbackBanner
            prefs[Keys.HUD_SHOW_TILT_SLIDER] = updated.hudShowTiltSlider
            prefs[Keys.HUD_SHOW_TOOL_TRAY] = updated.hudShowToolTray
        }
    }

    suspend fun setGuidedMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GUIDED_MODE] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setShowFullMouth(showFullMouth: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOW_FULL_MOUTH] = showFullMouth
            if (showFullMouth && (prefs[Keys.MOUTH_DETAIL_LEVEL] ?: 0) == 0) {
                prefs[Keys.MOUTH_DETAIL_LEVEL] = 2
            }
        }
    }

    suspend fun setSelectedKnowledgeLevel(level: Int) {
        context.dataStore.edit { it[Keys.KNOWLEDGE_LEVEL] = level.coerceIn(1, 3) }
    }

    suspend fun addLearnedAiFix(rule: AiFixRule) {
        context.dataStore.edit { prefs ->
            val current = AiFixRule.deserialize(prefs[Keys.AI_LEARNED_FIXES].orEmpty())
            prefs[Keys.AI_LEARNED_FIXES] = AiFixRule.serialize(current + rule)
        }
    }

    suspend fun clearLearnedAiFixes() {
        context.dataStore.edit { prefs ->
            prefs[Keys.AI_LEARNED_FIXES] = ""
        }
    }

    suspend fun saveProgressionRecord(record: ProgressionRecord) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROG_XP] = record.totalXp
            prefs[Keys.PROG_PATIENTS] = record.totalPatientsTreated
            prefs[Keys.PROG_EARNINGS] = record.totalEarningsUsd
            prefs[Keys.PROG_INTERMEDIATE] = record.intermediateCompleted
            prefs[Keys.PROG_ADVANCED] = record.advancedCompleted
            prefs[Keys.PROG_SUM_ACCURACY] = record.sumAccuracy
            prefs[Keys.PROG_SUM_TISSUE] = record.sumTissue
            prefs[Keys.PROG_SUM_PRESSURE] = record.sumPressure
            prefs[Keys.PROG_SUM_ANGLE] = record.sumAngle
            prefs[Keys.PROG_PROC_STATS] = ProgressionEvaluator.serializeStats(record.procedureStats)
            prefs[Keys.PROG_COMPLETED_IDS] = record.completedCaseIds.toList().takeLast(120).joinToString(",")
        }
    }

    suspend fun saveClinicalHistory(entries: List<ClinicalHistoryEntry>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROG_CLINICAL_HISTORY] = ClinicalHistoryCodec.serialize(entries)
        }
    }
}
