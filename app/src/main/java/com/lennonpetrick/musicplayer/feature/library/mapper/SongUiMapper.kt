package com.lennonpetrick.musicplayer.feature.library.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.feature.library.model.SongUi
import javax.inject.Inject

internal class SongUiMapper @Inject constructor(
    private val artworkUrlMapper: ArtworkUrlMapper,
    private val playbackItemMapper: PlaybackItemMapper,
) {

    fun toUi(song: Song): SongUi = SongUi(
        id = song.id,
        title = song.title,
        artistName = song.artistName,
        albumId = song.albumId,
        artworkUrl = artworkUrlMapper.toUrl(song.artwork, sizePx = ROW_ARTWORK_SIZE_PX),
        playbackItem = playbackItemMapper.toPlaybackItem(song),
    )

    private companion object {
        /*
         * The 52dp row artwork, at 3x for high density screens.
         * As for an improvement, the size mapping could be in the UI, as we can have
         * the current device's density at runtime.
         * */
        const val ROW_ARTWORK_SIZE_PX = 156
    }
}
