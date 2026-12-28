package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BodyViewSide
import com.example.model.SimulationDecisionStep
import com.example.ui.components.DiagnosisIllustrationCard
import com.example.ui.components.DiagnosisImageDialog
import com.example.ui.components.InteractiveBodyDiagram
import com.example.ui.components.MarchLetterEmblem
import com.example.ui.components.TacticalBadge
import com.example.ui.components.VitalsMonitorStrip
import com.example.ui.components.marchAccentColor
import com.example.ui.components.marchContainerColor
import com.example.ui.components.severityColor
import com.example.ui.theme.MarchTheme
import com.example.viewmodel.ActiveSimulationState

@Composable
fun ActiveSimulationScreen(
    state: ActiveSimulationState,
    onSelectVictim: (Int) -> Unit,
    onSelectStep: (String) -> Unit,
    onSelectDiagnosis: (Int) -> Unit,
    onSelectIntervention: (Int) -> Unit,
    onSubmitDecision: () -> Unit,
    onNextStepOrFinish: () -> Unit,
    onFinishEarly: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val scenario = state.scenario
    val victim = scenario.victims.getOrNull(state.selectedVictimIndex) ?: return
    val currentVitals = state.victimVitalsMap[victim.id] ?: victim.initialVitals
    val activeStep = victim.decisionSteps.find { it.id == state.selectedStepId } ?: victim.decisionSteps.first()
    val answeredRecord = state.answeredRecords[activeStep.id]
    val answeredLettersForVictim = victim.decisionSteps
        .filter { it.id in state.answeredRecords }
        .map { it.letter }
        .toSet()

    val totalSteps = scenario.victims.sumOf { it.decisionSteps.size }
    val doneSteps = state.answeredRecords.size
    val allComplete = doneSteps >= totalSteps

    var bodySide by remember(victim.id) { mutableStateOf(activeStep.region.side) }
    val matchingHotspot = victim.hotspots.find { it.region == activeStep.region && it.letter == activeStep.letter }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sticky Simulation Header
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("sim_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${scenario.code} · ${scenario.carePhase.code}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Avance global: $doneSteps/$totalSteps evaluaciones",
                        style = MaterialTheme.typography.labelSmall,
                        color = MarchTheme.colors.textMuted
                    )
                }
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .padding(end = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onFinishEarly() }
                        .testTag("finish_simulation_button"),
                    color = if (allComplete) MarchTheme.colors.successContainer else MarchTheme.colors.surfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (allComplete) MarchTheme.colors.success else MarchTheme.colors.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flag,
                            contentDescription = "Finalizar",
                            tint = if (allComplete) MarchTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (allComplete) "Informe" else "Cerrar",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (allComplete) MarchTheme.colors.success else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Briefing Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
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
                            TacticalBadge(
                                text = scenario.threatStatus,
                                accent = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                            Text(
                                text = "${scenario.ambientTempC} °C",
                                style = MaterialTheme.typography.labelMedium,
                                color = MarchTheme.colors.aColor
                            )
                        }
                        Text(
                            text = scenario.briefing,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Multi-victim triage selector
            if (scenario.victims.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(scenario.victims) { idx, v ->
                            val selected = idx == state.selectedVictimIndex
                            val vDone = v.decisionSteps.count { it.id in state.answeredRecords }
                            val vTotal = v.decisionSteps.size
                            Surface(
                                modifier = Modifier
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectVictim(idx) }
                                    .testTag("victim_tab_$idx"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MarchTheme.colors.border)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = v.callsign,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$vDone/$vTotal · ${v.triageTag.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = severityColor(v.triageTag)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Victim Header + Live Vitals Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${victim.callsign} · ${victim.roleLabel}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${victim.ageSex} · ${victim.mechanismOfInjury}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MarchTheme.colors.textMuted
                            )
                        }
                        TacticalBadge(
                            text = victim.triageTag.priorityTag,
                            accent = severityColor(victim.triageTag),
                            containerColor = severityColor(victim.triageTag).copy(alpha = 0.14f)
                        )
                    }

                    VitalsMonitorStrip(
                        vitals = currentVitals,
                        elapsedSeconds = state.elapsedSeconds
                    )
                }
            }

            // Interactive Anatomical Body Map
            item {
                InteractiveBodyDiagram(
                    hotspots = victim.hotspots,
                    answeredStepLetters = answeredLettersForVictim,
                    selectedHotspotId = matchingHotspot?.id,
                    viewSide = bodySide,
                    onToggleSide = { bodySide = it },
                    onSelectHotspot = { spot ->
                        val targetStep = victim.decisionSteps.find { it.letter == spot.letter && it.region == spot.region }
                        if (targetStep != null) {
                            onSelectStep(targetStep.id)
                        }
                    }
                )
            }

            // MARCH Step Selector Pills for current victim
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    victim.decisionSteps.forEach { step ->
                        val isSelected = step.id == activeStep.id
                        val isAnswered = step.id in state.answeredRecords
                        val rec = state.answeredRecords[step.id]
                        val accent = marchAccentColor(step.letter)
                        val borderColor = when {
                            isSelected -> accent
                            rec != null && rec.diagnosisCorrect && rec.interventionCorrect -> MarchTheme.colors.success
                            rec != null -> MarchTheme.colors.warning
                            else -> MarchTheme.colors.border
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    bodySide = step.region.side
                                    onSelectStep(step.id)
                                }
                                .testTag("sim_letter_pill_${step.letter.code.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = step.letter.code,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface
                                )
                                if (isAnswered) {
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(
                                        imageVector = if (rec?.interventionCorrect == true) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (rec?.interventionCorrect == true) MarchTheme.colors.success else MarchTheme.colors.warning,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Priority violation warning banner
            if (state.lastWarningMessage != null) {
                item {
                    Surface(
                        color = MarchTheme.colors.warningContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MarchTheme.colors.warning)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = MarchTheme.colors.warning, modifier = Modifier.size(20.dp))
                            Text(
                                text = state.lastWarningMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Active Decision Card (Clinical Presentation + Diagnosis + Intervention)
            item {
                DecisionEvaluationCard(
                    step = activeStep,
                    selectedDiagIdx = answeredRecord?.selectedDiagnosisIndex ?: state.selectedDiagnosisIndex,
                    selectedIntvIdx = answeredRecord?.selectedInterventionIndex ?: state.selectedInterventionIndex,
                    isSubmitted = answeredRecord != null,
                    diagCorrect = answeredRecord?.diagnosisCorrect,
                    intvCorrect = answeredRecord?.interventionCorrect,
                    onSelectDiag = onSelectDiagnosis,
                    onSelectIntv = onSelectIntervention,
                    onSubmit = onSubmitDecision,
                    onNext = onNextStepOrFinish,
                    isLastOverall = allComplete
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DecisionEvaluationCard(
    step: SimulationDecisionStep,
    selectedDiagIdx: Int?,
    selectedIntvIdx: Int?,
    isSubmitted: Boolean,
    diagCorrect: Boolean?,
    intvCorrect: Boolean?,
    onSelectDiag: (Int) -> Unit,
    onSelectIntv: (Int) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    isLastOverall: Boolean
) {
    val accent = marchAccentColor(step.letter)
    val container = marchContainerColor(step.letter)
    val canSubmit = !isSubmitted && selectedDiagIdx != null && selectedIntvIdx != null

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MarchLetterEmblem(letter = step.letter, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${step.letter.title} · ${step.region.label}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Evalúa hallazgos, diagnostica y actúa",
                        style = MaterialTheme.typography.bodySmall,
                        color = accent
                    )
                }
            }

            // Clinical presentation box
            Surface(
                color = container,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "HALLAZGO CLÍNICO OBSERVADO",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = step.clinicalPresentation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Question 1: Diagnosis
            Text(
                text = "A) ${step.diagnosisQuestion}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                step.diagnosisOptions.forEachIndexed { idx, opt ->
                    DecisionOptionRow(
                        text = opt,
                        isSelected = selectedDiagIdx == idx,
                        isSubmitted = isSubmitted,
                        isCorrectOption = idx == step.correctDiagnosisIndex,
                        accent = accent,
                        onClick = { if (!isSubmitted) onSelectDiag(idx) }
                    )
                }
            }

            // Question 2: Intervention
            Text(
                text = "B) ${step.interventionQuestion}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                step.interventionOptions.forEachIndexed { idx, opt ->
                    DecisionOptionRow(
                        text = opt,
                        isSelected = selectedIntvIdx == idx,
                        isSubmitted = isSubmitted,
                        isCorrectOption = idx == step.correctInterventionIndex,
                        accent = accent,
                        onClick = { if (!isSubmitted) onSelectIntv(idx) }
                    )
                }
            }

            // Clinical Rationale after submit
            var showZoomDialog by remember(step.id) { mutableStateOf(false) }
            if (showZoomDialog && step.imageRes != null) {
                DiagnosisImageDialog(
                    imageRes = step.imageRes,
                    title = "${step.letter.title} · ${step.region.label}",
                    subtitle = step.diagnosisOptions[step.correctDiagnosisIndex],
                    accent = accent,
                    onDismiss = { showZoomDialog = false }
                )
            }

            AnimatedVisibility(visible = isSubmitted) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val bothCorrect = (diagCorrect == true) && (intvCorrect == true)
                    if (step.imageRes != null) {
                        DiagnosisIllustrationCard(
                            imageRes = step.imageRes,
                            title = step.diagnosisOptions[step.correctDiagnosisIndex],
                            accent = accent,
                            onExpand = { showZoomDialog = true }
                        )
                    }
                    Surface(
                        color = if (bothCorrect) MarchTheme.colors.successContainer else MarchTheme.colors.warningContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (bothCorrect) MarchTheme.colors.success else MarchTheme.colors.warning
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = when {
                                    bothCorrect -> "EXCELENTE EJECUCIÓN TÁCTICA"
                                    intvCorrect == true -> "INTERVENCIÓN CORRECTA · REVISAR DIAGNÓSTICO"
                                    else -> "ACCIÓN RIESGOSA · REVISIÓN CLÍNICA"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (bothCorrect) MarchTheme.colors.success else MarchTheme.colors.warning,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Diagnóstico: ${step.diagnosisRationale}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Protocolo: ${step.interventionRationale}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Action CTA Button
            if (!isSubmitted) {
                Button(
                    onClick = onSubmit,
                    enabled = canSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_decision_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Ejecutar intervención ${step.letter.code}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("next_step_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLastOverall) MarchTheme.colors.success else MaterialTheme.colorScheme.primary,
                        contentColor = if (isLastOverall) Color.White else MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = if (isLastOverall) "Ver Informe Debrief" else "Siguiente Hallazgo",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DecisionOptionRow(
    text: String,
    isSelected: Boolean,
    isSubmitted: Boolean,
    isCorrectOption: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val bgColor = when {
        isSubmitted && isCorrectOption -> MarchTheme.colors.successContainer
        isSubmitted && isSelected && !isCorrectOption -> MarchTheme.colors.criticalContainer
        isSelected -> accent.copy(alpha = 0.16f)
        else -> MarchTheme.colors.surfaceElevated
    }
    val borderColor = when {
        isSubmitted && isCorrectOption -> MarchTheme.colors.success
        isSubmitted && isSelected && !isCorrectOption -> MarchTheme.colors.critical
        isSelected -> accent
        else -> MarchTheme.colors.border
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = !isSubmitted) { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected || (isSubmitted && isCorrectOption)) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isSubmitted && isCorrectOption) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Correcto", tint = MarchTheme.colors.success, modifier = Modifier.size(18.dp))
            } else if (isSubmitted && isSelected && !isCorrectOption) {
                Icon(Icons.Filled.ErrorOutline, contentDescription = "Incorrecto", tint = MarchTheme.colors.critical, modifier = Modifier.size(18.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
