package vn.vietlife.authservice.security

import org.springframework.security.authentication.AbstractAuthenticationToken

class RestAuthenticationToken(
    private val username: String,
    private val password: String
) : AbstractAuthenticationToken(emptyList()) {

    init {
        this.isAuthenticated = false
    }

    override fun getCredentials(): Any {
        return password
    }

    override fun getPrincipal(): Any {
        return username
    }
}