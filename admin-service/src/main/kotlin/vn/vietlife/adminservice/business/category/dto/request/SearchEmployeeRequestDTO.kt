package vn.vietlife.adminservice.business.category.dto.request

data class SearchEmployeeRequestDTO(
    var fullName: String? = null,
    var hrGroupCode: String? = null,
    var isActive: Boolean? = null,
    var id: Long? = null,
)