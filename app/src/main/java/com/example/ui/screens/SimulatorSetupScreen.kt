package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CarePhase
import com.example.model.DifficultyLevel
import com.example.model.TacticalEnvironment
import com.example.ui.components.TacticalBadge
import com.example.ui.theme.MarchTheme
import com.example.viewmodel.GeneratorConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatorSetupScreen(
    config: GeneratorConfig,
    hasActiveSimulation: Boolean,
    onUpdateEnvironment: (TacticalEnvironment) -> Unit,
    onUpdatePhase: (CarePhase) -> Unit,
    onUpdateDifficulty: (DifficultyLevel) -> Unit,
    onUpdateVictimCount: (Int) -> Unit,
    onGenerateAndStart: () -> Unit,
    onResumeActive: () -> Unit,
    onStartPreset: (DifficultyLevel, Int, TacticalEnvironment, CarePhase) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_sim_banner) else null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "GENERADOR DE CASOS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Entrenamiento táctico avanzado con lesiones y signos vitales dinámicos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MarchTheme.colors.textMuted
                    )
                }
            }

            // Atmospheric Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_sim_banner,
                        contentDescription = stringResource(R.string.cd_sim_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xEA0B0F14), Color(0x990B0F14), Color(0x220B0F14))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        TacticalBadge(
                            text = "SIMULACIÓN 100% OFFLINE",
                            accent = Color(0xFF06B6D4),
                            containerColor = Color(0xCC0A2A33)
                        )
                        Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                            Text(
                                text = config.environment.label,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = config.environment.contextHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }

            if (hasActiveSimulation) {
                item {
                    OutlinedButton(
                        onClick = onResumeActive,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("resume_active_sim_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reanudar simulación en curso", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            // Environment selector
            item {
                SectionCard(title = "1. ENTORNO TÁCTICO") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TacticalEnvironment.entries.forEach { env ->
                            val selected = env == config.environment
                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onUpdateEnvironment(env) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MarchTheme.colors.surfaceElevated,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MarchTheme.colors.border)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = env.shortLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Phase selector
            item {
                SectionCard(title = "2. FASE DEL INCIDENTE") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CarePhase.entries.forEach { phase ->
                            val selected = phase == config.carePhase
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onUpdatePhase(phase) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MarchTheme.colors.surfaceElevated,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MarchTheme.colors.border)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = phase.code,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = phase.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MarchTheme.colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Difficulty selector
            item {
                SectionCard(title = "3. COMPLEJIDAD CLÍNICA") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyLevel.entries.forEach { diff ->
                            val selected = diff == config.difficulty
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onUpdateDifficulty(diff) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MarchTheme.colors.surfaceElevated,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MarchTheme.colors.border)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = diff.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = diff.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MarchTheme.colors.textMuted
                                        )
                                    }
                                    TacticalBadge(
                                        text = "${diff.minIssues}–${diff.maxIssues} lesiones",
                                        accent = if (selected) MaterialTheme.colorScheme.primary else MarchTheme.colors.textMuted,
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Victim count selector
            item {
                SectionCard(title = "4. NÚMERO DE VÍCTIMAS (TRIAJE)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 2, 3).forEach { count ->
                            val selected = count == config.victimCount
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onUpdateVictimCount(count) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MarchTheme.colors.surfaceElevated,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MarchTheme.colors.border)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (count == 1) Icons.Filled.Person else Icons.Filled.Groups,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MarchTheme.colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (count == 1) "1 víctima" else "$count víctimas",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary Generate CTA
            item {
                Button(
                    onClick = onGenerateAndStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("generate_case_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GENERAR CASO TÁCTICO",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Rapid preset drills
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ESCENARIOS RÁPIDOS DE ENTRENAMIENTO",
                        style = MaterialTheme.typography.labelMedium,
                        color = MarchTheme.colors.textMuted
                    )
                    PresetDrillRow(
                        title = "Bajo Fuego Express (CUF)",
                        subtitle = "1 operador · Hemorragia arterial + Tórax",
                        onClick = {
                            onStartPreset(DifficultyLevel.BASIC, 1, TacticalEnvironment.PATROL_AMBUSH, CarePhase.CUF)
                        }
                    )
                    PresetDrillRow(
                        title = "Rescate Múltiple (Triaje)",
                        subtitle = "3 víctimas · Gestión simultánea en vivienda",
                        onClick = {
                            onStartPreset(DifficultyLevel.INTERMEDIATE, 3, TacticalEnvironment.HOSTAGE_RESCUE, CarePhase.TFC)
                        }
                    )
                    PresetDrillRow(
                        title = "Politrauma Completo Avanzado",
                        subtitle = "1 víctima · Secuencia M-A-R-C-H íntegra nocturna",
                        onClick = {
                            onStartPreset(DifficultyLevel.ADVANCED, 1, TacticalEnvironment.URBAN_NIGHT, CarePhase.TFC)
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MarchTheme.colors.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MarchTheme.colors.textMuted
            )
            content()
        }
    }
}

@Composable
private fun PresetDrillRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MarchTheme.colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MarchTheme.colors.textMuted)
            }
            Icon(Icons.Filled.PlayArrow, contentDescription = "Iniciar", tint = MaterialTheme.colorScheme.primary)
        }
    }
}
