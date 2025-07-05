package vn.vietlife.authservice.controller

import jakarta.servlet.http.HttpServletRequest
import org.springframework.web.bind.annotation.*
import vn.vietlife.authservice.payload.request.LoginRequest
import vn.vietlife.authservice.payload.request.LogoutRequest
import vn.vietlife.authservice.service.AuthenticateService

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authenticateService: AuthenticateService
) {
    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginRequest, request: HttpServletRequest) =
        authenticateService.login(loginRequest, request)

    @PostMapping("/logout")
    fun logout(@RequestHeader("Authorization") authorizationHeader: String, @RequestBody logoutRequest: LogoutRequest) =
        authenticateService.logout(logoutRequest, authorizationHeader)

    @PostMapping("/refresh-token")
    fun refreshToken(
        @RequestHeader("Authorization") authorizationHeader: String,
        @RequestBody logoutRequest: LogoutRequest,
        request: HttpServletRequest
    ) =
        authenticateService.refreshToken(logoutRequest, request)
}