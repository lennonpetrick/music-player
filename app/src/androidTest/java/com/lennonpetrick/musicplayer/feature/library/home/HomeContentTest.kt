package com.lennonpetrick.musicplayer.feature.library.home

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lennonpetrick.musicplayer.R
import com.lennonpetrick.musicplayer.core.design.theme.MusicPlayerTheme
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import com.lennonpetrick.musicplayer.feature.library.component.previewSong
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiAction
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiState
import com.lennonpetrick.musicplayer.feature.library.home.model.RecentlyPlayedUiState
import com.lennonpetrick.musicplayer.feature.library.model.SongUi
import com.lennonpetrick.musicplayer.testing.enableAppAccessibilityChecks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
internal class HomeContentTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val actions = mutableListOf<HomeUiAction>()
    private val openedAlbumIds = mutableListOf<Long>()

    private val song = previewSong(id = 1L, title = "Get Lucky", artistName = "Daft Punk")

    @Before
    fun setUp() {
        composeTestRule.enableAppAccessibilityChecks()
    }

    private fun setContent(
        uiState: HomeUiState,
        searchResults: Flow<PagingData<SongUi>> = flowOf(PagingData.empty()),
    ) {
        composeTestRule.setContent {
            MusicPlayerTheme {
                HomeContent(
                    uiState = uiState,
                    searchResults = searchResults.collectAsLazyPagingItems(),
                    queryState = rememberTextFieldState(),
                    onAction = actions::add,
                    onOpenAlbum = openedAlbumIds::add,
                )
            }
        }
    }

    private fun string(@StringRes id: Int, vararg args: Any): String =
        composeTestRule.activity.getString(id, *args)

    @Test
    fun whenNothingWasPlayedYet_thenItShowsTheEmptyMessage() {
        setContent(HomeUiState(recentlyPlayed = RecentlyPlayedUiState.Loaded(songs = emptyList())))

        composeTestRule.onNodeWithText(string(R.string.library_recently_played_empty))
            .assertIsDisplayed()
    }

    @Test
    fun whenARecentlyPlayedSongIsClicked_thenItPlaysTheSong() {
        setContent(HomeUiState(recentlyPlayed = RecentlyPlayedUiState.Loaded(songs = listOf(song))))

        composeTestRule.onNodeWithText("Get Lucky").performClick()

        assertEquals(
            expected = listOf<HomeUiAction>(HomeUiAction.SongClicked(song)), actual = actions
        )
    }

    @Test
    fun whenTheSearchButtonIsClicked_thenItOpensSearch() {
        setContent(HomeUiState())

        composeTestRule.onNodeWithContentDescription(string(R.string.library_search)).performClick()

        assertEquals(expected = listOf<HomeUiAction>(HomeUiAction.OpenSearch), actual = actions)
    }

    @Test
    fun whenViewAlbumIsClickedInASongsOptions_thenItOpensTheAlbum() {
        setContent(HomeUiState(recentlyPlayed = RecentlyPlayedUiState.Loaded(songs = listOf(song))))

        composeTestRule.onNodeWithContentDescription(
            string(
                R.string.library_more_options, "Get Lucky"
            )
        ).performClick()
        composeTestRule.onNodeWithText(string(R.string.library_view_album)).performClick()

        assertEquals(expected = listOf(song.albumId), actual = openedAlbumIds)
    }

    @Test
    fun whenTheSearchFailsOfflineAndRetryIsClicked_thenItShowsTheResults() {
        val pagingSource = FailingOnceSearchSource(songs = listOf(song))
        val searchResults = Pager(PagingConfig(pageSize = 10)) { pagingSource }.flow

        setContent(HomeUiState(isSearchOpen = true, showsSearchResults = true), searchResults)

        composeTestRule.onNodeWithText(string(R.string.library_search_offline)).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.library_retry)).performClick()

        composeTestRule.onNodeWithText("Get Lucky").assertIsDisplayed()
    }

    /** Fails the first load as offline, then loads [songs] on retry. */
    private class FailingOnceSearchSource(private val songs: List<SongUi>) :
        PagingSource<Int, SongUi>() {

        private var hasFailed = false

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SongUi> {
            if (!hasFailed) {
                hasFailed = true
                return LoadResult.Error(DataError.Network())
            }
            return LoadResult.Page(data = songs, prevKey = null, nextKey = null)
        }

        override fun getRefreshKey(state: PagingState<Int, SongUi>): Int? = null
    }
}
