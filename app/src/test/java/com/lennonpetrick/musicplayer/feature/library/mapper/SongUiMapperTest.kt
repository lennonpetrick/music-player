package com.lennonpetrick.musicplayer.feature.library.mapper

import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import com.lennonpetrick.musicplayer.feature.library.aSong
import com.lennonpetrick.musicplayer.feature.library.model.SongUi
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class SongUiMapperTest {

    private val artworkUrlMapper = mockk<ArtworkUrlMapper>()
    private val playbackItemMapper = mockk<PlaybackItemMapper>()
    private val sut = SongUiMapper(artworkUrlMapper, playbackItemMapper)

    @Test
    fun `When mapping a song then it becomes a row with row sized artwork and its playback item`() {
        val song = aSong()
        val playbackItem = mockk<PlaybackItem>()
        val expected = SongUi(
            id = 1L,
            title = "Get Lucky",
            artistName = "Daft Punk",
            albumId = 10L,
            artworkUrl = "https://example.com/156x156bb.jpg",
            playbackItem = playbackItem,
        )

        every { artworkUrlMapper.toUrl(song.artwork, sizePx = 156) } returns "https://example.com/156x156bb.jpg"
        every { playbackItemMapper.toPlaybackItem(song) } returns playbackItem

        val actual = sut.toUi(song)

        assertEquals(expected = expected, actual = actual)
    }
}
