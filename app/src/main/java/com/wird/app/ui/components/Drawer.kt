package com.wird.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wird.app.ui.motion.SpatialEasing
import com.wird.app.ui.motion.StandardEasing
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType
import com.wird.app.ui.util.displayDigits

private val DrawerCream = Color(0xFFFDF8F3)

@Composable
fun WirdDrawer(
    open: Boolean,
    onClose: () -> Unit,
    todayPct: Int,
    streak: Int,
    onGoHome: () -> Unit,
    onGoAdhkar: () -> Unit,
    onGoTasbih: () -> Unit,
    onGoDua: () -> Unit,
    onGoFavorites: () -> Unit,
    onGoTasks: () -> Unit,
    onGoSettings: () -> Unit,
) {
    BackHandler(enabled = open) { onClose() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val panelWidth = maxWidth * 0.86f
        val maxPanel = 360.dp
        val width = if (panelWidth > maxPanel) maxPanel else panelWidth
        val hiddenX by animateDpAsState(
            targetValue = if (open) 0.dp else width,
            animationSpec = tween(if (open) 340 else 240, easing = if (open) SpatialEasing else StandardEasing),
            label = "drawerX",
        )

        AnimatedVisibility(visible = open, enter = fadeIn(tween(260)), exit = fadeOut(tween(200))) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A0D05).copy(alpha = 0.42f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose),
            )
        }

        if (open || hiddenX < width) {
            val shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(width)
                    .fillMaxHeight()
                    .graphicsLayer { translationX = hiddenX.toPx() }
                    .wirdShadow(shape, WirdElevation.Hero)
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(WirdColors.BgTop, WirdColors.BgBottom))),
            ) {
                DrawerHeader()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                ) {
                    Spacer(Modifier.height(14.dp))
                    SummaryCard(todayPct = todayPct, streak = streak)
                    Spacer(Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        DrawerNavRow("home", "الرئيسية", onClick = { onClose(); onGoHome() })
                        DrawerNavRow("adhkar", "الأذكار والورد اليومي", onClick = { onClose(); onGoAdhkar() })
                        DrawerNavRow("tasbih", "المسبحة الإلكترونية", onClick = { onClose(); onGoTasbih() })
                        DrawerNavRow("dua", "أدعية مختارة", subtitle = "من جوامع الدعاء", onClick = { onClose(); onGoDua() })
                        DrawerNavRow("fav", "المحفوظات / المفضلة", onClick = { onClose(); onGoFavorites() })
                        DrawerNavRow("tasks", "قائمة المهام", onClick = { onClose(); onGoTasks() })
                        DrawerNavRow("settings", "الإعدادات", onClick = { onClose(); onGoSettings() })
                    }

                    Spacer(Modifier.height(16.dp))
                    OrnamentDivider(Modifier.align(Alignment.CenterHorizontally))
                    Spacer(Modifier.height(8.dp))
                    AssetImage(
                        path = AssetPaths.DedicationCalligraphy,
                        contentDescription = "هذا التطبيق صدقة جارية على روح والدي الطاهرة يحياوي محمد رحمه الله وغفر له",
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .fillMaxWidth(0.84f)
                            .aspectRatio(820f / 1117f),
                        trim = false,
                    )
                    Spacer(Modifier.height(30.dp).navigationBarsPadding())
                }
            }
        }
    }
}

@Composable
private fun DrawerHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(204.dp),
    ) {
        CarpetFill(
            path = AssetPaths.CarpetDark,
            modifier = Modifier.matchParentSize(),
        )
        Box(Modifier.matchParentSize().background(WirdColors.BrownDeep.copy(alpha = 0.34f)))
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .border(1.5.dp, WirdColors.Beige.copy(alpha = 0.55f), CircleShape)
                        .clip(CircleShape)
                        .background(WirdColors.BrownDeep),
                    contentAlignment = Alignment.Center,
                ) {
                    AssetImage(
                        path = AssetPaths.LogoCircleBrown,
                        contentDescription = "شعار وِرْد",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        trim = false,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Text(
                    text = "وِرْدُك اليومي",
                    style = WirdType.Title.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                    color = WirdColors.BeigeBright,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
                style = WirdType.DisplaySmall.copy(fontSize = 18.sp, lineHeight = 28.sp),
                color = WirdColors.Beige.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun SummaryCard(todayPct: Int, streak: Int) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wirdShadow(shape, WirdElevation.Resting)
            .clip(shape)
            .background(DrawerCream)
            .padding(vertical = 13.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SummaryStat(
            modifier = Modifier.weight(1f),
            label = "إنجاز اليوم",
            value = "${displayDigits(todayPct)}٪",
        )
        Box(Modifier.width(1.dp).height(38.dp).background(WirdColors.SurfaceMid))
        SummaryStat(
            modifier = Modifier.weight(1f),
            label = "الاستمرارية",
            value = "${displayDigits(streak)} يوم",
        )
    }
}

@Composable
private fun SummaryStat(modifier: Modifier = Modifier, label: String, value: String) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = WirdType.Caption.copy(fontSize = 11.5.sp),
            color = WirdColors.BrownSoft,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = WirdType.Title.copy(fontSize = 21.sp, fontWeight = FontWeight.Bold),
            color = WirdColors.Brown,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DrawerNavRow(
    iconName: String,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tactileClick(shape, pressDepth = 0.98f, onClick = onClick)
            .clip(shape)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(WirdColors.Surface),
            contentAlignment = Alignment.Center,
        ) {
            WirdIcon(iconName, contentDescription = null, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = WirdType.TitleSmall.copy(fontSize = 14.5.sp),
                color = WirdColors.Brown,
                maxLines = 1,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = WirdType.Caption.copy(fontSize = 11.5.sp),
                    color = WirdColors.Muted,
                    maxLines = 1,
                )
            }
        }
    }
}
