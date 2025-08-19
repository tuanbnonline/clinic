package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate
import java.util.*

interface StockExpirationWarningProjection {
    fun getPharmaType(): UUID?
    fun getPharmaTypeName(): String?
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getBatchNumber(): String?
    fun getExpireDate(): LocalDate?
    fun getDocRef(): UUID?
    fun getDocRefCode(): String?
    fun getQuantity(): Double?
    fun getRemainDuration(): Double?
}