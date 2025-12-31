package vn.vietlife.abacservice.utils

import jakarta.servlet.http.HttpServletRequest

class WebUtils {
    companion object {
        fun getClientIp(request: HttpServletRequest): String {
            val headers = listOf(
                "X-Forwarded-For",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
            )
            for (header in headers) {
                val ip = request.getHeader(header)
                if (!ip.isNullOrBlank() && !"unknown".equals(ip, ignoreCase = true)) {
                    return ip.split(",").first().trim()
                }
            }
            return request.remoteAddr
        }

        fun getUserAgent(request: HttpServletRequest): String {
            return request.getHeader("User-Agent")
        }

    }
}