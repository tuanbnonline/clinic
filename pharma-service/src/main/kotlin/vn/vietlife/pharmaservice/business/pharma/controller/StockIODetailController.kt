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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIODetail.SearchStockIODetail
import vn.vietlife.pharmaservice.business.pharma.service.StockIODetailService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-io-detail")
class StockIODetailController(
    private val stockIoDetailService: StockIODetailService,
) {
    @GetMapping
    fun searchStockIODetailGroup(@Validated search: SearchStockIODetail, pageable: Pageable): BaseResponse {
        return BaseResponse(stockIoDetailService.searchStockIODetailGroup(search, pageable))
    }

    @GetMapping("/detail")
    fun searchStockIODetail(@Validated search: SearchStockIODetail, pageable: Pageable): BaseResponse {
        return BaseResponse(stockIoDetailService.searchStockIODetail(search, pageable))
    }

    @GetMapping("/export")
    fun getExportStockIODetail(
        @Validated search: SearchStockIODetail,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(stockIoDetailService.exportStockIODetail(search)))
    }
}