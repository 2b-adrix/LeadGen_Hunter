package com.leadgen.hunter.domain.usecase

import com.leadgen.hunter.domain.model.Lead
import com.leadgen.hunter.domain.repository.LeadRepository
import com.leadgen.hunter.data.remote.ScraperService
import javax.inject.Inject

class EnrichLeadUseCase @Inject constructor(
    private val repository: LeadRepository,
    private val scraperService: ScraperService
) {
    suspend operator fun invoke(lead: Lead): Result<Lead> {
        if (lead.website.isNullOrBlank()) return Result.failure(Exception("No website to enrich"))
        
        return try {
            val scrapeResult = scraperService.scrapeWebsite(lead.website)
            val enrichedLead = lead.copy(
                email = scrapeResult.emails.firstOrNull() ?: lead.email,
                phone = scrapeResult.phones.firstOrNull() ?: lead.phone,
                socialLinks = (lead.socialLinks + scrapeResult.socialLinks).distinct(),
                metaDescription = scrapeResult.metaDescription ?: lead.metaDescription,
                previewImage = scrapeResult.previewImage ?: lead.previewImage
            )
            repository.saveLead(enrichedLead)
            Result.success(enrichedLead)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}