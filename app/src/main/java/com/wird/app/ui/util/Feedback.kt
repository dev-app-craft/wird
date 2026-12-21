package com.wird.app.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

/** Haptics and the quiet tick sound, both gated by the user's drawer preferences. */
class WirdFeedback(
    private val view: View,
    private val haptics: Boolean,
    private val sound: Boolean,
) {
    private var tone: ToneGenerator? = null

    fun light() {
        if (haptics) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING)
    }

    fun tick() {
        if (haptics) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING)
    }

    fun longPress() {
        if (haptics) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING)
    }

    fun click() {
        light()
        if (sound) {
            runCatching {
                val generator = tone ?: ToneGenerator(AudioManager.STREAM_MUSIC, 30).also { tone = it }
                generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 35)
            }
        }
    }

    fun release() {
        runCatching { tone?.release() }
        tone = null
    }
}

@Composable
fun rememberFeedback(haptics: Boolean, sound: Boolean): WirdFeedback {
    val view = LocalView.current
    val feedback = remember(haptics, sound) { WirdFeedback(view, haptics, sound) }
    DisposableEffect(feedback) {
        onDispose { feedback.release() }
    }
    return feedback
}

fun sharePlainText(context: Context, text: String, title: String = "مشاركة عبر") {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, title))
}

fun copyPlainText(context: Context, label: String, text: String) {
    val manager = context.getSystemService(ClipboardManager::class.java)
    manager.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
}
