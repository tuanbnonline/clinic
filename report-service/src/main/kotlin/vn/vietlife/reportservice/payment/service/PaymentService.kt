package vn.vietlife.reportservice.payment.service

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
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.payment.repository.PaymentRepository
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class PaymentService(
    private val paymentRepository: PaymentRepository
) {

    fun printDiscount(discountId: UUID): ByteArray {
        val discountItem = paymentRepository.getDataPrintDiscount(discountId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/discount_template.jrxml")
            ?: throw RuntimeException("Không tìm thấy file discount_template.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeDiscountTime = discountItem.feeDiscountTime?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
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
            "createdBy" to discountItem.createdBy.toString()
        )

        System.setProperty("net.sf.jasperreports.awt.ignore.missing.font", "true")
        System.setProperty("net.sf.jasperreports.default.font.name", "DejaVu Sans")
        System.setProperty("net.sf.jasperreports.default.pdf.embedded", "true")
        params["net.sf.jasperreports.export.character.encoding"] = "UTF-8"

        val dataSource = JRBeanCollectionDataSource(null)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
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

        val params = hashMapOf<String, Any>(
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
            "feeAdvanceTime" to feeAdvanceTime,
            "feeAdvance" to formatCurrency(feeAdvanceItem.feeAdvance),
            "feeAdvanceDoc" to numberToVietnameseCurrency(feeAdvanceItem.feeAdvance)
        )

        val dataSource = JRBeanCollectionDataSource(null)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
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
        val sortedServices = lstService.sortedBy { it.serviceGroupId }
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/fee.jrxml")
            ?: throw RuntimeException("Không tìm thấy file fee.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeDate = feeItem.feeDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to feeItem.siteName.toString(),
            "siteAddress" to feeItem.siteAddress.toString(),
            "sitePhone" to feeItem.sitePhone.toString(),
            "siteEmail" to feeItem.siteEmail.toString(),
            "feeNumber" to feeItem.feeNumber.toString(),
            "customerCode" to feeItem.customerCode.toString(),
            "registerCode" to feeItem.registerCode.toString(),
            "customerName" to feeItem.customerName.toString(),
            "gender" to feeItem.gender.toString(),
            "age" to feeItem.age.toString(),
            "fullAddress" to feeItem.fullAddress.toString(),
            "feePaymentTotal" to formatCurrency(feeItem.feePaymentTotal),
            "feePayment" to formatCurrency(feeItem.feePayment),
            "patientPay" to formatCurrency(feeItem.patientPay),
            "patientLeftover" to formatCurrency(feeItem.patientLeftover),
            "feeDate" to feeDate,
            "feePaymentDoc" to numberToVietnameseCurrency(feeItem.feePayment),
            "feeDiscount" to formatCurrency(feeItem.feeDiscount),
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

    fun printFeeReturn(feeReturnId: UUID): ByteArray {
        val feeReturnItem = paymentRepository.getDataPrintFeeReturn(feeReturnId)
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/return.jrxml")
            ?: throw RuntimeException("Không tìm thấy file return.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val feeReturnTime = feeReturnItem.feeReturnTime?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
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
            "feeReturnDoc" to numberToVietnameseCurrency(feeReturnItem.feeReturn)
        )

        val dataSource = JRBeanCollectionDataSource(null)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportReportBC01TongHopThuChi(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?): ByteArray {
        val fromDateTime = fromDate?.atStartOfDay()
        val toDateTime = toDate?.plusDays(1)?.atStartOfDay()?.minusSeconds(1)

        val lstDataReport = paymentRepository.getDataBC01TongHopThuChi(siteId, fromDateTime, toDateTime)
        val siteName = paymentRepository.getSiteName(siteId)

        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/BC01_TONG_HOP_THU_CHI.jrxml")
            ?: throw RuntimeException("Không tìm thấy file BC01_TONG_HOP_THU_CHI.jrxml")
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

    fun exportBC012ChiTietPhieuThu(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?): ByteArray {
        val fromDateTime = fromDate?.atStartOfDay()
        val toDateTime = toDate?.plusDays(1)?.atStartOfDay()?.minusSeconds(1)

        val lstDataReport = paymentRepository.getDataBC012ChiTietPhieuThu(siteId, fromDateTime, toDateTime)
        val siteName = paymentRepository.getSiteName(siteId)

        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/BC01.2-CHI_TIET_PHIEU_THU.jrxml")
            ?: throw RuntimeException("Không tìm thấy file BC01.2-CHI_TIET_PHIEU_THU.jrxml")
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

        configuration.freezeRow = 1 // Ghim dòng header
        configuration.freezeColumn = "F" // Ghim đến cột F (Hình thức thu) - tức là ghim hết cột E (Tên bệnh nhân)

        excelExporter.setConfiguration(configuration)
        excelExporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportReportBC013TongChi(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?): ByteArray {
        val fromDateTime = fromDate?.atStartOfDay()
        val toDateTime = toDate?.plusDays(1)?.atStartOfDay()?.minusSeconds(1)

        val lstDataReport = paymentRepository.getDataBC013TongChi(siteId, fromDateTime, toDateTime)
        val siteName = paymentRepository.getSiteName(siteId)

        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/BC01.3.TONG_CHI.jrxml")
            ?: throw RuntimeException("Không tìm thấy file BC01.3.TONG_CHI.jrxml")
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

        // Ghi file Excel với JRXlsxExporter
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

    fun exportReportBC014CHiTietPhieuChi(siteId: UUID?, fromDate: LocalDate?, toDate: LocalDate?): ByteArray {
        val fromDateTime = fromDate?.atStartOfDay()
        val toDateTime = toDate?.plusDays(1)?.atStartOfDay()?.minusSeconds(1)

        val lstDataReport = paymentRepository.getDataBC014ChiTietPhieuChi(siteId, fromDateTime, toDateTime)
        val siteName = paymentRepository.getSiteName(siteId)

        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/BC01.4-CHI_TIET_PHIEU_CHI.jrxml")
            ?: throw RuntimeException("Không tìm thấy file BC01.4-CHI_TIET_PHIEU_CHI.jrxml")
        val jasperReport = JasperCompileManager.compileReport(reportStream)

        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val fromDateStr = fromDate?.format(dateFormatter) ?: ""
        val toDateStr = toDate?.format(dateFormatter) ?: ""

        val params = hashMapOf<String, Any>(
            "siteName" to siteName,
            "fromDate" to fromDateStr,
            "toDate" to toDateStr,
            JRParameter.REPORT_LOCALE to Locale("vi", "VN") // 👈 Thêm dòng này
        )

        val dataSource = JRBeanCollectionDataSource(lstDataReport)

        val jasperPrint = JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )

        val outputStream = ByteArrayOutputStream()

        val excelExporter = JRXlsxExporter()
        excelExporter.setExporterInput(SimpleExporterInput(jasperPrint))
        excelExporter.setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

        // Cấu hình Excel
        val configuration = SimpleXlsxReportConfiguration()
        configuration.isOnePagePerSheet = false
        configuration.isDetectCellType = true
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
}