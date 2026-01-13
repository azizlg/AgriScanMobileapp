package com.agriscan.app.ui.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import com.agriscan.app.data.plantdisease.PlantDiseaseRepository
import com.agriscan.app.data.plantdisease.PlantDiseaseResponse
import com.agriscan.app.data.plantdisease.PredictionDetail
import com.agriscan.app.data.groq.GroqRepository
import com.agriscan.app.data.groq.DiseaseAnalysisResponse
import com.agriscan.app.data.scan.ScanRepository
import com.agriscan.app.data.scan.CreateScanRequest
import com.agriscan.app.data.auth.SessionManager
import com.agriscan.app.ui.theme.AgriScanTheme
import kotlinx.serialization.json.Json
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R
import android.util.Log
import java.io.File
import kotlin.math.roundToInt

/**
 * Main scanning activity for leaf analysis
 */
class ScanActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            AgriScanTheme {
                ScanScreen()
            }
        }
    }
}

@Composable
fun ScanScreen() {
    var showCamera by remember { mutableStateOf(false) }
    var capturedImageFile by remember { mutableStateOf<File?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisResult by remember { mutableStateOf<PlantDiseaseResponse?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // AI Recommendations state
    var isAnalyzingAI by remember { mutableStateOf(false) }
    var aiRecommendations by remember { mutableStateOf<DiseaseAnalysisResponse?>(null) }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { PlantDiseaseRepository() }
    val groqRepository = remember { GroqRepository() }
    val scanRepository = remember { ScanRepository() }
    val sessionManager = remember { SessionManager(context) }
    
    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            // Convert URI to File and analyze
            scope.launch {
                try {
                    val inputStream = context.contentResolver.openInputStream(it)
                    val tempFile = File(context.cacheDir, "gallery_${System.currentTimeMillis()}.jpg")
                    inputStream?.use { stream ->
                        tempFile.outputStream().use { output ->
                            stream.copyTo(output)
                        }
                    }
                    capturedImageFile = tempFile
                    analyzeImage(context, tempFile, repository, groqRepository, scanRepository, sessionManager,
                        { isAnalyzing = it }, 
                        { analysisResult = it }, 
                        { errorMessage = it },
                        { isAnalyzingAI = it },
                        { aiRecommendations = it })
                } catch (e: Exception) {
                    errorMessage = "Failed to process image: ${e.message}"
                }
            }
        }
    }
    
    // Show camera screen
    if (showCamera) {
        CameraScreen(
            onImageCaptured = { file ->
                showCamera = false
                capturedImageFile = file
                scope.launch {
                    analyzeImage(context, file, repository, groqRepository, scanRepository, sessionManager,
                        { isAnalyzing = it },  
                        { analysisResult = it }, 
                        { errorMessage = it },
                        { isAnalyzingAI = it },
                        { aiRecommendations = it })
                }
            },
            onClose = {
                showCamera = false
            }
        )
        return
    }
    
    // Get current language
    val locale = context.resources.configuration.locales.get(0).language
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF0FDF4),
                        Color.White
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            
            // Header
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        color = Color(0xFF22C55E),
                        shadowElevation = 8.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = stringResource(R.string.scan_title),
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = stringResource(R.string.scan_title),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    
                    Text(
                        text = stringResource(R.string.scan_subtitle),
                        fontSize = 14.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Image Preview or Placeholder
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 8.dp
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            capturedImageFile != null -> {
                                AsyncImage(
                                    model = capturedImageFile,
                                    contentDescription = stringResource(R.string.captured_leaf_desc),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            else -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddAPhoto,
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        tint = Color(0xFFE2E8F0)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = stringResource(R.string.no_image_selected),
                                        fontSize = 16.sp,
                                        color = Color(0xFF64748B),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = stringResource(R.string.scan_instruction),
                                        fontSize = 12.sp,
                                        color = Color(0xFF94A3B8),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        
                        // Loading overlay
                        if (isAnalyzing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = stringResource(R.string.analyzing_plant),
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Camera Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF22C55E)
                    ),
                    onClick = {
                        if (ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            showCamera = true
                            // Reset previous results
                            analysisResult = null
                            errorMessage = null
                        } else {
                            Toast.makeText(context, context.getString(R.string.camera_permission_required), Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.camera_button),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                // Gallery Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(120.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF3B82F6)
                    ),
                    onClick = { 
                        galleryLauncher.launch("image/*")
                        // Reset previous results
                        analysisResult = null
                        errorMessage = null
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Photo,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.gallery_button),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            // Error Message
            errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = error,
                            color = Color(0xFFD32F2F),
                            fontSize = 14.sp
                        )
                    }
                }
            }
            
            // Results Section
            analysisResult?.let { result ->
                Spacer(modifier = Modifier.height(24.dp))
                PredictionResultsCard(result, isAnalyzingAI, aiRecommendations)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

suspend fun analyzeImage(
    context: Context,
    imageFile: File,
    repository: PlantDiseaseRepository,
    groqRepository: GroqRepository,
    scanRepository: ScanRepository,
    sessionManager: SessionManager,
    setIsAnalyzing: (Boolean) -> Unit,
    setResult: (PlantDiseaseResponse) -> Unit,
    setError: (String?) -> Unit,
    setIsAnalyzingAI: (Boolean) -> Unit,
    setAIRecommendations: (DiseaseAnalysisResponse?) -> Unit
) {
    // Get language for AI
    val locale = context.resources.configuration.locales.get(0).language
    
    setIsAnalyzing(true)
    setError(null)
    setAIRecommendations(null)
    
    try {
        val result = repository.analyzePlantImage(imageFile)
        result.fold(
            onSuccess = { response ->
                setResult(response)
                
                // After successful disease detection, get AI recommendations
                val speciesName = response.species?.label ?: "Unknown"
                val diseaseName = response.disease?.label ?: "Unknown"
                val speciesConf = ((response.species?.confidence ?: 0f) * 100).roundToInt()
                val diseaseConf = ((response.disease?.confidence ?: 0f) * 100).roundToInt()
                
                // Only call Groq if we have valid disease detection
                if (diseaseName != "Unknown" && speciesName != "Unknown") {
                    setIsAnalyzingAI(true)
                    
                    val aiResult = groqRepository.analyzePlantDisease(
                        cropName = speciesName,
                        diseaseName = diseaseName,
                        confidenceDetails = "Species: $speciesConf%, Disease: $diseaseConf%",
                        language = locale
                    )
                    
                    var aiResponse: com.agriscan.app.data.groq.DiseaseAnalysisResponse? = null
                    aiResult.fold(
                        onSuccess = { result ->
                            aiResponse = result
                            setAIRecommendations(result)
                        },
                        onFailure = { exception ->
                            // Don't fail the whole process if AI analysis fails
                            val errorMsg = context.getString(R.string.ai_analysis_failed_format, exception.message)
                            android.util.Log.e("ScanActivity", errorMsg)
                        }
                    )
                    
                    setIsAnalyzingAI(false)
                    
                    // Save scan to Supabase
                    saveScanToSupabase(
                        context = context,
                        scanRepository = scanRepository,
                        sessionManager = sessionManager,
                        response = response,
                        aiRecommendations = aiResponse
                    )
                }
            },
            onFailure = { exception ->
                setError(context.getString(R.string.analysis_failed_format, exception.message ?: context.getString(R.string.unknown_error)))
            }
        )
    } catch (e: Exception) {
        setError(context.getString(R.string.error_prefix, e.message ?: context.getString(R.string.unknown_error)))
    } finally {
        setIsAnalyzing(false)
    }
}

@Composable
fun PredictionResultsCard(
    response: PlantDiseaseResponse,
    isAnalyzingAI: Boolean = false,
    aiRecommendations: DiseaseAnalysisResponse? = null
) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + expandVertically()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Warning Card (if present)
            response.meta?.warning?.let { warning ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3CD)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = warning,
                            color = Color(0xFF92400E),
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            
            // Main Results Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 12.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF22C55E).copy(alpha = 0.2f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF22C55E),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.analysis_complete),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A1A1A)
                            )
                            Text(
                                text = stringResource(R.string.detection_results_ready),
                                fontSize = 14.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(color = Color(0xFFE2E8F0))
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Species Section
                    response.species?.let { species ->
                        PredictionSection(
                            title = stringResource(R.string.crop_identified),
                            icon = Icons.Default.Eco,
                            iconColor = Color(0xFF10B981),
                            iconBgColor = Color(0xFFD1FAE5),
                            prediction = species
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                    
                    // Disease Section
                    response.disease?.let { disease ->
                        val isHealthy = disease.label.lowercase().contains("healthy")
                        PredictionSection(
                            title = if (isHealthy) stringResource(R.string.health_status_title) else stringResource(R.string.disease_detected_title),
                            icon = if (isHealthy) Icons.Default.Favorite else Icons.Default.LocalHospital,
                            iconColor = if (isHealthy) Color(0xFF10B981) else Color(0xFFEF4444),
                            iconBgColor = if (isHealthy) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                            prediction = disease
                        )
                    }
                }
            }
            
            // AI Recommendations Section
            if (isAnalyzingAI) {
                AIAnalyzingCard()
            } else if (aiRecommendations != null) {
                AIRecommendationsCard(aiRecommendations)
            }
        }
    }
}

@Composable
fun PredictionSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    iconBgColor: Color,
    prediction: PredictionDetail
) {
    Column {
        // Section Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = iconBgColor,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B),
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Main Prediction
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = iconBgColor.copy(alpha = 0.3f)
            ),
            border = BorderStroke(2.dp, iconColor.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Label
                Text(
                    text = com.agriscan.app.utils.TranslationHelper.translateName(LocalContext.current, prediction.label),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Confidence
                val confidencePercent = (prediction.confidence * 100).roundToInt()
                val confidenceColor = when {
                    confidencePercent >= 80 -> Color(0xFF10B981)
                    confidencePercent >= 60 -> Color(0xFFF59E0B)
                    else -> Color(0xFFEF4444)
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.confidence_label),
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$confidencePercent%",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = confidenceColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = when {
                                confidencePercent >= 80 -> Icons.Default.TrendingUp
                                confidencePercent >= 60 -> Icons.Default.TrendingFlat
                                else -> Icons.Default.TrendingDown
                            },
                            contentDescription = null,
                            tint = confidenceColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LinearProgressIndicator(
                    progress = { prediction.confidence },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = confidenceColor,
                    trackColor = Color(0xFFE2E8F0)
                )
                

            }
        }
    }
}
