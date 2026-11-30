package com.nexora.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexora.app.ui.theme.NX
import kotlinx.coroutines.delay
import kotlin.random.Random

/** Deep black canvas with the faint drifting star dots seen in the reference. */
@Composable
fun StarField(modifier: Modifier = Modifier, count: Int = 70, content: @Composable BoxScope.() -> Unit) {
    val stars = remember { List(count) { Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat()) } }
    val t by rememberInfiniteTransition(label = "stars").animateFloat(
        0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse), label = "tw")
    Box(modifier.fillMaxSize().background(NX.Background)) {
        Canvas(Modifier.fillMaxSize()) {
            stars.forEach { (x, y, s) ->
                val a = 0.25f + 0.45f * ((s + t) % 1f)
                drawCircle(NX.Star.copy(alpha = a * 0.7f), radius = 0.8f + s * 1.4f, center = Offset(x * size.width, y * size.height))
            }
        }
        content()
    }
}

@Composable
fun CircleIconButton(icon: ImageVector, onClick: () -> Unit, size: Dp = 48.dp, tint: Color = NX.TextPrimary) {
    Box(
        Modifier.size(size).clip(CircleShape).background(NX.Card).border(1.dp, NX.Stroke, CircleShape)
            .clickable(onClick = onClick), contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp)) }
}

@Composable fun BackButton(onClick: () -> Unit) = CircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, onClick)

/** Segmented progress at the top of every onboarding step. */
@Composable
fun StepProgress(step: Int, total: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(total) { i ->
            val fill by animateFloatAsState(if (i < step) 1f else 0f, tween(500), label = "seg")
            Box(Modifier.width(52.dp).height(5.dp).clip(CircleShape).background(NX.CardRaised)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(fill).clip(CircleShape)
                    .background(if (i == step - 1) Brush.horizontalGradient(listOf(NX.Primary, NX.ProgressHi)) else Brush.horizontalGradient(listOf(Color.White, Color.White))))
            }
        }
    }
}

/** Main blue CTA - same gradient pill as "Start the next lesson". */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.97f else 1f, spring(stiffness = 600f), label = "p")
    Box(
        modifier.height(60.dp).scale(s).clip(CircleShape).alpha(if (enabled) 1f else 0.4f)
            .background(Brush.horizontalGradient(listOf(NX.PrimaryLo, NX.PrimaryHi)))
            .clickable(src, null, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White) }
}

/** White pill used for "Continue" - turns dark grey when disabled, like the reference. */
@Composable
fun ContinueButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val bg by animateColorAsState(if (enabled) Color.White else NX.CardRaised, tween(250), label = "bg")
    val fg by animateColorAsState(if (enabled) Color.Black else NX.TextFaint, tween(250), label = "fg")
    Box(
        modifier.height(60.dp).clip(CircleShape).background(bg).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = fg) }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.height(60.dp).clip(CircleShape).background(NX.CardRaised).clickable(onClick = onClick).padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center) { Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White) }
}

/** Big rounded option card with optional blue check (single or multi select). */
@Composable
fun OptionCard(
    title: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    caption: String? = null, showCheck: Boolean = true, height: Dp = 64.dp, trailing: @Composable (BoxScope.() -> Unit)? = null,
) {
    val border by animateColorAsState(if (selected) NX.SelectStroke else NX.Stroke.copy(alpha = .6f), tween(200), label = "b")
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier.fillMaxWidth().heightIn(min = height).clip(shape).background(NX.Card)
            .border(if (selected) 1.5.dp else 1.dp, border, shape).clickable(onClick = onClick).padding(horizontal = 22.dp, vertical = 18.dp)
    ) {
        Column(Modifier.align(Alignment.CenterStart)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            if (caption != null) { Spacer(Modifier.height(10.dp)); Text(caption.uppercase(), style = MaterialTheme.typography.labelSmall, color = NX.TextMuted) }
        }
        if (trailing != null) trailing()
        if (showCheck) CheckBox(selected, Modifier.align(Alignment.CenterEnd))
    }
}

@Composable
fun CheckBox(checked: Boolean, modifier: Modifier = Modifier) {
    val bg by animateColorAsState(if (checked) NX.Primary else NX.CardRaised, tween(180), label = "cb")
    Box(modifier.size(28.dp).clip(RoundedCornerShape(9.dp)).background(bg), contentAlignment = Alignment.Center) {
        if (checked) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

/** Selectable interest pill - dark with "+", turns white with "x" when picked. */
@Composable
fun InterestChip(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) Color.White else NX.CardRaised, tween(200), label = "chipbg")
    val fg = if (selected) Color.Black else Color.White
    Row(
        Modifier.clip(CircleShape).background(bg).clickable(onClick = onClick).padding(horizontal = 22.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = fg)
        Icon(if (selected) Icons.Rounded.Close else Icons.Rounded.Add, null, tint = fg, modifier = Modifier.size(18.dp))
    }
}

/** Types the text out one character at a time, with a blinking caret. */
@Composable
fun Typewriter(text: String, modifier: Modifier = Modifier, speedMs: Long = 38, onDone: () -> Unit = {}) {
    var shown by remember(text) { mutableIntStateOf(0) }
    LaunchedEffect(text) { shown = 0; while (shown < text.length) { delay(speedMs); shown++ }; delay(700); onDone() }
    val caret by rememberInfiniteTransition(label = "caret").animateFloat(0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "c")
    Text(text.take(shown) + if (shown < text.length || caret > .5f) "|" else " ", modifier = modifier,
        style = MaterialTheme.typography.titleLarge, color = Color(0xFFE0E0E0), textAlign = TextAlign.Center)
}
