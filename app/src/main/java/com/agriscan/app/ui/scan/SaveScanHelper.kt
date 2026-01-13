package com.agriscan.app.ui.scan

import android.content.Context
import android.util.Log
import com.agriscan.app.data.scan.ScanRepository
import com.agriscan.app.data.scan.CreateScanRequest
import com.agriscan.app.data.auth.SessionManager
import com.agriscan.app.data.plantdisease.PlantDiseaseResponse
import com.agriscan.app.data.groq.DiseaseAnalysisResponse
import com.agriscan.app.utils.LocationHelper
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlin.math.roundToInt

/**
 * Save scan results to Supabase database
 */
suspend fun saveScanToSupabase(
    context: Context,
    scanRepository: ScanRepository,
    sessionManager: SessionManager,
    response: PlantDiseaseResponse,
    aiRecommendations: DiseaseAnalysisResponse?
) {
    Log.d("ScanActivity", "==========================================")
    Log.d("ScanActivity", "🔄 Starting saveScanToSupabase...")
    
    try {
        // Get user ID from session
        val userId = sessionManager.getUserId()
        Log.d("ScanActivity", "📋 User ID from session: $userId")
        
        if (userId == null) {
            Log.e("ScanActivity", "❌ USER NOT LOGGED IN - Cannot save scan without user_id")
            Log.e("ScanActivity", "Please ensure user logs in before scanning")
            return
        }
        
        // Prepare scan data
        val speciesName = response.species?.label ?: "Unknown"
        val diseaseName = response.disease?.label ?: "Unknown"
        val speciesConf = ((response.species?.confidence ?: 0f) * 100).roundToInt()
        val diseaseConf = ((response.disease?.confidence ?: 0f) * 100).roundToInt()
        val overallConf = (speciesConf + diseaseConf) / 2
        
        Log.d("ScanActivity", "📊 Scan Data:")
        Log.d("ScanActivity", "   Species: $speciesName (${speciesConf}%)")
        Log.d("ScanActivity", "   Disease: $diseaseName (${diseaseConf}%)")
        Log.d("ScanActivity", "   Overall Confidence: $overallConf%")
        
        val isHealthy = diseaseName.lowercase().contains("healthy")
        val result = if (isHealthy) "Healthy" else diseaseName
        
        // Serialize AI response to JSON
        val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
        val aiResponseJson = try {
            val jsonString = json.encodeToString(response)
            Log.d("ScanActivity", "✅ AI Response serialized successfully (${jsonString.length} chars)")
            jsonString
        } catch (e: Exception) {
            Log.e("ScanActivity", "⚠️ Failed to serialize AI response: ${e.message}")
            e.printStackTrace()
            null
        }
        
        // Determine groq analysis status
        val groqStatus = when {
            aiRecommendations != null -> "completed"
            else -> "failed"
        }
        
        Log.d("ScanActivity", "🤖 AI Recommendations:")
        Log.d("ScanActivity", "   Status: $groqStatus")
        Log.d("ScanActivity", "   About Disease: ${aiRecommendations?.aboutDisease?.take(50)}...")
        Log.d("ScanActivity", "   Treatments: ${aiRecommendations?.treatmentRecommendations?.take(50)}...")
        Log.d("ScanActivity", "   Prevention: ${aiRecommendations?.preventionTips?.take(50)}...")
        
        // Generate treatment recommendation
        val treatment = generateTreatment(diseaseName, isHealthy)
        
        // Get GPS coordinates
        val locationHelper = LocationHelper(context)
        val location = locationHelper.getCurrentLocation() ?: "Location unavailable"
        Log.d("ScanActivity", "📍 Location: $location")
        
        val scanRequest = CreateScanRequest(
            user_id = userId,
            image_url = null,
            result = result,
            confidence = overallConf,
            treatment = treatment,
            location = location,
            points_used = 5,
            species = speciesName,
            disease = diseaseName,
            species_confidence = speciesConf,
            disease_confidence = diseaseConf,
            ai_response = aiResponseJson,
            about_disease = aiRecommendations?.aboutDisease,
            treatment_recommendations = aiRecommendations?.treatmentRecommendations,
            prevention_tips = aiRecommendations?.preventionTips,
            groq_response = aiRecommendations?.rawResponse,
            groq_analysis_status = groqStatus
        )
        
        Log.d("ScanActivity", "💾 Attempting to save to Supabase...")
        
        // Save to Supabase
        val saveResult = scanRepository.saveScan(scanRequest)
        saveResult.fold(
            onSuccess = { savedScan ->
                Log.d("ScanActivity", "✅✅✅ SCAN SAVED SUCCESSFULLY! ✅✅✅")
                Log.d("ScanActivity", "   Scan ID: ${savedScan.id}")
                Log.d("ScanActivity", "   Created At: ${savedScan.created_at}")
                Log.d("ScanActivity", "==========================================")
            },
            onFailure = { exception ->
                Log.e("ScanActivity", "❌❌❌ FAILED TO SAVE SCAN ❌❌❌")
                Log.e("ScanActivity", "   Error: ${exception.message}")
                Log.e("ScanActivity", "   Error Class: ${exception.javaClass.simpleName}")
                exception.printStackTrace()
                Log.e("ScanActivity", "==========================================")
            }
        )
        
    } catch (e: Exception) {
        Log.e("ScanActivity", "❌ EXCEPTION in saveScanToSupabase")
        Log.e("ScanActivity", "   Error: ${e.message}")
        Log.e("ScanActivity", "   Error Class: ${e.javaClass.simpleName}")
        e.printStackTrace()
        Log.e("ScanActivity", "==========================================")
    }
}

/**
 * Generate treatment recommendation based on disease
 */
private fun generateTreatment(disease: String, isHealthy: Boolean): String {
    if (isHealthy) {
        return "Continue regular care routine. Monitor plant health regularly."
    }
    
    val diseaseLower = disease.lowercase().replace(" ", "_")
    
    return when {
        diseaseLower.contains("bacterial_spot") || diseaseLower.contains("bacterial") -> 
            "Apply copper-based bactericide. Remove affected leaves and improve air circulation."
        
        diseaseLower.contains("early_blight") || diseaseLower.contains("blight") -> 
            "Use fungicide with chlorothalonil or copper. Remove lower leaves and mulch around plants."
        
        diseaseLower.contains("late_blight") -> 
            "Apply fungicide immediately. Remove affected plants and avoid overhead watering."
        
        diseaseLower.contains("leaf_mold") || diseaseLower.contains("mold") -> 
            "Improve ventilation and reduce humidity. Apply fungicide if severe."
        
        diseaseLower.contains("septoria") -> 
            "Use fungicide with chlorothalonil. Remove affected leaves and avoid overhead watering."
        
        diseaseLower.contains("spider_mites") || diseaseLower.contains("mite") -> 
            "Spray with water or insecticidal soap. Increase humidity around plants."
        
        diseaseLower.contains("target_spot") || diseaseLower.contains("spot") -> 
            "Apply fungicide and improve air circulation. Remove affected leaves."
        
        diseaseLower.contains("yellow_leaf_curl") || diseaseLower.contains("curl") -> 
            "Remove affected plants immediately. Control whiteflies to prevent spread."
        
        diseaseLower.contains("mosaic_virus") || diseaseLower.contains("mosaic") -> 
            "Remove infected plants. Control aphids and disinfect tools."
        
        diseaseLower.contains("powdery_mildew") || diseaseLower.contains("mildew") -> 
            "Apply sulfur-based fungicide. Improve air circulation and avoid overhead watering."
        
        diseaseLower.contains("rust") -> 
            "Apply fungicide with copper or sulfur. Remove affected leaves and improve ventilation."
        
        diseaseLower.contains("scab") -> 
            "Apply fungicide during wet periods. Remove infected leaves and improve sanitation."
        
        else -> 
            "Monitor plant closely and consult agricultural extension service for treatment of $disease."
    }
}
