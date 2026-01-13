package com.agriscan.app.ui.tools

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.preference.PreferenceManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlin.math.*
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R

@Serializable
data class SerializableFieldPoint(
    val latitude: Double,
    val longitude: Double,
    val note: String = ""
)

data class FieldPoint(
    val geo: GeoPoint,
    val note: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldMappingScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    
    // Persistent storage helper functions
    fun savePoints(ctx: Context, pts: List<FieldPoint>) {
        val prefs = ctx.getSharedPreferences("FieldMapping", Context.MODE_PRIVATE)
        val serializablePoints = pts.map { SerializableFieldPoint(it.geo.latitude, it.geo.longitude, it.note) }
        val json = Json.encodeToString(serializablePoints)
        prefs.edit().putString("saved_points", json).apply()
    }
    
    fun loadPoints(ctx: Context): List<FieldPoint> {
        val prefs = ctx.getSharedPreferences("FieldMapping", Context.MODE_PRIVATE)
        val json = prefs.getString("saved_points", null) ?: return emptyList()
        return try {
            val serializablePoints = Json.decodeFromString<List<SerializableFieldPoint>>(json)
            serializablePoints.map { FieldPoint(GeoPoint(it.latitude, it.longitude), it.note) }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    // States
    var isSatelliteMode by remember { mutableStateOf(false) } // Default Standard to load fast
    var isWalkMode by remember { mutableStateOf(false) } // Kept for future use or simple toggle
    var points by remember { mutableStateOf(loadPoints(context)) } // Load saved points
    var areaHectares by remember { mutableStateOf(0.0) }
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    var locationAccuracy by remember { mutableStateOf<Float?>(null) }
    var mapController by remember { mutableStateOf<org.osmdroid.api.IMapController?>(null) }
    var hasCentered by remember { mutableStateOf(false) }
    var isRefreshingLocation by remember { mutableStateOf(false) }
    
    // Note Dialog State
    var showNoteDialog by remember { mutableStateOf(false) }
    var currentEditingIndex by remember { mutableStateOf(-1) }
    var currentNoteText by remember { mutableStateOf("") }
    
    // Lifecycle
    val lifecycleOwner = LocalLifecycleOwner.current
    
    // Custom Satellite Source (Google Hybrid - Most Reliable commonly used in OSMDroid overrides)
    val googleSat = remember {
        object : org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase(
            "GoogleHybrid",
            0, 20, 256, "",
            arrayOf("https://mt0.google.com", "https://mt1.google.com", "https://mt2.google.com", "https://mt3.google.com")
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                return baseUrl + "/vt/lyrs=y&x=" + org.osmdroid.util.MapTileIndex.getX(pMapTileIndex) +
                        "&y=" + org.osmdroid.util.MapTileIndex.getY(pMapTileIndex) +
                        "&z=" + org.osmdroid.util.MapTileIndex.getZoom(pMapTileIndex)
            }
        }
    }
    
    // Setup
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
    }
    
    // Permission & Location Setup
    val locationManager = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    // Function to get accurate location (one-time)
    fun getAccurateLocation() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            isRefreshingLocation = true
            locationManager.getCurrentLocation(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).addOnSuccessListener { loc ->
                isRefreshingLocation = false
                if (loc != null) {
                    currentLocation = loc
                    locationAccuracy = loc.accuracy
                    if (!hasCentered && mapController != null) {
                        mapController?.setCenter(GeoPoint(loc.latitude, loc.longitude))
                        mapController?.setZoom(18.5)
                        hasCentered = true
                    }
                }
            }.addOnFailureListener {
                isRefreshingLocation = false
            }
        }
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            getAccurateLocation()
        }
    }

    // Get location once on screen load
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getAccurateLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Helper: Blue Dot Drawable
    fun getPinDrawable(hasNote: Boolean): android.graphics.drawable.Drawable {
        val size = 48
         val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint().apply {
            color = if (hasNote) android.graphics.Color.parseColor("#F59E0B") else android.graphics.Color.BLUE // Orange if note exists
            isAntiAlias = true
            style = android.graphics.Paint.Style.FILL
            setShadowLayer(5f, 0f, 2f, android.graphics.Color.DKGRAY)
        }
        canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - 4, paint)
        val borderPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }
        canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - 4, borderPaint)
        return android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
    }

    // Area Calc
    fun calculateArea(pts: List<FieldPoint>): Double {
        if (pts.size < 3) return 0.0
        val R = 6371000.0
        var area = 0.0
        if (pts.size > 2) {
            for (i in pts.indices) {
                val p1 = pts[i].geo
                val p2 = pts[(i + 1) % pts.size].geo
                val x1 = Math.toRadians(p1.longitude)
                val y1 = Math.toRadians(p1.latitude)
                val x2 = Math.toRadians(p2.longitude)
                val y2 = Math.toRadians(p2.latitude)
                area += (x2 - x1) * (2 + sin(y1) + sin(y2))
            }
            area = abs(area * R * R / 2.0)
        }
        return area / 10000.0
    }

    LaunchedEffect(points) {
        areaHectares = calculateArea(points)
        savePoints(context, points) // Auto-save whenever points change
    }

    // Note Input Dialog
    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text(stringResource(R.string.map_note_title)) },
            text = {
                OutlinedTextField(
                    value = currentNoteText,
                    onValueChange = { currentNoteText = it },
                    label = { Text(stringResource(R.string.map_note_hint)) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentEditingIndex in points.indices) {
                            val newPoints = points.toMutableList()
                            newPoints[currentEditingIndex] = newPoints[currentEditingIndex].copy(note = currentNoteText)
                            points = newPoints
                        }
                        showNoteDialog = false
                    }
                ) {
                    Text(stringResource(R.string.save_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text(stringResource(R.string.cancel_button)) }
            }
        )
    }

    BackHandler { onBackClick() }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { 
                    Column {
                        Text(stringResource(R.string.tool_field_mapping_title), fontWeight = FontWeight.Bold)
                        Text(if (isSatelliteMode) stringResource(R.string.map_satellite_view) else stringResource(R.string.map_standard_view), fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back_button_desc)) }
                },
                actions = {
                    IconButton(onClick = { 
                        if (currentLocation != null) mapController?.animateTo(GeoPoint(currentLocation!!.latitude, currentLocation!!.longitude))
                    }) {
                        Icon(Icons.Default.MyLocation, stringResource(R.string.map_locate_me), tint = Color(0xFF2563EB))
                    }
                    IconButton(onClick = { isSatelliteMode = !isSatelliteMode }) {
                        Icon(if (isSatelliteMode) Icons.Default.Map else Icons.Default.Satellite, stringResource(R.string.map_toggle_type), tint = Color.Unspecified)
                    }
                },
                colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Pin current location button
                if (currentLocation != null) {
                    SmallFloatingActionButton(
                        onClick = {
                            currentLocation?.let { loc ->
                                points = points + FieldPoint(GeoPoint(loc.latitude, loc.longitude), context.getString(R.string.map_point_prefix, points.size + 1))
                            }
                        },
                        containerColor = Color(0xFF10B981),
                        contentColor = Color.White
                    ) { Icon(Icons.Default.AddLocation, stringResource(R.string.map_pin_location)) }
                }
                
                if (points.isNotEmpty()) {
                    SmallFloatingActionButton(
                        onClick = { points = emptyList() },
                        containerColor = Color(0xFFEF4444),
                        contentColor = Color.White
                    ) { Icon(Icons.Default.Delete, stringResource(R.string.map_clear_all)) }
                    
                    SmallFloatingActionButton(
                        onClick = { points = points.dropLast(1) },
                        containerColor = Color.White,
                        contentColor = Color(0xFF1F2937)
                    ) { Icon(Icons.Default.Undo, stringResource(R.string.map_undo_last)) }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    MapView(context).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        lifecycleOwner.lifecycle.addObserver(object : androidx.lifecycle.DefaultLifecycleObserver {
                            override fun onResume(owner: androidx.lifecycle.LifecycleOwner) { this@apply.onResume() }
                            override fun onPause(owner: androidx.lifecycle.LifecycleOwner) { this@apply.onPause() }
                        })
                        controller.setZoom(15.0)
                        mapController = controller
                        
                        overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                if (p != null) {
                                    points = points + FieldPoint(p)
                                    return true
                                }
                                return false
                            }
                            override fun longPressHelper(p: GeoPoint?): Boolean = false
                        }))
                    }
                },
                update = { mapView ->
                    val source = if (isSatelliteMode) googleSat else TileSourceFactory.MAPNIK
                    if (mapView.tileProvider.tileSource.name() != source.name()) {
                        mapView.setTileSource(source)
                    }
                    
                    val eventOverlay = mapView.overlays.find { it is MapEventsOverlay }
                    mapView.overlays.clear()
                    if (eventOverlay != null) mapView.overlays.add(eventOverlay)
                    
                    currentLocation?.let { loc ->
                        val userGeo = GeoPoint(loc.latitude, loc.longitude)
                        val userMarker = Marker(mapView).apply {
                            position = userGeo
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            // Custom Blue Dot for "You are here"
                            val size = 40
                            val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
                            val canvas = android.graphics.Canvas(bitmap)
                            
                            // Outer Glow
                            val glowPaint = android.graphics.Paint().apply {
                                color = android.graphics.Color.argb(50, 37, 99, 235) // Transparent Blue
                                style = android.graphics.Paint.Style.FILL
                                isAntiAlias = true
                            }
                            canvas.drawCircle(size / 2f, size / 2f, size / 2f, glowPaint)
                            
                            // Inner Solid Dot
                            val paint = android.graphics.Paint().apply {
                                color = android.graphics.Color.BLUE
                                style = android.graphics.Paint.Style.FILL
                                isAntiAlias = true
                                setShadowLayer(3f, 0f, 1f, android.graphics.Color.DKGRAY)
                            }
                            canvas.drawCircle(size / 2f, size / 2f, size / 2.5f - 4, paint)
                            
                            // White Border
                            val borderPaint = android.graphics.Paint().apply {
                                color = android.graphics.Color.WHITE
                                style = android.graphics.Paint.Style.STROKE
                                strokeWidth = 3f
                                isAntiAlias = true
                            }
                            canvas.drawCircle(size / 2f, size / 2f, size / 2.5f - 4, borderPaint)

                            icon = android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
                            title = context.getString(R.string.map_you_are_here)
                        }
                        mapView.overlays.add(userMarker)
                    }

                    // Store polygon reference for real-time updates during drag
                    var fieldPolygon: Polygon? = null
                    
                    if (points.isNotEmpty()) {
                        val poly = Polygon().apply {
                            this.points = points.map { it.geo }
                            fillColor = android.graphics.Color.argb(60, 37, 99, 235)
                            strokeColor = android.graphics.Color.WHITE
                            strokeWidth = 3f
                        }
                        fieldPolygon = poly
                        mapView.overlays.add(poly)
                        
                        points.forEachIndexed { index, pt ->
                            val marker = Marker(mapView).apply {
                                position = pt.geo
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                icon = getPinDrawable(pt.note.isNotEmpty())
                                isDraggable = true
                                title = if (pt.note.isNotEmpty()) pt.note else context.getString(R.string.map_point_prefix, index + 1)
                                snippet = context.getString(R.string.map_tap_edit_note)
                                
                                setOnMarkerClickListener { _, _ ->
                                    currentEditingIndex = index
                                    currentNoteText = pt.note
                                    showNoteDialog = true
                                    true
                                }
                                
                                setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                                    override fun onMarkerDragStart(marker: Marker?) {}
                                    
                                    override fun onMarkerDrag(marker: Marker?) {
                                        // Update polygon in real-time by directly modifying its points
                                        marker?.let { m ->
                                            val tempPoints = points.toMutableList()
                                            tempPoints[index] = tempPoints[index].copy(geo = m.position)
                                            fieldPolygon?.points = tempPoints.map { it.geo }
                                            mapView.invalidate()
                                        }
                                    }
                                    
                                    override fun onMarkerDragEnd(marker: Marker?) {
                                        // Only update state when drag ends
                                        marker?.let { m ->
                                            val newPoints = points.toMutableList()
                                            newPoints[index] = newPoints[index].copy(geo = m.position)
                                            points = newPoints
                                        }
                                    }
                                })
                            }
                            mapView.overlays.add(marker)
                            if (pt.note.isNotEmpty()) marker.showInfoWindow()
                        }
                    }
                    
                    mapView.invalidate()
                }
            )
            
            // Center Crosshair (Lite +)
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.map_center),
                modifier = Modifier.align(Alignment.Center).size(24.dp),
                tint = Color(0xFF2563EB).copy(alpha = 0.8f) // Lite Blue +
            )
            
            // Accuracy indicator
            locationAccuracy?.let { accuracy ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            accuracy < 10 -> Color(0xFF10B981).copy(alpha = 0.9f) // Good: Green
                            accuracy < 30 -> Color(0xFFF59E0B).copy(alpha = 0.9f) // OK: Orange
                            else -> Color(0xFFEF4444).copy(alpha = 0.9f) // Poor: Red
                        }
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.GpsFixed,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.map_accuracy_format, accuracy.toInt()),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Card(
                modifier = Modifier.align(Alignment.TopCenter).padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.SquareFoot, null, tint = Color(0xFF2563EB))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.map_area_ha_format, areaHectares),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF1E3A8A)
                        )
                        Text(stringResource(R.string.map_zoom_field), fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}
