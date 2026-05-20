package vn.vietlife.reportservice.utils

import vn.vietlife.reportservice.constant.Messages
import vn.vietlife.reportservice.constant.ReportType
import vn.vietlife.reportservice.exception.ReportExceptionNoDataException

object ReportUtils {

    /**
     * checkReportDataNotEmpty
     * @param vararg: Collection<*>
     * @param reportType ReportType
     * @throws ReportExceptionNoDataException
     */
    fun checkReportDataNotEmpty(reportType: ReportType, vararg dataCollections: Collection<*>?) {
        if (dataCollections.isEmpty() || dataCollections.all { it.isNullOrEmpty() }) {
            throw ReportExceptionNoDataException(
                Messages.ERROR_NO_DATA_CODE,
                "${Messages.ERROR_NO_DATA}${Messages.SPACE}${reportType.displayName}"
            )
        }
    }

    fun checkReportDataNull(reportType: ReportType, data: Any?) {
        if (data == null) {
            throw ReportExceptionNoDataException(
                Messages.ERROR_NO_DATA_CODE,
                "${Messages.ERROR_NO_DATA}${Messages.SPACE}${reportType.displayName}"
            )
        }
    }

    /**
     * checking null
     * @param value: Any?
     * @return String
     */
    @JvmStatic
    fun safeText(value: Any?): String {
        return value?.toString()?.takeIf { !it.equals("null", true) } ?: ""
    }

    @JvmStatic
    fun formatNumber(value: Any?): String {
        if (value == null) return ""

        return when (value) {
            is Number -> {
                val d = value.toDouble()
                if (d % 1 == 0.0) d.toInt().toString() else d.toString()
            }

            is String -> {
                val num = value.toDoubleOrNull()
                if (num != null) {
                    if (num % 1 == 0.0) num.toInt().toString() else num.toString()
                } else {
                    value // không phải số → giữ nguyên
                }
            }

            else -> value.toString()
        }
    }

    @JvmStatic
    fun cleanMedicalHtml(html: String?): String {
        if (html == null) return ""

        return html
            // 1. convert nbsp
            .replace("&nbsp;", " ")

            // 2. nối chữ bị split bởi tag (gi</em>ới -> giới)
            .replace(Regex("([\\p{L}])</[^>]+>\\s*<[^>]+>([\\p{L}])"), "$1$2")

            // 3. remove zero-width
            .replace("\u200B", "")

            // 4. gọn khoảng trắng
            .replace(Regex("\\s+"), " ")

            .trim()
    }
}