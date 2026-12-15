package com.example.util

import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.os.Build
import android.speech.RecognizerIntent
import com.example.data.model.AppLanguage
import java.io.File

/**
 * Fast, ultra-compact on-device speech recorder capturing low-bitrate AAC/M4A voice audio
 * (~2 KB/sec) with hardware voice-recognition AGC so Gemini AI parses & fills the bill
 * within 1–5 seconds of tapping Stop.
 */
class VoiceAudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L

    val isRecording: Boolean
        get() = recorder != null

    fun startRecording(): Result<Unit> {
        // Try VOICE_RECOGNITION source first (hardware noise suppression & clear speech gain),
        // falling back to standard MIC if an OEM blocks VOICE_RECOGNITION.
        val firstAttempt = startWithSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
        if (firstAttempt.isSuccess) return firstAttempt
        return startWithSource(MediaRecorder.AudioSource.MIC)
    }

    private fun startWithSource(audioSource: Int): Result<Unit> {
        return try {
            cancelAndRelease()
            val file = File(context.cacheDir, "hip_voice_${System.currentTimeMillis()}.m4a")
            outputFile = file

            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            mr.setAudioSource(audioSource)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioSamplingRate(16000)
            mr.setAudioEncodingBitRate(16000)
            mr.setAudioChannels(1)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()

            recorder = mr
            startTimeMs = System.currentTimeMillis()
            Result.success(Unit)
        } catch (e: Exception) {
            cancelAndRelease()
            Result.failure(e)
        }
    }

    fun readAmplitudeNormalized(): Float {
        return try {
            val amp = recorder?.maxAmplitude ?: 0
            (amp / 12000f).coerceIn(0f, 1f)
        } catch (_: Exception) {
            0f
        }
    }

    fun elapsedSeconds(): Int {
        if (startTimeMs <= 0L) return 0
        return ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt().coerceAtLeast(0)
    }

    fun stopAndReadBytes(): Result<ByteArray> {
        val mr = recorder ?: return Result.failure(IllegalStateException("Recorder not active"))
        val file = outputFile
        val durationMs = System.currentTimeMillis() - startTimeMs
        recorder = null
        outputFile = null
        startTimeMs = 0L

        return try {
            try {
                mr.stop()
            } catch (stopErr: RuntimeException) {
                file?.delete()
                return Result.failure(IllegalStateException("TOO_SHORT", stopErr))
            } finally {
                try {
                    mr.reset()
                    mr.release()
                } catch (_: Exception) {
                    // Ignore release failure
                }
            }

            if (durationMs < 350L || file == null || !file.exists() || file.length() < 300L) {
                file?.delete()
                return Result.failure(IllegalStateException("TOO_SHORT"))
            }

            val bytes = file.readBytes()
            file.delete()
            Result.success(bytes)
        } catch (e: Exception) {
            file?.delete()
            Result.failure(e)
        }
    }

    fun cancelAndRelease() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
            // Ignore stop errors when cancelling
        }
        try {
            recorder?.reset()
            recorder?.release()
        } catch (_: Exception) {
            // Ignore release errors
        }
        recorder = null
        outputFile?.delete()
        outputFile = null
        startTimeMs = 0L
    }

    companion object {
        fun buildSystemVoiceIntent(language: AppLanguage, prompt: String): Intent {
            return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.speechLocale)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.speechLocale)
                putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            }
        }
    }
}
