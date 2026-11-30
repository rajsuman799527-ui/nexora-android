package com.nexora.app.ui.home

import android.app.Application
import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexora.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppItem(val label: String, val pkg: String, val icon: Drawable)

data class HomeState(
    val name: String = "",
    val worlds: List<WorldEntity> = emptyList(),
    val active: WorldEntity? = null,
    val apps: List<AppItem> = emptyList(),
    val allAppsCount: Int = 0,
)

class HomeViewModel(private val app: Application) : AndroidViewModel(app) {
    private val prefs = Prefs(app)
    private val dao = NexoraDb.get(app).worlds()
    private val installed = MutableStateFlow<List<AppItem>>(emptyList())

    val state: StateFlow<HomeState> = combine(prefs.profile, dao.observeAll(), installed) { p, worlds, apps ->
        val active = worlds.firstOrNull { it.id == p.activeWorldId } ?: worlds.firstOrNull()
        val wanted = active?.packages?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty()
        // A World shows its own apps; a brand new custom World shows everything until the user curates it.
        val shown = if (wanted.isEmpty()) apps.take(12) else apps.filter { it.pkg in wanted }.ifEmpty { apps.take(12) }
        HomeState(p.name, worlds, active, shown, apps.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())

    init { refreshApps() }

    fun refreshApps() = viewModelScope.launch {
        val list = withContext(Dispatchers.IO) {
            val pm = app.packageManager
            val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(i, 0)
                .filter { it.activityInfo.packageName != app.packageName }
                .map { AppItem(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm)) }
                .sortedBy { it.label.lowercase() }
        }
        installed.value = list
    }

    /** Reality Switch: swaps the entire workspace, not just the wallpaper. */
    fun switchWorld(id: String) = viewModelScope.launch { prefs.setActive(id) }

    fun launch(pkg: String) {
        app.packageManager.getLaunchIntentForPackage(pkg)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); app.startActivity(it)
        }
    }

    /** World Memory: remember what the user was doing in this World. */
    fun saveMemory(note: String) = viewModelScope.launch {
        state.value.active?.let { dao.upsert(it.copy(lastTaskNote = note, updatedAt = System.currentTimeMillis())) }
    }
}
