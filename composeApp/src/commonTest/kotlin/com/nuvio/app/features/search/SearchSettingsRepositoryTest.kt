package com.nuvio.app.features.search

import com.nuvio.app.features.addons.AddonCatalog
import com.nuvio.app.features.addons.AddonExtraProperty
import com.nuvio.app.features.addons.AddonManifest
import com.nuvio.app.features.addons.AddonResource
import com.nuvio.app.features.addons.ManagedAddon
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SearchSettingsRepositoryTest {

    @Test
    fun `searchableAddons filters disabled and unresolved addons`() {
        val disabledAddon = addon(
            url = "https://disabled.example/manifest.json",
            enabled = false,
            catalogs = listOf(searchCatalog()),
        )
        val unresolvedAddon = ManagedAddon(
            manifestUrl = "https://pending.example/manifest.json",
            manifest = null,
            enabled = true,
            isRefreshing = true,
        )
        val enabledAddon = addon(
            url = " https://enabled.example/manifest.json ",
            title = "Cinemeta",
            catalogs = listOf(searchCatalog()),
        )

        val result = listOf(disabledAddon, unresolvedAddon, enabledAddon).searchableAddons()

        assertEquals(1, result.size)
        val entry = result.single()
        assertEquals("https://enabled.example/manifest.json", entry.manifestUrl)
        assertEquals("Cinemeta", entry.displayTitle)
        assertEquals(listOf("movie"), entry.supportedTypes)
        assertEquals(1, entry.searchCatalogCount)
        assertEquals(1, entry.enabledCatalogCount)
        assertTrue(entry.isAddonSearchEnabled)
        assertTrue(entry.isSearchEnabled)
    }

    @Test
    fun `searchableAddons filters catalogs without search or with other required extras`() {
        val discoverOnly = addon(
            url = "https://discover.example/manifest.json",
            catalogs = listOf(
                AddonCatalog(
                    type = "movie",
                    id = "popular",
                    name = "Popular",
                    extra = listOf(AddonExtraProperty(name = "genre")),
                ),
            ),
        )
        val extraRequired = addon(
            url = "https://required-extra.example/manifest.json",
            catalogs = listOf(
                AddonCatalog(
                    type = "movie",
                    id = "filtered-search",
                    name = "Filtered Search",
                    extra = listOf(
                        AddonExtraProperty(name = "search", isRequired = false),
                        AddonExtraProperty(name = "genre", isRequired = true),
                    ),
                ),
            ),
        )
        val validOptionalExtra = addon(
            url = "https://valid.example/manifest.json",
            catalogs = listOf(
                AddonCatalog(
                    type = "movie",
                    id = "movie-search",
                    name = "Movies",
                    extra = listOf(
                        AddonExtraProperty(name = "search", isRequired = false),
                        AddonExtraProperty(name = "genre", isRequired = false),
                    ),
                ),
                AddonCatalog(
                    type = "series",
                    id = "series-search",
                    name = "Series",
                    extra = listOf(AddonExtraProperty(name = "search", isRequired = true)),
                ),
                AddonCatalog(
                    type = "movie",
                    id = "movie-search-2",
                    name = "More Movies",
                    extra = listOf(AddonExtraProperty(name = "search", isRequired = true)),
                ),
                AddonCatalog(
                    type = "movie",
                    id = "popular",
                    name = "Popular",
                ),
            ),
        )

        val result = listOf(discoverOnly, extraRequired, validOptionalExtra).searchableAddons()

        assertEquals(1, result.size)
        val entry = result.single()
        assertEquals("https://valid.example/manifest.json", entry.manifestUrl)
        assertEquals(listOf("movie", "series"), entry.supportedTypes)
        assertEquals(3, entry.searchCatalogCount)
        assertEquals(listOf("movie-search", "series-search", "movie-search-2"), entry.catalogs.map { it.catalogId })
    }

    @Test
    fun `searchableAddons and helpers respect both disabled addon urls and disabled catalog keys`() {
        val url = "https://multi.example/manifest.json"
        val firstCatalog = searchCatalog(type = "movie", id = "movies-search", name = "Movies")
        val secondCatalog = searchCatalog(type = "series", id = "series-search", name = "Series")
        val multi = addon(
            url = url,
            catalogs = listOf(firstCatalog, secondCatalog),
        )
        val movieKey = SearchCatalogKey.of(url, "movie", "movies-search")
        val seriesKey = SearchCatalogKey.of(url, "series", "series-search")

        val oneOff = listOf(multi).searchableAddons(
            disabledCatalogKeys = setOf(movieKey),
        ).single()
        assertTrue(oneOff.isAddonSearchEnabled)
        assertTrue(oneOff.isSearchEnabled)
        assertEquals(1, oneOff.enabledCatalogCount)
        assertEquals(listOf(false, true), oneOff.catalogs.map { it.isSearchEnabled })
        assertFalse(isSearchCatalogEnabled(movieKey, emptySet(), setOf(movieKey)))
        assertTrue(isSearchCatalogEnabled(seriesKey, emptySet(), setOf(movieKey)))

        val allOff = listOf(multi).searchableAddons(
            disabledCatalogKeys = setOf(movieKey, seriesKey),
        ).single()
        assertTrue(allOff.isAddonSearchEnabled)
        assertFalse(allOff.isSearchEnabled)
        assertEquals(0, allOff.enabledCatalogCount)

        val addonOff = listOf(multi).searchableAddons(
            disabledAddonUrls = setOf(url),
            disabledCatalogKeys = setOf(movieKey),
        ).single()
        assertFalse(addonOff.isAddonSearchEnabled)
        assertFalse(addonOff.isSearchEnabled)
        assertEquals(0, addonOff.enabledCatalogCount)
        assertFalse(isSearchCatalogEnabled(seriesKey, setOf(url), setOf(movieKey)))
    }

    @Test
    fun `disabling all search catalogs settles SearchRepository to NoSearchCatalogs`() {
        val url = "https://only-search.example/manifest.json"
        val testAddon = addon(
            url = url,
            catalogs = listOf(
                searchCatalog(type = "movie", id = "cat-1", name = "Movies"),
                searchCatalog(type = "series", id = "cat-2", name = "Series"),
            ),
        )
        SearchRepository.reset()
        SearchSettingsRepository.onProfileChanged()
        try {
            SearchSettingsRepository.setCatalogSearchEnabled(url, "movie", "cat-1", false)
            SearchSettingsRepository.setCatalogSearchEnabled(url, "series", "cat-2", false)

            SearchRepository.search(query = "batman", addons = listOf(testAddon))

            assertEquals(SearchEmptyStateReason.NoSearchCatalogs, SearchRepository.uiState.value.emptyStateReason)
        } finally {
            SearchSettingsRepository.setAllSearchAddonsEnabled(listOf(url), true)
            SearchSettingsRepository.onProfileChanged()
            SearchRepository.reset()
        }
    }

    private fun addon(
        url: String,
        title: String = "Test Addon",
        enabled: Boolean = true,
        catalogs: List<AddonCatalog>,
    ): ManagedAddon = ManagedAddon(
        manifestUrl = url,
        enabled = enabled,
        manifest = AddonManifest(
            id = "addon",
            name = title,
            description = "",
            version = "1.0.0",
            resources = listOf(AddonResource(name = "catalog", types = listOf("movie", "series"))),
            types = listOf("movie", "series"),
            catalogs = catalogs,
            transportUrl = url.trim(),
        ),
    )

    private fun searchCatalog(
        type: String = "movie",
        id: String = "search-$type",
        name: String = "Search",
    ): AddonCatalog = AddonCatalog(
        type = type,
        id = id,
        name = name,
        extra = listOf(AddonExtraProperty(name = "search", isRequired = true)),
    )
}
