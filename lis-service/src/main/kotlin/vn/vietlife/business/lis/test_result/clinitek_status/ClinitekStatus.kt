package vn.vietlife.business.lis.test_result.clinitek_status

import vn.vietlife.business.lis.test_result.LabTestParameterResult
import vn.vietlife.business.lis.test_result.LabTestResult
import vn.vietlife.business.lis.test_result.celldyn3200.ETX
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap


class ClinitekStatus(val processTestResult: (LabTestResult) -> Unit) {
    private val labTextMap = ConcurrentHashMap<UUID, StringBuilder>()
    private val endSeparate = ",,,,,"
    private val regex =
        Regex("((\\d{4},\\d{2}-\\d{2}-\\d{4})(.*?),(?=\\d{4},\\d{2}-\\d{2}-\\d{4}))|((\\d{4}),(\\d{2}-\\d{2}-\\d{4}),(.*?),{5,13}$)")
    private val lock = Any()

    fun appendText(
        labAnalyzerId: UUID,
        rawText: String
    ) {
        val instrumentBuilder = labTextMap.computeIfAbsent(labAnalyzerId) { StringBuilder() }
        synchronized(lock) {
            instrumentBuilder.append(rawText)
            if (!rawText.contains(endSeparate))
                return

            val matches = regex.findAll(instrumentBuilder).toList()
            for (match in matches) {
                if (match.value.split(",").size < 30)
                    continue
                    process(labAnalyzerId, match.value)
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
            labAnalyzerId,
            instrumentText.patientId!!,
            instrumentText.testCodeList!!
        )
        processTestResult(labTestResult)
    }

    fun parse(rawText: String): ClinitekStatusText {
        val list = rawText.split(",")
        val testCodeList = listOf(
            LabTestParameterResult(code = "GLU", list[13].trim()),
            LabTestParameterResult(code = "BIL", list[16].trim()),
            LabTestParameterResult(code = "KET", list[19].trim()),
            LabTestParameterResult(code = "SG", list[22].trim()),
            LabTestParameterResult(code = "BLO", list[25].trim()),
            LabTestParameterResult(code = "pH", list[28].trim()),
            LabTestParameterResult(code = "PRO", list[31].trim()),
            LabTestParameterResult(code = "URO", list[34].split(" ")[0].trim()),
            LabTestParameterResult(code = "NIT", list[37].trim()),
            LabTestParameterResult(code = "LEU", list[40].trim()),
        )
        testCodeList.forEach { labTestParameter ->
            labTestParameter.value?.trim()
        }
        return ClinitekStatusText(list[4], testCodeList)
    }
}
