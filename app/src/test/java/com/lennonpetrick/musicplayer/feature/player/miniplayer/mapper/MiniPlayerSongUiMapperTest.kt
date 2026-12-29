package com.lennonpetrick.musicplayer.feature.player.miniplayer.mapper

import com.lennonpetrick.musicplayer.feature.library.aSong
import com.lennonpetrick.musicplayer.feature.library.mapper.ArtworkUrlMapper
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerSongUi
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

internal class MiniPlayerSongUiMapperTest {

    private val artworkUrlMapper = mockk<ArtworkUrlMapper>()
    private val sut = MiniPlayerSongUiMapper(artworkUrlMapper)

    @Test
    fun `When mapping a song then it has thumbnail sized artwork`() {
        val song = aSong()
        val expected = MiniPlayerSongUi(
            title = "Get Lucky",
            artistName = "Daft Punk",
            artworkUrl = "https://example.com/144x144bb.jpg",
        )

        every { artworkUrlMapper.toUrl(song.artwork, sizePx = 144) } returns "https://example.com/144x144bb.jpg"

        val actual = sut.toUi(song)

        assertEquals(expected = expected, actual = actual)
    }
}
