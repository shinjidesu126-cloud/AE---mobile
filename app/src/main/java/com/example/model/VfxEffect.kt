package com.example.model

enum class VfxType(val displayName: String, val category: String) {
    NEON_GLOW("Neon Glow", "Stylize"),
    CHROMATIC_ABERRATION("Chromatic Aberration", "Distort"),
    VHS_SCANLINES("VHS Scanlines & CRT", "Stylize"),
    DIGITAL_GLITCH("Digital Glitch & Slice", "Distort"),
    RADIAL_MOTION_BLUR("Radial Motion Blur", "Blur & Sharpen"),
    COLOR_GRADE_LUT("Cinematic Teal & Orange", "Color Correction"),
    FILM_GRAIN("Film Grain / Noise", "Noise & Grain"),
    VIGNETTE_SHADOW("Edge Vignette", "Stylize")
}

data class VfxEffectInstance(
    val id: String,
    val type: VfxType,
    val isEnabled: Boolean = true,
    // Dynamic parameters
    val intensity: Float = 0.8f, // 0..1
    val radiusOrSpread: Float = 25f, // e.g. glow radius / blur
    val secondaryValue: Float = 0.5f, // chromatic shift / glitch slices
    val tintColorHex: Long = 0xFF8B5CF6 // custom color for glow or tint
)
