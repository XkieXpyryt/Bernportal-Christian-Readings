package com.bernportal.christianreadings.engine

import com.bernportal.christianreadings.data.Profile
import com.bernportal.christianreadings.data.TimeAccuracy
import kotlin.math.abs

data class Placement(
    val body: String,
    val longitude: Double,
    val sign: Int,
    val house: Int?,
    val retrograde: Boolean,
    val confidence: String
)

data class Aspect(val a: String, val b: String, val type: String, val exact: Double, val orb: Double)

data class NatalChart(
    val placements: List<Placement>,
    val ascendant: Double?,
    val midheaven: Double?,
    val aspects: List<Aspect>,
    val notes: List<String>,
    val moonSignCertain: Boolean,
    val houseSystem: String,
    val zodiac: String
) {
    fun get(body: String) = placements.firstOrNull { it.body == body }
    val sunSign get() = get("Sun")!!.sign
    val moonSign get() = get("Moon")!!.sign
    val risingSign get() = ascendant?.let { Astro.signIndex(it) }
}

object ChartBuilder {
    private val aspectDefs = listOf(
        Triple("Conjunction", 0.0, 8.0), Triple("Sextile", 60.0, 5.0), Triple("Square", 90.0, 7.0),
        Triple("Trine", 120.0, 7.0), Triple("Opposition", 180.0, 8.0)
    )

    /** Julian day (UT) of the profile's birth moment; uses local noon when time is unknown. */
    fun birthJd(p: Profile): Double {
        val offset = p.utcOffset ?: 0.0
        val localHour = if (p.timeAccuracy == TimeAccuracy.UNKNOWN) 12.0 else p.hour + p.minute / 60.0
        return Astro.julianDay(p.year, p.month, p.day, localHour - offset)
    }

    fun build(p: Profile, houseSystem: String = "Whole Sign", zodiac: String = "Tropical"): NatalChart {
        val jd = birthJd(p)
        val notes = mutableListOf<String>()
        val sidereal = zodiac == "Sidereal"
        val ayan = if (sidereal) Astro.ayanamsa(jd) else 0.0
        fun adj(l: Double) = Astro.norm(l - ayan)

        var asc: Double? = null; var mc: Double? = null
        if (p.canCalcAngles) {
            val a = Astro.angles(jd, p.birthLat!!, p.birthLon!!)
            asc = adj(a[0]); mc = adj(a[1])
            if (p.timeAccuracy == TimeAccuracy.APPROX) notes += "Birth time is approximate: the Ascendant moves about 1° every 4 minutes, so the rising sign and houses are indicative only."
        } else {
            notes += when {
                !p.hasTime -> "Birth time unknown: the Ascendant (rising sign), Midheaven and houses cannot be calculated honestly, so they are not shown. Planet signs are calculated for local noon."
                !p.hasBirthPlace -> "Birth place coordinates missing: the Ascendant and houses need latitude and longitude."
                else -> "UTC offset missing: the Ascendant needs the time zone in force at birth."
            }
        }

        // Moon certainty when time unknown: check sign at start and end of the birth day
        var moonCertain = true
        if (!p.hasTime) {
            val off = p.utcOffset ?: 0.0
            val s0 = Astro.signIndex(adj(Astro.moon(Astro.julianDay(p.year, p.month, p.day, 0.0 - off))))
            val s1 = Astro.signIndex(adj(Astro.moon(Astro.julianDay(p.year, p.month, p.day, 23.99 - off))))
            if (s0 != s1) {
                moonCertain = false
                notes += "The Moon changed sign on your birth day (from ${Zodiac.names[s0]} to ${Zodiac.names[s1]}). Without a birth time your Moon sign cannot be fixed; the noon position is shown and marked uncertain."
            }
        }

        val bodies = Astro.bodies + "North Node"
        val placements = bodies.map { b ->
            val lon = adj(Astro.longitude(b, jd))
            val sign = Astro.signIndex(lon)
            val house = asc?.let { houseOf(lon, it, houseSystem) }
            val retro = b !in listOf("Sun", "Moon", "North Node") && Astro.speed(b, jd) < 0
            val conf = when {
                b == "Moon" && !moonCertain -> "Uncertain (time unknown)"
                b == "Moon" && !p.hasTime -> "Sign reliable, degree approximate"
                b == "North Node" -> "Mean node"
                else -> "Calculated (± a few arcminutes)"
            }
            Placement(b, lon, sign, house, retro, conf)
        }
        if (p.utcOffset == null) notes += "No UTC offset was given, so UT was assumed. Positions of fast bodies (especially the Moon) may shift slightly."
        notes += "Chiron is not included: it needs a full numerical ephemeris that is not bundled offline."

        val aspects = mutableListOf<Aspect>()
        val main = placements.filter { it.body != "North Node" }
        for (i in main.indices) for (j in i + 1 until main.size) {
            var d = abs(main[i].longitude - main[j].longitude); if (d > 180) d = 360 - d
            for ((name, angle, orb) in aspectDefs) {
                val o = abs(d - angle)
                val allowed = if (main[i].body in listOf("Sun", "Moon") || main[j].body in listOf("Sun", "Moon")) orb + 2 else orb
                if (o <= allowed) aspects += Aspect(main[i].body, main[j].body, name, angle, o)
            }
        }
        return NatalChart(placements, asc, mc, aspects.sortedBy { it.orb }, notes, moonCertain, houseSystem, zodiac)
    }

    fun houseOf(lon: Double, asc: Double, system: String): Int = if (system == "Equal") {
        ((Astro.norm(lon - asc) / 30.0).toInt() % 12) + 1
    } else {
        ((Astro.signIndex(lon) - Astro.signIndex(asc) + 12) % 12) + 1
    }

    /** Current-sky positions for a date (UT noon). */
    fun skyOn(year: Int, month: Int, day: Int): List<Placement> {
        val jd = Astro.julianDay(year, month, day, 12.0)
        return Astro.bodies.map { b ->
            val l = Astro.longitude(b, jd)
            Placement(b, l, Astro.signIndex(l), null, b !in listOf("Sun", "Moon") && Astro.speed(b, jd) < 0, "Calculated")
        }
    }
}

data class ChineseSign(
    val year: Int, val animal: String, val element: String, val yinYang: String, val stem: String, val branch: String,
    val working: String, val allies: List<String>, val clash: String
)

object Chinese {
    val animals = listOf("Rat", "Ox", "Tiger", "Rabbit", "Dragon", "Snake", "Horse", "Goat", "Monkey", "Rooster", "Dog", "Pig")
    val stems = listOf("Jia", "Yi", "Bing", "Ding", "Wu", "Ji", "Geng", "Xin", "Ren", "Gui")
    val branches = listOf("Zi", "Chou", "Yin", "Mao", "Chen", "Si", "Wu", "Wei", "Shen", "You", "Xu", "Hai")
    val elements = listOf("Wood", "Wood", "Fire", "Fire", "Earth", "Earth", "Metal", "Metal", "Water", "Water")

    /** Solar (Li Chun) year: the Chinese astrological year begins when the Sun reaches 315° (about 4 February). */
    fun forDate(y: Int, m: Int, d: Int): ChineseSign {
        val sunLon = Astro.sun(Astro.julianDay(y, m, d, 12.0))
        val beforeLichun = m == 1 || (m == 2 && sunLon in 270.0..315.0)
        val cy = if (beforeLichun) y - 1 else y
        val s = ((cy - 4) % 10 + 10) % 10
        val b = ((cy - 4) % 12 + 12) % 12
        val allies = listOf(b, (b + 4) % 12, (b + 8) % 12).filter { it != b }.map { animals[it] }
        val w = "Sun longitude on your birth date: ${"%.1f".format(sunLon)}°. " +
                (if (beforeLichun) "This is before Li Chun (Sun at 315°), so you belong to the previous Chinese year, $cy." else "This is on/after Li Chun (Sun at 315°), so your Chinese year is $cy.") +
                " Stem: ($cy − 4) mod 10 = $s → ${stems[s]}; Branch: ($cy − 4) mod 12 = $b → ${branches[b]}."
        return ChineseSign(cy, animals[b], elements[s], if (s % 2 == 0) "Yang" else "Yin", stems[s], branches[b], w, allies, animals[(b + 6) % 12])
    }

    fun forYear(cy: Int): ChineseSign = forDate(cy, 6, 1)
}

data class SkyEvent(val year: Int, val month: Int, val day: Int, val type: String, val title: String, val detail: String)

object SkyEvents {
    /** NASA-published eclipses (Espenak & Meeus, Five Millennium Canon) for Dec 2026 – 2028. */
    private val eclipses = listOf(
        SkyEvent(2027, 2, 6, "Eclipse", "Annular solar eclipse", "Visible across South America, the South Atlantic and West Africa."),
        SkyEvent(2027, 2, 20, "Eclipse", "Penumbral lunar eclipse", "A subtle shading of the full Moon."),
        SkyEvent(2027, 7, 18, "Eclipse", "Penumbral lunar eclipse", "A very slight penumbral eclipse."),
        SkyEvent(2027, 8, 2, "Eclipse", "Total solar eclipse", "Path of totality across southern Spain, North Africa (including Egypt), Saudi Arabia and Yemen — one of the longest totalities of the century."),
        SkyEvent(2027, 8, 17, "Eclipse", "Penumbral lunar eclipse", "A faint penumbral eclipse."),
        SkyEvent(2028, 1, 12, "Eclipse", "Partial lunar eclipse", "Part of the Moon enters Earth's umbra."),
        SkyEvent(2028, 1, 26, "Eclipse", "Annular solar eclipse", "Path across Ecuador, Peru, Brazil, the North Atlantic, Portugal and Spain."),
        SkyEvent(2028, 7, 6, "Eclipse", "Partial lunar eclipse", "Part of the Moon enters Earth's umbra."),
        SkyEvent(2028, 7, 22, "Eclipse", "Total solar eclipse", "Path across the Indian Ocean, Australia and New Zealand."),
        SkyEvent(2028, 12, 31, "Eclipse", "Total lunar eclipse", "The whole Moon passes through Earth's umbra.")
    )

    private var cache: List<SkyEvent>? = null

    /** Moon phases, sign ingresses and retrograde stations computed from the offline ephemeris (dates in UT). */
    fun all(): List<SkyEvent> {
        cache?.let { return it }
        val out = mutableListOf<SkyEvent>()
        val start = Astro.julianDay(2026, 12, 1, 0.0)
        val end = Astro.julianDay(2029, 1, 1, 0.0)
        // Moon phases
        val phases = listOf(0.0 to "New Moon", 90.0 to "First Quarter", 180.0 to "Full Moon", 270.0 to "Last Quarter")
        var jd = start
        while (jd < end) {
            val e1 = Astro.elongation(jd); val e2 = Astro.elongation(jd + 0.25)
            for ((ang, name) in phases) {
                if (crosses(e1, e2, ang)) {
                    val t = bisect(jd, jd + 0.25) { Astro.elongation(it) to ang }
                    val c = Astro.calendarFromJd(t)
                    val moonSign = Zodiac.names[Astro.signIndex(Astro.moon(t))]
                    if (name == "New Moon" || name == "Full Moon")
                        out += SkyEvent(c[0], c[1], c[2], "Moon", "$name in $moonSign", "Astronomy: ${if (name == "New Moon") "the Moon passes between Earth and the Sun" else "Earth lies between the Sun and the Moon"} (about ${c[3]}:00 UT).")
                    else out += SkyEvent(c[0], c[1], c[2], "Moon", name, "Astronomy: the Moon is a quarter of the way around its orbit (about ${c[3]}:00 UT).")
                }
            }
            jd += 0.25
        }
        // Ingresses and stations
        for (b in listOf("Sun", "Mercury", "Venus", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune", "Pluto")) {
            var d = start
            var prevSign = Astro.signIndex(Astro.longitude(b, d))
            var prevSpeed = Astro.speed(b, d)
            while (d < end) {
                d += 1.0
                val s = Astro.signIndex(Astro.longitude(b, d))
                if (s != prevSign) {
                    val c = Astro.calendarFromJd(d)
                    out += SkyEvent(c[0], c[1], c[2], "Ingress", "$b enters ${Zodiac.names[s]}", "${Zodiac.planetGlyph[b]} moves into ${Zodiac.glyphs[s]} ${Zodiac.names[s]} (date in UT, ±1 day).")
                    prevSign = s
                }
                if (b != "Sun") {
                    val sp = Astro.speed(b, d)
                    if (prevSpeed > 0 && sp <= 0 || prevSpeed < 0 && sp >= 0) {
                        val c = Astro.calendarFromJd(d)
                        val retro = sp <= 0
                        out += SkyEvent(c[0], c[1], c[2], "Station", "$b ${if (retro) "stations retrograde" else "stations direct"}",
                            if (retro) "Apparent backward motion begins as seen from Earth (an optical effect of orbital speeds)." else "Apparent forward motion resumes.")
                    }
                    prevSpeed = sp
                }
            }
        }
        out += eclipses
        val res = out.filter { it.year > 2026 || (it.year == 2026 && it.month == 12) }.sortedWith(compareBy({ it.year }, { it.month }, { it.day }))
        cache = res
        return res
    }

    private fun crosses(a: Double, b: Double, target: Double): Boolean {
        val da = Astro.norm(a - target + 180) - 180
        val db = Astro.norm(b - target + 180) - 180
        return da < 0 && db >= 0
    }

    private fun bisect(lo0: Double, hi0: Double, f: (Double) -> Pair<Double, Double>): Double {
        var lo = lo0; var hi = hi0
        repeat(30) {
            val mid = (lo + hi) / 2
            val (v, tgt) = f(mid)
            val dm = Astro.norm(v - tgt + 180) - 180
            if (dm < 0) lo = mid else hi = mid
        }
        return (lo + hi) / 2
    }

    fun forMonth(y: Int, m: Int) = all().filter { it.year == y && it.month == m }
}
