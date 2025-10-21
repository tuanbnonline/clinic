package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockCard.SearchStockCard
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockCard.StockCardProjection
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTransactionLogRepository

@Service
class StockCardService(
    private val pharmaTransactionLogRepository: PharmaTransactionLogRepository,
) {
    fun searchStockCard(search: SearchStockCard, pageable: Pageable): Page<StockCardProjection> {
        return pharmaTransactionLogRepository.searchStockCard(search, pageable)

    }

    fun exportStockCard(search: SearchStockCard): ByteArray {
        val result = searchStockCard(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result,
            "groupData" to result,
        )
        return ExcelExporter.exportExcel(
            "stockCard.xlsx",
            map,
        )
    }
}