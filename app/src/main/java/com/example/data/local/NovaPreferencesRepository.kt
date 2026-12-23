package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AiQuickAction
import com.example.data.model.NewsCategory
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.novaDataStore by preferencesDataStore(name = "nova_settings")

class NovaPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val DEFAULT_AI_STYLE = stringPreferencesKey("default_ai_style")
        val FOLLOWED_CATEGORIES = stringSetPreferencesKey("followed_categories")
        val MORNING_ENABLED = booleanPreferencesKey("morning_enabled")
        val MORNING_HOUR = intPreferencesKey("morning_hour")
        val MORNING_MINUTE = intPreferencesKey("morning_minute")
        val BREAKING_ENABLED = booleanPreferencesKey("breaking_enabled")
        val SPACE_EVENTS_ENABLED = booleanPreferencesKey("space_events_enabled")
        val AI_TECH_ENABLED = booleanPreferencesKey("ai_tech_enabled")
        val STARTUP_ENABLED = booleanPreferencesKey("startup_enabled")
        val EVENING_ENABLED = booleanPreferencesKey("evening_enabled")
        val EVENING_HOUR = intPreferencesKey("evening_hour")
        val EVENING_MINUTE = intPreferencesKey("evening_minute")
        val OBSERVER_CITY = stringPreferencesKey("observer_city")
        val OBSERVER_LAT = doublePreferencesKey("observer_lat")
        val OBSERVER_LON = doublePreferencesKey("observer_lon")
    }

    val settingsFlow: Flow<UserSettings> = context.novaDataStore.data.map { prefs ->
        val savedCategories = prefs[Keys.FOLLOWED_CATEGORIES]
        val categories = if (savedCategories.isNullOrEmpty()) {
            NewsCategory.entries.toSet()
        } else {
            savedCategories.mapNotNull { name ->
                runCatching { NewsCategory.valueOf(name) }.getOrNull()
            }.toSet().ifEmpty { NewsCategory.entries.toSet() }
        }
        UserSettings(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            defaultAiStyle = prefs[Keys.DEFAULT_AI_STYLE]?.let {
                runCatching { AiQuickAction.valueOf(it) }.getOrNull()
            } ?: AiQuickAction.HINGLISH,
            followedCategories = categories,
            morningBriefingEnabled = prefs[Keys.MORNING_ENABLED] ?: true,
            morningHour = prefs[Keys.MORNING_HOUR] ?: 8,
            morningMinute = prefs[Keys.MORNING_MINUTE] ?: 0,
            breakingUpdatesEnabled = prefs[Keys.BREAKING_ENABLED] ?: true,
            spaceEventsEnabled = prefs[Keys.SPACE_EVENTS_ENABLED] ?: true,
            aiTechEnabled = prefs[Keys.AI_TECH_ENABLED] ?: true,
            startupIdeaEnabled = prefs[Keys.STARTUP_ENABLED] ?: false,
            eveningSummaryEnabled = prefs[Keys.EVENING_ENABLED] ?: true,
            eveningHour = prefs[Keys.EVENING_HOUR] ?: 20,
            eveningMinute = prefs[Keys.EVENING_MINUTE] ?: 30,
            observerCity = prefs[Keys.OBSERVER_CITY] ?: "New Delhi, IN",
            observerLat = prefs[Keys.OBSERVER_LAT] ?: 28.6139,
            observerLon = prefs[Keys.OBSERVER_LON] ?: 77.2090
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setDefaultAiStyle(style: AiQuickAction) {
        context.novaDataStore.edit { it[Keys.DEFAULT_AI_STYLE] = style.name }
    }

    suspend fun toggleCategory(category: NewsCategory) {
        context.novaDataStore.edit { prefs ->
            val current = prefs[Keys.FOLLOWED_CATEGORIES]?.toMutableSet()
                ?: NewsCategory.entries.map { it.name }.toMutableSet()
            if (current.contains(category.name)) {
                if (current.size > 1) current.remove(category.name)
            } else {
                current.add(category.name)
            }
            prefs[Keys.FOLLOWED_CATEGORIES] = current
        }
    }

    suspend fun setNotificationToggle(key: String, enabled: Boolean) {
        context.novaDataStore.edit { prefs ->
            when (key) {
                "morning" -> prefs[Keys.MORNING_ENABLED] = enabled
                "breaking" -> prefs[Keys.BREAKING_ENABLED] = enabled
                "space" -> prefs[Keys.SPACE_EVENTS_ENABLED] = enabled
                "ai" -> prefs[Keys.AI_TECH_ENABLED] = enabled
                "startup" -> prefs[Keys.STARTUP_ENABLED] = enabled
                "evening" -> prefs[Keys.EVENING_ENABLED] = enabled
            }
        }
    }

    suspend fun setMorningTime(hour: Int, minute: Int) {
        context.novaDataStore.edit { prefs ->
            prefs[Keys.MORNING_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.MORNING_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setEveningTime(hour: Int, minute: Int) {
        context.novaDataStore.edit { prefs ->
            prefs[Keys.EVENING_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.EVENING_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setObserverLocation(city: String, lat: Double, lon: Double) {
        context.novaDataStore.edit { prefs ->
            prefs[Keys.OBSERVER_CITY] = city
            prefs[Keys.OBSERVER_LAT] = lat
            prefs[Keys.OBSERVER_LON] = lon
        }
    }
}
