package vn.vietlife.pharmaservice.business.pharma.dto.request

data class SearchStockDocumentPatientDTO(
    val keyword: String? = null,

    val isActive: Boolean? = null,
)
