package com.agriscan.app.data.plantdisease

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.io.File

class PlantDiseaseRepository {
    private val TAG = "PlantDiseaseRepository"
    
    // Hugging Face Space API endpoint
    // The correct endpoint is /predict (not /api/predict)
    private val API_ENDPOINT = "https://aziz03-plant-disease-api.hf.space/predict"
    
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
                isLenient = true
            })
        }
        install(Logging) {
            level = LogLevel.INFO
        }
    }
    
    /**
     * Analyze plant image for disease detection
     * @param imageFile The image file to analyze
     * @return Result containing prediction data or error
     */
    suspend fun analyzePlantImage(imageFile: File): Result<PlantDiseaseResponse> {
        return try {
            Log.d(TAG, "Sending image to API: ${imageFile.name}, size: ${imageFile.length()} bytes")
            
            val imageBytes = imageFile.readBytes()
            
            val response = client.post(API_ENDPOINT) {
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("file", imageBytes, io.ktor.http.Headers.build {
                                append(io.ktor.http.HttpHeaders.ContentType, "image/jpeg")
                                append(io.ktor.http.HttpHeaders.ContentDisposition, "filename=\"${imageFile.name}\"")
                            })
                        }
                    )
                )
                header(HttpHeaders.Accept, "application/json")
            }
            
            if (response.status.value in 200..299) {
                val responseBody = response.body<String>()
                Log.d(TAG, "API Response: $responseBody")
                
                // Parse the API response
                val json = Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    coerceInputValues = true
                }
                
                val diseaseResponse = json.decodeFromString<PlantDiseaseResponse>(responseBody)
                Log.d(TAG, "✅ Analysis successful - Species: ${diseaseResponse.species?.label}, Disease: ${diseaseResponse.disease?.label}")
                Result.success(diseaseResponse)
            } else {
                val errorBody = try {
                    response.body<String>()
                } catch (e: Exception) {
                    "Unable to read error body"
                }
                val errorMessage = "API returned status: ${response.status.value} - $errorBody"
                Log.e(TAG, errorMessage)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing image: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Alternative method using image bytes directly
     */
    suspend fun analyzePlantImageBytes(imageBytes: ByteArray, fileName: String = "image.jpg"): Result<PlantDiseaseResponse> {
        return try {
            Log.d(TAG, "Sending image bytes to API: size: ${imageBytes.size} bytes")
            
            val response = client.post(API_ENDPOINT) {
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("file", imageBytes, io.ktor.http.Headers.build {
                                append(io.ktor.http.HttpHeaders.ContentType, "image/jpeg")
                                append(io.ktor.http.HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                            })
                        }
                    )
                )
                header(HttpHeaders.Accept, "application/json")
            }
            
            if (response.status.value in 200..299) {
                val responseBody = response.body<String>()
                Log.d(TAG, "API Response: $responseBody")
                
                val json = Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    coerceInputValues = true
                }
                
                val diseaseResponse = json.decodeFromString<PlantDiseaseResponse>(responseBody)
                Log.d(TAG, "✅ Analysis successful - Species: ${diseaseResponse.species?.label}, Disease: ${diseaseResponse.disease?.label}")
                Result.success(diseaseResponse)
            } else {
                val errorMessage = "API returned status: ${response.status.value}"
                Log.e(TAG, errorMessage)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing image: ${e.message}", e)
            Result.failure(e)
        }
    }
}
