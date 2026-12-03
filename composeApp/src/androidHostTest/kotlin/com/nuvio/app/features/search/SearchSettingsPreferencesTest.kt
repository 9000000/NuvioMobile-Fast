package com.nuvio.app.features.search

import android.app.Application
import android.content.Context
import com.nuvio.app.core.storage.ProfileScopedKey
import com.nuvio.app.features.addons.AddonCatalog
import com.nuvio.app.features.addons.AddonExtraProperty
import com.nuvio.app.features.addons.AddonManifest
import com.nuvio.app.features.addons.AddonResource
import com.nuvio.app.features.addons.ManagedAddon
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Collections
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class SearchSettingsPreferencesTest {

    private val firstUrl = "https://first.example/manifest.json"
    private val secondUrl = "https://second.example/manifest.json"
    private val thirdUrl = "https://third.example/manifest.json"

    @BeforeTest
    fun setUp() {
        clearSearchPreferences()
        SearchRepository.reset()
    }

    @AfterTest
    fun tearDown() {
        SearchRepository.reset()
        clearSearchPreferences()
    }

    @Test
    fun allAddonsAndCatalogsDefaultToEnabled() {
        SearchSettingsRepository.ensureLoaded()

        assertTrue(SearchSettingsRepository.isAddonSearchEnabled(firstUrl))
        assertTrue(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "movie", "top"))
        assertTrue(SearchSettingsRepository.uiState.value.disabledAddonUrls.isEmpty())
        assertTrue(SearchSettingsRepository.uiState.value.disabledCatalogKeys.isEmpty())
    }

    @Test
    fun singleAddonTogglePersistsAcrossReload() {
        SearchSettingsRepository.setAddonSearchEnabled("  $firstUrl  ", false)

        assertFalse(SearchSettingsRepository.isAddonSearchEnabled(firstUrl))
        assertEquals(setOf(firstUrl), SearchSettingsRepository.uiState.value.disabledAddonUrls)

        val context = RuntimeEnvironment.getApplication()
        SearchSettingsStorage.initialize(context)
        SearchSettingsRepository.onProfileChanged()

        assertFalse(SearchSettingsRepository.isAddonSearchEnabled(firstUrl))
        assertEquals(setOf(firstUrl), SearchSettingsRepository.uiState.value.disabledAddonUrls)

        SearchSettingsRepository.setAddonSearchEnabled(firstUrl, true)
        assertTrue(SearchSettingsRepository.isAddonSearchEnabled(firstUrl))
        assertTrue(SearchSettingsRepository.uiState.value.disabledAddonUrls.isEmpty())
    }

    @Test
    fun individualCatalogTogglePersistsAcrossReload() {
        SearchSettingsRepository.setCatalogSearchEnabled(" $firstUrl ", " movie ", " tmdb-search ", false)

        assertFalse(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "movie", "tmdb-search"))
        assertTrue(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "series", "tmdb-search"))
        assertTrue(SearchSettingsRepository.isAddonSearchEnabled(firstUrl))

        val context = RuntimeEnvironment.getApplication()
        SearchSettingsStorage.initialize(context)
        SearchSettingsRepository.onProfileChanged()

        assertFalse(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "movie", "tmdb-search"))
        assertTrue(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "series", "tmdb-search"))

        SearchSettingsRepository.setCatalogSearchEnabled(firstUrl, "movie", "tmdb-search", true)
        assertTrue(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "movie", "tmdb-search"))
    }

    @Test
    fun parentAddonTogglePreservesPartialCatalogSelectionAndRestoresWhenAllOff() {
        val movieKey = SearchCatalogKey.of(firstUrl, "movie", "c1")
        val seriesKey = SearchCatalogKey.of(firstUrl, "series", "c2")
        val allKeys = listOf(movieKey, seriesKey)

        SearchSettingsRepository.setCatalogSearchEnabled(firstUrl, "movie", "c1", false)
        SearchSettingsRepository.setAddonSearchEnabled(firstUrl, false, allKeys)

        assertFalse(SearchSettingsRepository.isAddonSearchEnabled(firstUrl))
        assertFalse(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "series", "c2"))

        SearchSettingsRepository.setAddonSearchEnabled(firstUrl, true, allKeys)
        assertFalse(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "movie", "c1"))
        assertTrue(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "series", "c2"))

        SearchSettingsRepository.setCatalogSearchEnabled(firstUrl, "series", "c2", false)
        SearchSettingsRepository.setAddonSearchEnabled(firstUrl, true, allKeys)
        assertTrue(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "movie", "c1"))
        assertTrue(SearchSettingsRepository.isCatalogSearchEnabled(firstUrl, "series", "c2"))
    }

    @Test
    fun blankAddonUrlsAndBlankCatalogFieldsAreIgnored() {
        SearchSettingsRepository.setAddonSearchEnabled("   ", false)
        SearchSettingsRepository.setCatalogSearchEnabled(firstUrl, " ", "top", false)
        assertTrue(SearchSettingsRepository.uiState.value.disabledAddonUrls.isEmpty())
        assertTrue(SearchSettingsRepository.uiState.value.disabledCatalogKeys.isEmpty())
        assertNull(SearchSettingsStorage.loadDisabledAddonUrls())
        assertNull(SearchSettingsStorage.loadDisabledCatalogKeys())
    }

    @Test
    fun setAllSearchAddonsEnabledUpdatesOnlyTargetUrlsAndClearsTargetDisabledCatalogs() {
        SearchSettingsRepository.setAddonSearchEnabled(thirdUrl, false)
        SearchSettingsRepository.setCatalogSearchEnabled(firstUrl, "movie", "m1", false)
        SearchSettingsRepository.setCatalogSearchEnabled(thirdUrl, "movie", "m3", false)

        SearchSettingsRepository.setAllSearchAddonsEnabled(listOf(firstUrl, secondUrl), false)
        assertEquals(
            setOf(firstUrl, secondUrl, thirdUrl),
            SearchSettingsRepository.uiState.value.disabledAddonUrls,
        )

        SearchSettingsRepository.setAllSearchAddonsEnabled(listOf(firstUrl, secondUrl), true)
        assertEquals(
            setOf(thirdUrl),
            SearchSettingsRepository.uiState.value.disabledAddonUrls,
        )
        assertEquals(
            setOf(SearchCatalogKey.of(thirdUrl, "movie", "m3")),
            SearchSettingsRepository.uiState.value.disabledCatalogKeys,
        )
    }

    @Test
    fun settingsAreIsolatedPerProfileKey() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("nuvio_search_settings", Context.MODE_PRIVATE)
        val otherAddonKey = ProfileScopedKey.of("disabled_search_addon_urls", 99)
        val otherCatalogKey = ProfileScopedKey.of("disabled_search_catalog_keys", 99)
        val otherAddonPayload = "[\"$secondUrl\"]"
        val otherCatalogPayload = """[{"manifestUrl":"$secondUrl","type":"movie","catalogId":"other"}]"""
        preferences.edit()
            .putString(otherAddonKey, otherAddonPayload)
            .putString(otherCatalogKey, otherCatalogPayload)
            .commit()

        SearchSettingsRepository.setAddonSearchEnabled(firstUrl, false)
        SearchSettingsRepository.setCatalogSearchEnabled(firstUrl, "movie", "c1", false)

        assertEquals(setOf(firstUrl), SearchSettingsRepository.uiState.value.disabledAddonUrls)
        assertEquals(otherAddonPayload, preferences.getString(otherAddonKey, null))
        assertEquals(otherCatalogPayload, preferences.getString(otherCatalogKey, null))
    }

    @Test
    fun disablingSingleCatalogSkipsOnlyThatCatalogWhileKeepingOtherCatalogsAndDiscover(): Unit = runBlocking {
        val requestedPaths = Collections.synchronizedList(mutableListOf<String>())
        MockWebServer().use { server ->
            server.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val path = request.path.orEmpty()
                    requestedPaths += path
                    return when {
                        path.contains("/catalog/series/search_series/") -> MockResponse().setBody(
                            """{"metas":[{"id":"tt_series","type":"series","name":"Series Hit"}]}""",
                        )
                        path.contains("/catalog/movie/search_movies/") -> MockResponse().setBody(
                            """{"metas":[{"id":"tt_movie","type":"movie","name":"Movie Hit"}]}""",
                        )
                        path.contains("/catalog/movie/discover_popular") -> MockResponse().setBody(
                            """{"metas":[{"id":"tt_discover","type":"movie","name":"Discover Hit"}]}""",
                        )
                        else -> MockResponse().setResponseCode(404)
                    }
                }
            }

            val manifestUrl = server.url("/addon/manifest.json").toString()
            val addon = ManagedAddon(
                manifestUrl = manifestUrl,
                enabled = true,
                manifest = AddonManifest(
                    id = "combo",
                    name = "Combo Addon",
                    description = "",
                    version = "1.0.0",
                    resources = listOf(AddonResource(name = "catalog", types = listOf("movie", "series"))),
                    types = listOf("movie", "series"),
                    catalogs = listOf(
                        AddonCatalog(
                            type = "movie",
                            id = "search_movies",
                            name = "Movie Search",
                            extra = listOf(AddonExtraProperty(name = "search", isRequired = true)),
                        ),
                        AddonCatalog(
                            type = "series",
                            id = "search_series",
                            name = "Series Search",
                            extra = listOf(AddonExtraProperty(name = "search", isRequired = true)),
                        ),
                        AddonCatalog(
                            type = "movie",
                            id = "discover_popular",
                            name = "Popular",
                        ),
                    ),
                    transportUrl = manifestUrl,
                ),
            )

            SearchSettingsRepository.setCatalogSearchEnabled(manifestUrl, "movie", "search_movies", false)
            SearchRepository.search(query = "batman", addons = listOf(addon))
            val searchState = withTimeout(5_000) {
                SearchRepository.uiState.first { !it.isLoading && it.sections.isNotEmpty() }
            }

            assertEquals(listOf("Series Hit"), searchState.sections.single().items.map { it.name })
            assertTrue(requestedPaths.any { it.contains("/catalog/series/search_series/") })
            assertFalse(requestedPaths.any { it.contains("/catalog/movie/search_movies/") })

            requestedPaths.clear()
            SearchSettingsRepository.setAddonSearchEnabled(manifestUrl, false)
            SearchRepository.search(query = "batman", addons = listOf(addon))
            assertEquals(SearchEmptyStateReason.NoSearchCatalogs, SearchRepository.uiState.value.emptyStateReason)
            assertFalse(requestedPaths.any { it.contains("/catalog/series/search_series/") })

            SearchRepository.refreshDiscover(addons = listOf(addon), forceRefresh = true)
            val discoverState = withTimeout(5_000) {
                SearchRepository.discoverUiState.first { !it.isLoading && it.items.isNotEmpty() }
            }

            assertNull(discoverState.emptyStateReason)
            assertTrue(discoverState.catalogOptions.any { it.catalogId == "discover_popular" })
            assertEquals(listOf("Discover Hit"), discoverState.items.map { it.name })
        }
    }

    private fun clearSearchPreferences() {
        val context = RuntimeEnvironment.getApplication()
        listOf("nuvio_search_settings", "nuvio_discover_selection").forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit()
        }
        SearchSettingsStorage.initialize(context)
        DiscoverSelectionStorage.initialize(context)
        SearchSettingsRepository.onProfileChanged()
    }
}
