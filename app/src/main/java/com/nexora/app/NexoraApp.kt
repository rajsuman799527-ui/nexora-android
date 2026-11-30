package com.nexora.app

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.nexora.app.data.Prefs
import com.nexora.app.ui.home.HomeScreen
import com.nexora.app.ui.onboarding.OnboardingFlow
import com.nexora.app.ui.theme.NX
import com.nexora.app.ui.theme.NexoraTheme

private enum class Gate { Loading, Onboarding, Home }

@Composable
fun NexoraApp() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val profile by prefs.profile.collectAsState(initial = null)
    var forceHome by remember { mutableStateOf(false) }

    val gate = when {
        profile == null -> Gate.Loading
        profile!!.onboarded || forceHome -> Gate.Home
        else -> Gate.Onboarding
    }

    NexoraTheme {
        Box(Modifier.fillMaxSize().background(NX.Background)) {
            Crossfade(gate, animationSpec = tween(500), label = "gate") {
                when (it) {
                    Gate.Loading -> Box(Modifier.fillMaxSize())
                    Gate.Onboarding -> OnboardingFlow(onFinished = { forceHome = true })
                    Gate.Home -> HomeScreen()
                }
            }
        }
    }
}
