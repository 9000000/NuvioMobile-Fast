package com.nuvio.app.features.player

import com.nuvio.app.core.ui.NuvioToastController
import com.nuvio.app.features.addons.AddonRepository
import com.nuvio.app.features.addons.enabledAddons
import com.nuvio.app.features.debrid.DebridSettingsRepository
import com.nuvio.app.features.debrid.DirectDebridPlayableResult
import com.nuvio.app.features.debrid.DirectDebridPlaybackResolver
import com.nuvio.app.features.debrid.toastMessage
import com.nuvio.app.features.details.MetaVideo
import com.nuvio.app.features.downloads.DownloadItem
import com.nuvio.app.features.downloads.DownloadsRepository
import com.nuvio.app.features.player.skip.NextEpisodeInfo
import com.nuvio.app.features.player.skip.PlayerNextEpisodeRules
import com.nuvio.app.features.player.skip.SkipInterval
import com.nuvio.app.features.streams.AddonStreamGroup
import com.nuvio.app.features.streams.StreamAutoPlayMode
import com.nuvio.app.features.streams.StreamAutoPlaySelector.isPendingDebridAutoPlay
import com.nuvio.app.features.streams.StreamAutoPlaySource
import com.nuvio.app.features.streams.StreamItem
import com.nuvio.app.features.usenet.UsenetPlayback
import com.nuvio.app.features.watching.domain.isShortPlaceholderDuration
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** How far ahead of the next-episode card or end of playback source preloading begins. */
internal const val NEXT_EPISODE_PRELOAD_LEAD_MS = 10 * 60 * 1_000L

/**
 * Minimum time to wait for loading addons on next-episode transitions.
 * Covers slow addons and plugins (HTTP/JS runtime timeouts up to 60s) plus
 * queued execution and debrid availability checks.
 */
internal const val NEXT_EPISODE_MIN_ADDON_WAIT_MS = 90_000L
private const val DEFAULT_FINAL_GRACE_WAIT_MS = 15_000L
private const val DEFAULT_NEXT_EPISODE_RESOLVE_RETRIES = 4

internal fun nextEpisodeAddonWaitTimeoutMs(timeoutSeconds: Int): Long {
    val configuredTimeoutMs = when {
        timeoutSeconds == Int.MAX_VALUE -> NEXT_EPISODE_HARD_TIMEOUT_MS
        timeoutSeconds > 0 -> timeoutSeconds.toLong() * 1_000L
        else -> 0L
    }
    return maxOf(configuredTimeoutMs, NEXT_EPISODE_MIN_ADDON_WAIT_MS)
}

internal sealed interface NextEpisodeSelectionDecision {
    data object Waiting : NextEpisodeSelectionDecision
    data class Selected(val candidates: List<StreamItem>) : NextEpisodeSelectionDecision
    data object Unavailable : NextEpisodeSelectionDecision
}

internal fun evaluateNextEpisodeAutoPlay(
    groups: List<AddonStreamGroup>,
    isAnyLoading: Boolean,
    timeoutElapsed: Boolean,
    settings: PlayerSettingsUiState,
    sourceReference: NextEpisodeSourceReference,
    installedAddonNames: Set<String>,
    debridEnabled: Boolean,
    activeResolverProviderId: String?,
): NextEpisodeSelectionDecision {
    if (groups.isEmpty() && isAnyLoading) return NextEpisodeSelectionDecision.Waiting

    val shouldAutoSelectInManualMode = settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL &&
        (settings.streamAutoPlayNextEpisodeEnabled || settings.streamAutoPlayPreferBingeGroup)
    if (settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL && !shouldAutoSelectInManualMode) {
        return NextEpisodeSelectionDecision.Unavailable
    }

    val allowCrossAddonFallback = if (settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL) {
        settings.streamAutoPlayNextEpisodeEnabled && settings.streamAutoPlayNextEpisodeFallbackEnabled
    } else {
        settings.streamAutoPlayNextEpisodeFallbackEnabled
    }
    val effectiveMode = if (shouldAutoSelectInManualMode) StreamAutoPlayMode.FIRST_STREAM else settings.streamAutoPlayMode
    val effectiveSource = if (shouldAutoSelectInManualMode) StreamAutoPlaySource.ALL_SOURCES else settings.streamAutoPlaySource
    val effectiveSelectedAddons = if (shouldAutoSelectInManualMode) emptySet() else settings.streamAutoPlaySelectedAddons
    val effectiveSelectedPlugins = if (shouldAutoSelectInManualMode) emptySet() else settings.streamAutoPlaySelectedPlugins
    val effectiveRegex = if (shouldAutoSelectInManualMode) "" else settings.streamAutoPlayRegex

    if (!sourceReference.hasProviderIdentity) {
        if (!timeoutElapsed && isAnyLoading) {
            return NextEpisodeSelectionDecision.Waiting
        }
        val candidates = NextEpisodeSourceMatcher.rankFallbackCandidates(
            streams = groups.flatMap { it.streams },
            reference = sourceReference,
            mode = effectiveMode,
            regexPattern = effectiveRegex,
            source = effectiveSource,
            installedAddonNames = installedAddonNames,
            selectedAddons = effectiveSelectedAddons,
            selectedPlugins = effectiveSelectedPlugins,
            debridEnabled = debridEnabled,
            activeResolverProviderId = activeResolverProviderId,
        )
        return when {
            candidates.isNotEmpty() -> NextEpisodeSelectionDecision.Selected(candidates)
            !isAnyLoading -> NextEpisodeSelectionDecision.Unavailable
            else -> NextEpisodeSelectionDecision.Waiting
        }
    }

    val targetGroups = NextEpisodeSourceMatcher.resolveTargetGroups(groups, sourceReference)
    val targetStreams = targetGroups.flatMap { it.streams }
    val targetStillLoading = targetGroups.any { it.isLoading }
    val targetHasPendingDebrid = targetStreams.any { it.isPendingDebridAutoPlay(debridEnabled, activeResolverProviderId) }

    // Never jump to another addon while the currently playing addon is still fetching, queued, or checking cache.
    if ((targetStillLoading || targetHasPendingDebrid || (targetGroups.isEmpty() && isAnyLoading)) && !timeoutElapsed) {
        return NextEpisodeSelectionDecision.Waiting
    }

    val sameAddonCandidates = NextEpisodeSourceMatcher.rankSameAddonCandidates(
        streams = targetStreams,
        reference = sourceReference,
        mode = effectiveMode,
        regexPattern = effectiveRegex,
        debridEnabled = debridEnabled,
        activeResolverProviderId = activeResolverProviderId,
    )

    val targetGroupSet = targetGroups.toHashSet()
    val otherStreams = groups
        .filterNot { it in targetGroupSet }
        .flatMap { it.streams }

    fun rankedFallback(): List<StreamItem> =
        if (!allowCrossAddonFallback) {
            emptyList()
        } else {
            NextEpisodeSourceMatcher.rankFallbackCandidates(
                streams = otherStreams,
                reference = sourceReference,
                mode = effectiveMode,
                regexPattern = effectiveRegex,
                source = effectiveSource,
                installedAddonNames = installedAddonNames,
                selectedAddons = effectiveSelectedAddons,
                selectedPlugins = effectiveSelectedPlugins,
                debridEnabled = debridEnabled,
                activeResolverProviderId = activeResolverProviderId,
            )
        }

    if (sameAddonCandidates.isNotEmpty()) {
        return NextEpisodeSelectionDecision.Selected(sameAddonCandidates + rankedFallback())
    }

    if (!allowCrossAddonFallback) {
        return NextEpisodeSelectionDecision.Unavailable
    }

    if (isAnyLoading && !timeoutElapsed) {
        return NextEpisodeSelectionDecision.Waiting
    }

    val fallbackCandidates = rankedFallback()
    return when {
        fallbackCandidates.isNotEmpty() -> NextEpisodeSelectionDecision.Selected(fallbackCandidates)
        !isAnyLoading -> NextEpisodeSelectionDecision.Unavailable
        else -> NextEpisodeSelectionDecision.Waiting
    }
}

internal fun shouldTriggerNextEpisodePreload(
    positionMs: Long,
    durationMs: Long,
    skipIntervals: List<SkipInterval>,
    settings: PlayerSettingsUiState,
): Boolean {
    if (!settings.preloadNextEpisodeSources || isShortPlaceholderDuration(durationMs)) return false
    val shouldPreloadByCard = PlayerNextEpisodeRules.shouldShowNextEpisodeCard(
        positionMs = positionMs + NEXT_EPISODE_PRELOAD_LEAD_MS,
        durationMs = durationMs,
        skipIntervals = skipIntervals,
        thresholdMode = settings.nextEpisodeThresholdMode,
        thresholdPercent = settings.nextEpisodeThresholdPercent,
        thresholdMinutesBeforeEnd = settings.nextEpisodeThresholdMinutesBeforeEnd,
    )
    val shouldPreloadByEnd = durationMs > 0L && (durationMs - positionMs) <= NEXT_EPISODE_PRELOAD_LEAD_MS
    val postCreditsSkipStartMs = PlayerNextEpisodeRules.postCreditsSkipStartMs(
        skipIntervals = skipIntervals,
        durationMs = durationMs,
    )
    val shouldPreloadByPostCreditsSkip = postCreditsSkipStartMs != null &&
        positionMs + NEXT_EPISODE_PRELOAD_LEAD_MS >= postCreditsSkipStartMs
    return shouldPreloadByCard || shouldPreloadByEnd || shouldPreloadByPostCreditsSkip
}

internal fun PlayerScreenRuntime.isAtNextEpisodeThreshold(): Boolean {
    if (playbackSnapshotKey != activePlaybackKey || playbackSnapshot.isLoading ||
        !initialSeekApplied || isScrubbingTimeline || errorMessage != null ||
        isShortPlaceholderDuration(playbackSnapshot.durationMs)
    ) return false
    // Preload: trigger source fetch 10 minutes before the button appears, post-credits skip starts, or playback ends
    if (!nextEpisodePreloadTriggered &&
        !nextEpisodeAutoPlaySearching &&
        nextEpisodeAutoPlayCountdown == null &&
        nextEpisodeInfo != null &&
        !isNetworkOffline() &&
        shouldTriggerNextEpisodePreload(
            positionMs = playbackSnapshot.positionMs,
            durationMs = playbackSnapshot.durationMs,
            skipIntervals = skipIntervals,
            settings = playerSettingsUiState,
        )
    ) {
        preloadNextEpisodeSources()
    }
    return playbackSnapshot.isEnded || PlayerNextEpisodeRules.shouldShowNextEpisodeCard(
        positionMs = playbackSnapshot.positionMs,
        durationMs = playbackSnapshot.durationMs,
        skipIntervals = skipIntervals,
        thresholdMode = playerSettingsUiState.nextEpisodeThresholdMode,
        thresholdPercent = playerSettingsUiState.nextEpisodeThresholdPercent,
        thresholdMinutesBeforeEnd = playerSettingsUiState.nextEpisodeThresholdMinutesBeforeEnd,
    )
}

internal fun PlayerScreenRuntime.cancelNextEpisodeAutoPlay() {
    nextEpisodeAutoPlayJob?.cancel()
    nextEpisodeAutoPlayJob = null
    nextEpisodeAutoPlayAutomatic = false
    nextEpisodeAutoPlaySearching = false
    nextEpisodeAutoPlaySourceName = null
    nextEpisodeAutoPlayCountdown = null
}

internal fun CoroutineScope.launchPlayerNextEpisodeAutoPlay(
    previousJob: Job?,
    nextEpisodeInfo: NextEpisodeInfo?,
    allEpisodes: List<MetaVideo>,
    parentMetaId: String,
    parentMetaType: String,
    contentType: String?,
    settings: PlayerSettingsUiState,
    sourceReference: NextEpisodeSourceReference,
    onDownloadedEpisodeSelected: (DownloadItem, MetaVideo) -> Unit,
    /** The source auto-play picked, the episode, and the sources tried before the source. */
    onEpisodeStreamSelected: (StreamItem, MetaVideo, PlayerSourceFallbackTried) -> Unit,
    onManualSelectionRequired: (MetaVideo) -> Unit,
    onSearchingChanged: (Boolean) -> Unit,
    onSourceNameChanged: (String?) -> Unit,
    onCountdownChanged: (Int?) -> Unit,
    onNextEpisodeCardVisibleChanged: (Boolean) -> Unit,
): Job? {
    val nextVideoId = nextEpisodeInfo?.videoId ?: return null
    val nextVideo = allEpisodes.firstOrNull { video -> video.id == nextVideoId } ?: return null
    if (nextEpisodeInfo.hasAired != true) return null

    val downloadedNextEpisode = DownloadsRepository.findPlayableDownload(
        parentMetaId = parentMetaId,
        seasonNumber = nextVideo.season,
        episodeNumber = nextVideo.episode,
        videoId = nextVideo.id,
    )
    if (downloadedNextEpisode != null) {
        onDownloadedEpisodeSelected(downloadedNextEpisode, nextVideo)
        return null
    }

    // Offline: the auto-play fan-out is a network search, so skip it entirely.
    if (isNetworkOffline()) return null

    previousJob?.cancel()
    onSearchingChanged(true)
    onSourceNameChanged(null)
    onCountdownChanged(null)

    val type = contentType ?: parentMetaType
    val shouldAutoSelectInManualMode =
        settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL &&
            (settings.streamAutoPlayNextEpisodeEnabled || settings.streamAutoPlayPreferBingeGroup)
    val isManualModeWithoutAuto = settings.streamAutoPlayMode == StreamAutoPlayMode.MANUAL && !shouldAutoSelectInManualMode

    return launch {
        // Connectivity may have dropped between the request and the actual search.
        if (isNetworkOffline()) {
            onSearchingChanged(false)
            return@launch
        }

        PlayerStreamsRepository.loadEpisodeStreams(
            type = type,
            parentMetaId = parentMetaId,
            videoId = nextVideo.id,
            season = nextVideo.season,
            episode = nextVideo.episode,
        )

        if (isManualModeWithoutAuto) {
            onSearchingChanged(false)
            onNextEpisodeCardVisibleChanged(false)
            onManualSelectionRequired(nextVideo)
            return@launch
        }

        val installedAddonNames = AddonRepository.uiState.value.addons
            .enabledAddons()
            .map { it.displayTitle }
            .toSet() + UsenetPlayback.autoPlayAddonNames()
        val debridSettings = DebridSettingsRepository.snapshot()

        val timeoutSeconds = settings.streamAutoPlayTimeoutSeconds
        val timeoutState = MutableStateFlow(false)
        var settledCandidates: List<StreamItem> = emptyList()
        val decisionSettled = CompletableDeferred<Unit>()

        fun applyDecision(decision: NextEpisodeSelectionDecision): Boolean =
            when (decision) {
                NextEpisodeSelectionDecision.Waiting -> false
                is NextEpisodeSelectionDecision.Selected -> {
                    settledCandidates = decision.candidates
                    decisionSettled.complete(Unit)
                    true
                }
                NextEpisodeSelectionDecision.Unavailable -> {
                    settledCandidates = emptyList()
                    decisionSettled.complete(Unit)
                    true
                }
            }

        val innerJob = launch {
            combine(PlayerStreamsRepository.episodeStreamsState, timeoutState) { state, timedOut ->
                evaluateNextEpisodeAutoPlay(
                    groups = state.groups,
                    isAnyLoading = state.isAnyLoading,
                    timeoutElapsed = timedOut,
                    settings = settings,
                    sourceReference = sourceReference,
                    installedAddonNames = installedAddonNames,
                    debridEnabled = debridSettings.canResolvePlayableLinks,
                    activeResolverProviderId = debridSettings.activeResolverProviderId,
                )
            }.collectLatest { decision ->
                if (!decisionSettled.isCompleted) {
                    applyDecision(decision)
                }
            }
        }

        val phaseTimeoutMs = nextEpisodeAddonWaitTimeoutMs(timeoutSeconds)
        val remainingHardWaitMs = (NEXT_EPISODE_HARD_TIMEOUT_MS - phaseTimeoutMs)
            .coerceAtLeast(DEFAULT_FINAL_GRACE_WAIT_MS)

        val settledBeforeTimeout = withTimeoutOrNull(phaseTimeoutMs) { decisionSettled.await() }
        if (settledBeforeTimeout == null) {
            timeoutState.value = true
            withTimeoutOrNull(remainingHardWaitMs) { decisionSettled.await() }
        }
        innerJob.cancel()

        // A debrid result that cannot be played (expired, no longer cached, a failed resolve) moves
        // on to the next ranked source: remaining candidates in the active addon first, then matching
        // fallback addons if enabled. Only the last failure is shown.
        val firstCandidate = settledCandidates.firstOrNull()
        val resolveRun = firstCandidate?.let { stream ->
            val maxResolveFallback = if (settings.streamAutoPlayFallbackActive) {
                settings.streamAutoPlayFallbackMaxSources
            } else if (settledCandidates.size > 1) {
                (settledCandidates.size - 1).coerceAtMost(DEFAULT_NEXT_EPISODE_RESOLVE_RETRIES)
            } else {
                0
            }
            resolveWithSourceFallback<StreamItem, DirectDebridPlayableResult>(
                first = stream,
                maxSources = maxResolveFallback,
                resolve = { candidate ->
                    when (
                        val result = DirectDebridPlaybackResolver.resolveToPlayableStream(
                            candidate,
                            nextVideo.season,
                            nextVideo.episode,
                        )
                    ) {
                        is DirectDebridPlayableResult.Success -> PlayerSourceResolveAttempt.Resolved(result.stream)
                        else -> PlayerSourceResolveAttempt.Failed(result)
                    }
                },
                nextCandidate = { failed, triedKeys ->
                    settledCandidates.firstOrNull { candidate ->
                        val key = candidate.playerSourceIdentityKey()
                        val alreadyTried = key != null && key in triedKeys
                        val sameFailedTorrent = failed.p2pInfoHash != null &&
                            candidate.addonId == failed.addonId &&
                            candidate.p2pInfoHash.equals(failed.p2pInfoHash, ignoreCase = true)
                        !alreadyTried && !sameFailedTorrent
                    }
                },
            )
        }
        resolveRun?.failure?.let { result ->
            result.toastMessage()?.let { NuvioToastController.show(it) }
            PlayerStreamsRepository.loadEpisodeStreams(
                type = type,
                parentMetaId = parentMetaId,
                videoId = nextVideo.id,
                season = nextVideo.season,
                episode = nextVideo.episode,
                forceRefresh = true,
            )
        }
        val selected = resolveRun?.resolved
        onSearchingChanged(false)
        if (selected != null) {
            onSourceNameChanged((selected.name?.takeIf { it.isNotBlank() } ?: selected.addonName).trim())
            for (i in 3 downTo 1) {
                onCountdownChanged(i)
                delay(1000)
            }
            onEpisodeStreamSelected(selected, nextVideo, resolveRun.tried)
            onNextEpisodeCardVisibleChanged(false)
            onCountdownChanged(null)
            onSourceNameChanged(null)
        } else {
            onManualSelectionRequired(nextVideo)
            onNextEpisodeCardVisibleChanged(false)
        }
    }
}

internal fun PlayerScreenRuntime.preloadNextEpisodeSources() {
    if (nextEpisodePreloadTriggered) return
    val nextEp = nextEpisodeInfo ?: return
    if (nextEp.hasAired != true) return
    val type = contentType ?: return
    // Offline: preloading streams is a network search; retry once connectivity returns.
    if (isNetworkOffline()) return

    nextEpisodePreloadTriggered = true
    nextEpisodePreloadJob?.cancel()
    nextEpisodePreloadJob = scope.launch {
        PlayerStreamsRepository.loadEpisodeStreams(
            type = type,
            parentMetaId = parentMetaId,
            videoId = nextEp.videoId,
            season = nextEp.season,
            episode = nextEp.episode,
        )
    }
}

internal fun PlayerScreenRuntime.cancelNextEpisodePreload() {
    nextEpisodePreloadJob?.cancel()
    nextEpisodePreloadJob = null
    nextEpisodePreloadTriggered = false
}
