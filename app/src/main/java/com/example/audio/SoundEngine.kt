package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.WorldTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SfxType {
    CLICK,
    JUMP,
    LAND,
    SLIDE,
    COIN,
    COLLISION,
    SHIELD,
    MAGNET,
    SPEED_BOOST,
    WINGS,
    GAME_OVER,
    CELEBRATION,
    FOOTSTEP
}

class SoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (value) startMusicLoop() else stopMusicLoop()
        }

    @Volatile
    var vibrationEnabled: Boolean = true

    @Volatile
    private var currentTheme: WorldTheme? = null

    private var musicJob: Job? = null
    private val sfxCache: Map<SfxType, ShortArray> by lazy { buildSfxBank() }

    fun setMusicWorld(world: WorldTheme?) {
        currentTheme = world
        if (musicEnabled && musicJob?.isActive != true) {
            startMusicLoop()
        }
    }

    fun startMusicLoop() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            try {
                track.play()
                var stepIndex = 0
                val stepSamples = (sampleRate * 0.165f).toInt()
                val buffer = ShortArray(stepSamples)

                while (isActive && musicEnabled) {
                    val melody = melodyFor(currentTheme)
                    val bass = bassFor(currentTheme)
                    val noteHz = melody[stepIndex % melody.size]
                    val bassHz = bass[(stepIndex / 2) % bass.size]

                    for (i in 0 until stepSamples) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-t * 9.5)
                        val bassEnv = exp(-t * 4.5)
                        val lead = if (noteHz > 0.0) {
                            (sin(2.0 * PI * noteHz * t) * 0.65 +
                                sin(4.0 * PI * noteHz * t) * 0.22) * env
                        } else 0.0
                        val low = sin(2.0 * PI * bassHz * t) * 0.35 * bassEnv
                        val sample = ((lead + low) * 0.22 * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[i] = sample.toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                    stepIndex++
                }
            } catch (_: Throwable) {
                // Ignore audio hardware interruption gracefully
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playSfx(type: SfxType) {
        if (!soundEnabled) return
        val pcm = sfxCache[type] ?: return
        scope.launch {
            playPcmOneShot(pcm)
        }
    }

    fun vibrate(durationMs: Long = 35L) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun release() {
        stopMusicLoop()
    }

    private fun playPcmOneShot(pcm: ShortArray) {
        val byteLen = pcm.size * 2
        val track = try {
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
                .setBufferSizeInBytes(byteLen.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (_: Throwable) {
            return
        }

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val ms = (pcm.size * 1000L / sampleRate) + 40L
            Thread.sleep(ms)
        } catch (_: Throwable) {
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun melodyFor(world: WorldTheme?): DoubleArray = when (world) {
        null -> doubleArrayOf(523.25, 659.25, 783.99, 659.25, 880.0, 783.99, 659.25, 587.33)
        WorldTheme.SKY_WORLD -> doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 783.99, 659.25, 783.99)
        WorldTheme.JUNGLE_WORLD -> doubleArrayOf(440.0, 523.25, 587.33, 659.25, 587.33, 523.25, 392.0, 440.0)
        WorldTheme.CANDY_WORLD -> doubleArrayOf(659.25, 783.99, 880.0, 1046.5, 880.0, 783.99, 659.25, 783.99)
        WorldTheme.SNOW_WORLD -> doubleArrayOf(587.33, 739.99, 880.0, 739.99, 659.25, 587.33, 493.88, 587.33)
        WorldTheme.LAVA_WORLD -> doubleArrayOf(329.63, 392.0, 440.0, 466.16, 440.0, 392.0, 329.63, 293.66)
        WorldTheme.NEON_CITY -> doubleArrayOf(523.25, 622.25, 783.99, 932.33, 783.99, 622.25, 523.25, 466.16)
    }

    private fun bassFor(world: WorldTheme?): DoubleArray = when (world) {
        WorldTheme.LAVA_WORLD -> doubleArrayOf(110.0, 110.0, 130.81, 123.47)
        WorldTheme.NEON_CITY -> doubleArrayOf(130.81, 155.56, 174.61, 196.0)
        else -> doubleArrayOf(130.81, 164.81, 196.0, 146.83)
    }

    private fun buildSfxBank(): Map<SfxType, ShortArray> = mapOf(
        SfxType.CLICK to synthSweep(0.06f, 620.0, 880.0, 0.35),
        SfxType.JUMP to synthSweep(0.16f, 280.0, 760.0, 0.45),
        SfxType.LAND to synthSweep(0.09f, 220.0, 110.0, 0.35),
        SfxType.SLIDE to synthSweep(0.14f, 440.0, 190.0, 0.32),
        SfxType.COIN to synthArp(0.14f, doubleArrayOf(987.77, 1318.51), 0.42),
        SfxType.COLLISION to synthBoing(0.24f, 240.0, 0.55),
        SfxType.SHIELD to synthArp(0.26f, doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 0.42),
        SfxType.MAGNET to synthSweep(0.20f, 380.0, 920.0, 0.40),
        SfxType.SPEED_BOOST to synthSweep(0.25f, 320.0, 1280.0, 0.46),
        SfxType.WINGS to synthArp(0.28f, doubleArrayOf(587.33, 739.99, 880.0, 1174.66), 0.42),
        SfxType.GAME_OVER to synthArp(0.45f, doubleArrayOf(523.25, 440.0, 349.23, 261.63), 0.45),
        SfxType.CELEBRATION to synthArp(0.42f, doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 0.48),
        SfxType.FOOTSTEP to synthSweep(0.045f, 180.0, 120.0, 0.18)
    )

    private fun synthSweep(durationSec: Float, startHz: Double, endHz: Double, gain: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * p
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - p) * exp(-p * 2.0)
            out[i] = (sin(phase) * env * gain * Short.MAX_VALUE)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthBoing(durationSec: Float, baseHz: Double, gain: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toDouble() / count
            val wobble = baseHz * (1.0 + 0.45 * sin(2.0 * PI * 14.0 * p)) * (1.0 - 0.35 * p)
            phase += 2.0 * PI * wobble / sampleRate
            val env = exp(-p * 3.5)
            out[i] = (sin(phase) * env * gain * Short.MAX_VALUE)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthArp(durationSec: Float, notes: DoubleArray, gain: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        val seg = (count / notes.size).coerceAtLeast(1)
        for (i in 0 until count) {
            val idx = (i / seg).coerceAtMost(notes.lastIndex)
            val localP = (i % seg).toDouble() / seg
            val t = i.toDouble() / sampleRate
            val env = exp(-localP * 3.0)
            val s = sin(2.0 * PI * notes[idx] * t) + 0.25 * sin(4.0 * PI * notes[idx] * t)
            out[i] = (s * 0.8 * env * gain * Short.MAX_VALUE)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }
}
