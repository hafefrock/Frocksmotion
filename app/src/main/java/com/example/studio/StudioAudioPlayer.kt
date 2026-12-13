package com.example.studio

import android.media.MediaPlayer
import java.io.File

/**
 * Synchronizes active AudioClip playback with Compose preview transport.
 */
class StudioAudioPreviewEngine {
    private val players = mutableMapOf<String, Pair<String, MediaPlayer>>()

    fun syncPlayback(
        isPlaying: Boolean,
        currentTimeMs: Long,
        audioClips: List<AudioClip>
    ) {
        val activeIds = audioClips.map { it.id }.toSet()
        val removed = players.keys.filter { it !in activeIds }
        removed.forEach { id ->
            runCatching { players.remove(id)?.second?.release() }
        }

        if (!isPlaying) {
            players.values.forEach { (_, mp) ->
                runCatching { if (mp.isPlaying) mp.pause() }
            }
            return
        }

        audioClips.forEach { clip ->
            val path = clip.filePath
            if (path.isNullOrBlank() || !File(path).exists()) return@forEach
            val existing = players[clip.id]
            val mp = if (existing == null || existing.first != path) {
                runCatching { existing?.second?.release() }
                runCatching {
                    MediaPlayer().apply {
                        setDataSource(path)
                        isLooping = clip.sourceKind == AudioSourceKind.BUILT_IN_BEAT
                        prepare()
                    }
                }.getOrNull()?.also { created ->
                    players[clip.id] = path to created
                }
            } else {
                existing.second
            } ?: return@forEach

            val inRange = currentTimeMs in clip.startMs..clip.endMs
            if (inRange && !clip.muted) {
                val gain = clip.resolveGainAt(currentTimeMs)
                runCatching { mp.setVolume(gain, gain) }
                val desiredPos = ((currentTimeMs - clip.startMs) + clip.sourceOffsetMs)
                    .toInt()
                    .coerceAtLeast(0)
                val dur = runCatching { mp.duration }.getOrDefault(0)
                val targetPos = if (dur > 0) desiredPos % dur else desiredPos
                val currentPos = runCatching { mp.currentPosition }.getOrDefault(0)
                if (!mp.isPlaying) {
                    runCatching {
                        mp.seekTo(targetPos)
                        mp.start()
                    }
                } else if (kotlin.math.abs(currentPos - targetPos) > 350) {
                    runCatching { mp.seekTo(targetPos) }
                }
            } else {
                runCatching { if (mp.isPlaying) mp.pause() }
            }
        }
    }

    fun releaseAll() {
        players.values.forEach { (_, mp) ->
            runCatching { mp.release() }
        }
        players.clear()
    }
}
