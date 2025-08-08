package vn.vietlife.paymentservice.business.payment.service

import com.deepoove.poi.XWPFTemplate
import com.deepoove.poi.data.RowRenderData
import com.deepoove.poi.data.Rows
import com.deepoove.poi.data.TableRenderData
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy
import com.deepoove.poi.policy.TableRenderPolicy
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.VerticalAlignment
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.apache.poi.xwpf.usermodel.XWPFTable
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.core.io.ClassPathResource
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.dto.response.*
import vn.vietlife.paymentservice.business.payment.entity.Fee
import vn.vietlife.paymentservice.business.payment.entity.FeeType
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDetail
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeReturn
import vn.vietlife.paymentservice.business.payment.repository.FeeDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountRepository
import vn.vietlife.paymentservice.business.payment.repository.FeeRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.constant.FeeStatus
import vn.vietlife.utils.feign.CustomerClient
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import vn.vietlife.`word-utils`.StringUtils
import vn.vietlife.`word-utils`.WordUtils
import java.io.ByteArrayOutputStream
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.math.BigDecimal
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.LocalDateTime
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
    fun saveFee(request: FeeRequest?): Long {
        try {
            val siteCode = "PT.AA"
            val tableName = "hms_fee"
            val code = hmsFeeGenerateSeqService.generateCodeByTableNameAndDate(siteCode, tableName)
            if (request != null) {
                val register = request.feeModel?.registerId?.let { feeRepository.findRegisterById(it) }
                val discount =
                    request.feeModel?.discountId?.let { feeDiscountRepository.getDiscountRefByDiscountId(it) }
                val hmsFee = Fee().apply {
                    id = null
                    siteId = requestUtils.getSiteId()
                    feeType = when (request.feeModel?.revenueType) {
                        "Thu phí dịch vụ" -> FeeType.T
                        "Thu gói" -> FeeType.G
                        else -> FeeType.T
                    }
                    feeNumber = code
                    pid = request.feeModel?.patientId
                    registerId = request.feeModel?.registerId
                    registerNum = register?.code
                    registerType = register?.registerType
                    feeDate = LocalDate.now()
                    feeTime = LocalDateTime.now()
                    feeDept = null  // đợi phân quyền để lấy tt
                    feeEmp = requestUtils.getUserId()
                    feePaymentDate = LocalDate.now()
                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = null  // đợi phân quyền để lấy tt
                    feePaymentEmp = null   // đợi phân quyền để lấy tt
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
                    customerCardId = discount?.takeIf { it.discountReason == 1 }?.discountRef
                    voucherId = discount?.takeIf { it.discountReason == 2 }?.discountRef
                    feeDiscountId = request.feeModel?.discountId
                    feeDiscount = (request.feeModel?.discount ?: BigDecimal.ZERO)
                    isInsurance = false
                    feeInsPayment = null
                    feeVnInsPay = null
                    feeCash = request.feeModel?.patientPay
                    outstandingAmount = request.feeModel?.remaining
                    shiftId = null
                    isMembercard = discount?.let { it.discountReason == 1 } ?: false
                    isVoucher = discount?.let { it.discountReason == 2 } ?: false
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
                            deptOrderId = null //đợi phân quyền
                            empOrderId = null //đợi phân quyền
                            registerOrderNumber = registerService?.regNum
                            feeItemId = feeItemIdCheck
                            isCombo = request.feeModel?.isCombo!!
                            comboId = if (request.feeModel.isCombo) registerService?.comboId else null
                            feeItemPriceType = registerService?.typePriceId
                            feeCurrencyId = null
                            feeCurrencyExcRate = null
                            quantity = dto.quantity?.toInt()
                            feePriceBase = dto.price
                            feePriceSub = null //Đơn giá hỗ trợ (đơn giá theo BHYT nếu có)
                            feePriceSubCash = null //Đơn giá hỗ trợ chi trả (Sau khi đã tính % hỗ trợ theo đầu thẻ)
                            feePriceCash = null //Đơn giá thanh toán = đơn giá doanh thu - đơn giá hỗ trợ chi trả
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
                            feeStatus = 1 //trạng thái xuất hóa đơn, 0: chưa - 1: đã
                            feeRefDoc =
                                request.feeModel.discountId //tham chiếu: trường hợp dịch vụ bị hủy thì tham chiếu là id phiếu hủy, trường hợp là miễn giảm thì là id miễn giảm, trường hợp giảm xong hủy thì id cuối cùng là id hủy.
                            usageStatus = 0 //trạng thái thực hiện dịch vụ: 0: chưa thực hiện, 1 : Đã thực hiện
                        }
                    }
                    feeDetailRepository.saveAll(lstFeeDetail)
                    outpatientClient.updateLstRegisterService(lstRegisterService)
                }

                request.feeModel?.discountId?.let { discountId ->
                    val discountItem = feeDiscountRepository.findById(discountId).orElse(null)
                    if (discountItem != null) {
                        discountItem.payId = hmsFee.id
                        feeDiscountRepository.save(discountItem)
                    }
                }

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

    fun getServiceComBoCustomerDetail(patientId: Long, pageable: Pageable): Page<RegisterServiceResponse> {
        return feeRepository.getServiceComBoCustomerDetail(patientId, pageable)
    }

    @Transactional
    fun saveFeeByCombo(request: FeeRequest?): Long {
        try {
            val siteCode = "PT.AA"
            val tableName = "hms_fee"
            val code = hmsFeeGenerateSeqService.generateCodeByTableNameAndDate(siteCode, tableName)
            if (request != null) {
                val serviceComboCustomerId = request.lstServiceModel?.get(0)?.serviceId
                val hmsFee = Fee().apply {
                    id = null
                    siteId = requestUtils.getSiteId()
                    feeType = FeeType.G
                    feeNumber = code
                    pid = request.feeModel?.patientId
                    feeDate = LocalDate.now()
                    feeTime = LocalDateTime.now()
                    feeDept = null  // đợi phân quyền để lấy tt
                    feeEmp = requestUtils.getUserId()
                    feePaymentDate = LocalDate.now()
                    feePaymentTime = LocalDateTime.now()
                    feePaymentDept = null  // đợi phân quyền để lấy tt
                    feePaymentEmp = requestUtils.getUserId()
                    feePaymentTotal = request.lstServiceModel?.sumOf { it.costAfter ?: BigDecimal.ZERO }
                    feePaymentVAT = null
                    feePayment = request.lstServiceModel?.sumOf {
                        it.costAfter ?: BigDecimal.ZERO
                    } //đợi có logic VAT, bảo hiểm, bảo lãnh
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
                    feeCash = null
                    outstandingAmount = null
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
                    deptOrderId = null //đợi phân quyền
                    empOrderId = null //đợi phân quyền
                    registerOrderNumber = null
                    feeItemId = serviceComboCustomerId
                    isCombo = true
                    comboId = request.feeModel?.comboId
                    feeItemPriceType = null
                    feeCurrencyId = null
                    feeCurrencyExcRate = null
                    quantity = null
                    feePriceBase =
                        null //đơn giá doanh thu (đơn giá lý thuyết theo bảng giá hoặc theo gói ...): nếu is_combo =1: lấy đơn giá từ bảng giá gói
                    feePriceSub = null //Đơn giá hỗ trợ (đơn giá theo BHYT nếu có)
                    feePriceSubCash = null //Đơn giá hỗ trợ chi trả (Sau khi đã tính % hỗ trợ theo đầu thẻ)
                    feePriceCash = null //Đơn giá thanh toán = đơn giá doanh thu - đơn giá hỗ trợ chi trả
                    feeTotalRevenue =
                        null //Tiền theo doanh thu (thuần theo đơn giá doanh thu) = đơn giá doanh thu x số lượng
                    feeDiscount = null
                    feeTotalAmount = null
                    feeInsuranceAmount = null //Tiền được bảo lãnh viện phí (Bảo hiểm tư nhân)
                    feeTotalPaid =
                        request.feeModel?.moneyPay //tiền bệnh nhân phải thanh toán = tiền thực thu - Tiền được bảo lãnh viện phí
                    feePaid =
                        request.feeModel?.patientPay //Tiền bệnh nhân đã thanh toán (Là số tiền thu ngân nhập trên giao diện hoặc do BN quét mã CK lưu xuống)
                    feeOutstandingAmount = request.feeModel?.remaining //Số tiền còn phải thanh toán
                    feeStatus = 1 //trạng thái xuất hóa đơn, 0: chưa - 1: đã
                    feeRefDoc =
                        null //tham chiếu: trường hợp dịch vụ bị hủy thì tham chiếu là id phiếu hủy, trường hợp là miễn giảm thì là id miễn giảm, trường hợp giảm xong hủy thì id cuối cùng là id hủy.
                    usageStatus = 0 //trạng thái thực hiện dịch vụ: 0: chưa thực hiện, 1 : Đã thực hiện
                }

                feeDetailRepository.save(feeDetail)
//                var isPartially = true
//                request.feeModel?.remaining?.compareTo(BigDecimal.ZERO)?.let {
//                    if (it == 0) {
//                        isPartially = false
//                    }
//                }
                customerClient.updateServiceComboCustomer(serviceComboCustomerId)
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

//    fun exportInvoiceWord(patientId: Long, registerId: Long?): ByteArray {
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
//        )
//
//        val lstService = feeRepository.getServicePaid(paymentGeneralData.feeId)
//
//        // Tạo cấu trúc dữ liệu cho nested loop
////        val groupedList = lstService
////            .groupBy { it.serviceGroupId to it.serviceGroupName }
////            .map { (group, items) ->
////                FeeDetailExportGroupRes(
////                    serviceGroupName = group.second,
////                    details = items.mapIndexed { index, service ->
////                        FeeDetailExportResponse(
////                            stt = index + 1,
////                            sName = service.serviceName,
////                            pri = service.price ?: BigDecimal.ZERO,
////                            tity = service.quantity ?: 0,
////                            money = service.intoMoney ?: BigDecimal.ZERO,
////                            note = service.note ?: ""
////                        )
////                    }
////                )
////            }
//
//        val groupedList = lstService.map { items ->
//            FeeDetailExportResponse(
//                stt = 1,
//                sName = items.serviceName,
//                pri = items.price ?: BigDecimal.ZERO,
//                tity = items.quantity ?: 0,
//                money = items.intoMoney ?: BigDecimal.ZERO,
//                note = items.note ?: ""
//            )
//        }
//
//        val templatePath = "Hoadonthutien.docx"
//        val data: MutableMap<String, Any?> = HashMap()
//
//        // Thêm thông tin chung
//        data["general"] = paymentGeneralData
//
//        // Thêm danh sách nhóm dịch vụ (cho vòng lặp ngoài)
//        data["d"] = groupedList
//
//        // Cấu hình render policy cho nested table
//        val renderPolicies = mapOf(
//            arrayOf("d") to LoopRowTableRenderPolicy(),
////            arrayOf("d.details") to LoopRowTableRenderPolicy()
//        )
//
//        println("Grouped data:")
////        groupedList.forEach { group ->
////            println("Group: ${group.serviceGroupName}")
////            group.details.forEach { detail ->
////                println("  ${detail.stt} | ${detail.sName} | ${detail.pri} | ${detail.tity} | ${detail.money} | ${detail.note}")
////            }
////        }
//
//        return WordUtils.exportWord(templatePath, data, renderPolicies)
//    }


    fun exportInvoice(patientId: Long, registerId: Long?): ByteArray {
        val siteId = requestUtils.getSiteId()

        val interfaceDataPaymentGeneral = feeRepository.getDataPaymentGeneralExport(patientId, registerId, siteId)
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
        )

        val lstService = feeRepository.getServicePaid(paymentGeneralData.feeId)

        val groupedList = lstService
            .groupBy { it.serviceGroupId to it.serviceGroupName }
            .map { (group, items) ->
                FeeDetailExportGroupRes(
                    serviceGroupName = group.second ?: "Khác",
                    details = items.mapIndexed { index, service ->
                        FeeDetailExportResponse(
                            stt = index + 1,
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
        resource.inputStream.use { inputStream ->
            val workbook = XSSFWorkbook(inputStream)
            val sheet = workbook.getSheet("Invoice") ?: workbook.getSheetAt(0)

            var rowIndex = 10

            // Style
            val styleCurrency = workbook.createCellStyle().apply {
                dataFormat = workbook.createDataFormat().getFormat("#,##0")
            }
            val styleNumber = workbook.createCellStyle().apply {
                dataFormat = workbook.createDataFormat().getFormat("#,##0")
            }

            // Ghi thông tin chung
            sheet.getRow(3)?.getCell(1)?.setCellValue(paymentGeneralData.patientCode)
            sheet.getRow(4)?.getCell(1)?.setCellValue(paymentGeneralData.customerName)
            sheet.getRow(5)?.getCell(1)?.setCellValue(paymentGeneralData.siteName)
            sheet.getRow(6)?.getCell(1)?.setCellValue(paymentGeneralData.siteAddress)

            // Ghi theo nhóm
            groupedList.forEach { group ->
                val groupRow = sheet.createRow(rowIndex++)
                groupRow.createCell(0).setCellValue("Nhóm dịch vụ: ${group.serviceGroupName}")

                group.details.forEach { item ->
                    val row = sheet.createRow(rowIndex++)
                    row.createCell(0).setCellValue(item.stt.toString())
                    row.createCell(1).setCellValue(item.sName)
                    row.createCell(2).setCellValue(item.pri.toString())
                    row.createCell(3).setCellValue(item.tity.toString())
                    row.createCell(4).setCellValue(item.money.toString())
                    row.createCell(5).setCellValue(item.note)
                }

                rowIndex++
            }

//            // Tổng tiền
//            val summaryRowIndex = rowIndex + 2
//            val totalRow = sheet.createRow(summaryRowIndex)
//            totalRow.createCell(3).setCellValue("Tổng tiền:")
//            totalRow.createCell(4).setCellValue(paymentGeneralData.feePaymentTotal.toDouble()).also {
//                it.cellStyle = styleCurrency
//            }

            // Auto resize
            for (i in 0..5) {
                sheet.autoSizeColumn(i)
            }

            val outputStream = ByteArrayOutputStream()
            workbook.use { it.write(outputStream) }
            return outputStream.toByteArray()
        }
    }

}