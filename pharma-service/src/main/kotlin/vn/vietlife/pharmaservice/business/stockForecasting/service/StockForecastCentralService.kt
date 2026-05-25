package vn.vietlife.pharmaservice.business.stockForecasting.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.pharma.StockForecastStatus
import vn.vietlife.core.constant.pharma.StockForecastingTotalType
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SatelliteSummaryRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastSummaryRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchSatelliteSummaryList
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.*
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingTotal
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingDetailRepository
import vn.vietlife.pharmaservice.business.stockForecasting.repository.StockForecastingRepository
import java.util.*

@Service
@Transactional
class StockForecastCentralService(
    private val stockForecastingRepository: StockForecastingRepository,
    private val stockForecastingDetailRepository: StockForecastingDetailRepository,
    private val stockForecastingService: StockForecastingService,
    private val stockForecastingTotalService: StockForecastingTotalService,
    private val stockForecastingTotalDetailService: StockForecastingTotalDetailService,
    private val modelMapper: ModelMapper,
) {


    fun getAllForecast(request: SearchForecastSummaryRequest): List<StockForecastingsProjection> {
        return stockForecastingRepository.findAllForecastByStorageIdPeriodAndPharmaTypeInSummarySatellite(request)
    }

    fun calculateSummaryForecast(stockForecasts: List<UUID>): List<StockForecastingSummary> {
        return stockForecastingRepository.calculateSummarySatellite(stockForecasts)
    }

    fun getDetailForecastByPharmaId(pharmaId: UUID, forecastIds: List<UUID>): List<StockForecastingSummaryDetail> {
        return stockForecastingRepository.getDetailForecastByPharmaId(pharmaId, forecastIds)
    }

    fun saveCentralSummary(request: SatelliteSummaryRequest): StockForecastingTotal {
        val stockForecastTotal =
            stockForecastingTotalService.saveForecastingTotal(StockForecastingTotalType.FROM_SATELLITE, request)
        stockForecastingTotalDetailService.saveAllDetail(stockForecastTotal.id!!, request)

        stockForecastingRepository.saveAll(
            request.forecastChildIds.map {
                stockForecastingService.getById(it).apply {
                    //Kiểm tra điều kiện nếu cần lưu dựa trên trạng thái
                    this.docRef = stockForecastTotal.id
                    status = StockForecastStatus.APPROVED
                }
            }
        )
        request.details.forEach {
            stockForecastingDetailRepository.findByStockForecastingIdAndPharmaId(it.stockForecastId, it.pharmaId)?.run {
                this.quantityApproved = it.approvedQuantity
                stockForecastingDetailRepository.save(this)
            }
        }
        return stockForecastTotal
    }

    fun rejectCentralSummary(request: SatelliteSummaryRequest): Boolean {

        stockForecastingRepository.saveAll(
            request.forecastChildIds.map {
                stockForecastingService.getById(it).apply {
                    status = StockForecastStatus.REJECTED
                }
            }
        )
        request.details.forEach {
            stockForecastingDetailRepository.findByStockForecastingIdAndPharmaId(it.stockForecastId, it.pharmaId)?.run {
                this.quantityApproved = 0.0
                stockForecastingDetailRepository.save(this)
            }
        }
        return true
    }

    fun searchCentralList(
        search: SearchSatelliteSummaryList,
        pageable: Pageable,
    ): Page<StockForecastingTotalProjection> {
        return stockForecastingTotalService.search(search.apply { isSatelliteSummary = false }, pageable)
    }

    fun updateSatelliteSummary(forecastTotalId: UUID, request: SatelliteSummaryRequest): StockForecastingTotal {
        val stockForecastTotal =
            stockForecastingTotalService.saveForecastingTotal(StockForecastingTotalType.FROM_SATELLITE, request.apply {
                this.forecastingTotalId = forecastTotalId
            })
        stockForecastingTotalDetailService.saveAllDetail(stockForecastTotal.id!!, request)

        stockForecastingRepository.saveAll(
            //Bo ref nhung cai khong phai
            stockForecastingService.getAllByDocRefIdAndIdNotIn(forecastTotalId, request.forecastChildIds).map {
                it.docRef = null
                it
            }
                    +
                    //Gan ref nhung cai phai
                    stockForecastingService.getAllByIds(request.forecastChildIds).map {
                        it.docRef = stockForecastTotal.id
                        it
                    }
        )

        return stockForecastTotal
    }

    fun getForecastTotalById(id: UUID): StockForecastingTotalDetailResponse {
        val rs = StockForecastingTotalDetailResponse()
        val forecastingTotal = stockForecastingTotalService.getById(id)
        val forecastingTotalDetail = stockForecastingTotalDetailService.getByForecastingTotalId(id)
        val forecastChildren =
            stockForecastingRepository.findAllByDocRefAndIsDeleted(forecastingTotal.id!!, false)
        rs.apply {
            status = forecastingTotal.status
            forecastingTotalId = forecastingTotal.id
            storageId = forecastingTotal.storageId
            periodId = forecastingTotal.stockPeriodId
            pharmaTypeId = forecastingTotal.pharmaType
            summary = forecastingTotalDetail
            this.forecastChildren = forecastChildren
        }
        return rs
    }

    fun approveSatelliteSummary(id: UUID): StockForecastingTotal {
        return stockForecastingTotalService.approveById(id)

    }

    fun getAllDetailForecast(forecastIds: List<UUID>): List<StockForecastingSummaryDetail> {
        return stockForecastingRepository.getDetailForecastByPharmaId(null, forecastIds)
    }

    fun getDetailForecastSummary(forecastTotalId: UUID): DetailForecastSummaryResponse {
        val stockForecasts = stockForecastingRepository.getAllForecastByDocRefId(forecastTotalId)
        return DetailForecastSummaryResponse(
            stockForecasts = stockForecasts,
            forecastDetails = getAllDetailForecast(stockForecasts.mapNotNull { it.getId() }),
        )
    }
}