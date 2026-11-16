package com.lennonpetrick.musicplayer.core.data.remote.retrofit

import com.lennonpetrick.musicplayer.core.data.remote.model.MusicResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

internal interface ITunesApi {

    /**
     * The API ignores any `offset` parameter and always returns results from the start,
     * so only [limit] (up to [MAX_LIMIT]) affects which results come back.
     */
    @GET("search?media=music&entity=song")
    suspend fun search(
        @Query("term") term: String,
        @Query("limit") limit: Int,
    ): MusicResponseDto

    @GET("lookup?entity=song")
    suspend fun lookup(@Query("id") id: Long): MusicResponseDto

    companion object {
        const val BASE_URL = "https://itunes.apple.com/"
        const val MAX_LIMIT = 200
    }
}
