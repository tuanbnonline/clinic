package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

data class RegisterServiceCoordinationRequest(
    val siteId: Long,
    val serviceGroupId: Long?,
    val areaId: Long?,
) {
}