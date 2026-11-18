package com.lennonpetrick.musicplayer.feature.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lennonpetrick.musicplayer.core.domain.usecase.ObserveSongUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackError
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackState
import com.lennonpetrick.musicplayer.feature.player.mapper.PlayerProgressUiMapper
import com.lennonpetrick.musicplayer.feature.player.mapper.PlayerSongUiMapper
import com.lennonpetrick.musicplayer.feature.player.model.PlayerProgressUi
import com.lennonpetrick.musicplayer.feature.player.model.PlayerSongUi
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiAction
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiEvent
import com.lennonpetrick.musicplayer.feature.player.model.PlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Shows the song that's currently playing and controls the playback.
 * The song is read from the cache by its ID.
 */
@HiltViewModel
internal class PlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    observeSongUseCase: ObserveSongUseCase,
    private val playerSongUiMapper: PlayerSongUiMapper,
    private val playerProgressUiMapper: PlayerProgressUiMapper,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val currentSong: Flow<PlayerSongUi?> = playbackController.state
        .map { state -> state.currentMediaId?.toLongOrNull() }
        .distinctUntilChanged()
        .flatMapLatest { songId ->
            songId?.let(observeSongUseCase::observe) ?: flowOf(null)
        }
        .map { song -> song?.let(playerSongUiMapper::toUi) }

    val uiState: StateFlow<PlayerUiState> = combine(
        playbackController.state,
        currentSong,
        ::toUiState,
    )
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = PlayerUiState.Loading,
        )

    /** Where the seek bar is being dragged to, or null when it isn't. */
    private val seekFraction = MutableStateFlow<Float?>(null)

    private val playbackProgress: SharedFlow<PlaybackProgress> = playbackController.progress
        .shareIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            replay = 1,
        )

    /**
     * Kept apart from [uiState] because it changes several times per second while playing,
     * so only the seek bar and its times are updated.
     */
    val progress: StateFlow<PlayerProgressUi> = combine(
        playbackProgress,
        seekFraction,
        playerProgressUiMapper::toUi,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PlayerProgressUi.Initial,
    )

    private val _uiEvents = MutableSharedFlow<PlayerUiEvent>()
    val uiEvents: SharedFlow<PlayerUiEvent> = _uiEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            playbackController.errors.collect { error ->
                _uiEvents.emit(
                    PlayerUiEvent.ShowPlaybackError(
                        isOffline = error == PlaybackError.Network,
                    ),
                )
            }
        }
    }

    fun onAction(action: PlayerUiAction) {
        when (action) {
            is PlayerUiAction.TogglePlayPause -> playbackController.togglePlayPause()
            is PlayerUiAction.SkipToPrevious -> playbackController.skipToPrevious()
            is PlayerUiAction.SkipToNext -> playbackController.skipToNext()
            is PlayerUiAction.CycleRepeatMode -> playbackController.cycleRepeatMode()
            is PlayerUiAction.Seek -> seekFraction.value = action.fraction
            is PlayerUiAction.SeekFinished -> finishSeek()
            is PlayerUiAction.ViewAlbum -> viewAlbum()
            // After an error, toggling prepares the player again and resumes.
            is PlayerUiAction.Retry -> playbackController.togglePlayPause()
        }
    }

    /** Only seeks when the seek bar is released, so dragging doesn't seek on every move. */
    private fun finishSeek() {
        val fraction = seekFraction.value ?: return
        val duration = playbackProgress.replayCache.lastOrNull()?.duration ?: return
        playbackController.seekTo(duration * fraction.toDouble())
        seekFraction.value = null
    }

    private fun viewAlbum() {
        val song = (uiState.value as? PlayerUiState.Loaded)?.song ?: return
        viewModelScope.launch { _uiEvents.emit(PlayerUiEvent.OpenAlbum(song.albumId)) }
    }

    private fun toUiState(state: PlaybackState, song: PlayerSongUi?): PlayerUiState = when {
        state.currentMediaId == null -> PlayerUiState.Empty
        song == null -> PlayerUiState.Loading
        else -> PlayerUiState.Loaded(
            song = song,
            isPlaying = state.isPlaying,
            isBuffering = state.isBuffering,
            hasNext = state.hasNext,
            repeatMode = state.repeatMode,
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
