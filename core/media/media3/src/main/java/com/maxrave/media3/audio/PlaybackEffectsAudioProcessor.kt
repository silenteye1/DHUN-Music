package com.maxrave.media3.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Real-time PCM audio processor for:
 * - Distortion (soft-clipping overdrive via tanh)
 * - Chorus (modulated delay line ~20-30 ms)
 * - Flanger (short modulated delay line ~1-5 ms with feedback)
 * - Headphone Crossfeed (subtle L/R bleed for natural speaker-like stereo image)
 * - Night Mode (soft dynamic range compressor)
 * - Mono Audio (sums L + R to both channels)
 * - Audio Balance (-1.0f = full left, 0.0f = center, +1.0f = full right)
 */
@UnstableApi
internal class PlaybackEffectsAudioProcessor(
    private val isCrossfeedEnabled: () -> Boolean,
    private val isNightModeEnabled: () -> Boolean,
    private val isMonoEnabled: () -> Boolean,
    private val balanceProvider: () -> Float,
    private val isChorusEnabled: () -> Boolean,
    private val isFlangerEnabled: () -> Boolean,
    private val isDistortionEnabled: () -> Boolean,
) : BaseAudioProcessor() {
    // One-pole low-pass filter state for headphone crossfeed
    private var lpLeft = 0f
    private var lpRight = 0f

    // Envelope follower state for Night Mode soft compressor
    private var envelope = 0f

    // Delay buffers for Chorus & Flanger (enough for ~50 ms at 48 kHz)
    private var delaySize = 4096
    private var delayBufL = FloatArray(delaySize)
    private var delayBufR = FloatArray(delaySize)
    private var writeIdx = 0
    private var sampleRateHz = 44100f

    // LFO phases
    private var chorusPhase = 0.0
    private var flangerPhase = 0.0

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount != 2) {
            return AudioProcessor.AudioFormat.NOT_SET
        }
        sampleRateHz = inputAudioFormat.sampleRate.toFloat().coerceAtLeast(8000f)
        // Allocate enough space for ~60 ms delay
        val needed = (sampleRateHz * 0.06f).toInt().coerceAtLeast(2048)
        if (needed != delaySize) {
            delaySize = needed
            delayBufL = FloatArray(delaySize)
            delayBufR = FloatArray(delaySize)
        }
        resetStates()
        return inputAudioFormat
    }

    override fun onFlush() {
        resetStates()
    }

    override fun onReset() {
        resetStates()
    }

    private fun resetStates() {
        lpLeft = 0f
        lpRight = 0f
        envelope = 0f
        delayBufL.fill(0f)
        delayBufR.fill(0f)
        writeIdx = 0
        chorusPhase = 0.0
        flangerPhase = 0.0
    }

    private fun readInterpolated(buffer: FloatArray, delaySamples: Float): Float {
        var readPos = writeIdx - delaySamples
        while (readPos < 0f) readPos += delaySize
        val idx0 = readPos.toInt() % delaySize
        val idx1 = (idx0 + 1) % delaySize
        val frac = readPos - readPos.toInt()
        return buffer[idx0] * (1f - frac) + buffer[idx1] * frac
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val crossfeed = isCrossfeedEnabled()
        val nightMode = isNightModeEnabled()
        val mono = isMonoEnabled()
        val balance = balanceProvider().coerceIn(-1f, 1f)
        val hasBalance = abs(balance) > 0.01f
        val chorus = isChorusEnabled()
        val flanger = isFlangerEnabled()
        val distortion = isDistortionEnabled()

        val outputBuffer = replaceOutputBuffer(remaining)

        // Fast bypass when all effects are off
        if (!crossfeed && !nightMode && !mono && !hasBalance && !chorus && !flanger && !distortion) {
            outputBuffer.put(inputBuffer)
            outputBuffer.flip()
            return
        }

        val leftGain = if (balance > 0f) 1f - balance else 1f
        val rightGain = if (balance < 0f) 1f + balance else 1f

        val threshold = 0.25f
        val ratio = 4.0f
        val makeupGain = 1.6f
        val attackCoeff = 0.01f
        val releaseCoeff = 0.0005f

        val chorusInc = 2.0 * PI * 1.2 / sampleRateHz // 1.2 Hz LFO
        val flangerInc = 2.0 * PI * 0.35 / sampleRateHz // 0.35 Hz LFO
        val twoPi = 2.0 * PI

        while (inputBuffer.remaining() >= 4) {
            var left = inputBuffer.short / 32768f
            var right = inputBuffer.short / 32768f

            // 1. Distortion (soft-clip overdrive)
            if (distortion) {
                val drive = 5.5f
                val mix = 0.65f
                val distL = tanh((left * drive).toDouble()).toFloat() * 0.7f
                val distR = tanh((right * drive).toDouble()).toFloat() * 0.7f
                left = left * (1f - mix) + distL * mix
                right = right * (1f - mix) + distR * mix
            }

            // Write dry/distorted sample to shared delay buffer for Chorus/Flanger
            var fbL = 0f
            var fbR = 0f

            if (chorus || flanger) {
                var wetL = 0f
                var wetR = 0f

                // 2. Chorus (~18-28 ms modulated delay)
                if (chorus) {
                    val lfo = (0.5 + 0.5 * sin(chorusPhase)).toFloat()
                    chorusPhase += chorusInc
                    if (chorusPhase >= twoPi) chorusPhase -= twoPi
                    val delayMs = 18f + lfo * 10f
                    val delaySamples = (delayMs * sampleRateHz / 1000f).coerceIn(1f, delaySize - 2f)
                    val dL = readInterpolated(delayBufL, delaySamples)
                    val dR = readInterpolated(delayBufR, delaySamples)
                    wetL += dL * 0.45f
                    wetR += dR * 0.45f
                }

                // 3. Flanger (~1-5 ms modulated delay with feedback)
                if (flanger) {
                    val lfo = (0.5 + 0.5 * sin(flangerPhase)).toFloat()
                    flangerPhase += flangerInc
                    if (flangerPhase >= twoPi) flangerPhase -= twoPi
                    val delayMs = 1.0f + lfo * 4.5f
                    val delaySamples = (delayMs * sampleRateHz / 1000f).coerceIn(1f, delaySize - 2f)
                    val dL = readInterpolated(delayBufL, delaySamples)
                    val dR = readInterpolated(delayBufR, delaySamples)
                    wetL += dL * 0.5f
                    wetR += dR * 0.5f
                    fbL = dL * 0.45f
                    fbR = dR * 0.45f
                }

                delayBufL[writeIdx] = (left + fbL).coerceIn(-1f, 1f)
                delayBufR[writeIdx] = (right + fbR).coerceIn(-1f, 1f)
                writeIdx = (writeIdx + 1) % delaySize

                left = left * 0.78f + wetL
                right = right * 0.78f + wetR
            }

            // 4. Headphone Crossfeed
            if (crossfeed) {
                lpLeft += 0.1f * (left - lpLeft)
                lpRight += 0.1f * (right - lpRight)
                val newLeft = left * 0.85f + lpRight * 0.28f
                val newRight = right * 0.85f + lpLeft * 0.28f
                left = newLeft
                right = newRight
            }

            // 5. Night Mode (dynamic range compression)
            if (nightMode) {
                val peak = maxOf(abs(left), abs(right))
                val coeff = if (peak > envelope) attackCoeff else releaseCoeff
                envelope += coeff * (peak - envelope)
                var gain = makeupGain
                if (envelope > threshold) {
                    val compressed = threshold + (envelope - threshold) / ratio
                    gain = min(makeupGain, (compressed / envelope) * makeupGain)
                }
                left *= gain
                right *= gain
            }

            // 6. Mono Audio
            if (mono) {
                val mid = (left + right) * 0.5f
                left = mid
                right = mid
            }

            // 7. Audio Balance
            if (hasBalance) {
                left *= leftGain
                right *= rightGain
            }

            outputBuffer.putShort((left.coerceIn(-1f, 1f) * 32767f).toInt().toShort())
            outputBuffer.putShort((right.coerceIn(-1f, 1f) * 32767f).toInt().toShort())
        }

        // Safely consume any leftover bytes (fewer than 4 bytes)
        while (inputBuffer.hasRemaining()) {
            outputBuffer.put(inputBuffer.get())
        }

        outputBuffer.flip()
    }
}
