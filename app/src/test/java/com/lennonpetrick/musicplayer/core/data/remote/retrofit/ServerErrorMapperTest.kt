package com.lennonpetrick.musicplayer.core.data.remote.retrofit

import com.lennonpetrick.musicplayer.core.domain.error.DataError
import io.mockk.mockk
import kotlinx.serialization.SerializationException
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.reflect.KClass
import kotlin.test.assertEquals
import kotlin.test.assertSame

internal class ServerErrorMapperTest {

    private val sut = ServerErrorMapper()

    @TestFactory
    fun `When mapping a throwable then it returns the matching data error keeping the cause`(): List<DynamicTest> =
        listOf<Pair<Throwable, KClass<out DataError>>>(
            IOException() to DataError.Network::class,
            UnknownHostException() to DataError.Network::class,
            SocketTimeoutException() to DataError.Network::class,
            mockk<HttpException>() to DataError.Server::class,
            SerializationException() to DataError.Server::class,
            IllegalStateException() to DataError.Unknown::class,
        ).map { (throwable, expected) ->
            dynamicTest("${throwable::class.simpleName} -> ${expected.simpleName}") {
                val actual = sut.map(throwable)

                assertEquals(expected = expected, actual = actual::class)
                assertSame(expected = throwable, actual = actual.cause)
            }
        }
}
