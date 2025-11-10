package vn.vietlife.pharmaservice.business.pharma.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.pharmaservice.business.pharma.dto.excelObject.StockIODetailGroupExcelObj
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockiodetail.SearchStockIODetail
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockiodetail.StockIODetailProjection
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTransactionLogRepository

@Service
class StockIODetailService(
    private val pharmaTransactionLogRepository: PharmaTransactionLogRepository,
    private val modelMapper: ModelMapper,
) {
    fun searchStockIODetailGroup(
        search: SearchStockIODetail,
        pageable: Pageable,
    ): Page<StockIODetailProjection> {
        return pharmaTransactionLogRepository.searchStockIODetailGroup(search, pageable)
    }

    fun searchStockIODetail(
        search: SearchStockIODetail,
        pageable: Pageable,
    ): Page<StockIODetailProjection> {
        return pharmaTransactionLogRepository.searchStockIODetail(search, pageable)
    }


    fun exportStockIODetail(search: SearchStockIODetail): ByteArray {
        val result = searchStockIODetailGroup(search, Pageable.unpaged()).content.map {
            val mapped = modelMapper.map(it, StockIODetailGroupExcelObj::class.java)
            mapped.details =
                searchStockIODetail(
                    search.apply {
                        batchNumber = it.getBatchNumber()
                        storageId = search.storageId
                    },
                    Pageable.unpaged()
                ).content
            mapped
        }
        val map = mutableMapOf<String, Any?>(
            "dataGroup" to result
        )
        return ExcelExporter.exportExcel(
            "stockIODetail.xlsx",
            map,
        )
    }
}