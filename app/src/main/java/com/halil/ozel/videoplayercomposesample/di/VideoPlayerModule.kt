package com.halil.ozel.videoplayercomposesample.di

import android.app.Application
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import com.halil.ozel.videoplayercomposesample.data.DeviceVideoLibrary
import com.halil.ozel.videoplayercomposesample.data.VideoLibrary
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
interface VideoPlayerModule {

    @Binds
    fun bindVideoLibrary(library: DeviceVideoLibrary): VideoLibrary

    companion object {
        @OptIn(UnstableApi::class)
        @Provides
        @ViewModelScoped
        fun provideVideoPlayer(application: Application): Player = ExoPlayer.Builder(application)
            // Tries the next decoder of the phone when the preferred one can't start.
            .setRenderersFactory(DefaultRenderersFactory(application).setEnableDecoderFallback(true))
            // Pauses for a phone call, and when headphones are unplugged.
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
    }
}
