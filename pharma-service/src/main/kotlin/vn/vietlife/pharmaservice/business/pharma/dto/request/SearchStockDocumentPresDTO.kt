package vn.vietlife.pharmaservice.business.pharma.dto.request

data class SearchStockDocumentPresDTO(
    var keyword: String? = null,
    var presCode: String? = null,
    var registerCode: String? = null,
    var patientName: String? = null,
    var isActive: Boolean? = null,
)
