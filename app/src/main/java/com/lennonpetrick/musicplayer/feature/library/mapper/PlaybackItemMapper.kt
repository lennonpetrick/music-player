package com.lennonpetrick.musicplayer.feature.library.mapper

import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import javax.inject.Inject

internal class PlaybackItemMapper @Inject constructor(
    private val artworkUrlMapper: ArtworkUrlMapper,
) {

    fun toPlaybackItem(song: Song): PlaybackItem = PlaybackItem(
        mediaId = song.id.toString(),
        uri = song.previewUrl,
        title = song.title,
        artist = song.artistName,
        albumTitle = song.albumTitle,
        artworkUrl = artworkUrlMapper.toUrl(song.artwork, sizePx = NOTIFICATION_ARTWORK_SIZE_PX),
    )

    private companion object {
        /*
         * The system media controls show the artwork up to almost the screen width.
         * As for an improvement, the size mapping could be in the UI, as we can have
         * the current device's density at runtime.
         * */
        const val NOTIFICATION_ARTWORK_SIZE_PX = 600
    }
}
