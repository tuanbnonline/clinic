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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockCard.SearchStockCard
import vn.vietlife.pharmaservice.business.pharma.service.StockCardService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/stock-card")
class StockCardController(
    private val stockCardService: StockCardService,
) {
    @GetMapping()
    fun searchStockCard(@Validated search: SearchStockCard, pageable: Pageable): BaseResponse {
        return BaseResponse(stockCardService.searchStockCard(search, pageable))
    }

    @GetMapping("/export")
    fun exportReportStorageStockSummary(
        @Validated search: SearchStockCard,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(stockCardService.exportStockCard(search)))
    }
}