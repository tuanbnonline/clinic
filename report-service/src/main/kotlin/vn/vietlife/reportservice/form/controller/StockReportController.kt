package vn.vietlife.reportservice.form.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.service.StockReportService

@RestController
@RequestMapping("/api/v1/stock-document")
class StockReportController(
    private val stockReportService: StockReportService,
) {
    @GetMapping("/test")
    fun testReport(): ResponseEntity<ByteArray> {
        return stockReportService.exportJasperPdf().toPdfResponse("test")
    }
}