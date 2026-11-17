package com.lennonpetrick.musicplayer.feature.library.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

@Composable
internal fun SearchField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = FocusRequester(),
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    BasicTextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        textStyle = MusicPlayerTheme.typography.text16.copy(
            color = MusicPlayerTheme.colors.text03,
        ),
        cursorBrush = SolidColor(MusicPlayerTheme.colors.text03),
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search,
        ),
        // Results already follow the typed text, so the search key only hides the keyboard.
        onKeyboardAction = { keyboardController?.hide() },
        decorator = { innerTextField ->
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .clip(MusicPlayerTheme.shapes.medium)
                    .background(MusicPlayerTheme.colors.alphaInvert10)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(MusicPlayerIcons.Search),
                    contentDescription = null,
                    tint = MusicPlayerTheme.colors.alphaInvert25,
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (state.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.library_search),
                            style = MusicPlayerTheme.typography.text16,
                            color = MusicPlayerTheme.colors.text01,
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

@Preview
@Composable
private fun SearchFieldPreview() {
    MusicPlayerTheme {
        SearchField(
            state = rememberTextFieldState(),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
    }
}
