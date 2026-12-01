package com.dam.passportapp

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.dam.passportapp.datastore.PreferenceKeys
import com.dam.passportapp.datastore.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class PassportApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Read the saved mode before the first screen is drawn (one tiny blocking read)
        val darkMode = runBlocking {
            dataStore.data.first()[PreferenceKeys.DARK_MODE] ?: PreferenceKeys.DEFAULT_DARK_MODE
        }
        AppCompatDelegate.setDefaultNightMode(
            if (darkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
