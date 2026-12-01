package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class FeedbackHelper(private val context: Context) {

    fun playTimerComplete(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            runCatching {
                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
            }
        }
        if (hapticsEnabled) {
            vibratePattern(longArrayOf(0, 120, 80, 180))
        }
    }

    fun playPhaseSwitch(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            runCatching {
                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
                toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 180)
            }
        }
        if (hapticsEnabled) {
            vibrateOneShot(90L)
        }
    }

    fun playPrCelebration(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            runCatching {
                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
                toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260)
            }
        }
        if (hapticsEnabled) {
            vibratePattern(longArrayOf(0, 70, 50, 70, 50, 140))
        }
    }

    private fun vibrateOneShot(durationMs: Long) {
        runCatching {
            val vibrator = getVibrator() ?: return
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            }
        }
    }

    private fun vibratePattern(timings: LongArray) {
        runCatching {
            val vibrator = getVibrator() ?: return
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
