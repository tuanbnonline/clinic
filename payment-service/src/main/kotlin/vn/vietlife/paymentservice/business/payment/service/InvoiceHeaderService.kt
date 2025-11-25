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
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequest
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequestModel
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceHeaderSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import vn.vietlife.paymentservice.business.payment.repository.InvoiceHeaderRepository
import vn.vietlife.paymentservice.config.InvoiceClient
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.number.NumberToVietnameseCurrency
import java.math.BigDecimal

@Service
class InvoiceHeaderService(
    private val invoiceHeaderRepository: InvoiceHeaderRepository,
    private val adminClient: AdminClient,
    private val invoiceDetailService: InvoiceDetailService,
    private val invoiceClient: InvoiceClient,
    private val feeRepository: FeeRepository,
) {

    fun createInvoiceHeaderWhenPayment(feeModel: FeeModel): InvoiceHeader {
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
        if (StringUtils.isBlank(search.createdBy)) {
            search.createdBy = null
        }
        return invoiceHeaderRepository.search(search, pageable)
    }

    fun createOrUpdate(model: InvoiceRequestModel): InvoiceHeader {
//        val invoiceTypeSearch = InvoiceType.ADDED_VALUE
        val categoryCode = CATEGORY_CODE_01
        val groupCategoryCode = GROUP_CATEGORY_CODE_INVOICE_ORG
        val invoiceHeaderRequest = model.invoiceHeader
        val invoiceSeries = adminClient.getInvoiceSeriesByTypeAndIssueUnit(InvoiceType.ADDED_VALUE, categoryCode, groupCategoryCode)
        val fee = model.invoiceHeader.feeId?.let { feeRepository.getById(it) }
        val invoiceHeader = InvoiceHeader().apply {
            invoiceSerial = invoiceSeries.data?.seriesId
            invoiceType = invoiceHeaderRequest.invoiceType
            buyerTaxCode = invoiceHeaderRequest.buyerTaxCode
            buyerName = invoiceHeaderRequest.buyerName
            buyerEmail = invoiceHeaderRequest.buyerEmail
            buyerPhone = invoiceHeaderRequest.buyerPhone
            buyerAddress = invoiceHeaderRequest.buyerAddress
            buyerBank = invoiceHeaderRequest.buyerBank
            buyerBankAccount = invoiceHeaderRequest.buyerBankAccount
            subTotalAmount = fee?.feePaymentTotal ?: BigDecimal.ZERO
            subTotalAmount = model.lstInvoiceDetailModel
                .sumOf { it.intoMoney ?: BigDecimal.ZERO }
            totalVatAmount = BigDecimal(0)
            discountAmount = fee?.feeDiscount ?: BigDecimal.ZERO
            grandTotal = (subTotalAmount ?: BigDecimal.ZERO)
                .add(totalVatAmount ?: BigDecimal.ZERO)
                .subtract(discountAmount ?: BigDecimal.ZERO)
            amountInWords = NumberToVietnameseCurrency.read(grandTotal)
            status = InvoiceHeaderStatus.DRAFT
        }
        invoiceHeaderRepository.save(invoiceHeader)

        model.lstInvoiceDetailModel
            .takeIf { it.isNotEmpty() }
            ?.let { services ->
                val lstInvoiceDetail =
                    invoiceDetailService.createAll(services, invoiceHeader.id)

                val invoiceRequest = InvoiceRequest(invoiceHeader, lstInvoiceDetail)
                println(invoiceRequest)
                invoiceClient.createInvoice(invoiceRequest)
            }
        return invoiceHeader
    }
}