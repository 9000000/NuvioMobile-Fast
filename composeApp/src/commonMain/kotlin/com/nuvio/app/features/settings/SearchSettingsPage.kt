package com.nuvio.app.features.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.i18n.localizedMediaTypeLabel
import com.nuvio.app.core.ui.NuvioActionLabel
import com.nuvio.app.core.ui.NuvioLoadingIndicator
import com.nuvio.app.features.addons.AddonRepository
import com.nuvio.app.features.addons.ManagedAddon
import com.nuvio.app.features.home.components.HomeEmptyStateCard
import com.nuvio.app.features.search.SearchHistoryRepository
import com.nuvio.app.features.search.SearchSettingsRepository
import com.nuvio.app.features.search.SearchableAddonEntry
import com.nuvio.app.features.search.searchableAddons
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_retry
import nuvio.composeapp.generated.resources.settings_content_discovery_recent_searches
import nuvio.composeapp.generated.resources.settings_content_discovery_recent_searches_description
import nuvio.composeapp.generated.resources.settings_content_discovery_section_search
import nuvio.composeapp.generated.resources.settings_homescreen_load_failed_title
import nuvio.composeapp.generated.resources.settings_search_addon_disabled_description
import nuvio.composeapp.generated.resources.settings_search_addon_multi_description
import nuvio.composeapp.generated.resources.settings_search_addon_single_description
import nuvio.composeapp.generated.resources.settings_search_catalog_description
import nuvio.composeapp.generated.resources.settings_search_catalogs_toggle
import nuvio.composeapp.generated.resources.settings_search_disable_all
import nuvio.composeapp.generated.resources.settings_search_empty_message
import nuvio.composeapp.generated.resources.settings_search_empty_title
import nuvio.composeapp.generated.resources.settings_search_enable_all
import nuvio.composeapp.generated.resources.settings_search_section_addons
import org.jetbrains.compose.resources.stringResource

internal fun LazyListScope.searchSettingsContent(
    isTablet: Boolean,
    addons: List<ManagedAddon>,
    isLoading: Boolean,
    errorMessage: String?,
) {
    item(key = "search_recent_section") {
        val recentSearchesEnabled by remember {
            SearchHistoryRepository.ensureLoaded()
            SearchHistoryRepository.enabled
        }.collectAsStateWithLifecycle()

        SettingsSection(
            title = stringResource(Res.string.settings_content_discovery_section_search),
            isTablet = isTablet,
        ) {
            SettingsGroup(isTablet = isTablet) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.settings_content_discovery_recent_searches),
                    description = stringResource(Res.string.settings_content_discovery_recent_searches_description),
                    checked = recentSearchesEnabled,
                    isTablet = isTablet,
                    onCheckedChange = SearchHistoryRepository::setEnabled,
                )
            }
        }
    }

    item(key = "search_addons_section") {
        val searchSettingsUiState by remember {
            SearchSettingsRepository.ensureLoaded()
            SearchSettingsRepository.uiState
        }.collectAsStateWithLifecycle()
        val entries = remember(addons, searchSettingsUiState) {
            addons.searchableAddons(
                disabledAddonUrls = searchSettingsUiState.disabledAddonUrls,
                disabledCatalogKeys = searchSettingsUiState.disabledCatalogKeys,
            )
        }

        if (isLoading && entries.isEmpty()) {
            SettingsSection(
                title = stringResource(Res.string.settings_search_section_addons),
                isTablet = isTablet,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    NuvioLoadingIndicator()
                }
            }
        } else if (!errorMessage.isNullOrBlank() && entries.isEmpty()) {
            HomeEmptyStateCard(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(Res.string.settings_homescreen_load_failed_title),
                message = errorMessage,
                actionLabel = stringResource(Res.string.action_retry),
                onActionClick = AddonRepository::refreshAll,
            )
        } else if (entries.isEmpty()) {
            HomeEmptyStateCard(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(Res.string.settings_search_empty_title),
                message = stringResource(Res.string.settings_search_empty_message),
            )
        } else {
            val allEnabled = entries.all {
                it.isAddonSearchEnabled && it.enabledCatalogCount == it.searchCatalogCount
            }
            val showBulkAction = entries.size > 1 || (entries.singleOrNull()?.searchCatalogCount ?: 0) > 1
            val manifestUrls = remember(entries) { entries.map { it.manifestUrl } }

            SettingsSection(
                title = stringResource(Res.string.settings_search_section_addons),
                isTablet = isTablet,
                actions = {
                    if (showBulkAction) {
                        NuvioActionLabel(
                            text = stringResource(
                                if (allEnabled) {
                                    Res.string.settings_search_disable_all
                                } else {
                                    Res.string.settings_search_enable_all
                                },
                            ),
                            onClick = {
                                SearchSettingsRepository.setAllSearchAddonsEnabled(
                                    manifestUrls = manifestUrls,
                                    enabled = !allEnabled,
                                )
                            },
                        )
                    }
                },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    entries.forEach { entry ->
                        SearchableAddonCard(
                            entry = entry,
                            isTablet = isTablet,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchableAddonCard(
    entry: SearchableAddonEntry,
    isTablet: Boolean,
) {
    val hasMultipleCatalogs = entry.catalogs.size > 1
    var expanded by rememberSaveable(entry.manifestUrl) {
        mutableStateOf(
            hasMultipleCatalogs && entry.isAddonSearchEnabled && entry.catalogs.any { !it.isSearchEnabled },
        )
    }
    val typesSummary = entry.supportedTypes.joinToString(", ") { localizedMediaTypeLabel(it) }
    val singleCatalog = entry.catalogs.singleOrNull()
    val addonDescription = when {
        !entry.isAddonSearchEnabled -> stringResource(
            Res.string.settings_search_addon_disabled_description,
            typesSummary,
            entry.searchCatalogCount,
        )
        hasMultipleCatalogs -> stringResource(
            Res.string.settings_search_addon_multi_description,
            typesSummary,
            entry.enabledCatalogCount,
            entry.searchCatalogCount,
        )
        else -> stringResource(
            Res.string.settings_search_addon_single_description,
            typesSummary,
            singleCatalog?.displayTitle.orEmpty(),
        )
    }

    SettingsGroup(isTablet = isTablet) {
        SettingsSwitchRow(
            title = entry.displayTitle,
            description = addonDescription,
            checked = entry.isSearchEnabled,
            isTablet = isTablet,
            onCheckedChange = { enabled ->
                SearchSettingsRepository.setAddonSearchEnabled(
                    manifestUrl = entry.manifestUrl,
                    enabled = enabled,
                    catalogKeys = entry.catalogs.map { it.key },
                )
            },
        )

        if (hasMultipleCatalogs) {
            SettingsGroupDivider(isTablet = isTablet)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(
                        horizontal = if (isTablet) 20.dp else 16.dp,
                        vertical = 12.dp,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        Res.string.settings_search_catalogs_toggle,
                        entry.enabledCatalogCount,
                        entry.searchCatalogCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    entry.catalogs.forEach { catalog ->
                        SettingsGroupDivider(isTablet = isTablet)
                        val typeLabel = localizedMediaTypeLabel(catalog.type)
                        val catalogDescription = if (
                            catalog.catalogId.equals(catalog.displayTitle, ignoreCase = true) ||
                            catalog.catalogId.equals(catalog.type, ignoreCase = true)
                        ) {
                            typeLabel
                        } else {
                            stringResource(
                                Res.string.settings_search_catalog_description,
                                typeLabel,
                                catalog.catalogId,
                            )
                        }
                        Box(modifier = Modifier.padding(start = 12.dp)) {
                            SettingsSwitchRow(
                                title = catalog.displayTitle,
                                description = catalogDescription,
                                checked = entry.isAddonSearchEnabled && catalog.isSearchEnabled,
                                enabled = entry.isAddonSearchEnabled,
                                isTablet = isTablet,
                                onCheckedChange = { enabled ->
                                    SearchSettingsRepository.setCatalogSearchEnabled(
                                        manifestUrl = entry.manifestUrl,
                                        type = catalog.type,
                                        catalogId = catalog.catalogId,
                                        enabled = enabled,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
