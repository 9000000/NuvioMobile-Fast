package com.nuvio.app.features.search

import com.nuvio.app.features.addons.ManagedAddon
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SearchCatalogKey(
    val manifestUrl: String,
    val type: String,
    val catalogId: String,
) {
    companion object {
        fun of(
            manifestUrl: String,
            type: String,
            catalogId: String,
        ): SearchCatalogKey = SearchCatalogKey(
            manifestUrl = manifestUrl.trim(),
            type = type.trim(),
            catalogId = catalogId.trim(),
        )
    }
}

data class SearchableCatalogEntry(
    val key: SearchCatalogKey,
    val catalogId: String,
    val type: String,
    val displayTitle: String,
    val isSearchEnabled: Boolean,
)

data class SearchableAddonEntry(
    val manifestUrl: String,
    val displayTitle: String,
    val supportedTypes: List<String>,
    val searchCatalogCount: Int,
    val enabledCatalogCount: Int,
    val isAddonSearchEnabled: Boolean,
    val isSearchEnabled: Boolean,
    val catalogs: List<SearchableCatalogEntry>,
)

data class SearchSettingsUiState(
    val disabledAddonUrls: Set<String> = emptySet(),
    val disabledCatalogKeys: Set<SearchCatalogKey> = emptySet(),
)

/**
 * Stores per-profile toggles for which enabled addons and individual search catalogs
 * participate in keyword search. Disabling a source here affects only keyword search,
 * leaving Home, Discover, Details, Streams, and Subtitles enabled.
 */
object SearchSettingsRepository {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _uiState = MutableStateFlow(SearchSettingsUiState())
    val uiState: StateFlow<SearchSettingsUiState> = _uiState.asStateFlow()

    private var hasLoaded = false
    private var disabledAddonUrls: Set<String> = emptySet()
    private var disabledCatalogKeys: Set<SearchCatalogKey> = emptySet()

    fun ensureLoaded() {
        if (hasLoaded) return
        loadFromDisk()
    }

    fun onProfileChanged() {
        loadFromDisk()
    }

    fun isAddonSearchEnabled(manifestUrl: String): Boolean {
        ensureLoaded()
        return isSearchAddonEnabled(
            manifestUrl = manifestUrl,
            disabledAddonUrls = disabledAddonUrls,
        )
    }

    fun isCatalogSearchEnabled(
        manifestUrl: String,
        type: String,
        catalogId: String,
    ): Boolean {
        ensureLoaded()
        return isSearchCatalogEnabled(
            key = SearchCatalogKey.of(manifestUrl = manifestUrl, type = type, catalogId = catalogId),
            disabledAddonUrls = disabledAddonUrls,
            disabledCatalogKeys = disabledCatalogKeys,
        )
    }

    fun setAddonSearchEnabled(
        manifestUrl: String,
        enabled: Boolean,
        catalogKeys: List<SearchCatalogKey> = emptyList(),
    ) {
        ensureLoaded()
        val normalizedUrl = manifestUrl.trim()
        if (normalizedUrl.isEmpty()) return

        val updatedAddons = if (enabled) {
            disabledAddonUrls - normalizedUrl
        } else {
            disabledAddonUrls + normalizedUrl
        }
        val normalizedCatalogKeys = catalogKeys
            .map { SearchCatalogKey.of(normalizedUrl, it.type, it.catalogId) }
            .filter { it.type.isNotEmpty() && it.catalogId.isNotEmpty() }
            .toSet()
        // If all individual catalogs for this addon were off, turning the addon on restores them together.
        val updatedCatalogs = if (
            enabled &&
            normalizedCatalogKeys.isNotEmpty() &&
            normalizedCatalogKeys.all { it in disabledCatalogKeys }
        ) {
            disabledCatalogKeys - normalizedCatalogKeys
        } else {
            disabledCatalogKeys
        }
        applyChanges(updatedAddons = updatedAddons, updatedCatalogs = updatedCatalogs)
    }

    fun setCatalogSearchEnabled(
        manifestUrl: String,
        type: String,
        catalogId: String,
        enabled: Boolean,
    ) {
        ensureLoaded()
        val key = SearchCatalogKey.of(manifestUrl = manifestUrl, type = type, catalogId = catalogId)
        if (key.manifestUrl.isEmpty() || key.type.isEmpty() || key.catalogId.isEmpty()) return

        val updatedAddons = if (enabled) {
            disabledAddonUrls - key.manifestUrl
        } else {
            disabledAddonUrls
        }
        val updatedCatalogs = if (enabled) {
            disabledCatalogKeys - key
        } else {
            disabledCatalogKeys + key
        }
        applyChanges(updatedAddons = updatedAddons, updatedCatalogs = updatedCatalogs)
    }

    fun setAllSearchAddonsEnabled(manifestUrls: List<String>, enabled: Boolean) {
        ensureLoaded()
        val normalizedTargets = manifestUrls.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        if (normalizedTargets.isEmpty()) return

        val updatedAddons = if (enabled) {
            disabledAddonUrls - normalizedTargets
        } else {
            disabledAddonUrls + normalizedTargets
        }
        val updatedCatalogs = if (enabled) {
            disabledCatalogKeys.filterNotTo(mutableSetOf()) { it.manifestUrl in normalizedTargets }
        } else {
            disabledCatalogKeys
        }
        applyChanges(updatedAddons = updatedAddons, updatedCatalogs = updatedCatalogs)
    }

    private fun applyChanges(
        updatedAddons: Set<String>,
        updatedCatalogs: Set<SearchCatalogKey>,
    ) {
        val addonsChanged = updatedAddons != disabledAddonUrls
        val catalogsChanged = updatedCatalogs != disabledCatalogKeys
        if (!addonsChanged && !catalogsChanged) return

        disabledAddonUrls = updatedAddons
        disabledCatalogKeys = updatedCatalogs
        publish()
        if (addonsChanged) persistDisabledAddons()
        if (catalogsChanged) persistDisabledCatalogs()
    }

    private fun loadFromDisk() {
        hasLoaded = true
        val addonsPayload = SearchSettingsStorage.loadDisabledAddonUrls().orEmpty().trim()
        disabledAddonUrls = if (addonsPayload.isEmpty()) {
            emptySet()
        } else {
            runCatching {
                json.decodeFromString<List<String>>(addonsPayload)
            }.getOrDefault(emptyList())
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
        }

        val catalogsPayload = SearchSettingsStorage.loadDisabledCatalogKeys().orEmpty().trim()
        disabledCatalogKeys = if (catalogsPayload.isEmpty()) {
            emptySet()
        } else {
            runCatching {
                json.decodeFromString<List<SearchCatalogKey>>(catalogsPayload)
            }.getOrDefault(emptyList())
                .map { SearchCatalogKey.of(it.manifestUrl, it.type, it.catalogId) }
                .filter { it.manifestUrl.isNotEmpty() && it.type.isNotEmpty() && it.catalogId.isNotEmpty() }
                .toSet()
        }
        publish()
    }

    private fun publish() {
        _uiState.value = SearchSettingsUiState(
            disabledAddonUrls = disabledAddonUrls,
            disabledCatalogKeys = disabledCatalogKeys,
        )
    }

    private fun persistDisabledAddons() {
        SearchSettingsStorage.saveDisabledAddonUrls(
            json.encodeToString(disabledAddonUrls.sorted()),
        )
    }

    private fun persistDisabledCatalogs() {
        SearchSettingsStorage.saveDisabledCatalogKeys(
            json.encodeToString(
                disabledCatalogKeys.sortedWith(
                    compareBy({ it.manifestUrl }, { it.type }, { it.catalogId }),
                ),
            ),
        )
    }
}

internal fun isSearchAddonEnabled(
    manifestUrl: String,
    disabledAddonUrls: Set<String>,
): Boolean {
    val normalizedUrl = manifestUrl.trim()
    return normalizedUrl.isEmpty() || !disabledAddonUrls.contains(normalizedUrl)
}

internal fun isSearchCatalogEnabled(
    key: SearchCatalogKey,
    disabledAddonUrls: Set<String>,
    disabledCatalogKeys: Set<SearchCatalogKey>,
): Boolean =
    isSearchAddonEnabled(key.manifestUrl, disabledAddonUrls) &&
        (key.type.isEmpty() || key.catalogId.isEmpty() || !disabledCatalogKeys.contains(key))

internal fun List<ManagedAddon>.searchableAddons(
    disabledAddonUrls: Set<String> = emptySet(),
    disabledCatalogKeys: Set<SearchCatalogKey> = emptySet(),
): List<SearchableAddonEntry> =
    mapNotNull { addon ->
        if (!addon.enabled) return@mapNotNull null
        val manifest = addon.manifest ?: return@mapNotNull null
        val searchCatalogs = manifest.catalogs.filter { it.supportsSearch() }
        if (searchCatalogs.isEmpty()) return@mapNotNull null

        val normalizedUrl = addon.manifestUrl.trim()
        val addonSearchEnabled = isSearchAddonEnabled(normalizedUrl, disabledAddonUrls)
        val catalogEntries = searchCatalogs
            .distinctBy { catalog -> catalog.type.trim() to catalog.id.trim() }
            .map { catalog ->
                val key = SearchCatalogKey.of(
                    manifestUrl = normalizedUrl,
                    type = catalog.type,
                    catalogId = catalog.id,
                )
                SearchableCatalogEntry(
                    key = key,
                    catalogId = key.catalogId,
                    type = key.type,
                    displayTitle = catalog.name.trim().ifEmpty { key.catalogId },
                    isSearchEnabled = !disabledCatalogKeys.contains(key),
                )
            }
        val enabledCatalogCount = if (addonSearchEnabled) {
            catalogEntries.count { it.isSearchEnabled }
        } else {
            0
        }

        SearchableAddonEntry(
            manifestUrl = normalizedUrl,
            displayTitle = addon.displayTitle,
            supportedTypes = searchCatalogs.map { it.type }.distinct(),
            searchCatalogCount = catalogEntries.size,
            enabledCatalogCount = enabledCatalogCount,
            isAddonSearchEnabled = addonSearchEnabled,
            isSearchEnabled = addonSearchEnabled && enabledCatalogCount > 0,
            catalogs = catalogEntries,
        )
    }
