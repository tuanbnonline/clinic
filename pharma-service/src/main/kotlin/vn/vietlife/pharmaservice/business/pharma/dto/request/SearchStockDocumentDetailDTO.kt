package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.util.*

data class SearchStockDocumentDetailDTO(
    val keyword: String? = null,
    val stockDocumentId: UUID? = null,
)
