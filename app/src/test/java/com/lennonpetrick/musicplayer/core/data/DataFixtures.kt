package com.lennonpetrick.musicplayer.core.data

import com.lennonpetrick.musicplayer.core.data.local.model.AlbumEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import com.lennonpetrick.musicplayer.core.data.remote.model.CollectionDto
import com.lennonpetrick.musicplayer.core.data.remote.model.TrackDto

internal fun aTrackDto(
    trackId: Long = 1L,
    kind: String = "song",
    discNumber: Int = 1,
    trackNumber: Int = 1,
    artworkUrl100: String? = "https://example.com/$trackId/100x100bb.jpg",
): TrackDto = TrackDto(
    kind = kind,
    trackId = trackId,
    trackName = "Song $trackId",
    artistName = "Artist",
    collectionId = 10L,
    collectionName = "Album",
    previewUrl = "https://example.com/$trackId.m4a",
    discNumber = discNumber,
    trackNumber = trackNumber,
    artworkUrl100 = artworkUrl100,
)

internal fun aCollectionDto(
    collectionId: Long = 10L,
    artworkUrl100: String? = "https://example.com/album/100x100bb.jpg",
): CollectionDto = CollectionDto(
    collectionId = collectionId,
    collectionName = "Album",
    artistName = "Artist",
    artworkUrl100 = artworkUrl100,
)

internal fun aSongEntity(
    id: Long = 1L,
    discNumber: Int = 1,
    trackNumber: Int = 1,
    artworkUrl: String? = "https://example.com/$id/100x100bb.jpg",
): SongEntity = SongEntity(
    id = id,
    title = "Song $id",
    artistName = "Artist",
    albumId = 10L,
    albumTitle = "Album",
    artworkUrl = artworkUrl,
    previewUrl = "https://example.com/$id.m4a",
    discNumber = discNumber,
    trackNumber = trackNumber,
)

internal fun anAlbumEntity(
    id: Long = 10L,
    artworkUrl: String? = "https://example.com/album/100x100bb.jpg",
): AlbumEntity = AlbumEntity(
    id = id,
    title = "Album",
    artistName = "Artist",
    artworkUrl = artworkUrl,
)
