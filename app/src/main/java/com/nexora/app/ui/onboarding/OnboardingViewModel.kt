package com.nexora.app.ui.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexora.app.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Step { Role, Name, Welcome, PhoneUse, Worlds, Interests, Finish }

data class OnboardingState(
    val step: Step = Step.Role,
    val name: String = "",
    val role: String = "",
    val phoneUse: Set<String> = emptySet(),
    val worlds: Set<String> = setOf("Work", "Study", "Peace"),
    val interests: Set<String> = emptySet(),
    val query: String = "",
    val customWorlds: List<String> = emptyList(),
)

class OnboardingViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = Prefs(app)
    private val db = NexoraDb.get(app)
    val state = MutableStateFlow(OnboardingState())

    private val order = Step.values()
    fun next() = state.update { it.copy(step = order[minOf(it.step.ordinal + 1, order.lastIndex)]) }
    fun back() = state.update { it.copy(step = order[maxOf(it.step.ordinal - 1, 0)]) }

    fun setRole(r: String) { state.update { it.copy(role = r) }; next() }
    fun setName(n: String) = state.update { it.copy(name = n.take(40)) }
    fun setQuery(q: String) = state.update { it.copy(query = q) }
    fun togglePhoneUse(k: String) = state.update { it.copy(phoneUse = it.phoneUse.toggle(k)) }
    fun toggleWorld(k: String) = state.update { it.copy(worlds = it.worlds.toggle(k)) }
    fun toggleInterest(k: String) = state.update { it.copy(interests = it.interests.toggle(k)) }
    fun addCustomWorld(n: String) = state.update {
        val c = n.trim()
        if (c.isEmpty()) it else it.copy(customWorlds = it.customWorlds + c, worlds = it.worlds + c, query = "")
    }

    /** Builds the Worlds from the answers and stores everything locally. */
    fun finish(onDone: () -> Unit) = viewModelScope.launch {
        val s = state.value
        val entities = s.worlds.toList().mapIndexed { i, n ->
            val tpl = WorldTemplates.all.firstOrNull { it.name.equals(n, true) }
            tpl?.copy(sortOrder = i) ?: WorldEntity(
                id = n.lowercase().replace(" ", "_"), name = n, icon = n.lowercase(),
                accent = WorldPalette[i % WorldPalette.size], packages = "", sortOrder = i
            )
        }.ifEmpty { WorldTemplates.all.take(3) }
        db.worlds().upsertAll(entities)
        prefs.save(Profile(s.name.trim(), s.role, s.phoneUse, s.worlds, s.interests, true, entities.first().id))
        onDone()
    }
}

private fun Set<String>.toggle(k: String) = if (k in this) this - k else this + k
private val WorldPalette = listOf(0xFF4251EC, 0xFF8E94F5, 0xFFA855F7, 0xFFFEB300, 0xFF2DD4BF, 0xFFF43F5E)
