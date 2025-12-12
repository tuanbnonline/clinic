package vn.vietlife.pharmaservice.business.common

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface StorageStockBase {
    var pharmaId: UUID?
    var unitId: UUID?
    var batchNumber: String?
    var storageId: UUID?
    var expireDate: LocalDate?
    var docRef: UUID?
    var docDate: LocalDate?
    var priceSell: BigDecimal?
    var priceCost: BigDecimal?
    var pricePurchase: BigDecimal?
    var quantity: Double?

}