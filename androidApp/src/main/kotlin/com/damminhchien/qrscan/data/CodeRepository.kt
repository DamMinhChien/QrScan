package com.damminhchien.qrscan.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val DUP_WINDOW_MS = 3000L

class CodeRepository(
    private val scanDao: ScanDao,
    private val savedCodeDao: SavedCodeDao,
) {
    fun history(): Flow<List<ScanRecord>> = scanDao.getHistory().map { list ->
        list.map { ScanRecord(it.id, it.raw, it.format, it.scannedAtMs) }
    }

    suspend fun addScan(raw: String, format: String, nowMs: Long): Boolean {
        val lastScan = scanDao.getLastScan()
        if (lastScan != null && lastScan.raw == raw && (nowMs - lastScan.scannedAtMs) < DUP_WINDOW_MS) {
            return false
        }
        scanDao.insert(ScanEntity(raw = raw, format = format, scannedAtMs = nowMs))
        return true
    }

    suspend fun deleteScan(id: Long) {
        scanDao.deleteById(id)
    }

    suspend fun clearHistory() {
        scanDao.clearAll()
    }

    fun saved(): Flow<List<SavedCode>> = savedCodeDao.getSavedCodes().map { list ->
        list.map { SavedCode(it.id, it.title, it.raw, it.createdAtMs) }
    }

    suspend fun save(title: String, raw: String, nowMs: Long = System.currentTimeMillis()) {
        savedCodeDao.insert(SavedCodeEntity(title = title, raw = raw, createdAtMs = nowMs))
    }

    suspend fun deleteSaved(id: Long) {
        savedCodeDao.deleteById(id)
    }
}
