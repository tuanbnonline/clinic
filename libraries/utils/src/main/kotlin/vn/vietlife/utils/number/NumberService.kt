package vn.vietlife.utils.number

import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Service
import java.math.MathContext
import java.math.RoundingMode

@Service
class NumberService(
) {
    //    @Value(value = "\${math-context.precision}")
    val precision: Int = 5

    //    @Value(value = "\${math-context.rounding-mode}")
    val roundingMode: RoundingMode = RoundingMode.HALF_UP

    @PostConstruct
    fun init() {
        val context = MathContext(precision, roundingMode)
        GLOB_MATH_CONTEXT = context
    }
}
