package vn.vietlife.reportservice.customerlookup.customercard.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.customercard.dto.request.CustomerCardSearchRequest
import vn.vietlife.reportservice.customerlookup.customercard.dto.response.CustomerCardProjection
import vn.vietlife.reportservice.customerlookup.customercard.repository.CustomerCardRepository
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class CustomerCardService(
    val customerCardRepository: CustomerCardRepository,
    private val requestUtils: RequestUtils,
) {

    fun customerCardSearch(
        searchModel: CustomerCardSearchRequest,
        pageable: Pageable,
    ): Page<CustomerCardProjection> {
        val (registerDateStart, registerDateEnd) =
            DateRangeUtils.toDateTimeRange(
                searchModel.registerDateStart,
                searchModel.registerDateEnd
            )
        return customerCardRepository.customerCardSearch(requestUtils.getSiteId(), registerDateStart, registerDateEnd, searchModel, pageable)
    }

    fun customerCardExport(search: CustomerCardSearchRequest): ByteArray {
        val result = customerCardSearch(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "customerCard.xlsx",
            map,
        )
    }

}
