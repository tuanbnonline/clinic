package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal

interface StockReturnItemProjection {
    fun getId(): Long?
    fun getPharmaId(): Long?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getBatchNumber(): String?
    fun getRegisterNumber(): String?
    fun getImportNumber(): String?
    fun getUnitId(): Long?
    fun getUnitName(): String?
    fun getQuantity(): Long?
    fun getPriceSell(): Double?
    fun getReturnQuantity(): Double?
    fun getReturnPrice(): Double?
    fun getVatRate(): Double?
    fun getVatValue(): BigDecimal?
    fun getTotalPayment(): BigDecimal?
}