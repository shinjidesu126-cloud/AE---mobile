package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Divider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimProperty
import com.example.model.Composition
import com.example.model.Keyframe
import com.example.model.Layer
import com.example.model.PropertyType
import com.example.ui.theme.AeCyanGlow
import com.example.ui.theme.AeKeyframeGold
import com.example.ui.theme.AePlayheadRed
import com.example.ui.theme.AePrimaryViolet
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceBorder
import com.example.ui.theme.StudioSurfaceElevated

@Composable
fun MultiTrackTimeline(
    composition: Composition,
    currentTimeMs: Long,
    selectedLayerId: String?,
    onSelectLayer: (String) -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onToggleSolo: (String) -> Unit,
    onToggleExpandLayer: (String) -> Unit,
    onSlipLayer: (String, Long) -> Unit,
    onSelectKeyframe: (layerId: String, propertyType: PropertyType, keyframe: Keyframe) -> Unit,
    modifier: Modifier = Modifier
) {
    // Pixels per second for horizontal ruler
    val pxPerSec = 140.dp
    val totalWidth = pxPerSec * (composition.durationMs / 1000f)
    val headerWidth = 140.dp

    val hScrollState = rememberScrollState()

    Surface(
        color = StudioBg,
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_track_timeline")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Timeline Ruler Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(StudioSurfaceElevated)
            ) {
                // Header spacer / track count badge
                Box(
                    modifier = Modifier
                        .width(headerWidth)
                        .fillMaxHeight()
                        .background(StudioSurface)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "LAYERS (${composition.layers.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = Color.Gray
                    )
                }

                // Ruler Scrub Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .horizontalScroll(hScrollState)
                ) {
                    Box(
                        modifier = Modifier
                            .width(totalWidth)
                            .fillMaxHeight()
                            .pointerInput(composition.durationMs) {
                                detectTapGestures { offset ->
                                    val progress = (offset.x / size.width).coerceIn(0f, 1f)
                                    val targetMs = (progress * composition.durationMs).toLong()
                                    onSeekTo(targetMs)
                                }
                            }
                            .pointerInput(composition.durationMs) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val progress = (change.position.x / size.width).coerceIn(0f, 1f)
                                    val targetMs = (progress * composition.durationMs).toLong()
                                    onSeekTo(targetMs)
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val durationSec = (composition.durationMs / 1000f).toInt()
                            val secPx = size.width / (composition.durationMs / 1000f)

                            for (sec in 0..durationSec) {
                                val x = sec * secPx
                                // Main second tick
                                drawLine(
                                    color = Color.LightGray.copy(alpha = 0.6f),
                                    start = Offset(x, 14f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1.5f
                                )

                                // Sub frame ticks
                                for (sub in 1..3) {
                                    val subX = x + (secPx / 4f) * sub
                                    if (subX < size.width) {
                                        drawLine(
                                            color = Color.Gray.copy(alpha = 0.3f),
                                            start = Offset(subX, 22f),
                                            end = Offset(subX, size.height),
                                            strokeWidth = 1f
                                        )
                                    }
                                }
                            }
                        }

                        // Time Labels
                        val durationSec = (composition.durationMs / 1000f).toInt()
                        for (sec in 0..durationSec) {
                            val fraction = sec.toFloat() / (composition.durationMs / 1000f)
                            Text(
                                text = "${sec}s",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = Color.LightGray,
                                modifier = Modifier
                                    .offset(x = totalWidth * fraction + 4.dp, y = 2.dp)
                            )
                        }

                        // Red Playhead Pointer on Ruler
                        val playheadFraction = (currentTimeMs.toFloat() / composition.durationMs).coerceIn(0f, 1f)
                        Canvas(
                            modifier = Modifier
                                .offset(x = totalWidth * playheadFraction - 6.dp, y = 0.dp)
                                .size(12.dp, 32.dp)
                        ) {
                            val playheadPath = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width, size.height * 0.6f)
                                lineTo(size.width / 2f, size.height)
                                lineTo(0f, size.height * 0.6f)
                                close()
                            }
                            drawPath(playheadPath, color = AePlayheadRed)
                        }
                    }
                }
            }

            // Divider under ruler
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(StudioSurfaceBorder)
            )

            // Tracks List Row & Canvas Overlay
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(composition.layers, key = { it.id }) { layer ->
                        LayerTrackRow(
                            layer = layer,
                            compositionDurationMs = composition.durationMs,
                            totalWidth = totalWidth,
                            headerWidth = headerWidth,
                            hScrollState = hScrollState,
                            isSelected = layer.id == selectedLayerId,
                            onSelectLayer = { onSelectLayer(layer.id) },
                            onToggleVisibility = { onToggleVisibility(layer.id) },
                            onToggleLock = { onToggleLock(layer.id) },
                            onToggleSolo = { onToggleSolo(layer.id) },
                            onToggleExpand = { onToggleExpandLayer(layer.id) },
                            onSlipLayer = { deltaMs -> onSlipLayer(layer.id, deltaMs) },
                            onSelectKeyframe = { prop, kf -> onSelectKeyframe(layer.id, prop, kf) }
                        )

                        // Divider between layers
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(StudioSurfaceBorder.copy(alpha = 0.5f))
                        )
                    }
                }

                // Global Vertical Red Playhead Line extending across all tracks
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = headerWidth)
                        .horizontalScroll(hScrollState)
                ) {
                    Box(modifier = Modifier.width(totalWidth).fillMaxHeight()) {
                        val playheadFraction = (currentTimeMs.toFloat() / composition.durationMs).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .offset(x = totalWidth * playheadFraction)
                                .width(1.5.dp)
                                .fillMaxHeight()
                                .background(AePlayheadRed)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LayerTrackRow(
    layer: Layer,
    compositionDurationMs: Long,
    totalWidth: androidx.compose.ui.unit.Dp,
    headerWidth: androidx.compose.ui.unit.Dp,
    hScrollState: androidx.compose.foundation.ScrollState,
    isSelected: Boolean,
    onSelectLayer: () -> Unit,
    onToggleVisibility: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleSolo: () -> Unit,
    onToggleExpand: () -> Unit,
    onSlipLayer: (Long) -> Unit,
    onSelectKeyframe: (PropertyType, Keyframe) -> Unit
) {
    val rowBg = if (isSelected) StudioSurfaceElevated else StudioSurface

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .testTag("layer_track_${layer.id}")
    ) {
        // Main layer row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Header Controls
            Row(
                modifier = Modifier
                    .width(headerWidth)
                    .fillMaxHeight()
                    .clickable { onSelectLayer() }
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Expand keyframe chevron
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.size(22.dp)
                ) {
                    Icon(
                        imageVector = if (layer.isExpandedInTimeline) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                        contentDescription = "Expand Keyframes",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Color Tag Pill
                Box(
                    modifier = Modifier
                        .size(8.dp, 24.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(layer.colorTag.hex))
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Short Badge (e.g. T, ◆, FX)
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(layer.colorTag.hex).copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = layer.type.shortBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(layer.colorTag.hex)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Layer Name
                Text(
                    text = layer.name,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                    color = if (isSelected) Color.White else Color.LightGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Quick Eye Visibility toggle
                IconButton(
                    onClick = onToggleVisibility,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (layer.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle Visibility",
                        tint = if (layer.isVisible) Color.White else Color.DarkGray,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Solo toggle (★)
                IconButton(
                    onClick = onToggleSolo,
                    modifier = Modifier.size(22.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Toggle Solo",
                        tint = if (layer.isSolo) AeKeyframeGold else Color.DarkGray,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            // Right: Horizontal Timeline Track Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .horizontalScroll(hScrollState)
            ) {
                Box(
                    modifier = Modifier
                        .width(totalWidth)
                        .fillMaxHeight()
                ) {
                    val startFraction = (layer.startTimeMs.toFloat() / compositionDurationMs).coerceIn(0f, 1f)
                    val durationFraction = (layer.durationMs.toFloat() / compositionDurationMs).coerceIn(0.01f, 1f)
                    val barWidth = totalWidth * durationFraction
                    val barOffset = totalWidth * startFraction

                    // Layer Span Bar
                    Box(
                        modifier = Modifier
                            .offset(x = barOffset)
                            .width(barWidth)
                            .height(28.dp)
                            .align(Alignment.CenterStart)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(layer.colorTag.hex).copy(alpha = if (isSelected) 0.85f else 0.55f))
                            .pointerInput(layer.id) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val deltaMs = ((dragAmount.x / totalWidth.toPx()) * compositionDurationMs).toLong()
                                    onSlipLayer(deltaMs)
                                }
                            }
                            .clickable { onSelectLayer() }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = layer.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Subtrack: Expanded Keyframe Rows
        if (layer.isExpandedInTimeline) {
            val keyframeProperties = listOf(
                layer.transform.posX,
                layer.transform.posY,
                layer.transform.scaleX,
                layer.transform.rotation,
                layer.transform.opacity
            )

            for (prop in keyframeProperties) {
                if (prop.keyframes.isNotEmpty() || isSelected) {
                    KeyframePropertyRow(
                        prop = prop,
                        layerStartTime = layer.startTimeMs,
                        compositionDurationMs = compositionDurationMs,
                        totalWidth = totalWidth,
                        headerWidth = headerWidth,
                        hScrollState = hScrollState,
                        onSelectKeyframe = { kf -> onSelectKeyframe(prop.type, kf) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyframePropertyRow(
    prop: AnimProperty,
    layerStartTime: Long,
    compositionDurationMs: Long,
    totalWidth: androidx.compose.ui.unit.Dp,
    headerWidth: androidx.compose.ui.unit.Dp,
    hScrollState: androidx.compose.foundation.ScrollState,
    onSelectKeyframe: (Keyframe) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(StudioBg.copy(alpha = 0.5f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left property label
        Box(
            modifier = Modifier
                .width(headerWidth)
                .fillMaxHeight()
                .padding(start = 24.dp, end = 4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = prop.type.displayName,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (prop.keyframes.isNotEmpty()) AeKeyframeGold else Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Right track with Keyframe Diamond Markers (◆)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .horizontalScroll(hScrollState)
        ) {
            Box(
                modifier = Modifier
                    .width(totalWidth)
                    .fillMaxHeight()
            ) {
                for (kf in prop.keyframes) {
                    val kfFraction = (kf.timeMs.toFloat() / compositionDurationMs).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .offset(x = totalWidth * kfFraction - 7.dp)
                            .size(14.dp)
                            .align(Alignment.CenterStart)
                            .clickable { onSelectKeyframe(kf) },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val diamond = Path().apply {
                                moveTo(size.width / 2f, 0f)
                                lineTo(size.width, size.height / 2f)
                                lineTo(size.width / 2f, size.height)
                                lineTo(0f, size.height / 2f)
                                close()
                            }
                            drawPath(diamond, color = AeKeyframeGold)
                            drawPath(diamond, color = Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(1.2f))
                        }
                    }
                }
            }
        }
    }
}
