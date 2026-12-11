package com.damminhchien.qrscan.history

import com.damminhchien.qrscan.data.ScanRecord
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Các lần quét trong cùng một ngày (theo múi giờ [ZoneId] đã cho), giữ nguyên thứ tự mới nhất trước. */
internal data class DayGroup(val day: LocalDate, val records: List<ScanRecord>)

internal fun groupByDay(records: List<ScanRecord>, zone: ZoneId = ZoneId.systemDefault()): List<DayGroup> =
    records
        .groupBy { Instant.ofEpochMilli(it.scannedAtMs).atZone(zone).toLocalDate() }
        .map { (day, list) -> DayGroup(day, list) }
