package com.lennonpetrick.musicplayer.feature.player.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.feature.player.model.PlayerSongUi
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class PlayerSongUiMapperTest {

    private val sut = PlayerSongUiMapper()

    @Test
    fun `When mapping a song then it has cover sized artwork and its album`() {
        val song = aSong(artwork = Artwork(urlTemplate = "https://example.com/{width}x{height}bb.jpg"))
        val expected = PlayerSongUi(
            title = "Get Lucky",
            artistName = "Daft Punk",
            albumId = 10L,
            artworkUrl = "https://example.com/800x800bb.jpg",
        )

        val actual = sut.toUi(song)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When the song has no artwork then it has no artwork URL`() {
        val song = aSong(artwork = null)

        val actual = sut.toUi(song)

        assertEquals(expected = null, actual = actual.artworkUrl)
    }

    private fun aSong(artwork: Artwork?) = Song(
        id = 1L,
        title = "Get Lucky",
        artistName = "Daft Punk",
        albumId = 10L,
        albumTitle = "Random Access Memories",
        artwork = artwork,
        previewUrl = "https://example.com/1.m4a",
    )
}
