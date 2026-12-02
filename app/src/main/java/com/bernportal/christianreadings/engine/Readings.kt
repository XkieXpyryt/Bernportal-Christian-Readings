package com.bernportal.christianreadings.engine

import com.bernportal.christianreadings.content.ChineseContent
import com.bernportal.christianreadings.content.Numbers
import com.bernportal.christianreadings.content.Scripture
import com.bernportal.christianreadings.content.Stars
import com.bernportal.christianreadings.data.Profile
import com.bernportal.christianreadings.data.Settings

/** Labels that tell the user what kind of statement they are reading. */
enum class Kind(val label: String) {
    CALCULATED("Calculated"), TRADITIONAL("Traditional interpretation"), SYMBOLIC("Symbolic interpretation"),
    REFLECTIVE("Reflective guidance"), SCRIPTURE("Scripture"), UNKNOWN("Unavailable / incomplete"), AI("AI-generated")
}

data class Section(val title: String, val kind: Kind, val body: String)

data class Reading(val title: String, val subtitle: String, val sections: List<Section>) {
    fun asText(): String = buildString {
        append(title).append("\n").append(subtitle).append("\n\n")
        sections.forEach { append("■ ").append(it.title).append(" [").append(it.kind.label).append("]\n").append(it.body).append("\n\n") }
    }
}

/** Everything calculated for a profile, computed once. */
class ProfileReport(val p: Profile, val s: Settings) {
    val num = Numerology(s.numerologySystem, s.yAsVowel)
    val lifePath = num.lifePath(p.year, p.month, p.day)
    val birthday = num.birthday(p.day)
    val expression = num.expression(p.birthName)
    val soul = num.soulUrge(p.birthName)
    val personality = num.personality(p.birthName)
    val maturity = num.maturity(lifePath.value, expression.value)
    val balance = num.balance(p.birthName)
    val karmicLessons = num.karmicLessons(p.birthName)
    val hiddenPassion = num.hiddenPassion(p.birthName)
    val subconscious = num.subconsciousSelf(p.birthName)
    val pinnacles = num.pinnacles(p.year, p.month, p.day, lifePath.value)
    val loShu = num.loShu(p.year, p.month, p.day, lifePath.value)
    val chart = ChartBuilder.build(p, s.houseSystem, s.zodiacSystem)
    val chinese = Chinese.forDate(p.year, p.month, p.day)
    val debts = listOfNotNull(lifePath.karmicDebt, birthday.karmicDebt, expression.karmicDebt, soul.karmicDebt, personality.karmicDebt).distinct()

    fun personalYear(y: Int) = num.personalYear(p.month, p.day, y)
    fun personalMonth(y: Int, m: Int) = num.personalMonth(personalYear(y).value, m)
    fun personalDay(y: Int, m: Int, d: Int) = num.personalDay(personalMonth(y, m), d)
    fun age(onYear: Int) = onYear - p.year

    val sunSign get() = Stars.signs[chart.sunSign]
    val moonSign get() = Stars.signs[chart.moonSign]
    val rising get() = chart.risingSign?.let { Stars.signs[it] }
    val deep get() = s.readingDepth >= 2
    val full get() = s.readingDepth >= 3

    private fun nm(n: Int) = Numbers.get(n)

    fun numberSection(r: NumResult, role: String): List<Section> {
        val m = nm(r.value)
        val out = mutableListOf(
            Section("${r.title}: ${r.value} — ${m.title}", Kind.CALCULATED, r.working),
            Section("What it represents", Kind.TRADITIONAL, "$role\n\nKeywords: ${m.keywords}\n\n${m.core}")
        )
        if (s.readingDepth >= 1) {
            out += Section("Strengths & challenges", Kind.TRADITIONAL, "Strengths: ${m.strengths}\n\nChallenges: ${m.challenges}")
        }
        if (deep) {
            out += Section("Emotions, communication & relationships", Kind.SYMBOLIC, "Emotional tendencies: ${m.emotional}\n\nCommunication: ${m.communication}\n\nRelationships: ${m.relationships}")
            out += Section("Work, learning & growth", Kind.SYMBOLIC, "Work and career themes: ${m.career}\n\nLearning style: ${m.learning}\n\nGrowth opportunity: ${m.growth}\n\nLife lesson: ${m.lesson}")
        }
        val v = Scripture.byRef(m.scriptureRef)
        out += Section("Biblical reflection", Kind.SCRIPTURE, m.biblical + (v?.let { "\n\n“${it.text}” — ${it.ref} (KJV)" } ?: ""))
        out += Section("Practical guidance", Kind.REFLECTIVE, m.practical)
        r.karmicDebt?.let { out += Section("Karmic debt marker ${it}", Kind.TRADITIONAL, Numbers.karmicDebt[it].orEmpty()) }
        return out
    }

    fun lifePathReading() = Reading("Life Path ${lifePath.value}", "Calculated from ${p.dobText()}",
        numberSection(lifePath, "Your Life Path is the most important number in numerology. It describes the overall road of your life — recurring themes, gifts and lessons.") +
                Section("How it combines with your Birthday Number ${birthday.value}", Kind.SYMBOLIC,
                    "Your Birthday Number adds a specific talent to the Life Path: ${nm(birthday.value).strengths} Together, ${nm(lifePath.value).title.lowercase()} and ${nm(birthday.value).title.lowercase()} suggest a life where ${nm(lifePath.value).keywords.substringBefore(" ·")} is expressed with ${nm(birthday.value).keywords.substringBefore(" ·")}."))

    fun coreNumbersReading(): Reading {
        val secs = mutableListOf<Section>()
        secs += numberSection(birthday, "Your Birthday Number describes a natural talent or practical ability you were born with.")
        secs += numberSection(expression, "Your Expression (Destiny) Number, from every letter of your full birth name, describes talents, abilities and the direction your life tends to take.")
        secs += numberSection(soul, "Your Soul Urge, from the vowels of your birth name, describes inner motivations — what your heart longs for.")
        secs += numberSection(personality, "Your Personality Number, from the consonants of your birth name, describes how others may first perceive you.")
        secs += numberSection(maturity, "Your Maturity Number describes themes that become stronger in later life, often from your 30s and 40s onward.")
        secs += Section("Balance Number ${balance.value}", Kind.CALCULATED, balance.working)
        secs += Section("Balance in stress", Kind.TRADITIONAL, "When under pressure, number ${balance.value} suggests: ${nm(balance.value).practical}")
        secs += Section("Karmic lessons", Kind.CALCULATED,
            if (karmicLessons.isEmpty()) "Every number 1–9 appears in your birth name — no karmic lessons by this method." else
                "Numbers missing from your name: ${karmicLessons.joinToString()}.\n\n" + karmicLessons.joinToString("\n") { "• $it — ${Numbers.karmicLesson[it]}" } +
                        "\n\nThese are traditional learning themes, not punishments or fate.")
        secs += Section("Hidden Passion ${hiddenPassion.first.joinToString(" & ")}", Kind.CALCULATED, "Letter-value counts in your name: ${hiddenPassion.second}\n\nMost repeated value(s) suggest a strong inner drive toward: " +
                hiddenPassion.first.joinToString("; ") { nm(it).keywords })
        secs += Section("Subconscious Self ${subconscious.value}", Kind.CALCULATED, subconscious.working + "\n\nTraditionally, a higher number suggests more inner resources to respond calmly in unexpected situations; a lower one suggests areas where faith and preparation help.")
        if (debts.isNotEmpty()) secs += Section("Karmic debt markers", Kind.TRADITIONAL, debts.joinToString("\n\n") { Numbers.karmicDebt[it].orEmpty() } + "\n\nIn Christ there is no condemnation (Romans 8:1); these are themes to grow in, not debts to fear.")
        return Reading("Core Numbers", "Birth name: ${p.birthName} · System: ${s.numerologySystem}", secs)
    }

    fun pinnaclesReading() = Reading("Pinnacles & Challenges", "Four life cycles", pinnacles.flatMap { pc ->
        listOf(
            Section("Pinnacle ${pc.index}: ${pc.number} (age ${pc.fromAge}${pc.toAge?.let { "–$it" } ?: "+"}; ${p.year + pc.fromAge}${pc.toAge?.let { "–${p.year + it}" } ?: " onward"})", Kind.CALCULATED, pc.working),
            Section("Theme & opportunity", Kind.TRADITIONAL, "${nm(pc.number).title}: ${nm(pc.number).keywords}. ${nm(pc.number).growth}"),
            Section("Challenge ${pc.challenge}", Kind.TRADITIONAL, Numbers.challenge[pc.challenge].orEmpty()),
            Section("Reflection", Kind.REFLECTIVE, "Looking at these years, where did you see ${nm(pc.number).keywords.substringBefore(" ·")} at work? How can you invite God into this season?")
        )
    })

    fun loShuReading(): Reading {
        val g = listOf(listOf(4, 9, 2), listOf(3, 5, 7), listOf(8, 1, 6))
        val grid = g.joinToString("\n") { row -> row.joinToString("  |  ") { n -> if (loShu.counts[n] > 0) n.toString().repeat(loShu.counts[n]).padEnd(3) else " · " } }
        return Reading("Chinese Lo Shu Numerology", "Grid from the digits of ${p.dobText()}", listOf(
            Section("Your Lo Shu grid", Kind.CALCULATED, "$grid\n\nPresent: ${loShu.present.joinToString()}\nMissing: ${loShu.missing.joinToString().ifBlank { "none" }}"),
            Section("Driver (Psychic) number ${loShu.driver} · Conductor number ${loShu.conductor}", Kind.CALCULATED, "Driver = day of birth reduced (${p.day} → ${loShu.driver}). Conductor = Life Path reduced to a single digit (${loShu.conductor})."),
            Section("Complete planes", Kind.TRADITIONAL, loShu.planes.ifEmpty { listOf("No complete planes — growth comes from developing balance across thought, feeling and action.") }.joinToString("\n")),
            Section("Missing numbers", Kind.TRADITIONAL, loShu.missing.joinToString("\n") { "• $it — ${Numbers.karmicLesson[it]}" }.ifBlank { "None." }),
            Section("Note", Kind.REFLECTIVE, "The Lo Shu grid comes from the ancient Chinese magic square and is a cultural tradition. Use it as a mirror for reflection; God's Word remains the lamp for your feet (Psalm 119:105).")
        ))
    }

    fun chineseReading(): Reading {
        val a = ChineseContent.animals[Chinese.animals.indexOf(chinese.animal)]
        val y27 = Chinese.forYear(2027); val y28 = Chinese.forYear(2028); val y26 = Chinese.forYear(2026)
        fun rel(year: ChineseSign) = when {
            year.animal == chinese.animal -> "your own animal year (Ben Ming Nian) — traditionally a year to move carefully and stay grounded."
            year.animal in chinese.allies -> "a traditional ally of your sign — a supportive year in the tradition."
            year.animal == chinese.clash -> "your traditional opposite — a year that calls for patience and wisdom."
            else -> "a neutral relationship in the tradition."
        }
        return Reading("Chinese Astrology", "${chinese.element} ${chinese.animal} (${chinese.yinYang}) · ${chinese.stem}-${chinese.branch}", listOf(
            Section("Calculation", Kind.CALCULATED, chinese.working),
            Section("The ${chinese.animal}", Kind.TRADITIONAL, "${a.traits}\n\nStrengths: ${a.strengths}\nChallenges: ${a.challenges}\nCareer themes: ${a.career}"),
            Section("${chinese.element} element", Kind.TRADITIONAL, "${chinese.element} traditionally adds ${ChineseContent.elements[chinese.element]}."),
            Section("Allies & opposite", Kind.TRADITIONAL, "Traditional allies (San He trine): ${chinese.allies.joinToString()}. Traditional opposite: ${chinese.clash}."),
            Section("2026–2028 cycle", Kind.TRADITIONAL, "2026 ${y26.element} ${y26.animal}: ${rel(y26)}\n2027 ${y27.element} ${y27.animal} (from about 4 Feb 2027): ${rel(y27)}\n2028 ${y28.element} ${y28.animal} (from about 4 Feb 2028): ${rel(y28)}"),
            Section("About this tradition", Kind.REFLECTIVE, ChineseContent.note)
        ))
    }

    fun astrologyReading(): Reading {
        val secs = mutableListOf<Section>()
        secs += Section("Calculation notes", Kind.CALCULATED, (chart.notes + "Zodiac: ${chart.zodiac}. Houses: ${chart.houseSystem}.").joinToString("\n\n"))
        val sun = sunSign
        secs += Section("Sun in ${sun.name} ${sun.glyph}", Kind.CALCULATED, "Sun at ${Astro.formatDeg(chart.get("Sun")!!.longitude)}" + (chart.get("Sun")!!.house?.let { ", house $it" } ?: ""))
        secs += Section("Your Sun sign", Kind.TRADITIONAL, "Identity & vitality: ${sun.element} · ${sun.modality} · ruled by ${sun.ruler} · ${sun.symbol}.\n\nStrengths: ${sun.strengths}\nChallenges: ${sun.challenges}\nGrowth: ${sun.growth}")
        val moon = moonSign
        secs += Section("Moon in ${moon.name} ${moon.glyph}", if (chart.moonSignCertain) Kind.CALCULATED else Kind.UNKNOWN,
            "Moon at ${Astro.formatDeg(chart.get("Moon")!!.longitude)} — ${chart.get("Moon")!!.confidence}")
        secs += Section("Your emotional world", Kind.SYMBOLIC, "Emotional style: ${moon.emotional}\nInner needs & comfort: ${Stars.elementNote[moon.element]}.\nIn relationships: ${moon.relationships}")
        val r = rising
        if (r != null) {
            secs += Section("Ascendant in ${r.name} ${r.glyph}", Kind.CALCULATED, "Ascendant at ${Astro.formatDeg(chart.ascendant!!)} · Midheaven at ${Astro.formatDeg(chart.midheaven!!)}")
            secs += Section("First impressions & approach to life", Kind.SYMBOLIC, "${r.communication} Your approach to new experiences carries ${Stars.elementNote[r.element]}. Make the most of: ${r.strengths}")
        } else {
            secs += Section("Ascendant / Rising sign", Kind.UNKNOWN, "Not calculated. The Ascendant changes sign roughly every two hours, so it cannot be given honestly without an accurate birth time, place and time zone.")
        }
        for (pl in chart.placements.filter { it.body !in listOf("Sun", "Moon") }) {
            val info = Stars.planets.firstOrNull { it.name == pl.body } ?: continue
            val outer = pl.body in listOf("Uranus", "Neptune", "Pluto")
            secs += Section("${info.glyph} ${pl.body} in ${Zodiac.names[pl.sign]}${if (pl.retrograde) " ℞" else ""}${pl.house?.let { " · house $it" } ?: ""}", Kind.CALCULATED,
                "${Astro.formatDeg(pl.longitude)} — ${pl.confidence}${if (pl.retrograde) "\nRetrograde at birth (apparent backward motion)." else ""}")
            secs += Section("${pl.body}: ${info.themes}", Kind.SYMBOLIC, Stars.planetInSign(pl.body, pl.sign) +
                    (if (outer) "\n\nThis is a slow-moving, generational placement shared by everyone born within several years of you, so it is read lightly." else "") +
                    (pl.house?.let { "\n\nHouse $it: ${Stars.houses[it - 1]}." } ?: "") + "\n\nReflection: ${info.question}")
        }
        if (chart.aspects.isNotEmpty()) secs += Section("Major aspects", Kind.CALCULATED, chart.aspects.take(if (deep) 14 else 6).joinToString("\n") {
            "${Zodiac.planetGlyph[it.a]} ${it.a} ${it.type} ${Zodiac.planetGlyph[it.b]} ${it.b} (orb ${"%.1f".format(it.orb)}°) — ${Stars.aspects[it.type]}"
        })
        secs += Section("Stars & Scripture", Kind.SCRIPTURE, Stars.starsAndScripture)
        return Reading("Birth Chart", "${sun.name} Sun · ${moon.name} Moon${r?.let { " · ${it.name} Rising" } ?: ""}", secs)
    }

    /** The integrated 15-part personal life reading. */
    fun fullReading(): Reading {
        val lp = nm(lifePath.value); val ex = nm(expression.value); val su = nm(soul.value); val pe = nm(personality.value)
        val sun = sunSign; val moon = moonSign; val r = rising
        val strengthsAll = listOf(lp, ex, su).map { it.strengths.substringBefore(",") }.distinct()
        val py27 = personalYear(2027).value; val py28 = personalYear(2028).value
        val secs = listOf(
            Section("Why these are combined", Kind.REFLECTIVE, "This reading brings together your calculated Life Path, name numbers, Sun, Moon and (where known) Rising sign, plus Chinese and Lo Shu traditions. Each tradition speaks in symbols; where they agree, a theme is worth reflecting on. Scripture is the anchor for every section."),
            Section("1. Your Core Identity", Kind.SYMBOLIC, "Life Path ${lifePath.value} (${lp.title}) with Expression ${expression.value} (${ex.title}) and a ${sun.name} Sun.\n\n${lp.core}\n\nYour name adds: ${ex.core}\n\nThe ${sun.name} Sun colours this with ${Stars.elementNote[sun.element]}. Your Chinese sign, the ${chinese.element} ${chinese.animal}, is traditionally ${ChineseContent.animals[Chinese.animals.indexOf(chinese.animal)].traits.lowercase()}"),
            Section("2. Your Inner World", Kind.SYMBOLIC, "Soul Urge ${soul.value} (${su.title}) and Moon in ${moon.name}${if (!chart.moonSignCertain) " (uncertain without birth time)" else ""}.\n\nInner motivation: ${su.core}\n\nEmotional needs: ${moon.emotional}\n\nReflect: \"Keep thy heart with all diligence; for out of it are the issues of life\" (Proverbs 4:23)."),
            Section("3. Your Outer Personality", if (r == null) Kind.SYMBOLIC else Kind.SYMBOLIC, "Personality Number ${personality.value} (${pe.title}): ${pe.communication}\n\n" +
                    (r?.let { "Rising in ${it.name}: ${it.communication}" } ?: "Rising sign not available without a reliable birth time, so this section uses the Personality Number only.")),
            Section("4. Your Strengths", Kind.SYMBOLIC, "Recurring strengths across your profile: ${strengthsAll.joinToString("; ")}.\n\nFrom your Sun sign: ${sun.strengths}\n\nFrom your Lo Shu grid: ${loShu.planes.firstOrNull() ?: "balanced development across planes."}"),
            Section("5. Your Growth Areas", Kind.SYMBOLIC, "Potential challenges: ${lp.challenges}\n\nSun sign watch-points: ${sun.challenges}\n\nLearning themes from your name: ${karmicLessons.joinToString { Numbers.karmicLesson[it].orEmpty().lowercase() }.ifBlank { "none missing" }}."),
            Section("6. Your Life Direction", Kind.REFLECTIVE, "Life lesson: ${lp.lesson} Growth path: ${lp.growth}\n\nYour Maturity Number ${maturity.value} suggests later-life themes of ${nm(maturity.value).keywords}.\n\n\"A man's heart deviseth his way: but the LORD directeth his steps\" (Proverbs 16:9)."),
            Section("7. Your Relationship Patterns", Kind.SYMBOLIC, "${lp.relationships}\n\nSoul Urge in love: ${su.relationships}\n\n${sun.name} Sun: ${sun.relationships}\n\nThese describe tendencies, never destiny. Love is patient and kind (1 Corinthians 13:4)."),
            Section("8. Your Career & Work Themes", Kind.SYMBOLIC, "Natural fields suggested by your numbers: ${lp.career}\n\nExpression ${expression.value}: ${ex.career}\n\n${sun.name}: ${sun.career}\n\n${chinese.animal}: ${ChineseContent.animals[Chinese.animals.indexOf(chinese.animal)].career}\n\nThese are themes for reflection, not guarantees of success."),
            Section("9. Your Financial Mindset Reflection", Kind.REFLECTIVE, "Your profile suggests money is best handled through ${if (lifePath.value in listOf(4, 8, 22)) "structure and long-term planning, guarding against over-work" else if (lifePath.value in listOf(3, 5)) "a simple budget and saving rules that protect against impulse" else "values-led planning and generosity with clear boundaries"}.\n\nPractice: plan, save, give and avoid debt pressure. \"The plans of the diligent tend only to plenteousness\" (Proverbs 21:5). Numerology and astrology are not financial forecasting tools."),
            Section("10. Personal Challenges", Kind.REFLECTIVE, "Under stress (Balance ${balance.value}): ${nm(balance.value).practical}\n\nPinnacle challenge now: ${pinnacles.firstOrNull { age(2027) >= it.fromAge && (it.toAge == null || age(2027) <= it.toAge) }?.let { Numbers.challenge[it.challenge] } ?: "—"}\n\nBring heavy burdens to Christ: Matthew 11:28."),
            Section("11. Relationships & Family", Kind.REFLECTIVE, "Communicate with ${pe.communication.lowercase()}\nConnection grows through: ${moon.relationships.lowercase()}\nPractise forgiveness quickly (Ephesians 4:32) and keep healthy boundaries."),
            Section("12. Personal Transformation", Kind.REFLECTIVE, "Your 2027 Personal Year is $py27 and 2028 is $py28.\n2027: ${Numbers.personalYear[py27]}\n2028: ${Numbers.personalYear[py28]}\n\n\"Be ye transformed by the renewing of your mind\" (Romans 12:2)."),
            Section("13. Spiritual Growth", Kind.SCRIPTURE, "${lp.biblical}\n\nSuggested practice: daily Scripture reading, prayer at morning and evening, a weekly Sabbath rest and one act of service each week."),
            Section("14. Your Personal Blueprint", Kind.SYMBOLIC, "Life Path ${lifePath.value} · Birthday ${birthday.value} · Expression ${expression.value} · Soul ${soul.value} · Personality ${personality.value} · Maturity ${maturity.value}\n" +
                    "${sun.glyph} ${sun.name} Sun · ${moon.glyph} ${moon.name} Moon${r?.let { " · ${it.glyph} ${it.name} Rising" } ?: ""} · ${chinese.element} ${chinese.animal}\n\nIn one sentence: a ${lp.title.lowercase().removePrefix("the ")} whose heart seeks ${su.keywords.substringBefore(" ·")}, called to grow in ${lp.growth.substringBefore(";").lowercase()}"),
            Section("15. Practical Life Guidance", Kind.REFLECTIVE, "Goals: ${lp.practical}\nRelationships: ${su.practical}\nWork: ${ex.practical}\nLearning: ${lp.learning}\nWellbeing: rest, exercise, sleep and community matter as much as insight.\nReflection: journal once a week about where you saw God at work.")
        )
        return Reading("Your Personal Life Reading", "${p.birthName} · ${p.dobText()}", if (s.readingDepth == 0) secs.take(6) else secs)
    }

    fun yearReading(year: Int): Reading {
        val py = personalYear(year)
        val n = nm(py.value)
        val uy = Numerology.universalYear(year)
        val cs = Chinese.forYear(year)
        val verse = Scripture.pick(year + py.value, Scripture.themeForNumber[py.value])
        val events = SkyEvents.all().filter { it.year == year && (it.type == "Eclipse" || it.type == "Station" && it.title.startsWith("Mercury")) }
        val secs = mutableListOf(
            Section("Personal Year ${py.value}", Kind.CALCULATED, py.working + "\nUniversal year $year = ${Numerology.chain(Numerology.digitSum(year))}"),
            Section("Theme of the year", Kind.TRADITIONAL, Numbers.personalYear[py.value].orEmpty()),
            Section("Astrology overview", Kind.CALCULATED, "Key sky events in $year (computed / NASA eclipse data):\n" + events.joinToString("\n") { "• ${it.day} ${monthShort(it.month)}: ${it.title}" } +
                    "\n\nChinese year: ${cs.element} ${cs.animal} (from about 4 Feb $year)."),
            Section("Personal development", Kind.REFLECTIVE, "Focus on: ${n.growth} ${n.practical}"),
            Section("Relationships", Kind.REFLECTIVE, n.relationships),
            Section("Career & work", Kind.REFLECTIVE, "${n.career} Remember: these are themes for reflection, not predictions."),
            Section("Learning & opportunities", Kind.REFLECTIVE, n.learning),
            Section("Emotional reflection", Kind.REFLECTIVE, n.emotional),
            Section("Spiritual growth", Kind.SCRIPTURE, "“${verse.text}” — ${verse.ref}\n\n${n.biblical}"),
            Section("Challenges", Kind.TRADITIONAL, n.challenges),
            Section("Quarterly review", Kind.REFLECTIVE, (0..3).joinToString("\n\n") { q ->
                val ms = (q * 3 + 1..q * 3 + 3).map { personalMonth(year, it) }
                "Q${q + 1} (${monthShort(q * 3 + 1)}–${monthShort(q * 3 + 3)}): personal months ${ms.joinToString()} — focus on ${ms.distinct().joinToString(", ") { Numbers.personalMonth[it]!!.first.lowercase() }}. Goal: ${Numbers.personalMonth[ms[0]]!!.second}"
            }),
            Section("Yearly intention", Kind.REFLECTIVE, "\"In $year, with God's help, I will ${n.keywords.substringBefore(" ·")} wisely, ${n.lesson.lowercase().removeSuffix(".")}.\"\n\nGoal setting: write three goals — one spiritual, one relational, one practical — and review them each quarter.")
        )
        return Reading("$year Life Guide", "Personal Year ${py.value} · ${n.title}", secs)
    }

    fun monthReading(year: Int, month: Int): Reading {
        val pm = personalMonth(year, month)
        val (theme, focus, challenge) = Numbers.personalMonth[pm]!!
        val n = nm(pm)
        val verse = Scripture.pick(year * 12 + month, Scripture.themeForNumber[pm])
        val ev = SkyEvents.forMonth(year, month).filter { it.type != "Moon" || it.title.startsWith("New") || it.title.startsWith("Full") }
        val decl = Scripture.declarations[(year * 12 + month) % Scripture.declarations.size]
        return Reading("${monthName(month)} $year", "Personal Month $pm · $theme", listOf(
            Section("Personal Month $pm", Kind.CALCULATED, "Personal Year ${personalYear(year).value} + month $month = ${Numerology.chain(personalYear(year).value + month, false)}"),
            Section("Theme: $theme", Kind.TRADITIONAL, "${n.keywords}. ${Numbers.personalYear[pm]}"),
            Section("Sky this month", Kind.CALCULATED, ev.joinToString("\n") { "• ${it.day}: ${it.title}" }.ifBlank { "No major events listed." } + "\n(Dates in UT; astronomy is calculated, meanings are symbolic.)"),
            Section("Growth opportunity", Kind.REFLECTIVE, n.growth),
            Section("Relationship reflection", Kind.REFLECTIVE, n.relationships),
            Section("Career reflection", Kind.REFLECTIVE, n.career),
            Section("Spiritual reflection", Kind.SCRIPTURE, "“${verse.text}” — ${verse.ref}"),
            Section("Potential challenge", Kind.TRADITIONAL, challenge),
            Section("Suggested focus & practical action", Kind.REFLECTIVE, focus),
            Section("Journal prompt", Kind.REFLECTIVE, "Where do I sense God leading me to ${theme.lowercase()} this month, and what is one step I can take this week?"),
            Section("Monthly affirmation", Kind.SCRIPTURE, "By God's grace I ${theme.lowercase()} with faith and wisdom this month. (${verse.ref})"),
            Section("Scripture declaration: ${decl.title}", Kind.SCRIPTURE, decl.text + "\n\n" + decl.scriptureRefs)
        ))
    }

    fun dayReading(year: Int, month: Int, day: Int): Reading {
        val pd = personalDay(year, month, day)
        val n = nm(pd)
        val (theme, focus, challenge) = Numbers.personalMonth[pd]!!
        val verse = Scripture.pick(year * 400 + month * 31 + day)
        val moonSign = Zodiac.names[Astro.signIndex(Astro.moon(Astro.julianDay(year, month, day, 12.0)))]
        val elong = Astro.elongation(Astro.julianDay(year, month, day, 12.0))
        val phase = when { elong < 22.5 || elong >= 337.5 -> "New Moon"; elong < 67.5 -> "Waxing Crescent"; elong < 112.5 -> "First Quarter"; elong < 157.5 -> "Waxing Gibbous"; elong < 202.5 -> "Full Moon"; elong < 247.5 -> "Waning Gibbous"; elong < 292.5 -> "Last Quarter"; else -> "Waning Crescent" }
        return Reading("$day ${monthName(month)} $year", "Personal Day $pd · $theme", listOf(
            Section("Personal Day $pd", Kind.CALCULATED, "Personal Month ${personalMonth(year, month)} + day $day = ${Numerology.chain(personalMonth(year, month) + day, false)}"),
            Section("Daily theme", Kind.TRADITIONAL, "$theme — ${n.keywords}"),
            Section("Sky today", Kind.CALCULATED, "Moon in $moonSign · $phase (computed for 12:00 UT)."),
            Section("Verse of the day", Kind.SCRIPTURE, "“${verse.text}” — ${verse.ref}"),
            Section("Focus & suggested activity", Kind.REFLECTIVE, focus),
            Section("Emotional awareness", Kind.REFLECTIVE, "Watch for: $challenge"),
            Section("Mindfulness prompt", Kind.REFLECTIVE, "Pause three times today, breathe slowly and pray: \"Lord, order my steps in Your word\" (Psalm 119:133)."),
            Section("Affirmation", Kind.SCRIPTURE, "This is the day which the LORD hath made; I will rejoice and be glad in it."),
            Section("Journal question", Kind.REFLECTIVE, "What did ${theme.lowercase()} look like for me today?")
        ))
    }

    fun nameReading(label: String, name: String): Reading {
        val e = num.expression(name); val su = num.soulUrge(name); val pe = num.personality(name)
        val (hp, counts) = num.hiddenPassion(name)
        return Reading("$label: $name", "Expression ${e.value} · Soul ${su.value} · Personality ${pe.value}", listOf(
            Section("Letter map", Kind.CALCULATED, e.working),
            Section("Soul Urge ${su.value}", Kind.CALCULATED, su.working),
            Section("Personality ${pe.value}", Kind.CALCULATED, pe.working),
            Section("Repeated values", Kind.CALCULATED, "$counts\nMost repeated: ${hp.joinToString()}"),
            Section("Symbolic interpretation", Kind.TRADITIONAL, "Expression ${e.value}: ${nm(e.value).keywords}.\nSoul Urge ${su.value}: ${nm(su.value).keywords}.\nPersonality ${pe.value}: ${nm(pe.value).keywords}."),
            Section("Note", Kind.REFLECTIVE, "Changing or using a different name does not guarantee wealth, marriage, health or a changed destiny. Your identity is secure in Christ (Galatians 2:20).")
        ))
    }

    companion object {
        fun monthName(m: Int) = Profile.monthNames[m - 1]
        fun monthShort(m: Int) = Profile.monthNames[m - 1].take(3)
    }
}

object Compatibility {
    fun reading(a: ProfileReport, b: ProfileReport): Reading {
        val lpA = a.lifePath.value; val lpB = b.lifePath.value
        val sa = a.sunSign; val sb = b.sunSign
        val elemNote = when {
            sa.element == sb.element -> "Same element (${sa.element}): natural understanding of each other's style."
            setOf(sa.element, sb.element) == setOf("Fire", "Air") || setOf(sa.element, sb.element) == setOf("Earth", "Water") -> "Complementary elements (${sa.element} & ${sb.element}): traditionally supportive."
            else -> "Different elements (${sa.element} & ${sb.element}): growth through appreciating differences."
        }
        val ca = a.chinese; val cb = b.chinese
        val chineseNote = when {
            cb.animal in ca.allies -> "Traditional allies (San He)."
            cb.animal == ca.clash -> "Traditional opposites — patience and understanding needed."
            ca.animal == cb.animal -> "Same animal — similar instincts."
            else -> "Neutral in the tradition."
        }
        val moonLine = if (a.chart.moonSignCertain && b.chart.moonSignCertain)
            "Moon ${a.moonSign.name} & ${b.moonSign.name}: emotional styles — ${a.moonSign.emotional} / ${b.moonSign.emotional}" else "Moon comparison limited because at least one birth time is unknown and the Moon changed sign that day."
        val venusA = a.chart.get("Venus")!!; val venusB = b.chart.get("Venus")!!
        return Reading("Compatibility Reflection", "${a.p.firstName} & ${b.p.firstName}", listOf(
            Section("Life Path comparison", Kind.CALCULATED, "${a.p.firstName}: $lpA (${Numbers.get(lpA).title}) · ${b.p.firstName}: $lpB (${Numbers.get(lpB).title})"),
            Section("Numerology themes", Kind.SYMBOLIC, "${Numbers.get(lpA).relationships}\n\n${Numbers.get(lpB).relationships}"),
            Section("Expression & Birthday", Kind.CALCULATED, "Expression ${a.expression.value} & ${b.expression.value}; Birthday ${a.birthday.value} & ${b.birthday.value}."),
            Section("Sun signs ${sa.glyph} ${sb.glyph}", Kind.SYMBOLIC, "${sa.name} & ${sb.name}. $elemNote"),
            Section("Moon signs", Kind.SYMBOLIC, moonLine),
            Section("Venus", Kind.SYMBOLIC, "Venus in ${Zodiac.names[venusA.sign]} & ${Zodiac.names[venusB.sign]} — how each gives and receives affection."),
            Section("Chinese signs", Kind.TRADITIONAL, "${ca.element} ${ca.animal} & ${cb.element} ${cb.animal}: $chineseNote"),
            Section("Communication & values", Kind.REFLECTIVE, "${a.p.firstName} tends to communicate: ${Numbers.get(a.personality.value).communication}\n${b.p.firstName} tends to communicate: ${Numbers.get(b.personality.value).communication}"),
            Section("Reflection questions", Kind.REFLECTIVE, "• What do we each need to feel loved?\n• How do we handle disagreement?\n• What shared purpose do we serve together?\n• How can we pray for each other this week?"),
            Section("Important", Kind.REFLECTIVE, "No relationship is destined, doomed or guaranteed by numbers or stars. Love is a daily choice, built on faithfulness, communication and grace (Colossians 3:14).")
        ))
    }
}
