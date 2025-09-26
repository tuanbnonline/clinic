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
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class StockForecastingTotalService(
    private val stockForecastingTotalRepository: StockForecastingTotalRepository,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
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
        val now = LocalDate.now()
        val siteCode = (requestUtils.getSiteCode()!!)
        val fixCode = "THDT"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val current = jpaUtils.getCurrentSeqByTableName("stock_forecasting_total").toString().padStart(3, '0')
        return "$fixCode.$siteCode.$dateCode.$current".also {
            jpaUtils.increaseSeqByTableName("stock_forecasting_total")
        }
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