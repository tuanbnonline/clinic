package vn.vietlife.pharmaservice.business.pharma.dto.response.reportstoragestock

import java.util.*

interface ReportStorageStockDetailProjection {
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getActivePharmaIngredient(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getBatchNumber(): String?
    fun getTotalQuantity(): Double?
}