package vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres

import java.math.BigDecimal
import java.util.*

data class ChangeVatDetail(
    var psdDetailId: UUID,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
)
