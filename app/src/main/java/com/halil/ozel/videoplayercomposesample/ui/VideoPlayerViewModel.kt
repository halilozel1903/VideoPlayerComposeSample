package com.halil.ozel.videoplayercomposesample.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import com.halil.ozel.videoplayercomposesample.data.VideoItem
import com.halil.ozel.videoplayercomposesample.data.VideoLibrary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Playback { PLAYING, PAUSED, FAILED }

data class VideoPlayerUiState(
    val videos: List<VideoItem> = emptyList(),
    /** The video in the player, or null when the playlist is empty. */
    val current: Uri? = null,
    val playback: Playback = Playback.PAUSED,
)

/** Keeps the playlist on the screen and the one in the player the same. */
@HiltViewModel
class VideoPlayerViewModel @Inject constructor(
    val player: Player,
    private val library: VideoLibrary,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VideoPlayerUiState())
    val uiState: StateFlow<VideoPlayerUiState> = _uiState.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = _uiState.update { state ->
            state.copy(
                current = state.videos.getOrNull(player.currentMediaItemIndex)?.uri,
                playback = when {
                    player.playerError != null -> Playback.FAILED
                    player.playWhenReady -> Playback.PLAYING
                    else -> Playback.PAUSED
                },
            )
        }
    }

    init {
        player.addListener(listener)
        viewModelScope.launch {
            val saved = library.videos()
            // A video that was picked in the meantime is already in the list.
            val videos = saved.filter { item -> _uiState.value.videos.none { it.uri == item.uri } }
            _uiState.update { it.copy(videos = videos + it.videos) }
            player.addMediaItems(0, videos.map(VideoItem::toMediaItem))
            player.prepare()
        }
    }

    /** Adds the video at the end and plays it. One that is already in the list is only played. */
    fun addVideo(uri: Uri) {
        viewModelScope.launch {
            if (_uiState.value.videos.none { it.uri == uri }) {
                val video = library.add(uri)
                _uiState.update { it.copy(videos = it.videos + video) }
                player.addMediaItem(video.toMediaItem())
            }
            playVideo(uri)
        }
    }

    fun playVideo(uri: Uri) {
        val index = indexOf(uri) ?: return
        player.seekToDefaultPosition(index)
        // Also brings the player back after a video that could not be played.
        player.prepare()
        player.play()
    }

    fun removeVideo(uri: Uri) {
        val index = indexOf(uri) ?: return
        _uiState.update { state -> state.copy(videos = state.videos.filter { it.uri != uri }) }
        player.removeMediaItem(index)
        viewModelScope.launch { library.remove(uri) }
    }

    private fun indexOf(uri: Uri): Int? =
        _uiState.value.videos.indexOfFirst { it.uri == uri }.takeIf { it >= 0 }

    override fun onCleared() {
        player.removeListener(listener)
        player.release()
    }
}
