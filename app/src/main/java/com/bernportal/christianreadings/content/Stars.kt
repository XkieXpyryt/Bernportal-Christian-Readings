package com.bernportal.christianreadings.content

data class SignInfo(
    val name: String, val glyph: String, val dates: String, val element: String, val modality: String, val ruler: String, val symbol: String,
    val strengths: String, val challenges: String, val communication: String, val emotional: String, val relationships: String,
    val career: String, val growth: String, val spiritual: String, val scripture: String
)

data class PlanetInfo(val name: String, val glyph: String, val themes: String, val description: String, val question: String)

object Stars {
    val signs = listOf(
        SignInfo("Aries", "♈", "21 Mar – 19 Apr", "Fire", "Cardinal", "Mars", "The Ram",
            "Courage, initiative, honesty, energy, pioneering spirit.", "Impatience, temper, impulsiveness, starting without finishing.",
            "Direct and quick; says what it means.", "Feelings flare fast and pass quickly; needs action to process.",
            "Passionate, loyal and protective; needs excitement and respect.", "Leadership, entrepreneurship, emergency services, sport, launching projects.",
            "Patience and listening; courage under God's direction.", "Boldness that waits on the Lord.", "Isaiah 40:31"),
        SignInfo("Taurus", "♉", "20 Apr – 20 May", "Earth", "Fixed", "Venus", "The Bull",
            "Reliability, patience, practicality, loyalty, appreciation of beauty.", "Stubbornness, possessiveness, resistance to change, comfort-seeking.",
            "Calm and measured; speaks when sure.", "Steady emotions; security and routine bring peace.",
            "Devoted and sensual; values constancy and tangible care.", "Finance, agriculture, building, design, food, music, property.",
            "Flexibility and generosity; trusting God over possessions.", "Treasure in heaven.", "Matthew 6:19-21"),
        SignInfo("Gemini", "♊", "21 May – 20 Jun", "Air", "Mutable", "Mercury", "The Twins",
            "Curiosity, wit, adaptability, communication, quick learning.", "Restlessness, inconsistency, superficiality, nervous energy.",
            "Talkative, clever and witty; excellent networker.", "Processes feelings by talking them through; needs mental stimulation.",
            "Needs friendship, conversation and variety in a partner.", "Writing, media, teaching, sales, IT, journalism, translation.",
            "Depth and follow-through; guarding the tongue.", "Words seasoned with grace.", "Colossians 4:6"),
        SignInfo("Cancer", "♋", "21 Jun – 22 Jul", "Water", "Cardinal", "Moon", "The Crab",
            "Nurture, loyalty, intuition, protectiveness, devotion to family.", "Moodiness, over-sensitivity, clinging to the past, defensiveness.",
            "Gentle, caring and indirect when hurt.", "Deep feeling, strong memory, needs a safe home base.",
            "Devoted, protective and family-minded.", "Healthcare, nursing, hospitality, teaching, property, care roles.",
            "Releasing the past; trusting God as true refuge.", "God as shelter and home.", "Psalm 91:1-2"),
        SignInfo("Leo", "♌", "23 Jul – 22 Aug", "Fire", "Fixed", "Sun", "The Lion",
            "Warmth, generosity, creativity, confidence, leadership.", "Pride, need for attention, drama, stubbornness.",
            "Expressive, encouraging and theatrical.", "Big-hearted; wounded by being overlooked.",
            "Romantic, loyal and generous; needs admiration and appreciation.", "Leadership, performing arts, ministry, management, teaching.",
            "Humility; letting your light point to God.", "Let your light shine to glorify the Father.", "Matthew 5:16"),
        SignInfo("Virgo", "♍", "23 Aug – 22 Sep", "Earth", "Mutable", "Mercury", "The Maiden",
            "Diligence, analysis, service, precision, practicality.", "Perfectionism, worry, criticism, over-work.",
            "Precise and helpful; can sound critical.", "Shows care through service; anxiety eases with order.",
            "Faithful and attentive; shows love through practical help.", "Health, IT, data, editing, accounting, research, quality control.",
            "Grace toward self and others; casting cares on God.", "Do not be anxious; pray.", "Philippians 4:6-7"),
        SignInfo("Libra", "♎", "23 Sep – 22 Oct", "Air", "Cardinal", "Venus", "The Scales",
            "Diplomacy, fairness, charm, aesthetic sense, partnership.", "Indecision, people-pleasing, avoiding conflict.",
            "Gracious and diplomatic; weighs both sides.", "Seeks harmony; distressed by discord.",
            "Partnership-oriented, romantic and considerate.", "Law, mediation, design, HR, diplomacy, counselling.",
            "Decisiveness; standing for truth with love.", "Seek justice, love mercy.", "Micah 6:8"),
        SignInfo("Scorpio", "♏", "23 Oct – 21 Nov", "Water", "Fixed", "Mars / Pluto", "The Scorpion",
            "Depth, loyalty, determination, insight, resilience.", "Jealousy, secrecy, control, holding grudges.",
            "Probing and intense; reveals little until trust is earned.", "Feels deeply and privately; transformation through crisis.",
            "Intensely loyal; needs trust and emotional depth.", "Investigation, cybersecurity, psychology, medicine, research, finance.",
            "Forgiveness and letting go; renewal in Christ.", "A new creation.", "2 Corinthians 5:17"),
        SignInfo("Sagittarius", "♐", "22 Nov – 21 Dec", "Fire", "Mutable", "Jupiter", "The Archer",
            "Optimism, faith, adventure, honesty, love of learning.", "Restlessness, bluntness, over-promising, impatience with detail.",
            "Frank, enthusiastic and philosophical.", "Buoyant; needs freedom and meaning.",
            "Fun-loving and honest; needs a companion for the journey.", "Teaching, travel, ministry, publishing, law, international work.",
            "Commitment and tact; aiming at the true mark.", "Pressing toward the mark.", "Philippians 3:14"),
        SignInfo("Capricorn", "♑", "22 Dec – 19 Jan", "Earth", "Cardinal", "Saturn", "The Sea-Goat",
            "Discipline, ambition, responsibility, patience, practicality.", "Pessimism, rigidity, workaholism, coldness.",
            "Serious, structured and dependable.", "Reserved; shows love through responsibility.",
            "Committed and loyal; builds relationships for the long term.", "Management, government, engineering, finance, administration.",
            "Joy and rest; trusting God's timing.", "Whatever you do, work heartily as unto the Lord.", "Colossians 3:23"),
        SignInfo("Aquarius", "♒", "20 Jan – 18 Feb", "Air", "Fixed", "Saturn / Uranus", "The Water-Bearer",
            "Originality, humanitarianism, independence, innovation, friendship.", "Detachment, contrariness, aloofness, stubborn ideals.",
            "Inventive and frank; enjoys ideas.", "Processes feelings intellectually; needs freedom.",
            "Friendship-based love; needs space and shared ideals.", "Technology, science, social causes, innovation, networks.",
            "Warmth and closeness; serving one person as well as humanity.", "Living water for the thirsty.", "John 7:38"),
        SignInfo("Pisces", "♓", "19 Feb – 20 Mar", "Water", "Mutable", "Jupiter / Neptune", "The Fishes",
            "Compassion, imagination, spirituality, gentleness, artistry.", "Escapism, confusion, over-sacrifice, weak boundaries.",
            "Gentle, poetic and intuitive.", "Absorbs the feelings of others; needs quiet and prayer.",
            "Romantic, devoted and selfless.", "Arts, music, healthcare, ministry, counselling, charity.",
            "Boundaries and grounding; truth with compassion.", "Fishers of men.", "Matthew 4:19")
    )

    val planets = listOf(
        PlanetInfo("Sun", "☉", "identity · vitality · purpose", "The Sun symbolises your core identity, vitality and the way you shine.", "Where do I feel most alive and purposeful?"),
        PlanetInfo("Moon", "☽", "emotions · needs · comfort", "The Moon symbolises your emotional world, instinctive reactions and what makes you feel safe.", "What do I need to feel secure, and do I take it to God?"),
        PlanetInfo("Mercury", "☿", "mind · communication · learning", "Mercury symbolises thinking, speaking, learning style and analysis.", "How do I learn and speak best?"),
        PlanetInfo("Venus", "♀", "love · values · beauty", "Venus symbolises affection, attraction, values, beauty and social harmony.", "What do I value, and how do I show love?"),
        PlanetInfo("Mars", "♂", "drive · action · courage", "Mars symbolises energy, motivation, assertiveness and how you handle conflict.", "How do I act when I want something, or when I am angry?"),
        PlanetInfo("Jupiter", "♃", "growth · faith · opportunity", "Jupiter symbolises expansion, learning, generosity, beliefs and opportunity.", "Where am I invited to grow and be generous?"),
        PlanetInfo("Saturn", "♄", "structure · discipline · maturity", "Saturn symbolises responsibility, boundaries, discipline and long-term development.", "Where is patient discipline maturing me?"),
        PlanetInfo("Uranus", "♅", "change · innovation · freedom", "Uranus is slow-moving and generational; it symbolises innovation, sudden change and independence.", "Where am I called to fresh thinking?"),
        PlanetInfo("Neptune", "♆", "imagination · ideals · spirituality", "Neptune is generational; it symbolises imagination, ideals, compassion and spiritual longing — and the risk of illusion.", "What do I long for, and is it grounded in truth?"),
        PlanetInfo("Pluto", "♇", "transformation · power · renewal", "Pluto is the slowest and most generational; it symbolises deep transformation, endings and renewal.", "What must end so that new life can grow?"),
        PlanetInfo("North Node", "☊", "direction · growth edge", "The lunar North Node symbolises a direction of growth; the South Node, familiar habits.", "What unfamiliar growth is God inviting?")
    )

    val houses = listOf(
        "Identity, body, appearance, approach to life", "Finances, possessions, values, self-worth", "Communication, learning, siblings, local travel",
        "Home, family, roots, private life", "Creativity, romance, children, joy", "Work, routines, service, health habits",
        "Partnerships, marriage, contracts, open adversaries", "Shared resources, intimacy, transformation, inheritance", "Beliefs, higher learning, travel, faith",
        "Career, reputation, public life, calling", "Community, friends, aspirations, networks", "Inner life, rest, prayer, hidden things, retreat"
    )

    val aspects = mapOf(
        "Conjunction" to "0° — the two energies are blended and act as one, intensifying each other.",
        "Sextile" to "60° — an easy opportunity; the energies cooperate when you take initiative.",
        "Square" to "90° — friction that motivates growth; tension that builds strength through effort.",
        "Trine" to "120° — natural harmony and talent; gifts that flow easily (and can be taken for granted).",
        "Opposition" to "180° — a polarity seeking balance, often experienced through relationships."
    )

    val elementNote = mapOf(
        "Fire" to "inspiration, courage and enthusiasm", "Earth" to "practicality, patience and stability",
        "Air" to "ideas, communication and relationships", "Water" to "emotion, intuition and compassion"
    )

    /** A symbolic synthesis of planet themes expressed through a sign's style. */
    fun planetInSign(planet: String, sign: Int): String {
        val p = planets.firstOrNull { it.name == planet } ?: return ""
        val s = signs[sign]
        return "${p.description} In ${s.name} (${s.element}, ${s.modality}), these themes are traditionally expressed through ${elementNote[s.element]}. " +
                "Strengths here: ${s.strengths.lowercase()} Watch for: ${s.challenges.lowercase()}"
    }

    val starsAndScripture = """The Bible affirms that the heavens declare the glory of God (Psalm 19:1) and that the lights in the sky were made "for signs, and for seasons, and for days, and years" (Genesis 1:14). God "telleth the number of the stars; he calleth them all by their names" (Psalm 147:4), and the Magi followed a star to worship Jesus (Matthew 2:2).

At the same time, Scripture warns against seeking guidance from the stars or diviners instead of from God (Deuteronomy 18:10-12; Isaiah 47:13-14; Jeremiah 10:2). For that reason this app presents astrology and numerology only as traditional, symbolic reference for reflection. Every reading points back to Scripture, prayer and Jesus Christ — "the way, the truth, and the life" (John 14:6)."""
}

data class AnimalInfo(val name: String, val traits: String, val strengths: String, val challenges: String, val career: String)

object ChineseContent {
    val animals = listOf(
        AnimalInfo("Rat", "Quick-witted, resourceful, sociable and observant.", "Adaptability, thrift, charm, problem-solving.", "Anxiety, opportunism, over-caution with money.", "Business, research, writing, IT, finance."),
        AnimalInfo("Ox", "Diligent, dependable, patient and strong.", "Endurance, honesty, method, loyalty.", "Stubbornness, slowness to adapt.", "Engineering, agriculture, administration, medicine."),
        AnimalInfo("Tiger", "Brave, competitive, confident and charismatic.", "Leadership, courage, protectiveness.", "Rashness, restlessness, rebelliousness.", "Leadership, military, advocacy, entrepreneurship."),
        AnimalInfo("Rabbit", "Gentle, elegant, kind and diplomatic.", "Tact, artistry, compassion, prudence.", "Avoiding conflict, over-caution.", "Design, counselling, diplomacy, education."),
        AnimalInfo("Dragon", "Energetic, ambitious, visionary and magnetic.", "Vision, vitality, decisiveness.", "Pride, impatience, arrogance.", "Management, innovation, politics, arts."),
        AnimalInfo("Snake", "Wise, intuitive, private and elegant.", "Insight, strategy, calm.", "Suspicion, secrecy, possessiveness.", "Research, analysis, finance, philosophy."),
        AnimalInfo("Horse", "Lively, free-spirited, hard-working and warm.", "Energy, independence, sociability.", "Impatience, restlessness.", "Sales, travel, media, sport, journalism."),
        AnimalInfo("Goat", "Gentle, creative, compassionate and peaceful.", "Artistry, kindness, perseverance.", "Worry, indecision, dependence.", "Arts, care, design, gardening, healing."),
        AnimalInfo("Monkey", "Clever, inventive, playful and curious.", "Innovation, versatility, humour.", "Restlessness, mischief, inconsistency.", "Technology, trading, engineering, entertainment."),
        AnimalInfo("Rooster", "Observant, punctual, confident and honest.", "Precision, courage, organisation.", "Bluntness, perfectionism, vanity.", "Accounting, military, journalism, management."),
        AnimalInfo("Dog", "Loyal, honest, fair-minded and protective.", "Faithfulness, justice, reliability.", "Worry, defensiveness, pessimism.", "Law, social work, security, healthcare."),
        AnimalInfo("Pig", "Generous, sincere, good-natured and diligent.", "Kindness, tolerance, enjoyment of life.", "Naivety, over-indulgence.", "Hospitality, charity, medicine, entertainment.")
    )
    val elements = mapOf(
        "Wood" to "growth, flexibility, generosity and cooperation", "Fire" to "passion, dynamism, warmth and leadership",
        "Earth" to "stability, patience, practicality and care", "Metal" to "determination, discipline, integrity and focus",
        "Water" to "wisdom, adaptability, communication and depth"
    )
    const val note = "Chinese astrology (the twelve animals, five elements and yin-yang) is a cultural tradition presented here for interest and reflection. Your animal is calculated from the solar year that begins at Li Chun (about 4 February). Popular calendars sometimes use Chinese New Year instead; dates near the boundary can differ."
}
