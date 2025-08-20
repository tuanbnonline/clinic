package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface StorageStockQuantitySummary {
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getActivePharmaIngredient(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getQuantity(): Double?
}