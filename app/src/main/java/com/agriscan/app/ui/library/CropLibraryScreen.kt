package com.agriscan.app.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agriscan.app.data.crops.CropCategory
import com.agriscan.app.data.crops.CropLibraryRepository
import androidx.compose.ui.res.stringResource
import com.agriscan.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropLibraryScreen(
    onCropClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { CropLibraryRepository(context) }
    
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CropCategory?>(null) }
    var showChatBot by remember { mutableStateOf(false) }
    
    // Handle hardware back button
    BackHandler(onBack = onBackClick)
    
    // Groq API key
    val groqApiKey = "YOUR_GROQ_API_KEY_HERE" // TODO: Move to secure configuration
    
    // Get filtered crops
    val crops = remember(searchQuery, selectedCategory) {
        val allCrops = repository.getAllCrops()
        when {
            searchQuery.isNotEmpty() -> repository.searchCrops(searchQuery)
            selectedCategory != null -> repository.filterByCategory(selectedCategory!!)
            else -> allCrops
        }
    }
    
    // Chat dialog
    if (showChatBot) {
        ChatBotDialog(
            onDismiss = { showChatBot = false },
            apiKey = groqApiKey
        )
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                stringResource(R.string.library_title),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                stringResource(R.string.crops_available_format, crops.size),
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBack, stringResource(R.string.back_button_desc))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF8FAFC))
            ) {
                // Search bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF1F5F9)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.weight(1f),
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                color = Color.Black
                            ),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        stringResource(R.string.search_crops_hint),
                                        color = Color(0xFF94A3B8),
                                        fontSize = 16.sp
                                    )
                                }
                                innerTextField()
                            }
                        )
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = stringResource(R.string.clear_button),
                                    tint = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
                
                // Category filters
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(stringResource(R.string.filter_all)) }
                        )
                    }
                    items(CropCategory.values()) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                            label = { Text(stringResource(category.displayNameRes)) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Crops Grid
                if (crops.isEmpty()) {
                    // Empty state
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color(0xFFCBD5E1)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                stringResource(R.string.no_crops_found),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                stringResource(R.string.try_different_search),
                                fontSize = 14.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 80.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(crops) { crop ->
                            CropGridCard(
                                crop = crop,
                                onClick = { onCropClick(crop.cropId) }
                            )
                        }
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
private fun CropGridCard(
    crop: com.agriscan.app.data.crops.CropKnowledge,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Emoji
            Text(
                text = crop.emoji,
                fontSize = 48.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Name
            Text(
                text = com.agriscan.app.utils.TranslationHelper.translateSpeciesName(LocalContext.current, crop.commonName),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            // Scientific name
            Text(
                text = crop.scientificName,
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Category badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFE0F2FE),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = LocalContext.current.getString(CropCategory.valueOf(crop.category).displayNameRes),
                    fontSize = 10.sp,
                    color = Color(0xFF0369A1),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
