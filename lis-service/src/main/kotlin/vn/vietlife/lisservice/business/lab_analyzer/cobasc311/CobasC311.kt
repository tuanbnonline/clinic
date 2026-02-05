package vn.vietlife.lisservice.business.lab_analyzer.cobasc311


import org.slf4j.LoggerFactory
import vn.vietlife.lisservice.business.lab_analyzer.ACK
import vn.vietlife.lisservice.business.lab_analyzer.ENQ
import vn.vietlife.lisservice.business.lab_analyzer.EOT
import vn.vietlife.lisservice.business.lab_analyzer.LF
import vn.vietlife.lisservice.business.lab_analyzer.LabTestInquiry
import vn.vietlife.lisservice.business.lab_analyzer.LabTestParameterResult
import vn.vietlife.lisservice.business.lab_analyzer.LabTestResult
import java.util.*
import java.util.concurrent.ConcurrentHashMap

/**
 * Connector cho máy CobasC311
 * ASTM E1394 protocol
 */
class CobasC311(
    val processTestResult: (LabTestResult) -> Unit, val processInquiry: (UUID, String) -> LabTestInquiry
) {
    private val astmMessageParser = CobasC311TestResultParser()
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
                            code = it.applicationCode, value = it.value, unit = it.unit, flag = it.flag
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
                    return@mapNotNull TestInquiry().apply {
                        sid = it.sid
                        sequenceNo = it.sequenceNo
                        rackID = it.rackIDNo
                        positionNo = it.positionNo
                        sampleType = it.sampleType
                        containerType = it.containerType
                        applicationCodes = inquiry.labTestCodeList
                    }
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
