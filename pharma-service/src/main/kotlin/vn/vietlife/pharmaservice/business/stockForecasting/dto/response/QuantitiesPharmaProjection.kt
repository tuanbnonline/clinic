package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

interface QuantitiesPharmaProjection {
    fun getStockBase(): Long?
    fun getStockAmount(): Long?
}