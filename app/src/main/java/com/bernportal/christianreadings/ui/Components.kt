@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.bernportal.christianreadings.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernportal.christianreadings.engine.Kind
import com.bernportal.christianreadings.engine.Reading
import com.bernportal.christianreadings.engine.Section
import kotlin.math.sin
import kotlin.random.Random

object BP {
    val Night = Color(0xFF070B1F)
    val Midnight = Color(0xFF0D1440)
    val Royal = Color(0xFF3B1F7A)
    val Violet = Color(0xFF6A3FC6)
    val Indigo = Color(0xFF283593)
    val Gold = Color(0xFFD4AF37)
    val Champagne = Color(0xFFF3E5AB)
    val Celestial = Color(0xFFF4F6FF)
    val Teal = Color(0xFF26C6DA)
    val Rose = Color(0xFFE8B4B8)
    val Card = Color(0x33FFFFFF)
    val goldBrush = Brush.linearGradient(listOf(Color(0xFFFFE9A6), Gold, Color(0xFFA67C1A)))
}

private val scheme = darkColorScheme(
    primary = BP.Gold, onPrimary = BP.Night, secondary = BP.Teal, onSecondary = BP.Night, tertiary = BP.Rose,
    background = BP.Night, onBackground = BP.Celestial, surface = BP.Midnight, onSurface = BP.Celestial,
    surfaceVariant = Color(0xFF1A1F4D), onSurfaceVariant = BP.Champagne, primaryContainer = BP.Royal, onPrimaryContainer = BP.Champagne
)

@Composable
fun BernTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
}

/** Animated cosmic background: drifting stars and slow blue-green / violet nebula glow. */
@Composable
fun CosmicBackground(animated: Boolean = true, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val stars = remember { List(140) { Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat()) } }
    val t = if (animated) {
        val inf = rememberInfiniteTransition(label = "bg")
        inf.animateFloat(0f, 1f, infiniteRepeatable(tween(24000, easing = LinearEasing)), label = "t").value
    } else 0f
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(BP.Night, BP.Midnight, Color(0xFF071A2E))))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            drawCircle(Brush.radialGradient(listOf(Color(0x5526C6DA), Color.Transparent), center = Offset(w * (0.2f + 0.1f * sin(t * 6.28f)), h * 0.25f), radius = w * 0.7f), radius = w * 0.7f, center = Offset(w * (0.2f + 0.1f * sin(t * 6.28f)), h * 0.25f))
            drawCircle(Brush.radialGradient(listOf(Color(0x556A3FC6), Color.Transparent), center = Offset(w * 0.85f, h * (0.7f + 0.05f * sin(t * 6.28f))), radius = w * 0.8f), radius = w * 0.8f, center = Offset(w * 0.85f, h * (0.7f + 0.05f * sin(t * 6.28f))))
            stars.forEach { (x, y, s) ->
                val tw = 0.4f + 0.6f * ((sin((t * 20 + s * 10) * 3.14f) + 1) / 2)
                val yy = ((y + t * 0.05f * s) % 1f) * h
                drawCircle(Color.White.copy(alpha = tw * 0.8f), radius = 0.6f + s * 1.6f, center = Offset(x * w, yy))
            }
        }
        content()
    }
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0x40FFFFFF), Color(0x1A6A3FC6))))
            .border(1.dp, Brush.linearGradient(listOf(BP.Gold.copy(alpha = 0.7f), BP.Teal.copy(alpha = 0.3f))), shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun GoldTitle(text: String, size: Int = 22, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    Text(text, modifier = modifier, fontSize = size.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = BP.Gold, textAlign = align)
}

@Composable
fun Sub(text: String, modifier: Modifier = Modifier) = Text(text, modifier = modifier, color = BP.Champagne.copy(alpha = 0.85f), fontSize = 13.sp)

@Composable
fun Body(text: String, modifier: Modifier = Modifier) = Text(text, modifier = modifier, color = BP.Celestial, fontSize = 15.sp, lineHeight = 22.sp)

@Composable
fun KindChip(kind: Kind) {
    val c = when (kind) {
        Kind.CALCULATED -> BP.Teal; Kind.SCRIPTURE -> BP.Gold; Kind.UNKNOWN -> Color(0xFFFF8A80); Kind.AI -> BP.Rose
        Kind.TRADITIONAL -> Color(0xFFB39DDB); Kind.SYMBOLIC -> Color(0xFF90CAF9); Kind.REFLECTIVE -> Color(0xFFA5D6A7)
    }
    Text(kind.label, color = c, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(c.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 2.dp))
}

@Composable
fun SectionCard(s: Section, startOpen: Boolean = true) {
    var open by rememberSaveable(s.title) { mutableStateOf(startOpen) }
    GlassCard(Modifier.fillMaxWidth().animateContentSize(), onClick = { open = !open }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.title, color = BP.Champagne, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = BP.Gold)
        }
        Spacer(Modifier.height(4.dp)); KindChip(s.kind)
        AnimatedVisibility(open) {
            Text(s.body, color = BP.Celestial, fontSize = 15.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 8.dp),
                fontFamily = if (s.kind == Kind.CALCULATED) FontFamily.Monospace else FontFamily.Default)
        }
    }
}

/** Renders a whole reading with the save / share / PDF action row. */
@Composable
fun ReadingView(r: Reading, vm: AppVm, header: (@Composable ColumnScope.() -> Unit)? = null) {
    val ctx = LocalContext.current
    val depth = vm.settings.readingDepth
    LazyColumnScreen {
        item {
            Column {
                header?.invoke(this)
                GoldTitle(r.title, 24); Sub(r.subtitle)
                Spacer(Modifier.height(8.dp))
                ReadingActions(r, vm)
                Spacer(Modifier.height(4.dp))
                DepthSelector(depth) { vm.updateSettings(vm.settings.copy(readingDepth = it)) }
            }
        }
        items(r.sections.size) { i -> SectionCard(r.sections[i], startOpen = i < 4 || depth >= 3) }
        item { Spacer(Modifier.height(4.dp)); Sub("Readings are symbolic, traditional and reflective — not guaranteed predictions. They never replace the Bible, prayer or professional advice.") }
    }
}

@Composable
fun ReadingActions(r: Reading, vm: AppVm) {
    val ctx = LocalContext.current
    var saved by remember(r.title) { mutableStateOf(false) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AssistChip(onClick = { vm.saveReading(r); saved = true }, label = { Text(if (saved) "Saved" else "Save") }, leadingIcon = { Icon(if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, null) })
        AssistChip(onClick = { ctx.startActivity(com.bernportal.christianreadings.util.PdfExport.shareText(r.asText())) }, label = { Text("Share") }, leadingIcon = { Icon(Icons.Filled.Share, null) })
        AssistChip(onClick = { vm.exportPdf(ctx, listOf(r)) }, label = { Text("PDF") }, leadingIcon = { Icon(Icons.Filled.PictureAsPdf, null) })
    }
}

@Composable
fun DepthSelector(depth: Int, onPick: (Int) -> Unit) {
    val labels = listOf("Short", "Standard", "Deep", "Full blueprint")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        labels.forEachIndexed { i, l -> FilterChip(selected = depth == i, onClick = { onPick(i) }, label = { Text(l, fontSize = 12.sp) }) }
    }
}

@Composable
fun LazyColumnScreen(content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    androidx.compose.foundation.lazy.LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content
    )
}

/** One of the Prophet Bern artwork icons with a caption. */
@Composable
fun IconTile(res: Int, caption: String, modifier: Modifier = Modifier, size: Int = 76, onClick: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "tile")
    val glow by inf.animateFloat(0.85f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "g")
    Column(modifier.clickable { onClick() }.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(res), caption, Modifier.size(size.dp).graphicsLayer { scaleX = glow; scaleY = glow })
        Text(caption, color = BP.Champagne, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.width((size + 12).dp))
    }
}

/** A gold number "crystal" that slowly turns in 3D. */
@Composable
fun NumberCrystal(n: Int, label: String, size: Int = 120, onClick: (() -> Unit)? = null) {
    val inf = rememberInfiniteTransition(label = "crystal")
    val rot by inf.animateFloat(-25f, 25f, infiniteRepeatable(tween(3500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "r")
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier) {
        Box(
            Modifier.size(size.dp).graphicsLayer { rotationY = rot; cameraDistance = 12f * density }
                .clip(RoundedCornerShape(28)).background(Brush.linearGradient(listOf(BP.Royal, BP.Violet, BP.Indigo)))
                .border(2.dp, BP.goldBrush, RoundedCornerShape(28)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Brush.radialGradient(listOf(Color(0x66FFFFFF), Color.Transparent)), radius = this.size.minDimension / 2.2f)
            }
            Text(n.toString(), fontSize = (size / 2.4).sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif, color = BP.Gold)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = BP.Champagne, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun ProgressRing(progress: Float, label: String) {
    val anim by animateFloatAsState(progress, tween(1200), label = "ring")
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            drawArc(Color(0x33FFFFFF), 0f, 360f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(10f))
            drawArc(BP.goldBrush, -90f, 360f * anim, false, style = androidx.compose.ui.graphics.drawscope.Stroke(10f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        }
        Text(label, color = BP.Gold, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.15f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color)); Spacer(Modifier.width(6.dp)); Text(text, color = color, fontSize = 12.sp)
    }
}

@Composable
fun LabeledField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, singleLine: Boolean = true, keyboard: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default) {
    OutlinedTextField(value, onChange, label = { Text(label) }, singleLine = singleLine, modifier = modifier.fillMaxWidth(), keyboardOptions = keyboard,
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BP.Gold, unfocusedBorderColor = BP.Champagne.copy(alpha = 0.4f), focusedLabelColor = BP.Gold))
}
