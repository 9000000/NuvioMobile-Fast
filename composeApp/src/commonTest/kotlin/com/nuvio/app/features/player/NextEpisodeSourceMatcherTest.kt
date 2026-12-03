package com.nuvio.app.features.player

import com.nuvio.app.features.player.NextEpisodeSourceMatcher.matchesReferenceAddon
import com.nuvio.app.features.streams.AddonStreamGroup
import com.nuvio.app.features.streams.StreamAutoPlayMode
import com.nuvio.app.features.streams.StreamAutoPlaySource
import com.nuvio.app.features.streams.StreamBadge
import com.nuvio.app.features.streams.StreamBehaviorHints
import com.nuvio.app.features.streams.StreamClientResolve
import com.nuvio.app.features.streams.StreamClientResolveParsed
import com.nuvio.app.features.streams.StreamClientResolveRaw
import com.nuvio.app.features.streams.StreamClientResolveStream
import com.nuvio.app.features.streams.StreamItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NextEpisodeSourceMatcherTest {

    @Test
    fun `matches exact addon instance id instead of conflating two instances with same name`() {
        val instanceA = "addon:torrentio:https://torrentio-a.example/manifest.json"
        val instanceB = "addon:torrentio:https://torrentio-b.example/manifest.json"
        val reference = NextEpisodeSourceReference(
            addonId = instanceA,
            addonName = "Torrentio",
            stream = stream(
                addonId = instanceA,
                addonName = "Torrentio",
                name = "1080p HEVC",
                bingeGroup = "shared-binge",
            ),
        )

        val groupB = AddonStreamGroup("Torrentio", instanceB, emptyList(), isLoading = false)
        val groupA = AddonStreamGroup("Torrentio", instanceA, emptyList(), isLoading = false)

        assertFalse(groupB.matchesReferenceAddon(reference))
        assertTrue(groupA.matchesReferenceAddon(reference))
    }

    @Test
    fun `same addon without bingeGroup selects stream matching technical specs and audio`() {
        val addonId = "addon:mediafusion:https://mf.example/manifest.json"
        val oldStream = stream(
            addonId = addonId,
            addonName = "MediaFusion",
            name = "MediaFusion 1080p HDR10",
            description = "Show.S01E01.1080p.WEB-DL.HEVC.DDP5.1.Atmos-NTb.mkv\nEnglish • 2.4 GB",
            videoSize = 2_400_000_000L,
        )
        val wrong4kDv = stream(
            addonId = addonId,
            addonName = "MediaFusion",
            name = "MediaFusion 4K DV Remux",
            description = "Show.S01E02.2160p.BluRay.REMUX.DV.TrueHD.7.1.HEVC-FraMeSToR.mkv\nEnglish • 18.0 GB",
            url = "https://example.com/e2-4k.mkv",
            videoSize = 18_000_000_000L,
        )
        val wrongCodecSdr = stream(
            addonId = addonId,
            addonName = "MediaFusion",
            name = "MediaFusion 720p",
            description = "Show.S01E02.720p.HDTV.x264.AAC.2.0-OTHER.mkv\nEnglish • 600 MB",
            url = "https://example.com/e2-720.mkv",
            videoSize = 600_000_000L,
        )
        val matchingSpec = stream(
            addonId = addonId,
            addonName = "MediaFusion",
            name = "MediaFusion 1080p HDR10",
            description = "Show.S01E02.1080p.WEB-DL.HEVC.DDP5.1.Atmos-NTb.mkv\nEnglish • 2.5 GB",
            url = "https://example.com/e2-match.mkv",
            videoSize = 2_500_000_000L,
        )

        val ranked = NextEpisodeSourceMatcher.rankSameAddonCandidates(
            streams = listOf(wrong4kDv, wrongCodecSdr, matchingSpec),
            reference = NextEpisodeSourceReference(
                addonId = addonId,
                addonName = "MediaFusion",
                stream = oldStream,
                currentSeason = 1,
                currentEpisode = 1,
                nextSeason = 1,
                nextEpisode = 2,
            ),
            mode = StreamAutoPlayMode.MANUAL,
            regexPattern = "",
            debridEnabled = false,
            activeResolverProviderId = null,
        )

        assertEquals(matchingSpec, ranked.first())
    }

    @Test
    fun `vietnamese localization variant and server template win over different audio version`() {
        val addonId = "addon:rophim:https://rophim.example/manifest.json"
        val oldStream = stream(
            addonId = addonId,
            addonName = "Rophim",
            name = "Server VIP #1 • Tập 1 • 1080p Vietsub",
            description = "WEB-DL x264 AAC 2.0",
            sourceName = "VIP #1",
        )
        val thuyetMinh = stream(
            addonId = addonId,
            addonName = "Rophim",
            name = "Server VIP #1 • Tập 2 • 1080p Thuyết minh",
            description = "WEB-DL HEVC AAC 2.0",
            sourceName = "VIP #2",
            url = "https://example.com/tm.m3u8",
        )
        val sameVietsub = stream(
            addonId = addonId,
            addonName = "Rophim",
            name = "Server VIP #1 • Tập 2 • 1080p Vietsub",
            description = "WEB-DL x264 AAC 2.0",
            sourceName = "VIP #1",
            url = "https://example.com/vietsub.m3u8",
        )

        val ranked = NextEpisodeSourceMatcher.rankSameAddonCandidates(
            streams = listOf(thuyetMinh, sameVietsub),
            reference = NextEpisodeSourceReference(
                addonId = addonId,
                addonName = "Rophim",
                stream = oldStream,
                currentSeason = 1,
                currentEpisode = 1,
                nextSeason = 1,
                nextEpisode = 2,
            ),
            mode = StreamAutoPlayMode.FIRST_STREAM,
            regexPattern = "",
            debridEnabled = false,
            activeResolverProviderId = null,
        )

        assertEquals(sameVietsub, ranked.first())
    }

    @Test
    fun `expected next episode filename and release group disambiguate identical bingeGroups`() {
        val addonId = "addon:torrentio:https://torrentio.example/manifest.json"
        val oldStream = stream(
            addonId = addonId,
            addonName = "Torrentio",
            name = "Torrentio 1080p",
            description = "Anime.S02E03.1080p.WEB-DL.H264-EraiRaws.mkv",
            filename = "Anime.S02E03.1080p.WEB-DL.H264-EraiRaws.mkv",
            bingeGroup = "torrentio-group",
        )
        val wrongGroup = stream(
            addonId = addonId,
            addonName = "Torrentio",
            name = "Torrentio 1080p",
            description = "Anime.S02E04.1080p.WEB-DL.H264-SubsPlease.mkv",
            filename = "Anime.S02E04.1080p.WEB-DL.H264-SubsPlease.mkv",
            bingeGroup = "torrentio-group",
            url = "https://example.com/subsplease.mkv",
        )
        val matchingRelease = stream(
            addonId = addonId,
            addonName = "Torrentio",
            name = "Torrentio 1080p",
            description = "Anime.S02E04.1080p.WEB-DL.H264-EraiRaws.mkv",
            filename = "Anime.S02E04.1080p.WEB-DL.H264-EraiRaws.mkv",
            bingeGroup = "torrentio-group",
            url = "https://example.com/erairaws.mkv",
        )

        val ranked = NextEpisodeSourceMatcher.rankSameAddonCandidates(
            streams = listOf(wrongGroup, matchingRelease),
            reference = NextEpisodeSourceReference(
                addonId = addonId,
                addonName = "Torrentio",
                stream = oldStream,
                sourceFilename = oldStream.behaviorHints.filename,
                bingeGroup = "torrentio-group",
                currentSeason = 2,
                currentEpisode = 3,
                nextSeason = 2,
                nextEpisode = 4,
            ),
            mode = StreamAutoPlayMode.FIRST_STREAM,
            regexPattern = "",
            debridEnabled = false,
            activeResolverProviderId = null,
        )

        assertEquals(matchingRelease, ranked.first())
    }

    @Test
    fun `decoder mediaInfo fills missing resolution and codec when source label is generic`() {
        val addonId = "addon:generic:https://generic.example/manifest.json"
        val oldStream = stream(
            addonId = addonId,
            addonName = "GenericAddon",
            name = "Stream Link",
            description = null,
        )
        val sdStream = stream(
            addonId = addonId,
            addonName = "GenericAddon",
            name = "Link 480p x264",
            url = "https://example.com/480p.mp4",
        )
        val fhdHevcStream = stream(
            addonId = addonId,
            addonName = "GenericAddon",
            name = "Link 1080p HEVC",
            url = "https://example.com/1080p.mp4",
        )

        val ranked = NextEpisodeSourceMatcher.rankSameAddonCandidates(
            streams = listOf(sdStream, fhdHevcStream),
            reference = NextEpisodeSourceReference(
                addonId = addonId,
                addonName = "GenericAddon",
                stream = oldStream,
                mediaInfo = PlayerMediaInfo(
                    videoWidth = 1920,
                    videoHeight = 1080,
                    videoCodec = "HEVC",
                ),
            ),
            mode = StreamAutoPlayMode.FIRST_STREAM,
            regexPattern = "",
            debridEnabled = false,
            activeResolverProviderId = null,
        )

        assertEquals(fhdHevcStream, ranked.first())
    }

    @Test
    fun `cross addon fallback ranks closest matching specs first instead of blind first stream`() {
        val addonA = "addon:a:https://a.example/manifest.json"
        val addonB = "addon:b:https://b.example/manifest.json"
        val oldStream = stream(
            addonId = addonA,
            addonName = "AddonA",
            name = "1080p WEB-DL H264",
            description = "AAC 2.0 • Vietsub",
            badges = listOf(StreamBadge(name = "1080p"), StreamBadge(name = "Vietsub")),
        )
        val firstDifferent = stream(
            addonId = addonB,
            addonName = "AddonB",
            name = "2160p BluRay DV",
            description = "TrueHD Atmos 7.1 • Engsub",
            badges = listOf(StreamBadge(name = "4K"), StreamBadge(name = "DV")),
            url = "https://b.example/4k.mkv",
        )
        val secondMatching = stream(
            addonId = addonB,
            addonName = "AddonB",
            name = "1080p WEB-DL x264",
            description = "AAC 2.0 • Vietsub",
            badges = listOf(StreamBadge(name = "1080p"), StreamBadge(name = "Vietsub")),
            url = "https://b.example/1080p.mkv",
        )

        val ranked = NextEpisodeSourceMatcher.rankFallbackCandidates(
            streams = listOf(firstDifferent, secondMatching),
            reference = NextEpisodeSourceReference(
                addonId = addonA,
                addonName = "AddonA",
                stream = oldStream,
            ),
            mode = StreamAutoPlayMode.FIRST_STREAM,
            regexPattern = "",
            source = StreamAutoPlaySource.ALL_SOURCES,
            installedAddonNames = setOf("AddonA", "AddonB"),
            selectedAddons = emptySet(),
            selectedPlugins = emptySet(),
            debridEnabled = false,
            activeResolverProviderId = null,
        )

        assertEquals(secondMatching, ranked.first())
    }

    @Test
    fun `structured clientResolve parsed specs contribute to similarity score`() {
        val addonId = "addon:aio:https://aio.example/manifest.json"
        val oldStream = stream(
            addonId = addonId,
            addonName = "AIOStreams",
            name = "Result 1",
            parsed = StreamClientResolveParsed(
                resolution = "1080p",
                quality = "WEB-DL",
                codec = "HEVC",
                hdr = listOf("HDR10"),
                audio = listOf("DD+"),
                channels = listOf("5.1"),
                group = "FLUX",
            ),
        )
        val mismatchedParsed = stream(
            addonId = addonId,
            addonName = "AIOStreams",
            name = "Result A",
            url = "https://example.com/a.mkv",
            parsed = StreamClientResolveParsed(
                resolution = "2160p",
                quality = "REMUX",
                codec = "AVC",
                group = "OTHER",
            ),
        )
        val matchedParsed = stream(
            addonId = addonId,
            addonName = "AIOStreams",
            name = "Result B",
            url = "https://example.com/b.mkv",
            parsed = StreamClientResolveParsed(
                resolution = "1080p",
                quality = "WEB-DL",
                codec = "HEVC",
                hdr = listOf("HDR10"),
                audio = listOf("DD+"),
                channels = listOf("5.1"),
                group = "FLUX",
            ),
        )

        val ranked = NextEpisodeSourceMatcher.rankSameAddonCandidates(
            streams = listOf(mismatchedParsed, matchedParsed),
            reference = NextEpisodeSourceReference(
                addonId = addonId,
                addonName = "AIOStreams",
                stream = oldStream,
            ),
            mode = StreamAutoPlayMode.FIRST_STREAM,
            regexPattern = "",
            debridEnabled = false,
            activeResolverProviderId = null,
        )

        assertEquals(matchedParsed, ranked.first())
    }

    private fun stream(
        addonId: String,
        addonName: String,
        name: String,
        description: String? = null,
        url: String? = "https://example.com/stream.mkv",
        filename: String? = null,
        bingeGroup: String? = null,
        sourceName: String? = null,
        videoSize: Long? = null,
        badges: List<StreamBadge> = emptyList(),
        parsed: StreamClientResolveParsed? = null,
    ): StreamItem = StreamItem(
        name = name,
        description = description,
        url = url,
        sourceName = sourceName,
        addonName = addonName,
        addonId = addonId,
        badges = badges,
        clientResolve = parsed?.let {
            StreamClientResolve(
                stream = StreamClientResolveStream(
                    raw = StreamClientResolveRaw(parsed = it),
                ),
            )
        },
        behaviorHints = StreamBehaviorHints(
            bingeGroup = bingeGroup,
            filename = filename,
            videoSize = videoSize,
        ),
    )
}
