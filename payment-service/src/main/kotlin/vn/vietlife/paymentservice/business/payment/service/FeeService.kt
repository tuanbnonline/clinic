package vn.vietlife.paymentservice.business.payment.service

import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import net.sf.jasperreports.export.SimpleExporterInput
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput
import net.sf.jasperreports.pdf.JRPdfExporter
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeCashOtherType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.payment.FeeType
import vn.vietlife.core.constant.payment.FeeTypeExpense
import vn.vietlife.paymentservice.business.payment.constant.MEMBERCARD
import vn.vietlife.paymentservice.business.payment.constant.VOUCHER
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequest
import vn.vietlife.paymentservice.business.payment.dto.response.*
import vn.vietlife.paymentservice.business.payment.entity.*
import vn.vietlife.paymentservice.business.payment.repository.FeeDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeMethodRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import vn.vietlife.paymentservice.config.InvoiceClient
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.CustomerClient
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.dto.request.ComboServiceCustomerUpdateUsageCountFeign
import vn.vietlife.utils.feign.dto.response.customer.VoucherSerialFeignResponse
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import vn.vietlife.utils.jpa.JpaUtils
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class FeeService(
    private val feeRepository: FeeRepository,
    private val feeDetailRepository: FeeDetailRepository,
    private val outpatientClient: OutpatientClient,
    private val modelMapper: ModelMapper,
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
    private val invoiceClient: InvoiceClient,
    private val adminClient: AdminClient,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun getLstRSByRegisterId(
        registerId: UUID,
        statusPayment: Boolean,
        pageable: Pageable
    ): Page<RegisterServiceResponse> {
        return feeRepository.getLstRSForPayment(registerId, statusPayment, pageable)
    }

    @Transactional
    fun saveFee(request: FeeRequest?): Fee? {
        try {
//            val siteCode = "PT.AA"
            val siteCode = "PT." + requestUtils.getSiteId()?.let { jpaUtils.getSiteById(it) }?.code
            val tableName = "fee"
            val code = hmsFeeGenerateSeqService.generateCodeByTableNameAndDate(siteCode, tableName)
            var hmsFee: Fee? = null
            if (request != null) {
                val register = request.feeModel?.registerId?.let { feeRepository.findRegisterById(it) }
                val discount =
                    request.feeModel?.discountId?.let { feeDiscountRepository.getDiscountRefByDiscountId(it) }
                hmsFee = Fee().apply {
                    id = null
                    siteId = requestUtils.getSiteId()
                    feeType = FeeType.T
                    feeNumber = code
                    pid = request.feeModel?.patientId
                    registerId = request.feeModel?.registerId
                    registerNum = register?.code
                    registerType = register?.registerType
                    feeDate = LocalDate.now()
                    feeTime = LocalDateTime.now()
                    feeDept = request.feeModel?.feePaymentDept
//                    feeEmp = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                    feeEmp = requestUtils.getEmployeeId()
//                    feePaymentDate = LocalDate.now()
//                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = request.feeModel?.feePaymentDept
//                    feePaymentEmp = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                    feePaymentEmp = requestUtils.getEmployeeId()
                    feePaymentTotal = request.feeModel?.totalPayment
                    feePaymentVAT = null
                    feePayment = request.feeModel?.moneyPay //đợi có logic VAT, bảo hiểm, bảo lãnh thì tính thêm
                    feePaymentMethodId = request.feeModel?.paymentMethodId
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
                    vatDate = null
                    vatTime = null
                    vatEmp = null
                    registerTypeId = register?.registerType
                    feeRefDocument = null
                    serviceComboCustomerId = request.feeModel?.serviceComboCustomerId
                    customerCardId = discount?.takeIf { it.discountReasonCode == MEMBERCARD }?.discountRef
                    voucherId = discount?.takeIf { it.discountReasonCode == VOUCHER }?.discountRef
                    feeDiscountId = request.feeModel?.discountId
                    feeDiscount = (request.feeModel?.discount ?: BigDecimal.ZERO)
                    isInsurance = request.feeModel?.isInsurance ?: false
                    feeInsPayment = request.feeModel?.feeInsPayment ?: BigDecimal.ZERO
                    feeVnInsPay = null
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
                    isMembercard = discount?.let { it.discountReasonCode == MEMBERCARD } ?: false
                    isVoucher = discount?.let { it.discountReasonCode == VOUCHER } ?: false
                    description = null
                    patientPay = request.feeModel?.patientPaymentAmount
                    patientLeftover = request.feeModel?.patientLeftover
                    paymentContent = "Thu phí chi phí khám chữa bệnh"
                }

                feeRepository.save(hmsFee)

                val lstRegisterService = mutableListOf<RegisterServiceFeignResponse>()
                //save list feeDetail
                if (!request.lstServiceModel.isNullOrEmpty()) {

                    val lstFeeDetail = request.lstServiceModel.map { dto ->
                        val registerServiceResponse = outpatientClient.findRegisterServiceById(dto.serviceId)
                        val registerService = registerServiceResponse.data

                        val mapped = modelMapper.map(registerService, RegisterServiceFeignResponse::class.java)
                        mapped.status = RegisterServiceStatus.PENDING_EXECUTION
                        mapped.feeStatus = FeeStatus.PAID
                        mapped.feeId = hmsFee.id
                        mapped.price = dto.price
                        mapped.isCombo = dto.isCombo
                        mapped.comboId = dto.isCombo
                            .takeIf { it == true }
                            ?.let { request.feeModel?.comboId ?: dto.comboId }
                        mapped.comboPrice = dto.isCombo
                            .takeIf { it == true }
                            ?.let { dto.price }

                        mapped.priceId = dto.isCombo
                            .takeIf { it == false }
                            ?.let { dto.priceId }

                        lstRegisterService.add(mapped)
                        val feeItemIdCheck = when {
                            registerService?.comboId != null && registerService.isCombo == true -> registerService.comboId
                            else -> dto.serviceId
                        }

                        HmsFeeDetail().apply {
                            id = null
                            siteId = requestUtils.getSiteId()
                            feeId = hmsFee.id
                            deptOrderId = request.feeModel?.feePaymentDept
                            empOrderId = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                            registerOrderNumber = registerService?.registerOrderNumber
                            feeItemId = feeItemIdCheck
                            isCombo = request.feeModel?.isCombo!!
                            comboId = if (request.feeModel.isCombo) registerService?.comboId else null
                            feeItemPriceType = registerService?.typePriceId
                            feeCurrencyId = null
                            feeCurrencyExcRate = null
                            quantity = dto.quantity?.toInt()
                            feePriceBase =
                                dto.price //đơn giá doanh thu (đơn giá lý thuyết theo bảng giá hoặc theo gói ...): nếu is_combo =1: lấy đơn giá từ bảng giá gói
                            feePriceSub = null //Đơn giá hỗ trợ (đơn giá theo BHYT nếu có)
                            feePriceSubCash = null //Đơn giá hỗ trợ chi trả (Sau khi đã tính % hỗ trợ theo đầu thẻ)
                            feePriceCash = dto.price //Đơn giá thanh toán = đơn giá doanh thu - đơn giá hỗ trợ chi trả
                            feeTotalRevenue = BigDecimal(dto.quantity ?: 0)
                                .multiply(dto.price ?: BigDecimal.ZERO)
                            feeDiscount = dto.discount
                            feeTotalAmount = dto.intoMoney?.minus(dto.discount!!)
                            feeInsuranceAmount = dto.insuranceAmount //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
                            feeTotalPaid =
                                this.feeTotalAmount?.minus(dto.insuranceAmount!!) //chưa có logic bảo lãnh -Tiền được bảo lãnh viện phí
                            feePaid = request.feeModel.patientPay
                            feeOutstandingAmount = this.feeTotalPaid //Số tiền còn phải thanh toán
                            feeStatus = 0 //trạng thái xuất hóa đơn, 0: chưa - 1: đã
                            feeRefDoc =
                                request.feeModel.discountId //tham chiếu: trường hợp dịch vụ bị hủy thì tham chiếu là id phiếu hủy, trường hợp là miễn giảm thì là id miễn giảm, trường hợp giảm xong hủy thì id cuối cùng là id hủy.
                            usageStatus = 0 //trạng thái thực hiện dịch vụ: 0: chưa thực hiện, 1 : Đã thực hiện
                        }
                    }
                    feeDetailRepository.saveAll(lstFeeDetail)
                    //update lst register-service bao gồm cả việc insert exam(phiếu thu)
                    outpatientClient.updateLstRegisterService(lstRegisterService)
                    val serviceComboCustomerId = request.feeModel?.serviceComboCustomerId
                    //cap nhat luot su dung dich vu voi dich vu trong goi
                    val lstRSInCombo = request.lstServiceModel
                        .filter { it.isCombo == true }
                        .mapNotNull { item ->
                            if (item.comboId != null && item.sId != null) {
                                ComboServiceCustomerUpdateUsageCountFeign(item.comboId, item.sId)
                            } else null
                        }

                    if (lstRSInCombo.isNotEmpty()) {
                        customerClient.updateUsageCount(lstRSInCombo, serviceComboCustomerId)
                    }
                }

                //luồng discount: cap nhat feeId, insert voucher_history, membership_history
                request.feeModel?.discountId?.let { discountId ->
                    val discountItem = feeDiscountRepository.findById(discountId).orElse(null)
                    if (discountItem != null) {
                        discountItem.payId = hmsFee.id
                        feeDiscountRepository.save(discountItem)
                    }

                    if (discount?.discountReasonCode == VOUCHER) {
                        voucherHistoryService.insertVoucherHistory(discountItem, hmsFee)

                        //update luot su dung voucher serial
                        updateVoucherSerial(hmsFee, discountItem)
                    }
                    if (discount?.discountReasonCode == MEMBERCARD) {
                        membershipHistoryService.insertMembershipHistory(discountItem, hmsFee)
                    }
                }
                // insert fee_method
                val paymentMethodId = request.feeModel?.paymentMethodId
                saveFeeMethod(hmsFee, paymentMethodId)

                //update service_ínsurance
                if (request.feeModel?.serviceInsuranceId != null) serviceInsuranceService.updateAddFeeId(
                    request.feeModel.serviceInsuranceId,
                    hmsFee.id
                )

                //insert invoice header and invoice detail
//                val invoiceSeries = adminClient.
                request.feeModel
                    ?.takeIf { it.isIssueInvoice == true }
                    ?.let { fee ->
                        val invoiceHeader = invoiceHeaderService.createInvoiceHeaderWhenPayment(fee)

                        request.lstServiceModel
                            ?.takeIf { it.isNotEmpty() }
                            ?.let { services ->
                                val lstInvoiceDetail =
                                    invoiceDetailService.createAllWhenPayment(services, invoiceHeader.id)

                                val invoiceRequest = InvoiceRequest(invoiceHeader, lstInvoiceDetail)
                                println(invoiceRequest)
                                invoiceClient.createInvoice(invoiceRequest)
                            }
                    }

            }

            return hmsFee;
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu thanh toán theo hình thức dịch vụ: ", e)
            throw e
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
            val patientId = feeReturn?.patientId
            if (patientId == null) {
                throw IllegalArgumentException("Không tồn tại bệnh nhân khi hoàn phí với ID: $patientId")
            }
            val fee = feeRepository.findFeeByFeeReturnId(feeReturn.id)
                ?: throw IllegalArgumentException("Không tìm thấy phiếu thu với feeReturnId: ${feeReturn.id}")

            fee.apply {
                feeRefundDate = LocalDate.now()
                feeRefundTime = LocalDateTime.now()
                feeRefundEmp = feeReturn.employeeId
                feeRefund = feeReturn.feeReturn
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
                var serviceComboCustomerId = request.feeModel?.serviceComboCustomerId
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
//                    feePaymentDate = LocalDate.now()
//                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = request.feeModel?.feePaymentDept
//                    feePaymentEmp = requestUtils.getUserId()?.let { jpaUtils.getEmployeeByUserId(it)?.id }
                    feePaymentEmp = requestUtils.getEmployeeId()
                    feePaymentTotal = request.feeModel?.totalPayment
                    feePaymentVAT = null
                    feePayment = request.feeModel?.totalPayment //đợi có logic VAT, bảo hiểm, bảo lãnh
                    feePaymentMethodId = request.feeModel?.paymentMethodId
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
                    serviceComboCustomerId = request.feeModel?.serviceComboCustomerId
                    customerCardId = null
                    voucherId = null
                    feeDiscountId = null
                    feeDiscount = request.lstServiceModel?.sumOf { it.discount ?: BigDecimal.ZERO }
                    isInsurance = request.feeModel?.isInsurance ?: false
                    feeInsPayment = request.feeModel?.feeInsPayment
                    feeVnInsPay = null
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
                    feeItemId = serviceComboCustomerId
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
                        null //Tiền theo doanh thu (thuần theo đơn giá doanh thu) = đơn giá doanh thu x số lượng
                    feeDiscount = null
                    feeTotalAmount = request.feeModel?.totalPayment
                    feeInsuranceAmount = null //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
                    feeTotalPaid =
                        request.feeModel?.moneyPay //tiền bệnh nhân phải thanh toán = tiền thực thu - Tiền được bảo lãnh viện phí
                    feePaid =
                        request.feeModel?.patientPay //Tiền bệnh nhân đã thanh toán (Là số tiền thu ngân nhập trên giao diện hoặc do BN quét mã CK lưu xuống)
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

                val paymentMethodId = request.feeModel?.paymentMethodId
                saveFeeMethod(hmsFee, paymentMethodId)

                customerClient.updateServiceComboCustomer(serviceComboCustomerId)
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
            return "Invalid number format"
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
                parts.add("$part ${if (unit.isNotEmpty()) unit else ""}".trim())
            }
            num /= 1000
            unitIndex++
            if (unitIndex >= units.size) unitIndex = 1
        }

        // Ghép các phần và viết hoa chữ cái đầu tiên
        return parts.reversed().joinToString(" ").replace("\\s+".toRegex(), " ")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } + " đồng"
    }

    fun saveFeeMethod(hmsFee: Fee, paymentMethodId: UUID?) {
        try {
            val hmsFeeMethod = HmsFeeMethod().apply {
                id = null
                siteId = requestUtils.getSiteId()
                feeId = hmsFee.id
                feeMethodId = paymentMethodId
                feeDate = LocalDate.now()
                feeTime = LocalDateTime.now()
                feeCash = hmsFee.feeCash
                transactionRef = null
                accountNumber = null
                bankId = null
            }
            feeMethodRepository.save(hmsFeeMethod)
        } catch (ex: Exception) {
            logger.error("Error save FeeMethod", ex)
            throw ex
        }
    }

//    fun exportTransactionHistory(feeId: UUID, registerId: UUID?, serviceComboCustomerId: UUID?): ByteArray {
//        val siteId = requestUtils.getSiteId()
//
//        val interfaceDataPaymentGeneral = feeRepository.getDataExportTransactionHistory(feeId)
//        val paymentGeneralData = PaymentGeneralExportData(
//            feeNumber = interfaceDataPaymentGeneral.feeNumber,
//            feeId = interfaceDataPaymentGeneral.feeId,
//            patientCode = interfaceDataPaymentGeneral.patientCode,
//            registerCode = interfaceDataPaymentGeneral.registerCode,
//            customerName = interfaceDataPaymentGeneral.customerName,
//            gender = interfaceDataPaymentGeneral.gender,
//            age = interfaceDataPaymentGeneral.age,
//            fullAddress = interfaceDataPaymentGeneral.fullAddress,
//            siteName = interfaceDataPaymentGeneral.siteName,
//            siteAddress = interfaceDataPaymentGeneral.siteAddress,
//            sitePhone = interfaceDataPaymentGeneral.sitePhone,
//            siteEmail = interfaceDataPaymentGeneral.siteEmail,
//            siteFax = interfaceDataPaymentGeneral.siteFax,
//            feePaymentTotal = interfaceDataPaymentGeneral.feePaymentTotal,
//            feePayment = interfaceDataPaymentGeneral.feePayment,
//            patientPay = interfaceDataPaymentGeneral.patientPay,
//            patientLeftover = interfaceDataPaymentGeneral.patientLeftover,
//            feeDate = LocalDate.now()
//        )
//        val lstService: List<FeeDetailExportResInterface>
//        if (registerId != null) {
//            lstService = feeRepository.getServiceInRegister(feeId, registerId)
//        } else lstService = feeRepository.getInForServiceComboCustomerForExport(serviceComboCustomerId)
//
//        val groupedList = lstService
//            .groupBy { it.serviceGroupId to it.serviceGroupName }
//            .map { (group, items) ->
//                FeeDetailExportGroupRes(
//                    serviceGroupName = group.second ?: "Khác",
//                    details = items.map { service ->
//                        FeeDetailExportResponse(
//                            stt = null,
//                            sName = service.serviceName,
//                            pri = service.price ?: BigDecimal.ZERO,
//                            tity = service.quantity ?: 0,
//                            money = service.intoMoney ?: BigDecimal.ZERO,
//                            note = service.note ?: ""
//                        )
//                    }
//                )
//            }
//
//        val resource = ClassPathResource("template/Hoadonthutien.xlsx")
//        val workbook = XSSFWorkbook(resource.inputStream)
//        val sheet = workbook.getSheetAt(0)
//        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
//
//        // Map dữ liệu chung
//        val dataMap = mapOf(
//            "general.feeNumber" to (paymentGeneralData.feeNumber ?: ""),
//            "general.patientCode" to (paymentGeneralData.patientCode ?: ""),
//            "general.registerCode" to (paymentGeneralData.registerCode ?: ""),
//            "general.customerName" to (paymentGeneralData.customerName ?: ""),
//            "general.gender" to (paymentGeneralData.gender ?: ""),
//            "general.age" to (paymentGeneralData.age?.toString() ?: ""),
//            "general.fullAddress" to (paymentGeneralData.fullAddress ?: ""),
//            "general.siteName" to (paymentGeneralData.siteName ?: ""),
//            "general.siteAddress" to (paymentGeneralData.siteAddress ?: ""),
//            "general.sitePhone" to (paymentGeneralData.sitePhone ?: ""),
//            "general.siteEmail" to (paymentGeneralData.siteEmail ?: ""),
//            "general.feePaymentTotal" to (paymentGeneralData.feePaymentTotal?.toString() ?: ""),
//            "general.feePaymentTotalDoc" to (numberToVietnameseCurrency(paymentGeneralData.feePaymentTotal) ?: ""),
//            "general.feeDate" to (paymentGeneralData.feeDate?.format(dateFormatter) ?: ""),
//            "general.patientPay" to (paymentGeneralData.patientPay?.toString() ?: ""),
//            "general.patientLeftover" to (paymentGeneralData.patientLeftover?.toString() ?: "")
//        )
//
//        // Replace các placeholder chung {{general.xxx}}
//        for (row in sheet) {
//            for (cell in row) {
//                if (cell.cellType == CellType.STRING) {
//                    val value = cell.stringCellValue
//                    var newVal = value
//                    dataMap.forEach { (k, v) ->
//                        if (newVal.contains("{{$k}}")) {
//                            newVal = newVal.replace("{{$k}}", v)
//                        }
//                    }
//                    if (newVal != value) {
//                        cell.setCellValue(newVal)
//
//                        if (value.contains("{{general.siteName}}")) {
//                            val existingStyle = cell.cellStyle as? XSSFCellStyle
//                            if (existingStyle != null) {
//                                val boldStyle = workbook.createCellStyle() as XSSFCellStyle
//                                boldStyle.cloneStyleFrom(existingStyle)
//                                val boldFont = workbook.createFont()
//                                boldFont.bold = true
//                                boldStyle.setFont(boldFont)
//                                cell.cellStyle = boldStyle
//                            }
//                        }
//                    }
//                }
//            }
//        }
//
//        // --- Sửa phần render bảng dữ liệu ---
//        var groupTemplateRowIndex = -1
//        var detailTemplateRowIndex = -1
//
//        for ((i, row) in sheet.withIndex()) {
//            for (cell in row) {
//                if (cell.cellType == CellType.STRING) {
//                    val cellValue = cell.stringCellValue
//                    if (cellValue.contains("{{groupServiceName}}")) {
//                        groupTemplateRowIndex = i
//                    }
//                    if (cellValue.contains("{{sName}}")) {
//                        detailTemplateRowIndex = i
//                    }
//                }
//            }
//        }
//
//        if (groupTemplateRowIndex == -1 || detailTemplateRowIndex == -1) {
//            val outputStream = ByteArrayOutputStream()
//            workbook.write(outputStream)
//            workbook.close()
//            return outputStream.toByteArray()
//        }
//
//        val groupTemplateRow = sheet.getRow(groupTemplateRowIndex)
//        val detailTemplateRow = sheet.getRow(detailTemplateRowIndex)
//
//        val groupRowStyles = groupTemplateRow.map { it.cellStyle as? XSSFCellStyle }
//        val detailRowStyles = detailTemplateRow.map { it.cellStyle as? XSSFCellStyle }
//
//        var currentRowIndex = groupTemplateRowIndex
//        var sttCounter = 1
//
//        val numGroupRows = groupedList.size
//        val numDetailRows = groupedList.sumOf { it.details.size }
//        val totalNewRows = numGroupRows + numDetailRows
//
//        // Dịch chuyển các dòng bên dưới để tạo chỗ trống
//        // +2 là để tính cả 2 dòng template group và detail
//        if (totalNewRows > 2) {
//            sheet.shiftRows(groupTemplateRowIndex + 2, sheet.lastRowNum, totalNewRows - 2)
//        }
//
//        groupedList.forEachIndexed { groupIndex, group ->
//            val groupRow = sheet.createRow(currentRowIndex)
//            groupRowStyles.forEachIndexed { colIndex, style ->
//                val cell = groupRow.createCell(colIndex)
//                style?.let { cell.cellStyle = it }
//            }
//            val groupCell = groupRow.getCell(0) ?: groupRow.createCell(0)
//            groupCell.setCellValue("Nhóm dịch vụ: ${group.serviceGroupName}")
//
//            val lastCellNum = groupRow.lastCellNum.toInt()
//            if (lastCellNum > 1 && currentRowIndex > groupTemplateRowIndex) {
//                val cellRangeAddress = CellRangeAddress(currentRowIndex, currentRowIndex, 0, lastCellNum - 1)
//                sheet.addMergedRegion(cellRangeAddress)
//            }
//
//            currentRowIndex++
//
//            group.details.forEach { item ->
//                val detailRow = sheet.createRow(currentRowIndex)
//                detailRowStyles.forEachIndexed { colIndex, style ->
//                    val cell = detailRow.createCell(colIndex)
//                    style?.let { cell.cellStyle = it }
//                }
//
//                (detailRow.getCell(0) ?: detailRow.createCell(0)).setCellValue(sttCounter.toString())
//                (detailRow.getCell(1) ?: detailRow.createCell(1)).setCellValue(item.sName)
//                (detailRow.getCell(2) ?: detailRow.createCell(2)).setCellValue(item.pri.toString())
//                (detailRow.getCell(3) ?: detailRow.createCell(3)).setCellValue(item.tity.toString())
//                (detailRow.getCell(4) ?: detailRow.createCell(4)).setCellValue(item.money.toString())
//                (detailRow.getCell(5) ?: detailRow.createCell(5)).setCellValue(item.note)
//
//                sttCounter++
//                currentRowIndex++
//            }
//        }
//
//        val outputStream = ByteArrayOutputStream()
//        workbook.write(outputStream)
//        workbook.close()
//        return outputStream.toByteArray()
//    }

    fun updateVoucherSerial(fee: Fee, discount: HmsFeeDiscount) {

        val mapped = VoucherSerialFeignResponse(
            serial = discount.discountRefNo,
            used = true,
            refDoc = fee.registerNum,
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

    fun getAllFeeCompleteByFeeStatus(feeStatus: Number): List<FeeResponse> {
        val siteId = requestUtils.getSiteId()
        return feeRepository.getAllFeeCompleteByFeeStatus(feeStatus, siteId)
    }

    fun getInfoBuyerByFeeId(feeId: UUID): BuyerResponse? {
        return feeRepository.getInfoBuyerByFeeId(feeId)
    }

}