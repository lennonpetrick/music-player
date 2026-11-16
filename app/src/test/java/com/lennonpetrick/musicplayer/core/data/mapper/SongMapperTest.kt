package com.lennonpetrick.musicplayer.core.data.mapper

import com.lennonpetrick.musicplayer.core.data.aSongEntity
import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import com.lennonpetrick.musicplayer.core.domain.model.Song
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class SongMapperTest {

    private val artworkMapper = mockk<ArtworkMapper>()
    private val sut = SongMapper(artworkMapper)

    @Test
    fun `When mapping a song entity then it returns the domain song`() {
        val entity = aSongEntity(id = 1L)
        val artwork = mockk<Artwork>()
        val expected = Song(
            id = 1L,
            title = "Song 1",
            artistName = "Artist",
            albumId = 10L,
            albumTitle = "Album",
            artwork = artwork,
            previewUrl = "https://example.com/1.m4a",
        )

        every { artworkMapper.toDomain("https://example.com/1/100x100bb.jpg") } returns artwork

        val actual = sut.toDomain(entity)

        assertEquals(expected = expected, actual = actual)
    }
}
