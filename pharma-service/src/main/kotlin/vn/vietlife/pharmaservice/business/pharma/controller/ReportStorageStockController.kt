package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.reportStorageStock.SearchReportStorageStock
import vn.vietlife.pharmaservice.business.pharma.service.ReportStorageStockService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/report-storage-stock")
class ReportStorageStockController(
    private val reportStorageStockService: ReportStorageStockService,
) {
    @GetMapping("/summary")
    fun searchReportStorageStockSummary(@Validated search: SearchReportStorageStock, pageable: Pageable): BaseResponse {
        return BaseResponse(reportStorageStockService.searchReportStorageStockSummary(search, pageable))
    }

    @GetMapping("/export/summary")
    fun exportReportStorageStockSummary(
        @Validated search: SearchReportStorageStock,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(reportStorageStockService.exportReportStorageStockSummary(search)))
    }

    @GetMapping("/detail")
    fun searchReportStorageStockDetail(@Validated search: SearchReportStorageStock, pageable: Pageable): BaseResponse {
        return BaseResponse(reportStorageStockService.searchReportStorageStockDetail(search, pageable))
    }

    @GetMapping("/export/detail")
    fun exportReportStorageStockDetail(
        @Validated search: SearchReportStorageStock,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(reportStorageStockService.exportReportStorageStockDetail(search)))
    }
}