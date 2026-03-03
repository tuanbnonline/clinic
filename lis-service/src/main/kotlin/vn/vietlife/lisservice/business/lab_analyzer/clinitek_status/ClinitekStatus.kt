package vn.vietlife.lisservice.business.lab_analyzer.clinitek_status

import com.sun.jdi.Value
import org.slf4j.LoggerFactory
import vn.vietlife.lisservice.business.lab_analyzer.LabTestParameterResult
import vn.vietlife.lisservice.business.lab_analyzer.LabTestResult
import vn.vietlife.utils.exception.ValidationException
import java.util.*
import java.util.concurrent.ConcurrentHashMap


class ClinitekStatus(val processTestResult: (LabTestResult) -> Unit) {
    private val labTextMap = ConcurrentHashMap<UUID, StringBuilder>()
    private val endSeparate = "\r"
    private val testResultRegex = Regex("(\\d{4},\\d{2}-\\d{2}-\\d{4})(.*?)(\\r\\n|\\r|\\n)")
    private val rawValueRegex = Regex("""([^,]+),([^,]+)(?:,([^,]*))?""")
    private val lock = Any()
    val logger = LoggerFactory.getLogger(this::class.java)
    fun appendText(
        labAnalyzerId: UUID, rawText: String
    ) {
        val instrumentBuilder = labTextMap.computeIfAbsent(labAnalyzerId) { StringBuilder() }
        synchronized(lock) {
            instrumentBuilder.append(rawText)
            if (!rawText.contains(endSeparate)) return

            val matches = testResultRegex.findAll(instrumentBuilder).toList()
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
            labAnalyzerId, instrumentText.patientId!!, instrumentText.testCodeList!!
        )
        processTestResult(labTestResult)
    }

    fun parse(rawText: String): ClinitekStatusText {
        if (!rawText.contains("GLU") && !rawText.contains(endSeparate))
            throw ValidationException("ClinitekStatus.rawText.Invalid", rawText)
        val rawValueText = rawText.substring(rawText.indexOf("GLU")).substringBefore(endSeparate)
        val testCodeList = rawValueRegex.findAll(rawValueText).toList().map { match ->
            val result = match.value.split(",")
            //GLU
            val testAbbreviation = result[0].trim()
            //">=1.030" | Negative | Positive
            var clinicalLevel: String? = result[1].trim()
            val hasNumber = clinicalLevel?.contains(Regex("""[+-]?\d+(\.\d+)?"""))
            if (hasNumber == true) {
                val regex = Regex("""[+-]?\d+(\.\d+)?""")
                val match = regex.find(clinicalLevel!!)?.value
                clinicalLevel = match?.trim()
            }
            LabTestParameterResult(
                code = testAbbreviation, value = clinicalLevel
            )
        }

        val list = rawText.split(",")

        return ClinitekStatusText(list[4], testCodeList)
    }
}
