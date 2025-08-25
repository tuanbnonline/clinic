package vn.vietlife.business.lis.test_result.celldyn3200

import vn.vietlife.business.lis.test_result.LabTestParameterResult

const val STX = "\u0002"
const val ETX = "\u0003"

class CellDyn3200() {
    fun parse(rawText: String): CellDyn3200InstrumentText {
        val lastSTXIndex = rawText.lastIndexOf(STX)
        val firstETXIndex = rawText.indexOf(ETX)
        val resultText = rawText.substring(lastSTXIndex + 1, firstETXIndex)
        val list = resultText.split(",")
        val sequenceNumber = list[3]
        val specimenType = list[5]
        val specimenId = list[6]
        val patientId = list[8]
        val specimenSex = list[9]
        val specimenDOB = list[10]

        val testCodeList = listOf(
            LabTestParameterResult(code = "WBC", list[18]),
            LabTestParameterResult(code = "NEUThashtag", list[19]),
            LabTestParameterResult(code = "LYMhashtag", list[20]),
            LabTestParameterResult(code = "MXDhashtag", list[21]),
            LabTestParameterResult(code = "BCA", list[22]),
            LabTestParameterResult(code = "BCB", list[23]),
            LabTestParameterResult(code = "RBC", list[24]),
            LabTestParameterResult(
                code = "HGB", (list[25].toFloat() * 10f).toString()
            ),
            LabTestParameterResult(
                code = "HCT", String.format("%.3f", list[26].toFloat() / 100.0f)
            ),

            LabTestParameterResult(code = "MCV", list[27]),
            LabTestParameterResult(code = "MCH", list[28]),
            LabTestParameterResult(
                code = "MCHC", (list[29].toFloat() * 10f).toString()
            ),
            LabTestParameterResult(code = "RDW", list[30]),
            LabTestParameterResult(code = "PLT", list[31]),
            LabTestParameterResult(code = "MPV", list[32]),
            LabTestParameterResult(code = "PCT", (list[33].toFloat() * 10f).toString()),
            LabTestParameterResult(code = "PDW", list[34]),
            LabTestParameterResult(code = "NEUTpercent", list[35]),
            LabTestParameterResult(code = "LYMpercent", list[36]),
            LabTestParameterResult(code = "MXDpercent", list[37]),
            LabTestParameterResult(code = "BASO", list[39]),
        )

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