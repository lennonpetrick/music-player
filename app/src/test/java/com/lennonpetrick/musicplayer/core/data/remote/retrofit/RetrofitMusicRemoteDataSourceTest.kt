package com.lennonpetrick.musicplayer.core.data.remote.retrofit

import com.lennonpetrick.musicplayer.core.data.remote.model.MusicItemDto
import com.lennonpetrick.musicplayer.core.data.remote.model.MusicResponseDto
import com.lennonpetrick.musicplayer.core.domain.error.DataError
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.assertThrows
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.assertEquals

internal class RetrofitMusicRemoteDataSourceTest {

    private val api = mockk<ITunesApi>()
    private val serverErrorMapper = mockk<ServerErrorMapper>()
    private val sut = RetrofitMusicRemoteDataSource(api, serverErrorMapper)

    /**
     * Emulated pagination: the API ignores `offset` and always returns results from the start,
     * so the data source requests `offset + limit` results and drops the first `offset`.
     * - `requestLimit`: the `limit` expected to be sent to the API.
     * - `returnedCount`: how many results the API returns for that request.
     * - `expectedPage`: indexes of the returned results that make up the page.
     */
    @TestFactory
    fun `When searching songs succeeds then it requests up to the page end and returns only the page`(): List<DynamicTest> =
        listOf(
            // First page: nothing to drop, so it requests exactly one page and returns all of it.
            SearchPageCase(offset = 0, limit = 25, requestLimit = 25, returnedCount = 25, expectedPage = 0 until 25),
            // Following page: it requests the previous page too and drops it.
            SearchPageCase(offset = 25, limit = 25, requestLimit = 50, returnedCount = 50, expectedPage = 25 until 50),
            // Last page: the API has fewer results than requested, so the page holds only the remaining ones.
            SearchPageCase(offset = 25, limit = 25, requestLimit = 50, returnedCount = 30, expectedPage = 25 until 30),
            // Page crossing the API cap: offset + limit (215) exceeds the API maximum (200), so the request
            // is capped at 200 and the page holds only the results before the cap.
            SearchPageCase(offset = 190, limit = 25, requestLimit = 200, returnedCount = 200, expectedPage = 190 until 200),
            // Offset beyond the available results: there are only 40 results, so the page is empty,
            // which means the end of the pagination.
            SearchPageCase(offset = 50, limit = 25, requestLimit = 75, returnedCount = 40, expectedPage = IntRange.EMPTY),
        ).map { case ->
            dynamicTest("offset = ${case.offset}, limit = ${case.limit}, ${case.returnedCount} returned") {
                runTest {
                    val items = List(case.returnedCount) { mockk<MusicItemDto>() }
                    val page = case.expectedPage.map { index -> items[index] }
                    val expected = Result.success(MusicResponseDto(resultCount = page.size, results = page))

                    coEvery {
                        api.search(term = "beatles", limit = case.requestLimit)
                    } returns MusicResponseDto(resultCount = items.size, results = items)

                    val actual = sut.searchSongs(term = "beatles", offset = case.offset, limit = case.limit)

                    assertEquals(expected = expected, actual = actual)
                }
            }
        }

    @Test
    fun `When the offset reaches the API result cap then it returns an empty page without requesting`() = runTest {
        val expected = Result.success(MusicResponseDto())

        val actual = sut.searchSongs(term = "beatles", offset = ITunesApi.MAX_LIMIT, limit = 25)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When searching songs fails then it returns the mapped error`() = runTest {
        val exception = IOException()
        val error = DataError.Network(exception)
        val expected = Result.failure<MusicResponseDto>(error)

        coEvery { api.search(term = "beatles", limit = 25) } throws exception
        every { serverErrorMapper.map(exception) } returns error

        val actual = sut.searchSongs(term = "beatles", offset = 0, limit = 25)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When looking up an album succeeds then it returns the response`() = runTest {
        val response = mockk<MusicResponseDto>()
        val expected = Result.success(response)

        coEvery { api.lookup(id = 10L) } returns response

        val actual = sut.lookupAlbum(albumId = 10L)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When looking up an album fails then it returns the mapped error`() = runTest {
        val exception = IOException()
        val error = DataError.Network(exception)
        val expected = Result.failure<MusicResponseDto>(error)

        coEvery { api.lookup(id = 10L) } throws exception
        every { serverErrorMapper.map(exception) } returns error

        val actual = sut.lookupAlbum(albumId = 10L)

        assertEquals(expected = expected, actual = actual)
    }

    @Test
    fun `When the request is cancelled then it rethrows the cancellation instead of mapping it`() = runTest {
        val expected = CancellationException()

        coEvery { api.lookup(id = 10L) } throws expected

        val actual = assertThrows<CancellationException> { sut.lookupAlbum(albumId = 10L) }

        assertEquals(expected = expected, actual = actual)
    }

    private data class SearchPageCase(
        val offset: Int,
        val limit: Int,
        val requestLimit: Int,
        val returnedCount: Int,
        val expectedPage: IntRange,
    )
}
