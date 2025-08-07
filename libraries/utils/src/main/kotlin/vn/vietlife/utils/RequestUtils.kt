package vn.vietlife.utils

import jakarta.servlet.http.HttpServletRequest
import org.springframework.stereotype.Component

@Component
class RequestUtils(
    private val request: HttpServletRequest
) {

    fun getHeader(name: String): String? {
        return request.getHeader(name)?.takeIf { it.isNotBlank() }
    }

    fun getUserId(): Long? {
        return getHeader("X-User-Id")?.toLongOrNull()
    }

    fun getSiteId(): Long? {
        return getHeader("X-Site-Id")?.toLongOrNull()
    }

    fun getUsername(): String? {
        return getHeader("X-Username")
    }
}