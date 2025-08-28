package vn.vietlife.paymentservice.business.payment.service

import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.core.io.ClassPathResource
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.paymentservice.business.payment.constant.MEMBERCARD
import vn.vietlife.paymentservice.business.payment.constant.VOUCHER
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.dto.response.*
import vn.vietlife.paymentservice.business.payment.entity.*
import vn.vietlife.paymentservice.business.payment.repository.FeeDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeMethodRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.constant.FeeStatus
import vn.vietlife.utils.feign.CustomerClient
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.dto.request.ComboServiceCustomerUpdateUsageCountFeign
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import vn.vietlife.utils.feign.dto.response.feign.VoucherSerialFeignResponse
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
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
    private val membershipHistoryService: MembershipHistoryService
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
            val siteCode = "PT.AA"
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
                    feeEmp = requestUtils.getUserId()
//                    feePaymentDate = LocalDate.now()
//                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = request.feeModel?.feePaymentDept
                    feePaymentEmp = requestUtils.getUserId()
                    feePaymentTotal = request.feeModel?.moneyPay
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
                    customerCardId = discount?.takeIf { it.discountReasonCode == MEMBERCARD }?.discountRef
                    voucherId = discount?.takeIf { it.discountReasonCode == VOUCHER }?.discountRef
                    feeDiscountId = request.feeModel?.discountId
                    feeDiscount = (request.feeModel?.discount ?: BigDecimal.ZERO)
                    isInsurance = false
                    feeInsPayment = null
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
                    val lstRegisterServiceId = request.lstServiceModel
                        .mapNotNull { it.serviceId }
                        .toMutableList()

                    val lstFeeDetail = request.lstServiceModel.map { dto ->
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
                            siteId = requestUtils.getSiteId()
                            feeId = hmsFee.id
                            deptOrderId = request.feeModel?.feePaymentDept
                            empOrderId = requestUtils.getUserId()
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
                            feeTotalAmount = dto.costAfter
                            feeInsuranceAmount = null //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
                            feeTotalPaid = dto.costAfter //chưa có logic bảo lãnh -Tiền được bảo lãnh viện phí
                            feePaid = request.feeModel.patientPay
                            feeOutstandingAmount = (dto.costAfter ?: BigDecimal.ZERO)
                                .subtract(request.feeModel.patientPay ?: BigDecimal.ZERO)
                                .coerceAtLeast(BigDecimal.ZERO) //Số tiền còn phải thanh toán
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
                val patientId = request.feeModel?.patientId
                val registerId = request.feeModel?.registerId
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
            }

            return hmsFee;
        } catch (e: Exception) {
            logger.error("Lỗi khi tạo phiếu thanh toán theo hình thức dịch vụ: ", e)
            throw e
        }
    }

    fun getLstFee(registerId: UUID): List<FeeResponse> {
        return feeRepository.findByRegisterId(registerId)
    }

    fun searchTransactionHistory(
        search: TransactionHistorySearchModel?,
        pageable: Pageable
    ): Page<FeeResponseSearchDataModel> {
        return feeRepository.searchTransactionHistory(search, pageable)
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

    fun getServiceComBoCustomerDetail(serviceComboCustomerId: UUID, pageable: Pageable): Page<RegisterServiceResponse> {
        return feeRepository.getServiceComBoCustomerDetail(serviceComboCustomerId, pageable)
    }

    @Transactional
    fun saveFeeByCombo(request: FeeRequest?): Fee? {
        try {
            val siteCode = "PT.AA"
            val tableName = "fee"
            val code = hmsFeeGenerateSeqService.generateCodeByTableNameAndDate(siteCode, tableName)
            var hmsFee: Fee? = null
            if (request != null) {
                val serviceComboCustomerId = request.feeModel?.serviceComboCustomerId
                hmsFee = Fee().apply {
                    id = null
                    siteId = requestUtils.getSiteId()
                    feeType = FeeType.G
                    feeNumber = code
                    pid = request.feeModel?.patientId
                    feeDate = LocalDate.now()
                    feeTime = LocalDateTime.now()
                    feeDept = request.feeModel?.feePaymentDept
                    feeEmp = requestUtils.getUserId()
//                    feePaymentDate = LocalDate.now()
//                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = request.feeModel?.feePaymentDept
                    feePaymentEmp = requestUtils.getUserId()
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
                    customerCardId = null
                    voucherId = null
                    feeDiscountId = null
                    feeDiscount = request.lstServiceModel?.sumOf { it.discount ?: BigDecimal.ZERO }
                    isInsurance = false
                    feeInsPayment = null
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
                    paymentContent = "Thu phí chi phí khám chữa bệnh"
                }

                feeRepository.save(hmsFee)

                val feeDetail = HmsFeeDetail().apply {
                    id = null
                    siteId = requestUtils.getSiteId()
                    feeId = hmsFee.id
                    deptOrderId = request.feeModel?.feePaymentDept
                    empOrderId = requestUtils.getUserId()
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

//    fun exportInvoice(patientId: UUID, registerId: UUID?): ByteArray {
//        val siteId = requestUtils.getSiteId()
//
//        val interfaceDataPaymentGeneral = feeRepository.getDataPaymentGeneralExport(patientId, registerId, siteId)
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
//
//        val lstService = feeRepository.getServicePaid(paymentGeneralData.feeId)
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
//            "general.feeDate" to (paymentGeneralData.feeDate.format(dateFormatter) ?: ""),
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

    fun numberToVietnameseCurrency(amountStr: String?): String {
        val amount = try {
            amountStr?.toDouble()?.toLong() ?: return ""
        } catch (e: NumberFormatException) {
            return ""
        }

        if (amount == 0L) return "không đồng"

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

        var num = amount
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

        return parts.reversed().joinToString(" ").replace("\\s+".toRegex(), " ") + " đồng"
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

    fun exportTransactionHistory(feeId: UUID, registerId: UUID?, serviceComboCustomerId: UUID?): ByteArray {
        val siteId = requestUtils.getSiteId()

        val interfaceDataPaymentGeneral = feeRepository.getDataExportTransactionHistory(feeId)
        val paymentGeneralData = PaymentGeneralExportData(
            feeNumber = interfaceDataPaymentGeneral.feeNumber,
            feeId = interfaceDataPaymentGeneral.feeId,
            patientCode = interfaceDataPaymentGeneral.patientCode,
            registerCode = interfaceDataPaymentGeneral.registerCode,
            customerName = interfaceDataPaymentGeneral.customerName,
            gender = interfaceDataPaymentGeneral.gender,
            age = interfaceDataPaymentGeneral.age,
            fullAddress = interfaceDataPaymentGeneral.fullAddress,
            siteName = interfaceDataPaymentGeneral.siteName,
            siteAddress = interfaceDataPaymentGeneral.siteAddress,
            sitePhone = interfaceDataPaymentGeneral.sitePhone,
            siteEmail = interfaceDataPaymentGeneral.siteEmail,
            siteFax = interfaceDataPaymentGeneral.siteFax,
            feePaymentTotal = interfaceDataPaymentGeneral.feePaymentTotal,
            feePayment = interfaceDataPaymentGeneral.feePayment,
            patientPay = interfaceDataPaymentGeneral.patientPay,
            patientLeftover = interfaceDataPaymentGeneral.patientLeftover,
            feeDate = LocalDate.now()
        )
        val lstService: List<FeeDetailExportResInterface>
        if (registerId != null) {
            lstService = feeRepository.getServiceInRegister(feeId, registerId)
        } else lstService = feeRepository.getServiceInServiceComboCustomer(serviceComboCustomerId)

        val groupedList = lstService
            .groupBy { it.serviceGroupId to it.serviceGroupName }
            .map { (group, items) ->
                FeeDetailExportGroupRes(
                    serviceGroupName = group.second ?: "Khác",
                    details = items.map { service ->
                        FeeDetailExportResponse(
                            stt = null,
                            sName = service.serviceName,
                            pri = service.price ?: BigDecimal.ZERO,
                            tity = service.quantity ?: 0,
                            money = service.intoMoney ?: BigDecimal.ZERO,
                            note = service.note ?: ""
                        )
                    }
                )
            }

        val resource = ClassPathResource("template/Hoadonthutien.xlsx")
        val workbook = XSSFWorkbook(resource.inputStream)
        val sheet = workbook.getSheetAt(0)
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        // Map dữ liệu chung
        val dataMap = mapOf(
            "general.feeNumber" to (paymentGeneralData.feeNumber ?: ""),
            "general.patientCode" to (paymentGeneralData.patientCode ?: ""),
            "general.registerCode" to (paymentGeneralData.registerCode ?: ""),
            "general.customerName" to (paymentGeneralData.customerName ?: ""),
            "general.gender" to (paymentGeneralData.gender ?: ""),
            "general.age" to (paymentGeneralData.age?.toString() ?: ""),
            "general.fullAddress" to (paymentGeneralData.fullAddress ?: ""),
            "general.siteName" to (paymentGeneralData.siteName ?: ""),
            "general.siteAddress" to (paymentGeneralData.siteAddress ?: ""),
            "general.sitePhone" to (paymentGeneralData.sitePhone ?: ""),
            "general.siteEmail" to (paymentGeneralData.siteEmail ?: ""),
            "general.feePaymentTotal" to (paymentGeneralData.feePaymentTotal?.toString() ?: ""),
            "general.feePaymentTotalDoc" to (numberToVietnameseCurrency(paymentGeneralData.feePaymentTotal) ?: ""),
            "general.feeDate" to (paymentGeneralData.feeDate.format(dateFormatter) ?: ""),
            "general.patientPay" to (paymentGeneralData.patientPay?.toString() ?: ""),
            "general.patientLeftover" to (paymentGeneralData.patientLeftover?.toString() ?: "")
        )

        // Replace các placeholder chung {{general.xxx}}
        for (row in sheet) {
            for (cell in row) {
                if (cell.cellType == CellType.STRING) {
                    val value = cell.stringCellValue
                    var newVal = value
                    dataMap.forEach { (k, v) ->
                        if (newVal.contains("{{$k}}")) {
                            newVal = newVal.replace("{{$k}}", v)
                        }
                    }
                    if (newVal != value) {
                        cell.setCellValue(newVal)

                        if (value.contains("{{general.siteName}}")) {
                            val existingStyle = cell.cellStyle as? XSSFCellStyle
                            if (existingStyle != null) {
                                val boldStyle = workbook.createCellStyle() as XSSFCellStyle
                                boldStyle.cloneStyleFrom(existingStyle)
                                val boldFont = workbook.createFont()
                                boldFont.bold = true
                                boldStyle.setFont(boldFont)
                                cell.cellStyle = boldStyle
                            }
                        }
                    }
                }
            }
        }

        // --- Sửa phần render bảng dữ liệu ---
        var groupTemplateRowIndex = -1
        var detailTemplateRowIndex = -1

        for ((i, row) in sheet.withIndex()) {
            for (cell in row) {
                if (cell.cellType == CellType.STRING) {
                    val cellValue = cell.stringCellValue
                    if (cellValue.contains("{{groupServiceName}}")) {
                        groupTemplateRowIndex = i
                    }
                    if (cellValue.contains("{{sName}}")) {
                        detailTemplateRowIndex = i
                    }
                }
            }
        }

        if (groupTemplateRowIndex == -1 || detailTemplateRowIndex == -1) {
            val outputStream = ByteArrayOutputStream()
            workbook.write(outputStream)
            workbook.close()
            return outputStream.toByteArray()
        }

        val groupTemplateRow = sheet.getRow(groupTemplateRowIndex)
        val detailTemplateRow = sheet.getRow(detailTemplateRowIndex)

        val groupRowStyles = groupTemplateRow.map { it.cellStyle as? XSSFCellStyle }
        val detailRowStyles = detailTemplateRow.map { it.cellStyle as? XSSFCellStyle }

        var currentRowIndex = groupTemplateRowIndex
        var sttCounter = 1

        val numGroupRows = groupedList.size
        val numDetailRows = groupedList.sumOf { it.details.size }
        val totalNewRows = numGroupRows + numDetailRows

        // Dịch chuyển các dòng bên dưới để tạo chỗ trống
        // +2 là để tính cả 2 dòng template group và detail
        if (totalNewRows > 2) {
            sheet.shiftRows(groupTemplateRowIndex + 2, sheet.lastRowNum, totalNewRows - 2)
        }

        groupedList.forEachIndexed { groupIndex, group ->
            val groupRow = sheet.createRow(currentRowIndex)
            groupRowStyles.forEachIndexed { colIndex, style ->
                val cell = groupRow.createCell(colIndex)
                style?.let { cell.cellStyle = it }
            }
            val groupCell = groupRow.getCell(0) ?: groupRow.createCell(0)
            groupCell.setCellValue("Nhóm dịch vụ: ${group.serviceGroupName}")

            val lastCellNum = groupRow.lastCellNum.toInt()
            if (lastCellNum > 1 && currentRowIndex > groupTemplateRowIndex) {
                val cellRangeAddress = CellRangeAddress(currentRowIndex, currentRowIndex, 0, lastCellNum - 1)
                sheet.addMergedRegion(cellRangeAddress)
            }

            currentRowIndex++

            group.details.forEach { item ->
                val detailRow = sheet.createRow(currentRowIndex)
                detailRowStyles.forEachIndexed { colIndex, style ->
                    val cell = detailRow.createCell(colIndex)
                    style?.let { cell.cellStyle = it }
                }

                (detailRow.getCell(0) ?: detailRow.createCell(0)).setCellValue(sttCounter.toString())
                (detailRow.getCell(1) ?: detailRow.createCell(1)).setCellValue(item.sName)
                (detailRow.getCell(2) ?: detailRow.createCell(2)).setCellValue(item.pri.toString())
                (detailRow.getCell(3) ?: detailRow.createCell(3)).setCellValue(item.tity.toString())
                (detailRow.getCell(4) ?: detailRow.createCell(4)).setCellValue(item.money.toString())
                (detailRow.getCell(5) ?: detailRow.createCell(5)).setCellValue(item.note)

                sttCounter++
                currentRowIndex++
            }
        }

        val outputStream = ByteArrayOutputStream()
        workbook.write(outputStream)
        workbook.close()
        return outputStream.toByteArray()
    }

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


}