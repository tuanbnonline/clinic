package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal


interface StockDocumentDetailProjection {

    fun getId(): Long?
    fun getPsdId(): Long?
    fun getPharmaId(): Long?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getBatchNumber(): String?
    fun getRegisterNumber(): String?
    fun getImportNumber(): String?
    fun getUnitId(): Long?
    fun getUnitName(): String?
    fun getRequestQuantity(): Int?
    fun getQuantity(): Double?
    fun getPurchasePrice(): BigDecimal?
    fun getCostPrice(): BigDecimal?
    fun getSellPrice(): BigDecimal?
    fun getPriceTypeId(): Long?
    fun getPriceTypeName(): String?
    fun getVatRate(): Double?
    fun getVatValue(): BigDecimal?
    fun getTotalPurchaseValue(): BigDecimal?
    fun getTotalCostValue(): BigDecimal?
    fun getTotalPayment(): BigDecimal?
    fun getStatus(): Int?
    fun getPharmaResourceId(): Long?
    fun getPharmaResourceName(): String?
    fun getDocRef(): Long?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
}