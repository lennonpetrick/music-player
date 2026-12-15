package com.lennonpetrick.musicplayer.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.rememberNavBackStack
import com.lennonpetrick.musicplayer.app.navigation.MusicPlayerNavDisplay
import com.lennonpetrick.musicplayer.app.splash.SplashRoute
import com.lennonpetrick.musicplayer.feature.player.miniplayer.LocalMiniPlayerHeight
import com.lennonpetrick.musicplayer.feature.player.miniplayer.MiniPlayer
import com.lennonpetrick.musicplayer.feature.player.navigation.PlayerRoute

/**
 * The app's root layout: the screens, with the mini player floating over every one
 * but the splash and the player.
 * The mini player stays in place as the screens change under it.
 */
@Composable
internal fun MusicPlayerRoot() {
    val backStack = rememberNavBackStack(SplashRoute)
    val showsMiniPlayer = backStack.lastOrNull().let { route ->
        route !is SplashRoute && route !is PlayerRoute
    }
    var miniPlayerHeight by remember { mutableStateOf(0.dp) }

    Box(modifier = Modifier.fillMaxSize()) {
        val localValue = LocalMiniPlayerHeight provides if (showsMiniPlayer) miniPlayerHeight else 0.dp
        CompositionLocalProvider(localValue) {
            MusicPlayerNavDisplay(backStack = backStack)
        }

        AnimatedVisibility(
            visible = showsMiniPlayer,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { height -> height },
            exit = slideOutVertically { height -> height },
        ) {
            MiniPlayer(
                onOpenPlayer = { backStack.add(PlayerRoute) },
                onHeightChange = { height -> miniPlayerHeight = height },
            )
        }
    }
}
