package com.lennonpetrick.musicplayer.core.data.mapper

import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.domain.model.Album
import javax.inject.Inject

internal class AlbumMapper @Inject constructor(
    private val songMapper: SongMapper,
    private val artworkMapper: ArtworkMapper,
) {

    fun toDomain(albumWithTracks: AlbumWithTracks): Album = Album(
        id = albumWithTracks.album.id,
        title = albumWithTracks.album.title,
        artistName = albumWithTracks.album.artistName,
        artwork = artworkMapper.toDomain(albumWithTracks.album.artworkUrl),
        tracks = albumWithTracks.tracks.map(songMapper::toDomain),
    )
}
