package com.halil.ozel.videoplayercomposesample.ui

import android.net.Uri
import android.os.Looper
import androidx.compose.foundation.layout.size
import androidx.media3.exoplayer.ExoPlayer
import com.halil.ozel.videoplayercomposesample.data.VideoItem
import com.halil.ozel.videoplayercomposesample.data.VideoLibrary
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class VideoPlayerViewModelTest {
    private val library = FakeLibrary("content://videos/1", "content://videos/2")
    private val player = ExoPlayer.Builder(RuntimeEnvironment.getApplication()).build()
    private val viewModel = VideoPlayerViewModel(player, library).also { settle() }

    private val state get() = viewModel.uiState.value
    private val playlist get() = (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId }

    @After
    fun release() = player.release()

    @Test
    fun `starts with the saved videos and does not play`() {
        assertEquals(listOf("content://videos/1", "content://videos/2"), playlist)
        assertEquals(Uri.parse("content://videos/1"), state.current)
        assertEquals(Playback.PAUSED, state.playback)
    }

    @Test
    fun `a new video goes to the end and starts to play`() {
        viewModel.addVideo(Uri.parse("content://videos/3"))
        settle()

        assertEquals("content://videos/3", playlist.last())
        assertEquals(Uri.parse("content://videos/3"), state.current)
        assertTrue(player.playWhenReady)
    }

    @Test
    fun `picking a video twice keeps one entry`() {
        viewModel.addVideo(Uri.parse("content://videos/2"))
        settle()

        assertEquals(2, state.videos.size)
        assertEquals(2, player.mediaItemCount)
        assertEquals(1, player.currentMediaItemIndex)
    }

    @Test
    fun `removing a video takes it out of the player and the library`() {
        viewModel.removeVideo(Uri.parse("content://videos/1"))
        settle()

        assertEquals(listOf("content://videos/2"), playlist)
        assertEquals(Uri.parse("content://videos/2"), state.current)
        assertEquals(listOf("content://videos/2"), library.uris.map(Uri::toString))
    }

    @Test
    fun `an empty playlist has no current video`() {
        viewModel.removeVideo(Uri.parse("content://videos/1"))
        viewModel.removeVideo(Uri.parse("content://videos/2"))
        settle()

        assertNull(state.current)
        assertTrue(state.videos.isEmpty())
    }

    private fun settle() = shadowOf(Looper.getMainLooper()).idle()

    private class FakeLibrary(vararg uris: String) : VideoLibrary {
        val uris = uris.map(Uri::parse).toMutableList()
        override suspend fun videos() = uris.map { VideoItem(it, "Video") }
        override suspend fun add(uri: Uri) = VideoItem(uri, "Video").also { uris += uri }
        override suspend fun remove(uri: Uri) { uris -= uri }
    }
}
