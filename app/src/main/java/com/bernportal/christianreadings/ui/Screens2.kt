@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.bernportal.christianreadings.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernportal.christianreadings.R
import com.bernportal.christianreadings.content.Library
import com.bernportal.christianreadings.content.Numbers
import com.bernportal.christianreadings.data.*
import com.bernportal.christianreadings.engine.*
import com.bernportal.christianreadings.util.AiClient
import com.bernportal.christianreadings.util.Net
import com.bernportal.christianreadings.util.PdfExport
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateFmt = SimpleDateFormat("d MMM yyyy, HH:mm", Locale.UK)

@Composable
fun NamesScreen(vm: AppVm) {
    val r = vm.report ?: return
    val p = r.p
    val names = buildList {
        add("Birth name" to p.birthName)
        if (p.currentName.isNotBlank()) add("Current legal name" to p.currentName)
        if (p.preferredName.isNotBlank()) add("Preferred name" to p.preferredName)
        if (p.nickname.isNotBlank()) add("Nickname" to p.nickname)
        p.otherNames.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { add("Other name" to it) }
        p.previousNames.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { add("Previous name" to it) }
    }
    var extra by remember { mutableStateOf("") }
    var extraLabel by remember { mutableStateOf("Professional name") }
    var tried by remember { mutableStateOf<Pair<String, String>?>(null) }
    var open by remember { mutableStateOf<Reading?>(null) }
    open?.let { rd ->
        Column { TextButton(onClick = { open = null }) { Text("‹ Back to names") }; ReadingView(rd, vm) }
        return
    }
    LazyColumnScreen {
        item { GoldTitle("Name & Identity Centre"); Sub("Compare the numbers of every name you use") }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Comparison", color = BP.Gold, fontWeight = FontWeight.Bold)
                Row { listOf("Name", "Expr", "Soul", "Pers").forEachIndexed { i, h -> Text(h, color = BP.Teal, modifier = Modifier.weight(if (i == 0) 2.2f else 1f), fontSize = 12.sp) } }
                (names + listOfNotNull(tried)).forEach { (label, n) ->
                    Row(Modifier.clickable { open = r.nameReading(label, n) }.padding(vertical = 6.dp)) {
                        Column(Modifier.weight(2.2f)) { Text(n, color = BP.Celestial, fontSize = 14.sp); Text(label, color = BP.Champagne, fontSize = 10.sp) }
                        listOf(r.num.expression(n).value, r.num.soulUrge(n).value, r.num.personality(n).value).forEach { Text("$it", color = BP.Gold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)) }
                    }
                }
                Sub("Tap a name to see its letter map and interpretation.")
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Visual name map — ${p.birthName}", color = BP.Gold, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    p.birthName.uppercase().filter { it.isLetter() || it == ' ' }.forEach { ch ->
                        if (ch == ' ') Spacer(Modifier.width(12.dp)) else Column(Modifier.clip(RoundedCornerShape(8.dp)).background(if (ch in "AEIOU") BP.Royal else Color(0x33FFFFFF)).padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$ch", color = BP.Celestial, fontWeight = FontWeight.Bold); Text("${r.num.letterValue(ch)}", color = BP.Gold, fontSize = 12.sp)
                        }
                    }
                }
                Sub("Purple = vowels (Soul Urge) · clear = consonants (Personality)")
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Try another name", color = BP.Gold, fontWeight = FontWeight.Bold)
                LabeledField(extraLabel, { extraLabel = it }, "Label (e.g. professional name)")
                LabeledField(extra, { extra = it }, "Name")
                Button(onClick = { if (extra.isNotBlank()) tried = extraLabel to extra.trim() }) { Text("Compare") }
                Sub("Save names permanently by editing your profile (Other names).")
            }
        }
        item { GlassCard { Body("Changing a name does not guarantee wealth, marriage, health, success or a changed destiny. \"A good name is rather to be chosen than great riches\" (Proverbs 22:1) — character matters more than letters.") } }
    }
}

@Composable
fun PersonalNumbersScreen(vm: AppVm) {
    val r = vm.report ?: return
    val labels = listOf("Telephone number", "House number", "Car registration", "Workplace number", "Other")
    var label by remember { mutableStateOf(labels[0]) }
    var value by remember { mutableStateOf("") }
    LazyColumnScreen {
        item { GoldTitle("Personal Numbers"); Sub("Telephone, house, car registration, workplace and more") }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { labels.forEach { l -> FilterChip(label == l, { label = l }, { Text(l) }) } }
                LabeledField(value, { value = it }, "Number or registration")
                Button(onClick = {
                    if (value.isNotBlank()) { vm.saveProfile(r.p.copy(personalNumbers = r.p.personalNumbers + PersonalNumber(label, value.trim()))); value = "" }
                }) { Text("Add") }
            }
        }
        items(r.p.personalNumbers.size) { i ->
            val pn = r.p.personalNumbers[i]
            val res = r.num.anyNumber(pn.value)
            val m = Numbers.get(res.value)
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("${pn.label}: ${pn.value}", color = BP.Champagne, fontWeight = FontWeight.Bold); Text("Vibration ${res.value} — ${m.title}", color = BP.Gold) }
                    IconButton(onClick = { vm.saveProfile(r.p.copy(personalNumbers = r.p.personalNumbers.filterIndexed { j, _ -> j != i })) }) { Icon(Icons.Filled.Delete, "Delete", tint = BP.Rose) }
                }
                KindChip(Kind.CALCULATED); Text(res.working, color = BP.Celestial, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp)); KindChip(Kind.TRADITIONAL); Body("${m.keywords}. Biblical association: ${Numbers.biblical[res.value] ?: m.biblical.substringBefore(".")}")
                Body("Harmony with your Life Path ${r.lifePath.value}: ${if (res.value == r.lifePath.value) "same number — a familiar vibration in the tradition." else if ((res.value + r.lifePath.value) % 2 == 0) "traditionally compatible (same odd/even quality)." else "a contrasting vibration — neither good nor bad, simply different."}")
            }
        }
        item { Sub("This is symbolic only. A phone, house or car number cannot bring luck or misfortune; \"the blessing of the LORD, it maketh rich\" (Proverbs 10:22).") }
    }
}

@Composable
fun CompatScreen(vm: AppVm) {
    val r = vm.report ?: return
    val people by vm.people.collectAsState(initial = emptyList())
    var adding by remember { mutableStateOf(false) }
    var view by remember { mutableStateOf<Reading?>(null) }
    var name by remember { mutableStateOf("") }; var d by remember { mutableStateOf("") }; var m by remember { mutableStateOf("") }; var y by remember { mutableStateOf("") }
    var hh by remember { mutableStateOf("") }; var mi by remember { mutableStateOf("") }; var city by remember { mutableStateOf("") }
    view?.let { Column { TextButton(onClick = { view = null }) { Text("‹ Back") }; ReadingView(it, vm) }; return }
    LazyColumnScreen {
        item { GoldTitle("Relationship Compatibility"); Sub("A reflective comparison — never a verdict on a relationship") }
        items(people.size) { i ->
            val o = people[i]; val pp = vm.personOf(o)
            GlassCard(Modifier.fillMaxWidth(), onClick = { view = Compatibility.reading(r, ProfileReport(pp, vm.settings)) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(pp.birthName, color = BP.Gold, fontWeight = FontWeight.Bold); Sub("${pp.dobText()} · tap for reading") }
                    IconButton(onClick = { vm.deletePerson(o) }) { Icon(Icons.Filled.Delete, "Delete", tint = BP.Rose) }
                }
            }
        }
        item {
            if (!adding) Button(onClick = { adding = true }) { Icon(Icons.Filled.Add, null); Text(" Add a person") }
            else GlassCard(Modifier.fillMaxWidth()) {
                LabeledField(name, { name = it }, "Full name")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabeledField(d, { d = it.filter(Char::isDigit).take(2) }, "Day", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                    LabeledField(m, { m = it.filter(Char::isDigit).take(2) }, "Month", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                    LabeledField(y, { y = it.filter(Char::isDigit).take(4) }, "Year", Modifier.weight(1.3f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabeledField(hh, { hh = it.filter(Char::isDigit).take(2) }, "Hour (optional)", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                    LabeledField(mi, { mi = it.filter(Char::isDigit).take(2) }, "Min", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                LabeledField(city, { city = it }, "Birth city (optional)")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val yy = y.toIntOrNull() ?: 0; val mm = m.toIntOrNull() ?: 0; val dd = d.toIntOrNull() ?: 0
                        if (name.isBlank() || !validDate(yy, mm, dd)) { vm.toast("Enter a name and a valid date"); return@Button }
                        val c = Cities.find(city)
                        val hasT = hh.toIntOrNull() in 0..23
                        vm.addPerson(Profile(birthName = name.trim(), year = yy, month = mm, day = dd, birthCity = city, birthLat = c?.lat, birthLon = c?.lon, utcOffset = c?.utc,
                            timeAccuracy = if (hasT) TimeAccuracy.EXACT else TimeAccuracy.UNKNOWN, hour = hh.toIntOrNull() ?: 12, minute = mi.toIntOrNull() ?: 0))
                        adding = false; name = ""; d = ""; m = ""; y = ""; hh = ""; mi = ""; city = ""
                    }) { Text("Save person") }
                    OutlinedButton(onClick = { adding = false }) { Text("Cancel") }
                }
                Sub("Their details stay on this device and can be deleted at any time.")
            }
        }
    }
}

@Composable
fun JournalScreen(vm: AppVm) {
    val entries by vm.journal.collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<JournalEntry?>(null) }
    var query by remember { mutableStateOf("") }
    var catFilter by remember { mutableStateOf<String?>(null) }
    val cats = listOf("Thoughts", "Dreams", "Goals", "Gratitude", "Reflections", "Experiences", "Questions", "Life events", "Personal growth", "Monthly reflection", "Reading reflection", "Prayer")
    val moods = listOf("Peaceful", "Joyful", "Grateful", "Hopeful", "Tired", "Anxious", "Sad", "Determined")
    editing?.let { e ->
        var title by remember(e.id) { mutableStateOf(e.title) }
        var body by remember(e.id) { mutableStateOf(e.body) }
        var cat by remember(e.id) { mutableStateOf(e.category) }
        var mood by remember(e.id) { mutableStateOf(e.mood) }
        var priv by remember(e.id) { mutableStateOf(e.isPrivate) }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).imePadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(R.drawable.ic_diary), null, Modifier.size(70.dp))
            GoldTitle(if (e.id == 0L) "New entry" else "Edit entry")
            LabeledField(title, { title = it }, "Title")
            LabeledField(body, { body = it }, "Write freely…", Modifier.heightIn(min = 180.dp), singleLine = false)
            Text("Category", color = BP.Champagne)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { cats.forEach { c -> FilterChip(cat == c, { cat = c }, { Text(c, fontSize = 12.sp) }) } }
            Text("Mood (your choice)", color = BP.Champagne)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { moods.forEach { md -> FilterChip(mood == md, { mood = md }, { Text(md, fontSize = 12.sp) }) } }
            Row(verticalAlignment = Alignment.CenterVertically) { Switch(priv, { priv = it }); Text("  Private (never shared with AI)", color = BP.Celestial) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.upsertJournal(e.copy(title = title.ifBlank { "Untitled" }, body = body, category = cat, mood = mood, isPrivate = priv)); editing = null }) { Text("Save") }
                OutlinedButton(onClick = { editing = null }) { Text("Cancel") }
                if (e.id != 0L) TextButton(onClick = { vm.deleteJournal(e); editing = null }) { Text("Delete", color = BP.Rose) }
            }
        }
        return
    }
    val shown = entries.filter { (catFilter == null || it.category == catFilter) && (query.isBlank() || it.title.contains(query, true) || it.body.contains(query, true)) }
    Box(Modifier.fillMaxSize()) {
        LazyColumnScreen {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.ic_diary), null, Modifier.size(64.dp)); Spacer(Modifier.width(8.dp))
                    Column { GoldTitle("Spiritual Journal"); Sub("${entries.size} entries · stored privately on this phone") }
                }
                LabeledField(query, { query = it }, "Search journal")
                Row(Modifier.padding(top = 6.dp).horizontalScrollRow()) {
                    FilterChip(catFilter == null, { catFilter = null }, { Text("All") }); cats.forEach { c -> Spacer(Modifier.width(6.dp)); FilterChip(catFilter == c, { catFilter = c }, { Text(c) }) }
                }
            }
            if (shown.isEmpty()) item { GlassCard { Body("No entries yet. Tap + to write your first reflection. \"Write the vision, and make it plain\" (Habakkuk 2:2).") } }
            items(shown.size) { i ->
                val e = shown[i]
                GlassCard(Modifier.fillMaxWidth(), onClick = { editing = e }) {
                    Text(e.title, color = BP.Gold, fontWeight = FontWeight.Bold)
                    Sub("${dateFmt.format(Date(e.date))} · ${e.category} · ${e.mood}${if (e.isPrivate) " · 🔒" else ""}")
                    Body(e.body.take(160))
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
        FloatingActionButton(onClick = { editing = JournalEntry(title = "", body = "", category = "Reflections", mood = "Peaceful") }, containerColor = BP.Gold,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)) { Icon(Icons.Filled.Add, "New entry", tint = BP.Night) }
    }
}

@Composable
private fun Modifier.horizontalScrollRow(): Modifier = this.then(Modifier.horizontalScroll(rememberScrollState()))

@Composable
fun HistoryScreen(vm: AppVm) {
    val saved by vm.saved.collectAsState(initial = emptyList())
    var open by remember { mutableStateOf<SavedReading?>(null) }
    var compare by remember { mutableStateOf<List<SavedReading>>(emptyList()) }
    var onlyBookmarks by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    open?.let { s ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            TextButton(onClick = { open = null }) { Text("‹ Back") }
            GoldTitle(s.title); Sub(dateFmt.format(Date(s.date)) + if (s.profileVersion != vm.store.profileVersion()) " · from an earlier profile version" else "")
            Spacer(Modifier.height(8.dp)); Body(s.content)
        }
        return
    }
    if (compare.size == 2) {
        Column(Modifier.fillMaxSize().padding(8.dp)) {
            TextButton(onClick = { compare = emptyList() }) { Text("‹ End comparison") }
            Row(Modifier.fillMaxSize()) {
                compare.forEach { s -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(6.dp)) { Text(s.title, color = BP.Gold, fontWeight = FontWeight.Bold); Sub(dateFmt.format(Date(s.date))); Text(s.content, color = BP.Celestial, fontSize = 12.sp) } }
            }
        }
        return
    }
    val list = saved.filter { !onlyBookmarks || it.bookmarked }
    LazyColumnScreen {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) { Image(painterResource(R.drawable.ic_library), null, Modifier.size(64.dp)); Spacer(Modifier.width(8.dp)); Column { GoldTitle("Reading History"); Sub("Saved readings, bookmarks and comparisons") } }
            Row { FilterChip(onlyBookmarks, { onlyBookmarks = !onlyBookmarks }, { Text("Bookmarked only") }) }
            if (compare.size == 1) Sub("Select one more reading to compare side by side.")
        }
        if (list.isEmpty()) item { GlassCard { Body("Nothing saved yet. Use “Save” on any reading.") } }
        items(list.size) { i ->
            val s = list[i]
            GlassCard(Modifier.fillMaxWidth(), onClick = { open = s }) {
                Text(s.title, color = BP.Gold, fontWeight = FontWeight.Bold); Sub("${s.type} · ${dateFmt.format(Date(s.date))}")
                Row {
                    IconButton(onClick = { vm.toggleBookmark(s) }) { Icon(if (s.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, "Bookmark", tint = BP.Gold) }
                    IconButton(onClick = { compare = (compare + s).distinct().take(2) }) { Icon(Icons.Filled.CompareArrows, "Compare", tint = BP.Teal) }
                    IconButton(onClick = { ctx.startActivity(PdfExport.shareText(s.content)) }) { Icon(Icons.Filled.Share, "Export", tint = BP.Champagne) }
                    IconButton(onClick = { vm.deleteSaved(s) }) { Icon(Icons.Filled.Delete, "Delete", tint = BP.Rose) }
                }
            }
        }
    }
}

@Composable
fun CalendarScreen(vm: AppVm) {
    val r = vm.report
    val events = vm.events
    val months = listOf(2026 to 12) + (1..12).map { 2027 to it } + (1..12).map { 2028 to it }
    var idx by remember {
        val t = today(); mutableIntStateOf(months.indexOfFirst { it.first == t[0] && it.second == t[1] }.coerceAtLeast(0))
    }
    var typeFilter by remember { mutableStateOf<String?>(null) }
    val (y, m) = months[idx]
    val list = events.filter { it.year == y && it.month == m && (typeFilter == null || it.type == typeFilter) }
    LazyColumnScreen {
        item {
            GoldTitle("Cosmic & Prophetic Calendar"); Sub("December 2026 – December 2028 · astronomy calculated offline; eclipses from NASA")
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (idx > 0) idx-- }) { Icon(Icons.Filled.ChevronLeft, "Previous", tint = BP.Gold) }
                Text("${ProfileReport.monthName(m)} $y", color = BP.Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                IconButton(onClick = { if (idx < months.size - 1) idx++ }) { Icon(Icons.Filled.ChevronRight, "Next", tint = BP.Gold) }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(null, "Moon", "Ingress", "Station", "Eclipse").forEach { t -> FilterChip(typeFilter == t, { typeFilter = t }, { Text(t ?: "All") }) }
            }
        }
        item { MonthGrid(y, m, events.filter { it.year == y && it.month == m }, r) }
        if (r != null) item {
            val pm = r.personalMonth(y, m)
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Prophetic focus for the month", color = BP.Gold, fontWeight = FontWeight.Bold)
                KindChip(Kind.REFLECTIVE)
                val v = com.bernportal.christianreadings.content.Scripture.pick(y * 12 + m, com.bernportal.christianreadings.content.Scripture.themeForNumber[pm])
                Body("Personal Month $pm — ${Numbers.personalMonth[pm]!!.first}. Pray over: ${Numbers.personalMonth[pm]!!.second}\n“${v.text}” — ${v.ref}")
                Sub("This is a Scripture-based focus for prayer, not a prediction of events.")
            }
        }
        if (events.isEmpty()) item { Sub("Calculating events…") }
        items(list.size) { i ->
            val e = list[i]
            GlassCard(Modifier.fillMaxWidth()) {
                Text("${e.day} ${ProfileReport.monthShort(e.month)} · ${e.title}", color = BP.Champagne, fontWeight = FontWeight.Bold)
                KindChip(Kind.CALCULATED); Body(e.detail)
                KindChip(Kind.SYMBOLIC); Body(symbolicFor(e))
                Sub("Reflection: ${reflectionFor(e)}")
            }
        }
    }
}

fun symbolicFor(e: SkyEvent): String = when {
    e.title.startsWith("New Moon") -> "Traditionally a time of beginnings and intention-setting. Commit new plans to the Lord (Proverbs 16:3)."
    e.title.startsWith("Full Moon") -> "Traditionally a time of fullness and completion. Give thanks for what has grown."
    e.type == "Eclipse" -> "Eclipses have long been read as moments of change. Scripture reminds us the Creator rules the heavens (Psalm 19:1)."
    e.type == "Station" && e.title.contains("retrograde") -> "Traditionally a time to review, revise and reflect rather than rush."
    e.type == "Station" -> "Traditionally a time when delayed matters move forward again."
    e.type == "Ingress" -> "A change of emphasis in the tradition toward the themes of the new sign."
    else -> "A quieter phase of the lunar cycle."
}

fun reflectionFor(e: SkyEvent): String = when (e.type) {
    "Moon" -> "What am I beginning or completing with God this fortnight?"
    "Eclipse" -> "What change do I need to surrender to God?"
    "Station" -> "What needs reviewing before I move forward?"
    else -> "Where is my focus shifting?"
}

@Composable
fun MonthGrid(y: Int, m: Int, evs: List<SkyEvent>, r: ProfileReport?) {
    val cal = java.util.Calendar.getInstance().apply { set(y, m - 1, 1) }
    val firstDow = (cal.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7 // Monday = 0
    val dim = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    GlassCard(Modifier.fillMaxWidth()) {
        Row { listOf("M", "T", "W", "T", "F", "S", "S").forEach { Text(it, color = BP.Teal, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp) } }
        val cells = List(firstDow) { 0 } + (1..dim).toList()
        cells.chunked(7).forEach { week ->
            Row {
                week.forEach { d ->
                    Column(Modifier.weight(1f).padding(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (d > 0) {
                            val ev = evs.filter { it.day == d }
                            Text("$d", color = BP.Celestial, fontSize = 13.sp)
                            Text(ev.joinToString("") { e -> when { e.title.startsWith("New") -> "●"; e.title.startsWith("Full") -> "○"; e.type == "Eclipse" -> "◐"; e.type == "Station" -> "℞"; e.type == "Ingress" -> "→"; else -> "" } }.take(3), color = BP.Gold, fontSize = 10.sp)
                            r?.let { Text("${it.personalDay(y, m, d)}", color = BP.Champagne.copy(alpha = 0.6f), fontSize = 9.sp) }
                        }
                    }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Sub("● new moon ○ full moon ◐ eclipse ℞ station → ingress · small number = your personal day")
    }
}

@Composable
fun LibraryScreen(vm: AppVm) {
    var q by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf<String?>(null) }
    var open by remember { mutableStateOf<com.bernportal.christianreadings.content.Article?>(null) }
    open?.let { a ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            TextButton(onClick = { open = null }) { Text("‹ Library") }
            Sub(a.category); GoldTitle(a.title); Spacer(Modifier.height(8.dp)); Body(a.body)
        }
        return
    }
    val res = Library.search(q).filter { cat == null || it.category == cat }
    LazyColumnScreen {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) { Image(painterResource(R.drawable.ic_dictionary), null, Modifier.size(64.dp)); Spacer(Modifier.width(8.dp)); Column { GoldTitle("Knowledge Library"); Sub("${Library.articles.size} articles · fully offline · searchable") } }
            LabeledField(q, { q = it }, "Search everything (e.g. Saturn, grace, 7, Lo Shu)")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(cat == null, { cat = null }, { Text("All") })
                Library.articles.map { it.category }.distinct().forEach { c -> FilterChip(cat == c, { cat = c }, { Text(c, fontSize = 12.sp) }) }
            }
        }
        items(res.size) { i -> GlassCard(Modifier.fillMaxWidth(), onClick = { open = res[i] }) { Text(res[i].title, color = BP.Champagne, fontWeight = FontWeight.Bold); Sub(res[i].category + " · " + res[i].body.take(90) + "…") } }
    }
}

@Composable
fun AiScreen(vm: AppVm) {
    val ctx = LocalContext.current
    val modes = listOf("Personal Life Guide", "Numerology Guide", "Astrology Guide", "Spiritual Reflection Guide", "Scripture & Prayer", "Relationship Reflection", "Career Reflection", "Yearly Guide", "Personal Growth Mentor", "Journal Reflection Assistant")
    var mode by remember { mutableStateOf(modes[0]) }
    val session = mode
    val msgs by vm.dao.chat(session).collectAsState(initial = emptyList())
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val clip = LocalClipboardManager.current
    val s = vm.settings
    val online = remember { Net.online(ctx) }
    LaunchedEffect(msgs.size) { if (msgs.isNotEmpty()) listState.animateScrollToItem(msgs.size) }

    fun context(): String? {
        val r = vm.report ?: return null
        if (!s.aiProfileAccess) return null
        val sb = StringBuilder()
        sb.append("Name: ${r.p.firstName}. Life Path ${r.lifePath.value}, Birthday ${r.birthday.value}, Expression ${r.expression.value}, Soul Urge ${r.soul.value}, Personality ${r.personality.value}, Maturity ${r.maturity.value}. ")
        sb.append("Personal Year 2027: ${r.personalYear(2027).value}; 2028: ${r.personalYear(2028).value}. ")
        sb.append("Sun ${r.sunSign.name}, Moon ${r.moonSign.name}${if (!r.chart.moonSignCertain) " (uncertain)" else ""}, Rising ${r.rising?.name ?: "unknown (no birth time)"}. ")
        sb.append("Chinese: ${r.chinese.element} ${r.chinese.animal}. Lo Shu missing: ${r.loShu.missing.joinToString()}.")
        return sb.toString()
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_help), null, Modifier.size(52.dp)); Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("Bernportal AI Life Guide", color = BP.Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(if (s.aiApiKey.isBlank()) "Add your AI key in Settings to start" else if (!online) "Connection unavailable — AI needs internet" else if (s.aiProfileAccess) "Profile sharing ON" else "Profile sharing OFF (general answers)",
                    color = if (online && s.aiApiKey.isNotBlank()) BP.Teal else Color(0xFFFFB74D), fontSize = 12.sp)
            }
            IconButton(onClick = { scope.launch { vm.dao.clearChat(session) } }) { Icon(Icons.Filled.DeleteSweep, "Clear", tint = BP.Rose) }
        }
        Row(Modifier.horizontalScrollRow().padding(horizontal = 8.dp)) { modes.forEach { md -> FilterChip(mode == md, { mode = md }, { Text(md, fontSize = 12.sp) }, Modifier.padding(horizontal = 3.dp)) } }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState, contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (msgs.isEmpty()) item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Body("Ask about your numbers, chart, 2027–2028, Scripture or personal growth. The guide separates calculation from interpretation and never makes guaranteed predictions.")
                    Spacer(Modifier.height(6.dp))
                    listOf("What does my Life Path mean for 2027?", "Give me a Scripture plan for my Personal Year", "How do my Sun and Moon signs relate?", "Help me set three goals for 2028", "Explain my Lo Shu grid", "What does the Bible say about astrology?")
                        .forEach { qq -> SuggestionChip(onClick = { input = qq }, label = { Text(qq, fontSize = 12.sp) }) }
                }
            }
            items(msgs, key = { it.id }) { mm ->
                val mine = mm.role == "user"
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                    Column(Modifier.fillMaxWidth(0.88f).clip(RoundedCornerShape(16.dp)).background(if (mine) BP.Royal else Color(0x33FFFFFF)).padding(12.dp)) {
                        if (!mine) KindChip(Kind.AI)
                        Text(mm.text, color = BP.Celestial, fontSize = 15.sp)
                        if (!mine) Row {
                            TextButton(onClick = { clip.setText(AnnotatedString(mm.text)) }) { Text("Copy", fontSize = 12.sp) }
                            TextButton(onClick = { ctx.startActivity(PdfExport.shareText(mm.text)) }) { Text("Share", fontSize = 12.sp) }
                            TextButton(onClick = { vm.saveReading(Reading("AI: $mode", dateFmt.format(Date(mm.date)), listOf(Section("Answer", Kind.AI, mm.text)))) }) { Text("Save", fontSize = 12.sp) }
                            TextButton(onClick = { vm.upsertJournal(JournalEntry(title = "AI reflection: $mode", body = mm.text, category = "Reading reflection", mood = "Hopeful")); vm.toast("Added to journal") }) { Text("Journal", fontSize = 12.sp) }
                            TextButton(onClick = { vm.exportPdf(ctx, listOf(Reading("AI Life Guide — $mode", dateFmt.format(Date(mm.date)), listOf(Section("Answer", Kind.AI, mm.text))))) }) { Text("PDF", fontSize = 12.sp) }
                        }
                    }
                }
            }
            if (busy) item { Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(20.dp), color = BP.Gold); Text("  Reflecting…", color = BP.Champagne) } }
        }
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(input, { input = it }, Modifier.weight(1f), placeholder = { Text("Ask the guide…") }, maxLines = 4)
            IconButton(enabled = !busy && input.isNotBlank(), onClick = {
                val q = input.trim(); input = ""
                scope.launch {
                    vm.dao.insertChat(ChatMessage(session = session, role = "user", text = q))
                    if (s.aiApiKey.isBlank()) { vm.dao.insertChat(ChatMessage(session = session, role = "assistant", text = "To use the AI guide, add your Anthropic API key in Settings › AI. All other readings work fully offline.")); return@launch }
                    if (!Net.online(ctx)) { vm.dao.insertChat(ChatMessage(session = session, role = "assistant", text = "You appear to be offline. AI sessions need internet; your readings, journal and library still work offline.")); return@launch }
                    busy = true
                    try {
                        var extra = context()
                        if (s.aiJournalAccess && mode == "Journal Reflection Assistant") {
                            val j = vm.dao.journalList().filter { !it.isPrivate }.take(5).joinToString("\n") { "- ${it.title}: ${it.body.take(300)}" }
                            extra = (extra ?: "") + "\nRecent non-private journal entries the user allowed:\n$j"
                        }
                        val hist = vm.dao.chatList(session).takeLast(16).map { it.role to it.text }
                        val ans = AiClient.ask(s.aiApiKey, s.aiModel, AiClient.systemPrompt(mode, extra), hist)
                        vm.dao.insertChat(ChatMessage(session = session, role = "assistant", text = ans))
                    } catch (e: Exception) {
                        vm.dao.insertChat(ChatMessage(session = session, role = "assistant", text = "Sorry — the AI could not answer: ${e.message}"))
                    } finally { busy = false }
                }
            }) { Icon(Icons.Filled.Send, "Send", tint = BP.Gold) }
        }
    }
}

@Composable
fun ReportsScreen(vm: AppVm) {
    val ctx = LocalContext.current
    val r = vm.report ?: return
    LazyColumnScreen {
        item { Image(painterResource(R.drawable.ic_backup), null, Modifier.size(80.dp)); GoldTitle("Reports & Backup"); Sub("Premium PDF reports with celestial cover art") }
        val opts = listOf(
            "Complete personal report (all sections)" to { vm.fullReport() },
            "Life Blueprint only" to { listOf(r.fullReading()) },
            "Numerology report" to { listOf(r.lifePathReading(), r.coreNumbersReading(), r.pinnaclesReading(), r.loShuReading()) },
            "Astrology & Chinese report" to { listOf(r.astrologyReading(), r.chineseReading()) },
            "Dec 2026 – 2028 guide with all months" to { listOf(r.monthReading(2026, 12), r.yearReading(2027)) + (1..12).map { r.monthReading(2027, it) } + listOf(r.yearReading(2028)) + (1..12).map { r.monthReading(2028, it) } }
        )
        items(opts.size) { i ->
            GlassCard(Modifier.fillMaxWidth(), onClick = { vm.exportPdf(ctx, opts[i].second()) }) {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.PictureAsPdf, null, tint = BP.Gold); Spacer(Modifier.width(10.dp)); Text(opts[i].first, color = BP.Champagne, fontSize = 16.sp) }
            }
        }
        item { GlassCard(Modifier.fillMaxWidth(), onClick = { vm.exportData(ctx) }) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.CloudUpload, null, tint = BP.Teal); Spacer(Modifier.width(10.dp)); Text("Export all my data (JSON backup)", color = BP.Champagne, fontSize = 16.sp) } } }
    }
}

@Composable
fun AchievementsScreen(vm: AppVm) {
    val all = listOf(
        "Cosmic Explorer" to "Created your birth profile", "Number Discoverer" to "Opened the Numerology Centre", "Zodiac Explorer" to "Explored your birth chart",
        "Life Blueprint Completed" to "Read your full personal reading", "Inner Reflection" to "Wrote your first journal entry", "Gratitude Practice" to "Wrote a gratitude entry",
        "Yearly Journey" to "Opened both the 2027 and 2028 guides", "Personal Growth" to "Reached 5 milestones", "Cosmic Scholar" to "Visited the Knowledge Library",
        "Scripture Seeker" to "Opened Bible & Declarations", "Faithful Journaler" to "Wrote 7 journal entries", "Blueprint Keeper" to "Saved a reading"
    )
    val journal by vm.journal.collectAsState(initial = emptyList())
    val saved by vm.saved.collectAsState(initial = emptyList())
    LaunchedEffect(journal.size, saved.size, vm.achievements.size) {
        if (journal.size >= 7) vm.unlock("Faithful Journaler"); if (saved.isNotEmpty()) vm.unlock("Blueprint Keeper"); if (vm.achievements.size >= 5) vm.unlock("Personal Growth")
    }
    LazyColumnScreen {
        item { Row(verticalAlignment = Alignment.CenterVertically) { ProgressRing(vm.achievements.size / all.size.toFloat(), "${vm.achievements.size}/${all.size}"); Spacer(Modifier.width(12.dp)); Column { GoldTitle("Growth Journey"); Sub("Rewards for reflection, not for dependence on readings") } } }
        items(all.size) { i ->
            val (n, d) = all[i]; val got = n in vm.achievements
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (got) Icons.Filled.EmojiEvents else Icons.Filled.Lock, null, tint = if (got) BP.Gold else Color.Gray, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(12.dp)); Column { Text(n, color = if (got) BP.Gold else BP.Champagne.copy(alpha = 0.6f), fontWeight = FontWeight.Bold); Sub(d) }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(vm: AppVm) {
    val ctx = LocalContext.current
    val s = vm.settings
    var key by remember { mutableStateOf(s.aiApiKey) }
    var model by remember { mutableStateOf(s.aiModel) }
    var pin by remember { mutableStateOf(s.pin) }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> vm.setReminder(ctx, ok) }
    fun up(n: Settings) = vm.updateSettings(n)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Image(painterResource(R.drawable.ic_settings), null, Modifier.size(60.dp)); Spacer(Modifier.width(8.dp)); GoldTitle("Settings") }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Reading traditions", color = BP.Gold, fontWeight = FontWeight.Bold)
            Choice("Numerology system", listOf("Pythagorean", "Chaldean"), s.numerologySystem) { up(s.copy(numerologySystem = it)) }
            Toggle("Count Y as a vowel", s.yAsVowel) { up(s.copy(yAsVowel = it)) }
            Choice("Zodiac", listOf("Tropical", "Sidereal"), s.zodiacSystem) { up(s.copy(zodiacSystem = it)) }
            Choice("House system", listOf("Whole Sign", "Equal"), s.houseSystem) { up(s.copy(houseSystem = it)) }
            Choice("Reading depth", listOf("Short", "Standard", "Deep", "Full blueprint"), listOf("Short", "Standard", "Deep", "Full blueprint")[s.readingDepth]) { up(s.copy(readingDepth = listOf("Short", "Standard", "Deep", "Full blueprint").indexOf(it))) }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Experience", color = BP.Gold, fontWeight = FontWeight.Bold)
            Toggle("Cinematic opening on launch", s.cinematicIntro) { up(s.copy(cinematicIntro = it)) }
            Toggle("Ambient sound in the opening", s.ambientSound) { up(s.copy(ambientSound = it)) }
            Toggle("Animations (off = reduced motion)", s.animations) { up(s.copy(animations = it)) }
            Toggle("Low-performance mode", s.lowPerformance) { up(s.copy(lowPerformance = it)) }
            OutlinedButton(onClick = { vm.introDone = false }) { Text("Replay the opening now") }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Notifications", color = BP.Gold, fontWeight = FontWeight.Bold)
            Toggle("Morning personal guide (7:30)", s.dailyReminder) { on ->
                if (on && Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS) else vm.setReminder(ctx, on)
            }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("AI Life Guide", color = BP.Gold, fontWeight = FontWeight.Bold)
            Sub("The AI guide uses your own Anthropic API key (console.anthropic.com). The key is stored only on this device.")
            LabeledField(key, { key = it.trim() }, "API key")
            LabeledField(model, { model = it.trim() }, "Model")
            Button(onClick = { up(s.copy(aiApiKey = key, aiModel = model.ifBlank { "claude-sonnet-5-5" })); vm.toast("AI settings saved") }) { Text("Save AI settings") }
            Toggle("Share my profile numbers & chart with the AI", s.aiProfileAccess) { up(s.copy(aiProfileAccess = it)) }
            Toggle("Allow Journal Reflection mode to read non-private entries", s.aiJournalAccess) { up(s.copy(aiJournalAccess = it)) }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("App lock", color = BP.Gold, fontWeight = FontWeight.Bold)
            LabeledField(pin, { pin = it.filter(Char::isDigit).take(8) }, "PIN (4–8 digits, blank = no lock)", keyboard = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
            Button(onClick = { if (pin.isEmpty() || pin.length >= 4) { up(s.copy(pin = pin)); vm.toast(if (pin.isEmpty()) "Lock removed" else "PIN lock set") } else vm.toast("PIN must be 4–8 digits") }) { Text("Save PIN") }
        }
    }
}

@Composable
fun Toggle(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, color = BP.Celestial, modifier = Modifier.weight(1f)); Switch(value, onChange, colors = SwitchDefaults.colors(checkedThumbColor = BP.Gold, checkedTrackColor = BP.Royal))
    }
}

@Composable
fun Choice(label: String, options: List<String>, value: String, onPick: (String) -> Unit) {
    Text(label, color = BP.Champagne, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { options.forEach { o -> FilterChip(value == o, { onPick(o) }, { Text(o) }) } }
}

@Composable
fun PrivacyScreen(vm: AppVm) {
    val ctx = LocalContext.current
    var confirm by remember { mutableStateOf(false) }
    LazyColumnScreen {
        item { GoldTitle("Privacy & Your Data") }
        val points = listOf(
            "Local-first" to "Your birth profile, readings, journal and history are stored only in this app's private storage on your phone.",
            "No online sharing by default" to "All numerology, astrology, Chinese astrology and readings are calculated on the device. Nothing is sent anywhere unless you use the AI guide.",
            "AI is opt-in" to "The AI guide sends only your question and — only if you allow it — a short summary of your numbers and signs. Private journal entries are never sent.",
            "No GPS" to "Location is typed manually. The app never asks for location permission.",
            "No ads, no selling" to "The app contains no advertising and never sells or shares personal profiles.",
            "App lock" to "Set a PIN in Settings to lock the app."
        )
        items(points.size) { i -> GlassCard(Modifier.fillMaxWidth()) { Text(points[i].first, color = BP.Gold, fontWeight = FontWeight.Bold); Body(points[i].second) } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.exportData(ctx) }) { Text("Export my data") }
                OutlinedButton(onClick = { confirm = true }) { Text("Delete all data", color = BP.Rose) }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Delete everything?") },
        text = { Text("This permanently deletes your profile, journal, saved readings, AI chats and compatibility profiles from this device. It cannot be undone.") },
        confirmButton = { TextButton(onClick = { confirm = false; vm.wipeAll() }) { Text("Delete permanently", color = BP.Rose) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
}

@Composable
fun AboutScreen(vm: AppVm) {
    val ctx = LocalContext.current
    LazyColumnScreen {
        item { Image(painterResource(R.drawable.emblem), "Prophet Bern", Modifier.fillMaxWidth().height(230.dp)) }
        item {
            GoldTitle("Bernportal Christian Readings", 24, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("Christian Reading 2027/2028 · v1.0", color = BP.Champagne, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("BERNPORTAL SYSTEM INNOVATION", color = BP.Gold, letterSpacing = 2.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Body("Discover your numbers. Explore your stars. Reflect on your journey.\n\nIn all of these, \"Jesus Christ is the way, the truth and the life\" (John 14:6). This app is a companion for reflection; it can never replace the Bible, prayer or Jesus Christ.")
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Responsible guidance", color = BP.Gold, fontWeight = FontWeight.Bold)
                Body("Readings are symbolic, traditional, spiritual and reflective material — not scientifically proven predictions. The app never claims to determine your future, death, illness, pregnancy, marriage, wealth, a partner's loyalty, curses or spiritual attacks, and never asks for payment to remove 'spiritual danger'. For medical, legal, financial or mental-health matters, please consult a qualified professional.")
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Calculation sources", color = BP.Gold, fontWeight = FontWeight.Bold)
                Body("Sun & Moon: J. Meeus, Astronomical Algorithms. Planets: NASA JPL Approximate Positions of the Planets (1800–2050). Eclipses: NASA / Espenak & Meeus Five Millennium Canon. Scripture: King James Version (public domain).")
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                IconTile(R.drawable.ic_contact, "Contact Us") { runCatching { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).putExtra(Intent.EXTRA_SUBJECT, "Bernportal Christian Readings feedback")) } }
                IconTile(R.drawable.ic_help, "Help & Support") { ctx.startActivity(PdfExport.shareText("I'm using Bernportal Christian Readings 2027/2028 by Bernportal System Innovation.")) }
                IconTile(R.drawable.ic_more, "Share App") { ctx.startActivity(PdfExport.shareText("Bernportal Christian Readings 2027/2028 — Bernportal System Innovation")) }
            }
        }
    }
}
