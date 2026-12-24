package com.mostafaelamary.qurantajweed.ui.listen

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.mostafaelamary.qurantajweed.data.remote.ListenCatalog
import com.mostafaelamary.qurantajweed.data.remote.ListenReciter
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import com.mostafaelamary.qurantajweed.domain.model.Surah
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ListenUiState(
    val reciters: List<ListenReciter> = ListenCatalog.ALL,
    val selected: ListenReciter = ListenCatalog.DEFAULT,
    val surahs: List<Surah> = emptyList(),
    val playingSurah: Int? = null,
    val playingName: String = "",
    val isPlaying: Boolean = false,
    val buffering: Boolean = false,
    val error: String? = null,
)

/** الاستماع لتلاوات حقيقية لسور كاملة من القرّاء المتحقَّق منهم. */
@HiltViewModel
class ListenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val quranRepository: QuranRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ListenUiState())
    val state: StateFlow<ListenUiState> = _state.asStateFlow()

    private var player: ExoPlayer? = null

    init {
        viewModelScope.launch {
            _state.value = _state.value.copy(surahs = quranRepository.surahsOnce())
        }
    }

    fun selectReciter(reciter: ListenReciter) {
        _state.value = _state.value.copy(selected = reciter, error = null)
    }

    fun play(surah: Surah) {
        val reciter = _state.value.selected
        val exo = ensurePlayer()
        val url = reciter.surahUrl(surah.index)
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
        exo.playWhenReady = true
        _state.value = _state.value.copy(
            playingSurah = surah.index,
            playingName = "سورة ${surah.name}",
            error = null,
            buffering = true,
        )
    }

    fun togglePlayPause() {
        val exo = player ?: return
        if (exo.isPlaying) exo.pause() else exo.play()
        _state.value = _state.value.copy(isPlaying = exo.isPlaying)
    }

    fun stop() {
        player?.stop()
        _state.value = _state.value.copy(playingSurah = null, isPlaying = false, buffering = false)
    }

    private fun ensurePlayer(): ExoPlayer {
        player?.let { return it }
        val exo = ExoPlayer.Builder(context).build()
        exo.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                _state.value = _state.value.copy(buffering = playbackState == Player.STATE_BUFFERING)
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    buffering = false,
                    error = "تعذّر تشغيل التلاوة، تحقّق من الاتصال بالإنترنت",
                )
            }
        })
        player = exo
        return exo
    }

    override fun onCleared() {
        player?.release()
        player = null
    }
}
