package com.nuvio.app.features.search

import com.nuvio.app.core.storage.ProfileScopedKey
import platform.Foundation.NSUserDefaults

actual object SearchSettingsStorage {
    private const val disabledAddonUrlsKey = "disabled_search_addon_urls"
    private const val disabledCatalogKeysKey = "disabled_search_catalog_keys"

    actual fun loadDisabledAddonUrls(): String? =
        NSUserDefaults.standardUserDefaults.stringForKey(ProfileScopedKey.of(disabledAddonUrlsKey))

    actual fun saveDisabledAddonUrls(payload: String) {
        NSUserDefaults.standardUserDefaults.setObject(
            payload,
            forKey = ProfileScopedKey.of(disabledAddonUrlsKey),
        )
    }

    actual fun loadDisabledCatalogKeys(): String? =
        NSUserDefaults.standardUserDefaults.stringForKey(ProfileScopedKey.of(disabledCatalogKeysKey))

    actual fun saveDisabledCatalogKeys(payload: String) {
        NSUserDefaults.standardUserDefaults.setObject(
            payload,
            forKey = ProfileScopedKey.of(disabledCatalogKeysKey),
        )
    }
}
