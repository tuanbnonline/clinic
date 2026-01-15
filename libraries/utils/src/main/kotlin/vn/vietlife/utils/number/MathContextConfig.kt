package vn.vietlife.utils.number

import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Configurable
import java.math.MathContext
import java.math.RoundingMode

@Configurable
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
