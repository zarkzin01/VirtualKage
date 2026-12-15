package com.virtualkage.app.core.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.virtualDeskDataStore by preferencesDataStore(name = "virtualkage_settings")

data class DesktopPreferences(
    val darkTheme: Boolean = true,
    val accentArgb: Int = 0xFF2685D8.toInt(),
    val clock24Hour: Boolean = true,
    val keepScreenOn: Boolean = true,
    val wallpaperMode: String = "gradient_blue"
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val darkTheme = booleanPreferencesKey("dark_theme")
        val accentArgb = intPreferencesKey("accent_argb")
        val clock24Hour = booleanPreferencesKey("clock_24_hour")
        val keepScreenOn = booleanPreferencesKey("keep_screen_on")
        val wallpaperMode = stringPreferencesKey("wallpaper_mode")
    }

    val preferences: Flow<DesktopPreferences> =
        context.virtualDeskDataStore.data.map { values ->
            DesktopPreferences(
                darkTheme = values[Keys.darkTheme] ?: true,
                accentArgb = values[Keys.accentArgb] ?: 0xFF2685D8.toInt(),
                clock24Hour = values[Keys.clock24Hour] ?: true,
                keepScreenOn = values[Keys.keepScreenOn] ?: true,
                wallpaperMode = values[Keys.wallpaperMode] ?: "gradient_blue"
            )
        }

    suspend fun update(transform: (DesktopPreferences) -> DesktopPreferences) {
        context.virtualDeskDataStore.edit { values ->
            val old = DesktopPreferences(
                darkTheme = values[Keys.darkTheme] ?: true,
                accentArgb = values[Keys.accentArgb] ?: 0xFF2685D8.toInt(),
                clock24Hour = values[Keys.clock24Hour] ?: true,
                keepScreenOn = values[Keys.keepScreenOn] ?: true,
                wallpaperMode = values[Keys.wallpaperMode] ?: "gradient_blue"
            )
            val updated = transform(old)
            values[Keys.darkTheme] = updated.darkTheme
            values[Keys.accentArgb] = updated.accentArgb
            values[Keys.clock24Hour] = updated.clock24Hour
            values[Keys.keepScreenOn] = updated.keepScreenOn
            values[Keys.wallpaperMode] = updated.wallpaperMode
        }
    }
}
