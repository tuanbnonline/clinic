package vn.vietlife.utils

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import org.springframework.web.util.ContentCachingRequestWrapper
import vn.vietlife.utils.string.toUuidOrNull
import java.util.*

@Component
class RequestUtils(
    private val jacksonObjectMapper: ObjectMapper,
    private val namedParameterJdbcTemplate: NamedParameterJdbcTemplate,
) {
    val request: HttpServletRequest?
        get() = (RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes)?.request

    val host: String
        get() {
            val proto = request?.getHeader("X-Forwarded-Proto") ?: "http"
            val forwardedHost = request?.getHeader("X-Forwarded-Host")
            val forwardedPort = request?.getHeader("X-Forwarded-Port")
            val hostHeader = request?.getHeader("Host")

            val host = forwardedHost ?: hostHeader ?: "localhost"

            val portSuffix = when {
                // Nếu forwardedHost đã có sẵn port (vd: example.com:8080) thì bỏ qua
                host.contains(":") -> ""
                // Nếu có X-Forwarded-Port và forwardedHost != null thì thêm
                !forwardedPort.isNullOrBlank() && forwardedHost != null -> ":$forwardedPort"
                else -> ""
            }

            return "$proto://$host$portSuffix"
        }

    val ipAddress: String
        get() {
            val headers = listOf(
                "X-Forwarded-For",
                "HTTP_X_FORWARDED_FOR",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP"
            )

            for (header in headers) {
                val ip = request?.getHeader(header)
                if (!ip.isNullOrBlank() && !"unknown".equals(ip, ignoreCase = true)) {
                    // X-Forwarded-For có thể chứa nhiều IP
                    return ip.split(",").first().trim()
                }
            }

            return request?.remoteAddr ?: ""
        }

    val userAgent: String
        get() = request?.getHeader("User-Agent") ?: ""

    fun getRequestURI() = request?.requestURI
    fun getHeader(name: String): String? = request?.getHeader(name)?.trim()?.takeIf { it.isNotEmpty() }

    fun getMetadata(): RequestMetadata? {
        val header = getHeader("X-Metadata") ?: return null
        return try {
            val decoded = Base64.getDecoder().decode(header)
            jacksonObjectMapper.readValue(decoded, RequestMetadata::class.java)
        } catch (ex: Exception) {
            throw ex
        }
    }

    fun getHeaders(): Map<String, Collection<String>> {
        val req = request ?: return emptyMap()
        return req.headerNames.asSequence()
            .associateWith { name -> listOf(req.getHeader(name)) }
    }

    fun toJson(): String {
        val requestPOJO = request?.let { req ->
            val wrappedRequest = req as? ContentCachingRequestWrapper
            val body = wrappedRequest?.contentAsString ?: ""
            RequestPOJO().apply {
                method = req.method
                uri = req.requestURI
                queryString = req.queryString
                clientIp = req.remoteAddr
                headers = getHeaders()
                this@apply.body = body
            }
        }
        return jacksonObjectMapper.writeValueAsString(requestPOJO)
    }

    fun getUserId(): UUID? = getHeader("X-User-Id")?.toUuidOrNull()
    fun getUsername(): String? = getHeader("X-Username")
    fun getSiteId(): UUID? = getHeader("X-Site-Id")?.toUuidOrNull()
    fun getSiteCode(): String? = getMetadata()?.siteCode
    fun getDepartmentId(): UUID? = getMetadata()?.departmentId
    fun getStorageId(): UUID? = getMetadata()?.storageId
    fun getEmployeeId(): UUID? = getMetadata()?.employeeId

    fun getRoles(): Set<UUID> {
        val sql = """
        SELECT DISTINCT sys_user_role.role_id
        FROM system.sys_user_role
        WHERE sys_user_role.user_id = :userId
          AND sys_user_role.site_id = :siteId
    """.trimIndent()

        val params = mapOf(
            "userId" to getUserId(),
            "siteId" to getSiteId()
        )

        val roleIds = namedParameterJdbcTemplate.query(
            sql,
            params
        ) { rs, _ ->
            rs.getObject("role_id", UUID::class.java)
        }
            .filterNotNull()
            .toSet()

        return roleIds
    }

    /**
     * Prefer `X-Metadata.menuId` (base64 JSON) when present, but remain backward-compatible
     * with clients/gateway that only send `X-Menu-Id`.
     */
    fun getMenuId(): UUID? = getMetadata()?.menuId ?: getHeader("X-Menu-Id")?.toUuidOrNull()
    fun getResourceCode(): String? = getMetadata()?.resourceCode ?: getHeader("X-Resource-Code")
    fun getTraceId(): UUID? = getHeader("X-Trace-Id")?.toUuidOrNull()
}

data class RequestMetadata(
    val departmentId: UUID?,
    val storageId: UUID?,
    val employeeId: UUID?,
    val menuId: UUID?,
    val siteCode: String?,
    val resourceCode: String?
)

class RequestPOJO {
    var method: String? = null
    var uri: String? = null
    var queryString: String? = null
    var clientIp: String? = null
    var headers: Map<String, Collection<String>>? = null
    var body: String? = null
}
