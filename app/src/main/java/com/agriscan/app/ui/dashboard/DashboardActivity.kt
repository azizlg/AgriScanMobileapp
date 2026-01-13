package com.agriscan.app.ui.dashboard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agriscan.app.ui.scan.ScanActivity
import com.agriscan.app.ui.theme.AgriScanTheme
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R
import com.google.android.gms.location.*
import java.text.SimpleDateFormat
import java.util.*
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import java.io.File
import android.content.Context
import android.widget.Toast
import androidx.compose.ui.layout.ContentScale
import com.agriscan.app.data.auth.SessionManager
import kotlinx.coroutines.launch

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.appcompat.app.AppCompatActivity

/**
 * Modern dashboard inspired by Plantix app design with real weather data
 */
class DashboardActivity : AppCompatActivity() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        
        // Request location permissions if not granted
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                101
            )
        }
        
        setContent {
            AgriScanTheme {
                ModernDashboardScreen(
                    onScanClick = {
                        // Request camera permission and launch scan
                        if (ActivityCompat.checkSelfPermission(
                                this,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            startActivity(Intent(this, ScanActivity::class.java))
                        } else {
                            ActivityCompat.requestPermissions(
                                this,
                                arrayOf(Manifest.permission.CAMERA),
                                100
                            )
                        }
                    },
                    fusedLocationClient = fusedLocationClient
                )
            }
        }
    }
}

// Data classes
data class Crop(
    val id: String,
    val name: String,
    val icon: ImageVector? = null,
    val drawableRes: Int? = null,
    val emoji: String? = null
)

data class Tool(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val isNew: Boolean = false,
    val gradient: androidx.compose.ui.graphics.Brush? = null
)

private data class StatusColors(
    val statusColor: Color,
    val statusBgColor: Color,
    val statusBorderColor: Color,
    val sprayingIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernDashboardScreen(
    onScanClick: () -> Unit,
    fusedLocationClient: FusedLocationProviderClient? = null
) {
    val context = LocalContext.current
    val weatherViewModel: WeatherViewModel = viewModel()
    var selectedTab by remember { mutableStateOf(0) }
    var showFertilityCalculator by remember { mutableStateOf(false) }
    var showFieldMapping by remember { mutableStateOf(false) }
    var showProfitabilityCalculator by remember { mutableStateOf(false) }
    val weatherState by weatherViewModel.weatherState.collectAsState()
    
    // Get user ID from session for dashboard tab
    val sessionManager = remember { com.agriscan.app.data.auth.SessionManager(context) }
    val userId = remember { sessionManager.getUserId() ?: "" }
    
    // Request location and fetch weather
    LaunchedEffect(Unit) {
        if (fusedLocationClient != null) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                try {
                    val locationResult = fusedLocationClient.lastLocation
                    locationResult.addOnSuccessListener { location: Location? ->
                        weatherViewModel.fetchWeather(location)
                    }
                } catch (e: Exception) {
                    // Fallback to city-based weather
                    weatherViewModel.fetchWeatherByCity("London")
                }
            } else {
                // Fallback to city-based weather if permission not granted
                weatherViewModel.fetchWeatherByCity("London")
            }
        } else {
            // Fallback to city-based weather
            weatherViewModel.fetchWeatherByCity("London")
        }
    }
    
    // Check if tools are active
    if (showFieldMapping) {
        com.agriscan.app.ui.tools.FieldMappingScreen(
            onBackClick = { showFieldMapping = false }
        )
        return
    }

    if (showFertilityCalculator) {
        com.agriscan.app.ui.tools.FertilityCalculatorScreen(
            onBackClick = { showFertilityCalculator = false }
        )
        return
    }
    
    if (showProfitabilityCalculator) {
        com.agriscan.app.ui.tools.ProfitabilityCalculatorScreen(
            onBackClick = { showProfitabilityCalculator = false }
        )
        return
    }
    
    Scaffold(
        topBar = { TopAppBarSection() },
        bottomBar = { BottomNavigationBar(selectedTab) { selectedTab = it } }
    ) { padding ->
        when (selectedTab) {
            0 -> {
                // Your Crops Tab (Default)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .background(Color(0xFFFAFAFA))
                ) {
                    // Crop Selection Section
                    CropSelectionSection()
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Weather and Spraying Conditions
                    WeatherAndSprayingSection(weatherState = weatherState, context = context)
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Diagnosis Section with illustration
                    DiagnosisSection()
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Take a Picture Button
                    TakePictureButton(onClick = onScanClick)
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Tools Section
                    ToolsSection(
                        onToolClick = { toolId ->
                            when (toolId) {
                                "1" -> showFieldMapping = true
                                "2" -> showProfitabilityCalculator = true
                                "3" -> showFertilityCalculator = true
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
            
            1 -> {
                // Dashboard Analytics Tab (NEW!)
                DashboardAnalyticsTab(
                    userId = userId,
                    fusedLocationClient = fusedLocationClient ?: LocationServices.getFusedLocationProviderClient(context),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
            
            2 -> {
                // Library Tab
                var selectedCropId by remember { mutableStateOf<String?>(null) }
                
                if (selectedCropId != null) {
                    // Show crop detail
                    com.agriscan.app.ui.library.CropDetailScreen(
                        cropId = selectedCropId!!,
                        onBackClick = { selectedCropId = null }
                    )
                } else {
                    // Show library grid
                    com.agriscan.app.ui.library.CropLibraryScreen(
                        onCropClick = { cropId -> selectedCropId = cropId },
                        onBackClick = { selectedTab = 1 } // Go back to Dashboard
                    )
                }
            }
            3 -> {
                // Profile Tab
                ProfileTab(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarSection() {
    var showMenu by remember { mutableStateOf(false) }
    
    TopAppBar(
        title = {
            Text(
                text = "AgriScan",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
        },
        actions = {
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.menu_description),
                        tint = Color(0xFF1A1A1A)
                    )
                }
                
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.language_english)) },
                        onClick = {
                            showMenu = false
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags("en")
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.language_arabic)) },
                        onClick = {
                            showMenu = false
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags("ar")
                            )
                        }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White
        )
    )
}

@Composable
fun CropSelectionSection() {
    val crops = listOf(
            Crop("1", stringResource(R.string.crop_apple), emoji = "🍎"),
            Crop("2", stringResource(R.string.crop_citrus), emoji = "🍊"),
            Crop("3", stringResource(R.string.crop_corn), emoji = "🌽"),
            Crop("4", stringResource(R.string.crop_grapes), emoji = "🍇"),
            Crop("5", stringResource(R.string.crop_olive), emoji = "🫒"),
            Crop("6", stringResource(R.string.crop_palm), emoji = "🌴"),
            Crop("7", stringResource(R.string.crop_potato), emoji = "🥔"),
            Crop("8", stringResource(R.string.crop_tomato), emoji = "🍅"),
            Crop("9", stringResource(R.string.crop_watermelon), emoji = "🍉")
        )
    
    val scrollState = rememberLazyListState()
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 16.dp)
    ) {
        LazyRow(
            state = scrollState,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(crops) { crop ->
                CropIcon(crop)
            }
            
            // Add button
            item {
                Surface(
                    modifier = Modifier
                        .size(80.dp)
                        .clickable { /* Add crop */ },
                    shape = CircleShape,
                    color = Color(0xFF3B82F6),
                    border = BorderStroke(2.dp, Color(0xFF3B82F6).copy(alpha = 0.3f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.crop_add_desc),
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CropIcon(crop: Crop) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(80.dp)
                .clickable { /* Select crop */ },
            shape = CircleShape,
            color = Color(0xFFF8F9FA),
            border = BorderStroke(2.dp, Color(0xFFE2E8F0))
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    crop.drawableRes != null -> {
                        // Use drawable resource image
                        AsyncImage(
                            model = crop.drawableRes,
                            contentDescription = crop.name,
                            modifier = Modifier.size(50.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    crop.emoji != null -> {
                        // Use emoji
                        Text(
                            text = crop.emoji,
                            fontSize = 40.sp
                        )
                    }
                    crop.icon != null -> {
                        // Fallback to icon
                        Icon(
                            imageVector = crop.icon,
                            contentDescription = crop.name,
                            tint = Color(0xFF22C55E),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = crop.name,
            fontSize = 13.sp,
            color = Color(0xFF1A1A1A),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun WeatherAndSprayingSection(
    weatherState: WeatherUiState,
    context: android.content.Context
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Weather Card with Enhanced Design
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    weatherState.weatherIcon.contains("01") -> Color(0xFFFFEDD5) // Sunny - warm orange
                    weatherState.weatherIcon.contains("02") || weatherState.weatherIcon.contains("03") -> Color(0xFFE0F2FE) // Partly cloudy - light blue
                    weatherState.weatherIcon.contains("04") -> Color(0xFFE2E8F0) // Cloudy - gray
                    weatherState.weatherIcon.contains("09") || weatherState.weatherIcon.contains("10") -> Color(0xFFDCEFFF) // Rain - blue
                    weatherState.weatherIcon.contains("11") -> Color(0xFFFEE2E2) // Storm - light red
                    weatherState.weatherIcon.contains("13") -> Color(0xFFF0F9FF) // Snow - icy blue
                    else -> Color(0xFFE0F2FE)
                }
            ),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Location and Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = weatherState.location.ifEmpty { stringResource(R.string.loading) },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A)
                        )
                        val currentDate = remember {
                            SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date())
                        }
                        Text(
                            text = weatherState.date.ifEmpty { currentDate },
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Temperature and Weather Icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = weatherState.temperature,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    
                    // Professional weather icon based on condition
                    val weatherIcon = when {
                        weatherState.weatherIcon.contains("01") -> "☀️" // Sunny
                        weatherState.weatherIcon.contains("02") -> "⛅" // Partly cloudy
                        weatherState.weatherIcon.contains("03") -> "☁️" // Cloudy
                        weatherState.weatherIcon.contains("04") -> "☁️" // Overcast
                        weatherState.weatherIcon.contains("09") -> "🌧️" // Rain
                        weatherState.weatherIcon.contains("10") -> "🌦️" // Light rain
                        weatherState.weatherIcon.contains("11") -> "⛈️" // Thunderstorm
                        weatherState.weatherIcon.contains("13") -> "❄️" // Snow
                        weatherState.weatherIcon.contains("50") -> "🌫️" // Fog/Mist
                        else -> "🌤️" // Default
                    }
                    
                    Text(
                        text = weatherIcon,
                        fontSize = 48.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Weather Description
                Text(
                    text = com.agriscan.app.utils.TranslationHelper.translateWeatherDescription(context, weatherState.weatherDescription),
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        // Spraying Conditions Card - Enhanced Design
        val statusData = when (weatherState.sprayingConditionRes) {
            R.string.condition_favorable -> StatusColors(
                statusColor = Color(0xFF10B981),
                statusBgColor = Color(0xFFD1FAE5).copy(alpha = 0.6f),
                statusBorderColor = Color(0xFF10B981).copy(alpha = 0.4f),
                sprayingIcon = Icons.Default.CheckCircle
            )
            R.string.condition_unfavorable -> StatusColors(
                statusColor = Color(0xFFEF4444),
                statusBgColor = Color(0xFFFEE2E2).copy(alpha = 0.6f),
                statusBorderColor = Color(0xFFEF4444).copy(alpha = 0.4f),
                sprayingIcon = Icons.Default.Cancel
            )
            else -> StatusColors(
                statusColor = Color(0xFFF59E0B),
                statusBgColor = Color(0xFFFEF3C7).copy(alpha = 0.6f),
                statusBorderColor = Color(0xFFF59E0B).copy(alpha = 0.4f),
                sprayingIcon = Icons.Default.Warning
            )
        }
        
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    val intent = Intent(context, com.agriscan.app.ui.weather.WeatherDetailActivity::class.java).apply {
                        putExtra("location", weatherState.location)
                        putExtra("temperature", weatherState.temperature)
                        putExtra("condition", weatherState.weatherCondition)
                        putExtra("description", weatherState.weatherDescription)
                        putExtra("windSpeed", weatherState.windSpeed)
                        putExtra("humidity", 50) // Mock humidity if not in state
                        putExtra("sprayingCondition", context.getString(weatherState.sprayingConditionRes))
                        putExtra("weatherIcon", weatherState.weatherIcon)
                    }
                    context.startActivity(intent)
                },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(2.dp),
            border = BorderStroke(2.dp, statusData.statusBorderColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                statusData.statusBgColor
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Header with decorative element
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Animated status indicator with enhanced glow effect
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            statusData.statusColor,
                                            statusData.statusColor.copy(alpha = 0.5f),
                                            statusData.statusColor.copy(alpha = 0.1f)
                                        )
                                    )
                                )
                        )
                        
                        Spacer(modifier = Modifier.width(10.dp))
                        
                        Text(
                            text = stringResource(R.string.spraying_conditions_title),
                            fontSize = 11.sp,
                            color = Color(0xFF475569),
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Status with icon in a styled container
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Icon with enhanced background circle
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = statusData.statusColor.copy(alpha = 0.18f),
                            border = BorderStroke(2.dp, statusData.statusColor.copy(alpha = 0.35f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = statusData.sprayingIcon,
                                    contentDescription = stringResource(weatherState.sprayingConditionRes),
                                    tint = statusData.statusColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            // Prominent status text
                            Text(
                                text = stringResource(weatherState.sprayingConditionRes),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusData.statusColor,
                                letterSpacing = 0.3.sp
                            )
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            // Reason text with better styling
                            Text(
                                text = stringResource(weatherState.sprayingReasonRes, *weatherState.sprayingReasonArgs.toTypedArray()),
                                fontSize = 14.sp,
                                color = Color(0xFF64748B),
                                lineHeight = 15.sp,
                                maxLines = 2,
                                fontWeight = FontWeight.Medium
                            )
                            
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}

data class AppFeature(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradient: List<Color>,
    val accentColor: Color
)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun DiagnosisSection() {
    val features = listOf(
            AppFeature(
                title = stringResource(R.string.feature_ai_diagnosis_title),
                description = stringResource(R.string.feature_ai_diagnosis_desc),
                icon = Icons.Default.Biotech,
                gradient = listOf(Color(0xFF8B5CF6), Color(0xFFA78BFA)),
                accentColor = Color(0xFF8B5CF6)
            ),
            AppFeature(
                title = stringResource(R.string.feature_smart_scanning_title),
                description = stringResource(R.string.feature_smart_scanning_desc),
                icon = Icons.Default.Scanner,
                gradient = listOf(Color(0xFF3B82F6), Color(0xFF60A5FA)),
                accentColor = Color(0xFF3B82F6)
            ),
            AppFeature(
                title = stringResource(R.string.feature_recommendations_title),
                description = stringResource(R.string.feature_recommendations_desc),
                icon = Icons.Default.Lightbulb,
                gradient = listOf(Color(0xFFF59E0B), Color(0xFFFBBF24)),
                accentColor = Color(0xFFF59E0B)
            ),
            AppFeature(
                title = stringResource(R.string.feature_treatment_plans_title),
                description = stringResource(R.string.feature_treatment_plans_desc),
                icon = Icons.Default.LocalHospital,
                gradient = listOf(Color(0xFF10B981), Color(0xFF34D399)),
                accentColor = Color(0xFF10B981)
            ),
            AppFeature(
                title = stringResource(R.string.feature_health_tracking_title),
                description = stringResource(R.string.feature_health_tracking_desc),
                icon = Icons.Default.TrendingUp,
                gradient = listOf(Color(0xFFEC4899), Color(0xFFF472B6)),
                accentColor = Color(0xFFEC4899)
            )
        )
    
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(
        initialPage = 0,
        pageCount = { features.size }
    )
    
    // Auto-scroll effect
    LaunchedEffect(key1 = Unit) {
        android.util.Log.d("FeatureCarousel", "Auto-scroll started")
        while (true) {
            kotlinx.coroutines.delay(3000L)
            val currentPage = pagerState.currentPage
            val nextPage = (currentPage + 1) % features.size
            android.util.Log.d("FeatureCarousel", "Scrolling from $currentPage to $nextPage")
            try {
                pagerState.animateScrollToPage(
                    page = nextPage,
                    animationSpec = androidx.compose.animation.core.tween(
                        durationMillis = 600,
                        easing = androidx.compose.animation.core.FastOutSlowInEasing
                    )
                )
            } catch (e: Exception) {
                android.util.Log.e("FeatureCarousel", "Scroll error: ${e.message}")
            }
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(240.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            androidx.compose.foundation.pager.HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = true
            ) { page ->
                val feature = features[page]
                FeatureCard(feature)
            }
            
            // Page indicator at bottom
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(features.size) { index ->
                    val currentFeatureIndex = pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .size(if (index == currentFeatureIndex) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == currentFeatureIndex)
                                    Color.White
                                else
                                    Color.White.copy(alpha = 0.4f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun FeatureCard(feature: AppFeature) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = feature.gradient,
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(1000f, 1000f)
                )
            )
    ) {
        // Decorative circles
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(x = (-50).dp, y = (-50).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(150.dp)
                .offset(x = 50.dp, y = 50.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top: Icon and sparkles
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(60.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.25f),
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = feature.icon,
                                contentDescription = feature.title,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    
                    // Sparkle effect
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // Bottom: Text content
            Column {
                Text(
                    text = feature.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = feature.description,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.95f),
                    letterSpacing = 0.3.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Action hint
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.tap_to_explore),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TakePictureButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
            .height(56.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF3B82F6)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 8.dp
        )
    ) {
        Icon(
            imageVector = Icons.Default.CameraAlt,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.take_picture_button),
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ToolsSection(onToolClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.professional_tools_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A) // Slate 900
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        val tools = listOf(
                Tool("1", stringResource(R.string.tool_field_mapping), Icons.Default.Map, isNew = true, 
                    gradient = Brush.linearGradient(listOf(Color(0xFFDBEAFE), Color(0xFFEFF6FF)))), // Light Blue bg for icon
                Tool("2", stringResource(R.string.tool_profitability), Icons.Default.AttachMoney, isNew = false,
                    gradient = Brush.linearGradient(listOf(Color(0xFFDCFCE7), Color(0xFFF0FDF4)))), // Light Green bg for icon
                Tool("3", stringResource(R.string.tool_fertility_calc), Icons.Default.Calculate, isNew = false,
                    gradient = Brush.linearGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFFFBEB)))) // Light Amber bg for icon
            )
        
        // Grid of tool cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            tools.forEach { tool ->
                ToolCard(
                    tool = tool,
                    modifier = Modifier.weight(1f),
                    onClick = { onToolClick(tool.id) }
                )
            }
        }
    }
}

@Composable
fun ToolCard(tool: Tool, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .aspectRatio(0.75f) // Taller to fit text comfortably
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp), // Reduced padding
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Colored Icon Container
                Surface(
                    modifier = Modifier.size(50.dp), // Slightly smaller
                    shape = CircleShape,
                    color = when(tool.id) {
                        "1" -> Color(0xFFEFF6FF)
                        "2" -> Color(0xFFF0FDF4)
                        else -> Color(0xFFFFFBEB)
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = tool.icon,
                            contentDescription = tool.title,
                            tint = when(tool.id) {
                                "1" -> Color(0xFF2563EB)
                                "2" -> Color(0xFF16A34A)
                                else -> Color(0xFFD97706)
                            },
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Text(
                    text = tool.title,
                    fontSize = 13.sp, // Slightly adjust for safety
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
            
            if (tool.isNew) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFEC4899).copy(alpha = 0.1f)
                ) {
                    Text(
                        text = stringResource(R.string.new_label),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEC4899)
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Spa,
                    contentDescription = stringResource(R.string.nav_crops)
                )
            },
            label = { Text(stringResource(R.string.nav_crops), fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF3B82F6),
                selectedTextColor = Color(0xFF3B82F6),
                indicatorColor = Color(0xFFE0F2FE)
            )
        )
        
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = stringResource(R.string.nav_dashboard)
                )
            },
            label = { Text(stringResource(R.string.nav_dashboard), fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF3B82F6),
                selectedTextColor = Color(0xFF3B82F6),
                indicatorColor = Color(0xFFE0F2FE)
            )
        )
        
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onTabSelected(2) },
            icon = {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = stringResource(R.string.nav_library)
                )
            },
            label = { Text(stringResource(R.string.nav_library), fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF10B981),
                selectedTextColor = Color(0xFF10B981),
                indicatorColor = Color(0xFFD1FAE5)
            )
        )
        
        NavigationBarItem(
            selected = selectedTab == 3,
            onClick = { onTabSelected(3) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.nav_profile)
                )
            },
            label = { Text(stringResource(R.string.nav_profile), fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF3B82F6),
                selectedTextColor = Color(0xFF3B82F6),
                indicatorColor = Color(0xFFE0F2FE)
            )
        )
    }
}

@Composable
fun ProfileTab(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sessionManager = remember { com.agriscan.app.data.auth.SessionManager(context) }
    val userId = remember { sessionManager.getUserId() ?: "" }
    val profileViewModel: ProfileViewModel = viewModel()
    val uiState by profileViewModel.uiState.collectAsState()
    
    // Profile Image State with persistence
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    
    // Load saved profile image path on start
    LaunchedEffect(Unit) {
        val savedPath = sessionManager.getProfileImage()
        if (savedPath != null) {
            val file = File(savedPath)
            if (file.exists()) {
                profileImageUri = Uri.fromFile(file)
            }
        }
        
        if (userId.isNotEmpty()) {
            profileViewModel.loadProfile(userId)
        }
    }
    
    // Image picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            profileImageUri = selectedUri
            
            // Save image to internal storage
            try {
                val inputStream = context.contentResolver.openInputStream(selectedUri)
                val fileName = "profile_${System.currentTimeMillis()}.jpg"
                val file = File(context.filesDir, fileName)
                val outputStream = java.io.FileOutputStream(file)
                
                inputStream?.use { input ->
                    outputStream.use { output ->
                        input.copyTo(output)
                    }
                }
                
                // Save path to session manager
                sessionManager.saveProfileImage(file.absolutePath)
                Toast.makeText(context, context.getString(R.string.profile_picture_updated), Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, context.getString(R.string.error_save_image), Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)) // Light blue-grey background
            .verticalScroll(rememberScrollState())
    ) {
        when (val state = uiState) {
            is ProfileUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF10B981))
                }
            }
            is ProfileUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.error_prefix, state.message), color = Color.Red)
                }
            }
            is ProfileUiState.Success -> {
                val profile = state.profile
                
                // Enhanced Profile Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    // Background Header Design
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF10B981), // Emerald 500
                                        Color(0xFF059669)  // Emerald 600
                                    )
                                ),
                                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                            )
                    ) {
                        // Decorative circles
                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .offset(x = (-30).dp, y = (-30).dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(100.dp)
                                .offset(x = 30.dp, y = 20.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                        )
                    }
                    
                    // Profile Card content
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Profile Picture Container
                        Box(
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(120.dp)
                                    .border(4.dp, Color.White, CircleShape),
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 8.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (profileImageUri != null) {
                                        AsyncImage(
                                            model = profileImageUri,
                                            contentDescription = stringResource(R.string.profile_picture_desc),
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        // Default Initials Avatar
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    brush = Brush.linearGradient(
                                                        colors = listOf(Color(0xFF3B82F6), Color(0xFF2563EB))
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = profile.username.firstOrNull()?.uppercase() ?: "U",
                                                fontSize = 48.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                            
                            // Edit Button
                            Surface(
                                modifier = Modifier
                                    .size(40.dp)
                                    .offset(x = 0.dp, y = 0.dp)
                                    .clickable { galleryLauncher.launch("image/*") },
                                shape = CircleShape,
                                color = Color(0xFF3B82F6), // Blue
                                border = BorderStroke(2.dp, Color.White),
                                shadowElevation = 4.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = stringResource(R.string.edit_profile_desc),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Name and Email - Dark text for readability
                        Text(
                            text = profile.username,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B) // Slate 800
                        )
                        
                        Text(
                            text = profile.email,
                            fontSize = 14.sp,
                            color = Color(0xFF64748B) // Slate 500
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Content Padding
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    
                    // Stats Section
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Points Card
                        // Points Card (Clickable to Purchase)
                        var showPurchaseDialog by remember { mutableStateOf(false) }
                        
                        if (showPurchaseDialog) {
                            PurchasePointsDialog(
                                onDismiss = { showPurchaseDialog = false },
                                onPurchase = { amount ->
                                    profileViewModel.purchasePoints(
                                        userId = profile.id,
                                        points = amount,
                                        onSuccess = {
                                            Toast.makeText(context, context.getString(R.string.purchase_success, amount), Toast.LENGTH_SHORT).show()
                                            showPurchaseDialog = false
                                        },
                                        onError = { error ->
                                            Toast.makeText(context, context.getString(R.string.purchase_error, error), Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            )
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { showPurchaseDialog = true },
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFFF59E0B), // Amber 500
                                                Color(0xFFD97706)  // Amber 600
                                            ),
                                            start = Offset(0f, 0f),
                                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                                        )
                                    )
                            ) {
                                // Decorative shimmer
                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .offset(x = (-20).dp, y = (-20).dp)
                                        .background(Color.White.copy(alpha = 0.1f), CircleShape)
                                )
                                
                                Column(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Stars,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    
                                    Text(
                                        text = "${profile.points}",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    
                                    Text(
                                        text = stringResource(R.string.top_up_indicator),
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .background(
                                                Color.Black.copy(alpha = 0.1f), 
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        
                        // Role Card
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(4.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = Color(0xFF3B82F6),
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = profile.role?.replaceFirstChar { it.uppercase() } ?: stringResource(R.string.default_role),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = stringResource(R.string.current_role_label),
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Account Details Section
                    Text(
                        text = stringResource(R.string.account_details_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            InfoRow(
                                icon = Icons.Default.Person,
                                label = stringResource(R.string.label_username),
                                value = profile.username,
                                iconColor = Color(0xFF3B82F6)
                            )
                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))
                            
                            InfoRow(
                                icon = Icons.Default.Email,
                                label = stringResource(R.string.label_email),
                                value = profile.email,
                                iconColor = Color(0xFF10B981)
                            )
                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))
                            
                            InfoRow(
                                icon = Icons.Default.CalendarToday,
                                label = stringResource(R.string.label_member_since),
                                value = try {
                                    val date = java.time.ZonedDateTime.parse(
                                        profile.createdAt,
                                        java.time.format.DateTimeFormatter.ISO_DATE_TIME
                                    )
                                    date.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy"))
                                } catch (e: Exception) { stringResource(R.string.na_placeholder) },
                                iconColor = Color(0xFF8B5CF6)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Logout Button
                    Button(
                        onClick = {
                            // Logout action
                            sessionManager.clearSession()
                            // Restart activity to return to login
                            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                            intent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            context.startActivity(intent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFEE2E2), // Light red
                            contentColor = Color(0xFFEF4444)    // Red
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.logout_button),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    iconColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = iconColor.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )
        }
    }
}

@Composable
fun StatBox(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(8.dp)
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = color.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF64748B)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchasePointsDialog(
    onDismiss: () -> Unit,
    onPurchase: (Int) -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1: Selection, 2: Payment
    var selectedPoints by remember { mutableStateOf(0) }
    var selectedPrice by remember { mutableStateOf("") }
    
    // Payment Form State
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var cardHolder by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        titleContentColor = Color(0xFF1E293B),
        textContentColor = Color(0xFF64748B),
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (step == 1) {
                    // STEP 1: SELECT PACKAGE
                    Text(
                        text = stringResource(R.string.top_up_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    PurchaseOptionCard(
                        points = 100,
                        price = "$1.99",
                        color = Color(0xFF60A5FA), // Blue
                        onClick = { 
                            selectedPoints = 100
                            selectedPrice = "$1.99"
                            step = 2
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    PurchaseOptionCard(
                        points = 500,
                        price = "$4.99",
                        color = Color(0xFF8B5CF6), // Purple
                        onClick = { 
                            selectedPoints = 500
                            selectedPrice = "$4.99"
                            step = 2
                        },
                        isPopular = true
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    PurchaseOptionCard(
                        points = 1000,
                        price = "$8.99",
                        color = Color(0xFFF59E0B), // Amber
                        onClick = { 
                            selectedPoints = 1000
                            selectedPrice = "$8.99"
                            step = 2
                        }
                    )
                } else {
                    // STEP 2: PAYMENT DETAILS
                    if (isProcessing) {
                        Column(
                            modifier = Modifier.padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Color(0xFF10B981))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(stringResource(R.string.processing_payment), fontWeight = FontWeight.Medium)
                        }
                    } else {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 16.dp)
                            ) {
                                IconButton(onClick = { step = 1 }) {
                                    Icon(Icons.Default.ArrowBack, stringResource(R.string.back_button_desc))
                                }
                                Text(
                                    text = stringResource(R.string.payment_details_title),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }
                            
                            // Amount Summary
                            Surface(
                                color = Color(0xFFF1F5F9),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(stringResource(R.string.total_amount_label), fontWeight = FontWeight.Medium)
                                    Text(selectedPrice, fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                                }
                            }

                            // Card Form
                            OutlinedTextField(
                                value = cardNumber,
                                onValueChange = { if (it.length <= 16) cardNumber = it.filter { c -> c.isDigit() } },
                                label = { Text(stringResource(R.string.card_number_label)) },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Default.CreditCard, null) },
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = expiryDate,
                                    onValueChange = { if (it.length <= 4) expiryDate = it.filter { c -> c.isDigit() } },
                                    label = { Text(stringResource(R.string.expiry_date_label)) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = cvc,
                                    onValueChange = { if (it.length <= 3) cvc = it.filter { c -> c.isDigit() } },
                                    label = { Text(stringResource(R.string.cvc_label)) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            OutlinedTextField(
                                value = cardHolder,
                                onValueChange = { cardHolder = it },
                                label = { Text(stringResource(R.string.cardholder_name_label)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Button(
                                onClick = {
                                    // Verify inputs
                                    if (cardNumber.length == 16 && expiryDate.length == 4 && cvc.length == 3 && cardHolder.isNotEmpty()) {
                                        isProcessing = true
                                        // Fake processing delay
                                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                            onPurchase(selectedPoints)
                                        }, 2000)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)), // Emerald
                                enabled = cardNumber.length == 16 && expiryDate.length == 4 && cvc.length == 3 && cardHolder.isNotEmpty()
                            ) {
                                Icon(Icons.Default.Lock, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.pay_securely_button, selectedPrice))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (step == 1) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel_button), color = Color(0xFF64748B))
                }
            }
        }
    )
}

@Composable
fun PurchaseOptionCard(
    points: Int,
    price: String,
    color: Color,
    onClick: () -> Unit,
    isPopular: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, if (isPopular) color else color.copy(alpha = 0.3f)),
        color = if (isPopular) color.copy(alpha = 0.05f) else Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = color.copy(alpha = 0.1f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = stringResource(R.string.points_package_format, points),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    if (isPopular) {
                        Text(
                            text = stringResource(R.string.best_value_label),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                    }
                }
            }
            
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = color,
                contentColor = Color.White
            ) {
                Text(
                    text = price,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

