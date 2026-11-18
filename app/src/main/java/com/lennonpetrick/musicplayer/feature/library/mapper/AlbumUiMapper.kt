package com.lennonpetrick.musicplayer.feature.library.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Album
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUi
import javax.inject.Inject

internal class AlbumUiMapper @Inject constructor(
    private val artworkUrlMapper: ArtworkUrlMapper,
    private val songUiMapper: SongUiMapper,
) {

    fun toUi(album: Album): AlbumUi = AlbumUi(
        title = album.title,
        artistName = album.artistName,
        artworkUrl = artworkUrlMapper.toUrl(album.artwork, sizePx = COVER_ARTWORK_SIZE_PX),
        tracks = album.tracks.map(songUiMapper::toUi),
    )

    private companion object {
        /*
         * The 120dp album cover, at 3x for high density screens.
         * As for an improvement, the size mapping could be in the UI, as we can have
         * the current device's density at runtime.
         * */
        const val COVER_ARTWORK_SIZE_PX = 360
    }
}
