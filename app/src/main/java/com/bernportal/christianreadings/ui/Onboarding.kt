@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.bernportal.christianreadings.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernportal.christianreadings.R
import com.bernportal.christianreadings.data.*
import java.util.Calendar

/** Validates a calendar date (Gregorian). */
fun validDate(y: Int, m: Int, d: Int): Boolean {
    if (y < 1800 || y > Calendar.getInstance().get(Calendar.YEAR) || m !in 1..12 || d < 1) return false
    val dim = intArrayOf(31, if ((y % 4 == 0 && y % 100 != 0) || y % 400 == 0) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    return d <= dim[m - 1]
}

@Composable
fun CelestialSteps(step: Int, total: Int, labels: List<String>) {
    Column {
        Canvas(Modifier.fillMaxWidth().height(36.dp)) {
            val gap = size.width / (total - 1).coerceAtLeast(1)
            drawLine(BP.Champagne.copy(alpha = 0.3f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 3f)
            drawLine(BP.Gold, Offset(0f, size.height / 2), Offset(gap * step, size.height / 2), 4f)
            for (i in 0 until total) {
                val c = Offset(gap * i, size.height / 2)
                if (i <= step) drawCircle(BP.Gold.copy(alpha = 0.35f), 18f, c)
                drawCircle(if (i <= step) BP.Gold else Color(0xFF3A3F6B), 10f, c)
            }
        }
        Text("Step ${step + 1} of $total · ${labels[step]}", color = BP.Champagne, fontSize = 13.sp)
    }
}

@Composable
fun Onboarding(vm: AppVm, existing: Profile?, onDone: () -> Unit) {
    val labels = listOf("Welcome", "Date of birth", "Birth name", "Current location", "Place of birth", "Time of birth", "Other names", "Review")
    var step by remember { mutableIntStateOf(if (existing != null) 1 else 0) }
    val e = existing ?: Profile()
    var day by remember { mutableStateOf(if (e.day > 0) e.day.toString() else "") }
    var month by remember { mutableStateOf(if (e.month > 0) e.month.toString() else "") }
    var year by remember { mutableStateOf(if (e.year > 0) e.year.toString() else "") }
    var name by remember { mutableStateOf(e.birthName) }
    var cCity by remember { mutableStateOf(e.currentCity) }; var cRegion by remember { mutableStateOf(e.currentRegion) }; var cCountry by remember { mutableStateOf(e.currentCountry) }
    var bCity by remember { mutableStateOf(e.birthCity) }; var bRegion by remember { mutableStateOf(e.birthRegion) }; var bCountry by remember { mutableStateOf(e.birthCountry) }
    var lat by remember { mutableStateOf(e.birthLat?.toString() ?: "") }; var lon by remember { mutableStateOf(e.birthLon?.toString() ?: "") }
    var utc by remember { mutableStateOf(e.utcOffset?.toString() ?: "") }
    var acc by remember { mutableStateOf(e.timeAccuracy) }
    var hour by remember { mutableStateOf(if (e.timeAccuracy != TimeAccuracy.UNKNOWN) e.hour.toString() else "") }
    var minute by remember { mutableStateOf(if (e.timeAccuracy != TimeAccuracy.UNKNOWN) e.minute.toString().padStart(2, '0') else "") }
    var curName by remember { mutableStateOf(e.currentName) }; var pref by remember { mutableStateOf(e.preferredName) }
    var nick by remember { mutableStateOf(e.nickname) }; var other by remember { mutableStateOf(e.otherNames) }; var prev by remember { mutableStateOf(e.previousNames) }
    var error by remember { mutableStateOf<String?>(null) }

    fun build() = Profile(
        birthName = name.trim(), year = year.toIntOrNull() ?: 0, month = month.toIntOrNull() ?: 0, day = day.toIntOrNull() ?: 0,
        currentCity = cCity.trim(), currentRegion = cRegion.trim(), currentCountry = cCountry.trim(),
        birthCity = bCity.trim(), birthRegion = bRegion.trim(), birthCountry = bCountry.trim(),
        birthLat = lat.toDoubleOrNull(), birthLon = lon.toDoubleOrNull(), utcOffset = utc.toDoubleOrNull(),
        timeAccuracy = acc, hour = hour.toIntOrNull()?.coerceIn(0, 23) ?: 12, minute = minute.toIntOrNull()?.coerceIn(0, 59) ?: 0,
        currentName = curName.trim(), preferredName = pref.trim(), nickname = nick.trim(), otherNames = other.trim(), previousNames = prev.trim(),
        createdAt = existing?.createdAt ?: System.currentTimeMillis(), personalNumbers = existing?.personalNumbers ?: emptyList()
    )

    fun validate(): String? = when (step) {
        1 -> if (!validDate(year.toIntOrNull() ?: 0, month.toIntOrNull() ?: 0, day.toIntOrNull() ?: 0)) "Please enter a real date (day 1–31, month 1–12, four-digit year, not in the future)." else null
        2 -> if (name.trim().split(Regex("\\s+")).count { it.any(Char::isLetter) } < 1) "Please enter your full birth name." else null
        3 -> if (cCity.isBlank() && cCountry.isBlank()) "Please enter at least your current city or country." else null
        5 -> if (acc != TimeAccuracy.UNKNOWN && (hour.toIntOrNull() !in 0..23 || minute.toIntOrNull() !in 0..59)) "Enter the hour (0–23) and minute (0–59) in 24-hour time." else null
        else -> null
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).imePadding(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CelestialSteps(step, labels.size, labels)
        when (step) {
            0 -> {
                Image(painterResource(R.drawable.emblem), null, Modifier.fillMaxWidth().height(200.dp))
                GoldTitle("Welcome to Bernportal Christian Readings", 24)
                Body("Discover your numbers, explore your stars and reflect on your journey — always anchored in Scripture. \"Jesus Christ is the way, the truth and the life\" (John 14:6).")
                Body("To prepare your personal reading we will ask for your date of birth, full birth name and current location. Birth place and time are optional but make your chart more complete.")
                GlassCard { Sub("Everything you enter stays on this phone. Nothing is shared with any online AI unless you switch that on yourself in Settings.") }
            }
            1 -> {
                GoldTitle("Your date of birth")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledField(day, { day = it.filter(Char::isDigit).take(2) }, "Day", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                    LabeledField(month, { month = it.filter(Char::isDigit).take(2) }, "Month", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                    LabeledField(year, { year = it.filter(Char::isDigit).take(4) }, "Year", Modifier.weight(1.4f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                Sub("Your date of birth gives your Life Path, Birthday Number, personal cycles, Sun sign, Chinese sign and Lo Shu grid.")
            }
            2 -> {
                GoldTitle("Your full birth name")
                LabeledField(name, { name = it }, "Full name at birth (all given, middle and surnames)")
                Sub("Birth-name numerology traditionally uses the full name as written on your birth record — including names you may not normally use.")
            }
            3 -> {
                GoldTitle("Where are you now?")
                LabeledField(cCity, { cCity = it }, "City / town"); LabeledField(cRegion, { cRegion = it }, "Region / county (optional)"); LabeledField(cCountry, { cCountry = it }, "Country")
                Sub("Manual entry only — the app never requires GPS.")
            }
            4 -> {
                GoldTitle("Place of birth (optional)")
                LabeledField(bCity, { bCity = it }, "Birth town / city")
                val matches = Cities.search(bCity).filter { !it.name.equals(bCity, true) }
                if (matches.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    matches.forEach { c -> AssistChip(onClick = { bCity = c.name; bCountry = c.country; lat = c.lat.toString(); lon = c.lon.toString(); if (utc.isBlank()) utc = c.utc.toString() }, label = { Text("${c.name}, ${c.country}") }) }
                }
                LabeledField(bRegion, { bRegion = it }, "Region (optional)"); LabeledField(bCountry, { bCountry = it }, "Country")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledField(lat, { lat = it }, "Latitude (N +)", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    LabeledField(lon, { lon = it }, "Longitude (E +)", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                LabeledField(utc, { utc = it }, "UTC offset at birth (e.g. 1 for Nigeria, 0 for UK winter, 1 for UK summer)", keyboard = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Sub("Pick a city to fill coordinates automatically, or type them. Check daylight-saving time for the birth date. Skip if unknown.")
            }
            5 -> {
                GoldTitle("Time of birth (optional)")
                TimeAccuracy.values().forEach { a ->
                    Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(acc == a, { acc = a }); Text(a.label, color = BP.Celestial) }
                }
                if (acc != TimeAccuracy.UNKNOWN) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledField(hour, { hour = it.filter(Char::isDigit).take(2) }, "Hour (0–23)", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                    LabeledField(minute, { minute = it.filter(Char::isDigit).take(2) }, "Minute", Modifier.weight(1f), keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                Sub("Birth time matters for the Ascendant (rising sign) and houses, which change every few minutes. If unknown, these are honestly marked as unavailable and the Moon sign is checked for certainty.")
            }
            6 -> {
                GoldTitle("Other names (optional)")
                LabeledField(curName, { curName = it }, "Current legal name"); LabeledField(pref, { pref = it }, "Preferred name")
                LabeledField(nick, { nick = it }, "Nickname"); LabeledField(other, { other = it }, "Other commonly used names (comma separated)")
                LabeledField(prev, { prev = it }, "Previous names (optional)")
            }
            7 -> {
                GoldTitle("Your birth profile card")
                val p = build()
                GlassCard(Modifier.fillMaxWidth()) {
                    Text(p.birthName, color = BP.Gold, fontSize = 20.sp)
                    Body("Born ${p.dobText()}${if (p.hasTime) " at %02d:%02d".format(p.hour, p.minute) + (if (p.timeAccuracy == TimeAccuracy.APPROX) " (approx.)" else "") else " · time unknown"}")
                    Body("Birth place: ${listOf(p.birthCity, p.birthCountry).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "not given" }}${if (p.hasBirthPlace) " (%.2f, %.2f)".format(p.birthLat, p.birthLon) else ""}")
                    Body("Current location: ${listOf(p.currentCity, p.currentRegion, p.currentCountry).filter { it.isNotBlank() }.joinToString(", ")}")
                    if (p.preferredName.isNotBlank()) Body("Preferred name: ${p.preferredName}")
                }
                Sub("You can edit your profile at any time from the menu; readings regenerate automatically.")
            }
        }
        error?.let { Text(it, color = Color(0xFFFF8A80)) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (step > 0) OutlinedButton(onClick = { error = null; step-- }) { Text("Back") }
            if (step in listOf(4, 5, 6)) TextButton(onClick = { error = null; step++ }) { Text("Skip") }
            Spacer(Modifier.weight(1f))
            Button(onClick = {
                error = validate()
                if (error == null) {
                    if (step < labels.size - 1) step++ else { vm.saveProfile(build()); onDone() }
                }
            }) { Text(if (step == labels.size - 1) "Create my reading" else if (step == 0) "Begin" else "Next") }
        }
    }
}
