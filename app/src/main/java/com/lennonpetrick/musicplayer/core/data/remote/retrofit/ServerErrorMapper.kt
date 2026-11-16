package com.lennonpetrick.musicplayer.core.data.remote.retrofit

import com.lennonpetrick.musicplayer.core.domain.error.DataError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

internal class ServerErrorMapper @Inject constructor() {

    fun map(throwable: Throwable): DataError = when (throwable) {
        is IOException -> DataError.Network(throwable)
        is HttpException, is SerializationException -> DataError.Server(throwable)
        else -> DataError.Unknown(throwable)
    }
}
