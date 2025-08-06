package vn.vietlife.outpatientservice.business.examination.dto.request

import java.time.LocalDate

data class NursingCareSearch(
    var pid: String = "",
    var registerCode: String = "",
    var fullName: String = "",
    val doctorId: Long? = null,
    var examDateFrom: LocalDate? = null,
    var examDateTo: LocalDate? = null,
    val departmentId: Long? = null,
    val registerTypeId: Long? = null,
    val nursingLevel: Int? = null
) {
}