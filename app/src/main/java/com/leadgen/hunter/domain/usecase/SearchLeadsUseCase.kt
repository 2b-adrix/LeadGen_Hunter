package com.leadgen.hunter.domain.usecase

import com.leadgen.hunter.domain.repository.LeadRepository
import com.leadgen.hunter.domain.repository.SearchResult
import javax.inject.Inject

class SearchLeadsUseCase @Inject constructor(
    private val repository: LeadRepository
) {
    suspend operator fun invoke(query: String): SearchResult {
        return try {
            repository.searchLeads(query)
        } catch (e: Exception) {
            SearchResult.Error(e.message ?: "An unexpected error occurred")
        }
    }
}