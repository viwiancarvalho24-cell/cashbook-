package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.RetroOutline
import com.example.ui.theme.RetroCoral
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.RetroYellow
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Path
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Vibrator
import android.os.VibrationEffect
import kotlin.math.sin

fun playRetroClickSound() {
    Thread {
        try {
            val sampleRate = 8000
            val duration = 0.015 // 15ms click duration
            val numSamples = (duration * sampleRate).toInt()
            val generatedSnd = ByteArray(2 * numSamples)
            var idx = 0
            val freqOfTone = 550.0 // 550Hz crisp tick tone
            for (i in 0 until numSamples) {
                val d = sin(2.0 * Math.PI * i / (sampleRate / freqOfTone))
                val envelope = (numSamples - i).toDouble() / numSamples
                val valSample = (d * 32767 * envelope).toInt().toShort()
                generatedSnd[idx++] = (valSample.toInt() and 0x00ff).toByte()
                generatedSnd[idx++] = ((valSample.toInt() and 0xff00) ushr 8).toByte()
            }
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(generatedSnd.size)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(generatedSnd, 0, generatedSnd.size)
            audioTrack.play()
            Thread.sleep(40)
            audioTrack.stop()
            audioTrack.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }.start()
}

fun playRetroCoinSound() {
    Thread {
        try {
            val sampleRate = 8000
            // Two-tone coin sound: B5 (987.77 Hz) for 50ms, then E6 (1318.51 Hz) for 150ms
            val duration1 = 0.05
            val duration2 = 0.15
            val numSamples1 = (duration1 * sampleRate).toInt()
            val numSamples2 = (duration2 * sampleRate).toInt()
            val totalSamples = numSamples1 + numSamples2
            val generatedSnd = ByteArray(2 * totalSamples)

            var idx = 0
            // Tone 1: B5
            val freqOfTone1 = 987.77
            for (i in 0 until numSamples1) {
                val d = sin(2.0 * Math.PI * i / (sampleRate / freqOfTone1))
                val valSample = (d * 32767).toInt().toShort()
                generatedSnd[idx++] = (valSample.toInt() and 0x00ff).toByte()
                generatedSnd[idx++] = ((valSample.toInt() and 0xff00) ushr 8).toByte()
            }

            // Tone 2: E6
            val freqOfTone2 = 1318.51
            for (i in 0 until numSamples2) {
                val d = sin(2.0 * Math.PI * i / (sampleRate / freqOfTone2))
                val valSample = (d * 32767).toInt().toShort()
                generatedSnd[idx++] = (valSample.toInt() and 0x00ff).toByte()
                generatedSnd[idx++] = ((valSample.toInt() and 0xff00) ushr 8).toByte()
            }

            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(generatedSnd.size)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(generatedSnd, 0, generatedSnd.size)
            audioTrack.play()
            Thread.sleep(250)
            audioTrack.stop()
            audioTrack.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }.start()
}

fun triggerVibration(context: Context, pattern: LongArray = longArrayOf(0, 35)) {
    try {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (pattern.size == 2 && pattern[0] == 0L) {
                    vibrator.vibrate(VibrationEffect.createOneShot(pattern[1], VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                }
            } else {
                @Suppress("DEPRECATION")
                if (pattern.size == 2 && pattern[0] == 0L) {
                    vibrator.vibrate(pattern[1])
                } else {
                    vibrator.vibrate(pattern, -1)
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

// Tactical Click Feedback containing Sound + Vibration
fun triggerClickFeedback(context: Context) {
    playRetroClickSound()
    triggerVibration(context, longArrayOf(0, 30))
}

// Tactile Coin Feedback containing Coin sound + Double Vibration pulse
fun triggerCoinFeedback(context: Context) {
    playRetroCoinSound()
    triggerVibration(context, longArrayOf(0, 40, 60, 40))
}

// Tactile Powerful Haptic Pulse Sequence (Fallback / Global standard)
fun triggerPowerfulHaptic(haptic: HapticFeedback) {
    try {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playRetroClickSound()
    } catch (e: Exception) {
        // Fallback
    }
}

@Composable
fun DoodleCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = RetroOutline,
    shadowColor: Color = RetroOutline,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 6.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier) {
        // 3D Offset Solid Shadow Layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(color = shadowColor, shape = shape)
        )
        // Main Foreground Card Layer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(color = backgroundColor)
                .border(width = borderWidth, color = borderColor, shape = shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable { onClick() }
                    } else {
                        Modifier
                    }
                )
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SpiralNotebookHeader(
    modifier: Modifier = Modifier,
    color: Color = RetroOutline
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(18.dp)
    ) {
        val width = size.width
        val loopCount = 14
        val spacing = width / loopCount

        for (i in 0 until loopCount) {
            val cx = i * spacing + spacing / 2f
            // Draw playful hand-drawn double notebook binding rings
            drawArc(
                color = color,
                startAngle = -210f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(cx - 7.dp.toPx(), -2.dp.toPx()),
                size = Size(14.dp.toPx(), 16.dp.toPx()),
                style = Stroke(width = 2.5.dp.toPx())
            )
            // Little shadow ring accent
            drawArc(
                color = color.copy(alpha = 0.3f),
                startAngle = -210f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(cx - 5.dp.toPx(), 0f),
                size = Size(14.dp.toPx(), 16.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

@Composable
fun NotebookDoodleCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = RetroOutline,
    shadowColor: Color = RetroOutline,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 6.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    DoodleCard(
        modifier = modifier,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        shadowColor = shadowColor,
        borderWidth = borderWidth,
        shadowOffset = shadowOffset,
        shape = shape
    ) {
        // Notebook spirals at the top
        SpiralNotebookHeader(modifier = Modifier.padding(bottom = 8.dp), color = borderColor)
        content()
    }
}

@Composable
fun DoodleHeader(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = RetroOutline,
    fontSize: Int = 22
) {
    Column(modifier = modifier) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Black
            ),
            color = color
        )
        // Playful squiggly-like hand-drawn bottom line
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .padding(top = 2.dp)
        ) {
            drawLine(
                color = color,
                start = Offset(0f, 2.dp.toPx()),
                end = Offset(size.width, 2.dp.toPx()),
                strokeWidth = 3.dp.toPx()
            )
            // Little decorative dot at the end of the line
            drawCircle(
                color = color,
                radius = 3.dp.toPx(),
                center = Offset(size.width - 4.dp.toPx(), 2.dp.toPx())
            )
        }
    }
}

// Custom scribbly double outline border to give buttons/input fields a sketched look
fun Modifier.scribblyBorder(
    color: Color = RetroOutline,
    strokeWidth: Dp = 2.dp,
    cornerRadius: Dp = 12.dp
) = this.then(
    Modifier.drawWithContent {
        drawContent()
        
        val w = size.width
        val h = size.height
        val radiusPx = cornerRadius.toPx()
        val strokePx = strokeWidth.toPx()
        
        // Inner hand-drawn border line (with slight random offset)
        drawRoundRect(
            color = color,
            topLeft = Offset(1f, 1f),
            size = Size(w - 2f, h - 2f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radiusPx),
            style = Stroke(width = strokePx)
        )
        
        // Outer hand-drawn border line (slightly offset and looser, creating that sketch overlap)
        drawRoundRect(
            color = color.copy(alpha = 0.75f),
            topLeft = Offset(-1f, -0.5f),
            size = Size(w + 1f, h + 0.5f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radiusPx + 1.dp.toPx()),
            style = Stroke(width = strokePx * 0.85f)
        )
    }
)

@Composable
fun ScribbleHighlight(
    modifier: Modifier = Modifier,
    highlightColor: Color = Color(0xFFD4FF44), // Neon highlighter green-yellow like "Scribble" reference image
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val path = Path()
            
            // Draw an organic, slightly wobbly brush stroke background path
            path.moveTo(0f, h * 0.75f)
            path.quadraticTo(w * 0.25f, h * 0.55f, w * 0.5f, h * 0.8f)
            path.quadraticTo(w * 0.75f, h * 0.62f, w, h * 0.85f)
            path.lineTo(w, h * 0.2f)
            path.quadraticTo(w * 0.75f, h * 0.42f, w * 0.5f, h * 0.15f)
            path.quadraticTo(w * 0.25f, h * 0.38f, 0f, h * 0.1f)
            path.close()
            
            drawPath(
                path = path,
                color = highlightColor
            )
        }
        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
            content()
        }
    }
}

@Composable
fun ScribbleLineUnder(
    modifier: Modifier = Modifier,
    color: Color = RetroOutline,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val px = strokeWidth.toPx()
        val path = Path()
        
        // Draw 3 back-and-forth overlapping quick pen strokes to form a scribble marker line under text
        path.moveTo(0f, h * 0.45f)
        path.quadraticTo(w * 0.3f, h * 0.2f, w * 0.6f, h * 0.6f)
        path.quadraticTo(w * 0.85f, h * 0.8f, w, h * 0.35f)
        
        path.moveTo(2.dp.toPx(), h * 0.55f)
        path.quadraticTo(w * 0.25f, h * 0.75f, w * 0.55f, h * 0.35f)
        path.quadraticTo(w * 0.8f, h * 0.15f, w - 2.dp.toPx(), h * 0.5f)
        
        path.moveTo(w * 0.1f, h * 0.5f)
        path.quadraticTo(w * 0.45f, h * 0.3f, w * 0.9f, h * 0.65f)
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = px)
        )
    }
}

@Composable
fun HandDrawnStar(
    modifier: Modifier = Modifier,
    color: Color = RetroOutline,
    strokeWidth: Dp = 2.2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val px = strokeWidth.toPx()
        val path = Path()
        
        val cx = w / 2f
        val cy = h / 2f
        val r = kotlin.math.min(w, h) / 2f
        
        // Sketchy star (144 degree star-polygon path)
        for (i in 0..5) {
            val angle = Math.toRadians((i * 144 - 90).toDouble())
            val x = cx + r * kotlin.math.cos(angle).toFloat()
            val y = cy + r * kotlin.math.sin(angle).toFloat()
            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        path.close()
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = px)
        )
    }
}

@Composable
fun HandDrawnHeart(
    modifier: Modifier = Modifier,
    color: Color = RetroCoral,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val px = strokeWidth.toPx()
        val path = Path()
        
        // Sketchy heart loop
        path.moveTo(w * 0.5f, h * 0.25f)
        path.cubicTo(w * 0.15f, h * -0.05f, -w * 0.05f, h * 0.4f, w * 0.5f, h * 0.88f)
        path.cubicTo(w * 1.05f, h * 0.4f, w * 0.85f, h * -0.05f, w * 0.5f, h * 0.25f)
        
        // Slightly offset second line to look sketched
        path.moveTo(w * 0.5f, h * 0.28f)
        path.cubicTo(w * 0.18f, h * 0.02f, 2f.dp.toPx(), h * 0.42f, w * 0.5f, h * 0.85f)
        path.cubicTo(w - 2f.dp.toPx(), h * 0.42f, w * 0.82f, h * 0.02f, w * 0.5f, h * 0.28f)
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = px)
        )
    }
}

@Composable
fun HandDrawnSmiley(
    modifier: Modifier = Modifier,
    color: Color = RetroOutline,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val px = strokeWidth.toPx()
        
        // Imperfect sketchy circle
        drawArc(
            color = color,
            startAngle = 15f,
            sweepAngle = 345f,
            useCenter = false,
            style = Stroke(width = px)
        )
        // Hand-drawn eyes
        drawCircle(
            color = color,
            radius = 2.5.dp.toPx(),
            center = Offset(w * 0.33f, h * 0.38f)
        )
        drawCircle(
            color = color,
            radius = 2.5.dp.toPx(),
            center = Offset(w * 0.67f, h * 0.38f)
        )
        // Cute uneven smile
        drawArc(
            color = color,
            startAngle = 25f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(w * 0.24f, h * 0.32f),
            size = Size(w * 0.52f, h * 0.44f),
            style = Stroke(width = px * 1.3f)
        )
    }
}

@Composable
fun HandDrawnCurlyLoop(
    modifier: Modifier = Modifier,
    color: Color = RetroOutline,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val px = strokeWidth.toPx()
        val path = Path()
        
        // Elegant sketchy swirl doodle (recreates the loop design in mockups)
        path.moveTo(2f.dp.toPx(), h * 0.5f)
        path.cubicTo(w * 0.35f, h * 0.05f, w * 0.55f, h * 0.05f, w * 0.35f, h * 0.55f)
        path.cubicTo(w * 0.15f, h * 0.95f, w * 0.65f, h * 0.95f, w * 0.65f, h * 0.45f)
        path.cubicTo(w * 0.65f, h * 0.05f, w * 0.95f, h * 0.05f, w * 0.85f, h * 0.55f)
        path.cubicTo(w * 0.75f, h * 0.95f, w, h * 0.95f, w - 2f.dp.toPx(), h * 0.65f)
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = px)
        )
    }
}

