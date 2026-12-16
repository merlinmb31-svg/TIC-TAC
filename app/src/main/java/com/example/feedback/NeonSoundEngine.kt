package com.example.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.viewmodel.FeedbackEvent
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Lightweight, zero-dependency local PCM synthesizer for crisp neon gaming audio cues.
 * Requires no Android permissions and gracefully degrades if audio hardware is unavailable.
 */
class NeonSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun play(event: FeedbackEvent) {
        scope.launch {
            runCatching {
                val samples = when (event) {
                    FeedbackEvent.MOVE_X -> synthesizeSweep(
                        startHz = 520.0,
                        endHz = 740.0,
                        durationMs = 75,
                        amplitude = 0.24
                    )
                    FeedbackEvent.MOVE_O -> synthesizeSweep(
                        startHz = 360.0,
                        endHz = 490.0,
                        durationMs = 80,
                        amplitude = 0.24
                    )
                    FeedbackEvent.WIN -> concatenateNotes(
                        listOf(
                            Triple(523.25, 523.25, 85),
                            Triple(659.25, 659.25, 85),
                            Triple(783.99, 1046.50, 170)
                        ),
                        amplitude = 0.28
                    )
                    FeedbackEvent.LOSS -> concatenateNotes(
                        listOf(
                            Triple(392.0, 360.0, 110),
                            Triple(311.13, 246.94, 180)
                        ),
                        amplitude = 0.24
                    )
                    FeedbackEvent.DRAW -> concatenateNotes(
                        listOf(
                            Triple(440.0, 440.0, 80),
                            Triple(440.0, 440.0, 110)
                        ),
                        amplitude = 0.20,
                        gapMs = 45
                    )
                    FeedbackEvent.BUTTON_TAP -> synthesizeSweep(
                        startHz = 680.0,
                        endHz = 780.0,
                        durationMs = 32,
                        amplitude = 0.14
                    )
                }
                playPcm(samples)
            }
        }
    }

    fun release() {
        scope.cancel()
    }

    private fun synthesizeSweep(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        amplitude: Double
    ): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        val buffer = ShortArray(sampleCount)
        var phase = 0.0
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleCount.coerceAtLeast(1)
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE

            // Smooth attack and exponential release envelope to avoid clicks
            val attack = (i / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
            val release = (1.0 - t) * (1.0 - t)
            val envelope = attack * release

            val wave = sin(phase) * 0.78 + sin(phase * 2.0) * 0.22
            val sample = (wave * envelope * amplitude * Short.MAX_VALUE).toInt()
            buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun concatenateNotes(
        notes: List<Triple<Double, Double, Int>>,
        amplitude: Double,
        gapMs: Int = 20
    ): ShortArray {
        val gapSamples = (SAMPLE_RATE * gapMs) / 1000
        val chunks = notes.map { (startHz, endHz, durationMs) ->
            synthesizeSweep(startHz, endHz, durationMs, amplitude)
        }
        val totalSize = chunks.sumOf { it.size } + gapSamples * (chunks.size - 1).coerceAtLeast(0)
        val combined = ShortArray(totalSize)
        var cursor = 0
        chunks.forEachIndexed { index, chunk ->
            chunk.copyInto(combined, destinationOffset = cursor)
            cursor += chunk.size
            if (index < chunks.lastIndex) {
                cursor += gapSamples
            }
        }
        return combined
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        val byteSize = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteSize)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 40L
            Thread.sleep(durationMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
