package com.damminhchien.qrscan.create

import com.damminhchien.qrscan.payload.WifiSecurity
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.common.BitMatrix
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Chuyển [BitMatrix] thành ảnh xám để ZXing giải mã lại (ô đen = 0, ô trắng = 255). */
private class MatrixSource(private val matrix: BitMatrix) : LuminanceSource(matrix.width, matrix.height) {
    override fun getRow(y: Int, row: ByteArray?): ByteArray {
        val out = row ?: ByteArray(width)
        for (x in 0 until width) out[x] = if (matrix[x, y]) BLACK else WHITE
        return out
    }

    override fun getMatrix(): ByteArray = ByteArray(width * height).also { bytes ->
        for (y in 0 until height) getRow(y, null).copyInto(bytes, y * width)
    }

    private companion object {
        const val BLACK: Byte = 0
        const val WHITE: Byte = -1
    }
}

private fun decode(content: String): String {
    val bitmap = BinaryBitmap(HybridBinarizer(MatrixSource(encodeQrMatrix(content, 400))))
    val hints = mapOf(DecodeHintType.CHARACTER_SET to "UTF-8")
    return QRCodeReader().decode(bitmap, hints).text
}

class QrEncoderTest {

    @Test
    fun `ma hoa roi giai ma lai ra dung noi dung`() {
        assertEquals("https://example.com/a?b=1", decode("https://example.com/a?b=1"))
    }

    @Test
    fun `tieng Viet co dau khong bi hong`() {
        assertEquals("Nguyễn Văn Ạ — đường Lê Lợi", decode("Nguyễn Văn Ạ — đường Lê Lợi"))
    }

    @Test
    fun `chuoi wifi va vietqr giai ma lai nguyen ven`() {
        val wifi = requireNotNull(buildContent(CreateInput.Wifi("Cafe;A", "p:w\\1", WifiSecurity.Wpa, hidden = false)))
        assertEquals(wifi, decode(wifi))
    }

    @Test
    fun `ma co le tren hai module va lon hon kich thuoc yeu cau`() {
        val matrix = encodeQrMatrix("abc", 300)
        assertTrue(matrix.width >= 300 && matrix.width == matrix.height)
        assertTrue(!matrix[0, 0] && !matrix[1, 1])
    }

    @Test
    fun `noi dung rong bi tu choi`() {
        assertFailsWith<IllegalArgumentException> { encodeQrMatrix("", 300) }
    }
}
