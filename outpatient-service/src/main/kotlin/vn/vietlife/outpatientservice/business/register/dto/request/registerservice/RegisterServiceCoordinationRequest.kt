package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import java.util.*

data class RegisterServiceCoordinationRequest(
    val siteId: UUID,
    val serviceGroupId: UUID?,
    val areaId: UUID?,
) {
}