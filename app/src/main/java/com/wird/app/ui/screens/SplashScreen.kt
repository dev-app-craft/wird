package com.wird.app.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.islamic.core.IslamicCore
import com.wird.app.ui.components.AssetImage
import com.wird.app.ui.components.AssetPaths
import com.wird.app.ui.components.WirdElevation
import com.wird.app.ui.components.wirdShadow
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val SPLASH_HOLD_MS = 1800L
private const val SPLASH_FADE_MS = 320
private const val DEDICATION_HOLD_MS = 2500L

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    val context = LocalContext.current
    val finish by rememberUpdatedState(onFinish)
    var phase by remember { mutableIntStateOf(0) }
    var splashVisible by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    fun complete() {
        if (!finished) {
            finished = true
            finish()
        }
    }

    LaunchedEffect(Unit) {
        splashVisible = true
        withContext(Dispatchers.IO) {
            runCatching {
                com.wird.app.data.DatabaseBootstrap.ensure(context)
                IslamicCore.init(context)
            }
        }
        delay(SPLASH_HOLD_MS)
        splashVisible = false
        delay(SPLASH_FADE_MS.toLong())
        phase = 1
        delay(DEDICATION_HOLD_MS)
        complete()
    }

    // Both splash art pieces are light beige, so keep status-bar icons dark.
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = (view.context as? android.app.Activity)?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
        onDispose {}
    }

    val splashAlpha by animateFloatAsState(
        targetValue = if (splashVisible) 1f else 0f,
        animationSpec = tween(SPLASH_FADE_MS),
        label = "splashFade",
    )

    Crossfade(targetState = phase, animationSpec = tween(420), label = "splashPhase") { onDedication ->
        Box(Modifier.fillMaxSize().background(WirdColors.BgTop)) {
            if (onDedication == 0) {
                AssetImage(
                    path = AssetPaths.SplashScreen,
                    contentDescription = "وِرْد — رفيقك اليومي في الطاعة",
                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = splashAlpha },
                    contentScale = ContentScale.Crop,
                    trim = false,
                )
            } else {
                AssetImage(
                    path = AssetPaths.Dedication,
                    contentDescription = "إهداء: صدقة جارية على روح والدي الطاهرة",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    trim = false,
                )
            }
        }
    }

    // Skip sits above both phases, 44dp touch target.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(14.dp),
        contentAlignment = Alignment.TopEnd,
    ) {
        if (!finished) {
            val shape = CircleShape
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .wirdShadow(shape, WirdElevation.Resting)
                    .tactileClick(shape, onClickLabel = "تخطي شاشة البداية", onClick = { complete() })
                    .clip(shape)
                    .background(WirdColors.Nav.copy(alpha = 0.92f))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("تخطَّ ›", style = WirdType.Label.copy(fontSize = 13.sp), color = WirdColors.Brown)
            }
        }
    }
}
