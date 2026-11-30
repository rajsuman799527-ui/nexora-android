package com.nexora.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nexora.app.ui.components.*
import com.nexora.app.ui.theme.*

@Composable
fun OnboardingFlow(onFinished: () -> Unit, vm: OnboardingViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    BackHandler(enabled = s.step != Step.Role && s.step != Step.Finish) { vm.back() }

    StarField {
        AnimatedContent(
            targetState = s.step, label = "onboarding",
            transitionSpec = {
                val fwd = targetState.ordinal > initialState.ordinal
                (fadeIn(tween(350)) + slideInHorizontally { if (fwd) it / 8 else -it / 8 }) togetherWith
                    (fadeOut(tween(200)) + slideOutHorizontally { if (fwd) -it / 8 else it / 8 })
            }
        ) { step ->
            when (step) {
                Step.Role -> RoleStep(s, vm)
                Step.Name -> NameStep(s, vm)
                Step.Welcome -> WelcomeStep(s, vm)
                Step.PhoneUse -> PhoneUseStep(s, vm)
                Step.Worlds -> WorldsStep(s, vm)
                Step.Interests -> InterestsStep(s, vm)
                Step.Finish -> FinishStep(s, vm, onFinished)
            }
        }
    }
}

@Composable
private fun StepScaffold(
    step: Int, title: String, subtitle: String? = null, total: Int = 4, onBack: (() -> Unit)?,
    bottom: @Composable RowScope.() -> Unit, content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 24.dp)) {
        Box(Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) {
            if (onBack != null) Box(Modifier.align(Alignment.CenterStart)) { BackButton(onBack) }
            if (step > 0) StepProgress(step, total)
        }
        Spacer(Modifier.height(40.dp))
        Text(title, Modifier.fillMaxWidth(), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, color = Color.White)
        if (subtitle != null) {
            Spacer(Modifier.height(10.dp))
            Text(subtitle, Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyLarge, color = NX.TextMuted, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(28.dp))
        Column(Modifier.weight(1f).fillMaxWidth(), content = content)
        Row(Modifier.fillMaxWidth().padding(bottom = 16.dp, top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), content = bottom)
    }
}

// ---------- 1. Role ----------
private data class RoleOpt(val key: String, val caption: String?, val icon: ImageVector)

@Composable
private fun RoleStep(s: OnboardingState, vm: OnboardingViewModel) {
    val opts = listOf(
        RoleOpt("Student", "Study, exams and focus", Icons.Rounded.School),
        RoleOpt("Professional", "Work, meetings and projects", Icons.Rounded.WorkOutline),
        RoleOpt("Creator", "Content, design and ideas", Icons.Rounded.Brush),
        RoleOpt("Gamer", "Games, friends and streams", Icons.Rounded.SportsEsports),
        RoleOpt("Other", null, Icons.Rounded.Explore),
    )
    StepScaffold(0, title = "Which of these best describes you?", onBack = null, bottom = {}) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(opts.size) { i ->
                val o = opts[i]
                OptionCard(o.key, s.role == o.key, { vm.setRole(o.key) }, caption = o.caption, showCheck = false, height = 104.dp) {
                    Icon(o.icon, null, tint = NX.SelectStroke, modifier = Modifier.align(Alignment.CenterEnd).size(44.dp))
                }
            }
        }
    }
}

// ---------- 2. Name ----------
@Composable
private fun NameStep(s: OnboardingState, vm: OnboardingViewModel) {
    StepScaffold(1, title = "What should we call you?", subtitle = "Your Worlds will greet you by name.", onBack = vm::back,
        bottom = { ContinueButton("Continue", vm::next, Modifier.weight(1f), enabled = s.name.isNotBlank()) }) {
        BasicTextField(
            value = s.name, onValueChange = vm::setName, singleLine = true,
            textStyle = MaterialTheme.typography.headlineMedium.copy(color = Color.White, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(NX.Primary),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (s.name.isNotBlank()) vm.next() }),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(NX.Card)
                .border(1.dp, NX.Stroke, RoundedCornerShape(28.dp)).padding(vertical = 26.dp, horizontal = 20.dp),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center) {
                    if (s.name.isEmpty()) Text("Your name", style = MaterialTheme.typography.headlineMedium, color = NX.TextFaint)
                    inner()
                }
            }
        )
    }
}

// ---------- 3. Welcome ----------
@Composable
private fun WelcomeStep(s: OnboardingState, vm: OnboardingViewModel) {
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(24.dp)) {
        BackButton(vm::back)
        Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(s.name.trim() + ",", style = MaterialTheme.typography.displayLarge.copy(fontFamily = Pixel), color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            Text("Nice to meet you. Let\u2019s build\nyour Worlds together.", style = MaterialTheme.typography.titleLarge, color = Color(0xFFE0E0E0), textAlign = TextAlign.Center)
        }
        PrimaryButton("Let\u2019s build it", vm::next, Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- 4. Phone use ----------
@Composable
private fun PhoneUseStep(s: OnboardingState, vm: OnboardingViewModel) {
    val opts = listOf("Studying and exams", "Work and email", "Gaming", "Making content", "Reading and relaxing", "Social media", "Nothing specific yet")
    StepScaffold(1, title = "What do you use your phone for most?", subtitle = "Pick all that apply", onBack = vm::back,
        bottom = { ContinueButton("Continue", vm::next, Modifier.weight(1f), enabled = s.phoneUse.isNotEmpty()) }) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(opts.size) { OptionCard(opts[it], opts[it] in s.phoneUse, { vm.togglePhoneUse(opts[it]) }, height = 64.dp) }
        }
    }
}

// ---------- 5. Worlds ----------
internal fun worldIcon(n: String): ImageVector = when (n.lowercase()) {
    "work" -> Icons.Rounded.WorkOutline
    "study" -> Icons.Rounded.School
    "gaming" -> Icons.Rounded.SportsEsports
    "creator" -> Icons.Rounded.Brush
    "peace" -> Icons.Rounded.Spa
    "fitness" -> Icons.Rounded.FitnessCenter
    "travel" -> Icons.Rounded.Flight
    "finance" -> Icons.Rounded.AccountBalanceWallet
    "reading" -> Icons.Rounded.MenuBook
    "social" -> Icons.Rounded.Groups
    else -> Icons.Rounded.AutoAwesome
}

@Composable
private fun WorldsStep(s: OnboardingState, vm: OnboardingViewModel) {
    val base = listOf("Work", "Study", "Gaming", "Creator", "Peace", "Fitness", "Travel", "Finance", "Reading", "Social")
    val all = base + s.customWorlds
    val shown = all.filter { it.contains(s.query.trim(), true) }
    val label = if (s.worlds.isEmpty()) "Continue" else "Continue \u00b7 ${s.worlds.size} selected"
    StepScaffold(2, title = "Which Worlds do you want?", subtitle = "You can change these any time", onBack = vm::back,
        bottom = { ContinueButton(label, vm::next, Modifier.weight(1f), enabled = s.worlds.isNotEmpty()) }) {
        Row(Modifier.fillMaxWidth().clip(CircleShape).background(NX.CardRaised).padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = NX.TextMuted)
            Spacer(Modifier.width(14.dp))
            BasicTextField(s.query, vm::setQuery, singleLine = true, cursorBrush = SolidColor(NX.Primary),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White), modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (s.query.isEmpty()) Text("Search Worlds", style = MaterialTheme.typography.bodyLarge, color = NX.TextMuted)
                    inner()
                })
        }
        Spacer(Modifier.height(14.dp))
        val canAdd = s.query.isNotBlank() && all.none { it.equals(s.query.trim(), true) }
        Row(Modifier.align(Alignment.CenterHorizontally).clip(CircleShape).background(NX.CardRaised)
            .clickable(enabled = canAdd) { vm.addCustomWorld(s.query) }.padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Add, null, tint = if (canAdd) Color.White else NX.TextMuted)
            Spacer(Modifier.width(8.dp))
            Text("Add your World", style = MaterialTheme.typography.titleMedium, color = if (canAdd) Color.White else NX.TextMuted)
        }
        Spacer(Modifier.height(22.dp))
        LazyVerticalGrid(GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(shown.size) { i -> WorldTile(shown[i], shown[i] in s.worlds) { vm.toggleWorld(shown[i]) } }
        }
    }
}

@Composable
private fun WorldTile(name: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier.fillMaxWidth().height(96.dp).clip(shape).background(NX.Card)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) NX.SelectStroke else NX.Stroke.copy(.6f), shape)
            .clickable(onClick = onClick).padding(16.dp)
    ) {
        Icon(worldIcon(name), null, tint = if (selected) NX.SelectStroke else NX.TextMuted, modifier = Modifier.align(Alignment.TopStart).size(24.dp))
        Text(name, style = MaterialTheme.typography.titleMedium, color = Color.White, modifier = Modifier.align(Alignment.BottomStart))
        CheckBox(selected, Modifier.align(Alignment.BottomEnd))
    }
}

// ---------- 6. Interests ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterestsStep(s: OnboardingState, vm: OnboardingViewModel) {
    val opts = listOf(
        "Gaming" to Icons.Rounded.SportsEsports, "Music" to Icons.Rounded.MusicNote, "Sports" to Icons.Rounded.SportsBasketball,
        "Films & TV" to Icons.Rounded.Movie, "Technology" to Icons.Rounded.Memory, "Reading" to Icons.Rounded.MenuBook,
        "Art & design" to Icons.Rounded.Palette, "Photography" to Icons.Rounded.PhotoCamera,
    )
    StepScaffold(3, title = "What are your interests?", subtitle = "We\u2019ll use this to suggest widgets and apps you\u2019ll actually use.", onBack = vm::back,
        bottom = {
            GhostButton("Skip", vm::next)
            ContinueButton("Continue", vm::next, Modifier.weight(1f), enabled = s.interests.isNotEmpty())
        }) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            opts.forEach { (n, ic) -> InterestChip(n, ic, n in s.interests) { vm.toggleInterest(n) } }
        }
    }
}

// ---------- 7. Finish ----------
@Composable
private fun FinishStep(s: OnboardingState, vm: OnboardingViewModel, onFinished: () -> Unit) {
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(s.name.trim() + ",", style = MaterialTheme.typography.displayLarge.copy(fontFamily = Pixel), color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        Typewriter("That\u2019s everything. Time to\nbuild your Worlds.", onDone = { vm.finish(onFinished) })
    }
}
