package com.nuvio.app.features.player.tts

import co.touchlab.kermit.Logger
import kotlinx.atomicfu.atomic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.Res

/**
 * Loads, parses, and caches the English-to-Vietnamese phonetic dictionary bundled in
 * Compose Multiplatform resources (`files/tts_en_vi_dict.tsv`).
 */
object TtsPhoneticDictionary {
    const val DICT_RESOURCE_PATH = "files/tts_en_vi_dict.tsv"
    private const val TAG = "TtsPhoneticDictionary"
    private const val INITIAL_BUCKET_CAPACITY = 2
    private const val RIGHT_SINGLE_QUOTE = '\u2019'
    private val WHITESPACE_REGEX = Regex("\\s+")

    /**
     * Matching policy for letter case on a dictionary entry, optionally declared in TSV column 3.
     */
    enum class CaseRule {
        /** Matches regardless of letter case (default). */
        ANY,

        /** Matches only when all letters in the source span are uppercase (e.g. `US`, `WHO`, `UK`). */
        UPPER_ONLY,

        /** Matches only when the source token starts with an uppercase letter (e.g. `Chen`, `Don`). */
        CAPITALIZED_ONLY,
        ;

        fun matches(sourceText: String, isAllCapsVietnameseSentence: Boolean = false): Boolean = when (this) {
            ANY -> true
            UPPER_ONLY -> {
                var hasLetter = false
                for (ch in sourceText) {
                    if (ch.isLetter()) {
                        hasLetter = true
                        if (!ch.isUpperCase()) return false
                    }
                }
                hasLetter
            }
            CAPITALIZED_ONLY -> {
                val firstLetter = sourceText.firstOrNull { it.isLetter() } ?: return false
                if (!firstLetter.isUpperCase()) return false
                // In an ALL-CAPS Vietnamese sentence, an all-uppercase ambiguous word like "CHEN"
                // is almost certainly regular Vietnamese rather than an English proper noun.
                if (isAllCapsVietnameseSentence && sourceText.all { !it.isLetter() || it.isUpperCase() }) {
                    return false
                }
                true
            }
        }

        companion object {
            fun parse(raw: String?): CaseRule = when (raw?.trim()?.lowercase()) {
                "upper", "upper_only" -> UPPER_ONLY
                "title", "cap", "capitalized", "capitalized_only" -> CAPITALIZED_ONLY
                else -> ANY
            }
        }
    }

    data class WordEntry(
        val phonetic: String,
        val caseRule: CaseRule = CaseRule.ANY,
    )

    data class PhraseEntry(
        val tokens: List<String>,
        val rawKey: String,
        val phonetic: String,
        val caseRule: CaseRule = CaseRule.ANY,
    )

    data class ParsedDictionary(
        val phrases: List<PhraseEntry>,
        val words: Map<String, WordEntry>,
        val phrasesByFirstWord: Map<String, List<PhraseEntry>> = emptyMap(),
    ) {
        companion object {
            val EMPTY = ParsedDictionary(
                phrases = emptyList(),
                words = emptyMap(),
                phrasesByFirstWord = emptyMap(),
            )
        }
    }

    private val cachedDictionary = atomic<ParsedDictionary?>(null)
    private val preloadStarted = atomic(false)

    internal fun normalizeKey(raw: String): String =
        raw.trim()
            .replace(RIGHT_SINGLE_QUOTE, '\'')
            .replace(WHITESPACE_REGEX, " ")
            .lowercase()

    internal fun isSingleWordKey(normalizedKey: String): Boolean {
        if (normalizedKey.isEmpty()) return false
        var prevApostrophe = false
        for (i in normalizedKey.indices) {
            val ch = normalizedKey[i]
            if (ch == '\'') {
                if (i == 0 || i == normalizedKey.lastIndex || prevApostrophe) return false
                prevApostrophe = true
            } else if (ch.isLetterOrDigit()) {
                prevApostrophe = false
            } else {
                return false
            }
        }
        return true
    }

    /**
     * Parses a UTF-8 TSV phonetic dictionary (`english_term<TAB>vietnamese_phonetic[<TAB>case_rule]`).
     *
     * Multi-word phrases and compound keys containing separators (such as hyphens, dots, or
     * ampersands like `spider-man`, `wi-fi`, `k.o`, `fast & furious`) are indexed by their
     * first word token so runtime lookup stays O(1) without per-cue regex compilation.
     */
    fun parseFromText(rawTsv: String): ParsedDictionary {
        if (rawTsv.isBlank()) return ParsedDictionary.EMPTY

        val phrases = mutableListOf<PhraseEntry>()
        val words = HashMap<String, WordEntry>()

        for (line in rawTsv.lineSequence()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue
            val parts = trimmed.split('\t')
            if (parts.size < 2) continue

            val key = normalizeKey(parts[0])
            val value = parts[1].trim()
            if (key.isEmpty() || value.isEmpty()) continue
            val caseRule = if (parts.size >= 3) CaseRule.parse(parts[2]) else CaseRule.ANY

            // Any key containing spaces, hyphens, dots, ampersands, etc. cannot match a
            // single tokenizer word and must be indexed in phrasesByFirstWord.
            if (!isSingleWordKey(key)) {
                val tokens = extractWordTokens(key)
                if (tokens.isNotEmpty()) {
                    phrases.add(
                        PhraseEntry(
                            tokens = tokens,
                            rawKey = key,
                            phonetic = value,
                            caseRule = caseRule,
                        ),
                    )
                }
            } else {
                words[key] = WordEntry(phonetic = value, caseRule = caseRule)
            }
        }

        // Longest token count and string length first so "obi-wan kenobi" wins over "obi-wan".
        phrases.sortWith(
            compareByDescending<PhraseEntry> { it.tokens.size }
                .thenByDescending { it.rawKey.length },
        )

        val byFirstWord = HashMap<String, MutableList<PhraseEntry>>()
        for (phrase in phrases) {
            val firstWord = phrase.tokens.firstOrNull() ?: continue
            byFirstWord.getOrPut(firstWord) { ArrayList(INITIAL_BUCKET_CAPACITY) }.add(phrase)
        }

        return ParsedDictionary(
            phrases = phrases,
            words = words,
            phrasesByFirstWord = byFirstWord,
        )
    }

    /**
     * Asynchronously loads the bundled TSV dictionary off the main thread so subtitle cues
     * incur zero file I/O latency.
     */
    fun preloadAsync(scope: CoroutineScope) {
        if (cachedDictionary.value != null) return
        if (!preloadStarted.compareAndSet(expect = false, update = true)) return

        scope.launch(Dispatchers.Default) {
            val loaded = runCatching {
                val rawTsv = Res.readBytes(DICT_RESOURCE_PATH).decodeToString()
                parseFromText(rawTsv)
            }.onFailure { error ->
                Logger.w(TAG, error) { "Failed loading TTS phonetic dictionary from $DICT_RESOURCE_PATH" }
            }.getOrNull()

            if (loaded != null) {
                cachedDictionary.value = loaded
            } else {
                preloadStarted.value = false
            }
        }
    }

    /**
     * Returns the cached dictionary immediately without blocking. Falls back to
     * [ParsedDictionary.EMPTY] while initial background loading is still in progress.
     */
    fun getDictionary(): ParsedDictionary = cachedDictionary.value ?: ParsedDictionary.EMPTY

    private fun extractWordTokens(normalizedKey: String): List<String> {
        val tokens = mutableListOf<String>()
        var index = 0
        val len = normalizedKey.length
        while (index < len) {
            while (index < len && !normalizedKey[index].isLetterOrDigit()) {
                index++
            }
            val start = index
            while (index < len) {
                val ch = normalizedKey[index]
                if (ch.isLetterOrDigit()) {
                    index++
                } else if (ch == '\'' && index + 1 < len && normalizedKey[index + 1].isLetterOrDigit()) {
                    index++
                } else {
                    break
                }
            }
            if (index > start) {
                tokens.add(normalizedKey.substring(start, index))
            }
        }
        return tokens
    }
}
