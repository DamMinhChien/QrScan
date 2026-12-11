package com.damminhchien.qrscan.data

data class ScanRecord(
    val id: Long = 0,
    val raw: String,
    val format: String,
    val scannedAtMs: Long,
)
