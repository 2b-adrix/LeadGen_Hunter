package com.leadgen.hunter.domain.model

data class Lead(
    val id: String,
    val name: String,
    val category: String,
    val address: String,
    val website: String?,
    val iconUrl: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val rating: Double? = null,
    val userRatingsTotal: Int? = null,
    val socialLinks: List<String> = emptyList(),
    val technologies: List<String> = emptyList(),
    val notes: String? = null,
    val status: LeadStatus = LeadStatus.NEW,
    val isFavorite: Boolean = false,
    val metaDescription: String? = null,
    val previewImage: String? = null,
    val followUpDate: Long? = null,
    val history: List<String> = emptyList(),
    val needsWebsite: Boolean = website.isNullOrBlank()
) {
    val isPotentialClient: Boolean = needsWebsite
    
    val priorityScore: Int get() {
        var score = 0
        if (needsWebsite) score += 40
        if (!email.isNullOrBlank()) score += 20
        if (!phone.isNullOrBlank()) score += 15
        if (socialLinks.isNotEmpty()) score += 15
        if ((rating ?: 0.0) < 3.5 && rating != null) score += 10
        return score
    }

    val intelligenceReport: String get() {
        val sb = StringBuilder()
        if (needsWebsite) {
            sb.append("CRITICAL: No digital footprint. High probability for Website + SEO package. ")
        } else {
            sb.append("MODERATE: Existing site detected (${technologies.joinToString()}). Propose a modern UI refresh. ")
        }
        
        if (socialLinks.isEmpty()) {
            sb.append("Social gap detected. Suggest LinkedIn/Instagram branding. ")
        }
        
        if ((rating ?: 5.0) < 4.0) {
            sb.append("Reputation management opportunity. Ratings are below elite standards.")
        }
        
        return sb.toString()
    }
}