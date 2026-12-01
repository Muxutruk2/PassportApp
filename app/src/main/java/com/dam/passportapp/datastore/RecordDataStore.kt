package com.dam.passportapp.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "record")

class RecordDataStore(private val context: Context) {

    companion object {
        val RECORD_KEY = intPreferencesKey("record")
    }

    val recordScore: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[RECORD_KEY] ?: 0
        }

    suspend fun saveRecordScore(score: Int) {
        context.dataStore.edit { preferences ->
            preferences[RECORD_KEY] = score
        }
    }
}
