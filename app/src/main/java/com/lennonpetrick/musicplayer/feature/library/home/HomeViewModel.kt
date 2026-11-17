package com.lennonpetrick.musicplayer.feature.library.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.lennonpetrick.musicplayer.core.domain.usecase.ObserveRecentlyPlayedUseCase
import com.lennonpetrick.musicplayer.core.domain.usecase.SearchSongsUseCase
import com.lennonpetrick.musicplayer.core.playback.PlaybackController
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiAction
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiEvent
import com.lennonpetrick.musicplayer.feature.library.home.model.HomeUiState
import com.lennonpetrick.musicplayer.feature.library.home.model.RecentlyPlayedUiState
import com.lennonpetrick.musicplayer.feature.library.mapper.SongUiMapper
import com.lennonpetrick.musicplayer.feature.library.model.SongUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class HomeViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeRecentlyPlayedUseCase: ObserveRecentlyPlayedUseCase,
    private val searchSongsUseCase: SearchSongsUseCase,
    private val songUiMapper: SongUiMapper,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val isSearchOpen = savedStateHandle.getStateFlow(KEY_SEARCH_OPEN, false)

    /*
     * The query is applied once typing pauses, so a search runs after the user
     * finishes typing rather than on every keystroke. Clearing it takes effect
     * immediately, bringing back the recently played songs without waiting.
     */
    private val searchQuery: StateFlow<String> = savedStateHandle.getStateFlow(
        key = KEY_QUERY,
        initialValue = "",
    )
        .debounce { query -> if (query.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
        .map { query -> query.trim() }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = savedStateHandle.get<String>(KEY_QUERY).orEmpty().trim(),
        )

    private val recentlyPlayed: Flow<RecentlyPlayedUiState> = observeRecentlyPlayedUseCase.observe()
        .map { songs -> RecentlyPlayedUiState.Loaded(songs.map(songUiMapper::toUi)) }

    val uiState: StateFlow<HomeUiState> = combine(
        isSearchOpen,
        searchQuery,
        recentlyPlayed,
    ) { isSearchOpen, searchQuery, recentlyPlayed ->
        HomeUiState(
            isSearchOpen = isSearchOpen,
            showsSearchResults = searchQuery.isNotEmpty(),
            recentlyPlayed = recentlyPlayed,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HomeUiState(),
    )

    /*
     * Empty while there's nothing to search. Also results of a previous query never show
     * for a new one.
     * */
    val searchResults: Flow<PagingData<SongUi>> = searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty())
                flowOf(PagingData.empty())
            else searchSongsUseCase.search(query)
        }
        .map { pagingData -> pagingData.map(songUiMapper::toUi) }
        .cachedIn(viewModelScope)

    private val _uiEvents = MutableSharedFlow<HomeUiEvent>()
    val uiEvents: SharedFlow<HomeUiEvent> = _uiEvents.asSharedFlow()

    fun onAction(action: HomeUiAction) {
        when (action) {
            is HomeUiAction.OpenSearch -> savedStateHandle[KEY_SEARCH_OPEN] = true
            is HomeUiAction.CloseSearch -> closeSearch()
            is HomeUiAction.QueryChanged -> savedStateHandle[KEY_QUERY] = action.query
            is HomeUiAction.SongClicked -> play(action.song)
        }
    }

    private fun closeSearch() {
        savedStateHandle[KEY_SEARCH_OPEN] = false
        savedStateHandle[KEY_QUERY] = ""
    }

    private fun play(song: SongUi) {
        playbackController.play(listOf(song.playbackItem))
        viewModelScope.launch { _uiEvents.emit(HomeUiEvent.OpenPlayer) }
    }

    private companion object {
        const val KEY_SEARCH_OPEN = "searchOpen"
        const val KEY_QUERY = "query"
        const val SEARCH_DEBOUNCE_MILLIS = 300L
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
