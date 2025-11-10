package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockiosummary.SearchStockIOSummary
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockiosummary.StockIOSummaryProjection
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTransactionLogRepository

@Service
class StockIOSummaryService(
    private val pharmaTransactionLogRepository: PharmaTransactionLogRepository,
) {
    fun searchStockIOSummary(
        search: SearchStockIOSummary,
        pageable: Pageable,
    ): Page<StockIOSummaryProjection> {
        return pharmaTransactionLogRepository.searchStockIOSummary(search, pageable)
    }

    fun exportStockIOSummary(search: SearchStockIOSummary): ByteArray {
        val result = searchStockIOSummary(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "stockIOSummary.xlsx",
            map,
        )
    }
}