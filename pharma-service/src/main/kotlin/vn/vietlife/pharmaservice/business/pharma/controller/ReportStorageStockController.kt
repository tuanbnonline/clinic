package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX

@RestController
@RequestMapping("$ENDPOINT_PREFIX/report-storage-stock")
class ReportStorageStockController(

) {
//    @GetMapping
//    fun searchStockIOSummary(@Validated search: SearchStockIOSummary, pageable: Pageable): BaseResponse {
//        return BaseResponse(stockIoSummaryService.searchStockIOSummary(search, pageable))
//    }
//
//    @GetMapping("/export")
//    fun getExportStockIOSummary(
//        @Validated search: SearchStockIOSummary,
//    ): ResponseEntity<Resource> {
//        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
//            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
//            .body(ByteArrayResource(stockIoSummaryService.exportStockIOSummary(search)))
//    }
}