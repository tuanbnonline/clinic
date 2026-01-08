package vn.vietlife.pharmaservice.business.pharma.dto.response.stocksupplier

import java.util.*

interface PharmaLastestSupplyProjection {
    val latestSupplier: UUID?
    val latestSupplierName: String?
    val latestPrice: Double?
    val subjunctiveAmount: Double?
}