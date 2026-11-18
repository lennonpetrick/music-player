package com.lennonpetrick.musicplayer.feature.library.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.component.ArtworkImage
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import com.lennonpetrick.musicplayer.feature.library.model.SongUi

@Composable
internal fun SongRow(
    song: SongUi,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The more button keeps a 48dp touch target, so the end padding and the spacing are
    // reduced by its extra size to keep the design's gaps.
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClickLabel = stringResource(R.string.library_play), onClick = onClick)
            .padding(start = 24.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtworkImage(url = song.artworkUrl, modifier = Modifier.size(52.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = song.title,
                    style = MusicPlayerTheme.typography.text16,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artistName,
                    style = MusicPlayerTheme.typography.text12,
                    color = MusicPlayerTheme.colors.text00,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onMoreClick) {
            Icon(
                painter = painterResource(MusicPlayerIcons.More),
                contentDescription = stringResource(R.string.library_more_options, song.title),
                modifier = Modifier.size(20.dp),
                tint = MusicPlayerTheme.colors.element03,
            )
        }
    }
}

internal fun previewSong(id: Long, title: String, artistName: String) = SongUi(
    id = id,
    title = title,
    artistName = artistName,
    albumId = 10L,
    artworkUrl = null,
    playbackItem = PlaybackItem(
        mediaId = id.toString(),
        uri = "",
        title = title,
        artist = artistName,
        albumTitle = "",
        artworkUrl = null,
    ),
)

@Preview
@Composable
private fun SongRowPreview() {
    MusicPlayerTheme {
        SongRow(
            song = previewSong(
                id = 1L,
                title = "Get Lucky",
                artistName = "Daft Punk feat. Pharrell Williams",
            ),
            onClick = {},
            onMoreClick = {},
        )
    }
}
