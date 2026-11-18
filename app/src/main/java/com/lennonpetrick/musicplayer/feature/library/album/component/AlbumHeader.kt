package com.lennonpetrick.musicplayer.feature.library.album.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.core.design.component.ArtworkImage
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/** The album cover with its title and artist. */
@Composable
internal fun AlbumHeader(
    title: String,
    artistName: String,
    artworkUrl: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ArtworkImage(
            url = artworkUrl,
            modifier = Modifier.size(120.dp),
            shape = MusicPlayerTheme.shapes.extraLarge,
            placeholderIcon = painterResource(MusicPlayerIcons.MusicList),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MusicPlayerTheme.typography.display20,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = artistName,
                style = MusicPlayerTheme.typography.text14,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview
@Composable
private fun AlbumHeaderPreview() {
    MusicPlayerTheme {
        AlbumHeader(title = "Discovery", artistName = "Daft Punk", artworkUrl = null)
    }
}
