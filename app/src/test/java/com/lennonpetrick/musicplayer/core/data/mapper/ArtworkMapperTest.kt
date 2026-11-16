package com.lennonpetrick.musicplayer.core.data.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class ArtworkMapperTest {

    private val sut = ArtworkMapper()

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(
        // The size in the file name becomes the size placeholders.
        "https://example.com/a/100x100bb.jpg, https://example.com/a/{width}x{height}bb.jpg",
        "https://example.com/a/60x60bb.png, https://example.com/a/{width}x{height}bb.png",
        // Only the size in the file name is replaced, not other sizes in the path.
        "https://example.com/100x100bb/a/100x100bb.jpg, https://example.com/100x100bb/a/{width}x{height}bb.jpg",
        // A URL without a size is kept as is.
        "https://example.com/a/cover.jpg, https://example.com/a/cover.jpg",
    )
    fun `When mapping an artwork URL then its size becomes the size placeholders`(
        artworkUrl: String,
        expectedTemplate: String,
    ) {
        val expected = Artwork(urlTemplate = expectedTemplate)

        val actual = sut.toDomain(artworkUrl)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When there is no artwork URL then there is no artwork`() {
        val actual = sut.toDomain(null)

        assertNull(actual)
    }
}
