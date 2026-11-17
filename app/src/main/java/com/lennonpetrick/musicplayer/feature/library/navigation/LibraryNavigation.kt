package com.lennonpetrick.musicplayer.feature.library.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lennonpetrick.musicplayer.feature.library.album.AlbumPlaceholder
import com.lennonpetrick.musicplayer.feature.library.home.HomePlaceholder
import kotlinx.serialization.Serializable

@Serializable
internal data object HomeRoute : NavKey

@Serializable
internal data class AlbumRoute(val albumId: Long) : NavKey

/** Entries for the library screens. */
internal fun EntryProviderScope<NavKey>.libraryEntries(
    onOpenPlayer: () -> Unit,
    onOpenAlbum: (albumId: Long) -> Unit,
    onBack: () -> Unit,
) {
    entry<HomeRoute> {
        HomePlaceholder(onOpenPlayer = onOpenPlayer, onOpenAlbum = onOpenAlbum)
    }
    entry<AlbumRoute> { route ->
        AlbumPlaceholder(albumId = route.albumId, onOpenPlayer = onOpenPlayer, onBack = onBack)
    }
}
