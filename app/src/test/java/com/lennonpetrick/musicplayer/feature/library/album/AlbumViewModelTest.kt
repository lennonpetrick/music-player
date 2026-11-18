package com.lennonpetrick.musicplayer.feature.library.album

import app.cash.turbine.test
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import com.lennonpetrick.musicplayer.core.domain.model.Album
import com.lennonpetrick.musicplayer.core.domain.usecase.ObserveAlbumUseCase
import com.lennonpetrick.musicplayer.core.domain.usecase.RefreshAlbumUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumNotice
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUi
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiAction
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiEvent
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiState
import com.lennonpetrick.musicplayer.feature.library.mapper.AlbumUiMapper
import com.lennonpetrick.musicplayer.feature.library.model.SongUi
import com.lennonpetrick.musicplayer.testing.MainDispatcherExtension
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals

internal class AlbumViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private val cachedAlbum = MutableStateFlow<Album?>(null)
    private val observeAlbumUseCase = mockk<ObserveAlbumUseCase> {
        every { observe(ALBUM_ID) } returns cachedAlbum
    }
    private val refreshAlbumUseCase = mockk<RefreshAlbumUseCase>()
    private val albumUiMapper = mockk<AlbumUiMapper>()
    private val playbackController = mockk<PlaybackController>()

    private fun createSut() = AlbumViewModel(
        albumId = ALBUM_ID,
        observeAlbumUseCase = observeAlbumUseCase,
        refreshAlbumUseCase = refreshAlbumUseCase,
        albumUiMapper = albumUiMapper,
        playbackController = playbackController,
    )

    /** Caches an album that maps to [albumUi]. */
    private fun cache(albumUi: AlbumUi) {
        val album = mockk<Album>()
        every { albumUiMapper.toUi(album) } returns albumUi
        cachedAlbum.value = album
    }

    @Test
    fun `When the album isn't cached while it's fetched then it shows loading`() =
        runTest(mainDispatcherExtension.dispatcher) {
            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } coAnswers { CompletableDeferred<Result<Unit>>().await() }

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = AlbumUiState.Loading, actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When the album is cached then it shows while it refreshes, and stops refreshing once done`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val albumUi = mockk<AlbumUi>()
            val refreshResult = CompletableDeferred<Result<Unit>>()

            cache(albumUi)
            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } coAnswers { refreshResult.await() }

            val sut = createSut()

            sut.uiState.test {
                assertEquals(
                    expected = AlbumUiState.Loaded(album = albumUi, isRefreshing = true),
                    actual = expectMostRecentItem(),
                )

                refreshResult.complete(Result.success(Unit))

                assertEquals(expected = AlbumUiState.Loaded(album = albumUi), actual = awaitItem())
            }
        }

    @Test
    fun `When the album isn't cached and fetching it fails offline then it shows the offline error`() =
        runTest(mainDispatcherExtension.dispatcher) {
            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } returns Result.failure(DataError.Network())

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = AlbumUiState.Error(isOffline = true), actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When the album isn't cached and fetching it fails online then it shows the generic error`() =
        runTest(mainDispatcherExtension.dispatcher) {
            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } returns Result.failure(DataError.Server())

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = AlbumUiState.Error(isOffline = false), actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When the album is cached and refreshing it fails offline then it shows with the offline notice`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val albumUi = mockk<AlbumUi>()
            val expected = AlbumUiState.Loaded(album = albumUi, notice = AlbumNotice.Offline)

            cache(albumUi)
            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } returns Result.failure(DataError.Network())

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = expected, actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When the album is cached and refreshing it fails online then it shows with the failed notice`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val albumUi = mockk<AlbumUi>()
            val expected = AlbumUiState.Loaded(album = albumUi, notice = AlbumNotice.RefreshFailed)

            cache(albumUi)
            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } returns Result.failure(DataError.Server())

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = expected, actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When the album arrives after its refresh failed then it shows with the notice instead of the error`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val albumUi = mockk<AlbumUi>()

            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } returns Result.failure(DataError.Network())

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = AlbumUiState.Error(isOffline = true), actual = expectMostRecentItem())

                cache(albumUi)

                assertEquals(
                    expected = AlbumUiState.Loaded(album = albumUi, notice = AlbumNotice.Offline),
                    actual = awaitItem(),
                )
            }
        }

    @Test
    fun `When the notice is shown then it's cleared`() = runTest(mainDispatcherExtension.dispatcher) {
        val albumUi = mockk<AlbumUi>()

        cache(albumUi)
        coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } returns Result.failure(DataError.Network())

        val sut = createSut()

        sut.uiState.test {
            skipItems(1)
            sut.onAction(AlbumUiAction.NoticeShown)

            assertEquals(expected = AlbumUiState.Loaded(album = albumUi), actual = expectMostRecentItem())
        }
    }

    @Test
    fun `When retrying after an error then the album is fetched again and shows once cached`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val albumUi = mockk<AlbumUi>()

            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } returns Result.failure(DataError.Network())

            val sut = createSut()

            sut.uiState.test {
                assertEquals(expected = AlbumUiState.Error(isOffline = true), actual = expectMostRecentItem())

                coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } answers {
                    cache(albumUi)
                    Result.success(Unit)
                }
                sut.onAction(AlbumUiAction.Refresh)

                assertEquals(expected = AlbumUiState.Loaded(album = albumUi), actual = expectMostRecentItem())
            }
        }

    @Test
    fun `When refreshing while a refresh is running then no second refresh starts`() =
        runTest(mainDispatcherExtension.dispatcher) {
            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } coAnswers { CompletableDeferred<Result<Unit>>().await() }

            val sut = createSut()
            sut.onAction(AlbumUiAction.Refresh)

            coVerify(exactly = 1) { refreshAlbumUseCase.refresh(ALBUM_ID) }
        }

    @Test
    fun `When a track is clicked then the album is queued from that track and the player opens`() =
        runTest(mainDispatcherExtension.dispatcher) {
            val playbackItems = List(3) { mockk<PlaybackItem>() }
            val tracks = playbackItems.map { item -> mockk<SongUi> { every { playbackItem } returns item } }
            val albumUi = mockk<AlbumUi> { every { this@mockk.tracks } returns tracks }

            cache(albumUi)
            coEvery { refreshAlbumUseCase.refresh(ALBUM_ID) } returns Result.success(Unit)
            every { playbackController.play(playbackItems, startIndex = 1) } just runs

            val sut = createSut()

            sut.uiState.test {
                skipItems(1)
                sut.uiEvents.test {
                    sut.onAction(AlbumUiAction.TrackClicked(index = 1))

                    assertEquals(expected = AlbumUiEvent.OpenPlayer, actual = awaitItem())
                }
            }
            verify(exactly = 1) { playbackController.play(playbackItems, startIndex = 1) }
        }

    private companion object {
        const val ALBUM_ID = 10L
    }
}
