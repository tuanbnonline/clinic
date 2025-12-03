package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceLogPublishResponse
import vn.vietlife.paymentservice.business.payment.entity.InvoiceLog
import vn.vietlife.paymentservice.business.payment.repository.InvoiceLogRepository
import java.util.*

@Service
class InvoiceLogService(
    private val invoiceLogRepository: InvoiceLogRepository
) {

    fun create(invoiceHeaderId: UUID, invoiceLogPublish: InvoiceLogPublishResponse): InvoiceLog {
        val invoiceLog = InvoiceLog().apply {
            invoiceId = invoiceHeaderId
            eInvoiceStatus = invoiceLogPublish.eInvoiceStatus
            eInvoiceCode = invoiceLogPublish.eInvoiceCode
            eInvoiceIssueDate = invoiceLogPublish.eInvoiceIssueDate
            eInvoiceLink = invoiceLogPublish.eInvoiceLink
            eInvoiceFile = invoiceLogPublish.eInvoiceFile
            errorCode = invoiceLogPublish.errorCode
            errorMessage = invoiceLogPublish.errorMessage
        }
        return invoiceLogRepository.save(invoiceLog)
    }
}