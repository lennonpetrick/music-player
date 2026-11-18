package com.lennonpetrick.musicplayer.core.design.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.icon.MusicPlayerIcons
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme

/** A bottom sheet with a centered [title] and [subtitle] above a list of [ActionSheetItem]s. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ActionSheet(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    items: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = sheetShape(),
        containerColor = sheetColor(),
        contentColor = MusicPlayerTheme.colors.text03,
        dragHandle = { Grabber() },
    ) {
        ActionSheetContent(title = title, subtitle = subtitle, items = items)
    }
}

@Composable
internal fun ActionSheetItem(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(MusicPlayerTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painter = painterResource(icon), contentDescription = null)
        Text(text = label, style = MusicPlayerTheme.typography.text16)
    }
}

@Composable
private fun ActionSheetContent(
    title: String,
    subtitle: String,
    items: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, start = 56.dp, end = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MusicPlayerTheme.typography.display18,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MusicPlayerTheme.typography.text14,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Column(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            content = items,
        )
    }
}

@Composable
private fun Grabber() {
    val description = stringResource(R.string.design_drag_handle)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            //Material makes the drag handle a button to dismiss the sheet, so it's labeled for screen readers.
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 5.dp)
                .background(MusicPlayerTheme.colors.alphaInvert25, CircleShape),
        )
    }
}

/**
 * The design blurs the content behind the translucent sheet, but window-based sheets can't blur
 * background content on Android versions before Android 12.
 * Instead, the sheet is displayed over a black background, producing the same solid gray
 * appearance without showing the underlying content.
 */
@Composable
private fun sheetColor(): Color = MusicPlayerTheme.colors.backgroundAlpha01
    .compositeOver(MusicPlayerTheme.colors.background00)

/** The sheet only rounds its top corners. */
@Composable
private fun sheetShape() = MusicPlayerTheme.shapes.large.copy(
    bottomStart = CornerSize(0.dp),
    bottomEnd = CornerSize(0.dp),
)

@Preview
@Composable
private fun ActionSheetContentPreview() {
    MusicPlayerTheme {
        Surface(
            shape = sheetShape(),
            color = sheetColor(),
        ) {
            Column {
                Grabber()
                ActionSheetContent(title = "Get Lucky", subtitle = "Daft Punk") {
                    ActionSheetItem(icon = MusicPlayerIcons.ViewAlbum, label = "View album", onClick = {})
                }
            }
        }
    }
}
