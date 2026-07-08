package vn.vietlife.reportservice.payment.service

import org.springframework.transaction.annotation.Transactional
import net.sf.jasperreports.engine.JRParameter
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter
import net.sf.jasperreports.export.SimpleExporterInput
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration
import net.sf.jasperreports.pdf.JRPdfExporter
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeCashOtherType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.payment.FeeTypeExpense
import vn.vietlife.reportservice.constant.*
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.payment.dto.*
import vn.vietlife.reportservice.payment.dto.request.SearchPaymentDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchPromotionProgramReportRequest
import vn.vietlife.reportservice.payment.dto.request.SearchReceiptDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchServiceRevenueDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchUnearnedRevenueRequest
import vn.vietlife.reportservice.payment.repository.PaymentRepository
import vn.vietlife.reportservice.utils.CodeGenerator
import vn.vietlife.reportservice.utils.ReportUtils
import vn.vietlife.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.datetime.DateTimeUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.dto.response.CategoryFeignResponseDTO
import vn.vietlife.utils.payload.FeignResponse
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val requestUtils: RequestUtils,
    private val categoryReportService: CategoryReportService,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,
    private val adminClient: AdminClient,
) {

    fun printDiscount(discountId: UUID): ByteArray {
        val discountItem = paymentRepository.getDataPrintDiscount(discountId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/discount_template.jrxml")
            ?: throw RuntimeException("Không tìm thấy file discount_template.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeDiscountTime = discountItem.feeDiscountTime?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any?>(
            "siteName" to discountItem.siteName.toString(),
            "siteAddress" to discountItem.siteAddress.toString(),
            "sitePhone" to discountItem.sitePhone.toString(),
            "siteEmail" to discountItem.siteEmail.toString(),
            "discountNo" to discountItem.discountNo.toString(),
            "customerCode" to discountItem.customerCode.toString(),
            "registerCode" to discountItem.registerCode.toString(),
            "customerName" to discountItem.customerName.toString(),
            "gender" to discountItem.gender.toString(),
            "age" to discountItem.age.toString(),
            "fullAddress" to discountItem.fullAddress.toString(),
            "feeDiscountTime" to feeDiscountTime,
            "discountTotal" to formatCurrency(discountItem.discountTotal),
            "discountTotalDoc" to numberToVietnameseCurrency(discountItem.discountTotal),
            "discountReason" to discountItem.discountReason.toString(),
            "createdBy" to discountItem.createdBy.toString(),
            "logo" to categoryReportService.getLogo(),
            "REGISTER_CODE" to (discountItem.registerCode ?: ""),
        )

        params.putAll(categoryReportService.headerParams())

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        System.setProperty("net.sf.jasperreports.awt.ignore.missing.font", "true")
        System.setProperty("net.sf.jasperreports.default.font.name", "DejaVu Sans")
        System.setProperty("net.sf.jasperreports.default.pdf.embedded", "true")
        params["net.sf.jasperreports.export.character.encoding"] = "UTF-8"

        val dataSource = JRBeanCollectionDataSource(null)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource
        )

        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun printFeeAdvance(feeAdvanceId: UUID): ByteArray {
        val feeAdvanceItem = paymentRepository.getDataPrintFeeAdvance(feeAdvanceId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/advance.jrxml")
            ?: throw RuntimeException("Không tìm thấy file advance.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeAdvanceTime = feeAdvanceItem.feeAdvanceTime?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any?>(
            "siteName" to feeAdvanceItem.siteName.toString(),
            "siteAddress" to feeAdvanceItem.siteAddress.toString(),
            "sitePhone" to feeAdvanceItem.sitePhone.toString(),
            "siteEmail" to feeAdvanceItem.siteEmail.toString(),
            "advanceNo" to feeAdvanceItem.advanceNo.toString(),
            "customerCode" to feeAdvanceItem.customerCode.toString(),
            "registerCode" to feeAdvanceItem.registerCode.toString(),
            "customerName" to feeAdvanceItem.customerName.toString(),
            "gender" to feeAdvanceItem.gender.toString(),
            "age" to feeAdvanceItem.age.toString(),
            "fullAddress" to feeAdvanceItem.fullAddress.toString(),
            "feeAdvanceTime" to feeAdvanceTime,
            "feeAdvance" to formatCurrency(feeAdvanceItem.feeAdvance),
            "feeAdvanceDoc" to numberToVietnameseCurrency(feeAdvanceItem.feeAdvance),
            "logo" to categoryReportService.getLogo(),
            "REGISTER_CODE" to (feeAdvanceItem.registerCode ?: ""),
        )

        params.putAll(categoryReportService.headerParams())

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val dataSource = JRBeanCollectionDataSource(null)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource
        )

        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun printFee(
        feeId: UUID, registerId: UUID?,
        serviceComboCustomerId: UUID?
    ): ByteArray {
        val feeItem = paymentRepository.getDataPrintFee(feeId)
        val lstService = if (registerId != null) {
            paymentRepository.getLstFeeDetailByRegisterId(feeId, registerId)
        } else {
            paymentRepository.getFeeDetailByServiceComboCustomerId(serviceComboCustomerId)
        }

        val lstFeeMethod = paymentRepository.findAllFeeMethodByFeeId(feeId)

        val amountCash = lstFeeMethod
            ?.find { it.code == CATEGORY_CODE_01 && it.groupCategoryCode == GROUP_CATEGORY_CODE_PAYMENT_METHOD }
            ?.amountForPaymentMethod ?: BigDecimal.ZERO

        val amountTransfer = lstFeeMethod
            ?.find { it.code == CATEGORY_CODE_02 && it.groupCategoryCode == GROUP_CATEGORY_CODE_PAYMENT_METHOD }
            ?.amountForPaymentMethod ?: BigDecimal.ZERO

        val sortedServices = lstService.sortedBy { it.serviceGroupId }
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/fee.jrxml")
            ?: throw RuntimeException("Không tìm thấy file fee.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeDate = feeItem.feeDate?.format(dateFormatter) ?: ""

        //ktra xem hồ sơ đã từng hủy thanh toán chưa để render thêm thông tin
        val currentDateTime = LocalDateTime.now()
        val feePrint = currentDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        val countFeeCancelOfRegister = paymentRepository.getCountFeeCancelOfRegister(registerId)

        val params = hashMapOf<String, Any?>(
            "siteName" to (feeItem.siteName ?: ""),
            "siteAddress" to (feeItem.siteAddress ?: ""),
            "sitePhone" to (feeItem.sitePhone ?: ""),
            "siteEmail" to (feeItem.siteEmail ?: ""),
            "feeNumber" to (feeItem.feeNumber ?: ""),
            "customerCode" to (feeItem.customerCode ?: ""),
            "registerCode" to (feeItem.registerCode ?: ""),
            "customerName" to (feeItem.customerName ?: ""),
            "gender" to (feeItem.gender ?: ""),
            "age" to (feeItem.age ?: ""),
            "fullAddress" to (feeItem.fullAddress ?: ""),
            "feePaymentTotal" to formatCurrency(feeItem.feePaymentTotal),
            "feePayment" to formatCurrency(feeItem.feePayment),
            "patientPay" to formatCurrency(feeItem.patientPay),
            "patientLeftover" to formatCurrency(feeItem.patientLeftover),
            "feeDate" to feeDate,
            "feePaymentDoc" to numberToVietnameseCurrency(feeItem.feePayment),
            "feeDiscount" to formatCurrency(feeItem.feeDiscount),
            // BỎ "lstService" khỏi params
            "logo" to categoryReportService.getLogo(),
            "REGISTER_CODE" to (feeItem.registerCode ?: ""),
            "feePrint" to (feePrint ?: ""),
            "countFeeCancelOfRegister" to (countFeeCancelOfRegister),
            "amountCash" to formatCurrency(amountCash),
            "amountTransfer" to formatCurrency(amountTransfer),
        )

        params.putAll(categoryReportService.headerParams())

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        System.setProperty("net.sf.jasperreports.awt.ignore.missing.font", "true")
        System.setProperty("net.sf.jasperreports.default.font.name", "DejaVu Sans")
        System.setProperty("net.sf.jasperreports.default.pdf.embedded", "true")
        params["net.sf.jasperreports.export.character.encoding"] = "UTF-8"

        // SỬ DỤNG sortedServices LÀM DATASOURCE
        val dataSource = JRBeanCollectionDataSource(sortedServices)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource  // THAY VÌ JREmptyDataSource()
        )

        val outputStream = ByteArrayOutputStream()
        val pdfExporter = JRPdfExporter()
        pdfExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        pdfExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))
        pdfExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun printFeeReturn(feeReturnId: UUID): ByteArray {
        val feeReturnItem = paymentRepository.getDataPrintFeeReturn(feeReturnId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/return.jrxml")
            ?: throw RuntimeException("Không tìm thấy file return.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeReturnTime = feeReturnItem.feeReturnTime?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any?>(
            "siteName" to feeReturnItem.siteName.toString(),
            "siteAddress" to feeReturnItem.siteAddress.toString(),
            "sitePhone" to feeReturnItem.sitePhone.toString(),
            "siteEmail" to feeReturnItem.siteEmail.toString(),
            "returnNo" to feeReturnItem.returnNo.toString(),
            "customerCode" to feeReturnItem.customerCode.toString(),
            "registerCode" to feeReturnItem.registerCode.toString(),
            "customerName" to feeReturnItem.customerName.toString(),
            "gender" to feeReturnItem.gender.toString(),
            "age" to feeReturnItem.age.toString(),
            "feeReturnTime" to feeReturnTime,
            "feeReturn" to formatCurrency(feeReturnItem.feeReturn),
            "feeReturnDoc" to numberToVietnameseCurrency(feeReturnItem.feeReturn),
            "logo" to categoryReportService.getLogo(),
            "REGISTER_CODE" to (feeReturnItem.registerCode ?: ""),
        )

        params.putAll(categoryReportService.headerParams())

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val dataSource = JRBeanCollectionDataSource(null)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource
        )

        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun printFeeCashOther(feeCashOtherId: UUID): ByteArray {
        val item = paymentRepository.getDataPrintFeeCashOther(feeCashOtherId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/cash_other.jrxml")
            ?: throw RuntimeException("Không tìm thấy file cash_other.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val params = hashMapOf<String, Any?>(
            "siteName" to item.siteName.toString(),
            "siteAddress" to item.siteAddress.toString(),
            "sitePhone" to item.sitePhone.toString(),
            "siteEmail" to item.siteEmail.toString(),
            "date" to item.date.toString(),
            "payerName" to item.payerName.toString(),
            "code" to item.code.toString(),
            "fullAddress" to item.fullAddress.toString(),
            "reason" to item.reason.toString(),
            "total" to formatCurrency(item.total),
            "totalDoc" to numberToVietnameseCurrency(item.total),
            "logo" to categoryReportService.getLogo()
        )

        params.putAll(categoryReportService.headerParams())

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val dataSource = JRBeanCollectionDataSource(null)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource
        )

        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun printFeeExpense(feeExpenseId: UUID): ByteArray {
        val item = paymentRepository.getDataPrintFeeExpense(feeExpenseId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/expense.jrxml")
            ?: throw RuntimeException("Không tìm thấy file expense.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val params = hashMapOf<String, Any?>(
            "siteName" to item.siteName.toString(),
            "siteAddress" to item.siteAddress.toString(),
            "sitePhone" to item.sitePhone.toString(),
            "siteEmail" to item.siteEmail.toString(),
            "date" to item.date.toString(),
            "receivedName" to item.receivedName.toString(),
            "code" to item.code.toString(),
            "fullAddress" to item.fullAddress.toString(),
            "reason" to item.reason.toString(),
            "total" to formatCurrency(item.total),
            "totalDoc" to numberToVietnameseCurrency(item.total),
            "logo" to categoryReportService.getLogo()
        )

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val dataSource = JRBeanCollectionDataSource(null)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource
        )

        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun printFeeStatement(registerId: UUID): ByteArray {
        val item = paymentRepository.getDataGeneralRegister(registerId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/fee_statement.jrxml")
            ?: throw RuntimeException("Không tìm thấy file fee_statement.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val params = hashMapOf<String, Any?>(
            "siteName" to (item.siteName ?: ""),
            "siteAddress" to (item.siteAddress ?: ""),
            "sitePhone" to (item.sitePhone ?: ""),
            "siteEmail" to (item.siteEmail ?: ""),
            "customerCode" to (item.customerCode ?: ""),
            "registerCode" to (item.registerCode ?: ""),
            "customerName" to (item.customerName ?: ""),
            "dateOfBirth" to (item.dateOfBirth ?: ""),
            "age" to (item.age ?: ""),
            "gender" to (item.gender ?: ""),
            "phoneNumber" to (item.phoneNumber ?: ""),
            "fullAddress" to (item.fullAddress ?: ""),
            "registerDate" to (item.registerDate ?: ""),
            "preliminaryDiagnosis" to (item.preliminaryDiagnosis ?: ""),
            "treatmentConclusion" to (item.treatmentConclusion ?: ""),
            "feePaymentTotal" to formatCurrency(item.feePaymentTotal),
            "feeDiscount" to formatCurrency(item.feeDiscount),
            "feePayment" to formatCurrency(item.feePayment),
            "feePaymentDoc" to numberToVietnameseCurrency(item.feePayment),
            "REGISTER_CODE" to (item.registerCode ?: ""),
        )

        params.putAll(categoryReportService.headerParams())

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val feeDetails = paymentRepository.getFeeDetailsByRegisterId(registerId)

        ReportUtils.checkReportDataNotEmpty(ReportType.FEE_STATEMENT, feeDetails)

        val dataSource = JRBeanCollectionDataSource(feeDetails)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource,
        )

        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportReportBC011TongThu(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?): ByteArray {
        val fromDateTime = fromDate?.atStartOfDay()
        val toDateTime = toDate?.plusDays(1)?.atStartOfDay()?.minusSeconds(1)

        val lstDataReport = paymentRepository.getDataBC011TongThu(siteId, fromDate, toDate)
        val siteName = paymentRepository.getSiteName(siteId)

        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/BC01.1.TONG_THU.jrxml")
            ?: throw RuntimeException("Không tìm thấy file BC01.1.TONG_THU.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val fromDateStr = fromDate?.format(dateFormatter) ?: ""
        val toDateStr = toDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to siteName,
            "fromDate" to fromDateStr,
            "toDate" to toDateStr,
        )

        val dataSource = JRBeanCollectionDataSource(lstDataReport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    private fun exportExcelReport(
        siteId: UUID?,
        fromDate: LocalDate?,
        toDate: LocalDate?,
        jrxmlPath: String,
        dataSupplier: (UUID?, LocalDateTime?, LocalDateTime?) -> List<Any>,
        additionalParams: Map<String, Any> = emptyMap(),
        freezeRow: Int? = null,
        freezeColumn: String? = null
    ): ByteArray {
        val fromDateTime = fromDate?.atStartOfDay()
        val toDateTime = toDate?.plusDays(1)?.atStartOfDay()?.minusSeconds(1)
        val siteName = paymentRepository.getSiteName(siteId)

        val lstDataReport = dataSupplier(siteId, fromDateTime, toDateTime)

        val reportStream = this::class.java.getResourceAsStream(jrxmlPath)
            ?: throw RuntimeException("Không tìm thấy file $jrxmlPath")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val params = hashMapOf<String, Any>(
            "siteName" to siteName,
            "fromDate" to (fromDate?.format(dateFormatter) ?: ""),
            "toDate" to (toDate?.format(dateFormatter) ?: ""),
            JRParameter.REPORT_LOCALE to Locale("vi", "VN")
        )
        params.putAll(additionalParams)

        val dataSource = JRBeanCollectionDataSource(lstDataReport)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource)

        val outputStream = ByteArrayOutputStream()
        val exporter = JRXlsxExporter()
        exporter.setExporterInput(SimpleExporterInput(jasperPrint))
        exporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        val config = SimpleXlsxReportConfiguration().apply {
            isOnePagePerSheet = false
            isDetectCellType = true
            isCollapseRowSpan = false
            isIgnoreGraphics = false
            isIgnorePageMargins = true
            isWhitePageBackground = false
            isRemoveEmptySpaceBetweenRows = true
            isRemoveEmptySpaceBetweenColumns = true
            if (freezeRow != null) this.freezeRow = freezeRow
            if (freezeColumn != null) this.freezeColumn = freezeColumn
        }

        exporter.setConfiguration(config)
        exporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportReportBC01TongHopThuChi(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?) =
        exportExcelReport(
            siteId,
            fromDate,
            toDate,
            "/jasper-templates/payment/BC01_TONG_HOP_THU_CHI.jrxml",
            paymentRepository::getDataBC01TongHopThuChi
        )

//    fun exportReportBC011TongThu(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?) =
//        exportExcelReport(
//            siteId,
//            fromDate,
//            toDate,
//            "/jasper-templates/payment/BC01.1.TONG_THU.jrxml",
//            paymentRepository::getDataBC011TongThu
//        )

    fun exportReportBC012ChiTietPhieuThu(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?, search: SearchReceiptDetailsRequest) =
        exportExcelReport(
            siteId,
            fromDate,
            toDate,
            "/jasper-templates/payment/BC01.2-CHI_TIET_PHIEU_THU.jrxml",
            { s, f, t -> paymentRepository.getDataBC012ChiTietPhieuThu(s, f, t, search) },
            freezeRow = 1,
            freezeColumn = "F"
        )

    fun exportReportBC013TongChi(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?) =
        exportExcelReport(
            siteId,
            fromDate,
            toDate,
            "/jasper-templates/payment/BC01.3.TONG_CHI.jrxml",
            paymentRepository::getDataBC013TongChi
        )

    fun exportReportBC014ChiTietPhieuChi(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?, search: SearchPaymentDetailsRequest) =
        exportExcelReport(
            siteId,
            fromDate,
            toDate,
            "/jasper-templates/payment/BC01.4-CHI_TIET_PHIEU_CHI.jrxml",
            { s, f, t -> paymentRepository.getDataBC014ChiTietPhieuChi(s, f, t, search) },
        )

    fun exportBCDoanhThuDVChiTiet(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?, search: SearchServiceRevenueDetailsRequest) =
        exportExcelReport(
            siteId,
            fromDate,
            toDate,
            "/jasper-templates/payment/BC-DOANH_THU_DV_CHI_TIET.jrxml",
            { s, f, t -> paymentRepository.getDataBCDoanhThuDVChiTiet(s, f, t, FeeStatus.PAID, search) },
        )

    fun exportBC023DTChuaThucHien(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?, search: SearchUnearnedRevenueRequest) =
        exportExcelReport(
            siteId,
            fromDate,
            toDate,
            "/jasper-templates/payment/BC02.3-DT_CHUA_THUC_HIEN.jrxml",
            { s, f, t -> paymentRepository.getDataBC023DTChuaThucHien(s, f, t, RegisterServiceStatus.PENDING_EXECUTION, FeeStatus.PAID, search) },
        )

    fun exportPaymentWaiting(search: PaymentWaitingRequestDTO?): ByteArray {
        val siteId = requestUtils.getSiteId()
        val siteName = paymentRepository.getSiteName(siteId)
        val lstDataExport = paymentRepository.getDataExportPaymentWaiting(search)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/payment-waiting.jrxml")
            ?: throw RuntimeException("Không tìm thấy file payment-waiting.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val fromDateStr = search?.acceptFromDate?.format(dateFormatter) ?: ""
        val toDateStr = search?.acceptToDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to siteName,
            "fromDate" to fromDateStr,
            "toDate" to toDateStr,
        )

        val dataSource = JRBeanCollectionDataSource(lstDataExport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportTransactionHistory(search: TransactionHistorySearchModel?): ByteArray {
        val siteId = requestUtils.getSiteId()
        val feeExpenseType = FeeTypeExpense.PATIENT
        val feeCashOtherType = FeeCashOtherType.PATIENT
        val siteName = paymentRepository.getSiteName(siteId)
        val lstDataExport =
            paymentRepository.getDataExportTransactionHistory(search, siteId, feeExpenseType, feeCashOtherType)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/transaction-history.jrxml")
            ?: throw RuntimeException("Không tìm thấy file transaction-history.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val fromDateStr = search?.transactionFromDate?.format(dateFormatter) ?: ""
        val toDateStr = search?.transactionToDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to siteName,
            "fromDate" to fromDateStr,
            "toDate" to toDateStr,
        )

        val dataSource = JRBeanCollectionDataSource(lstDataExport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportServiceInsurance(search: ServiceInsuranceSearchModel?): ByteArray {
        val siteId = requestUtils.getSiteId()
        val siteName = paymentRepository.getSiteName(siteId)
        val lstDataExport = paymentRepository.getDataExportServiceInsurance(search, siteId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/service-insurance.jrxml")
            ?: throw RuntimeException("Không tìm thấy file service-insurance.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val fromDateStr = search?.fromDatePayment?.format(dateFormatter) ?: ""
        val toDateStr = search?.toDatePayment?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to siteName,
            "fromDate" to fromDateStr,
            "toDate" to toDateStr,
        )

        val dataSource = JRBeanCollectionDataSource(lstDataExport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportLstFeeReturn(search: FeeReturnSearchModel?): ByteArray {
        val siteId = requestUtils.getSiteId()
        val siteName = paymentRepository.getSiteName(siteId)
        if (StringUtils.isBlank(search?.returnNo)) {
            search?.returnNo = null
        }
        if (StringUtils.isBlank(search?.shiftCode)) {
            search?.shiftCode = null
        }
        if (StringUtils.isBlank(search?.employeeName)) {
            search?.employeeName = null
        }
        if (StringUtils.isBlank(search?.customerCode)) {
            search?.customerCode = null
        }
        if (StringUtils.isBlank(search?.customerName)) {
            search?.customerName = null
        }

        val lstDataExport = paymentRepository.getDataExportLstFeeReturn(search, siteId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/ds_hoan_phi.jrxml")
            ?: throw RuntimeException("Không tìm thấy file ds_hoan_phi.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val fromDateStr = search?.returnFromDate?.format(dateFormatter) ?: ""
        val toDateStr = search?.returnToDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to siteName,
            "fromDate" to fromDateStr,
            "toDate" to toDateStr,
        )

        val dataSource = JRBeanCollectionDataSource(lstDataExport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportLstFeeDiscount(search: DiscountSearchModel?): ByteArray {
        val siteId = requestUtils.getSiteId()
        val siteName = paymentRepository.getSiteName(siteId)
//        if (StringUtils.isBlank(search?.returnNo)) {
//            search?.returnNo = null
//        }
//        if (StringUtils.isBlank(search?.shiftCode)) {
//            search?.shiftCode = null
//        }
//        if (StringUtils.isBlank(search?.employeeName)) {
//            search?.employeeName = null
//        }
//        if (StringUtils.isBlank(search?.customerCode)) {
//            search?.customerCode = null
//        }
//        if (StringUtils.isBlank(search?.customerName)) {
//            search?.customerName = null
//        }

        val lstDataExport = paymentRepository.getDataExportLstFeeDiscount(search, siteId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/ds_mien_giam.jrxml")
            ?: throw RuntimeException("Không tìm thấy file ds_mien_giam.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val fromDateStr = search?.discountFromDate?.format(dateFormatter) ?: ""
        val toDateStr = search?.discountToDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to siteName,
            "fromDate" to fromDateStr,
            "toDate" to toDateStr,
        )

        val dataSource = JRBeanCollectionDataSource(lstDataExport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun formatCurrency(amount: BigDecimal?): String {
        if (amount == null) return "0.00"
        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        return formatter.format(amount)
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

    fun printServiceInsuranceStatement(serviceInsuranceId: UUID): ByteArray {
        val serviceInsuranceInfo = paymentRepository.getDataInfoPrintServiceInsuranceStatement(serviceInsuranceId)
        val lstService = paymentRepository.getLstServiceInsuranceDetailByServiceInsuranceId(serviceInsuranceId)

        val sortedServices = lstService.sortedBy { it.serviceGroupId }
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/bang_ke_bhtn.jrxml")
            ?: throw RuntimeException("Không tìm thấy file bang_ke_bhtn.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeDate = serviceInsuranceInfo.feeDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any?>(
            "siteName" to (serviceInsuranceInfo.siteName ?: ""),
            "siteAddress" to (serviceInsuranceInfo.siteAddress ?: ""),
            "sitePhone" to (serviceInsuranceInfo.sitePhone ?: ""),
            "siteEmail" to (serviceInsuranceInfo.siteEmail ?: ""),
            "feeNumber" to (serviceInsuranceInfo.feeNumber ?: ""),
            "customerCode" to (serviceInsuranceInfo.customerCode ?: ""),
            "registerCode" to (serviceInsuranceInfo.registerCode ?: ""),
            "customerName" to (serviceInsuranceInfo.customerName ?: ""),
            "gender" to (serviceInsuranceInfo.gender ?: ""),
            "age" to (serviceInsuranceInfo.age ?: ""),
            "fullAddress" to (serviceInsuranceInfo.fullAddress ?: ""),
            "feePaymentTotal" to formatCurrency(serviceInsuranceInfo.feePaymentTotal),
            "feePayment" to formatCurrency(serviceInsuranceInfo.feePayment),
            "patientPay" to formatCurrency(serviceInsuranceInfo.patientPay),
            "patientLeftover" to formatCurrency(serviceInsuranceInfo.patientLeftover),
            "feeDate" to feeDate,
            "feePaymentDoc" to numberToVietnameseCurrency(serviceInsuranceInfo.feePayment),
            "feeDiscount" to formatCurrency(serviceInsuranceInfo.feeDiscount),
            // BỎ "lstService" khỏi params
            "logo" to categoryReportService.getLogo(),
            "REGISTER_CODE" to (serviceInsuranceInfo.registerCode ?: ""),
        )

        params.putAll(categoryReportService.headerParams())

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        System.setProperty("net.sf.jasperreports.awt.ignore.missing.font", "true")
        System.setProperty("net.sf.jasperreports.default.font.name", "DejaVu Sans")
        System.setProperty("net.sf.jasperreports.default.pdf.embedded", "true")
        params["net.sf.jasperreports.export.character.encoding"] = "UTF-8"

        // SỬ DỤNG sortedServices LÀM DATASOURCE
        val dataSource = JRBeanCollectionDataSource(sortedServices)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource  // THAY VÌ JREmptyDataSource()
        )

        val outputStream = ByteArrayOutputStream()
        val pdfExporter = JRPdfExporter()
        pdfExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        pdfExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))
        pdfExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun printFeeStatementInsurancePending(registerId: UUID): ByteArray {

        val feeStatus: FeeStatus = FeeStatus.UNPAID
        val item = paymentRepository.getDataExportStatementInsurancePending(registerId, feeStatus)
        val reportStream =
            this::class.java.getResourceAsStream("/jasper-templates/payment/bang_ke_bhtn_cho_xac_nhan.jrxml")
                ?: throw RuntimeException("Không tìm thấy file bang_ke_bhtn_cho_xac_nhan.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val params = hashMapOf<String, Any?>(
            "siteName" to (item.siteName ?: ""),
            "siteAddress" to (item.siteAddress ?: ""),
            "sitePhone" to (item.sitePhone ?: ""),
            "siteEmail" to (item.siteEmail ?: ""),
            "customerCode" to (item.customerCode ?: ""),
            "registerCode" to (item.registerCode ?: ""),
            "customerName" to (item.customerName ?: ""),
            "dateOfBirth" to (item.dateOfBirth ?: ""),
            "age" to (item.age ?: ""),
            "gender" to (item.gender ?: ""),
            "phoneNumber" to (item.phoneNumber ?: ""),
            "fullAddress" to (item.fullAddress ?: ""),
            "registerDate" to (item.registerDate ?: ""),
            "diagnosis" to (item.diagnosis ?: ""),
            "conclusion" to (item.conclusion ?: ""),
            "insurance" to (item.conclusion ?: ""),
            "insuranceNumber" to (item.conclusion ?: ""),
            "totalMoney" to formatCurrency(item.totalMoney),
            "totalMoneyDoc" to numberToVietnameseCurrency(item.totalMoney),
            "logo" to categoryReportService.getLogo(),
            "REGISTER_CODE" to (item.registerCode ?: ""),
        )

        params.putAll(categoryReportService.headerParams())

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val feeDetails = paymentRepository.getLstRegisterServicePendingInsuranceByRegisterId(registerId, feeStatus)

        ReportUtils.checkReportDataNotEmpty(ReportType.FEE_STATEMENT, feeDetails)

        val dataSource = JRBeanCollectionDataSource(feeDetails)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params + getEmployee(),
            dataSource
        )

        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportReportPromotionProgram(searchPromotionProgramReportRequest: SearchPromotionProgramReportRequest): ByteArray {
        val promotionProgramName = paymentRepository.getPromotionProgramName(searchPromotionProgramReportRequest.promotionProgramId)
        val (fromDate, toDate) =
            DateTimeUtils.toDateTimeRange(
                searchPromotionProgramReportRequest.fromDate,
                searchPromotionProgramReportRequest.toDate
            )
        val lstDataExport = paymentRepository.getDataExportReportPromotionProgram(fromDate, toDate,
            searchPromotionProgramReportRequest)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/BC_CHUONG_TRINH_KHUYEN_MAI.jrxml")
            ?: throw RuntimeException("Không tìm thấy file BC_CHUONG_TRINH_KHUYEN_MAI.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val params = hashMapOf<String, Any>(
            "promotionProgramName" to promotionProgramName,
        )

        val dataSource = JRBeanCollectionDataSource(lstDataExport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportReportVoucherAggregate(): ByteArray {
        val lstDataExport = paymentRepository.getDataExportReportVoucherAggregate()
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/BAO_CAO_SU_DUNG_VOUCHER_TONG_HOP.jrxml")
            ?: throw RuntimeException("Không tìm thấy file BAO_CAO_SU_DUNG_VOUCHER_TONG_HOP.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val params = hashMapOf<String, Any>()

        val dataSource = JRBeanCollectionDataSource(lstDataExport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportReportVoucherDetail(): ByteArray {
        val lstDataExport = paymentRepository.getDataReportVoucherDetail()
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/BAO_CAO_SU_DUNG_VOUCHER_CHI_TIET.jrxml")
            ?: throw RuntimeException("Không tìm thấy file BAO_CAO_SU_DUNG_VOUCHER_CHI_TIET.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val params = hashMapOf<String, Any>()

        val dataSource = JRBeanCollectionDataSource(lstDataExport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        // Thay đổi từ JRPdfExporter sang JRXlsxExporter
        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false // Tất cả dữ liệu trong 1 sheet
        configuration.isDetectCellType = true // Tự động detect kiểu dữ liệu (số, text)
        configuration.isCollapseRowSpan = false
        configuration.isIgnoreGraphics = false
        configuration.isIgnorePageMargins = true
        configuration.isWhitePageBackground = false
        configuration.isRemoveEmptySpaceBetweenRows = true
        configuration.isRemoveEmptySpaceBetweenColumns = true

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }

    fun searchReportPromotionProgram(
        searchPromotionProgramReportRequest: SearchPromotionProgramReportRequest,
        pageable: Pageable
    ): Page<ReportPromotionProgramDataModel> {
        val (fromDate, toDate) =
            DateTimeUtils.toDateTimeRange(
                searchPromotionProgramReportRequest.fromDate,
                searchPromotionProgramReportRequest.toDate
            )
        return paymentRepository.searchReportPromotionProgram(fromDate, toDate, searchPromotionProgramReportRequest, pageable)
    }

    fun searchPaymentReport(
        search: SearchPaymentDetailsRequest,
        pageable: Pageable
    ): Page<BC014ChiTietPhieuChiRes> {
        val (fromDate, toDate) =
            DateRangeUtils.toDateTimeRange(
                search.fromDate,
                search.toDate
            )
        return paymentRepository.searchPaymentReport(fromDate, toDate, search, pageable)
    }

    fun searchTotalRevenue(
        siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?,
        pageable: Pageable
    ): Page<BC011TongThuRes> {
        return paymentRepository.searchTotalRevenue(siteId, fromDate, toDate, pageable)
    }

    fun searchUnearnedRevenue(
        search: SearchUnearnedRevenueRequest,
        pageable: Pageable
    ): Page<BC023DTChuaThucHienRes> {
        return paymentRepository.searchUnearnedRevenue(search, pageable)
    }

    fun searchTotalExpense(
        siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?,
        pageable: Pageable
    ): Page<BC013TongChiRes> {
        val fromDateTime = fromDate?.atStartOfDay()
        val toDateTime = toDate?.plusDays(1)?.atStartOfDay()?.minusSeconds(1)
        return paymentRepository.searchTotalExpense(siteId, fromDateTime, toDateTime, pageable)
    }

    fun searchRevenueExpenseSummary(
        siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?,
        pageable: Pageable
    ): Page<BC01TongHopThuChiRes> {
        val fromDateTime = fromDate?.atStartOfDay()
        val toDateTime = toDate?.plusDays(1)?.atStartOfDay()?.minusSeconds(1)
        return paymentRepository.searchRevenueExpenseSummary(siteId, fromDateTime, toDateTime, pageable)
    }

    fun searchReceiptDetails(
        search: SearchReceiptDetailsRequest,
        pageable: Pageable
    ): Page<BC012ChiTietPhieuThuRes> {
        return paymentRepository.searchReceiptDetails(search, pageable)
    }

    fun searchServiceRevenueDetails(
        search: SearchServiceRevenueDetailsRequest,
        pageable: Pageable
    ): Page<BCDoanhThuDVChiTietRes> {
        return paymentRepository.searchServiceRevenueDetails(search, pageable)
    }

    fun getListCategoryByGroupCode(groupCode: String = CategoryConstants.GroupCode.PAYMENT_METHOD,
    ): FeignResponse<List<CategoryFeignResponseDTO>> {

        return adminClient.getListByGroupCode(groupCode)
    }

    fun searchDataReportVoucherDetail(
        pageable: Pageable
    ): Page<ReportVoucherDetailDataModel> {
        return paymentRepository.searchDataReportVoucherDetail(pageable)
    }

    fun searchDataExportReportVoucherAggregate(
        pageable: Pageable
    ): Page<ReportVoucherAggregateDataModel> {
        return paymentRepository.searchDataExportReportVoucherAggregate(pageable)
    }

}