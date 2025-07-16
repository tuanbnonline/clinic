package vn.vietlife.core.config

import jakarta.servlet.http.HttpServletRequest
import org.springframework.data.domain.AuditorAware
import org.springframework.stereotype.Component
import java.util.*

@Component("auditorAware")
class EntityAuditing(private val request: HttpServletRequest) : AuditorAware<Long> {
    override fun getCurrentAuditor(): Optional<Long> {
        val userId = request.getHeader("X-User-Id")
        return if (userId == null || userId.isEmpty()) {
            Optional.empty()
        } else {
            Optional.of(userId.toLong())
        }
    }
}