package vn.vietlife.core.config

import org.springframework.data.domain.AuditorAware
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import java.util.*

@Component("auditorAware")
class EntityAuditing : AuditorAware<UUID> {
    override fun getCurrentAuditor(): Optional<UUID> {
        val attrs = RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes
            ?: return Optional.empty()
        val request = attrs.request
        val userId = request.getHeader("X-User-Id")
        return if (userId.isNullOrBlank()) {
            Optional.empty()
        } else {
            Optional.of(UUID.fromString(userId))
        }
    }
}