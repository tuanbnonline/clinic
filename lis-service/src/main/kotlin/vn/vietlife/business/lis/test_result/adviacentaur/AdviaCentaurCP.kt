package vn.vietlife.business.lis.test_result.adviacentaur

import vn.vietlife.business.lis.test_result.LabTestResult
import vn.vietlife.business.lis.test_result.LabTestInquiry
import vn.vietlife.business.lis.test_result.LabTestParameterResult
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Connector cho máy Siemens ADVIA Centaur CP
 * Theo pattern của AU400 với ASTM E1394 protocol
 */
class AdviaCentaurCP(
    val processTestResult: (LabTestResult) -> Unit,
    val processInquiry: (String) -> LabTestInquiry
) {
    private val astmMessageParser = AdviaAstmMessageParser()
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
            if (!rawText.contains("\u0003"))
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
        val astmMessage = astmMessageParser.parse(rawText)
        
        val isInquiry = astmMessage.isInquiry()
        val isTestResult = astmMessage.isTestResult()

        if (isTestResult) {
            val testCodeList = astmMessage.getTestResults().map { result ->
                LabTestParameterResult(
                    code = result.testCode,
                    value = result.value,
                    unit = result.unit,
                    flag = result.flag
                )
            }
            val labTestResult = LabTestResult(
                labAnalyzerId,
                astmMessage.getSampleId()!!,
                testCodeList
            )
            processTestResult(labTestResult)
            return ACK
        }
        
        if (isInquiry) {
            val sampleId = astmMessage.getSampleId()
            if (sampleId == null)
                throw IllegalArgumentException("barcode không hợp lệ (sampleId null)")
            val labTestInquiry = processInquiry(sampleId)
            return createInquiryResponse(astmMessage, labTestInquiry)
        }
        
        return ACK
    }

    private fun createInquiryResponse(astmMessage: AdviaAstmMessage, labTestInquiry: LabTestInquiry): String {
        // Tạo response message theo ASTM format
        return astmMessage.createResponse(labTestInquiry)
    }
}

const val STX = "\u0002"   // Bắt đầu khung
const val ETX = "\u0003"   // Kết thúc khung  
const val ACK = "\u0006"   // Phản hồi chấp nhận
