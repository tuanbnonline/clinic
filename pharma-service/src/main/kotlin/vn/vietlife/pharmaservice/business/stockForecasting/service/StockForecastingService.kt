package vn.vietlife.pharmaservice.business.stockForecasting.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.StockForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.QuantitiesPharmaProjection
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingResponse
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingsProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting
import vn.vietlife.pharmaservice.business.stockForecasting.exception.StockForecastingNotFoundException
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingRepository
import kotlin.random.Random

@Service
@Transactional
class StockForecastingService(
    private val stockForecastingRepository: StockForecastingRepository,
    private val modelMapper: ModelMapper,
    private val stockForecastingDetailService: StockForecastingDetailService,
) {
    fun createStockForecasting(request: StockForecastingRequest): StockForecasting {
        val stockForecastingEntity = modelMapper.map(request, StockForecasting::class.java)
            .apply {
                code = generateCodeStockForecasting()
            }
            .run {
                stockForecastingRepository.save(this)
            }
        stockForecastingDetailService.saveAllDetails(stockForecastingEntity.id!!, request.stockForecastingDetails)
        return stockForecastingEntity
    }

    fun updateStockForecasting(id: Long, request: StockForecastingRequest): StockForecasting {
        val stockForecastingEntity = getById(id).apply {
            stockPeriodId = request.stockPeriodId
            storageOrder = request.storageOrder
            employeeOrder = request.employeeOrder
            pharmaType = request.pharmaType
            suggestionDate = request.suggestionDate
            note = request.note
            stockForecastingRepository.save(this)
        }
        stockForecastingDetailService.saveAllDetails(id, request.stockForecastingDetails)
        return stockForecastingEntity
    }


    fun search(search: SearchForecastingRequest, pageable: Pageable): Page<StockForecastingsProjection> {
        return stockForecastingRepository.search(search, pageable)
    }

    fun getById(id: Long): StockForecasting {
        return stockForecastingRepository.findFirstByIdAndIsDeleted(id)
            ?: throw StockForecastingNotFoundException("notFound", "Không tìm thấy phiếu dự trù")
    }

    fun getByIdDetail(id: Long): StockForecastingResponse {
        val rs = StockForecastingResponse()
        val stockForecasting = getById(id)
        modelMapper.map(stockForecasting, rs)
        rs.details = stockForecastingDetailService.getDetailsByStockForecastingId(id)

        return rs
    }

    fun deleteById(id: Long): StockForecasting {
        val stockForecasting = stockForecastingRepository.findFirstByIdAndIsDeleted(id)
            ?: throw StockForecastingNotFoundException("notFound", "Phiếu dự trù đã bị xóa")
        return stockForecasting.apply {
            isDeleted = true
            stockForecastingRepository.save(this)
        }
    }

    fun getQuantityPharma(pharmaId: Long, storageOrder: Long): QuantitiesPharmaProjection {
        return stockForecastingRepository.getQuantityPharma(pharmaId, storageOrder)
    }

    private fun generateCodeStockForecasting(): String {
        return "STOCK" + Random.nextInt()
    }
}