package com.leadgen.hunter.data.repository

import com.leadgen.hunter.data.local.LeadDao
import com.leadgen.hunter.data.local.PreferenceManager
import com.leadgen.hunter.data.local.entity.LeadEntity
import com.leadgen.hunter.data.remote.OverpassService
import com.leadgen.hunter.data.remote.PlacesService
import com.leadgen.hunter.data.remote.ScraperService
import com.leadgen.hunter.domain.model.Lead
import com.leadgen.hunter.domain.repository.LeadRepository
import com.leadgen.hunter.domain.repository.SearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LeadRepositoryImpl @Inject constructor(
    private val placesService: PlacesService,
    private val overpassService: OverpassService,
    private val scraperService: ScraperService,
    private val leadDao: LeadDao,
    private val preferenceManager: PreferenceManager
) : LeadRepository {

    override fun getSavedLeads(): Flow<List<Lead>> {
        return leadDao.getAllLeads().map { entities ->
            entities.map { it.toLead() }
        }
    }

    override suspend fun searchLeads(query: String): SearchResult = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return@withContext SearchResult.Success(emptyList())

        val apiKey = preferenceManager.apiKey.first()
        
        if (apiKey.isNullOrBlank()) {
            return@withContext searchOverpass(cleanQuery)
        }

        val searchResponse = try {
            placesService.searchPlaces(cleanQuery, apiKey)
        } catch (e: Exception) {
            return@withContext searchOverpass(cleanQuery)
        }
        
        if (searchResponse.status == "REQUEST_DENIED" || searchResponse.status == "OVER_QUERY_LIMIT") {
            return@withContext searchOverpass(cleanQuery)
        }
        
        if (searchResponse.status != "OK" && searchResponse.status != "ZERO_RESULTS") {
            return@withContext searchOverpass(cleanQuery)
        }

        val existingLeads = leadDao.getAllLeads().first().associateBy { it.id }

        val leads = searchResponse.results.take(15).map { result ->
            async {
                existingLeads[result.placeId]?.toLead() ?: run {
                    try {
                        val detailsResponse = placesService.getPlaceDetails(result.placeId, apiKey = apiKey)
                        val details = detailsResponse.result

                        var lead = Lead(
                            id = result.placeId,
                            name = details.name,
                            category = if (result.types.contains("university")) "University" 
                                      else if (result.types.contains("college")) "College" 
                                      else "School",
                            address = details.formattedAddress,
                            website = details.website,
                            iconUrl = details.icon,
                            phone = details.phone,
                            latitude = details.geometry?.location?.lat,
                            longitude = details.geometry?.location?.lng,
                            rating = details.rating,
                            userRatingsTotal = details.userRatingsTotal
                        )

                        if (!lead.website.isNullOrBlank()) {
                            val scrapeResult = scraperService.scrapeWebsite(lead.website!!)
                            lead = lead.copy(
                                email = scrapeResult.emails.firstOrNull(),
                                socialLinks = scrapeResult.socialLinks,
                                technologies = scrapeResult.technologies,
                                metaDescription = scrapeResult.metaDescription,
                                previewImage = scrapeResult.previewImage
                            )
                        }
                        
                        saveLead(lead)
                        lead
                    } catch (e: Exception) {
                        Lead(
                            id = result.placeId,
                            name = result.name,
                            category = "School",
                            address = result.formattedAddress,
                            website = null,
                            iconUrl = result.icon,
                            rating = result.rating,
                            userRatingsTotal = result.userRatingsTotal
                        )
                    }
                }
            }
        }.awaitAll()
        
        SearchResult.Success(leads)
    }

    private suspend fun searchOverpass(query: String): SearchResult {
        // MIRROR LIST: Primary, Germany, France, Kumi Systems
        val urls = listOf(
            OverpassService.PRIMARY_URL,
            OverpassService.MIRROR_LZ4,
            OverpassService.MIRROR_Z,
            OverpassService.MIRROR_KUMI
        )
        
        // Strategy: If query is short/single word, try Area search first as it's MUCH lighter for the server
        if (!query.contains(" ")) {
            val areaResult = searchOverpassByArea(query)
            if (areaResult is SearchResult.Success && areaResult.leads.isNotEmpty()) {
                return areaResult
            }
        }

        var lastException: Exception? = null
        for (url in urls) {
            try {
                // Heavier Regex search
                val overpassQuery = "[out:json][timeout:30];(node[\"amenity\"~\"school|university|college\"][\"name\"~\"$query\",i];way[\"amenity\"~\"school|university|college\"][\"name\"~\"$query\",i];rel[\"amenity\"~\"school|university|college\"][\"name\"~\"$query\",i];);out center;"
                val response = overpassService.queryOverpass(url, overpassQuery)
                
                val existingLeads = leadDao.getAllLeads().first().associateBy { it.id }
                val leads = mapOverpassResponse(response, existingLeads)
                
                if (leads.isEmpty()) continue // Try next mirror or fallback to area
                return SearchResult.Success(leads)
            } catch (e: Exception) {
                lastException = e
                continue 
            }
        }
        
        // Final fallback: Try area search one last time if name search failed or timed out
        return searchOverpassByArea(query)
    }

    private suspend fun searchOverpassByArea(areaName: String): SearchResult {
        val urls = listOf(
            OverpassService.PRIMARY_URL,
            OverpassService.MIRROR_LZ4,
            OverpassService.MIRROR_Z,
            OverpassService.MIRROR_KUMI
        )
        
        var lastException: Exception? = null
        for (url in urls) {
            try {
                // Efficient Area search
                val areaQuery = "[out:json][timeout:25];area[name~\"$areaName\",i]->.searchArea;(node[\"amenity\"~\"school|university|college\"](area.searchArea);way[\"amenity\"~\"school|university|college\"](area.searchArea););out center 30;"
                val response = overpassService.queryOverpass(url, areaQuery)
                
                val existingLeads = leadDao.getAllLeads().first().associateBy { it.id }
                val leads = mapOverpassResponse(response, existingLeads)
                
                if (leads.isNotEmpty()) return SearchResult.Success(leads)
            } catch (e: Exception) {
                lastException = e
                continue
            }
        }
        return SearchResult.Error("Hunter failed to connect to all 4 sensors. Check internet. (${lastException?.message})")
    }

    private suspend fun mapOverpassResponse(
        response: com.leadgen.hunter.data.remote.dto.OverpassResponse,
        existingLeads: Map<String, LeadEntity>
    ): List<Lead> {
        return response.elements.map { element ->
            val id = "osm_${element.id}"
            existingLeads[id]?.toLead() ?: run {
                val name = element.tags?.get("name") ?: "Institution"
                val category = when {
                    element.tags?.get("amenity") == "university" -> "University"
                    element.tags?.get("amenity") == "college" -> "College"
                    else -> "School"
                }
                
                var lead = Lead(
                    id = id,
                    name = name,
                    category = category,
                    address = element.tags?.get("addr:city") ?: "Global Registry",
                    website = element.tags?.get("website") ?: element.tags?.get("contact:website"),
                    phone = element.tags?.get("phone") ?: element.tags?.get("contact:phone"),
                    latitude = element.lat ?: 0.0,
                    longitude = element.lon ?: 0.0
                )

                if (!lead.website.isNullOrBlank()) {
                    try {
                        val scrapeResult = scraperService.scrapeWebsite(lead.website!!)
                        lead = lead.copy(
                            email = scrapeResult.emails.firstOrNull(),
                            socialLinks = scrapeResult.socialLinks,
                            technologies = scrapeResult.technologies,
                            metaDescription = scrapeResult.metaDescription
                        )
                    } catch (e: Exception) {}
                }
                saveLead(lead)
                lead
            }
        }
    }

    override suspend fun saveLead(lead: Lead) {
        leadDao.insertLead(LeadEntity.fromLead(lead))
    }

    override suspend fun deleteLead(lead: Lead) {
        leadDao.deleteLead(LeadEntity.fromLead(lead))
    }
}
