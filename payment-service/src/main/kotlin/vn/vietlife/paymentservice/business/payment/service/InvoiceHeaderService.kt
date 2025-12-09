package vn.vietlife.paymentservice.business.payment.service

import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import vn.vietlife.paymentservice.business.payment.constant.*
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequest
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequestModel
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceHeaderSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import vn.vietlife.paymentservice.business.payment.repository.InvoiceHeaderRepository
import vn.vietlife.paymentservice.business.payment.repository.InvoiceOrgRepository
import vn.vietlife.paymentservice.config.InvoiceClient
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.number.NumberToVietnameseCurrency
import java.math.BigDecimal
import java.util.*

@Service
class InvoiceHeaderService(
    private val invoiceHeaderRepository: InvoiceHeaderRepository,
    private val adminClient: AdminClient,
    private val feeRepository: FeeRepository,
    private val invoiceFeeService: InvoiceFeeService,
    private val invoiceOrgRepository: InvoiceOrgRepository,
    private val invoiceDetailService: InvoiceDetailService,
    private val invoiceClient: InvoiceClient,
) {

    fun createInvoiceHeaderWhenPayment(feeModel: FeeModel): InvoiceHeader {
        val invoiceTypeAddValue = InvoiceType.ADDED_VALUE
        val categoryCode = CATEGORY_CODE_01
        val groupCategoryCode = GROUP_CATEGORY_CODE_INVOICE_ORG
        val invoiceSeries =
            adminClient.getInvoiceSeriesByTypeAndIssueUnit(invoiceTypeAddValue, categoryCode, groupCategoryCode)
        val invoiceOrg = invoiceSeries.data?.invoiceOrgId?.let { invoiceOrgRepository.findById(it) }?.orElseThrow()
        val invoiceHeader = InvoiceHeader().apply {
            invoiceSerial = "${invoiceSeries.data?.invoiceType}${invoiceSeries.data?.symbol}"
            invoiceType = INVOICE_HEADER_INVOICE_TYPE
            currency = CURRENCY_VND
            exchangeRate = BigDecimal(1)
            paymentMethod = PAYMENT_METHOD
            buyerTaxCode = feeModel.buyerTaxCode
            buyerName = feeModel.buyerName
            buyerEmail = feeModel.buyerEmail
            buyerPhone = feeModel.buyerPhone
            buyerAddress = feeModel.buyerAddress
            buyerBank = feeModel.buyerBank
            buyerBankAccount = feeModel.buyerBankAccount
            buyerCitizenIdNumber = feeModel.buyerCitizenIdNumber
            subTotalAmount = feeModel.totalPayment
            totalVatAmount = BigDecimal(0)
            discountAmount = feeModel.discount ?: BigDecimal.ZERO
            grandTotal = (subTotalAmount ?: BigDecimal.ZERO)
                .add(totalVatAmount ?: BigDecimal.ZERO)
                .subtract(discountAmount ?: BigDecimal.ZERO)
            amountInWords = NumberToVietnameseCurrency.read(grandTotal)
            status = InvoiceHeaderStatus.DRAFT

            //seller được lấy theo thông tin từ org_id từ quyển biên lai
            sellerTaxCode = invoiceOrg?.code
            sellerName = invoiceOrg?.name
            sellerAddress = invoiceOrg?.orgAddress
            sellerPhone = invoiceOrg?.phoneNumber
            sellerBankAccount = invoiceOrg?.bankNumber
            sellerEmail = invoiceOrg?.email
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
        val categoryCode = CATEGORY_CODE_01
        val groupCategoryCode = GROUP_CATEGORY_CODE_INVOICE_ORG
        val invoiceHeaderRequest = model.invoiceHeader
        val invoiceSeries =
            adminClient.getInvoiceSeriesByTypeAndIssueUnit(InvoiceType.ADDED_VALUE, categoryCode, groupCategoryCode)
        val feeIds: MutableCollection<UUID> =
            model.invoiceHeader.lstFeeIds.filterNotNull().toMutableList()

        val lstFee = feeIds.let { feeRepository.findAllByIdIn(it) }
        val invoiceHeader = InvoiceHeader().apply {
            invoiceSerial = "${invoiceSeries.data?.invoiceType}${invoiceSeries.data?.symbol}"
            invoiceType = INVOICE_HEADER_INVOICE_TYPE
            currency = CURRENCY_VND
            exchangeRate = BigDecimal(1)
            paymentMethod = PAYMENT_METHOD
            buyerTaxCode = invoiceHeaderRequest.buyerTaxCode
            buyerName = invoiceHeaderRequest.buyerName
            buyerEmail = invoiceHeaderRequest.buyerEmail
            buyerPhone = invoiceHeaderRequest.buyerPhone
            buyerAddress = invoiceHeaderRequest.buyerAddress
            buyerBank = invoiceHeaderRequest.buyerBank
            buyerBankAccount = invoiceHeaderRequest.buyerBankAccount
            buyerCitizenIdNumber = invoiceHeaderRequest.buyerCitizenIdNumber
            subTotalAmount = lstFee.sumOf { it.feePaymentTotal ?: BigDecimal.ZERO }
            subTotalAmount = model.lstInvoiceDetailModel
                .sumOf { it.intoMoney ?: BigDecimal.ZERO }
            totalVatAmount = BigDecimal(0)
            discountAmount = lstFee.sumOf { it.feeDiscount ?: BigDecimal.ZERO }
            grandTotal = (subTotalAmount ?: BigDecimal.ZERO)
                .add(totalVatAmount ?: BigDecimal.ZERO)
                .subtract(discountAmount ?: BigDecimal.ZERO)
            amountInWords = NumberToVietnameseCurrency.read(grandTotal)
            status = InvoiceHeaderStatus.DRAFT
        }
        invoiceHeaderRepository.save(invoiceHeader)
        val invoiceFees = invoiceFeeService.createMultipleInvoiceFee(model.invoiceHeader.lstFeeIds, invoiceHeader.id)
        model.lstInvoiceDetailModel
            .takeIf { it.isNotEmpty() }
            ?.let { services ->
                val lstInvoiceDetail =
                    invoiceDetailService.createAll(services, invoiceHeader.id)

                val invoiceRequest = InvoiceRequest(invoiceHeader, invoiceFees, lstInvoiceDetail)
                println(invoiceRequest)
//                invoiceClient.createInvoice(invoiceRequest)
            }
        return invoiceHeader
    }
}