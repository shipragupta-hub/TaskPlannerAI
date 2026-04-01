package com.taskplanner.ai.ui.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    companion object {
        val KEY_API_KEY = stringPreferencesKey("gemini_api_key")
        val KEY_REFLECTION_HOUR = intPreferencesKey("reflection_hour")
        val KEY_SPEECH_RATE = stringPreferencesKey("speech_rate")
    }

    val apiKey = dataStore.data
        .map { it[stringPreferencesKey("gemini_api_key")] ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val reflectionHour = dataStore.data
        .map { it[KEY_REFLECTION_HOUR] ?: 20 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20)

    val speechRate = dataStore.data
        .map { it[KEY_SPEECH_RATE] ?: "1.0" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "1.0")

    fun saveApiKey(key: String) = viewModelScope.launch {
        dataStore.edit { it[stringPreferencesKey("gemini_api_key")] = key }
    }

    fun saveReflectionHour(hour: Int) = viewModelScope.launch {
        dataStore.edit { it[KEY_REFLECTION_HOUR] = hour }
    }

    fun saveSpeechRate(rate: String) = viewModelScope.launch {
        dataStore.edit { it[KEY_SPEECH_RATE] = rate }
    }
}
