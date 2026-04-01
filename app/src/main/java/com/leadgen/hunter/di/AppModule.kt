package com.leadgen.hunter.di

import android.content.Context
import androidx.room.Room
import com.leadgen.hunter.data.local.LeadDao
import com.leadgen.hunter.data.local.LeadDatabase
import com.leadgen.hunter.data.local.PreferenceManager
import com.leadgen.hunter.data.remote.*
import com.leadgen.hunter.data.repository.LeadRepositoryImpl
import com.leadgen.hunter.domain.repository.LeadRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun providePlacesService(okHttpClient: OkHttpClient): PlacesService {
        return Retrofit.Builder()
            .baseUrl(PlacesService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PlacesService::class.java)
    }

    @Provides
    @Singleton
    fun provideOverpassService(okHttpClient: OkHttpClient): OverpassService {
        return Retrofit.Builder()
            .baseUrl(OverpassService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OverpassService::class.java)
    }

    @Provides
    @Singleton
    fun provideLeadDatabase(@ApplicationContext context: Context): LeadDatabase {
        return Room.databaseBuilder(
            context,
            LeadDatabase::class.java,
            "lead_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideLeadDao(db: LeadDatabase): LeadDao = db.leadDao

    @Provides
    @Singleton
    fun provideLeadRepository(
        placesService: PlacesService,
        overpassService: OverpassService,
        scraperService: ScraperService,
        leadDao: LeadDao,
        preferenceManager: PreferenceManager
    ): LeadRepository {
        return LeadRepositoryImpl(placesService, overpassService, scraperService, leadDao, preferenceManager)
    }

    @Provides
    @Singleton
    fun provideConnectivityObserver(@ApplicationContext context: Context): ConnectivityObserver {
        return NetworkConnectivityObserver(context)
    }
}
