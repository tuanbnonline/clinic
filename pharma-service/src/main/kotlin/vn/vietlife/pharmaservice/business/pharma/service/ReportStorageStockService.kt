package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.pharmaservice.business.pharma.dto.request.reportStorageStock.SearchReportStorageStock
import vn.vietlife.pharmaservice.business.pharma.dto.response.reportStorageStock.ReportStorageStockDetailProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.reportStorageStock.ReportStorageStockSummaryProjection
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTransactionLogRepository

@Service
class ReportStorageStockService(
    private val pharmaTransactionLogRepository: PharmaTransactionLogRepository,
) {

    fun searchReportStorageStockSummary(
        search: SearchReportStorageStock,
        pageable: Pageable,
    ): Page<ReportStorageStockSummaryProjection> {
        return pharmaTransactionLogRepository.searchReportStorageStockSummary(search, pageable)

    }

    fun exportReportStorageStockSummary(search: SearchReportStorageStock): ByteArray {
        val result = searchReportStorageStockSummary(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "reportStorageStockSummary.xlsx",
            map,
        )
    }

    fun searchReportStorageStockDetail(
        search: SearchReportStorageStock,
        pageable: Pageable,
    ): Page<ReportStorageStockDetailProjection> {
        return pharmaTransactionLogRepository.searchReportStorageStockDetail(search, pageable)

    }

    fun exportReportStorageStockDetail(search: SearchReportStorageStock): ByteArray {
        val result = searchReportStorageStockDetail(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "reportStorageStockDetail.xlsx",
            map,
        )
    }
}