package com.leadgen.hunter.data.remote

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker.Result
import com.leadgen.hunter.domain.repository.LeadRepository
import com.leadgen.hunter.domain.usecase.EnrichLeadUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class EnrichmentWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: LeadRepository,
    private val enrichLeadUseCase: EnrichLeadUseCase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val leads = repository.getSavedLeads().first()
            // Enrich top 3 highest priority leads that need websites
            leads.filter { it.needsWebsite }
                .sortedByDescending { it.priorityScore }
                .take(3)
                .forEach { lead ->
                    enrichLeadUseCase(lead)
                }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}