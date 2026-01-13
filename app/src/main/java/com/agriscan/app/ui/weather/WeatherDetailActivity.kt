package com.agriscan.app.ui.weather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agriscan.app.ui.theme.AgriScanTheme
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R

data class DailyForecast(
    val day: String,
    val icon: String,
    val temperature: String
)

@OptIn(ExperimentalMaterial3Api::class)
class WeatherDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val location = intent.getStringExtra("location") ?: "Current Location"
        val temperature = intent.getStringExtra("temperature") ?: "--°C"
        val condition = intent.getStringExtra("condition") ?: "Clear"
        val description = intent.getStringExtra("description") ?: ""
        val windSpeed = intent.getDoubleExtra("windSpeed", 0.0)
        val humidity = intent.getIntExtra("humidity", 0)
        val sprayingCondition = intent.getStringExtra("sprayingCondition") ?: "Moderate"
        val weatherIcon = intent.getStringExtra("weatherIcon") ?: "01d"
        
        setContent {
            AgriScanTheme {
                WeatherDetailScreen(
                    location = location,
                    temperature = temperature,
                    condition = condition,
                    description = description,
                    windSpeed = windSpeed,
                    humidity = humidity,
                    sprayingCondition = sprayingCondition,
                    weatherIcon = weatherIcon,
                    onBackClick = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailScreen(
    location: String,
    temperature: String,
    condition: String,
    description: String,
    windSpeed: Double,
    humidity: Int,
    sprayingCondition: String,
    weatherIcon: String,
    onBackClick: () -> Unit,
    viewModel: WeatherDetailViewModel = viewModel()
) {
    val aiSuggestion by viewModel.aiSuggestion.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isInitializingTTS by viewModel.isInitializingTTS.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val ttsError by viewModel.ttsError.collectAsState()
    
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Notification permission launcher (Android 13+)
    val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, schedule notifications
            com.agriscan.app.notifications.NotificationScheduler.scheduleDailyNotification(context)
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.notifications_enabled_toast),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        } else {
            // Permission denied
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.notification_permission_denied),
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
    
    LaunchedEffect(Unit) {
        val locale = context.resources.configuration.locales.get(0).language
        viewModel.fetchAISuggestion(
            temperature = temperature,
            condition = condition,
            windSpeed = windSpeed,
            humidity = humidity,
            sprayingCondition = sprayingCondition,
            location = location,
            language = locale
        )
        // Initialize TTS
        viewModel.initializeTTS(context)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back_button_desc),
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Menu */ }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.menu_desc),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Background gradient extending to status bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF3B82F6),
                                Color(0xFF60A5FA)
                            )
                        )
                    )
            )
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Section - now transparent (gradient is in background)
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp)
                    ) {
                        // Location and Date
                        Text(
                            text = location,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date()),
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Temperature Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = temperature,
                                    fontSize = 64.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${temperature.replace("°C", "").toIntOrNull()?.plus(2) ?: 15}°C",
                                        fontSize = 16.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = " / ",
                                        fontSize = 16.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = "${temperature.replace("°C", "").toIntOrNull()?.minus(6) ?: 9}°C",
                                        fontSize = 16.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.sunset_time),
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            
                            // Weather Icon - Emoji Style
                            val weatherEmoji = when {
                                weatherIcon.contains("01") -> "☀️"
                                weatherIcon.contains("02") -> "⛅"
                                weatherIcon.contains("03") -> "☁️"
                                weatherIcon.contains("04") -> "☁️"
                                weatherIcon.contains("09") -> "🌧️"
                                weatherIcon.contains("10") -> "🌦️"
                                weatherIcon.contains("11") -> "⛈️"
                                weatherIcon.contains("13") -> "❄️"
                                weatherIcon.contains("50") -> "🌫️"
                                else -> "🌤️"
                            }
                            
                            Text(
                                text = weatherEmoji,
                                fontSize = 120.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Rain Chance
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Grain,
                                contentDescription = stringResource(R.string.condition_rain),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${if (condition.contains("Rain", ignoreCase = true)) 100 else 30}%",
                                fontSize = 16.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                // Content Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFAFAFA))
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // AI Summary Card - Enhanced Design
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(6.dp),
                        border = BorderStroke(
                            width = if (isSpeaking) 2.dp else 1.dp,
                            color = if (isSpeaking) Color(0xFF3B82F6) else Color(0xFFE0F2FE).copy(alpha = 0.5f)
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White,
                                            Color(0xFFF0F9FF).copy(alpha = 0.3f)
                                        )
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                // Listen and AI Summary Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Listen Button with Android TTS
                                    Surface(
                                        modifier = Modifier
                                            .clickable(enabled = !isInitializingTTS && aiSuggestion.isNotEmpty()) {
                                                viewModel.speakSuggestion()
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isSpeaking -> Color(0xFF10B981)
                                            isInitializingTTS -> Color(0xFFF59E0B)
                                            else -> Color(0xFF3B82F6)
                                        }.copy(alpha = 0.12f),
                                        border = BorderStroke(
                                            1.5.dp,
                                            when {
                                                isSpeaking -> Color(0xFF10B981)
                                                isInitializingTTS -> Color(0xFFF59E0B)
                                                else -> Color(0xFF3B82F6)
                                            }.copy(alpha = 0.3f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (isInitializingTTS) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    color = Color(0xFFF59E0B),
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Surface(
                                                    modifier = Modifier.size(28.dp),
                                                    shape = CircleShape,
                                                    color = when {
                                                        isSpeaking -> Color(0xFF10B981)
                                                        else -> Color(0xFF3B82F6)
                                                    }.copy(alpha = 0.2f)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = if (isSpeaking) Icons.Default.Pause else Icons.Default.VolumeUp,
                                                            contentDescription = if (isSpeaking) "Pause" else stringResource(R.string.listen_to_ai),
                                                            tint = when {
                                                                isSpeaking -> Color(0xFF10B981)
                                                                else -> Color(0xFF3B82F6)
                                                            },
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = when {
                                                    isSpeaking -> stringResource(R.string.speaking)
                                                    isInitializingTTS -> stringResource(R.string.initializing)
                                                    else -> stringResource(R.string.listen_to_ai)
                                                },
                                                fontSize = 14.sp,
                                                color = when {
                                                    isSpeaking -> Color(0xFF10B981)
                                                    isInitializingTTS -> Color(0xFFF59E0B)
                                                    else -> Color(0xFF3B82F6)
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(28.dp),
                                            shape = CircleShape,
                                            color = Color(0xFF3B82F6).copy(alpha = 0.15f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = stringResource(R.string.ai_icon_desc),
                                                    tint = Color(0xFF3B82F6),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.ai_summary),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A1A1A)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = stringResource(R.string.content_desc_info),
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                
                                // TTS Error Display
                                if (ttsError != null) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFFEE2E2)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = stringResource(R.string.content_desc_error),
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = ttsError ?: "",
                                                fontSize = 12.sp,
                                                color = Color(0xFFEF4444),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                                
                                // AI Suggestion Text with animated appearance
                                if (isLoading) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(28.dp),
                                            color = Color(0xFF3B82F6),
                                            strokeWidth = 3.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = stringResource(R.string.ai_analyzing),
                                            fontSize = 14.sp,
                                            color = Color(0xFF64748B),
                                            fontStyle = FontStyle.Italic
                                        )
                                    }
                                } else {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF8FAFC)
                                    ) {
                                        Text(
                                            text = aiSuggestion.ifEmpty { stringResource(R.string.generating_suggestion) },
                                            modifier = Modifier.padding(16.dp),
                                            fontSize = 14.sp,
                                            color = Color(0xFF1E293B),
                                            lineHeight = 22.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Daily Notification Toggle
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.get_daily_notification),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF1A1A1A)
                                )
                                Text(
                                    text = stringResource(R.string.every_day_time),
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            
                            // Load saved state
                            var isEnabled by remember { 
                                mutableStateOf(
                                    com.agriscan.app.notifications.NotificationScheduler
                                        .areNotificationsEnabled(context)
                                )
                            }
                            
                            Switch(
                                checked = isEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled) {
                                        // Check if we need to request permission (Android 13+)
                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                            // Check if permission is already granted
                                            val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(
                                                context,
                                                android.Manifest.permission.POST_NOTIFICATIONS
                                            )
                                            
                                            if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                                // Permission already granted, schedule notifications
                                                isEnabled = true
                                                com.agriscan.app.notifications.NotificationScheduler
                                                    .scheduleDailyNotification(context)
                                                android.widget.Toast.makeText(
                                                    context,
                                                    context.getString(R.string.notifications_enabled_toast),
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                // Request permission
                                                notificationPermissionLauncher.launch(
                                                    android.Manifest.permission.POST_NOTIFICATIONS
                                                )
                                                isEnabled = true // Will be set in launcher callback
                                            }
                                        } else {
                                            // No permission needed for Android < 13
                                            isEnabled = true
                                            com.agriscan.app.notifications.NotificationScheduler
                                                .scheduleDailyNotification(context)
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        context.getString(R.string.notifications_enabled_toast),
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                        }
                                    } else {
                                        // Cancel notifications
                                        isEnabled = false
                                        com.agriscan.app.notifications.NotificationScheduler
                                            .cancelDailyNotification(context)
                                        android.widget.Toast.makeText(
                                            context,
                                            "Daily notifications disabled",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Next 6 Days Section
                    Text(
                        text = stringResource(R.string.next_6_days),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                     // Forecast List with dynamic dates
                    val forecasts = remember {
                        val calendar = Calendar.getInstance()
                        val sdf = SimpleDateFormat("EEE", Locale.getDefault())
                        val icons = listOf("10d", "02d", "10d", "01d", "04d", "02d")
                        val temps = listOf("15°C", "15°C", "16°C", "14°C", "15°C", "16°C")
                        
                        (0..5).map { i ->
                            calendar.add(Calendar.DAY_OF_YEAR, 1)
                            val dayName = sdf.format(calendar.time)
                            DailyForecast(dayName, icons.getOrElse(i){"01d"}, temps.getOrElse(i){"15°C"})
                        }
                    }
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(forecasts) { forecast ->
                            ForecastDayCard(forecast)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun ForecastDayCard(forecast: DailyForecast) {
    Card(
        modifier = Modifier.width(80.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = forecast.day,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Emoji weather icon
            val emoji = when {
                forecast.icon.contains("01") -> "☀️"
                forecast.icon.contains("02") -> "⛅"
                forecast.icon.contains("03") || forecast.icon.contains("04") -> "☁️"
                forecast.icon.contains("09") || forecast.icon.contains("10") -> "🌧️"
                forecast.icon.contains("11") -> "⛈️"
                forecast.icon.contains("13") -> "❄️"
                else -> "🌤️"
            }
            
            Text(
                text = emoji,
                fontSize = 32.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = forecast.temperature,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
        }
    }
}

