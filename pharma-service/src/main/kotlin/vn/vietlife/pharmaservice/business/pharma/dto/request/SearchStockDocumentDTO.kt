package vn.vietlife.pharmaservice.business.pharma.dto.request

data class SearchStockDocumentDTO(
    val keyword: String? = null,
    val isActive: Boolean? = null,
    val customerId: Long? = null,
)
