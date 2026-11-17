package com.lennonpetrick.musicplayer.feature.player.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lennonpetrick.musicplayer.feature.player.PlayerPlaceholder
import kotlinx.serialization.Serializable

@Serializable
internal data object PlayerRoute : NavKey

/** Entry for the player screen. */
internal fun EntryProviderScope<NavKey>.playerEntries(
    onOpenAlbum: (albumId: Long) -> Unit,
    onBack: () -> Unit,
) {
    entry<PlayerRoute> {
        PlayerPlaceholder(onOpenAlbum = onOpenAlbum, onBack = onBack)
    }
}
