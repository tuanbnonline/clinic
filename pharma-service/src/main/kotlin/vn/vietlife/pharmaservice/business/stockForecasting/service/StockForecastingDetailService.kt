package vn.vietlife.pharmaservice.business.stockForecasting.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.StockForecastingDetailRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingDetailProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingDetail
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingDetailRepository

@Service
@Transactional
class StockForecastingDetailService(
    private val stockForecastingDetailRepository: StockForecastingDetailRepository,
    private val modelMapper: ModelMapper,
) {
    fun saveAllDetails(
        stockForecastingId: Long,
        details: List<StockForecastingDetailRequest>,
    ): List<StockForecastingDetail> {
        return details.map {
            modelMapper.map(it, StockForecastingDetail::class.java).apply {
                this.stockForecastingId = stockForecastingId
            }
        }.run {
            stockForecastingDetailRepository.saveAll(this)
        }.also {
            stockForecastingDetailRepository.deleteByIdNotInAndStockForecastingId(
                (it.mapNotNull { item -> item.id }),
                stockForecastingId
            )
        }
    }

    fun getDetailsByStockForecastingId(stockForecastingId: Long): MutableList<StockForecastingDetailProjection> {
        return stockForecastingDetailRepository.findAllDetailByStockForecastingId(stockForecastingId)
    }
}