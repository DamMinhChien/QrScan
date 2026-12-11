package com.damminhchien.qrscan.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val raw: String,
    val format: String,
    val scannedAtMs: Long,
)
