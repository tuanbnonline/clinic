package vn.vietlife.adminservice.business.category.dto.request

data class SearchPharmaRequestDTO(
    var keyword: String? = null,
    var isInactive: Boolean? = null,
    var pharmaTypeId: Long? = null,
    var pharmaGroupId: Long? = null,
    var name: String? = null,
    var code: String? = null,
    var id: Long? = null
)
