package com.damminhchien.qrscan.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Query("SELECT * FROM scan_history ORDER BY scannedAtMs DESC")
    fun getHistory(): Flow<List<ScanEntity>>

    @Query("SELECT * FROM scan_history ORDER BY scannedAtMs DESC LIMIT 1")
    suspend fun getLastScan(): ScanEntity?

    @Insert
    suspend fun insert(scan: ScanEntity): Long

    @Query("DELETE FROM scan_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM scan_history")
    suspend fun clearAll()
}
