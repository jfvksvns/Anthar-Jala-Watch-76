package com.antharjala.watch.di

import android.content.Context
import com.antharjala.watch.data.api.GeminiApiService
import com.antharjala.watch.data.db.AppDatabase
import com.antharjala.watch.data.db.BorewellEntryDao
import com.antharjala.watch.domain.service.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Singleton
    @Provides
    fun provideBorewellDao(database: AppDatabase): BorewellEntryDao {
        return database.borewellDao()
    }

    @Singleton
    @Provides
    fun provideGeminiApiService(): GeminiApiService {
        return Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/v1beta/models/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideWaterStatusService(): WaterStatusService {
        return WaterStatusService()
    }

    @Singleton
    @Provides
    fun provideHeatmapManager(@ApplicationContext context: Context): HeatmapManager {
        return HeatmapManager(context)
    }

    @Singleton
    @Provides
    fun provideAiAnalysisService(geminiApi: GeminiApiService): AiAnalysisService {
        return AiAnalysisService(geminiApi)
    }

    @Singleton
    @Provides
    fun provideAdvancedAiInsightEngine(aiAnalysisService: AiAnalysisService): AdvancedAiInsightEngine {
        return AdvancedAiInsightEngine(aiAnalysisService)
    }
}
