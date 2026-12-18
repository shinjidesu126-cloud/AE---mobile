package com.example.model

enum class LayerType(val displayName: String, val shortBadge: String) {
    TEXT("Text Layer", "T"),
    SHAPE("Shape Layer", "◆"),
    SOLID("Solid Layer", "■"),
    ADJUSTMENT("Adjustment Layer", "FX"),
    PARTICLE_EMITTER("Particle Emitter", "✦"),
    IMAGE("Media / Image", "IMG")
}

enum class LayerColorTag(val hex: Long, val tagTitle: String) {
    CYAN(0xFF00BCD4, "Cyan"),
    VIOLET(0xFFAB47BC, "Violet"),
    ORANGE(0xFFFF9800, "Orange"),
    RED(0xFFEF5350, "Red"),
    YELLOW(0xFFFFEE58, "Yellow"),
    GREEN(0xFF66BB6A, "Green"),
    BLUE(0xFF42A5F5, "Blue"),
    MAGENTA(0xFFEC407A, "Magenta"),
    PEACH(0xFFFFAB91, "Peach")
}

enum class LayerBlendMode(val displayName: String) {
    NORMAL("Normal"),
    MULTIPLY("Multiply"),
    SCREEN("Screen"),
    ADD("Add (Linear Dodge)"),
    OVERLAY("Overlay"),
    COLOR_DODGE("Color Dodge"),
    DIFFERENCE("Difference"),
    LIGHTEN("Lighten"),
    DARKEN("Darken")
}

enum class ShapeKind(val displayName: String) {
    RECTANGLE("Rectangle"),
    ROUNDED_RECT("Rounded Rectangle"),
    CIRCLE("Circle / Ellipse"),
    STAR("Star"),
    RING("Concentric Ring"),
    POLYGON("Hexagon / Polygon")
}

data class ShapeData(
    val kind: ShapeKind = ShapeKind.ROUNDED_RECT,
    val width: Float = 200f,
    val height: Float = 200f,
    val fillColor: Long = 0xFF8B5CF6,
    val strokeColor: Long = 0xFF00E5FF,
    val strokeWidth: Float = 4f,
    val cornerRadius: Float = 24f,
    val starPoints: Int = 5,
    val innerRadiusRatio: Float = 0.45f
)

enum class TextAnimatorPreset(val displayName: String) {
    NONE("Static"),
    TYPEWRITER("Typewriter Reveal"),
    BOUNCE_POP("Bounce & Pop In"),
    WAVE_FLOAT("Sinusoidal Wave"),
    GLITCH_TELEMETRY("Cyber Glitch Jitter")
}

data class TextData(
    val text: String = "AURA EFFECTS",
    val fontSize: Float = 44f,
    val fontColor: Long = 0xFFFFFFFF,
    val tracking: Float = 4f, // letter spacing
    val animatorPreset: TextAnimatorPreset = TextAnimatorPreset.BOUNCE_POP,
    val isBold: Boolean = true
)

data class SolidData(
    val color: Long = 0xFF1E2433,
    val width: Float = 800f,
    val height: Float = 800f
)

enum class ParticleType(val displayName: String) {
    SPARKS("Kinetic Sparks"),
    STARFIELD("Warp Starfield"),
    FLOATING_BOKEH("Ambient Bokeh Orbs"),
    CYBER_MATRIX("Cyber Grid Beams")
}

data class ParticleData(
    val type: ParticleType = ParticleType.SPARKS,
    val count: Int = 40,
    val speed: Float = 1.0f,
    val particleSize: Float = 6f,
    val colorHex: Long = 0xFF00E5FF
)

data class ImageData(
    val uri: String? = null,
    val drawableResName: String = "app_icon_aurafx",
    val width: Float = 240f,
    val height: Float = 240f
)

data class TransformGroup(
    val posX: AnimProperty = AnimProperty(PropertyType.POSITION_X, 0f),
    val posY: AnimProperty = AnimProperty(PropertyType.POSITION_Y, 0f),
    val scaleX: AnimProperty = AnimProperty(PropertyType.SCALE_X, 100f),
    val scaleY: AnimProperty = AnimProperty(PropertyType.SCALE_Y, 100f),
    val rotation: AnimProperty = AnimProperty(PropertyType.ROTATION, 0f),
    val opacity: AnimProperty = AnimProperty(PropertyType.OPACITY, 100f),
    val anchorX: Float = 0f,
    val anchorY: Float = 0f
)

data class Layer(
    val id: String,
    val name: String,
    val type: LayerType,
    val colorTag: LayerColorTag = LayerColorTag.CYAN,
    val startTimeMs: Long = 0L,
    val durationMs: Long = 5000L,
    val isVisible: Boolean = true,
    val isLocked: Boolean = false,
    val isSolo: Boolean = false,
    val blendMode: LayerBlendMode = LayerBlendMode.NORMAL,
    val parentId: String? = null,
    val transform: TransformGroup = TransformGroup(),
    val shapeData: ShapeData? = null,
    val textData: TextData? = null,
    val solidData: SolidData? = null,
    val particleData: ParticleData? = null,
    val imageData: ImageData? = null,
    val effects: List<VfxEffectInstance> = emptyList(),
    val isExpandedInTimeline: Boolean = false
) {
    fun isActiveAt(timeMs: Long): Boolean {
        return timeMs in startTimeMs..(startTimeMs + durationMs)
    }
}
