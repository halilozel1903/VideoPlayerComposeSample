package com.halil.ozel.videoplayercomposesample.data

import android.content.ContentProvider
import android.content.ContentValues
import android.database.MatrixCursor
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class DeviceVideoLibraryTest {
    private val library = DeviceVideoLibrary(RuntimeEnvironment.getApplication())

    @Before
    fun installProvider() {
        Robolectric.buildContentProvider(NameProvider::class.java).create("videos")
    }

    @Test
    fun `shows the file name without its extension`() = runBlocking {
        assertEquals("Holiday", nameOf("Holiday.mp4"))
        assertEquals("Day 1: 100% sun, part 2.5", nameOf("Day 1: 100% sun, part 2.5.mkv"))
        assertEquals("No extension", nameOf("No extension"))
    }

    @Test
    fun `a video without a name gets one`() = runBlocking {
        assertEquals("Untitled video", nameOf(""))
        assertEquals("Untitled video", library.add(Uri.parse("content://missing/1")).name)
    }

    @Test
    fun `added videos are there again after a restart, until they are removed`() = runBlocking {
        val uri = Uri.Builder().scheme("content").authority("videos").appendPath("Holiday.mp4").build()
        library.add(uri)

        val restarted = DeviceVideoLibrary(RuntimeEnvironment.getApplication())
        assertEquals(listOf(VideoItem(uri, "Holiday")), restarted.videos())
        restarted.remove(uri)
        assertEquals(emptyList<VideoItem>(), restarted.videos())
    }

    private suspend fun nameOf(fileName: String) =
        library.add(Uri.Builder().scheme("content").authority("videos").appendPath(fileName).build()).name

    /** Answers with the last part of the address as the name of the file. */
    class NameProvider : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, projection: Array<String>?, selection: String?, args: Array<String>?, order: String?) =
            MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME)).apply { addRow(arrayOf(uri.lastPathSegment.orEmpty())) }
        override fun getType(uri: Uri) = "video/mp4"
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, selection: String?, args: Array<String>?) = 0
        override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<String>?) = 0
    }
}
