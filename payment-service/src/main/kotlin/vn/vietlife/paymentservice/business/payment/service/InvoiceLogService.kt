package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.repository.InvoiceLogRepository

@Service
class InvoiceLogService(
    private val invoiceLogRepository : InvoiceLogRepository
) {
}