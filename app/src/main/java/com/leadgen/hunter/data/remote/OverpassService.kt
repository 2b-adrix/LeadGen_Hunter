package com.leadgen.hunter.data.remote

import com.leadgen.hunter.data.remote.dto.OverpassResponse
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface OverpassService {
    @GET
    suspend fun queryOverpass(
        @Url url: String,
        @Query("data") query: String
    ): OverpassResponse

    companion object {
        const val PRIMARY_URL = "https://overpass-api.de/api/interpreter"
        const val MIRROR_LZ4 = "https://lz4.overpass-api.de/api/interpreter"
        const val MIRROR_Z = "https://z.overpass-api.de/api/interpreter"
        const val MIRROR_KUMI = "https://overpass.kumi.systems/api/interpreter"
        
        const val BASE_URL = "https://overpass-api.de/api/" // Default for Retrofit init
    }
}
