package com.wird.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wird.app.ui.motion.SpatialEasing
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType

enum class WirdElevation { Flat, Resting, Raised, Hero }

/** Dual-layer shadow: a tight contact shadow plus a wide, faint ambient one. */
fun Modifier.wirdShadow(shape: Shape, elevation: WirdElevation = WirdElevation.Resting): Modifier {
    val contact: Float
    val ambient: Float
    val contactAlpha: Float
    val ambientAlpha: Float
    when (elevation) {
        WirdElevation.Flat -> return this
        WirdElevation.Resting -> { contact = 4f; ambient = 14f; contactAlpha = 0.16f; ambientAlpha = 0.10f }
        WirdElevation.Raised -> { contact = 6f; ambient = 20f; contactAlpha = 0.18f; ambientAlpha = 0.11f }
        WirdElevation.Hero -> { contact = 8f; ambient = 26f; contactAlpha = 0.25f; ambientAlpha = 0.16f }
    }
    return this
        .shadow(
            elevation = ambient.dp,
            shape = shape,
            clip = false,
            ambientColor = WirdColors.Brown.copy(alpha = ambientAlpha),
            spotColor = WirdColors.Brown.copy(alpha = ambientAlpha),
        )
        .shadow(
            elevation = contact.dp,
            shape = shape,
            clip = false,
            ambientColor = WirdColors.Brown.copy(alpha = contactAlpha),
            spotColor = WirdColors.Brown.copy(alpha = contactAlpha),
        )
}

/** 1dp inner top highlight that fakes light catching the card edge. */
fun Modifier.topHighlight(cornerRadius: Dp = 18.dp, alpha: Float = 0.7f): Modifier = drawWithContent {
    drawContent()
    val inset = cornerRadius.toPx() + 4.dp.toPx()
    val stroke = 1.dp.toPx()
    val y = stroke / 2f
    val left = inset.coerceAtMost(size.width / 2f)
    val right = (size.width - inset).coerceAtLeast(size.width / 2f)
    drawLine(
        color = Color.White.copy(alpha = alpha),
        start = Offset(left, y),
        end = Offset(right, y),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
}

@Composable
fun WirdCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    color: Color = WirdColors.Surface,
    elevation: WirdElevation = WirdElevation.Resting,
    highlight: Boolean = true,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .wirdShadow(shape, elevation)
            .then(if (onClick != null) Modifier.tactileClick(shape, onClickLabel = onClickLabel, onClick = onClick) else Modifier)
            .clip(shape)
            .background(color)
            .then(if (highlight) Modifier.topHighlight() else Modifier)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun CapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = WirdColors.Brown,
    content: Color = WirdColors.Beige,
    iconName: String? = null,
    iconActive: Boolean = true,
    enabled: Boolean = true,
    elevation: WirdElevation = WirdElevation.Resting,
    height: Dp = 46.dp,
    textStyle: androidx.compose.ui.text.TextStyle = WirdType.Label.copy(fontSize = 14.sp),
    onClickLabel: String? = null,
) {
    val shape = CircleShape
    Row(
        modifier = modifier
            .height(height)
            .wirdShadow(shape, if (enabled) elevation else WirdElevation.Flat)
            .tactileClick(shape, enabled = enabled, onClickLabel = onClickLabel, onClick = onClick)
            .clip(shape)
            .background(if (enabled) container else container.copy(alpha = 0.35f))
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (iconName != null) {
            WirdIcon(iconName, contentDescription = null, active = iconActive, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = textStyle, color = content, maxLines = 1)
    }
}

@Composable
fun WovenCapsule(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 14.dp,
    fontSize: TextUnit = 12.5.sp,
    showIndicator: Boolean = true,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(40.dp)
            .wirdShadow(shape, if (selected) WirdElevation.Raised else WirdElevation.Flat)
            .tactileClick(shape, onClick = onClick, rippleColor = if (selected) Color(0x33F5E3CE) else Color(0x1F4A2511))
            .clip(shape)
            .background(if (selected) WirdColors.Brown else WirdColors.Surface)
            .then(if (selected) Modifier.topHighlight(cornerRadius = 14.dp, alpha = 0.18f) else Modifier.border(1.dp, WirdColors.Brown.copy(alpha = 0.10f), shape))
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected && showIndicator) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(WirdColors.Beige))
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = WirdType.Label.copy(fontSize = fontSize),
                color = if (selected) WirdColors.Beige else WirdColors.Muted,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun RoundIconButton(
    iconName: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 21.dp,
    background: Color = WirdColors.Surface,
    shape: Shape = RoundedCornerShape(14.dp),
    active: Boolean = false,
    elevation: WirdElevation = WirdElevation.Flat,
    enabled: Boolean = true,
    tintBackground: Color? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .wirdShadow(shape, elevation)
            .tactileClick(shape, enabled = enabled, onClickLabel = contentDescription, onClick = onClick)
            .clip(shape)
            .background(tintBackground ?: background)
            .then(if (tintBackground != null) Modifier.topHighlight(cornerRadius = 14.dp, alpha = 0.5f) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        WirdIcon(iconName, contentDescription = contentDescription, active = active, modifier = Modifier.size(iconSize).graphicsLayer { alpha = if (enabled) 1f else 0.4f })
    }
}

/** Centered dark capsule carrying one of the section header artworks. */
@Composable
fun HeaderCapsule(imagePath: String, contentDescription: String, modifier: Modifier = Modifier, width: Dp = 178.dp, height: Dp = 44.dp) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .wirdShadow(shape, WirdElevation.Raised)
            .clip(shape)
            .background(WirdColors.Brown)
            .topHighlight(cornerRadius = height, alpha = 0.18f),
        contentAlignment = Alignment.Center,
    ) {
        AssetImage(
            path = imagePath,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxHeight().padding(vertical = 5.dp, horizontal = 10.dp),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, trailing: (@Composable RowScope.() -> Unit)? = null) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(18.dp).clip(RoundedCornerShape(2.dp)).background(WirdColors.Brown))
        Spacer(Modifier.width(9.dp))
        Text(text = title, style = WirdType.TitleMedium.copy(fontSize = 16.sp), color = WirdColors.Brown, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

@Composable
fun OrnamentDivider(modifier: Modifier = Modifier, alpha: Float = 0.85f) {
    AssetImage(
        path = AssetPaths.Divider,
        contentDescription = null,
        modifier = modifier.height(18.dp).fillMaxWidth(0.72f).graphicsLayer { this.alpha = alpha },
    )
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    stroke: Dp = 7.dp,
    trackColor: Color = WirdColors.Track,
    color: Color = WirdColors.Brown,
    animated: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val target = progress.coerceIn(0f, 1f)
    val shown by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(if (animated) 600 else 0, easing = SpatialEasing),
        label = "ringProgress",
    )
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val sw = stroke.toPx()
            val inset = sw / 2f
            val arcSize = Size(size.width - sw, size.height - sw)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = sw, cap = StrokeCap.Round),
            )
            if (shown > 0.002f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * shown,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = sw, cap = StrokeCap.Round),
                )
            }
        }
        content()
    }
}

@Composable
fun WirdSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val shape = CircleShape
    val offset by animateFloatAsState(if (checked) 1f else 0f, tween(200, easing = SpatialEasing), label = "switch")
    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .tactileClick(shape, pressDepth = 0.94f, onClickLabel = contentDescription, onClick = { onCheckedChange(!checked) })
            .clip(shape)
            .background(if (checked) WirdColors.Brown else WirdColors.SurfaceMid)
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .graphicsLayer {
                    val range = 20.dp.toPx()
                    translationX = range * offset
                }
                .size(24.dp)
                .wirdShadow(CircleShape, WirdElevation.Resting)
                .clip(CircleShape)
                .background(if (checked) WirdColors.Beige else WirdColors.BeigeBright),
        )
    }
}

@Composable
fun WirdBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WirdColors.BgTop, WirdColors.BgBottom))),
        content = content,
    )
}

/** A quiet, centered placeholder for lists with nothing in them yet. */
@Composable
fun EmptyState(iconName: String, title: String, body: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(WirdColors.Surface),
            contentAlignment = Alignment.Center,
        ) {
            WirdIcon(iconName, contentDescription = null, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(text = title, style = WirdType.TitleSmall, color = WirdColors.Brown, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(text = body, style = WirdType.BodySmall, color = WirdColors.Muted, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            action()
        }
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(WirdColors.Brown.copy(alpha = 0.08f)))
}

@Composable
fun PillBadge(text: String, modifier: Modifier = Modifier, container: Color = WirdColors.Surface, content: Color = WirdColors.Muted) {
    Box(
        modifier = modifier.clip(CircleShape).background(container).padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = WirdType.Caption.copy(fontWeight = FontWeight.SemiBold), color = content, maxLines = 1)
    }
}
