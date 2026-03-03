package vn.vietlife.utils

import org.slf4j.LoggerFactory
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

object NumberFormatUtil {

    private val log = LoggerFactory.getLogger(NumberFormatUtil::class.java)

    private val NUMBER_FORMATTER: DecimalFormat = DecimalFormat("#,###").apply {
        decimalFormatSymbols = DecimalFormatSymbols().apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
    }

    fun formatNumber(number: BigDecimal?): String? {
        return try {
            number?.let { NUMBER_FORMATTER.format(it) }
        } catch (e: Exception) {
            log.error("Error formatting number: {}", number, e)
            null
        }
    }

}
