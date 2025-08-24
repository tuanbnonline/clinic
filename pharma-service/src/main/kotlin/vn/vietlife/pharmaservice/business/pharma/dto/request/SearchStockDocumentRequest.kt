package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.core.constant.StockDocPurpose
import java.util.*

data class SearchStockDocumentRequest(
    val keyword: String? = null,
    val isActive: Boolean? = null,
    val customerId: UUID? = null,
    val stockDocPurpose: StockDocPurpose,

    )
