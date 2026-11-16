package com.lennonpetrick.musicplayer.core.data.remote.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator

/**
 * A single result. A response can mix tracks and collections (an album lookup returns the
 * album followed by its songs), and each type returns a different set of fields, so the
 * type is chosen by the `wrapperType` field.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
@JsonClassDiscriminator("wrapperType")
internal sealed interface MusicItemDto

@Serializable
@SerialName("track")
internal data class TrackDto(
    val kind: String,
    val trackId: Long,
    val trackName: String,
    val artistName: String,
    val collectionId: Long,
    val collectionName: String,
    val previewUrl: String,
    val discNumber: Int,
    val trackNumber: Int,
    /** Only returned when artwork is available. */
    val artworkUrl100: String? = null,
) : MusicItemDto

@Serializable
@SerialName("collection")
internal data class CollectionDto(
    val collectionId: Long,
    val collectionName: String,
    val artistName: String,
    /** Only returned when artwork is available. */
    val artworkUrl100: String? = null,
) : MusicItemDto
