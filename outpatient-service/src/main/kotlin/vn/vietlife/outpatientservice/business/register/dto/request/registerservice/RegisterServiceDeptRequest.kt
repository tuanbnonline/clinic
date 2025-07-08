package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

data class RegisterServiceDeptRequest(
    val lstRegisterServiceId: List<Long>,
    val deptNew: Long?,
) {
}