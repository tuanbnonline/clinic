package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.InvoiceLog
import vn.vietlife.paymentservice.business.payment.repository.InvoiceLogRepository
import vn.vietlife.utils.feign.dto.request.payment.InvoiceLogPublishResponse
import java.util.*

@Service
class InvoiceLogService(
    private val invoiceLogRepository: InvoiceLogRepository
) {

    fun create(invoiceHeaderId: UUID, invoiceLogPublish: InvoiceLogPublishResponse): InvoiceLog {
        val invoiceLog = InvoiceLog(invoiceHeaderId, invoiceLogPublish)
        return invoiceLogRepository.save(invoiceLog)
    }

    fun create(invoiceHeaderId: UUID, invoiceLogPublishes: List<InvoiceLogPublishResponse>): List<InvoiceLog> {
        val invoiceLogs = invoiceLogPublishes.map { InvoiceLog(invoiceHeaderId, it) }
        return invoiceLogRepository.saveAll(invoiceLogs)
    }
}