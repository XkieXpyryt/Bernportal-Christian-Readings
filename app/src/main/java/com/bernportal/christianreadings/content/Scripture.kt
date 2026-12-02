package com.bernportal.christianreadings.content

data class Verse(val ref: String, val text: String, val theme: String)

data class Declaration(val title: String, val theme: String, val scriptureRefs: String, val text: String)

/** King James Version (public domain). */
object Scripture {
    val verses = listOf(
        Verse("John 14:6", "Jesus saith unto him, I am the way, the truth, and the life: no man cometh unto the Father, but by me.", "Foundation"),
        Verse("Proverbs 3:5-6", "Trust in the LORD with all thine heart; and lean not unto thine own understanding. In all thy ways acknowledge him, and he shall direct thy paths.", "Guidance"),
        Verse("Jeremiah 29:11", "For I know the thoughts that I think toward you, saith the LORD, thoughts of peace, and not of evil, to give you an expected end.", "Hope"),
        Verse("Psalm 23:1", "The LORD is my shepherd; I shall not want.", "Provision"),
        Verse("Philippians 4:19", "But my God shall supply all your need according to his riches in glory by Christ Jesus.", "Provision"),
        Verse("Philippians 4:6-7", "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God. And the peace of God, which passeth all understanding, shall keep your hearts and minds through Christ Jesus.", "Peace"),
        Verse("Philippians 4:13", "I can do all things through Christ which strengtheneth me.", "Strength"),
        Verse("Isaiah 40:31", "But they that wait upon the LORD shall renew their strength; they shall mount up with wings as eagles; they shall run, and not be weary; and they shall walk, and not faint.", "Strength"),
        Verse("Isaiah 41:10", "Fear thou not; for I am with thee: be not dismayed; for I am thy God: I will strengthen thee; yea, I will help thee; yea, I will uphold thee with the right hand of my righteousness.", "Courage"),
        Verse("Joshua 1:9", "Have not I commanded thee? Be strong and of a good courage; be not afraid, neither be thou dismayed: for the LORD thy God is with thee whithersoever thou goest.", "Courage"),
        Verse("Psalm 91:1-2", "He that dwelleth in the secret place of the most High shall abide under the shadow of the Almighty. I will say of the LORD, He is my refuge and my fortress: my God; in him will I trust.", "Protection"),
        Verse("Psalm 121:7-8", "The LORD shall preserve thee from all evil: he shall preserve thy soul. The LORD shall preserve thy going out and thy coming in from this time forth, and even for evermore.", "Protection"),
        Verse("Isaiah 54:17", "No weapon that is formed against thee shall prosper; and every tongue that shall rise against thee in judgment thou shalt condemn. This is the heritage of the servants of the LORD, and their righteousness is of me, saith the LORD.", "Protection"),
        Verse("Jeremiah 17:14", "Heal me, O LORD, and I shall be healed; save me, and I shall be saved: for thou art my praise.", "Healing"),
        Verse("Psalm 103:2-3", "Bless the LORD, O my soul, and forget not all his benefits: Who forgiveth all thine iniquities; who healeth all thy diseases.", "Healing"),
        Verse("Isaiah 53:5", "But he was wounded for our transgressions, he was bruised for our iniquities: the chastisement of our peace was upon him; and with his stripes we are healed.", "Healing"),
        Verse("Matthew 6:33", "But seek ye first the kingdom of God, and his righteousness; and all these things shall be added unto you.", "Priorities"),
        Verse("Matthew 7:7", "Ask, and it shall be given you; seek, and ye shall find; knock, and it shall be opened unto you.", "Prayer"),
        Verse("Mark 11:24", "Therefore I say unto you, What things soever ye desire, when ye pray, believe that ye receive them, and ye shall have them.", "Prayer"),
        Verse("James 5:16", "Confess your faults one to another, and pray one for another, that ye may be healed. The effectual fervent prayer of a righteous man availeth much.", "Prayer"),
        Verse("1 John 5:14", "And this is the confidence that we have in him, that, if we ask any thing according to his will, he heareth us.", "Prayer"),
        Verse("Romans 8:28", "And we know that all things work together for good to them that love God, to them who are the called according to his purpose.", "Hope"),
        Verse("Romans 12:2", "And be not conformed to this world: but be ye transformed by the renewing of your mind, that ye may prove what is that good, and acceptable, and perfect, will of God.", "Transformation"),
        Verse("2 Corinthians 5:17", "Therefore if any man be in Christ, he is a new creature: old things are passed away; behold, all things are become new.", "New beginnings"),
        Verse("Isaiah 43:19", "Behold, I will do a new thing; now it shall spring forth; shall ye not know it? I will even make a way in the wilderness, and rivers in the desert.", "New beginnings"),
        Verse("Lamentations 3:22-23", "It is of the LORD'S mercies that we are not consumed, because his compassions fail not. They are new every morning: great is thy faithfulness.", "New beginnings"),
        Verse("Deuteronomy 8:18", "But thou shalt remember the LORD thy God: for it is he that giveth thee power to get wealth, that he may establish his covenant which he sware unto thy fathers, as it is this day.", "Work & finance"),
        Verse("Proverbs 16:3", "Commit thy works unto the LORD, and thy thoughts shall be established.", "Work & finance"),
        Verse("Colossians 3:23", "And whatsoever ye do, do it heartily, as to the Lord, and not unto men.", "Work & finance"),
        Verse("Proverbs 22:29", "Seest thou a man diligent in his business? he shall stand before kings; he shall not stand before mean men.", "Work & finance"),
        Verse("Malachi 3:10", "Bring ye all the tithes into the storehouse, that there may be meat in mine house, and prove me now herewith, saith the LORD of hosts, if I will not open you the windows of heaven, and pour you out a blessing, that there shall not be room enough to receive it.", "Work & finance"),
        Verse("James 1:5", "If any of you lack wisdom, let him ask of God, that giveth to all men liberally, and upbraideth not; and it shall be given him.", "Wisdom"),
        Verse("Psalm 32:8", "I will instruct thee and teach thee in the way which thou shalt go: I will guide thee with mine eye.", "Guidance"),
        Verse("Psalm 119:105", "Thy word is a lamp unto my feet, and a light unto my path.", "Guidance"),
        Verse("1 Corinthians 13:4-5", "Charity suffereth long, and is kind; charity envieth not; charity vaunteth not itself, is not puffed up, Doth not behave itself unseemly, seeketh not her own, is not easily provoked, thinketh no evil;", "Love & family"),
        Verse("Ephesians 4:32", "And be ye kind one to another, tenderhearted, forgiving one another, even as God for Christ's sake hath forgiven you.", "Love & family"),
        Verse("Joshua 24:15", "But as for me and my house, we will serve the LORD.", "Love & family"),
        Verse("1 John 1:9", "If we confess our sins, he is faithful and just to forgive us our sins, and to cleanse us from all unrighteousness.", "Forgiveness"),
        Verse("Matthew 11:28", "Come unto me, all ye that labour and are heavy laden, and I will give you rest.", "Rest"),
        Verse("John 14:27", "Peace I leave with you, my peace I give unto you: not as the world giveth, give I unto you. Let not your heart be troubled, neither let it be afraid.", "Peace"),
        Verse("Isaiah 26:3", "Thou wilt keep him in perfect peace, whose mind is stayed on thee: because he trusteth in thee.", "Peace"),
        Verse("Psalm 46:10", "Be still, and know that I am God: I will be exalted among the heathen, I will be exalted in the earth.", "Rest"),
        Verse("Hebrews 11:1", "Now faith is the substance of things hoped for, the evidence of things not seen.", "Faith"),
        Verse("Mark 9:23", "Jesus said unto him, If thou canst believe, all things are possible to him that believeth.", "Faith"),
        Verse("Ecclesiastes 3:1", "To every thing there is a season, and a time to every purpose under the heaven:", "Seasons"),
        Verse("Galatians 6:9", "And let us not be weary in well doing: for in due season we shall reap, if we faint not.", "Seasons"),
        Verse("Habakkuk 2:3", "For the vision is yet for an appointed time, but at the end it shall speak, and not lie: though it tarry, wait for it; because it will surely come, it will not tarry.", "Seasons"),
        Verse("Psalm 19:1", "The heavens declare the glory of God; and the firmament sheweth his handywork.", "Creation"),
        Verse("Genesis 1:14", "And God said, Let there be lights in the firmament of the heaven to divide the day from the night; and let them be for signs, and for seasons, and for days, and years:", "Creation"),
        Verse("Psalm 147:4", "He telleth the number of the stars; he calleth them all by their names.", "Creation"),
        Verse("Psalm 90:12", "So teach us to number our days, that we may apply our hearts unto wisdom.", "Wisdom"),
        Verse("Numbers 6:24-26", "The LORD bless thee, and keep thee: The LORD make his face shine upon thee, and be gracious unto thee: The LORD lift up his countenance upon thee, and give thee peace.", "Blessing"),
        Verse("3 John 1:2", "Beloved, I wish above all things that thou mayest prosper and be in health, even as thy soul prospereth.", "Blessing"),
        Verse("Psalm 37:4-5", "Delight thyself also in the LORD; and he shall give thee the desires of thine heart. Commit thy way unto the LORD; trust also in him; and he shall bring it to pass.", "Blessing"),
        Verse("Ephesians 3:20", "Now unto him that is able to do exceeding abundantly above all that we ask or think, according to the power that worketh in us,", "Faith"),
        Verse("Psalm 118:24", "This is the day which the LORD hath made; we will rejoice and be glad in it.", "Joy"),
        Verse("Nehemiah 8:10", "for the joy of the LORD is your strength.", "Joy"),
        Verse("2 Timothy 1:7", "For God hath not given us the spirit of fear; but of power, and of love, and of a sound mind.", "Courage"),
        Verse("Romans 15:13", "Now the God of hope fill you with all joy and peace in believing, that ye may abound in hope, through the power of the Holy Ghost.", "Hope"),
        Verse("Psalm 27:1", "The LORD is my light and my salvation; whom shall I fear? the LORD is the strength of my life; of whom shall I be afraid?", "Courage")
    )

    val themes get() = verses.map { it.theme }.distinct()

    val declarations = listOf(
        Declaration("Morning Declaration", "New beginnings", "Psalm 118:24; Lamentations 3:22-23; Proverbs 3:5-6",
            "This is the day which the LORD hath made; I will rejoice and be glad in it. His mercies are new this morning and great is His faithfulness. I trust in the Lord with all my heart and I do not lean on my own understanding. In all my ways I acknowledge Him, and He directs my paths. In Jesus' name, Amen."),
        Declaration("Provision & Work", "Work & finance", "Philippians 4:19; Deuteronomy 8:18; Colossians 3:23; Proverbs 16:3",
            "Father, You are my provider. I commit my work to You and ask that my plans be established. I will work heartily as unto You, not unto men. You give power to get wealth so that Your covenant is established; help me to steward every resource with integrity and generosity. Supply all my needs according to Your riches in glory by Christ Jesus. Amen."),
        Declaration("Protection", "Protection", "Psalm 91:1-2; Isaiah 54:17; Psalm 121:7-8",
            "I dwell in the secret place of the Most High and abide under the shadow of the Almighty. The Lord is my refuge and my fortress; in Him I trust. No weapon formed against me shall prosper. The Lord preserves my going out and my coming in, from this time forth and for evermore. Amen."),
        Declaration("Healing & Wholeness", "Healing", "Jeremiah 17:14; Psalm 103:2-3; 3 John 1:2",
            "Heal me, O Lord, and I shall be healed; save me and I shall be saved, for You are my praise. I bless You, Lord, and I do not forget Your benefits. Lord, I ask for health in body, mind and soul. Give wisdom to those who care for me and peace while I wait on You. Amen. (Prayer accompanies — and never replaces — proper medical care.)"),
        Declaration("Peace of Mind", "Peace", "Philippians 4:6-7; Isaiah 26:3; John 14:27",
            "Lord, I bring my cares to You in prayer with thanksgiving. Guard my heart and mind with Your peace which passes all understanding. Keep my mind stayed on You. I receive the peace Jesus gives — not as the world gives. My heart will not be troubled or afraid. Amen."),
        Declaration("Wisdom & Direction", "Wisdom", "James 1:5; Psalm 32:8; Psalm 119:105",
            "Father, I lack wisdom and I ask You, who give generously. Instruct me and teach me in the way I should go. Your Word is a lamp to my feet and a light to my path. Close the doors that are not of You and open the doors You have prepared. Amen."),
        Declaration("Family & Relationships", "Love & family", "Joshua 24:15; Ephesians 4:32; 1 Corinthians 13:4-5",
            "As for me and my house, we will serve the Lord. Help me to be kind, tender-hearted and forgiving, as You have forgiven me in Christ. Let love that is patient and kind fill my home and my relationships. Amen."),
        Declaration("Courage for a New Season", "Courage", "Joshua 1:9; Isaiah 41:10; 2 Timothy 1:7; Isaiah 43:19",
            "I will be strong and of good courage, for the Lord my God is with me wherever I go. God has not given me a spirit of fear, but of power, of love and of a sound mind. Lord, You are doing a new thing; make a way in my wilderness and rivers in my desert. Amen."),
        Declaration("Evening Rest", "Rest", "Matthew 11:28; Psalm 4:8; Numbers 6:24-26",
            "Lord Jesus, I come to You weary and You give me rest. I lay down in peace and sleep, for You alone make me dwell in safety. The Lord bless me and keep me; make His face shine upon me and give me peace. Amen.")
    )

    /** Picks a stable verse for a key (e.g. a date or number) so the daily verse is consistent. */
    fun pick(seed: Int, theme: String? = null): Verse {
        val pool = if (theme == null) verses else verses.filter { it.theme == theme }.ifEmpty { verses }
        return pool[((seed % pool.size) + pool.size) % pool.size]
    }

    fun byRef(ref: String): Verse? = verses.firstOrNull { it.ref == ref }

    /** Themed Scripture for each personal-month / personal-year number. */
    val themeForNumber = mapOf(
        1 to "New beginnings", 2 to "Love & family", 3 to "Joy", 4 to "Work & finance", 5 to "Courage",
        6 to "Love & family", 7 to "Wisdom", 8 to "Work & finance", 9 to "Forgiveness", 11 to "Faith", 22 to "Seasons", 33 to "Love & family"
    )

    val honestNote = "Scripture is offered for meditation, prayer and faith. These declarations express trust in God; they are not formulas that force outcomes. God answers prayer according to His will and wisdom (1 John 5:14)."
}
