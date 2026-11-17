package com.lennonpetrick.musicplayer.feature.library.home

import androidx.paging.LoadState
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchFooter
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchNotice
import com.lennonpetrick.musicplayer.feature.library.home.model.SearchState
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.assertEquals

internal class SearchStateMapperTest {

    private val sut = SearchStateMapper

    private data class Case(
        val name: String,
        val refresh: LoadState,
        val append: LoadState = NotLoading,
        val itemCount: Int,
        val expected: SearchState,
    )

    @TestFactory
    fun `When mapping the load states then it returns what the search results show`() = listOf(
        Case(
            name = "first load with nothing cached",
            refresh = LoadState.Loading,
            itemCount = 0,
            expected = SearchState.Loading,
        ),
        Case(
            name = "offline with nothing cached",
            refresh = LoadState.Error(DataError.Network()),
            itemCount = 0,
            expected = SearchState.Error(isOffline = true),
        ),
        Case(
            name = "other error with nothing cached",
            refresh = LoadState.Error(DataError.Server()),
            itemCount = 0,
            expected = SearchState.Error(isOffline = false),
        ),
        Case(
            name = "no results",
            refresh = NotLoading,
            itemCount = 0,
            expected = SearchState.NoResults,
        ),
        Case(
            name = "results",
            refresh = NotLoading,
            itemCount = 3,
            expected = SearchState.Results(),
        ),
        Case(
            name = "refreshing cached results",
            refresh = LoadState.Loading,
            itemCount = 3,
            expected = SearchState.Results(),
        ),
        Case(
            name = "offline with cached results",
            refresh = LoadState.Error(DataError.Network()),
            itemCount = 3,
            expected = SearchState.Results(notice = SearchNotice.Offline),
        ),
        Case(
            name = "other error with cached results",
            refresh = LoadState.Error(DataError.Unknown()),
            itemCount = 3,
            expected = SearchState.Results(notice = SearchNotice.RefreshFailed),
        ),
        Case(
            name = "loading the next page",
            refresh = NotLoading,
            append = LoadState.Loading,
            itemCount = 3,
            expected = SearchState.Results(footer = SearchFooter.Loading),
        ),
        Case(
            name = "loading the next page failed",
            refresh = NotLoading,
            append = LoadState.Error(DataError.Network()),
            itemCount = 3,
            expected = SearchState.Results(footer = SearchFooter.Error),
        ),
    ).map { case ->
        dynamicTest(case.name) {
            val actual = sut.map(refresh = case.refresh, append = case.append, itemCount = case.itemCount)

            assertEquals(expected = case.expected, actual = actual)
        }
    }

    private companion object {
        val NotLoading = LoadState.NotLoading(endOfPaginationReached = false)
    }
}
