package vn.vietlife.utils.number

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

class NumberUtils {
    companion object {
        val MATH_CONTEXT = MathContext(5, RoundingMode.HALF_UP)
        fun parseBigDecimal(number: String): BigDecimal? {
            return try {
                BigDecimal(number, MATH_CONTEXT)
            } catch (e: NumberFormatException) {
                null
            }
        }
    }
}

fun BigDecimal.plusMC(augend: BigDecimal): BigDecimal {
    return this.add(augend, NumberUtils.MATH_CONTEXT)
}

fun BigDecimal.minusMC(subtrahend: BigDecimal): BigDecimal {
    return this.subtract(subtrahend, NumberUtils.MATH_CONTEXT)
}

fun BigDecimal.mulMC(multiplicand: BigDecimal): BigDecimal {
    return this.multiply(multiplicand, NumberUtils.MATH_CONTEXT)
}

fun BigDecimal.divMC(divisor: BigDecimal): BigDecimal {
    return try {
        this.divide(divisor, NumberUtils.MATH_CONTEXT)
    } catch (e: ArithmeticException) {
        this.divide(divisor, 5, NumberUtils.MATH_CONTEXT.roundingMode)
    }
}

fun BigDecimal.roundMC(): BigDecimal {
    return this.round(NumberUtils.MATH_CONTEXT)
}