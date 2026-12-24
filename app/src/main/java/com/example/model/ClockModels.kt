package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class MovementType(
    val id: String,
    @param:StringRes val nameRes: Int,
    @param:StringRes val descRes: Int,
    @param:StringRes val dialSubRes: Int,
    val frequencyLabel: String,
    val vphLabel: String,
    val defaultOvershoot: Float,
    val defaultDamping: Float,
    val beatsPerSecond: Int,
    val hasDiscreteTickSound: Boolean,
) {
    SWISS_RAILWAY(
        id = "swiss_railway",
        nameRes = R.string.mov_swiss_railway_name,
        descRes = R.string.mov_swiss_railway_desc,
        dialSubRes = R.string.clock_sub_swiss_railway,
        frequencyLabel = "58.5s + 1.5s",
        vphLabel = "STOP-TO-GO",
        defaultOvershoot = 0.28f,
        defaultDamping = 0.62f,
        beatsPerSecond = 0,
        hasDiscreteTickSound = false,
    ),
    QUARTZ_STEP(
        id = "quartz_step",
        nameRes = R.string.mov_quartz_name,
        descRes = R.string.mov_quartz_desc,
        dialSubRes = R.string.clock_sub_quartz,
        frequencyLabel = "1.0 Hz",
        vphLabel = "32,768 Hz",
        defaultOvershoot = 0.55f,
        defaultDamping = 0.42f,
        beatsPerSecond = 1,
        hasDiscreteTickSound = true,
    ),
    HI_BEAT(
        id = "hi_beat",
        nameRes = R.string.mov_hibeat_name,
        descRes = R.string.mov_hibeat_desc,
        dialSubRes = R.string.clock_sub_hibeat,
        frequencyLabel = "4.0 Hz · 8 bps",
        vphLabel = "28,800 vph",
        defaultOvershoot = 0.35f,
        defaultDamping = 0.52f,
        beatsPerSecond = 8,
        hasDiscreteTickSound = true,
    ),
    VINTAGE(
        id = "vintage",
        nameRes = R.string.mov_vintage_name,
        descRes = R.string.mov_vintage_desc,
        dialSubRes = R.string.clock_sub_vintage,
        frequencyLabel = "2.5 Hz · 5 bps",
        vphLabel = "18,000 vph",
        defaultOvershoot = 0.45f,
        defaultDamping = 0.46f,
        beatsPerSecond = 5,
        hasDiscreteTickSound = true,
    ),
    SPRING_DRIVE(
        id = "spring_drive",
        nameRes = R.string.mov_spring_drive_name,
        descRes = R.string.mov_spring_drive_desc,
        dialSubRes = R.string.clock_sub_spring_drive,
        frequencyLabel = "∞ GLIDE",
        vphLabel = "CONTINUOUS",
        defaultOvershoot = 0.0f,
        defaultDamping = 1.0f,
        beatsPerSecond = 0,
        hasDiscreteTickSound = false,
    ),
    DEADBEAT(
        id = "deadbeat",
        nameRes = R.string.mov_deadbeat_name,
        descRes = R.string.mov_deadbeat_desc,
        dialSubRes = R.string.clock_sub_deadbeat,
        frequencyLabel = "1.0 Hz",
        vphLabel = "DEADBEAT",
        defaultOvershoot = 0.14f,
        defaultDamping = 0.80f,
        beatsPerSecond = 1,
        hasDiscreteTickSound = true,
    );

    companion object {
        fun fromId(id: String?): MovementType =
            entries.firstOrNull { it.id == id } ?: QUARTZ_STEP
    }
}

enum class DialStyle(
    val id: String,
    @param:StringRes val nameRes: Int,
) {
    OBSIDIAN(id = "obsidian", nameRes = R.string.dial_obsidian),
    RAILWAY(id = "railway", nameRes = R.string.dial_railway),
    IVORY(id = "ivory", nameRes = R.string.dial_ivory),
    MARINE_NAVY(id = "navy", nameRes = R.string.dial_navy);

    companion object {
        fun fromId(id: String?): DialStyle =
            entries.firstOrNull { it.id == id } ?: OBSIDIAN
    }
}

data class HandAngles(
    val hourDegrees: Float,
    val minuteDegrees: Float,
    val secondDegrees: Float,
    val beatIndex: Long,
    val minuteJumpIndex: Long,
    val displayHour: Int,
    val displayMinute: Int,
    val displaySecond: Int,
    val dayOfMonth: Int,
    val isPausedAtTwelve: Boolean = false,
)

data class ClockUiState(
    val movementType: MovementType = MovementType.QUARTZ_STEP,
    val dialStyle: DialStyle = DialStyle.OBSIDIAN,
    val lumeEnabled: Boolean = false,
    val showDateWindow: Boolean = true,
    val showDigitalReadout: Boolean = true,
    val soundEnabled: Boolean = false,
    val hapticsEnabled: Boolean = false,
    val keepScreenOn: Boolean = true,
    val overshootFactor: Float = MovementType.QUARTZ_STEP.defaultOvershoot,
    val dampingFactor: Float = MovementType.QUARTZ_STEP.defaultDamping,
    val isImmersive: Boolean = false,
    val previewOffsetSeconds: Float = 0f,
    val isPreviewActive: Boolean = false,
)
