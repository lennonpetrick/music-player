package com.lennonpetrick.musicplayer.core.data.local.room

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.lennonpetrick.musicplayer.core.data.local.model.SearchRemoteKeyEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SearchResultEntity
import com.lennonpetrick.musicplayer.core.data.local.model.SongEntity
import java.time.Instant

@Dao
internal abstract class SearchDao : BaseSongDao() {

    @Query(
        """
        SELECT songs.* FROM songs
        INNER JOIN search_results ON songs.id = search_results.songId
        WHERE search_results.query = :query
        ORDER BY search_results.position
        """,
    )
    abstract fun searchResultsPagingSource(query: String): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM search_remote_keys WHERE query = :query")
    abstract suspend fun getSearchRemoteKey(query: String): SearchRemoteKeyEntity?

    /** Replaces the results of [query] and keeps only the [queriesToKeep] most recent queries. */
    @Transaction
    open suspend fun replaceSearchResults(
        query: String,
        songs: List<SongEntity>,
        nextOffset: Int?,
        updatedAt: Instant,
        queriesToKeep: Int,
    ) {
        deleteSearchResults(query)
        saveSearchPage(query, songs, firstPosition = 0)
        upsertSearchRemoteKey(SearchRemoteKeyEntity(query, nextOffset, updatedAt))

        // Cap cache
        deleteSearchResultsBeyond(queriesToKeep)
        deleteSearchRemoteKeysBeyond(queriesToKeep)
        deleteOrphanSongs()
    }

    @Transaction
    open suspend fun appendSearchResults(
        query: String,
        songs: List<SongEntity>,
        nextOffset: Int?,
        updatedAt: Instant,
    ) {
        // When getLastSearchPosition is null, then -1 is used to make firstPosition 0.
        val firstPosition = (getLastSearchPosition(query) ?: -1) + 1
        saveSearchPage(query, songs, firstPosition)
        upsertSearchRemoteKey(SearchRemoteKeyEntity(query, nextOffset, updatedAt))
    }

    private suspend fun saveSearchPage(query: String, songs: List<SongEntity>, firstPosition: Int) {
        upsertSongs(songs)
        insertSearchResults(
            songs.mapIndexed { index, song ->
                SearchResultEntity(query = query, songId = song.id, position = firstPosition + index)
            },
        )
    }

    @Query("SELECT MAX(position) FROM search_results WHERE query = :query")
    protected abstract suspend fun getLastSearchPosition(query: String): Int?

    /**
     * Insert songs to the search result and ignores the ones already in
     * the results of the same query.
     * */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertSearchResults(results: List<SearchResultEntity>)

    @Upsert
    protected abstract suspend fun upsertSearchRemoteKey(key: SearchRemoteKeyEntity)

    @Query("DELETE FROM search_results WHERE query = :query")
    protected abstract suspend fun deleteSearchResults(query: String)

    @Query(
        """
        DELETE FROM search_results WHERE query NOT IN (
            SELECT query FROM search_remote_keys ORDER BY updatedAt DESC LIMIT :queriesToKeep
        )
        """,
    )
    protected abstract suspend fun deleteSearchResultsBeyond(queriesToKeep: Int)

    @Query(
        """
        DELETE FROM search_remote_keys WHERE query NOT IN (
            SELECT query FROM search_remote_keys ORDER BY updatedAt DESC LIMIT :queriesToKeep
        )
        """,
    )
    protected abstract suspend fun deleteSearchRemoteKeysBeyond(queriesToKeep: Int)
}
