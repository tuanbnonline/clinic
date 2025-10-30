package vn.vietlife.lisservice.business.lis.test_result.celldyn3200

import org.slf4j.LoggerFactory
import vn.vietlife.lisservice.business.lis.test_result.LabTestParameterResult
import vn.vietlife.lisservice.business.lis.test_result.LabTestResult
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

const val STX = "\u0002"
const val ETX = "\u0003"

class CellDyn3200(val processTestResult: (LabTestResult) -> Unit) {
    private val labTextMap = ConcurrentHashMap<UUID, StringBuilder>()
    private val regex = Regex("$STX(.*?)$ETX")
    private val lock = Any()
    val logger = LoggerFactory.getLogger(this::class.java)
    fun appendText(
        labAnalyzerId: UUID, rawText: String
    ) {
        val instrumentBuilder = labTextMap.computeIfAbsent(labAnalyzerId) { StringBuilder() }
        synchronized(lock) {
            instrumentBuilder.append(rawText)
            if (!rawText.contains(ETX)) return

            val matches = regex.findAll(instrumentBuilder).toList()
            for (match in matches) {
                try {
                    process(labAnalyzerId, match.value)
                } catch (e: Exception) {
                    logger.error("Error while processing lab analyzer", e)
                }
            }

            if (matches.isNotEmpty()) {
                val last = matches.last()
                instrumentBuilder.delete(0, last.range.last + 1)
            }
        }

    }

    fun process(
        labAnalyzerId: UUID,
        rawText: String,
    ) {
        val instrumentText = parse(rawText)
        val labTestResult = LabTestResult(
            labAnalyzerId, instrumentText.specimenId!!, instrumentText.testCodeList!!
        )
        processTestResult(labTestResult)
    }

    fun parse(rawText: String): CellDyn3200InstrumentText {
        val lastSTXIndex = rawText.lastIndexOf(STX)
        val firstETXIndex = rawText.indexOf(ETX)
        val resultText = rawText.substring(lastSTXIndex + 1, firstETXIndex)
        val list = resultText.split(",")
        val sequenceNumber = list[3]
        val specimenType = list[5]
        val specimenId = list[6].replace("\"", "").replace(" ", "")
        val patientId = list[8].replace("\"", "")
        val specimenSex = list[9].replace("\"", "")
        val specimenDOB = list[10].replace("\"", "")

        val testCodeList = listOf(
            LabTestParameterResult(code = "WBC", list[18]),
            LabTestParameterResult(code = "NEUThashtag", list[19]),
            LabTestParameterResult(code = "LYMhashtag", list[20]),
            LabTestParameterResult(code = "MXDhashtag", list[21]),
            LabTestParameterResult(code = "BCA", list[22]),
            LabTestParameterResult(code = "BCB", list[23]),
            LabTestParameterResult(code = "RBC", list[24]),

            LabTestParameterResult(
                code = "HGB", value = (list[25].toFloat() * 10f).toString()
            ),
            LabTestParameterResult(
                code = "HCT", value = String.format("%.3f", list[26].toFloat() / 100.0f)
            ),
            LabTestParameterResult(code = "MCV", list[27]),
            LabTestParameterResult(code = "MCH", list[28]),
            LabTestParameterResult(
                code = "MCHC", value = (list[29].toFloat() * 10f).toString()
            ),
            LabTestParameterResult(code = "RDW", list[30]),
            LabTestParameterResult(code = "PLT", list[31]),
            LabTestParameterResult(code = "MPV", list[32]),
            LabTestParameterResult(
                code = "PCT", value = (list[33].toFloat() * 10f).toString()
            ),
            LabTestParameterResult(code = "PDW", list[34]),
            LabTestParameterResult(code = "NEUTpercent", list[35]),
            LabTestParameterResult(code = "LYMpercent", list[36]),
            LabTestParameterResult(code = "MXDpercent", list[37]),
            LabTestParameterResult(code = "MXDpercent", list[37]),
            LabTestParameterResult(code = "EOS", list[38]),
            LabTestParameterResult(code = "BASO", list[39])
        )
        testCodeList.forEach { labTestParameter ->
            labTestParameter.value?.let {
                val isFloatNumber = it.toDoubleOrNull() != null
                if (isFloatNumber) {
                    labTestParameter.value = it.trim().toFloat().toString()
                }
            }
        }

        return CellDyn3200InstrumentText(
            sequenceNumber = sequenceNumber.toInt(),
            patientId = patientId,
            specimenType = specimenType,
            specimenId = specimenId,
            specimenSex = specimenSex,
            specimenDOB = specimenDOB,
            testCodeList = testCodeList,
        )
    }
}