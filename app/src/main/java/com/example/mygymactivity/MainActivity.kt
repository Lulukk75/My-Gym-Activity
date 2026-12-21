package com.example.mygymactivity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = HologramCyan,
                    onPrimary = Color(0xFF00252E),
                    primaryContainer = Color(0xFF0B3A4C),
                    onPrimaryContainer = HologramCyan,
                    secondary = HologramCyan,
                    background = Color(0xFF020B14),
                    onBackground = Color(0xFFD8F8FF),
                    surface = Color(0xFF0B2A3A),
                    onSurface = Color(0xFFD8F8FF),
                    onSurfaceVariant = Color(0xFFA6D6E3),
                    outline = HologramCyan.copy(alpha = 0.6f)
                )
            ) {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot(profileViewModel: ProfileViewModel = viewModel()) {
    var showProfile by rememberSaveable { mutableStateOf(false) }
    val animationEnabled by profileViewModel.hologramAnimated.collectAsState()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val animated = animationEnabled && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    if (showProfile) {
        ProfileScreen(
            onBack = { showProfile = false },
            hologramAnimated = animated,
            animationEnabled = animationEnabled,
            onAnimationEnabledChange = profileViewModel::setHologramAnimated,
            viewModel = profileViewModel
        )
    } else {
        GymLogScreen(onOpenProfile = { showProfile = true }, hologramAnimated = animated)
    }
}
