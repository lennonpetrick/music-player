package com.lennonpetrick.musicplayer.feature.library.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
internal fun HomePlaceholder(onOpenPlayer: () -> Unit, onOpenAlbum: (albumId: Long) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Home")
        TextButton(onClick = onOpenPlayer) { Text(text = "Open player") }
        TextButton(onClick = { onOpenAlbum(1L) }) { Text(text = "Open album") }
    }
}
