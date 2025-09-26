package vn.vietlife.utils

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import vn.vietlife.utils.string.toUuidOrNull
import java.util.*

@Component
class RequestUtils(
    private val jacksonObjectMapper: ObjectMapper
) {
    val request: HttpServletRequest?
        get() = (RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes)?.request

    val host: String
        get() {
            val forwardedHost = request?.getHeader("X-Forwarded-Host")
            val proto = request?.getHeader("X-Forwarded-Proto") ?: "http"
            val port = request?.getHeader("X-Forwarded-Port")
            val hostHeader = forwardedHost ?: request?.getHeader("Host")

            return buildString {
                append(proto)
                append("://")
                append(hostHeader ?: "localhost")
                if (!port.isNullOrBlank()) {
                    append(":$port")
                }
            }
        }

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

    fun getUserId(): UUID? = getHeader("X-User-Id")?.toUuidOrNull()
    fun getUsername(): String? = getHeader("X-Username")
    fun getSiteId(): UUID? = getHeader("X-Site-Id")?.toUuidOrNull()
    fun getSiteCode(): String? = getMetadata()?.siteCode
    fun getDepartmentId(): UUID? = getMetadata()?.departmentId
    fun getStorageId(): UUID? = getMetadata()?.storageId
    fun getEmployeeId(): UUID? = getMetadata()?.employeeId
}

data class RequestMetadata(
    val departmentId: UUID?,
    val storageId: UUID?,
    val employeeId: UUID?,
    val siteCode: String?,
)