package vn.vietlife.pharmaservice.business.stockForecasting.exception

import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingTotal
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StockForecastingTotalException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<*>? = StockForecastingTotal::class.java,
) : AppException(code, message, data, clazz) {
}

class StockForecastingTotalNotFoundException(code: String, message: String, data: Any? = null) :
    StockForecastingTotalException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}