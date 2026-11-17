package com.lennonpetrick.musicplayer.core.playback.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.lennonpetrick.musicplayer.core.playback.service.PlaybackService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.guava.await
import javax.inject.Inject

/** Must be called on the main thread, since the controller is bound to the thread that builds it. */
internal class MediaControllerConnector @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PlayerConnector {

    override suspend fun connect(): Player {
        val token = SessionToken(
            context,
            ComponentName(
                context,
                PlaybackService::class.java,
            ),
        )
        return MediaController.Builder(context, token).buildAsync().await()
    }
}
