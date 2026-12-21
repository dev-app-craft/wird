package com.wird.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.wirdDataStore by preferencesDataStore(name = "wird_prefs")

data class PrefsState(
    val fontStep: Int = 1,
    val hijriOffset: Int = 0,
    val notifications: Boolean = false,
    val haptics: Boolean = true,
    val sound: Boolean = false,
    val tasbihGoal: Int = 33,
    val favorites: Set<String> = emptySet(),
    val doneDhikr: Set<String> = emptySet(),
    val activeDays: Set<String> = emptySet(),
    val customTasbih: List<String> = emptyList(),
)

object PrefKeys {
    val FontStep = intPreferencesKey("font_step")
    val HijriOffset = intPreferencesKey("hijri_offset")
    val Notifications = booleanPreferencesKey("notifications")
    val Haptics = booleanPreferencesKey("haptics")
    val Sound = booleanPreferencesKey("sound")
    val TasbihGoal = intPreferencesKey("tasbih_goal")
    val Favorites = stringSetPreferencesKey("favorites")
    val DoneDhikr = stringSetPreferencesKey("done_dhikr")
    val ActiveDays = stringSetPreferencesKey("active_days")
    val CustomTasbih = stringPreferencesKey("custom_tasbih")
}

fun todayKey(now: Long = System.currentTimeMillis()): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return fmt.format(Date(now))
}

/** Consecutive days of recorded activity ending today (or yesterday). */
fun streakDays(activeDays: Set<String>, now: Long = System.currentTimeMillis()): Int {
    if (activeDays.isEmpty()) return 0
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    if (todayKey(now) !in activeDays) {
        cal.add(Calendar.DAY_OF_YEAR, -1)
        if (fmt.format(cal.time) !in activeDays) return 0
    }
    var streak = 0
    while (fmt.format(cal.time) in activeDays) {
        streak++
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
}

class WirdPrefs(private val context: Context) {

    val state: Flow<PrefsState> = context.wirdDataStore.data.map { p ->
        PrefsState(
            fontStep = (p[PrefKeys.FontStep] ?: 1).coerceIn(0, 3),
            hijriOffset = (p[PrefKeys.HijriOffset] ?: 0).coerceIn(-2, 2),
            notifications = p[PrefKeys.Notifications] ?: false,
            haptics = p[PrefKeys.Haptics] ?: true,
            sound = p[PrefKeys.Sound] ?: false,
            tasbihGoal = p[PrefKeys.TasbihGoal] ?: 33,
            favorites = p[PrefKeys.Favorites] ?: emptySet(),
            doneDhikr = p[PrefKeys.DoneDhikr] ?: emptySet(),
            activeDays = p[PrefKeys.ActiveDays] ?: emptySet(),
            customTasbih = (p[PrefKeys.CustomTasbih] ?: "").split('\n').map { it.trim() }.filter { it.isNotEmpty() },
        )
    }

    suspend fun setFontStep(value: Int) = context.wirdDataStore.edit { it[PrefKeys.FontStep] = value.coerceIn(0, 3) }
    suspend fun setHijriOffset(value: Int) = context.wirdDataStore.edit { it[PrefKeys.HijriOffset] = value.coerceIn(-2, 2) }
    suspend fun setNotifications(value: Boolean) = context.wirdDataStore.edit { it[PrefKeys.Notifications] = value }
    suspend fun setHaptics(value: Boolean) = context.wirdDataStore.edit { it[PrefKeys.Haptics] = value }
    suspend fun setSound(value: Boolean) = context.wirdDataStore.edit { it[PrefKeys.Sound] = value }
    suspend fun setTasbihGoal(value: Int) = context.wirdDataStore.edit { it[PrefKeys.TasbihGoal] = value }

    suspend fun toggleFavorite(key: String) = context.wirdDataStore.edit { p ->
        val current = p[PrefKeys.Favorites] ?: emptySet()
        p[PrefKeys.Favorites] = if (key in current) current - key else current + key
    }

    suspend fun setDhikrDone(day: String, chapter: String, id: Int, done: Boolean) = context.wirdDataStore.edit { p ->
        val current = p[PrefKeys.DoneDhikr] ?: emptySet()
        val key = "$day|$chapter|$id"
        val next = if (done) current + key else current - key
        p[PrefKeys.DoneDhikr] = next
        if (done) {
            val days = p[PrefKeys.ActiveDays] ?: emptySet()
            p[PrefKeys.ActiveDays] = days + day
        }
    }

    suspend fun resetChapter(day: String, chapter: String) = context.wirdDataStore.edit { p ->
        val current = p[PrefKeys.DoneDhikr] ?: emptySet()
        val prefix = "$day|$chapter|"
        p[PrefKeys.DoneDhikr] = current.filterNot { it.startsWith(prefix) }.toSet()
    }

    suspend fun markActiveToday() = context.wirdDataStore.edit { p ->
        val days = p[PrefKeys.ActiveDays] ?: emptySet()
        p[PrefKeys.ActiveDays] = days + todayKey()
    }

    suspend fun addCustomTasbih(text: String) = context.wirdDataStore.edit { p ->
        val clean = text.trim().replace('\n', ' ')
        if (clean.isEmpty()) return@edit
        val existing = (p[PrefKeys.CustomTasbih] ?: "").split('\n').map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
        if (clean !in existing) existing.add(clean)
        p[PrefKeys.CustomTasbih] = existing.joinToString("\n")
    }

    suspend fun removeCustomTasbih(text: String) = context.wirdDataStore.edit { p ->
        val existing = (p[PrefKeys.CustomTasbih] ?: "").split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        p[PrefKeys.CustomTasbih] = existing.filterNot { it == text }.joinToString("\n")
    }
}
