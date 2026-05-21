package com.example.utils

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

object SoundFX {
    private val scope = CoroutineScope(Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    fun playClick() {
        scope.launch {
            try {
                val durationMs = 50
                val numSamples = (SAMPLE_RATE * (durationMs / 1000f)).toInt()
                val buffer = ShortArray(numSamples)
                
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val progress = i.toDouble() / numSamples
                    // Ultra-crisp anime click sweep (900Hz sliding swiftly down to 300Hz)
                    val freq = 900.0 - (600.0 * progress)
                    val angle = 2.0 * PI * freq * t
                    // Soft cosine bubble envelope to prevent speaker popping/clicking
                    val envelope = sin(progress * PI)
                    buffer[i] = (sin(angle) * 15000.0 * envelope).toInt().toShort()
                }

                playBuffer(buffer)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playSlash() {
        scope.launch {
            try {
                val durationMs = 300
                val numSamples = (SAMPLE_RATE * (durationMs / 1000f)).toInt()
                val buffer = ShortArray(numSamples)
                
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val progress = i.toDouble() / numSamples
                    // Exponential diving blade slice frequency sweep
                    val freq = 1600.0 * Math.exp(-4.5 * progress) + 80.0
                    val angle = 2.0 * PI * freq * t
                    
                    // Modulated digital white noise overlay
                    val noiseAmt = 0.20 * (1.0 - progress)
                    val noise = (Math.random() * 2.0 - 1.0) * noiseAmt
                    
                    val sineWave = sin(angle)
                    val waveValue = (sineWave * (1.0 - noiseAmt)) + noise

                    // Custom exponential decay curve envelope
                    val envelope = if (progress < 0.05) progress / 0.05 else (1.0 - progress)
                    buffer[i] = (waveValue * 22000.0 * envelope).toInt().toShort()
                }

                playBuffer(buffer)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playError() {
        scope.launch {
            try {
                val durationMs = 250
                val numSamples = (SAMPLE_RATE * (durationMs / 1000f)).toInt()
                val buffer = ShortArray(numSamples)
                
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val progress = i.toDouble() / numSamples
                    
                    // Duel discordance frequencies creating a glitching "sys reject" buzz
                    val freq1 = 135.0
                    val freq2 = 139.0
                    
                    val wave1 = if (sin(2.0 * PI * freq1 * t) >= 0) 1.0 else -1.0
                    val wave2 = if (sin(2.0 * PI * freq2 * t) >= 0) 1.0 else -1.0
                    
                    val combinedValue = (wave1 + wave2) * 0.5
                    val envelope = 1.0 - progress
                    
                    buffer[i] = (combinedValue * 11000.0 * envelope).toInt().toShort()
                }

                playBuffer(buffer)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun playBuffer(buffer: ShortArray) {
        val audioTrack = AudioTrack(
            AudioManager.STREAM_MUSIC,
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            buffer.size * 2,
            AudioTrack.MODE_STATIC
        )
        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
        
        scope.launch {
            delay(800)
            try {
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                // Ignore lifecycle cleanup interrupts
            }
        }
    }
}
