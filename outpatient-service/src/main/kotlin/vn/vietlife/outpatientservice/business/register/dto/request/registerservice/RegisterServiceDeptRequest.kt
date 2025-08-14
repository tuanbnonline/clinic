package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import java.util.*

data class RegisterServiceDeptRequest(
    val lstRegisterServiceId: List<UUID>,
    val deptNew: UUID?,
) {
}