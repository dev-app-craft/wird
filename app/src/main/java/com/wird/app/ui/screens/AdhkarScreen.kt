package com.wird.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.islamic.core.IslamicCore
import com.islamic.core.db.DhikrEntity
import com.wird.app.data.AppContainer
import com.wird.app.data.Favorites
import com.wird.app.data.PrefsState
import com.wird.app.data.todayKey
import com.wird.app.ui.AppUiState
import com.wird.app.ui.components.AssetImage
import com.wird.app.ui.components.AssetPaths
import com.wird.app.ui.components.BackButton
import com.wird.app.ui.components.CarpetFill
import com.wird.app.ui.components.EmptyState
import com.wird.app.ui.components.FontSizeButton
import com.wird.app.ui.components.GlyphButton
import com.wird.app.ui.components.HeaderCapsule
import com.wird.app.ui.components.PillBadge
import com.wird.app.ui.components.RoundIconButton
import com.wird.app.ui.components.WirdCard
import com.wird.app.ui.components.WirdElevation
import com.wird.app.ui.components.WirdIcon
import com.wird.app.ui.components.WirdPatternCard
import com.wird.app.ui.components.WovenCapsule
import com.wird.app.ui.components.wirdShadow
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.motion.SpatialEasing
import com.wird.app.ui.motion.VerticalTicker
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType
import com.wird.app.ui.theme.religiousStyle
import com.wird.app.ui.util.displayDigits
import com.wird.app.ui.util.copyPlainText
import com.wird.app.ui.util.rememberFeedback
import com.wird.app.ui.util.sharePlainText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAB_ALL = "\u0000all"
private const val TAB_FAV = "\u0000fav"

private val PinnedChapters = listOf(
    "أذكار الصباح والمساء",
    "أذكار النوم",
    "الأذكار بعد السلام من الصلاة",
    "أدعية مختارة",
    "الاستغفار و التوبة",
)

@Composable
fun AdhkarScreen(
    container: AppContainer,
    prefs: PrefsState,
    uiState: AppUiState,
    onGoHome: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val feedback = rememberFeedback(prefs.haptics, prefs.sound)
    val listState = rememberLazyListState()

    var selectedTab by rememberSaveable { mutableStateOf(TAB_ALL) }
    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var resetTick by remember { mutableIntStateOf(0) }
    val remaining = remember { mutableStateMapOf<Int, Int>() }
    val today = todayKey()

    val allChapters by produceState<List<String>>(emptyList()) {
        value = withContext(Dispatchers.IO) {
            runCatching { IslamicCore.getAllAdhkarChapters() }.onFailure { android.util.Log.e("WirdAdhkar", "chapters failed", it) }.getOrNull() ?: emptyList()
        }
    }
    val tabs = remember { buildList { add(TAB_ALL); addAll(PinnedChapters); add(TAB_FAV) } }

    LaunchedEffect(uiState.requestedChapter) {
        val request = uiState.requestedChapter
        if (request != null) {
            selectedTab = request
            searchOpen = false
            query = ""
            uiState.requestedChapter = null
            listState.scrollToItem(0)
        }
    }

    val isChapter = selectedTab != TAB_ALL && selectedTab != TAB_FAV

    val items by produceState<List<DhikrEntity>>(emptyList(), selectedTab, searchOpen, query) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                when {
                    searchOpen -> if (query.isBlank()) emptyList() else IslamicCore.searchAdhkar(query)
                    selectedTab == TAB_ALL -> emptyList()
                    selectedTab == TAB_FAV -> emptyList()
                    else -> IslamicCore.getAdhkarByChapter(selectedTab)
                }
            }.getOrNull() ?: emptyList()
        }
    }
    val itemsLoaded by produceState(false, selectedTab, searchOpen, query) {
        value = false
        items
        value = true
    }

    val chapterCounts by produceState<List<Pair<String, Int>>>(emptyList(), allChapters) {
        value = withContext(Dispatchers.IO) {
            allChapters.map { name ->
                name to (runCatching { IslamicCore.getAdhkarByChapter(name).size }.getOrDefault(0))
            }
        }
    }

    val favoriteItems = remember(prefs.favorites) { Favorites.favoriteDhikr(prefs.favorites) }
    val displayed: List<DhikrEntity> = when {
        searchOpen -> items
        selectedTab == TAB_ALL -> emptyList()
        selectedTab == TAB_FAV -> favoriteItems
        else -> items
    }

    val doneInChapter = if (isChapter) items.count { "$today|${it.chapter}|${it.id}" in prefs.doneDhikr } else 0
    val progress = if (isChapter && items.isNotEmpty()) doneInChapter.toFloat() / items.size else 0f
    val shownProgress by animateFloatAsState(progress.coerceIn(0f, 1f), tween(500, easing = SpatialEasing), label = "chapterProgress")

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(Modifier.fillMaxSize().padding(top = statusTop + 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(
                onClick = {
                    when {
                        searchOpen -> {
                            searchOpen = false
                            query = ""
                        }
                        selectedTab != TAB_ALL -> {
                            selectedTab = TAB_ALL
                            scope.launch { listState.scrollToItem(0) }
                        }
                        else -> onGoHome()
                    }
                },
            )
            Spacer(Modifier.width(8.dp))
            if (searchOpen) {
                AdhkarSearchField(
                    query = query,
                    onQuery = { query = it },
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(6.dp))
                GlyphButton(Icons.Rounded.Close, "إغلاق البحث", onClick = {
                    searchOpen = false
                    query = ""
                })
            } else {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    HeaderCapsule(AssetPaths.HeaderAdhkarBeige, "الأذكار", width = 116.dp)
                }
                RoundIconButton(iconName = "search", contentDescription = "بحث في الأذكار", onClick = { searchOpen = true })
                Spacer(Modifier.width(6.dp))
                FontSizeButton(step = prefs.fontStep, onClick = {
                    feedback.light()
                    scope.launch { container.prefs.setFontStep((prefs.fontStep + 1) % 4) }
                })
            }
        }

        if (!searchOpen) {
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(tabs, key = { it }) { tab ->
                    val label = when (tab) {
                        TAB_ALL -> "كافة الأبواب (${displayDigits(allChapters.size)})"
                        TAB_FAV -> "المفضلة"
                        else -> tab
                    }
                    WovenCapsule(
                        text = label,
                        selected = selectedTab == tab,
                        onClick = {
                            feedback.light()
                            selectedTab = tab
                            scope.launch { listState.scrollToItem(0) }
                        },
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(4.dp).padding(horizontal = 18.dp)) {
            Box(Modifier.fillMaxSize().clip(CircleShape).background(WirdColors.Track.copy(alpha = 0.6f)))
            if (isChapter && shownProgress > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(shownProgress)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(WirdColors.Brown),
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 124.dp + navBottom),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                searchOpen -> {
                    if (itemsLoaded && displayed.isEmpty()) {
                        item(key = "search-empty") {
                            EmptyState(
                                iconName = "search",
                                title = if (query.isBlank()) "ابحث في حصن المسلم" else "لا نتائج مطابقة",
                                body = if (query.isBlank()) "اكتب كلمة من الذكر أو اسم الباب، مثل: الهم، الشكر، الاستغفار." else "جرّب كلمة أخرى مثل: الهم، الحزن، الاستغفار.",
                            )
                        }
                    }
                    itemsIndexed(displayed, key = { _, d -> "s-${d.id}" }) { index, dhikr ->
                        DhikrCard(
                            dhikr = dhikr,
                            fontStep = prefs.fontStep,
                            done = "$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr,
                            remaining = remaining[dhikr.id] ?: if ("$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr) 0 else dhikr.repeatCount,
                            isFavorite = Favorites.isFavorite(prefs.favorites, Favorites.DHIKR, dhikr.id),
                            onCounter = {
                                val isDone = "$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr
                                val current = remaining[dhikr.id] ?: if (isDone) 0 else dhikr.repeatCount
                                if (isDone) {
                                    feedback.light()
                                    remaining[dhikr.id] = dhikr.repeatCount
                                    scope.launch { container.prefs.setDhikrDone(today, dhikr.chapter, dhikr.id, false) }
                                } else if (current > 1) {
                                    feedback.tick()
                                    remaining[dhikr.id] = current - 1
                                } else {
                                    feedback.longPress()
                                    remaining[dhikr.id] = 0
                                    scope.launch { container.prefs.setDhikrDone(today, dhikr.chapter, dhikr.id, true) }
                                    val next = index + 1
                                    if (next < displayed.size) scope.launch { listState.animateScrollToItem(next) }
                                }
                            },
                            onFavorite = {
                                feedback.click()
                                scope.launch { container.prefs.toggleFavorite(Favorites.encodeDhikr(dhikr)) }
                            },
                        )
                    }
                }
                selectedTab == TAB_ALL -> {
                    if (chapterCounts.isEmpty()) {
                        item(key = "all-loading") { LoadingHint("جارٍ فتح أبواب حصن المسلم…") }
                    } else {
                        item(key = "all-header") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "اختر بابًا لتقرأ أذكاره وتُتمّه عدادًا بعداد",
                                    style = WirdType.BodySmall,
                                    color = WirdColors.Muted,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        items(chapterCounts, key = { it.first }) { (chapter, count) ->
                            ChapterRow(chapter = chapter, count = count, onClick = {
                                feedback.light()
                                selectedTab = chapter
                                scope.launch { listState.scrollToItem(0) }
                            })
                        }
                    }
                }
                selectedTab == TAB_FAV -> {
                    if (displayed.isEmpty()) {
                        item(key = "fav-empty") {
                            EmptyState(
                                iconName = "fav",
                                title = "لا توجد أذكار محفوظة بعد",
                                body = "اضغط على أيقونة القلب في أي ذكر ليظهر هنا سريعًا.",
                            )
                        }
                    }
                    itemsIndexed(displayed, key = { _, d -> "f-${d.id}" }) { index, dhikr ->
                        DhikrCard(
                            dhikr = dhikr,
                            fontStep = prefs.fontStep,
                            done = "$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr,
                            remaining = remaining[dhikr.id] ?: if ("$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr) 0 else dhikr.repeatCount,
                            isFavorite = true,
                            onCounter = {
                                val isDone = "$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr
                                val current = remaining[dhikr.id] ?: if (isDone) 0 else dhikr.repeatCount
                                if (isDone) {
                                    feedback.light()
                                    remaining[dhikr.id] = dhikr.repeatCount
                                    scope.launch { container.prefs.setDhikrDone(today, dhikr.chapter, dhikr.id, false) }
                                } else if (current > 1) {
                                    feedback.tick()
                                    remaining[dhikr.id] = current - 1
                                } else {
                                    feedback.longPress()
                                    remaining[dhikr.id] = 0
                                    scope.launch { container.prefs.setDhikrDone(today, dhikr.chapter, dhikr.id, true) }
                                }
                            },
                            onFavorite = {
                                feedback.click()
                                scope.launch { container.prefs.toggleFavorite(Favorites.encodeDhikr(dhikr)) }
                            },
                        )
                    }
                }
                else -> {
                    if (isChapter && items.isNotEmpty()) {
                        item(key = "chapter-bar-$resetTick") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PillBadge(
                                    text = if (doneInChapter == 0) "${displayDigits(items.size)} ذكرًا في الباب" else "أتممت ${displayDigits(doneInChapter)} من ${displayDigits(items.size)}",
                                    container = WirdColors.Surface.copy(alpha = 0.85f),
                                )
                                Spacer(Modifier.weight(1f))
                                if (doneInChapter > 0) {
                                    RoundIconButton(
                                        iconName = "reset",
                                        contentDescription = "إعادة ضبط تقدّم الباب",
                                        size = 36.dp,
                                        iconSize = 16.dp,
                                        onClick = {
                                            feedback.light()
                                            remaining.clear()
                                            scope.launch { container.prefs.resetChapter(today, selectedTab) }
                                        },
                                    )
                                }
                            }
                        }
                    } else if (itemsLoaded && items.isEmpty()) {
                        item(key = "chapter-empty") {
                            EmptyState(
                                iconName = "dua",
                                title = "لا توجد أذكار في هذا الباب",
                                body = "اختر بابًا آخر من الأعلى.",
                            )
                        }
                    }
                    itemsIndexed(displayed, key = { _, d -> "c-${d.id}" }) { index, dhikr ->
                        DhikrCard(
                            dhikr = dhikr,
                            fontStep = prefs.fontStep,
                            done = "$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr,
                            remaining = remaining[dhikr.id] ?: if ("$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr) 0 else dhikr.repeatCount,
                            isFavorite = Favorites.isFavorite(prefs.favorites, Favorites.DHIKR, dhikr.id),
                            onCounter = {
                                val isDone = "$today|${dhikr.chapter}|${dhikr.id}" in prefs.doneDhikr
                                val current = remaining[dhikr.id] ?: if (isDone) 0 else dhikr.repeatCount
                                if (isDone) {
                                    feedback.light()
                                    remaining[dhikr.id] = dhikr.repeatCount
                                    scope.launch { container.prefs.setDhikrDone(today, dhikr.chapter, dhikr.id, false) }
                                } else if (current > 1) {
                                    feedback.tick()
                                    remaining[dhikr.id] = current - 1
                                } else {
                                    feedback.longPress()
                                    remaining[dhikr.id] = 0
                                    scope.launch { container.prefs.setDhikrDone(today, dhikr.chapter, dhikr.id, true) }
                                    val next = index + 1
                                    if (next < displayed.size) scope.launch { listState.animateScrollToItem(next) }
                                }
                            },
                            onFavorite = {
                                feedback.click()
                                scope.launch { container.prefs.toggleFavorite(Favorites.encodeDhikr(dhikr)) }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingHint(text: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
        Text(text = text, style = WirdType.BodySmall, color = WirdColors.Muted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun AdhkarSearchField(query: String, onQuery: (String) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    BasicTextField(
        value = query,
        onValueChange = onQuery,
        singleLine = true,
        textStyle = WirdType.Body.copy(color = WirdColors.Brown, fontSize = 14.sp),
        cursorBrush = SolidColor(WirdColors.Brown),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = modifier.height(42.dp),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(WirdColors.Surface)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WirdIcon("search", contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("ابحث في حصن المسلم…", style = WirdType.BodySmall, color = WirdColors.Muted, maxLines = 1)
                    }
                    inner()
                }
            }
        },
    )
}

@Composable
private fun ChapterRow(chapter: String, count: Int, onClick: () -> Unit) {
    WirdCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = WirdElevation.Resting,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onClick,
        onClickLabel = chapter,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(WirdColors.BeigeBright),
                contentAlignment = Alignment.Center,
            ) {
                WirdIcon("dua", contentDescription = null, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = displayDigits(chapter),
                style = WirdType.TitleSmall.copy(fontSize = 14.sp),
                color = WirdColors.Brown,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(8.dp))
            PillBadge(text = "${displayDigits(count)} ذكرًا", container = WirdColors.SurfaceLow)
        }
    }
}

@Composable
private fun DhikrCard(
    dhikr: DhikrEntity,
    fontStep: Int,
    done: Boolean,
    remaining: Int,
    isFavorite: Boolean,
    onCounter: () -> Unit,
    onFavorite: () -> Unit,
) {
    val context = LocalContext.current
    val shareText = buildString {
        append(dhikr.textVocalized)
        if (!dhikr.virtue.isNullOrBlank()) append("\n\n").append(dhikr.virtue)
        if (dhikr.reference.isNotBlank()) append("\n").append(dhikr.reference)
        append("\n— من تطبيق وِرْد")
    }
    WirdPatternCard(
        modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = if (done) 0.72f else 1f },
        shape = RoundedCornerShape(20.dp),
        elevation = if (done) WirdElevation.Resting else WirdElevation.Raised,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Text(
            text = displayDigits(dhikr.textVocalized),
            style = religiousStyle(fontStep, lineHeightRatio = 1.9f),
            color = WirdColors.Brown,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        val virtue = dhikr.virtue
        if (!virtue.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = displayDigits(virtue),
                style = WirdType.Caption.copy(fontSize = 11.5.sp, lineHeight = 17.sp),
                color = WirdColors.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (dhikr.reference.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = displayDigits(dhikr.reference),
                style = WirdType.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                color = WirdColors.Gold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            RoundIconButton(
                iconName = "copy",
                contentDescription = "نسخ الذكر",
                size = 38.dp,
                iconSize = 17.dp,
                background = WirdColors.BeigeBright.copy(alpha = 0.86f),
                onClick = { copyPlainText(context, "ذكر", shareText) },
            )
            Spacer(Modifier.width(6.dp))
            RoundIconButton(
                iconName = "fav",
                contentDescription = if (isFavorite) "إزالة من المفضلة" else "حفظ في المفضلة",
                size = 38.dp,
                iconSize = 17.dp,
                background = if (isFavorite) WirdColors.Brown else WirdColors.BeigeBright.copy(alpha = 0.86f),
                active = isFavorite,
                onClick = onFavorite,
            )
            Spacer(Modifier.width(6.dp))
            RoundIconButton(
                iconName = "share",
                contentDescription = "مشاركة الذكر",
                size = 38.dp,
                iconSize = 17.dp,
                background = WirdColors.BeigeBright.copy(alpha = 0.86f),
                onClick = { sharePlainText(context, shareText) },
            )
            Spacer(Modifier.weight(1f))
            if (done) {
                Text("تمّ بحمد الله", style = WirdType.Caption, color = WirdColors.Gold)
                Spacer(Modifier.width(8.dp))
            }
            DhikrCounterButton(remaining = remaining, done = done, onClick = onCounter)
        }
    }
}

@Composable
private fun DhikrCounterButton(remaining: Int, done: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .graphicsLayer { alpha = 1f }
            .wirdShadow(CircleShape, WirdElevation.Raised)
            .tactileClick(CircleShape, pressDepth = 0.88f, onClickLabel = if (done) "إعادة الذكر" else "عداد الذكر، بقي $remaining", onClick = onClick)
            .clip(CircleShape)
            .background(WirdColors.Brown),
        contentAlignment = Alignment.Center,
    ) {
        CarpetFill(AssetPaths.CarpetIconDark, Modifier.matchParentSize())
        if (done) {
            WirdIcon("check", contentDescription = "تم", active = true, modifier = Modifier.size(22.dp))
        } else {
            VerticalTicker(
                value = remaining,
                style = WirdType.Numeral.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                color = WirdColors.BgTop,
            )
        }
    }
}
