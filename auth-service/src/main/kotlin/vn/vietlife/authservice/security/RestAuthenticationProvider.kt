package vn.vietlife.authservice.security

import org.springframework.security.authentication.AuthenticationProvider
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.Authentication
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import vn.vietlife.authservice.payload.response.AuthenticatedUserDetails
import vn.vietlife.authservice.service.UserService

@Component
class RestAuthenticationProvider(
    private val userService: UserService,
    private val passwordEncoder: PasswordEncoder
) : AuthenticationProvider {

    override fun authenticate(authentication: Authentication?): Authentication {
        val username = authentication?.principal as String
        val password = authentication.credentials as String

        // Tìm kiếm người dùng từ cơ sở dữ liệu
        val user = userService.loadUserByUsername(username) as AuthenticatedUserDetails

        // So sánh mật khẩu
        if (passwordEncoder.matches(password, user.password)) {
            // Mật khẩu đúng, trả về đối tượng Authentication
            return RestAuthenticationToken(user).apply {
                this.isAuthenticated = true
            }
        } else {
            throw BadCredentialsException("Invalid username or password")
        }
    }

    override fun supports(authentication: Class<*>?): Boolean {
        return authentication == RestAuthenticationToken::class.java
    }
}
