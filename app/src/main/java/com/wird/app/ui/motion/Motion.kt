package com.wird.app.ui.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize

/** The house curve for every spatial move: fast start, long confident settle. */
val SpatialEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
val StandardEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/** The signature spring: subtle overshoot on touch. */
fun <T> wirdSpring(): androidx.compose.animation.core.SpringSpec<T> = spring(dampingRatio = 0.85f, stiffness = 260f)
fun <T> quickSpring(): androidx.compose.animation.core.SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 400f)

object MotionMs {
    const val FAST = 160
    const val MEDIUM = 300
    const val SLOW = 450
    const val SPLASH = 600
}

fun <T> bouncySpring(): androidx.compose.animation.core.SpringSpec<T> = spring(dampingRatio = 0.55f, stiffness = 300f)

/** Touch ripple + press scale (0.96) + optional haptic, shared by every control. */
@Composable
fun Modifier.tactileClick(
    shape: Shape,
    enabled: Boolean = true,
    pressDepth: Float = 0.96f,
    rippleColor: Color = Color(0x1F4A2511),
    role: Role? = null,
    onClickLabel: String? = null,
    onClick: () -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressDepth else 1f,
        animationSpec = wirdSpring(),
        label = "tactileScale",
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .indication(interaction, ripple(color = rippleColor, bounded = true))
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = role,
            onClickLabel = onClickLabel,
            onClick = onClick,
        )
}

/** Sliding digit ticker: 300ms, fast-out, clipped window, direction aware. */
@Composable
fun VerticalTicker(
    value: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            val up = targetState > initialState
            val enter = slideInVertically(animationSpec = tween(MotionMs.MEDIUM, easing = SpatialEasing)) { h -> if (up) h else -h } + fadeIn(tween(180))
            val exit = slideOutVertically(animationSpec = tween(MotionMs.MEDIUM, easing = StandardEasing)) { h -> if (up) -h else h } + fadeOut(tween(140))
            (enter togetherWith exit) using SizeTransform(clip = false)
        },
        modifier = modifier,
        label = "ticker",
    ) { v ->
        BasicText(
            text = prefix + v + suffix,
            style = style.copy(color = color, textAlign = TextAlign.Center),
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Sliding text ticker (cross-dissolve with vertical travel). */
@Composable
fun VerticalTickerText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            val enter = slideInVertically(animationSpec = tween(MotionMs.MEDIUM, easing = SpatialEasing)) { h -> h / 2 } + fadeIn(tween(200))
            val exit = slideOutVertically(animationSpec = tween(MotionMs.MEDIUM, easing = StandardEasing)) { h -> -h / 2 } + fadeOut(tween(140))
            (enter togetherWith exit) using SizeTransform(clip = false)
        },
        modifier = modifier,
        label = "textTicker",
    ) { v ->
        BasicText(
            text = v,
            style = style.copy(color = color, textAlign = TextAlign.Center),
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** One-shot spring scale when [trigger] changes: the "press-to-pop" on counters. */
@Composable
fun Modifier.popOnChange(trigger: Any?, from: Float = 0.94f): Modifier {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger != null) {
            scale.snapTo(from)
            scale.animateTo(1f, wirdSpring())
        }
    }
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

