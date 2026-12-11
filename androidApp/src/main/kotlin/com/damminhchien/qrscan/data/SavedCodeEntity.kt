package com.damminhchien.qrscan.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_codes")
data class SavedCodeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val raw: String,
    val createdAtMs: Long,
)
