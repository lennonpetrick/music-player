package com.lennonpetrick.musicplayer.core.domain.error

internal sealed class DataError(cause: Throwable?) : Exception(cause) {

    /** When offline or when the request couldn't reach the server */
    class Network(cause: Throwable? = null) : DataError(cause)

    /** The server returns an error or an unexpected response */
    class Server(cause: Throwable? = null) : DataError(cause)

    /** Anything that doesn't fit the cases above */
    class Unknown(cause: Throwable? = null) : DataError(cause)
}
