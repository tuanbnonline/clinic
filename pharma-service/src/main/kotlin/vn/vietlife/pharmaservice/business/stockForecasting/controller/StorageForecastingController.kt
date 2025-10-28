package vn.vietlife.pharmaservice.business.stockForecasting.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SatelliteSummaryRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastSummaryRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchSatelliteSummaryList
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.StockForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.service.StockForecastCentralService
import vn.vietlife.pharmaservice.business.stockForecasting.service.StockForecastSatelliteService
import vn.vietlife.pharmaservice.business.stockForecasting.service.StockForecastingService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/storage-forecasting")
class StorageForecastingController(
    private val storageForecastingService: StockForecastingService,
    private val storageForecastingSatelliteService: StockForecastSatelliteService,
    private val storageForecastingCentralService: StockForecastCentralService,
) {
    @GetMapping
    fun search(search: SearchForecastingRequest, pageable: Pageable) =
        BaseResponse(storageForecastingService.search(search, pageable))

    @GetMapping("/{id}/detail")
    fun getDetailById(@PathVariable id: UUID) = BaseResponse(storageForecastingService.getByIdDetail(id))

    @PostMapping
    fun createStockForecasting(@Validated @RequestBody request: StockForecastingRequest) =
        BaseResponse(storageForecastingService.createStockForecasting(request))

    @PutMapping("/{id}")
    fun updateStockForecasting(
        @PathVariable id: UUID,
        @Validated @RequestBody request: StockForecastingRequest,
    ) = BaseResponse(storageForecastingService.updateStockForecasting(id, request))

    @DeleteMapping("/{id}")
    fun deleteStockForecasting(@PathVariable id: UUID) = BaseResponse(storageForecastingService.deleteById(id))

    @GetMapping("/quantities")
    fun getQuantityPharma(@RequestParam pharmaId: UUID, @RequestParam storageOrder: UUID) =
        BaseResponse(storageForecastingService.getQuantityPharma(pharmaId, storageOrder))

    @GetMapping("/distribute-pharma")
    fun getDistributedPharma(forecastingId: UUID, storageOutId: UUID) =
        BaseResponse(storageForecastingService.getDistributedPharma(forecastingId, storageOutId))

    //Duyệt phiếu tong hop da luu
    @PutMapping("/summary/approve-satellite/{id}")
    fun approveSatelliteSummary(
        @PathVariable id: UUID,
    ) = BaseResponse(storageForecastingSatelliteService.approveSatelliteSummary(id))

    //Danh sách các phiếu dự trù
    @GetMapping("/summary/satellite-list")
    fun getSatelliteSummaryList(
        search: SearchSatelliteSummaryList,
        pageable: Pageable,
    ) = BaseResponse(storageForecastingSatelliteService.searchSatelliteList(search, pageable))

    //Danh sách các phiếu dự trù
    @GetMapping("/summary/central-list")
    fun getCentralSummaryList(
        search: SearchSatelliteSummaryList,
        pageable: Pageable,
    ) = BaseResponse(storageForecastingCentralService.searchCentralList(search, pageable))

    //Tìm kiếm danh sách các phiếu dự trù
    @GetMapping("/summary/satellite")
    fun getSatelliteListForecast(
        request: SearchForecastSummaryRequest,
    ) = BaseResponse(storageForecastingSatelliteService.getAllForecast(request))

    //Tìm kiếm danh sách các phiếu dự trù
    @GetMapping("/summary/central")
    fun getCentralListForecast(
        request: SearchForecastSummaryRequest,
    ) = BaseResponse(storageForecastingCentralService.getAllForecast(request))

    @GetMapping("/summary/satellite/{id}")
    fun getSatelliteForecastById(
        @PathVariable id: UUID,
    ) = BaseResponse(storageForecastingSatelliteService.getForecastTotalById(id))

    @GetMapping("/summary/central/{id}")
    fun getCentralForecastById(
        @PathVariable id: UUID,
    ) = BaseResponse(storageForecastingCentralService.getForecastTotalById(id))

    //Tổng hợp từ các phiếu dự trù
    @GetMapping("/summary/cal-satellite-summary")
    fun getSatelliteSummary(
        @RequestParam forecastIds: List<UUID>,
    ) = BaseResponse(storageForecastingSatelliteService.calculateSummaryForecast(forecastIds))

    //Tổng hợp từ các phiếu dự trù
    @GetMapping("/summary/cal-central-summary")
    fun getCentralSummary(
        @RequestParam forecastIds: List<UUID>,
    ) = BaseResponse(storageForecastingCentralService.calculateSummaryForecast(forecastIds))

    //Chi tiết từ các phiếu dự trù theo mã dược
    @GetMapping("/summary/satellite-summary-detail")
    fun getSatelliteSummaryDetail(
        @RequestParam pharmaId: UUID,
        @RequestParam forecastIds: List<UUID>,
    ) = BaseResponse(storageForecastingSatelliteService.getDetailForecastByPharmaId(pharmaId, forecastIds))

    //Chi tiết từ các phiếu dự trù theo mã dược
    @GetMapping("/summary/central-summary-detail")
    fun getCentralSummaryDetail(
        @RequestParam pharmaId: UUID,
        @RequestParam forecastIds: List<UUID>,
    ) = BaseResponse(storageForecastingSatelliteService.getDetailForecastByPharmaId(pharmaId, forecastIds))

    @PostMapping("/summary/satellite")
    fun saveSatelliteSummary(
        @RequestBody request: SatelliteSummaryRequest,
    ) = BaseResponse(storageForecastingSatelliteService.saveSatelliteSummary(request))

    @PostMapping("/summary/central")
    fun saveCentralSummary(
        @RequestBody request: SatelliteSummaryRequest,
    ) = BaseResponse(storageForecastingCentralService.saveSatelliteSummary(request))

    @PutMapping("/summary/satellite/{forecastTotalId}")
    fun updateSatelliteSummary(
        @PathVariable forecastTotalId: UUID,
        @RequestBody request: SatelliteSummaryRequest,
    ) = BaseResponse(storageForecastingSatelliteService.updateSatelliteSummary(forecastTotalId, request))

    @PutMapping("/summary/central/{forecastTotalId}")
    fun updateCentralSummary(
        @PathVariable forecastTotalId: UUID,
        @RequestBody request: SatelliteSummaryRequest,
    ) = BaseResponse(storageForecastingCentralService.updateSatelliteSummary(forecastTotalId, request))
}