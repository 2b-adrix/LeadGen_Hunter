package com.leadgen.hunter.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leadgen.hunter.data.local.PreferenceManager
import com.leadgen.hunter.data.remote.ConnectivityObserver
import com.leadgen.hunter.domain.model.Lead
import com.leadgen.hunter.domain.model.LeadStatus
import com.leadgen.hunter.domain.repository.SearchResult
import com.leadgen.hunter.domain.usecase.GetLeadsUseCase
import com.leadgen.hunter.domain.usecase.SearchLeadsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class SortOrder {
    NEWEST,
    NAME,
    STATUS,
    SCORE,
    OPPORTUNITY
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getLeadsUseCase: GetLeadsUseCase,
    private val searchLeadsUseCase: SearchLeadsUseCase,
    private val repository: com.leadgen.hunter.domain.repository.LeadRepository,
    private val connectivityObserver: ConnectivityObserver,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _selectedStatus = MutableStateFlow<LeadStatus?>(null)
    val selectedStatus = _selectedStatus.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.SCORE)
    val sortOrder = _sortOrder.asStateFlow()

    private val _showOnlyFavorites = MutableStateFlow(false)
    val showOnlyFavorites = _showOnlyFavorites.asStateFlow()

    private val _selectedLeadIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedLeadIds = _selectedLeadIds.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _noApiKey = MutableStateFlow(false)
    val noApiKey = _noApiKey.asStateFlow()

    val searchHistory = preferenceManager.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val connectivity = connectivityObserver.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConnectivityObserver.Status.Available)

    val leads = combine(
        getLeadsUseCase(),
        _selectedCategory,
        _selectedStatus,
        _sortOrder,
        _showOnlyFavorites
    ) { leads, category, status, sort, onlyFavs ->
        var filtered = leads
        
        if (category != "All") {
            filtered = filtered.filter { it.category.equals(category, true) }
        }
        
        if (status != null) {
            filtered = filtered.filter { it.status == status }
        }
        
        if (onlyFavs) {
            filtered = filtered.filter { it.isFavorite }
        }
        
        when (sort) {
            SortOrder.NEWEST -> filtered
            SortOrder.NAME -> filtered.sortedBy { it.name }
            SortOrder.STATUS -> filtered.sortedBy { it.status.ordinal }
            SortOrder.SCORE -> filtered.sortedByDescending { it.priorityScore }
            SortOrder.OPPORTUNITY -> filtered.sortedByDescending { it.needsWebsite }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stats = leads.map { list ->
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        LeadStats(
            total = list.size,
            opportunities = list.count { it.needsWebsite },
            interested = list.count { it.status == LeadStatus.INTERESTED },
            dueToday = list.count { it.followUpDate != null && it.followUpDate >= today && it.followUpDate < today + 86400000 }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LeadStats())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        _error.value = null
    }

    fun onCategoryChange(category: String) {
        _selectedCategory.value = category
    }

    fun onStatusFilterChange(status: LeadStatus?) {
        _selectedStatus.value = if (_selectedStatus.value == status) null else status
    }

    fun onSortOrderChange(order: SortOrder) {
        _sortOrder.value = order
    }

    fun toggleFavoritesFilter() {
        _showOnlyFavorites.value = !_showOnlyFavorites.value
    }

    fun toggleFavorite(lead: Lead) {
        viewModelScope.launch {
            repository.saveLead(lead.copy(isFavorite = !lead.isFavorite))
        }
    }

    fun toggleLeadSelection(leadId: String) {
        _selectedLeadIds.value = if (_selectedLeadIds.value.contains(leadId)) {
            _selectedLeadIds.value - leadId
        } else {
            _selectedLeadIds.value + leadId
        }
    }

    fun clearSelection() {
        _selectedLeadIds.value = emptySet()
    }

    fun updateBulkStatus(status: LeadStatus) {
        viewModelScope.launch {
            val currentLeads = leads.value
            val toUpdate = currentLeads.filter { _selectedLeadIds.value.contains(it.id) }
            toUpdate.forEach {
                repository.saveLead(it.copy(status = status))
            }
            clearSelection()
        }
    }

    fun deleteSelectedLeads() {
        viewModelScope.launch {
            val currentLeads = leads.value
            val toDelete = currentLeads.filter { _selectedLeadIds.value.contains(it.id) }
            toDelete.forEach {
                repository.deleteLead(it)
            }
            clearSelection()
        }
    }

    fun search(query: String = _searchQuery.value) {
        if (query.isBlank()) return
        if (connectivity.value != ConnectivityObserver.Status.Available) return
        
        _searchQuery.value = query
        
        viewModelScope.launch {
            _isSearching.value = true
            _error.value = null
            _noApiKey.value = false
            
            when (val result = searchLeadsUseCase(query)) {
                is SearchResult.Success -> {
                    if (result.leads.isEmpty()) {
                        _error.value = "No results found for this query."
                    } else {
                        preferenceManager.addSearchQuery(query)
                    }
                }
                is SearchResult.Error -> {
                    _error.value = result.message
                }
                is SearchResult.NoApiKey -> {
                    _noApiKey.value = true
                }
            }
            _isSearching.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun deleteLead(lead: Lead) {
        viewModelScope.launch {
            repository.deleteLead(lead)
        }
    }
}

data class LeadStats(
    val total: Int = 0,
    val opportunities: Int = 0,
    val interested: Int = 0,
    val dueToday: Int = 0
)