package com.lennonpetrick.musicplayer.core.data.remote.retrofit

import com.lennonpetrick.musicplayer.core.data.remote.MusicRemoteDataSource
import com.lennonpetrick.musicplayer.core.data.remote.model.MusicResponseDto
import com.lennonpetrick.musicplayer.core.data.remote.retrofit.ITunesApi.Companion.MAX_LIMIT
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

internal class RetrofitMusicRemoteDataSource @Inject constructor(
    private val api: ITunesApi,
    private val serverErrorMapper: ServerErrorMapper,
) : MusicRemoteDataSource {

    /**
     * Emulates [offset], which the API ignores: it requests everything up to `offset + limit`
     * and drops the first [offset] results. The API caps results at [MAX_LIMIT], so an
     * [offset] beyond it returns an empty page, signaling the end of the results.
     */
    override suspend fun searchSongs(term: String, offset: Int, limit: Int): Result<MusicResponseDto> {
        if (offset >= MAX_LIMIT) return Result.success(MusicResponseDto())

        val requestLimit = (offset + limit).coerceAtMost(MAX_LIMIT)
        return request { api.search(term = term, limit = requestLimit) }
            .map { response ->
                val page = response.results.drop(offset)
                MusicResponseDto(resultCount = page.size, results = page)
            }
    }

    override suspend fun lookupAlbum(albumId: Long): Result<MusicResponseDto> =
        request { api.lookup(id = albumId) }

    private suspend fun <T> request(call: suspend () -> T): Result<T> =
        try {
            Result.success(call())
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(serverErrorMapper.map(exception))
        }
}
