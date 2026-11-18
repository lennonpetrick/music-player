package com.lennonpetrick.musicplayer.core.design.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/** Shows the snackbars of [hostState] above the navigation bar. */
@Composable
internal fun MessageSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.windowInsetsPadding(WindowInsets.navigationBars),
    ) { snackbarData ->
        Snackbar(
            snackbarData = snackbarData,
            containerColor = MusicPlayerTheme.colors.white,
            contentColor = MusicPlayerTheme.colors.black,
            actionColor = MusicPlayerTheme.colors.black,
        )
    }
}
