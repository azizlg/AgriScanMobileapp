package com.agriscan.app.ui.dashboard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color as AndroidColor
import android.location.Location
import android.preference.PreferenceManager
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import androidx.core.content.ContextCompat
import com.agriscan.app.data.scan.ScanRecord
import com.google.android.gms.location.FusedLocationProviderClient
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R
import com.agriscan.app.utils.TranslationHelper

/**
 * Dashboard Analytics Tab - Beautiful, professional dashboard with map and recent scans
 */
@Composable
fun DashboardAnalyticsTab(
    userId: String,
    fusedLocationClient: FusedLocationProviderClient,
    modifier: Modifier = Modifier
) {
    val viewModel: DashboardViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    //Load scans on first composition
    LaunchedEffect(Unit) {
        viewModel.loadUserScans(userId)
    }
    
    when (val state = uiState) {
        is DashboardUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF3B82F6))
            }
        }
        is DashboardUiState.Error -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(state.message, color = Color(0xFFEF4444))
            }
        }
        is DashboardUiState.Success -> {
            DashboardAnalyticsContent(
                scans = state.scans,
                allScans = state.allScans,
                recentScans = state.recentScans,
                statistics = state.statistics,
                fusedLocationClient = fusedLocationClient,
                modifier = modifier
            )
        }
    }
}

@Composable
fun DashboardAnalyticsContent(
    scans: List<ScanRecord>,
    allScans: List<ScanRecord>,
    recentScans: List<ScanRecord>,
    statistics: ScanStatistics,
    fusedLocationClient: FusedLocationProviderClient,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedScan by remember { mutableStateOf<ScanRecord?>(null) }
    val mapController = remember { mutableStateOf<MapView?>(null) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFFAFAFA))
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = stringResource(R.string.dashboard_analytics_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Statistics Cards
        StatisticsCardsRow(statistics = statistics)
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Charts Section
        ChartsSection(
            allScans = allScans,
            scans = scans
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Recent Scans Section
        if (recentScans.isNotEmpty()) {
            Text(
                text = stringResource(R.string.recent_scans_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            RecentScansRow(
                recentScans = recentScans,
                onScanClick = { scan ->
                    selectedScan = scan
                }
            )
            
            Spacer(modifier = Modifier.height(20.dp))
        }
        
        // Map Section
        Text(
            text = stringResource(R.string.scan_locations_title),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        ProfessionalMapSection(
            scans = scans,
            fusedLocationClient = fusedLocationClient,
            selectedScan = selectedScan,
            mapController = mapController,
            onMapReady = { mapView ->
                mapController.value = mapView
            }
        )
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun StatisticsCardsRow(statistics: ScanStatistics) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatisticCard(
            title = stringResource(R.string.stat_total),
            count = statistics.total,
            icon = Icons.Default.Analytics,
            gradient = Brush.linearGradient(
                colors = listOf(Color(0xFF3B82F6), Color(0xFF2563EB))
            ),
            modifier = Modifier.weight(1f)
        )
        
        StatisticCard(
            title = stringResource(R.string.stat_healthy),
            count = statistics.healthy,
            icon = Icons.Default.CheckCircle,
            gradient = Brush.linearGradient(
                colors = listOf(Color(0xFF22C55E), Color(0xFF16A34A))
            ),
            modifier = Modifier.weight(1f)
        )
        
        StatisticCard(
            title = stringResource(R.string.stat_unhealthy),
            count = statistics.unhealthy,
            icon = Icons.Default.Cancel,
            gradient = Brush.linearGradient(
                colors = listOf(Color(0xFFEF4444), Color(0xFFDC2626))
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatisticCard(
    title: String,
    count: Int,
    icon: ImageVector,
    gradient: Brush,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(24.dp)
                )
                
                Column {
                    Text(
                        text = count.toString(),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
fun RecentScansRow(
    recentScans: List<ScanRecord>,
    onScanClick: (ScanRecord) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(recentScans) { scan ->
            RecentScanCard(scan = scan, onClick = { onScanClick(scan) })
        }
    }
}

@Composable
fun RecentScanCard(
    scan: ScanRecord,
    onClick: () -> Unit
) {
    val isHealthy = scan.isHealthy()
    val gradient = if (isHealthy) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFD1FAE5), Color(0xFFA7F3D0))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFEE2E2), Color(0xFFFECACA))
        )
    }
    
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(200.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Status Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isHealthy) Color(0xFF22C55E) else Color(0xFFEF4444)
                ) {
                    Text(
                        text = if (isHealthy) stringResource(R.string.status_healthy) else stringResource(R.string.status_unhealthy),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                // Plant Info
                Column {
                    val speciesName = scan.species
                    val displaySpecies = if (speciesName != null) {
                        com.agriscan.app.utils.TranslationHelper.translateSpeciesName(LocalContext.current, speciesName)
                    } else {
                        stringResource(R.string.unknown_plant)
                    }
                    
                    Text(
                        text = displaySpecies,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Confidence
                    Text(
                        text = stringResource(R.string.confident_format, scan.confidence),
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Date
                    Text(
                        text = scan.formattedDate(),
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfessionalMapSection(
    scans: List<ScanRecord>,
    fusedLocationClient: FusedLocationProviderClient,
    selectedScan: ScanRecord?,
    mapController: MutableState<MapView?>,
    onMapReady: (MapView) -> Unit
) {
    val context = LocalContext.current
    var userLocation by remember { mutableStateOf<GeoPoint?>(null) }
    
    // Get user location
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                location?.let {
                    userLocation = GeoPoint(it.latitude, it.longitude)
                }
            }
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box {
            AndroidView(
                factory = { ctx ->
                    Configuration.getInstance().load(
                        ctx,
                        PreferenceManager.getDefaultSharedPreferences(ctx)
                    )
                    
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        
                        // Set initial position - zoom to most recent scan if available
                        val centerPoint: GeoPoint
                        val zoomLevel: Double
                        
                        if (scans.isNotEmpty()) {
                            // Get the most recent scan (first in the list since sorted by date)
                            val mostRecentScan = scans.firstOrNull()
                            val mostRecentLocation = mostRecentScan?.parseLocation()
                            
                            if (mostRecentLocation != null) {
                                // Center on most recent scan with close zoom
                                centerPoint = GeoPoint(mostRecentLocation.first, mostRecentLocation.second)
                                zoomLevel = 18.0 // Much closer zoom for single scan
                            } else {
                                // Fallback: calculate center from all scans
                                val locations = scans.mapNotNull { it.parseLocation() }
                                if (locations.isNotEmpty()) {
                                    val avgLat = locations.map { it.first }.average()
                                    val avgLng = locations.map { it.second }.average()
                                    centerPoint = GeoPoint(avgLat, avgLng)
                                    zoomLevel = 12.0
                                } else {
                                    centerPoint = userLocation ?: GeoPoint(40.7128, -74.0060)
                                    zoomLevel = 10.0
                                }
                            }
                        } else {
                            // No scans - use user location or default
                            centerPoint = userLocation ?: GeoPoint(40.7128, -74.0060)
                            zoomLevel = 10.0
                        }
                        
                        controller.setZoom(zoomLevel)
                        controller.setCenter(centerPoint)
                        
                        // Add professional markers
                        scans.forEach { scan ->
                            scan.parseLocation()?.let { (lat, lng) ->
                                val isHealthy = scan.isHealthy()
                                
                                // Create professional custom marker
                                    // Translate names
                                    val displaySpecies = if (scan.species != null) {
                                        com.agriscan.app.utils.TranslationHelper.translateSpeciesName(ctx, scan.species)
                                    } else {
                                        ctx.getString(R.string.unknown_plant)
                                    }
                                    
                                    val displayDisease = if (scan.disease != null) {
                                        com.agriscan.app.utils.TranslationHelper.translateDiseaseName(ctx, scan.disease)
                                    } else {
                                        ""
                                    }
                                    
                                    val marker = Marker(this).apply {
                                        position = GeoPoint(lat, lng)
                                        icon = createMarkerDrawable(ctx, isHealthy)
                                        title = displaySpecies
                                        snippet = """
                                            ${if (isHealthy) ctx.getString(R.string.marker_healthy_prefix) else "${ctx.getString(R.string.marker_unhealthy_prefix)} $displayDisease"}
                                            ${ctx.getString(R.string.confidence_prefix)} ${scan.confidence}%
                                            ${ctx.getString(R.string.date_prefix)} ${scan.formattedDate()}
                                        """.trimIndent()
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                }
                                overlays.add(marker)
                            }
                        }
                        
                        invalidate()
                        onMapReady(this)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // Legend Overlay - Only Green and Red
            MapLegendOverlay(
                healthyCount = scans.count { it.isHealthy() },
                unhealthyCount = scans.count { !it.isHealthy() }
            )
        }
    }
    
    // Update map when selectedScan changes
    LaunchedEffect(selectedScan) {
        selectedScan?.parseLocation()?.let { (lat, lng) ->
            mapController.value?.let { mapView ->
                mapView.controller.apply {
                    setZoom(18.0)
                    setCenter(GeoPoint(lat, lng))
                    mapView.invalidate()
                }
            }
        }
    }
}

/**
 * Charts Section - Displays various analytics charts
 */
@Composable
fun ChartsSection(
    allScans: List<ScanRecord>,
    scans: List<ScanRecord>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.analytics_title),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Disease Distribution Chart
        if (allScans.isNotEmpty()) {
            DiseaseDistributionChart(allScans = allScans)
        }
        
        // Scan Activity Over Time
        if (allScans.isNotEmpty()) {
            ScanActivityChart(allScans = allScans)
        }
        
        // Species Distribution
        if (allScans.isNotEmpty()) {
            SpeciesDistributionChart(allScans = allScans)
        }
    }
}

/**
 * Disease Distribution Pie Chart
 */
@Composable
fun DiseaseDistributionChart(allScans: List<ScanRecord>) {
    val healthyCount = allScans.count { it.isHealthy() }
    val unhealthyCount = allScans.count { !it.isHealthy() }
    val total = allScans.size
    
    if (total == 0) return
    
    val healthyPercentage = (healthyCount.toFloat() / total) * 100f
    val unhealthyPercentage = (unhealthyCount.toFloat() / total) * 100f
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.disease_distribution_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Pie Chart
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2, size.height / 2)
                        val radius = size.minDimension / 2 - 20.dp.toPx()
                        
                        // Draw healthy slice (green)
                        val healthyAngle = (healthyPercentage / 100f) * 360f
                        drawArc(
                            color = Color(0xFF22C55E),
                            startAngle = -90f,
                            sweepAngle = healthyAngle,
                            useCenter = true,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(radius * 2, radius * 2)
                        )
                        
                        // Draw unhealthy slice (red)
                        drawArc(
                            color = Color(0xFFEF4444),
                            startAngle = -90f + healthyAngle,
                            sweepAngle = unhealthyPercentage / 100f * 360f,
                            useCenter = true,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(radius * 2, radius * 2)
                        )
                    }
                }
                
                // Legend
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LegendItem(
                        color = Color(0xFF22C55E),
                        label = stringResource(R.string.stat_healthy),
                        count = healthyCount,
                        percentage = healthyPercentage
                    )
                    LegendItem(
                        color = Color(0xFFEF4444),
                        label = stringResource(R.string.stat_unhealthy),
                        count = unhealthyCount,
                        percentage = unhealthyPercentage
                    )
                }
            }
        }
    }
}

/**
 * Scan Activity Over Time Line Chart
 */
@Composable
fun ScanActivityChart(allScans: List<ScanRecord>) {
    // Get last 7 days from today
    val today = java.time.LocalDate.now()
    val last7Days = (0..6).map { today.minusDays(it.toLong()) }.reversed()
    
    // Group scans by date
    val scansByDate = allScans
        .mapNotNull { scan ->
            scan.created_at?.let {
                try {
                    val date = java.time.ZonedDateTime.parse(it, java.time.format.DateTimeFormatter.ISO_DATE_TIME)
                    date.toLocalDate() to scan
                } catch (e: Exception) {
                    null
                }
            }
        }
        .groupBy({ it.first }, { it.second })
        .mapValues { it.value.size }
    
    // Create data for last 7 days (including days with 0 scans)
    val chartData = last7Days.map { date ->
        date to (scansByDate[date] ?: 0)
    }
    
    val maxScans = chartData.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.scan_activity_7days),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (chartData.isNotEmpty()) {
                        val paddingLeft = 50.dp.toPx()
                        val paddingRight = 20.dp.toPx()
                        val paddingTop = 30.dp.toPx()
                        val paddingBottom = 50.dp.toPx()
                        
                        val chartWidth = size.width - paddingLeft - paddingRight
                        val chartHeight = size.height - paddingTop - paddingBottom
                        val startX = paddingLeft
                        val startY = size.height - paddingBottom
                        val stepX = chartWidth / (chartData.size - 1).coerceAtLeast(1)
                        
                        // Draw grid lines
                        val gridLineColor = Color(0xFFE2E8F0)
                        for (i in 0..4) {
                            val y = startY - (i * chartHeight / 4)
                            drawLine(
                                color = gridLineColor,
                                start = Offset(startX, y),
                                end = Offset(startX + chartWidth, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        
                        // Draw Y-axis labels
                        val textPaint = android.graphics.Paint().apply {
                            textSize = 10.sp.toPx()
                            color = android.graphics.Color.parseColor("#64748B")
                            isAntiAlias = true
                        }
                        for (i in 0..4) {
                            val value = (maxScans * (4 - i) / 4)
                            val y = startY - (i * chartHeight / 4)
                            val text = if (value == 0) "0" else value.toString()
                            drawContext.canvas.nativeCanvas.drawText(
                                text,
                                startX - 45.dp.toPx(),
                                y + 4.dp.toPx(),
                                textPaint
                            )
                        }
                        
                        // Draw chart line and points
                        val path = Path()
                        var firstPoint = true
                        
                        chartData.forEachIndexed { index, (date, count) ->
                            val y = startY - (count.toFloat() / maxScans) * chartHeight
                            val x = startX + (index * stepX)
                            
                            val point = Offset(x, y)
                            
                            if (firstPoint) {
                                path.moveTo(point.x, point.y)
                                firstPoint = false
                            } else {
                                path.lineTo(point.x, point.y)
                            }
                            
                            // Draw point with white border
                            drawCircle(
                                color = Color.White,
                                radius = 8.dp.toPx(),
                                center = point
                            )
                            drawCircle(
                                color = Color(0xFF3B82F6),
                                radius = 6.dp.toPx(),
                                center = point
                            )
                            
                            // Draw count label above point
                            if (count > 0) {
                                val countText = count.toString()
                                val textWidth = textPaint.measureText(countText)
                                drawContext.canvas.nativeCanvas.drawText(
                                    countText,
                                    point.x - textWidth / 2,
                                    point.y - 12.dp.toPx(),
                                    textPaint.apply {
                                        color = android.graphics.Color.parseColor("#3B82F6")
                                        textSize = 11.sp.toPx()
                                        isFakeBoldText = true
                                    }
                                )
                            }
                        }
                        
                        // Draw line
                        drawPath(
                            path = path,
                            color = Color(0xFF3B82F6),
                            style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        )
                        
                        // Draw X-axis labels (dates)
                        chartData.forEachIndexed { index, (date, _) ->
                            val x = startX + (index * stepX)
                            val dateText = date.format(java.time.format.DateTimeFormatter.ofPattern("MMM d"))
                            val textWidth = textPaint.measureText(dateText)
                            drawContext.canvas.nativeCanvas.drawText(
                                dateText,
                                x - textWidth / 2,
                                startY + 20.dp.toPx(),
                                textPaint.apply {
                                    color = android.graphics.Color.parseColor("#64748B")
                                    textSize = 10.sp.toPx()
                                    isFakeBoldText = false
                                }
                            )
                        }
                    }
                }
            }
            
            // Summary stats
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val totalScans = chartData.sumOf { it.second }
                val avgScans = if (chartData.isNotEmpty()) totalScans / chartData.size else 0
                
                StatItem("Total", totalScans.toString())
                StatItem("Avg/Day", String.format("%.1f", avgScans.toFloat()))
                StatItem("Peak", chartData.maxOfOrNull { it.second }.toString())
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3B82F6)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF64748B)
        )
    }
}

/**
 * Species Distribution Bar Chart
 */
@Composable
fun SpeciesDistributionChart(allScans: List<ScanRecord>) {
    val speciesCounts = allScans
        .mapNotNull { it.species }
        .groupBy { it }
        .mapValues { it.value.size }
        .toList()
        .sortedByDescending { it.second }
        .take(5) // Top 5 species
    
    if (speciesCounts.isEmpty()) return
    
    val maxCount = speciesCounts.maxOfOrNull { it.second } ?: 1
    val context = LocalContext.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.top_species_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                speciesCounts.forEach { (species, count) ->
                    val translatedSpecies = TranslationHelper.translateSpeciesName(context, species)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = translatedSpecies,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1A1A1A),
                            modifier = Modifier.width(100.dp)
                        )
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(24.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE0F2FE))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((count.toFloat() / maxCount))
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF3B82F6), Color(0xFF2563EB))
                                        )
                                    )
                            )
                        }
                        
                        Text(
                            text = count.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            modifier = Modifier.width(30.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LegendItem(
    color: Color,
    label: String,
    count: Int,
    percentage: Float
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )
            Text(
                text = "$count (${String.format("%.1f", percentage)}%)",
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )
        }
    }
}

@Composable
fun BoxScope.MapLegendOverlay(
    healthyCount: Int,
    unhealthyCount: Int
) {
    Surface(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.95f),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Legend",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
            
            MapLegendItem(
                color = Color(0xFF22C55E),
                label = "Healthy",
                count = healthyCount
            )
            MapLegendItem(
                color = Color(0xFFEF4444),
                label = "Unhealthy",
                count = unhealthyCount
            )
        }
    }
}

@Composable
fun MapLegendItem(color: Color, label: String, count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label ($count)",
            fontSize = 11.sp,
            color = Color(0xFF475569)
        )
    }
}

/**
 * Create professional custom marker icon
 * Beautiful pin design with gradient, drop shadow, and health indicator
 */
fun createMarkerDrawable(context: Context, isHealthy: Boolean): android.graphics.drawable.Drawable {
    val size = 48
    val bitmap = Bitmap.createBitmap(size, size + 20, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    // Define colors
    val primaryColor = if (isHealthy) {
        AndroidColor.parseColor("#22C55E")
    } else {
        AndroidColor.parseColor("#EF4444")
    }
    
    val secondaryColor = if (isHealthy) {
        AndroidColor.parseColor("#16A34A")
    } else {
        AndroidColor.parseColor("#DC2626")
    }
    
    // Shadow
    paint.color = AndroidColor.parseColor("#40000000")
    paint.style = Paint.Style.FILL
    canvas.drawCircle(size / 2f, size / 2f + 3, size / 2.5f, paint)
    
    // Main circle
    paint.color = primaryColor
    canvas.drawCircle(size / 2f, size / 2f, size / 2.5f, paint)
    
    // Inner circle
    paint.color = secondaryColor
    canvas.drawCircle(size / 2f, size / 2f, size / 3.5f, paint)
    
    // White border
    paint.color = AndroidColor.WHITE
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 3f
    canvas.drawCircle(size / 2f, size / 2f, size / 2.5f, paint)
    
    // Pointer
    paint.style = Paint.Style.FILL
    paint.color = primaryColor
    val path = android.graphics.Path()
    path.moveTo(size / 2f, size.toFloat())
    path.lineTo((size / 2f) - 8, (size / 2f) + 10)
    path.lineTo((size / 2f) + 8, (size / 2f) + 10)
    path.close()
    canvas.drawPath(path, paint)
    
    // Icon
    paint.color = AndroidColor.WHITE
    paint.strokeWidth = 4f
    paint.style = Paint.Style.STROKE
    paint.strokeCap = Paint.Cap.ROUND
    
    if (isHealthy) {
        val checkPath = android.graphics.Path()
        checkPath.moveTo((size / 2f) - 6, size / 2f)
        checkPath.lineTo((size / 2f) - 2, (size / 2f) + 6)
        checkPath.lineTo((size / 2f) + 8, (size / 2f) - 6)
        canvas.drawPath(checkPath, paint)
    } else {
        canvas.drawLine(
            (size / 2f) - 6, (size / 2f) - 6,
            (size / 2f) + 6, (size / 2f) + 6,
            paint
        )
        canvas.drawLine(
            (size / 2f) + 6, (size / 2f) - 6,
            (size / 2f) - 6, (size / 2f) + 6,
            paint
        )
    }
    
    return android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
}
