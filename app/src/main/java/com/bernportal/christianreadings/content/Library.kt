package com.bernportal.christianreadings.content

data class Article(val category: String, val title: String, val body: String)

object Library {
    val articles: List<Article> by lazy {
        val list = mutableListOf(
            Article("Faith Foundation", "How to use this app as a Christian", """Bernportal Christian Readings is built on one conviction: "Jesus Christ is the way, the truth, and the life" (John 14:6). Numbers and stars are part of God's creation and have long been studied as symbols, but they are not a source of salvation, guidance or power.

Use each reading as a mirror for reflection, then bring what you see to God in prayer and test it by Scripture (1 Thessalonians 5:21). Where a reading and the Bible differ, the Bible wins. Where a reading creates fear, set it aside — "God hath not given us the spirit of fear" (2 Timothy 1:7)."""),
            Article("Faith Foundation", "What the Bible says about the stars", Stars.starsAndScripture),
            Article("Faith Foundation", "Prayer, declarations and faith", """Biblical declarations speak God's promises back to Him in faith. They are not incantations or spells: their power is in the faithfulness of God, not in repeating words. Jesus warned against "vain repetitions" (Matthew 6:7) and taught us to pray "Thy will be done" (Matthew 6:10).

How to use the declarations: read the Scripture references first, pray them personally, then act in obedience and wisdom. ${Scripture.honestNote}"""),
            Article("Numerology", "Introduction to numerology", "Numerology is the traditional study of symbolic meanings attached to numbers. Modern Western numerology is usually traced to the Pythagorean school of ancient Greece and was popularised in the early twentieth century. It converts dates and names into numbers and interprets them symbolically. It is not a science and cannot predict events."),
            Article("Numerology", "Pythagorean system", "Letters are numbered in order and repeat every nine: A, J, S = 1; B, K, T = 2; C, L, U = 3; D, M, V = 4; E, N, W = 5; F, O, X = 6; G, P, Y = 7; H, Q, Z = 8; I, R = 9. This is the default system in the app."),
            Article("Numerology", "Chaldean system", "The Chaldean system, associated with ancient Babylon, assigns values 1–8 based on sound (9 is considered sacred and not assigned): A I J Q Y = 1; B K R = 2; C G L S = 3; D M T = 4; E H N X = 5; U V W = 6; O Z = 7; F P = 8. Results can differ from Pythagorean numerology — traditions vary and neither is 'correct'."),
            Article("Numerology", "Master numbers 11, 22 and 33", "In Western numerology 11, 22 and 33 are not reduced when they appear in core calculations. They are said to carry intensified potential and pressure. Biblical numerology does not use the idea of master numbers; the app shows both views."),
            Article("Numerology", "Karmic debt numbers", "13, 14, 16 and 19 are called 'karmic debt' numbers in some modern traditions. The idea of past-life debt is not biblical; the app presents them only as learning themes. In Christ, \"there is therefore now no condemnation\" (Romans 8:1)."),
            Article("Numerology", "Personal years, months and days", "Personal Year = birth month + birth day + calendar year (each reduced). Personal Month = Personal Year + calendar month. Personal Day = Personal Month + calendar day. They run in nine-year cycles from 1 (beginnings) to 9 (completion)."),
            Article("Numerology", "Pinnacles and challenges", "Four Pinnacles describe long life seasons. The first lasts until age 36 minus your Life Path (reduced to one digit); the next two last nine years each; the fourth continues for life. Challenges are found by subtracting the date components."),
            Article("Numerology", "Lo Shu grid (Chinese numerology)", "The Lo Shu is a 3×3 magic square (4-9-2 / 3-5-7 / 8-1-6) from ancient Chinese tradition in which every row, column and diagonal adds to 15. Digits from the date of birth are placed in the grid; repeated, missing and complete lines are interpreted symbolically."),
            Article("Numerology", "Limitations", "Numerology results depend on the system and the name used. Different books give different meanings. Treat all interpretations as symbolic prompts, never as fixed fate."),
            Article("Astrology", "Introduction to astrology", "Astrology interprets the positions of the Sun, Moon and planets against the zodiac at a moment in time. The astronomy (where the planets are) is real and calculable; the interpretation is a tradition, not a science."),
            Article("Astrology", "Elements and modalities", "Fire (Aries, Leo, Sagittarius), Earth (Taurus, Virgo, Capricorn), Air (Gemini, Libra, Aquarius), Water (Cancer, Scorpio, Pisces). Cardinal signs initiate, Fixed signs sustain, Mutable signs adapt."),
            Article("Astrology", "How the birth chart is calculated", "The app computes positions offline: the Sun and Moon with Jean Meeus's algorithms, the planets with NASA JPL Keplerian elements (valid 1800–2050, accurate to a few arcminutes), and the Ascendant from local sidereal time, latitude and the obliquity of the ecliptic. Houses use Whole Sign (default) or Equal houses. Chiron is not computed."),
            Article("Astrology", "Why birth time matters", "The Ascendant moves through all twelve signs in a day — about one degree every four minutes — so it needs an accurate time, place and time zone. The Moon moves about 13° a day, so with an unknown time the Moon sign may be uncertain. The app tells you when this happens rather than guessing."),
            Article("Astrology", "Tropical vs sidereal zodiac", "The tropical zodiac (Western) starts at the spring equinox. The sidereal zodiac (Vedic) is aligned to the stars and is currently about 24° behind. The app defaults to tropical and offers an approximate Lahiri sidereal option."),
            Article("Astrology", "Retrogrades", "A planet appears to move backwards when Earth overtakes it (or it overtakes Earth). This is an optical effect of orbital speeds; nothing physically reverses."),
            Article("Astrology", "Transits and synastry", "Transits compare today's sky with a birth chart. Synastry compares two people's charts. The compatibility centre offers a light, reflective synastry using Sun, Moon and Venus."),
            Article("Astrology", "Eclipses 2027–2028", "2027: annular solar (6 Feb), penumbral lunar (20 Feb), penumbral lunar (18 Jul), total solar (2 Aug — Spain, North Africa, Egypt, Arabia), penumbral lunar (17 Aug). 2028: partial lunar (12 Jan), annular solar (26 Jan), partial lunar (6 Jul), total solar (22 Jul — Australia, New Zealand), total lunar (31 Dec). Source: NASA eclipse predictions by Espenak & Meeus."),
            Article("Chinese Astrology", "The twelve animals and five elements", "The Chinese zodiac cycles through twelve animals (Rat to Pig) and five elements (Wood, Fire, Earth, Metal, Water) with yin and yang, giving a sixty-year cycle. 2026 is the Fire Horse, 2027 the Fire Goat, 2028 the Earth Monkey."),
            Article("Chinese Astrology", "When does the Chinese year start?", ChineseContent.note),
            Article("Spirituality", "Gratitude", "\"In every thing give thanks: for this is the will of God in Christ Jesus concerning you\" (1 Thessalonians 5:18). Try writing three specific thanks each evening."),
            Article("Spirituality", "Christian meditation", "Biblical meditation fills the mind with God's Word rather than emptying it (Psalm 1:2; Joshua 1:8). Read a short passage slowly, notice a phrase, pray it back to God and rest in His presence."),
            Article("Spirituality", "Journaling", "Write what happened, what you felt, what Scripture says and how you will respond. Over months the journal becomes a record of God's faithfulness."),
            Article("Spirituality", "Forgiveness", "Forgiveness releases a debt to God's justice; it does not excuse wrong or require unsafe reconciliation (Ephesians 4:32; Romans 12:19)."),
            Article("Spirituality", "Purpose and calling", "\"For we are his workmanship, created in Christ Jesus unto good works\" (Ephesians 2:10). Purpose grows from gifts, opportunities, burdens and obedience day by day."),
            Article("Spirituality", "Sabbath rest", "God modelled rest on the seventh day (Genesis 2:2) and Jesus invites the weary to come to Him (Matthew 11:28). Plan a weekly rhythm of rest, worship and joy.")
        )
        Stars.signs.forEach { s ->
            list += Article("Zodiac Signs", "${s.glyph} ${s.name} (${s.dates})", "Element: ${s.element} · Modality: ${s.modality} · Ruler: ${s.ruler} · Symbol: ${s.symbol}\n\nStrengths: ${s.strengths}\nChallenges: ${s.challenges}\nCommunication: ${s.communication}\nEmotional patterns: ${s.emotional}\nRelationships: ${s.relationships}\nCareer themes: ${s.career}\nPersonal growth: ${s.growth}\nSpiritual reflection: ${s.spiritual} (${s.scripture})")
        }
        Stars.planets.forEach { p -> list += Article("Planets", "${p.glyph} ${p.name}", "${p.description}\n\nThemes: ${p.themes}\nReflection: ${p.question}") }
        Stars.houses.forEachIndexed { i, h -> list += Article("Houses", "House ${i + 1}", h) }
        Stars.aspects.forEach { (k, v) -> list += Article("Aspects", k, v) }
        Numbers.meanings.values.forEach { m -> list += Article("Number Meanings", "${m.n} — ${m.title}", "${m.keywords}\n\n${m.core}\n\nBiblical: ${m.biblical}") }
        Numbers.biblical.forEach { (k, v) -> list += Article("Biblical Numbers", "Number $k", v) }
        ChineseContent.animals.forEach { a -> list += Article("Chinese Animals", a.name, "${a.traits}\nStrengths: ${a.strengths}\nChallenges: ${a.challenges}\nCareers: ${a.career}") }
        list
    }

    fun search(q: String): List<Article> = if (q.isBlank()) articles else articles.filter { it.title.contains(q, true) || it.body.contains(q, true) || it.category.contains(q, true) }
}
