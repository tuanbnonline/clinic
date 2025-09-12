package vn.vietlife.utils

import jakarta.servlet.http.HttpServletRequest
import org.springframework.stereotype.Component
import vn.vietlife.utils.string.toUuidOrNull
import java.util.*

@Component
class RequestUtils(
    private val request: HttpServletRequest
) {
    fun getHeader(name: String): String? =
        request.getHeader(name)?.trim()?.takeIf { it.isNotEmpty() }

    fun getUserId(): UUID? =
        getHeader("X-User-Id")?.toUuidOrNull()

    fun getSiteId(): UUID? =
        getHeader("X-Site-Id")?.toUuidOrNull()

    fun getUsername(): String? =
        getHeader("X-Username")
    fun getHeaders(): Map<String, Any?> {
        val header = mutableMapOf<String, Any?>()
        header["X-User-Id"] = getUserId()
        header["X-Site-Id"] = getSiteId()

        return header
    }
}