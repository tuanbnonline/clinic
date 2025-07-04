package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

interface PharmaStorageStockRemainProjection {
    fun getPharmaId(): Long?
    fun getRemainQuantity(): Double?
}