package com.example

import com.example.engine.InterpolationEngine
import com.example.engine.ParticleSimulator
import com.example.model.AnimProperty
import com.example.model.Composition
import com.example.model.EasingType
import com.example.model.Keyframe
import com.example.model.Layer
import com.example.model.LayerType
import com.example.model.ParticleData
import com.example.model.ParticleType
import com.example.model.Project
import com.example.model.PropertyType
import com.example.model.TransformGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testTimecodeFormatting() {
        val tc0 = Composition.formatTimecode(0L, 30)
        assertEquals("00:00:00", tc0)

        // 2500ms at 30 fps = 2 seconds and 15 frames
        val tc2_5 = Composition.formatTimecode(2500L, 30)
        assertEquals("00:02:15", tc2_5)

        // 65000ms at 30 fps = 1 minute, 5 seconds, 0 frames
        val tc65 = Composition.formatTimecode(65000L, 30)
        assertEquals("01:05:00", tc65)
    }

    @Test
    fun testKeyframeInterpolation() {
        val kfs = listOf(
            Keyframe(0L, 0f, EasingType.LINEAR),
            Keyframe(1000L, 100f, EasingType.LINEAR)
        )
        val prop = AnimProperty(PropertyType.SCALE_X, 0f, isKeyframed = true, keyframes = kfs)

        assertEquals(0f, prop.getValueAt(0L), 0.001f)
        assertEquals(50f, prop.getValueAt(500L), 0.001f)
        assertEquals(100f, prop.getValueAt(1000L), 0.001f)
        assertEquals(100f, prop.getValueAt(1500L), 0.001f)
    }

    @Test
    fun testEasyEaseBezier() {
        val kfs = listOf(
            Keyframe(0L, 0f, EasingType.EASY_EASE),
            Keyframe(1000L, 100f, EasingType.EASY_EASE)
        )
        val prop = AnimProperty(PropertyType.POSITION_Y, 0f, isKeyframed = true, keyframes = kfs)

        // Easy Ease S-curve has symmetric value at midpoint
        assertEquals(50f, prop.getValueAt(500L), 0.01f)
        // At 250ms (first quarter), velocity is lower than linear (t < 0.25 -> 25f)
        val valAt250 = prop.getValueAt(250L)
        assertTrue("Easy Ease value should be smooth decelerated start", valAt250 < 25f)
    }

    @Test
    fun testParentingTransform() {
        val parent = Layer(
            id = "parent_layer",
            name = "Parent Rig",
            type = LayerType.SHAPE,
            transform = TransformGroup(
                posX = AnimProperty(PropertyType.POSITION_X, 100f),
                posY = AnimProperty(PropertyType.POSITION_Y, 50f)
            )
        )
        val child = Layer(
            id = "child_layer",
            name = "Child Arm",
            type = LayerType.SHAPE,
            parentId = "parent_layer",
            transform = TransformGroup(
                posX = AnimProperty(PropertyType.POSITION_X, 20f),
                posY = AnimProperty(PropertyType.POSITION_Y, 10f)
            )
        )

        val layers = listOf(parent, child)
        val childTransform = InterpolationEngine.evaluateLayerTransform(child, layers, 0L)

        // Child's position should be parent pos (100, 50) + local pos (20, 10) = (120, 60)
        assertEquals(120f, childTransform.posX, 0.001f)
        assertEquals(60f, childTransform.posY, 0.001f)
    }

    @Test
    fun testParticleSimulatorDeterminism() {
        val pData = ParticleData(
            type = ParticleType.SPARKS,
            count = 30,
            speed = 1.0f,
            colorHex = 0xFF00E5FF
        )

        val particles1 = ParticleSimulator.simulate(pData, 1500L, 800f, 800f)
        val particles2 = ParticleSimulator.simulate(pData, 1500L, 800f, 800f)

        assertEquals(30, particles1.size)
        assertEquals(particles1.first().x, particles2.first().x, 0.001f)
        assertEquals(particles1.first().y, particles2.first().y, 0.001f)
    }

    @Test
    fun testTemplatesGeneration() {
        val cyber = Project.createCyberpunkTemplate()
        assertEquals(7, cyber.layers.size)
        assertTrue(cyber.durationMs > 0)
        assertNotNull(cyber.layers.find { it.type == LayerType.TEXT })

        val liquid = Project.createLiquidMotionTemplate()
        assertEquals(4, liquid.layers.size)

        val hud = Project.createSciFiHudTemplate()
        assertEquals(5, hud.layers.size)

        val synth = Project.createSynthwaveTemplate()
        assertEquals(5, synth.layers.size)
    }
}
