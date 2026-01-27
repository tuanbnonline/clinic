package vn.vietlife.utils.number

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

object GlobalMathContext {

    @Volatile
    private var _mathContext: MathContext? = null

    @Volatile
    private var _scale: Int? = null

    @Volatile
    private var _roundingMode: RoundingMode? = null

    val mathContext: MathContext
        get() = _mathContext
            ?: error("GlobalMathContext is not initialized")

    val scale: Int
        get() = _scale ?: error("Scale not initialized")

    val roundingMode: RoundingMode
        get() = _roundingMode ?: error("RoundingMode not initialized")

    fun init(
        precision: Int,
        scale: Int,
        roundingMode: RoundingMode,
    ) {
        if (isInitialized()) return
        _mathContext = MathContext(precision, roundingMode)
        _scale = scale
        _roundingMode = roundingMode
    }

    fun isInitialized(): Boolean = _mathContext != null
}

val GLOB_MATH_CONTEXT
    get() = GlobalMathContext.mathContext

val GLOB_MATH_SCALE
    get() = GlobalMathContext.scale

val GLOB_MATH_ROUNDING
    get() = GlobalMathContext.roundingMode

object NumberUtils {
    fun parseBigDecimal(value: String): BigDecimal? =
        value.toBigDecimalOrNull(GLOB_MATH_CONTEXT)?.normalize()
}

private object BigDecimals {
    val HUNDRED: BigDecimal = BigDecimal.valueOf(100)
}

fun BigDecimal.normalize(): BigDecimal =
    this.setScale(GLOB_MATH_SCALE, GLOB_MATH_ROUNDING)


fun BigDecimal.addMC(augend: BigDecimal): BigDecimal = this.add(augend, GLOB_MATH_CONTEXT).normalize()

fun BigDecimal.plusMC(augend: BigDecimal): BigDecimal = this.addMC(augend)

fun BigDecimal.subtractMC(subtrahend: BigDecimal): BigDecimal = this.subtract(subtrahend, GLOB_MATH_CONTEXT).normalize()

fun BigDecimal.minusMC(subtrahend: BigDecimal): BigDecimal = this.subtractMC(subtrahend)

fun BigDecimal.mulMC(multiplicand: BigDecimal): BigDecimal = this.multiply(multiplicand, GLOB_MATH_CONTEXT).normalize()

fun BigDecimal.timesMC(multiplicand: BigDecimal): BigDecimal = this.mulMC(multiplicand)

fun BigDecimal.divMC(divisor: BigDecimal): BigDecimal = this.divide(divisor, GLOB_MATH_CONTEXT).normalize()


fun BigDecimal.divideMC(divisor: BigDecimal): BigDecimal = this.divMC(divisor)

fun BigDecimal.roundMC(): BigDecimal = this.round(GLOB_MATH_CONTEXT)

/**
 * Có chia cho 100
 * */
fun BigDecimal.mulPercentMC(rate: BigDecimal): BigDecimal =
    this.mulMC(rate)
        .divMC(BigDecimals.HUNDRED)

fun BigDecimal.mulPercentMC(rate: Double): BigDecimal =
    mulPercentMC(BigDecimal.valueOf(rate))

fun BigDecimal.mulPercentMC(rate: Int): BigDecimal =
    mulPercentMC(BigDecimal.valueOf(rate.toLong()))
