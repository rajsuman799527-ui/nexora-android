package com.nexora.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val Scheme = darkColorScheme(
    primary = NX.Primary, onPrimary = NX.TextPrimary,
    background = NX.Background, onBackground = NX.TextPrimary,
    surface = NX.Card, onSurface = NX.TextPrimary,
    surfaceVariant = NX.CardRaised, onSurfaceVariant = NX.TextMuted,
    outline = NX.Stroke, secondary = NX.Accent,
)

@Composable
fun NexoraTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Scheme, typography = NexoraTypography, content = content)
