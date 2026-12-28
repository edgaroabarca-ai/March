package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.BodyViewSide
import com.example.model.InjuryHotspot
import com.example.model.MarchLetter
import com.example.model.SeverityLevel
import com.example.model.VictimVitals
import com.example.ui.theme.MarchTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun marchAccentColor(letter: MarchLetter): Color = when (letter) {
    MarchLetter.M -> MarchTheme.colors.mColor
    MarchLetter.A -> MarchTheme.colors.aColor
    MarchLetter.R -> MarchTheme.colors.rColor
    MarchLetter.C -> MarchTheme.colors.cColor
    MarchLetter.H -> MarchTheme.colors.hColor
}

@Composable
fun marchContainerColor(letter: MarchLetter): Color = when (letter) {
    MarchLetter.M -> MarchTheme.colors.mContainer
    MarchLetter.A -> MarchTheme.colors.aContainer
    MarchLetter.R -> MarchTheme.colors.rContainer
    MarchLetter.C -> MarchTheme.colors.cContainer
    MarchLetter.H -> MarchTheme.colors.hContainer
}

@Composable
fun severityColor(severity: SeverityLevel): Color = when (severity) {
    SeverityLevel.CRITICAL -> MarchTheme.colors.critical
    SeverityLevel.URGENT -> MarchTheme.colors.warning
    SeverityLevel.DELAYED -> MarchTheme.colors.success
}

fun formatDurationSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

@Composable
fun TacticalBadge(
    text: String,
    accent: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MarchLetterEmblem(
    letter: MarchLetter,
    size: Dp = 44.dp,
    isCompleted: Boolean = false
) {
    val accent = marchAccentColor(letter)
    val bg = marchContainerColor(letter)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.code,
            style = MaterialTheme.typography.headlineMedium,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        if (isCompleted) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(MarchTheme.colors.success),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Completado",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun VitalsMonitorStrip(
    vitals: VictimVitals,
    elapsedSeconds: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ecg")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (60000 / vitals.heartRate.coerceIn(55, 165)).coerceIn(450, 1200), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ecgPhase"
    )

    val hrColor = when {
        vitals.heartRate > 120 -> MarchTheme.colors.critical
        vitals.heartRate > 100 -> MarchTheme.colors.warning
        else -> MarchTheme.colors.success
    }
    val spo2Color = when {
        vitals.spO2 < 90 -> MarchTheme.colors.critical
        vitals.spO2 < 94 -> MarchTheme.colors.warning
        else -> MarchTheme.colors.aColor
    }
    val bpColor = when {
        vitals.systolicBP < 90 -> MarchTheme.colors.critical
        vitals.systolicBP < 105 -> MarchTheme.colors.warning
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MarchTheme.colors.border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TELEMETRÍA DE CAMPO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MarchTheme.colors.textMuted
                )
                Text(
                    text = "T+ ${formatDurationSeconds(elapsedSeconds)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Animated ECG Canvas line
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            ) {
                val w = size.width
                val h = size.height
                val midY = h * 0.58f
                val path = Path()
                val samples = 90
                for (i in 0..samples) {
                    val x = (i / samples.toFloat()) * w
                    val norm = ((i / samples.toFloat()) + (1f - phase)) % 1f
                    val beat = when {
                        norm in 0.10f..0.14f -> -h * 0.12f * sin(((norm - 0.10f) / 0.04f) * PI).toFloat()
                        norm in 0.22f..0.25f -> h * 0.16f
                        norm in 0.25f..0.29f -> -h * 0.45f
                        norm in 0.29f..0.33f -> h * 0.28f
                        norm in 0.42f..0.52f -> -h * 0.18f * sin(((norm - 0.42f) / 0.10f) * PI).toFloat()
                        else -> 0f
                    }
                    val y = midY + beat
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = hrColor.copy(alpha = 0.9f),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VitalChip("FC", "${vitals.heartRate}", "lpm", hrColor, Modifier.weight(1f))
                VitalChip("FR", "${vitals.respRate}", "rpm", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                VitalChip("SpO₂", "${vitals.spO2}", "%", spo2Color, Modifier.weight(1f))
                VitalChip("PA", "${vitals.systolicBP}", "mmHg", bpColor, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "AVPU: ${vitals.avpu}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "IS: ${"%.2f".format(vitals.shockIndex)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (vitals.shockIndex >= 1.0f) MarchTheme.colors.critical else MarchTheme.colors.success
                )
            }
        }
    }
}

@Composable
private fun VitalChip(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MarchTheme.colors.surfaceElevated)
            .padding(vertical = 6.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MarchTheme.colors.textMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(text = unit, style = MaterialTheme.typography.labelSmall, color = MarchTheme.colors.textMuted)
    }
}

@Composable
fun InteractiveBodyDiagram(
    hotspots: List<InjuryHotspot>,
    answeredStepLetters: Set<MarchLetter>,
    selectedHotspotId: String?,
    viewSide: BodyViewSide,
    onToggleSide: (BodyViewSide) -> Unit,
    onSelectHotspot: (InjuryHotspot) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse by rememberInfiniteTransition(label = "hotspotPulse").animateFloat(
        initialValue = 0.7f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRadius"
    )

    val visibleHotspots = hotspots.filter { it.region.side == viewSide }
    val silhouetteColor = MarchTheme.colors.surfaceHighest
    val silhouetteStroke = MarchTheme.colors.border
    val gridColor = MarchTheme.colors.borderSubtle.copy(alpha = 0.5f)
    val accentColors = MarchLetter.entries.associateWith { marchAccentColor(it) }
    val successColor = MarchTheme.colors.success

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Side toggle buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            BodyViewSide.entries.forEach { side ->
                val countOnSide = hotspots.count { it.region.side == side }
                val active = side == viewSide
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleSide(side) }
                        .testTag("body_side_${side.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) MaterialTheme.colorScheme.primaryContainer else MarchTheme.colors.surfaceElevated,
                    border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MarchTheme.colors.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = side.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (countOnSide > 0) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(MarchTheme.colors.critical.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$countOnSide",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MarchTheme.colors.critical
                                )
                            }
                        }
                    }
                }
            }
        }

        // Body Diagram Box with clickable overlay buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MarchTheme.colors.border, RoundedCornerShape(16.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f

                // Subtle tactical grid
                val step = 28.dp.toPx()
                var x = step
                while (x < w) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    x += step
                }
                var y = step
                while (y < h) {
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    y += step
                }

                // Human tactical silhouette
                val s = h / 100f
                // Head
                drawCircle(
                    color = silhouetteColor,
                    radius = 7.2f * s,
                    center = Offset(cx, 12.5f * s)
                )
                drawCircle(
                    color = silhouetteStroke,
                    radius = 7.2f * s,
                    center = Offset(cx, 12.5f * s),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                // Neck
                drawRoundRect(
                    color = silhouetteColor,
                    topLeft = Offset(cx - 3.0f * s, 19.2f * s),
                    size = Size(6.0f * s, 5.2f * s),
                    cornerRadius = CornerRadius(2f * s, 2f * s)
                )
                // Torso
                val torsoPath = Path().apply {
                    moveTo(cx - 15.5f * s, 24.5f * s)
                    lineTo(cx + 15.5f * s, 24.5f * s)
                    lineTo(cx + 12.5f * s, 51f * s)
                    lineTo(cx - 12.5f * s, 51f * s)
                    close()
                }
                drawPath(torsoPath, silhouetteColor)
                drawPath(torsoPath, silhouetteStroke, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))

                // Pelvis
                drawRoundRect(
                    color = silhouetteColor,
                    topLeft = Offset(cx - 12.5f * s, 49.5f * s),
                    size = Size(25f * s, 9f * s),
                    cornerRadius = CornerRadius(4f * s, 4f * s)
                )
                drawRoundRect(
                    color = silhouetteStroke,
                    topLeft = Offset(cx - 12.5f * s, 49.5f * s),
                    size = Size(25f * s, 9f * s),
                    cornerRadius = CornerRadius(4f * s, 4f * s),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // Arms
                drawRoundRect(
                    color = silhouetteColor,
                    topLeft = Offset(cx - 24.5f * s, 25.5f * s),
                    size = Size(7.8f * s, 29f * s),
                    cornerRadius = CornerRadius(3.8f * s, 3.8f * s)
                )
                drawRoundRect(
                    color = silhouetteStroke,
                    topLeft = Offset(cx - 24.5f * s, 25.5f * s),
                    size = Size(7.8f * s, 29f * s),
                    cornerRadius = CornerRadius(3.8f * s, 3.8f * s),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawRoundRect(
                    color = silhouetteColor,
                    topLeft = Offset(cx + 16.7f * s, 25.5f * s),
                    size = Size(7.8f * s, 29f * s),
                    cornerRadius = CornerRadius(3.8f * s, 3.8f * s)
                )
                drawRoundRect(
                    color = silhouetteStroke,
                    topLeft = Offset(cx + 16.7f * s, 25.5f * s),
                    size = Size(7.8f * s, 29f * s),
                    cornerRadius = CornerRadius(3.8f * s, 3.8f * s),
                    style = Stroke(width = 1.4.dp.toPx())
                )

                // Legs
                drawRoundRect(
                    color = silhouetteColor,
                    topLeft = Offset(cx - 12f * s, 57.5f * s),
                    size = Size(9.5f * s, 34f * s),
                    cornerRadius = CornerRadius(4.2f * s, 4.2f * s)
                )
                drawRoundRect(
                    color = silhouetteStroke,
                    topLeft = Offset(cx - 12f * s, 57.5f * s),
                    size = Size(9.5f * s, 34f * s),
                    cornerRadius = CornerRadius(4.2f * s, 4.2f * s),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawRoundRect(
                    color = silhouetteColor,
                    topLeft = Offset(cx + 2.5f * s, 57.5f * s),
                    size = Size(9.5f * s, 34f * s),
                    cornerRadius = CornerRadius(4.2f * s, 4.2f * s)
                )
                drawRoundRect(
                    color = silhouetteStroke,
                    topLeft = Offset(cx + 2.5f * s, 57.5f * s),
                    size = Size(9.5f * s, 34f * s),
                    cornerRadius = CornerRadius(4.2f * s, 4.2f * s),
                    style = Stroke(width = 1.4.dp.toPx())
                )

                // Draw pulsing hotspot halos
                visibleHotspots.forEach { spot ->
                    val px = cx + (spot.region.normX - 0.5f) * 2.2f * (h * 0.44f)
                    val py = spot.region.normY * h
                    val isDone = spot.letter in answeredStepLetters
                    val baseColor = if (isDone) successColor else (accentColors[spot.letter] ?: Color.Red)
                    val isSelected = spot.id == selectedHotspotId
                    if (!isDone) {
                        drawCircle(
                            color = baseColor.copy(alpha = 0.28f),
                            radius = (if (isSelected) 20f else 15f) * pulse,
                            center = Offset(px, py)
                        )
                    }
                    drawCircle(
                        color = baseColor,
                        radius = if (isSelected) 11.dp.toPx() else 8.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = if (isSelected) 11.dp.toPx() else 8.dp.toPx(),
                        center = Offset(px, py),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }
            }

            // Side label overlay
            Text(
                text = "VISTA ${viewSide.label.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = MarchTheme.colors.textMuted,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            )

            // Interactive hotspot chip list anchored at bottom of canvas
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                if (visibleHotspots.isEmpty()) {
                    Text(
                        text = "Sin lesiones registradas en vista ${viewSide.label.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MarchTheme.colors.textMuted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    visibleHotspots.forEach { spot ->
                        val isDone = spot.letter in answeredStepLetters
                        val accent = if (isDone) successColor else marchAccentColor(spot.letter)
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectHotspot(spot) }
                                .testTag("hotspot_chip_${spot.letter.code.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = accent.copy(alpha = if (spot.id == selectedHotspotId) 0.25f else 0.14f),
                            border = BorderStroke(if (spot.id == selectedHotspotId) 1.5.dp else 1.dp, accent)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${spot.letter.code} · ${spot.region.label.substringBefore(" ")}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreRingCanvas(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 128.dp
) {
    val ringColor = when {
        score >= 85 -> MarchTheme.colors.success
        score >= 65 -> MarchTheme.colors.warning
        else -> MarchTheme.colors.critical
    }
    val trackColor = MarchTheme.colors.surfaceHighest
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 12.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = (score.coerceIn(0, 100) / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score%",
                style = MaterialTheme.typography.displayMedium,
                color = ringColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "PRECISIÓN",
                style = MaterialTheme.typography.labelSmall,
                color = MarchTheme.colors.textMuted
            )
        }
    }
}

@Composable
fun ShockIndexGauge(
    shockIndex: Float,
    modifier: Modifier = Modifier
) {
    val clamped = shockIndex.coerceIn(0.4f, 1.8f)
    val fraction = (clamped - 0.4f) / 1.4f
    val statusColor = when {
        shockIndex < 0.7f -> MarchTheme.colors.success
        shockIndex < 0.9f -> MarchTheme.colors.aColor
        shockIndex < 1.2f -> MarchTheme.colors.warning
        else -> MarchTheme.colors.critical
    }
    val trackColor = MarchTheme.colors.surfaceHighest

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val stroke = 16.dp.toPx()
        val diameter = (size.height * 1.65f).coerceAtMost(size.width * 0.85f)
        val topLeft = Offset((size.width - diameter) / 2f, size.height - diameter * 0.56f)
        val arcSize = Size(diameter, diameter)

        drawArc(
            color = trackColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawArc(
            color = statusColor,
            startAngle = 180f,
            sweepAngle = 180f * fraction,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // Needle tip dot
        val angleRad = (180f + 180f * fraction) * PI / 180.0
        val center = Offset(topLeft.x + diameter / 2f, topLeft.y + diameter / 2f)
        val radius = diameter / 2f
        val dotCenter = Offset(
            center.x + (radius * cos(angleRad)).toFloat(),
            center.y + (radius * sin(angleRad)).toFloat()
        )
        drawCircle(color = Color.White, radius = 8.dp.toPx(), center = dotCenter)
        drawCircle(color = statusColor, radius = 5.dp.toPx(), center = dotCenter)
    }
}

@Composable
fun QuickStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MarchTheme.colors.border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MarchTheme.colors.textMuted
            )
        }
    }
}

@Composable
fun DiagnosisThumbnail(
    imageRes: Int,
    contentDescription: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
    Box(
        modifier = modifier
            .size(width = 76.dp, height = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0B0F14))
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun DiagnosisIllustrationCard(
    imageRes: Int,
    title: String,
    accent: Color,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0B0F14))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable { onExpand() }
            .testTag("diagnosis_image_card")
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = "Esquema visual: $title",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xD90B0F14))
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ESQUEMA CLÍNICO · TOCA PARA AMPLIAR",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE2E8F0)
                )
                Icon(
                    imageVector = Icons.Filled.ZoomIn,
                    contentDescription = "Ampliar esquema",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun DiagnosisImageDialog(
    imageRes: Int,
    title: String,
    subtitle: String,
    accent: Color,
    onDismiss: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF205080B))
                .clickable { onDismiss() }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0E141B),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f))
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_image_dialog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cerrar imagen",
                                tint = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0B0F14))
                    ) {
                        AsyncImage(
                            model = imageRes,
                            contentDescription = title,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

