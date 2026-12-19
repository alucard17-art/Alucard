package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnatomyLayer
import com.example.data.DentalCatalog
import com.example.data.DentalTool
import com.example.ui.theme.ClinicalMint
import com.example.ui.theme.ClinicalTeal

@Composable
fun DentalAtlasScreen(contentPadding: PaddingValues) {
    val layers = DentalCatalog.anatomyLayers
    var selectedLayer by remember { mutableStateOf(layers.first()) }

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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Atlas Anatómico e Instrumental",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Toca una capa anatómica para estudiar su función clínica antes de practicar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1921)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnatomicalToothCrossSection(
                            selectedLayerId = selectedLayer.id,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(layers, key = { it.id }) { layer ->
                                val active = layer.id == selectedLayer.id
                                val layerColor = Color(layer.accentHex)
                                Surface(
                                    color = if (active) layerColor else Color(0xFF132934),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .testTag("atlas_layer_${layer.id}")
                                        .border(
                                            1.dp,
                                            if (active) layerColor else Color.White.copy(alpha = 0.16f),
                                            RoundedCornerShape(50)
                                        )
                                        .clickable { selectedLayer = layer }
                                ) {
                                    Text(
                                        text = layer.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color(0xFF07161B) else Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            color = Color(0xFF122731),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(selectedLayer.accentHex))
                                    )
                                    Text(
                                        text = selectedLayer.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = selectedLayer.hardnessOrRole,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(selectedLayer.accentHex)
                                )
                                Text(
                                    text = selectedLayer.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFD5E6EC)
                                )
                                Surface(
                                    color = ClinicalTeal.copy(alpha = 0.35f),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Biotech,
                                            contentDescription = null,
                                            tint = ClinicalMint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = selectedLayer.clinicalTip,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFFA7F3EC)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Guía de Instrumental y Ángulos",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(DentalTool.entries, key = { it.id }) { tool ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), MaterialTheme.shapes.medium)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Build,
                                    contentDescription = null,
                                    tint = ClinicalTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = tool.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ángulo clínico: ${tool.optimalAngleGuide}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ClinicalTeal
                            )
                            Text(
                                text = tool.roleSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnatomicalToothCrossSection(
    selectedLayerId: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Alveolar Bone & Gingiva bed
        val boneAlpha = if (selectedLayerId == "gingiva") 1f else 0.7f
        drawRect(
            color = Color(0xFF475569).copy(alpha = 0.45f * boneAlpha),
            topLeft = Offset(cx - w * 0.34f, h * 0.50f),
            size = Size(w * 0.68f, h * 0.46f)
        )
        drawRoundRect(
            color = Color(0xFFE05A6D).copy(alpha = if (selectedLayerId == "gingiva") 0.95f else 0.72f),
            topLeft = Offset(cx - w * 0.36f, h * 0.42f),
            size = Size(w * 0.72f, h * 0.14f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
        )

        // Periodontal ligament outline around root socket
        val pdlHighlight = if (selectedLayerId == "pdl") 1f else 0.45f
        val rootPath = Path().apply {
            moveTo(cx - w * 0.13f, h * 0.44f)
            quadraticTo(cx - w * 0.14f, h * 0.75f, cx - w * 0.08f, h * 0.90f)
            lineTo(cx - w * 0.03f, h * 0.62f)
            lineTo(cx + w * 0.03f, h * 0.62f)
            lineTo(cx + w * 0.08f, h * 0.90f)
            quadraticTo(cx + w * 0.14f, h * 0.75f, cx + w * 0.13f, h * 0.44f)
            close()
        }
        drawPath(
            path = rootPath,
            color = Color(0xFF00B4A6).copy(alpha = pdlHighlight),
            style = Stroke(width = if (selectedLayerId == "pdl") 12f else 5f, cap = StrokeCap.Round)
        )

        // Dentin core (crown + root)
        val dentinAlpha = if (selectedLayerId == "dentin") 1f else 0.85f
        val dentinPath = Path().apply {
            moveTo(cx - w * 0.14f, h * 0.44f)
            cubicTo(cx - w * 0.19f, h * 0.24f, cx - w * 0.13f, h * 0.14f, cx - w * 0.06f, h * 0.17f)
            lineTo(cx, h * 0.22f)
            lineTo(cx + w * 0.06f, h * 0.17f)
            cubicTo(cx + w * 0.13f, h * 0.14f, cx + w * 0.19f, h * 0.24f, cx + w * 0.14f, h * 0.44f)
            quadraticTo(cx + w * 0.13f, h * 0.75f, cx + w * 0.07f, h * 0.88f)
            lineTo(cx + w * 0.02f, h * 0.60f)
            lineTo(cx - w * 0.02f, h * 0.60f)
            lineTo(cx - w * 0.07f, h * 0.88f)
            quadraticTo(cx - w * 0.13f, h * 0.75f, cx - w * 0.14f, h * 0.44f)
            close()
        }
        drawPath(
            path = dentinPath,
            color = Color(0xFFEAC875).copy(alpha = dentinAlpha)
        )

        // Enamel outer shell
        val enamelPath = Path().apply {
            moveTo(cx - w * 0.14f, h * 0.44f)
            cubicTo(cx - w * 0.22f, h * 0.22f, cx - w * 0.14f, h * 0.07f, cx - w * 0.06f, h * 0.11f)
            lineTo(cx, h * 0.16f)
            lineTo(cx + w * 0.06f, h * 0.11f)
            cubicTo(cx + w * 0.14f, h * 0.07f, cx + w * 0.22f, h * 0.22f, cx + w * 0.14f, h * 0.44f)
            cubicTo(cx + w * 0.15f, h * 0.26f, cx + w * 0.10f, h * 0.16f, cx + w * 0.04f, h * 0.18f)
            lineTo(cx, h * 0.22f)
            lineTo(cx - w * 0.04f, h * 0.18f)
            cubicTo(cx - w * 0.10f, h * 0.16f, cx - w * 0.15f, h * 0.26f, cx - w * 0.14f, h * 0.44f)
            close()
        }
        drawPath(
            path = enamelPath,
            brush = Brush.linearGradient(
                colors = if (selectedLayerId == "enamel") {
                    listOf(Color(0xFFBAE6FD), Color(0xFFF8FAFC))
                } else {
                    listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0))
                }
            )
        )
        if (selectedLayerId == "enamel") {
            drawPath(enamelPath, color = Color(0xFF0EA5E9), style = Stroke(width = 5f))
        }

        // Pulp chamber & root canals
        val pulpPath = Path().apply {
            moveTo(cx - w * 0.055f, h * 0.40f)
            cubicTo(cx - w * 0.06f, h * 0.29f, cx - w * 0.03f, h * 0.27f, cx, h * 0.30f)
            cubicTo(cx + w * 0.03f, h * 0.27f, cx + w * 0.06f, h * 0.29f, cx + w * 0.055f, h * 0.40f)
            lineTo(cx + w * 0.065f, h * 0.84f)
            lineTo(cx + w * 0.045f, h * 0.84f)
            lineTo(cx + w * 0.02f, h * 0.50f)
            lineTo(cx - w * 0.02f, h * 0.50f)
            lineTo(cx - w * 0.045f, h * 0.84f)
            lineTo(cx - w * 0.065f, h * 0.84f)
            close()
        }
        drawPath(
            path = pulpPath,
            color = if (selectedLayerId == "pulp") Color(0xFFEF4444) else Color(0xFFB91C1C).copy(alpha = 0.85f)
        )

        // Inferior Alveolar Nerve canal & apical filaments
        val nerveActive = selectedLayerId == "nerve"
        val nerveColor = if (nerveActive) Color(0xFFFACC15) else Color(0xFFEAB308).copy(alpha = 0.65f)
        val nerveStroke = if (nerveActive) 9f else 5f
        val nerveTrunkPath = Path().apply {
            moveTo(cx - w * 0.32f, h * 0.91f)
            cubicTo(cx - w * 0.14f, h * 0.93f, cx + w * 0.14f, h * 0.93f, cx + w * 0.32f, h * 0.91f)
        }
        drawPath(
            path = nerveTrunkPath,
            color = nerveColor,
            style = Stroke(width = nerveStroke, cap = StrokeCap.Round)
        )
        // Ascending nerve branches entering both root apices
        drawLine(
            color = nerveColor,
            start = Offset(cx - w * 0.055f, h * 0.92f),
            end = Offset(cx - w * 0.055f, h * 0.84f),
            strokeWidth = if (nerveActive) 4.5f else 2.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = nerveColor,
            start = Offset(cx + w * 0.055f, h * 0.92f),
            end = Offset(cx + w * 0.055f, h * 0.84f),
            strokeWidth = if (nerveActive) 4.5f else 2.5f,
            cap = StrokeCap.Round
        )
    }
}
