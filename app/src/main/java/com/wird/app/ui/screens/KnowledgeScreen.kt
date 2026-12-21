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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.islamic.core.IslamicCore
import com.islamic.core.db.KnowledgeEntity
import com.wird.app.data.AppContainer
import com.wird.app.data.Favorites
import com.wird.app.data.PrefsState
import com.wird.app.ui.AppUiState
import com.wird.app.ui.components.AssetPaths
import com.wird.app.ui.components.BackButton
import com.wird.app.ui.components.EmptyState
import com.wird.app.ui.components.FontSizeButton
import com.wird.app.ui.components.GlyphButton
import com.wird.app.ui.components.HeaderCapsule
import com.wird.app.ui.components.PillBadge
import com.wird.app.ui.components.RoundIconButton
import com.wird.app.ui.components.WirdCard
import com.wird.app.ui.components.WirdPatternCard
import com.wird.app.ui.components.WovenCapsule
import com.wird.app.ui.components.wirdShadow
import com.wird.app.ui.components.WirdElevation
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType
import com.wird.app.ui.theme.religiousStyle
import com.wird.app.ui.util.copyPlainText
import com.wird.app.ui.util.displayDigits
import com.wird.app.ui.util.rememberFeedback
import com.wird.app.ui.util.sharePlainText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAB_HADITH = "hadith"
private const val TAB_BOOKS = "books"
private const val TAB_FAV = "\u0000fav"

private val TabLabels = mapOf(
    TAB_HADITH to "أحاديث مختارة",
    TAB_BOOKS to "كتب وفوائد",
    TAB_FAV to "المحفوظات",
)

private val HadithSources = listOf(1 to "صحيح البخاري", 2 to "صحيح مسلم")
private val BookSources = listOf(4 to "الداء والدواء", 5 to "الوابل الصيب")

@Composable
fun KnowledgeScreen(
    container: AppContainer,
    prefs: PrefsState,
    uiState: AppUiState,
    onGoHome: () -> Unit,
) {
    val context = LocalContext.current
    val feedback = rememberFeedback(prefs.haptics, prefs.sound)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var selectedTab by rememberSaveable { mutableStateOf(TAB_HADITH) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedChapter by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSource by rememberSaveable { mutableStateOf(1) }

    val favoriteItems = remember(prefs.favorites) { Favorites.favoriteKnowledge(prefs.favorites) }

    val chapters by produceState<List<String>>(emptyList(), selectedTab, selectedSource, selectedChapter, searchOpen, query) {
        value = if (searchOpen || selectedChapter != null || selectedTab == TAB_FAV) {
            emptyList()
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    when (selectedTab) {
                        TAB_HADITH -> IslamicCore.getHadithChapters(selectedSource)
                        TAB_BOOKS -> IslamicCore.getBookChapters(selectedSource)
                        else -> emptyList()
                    }
                }.getOrNull() ?: emptyList()
            }
        }
    }

    val items by produceState<List<KnowledgeEntity>>(emptyList(), selectedTab, selectedSource, selectedChapter, searchOpen, query) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                when {
                    searchOpen -> if (query.isBlank()) emptyList() else IslamicCore.searchKnowledge(query)
                    selectedTab == TAB_HADITH && selectedChapter != null ->
                        IslamicCore.getHadithsByChapter(selectedSource, selectedChapter!!)
                    selectedTab == TAB_BOOKS && selectedChapter != null ->
                        IslamicCore.getBookBenefitsByChapter(selectedSource, selectedChapter!!)
                    else -> emptyList()
                }
            }.getOrNull() ?: emptyList()
        }
    }

    val loading = selectedTab != TAB_FAV && selectedChapter == null && !searchOpen && chapters.isEmpty()

    LaunchedEffect(uiState.focusKnowledgeSearch) {
        if (uiState.focusKnowledgeSearch) {
            searchOpen = true
            uiState.focusKnowledgeSearch = false
        }
    }

    LaunchedEffect(uiState.openKnowledgeFavorites) {
        if (uiState.openKnowledgeFavorites) {
            selectedTab = TAB_FAV
            selectedChapter = null
            searchOpen = false
            uiState.openKnowledgeFavorites = false
        }
    }

    Column(Modifier.fillMaxSize().padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp)) {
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
                        selectedChapter != null -> selectedChapter = null
                        else -> onGoHome()
                    }
                },
            )
            Spacer(Modifier.width(8.dp))
            if (searchOpen) {
                KnowledgeSearchField(query = query, onQuery = { query = it }, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(6.dp))
                GlyphButton(Icons.Rounded.Close, "إغلاق البحث", onClick = {
                    searchOpen = false
                    query = ""
                })
            } else {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    HeaderCapsule(AssetPaths.HeaderKnowledgeBeige, "المعرفة", width = 116.dp)
                }
                RoundIconButton(iconName = "search", contentDescription = "بحث في المعرفة", onClick = { searchOpen = true })
                Spacer(Modifier.width(6.dp))
                FontSizeButton(step = prefs.fontStep, onClick = { feedback.light(); scope.launch { container.prefs.setFontStep((prefs.fontStep + 1) % 4) } })
            }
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
            item(key = "tabs") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TabLabels.entries.toList(), key = { it.key }) { (key, label) ->
                        WovenCapsule(
                            text = label,
                            selected = selectedTab == key,
                            onClick = {
                                feedback.click()
                                selectedTab = key
                                selectedChapter = null
                                selectedSource = when (key) {
                                    TAB_BOOKS -> BookSources.first().first
                                    TAB_HADITH -> HadithSources.first().first
                                    else -> selectedSource
                                }
                                scope.launch { listState.scrollToItem(0) }
                            },
                        )
                    }
                }
            }

            val sources = when (selectedTab) {
                TAB_HADITH -> HadithSources
                TAB_BOOKS -> BookSources
                else -> emptyList()
            }
            if (!searchOpen && selectedChapter == null && sources.isNotEmpty()) {
                item(key = "sources") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sources, key = { it.first }) { (id, title) ->
                            WovenCapsule(
                                text = displayDigits(title),
                                selected = selectedSource == id,
                                onClick = {
                                    feedback.click()
                                    selectedSource = id
                                    scope.launch { listState.scrollToItem(0) }
                                },
                            )
                        }
                    }
                }
            }

            if (searchOpen) {
                item(key = "search-hint") {
                    Text(
                        text = if (query.isBlank()) "اكتب كلمة للبحث في الأحاديث والفوائد…" else "نتائج البحث عن «$query»",
                        style = WirdType.BodySmall,
                        color = WirdColors.Muted,
                    )
                }
            }

            when {
                selectedTab == TAB_FAV -> {
                    if (favoriteItems.isEmpty()) {
                        item(key = "fav-empty") {
                            EmptyState(
                                iconName = "fav",
                                title = "لا فوايد محفوظة بعد",
                                body = "اضغط على أيقونة القلب في أي فائدة أو حديث ليظهر هنا.",
                            )
                        }
                    }
                    itemsIndexed(favoriteItems, key = { _, k -> "f-${k.id}" }) { _, item ->
                        KnowledgeCard(
                            item = item,
                            fontStep = prefs.fontStep,
                            isFavorite = true,
                            onFavorite = {
                                feedback.click()
                                scope.launch { container.prefs.toggleFavorite(Favorites.encodeKnowledge(item)) }
                            },
                        )
                    }
                }
                loading -> {
                    item(key = "loading") {
                        Text(
                            text = "جارٍ فتح كنوز المعرفة…",
                            style = WirdType.BodySmall,
                            color = WirdColors.Muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        )
                    }
                }
                selectedChapter == null && chapters.isNotEmpty() -> {
                    item(key = "chapters-header") {
                        Text(
                            text = "اختر بابًا لقراءة ما فيه من فوائد",
                            style = WirdType.BodySmall,
                            color = WirdColors.Muted,
                        )
                    }
                    items(chapters, key = { it }) { chapter ->
                        KnowledgeChapterRow(chapter = chapter, onClick = {
                            feedback.light()
                            selectedChapter = chapter
                            scope.launch { listState.scrollToItem(0) }
                        })
                    }
                }
                items.isEmpty() -> {
                    item(key = "empty") {
                        EmptyState(
                            iconName = "knowledge",
                            title = "لا نتائج",
                            body = "لم نجد ما يطابق بحثك، جرّب كلمة أخرى.",
                        )
                    }
                }
                else -> {
                    items(items, key = { "${it.sourceId}-${it.id}" }) { item ->
                        KnowledgeCard(
                            item = item,
                            fontStep = prefs.fontStep,
                            isFavorite = Favorites.isFavorite(prefs.favorites, Favorites.KNOWLEDGE, item.id),
                            onFavorite = {
                                feedback.click()
                                scope.launch { container.prefs.toggleFavorite(Favorites.encodeKnowledge(item)) }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeChapterRow(chapter: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wirdShadow(shape, WirdElevation.Resting)
            .tactileClick(shape, onClickLabel = "باب $chapter", onClick = onClick)
            .clip(shape)
            .background(WirdColors.Surface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = displayDigits(chapter),
                style = WirdType.TitleSmall,
                color = WirdColors.Brown,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun KnowledgeCard(
    item: KnowledgeEntity,
    fontStep: Int,
    isFavorite: Boolean,
    onFavorite: () -> Unit,
) {
    val context = LocalContext.current
    val body = displayDigits(item.contentVocalized.orEmpty())
    val explanation = displayDigits(item.explanation.orEmpty())
    val reference = displayDigits(item.referenceDetail.orEmpty())
    val authentication = displayDigits(item.authentication.orEmpty())
    val shareText = buildString {
        append(body)
        if (explanation.isNotBlank()) append("\n\nالشرح: ").append(explanation)
        if (reference.isNotBlank()) append("\n").append(reference)
    }
    WirdCard(contentPadding = PaddingValues(16.dp)) {
        if (authentication.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PillBadge(text = authentication)
            }
            Spacer(Modifier.height(8.dp))
        }
        Text(
            text = displayDigits(item.title?.takeIf { it.isNotBlank() } ?: body),
            style = WirdType.TitleSmall,
            color = WirdColors.Brown,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = religiousStyle(fontStep, lineHeightRatio = 1.9f),
            color = WirdColors.Brown,
        )
        if (explanation.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = explanation,
                style = WirdType.BodySmall.copy(fontSize = 13.sp, lineHeight = 20.sp),
                color = WirdColors.Muted,
            )
        }
        if (reference.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = reference,
                style = WirdType.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                color = WirdColors.Gold,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                iconName = "copy",
                contentDescription = "نسخ",
                size = 38.dp,
                iconSize = 17.dp,
                background = WirdColors.BeigeBright.copy(alpha = 0.86f),
                onClick = { copyPlainText(context, "فائدة", shareText) },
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
                contentDescription = "مشاركة",
                size = 38.dp,
                iconSize = 17.dp,
                background = WirdColors.BeigeBright.copy(alpha = 0.86f),
                onClick = { sharePlainText(context, shareText) },
            )
        }
    }
}

@Composable
private fun KnowledgeSearchField(query: String, onQuery: (String) -> Unit, modifier: Modifier = Modifier) {
    BasicTextField(
        value = query,
        onValueChange = onQuery,
        textStyle = WirdType.Body.copy(color = WirdColors.Brown),
        cursorBrush = SolidColor(WirdColors.Brown),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        decorationBox = { inner ->
            Box(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(WirdColors.Surface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                if (query.isEmpty()) {
                    Text("ابحث في المعرفة…", style = WirdType.Body, color = WirdColors.Muted.copy(alpha = 0.7f))
                }
                inner()
            }
        },
        modifier = modifier,
    )
}
