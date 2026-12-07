package com.nuvio.app.features.player

import com.nuvio.app.features.player.skip.NextEpisodeThresholdMode
import com.nuvio.app.features.player.skip.SkipInterval
import com.nuvio.app.features.streams.AddonStreamGroup
import com.nuvio.app.features.streams.StreamAutoPlayMode
import com.nuvio.app.features.streams.StreamAutoPlaySource
import com.nuvio.app.features.streams.StreamBehaviorHints
import com.nuvio.app.features.streams.StreamDebridCacheState
import com.nuvio.app.features.streams.StreamDebridCacheStatus
import com.nuvio.app.features.streams.StreamItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class NextEpisodeAutoPlaySelectionTest {

    private val addonAId = "addon:a:https://a.example/manifest.json"
    private val addonBId = "addon:b:https://b.example/manifest.json"

    @Test
    fun `waits for active addon while another addon replies first even at instant timeout`() {
        val reference = NextEpisodeSourceReference(
            addonId = addonAId,
            addonName = "AddonA",
            stream = directStream(addonAId, "AddonA", "1080p Vietsub"),
        )
        val settings = PlayerSettingsUiState(
            streamAutoPlayMode = StreamAutoPlayMode.MANUAL,
            streamAutoPlayNextEpisodeEnabled = true,
            streamAutoPlayNextEpisodeFallbackEnabled = true,
            streamAutoPlayTimeoutSeconds = 0,
        )
        val otherReady = directStream(addonBId, "AddonB", "1080p Vietsub", url = "https://b.example/ep2.mkv")
        val targetBad = directStream(addonAId, "AddonA", "480p Thuyết minh", url = "https://a.example/480.mkv")
        val targetBest = directStream(addonAId, "AddonA", "1080p Vietsub", url = "https://a.example/1080.mkv")

        val whileTargetLoading = evaluateNextEpisodeAutoPlay(
            groups = listOf(
                AddonStreamGroup("AddonA", addonAId, emptyList(), isLoading = true),
                AddonStreamGroup("AddonB", addonBId, listOf(otherReady), isLoading = false),
            ),
            isAnyLoading = true,
            timeoutElapsed = false,
            settings = settings,
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )
        assertIs<NextEpisodeSelectionDecision.Waiting>(whileTargetLoading)

        val afterTargetLoaded = evaluateNextEpisodeAutoPlay(
            groups = listOf(
                AddonStreamGroup("AddonA", addonAId, listOf(targetBad, targetBest), isLoading = false),
                AddonStreamGroup("AddonB", addonBId, listOf(otherReady), isLoading = false),
            ),
            isAnyLoading = true,
            timeoutElapsed = false,
            settings = settings,
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )
        val selected = assertIs<NextEpisodeSelectionDecision.Selected>(afterTargetLoaded)
        assertEquals(listOf(targetBest, targetBad, otherReady), selected.candidates)
    }

    @Test
    fun `waits while target addon has pending debrid cache check`() {
        val reference = NextEpisodeSourceReference(
            addonId = addonAId,
            addonName = "AddonA",
            stream = directStream(addonAId, "AddonA", "1080p HEVC"),
        )
        val pendingDebrid = StreamItem(
            name = "1080p HEVC",
            infoHash = "0123456789abcdef0123456789abcdef01234567",
            addonName = "AddonA",
            addonId = addonAId,
            debridCacheStatus = StreamDebridCacheStatus(
                providerId = "realdebrid",
                providerName = "Real-Debrid",
                state = StreamDebridCacheState.CHECKING,
            ),
        )
        val fallbackStream = directStream(addonBId, "AddonB", "1080p HEVC")

        val decision = evaluateNextEpisodeAutoPlay(
            groups = listOf(
                AddonStreamGroup("AddonA", addonAId, listOf(pendingDebrid), isLoading = false),
                AddonStreamGroup("AddonB", addonBId, listOf(fallbackStream), isLoading = false),
            ),
            isAnyLoading = true,
            timeoutElapsed = false,
            settings = PlayerSettingsUiState(
                streamAutoPlayMode = StreamAutoPlayMode.FIRST_STREAM,
                streamAutoPlayNextEpisodeEnabled = true,
                streamAutoPlayNextEpisodeFallbackEnabled = true,
                streamAutoPlayTimeoutSeconds = 3,
            ),
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB"),
            debridEnabled = true,
            activeResolverProviderId = "realdebrid",
        )

        assertIs<NextEpisodeSelectionDecision.Waiting>(decision)
    }

    @Test
    fun `falls back to closest matching other addon when enabled and opens picker when disabled`() {
        val reference = NextEpisodeSourceReference(
            addonId = addonAId,
            addonName = "AddonA",
            stream = directStream(addonAId, "AddonA", "1080p WEB-DL Vietsub"),
        )
        val otherUnmatched = directStream(addonBId, "AddonB", "4K BluRay Engsub", url = "https://b.example/4k.mkv")
        val otherMatched = directStream(addonBId, "AddonB", "1080p WEB-DL Vietsub", url = "https://b.example/match.mkv")
        val groups = listOf(
            AddonStreamGroup("AddonA", addonAId, emptyList(), isLoading = false),
            AddonStreamGroup("AddonB", addonBId, listOf(otherUnmatched, otherMatched), isLoading = false),
        )

        val fallbackOn = evaluateNextEpisodeAutoPlay(
            groups = groups,
            isAnyLoading = false,
            timeoutElapsed = false,
            settings = PlayerSettingsUiState(
                streamAutoPlayMode = StreamAutoPlayMode.MANUAL,
                streamAutoPlayNextEpisodeEnabled = true,
                streamAutoPlayNextEpisodeFallbackEnabled = true,
            ),
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )
        val selected = assertIs<NextEpisodeSelectionDecision.Selected>(fallbackOn)
        assertEquals(otherMatched, selected.candidates.first())

        val fallbackOff = evaluateNextEpisodeAutoPlay(
            groups = groups,
            isAnyLoading = false,
            timeoutElapsed = false,
            settings = PlayerSettingsUiState(
                streamAutoPlayMode = StreamAutoPlayMode.MANUAL,
                streamAutoPlayNextEpisodeEnabled = true,
                streamAutoPlayNextEpisodeFallbackEnabled = false,
            ),
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )
        assertIs<NextEpisodeSelectionDecision.Unavailable>(fallbackOff)
    }

    @Test
    fun `timeout while target addon stuck allows fallback when enabled and prevents hang`() {
        val reference = NextEpisodeSourceReference(
            addonId = addonAId,
            addonName = "AddonA",
            stream = directStream(addonAId, "AddonA", "1080p HEVC"),
        )
        val fallbackBest = directStream(addonBId, "AddonB", "1080p HEVC", url = "https://b.example/1080.mkv")
        val groups = listOf(
            AddonStreamGroup("AddonA", addonAId, emptyList(), isLoading = true),
            AddonStreamGroup("AddonB", addonBId, listOf(fallbackBest), isLoading = false),
        )

        val timeoutWithFallback = evaluateNextEpisodeAutoPlay(
            groups = groups,
            isAnyLoading = true,
            timeoutElapsed = true,
            settings = PlayerSettingsUiState(
                streamAutoPlayMode = StreamAutoPlayMode.FIRST_STREAM,
                streamAutoPlayNextEpisodeEnabled = true,
                streamAutoPlayNextEpisodeFallbackEnabled = true,
            ),
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )
        val selected = assertIs<NextEpisodeSelectionDecision.Selected>(timeoutWithFallback)
        assertEquals(listOf(fallbackBest), selected.candidates)

        val timeoutWithoutFallback = evaluateNextEpisodeAutoPlay(
            groups = groups,
            isAnyLoading = true,
            timeoutElapsed = true,
            settings = PlayerSettingsUiState(
                streamAutoPlayMode = StreamAutoPlayMode.FIRST_STREAM,
                streamAutoPlayNextEpisodeEnabled = true,
                streamAutoPlayNextEpisodeFallbackEnabled = false,
            ),
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )
        assertIs<NextEpisodeSelectionDecision.Unavailable>(timeoutWithoutFallback)
    }

    @Test
    fun `regex mode prioritizes regex matches with highest spec similarity inside target addon`() {
        val reference = NextEpisodeSourceReference(
            addonId = addonAId,
            addonName = "AddonA",
            stream = directStream(addonAId, "AddonA", "1080p HEVC Vietsub"),
        )
        val nonRegexExactSpec = directStream(addonAId, "AddonA", "1080p HEVC Vietsub", url = "https://a.example/standard.mkv")
        val regexWorseSpec = directStream(addonAId, "AddonA", "VIP 720p Thuyết minh", url = "https://a.example/vip-720.mkv")
        val regexBestSpec = directStream(addonAId, "AddonA", "VIP 1080p HEVC Vietsub", url = "https://a.example/vip-1080.mkv")

        val decision = evaluateNextEpisodeAutoPlay(
            groups = listOf(
                AddonStreamGroup("AddonA", addonAId, listOf(nonRegexExactSpec, regexWorseSpec, regexBestSpec), isLoading = false),
            ),
            isAnyLoading = false,
            timeoutElapsed = false,
            settings = PlayerSettingsUiState(
                streamAutoPlayMode = StreamAutoPlayMode.REGEX_MATCH,
                streamAutoPlayRegex = "VIP",
                streamAutoPlaySource = StreamAutoPlaySource.ALL_SOURCES,
                streamAutoPlayNextEpisodeEnabled = true,
                streamAutoPlayNextEpisodeFallbackEnabled = false,
            ),
            sourceReference = reference,
            installedAddonNames = setOf("AddonA"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )

        val selected = assertIs<NextEpisodeSelectionDecision.Selected>(decision)
        assertEquals(regexBestSpec, selected.candidates.first())
    }

    @Test
    fun `wait timeout enforces slow-addon minimum for instant and bounded settings`() {
        assertEquals(NEXT_EPISODE_MIN_ADDON_WAIT_MS, nextEpisodeAddonWaitTimeoutMs(0))
        assertEquals(NEXT_EPISODE_MIN_ADDON_WAIT_MS, nextEpisodeAddonWaitTimeoutMs(3))
        assertEquals(NEXT_EPISODE_MIN_ADDON_WAIT_MS, nextEpisodeAddonWaitTimeoutMs(30))
        assertEquals(NEXT_EPISODE_MIN_ADDON_WAIT_MS, nextEpisodeAddonWaitTimeoutMs(60))
        assertEquals(NEXT_EPISODE_HARD_TIMEOUT_MS, nextEpisodeAddonWaitTimeoutMs(Int.MAX_VALUE))
    }

    @Test
    fun `waits for slow fallback addons even at instant timeout before picking mismatched fast addon`() {
        val addonCId = "addon:c:https://c.example/manifest.json"
        val reference = NextEpisodeSourceReference(
            addonId = addonAId,
            addonName = "AddonA",
            stream = directStream(addonAId, "AddonA", "1080p HEVC Vietsub"),
        )
        val settings = PlayerSettingsUiState(
            streamAutoPlayMode = StreamAutoPlayMode.MANUAL,
            streamAutoPlayNextEpisodeEnabled = true,
            streamAutoPlayNextEpisodeFallbackEnabled = true,
            streamAutoPlayTimeoutSeconds = 0,
        )
        val fastBad = directStream(addonBId, "AddonB", "480p Thuyết minh", url = "https://b.example/480.mkv")
        val slowMatch = directStream(addonCId, "AddonC", "1080p HEVC Vietsub", url = "https://c.example/1080.mkv")

        val whileSlowAddonLoading = evaluateNextEpisodeAutoPlay(
            groups = listOf(
                AddonStreamGroup("AddonA", addonAId, emptyList(), isLoading = false),
                AddonStreamGroup("AddonB", addonBId, listOf(fastBad), isLoading = false),
                AddonStreamGroup("AddonC", addonCId, emptyList(), isLoading = true),
            ),
            isAnyLoading = true,
            timeoutElapsed = false,
            settings = settings,
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB", "AddonC"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )
        assertIs<NextEpisodeSelectionDecision.Waiting>(whileSlowAddonLoading)

        val afterSlowAddonLoaded = evaluateNextEpisodeAutoPlay(
            groups = listOf(
                AddonStreamGroup("AddonA", addonAId, emptyList(), isLoading = false),
                AddonStreamGroup("AddonB", addonBId, listOf(fastBad), isLoading = false),
                AddonStreamGroup("AddonC", addonCId, listOf(slowMatch), isLoading = false),
            ),
            isAnyLoading = false,
            timeoutElapsed = false,
            settings = settings,
            sourceReference = reference,
            installedAddonNames = setOf("AddonA", "AddonB", "AddonC"),
            debridEnabled = false,
            activeResolverProviderId = null,
        )
        val selected = assertIs<NextEpisodeSelectionDecision.Selected>(afterSlowAddonLoaded)
        assertEquals(slowMatch, selected.candidates.first())
    }

    @Test
    fun `resolves unique addon by name when cached addonId differs while keeping distinct multi-instance ids`() {
        val instanceA1 = AddonStreamGroup("Torrentio", "addon:torrentio:https://a.example/manifest.json", emptyList(), isLoading = false)
        val instanceA2 = AddonStreamGroup("Torrentio", "addon:torrentio:https://b.example/manifest.json", emptyList(), isLoading = false)
        val multiRef = NextEpisodeSourceReference(addonId = instanceA1.addonId, addonName = "Torrentio")
        assertEquals(listOf(instanceA1), NextEpisodeSourceMatcher.resolveTargetGroups(listOf(instanceA1, instanceA2), multiRef))

        val renamedSingleGroup = AddonStreamGroup("Rophim", "addon:rophim:https://new.example/manifest.json", emptyList(), isLoading = true)
        val legacyRef = NextEpisodeSourceReference(addonId = "rophim-legacy", addonName = "Rophim")
        assertEquals(listOf(renamedSingleGroup), NextEpisodeSourceMatcher.resolveTargetGroups(listOf(instanceA1, renamedSingleGroup), legacyRef))
    }

    @Test
    fun `preload starts 10 minutes earlier than next-episode threshold across modes`() {
        val twentyFourMinMs = 24 * 60_000L
        val settingsPercent = PlayerSettingsUiState(
            preloadNextEpisodeSources = true,
            nextEpisodeThresholdMode = NextEpisodeThresholdMode.PERCENTAGE,
            nextEpisodeThresholdPercent = 99f,
        )
        // 99% of 24m is ~23m45.6s; 10 minutes earlier is ~13m45.6s.
        assertFalse(shouldTriggerNextEpisodePreload(13 * 60_000L, twentyFourMinMs, emptyList(), settingsPercent))
        assertTrue(shouldTriggerNextEpisodePreload(14 * 60_000L, twentyFourMinMs, emptyList(), settingsPercent))

        val settingsMinutes = PlayerSettingsUiState(
            preloadNextEpisodeSources = true,
            nextEpisodeThresholdMode = NextEpisodeThresholdMode.MINUTES_BEFORE_END,
            nextEpisodeThresholdMinutesBeforeEnd = 2f,
        )
        // Card shows 2m before end (at 22m); 10 minutes earlier is 12m (12m before end).
        assertFalse(shouldTriggerNextEpisodePreload(11 * 60_000L, twentyFourMinMs, emptyList(), settingsMinutes))
        assertTrue(shouldTriggerNextEpisodePreload(12 * 60_000L, twentyFourMinMs, emptyList(), settingsMinutes))

        // Disabled preload or short error clips never trigger preload.
        assertFalse(
            shouldTriggerNextEpisodePreload(
                positionMs = 14 * 60_000L,
                durationMs = twentyFourMinMs,
                skipIntervals = emptyList(),
                settings = settingsPercent.copy(preloadNextEpisodeSources = false),
            ),
        )
        assertFalse(shouldTriggerNextEpisodePreload(30_000L, 60_000L, emptyList(), settingsPercent))
    }

    @Test
    fun `preload starts 10 minutes before post-credits skip button`() {
        val fiftyMinMs = 50 * 60_000L
        val settings = PlayerSettingsUiState(
            preloadNextEpisodeSources = true,
            nextEpisodeThresholdMode = NextEpisodeThresholdMode.MINUTES_BEFORE_END,
            nextEpisodeThresholdMinutesBeforeEnd = 2f,
        )
        // Outro at 35m followed by post-credits scene -> post-credits skip starts at 35m; preload starts at 25m.
        val skipIntervals = listOf(
            SkipInterval(startTime = 2_100.0, endTime = 2_220.0, type = "outro", provider = "introdb"),
            SkipInterval(startTime = 2_225.0, endTime = 2_940.0, type = "post-credits", provider = "introdb"),
        )

        assertFalse(shouldTriggerNextEpisodePreload(24 * 60_000L, fiftyMinMs, skipIntervals, settings))
        assertTrue(shouldTriggerNextEpisodePreload(25 * 60_000L, fiftyMinMs, skipIntervals, settings))
    }

    private fun directStream(
        addonId: String,
        addonName: String,
        name: String,
        url: String = "https://example.com/default.mkv",
        bingeGroup: String? = null,
    ): StreamItem = StreamItem(
        name = name,
        url = url,
        addonName = addonName,
        addonId = addonId,
        behaviorHints = StreamBehaviorHints(bingeGroup = bingeGroup),
    )
}
