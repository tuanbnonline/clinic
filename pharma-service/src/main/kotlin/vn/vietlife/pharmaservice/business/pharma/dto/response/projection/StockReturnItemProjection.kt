package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal
import java.util.*

interface StockReturnItemProjection {
    fun getId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getBatchNumber(): String?
    fun getRegisterNumber(): String?
    fun getImportNumber(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getQuantity(): Long?
    fun getPriceSell(): Double?
    fun getReturnQuantity(): Double?
    fun getReturnPrice(): Double?
    fun getVatRate(): Double?
    fun getVatValue(): BigDecimal?
    fun getTotalPayment(): BigDecimal?
}