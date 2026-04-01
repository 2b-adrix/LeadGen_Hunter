package com.leadgen.hunter.domain.usecase

import com.leadgen.hunter.domain.model.Lead
import com.leadgen.hunter.domain.repository.LeadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetLeadsUseCase @Inject constructor(
    private val repository: LeadRepository
) {
    operator fun invoke(
        filterByCategory: String? = null,
        sortByNeedsWebsite: Boolean = true
    ): Flow<List<Lead>> {
        return repository.getSavedLeads().map { leads ->
            var filteredLeads = if (filterByCategory != null && filterByCategory != "All") {
                leads.filter { it.category.equals(filterByCategory, ignoreCase = true) }
            } else {
                leads
            }

            if (sortByNeedsWebsite) {
                filteredLeads = filteredLeads.sortedByDescending { it.needsWebsite }
            }

            filteredLeads
        }
    }
}