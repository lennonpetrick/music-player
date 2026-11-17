package com.lennonpetrick.musicplayer.app.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.lennonpetrick.musicplayer.app.splash.SplashRoute
import com.lennonpetrick.musicplayer.app.splash.SplashScreen
import com.lennonpetrick.musicplayer.feature.library.navigation.AlbumRoute
import com.lennonpetrick.musicplayer.feature.library.navigation.HomeRoute
import com.lennonpetrick.musicplayer.feature.library.navigation.libraryEntries
import com.lennonpetrick.musicplayer.feature.player.navigation.PlayerRoute
import com.lennonpetrick.musicplayer.feature.player.navigation.playerEntries

/**
 * This compose represents the navigation display for the app.
 * It owns the back stack and connects all the screens to each other.
 */
@Composable
internal fun MusicPlayerNavDisplay() {
    val backStack = rememberNavBackStack(SplashRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<SplashRoute>(
                metadata = NavDisplay.transitionSpec { fadeIn() togetherWith fadeOut() },
            ) {
                SplashScreen(
                    // Home becomes the root, so Back from it leaves the app.
                    onFinished = { backStack.replaceAllWith(HomeRoute) },
                )
            }
            libraryEntries(
                onOpenPlayer = { backStack.add(PlayerRoute) },
                onOpenAlbum = { albumId -> backStack.add(AlbumRoute(albumId)) },
                onBack = { backStack.removeLastOrNull() },
            )
            playerEntries(
                onOpenAlbum = { albumId -> backStack.add(AlbumRoute(albumId)) },
                onBack = { backStack.removeLastOrNull() },
            )
        },
    )
}

private fun NavBackStack<NavKey>.replaceAllWith(route: NavKey) {
    clear()
    add(route)
}
