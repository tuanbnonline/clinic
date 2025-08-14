package vn.vietlife.pharmaservice.business.pharma.dto.response.stockPres

import java.math.BigDecimal

data class StockPresPayResponse(
    var totalPayment: BigDecimal? = BigDecimal.ZERO,
)
