package com.lennonpetrick.musicplayer.feature.library.album

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumNotice
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUi
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiAction
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiState
import com.lennonpetrick.musicplayer.feature.library.component.previewSong
import com.lennonpetrick.musicplayer.testing.enableAppAccessibilityChecks
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
internal class AlbumContentTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val actions = mutableListOf<AlbumUiAction>()

    private val album = AlbumUi(
        title = "Discovery",
        artistName = "Daft Punk",
        artworkUrl = null,
        tracks = listOf(
            previewSong(id = 1L, title = "One More Time", artistName = "Daft Punk"),
            previewSong(id = 2L, title = "Aerodynamic", artistName = "Daft Punk"),
        ),
    )

    @Before
    fun setUp() {
        composeTestRule.enableAppAccessibilityChecks()
    }

    private fun setContent(uiState: AlbumUiState) {
        composeTestRule.setContent {
            MusicPlayerTheme {
                AlbumContent(uiState = uiState, onAction = actions::add, onBack = {})
            }
        }
    }

    private fun string(@StringRes id: Int): String = composeTestRule.activity.getString(id)

    @Test
    fun whenTheAlbumCantBeLoadedOfflineAndRetryIsClicked_thenItRefreshes() {
        setContent(AlbumUiState.Error(isOffline = true))

        composeTestRule.onNodeWithText(string(R.string.library_album_offline)).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.library_retry)).performClick()

        assertEquals(expected = listOf<AlbumUiAction>(AlbumUiAction.Refresh), actual = actions)
    }

    @Test
    fun whenATrackIsClicked_thenItPlaysFromThatTrack() {
        setContent(AlbumUiState.Loaded(album = album))

        composeTestRule.onNodeWithText("Aerodynamic").performClick()

        assertEquals(
            expected = listOf<AlbumUiAction>(AlbumUiAction.TrackClicked(index = 1)),
            actual = actions
        )
    }

    @Test
    fun whenTheRefreshFailsAndRetryIsClickedInTheNotice_thenItRefreshes() {
        setContent(AlbumUiState.Loaded(album = album, notice = AlbumNotice.RefreshFailed))

        composeTestRule.onNodeWithText(string(R.string.library_album_error_notice))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.library_retry)).performClick()
        composeTestRule.waitForIdle()

        assertEquals(
            expected = listOf(AlbumUiAction.NoticeShown, AlbumUiAction.Refresh),
            actual = actions,
        )
    }
}
