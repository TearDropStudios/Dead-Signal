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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RadioBand
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OscilloscopePanel(
    band: RadioBand,
    frequency: Float,
    signalStrength: Float,
    isLocked: Boolean,
    isMuted: Boolean,
    isPowered: Boolean,
    discoveredFreqs: List<Float>,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "oscilloscope_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val waveColor = when {
        !isPowered -> MaterialTheme.colorScheme.outlineVariant
        isLocked -> MaterialTheme.colorScheme.secondary
        signalStrength >= 0.72f -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
    }

    val freqText = if (band == RadioBand.FM) "%.1f".format(frequency) else "%.2f".format(frequency)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val markerColor = MaterialTheme.colorScheme.secondary
    val bgTop = MaterialTheme.colorScheme.background
    val bgBottom = MaterialTheme.colorScheme.surfaceContainerLowest

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = if (isLocked) 1.5.dp else 1.dp,
            color = if (isLocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Frequency digital readout row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${band.label} EMERGENCY TUNER",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = freqText,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 38.sp,
                                letterSpacing = 2.sp
                            ),
                            color = waveColor
                        )
                        Text(
                            text = band.unit,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // Signal Strength Meter Chip
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = when {
                            !isPowered -> "NO CHARGE"
                            isMuted -> "SPEAKER MUTED"
                            isLocked -> "CARRIER LOCKED"
                            signalStrength >= 0.72f -> "SIGNAL FOUND"
                            signalStrength >= 0.35f -> "WEAK ECHO"
                            else -> "STATIC FLOOR"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isLocked -> MaterialTheme.colorScheme.secondary
                            signalStrength >= 0.72f -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = "S-${(signalStrength * 100).toInt()}%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = waveColor
                    )
                }
            }

            // Live Phosphor Waveform Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .background(Color(0xFF06090A), RoundedCornerShape(6.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cy = h / 2f

                    // Subtle CRT graticule grid
                    val cols = 8
                    val rows = 4
                    for (i in 1 until cols) {
                        val x = w * i / cols
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }
                    for (j in 1 until rows) {
                        val y = h * j / rows
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    }

                    // Horizontal scanline feel
                    var sy = 0f
                    while (sy < h) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.025f),
                            start = Offset(0f, sy),
                            end = Offset(w, sy),
                            strokeWidth = 1f
                        )
                        sy += 6f
                    }

                    // Waveform path
                    val path = Path()
                    val steps = 96
                    val clarity = if (isPowered) signalStrength.coerceIn(0.08f, 1f) else 0.02f
                    val amp = h * (0.14f + clarity * 0.24f)

                    for (i in 0..steps) {
                        val t = i / steps.toFloat()
                        val x = t * w
                        val harmonic = sin(t * 2f * PI * (3f + clarity * 2f) + phase * (if (isLocked) 2f else 1f)).toFloat()
                        val staticHash = if (isLocked) 0f else {
                            val seed = t * 57f + phase * 11f
                            (sin(seed * 3.1f) * cos(seed * 7.3f)) * (1f - clarity) * 0.85f
                        }
                        val env = sin(t * PI).toFloat() // taper ends softly
                        val y = cy + (harmonic * clarity + staticHash) * amp * (0.25f + 0.75f * env)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    // Outer soft phosphor glow
                    drawPath(
                        path = path,
                        color = waveColor.copy(alpha = 0.28f),
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )
                    // Sharp center beam
                    drawPath(
                        path = path,
                        color = waveColor,
                        style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                    )
                }
            }

            // Frequency Ruler Scale with discovered station ticks
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
            ) {
                val w = size.width
                val h = size.height
                val tickCount = 40
                for (i in 0..tickCount) {
                    val x = w * i / tickCount
                    val tall = i % 5 == 0
                    drawLine(
                        color = if (tall) gridColor.copy(alpha = 0.9f) else gridColor,
                        start = Offset(x, if (tall) 2f else h * 0.45f),
                        end = Offset(x, h - 2f),
                        strokeWidth = if (tall) 2f else 1f
                    )
                }

                // Discovered frequency markers
                discoveredFreqs.forEach { df ->
                    val frac = ((df - band.minFreq) / (band.maxFreq - band.minFreq)).coerceIn(0f, 1f)
                    drawCircle(
                        color = markerColor,
                        radius = 4.dp.toPx(),
                        center = Offset(frac * w, h * 0.35f)
                    )
                }

                // Current tuning needle
                val pos = ((frequency - band.minFreq) / (band.maxFreq - band.minFreq)).coerceIn(0f, 1f)
                val nx = pos * w
                drawLine(
                    color = waveColor,
                    start = Offset(nx, 0f),
                    end = Offset(nx, h),
                    strokeWidth = 3.5f
                )
            }
        }
    }
}
