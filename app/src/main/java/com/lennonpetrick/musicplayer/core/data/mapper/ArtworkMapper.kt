package com.lennonpetrick.musicplayer.core.data.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import javax.inject.Inject

/**
 * Turns an artwork URL from the API into a size-independent [Artwork].
 *
 * The API encodes the image size in the file name (e.g. `.../100x100bb.jpg`), and serves any
 * size requested that way.
 */
internal class ArtworkMapper @Inject constructor() {

    fun toDomain(artworkUrl: String?): Artwork? =
        artworkUrl?.let { url ->
            Artwork(
                urlTemplate = url.replace(
                    SIZE_PATTERN,
                    "${Artwork.WIDTH_PLACEHOLDER}x${Artwork.HEIGHT_PLACEHOLDER}bb",
                ),
            )
        }

    private companion object {
        /** The size part of the file name, e.g. `100x100bb` in `.../100x100bb.jpg`. */
        val SIZE_PATTERN = Regex("""\d+x\d+bb(?=\.\w+$)""")
    }
}
