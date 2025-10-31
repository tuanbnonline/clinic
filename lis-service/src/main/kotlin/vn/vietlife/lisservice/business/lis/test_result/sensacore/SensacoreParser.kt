package vn.vietlife.lisservice.business.lis.test_result.sensacore

// (Loại bỏ import không dùng)
import vn.vietlife.lisservice.business.lis.test_result.LabTestParameterResult
import vn.vietlife.lisservice.business.lis.test_result.LabTestResult
import java.util.*
import java.util.concurrent.ConcurrentHashMap

/**
 * Parser nháp cho giao tiếp Sensacore Hyperterminal (Serial USB / RS-232).
 * Giả định (cần log thực tế để tinh chỉnh):
 *  - Mỗi block kết quả mẫu bắt đầu bằng dòng chứa "SAMPLE" hoặc "ID" và kết thúc trước dòng trống hoặc dòng gạch ngang.
 *  - Dòng thông số dạng: TÊN[:|=]GIÁ_TRỊ[ ĐƠN_VỊ][ CỜ]
 *  - Hoặc dạng CSV: THAMSO,GIATRI,DONVI,CO
 *  - Có thể có dòng thời gian (DATE:, TIME:) – bỏ qua khi trích kết quả.
 *  - Khóa nhận diện sample ID: SAMPLE ID, SAMPLE, ID, BARCODE.
 *
 *  PHẢI điều chỉnh lại tên khóa và regex sau khi có dữ liệu thực tế.
 */
class SensacoreParser(
    private val processTestResult: (LabTestResult) -> Unit
) {
    private val bufferMap = ConcurrentHashMap<UUID, StringBuilder>()
    private val lock = Any()

    // Regex tách khoảng trắng đúng chuẩn (\s), cần escape trong chuỗi Kotlin
    private val kvRegex = Regex("^([A-Za-z0-9_ /%+#-]{2,})\\s*[:=]\\s*([A-Za-z0-9.+-]+)(?:\\s*([A-Za-z%/]+))?(?:\\s*([A-Z*!?]+))?$")
    private val csvRegex = Regex("^([A-Za-z0-9_]+),(.*?)(?:,([A-Za-z%/]+))?(?:,([A-Z*!?]+))?$")
    // Dùng để tách block theo >= 2 dòng trống (hỗ trợ cả CRLF và LF)
    private val blockSplitRegex = Regex("(?:\\r?\\n){2,}")
    private val sampleIdKeys = setOf("SAMPLE ID", "SAMPLE", "ID", "BARCODE")

    fun appendText(labAnalyzerId: UUID, raw: String) {
        val buf = bufferMap.computeIfAbsent(labAnalyzerId){ StringBuilder() }
        synchronized(lock) {
            buf.append(raw)
            // Heuristic: chỉ xử lý khi đã thấy dòng trống hoặc chuỗi '---' phân tách block
            if (!buf.contains("\n\n") && !buf.contains("---")) return
            processBuffer(labAnalyzerId, buf)
        }
    }

    private fun processBuffer(labAnalyzerId: UUID, buf: StringBuilder) {
        val text = buf.toString()
        val blocks = text.split(blockSplitRegex)
        var parsedAny = false
        blocks.forEach { block ->
            if (block.isBlank()) return@forEach
            if (parseBlock(labAnalyzerId, block.trim())) parsedAny = true
        }
        // Đơn giản: nếu đã parse được ít nhất 1 block thì xoá toàn bộ buffer (tránh tính toán offset phức tạp)
        if (parsedAny) buf.clear()
    }

    private fun parseBlock(labAnalyzerId: UUID, block: String): Boolean {
        val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return true
        var sampleId: String? = null
        val params = mutableListOf<LabTestParameterResult>()
        lines.forEach { line ->
            // Phát hiện sample ID
            val upper = line.uppercase()
            sampleIdKeys.forEach { key ->
                if (upper.startsWith(key)) {
                    // Lấy phần sau dấu ':' nếu có, sau đó tiếp tục lấy phần sau dấu '='.
                    // Sử dụng " " (String) thay vì ' ' (Char) cho missingDelimiterValue để tránh lỗi overload.
                    val afterColon = line.substringAfter(':', missingDelimiterValue = line)
                    val extracted = afterColon.substringAfter('=', " ").trim()
                    if (extracted.isNotEmpty()) sampleId = extracted
                }
            }
            // Dạng key-value
            val kv = kvRegex.find(line)
            if (kv != null) {
                val (name, value, unit, flag) = kv.destructured
                if (!sampleIdKeys.contains(name.uppercase())) {
                    params += LabTestParameterResult(code = normalizeCode(name), value = value.ifBlank { null }, unit = unit.ifBlank { null }, flag = flag.ifBlank { null })
                }
                return@forEach
            }
            // Dạng CSV
            val csv = csvRegex.find(line)
            if (csv != null) {
                val (name, value, unit, flag) = csv.destructured
                params += LabTestParameterResult(code = normalizeCode(name), value = value.trim().ifBlank { null }, unit = unit.ifBlank { null }, flag = flag.ifBlank { null })
            }
        }
        if (sampleId != null && params.isNotEmpty()) {
            processTestResult(
                LabTestResult(labAnalyzerId, sampleId!!, params)
            )
            return true
        }
        return false
    }

    private fun normalizeCode(raw: String): String = raw.uppercase().replace(" ", "_")
}
