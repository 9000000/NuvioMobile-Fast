package com.nuvio.app.features.player.tts

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EnglishToVietnameseTransliteratorTest {

    private lateinit var parsedDict: TtsPhoneticDictionary.ParsedDictionary
    private lateinit var transliterator: EnglishToVietnameseTransliterator

    @BeforeTest
    fun setUp() {
        val sampleTsv = """
            # word	phonetic	case_rule
            washington	Oa sinh tơn
            robinson	Rô bin xơn
            superman	Xu pơ men
            batman	Bát men
            stark	Xờ tác
            strange	Xờ tơ ren
            downey	Đao ni
            tony stark	Tô ni Xờ tác
            doctor strange	Đốc tơ Xờ tơ ren
            john wick	Giôn Uých
            harry potter	Ha ri Pót tơ
            new york	Niu Oóc
            king's landing	Kinh xờ len đinh
            spider-man	Xờ pai đơ Men
            obi-wan	Ô bi Oan
            obi-wan kenobi	Ô bi Oan Kê nô bi
            fast & furious	Phát en Phiu ri ớt
            wi-fi	oai phai
            middle-earth	Mi đờ ớt
            feyd-rautha	Phây Rô tha
            k.o	cây ô	upper
            mr.	Mít xờ tơ	title
            mrs.	Mít xít	title
            dr.	Đốc tơ	title
            jr.	Giu ni ơ	title
            vs.	vơ xớt
            a.m.	ây em
            who	vê kép hát ô	upper
            us	iu ét	upper
            uk	iu cây	upper
            usa	iu ét ây	upper
            doctor who	Đốc tơ Hu
            don	Đôn	title
            mia	Mi a	title
            thanos	Tha nốt
            hello	hê lô
            thank you	thanh kiu
            you're welcome	du a oen căm
            brian	Bờ rai ân
            o'conner	Ô Co nơ
            ok	ô kê
            luke skywalker	Lúc Xờ cai oóc cơ
            darth vader	Đát Vây đơ
            gordon	Go đơn
            gotham city	Gô tham xi ti
            london	Luân Đôn
            wade wilson	Uết Uyn xơn
            christine	Cờ rít tin
            pistol	pít tôn
            crystal	cờ rít tồ
            bus	buýt
            fan	phan
            nuvio tv	Nu vi ô ti vi
            fbi	ép bi ai	upper
            cia	xi ai ây	upper
            usd	u ét đi	upper
            baines	Bên
            marcus	Mác cớt
            deadpool	Đét pun
            wolverine	Uôn vơ rin
            megatron	Mê ga tron
            grogu	Gờ rô gu
            john	Giôn
            covid	Cô vít
            file	phai
            game	ghêm
            zombie	dôm bi
            vampire	vam pai ơ
            video	vi đê ô
            hacker	hách cơ
            city	xi ti
            boss	Bót
            avengers	Ơ ven giơ
            louis	Lu i
            henry	Hen ri
            x-men	Ích Men
            t-rex	Ti Rếch
            sci-fi	Xai phai
            dolby vision	Đôn bi Vi dần
            dts-hd	đi ti ét hát đê	upper
            pokémon	Pô kê môn
            zürich	Duy rích
            müller	Muy lơ
            françois	Phờ răng xoa
        """.trimIndent()
        parsedDict = TtsPhoneticDictionary.parseFromText(sampleTsv)
        transliterator = EnglishToVietnameseTransliterator(parsedDict)
    }

    @Test
    fun transliteratesRomanNumeralsNaturallyWithoutLetterByLetterSpellout() {
        assertEquals(
            "Thế chiến hai và Thế chiến một.",
            transliterator.transliterate("Thế chiến II và Thế chiến I."),
        )
        assertEquals(
            "Phần ba, Chương bốn, Tập bảy, Chương chín, Tập mười một, Thế kỷ hai mươi, Thế kỷ hai mươi mốt.",
            transliterator.transliterate("Phần III, Chương IV, Tập VII, Chương IX, Tập XI, Thế kỷ XX, Thế kỷ XXI."),
        )
        assertEquals(
            "Vua Hen ri tám và Lu i mười bốn.",
            transliterator.transliterate("Vua Henry VIII và Louis XIV."),
        )
        // Must preserve Vietnamese "VI" in ALL-CAPS lines without ordinal context
        assertEquals("PHẠM VI HOẠT ĐỘNG", transliterator.transliterate("PHẠM VI HOẠT ĐỘNG"))
    }

    @Test
    fun transliteratesDottedInitialismsAndHonorifics() {
        val authors = transliterator.transliterate("Tác giả J.K. Rowling và J.R.R. Tolkien đến từ U.K. và U.S.A.")
        assertTrue(authors.contains("giây cây"), "Got: $authors")
        assertTrue(authors.contains("giây a rờ a rờ"), "Got: $authors")
        assertTrue(authors.contains("iu cây"), "Got: $authors")
        assertTrue(authors.endsWith("iu ét ây."), "Got: $authors")

        assertEquals(
            "Đặc vụ ép bi ai ở Oa sinh tơn đi xi!",
            transliterator.transliterate("Đặc vụ F.B.I. ở Washington D.C.!"),
        )

        val honorifics = transliterator.transliterate("Mr. Stark, Mrs. Robinson, Dr. Strange và Downey Jr.")
        assertEquals(
            "Mít xờ tơ Xờ tác, Mít xít Rô bin xơn, Đốc tơ Xờ tơ ren và Đao ni Giu ni ơ.",
            honorifics,
        )

        assertEquals("Bát men vơ xớt Xu pơ men", transliterator.transliterate("Batman vs. Superman"))
        assertEquals("Lúc 9:30 ây em nhé.", transliterator.transliterate("Lúc 9:30 a.m. nhé."))
    }

    @Test
    fun transliteratesEnglishPluralsViaSingularDictionaryFallback() {
        val zombies = transliterator.transliterate("Đội Avengers chiến đấu với bọn Zombies và Vampires.")
        assertEquals("Đội Ơ ven giơ chiến đấu với bọn dôm bi và vam pai ơ.", zombies)

        val tech = transliterator.transliterate("Các Hackers đánh cắp Files, Games và Videos ở các Cities.")
        assertEquals("Các hách cơ đánh cắp phai, ghêm và vi đê ô ở các xi ti.", tech)

        assertEquals("Các Bót lớn.", transliterator.transliterate("Các Bosses lớn."))
    }

    @Test
    fun handlesEuropeanDiacriticsAndProtectsUnknownNonAsciiWords() {
        assertEquals(
            "Duy rích, Muy lơ, Phờ răng xoa và Pô kê môn.",
            transliterator.transliterate("Zürich, Müller, François và Pokémon."),
        )
        // Unknown non-ASCII European words must stay intact rather than losing non-ASCII letters in G2P
        assertEquals("Björk và Sören", transliterator.transliterate("Björk và Sören"))
    }

    @Test
    fun protectsEnglishContractionsAndAppliesMagicEAndMidWordX() {
        val contractions = transliterator.transliterate("she's gone, who's there, it's ok")
        assertTrue(contractions.contains("she's"), "Must not turn she's into 'se': $contractions")
        assertTrue(contractions.contains("who's"), "Must not turn who's into 'uô': $contractions")
        assertTrue(contractions.contains("ô kê"), "Got: $contractions")

        // Magic-E & mid-word 'x' = /ks/ + -inh/-ích palatalization
        assertEquals("Phai", transliterator.transliterate("Fine"))
        assertEquals("Bờ lếch", transliterator.transliterate("Blake"))
        assertTrue(transliterator.transliterate("Galaxy").contains("lác xi"))
        assertEquals("Rích", transliterator.transliterate("Rick"))
        assertTrue(transliterator.transliterate("Rowling").endsWith("linh"))
    }

    @Test
    fun transliteratesMediaTechAndHyphenatedTerms() {
        assertEquals(
            "Ích Men, Ti Rếch và Xai phai với Đôn bi Vi dần đi ti ét hát đê.",
            transliterator.transliterate("X-Men, T-Rex và Sci-Fi với Dolby Vision DTS-HD."),
        )
    }

    @Test
    fun transliteratesMultiWordCharacterAndPlaceNames() {
        val input = "Tôi đã gặp Tony Stark ở New York."
        val output = transliterator.transliterate(input)
        assertTrue(output.contains("Tô ni Xờ tác"), "Got: $output")
        assertTrue(output.contains("Niu Oóc"), "Got: $output")
        assertFalse(output.contains("Tony Stark"))
        assertFalse(output.contains("New York"))
    }

    @Test
    fun transliteratesHyphenatedAndDottedDictionaryEntries() {
        assertEquals("Xờ pai đơ Men đang cứu thành phố.", transliterator.transliterate("Spider-Man đang cứu thành phố."))
        assertEquals("Kết nối oai phai ở Mi đờ ớt.", transliterator.transliterate("Kết nối Wi-Fi ở Middle-Earth."))
        assertEquals("Ô bi Oan đã hạ gục đối thủ bằng cây ô!", transliterator.transliterate("Obi-Wan đã hạ gục đối thủ bằng K.O!"))
        assertEquals("Phây Rô tha xuất hiện.", transliterator.transliterate("Feyd-Rautha xuất hiện."))
        assertEquals("Ô bi Oan Kê nô bi", transliterator.transliterate("Obi-Wan Kenobi"))
    }

    @Test
    fun handlesCurlyApostrophesSingleQuotesAndUppercasePossessive() {
        val curly = transliterator.transliterate("John’s xe hơi đang ở King’s Landing.")
        assertTrue(curly.contains("Giôn xe hơi"), "Got: $curly")
        assertTrue(curly.contains("Kinh xờ len đinh"), "Got: $curly")
        assertFalse(curly.contains("’s"))

        val contraction = transliterator.transliterate("You’re welcome, Brian O’Conner!")
        assertTrue(contraction.contains("du a oen căm"), "Got: $contraction")
        assertTrue(contraction.contains("Bờ rai ân Ô Co nơ"), "Got: $contraction")

        val upperPossessive = transliterator.transliterate("JOHN'S CAR ĐANG CHẠY.")
        assertTrue(upperPossessive.startsWith("Giôn"), "Got: $upperPossessive")
        assertFalse(upperPossessive.contains("JOHN'S"))

        val phrasePossessive = transliterator.transliterate("Tony Stark's xe hơi và Spider-Man’s bộ giáp.")
        assertTrue(phrasePossessive.contains("Tô ni Xờ tác xe hơi"), "Got: $phrasePossessive")
        assertTrue(phrasePossessive.contains("Xờ pai đơ Men bộ giáp"), "Got: $phrasePossessive")

        val singleQuoted = transliterator.transliterate("Họ gọi anh ta là 'Tony Stark' hoặc 'Thanos'.")
        assertEquals("Họ gọi anh ta là 'Tô ni Xờ tác' hoặc 'Tha nốt'.", singleQuoted)
    }

    @Test
    fun protectsAllCapsVietnameseSubtitlesWhileKeepingRealAcronyms() {
        assertEquals("XIN CHÀO CÁC BẠN!", transliterator.transliterate("XIN CHÀO CÁC BẠN!"))
        assertEquals("PHIM HÀNH ĐỘNG MỸ", transliterator.transliterate("PHIM HÀNH ĐỘNG MỸ"))
        assertEquals("ANH TRAI TÔI LÀ BÁC SĨ", transliterator.transliterate("ANH TRAI TÔI LÀ BÁC SĨ"))
        assertEquals("ĐỪNG CHEN LẤN!", transliterator.transliterate("ĐỪNG CHEN LẤN!"))

        val mixedAcronym = transliterator.transliterate("ĐẶC VỤ FBI VÀ CIA ĐANG ĐIỀU TRA.")
        assertEquals("ĐẶC VỤ ép bi ai VÀ xi ai ây ĐANG ĐIỀU TRA.", mixedAcronym)

        val consonantOnly = transliterator.transliterate("BỆNH VIỆN KGB")
        assertEquals("BỆNH VIỆN cây giê bi", consonantOnly)

        val covid = transliterator.transliterate("Dịch COVID-19")
        assertEquals("Dịch Cô vít-19", covid)

        val morgan = transliterator.transliterate("Đội trưởng MORGAN và CARL.")
        assertFalse(morgan.contains("em ô"), "Must not spell MORGAN letter-by-letter: $morgan")
        assertFalse(morgan.contains("xi ây"), "Must not spell CARL letter-by-letter: $morgan")
    }

    @Test
    fun respectsCaseSensitiveDictionaryFlags() {
        assertEquals("Đốc tơ Hu đang đến!", transliterator.transliterate("Doctor Who đang đến!"))
        assertEquals("Tổ chức vê kép hát ô thông báo.", transliterator.transliterate("Tổ chức WHO thông báo."))
        assertFalse(transliterator.transliterate("Who is there?").contains("vê kép hát ô"))

        assertEquals("Đại sứ quán iu ét.", transliterator.transliterate("Đại sứ quán US."))
        assertFalse(transliterator.transliterate("Help us!").contains("iu ét"))

        assertEquals("Ông Đôn đến thăm.", transliterator.transliterate("Ông Don đến thăm."))
        assertEquals("don dẹp nhà cửa", transliterator.transliterate("don dẹp nhà cửa"))
        assertEquals("Mi a rất vui.", transliterator.transliterate("Mia rất vui."))
        assertEquals("uống nước mia", transliterator.transliterate("uống nước mia"))
    }

    @Test
    fun protectsVietnameseOoLoanwordsAndUrlsAndEmailsMidSentence() {
        assertEquals("Con mèo đang nằm trên boong tàu.", transliterator.transliterate("Con mèo đang nằm trên boong tàu."))
        assertEquals("Bà ấy mua cái xoong mới.", transliterator.transliterate("Bà ấy mua cái xoong mới."))

        val urlSentence = "Truy cập https://example.com/Spider-Man để xem phim."
        assertEquals(urlSentence, transliterator.transliterate(urlSentence))

        val emailAndWww = "Liên hệ admin@gmail.com hoặc vào www.nuvio.tv nhé."
        assertEquals(emailAndWww, transliterator.transliterate(emailAndWww))
    }

    @Test
    fun transliteratesCuratedNamesAndCommonWordsNaturally() {
        assertEquals("Đốc tơ Xờ tơ ren và Giôn Uých đang tới.", transliterator.transliterate("Doctor Strange và John Wick đang tới."))
        assertEquals("Tha nốt đã tiêu diệt tất cả.", transliterator.transliterate("Thanos đã tiêu diệt tất cả."))
        assertTrue(transliterator.transliterate("Hello, tôi xin lỗi. Thank you rất nhiều.").contains("thanh kiu"))
        assertEquals("Lúc Xờ cai oóc cơ chiến đấu với Đát Vây đơ.", transliterator.transliterate("Luke Skywalker chiến đấu với Darth Vader."))
        assertEquals("Ủy viên Go đơn ở Gô tham xi ti.", transliterator.transliterate("Ủy viên Gordon ở Gotham City."))
        assertEquals("Mác cớt và Bên đến Luân Đôn.", transliterator.transliterate("Marcus và Baines đến London."))
        assertEquals("Đét pun tên thật là Uết Uyn xơn.", transliterator.transliterate("Deadpool tên thật là Wade Wilson."))
        assertEquals("Cờ rít tin cầm khẩu pít tôn bằng cờ rít tồ.", transliterator.transliterate("Christine cầm khẩu pistol bằng crystal."))
        assertEquals("Bắt xe buýt đi gặp phan cứng.", transliterator.transliterate("Bắt xe bus đi gặp fan cứng."))
        assertEquals("Chào mừng bạn đến với Nu vi ô ti vi.", transliterator.transliterate("Chào mừng bạn đến với Nuvio TV."))
    }

    @Test
    fun spellsOutAcronymsAndCurrencies() {
        val input = "Đặc vụ FBI và CIA đang điều tra."
        val output = transliterator.transliterate(input)
        assertTrue(output.contains("ép bi ai"))
        assertTrue(output.contains("xi ai ây"))

        assertEquals("u ét đi", transliterator.transliterate("USD"))
        assertEquals("em ai ti", transliterator.transliterate("MIT"))
    }

    @Test
    fun handlesPossessiveCase() {
        val input = "Đây là John's xe hơi."
        val output = transliterator.transliterate(input)
        assertEquals("Đây là Giôn xe hơi.", output)
    }

    @Test
    fun leavesVietnameseWithoutDiacriticsUntouched() {
        val input = "Anh ay thuc su rat trai va thu. Minh khong biet gi ca."
        val output = transliterator.transliterate(input)
        assertEquals(input, output)
    }

    @Test
    fun ruleBasedFallbackProducesStrictVietnameseSyllablesAndOrthography() {
        val unknownNames = listOf(
            "Fitzgerald",
            "Fletcher",
            "Hofstadter",
            "Wolowitz",
            "Sheldon",
            "Faraday",
            "Derek",
            "Leonard",
            "Baratheon",
            "Meredith",
            "Fury",
            "Force",
            "Zyxwulf",
            "Broadchurch",
            "Galaxy",
            "Rowling",
            "Blake",
        )
        for (name in unknownNames) {
            val output = transliterator.transliterate(name)
            assertFalse(output.equals(name, ignoreCase = true), "Expected '$name' to be transliterated")
            val violations = validateVietnamesePhonetics(output)
            assertTrue(
                violations.isEmpty(),
                "Invalid Vietnamese orthography/phonetics for '$name' -> '$output': $violations",
            )
        }

        assertTrue(transliterator.transliterate("Faraday").contains("ra"))
        assertTrue(transliterator.transliterate("Fury").contains("ri"))
        assertTrue(transliterator.transliterate("Derek").contains("r"))
    }

    @Test
    fun transliteratesNewPlanNames() {
        val input = "Deadpool, Wolverine và Megatron cùng Grogu."
        val output = transliterator.transliterate(input)
        assertTrue(output.contains("Đét pun"))
        assertTrue(output.contains("Uôn vơ rin"))
        assertTrue(output.contains("Mê ga tron"))
        assertTrue(output.contains("Gờ rô gu"))
    }

    @Test
    fun protectsVietnameseNonDiacriticStopWords() {
        val sentences = listOf(
            "Anh ấy đang đi làm.",
            "Em có khỏe không?",
            "Minh và Nam vừa mới về.",
            "Con gái của Lan đang học bài.",
            "Khi nào chúng ta đi xem phim?",
            "Tôi là người Việt Nam.",
        )

        for (sentence in sentences) {
            assertEquals(sentence, transliterator.transliterate(sentence))
        }
    }

    @Test
    fun preservesPunctuationAndStructure() {
        val input = "Chào bạn! Tony Stark, bạn có ở đó không?"
        val output = transliterator.transliterate(input)
        assertEquals("Chào bạn! Tô ni Xờ tác, bạn có ở đó không?", output)
    }

    @Test
    fun blankAndEmptyInputsReturnDirectly() {
        assertEquals("", transliterator.transliterate(""))
        assertEquals("   ", transliterator.transliterate("   "))
    }

    companion object {
        private val VI_VOWELS =
            "aeiouyàáảãạăằắẳẵặâầấẩẫậèéẻẽẹêềếểễệìíỉĩịòóỏõọôồốổỗộơờớởỡợùúủũụưừứửữựỳýỷỹỵ".toSet()
        private val VI_ONSETS = setOf(
            "", "b", "c", "ch", "d", "đ", "g", "gh", "gi", "h", "k", "kh",
            "l", "m", "n", "ng", "ngh", "nh", "p", "ph", "qu", "r", "s", "t", "th", "tr", "v", "x",
        )
        private val VI_CODAS = setOf("", "c", "ch", "m", "n", "ng", "nh", "p", "t")
        private val STOP_CODAS = setOf("c", "ch", "p", "t")
        private val ACUTE_OR_HEAVY_VOWELS = "áắấéếíóốớúứýạặậẹệịọộợụựỵ".toSet()
        private val FRONT_VOWEL_CHARS = "eêiyéếíýèềìẻểỉẽễĩẹệị".toSet()
        private val OFFGLIDE_NUCLEI = setOf("ai", "ao", "au", "ây", "eo", "êu", "iu", "oi", "ôi", "ơi", "ui", "ưu")
        private val VALID_PALATAL_BASE_VOWELS = setOf("a", "ê", "i", "oa", "uy", "uê")
        private val INVALID_VELAR_BASE_VOWELS = setOf("i", "y", "ê")
        private val FOREIGN_LETTERS = setOf('f', 'j', 'w', 'z')

        private fun stripVietnameseTone(s: String): String = buildString(s.length) {
            for (ch in s) {
                append(
                    when (ch) {
                        in "áàảãạ" -> 'a'
                        in "ắằẳẵặ" -> 'ă'
                        in "ấầẩẫậ" -> 'â'
                        in "éèẻẽẹ" -> 'e'
                        in "ếềểễệ" -> 'ê'
                        in "íìỉĩị" -> 'i'
                        in "óòỏõọ" -> 'o'
                        in "ốồổỗộ" -> 'ô'
                        in "ớờởỡợ" -> 'ơ'
                        in "úùủũụ" -> 'u'
                        in "ứừửữự" -> 'ư'
                        in "ýỳỷỹỵ" -> 'y'
                        else -> ch
                    },
                )
            }
        }

        internal fun validateVietnamesePhonetics(phonetic: String): List<String> {
            val errors = mutableListOf<String>()
            val lower = phonetic.lowercase()
            if (lower.any { it in FOREIGN_LETTERS }) {
                errors.add("contains non-Vietnamese letter (f/j/w/z)")
            }
            for (syl in lower.split(Regex("\\s+")).filter { it.isNotEmpty() }) {
                val (onset, rest) = when {
                    syl.startsWith("qu") && syl.length > 2 && syl[2] in VI_VOWELS -> "qu" to syl.substring(2)
                    syl.startsWith("gi") -> {
                        if (syl.length > 2 && syl[2] in VI_VOWELS) "gi" to syl.substring(2) else "gi" to syl.substring(1)
                    }
                    else -> {
                        val firstVowelIdx = syl.indexOfFirst { it in VI_VOWELS }
                        if (firstVowelIdx < 0) {
                            errors.add("syllable '$syl' has no vowel")
                            continue
                        }
                        syl.substring(0, firstVowelIdx) to syl.substring(firstVowelIdx)
                    }
                }
                val lastVowelIdx = rest.indexOfLast { it in VI_VOWELS }
                if (lastVowelIdx < 0) {
                    errors.add("syllable '$syl' has no vowel nucleus")
                    continue
                }
                val nucleus = rest.substring(0, lastVowelIdx + 1)
                val coda = rest.substring(lastVowelIdx + 1)
                if (nucleus.any { it !in VI_VOWELS }) {
                    errors.add("merged syllable '$syl'")
                    continue
                }
                if (onset !in VI_ONSETS) {
                    errors.add("invalid Vietnamese onset '$onset' in '$syl'")
                }
                if (coda !in VI_CODAS) {
                    errors.add("invalid Vietnamese coda '$coda' in '$syl'")
                }
                if (nucleus in OFFGLIDE_NUCLEI && coda.isNotEmpty()) {
                    errors.add("offglide nucleus '$nucleus' with coda '$coda' in '$syl'")
                }
                if (coda in STOP_CODAS && nucleus.none { it in ACUTE_OR_HEAVY_VOWELS }) {
                    errors.add("stop coda '$coda' missing sắc/nặng tone in '$syl'")
                }
                val isFront = nucleus[0] in FRONT_VOWEL_CHARS
                if (onset == "c" && isFront) errors.add("orthography 'c' before front vowel in '$syl'")
                if (onset == "k" && !isFront) errors.add("orthography 'k' before non-front vowel in '$syl'")
                if (onset == "g" && isFront) errors.add("orthography 'g' before front vowel in '$syl'")
                if (onset == "ng" && isFront) errors.add("orthography 'ng' before front vowel in '$syl'")
                if (onset == "gh" && !isFront) errors.add("orthography 'gh' before non-front vowel in '$syl'")
                if (onset == "ngh" && !isFront) errors.add("orthography 'ngh' before non-front vowel in '$syl'")

                val baseVowel = stripVietnameseTone(nucleus)
                if (coda in setOf("ch", "nh") && baseVowel !in VALID_PALATAL_BASE_VOWELS) {
                    errors.add("invalid palatal coda '$baseVowel+$coda' in '$syl'")
                }
                if (coda in setOf("c", "ng") && baseVowel in INVALID_VELAR_BASE_VOWELS) {
                    errors.add("invalid velar coda '$baseVowel+$coda' in '$syl'")
                }
            }
            return errors
        }
    }
}
