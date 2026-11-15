package com.lennonpetrick.musicplayer.core.domain.usecase

import androidx.paging.PagingData
import com.lennonpetrick.musicplayer.core.domain.model.Song
import com.lennonpetrick.musicplayer.core.domain.repository.SongRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.assertSame

internal class SearchSongsUseCaseTest {

    private val songRepository = mockk<SongRepository>()
    private val sut = SearchSongsUseCase(songRepository)

    @ParameterizedTest(name = "query = \"{0}\"")
    @CsvSource(
        "beatles, beatles",
        "'  beatles  ', beatles",
        "'\tthe beatles\n', the beatles",
    )
    fun `When searching then it returns the repository results for the trimmed query`(
        query: String,
        trimmedQuery: String,
    ) {
        val expected: Flow<PagingData<Song>> = flowOf(PagingData.empty())

        every { songRepository.searchSongs(trimmedQuery) } returns expected

        val actual = sut.search(query)

        assertSame(expected = expected, actual = actual)
    }
}
