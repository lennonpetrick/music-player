package com.lennonpetrick.musicplayer.core.playback.mapper

import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import javax.inject.Inject

internal class MediaItemMapper @Inject constructor() {

    fun toMediaItem(item: PlaybackItem): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(item.title)
            .setArtist(item.artist)
            .setAlbumTitle(item.albumTitle)
            .setArtworkUri(item.artworkUrl?.toUri())
            .build()

        return MediaItem.Builder()
            .setMediaId(item.mediaId)
            .setUri(item.uri)
            .setMediaMetadata(metadata)
            .build()
    }
}
