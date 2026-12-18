package com.example.model

data class Project(
    val title: String = "Untitled Motion Composition",
    val composition: Composition = createCyberpunkTemplate()
) {
    companion object {
        fun createCyberpunkTemplate(): Composition {
            val keyframeScaleIn = listOf(
                Keyframe(0L, 0f, EasingType.BOUNCE),
                Keyframe(1200L, 115f, EasingType.EASY_EASE),
                Keyframe(1800L, 100f, EasingType.EASY_EASE)
            )
            val keyframeRotateContinuous = listOf(
                Keyframe(0L, 0f, EasingType.LINEAR),
                Keyframe(5000L, 360f, EasingType.LINEAR)
            )
            val keyframeOpacityFade = listOf(
                Keyframe(0L, 0f, EasingType.EASE_OUT),
                Keyframe(800L, 100f, EasingType.EASE_OUT),
                Keyframe(4200L, 100f, EasingType.EASE_IN),
                Keyframe(5000L, 0f, EasingType.EASE_IN)
            )

            val adjustmentLayer = Layer(
                id = "layer_fx_1",
                name = "Adjustment Layer 1 (VFX Post)",
                type = LayerType.ADJUSTMENT,
                colorTag = LayerColorTag.YELLOW,
                durationMs = 5000L,
                effects = listOf(
                    VfxEffectInstance("fx_1", VfxType.CHROMATIC_ABERRATION, isEnabled = true, intensity = 0.65f, secondaryValue = 12f),
                    VfxEffectInstance("fx_2", VfxType.VHS_SCANLINES, isEnabled = true, intensity = 0.45f)
                )
            )

            val particleLayer = Layer(
                id = "layer_particles",
                name = "Cyber Sparks Emitter",
                type = LayerType.PARTICLE_EMITTER,
                colorTag = LayerColorTag.CYAN,
                durationMs = 5000L,
                blendMode = LayerBlendMode.SCREEN,
                particleData = ParticleData(
                    type = ParticleType.SPARKS,
                    count = 45,
                    speed = 1.2f,
                    particleSize = 6f,
                    colorHex = 0xFF00E5FF
                )
            )

            val mainTitleLayer = Layer(
                id = "layer_title",
                name = "CYBERPUNK TITLE",
                type = LayerType.TEXT,
                colorTag = LayerColorTag.MAGENTA,
                durationMs = 5000L,
                textData = TextData(
                    text = "AURA KINETIC",
                    fontSize = 52f,
                    fontColor = 0xFF00E5FF,
                    tracking = 6f,
                    animatorPreset = TextAnimatorPreset.BOUNCE_POP
                ),
                transform = TransformGroup(
                    posX = AnimProperty(PropertyType.POSITION_X, 0f),
                    posY = AnimProperty(
                        PropertyType.POSITION_Y,
                        -40f,
                        isKeyframed = true,
                        keyframes = listOf(
                            Keyframe(0L, -200f, EasingType.BOUNCE),
                            Keyframe(1400L, -40f, EasingType.EASY_EASE)
                        )
                    ),
                    scaleX = AnimProperty(PropertyType.SCALE_X, 100f, isKeyframed = true, keyframes = keyframeScaleIn),
                    scaleY = AnimProperty(PropertyType.SCALE_Y, 100f, isKeyframed = true, keyframes = keyframeScaleIn),
                    opacity = AnimProperty(PropertyType.OPACITY, 100f, isKeyframed = true, keyframes = keyframeOpacityFade)
                ),
                effects = listOf(
                    VfxEffectInstance("fx_title_glow", VfxType.NEON_GLOW, isEnabled = true, intensity = 0.9f, radiusOrSpread = 32f, tintColorHex = 0xFF00E5FF)
                )
            )

            val subtitleLayer = Layer(
                id = "layer_sub",
                name = "Subtitle Telemetry",
                type = LayerType.TEXT,
                colorTag = LayerColorTag.ORANGE,
                durationMs = 5000L,
                textData = TextData(
                    text = "[ AFTER EFFECTS FOR ANDROID ]",
                    fontSize = 20f,
                    fontColor = 0xFFFFD600,
                    tracking = 3f,
                    animatorPreset = TextAnimatorPreset.TYPEWRITER
                ),
                transform = TransformGroup(
                    posY = AnimProperty(PropertyType.POSITION_Y, 60f)
                )
            )

            val techRingLayer = Layer(
                id = "layer_ring",
                name = "Rotating Tech Reticle",
                type = LayerType.SHAPE,
                colorTag = LayerColorTag.BLUE,
                durationMs = 5000L,
                blendMode = LayerBlendMode.SCREEN,
                shapeData = ShapeData(
                    kind = ShapeKind.RING,
                    width = 460f,
                    height = 460f,
                    fillColor = 0x00000000,
                    strokeColor = 0xFF8B5CF6,
                    strokeWidth = 5f
                ),
                transform = TransformGroup(
                    rotation = AnimProperty(PropertyType.ROTATION, 0f, isKeyframed = true, keyframes = keyframeRotateContinuous)
                )
            )

            val polygonLayer = Layer(
                id = "layer_poly",
                name = "Hexagon Core",
                type = LayerType.SHAPE,
                colorTag = LayerColorTag.VIOLET,
                durationMs = 5000L,
                blendMode = LayerBlendMode.ADD,
                shapeData = ShapeData(
                    kind = ShapeKind.POLYGON,
                    width = 240f,
                    height = 240f,
                    fillColor = 0x228B5CF6,
                    strokeColor = 0xFF00E5FF,
                    strokeWidth = 3f
                ),
                transform = TransformGroup(
                    rotation = AnimProperty(
                        PropertyType.ROTATION, 0f, isKeyframed = true,
                        keyframes = listOf(
                            Keyframe(0L, 0f, EasingType.LINEAR),
                            Keyframe(5000L, -180f, EasingType.LINEAR)
                        )
                    )
                )
            )

            val solidBg = Layer(
                id = "layer_bg",
                name = "Dark Solid 1",
                type = LayerType.SOLID,
                colorTag = LayerColorTag.PEACH,
                durationMs = 5000L,
                solidData = SolidData(color = 0xFF0A0C12, width = 1080f, height = 1920f)
            )

            return Composition(
                id = "comp_cyber",
                name = "Cyberpunk Title Reveal",
                width = 1080,
                height = 1920,
                fps = 30,
                durationMs = 5000L,
                backgroundColor = 0xFF0A0C12,
                layers = listOf(
                    adjustmentLayer,
                    particleLayer,
                    mainTitleLayer,
                    subtitleLayer,
                    techRingLayer,
                    polygonLayer,
                    solidBg
                )
            )
        }

        fun createLiquidMotionTemplate(): Composition {
            val popKeyframes = listOf(
                Keyframe(0L, 0f, EasingType.BOUNCE),
                Keyframe(800L, 120f, EasingType.EASY_EASE),
                Keyframe(1400L, 100f, EasingType.EASY_EASE)
            )
            val rotateKeyframes = listOf(
                Keyframe(0L, -90f, EasingType.EASY_EASE),
                Keyframe(1400L, 0f, EasingType.BOUNCE)
            )

            val particleLayer = Layer(
                id = "layer_bokeh",
                name = "Floating Bokeh Orbs",
                type = LayerType.PARTICLE_EMITTER,
                colorTag = LayerColorTag.VIOLET,
                blendMode = LayerBlendMode.SCREEN,
                particleData = ParticleData(type = ParticleType.FLOATING_BOKEH, count = 28, speed = 0.8f, particleSize = 14f, colorHex = 0xFFA78BFA)
            )

            val starShape = Layer(
                id = "layer_star",
                name = "Golden 8-Point Star",
                type = LayerType.SHAPE,
                colorTag = LayerColorTag.YELLOW,
                blendMode = LayerBlendMode.SCREEN,
                shapeData = ShapeData(kind = ShapeKind.STAR, width = 280f, height = 280f, fillColor = 0x33FBBF24, strokeColor = 0xFFFBBF24, strokeWidth = 6f, starPoints = 8),
                transform = TransformGroup(
                    scaleX = AnimProperty(PropertyType.SCALE_X, 100f, isKeyframed = true, keyframes = popKeyframes),
                    scaleY = AnimProperty(PropertyType.SCALE_Y, 100f, isKeyframed = true, keyframes = popKeyframes),
                    rotation = AnimProperty(
                        PropertyType.ROTATION, 0f, isKeyframed = true,
                        keyframes = listOf(Keyframe(0L, 0f, EasingType.LINEAR), Keyframe(4000L, 360f, EasingType.LINEAR))
                    )
                ),
                effects = listOf(
                    VfxEffectInstance("star_glow", VfxType.NEON_GLOW, intensity = 0.85f, radiusOrSpread = 28f, tintColorHex = 0xFFFBBF24)
                )
            )

            val logoText = Layer(
                id = "layer_logo_text",
                name = "Apex Motion Logo",
                type = LayerType.TEXT,
                colorTag = LayerColorTag.CYAN,
                textData = TextData(text = "APEX MOTION", fontSize = 46f, fontColor = 0xFFFFFFFF, tracking = 5f, animatorPreset = TextAnimatorPreset.BOUNCE_POP),
                transform = TransformGroup(
                    posY = AnimProperty(
                        PropertyType.POSITION_Y, 0f, isKeyframed = true,
                        keyframes = listOf(Keyframe(0L, 160f, EasingType.BOUNCE), Keyframe(1200L, 0f, EasingType.EASY_EASE))
                    ),
                    scaleX = AnimProperty(PropertyType.SCALE_X, 100f, isKeyframed = true, keyframes = popKeyframes),
                    scaleY = AnimProperty(PropertyType.SCALE_Y, 100f, isKeyframed = true, keyframes = popKeyframes),
                    rotation = AnimProperty(PropertyType.ROTATION, 0f, isKeyframed = true, keyframes = rotateKeyframes)
                )
            )

            val solidBg = Layer(
                id = "layer_solid_slate",
                name = "Dark Slate Solid",
                type = LayerType.SOLID,
                colorTag = LayerColorTag.BLUE,
                solidData = SolidData(color = 0xFF11141D, width = 1080f, height = 1080f)
            )

            return Composition(
                id = "comp_liquid",
                name = "Liquid Kinetic Logo Reveal",
                width = 1080,
                height = 1080,
                fps = 30,
                durationMs = 4000L,
                backgroundColor = 0xFF11141D,
                layers = listOf(particleLayer, starShape, logoText, solidBg)
            )
        }

        fun createSciFiHudTemplate(): Composition {
            val spinRingKeyframes = listOf(
                Keyframe(0L, 0f, EasingType.LINEAR),
                Keyframe(6000L, -360f, EasingType.LINEAR)
            )

            val fxLayer = Layer(
                id = "hud_fx",
                name = "HUD Glitch & CRT",
                type = LayerType.ADJUSTMENT,
                colorTag = LayerColorTag.GREEN,
                durationMs = 6000L,
                effects = listOf(
                    VfxEffectInstance("fx_scan", VfxType.VHS_SCANLINES, intensity = 0.5f),
                    VfxEffectInstance("fx_glitch", VfxType.DIGITAL_GLITCH, intensity = 0.35f)
                )
            )

            val telemetryText = Layer(
                id = "hud_telemetry",
                name = "System Status Telemetry",
                type = LayerType.TEXT,
                colorTag = LayerColorTag.GREEN,
                durationMs = 6000L,
                textData = TextData(
                    text = "[ RADAR ACTIVE // TARGET LOCKED 98.4% ]",
                    fontSize = 24f,
                    fontColor = 0xFF10B981,
                    tracking = 4f,
                    animatorPreset = TextAnimatorPreset.TYPEWRITER
                ),
                transform = TransformGroup(posY = AnimProperty(PropertyType.POSITION_Y, 120f))
            )

            val radarRing = Layer(
                id = "hud_radar",
                name = "Target Reticle Radar",
                type = LayerType.SHAPE,
                colorTag = LayerColorTag.CYAN,
                durationMs = 6000L,
                blendMode = LayerBlendMode.SCREEN,
                shapeData = ShapeData(
                    kind = ShapeKind.RING,
                    width = 420f,
                    height = 420f,
                    fillColor = 0x1100E5FF,
                    strokeColor = 0xFF00E5FF,
                    strokeWidth = 4f
                ),
                transform = TransformGroup(
                    rotation = AnimProperty(PropertyType.ROTATION, 0f, isKeyframed = true, keyframes = spinRingKeyframes)
                )
            )

            val particleBeams = Layer(
                id = "hud_grid",
                name = "Cyber Matrix Beams",
                type = LayerType.PARTICLE_EMITTER,
                colorTag = LayerColorTag.BLUE,
                durationMs = 6000L,
                blendMode = LayerBlendMode.ADD,
                particleData = ParticleData(type = ParticleType.CYBER_MATRIX, count = 35, speed = 1.0f, colorHex = 0xFF00E5FF)
            )

            val solidBg = Layer(
                id = "hud_bg",
                name = "Space Black Solid",
                type = LayerType.SOLID,
                colorTag = LayerColorTag.PEACH,
                durationMs = 6000L,
                solidData = SolidData(color = 0xFF07090E, width = 1920f, height = 1080f)
            )

            return Composition(
                id = "comp_hud",
                name = "Sci-Fi HUD Hologram",
                width = 1920,
                height = 1080,
                fps = 30,
                durationMs = 6000L,
                backgroundColor = 0xFF07090E,
                layers = listOf(fxLayer, telemetryText, radarRing, particleBeams, solidBg)
            )
        }

        fun createSynthwaveTemplate(): Composition {
            val pulseSun = listOf(
                Keyframe(0L, 95f, EasingType.EASY_EASE),
                Keyframe(2500L, 105f, EasingType.EASY_EASE),
                Keyframe(5000L, 95f, EasingType.EASY_EASE)
            )

            val fxLayer = Layer(
                id = "synth_fx",
                name = "Chromatic Film FX",
                type = LayerType.ADJUSTMENT,
                colorTag = LayerColorTag.MAGENTA,
                effects = listOf(
                    VfxEffectInstance("fx_chroma", VfxType.CHROMATIC_ABERRATION, intensity = 0.7f, secondaryValue = 16f),
                    VfxEffectInstance("fx_grain", VfxType.FILM_GRAIN, intensity = 0.4f)
                )
            )

            val stars = Layer(
                id = "synth_stars",
                name = "Warp Starfield",
                type = LayerType.PARTICLE_EMITTER,
                colorTag = LayerColorTag.BLUE,
                blendMode = LayerBlendMode.ADD,
                particleData = ParticleData(type = ParticleType.STARFIELD, count = 50, speed = 1.5f, colorHex = 0xFFE0E7FF)
            )

            val sunCircle = Layer(
                id = "synth_sun",
                name = "Synthwave Neon Sun",
                type = LayerType.SHAPE,
                colorTag = LayerColorTag.ORANGE,
                blendMode = LayerBlendMode.SCREEN,
                shapeData = ShapeData(kind = ShapeKind.CIRCLE, width = 360f, height = 360f, fillColor = 0xFFFF7043, strokeColor = 0xFFFFEB3B, strokeWidth = 8f),
                transform = TransformGroup(
                    posY = AnimProperty(PropertyType.POSITION_Y, -80f),
                    scaleX = AnimProperty(PropertyType.SCALE_X, 100f, isKeyframed = true, keyframes = pulseSun),
                    scaleY = AnimProperty(PropertyType.SCALE_Y, 100f, isKeyframed = true, keyframes = pulseSun)
                ),
                effects = listOf(
                    VfxEffectInstance("sun_glow", VfxType.NEON_GLOW, intensity = 0.95f, radiusOrSpread = 40f, tintColorHex = 0xFFFF9800)
                )
            )

            val textLayer = Layer(
                id = "synth_text",
                name = "OUTRUN SYNTHWAVE",
                type = LayerType.TEXT,
                colorTag = LayerColorTag.MAGENTA,
                textData = TextData(text = "SYNTHWAVE 1984", fontSize = 48f, fontColor = 0xFFEC407A, tracking = 6f, animatorPreset = TextAnimatorPreset.WAVE_FLOAT),
                transform = TransformGroup(posY = AnimProperty(PropertyType.POSITION_Y, 140f)),
                effects = listOf(
                    VfxEffectInstance("text_glow", VfxType.NEON_GLOW, intensity = 0.9f, radiusOrSpread = 30f, tintColorHex = 0xFFF06292)
                )
            )

            val solidBg = Layer(
                id = "synth_bg",
                name = "Deep Violet Night",
                type = LayerType.SOLID,
                colorTag = LayerColorTag.VIOLET,
                solidData = SolidData(color = 0xFF140826, width = 1080f, height = 1920f)
            )

            return Composition(
                id = "comp_synth",
                name = "Retro 80s Synthwave",
                width = 1080,
                height = 1920,
                fps = 30,
                durationMs = 5000L,
                backgroundColor = 0xFF140826,
                layers = listOf(fxLayer, stars, sunCircle, textLayer, solidBg)
            )
        }
    }
}
