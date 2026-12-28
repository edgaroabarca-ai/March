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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.MarchProtocolsRepository
import com.example.model.CarePhase
import com.example.model.DiagnosticFinding
import com.example.model.MarchLetter
import com.example.model.ProtocolStep
import com.example.model.QuickCheckQuestion
import com.example.ui.components.DiagnosisIllustrationCard
import com.example.ui.components.DiagnosisImageDialog
import com.example.ui.components.DiagnosisThumbnail
import com.example.ui.components.MarchLetterEmblem
import com.example.ui.components.TacticalBadge
import com.example.ui.components.marchAccentColor
import com.example.ui.components.marchContainerColor
import com.example.ui.components.severityColor
import com.example.ui.theme.MarchTheme

@Composable
fun LetterDetailScreen(
    letter: MarchLetter,
    activeCarePhase: CarePhase,
    completedSteps: Set<String>,
    quickCheckAnswers: Map<String, Int>,
    onToggleStep: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onSelectCarePhase: (CarePhase) -> Unit,
    onAnswerQuickCheck: (String, Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val protocol = remember(letter) { MarchProtocolsRepository.getProtocol(letter) }
    val accent = marchAccentColor(letter)
    val container = marchContainerColor(letter)
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedFindingId by rememberSaveable { mutableStateOf(protocol.findings.firstOrNull()?.id) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sticky Tactical Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("letter_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    MarchLetterEmblem(letter = letter, size = 40.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = protocol.letter.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = protocol.letter.englishRef.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    IconButton(
                        onClick = onResetChecklist,
                        modifier = Modifier.testTag("reset_checklist_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Reiniciar lista",
                            tint = MarchTheme.colors.textMuted
                        )
                    }
                }

                // Sub-tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = accent,
                    indicator = { tabPositions ->
                        SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = accent
                        )
                    }
                ) {
                    listOf("¿Qué hacer?", "Diagnóstico", "Práctica").forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            modifier = Modifier.testTag("letter_tab_$idx"),
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selectedTab == idx) accent else MarchTheme.colors.textMuted
                                )
                            }
                        )
                    }
                }
            }
        }

        // Scrollable Content
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                // TAB 0: Interactive Step-by-Step Protocol Checklist
                0 -> {
                    item {
                        Surface(
                            color = container,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = protocol.tagline,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accent
                                )
                                Text(
                                    text = protocol.phaseGuidance[activeCarePhase].orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CarePhase.entries.forEach { phase ->
                                        val isSel = phase == activeCarePhase
                                        Surface(
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onSelectCarePhase(phase) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSel) accent else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                                            border = BorderStroke(1.dp, if (isSel) accent else MarchTheme.colors.border)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = phase.code,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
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
                            text = "ACCIONES INTERACTIVAS (${activeCarePhase.label.uppercase()})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MarchTheme.colors.textMuted
                        )
                    }

                    items(protocol.steps, key = { it.id }) { step ->
                        val appliesToPhase = activeCarePhase in step.phases
                        InteractiveProtocolStepCard(
                            step = step,
                            accent = accent,
                            isChecked = step.id in completedSteps,
                            appliesToPhase = appliesToPhase,
                            onToggle = { onToggleStep(step.id) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "EQUIPO TÁCTICO Y COLOCACIÓN",
                            style = MaterialTheme.typography.labelMedium,
                            color = MarchTheme.colors.textMuted
                        )
                    }

                    items(protocol.equipment) { eq ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MarchTheme.colors.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(container),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MedicalServices,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = eq.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = eq.usageNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Regla: ${eq.placementRule}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = accent,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            color = MarchTheme.colors.criticalContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MarchTheme.colors.critical.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = MarchTheme.colors.critical,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "ERRORES CRÍTICOS A EVITAR",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MarchTheme.colors.critical
                                    )
                                }
                                protocol.criticalErrors.forEach { err ->
                                    Text(
                                        text = "• $err",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // TAB 1: Interactive Victim Diagnosis Differential Selector
                1 -> {
                    item {
                        Text(
                            text = "SELECCIONA EL HALLAZGO OBSERVADO EN LA VÍCTIMA",
                            style = MaterialTheme.typography.labelMedium,
                            color = MarchTheme.colors.textMuted
                        )
                    }

                    items(protocol.findings, key = { it.id }) { finding ->
                        val isSelected = finding.id == selectedFindingId
                        FindingSelectorCard(
                            finding = finding,
                            accent = accent,
                            isSelected = isSelected,
                            onClick = { selectedFindingId = finding.id }
                        )
                    }

                    val activeFinding = protocol.findings.find { it.id == selectedFindingId }
                    if (activeFinding != null) {
                        item {
                            DiagnosticDetailPanel(finding = activeFinding, accent = accent)
                        }
                    }
                }

                // TAB 2: Quick Tactical Self-Check Micro-Drills
                2 -> {
                    item {
                        Text(
                            text = "CHEQUEO RÁPIDO DE RETENCIÓN (${protocol.quickChecks.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MarchTheme.colors.textMuted
                        )
                    }

                    items(protocol.quickChecks, key = { it.id }) { q ->
                        QuickCheckCard(
                            question = q,
                            selectedIndex = quickCheckAnswers[q.id],
                            accent = accent,
                            onSelect = { optIdx -> onAnswerQuickCheck(q.id, optIdx) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun InteractiveProtocolStepCard(
    step: ProtocolStep,
    accent: Color,
    isChecked: Boolean,
    appliesToPhase: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onToggle() }
            .testTag("step_check_${step.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isChecked) MarchTheme.colors.successContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isChecked -> MarchTheme.colors.success.copy(alpha = 0.6f)
                step.isCritical && appliesToPhase -> accent.copy(alpha = 0.6f)
                else -> MarchTheme.colors.border
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MarchTheme.colors.success,
                    uncheckedColor = accent
                )
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (appliesToPhase) MaterialTheme.colorScheme.onSurface else MarchTheme.colors.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                    if (step.isCritical && appliesToPhase) {
                        TacticalBadge(
                            text = "CRÍTICO",
                            accent = accent,
                            containerColor = accent.copy(alpha = 0.14f)
                        )
                    } else if (!appliesToPhase) {
                        TacticalBadge(
                            text = "FASE POSTERIOR",
                            accent = MarchTheme.colors.textMuted,
                            containerColor = MarchTheme.colors.surfaceElevated
                        )
                    }
                }
                Text(
                    text = step.instruction,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (appliesToPhase) MaterialTheme.colorScheme.onSurfaceVariant else MarchTheme.colors.textMuted
                )
                Text(
                    text = "Tip táctico: ${step.detailTip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isChecked) MarchTheme.colors.success else accent
                )
            }
        }
    }
}

@Composable
private fun FindingSelectorCard(
    finding: DiagnosticFinding,
    accent: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val sevColor = severityColor(finding.severity)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("finding_card_${finding.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accent else MarchTheme.colors.border)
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
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) accent else MarchTheme.colors.surfaceHighest),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            if (finding.imageRes != null) {
                DiagnosisThumbnail(
                    imageRes = finding.imageRes,
                    contentDescription = finding.probableDiagnosis,
                    accent = if (isSelected) accent else sevColor
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = finding.signLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${finding.bodyRegionHint} · ${finding.severity.priorityTag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = sevColor
                )
            }
        }
    }
}

@Composable
private fun DiagnosticDetailPanel(finding: DiagnosticFinding, accent: Color) {
    val sevColor = severityColor(finding.severity)
    var showZoomDialog by remember { mutableStateOf(false) }

    if (showZoomDialog && finding.imageRes != null) {
        DiagnosisImageDialog(
            imageRes = finding.imageRes,
            title = finding.probableDiagnosis,
            subtitle = "${finding.bodyRegionHint} · ${finding.severity.priorityTag}",
            accent = accent,
            onDismiss = { showZoomDialog = false }
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, sevColor.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DIAGNÓSTICO PROBABLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = sevColor
                )
                TacticalBadge(
                    text = finding.severity.priorityTag,
                    accent = sevColor,
                    containerColor = sevColor.copy(alpha = 0.14f)
                )
            }
            Text(
                text = finding.probableDiagnosis,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (finding.imageRes != null) {
                DiagnosisIllustrationCard(
                    imageRes = finding.imageRes,
                    title = finding.probableDiagnosis,
                    accent = accent,
                    onExpand = { showZoomDialog = true }
                )
            }

            DiagnosticActionRow("1ª LÍNEA INMEDIATA", finding.immediateAction, accent)
            DiagnosticActionRow("2º PASO / SEGUIMIENTO", finding.secondaryAction, MarchTheme.colors.success)
            DiagnosticActionRow("NO HACER / CONTRAINDICADO", finding.contraindication, MarchTheme.colors.critical)
        }
    }
}

@Composable
private fun DiagnosticActionRow(title: String, body: String, color: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        Text(text = body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun QuickCheckCard(
    question: QuickCheckQuestion,
    selectedIndex: Int?,
    accent: Color,
    onSelect: (Int) -> Unit
) {
    val answered = selectedIndex != null
    val isCorrect = selectedIndex == question.correctIndex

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
                text = question.prompt,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            question.options.forEachIndexed { idx, opt ->
                val isSelected = selectedIndex == idx
                val optColor = when {
                    !answered -> MarchTheme.colors.border
                    idx == question.correctIndex -> MarchTheme.colors.success
                    isSelected -> MarchTheme.colors.critical
                    else -> MarchTheme.colors.borderSubtle
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(idx) },
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        answered && idx == question.correctIndex -> MarchTheme.colors.successContainer
                        answered && isSelected -> MarchTheme.colors.criticalContainer
                        isSelected -> accent.copy(alpha = 0.14f)
                        else -> MarchTheme.colors.surfaceElevated
                    },
                    border = BorderStroke(1.dp, optColor)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (answered && idx == question.correctIndex) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = "Correcto", tint = MarchTheme.colors.success, modifier = Modifier.size(18.dp))
                        } else if (answered && isSelected) {
                            Icon(Icons.Outlined.ErrorOutline, contentDescription = "Incorrecto", tint = MarchTheme.colors.critical, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            AnimatedVisibility(visible = answered) {
                Surface(
                    color = if (isCorrect) MarchTheme.colors.successContainer else MarchTheme.colors.warningContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (isCorrect) "Correcto: ${question.rationale}" else "Revisa: ${question.rationale}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
