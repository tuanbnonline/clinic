package vn.vietlife.utils.number

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

var GLOB_MATH_CONTEXT = MathContext(5, RoundingMode.HALF_UP)

object NumberUtils {
    fun parseBigDecimal(value: String): BigDecimal? =
        value.toBigDecimalOrNull(GLOB_MATH_CONTEXT)
}

private object BigDecimals {
    val HUNDRED: BigDecimal = BigDecimal.valueOf(100)
}

fun BigDecimal.addMC(augend: BigDecimal): BigDecimal = this.add(augend, GLOB_MATH_CONTEXT)

fun BigDecimal.plusMC(augend: BigDecimal): BigDecimal = this.addMC(augend)

fun BigDecimal.minusMC(subtrahend: BigDecimal): BigDecimal = this.subtractMC(subtrahend)

fun BigDecimal.subtractMC(subtrahend: BigDecimal): BigDecimal = this.subtract(subtrahend, GLOB_MATH_CONTEXT)

fun BigDecimal.mulMC(multiplicand: BigDecimal): BigDecimal = this.multiply(multiplicand, GLOB_MATH_CONTEXT)

fun BigDecimal.timesMC(multiplicand: BigDecimal): BigDecimal = this.mulMC(multiplicand)

fun BigDecimal.divMC(divisor: BigDecimal): BigDecimal =
    this.divide(divisor, GLOB_MATH_CONTEXT)


fun BigDecimal.divideMC(divisor: BigDecimal): BigDecimal = this.divMC(divisor)

fun BigDecimal.roundMC(): BigDecimal = this.round(GLOB_MATH_CONTEXT)

fun BigDecimal.mulPercentMC(rate: BigDecimal): BigDecimal =
    this.mulMC(rate)
        .divMC(BigDecimals.HUNDRED)

fun BigDecimal.mulPercentMC(rate: Double): BigDecimal =
    mulPercentMC(BigDecimal.valueOf(rate))

fun BigDecimal.mulPercentMC(rate: Int): BigDecimal =
    mulPercentMC(BigDecimal.valueOf(rate.toLong()))
