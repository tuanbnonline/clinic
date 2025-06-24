package vn.vietlife.adminservice.business.category.dto.request

data class SearchServicePriceDetailRequestDTO(
    var keyword: String? = null,
    var serviceGroupId: Long? = null,
    var cspId: Long,
    var serviceTypeId: Long? = null,
) {
}