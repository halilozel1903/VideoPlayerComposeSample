package com.halil.ozel.videoplayercomposesample.data

import android.app.Application
import android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The videos that the user has picked. */
interface VideoLibrary {
    suspend fun videos(): List<VideoItem>
    suspend fun add(uri: Uri): VideoItem
    suspend fun remove(uri: Uri)
}

/**
 * Keeps no list of its own. Android remembers which files the user has given the app access to,
 * and that is exactly the playlist, also after a restart of the phone.
 */
class DeviceVideoLibrary @Inject constructor(application: Application) : VideoLibrary {
    private val resolver = application.contentResolver

    override suspend fun videos(): List<VideoItem> = withContext(Dispatchers.IO) {
        resolver.persistedUriPermissions
            .filter { it.isReadPermission }
            .sortedBy { it.persistedTime }
            .map { VideoItem(it.uri, displayName(it.uri)) }
    }

    override suspend fun add(uri: Uri): VideoItem = withContext(Dispatchers.IO) {
        // Some apps give access only until this one is closed. Their videos play, but are gone after that.
        runCatching { resolver.takePersistableUriPermission(uri, FLAG_GRANT_READ_URI_PERMISSION) }
        VideoItem(uri, displayName(uri))
    }

    override suspend fun remove(uri: Uri): Unit = withContext(Dispatchers.IO) {
        runCatching { resolver.releasePersistableUriPermission(uri, FLAG_GRANT_READ_URI_PERMISSION) }
    }

    /** The name of the file without its extension. A deleted file has no name any more. */
    private fun displayName(uri: Uri): String {
        val fileName = runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        return fileName?.let { File(it).nameWithoutExtension }?.ifBlank { null } ?: FALLBACK_NAME
    }

    private companion object {
        const val FALLBACK_NAME = "Untitled video"
    }
}
