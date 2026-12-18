package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Composition
import com.example.model.EasingType
import com.example.model.Keyframe
import com.example.model.Layer
import com.example.model.LayerBlendMode
import com.example.model.LayerColorTag
import com.example.model.LayerType
import com.example.model.ParticleData
import com.example.model.ParticleType
import com.example.model.Project
import com.example.model.PropertyType
import com.example.model.ShapeData
import com.example.model.ShapeKind
import com.example.model.SolidData
import com.example.model.TextAnimatorPreset
import com.example.model.TextData
import com.example.model.TransformGroup
import com.example.model.VfxEffectInstance
import com.example.model.VfxType
import com.example.ui.components.InspectorTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class StudioViewModel : ViewModel() {

    private val _composition = MutableStateFlow(Project.createCyberpunkTemplate())
    val composition: StateFlow<Composition> = _composition.asStateFlow()

    private val _currentTimeMs = MutableStateFlow(0L)
    val currentTimeMs: StateFlow<Long> = _currentTimeMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(true)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isLooping = MutableStateFlow(true)
    val isLooping: StateFlow<Boolean> = _isLooping.asStateFlow()

    private val _selectedLayerId = MutableStateFlow<String?>("layer_title")
    val selectedLayerId: StateFlow<String?> = _selectedLayerId.asStateFlow()

    private val _activeInspectorTab = MutableStateFlow(InspectorTab.TRANSFORM)
    val activeInspectorTab: StateFlow<InspectorTab> = _activeInspectorTab.asStateFlow()

    // Dialog state
    private val _showAddLayerDialog = MutableStateFlow(false)
    val showAddLayerDialog: StateFlow<Boolean> = _showAddLayerDialog.asStateFlow()

    private val _showTemplatesDialog = MutableStateFlow(false)
    val showTemplatesDialog: StateFlow<Boolean> = _showTemplatesDialog.asStateFlow()

    private val _showRenderExportDialog = MutableStateFlow(false)
    val showRenderExportDialog: StateFlow<Boolean> = _showRenderExportDialog.asStateFlow()

    fun setShowAddLayerDialog(show: Boolean) { _showAddLayerDialog.value = show }
    fun setShowTemplatesDialog(show: Boolean) { _showTemplatesDialog.value = show }
    fun setShowRenderExportDialog(show: Boolean) { _showRenderExportDialog.value = show }

    // Undo / Redo stacks
    private val undoStack = mutableListOf<Composition>()
    private val redoStack = mutableListOf<Composition>()

    private var playbackJob: Job? = null

    init {
        startPlaybackLoop()
    }

    private fun startPlaybackLoop() {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            val frameIntervalMs = (1000L / _composition.value.fps).coerceAtLeast(16L)
            while (isActive) {
                if (_isPlaying.value) {
                    val comp = _composition.value
                    val nextTime = _currentTimeMs.value + frameIntervalMs
                    if (nextTime >= comp.durationMs) {
                        if (_isLooping.value) {
                            _currentTimeMs.value = 0L
                        } else {
                            _currentTimeMs.value = comp.durationMs
                            _isPlaying.value = false
                        }
                    } else {
                        _currentTimeMs.value = nextTime
                    }
                }
                delay(frameIntervalMs)
            }
        }
    }

    private fun recordUndo() {
        undoStack.add(_composition.value)
        if (undoStack.size > 30) undoStack.removeAt(0)
        redoStack.clear()
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(_composition.value)
            _composition.value = undoStack.removeAt(undoStack.lastIndex)
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(_composition.value)
            _composition.value = redoStack.removeAt(redoStack.lastIndex)
        }
    }

    fun togglePlay() {
        _isPlaying.value = !_isPlaying.value
    }

    fun toggleLoop() {
        _isLooping.value = !_isLooping.value
    }

    fun seekTo(timeMs: Long) {
        val comp = _composition.value
        _currentTimeMs.value = timeMs.coerceIn(0L, comp.durationMs)
    }

    fun stepFrame(deltaFrames: Int) {
        val comp = _composition.value
        val currentFrame = comp.frameAt(_currentTimeMs.value)
        val targetFrame = (currentFrame + deltaFrames).coerceIn(0, comp.totalFrames)
        _currentTimeMs.value = comp.timeMsForFrame(targetFrame)
    }

    fun selectLayer(id: String?) {
        _selectedLayerId.value = id
    }

    fun setInspectorTab(tab: InspectorTab) {
        _activeInspectorTab.value = tab
    }

    fun updateLayerTransform(layerId: String, deltaX: Float, deltaY: Float, scaleDelta: Float, rotDelta: Float) {
        val comp = _composition.value
        val layer = comp.layers.find { it.id == layerId } ?: return
        val time = _currentTimeMs.value

        val newPosX = layer.transform.posX.let { prop ->
            val cur = prop.getValueAt(time)
            prop.copy(baseValue = cur + deltaX)
        }
        val newPosY = layer.transform.posY.let { prop ->
            val cur = prop.getValueAt(time)
            prop.copy(baseValue = cur + deltaY)
        }
        val newRot = layer.transform.rotation.let { prop ->
            val cur = prop.getValueAt(time)
            prop.copy(baseValue = cur + rotDelta)
        }

        val updatedLayer = layer.copy(
            transform = layer.transform.copy(
                posX = newPosX,
                posY = newPosY,
                rotation = newRot
            )
        )
        updateLayer(updatedLayer)
    }

    fun updateProperty(propType: PropertyType, value: Float, recordHistory: Boolean = false) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        val time = _currentTimeMs.value

        if (recordHistory) recordUndo()

        val t = layer.transform
        val newT = when (propType) {
            PropertyType.POSITION_X -> t.copy(posX = updateAnimPropValue(t.posX, value, time))
            PropertyType.POSITION_Y -> t.copy(posY = updateAnimPropValue(t.posY, value, time))
            PropertyType.SCALE_X -> t.copy(scaleX = updateAnimPropValue(t.scaleX, value, time))
            PropertyType.SCALE_Y -> t.copy(scaleY = updateAnimPropValue(t.scaleY, value, time))
            PropertyType.ROTATION -> t.copy(rotation = updateAnimPropValue(t.rotation, value, time))
            PropertyType.OPACITY -> t.copy(opacity = updateAnimPropValue(t.opacity, value, time))
            else -> t
        }

        updateLayer(layer.copy(transform = newT))
    }

    private fun updateAnimPropValue(prop: com.example.model.AnimProperty, newVal: Float, timeMs: Long): com.example.model.AnimProperty {
        return if (prop.isKeyframed) {
            // Update or add keyframe at playhead
            val existing = prop.keyframes.find { kotlin.math.abs(it.timeMs - timeMs) <= 30 }
            val newKfs = if (existing != null) {
                prop.keyframes.map { if (it == existing) it.copy(value = newVal) else it }
            } else {
                (prop.keyframes + Keyframe(timeMs, newVal, EasingType.EASY_EASE)).sortedBy { it.timeMs }
            }
            prop.copy(keyframes = newKfs)
        } else {
            prop.copy(baseValue = newVal)
        }
    }

    fun toggleStopwatch(propType: PropertyType) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        val time = _currentTimeMs.value
        recordUndo()

        val t = layer.transform
        val newT = when (propType) {
            PropertyType.POSITION_X -> t.copy(posX = togglePropKeyframing(t.posX, time))
            PropertyType.POSITION_Y -> t.copy(posY = togglePropKeyframing(t.posY, time))
            PropertyType.SCALE_X -> t.copy(scaleX = togglePropKeyframing(t.scaleX, time))
            PropertyType.SCALE_Y -> t.copy(scaleY = togglePropKeyframing(t.scaleY, time))
            PropertyType.ROTATION -> t.copy(rotation = togglePropKeyframing(t.rotation, time))
            PropertyType.OPACITY -> t.copy(opacity = togglePropKeyframing(t.opacity, time))
            else -> t
        }
        updateLayer(layer.copy(transform = newT))
    }

    private fun togglePropKeyframing(prop: com.example.model.AnimProperty, timeMs: Long): com.example.model.AnimProperty {
        return if (prop.isKeyframed) {
            // Turn off keyframing
            prop.copy(isKeyframed = false, keyframes = emptyList())
        } else {
            // Turn on keyframing, seed with current value
            val curVal = prop.getValueAt(timeMs)
            prop.copy(
                isKeyframed = true,
                keyframes = listOf(Keyframe(timeMs, curVal, EasingType.EASY_EASE))
            )
        }
    }

    fun addKeyframeAtPlayhead() {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        val time = _currentTimeMs.value
        recordUndo()

        // Keyframe Scale by default or active property
        val t = layer.transform
        val curVal = t.scaleX.getValueAt(time)
        val newKfs = (t.scaleX.keyframes.filterNot { kotlin.math.abs(it.timeMs - time) <= 30 } + Keyframe(time, curVal, EasingType.EASY_EASE)).sortedBy { it.timeMs }
        val updated = layer.copy(
            transform = t.copy(
                scaleX = t.scaleX.copy(isKeyframed = true, keyframes = newKfs),
                scaleY = t.scaleY.copy(isKeyframed = true, keyframes = newKfs)
            )
        )
        updateLayer(updated)
    }

    fun updateKeyframeEasing(propType: PropertyType, easing: EasingType) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        recordUndo()

        fun applyEasingToProp(prop: com.example.model.AnimProperty): com.example.model.AnimProperty {
            val updatedKfs = prop.keyframes.map { it.copy(easing = easing) }
            return prop.copy(keyframes = updatedKfs)
        }

        val t = layer.transform
        val newT = when (propType) {
            PropertyType.POSITION_X -> t.copy(posX = applyEasingToProp(t.posX))
            PropertyType.POSITION_Y -> t.copy(posY = applyEasingToProp(t.posY))
            PropertyType.SCALE_X, PropertyType.SCALE_Y -> t.copy(
                scaleX = applyEasingToProp(t.scaleX),
                scaleY = applyEasingToProp(t.scaleY)
            )
            PropertyType.ROTATION -> t.copy(rotation = applyEasingToProp(t.rotation))
            PropertyType.OPACITY -> t.copy(opacity = applyEasingToProp(t.opacity))
            else -> t
        }
        updateLayer(layer.copy(transform = newT))
    }

    fun toggleLayerVisibility(layerId: String) {
        val comp = _composition.value
        val layer = comp.layers.find { it.id == layerId } ?: return
        updateLayer(layer.copy(isVisible = !layer.isVisible))
    }

    fun toggleLayerLock(layerId: String) {
        val comp = _composition.value
        val layer = comp.layers.find { it.id == layerId } ?: return
        updateLayer(layer.copy(isLocked = !layer.isLocked))
    }

    fun toggleLayerSolo(layerId: String) {
        val comp = _composition.value
        val layer = comp.layers.find { it.id == layerId } ?: return
        updateLayer(layer.copy(isSolo = !layer.isSolo))
    }

    fun toggleExpandLayer(layerId: String) {
        val comp = _composition.value
        val layer = comp.layers.find { it.id == layerId } ?: return
        updateLayer(layer.copy(isExpandedInTimeline = !layer.isExpandedInTimeline))
    }

    fun slipLayer(layerId: String, deltaMs: Long) {
        val comp = _composition.value
        val layer = comp.layers.find { it.id == layerId } ?: return
        val newStart = (layer.startTimeMs + deltaMs).coerceIn(0L, comp.durationMs - 200L)
        updateLayer(layer.copy(startTimeMs = newStart))
    }

    fun duplicateLayer() {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        recordUndo()

        val cloneId = "layer_${UUID.randomUUID().toString().take(6)}"
        val cloneLayer = layer.copy(
            id = cloneId,
            name = "${layer.name} Copy",
            startTimeMs = (layer.startTimeMs + 200L).coerceAtMost(comp.durationMs - 500L)
        )
        val idx = comp.layers.indexOf(layer)
        val updatedLayers = comp.layers.toMutableList().apply {
            add(idx, cloneLayer)
        }
        _composition.value = comp.copy(layers = updatedLayers)
        _selectedLayerId.value = cloneId
    }

    fun deleteLayer() {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        recordUndo()
        val updatedLayers = comp.layers.filterNot { it.id == selectedId }
        _composition.value = comp.copy(layers = updatedLayers)
        _selectedLayerId.value = updatedLayers.firstOrNull()?.id
    }

    fun addLayer(type: LayerType) {
        recordUndo()
        val comp = _composition.value
        val newId = "layer_${UUID.randomUUID().toString().take(6)}"

        val newLayer = when (type) {
            LayerType.TEXT -> Layer(
                id = newId,
                name = "New Kinetic Title",
                type = LayerType.TEXT,
                colorTag = LayerColorTag.MAGENTA,
                durationMs = comp.durationMs,
                textData = TextData("MOTION FX", 48f, 0xFFFFFFFF, 4f, TextAnimatorPreset.BOUNCE_POP)
            )
            LayerType.SHAPE -> Layer(
                id = newId,
                name = "New Shape",
                type = LayerType.SHAPE,
                colorTag = LayerColorTag.VIOLET,
                durationMs = comp.durationMs,
                shapeData = ShapeData(ShapeKind.ROUNDED_RECT, 240f, 240f, 0xFF8B5CF6, 0xFF00E5FF, 4f, 24f)
            )
            LayerType.PARTICLE_EMITTER -> Layer(
                id = newId,
                name = "New Particle Emitter",
                type = LayerType.PARTICLE_EMITTER,
                colorTag = LayerColorTag.CYAN,
                durationMs = comp.durationMs,
                blendMode = LayerBlendMode.SCREEN,
                particleData = ParticleData(ParticleType.SPARKS, 40, 1.0f, 6f, 0xFF00E5FF)
            )
            LayerType.ADJUSTMENT -> Layer(
                id = newId,
                name = "New Adjustment Layer",
                type = LayerType.ADJUSTMENT,
                colorTag = LayerColorTag.YELLOW,
                durationMs = comp.durationMs,
                effects = listOf(VfxEffectInstance("fx_chroma", VfxType.CHROMATIC_ABERRATION, isEnabled = true, intensity = 0.6f))
            )
            LayerType.SOLID -> Layer(
                id = newId,
                name = "New Solid",
                type = LayerType.SOLID,
                colorTag = LayerColorTag.PEACH,
                durationMs = comp.durationMs,
                solidData = SolidData(0xFF1E2433, comp.width.toFloat(), comp.height.toFloat())
            )
            LayerType.IMAGE -> Layer(
                id = newId,
                name = "Media Graphic",
                type = LayerType.IMAGE,
                colorTag = LayerColorTag.GREEN,
                durationMs = comp.durationMs
            )
        }

        val updated = listOf(newLayer) + comp.layers
        _composition.value = comp.copy(layers = updated)
        _selectedLayerId.value = newId
    }

    fun updateLayerBlendMode(mode: LayerBlendMode) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        updateLayer(layer.copy(blendMode = mode))
    }

    fun updateShapeData(shapeData: ShapeData) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        updateLayer(layer.copy(shapeData = shapeData))
    }

    fun updateTextData(textData: TextData) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        updateLayer(layer.copy(textData = textData))
    }

    fun updateParticleData(particleData: ParticleData) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        updateLayer(layer.copy(particleData = particleData))
    }

    fun addEffect(type: VfxType) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        recordUndo()

        val effect = VfxEffectInstance(
            id = "fx_${UUID.randomUUID().toString().take(6)}",
            type = type,
            isEnabled = true,
            intensity = 0.75f,
            radiusOrSpread = 25f
        )
        updateLayer(layer.copy(effects = layer.effects + effect))
    }

    fun updateEffect(effect: VfxEffectInstance) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        val updatedEffects = layer.effects.map { if (it.id == effect.id) effect else it }
        updateLayer(layer.copy(effects = updatedEffects))
    }

    fun removeEffect(effectId: String) {
        val selectedId = _selectedLayerId.value ?: return
        val comp = _composition.value
        val layer = comp.layers.find { it.id == selectedId } ?: return
        recordUndo()
        val updatedEffects = layer.effects.filterNot { it.id == effectId }
        updateLayer(layer.copy(effects = updatedEffects))
    }

    fun loadComposition(comp: Composition) {
        recordUndo()
        _composition.value = comp
        _currentTimeMs.value = 0L
        _selectedLayerId.value = comp.layers.firstOrNull()?.id
        _isPlaying.value = true
        startPlaybackLoop()
    }

    fun createBlank(width: Int, height: Int) {
        recordUndo()
        val blankComp = Composition(
            id = "comp_blank",
            name = "New Composition",
            width = width,
            height = height,
            fps = 30,
            durationMs = 5000L,
            backgroundColor = 0xFF0D0F14,
            layers = listOf(
                Layer(
                    id = "layer_solid_bg",
                    name = "Solid Background",
                    type = LayerType.SOLID,
                    colorTag = LayerColorTag.BLUE,
                    durationMs = 5000L,
                    solidData = SolidData(0xFF0F121A, width.toFloat(), height.toFloat())
                ),
                Layer(
                    id = "layer_text_title",
                    name = "Kinetic Text",
                    type = LayerType.TEXT,
                    colorTag = LayerColorTag.CYAN,
                    durationMs = 5000L,
                    textData = TextData("AURA EFFECTS", 54f, 0xFF00E5FF, 5f, TextAnimatorPreset.BOUNCE_POP)
                )
            )
        )
        loadComposition(blankComp)
    }

    private fun updateLayer(layer: Layer) {
        val comp = _composition.value
        val updatedLayers = comp.layers.map { if (it.id == layer.id) layer else it }
        _composition.value = comp.copy(layers = updatedLayers)
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
    }
}
