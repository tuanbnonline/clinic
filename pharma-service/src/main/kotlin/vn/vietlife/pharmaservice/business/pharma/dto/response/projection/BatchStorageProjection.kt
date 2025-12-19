package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate
import java.util.*

interface BatchStorageProjection {
    var storageStockQuantityId: UUID?
    var batchNumber: String?
    var priceCost: Double?
    var priceSell: Double?
    var pricePurchase: Double?
    var expireDate: LocalDate?
    var quantity: Long?
    var docRef: UUID?
    var docDate: LocalDate?
}