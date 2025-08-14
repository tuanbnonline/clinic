package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchSupplierRequestDTO(
    val keyword: String? = null,
    val supplierId: UUID? = null,
    var orgName: String? = null,
) {
}