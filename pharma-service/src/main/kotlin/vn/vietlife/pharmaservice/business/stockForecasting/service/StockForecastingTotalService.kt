package vn.vietlife.pharmaservice.business.stockForecasting.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import vn.vietlife.core.constant.pharma.StockForecastingTotalType
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SatelliteSummaryRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchSatelliteSummaryList
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingTotalProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingTotal
import vn.vietlife.pharmaservice.business.stockForecasting.exception.StockForecastingTotalNotFoundException
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingTotalRepository
import vn.vietlife.utils.RequestUtils
import java.time.LocalDate
import java.time.LocalTime
import java.util.*
import kotlin.random.Random
import kotlin.random.nextUInt

@Service
class StockForecastingTotalService(
    private val stockForecastingTotalRepository: StockForecastingTotalRepository,
    private val requestUtils: RequestUtils,
) {
    fun saveForecastingTotal(type: StockForecastingTotalType, request: SatelliteSummaryRequest): StockForecastingTotal {
        return stockForecastingTotalRepository.save(
            StockForecastingTotal().apply {
                id = request.forecastingTotalId
                this.type = type
                code = generateCode()
                stockPeriodId = request.periodId
                storageId = request.storageId
                date = LocalDate.now()
                time = LocalTime.now()
                employeeId = requestUtils.getUserId()
                pharmaType = request.pharmaTypeId
                status = request.status
            }
        )

    }

    private fun generateCode(): String {
        return "STOCK_FORECASTING_TOTAL_" + Random.nextUInt()
    }

    fun search(search: SearchSatelliteSummaryList, pageable: Pageable): Page<StockForecastingTotalProjection> {
        return if (search.isSatelliteSummary) {
            stockForecastingTotalRepository.searchSatellite(search, pageable)
        } else {
            stockForecastingTotalRepository.searchCentral(search, pageable)

        }
    }

    fun getById(id: UUID): StockForecastingTotal {
        return stockForecastingTotalRepository.findFirstByIdAndIsDeleted(id)
            ?: throw StockForecastingTotalNotFoundException("notFound", "Stock forecasting total not found")
    }

    fun approveById(id: UUID): StockForecastingTotal {
        return getById(id).apply {
            status = StockForecastingTotalStatus.APPROVED
            stockForecastingTotalRepository.save(this)
        }
    }
}