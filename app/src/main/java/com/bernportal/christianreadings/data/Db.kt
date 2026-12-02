package com.bernportal.christianreadings.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "journal")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val title: String,
    val body: String,
    val category: String,
    val mood: String,
    val linkedReading: String = "",
    val isPrivate: Boolean = false
)

@Entity(tableName = "saved")
data class SavedReading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val type: String,
    val title: String,
    val content: String,
    val profileVersion: Long,
    val bookmarked: Boolean = false
)

@Entity(tableName = "chat")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val session: String,
    val role: String,
    val text: String,
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "people")
data class OtherPerson(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val json: String
)

@Dao
interface AppDao {
    @Query("SELECT * FROM journal ORDER BY date DESC") fun journal(): Flow<List<JournalEntry>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertJournal(e: JournalEntry): Long
    @Delete suspend fun deleteJournal(e: JournalEntry)
    @Query("SELECT * FROM journal ORDER BY date DESC") suspend fun journalList(): List<JournalEntry>

    @Query("SELECT * FROM saved ORDER BY date DESC") fun saved(): Flow<List<SavedReading>>
    @Insert suspend fun insertSaved(s: SavedReading): Long
    @Update suspend fun updateSaved(s: SavedReading)
    @Delete suspend fun deleteSaved(s: SavedReading)
    @Query("SELECT * FROM saved ORDER BY date DESC") suspend fun savedList(): List<SavedReading>

    @Query("SELECT * FROM chat WHERE session = :session ORDER BY date ASC") fun chat(session: String): Flow<List<ChatMessage>>
    @Query("SELECT * FROM chat WHERE session = :session ORDER BY date ASC") suspend fun chatList(session: String): List<ChatMessage>
    @Insert suspend fun insertChat(m: ChatMessage)
    @Query("DELETE FROM chat WHERE session = :session") suspend fun clearChat(session: String)
    @Query("SELECT DISTINCT session FROM chat") suspend fun sessions(): List<String>

    @Query("SELECT * FROM people") fun people(): Flow<List<OtherPerson>>
    @Insert suspend fun insertPerson(p: OtherPerson): Long
    @Delete suspend fun deletePerson(p: OtherPerson)

    @Query("DELETE FROM journal") suspend fun wipeJournal()
    @Query("DELETE FROM saved") suspend fun wipeSaved()
    @Query("DELETE FROM chat") suspend fun wipeChat()
    @Query("DELETE FROM people") suspend fun wipePeople()
}

@Database(entities = [JournalEntry::class, SavedReading::class, ChatMessage::class, OtherPerson::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile private var inst: AppDb? = null
        fun get(ctx: Context): AppDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(ctx.applicationContext, AppDb::class.java, "bernportal.db").build().also { inst = it }
        }
    }
}

/** Profile, settings and progress stored locally in private app storage (never uploaded). */
class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("bernportal_store", Context.MODE_PRIVATE)

    fun profile(): Profile? = sp.getString("profile", null)?.let { runCatching { Profile.fromJson(JSONObject(it)) }.getOrNull() }
    fun saveProfile(p: Profile) { sp.edit().putString("profile", p.toJson().toString()).putLong("profileVersion", System.currentTimeMillis()).apply() }
    fun profileVersion() = sp.getLong("profileVersion", 0)

    fun settings(): Settings = Settings(
        numerologySystem = sp.getString("numSys", "Pythagorean")!!, zodiacSystem = sp.getString("zodiac", "Tropical")!!,
        houseSystem = sp.getString("houses", "Whole Sign")!!, readingDepth = sp.getInt("depth", 2),
        cinematicIntro = sp.getBoolean("intro", true), ambientSound = sp.getBoolean("sound", false),
        animations = sp.getBoolean("anim", true), lowPerformance = sp.getBoolean("lowPerf", false),
        aiProfileAccess = sp.getBoolean("aiProfile", false), aiJournalAccess = sp.getBoolean("aiJournal", false),
        aiApiKey = sp.getString("aiKey", "")!!, aiModel = sp.getString("aiModel", "claude-sonnet-5-5")!!,
        dailyReminder = sp.getBoolean("daily", false), pin = sp.getString("pin", "")!!, yAsVowel = sp.getBoolean("yVowel", false)
    )

    fun saveSettings(s: Settings) {
        sp.edit().putString("numSys", s.numerologySystem).putString("zodiac", s.zodiacSystem).putString("houses", s.houseSystem)
            .putInt("depth", s.readingDepth).putBoolean("intro", s.cinematicIntro).putBoolean("sound", s.ambientSound)
            .putBoolean("anim", s.animations).putBoolean("lowPerf", s.lowPerformance).putBoolean("aiProfile", s.aiProfileAccess)
            .putBoolean("aiJournal", s.aiJournalAccess).putString("aiKey", s.aiApiKey).putString("aiModel", s.aiModel)
            .putBoolean("daily", s.dailyReminder).putString("pin", s.pin).putBoolean("yVowel", s.yAsVowel).apply()
    }

    fun achievements(): Set<String> = sp.getStringSet("ach", emptySet())!!
    fun unlock(a: String) { sp.edit().putStringSet("ach", achievements() + a).apply() }
    fun visited(): Set<String> = sp.getStringSet("visited", emptySet())!!
    fun visit(route: String) { if (route !in visited()) sp.edit().putStringSet("visited", visited() + route).apply() }
    fun lastReading(): String? = sp.getString("lastReading", null)
    fun setLastReading(route: String) { sp.edit().putString("lastReading", route).apply() }

    fun wipe() { sp.edit().clear().apply() }

    fun exportJson(journal: List<JournalEntry>, saved: List<SavedReading>): String = JSONObject().apply {
        put("app", "Bernportal Christian Readings"); put("exported", System.currentTimeMillis())
        profile()?.let { put("profile", it.toJson()) }
        put("journal", JSONArray().apply { journal.forEach { put(JSONObject().put("date", it.date).put("title", it.title).put("body", it.body).put("category", it.category).put("mood", it.mood)) } })
        put("savedReadings", JSONArray().apply { saved.forEach { put(JSONObject().put("date", it.date).put("type", it.type).put("title", it.title).put("content", it.content)) } })
    }.toString(2)
}
