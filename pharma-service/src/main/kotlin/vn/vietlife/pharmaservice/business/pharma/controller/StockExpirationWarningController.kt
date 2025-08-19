package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockExpirationWarning.SearchStockExpirationWarning
import vn.vietlife.pharmaservice.business.pharma.service.StockExpirationWarningService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-expiration-warning")
class StockExpirationWarningController(
    private val stockExpirationWarningService: StockExpirationWarningService,
) {

    @GetMapping
    fun searchStockWarning(search: SearchStockExpirationWarning, pageable: Pageable): BaseResponse {
        return BaseResponse(stockExpirationWarningService.searchStockExpirationWarning(search, pageable))
    }

    @GetMapping("/export")
    fun getExportStockSummary(
        search: SearchStockExpirationWarning,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(stockExpirationWarningService.exportStockExpirationWarning(search)))
    }
}