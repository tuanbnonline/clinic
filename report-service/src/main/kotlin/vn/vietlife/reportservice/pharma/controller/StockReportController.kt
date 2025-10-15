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
    fun getStockDisposal(@PathVariable stockDocumentId: UUID): ResponseEntity<ByteArray> {
        return stockReportService.exportStockDisposalPdf().toPdfResponse("PhieuXuatHuy")
    }

    @PostMapping("/stock-consumption/{stockDocumentId}/excel")
    fun getStockConsumptionExcel(@PathVariable stockDocumentId: UUID): ResponseEntity<ByteArray> {
        return stockReportService.exportStockConsumptionExcel(stockDocumentId).toXlsResponse("PhieuXuatSuDung")
    }

    @PostMapping("/stock-clearance/{stockDocumentId}/excel")
    fun getStockClearanceExcel(@PathVariable stockDocumentId: UUID): ResponseEntity<ByteArray> {
        return stockReportService.exportStockClearanceExcel(stockDocumentId).toXlsResponse("PhieuXuatSuDung")
    }

    @PostMapping("/stock-disposal/{stockDocumentId}/excel")
    fun getStockDisposalExcel(@PathVariable stockDocumentId: UUID): ResponseEntity<ByteArray> {
        return stockReportService.exportStockDisposalExcel(stockDocumentId).toXlsResponse("PhieuXuatHuy")
    }

    @PostMapping("/stock-forecast/{stockDocumentId}/excel")
    fun getStockForecastExcel(@PathVariable stockDocumentId: UUID): ResponseEntity<ByteArray> {
        return stockReportService.exportStockForecastExcel(stockDocumentId).toXlsResponse("PhieuDuTru")
    }

    @PostMapping("/stock-transfer/{stockDocumentId}/excel")
    fun getStockTransferExcel(@PathVariable stockDocumentId: UUID): ResponseEntity<ByteArray> {
        return stockReportService.exportStockTransferExcel(stockDocumentId).toXlsResponse("PhieuDieuChuyen")
    }

}