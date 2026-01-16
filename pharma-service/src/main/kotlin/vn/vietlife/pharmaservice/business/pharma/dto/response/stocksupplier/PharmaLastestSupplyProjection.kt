package vn.vietlife.pharmaservice.business.pharma.dto.response.stocksupplier

import java.math.BigDecimal
import java.util.*

interface PharmaLastestSupplyProjection {
    val latestSupplier: UUID?
    val latestSupplierName: String?
    val latestPrice: BigDecimal?
    val subjunctiveAmount: BigDecimal?
}