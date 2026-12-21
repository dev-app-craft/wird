package com.wird.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wird.app.ui.motion.tactileClick
import com.wird.app.ui.theme.WirdColors

/** Card whose surface is one of the card_dhikr_bg textures (dhikr, hadith, fawaid). */
@Composable
fun WirdPatternCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevation: WirdElevation = WirdElevation.Raised,
    backgroundPath: String = AssetPaths.CardBg,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .wirdShadow(shape, elevation)
            .then(if (onClick != null) Modifier.tactileClick(shape, onClickLabel = onClickLabel, onClick = onClick) else Modifier)
            .clip(shape),
    ) {
        AssetImage(
            path = backgroundPath,
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            trim = false,
        )
        Column(
            modifier = Modifier.fillMaxWidth().topHighlight(cornerRadius = 22.dp, alpha = 0.55f).padding(contentPadding),
            content = content,
        )
    }
}

/** Circular task toggle: empty ring → filled brown disc with beige check (spring pop). */
@Composable
fun CheckCircle(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    contentDescription: String? = if (checked) "إلغاء الإنجاز" else "تحديد كمنجز",
) {
    val bg by animateColorAsState(if (checked) WirdColors.Brown else Color.Transparent, tween(220), label = "checkBg")
    val ring by animateColorAsState(
        if (checked) WirdColors.Brown else WirdColors.Muted.copy(alpha = 0.40f),
        tween(220),
        label = "checkRing",
    )
    Box(
        modifier = modifier
            .size(size)
            .tactileClick(CircleShape, pressDepth = 0.86f, onClickLabel = contentDescription, onClick = onToggle)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = scaleIn(spring(dampingRatio = 0.5f, stiffness = 500f)) + fadeIn(tween(120)),
            exit = scaleOut(tween(140)) + fadeOut(tween(140)),
        ) {
            WirdIcon("check", contentDescription = null, active = true, modifier = Modifier.size(size * 0.52f))
        }
    }
}

/** Small icon + label badge used on card footers (source authentication). */
@Composable
fun MetaBadge(iconName: String, text: String, modifier: Modifier = Modifier, active: Boolean = false) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier.clip(CircleShape).background(WirdColors.BeigeBright.copy(alpha = 0.78f)).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WirdIcon(iconName, contentDescription = null, active = active, modifier = Modifier.size(13.dp))
        androidx.compose.foundation.layout.Spacer(Modifier.size(5.dp))
        androidx.compose.material3.Text(text = text, style = com.wird.app.ui.theme.WirdType.Caption, color = WirdColors.Muted, maxLines = 1)
    }
}
