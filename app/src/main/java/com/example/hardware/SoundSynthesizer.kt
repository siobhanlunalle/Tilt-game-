package com.example.hardware

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundSynthesizer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    private val bouncePcm: ShortArray by lazy { generateSweep(280.0, 140.0, 0.055, 0.35) }
    private val obstaclePcm: ShortArray by lazy { generateSquareSweep(460.0, 110.0, 0.12, 0.32) }
    private val gatePcm: ShortArray by lazy { generateSweep(520.0, 820.0, 0.09, 0.30) }
    private val holePcm: ShortArray by lazy { generateSweep(420.0, 75.0, 0.30, 0.42) }
    private val winPcm: ShortArray by lazy { generateArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50), 0.44, 0.38) }
    private val gameOverPcm: ShortArray by lazy { generateSweep(260.0, 62.0, 0.38, 0.40) }
    private val uiTapPcm: ShortArray by lazy { generateSweep(700.0, 560.0, 0.025, 0.20) }

    fun playWallBounce(intensity: Float = 1f) {
        if (!enabled) return
        val gain = intensity.coerceIn(0.25f, 1f)
        playPcm(bouncePcm, gain)
    }

    fun playObstacleHit() {
        if (!enabled) return
        playPcm(obstaclePcm, 0.85f)
    }

    fun playGatePass() {
        if (!enabled) return
        playPcm(gatePcm, 0.75f)
    }

    fun playHoleFall() {
        if (!enabled) return
        playPcm(holePcm, 0.9f)
    }

    fun playLevelWin() {
        if (!enabled) return
        playPcm(winPcm, 0.95f)
    }

    fun playGameOver() {
        if (!enabled) return
        playPcm(gameOverPcm, 0.9f)
    }

    fun playUiTap() {
        if (!enabled) return
        playPcm(uiTapPcm, 0.55f)
    }

    private fun playPcm(samples: ShortArray, volume: Float) {
        scope.launch {
            runCatching {
                val byteCount = samples.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )
                if (minBuf <= 0) return@runCatching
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
                    .setBufferSizeInBytes(maxOf(byteCount, minBuf))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.setVolume(volume)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 40L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun generateSweep(
        startHz: Double,
        endHz: Double,
        durationSec: Double,
        amplitude: Double,
    ): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            val env = exp(-4.0 * t) * (1.0 - t * 0.2)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val sample = sin(phase) * env * amplitude
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateSquareSweep(
        startHz: Double,
        endHz: Double,
        durationSec: Double,
        amplitude: Double,
    ): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            val env = exp(-5.0 * t)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val raw = if (sin(phase) >= 0.0) 0.7 else -0.7
            val mixed = (raw * 0.5 + sin(phase * 1.5) * 0.5) * env * amplitude
            out[i] = (mixed * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateArpeggio(
        notesHz: DoubleArray,
        totalDurationSec: Double,
        amplitude: Double,
    ): ShortArray {
        val count = (SAMPLE_RATE * totalDurationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        val stepSize = count / notesHz.size
        var phase = 0.0
        for (i in 0 until count) {
            val noteIndex = (i / stepSize).coerceAtMost(notesHz.lastIndex)
            val localT = (i % stepSize).toDouble() / stepSize
            val freq = notesHz[noteIndex]
            val env = exp(-3.0 * localT) * (if (i > count - 300) (count - i) / 300.0 else 1.0)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val sample = (sin(phase) * 0.75 + sin(phase * 2.0) * 0.25) * env * amplitude
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
