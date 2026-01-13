package com.agriscan.app.utils

import android.content.Context
import com.agriscan.app.R
import java.util.Locale

/**
 * Utility object for translating crop and disease names
  * Maps English names from API/database to localized string resources
 */
object TranslationHelper {
    
    /**
     * Translate a crop/species name to the current locale
     */
    fun translateSpeciesName(context: Context, englishName: String): String {
        val resourceId = when (englishName.lowercase(Locale.ROOT).trim()) {
            "palm" -> R.string.species_palm
            "watermelon" -> R.string.species_watermelon
            "corn", "maize" -> R.string.species_corn
            "tomato" -> R.string.species_tomato
            "citrus" -> R.string.species_citrus
            "apple" -> R.string.species_apple
            "grapes", "grape" -> R.string.species_grapes
            "olive" -> R.string.species_olive
            "potato" -> R.string.species_potato
            "wheat" -> R.string.species_wheat
            "rice" -> R.string.species_rice
            "cotton" -> R.string.species_cotton
            "banana" -> R.string.species_banana
            "mango" -> R.string.species_mango
            "strawberry" -> R.string.species_strawberry
            "cucumber" -> R.string.species_cucumber
            "pepper" -> R.string.species_pepper
            "eggplant" -> R.string.species_eggplant
            "onion" -> R.string.species_onion
            "garlic" -> R.string.species_garlic
            "carrot" -> R.string.species_carrot
            "lettuce" -> R.string.species_lettuce
            "cabbage" -> R.string.species_cabbage
            else -> null
        }
        
        return if (resourceId != null) {
            context.getString(resourceId)
        } else {
            englishName // Return original if no translation found
        }
    }
    
    /**
     * Translate a disease name to the current locale
     */
    fun translateDiseaseName(context: Context, englishName: String): String {
        val resourceId = when (englishName.lowercase(Locale.ROOT).trim()) {
            "healthy" -> R.string.disease_healthy
            "early blight" -> R.string.disease_early_blight
            "late blight" -> R.string.disease_late_blight
            "leaf mold" -> R.string.disease_leaf_mold
            "septoria leaf spot" -> R.string.disease_septoria_leaf_spot
            "spider mites", "spider mite" -> R.string.disease_spider_mites
            "target spot" -> R.string.disease_target_spot
            "mosaic virus" -> R.string.disease_mosaic_virus
            "yellow leaf curl virus" -> R.string.disease_yellow_leaf_curl_virus
            "bacterial spot" -> R.string.disease_bacterial_spot
            "powdery mildew" -> R.string.disease_powdery_mildew
            "downy mildew" -> R.string.disease_downy_mildew
            "rust" -> R.string.disease_rust
            "anthracnose" -> R.string.disease_anthracnose
            "fusarium wilt" -> R.string.disease_fusarium_wilt
            "verticillium wilt" -> R.string.disease_verticillium_wilt
            "root rot" -> R.string.disease_root_rot
            "stem rot" -> R.string.disease_stem_rot
            "leaf spot" -> R.string.disease_leaf_spot
            "black rot" -> R.string.disease_black_rot
            "common blight" -> R.string.disease_common_blight
            "gray mold", "grey mold" -> R.string.disease_gray_mold
            "fire blight" -> R.string.disease_fire_blight
            "canker" -> R.string.disease_canker
            "scab" -> R.string.disease_scab
            else -> null
        }
        
        return if (resourceId != null) {
            context.getString(resourceId)
        } else {
            englishName // Return original if no translation found
        }
    }
    
    /**
     * Translate any name (tries species first, then disease)
     */
    fun translateName(context: Context, englishName: String): String {
        // Try species first
        val speciesTranslation = translateSpeciesName(context, englishName)
        if (speciesTranslation != englishName) {
            return speciesTranslation
        }
        
        // Try disease
        val diseaseTranslation = translateDiseaseName(context, englishName)
        if (diseaseTranslation != englishName) {
            return diseaseTranslation
        }
        
        return englishName // Return original if no translation found
    }
    /**
     * Translate weather description to the current locale
     */
    fun translateWeatherDescription(context: Context, englishDescription: String): String {
        val lowerDesc = englishDescription.lowercase(Locale.ROOT).trim()
        val resourceId = when {
            lowerDesc.contains("clear sky") || lowerDesc == "clear" -> R.string.weather_sunny
            lowerDesc.contains("few clouds") -> R.string.weather_partly_cloudy
            lowerDesc.contains("scattered clouds") -> R.string.weather_partly_cloudy
            lowerDesc.contains("broken clouds") -> R.string.weather_cloudy
            lowerDesc.contains("overcast clouds") || lowerDesc.contains("overcast") -> R.string.weather_overcast
            lowerDesc.contains("shower rain") -> R.string.weather_rainy
            lowerDesc.contains("light rain") -> R.string.weather_rainy
            lowerDesc.contains("moderate rain") -> R.string.weather_rainy
            lowerDesc.contains("heavy intensity rain") -> R.string.weather_rainy
            lowerDesc.contains("rain") -> R.string.weather_rainy
            lowerDesc.contains("thunderstorm") -> R.string.weather_stormy
            lowerDesc.contains("snow") -> R.string.weather_snowy
            lowerDesc.contains("mist") -> R.string.weather_foggy
            lowerDesc.contains("fog") -> R.string.weather_foggy
            lowerDesc.contains("haze") -> R.string.weather_foggy
            else -> null
        }
        
        return if (resourceId != null) {
            context.getString(resourceId)
        } else {
            // Capitalize first letter if returning original
            englishDescription.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
    }
}
