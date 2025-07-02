package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.core.constant.StockDocPurpose

data class SearchStockDocumentRequest(
    val keyword: String? = null,
    val isActive: Boolean? = null,
    val customerId: Long? = null,
    val stockDocPurpose: StockDocPurpose,

)
