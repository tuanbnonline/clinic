package vn.vietlife.pharmaservice.business.pharma.dto.response.reportstoragestock

import java.util.*

interface ReportStorageStockSummaryProjection {
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getActivePharmaIngredient(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getTotalQuantity(): Double?
}