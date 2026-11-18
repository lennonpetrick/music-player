package com.lennonpetrick.musicplayer.feature.library.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Album
import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import com.lennonpetrick.musicplayer.feature.library.aSong
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUi
import com.lennonpetrick.musicplayer.feature.library.model.SongUi
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class AlbumUiMapperTest {

    private val artworkUrlMapper = mockk<ArtworkUrlMapper>()
    private val songUiMapper = mockk<SongUiMapper>()
    private val sut = AlbumUiMapper(artworkUrlMapper, songUiMapper)

    @Test
    fun `When mapping an album then it has cover sized artwork and its tracks as rows in order`() {
        val artwork = Artwork(urlTemplate = "https://example.com/{width}x{height}bb.jpg")
        val tracks = listOf(aSong(), aSong().copy(id = 2L, title = "Instant Crush"))
        val rows = List(2) { mockk<SongUi>() }
        val album = Album(
            id = 10L,
            title = "Random Access Memories",
            artistName = "Daft Punk",
            artwork = artwork,
            tracks = tracks,
        )
        val expected = AlbumUi(
            title = "Random Access Memories",
            artistName = "Daft Punk",
            artworkUrl = "https://example.com/360x360bb.jpg",
            tracks = rows,
        )

        every { artworkUrlMapper.toUrl(artwork, sizePx = 360) } returns "https://example.com/360x360bb.jpg"
        tracks.forEachIndexed { index, track -> every { songUiMapper.toUi(track) } returns rows[index] }

        val actual = sut.toUi(album)

        assertEquals(expected = expected, actual = actual)
    }
}
