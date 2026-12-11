package com.damminhchien.qrscan.data

data class SavedCode(
    val id: Long = 0,
    val title: String,
    val raw: String,
    val createdAtMs: Long,
)
