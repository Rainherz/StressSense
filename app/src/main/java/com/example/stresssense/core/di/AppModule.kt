package com.example.stresssense.core.di

import android.content.Context
import androidx.room.Room
import com.example.stresssense.data.local.dao.AdviceDao
import com.example.stresssense.data.local.dao.ChatDao
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.data.local.dao.StressDao
import com.example.stresssense.data.local.database.StressSenseDatabase
import com.example.stresssense.data.remote.api.GeminiApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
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

    // ===== Gson =====
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    // ===== Network =====
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(GeminiApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideGeminiApiService(retrofit: Retrofit): GeminiApiService {
        return retrofit.create(GeminiApiService::class.java)
    }

    // ===== Database =====
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StressSenseDatabase {
        return Room.databaseBuilder(
            context,
            StressSenseDatabase::class.java,
            StressSenseDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideStressDao(database: StressSenseDatabase): StressDao {
        return database.stressDao()
    }

    @Provides
    @Singleton
    fun providePhenotypingDao(database: StressSenseDatabase): PhenotypingDao {
        return database.phenotypingDao()
    }

    @Provides
    @Singleton
    fun provideChatDao(database: StressSenseDatabase): ChatDao {
        return database.chatDao()
    }

    @Provides
    @Singleton
    fun provideAdviceDao(database: StressSenseDatabase): AdviceDao {
        return database.adviceDao()
    }
}
