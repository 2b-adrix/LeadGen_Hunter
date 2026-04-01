package com.leadgen.hunter.data.remote

import com.leadgen.hunter.data.remote.dto.PlaceDetailsResponse
import com.leadgen.hunter.data.remote.dto.PlacesSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesService {
    @GET("place/textsearch/json")
    suspend fun searchPlaces(
        @Query("query") query: String,
        @Query("key") apiKey: String
    ): PlacesSearchResponse

    @GET("place/details/json")
    suspend fun getPlaceDetails(
        @Query("place_id") placeId: String,
        @Query("fields") fields: String = "name,formatted_address,website,international_phone_number,geometry",
        @Query("key") apiKey: String
    ): PlaceDetailsResponse

    companion object {
        const val BASE_URL = "https://maps.googleapis.com/maps/api/"
    }
}