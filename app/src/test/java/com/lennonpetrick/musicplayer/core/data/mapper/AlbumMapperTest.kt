package com.lennonpetrick.musicplayer.core.data.mapper

import com.lennonpetrick.musicplayer.core.data.aSongEntity
import com.lennonpetrick.musicplayer.core.data.anAlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.domain.model.Album
import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import com.lennonpetrick.musicplayer.core.domain.model.Song
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class AlbumMapperTest {

    private val songMapper = mockk<SongMapper>()
    private val artworkMapper = mockk<ArtworkMapper>()
    private val sut = AlbumMapper(songMapper, artworkMapper)

    @Test
    fun `When mapping an album then it returns the domain album with its tracks`() {
        val tracks = listOf(aSongEntity(id = 1L), aSongEntity(id = 2L), aSongEntity(id = 3L))
        val albumWithTracks = AlbumWithTracks(album = anAlbumEntity(id = 10L), tracks = tracks)
        val artwork = mockk<Artwork>()
        val songs = List(3) { mockk<Song>() }
        val expected = Album(
            id = 10L,
            title = "Album",
            artistName = "Artist",
            artwork = artwork,
            tracks = songs,
        )

        every { artworkMapper.toDomain("https://example.com/album/100x100bb.jpg") } returns artwork
        tracks.forEachIndexed { index, track -> every { songMapper.toDomain(track) } returns songs[index] }

        val actual = sut.toDomain(albumWithTracks)

        assertEquals(expected = expected, actual = actual)
    }
}
