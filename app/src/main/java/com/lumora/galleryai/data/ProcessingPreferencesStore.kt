package com.lumora.galleryai.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.lumoraProcessingPreferences by preferencesDataStore(
    name = "lumora_processing_preferences"
)

data class ProcessingPreferences(
    val lowMemoryMode: Boolean = false
) {
    val maxInputPixels: Long
        get() = ProcessingMemoryBudget.maxInputPixels(lowMemoryMode)
}

/** Separate persisted processing preferences, independent of visual theme settings. */
class ProcessingPreferencesStore(context: Context) {
    private val appContext = context.applicationContext
    private val lowMemoryKey = booleanPreferencesKey("low_memory_processing")

    val settings = appContext.lumoraProcessingPreferences.data.map { preferences ->
        ProcessingPreferences(
            lowMemoryMode = preferences[lowMemoryKey] ?: false
        )
    }

    suspend fun setLowMemoryMode(enabled: Boolean) {
        appContext.lumoraProcessingPreferences.edit { preferences ->
            preferences[lowMemoryKey] = enabled
        }
    }
}