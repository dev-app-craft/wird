package com.wird.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.islamic.core.IslamicCore
import com.islamic.core.db.DhikrEntity
import com.islamic.core.db.KnowledgeEntity
import com.wird.app.data.AppContainer
import com.wird.app.data.Favorites
import com.wird.app.data.PrefsState
import com.wird.app.data.TaskEntity
import com.wird.app.data.streakDays
import com.wird.app.data.todayKey
import com.wird.app.reminders.Reminders
import com.wird.app.ui.components.AssetImage
import com.wird.app.ui.components.AssetPaths
import com.wird.app.ui.components.CapsuleButton
import com.wird.app.ui.components.CheckCircle
import com.wird.app.ui.components.MetaBadge
import com.wird.app.ui.components.OrnamentDivider
import com.wird.app.ui.components.PillBadge
import com.wird.app.ui.components.ProgressRing
import com.wird.app.ui.components.RoundIconButton
import com.wird.app.ui.components.SectionTitle
import com.wird.app.ui.components.WirdCard
import com.wird.app.ui.components.WirdElevation
import com.wird.app.ui.components.WirdIcon
import com.wird.app.ui.components.WirdPatternCard
import com.wird.app.ui.components.WovenCapsule
import com.wird.app.ui.components.wirdShadow
import com.wird.app.ui.components.topHighlight
import com.wird.app.ui.motion.VerticalTicker
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.Amiri
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType
import com.wird.app.ui.theme.religiousStyle
import com.wird.app.ui.util.dailySummary
import com.wird.app.ui.util.displayDigits
import com.wird.app.ui.util.copyPlainText
import com.wird.app.ui.util.remainingLabel
import com.wird.app.ui.util.rememberFeedback
import com.wird.app.ui.util.sharePlainText
import com.wird.app.ui.util.streakLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

const val MORNING_CHAPTER = "أذكار الصباح والمساء"

private data class Feel(val label: String, val query: String)

private val Feelings = listOf(
    Feel("القلق والهم", "الهم"),
    Feel("الحزن والضيق", "الحزن"),
    Feel("الشكر والفرح", "الشكر"),
    Feel("طلب الرزق", "رزق"),
    Feel("الاستغفار", "الاستغفار"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    container: AppContainer,
    prefs: PrefsState,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdhkarChapter: (String) -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val feedback = rememberFeedback(prefs.haptics, prefs.sound)

    val tasks by container.taskDao.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val tasbihCount by IslamicCore.tasbeeh.currentCount.collectAsStateWithLifecycle()
    val hadith by produceState<KnowledgeEntity?>(null) {
        value = withContext(Dispatchers.IO) { runCatching { IslamicCore.getDailyHadith() }.getOrNull() }
    }
    val morningAdhkar by produceState<List<DhikrEntity>>(emptyList()) {
        value = withContext(Dispatchers.IO) {
            runCatching { IslamicCore.getAdhkarByChapter(MORNING_CHAPTER) }.getOrNull() ?: emptyList()
        }
    }
    val hijri = remember(prefs.hijriOffset) {
        runCatching { IslamicCore.calendar.getHijriDate(prefs.hijriOffset.toLong()) }.getOrNull()
    }
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when (hour) {
        in 4..11 -> "صباح الخير"
        in 12..15 -> "طاب نهارك"
        else -> "مساء الخير"
    }

    val today = todayKey()
    val doneMorning = morningAdhkar.count { "$today|$MORNING_CHAPTER|${it.id}" in prefs.doneDhikr }
    val summary = dailySummary(prefs, morningAdhkar, tasks)
    val pct = summary.pct
    val remainingDhikr = (morningAdhkar.size - doneMorning).coerceAtLeast(0)
    val remainingTasks = tasks.count { !it.done }
    val streak = summary.streak

    var selectedFeel by rememberSaveable { mutableStateOf<String?>(null) }
    val feelResults by produceState<List<DhikrEntity>>(emptyList(), selectedFeel) {
        val query = Feelings.firstOrNull { it.label == selectedFeel }?.query
        value = if (query == null) emptyList() else withContext(Dispatchers.IO) {
            runCatching { IslamicCore.searchAdhkar(query) }.getOrNull() ?: emptyList()
        }
    }

    fun toggleTask(task: TaskEntity) {
        feedback.click()
        scope.launch {
            val next = task.copy(done = !task.done)
            container.taskDao.update(next)
            if (next.done) container.prefs.markActiveToday()
            Reminders.schedule(context, next, prefs.notifications)
        }
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val upcoming = tasks.filter { !it.done }.take(2)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = statusTop + 10.dp, bottom = 120.dp + navBottom),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "header") {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                RoundIconButton(iconName = "menu", contentDescription = "القائمة", onClick = onOpenDrawer)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = WirdType.Title.copy(fontSize = 19.sp, lineHeight = 26.sp),
                        color = WirdColors.Brown,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        WirdIcon("calendar", contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = displayDigits(hijri?.formattedArabic ?: "التاريخ الهجري"),
                            style = WirdType.Caption.copy(fontSize = 12.sp),
                            color = WirdColors.Muted,
                            textAlign = TextAlign.Start,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    val occasion = hijri?.occasion
                    if (!occasion.isNullOrBlank()) {
                        Spacer(Modifier.height(5.dp))
                        PillBadge(text = displayDigits(occasion), container = WirdColors.Surface, content = WirdColors.Brown)
                    }
                }
                Spacer(Modifier.width(6.dp))
                RoundIconButton(iconName = "search", contentDescription = "البحث في المعرفة", onClick = onOpenSearch)
                Spacer(Modifier.width(6.dp))
                RoundIconButton(iconName = "settings", contentDescription = "الإعدادات", onClick = onOpenSettings)
            }
        }

        item(key = "hero") {
            val shape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .wirdShadow(shape, WirdElevation.Hero)
                    .clip(shape)
                    .background(WirdColors.Brown),
            ) {
                AssetImage(
                    path = AssetPaths.CarpetDark,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                    trim = false,
                )
                Box(
                    Modifier.matchParentSize().background(
                        Brush.horizontalGradient(
                            listOf(WirdColors.BrownDeep.copy(alpha = 0.55f), WirdColors.Brown.copy(alpha = 0.12f)),
                        ),
                    ),
                )
                Box(Modifier.matchParentSize().topHighlight(cornerRadius = 22.dp, alpha = 0.22f))
                Column(Modifier.matchParentSize().padding(18.dp)) {
                    Row(
                        modifier = Modifier.clip(CircleShape).background(WirdColors.Beige.copy(alpha = 0.16f)).padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WirdIcon("heart", contentDescription = null, active = true, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(streakLabel(streak), style = WirdType.Caption, color = WirdColors.Beige, maxLines = 1)
                    }
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "وِرْدك اليومي",
                                style = WirdType.DisplaySmall.copy(fontSize = 25.sp, lineHeight = 32.sp),
                                color = WirdColors.Beige,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (morningAdhkar.isEmpty() && tasks.isEmpty()) "جارٍ تحضير وِردك…" else remainingLabel(remainingDhikr, remainingTasks),
                                style = WirdType.BodySmall,
                                color = WirdColors.Beige.copy(alpha = 0.86f),
                                maxLines = 2,
                            )
                            Spacer(Modifier.height(12.dp))
                            CapsuleButton(
                                text = if (pct >= 100) "راجع وِردك" else "أكمل وِردك",
                                onClick = { onOpenAdhkarChapter(MORNING_CHAPTER) },
                                container = WirdColors.Beige,
                                content = WirdColors.Brown,
                                iconName = "check",
                                iconActive = false,
                                height = 44.dp,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        ProgressRing(
                            progress = pct / 100f,
                            modifier = Modifier.size(84.dp),
                            stroke = 6.dp,
                            trackColor = WirdColors.Beige.copy(alpha = 0.22f),
                            color = WirdColors.Beige,
                        ) {
                            VerticalTicker(
                                value = pct,
                                style = WirdType.Numeral.copy(fontSize = 21.sp),
                                color = WirdColors.Beige,
                                suffix = "٪",
                            )
                        }
                    }
                }
            }
        }

        item(key = "quick") {
            Column {
                SectionTitle("وصول سريع")
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile(
                        iconName = "sun",
                        title = "أذكار الصباح",
                        subtitle = "حصن المسلم",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenAdhkarChapter(MORNING_CHAPTER) },
                    )
                    QuickTile(
                        iconName = "tasbih",
                        title = "المسبحة",
                        subtitle = "الجلسة: ${displayDigits(tasbihCount)}",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenTasbih,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile(
                        iconName = "moon",
                        title = "أذكار الصلاة",
                        subtitle = "بعد كل فريضة",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenAdhkarChapter("الأذكار بعد السلام من الصلاة") },
                    )
                    QuickTile(
                        iconName = "dua",
                        title = "أدعية مختارة",
                        subtitle = "من جوامع الدعاء",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenAdhkarChapter("أدعية مختارة") },
                    )
                }
            }
        }

        item(key = "feel") {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("كيف تشعر الآن؟", modifier = Modifier.weight(1f))
                    WirdIcon("heart", contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Feelings.forEach { feel ->
                        WovenCapsule(
                            text = feel.label,
                            selected = selectedFeel == feel.label,
                            onClick = {
                                feedback.click()
                                selectedFeel = if (selectedFeel == feel.label) null else feel.label
                            },
                        )
                    }
                }
                if (selectedFeel != null) {
                    Spacer(Modifier.height(12.dp))
                    val first = feelResults.firstOrNull()
                    if (first == null) {
                        WirdCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(16.dp)) {
                            Text(
                                text = "لم نجد ذكرًا مطابقًا لهذا الشعور في حصن المسلم.",
                                style = WirdType.BodySmall,
                                color = WirdColors.Muted,
                            )
                        }
                    } else {
                        WirdPatternCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                            Text(
                                text = first.textVocalized,
                                style = religiousStyle(prefs.fontStep.coerceAtMost(1), lineHeightRatio = 1.8f),
                                color = WirdColors.Brown,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            OrnamentDivider(Modifier.align(Alignment.CenterHorizontally), alpha = 0.7f)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    val virtue = first.virtue
                                    if (!virtue.isNullOrBlank()) {
                                        Text(
                                            text = virtue,
                                            style = WirdType.Caption,
                                            color = WirdColors.Muted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(text = first.reference, style = WirdType.Caption, color = WirdColors.Brown, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.width(8.dp))
                                PillBadge(
                                    text = if (feelResults.size == 1) "ذكر واحد مناسب" else "${displayDigits(feelResults.size)} أذكار مناسبة",
                                    container = WirdColors.BeigeBright.copy(alpha = 0.8f),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            CapsuleButton(
                                text = "افتحها في شاشة الأذكار",
                                onClick = { onOpenAdhkarChapter(first.chapter) },
                                height = 42.dp,
                                modifier = Modifier.align(Alignment.Start),
                            )
                        }
                    }
                }
            }
        }

        val daily = hadith
        if (daily != null) {
            item(key = "daily") {
                val favRecord = Favorites.encodeKnowledge(daily, Favorites.DAILY)
                val isFav = Favorites.isFavorite(prefs.favorites, Favorites.DAILY, daily.id)
                WirdPatternCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        PillBadge(text = "درة اليوم", container = WirdColors.Brown, content = WirdColors.Beige)
                        Spacer(Modifier.height(8.dp))
                        AssetImage(
                            path = AssetPaths.BismillahFull,
                            contentDescription = "بسم الله الرحمن الرحيم",
                            modifier = Modifier.width(118.dp).height(118.dp),
                            alpha = 0.92f,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = displayDigits(daily.contentVocalized),
                            style = religiousStyle(prefs.fontStep, lineHeightRatio = 1.75f),
                            color = WirdColors.Brown,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(12.dp))
                        OrnamentDivider(alpha = 0.7f)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            if (daily.authentication.isNotBlank()) {
                                MetaBadge(iconName = "check", text = displayDigits(daily.authentication))
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                text = displayDigits(daily.referenceDetail),
                                style = WirdType.Caption.copy(fontSize = 12.sp),
                                color = WirdColors.Muted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        ) {
                            RoundIconButton(
                                iconName = "copy",
                                contentDescription = "نسخ الحديث",
                                size = 40.dp,
                                iconSize = 18.dp,
                                background = WirdColors.BeigeBright.copy(alpha = 0.86f),
                                onClick = {
                                    feedback.click()
                                    copyPlainText(context, "درة اليوم", daily.textWithSource())
                                },
                            )
                            RoundIconButton(
                                iconName = "fav",
                                contentDescription = if (isFav) "إزالة من المحفوظات" else "حفظ في المفضلة",
                                size = 40.dp,
                                iconSize = 18.dp,
                                background = if (isFav) WirdColors.Brown else WirdColors.BeigeBright.copy(alpha = 0.86f),
                                active = isFav,
                                onClick = {
                                    feedback.click()
                                    scope.launch { container.prefs.toggleFavorite(favRecord) }
                                },
                            )
                            RoundIconButton(
                                iconName = "share",
                                contentDescription = "مشاركة الحديث",
                                size = 40.dp,
                                iconSize = 18.dp,
                                background = WirdColors.BeigeBright.copy(alpha = 0.86f),
                                onClick = {
                                    feedback.click()
                                    sharePlainText(context, daily.textWithSource())
                                },
                            )
                        }
                    }
                }
            }
        }

        item(key = "tasks") {
            Column {
                SectionTitle(
                    title = "مهامك القادمة",
                    trailing = {
                        Text(
                            text = "عرض الكل",
                            style = WirdType.Caption.copy(fontWeight = FontWeight.SemiBold),
                            color = WirdColors.Brown,
                            modifier = Modifier
                                .height(36.dp)
                                .tactileClick(CircleShape, onClickLabel = "عرض كل المهام", onClick = onOpenTasks)
                                .clip(CircleShape)
                                .background(WirdColors.Surface)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    },
                )
                Spacer(Modifier.height(10.dp))
                if (upcoming.isEmpty()) {
                    WirdCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(WirdColors.SurfaceLow),
                                contentAlignment = Alignment.Center,
                            ) {
                                WirdIcon("tasks", contentDescription = null, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("لا توجد مهام قادمة", style = WirdType.TitleSmall, color = WirdColors.Brown)
                                Text("أضف مهمة وحدد وقتها لتصلك بها تذكرة", style = WirdType.Caption, color = WirdColors.Muted)
                            }
                            Spacer(Modifier.width(8.dp))
                            CapsuleButton(text = "أضف", onClick = onOpenTasks, height = 40.dp, iconName = "plus", iconActive = true)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        upcoming.forEach { task ->
                            WirdCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CheckCircle(checked = task.done, onToggle = { toggleTask(task) })
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = displayDigits(task.title),
                                            style = WirdType.TitleSmall,
                                            color = if (task.done) WirdColors.Muted else WirdColors.Brown,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            PillBadge(text = task.category, container = WirdColors.SurfaceLow)
                                            Spacer(Modifier.width(8.dp))
                                            WirdIcon("timer", contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(displayDigits(task.time), style = WirdType.Caption, color = WirdColors.Muted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    iconName: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    WirdCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(12.dp),
        onClick = onClick,
        onClickLabel = title,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(WirdColors.BeigeBright),
                contentAlignment = Alignment.Center,
            ) {
                WirdIcon(iconName, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = WirdType.Label.copy(fontSize = 13.sp), color = WirdColors.Brown, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = WirdType.Caption, color = WirdColors.Muted, maxLines = 1)
            }
        }
    }
}

private fun KnowledgeEntity.textWithSource(): String =
    listOfNotNull(contentVocalized, authentication.takeIf { it.isNotBlank() }, referenceDetail.takeIf { it.isNotBlank() })
        .joinToString("\n")
