package vn.vietlife.reportservice.pharma.controller

import org.springframework.web.bind.annotation.*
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
    fun getStockSupplier(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockSupplierPdf(stockDocumentId).toPdfResponse("PhieuNhapNhaCungCap")

    @PostMapping("/stock-supplier/{stockDocumentId}/excel")
    fun getStockSupplierExcel(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockSupplierExcel(stockDocumentId).toXlsResponse("PhieuNhapNhaCungCap")

    @PostMapping("/stock-disposal/{stockDocumentId}")
    fun getStockDisposal(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockDisposalPdf().toPdfResponse("PhieuXuatHuy")

    @PostMapping("/stock-consumption/{stockDocumentId}/excel")
    fun getStockConsumptionExcel(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockConsumptionExcel(stockDocumentId).toXlsResponse("PhieuXuatSuDung")

    @PostMapping("/stock-clearance/{stockDocumentId}/excel")
    fun getStockClearanceExcel(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockClearanceExcel(stockDocumentId).toXlsResponse("PhieuXuatSuDung")

    @PostMapping("/stock-disposal/{stockDocumentId}/excel")
    fun getStockDisposalExcel(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockDisposalExcel(stockDocumentId).toXlsResponse("PhieuXuatHuy")

    @PostMapping("/stock-forecast/{stockDocumentId}/excel")
    fun getStockForecastExcel(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockForecastExcel(stockDocumentId).toXlsResponse("PhieuDuTru")

    @PostMapping("/stock-transfer/{stockDocumentId}/excel")
    fun getStockTransferExcel(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockTransferExcel(stockDocumentId).toXlsResponse("PhieuDieuChuyen")

    @PostMapping("/stock-pres-fee/{stockDocumentId}")
    fun getStockPresFee(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockPresFee(stockDocumentId).toPdfResponse("HoaDonThuTienThuoc")

    @PostMapping("/stock-pres/{stockDocumentId}")
    fun getStockPres(@PathVariable stockDocumentId: UUID) =
        stockReportService.exportStockPres(stockDocumentId).toPdfResponse("PhieuXuatThuoc")

    @PostMapping("/stock-pres-merge")
    fun getStockPresMerge(@RequestBody stockDocumentIds: List<UUID>) =
        stockReportService.exportStockPresMerge(stockDocumentIds).toPdfResponse("PhieuXuatThuocGop")
}