package com.lennonpetrick.musicplayer.feature.library.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import javax.inject.Inject

/** Turns an artwork template into the URL of a square image of the given size. */
internal class ArtworkUrlMapper @Inject constructor() {

    fun toUrl(artwork: Artwork?, sizePx: Int): String? = artwork?.urlTemplate
        ?.replace(Artwork.WIDTH_PLACEHOLDER, sizePx.toString())
        ?.replace(Artwork.HEIGHT_PLACEHOLDER, sizePx.toString())
}
