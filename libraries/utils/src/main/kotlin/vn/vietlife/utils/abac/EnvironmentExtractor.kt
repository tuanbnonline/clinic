package vn.vietlife.utils.abac

import org.springframework.stereotype.Component
import vn.vietlife.utils.RequestUtils
import java.time.LocalDate
import java.time.LocalTime

@Component
class EnvironmentExtractor(
    private val requestUtils: RequestUtils
) {

    fun extract(): Map<String, Any> =
        mapOf(
            "time" to LocalTime.now(),
            "date" to LocalDate.now(),
            "ip" to (requestUtils.request?.remoteAddr ?: ""),
            "host" to requestUtils.host,
            "uri" to (requestUtils.getRequestURI() ?: "")
        )
}
