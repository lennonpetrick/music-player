package com.lennonpetrick.musicplayer.feature.library

import com.lennonpetrick.musicplayer.core.domain.model.Artwork
import com.lennonpetrick.musicplayer.core.domain.model.Song

internal fun aSong(
    artwork: Artwork? = Artwork(urlTemplate = "https://example.com/{width}x{height}bb.jpg"),
) = Song(
    id = 1L,
    title = "Get Lucky",
    artistName = "Daft Punk",
    albumId = 10L,
    albumTitle = "Random Access Memories",
    artwork = artwork,
    previewUrl = "https://example.com/1.m4a",
)
