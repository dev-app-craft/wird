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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wird.app.data.PrefsState
import com.wird.app.ui.components.BackButton
import com.wird.app.ui.components.GlyphButton
import com.wird.app.ui.components.RoundIconButton
import com.wird.app.ui.components.SectionTitle
import com.wird.app.ui.components.WirdBackground
import com.wird.app.ui.components.WirdCard
import com.wird.app.ui.components.WirdElevation
import com.wird.app.ui.components.WirdIcon
import com.wird.app.ui.components.WirdSwitch
import com.wird.app.ui.components.WovenCapsule
import com.wird.app.ui.components.topHighlight
import com.wird.app.ui.components.wirdShadow
import com.wird.app.ui.theme.Amiri
import com.wird.app.ui.theme.FontScaleLabels
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType
import com.wird.app.ui.theme.religiousStyle
import com.wird.app.ui.util.displayDigits

@Composable
fun SettingsScreen(
    prefs: PrefsState,
    onBack: () -> Unit,
    onFontStep: (Int) -> Unit,
    onHijriOffset: (Int) -> Unit,
    onNotifications: (Boolean) -> Unit,
    onHaptics: (Boolean) -> Unit,
    onSound: (Boolean) -> Unit,
) {
    WirdBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(onClick = onBack)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    SettingsHeaderCapsule()
                }
                Spacer(Modifier.width(42.dp))
            }
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 14.dp,
                        end = 14.dp,
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 28.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionTitle("حجم الخط")
                WirdCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FontScaleLabels.forEachIndexed { index, label ->
                            WovenCapsule(
                                text = label,
                                selected = prefs.fontStep == index,
                                onClick = { onFontStep(index) },
                                modifier = Modifier.weight(1f),
                                horizontalPadding = 4.dp,
                                fontSize = 11.sp,
                                showIndicator = false,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "معاينة",
                        style = WirdType.Caption,
                        color = WirdColors.Muted,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(WirdColors.BeigeBright)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                            style = religiousStyle(prefs.fontStep),
                            color = WirdColors.Brown,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                SectionTitle("التقويم الهجري")
                WirdCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "ضبط التقويم الهجري",
                                style = WirdType.TitleSmall,
                                color = WirdColors.Brown,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "تقديم أو تأخير التاريخ الهجري يوماً واحداً",
                                style = WirdType.Caption,
                                color = WirdColors.Muted,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        HijriOffsetStepper(offset = prefs.hijriOffset, onChange = onHijriOffset)
                    }
                }

                SectionTitle("التنبيهات والصوت")
                WirdCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    SettingToggleRow(
                        iconName = "bell",
                        title = "تفعيل الإشعارات",
                        subtitle = "تذكيرك بالمهام التي حددت لها وقتاً",
                        checked = prefs.notifications,
                        onCheckedChange = onNotifications,
                    )
                    SettingToggleRow(
                        iconName = "timer",
                        title = "الاهتزاز والصوت الهادئ",
                        subtitle = "استجابة ملموسة عند كل نقرة على العداد",
                        checked = prefs.haptics || prefs.sound,
                        onCheckedChange = { enabled ->
                            onHaptics(enabled)
                            onSound(enabled)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsHeaderCapsule() {
    val shape = CircleShape
    Box(
        modifier = Modifier
            .width(132.dp)
            .height(44.dp)
            .wirdShadow(shape, WirdElevation.Raised)
            .clip(shape)
            .background(WirdColors.Brown)
            .topHighlight(cornerRadius = 44.dp, alpha = 0.18f),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "الإعدادات",
            style = WirdType.DisplaySmall.copy(fontFamily = Amiri, fontSize = 22.sp, lineHeight = 26.sp),
            color = WirdColors.Beige,
            maxLines = 1,
        )
    }
}

@Composable
private fun HijriOffsetStepper(offset: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RoundIconButton(
            iconName = "plus",
            contentDescription = "زيادة",
            onClick = { if (offset < 2) onChange(offset + 1) },
            enabled = offset < 2,
            size = 38.dp,
            iconSize = 19.dp,
        )
        val offsetText = "\u200E${displayDigits(offset)}"
        Box(
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .size(width = 46.dp, height = 38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(WirdColors.BeigeBright),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = offsetText,
                style = WirdType.Numeral.copy(fontSize = 18.sp, lineHeight = 22.sp),
                color = WirdColors.Brown,
                maxLines = 1,
            )
        }
        GlyphButton(
            icon = Icons.Rounded.Remove,
            contentDescription = "إنقاص",
            onClick = { if (offset > -2) onChange(offset - 1) },
            modifier = Modifier.graphicsLayer { alpha = if (offset > -2) 1f else 0.4f },
            size = 38.dp,
            iconSize = 19.dp,
        )
    }
}

@Composable
private fun SettingToggleRow(
    iconName: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(WirdColors.Surface),
            contentAlignment = Alignment.Center,
        ) {
            WirdIcon(iconName, contentDescription = null, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = WirdType.TitleSmall.copy(fontSize = 14.sp), color = WirdColors.Brown)
            Text(subtitle, style = WirdType.Caption, color = WirdColors.Muted)
        }
        Spacer(Modifier.width(8.dp))
        WirdSwitch(checked = checked, onCheckedChange = onCheckedChange, contentDescription = title)
    }
}
