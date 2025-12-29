package vn.vietlife.authservice.controller

import jakarta.servlet.http.HttpServletRequest
import org.springframework.web.bind.annotation.*
import vn.vietlife.authservice.payload.request.ChangePasswordRequest
import vn.vietlife.authservice.payload.request.LoginRequest
import vn.vietlife.authservice.payload.request.LogoutRequest
import vn.vietlife.authservice.payload.request.RefreshTokenRequest
import vn.vietlife.authservice.service.AuthenticateService
import vn.vietlife.authservice.service.UserService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authenticateService: AuthenticateService,
    private val userService: UserService
) {
    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginRequest, request: HttpServletRequest) =
        BaseResponse(authenticateService.login(loginRequest, request))

    @PostMapping("/internal/login")
    fun internalLogin(@RequestBody loginRequest: LoginRequest, request: HttpServletRequest) =
        BaseResponse(authenticateService.internalLogin(loginRequest, request))

    @PostMapping("/validate")
    fun validate(@RequestBody loginRequest: LoginRequest, request: HttpServletRequest) =
        BaseResponse(authenticateService.validate(loginRequest, request))

    @PostMapping("/logout")
    fun logout(@RequestHeader("Authorization") authorizationHeader: String, @RequestBody logoutRequest: LogoutRequest) =
        BaseResponse(authenticateService.logout(logoutRequest, authorizationHeader))

    @PostMapping("/refresh-token")
    fun refreshToken(
        @RequestHeader("Authorization") authorizationHeader: String,
        @RequestBody refreshTokenRequest: RefreshTokenRequest,
        request: HttpServletRequest
    ) =
        BaseResponse(authenticateService.refreshToken(refreshTokenRequest, request))


    @PostMapping("/change-password")
    fun changePassword(@RequestBody changePasswordRequest: ChangePasswordRequest) =
        BaseResponse(userService.changePassword(changePasswordRequest))

    @PostMapping("/change-password-other")
    fun changePasswordByOther(@RequestBody changePasswordRequest: ChangePasswordRequest) =
        BaseResponse(userService.changePasswordByOther(changePasswordRequest))
}