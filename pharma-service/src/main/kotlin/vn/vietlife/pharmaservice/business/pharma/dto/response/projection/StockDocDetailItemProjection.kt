package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

interface StockDocDetailItemProjection {
    fun getId(): Long?
    fun getPharmaId(): Long?
    fun getPharmaName(): String?
    fun getUnitId(): Long?
    fun getUnitName(): String?
}