package com.agriscan.app.ui.library

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import com.agriscan.app.R
import kotlin.math.roundToInt

/**
 * Beautiful Messenger-style draggable floating chat button
 * Clean, modern design with custom app logo
 */
@Composable
fun DraggableFloatingChatButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val screenWidth = with(LocalDensity.current) { configuration.screenWidthDp.dp.toPx() }
    val screenHeight = with(LocalDensity.current) { configuration.screenHeightDp.dp.toPx() }
    
    val density = LocalDensity.current
    val buttonSize = 65.dp
    val margin = 20.dp
    
    // Convert to px
    val buttonSizePx = with(density) { buttonSize.toPx() }
    val marginPx = with(density) { margin.toPx() }
    
    // Initial position: Bottom right with margin
    var offsetX by remember { mutableStateOf(screenWidth - buttonSizePx - marginPx) }
    var offsetY by remember { mutableStateOf(screenHeight * 0.7f) }
    var isDragging by remember { mutableStateOf(false) }
    
    // Optimized spring physics for professional smoothness (Snappy, not bouncy)
    val animatedOffsetX by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(
            dampingRatio = 0.8f, // Less bounce, more professional
            stiffness = Spring.StiffnessLow // Smooth follow
        ),
        label = "offsetX"
    )
    
    val animatedOffsetY by animateFloatAsState(
        targetValue = offsetY,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = Spring.StiffnessLow
        ),
        label = "offsetY"
    )
    
    // Scale effect only on touch (Performance optimization: no continuous animation)
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 0.95f else 1f, // Subtle press effect
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "scale"
    )
    
    // Professional Green Gradient
    val gradientColors = listOf(
        Color(0xFF2E7D32), // Professional Dark Green
        Color(0xFF4CAF50)  // Standard Material Green
    )
    
    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    if (isDragging) offsetX.roundToInt() else animatedOffsetX.roundToInt(),
                    if (isDragging) offsetY.roundToInt() else animatedOffsetY.roundToInt()
                )
            }
            .size(buttonSize)
            .scale(scale)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount.x).coerceIn(0f, screenWidth - buttonSizePx)
                        offsetY = (offsetY + dragAmount.y).coerceIn(0f, screenHeight - buttonSizePx)
                    },
                    onDragEnd = {
                        isDragging = false
                        val centerX = offsetX + (buttonSizePx / 2)
                        offsetX = if (centerX < screenWidth / 2) marginPx else screenWidth - buttonSizePx - marginPx
                    }
                )
            }
            .shadow(
                elevation = 6.dp, // Reduced elevation for performance
                shape = CircleShape,
                spotColor = Color.Black.copy(alpha = 0.2f)
            )
            .clip(CircleShape)
            // Background removed to show only ID
            .background(Color.White) // Optional: White background if transparency needs support, or remove if icon is full
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                if (!isDragging) onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.agribot_logo),
            contentDescription = stringResource(R.string.agribot_desc),
            modifier = Modifier.fillMaxSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Fit
        )
    }
}
