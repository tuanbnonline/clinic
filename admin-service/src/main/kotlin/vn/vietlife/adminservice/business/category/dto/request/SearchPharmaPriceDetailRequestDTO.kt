package vn.vietlife.adminservice.business.category.dto.request

data class SearchPharmaPriceDetailRequestDTO(
    var keyword: String? = null,
    var groupPharmaId: Long? = null,
    var cspId: Long,
)

