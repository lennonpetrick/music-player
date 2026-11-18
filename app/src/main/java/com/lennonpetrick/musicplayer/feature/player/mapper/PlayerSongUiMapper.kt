package com.lennonpetrick.musicplayer.feature.player.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.feature.player.model.PlayerSongUi
import javax.inject.Inject

internal class PlayerSongUiMapper @Inject constructor() {

    fun toUi(song: Song): PlayerSongUi = PlayerSongUi(
        title = song.title,
        artistName = song.artistName,
        albumId = song.albumId,
        artworkUrl = song.artwork?.toUrl(sizePx = COVER_ARTWORK_SIZE_PX),
    )

    private fun Artwork.toUrl(sizePx: Int): String = urlTemplate
        .replace(Artwork.WIDTH_PLACEHOLDER, sizePx.toString())
        .replace(Artwork.HEIGHT_PLACEHOLDER, sizePx.toString())

    private companion object {
        /*
         * About 3x the cover's 264dp.
         * As for an improvement, the size mapping could be in the UI, as we can have
         * the current device's density at runtime.
         * */
        const val COVER_ARTWORK_SIZE_PX = 800
    }
}
