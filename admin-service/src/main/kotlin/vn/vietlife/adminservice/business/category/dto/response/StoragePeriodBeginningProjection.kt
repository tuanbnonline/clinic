package vn.vietlife.adminservice.business.category.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

interface StoragePeriodBeginningProjection {
    fun getStorageId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getBatchNumber(): String?
    fun getDocRef(): UUID?
    fun getExpireDate(): LocalDate?
    fun getDocDate(): LocalDate?
    fun getPharmaStockDocumentCode(): String?
    fun getPricePurchase(): BigDecimal?
    fun getPriceCost(): BigDecimal?
    fun getPriceSell(): BigDecimal?
    fun getQuantity(): Double?
}