package com.agriscan.app.ui.tools

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfitabilityCalculatorScreen(onBackClick: () -> Unit) {
    // Cost inputs
    var fieldAreaHa by remember { mutableStateOf("") }
    var fertilizerCost by remember { mutableStateOf("") }
    var seedsCost by remember { mutableStateOf("") }
    var laborCost by remember { mutableStateOf("") }
    var irrigationCost by remember { mutableStateOf("") }
    var pesticidesCost by remember { mutableStateOf("") }
    var otherCosts by remember { mutableStateOf("") }
    
    // Revenue inputs
    var harvestYield by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    
    // Calculated values
    val totalCosts = listOf(
        fertilizerCost, seedsCost, laborCost, irrigationCost, pesticidesCost, otherCosts
    ).sumOf { it.toDoubleOrNull() ?: 0.0 }
    
    val totalRevenue = (harvestYield.toDoubleOrNull() ?: 0.0) * (sellingPrice.toDoubleOrNull() ?: 0.0)
    val netProfit = totalRevenue - totalCosts
    val areaHa = fieldAreaHa.toDoubleOrNull() ?: 1.0
    val profitPerHa = if (areaHa > 0) netProfit / areaHa else 0.0
    val roi = if (totalCosts > 0) (netProfit / totalCosts) * 100 else 0.0
    val breakEvenYield = if (sellingPrice.toDoubleOrNull() ?: 0.0 > 0) totalCosts / (sellingPrice.toDoubleOrNull() ?: 1.0) else 0.0
    
    BackHandler { onBackClick() }
    
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { 
                    Column {
                        Text(stringResource(R.string.profitability_calc_title), fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.profitability_calc_subtitle), fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back_button_desc)) }
                },
                colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Field Area
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.field_info_title), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fieldAreaHa,
                        onValueChange = { fieldAreaHa = it },
                        label = { Text(stringResource(R.string.label_field_area_ha)) },
                        leadingIcon = { Icon(Icons.Default.SquareFoot, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            // Costs Section
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AttachMoney, null, tint = Color(0xFFEF4444))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.production_costs_title), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    
                    OutlinedTextField(
                        value = fertilizerCost,
                        onValueChange = { fertilizerCost = it },
                        label = { Text(stringResource(R.string.cost_fertilizer)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = seedsCost,
                        onValueChange = { seedsCost = it },
                        label = { Text(stringResource(R.string.cost_seeds)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = laborCost,
                        onValueChange = { laborCost = it },
                        label = { Text(stringResource(R.string.cost_labor)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = irrigationCost,
                        onValueChange = { irrigationCost = it },
                        label = { Text(stringResource(R.string.cost_irrigation)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = pesticidesCost,
                        onValueChange = { pesticidesCost = it },
                        label = { Text(stringResource(R.string.cost_pesticides)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = otherCosts,
                        onValueChange = { otherCosts = it },
                        label = { Text(stringResource(R.string.cost_other)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.total_costs_label), fontWeight = FontWeight.Bold)
                        Text(
                            "${String.format("%.2f", totalCosts)} ${stringResource(R.string.mad_currency)}",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444)
                        )
                    }
                }
            }
            
            // Revenue Section
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TrendingUp, null, tint = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.revenue_title), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    
                    OutlinedTextField(
                        value = harvestYield,
                        onValueChange = { harvestYield = it },
                        label = { Text(stringResource(R.string.label_harvest_yield)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = sellingPrice,
                        onValueChange = { sellingPrice = it },
                        label = { Text(stringResource(R.string.label_selling_price)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.total_revenue_label), fontWeight = FontWeight.Bold)
                        Text(
                            "${String.format("%.2f", totalRevenue)} ${stringResource(R.string.mad_currency)}",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2563EB)
                        )
                    }
                }
            }
            
            // Results Section
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (netProfit >= 0) Color(0xFFF0FDF4) else Color(0xFFFEF2F2)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (netProfit >= 0) Icons.Default.CheckCircle else Icons.Default.Error,
                            null,
                            tint = if (netProfit >= 0) Color(0xFF22C55E) else Color(0xFFEF4444)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.profitability_analysis_title), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    
                    HorizontalDivider()
                    
                    // Net Profit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(stringResource(R.string.net_profit_label), fontSize = 14.sp, color = Color.Gray)
                            Text(
                                "${if (netProfit >= 0) "+" else ""}${String.format("%.2f", netProfit)} ${stringResource(R.string.mad_currency)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = if (netProfit >= 0) Color(0xFF22C55E) else Color(0xFFEF4444)
                            )
                        }
                        Icon(
                            if (netProfit >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                            null,
                            modifier = Modifier.size(40.dp),
                            tint = if (netProfit >= 0) Color(0xFF22C55E) else Color(0xFFEF4444)
                        )
                    }
                    
                    HorizontalDivider()
                    
                    // Profit per Hectare
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.profit_per_ha_label))
                        Text(
                            "${String.format("%.2f", profitPerHa)} ${stringResource(R.string.mad_ha_unit)}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    // ROI
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.roi_label))
                        Text(
                            "${String.format("%.1f", roi)}%",
                            fontWeight = FontWeight.Bold,
                            color = when {
                                roi >= 30 -> Color(0xFF22C55E)
                                roi >= 0 -> Color(0xFFF59E0B)
                                else -> Color(0xFFEF4444)
                            }
                        )
                    }
                    
                    // Break-Even Yield
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.break_even_yield_label))
                        Text(
                            "${String.format("%.2f", breakEvenYield)} ${stringResource(R.string.units_label)}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    // Status Message
                    if (totalCosts > 0 || totalRevenue > 0) {
                        HorizontalDivider()
                        Text(
                            text = when {
                                roi >= 30 -> stringResource(R.string.status_excellent)
                                roi >= 15 -> stringResource(R.string.status_good)
                                roi >= 5 -> stringResource(R.string.status_moderate)
                                roi >= 0 -> stringResource(R.string.status_low)
                                else -> stringResource(R.string.status_loss)
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = when {
                                roi >= 15 -> Color(0xFF22C55E)
                                roi >= 0 -> Color(0xFFF59E0B)
                                else -> Color(0xFFEF4444)
                            }
                        )
                    }
                }
            }
        }
    }
}
