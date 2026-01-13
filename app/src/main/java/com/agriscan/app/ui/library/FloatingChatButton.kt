package com.agriscan.app.ui.library

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Floating chat button with Messenger-style design
 */
@Composable
fun FloatingChatButton(
    onClick: () -> Unit,
    isExpanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Pulsing animation for attention
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    // Gradient colors (Messenger-style)
    val gradientColors = listOf(
        Color(0xFF00B4DB), // Cyan
        Color(0xFF0083B0)  // Blue
    )
    
    Box(
        modifier = modifier
            .padding(16.dp)
            .size(60.dp)
            .scale(if (!isExpanded) scale else 1f)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape
            )
            .background(
                brush = Brush.linearGradient(gradientColors),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Icon with rotation animation when expanding
        val rotation by animateFloatAsState(
            targetValue = if (isExpanded) 180f else 0f,
            animationSpec = tween(300),
            label = "rotation"
        )
        
        Icon(
            imageVector = if (isExpanded) Icons.Default.Close else Icons.Default.SmartToy,
            contentDescription = if (isExpanded) "Close chat" else "Open AI assistant",
            tint = Color.White,
            modifier = Modifier
                .size(30.dp)
        )
    }
}
