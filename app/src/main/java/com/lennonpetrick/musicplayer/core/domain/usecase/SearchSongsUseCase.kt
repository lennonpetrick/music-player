package com.lennonpetrick.musicplayer.core.domain.usecase

import androidx.paging.PagingData
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.SongRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class SearchSongsUseCase @Inject constructor(
    private val songRepository: SongRepository,
) {

    fun search(query: String): Flow<PagingData<Song>> = songRepository.searchSongs(query.trim())
}
