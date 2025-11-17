package vn.vietlife.reportservice.customerlookup.payment.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.payment.dto.request.PaymentSearchRequest
import vn.vietlife.reportservice.customerlookup.payment.dto.response.PaymentProjection
import vn.vietlife.reportservice.customerlookup.payment.repository.PaymentRepository

@Service("customerLookupPaymentService")
class PaymentService(
    val paymentRepository: PaymentRepository,
) {

    fun paymentSearch(
        searchModel: PaymentSearchRequest,
        pageable: Pageable,
    ): Page<PaymentProjection> {
        return paymentRepository.paymentSearch(searchModel, pageable)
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
