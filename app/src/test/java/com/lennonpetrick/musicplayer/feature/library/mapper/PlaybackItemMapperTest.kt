package com.lennonpetrick.musicplayer.feature.library.mapper

import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import com.lennonpetrick.musicplayer.feature.library.aSong
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class PlaybackItemMapperTest {

    private val artworkUrlMapper = mockk<ArtworkUrlMapper>()
    private val sut = PlaybackItemMapper(artworkUrlMapper)

    @Test
    fun `When mapping a song then it becomes a playback item with notification sized artwork`() {
        val song = aSong()
        val expected = PlaybackItem(
            mediaId = "1",
            uri = "https://example.com/1.m4a",
            title = "Get Lucky",
            artist = "Daft Punk",
            albumTitle = "Random Access Memories",
            artworkUrl = "https://example.com/600x600bb.jpg",
        )

        every { artworkUrlMapper.toUrl(song.artwork, sizePx = 600) } returns "https://example.com/600x600bb.jpg"

        val actual = sut.toPlaybackItem(song)

        assertEquals(expected = expected, actual = actual)
    }
}
