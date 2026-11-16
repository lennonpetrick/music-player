package com.lennonpetrick.musicplayer.core.data.mapper

import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.domain.model.Song
import javax.inject.Inject

internal class SongMapper @Inject constructor(
    private val artworkMapper: ArtworkMapper,
) {

    fun toDomain(entity: SongEntity): Song = Song(
        id = entity.id,
        title = entity.title,
        artistName = entity.artistName,
        albumId = entity.albumId,
        albumTitle = entity.albumTitle,
        artwork = artworkMapper.toDomain(entity.artworkUrl),
        previewUrl = entity.previewUrl,
    )
}
