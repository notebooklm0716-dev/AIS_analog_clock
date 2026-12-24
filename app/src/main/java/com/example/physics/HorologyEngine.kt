package com.example.physics

import com.example.model.HandAngles
import com.example.model.MovementType
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure horological kinematics engine.
 * Converts real-time calendar clock timestamps into physically accurate hand angles
 * with underdamped second-order escapement / stepper motor backlash response.
 */
object HorologyEngine {

    private const val SWISS_RUN_SECONDS = 58.5

    /**
     * Standard second-order step response from 0 -> 1.
     * Supports underdamped (0 < zeta < 1), critically damped (zeta == 1),
     * and smoothly clamped inputs for realistic watch-hand recoil.
     */
    fun dampedStepResponse(
        dtSeconds: Double,
        naturalFreqRad: Double,
        dampingRatio: Double,
    ): Double {
        if (dtSeconds <= 0.0) return 0.0
        val zeta = dampingRatio.coerceIn(0.18, 0.999)
        if (dtSeconds > 0.65) return 1.0

        val wn = naturalFreqRad.coerceAtLeast(15.0)
        val sqrtTerm = sqrt(1.0 - zeta * zeta)
        val wd = wn * sqrtTerm
        val decay = exp(-zeta * wn * dtSeconds)
        return 1.0 - decay * (cos(wd * dtSeconds) + (zeta / sqrtTerm) * sin(wd * dtSeconds))
    }

    /**
     * Maps user-facing overshoot (0..1) and damping (0.2..1) sliders to
     * physical second-order spring parameters (wn, zeta).
     */
    private fun resolveSpringParams(
        baseFreq: Double,
        overshootFactor: Float,
        dampingFactor: Float,
    ): Pair<Double, Double> {
        // Higher overshoot lowers zeta; higher damping raises zeta and tightens settling
        val effectiveZeta = (
            dampingFactor.toDouble().coerceIn(0.22, 0.98) * 0.72 +
                (1.0 - overshootFactor.toDouble().coerceIn(0.0, 1.0)) * 0.42
            ).coerceIn(0.20, 0.97)
        val effectiveFreq = baseFreq * (0.78 + dampingFactor.toDouble().coerceIn(0.22, 1.0) * 0.48)
        return effectiveFreq to effectiveZeta
    }

    fun computeAngles(
        epochMillis: Long,
        movementType: MovementType,
        overshootFactor: Float = movementType.defaultOvershoot,
        dampingFactor: Float = movementType.defaultDamping,
        previewOffsetSeconds: Float = 0f,
    ): HandAngles {
        val shiftedMillis = epochMillis + (previewOffsetSeconds * 1000.0).toLong()
        val calendar = Calendar.getInstance().apply {
            timeInMillis = shiftedMillis
        }

        val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
        val hour12 = calendar.get(Calendar.HOUR)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)
        val millis = calendar.get(Calendar.MILLISECOND)
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

        val exactSeconds = second + millis / 1000.0
        val epochSeconds = shiftedMillis / 1000.0
        val minuteIndex = floor(epochSeconds / 60.0).toLong()

        val hourDegreesBase = (hour12 + minute / 60.0 + exactSeconds / 3600.0) * 30.0
        val minuteDegreesContinuous = (minute + exactSeconds / 60.0) * 6.0

        var isPausedAtTwelve = false
        val secondDegrees: Double
        val minuteDegrees: Double
        val beatIndex: Long
        var minuteJumpIndex = minuteIndex

        when (movementType) {
            MovementType.SPRING_DRIVE -> {
                secondDegrees = exactSeconds * 6.0
                minuteDegrees = minuteDegreesContinuous
                beatIndex = floor(epochSeconds).toLong()
            }

            MovementType.QUARTZ_STEP -> {
                val (wn, zeta) = resolveSpringParams(52.0, overshootFactor, dampingFactor)
                val dt = millis / 1000.0
                val step = dampedStepResponse(dt, wn, zeta)
                secondDegrees = ((second - 1) + step) * 6.0
                minuteDegrees = (minute + second / 60.0) * 6.0
                beatIndex = floor(epochSeconds).toLong()
            }

            MovementType.DEADBEAT -> {
                val (wn, zeta) = resolveSpringParams(74.0, overshootFactor, dampingFactor)
                val dt = millis / 1000.0
                val step = dampedStepResponse(dt, wn, zeta)
                secondDegrees = ((second - 1) + step) * 6.0
                // Keep minute hand jumping cleanly at the top of the minute on deadbeat clocks
                val minuteStep = if (second == 0) {
                    (minute - 1 + dampedStepResponse(dt, wn * 0.85, zeta.coerceAtLeast(0.65))) * 6.0
                } else {
                    minute * 6.0
                }
                return HandAngles(
                    hourDegrees = hourDegreesBase.toFloat(),
                    minuteDegrees = minuteStep.toFloat(),
                    secondDegrees = secondDegrees.toFloat(),
                    beatIndex = floor(epochSeconds).toLong(),
                    minuteJumpIndex = minuteIndex,
                    displayHour = hour24,
                    displayMinute = minute,
                    displaySecond = second,
                    dayOfMonth = dayOfMonth,
                    isPausedAtTwelve = false,
                )
            }

            MovementType.HI_BEAT -> {
                val bps = 8.0
                val totalBeats = epochSeconds * bps
                val currentBeatFloor = floor(totalBeats)
                val dt = (totalBeats - currentBeatFloor) / bps
                val (wn, zeta) = resolveSpringParams(86.0, overshootFactor, dampingFactor)
                val fracBeat = dampedStepResponse(dt, wn, zeta)
                val smoothedSecond = ((currentBeatFloor - 1.0 + fracBeat) / bps) % 60.0
                secondDegrees = smoothedSecond * 6.0
                minuteDegrees = minuteDegreesContinuous
                beatIndex = currentBeatFloor.toLong()
            }

            MovementType.VINTAGE -> {
                val bps = 5.0
                val totalBeats = epochSeconds * bps
                val currentBeatFloor = floor(totalBeats)
                val dt = (totalBeats - currentBeatFloor) / bps
                val (wn, zeta) = resolveSpringParams(68.0, overshootFactor, dampingFactor)
                val fracBeat = dampedStepResponse(dt, wn, zeta)
                val smoothedSecond = ((currentBeatFloor - 1.0 + fracBeat) / bps) % 60.0
                secondDegrees = smoothedSecond * 6.0
                minuteDegrees = minuteDegreesContinuous
                beatIndex = currentBeatFloor.toLong()
            }

            MovementType.SWISS_RAILWAY -> {
                // Iconic SBB station clock: sweeps smoothly in 58.5s, holds at 12 for 1.5s,
                // then snaps the minute hand forward sharply right at the top of the minute.
                if (exactSeconds < SWISS_RUN_SECONDS) {
                    secondDegrees = (exactSeconds / SWISS_RUN_SECONDS) * 360.0
                    isPausedAtTwelve = false
                } else {
                    secondDegrees = 0.0
                    isPausedAtTwelve = true
                }

                // Minute hand holds firmly on the current minute, snaps forward at 00.0s
                val (wn, zeta) = resolveSpringParams(46.0, overshootFactor, dampingFactor)
                minuteDegrees = if (exactSeconds < 0.7) {
                    ((minute - 1) + dampedStepResponse(exactSeconds, wn, zeta)) * 6.0
                } else {
                    minute * 6.0
                }
                beatIndex = floor(epochSeconds).toLong()
                minuteJumpIndex = minuteIndex
            }
        }

        return HandAngles(
            hourDegrees = hourDegreesBase.toFloat(),
            minuteDegrees = minuteDegrees.toFloat(),
            secondDegrees = secondDegrees.toFloat(),
            beatIndex = beatIndex,
            minuteJumpIndex = minuteJumpIndex,
            displayHour = hour24,
            displayMinute = minute,
            displaySecond = second,
            dayOfMonth = dayOfMonth,
            isPausedAtTwelve = isPausedAtTwelve,
        )
    }

    /**
     * Generates normalized response curve points for the subtle motion preview graph.
     */
    fun sampleStepCurve(
        movementType: MovementType,
        overshootFactor: Float,
        dampingFactor: Float,
        samples: Int = 48,
    ): List<Float> {
        if (movementType == MovementType.SPRING_DRIVE) {
            return List(samples) { i -> i.toFloat() / (samples - 1).coerceAtLeast(1) }
        }
        val (baseFreq, spanSec) = when (movementType) {
            MovementType.QUARTZ_STEP -> 52.0 to 0.36
            MovementType.DEADBEAT -> 74.0 to 0.28
            MovementType.HI_BEAT -> 86.0 to 0.16
            MovementType.VINTAGE -> 68.0 to 0.22
            MovementType.SWISS_RAILWAY -> 46.0 to 0.38
            MovementType.SPRING_DRIVE -> 50.0 to 0.30
        }
        val (wn, zeta) = resolveSpringParams(baseFreq, overshootFactor, dampingFactor)
        return List(samples) { i ->
            val t = (i.toDouble() / (samples - 1).coerceAtLeast(1)) * spanSec
            dampedStepResponse(t, wn, zeta).toFloat()
        }
    }
}
