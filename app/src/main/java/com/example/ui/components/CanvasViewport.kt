package com.example.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.InterpolationEngine
import com.example.engine.ParticleSimulator
import com.example.model.Composition
import com.example.model.Layer
import com.example.model.LayerBlendMode
import com.example.model.LayerType
import com.example.model.ShapeKind
import com.example.model.VfxType
import com.example.ui.theme.AeCyanGlow
import com.example.ui.theme.AeKeyframeGold
import com.example.ui.theme.AePlayheadRed
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioSurfaceElevated
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun CanvasViewport(
    composition: Composition,
    currentTimeMs: Long,
    selectedLayerId: String?,
    onSelectLayer: (String?) -> Unit,
    onUpdateLayerTransform: (layerId: String, deltaX: Float, deltaY: Float, scaleDelta: Float, rotationDelta: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSafeGuides by remember { mutableStateOf(false) }
    var showCheckerboard by remember { mutableStateOf(false) }
    var manualZoom by remember { mutableFloatStateOf(1f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBg)
            .testTag("canvas_viewport_root")
    ) {
        val viewportW = constraints.maxWidth.toFloat()
        val viewportH = constraints.maxHeight.toFloat()

        // Calculate aspect fit scale
        val compAspect = composition.width.toFloat() / composition.height.toFloat()
        val viewportAspect = viewportW / viewportH

        val fitScale = if (compAspect > viewportAspect) {
            (viewportW * 0.94f) / composition.width.toFloat()
        } else {
            (viewportH * 0.94f) / composition.height.toFloat()
        }
        val currentScale = fitScale * manualZoom

        val compRenderW = composition.width * currentScale
        val compRenderH = composition.height * currentScale
        val compLeft = (viewportW - compRenderW) / 2f
        val compTop = (viewportH - compRenderH) / 2f

        // Touch tracking for gizmo drag
        var activeGizmoAction by remember { mutableStateOf<GizmoAction?>(null) }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("composition_canvas")
                .pointerInput(selectedLayerId, currentScale, compLeft, compTop) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val selectedLayer = composition.layers.find { it.id == selectedLayerId }
                            if (selectedLayer != null) {
                                val eval = InterpolationEngine.evaluateLayerTransform(
                                    selectedLayer, composition.layers, currentTimeMs
                                )
                                val cx = compLeft + compRenderW / 2f + (eval.posX * currentScale)
                                val cy = compTop + compRenderH / 2f + (eval.posY * currentScale)
                                val rotHandleY = cy - ((eval.boundsHeight * eval.scaleY * currentScale) / 2f) - 35f

                                val distToRot = (offset - Offset(cx, rotHandleY)).getDistance()
                                if (distToRot < 40f) {
                                    activeGizmoAction = GizmoAction.ROTATE
                                    return@detectDragGestures
                                }

                                val halfW = (eval.boundsWidth * eval.scaleX * currentScale) / 2f
                                val halfH = (eval.boundsHeight * eval.scaleY * currentScale) / 2f
                                val isInside = offset.x in (cx - halfW - 20f)..(cx + halfW + 20f) &&
                                        offset.y in (cy - halfH - 20f)..(cy + halfH + 20f)

                                if (isInside) {
                                    activeGizmoAction = GizmoAction.TRANSLATE
                                } else {
                                    activeGizmoAction = null
                                }
                            } else {
                                activeGizmoAction = null
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val selectedId = selectedLayerId ?: return@detectDragGestures
                            when (activeGizmoAction) {
                                GizmoAction.TRANSLATE -> {
                                    val deltaX = dragAmount.x / currentScale
                                    val deltaY = dragAmount.y / currentScale
                                    onUpdateLayerTransform(selectedId, deltaX, deltaY, 0f, 0f)
                                }
                                GizmoAction.ROTATE -> {
                                    val rotDelta = dragAmount.x * 0.5f
                                    onUpdateLayerTransform(selectedId, 0f, 0f, 0f, rotDelta)
                                }
                                else -> {
                                    // Translate
                                    val deltaX = dragAmount.x / currentScale
                                    val deltaY = dragAmount.y / currentScale
                                    onUpdateLayerTransform(selectedId, deltaX, deltaY, 0f, 0f)
                                }
                            }
                        },
                        onDragEnd = {
                            activeGizmoAction = null
                        }
                    )
                }
        ) {
            // 1. Draw outer letterbox shadow and canvas frame
            drawRect(
                color = Color.Black.copy(alpha = 0.5f),
                size = size
            )

            // 2. Draw composition background or checkerboard
            if (showCheckerboard) {
                drawCheckerboard(compLeft, compTop, compRenderW, compRenderH)
            } else {
                drawRect(
                    color = Color(composition.backgroundColor),
                    topLeft = Offset(compLeft, compTop),
                    size = Size(compRenderW, compRenderH)
                )
            }

            // 3. Render Layers from bottom to top
            val soloLayers = composition.layers.filter { it.isSolo }
            val renderableLayers = if (soloLayers.isNotEmpty()) soloLayers else composition.layers

            // Check if any Adjustment Layer is active
            val adjustmentLayers = renderableLayers.filter { it.type == LayerType.ADJUSTMENT && it.isVisible && it.isActiveAt(currentTimeMs) }

            // Render content layers
            translate(left = compLeft + compRenderW / 2f, top = compTop + compRenderH / 2f) {
                scale(scale = currentScale, pivot = Offset.Zero) {
                    for (layer in renderableLayers.reversed()) { // bottom-to-top rendering
                        if (!layer.isVisible || !layer.isActiveAt(currentTimeMs)) continue
                        if (layer.type == LayerType.ADJUSTMENT) continue

                        val transform = InterpolationEngine.evaluateLayerTransform(
                            layer, composition.layers, currentTimeMs
                        )

                        translate(left = transform.posX, top = transform.posY) {
                            rotate(degrees = transform.rotation, pivot = Offset.Zero) {
                                scale(
                                    scaleX = transform.scaleX,
                                    scaleY = transform.scaleY,
                                    pivot = Offset.Zero
                                ) {
                                    renderLayerContent(layer, currentTimeMs, transform.opacity)
                                }
                            }
                        }
                    }

                    // Render Adjustment Layers FX overlay
                    for (adjLayer in adjustmentLayers) {
                        renderAdjustmentLayerFx(adjLayer, composition.width.toFloat(), composition.height.toFloat(), currentTimeMs)
                    }
                }
            }

            // 4. Draw Safe Area Guides if enabled
            if (showSafeGuides) {
                drawSafeMarginGuides(compLeft, compTop, compRenderW, compRenderH)
            }

            // 5. Draw Composition Boundary Border
            drawRect(
                color = AeCyanGlow.copy(alpha = 0.4f),
                topLeft = Offset(compLeft, compTop),
                size = Size(compRenderW, compRenderH),
                style = Stroke(width = 2.dp.toPx())
            )

            // 6. Draw Interactive Transform Gizmo for selected layer
            val selectedLayer = composition.layers.find { it.id == selectedLayerId }
            if (selectedLayer != null && selectedLayer.isVisible && selectedLayer.isActiveAt(currentTimeMs)) {
                val eval = InterpolationEngine.evaluateLayerTransform(
                    selectedLayer, composition.layers, currentTimeMs
                )
                val screenCx = compLeft + compRenderW / 2f + (eval.posX * currentScale)
                val screenCy = compTop + compRenderH / 2f + (eval.posY * currentScale)
                val gizmoW = eval.boundsWidth * eval.scaleX * currentScale
                val gizmoH = eval.boundsHeight * eval.scaleY * currentScale

                drawTransformGizmo(
                    centerX = screenCx,
                    centerY = screenCy,
                    width = gizmoW,
                    height = gizmoH,
                    rotation = eval.rotation
                )
            }
        }

        // Top-floating HUD Toolbar
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StudioSurfaceElevated.copy(alpha = 0.92f),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .testTag("viewport_hud_bar")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${composition.width}×${composition.height} • ${composition.fps}fps",
                    style = MaterialTheme.typography.labelSmall,
                    color = AeCyanGlow,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                IconButton(
                    onClick = { showSafeGuides = !showSafeGuides },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GridOn,
                        contentDescription = "Toggle Safe Margins",
                        tint = if (showSafeGuides) AeKeyframeGold else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = { showCheckerboard = !showCheckerboard },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AspectRatio,
                        contentDescription = "Toggle Transparency Grid",
                        tint = if (showCheckerboard) AeKeyframeGold else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = { manualZoom = if (manualZoom == 1f) 1.5f else 1f },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FitScreen,
                        contentDescription = "Fit Viewport Zoom",
                        tint = if (manualZoom != 1f) AeKeyframeGold else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private enum class GizmoAction {
    TRANSLATE,
    ROTATE
}

private fun DrawScope.drawCheckerboard(x: Float, y: Float, w: Float, h: Float) {
    val checkSize = 24f
    val cols = (w / checkSize).toInt() + 1
    val rows = (h / checkSize).toInt() + 1
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val color = if ((r + c) % 2 == 0) Color(0xFF1E212A) else Color(0xFF151820)
            val checkX = (x + c * checkSize).coerceAtMost(x + w)
            val checkY = (y + r * checkSize).coerceAtMost(y + h)
            val cw = min(checkSize, x + w - checkX)
            val ch = min(checkSize, y + h - checkY)
            if (cw > 0 && ch > 0) {
                drawRect(color = color, topLeft = Offset(checkX, checkY), size = Size(cw, ch))
            }
        }
    }
}

private fun DrawScope.drawSafeMarginGuides(compLeft: Float, compTop: Float, compW: Float, compH: Float) {
    // Action Safe (90%)
    val actionInsetX = compW * 0.05f
    val actionInsetY = compH * 0.05f
    drawRect(
        color = Color(0x6600E5FF),
        topLeft = Offset(compLeft + actionInsetX, compTop + actionInsetY),
        size = Size(compW - actionInsetX * 2f, compH - actionInsetY * 2f),
        style = Stroke(
            width = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        )
    )

    // Title Safe (80%)
    val titleInsetX = compW * 0.1f
    val titleInsetY = compH * 0.1f
    drawRect(
        color = Color(0x88FFD600),
        topLeft = Offset(compLeft + titleInsetX, compTop + titleInsetY),
        size = Size(compW - titleInsetX * 2f, compH - titleInsetY * 2f),
        style = Stroke(
            width = 1.2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
        )
    )

    // Center Crosshair
    val cx = compLeft + compW / 2f
    val cy = compTop + compH / 2f
    drawLine(Color(0x7700E5FF), Offset(cx - 24f, cy), Offset(cx + 24f, cy), strokeWidth = 1f)
    drawLine(Color(0x7700E5FF), Offset(cx, cy - 24f), Offset(cx, cy + 24f), strokeWidth = 1f)
}

private fun DrawScope.renderLayerContent(
    layer: Layer,
    timeMs: Long,
    opacity: Float
) {
    val alphaColorModifier: (Long) -> Color = { hex ->
        Color(hex).copy(alpha = (Color(hex).alpha * opacity).coerceIn(0f, 1f))
    }

    // Check for layer effects like Neon Glow
    val glowEffect = layer.effects.find { it.type == VfxType.NEON_GLOW && it.isEnabled }

    when (layer.type) {
        LayerType.SHAPE -> {
            val s = layer.shapeData ?: return
            val w = s.width
            val h = s.height
            val halfW = w / 2f
            val halfH = h / 2f

            val fillCol = alphaColorModifier(s.fillColor)
            val strokeCol = alphaColorModifier(s.strokeColor)

            // If glow is enabled, draw soft halo
            if (glowEffect != null) {
                val glowCol = Color(glowEffect.tintColorHex).copy(alpha = glowEffect.intensity * 0.35f * opacity)
                drawCircle(
                    color = glowCol,
                    radius = (maxOf(w, h) / 2f) + glowEffect.radiusOrSpread,
                    center = Offset.Zero
                )
            }

            when (s.kind) {
                ShapeKind.RECTANGLE -> {
                    if (s.fillColor != 0L) {
                        drawRect(fillCol, topLeft = Offset(-halfW, -halfH), size = Size(w, h))
                    }
                    if (s.strokeWidth > 0f) {
                        drawRect(strokeCol, topLeft = Offset(-halfW, -halfH), size = Size(w, h), style = Stroke(s.strokeWidth))
                    }
                }
                ShapeKind.ROUNDED_RECT -> {
                    val cr = CornerRadius(s.cornerRadius, s.cornerRadius)
                    if (s.fillColor != 0L) {
                        drawRoundRect(fillCol, topLeft = Offset(-halfW, -halfH), size = Size(w, h), cornerRadius = cr)
                    }
                    if (s.strokeWidth > 0f) {
                        drawRoundRect(strokeCol, topLeft = Offset(-halfW, -halfH), size = Size(w, h), cornerRadius = cr, style = Stroke(s.strokeWidth))
                    }
                }
                ShapeKind.CIRCLE -> {
                    val radius = min(halfW, halfH)
                    if (s.fillColor != 0L) {
                        drawCircle(fillCol, radius = radius, center = Offset.Zero)
                    }
                    if (s.strokeWidth > 0f) {
                        drawCircle(strokeCol, radius = radius, center = Offset.Zero, style = Stroke(s.strokeWidth))
                    }
                }
                ShapeKind.RING -> {
                    val outerR = min(halfW, halfH)
                    val innerR = outerR * 0.65f
                    // Draw outer dashed ring
                    drawCircle(
                        strokeCol,
                        radius = outerR,
                        center = Offset.Zero,
                        style = Stroke(s.strokeWidth, pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 16f), 0f))
                    )
                    // Draw inner ring
                    drawCircle(strokeCol.copy(alpha = strokeCol.alpha * 0.7f), radius = innerR, center = Offset.Zero, style = Stroke(s.strokeWidth * 0.7f))
                    // Draw 4 tick marks
                    for (i in 0 until 4) {
                        val angle = (i * 90) * Math.PI / 180.0
                        val p1 = Offset((cos(angle) * (innerR - 10f)).toFloat(), (sin(angle) * (innerR - 10f)).toFloat())
                        val p2 = Offset((cos(angle) * (outerR + 10f)).toFloat(), (sin(angle) * (outerR + 10f)).toFloat())
                        drawLine(strokeCol, p1, p2, strokeWidth = 2f)
                    }
                }
                ShapeKind.STAR -> {
                    val starPath = Path()
                    val points = s.starPoints.coerceIn(3, 16)
                    val outerR = min(halfW, halfH)
                    val innerR = outerR * s.innerRadiusRatio
                    val totalAngle = 2 * Math.PI
                    val step = totalAngle / (points * 2)

                    for (i in 0 until points * 2) {
                        val r = if (i % 2 == 0) outerR else innerR
                        val angle = i * step - Math.PI / 2
                        val px = (cos(angle) * r).toFloat()
                        val py = (sin(angle) * r).toFloat()
                        if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                    }
                    starPath.close()

                    if (s.fillColor != 0L) drawPath(starPath, fillCol)
                    if (s.strokeWidth > 0f) drawPath(starPath, strokeCol, style = Stroke(s.strokeWidth, cap = StrokeCap.Round))
                }
                ShapeKind.POLYGON -> {
                    val polyPath = Path()
                    val sides = 6
                    val r = min(halfW, halfH)
                    val step = 2 * Math.PI / sides
                    for (i in 0 until sides) {
                        val angle = i * step
                        val px = (cos(angle) * r).toFloat()
                        val py = (sin(angle) * r).toFloat()
                        if (i == 0) polyPath.moveTo(px, py) else polyPath.lineTo(px, py)
                    }
                    polyPath.close()
                    if (s.fillColor != 0L) drawPath(polyPath, fillCol)
                    if (s.strokeWidth > 0f) drawPath(polyPath, strokeCol, style = Stroke(s.strokeWidth))
                }
            }
        }

        LayerType.TEXT -> {
            val t = layer.textData ?: return
            val textState = InterpolationEngine.evaluateTextState(layer, timeMs)
            val subText = if (textState.visibleCharCount <= t.text.length) {
                t.text.substring(0, textState.visibleCharCount)
            } else t.text

            val textPaint = Paint().apply {
                color = android.graphics.Color.argb(
                    (opacity * 255).toInt().coerceIn(0, 255),
                    ((t.fontColor shr 16) and 0xFF).toInt(),
                    ((t.fontColor shr 8) and 0xFF).toInt(),
                    (t.fontColor and 0xFF).toInt()
                )
                textSize = t.fontSize * textState.bounceFactor
                isFakeBoldText = t.isBold
                letterSpacing = t.tracking / 20f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }

            // Glow pass
            if (glowEffect != null) {
                val glowPaint = Paint(textPaint).apply {
                    color = android.graphics.Color.argb(
                        ((glowEffect.intensity * opacity * 200).toInt()).coerceIn(0, 255),
                        ((glowEffect.tintColorHex shr 16) and 0xFF).toInt(),
                        ((glowEffect.tintColorHex shr 8) and 0xFF).toInt(),
                        (glowEffect.tintColorHex and 0xFF).toInt()
                    )
                    maskFilter = android.graphics.BlurMaskFilter(
                        glowEffect.radiusOrSpread,
                        android.graphics.BlurMaskFilter.Blur.NORMAL
                    )
                }
                drawContext.canvas.nativeCanvas.drawText(
                    subText,
                    textState.glitchOffsetPx,
                    textState.waveOffsetPx + (t.fontSize / 3f),
                    glowPaint
                )
            }

            drawContext.canvas.nativeCanvas.drawText(
                subText,
                textState.glitchOffsetPx,
                textState.waveOffsetPx + (t.fontSize / 3f),
                textPaint
            )
        }

        LayerType.SOLID -> {
            val s = layer.solidData ?: return
            val col = alphaColorModifier(s.color)
            drawRect(col, topLeft = Offset(-s.width / 2f, -s.height / 2f), size = Size(s.width, s.height))
        }

        LayerType.PARTICLE_EMITTER -> {
            val pData = layer.particleData ?: return
            val particles = ParticleSimulator.simulate(pData, timeMs, 600f, 600f)
            for (p in particles) {
                val pCol = Color(p.colorHex).copy(alpha = (p.alpha * opacity).coerceIn(0f, 1f))
                drawCircle(color = pCol, radius = p.size, center = Offset(p.x, p.y))
            }
        }

        LayerType.IMAGE -> {
            // Draw placeholder image block with logo glyph
            val img = layer.imageData ?: return
            val hw = img.width / 2f
            val hh = img.height / 2f
            drawRoundRect(
                color = Color(0x338B5CF6).copy(alpha = opacity * 0.5f),
                topLeft = Offset(-hw, -hh),
                size = Size(img.width, img.height),
                cornerRadius = CornerRadius(16f, 16f)
            )
            drawRoundRect(
                color = AeCyanGlow.copy(alpha = opacity),
                topLeft = Offset(-hw, -hh),
                size = Size(img.width, img.height),
                cornerRadius = CornerRadius(16f, 16f),
                style = Stroke(3f)
            )
        }

        LayerType.ADJUSTMENT -> {
            // Rendered separately
        }
    }
}

private fun DrawScope.renderAdjustmentLayerFx(
    adjLayer: Layer,
    compW: Float,
    compH: Float,
    timeMs: Long
) {
    for (fx in adjLayer.effects) {
        if (!fx.isEnabled) continue
        when (fx.type) {
            VfxType.CHROMATIC_ABERRATION -> {
                // Subtle RGB split lines
                val shift = fx.secondaryValue * fx.intensity
                drawLine(
                    color = Color.Cyan.copy(alpha = 0.25f * fx.intensity),
                    start = Offset(-compW / 2f - shift, 0f),
                    end = Offset(compW / 2f - shift, 0f),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color.Magenta.copy(alpha = 0.25f * fx.intensity),
                    start = Offset(-compW / 2f + shift, 0f),
                    end = Offset(compW / 2f + shift, 0f),
                    strokeWidth = 2f
                )
            }
            VfxType.VHS_SCANLINES -> {
                val lineSpacing = 16f
                val count = (compH / lineSpacing).toInt()
                val offsetPhase = (timeMs % 1000) / 1000f * lineSpacing
                for (i in 0 until count) {
                    val y = -compH / 2f + i * lineSpacing + offsetPhase
                    drawLine(
                        color = Color.Black.copy(alpha = 0.22f * fx.intensity),
                        start = Offset(-compW / 2f, y),
                        end = Offset(compW / 2f, y),
                        strokeWidth = 2f
                    )
                }
            }
            VfxType.DIGITAL_GLITCH -> {
                val glitchActive = (timeMs / 180) % 4 == 0L
                if (glitchActive) {
                    val sliceY = ((timeMs % 800) / 800f - 0.5f) * compH
                    drawRect(
                        color = Color(0x3300E5FF),
                        topLeft = Offset(-compW / 2f, sliceY),
                        size = Size(compW, 28f)
                    )
                }
            }
            else -> {}
        }
    }
}

private fun DrawScope.drawTransformGizmo(
    centerX: Float,
    centerY: Float,
    width: Float,
    height: Float,
    rotation: Float
) {
    val halfW = width / 2f
    val halfH = height / 2f

    rotate(degrees = rotation, pivot = Offset(centerX, centerY)) {
        // Bounding Box (After Effects Blue/Cyan selection box)
        drawRect(
            color = AeCyanGlow,
            topLeft = Offset(centerX - halfW, centerY - halfH),
            size = Size(width, height),
            style = Stroke(width = 1.8f)
        )

        // 4 Corner Handles (Square cyan boxes)
        val handleSize = 14f
        val halfHandle = handleSize / 2f

        val corners = listOf(
            Offset(centerX - halfW, centerY - halfH), // TL
            Offset(centerX + halfW, centerY - halfH), // TR
            Offset(centerX + halfW, centerY + halfH), // BR
            Offset(centerX - halfW, centerY + halfH)  // BL
        )

        for (corner in corners) {
            drawRect(
                color = Color.White,
                topLeft = Offset(corner.x - halfHandle, corner.y - halfHandle),
                size = Size(handleSize, handleSize)
            )
            drawRect(
                color = AeCyanGlow,
                topLeft = Offset(corner.x - halfHandle, corner.y - halfHandle),
                size = Size(handleSize, handleSize),
                style = Stroke(2f)
            )
        }

        // Center Anchor Point (Ae Circle Crosshair)
        drawCircle(color = AeKeyframeGold, radius = 6f, center = Offset(centerX, centerY))
        drawLine(AeKeyframeGold, Offset(centerX - 10f, centerY), Offset(centerX + 10f, centerY), strokeWidth = 2f)
        drawLine(AeKeyframeGold, Offset(centerX, centerY - 10f), Offset(centerX, centerY + 10f), strokeWidth = 2f)

        // Rotation Handle (Lollipop at top)
        val rotHandleY = centerY - halfH - 35f
        drawLine(AeCyanGlow, Offset(centerX, centerY - halfH), Offset(centerX, rotHandleY), strokeWidth = 1.5f)
        drawCircle(color = Color.White, radius = 8f, center = Offset(centerX, rotHandleY))
        drawCircle(color = AeCyanGlow, radius = 8f, center = Offset(centerX, rotHandleY), style = Stroke(2.5f))
    }
}
