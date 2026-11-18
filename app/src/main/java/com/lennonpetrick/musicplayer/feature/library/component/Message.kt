package com.lennonpetrick.musicplayer.feature.library.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/** A centered message for empty and error states. */
@Composable
internal fun Message(text: String, onRetry: (() -> Unit)? = null) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = text,
            // Read out when it replaces the screen's content.
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MusicPlayerTheme.typography.text14,
            color = MusicPlayerTheme.colors.text01,
            textAlign = TextAlign.Center,
        )
        onRetry?.let { RetryButton(onClick = it) }
    }
}

@Composable
internal fun RetryButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text = stringResource(R.string.library_retry),
            style = MusicPlayerTheme.typography.display16,
            color = MusicPlayerTheme.colors.text03,
        )
    }
}

@Preview
@Composable
private fun MessagePreview() {
    MusicPlayerTheme {
        Message(text = "Something went wrong.", onRetry = {})
    }
}
