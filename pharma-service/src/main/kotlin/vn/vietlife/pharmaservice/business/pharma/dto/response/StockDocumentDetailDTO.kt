package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetailStatus
import java.math.BigDecimal
import java.time.LocalDateTime

data class StockDocumentDetailDTO(
    var id: Long? = null,
    var psdId: Long? = null,
    var pharmaId: Long? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: Long? = null,
    var requestQuantity: Int? = null,
    var quantity: Int? = null,
    var purchasePrice: BigDecimal? = null,
    var costPrice: BigDecimal? = null,
    var priceTypeId: Long? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var totalCostValue: BigDecimal? = null,
    var status: StockDocumentDetailStatus? = null,
    var pharmaResourceId: Long? = null,
    var docRef: Long? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
) {
    constructor(c: StockDocumentDetail) : this(
        id = c.id,
        psdId = c.psdId,
        pharmaId = c.pharmaId,
        batchNumber = c.batchNumber,
        registerNumber = c.registerNumber,
        importNumber = c.importNumber,
        unitId = c.unitId,
        requestQuantity = c.requestQuantity,
        quantity = c.quantity,
        purchasePrice = c.purchasePrice,
        costPrice = c.costPrice,
        priceTypeId = c.priceTypeId,
        vatRate = c.vatRate,
        vatValue = c.vatValue,
        totalPurchaseValue = c.totalPurchaseValue,
        totalCostValue = c.totalCostValue,
        status = c.status,
        pharmaResourceId = c.pharmaResourceId,
        docRef = c.docRef,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdateAt = c.lastUpdateAt,
        lastUpdateBy = c.lastUpdateBy,
    )
}
