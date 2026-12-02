package com.bernportal.christianreadings.ui

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bernportal.christianreadings.data.*
import com.bernportal.christianreadings.engine.ProfileReport
import com.bernportal.christianreadings.engine.Reading
import com.bernportal.christianreadings.engine.SkyEvent
import com.bernportal.christianreadings.engine.SkyEvents
import com.bernportal.christianreadings.util.PdfExport
import com.bernportal.christianreadings.util.Reminders
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class AppVm(app: Application) : AndroidViewModel(app) {
    val store = Store(app)
    val dao = AppDb.get(app).dao()

    var profile by mutableStateOf(store.profile())
        private set
    var settings by mutableStateOf(store.settings())
        private set
    var report by mutableStateOf(profile?.takeIf { it.isComplete }?.let { safeReport(it, settings) })
        private set
    var events by mutableStateOf<List<SkyEvent>>(emptyList())
        private set
    var unlocked by mutableStateOf(store.settings().pin.isBlank())
    var introDone by mutableStateOf(!store.settings().cinematicIntro)
    var achievements by mutableStateOf(store.achievements())
        private set

    val journal = dao.journal()
    val saved = dao.saved()
    val people = dao.people()

    init {
        viewModelScope.launch { events = withContext(Dispatchers.Default) { SkyEvents.all() } }
    }

    private fun safeReport(p: Profile, s: Settings): ProfileReport? = runCatching { ProfileReport(p, s) }.getOrNull()

    fun saveProfile(p: Profile) {
        store.saveProfile(p); profile = p; report = safeReport(p, settings)
        unlock("Cosmic Explorer")
    }

    fun updateSettings(s: Settings) {
        val recalc = s.numerologySystem != settings.numerologySystem || s.zodiacSystem != settings.zodiacSystem ||
                s.houseSystem != settings.houseSystem || s.readingDepth != settings.readingDepth || s.yAsVowel != settings.yAsVowel
        store.saveSettings(s); settings = s
        if (recalc) profile?.let { report = safeReport(it, s) }
    }

    fun setReminder(ctx: Context, on: Boolean) { updateSettings(settings.copy(dailyReminder = on)); Reminders.schedule(ctx, on) }

    fun unlock(a: String) { if (a !in achievements) { store.unlock(a); achievements = store.achievements() } }

    fun visit(route: String) {
        store.visit(route)
        when (route) {
            "numerology" -> unlock("Number Discoverer")
            "astrology", "chart" -> unlock("Zodiac Explorer")
            "reading" -> unlock("Life Blueprint Completed")
            "library" -> unlock("Cosmic Scholar")
            "scripture" -> unlock("Scripture Seeker")
        }
        if (route.startsWith("year")) { if (store.visited().count { it.startsWith("year") } >= 2) unlock("Yearly Journey") }
        if (route in listOf("reading", "years", "numerology", "astrology", "daily", "names", "chinese", "loshu", "pinnacles")) store.setLastReading(route)
    }

    fun saveReading(r: Reading) = viewModelScope.launch {
        dao.insertSaved(SavedReading(type = r.title.substringBefore(" "), title = r.title, content = r.asText(), profileVersion = store.profileVersion()))
        toast("Saved to your readings")
    }

    fun exportPdf(ctx: Context, readings: List<Reading>) = viewModelScope.launch {
        try {
            val f = withContext(Dispatchers.IO) { PdfExport.export(ctx, "Bernportal_Reading_${System.currentTimeMillis() / 1000}.pdf", readings, report) }
            ctx.startActivity(PdfExport.shareIntent(ctx, f))
        } catch (e: Exception) { toast("PDF failed: ${e.message}") }
    }

    fun fullReport(): List<Reading> {
        val r = report ?: return emptyList()
        return listOf(r.fullReading(), r.lifePathReading(), r.coreNumbersReading(), r.astrologyReading(), r.chineseReading(), r.loShuReading(),
            r.pinnaclesReading(), r.monthReading(2026, 12), r.yearReading(2027), r.yearReading(2028))
    }

    fun upsertJournal(e: JournalEntry) = viewModelScope.launch {
        dao.upsertJournal(e); unlock("Inner Reflection"); if (e.category == "Gratitude") unlock("Gratitude Practice")
    }
    fun deleteJournal(e: JournalEntry) = viewModelScope.launch { dao.deleteJournal(e) }
    fun deleteSaved(s: SavedReading) = viewModelScope.launch { dao.deleteSaved(s) }
    fun toggleBookmark(s: SavedReading) = viewModelScope.launch { dao.updateSaved(s.copy(bookmarked = !s.bookmarked)) }
    fun addPerson(p: Profile) = viewModelScope.launch { dao.insertPerson(OtherPerson(json = p.toJson().toString())) }
    fun deletePerson(p: OtherPerson) = viewModelScope.launch { dao.deletePerson(p) }
    fun personOf(o: OtherPerson): Profile = Profile.fromJson(JSONObject(o.json))

    fun exportData(ctx: Context) = viewModelScope.launch {
        val json = store.exportJson(dao.journalList(), dao.savedList())
        val f = withContext(Dispatchers.IO) {
            java.io.File(java.io.File(ctx.cacheDir, "reports").apply { mkdirs() }, "bernportal_backup.json").apply { writeText(json) }
        }
        ctx.startActivity(PdfExport.shareIntent(ctx, f, "application/json"))
    }

    fun wipeAll() = viewModelScope.launch {
        dao.wipeJournal(); dao.wipeSaved(); dao.wipeChat(); dao.wipePeople(); store.wipe()
        profile = null; report = null; settings = store.settings(); achievements = emptySet(); unlocked = true
        toast("All data deleted from this device")
    }

    fun toast(msg: String) = Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
}
