package com.wird.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.WirdColors
import com.wird.app.ui.theme.WirdType

/** Round 42dp back button using the auto-mirrored arrow glyph. */
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier, contentDescription: String = "رجوع") {
    GlyphButton(
        icon = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
    )
}

/** Round 42dp glyph button for actions the asset pack has no icon for (close, delete). */
@Composable
fun GlyphButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 21.dp,
    background: Color = WirdColors.Surface,
    tint: Color = WirdColors.Brown,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(size)
            .tactileClick(shape, onClickLabel = contentDescription, onClick = onClick)
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun FontSizeButton(step: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(42.dp)
            .tactileClick(shape, onClickLabel = "تغيير حجم الخط", onClick = onClick)
            .clip(shape)
            .background(WirdColors.Surface),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.TextFields,
            contentDescription = "تغيير حجم الخط",
            tint = WirdColors.Brown,
            modifier = Modifier.size(22.dp),
        )
    }
}
