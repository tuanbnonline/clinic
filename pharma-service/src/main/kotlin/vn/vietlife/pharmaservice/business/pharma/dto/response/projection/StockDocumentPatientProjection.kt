package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal

interface StockDocumentPatientProjection {
    fun getPharmaName(): String?
    fun getPharmaId(): Long?
    fun getStorageOutId(): Long?
    fun getUnitName(): String?
    fun getRequestQuantity(): Double?
    fun getQuantity(): Double?
    fun getBatchNumber(): String?
    fun getPriceSell(): BigDecimal?
    fun getPrice(): BigDecimal?
    fun getVatRate(): Double?
    fun getVatValue(): BigDecimal?
    fun getDiscountValue(): BigDecimal?
    fun getTotalPayment(): BigDecimal?
    fun getGuideUserText(): String?
}