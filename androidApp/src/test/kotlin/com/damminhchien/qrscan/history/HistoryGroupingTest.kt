package com.damminhchien.qrscan.history

import com.damminhchien.qrscan.data.ScanRecord
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.assertEquals

class HistoryGroupingTest {
    private val utc: ZoneId = ZoneOffset.UTC

    private fun scanAt(id: Long, date: String, hour: Int): ScanRecord {
        val ms = LocalDate.parse(date).atTime(hour, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        return ScanRecord(id = id, raw = "x$id", format = "QR_CODE", scannedAtMs = ms)
    }

    @Test
    fun `gom theo ngay va giu thu tu moi nhat truoc`() {
        val groups = groupByDay(
            listOf(scanAt(3, "2026-12-11", 10), scanAt(2, "2026-12-11", 8), scanAt(1, "2026-12-10", 20)),
            utc,
        )
        assertEquals(listOf(LocalDate.parse("2026-12-11"), LocalDate.parse("2026-12-10")), groups.map { it.day })
        assertEquals(listOf(listOf(3L, 2L), listOf(1L)), groups.map { group -> group.records.map { it.id } })
    }

    @Test
    fun `ngay theo mui gio cua may, khong theo UTC`() {
        val lateEvening = scanAt(1, "2026-12-10", 18)
        val plus7 = groupByDay(listOf(lateEvening), ZoneOffset.ofHours(7))
        assertEquals(LocalDate.parse("2026-12-11"), plus7.single().day)
    }

    @Test
    fun `danh sach rong thi khong co nhom`() {
        assertEquals(emptyList(), groupByDay(emptyList(), utc))
    }
}
