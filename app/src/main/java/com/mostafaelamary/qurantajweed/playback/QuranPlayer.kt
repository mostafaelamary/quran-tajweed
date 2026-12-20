package com.mostafaelamary.qurantajweed.playback

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.mostafaelamary.qurantajweed.data.remote.Reciter
import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import com.mostafaelamary.qurantajweed.domain.playback.PlaybackPlan
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerState(
    val isPlaying: Boolean = false,
    val surah: Int = 0,
    val currentAyah: Int = 0,
    val fromAyah: Int = 0,
    val toAyah: Int = 0,
    val index: Int = 0,
    val planSize: Int = 0,
    val speed: Float = 1f,
    val reciterName: String = "",
    val loopRange: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null,
) {
    val hasPlan: Boolean get() = planSize > 0

    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
}

/**
 * مشغّل التلاوة: ExoPlayer مع خطة تشغيل مبنية مسبقاً (مقطع من آية إلى آية مع تكرار كل آية).
 * الصوت يُبثّ من EveryAyah ولا يُخزَّن على الجهاز في هذه المرحلة.
 */
@OptIn(UnstableApi::class)
@Singleton
class QuranPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var exoPlayer: ExoPlayer? = null
    private var plan: PlaybackPlan? = null
    private var ticker: Job? = null

    private fun ensurePlayer(): ExoPlayer {
        val existing = exoPlayer
        if (existing != null) return existing

        val player = ExoPlayer.Builder(context).build()
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) startTicker() else stopTicker()
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val currentPlan = plan ?: return
                val index = player.currentMediaItemIndex
                val ayah = currentPlan.ayahAt(index)
                if (ayah != null) {
                    _state.update { it.copy(index = index, currentAyah = ayah) }
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_ENDED -> {
                        val currentPlan = plan
                        if (currentPlan != null && currentPlan.loopRange && currentPlan.size > 0) {
                            player.seekTo(0, 0L)
                            player.play()
                        } else {
                            _state.update { it.copy(isPlaying = false) }
                        }
                    }
                    Player.STATE_READY -> {
                        _state.update { it.copy(durationMs = player.duration.coerceAtLeast(0L)) }
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                _state.update {
                    it.copy(
                        isPlaying = false,
                        error = "تعذّر تشغيل التلاوة. تأكد من اتصال الإنترنت.",
                    )
                }
            }
        })
        exoPlayer = player
        return player
    }

    /** يبدأ تشغيل خطة من أولها. */
    fun play(newPlan: PlaybackPlan, newReciter: Reciter, speed: Float) {
        if (newPlan.isEmpty) return
        val player = ensurePlayer()
        plan = newPlan

        val items = newPlan.items.map { item ->
            MediaItem.Builder()
                .setUri(ReciterCatalog.urlFor(newReciter, newPlan.surah, item.ayah))
                .setMediaId("${newPlan.surah}:${item.ayah}")
                .build()
        }

        player.setMediaItems(items)
        player.setPlaybackParameters(PlaybackParameters(speed))
        player.prepare()
        player.play()

        _state.update {
            it.copy(
                isPlaying = true,
                surah = newPlan.surah,
                currentAyah = newPlan.items.first().ayah,
                fromAyah = newPlan.fromAyah,
                toAyah = newPlan.toAyah,
                index = 0,
                planSize = newPlan.size,
                speed = speed,
                reciterName = newReciter.arabicName,
                loopRange = newPlan.loopRange,
                positionMs = 0L,
                durationMs = 0L,
                error = null,
            )
        }
    }

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) player.pause() else player.play()
    }

    fun playNext() {
        val player = exoPlayer ?: return
        if (player.hasNextMediaItem()) player.seekToNextMediaItem() else player.seekTo(0, 0L)
        player.play()
    }

    fun playPrevious() {
        val player = exoPlayer ?: return
        if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem() else player.seekTo(0, 0L)
        player.play()
    }

    /** ينتقل إلى آية محددة داخل الخطة الحالية إن كانت ضمنها. */
    fun seekToAyah(ayah: Int) {
        val player = exoPlayer ?: return
        val index = plan?.indexOfAyah(ayah) ?: -1
        if (index >= 0) {
            player.seekTo(index, 0L)
            player.play()
        }
    }

    fun setSpeed(speed: Float) {
        exoPlayer?.setPlaybackParameters(PlaybackParameters(speed))
        _state.update { it.copy(speed = speed) }
    }

    fun stop() {
        exoPlayer?.stop()
        plan = null
        stopTicker()
        _state.update { PlayerState() }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun release() {
        stopTicker()
        exoPlayer?.release()
        exoPlayer = null
        plan = null
    }

    private fun startTicker() {
        if (ticker?.isActive == true) return
        ticker = scope.launch {
            while (isActive) {
                val player = exoPlayer
                if (player != null) {
                    _state.update {
                        it.copy(
                            positionMs = player.currentPosition.coerceAtLeast(0L),
                            durationMs = player.duration.coerceAtLeast(0L),
                        )
                    }
                }
                delay(500)
            }
        }
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }
}
