package com.nexora.app.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nexora.app.data.WorldEntity
import com.nexora.app.ui.components.*
import com.nexora.app.ui.onboarding.worldIcon
import com.nexora.app.ui.theme.*
import java.util.Calendar

private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Good night"
}

@Composable
fun HomeScreen(vm: HomeViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val active = s.active
    val accent by animateColorAsState(Color(active?.accent ?: 0xFF4251EC), tween(500), label = "accent")

    StarField(count = 50) {
        // soft world-coloured glow behind the top of the screen - changes with every switch
        Box(Modifier.fillMaxWidth().height(340.dp).background(Brush.verticalGradient(listOf(accent.copy(alpha = .16f), Color.Transparent))))

        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(14.dp))
                TopBar(s.name)
                Spacer(Modifier.height(22.dp))
                RealitySwitch(s.worlds, active?.id) { vm.switchWorld(it) }
                Spacer(Modifier.height(18.dp))
                if (active != null) WorldCard(active, s.apps.size, accent)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TasksWidget(Modifier.weight(1f), accent)
                    FocusWidget(Modifier.weight(1f), accent)
                }
                Spacer(Modifier.height(22.dp))
                Text("Apps in this World", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(14.dp))
                AppGrid(s.apps) { vm.launch(it) }
                Spacer(Modifier.height(24.dp))
            }
            Dock(s.apps.take(4)) { vm.launch(it) }
        }
    }
}

@Composable
private fun TopBar(name: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(greeting(), style = MaterialTheme.typography.bodyMedium, color = NX.TextMuted)
            Text(name.ifBlank { "there" }, style = MaterialTheme.typography.headlineMedium.copy(fontFamily = Pixel), color = Color.White)
        }
        CircleIconButton(Icons.Rounded.Search, {}, size = 46.dp)
        Spacer(Modifier.width(10.dp))
        Box {
            Box(Modifier.size(46.dp).clip(CircleShape).background(NX.CardRaised).border(1.dp, NX.Stroke, CircleShape), contentAlignment = Alignment.Center) {
                Text(name.firstOrNull()?.uppercase() ?: "N", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Box(Modifier.size(11.dp).align(Alignment.TopStart).clip(CircleShape).background(NX.Accent))
        }
    }
}

@Composable
private fun RealitySwitch(worlds: List<WorldEntity>, activeId: String?, onSwitch: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(worlds.size) { i ->
            val w = worlds[i]
            val sel = w.id == activeId
            val bg by animateColorAsState(if (sel) Color.White else NX.CardRaised, tween(250), label = "rs")
            val fg = if (sel) Color.Black else Color.White
            Row(Modifier.clip(CircleShape).background(bg).clickable { onSwitch(w.id) }.padding(horizontal = 18.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(worldIcon(w.icon), null, tint = if (sel) Color(w.accent) else NX.TextMuted, modifier = Modifier.size(19.dp))
                Text(w.name, style = MaterialTheme.typography.titleMedium, color = fg)
            }
        }
        item { Box(Modifier.size(48.dp).clip(CircleShape).background(NX.CardRaised), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, null, tint = Color.White) } }
    }
}

@Composable
private fun WorldCard(w: WorldEntity, appCount: Int, accent: Color) {
    val shape = RoundedCornerShape(36.dp)
    Box(Modifier.fillMaxWidth().clip(shape).background(NX.Card).border(1.dp, NX.Stroke.copy(.7f), shape)) {
        Box(Modifier.size(220.dp).align(Alignment.TopEnd).background(Brush.radialGradient(listOf(accent.copy(alpha = .22f), Color.Transparent))))
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(accent.copy(alpha = .18f)), contentAlignment = Alignment.Center) {
                    Icon(worldIcon(w.icon), null, tint = accent, modifier = Modifier.size(21.dp))
                }
                Text("ACTIVE WORLD", style = MaterialTheme.typography.labelSmall, color = NX.TextMuted)
            }
            Spacer(Modifier.height(18.dp))
            Text("${w.name} World", style = MaterialTheme.typography.displayLarge, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text(if (w.lastTaskNote.isBlank()) "Everything you need for ${w.name.lowercase()}, in one place." else "Last time: ${w.lastTaskNote}",
                style = MaterialTheme.typography.bodyLarge, color = NX.TextMuted)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tag("$appCount APPS"); Tag("MEMORY ON")
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton("Continue where you left off", {}, Modifier.weight(1f))
                Box(Modifier.size(60.dp).clip(CircleShape).background(NX.CardRaised), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.ChevronRight, null, tint = Color.White)
                }
            }
        }
    }
}

@Composable private fun Tag(t: String) =
    Text(t, Modifier.clip(CircleShape).background(NX.CardRaised).padding(horizontal = 12.dp, vertical = 7.dp), style = MaterialTheme.typography.labelSmall, color = NX.TextMuted)

@Composable
private fun TasksWidget(modifier: Modifier, accent: Color) {
    val tasks = remember { mutableStateListOf("Plan the day" to true, "Reply to messages" to false, "Review notes" to false) }
    Column(modifier.clip(RoundedCornerShape(28.dp)).background(NX.Card).border(1.dp, NX.Stroke.copy(.7f), RoundedCornerShape(28.dp)).padding(18.dp)) {
        Text("TASKS", style = MaterialTheme.typography.labelSmall, color = NX.TextMuted)
        Spacer(Modifier.height(12.dp))
        tasks.forEachIndexed { i, (label, done) ->
            Row(Modifier.fillMaxWidth().clickable { tasks[i] = label to !done }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(18.dp).clip(CircleShape).background(if (done) accent else NX.CardRaised))
                Spacer(Modifier.width(10.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, color = if (done) NX.TextFaint else Color.White, maxLines = 1)
            }
        }
    }
}

@Composable
private fun FocusWidget(modifier: Modifier, accent: Color) {
    var running by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(if (running) 1f else 0.0f, tween(if (running) 25 * 60 * 1000 else 400, easing = LinearEasing), label = "focus")
    Column(modifier.clip(RoundedCornerShape(28.dp)).background(NX.Card).border(1.dp, NX.Stroke.copy(.7f), RoundedCornerShape(28.dp))
        .clickable { running = !running }.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("FOCUS", style = MaterialTheme.typography.labelSmall, color = NX.TextMuted, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(10.dp))
        Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val st = 7.dp.toPx(); val inset = st / 2
                drawArc(NX.CardRaised, 0f, 360f, false, Offset(inset, inset), Size(size.width - st, size.height - st), style = Stroke(st))
                drawArc(accent, -90f, 360f * progress, false, Offset(inset, inset), Size(size.width - st, size.height - st), style = Stroke(st, cap = StrokeCap.Round))
            }
            Text("25:00", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = Color.White)
        }
        Spacer(Modifier.height(8.dp))
        Text(if (running) "Tap to stop" else "Tap to start", style = MaterialTheme.typography.bodyMedium, color = NX.TextMuted)
    }
}

@Composable
private fun AppGrid(apps: List<AppItem>, onOpen: (String) -> Unit) {
    // Non-scrolling grid inside the page scroll: fixed height from row count.
    val rows = (apps.size + 3) / 4
    LazyVerticalGrid(GridCells.Fixed(4), Modifier.fillMaxWidth().height((rows * 96).dp), userScrollEnabled = false,
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(apps, key = { it.pkg }) { a ->
            Column(Modifier.clip(RoundedCornerShape(20.dp)).clickable { onOpen(a.pkg) }.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val bmp = remember(a.pkg) { a.icon.toBitmap(128, 128).asImageBitmap() }
                Image(bmp, a.label, Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)))
                Spacer(Modifier.height(6.dp))
                Text(a.label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), color = Color(0xFFD6D6D6), maxLines = 1)
            }
        }
    }
}

@Composable
private fun Dock(apps: List<AppItem>, onOpen: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).clip(RoundedCornerShape(36.dp)).background(NX.Surface)
        .border(1.dp, NX.Stroke.copy(.7f), RoundedCornerShape(36.dp)).padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        apps.forEach { a ->
            val bmp = remember(a.pkg) { a.icon.toBitmap(128, 128).asImageBitmap() }
            Image(bmp, a.label, Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).clickable { onOpen(a.pkg) })
        }
    }
}
