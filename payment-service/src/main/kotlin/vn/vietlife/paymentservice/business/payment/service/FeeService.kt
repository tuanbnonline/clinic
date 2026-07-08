package vn.vietlife.paymentservice.business.payment.service

import jakarta.servlet.http.HttpServletResponse
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import net.sf.jasperreports.export.SimpleExporterInput
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput
import net.sf.jasperreports.pdf.JRPdfExporter
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.*
import vn.vietlife.paymentservice.business.payment.constant.MEMBERSHIP_CARD
import vn.vietlife.paymentservice.business.payment.constant.VOUCHER
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.SearchMedicalHistoryFeeRequest
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeMethodModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequest
import vn.vietlife.paymentservice.business.payment.dto.response.*
import vn.vietlife.paymentservice.business.payment.entity.*
import vn.vietlife.paymentservice.business.payment.repository.*
import vn.vietlife.paymentservice.config.FeeInvoiceClient
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.CustomerClient
import vn.vietlife.api.internal.OutpatientInternalApi
import vn.vietlife.utils.feign.dto.request.ComboServiceCustomerUpdateUsageCountFeign
import vn.vietlife.utils.feign.dto.request.payment.InvoiceLogPublishResponse
import vn.vietlife.utils.feign.dto.response.customer.VoucherSerialEntityFeignResponse
import vn.vietlife.utils.feign.dto.response.customer.VoucherSerialFeignResponse
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import vn.vietlife.utils.jpa.JpaUtils
import vn.vietlife.utils.payload.FeignResponse
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.sql.ResultSet
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class FeeService(
    private val feeRepository: FeeRepository,
    private val feeDetailRepository: FeeDetailRepository,
    private val outpatientClient: OutpatientInternalApi, // P2: port noi bo - cung transaction
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val customerClient: CustomerClient,
    private val requestUtils: RequestUtils,
    private val feeDiscountRepository: FeeDiscountRepository,
    private val feeMethodRepository: FeeMethodRepository,
    private val voucherHistoryService: VoucherHistoryService,
    private val membershipHistoryService: MembershipHistoryService,
    private val jpaUtils: JpaUtils,
    private val serviceInsuranceService: ServiceInsuranceService,
    private val invoiceHeaderService: InvoiceHeaderService,
    private val invoiceDetailService: InvoiceDetailService,
    private val feeInvoiceClient: FeeInvoiceClient,
    private val adminClient: AdminClient,
    private val invoiceFeeService: InvoiceFeeService,
    private val invoiceLogService: InvoiceLogService,
    private val promotionUsageLogService: PromotionUsageLogService,
    private val jdbcStreamingService: JdbcStreamingService,
    private val paymentTransactionService: PaymentTransactionService,
    private val invoiceHeaderRepository: InvoiceHeaderRepository,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun getLstRSByRegisterId(
        registerId: UUID,
        statusPayment: Boolean,
        pageable: Pageable
    ): Page<RegisterServiceResponse> {
        return feeRepository.getLstRSForPayment(registerId, statusPayment, pageable)
    }

//    @Transactional
//    fun saveFee(request: FeeRequest?): Fee? {
//        try {
//            val siteCode = "PT." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
//            val tableName = "fee"
//            val code = hmsFeeGenerateSeqService.generateCodeByTableNameAndDate(siteCode, tableName)
//            var hmsFee: Fee? = null
//            if (request != null) {
//                val register = request.feeModel?.registerId?.let { feeRepository.findRegisterById(it) }
//                val discount =
//                    request.feeModel?.discountId?.let { feeDiscountRepository.getDiscountRefByDiscountId(it) }
//                hmsFee = Fee().apply {
//                    id = null
//                    siteId = requestUtils.getSiteId()
//                    feeType = FeeType.T
//                    feeNumber = code
//                    pid = request.feeModel?.patientId
//                    registerId = request.feeModel?.registerId
//                    registerNum = register?.code
//                    registerType = register?.registerType
//                    feeDate = LocalDate.now()
//                    feeTime = LocalDateTime.now()
//                    feeDept = request.feeModel?.feePaymentDept
////                    feeEmp = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
//                    feeEmp = requestUtils.getEmployeeId()
////                    feePaymentDate = LocalDate.now()
////                    feePaymentTime = LocalDateTime.now()
//                    feePaymentDept = request.feeModel?.feePaymentDept
////                    feePaymentEmp = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
//                    feePaymentEmp = requestUtils.getEmployeeId()
//                    feePaymentTotal = request.feeModel?.totalPayment
//                    feePaymentVAT = null
//                    feePayment = request.feeModel?.moneyPay //đợi có logic VAT, bảo hiểm, bảo lãnh thì tính thêm
////                    feePaymentMethodId = request.feeModel?.paymentMethodId
//                    feePaymentMethodId = request.feeModel?.paymentMethodIds
//                        ?.takeIf { it.size == 1 }
//                        ?.first()
//                    feePaymentCurrency = null // đợi xem tiền là loại gì
//                    feePaymentExcRate = null
//                    feeStatus = 0
//                    isCancel = false
//                    isRefund = false
//                    feeIdx = 1
//                    isVAT = false
//                    vatSeries = null // đợi logic xuất hóa đơn để lưu chỗ này
//                    vatNumber = null
//                    vatTax = null
//                    vatName = null
//                    vatAddress = null
//                    vatDate = null
//                    vatTime = null
//                    vatEmp = null
//                    registerTypeId = register?.registerType
//                    feeRefDocument = null
//                    serviceComboCustomerId = request.feeModel?.serviceComboCustomerId
//                    customerCardId = discount?.takeIf { it.discountReasonCode == MEMBERSHIP_CARD }?.discountRef
//                    voucherId = discount?.takeIf { it.discountReasonCode == VOUCHER }?.discountRef
//                    feeDiscountId = request.feeModel?.discountId
//                    feeDiscount = (request.feeModel?.discount ?: BigDecimal.ZERO)
//                    isInsurance = request.feeModel?.isInsurance ?: false
//                    feeInsPayment = request.feeModel?.feeInsPayment ?: BigDecimal.ZERO
//                    feeVnInsPay = null
//                    feeCash = if (
//                        request.feeModel?.patientPaymentAmount != null &&
//                        request.feeModel.patientLeftover != null
//                    ) {
//                        request.feeModel.patientPaymentAmount - request.feeModel.patientLeftover
//                    } else {
//                        request.feeModel?.patientPay
//                    }
//                    outstandingAmount = request.feeModel?.remaining
//                    shiftId = null
//                    isMembercard = discount?.let { it.discountReasonCode == MEMBERSHIP_CARD } ?: false
//                    isVoucher = discount?.let { it.discountReasonCode == VOUCHER } ?: false
//                    description = null
//                    patientPay = request.feeModel?.patientPaymentAmount
//                    patientLeftover = request.feeModel?.patientLeftover
//                    paymentContent = "Thu phí chi phí khám chữa bệnh"
//                }
//
//                feeRepository.save(hmsFee)
//
//                val lstRegisterService = mutableListOf<RegisterServiceFeignResponse>()
//                //save list feeDetail
//                if (!request.lstServiceModel.isNullOrEmpty()) {
//
//                    val lstFeeDetail = request.lstServiceModel.map { dto ->
//                        val registerServiceResponse = outpatientClient.findRegisterServiceById(dto.serviceId)
//                        val registerService = registerServiceResponse.data
//
//                        val mapped = modelMapper.map(registerService, RegisterServiceFeignResponse::class.java)
//                        mapped.status = RegisterServiceStatus.PENDING_EXECUTION
//                        mapped.feeStatus = FeeStatus.PAID
//                        mapped.feeId = hmsFee.id
//                        mapped.price = dto.price
//                        mapped.isCombo = dto.isCombo
//                        mapped.comboId = dto.isCombo
//                            .takeIf { it == true }
//                            ?.let { request.feeModel?.comboId ?: dto.comboId }
//                        mapped.comboPrice = dto.isCombo
//                            .takeIf { it == true }
//                            ?.let { dto.price }
//
//                        mapped.priceId = dto.isCombo
//                            .takeIf { it == false }
//                            ?.let { dto.priceId }
//
//                        lstRegisterService.add(mapped)
//                        val feeItemIdCheck = when {
//                            registerService?.comboId != null && registerService.isCombo == true -> registerService.comboId
//                            else -> dto.serviceId
//                        }
//
//                        HmsFeeDetail().apply {
//                            id = null
//                            siteId = requestUtils.getSiteId()
//                            feeId = hmsFee.id
//                            deptOrderId = request.feeModel?.feePaymentDept
//                            empOrderId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
//                            registerOrderNumber = registerService?.registerOrderNumber
//                            feeItemId = feeItemIdCheck
//                            isCombo = request.feeModel?.isCombo!!
//                            comboId = if (request.feeModel.isCombo) registerService?.comboId else null
//                            feeItemPriceType = registerService?.typePriceId
//                            feeCurrencyId = null
//                            feeCurrencyExcRate = null
//                            quantity = dto.quantity?.toInt()
//                            feePriceBase =
//                                dto.price //đơn giá doanh thu (đơn giá lý thuyết theo bảng giá hoặc theo gói ...): nếu is_combo =1: lấy đơn giá từ bảng giá gói
//                            feePriceSub = null //Đơn giá hỗ trợ (đơn giá theo BHYT nếu có)
//                            feePriceSubCash = null //Đơn giá hỗ trợ chi trả (Sau khi đã tính % hỗ trợ theo đầu thẻ)
//                            feePriceCash = dto.price //Đơn giá thanh toán = đơn giá doanh thu - đơn giá hỗ trợ chi trả
//                            feeTotalRevenue = (dto.price ?: BigDecimal.ZERO)
//                                .add(dto.additionalFee ?: BigDecimal.ZERO)
//                                .multiply(dto.quantity?.toBigDecimal() ?: BigDecimal.ZERO)
//                            feeDiscount = dto.discount
//                            feeTotalAmount = dto.intoMoney?.minus(dto.discount!!)
//                            feeInsuranceAmount = dto.insuranceAmount //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
//                            feeTotalPaid =
//                                this.feeTotalAmount?.minus(dto.insuranceAmount!!) //chưa có logic bảo lãnh -Tiền được bảo lãnh viện phí
//                            feePaid = request.feeModel.patientPay
//                            feeOutstandingAmount = this.feeTotalPaid //Số tiền còn phải thanh toán
//                            feeStatus = 0 //trạng thái xuất hóa đơn, 0: chưa - 1: đã
//                            feeRefDoc =
//                                request.feeModel.discountId //tham chiếu: trường hợp dịch vụ bị hủy thì tham chiếu là id phiếu hủy, trường hợp là miễn giảm thì là id miễn giảm, trường hợp giảm xong hủy thì id cuối cùng là id hủy.
//                            usageStatus = 0 //trạng thái thực hiện dịch vụ: 0: chưa thực hiện, 1 : Đã thực hiện
//                        }
//                    }
//                    feeDetailRepository.saveAll(lstFeeDetail)
//                    //update lst register-service
//                    outpatientClient.updateLstRegisterService(lstRegisterService)
//
//                    val serviceComboCustomerId = request.feeModel?.serviceComboCustomerId
//                    //cap nhat luot su dung dich vu voi dich vu trong goi
//                    val lstRSInCombo = request.lstServiceModel
//                        .filter { it.isCombo == true }
//                        .mapNotNull { item ->
//                            if (item.comboId != null && item.sId != null) {
//                                ComboServiceCustomerUpdateUsageCountFeign(item.comboId, item.sId)
//                            } else null
//                        }
//
//                    if (lstRSInCombo.isNotEmpty()) {
//                        customerClient.updateUsageCount(lstRSInCombo, serviceComboCustomerId)
//                    }
//                }
//
//                // insert fee_method
//                val lstFeeMethodModel = request.feeModel?.lstFeeMethodModel
//                saveFeeMethod(hmsFee, lstFeeMethodModel)
//
//                //update service_ínsurance
//                if (request.feeModel?.serviceInsuranceId != null) serviceInsuranceService.updateAddFeeId(
//                    request.feeModel.serviceInsuranceId,
//                    hmsFee.id
//                )
//
//                //insert invoice-header, invoice-fee, invoice-detail, update invoice-series
//                val invoiceHeader = createInvoice(request.feeModel, request.lstServiceModel, hmsFee)
//
//                //luồng discount: cap nhat feeId, insert voucher_history, membership_history
//                request.feeModel?.discountId?.let { discountId ->
//                    val discountItem = feeDiscountRepository.findById(discountId).orElse(null)
//                    if (discountItem != null) {
//                        discountItem.payId = hmsFee.id
//                        feeDiscountRepository.save(discountItem)
//                    }
//
//                    if (discount?.discountReasonCode == VOUCHER) {
//                        val voucherSerial = customerClient.getVoucherSerialBySerial(discountItem.discountRefNo)
//                        if (voucherSerial.data != null) {
//                            if (!isVoucherSerialValid(voucherSerial.data!!)) {
//                                throw RuntimeException(
//                                    "Voucher serial không còn hiệu lực hoặc đã được sử dụng"
//                                )
//                            }
//                        }
//                        voucherHistoryService.insertVoucherHistory(discountItem, hmsFee)
//                        //update luot su dung voucher serial
//                        updateVoucherSerial(hmsFee, discountItem)
//
//                        //check voucher gan voi CTKM nao thi lưu thêm log
//                        val promotionVoucher =
//                            customerClient.getPromotionVoucherBySerial(discountItem.discountRefNo).data
//                        if (promotionVoucher != null) {
//                            promotionUsageLogService.createPromotionUsageLogWhenPayment(
//                                discountItem,
//                                hmsFee,
//                                invoiceHeader,
//                                discountItem.discountRefNo,
//                                null
//                            )
//                        }
//
//                    }
//                    if (discount?.discountReasonCode == MEMBERSHIP_CARD) {
//
//                        membershipHistoryService.insertMembershipHistory(discountItem, hmsFee)
//
//                        //check membership gan voi CTKM nao thi lưu thêm log
//                        val promotionMembership =
//                            customerClient.getPromotionMembershipBySerial(discountItem.discountRefNo).data
//                        if (promotionMembership != null) {
//                            promotionUsageLogService.createPromotionUsageLogWhenPayment(
//                                discountItem,
//                                hmsFee,
//                                invoiceHeader,
//                                null,
//                                discountItem.discountRefNo
//                            )
//                        }
//                    }
//
//                    if (discount?.discountReasonCode == PROMOTION_PROGRAM) {
//                        promotionUsageLogService.createPromotionUsageLogWhenPayment(
//                            discountItem,
//                            hmsFee,
//                            invoiceHeader,
//                            null,
//                            null
//                        )
//                    }
//                }
//            }
//
//            return hmsFee;
//        } catch (e: Exception) {
//            logger.error("Lỗi khi tạo phiếu thanh toán theo hình thức dịch vụ: ", e)
//            throw e
//        }
//    }

    private fun generateFeeCode(): String {
        val siteCode =
            "PT." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
        return hmsFeeGenerateSeqService
            .generateCodeByTableNameAndDate(siteCode, "fee")
    }

    @Transactional
    fun saveFee(request: FeeRequest?): Fee? {
        try {
            if (request == null) return null

            val code = generateFeeCode()
            val fee = createFeeEntity(request, code)

            feeRepository.save(fee)

            handleFeeDetails(request, fee)
            handleFeeMethod(request, fee)
            handleInsurance(request, fee)

            var invoiceHeader: InvoiceHeader? = null
            if (request.feeModel?.isIssueInvoice == true) {
                invoiceHeader = createInvoice(
                    request.feeModel,
                    request.lstServiceModel,
                    fee
                )
            }

            handleDiscountFlow(request, fee, invoiceHeader)

            //update trang thai transaction khi thanh toán qr
            if (request.feeModel?.paymentTransactionId != null) {
                paymentTransactionService.handlePaymentTransactionAfterPayment(request.feeModel.paymentTransactionId)
            }

            return fee
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu thanh toán theo hình thức dịch vụ: ", e)
            throw e
        }
    }

    fun createFeeEntity(
        request: FeeRequest,
        code: String
    ): Fee {

        val register =
            request.feeModel?.registerId?.let { feeRepository.findRegisterById(it) }

        val discount =
            request.feeModel?.discountId?.let {
                feeDiscountRepository.getDiscountRefByDiscountId(it)
            }

        return Fee().apply {
            id = null
            siteId = requestUtils.getSiteId()
            feeType = FeeType.T
            feeNumber = code

            pid = request.feeModel?.patientId
            registerId = request.feeModel?.registerId
            registerNum = register?.code
            registerType = register?.registerType
            registerTypeId = register?.registerType

            feeDate = LocalDate.now()
            feeTime = LocalDateTime.now()
            feePaymentDate = LocalDate.now()
            feePaymentTime = LocalDateTime.now()
            feeDept = request.feeModel?.feePaymentDept
            feeEmp = requestUtils.getEmployeeId()

            feePaymentDept = request.feeModel?.feePaymentDept
            feePaymentEmp = requestUtils.getEmployeeId()
            feePaymentTotal = request.feeModel?.totalPayment
            feePayment = request.feeModel?.moneyPay
            feePaymentMethodId =
                request.feeModel?.paymentMethodIds
                    ?.takeIf { it.size == 1 }
                    ?.first()

            feeStatus = 0
            isCancel = false
            isRefund = false
            feeIdx = 1

            customerCardId =
                discount?.takeIf { it.discountReasonCode == MEMBERSHIP_CARD }?.discountRef
            voucherId =
                discount?.takeIf { it.discountReasonCode == VOUCHER }?.discountRef

            feeDiscountId = request.feeModel?.discountId
            feeDiscount = request.feeModel?.discount ?: BigDecimal.ZERO

            isInsurance = request.feeModel?.isInsurance ?: false
            feeInsPayment = request.feeModel?.feeInsPayment ?: BigDecimal.ZERO
            feeVnInsPay = request.feeModel?.serviceInsuranceId

            feeCash = calcFeeCash(request)
            outstandingAmount = request.feeModel?.remaining

            isMembercard = discount?.discountReasonCode == MEMBERSHIP_CARD
            isVoucher = discount?.discountReasonCode == VOUCHER

            patientPay = request.feeModel?.patientPaymentAmount
            patientLeftover = request.feeModel?.patientLeftover
            paymentContent = "Thu phí chi phí khám chữa bệnh"
        }
    }

    fun calcFeeCash(request: FeeRequest): BigDecimal? {
        val model = request.feeModel ?: return null

        return if (
            model.patientPaymentAmount != null &&
            model.patientLeftover != null
        ) {
            model.patientPaymentAmount - model.patientLeftover
        } else {
            model.patientPay
        }
    }

    fun handleFeeDetails(
        request: FeeRequest,
        fee: Fee
    ) {
        val lstRegisterService = mutableListOf<RegisterServiceFeignResponse>()

        if (!request.lstServiceModel.isNullOrEmpty()) {
            val lstFeeDetail = request.lstServiceModel.map { dto ->

                val registerServiceResponse = outpatientClient.findRegisterServiceById(dto.serviceId)
                val registerService = registerServiceResponse.data

                val mapped = RegisterServiceFeignResponse(
                    id = registerService?.id,
                    siteId = registerService?.siteId,
                    regNum = registerService?.regNum,
                    patientId = registerService?.patientId,
                    registerId = registerService?.registerId,
                    examId = registerService?.examId,
                    registerOrderNumber = registerService?.registerOrderNumber,
                    registerOrderId = registerService?.registerOrderId,
                    extraRegisterOrderId = registerService?.extraRegisterOrderId,
                    orderType = registerService?.orderType,
                    serviceTypeId = registerService?.serviceTypeId,
                    serviceGroupId = registerService?.serviceGroupId,
                    serviceId = registerService?.serviceId,
                    typePriceId = registerService?.typePriceId,
                    price = registerService?.price,
                    quantity = registerService?.quantity,
                    additionalFee = registerService?.additionalFee,
                    cost = registerService?.cost,
                    isPayBefore = registerService?.isPayBefore,
                    isCancel = registerService?.isCancel,
                    isVnIns = registerService?.isVnIns,
                    vnInsRate = registerService?.vnInsRate,
                    vnInsPay = registerService?.vnInsPay,
                    pay = registerService?.pay,
                    deptOrder = registerService?.deptOrder,
                    userOrder = registerService?.userOrder,
                    areaId = registerService?.areaId,
                    deptService = registerService?.deptService,
                    userService = registerService?.userService,
                    isActive = registerService?.isActive,
                    isDeleted = registerService?.isDeleted,
                    isFilm = registerService?.isFilm,
                    startTime = registerService?.startTime,
                    confirmAt = registerService?.confirmAt,
                    userConfirm = registerService?.userConfirm,
                    source = registerService?.source,
                    deptType = registerService?.deptType,
                    status = when (registerService?.status) {
                        RegisterServiceStatus.CREATED,
                        RegisterServiceStatus.PENDING_PAYMENT -> RegisterServiceStatus.PENDING_EXECUTION

                        else -> registerService?.status
                    },
                    feeStatus = FeeStatus.PAID,
                    feeId = fee.id,
                    isCombo = dto.isCombo,
                    comboId = dto.isCombo.takeIf { it == true }
                        ?.let { request.feeModel?.comboId ?: dto.comboId },
                    comboPrice = dto.isCombo
                        .takeIf { it == true }
                        ?.let { dto.price },

                    priceId = dto.isCombo
                        .takeIf { it == false }
                        ?.let { dto.priceId },
                    pacsCode = registerService?.pacsCode,
                    requestCancel = registerService?.requestCancel,
                    isContract = registerService?.isContract
                )
                lstRegisterService.add(mapped)

                val feeItemIdCheck = when {
                    registerService?.comboId != null && registerService.isCombo == true -> registerService.comboId
                    else -> dto.serviceId
                }

                //lấy ra bản ghi fee Detail thanh toán gần nhất mà bị hủy
                val feeDetailCancelRecently = dto.serviceId?.let { feeDetailRepository.getServiceCancelRecently(it) }

                HmsFeeDetail().apply {
                    id = null
                    siteId = requestUtils.getSiteId()
                    feeId = fee.id
                    deptOrderId = request.feeModel?.feePaymentDept
                    empOrderId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                    registerOrderNumber = registerService?.registerOrderNumber
//                    feeItemId = feeItemIdCheck
                    feeItemId = dto.serviceId
                    isCombo = if (dto.isCombo == true) dto.isCombo else false
                    comboId = if (dto.isCombo == true) dto.comboId else null
                    feeItemPriceType = registerService?.typePriceId
                    feeCurrencyId = null
                    feeCurrencyExcRate = null
                    quantity = dto.quantity?.toInt()
                    feePriceBase =
                        dto.price //đơn giá doanh thu (đơn giá lý thuyết theo bảng giá hoặc theo gói ...): nếu is_combo =1: lấy đơn giá từ bảng giá gói
                    feePriceSub = null //Đơn giá hỗ trợ (đơn giá theo BHYT nếu có)
                    feePriceSubCash = null //Đơn giá hỗ trợ chi trả (Sau khi đã tính % hỗ trợ theo đầu thẻ)
                    feePriceCash = dto.price //Đơn giá thanh toán = đơn giá doanh thu - đơn giá hỗ trợ chi trả
                    feeTotalRevenue = if (dto.isCombo == true) BigDecimal.ZERO else (dto.price ?: BigDecimal.ZERO)
                        .add(dto.additionalFee ?: BigDecimal.ZERO)
                        .multiply(dto.quantity?.toBigDecimal() ?: BigDecimal.ZERO)
                    feeDiscount = dto.discount
                    feeTotalAmount = if (dto.isCombo == true) BigDecimal.ZERO else dto.intoMoney?.minus(dto.discount!!)
                    feeInsuranceAmount = dto.insuranceAmount //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
                    feeTotalPaid = if (dto.isCombo == true) BigDecimal.ZERO else
                    this.feeTotalAmount?.minus(dto.insuranceAmount!!)
                    feePaid = if (dto.isCombo == true) BigDecimal.ZERO else request.feeModel?.patientPay
                    feeOutstandingAmount = this.feeTotalPaid //Số tiền còn phải thanh toán
                    feeStatus = 0 //trạng thái xuất hóa đơn, 0: chưa - 1: đã
                    feeRefDoc =
                        request.feeModel?.discountId //tham chiếu: trường hợp dịch vụ bị hủy thì tham chiếu là id phiếu hủy, trường hợp là miễn giảm thì là id miễn giảm, trường hợp giảm xong hủy thì id cuối cùng là id hủy.
                    usageStatus = 0 //trạng thái thực hiện dịch vụ: 0: chưa thực hiện, 1 : Đã thực hiện
                    docRef = feeDetailCancelRecently?.feeId
                }
            }
            feeDetailRepository.saveAll(lstFeeDetail)
            outpatientClient.updateLstRegisterService(lstRegisterService)
        }
        //cap nhat luot su dung dich vu voi dich vu trong goi
        val serviceComboCustomerId = request.feeModel?.serviceComboCustomerId
        val lstRSInCombo = request.lstServiceModel
            ?.filter { it.isCombo == true }
            ?.mapNotNull { item ->
                if (item.comboId != null && item.sId != null) {
                    ComboServiceCustomerUpdateUsageCountFeign(item.comboId, item.sId)
                } else null
            }
        if (lstRSInCombo?.isNotEmpty() == true) {
            customerClient.updateUsageCount(lstRSInCombo, serviceComboCustomerId)
        }
    }

    fun handleDiscountFlow(
        request: FeeRequest,
        fee: Fee,
        invoiceHeader: InvoiceHeader?
    ) {
        val discountId = request.feeModel?.discountId ?: return
        val discount = feeDiscountRepository.findById(discountId).orElse(null) ?: return

        discount.payId = fee.id
        feeDiscountRepository.save(discount)

        discount.discountReasonCode?.let { code ->
            when (code) {
                DiscountReasonCode.VOUCHER -> {
                    handleVoucher(discount, fee, invoiceHeader)
                }

                DiscountReasonCode.MEMBERSHIP_CARD -> {
                    handleMembership(discount, fee, invoiceHeader)
                }

                DiscountReasonCode.PROMOTION_PROGRAM -> {
                    promotionUsageLogService.createPromotionUsageLogWhenPayment(
                        discount,
                        fee,
                        invoiceHeader,
                        null,
                        null
                    )
                }

                DiscountReasonCode.PRICE_POLICY -> TODO()
            }
        }

    }

    fun handleVoucher(discount: HmsFeeDiscount, fee: Fee, invoiceHeader: InvoiceHeader?) {
        val voucherSerial = customerClient.getVoucherSerialBySerial(discount.discountRefNo)
        if (voucherSerial.data != null) {
            if (!isVoucherSerialValid(voucherSerial.data!!)) {
                throw RuntimeException(
                    "Voucher serial không còn hiệu lực hoặc đã được sử dụng"
                )
            }
        }
        voucherHistoryService.insertVoucherHistory(discount, fee)
        //update luot su dung voucher serial
        updateVoucherSerial(fee, discount)

        //check voucher gan voi CTKM nao thi lưu thêm log
        val promotionVoucher =
            customerClient.getPromotionVoucherBySerial(discount.discountRefNo).data
        if (promotionVoucher != null) {
            promotionUsageLogService.createPromotionUsageLogWhenPayment(
                discount,
                fee,
                invoiceHeader,
                discount.discountRefNo,
                null
            )
        }

    }

    fun handleMembership(discount: HmsFeeDiscount, fee: Fee, invoiceHeader: InvoiceHeader?) {

        membershipHistoryService.insertMembershipHistory(discount, fee)

        //check membership gan voi CTKM nao thi lưu thêm log
        val promotionMembership =
            customerClient.getPromotionMembershipBySerial(discount.discountRefNo).data
        if (promotionMembership != null) {
            promotionUsageLogService.createPromotionUsageLogWhenPayment(
                discount,
                fee,
                invoiceHeader,
                null,
                discount.discountRefNo
            )
        }
    }

    fun handleFeeMethod(request: FeeRequest?, fee: Fee) {
        val lstFeeMethodModel = request?.feeModel?.lstFeeMethodModel
        saveFeeMethod(fee, lstFeeMethodModel)
    }

    fun handleInsurance(request: FeeRequest?, fee: Fee) {
        if (request?.feeModel?.serviceInsuranceId != null) serviceInsuranceService.updateAddFeeId(
            request.feeModel.serviceInsuranceId,
            fee.id
        )
    }


    fun isVoucherSerialValid(voucherSerialEntityFeignResponse: VoucherSerialEntityFeignResponse): Boolean {
        if (voucherSerialEntityFeignResponse.validFrom!! > LocalDate.now()) return false
        if (voucherSerialEntityFeignResponse.validFrom?.isAfter(LocalDate.now()) == true) return false
        if (voucherSerialEntityFeignResponse.validTo?.isBefore(LocalDate.now()) == true) return false
        return true
    }


//    fun createInvoice(feeModel: FeeModel?, lstServiceModel: List<RegisterServiceResponseDTO>?, hmsFee: Fee) {
//        feeModel
//            ?.takeIf { it.isIssueInvoice }
//            ?.let { model ->
//                var invoiceHeaderId: UUID? = null
//
//                //phần tạo hóa đơn
//                try {
//                    val invoiceHeader = model.let { invoiceHeaderService.createInvoiceHeaderWhenPayment(it) }
//                    invoiceHeaderId = invoiceHeader.id
//                    val invoiceFee = invoiceFeeService.createInvoiceFeeWhenPayment(hmsFee.id, invoiceHeader.id)
//                    lstServiceModel
//                        ?.takeIf { it.isNotEmpty() }
//                        ?.let { services ->
//                            val lstInvoiceDetail =
//                                invoiceDetailService.createAllWhenPayment(services, invoiceHeader.id)
//
//                            val invoiceRequest = InvoiceRequest(invoiceHeader, listOf(invoiceFee), lstInvoiceDetail)
//                            feeInvoiceClient.createInvoice(invoiceRequest)
//                        }
//                } catch (e: Exception) {
//                    logger.error("Lỗi tạo hóa đơn khi thanh toán: ${e.message}", e)
//                    throw e
//                }
//
//                //phát hành hóa đơn
////                try {
////                    val invoiceLogPublish = invoiceClient.publishInvoice(invoiceHeaderId!!)
////                    invoiceLogService.create(invoiceHeaderId, invoiceLogPublish)
////                    hmsFee.feeStatus = 1
////                    feeRepository.save(hmsFee)
////                } catch (e: Exception) {
////                    logger.error("Lỗi phát hành hóa đơn khi thanh toán: ${e.message}", e)
////                    throw e
////                }
//
//                //update invoice-service
//                feeModel.invoiceSeriesSymbol?.let { this.adminClient.updateInvoiceSeries(it) }
//            }
//    }

//    fun createInvoice(
//        feeModel: FeeModel?,
//        lstServiceModel: List<RegisterServiceResponseDTO>?,
//        hmsFee: Fee
//    ): InvoiceHeader? {
//
//        try {
//            // Tạo invoice header
//            val invoiceHeader = invoiceHeaderService.createInvoiceHeaderWhenPayment(feeModel!!)
//
//            // Tạo invoice fee
//            val invoiceFee =
//                invoiceFeeService.createInvoiceFeeWhenPayment(hmsFee.id, invoiceHeader?.id)
//
//            // Tạo invoice detail nếu có service
//            val invoiceDetails = lstServiceModel
//                ?.takeIf { it.isNotEmpty() }
//                ?.let {
//                    invoiceDetailService.createAllWhenPayment(it, invoiceHeader?.id)
//                }
//                ?: emptyList()
//
//            // Gọi service tạo hóa đơn
//            val invoiceRequest =
//                invoiceHeader?.let { InvoiceRequest(it, listOf(invoiceFee), invoiceDetails) }
//
//            feeInvoiceClient.createInvoice(invoiceRequest!!)
//
//            //phát hành hóa đơn
//            try {
//                val invoiceLogPublish = feeInvoiceClient.publishInvoice(invoiceHeader.id!!)
//                invoiceLogService.create(invoiceHeader.id!!, invoiceLogPublish)
//                hmsFee.feeStatus = 1
//                feeRepository.save(hmsFee)
//            } catch (e: Exception) {
//                logger.error("Lỗi phát hành hóa đơn khi thanh toán: ${e.message}", e)
//            }
//
//            // Update invoice series
//            feeModel.invoiceSeriesSymbol?.let {
//                adminClient.updateInvoiceSeries(it)
//            }
//
//            return invoiceHeader
//        } catch (e: Exception) {
//            logger.error("Lỗi tạo hóa đơn khi thanh toán: ${e.message}", e)
//            throw e
//        }
//    }

    fun createInvoice(
        feeModel: FeeModel?,
        lstServiceModel: List<RegisterServiceResponseDTO>?,
        hmsFee: Fee
    ): InvoiceHeader? {

        try {
            // Tạo invoice header
            val invoiceHeader = invoiceHeaderService.createInvoiceHeaderWhenPayment(feeModel!!)

            // Tạo invoice fee
            val invoiceFee =
                invoiceFeeService.createInvoiceFeeWhenPayment(hmsFee.id, invoiceHeader?.id)

            // Tạo invoice detail nếu có service
            val invoiceDetails = lstServiceModel
                ?.takeIf { it.isNotEmpty() }
                ?.let {
                    invoiceDetailService.createAllWhenPayment(it, invoiceHeader?.id)
                }
                ?: emptyList()

            // Gọi service tạo hóa đơn
            val invoiceRequest =
                invoiceHeader?.let { InvoiceRequest(it, listOf(invoiceFee), invoiceDetails) }

            createInvoiceWithRetry(invoiceRequest!!, hmsFee.id!!)

            // Phát hành hóa đơn
            publishInvoiceWithRetry(invoiceHeader, hmsFee)

            // Update invoice series
            feeModel.invoiceSeriesSymbol?.let {
                try {
                    adminClient.updateInvoiceSeries(it)
                } catch (ex: Exception) {
                    logger.error("Update invoice series failed: ${ex.message}", ex)
                }
            }

            return invoiceHeader
        } catch (e: Exception) {
            logger.error("Lỗi tạo hóa đơn khi thanh toán: ${e.message}", e)
            return null
        }
    }

    private fun createInvoiceWithRetry(invoiceRequest: InvoiceRequest, feeId: UUID) {
        try {
            feeInvoiceClient.createInvoice(invoiceRequest)
        } catch (ex: Exception) {
            logger.warn("Create invoice failed, retrying... feeId=$feeId", ex)
            try {
                feeInvoiceClient.createInvoice(invoiceRequest)
            } catch (retryEx: Exception) {
                logger.error("Create invoice failed after retry feeId=$feeId", retryEx)
            }
        }
    }

    private fun publishInvoiceWithRetry(invoiceHeader: InvoiceHeader?, hmsFee: Fee) {
        try {
            val invoiceLogPublish = feeInvoiceClient.publishInvoice(invoiceHeader?.id!!)
//            if (invoiceLogPublish.status == 200 && invoiceLogPublish.data != null && (invoiceLogPublish.data as List).isNotEmpty()) {
//                invoiceLogService.create(invoiceHeader.id!!, (invoiceLogPublish.data as List<InvoiceLogPublishResponse>))
//                //update lại trạng thái invoice header
//                invoiceHeader.status = InvoiceHeaderStatus.ISSUED
//                invoiceHeaderRepository.save(invoiceHeader)
//
//                hmsFee.feeStatus = 1
//                feeRepository.save(hmsFee)
//            }

            if (
                invoiceLogPublish.status == 200 &&
                invoiceLogPublish.data != null &&
                (invoiceLogPublish.data as List<*>).isNotEmpty()
            ) {
                val response = invoiceLogPublish.data as List<InvoiceLogPublishResponse>

                invoiceLogService.create(invoiceHeader.id!!, response)


                val issuedItem = response.find { it.eInvoiceStatus == EInvoiceStatus.ISSUED }
                if (issuedItem != null) {
                    val invoiceCode = issuedItem.eInvoiceCode

                    val invoiceNumber = invoiceCode
                        ?.substringAfter("-")
                        ?.trim()

                    // set invoice number
                    invoiceHeader.invoiceNumber = invoiceNumber

                    // update lại trạng thái invoice header
                    invoiceHeader.status = InvoiceHeaderStatus.ISSUED
                    invoiceHeaderRepository.save(invoiceHeader)

                    hmsFee.feeStatus = 1
                    feeRepository.save(hmsFee)
                }
            }

        } catch (ex: Exception) {
            logger.warn("Publish invoice failed, retrying... invoiceHeaderId=${invoiceHeader?.id}", ex)
            try {
                val invoiceLogPublish = feeInvoiceClient.publishInvoice(invoiceHeader?.id!!)
                if (invoiceLogPublish.status == 200 && invoiceLogPublish.data != null && (invoiceLogPublish.data as List).isNotEmpty()) {
                    invoiceLogService.create(invoiceHeader.id!!, (invoiceLogPublish.data as List<InvoiceLogPublishResponse>))

                    hmsFee.feeStatus = 1
                    feeRepository.save(hmsFee)
                }
            } catch (retryEx: Exception) {
                logger.error("Publish invoice failed after retry invoiceHeaderId=${invoiceHeader?.id}", retryEx)
            }
        }
    }

    fun getLstFeeByRegisterIdOrComboId(registerId: UUID?, serviceComboCustomerId: UUID?): List<FeeResponse> {
        return feeRepository.findAllByRegisterIdOrComboId(registerId, serviceComboCustomerId)
    }

    fun searchTransactionHistory(
        search: TransactionHistorySearchModel?,
        pageable: Pageable
    ): Page<FeeResponseSearchDataModel> {
        val siteId = requestUtils.getSiteId()
        val feeExpenseType = FeeTypeExpense.PATIENT
        val feeCashOtherType = FeeCashOtherType.PATIENT
        return feeRepository.searchTransactionHistory(search, siteId, feeExpenseType, feeCashOtherType, pageable)
    }

    @Transactional
    fun cancelFee(feeId: UUID?): Fee {
        try {
            if (feeId == null) {
                throw IllegalArgumentException("feeId không được null")
            }

            val fee = feeRepository.findById(feeId).orElseThrow {
                IllegalArgumentException("Không tìm thấy phiếu thu với ID: $feeId")
            }

            fee.isCancel = true
            return feeRepository.save(fee)

        } catch (e: Exception) {
            logger.error("Lỗi khi cập nhật trạng thái hủy phiếu thu: ", e)
            throw e
        }
    }

    fun searchFeeComplete(
        search: RegisterCompletePaymentSearchModel?,
        pageable: Pageable
    ): Page<RegisterCompletePaymentSearchDataModel> {
        return feeRepository.searchFeeComplete(search, pageable)
    }

    @Transactional
    fun updateFeeWhenReturn(feeReturn: HmsFeeReturn?): Fee {
        try {
            val fee = feeRepository.findFeeByFeeReturnId(feeReturn?.id)
                ?: throw IllegalArgumentException("Không tìm thấy phiếu thu với feeReturnId: ${feeReturn?.id}")

            fee.apply {
                feeRefundDate = LocalDate.now()
                feeRefundTime = LocalDateTime.now()
                feeRefundEmp = feeReturn?.employeeId
                feeRefund = feeReturn?.feeReturn
            }

            return feeRepository.save(fee)

        } catch (e: Exception) {
            logger.error("Lỗi khi cập nhật trạng thái phiếu thu khi hoàn phí: ", e)
            throw e
        }
    }

    fun getServiceComBoCustomer(
        serviceComboCustomerId: UUID,
        paymentStatus: FeeStatus?,
        pageable: Pageable
    ): Page<RegisterServiceResponse> {
        return feeRepository.getServiceComBoCustomer(serviceComboCustomerId, paymentStatus, pageable)
    }

    @Transactional
    fun saveFeeByCombo(request: FeeRequest?): Fee? {
        try {
            val siteCode = "PT.AA"
            val tableName = "fee"
            val code = hmsFeeGenerateSeqService.generateCodeByTableNameAndDate(siteCode, tableName)
            var hmsFee: Fee? = null
            if (request != null) {
                val serviceComboCustomerIdRequest = request.feeModel?.serviceComboCustomerId
                hmsFee = Fee().apply {
                    id = null
                    siteId = requestUtils.getSiteId()
                    feeType = FeeType.G
                    feeNumber = code
                    pid = request.feeModel?.patientId
                    feeDate = LocalDate.now()
                    feeTime = LocalDateTime.now()
                    feeDept = request.feeModel?.feePaymentDept
//                    feeEmp = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                    feeEmp = requestUtils.getEmployeeId()
                    feePaymentDate = LocalDate.now()
                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = request.feeModel?.feePaymentDept
//                    feePaymentEmp = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                    feePaymentEmp = requestUtils.getEmployeeId()
                    feePaymentTotal = request.feeModel?.totalPayment
                    feePaymentVAT = null
                    feePayment = request.feeModel?.moneyPay //đợi có logic VAT, bảo hiểm, bảo lãnh
//                    feePaymentMethodId = request.feeModel?.paymentMethodId
                    feePaymentMethodId = request.feeModel?.paymentMethodIds
                        ?.takeIf { it.size == 1 }
                        ?.first()
                    feePaymentCurrency = null // đợi xem tiền là loại gì
                    feePaymentExcRate = null
                    feeStatus = 0
                    isCancel = false
                    isRefund = false
                    feeIdx = 1
                    isVAT = false
                    vatSeries = null // đợi logic xuất hóa đơn để lưu chỗ này
                    vatNumber = null
                    vatTax = null
                    vatName = null
                    vatAddress = null
                    vatDate = LocalDate.now()
                    vatTime = LocalDateTime.now()
                    vatEmp = null
                    registerTypeId = null
                    feeRefDocument = null
                    serviceComboCustomerId = serviceComboCustomerIdRequest
                    customerCardId = null
                    voucherId = null
                    feeDiscountId = null
                    feeDiscount = request.lstServiceModel?.sumOf { it.discount ?: BigDecimal.ZERO }
                    isInsurance = request.feeModel?.isInsurance ?: false
                    feeInsPayment = request.feeModel?.feeInsPayment
                    feeVnInsPay = request.feeModel?.serviceInsuranceId
                    feeCash = if (
                        request.feeModel?.patientPaymentAmount != null &&
                        request.feeModel.patientLeftover != null
                    ) {
                        request.feeModel.patientPaymentAmount - request.feeModel.patientLeftover
                    } else {
                        request.feeModel?.patientPay
                    }
                    outstandingAmount = request.feeModel?.remaining
                    shiftId = null
                    isMembercard = false
                    isVoucher = false
                    description = null
                    patientPay = request.feeModel?.patientPaymentAmount
                    patientLeftover = request.feeModel?.patientLeftover
                    paymentContent = "Thu phí gói"
                }

                feeRepository.save(hmsFee)

                val feeDetail = HmsFeeDetail().apply {
                    id = null
                    siteId = requestUtils.getSiteId()
                    feeId = hmsFee.id
                    deptOrderId = request.feeModel?.feePaymentDept
                    empOrderId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                    registerOrderNumber = null
                    feeItemId = serviceComboCustomerIdRequest
//                    isCombo = true
                    comboId = request.feeModel?.comboId
                    feeItemPriceType = null
                    feeCurrencyId = null
                    feeCurrencyExcRate = null
                    quantity = null
                    feePriceBase = request.feeModel?.priceBase
                    feePriceSub = null //Đơn giá hỗ trợ (đơn giá theo BHYT nếu có)
                    feePriceSubCash = null //Đơn giá hỗ trợ chi trả (Sau khi đã tính % hỗ trợ theo đầu thẻ)
                    feePriceCash = request.feeModel?.totalPayment
                    feeTotalRevenue =
                        request.feeModel?.totalPayment //Tiền theo doanh thu (thuần theo đơn giá doanh thu) = đơn giá doanh thu x số lượng
                    feeDiscount = null
                    feeTotalAmount = request.feeModel?.totalPayment
                    feeInsuranceAmount = null //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
                    feeTotalPaid =
                        request.feeModel?.moneyPay //tiền bệnh nhân phải thanh toán = tiền thực thu - Tiền được bảo lãnh viện phí
//                    feePaid =
//                        request.feeModel?.patientPay //Tiền bệnh nhân đã thanh toán (Là số tiền thu ngân nhập trên giao diện hoặc do BN quét mã CK lưu xuống)
                    feePaid =
                        request.feeModel?.moneyPay
                    feeOutstandingAmount = request.feeModel?.remaining //Số tiền còn phải thanh toán
                    feeStatus = 0 //trạng thái xuất hóa đơn, 0: chưa - 1: đã
                    feeRefDoc =
                        null //tham chiếu: trường hợp dịch vụ bị hủy thì tham chiếu là id phiếu hủy, trường hợp là miễn giảm thì là id miễn giảm, trường hợp giảm xong hủy thì id cuối cùng là id hủy.
//                    usageStatus = 0 //trạng thái thực hiện dịch vụ: 0: chưa thực hiện, 1 : Đã thực hiện
                }

                feeDetailRepository.save(feeDetail)
//                var isPartially = true
//                request.feeModel?.remaining?.compareTo(BigDecimal.ZERO)?.let {
//                    if (it == 0) {
//                        isPartially = false
//                    }
//                }

//                val paymentMethodId = request.feeModel?.paymentMethodId
//                saveFeeMethod(hmsFee, paymentMethodId)

                val lstFeeMethodModel = request.feeModel?.lstFeeMethodModel
                saveFeeMethod(hmsFee, lstFeeMethodModel)

                customerClient.updateServiceComboCustomer(serviceComboCustomerIdRequest)

                //insert invoice-header, invoice-fee, invoice-detail
                request.feeModel
                    ?.takeIf { it.isIssueInvoice }
                    ?.let { fee ->
                        val invoiceHeader = invoiceHeaderService.createInvoiceHeaderWhenPayment(fee)
                        val invoiceFee = invoiceFeeService.createInvoiceFeeWhenPayment(hmsFee.id, invoiceHeader?.id)
                        request.lstServiceModel
                            ?.takeIf { it.isNotEmpty() }
                            ?.let { services ->
                                val lstInvoiceDetail =
                                    invoiceDetailService.createAllWhenPayment(services, invoiceHeader?.id)

                                val invoiceRequest =
                                    InvoiceRequest(invoiceHeader!!, listOf(invoiceFee), lstInvoiceDetail)
                                feeInvoiceClient.createInvoice(invoiceRequest)
                            }
                        // phát hành hóa đơn
                        // invoiceClient.publishInvoice(invoiceHeader.id!!)

                    }
            }

            return hmsFee;
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu thanh toán theo gói: ", e)
            throw e
        }
    }

    fun getAllPaymentByPatientId(patientId: UUID, pageable: Pageable): Page<PaymentDetailHistoriesProject> {
        return feeRepository.getAllPaymentByPatientId(patientId, pageable)
    }

    fun numberToVietnameseCurrency(amount: BigDecimal?): String {
        // Kiểm tra null hoặc giá trị không hợp lệ
        if (amount == null || amount <= BigDecimal.ZERO) return "không đồng"

        // Chuyển BigDecimal thành Long, bỏ phần thập phân vì đây là tiền tệ VNĐ
        val numLong = try {
            amount.setScale(0, BigDecimal.ROUND_DOWN).toLong()
        } catch (e: ArithmeticException) {
            return "Định dạng số không hợp lệ"
        }

        val units = arrayOf("", "nghìn", "triệu", "tỷ")
        val numText = arrayOf(
            "không", "một", "hai", "ba", "bốn", "năm",
            "sáu", "bảy", "tám", "chín"
        )

        fun readThreeDigits(number: Int): String {
            val hundreds = number / 100
            val tens = (number % 100) / 10
            val ones = number % 10

            val sb = StringBuilder()
            if (hundreds > 0) {
                sb.append("${numText[hundreds]} trăm")
                if (tens == 0 && ones > 0) sb.append(" linh")
            }
            if (tens > 1) {
                sb.append(" ${numText[tens]} mươi")
                if (ones == 1) sb.append(" mốt")
                else if (ones == 5) sb.append(" lăm")
                else if (ones > 0) sb.append(" ${numText[ones]}")
            } else if (tens == 1) {
                sb.append(" mười")
                if (ones == 1) sb.append(" một")
                else if (ones == 5) sb.append(" lăm")
                else if (ones > 0) sb.append(" ${numText[ones]}")
            } else if (tens == 0 && hundreds > 0 && ones > 0) {
                sb.append(" ${numText[ones]}")
            } else if (hundreds == 0 && tens == 0 && ones > 0) {
                sb.append(numText[ones])
            }
            return sb.toString().trim()
        }

        var num = numLong
        var unitIndex = 0
        val parts = mutableListOf<String>()

        while (num > 0) {
            val threeDigits = (num % 1000).toInt()
            if (threeDigits > 0) {
                val part = readThreeDigits(threeDigits)
                val unit = units[unitIndex]
                parts.add("$part ${unit.ifEmpty { "" }}".trim())
            }
            num /= 1000
            unitIndex++
            if (unitIndex >= units.size) unitIndex = 1
        }

        // Ghép các phần và viết hoa chữ cái đầu tiên
        return parts.reversed().joinToString(" ").replace("\\s+".toRegex(), " ")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } + " đồng"
    }

    //    fun saveFeeMethod(hmsFee: Fee, paymentMethodId: UUID?) {
//        try {
//            val hmsFeeMethod = HmsFeeMethod().apply {
//                id = null
//                siteId = requestUtils.getSiteId()
//                feeId = hmsFee.id
//                feeMethodId = paymentMethodId
//                feeDate = LocalDate.now()
//                feeTime = LocalDateTime.now()
//                feeCash = hmsFee.feeCash
//                transactionRef = null
//                accountNumber = null
//                bankId = null
//            }
//            feeMethodRepository.save(hmsFeeMethod)
//        } catch (ex: Exception) {
//            logger.error("Error save FeeMethod", ex)
//            throw ex
//        }
//    }
    fun saveFeeMethod(hmsFee: Fee, lstFeeMethodModel: List<FeeMethodModel>?) {
        if (lstFeeMethodModel.isNullOrEmpty()) return

        try {
            val siteId = requestUtils.getSiteId()

            val feeMethods = lstFeeMethodModel.map { item ->
                HmsFeeMethod().apply {
                    id = null
                    this.siteId = siteId
                    feeId = hmsFee.id
                    feeMethodId = item.feeMethodId
                    amountForPaymentMethod = item.amountForPaymentMethod
                    feeDate = LocalDate.now()
                    feeTime = LocalDateTime.now()
                    feeCash = hmsFee.feeCash
                    transactionRef = null
                    accountNumber = null
                    bankId = null
                }
            }

            feeMethodRepository.saveAll(feeMethods)
        } catch (ex: Exception) {
            logger.error("Error save FeeMethod", ex)
            throw ex
        }
    }

    fun updateVoucherSerial(fee: Fee, discount: HmsFeeDiscount) {

        val mapped = VoucherSerialFeignResponse(
            serial = discount.discountRefNo,
            used = true,
            refDoc = fee.registerId,
            customerId = fee.pid,
            date = LocalDateTime.now(),
        )

        customerClient.updateVoucherSerial(mapped)
    }

    fun exportTransactionHistory(feeId: UUID, registerId: UUID?, serviceComboCustomerId: UUID?): ByteArray {
        val interfaceDataPaymentGeneral = feeRepository.getDataExportTransactionHistory(feeId)
        val lstService = if (registerId != null) {
            feeRepository.getServiceInRegister(feeId, registerId)
        } else {
            feeRepository.getInForServiceComboCustomerForExport(serviceComboCustomerId)
        }
        val sortedServices = lstService.sortedBy { it.serviceGroupId }
        val reportStream = this::class.java.getResourceAsStream("/template/reports/invoice_template.jrxml")
            ?: throw RuntimeException("Không tìm thấy file invoice_template.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeDate = interfaceDataPaymentGeneral.feeDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to interfaceDataPaymentGeneral.siteName.toString(),
            "siteAddress" to interfaceDataPaymentGeneral.siteAddress.toString(),
            "sitePhone" to interfaceDataPaymentGeneral.sitePhone.toString(),
            "siteEmail" to interfaceDataPaymentGeneral.siteEmail.toString(),
            "feeNumber" to interfaceDataPaymentGeneral.feeNumber.toString(),
            "patientCode" to interfaceDataPaymentGeneral.patientCode.toString(),
            "registerCode" to interfaceDataPaymentGeneral.registerCode.toString(),
            "customerName" to interfaceDataPaymentGeneral.customerName.toString(),
            "gender" to interfaceDataPaymentGeneral.gender.toString(),
            "age" to interfaceDataPaymentGeneral.age.toString(),
            "fullAddress" to interfaceDataPaymentGeneral.fullAddress.toString(),
            "feePaymentTotal" to formatCurrency(interfaceDataPaymentGeneral.feePaymentTotal),
            "feePayment" to formatCurrency(interfaceDataPaymentGeneral.feePayment),
            "patientPay" to formatCurrency(interfaceDataPaymentGeneral.patientPay),
            "patientLeftover" to formatCurrency(interfaceDataPaymentGeneral.patientLeftover),
            "feeDate" to feeDate,
            "feePaymentDoc" to numberToVietnameseCurrency(interfaceDataPaymentGeneral.feePayment)
            // BỎ "lstService" khỏi params
        )

        System.setProperty("net.sf.jasperreports.awt.ignore.missing.font", "true")
        System.setProperty("net.sf.jasperreports.default.font.name", "DejaVu Sans")
        System.setProperty("net.sf.jasperreports.default.pdf.embedded", "true")
        params["net.sf.jasperreports.export.character.encoding"] = "UTF-8"

        // SỬ DỤNG sortedServices LÀM DATASOURCE
        val dataSource = JRBeanCollectionDataSource(sortedServices)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource  // THAY VÌ JREmptyDataSource()
        )

        val outputStream = ByteArrayOutputStream()
        val pdfExporter = JRPdfExporter()
        pdfExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        pdfExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))
        pdfExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun formatCurrency(amount: BigDecimal?): String {
        if (amount == null) return "0.00"
        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        return formatter.format(amount)
    }

    fun getAllFeeCompleteByFeeStatusAndFeeDate(feeStatus: Int?, feeDate: LocalDate?): List<FeeResponse> {
        val siteId = requestUtils.getSiteId()
        return feeRepository.getAllFeeCompleteByFeeStatusAndFeeDate(feeStatus, feeDate, siteId)
    }

    fun getInfoBuyerByFeeId(feeId: UUID): BuyerResponse? {
        return feeRepository.getInfoBuyerByFeeId(feeId)
    }

    @Transactional
    fun publishInvoice(invoiceHeaderId: UUID): FeignResponse<List<InvoiceLogPublishResponse>> {
        return feeInvoiceClient.publishInvoice(invoiceHeaderId)
    }

    fun getLstRSByRegister(
        searchModel: SearchMedicalHistoryFeeRequest,
        pageable: Pageable
    ): Page<RegisterServiceResponse> {
        return feeRepository.getMedicalHistoryFee(searchModel, pageable)
    }

    fun exportJdbcStreaming(
        response: HttpServletResponse,
        searchModel: RegisterCompletePaymentSearchModel?
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            feeRepository.searchFeeComplete(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "payment-complete-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/payment-complete-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()

            val sql = feeRepository.buildExportSqlFeeComplete(
                searchModel,
                FeeType.T,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportFeeCompleteResponseDTO(index, rs) }
                ) { dto ->
                    ctx.fillRows(listOf(dto))
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportFeeCompleteResponseDTO(
        index: Int,
        rs: ResultSet
    ): ExportFeeCompleteResponseDTO {

        val feeDate = rs.getDate("feeDate")?.toLocalDate()
        val dateOfBirth = rs.getDate("dateOfBirth")?.toLocalDate()
        val feePaymentTotal = rs.getBigDecimal("feePaymentTotal")

        val feeType = rs.getString("feeType")?.let {
            runCatching { FeeType.valueOf(it) }.getOrNull()
        }

        return ExportFeeCompleteResponseDTO(

            index = index,

            feeId = rs.getObject("feeId", UUID::class.java),
            registerId = rs.getObject("registerId", UUID::class.java),
            serviceComboCustomerId = rs.getObject("serviceComboCustomerId", UUID::class.java),

            feeNumber = rs.getString("feeNumber"),
            registerCode = rs.getString("registerCode"),
            customerName = rs.getString("customerName"),

            yearOfBirth = rs.getLong("yearOfBirth").takeIf { !rs.wasNull() },
            dateOfBirth = dateOfBirth,
            dateOfBirthString = DateFormatUtil.formatLocalDate(dateOfBirth),

            gender = rs.getString("gender"),

            feePaymentTotal = feePaymentTotal,
            feePaymentTotalString = NumberFormatUtil.formatNumber(feePaymentTotal),

            feeDate = feeDate,
            feeDateString = DateFormatUtil.formatLocalDate(feeDate),

            feeType = feeType,
            feeTypeString = getFeeTypeDisplayName(feeType?.name),

            feeStatus = getStatusDisplayName(rs.getString("feeStatus")),
            feeEmp = rs.getString("feeEmp"),

            vat = rs.getBoolean("vat").takeIf { !rs.wasNull() }
        )
    }

    fun getStatusDisplayName(status: String?): String? {
        return when (status) {
            "1" -> "Đã xuất hóa đơn"
            else -> "Chưa xuất hóa đơn"
        }
    }

    fun getFeeTypeDisplayName(feeType: String?): String? {
        return when (feeType) {
            "T" -> "Thu phí chỉ định"
            "A" -> "Tạm ứng"
            "H" -> "Hoàn trả"
            "G" -> "Thu gói"
            "P" -> "Thu thuốc"
            else -> null
        }
    }

    fun getFeeByRegisterServiceId(registerServiceId: UUID?): List<FeeResponse> {
        return feeRepository.findByRegisterServiceId(registerServiceId)
    }

    fun exportJdbcStreamingRegisterServiceByRegister(
        searchModel: SearchMedicalHistoryFeeRequest,
        response: HttpServletResponse,
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            getLstRSByRegister(
                searchModel,
                PageRequest.of(page, size)
            )
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/medical-history-lookup-fee-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "medical-history-lookup-fee-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()

            val sql = feeRepository.buildExportSqlMedicalHistoryLookupFee(
                searchModel,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportMedicalHistoryLookupFeeResponseDTO(index, rs) }
                ) { dto ->
                    ctx.fillRows(listOf(dto))
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportMedicalHistoryLookupFeeResponseDTO(
        index: Int,
        rs: ResultSet
    ): ExportMedicalHistoryLookupFeeResponseDTO {

        val feeDate = rs.getTimestamp("feeDate")
        val status = rs.getString("status")
        val intoMoney = rs.getBigDecimal("intoMoney")

        return ExportMedicalHistoryLookupFeeResponseDTO(

            index = index,

            registerId = rs.getObject("registerId", UUID::class.java),
            feeStatusString = getFeeStatusDisplayName(status),
            registerCode = rs.getString("registerCode"),
            serviceName = rs.getString("serviceName"),
            feeNumber = rs.getString("feeNumber"),
            intoMoney = rs.getBigDecimal("intoMoney"),
            intoMoneyString = NumberFormatUtil.formatNumber(intoMoney),
            feeDateString = DateFormatUtil.formatDateTimeString(feeDate, "dd/MM/yyyy"),
        )
    }

    fun getFeeStatusDisplayName(status: String?): String? {
        return when (status) {
            "PAID" -> "Đã thanh toán"
            else -> "Chưa thanh toán"
        }
    }

}