package vn.vietlife.pharmaservice.business.inventorycheck.dto.response

import vn.vietlife.pharmaservice.business.common.StorageStockBase
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface AdjustDetailProjection : StorageStockBase {
    override var pharmaId: UUID?
    var pharmaName: String?
    var pharmaCode: String?
    override var unitId: UUID?
    override var batchNumber: String?
    override var storageId: UUID?
    override var expireDate: LocalDate?
    override var docRef: UUID?
    override var docDate: LocalDate?
    override var priceSell: BigDecimal?
    override var priceCost: BigDecimal?
    override var pricePurchase: BigDecimal?
    override var quantity: Double?
    var unitName: String?
}