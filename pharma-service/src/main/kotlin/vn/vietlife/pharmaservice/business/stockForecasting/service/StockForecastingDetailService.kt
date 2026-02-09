package vn.vietlife.pharmaservice.business.stockForecasting.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.StockForecastingDetailRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingDetailProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingDetail
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingDetailRepository
import java.util.*

@Service
@Transactional
class StockForecastingDetailService(
    private val stockForecastingDetailRepository: StockForecastingDetailRepository,
    private val modelMapper: ModelMapper,
) {
    fun saveAllDetails(
        stockForecastingId: UUID,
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

    fun getDetailsByStockForecastingId(stockForecastingId: UUID): MutableList<StockForecastingDetailProjection> {
        return stockForecastingDetailRepository.findAllDetailByStockForecastingId(stockForecastingId)
    }

    fun getAllByStockForecastingId(stockForecastingId: UUID): List<StockForecastingDetail> {
        return stockForecastingDetailRepository.findByStockForecastingId(stockForecastingId)
    }

    fun saveAll(stockForecastingDetails: List<StockForecastingDetail>): List<StockForecastingDetail> {
        return stockForecastingDetailRepository.saveAll(stockForecastingDetails)
    }
}