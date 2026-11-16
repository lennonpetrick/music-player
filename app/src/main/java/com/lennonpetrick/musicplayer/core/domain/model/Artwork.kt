package com.lennonpetrick.musicplayer.core.domain.model

/**
 * Artwork available in any size. [urlTemplate] contains [WIDTH_PLACEHOLDER] and
 * [HEIGHT_PLACEHOLDER], to be replaced by the size the artwork is displayed at.
 */
internal data class Artwork(val urlTemplate: String) {

    companion object {
        const val WIDTH_PLACEHOLDER = "{width}"
        const val HEIGHT_PLACEHOLDER = "{height}"
    }
}
