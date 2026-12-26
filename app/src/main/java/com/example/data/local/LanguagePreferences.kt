package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.missionPrefs by preferencesDataStore(name = "mission_prefs")

class LanguagePreferences(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("selected_language")
    private val keyLanguageChosen = booleanPreferencesKey("language_chosen")

    val selectedLanguage: Flow<String> = context.missionPrefs.data.map { prefs ->
        prefs[keyLanguage] ?: "en"
    }

    val hasChosenLanguage: Flow<Boolean> = context.missionPrefs.data.map { prefs ->
        prefs[keyLanguageChosen] ?: false
    }

    suspend fun setLanguage(lang: String) {
        context.missionPrefs.edit { prefs ->
            prefs[keyLanguage] = if (lang == "hi") "hi" else "en"
            prefs[keyLanguageChosen] = true
        }
    }
}
