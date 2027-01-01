package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural commercial-safe fantasy music & crystal SFX synthesizer using Android AudioTrack.
 * No third-party copyrighted audio files required; supports seamless per-realm loops and Boss mode.
 */
class GameAudioEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopMusic() else startMusicLoop(currentBaseFreq, currentIsBoss)
        }

    @Volatile
    var sfxEnabled: Boolean = true

    private var currentBaseFreq: Double = 261.63
    private var currentIsBoss: Boolean = false
    private var isPaused: Boolean = false

    fun setMusicContext(baseFreqHz: Double, isBoss: Boolean) {
        if (currentBaseFreq == baseFreqHz && currentIsBoss == isBoss && musicJob?.isActive == true) {
            return
        }
        currentBaseFreq = baseFreqHz
        currentIsBoss = isBoss
        if (musicEnabled && !isPaused) {
            startMusicLoop(baseFreqHz, isBoss)
        }
    }

    fun pause() {
        isPaused = true
        stopMusic()
    }

    fun resume() {
        isPaused = false
        if (musicEnabled) {
            startMusicLoop(currentBaseFreq, currentIsBoss)
        }
    }

    fun release() {
        stopMusic()
    }

    private fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun startMusicLoop(baseFreq: Double, isBoss: Boolean) {
        stopMusic()
        if (!musicEnabled || isPaused) return

        musicJob = scope.launch {
            val scale = if (isBoss) {
                doubleArrayOf(1.0, 1.189, 1.335, 1.498, 1.587, 1.782, 2.0) // Dramatic minor
            } else {
                doubleArrayOf(1.0, 1.122, 1.260, 1.498, 1.682, 2.0, 2.245) // Ethereal pentatonic
            }
            val pattern = if (isBoss) {
                intArrayOf(0, 3, 2, 4, 1, 5, 3, 6)
            } else {
                intArrayOf(0, 2, 4, 3, 5, 4, 2, 1)
            }
            val stepDurationMs = if (isBoss) 380L else 640L
            var step = 0
            while (isActive && musicEnabled && !isPaused) {
                val note = baseFreq * scale[pattern[step % pattern.size]]
                val durSec = if (isBoss) 0.42 else 0.95
                val vol = if (isBoss) 0.085 else 0.065
                playToneInternal(note, durSec, vol, softAttack = true, harmonic = true)
                step++
                delay(stepDurationMs)
            }
        }
    }

    fun playClick() = playSfx { playToneInternal(740.0, 0.055, 0.14, softAttack = false, harmonic = false) }
    fun playSwap() = playSfx {
        playToneInternal(480.0, 0.06, 0.13, false, false)
        playToneInternal(620.0, 0.07, 0.11, false, false)
    }
    fun playInvalidSwap() = playSfx { playToneInternal(195.0, 0.14, 0.15, false, false) }

    fun playMatch(chainDepth: Int) = playSfx {
        val boost = 1.0 + (chainDepth.coerceIn(1, 7) - 1) * 0.12
        playToneInternal(523.25 * boost, 0.14, 0.16, false, true)
        delay(55)
        playToneInternal(659.25 * boost, 0.18, 0.15, false, true)
    }

    fun playBlast() = playSfx {
        playToneInternal(310.0, 0.24, 0.20, false, true)
        playToneInternal(620.0, 0.22, 0.16, false, true)
        playToneInternal(930.0, 0.18, 0.12, true, false)
    }

    fun playReward() = playSfx {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5)
        notes.forEachIndexed { idx, f ->
            playToneInternal(f, 0.22 + idx * 0.04, 0.16, false, true)
            delay(85)
        }
    }

    fun playVictory() = playSfx {
        val notes = doubleArrayOf(392.0, 523.25, 659.25, 783.99, 1046.5)
        notes.forEach { f ->
            playToneInternal(f, 0.34, 0.18, false, true)
            delay(95)
        }
    }

    fun playDefeat() = playSfx {
        val notes = doubleArrayOf(392.0, 349.23, 311.13, 261.63)
        notes.forEach { f ->
            playToneInternal(f, 0.28, 0.15, true, false)
            delay(130)
        }
    }

    private fun playSfx(block: suspend () -> Unit) {
        if (!sfxEnabled) return
        scope.launch {
            runCatching { block() }
        }
    }

    private fun playToneInternal(
        freqHz: Double,
        durationSec: Double,
        volume: Double,
        softAttack: Boolean,
        harmonic: Boolean
    ) {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(128)
        val buffer = ShortArray(count)
        val attackSamples = if (softAttack) (count * 0.16).toInt().coerceAtLeast(16) else (count * 0.03).toInt().coerceAtLeast(8)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = when {
                i < attackSamples -> i.toDouble() / attackSamples
                else -> exp(-4.2 * (i - attackSamples).toDouble() / (count - attackSamples).coerceAtLeast(1))
            }
            var sample = sin(2.0 * PI * freqHz * t)
            if (harmonic) {
                sample = sample * 0.72 + sin(2.0 * PI * (freqHz * 2.0) * t) * 0.20 + sin(2.0 * PI * (freqHz * 3.0) * t) * 0.08
            }
            val value = (sample * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer[i] = value.toShort()
        }

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(buffer.size * 2)
                .build()
        }.getOrNull() ?: return

        try {
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((durationSec * 1000).toLong().coerceAtLeast(40L))
        } catch (_: Throwable) {
            // Safely ignore audio interruption during pause/exit
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }
}
