package vn.vietlife.utils.number

import jakarta.annotation.PostConstruct
import org.springframework.context.annotation.Configuration
import java.math.MathContext
import java.math.RoundingMode

@Configuration
class MathContextConfig(
    private val mathContextProperties: MathContextProperties,
) {
    val precision: Int
        get() = mathContextProperties.precision

    val roundingMode: RoundingMode
        get() = mathContextProperties.roundingMode


    @PostConstruct
    fun init() {
        GlobalMathContext.init(
            MathContext(precision, roundingMode)
        )
    }
}
