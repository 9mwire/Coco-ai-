package com.example.data.api

import com.example.BuildConfig
import com.example.data.model.GenerateContentRequest
import com.example.data.model.GenerateContentResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/** Gemini credentials remain on the server, never inside the Android APK. */
interface GeminiApiService {
    @POST("analyze")
    suspend fun generateContent(@Body request: GenerateContentRequest): GenerateContentResponse
}

object RetrofitClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    val service: GeminiApiService by lazy {
        val configuredUrl = BuildConfig.COCO_API_BASE_URL.trim()
        require(configuredUrl.startsWith("https://") && configuredUrl.endsWith("/")) {
            "Configure COCO_API_BASE_URL as an HTTPS URL ending in /"
        }
        Retrofit.Builder()
            .baseUrl(configuredUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}
