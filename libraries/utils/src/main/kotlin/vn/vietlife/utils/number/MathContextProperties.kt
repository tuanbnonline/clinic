package vn.vietlife.utils.number

import org.springframework.boot.context.properties.ConfigurationProperties
import java.math.RoundingMode

@ConfigurationProperties(prefix = "math.context")
class MathContextProperties(
    val precision: Int = 34,
    val roundingMode: RoundingMode = RoundingMode.HALF_UP,
    val scale: Int = 2,
)
