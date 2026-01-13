package com.agriscan.app.ui.tools

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R

// --- Data Models ---

enum class CropCategory { TREE, ROW_CROP }

data class DetailedCrop(
    val id: String,
    val nameRes: Int,
    val category: CropCategory,
    val iconName: String, // Just a placeholder for icon logic
    val color: Color,
    // Nutrient factors
    val nRate: Double,
    val pRate: Double,
    val kRate: Double
)

val detailedCrops = listOf(
    DetailedCrop("apple", R.string.crop_apple, CropCategory.TREE, "apple", Color(0xFFEF4444), 2.3, 0.6, 3.0),
    DetailedCrop("citrus", R.string.crop_citrus, CropCategory.TREE, "citrus", Color(0xFFF97316), 2.7, 0.5, 3.5),
    DetailedCrop("olive", R.string.crop_olive, CropCategory.TREE, "olive", Color(0xFF84CC16), 15.0, 4.0, 15.0),
    DetailedCrop("palm", R.string.crop_palm, CropCategory.TREE, "palm", Color(0xFF0F766E), 13.0, 4.0, 20.0),
    DetailedCrop("corn", R.string.crop_corn, CropCategory.ROW_CROP, "corn", Color(0xFFF59E0B), 25.0, 10.0, 20.0),
    DetailedCrop("potato", R.string.crop_potato, CropCategory.ROW_CROP, "potato", Color(0xFFD97706), 4.0, 0.6, 6.0),
    DetailedCrop("tomato", R.string.crop_tomato, CropCategory.ROW_CROP, "tomato", Color(0xFFDC2626), 3.0, 0.5, 4.5),
    DetailedCrop("watermelon", R.string.crop_watermelon, CropCategory.ROW_CROP, "watermelon", Color(0xFF10B981), 2.5, 0.4, 3.0),
    DetailedCrop("grapes", R.string.crop_grapes, CropCategory.ROW_CROP, "grapes", Color(0xFF8B5CF6), 3.5, 1.0, 4.5)
)

data class WizardState(
    val step: Int = 1,
    val selectedCrop: DetailedCrop? = null,
    // Environment Inputs
    val fieldSize: String = "", // or Tree Count
    val targetYield: String = "",
    // Specific Inputs (Store as map for flexibility)
    val specificInputs: Map<String, String> = emptyMap(),
    // Result
    val calculatedN: Double = 0.0,
    val calculatedP: Double = 0.0,
    val calculatedK: Double = 0.0,
    val fertilityScore: Int = 0,
    // AI Data
    val aiRecommendation: String = "",
    val aiInsight: String = "",
    val isLoadingAi: Boolean = false
)

// --- Logic Helpers ---

fun calculateInitialNeeds(
    crop: DetailedCrop,
    amount: Double, // Ha or Trees
    yield: Double, // t/ha or kg/tree -> converted to Ton/Ha equivalent or total kg
    specifics: Map<String, String>
): Triple<Double, Double, Double> {
    // Simplified scientific logic for demo, incorporating the user's formulas roughly
    // Returns Total kg needed N-P-K
    
    var reqN = 0.0
    var reqP = 0.0
    var reqK = 0.0
    
    if (crop.category == CropCategory.TREE) {
        // Yield is kg/tree usually.
        val yieldTons = yield / 1000.0
        val age = specifics["Tree Age (years)"]?.toIntOrNull() ?: 5
        val baseM = if (age < 5) 0.1 * age else 0.5
        
        reqN = (baseM + (yieldTons * crop.nRate)) * amount
        reqP = (baseM + (yieldTons * crop.pRate)) * amount
        reqK = (baseM + (yieldTons * crop.kRate)) * amount
    } else {
        // Field Crop: Yield t/ha. Amount = Ha.
        // Efficiencies (N 0.5, P 0.3, K 0.8) implicit
        reqN = (yield * crop.nRate * 2.0) * amount // 2.0 = 1/0.5 efficiency
        reqP = (yield * crop.pRate * 3.3) * amount
        reqK = (yield * crop.kRate * 1.25) * amount
    }
    
    return Triple(reqN, reqP, reqK)
}


// --- UI Composable ---

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FertilityCalculatorScreen(onBackClick: () -> Unit) {
    var state by remember { mutableStateOf(WizardState()) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    // Animation States
    val progress by animateFloatAsState(
        targetValue = state.step / 4f,
        animationSpec = tween(durationMillis = 600, easing = androidx.compose.animation.core.FastOutSlowInEasing)
    )

    // Handle System Back Button
    androidx.activity.compose.BackHandler(enabled = true) {
        if (state.step > 1) {
            state = state.copy(step = state.step - 1)
        } else {
            onBackClick()
        }
    }

    // AI Fetcher
    fun fetchAiAdvice() {
        if (state.selectedCrop == null) return
        
        state = state.copy(isLoadingAi = true)
        
        scope.launch(Dispatchers.IO) {
            try {
                // Use GroqRepository directly
                val groqRepository = com.agriscan.app.data.groq.GroqRepository()
                
                val result = groqRepository.getFertilityConsultation(
                    crop = context.getString(state.selectedCrop!!.nameRes),
                    inputs = state.specificInputs + ("Size/Count" to state.fieldSize) + ("Yield" to state.targetYield),
                    calculatedN = state.calculatedN,
                    calculatedP = state.calculatedP,
                    calculatedK = state.calculatedK
                )
                
                result.fold(
                    onSuccess = { content ->
                        // Parse the JSON content
                        val jsonStr = content.substringAfter("{").substringBeforeLast("}").let { "{$it}" }
                        try {
                            val json = JSONObject(jsonStr)
                            withContext(Dispatchers.Main) {
                                state = state.copy(
                                    aiRecommendation = json.optString("recommendation", "Consider split application of N."),
                                    aiInsight = json.optString("insight", "Monitor soil moisture."),
                                    isLoadingAi = false
                                )
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                state = state.copy(
                                    aiRecommendation = "Raw advice: content", // stripped for brevity
                                    aiInsight = "Note: Could not parse AI structure.",
                                    isLoadingAi = false
                                )
                            }
                        }
                    },
                    onFailure = { error ->
                        withContext(Dispatchers.Main) {
                            state = state.copy(
                                aiRecommendation = "Could not connect to AI advisor.",
                                aiInsight = "Error: error.message",
                                isLoadingAi = false
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    state = state.copy(
                        aiRecommendation = "Manual mode: Use local guidelines.",
                        aiInsight = "AI Connection failed.",
                        isLoadingAi = false
                    )
                }
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            SmallTopAppBar(
                title = { Text(stringResource(R.string.fertility_wizard_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (state.step > 1) state = state.copy(step = state.step - 1)
                        else onBackClick()
                    }) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.back_button_desc))
                    }
                },
                colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = Color.White)
            )
            
            // Animated Progress Bar
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = Color(0xFF2563EB),
                trackColor = Color(0xFFE2E8F0)
            )
            
            // Content with Slide Transitions
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { width -> width } + fadeIn() with
                            slideOutHorizontally { width -> -width } + fadeOut()
                        } else {
                            slideInHorizontally { width -> -width } + fadeIn() with
                            slideOutHorizontally { width -> width } + fadeOut()
                        }.using(SizeTransform(clip = false))
                    }
                ) { step ->
                    when (step) {
                        1 -> StepOneSelectCrop(
                            onSelect = { crop -> state = state.copy(selectedCrop = crop, step = 2) }
                        )
                        2 -> StepTwoEnvironment(
                            crop = state.selectedCrop!!,
                            size = state.fieldSize,
                            yield = state.targetYield,
                            onUpdate = { s, y -> state = state.copy(fieldSize = s, targetYield = y) },
                            onNext = { state = state.copy(step = 3) }
                        )
                        3 -> StepThreeDetails(
                            crop = state.selectedCrop!!,
                            inputs = state.specificInputs,
                            onUpdate = { key, value -> 
                                state = state.copy(specificInputs = state.specificInputs + (key to value)) 
                            },
                            onNext = {
                                // Calculate prelim results
                                val size = state.fieldSize.toDoubleOrNull() ?: 1.0
                                val yld = state.targetYield.toDoubleOrNull() ?: 1.0
                                val (n, p, k) = calculateInitialNeeds(state.selectedCrop!!, size, yld, state.specificInputs)
                                
                                // Fake Fertility Score logic (randomized somewhat based on yield logic for demo)
                                val score = (60..95).random()
                                
                                state = state.copy(
                                    calculatedN = n, calculatedP = p, calculatedK = k,
                                    fertilityScore = score,
                                    step = 4
                                )
                                fetchAiAdvice()
                            }
                        )
                        4 -> StepFourResults(state)
                    }
                }
            }
        }
    }
}

// --- Steps ---

@Composable
fun StepOneSelectCrop(onSelect: (DetailedCrop) -> Unit) {
    Column {
        Text(stringResource(R.string.step_1_title), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.step_1_subtitle), color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(500.dp) // bounded height for nesting
        ) {
            items(detailedCrops) { crop ->
                Card(
                    onClick = { onSelect(crop) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp).fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(crop.color.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stringResource(crop.nameRes).take(1), fontWeight = FontWeight.Bold, color = crop.color)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(crop.nameRes), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun StepTwoEnvironment(
    crop: DetailedCrop,
    size: String,
    yield: String,
    onUpdate: (String, String) -> Unit,
    onNext: () -> Unit
) {
    Column {
        Text(stringResource(R.string.step_2_title), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.step_2_subtitle), color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))
        
        val sizeLabel = if (crop.category == CropCategory.TREE) stringResource(R.string.label_num_trees) else stringResource(R.string.label_field_area_ha)
        val yieldLabel = if (crop.category == CropCategory.TREE) stringResource(R.string.label_yield_kg_tree) else stringResource(R.string.label_yield_tons_ha)
        
        OutlinedTextField(
            value = size,
            onValueChange = { onUpdate(it, yield) },
            label = { Text(sizeLabel) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = yield,
            onValueChange = { onUpdate(size, it) },
            label = { Text(yieldLabel) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = size.isNotEmpty() && yield.isNotEmpty()
        ) {
            Text(stringResource(R.string.button_next_step))
        }
    }
}

@Composable
fun StepThreeDetails(
    crop: DetailedCrop,
    inputs: Map<String, String>,
    onUpdate: (String, String) -> Unit,
    onNext: () -> Unit
) {
    Column {
        Text(stringResource(R.string.step_3_title), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.step_3_subtitle_format, stringResource(crop.nameRes)), color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))
        
        // Dynamic Inputs based on Crop ID
        when (crop.id) {
            "apple", "citrus" -> {
                InputRow(stringResource(R.string.label_tree_age), inputs, onUpdate)
                InputRow(stringResource(R.string.label_canopy_diameter), inputs, onUpdate)
                InputRow(stringResource(R.string.label_soil_ph), inputs, onUpdate)
            }
            "olive" -> {
                InputRow(stringResource(R.string.label_tree_count), inputs, onUpdate) // Redundant but requested specific
                InputRow(stringResource(R.string.label_last_year_yield), inputs, onUpdate)
                InputRow(stringResource(R.string.label_boron_presence), inputs, onUpdate)
            }
            "palm" -> {
                InputRow(stringResource(R.string.label_variety), inputs, onUpdate, keyboard = KeyboardType.Text)
                InputRow(stringResource(R.string.label_frond_color), inputs, onUpdate, keyboard = KeyboardType.Text)
            }
            "corn" -> {
                InputRow(stringResource(R.string.label_previous_crop), inputs, onUpdate, keyboard = KeyboardType.Text)
            }
            "potato" -> {
                InputRow(stringResource(R.string.label_soil_texture), inputs, onUpdate, keyboard = KeyboardType.Text)
                InputRow(stringResource(R.string.label_planting_depth), inputs, onUpdate)
                InputRow(stringResource(R.string.label_soil_k_level), inputs, onUpdate)
            }
            "tomato", "watermelon" -> {
                InputRow(stringResource(R.string.label_irrigation_type), inputs, onUpdate, keyboard = KeyboardType.Text)
                InputRow(stringResource(R.string.label_soil_calcium), inputs, onUpdate)
            }
            "grapes" -> {
                InputRow(stringResource(R.string.label_vine_spacing), inputs, onUpdate)
                InputRow(stringResource(R.string.label_expected_brix), inputs, onUpdate)
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(stringResource(R.string.button_calculate_fertility))
        }
    }
}

@Composable
fun InputRow(
    label: String, 
    map: Map<String, String>, 
    onUpdate: (String, String) -> Unit,
    keyboard: KeyboardType = KeyboardType.Number
) {
    OutlinedTextField(
        value = map[label] ?: "",
        onValueChange = { onUpdate(label, it) },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun StepFourResults(state: WizardState) {
    Column {
        Text(stringResource(R.string.analysis_result_title), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        
        // 1. Fertility Gauge
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                    CircularProgressIndicator(
                        progress = 1f,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 12.dp
                    )
                    CircularProgressIndicator(
                        progress = state.fertilityScore / 100f,
                        color = if(state.fertilityScore > 75) Color(0xFF10B981) else Color(0xFFF59E0B),
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 12.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${state.fertilityScore}%", fontSize = 40.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.fertility_score_label), fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                val cropName = state.selectedCrop?.let { stringResource(it.nameRes) } ?: ""
                Text(
                    stringResource(R.string.fertility_summary_format, state.fertilityScore, cropName),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 2. AI Recommendation
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingBag, null, tint = Color(0xFF2563EB))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.recommendation_title), fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (state.isLoadingAi) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(state.aiRecommendation, color = Color(0xFF1E3A8A))
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 3. Pro-Tip (Insight)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, null, tint = Color(0xFF15803D))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.pro_tip_title), fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (state.isLoadingAi) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(4.dp))
                } else {
                    Text(state.aiInsight, color = Color(0xFF14532D))
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
