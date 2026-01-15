package vn.vietlife.authservice.utils

import jakarta.servlet.http.HttpServletRequest

class WebUtils {
    companion object {
        fun getClientIp(request: HttpServletRequest): String {
            val headers = listOf(
                "X-Forwarded-For",
                "HTTP_X_FORWARDED_FOR",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP"
            )

            for (header in headers) {
                val ip = request.getHeader(header)
                if (!ip.isNullOrBlank() && !"unknown".equals(ip, ignoreCase = true)) {
                    // X-Forwarded-For có thể chứa nhiều IP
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