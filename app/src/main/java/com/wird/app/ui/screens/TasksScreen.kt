package com.wird.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wird.app.data.AppContainer
import com.wird.app.data.PrefsState
import com.wird.app.data.TaskCategories
import com.wird.app.data.TaskEntity
import com.wird.app.data.todayKey
import com.wird.app.ui.AppUiState
import com.wird.app.ui.components.AssetPaths
import com.wird.app.ui.components.BackButton
import com.wird.app.ui.components.CapsuleButton
import com.wird.app.ui.components.EmptyState
import com.wird.app.ui.components.FontSizeButton
import com.wird.app.ui.components.HeaderCapsule
import com.wird.app.ui.components.RoundIconButton
import com.wird.app.ui.components.WirdCard
import com.wird.app.ui.components.WirdIcon
import com.wird.app.ui.components.WovenCapsule
import com.wird.app.ui.components.wirdShadow
import com.wird.app.reminders.Reminders
import com.wird.app.ui.motion.SpatialEasing
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType
import com.wird.app.ui.util.displayDigits
import com.wird.app.ui.util.rememberFeedback
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

private val TAB_DONE = "\u0000done"
private val TAB_ALL = "\u0000all"

@Composable
fun TasksScreen(
    container: AppContainer,
    prefs: PrefsState,
    uiState: AppUiState,
    onGoHome: () -> Unit,
) {
    val context = LocalContext.current
    val feedback = rememberFeedback(prefs.haptics, prefs.sound)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var selectedTab by rememberSaveable { mutableStateOf(TaskCategories.All.first()) }
    var adding by rememberSaveable { mutableStateOf(false) }

    val allTasks by container.taskDao.observeAll().collectAsState(initial = emptyList())
    val today = todayKey()

    val tabs = remember { buildList { add(TAB_ALL); addAll(TaskCategories.All); add(TAB_DONE) } }
    val displayed = when (selectedTab) {
        TAB_ALL -> allTasks
        TAB_DONE -> allTasks.filter { it.done }
        else -> allTasks.filter { it.category == selectedTab }
    }
    val pending = allTasks.filter { !it.done }
    val doneToday = allTasks.count { it.done }
    val progress = if (allTasks.isEmpty()) 0f else doneToday.toFloat() / allTasks.size

    Column(Modifier.fillMaxSize().padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(onClick = onGoHome)
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                HeaderCapsule(AssetPaths.HeaderTasksBeige, "المهام", width = 116.dp)
            }
            FontSizeButton(step = prefs.fontStep, onClick = { feedback.light(); scope.launch { container.prefs.setFontStep((prefs.fontStep + 1) % 4) } })
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 14.dp, end = 14.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "progress") {
                WirdCard(contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "أنجزت $doneToday من ${allTasks.size} مهمة اليوم",
                                style = WirdType.TitleSmall,
                                color = WirdColors.Brown,
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(WirdColors.Track)) {
                                Box(
                                    Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(WirdColors.Gold),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            Modifier.size(44.dp).wirdShadow(CircleShape, com.wird.app.ui.components.WirdElevation.Raised)
                                .tactileClick(CircleShape, onClickLabel = "مهمة جديدة", onClick = { adding = true })
                                .clip(CircleShape).background(WirdColors.Brown),
                            contentAlignment = Alignment.Center,
                        ) {
                            WirdIcon("plus", contentDescription = "مهمة جديدة", active = true, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            item(key = "tabs") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tabs, key = { it }) { tab ->
                        WovenCapsule(
                            text = when (tab) {
                                TAB_ALL -> "الكل"
                                TAB_DONE -> "المكتملة"
                                else -> tab
                            },
                            selected = selectedTab == tab,
                            onClick = {
                                feedback.click()
                                selectedTab = tab
                                scope.launch { listState.scrollToItem(0) }
                            },
                        )
                    }
                }
            }

            if (displayed.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        iconName = "tasks",
                        title = if (selectedTab == TAB_DONE) "لم تُتمّ أي مهمة بعد" else "لا مهام هنا",
                        body = "أضف مهامك اليومية: أورادًا، عبادات، أعمالًا أو أشياء شخصية، واضبط وقتها ومنبّهها.",
                    )
                }
            }

            items(displayed, key = { it.id }) { task ->
                TaskRow(
                    task = task,
                    notificationsEnabled = prefs.notifications,
                    onToggle = { done ->
                        feedback.tick()
                        scope.launch {
                            container.taskDao.update(task.copy(done = done))
                            if (done) container.prefs.markActiveToday()
                        }
                    },
                    onDelete = {
                        feedback.longPress()
                        scope.launch { container.taskDao.delete(task) }
                    },
                )
            }
        }
    }

    if (adding) {
        AddTaskDialog(
            onAdd = { title, category, time, reminder ->
                adding = false
                if (title.isNotBlank()) {
                    feedback.click()
                    scope.launch {
                        val entity = TaskEntity(title = title.trim(), category = category, time = time, reminder = reminder)
                        val id = container.taskDao.insert(entity)
                        if (reminder) Reminders.schedule(context, entity.copy(id = id), prefs.notifications)
                    }
                }
            },
            onDismiss = { adding = false },
        )
    }
}

@Composable
private fun TaskRow(
    task: TaskEntity,
    notificationsEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    WirdCard(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        color = if (task.done) WirdColors.SurfaceLow else WirdColors.Surface,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val checkShape = CircleShape
            Box(
                Modifier.size(30.dp).wirdShadow(checkShape, com.wird.app.ui.components.WirdElevation.Flat)
                    .tactileClick(checkShape, onClickLabel = if (task.done) "إرجاع المهمة" else "إتمام المهمة", onClick = { onToggle(!task.done) })
                    .clip(checkShape)
                    .background(if (task.done) WirdColors.Gold else WirdColors.Track),
                contentAlignment = Alignment.Center,
            ) {
                if (task.done) WirdIcon("check", contentDescription = "تمت", active = true, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = displayDigits(task.title),
                    style = WirdType.TitleSmall.copy(fontSize = 14.5.sp),
                    color = if (task.done) WirdColors.Muted else WirdColors.Brown,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = task.category, style = WirdType.Caption, color = WirdColors.Muted)
                    Spacer(Modifier.width(8.dp))
                    Text(text = displayDigits(task.time), style = WirdType.Caption, color = WirdColors.Gold, fontWeight = FontWeight.SemiBold)
                }
            }
            RoundIconButton(
                iconName = "reset",
                contentDescription = "حذف المهمة",
                size = 34.dp,
                iconSize = 15.dp,
                background = WirdColors.BeigeBright.copy(alpha = 0.86f),
                onClick = onDelete,
            )
        }
    }
}

@Composable
private fun AddTaskDialog(
    onAdd: (title: String, category: String, time: String, reminder: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TaskCategories.All.first()) }
    var time by remember { mutableStateOf("08:00") }
    var reminder by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WirdColors.BeigeBright,
        title = { Text("مهمة جديدة", style = WirdType.Title) },
        text = {
            Column {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = WirdType.Body.copy(color = WirdColors.Brown),
                    cursorBrush = SolidColor(WirdColors.Brown),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(WirdColors.Surface).padding(12.dp),
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskCategories.All.forEach { cat ->
                        WovenCapsule(text = cat, selected = category == cat, onClick = { category = cat })
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("الوقت", style = WirdType.Label, color = WirdColors.Brown)
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = time,
                        onValueChange = { time = it.take(5) },
                        textStyle = WirdType.Numeral.copy(fontSize = 15.sp, color = WirdColors.Brown),
                        cursorBrush = SolidColor(WirdColors.Brown),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(88.dp).clip(RoundedCornerShape(10.dp)).background(WirdColors.Surface).padding(8.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().tactileClick(
                    RoundedCornerShape(10.dp), onClickLabel = if (reminder) "إيقاف المنبّه" else "تفعيل المنبّه",
                    onClick = { reminder = !reminder },
                )) {
                    WirdIcon("bell", contentDescription = null, active = reminder, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("منبّه في الوقت المحدد", style = WirdType.Body, color = WirdColors.Brown, modifier = Modifier.weight(1f))
                    if (reminder) WirdIcon("check", contentDescription = "مفعّل", active = true, modifier = Modifier.size(18.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(title, category, time, reminder) }) {
                Text("إضافة", color = WirdColors.Brown, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء", color = WirdColors.Muted) } },
    )
}
