package vn.vietlife.paymentservice.business.payment.service

import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.ServiceComBoCustomerRequest
import vn.vietlife.paymentservice.business.payment.dto.response.*
import vn.vietlife.paymentservice.business.payment.entity.Fee
import vn.vietlife.paymentservice.business.payment.entity.FeeType
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDetail
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeReturn
import vn.vietlife.paymentservice.business.payment.repository.FeeDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import vn.vietlife.utils.constant.FeeStatus
import vn.vietlife.utils.feign.CustomerClient
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class FeeService(
    private val feeRepository: FeeRepository,
    private val feeDetailRepository: FeeDetailRepository,
    private val outpatientClient: OutpatientClient,
    private val modelMapper: ModelMapper,
    private val hmsFeeGenerateSeqService: HmsFeeGenerateSeqService,
    private val customerClient: CustomerClient,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun getLstRSByRegisterId(
        registerId: Long,
        statusPayment: Boolean,
        pageable: Pageable
    ): Page<RegisterServiceResponse> {
        return feeRepository.getLstRSForPayment(registerId, statusPayment, pageable)
    }

    @Transactional
    fun saveFeeByRegisterService(lstDTO: List<RegisterServiceResponseDTO>?): Long {
        try {
            val siteCode = "PT.AA"
            val tableName = "hms_fee"
            val code = hmsFeeGenerateSeqService.generateCodeByTableNameAndDate(siteCode, tableName)
            if (!lstDTO.isNullOrEmpty()) {
                val hmsFee = Fee().apply {
                    id = null
                    siteId = null  // đợi phân quyền để lấy tt
                    feeType = FeeType.T //check xem loai gi thu chỉ định hay thu gói...
                    feeNumber = code
                    pid = lstDTO[0].patientId
                    registerId = lstDTO[0].registerId
                    registerNum = lstDTO[0].registerCode
                    registerType = null
                    feeDate = LocalDate.now()
                    feeTime = LocalDateTime.now()
                    feeDept = null  // đợi phân quyền để lấy tt
                    feeEmp = null  // đợi phân quyền để lấy tt
                    feePaymentDate = LocalDate.now()
                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = null  // đợi phân quyền để lấy tt
                    feePaymentEmp = null   // đợi phân quyền để lấy tt
                    feePaymentTotal = lstDTO.sumOf { it.costAfter ?: BigDecimal.ZERO }
                    feePaymentVAT = null
                    feePayment = null //đợi có logic VAT, bảo hiểm, bảo lãnh
                    feePaymentMethodId = lstDTO[0].paymentMethodId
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
                    registerTypeId = lstDTO[0].registerType
                    feeRefDocument = null
                    customerCardId = null
                    voucherId = null
                    feeDiscountId = null
                    feeDiscount = lstDTO.sumOf { it.discount ?: BigDecimal.ZERO }
                    isInsurance = false
                    feeInsPayment = null
                    feeVnInsPay = null
                    feeCash = null
                    outstandingAmount = null
                    shiftId = null
                    isMembercard = false
                    isVoucher = false
                    description = null
                }

                feeRepository.save(hmsFee)

                val lstRegisterService = mutableListOf<RegisterServiceFeignResponse>()
                //save list feeDetail
                val lstFeeDetail = lstDTO.map { dto ->
                    val registerServiceResponse = outpatientClient.findRegisterServiceById(dto.serviceId)
                    val registerService = registerServiceResponse.data

                    val mapped = modelMapper.map(registerService, RegisterServiceFeignResponse::class.java)
                    mapped.feeStatus = FeeStatus.PAID
                    mapped.feeId = hmsFee.id
                    lstRegisterService.add(mapped)
                    val feeItemIdCheck = when {
                        registerService?.comboId != null && registerService.isCombo == true -> registerService.comboId
                        else -> dto.serviceId
                    }

                    HmsFeeDetail().apply {
                        id = null
                        siteId = null //đợi phân quyền
                        feeId = hmsFee.id
                        deptOrderId = null //đợi phân quyền
                        empOrderId = null //đợi phân quyền
                        registerOrderNumber = registerService?.regNum
                        feeItemId = feeItemIdCheck
                        isCombo = registerService?.isCombo ?: false
                        comboId = registerService?.comboId
                        feeItemPriceType = registerService?.typePriceId
                        feeCurrencyId = null
                        feeCurrencyExcRate = null
                        quantity = dto.quantity?.toInt()
                        paymentContent = null //Nội dung thu lấy theo danh mục dùng chung: Payment_content
                        feePriceBase =
                            null //đơn giá doanh thu (đơn giá lý thuyết theo bảng giá hoặc theo gói ...): nếu is_combo =1: lấy đơn giá từ bảng giá gói
                        feePriceSub = null //Đơn giá hỗ trợ (đơn giá theo BHYT nếu có)
                        feePriceSubCash = null //Đơn giá hỗ trợ chi trả (Sau khi đã tính % hỗ trợ theo đầu thẻ)
                        feePriceCash = null //Đơn giá thanh toán = đơn giá doanh thu - đơn giá hỗ trợ chi trả
                        feeTotalRevenue =
                            null //Tiền theo doanh thu (thuần theo đơn giá doanh thu) = đơn giá doanh thu x số lượng
                        feeDiscount = dto.discount
                        feeTotalAmount = dto.costAfter
                        feeInsuranceAmount = null //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
                        feeTotalPaid =
                            null //tiền bệnh nhân phải thanh toán = tiền thực thu - Tiền được bảo lãnh viện phí
                        feePaid =
                            dto.costAfter //Tiền bệnh nhân đã thanh toán (Là số tiền thu ngân nhập trên giao diện hoặc do BN quét mã CK lưu xuống)
                        feeOutstandingAmount = null //Số tiền còn phải thanh toán
                        feeStatus = 1 //trạng thái xuất hóa đơn, 0: chưa - 1: đã
                        feeRefDoc =
                            null //tham chiếu: trường hợp dịch vụ bị hủy thì tham chiếu là id phiếu hủy, trường hợp là miễn giảm thì là id miễn giảm, trường hợp giảm xong hủy thì id cuối cùng là id hủy.
                        usageStatus = 0 //trạng thái thực hiện dịch vụ: 0: chưa thực hiện, 1 : Đã thực hiện
                    }
                }
                feeDetailRepository.saveAll(lstFeeDetail)
                outpatientClient.updateLstRegisterService(lstRegisterService)

            }

            return 1;
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu thanh toán theo hình thức dịch vụ: ", e)
            throw e
        }
    }

    fun getLstFee(registerId: Long): List<FeeResponse> {
        return feeRepository.findByRegisterId(registerId)
    }

    fun searchTransactionHistory(
        search: TransactionHistorySearchModel?,
        pageable: Pageable
    ): Page<FeeResponseSearchDataModel> {
        return feeRepository.searchTransactionHistory(search, pageable)
    }

    @Transactional
    fun cancelFee(feeId: Long?): Fee {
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
            val registerId = feeReturn?.registerId
            val patientId = feeReturn?.patientId
            if (registerId == null) {
                throw IllegalArgumentException("Không tồn tại hồ sơ khi hoàn phí với ID: $registerId")
            }

            if (patientId == null) {
                throw IllegalArgumentException("Không tồn tại bệnh nhan khi hoàn phí với ID: $patientId")
            }

            val fee = feeRepository.findByRegisterIdAndPid(registerId, patientId).orElseThrow {
                IllegalArgumentException("Không tìm thấy phiếu thu có hồ sơ và bệnh nhân với ID: $registerId pid: $patientId")
            }

            fee.feeRefundDate = LocalDate.now()
            fee.feeRefundTime = LocalDateTime.now()
            fee.feeRefundEmp = feeReturn.employeeId
            fee.feeRefund = feeReturn.feeReturn

            return feeRepository.save(fee)

        } catch (e: Exception) {
            logger.error("Lỗi khi cập nhật trạng thái phiếu thu khi hoàn phí: ", e)
            throw e
        }
    }

    fun getServiceComBoByPatientId(patientId: Long, pageable: Pageable): Page<RegisterServiceResponse> {
        return feeRepository.findServiceComboDetailByPId(patientId, pageable)
    }

    @Transactional
    fun saveFeeByCombo(dto: ServiceComBoCustomerRequest?): Long {
        try {
            val siteCode = "PT.AA"
            val tableName = "hms_fee"
            val code = hmsFeeGenerateSeqService.generateCodeByTableNameAndDate(siteCode, tableName)
            if (dto !== null) {
                val hmsFee = Fee().apply {
                    id = null
                    siteId = null  // đợi phân quyền để lấy tt
                    feeType = FeeType.G
                    feeNumber = code
                    pid = dto.patientId
                    registerId = null
                    registerNum = null
                    registerType = null
                    feeDate = LocalDate.now()
                    feeTime = LocalDateTime.now()
                    feeDept = null  // đợi phân quyền để lấy tt
                    feeEmp = null  // đợi phân quyền để lấy tt
                    feePaymentDate = LocalDate.now()
                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = null  // đợi phân quyền để lấy tt
                    feePaymentEmp = null   // đợi phân quyền để lấy tt
                    feePaymentTotal = dto.totalPayment
                    feePaymentVAT = BigDecimal.ZERO
                    feePayment = (dto.totalPayment ?: BigDecimal.ZERO) + (dto.discount ?: BigDecimal.ZERO)
                    feePaymentMethodId = dto.paymentMethodId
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
                    customerCardId = null
                    voucherId = null
                    feeDiscountId = null
                    feeDiscount = dto.discount
                    isInsurance = dto.isGuarantee ?: false
                    feeInsPayment = null
                    feeVnInsPay = null
                    feeCash = dto.patientPay
                    outstandingAmount = dto.remaining
                    shiftId = null
                    isMembercard = false
                    isVoucher = false
                    description = null
                }

                feeRepository.save(hmsFee)

                val feeDetail = HmsFeeDetail().apply {
                    id = null
                    siteId = null //đợi phân quyền
                    feeId = hmsFee.id
                    deptOrderId = null //đợi phân quyền
                    empOrderId = null //đợi phân quyền
                    registerOrderNumber = null
                    feeItemId = dto.serviceComboCustomerId
                    isCombo = true
                    comboId = dto.comboId
                    feeItemPriceType = null
                    feeCurrencyId = null
                    feeCurrencyExcRate = null
                    quantity = null
                    paymentContent = null //Nội dung thu lấy theo danh mục dùng chung: Payment_content
                    feePriceBase =
                        null //đơn giá doanh thu (đơn giá lý thuyết theo bảng giá hoặc theo gói ...): nếu is_combo =1: lấy đơn giá từ bảng giá gói
                    feePriceSub = null //Đơn giá hỗ trợ (đơn giá theo BHYT nếu có)
                    feePriceSubCash = null //Đơn giá hỗ trợ chi trả (Sau khi đã tính % hỗ trợ theo đầu thẻ)
                    feePriceCash = null //Đơn giá thanh toán = đơn giá doanh thu - đơn giá hỗ trợ chi trả
                    feeTotalRevenue =
                        null //Tiền theo doanh thu (thuần theo đơn giá doanh thu) = đơn giá doanh thu x số lượng
                    feeDiscount = dto.discount
                    feeTotalAmount = (dto.totalPayment ?: BigDecimal.ZERO) - (dto.discount ?: BigDecimal.ZERO)
                    feeInsuranceAmount = null //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
                    feeTotalPaid =
                        null //tiền bệnh nhân phải thanh toán = tiền thực thu - Tiền được bảo lãnh viện phí
                    feePaid =
                        dto.patientPay //Tiền bệnh nhân đã thanh toán (Là số tiền thu ngân nhập trên giao diện hoặc do BN quét mã CK lưu xuống)
                    feeOutstandingAmount = dto.remaining //Số tiền còn phải thanh toán
                    feeStatus = 1 //trạng thái xuất hóa đơn, 0: chưa - 1: đã
                    feeRefDoc =
                        null //tham chiếu: trường hợp dịch vụ bị hủy thì tham chiếu là id phiếu hủy, trường hợp là miễn giảm thì là id miễn giảm, trường hợp giảm xong hủy thì id cuối cùng là id hủy.
                    usageStatus = 0 //trạng thái thực hiện dịch vụ: 0: chưa thực hiện, 1 : Đã thực hiện
                }

                feeDetailRepository.save(feeDetail)
                var isPartially = true
                dto.remaining?.compareTo(BigDecimal.ZERO)?.let {
                    if (it < 0) {
                        isPartially = false
                    }
                }
                customerClient.updateServiceComboCustomer(dto.serviceComboCustomerId, isPartially)

            }

            return 1;
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu thanh toán theo gói: ", e)
            throw e
        }
    }

    fun getAllPaymentByPatientId(patientId: Long, pageable: Pageable): Page<PaymentDetailHistoriesProject> {
        return feeRepository.getAllPaymentByPatientId(patientId, pageable)
    }
}