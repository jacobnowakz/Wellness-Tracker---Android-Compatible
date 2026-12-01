package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wellness_prefs")

enum class AppTheme(
    val displayName: String,
    val description: String,
    val isDark: Boolean
) {
    SAGE("Sage", "Soft greens, warm whites", false),
    AMBER("Amber", "Warm golds, cream backgrounds", false),
    OCEAN("Ocean", "Light blues, seafoam whites", false),
    CHARCOAL("Charcoal", "Deep grays, subtle accents", true),
    MIDNIGHT("Midnight", "Rich navy, violet accents", true),
    EMBER("Ember", "Dark bg, warm orange accents", true)
}

class PreferencesManager(private val context: Context) {

    private object Keys {
        val CURRENT_USER_ID = longPreferencesKey("current_user_id")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val DISMISSED_SATURDAY_DATE = stringPreferencesKey("dismissed_saturday_date")
    }

    val currentUserIdFlow: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[Keys.CURRENT_USER_ID]
    }

    val selectedThemeFlow: Flow<AppTheme> = context.dataStore.data.map { prefs ->
        val name = prefs[Keys.SELECTED_THEME]
        AppTheme.entries.firstOrNull { it.name == name } ?: AppTheme.SAGE
    }

    val dismissedSaturdayDateFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.DISMISSED_SATURDAY_DATE]
    }

    suspend fun setCurrentUserId(userId: Long?) {
        context.dataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.CURRENT_USER_ID)
            } else {
                prefs[Keys.CURRENT_USER_ID] = userId
            }
        }
    }

    suspend fun setSelectedTheme(theme: AppTheme) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME] = theme.name
        }
    }

    suspend fun dismissSaturdayReminder(dateIso: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DISMISSED_SATURDAY_DATE] = dateIso
        }
    }
}
