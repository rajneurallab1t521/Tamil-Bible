package com.tamilbible.domain.voice

data class BookAliasEntry(
    val bookId: Int,
    val osisId: String,
    val nameTa: String,
    val nameEn: String,
    val aliases: List<String>,
)

/**
 * Centralized, extensible Tamil & English book alias dictionary for all 66 canonical books.
 * Ordered/matched longest-alias-first so numbered books (e.g. "1 யோவான்", "2 john")
 * always take precedence over unnumbered books ("யோவான்", "john").
 */
object BookAliasDictionary {
    val entries: List<BookAliasEntry> = listOf(
        BookAliasEntry(1, "GEN", "ஆதியாகமம்", "Genesis", listOf("ஆதியாகமம்", "ஆதி", "genesis", "gen")),
        BookAliasEntry(2, "EXO", "யாத்திராகமம்", "Exodus", listOf("யாத்திராகமம்", "யாத்", "exodus", "exo", "ex")),
        BookAliasEntry(3, "LEV", "லேவியராகமம்", "Leviticus", listOf("லேவியராகமம்", "லேவி", "leviticus", "lev")),
        BookAliasEntry(4, "NUM", "எண்ணாகமம்", "Numbers", listOf("எண்ணாகமம்", "எண்", "numbers", "num")),
        BookAliasEntry(5, "DEU", "உபாகமம்", "Deuteronomy", listOf("உபாகமம்", "உபா", "deuteronomy", "deut", "deu")),
        BookAliasEntry(6, "JOS", "யோசுவா", "Joshua", listOf("யோசுவா", "joshua", "josh", "jos")),
        BookAliasEntry(7, "JDG", "நியாயாதிபதிகள்", "Judges", listOf("நியாயாதிபதிகள்", "நியா", "judges", "jdg")),
        BookAliasEntry(8, "RUT", "ரூத்", "Ruth", listOf("ரூத்", "ruth", "rut")),
        BookAliasEntry(9, "1SA", "1 சாமுவேல்", "1 Samuel", listOf("1 சாமுவேல்", "முதலாம் சாமுவேல்", "ஒன்று சாமுவேல்", "1 samuel", "first samuel", "1 sam")),
        BookAliasEntry(10, "2SA", "2 சாமுவேல்", "2 Samuel", listOf("2 சாமுவேல்", "இரண்டாம் சாமுவேல்", "இரண்டு சாமுவேல்", "2 samuel", "second samuel", "2 sam")),
        BookAliasEntry(11, "1KI", "1 இராஜாக்கள்", "1 Kings", listOf("1 இராஜாக்கள்", "முதலாம் இராஜாக்கள்", "1 kings", "first kings", "1 kgs")),
        BookAliasEntry(12, "2KI", "2 இராஜாக்கள்", "2 Kings", listOf("2 இராஜாக்கள்", "இரண்டாம் இராஜாக்கள்", "2 kings", "second kings", "2 kgs")),
        BookAliasEntry(13, "1CH", "1 நாளாகமம்", "1 Chronicles", listOf("1 நாளாகமம்", "முதலாம் நாளாகமம்", "1 chronicles", "first chronicles", "1 chr")),
        BookAliasEntry(14, "2CH", "2 நாளாகமம்", "2 Chronicles", listOf("2 நாளாகமம்", "இரண்டாம் நாளாகமம்", "2 chronicles", "second chronicles", "2 chr")),
        BookAliasEntry(15, "EZR", "எஸ்றா", "Ezra", listOf("எஸ்றா", "ezra", "ezr")),
        BookAliasEntry(16, "NEH", "நெகேமியா", "Nehemiah", listOf("நெகேமியா", "nehemiah", "neh")),
        BookAliasEntry(17, "EST", "எஸ்தர்", "Esther", listOf("எஸ்தர்", "esther", "est")),
        BookAliasEntry(18, "JOB", "யோபு", "Job", listOf("யோபு", "job")),
        BookAliasEntry(19, "PSA", "சங்கீதம்", "Psalms", listOf("சங்கீதம்", "சங்கீதங்கள்", "சங்", "psalms", "psalm", "psa", "ps")),
        BookAliasEntry(20, "PRO", "நீதிமொழிகள்", "Proverbs", listOf("நீதிமொழிகள்", "நீதி", "proverbs", "prov", "pro")),
        BookAliasEntry(21, "ECC", "பிரசங்கி", "Ecclesiastes", listOf("பிரசங்கி", "ecclesiastes", "eccl", "ecc")),
        BookAliasEntry(22, "SNG", "உன்னதப்பாட்டு", "Song of Solomon", listOf("உன்னதப்பாட்டு", "song of solomon", "song of songs", "sng")),
        BookAliasEntry(23, "ISA", "ஏசாயா", "Isaiah", listOf("ஏசாயா", "ஏசா", "isaiah", "isa")),
        BookAliasEntry(24, "JER", "எரேமியா", "Jeremiah", listOf("எரேமியா", "எரே", "jeremiah", "jer")),
        BookAliasEntry(25, "LAM", "புலம்பல்", "Lamentations", listOf("புலம்பல்", "lamentations", "lam")),
        BookAliasEntry(26, "EZK", "எசேக்கியேல்", "Ezekiel", listOf("எசேக்கியேல்", "எசே", "ezekiel", "ezek", "ezk")),
        BookAliasEntry(27, "DAN", "தானியேல்", "Daniel", listOf("தானியேல்", "தானி", "daniel", "dan")),
        BookAliasEntry(28, "HOS", "ஓசியா", "Hosea", listOf("ஓசியா", "hosea", "hos")),
        BookAliasEntry(29, "JOL", "யோவேல்", "Joel", listOf("யோவேல்", "joel", "jol")),
        BookAliasEntry(30, "AMO", "ஆமோஸ்", "Amos", listOf("ஆமோஸ்", "amos", "amo")),
        BookAliasEntry(31, "OBA", "ஒபதியா", "Obadiah", listOf("ஒபதியா", "obadiah", "oba")),
        BookAliasEntry(32, "JON", "யோனா", "Jonah", listOf("யோனா", "jonah", "jon")),
        BookAliasEntry(33, "MIC", "மீகா", "Micah", listOf("மீகா", "micah", "mic")),
        BookAliasEntry(34, "NAM", "நாகூம்", "Nahum", listOf("நாகூம்", "nahum", "nam")),
        BookAliasEntry(35, "HAB", "ஆபகூக்", "Habakkuk", listOf("ஆபகூக்", "habakkuk", "hab")),
        BookAliasEntry(36, "ZEP", "செப்பனியா", "Zephaniah", listOf("செப்பனியா", "zephaniah", "zep")),
        BookAliasEntry(37, "HAG", "ஆகாய்", "Haggai", listOf("ஆகாய்", "haggai", "hag")),
        BookAliasEntry(38, "ZEC", "சகரியா", "Zechariah", listOf("சகரியா", "zechariah", "zec")),
        BookAliasEntry(39, "MAL", "மல்கியா", "Malachi", listOf("மல்கியா", "malachi", "mal")),
        BookAliasEntry(40, "MAT", "மத்தேயு", "Matthew", listOf("மத்தேயு", "மத்", "matthew", "matt", "mat")),
        BookAliasEntry(41, "MRK", "மாற்கு", "Mark", listOf("மாற்கு", "mark", "mrk", "mk")),
        BookAliasEntry(42, "LUK", "லூக்கா", "Luke", listOf("லூக்கா", "லூக்", "luke", "luk", "lk")),
        BookAliasEntry(43, "JHN", "யோவான்", "John", listOf("யோவான்", "யோவா", "john", "jhn", "jn")),
        BookAliasEntry(44, "ACT", "அப்போஸ்தலர்", "Acts", listOf("அப்போஸ்தலர்", "அப்போஸ்தலருடைய நடபடிகள்", "அப்", "acts", "act")),
        BookAliasEntry(45, "ROM", "ரோமர்", "Romans", listOf("ரோமர்", "ரோம", "romans", "rom")),
        BookAliasEntry(46, "1CO", "1 கொரிந்தியர்", "1 Corinthians", listOf("1 கொரிந்தியர்", "முதலாம் கொரிந்தியர்", "ஒன்று கொரிந்தியர்", "1 corinthians", "first corinthians", "1 cor")),
        BookAliasEntry(47, "2CO", "2 கொரிந்தியர்", "2 Corinthians", listOf("2 கொரிந்தியர்", "இரண்டாம் கொரிந்தியர்", "இரண்டு கொரிந்தியர்", "2 corinthians", "second corinthians", "2 cor")),
        BookAliasEntry(48, "GAL", "கலாத்தியர்", "Galatians", listOf("கலாத்தியர்", "கலா", "galatians", "gal")),
        BookAliasEntry(49, "EPH", "எபேசியர்", "Ephesians", listOf("எபேசியர்", "எபே", "ephesians", "eph")),
        BookAliasEntry(50, "PHP", "பிலிப்பியர்", "Philippians", listOf("பிலிப்பியர்", "பிலி", "philippians", "phil", "php")),
        BookAliasEntry(51, "COL", "கொலோசெயர்", "Colossians", listOf("கொலோசெயர்", "கொலோ", "colossians", "col")),
        BookAliasEntry(52, "1TH", "1 தெசலோனிக்கேயர்", "1 Thessalonians", listOf("1 தெசலோனிக்கேயர்", "முதலாம் தெசலோனிக்கேயர்", "1 thessalonians", "first thessalonians", "1 thess")),
        BookAliasEntry(53, "2TH", "2 தெசலோனிக்கேயர்", "2 Thessalonians", listOf("2 தெசலோனிக்கேயர்", "இரண்டாம் தெசலோனிக்கேயர்", "2 thessalonians", "second thessalonians", "2 thess")),
        BookAliasEntry(54, "1TI", "1 தீமோத்தேயு", "1 Timothy", listOf("1 தீமோத்தேயு", "முதலாம் தீமோத்தேயு", "1 timothy", "first timothy", "1 tim")),
        BookAliasEntry(55, "2TI", "2 தீமோத்தேயு", "2 Timothy", listOf("2 தீமோத்தேயு", "இரண்டாம் தீமோத்தேயு", "2 timothy", "second timothy", "2 tim")),
        BookAliasEntry(56, "TIT", "தீத்து", "Titus", listOf("தீத்து", "titus", "tit")),
        BookAliasEntry(57, "PHM", "பிலேமோன்", "Philemon", listOf("பிலேமோன்", "philemon", "phm")),
        BookAliasEntry(58, "HEB", "எபிரெயர்", "Hebrews", listOf("எபிரெயர்", "எபி", "hebrews", "heb")),
        BookAliasEntry(59, "JAS", "யாக்கோபு", "James", listOf("யாக்கோபு", "யாக்", "james", "jas")),
        BookAliasEntry(60, "1PE", "1 பேதுரு", "1 Peter", listOf("1 பேதுரு", "முதலாம் பேதுரு", "ஒன்று பேதுரு", "1 peter", "first peter", "1 pet", "1 pe")),
        BookAliasEntry(61, "2PE", "2 பேதுரு", "2 Peter", listOf("2 பேதுரு", "இரண்டாம் பேதுரு", "இரண்டு பேதுரு", "2 peter", "second peter", "2 pet", "2 pe")),
        BookAliasEntry(62, "1JN", "1 யோவான்", "1 John", listOf("1 யோவான்", "முதலாம் யோவான்", "ஒன்று யோவான்", "1 john", "first john", "1 jn")),
        BookAliasEntry(63, "2JN", "2 யோவான்", "2 John", listOf("2 யோவான்", "இரண்டாம் யோவான்", "இரண்டு யோவான்", "2 john", "second john", "2 jn")),
        BookAliasEntry(64, "3JN", "3 யோவான்", "3 John", listOf("3 யோவான்", "மூன்றாம் யோவான்", "மூன்று யோவான்", "3 john", "third john", "3 jn")),
        BookAliasEntry(65, "JUD", "யூதா", "Jude", listOf("யூதா", "jude", "jud")),
        BookAliasEntry(66, "REV", "வெளிப்படுத்தின விசேஷம்", "Revelation", listOf("வெளிப்படுத்தின விசேஷம்", "வெளிப்படுத்தல்", "வெளி", "revelation", "rev")),
    )

    // Pre-sorted longest alias first so "1 யோவான்" matches before "யோவான்"
    val sortedAliases: List<Pair<String, BookAliasEntry>> by lazy {
        entries.flatMap { entry ->
            entry.aliases.map { alias -> alias.lowercase() to entry }
        }.sortedByDescending { it.first.length }
    }
}
