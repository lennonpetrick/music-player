package com.lennonpetrick.musicplayer.core.playback

import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import com.lennonpetrick.musicplayer.core.playback.mapper.MediaItemMapper
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackError
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackItem
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackProgress
import com.lennonpetrick.musicplayer.core.playback.model.PlaybackState
import com.lennonpetrick.musicplayer.core.playback.model.RepeatMode
import com.lennonpetrick.musicplayer.core.playback.player.PlayerConnector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Connects to the playback service as soon as it's created.
 */
internal class PlaybackControllerImpl @Inject constructor(
    playerConnector: PlayerConnector,
    private val mediaItemMapper: MediaItemMapper,
    @param:PlaybackScope private val scope: CoroutineScope,
) : PlaybackController {

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _errors = MutableSharedFlow<PlaybackError>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val errors: Flow<PlaybackError> = _errors.asSharedFlow()

    /** Flow to broadcast changes to the player. */
    private val playerChanges = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            updateState(player)
        }

        override fun onPlayerError(error: PlaybackException) {
            _errors.tryEmit(error.toPlaybackError())
        }
    }

    private val player = scope.async {
        playerConnector.connect().also { player ->
            player.addListener(listener)
            updateState(player)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override val progress: Flow<PlaybackProgress> = playerChanges
        .flatMapLatest {
            flow {
                val player = player.await()
                emit(player.currentProgress())
                while (player.isPlaying) {
                    delay(PROGRESS_INTERVAL)
                    emit(player.currentProgress())
                }
            }
        }
        .distinctUntilChanged()

    override fun play(items: List<PlaybackItem>, startIndex: Int) = withPlayer {
        setMediaItems(
            items.map(mediaItemMapper::toMediaItem),
            startIndex,
            C.TIME_UNSET,
        )
        prepare()
        play()
    }

    override fun togglePlayPause() = withPlayer {
        when {
            playbackState == Player.STATE_IDLE -> {
                // After an error, the player needs to be prepared again.
                prepare()
                play()
            }
            playbackState == Player.STATE_ENDED -> {
                seekToDefaultPosition()
                play()
            }
            playWhenReady -> pause()
            else -> play()
        }
    }

    override fun skipToNext() = withPlayer { seekToNext() }

    override fun skipToPrevious() = withPlayer { seekToPrevious() }

    override fun seekTo(position: Duration) = withPlayer {
        seekTo(position.inWholeMilliseconds)
    }

    override fun cycleRepeatMode() = withPlayer {
        repeatMode = when (repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    private fun withPlayer(command: Player.() -> Unit) {
        scope.launch { player.await().command() }
    }

    private fun updateState(player: Player) {
        with(player) {
            _state.value = PlaybackState(
                currentMediaId = currentMediaItem?.mediaId,
                isPlaying = isPlaying,
                isBuffering = playbackState == Player.STATE_BUFFERING,
                hasPrevious = hasPreviousMediaItem(),
                hasNext = hasNextMediaItem(),
                repeatMode = repeatMode.toRepeatMode(),
            )
        }
        playerChanges.tryEmit(Unit)
    }

    private fun Player.currentProgress() = PlaybackProgress(
        position = currentPosition.coerceAtLeast(0).milliseconds,
        // Unknown until the preview is loaded.
        duration = duration.coerceAtLeast(0).milliseconds,
    )

    private fun Int.toRepeatMode(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatMode.All
        Player.REPEAT_MODE_ONE -> RepeatMode.One
        else -> RepeatMode.Off
    }

    private fun PlaybackException.toPlaybackError(): PlaybackError = when (errorCode) {
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
        -> PlaybackError.Network

        else -> PlaybackError.Unknown
    }

    private companion object {
        val PROGRESS_INTERVAL = 250.milliseconds
    }
}
