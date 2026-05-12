package vn.vietlife.customerservice.business.saleline.dto.request

import java.util.UUID

data class SearchSaleLineRequest(
    val type: UUID? = null,
    val level: UUID? = null,
    val employeeFullName: String? = null,
    val isActive: Boolean? = null
)