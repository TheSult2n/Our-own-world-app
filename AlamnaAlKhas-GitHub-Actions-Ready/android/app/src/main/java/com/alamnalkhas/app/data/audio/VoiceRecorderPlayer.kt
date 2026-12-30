package com.alamnalkhas.app.data.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceRecorderPlayer(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentFile: File? = null
    private var startedAtMs: Long = 0L

    fun startRecording(): File {
        val dir = File(context.filesDir, "audio").apply { mkdirs() }
        val output = File(dir, "voice_${System.currentTimeMillis()}.m4a")
        currentFile = output

        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        r.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44100)
            setAudioEncodingBitRate(64000)
            setOutputFile(output.absolutePath)
            prepare()
            start()
        }
        recorder = r
        startedAtMs = System.currentTimeMillis()
        return output
    }

    fun stopRecording(): Pair<File, Int>? {
        val file = currentFile ?: return null
        val durationSec = ((System.currentTimeMillis() - startedAtMs) / 1000L).toInt().coerceAtLeast(1)
        runCatching {
            recorder?.stop()
            recorder?.release()
        }
        recorder = null
        currentFile = null
        return if (file.exists()) file to durationSec else null
    }

    fun playUrl(url: String, onComplete: () -> Unit = {}) {
        stopPlayback()
        player = MediaPlayer().apply {
            setDataSource(url)
            setOnCompletionListener { onComplete() }
            setOnPreparedListener { start() }
            prepareAsync()
        }
    }

    fun stopPlayback() {
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
    }
}
