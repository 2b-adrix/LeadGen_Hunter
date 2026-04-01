package com.leadgen.hunter.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leadgen.hunter.domain.model.Lead
import com.leadgen.hunter.domain.model.LeadStatus
import com.leadgen.hunter.domain.repository.LeadRepository
import com.leadgen.hunter.domain.usecase.EnrichLeadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val repository: LeadRepository,
    private val enrichLeadUseCase: EnrichLeadUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val leadId: String = checkNotNull(savedStateHandle["leadId"])

    private val _isEnriching = MutableStateFlow(false)
    val isEnriching = _isEnriching.asStateFlow()

    val lead = repository.getSavedLeads().map { leads ->
        leads.find { it.id == leadId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun updateNotes(newNotes: String) {
        viewModelScope.launch {
            lead.value?.let { currentLead ->
                val updatedHistory = currentLead.history + createHistoryEntry("Intelligence notes updated")
                repository.saveLead(currentLead.copy(notes = newNotes, history = updatedHistory))
            }
        }
    }

    fun updateStatus(newStatus: LeadStatus) {
        viewModelScope.launch {
            lead.value?.let { currentLead ->
                if (currentLead.status != newStatus) {
                    val updatedHistory = currentLead.history + createHistoryEntry("Pipeline status moved to ${newStatus.name}")
                    repository.saveLead(currentLead.copy(status = newStatus, history = updatedHistory))
                }
            }
        }
    }

    fun updateFollowUpDate(dateMillis: Long) {
        viewModelScope.launch {
            lead.value?.let { currentLead ->
                val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(dateMillis))
                val updatedHistory = currentLead.history + createHistoryEntry("Follow-up scheduled for $dateStr")
                repository.saveLead(currentLead.copy(followUpDate = dateMillis, history = updatedHistory))
            }
        }
    }

    fun enrichLead() {
        val currentLead = lead.value ?: return
        viewModelScope.launch {
            _isEnriching.value = true
            val result = enrichLeadUseCase(currentLead)
            result.onSuccess { enriched ->
                val updatedHistory = enriched.history + createHistoryEntry("Data enrichment triggered. New intel extracted.")
                repository.saveLead(enriched.copy(history = updatedHistory))
            }
            _isEnriching.value = false
        }
    }

    private fun createHistoryEntry(action: String): String {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        return "$timestamp: $action"
    }
}