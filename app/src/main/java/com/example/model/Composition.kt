package com.example.model

import java.util.Locale

enum class AspectRatioPreset(val displayName: String, val width: Int, val height: Int, val iconLabel: String) {
    LANDSCAPE_16_9("16:9 Landscape (YouTube)", 1920, 1080, "16:9"),
    PORTRAIT_9_16("9:16 Reel / TikTok", 1080, 1920, "9:16"),
    SQUARE_1_1("1:1 Square Post", 1080, 1080, "1:1"),
    PORTRAIT_4_5("4:5 Social Feed", 1080, 1350, "4:5"),
    CINEMA_21_9("2.39:1 Anamorphic Cinema", 1920, 804, "21:9")
}

data class Composition(
    val id: String = "comp_main",
    val name: String = "Comp 1",
    val width: Int = 1080,
    val height: Int = 1920,
    val fps: Int = 30,
    val durationMs: Long = 5000L,
    val backgroundColor: Long = 0xFF0D0F14,
    val layers: List<Layer> = emptyList()
) {
    val totalFrames: Int
        get() = ((durationMs * fps) / 1000).toInt()

    fun frameAt(timeMs: Long): Int {
        return ((timeMs * fps) / 1000).toInt().coerceIn(0, totalFrames)
    }

    fun timeMsForFrame(frame: Int): Long {
        return (frame * 1000L) / fps
    }

    companion object {
        fun formatTimecode(timeMs: Long, fps: Int): String {
            val totalSeconds = timeMs / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            val frames = ((timeMs % 1000) * fps / 1000).toInt()
            return String.format(Locale.US, "%02d:%02d:%02d", minutes, seconds, frames)
        }
    }
}
