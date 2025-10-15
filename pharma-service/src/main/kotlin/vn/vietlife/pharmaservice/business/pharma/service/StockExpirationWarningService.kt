package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockExpirationWarning.SearchStockExpirationWarning
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockExpirationWarningProjection
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository

@Service
class StockExpirationWarningService(
    private val storageStockQuantityRepository: StorageStockQuantityRepository,
) {
    fun searchStockExpirationWarning(
        search: SearchStockExpirationWarning,
        pageable: Pageable,
    ): Page<StockExpirationWarningProjection> {
        return storageStockQuantityRepository.searchStockExpirationWarning(search, pageable)
    }

    fun exportStockExpirationWarning(search: SearchStockExpirationWarning): ByteArray {
        val result = searchStockExpirationWarning(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "stockExpirationWarning.xlsx",
            map,
        )
    }
}