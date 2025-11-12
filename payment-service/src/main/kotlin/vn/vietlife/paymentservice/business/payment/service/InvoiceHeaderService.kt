package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeModel
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader
import vn.vietlife.paymentservice.business.payment.repository.InvoiceHeaderRepository
import java.math.BigDecimal

@Service
class InvoiceHeaderService(
    private val invoiceHeaderRepository: InvoiceHeaderRepository,
    private val feeService: FeeService,
) {

    fun createInvoiceHeader(feeModel: FeeModel): InvoiceHeader {

        val invoiceHeader = InvoiceHeader().apply {
            buyerTaxCode = feeModel.buyerTaxCode
            buyerName = feeModel.buyerName
            buyerEmail = feeModel.buyerEmail
            buyerPhone = feeModel.buyerPhone
            buyerAddress = feeModel.buyerAddress
            buyerBank = feeModel.buyerBank
            buyerBankAccount = feeModel.buyerBankAccount
            subTotalAmount = feeModel.totalPayment
            totalVatAmount = BigDecimal(0)
            discountAmount = feeModel.discount
            grandTotal = (subTotalAmount ?: BigDecimal.ZERO)
                .add(totalVatAmount ?: BigDecimal.ZERO)
                .subtract(discountAmount ?: BigDecimal.ZERO)
            amountInWords = feeService.numberToVietnameseCurrency(grandTotal)
            status = InvoiceHeaderStatus.DRAFT
        }
        return invoiceHeaderRepository.save(invoiceHeader)
    }
}