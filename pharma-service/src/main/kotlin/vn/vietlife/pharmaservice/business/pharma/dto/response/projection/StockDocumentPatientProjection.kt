package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal
import java.util.*

interface StockDocumentPatientProjection {
    fun getPharmaName(): String?
    fun getPharmaId(): UUID?
    fun getStorageOutId(): UUID?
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