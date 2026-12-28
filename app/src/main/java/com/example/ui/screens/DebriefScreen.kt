package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DebriefRecord
import com.example.model.MarchLetter
import com.example.ui.components.QuickStatCard
import com.example.ui.components.ScoreRingCanvas
import com.example.ui.components.TacticalBadge
import com.example.ui.components.formatDurationSeconds
import com.example.ui.components.marchAccentColor
import com.example.ui.theme.MarchTheme

@Composable
fun DebriefScreen(
    debrief: DebriefRecord,
    onNewCase: () -> Unit,
    onBackToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHistory() }
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToHistory) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DEBRIEF TÁCTICO · ${debrief.scenarioCode}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${debrief.environmentLabel} · ${debrief.difficulty.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MarchTheme.colors.textMuted
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Score ring hero
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MarchTheme.colors.border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ScoreRingCanvas(score = debrief.overallScore, size = 140.dp)
                        val verdict = when {
                            debrief.overallScore >= 85 -> "Desempeño operativo óptimo"
                            debrief.overallScore >= 65 -> "Aprobado con áreas de refuerzo"
                            else -> "Requiere repetición y revisión MARCH"
                        }
                        Text(
                            text = verdict,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickStatCard(
                                icon = Icons.Filled.Timer,
                                label = "TIEMPO TOTAL",
                                value = formatDurationSeconds(debrief.totalDurationSeconds),
                                accent = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            QuickStatCard(
                                icon = Icons.Filled.Timer,
                                label = "CONTROL M",
                                value = debrief.timeToHemorrhageControlSeconds?.let { formatDurationSeconds(it) } ?: "N/A",
                                accent = MarchTheme.colors.mColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Accuracy by MARCH letter
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MarchTheme.colors.border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "PRECISIÓN POR LETRA M·A·R·C·H",
                            style = MaterialTheme.typography.labelMedium,
                            color = MarchTheme.colors.textMuted
                        )
                        MarchLetter.entries.forEach { letter ->
                            val acc = debrief.perLetterAccuracy[letter] ?: 0f
                            val accent = marchAccentColor(letter)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${letter.code} · ${letter.shortTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${(acc * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { acc },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = accent,
                                    trackColor = MarchTheme.colors.surfaceHighest
                                )
                            }
                        }
                    }
                }
            }

            // Critical errors
            if (debrief.criticalErrors.isNotEmpty()) {
                item {
                    Surface(
                        color = MarchTheme.colors.criticalContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MarchTheme.colors.critical.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Warning, contentDescription = null, tint = MarchTheme.colors.critical, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "HALLAZGOS CRÍTICOS A CORREGIR",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MarchTheme.colors.critical
                                )
                            }
                            debrief.criticalErrors.forEach { err ->
                                Text("• $err", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            // Detailed Answer Breakdown
            items(debrief.answerRecords) { rec ->
                val accent = marchAccentColor(rec.letter)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MarchTheme.colors.border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${rec.victimCallsign} · [${rec.letter.code}] ${rec.letter.shortTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = accent
                            )
                            TacticalBadge(
                                text = if (rec.diagnosisCorrect && rec.interventionCorrect) "CORRECTO" else "REVISAR",
                                accent = if (rec.diagnosisCorrect && rec.interventionCorrect) MarchTheme.colors.success else MarchTheme.colors.warning,
                                containerColor = if (rec.diagnosisCorrect && rec.interventionCorrect) MarchTheme.colors.successContainer else MarchTheme.colors.warningContainer
                            )
                        }
                        Text(
                            text = "Diagnóstico esperado: ${rec.expectedDiagnosis}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Acción clave: ${rec.expectedIntervention}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Auto-generated MIST Radio Handoff Card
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "REPORTE RADIO MIST GENERADO",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = MarchTheme.colors.surfaceElevated,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = debrief.mistReportText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Reporte MIST", debrief.mistReportText))
                                Toast.makeText(context, "Reporte MIST copiado al portapapeles", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("copy_mist_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar Reporte MIST")
                        }
                    }
                }
            }

            // CTAs
            item {
                Button(
                    onClick = onNewCase,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("debrief_new_case_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generar Nuevo Caso", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
