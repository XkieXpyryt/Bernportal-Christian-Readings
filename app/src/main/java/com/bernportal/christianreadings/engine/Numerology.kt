package com.bernportal.christianreadings.engine

/** A calculated number with its step-by-step working shown to the user. */
data class NumResult(val key: String, val title: String, val value: Int, val working: String, val karmicDebt: Int? = null)

data class Pinnacle(val index: Int, val number: Int, val challenge: Int, val fromAge: Int, val toAge: Int?, val working: String)

data class LoShu(val counts: IntArray, val present: List<Int>, val missing: List<Int>, val planes: List<String>, val driver: Int, val conductor: Int)

class Numerology(private val system: String = "Pythagorean", private val yAsVowel: Boolean = false) {

    private val pyth = mapOf(
        'A' to 1, 'B' to 2, 'C' to 3, 'D' to 4, 'E' to 5, 'F' to 6, 'G' to 7, 'H' to 8, 'I' to 9,
        'J' to 1, 'K' to 2, 'L' to 3, 'M' to 4, 'N' to 5, 'O' to 6, 'P' to 7, 'Q' to 8, 'R' to 9,
        'S' to 1, 'T' to 2, 'U' to 3, 'V' to 4, 'W' to 5, 'X' to 6, 'Y' to 7, 'Z' to 8
    )
    private val chaldean = mapOf(
        'A' to 1, 'B' to 2, 'C' to 3, 'D' to 4, 'E' to 5, 'F' to 8, 'G' to 3, 'H' to 5, 'I' to 1,
        'J' to 1, 'K' to 2, 'L' to 3, 'M' to 4, 'N' to 5, 'O' to 7, 'P' to 8, 'Q' to 1, 'R' to 2,
        'S' to 3, 'T' to 4, 'U' to 6, 'V' to 6, 'W' to 6, 'X' to 5, 'Y' to 1, 'Z' to 7
    )
    private val table get() = if (system == "Chaldean") chaldean else pyth
    private fun vowels() = if (yAsVowel) "AEIOUY" else "AEIOU"

    fun letterValue(c: Char): Int = table[c.uppercaseChar()] ?: 0

    companion object {
        val masters = setOf(11, 22, 33)
        val karmicDebts = setOf(13, 14, 16, 19)

        fun digitSum(n: Int): Int = n.toString().filter { it.isDigit() }.sumOf { it - '0' }

        fun reduce(n: Int, keepMaster: Boolean = true): Int {
            var v = n
            while (v > 9 && !(keepMaster && v in masters)) v = digitSum(v)
            return v
        }

        /** Reduction chain like "38 → 11". */
        fun chain(n: Int, keepMaster: Boolean = true): String {
            val parts = mutableListOf(n)
            var v = n
            while (v > 9 && !(keepMaster && v in masters)) { v = digitSum(v); parts += v }
            return parts.joinToString(" → ")
        }

        fun findDebt(n: Int): Int? {
            var v = n
            while (v > 9) { if (v in karmicDebts) return v; if (v in masters) return null; v = digitSum(v) }
            return null
        }

        fun universalYear(year: Int) = reduce(digitSum(year), keepMaster = true)
    }

    private fun cleanName(name: String) = name.uppercase().filter { it in 'A'..'Z' || it == ' ' }.trim()
    private fun parts(name: String) = cleanName(name).split(Regex("\\s+")).filter { it.isNotBlank() }

    fun lifePath(y: Int, m: Int, d: Int): NumResult {
        val rm = reduce(m); val rd = reduce(d); val ry = reduce(digitSum(y))
        val total = rm + rd + ry
        val v = reduce(total)
        val w = "Month $m → $rm\nDay $d → ${chain(d)}\nYear $y → ${chain(digitSum(y)).let { "${y.toString().toCharArray().joinToString("+")} = $it" }}\n" +
                "$rm + $rd + $ry = ${chain(total)}" + (if (v in masters) "\n$v is a Master Number and is not reduced." else "")
        return NumResult("lifePath", "Life Path Number", v, w, findDebt(total))
    }

    fun birthday(d: Int): NumResult {
        val v = reduce(d)
        return NumResult("birthday", "Birthday Number", v, "Day of birth $d → ${chain(d)}", if (d in karmicDebts) d else null)
    }

    private fun nameNumber(name: String, filter: (Char) -> Boolean, key: String, title: String): NumResult {
        val sb = StringBuilder()
        var grand = 0
        var rawTotal = 0
        for (p in parts(name)) {
            val letters = p.filter(filter)
            if (letters.isEmpty()) continue
            val vals = letters.map { letterValue(it) }
            val s = vals.sum()
            rawTotal += s
            val r = reduce(s)
            grand += r
            sb.append("$p: ").append(letters.toList().zip(vals).joinToString(" ") { "${it.first}=${it.second}" })
                .append("  → $s → ${chain(s).substringAfterLast(" → ")}\n")
        }
        val v = reduce(grand)
        sb.append("Name parts combined: ${chain(grand)}")
        if (v in masters) sb.append("\n$v is a Master Number and is not reduced.")
        sb.append("\nSystem: $system")
        return NumResult(key, title, v, sb.toString(), findDebt(rawTotal) ?: findDebt(grand))
    }

    fun expression(name: String) = nameNumber(name, { it != ' ' }, "expression", "Expression / Destiny Number")
    fun soulUrge(name: String) = nameNumber(name, { it in vowels() }, "soulUrge", "Soul Urge / Heart's Desire")
    fun personality(name: String) = nameNumber(name, { it != ' ' && it !in vowels() }, "personality", "Personality Number")

    fun maturity(lp: Int, ex: Int): NumResult {
        val s = lp + ex
        return NumResult("maturity", "Maturity Number", reduce(s), "Life Path $lp + Expression $ex = ${chain(s)}")
    }

    fun balance(name: String): NumResult {
        val initials = parts(name).map { it.first() }
        val vals = initials.map { letterValue(it) }
        val s = vals.sum()
        return NumResult("balance", "Balance Number", reduce(s, false),
            "Initials ${initials.joinToString(" ")} = ${vals.joinToString(" + ")} = ${chain(s, false)}")
    }

    fun letterCounts(name: String): IntArray {
        val c = IntArray(10)
        cleanName(name).filter { it != ' ' }.forEach { val v = letterValue(it); if (v in 1..9) c[v]++ }
        return c
    }

    fun karmicLessons(name: String): List<Int> {
        val c = letterCounts(name)
        return (1..9).filter { c[it] == 0 }
    }

    fun hiddenPassion(name: String): Pair<List<Int>, String> {
        val c = letterCounts(name)
        val max = (1..9).maxOf { c[it] }
        val nums = (1..9).filter { c[it] == max && max > 0 }
        return nums to (1..9).joinToString("  ") { "$it:${c[it]}" }
    }

    fun subconsciousSelf(name: String): NumResult {
        val missing = karmicLessons(name).size
        val v = 9 - missing
        return NumResult("subconscious", "Subconscious Self Number", v, "9 − $missing missing number(s) = $v")
    }

    fun personalYear(m: Int, d: Int, year: Int): NumResult {
        val rm = reduce(m, false); val rd = reduce(d, false); val ry = reduce(digitSum(year), false)
        val s = rm + rd + ry
        val v = reduce(s, false)
        return NumResult("py$year", "Personal Year $year", v, "Birth month $rm + birth day $rd + year $year ($ry) = ${chain(s, false)}")
    }

    fun personalMonth(py: Int, calMonth: Int): Int = reduce(py + calMonth, false)
    fun personalDay(pm: Int, calDay: Int): Int = reduce(pm + calDay, false)

    fun pinnacles(y: Int, m: Int, d: Int, lifePath: Int): List<Pinnacle> {
        val rm = reduce(m, false); val rd = reduce(d, false); val ry = reduce(digitSum(y), false)
        val lpSingle = reduce(lifePath, false)
        val firstEnd = 36 - lpSingle
        val p1 = reduce(rm + rd); val p2 = reduce(rd + ry); val p3 = reduce(p1 + p2); val p4 = reduce(rm + ry)
        val c1 = kotlin.math.abs(rm - rd); val c2 = kotlin.math.abs(rd - ry); val c3 = kotlin.math.abs(c1 - c2); val c4 = kotlin.math.abs(rm - ry)
        return listOf(
            Pinnacle(1, p1, c1, 0, firstEnd, "Pinnacle: month $rm + day $rd = $p1 · Challenge: |$rm − $rd| = $c1"),
            Pinnacle(2, p2, c2, firstEnd + 1, firstEnd + 9, "Pinnacle: day $rd + year $ry = $p2 · Challenge: |$rd − $ry| = $c2"),
            Pinnacle(3, p3, c3, firstEnd + 10, firstEnd + 18, "Pinnacle: P1 $p1 + P2 $p2 = $p3 · Challenge: |C1 − C2| = $c3"),
            Pinnacle(4, p4, c4, firstEnd + 19, null, "Pinnacle: month $rm + year $ry = $p4 · Challenge: |$rm − $ry| = $c4")
        )
    }

    /** Chinese / Lo Shu grid numerology from the digits of the date of birth. */
    fun loShu(y: Int, m: Int, d: Int, lifePath: Int): LoShu {
        val digits = "%02d%02d%04d".format(d, m, y).filter { it in '1'..'9' }.map { it - '0' }
        val c = IntArray(10); digits.forEach { c[it]++ }
        val present = (1..9).filter { c[it] > 0 }
        val missing = (1..9).filter { c[it] == 0 }
        val planeDefs = listOf(
            Triple(listOf(4, 9, 2), "Mental plane (4-9-2)", "thinking, memory and planning"),
            Triple(listOf(3, 5, 7), "Emotional plane (3-5-7)", "feeling, empathy and spiritual sensitivity"),
            Triple(listOf(8, 1, 6), "Practical plane (8-1-6)", "action, material management and service"),
            Triple(listOf(4, 3, 8), "Thought plane (4-3-8)", "ideas and imagination"),
            Triple(listOf(9, 5, 1), "Will plane (9-5-1)", "determination and perseverance"),
            Triple(listOf(2, 7, 6), "Action plane (2-7-6)", "turning plans into deeds"),
            Triple(listOf(4, 5, 6), "Golden Yoga plane (4-5-6)", "steady prosperity through discipline"),
            Triple(listOf(2, 5, 8), "Silver Yoga plane (2-5-8)", "property, stability and settled life")
        )
        val planes = planeDefs.filter { pd -> pd.first.all { c[it] > 0 } }.map { "${it.second}: complete — traditionally linked with ${it.third}." }
        return LoShu(c, present, missing, planes, reduce(d, false), reduce(lifePath, false))
    }

    /** Sum of digits and letters of any "personal number" — phone, house, car registration, workplace. */
    fun anyNumber(raw: String): NumResult {
        val chars = raw.uppercase().filter { it.isLetterOrDigit() }
        val vals = chars.map { if (it.isDigit()) it - '0' else letterValue(it) }
        val s = vals.sum()
        return NumResult("any", raw, reduce(s), "${chars.toList().zip(vals).joinToString(" + ") { if (it.first.isDigit()) "${it.second}" else "${it.first}(${it.second})" }} = ${chain(s)}")
    }
}
