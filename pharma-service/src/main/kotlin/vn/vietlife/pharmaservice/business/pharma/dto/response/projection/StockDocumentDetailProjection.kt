package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import vn.vietlife.core.constant.pharma.StockDocumentDetailStatus
import java.math.BigDecimal
import java.util.*


interface StockDocumentDetailProjection {

    fun getId(): UUID?
    fun getPsdId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getBatchNumber(): String?
    fun getRegisterNumber(): String?
    fun getImportNumber(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getRequestQuantity(): Int?
    fun getQuantity(): Double?
    fun getPurchasePrice(): BigDecimal?
    fun getCostPrice(): BigDecimal?
    fun getSellPrice(): BigDecimal?
    fun getPriceTypeId(): UUID?
    fun getPriceTypeName(): String?
    fun getVatRate(): Double?
    fun getVatValue(): BigDecimal?
    fun getTotalPurchaseValue(): BigDecimal?
    fun getTotalCostValue(): BigDecimal?
    fun getTotalPayment(): BigDecimal?
    fun getStatus(): StockDocumentDetailStatus?
    fun getPharmaResourceId(): UUID?
    fun getPharmaResourceName(): String?
    fun getDocRef(): UUID?
    fun getDescription(): String?
    fun getDiscountRate(): Double?
    fun getDiscountValue(): BigDecimal?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
}