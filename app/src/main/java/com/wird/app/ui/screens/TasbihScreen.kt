package com.wird.app.ui.screens

import android.content.Context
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.islamic.core.IslamicCore
import com.islamic.core.features.TasbeehManager
import com.wird.app.data.AppContainer
import com.wird.app.data.PrefsState
import com.wird.app.ui.AppUiState
import com.wird.app.ui.components.AssetImage
import com.wird.app.ui.components.AssetPaths
import com.wird.app.ui.components.BackButton
import com.wird.app.ui.components.CapsuleButton
import com.wird.app.ui.components.CarpetFill
import com.wird.app.ui.components.FontSizeButton
import com.wird.app.ui.components.HeaderCapsule
import com.wird.app.ui.components.ProgressRing
import com.wird.app.ui.components.RoundIconButton
import com.wird.app.ui.components.WirdCard
import com.wird.app.ui.components.WirdElevation
import com.wird.app.ui.components.WirdPatternCard
import com.wird.app.ui.components.WovenCapsule
import com.wird.app.ui.components.wirdShadow
import com.wird.app.ui.motion.SpatialEasing
import com.wird.app.ui.motion.VerticalTicker
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.Amiri
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType
import com.wird.app.ui.theme.religiousStyle
import com.wird.app.ui.util.displayDigits
import com.wird.app.ui.util.rememberFeedback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private val TasbihGoals = listOf(33, 99, 100, 1000)

@Composable
fun TasbihScreen(
    container: AppContainer,
    prefs: PrefsState,
    uiState: AppUiState,
    onGoHome: () -> Unit,
) {
    val tasbih = remember { IslamicCore.tasbeeh }
    val currentCount by tasbih.currentCount.collectAsState()
    val lifetime by tasbih.totalLifetimeCount.collectAsState()
    val feedback = rememberFeedback(prefs.haptics, prefs.sound)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val defaultDhikr = remember {
        listOf(
            "سُبْحَانَ اللَّهِ",
            "الْحَمْدُ لِلَّهِ",
            "اللَّهُ أَكْبَرُ",
            "لَا إِلَٰهَ إِلَّا اللَّهُ",
            "أَسْتَغْفِرُ اللَّهَ",
            "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
        )
    }
    val dhikrOptions = remember(prefs.customTasbih) { defaultDhikr + prefs.customTasbih }
    var selectedDhikr by rememberSaveable { mutableStateOf(0) }
    var goal by rememberSaveable(prefs.tasbihGoal) { mutableStateOf(prefs.tasbihGoal) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var confirmResetLifetime by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    val goalReached = currentCount >= goal && currentCount % goal == 0

    Column(Modifier.fillMaxSize().padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(onClick = onGoHome)
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                HeaderCapsule(AssetPaths.HeaderTasbihBeige, "المسبحة", width = 116.dp)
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
            // Dhikr picker
            item(key = "picker") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(dhikrOptions.size, key = { dhikrOptions[it] }) { index ->
                        WovenCapsule(
                            text = dhikrOptions[index],
                            selected = selectedDhikr == index,
                            onClick = {
                                feedback.click()
                                selectedDhikr = index
                            },
                        )
                    }
                    item(key = "add") {
                        WovenCapsule(text = "＋ إضافة", selected = false, onClick = { adding = true })
                    }
                }
            }

            // Selected dhikr text
            item(key = "dhikr") {
                Text(
                    text = dhikrOptions[selectedDhikr.coerceIn(0, dhikrOptions.lastIndex)],
                    style = religiousStyle(prefs.fontStep, lineHeightRatio = 1.6f),
                    color = WirdColors.Brown,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Counter ring
            item(key = "ring") {
                Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                    val progress = (currentCount % goal).toFloat() / goal
                    ProgressRing(
                        progress = progress,
                        modifier = Modifier.size(238.dp).clip(CircleShape).tactileClick(
                            CircleShape,
                            pressDepth = 0.9f,
                            onClickLabel = "تسبيحة، العدد ${currentCount + 1}",
                            onClick = {
                                if (tasbih.increment() % goal == 0) feedback.longPress() else feedback.tick()
                            },
                        ),
                        stroke = 9.dp,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(7.dp)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            AssetImage(
                                path = AssetPaths.TasbihCircle,
                                contentDescription = null,
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.Crop,
                                trim = false,
                            )
                            Box(
                                modifier = Modifier
                                    .size(184.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                WirdColors.BgTop.copy(alpha = 0.88f),
                                                WirdColors.BgTop.copy(alpha = 0.70f),
                                                WirdColors.BgTop.copy(alpha = 0.70f),
                                                WirdColors.BgTop.copy(alpha = 0f),
                                            ),
                                        ),
                                    ),
                            )
                            val halo = Shadow(WirdColors.BgTop, Offset(0f, 0f), blurRadius = 8f)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "المسبحة",
                                    style = WirdType.Caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, shadow = halo),
                                    color = WirdColors.Brown,
                                )
                                VerticalTicker(
                                    value = currentCount,
                                    style = WirdType.Counter.copy(fontSize = 58.sp, fontWeight = FontWeight.Bold, shadow = halo),
                                    color = WirdColors.Brown,
                                )
                                Text(
                                    text = "من ${displayDigits(goal)}",
                                    style = WirdType.Caption.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Bold, shadow = halo),
                                    color = WirdColors.Brown,
                                )
                            }
                        }
                    }
                }
            }

            // Goal chips + reset
            item(key = "controls") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TasbihGoalChips(goal = goal, onGoal = { feedback.click(); goal = it }, modifier = Modifier.weight(1f))
                    RoundIconButton(
                        iconName = "reset",
                        contentDescription = "تصفير العداد",
                        size = 44.dp,
                        iconSize = 20.dp,
                        onClick = {
                            feedback.longPress()
                            tasbih.resetCurrent()
                        },
                    )
                }
            }

            if (goalReached) {
                item(key = "celebrate") {
                    WirdCard(contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = "أتممت ${displayDigits(goal)} تسبيحة، تقبّل الله منك",
                            style = WirdType.TitleSmall,
                            color = WirdColors.Gold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Lifetime total
            item(key = "lifetime") {
                WirdPatternCard(
                    contentPadding = PaddingValues(10.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(WirdColors.BgTop.copy(alpha = 0.85f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "مجموع تسبيحاتك في هذا الجهاز",
                                    style = WirdType.Label.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = WirdColors.Brown,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = displayDigits(lifetime.toString()),
                                    style = WirdType.Numeral.copy(fontSize = 30.sp, fontFamily = Amiri, fontWeight = FontWeight.Bold),
                                    color = WirdColors.Brown,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            WovenCapsule(
                                text = "تصفير",
                                selected = false,
                                onClick = { confirmResetLifetime = true },
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirmResetLifetime) {
        AlertDialog(
            onDismissRequest = { confirmResetLifetime = false },
            containerColor = WirdColors.BeigeBright,
            title = {
                Text("تصفير المجموع", style = WirdType.TitleSmall, color = WirdColors.Brown)
            },
            text = {
                Text(
                    "هل تريد تصفير مجموع تسبيحاتك الإجمالي إلى 0؟",
                    style = WirdType.BodySmall,
                    color = WirdColors.BrownSoft,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmResetLifetime = false
                    feedback.longPress()
                    resetLifetimeCount(context, tasbih)
                }) {
                    Text("تصفير", color = WirdColors.Brown, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetLifetime = false }) {
                    Text("إلغاء", color = WirdColors.Muted)
                }
            },
        )
    }

    if (adding) {
        AddTasbihDialog(
            onAdd = { text ->
                adding = false
                if (text.isNotBlank()) {
                    feedback.click()
                    scope.launch { container.prefs.addCustomTasbih(text) }
                }
            },
            onDismiss = { adding = false },
        )
    }
}

private fun resetLifetimeCount(context: Context, tasbih: TasbeehManager) {
    runCatching {
        context.getSharedPreferences("islamic_core_tasbeeh", Context.MODE_PRIVATE)
            .edit()
            .putLong("total_lifetime", 0L)
            .apply()
    }
    runCatching {
        val field = tasbih.javaClass.getDeclaredField("_totalLifetimeCount")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        (field.get(tasbih) as MutableStateFlow<Long>).value = 0L
    }
}

@Composable
private fun TasbihGoalChips(goal: Int, onGoal: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        TasbihGoals.forEach { target ->
            WovenCapsule(
                text = displayDigits(target),
                selected = goal == target,
                onClick = { onGoal(target) },
            )
        }
    }
}

@Composable
private fun AddTasbihDialog(onAdd: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WirdColors.BeigeBright,
        title = { Text("تسبيح مخصص", style = WirdType.Title) },
        text = {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = WirdType.Body.copy(color = WirdColors.Brown),
                cursorBrush = SolidColor(WirdColors.Brown),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(WirdColors.Surface).padding(12.dp),
            )
        },
        confirmButton = {
            TextButton(onClick = { onAdd(text) }) { Text("إضافة", color = WirdColors.Brown, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = WirdColors.Muted) }
        },
    )
}
