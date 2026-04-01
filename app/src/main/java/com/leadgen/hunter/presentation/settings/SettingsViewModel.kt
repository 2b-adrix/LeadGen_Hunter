package com.leadgen.hunter.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leadgen.hunter.data.local.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    val apiKey = preferenceManager.apiKey.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ""
    )

    val searchHistory = preferenceManager.searchHistory.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun updateApiKey(key: String) {
        viewModelScope.launch {
            preferenceManager.updateApiKey(key)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            preferenceManager.clearHistory()
        }
    }
}