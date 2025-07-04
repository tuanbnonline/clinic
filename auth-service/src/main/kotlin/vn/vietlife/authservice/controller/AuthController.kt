package vn.vietlife.authservice.controller

import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.authservice.payload.request.LoginRequest
import vn.vietlife.authservice.payload.response.AuthenticatedUserDetails
import vn.vietlife.authservice.payload.response.LoginResponse
import vn.vietlife.authservice.security.JwtService
import vn.vietlife.authservice.security.RestAuthenticationToken
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val jwtService: JwtService
) {
    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginRequest): BaseResponse {
        val authentication = authenticationManager.authenticate(
            RestAuthenticationToken(loginRequest.username, loginRequest.password)
        )

        SecurityContextHolder.getContext().authentication = authentication
        val userDetails = authentication.principal as AuthenticatedUserDetails

        val accessToken = jwtService.generateAccessToken(userDetails)
        val refreshToken = jwtService.generateRefreshToken(userDetails)

        return BaseResponse(LoginResponse(accessToken, refreshToken))
    }
}