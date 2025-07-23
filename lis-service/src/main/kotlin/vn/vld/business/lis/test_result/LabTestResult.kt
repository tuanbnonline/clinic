package vn.vld.business.lis.test_result

class LabTestResult(
    val labAnalyzerId: Long,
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