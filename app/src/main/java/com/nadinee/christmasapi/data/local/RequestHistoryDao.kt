package com.nadinee.christmasapi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestHistoryDao {
    @Query("SELECT * FROM request_history ORDER BY timestampMillis DESC LIMIT 100")
    fun observeAll(): Flow<List<RequestHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: RequestHistoryEntity): Long

    @Query("UPDATE request_history SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Long, bookmarked: Boolean)

    @Query("DELETE FROM request_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM request_history WHERE isBookmarked = 0")
    suspend fun clearNonBookmarked()
}
