package com.lennonpetrick.musicplayer.app.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import com.lennonpetrick.musicplayer.app.splash.SplashRoute
import com.lennonpetrick.musicplayer.app.splash.SplashScreen
import com.lennonpetrick.musicplayer.feature.library.navigation.AlbumRoute
import com.lennonpetrick.musicplayer.feature.library.navigation.HomeRoute
import com.lennonpetrick.musicplayer.feature.library.navigation.libraryEntries
import com.lennonpetrick.musicplayer.feature.player.navigation.PlayerRoute
import com.lennonpetrick.musicplayer.feature.player.navigation.playerEntries

/**
 * This compose represents the navigation display for the app.
 * It connects all the screens to each other through the given [backStack].
 */
@Composable
internal fun MusicPlayerNavDisplay(backStack: NavBackStack<NavKey>) {
    val popTransitionSpec = defaultPopTransitionSpec<NavKey>()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        predictivePopTransitionSpec = { popTransitionSpec() },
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
                onOpenAlbum = { albumId -> backStack.replacePlayerWith(AlbumRoute(albumId)) },
                onBack = { backStack.removeLastOrNull() },
            )
        },
    )
}

private fun NavBackStack<NavKey>.replaceAllWith(route: NavKey) {
    clear()
    add(route)
}

/** The player isn't kept under other screens: it can always be opened again from the mini player. */
private fun NavBackStack<NavKey>.replacePlayerWith(route: NavKey) {
    if (lastOrNull() is PlayerRoute) removeLastOrNull()
    if (lastOrNull() != route) add(route)
}
