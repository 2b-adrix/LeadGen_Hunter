package com.leadgen.hunter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.leadgen.hunter.domain.model.Lead
import com.leadgen.hunter.domain.model.LeadStatus

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val address: String,
    val website: String?,
    val iconUrl: String?,
    val email: String?,
    val phone: String?,
    val latitude: Double?,
    val longitude: Double?,
    val rating: Double?,
    val userRatingsTotal: Int?,
    val notes: String?,
    val status: String,
    val isFavorite: Boolean,
    val metaDescription: String?,
    val previewImage: String?,
    val followUpDate: Long?,
    val history: List<String>,
    val technologies: List<String>,
    val needsWebsite: Boolean,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toLead() = Lead(
        id = id,
        name = name,
        category = category,
        address = address,
        website = website,
        iconUrl = iconUrl,
        email = email,
        phone = phone,
        latitude = latitude,
        longitude = longitude,
        rating = rating,
        userRatingsTotal = userRatingsTotal,
        notes = notes,
        status = try { LeadStatus.valueOf(status) } catch (e: Exception) { LeadStatus.NEW },
        isFavorite = isFavorite,
        metaDescription = metaDescription,
        previewImage = previewImage,
        followUpDate = followUpDate,
        history = history,
        technologies = technologies,
        needsWebsite = needsWebsite
    )

    companion object {
        fun fromLead(lead: Lead) = LeadEntity(
            id = lead.id,
            name = lead.name,
            category = lead.category,
            address = lead.address,
            website = lead.website,
            iconUrl = lead.iconUrl,
            email = lead.email,
            phone = lead.phone,
            latitude = lead.latitude,
            longitude = lead.longitude,
            rating = lead.rating,
            userRatingsTotal = lead.userRatingsTotal,
            notes = lead.notes,
            status = lead.status.name,
            isFavorite = lead.isFavorite,
            metaDescription = lead.metaDescription,
            previewImage = lead.previewImage,
            followUpDate = lead.followUpDate,
            history = lead.history,
            technologies = lead.technologies,
            needsWebsite = lead.needsWebsite
        )
    }
}