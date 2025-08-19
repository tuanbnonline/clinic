package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import java.util.*

data class RegisterServiceCoordinationRequest(
    var siteId: UUID,
    val serviceGroupId: UUID?,
    val areaId: UUID?,
) {
}