package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate

data class WaitingTestSearch(
    var sid: String? = null,
    var registerCode: String? = null,
    var patientCode: String? = null,
    var patientName: String? = null,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var fromDateOrder: LocalDate? = null,
    var toDateOrder: LocalDate? = null,
    var serviceGroupId: Long? = null,
    var deptOrder: Long? = null,
//    var userOrder: LocalDate? = null,
    var requestType: Long? = null,
)