package com.lennonpetrick.musicplayer.feature.library.album.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.component.ArtworkImage
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.feature.library.component.previewSong
import com.lennonpetrick.musicplayer.feature.library.model.SongUi

/** The track row of the album screen. */
@Composable
internal fun AlbumTrackRow(
    track: SongUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.library_play),
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArtworkImage(url = track.artworkUrl, modifier = Modifier.size(44.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = track.title,
                style = MusicPlayerTheme.typography.text16,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artistName,
                style = MusicPlayerTheme.typography.text12,
                color = MusicPlayerTheme.colors.text00,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview
@Composable
private fun AlbumTrackRowPreview() {
    MusicPlayerTheme {
        AlbumTrackRow(
            track = previewSong(id = 1L, title = "One More Time", artistName = "Daft Punk"),
            onClick = {},
        )
    }
}
