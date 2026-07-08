package vn.vietlife.reportservice.customerlookup.history.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.history.dto.request.CustomerRegisterHistorySearchRequest
import vn.vietlife.reportservice.customerlookup.history.dto.response.CustomerRegisterHistoryProjection
import vn.vietlife.reportservice.customerlookup.history.repository.CustomerRegisterHistoryRepository
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class CustomerRegisterHistoryService(
    val customerRegisterHistoryRepository: CustomerRegisterHistoryRepository,
    private val requestUtils: RequestUtils,
) {

    fun customerRegisterHistorySearch(
        searchModel: CustomerRegisterHistorySearchRequest,
        pageable: Pageable,
    ): Page<CustomerRegisterHistoryProjection> {
        val (registerDateStart, registerDateEnd) =
            DateRangeUtils.toDateTimeRange(
                searchModel.registerDateStart,
                searchModel.registerDateEnd
            )
        return customerRegisterHistoryRepository.customerRegisterHistorySearch(requestUtils.getSiteId(), registerDateStart, registerDateEnd, searchModel, pageable)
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
