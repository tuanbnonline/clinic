package vn.vietlife.business.lis.test_result.clinitek_status

import vn.vietlife.business.lis.test_result.LabTestParameterResult


class ClinitekStatus {

    fun parse(rawText: String): ClinitekStatusText {
        val list = rawText.split(",")
        val testCodeList = listOf(
            LabTestParameterResult(code = "GLU", list[13]),
            LabTestParameterResult(code = "BIL", list[16]),
            LabTestParameterResult(code = "KET", list[19]),
            LabTestParameterResult(code = "SG", list[22]),
            LabTestParameterResult(code = "BLO", list[25]),
            LabTestParameterResult(code = "pH", list[28]),
            LabTestParameterResult(code = "PRO", list[31]),
            LabTestParameterResult(code = "URO", list[34]),
            LabTestParameterResult(code = "NIT", list[37]),
            LabTestParameterResult(code = "LEU", list[40]),
        )
        return ClinitekStatusText(list[4], testCodeList)
    }
}
