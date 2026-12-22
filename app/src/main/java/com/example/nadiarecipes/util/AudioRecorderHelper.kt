package com.example.nadiarecipes.util

import android.content.Context
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

class AudioRecorderHelper(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var currentAudioFile: File? = null
    private var isRecording = false
    private var isPaused = false
    private var audioFocusRequest: AudioFocusRequest? = null
    var onAutoPaused: (() -> Unit)? = null

    interface OnRecordingListener {
        fun onRecordingStarted(audioFile: File)
        fun onRecordingStopped(audioFile: File)
        fun onError(message: String)
    }

    private fun abandonFocus() {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            audioFocusRequest = null
        } catch (_: Exception) {
        }
    }

    fun forceRelease() {
        try {
            mediaRecorder?.reset()
        } catch (_: Exception) {
        }
        try {
            mediaRecorder?.release()
        } catch (_: Exception) {
        }
        mediaRecorder = null
        isRecording = false
        isPaused = false
        abandonFocus()
    }

    private fun requestFocus() {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                .setOnAudioFocusChangeListener { focusChange ->
                    when (focusChange) {
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                        AudioManager.AUDIOFOCUS_LOSS -> {
                            if (pauseRecording()) {
                                onAutoPaused?.invoke()
                            }
                        }
                    }
                }
                .build()
            audioFocusRequest = req
            am.requestAudioFocus(req)
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Failed to request audio focus", e)
        }
    }

    fun startRecording(listener: OnRecordingListener): Boolean {
        val outputDir = context.filesDir.resolve("audio_recordings")
        if (!outputDir.exists()) outputDir.mkdirs()
        val outFile = File(outputDir, "recipe_${System.currentTimeMillis()}.m4a")
        return startRecordingToFile(outFile, listener)
    }

    fun startRecordingToFile(outputFile: File, listener: OnRecordingListener): Boolean {
        forceRelease()

        return try {
            outputFile.parentFile?.let { if (!it.exists()) it.mkdirs() }
            currentAudioFile = outputFile

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(128000)
                setAudioChannels(1)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }

            mediaRecorder = recorder
            isRecording = true
            isPaused = false
            requestFocus()
            listener.onRecordingStarted(outputFile)
            true
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Failed to start recording", e)
            forceRelease()
            currentAudioFile = null
            listener.onError("فشل بدء التسجيل: ${e.message}")
            false
        }
    }

    fun pauseRecording(): Boolean {
        return try {
            if (mediaRecorder != null && isRecording && !isPaused) {
                mediaRecorder?.pause()
                isPaused = true
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("AudioRecorder", "pauseRecording failed", e)
            forceRelease()
            false
        }
    }

    fun resumeRecording(): Boolean {
        return try {
            if (mediaRecorder != null && isRecording && isPaused) {
                requestFocus()
                mediaRecorder?.resume()
                isPaused = false
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("AudioRecorder", "resumeRecording failed", e)
            forceRelease()
            false
        }
    }

    fun stopRecording(listener: OnRecordingListener) {
        val savedFile = currentAudioFile
        if (!isRecording || mediaRecorder == null) {
            forceRelease()
            currentAudioFile = null
            if (savedFile != null && savedFile.exists() && savedFile.length() > 1024L) {
                listener.onRecordingStopped(savedFile)
            } else {
                savedFile?.delete()
                listener.onError("ملف التسجيل فارغ أو قصير جداً — حاول تاني.")
            }
            return
        }

        try {
            mediaRecorder?.stop()
        } catch (e: RuntimeException) {
            Log.e("AudioRecorder", "RuntimeException stopping recording", e)
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Exception stopping recording", e)
        } finally {
            forceRelease()
            currentAudioFile = null
        }

        if (savedFile != null && savedFile.exists() && savedFile.length() > 1024L) {
            listener.onRecordingStopped(savedFile)
        } else {
            savedFile?.delete()
            listener.onError("ملف التسجيل فارغ أو قصير جداً — حاول تاني.")
        }
    }

    fun cancelRecording() {
        try {
            mediaRecorder?.stop()
        } catch (_: Exception) {
        }
        forceRelease()
        currentAudioFile?.delete()
        currentAudioFile = null
    }

    fun getMaxAmplitude(): Int {
        return try {
            if (isRecording && !isPaused) mediaRecorder?.maxAmplitude ?: 0 else 0
        } catch (_: Exception) {
            0
        }
    }

    fun isCurrentlyRecording(): Boolean = isRecording

    fun getIsPaused(): Boolean = isPaused

    fun getCurrentAudioFile(): File? = currentAudioFile
}