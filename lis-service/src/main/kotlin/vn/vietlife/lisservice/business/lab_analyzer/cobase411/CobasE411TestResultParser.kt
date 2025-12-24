package vn.vietlife.lisservice.business.lab_analyzer.cobase411

import vn.vietlife.lisservice.business.lab_analyzer.ETB
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.text.split


class CobasE411TestResult(
    val applicationCode: String,
    val value: String?,
    val unit: String? = null,
    val flag: String? = null
)

class AstmMessage {
    var header: String? = null
    var resultGroup: MutableList<SampleRecordGroup> = mutableListOf()
    var queryGroup: MutableList<QueryRecord> = mutableListOf()
    var terminator: String? = null

    fun isInquiry(): Boolean {
        return queryGroup.isNotEmpty()
    }

    fun isTestResult(): Boolean {
        return resultGroup.isNotEmpty()
    }
}

data class TestInquiry(val sid: String, val instrumentSID: String, val applicationCodes: List<String>)

class CobasE411AstmLisResponseMessage(val enquiries: List<TestInquiry>) {

    // ==============================
    // ASTM constants (E1381 Data Link)
    // ==============================
    companion object {
        const val STX: Byte = 0x02
        const val ETX: Byte = 0x03
        const val ETB: Byte = 0x17
        const val CR: Byte = 0x0D
        const val LF: Byte = 0x0A

        // Max data segment per frame (ASTM): 240 ASCII chars
        private const val MAX_FRAME_SEGMENT = 240
    }

    // ==============================
    // Public API
    // ==============================

    /**
     * Tạo danh sách frame ASTM (byte[]) cho phản hồi nhiều mẫu:
     * - Một Header (H) ở đầu
     * - Một hoặc nhiều Order (O) cho từng yêu cầu (không có P nếu không có demographics)
     * - Một Termination (L) ở cuối: L|1|F (đã gửi đủ)
     *
     * Ghi chú chuẩn:
     * - Checksum là binary-sum modulo-256 từ sequence → dataSegment → ETB/ETX,
     *   biểu diễn 2 ký tự hex in hoa (00..FF). (Frame Checksum – trang 3-8) 〔Siemens Guide〕
     * - Cấu trúc frame: <STX> + seqDigit + dataSegment + (ETB|ETX) + checksum + <CR><LF>.
     *   Tất cả frame trừ frame cuối dùng ETB; frame cuối dùng ETX. (Sender messages – trang 3-35) 〔Siemens Guide〕
     * - O26 phải là O\Q khi trả lời query (Troubleshooting & Record Data Contents – trang 3-58, 5-2/5-3). 〔Siemens Guide〕
     */
    fun buildFrames(): List<ByteArray> {

        // 1) Application records: H + (O for each enquiry) + L
        val records = mutableListOf<String>()

        // Header (H) – theo E1394
        val header = "H|\\^&\r"
        records += header

// Thêm Patient record (P) tại đây
        // Một O-record cho mỗi enquiry: không có Patient (P) vì không có demographics
        enquiries.forEachIndexed { idx, enquiry ->
            records += buildPatientRecord()
            records += buildOrderRecord(
                sid = enquiry.sid,
                instrumentSID = enquiry.instrumentSID,
                applicationCodes = enquiry.applicationCodes,
                orderSeq = (idx + 1) // O2 sequence: 1..n
            )
        }

        // Termination (L) – dùng F (đã gửi đủ dữ liệu)
        records += "L|1|F\r"

        // 2) Đóng gói ASTM frames cho toàn bộ message
        return buildAstmFrames(records)
    }

    private fun buildPatientRecord(): String {
        // P|1|PATID1234||Nguyen^Van^A|19900101|M||||||||||||||ER1<CR>
        return "P|1\r"
    }

    /**
     * Tiện ích: in frame ở dạng mnemonics (để kiểm tra/log)
     */
    fun visualize(frames: List<ByteArray>): String =
        frames.joinToString("\n\n") { visualizeFrame(it) }

    // ==============================
    // Application-layer builders (E1394)
    // ==============================

    /**
     * Tạo Order record O cho một mẫu:
     * - O3 = SID (không tiền tố “SID”)
     * - O5 = danh sách test: mỗi test là “^^^LISCODE”; lặp bằng repeat delimiter “\”
     * - O6 = Priority: R (Routine) – tùy chỉnh nếu cần
     * - O26 = O\Q (Order in response to Query)
     * - Kết thúc record bằng <CR>
     */
    private fun buildOrderRecord(
        sid: String,
        instrumentSID: String,
        applicationCodes: List<String>,
        orderSeq: Int
    ): String {
        val o5List = applicationCodes.joinToString(separator = "\\") { "^^^$it^" }

        // Các trường trống từ O7..O11 (5) + O12 (1) + O13..O25 (13) = 19 dấu ‘|’
        val empties = "|".repeat(10)

        // Lưu ý: Không thêm tiền tố "SID" vào O3 nếu hệ thống không yêu cầu;
        // theo ví dụ chính thức, O3 là “18653”, v.v. (Record Data Contents). 〔Siemens Guide〕
        val now = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
        val formatted = now.format(formatter)
        return "O|$orderSeq|$sid|$instrumentSID|$o5List|R||$formatted||||A||||1${empties}O\r"
    }

    // ==============================
    // Data-link builders (E1381)
    // ==============================

    /**
     * Đóng gói toàn bộ danh sách application records thành ASTM frames:
     * - Chia record dài > 240 ký tự thành nhiều frame segment (giữ nguyên chuỗi record; CR sẽ nằm ở frame cuối cùng của record)
     * - Sequence: 1..7,0,1.. (modulo 8), bắt đầu bằng ‘1’ cho frame đầu
     * - ETB cho mọi frame trừ frame cuối cùng của message; ETX cho frame cuối
     */
    private fun buildAstmFrames(records: List<String>): List<ByteArray> {
        val frames = mutableListOf<ByteArray>()
        var seqNum = 1 // 1..7, rồi 0, rồi lại 1..

        // Gom tất cả segment (mỗi record có thể chia thành nhiều segment <=240)
        val allSegments = mutableListOf<String>()
        records.forEach { rec ->
            allSegments += chunkDataSegment(rec, MAX_FRAME_SEGMENT)
        }

        allSegments.forEachIndexed { idx, seg ->
            val isFinalFrame = (idx == allSegments.lastIndex)
            val seqDigit = toSeqDigit(seqNum)
            frames += buildFrame(seqDigit, seg, isFinalFrame)

            seqNum = nextSeq(seqNum)
        }

        return frames
    }

    /**
     * Chia chuỗi record thành các segment có độ dài tối đa maxLen (ASCII),
     * để phù hợp giới hạn 240 ký tự cho data segment (E1381). 〔Siemens Guide〕
     */
    private fun chunkDataSegment(record: String, maxLen: Int): List<String> {
        val segments = mutableListOf<String>()
        var i = 0
        while (i < record.length) {
            val end = minOf(i + maxLen, record.length)
            segments += record.substring(i, end)
            i = end
        }
        return segments
    }

    /**
     * Tạo 1 frame ASTM:
     * <STX> + seqDigit + dataSegment + (ETB|ETX) + checksum(2 ASCII) + <CR><LF>
     */
    private fun buildFrame(seqDigit: Char, dataSegment: String, finalFrame: Boolean): ByteArray {
        val dataBytes = dataSegment.toByteArray(Charsets.US_ASCII)
        val cs = checksum(seqDigit, dataBytes, finalFrame)

        val trailer = if (finalFrame) ETX else ETB
        val out = ArrayList<Byte>(2 + dataBytes.size + 1 + 2 + 2)

        out.add(STX)
        out.add(seqDigit.code.toByte())
        dataBytes.forEach(out::add)
        out.add(trailer)
        // 2 ký tự ASCII của checksum (hex)
        out.add(cs[0].code.toByte())
        out.add(cs[1].code.toByte())
        out.add(CR)
        out.add(LF)

        return out.toByteArray()
    }

    /**
     * Tính checksum (binary sum modulo 256) theo E1381:
     * - Tổng byte: seqDigit (‘0’..’7’) + dataSegment + (ETB|ETX)
     * - Biểu diễn 2 ký tự hex in hoa.
     * Tham chiếu: "Frame Checksum", trang 3-8. 〔Siemens Guide〕
     */
    private fun checksum(seqDigit: Char, dataSegment: ByteArray, finalFrame: Boolean): String {
        val toSum = ByteArray(1 + dataSegment.size + 1)
        toSum[0] = seqDigit.code.toByte()
        System.arraycopy(dataSegment, 0, toSum, 1, dataSegment.size)
        toSum[toSum.lastIndex] = if (finalFrame) ETX else ETB

        val sum = toSum.sumOf { it.toInt() and 0xFF } % 256
        return "%02X".format(sum)
    }

    private fun toSeqDigit(seqNum: Int): Char {
        val mod = seqNum % 8
        return if (mod == 0) '0' else ('0'.code + mod).toChar()
    }

    private fun nextSeq(current: Int): Int = if (current == 7) 8 else (current + 1)

    /**
     * Hiển thị frame ở dạng mnemonics để kiểm tra/log.
     */
    private fun visualizeFrame(frame: ByteArray): String {
        val sb = StringBuilder()
        frame.forEach { b ->
            when (b.toInt() and 0xFF) {
                0x02 -> sb.append("<STX>")
                0x03 -> sb.append("<ETX>")
                0x17 -> sb.append("<ETB>")
                0x0D -> sb.append("<CR>")
                0x0A -> sb.append("<LF>")
                else -> sb.append((b.toInt() and 0xFF).toChar())
            }
        }
        return sb.toString()
    }


    fun visualizeHex(frames: List<ByteArray>): String =
        frames.withIndex().joinToString("\n") { (i, f) ->
            "──── Frame #${i + 1} (${f.size} bytes) ────\n" +
                    visualizeHexFrame(f) +
                    "\n"
        }

    /**
     * Hiển thị một frame với:
     * - Phân tích cấu trúc: STX, seqDigit, dataSegment, trailer(ETX/ETB), checksum (trong frame), CR/LF
     * - Tính lại checksum để so sánh (OK/FAIL)
     * - Mnemonics + chuỗi hex một dòng
     * - Hex dump kiểu "Wireshark" (offset + hex + ASCII)
     */
    private fun visualizeHexFrame(frame: ByteArray): String {
        val sb = StringBuilder()

        if (frame.size < 7 || frame[0] != STX) {
            return sb.append("Frame không hợp lệ (thiếu STX hoặc quá ngắn)\n")
                .append(hexDump(frame))
                .toString()
        }

        val stx = frame[0]
        val seq = frame[1]
        val trailer = frame[frame.size - 5]
        val csHi = frame[frame.size - 4]
        val csLo = frame[frame.size - 3]
        val cr = frame[frame.size - 2]
        val lf = frame[frame.size - 1]
        val data = frame.copyOfRange(2, frame.size - 5)

        val isFinal = (trailer == ETX)
        val frameCs = "%c%c".format(csHi.toInt(), csLo.toInt())
        val calcCs = checksum(seq.toInt().toChar(), data, isFinal)

        sb.appendLine("STX: 0x%02X".format(stx.toInt() and 0xFF))
        sb.appendLine("Seq: '%c' (0x%02X)".format(seq.toInt().toChar(), seq.toInt() and 0xFF))
        sb.appendLine("Trailer: ${if (isFinal) "ETX" else if (trailer == ETB) "ETB" else "0x%02X".format(trailer.toInt() and 0xFF)}")
        sb.appendLine("Checksum (frame): $frameCs")
        sb.appendLine(
            "Checksum (calc ): $calcCs  ${
                if (frameCs.equals(
                        calcCs,
                        ignoreCase = true
                    )
                ) "[OK]" else "[FAIL]"
            }"
        )
        sb.appendLine("CR/LF: ${if (cr == CR) "CR OK" else "CR ??"} / ${if (lf == LF) "LF OK" else "LF ??"}")
        sb.appendLine("Data (${data.size} bytes):")
        sb.appendLine(showDataPreview(data))

        // Dòng mnemonics + hex gọn
        sb.appendLine("Mnemonics + HEX (một dòng):")
        sb.appendLine(oneLineMnemonicHex(frame))

        // Hex dump đầy đủ
        sb.appendLine("Hex dump:")
        sb.append(hexDump(frame))

        return sb.toString()
    }

    /**
     * In một dump kiểu:
     * 00000000  02 31 48 7C 5C 5E 26 0D 03 45 35 0D 0A         |.<STX>'1'H|\\^&.<ETX>E5..|
     * (mặc định 16 byte/line)
     */
    private fun hexDump(bytes: ByteArray, width: Int = 16): String {
        val sb = StringBuilder()
        var offset = 0
        while (offset < bytes.size) {
            val end = minOf(offset + width, bytes.size)
            val line = bytes.copyOfRange(offset, end)

            sb.append(String.format("%08X  ", offset))
            // hex khu vực
            for (i in 0 until width) {
                if (i < line.size) sb.append(String.format("%02X ", line[i].toInt() and 0xFF))
                else sb.append("   ")
                if (i == 7) sb.append(" ")
            }
            sb.append(" |")
            // ascii khu vực
            for (b in line) {
                val v = b.toInt() and 0xFF
                val ch = if (v in 0x20..0x7E) v.toChar() else '.'
                sb.append(ch)
            }
            sb.append("|\n")
            offset = end
        }
        return sb.toString()
    }

    /**
     * Dòng mnemonics + hex, ví dụ:
     * <STX> 31 48 7C 5C 5E 26 0D <ETX> 45 35 0D 0A
     */
    private fun oneLineMnemonicHex(frame: ByteArray): String =
        frame.joinToString(" ") { b ->
            when (b.toInt() and 0xFF) {
                0x02 -> "<STX>"
                0x03 -> "<ETX>"
                0x17 -> "<ETB>"
                0x0D -> "<CR>"
                0x0A -> "<LF>"
                else -> "%02X".format(b.toInt() and 0xFF)
            }
        }

    /**
     * Hiển thị data segment: in ASCII, thay control bằng mnemonics để đọc.
     */
    private fun showDataPreview(data: ByteArray, maxLen: Int = 200): String {
        val preview = buildString {
            for ((idx, b) in data.withIndex()) {
                if (idx >= maxLen) {
                    append("…"); break
                }
                val v = b.toInt() and 0xFF
                append(
                    when (v) {
                        0x0D -> "<CR>"
                        0x0A -> "<LF>" // không nên xuất hiện trong data segment ASTM
                        0x02 -> "<STX>"
                        0x03 -> "<ETX>"
                        0x17 -> "<ETB>"
                        in 0x20..0x7E -> v.toChar().toString()
                        else -> "."
                    }
                )
            }
        }
        return preview.ifEmpty { "(empty)" }
    }


}

class SampleRecordGroup(
    val patient: String? = null,
    val sid: String,
    val orders: MutableList<String>? = mutableListOf(),
    val results: MutableList<String>? = mutableListOf()
) {
    fun getTestResults(): List<CobasE411TestResult> {
        return results?.map {
            val fields = it.split('|')
            val parts = fields.getOrNull(3)?.trim()?.split("^")

            val value = parts?.size?.let { size ->
                if (size > 1)
                    parts[1]
                else
                    parts[0]
            }

            val applicationCode = fields.getOrNull(2)?.split('/')?.getOrNull(0)?.replace("^", "") ?: ""
            CobasE411TestResult(
                applicationCode = applicationCode,
                value = value,
                unit = fields.getOrNull(4)?.trim(),
                flag = fields.getOrNull(6)?.trim()
            )
        } ?: listOf()
    }
}


class QueryRecord(
    val record: String
) {
    val parts = record.split('|')
    val instrumentSIDParts = parts.getOrNull(2)?.split("^")

    val sid: String?
        get() = instrumentSIDParts?.getOrNull(2)
    val sequenceNo: String?
        get() = instrumentSIDParts?.getOrNull(3)
    val carrierNo: String?
        get() = instrumentSIDParts?.getOrNull(4)
    val positionNo: String?
        get() = instrumentSIDParts?.getOrNull(5)
    val sampleType: String?
        get() = instrumentSIDParts?.getOrNull(7)
    val containerType: String?
        get() = instrumentSIDParts?.getOrNull(8)

    val instrumentSID: String
        get() = "$sequenceNo^$carrierNo^$positionNo^^$sampleType^$containerType"

}

fun replaceRangeFromChar(
    text: String,
    anchor: Char,
    length: Int,
    replacement: String
): String {

    val sb = StringBuilder(text)
    var offset = 0

    for (i in text.indices) {
        if (text[i] == anchor) {
            val start = i + offset
            val end = (start + length).coerceAtMost(sb.length)
            sb.replace(start, end, replacement)
            offset += replacement.length - (end - start)
        }
    }
    return sb.toString()
}

class CobasE411TestResultParser {
    fun parse(rawText: String): AstmMessage {
        val newRawText = replaceRangeFromChar(rawText, ETB, 7, "")
        val records = newRawText
            .replace("\u0002", "") // STX
            .replace("\u0003", "") // ETX
            .replace("\u0004", "") // EOT
            .split('\r')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val message = AstmMessage()
        val resultMap = mutableMapOf<String, SampleRecordGroup>()
        var currentPatient: String? = null
        var currentSID: String? = null

        for (record in records) {
            val parts = record.split("|")
            if (parts.isEmpty()) continue

            val header = parts[0]
            val sequence = header.dropLast(1).toIntOrNull() ?: 0
            val type = header.last().toString()

            when (type) {
                "H" -> message.header = record
                "P" -> currentPatient = record
                "O" -> {
                    val sid = parts.getOrNull(2)?.trim() ?: continue
                    currentSID = sid
                    val sampleGroup = resultMap.getOrPut(sid) {
                        SampleRecordGroup(
                            patient = currentPatient,
                            sid
                        )
                    }
                    sampleGroup.orders?.add(record)
                }

                "R" -> currentSID?.let {
                    resultMap[it]?.results?.add(record)
                }

//                "C" -> currentSID?.let {
//                    sampleMap[it]?.comments?.add(AstmRecord(sequence, record))
//                }

                "Q" -> message.queryGroup.add(QueryRecord(record))

                "L" -> message.terminator = record
            }
        }
        message.resultGroup = resultMap.values.toMutableList()
        return message
    }
}

