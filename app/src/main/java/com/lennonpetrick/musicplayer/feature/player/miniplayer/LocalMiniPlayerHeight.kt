package com.lennonpetrick.musicplayer.feature.player.miniplayer

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * The height of the mini player floating over the screens, zero while it's hidden.
 * It includes the navigation bar, so screens use it to keep their bottom content
 * clear of the mini player.
 */
internal val LocalMiniPlayerHeight = compositionLocalOf { 0.dp }
