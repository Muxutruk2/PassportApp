package com.dam.passportapp.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

// One single DataStore for the whole app (settings, last search, last region...).
// It must be declared once, at top level.
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "passportapp_prefs")

object PreferenceKeys {
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val COLUMNS = intPreferencesKey("columns")
    val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")

    const val DEFAULT_DARK_MODE = false
    const val DEFAULT_COLUMNS = 2
    const val DEFAULT_BEST_QUIZ_SCORE = 0
}
