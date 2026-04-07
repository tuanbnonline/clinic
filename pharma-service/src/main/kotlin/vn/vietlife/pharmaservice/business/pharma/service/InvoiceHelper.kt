package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.utils.feign.common.PaymentClient
import vn.vietlife.utils.feign.dto.request.payment.InvoiceFeignRequest
import vn.vietlife.utils.feign.dto.request.payment.InvoiceLogPublishResponse
import vn.vietlife.utils.feign.dto.request.payment.feepharma.FeePharmaInvoicerHeaderRequest
import vn.vietlife.utils.feign.invoice.InvoiceClient
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@Service
class InvoiceHelper(
    private val invoiceClient: InvoiceClient,
    private val paymentClient: PaymentClient,
) {
    fun createInvoice(request: InvoiceFeignRequest) {
        invoiceClient.createInvoice(request)
    }

    fun publishInvoice(invoiceHeaderId: UUID): FeignResponse<List<InvoiceLogPublishResponse>> {
        return invoiceClient.publishInvoice(invoiceHeaderId)
    }

    fun createInvoiceHeaderInternalThenPublish(request: FeePharmaInvoicerHeaderRequest): FeignResponse<List<InvoiceLogPublishResponse>> {
        return paymentClient.saveInvoiceHeader(request)
    }


}