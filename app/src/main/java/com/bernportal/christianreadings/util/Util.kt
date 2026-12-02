package com.bernportal.christianreadings.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.work.*
import com.bernportal.christianreadings.MainActivity
import com.bernportal.christianreadings.R
import com.bernportal.christianreadings.content.Scripture
import com.bernportal.christianreadings.data.Store
import com.bernportal.christianreadings.engine.Kind
import com.bernportal.christianreadings.engine.ProfileReport
import com.bernportal.christianreadings.engine.Reading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.concurrent.TimeUnit

object Net {
    fun online(ctx: Context): Boolean {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

/** Calls the Anthropic Messages API with the user's own key. Only the context the user allowed is sent. */
object AiClient {
    suspend fun ask(apiKey: String, model: String, system: String, history: List<Pair<String, String>>): String = withContext(Dispatchers.IO) {
        val conn = URL("https://api.anthropic.com/v1/messages").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20000; conn.readTimeout = 90000
            conn.doOutput = true
            conn.setRequestProperty("content-type", "application/json")
            conn.setRequestProperty("x-api-key", apiKey)
            conn.setRequestProperty("anthropic-version", "2023-06-01")
            val msgs = JSONArray()
            history.forEach { (role, text) -> msgs.put(JSONObject().put("role", role).put("content", text)) }
            val body = JSONObject().put("model", model).put("max_tokens", 1500).put("system", system).put("messages", msgs)
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val resp = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val msg = runCatching { JSONObject(resp).getJSONObject("error").getString("message") }.getOrDefault(resp.take(300))
                throw IllegalStateException("AI service error ($code): $msg")
            }
            val content = JSONObject(resp).getJSONArray("content")
            buildString { for (i in 0 until content.length()) { val c = content.getJSONObject(i); if (c.optString("type") == "text") append(c.getString("text")) } }
        } finally { conn.disconnect() }
    }

    fun systemPrompt(mode: String, context: String?): String = """You are the Bernportal AI Life Guide inside the "Bernportal Christian Readings" app by Bernportal System Innovation.
Mode: $mode.
Foundation: Jesus Christ is the way, the truth and the life (John 14:6). Scripture is the primary guide; numerology, astrology and Chinese astrology are traditional, symbolic material for reflection only, and the Bible itself cautions against seeking guidance from the stars instead of God.
Rules: explain which framework you are using; clearly separate calculated facts from interpretation; never make deterministic or guaranteed predictions about death, illness, pregnancy, marriage, divorce, wealth, job success, a partner's loyalty, curses or spiritual attacks; avoid fear-based language; never replace medical, legal, financial or mental-health advice; encourage the user's own judgement, prayer and wise counsel; quote Scripture (KJV) where helpful with references; be warm, concise and practical; offer reflection questions.
${if (context != null) "User-approved profile context:\n$context" else "The user has not shared their profile; answer generally and invite them to enable profile access in Settings if they want personal answers."}"""
}

object PdfExport {
    /** Renders readings into a styled multi-page A4 PDF and returns a shareable file. */
    fun export(ctx: Context, fileName: String, readings: List<Reading>, report: ProfileReport?): File {
        val doc = PdfDocument()
        val w = 595; val h = 842; val margin = 48f
        val gold = Color.rgb(212, 175, 55); val navy = Color.rgb(9, 14, 46); val violet = Color.rgb(98, 60, 180)
        val title = Paint().apply { color = gold; textSize = 22f; isFakeBoldText = true; isAntiAlias = true }
        val h2 = Paint().apply { color = navy; textSize = 13f; isFakeBoldText = true; isAntiAlias = true }
        val tag = Paint().apply { color = violet; textSize = 8.5f; isAntiAlias = true }
        val body = Paint().apply { color = Color.rgb(30, 30, 40); textSize = 10.5f; isAntiAlias = true }
        val foot = Paint().apply { color = Color.GRAY; textSize = 8f; isAntiAlias = true }
        var pageNo = 0
        lateinit var page: PdfDocument.Page
        lateinit var c: Canvas
        var y = 0f

        fun newPage() {
            if (pageNo > 0) { c.drawText("Bernportal Christian Readings 2027/2028 · page $pageNo · symbolic & reflective content, not prediction", margin, h - 24f, foot); doc.finishPage(page) }
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(w, h, pageNo).create())
            c = page.canvas
            c.drawRect(0f, 0f, w.toFloat(), 6f, Paint().apply { color = gold })
            y = margin
        }
        fun wrap(text: String, p: Paint, maxW: Float): List<String> {
            val out = mutableListOf<String>()
            text.split("\n").forEach { para ->
                if (para.isBlank()) { out += ""; return@forEach }
                var line = ""
                para.split(" ").forEach { word ->
                    val t = if (line.isEmpty()) word else "$line $word"
                    if (p.measureText(t) > maxW) { out += line; line = word } else line = t
                }
                out += line
            }
            return out
        }
        fun write(text: String, p: Paint, gap: Float = 4f) {
            for (l in wrap(text, p, w - 2 * margin)) {
                if (y > h - 60) newPage()
                y += p.textSize + 3; c.drawText(l, margin, y, p)
            }
            y += gap
        }

        // Cover page
        newPage()
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply { shader = LinearGradient(0f, 0f, 0f, h.toFloat(), navy, Color.rgb(40, 20, 90), Shader.TileMode.CLAMP) })
        val star = Paint().apply { color = Color.WHITE; alpha = 160 }
        val rnd = java.util.Random(7)
        repeat(160) { c.drawCircle(rnd.nextFloat() * w, rnd.nextFloat() * h, rnd.nextFloat() * 1.4f, star) }
        runCatching {
            val bmp = BitmapFactory.decodeResource(ctx.resources, R.drawable.emblem)
            val bw = 360f; val bh = bw * bmp.height / bmp.width
            c.drawBitmap(bmp, null, RectF((w - bw) / 2, 120f, (w + bw) / 2, 120f + bh), null)
        }
        val ct = Paint(title).apply { textAlign = Paint.Align.CENTER; textSize = 26f }
        c.drawText("Bernportal Christian Readings", w / 2f, 520f, ct)
        c.drawText("2027 / 2028", w / 2f, 556f, Paint(ct).apply { color = Color.WHITE; textSize = 20f })
        report?.let { c.drawText("Prepared for ${it.p.birthName}", w / 2f, 610f, Paint(ct).apply { color = Color.WHITE; textSize = 14f }) }
        c.drawText("BERNPORTAL SYSTEM INNOVATION", w / 2f, 760f, Paint(ct).apply { textSize = 11f })
        c.drawText("\"I am the way, the truth, and the life\" — John 14:6", w / 2f, 785f, Paint(ct).apply { color = Color.WHITE; textSize = 10f; isFakeBoldText = false })

        for (r in readings) {
            newPage()
            write(r.title, title, 2f)
            write(r.subtitle, tag, 10f)
            for (s in r.sections) {
                if (y > h - 120) newPage()
                write(s.title, h2, 0f)
                write(s.kind.label.uppercase(), tag, 2f)
                write(s.body, body, 10f)
            }
        }
        // Closing
        newPage()
        write("Closing Blessing", title, 8f)
        val b = Scripture.byRef("Numbers 6:24-26")!!
        write("“${b.text}” — ${b.ref} (KJV)", body, 12f)
        write("These readings are symbolic, traditional and reflective. They cannot replace the Bible, prayer, Jesus Christ, or professional medical, legal, financial or mental-health advice.", body)
        c.drawText("Bernportal Christian Readings 2027/2028 · page $pageNo", margin, h - 24f, foot)
        doc.finishPage(page)

        val dir = File(ctx.cacheDir, "reports").apply { mkdirs() }
        val f = File(dir, fileName)
        f.outputStream().use { doc.writeTo(it) }
        doc.close()
        return f
    }

    fun shareIntent(ctx: Context, f: File, mime: String = "application/pdf"): Intent {
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        return Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = mime; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }, "Share")
    }

    fun shareText(text: String): Intent = Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "Share")
}

class DailyWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val store = Store(applicationContext)
        val p = store.profile() ?: return Result.success()
        if (!store.settings().dailyReminder) return Result.success()
        val cal = Calendar.getInstance()
        val r = ProfileReport(p, store.settings())
        val pd = r.personalDay(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
        val v = Scripture.pick(cal.get(Calendar.DAY_OF_YEAR) + cal.get(Calendar.YEAR))
        Reminders.notify(applicationContext, "Personal Day $pd · ${p.firstName}'s reflection", "${v.ref}: ${v.text.take(110)}…")
        return Result.success()
    }
}

object Reminders {
    private const val CH = "daily_guide"
    fun channel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(CH, "Daily guide", NotificationManager.IMPORTANCE_DEFAULT).apply { description = "Optional morning reflection" })
        }
    }

    fun notify(ctx: Context, title: String, text: String) {
        channel(ctx)
        val pi = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, CH).setSmallIcon(android.R.drawable.star_on).setContentTitle(title).setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text)).setContentIntent(pi).setAutoCancel(true).build()
        runCatching { NotificationManagerCompat.from(ctx).notify(1001, n) }
    }

    fun schedule(ctx: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(ctx)
        if (!enabled) { wm.cancelUniqueWork("daily"); return }
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 7); set(Calendar.MINUTE, 30); set(Calendar.SECOND, 0); if (before(now)) add(Calendar.DAY_OF_MONTH, 1) }
        val req = PeriodicWorkRequestBuilder<DailyWorker>(1, TimeUnit.DAYS).setInitialDelay(next.timeInMillis - now.timeInMillis, TimeUnit.MILLISECONDS).build()
        wm.enqueueUniquePeriodicWork("daily", ExistingPeriodicWorkPolicy.UPDATE, req)
    }
}
