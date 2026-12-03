package com.nuvio.app.features.player

import com.nuvio.app.features.debrid.DebridStreamAudioChannel
import com.nuvio.app.features.debrid.DebridStreamAudioTag
import com.nuvio.app.features.debrid.DebridStreamEncode
import com.nuvio.app.features.debrid.DebridStreamFacts
import com.nuvio.app.features.debrid.DebridStreamLanguage
import com.nuvio.app.features.debrid.DebridStreamMetadata
import com.nuvio.app.features.debrid.DebridStreamPreferences
import com.nuvio.app.features.debrid.DebridStreamQuality
import com.nuvio.app.features.debrid.DebridStreamResolution
import com.nuvio.app.features.debrid.DebridStreamVisualTag
import com.nuvio.app.features.streams.AddonStreamGroup
import com.nuvio.app.features.streams.FilenameEpisodeMatcher
import com.nuvio.app.features.streams.StreamAutoPlayMode
import com.nuvio.app.features.streams.StreamAutoPlaySelector
import com.nuvio.app.features.streams.StreamAutoPlaySelector.isAutoPlayable
import com.nuvio.app.features.streams.StreamAutoPlaySource
import com.nuvio.app.features.streams.StreamBehaviorHints
import com.nuvio.app.features.streams.StreamItem
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal enum class StreamVariantTag {
    VIETSUB,
    THUYET_MINH,
    LONG_TIENG,
    ENGSUB,
    DUAL_AUDIO,
    MULTI_SUB,
    RAW,
}

internal data class NextEpisodeSourceReference(
    val addonId: String? = null,
    val addonName: String = "",
    val stream: StreamItem? = null,
    val streamTitle: String? = null,
    val streamSubtitle: String? = null,
    val sourceFilename: String? = null,
    val bingeGroup: String? = null,
    val infoHash: String? = null,
    val currentSeason: Int? = null,
    val currentEpisode: Int? = null,
    val nextSeason: Int? = null,
    val nextEpisode: Int? = null,
    val mediaInfo: PlayerMediaInfo = PlayerMediaInfo(),
) {
    val normalizedAddonId: String? = addonId?.trim()?.takeIf { it.isNotEmpty() }
    val normalizedAddonName: String = addonName.trim()
    val hasProviderIdentity: Boolean = normalizedAddonId != null || normalizedAddonName.isNotEmpty()
}

internal data class StreamSpecFingerprint(
    val bingeGroup: String?,
    val filename: String?,
    val infoHash: String?,
    val sourceName: String?,
    val streamType: String?,
    val debridService: String?,
    val normalizedTitleTemplate: String,
    val normalizedDescriptionTemplate: String,
    val descriptionTokens: Set<String>,
    val resolution: DebridStreamResolution,
    val quality: DebridStreamQuality,
    val visualTags: Set<DebridStreamVisualTag>,
    val audioTags: Set<DebridStreamAudioTag>,
    val audioChannels: Set<DebridStreamAudioChannel>,
    val encode: DebridStreamEncode,
    val languages: Set<DebridStreamLanguage>,
    val variantTags: Set<StreamVariantTag>,
    val releaseGroup: String,
    val indexerOrTracker: String?,
    val badgeNames: Set<String>,
    val sizeBytes: Long?,
)

internal object NextEpisodeSourceMatcher {
    private val defaultPreferences = DebridStreamPreferences()
    private val resolutionOrder = DebridStreamResolution.defaultOrder.filter { it != DebridStreamResolution.UNKNOWN }

    private val episodeMarkerRegexes = listOf(
        Regex("""(?i)S\s*\d{1,3}\s*E\s*\d{1,4}"""),
        Regex("""(?<!\d)\d{1,2}[xX]\d{1,4}(?!\d)"""),
        Regex("""(?i)\b(?:episode|ep|tap|part)[ ._-]*\d{1,4}\b"""),
        Regex("""(?<=^|[\s._\-\[\(])E\d{1,4}(?=$|[\s._\-\]\)])""", RegexOption.IGNORE_CASE),
    )
    private val tokenSplitRegex = Regex("""[^a-z0-9+.]+""")
    private val fileSizeTokenRegex = Regex("""^\d+(?:\.\d+)?(?:gb|mb|kb|tb|gib|mib)$""")

    private val variantRegexes = listOf(
        StreamVariantTag.VIETSUB to Regex("""(^|[^a-z0-9])(vietsub|viet[ ._-]?sub|phu[ ._-]?de[ ._-]?viet)([^a-z0-9]|$)"""),
        StreamVariantTag.THUYET_MINH to Regex("""(^|[^a-z0-9])(thuyet[ ._-]?minh|vietdub|tm)([^a-z0-9]|$)"""),
        StreamVariantTag.LONG_TIENG to Regex("""(^|[^a-z0-9])(long[ ._-]?tieng|lt)([^a-z0-9]|$)"""),
        StreamVariantTag.ENGSUB to Regex("""(^|[^a-z0-9])(engsub|eng[ ._-]?sub)([^a-z0-9]|$)"""),
        StreamVariantTag.DUAL_AUDIO to Regex("""(^|[^a-z0-9])(dual[ ._-]?audio|song[ ._-]?ngu)([^a-z0-9]|$)"""),
        StreamVariantTag.MULTI_SUB to Regex("""(^|[^a-z0-9])(multisub|multi[ ._-]?sub)([^a-z0-9]|$)"""),
        StreamVariantTag.RAW to Regex("""(^|[^a-z0-9])(raw|nosub|no[ ._-]?sub)([^a-z0-9]|$)"""),
    )

    fun AddonStreamGroup.matchesReferenceAddon(reference: NextEpisodeSourceReference): Boolean {
        val targetId = reference.normalizedAddonId
        if (targetId != null) return addonId == targetId
        return reference.normalizedAddonName.isNotEmpty() &&
            addonName.equals(reference.normalizedAddonName, ignoreCase = true)
    }

    fun StreamItem.matchesReferenceAddon(reference: NextEpisodeSourceReference): Boolean {
        val targetId = reference.normalizedAddonId
        if (targetId != null) return addonId == targetId
        return reference.normalizedAddonName.isNotEmpty() &&
            addonName.equals(reference.normalizedAddonName, ignoreCase = true)
    }

    /**
     * Resolves the stream group(s) belonging to [reference]. Prefers an exact `addonId` match so
     * distinct instances of the same addon never collide, and falls back to matching a unique group
     * by `addonName` only when `addonId` is absent from [groups] (e.g. legacy link cache or toggled
     * plugin repository grouping).
     */
    fun resolveTargetGroups(
        groups: List<AddonStreamGroup>,
        reference: NextEpisodeSourceReference,
    ): List<AddonStreamGroup> {
        val exactMatches = groups.filter { it.matchesReferenceAddon(reference) }
        if (exactMatches.isNotEmpty()) return exactMatches
        val refName = reference.normalizedAddonName
        if (refName.isEmpty() || reference.normalizedAddonId == null) return emptyList()
        val sameNameGroups = groups.filter { it.addonName.equals(refName, ignoreCase = true) }
        return if (sameNameGroups.size == 1) sameNameGroups else emptyList()
    }

    fun rankSameAddonCandidates(
        streams: List<StreamItem>,
        reference: NextEpisodeSourceReference,
        mode: StreamAutoPlayMode,
        regexPattern: String,
        debridEnabled: Boolean,
        activeResolverProviderId: String?,
    ): List<StreamItem> {
        val autoPlayable = streams.filter { it.isAutoPlayable(debridEnabled, activeResolverProviderId) }
        if (autoPlayable.isEmpty()) return emptyList()

        val regexMatched = if (mode == StreamAutoPlayMode.REGEX_MATCH && regexPattern.isNotBlank()) {
            StreamAutoPlaySelector.filterAutoPlayRegex(autoPlayable, regexPattern).orEmpty().toSet()
        } else {
            emptySet()
        }

        val referenceFingerprint = referenceFingerprint(reference)
        val expectedNextFilename = resolveExpectedNextFilename(reference)

        return autoPlayable
            .mapIndexed { index, stream ->
                val similarity = scoreSimilarity(
                    reference = referenceFingerprint,
                    candidate = fingerprintOf(stream),
                    expectedNextFilename = expectedNextFilename,
                )
                val regexTier = if (regexMatched.isNotEmpty() && stream in regexMatched) 1 else 0
                RankedCandidate(stream = stream, regexTier = regexTier, score = similarity, originalIndex = index)
            }
            .sortedWith(
                compareByDescending<RankedCandidate> { it.regexTier }
                    .thenByDescending { it.score }
                    .thenBy { it.originalIndex },
            )
            .map { it.stream }
    }

    fun rankFallbackCandidates(
        streams: List<StreamItem>,
        reference: NextEpisodeSourceReference,
        mode: StreamAutoPlayMode,
        regexPattern: String,
        source: StreamAutoPlaySource,
        installedAddonNames: Set<String>,
        selectedAddons: Set<String>,
        selectedPlugins: Set<String>,
        debridEnabled: Boolean,
        activeResolverProviderId: String?,
    ): List<StreamItem> {
        if (streams.isEmpty()) return emptyList()
        val scoped = StreamAutoPlaySelector.filterAutoPlayScope(
            streams = streams,
            source = source,
            installedAddonNames = installedAddonNames,
            selectedAddons = selectedAddons,
            selectedPlugins = selectedPlugins,
        )
        val filtered = if (mode == StreamAutoPlayMode.REGEX_MATCH && regexPattern.isNotBlank()) {
            StreamAutoPlaySelector.filterAutoPlayRegex(scoped, regexPattern).orEmpty()
        } else {
            scoped
        }
        val otherStreams = filtered
            .filterNot { reference.hasProviderIdentity && it.matchesReferenceAddon(reference) }
        val autoPlayable = otherStreams.filter { it.isAutoPlayable(debridEnabled, activeResolverProviderId) }
        if (autoPlayable.isEmpty()) return emptyList()

        val referenceFingerprint = referenceFingerprint(reference)
        val expectedNextFilename = resolveExpectedNextFilename(reference)

        return autoPlayable
            .mapIndexed { index, stream ->
                val similarity = scoreSimilarity(
                    reference = referenceFingerprint,
                    candidate = fingerprintOf(stream),
                    expectedNextFilename = expectedNextFilename,
                )
                RankedCandidate(stream = stream, regexTier = 0, score = similarity, originalIndex = index)
            }
            .sortedWith(
                compareByDescending<RankedCandidate> { it.score }
                    .thenBy { it.originalIndex },
            )
            .map { it.stream }
    }

    internal fun scoreSimilarity(
        reference: NextEpisodeSourceReference,
        candidate: StreamItem,
    ): Int = scoreSimilarity(
        reference = referenceFingerprint(reference),
        candidate = fingerprintOf(candidate),
        expectedNextFilename = resolveExpectedNextFilename(reference),
    )

    internal fun referenceFingerprint(reference: NextEpisodeSourceReference): StreamSpecFingerprint {
        val baseStream = reference.stream ?: StreamItem(
            name = reference.streamTitle,
            description = reference.streamSubtitle,
            infoHash = reference.infoHash,
            addonName = reference.normalizedAddonName,
            addonId = reference.normalizedAddonId.orEmpty(),
            behaviorHints = StreamBehaviorHints(
                bingeGroup = reference.bingeGroup,
                filename = reference.sourceFilename,
            ),
        )
        val baseFingerprint = fingerprintOf(baseStream)
        val decoderText = playbackMatchText(reference.mediaInfo, emptyList())
        if (decoderText.isBlank()) return baseFingerprint

        val decoderFacts = DebridStreamMetadata.facts(
            stream = StreamItem(name = decoderText, addonName = "", addonId = ""),
            preferences = defaultPreferences,
        )
        val supplementedVisualTags = if (baseFingerprint.visualTags.isEmpty()) {
            decoderFacts.visualTags.filter { it != DebridStreamVisualTag.UNKNOWN }.toSet()
        } else {
            baseFingerprint.visualTags
        }
        val supplementedAudioTags = if (baseFingerprint.audioTags.isEmpty()) {
            decoderFacts.audioTags.filter { it != DebridStreamAudioTag.UNKNOWN }.toSet()
        } else {
            baseFingerprint.audioTags
        }
        val supplementedChannels = if (baseFingerprint.audioChannels.isEmpty()) {
            decoderFacts.audioChannels.filter { it != DebridStreamAudioChannel.UNKNOWN }.toSet()
        } else {
            baseFingerprint.audioChannels
        }
        return baseFingerprint.copy(
            resolution = if (baseFingerprint.resolution == DebridStreamResolution.UNKNOWN) {
                decoderFacts.resolution
            } else {
                baseFingerprint.resolution
            },
            encode = if (baseFingerprint.encode == DebridStreamEncode.UNKNOWN) {
                decoderFacts.encode
            } else {
                baseFingerprint.encode
            },
            visualTags = supplementedVisualTags,
            audioTags = supplementedAudioTags,
            audioChannels = supplementedChannels,
        )
    }

    internal fun fingerprintOf(stream: StreamItem): StreamSpecFingerprint {
        val facts: DebridStreamFacts = DebridStreamMetadata.facts(stream, defaultPreferences)
        val titleText = stream.name?.takeIf { it.isNotBlank() } ?: stream.title.orEmpty()
        val descriptionText = stream.description ?: stream.title.orEmpty()
        val rawTitleTemplate = normalizeTemplate(titleText)
        val rawDescTemplate = normalizeTemplate(descriptionText)
        val combinedTexts = listOfNotNull(
            stream.name,
            stream.title,
            stream.description,
            stream.sourceName,
            stream.behaviorHints.filename,
            stream.debridCacheStatus?.cachedName,
            stream.clientResolve?.filename,
            stream.clientResolve?.torrentName,
        ) + stream.badges.map { it.name }

        val indexer = stream.clientResolve?.stream?.raw?.let { raw ->
            raw.indexer?.trim()?.takeIf { it.isNotEmpty() }
                ?: raw.tracker?.trim()?.takeIf { it.isNotEmpty() }
                ?: raw.network?.trim()?.takeIf { it.isNotEmpty() }
        }
        val debridService = stream.clientResolve?.service?.trim()?.takeIf { it.isNotEmpty() }
            ?: stream.debridCacheStatus?.providerId?.trim()?.takeIf { it.isNotEmpty() }

        return StreamSpecFingerprint(
            bingeGroup = stream.behaviorHints.bingeGroup?.trim()?.takeIf { it.isNotEmpty() },
            filename = stream.behaviorHints.filename?.trim()?.takeIf { it.isNotEmpty() }
                ?: stream.clientResolve?.filename?.trim()?.takeIf { it.isNotEmpty() },
            infoHash = stream.p2pInfoHash?.lowercase(),
            sourceName = stream.sourceName?.trim()?.takeIf { it.isNotEmpty() },
            streamType = stream.streamType?.trim()?.lowercase()?.takeIf { it.isNotEmpty() },
            debridService = debridService?.lowercase(),
            normalizedTitleTemplate = rawTitleTemplate,
            normalizedDescriptionTemplate = rawDescTemplate,
            descriptionTokens = tokenizeMeaningful(rawDescTemplate),
            resolution = facts.resolution,
            quality = facts.quality,
            visualTags = facts.visualTags.filter { it != DebridStreamVisualTag.UNKNOWN }.toSet(),
            audioTags = facts.audioTags.filter { it != DebridStreamAudioTag.UNKNOWN }.toSet(),
            audioChannels = facts.audioChannels.filter { it != DebridStreamAudioChannel.UNKNOWN }.toSet(),
            encode = facts.encode,
            languages = facts.languages.filter { it != DebridStreamLanguage.UNKNOWN }.toSet(),
            variantTags = extractVariantTags(combinedTexts),
            releaseGroup = facts.releaseGroup.trim().lowercase(),
            indexerOrTracker = indexer?.lowercase(),
            badgeNames = stream.badges.mapNotNull { it.name.trim().lowercase().takeIf(String::isNotEmpty) }.toSet(),
            sizeBytes = facts.size,
        )
    }

    private fun scoreSimilarity(
        reference: StreamSpecFingerprint,
        candidate: StreamSpecFingerprint,
        expectedNextFilename: String?,
    ): Int {
        var score = 0

        if (reference.bingeGroup != null && candidate.bingeGroup != null &&
            reference.bingeGroup == candidate.bingeGroup
        ) {
            score += 1000
        }
        if (expectedNextFilename != null &&
            FilenameEpisodeMatcher.matches(candidate.filename, expectedNextFilename)
        ) {
            score += 600
        }
        if (reference.infoHash != null && candidate.infoHash != null &&
            reference.infoHash == candidate.infoHash
        ) {
            score += 450
        }
        if (reference.sourceName != null && candidate.sourceName != null &&
            reference.sourceName.equals(candidate.sourceName, ignoreCase = true)
        ) {
            score += 350
        }
        if (reference.normalizedTitleTemplate.isNotEmpty() &&
            candidate.normalizedTitleTemplate == reference.normalizedTitleTemplate
        ) {
            score += 300
        }
        if (reference.normalizedDescriptionTemplate.isNotEmpty()) {
            if (candidate.normalizedDescriptionTemplate == reference.normalizedDescriptionTemplate) {
                score += 180
            } else if (reference.descriptionTokens.isNotEmpty() && candidate.descriptionTokens.isNotEmpty()) {
                val overlap = reference.descriptionTokens.intersect(candidate.descriptionTokens).size
                val union = reference.descriptionTokens.union(candidate.descriptionTokens).size
                if (union > 0) {
                    score += ((overlap.toDouble() / union.toDouble()) * 140.0).roundToInt()
                }
            }
        }

        score += scoreResolution(reference.resolution, candidate.resolution)
        score += scoreVariantsAndLanguages(reference, candidate)
        score += scoreQuality(reference.quality, candidate.quality)
        score += scoreVisualTags(reference.visualTags, candidate.visualTags)
        score += scoreEncode(reference.encode, candidate.encode)
        score += scoreSetOverlap(reference.audioTags, candidate.audioTags, maxBonus = 90, conflictPenalty = 40)
        score += scoreSetOverlap(reference.audioChannels, candidate.audioChannels, maxBonus = 50, conflictPenalty = 30)

        if (reference.releaseGroup.isNotEmpty() && candidate.releaseGroup.isNotEmpty()) {
            score += if (reference.releaseGroup == candidate.releaseGroup) 100 else -30
        }
        if (reference.indexerOrTracker != null && candidate.indexerOrTracker != null &&
            reference.indexerOrTracker == candidate.indexerOrTracker
        ) {
            score += 40
        }
        if (reference.debridService != null && candidate.debridService != null &&
            reference.debridService == candidate.debridService
        ) {
            score += 40
        }
        if (reference.streamType != null && candidate.streamType != null &&
            reference.streamType == candidate.streamType
        ) {
            score += 30
        }
        if (reference.badgeNames.isNotEmpty() && candidate.badgeNames.isNotEmpty()) {
            val commonBadges = reference.badgeNames.intersect(candidate.badgeNames).size
            score += min(60, commonBadges * 20)
        }
        if (reference.sizeBytes != null && candidate.sizeBytes != null &&
            reference.sizeBytes > 0L && candidate.sizeBytes > 0L
        ) {
            val ratio = min(reference.sizeBytes, candidate.sizeBytes).toDouble() /
                max(reference.sizeBytes, candidate.sizeBytes).toDouble()
            score += (ratio * 30.0).roundToInt()
        }
        return score
    }

    private fun scoreResolution(
        reference: DebridStreamResolution,
        candidate: DebridStreamResolution,
    ): Int {
        if (reference == DebridStreamResolution.UNKNOWN || candidate == DebridStreamResolution.UNKNOWN) return 0
        if (reference == candidate) return 260
        val refIdx = resolutionOrder.indexOf(reference)
        val candIdx = resolutionOrder.indexOf(candidate)
        if (refIdx < 0 || candIdx < 0) return -120
        val distance = abs(refIdx - candIdx)
        return when (distance) {
            1 -> -90
            else -> -180
        }
    }

    private fun scoreQuality(
        reference: DebridStreamQuality,
        candidate: DebridStreamQuality,
    ): Int {
        if (reference == DebridStreamQuality.UNKNOWN || candidate == DebridStreamQuality.UNKNOWN) return 0
        return if (reference == candidate) 140 else -80
    }

    private fun scoreEncode(
        reference: DebridStreamEncode,
        candidate: DebridStreamEncode,
    ): Int {
        if (reference == DebridStreamEncode.UNKNOWN || candidate == DebridStreamEncode.UNKNOWN) return 0
        return if (reference == candidate) 110 else -70
    }

    private fun scoreVisualTags(
        reference: Set<DebridStreamVisualTag>,
        candidate: Set<DebridStreamVisualTag>,
    ): Int {
        if (reference.isEmpty()) {
            return if (DebridStreamVisualTag.DV_ONLY in candidate) -50 else 0
        }
        if (candidate.isEmpty()) return 0
        val refDv = DebridStreamVisualTag.DV in reference || DebridStreamVisualTag.DV_ONLY in reference || DebridStreamVisualTag.HDR_DV in reference
        val candDv = DebridStreamVisualTag.DV in candidate || DebridStreamVisualTag.DV_ONLY in candidate || DebridStreamVisualTag.HDR_DV in candidate
        val refSdr = DebridStreamVisualTag.SDR in reference
        val candSdr = DebridStreamVisualTag.SDR in candidate

        if ((refSdr && !candSdr) || (!refSdr && candSdr && (refDv || DebridStreamVisualTag.HDR in reference))) {
            return -110
        }
        if ((DebridStreamVisualTag.DV_ONLY in reference && !candDv) || (!refDv && DebridStreamVisualTag.DV_ONLY in candidate)) {
            return -100
        }
        return scoreSetOverlap(reference, candidate, maxBonus = 130, conflictPenalty = 90)
    }

    private fun scoreVariantsAndLanguages(
        reference: StreamSpecFingerprint,
        candidate: StreamSpecFingerprint,
    ): Int {
        var score = 0
        if (reference.variantTags.isNotEmpty() && candidate.variantTags.isNotEmpty()) {
            val common = reference.variantTags.intersect(candidate.variantTags).size
            score += if (common > 0) {
                if (common == reference.variantTags.size && candidate.variantTags.size == reference.variantTags.size) 240 else 140
            } else {
                // Conflicting localization variant (e.g. Vietsub vs Thuyet minh) should strongly penalize.
                -260
            }
        }
        score += scoreSetOverlap(reference.languages, candidate.languages, maxBonus = 160, conflictPenalty = 160)
        return score
    }

    private fun <T> scoreSetOverlap(
        reference: Set<T>,
        candidate: Set<T>,
        maxBonus: Int,
        conflictPenalty: Int,
    ): Int {
        if (reference.isEmpty() || candidate.isEmpty()) return 0
        val overlap = reference.intersect(candidate).size
        if (overlap == 0) return -conflictPenalty
        val union = reference.union(candidate).size
        return ((overlap.toDouble() / union.toDouble()) * maxBonus.toDouble()).roundToInt()
    }

    private fun resolveExpectedNextFilename(reference: NextEpisodeSourceReference): String? {
        val currentFilename = reference.sourceFilename?.takeIf { it.isNotBlank() }
            ?: reference.stream?.behaviorHints?.filename?.takeIf { it.isNotBlank() }
            ?: reference.stream?.clientResolve?.filename?.takeIf { it.isNotBlank() }
            ?: return null
        val nextEp = reference.nextEpisode ?: return null
        val extracted = FilenameEpisodeMatcher.extractSeasonEpisode(currentFilename)
        val curSeason = reference.currentSeason ?: extracted?.first
        val curEp = reference.currentEpisode ?: extracted?.second ?: return null
        return FilenameEpisodeMatcher.buildNextFilename(
            filename = currentFilename,
            currentSeason = curSeason,
            currentEpisode = curEp,
            nextSeason = reference.nextSeason ?: curSeason,
            nextEpisode = nextEp,
        )
    }

    private fun normalizeTemplate(raw: String): String {
        if (raw.isBlank()) return ""
        var normalized = foldVietnameseAccents(raw).lowercase()
        for (regex in episodeMarkerRegexes) {
            normalized = regex.replace(normalized, " ")
        }
        return normalized
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun tokenizeMeaningful(normalizedText: String): Set<String> =
        normalizedText
            .split(tokenSplitRegex)
            .asSequence()
            .map { it.trim() }
            .filter { token ->
                token.length >= 2 && !fileSizeTokenRegex.matches(token)
            }
            .toSet()

    private fun extractVariantTags(texts: List<String>): Set<StreamVariantTag> {
        if (texts.isEmpty()) return emptySet()
        val folded = texts.joinToString(" ") { foldVietnameseAccents(it) }.lowercase()
        return variantRegexes
            .filter { (_, regex) -> regex.containsMatchIn(folded) }
            .mapTo(mutableSetOf()) { it.first }
    }

    private fun foldVietnameseAccents(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(
                when (ch) {
                    'á', 'à', 'ả', 'ã', 'ạ', 'ă', 'ắ', 'ằ', 'ẳ', 'ẵ', 'ặ', 'â', 'ấ', 'ầ', 'ẩ', 'ẫ', 'ậ' -> 'a'
                    'Á', 'À', 'Ả', 'Ã', 'Ạ', 'Ă', 'Ắ', 'Ằ', 'Ẳ', 'Ẵ', 'Ặ', 'Â', 'Ấ', 'Ầ', 'Ẩ', 'Ẫ', 'Ậ' -> 'A'
                    'é', 'è', 'ẻ', 'ẽ', 'ẹ', 'ê', 'ế', 'ề', 'ể', 'ễ', 'ệ' -> 'e'
                    'É', 'È', 'Ẻ', 'Ẽ', 'Ẹ', 'Ê', 'Ế', 'Ề', 'Ể', 'Ễ', 'Ệ' -> 'E'
                    'í', 'ì', 'ỉ', 'ĩ', 'ị' -> 'i'
                    'Í', 'Ì', 'Ỉ', 'Ĩ', 'Ị' -> 'I'
                    'ó', 'ò', 'ỏ', 'õ', 'ọ', 'ô', 'ố', 'ồ', 'ổ', 'ỗ', 'ộ', 'ơ', 'ớ', 'ờ', 'ở', 'ỡ', 'ợ' -> 'o'
                    'Ó', 'Ò', 'Ỏ', 'Õ', 'Ọ', 'Ô', 'Ố', 'Ồ', 'Ổ', 'Ỗ', 'Ộ', 'Ơ', 'Ớ', 'Ờ', 'Ở', 'Ỡ', 'Ợ' -> 'O'
                    'ú', 'ù', 'ủ', 'ũ', 'ụ', 'ư', 'ứ', 'ừ', 'ử', 'ữ', 'ự' -> 'u'
                    'Ú', 'Ù', 'Ủ', 'Ũ', 'Ụ', 'Ư', 'Ứ', 'Ừ', 'Ử', 'Ữ', 'Ự' -> 'U'
                    'ý', 'ỳ', 'ỷ', 'ỹ', 'ỵ' -> 'y'
                    'Ý', 'Ỳ', 'Ỷ', 'Ỹ', 'Ỵ' -> 'Y'
                    'đ' -> 'd'
                    'Đ' -> 'D'
                    else -> ch
                },
            )
        }
        return sb.toString()
    }

    private data class RankedCandidate(
        val stream: StreamItem,
        val regexTier: Int,
        val score: Int,
        val originalIndex: Int,
    )
}
