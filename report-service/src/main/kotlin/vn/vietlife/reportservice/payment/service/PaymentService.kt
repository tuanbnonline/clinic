package vn.vietlife.reportservice.payment.service

import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.payment.repository.PaymentRepository
import java.math.BigDecimal
import java.text.NumberFormat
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

//        System.setProperty("net.sf.jasperreports.awt.ignore.missing.font", "true")
//        System.setProperty("net.sf.jasperreports.default.font.name", "DejaVu Sans")
//        System.setProperty("net.sf.jasperreports.default.pdf.embedded", "true")
//        params["net.sf.jasperreports.export.character.encoding"] = "UTF-8"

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
        val reportStream = this::class.java.getResourceAsStream("/jasper-templates/payment/advance_template.jrxml")
            ?: throw RuntimeException("Không tìm thấy file advance_template.jrxml")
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