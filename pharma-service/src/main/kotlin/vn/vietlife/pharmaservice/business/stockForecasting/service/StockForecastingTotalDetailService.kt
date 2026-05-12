package vn.vietlife.pharmaservice.business.stockForecasting.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SatelliteSummaryRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.SummaryPharmaProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingTotalDetail
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingTotalDetailRepository
import java.util.*

@Service
@Transactional
class StockForecastingTotalDetailService(
    private val stockForecastingTotalDetailRepository: StockForecastingTotalDetailRepository,
) {
    fun saveAllDetail(forecastingTotalId: UUID, request: SatelliteSummaryRequest): List<StockForecastingTotalDetail> {
        //Xoa tat ca detail cua total nay
        stockForecastingTotalDetailRepository.deleteAllByForecastingTotalId(forecastingTotalId)

        // Luu lai tu dau
        return request.summary.map {
            StockForecastingTotalDetail().apply {
                this.forecastingTotalId = forecastingTotalId
                pharmaId = it.pharmaId
                quantity = it.forecastQuantity
                quantityApproved = it.approvedQuantity ?: it.forecastQuantity
                unitId = it.unitId
            }
        }.run {
            stockForecastingTotalDetailRepository.saveAll(this)
        }

    }

    fun getByForecastingTotalId(forecastingTotalId: UUID): List<SummaryPharmaProjection> {
        return stockForecastingTotalDetailRepository.findAllByForecastingTotalId(forecastingTotalId)
    }
}