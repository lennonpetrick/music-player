package com.lennonpetrick.musicplayer.feature.player.miniplayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lennonpetrick.musicplayer.core.domain.usecase.ObserveSongUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackState
import com.lennonpetrick.musicplayer.feature.player.miniplayer.mapper.MiniPlayerSongUiMapper
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerSongUi
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerUiAction
import com.lennonpetrick.musicplayer.feature.player.miniplayer.model.MiniPlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.time.Duration

/** Shows the song that's currently playing in a compact form, and toggles its playback. */
@HiltViewModel
internal class MiniPlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    observeSongUseCase: ObserveSongUseCase,
    private val miniPlayerSongUiMapper: MiniPlayerSongUiMapper,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val currentSong: Flow<MiniPlayerSongUi?> = playbackController.state
        .map { state -> state.currentMediaId?.toLongOrNull() }
        .distinctUntilChanged()
        .flatMapLatest { songId ->
            songId?.let(observeSongUseCase::observe) ?: flowOf(null)
        }
        .map { song -> song?.let(miniPlayerSongUiMapper::toUi) }

    val uiState: StateFlow<MiniPlayerUiState> = combine(
        playbackController.state,
        currentSong,
        ::toUiState,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MiniPlayerUiState.Hidden,
    )

    /**
     * How far the song is, from 0 to 1.
     * Kept apart from [uiState] because it changes several times per second while playing,
     * so only the progress bar is updated.
     */
    val progress: StateFlow<Float> = playbackController.progress
        .map(::toFraction)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = 0f,
        )

    fun onAction(action: MiniPlayerUiAction) {
        when (action) {
            is MiniPlayerUiAction.TogglePlayPause -> playbackController.togglePlayPause()
        }
    }

    private fun toUiState(state: PlaybackState, song: MiniPlayerSongUi?): MiniPlayerUiState =
        if (state.currentMediaId == null || song == null)
            MiniPlayerUiState.Hidden
        else MiniPlayerUiState.Visible(
            song = song,
            isPlaying = state.isPlaying,
            isBuffering = state.isBuffering,
        )

    // The duration is unknown until the song is prepared.
    private fun toFraction(progress: PlaybackProgress): Float =
        if (progress.duration <= Duration.ZERO)
            0f
        else (progress.position / progress.duration).toFloat().coerceIn(0f, 1f)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
