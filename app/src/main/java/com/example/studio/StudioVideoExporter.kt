package com.example.studio

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.opengl.GLUtils
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.Surface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.coroutines.coroutineContext

data class VideoExportOutcome(
    val displayName: String,
    val outputFilePath: String,
    val mediaUriString: String?
)

object StudioVideoExporter {

    suspend fun exportToMp4(
        context: Context,
        snapshot: StudioSnapshot,
        totalDurationMs: Long,
        resolution: ExportResolution,
        fps: ExportFps,
        onFrameProgress: (currentFrame: Int, totalFrames: Int) -> Unit
    ): VideoExportOutcome = withContext(Dispatchers.Default) {
        val (rawW, rawH) = snapshot.aspectRatio.dimensions(resolution)
        // Align to multiples of 16 for broad hardware/emulator H.264 encoder compatibility
        val width = ((rawW + 8) / 16) * 16
        val height = ((rawH + 8) / 16) * 16
        val targetFps = fps.fps
        val totalFrames = (((totalDurationMs / 1000.0) * targetFps).toInt()).coerceAtLeast(1)

        val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
        val fileName = "FROCKSMOTION_${System.currentTimeMillis()}.mp4"
        val outFile = File(exportDir, fileName)

        val audioPcm = buildMixedAudioPcm(snapshot.audioClips, totalDurationMs)
        val renderer = ExportFrameRenderer(context, snapshot, totalDurationMs, width, height)

        try {
            encodeVideoAndAudio(
                outFile = outFile,
                width = width,
                height = height,
                fps = targetFps,
                totalFrames = totalFrames,
                audioPcm = audioPcm,
                renderer = renderer,
                onFrameProgress = onFrameProgress
            )
        } finally {
            renderer.release()
        }

        val mediaUri = saveToPublicMovies(context, outFile, fileName)
        VideoExportOutcome(
            displayName = fileName,
            outputFilePath = outFile.absolutePath,
            mediaUriString = mediaUri
        )
    }

    private suspend fun encodeVideoAndAudio(
        outFile: File,
        width: Int,
        height: Int,
        fps: Int,
        totalFrames: Int,
        audioPcm: ShortArray?,
        renderer: ExportFrameRenderer,
        onFrameProgress: (Int, Int) -> Unit
    ) {
        val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, (width * height * 4).coerceIn(2_000_000, 12_000_000))
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val videoCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        videoCodec.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val inputSurface = videoCodec.createInputSurface()
        val egl = EglBitmapSurface(inputSurface, width, height)
        videoCodec.start()

        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var videoTrackIndex = -1
        var muxerStarted = false

        val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val frameCanvas = Canvas(frameBitmap)
        val bufferInfo = MediaCodec.BufferInfo()
        val frameNs = 1_000_000_000L / fps

        try {
            egl.makeCurrent()
            for (frameIdx in 0 until totalFrames) {
                coroutineContext.ensureActive()
                val timeMs = (frameIdx * 1000L) / fps
                renderer.renderFrame(frameCanvas, timeMs)
                egl.drawBitmap(frameBitmap, frameIdx * frameNs)

                drainVideoEncoder(videoCodec, muxer, bufferInfo, endOfStream = false) { newFormat ->
                    if (!muxerStarted) {
                        videoTrackIndex = muxer.addTrack(newFormat)
                        if (audioPcm == null) {
                            muxer.start()
                            muxerStarted = true
                        }
                    }
                    videoTrackIndex
                }.also { track ->
                    if (track >= 0) videoTrackIndex = track
                    if (videoTrackIndex >= 0 && !muxerStarted && audioPcm == null) {
                        muxer.start()
                        muxerStarted = true
                    }
                }

                if (frameIdx % 3 == 0 || frameIdx == totalFrames - 1) {
                    onFrameProgress(frameIdx + 1, totalFrames)
                }
            }

            videoCodec.signalEndOfInputStream()
            // Drain remaining video frames; if audio exists, collect or mux sequentially
            if (audioPcm == null) {
                drainVideoEncoder(videoCodec, muxer, bufferInfo, endOfStream = true) { fmt ->
                    if (videoTrackIndex < 0) {
                        videoTrackIndex = muxer.addTrack(fmt)
                        muxer.start()
                        muxerStarted = true
                    }
                    videoTrackIndex
                }
            } else {
                // Buffer encoded video packets briefly so both tracks are added before muxer.start()
                val bufferedVideo = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()
                val tempMuxerVideoFormat = drainVideoToMemory(videoCodec, bufferInfo, bufferedVideo)
                val finalVideoFormat = tempMuxerVideoFormat ?: videoCodec.outputFormat
                videoTrackIndex = muxer.addTrack(finalVideoFormat)

                val audioBuffers = encodeAudioToMemory(audioPcm)
                val audioTrackIndex = audioBuffers.first?.let { muxer.addTrack(it) } ?: -1

                muxer.start()
                muxerStarted = true

                bufferedVideo.forEach { (bytes, info) ->
                    muxer.writeSampleData(videoTrackIndex, ByteBuffer.wrap(bytes), info)
                }
                if (audioTrackIndex >= 0) {
                    audioBuffers.second.forEach { (bytes, info) ->
                        muxer.writeSampleData(audioTrackIndex, ByteBuffer.wrap(bytes), info)
                    }
                }
            }
        } finally {
            runCatching { frameBitmap.recycle() }
            runCatching { egl.release() }
            runCatching { inputSurface.release() }
            runCatching { videoCodec.stop() }
            runCatching { videoCodec.release() }
            if (muxerStarted) {
                runCatching { muxer.stop() }
            }
            runCatching { muxer.release() }
        }
    }

    private fun drainVideoEncoder(
        codec: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        ensureTrack: (MediaFormat) -> Int
    ): Int {
        var trackIndex = -1
        while (true) {
            val status = codec.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
            if (status == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break
            } else if (status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                trackIndex = ensureTrack(codec.outputFormat)
            } else if (status >= 0) {
                val encoded = codec.getOutputBuffer(status)
                if (encoded != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0) {
                    if (trackIndex < 0) trackIndex = ensureTrack(codec.outputFormat)
                    if (trackIndex >= 0) {
                        encoded.position(bufferInfo.offset)
                        encoded.limit(bufferInfo.offset + bufferInfo.size)
                        muxer.writeSampleData(trackIndex, encoded, bufferInfo)
                    }
                }
                codec.releaseOutputBuffer(status, false)
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
            }
        }
        return trackIndex
    }

    private fun drainVideoToMemory(
        codec: MediaCodec,
        bufferInfo: MediaCodec.BufferInfo,
        out: MutableList<Pair<ByteArray, MediaCodec.BufferInfo>>
    ): MediaFormat? {
        var fmt: MediaFormat? = null
        while (true) {
            val status = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
            if (status == MediaCodec.INFO_TRY_AGAIN_LATER) {
                continue
            } else if (status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                fmt = codec.outputFormat
            } else if (status >= 0) {
                val buf = codec.getOutputBuffer(status)
                if (buf != null && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && bufferInfo.size > 0) {
                    buf.position(bufferInfo.offset)
                    buf.limit(bufferInfo.offset + bufferInfo.size)
                    val copy = ByteArray(bufferInfo.size)
                    buf.get(copy)
                    val infoCopy = MediaCodec.BufferInfo().apply {
                        set(0, copy.size, bufferInfo.presentationTimeUs, bufferInfo.flags)
                    }
                    out.add(copy to infoCopy)
                }
                codec.releaseOutputBuffer(status, false)
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
            }
        }
        return fmt
    }

    private fun encodeAudioToMemory(pcm: ShortArray): Pair<MediaFormat?, List<Pair<ByteArray, MediaCodec.BufferInfo>>> {
        val sampleRate = 22050
        val outPackets = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 1).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 96_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
        }
        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()

        var outFormat: MediaFormat? = null
        val info = MediaCodec.BufferInfo()
        var sampleIdx = 0
        var eosSent = false
        val chunkSamples = 1024

        try {
            while (true) {
                if (!eosSent) {
                    val inIdx = codec.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)!!
                        inBuf.clear()
                        if (sampleIdx >= pcm.size) {
                            codec.queueInputBuffer(inIdx, 0, 0, (sampleIdx * 1_000_000L) / sampleRate, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            eosSent = true
                        } else {
                            val count = minOf(chunkSamples, pcm.size - sampleIdx)
                            inBuf.order(ByteOrder.LITTLE_ENDIAN)
                            for (i in 0 until count) {
                                inBuf.putShort(pcm[sampleIdx + i])
                            }
                            val pts = (sampleIdx * 1_000_000L) / sampleRate
                            codec.queueInputBuffer(inIdx, 0, count * 2, pts, 0)
                            sampleIdx += count
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 5_000L)
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    outFormat = codec.outputFormat
                } else if (outIdx >= 0) {
                    val buf = codec.getOutputBuffer(outIdx)
                    if (buf != null && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0) {
                        buf.position(info.offset)
                        buf.limit(info.offset + info.size)
                        val bytes = ByteArray(info.size)
                        buf.get(bytes)
                        val infoCopy = MediaCodec.BufferInfo().apply {
                            set(0, bytes.size, info.presentationTimeUs, info.flags)
                        }
                        outPackets.add(bytes to infoCopy)
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                }
            }
        } catch (_: Throwable) {
            return null to emptyList()
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
        }
        return (outFormat ?: codec.outputFormat) to outPackets
    }

    private fun buildMixedAudioPcm(clips: List<AudioClip>, totalDurationMs: Long): ShortArray? {
        val playable = clips.filter { !it.muted && !it.filePath.isNullOrBlank() && File(it.filePath!!).exists() }
        if (playable.isEmpty()) return null

        val targetRate = 22050
        val totalSamples = ((totalDurationMs / 1000.0) * targetRate).toInt().coerceAtLeast(targetRate)
        val mix = FloatArray(totalSamples)
        var anyAudio = false

        playable.forEach { clip ->
            val src = decodeAudioToMono22k(clip.filePath!!) ?: return@forEach
            if (src.isEmpty()) return@forEach
            anyAudio = true
            val startSample = ((clip.startMs / 1000.0) * targetRate).toInt().coerceIn(0, totalSamples)
            val endSample = ((clip.endMs / 1000.0) * targetRate).toInt().coerceIn(startSample, totalSamples)
            val offsetSamples = ((clip.sourceOffsetMs / 1000.0) * targetRate).toInt().coerceAtLeast(0)

            for (i in startSample until endSample) {
                val tMs = (i * 1000L) / targetRate
                val gain = clip.resolveGainAt(tMs)
                val srcPos = (i - startSample) + offsetSamples
                val sampleVal = if (clip.sourceKind == AudioSourceKind.BUILT_IN_BEAT) {
                    src[srcPos % src.size]
                } else if (srcPos in src.indices) {
                    src[srcPos]
                } else 0
                mix[i] += (sampleVal / 32768f) * gain
            }
        }

        if (!anyAudio) return null
        return ShortArray(totalSamples) { idx ->
            (mix[idx].coerceIn(-0.98f, 0.98f) * 32767f).toInt().toShort()
        }
    }

    private fun decodeAudioToMono22k(path: String): ShortArray? = runCatching {
        if (path.lowercase().endsWith(".wav")) {
            return@runCatching readWavAsMono22k(File(path))
        }
        val extractor = MediaExtractor()
        extractor.setDataSource(path)
        var audioTrack = -1
        var trackFormat: MediaFormat? = null
        for (i in 0 until extractor.trackCount) {
            val f = extractor.getTrackFormat(i)
            val mime = f.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("audio/")) {
                audioTrack = i
                trackFormat = f
                break
            }
        }
        if (audioTrack < 0 || trackFormat == null) {
            extractor.release()
            return null
        }
        extractor.selectTrack(audioTrack)
        val mime = trackFormat.getString(MediaFormat.KEY_MIME)!!
        val srcRate = trackFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
        val srcChannels = trackFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)

        val codec = MediaCodec.createDecoderByType(mime)
        codec.configure(trackFormat, null, null, 0)
        codec.start()

        val rawSamples = mutableListOf<Short>()
        val info = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false
        val maxSamples = srcRate * 65 // cap to 65 seconds

        try {
            while (!outputDone && rawSamples.size < maxSamples) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val buf = codec.getInputBuffer(inIdx)!!
                        val read = extractor.readSampleData(buf, 0)
                        if (read < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, read, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val outIdx = codec.dequeueOutputBuffer(info, 5_000L)
                if (outIdx >= 0) {
                    val buf = codec.getOutputBuffer(outIdx)
                    if (buf != null && info.size > 0) {
                        buf.position(info.offset)
                        buf.limit(info.offset + info.size)
                        val sb = buf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        val frameCount = sb.remaining() / srcChannels
                        for (f in 0 until frameCount) {
                            var sum = 0
                            for (c in 0 until srcChannels) sum += sb.get()
                            rawSamples.add((sum / srcChannels).toShort())
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true
                }
            }
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
            runCatching { extractor.release() }
        }
        resampleMono(rawSamples.toShortArray(), srcRate, 22050)
    }.getOrNull()

    private fun readWavAsMono22k(file: File): ShortArray? = runCatching {
        val bytes = file.readBytes()
        if (bytes.size <= 44) return null
        val header = ByteBuffer.wrap(bytes, 0, 44).order(ByteOrder.LITTLE_ENDIAN)
        val channels = header.getShort(22).toInt().coerceAtLeast(1)
        val rate = header.getInt(24).coerceAtLeast(8000)
        val sb = ByteBuffer.wrap(bytes, 44, bytes.size - 44).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        val frames = sb.remaining() / channels
        val mono = ShortArray(frames) {
            var sum = 0
            for (c in 0 until channels) sum += sb.get()
            (sum / channels).toShort()
        }
        resampleMono(mono, rate, 22050)
    }.getOrNull()

    private fun resampleMono(input: ShortArray, srcRate: Int, dstRate: Int): ShortArray {
        if (input.isEmpty() || srcRate == dstRate) return input
        val outLen = ((input.size.toLong() * dstRate) / srcRate).toInt().coerceAtLeast(1)
        return ShortArray(outLen) { i ->
            val srcIdx = ((i.toLong() * srcRate) / dstRate).toInt().coerceIn(0, input.lastIndex)
            input[srcIdx]
        }
    }

    private fun saveToPublicMovies(context: Context, srcFile: File, fileName: String): String? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/FROCKSMOTION")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(srcFile).use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri.toString()
        } else {
            val moviesDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)?.apply { mkdirs() }
            if (moviesDir != null) {
                val dest = File(moviesDir, fileName)
                FileInputStream(srcFile).use { input ->
                    FileOutputStream(dest).use { out -> input.copyTo(out) }
                }
            }
            null
        }
    }.getOrNull()
}

private class EglBitmapSurface(
    surface: Surface,
    private val width: Int,
    private val height: Int
) {
    private val display: EGLDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
    private val context: EGLContext
    private val eglSurface: EGLSurface
    private val textureId: Int
    private val programId: Int
    private val vertexBuffer: FloatBuffer

    init {
        val version = IntArray(2)
        EGL14.eglInitialize(display, version, 0, version, 1)
        val attribList = intArrayOf(
            EGL14.EGL_RED_SIZE, 8,
            EGL14.EGL_GREEN_SIZE, 8,
            EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            0x3142, 1, // EGL_RECORDABLE_ANDROID
            EGL14.EGL_NONE
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        EGL14.eglChooseConfig(display, attribList, 0, configs, 0, configs.size, numConfigs, 0)
        val ctxAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
        context = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttribs, 0)
        val surfAttribs = intArrayOf(EGL14.EGL_NONE)
        eglSurface = EGL14.eglCreateWindowSurface(display, configs[0], surface, surfAttribs, 0)

        makeCurrent()

        val quad = floatArrayOf(
            -1f, -1f, 0f, 1f,
             1f, -1f, 1f, 1f,
            -1f,  1f, 0f, 0f,
             1f,  1f, 1f, 0f
        )
        vertexBuffer = ByteBuffer.allocateDirect(quad.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(quad)
            position(0)
        }

        val tex = IntArray(1)
        GLES20.glGenTextures(1, tex, 0)
        textureId = tex[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        val vs = compileShader(
            GLES20.GL_VERTEX_SHADER,
            """
            attribute vec2 aPos;
            attribute vec2 aTex;
            varying vec2 vTex;
            void main() {
                gl_Position = vec4(aPos, 0.0, 1.0);
                vTex = aTex;
            }
            """.trimIndent()
        )
        val fs = compileShader(
            GLES20.GL_FRAGMENT_SHADER,
            """
            precision mediump float;
            varying vec2 vTex;
            uniform sampler2D uTex;
            void main() {
                gl_FragColor = texture2D(uTex, vTex);
            }
            """.trimIndent()
        )
        programId = GLES20.glCreateProgram().also { p ->
            GLES20.glAttachShader(p, vs)
            GLES20.glAttachShader(p, fs)
            GLES20.glLinkProgram(p)
        }
    }

    fun makeCurrent() {
        EGL14.eglMakeCurrent(display, eglSurface, eglSurface, context)
        GLES20.glViewport(0, 0, width, height)
    }

    fun drawBitmap(bmp: Bitmap, ptsNs: Long) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        GLES20.glUseProgram(programId)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)

        val aPos = GLES20.glGetAttribLocation(programId, "aPos")
        val aTex = GLES20.glGetAttribLocation(programId, "aTex")
        vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 16, vertexBuffer)
        vertexBuffer.position(2)
        GLES20.glEnableVertexAttribArray(aTex)
        GLES20.glVertexAttribPointer(aTex, 2, GLES20.GL_FLOAT, false, 16, vertexBuffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        EGLExt.eglPresentationTimeANDROID(display, eglSurface, ptsNs)
        EGL14.eglSwapBuffers(display, eglSurface)
    }

    fun release() {
        GLES20.glDeleteTextures(1, intArrayOf(textureId), 0)
        GLES20.glDeleteProgram(programId)
        EGL14.eglDestroySurface(display, eglSurface)
        EGL14.eglDestroyContext(display, context)
        EGL14.eglTerminate(display)
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }
}
