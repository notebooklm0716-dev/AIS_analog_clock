package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.MovementType
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight zero-asset synthesized horological tick/tock engine.
 * Uses pre-rendered PCM micro-impulses via AudioTrack for crisp, low-latency mechanical sound.
 */
class TickSoundEngine {

    private val sampleRate = 44100
    private var tickTrack: AudioTrack? = null
    private var tockTrack: AudioTrack? = null
    private var relayTrack: AudioTrack? = null
    private var activeMovement: MovementType? = null
    private var toggleAlt = false

    fun prepareFor(movementType: MovementType) {
        if (activeMovement == movementType && tickTrack != null) return
        release()
        activeMovement = movementType

        when (movementType) {
            MovementType.QUARTZ_STEP -> {
                tickTrack = createImpulseTrack(baseFreq = 2600.0, decayRate = 190.0, durationMs = 26, gain = 0.20)
                tockTrack = createImpulseTrack(baseFreq = 2480.0, decayRate = 200.0, durationMs = 26, gain = 0.17)
            }
            MovementType.HI_BEAT -> {
                tickTrack = createImpulseTrack(baseFreq = 4200.0, decayRate = 290.0, durationMs = 16, gain = 0.10)
                tockTrack = createImpulseTrack(baseFreq = 3750.0, decayRate = 300.0, durationMs = 16, gain = 0.085)
            }
            MovementType.VINTAGE -> {
                tickTrack = createImpulseTrack(baseFreq = 3100.0, decayRate = 220.0, durationMs = 24, gain = 0.14)
                tockTrack = createImpulseTrack(baseFreq = 2720.0, decayRate = 230.0, durationMs = 24, gain = 0.12)
            }
            MovementType.DEADBEAT -> {
                tickTrack = createImpulseTrack(baseFreq = 2150.0, decayRate = 170.0, durationMs = 30, gain = 0.22)
                tockTrack = createImpulseTrack(baseFreq = 1980.0, decayRate = 180.0, durationMs = 30, gain = 0.20)
            }
            MovementType.SWISS_RAILWAY -> {
                relayTrack = createImpulseTrack(baseFreq = 920.0, decayRate = 95.0, durationMs = 55, gain = 0.24)
            }
            MovementType.SPRING_DRIVE -> {
                // Silent fluid glide
            }
        }
    }

    fun playBeat() {
        val track = if (toggleAlt) tockTrack else tickTrack
        toggleAlt = !toggleAlt
        triggerTrack(track)
    }

    fun playMinuteRelay() {
        triggerTrack(relayTrack)
    }

    private fun triggerTrack(track: AudioTrack?) {
        track ?: return
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
            track.reloadStaticData()
            track.play()
        }
    }

    private fun createImpulseTrack(
        baseFreq: Double,
        decayRate: Double,
        durationMs: Int,
        gain: Double,
    ): AudioTrack? {
        return runCatching {
            val frameCount = (sampleRate * durationMs) / 1000
            val samples = ShortArray(frameCount)
            for (i in 0 until frameCount) {
                val t = i.toDouble() / sampleRate
                // Combine sharp pallet-stone click transient + subtle case resonance harmonic
                val transient = sin(2.0 * PI * baseFreq * t) * exp(-decayRate * t)
                val body = sin(2.0 * PI * (baseFreq * 0.42) * t) * exp(-(decayRate * 0.65) * t) * 0.45
                val click = sin(2.0 * PI * (baseFreq * 1.9) * t) * exp(-(decayRate * 2.1) * t) * 0.3
                val value = (transient + body + click) * gain
                samples[i] = (value.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
            }

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val bufferBytes = samples.size * 2
            AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(audioFormat)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bufferBytes)
                .build()
                .apply {
                    write(samples, 0, samples.size)
                }
        }.getOrNull()
    }

    fun release() {
        runCatching { tickTrack?.release() }
        runCatching { tockTrack?.release() }
        runCatching { relayTrack?.release() }
        tickTrack = null
        tockTrack = null
        relayTrack = null
        activeMovement = null
    }
}
