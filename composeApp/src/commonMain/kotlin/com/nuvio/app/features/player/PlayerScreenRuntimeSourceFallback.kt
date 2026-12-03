package com.nuvio.app.features.player

import co.touchlab.kermit.Logger
import com.nuvio.app.features.addons.AddonRepository
import com.nuvio.app.features.addons.enabledAddons
import com.nuvio.app.features.debrid.DebridSettingsRepository
import com.nuvio.app.features.debrid.DirectDebridPlayableResult
import com.nuvio.app.features.debrid.DirectDebridPlaybackResolver
import com.nuvio.app.features.player.NextEpisodeSourceMatcher.matchesReferenceAddon
import com.nuvio.app.features.streams.AddonStreamGroup
import com.nuvio.app.features.streams.StreamAutoPlayMode
import com.nuvio.app.features.streams.StreamAutoPlaySelector
import com.nuvio.app.features.streams.StreamAutoPlaySelector.isPendingDebridAutoPlay
import com.nuvio.app.core.ui.NuvioToastController
import com.nuvio.app.features.streams.StreamItem
import com.nuvio.app.features.streams.StreamsUiState
import com.nuvio.app.features.usenet.UsenetPlayback
import com.nuvio.app.isIos
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SOURCE_FALLBACK_POLL_COUNT = 180
private const val SOURCE_FALLBACK_POLL_INTERVAL_MS = 500L

private val log = Logger.withTag("PlayerSourceFallback")

/**
 * Plays [stream] at [url] in place of the current source. Before playback has started the
 * pending resume position is kept, otherwise playback continues from the current position.
 */
internal fun PlayerScreenRuntime.playReplacementSource(stream: StreamItem, url: String, videoId: String) {
    if (playerSettingsUiState.streamReuseLastLinkEnabled) {
        saveDirectStreamForReuse(stream, url, videoId, activeSeasonNumber, activeEpisodeNumber)
    }
    if (activeSourceUrl == autoSelectedSourceUrl) autoSelectedSourceUrl = url
    if (initialLoadCompleted) {
        activeInitialPositionMs = playbackSnapshot.positionMs.coerceAtLeast(0L)
        activeInitialProgressFraction = null
    }
    flushWatchProgress()
    stopActiveP2pStream()
    // A newer engine session has already replaced it; otherwise the source it played is left.
    UsenetPlayback.release(activeSourceUrl)
    externalSubtitles = stream.externalSubtitles
    activeSourceUrl = url
    activeSourceAudioUrl = null
    activeSourceHeaders = sanitizePlaybackHeaders(stream.behaviorHints.proxyHeaders?.request)
    activeSourceResponseHeaders = sanitizePlaybackResponseHeaders(stream.behaviorHints.proxyHeaders?.response)
    activeStreamType = stream.streamType
    activeSourceIdentityKey = stream.playerSourceIdentityKey() ?: activeSourceIdentityKey
    activeSourceFilename = stream.behaviorHints.filename
    activeStreamTitle = stream.streamLabel
    activeStreamSubtitle = stream.streamSubtitle
    activeStreamFilename = streamPlaybackFilename(stream, url)
    activeProviderName = stream.addonName
    activeProviderAddonId = stream.addonId
    activeStream = stream
    currentStreamBingeGroup = stream.behaviorHints.bingeGroup
    activeSubtitleExtras = SubtitleRequestExtras.from(stream.behaviorHints, url)
    currentStreamFilename = stream.behaviorHints.filename
    currentStreamInfoHash = stream.infoHash
    showSourcesPanel = false
    controlsVisible = true
}

/** Shows [message] as the playback error unless the next matching source is tried instead. */
internal fun PlayerScreenRuntime.showErrorUnlessSourceFallback(message: String?) {
    if (tryNextUsenetReleaseAfterError(message)) return
    if (tryFallbackToNextSourceAfterError(message)) return
    errorMessage = message
    controlsVisible = !playerControlsLocked
}

/**
 * When the engine gave up on the Usenet release playing now, plays the next release of its
 * automatic Usenet fallback, from the current position. It applies to releases the user picked
 * too, and only while Automatic Usenet fallback is on.
 *
 * Returns `true` when a fallback was started and the error must not be shown yet.
 */
internal fun PlayerScreenRuntime.tryNextUsenetReleaseAfterError(message: String?): Boolean {
    if (usenetFallbackJob?.isActive == true) return true
    val failedUrl = activeSourceUrl
    if (!UsenetPlayback.failedForGood(failedUrl)) return false
    val session = usenetFallbackSession?.takeIf { it.ownsPlayback(failedUrl) }
        ?: UsenetPlayback.takeFallback(failedUrl)?.also { usenetFallbackSession = it }
        ?: return false
    if (!session.canFallbackFrom(failedUrl)) return false
    val videoId = activeVideoId ?: return false
    val season = activeSeasonNumber
    val episode = activeEpisodeNumber
    session.playbackFailed()
    errorMessage = null

    usenetFallbackJob = scope.launch {
        val next = session.resolveNext { candidate, attempt ->
            NuvioToastController.show(UsenetPlayback.nextReleaseMessage(attempt, session.lastFailureReason))
            UsenetPlayback.prepare(candidate, season, episode)
        }
        // The user switched source or left meanwhile; that choice wins.
        if (activeSourceUrl != failedUrl || usenetFallbackSession !== session) return@launch
        val url = next?.playableDirectUrl
        if (next == null || url.isNullOrBlank()) {
            errorMessage = UsenetPlayback.exhaustedMessage(session, otherwise = message)
            controlsVisible = !playerControlsLocked
            return@launch
        }
        log.i { "Usenet release failed, falling back to the next release from ${next.addonName}" }
        playReplacementSource(next, url, videoId)
    }
    return true
}

/**
 * When the auto-selected source fails before playback starts, quietly plays the next source that
 * auto source selection would pick, up to the configured number of further sources. It never
 * applies to a source the user picked, and it excludes the engine switch on error.
 *
 * Returns `true` when a fallback was started and the error must not be shown yet.
 */
internal fun PlayerScreenRuntime.tryFallbackToNextSourceAfterError(message: String?): Boolean {
    if (sourceFallbackJob?.isActive == true) return true
    val settings = playerSettingsUiState
    val allowNextEpisodeStartupFallback = activeNextEpisodeReference != null &&
        settings.streamAutoPlayNextEpisodeFallbackEnabled
    if (!settings.streamAutoPlayFallbackActive && !allowNextEpisodeStartupFallback) return false
    if (!isIos && settings.autoSwitchPlaybackEngineOnError) return false
    if (initialLoadCompleted) return false
    val failedUrl = activeSourceUrl
    if (failedUrl.isBlank() || failedUrl != autoSelectedSourceUrl) return false
    if (sourceFallbackAttempts >= settings.streamAutoPlayFallbackMaxSources) return false
    val videoId = activeVideoId ?: return false

    activeStream?.playerSourceIdentityKey()?.let(sourceFallbackTriedKeys::add)
    val failedInfoHash = activeStream?.p2pInfoHash ?: currentStreamInfoHash
    val failedAddonId = activeProviderAddonId
    val season = activeSeasonNumber
    val episode = activeEpisodeNumber
    val fallbackReference = activeNextEpisodeReference
    errorMessage = null

    sourceFallbackJob = scope.launch {
        try {
            // Joins the shared source search, so results the stream screen already found are reused.
            PlayerStreamsRepository.loadSources(
                type = contentType ?: parentMetaType,
                parentMetaId = parentMetaId,
                videoId = videoId,
                season = season,
                episode = episode,
            )
            var polls = 0
            while (sourceFallbackAttempts < playerSettingsUiState.streamAutoPlayFallbackMaxSources) {
                val state = PlayerStreamsRepository.sourceState.value
                val step = evaluateSourceFallbackStep(
                    state = state,
                    settings = playerSettingsUiState,
                    triedKeys = sourceFallbackTriedKeys,
                    failedAddonId = failedAddonId,
                    failedInfoHash = failedInfoHash,
                    timedOut = polls >= SOURCE_FALLBACK_POLL_COUNT,
                    reference = fallbackReference,
                )
                val next = when (step) {
                    SourceFallbackStep.Waiting -> {
                        delay(SOURCE_FALLBACK_POLL_INTERVAL_MS)
                        polls++
                        continue
                    }
                    SourceFallbackStep.Exhausted -> break
                    is SourceFallbackStep.Candidate -> step.stream
                }
                next.playerSourceIdentityKey()?.let(sourceFallbackTriedKeys::add)
                sourceFallbackAttempts++

                val playable = if (next.needsUsenetPreparation) {
                    try {
                        UsenetPlayback.prepare(next, season, episode)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        // The engine remembered a release that cannot play; the next one is tried.
                        null
                    }
                } else {
                    when (val resolved = DirectDebridPlaybackResolver.resolveToPlayableStream(next, season, episode)) {
                        is DirectDebridPlayableResult.Success -> resolved.stream
                        else -> null
                    }
                }
                val url = playable?.playableDirectUrl
                if (playable == null || url.isNullOrBlank() || url == failedUrl) {
                    log.d { "Fallback source from ${next.addonName} has no playable link, trying the next one" }
                    continue
                }
                log.i { "Source failed to start, falling back to ${playable.streamLabel} from ${playable.addonName}" }
                playReplacementSource(playable, url, videoId)
                return@launch
            }
        } finally {
            PlayerStreamsRepository.stopSourcesLoading()
        }
        // The last source that failed may have been saved for reuse.
        removeFailedStreamFromCache()
        errorMessage = message
        controlsVisible = !playerControlsLocked
    }
    return true
}

internal sealed interface SourceFallbackStep {
    data object Waiting : SourceFallbackStep
    data object Exhausted : SourceFallbackStep
    data class Candidate(val stream: StreamItem) : SourceFallbackStep
}

/**
 * Evaluates the next step during startup fallback using group loading flags so slow addons
 * (active or fallback) are given time to finish loading before falling back or aborting.
 */
internal fun evaluateSourceFallbackStep(
    state: StreamsUiState,
    settings: PlayerSettingsUiState,
    triedKeys: Set<String>,
    failedAddonId: String?,
    failedInfoHash: String?,
    timedOut: Boolean,
    installedAddonNames: Set<String> = AddonRepository.uiState.value.addons.enabledAddons().map { it.displayTitle }.toSet() +
        UsenetPlayback.autoPlayAddonNames(),
    debridEnabled: Boolean = DebridSettingsRepository.snapshot().canResolvePlayableLinks,
    activeResolverProviderId: String? = DebridSettingsRepository.snapshot().activeResolverProviderId,
    reference: NextEpisodeSourceReference? = null,
): SourceFallbackStep {
    val searchDone = state.emptyStateReason != null || (!state.isAnyLoading && state.groups.isNotEmpty())
    if (reference == null) {
        val candidate = nextSourceFallbackCandidate(
            streams = state.groups.flatMap { it.streams },
            settings = settings,
            triedKeys = triedKeys,
            failedAddonId = failedAddonId,
            failedInfoHash = failedInfoHash,
            installedAddonNames = installedAddonNames,
            debridEnabled = debridEnabled,
            activeResolverProviderId = activeResolverProviderId,
            reference = null,
        )
        return when {
            candidate != null -> SourceFallbackStep.Candidate(candidate)
            searchDone || timedOut -> SourceFallbackStep.Exhausted
            else -> SourceFallbackStep.Waiting
        }
    }

    val effectiveMode = if (settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL) {
        StreamAutoPlayMode.FIRST_STREAM
    } else {
        settings.streamAutoPlayMode
    }
    if (reference.hasProviderIdentity) {
        val targetGroups = NextEpisodeSourceMatcher.resolveTargetGroups(state.groups, reference)
        val targetStreams = targetGroups.flatMap { it.streams }
        val targetStillLoading = targetGroups.any { it.isLoading }
        val targetHasPendingDebrid = targetStreams.any {
            it.isPendingDebridAutoPlay(debridEnabled, activeResolverProviderId)
        }
        if ((targetStillLoading || targetHasPendingDebrid || (targetGroups.isEmpty() && state.isAnyLoading)) && !timedOut) {
            return SourceFallbackStep.Waiting
        }
        val untriedSameAddon = filterUntriedStreams(targetStreams, triedKeys, failedAddonId, failedInfoHash)
        val sameAddonMatch = NextEpisodeSourceMatcher.rankSameAddonCandidates(
            streams = untriedSameAddon,
            reference = reference,
            mode = effectiveMode,
            regexPattern = settings.streamAutoPlayRegex,
            debridEnabled = debridEnabled,
            activeResolverProviderId = activeResolverProviderId,
        ).firstOrNull()
        if (sameAddonMatch != null) return SourceFallbackStep.Candidate(sameAddonMatch)

        if (!settings.streamAutoPlayNextEpisodeFallbackEnabled) {
            return SourceFallbackStep.Exhausted
        }
        if (!searchDone && !timedOut) {
            return SourceFallbackStep.Waiting
        }
        val targetGroupSet = targetGroups.toHashSet()
        val otherAddonStreams = filterUntriedStreams(
            streams = state.groups.filterNot { it in targetGroupSet }.flatMap { it.streams },
            triedKeys = triedKeys,
            failedAddonId = failedAddonId,
            failedInfoHash = failedInfoHash,
        )
        val fallbackMatch = rankCrossAddonFallback(
            streams = otherAddonStreams,
            reference = reference,
            settings = settings,
            effectiveMode = effectiveMode,
            installedAddonNames = installedAddonNames,
            debridEnabled = debridEnabled,
            activeResolverProviderId = activeResolverProviderId,
        )
        return fallbackMatch?.let(SourceFallbackStep::Candidate) ?: SourceFallbackStep.Exhausted
    }

    if (!settings.streamAutoPlayNextEpisodeFallbackEnabled) return SourceFallbackStep.Exhausted
    if (!searchDone && !timedOut) return SourceFallbackStep.Waiting
    val untried = filterUntriedStreams(state.groups.flatMap { it.streams }, triedKeys, failedAddonId, failedInfoHash)
    val fallbackMatch = rankCrossAddonFallback(
        streams = untried,
        reference = reference,
        settings = settings,
        effectiveMode = effectiveMode,
        installedAddonNames = installedAddonNames,
        debridEnabled = debridEnabled,
        activeResolverProviderId = activeResolverProviderId,
    )
    return fallbackMatch?.let(SourceFallbackStep::Candidate) ?: SourceFallbackStep.Exhausted
}

private fun filterUntriedStreams(
    streams: List<StreamItem>,
    triedKeys: Set<String>,
    failedAddonId: String?,
    failedInfoHash: String?,
): List<StreamItem> = streams.filterNot { stream ->
    val key = stream.playerSourceIdentityKey()
    (key != null && key in triedKeys) ||
        (failedInfoHash != null && stream.addonId == failedAddonId &&
            stream.p2pInfoHash.equals(failedInfoHash, ignoreCase = true))
}

private fun rankCrossAddonFallback(
    streams: List<StreamItem>,
    reference: NextEpisodeSourceReference,
    settings: PlayerSettingsUiState,
    effectiveMode: StreamAutoPlayMode,
    installedAddonNames: Set<String>,
    debridEnabled: Boolean,
    activeResolverProviderId: String?,
): StreamItem? = NextEpisodeSourceMatcher.rankFallbackCandidates(
    streams = streams,
    reference = reference,
    mode = effectiveMode,
    regexPattern = if (settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL) "" else settings.streamAutoPlayRegex,
    source = if (settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL) {
        com.nuvio.app.features.streams.StreamAutoPlaySource.ALL_SOURCES
    } else {
        settings.streamAutoPlaySource
    },
    installedAddonNames = installedAddonNames,
    selectedAddons = if (settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL) emptySet() else settings.streamAutoPlaySelectedAddons,
    selectedPlugins = if (settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL) emptySet() else settings.streamAutoPlaySelectedPlugins,
    debridEnabled = debridEnabled,
    activeResolverProviderId = activeResolverProviderId,
).firstOrNull()

/**
 * The best stream auto source selection would pick from [streams], leaving out the sources
 * already tried and other copies of the torrent that failed.
 */
internal fun nextSourceFallbackCandidate(
    streams: List<StreamItem>,
    settings: PlayerSettingsUiState,
    triedKeys: Set<String>,
    failedAddonId: String?,
    failedInfoHash: String?,
    installedAddonNames: Set<String> = AddonRepository.uiState.value.addons.enabledAddons().map { it.displayTitle }.toSet() +
        UsenetPlayback.autoPlayAddonNames(),
    debridEnabled: Boolean = DebridSettingsRepository.snapshot().canResolvePlayableLinks,
    activeResolverProviderId: String? = DebridSettingsRepository.snapshot().activeResolverProviderId,
    reference: NextEpisodeSourceReference? = null,
): StreamItem? {
    val untried = filterUntriedStreams(streams, triedKeys, failedAddonId, failedInfoHash)
    if (reference != null) {
        val effectiveMode = if (settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL) {
            StreamAutoPlayMode.FIRST_STREAM
        } else {
            settings.streamAutoPlayMode
        }
        if (reference.hasProviderIdentity) {
            val sameAddonStreams = untried.filter { it.matchesReferenceAddon(reference) }
            val sameAddonMatch = NextEpisodeSourceMatcher.rankSameAddonCandidates(
                streams = sameAddonStreams,
                reference = reference,
                mode = effectiveMode,
                regexPattern = settings.streamAutoPlayRegex,
                debridEnabled = debridEnabled,
                activeResolverProviderId = activeResolverProviderId,
            ).firstOrNull()
            if (sameAddonMatch != null) return sameAddonMatch
        }
        if (!settings.streamAutoPlayNextEpisodeFallbackEnabled) return null
        val otherAddonStreams = if (reference.hasProviderIdentity) {
            untried.filterNot { it.matchesReferenceAddon(reference) }
        } else {
            untried
        }
        return rankCrossAddonFallback(
            streams = otherAddonStreams,
            reference = reference,
            settings = settings,
            effectiveMode = effectiveMode,
            installedAddonNames = installedAddonNames,
            debridEnabled = debridEnabled,
            activeResolverProviderId = activeResolverProviderId,
        )
    }
    return StreamAutoPlaySelector.evaluateAutoPlayStream(
        streams = untried,
        mode = settings.streamAutoPlayMode,
        regexPattern = settings.streamAutoPlayRegex,
        source = settings.streamAutoPlaySource,
        installedAddonNames = installedAddonNames,
        selectedAddons = settings.streamAutoPlaySelectedAddons,
        selectedPlugins = settings.streamAutoPlaySelectedPlugins,
        debridEnabled = debridEnabled,
        activeResolverProviderId = activeResolverProviderId,
    ).readyStreams.firstOrNull()
}
