package vn.vietlife.utils.number

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

var GLOB_MATH_CONTEXT = MathContext(5, RoundingMode.HALF_UP)

class NumberUtils {
    companion object {
        fun parseBigDecimal(number: String): BigDecimal? {
            return try {
                BigDecimal(number, GLOB_MATH_CONTEXT)
            } catch (e: NumberFormatException) {
                null
            }
        }
    }
}

object BigDecimals {
    val HUNDRED: BigDecimal = BigDecimal.valueOf(100)
}


fun BigDecimal.plusMC(augend: BigDecimal): BigDecimal {
    return this.add(augend, GLOB_MATH_CONTEXT)
}

fun BigDecimal.minusMC(subtrahend: BigDecimal): BigDecimal {
    return this.subtract(subtrahend, GLOB_MATH_CONTEXT)
}

fun BigDecimal.mulMC(multiplicand: BigDecimal): BigDecimal {
    return this.multiply(multiplicand, GLOB_MATH_CONTEXT)
}

fun BigDecimal.divMC(divisor: BigDecimal): BigDecimal {
    return try {
        this.divide(divisor, GLOB_MATH_CONTEXT)
    } catch (e: ArithmeticException) {
        this.divide(divisor, 5, GLOB_MATH_CONTEXT.roundingMode)
    }
}

fun BigDecimal.roundMC(): BigDecimal {
    return this.round(GLOB_MATH_CONTEXT)
}

fun BigDecimal.mulPercentMC(rate: BigDecimal): BigDecimal =
    this.mulMC(rate)
        .divMC(BigDecimals.HUNDRED)

fun BigDecimal.mulPercentMC(rate: Double): BigDecimal =
    mulPercentMC(BigDecimal.valueOf(rate))

fun BigDecimal.mulPercentMC(rate: Int): BigDecimal =
    mulPercentMC(BigDecimal.valueOf(rate.toLong()))
