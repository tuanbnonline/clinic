package vn.vietlife.utils.auth

import org.springframework.stereotype.Component
import vn.vietlife.core.constant.user.UserType

@Component("authz")
class AuthzUtil {

    companion object {
        private val ADMIN_ROLES = setOf(
            UserType.SYSTEM_ADMIN
        )

        fun isAdmin(userType: UserType): Boolean {
            return userType in ADMIN_ROLES
        }
    }
}