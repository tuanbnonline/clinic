package vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres

import java.math.BigDecimal
import java.util.*

data class PayPresRequest(
    var psdIds: List<UUID>,
    var patientPay: BigDecimal? = null,
)
