package com.wird.app.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource

object AssetPaths {
    const val ROOT = "wird_assets"
    const val HeaderAdhkar = "$ROOT/headers/header_adhkar_brown.webp"
    const val HeaderAdhkarBeige = "$ROOT/headers/header_adhkar_beige.webp"
    const val HeaderTasbihBeige = "$ROOT/headers/header_tasbih_beige.webp"
    const val HeaderTasbih = "$ROOT/headers/header_tasbih_brown.webp"
    const val HeaderTasks = "$ROOT/headers/header_tasks_brown.webp"
    const val HeaderTasksBeige = "$ROOT/headers/header_tasks_beige.webp"
    const val HeaderKnowledge = "$ROOT/headers/header_knowledge_brown.webp"
    const val HeaderKnowledgeBeige = "$ROOT/headers/header_knowledge_beige.webp"
    const val HeaderWirdBeige = "$ROOT/headers/header_wird_beige.webp"
    const val LogoCircleBeige = "$ROOT/brand/logo_circle_beige_bg.webp"
    const val LogoCircleBrown = "$ROOT/brand/logo_circle_brown_bg.webp"
    const val LogoSplash = "$ROOT/brand/logo_circle_outline.webp"
    const val LogoSquare = "$ROOT/brand/logo_square_app.webp"
    const val LogoText = "$ROOT/brand/logo_text_wird.webp"
    const val Dedication = "$ROOT/brand/sadaqah_dedication.webp"
    const val DedicationCalligraphy = "$ROOT/brand/wird_dedication.webp"
    const val SplashScreen = "$ROOT/brand/splash_screen.webp"
    const val BismillahFull = "$ROOT/brand/bismillah_calligraphy_full.webp"
    const val BismillahOrnate = "$ROOT/brand/bismillah_ornate_brown.webp"
    const val BismillahSimple = "$ROOT/brand/bismillah_simple_brown.webp"
    const val Divider = "$ROOT/brand/divider_brown.webp"
    const val CardBg = "$ROOT/patterns/card_dhikr_bg.webp"
    const val CardBgVertical = "$ROOT/patterns/card_dhikr_bg_vertical.webp"
    const val CarpetDark = "$ROOT/patterns/carpet_dark_brown.webp"
    const val CarpetLight = "$ROOT/patterns/carpet_light_beige.webp"
    const val SplashCarpet = "$ROOT/patterns/splash_carpet_top.webp"
    const val CarpetIconDark = "$ROOT/patterns/icon_carpet_dark.webp"
    const val CarpetIconLight = "$ROOT/patterns/carpet_medium_textured.webp"
    const val TasbihCircle = "$ROOT/patterns/tasbih_carpet_circle.webp"

    fun icon(name: String, active: Boolean = false): String =
        "$ROOT/icons/ic_${name}_${if (active) "beige" else "brown"}.webp"
}

private val bitmapCache = LruCache<String, ImageBitmap>(12)

private fun trimTransparent(src: Bitmap): Bitmap {
    val w = src.width
    val h = src.height
    val pixels = IntArray(w * h)
    src.getPixels(pixels, 0, w, 0, 0, w, h)
    var minX = w
    var minY = h
    var maxX = -1
    var maxY = -1
    var opaque = true
    for (y in 0 until h) {
        val row = y * w
        for (x in 0 until w) {
            val a = pixels[row + x] ushr 24
            if (a < 250) opaque = false
            if (a > 8) {
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
            }
        }
    }
    if (opaque || maxX < 0) return src
    val l = (minX - 2).coerceAtLeast(0)
    val t = (minY - 2).coerceAtLeast(0)
    val r = (maxX + 3).coerceAtMost(w)
    val b = (maxY + 3).coerceAtMost(h)
    return Bitmap.createBitmap(src, l, t, r - l, b - t)
}

/** Decodes an asset bitmap once and caches it; transparent padding is trimmed so art fills its slot. */
@Composable
fun rememberAssetBitmap(path: String, trim: Boolean = true): ImageBitmap? {
    val context = LocalContext.current
    return remember(path, trim) {
        bitmapCache.get(path) ?: runCatching {
            val raw = context.assets.open(path).use { BitmapFactory.decodeStream(it) }
            val final = if (trim) trimTransparent(raw) else raw
            final.asImageBitmap().also { bitmapCache.put(path, it) }
        }.getOrNull()
    }
}

@Composable
fun AssetImage(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = 1f,
    trim: Boolean = true,
    colorFilter: androidx.compose.ui.graphics.ColorFilter? = null,
) {
    val bmp = rememberAssetBitmap(path, trim)
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            alpha = alpha,
            colorFilter = colorFilter,
            alignment = androidx.compose.ui.Alignment.Center,
        )
    }
}

/** Server-side icon box: every icon is drawn from the brown/beige asset pair at a fixed logical size. */
@Composable
fun WirdIcon(
    name: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) {
    AssetImage(
        path = AssetPaths.icon(name, active),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}

/**
 * Fills a clipped parent with one of the provided rug icons. The source art carries white
 * outer corners, so it is zoomed 32% and cropped to push them outside the clip shape.
 */
@Composable
fun CarpetFill(path: String, modifier: Modifier = Modifier) {
    AssetImage(
        path = path,
        contentDescription = null,
        modifier = modifier.graphicsLayer {
            scaleX = 1.32f
            scaleY = 1.32f
        },
        contentScale = ContentScale.Crop,
        trim = false,
    )
}

@Composable
fun LauncherLogo(modifier: Modifier = Modifier) {
    Image(painter = painterResource(com.wird.app.R.drawable.ic_launcher_logo), contentDescription = null, modifier = modifier)
}
