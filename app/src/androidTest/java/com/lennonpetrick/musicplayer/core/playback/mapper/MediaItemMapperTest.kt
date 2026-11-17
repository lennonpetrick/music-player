package com.lennonpetrick.musicplayer.core.playback.mapper

import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
internal class MediaItemMapperTest {

    private val sut = MediaItemMapper()

    @Test
    fun whenMappingAnItem_thenItBecomesAMediaItemWithItsUriAndMetadata() {
        val item = aPlaybackItem(artworkUrl = "https://example.com/a/600x600bb.jpg")
        val expected = MediaItem.Builder()
            .setMediaId("1")
            .setUri("https://example.com/1.m4a")
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle("Song")
                    .setArtist("Artist")
                    .setAlbumTitle("Album")
                    .setArtworkUri("https://example.com/a/600x600bb.jpg".toUri())
                    .build(),
            )
            .build()

        val actual = sut.toMediaItem(item)

        assertEquals(expected = expected, actual = actual)
        // MediaMetadata's equality ignores the artwork URI, so it's checked on its own.
        assertEquals(expected = expected.mediaMetadata.artworkUri, actual = actual.mediaMetadata.artworkUri)
    }

    @Test
    fun whenAnItemHasNoArtwork_thenTheMediaItemHasNoArtwork() {
        val item = aPlaybackItem(artworkUrl = null)

        val actual = sut.toMediaItem(item)

        assertEquals(expected = null, actual = actual.mediaMetadata.artworkUri)
    }

    private fun aPlaybackItem(artworkUrl: String?) = PlaybackItem(
        mediaId = "1",
        uri = "https://example.com/1.m4a",
        title = "Song",
        artist = "Artist",
        albumTitle = "Album",
        artworkUrl = artworkUrl,
    )
}
