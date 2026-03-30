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
        if(dataCollections.isEmpty() || dataCollections.all { it.isNullOrEmpty() }) {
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
}