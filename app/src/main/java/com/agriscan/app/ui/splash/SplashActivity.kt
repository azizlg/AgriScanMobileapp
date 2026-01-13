package com.agriscan.app.ui.splash

import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.agriscan.app.R
import com.agriscan.app.data.auth.SessionManager
import com.agriscan.app.ui.theme.AgriScanTheme
import kotlinx.coroutines.delay

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgriScanTheme {
                SplashScreen { navigateNext() }
            }
        }
    }

    private fun navigateNext() {
        val sessionManager = SessionManager(this)
        val isLoggedIn = sessionManager.isLoggedIn()
        
        val nextActivity = if (isLoggedIn) {
             "com.agriscan.app.ui.dashboard.DashboardActivity"
        } else {
             "com.agriscan.app.ui.login.LoginActivity"
        }
        
        val intent = Intent(this, Class.forName(nextActivity))
        startActivity(intent)
        finish()
    }
}

@Composable
fun SplashScreen(onAnimationFinished: () -> Unit) {
    val scale = remember { androidx.compose.animation.core.Animatable(0.5f) }
    
    LaunchedEffect(key1 = true) {
        // Animate scale
        scale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(
                durationMillis = 800,
                easing = OvershootInterpolator(1.2f)::getInterpolation
            )
        )
        delay(1200) // Wait a bit more
        onAnimationFinished()
    }

    // Modern Background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, Color(0xFFF0FDF4)) // Matching Login Theme
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash_logo),
            contentDescription = stringResource(R.string.logo_desc),
            modifier = Modifier
                .size(250.dp)
                .scale(scale.value)
        )
    }
}
