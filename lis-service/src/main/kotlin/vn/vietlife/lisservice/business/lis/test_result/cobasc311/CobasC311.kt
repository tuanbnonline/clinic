package vn.vietlife.lisservice.business.lis.test_result.cobasc311

import vn.vietlife.lisservice.business.lis.test_result.adviacentaur.AdviaAstmLisResponseMessage
import vn.vietlife.lisservice.business.lis.test_result.adviacentaur.AdviaTestInquiry
import vn.vietlife.lisservice.business.lis.test_result.adviacentaur.AdviaTestResultParser


import org.slf4j.LoggerFactory
import vn.vietlife.lisservice.business.lis.test_result.ACK
import vn.vietlife.lisservice.business.lis.test_result.ENQ
import vn.vietlife.lisservice.business.lis.test_result.EOT
import vn.vietlife.lisservice.business.lis.test_result.LF
import vn.vietlife.lisservice.business.lis.test_result.LabTestInquiry
import vn.vietlife.lisservice.business.lis.test_result.LabTestParameterResult
import vn.vietlife.lisservice.business.lis.test_result.LabTestResult
import java.util.*
import java.util.concurrent.ConcurrentHashMap

/**
 * Connector cho máy CobasC311
 * ASTM E1394 protocol
 */
class CobasC311(
    val processTestResult: (LabTestResult) -> Unit, val processInquiry: (UUID, String) -> LabTestInquiry
) {
    private val astmMessageParser = AdviaTestResultParser()
    private val labTextMap = ConcurrentHashMap<UUID, StringBuilder>()
    private val pattern = Regex("$ENQ([\\s\\S]*?)$EOT")
    private val lock = Any()
    val logger = LoggerFactory.getLogger(this::class.java)
    fun appendText(
        labAnalyzerId: UUID, rawText: String
    ): String? {
        val instrumentBuilder = labTextMap.computeIfAbsent(labAnalyzerId) { StringBuilder() }
        val hostBuilder = StringBuilder()
        synchronized(lock) {
            instrumentBuilder.append(rawText)
            if (!rawText.contains(ENQ) && !rawText.contains(LF) && !rawText.contains(EOT)) return null
            if (!rawText.contains(EOT)) return ACK

            val matches = pattern.findAll(instrumentBuilder).toList()
            for (match in matches) {
                try {
                    val result = process(labAnalyzerId, match.value)
                    hostBuilder.append(result)
                } catch (ex: Exception) {
                    logger.error(match.value, ex)
                }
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
            astmMessage.resultGroup.forEach { it ->
                try {
                    val testCodeList = it.getTestResults().map { it ->
                        LabTestParameterResult(
                            code = it.productCode, value = it.value, unit = it.unit, flag = it.flag
                        )
                    }
                    val labTestResult = LabTestResult(
                        labAnalyzerId, it.sid, testCodeList
                    )
                    processTestResult(labTestResult)
                } catch (ex: Exception) {
                    logger.error(it.sid, ex)
                }

            }
            return ""
        }

        if (isInquiry) {
            val enquiries = astmMessage.queryGroup.mapNotNull { it ->
                try {
                    val inquiry = processInquiry(labAnalyzerId, it.sid)
                    return@mapNotNull TestInquiry(it.sid, inquiry.labTestCodeList)
                } catch (ex: Exception) {
                    logger.error(it.sid, ex)
                }
                return@mapNotNull null
            }


            val msg = CobasC311AstmLisResponseMessage(enquiries)
            val frames = msg.buildFrames(
            )

            // In mnemonics để kiểm tra nhanh
            println(msg.visualizeHex(frames))
            val sb = StringBuilder()
            sb.append(ENQ)
            frames.forEach { frame ->
                sb.append(String(frame))
            }
            sb.append(EOT)

            // In mnemonics để kiểm tra nhanh
            return sb.toString()

        }


        return ""
    }
}
