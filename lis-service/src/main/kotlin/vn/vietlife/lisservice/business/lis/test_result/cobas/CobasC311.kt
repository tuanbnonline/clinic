package vn.vietlife.lisservice.business.lis.test_result.cobas

import vn.vietlife.lisservice.business.lis.test_result.LabTestInquiry
import vn.vietlife.lisservice.business.lis.test_result.LabTestParameterResult
import vn.vietlife.lisservice.business.lis.test_result.LabTestResult
import vn.vietlife.lisservice.business.lis.test_result.cobas.text.CobasC311Classification
import vn.vietlife.lisservice.business.lis.test_result.cobas.text.CobasC311InquiryParser
import vn.vietlife.lisservice.business.lis.test_result.cobas.text.CobasC311TestResultParser
import vn.vietlife.lisservice.business.lis.test_result.cobas.text.CobasC311Text
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class CobasC311(
    val processTestResult: (LabTestResult) -> Unit,
    val processInquiry: (UUID, String) -> LabTestInquiry
) {
    private val testResultParser = CobasC311TestResultParser()
    private val inquiryParser = CobasC311InquiryParser()
    private val labTextMap = ConcurrentHashMap<UUID, StringBuilder>()
    private val regex = Regex("\u0002(.*?)\u0003")
    private val lock = Any()

    fun appendText(
        labAnalyzerId: UUID,
        rawText: String
    ): String? {
        val instrumentBuilder = labTextMap.computeIfAbsent(labAnalyzerId) { StringBuilder() }
        val hostBuilder = StringBuilder()
        synchronized(lock) {
            instrumentBuilder.append(rawText)
            if (!rawText.contains(ETX))
                return null

            val matches = regex.findAll(instrumentBuilder).toList()
            for (match in matches) {
                val result = process(labAnalyzerId, match.value)
                hostBuilder.append(result)
            }

            if (matches.isNotEmpty()) {
                val last = matches.last()
                instrumentBuilder.delete(0, last.range.last + 1)
            }
        }
        return hostBuilder.toString()
    }

    fun process(
        labAnalyzerId: UUID,
        rawText: String,
    ): String {
        val classification = CobasC311Classification.parse(rawText)

        val isInquiry = classification in setOf(
            CobasC311Classification.INQUIRY,
            CobasC311Classification.INQUIRY_WITH_PATIENT
        )
        val isTestResult = classification in setOf(
            CobasC311Classification.RESULT,
            CobasC311Classification.RESULT_WITH_PATIENT,
            CobasC311Classification.RERUN_RESULT
        )

        val parser = when {
            isInquiry -> inquiryParser
            isTestResult -> testResultParser
            else -> null
        }
        if (parser == null)
            return ACK

        val result = parser.parse(rawText)

        if (isTestResult) {
            val testCodeList = result.testCodeList?.map { p ->
                LabTestParameterResult(
                    code = p.code,
                    value = p.value,
                    unit = p.unit,
                    flag = p.flag,
                    status = p.status
                )
            }
            val labTestResult = LabTestResult(
                labAnalyzerId,
                result.sampleId!!,
                testCodeList!!
            )
            processTestResult(labTestResult)
            return ACK
        }

        if (result.sampleId == null)
            throw IllegalArgumentException("barcode không hợp lệ (sampleId null)")
        val labTestInquiry = processInquiry(labAnalyzerId, result.sampleId)

        // Tạo response message cho inquiry
        return createInquiryResponse(result, labTestInquiry)
    }

    private fun createInquiryResponse(result: CobasC311Text, labTestInquiry: LabTestInquiry): String {
        // Tạo response message theo ASTM format cho cobas c311
        return buildString {
            append(STX)
            append("H|1|${result.messageControlId}|P|1|")
            append(ETX)
            append(calculateChecksum(toString()))
            append("\r\n")
        }
    }
}

const val STX = "\u0002"   // Bắt đầu khung
const val ETX = "\u0003"   // Kết thúc khung  
const val ACK = "\u0006"   // Phản hồi chấp nhận

fun calculateChecksum(data: String): String {
    var checksum = 0
    for (char in data) {
        checksum = checksum.xor(char.code)
    }
    return String.format("%02X", checksum and 0xFF)
}
