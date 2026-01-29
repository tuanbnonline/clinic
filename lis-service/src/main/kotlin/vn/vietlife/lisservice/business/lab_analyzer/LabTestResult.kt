package vn.vietlife.lisservice.business.lab_analyzer

import java.util.*

class LabTestResult(
    val labAnalyzerId: UUID,
    //20260101-12345-2 -> 12345-2
    val sequenceBarcode: String,
    val testResultList: List<LabTestParameterResult>,
    val sex: String? = null,
    val age: Int? = null,
)

enum class Gender {
    MALE,
    FEMALE,
    INTERSEX,
    OTHER,
    UNKNOWN;

    companion object {
        fun parse(value: String?): Gender {
            return when (value) {
                "M", "MALE", "GE02" -> MALE
                "F", "FEMALE", "GE01" -> FEMALE
                "O", "OTHER", "X" -> OTHER
                "U", "INTERSEX" -> INTERSEX
                else -> UNKNOWN
            }
        }
    }
}