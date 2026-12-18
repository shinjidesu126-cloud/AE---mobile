package com.example.engine

import com.example.model.Layer
import com.example.model.LayerType
import com.example.model.TextAnimatorPreset
import kotlin.math.sin

data class EvaluatedTransform(
    val posX: Float,
    val posY: Float,
    val scaleX: Float,
    val scaleY: Float,
    val rotation: Float,
    val opacity: Float,
    val boundsWidth: Float,
    val boundsHeight: Float
)

data class EvaluatedTextState(
    val visibleCharCount: Int,
    val waveOffsetPx: Float,
    val glitchOffsetPx: Float,
    val bounceFactor: Float
)

object InterpolationEngine {

    /**
     * Calculates the layer's animated transform at [timeMs], resolving parenting hierarchy if needed.
     */
    fun evaluateLayerTransform(
        layer: Layer,
        allLayers: List<Layer>,
        timeMs: Long
    ): EvaluatedTransform {
        val rawX = layer.transform.posX.getValueAt(timeMs)
        val rawY = layer.transform.posY.getValueAt(timeMs)
        val rawScaleX = (layer.transform.scaleX.getValueAt(timeMs) / 100f).coerceAtLeast(0.001f)
        val rawScaleY = (layer.transform.scaleY.getValueAt(timeMs) / 100f).coerceAtLeast(0.001f)
        val rawRot = layer.transform.rotation.getValueAt(timeMs)
        val rawOp = (layer.transform.opacity.getValueAt(timeMs) / 100f).coerceIn(0f, 1f)

        // Resolve layer bounding dimensions for gizmo selection
        val (baseW, baseH) = when (layer.type) {
            LayerType.SHAPE -> {
                val s = layer.shapeData
                Pair(s?.width ?: 200f, s?.height ?: 200f)
            }
            LayerType.TEXT -> {
                val t = layer.textData
                val textLen = (t?.text?.length ?: 10).coerceAtLeast(1)
                val fontSize = t?.fontSize ?: 40f
                Pair(textLen * fontSize * 0.65f, fontSize * 1.5f)
            }
            LayerType.SOLID -> {
                Pair(layer.solidData?.width ?: 600f, layer.solidData?.height ?: 600f)
            }
            LayerType.PARTICLE_EMITTER -> Pair(300f, 300f)
            LayerType.IMAGE -> Pair(layer.imageData?.width ?: 240f, layer.imageData?.height ?: 240f)
            LayerType.ADJUSTMENT -> Pair(1080f, 1920f)
        }

        // Parenting calculation (combines position & rotation with parent)
        if (layer.parentId != null) {
            val parent = allLayers.find { it.id == layer.parentId }
            if (parent != null) {
                val pTransform = evaluateLayerTransform(parent, allLayers, timeMs)
                return EvaluatedTransform(
                    posX = pTransform.posX + rawX,
                    posY = pTransform.posY + rawY,
                    scaleX = pTransform.scaleX * rawScaleX,
                    scaleY = pTransform.scaleY * rawScaleY,
                    rotation = pTransform.rotation + rawRot,
                    opacity = pTransform.opacity * rawOp,
                    boundsWidth = baseW,
                    boundsHeight = baseH
                )
            }
        }

        return EvaluatedTransform(
            posX = rawX,
            posY = rawY,
            scaleX = rawScaleX,
            scaleY = rawScaleY,
            rotation = rawRot,
            opacity = rawOp,
            boundsWidth = baseW,
            boundsHeight = baseH
        )
    }

    /**
     * Evaluates text animator effects (Typewriter, Wave, Glitch, Bounce Pop).
     */
    fun evaluateTextState(
        layer: Layer,
        timeMs: Long
    ): EvaluatedTextState {
        val textData = layer.textData ?: return EvaluatedTextState(0, 0f, 0f, 1f)
        val text = textData.text
        val localTime = (timeMs - layer.startTimeMs).coerceAtLeast(0L)

        return when (textData.animatorPreset) {
            TextAnimatorPreset.NONE -> EvaluatedTextState(text.length, 0f, 0f, 1f)
            TextAnimatorPreset.TYPEWRITER -> {
                // Revealing 1 letter every 60ms
                val charsToShow = ((localTime / 60L).toInt() + 1).coerceIn(0, text.length)
                EvaluatedTextState(charsToShow, 0f, 0f, 1f)
            }
            TextAnimatorPreset.WAVE_FLOAT -> {
                val phase = (localTime % 2000L) / 2000f * 2 * Math.PI
                val waveOffset = (sin(phase) * 16f).toFloat()
                EvaluatedTextState(text.length, waveOffset, 0f, 1f)
            }
            TextAnimatorPreset.GLITCH_TELEMETRY -> {
                val isJittering = (localTime / 120L) % 3 == 0L
                val glitchOffset = if (isJittering) ((localTime % 11) - 5).toFloat() else 0f
                EvaluatedTextState(text.length, 0f, glitchOffset, 1f)
            }
            TextAnimatorPreset.BOUNCE_POP -> {
                val progress = (localTime / 700f).coerceIn(0f, 1f)
                val bounce = if (progress < 1f) {
                    (sin(progress * Math.PI * 1.5) * 1.15f).toFloat().coerceAtLeast(0f)
                } else 1f
                EvaluatedTextState(text.length, 0f, 0f, bounce)
            }
        }
    }
}
