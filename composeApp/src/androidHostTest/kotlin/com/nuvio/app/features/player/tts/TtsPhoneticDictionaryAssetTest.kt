package com.nuvio.app.features.player.tts

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TtsPhoneticDictionaryAssetTest {

    private fun locateBundledDictFile(): File {
        val candidates = listOf(
            File("src/commonMain/composeResources/files/tts_en_vi_dict.tsv"),
            File("composeApp/src/commonMain/composeResources/files/tts_en_vi_dict.tsv"),
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Could not locate tts_en_vi_dict.tsv in ${candidates.map { it.absolutePath }}")
    }

    @Test
    fun bundledTsvDictionaryIsValidCompleteAndProperlyIndexed() {
        val dictFile = locateBundledDictFile()
        val rawTsv = dictFile.readText(Charsets.UTF_8)

        var badLines = 0
        val seenKeys = HashSet<String>()
        val duplicates = mutableListOf<String>()
        val phoneticViolations = mutableListOf<String>()

        rawTsv.lineSequence().forEachIndexed { idx, raw ->
            val lineNo = idx + 1
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEachIndexed
            val parts = trimmed.split('\t')
            if (parts.size < 2 || parts[0].trim().isEmpty() || parts[1].trim().isEmpty()) {
                badLines++
                return@forEachIndexed
            }
            val normalizedKey = TtsPhoneticDictionary.normalizeKey(parts[0])
            val phonetic = parts[1].trim()
            if (!seenKeys.add(normalizedKey)) {
                duplicates.add("L$lineNo duplicate key '$normalizedKey'")
            }
            val errors = EnglishToVietnameseTransliteratorTest.validateVietnamesePhonetics(phonetic)
            if (errors.isNotEmpty()) {
                phoneticViolations.add("L$lineNo '$normalizedKey' -> '$phonetic': ${errors.joinToString("; ")}")
            }
        }

        assertEquals(0, badLines, "Found malformed lines in tts_en_vi_dict.tsv")
        assertTrue(duplicates.isEmpty(), "Found duplicate keys in tts_en_vi_dict.tsv: $duplicates")
        assertTrue(
            phoneticViolations.isEmpty(),
            "Dictionary orthographic/phonotactic violations:\n${phoneticViolations.take(20).joinToString("\n")}",
        )

        val parsed = TtsPhoneticDictionary.parseFromText(rawTsv)
        val totalEntries = parsed.phrases.size + parsed.words.size
        assertTrue(totalEntries >= 1100, "Expected >= 1100 dictionary entries, got $totalEntries")

        // Composite keys must never be orphaned in single-word map.
        for (phrase in parsed.phrases) {
            assertFalse(
                parsed.words.containsKey(phrase.rawKey),
                "Composite key '${phrase.rawKey}' must not be in single-word map",
            )
        }

        // Hyphenated and punctuated entries must be indexed in phrasesByFirstWord, not orphaned in words.
        val obiBucket = parsed.phrasesByFirstWord["obi"]
        assertNotNull(obiBucket)
        val kenobiIdx = obiBucket.indexOfFirst { it.rawKey == "obi-wan kenobi" }
        val obiWanIdx = obiBucket.indexOfFirst { it.rawKey == "obi-wan" }
        assertTrue(kenobiIdx >= 0 && obiWanIdx >= 0 && kenobiIdx < obiWanIdx)

        assertTrue(parsed.phrasesByFirstWord["spider"]?.any { it.rawKey == "spider-man" } == true)
        assertTrue(parsed.phrasesByFirstWord["wi"]?.any { it.rawKey == "wi-fi" } == true)
        assertTrue(parsed.phrasesByFirstWord["middle"]?.any { it.rawKey == "middle-earth" } == true)
        assertTrue(parsed.phrasesByFirstWord["feyd"]?.any { it.rawKey == "feyd-rautha" } == true)
        assertTrue(parsed.phrasesByFirstWord["k"]?.any { it.rawKey == "k.o" } == true)
    }

    @Test
    fun realDictionaryTransliteratesRepresentativeNamesFastWithoutRegexOverhead() {
        val parsed = TtsPhoneticDictionary.parseFromText(locateBundledDictFile().readText(Charsets.UTF_8))
        val transliterator = EnglishToVietnameseTransliterator(parsed)

        val input = "Obi-Wan Kenobi xem Fast & Furious cùng Tony Stark và Spider-Man ở New York qua Wi-Fi với F.B.I.!"
        val startNs = System.nanoTime()
        var output = ""
        repeat(500) {
            output = transliterator.transliterate(input)
        }
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L

        assertTrue(output.contains("Ô bi Oan Kê nô bi"), "Unexpected output: $output")
        assertTrue(output.contains("Phát en Phiu ri ớt"), "Unexpected output: $output")
        assertTrue(output.contains("Tô ni Xờ tác"), "Unexpected output: $output")
        assertTrue(output.contains("Xờ pai đơ Men"), "Unexpected output: $output")
        assertTrue(output.contains("Niu Oóc"), "Unexpected output: $output")
        assertTrue(output.contains("oai phai"), "Unexpected output: $output")
        assertTrue(output.contains("ép bi ai"), "Unexpected output: $output")
        assertTrue(elapsedMs < 500L, "500 transliterations took ${elapsedMs}ms (expected < 500ms)")
    }
}
