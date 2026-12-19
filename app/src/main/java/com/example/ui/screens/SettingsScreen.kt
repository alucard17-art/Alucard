package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.QualityPreset
import com.example.data.UserPreferences
import com.example.ui.theme.OrDeepBg
import com.example.ui.theme.OrMintGlow
import com.example.ui.theme.OrSuccessGreen
import com.example.ui.theme.OrSurface
import com.example.ui.theme.OrSurfaceElevated
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onApplyPreset: (QualityPreset) -> Unit,
    onUpdatePreferences: ((UserPreferences) -> UserPreferences) -> Unit,
    onResetDefaults: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onCloseOverlay: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrDeepBg)
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = OrMintGlow.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.border(1.dp, OrMintGlow.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                tint = OrMintGlow,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Configuración del Simulador",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Ajusta fluidez, calidad 3D, sensibilidad y paneles en pantalla",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF9EB6C2)
                            )
                        }
                    }

                    if (onCloseOverlay != null) {
                        IconButton(
                            onClick = onCloseOverlay,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_settings_overlay_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cerrar configuración",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // 1. Device Performance Profiles (Low / Medium / High / Custom)
            item {
                SettingsSectionCard(
                    title = "Rendimiento por Gama de Celular",
                    subtitle = "Elige el perfil ideal para que todo se mueva sin trabas",
                    icon = Icons.Filled.Speed
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(QualityPreset.LOW, QualityPreset.MEDIUM, QualityPreset.HIGH).forEach { preset ->
                            val isSelected = preferences.qualityPreset == preset
                            Surface(
                                color = if (isSelected) Color(0xFF103C47) else OrSurfaceElevated,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) OrMintGlow else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onApplyPreset(preset) }
                                    .testTag("preset_${preset.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) OrMintGlow else Color.White
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFCDE5EE)
                                        )
                                    }
                                    if (isSelected) {
                                        Surface(
                                            color = OrMintGlow,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "Activo",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = OrDeepBg,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (preferences.qualityPreset == QualityPreset.CUSTOM) {
                            Surface(
                                color = Color(0xFF1A2D38),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, OrSuccessGreen.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            ) {
                                Text(
                                    text = "Modo Personalizado activo: ajustaste opciones individuales abajo.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFA7F3D0),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Granular Per-Feature 3D Quality Controls
            item {
                SettingsSectionCard(
                    title = "Calidad Individual de Gráficos 3D",
                    subtitle = "Activa o regula cada recurso visual por separado",
                    icon = Icons.Filled.Tune
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsSegmentedRow(
                            title = "Resolución 3D",
                            options = listOf(
                                "55% Baja" to 0.55f,
                                "78% Media" to 0.78f,
                                "100% Alta" to 1.0f
                            ),
                            selectedPredicate = { target -> kotlin.math.abs(preferences.renderScale - target) < 0.08f },
                            onSelect = { scale ->
                                onUpdatePreferences {
                                    it.copy(qualityPreset = QualityPreset.CUSTOM, renderScale = scale)
                                }
                            },
                            tagPrefix = "res"
                        )

                        SettingsSegmentedRow(
                            title = "Velocidad de Cuadros (FPS)",
                            options = listOf(
                                "30 FPS" to 30,
                                "45 FPS" to 45,
                                "60 FPS" to 60
                            ),
                            selectedPredicate = { fps -> preferences.targetFps == fps },
                            onSelect = { fps ->
                                onUpdatePreferences {
                                    it.copy(qualityPreset = QualityPreset.CUSTOM, targetFps = fps)
                                }
                            },
                            tagPrefix = "fps"
                        )

                        SettingsSegmentedRow(
                            title = "Iluminación, Esmalte y Sombras",
                            options = listOf(
                                "Básico" to 0,
                                "Estándar" to 1,
                                "Ultra" to 2
                            ),
                            selectedPredicate = { q -> preferences.shaderQuality == q },
                            onSelect = { q ->
                                onUpdatePreferences {
                                    it.copy(qualityPreset = QualityPreset.CUSTOM, shaderQuality = q)
                                }
                            },
                            tagPrefix = "shader"
                        )

                        SettingsSegmentedRow(
                            title = "Partículas y Spray 3D",
                            options = listOf(
                                "No" to 0,
                                "Reducidas" to 1,
                                "Completas" to 2
                            ),
                            selectedPredicate = { p -> preferences.particleQuality == p },
                            onSelect = { p ->
                                onUpdatePreferences {
                                    it.copy(qualityPreset = QualityPreset.CUSTOM, particleQuality = p)
                                }
                            },
                            tagPrefix = "particles"
                        )

                        SettingsSegmentedRow(
                            title = "Entorno de Boca y Rostro",
                            options = listOf(
                                "Solo Dientes" to 0,
                                "Con Lengua" to 1,
                                "Boca Completa" to 2
                            ),
                            selectedPredicate = { m ->
                                if (!preferences.showFullMouth && m == 0) true
                                else preferences.showFullMouth && preferences.mouthDetailLevel == m
                            },
                            onSelect = { m ->
                                onUpdatePreferences {
                                    it.copy(
                                        qualityPreset = QualityPreset.CUSTOM,
                                        showFullMouth = m > 0,
                                        mouthDetailLevel = m
                                    )
                                }
                            },
                            tagPrefix = "mouth"
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        SettingsSwitchRow(
                            title = "Guía luminosa 3D en el diente",
                            subtitle = "Anillo brillante que muestra exactamente dónde poner el dedo",
                            checked = preferences.show3dGuideBeacon,
                            onCheckedChange = { v ->
                                onUpdatePreferences { it.copy(show3dGuideBeacon = v) }
                            },
                            testTag = "switch_3d_beacon"
                        )

                        SettingsSwitchRow(
                            title = "Animaciones de paneles",
                            subtitle = "Desactívalo en teléfonos lentos para abrir/retraer al instante",
                            checked = preferences.uiAnimationsEnabled,
                            onCheckedChange = { v ->
                                onUpdatePreferences {
                                    it.copy(qualityPreset = QualityPreset.CUSTOM, uiAnimationsEnabled = v)
                                }
                            },
                            testTag = "switch_ui_animations"
                        )
                    }
                }
            }

            // 3. Fluidity, Camera, Touch Assistance & Clinical Feedback
            item {
                SettingsSectionCard(
                    title = "Fluidez, Cámara y Tacto",
                    subtitle = "Haz más fácil acercar, rotar dientes y tocar las zonas indicadas",
                    icon = Icons.Filled.TouchApp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsSliderRow(
                            title = "Sensibilidad de Cámara y Zoom",
                            valueLabel = "${(preferences.cameraSensitivity * 100).roundToInt()}%",
                            value = preferences.cameraSensitivity,
                            valueRange = 0.6f..2.0f,
                            onValueChange = { v ->
                                onUpdatePreferences { it.copy(cameraSensitivity = v) }
                            },
                            testTag = "slider_camera_sensitivity"
                        )

                        SettingsSliderRow(
                            title = "Rapidez de Limpieza y Procedimientos",
                            valueLabel = "${(preferences.toolSpeedMultiplier * 100).roundToInt()}%",
                            value = preferences.toolSpeedMultiplier,
                            valueRange = 0.7f..1.8f,
                            onValueChange = { v ->
                                onUpdatePreferences { it.copy(toolSpeedMultiplier = v) }
                            },
                            testTag = "slider_tool_speed"
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        SettingsSwitchRow(
                            title = "Asistencia Táctil Amplia",
                            subtitle = "Facilita tocar justo donde indica el instructor sin fallos por piezas vecinas",
                            checked = preferences.touchAssistEasy,
                            onCheckedChange = { v ->
                                onUpdatePreferences { it.copy(touchAssistEasy = v) }
                            },
                            testTag = "switch_touch_assist"
                        )

                        SettingsSwitchRow(
                            title = "Auto-enfocar diente al cambiar de paso",
                            subtitle = "Centra y acerca suavemente la cámara cada vez que avanzas de etapa",
                            checked = preferences.autoFocusToothOnStep,
                            onCheckedChange = { v ->
                                onUpdatePreferences { it.copy(autoFocusToothOnStep = v) }
                            },
                            testTag = "switch_auto_focus_step"
                        )

                        SettingsSwitchRow(
                            title = "Modo Clínico Guiado",
                            subtitle = "Recomienda instrumento en cada paso y bloquea herramientas fuera de orden",
                            checked = preferences.guidedMode,
                            onCheckedChange = { v ->
                                onUpdatePreferences { it.copy(guidedMode = v) }
                            },
                            testTag = "switch_guided_mode"
                        )

                        SettingsSwitchRow(
                            title = "Sonido Clínico 3D",
                            subtitle = "Audio en tiempo real de turbina, ultrasonido, jeringa y avisos",
                            checked = preferences.soundEnabled,
                            onCheckedChange = { v ->
                                onUpdatePreferences { it.copy(soundEnabled = v) }
                            },
                            testTag = "switch_sound"
                        )

                        SettingsSwitchRow(
                            title = "Vibración Háptica",
                            subtitle = "Pulsos táctiles al tocar cálculo, caries, ligamento o completar pasos",
                            checked = preferences.hapticsEnabled,
                            onCheckedChange = { v ->
                                onUpdatePreferences { it.copy(hapticsEnabled = v) }
                            },
                            testTag = "switch_haptics"
                        )
                    }
                }
            }

            // 4. Retractable HUD Panels & Clean Operating Mode
            item {
                SettingsSectionCard(
                    title = "Información en Pantalla y Retracción",
                    subtitle = "Activa o desactiva cada panel individualmente o trabaja con pantalla limpia",
                    icon = Icons.Filled.DisplaySettings
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsSwitchRow(
                            title = "Retraer paneles al tocar el diente",
                            subtitle = "Oculta automáticamente la información mientras operas para máxima visibilidad",
                            checked = preferences.autoRetractHudOnTouch,
                            onCheckedChange = { v ->
                                onUpdatePreferences { it.copy(autoRetractHudOnTouch = v) }
                            },
                            testTag = "switch_auto_retract_touch"
                        )

                        SettingsSwitchRow(
                            title = "Iniciar casos en Modo Limpio (Todo retraído)",
                            subtitle = "Empieza cada caso con toda la información guardada a un lado",
                            checked = preferences.startInCleanMode,
                            onCheckedChange = { v ->
                                onUpdatePreferences { it.copy(startInCleanMode = v) }
                            },
                            testTag = "switch_start_clean_mode"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onUpdatePreferences {
                                        it.copy(
                                            hudShowHeaderBar = true,
                                            hudShowStepGuide = true,
                                            hudShowTelemetry = true,
                                            hudShowCameraBars = true,
                                            hudShowZoomControls = true,
                                            hudShowRightDock = true,
                                            hudShowFeedbackBanner = true,
                                            hudShowTiltSlider = true,
                                            hudShowToolTray = true
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Mostrar todos", color = OrMintGlow)
                            }
                            OutlinedButton(
                                onClick = {
                                    onUpdatePreferences {
                                        it.copy(
                                            hudShowHeaderBar = false,
                                            hudShowStepGuide = false,
                                            hudShowTelemetry = false,
                                            hudShowCameraBars = false,
                                            hudShowZoomControls = true,
                                            hudShowRightDock = false,
                                            hudShowFeedbackBanner = false,
                                            hudShowTiltSlider = false,
                                            hudShowToolTray = true
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mínimo esencial", color = Color(0xFFFCA5A5))
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        SettingsSwitchRow(
                            title = "Barra superior (Paciente, tiempo y tejido)",
                            subtitle = null,
                            checked = preferences.hudShowHeaderBar,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowHeaderBar = v) } },
                            testTag = "hud_switch_header"
                        )
                        SettingsSwitchRow(
                            title = "Tarjeta de guía paso a paso",
                            subtitle = null,
                            checked = preferences.hudShowStepGuide,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowStepGuide = v) } },
                            testTag = "hud_switch_step_guide"
                        )
                        SettingsSwitchRow(
                            title = "Chip de telemetría (Ángulo y fuerza)",
                            subtitle = null,
                            checked = preferences.hudShowTelemetry,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowTelemetry = v) } },
                            testTag = "hud_switch_telemetry"
                        )
                        SettingsSwitchRow(
                            title = "Vistas de cámara y zonas de boca",
                            subtitle = null,
                            checked = preferences.hudShowCameraBars,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowCameraBars = v) } },
                            testTag = "hud_switch_camera_bars"
                        )
                        SettingsSwitchRow(
                            title = "Botones laterales de Zoom y Enfoque",
                            subtitle = null,
                            checked = preferences.hudShowZoomControls,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowZoomControls = v) } },
                            testTag = "hud_switch_zoom"
                        )
                        SettingsSwitchRow(
                            title = "Dock derecho (Instructor IA, Arreglar, Boca, Nervios)",
                            subtitle = null,
                            checked = preferences.hudShowRightDock,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowRightDock = v) } },
                            testTag = "hud_switch_right_dock"
                        )
                        SettingsSwitchRow(
                            title = "Banner inferior de indicaciones",
                            subtitle = null,
                            checked = preferences.hudShowFeedbackBanner,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowFeedbackBanner = v) } },
                            testTag = "hud_switch_feedback"
                        )
                        SettingsSwitchRow(
                            title = "Barra de inclinación manual",
                            subtitle = null,
                            checked = preferences.hudShowTiltSlider,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowTiltSlider = v) } },
                            testTag = "hud_switch_tilt"
                        )
                        SettingsSwitchRow(
                            title = "Bandeja de instrumentos",
                            subtitle = null,
                            checked = preferences.hudShowToolTray,
                            onCheckedChange = { v -> onUpdatePreferences { it.copy(hudShowToolTray = v) } },
                            testTag = "hud_switch_tool_tray"
                        )
                    }
                }
            }

            // 5. Reset Button
            item {
                OutlinedButton(
                    onClick = onResetDefaults,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFCA5A5)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Restablecer configuración recomendada")
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = OrSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.10f), MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = OrMintGlow,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9EB6C2)
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun <T> SettingsSegmentedRow(
    title: String,
    options: List<Pair<String, T>>,
    selectedPredicate: (T) -> Boolean,
    onSelect: (T) -> Unit,
    tagPrefix: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFFE2EFF4)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEachIndexed { idx, (label, value) ->
                val selected = selectedPredicate(value)
                Surface(
                    color = if (selected) OrMintGlow else OrSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .border(
                            1.dp,
                            if (selected) OrMintGlow else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelect(value) }
                        .testTag("${tagPrefix}_opt_$idx")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) OrDeepBg else Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9EB6C2)
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = OrDeepBg,
                checkedTrackColor = OrMintGlow,
                uncheckedThumbColor = Color(0xFF9EB6C2),
                uncheckedTrackColor = OrSurfaceElevated
            )
        )
    }
}

@Composable
private fun SettingsSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = OrMintGlow
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = OrMintGlow,
                activeTrackColor = OrMintGlow,
                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
            )
        )
    }
}
