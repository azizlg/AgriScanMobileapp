package com.agriscan.app.ui.library

import androidx.compose.foundation.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agriscan.app.data.crops.*
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropDetailScreen(
    cropId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { CropLibraryRepository(context) }
    val crop = remember { repository.getCropById(cropId) }
    
    var selectedTab by remember { mutableStateOf(0) }
    
    // Handle hardware back button
    BackHandler(onBack = onBackClick)
    
    // Chatbot state
    var showChatBot by remember { mutableStateOf(false) }
    val groqApiKey = "YOUR_GROQ_API_KEY_HERE" // TODO: Move to secure configuration
    
    // Chat dialog
    if (showChatBot) {
        ChatBotDialog(
            onDismiss = { showChatBot = false },
            apiKey = groqApiKey
        )
    }
    
    val tabs = listOf(
        stringResource(R.string.tab_overview),
        stringResource(R.string.tab_cultivation),
        stringResource(R.string.tab_requirements),
        stringResource(R.string.tab_nutrition),
        stringResource(R.string.tab_resources)
    )
    
    if (crop == null) {
        // Error state
        Scaffold { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Error, null, modifier = Modifier.size(64.dp))
                    Text(stringResource(R.string.crop_not_found))
                    TextButton(onClick = onBackClick) {
                        Text(stringResource(R.string.go_back))
                    }
                }
            }
        }
        return
    }
    
    val categoryColor = when (crop.category) {
        CropCategory.TREE.name -> Color(0xFF10B981)
        CropCategory.FIELD_CROP.name -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(crop.commonName) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back_button_desc))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = categoryColor.copy(alpha = 0.1f)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = categoryColor,
                edgePadding = 0.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
            
            // Tab Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8FAFC)),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    0 -> item { OverviewTab(crop, categoryColor) }
                    1 -> item { CultivationTab(crop, categoryColor) }
                    2 -> item { RequirementsTab(crop, categoryColor) }
                    3 -> item { NutritionTab(crop, categoryColor) }
                    4 -> item { ResourcesTab(crop, categoryColor) }
                }
                }
            }
        }
        
        // Draggable Messenger-Style Chat Button
        DraggableFloatingChatButton(
            onClick = { showChatBot = !showChatBot }
        )
    }
}


@Composable
fun OverviewTab(crop: CropKnowledge, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Hero Card with emoji and names
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                color.copy(alpha = 0.1f),
                                Color.White
                            )
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(120.dp),
                    shape = CircleShape,
                    color = color.copy(alpha = 0.2f),
                    border = BorderStroke(3.dp, color.copy(alpha = 0.4f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(crop.emoji, fontSize = 72.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    crop.commonName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                
                Text(
                    crop.scientificName,
                    fontSize = 16.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = Color(0xFF64748B)
                )
                
                Text(
                    crop.arabicName,
                    fontSize = 18.sp,
                    color = Color(0xFF475569)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = color.copy(alpha = 0.15f)
                ) {
                    Text(
                        when (crop.category) {
                            CropCategory.TREE.name -> stringResource(R.string.category_tree_crop)
                            CropCategory.FIELD_CROP.name -> stringResource(R.string.category_field_crop)
                            else -> stringResource(R.string.category_vegetable_crop)
                        },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
            }
        }
        
        // Description Card
        InfoCard(title = stringResource(R.string.about_title), icon = Icons.Default.Info, color = color) {
            Text(
                crop.shortDescription,
                fontSize = 15.sp,
                lineHeight = 24.sp,
                color = Color(0xFF475569)
            )
        }
        
        // Quick Stats Grid
        InfoCard(title = stringResource(R.string.quick_facts_title), icon = Icons.Default.Speed, color = color) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StatRow(
                    label = stringResource(R.string.growth_cycle_label),
                    value = "${crop.cultivationTimeline.totalCycleDays} ${stringResource(R.string.unit_days)}",
                    icon = Icons.Default.CalendarToday
                )
                StatRow(
                    label = stringResource(R.string.average_yield_label),
                    value = "${crop.financialBenchmarks.averageYieldPerHa} ${stringResource(R.string.unit_tons_ha)}",
                    icon = Icons.Default.Agriculture
                )
                StatRow(
                    label = stringResource(R.string.water_requirement_label),
                    value = "${crop.waterNeeds.annualRequirement} ${stringResource(R.string.unit_m3_ha)}",
                    icon = Icons.Default.WaterDrop
                )
                StatRow(
                    label = stringResource(R.string.market_demand_label),
                    value = crop.financialBenchmarks.marketDemand,
                    icon = Icons.Default.TrendingUp
                )
            }
        }
        
        // Common Varieties
        if (crop.commonVarieties.isNotEmpty()) {
            InfoCard(title = stringResource(R.string.popular_varieties_title), icon = Icons.Default.Diversity3, color = color) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(crop.commonVarieties) { variety ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = color.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
                        ) {
                            Text(
                                variety,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = color
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CultivationTab(crop: CropKnowledge, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Planting Window
        InfoCard(title = stringResource(R.string.planting_season_title), icon = Icons.Default.Eco, color = color) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(stringResource(R.string.start_label), fontSize = 12.sp, color = Color(0xFF64748B))
                    Text(
                        crop.cultivationTimeline.plantingMonthsStart,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                }
                Icon(Icons.Default.ArrowForward, null, tint = color)
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.end_label), fontSize = 12.sp, color = Color(0xFF64748B))
                    Text(
                        crop.cultivationTimeline.plantingMonthsEnd,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                }
            }
        }
        
        // Harvest Window  
        InfoCard(title = stringResource(R.string.harvest_season_title), icon = Icons.Default.Agriculture, color = color) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(stringResource(R.string.start_label), fontSize = 12.sp, color = Color(0xFF64748B))
                    Text(
                        crop.cultivationTimeline.harvestMonthsStart,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                }
                Icon(Icons.Default.ArrowForward, null, tint = color)
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.end_label), fontSize = 12.sp, color = Color(0xFF64748B))
                    Text(
                        crop.cultivationTimeline.harvestMonthsEnd,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                }
            }
        }
        
        // Growth Stages
        if (crop.cultivationTimeline.growthStages.isNotEmpty()) {
            InfoCard(title = stringResource(R.string.growth_stages_title), icon = Icons.Default.Timeline, color = color) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    crop.cultivationTimeline.growthStages.forEachIndexed { index, stage ->
                        GrowthStageCard(stage, index + 1, color)
                    }
                }
            }
        }
        
        // Best Practices
        if (crop.bestPractices.isNotEmpty()) {
            InfoCard(title = stringResource(R.string.best_practices_title), icon = Icons.Default.CheckCircle, color = color) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    crop.bestPractices.forEach { practice ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Check,
                                null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                practice,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = Color(0xFF475569),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RequirementsTab(crop: CropKnowledge, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Temperature
        InfoCard(title = stringResource(R.string.temperature_title), icon = Icons.Default.Thermostat, color = color) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.optimal_range_label), fontSize = 12.sp, color = Color(0xFF64748B))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${crop.botanicalRequirements.temperature.optimalMin}°C",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(stringResource(R.string.to_connector), fontSize = 14.sp, color = Color(0xFF94A3B8))
                    Text(
                        "${crop.botanicalRequirements.temperature.optimalMax}°C",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
                
                Divider()
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(stringResource(R.string.minimum_label), fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            "${crop.botanicalRequirements.temperature.absoluteMin}°C",
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(stringResource(R.string.maximum_label), fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            "${crop.botanicalRequirements.temperature.absoluteMax}°C",
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        
        // Soil pH
        InfoCard(title = stringResource(R.string.soil_ph_title), icon = Icons.Default.Science, color = color) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.optimal_prefix) + " ${crop.botanicalRequirements.soilPH.optimal}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    stringResource(R.string.range_prefix) + " ${crop.botanicalRequirements.soilPH.min} - ${crop.botanicalRequirements.soilPH.max}",
                    fontSize = 14.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
        
        // Soil Types
        InfoCard(title = stringResource(R.string.suitable_soil_types_title), icon = Icons.Default.Landscape, color = color) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(crop.botanicalRequirements.soilTypes) { soilType ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f))
                    ) {
                        Text(
                            soilType,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFF59E0B)
                        )
                    }
                }
            }
        }
        
        // Water Requirements
        InfoCard(title = stringResource(R.string.water_requirements_title), icon = Icons.Default.WaterDrop, color = color) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StatRow(
                    label = stringResource(R.string.annual_requirement_label),
                    value = "${crop.waterNeeds.annualRequirement} ${stringResource(R.string.unit_m3_ha)}",
                    icon = Icons.Default.WaterDrop
                )
                StatRow(
                    label = stringResource(R.string.peak_daily_need_label),
                    value = "${crop.waterNeeds.peakDailyRequirement} ${stringResource(R.string.unit_mm_day)}",
                    icon = Icons.Default.Speed
                )
                StatRow(
                    label = stringResource(R.string.drought_sensitivity_label),
                    value = crop.waterNeeds.droughtSensitivity,
                    icon = Icons.Default.Warning
                )
                StatRow(
                    label = stringResource(R.string.water_efficiency_label),
                    value = crop.waterNeeds.waterEfficiency,
                    icon = Icons.Default.EmojiEvents
                )
            }
        }
    }
}

@Composable
fun NutritionTab(crop: CropKnowledge, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // NPK Removal Rates
        InfoCard(title = stringResource(R.string.npk_removal_title), icon = Icons.Default.Biotech, color = color) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NutrientBadge("N", crop.nutrientBenchmarks.nRemovalPerTon, Color(0xFF3B82F6))
                NutrientBadge("P", crop.nutrientBenchmarks.pRemovalPerTon, Color(0xFFEF4444))
                NutrientBadge("K", crop.nutrientBenchmarks.kRemovalPerTon, Color(0xFF10B981))
            }
        }
        
        // Recommended NPK Ratio
        InfoCard(title = stringResource(R.string.recommended_npk_title), icon = Icons.Default.Science, color = color) {
            Text(
                crop.nutrientBenchmarks.recommendedNPKRatio,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        
        // Fertilization Schedule
        if (crop.nutrientBenchmarks.fertilizerSchedule.isNotEmpty()) {
            InfoCard(title = stringResource(R.string.fertilization_schedule_title), icon = Icons.Default.CalendarMonth, color = color) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    crop.nutrientBenchmarks.fertilizerSchedule.forEach { stage ->
                        FertilizerStageCard(stage, color)
                    }
                }
            }
        }
        
        // Micronutrients
        if (crop.nutrientBenchmarks.micronutrients.isNotEmpty()) {
            InfoCard(title = stringResource(R.string.essential_micronutrients_title), icon = Icons.Default.WaterDrop, color = color) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(crop.nutrientBenchmarks.micronutrients) { nutrient ->
                        Surface(
                            shape = CircleShape,
                            color = color.copy(alpha = 0.15f),
                            border = BorderStroke(2.dp, color.copy(alpha = 0.4f))
                        ) {
                            Text(
                                nutrient,
                                modifier = Modifier.padding(16.dp),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResourcesTab(crop: CropKnowledge, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // External Resources
        if (crop.resources.isNotEmpty()) {
            InfoCard(title = stringResource(R.string.learning_resources_title), icon = Icons.Default.Link, color = color) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    crop.resources.forEach { resource ->
                        ResourceLinkCard(resource, color)
                    }
                }
            }
        }
        
        // Certification Options
        if (crop.certificationOptions.isNotEmpty()) {
            InfoCard(title = stringResource(R.string.certification_opportunities_title), icon = Icons.Default.VerifiedUser, color = color) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(crop.certificationOptions) { cert ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Verified,
                                    null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    cert,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF10B981)
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Pests and Diseases
        if (crop.pestsAndDiseases.isNotEmpty()) {
            InfoCard(title = stringResource(R.string.common_issues_title), icon = Icons.Default.BugReport, color = color) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    crop.pestsAndDiseases.forEach { issue ->
                        PestDiseaseCard(issue, color)
                    }
                }
            }
        }
    }
}

// Helper Composables

@Composable
fun InfoCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
                Text(
                    title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun StatRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
            Text(label, fontSize = 14.sp, color = Color(0xFF64748B))
        }
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
    }
}

@Composable
fun GrowthStageCard(stage: GrowthStage, number: Int, color: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = color.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "$number",
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(stage.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(stage.duration, fontSize = 12.sp, color = Color(0xFF64748B))
            }
        }
    }
}

@Composable
fun NutrientBadge(symbol: String, value: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = color.copy(alpha = 0.15f),
            border = BorderStroke(2.dp, color.copy(alpha = 0.4f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        symbol,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(
                        String.format("%.1f", value),
                        fontSize = 12.sp,
                        color = color
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(stringResource(R.string.unit_kg_ton), fontSize = 10.sp, color = Color(0xFF94A3B8))
    }
}

@Composable
fun FertilizerStageCard(stage: FertilizationStage, color: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stage.stage, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(stage.timing, fontSize = 12.sp, color = Color(0xFF64748B))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                stringResource(R.string.application_prefix) + " ${stage.npkAmount}",
                fontSize = 13.sp,
                color = color,
                fontWeight = FontWeight.Medium
            )
            if (stage.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(stage.notes, fontSize = 12.sp, color = Color(0xFF64748B))
            }
        }
    }
}

@Composable
fun ResourceLinkCard(resource: ExternalResource, color: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                when (resource.type) {
                    "Video" -> Icons.Default.PlayCircle
                    "PDF" -> Icons.Default.PictureAsPdf
                    else -> Icons.Default.Article
                },
                null,
                tint = color
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(resource.title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text(resource.source, fontSize = 12.sp, color = Color(0xFF64748B))
            }
            Icon(Icons.Default.OpenInNew, null, tint = Color(0xFF94A3B8))
        }
    }
}

@Composable
fun PestDiseaseCard(issue: PestDisease, color: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when (issue.severity) {
            "High" -> Color(0xFFEF4444).copy(alpha = 0.1f)
            "Moderate" -> Color(0xFFF59E0B).copy(alpha = 0.1f)
            else -> Color(0xFF10B981).copy(alpha = 0.1f)
        },
        border = BorderStroke(
            1.dp,
            when (issue.severity) {
                "High" -> Color(0xFFEF4444).copy(alpha = 0.3f)
                "Moderate" -> Color(0xFFF59E0B).copy(alpha = 0.3f)
                else -> Color(0xFF10B981).copy(alpha = 0.3f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(issue.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (issue.severity) {
                        "High" -> Color(0xFFEF4444)
                        "Moderate" -> Color(0xFFF59E0B)
                        else -> Color(0xFF10B981)
                    }
                ) {
                    Text(
                        issue.severity,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(issue.symptoms, fontSize = 12.sp, color = Color(0xFF64748B))
        }
    }
}
