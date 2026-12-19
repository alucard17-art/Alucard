package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Vibration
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClinicShiftState
import com.example.data.ClinicalCase
import com.example.data.ClinicalRank
import com.example.data.KnowledgeLevel
import com.example.data.ProcedureResult
import com.example.data.ProcedureTrackStats
import com.example.data.ProcedureType
import com.example.data.PromotionEvent
import com.example.data.UserPreferences
import com.example.data.UserProgressionState
import com.example.ui.theme.ClinicalMint
import com.example.ui.theme.ClinicalTeal
import com.example.ui.theme.GingivaCoral

@Composable
fun ClinicHubScreen(
    shiftState: ClinicShiftState,
    preferences: UserPreferences,
    aiLevelNotice: String?,
    isGeneratingLevel: Boolean,
    lockFeedbackMessage: String?,
    latestPromotion: PromotionEvent?,
    onStartCase: (String) -> Unit,
    onStartPractice: (ProcedureType, KnowledgeLevel) -> Unit,
    onSelectKnowledgeLevel: (KnowledgeLevel) -> Unit,
    onSelectDay: (Int) -> Unit,
    onAdvanceNextDay: () -> Unit,
    onGenerateAiDay: () -> Unit,
    onDismissAiNotice: () -> Unit,
    onDismissLockFeedback: () -> Unit,
    onDismissPromotion: () -> Unit,
    onAddEmergencyCase: () -> Unit,
    onToggleGuidedMode: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleShowFullMouth: (Boolean) -> Unit,
    onOpenHistory: () -> Unit,
    contentPadding: PaddingValues
) {
    var selectedFilter by remember { mutableStateOf<ProcedureType?>(null) }
    var practiceLevel by remember { mutableStateOf(shiftState.currentKnowledgeLevel) }

    LaunchedEffect(shiftState.currentKnowledgeLevel) {
        practiceLevel = shiftState.currentKnowledgeLevel
    }

    val filteredCases = remember(shiftState.dayCases, selectedFilter) {
        if (selectedFilter == null) shiftState.dayCases
        else shiftState.dayCases.filter { it.procedureType == selectedFilter }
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
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ClinicHeroShiftBanner(shiftState = shiftState)
            }

            if (latestPromotion != null) {
                item {
                    PromotionBannerCard(
                        promotion = latestPromotion,
                        onDismiss = onDismissPromotion
                    )
                }
            }

            item {
                CareerProgressionCard(
                    progression = shiftState.progression,
                    historyCount = shiftState.clinicalHistory.size,
                    onOpenHistory = onOpenHistory
                )
            }

            item {
                KnowledgeLevelSelectorCard(
                    selectedLevel = shiftState.currentKnowledgeLevel,
                    progression = shiftState.progression,
                    onSelectLevel = onSelectKnowledgeLevel
                )
            }

            if (lockFeedbackMessage != null) {
                item {
                    Surface(
                        color = Color(0xFFFEE2E2),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GingivaCoral.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = Color(0xFFB91C1C),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = lockFeedbackMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF7F1D1D),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissLockFeedback,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Cerrar aviso de bloqueo",
                                    tint = Color(0xFF7F1D1D),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                DayLevelSelectorRow(
                    shiftState = shiftState,
                    isGeneratingLevel = isGeneratingLevel,
                    onSelectDay = onSelectDay,
                    onAdvanceNextDay = onAdvanceNextDay,
                    onGenerateAiDay = onGenerateAiDay
                )
            }

            if (aiLevelNotice != null) {
                item {
                    Surface(
                        color = Color(0xFFFEF3C7),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.6f), MaterialTheme.shapes.medium)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = aiLevelNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78350F),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissAiNotice,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Cerrar aviso",
                                    tint = Color(0xFF78350F),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                ShiftCompletionBanner(
                    shiftState = shiftState,
                    onAdvanceNextDay = onAdvanceNextDay
                )
            }

            item {
                PracticeClinicRow(
                    selectedLevel = practiceLevel,
                    progression = shiftState.progression,
                    onSelectLevel = { lvl ->
                        if (shiftState.progression.isKnowledgeLevelUnlocked(lvl)) {
                            practiceLevel = lvl
                        } else {
                            onSelectKnowledgeLevel(lvl)
                        }
                    },
                    onStartPractice = { type -> onStartPractice(type, practiceLevel) }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Agenda ${shiftState.currentKnowledgeLevel.title} · Día ${shiftState.currentDay}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Revisa el instrumental de cada paciente antes de iniciar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onAddEmergencyCase,
                        modifier = Modifier.testTag("add_emergency_button"),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalHospital,
                            contentDescription = null,
                            tint = GingivaCoral,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "+ Urgencia",
                            style = MaterialTheme.typography.labelLarge,
                            color = GingivaCoral
                        )
                    }
                }
            }

            item {
                ProcedureFilterRow(
                    selected = selectedFilter,
                    onSelect = { selectedFilter = it }
                )
            }

            items(filteredCases, key = { it.id }) { clinicalCase ->
                val result = shiftState.completedByCaseId[clinicalCase.id]
                PatientCaseCard(
                    clinicalCase = clinicalCase,
                    completedResult = result,
                    onClick = { onStartCase(clinicalCase.id) }
                )
            }

            item {
                ClinicalPreferencesCard(
                    preferences = preferences,
                    onToggleGuidedMode = onToggleGuidedMode,
                    onToggleHaptics = onToggleHaptics,
                    onToggleSound = onToggleSound,
                    onToggleShowFullMouth = onToggleShowFullMouth
                )
            }
        }
    }
}

@Composable
private fun PromotionBannerCard(
    promotion: PromotionEvent,
    onDismiss: () -> Unit
) {
    Surface(
        color = Color(0xFFECFDF5),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("promotion_banner_card")
            .border(1.5.dp, ClinicalMint, MaterialTheme.shapes.large)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFF047857),
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "¡Ascenso Clínico a ${promotion.newRank.title}!",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF065F46)
                )
                val unlockedText = promotion.newlyUnlockedLevel?.let {
                    " Has desbloqueado los casos de nivel ${it.title}."
                } ?: " ${promotion.newRank.unlockSummary}"
                Text(
                    text = "Progreso de ${promotion.previousRank.title} → ${promotion.newRank.title}.$unlockedText",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF064E3B)
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Cerrar ascenso",
                    tint = Color(0xFF065F46),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CareerProgressionCard(
    progression: UserProgressionState,
    historyCount: Int,
    onOpenHistory: () -> Unit
) {
    val record = progression.record
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("career_progression_card")
            .border(1.dp, ClinicalTeal.copy(alpha = 0.25f), MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = null,
                        tint = ClinicalTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = progression.currentRank.badge,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${record.totalPatientsTreated} casos · Técnica media ${progression.averageTechnicalScore}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = ClinicalTeal.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${record.totalXp} XP",
                        style = MaterialTheme.typography.labelLarge,
                        color = ClinicalTeal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Rank milestone pills: Estudiante -> Practicante -> Residente -> Titular -> Especialista
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ClinicalRank.entries.forEach { rank ->
                    val reached = rank.tier <= progression.currentRank.tier
                    val isCurrent = rank == progression.currentRank
                    Surface(
                        color = when {
                            isCurrent -> ClinicalTeal
                            reached -> ClinicalMint.copy(alpha = 0.20f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = rank.title.split(" ").last(),
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                isCurrent -> Color.White
                                reached -> ClinicalTeal
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progression.progressToNextRankFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = ClinicalMint,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Text(
                text = progression.nextRankHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Per-procedure mastery grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProcedureType.entries.forEach { type ->
                    val stats = record.procedureStats[type] ?: ProcedureTrackStats()
                    val accent = procedureAccent(type)
                    Surface(
                        color = accent.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = type.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (stats.completedCount == 0) "0 casos"
                                else "${stats.completedCount} · ${stats.bestScore}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_clinical_history_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = ClinicalTeal,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (historyCount == 0) "Ver historial clínico"
                    else "Revisar historial clínico ($historyCount casos)",
                    style = MaterialTheme.typography.labelLarge,
                    color = ClinicalTeal
                )
            }
        }
    }
}

@Composable
private fun KnowledgeLevelSelectorCard(
    selectedLevel: KnowledgeLevel,
    progression: UserProgressionState,
    onSelectLevel: (KnowledgeLevel) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ClinicalTeal.copy(alpha = 0.25f), MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nivel de Conocimiento Clínico",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = ClinicalTeal.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = selectedLevel.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = ClinicalTeal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KnowledgeLevel.entries.forEach { level ->
                    val isSelected = (level == selectedLevel)
                    val isUnlocked = progression.isKnowledgeLevelUnlocked(level)
                    val requiredRankTitle = when (level) {
                        KnowledgeLevel.BEGINNER -> "Estudiante"
                        KnowledgeLevel.INTERMEDIATE -> "Residente"
                        KnowledgeLevel.ADVANCED -> "Especialista"
                    }
                    Surface(
                        color = when {
                            isSelected -> ClinicalTeal
                            isUnlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("knowledge_level_${level.level}")
                            .border(
                                1.dp,
                                when {
                                    isSelected -> ClinicalTeal
                                    isUnlocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                },
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectLevel(level) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Bloqueado",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = level.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = when {
                                        isSelected -> Color.White
                                        isUnlocked -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (isUnlocked) "Nv. ${level.level}" else "Req. $requiredRankTitle",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Text(
                text = selectedLevel.focusNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ClinicHeroShiftBanner(shiftState: ClinicShiftState) {
    Card(
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_clinic_hero),
                contentDescription = "Laboratorio de simulación dental 3D",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF072227).copy(alpha = 0.55f),
                                Color(0xFF06191E).copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ClinicalMint.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(
                            1.dp,
                            ClinicalMint.copy(alpha = 0.6f),
                            RoundedCornerShape(50)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Badge,
                                contentDescription = null,
                                tint = Color(0xFF5EEAD4),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${shiftState.currentKnowledgeLevel.badge} · ${shiftState.clinicalRank}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AttachMoney,
                                contentDescription = "Honorarios",
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${shiftState.totalEarningsUsd} USD",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "OdontoSim 3D · Día ${shiftState.currentDay}",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = "Jornada clínica 3D fluida con casos separados por conocimiento y evaluación en vivo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD5E9EE)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Pacientes del día: ${shiftState.completedCount}/${shiftState.totalDayCases}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFA7F3EC)
                        )
                        if (shiftState.allHistoryScores.isNotEmpty()) {
                            Text(
                                text = "Precisión global: ${shiftState.averageAccuracy}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { shiftState.completedCount / shiftState.totalDayCases.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = ClinicalMint,
                        trackColor = Color.White.copy(alpha = 0.18f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DayLevelSelectorRow(
    shiftState: ClinicShiftState,
    isGeneratingLevel: Boolean,
    onSelectDay: (Int) -> Unit,
    onAdvanceNextDay: () -> Unit,
    onGenerateAiDay: () -> Unit
) {
    val days = (1..maxOf(shiftState.maxUnlockedDay, shiftState.currentDay)).toList()
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(days) { day ->
            val isSelected = (day == shiftState.currentDay)
            Surface(
                color = if (isSelected) ClinicalTeal else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .testTag("day_chip_$day")
                    .border(
                        1.dp,
                        if (isSelected) ClinicalTeal else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        RoundedCornerShape(50)
                    )
                    .clickable { onSelectDay(day) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else ClinicalTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Día $day",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .testTag("generate_next_day_chip")
                    .clickable(onClick = onAdvanceNextDay)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Nuevo Día (${shiftState.currentDay + 1})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        item {
            Surface(
                color = Color(0xFF0E7490),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .testTag("generate_ai_level_chip")
                    .clickable(enabled = !isGeneratingLevel, onClick = onGenerateAiDay)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isGeneratingLevel) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFA7F3D0),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "Generar Nivel IA",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ShiftCompletionBanner(
    shiftState: ClinicShiftState,
    onAdvanceNextDay: () -> Unit
) {
    AnimatedVisibility(visible = shiftState.isDayCompleted) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "¡Día ${shiftState.currentDay} completado!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Avanza al Día ${shiftState.currentDay + 1} (${shiftState.currentKnowledgeLevel.title}) para atender nuevos pacientes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onAdvanceNextDay,
                    modifier = Modifier.testTag("next_day_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ClinicalTeal)
                ) {
                    Text("Día ${shiftState.currentDay + 1}")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeClinicRow(
    selectedLevel: KnowledgeLevel,
    progression: UserProgressionState,
    onSelectLevel: (KnowledgeLevel) -> Unit,
    onStartPractice: (ProcedureType) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ClinicalTeal.copy(alpha = 0.25f), MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Filled.FitnessCenter,
                        contentDescription = null,
                        tint = ClinicalTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Práctica Libre",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    KnowledgeLevel.entries.forEach { lvl ->
                        val active = selectedLevel == lvl
                        val unlocked = progression.isKnowledgeLevelUnlocked(lvl)
                        Surface(
                            color = if (active) ClinicalTeal else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable { onSelectLevel(lvl) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Bloqueado",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                Text(
                                    text = "Nv.${lvl.level}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProcedureType.entries) { type ->
                    val accent = procedureAccent(type)
                    Surface(
                        color = accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .testTag("practice_${type.id}")
                            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .clickable { onStartPractice(type) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = procedureIcon(type),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = type.badge,
                                style = MaterialTheme.typography.labelLarge,
                                color = accent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProcedureFilterRow(
    selected: ProcedureType?,
    onSelect: (ProcedureType?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            val isSelected = selected == null
            Surface(
                color = if (isSelected) ClinicalTeal else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .border(
                        1.dp,
                        if (isSelected) ClinicalTeal else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        RoundedCornerShape(50)
                    )
                    .clickable { onSelect(null) }
            ) {
                Text(
                    text = "Todos",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        items(ProcedureType.entries) { type ->
            val isSelected = selected == type
            val accent = procedureAccent(type)
            Surface(
                color = if (isSelected) accent else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .border(
                        1.dp,
                        if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        RoundedCornerShape(50)
                    )
                    .clickable { onSelect(if (isSelected) null else type) }
            ) {
                Text(
                    text = type.badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun procedureAccent(type: ProcedureType): Color = when (type) {
    ProcedureType.CLEANING -> ClinicalMint
    ProcedureType.FILLING -> Color(0xFF0284C7)
    ProcedureType.EXTRACTION -> GingivaCoral
    ProcedureType.INFECTION_DRAINAGE -> Color(0xFFD97706)
}

private fun procedureIcon(type: ProcedureType) = when (type) {
    ProcedureType.CLEANING -> Icons.Filled.CleaningServices
    ProcedureType.FILLING -> Icons.Filled.Healing
    ProcedureType.EXTRACTION -> Icons.Filled.MedicalServices
    ProcedureType.INFECTION_DRAINAGE -> Icons.Filled.Science
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientCaseCard(
    clinicalCase: ClinicalCase,
    completedResult: ProcedureResult?,
    onClick: () -> Unit
) {
    val accentColor = procedureAccent(clinicalCase.procedureType)
    val typeIcon = procedureIcon(clinicalCase.procedureType)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("case_card_${clinicalCase.id}")
            .border(
                width = if (clinicalCase.isEmergency) 1.5.dp else 1.dp,
                color = when {
                    completedResult != null -> ClinicalMint.copy(alpha = 0.55f)
                    clinicalCase.isEmergency -> GingivaCoral.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                },
                shape = MaterialTheme.shapes.large
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = clinicalCase.patientAvatarRes),
                    contentDescription = "Paciente ${clinicalCase.patientName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(2.dp, accentColor.copy(alpha = 0.65f), CircleShape)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = accentColor.copy(alpha = 0.13f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = typeIcon,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = clinicalCase.procedureType.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${clinicalCase.knowledgeLevel.title} · ${clinicalCase.requiredRank.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = clinicalCase.appointmentSlot,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (clinicalCase.isEmergency) GingivaCoral else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = clinicalCase.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${clinicalCase.patientName}, ${clinicalCase.patientAge} años · ${clinicalCase.toothNotation}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = clinicalCase.chiefComplaint,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Diagnóstico: ${clinicalCase.diagnosis}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Explicit list of instruments required for this patient's case
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        tint = ClinicalTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Herramientas a usar en este caso:",
                        style = MaterialTheme.typography.labelMedium,
                        color = ClinicalTeal
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    clinicalCase.tools.forEachIndexed { idx, tool ->
                        Surface(
                            color = ClinicalTeal.copy(alpha = 0.09f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.border(
                                1.dp,
                                ClinicalTeal.copy(alpha = 0.25f),
                                RoundedCornerShape(8.dp)
                            )
                        ) {
                            Text(
                                text = "${idx + 1}. ${tool.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (completedResult != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Completado",
                            tint = ClinicalMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Atendido · ${completedResult.accuracyScore}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = ClinicalTeal
                        )
                        Row {
                            repeat(3) { idx ->
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (idx < completedResult.stars) Color(0xFFF59E0B) else Color(0xFFD1D5DB),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${clinicalCase.estimatedMinutes} min · ${clinicalCase.difficulty}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "+$${clinicalCase.feeUsd}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ClinicalTeal
                        )
                    }
                }

                Surface(
                    color = accentColor,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (completedResult != null) "Repetir" else "Atender",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClinicalPreferencesCard(
    preferences: UserPreferences,
    onToggleGuidedMode: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleShowFullMouth: (Boolean) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ajustes del Simulador",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Face,
                        contentDescription = null,
                        tint = ClinicalTeal
                    )
                    Column {
                        Text(
                            text = "Vista Boca Realista 3D",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = if (preferences.showFullMouth) {
                                "Muestra labios, lengua, mucosa y arcada superior"
                            } else {
                                "Solo dientes y encía inferior para trabajar más cómodo"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = preferences.showFullMouth,
                    onCheckedChange = onToggleShowFullMouth,
                    modifier = Modifier.testTag("full_mouth_switch"),
                    colors = SwitchDefaults.colors(checkedTrackColor = ClinicalTeal)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = ClinicalTeal
                    )
                    Column {
                        Text(
                            text = "Modo Guía Paso a Paso",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = if (preferences.guidedMode) {
                                "Asiste cada paso e indica el instrumento correcto"
                            } else {
                                "Modo Práctica Libre: elige el orden sin asistencia"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = preferences.guidedMode,
                    onCheckedChange = onToggleGuidedMode,
                    modifier = Modifier.testTag("guided_mode_switch"),
                    colors = SwitchDefaults.colors(checkedTrackColor = ClinicalTeal)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Vibration,
                        contentDescription = null,
                        tint = ClinicalTeal
                    )
                    Column {
                        Text(
                            text = "Retroalimentación Táctil",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = "Vibración realista al limpiar, fresar o detectar error",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = preferences.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    modifier = Modifier.testTag("haptics_switch"),
                    colors = SwitchDefaults.colors(checkedTrackColor = ClinicalTeal)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = ClinicalTeal
                    )
                    Column {
                        Text(
                            text = "Sonido Clínico Realista",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = "Turbina, ultrasonido, spray de agua y alertas sonoras",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = preferences.soundEnabled,
                    onCheckedChange = onToggleSound,
                    modifier = Modifier.testTag("sound_switch"),
                    colors = SwitchDefaults.colors(checkedTrackColor = ClinicalTeal)
                )
            }
        }
    }
}
