package vn.vietlife.reportservice.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import org.slf4j.LoggerFactory

object FormatUtils {

    const val DATE_FORMAT_DD_MM_YYYY = "dd/MM/yyyy"
    private val log = LoggerFactory.getLogger("ExcelExport")

    private val VN_FORMAT = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale("vi", "VN")))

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
            Regex("""^\d{2}-\d{2}-\d{4} \d{2}:\d{2}:\d{2}$""") to "dd-MM-yyyy HH:mm:ss"
        )

        try {
            val matchedDate = datePatterns.entries.firstOrNull { it.key.matches(strVal) }
            if (matchedDate != null) {
                val inputFormatter = java.time.format.DateTimeFormatter.ofPattern(matchedDate.value)
                val dateCellStyle = CellStyleCache.getStyle(workbook, "date-$expectedFormat") {
                    workbook.createCellStyle().apply {
                        val helper = workbook.creationHelper
                        dataFormat = helper.createDataFormat().getFormat(expectedFormat)
                        alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT
                    }
                }

                val dateObj = if (matchedDate.value.contains("HH")) {
                    java.time.LocalDateTime.parse(strVal, inputFormatter)
                } else {
                    java.time.LocalDate.parse(strVal, inputFormatter)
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
                val numericStyle = CellStyleCache.getStyle(workbook, "number") {
                    workbook.createCellStyle().apply {
                        alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT
                        val helper = workbook.creationHelper
                        //dataFormat = helper.createDataFormat().getFormat("#,##0.###")
                    }
                }
                cell.setCellValue(strVal.toDouble())
                cell.cellStyle = numericStyle
                return
            }

            val textStyle = CellStyleCache.getStyle(workbook, "text") {
                workbook.createCellStyle().apply {
                    alignment = org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT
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

}