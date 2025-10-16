package vn.vietlife.business.lis.test_result.adviacentaur

import vn.vietlife.business.lis.test_result.*
import java.util.*
import java.util.concurrent.ConcurrentHashMap

/**
 * Connector cho máy Siemens ADVIA Centaur CP
 * Theo pattern của AU400 với ASTM E1394 protocol
 */
class AdviaCentaurCP(
    val processTestResult: (LabTestResult) -> Unit,
    val processInquiry: (UUID, String) -> LabTestInquiry
) {
    private val astmMessageParser = AdviaTestResultParser()
    private val labTextMap = ConcurrentHashMap<UUID, StringBuilder>()
    private val pattern = Regex("$ENQ([\\s\\S]*?)$EOT")
    private val lock = Any()

    fun appendText(
        labAnalyzerId: UUID,
        rawText: String
    ): String? {
        val instrumentBuilder = labTextMap.computeIfAbsent(labAnalyzerId) { StringBuilder() }
        val hostBuilder = StringBuilder()
        synchronized(lock) {
            instrumentBuilder.append(rawText)
            if (!rawText.contains(ENQ) && !rawText.contains(LF) && !rawText.contains(EOT))
                return null
            if (!rawText.contains(EOT))
                return ACK

            val matches = pattern.findAll(instrumentBuilder).toList()
            for (match in matches) {
                val result = process(labAnalyzerId, match.value)
                hostBuilder.append(result)
            }

            if (matches.isNotEmpty()) {
                val first = matches.first()
                val last = matches.last()
                instrumentBuilder.delete(first.range.first, last.range.last + 1)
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
            astmMessage.resultGroup.forEach { it ->
                try {

                }catch (e:Exception){

                }
                val testCodeList = it.getTestResults().map { it ->
                    LabTestParameterResult(
                        code = it.productCode,
                        value = it.value,
                        unit = it.unit,
                        flag = it.flag
                    )
                }
                val labTestResult = LabTestResult(
                    labAnalyzerId,
                    it.sid,
                    testCodeList
                )
                processTestResult(labTestResult)
            }
            return ""
        }

        if (isInquiry) {
//            val sampleId = astmMessage.getSampleId()
//            if (sampleId == null)
//                throw IllegalArgumentException("barcode không hợp lệ (sampleId null)")
//            val labTestInquiry = processInquiry(labAnalyzerId, sampleId)
//            return createInquiryResponse(astmMessage, labTestInquiry)
        }


        return ""
    }
}





