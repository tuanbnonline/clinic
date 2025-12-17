package vn.vietlife.reportservice.customerlookup.history.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.history.dto.request.CustomerRegisterHistorySearchRequest
import vn.vietlife.reportservice.customerlookup.history.dto.response.CustomerRegisterHistoryProjection
import vn.vietlife.reportservice.customerlookup.history.repository.CustomerRegisterHistoryRepository

@Service
class CustomerRegisterHistoryService(
    val customerRegisterHistoryRepository: CustomerRegisterHistoryRepository,
) {

    fun customerRegisterHistorySearch(
        searchModel: CustomerRegisterHistorySearchRequest,
        pageable: Pageable,
    ): Page<CustomerRegisterHistoryProjection> {
        return customerRegisterHistoryRepository.customerRegisterHistorySearch(searchModel, pageable)
    }

    fun exportCustomerRegisterHistory(search: CustomerRegisterHistorySearchRequest): ByteArray {
        val result = customerRegisterHistorySearch(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "customerRegisterHistory.xlsx",
            map,
        )
    }

}
