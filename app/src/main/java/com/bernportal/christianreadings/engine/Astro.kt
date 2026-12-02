package com.bernportal.christianreadings.engine

import kotlin.math.*

/**
 * Offline astronomical engine.
 *  - Sun: Meeus, Astronomical Algorithms ch.25 (accuracy ~0.01 deg)
 *  - Moon: Meeus ch.47, main periodic terms (accuracy ~0.05 deg)
 *  - Planets: JPL "Approximate Positions of the Planets" Keplerian elements, valid 1800-2050
 *    (accuracy typically a few arcminutes); precessed from J2000 to date.
 *  - Ascendant / Midheaven: standard spherical-astronomy formulas from local sidereal time.
 * All longitudes are tropical, geocentric, ecliptic, in degrees.
 */
object Astro {
    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)
    fun norm(x: Double): Double { val v = x % 360.0; return if (v < 0) v + 360.0 else v }

    /** Julian day for a UT calendar date/time (Gregorian). */
    fun julianDay(year: Int, month: Int, day: Int, hourUt: Double = 0.0): Double {
        var y = year; var m = month
        if (m <= 2) { y -= 1; m += 12 }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5 + hourUt / 24.0
    }

    /** Converts a Julian day back to a UT calendar (year, month, day, hour). */
    fun calendarFromJd(jd: Double): IntArray {
        val z = floor(jd + 0.5).toLong()
        val f = jd + 0.5 - z
        val alpha = floor((z - 1867216.25) / 36524.25).toLong()
        val a = z + 1 + alpha - alpha / 4
        val b = a + 1524
        val c = floor((b - 122.1) / 365.25).toLong()
        val d = floor(365.25 * c).toLong()
        val e = floor((b - d) / 30.6001).toLong()
        val dayF = b - d - floor(30.6001 * e).toLong() + f
        val month = if (e < 14) e - 1 else e - 13
        val year = if (month > 2) c - 4716 else c - 4715
        val day = floor(dayF).toInt()
        val hour = ((dayF - day) * 24.0).toInt()
        return intArrayOf(year.toInt(), month.toInt(), day, hour)
    }

    private fun t(jd: Double) = (jd - 2451545.0) / 36525.0

    fun sun(jd: Double): Double {
        val tt = t(jd)
        val l0 = 280.46646 + 36000.76983 * tt
        val m = rad(357.52911 + 35999.05029 * tt)
        val c = (1.914602 - 0.004817 * tt) * sin(m) + (0.019993 - 0.000101 * tt) * sin(2 * m) + 0.000289 * sin(3 * m)
        val om = rad(125.04 - 1934.136 * tt)
        return norm(l0 + c - 0.00569 - 0.00478 * sin(om))
    }

    // D, M, M', F multipliers and coefficient (1e-6 deg)
    private val moonTerms = arrayOf(
        intArrayOf(0, 0, 1, 0, 6288774), intArrayOf(2, 0, -1, 0, 1274027), intArrayOf(2, 0, 0, 0, 658314),
        intArrayOf(0, 0, 2, 0, 213618), intArrayOf(0, 1, 0, 0, -185116), intArrayOf(0, 0, 0, 2, -114332),
        intArrayOf(2, 0, -2, 0, 58793), intArrayOf(2, -1, -1, 0, 57066), intArrayOf(2, 0, 1, 0, 53322),
        intArrayOf(2, -1, 0, 0, 45758), intArrayOf(0, 1, -1, 0, -40923), intArrayOf(1, 0, 0, 0, -34720),
        intArrayOf(0, 1, 1, 0, -30383), intArrayOf(2, 0, 0, -2, 15327), intArrayOf(0, 0, 1, 2, -12528),
        intArrayOf(0, 0, 1, -2, 10980), intArrayOf(4, 0, -1, 0, 10675), intArrayOf(0, 0, 3, 0, 10034),
        intArrayOf(4, 0, -2, 0, 8548), intArrayOf(2, 1, -1, 0, -7888), intArrayOf(2, 1, 0, 0, -6766),
        intArrayOf(1, 0, -1, 0, -5163), intArrayOf(1, 1, 0, 0, 4987), intArrayOf(2, -1, 1, 0, 4036),
        intArrayOf(2, 0, 2, 0, 3994), intArrayOf(4, 0, 0, 0, 3861), intArrayOf(2, 0, -3, 0, 3665),
        intArrayOf(0, 1, -2, 0, -2689), intArrayOf(2, 0, -1, 2, -2602), intArrayOf(2, -1, -2, 0, 2390),
        intArrayOf(1, 0, 1, 0, -2348), intArrayOf(2, -2, 0, 0, 2236), intArrayOf(0, 1, 2, 0, -2120),
        intArrayOf(0, 2, 0, 0, -2069)
    )

    fun moon(jd: Double): Double {
        val tt = t(jd)
        val lp = 218.3164477 + 481267.88123421 * tt
        val d = 297.8501921 + 445267.1114034 * tt
        val m = 357.5291092 + 35999.0502909 * tt
        val mp = 134.9633964 + 477198.8675055 * tt
        val f = 93.2720950 + 483202.0175233 * tt
        val e = 1 - 0.002516 * tt
        var s = 0.0
        for (term in moonTerms) {
            val arg = rad(term[0] * d + term[1] * m + term[2] * mp + term[3] * f)
            val k = term[4] * e.pow(abs(term[1]))
            s += k * sin(arg)
        }
        val a1 = rad(119.75 + 131.849 * tt)
        val a2 = rad(53.09 + 479264.290 * tt)
        s += 3958 * sin(a1) + 1962 * sin(rad(lp) - rad(f)) + 318 * sin(a2)
        val om = rad(125.04 - 1934.136 * tt)
        return norm(lp + s / 1e6 - 0.00478 * sin(om))
    }

    /** Mean lunar North Node. */
    fun meanNode(jd: Double): Double = norm(125.0445479 - 1934.1362891 * t(jd))

    private val elements: Map<String, DoubleArray> = mapOf(
        "Mercury" to doubleArrayOf(0.38709927, 0.00000037, 0.20563593, 0.00001906, 7.00497902, -0.00594749, 252.25032350, 149472.67411175, 77.45779628, 0.16047689, 48.33076593, -0.12534081),
        "Venus" to doubleArrayOf(0.72333566, 0.00000390, 0.00677672, -0.00004107, 3.39467605, -0.00078890, 181.97909950, 58517.81538729, 131.60246718, 0.00268329, 76.67984255, -0.27769418),
        "Earth" to doubleArrayOf(1.00000261, 0.00000562, 0.01671123, -0.00004392, -0.00001531, -0.01294668, 100.46457166, 35999.37244981, 102.93768193, 0.32327364, 0.0, 0.0),
        "Mars" to doubleArrayOf(1.52371034, 0.00001847, 0.09339410, 0.00007882, 1.84969142, -0.00813131, -4.55343205, 19140.30268499, -23.94362959, 0.44441088, 49.55953891, -0.29257343),
        "Jupiter" to doubleArrayOf(5.20288700, -0.00011607, 0.04838624, -0.00013253, 1.30439695, -0.00183714, 34.39644051, 3034.74612775, 14.72847983, 0.21252668, 100.47390909, 0.20469106),
        "Saturn" to doubleArrayOf(9.53667594, -0.00125060, 0.05386179, -0.00050991, 2.48599187, 0.00193609, 49.95424423, 1222.49362201, 92.59887831, -0.41897216, 113.66242448, -0.28867794),
        "Uranus" to doubleArrayOf(19.18916464, -0.00196176, 0.04725744, -0.00004397, 0.77263783, -0.00242939, 313.23810451, 428.48202785, 170.95427630, 0.40805281, 74.01692503, 0.04240589),
        "Neptune" to doubleArrayOf(30.06992276, 0.00026291, 0.00859048, 0.00005105, 1.77004347, 0.00035372, -55.12002969, 218.45945325, 44.96476227, -0.32241464, 131.78422574, -0.00508664),
        "Pluto" to doubleArrayOf(39.48211675, -0.00031596, 0.24882730, 0.00005170, 17.14001206, 0.00004818, 238.92903833, 145.20780515, 224.06891629, -0.04062942, 110.30393684, -0.01183482)
    )

    private fun helio(name: String, tt: Double): DoubleArray {
        val e = elements.getValue(name)
        val a = e[0] + e[1] * tt
        val ec = e[2] + e[3] * tt
        val inc = rad(e[4] + e[5] * tt)
        val l = e[6] + e[7] * tt
        val wb = e[8] + e[9] * tt
        val omN = e[10] + e[11] * tt
        val w = rad(wb - omN)
        val o = rad(omN)
        val mAnom = rad(norm(l - wb))
        var ea = mAnom
        repeat(30) { ea -= (ea - ec * sin(ea) - mAnom) / (1 - ec * cos(ea)) }
        val xp = a * (cos(ea) - ec)
        val yp = a * sqrt(1 - ec * ec) * sin(ea)
        val x = (cos(w) * cos(o) - sin(w) * sin(o) * cos(inc)) * xp + (-sin(w) * cos(o) - cos(w) * sin(o) * cos(inc)) * yp
        val y = (cos(w) * sin(o) + sin(w) * cos(o) * cos(inc)) * xp + (-sin(w) * sin(o) + cos(w) * cos(o) * cos(inc)) * yp
        val z = sin(w) * sin(inc) * xp + cos(w) * sin(inc) * yp
        return doubleArrayOf(x, y, z)
    }

    fun planet(name: String, jd: Double): Double {
        val tt = t(jd)
        val p = helio(name, tt)
        val e = helio("Earth", tt)
        val lon = deg(atan2(p[1] - e[1], p[0] - e[0]))
        return norm(lon + 1.396971 * tt)
    }

    val bodies = listOf("Sun", "Moon", "Mercury", "Venus", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune", "Pluto")

    fun longitude(body: String, jd: Double): Double = when (body) {
        "Sun" -> sun(jd)
        "Moon" -> moon(jd)
        "North Node" -> meanNode(jd)
        else -> planet(body, jd)
    }

    /** Signed daily motion in degrees/day. Negative = retrograde. */
    fun speed(body: String, jd: Double): Double {
        val a = longitude(body, jd - 0.5)
        val b = longitude(body, jd + 0.5)
        var d = b - a
        if (d > 180) d -= 360
        if (d < -180) d += 360
        return d
    }

    fun obliquity(jd: Double) = 23.439291 - 0.0130042 * t(jd)

    /** Returns [ascendant, midheaven] in degrees for geographic latitude/longitude (east positive). */
    fun angles(jd: Double, lat: Double, lonEast: Double): DoubleArray {
        val tt = t(jd)
        val gmst = norm(280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * tt * tt)
        val ramc = rad(norm(gmst + lonEast))
        val eps = rad(obliquity(jd))
        val f = rad(lat)
        val asc = deg(atan2(cos(ramc), -(sin(ramc) * cos(eps) + tan(f) * sin(eps))))
        val mc = deg(atan2(sin(ramc), cos(ramc) * cos(eps)))
        return doubleArrayOf(norm(asc), norm(mc))
    }

    /** Approximate Lahiri ayanamsa for optional sidereal display. */
    fun ayanamsa(jd: Double): Double = 23.853 + (jd - 2451545.0) / 365.25 * (50.29 / 3600.0)

    fun signIndex(lon: Double) = (norm(lon) / 30.0).toInt().coerceIn(0, 11)
    fun degInSign(lon: Double) = norm(lon) % 30.0

    fun formatDeg(lon: Double): String {
        val d = degInSign(lon)
        val whole = d.toInt()
        val min = ((d - whole) * 60).toInt()
        return "$whole°${min.toString().padStart(2, '0')}′ ${Zodiac.names[signIndex(lon)]}"
    }

    /** Moon elongation from the Sun, 0..360. */
    fun elongation(jd: Double) = norm(moon(jd) - sun(jd))
}

object Zodiac {
    val names = listOf("Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces")
    val glyphs = listOf("♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑", "♒", "♓")
    val planetGlyph = mapOf(
        "Sun" to "☉", "Moon" to "☽", "Mercury" to "☿", "Venus" to "♀", "Mars" to "♂", "Jupiter" to "♃",
        "Saturn" to "♄", "Uranus" to "♅", "Neptune" to "♆", "Pluto" to "♇", "North Node" to "☊", "Ascendant" to "AC", "Midheaven" to "MC"
    )
}
