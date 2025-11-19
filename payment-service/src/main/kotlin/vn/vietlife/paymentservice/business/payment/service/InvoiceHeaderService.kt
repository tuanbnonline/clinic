package vn.vietlife.paymentservice.business.payment.service

import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import vn.vietlife.paymentservice.business.payment.constant.CATEGORY_CODE_01
import vn.vietlife.paymentservice.business.payment.constant.GROUP_CATEGORY_CODE_INVOICE_ORG
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceHeaderSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader
import vn.vietlife.paymentservice.business.payment.repository.InvoiceHeaderRepository
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.number.NumberToVietnameseCurrency
import java.math.BigDecimal

@Service
class InvoiceHeaderService(
    private val invoiceHeaderRepository: InvoiceHeaderRepository,
    private val adminClient: AdminClient,
) {

    fun createInvoiceHeader(feeModel: FeeModel): InvoiceHeader {
        var invoiceType = InvoiceType.ADDED_VALUE
        val categoryCode = CATEGORY_CODE_01
        val groupCategoryCode = GROUP_CATEGORY_CODE_INVOICE_ORG
        val invoiceSeries = adminClient.getInvoiceSeriesByTypeAndIssueUnit(invoiceType, categoryCode, groupCategoryCode)
        val invoiceHeader = InvoiceHeader().apply {
            invoiceSerial = invoiceSeries.data?.seriesId
            invoiceType = invoiceSeries.data?.invoiceType!!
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
            amountInWords = NumberToVietnameseCurrency.read(grandTotal)
            status = InvoiceHeaderStatus.DRAFT
        }
        return invoiceHeaderRepository.save(invoiceHeader)
    }

    fun search(search: InvoiceHeaderSearchModel, pageable: Pageable): Page<InvoiceHeaderSearchDataModel> {
        if (StringUtils.isBlank(search.invoiceNumber)) {
            search.invoiceNumber = null
        }
        if (StringUtils.isBlank(search.symbol)) {
            search.symbol = null
        }
        if (StringUtils.isBlank(search.status)) {
            search.status = null
        }
        return invoiceHeaderRepository.search(search, pageable)
    }
}