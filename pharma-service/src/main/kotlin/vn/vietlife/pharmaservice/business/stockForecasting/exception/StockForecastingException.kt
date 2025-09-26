package vn.vietlife.pharmaservice.business.stockForecasting.exception

import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

open class StockForecastingException(
    code: String,
    message: String,
    data: Any? = null,
    clazz: Class<*>? = StockForecasting::class.java
) :
    AppException(code, message, data, clazz)

class StockForecastingNotFoundException(code: String, message: String, data: Any? = null) :
    StockForecastingException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_NOT_FOUND
}

class StockForecastingNotValidException(code: String, message: String, data: Any? = null) :
    StockForecastingException(code, message, data) {
    override fun getResponseCode(): ResponseCode = ResponseCode.PHARMA_PRECONDITION_FAILED
}