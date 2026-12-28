package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MarchProtocolsRepository
import com.example.model.MarchLetter
import com.example.model.QuickMatrixItem
import com.example.model.TourniquetEntry
import com.example.ui.components.DiagnosisIllustrationCard
import com.example.ui.components.DiagnosisImageDialog
import com.example.ui.components.ShockIndexGauge
import com.example.ui.components.TacticalBadge
import com.example.ui.components.formatDurationSeconds
import com.example.ui.components.marchAccentColor
import com.example.ui.components.marchContainerColor
import com.example.ui.components.severityColor
import com.example.ui.theme.MarchTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FieldToolsScreen(
    tourniquets: List<TourniquetEntry>,
    nowMillis: Long,
    onAddTourniquet: (String, String, String) -> Unit,
    onToggleReassessed: (String) -> Unit,
    onToggleRemoved: (String) -> Unit,
    onDeleteTourniquet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_field_kit) else null

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Text(
                    text = "HERRAMIENTAS DE CAMPO",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { positions ->
                        SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    listOf("Torniquete", "Shock", "MIST", "Matriz").forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            modifier = Modifier.testTag("tools_tab_$idx"),
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    color = if (selectedTab == idx) MaterialTheme.colorScheme.primary else MarchTheme.colors.textMuted
                                )
                            }
                        )
                    }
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
            // IFAK Banner on first tab
            if (selectedTab == 0) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7f)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = R.drawable.img_field_kit,
                            contentDescription = stringResource(R.string.cd_field_kit),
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
                                        listOf(Color(0xE80B0F14), Color(0x880B0F14), Color(0x220B0F14))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            TacticalBadge(
                                text = "CONTROL DE TIEMPO CAT / SOF-T",
                                accent = Color(0xFFEF4444),
                                containerColor = Color(0xCC361215)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Registro Multi-Víctima",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Alerta visual automática a los 90 y 120 minutos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDDE3EA)
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                // TAB 0: Tourniquet Live Multi-Victim Timer
                0 -> {
                    item {
                        AddTourniquetCard(onAdd = onAddTourniquet)
                    }
                    if (tourniquets.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MarchTheme.colors.border)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = MarchTheme.colors.textMuted,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "Sin torniquetes activos",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Registra un torniquete aquí o aplica uno durante una simulación para iniciar su cronómetro.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MarchTheme.colors.textMuted
                                    )
                                }
                            }
                        }
                    } else {
                        items(tourniquets, key = { it.id }) { tq ->
                            TourniquetItemCard(
                                entry = tq,
                                nowMillis = nowMillis,
                                onToggleReassessed = { onToggleReassessed(tq.id) },
                                onToggleRemoved = { onToggleRemoved(tq.id) },
                                onDelete = { onDeleteTourniquet(tq.id) }
                            )
                        }
                    }
                }

                // TAB 1: Shock Index Calculator
                1 -> {
                    item { ShockIndexCalculatorCard() }
                }

                // TAB 2: MIST Radio Report Generator
                2 -> {
                    item { MistGeneratorCard() }
                }

                // TAB 3: Quick Symptom-Diagnosis Matrix
                3 -> {
                    item { QuickMatrixSection() }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddTourniquetCard(onAdd: (String, String, String) -> Unit) {
    var victim by rememberSaveable { mutableStateOf("") }
    var limb by rememberSaveable { mutableStateOf("Muslo derecho") }
    var note by rememberSaveable { mutableStateOf("") }

    val quickLimbs = listOf("Muslo derecho", "Muslo izquierdo", "Brazo derecho", "Brazo izquierdo")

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
                text = "NUEVO REGISTRO DE TORNIQUETE",
                style = MaterialTheme.typography.labelMedium,
                color = MarchTheme.colors.textMuted
            )
            OutlinedTextField(
                value = victim,
                onValueChange = { victim = it },
                label = { Text("Indicativo / Víctima") },
                placeholder = { Text("Ej. ALPHA-1") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tq_victim_input")
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickLimbs.forEach { option ->
                    val sel = option == limb
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { limb = option },
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) MarchTheme.colors.mContainer else MarchTheme.colors.surfaceElevated,
                        border = BorderStroke(1.dp, if (sel) MarchTheme.colors.mColor else MarchTheme.colors.border)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (sel) MarchTheme.colors.mColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Nota rápida (opcional)") },
                placeholder = { Text("Ej. 1 CAT sobre uniforme en CUF") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onAdd(victim, limb, note)
                    victim = ""
                    note = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("add_tourniquet_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Iniciar cronómetro de torniquete", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TourniquetItemCard(
    entry: TourniquetEntry,
    nowMillis: Long,
    onToggleReassessed: () -> Unit,
    onToggleRemoved: () -> Unit,
    onDelete: () -> Unit
) {
    val elapsedSec = ((nowMillis - entry.appliedAtMillis) / 1000L).toInt().coerceAtLeast(0)
    val mins = elapsedSec / 60
    val statusColor = when {
        entry.isRemovedByMedical -> MarchTheme.colors.success
        mins >= 120 -> MarchTheme.colors.critical
        mins >= 90 -> MarchTheme.colors.warning
        else -> MarchTheme.colors.mColor
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.victimLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(entry.limbLocation, style = MaterialTheme.typography.bodySmall, color = MarchTheme.colors.textMuted)
                }
                Text(
                    text = formatDurationSeconds(elapsedSec),
                    style = MaterialTheme.typography.headlineLarge,
                    color = statusColor
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar registro", tint = MarchTheme.colors.textMuted)
                }
            }
            if (entry.note.isNotBlank()) {
                Text(entry.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onToggleReassessed,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (entry.isReassessed) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MarchTheme.colors.success, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(if (entry.isReassessed) "Reevaluado" else "Reevaluar", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onToggleRemoved,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (entry.isRemovedByMedical) "Retirado" else "Conversión", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ShockIndexCalculatorCard() {
    var hr by rememberSaveable { mutableFloatStateOf(115f) }
    var sbp by rememberSaveable { mutableFloatStateOf(95f) }
    val index = hr / sbp.coerceAtLeast(40f)

    val (label, color, guidance) = when {
        index < 0.7f -> Triple("NORMAL / COMPENSADO", MarchTheme.colors.success, "Perfusión adecuada en reposo. Mantener reevaluación cada 15 min.")
        index < 0.9f -> Triple("ALERTA TEMPRANA", MarchTheme.colors.aColor, "Posible pérdida leve de volumen. Buscar hemorragia oculta y prevenir hipotermia.")
        index < 1.2f -> Triple("SHOCK MODERADO", MarchTheme.colors.warning, "Taquicardia desproporcionada. Reevaluar torniquetes, preparar evacuación prioritaria y considerar TXA.")
        else -> Triple("SHOCK SEVERO DESCOMPENSADO", MarchTheme.colors.critical, "Riesgo vital inmediato. Control quirúrgico urgente, estabilización pélvica y sangre total/reanimación.")
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MarchTheme.colors.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ÍNDICE DE SHOCK (FC ÷ PA SISTÓLICA)",
                style = MaterialTheme.typography.labelMedium,
                color = MarchTheme.colors.textMuted
            )
            ShockIndexGauge(shockIndex = index)
            Text(
                text = "%.2f".format(index),
                style = MaterialTheme.typography.displayMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
            TacticalBadge(text = label, accent = color, containerColor = color.copy(alpha = 0.14f))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Frecuencia Cardíaca", style = MaterialTheme.typography.titleSmall)
                    Text("${hr.toInt()} lpm", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = hr,
                    onValueChange = { hr = it },
                    valueRange = 50f..170f,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("PA Sistólica", style = MaterialTheme.typography.titleSmall)
                    Text("${sbp.toInt()} mmHg", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = sbp,
                    onValueChange = { sbp = it },
                    valueRange = 50f..160f,
                    colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color)
                )
            }

            Surface(
                color = color.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
            ) {
                Text(
                    text = guidance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun MistGeneratorCard() {
    val context = LocalContext.current
    var mechanism by rememberSaveable { mutableStateOf("Proyectil de arma de fuego") }
    var injuries by rememberSaveable { mutableStateOf("Hemorragia muslo der. + herida torácica izq.") }
    var signs by rememberSaveable { mutableStateOf("FC 122, FR 28, SpO₂ 88%, PA 86/55, AVPU V") }
    var treatments by rememberSaveable { mutableStateOf("CAT muslo der. 16:30, sello torácico ventilado, HPMK") }

    val script = """
        REPORTE RADIO MIST
        M (Mecanismo): $mechanism
        I (Lesiones): $injuries
        S (Signos/Síntomas): $signs
        T (Tratamientos): $treatments
    """.trimIndent()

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
                text = "CONSTRUCTOR RÁPIDO M·I·S·T",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(value = mechanism, onValueChange = { mechanism = it }, label = { Text("M — Mecanismo de lesión") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = injuries, onValueChange = { injuries = it }, label = { Text("I — Lesiones identificadas") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = signs, onValueChange = { signs = it }, label = { Text("S — Signos y vitales") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = treatments, onValueChange = { treatments = it }, label = { Text("T — Tratamientos y hora") }, modifier = Modifier.fillMaxWidth())

            Surface(
                color = MarchTheme.colors.surfaceElevated,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = script,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Button(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Reporte MIST", script))
                    Toast.makeText(context, "Script MIST copiado", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("tools_copy_mist_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copiar para transmisión por radio")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickMatrixSection() {
    var selectedFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var zoomedItem by remember { mutableStateOf<QuickMatrixItem?>(null) }
    val items = MarchProtocolsRepository.quickMatrix.filter {
        selectedFilter == null || it.letter.code == selectedFilter
    }

    val activeZoom = zoomedItem
    if (activeZoom != null && activeZoom.imageRes != null) {
        DiagnosisImageDialog(
            imageRes = activeZoom.imageRes,
            title = activeZoom.diagnosis,
            subtitle = "${activeZoom.letter.code} · ${activeZoom.regionGroup} · ${activeZoom.severity.priorityTag}",
            accent = marchAccentColor(activeZoom.letter),
            onDismiss = { zoomedItem = null }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "FILTRAR POR LETRA MARCH",
            style = MaterialTheme.typography.labelMedium,
            color = MarchTheme.colors.textMuted
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(null to "Todas").plus(MarchLetter.entries.map { it.code to it.code }).forEach { (code, label) ->
                val sel = selectedFilter == code
                val accent = if (code != null) marchAccentColor(MarchLetter.valueOf(code)) else MaterialTheme.colorScheme.primary
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedFilter = code },
                    shape = RoundedCornerShape(10.dp),
                    color = if (sel) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (sel) accent else MarchTheme.colors.border)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(label, style = MaterialTheme.typography.titleSmall, color = if (sel) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items.forEach { row ->
            val accent = marchAccentColor(row.letter)
            val container = marchContainerColor(row.letter)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MarchTheme.colors.border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TacticalBadge(text = "${row.letter.code} · ${row.regionGroup}", accent = accent, containerColor = container)
                        TacticalBadge(
                            text = row.severity.label.uppercase(),
                            accent = severityColor(row.severity),
                            containerColor = severityColor(row.severity).copy(alpha = 0.14f)
                        )
                    }
                    if (row.imageRes != null) {
                        DiagnosisIllustrationCard(
                            imageRes = row.imageRes,
                            title = row.diagnosis,
                            accent = accent,
                            onExpand = { zoomedItem = row }
                        )
                    }
                    Text(row.symptom, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("Dx: ${row.diagnosis}", style = MaterialTheme.typography.bodySmall, color = accent, fontWeight = FontWeight.Medium)
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = MarchTheme.colors.success, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                        Text(row.action, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
