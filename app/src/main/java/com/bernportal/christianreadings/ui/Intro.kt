package com.bernportal.christianreadings.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernportal.christianreadings.R
import com.bernportal.christianreadings.engine.Zodiac
import kotlin.math.*
import kotlin.random.Random

/** Soft synthesized ambient pad (no audio files bundled). */
object Ambient {
    private var track: AudioTrack? = null
    fun start() {
        if (track != null) return
        runCatching {
            val rate = 22050; val secs = 8
            val n = rate * secs
            val buf = ShortArray(n)
            val freqs = doubleArrayOf(110.0, 164.81, 220.0, 277.18, 329.63)
            for (i in 0 until n) {
                val t = i.toDouble() / rate
                var v = 0.0
                freqs.forEachIndexed { k, f -> v += sin(2 * PI * f * t) * (0.5 + 0.5 * sin(2 * PI * (0.05 + k * 0.02) * t)) }
                val env = min(1.0, min(t, secs - t) / 1.5)
                buf[i] = (v / freqs.size * 0.18 * env * Short.MAX_VALUE).toInt().toShort()
            }
            val tr = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(n * 2).setTransferMode(AudioTrack.MODE_STATIC).build()
            tr.write(buf, 0, n)
            tr.setLoopPoints(0, n, -1)
            tr.play()
            track = tr
        }
    }
    fun stop() { runCatching { track?.stop(); track?.release() }; track = null }
}

@Composable
fun IntroScreen(sound: Boolean, rich: Boolean, onDone: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val total = 11000
    LaunchedEffect(Unit) {
        if (sound) Ambient.start()
        progress.animateTo(1f, tween(total, easing = LinearEasing))
        Ambient.stop(); onDone()
    }
    DisposableEffect(Unit) { onDispose { Ambient.stop() } }
    val p = progress.value
    fun seg(a: Float, b: Float) = ((p - a) / (b - a)).coerceIn(0f, 1f)
    val stars = remember { List(if (rich) 260 else 90) { floatArrayOf(Random.nextFloat(), Random.nextFloat(), Random.nextFloat()) } }
    val numbers = remember { listOf("1", "3", "7", "9", "11", "22", "33", "4", "8", "12", "40", "6") }
    val glyphPaint = remember { android.graphics.Paint().apply { isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER } }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF02040F), Color(0xFF051B2A), Color(0xFF0A0F35))))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height; val c = Offset(w / 2, h * 0.42f)
            val s1 = seg(0f, 0.14f); val s2 = seg(0.12f, 0.32f); val s3 = seg(0.28f, 0.5f); val s4 = seg(0.48f, 0.62f); val s6 = seg(0.82f, 1f)
            // Scene 1 — blue-green spiritual nebula and stars
            drawCircle(Brush.radialGradient(listOf(Color(0x6626C6DA).copy(alpha = 0.4f * s1), Color(0x3300E676).copy(alpha = 0.2f * s1), Color.Transparent), center = c, radius = w), radius = w, center = c)
            stars.forEach { st ->
                val a = (s1 * 1.4f - st[2] * 0.4f).coerceIn(0f, 1f)
                val drift = p * 40f * st[2]
                drawCircle(Color.White.copy(alpha = a * (0.4f + 0.6f * st[2])), 0.6f + st[2] * 2f, Offset(st[0] * w + drift, st[1] * h))
            }
            val R = min(w, h) * 0.26f
            // Scene 3 — zodiac wheel behind the sphere
            if (s3 > 0f) {
                val wa = s3 * (1f - s6)
                rotate(p * 120f, c) {
                    drawCircle(Color(0xFFD4AF37).copy(alpha = 0.6f * wa), R * 1.75f, c, style = Stroke(2f))
                    drawCircle(Color(0xFFD4AF37).copy(alpha = 0.35f * wa), R * 1.45f, c, style = Stroke(1.5f))
                    for (i in 0 until 12) {
                        val ang = Math.toRadians(i * 30.0 - 90)
                        drawLine(Color(0xFFD4AF37).copy(alpha = 0.4f * wa), Offset(c.x + (R * 1.45f * cos(ang)).toFloat(), c.y + (R * 1.45f * sin(ang)).toFloat()),
                            Offset(c.x + (R * 1.75f * cos(ang)).toFloat(), c.y + (R * 1.75f * sin(ang)).toFloat()), 1.5f)
                        val gAng = Math.toRadians(i * 30.0 + 15 - 90)
                        val lit = ((s3 * 12) - i).coerceIn(0f, 1f) * wa
                        glyphPaint.color = android.graphics.Color.argb((255 * lit).toInt(), 243, 229, 171); glyphPaint.textSize = R * 0.2f
                        drawContext.canvas.nativeCanvas.drawText(Zodiac.glyphs[i], c.x + (R * 1.6f * cos(gAng)).toFloat(), c.y + (R * 1.6f * sin(gAng)).toFloat() + R * 0.07f, glyphPaint)
                    }
                }
            }
            // Scene 2 — golden-violet energy sphere with light rays and orbiting numbers
            if (s2 > 0f) {
                val sa = s2 * (1f - s4 * 0.7f) * (1f - s6)
                for (i in 0 until 16) {
                    val ang = Math.toRadians(i * 22.5 + p * 200)
                    drawLine(Brush.linearGradient(listOf(Color(0xFFFFE9A6).copy(alpha = 0.35f * sa), Color.Transparent), c, Offset(c.x + (w * cos(ang)).toFloat(), c.y + (w * sin(ang)).toFloat())),
                        c, Offset(c.x + (w * cos(ang)).toFloat(), c.y + (w * sin(ang)).toFloat()), 3f)
                }
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3C4), Color(0xFFD4AF37), Color(0xFF6A3FC6), Color(0xFF1A0F3D)), center = Offset(c.x - R * 0.25f, c.y - R * 0.25f), radius = R * 1.4f),
                    radius = R * s2 * (1f - s4 * 0.5f), center = c, alpha = sa)
                // rotating latitude rings for a 3D feel
                for (k in 1..3) {
                    val squash = abs(cos(p * 6f + k))
                    withTransform({ rotate(k * 40f + p * 90f, c) }) {
                        drawOval(Color(0xFFF3E5AB).copy(alpha = 0.35f * sa), Offset(c.x - R * s2, c.y - R * s2 * squash), Size(2 * R * s2, 2 * R * s2 * squash), style = Stroke(1.5f))
                    }
                }
                numbers.forEachIndexed { i, n ->
                    val ang = Math.toRadians(i * 30.0 + p * 360)
                    val rr = R * (1.15f + 0.12f * sin(p * 10 + i))
                    glyphPaint.color = android.graphics.Color.argb((220 * sa).toInt(), 212, 175, 55); glyphPaint.textSize = R * 0.17f
                    drawContext.canvas.nativeCanvas.drawText(n, c.x + (rr * cos(ang)).toFloat(), c.y + (rr * sin(ang) * 0.6f).toFloat(), glyphPaint)
                }
            }
            // Scene 4 — golden particles converging into the emblem
            if (s4 > 0f && s4 < 1f) {
                for (i in 0 until 120) {
                    val ang = i * 2.39996
                    val dist = (1f - s4) * w * (0.4f + (i % 7) / 10f)
                    drawCircle(Color(0xFFFFD54F).copy(alpha = 0.8f * (1f - s4 * 0.5f)), 2.5f, Offset(c.x + (dist * cos(ang)).toFloat(), c.y + (dist * sin(ang)).toFloat()))
                }
            }
            // Scene 6 — Bible pages flipping as the gateway opens
            if (s6 > 0f) {
                val bw = w * 0.36f; val bh = h * 0.3f; val top = c.y - bh / 2
                drawRect(Color(0xFFFFF8E1).copy(alpha = min(1f, s6 * 3)), Offset(c.x - bw, top), Size(bw * 2, bh))
                for (k in 0 until 6) {
                    val f = ((s6 * 7) - k).coerceIn(0f, 1f)
                    val pw = bw * cos(f * PI).toFloat()
                    drawRect(Color(0xFFF5E6C8).copy(alpha = 0.9f), Offset(if (pw >= 0) c.x else c.x + pw, top + k), Size(abs(pw), bh - 2 * k))
                    drawLine(Color(0xFFBCA36B), Offset(c.x + pw, top + k), Offset(c.x + pw, top + bh - k), 1.5f)
                }
                drawLine(Color(0xFF8D6E63), Offset(c.x, top), Offset(c.x, top + bh), 3f)
                val g = seg(0.9f, 1f)
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = g), Color(0xFFFFF3C4).copy(alpha = g * 0.6f), Color.Transparent), center = c, radius = w * 1.2f * g + 1f), radius = w * 1.2f * g + 1f, center = c)
            }
        }
        // Scene 4/5 — emblem and title reveal
        val logoA = seg(0.52f, 0.62f) * (1f - seg(0.8f, 0.86f))
        if (logoA > 0f) {
            Image(painterResource(R.drawable.emblem), "Prophet Bern emblem",
                Modifier.align(Alignment.TopCenter).padding(top = 90.dp).fillMaxWidth(0.82f).graphicsLayer { alpha = logoA; scaleX = 0.7f + 0.3f * logoA; scaleY = 0.7f + 0.3f * logoA })
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 120.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            val a1 = seg(0.6f, 0.66f) * (1f - seg(0.82f, 0.86f)); val a2 = seg(0.66f, 0.72f) * (1f - seg(0.82f, 0.86f)); val a3 = seg(0.72f, 0.78f) * (1f - seg(0.82f, 0.86f))
            Text("BERNPORTAL SYSTEM INNOVATION", color = BP.Gold.copy(alpha = a1), letterSpacing = 3.sp, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text("Bernportal Christian Readings", color = BP.Celestial.copy(alpha = a2), fontSize = 26.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("2027 / 2028", color = BP.Champagne.copy(alpha = a3), fontSize = 20.sp, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(8.dp))
            Text("Your Birth Blueprint. Your Cosmic Patterns. Your Journey Forward.", color = BP.Teal.copy(alpha = a3), fontSize = 12.sp, textAlign = TextAlign.Center)
        }
        TextButton(onClick = { Ambient.stop(); onDone() }, modifier = Modifier.align(Alignment.TopEnd).padding(top = 36.dp, end = 12.dp)) {
            Text("Skip ›", color = BP.Champagne)
        }
    }
}

@Composable
fun LockScreen(vm: AppVm) {
    var pin by remember { mutableStateOf("") }
    var err by remember { mutableStateOf(false) }
    CosmicBackground(vm.settings.animations) {
        Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Image(painterResource(R.drawable.ic_main), null, Modifier.size(120.dp))
            Spacer(Modifier.height(16.dp))
            GoldTitle("Enter your PIN", 22)
            Spacer(Modifier.height(16.dp))
            LabeledField(pin, { pin = it.filter(Char::isDigit).take(8); err = false }, "PIN",
                keyboard = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
            if (err) Text("Incorrect PIN", color = Color(0xFFFF8A80))
            Spacer(Modifier.height(16.dp))
            Button(onClick = { if (pin == vm.settings.pin) vm.unlocked = true else err = true }) { Text("Unlock") }
        }
    }
}
