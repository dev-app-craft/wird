package com.wird.app.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islamic.core.IslamicCore
import com.islamic.core.db.DhikrEntity
import com.wird.app.data.AppContainer
import com.wird.app.data.PrefsState
import com.wird.app.data.TaskEntity
import com.wird.app.data.streakDays
import com.wird.app.data.todayKey
import com.wird.app.ui.screens.MORNING_CHAPTER
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DailySummary(val pct: Int, val streak: Int)

/** Today's wird completion percentage and current streak, from the same data the home screen uses. */
fun dailySummary(prefs: PrefsState, morningAdhkar: List<DhikrEntity>, tasks: List<TaskEntity>): DailySummary {
    val today = todayKey()
    val doneMorning = morningAdhkar.count { "$today|$MORNING_CHAPTER|${it.id}" in prefs.doneDhikr }
    val totalWird = morningAdhkar.size + tasks.size
    val doneWird = doneMorning + tasks.count { it.done }
    return DailySummary(
        pct = if (totalWird == 0) 0 else (doneWird * 100) / totalWird,
        streak = streakDays(prefs.activeDays),
    )
}

@Composable
fun rememberDailySummary(container: AppContainer, prefs: PrefsState): DailySummary {
    val tasks by container.taskDao.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val morningAdhkar by produceState<List<DhikrEntity>>(emptyList(), container) {
        value = withContext(Dispatchers.IO) {
            runCatching { IslamicCore.getAdhkarByChapter(MORNING_CHAPTER) }.getOrNull() ?: emptyList()
        }
    }
    return dailySummary(prefs, morningAdhkar, tasks)
}
