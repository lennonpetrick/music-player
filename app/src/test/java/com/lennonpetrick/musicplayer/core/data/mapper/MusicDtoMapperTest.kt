package com.lennonpetrick.musicplayer.core.data.mapper

import com.lennonpetrick.musicplayer.core.data.aCollectionDto
import com.lennonpetrick.musicplayer.core.data.aSongEntity
import com.lennonpetrick.musicplayer.core.data.aTrackDto
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.data.remote.model.MusicResponseDto
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class MusicDtoMapperTest {

    private val sut = MusicDtoMapper()

    @Test
    fun `When mapping songs then each track is mapped to a song entity`() {
        val response = MusicResponseDto(
            resultCount = 1,
            results = listOf(aTrackDto(trackId = 1L, discNumber = 2, trackNumber = 3)),
        )
        val expected = listOf(
            SongEntity(
                id = 1L,
                title = "Song 1",
                artistName = "Artist",
                albumId = 10L,
                albumTitle = "Album",
                artworkUrl = "https://example.com/1/100x100bb.jpg",
                previewUrl = "https://example.com/1.m4a",
                discNumber = 2,
                trackNumber = 3,
            ),
        )

        val actual = sut.toSongEntities(response)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When mapping songs then results that are not songs are ignored`() {
        val response = MusicResponseDto(
            resultCount = 3,
            results = listOf(
                aCollectionDto(),
                aTrackDto(trackId = 1L, kind = "music-video"),
                aTrackDto(trackId = 2L),
            ),
        )
        val expected = listOf(2L)

        val actual = sut.toSongEntities(response).map { song -> song.id }

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When mapping an album lookup then the collection becomes the album and the songs its tracks`() {
        val response = MusicResponseDto(
            resultCount = 3,
            results = listOf(
                aCollectionDto(collectionId = 10L),
                aTrackDto(trackId = 1L),
                aTrackDto(trackId = 2L),
            ),
        )
        val expected = AlbumWithTracks(
            album = AlbumEntity(
                id = 10L,
                title = "Album",
                artistName = "Artist",
                artworkUrl = "https://example.com/album/100x100bb.jpg",
            ),
            tracks = listOf(aSongEntity(id = 1L), aSongEntity(id = 2L)),
        )

        val actual = sut.toAlbumWithTracks(response)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When an album lookup has no collection then it returns null`() {
        val response = MusicResponseDto(resultCount = 1, results = listOf(aTrackDto()))

        val actual = sut.toAlbumWithTracks(response)

        assertNull(actual)
    }
}
