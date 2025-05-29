package vn.vietlife.adminservice.business.category.dto.request

data class SearchSupplierRequestDTO(
    val keyword: String? = null,
    val supplierId: Long? = null,
    var orgName: String? = null,
) {
}