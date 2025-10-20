package vn.vietlife.reportservice.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*


object FormatUtils {
    private val VN_FORMAT = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale("vi", "VN")))

    @JvmStatic
    fun formatCurrency(value: Number?): String {
        if (value == null) return ""
        return VN_FORMAT.format(value)
    }
}