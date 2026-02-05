package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

interface QuantitiesPharmaProjection {
    fun getStockBase(): Double?
    fun getStockAmount(): Double?
    fun getStockBooking(): Double?
}