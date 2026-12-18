package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimProperty
import com.example.model.EasingType
import com.example.model.Keyframe
import com.example.model.Layer
import com.example.model.LayerBlendMode
import com.example.model.LayerType
import com.example.model.ParticleData
import com.example.model.ParticleType
import com.example.model.PropertyType
import com.example.model.ShapeData
import com.example.model.ShapeKind
import com.example.model.TextAnimatorPreset
import com.example.model.TextData
import com.example.model.VfxEffectInstance
import com.example.model.VfxType
import com.example.ui.theme.AeCyanGlow
import com.example.ui.theme.AeKeyframeGold
import com.example.ui.theme.AePlayheadRed
import com.example.ui.theme.AePrimaryViolet
import com.example.ui.theme.AePrimaryVioletBright
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceBorder
import com.example.ui.theme.StudioSurfaceElevated

enum class InspectorTab(val title: String) {
    TRANSFORM("Transform"),
    CONTENT("Content"),
    EFFECTS("VFX Effects"),
    GRAPH("Graph Editor")
}

@Composable
fun InspectorPanel(
    layer: Layer?,
    currentTimeMs: Long,
    activeTab: InspectorTab,
    onTabSelected: (InspectorTab) -> Unit,
    onUpdateProperty: (PropertyType, Float, Boolean) -> Unit,
    onToggleStopwatch: (PropertyType) -> Unit,
    onUpdateLayerBlendMode: (LayerBlendMode) -> Unit,
    onUpdateShapeData: (ShapeData) -> Unit,
    onUpdateTextData: (TextData) -> Unit,
    onUpdateParticleData: (ParticleData) -> Unit,
    onAddEffect: (VfxType) -> Unit,
    onUpdateEffect: (VfxEffectInstance) -> Unit,
    onRemoveEffect: (String) -> Unit,
    onUpdateKeyframeEasing: (PropertyType, EasingType) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StudioSurface,
        tonalElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("inspector_panel_root")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Inspector Tabs Header
            TabRow(
                selectedTabIndex = activeTab.ordinal,
                containerColor = StudioSurfaceElevated,
                contentColor = AeCyanGlow,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[activeTab.ordinal]),
                        color = AeCyanGlow,
                        height = 3.dp
                    )
                }
            ) {
                InspectorTab.values().forEach { tab ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { onTabSelected(tab) },
                        text = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (activeTab == tab) AeCyanGlow else Color.Gray
                            )
                        },
                        modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                    )
                }
            }

            if (layer == null) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Select a layer in timeline to inspect properties",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                return@Surface
            }

            // Tab Content
            when (activeTab) {
                InspectorTab.TRANSFORM -> {
                    TransformTabContent(
                        layer = layer,
                        currentTimeMs = currentTimeMs,
                        onUpdateProperty = onUpdateProperty,
                        onToggleStopwatch = onToggleStopwatch,
                        onUpdateLayerBlendMode = onUpdateLayerBlendMode
                    )
                }
                InspectorTab.CONTENT -> {
                    ContentTabContent(
                        layer = layer,
                        onUpdateShapeData = onUpdateShapeData,
                        onUpdateTextData = onUpdateTextData,
                        onUpdateParticleData = onUpdateParticleData
                    )
                }
                InspectorTab.EFFECTS -> {
                    EffectsTabContent(
                        layer = layer,
                        onAddEffect = onAddEffect,
                        onUpdateEffect = onUpdateEffect,
                        onRemoveEffect = onRemoveEffect
                    )
                }
                InspectorTab.GRAPH -> {
                    GraphEditorTabContent(
                        layer = layer,
                        currentTimeMs = currentTimeMs,
                        onUpdateKeyframeEasing = onUpdateKeyframeEasing
                    )
                }
            }
        }
    }
}

@Composable
private fun TransformTabContent(
    layer: Layer,
    currentTimeMs: Long,
    onUpdateProperty: (PropertyType, Float, Boolean) -> Unit,
    onToggleStopwatch: (PropertyType) -> Unit,
    onUpdateLayerBlendMode: (LayerBlendMode) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Blend Mode Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Blending Mode",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.LightGray
                )
                var expanded by remember { mutableStateOf(false) }
                Box {
                    ElevatedButton(
                        onClick = { expanded = true },
                        colors = ButtonDefaults.elevatedButtonColors(containerColor = StudioSurfaceElevated),
                        modifier = Modifier.testTag("dropdown_blend_mode")
                    ) {
                        Text(layer.blendMode.displayName, color = AeCyanGlow, style = MaterialTheme.typography.labelSmall)
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        LayerBlendMode.values().forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.displayName) },
                                onClick = {
                                    onUpdateLayerBlendMode(mode)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Position X & Y
        item {
            ScrubPropertyRow(
                label = "Position X",
                property = layer.transform.posX,
                currentTimeMs = currentTimeMs,
                minVal = -500f,
                maxVal = 500f,
                unit = "px",
                onValueChange = { onUpdateProperty(PropertyType.POSITION_X, it, false) },
                onToggleStopwatch = { onToggleStopwatch(PropertyType.POSITION_X) }
            )
        }
        item {
            ScrubPropertyRow(
                label = "Position Y",
                property = layer.transform.posY,
                currentTimeMs = currentTimeMs,
                minVal = -500f,
                maxVal = 500f,
                unit = "px",
                onValueChange = { onUpdateProperty(PropertyType.POSITION_Y, it, false) },
                onToggleStopwatch = { onToggleStopwatch(PropertyType.POSITION_Y) }
            )
        }

        // Scale X & Y
        item {
            ScrubPropertyRow(
                label = "Scale (Uniform)",
                property = layer.transform.scaleX,
                currentTimeMs = currentTimeMs,
                minVal = 0f,
                maxVal = 300f,
                unit = "%",
                onValueChange = {
                    onUpdateProperty(PropertyType.SCALE_X, it, false)
                    onUpdateProperty(PropertyType.SCALE_Y, it, false)
                },
                onToggleStopwatch = { onToggleStopwatch(PropertyType.SCALE_X) }
            )
        }

        // Rotation
        item {
            ScrubPropertyRow(
                label = "Rotation",
                property = layer.transform.rotation,
                currentTimeMs = currentTimeMs,
                minVal = -360f,
                maxVal = 360f,
                unit = "°",
                onValueChange = { onUpdateProperty(PropertyType.ROTATION, it, false) },
                onToggleStopwatch = { onToggleStopwatch(PropertyType.ROTATION) }
            )
        }

        // Opacity
        item {
            ScrubPropertyRow(
                label = "Opacity",
                property = layer.transform.opacity,
                currentTimeMs = currentTimeMs,
                minVal = 0f,
                maxVal = 100f,
                unit = "%",
                onValueChange = { onUpdateProperty(PropertyType.OPACITY, it, false) },
                onToggleStopwatch = { onToggleStopwatch(PropertyType.OPACITY) }
            )
        }
    }
}

@Composable
private fun ScrubPropertyRow(
    label: String,
    property: AnimProperty,
    currentTimeMs: Long,
    minVal: Float,
    maxVal: Float,
    unit: String,
    onValueChange: (Float) -> Unit,
    onToggleStopwatch: () -> Unit
) {
    val currentVal = property.getValueAt(currentTimeMs)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(StudioSurfaceElevated)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Ae Stopwatch icon toggle
                IconButton(
                    onClick = onToggleStopwatch,
                    modifier = Modifier.size(28.dp).testTag("stopwatch_${property.type.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Toggle Keyframe Stopwatch",
                        tint = if (property.isKeyframed) AeKeyframeGold else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.LightGray
                )
            }

            Text(
                text = "${currentVal.toInt()} $unit",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                ),
                color = if (property.isKeyframed) AeKeyframeGold else AeCyanGlow
            )
        }

        Slider(
            value = currentVal.coerceIn(minVal, maxVal),
            onValueChange = onValueChange,
            valueRange = minVal..maxVal,
            colors = SliderDefaults.colors(
                thumbColor = if (property.isKeyframed) AeKeyframeGold else AeCyanGlow,
                activeTrackColor = if (property.isKeyframed) AeKeyframeGold else AeCyanGlow,
                inactiveTrackColor = Color.DarkGray
            ),
            modifier = Modifier.height(24.dp)
        )
    }
}

@Composable
private fun ContentTabContent(
    layer: Layer,
    onUpdateShapeData: (ShapeData) -> Unit,
    onUpdateTextData: (TextData) -> Unit,
    onUpdateParticleData: (ParticleData) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (layer.type) {
            LayerType.TEXT -> {
                val t = layer.textData ?: return@LazyColumn
                item {
                    OutlinedTextField(
                        value = t.text,
                        onValueChange = { onUpdateTextData(t.copy(text = it)) },
                        label = { Text("Text Content") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AeCyanGlow,
                            unfocusedBorderColor = StudioSurfaceBorder
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("input_text_content")
                    )
                }
                item {
                    Text("Font Size: ${t.fontSize.toInt()}sp", color = Color.LightGray)
                    Slider(
                        value = t.fontSize,
                        onValueChange = { onUpdateTextData(t.copy(fontSize = it)) },
                        valueRange = 16f..120f
                    )
                }
                item {
                    Text("Letter Spacing (Tracking): ${t.tracking.toInt()}", color = Color.LightGray)
                    Slider(
                        value = t.tracking,
                        onValueChange = { onUpdateTextData(t.copy(tracking = it)) },
                        valueRange = 0f..20f
                    )
                }
                item {
                    Text("Text Animator Preset", color = Color.LightGray)
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        ElevatedButton(onClick = { expanded = true }) {
                            Text(t.animatorPreset.displayName, color = AeCyanGlow)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            TextAnimatorPreset.values().forEach { preset ->
                                DropdownMenuItem(
                                    text = { Text(preset.displayName) },
                                    onClick = {
                                        onUpdateTextData(t.copy(animatorPreset = preset))
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            LayerType.SHAPE -> {
                val s = layer.shapeData ?: return@LazyColumn
                item {
                    Text("Shape Kind", color = Color.LightGray)
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        ElevatedButton(onClick = { expanded = true }) {
                            Text(s.kind.displayName, color = AeCyanGlow)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            ShapeKind.values().forEach { kind ->
                                DropdownMenuItem(
                                    text = { Text(kind.displayName) },
                                    onClick = {
                                        onUpdateShapeData(s.copy(kind = kind))
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                item {
                    Text("Stroke Width: ${s.strokeWidth.toInt()}px", color = Color.LightGray)
                    Slider(
                        value = s.strokeWidth,
                        onValueChange = { onUpdateShapeData(s.copy(strokeWidth = it)) },
                        valueRange = 0f..20f
                    )
                }
                item {
                    Text("Corner Radius: ${s.cornerRadius.toInt()}dp", color = Color.LightGray)
                    Slider(
                        value = s.cornerRadius,
                        onValueChange = { onUpdateShapeData(s.copy(cornerRadius = it)) },
                        valueRange = 0f..60f
                    )
                }
                if (s.kind == ShapeKind.STAR) {
                    item {
                        Text("Star Points: ${s.starPoints}", color = Color.LightGray)
                        Slider(
                            value = s.starPoints.toFloat(),
                            onValueChange = { onUpdateShapeData(s.copy(starPoints = it.toInt())) },
                            valueRange = 3f..12f,
                            steps = 8
                        )
                    }
                }
            }

            LayerType.PARTICLE_EMITTER -> {
                val p = layer.particleData ?: return@LazyColumn
                item {
                    Text("Emitter Style", color = Color.LightGray)
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        ElevatedButton(onClick = { expanded = true }) {
                            Text(p.type.displayName, color = AeCyanGlow)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            ParticleType.values().forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.displayName) },
                                    onClick = {
                                        onUpdateParticleData(p.copy(type = type))
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                item {
                    Text("Particle Count: ${p.count}", color = Color.LightGray)
                    Slider(
                        value = p.count.toFloat(),
                        onValueChange = { onUpdateParticleData(p.copy(count = it.toInt())) },
                        valueRange = 10f..100f
                    )
                }
                item {
                    Text("Emission Speed: ${String.format("%.1f", p.speed)}x", color = Color.LightGray)
                    Slider(
                        value = p.speed,
                        onValueChange = { onUpdateParticleData(p.copy(speed = it)) },
                        valueRange = 0.2f..3.0f
                    )
                }
            }

            else -> {
                item {
                    Text("No custom content parameters for this layer type.", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun EffectsTabContent(
    layer: Layer,
    onAddEffect: (VfxType) -> Unit,
    onUpdateEffect: (VfxEffectInstance) -> Unit,
    onRemoveEffect: (String) -> Unit
) {
    var showAddEffectMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Applied Effects (${layer.effects.size})",
                style = MaterialTheme.typography.titleSmall,
                color = AeCyanGlow
            )
            Box {
                ElevatedButton(
                    onClick = { showAddEffectMenu = true },
                    colors = ButtonDefaults.elevatedButtonColors(containerColor = AePrimaryViolet),
                    modifier = Modifier.testTag("btn_add_vfx_effect")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add VFX", color = Color.White)
                }
                DropdownMenu(
                    expanded = showAddEffectMenu,
                    onDismissRequest = { showAddEffectMenu = false }
                ) {
                    VfxType.values().forEach { vfx ->
                        DropdownMenuItem(
                            text = { Text("${vfx.displayName} (${vfx.category})") },
                            onClick = {
                                onAddEffect(vfx)
                                showAddEffectMenu = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (layer.effects.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No effects applied yet.\nTap 'Add VFX' to add Glow, Chromatic Aberration, Scanlines, etc.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(layer.effects, key = { it.id }) { effect ->
                    VfxEffectCard(
                        effect = effect,
                        onUpdate = onUpdateEffect,
                        onRemove = { onRemoveEffect(effect.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VfxEffectCard(
    effect: VfxEffectInstance,
    onUpdate: (VfxEffectInstance) -> Unit,
    onRemove: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(StudioSurfaceElevated)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = effect.isEnabled,
                    onCheckedChange = { onUpdate(effect.copy(isEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = AeCyanGlow),
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = effect.type.displayName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (effect.isEnabled) Color.White else Color.Gray
                )
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Effect", tint = AePlayheadRed, modifier = Modifier.size(16.dp))
            }
        }

        if (effect.isEnabled) {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Intensity: ${(effect.intensity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
            Slider(
                value = effect.intensity,
                onValueChange = { onUpdate(effect.copy(intensity = it)) },
                valueRange = 0f..1f,
                modifier = Modifier.height(20.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text("Radius / Spread: ${effect.radiusOrSpread.toInt()}", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
            Slider(
                value = effect.radiusOrSpread,
                onValueChange = { onUpdate(effect.copy(radiusOrSpread = it)) },
                valueRange = 5f..80f,
                modifier = Modifier.height(20.dp)
            )
        }
    }
}

@Composable
private fun GraphEditorTabContent(
    layer: Layer,
    currentTimeMs: Long,
    onUpdateKeyframeEasing: (PropertyType, EasingType) -> Unit
) {
    var selectedPropertyType by remember { mutableStateOf(PropertyType.SCALE_X) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Keyframe Velocity & Curve Editor",
                style = MaterialTheme.typography.titleSmall,
                color = AeKeyframeGold
            )

            var propMenuExpanded by remember { mutableStateOf(false) }
            Box {
                ElevatedButton(
                    onClick = { propMenuExpanded = true },
                    colors = ButtonDefaults.elevatedButtonColors(containerColor = StudioSurfaceElevated)
                ) {
                    Text(selectedPropertyType.displayName, color = AeCyanGlow, style = MaterialTheme.typography.labelSmall)
                }
                DropdownMenu(expanded = propMenuExpanded, onDismissRequest = { propMenuExpanded = false }) {
                    PropertyType.values().forEach { pt ->
                        DropdownMenuItem(
                            text = { Text(pt.displayName) },
                            onClick = {
                                selectedPropertyType = pt
                                propMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Visual Bezier Speed Curve Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(StudioBg)
                .border(1.dp, StudioSurfaceBorder, RoundedCornerShape(8.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                // Draw grid lines
                for (i in 0..4) {
                    val y = size.height * (i / 4f)
                    drawLine(Color(0x22FFFFFF), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                }

                // Smooth S-Curve simulation
                val curvePath = Path().apply {
                    moveTo(0f, size.height)
                    cubicTo(
                        size.width * 0.33f, size.height,
                        size.width * 0.67f, 0f,
                        size.width, 0f
                    )
                }
                drawPath(curvePath, color = AeCyanGlow, style = Stroke(width = 3f))

                // Draw tangent handles
                drawCircle(color = AeKeyframeGold, radius = 5f, center = Offset(size.width * 0.33f, size.height))
                drawCircle(color = AeKeyframeGold, radius = 5f, center = Offset(size.width * 0.67f, 0f))
            }

            Text(
                text = "Speed Graph / Value Velocity",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.Gray,
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Quick Easing Presets (After Effects)",
            style = MaterialTheme.typography.labelMedium,
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EasingType.values().take(3).forEach { easing ->
                ElevatedButton(
                    onClick = { onUpdateKeyframeEasing(selectedPropertyType, easing) },
                    colors = ButtonDefaults.elevatedButtonColors(containerColor = StudioSurfaceElevated),
                    modifier = Modifier.weight(1f).testTag("ease_${easing.name.lowercase()}")
                ) {
                    Text("${easing.displayName} (${easing.shortcut})", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EasingType.values().drop(3).forEach { easing ->
                ElevatedButton(
                    onClick = { onUpdateKeyframeEasing(selectedPropertyType, easing) },
                    colors = ButtonDefaults.elevatedButtonColors(containerColor = StudioSurfaceElevated),
                    modifier = Modifier.weight(1f).testTag("ease_${easing.name.lowercase()}")
                ) {
                    Text("${easing.displayName} (${easing.shortcut})", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White)
                }
            }
        }
    }
}
