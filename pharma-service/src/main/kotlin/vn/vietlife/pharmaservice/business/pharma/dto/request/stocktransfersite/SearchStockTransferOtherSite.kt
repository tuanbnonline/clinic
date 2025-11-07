package vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite

import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.*

data class SearchStockTransferOtherSite(
    var storageInId: UUID? = null,
    var storageOutId: UUID? = null,
    var hasRefDoc: Boolean? = null,
    @JsonIgnore
    var purposeId: UUID? = null,
)
