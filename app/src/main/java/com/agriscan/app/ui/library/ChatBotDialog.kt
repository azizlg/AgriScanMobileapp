package com.agriscan.app.ui.library

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.agriscan.app.R
import com.agriscan.app.data.chat.ChatMessage
import com.agriscan.app.data.chat.ChatRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Beautiful green theme colors
private val PrimaryGreen = Color(0xFF34C759)
private val DarkGreen = Color(0xFF2D8544)
private val LightGreen = Color(0xFFE8F5E9)
private val BackgroundColor = Color(0xFFF8FAF8)

/**
 * Beautiful, friendly chat dialog
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatBotDialog(
    onDismiss: () -> Unit,
    apiKey: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember {
        ChatRepository(context).apply {
            setApiKey(apiKey)
        }
    }
    
    var conversation by remember { mutableStateOf(repository.getConversation()) }
    var messageText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    
    // Auto-scroll to bottom
    LaunchedEffect(conversation.messages.size, isLoading) {
        if (conversation.messages.isNotEmpty()) {
            listState.animateScrollToItem(
                index = conversation.messages.size - 1 + if (isLoading) 1 else 0
            )
        }
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars) // Apply status bar padding to content
            ) {
                
                // Header
                BeautifulHeader(
                    onDismiss = onDismiss,
                    onClear = {
                        repository.clearConversation()
                        conversation = repository.getConversation()
                    }
                )
                
                // Messages
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    state = listState,
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Welcome message if empty
                    if (conversation.messages.isEmpty() && !isLoading) {
                        item { BeautifulWelcome() }
                    }
                    
                    // Messages
                    items(conversation.messages) { message ->
                        BeautifulMessage(message = message)
                    }
                    
                    // Loading indicator
                    if (isLoading) {
                        item { TypingIndicator() }
                    }
                }
                
                // Input area
                BeautifulInput(
                    text = messageText,
                    onTextChange = { messageText = it },
                    onSend = {
                        if (messageText.isNotBlank() && !isLoading) {
                            val userMessageStr = messageText.trim()
                            messageText = ""
                            
                            // Optimistically update UI
                            val tempUserMsg = ChatMessage(content = userMessageStr, isUser = true)
                            conversation = conversation.copy(
                                messages = conversation.messages + tempUserMsg
                            )
                            
                            isLoading = true
                            scope.launch {
                                // Repository handles saving both User + AI messages
                                val result = repository.sendMessage(userMessageStr)
                                result.onSuccess {
                                    // Refresh from source of truth
                                    conversation = repository.getConversation()
                                }.onFailure { error ->
                                    val errorMsg = ChatMessage(
                                        content = context.getString(R.string.chatbot_error_response),
                                        isUser = false
                                    )
                                    conversation = conversation.copy(
                                        messages = conversation.messages + errorMsg
                                    )
                                }
                                isLoading = false
                            }
                        }
                    },
                    isLoading = isLoading
                )
            }
        }
    }
}

@Composable
private fun BeautifulHeader(
    onDismiss: () -> Unit,
    onClear: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White), 
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.agribot_logo),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp) // Increased logo size
                )
            }
            
            Spacer(modifier = Modifier.width(14.dp))
            
            // Title & Subtitle
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🌱 AgriBot",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(PrimaryGreen, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.chatbot_status_online),
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
            
            // Clear button
            IconButton(onClick = onClear) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.clear_chat_desc),
                    tint = Color.Gray
                )
            }
            
            // Close button
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close_button),
                    tint = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun BeautifulWelcome() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Large icon
        Box(
            modifier = Modifier
                .size(100.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White), 
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.agribot_logo),
                contentDescription = null,
                modifier = Modifier.size(80.dp) // Increased logo size
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Text(
            text = stringResource(R.string.chatbot_welcome_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = stringResource(R.string.chatbot_welcome_subtitle),
            fontSize = 15.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Quick suggestions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            ChatSuggestionChip(text = stringResource(R.string.chatbot_suggestion_tomato))
            ChatSuggestionChip(text = stringResource(R.string.chatbot_suggestion_corn))
        }
    }
}

@Composable
private fun ChatSuggestionChip(text: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = LightGreen,
        modifier = Modifier.clickable { }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            fontSize = 13.sp,
            color = DarkGreen,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun BeautifulMessage(message: ChatMessage) {
    val isUser = message.isUser
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeString = timeFormat.format(Date(message.timestamp))
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            // Bot avatar
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White), 
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.agribot_logo),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp) // Increased logo size
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        
        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isUser) 20.dp else 6.dp,
                    bottomEnd = if (isUser) 6.dp else 20.dp
                ),
                color = if (isUser) PrimaryGreen else Color.White,
                shadowElevation = if (isUser) 0.dp else 2.dp
            ) {
                Text(
                    text = message.content,
                    modifier = Modifier.padding(14.dp),
                    color = if (isUser) Color.White else Color.DarkGray,
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = timeString,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
        
        if (isUser) {
            Spacer(modifier = Modifier.width(10.dp))
            // User avatar
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF5C6BC0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        // Bot avatar
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White), 
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.agribot_logo),
                contentDescription = null,
                modifier = Modifier.size(26.dp) // Increased logo size
            )
        }
        
        Spacer(modifier = Modifier.width(10.dp))
        
        Surface(
            shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(3) { index ->
                    BouncingDot(delay = index * 150)
                }
            }
        }
    }
}

@Composable
private fun BouncingDot(delay: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = delay, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    
    Box(
        modifier = Modifier
            .size(8.dp)
            .background(PrimaryGreen.copy(alpha = alpha), CircleShape)
    )
}

@Composable
private fun BeautifulInput(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    isLoading: Boolean
) {
    // Simple, high-performance input layout
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding() // Ensure it doesn't overlap nav bar when keyboard is dismissed
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Fast, standard background instead of heavy surface
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(24.dp))
                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(24.dp)), // Light border
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    color = Color.Black // Ensure high contrast
                ),
                decorationBox = { innerTextField ->
                    if (text.isEmpty()) {
                        Text(
                            stringResource(R.string.chatbot_typing_message),
                            color = Color.Gray,
                            fontSize = 16.sp
                        )
                    }
                    innerTextField()
                },
                maxLines = 4
            )
        }
        
        Spacer(modifier = Modifier.width(10.dp))
        
        // Simple send button (Icon only, no heavy gradients unless active)
        IconButton(
            onClick = onSend,
            enabled = text.isNotBlank() && !isLoading,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Send,
                contentDescription = stringResource(R.string.send_button_desc),
                tint = if (text.isNotBlank() && !isLoading) PrimaryGreen else Color.LightGray,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
