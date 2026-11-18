package com.lennonpetrick.musicplayer.feature.library.album

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import com.lennonpetrick.musicplayer.core.domain.usecase.ObserveAlbumUseCase
import com.lennonpetrick.musicplayer.core.domain.usecase.RefreshAlbumUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumNotice
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUi
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiAction
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiEvent
import com.lennonpetrick.musicplayer.feature.library.album.model.AlbumUiState
import com.lennonpetrick.musicplayer.feature.library.mapper.AlbumUiMapper
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Shows the cached album right away and refreshes it from the network when opened,
 * making it offline first.
 * A failed refresh only becomes an error while there's no cached album to show.
 */
@HiltViewModel(assistedFactory = AlbumViewModel.Factory::class)
internal class AlbumViewModel @AssistedInject constructor(
    @Assisted private val albumId: Long,
    observeAlbumUseCase: ObserveAlbumUseCase,
    private val refreshAlbumUseCase: RefreshAlbumUseCase,
    private val albumUiMapper: AlbumUiMapper,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val refreshStatus = MutableStateFlow<RefreshStatus>(RefreshStatus.Idle)
    private var refreshJob: Job? = null

    val uiState: StateFlow<AlbumUiState> = combine(
        observeAlbumUseCase.observe(albumId)
            .map { album -> album?.let(albumUiMapper::toUi) },
        refreshStatus,
        ::toUiState,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = AlbumUiState.Loading,
    )

    private val _uiEvents = MutableSharedFlow<AlbumUiEvent>()
    val uiEvents: SharedFlow<AlbumUiEvent> = _uiEvents.asSharedFlow()

    init {
        refresh()
    }

    fun onAction(action: AlbumUiAction) {
        when (action) {
            AlbumUiAction.Refresh -> refresh()
            AlbumUiAction.NoticeShown -> refreshStatus.value = RefreshStatus.Idle
            is AlbumUiAction.TrackClicked -> play(startIndex = action.index)
        }
    }

    /** Ignored while a refresh is running, so pulling again doesn't start a second request. */
    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            refreshStatus.value = RefreshStatus.Refreshing
            refreshStatus.value = refreshAlbumUseCase.refresh(albumId).fold(
                onSuccess = { RefreshStatus.Idle },
                onFailure = { error ->
                    RefreshStatus.Failed(
                        isOffline = error is DataError.Network,
                    )
                },
            )
        }
    }

    /** Queues the entire album from the tapped track, so the player can skip through it. */
    private fun play(startIndex: Int) {
        val album = (uiState.value as? AlbumUiState.Loaded)?.album ?: return
        playbackController.play(
            items = album.tracks.map { track -> track.playbackItem },
            startIndex = startIndex,
        )
        viewModelScope.launch { _uiEvents.emit(AlbumUiEvent.OpenPlayer) }
    }

    private fun toUiState(album: AlbumUi?, refreshStatus: RefreshStatus): AlbumUiState = when {
        album != null -> AlbumUiState.Loaded(
            album = album,
            isRefreshing = refreshStatus is RefreshStatus.Refreshing,
            notice = (refreshStatus as? RefreshStatus.Failed)?.let { failed ->
                if (failed.isOffline) AlbumNotice.Offline else AlbumNotice.RefreshFailed
            },
        )

        refreshStatus is RefreshStatus.Failed -> AlbumUiState.Error(
            isOffline = refreshStatus.isOffline,
        )
        // Not cached yet: refreshing, or refreshed and waiting for the cache to emit it.
        else -> AlbumUiState.Loading
    }

    private sealed interface RefreshStatus {
        data object Idle : RefreshStatus
        data object Refreshing : RefreshStatus
        data class Failed(val isOffline: Boolean) : RefreshStatus
    }

    @AssistedFactory
    interface Factory {
        fun create(albumId: Long): AlbumViewModel
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
