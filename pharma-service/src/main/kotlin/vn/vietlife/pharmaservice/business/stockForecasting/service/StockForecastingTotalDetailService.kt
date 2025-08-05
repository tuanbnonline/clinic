package vn.vietlife.pharmaservice.business.stockForecasting.service

import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingTotalDetailRepository

@Service
class StockForecastingTotalDetailService(
    private val stockForecastingTotalDetailRepository: StockForecastingTotalDetailRepository,
) {
}