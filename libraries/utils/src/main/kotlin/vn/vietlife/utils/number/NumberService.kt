package vn.vietlife.utils.number

import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Service
import java.math.MathContext
import java.math.RoundingMode

@Service
class NumberService(
    private val mathContextProperties: MathContextProperties,
) {
    val precision: Int
        get() = mathContextProperties.precision

    val roundingMode: RoundingMode
        get() = mathContextProperties.roundingMode


    @PostConstruct
    fun init() {
        GLOB_MATH_CONTEXT = MathContext(precision, roundingMode)
    }
}
