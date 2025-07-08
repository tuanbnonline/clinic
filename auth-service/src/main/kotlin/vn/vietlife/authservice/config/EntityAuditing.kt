package vn.vietlife.authservice.config

import org.springframework.data.domain.AuditorAware
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import vn.vietlife.authservice.payload.response.AuthenticatedUserDetails
import java.util.*

@Component("auditorAware")
class EntityAuditing() : AuditorAware<Long> {
    override fun getCurrentAuditor(): Optional<Long> {
        val authentication = SecurityContextHolder.getContext().authentication
        return if (authentication != null && authentication.isAuthenticated && authentication.principal is AuthenticatedUserDetails) {
            val user = authentication.principal as AuthenticatedUserDetails
            Optional.ofNullable(user.userId)
        } else {
            Optional.empty()
        }
    }
}