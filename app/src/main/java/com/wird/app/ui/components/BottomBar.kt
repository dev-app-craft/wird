package com.wird.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val ADHKAR = "adhkar"
    const val TASBIH = "tasbih"
    const val TASKS = "tasks"
    const val KNOWLEDGE = "knowledge"
    const val SETTINGS = "settings"
    const val MAIN = "main"
}

/** Floating bar with a soft concave cradle cut out for the tasbih button. */
class CradleBarShape(private val cradleRadius: Dp, private val cornerRadius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { cradleRadius.toPx() }
        val c = with(density) { cornerRadius.toPx() }
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val path = Path().apply {
            moveTo(c, 0f)
            lineTo(cx - r, 0f)
            arcTo(Rect(cx - r, -r, cx + r, r), 180f, -180f, false)
            lineTo(w - c, 0f)
            quadraticBezierTo(w, 0f, w, c)
            lineTo(w, h - c)
            quadraticBezierTo(w, h, w - c, h)
            lineTo(c, h)
            quadraticBezierTo(0f, h, 0f, h - c)
            lineTo(0f, c)
            quadraticBezierTo(0f, 0f, c, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

private data class TabSpec(val route: String, val label: String, val icon: String)

private val HomeTab = TabSpec(Routes.HOME, "الرئيسية", "home")
private val AdhkarTab = TabSpec(Routes.ADHKAR, "الأذكار", "adhkar")
private val TasksTab = TabSpec(Routes.TASKS, "المهام", "tasks")
private val KnowledgeTab = TabSpec(Routes.KNOWLEDGE, "المعرفة", "knowledge")

private val BarHeight = 64.dp
private val FabSize = 58.dp
private val BarTopExtra = 24.dp

@Composable
fun WirdBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    onTasbih: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val shape = CradleBarShape(cradleRadius = 36.dp, cornerRadius = 30.dp)
    val tasbihActive = currentRoute == Routes.TASBIH
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(BarTopExtra + BarHeight + navInset),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(BarHeight + navInset)
                .shadow(
                    elevation = 18.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = WirdColors.Brown.copy(alpha = 0.10f),
                    spotColor = WirdColors.Brown.copy(alpha = 0.16f),
                )
                .background(WirdColors.Nav, shape),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BarHeight)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TabItem(HomeTab, currentRoute == HomeTab.route) { onSelect(HomeTab.route) }
                TabItem(AdhkarTab, currentRoute == AdhkarTab.route) { onSelect(AdhkarTab.route) }
                Spacer(Modifier.width(FabSize + 8.dp))
                TabItem(TasksTab, currentRoute == TasksTab.route) { onSelect(TasksTab.route) }
                TabItem(KnowledgeTab, currentRoute == KnowledgeTab.route) { onSelect(KnowledgeTab.route) }
            }
        }

        // Tasbih FAB, cradled in the notch.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(FabSize + 8.dp)
                .then(
                    if (tasbihActive) {
                        Modifier.border(2.dp, WirdColors.Brown, CircleShape).padding(4.dp)
                    } else {
                        Modifier.padding(4.dp)
                    }
                )
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = WirdColors.Brown.copy(alpha = 0.30f),
                    spotColor = WirdColors.Brown.copy(alpha = 0.35f),
                )
                .tactileClick(CircleShape, role = Role.Tab, onClickLabel = "المسبحة الإلكترونية", onClick = onTasbih)
                .clip(CircleShape)
                .background(WirdColors.Brown),
            contentAlignment = Alignment.Center,
        ) {
            AssetImage(
                path = AssetPaths.LogoCircleBrown,
                contentDescription = "المسبحة الإلكترونية",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun TabItem(tab: TabSpec, active: Boolean, onClick: () -> Unit) {
    val itemShape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .width(62.dp)
            .fillMaxHeight()
            .tactileClick(itemShape, role = Role.Tab, pressDepth = 0.93f, onClickLabel = tab.label, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WirdColors.BrownDeep),
                contentAlignment = Alignment.Center,
            ) {
                CarpetFill(AssetPaths.CarpetIconDark, Modifier.matchParentSize())
                WirdIcon(tab.icon, contentDescription = null, active = true, modifier = Modifier.size(21.dp))
            }
        } else {
            Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                WirdIcon(tab.icon, contentDescription = null, active = false, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(1.dp))
        Text(
            text = tab.label,
            style = WirdType.Caption.copy(fontSize = 10.sp, letterSpacing = 0.sp),
            color = if (active) WirdColors.Brown else WirdColors.Muted,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
