package vn.vietlife.pharmaservice.business.stockForecasting.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastSummaryRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingSummary
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingSummaryDetail
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingsProjection
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingRepository

@Service
@Transactional
class StockForecastSatelliteService(
    private val stockForecastingRepository: StockForecastingRepository,
) {


    fun getAllForecast(request: SearchForecastSummaryRequest): List<StockForecastingsProjection> {
        return stockForecastingRepository.findAllForecastByStorageIdPeriodAndPharmaTypeInSummarySatellite(request)
    }

    fun calculateSummaryForecast(stockForecasts: List<Long>): List<StockForecastingSummary> {
        return stockForecastingRepository.calculateSummarySatellite(stockForecasts)
    }

    fun getDetailForecastByPharmaId(pharmaId: Long, forecastIds: List<Long>): List<StockForecastingSummaryDetail> {
        return stockForecastingRepository.getDetailForecastByPharmaId(pharmaId, forecastIds)
    }
}