package com.lennonpetrick.musicplayer.core.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
internal data class MusicResponseDto(
    val resultCount: Int = 0,
    val results: List<MusicItemDto> = emptyList(),
)
