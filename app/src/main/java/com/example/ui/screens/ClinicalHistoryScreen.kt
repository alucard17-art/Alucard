package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ClinicalHistoryEntry
import com.example.data.KnowledgeLevel
import com.example.data.ProcedureType
import com.example.data.UserProgressionState
import com.example.ui.theme.ClinicalMint
import com.example.ui.theme.ClinicalTeal
import com.example.ui.theme.GingivaCoral
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ClinicalHistoryScreen(
    historyEntries: List<ClinicalHistoryEntry>,
    progression: UserProgressionState,
    onPracticeSimilar: (ProcedureType, KnowledgeLevel) -> Unit,
    onGoToClinic: () -> Unit,
    contentPadding: PaddingValues
) {
    var selectedProcedure by remember { mutableStateOf<ProcedureType?>(null) }
    var onlyWithErrors by remember { mutableStateOf(false) }

    val filteredEntries = remember(historyEntries, selectedProcedure, onlyWithErrors) {
        historyEntries.filter { entry ->
            val matchesProc = selectedProcedure == null || entry.procedureType == selectedProcedure
            val matchesErr = !onlyWithErrors || entry.technicalErrors.isNotEmpty() || entry.totalErrorCount > 0
            matchesProc && matchesErr
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("clinical_history_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HistoryHeroHeader(
                    historyEntries = historyEntries,
                    progression = progression
                )
            }

            if (historyEntries.isNotEmpty()) {
                item {
                    HistoricalProgressSummaryCard(
                        entries = historyEntries,
                        progression = progression
                    )
                }

                item {
                    HistoryFilterRow(
                        selectedProcedure = selectedProcedure,
                        onlyWithErrors = onlyWithErrors,
                        onSelectProcedure = { selectedProcedure = it },
                        onToggleErrorsOnly = { onlyWithErrors = !onlyWithErrors }
                    )
                }
            }

            if (historyEntries.isEmpty()) {
                item {
                    EmptyHistoryCard(onGoToClinic = onGoToClinic)
                }
            } else if (filteredEntries.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = ClinicalTeal,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Sin registros para este filtro",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (onlyWithErrors) {
                                    "¡Excelente! No tienes errores técnicos registrados en esta categoría."
                                } else {
                                    "Aún no hay casos completados en esta especialidad."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredEntries, key = { it.attemptId }) { entry ->
                    ClinicalHistoryEntryCard(
                        entry = entry,
                        onPracticeSimilar = {
                            onPracticeSimilar(entry.procedureType, entry.knowledgeLevel)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryHeroHeader(
    historyEntries: List<ClinicalHistoryEntry>,
    progression: UserProgressionState
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_hero_card"),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0A2E3B), Color(0xFF0F4C5C), Color(0xFF007970))
                    ),
                    shape = MaterialTheme.shapes.large
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = Color(0xFF7CE8DB),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Historial Clínico",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Diagnósticos, puntuaciones y auditoría de técnica",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBFE7EC)
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = progression.currentRank.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFA7F3EC),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                val cleanCount = historyEntries.count { it.technicalErrors.isEmpty() && it.totalErrorCount == 0 }
                Text(
                    text = if (historyEntries.isEmpty()) {
                        "Completa tu primer procedimiento para comenzar tu expediente técnico."
                    } else {
                        "${historyEntries.size} intervenciones registradas · $cleanCount procedimientos sin errores"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFE0F7FA)
                )
            }
        }
    }
}

@Composable
private fun HistoricalProgressSummaryCard(
    entries: List<ClinicalHistoryEntry>,
    progression: UserProgressionState
) {
    val avgScore = remember(entries) {
        if (entries.isEmpty()) 0 else entries.map { it.accuracyScore }.average().roundToInt()
    }
    val bestScore = remember(entries) { entries.maxOfOrNull { it.accuracyScore } ?: 0 }
    val totalErrors = remember(entries) { entries.sumOf { it.totalErrorCount } }

    // Compare newer half vs older half (entries are stored newest-first)
    val trendDelta = remember(entries) {
        if (entries.size < 2) null
        else {
            val mid = entries.size / 2
            val recentAvg = entries.take(mid).map { it.accuracyScore }.average()
            val olderAvg = entries.drop(mid).map { it.accuracyScore }.average()
            (recentAvg - olderAvg).roundToInt()
        }
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_progress_summary_card")
            .border(1.dp, ClinicalTeal.copy(alpha = 0.22f), MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = null,
                        tint = ClinicalTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Evolución Histórica",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (trendDelta != null) {
                    val isPositive = trendDelta >= 0
                    val trendColor = if (isPositive) Color(0xFF047857) else Color(0xFFB45309)
                    val trendBg = if (isPositive) Color(0xFFD1FAE5) else Color(0xFFFEF3C7)
                    Surface(
                        color = trendBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (isPositive) "Mejora +${trendDelta}%" else "Variación ${trendDelta}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = trendColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryStatBox(
                    label = "Media",
                    value = "$avgScore%",
                    accent = ClinicalTeal,
                    modifier = Modifier.weight(1f)
                )
                HistoryStatBox(
                    label = "Mejor nota",
                    value = "$bestScore%",
                    accent = Color(0xFF047857),
                    modifier = Modifier.weight(1f)
                )
                HistoryStatBox(
                    label = "Errores tot.",
                    value = "$totalErrors",
                    accent = if (totalErrors == 0) Color(0xFF047857) else Color(0xFFB45309),
                    modifier = Modifier.weight(1f)
                )
                HistoryStatBox(
                    label = "Tejido/Áng.",
                    value = "${progression.averageTissueIntegrity}/${progression.averageAngleControl}",
                    accent = Color(0xFF0284C7),
                    modifier = Modifier.weight(1.15f)
                )
            }

            // Recent Score Progression Bar Strip (chronological oldest -> newest, last 10)
            val chronological = remember(entries) { entries.take(10).reversed() }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Últimos ${chronological.size} procedimientos (orden cronológico)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    chronological.forEach { item ->
                        val fraction = (item.accuracyScore / 100f).coerceIn(0.20f, 1f)
                        val barColor = when {
                            item.accuracyScore >= 88 -> Color(0xFF10B981)
                            item.accuracyScore >= 72 -> ClinicalTeal
                            item.accuracyScore >= 58 -> Color(0xFFF59E0B)
                            else -> GingivaCoral
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = "${item.accuracyScore}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((32f * fraction).dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HistoryFilterRow(
    selectedProcedure: ProcedureType?,
    onlyWithErrors: Boolean,
    onSelectProcedure: (ProcedureType?) -> Unit,
    onToggleErrorsOnly: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            HistoryFilterChip(
                label = "Todos",
                selected = selectedProcedure == null,
                onClick = { onSelectProcedure(null) },
                testTag = "history_filter_all"
            )
        }
        items(ProcedureType.entries) { type ->
            HistoryFilterChip(
                label = type.badge,
                selected = selectedProcedure == type,
                onClick = { onSelectProcedure(type) },
                testTag = "history_filter_${type.id}"
            )
        }
        item {
            Surface(
                color = if (onlyWithErrors) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .border(
                        1.dp,
                        if (onlyWithErrors) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(50)
                    )
                    .clickable(onClick = onToggleErrorsOnly)
                    .testTag("history_filter_errors")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (onlyWithErrors) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Con errores",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (onlyWithErrors) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = if (selected) ClinicalTeal else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .border(
                1.dp,
                if (selected) ClinicalTeal else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClinicalHistoryEntryCard(
    entry: ClinicalHistoryEntry,
    onPracticeSimilar: () -> Unit
) {
    var expanded by remember(entry.attemptId) { mutableStateOf(false) }

    val derivedErrors = remember(entry) {
        if (entry.technicalErrors.isNotEmpty()) {
            entry.technicalErrors
        } else {
            buildList {
                if (entry.excessiveForceCount > 0) add("Presión o velocidad excesiva (${entry.excessiveForceCount}x)")
                if (entry.angleWarningCount > 0) add("Desviación de ángulo clínico (${entry.angleWarningCount}x)")
                if (entry.wrongToolCount > 0) add("Instrumento fuera de secuencia (${entry.wrongToolCount}x)")
                if (entry.healthyDamageCount > 0) add("Daño en tejido sano (${entry.healthyDamageCount}x)")
            }
        }
    }

    val scoreColor = when {
        entry.accuracyScore >= 88 -> Color(0xFF047857)
        entry.accuracyScore >= 72 -> ClinicalTeal
        else -> Color(0xFFB45309)
    }
    val scoreBg = when {
        entry.accuracyScore >= 88 -> Color(0xFFD1FAE5)
        entry.accuracyScore >= 72 -> Color(0xFFE0F7F5)
        else -> Color(0xFFFEF3C7)
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_entry_${entry.attemptId}")
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f), MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top metadata row: specialty badge + level + timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ClinicalTeal.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = entry.procedureType.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ClinicalTeal,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = entry.knowledgeLevel.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${formatHistoryDate(entry.timestampMs)} · ${formatDuration(entry.elapsedSeconds)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Title, Patient & Accuracy Score Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = entry.caseTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${entry.patientName} · ${entry.toothNotation.ifBlank { "Arcada inferior" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    color = scoreBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${entry.accuracyScore}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            repeat(3) { idx ->
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (idx < entry.stars) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Clinical Diagnosis Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AssignmentTurnedIn,
                        contentDescription = null,
                        tint = ClinicalTeal,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = "Diagnóstico: ${entry.diagnosis.ifBlank { entry.procedureType.subtitle }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Sub-metrics pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetricMiniPill("Tejido ${entry.tissueIntegrity}%")
                MetricMiniPill("Presión ${entry.pressureControl}%")
                MetricMiniPill("Ángulo ${entry.angleControl}%")
                MetricMiniPill("Secuencia ${entry.sequenceScore}%")
            }

            // Technical Errors Section
            if (derivedErrors.isEmpty()) {
                Surface(
                    color = Color(0xFFECFDF5),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ClinicalMint.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF047857),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Procedimiento limpio: sin errores técnicos registrados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF065F46)
                        )
                    }
                }
            } else {
                Surface(
                    color = Color(0xFFFEF2F2),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GingivaCoral.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFB91C1C),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Errores técnicos cometidos (${derivedErrors.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF991B1B)
                            )
                        }
                        derivedErrors.forEach { err ->
                            Text(
                                text = "• $err",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF7F1D1D)
                            )
                        }
                    }
                }
            }

            // Expandable Feedback & Practice Again action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry.clinicalFeedback.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { expanded = !expanded }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (expanded) "Ocultar observaciones" else "Ver observaciones",
                            tint = ClinicalTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (expanded) "Ocultar detalle" else "Ver observaciones",
                            style = MaterialTheme.typography.labelMedium,
                            color = ClinicalTeal
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                OutlinedButton(
                    onClick = onPracticeSimilar,
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = null,
                        tint = ClinicalTeal,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Practicar similar",
                        style = MaterialTheme.typography.labelMedium,
                        color = ClinicalTeal
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Informe técnico de sesión",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    entry.clinicalFeedback.forEach { note ->
                        Text(
                            text = "• $note",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricMiniPill(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EmptyHistoryCard(onGoToClinic: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_history_card")
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ClinicalTeal.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalHospital,
                    contentDescription = null,
                    tint = ClinicalTeal,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "Tu historial clínico está vacío",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Cada vez que completes una limpieza, empaste, exodoncia o drenaje, aquí quedará guardado el diagnóstico, tu puntuación y los errores técnicos para revisar tu evolución.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onGoToClinic,
                colors = ButtonDefaults.buttonColors(containerColor = ClinicalTeal),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("history_go_clinic_button")
            ) {
                Text("Atender primer paciente")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun formatHistoryDate(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Reciente"
    val formatter = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    return formatter.format(Date(timestampMs))
}

private fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
}
