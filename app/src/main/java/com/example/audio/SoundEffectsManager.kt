package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectsManager {
  private val executor = Executors.newSingleThreadExecutor()
  @Volatile
  var enabled: Boolean = true

  fun playJump() = playToneSweep(startFreq = 320.0, endFreq = 580.0, durationMs = 95, volume = 0.24)

  fun playDoubleJump() = playToneSweep(startFreq = 480.0, endFreq = 860.0, durationMs = 110, volume = 0.26)

  fun playSlide() = playToneSweep(startFreq = 260.0, endFreq = 130.0, durationMs = 90, volume = 0.18)

  fun playAcorn(combo: Int) {
    val scale = listOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.5)
    val freq = scale[(combo - 1).coerceIn(0, scale.lastIndex)]
    playToneSweep(startFreq = freq, endFreq = freq * 1.18, durationMs = 85, volume = 0.25)
  }

  fun playPowerUp() {
    if (!enabled) return
    executor.execute {
      playSync(523.25, 659.25, 75, 0.25)
      playSync(783.99, 1046.5, 110, 0.28)
    }
  }

  fun playShieldBreak() = playToneSweep(startFreq = 620.0, endFreq = 210.0, durationMs = 160, volume = 0.30)

  fun playCrash() = playToneSweep(startFreq = 190.0, endFreq = 62.0, durationMs = 240, volume = 0.35)

  private fun playToneSweep(
    startFreq: Double,
    endFreq: Double,
    durationMs: Int,
    volume: Double,
  ) {
    if (!enabled) return
    executor.execute {
      playSync(startFreq, endFreq, durationMs, volume)
    }
  }

  private fun playSync(
    startFreq: Double,
    endFreq: Double,
    durationMs: Int,
    volume: Double,
  ) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationMs / 1000).coerceAtLeast(1)
    val buffer = ShortArray(numSamples)
    var phase = 0.0
    for (i in 0 until numSamples) {
      val t = i.toDouble() / numSamples
      val freq = startFreq + (endFreq - startFreq) * t
      val env = (1.0 - t) * exp(-2.2 * t)
      phase += 2.0 * PI * freq / sampleRate
      val sample = sin(phase) * env * volume
      buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }

    runCatching {
      val minBufferSize = AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      )
      val track = AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build(),
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build(),
        )
        .setBufferSizeInBytes(maxOf(minBufferSize, buffer.size * 2))
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(buffer, 0, buffer.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 15L)
      track.stop()
      track.release()
    }
  }

  fun release() {
    executor.shutdownNow()
  }
}
