package vn.vietlife.business.lis.test_result.au400

import org.slf4j.LoggerFactory
import vn.vietlife.business.lis.test_result.ACK
import vn.vietlife.business.lis.test_result.ETX
import vn.vietlife.business.lis.test_result.LabTestInquiry
import vn.vietlife.business.lis.test_result.LabTestParameterResult
import vn.vietlife.business.lis.test_result.LabTestResult
import vn.vietlife.business.lis.test_result.au400.text.Classification
import vn.vietlife.business.lis.test_result.au400.text.EndTRITransmissionText
import vn.vietlife.business.lis.test_result.au400.text.NormalSampleTestText
import vn.vietlife.business.lis.test_result.au400.text.RerunSampleTestText
import vn.vietlife.business.lis.test_result.au400.text.TRIInquiryParser
import vn.vietlife.business.lis.test_result.au400.text.TestResultParser
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class AU400(
    val processTestResult: (LabTestResult) -> Unit,
    val processInquiry: (UUID, String) -> LabTestInquiry
) {
    private val testResultParser = TestResultParser()
    private val triInquiryParser = TRIInquiryParser()
    private val labTextMap = ConcurrentHashMap<UUID, StringBuilder>()
    private val regex = Regex("\u0002\u0002(.*?)\u0003\u0003")
    private val lock = Any()
    val logger = LoggerFactory.getLogger(this::class.java)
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
            if (!instrumentBuilder.contains(ETX + ETX))
                return null
            val matches = regex.findAll(instrumentBuilder).toList()
            for (match in matches) {
                try {
                    val result = process(labAnalyzerId, match.value)
                    hostBuilder.append(result)
                } catch (ex: Exception) {
                    logger.error(match.value, ex)
                }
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
        val classification = Classification.parse(rawText)
//        Có thể dùng để xác định frame kết thúc: val isEnd = classification in setOf(RE, DE)

        val isInquiry = classification in setOf(Classification.R_, Classification.RH)
        val isTestResult = classification in setOf(
            Classification.D_,
            Classification.DH,
            Classification.DR,
            Classification.DA,
            Classification.d_,
            Classification.dH,
            Classification.DQ
        )

        val parser = when {
            isInquiry -> triInquiryParser
            isTestResult -> testResultParser
            else -> null
        }
        if (parser == null)
            return ACK

        val result = parser.parse(rawText)

        if (isTestResult) {
            val testCodeList = result.testCodeList?.map { p ->
                // Chuyển đổi từng tham số test của AU400 sang LabTestParameterResult chuẩn
                LabTestParameterResult(p.code, p.value, flag = p.flag)
            }
            val labTestResult = LabTestResult(
                labAnalyzerId,
                result.sampleId!!,
                testCodeList!!,
                result.sex,
                result.age
            )
            processTestResult(labTestResult)
            return ACK
        }
        if (result.sampleId == null)
            throw IllegalArgumentException("barcode không hợp lệ (sampleId null)")
        val labTestInquiry = processInquiry(labAnalyzerId, result.sampleId)
        if (classification == Classification.RH) { // Yêu cầu chạy lại (Rerun)
            RerunSampleTestText().apply {
                rackNo = result.rackNo!!
                cupPosition = result.cupPosition!!
                sampleType = result.sampleType!!
                sampleNo = result.sampleNo!!
                sampleId = result.sampleId
//                sex = labTestInquiry.sex
//                age = labTestInquiry.age.toString()
//                month = labTestInquiry.month.toString()
                testCodeList = labTestInquiry.labTestCodeList
            }.toString()
        }
        return NormalSampleTestText().apply {
            rackNo = result.rackNo!!
            cupPosition = result.cupPosition!!
            sampleType = result.sampleType!!
            sampleNo = result.sampleNo!!
            sampleId = result.sampleId
//            sex = labTestInquiry.sex!!
//            age = labTestInquiry.age.toString() ?? ""
//            month = labTestInquiry.month.toString()
            testCodeList = labTestInquiry.labTestCodeList
        }.toString()
        //+ EndTRITransmissionText().toString()
//        Có thể nối thêm EndTRITransmissionText() nếu thiết bị yêu cầu frame kết thúc riêng
    }
}