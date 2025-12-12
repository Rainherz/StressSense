package com.example.stresssense.data.remote.api

import com.example.stresssense.data.remote.dto.GeminiRequest
import com.example.stresssense.data.remote.dto.GeminiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit interface for Gemini AI API
 */
interface GeminiApiService {

    /**
     * Generate content using Gemini API
     * Using gemini-1.5-flash for better availability
     */
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>

    /**
     * Generate content with streaming (for chat)
     */
    @POST("v1beta/models/gemini-2.5-flash:streamGenerateContent")
    suspend fun streamGenerateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>

    companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com/"
    }
}
