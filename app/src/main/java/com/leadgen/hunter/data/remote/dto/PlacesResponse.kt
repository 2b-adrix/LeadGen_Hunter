package com.leadgen.hunter.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PlacesSearchResponse(
    @SerializedName("results") val results: List<PlaceSearchResult>,
    @SerializedName("status") val status: String
)

data class PlaceSearchResult(
    @SerializedName("place_id") val placeId: String,
    @SerializedName("name") val name: String,
    @SerializedName("formatted_address") val formattedAddress: String,
    @SerializedName("types") val types: List<String>,
    @SerializedName("icon") val icon: String?,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("user_ratings_total") val userRatingsTotal: Int?
)

data class PlaceDetailsResponse(
    @SerializedName("result") val result: PlaceDetails,
    @SerializedName("status") val status: String
)

data class PlaceDetails(
    @SerializedName("name") val name: String,
    @SerializedName("formatted_address") val formattedAddress: String,
    @SerializedName("website") val website: String?,
    @SerializedName("international_phone_number") val phone: String?,
    @SerializedName("geometry") val geometry: Geometry?,
    @SerializedName("icon") val icon: String?,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("user_ratings_total") val userRatingsTotal: Int?
)

data class Geometry(
    @SerializedName("location") val location: Location
)

data class Location(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lng") val lng: Double
)