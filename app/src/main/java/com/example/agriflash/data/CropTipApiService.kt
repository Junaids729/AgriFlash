package com.example.agriflash.data

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.POST

@Serializable
data class AiRequest(val prompt: String)

interface CropTipApiService {
    @POST("generate-tip") // Replace with your actual endpoint
    suspend fun getAiTip(@Body request: AiRequest): CropTip

    companion object {
        private const val BASE_URL = "https://your-ai-backend.com/" // Replace with your actual base URL

        fun create(): CropTipApiService {
            val json = Json { ignoreUnknownKeys = true }
            val contentType = "application/json".toMediaType()
            
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
                .create(CropTipApiService::class.java)
        }
    }
}
