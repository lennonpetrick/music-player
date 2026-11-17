package com.lennonpetrick.musicplayer.feature.library.home

import androidx.lifecycle.SavedStateHandle
import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.usecase.ObserveRecentlyPlayedUseCase
import com.lennonpetrick.musicplayer.core.domain.usecase.SearchSongsUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiAction
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiEvent
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiState
import com.lennonpetrick.musicplayer.feature.library.home.model.RecentlyPlayedUiState
import com.lennonpetrick.musicplayer.feature.library.mapper.SongUiMapper
import com.lennonpetrick.musicplayer.feature.library.model.SongUi
import com.lennonpetrick.musicplayer.testing.MainDispatcherExtension
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
internal class HomeViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private val recentlyPlayed = MutableStateFlow<List<Song>>(emptyList())
    private val observeRecentlyPlayedUseCase = mockk<ObserveRecentlyPlayedUseCase> {
        every { observe() } returns recentlyPlayed
    }
    private val searchSongsUseCase = mockk<SearchSongsUseCase>()
    private val songUiMapper = mockk<SongUiMapper>()
    private val playbackController = mockk<PlaybackController>()

    private fun createSut(savedStateHandle: SavedStateHandle = SavedStateHandle()) = HomeViewModel(
        savedStateHandle = savedStateHandle,
        observeRecentlyPlayedUseCase = observeRecentlyPlayedUseCase,
        searchSongsUseCase = searchSongsUseCase,
        songUiMapper = songUiMapper,
        playbackController = playbackController,
    )

    @Test
    fun `When recently played songs are observed then they are shown as rows`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val songs = List(2) { mockk<Song>() }
            val rows = List(2) { mockk<SongUi>() }
            val expected = HomeUiState(recentlyPlayed = RecentlyPlayedUiState.Loaded(rows))

            songs.forEachIndexed { index, song -> every { songUiMapper.toUi(song) } returns rows[index] }
            recentlyPlayed.value = songs

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = expected, actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When typing a query then results show only once typing pauses`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val sut = createSut()

            sut.uiState.test {
                skipItems(1)
                sut.onAction(HomeUiAction.OpenSearch)
                assertEquals(
                    expected = HomeUiState(isSearchOpen = true, recentlyPlayed = NoRecents),
                    actual = awaitItem(),
                )

                sut.onAction(HomeUiAction.QueryChanged("beatles"))
                advanceTimeBy(299.milliseconds)
                expectNoEvents()

                advanceTimeBy(2.milliseconds)
                assertEquals(
                    expected = HomeUiState(
                        isSearchOpen = true,
                        showsSearchResults = true,
                        recentlyPlayed = NoRecents,
                    ),
                    actual = awaitItem(),
                )
            }
        }

    @Test
    fun `When the query settles then the results are its songs as rows`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val songs = List(2) { mockk<Song>() }
            val expected = List(2) { mockk<SongUi>() }

            every { searchSongsUseCase.search("beatles") } returns flowOf(PagingData.from(songs))
            songs.forEachIndexed { index, song -> every { songUiMapper.toUi(song) } returns expected[index] }

            val sut = createSut()
            sut.onAction(HomeUiAction.QueryChanged("  beatles "))
            advanceTimeBy(301.milliseconds)

            // The cached results flow never completes, so the snapshot is taken from its current PagingData.
            val actual = flowOf(sut.searchResults.first()).asSnapshot()

            assertEquals(expected = expected, actual = actual)
        }

    @Test
    fun `When the query is blank then nothing is searched`() = runTest(mainDispatcherExtension.dispatcher) {
        val sut = createSut()
        sut.onAction(HomeUiAction.QueryChanged("   "))
        advanceTimeBy(301.milliseconds)

        val actual = flowOf(sut.searchResults.first()).asSnapshot()

        assertEquals(expected = emptyList(), actual = actual)
        verify(exactly = 0) { searchSongsUseCase.search(any()) }
    }

    @Test
    fun `When closing search then the query is cleared and recently played songs show again`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val sut = createSut()

            sut.uiState.test {
                skipItems(1)
                sut.onAction(HomeUiAction.OpenSearch)
                sut.onAction(HomeUiAction.QueryChanged("beatles"))
                advanceTimeBy(301.milliseconds)
                assertEquals(
                    expected = HomeUiState(
                        isSearchOpen = true,
                        showsSearchResults = true,
                        recentlyPlayed = NoRecents,
                    ),
                    actual = expectMostRecentItem(),
                )

                sut.onAction(HomeUiAction.CloseSearch)

                assertEquals(expected = HomeUiState(recentlyPlayed = NoRecents), actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When the app is restored with a query then its results show without waiting`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val savedStateHandle = SavedStateHandle(mapOf("searchOpen" to true, "query" to "beatles"))
            val expected = HomeUiState(isSearchOpen = true, showsSearchResults = true, recentlyPlayed = NoRecents)

            val sut = createSut(savedStateHandle)

            sut.uiState.test {
                assertEquals(expected = expected, actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When a song is clicked then only that song plays and the player opens`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val playbackItem = mockk<PlaybackItem>()
            val song = mockk<SongUi> { every { this@mockk.playbackItem } returns playbackItem }
            val sut = createSut()

            every { playbackController.play(listOf(playbackItem)) } just runs

            sut.uiEvents.test {
                sut.onAction(HomeUiAction.SongClicked(song))

                assertEquals(expected = HomeUiEvent.OpenPlayer, actual = awaitItem())
            }
            verify(exactly = 1) { playbackController.play(listOf(playbackItem)) }
        }

    private companion object {
        val NoRecents = RecentlyPlayedUiState.Loaded(emptyList())
    }
}
