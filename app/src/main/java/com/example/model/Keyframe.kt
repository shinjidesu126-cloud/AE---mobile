package com.example.model

import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

enum class EasingType(val displayName: String, val shortcut: String) {
    LINEAR("Linear", "Lin"),
    EASY_EASE("Easy Ease", "F9"),
    EASE_IN("Ease In", "Shift+F9"),
    EASE_OUT("Ease Out", "Ctrl+Shift+F9"),
    BOUNCE("Elastic Bounce", "Bnc"),
    HOLD("Hold (Step)", "Hld")
}

data class Keyframe(
    val timeMs: Long,
    val value: Float,
    val easing: EasingType = EasingType.EASY_EASE,
    val inInfluence: Float = 0.33f,
    val outInfluence: Float = 0.33f
)

enum class PropertyType(val displayName: String, val unit: String, val defaultValue: Float) {
    POSITION_X("Position X", "px", 0f),
    POSITION_Y("Position Y", "px", 0f),
    SCALE_X("Scale X", "%", 100f),
    SCALE_Y("Scale Y", "%", 100f),
    ROTATION("Rotation", "°", 0f),
    OPACITY("Opacity", "%", 100f),
    CORNER_RADIUS("Corner Radius", "dp", 0f),
    STROKE_WIDTH("Stroke Width", "dp", 4f),
    GLOW_RADIUS("Glow Radius", "px", 20f),
    BLUR_AMOUNT("Blur Amount", "px", 10f),
    GLITCH_INTENSITY("Glitch Intensity", "%", 50f)
}

data class AnimProperty(
    val type: PropertyType,
    val baseValue: Float,
    val isKeyframed: Boolean = false,
    val keyframes: List<Keyframe> = emptyList()
) {
    /**
     * Evaluates the interpolated property value at a specific timestamp [timeMs].
     */
    fun getValueAt(timeMs: Long): Float {
        if (!isKeyframed || keyframes.isEmpty()) {
            return baseValue
        }
        val sorted = keyframes.sortedBy { it.timeMs }
        if (timeMs <= sorted.first().timeMs) {
            return sorted.first().value
        }
        if (timeMs >= sorted.last().timeMs) {
            return sorted.last().value
        }

        // Find surrounding keyframes
        var kfStart = sorted.first()
        var kfEnd = sorted.last()
        for (i in 0 until sorted.size - 1) {
            if (sorted[i].timeMs <= timeMs && sorted[i + 1].timeMs >= timeMs) {
                kfStart = sorted[i]
                kfEnd = sorted[i + 1]
                break
            }
        }

        val segmentDuration = (kfEnd.timeMs - kfStart.timeMs).toFloat()
        if (segmentDuration <= 0f) return kfStart.value

        val rawProgress = ((timeMs - kfStart.timeMs) / segmentDuration).coerceIn(0f, 1f)
        val easedProgress = applyEasing(rawProgress, kfStart.easing)

        return kfStart.value + (kfEnd.value - kfStart.value) * easedProgress
    }

    private fun applyEasing(t: Float, easing: EasingType): Float {
        return when (easing) {
            EasingType.LINEAR -> t
            EasingType.EASY_EASE -> {
                // Smooth cubic bezier (S-curve)
                t * t * (3f - 2f * t)
            }
            EasingType.EASE_IN -> {
                t * t * t
            }
            EasingType.EASE_OUT -> {
                1f - (1f - t).pow(3f)
            }
            EasingType.BOUNCE -> {
                if (t == 0f || t == 1f) t
                else {
                    val p = 0.3f
                    val s = p / 4f
                    (2.0.pow(-10.0 * t) * sin((t - s) * (2 * Math.PI) / p) + 1.0).toFloat()
                }
            }
            EasingType.HOLD -> {
                if (t >= 1f) 1f else 0f
            }
        }
    }
}
