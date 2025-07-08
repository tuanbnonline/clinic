package vn.vietlife.authservice.security

import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.core.userdetails.UserDetails

class RestAuthenticationToken : AbstractAuthenticationToken {

    private val principal: Any
    private val credentials: Any?

    constructor(username: String, password: String) : super(emptyList()) {
        this.principal = username
        this.credentials = password
        this.isAuthenticated = false
    }

    constructor(userDetails: UserDetails) : super(userDetails.authorities) {
        this.principal = userDetails
        this.credentials = userDetails.password
        this.isAuthenticated = true
    }

    override fun getPrincipal(): Any = principal

    override fun getCredentials(): Any? = credentials
}
