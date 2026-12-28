package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DebriefRecord
import com.example.model.DifficultyLevel
import com.example.model.MarchLetter
import com.example.ui.components.QuickStatCard
import com.example.ui.components.TacticalBadge
import com.example.ui.components.formatDurationSeconds
import com.example.ui.components.marchAccentColor
import com.example.ui.theme.MarchTheme

@Composable
fun HistoryScreen(
    history: List<DebriefRecord>,
    isDarkMode: Boolean,
    defaultDifficulty: DifficultyLevel,
    onToggleDarkMode: () -> Unit,
    onUpdateDefaultDifficulty: (DifficultyLevel) -> Unit,
    onOpenDebrief: (String) -> Unit,
    onClearHistory: () -> Unit,
    onStartTraining: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avgScore = if (history.isNotEmpty()) history.map { it.overallScore }.average().toInt() else 0
    val bestScore = history.maxOfOrNull { it.overallScore } ?: 0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "HISTORIAL Y AJUSTES",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Métricas de preparación táctica de la sesión.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MarchTheme.colors.textMuted
                        )
                    }
                    if (history.isNotEmpty()) {
                        IconButton(onClick = onClearHistory, modifier = Modifier.testTag("clear_history_button")) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Limpiar historial", tint = MarchTheme.colors.textMuted)
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickStatCard(
                        icon = Icons.Filled.CheckCircle,
                        label = "CASOS COMPLETADOS",
                        value = "${history.size}",
                        accent = MarchTheme.colors.aColor,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStatCard(
                        icon = Icons.Filled.Analytics,
                        label = "PROMEDIO",
                        value = if (history.isEmpty()) "--" else "$avgScore%",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStatCard(
                        icon = Icons.Filled.MilitaryTech,
                        label = "MEJOR",
                        value = if (history.isEmpty()) "--" else "$bestScore%",
                        accent = MarchTheme.colors.success,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Mastery per letter
            if (history.isNotEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MarchTheme.colors.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "DOMINIO ACUMULADO M·A·R·C·H",
                                style = MaterialTheme.typography.labelMedium,
                                color = MarchTheme.colors.textMuted
                            )
                            MarchLetter.entries.forEach { letter ->
                                val avgLetter = history.mapNotNull { it.perLetterAccuracy[letter] }.average().toFloat()
                                val accent = marchAccentColor(letter)
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${letter.code} · ${letter.shortTitle}", style = MaterialTheme.typography.bodyMedium)
                                        Text("${(avgLetter * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = accent)
                                    }
                                    LinearProgressIndicator(
                                        progress = { avgLetter },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = accent,
                                        trackColor = MarchTheme.colors.surfaceHighest
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Debrief History List
            item {
                Text(
                    text = "SIMULACIONES EVALUADAS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MarchTheme.colors.textMuted
                )
            }

            if (history.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onStartTraining() },
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MarchTheme.colors.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                            Text("Aún no has completado casos", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Toca aquí para abrir el generador de casos y evaluar tu desempeño táctico.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MarchTheme.colors.textMuted
                            )
                        }
                    }
                }
            } else {
                items(history, key = { it.id }) { debrief ->
                    val scoreColor = when {
                        debrief.overallScore >= 85 -> MarchTheme.colors.success
                        debrief.overallScore >= 65 -> MarchTheme.colors.warning
                        else -> MarchTheme.colors.critical
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenDebrief(debrief.id) }
                            .testTag("history_item_${debrief.scenarioCode}"),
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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(debrief.scenarioTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    "${debrief.scenarioCode} · ${debrief.difficulty.label} · ${formatDurationSeconds(debrief.totalDurationSeconds)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MarchTheme.colors.textMuted
                                )
                            }
                            TacticalBadge(
                                text = "${debrief.overallScore}%",
                                accent = scoreColor,
                                containerColor = scoreColor.copy(alpha = 0.14f)
                            )
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Ver informe", tint = MarchTheme.colors.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Preferences Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "PREFERENCIAS OPERATIVAS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MarchTheme.colors.textMuted
                )
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MarchTheme.colors.border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Modo Visión Nocturna (Oscuro)", style = MaterialTheme.typography.titleMedium)
                                Text("Reduce fatiga visual en intervenciones con poca luz.", style = MaterialTheme.typography.bodySmall, color = MarchTheme.colors.textMuted)
                            }
                            Switch(
                                checked = isDarkMode,
                                onCheckedChange = { onToggleDarkMode() },
                                modifier = Modifier.testTag("settings_dark_mode_switch")
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Dificultad predeterminada del generador", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DifficultyLevel.entries.forEach { diff ->
                                    val sel = diff == defaultDifficulty
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onUpdateDefaultDifficulty(diff) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sel) MaterialTheme.colorScheme.primaryContainer else MarchTheme.colors.surfaceElevated,
                                        border = BorderStroke(1.dp, if (sel) MaterialTheme.colorScheme.primary else MarchTheme.colors.border)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = diff.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Educational Disclaimer
            item {
                Surface(
                    color = MarchTheme.colors.surfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MarchTheme.colors.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(stringResource(R.string.disclaimer_title), style = MaterialTheme.typography.titleSmall)
                            Text(
                                stringResource(R.string.disclaimer_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MarchTheme.colors.textMuted
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
