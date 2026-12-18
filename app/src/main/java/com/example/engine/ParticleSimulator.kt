package com.example.engine

import com.example.model.ParticleData
import com.example.model.ParticleType
import kotlin.math.cos
import kotlin.math.sin

data class SimulatedParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val alpha: Float,
    val colorHex: Long
)

object ParticleSimulator {
    fun simulate(
        particleData: ParticleData,
        timeMs: Long,
        viewportWidth: Float,
        viewportHeight: Float
    ): List<SimulatedParticle> {
        val count = particleData.count.coerceIn(10, 150)
        val speed = particleData.speed
        val baseSize = particleData.particleSize
        val color = particleData.colorHex
        val particles = ArrayList<SimulatedParticle>(count)

        for (i in 0 until count) {
            val seed = (i * 997 + 101) % 10000
            val angle = ((seed % 360) * Math.PI / 180.0).toFloat()
            val individualSpeed = 0.5f + (seed % 100) / 100f
            val lifeCycleMs = (2000L + (seed % 1500)).coerceAtLeast(500L)
            val ageMs = (timeMs * speed * individualSpeed + seed * 10).toLong() % lifeCycleMs
            val progress = ageMs.toFloat() / lifeCycleMs

            when (particleData.type) {
                ParticleType.SPARKS -> {
                    // Explode outward from center with gravity drift
                    val distance = progress * (viewportWidth * 0.45f)
                    val px = (cos(angle.toDouble()) * distance).toFloat()
                    val py = (sin(angle.toDouble()) * distance).toFloat() + progress * progress * 80f
                    val alpha = (1f - progress).coerceIn(0f, 1f)
                    val sparkSize = baseSize * (1f - progress * 0.5f)
                    particles.add(SimulatedParticle(px, py, sparkSize, alpha, color))
                }
                ParticleType.STARFIELD -> {
                    // Warp forward from center toward screen edges
                    val distExp = progress * progress * (viewportWidth * 0.7f)
                    val px = (cos(angle.toDouble()) * distExp).toFloat()
                    val py = (sin(angle.toDouble()) * distExp).toFloat()
                    val alpha = (progress * 1.5f).coerceIn(0.1f, 1f)
                    val starSize = baseSize * (0.3f + progress * 1.8f)
                    particles.add(SimulatedParticle(px, py, starSize, alpha, color))
                }
                ParticleType.FLOATING_BOKEH -> {
                    // Slow floating orbs rising gently
                    val startX = ((seed % 1000) / 1000f - 0.5f) * viewportWidth
                    val startY = viewportHeight * 0.5f
                    val sway = (sin((timeMs * 0.002f + seed).toDouble()) * 30f).toFloat()
                    val px = startX + sway
                    val py = startY - progress * viewportHeight
                    val alpha = (sin(progress.toDouble() * Math.PI) * 0.7f).toFloat().coerceIn(0.1f, 0.8f)
                    val orbSize = baseSize * (0.8f + (seed % 50) / 50f)
                    particles.add(SimulatedParticle(px, py, orbSize, alpha, color))
                }
                ParticleType.CYBER_MATRIX -> {
                    // Grid matrix lines and data nodes
                    val col = (seed % 12) - 6
                    val px = col * 45f
                    val py = ((progress * viewportHeight) % viewportHeight) - viewportHeight * 0.5f
                    val alpha = (1f - (py / (viewportHeight * 0.5f)).coerceIn(0f, 1f)) * 0.85f
                    particles.add(SimulatedParticle(px, py, baseSize, alpha, color))
                }
            }
        }
        return particles
    }
}
