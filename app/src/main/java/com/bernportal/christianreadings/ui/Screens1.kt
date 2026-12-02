@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.bernportal.christianreadings.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernportal.christianreadings.R
import com.bernportal.christianreadings.content.Numbers
import com.bernportal.christianreadings.content.Scripture
import com.bernportal.christianreadings.content.Stars
import com.bernportal.christianreadings.engine.*
import java.util.Calendar
import kotlin.math.roundToInt
import kotlin.math.sin

fun today(): IntArray { val c = Calendar.getInstance(); return intArrayOf(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)) }

data class Shortcut(val icon: Int, val label: String, val route: String)

val hubTiles = listOf(
    Shortcut(R.drawable.ic_bible, "Bible & Declarations", "scripture"), Shortcut(R.drawable.ic_dictionary, "Knowledge Library", "library"),
    Shortcut(R.drawable.ic_library, "Saved & History", "history"), Shortcut(R.drawable.ic_encyclopedia, "Astrology Centre", "astrology"),
    Shortcut(R.drawable.ic_diary, "Spiritual Journal", "journal"), Shortcut(R.drawable.ic_map, "Life Journey Map", "journey"),
    Shortcut(R.drawable.ic_farm, "Seasons 2027/2028", "years"), Shortcut(R.drawable.ic_learn, "Numerology Centre", "numerology"),
    Shortcut(R.drawable.ic_backup, "Backup & Reports", "reports"), Shortcut(R.drawable.ic_settings, "Settings", "settings"),
    Shortcut(R.drawable.ic_about, "About Bernportal", "about"), Shortcut(R.drawable.ic_help, "AI Life Guide", "ai"),
    Shortcut(R.drawable.ic_more, "All Features", "hub"), Shortcut(R.drawable.ic_contact, "Contact Us", "about")
)

@Composable
fun Dashboard(vm: AppVm, go: (String) -> Unit) {
    val r = vm.report ?: return
    val (y, m, d) = today().let { Triple(it[0], it[1], it[2]) }
    val day = remember(y, m, d, r) { r.dayReading(y, m, d) }
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greet = when (hour) { in 5..11 -> "Good morning"; in 12..17 -> "Good afternoon"; else -> "Good evening" }
    val verse = Scripture.pick(y * 400 + m * 31 + d)
    LazyColumnScreen {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("$greet, ${r.p.firstName}", color = BP.Celestial, fontSize = 24.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                    Sub("$d ${ProfileReport.monthName(m)} $y · Personal Day ${r.personalDay(y, m, d)}")
                }
                Image(painterResource(R.drawable.ic_main), null, Modifier.size(64.dp).clickable { go("about") })
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Cosmic profile", color = BP.Gold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    NumberCrystal(r.lifePath.value, "Life Path", 72) { go("lifepath") }
                    NumberCrystal(r.personalYear(y).value, "Personal Year $y", 72) { go("year/$y") }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { go("astrology") }) {
                        Text(r.sunSign.glyph, fontSize = 44.sp, color = BP.Gold)
                        Text("${r.sunSign.name} Sun", color = BP.Champagne, fontSize = 12.sp)
                        Text("${r.moonSign.glyph} ${r.moonSign.name} Moon${if (!r.chart.moonSignCertain) "?" else ""}", color = BP.Champagne, fontSize = 11.sp)
                        Text(r.rising?.let { "${it.glyph} ${it.name} Rising" } ?: "Rising: needs birth time", color = BP.Champagne, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Sub("${r.chinese.element} ${r.chinese.animal} · Lo Shu driver ${r.loShu.driver}")
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), onClick = { go("scripture") }) {
                Text("Verse of the day", color = BP.Gold, fontWeight = FontWeight.Bold)
                Body("“${verse.text}”"); Sub(verse.ref + " (KJV)")
            }
        }
        item {
            Text("Dashboard shortcuts", color = BP.Gold, fontWeight = FontWeight.Bold)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Begin My Full Reading" to "reading", "Discover My Life Path" to "lifepath", "View My Birth Chart" to "chart", "My 2027 Guide" to "year/2027",
                    "My 2028 Guide" to "year/2028", "Today's Reflection" to "daily", "Ask AI" to "ai", "Continue Reading" to (vm.store.lastReading() ?: "reading"), "My Spiritual Journal" to "journal")
                    .forEach { (l, rt) -> SuggestionChip(onClick = { go(rt) }, label = { Text(l) }) }
            }
        }
        item {
            Text("Prophet Bern Hub", color = BP.Gold, fontWeight = FontWeight.Bold)
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                hubTiles.take(8).forEach { IconTile(it.icon, it.label, size = 70) { go(it.route) } }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), onClick = { go("reading") }) {
                Text("My life blueprint", color = BP.Gold, fontWeight = FontWeight.Bold)
                Body("Life Path ${r.lifePath.value} · Expression ${r.expression.value} · Soul ${r.soul.value} · Personality ${r.personality.value} · Maturity ${r.maturity.value}")
                Sub("Tap for your full 15-part personal life reading")
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), onClick = { go("years") }) {
                Text("December 2026 · 2027 · 2028", color = BP.Gold, fontWeight = FontWeight.Bold)
                listOf(2026 to "Dec 2026 (Personal Month ${r.personalMonth(2026, 12)})", 2027 to "2027", 2028 to "2028").forEach { (yy, l) ->
                    val py = r.personalYear(yy).value
                    Body("$l — Personal Year $py: ${Numbers.personalYear[py]?.substringBefore(" —")}")
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), onClick = { go("daily") }) {
                Text("Today · ${day.subtitle}", color = BP.Gold, fontWeight = FontWeight.Bold)
                day.sections.drop(1).take(4).forEach { Body("• ${it.title}: ${it.body.take(140)}") }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), onClick = { go("spiritual") }) {
                Text("Spiritual reflection", color = BP.Gold, fontWeight = FontWeight.Bold)
                Body("${Numbers.get(r.lifePath.value).biblical.substringBefore(". ")}. ${Numbers.get(r.lifePath.value).practical.substringBefore(". ")}.")
            }
        }
        item {
            val upcoming = vm.events.filter { (it.year * 10000 + it.month * 100 + it.day) >= (y * 10000 + m * 100 + d) && it.type != "Moon" || it.type == "Moon" && it.title.startsWith("Full") && (it.year * 10000 + it.month * 100 + it.day) >= (y * 10000 + m * 100 + d) }.take(5)
            GlassCard(Modifier.fillMaxWidth(), onClick = { go("calendar") }) {
                Text("Cosmic & prophetic calendar", color = BP.Gold, fontWeight = FontWeight.Bold)
                if (upcoming.isEmpty()) Sub("Calculating sky events…")
                upcoming.forEach { Body("${it.day} ${ProfileReport.monthShort(it.month)} ${it.year} · ${it.title}") }
            }
        }
        item {
            val total = 12f
            GlassCard(Modifier.fillMaxWidth(), onClick = { go("achievements") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(vm.achievements.size / total, "${vm.achievements.size}")
                    Spacer(Modifier.width(12.dp))
                    Column { Text("Growth journey", color = BP.Gold, fontWeight = FontWeight.Bold); Sub("${vm.achievements.size} milestones reached. Keep reflecting!") }
                }
            }
        }
        item {
            Button(onClick = { go("ai") }, modifier = Modifier.fillMaxWidth()) { Text("Ask the Bernportal AI Life Guide") }
        }
    }
}

@Composable
fun HubScreen(go: (String) -> Unit) {
    LazyColumnScreen {
        item { GoldTitle("Prophet Bern Hub"); Sub("Every centre of the app in one place") }
        item {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                hubTiles.forEach { IconTile(it.icon, it.label, size = 92) { go(it.route) } }
            }
        }
    }
}

@Composable
fun NumerologyScreen(vm: AppVm, go: (String) -> Unit) {
    val r = vm.report ?: return
    val nums = listOf(r.lifePath to "lifepath", r.birthday to "core", r.expression to "core", r.soul to "core", r.personality to "core", r.maturity to "core", r.balance to "core", r.subconscious to "core")
    LazyColumnScreen {
        item { GoldTitle("Numerology Centre"); Sub("System: ${vm.settings.numerologySystem} · tap any number for its full reading") }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Numerology matrix", color = BP.Gold, fontWeight = FontWeight.Bold)
                NumberMatrix(nums.map { it.first }) { i -> go(nums[i].second) }
            }
        }
        item {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                nums.forEach { (n, route) -> NumberCrystal(n.value, n.title.substringBefore(" /").replace(" Number", ""), 84) { go(route) } }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Personal cycles", color = BP.Gold, fontWeight = FontWeight.Bold)
                Body("December 2026: Personal Month ${r.personalMonth(2026, 12)} (Personal Year ${r.personalYear(2026).value})")
                Body("2027: Personal Year ${r.personalYear(2027).value} · 2028: Personal Year ${r.personalYear(2028).value}")
                val t = today(); Body("Today: Personal Day ${r.personalDay(t[0], t[1], t[2])}")
            }
        }
        val links = listOf("Life Path Number" to "lifepath", "All core numbers, karmic lessons & hidden passion" to "core", "Pinnacles & Challenges" to "pinnacles",
            "Lo Shu grid (Chinese numerology)" to "loshu", "Name comparison" to "names", "Phone, house, car & workplace numbers" to "personal", "Monthly & yearly cycles" to "years", "Daily number" to "daily")
        items(links.size) { i -> GlassCard(Modifier.fillMaxWidth(), onClick = { go(links[i].second) }) { Text(links[i].first, color = BP.Champagne, fontSize = 16.sp) } }
    }
}

/** Connected number cards in a circle with colour-coded categories. */
@Composable
fun NumberMatrix(nums: List<NumResult>, onTap: (Int) -> Unit) {
    val colors = listOf(BP.Gold, BP.Teal, Color(0xFF90CAF9), BP.Rose, Color(0xFFB39DDB), Color(0xFFA5D6A7), Color(0xFFFFCC80), Color(0xFFCE93D8))
    val inf = rememberInfiniteTransition(label = "m")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3000), RepeatMode.Reverse), label = "p")
    BoxWithConstraints(Modifier.fillMaxWidth().height(300.dp)) {
        val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
        val c = Offset(w / 2, h / 2); val rad = minOf(w, h) * 0.38f
        val pts = nums.indices.map { i -> val a = Math.toRadians(i * 360.0 / nums.size - 90); Offset(c.x + (rad * kotlin.math.cos(a)).toFloat(), c.y + (rad * kotlin.math.sin(a)).toFloat()) }
        Canvas(Modifier.fillMaxSize()) {
            pts.forEachIndexed { i, p ->
                drawLine(colors[i % colors.size].copy(alpha = 0.3f + 0.3f * pulse), c, p, 2f)
                drawLine(BP.Gold.copy(alpha = 0.25f), p, pts[(i + 1) % pts.size], 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
            }
            drawCircle(Brush.radialGradient(listOf(BP.Gold.copy(alpha = 0.6f), Color.Transparent), c, 90f), 90f, c)
        }
        val density = LocalDensity.current
        Text("✝", color = BP.Gold, fontSize = 28.sp, modifier = Modifier.offset { IntOffset((c.x - with(density) { 10.dp.toPx() }).roundToInt(), (c.y - with(density) { 20.dp.toPx() }).roundToInt()) })
        nums.forEachIndexed { i, n ->
            val sz = with(density) { 52.dp.toPx() }
            Column(Modifier.offset { IntOffset((pts[i].x - sz / 2).roundToInt(), (pts[i].y - sz / 2).roundToInt()) }.clickable { onTap(i) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(BP.Midnight).border(2.dp, colors[i % colors.size], CircleShape), contentAlignment = Alignment.Center) {
                    Text(n.value.toString(), color = colors[i % colors.size], fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Text(n.title.substringBefore(" ").take(11), color = BP.Champagne, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun ChineseScreen(vm: AppVm, go: (String) -> Unit) {
    val r = vm.report ?: return
    ReadingView(r.chineseReading(), vm) {
        GlassCard(Modifier.fillMaxWidth(), onClick = { go("loshu") }) { Text("Open your Lo Shu grid (Chinese numerology) ›", color = BP.Gold) }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun ScriptureScreen(vm: AppVm) {
    val ctx = LocalContext.current
    var theme by remember { mutableStateOf<String?>(null) }
    LazyColumnScreen {
        item {
            Image(painterResource(R.drawable.ic_bible), null, Modifier.size(90.dp))
            GoldTitle("Bible & Scripture Declarations"); Sub("King James Version · the foundation of every reading")
            Spacer(Modifier.height(6.dp))
            GlassCard(Modifier.fillMaxWidth()) { Body(Scripture.honestNote) }
        }
        item { Text("Declarations & prayers", color = BP.Gold, fontWeight = FontWeight.Bold) }
        items(Scripture.declarations.size) { i ->
            val dcl = Scripture.declarations[i]
            SectionCard(Section(dcl.title, Kind.SCRIPTURE, dcl.text + "\n\nScripture: " + dcl.scriptureRefs), startOpen = i == 0)
        }
        item {
            Text("Scripture by theme", color = BP.Gold, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(theme == null, { theme = null }, { Text("All") })
                Scripture.themes.forEach { t -> FilterChip(theme == t, { theme = t }, { Text(t) }) }
            }
        }
        val vs = Scripture.verses.filter { theme == null || it.theme == theme }
        items(vs.size) { i ->
            GlassCard(Modifier.fillMaxWidth(), onClick = { ctx.startActivity(com.bernportal.christianreadings.util.PdfExport.shareText("${vs[i].text} — ${vs[i].ref} (KJV)")) }) {
                Body("“${vs[i].text}”"); Sub("${vs[i].ref} · ${vs[i].theme} · tap to share")
            }
        }
    }
}

@Composable
fun SpiritualScreen(vm: AppVm, go: (String) -> Unit) {
    val r = vm.report ?: return
    val lp = Numbers.get(r.lifePath.value)
    val secs = listOf(
        Section("Personal purpose & direction", Kind.REFLECTIVE, "Your Life Path ${r.lifePath.value} points to: ${lp.lesson} ${lp.growth}\n\nValues to clarify: what you would serve even if no one noticed; what you would not compromise.\n\n\"For we are his workmanship, created in Christ Jesus unto good works\" (Ephesians 2:10)."),
        Section("Spiritual growth", Kind.REFLECTIVE, "Grow in self-awareness, gratitude, forgiveness, compassion, patience and discipline. Choose one this month and practise it daily."),
        Section("Energy & balance reflection", Kind.SYMBOLIC, "Balance rest, emotional awareness, focus, relationships, boundaries, creativity and spiritual practice. Your ${r.sunSign.element} Sun suggests renewal through ${Stars.elementNote[r.sunSign.element]}. (This app does not diagnose energy problems or detect supernatural forces.)"),
        Section("Life lessons", Kind.REFLECTIVE, "Patterns worth examining: ${lp.challenges}\nStrengths: ${lp.strengths}\nQuestions: Where do I rely on myself instead of God? Where is God inviting growth?\nAction: ${lp.practical}"),
        Section("Intuition & reflection prompts", Kind.REFLECTIVE, "• What has God been saying to me through Scripture this week?\n• Where did I feel peace today, and where did I feel unrest?\n• What am I holding that I need to release?\n• Who can I bless this week?"),
        Section("Spiritual practices library", Kind.REFLECTIVE, "Daily reflection · Gratitude (three thanks each night) · Christian meditation on Scripture · Prayer (morning & evening) · Breath prayer (\"Lord Jesus… give me Your peace\") · Journaling · Goal setting · Values clarification · Nature walks praising the Creator (Psalm 19:1). Adapt any of these to your own church tradition.")
    )
    LazyColumnScreen {
        item { GoldTitle("Spiritual Life Guide"); Sub("Numerology and astrology brought into reflection — anchored in Christ") }
        items(secs.size) { SectionCard(secs[it]) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button(onClick = { go("scripture") }) { Text("Scripture") }; OutlinedButton(onClick = { go("journal") }) { Text("Journal") } } }
    }
}

@Composable
fun YearsScreen(vm: AppVm, go: (String) -> Unit) {
    val r = vm.report ?: return
    LazyColumnScreen {
        item { GoldTitle("2027 & 2028 Life Guide"); Sub("From December 2026 through December 2028") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(2027, 2028).forEach { yy ->
                    GlassCard(Modifier.weight(1f), onClick = { go("year/$yy") }) {
                        Image(painterResource(R.drawable.ic_farm), null, Modifier.size(56.dp))
                        Text("$yy", color = BP.Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Body("Personal Year ${r.personalYear(yy).value}"); Sub(Numbers.personalYear[r.personalYear(yy).value]!!.substringBefore(" —"))
                    }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Year comparison", color = BP.Gold, fontWeight = FontWeight.Bold)
                val a = r.personalYear(2027).value; val b = r.personalYear(2028).value
                Body("2027 · ${Numbers.get(a).title}: ${Numbers.get(a).keywords}\n2028 · ${Numbers.get(b).title}: ${Numbers.get(b).keywords}")
                Spacer(Modifier.height(6.dp))
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    (1..12).forEach { mm ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(4.dp)) {
                            Text(ProfileReport.monthShort(mm), color = BP.Champagne, fontSize = 10.sp)
                            Text(r.personalMonth(2027, mm).toString(), color = BP.Teal, fontWeight = FontWeight.Bold)
                            Text(r.personalMonth(2028, mm).toString(), color = BP.Gold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Sub("Teal = 2027 personal months · Gold = 2028 personal months")
            }
        }
        val months = listOf(2026 to 12) + (1..12).map { 2027 to it } + (1..12).map { 2028 to it }
        items(months.size) { i ->
            val (yy, mm) = months[i]
            val pm = r.personalMonth(yy, mm)
            GlassCard(Modifier.fillMaxWidth(), onClick = { go("month/$yy/$mm") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(BP.Royal), contentAlignment = Alignment.Center) { Text("$pm", color = BP.Gold, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("${ProfileReport.monthName(mm)} $yy", color = BP.Champagne, fontWeight = FontWeight.Bold)
                        Sub("${Numbers.personalMonth[pm]!!.first} — ${Numbers.personalMonth[pm]!!.second}")
                    }
                }
            }
        }
    }
}

@Composable
fun DailyScreen(vm: AppVm) {
    val r = vm.report ?: return
    val t = today()
    var offset by remember { mutableIntStateOf(0) }
    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, offset) }
    val y = cal.get(Calendar.YEAR); val m = cal.get(Calendar.MONTH) + 1; val d = cal.get(Calendar.DAY_OF_MONTH)
    val reading = remember(y, m, d, r) { r.dayReading(y, m, d) }
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { offset-- }) { Text("‹ Prev") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { offset = 0 }) { Text(if (offset == 0) "Today" else "Back to today") }
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = { offset++ }) { Text("Next ›") }
        }
        // Month strip with personal day numbers (calendar view)
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
            val dim = Calendar.getInstance().apply { set(y, m - 1, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
            (1..dim).forEach { dd ->
                val sel = dd == d
                Column(Modifier.padding(3.dp).clip(RoundedCornerShape(10.dp)).background(if (sel) BP.Royal else Color(0x22FFFFFF)).clickable {
                    val target = Calendar.getInstance().apply { set(y, m - 1, dd) }
                    val now = Calendar.getInstance().apply { set(t[0], t[1] - 1, t[2]) }
                    offset = ((target.timeInMillis - now.timeInMillis) / 86_400_000L).toInt()
                }.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$dd", color = BP.Champagne, fontSize = 12.sp)
                    Text("${r.personalDay(y, m, dd)}", color = BP.Gold, fontWeight = FontWeight.Bold)
                }
            }
        }
        Box(Modifier.weight(1f)) { ReadingView(reading, vm) }
    }
}

@Composable
fun FocusScreen(vm: AppVm, kind: String, go: (String) -> Unit) {
    val r = vm.report ?: return
    val full = r.fullReading()
    val pick = if (kind == "career") listOf(6, 8, 9, 15) else listOf(7, 11, 2)
    val secs = pick.mapNotNull { idx -> full.sections.firstOrNull { it.title.startsWith("$idx.") } }
    val extra = if (kind == "career") Section("Venus, Mars & Saturn at work", Kind.SYMBOLIC,
        listOf("Mars", "Saturn", "Jupiter").joinToString("\n\n") { b -> r.chart.get(b)?.let { "$b in ${Zodiac.names[it.sign]}: ${Stars.planets.first { p -> p.name == b }.themes}" } ?: "" })
    else Section("Venus & Moon in love", Kind.SYMBOLIC, listOf("Venus", "Moon").joinToString("\n\n") { b -> r.chart.get(b)?.let { Stars.planetInSign(b, it.sign) } ?: "" })
    ReadingView(Reading(if (kind == "career") "Career & Purpose" else "Relationships", "Drawn from your integrated reading", secs + extra), vm) {
        if (kind != "career") { GlassCard(Modifier.fillMaxWidth(), onClick = { go("compat") }) { Text("Open the compatibility centre ›", color = BP.Gold) }; Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
fun JourneyMapScreen(vm: AppVm, go: (String) -> Unit) {
    val r = vm.report ?: return
    data class Node(val label: String, val value: String, val route: String)
    val nodes = listOf(
        Node("Birth profile", r.p.dobText(), "profile"), Node("Life Path", "${r.lifePath.value}", "lifepath"), Node("Expression", "${r.expression.value}", "core"),
        Node("Soul Urge", "${r.soul.value}", "core"), Node("Personality", "${r.personality.value}", "core"), Node("Sun", r.sunSign.name, "astrology"),
        Node("Moon", r.moonSign.name, "astrology"), Node("Rising", r.rising?.name ?: "needs time", "astrology"), Node("Planets", "chart", "chart"),
        Node("Chinese sign", "${r.chinese.element} ${r.chinese.animal}", "chinese"), Node("Spiritual", "reflection", "spiritual"),
        Node("Personal years", "${r.personalYear(2027).value} / ${r.personalYear(2028).value}", "years"), Node("Growth areas", "lessons", "reading"),
        Node("Career", "themes", "career"), Node("Relationships", "patterns", "relationships"), Node("Goals", "journal", "journal")
    )
    val inf = rememberInfiniteTransition(label = "journey")
    val flow by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "f")
    val density = LocalDensity.current
    val stepPx = with(density) { 110.dp.toPx() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        GoldTitle("Life Path Journey Map"); Sub("Tap any glowing node to open its reading")
        BoxWithConstraints(Modifier.fillMaxWidth().height((nodes.size * 110 + 60).dp)) {
            val w = constraints.maxWidth.toFloat()
            val pts = nodes.indices.map { i -> Offset(w / 2 + (w * 0.3f) * sin(i * 0.9f), 50f + i * stepPx) }
            Canvas(Modifier.fillMaxSize()) {
                for (i in 0 until pts.size - 1) {
                    drawLine(Brush.linearGradient(listOf(BP.Teal.copy(alpha = 0.6f), BP.Gold.copy(alpha = 0.8f)), pts[i], pts[i + 1]), pts[i], pts[i + 1], 5f)
                    val t = (flow + i * 0.13f) % 1f
                    drawCircle(Color.White, 5f, Offset(pts[i].x + (pts[i + 1].x - pts[i].x) * t, pts[i].y + (pts[i + 1].y - pts[i].y) * t))
                }
                pts.forEach { drawCircle(Brush.radialGradient(listOf(BP.Gold.copy(alpha = 0.5f), Color.Transparent), it, 70f), 70f, it) }
            }
            nodes.forEachIndexed { i, n ->
                val sz = with(density) { 64.dp.toPx() }
                Row(Modifier.offset { IntOffset((pts[i].x - sz / 2).roundToInt(), (pts[i].y - sz / 2).roundToInt()) }.clickable { go(n.route) }, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp).clip(CircleShape).background(Brush.radialGradient(listOf(BP.Violet, BP.Midnight))).border(2.dp, BP.goldBrush, CircleShape), contentAlignment = Alignment.Center) {
                        Text(n.value.take(6), color = BP.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(n.label, color = BP.Champagne, fontSize = 12.sp, modifier = Modifier.background(Color(0x88070B1F), RoundedCornerShape(6.dp)).padding(4.dp))
                }
            }
        }
    }
}
