package com.leadgen.hunter.domain.repository

import com.leadgen.hunter.domain.model.Lead
import kotlinx.coroutines.flow.Flow

interface LeadRepository {
    fun getSavedLeads(): Flow<List<Lead>>
    suspend fun searchLeads(query: String): SearchResult
    suspend fun saveLead(lead: Lead)
    suspend fun deleteLead(lead: Lead)
}

sealed class SearchResult {
    data class Success(val leads: List<Lead>) : SearchResult()
    data class Error(val message: String) : SearchResult()
    object NoApiKey : SearchResult()
}