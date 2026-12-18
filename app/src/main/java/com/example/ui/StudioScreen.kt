package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AddLayerDialog
import com.example.ui.components.CanvasViewport
import com.example.ui.components.InspectorPanel
import com.example.ui.components.InspectorTab
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.RenderExportDialog
import com.example.ui.components.TemplatesDialog
import com.example.ui.components.TimelineBar
import com.example.ui.theme.AeCyanGlow
import com.example.ui.theme.AeKeyframeGold
import com.example.ui.theme.AePlayheadRed
import com.example.ui.theme.AePrimaryViolet
import com.example.ui.theme.AePrimaryVioletBright
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceBorder
import com.example.ui.theme.StudioSurfaceElevated
import com.example.viewmodel.StudioViewModel

enum class BottomDeckView {
    TIMELINE,
    INSPECTOR
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    viewModel: StudioViewModel = viewModel()
) {
    val composition by viewModel.composition.collectAsState()
    val currentTimeMs by viewModel.currentTimeMs.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isLooping by viewModel.isLooping.collectAsState()
    val selectedLayerId by viewModel.selectedLayerId.collectAsState()
    val activeInspectorTab by viewModel.activeInspectorTab.collectAsState()

    val showAddLayerDialog by viewModel.showAddLayerDialog.collectAsState()
    val showTemplatesDialog by viewModel.showTemplatesDialog.collectAsState()
    val showRenderExportDialog by viewModel.showRenderExportDialog.collectAsState()

    var bottomDeckView by remember { mutableStateOf(BottomDeckView.TIMELINE) }

    val selectedLayer = composition.layers.find { it.id == selectedLayerId }

    Scaffold(
        containerColor = StudioBg,
        topBar = {
            StudioTopBar(
                compName = composition.name,
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onOpenTemplates = { viewModel.setShowTemplatesDialog(true) },
                onAddLayer = { viewModel.setShowAddLayerDialog(true) },
                onOpenExport = { viewModel.setShowRenderExportDialog(true) }
            )
        },
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("studio_screen_root")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Top Section: Canvas Viewport (Dynamic Monitor)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.05f)
            ) {
                CanvasViewport(
                    composition = composition,
                    currentTimeMs = currentTimeMs,
                    selectedLayerId = selectedLayerId,
                    onSelectLayer = { viewModel.selectLayer(it) },
                    onUpdateLayerTransform = { id, dx, dy, sd, rd ->
                        viewModel.updateLayerTransform(id, dx, dy, sd, rd)
                    }
                )
            }

            // 2. Middle Section: Timeline Transport & Keyframe Controls
            TimelineBar(
                composition = composition,
                currentTimeMs = currentTimeMs,
                isPlaying = isPlaying,
                isLooping = isLooping,
                hasSelectedLayer = selectedLayerId != null,
                onTogglePlay = { viewModel.togglePlay() },
                onStepFrame = { viewModel.stepFrame(it) },
                onSeekTo = { viewModel.seekTo(it) },
                onToggleLoop = { viewModel.toggleLoop() },
                onAddKeyframe = { viewModel.addKeyframeAtPlayhead() },
                onDuplicateLayer = { viewModel.duplicateLayer() },
                onDeleteLayer = { viewModel.deleteLayer() }
            )

            // 3. Deck Mode Toggle (Timeline vs Inspector)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .background(StudioSurfaceElevated)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Deck switch pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(StudioBg)
                        .padding(2.dp)
                ) {
                    DeckTabButton(
                        title = "Timeline",
                        icon = Icons.Default.Layers,
                        isSelected = bottomDeckView == BottomDeckView.TIMELINE,
                        onClick = { bottomDeckView = BottomDeckView.TIMELINE },
                        tag = "btn_switch_timeline"
                    )
                    DeckTabButton(
                        title = "Inspector",
                        icon = Icons.Default.Tune,
                        isSelected = bottomDeckView == BottomDeckView.INSPECTOR,
                        onClick = { bottomDeckView = BottomDeckView.INSPECTOR },
                        tag = "btn_switch_inspector"
                    )
                }

                // Selected layer name pill
                if (selectedLayer != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioSurface)
                            .clickable { bottomDeckView = BottomDeckView.INSPECTOR }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(selectedLayer.colorTag.hex))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedLayer.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 4. Bottom Deck: Either MultiTrack Timeline or Property/VFX Inspector
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.95f)
            ) {
                if (bottomDeckView == BottomDeckView.TIMELINE) {
                    MultiTrackTimeline(
                        composition = composition,
                        currentTimeMs = currentTimeMs,
                        selectedLayerId = selectedLayerId,
                        onSelectLayer = {
                            viewModel.selectLayer(it)
                        },
                        onSeekTo = { viewModel.seekTo(it) },
                        onToggleVisibility = { viewModel.toggleLayerVisibility(it) },
                        onToggleLock = { viewModel.toggleLayerLock(it) },
                        onToggleSolo = { viewModel.toggleLayerSolo(it) },
                        onToggleExpandLayer = { viewModel.toggleExpandLayer(it) },
                        onSlipLayer = { id, delta -> viewModel.slipLayer(id, delta) },
                        onSelectKeyframe = { _, prop, _ ->
                            viewModel.setInspectorTab(InspectorTab.GRAPH)
                            bottomDeckView = BottomDeckView.INSPECTOR
                        }
                    )
                } else {
                    InspectorPanel(
                        layer = selectedLayer,
                        currentTimeMs = currentTimeMs,
                        activeTab = activeInspectorTab,
                        onTabSelected = { viewModel.setInspectorTab(it) },
                        onUpdateProperty = { prop, valDelta, hist ->
                            viewModel.updateProperty(prop, valDelta, hist)
                        },
                        onToggleStopwatch = { viewModel.toggleStopwatch(it) },
                        onUpdateLayerBlendMode = { viewModel.updateLayerBlendMode(it) },
                        onUpdateShapeData = { viewModel.updateShapeData(it) },
                        onUpdateTextData = { viewModel.updateTextData(it) },
                        onUpdateParticleData = { viewModel.updateParticleData(it) },
                        onAddEffect = { viewModel.addEffect(it) },
                        onUpdateEffect = { viewModel.updateEffect(it) },
                        onRemoveEffect = { viewModel.removeEffect(it) },
                        onUpdateKeyframeEasing = { prop, ease ->
                            viewModel.updateKeyframeEasing(prop, ease)
                        }
                    )
                }
            }
        }
    }

    // Modal Dialogs
    if (showAddLayerDialog) {
        AddLayerDialog(
            onDismiss = { viewModel.setShowAddLayerDialog(false) },
            onAddLayer = { viewModel.addLayer(it) }
        )
    }

    if (showTemplatesDialog) {
        TemplatesDialog(
            onDismiss = { viewModel.setShowTemplatesDialog(false) },
            onSelectComposition = { viewModel.loadComposition(it) },
            onCreateBlank = { w, h -> viewModel.createBlank(w, h) }
        )
    }

    if (showRenderExportDialog) {
        RenderExportDialog(
            composition = composition,
            currentTimeMs = currentTimeMs,
            onDismiss = { viewModel.setShowRenderExportDialog(false) }
        )
    }
}

@Composable
private fun StudioTopBar(
    compName: String,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenTemplates: () -> Unit,
    onAddLayer: () -> Unit,
    onOpenExport: () -> Unit
) {
    Surface(
        color = StudioSurface,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth().testTag("studio_top_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: App Brand & Composition Name
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Ae Style App Badge
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AePrimaryViolet),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ae",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif
                        ),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "AuraFX",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "STUDIO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = AeCyanGlow
                        )
                    }
                    Text(
                        text = compName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right: Actions (Undo, Redo, Templates, +Layer, Render)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onUndo, modifier = Modifier.size(36.dp).testTag("btn_undo")) {
                    Icon(Icons.Default.Undo, contentDescription = "Undo", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onRedo, modifier = Modifier.size(36.dp).testTag("btn_redo")) {
                    Icon(Icons.Default.Redo, contentDescription = "Redo", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                }

                IconButton(onClick = onOpenTemplates, modifier = Modifier.size(36.dp).testTag("btn_templates")) {
                    Icon(Icons.Default.FolderOpen, contentDescription = "Templates", tint = AeKeyframeGold, modifier = Modifier.size(18.dp))
                }

                IconButton(onClick = onAddLayer, modifier = Modifier.size(36.dp).testTag("btn_add_layer")) {
                    Icon(Icons.Default.Add, contentDescription = "New Layer", tint = AeCyanGlow, modifier = Modifier.size(20.dp))
                }

                ElevatedButton(
                    onClick = onOpenExport,
                    colors = ButtonDefaults.elevatedButtonColors(containerColor = AePrimaryViolet),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp).testTag("btn_export_render")
                ) {
                    Icon(Icons.Default.VideoSettings, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Render", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun DeckTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) AePrimaryViolet else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isSelected) Color.White else Color.Gray,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (isSelected) Color.White else Color.Gray
        )
    }
}
