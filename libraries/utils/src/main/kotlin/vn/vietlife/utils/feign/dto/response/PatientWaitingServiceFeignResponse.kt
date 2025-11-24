package vn.vietlife.utils.feign.dto.response

import java.util.*

data class PatientWaitingServiceFeignResponse(
    var serviceId: UUID?,
    var deptId: UUID?,
    var deptName: String?,
    var waitingPatient: Int?
) {

}