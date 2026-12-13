package com.example.studio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class ImportedMediaResult(
    val filePath: String,
    val displayName: String,
    val isVideo: Boolean,
    val durationMs: Long
)

object StudioMediaHelper {

    fun copyUriToInternalMedia(
        context: Context,
        uri: Uri,
        defaultPrefix: String
    ): ImportedMediaResult? = runCatching {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri).orEmpty()
        var displayName = "${defaultPrefix}_${System.currentTimeMillis()}"
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val raw = c.getString(idx)
                    if (!raw.isNullOrBlank()) displayName = raw
                }
            }
        }
        val ext = displayName.substringAfterLast('.', "").takeIf { it.length in 1..5 }
            ?: when {
                mime.startsWith("video/") -> "mp4"
                mime.startsWith("audio/") -> "m4a"
                else -> "jpg"
            }
        val dir = File(context.filesDir, "studio_media").apply { mkdirs() }
        val outFile = File(dir, "${defaultPrefix}_${System.currentTimeMillis()}.$ext")
        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null

        val isVideo = mime.startsWith("video/") ||
            ext.lowercase() in setOf("mp4", "mov", "mkv", "webm", "3gp")
        val durationMs = if (isVideo || mime.startsWith("audio/") || ext.lowercase() in setOf("mp3", "wav", "m4a", "aac", "ogg")) {
            extractDurationMs(outFile.absolutePath)
        } else 5_000L

        ImportedMediaResult(
            filePath = outFile.absolutePath,
            displayName = displayName.substringBeforeLast('.').ifBlank { defaultPrefix },
            isVideo = isVideo,
            durationMs = durationMs.coerceIn(1_500L, 60_000L)
        )
    }.getOrNull()

    fun extractDurationMs(filePath: String): Long = runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(filePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 5_000L
        } finally {
            retriever.release()
        }
    }.getOrDefault(5_000L)

    fun decodeSampledBitmap(filePath: String, maxDim: Int = 1080): Bitmap? = runCatching {
        val file = File(filePath)
        if (!file.exists()) return null
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(filePath, opts)
        var inSampleSize = 1
        val largest = maxOf(opts.outWidth, opts.outHeight)
        while (largest / inSampleSize > maxDim) {
            inSampleSize *= 2
        }
        BitmapFactory.decodeFile(
            filePath,
            BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        )
    }.getOrNull()

    suspend fun ensureBuiltInBeatWav(
        context: Context,
        preset: BuiltInBeatPreset,
        durationMs: Long = 16_000L
    ): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "studio_beats").apply { mkdirs() }
        val file = File(dir, "beat_${preset.id}_v1.wav")
        if (file.exists() && file.length() > 1024L) {
            return@withContext file.absolutePath
        }
        generateBeatWav(file, preset, durationMs)
        file.absolutePath
    }

    private fun generateBeatWav(file: File, preset: BuiltInBeatPreset, durationMs: Long) {
        val sampleRate = 22050
        val numChannels = 1
        val bitsPerSample = 16
        val totalSamples = ((durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(sampleRate)
        val pcmBytes = ByteArray(totalSamples * 2)
        val buf = ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN)

        val secPerBeat = 60.0 / preset.bpm.toDouble()
        val bassNotes = when (preset.id) {
            "cyber_pulse" -> doubleArrayOf(55.0, 55.0, 65.4, 73.4)
            "lofi_chill" -> doubleArrayOf(110.0, 98.0, 87.3, 98.0)
            "trap_drop" -> doubleArrayOf(43.65, 43.65, 51.91, 49.0)
            else -> doubleArrayOf(65.4, 55.0, 49.0, 55.0)
        }

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val beatFloat = t / secPerBeat
            val beatIdx = beatFloat.toInt()
            val beatPhase = (beatFloat - beatIdx) * secPerBeat

            // Kick on beats 0, 2 (or every beat for cyber/trap)
            val hasKick = when (preset.id) {
                "cyber_pulse" -> true
                "trap_drop" -> (beatIdx % 4 == 0 || beatIdx % 4 == 2)
                else -> (beatIdx % 2 == 0)
            }
            val kick = if (hasKick && beatPhase < 0.22) {
                val freq = 42.0 + 115.0 * exp(-beatPhase * 28.0)
                sin(2.0 * PI * freq * beatPhase) * exp(-beatPhase * 14.0) * 0.55
            } else 0.0

            // Snare/clap on off-beats
            val hasSnare = (beatIdx % 2 == 1)
            val snare = if (hasSnare && beatPhase < 0.14) {
                val noise = sin(i * 12.9898) * sin(i * 78.233)
                noise * exp(-beatPhase * 26.0) * 0.25
            } else 0.0

            // Hi-hat on 8th notes
            val eighthPhase = ((t / (secPerBeat * 0.5)) % 1.0) * (secPerBeat * 0.5)
            val hat = if (eighthPhase < 0.045) {
                sin(i * 91.7) * exp(-eighthPhase * 75.0) * 0.12
            } else 0.0

            // Warm synth bass / chord tone
            val bassFreq = bassNotes[(beatIdx / 2) % bassNotes.size]
            val synth = sin(2.0 * PI * bassFreq * t) * 0.24 +
                sin(2.0 * PI * bassFreq * 2.0 * t) * 0.08

            val mixed = (kick + snare + hat + synth).coerceIn(-0.95, 0.95)
            buf.putShort((mixed * 32767.0).toInt().toShort())
        }

        FileOutputStream(file).use { out ->
            val byteRate = sampleRate * numChannels * bitsPerSample / 8
            val dataSize = pcmBytes.size
            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("RIFF".toByteArray())
                putInt(36 + dataSize)
                put("WAVE".toByteArray())
                put("fmt ".toByteArray())
                putInt(16)
                putShort(1)
                putShort(numChannels.toShort())
                putInt(sampleRate)
                putInt(byteRate)
                putShort((numChannels * bitsPerSample / 8).toShort())
                putShort(bitsPerSample.toShort())
                put("data".toByteArray())
                putInt(dataSize)
            }
            out.write(header.array())
            out.write(pcmBytes)
        }
    }
}

object StudioBitmapCache {
    private val imageCache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun getImageBitmap(path: String, maxDim: Int = 1080): Bitmap? {
        val key = "img:$path:$maxDim"
        imageCache.get(key)?.let { return it }
        val bmp = StudioMediaHelper.decodeSampledBitmap(path, maxDim) ?: return null
        imageCache.put(key, bmp)
        return bmp
    }

    fun getVideoFrame(path: String, timeMs: Long, maxDim: Int = 720): Bitmap? {
        // Quantize to 120ms buckets so scrubbing & playback reuse decoded frames cleanly
        val bucketMs = (timeMs / 120L) * 120L
        val key = "vid:$path:$bucketMs:$maxDim"
        imageCache.get(key)?.let { return it }
        return runCatching {
            val file = File(path)
            if (!file.exists()) return null
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(path)
                val raw = retriever.getFrameAtTime(
                    bucketMs * 1000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                ) ?: retriever.frameAtTime ?: return null
                val scaled = scaleBitmapDown(raw, maxDim)
                if (scaled !== raw) raw.recycle()
                imageCache.put(key, scaled)
                scaled
            } finally {
                retriever.release()
            }
        }.getOrNull()
    }

    private fun scaleBitmapDown(src: Bitmap, maxDim: Int): Bitmap {
        val maxSide = maxOf(src.width, src.height)
        if (maxSide <= maxDim) return src
        val ratio = maxDim.toFloat() / maxSide.toFloat()
        val w = (src.width * ratio).toInt().coerceAtLeast(1)
        val h = (src.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, w, h, true)
    }
}
