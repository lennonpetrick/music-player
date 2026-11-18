package com.lennonpetrick.musicplayer.feature.player

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.core.playback.model.RepeatMode
import com.lennonpetrick.musicplayer.feature.player.model.PlayerProgressUi
import com.lennonpetrick.musicplayer.feature.player.model.PlayerSongUi
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiAction
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiState
import com.lennonpetrick.musicplayer.testing.enableAppAccessibilityChecks
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
internal class PlayerContentTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val actions = mutableListOf<PlayerUiAction>()

    private val loaded = PlayerUiState.Loaded(
        song = PlayerSongUi(title = "Get Lucky", artistName = "Daft Punk", albumId = 10L, artworkUrl = null),
        isPlaying = false,
        isBuffering = false,
        hasNext = true,
        repeatMode = RepeatMode.Off,
    )

    private val progress = PlayerProgressUi(
        fraction = 0.3f,
        elapsed = "0:09",
        remaining = "-0:21",
        duration = "0:30",
        canSeek = true,
    )

    @Before
    fun setUp() {
        composeTestRule.enableAppAccessibilityChecks()
    }

    private fun setContent(uiState: PlayerUiState) {
        composeTestRule.setContent {
            MusicPlayerTheme {
                PlayerContent(
                    uiState = uiState,
                    progress = { progress },
                    snackbarHostState = SnackbarHostState(),
                    onAction = actions::add,
                    onBack = {},
                )
            }
        }
    }

    private fun string(@StringRes id: Int, vararg args: Any): String = composeTestRule.activity.getString(id, *args)

    private fun hasStateDescription(value: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)

    @Test
    fun whenNothingIsPlaying_thenItShowsTheMessageWithoutOptions() {
        setContent(PlayerUiState.Empty)

        composeTestRule.onNodeWithText(string(R.string.player_nothing_playing)).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(string(R.string.player_more_options)).assertDoesNotExist()
    }

    @Test
    fun whenASongIsLoaded_thenItShowsTheSong() {
        setContent(loaded)

        composeTestRule.onNodeWithText("Get Lucky").assertIsDisplayed()
        composeTestRule.onNodeWithText("Daft Punk").assertIsDisplayed()
    }

    @Test
    fun whenPausedAndPlayIsClicked_thenItTogglesPlayPause() {
        setContent(loaded)

        composeTestRule.onNodeWithContentDescription(string(R.string.player_play)).performClick()

        assertEquals(expected = listOf<PlayerUiAction>(PlayerUiAction.TogglePlayPause), actual = actions)
    }

    @Test
    fun whenPlaying_thenThePlayButtonIsReadAsPause() {
        setContent(loaded.copy(isPlaying = true))

        composeTestRule.onNodeWithContentDescription(string(R.string.player_pause)).assertIsDisplayed()
    }

    @Test
    fun whenBuffering_thenThePlayButtonIsReadAsLoading() {
        setContent(loaded.copy(isBuffering = true))

        composeTestRule.onNodeWithContentDescription(string(R.string.player_play))
            .assert(hasStateDescription(string(R.string.player_buffering)))
    }

    @Test
    fun whenThereIsNoNextSong_thenNextIsDisabled() {
        setContent(loaded.copy(hasNext = false))

        composeTestRule.onNodeWithContentDescription(string(R.string.player_next)).assertIsNotEnabled()
    }

    @Test
    fun whenRepeatingTheCurrentSong_thenRepeatIsReadWithItsMode() {
        setContent(loaded.copy(repeatMode = RepeatMode.One))

        composeTestRule.onNodeWithContentDescription(string(R.string.player_repeat))
            .assert(hasStateDescription(string(R.string.player_repeat_one)))
    }

    @Test
    fun whenRepeatIsClicked_thenItCyclesTheRepeatMode() {
        setContent(loaded)

        composeTestRule.onNodeWithContentDescription(string(R.string.player_repeat)).performClick()

        assertEquals(expected = listOf<PlayerUiAction>(PlayerUiAction.CycleRepeatMode), actual = actions)
    }

    @Test
    fun whenASongIsLoaded_thenTheSeekBarIsReadAsTime() {
        setContent(loaded)

        composeTestRule.onNodeWithContentDescription(string(R.string.player_seek))
            .assert(hasStateDescription(string(R.string.player_seek_state, "0:09", "0:30")))
    }

    @Test
    fun whenTheSeekBarIsSet_thenItSeeksAndFinishes() {
        setContent(loaded)

        composeTestRule.onNodeWithContentDescription(string(R.string.player_seek))
            .performSemanticsAction(SemanticsActions.SetProgress) { setProgress -> setProgress(0.5f) }

        assertEquals(
            expected = listOf<PlayerUiAction>(PlayerUiAction.Seek(fraction = 0.5f), PlayerUiAction.SeekFinished),
            actual = actions,
        )
    }

    @Test
    fun whenViewAlbumIsClickedInTheOptions_thenItViewsTheAlbum() {
        setContent(loaded)

        composeTestRule.onNodeWithContentDescription(string(R.string.player_more_options)).performClick()
        composeTestRule.onNodeWithText(string(R.string.player_view_album)).performClick()

        assertEquals(expected = listOf<PlayerUiAction>(PlayerUiAction.ViewAlbum), actual = actions)
    }
}
