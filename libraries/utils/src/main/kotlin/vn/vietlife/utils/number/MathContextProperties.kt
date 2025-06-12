package vn.vietlife.utils.number

import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import java.math.RoundingMode

@ConfigurationPropertiesScan
data class MathContextProperties(
    val precision: Int = 5,
    val roundingMode: RoundingMode = RoundingMode.HALF_UP
)
