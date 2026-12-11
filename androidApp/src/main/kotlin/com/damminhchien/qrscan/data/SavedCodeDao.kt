package com.damminhchien.qrscan.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedCodeDao {
    @Query("SELECT * FROM saved_codes ORDER BY createdAtMs DESC")
    fun getSavedCodes(): Flow<List<SavedCodeEntity>>

    @Insert
    suspend fun insert(code: SavedCodeEntity): Long

    @Query("DELETE FROM saved_codes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
