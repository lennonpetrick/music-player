package com.lennonpetrick.musicplayer.feature.player.miniplayer

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerSongUi
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerUiAction
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerUiState
import com.lennonpetrick.musicplayer.testing.enableAppAccessibilityChecks
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
internal class MiniPlayerContentTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val actions = mutableListOf<MiniPlayerUiAction>()
    private var playerOpenings = 0
    private var height: Dp? = null

    private val visible = MiniPlayerUiState.Visible(
        song = MiniPlayerSongUi(title = "Get Lucky", artistName = "Daft Punk", artworkUrl = null),
        isPlaying = false,
        isBuffering = false,
    )

    @Before
    fun setUp() {
        composeTestRule.enableAppAccessibilityChecks()
    }

    private fun setContent(uiState: MiniPlayerUiState) {
        composeTestRule.setContent {
            MusicPlayerTheme {
                MiniPlayerContent(
                    uiState = uiState,
                    progress = { 0.3f },
                    onAction = actions::add,
                    onOpenPlayer = { playerOpenings++ },
                    onHeightChange = { newHeight -> height = newHeight },
                )
            }
        }
    }

    private fun string(@StringRes id: Int): String = composeTestRule.activity.getString(id)

    private fun hasStateDescription(value: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)

    @Test
    fun whenHidden_thenItShowsNothingAndTakesNoRoom() {
        setContent(MiniPlayerUiState.Hidden)

        composeTestRule.onNodeWithContentDescription(string(R.string.player_play)).assertDoesNotExist()
        composeTestRule.runOnIdle { assertEquals(expected = 0.dp, actual = height) }
    }

    @Test
    fun whenVisible_thenItShowsTheSongAndReportsItsHeight() {
        setContent(visible)

        composeTestRule.onNodeWithText("Get Lucky").assertIsDisplayed()
        composeTestRule.onNodeWithText("Daft Punk").assertIsDisplayed()
        composeTestRule.runOnIdle { assertTrue(actual = (height ?: 0.dp) > 0.dp) }
    }

    @Test
    fun whenTheSongIsClicked_thenItOpensThePlayer() {
        setContent(visible)

        composeTestRule.onNodeWithText("Get Lucky").performClick()

        composeTestRule.runOnIdle { assertEquals(expected = 1, actual = playerOpenings) }
        assertEquals(expected = emptyList(), actual = actions)
    }

    @Test
    fun whenPausedAndPlayIsClicked_thenItTogglesPlayPauseWithoutOpeningThePlayer() {
        setContent(visible)

        composeTestRule.onNodeWithContentDescription(string(R.string.player_play)).performClick()

        assertEquals(expected = listOf<MiniPlayerUiAction>(MiniPlayerUiAction.TogglePlayPause), actual = actions)
        assertEquals(expected = 0, actual = playerOpenings)
    }

    @Test
    fun whenPlaying_thenThePlayButtonIsReadAsPause() {
        setContent(visible.copy(isPlaying = true))

        composeTestRule.onNodeWithContentDescription(string(R.string.player_pause)).assertIsDisplayed()
    }

    @Test
    fun whenBuffering_thenThePlayButtonIsReadAsLoading() {
        setContent(visible.copy(isBuffering = true))

        composeTestRule.onNodeWithContentDescription(string(R.string.player_play))
            .assert(hasStateDescription(string(R.string.player_buffering)))
    }
}
