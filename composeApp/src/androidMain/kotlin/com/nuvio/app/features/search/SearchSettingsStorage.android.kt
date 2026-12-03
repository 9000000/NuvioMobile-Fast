package com.nuvio.app.features.search

import android.content.Context
import android.content.SharedPreferences
import com.nuvio.app.core.storage.ProfileScopedKey

actual object SearchSettingsStorage {
    private const val preferencesName = "nuvio_search_settings"
    private const val disabledAddonUrlsKey = "disabled_search_addon_urls"
    private const val disabledCatalogKeysKey = "disabled_search_catalog_keys"

    private var preferences: SharedPreferences? = null

    fun initialize(context: Context) {
        preferences = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
    }

    actual fun loadDisabledAddonUrls(): String? =
        preferences?.getString(ProfileScopedKey.of(disabledAddonUrlsKey), null)

    actual fun saveDisabledAddonUrls(payload: String) {
        preferences
            ?.edit()
            ?.putString(ProfileScopedKey.of(disabledAddonUrlsKey), payload)
            ?.apply()
    }

    actual fun loadDisabledCatalogKeys(): String? =
        preferences?.getString(ProfileScopedKey.of(disabledCatalogKeysKey), null)

    actual fun saveDisabledCatalogKeys(payload: String) {
        preferences
            ?.edit()
            ?.putString(ProfileScopedKey.of(disabledCatalogKeysKey), payload)
            ?.apply()
    }
}
