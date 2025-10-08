package vn.vietlife.reportservice.pharma.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.payload.toXlsResponse
import vn.vietlife.reportservice.pharma.service.StockReportService
import java.util.*

@RestController
@RequestMapping("/api/v1/print/stock-documents")
class StockReportController(
    private val stockReportService: StockReportService,
) {
    @PostMapping("/stock-supplier/{stockDocumentId}")
    fun getStockSupplier(@PathVariable stockDocumentId: UUID): ResponseEntity<ByteArray> {
        return stockReportService.exportStockSupplierPdf(stockDocumentId).toPdfResponse("PhieuNhapNhaCungCap")
    }

    @PostMapping("/stock-supplier/{stockDocumentId}/excel")
    fun getStockSupplierExcel(@PathVariable stockDocumentId: UUID): ResponseEntity<ByteArray> {
        return stockReportService.exportStockSupplierExcel(stockDocumentId).toXlsResponse("PhieuNhapNhaCungCap")
    }

    @PostMapping("/stock-disposal/{stockDocumentId}")
    fun getStockDisposal(@PathVariable stockDocumentId: String): ResponseEntity<ByteArray> {
        return stockReportService.exportStockDisposalPdf().toPdfResponse("PhieuXuatHuy")
    }
}