package vn.vietlife.reportservice.customerlookup.payment.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.payment.dto.request.PaymentSearchRequest
import vn.vietlife.reportservice.customerlookup.payment.dto.response.PaymentProjection
import vn.vietlife.reportservice.customerlookup.payment.repository.PaymentRepository
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils

@Service("customerLookupPaymentService")
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class PaymentService(
    val paymentRepository: PaymentRepository,
    private val requestUtils: RequestUtils,
) {

    fun paymentSearch(
        searchModel: PaymentSearchRequest,
        pageable: Pageable,
    ): Page<PaymentProjection> {
        val (registerDateStart, registerDateEnd) =
            DateRangeUtils.toDateTimeRange(
                searchModel.registerDateStart,
                searchModel.registerDateEnd
            )
        return paymentRepository.paymentSearch(requestUtils.getSiteId(), registerDateStart, registerDateEnd, searchModel, pageable)
    }

    fun paymentExport(search: PaymentSearchRequest): ByteArray {
        val result = paymentSearch(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "payment.xlsx",
            map,
        )
    }

}
