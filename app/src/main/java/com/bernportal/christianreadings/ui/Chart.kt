@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.bernportal.christianreadings.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernportal.christianreadings.content.Stars
import com.bernportal.christianreadings.engine.*
import kotlin.math.*

private val elementColor = mapOf("Fire" to Color(0xFFFF8A65), "Earth" to Color(0xFFA5D6A7), "Air" to Color(0xFF90CAF9), "Water" to Color(0xFF80DEEA))
private val aspectColor = mapOf("Conjunction" to Color(0xFFFFE082), "Sextile" to Color(0xFF80DEEA), "Square" to Color(0xFFEF9A9A), "Trine" to Color(0xFFA5D6A7), "Opposition" to Color(0xFFCE93D8))

/** Draws a natal wheel. Ascendant (when known) sits on the left, as is conventional. */
fun DrawScope.drawWheel(chart: NatalChart, rotationDeg: Float, labels: Boolean, detailed: Boolean, selected: String?, intro: Float) {
    val c = center
    val R = size.minDimension / 2 * 0.95f
    val base = (chart.ascendant ?: 0.0).toFloat()
    fun pos(lon: Double, r: Float): Offset {
        val a = Math.toRadians((180.0 + (lon - base) * -1.0) + rotationDeg)
        return Offset(c.x + (r * cos(a)).toFloat(), c.y - (r * sin(a)).toFloat())
    }
    val paint = android.graphics.Paint().apply { isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER }
    drawCircle(Color(0x33000000), R, c)
    drawCircle(Color(0xFFD4AF37), R, c, style = Stroke(3f))
    drawCircle(Color(0xFFD4AF37).copy(alpha = 0.6f), R * 0.8f, c, style = Stroke(2f))
    drawCircle(Color(0xFFD4AF37).copy(alpha = 0.4f), R * 0.5f, c, style = Stroke(1.5f))
    for (i in 0 until 12) {
        val start = i * 30.0
        drawLine(Color(0xFFD4AF37).copy(alpha = 0.6f), pos(start, R * 0.8f), pos(start, R), 2f)
        val el = Stars.signs[i].element
        val mid = pos(start + 15, R * 0.9f)
        paint.color = android.graphics.Color.argb((255 * intro).toInt(), (elementColor[el]!!.red * 255).toInt(), (elementColor[el]!!.green * 255).toInt(), (elementColor[el]!!.blue * 255).toInt())
        paint.textSize = R * 0.09f
        drawContext.canvas.nativeCanvas.drawText(Zodiac.glyphs[i], mid.x, mid.y + R * 0.03f, paint)
    }
    // houses
    if (chart.ascendant != null) {
        for (h in 0 until 12) {
            val cusp = if (chart.houseSystem == "Equal") chart.ascendant + h * 30 else (Astro.signIndex(chart.ascendant) + h) * 30.0
            drawLine(Color(0xFF80DEEA).copy(alpha = if (h % 3 == 0) 0.8f else 0.3f), pos(cusp, R * 0.5f), pos(cusp, R * 0.8f), if (h % 3 == 0) 2.5f else 1f)
            if (labels) {
                val hp = pos(cusp + 15, R * 0.55f)
                paint.color = android.graphics.Color.argb(160, 128, 222, 234); paint.textSize = R * 0.05f
                drawContext.canvas.nativeCanvas.drawText("${h + 1}", hp.x, hp.y + R * 0.02f, paint)
            }
        }
        drawLine(Color.White, pos(chart.ascendant, R * 0.5f), pos(chart.ascendant, R * 1.0f), 3f)
        chart.midheaven?.let { drawLine(Color.White.copy(alpha = 0.6f), pos(it, R * 0.5f), pos(it, R), 2f) }
    }
    // aspects
    if (detailed) {
        chart.aspects.filter { it.type != "Conjunction" }.forEach { a ->
            val pa = chart.get(a.a)!!; val pb = chart.get(a.b)!!
            val hl = selected == null || selected == a.a || selected == a.b
            drawLine(aspectColor[a.type]!!.copy(alpha = if (hl) 0.7f * intro else 0.12f), pos(pa.longitude, R * 0.48f), pos(pb.longitude, R * 0.48f), if (hl) 2f else 1f)
        }
    }
    // planets (spread overlapping glyphs)
    val sorted = chart.placements.sortedBy { it.longitude }
    var lastLon = -100.0; var tier = 0
    sorted.forEach { pl ->
        tier = if (pl.longitude - lastLon < 7) (tier + 1) % 3 else 0
        lastLon = pl.longitude
        val r = R * (0.72f - tier * 0.07f) * (0.6f + 0.4f * intro)
        val p = pos(pl.longitude, r)
        val sel = selected == pl.body
        drawCircle(if (sel) Color(0xFFD4AF37) else Color(0xFF1A1F4D), R * 0.055f, p)
        drawLine(Color.White.copy(alpha = 0.4f), pos(pl.longitude, R * 0.8f), pos(pl.longitude, R * 0.77f), 2f)
        paint.color = if (sel) android.graphics.Color.rgb(9, 14, 46) else android.graphics.Color.rgb(243, 229, 171)
        paint.textSize = R * 0.07f
        drawContext.canvas.nativeCanvas.drawText(Zodiac.planetGlyph[pl.body] ?: "•", p.x, p.y + R * 0.025f, paint)
        if (labels && detailed) {
            paint.textSize = R * 0.035f; paint.color = android.graphics.Color.argb(200, 243, 229, 171)
            drawContext.canvas.nativeCanvas.drawText("${Astro.degInSign(pl.longitude).toInt()}°${if (pl.retrograde) "℞" else ""}", p.x, p.y + R * 0.09f, paint)
        }
    }
}

@Composable
fun ChartWheelCard(chart: NatalChart, onOpen: () -> Unit) {
    val intro = remember { Animatable(0f) }
    LaunchedEffect(Unit) { intro.animateTo(1f, tween(1600, easing = FastOutSlowInEasing)) }
    GlassCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) { drawWheel(chart, (1f - intro.value) * 90f, false, true, null, intro.value) }
        Sub("Tap to open the interactive chart (rotate, zoom, select planets)")
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
fun ChartScreen(vm: AppVm) {
    val r = vm.report ?: return
    val chart = r.chart
    var rot by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var labels by remember { mutableStateOf(true) }
    var detailed by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<String?>(null) }
    val intro = remember { Animatable(0f) }
    LaunchedEffect(Unit) { intro.animateTo(1f, tween(1800, easing = FastOutSlowInEasing)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GoldTitle("Birth Chart Wheel"); Sub("Pinch to zoom · twist or drag to rotate · tap a planet")
        Canvas(
            Modifier.fillMaxWidth().aspectRatio(1f)
                .pointerInput(Unit) { detectTransformGestures { _, pan, z, rotation -> zoom = (zoom * z).coerceIn(0.7f, 2.5f); rot += rotation + pan.x * 0.2f } }
                .pointerInput(chart) {
                    detectTapGestures { tap ->
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val R = min(size.width, size.height) / 2 * 0.95f * zoom
                        val base = (chart.ascendant ?: 0.0)
                        val hit = chart.placements.minByOrNull { pl ->
                            val a = Math.toRadians((180.0 - (pl.longitude - base)) + rot)
                            val p = Offset(c.x + (R * 0.7f * cos(a)).toFloat(), c.y - (R * 0.7f * sin(a)).toFloat())
                            (p - tap).getDistance()
                        }
                        selected = if (hit?.body == selected) null else hit?.body
                    }
                }
        ) {
            scale(zoom) { drawWheel(chart, rot, labels, detailed, selected, intro.value) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(labels, { labels = !labels }, { Text("Labels") })
            FilterChip(detailed, { detailed = !detailed }, { Text(if (detailed) "Detailed" else "Simplified") })
            AssistChip(onClick = { rot = 0f; zoom = 1f; selected = null }, label = { Text("Reset") })
        }
        selected?.let { b ->
            val pl = chart.get(b)!!
            val info = Stars.planets.firstOrNull { it.name == b }
            GlassCard(Modifier.fillMaxWidth()) {
                Text("${Zodiac.planetGlyph[b]} $b — ${Astro.formatDeg(pl.longitude)}${pl.house?.let { " · house $it" } ?: ""}${if (pl.retrograde) " · retrograde" else ""}", color = BP.Gold, fontWeight = FontWeight.Bold)
                KindChip(Kind.CALCULATED); Sub(pl.confidence)
                Spacer(Modifier.height(6.dp)); KindChip(Kind.SYMBOLIC)
                Body(Stars.planetInSign(b, pl.sign))
                pl.house?.let { Body("House $it: ${Stars.houses[it - 1]}") }
                info?.let { Body("Reflection: ${it.question}") }
                val asp = chart.aspects.filter { it.a == b || it.b == b }
                if (asp.isNotEmpty()) Body("Aspects: " + asp.joinToString("; ") { "${it.type} ${if (it.a == b) it.b else it.a} (${"%.1f".format(it.orb)}°)" })
            }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Positions", color = BP.Gold, fontWeight = FontWeight.Bold)
            chart.placements.forEach { pl ->
                Text("${Zodiac.planetGlyph[pl.body]}  ${pl.body.padEnd(10)} ${Astro.formatDeg(pl.longitude)}${pl.house?.let { "  H$it" } ?: ""}${if (pl.retrograde) " ℞" else ""}",
                    color = BP.Celestial, fontSize = 14.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            }
            chart.ascendant?.let { Text("AC  Ascendant  ${Astro.formatDeg(it)}", color = BP.Teal, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) }
            chart.midheaven?.let { Text("MC  Midheaven  ${Astro.formatDeg(it)}", color = BP.Teal, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) }
        }
        chart.notes.forEach { GlassCard(Modifier.fillMaxWidth()) { KindChip(Kind.UNKNOWN); Body(it) } }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Houses guide", color = BP.Gold, fontWeight = FontWeight.Bold)
            Stars.houses.forEachIndexed { i, h -> Body("${i + 1}. $h") }
        }
    }
}

