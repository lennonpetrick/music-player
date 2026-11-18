package com.lennonpetrick.musicplayer.feature.library.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/** The "Songs" title, with the search button while the search field is closed. */
@Composable
internal fun HomeHeader(
    showsSearchButton: Boolean,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 20.dp)
            .heightIn(min = 48.dp)
            .padding(start = 24.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.library_home_title),
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = MusicPlayerTheme.typography.display24,
        )
        if (showsSearchButton) {
            IconButton(onClick = onSearchClick) {
                Icon(
                    painter = painterResource(MusicPlayerIcons.Search),
                    contentDescription = stringResource(R.string.library_search),
                )
            }
        }
    }
}

@Preview
@Composable
private fun HomeHeaderPreview() {
    MusicPlayerTheme {
        HomeHeader(showsSearchButton = true, onSearchClick = {})
    }
}
