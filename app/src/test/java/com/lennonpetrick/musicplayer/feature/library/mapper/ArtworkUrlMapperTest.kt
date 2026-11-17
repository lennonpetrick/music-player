package com.lennonpetrick.musicplayer.feature.library.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class ArtworkUrlMapperTest {

    private val sut = ArtworkUrlMapper()

    @Test
    fun `When mapping an artwork then its size placeholders become the requested size`() {
        val artwork = Artwork(urlTemplate = "https://example.com/a/{width}x{height}bb.jpg")
        val expected = "https://example.com/a/156x156bb.jpg"

        val actual = sut.toUrl(artwork, sizePx = 156)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When mapping an artwork without placeholders then its URL is kept as is`() {
        val artwork = Artwork(urlTemplate = "https://example.com/a/cover.jpg")
        val expected = "https://example.com/a/cover.jpg"

        val actual = sut.toUrl(artwork, sizePx = 156)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When there is no artwork then there is no URL`() {
        val actual = sut.toUrl(artwork = null, sizePx = 156)

        assertNull(actual)
    }
}
