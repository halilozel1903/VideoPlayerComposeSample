package com.halil.ozel.videoplayercomposesample.ui

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player as Media3Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.material3.Player
import com.halil.ozel.videoplayercomposesample.R
import com.halil.ozel.videoplayercomposesample.data.VideoItem

@Composable
fun VideoPlayerScreen(viewModel: VideoPlayerViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::addVideo)
    }

    LifecycleStartEffect(viewModel) {
        onStopOrDispose { viewModel.player.pause() }
    }

    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE && uiState.current != null) {
        VideoFrame(viewModel.player, Modifier.fillMaxSize())
    } else {
        Playlist(
            uiState = uiState,
            player = viewModel.player,
            onPick = { picker.launch(arrayOf("video/*")) },
            onPlay = viewModel::playVideo,
            onRemove = viewModel::removeVideo,
        )
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Playlist(
    uiState: VideoPlayerUiState,
    player: Media3Player,
    onPick: () -> Unit,
    onPlay: (Uri) -> Unit,
    onRemove: (Uri) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(stringResource(R.string.add_video)) },
                // The button hides its text from screen readers and leaves the name to the icon.
                icon = { Icon(painterResource(R.drawable.ic_add), stringResource(R.string.add_video)) },
                onClick = onPick,
            )
        },
    ) { innerPadding ->
        if (uiState.videos.isEmpty()) {
            EmptyPlaylist(Modifier.fillMaxSize().padding(innerPadding))
        } else {
            Column(Modifier.fillMaxSize().padding(innerPadding)) {
                VideoFrame(player, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp)) {
                    items(uiState.videos, key = { it.uri.toString() }) { video ->
                        VideoRow(
                            video = video,
                            playback = uiState.playback.takeIf { video.uri == uiState.current },
                            onPlay = { onPlay(video.uri) },
                            onRemove = { onRemove(video.uri) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VideoFrame(player: Media3Player, modifier: Modifier) {
    Player(player = player, modifier = modifier.background(Color.Black))
}

/** [playback] is null for a video that is not in the player. */
@Composable
private fun VideoRow(
    video: VideoItem,
    playback: Playback?,
    onPlay: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (playback) {
        null -> colors.surface to colors.onSurface
        Playback.FAILED -> colors.errorContainer to colors.onErrorContainer
        else -> colors.secondaryContainer to colors.onSecondaryContainer
    }
    ListItem(
        supportingContent = playback?.let {
            {
                when (it) {
                    Playback.PLAYING -> Text(stringResource(R.string.now_playing))
                    Playback.PAUSED -> Text(stringResource(R.string.paused))
                    Playback.FAILED -> Text(stringResource(R.string.failed))
                }
            }
        },
        leadingContent = { Icon(painterResource(R.drawable.ic_movie), contentDescription = null) },
        trailingContent = {
            IconButton(onClick = onRemove) {
                Icon(painterResource(R.drawable.ic_close), stringResource(R.string.remove_video, video.name), tint = content)
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = container,
            contentColor = content,
            leadingContentColor = content,
            supportingContentColor = content,
            trailingContentColor = content,
        ),
        modifier = modifier
            .padding(horizontal = 8.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onPlay),
    ) {
        Text(video.name, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun EmptyPlaylist(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_movie),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp),
        )
        Text(stringResource(R.string.playlist_empty_title), style = MaterialTheme.typography.titleLarge)
        Text(
            text = stringResource(R.string.playlist_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
