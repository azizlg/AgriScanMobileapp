package com.agriscan.app.ui.weather

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agriscan.app.data.groq.GroqRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class WeatherDetailViewModel : ViewModel() {
    private val TAG = "WeatherDetailViewModel"
    private val groqRepository = GroqRepository()
    
    private val _aiSuggestion = MutableStateFlow("")
    val aiSuggestion: StateFlow<String> = _aiSuggestion.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // TTS states
    private val _isInitializingTTS = MutableStateFlow(false)
    val isInitializingTTS: StateFlow<Boolean> = _isInitializingTTS.asStateFlow()
    
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()
    
    private val _ttsError = MutableStateFlow<String?>(null)
    val ttsError: StateFlow<String?> = _ttsError.asStateFlow()
    
    private var textToSpeech: TextToSpeech? = null
    private var ttsInitialized = false
    
    fun fetchAISuggestion(
        temperature: String,
        condition: String,
        windSpeed: Double,
        humidity: Int,
        sprayingCondition: String,
        location: String,
        language: String = "en"
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _aiSuggestion.value = ""
            
            val result = groqRepository.getWeatherSuggestion(
                temperature = temperature,
                condition = condition,
                windSpeed = windSpeed,
                humidity = humidity,
                sprayingCondition = sprayingCondition,
                location = location,
                language = language
            )
            
            result.fold(
                onSuccess = { suggestion ->
                    _aiSuggestion.value = suggestion
                    _isLoading.value = false
                },
                onFailure = { error ->
                    val isArabic = language == "ar"
                    _aiSuggestion.value = if (isArabic)
                        "بناءً على الظروف الحالية ($condition, $temperature)، فإن الوضع $sprayingCondition لأنشطة الرش. يرجى التحقق من التوقعات المحلية للحصول على توقيت مثالي."
                    else
                        "Based on current conditions ($condition, $temperature), it's $sprayingCondition for spraying activities. Consider checking local forecasts for optimal timing."
                    _isLoading.value = false
                }
            )
        }
    }
    
    /**
     * Initialize Android TextToSpeech
     */
    fun initializeTTS(context: android.content.Context) {
        if (ttsInitialized) return
        
        _isInitializingTTS.value = true
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.let { tts ->
                    // Set language based on system locale
                    val locale = context.resources.configuration.locales.get(0)
                    val result = tts.setLanguage(locale)
                    
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.e(TAG, "TTS language not supported")
                        _ttsError.value = "Language not supported"
                    } else {
                        ttsInitialized = true
                        Log.d(TAG, "✅ TTS initialized successfully")
                        
                        // Set up utterance progress listener
                        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                _isSpeaking.value = true
                                Log.d(TAG, "TTS started speaking")
                            }
                            
                            override fun onDone(utteranceId: String?) {
                                _isSpeaking.value = false
                                Log.d(TAG, "TTS finished speaking")
                            }
                            
                            override fun onError(utteranceId: String?) {
                                _isSpeaking.value = false
                                _ttsError.value = "Speech error occurred"
                                Log.e(TAG, "TTS error")
                            }
                        })
                    }
                }
            } else {
                Log.e(TAG, "TTS initialization failed")
                _ttsError.value = "Text-to-speech initialization failed"
            }
            _isInitializingTTS.value = false
        }
    }
    
    /**
     * Speak the AI suggestion using Android TTS
     */
    fun speakSuggestion() {
        if (_aiSuggestion.value.isEmpty()) {
            _ttsError.value = "No suggestion to read"
            return
        }
        
        if (!ttsInitialized) {
            _ttsError.value = "Text-to-speech not ready"
            return
        }
        
        _ttsError.value = null
        
        textToSpeech?.let { tts ->
            if (tts.isSpeaking) {
                // If already speaking, stop
                tts.stop()
                _isSpeaking.value = false
            } else {
                // Start speaking
                val params = android.os.Bundle()
                params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "AI_SUGGESTION")
                
                tts.speak(
                    _aiSuggestion.value,
                    TextToSpeech.QUEUE_FLUSH,
                    params,
                    "AI_SUGGESTION"
                )
            }
        } ?: run {
            _ttsError.value = "Text-to-speech not available"
        }
    }
    
    /**
     * Stop TTS playback
     */
    fun stopSpeaking() {
        textToSpeech?.stop()
        _isSpeaking.value = false
    }
    
    override fun onCleared() {
        super.onCleared()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }
}
