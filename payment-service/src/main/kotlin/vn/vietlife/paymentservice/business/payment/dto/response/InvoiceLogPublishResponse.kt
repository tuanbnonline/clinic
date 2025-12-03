package vn.vietlife.paymentservice.business.payment.dto.response

import jakarta.persistence.Column
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.EInvoiceStatusEnum
import vn.vietlife.core.constant.payment.EInvoiceStatus
import java.time.LocalDateTime
import java.util.*

class InvoiceLogPublishResponse(
    var id: UUID? = null,
    var invoiceId: UUID? = null,
    @Type(EInvoiceStatusEnum::class)
    @Column(columnDefinition = "hms.einvoice_status")
    var eInvoiceStatus: EInvoiceStatus? = null,
    var eInvoiceCode: String? = null,
    var eInvoiceIssueDate: LocalDateTime? = null,
    var eInvoiceLink: String? = null,
    var eInvoiceFile: String? = null,
    var errorCode: String? = null,
    var errorMessage: String? = null,
) {
}