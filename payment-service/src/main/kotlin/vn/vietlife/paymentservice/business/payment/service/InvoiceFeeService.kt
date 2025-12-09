package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.InvoiceFee
import vn.vietlife.paymentservice.business.payment.repository.InvoiceFeeRepository
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class InvoiceFeeService(
    private val invoiceFeeRepository: InvoiceFeeRepository,
    private val requestUtils: RequestUtils
) {

    fun createInvoiceFeeWhenPayment(feeId: UUID?, invoiceHeaderId: UUID?): InvoiceFee {
        val invoiceFee = InvoiceFee().apply {
            this.feeId = feeId
            this.invoiceId = invoiceHeaderId
            siteId = requestUtils.getSiteId()
        }
        return invoiceFeeRepository.save(invoiceFee)
    }

    fun createMultipleInvoiceFee(feeIds: List<UUID?>, invoiceHeaderId: UUID?): List<InvoiceFee> {
        val siteId = requestUtils.getSiteId()
        val invoiceFees = feeIds
            .filterNotNull()
            .map { feeId ->
                InvoiceFee().apply {
                    this.feeId = feeId
                    this.invoiceId = invoiceHeaderId
                    this.siteId = siteId
                }
            }
        return invoiceFeeRepository.saveAll(invoiceFees)
    }

}