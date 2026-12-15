package com.lennonpetrick.musicplayer.feature.player.miniplayer.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.feature.library.mapper.ArtworkUrlMapper
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerSongUi
import javax.inject.Inject

internal class MiniPlayerSongUiMapper @Inject constructor(
    private val artworkUrlMapper: ArtworkUrlMapper,
) {

    fun toUi(song: Song): MiniPlayerSongUi = MiniPlayerSongUi(
        title = song.title,
        artistName = song.artistName,
        artworkUrl = artworkUrlMapper.toUrl(song.artwork, sizePx = THUMBNAIL_ARTWORK_SIZE_PX),
    )

    private companion object {
        /*
         * The 48dp thumbnail, at 3x for high density screens.
         * As for an improvement, the size mapping could be in the UI, as we can have
         * the current device's density at runtime.
         * */
        const val THUMBNAIL_ARTWORK_SIZE_PX = 144
    }
}
