package vn.vld.business.lis.test_result

import java.util.*

class LabTestResult(
    val labAnalyzerId: UUID,
    val specimenCode: String,
    val sex: String?,
    val age: Int?,
    val testResultList: List<LabTestParameterResult>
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