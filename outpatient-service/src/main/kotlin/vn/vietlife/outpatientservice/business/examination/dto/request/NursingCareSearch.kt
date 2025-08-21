package vn.vietlife.outpatientservice.business.examination.dto.request

import java.time.LocalDate
import java.util.*

data class NursingCareSearch(
    var pid: String = "",
    var registerCode: String = "",
    var fullName: String = "",
    val doctorId: UUID? = null,
    var examDateFrom: LocalDate? = null,
    var examDateTo: LocalDate? = null,
    val departmentId: UUID? = null,
    val registerTypeId: UUID? = null,
    val nursingLevel: Int? = null
) {
}