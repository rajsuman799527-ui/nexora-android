package com.nexora.app.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore("nexora_prefs")

data class Profile(
    val name: String = "",
    val role: String = "",
    val phoneUse: Set<String> = emptySet(),
    val worlds: Set<String> = emptySet(),
    val interests: Set<String> = emptySet(),
    val onboarded: Boolean = false,
    val activeWorldId: String = "",
)

class Prefs(private val ctx: Context) {
    private object K {
        val name = stringPreferencesKey("name"); val role = stringPreferencesKey("role")
        val phoneUse = stringSetPreferencesKey("phone_use"); val worlds = stringSetPreferencesKey("worlds")
        val interests = stringSetPreferencesKey("interests"); val done = booleanPreferencesKey("onboarded")
        val active = stringPreferencesKey("active_world")
    }
    val profile: Flow<Profile> = ctx.store.data.map {
        Profile(it[K.name] ?: "", it[K.role] ?: "", it[K.phoneUse] ?: emptySet(), it[K.worlds] ?: emptySet(),
            it[K.interests] ?: emptySet(), it[K.done] ?: false, it[K.active] ?: "")
    }
    suspend fun save(p: Profile) = ctx.store.edit {
        it[K.name] = p.name; it[K.role] = p.role; it[K.phoneUse] = p.phoneUse
        it[K.worlds] = p.worlds; it[K.interests] = p.interests; it[K.done] = p.onboarded
        it[K.active] = p.activeWorldId
    }
    suspend fun setActive(id: String) = ctx.store.edit { it[K.active] = id }
}

/** Pre-made Worlds so the user never starts from a blank screen. */
object WorldTemplates {
    val all = listOf(
        WorldEntity("work", "Work", "work", 0xFF4251EC, "com.google.android.gm,com.google.android.calendar,com.google.android.apps.docs,com.slack", 0),
        WorldEntity("study", "Study", "study", 0xFF8E94F5, "com.google.android.keep,com.google.android.apps.classroom,com.duolingo", 1),
        WorldEntity("gaming", "Gaming", "gaming", 0xFFA855F7, "com.discord,com.tencent.ig,com.supercell.clashofclans", 2),
        WorldEntity("creator", "Creator", "creator", 0xFFFEB300, "com.google.android.GoogleCamera,com.instagram.android,com.adobe.lrmobile", 3),
        WorldEntity("peace", "Peace", "peace", 0xFF2DD4BF, "com.spotify.music,com.google.android.apps.books,com.calm.android", 4),
    )
}
