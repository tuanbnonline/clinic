package vn.vietlife.pharmaservice.business.stockForecasting.service

import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingTotalRepository

@Service
class StockForecastingTotalService(
    private val stockForecastingTotalRepository: StockForecastingTotalRepository,
) {
}