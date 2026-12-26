package com.halil.ozel.videoplayercomposesample.data

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

data class VideoItem(val uri: Uri, val name: String) {

    /** The player's playlist entry. Its id leads back to this video. */
    fun toMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId(uri.toString())
        .setUri(uri)
        .setMediaMetadata(MediaMetadata.Builder().setTitle(name).build())
        .build()
}
