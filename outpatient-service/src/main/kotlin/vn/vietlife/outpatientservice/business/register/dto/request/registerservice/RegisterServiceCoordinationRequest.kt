package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

data class RegisterServiceCoordinationRequest(
    var siteId: Long,
    val serviceGroupId: Long?,
    val areaId: Long?,
) {
}