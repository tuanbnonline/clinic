package vn.vietlife.reportservice.utils

import org.slf4j.LoggerFactory
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

object FormatUtils {

    const val DATE_FORMAT_DD_MM_YYYY = "dd/MM/yyyy"
    private val log = LoggerFactory.getLogger("ExcelExport")

    private val VN_FORMAT = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale("vi", "VN")))

    private val statusTextMap: Map<Any, String> = mapOf(
        "CREATED" to "Khởi tạo",
        "PENDING_PAYMENT" to "Chờ thanh toán",
        "PENDING_EXECUTION" to "Chờ thực hiện",
        "EXECUTING" to "Đang thực hiện",
        "EXECUTED" to "Đã thực hiện",
        "PENDING_CONFIRMATION" to "Chờ xác nhận",
        "PENDING_RESULT" to "Chờ kết quả",
        "RELEASE_RESULTS" to "Trả kết quả",
        "CANCELLED" to "Đã hủy",
        "CANCELED" to "Đã hủy",
        "DISCHARGED_PRESCRIPTION" to "Ra về - kê đơn",
        "DISCHARGED_NO_PRESCRIPTION" to "Ra về - không kê đơn",
        "TRANSFER_SITE" to "Chuyển cơ sở",
        "REFERRAL_HOSPITALIZATION" to "Giới thiệu nhập viện",
        "TRANSFER_HOSPITAL" to "Chuyển viện",
        "HOSPITAL_ADMISSION" to "Nhập viện",
        "OUTPATIENT" to "Điều trị ngoại trú",
        0 to "Chưa thanh toán",
        1 to "Đã thanh toán",
    )

    @JvmStatic
    fun formatCurrency(value: Number?): String {
        if (value == null) return ""
        return VN_FORMAT.format(value)
    }

    object CellStyleCache {
        private val cache = mutableMapOf<String, org.apache.poi.ss.usermodel.CellStyle>()

        fun getStyle(
            workbook: org.apache.poi.ss.usermodel.Workbook,
            key: String,
            build: () -> org.apache.poi.ss.usermodel.CellStyle
        ): org.apache.poi.ss.usermodel.CellStyle {
            val cacheKey = "$key@${System.identityHashCode(workbook)}"
            return cache.getOrPut(cacheKey) { build() }
        }
    }

    fun setCellValueWithDateDetection(
        workbook: org.apache.poi.ss.usermodel.Workbook? = null,
        cell: org.apache.poi.ss.usermodel.Cell? = null,
        value: Any? = null,
        expectedFormat: String = "dd/MM/yyyy"
    ) {
        if (workbook == null || cell == null || value == null) return

        val strVal = value.toString().trim()
        if (strVal.isEmpty()) return

        val datePatterns = mapOf(
            Regex("""^\d{4}-\d{2}-\d{2}$""") to "yyyy-MM-dd",
            Regex("""^\d{2}/\d{2}/\d{4}$""") to "dd/MM/yyyy",
            Regex("""^\d{2}-\d{2}-\d{4}$""") to "dd-MM-yyyy",
            Regex("""^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$""") to "yyyy-MM-dd HH:mm:ss",
            Regex("""^\d{2}/\d{2}/\d{4} \d{2}:\d{2}:\d{2}$""") to "dd/MM/yyyy HH:mm:ss",
            Regex("""^\d{2}-\d{2}-\d{4} \d{2}:\d{2}:\d{2}$""") to "dd-MM-yyyy HH:mm:ss",
            Regex("""^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{1,6}$""") to "yyyy-MM-dd HH:mm:ss.SSSS",
            Regex("""^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{1,9}$""") to "yyyy-MM-dd HH:mm:ss.SSSSSSSSS"
        )

        try {
            val matchedDate = datePatterns.entries.firstOrNull { it.key.matches(trimFractionalSeconds(strVal)) }
            if (matchedDate != null) {
                val trimStrVal = trimFractionalSeconds(strVal)
                val inputFormatter = java.time.format.DateTimeFormatter.ofPattern(matchedDate.value)
                val dateCellStyle = CellStyleCache.getStyle(workbook, "date-$expectedFormat") {
                    workbook.createCellStyle().apply {
                        val helper = workbook.creationHelper
                        dataFormat = helper.createDataFormat().getFormat(expectedFormat)
                        alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT
                    }
                }

                val dateObj = if (matchedDate.value.contains("HH")) {
                    java.time.LocalDateTime.parse(trimStrVal, inputFormatter)
                } else {
                    java.time.LocalDate.parse(trimStrVal, inputFormatter)
                }

                when (dateObj) {
                    is java.time.LocalDate -> cell.setCellValue(java.sql.Date.valueOf(dateObj))
                    is java.time.LocalDateTime -> {
                        val date = java.util.Date.from(
                            dateObj.atZone(java.time.ZoneId.systemDefault()).toInstant()
                        )
                        cell.setCellValue(date)
                    }
                }

                cell.cellStyle = dateCellStyle
                return
            }

            val numberRegex = Regex("""^-?\d+(\.\d+)?$""")
            if (numberRegex.matches(strVal)) {

                val hasLeadingZero = strVal.length > 1 && strVal.startsWith("0") && !strVal.startsWith("0.")

                if (hasLeadingZero) {
                    val textStyle = CellStyleCache.getStyle(workbook, "text") {
                        workbook.createCellStyle().apply {
                            alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT
                            dataFormat = workbook.creationHelper.createDataFormat().getFormat("@")
                            wrapText = true
                        }
                    }

                    cell.setCellValue(strVal)
                    cell.cellStyle = textStyle
                } else {
                    val numericStyle = CellStyleCache.getStyle(workbook, "number") {
                        workbook.createCellStyle().apply {
                            alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT
                            val helper = workbook.creationHelper
                            dataFormat = helper.createDataFormat().getFormat("#,##0")
                        }
                    }

                    cell.setCellValue(strVal.toDouble())
                    cell.cellStyle = numericStyle
                }

                return
            }

            if(strVal.equals("true", ignoreCase = true) || strVal.equals("false", ignoreCase = true)) {
                val boolText = if (strVal.equals("true", ignoreCase = true)) "Có" else "Không"

                val textStyle = CellStyleCache.getStyle(workbook, "text") {
                    workbook.createCellStyle().apply {
                        alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER
                        wrapText = true
                    }
                }

                cell.setCellValue(boolText)
                cell.cellStyle = textStyle
                return
            }

            val statusText = statusTextMap[strVal]
            if (statusText != null) {
                val textStyle = CellStyleCache.getStyle(workbook, "status-text") {
                    workbook.createCellStyle().apply {
                        alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT
                    }
                }

                cell.setCellValue(statusText)
                cell.cellStyle = textStyle
                return
            }

            val textStyle = CellStyleCache.getStyle(workbook, "text") {
                workbook.createCellStyle().apply {
                    alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT
                    wrapText = true
                }
            }
            cell.setCellValue(strVal)
            cell.cellStyle = textStyle

        } catch (exception: Exception) {
            log.error("FormatUtils.setCellValueWithDateDetection error [$strVal] — expectedFormat=$expectedFormat", exception)
            val fallbackStyle = CellStyleCache.getStyle(workbook, "fallback") {
                workbook.createCellStyle().apply {
                    alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT
                }
            }
            cell.setCellValue(strVal)
            cell.cellStyle = fallbackStyle
        }
    }

    fun formatHeaderRow(
        workbook: org.apache.poi.ss.usermodel.Workbook,
        sheet: org.apache.poi.ss.usermodel.Sheet,
        headers: List<String?>
    ) {
        val headerStyle = workbook.createCellStyle().apply {
            val font = workbook.createFont().apply {
                bold = true
            }
            setFont(font)
            alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER
            verticalAlignment = org.apache.poi.ss.usermodel.VerticalAlignment.CENTER
        }

        val headerRow = sheet.createRow(0)
        headers.filterNotNull().forEachIndexed { index, header ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }
        sheet.createFreezePane(0, 1)
    }

    private fun trimFractionalSeconds(input: String): String {
        if (input.isNullOrBlank()) {
            return ""
        }
        return input.replace(Regex("""(\d{2}:\d{2}:\d{2})\.\d+"""), "$1")
    }

}