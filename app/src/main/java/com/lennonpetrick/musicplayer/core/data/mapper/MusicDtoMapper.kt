package com.lennonpetrick.musicplayer.core.data.mapper

import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.AlbumWithTracks
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.data.remote.model.CollectionDto
import com.lennonpetrick.musicplayer.core.data.remote.model.MusicResponseDto
import com.lennonpetrick.musicplayer.core.data.remote.model.TrackDto
import javax.inject.Inject

internal class MusicDtoMapper @Inject constructor() {

    /** Maps the songs of [response], ignoring any other kind of result. */
    fun toSongEntities(response: MusicResponseDto): List<SongEntity> =
        response.results
            .filterIsInstance<TrackDto>()
            .filter { track -> track.kind == SONG_KIND }
            .map(::toSongEntity)

    /** Maps an album lookup, or returns `null` when [response] doesn't contain the album itself. */
    fun toAlbumWithTracks(response: MusicResponseDto): AlbumWithTracks? {
        val collection = response.results.filterIsInstance<CollectionDto>().firstOrNull() ?: return null
        return AlbumWithTracks(
            album = toAlbumEntity(collection),
            tracks = toSongEntities(response),
        )
    }

    private fun toSongEntity(track: TrackDto): SongEntity = SongEntity(
        id = track.trackId,
        title = track.trackName,
        artistName = track.artistName,
        albumId = track.collectionId,
        albumTitle = track.collectionName,
        artworkUrl = track.artworkUrl100,
        previewUrl = track.previewUrl,
        discNumber = track.discNumber,
        trackNumber = track.trackNumber,
    )

    private fun toAlbumEntity(collection: CollectionDto): AlbumEntity = AlbumEntity(
        id = collection.collectionId,
        title = collection.collectionName,
        artistName = collection.artistName,
        artworkUrl = collection.artworkUrl100,
    )

    private companion object {
        const val SONG_KIND = "song"
    }
}
