package com.lennonpetrick.musicplayer.core.design.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/** The header of screens: a back button, a title and optional [actions] at the end. */
@Composable
internal fun TopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 20.dp)
            .heightIn(min = 48.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(MusicPlayerIcons.Back),
                contentDescription = stringResource(R.string.design_back),
            )
        }
        // Without a title, e.g. while the album loads, there's nothing for screen readers to read.
        if (title.isNotEmpty()) {
            Text(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 3.dp)
                    .semantics { heading() },
                style = MusicPlayerTheme.typography.display18,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        actions()
    }
}

@Preview
@Composable
private fun TopBarPreview() {
    MusicPlayerTheme {
        TopBar(
            title = "Now playing",
            onBack = {},
            actions = {
                IconButton(onClick = {}) {
                    Icon(painter = painterResource(MusicPlayerIcons.More), contentDescription = null)
                }
            },
        )
    }
}
