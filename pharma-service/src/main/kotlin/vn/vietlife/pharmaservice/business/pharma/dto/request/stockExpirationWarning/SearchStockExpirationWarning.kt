package vn.vietlife.pharmaservice.business.pharma.dto.request.stockExpirationWarning

import java.util.*

data class SearchStockExpirationWarning(
    var storageId: UUID,
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var pharmaType: UUID? = null,
    var warningDate: Int? = 60,
)
