package com.nuvio.app.features.search

internal expect object SearchSettingsStorage {
    fun loadDisabledAddonUrls(): String?
    fun saveDisabledAddonUrls(payload: String)
    fun loadDisabledCatalogKeys(): String?
    fun saveDisabledCatalogKeys(payload: String)
}
