package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface StorageStockQuantityProjection {
    fun getPharmaId(): UUID?
    fun getRemainQuantity(): Double?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getActivePharmaIngredient(): String?
    fun getPackaging(): String?
    fun getPharmaUnitUseId(): UUID?
    fun getPharmaUnitUseName(): String?
    fun getPharmaRouteId(): UUID?
    fun getPharmaGroup(): UUID?
}