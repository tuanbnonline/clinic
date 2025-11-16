package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface PharmaStorageStockRemainProjection {
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getRemainQuantity(): Double?
    fun getUnitUseId(): UUID?
    fun getRouteId(): UUID?
}