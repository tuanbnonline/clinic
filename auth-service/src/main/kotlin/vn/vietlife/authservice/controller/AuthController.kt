package vn.vietlife.authservice.controller

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.web.bind.annotation.*
import vn.vietlife.authservice.payload.request.ChangePasswordRequest
import vn.vietlife.authservice.payload.request.LoginRequest
import vn.vietlife.authservice.payload.request.SetDepartmentStorageRequest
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
    fun login(@RequestBody loginRequest: LoginRequest, request: HttpServletRequest, response: HttpServletResponse) =
        BaseResponse(authenticateService.login(loginRequest, request, response))

    @PostMapping("/internal/login")
    fun internalLogin(@RequestBody loginRequest: LoginRequest, request: HttpServletRequest) =
        BaseResponse(authenticateService.internalLogin(loginRequest, request))

    @PostMapping("/validate")
    fun validate(@RequestBody loginRequest: LoginRequest, request: HttpServletRequest) =
        BaseResponse(authenticateService.validate(loginRequest, request))

    @PostMapping("/logout")
    fun logout(
        @CookieValue(name = "refreshToken", required = false) refreshToken: String?,
        response: HttpServletResponse
    ) =
        BaseResponse(
            authenticateService.logout(
                refreshToken ?: throw IllegalArgumentException("Không tìm thấy refresh token"),
                response
            )
        )

    @PostMapping("/refresh-token")
    fun refreshToken(
        @CookieValue(name = "refreshToken", required = false) refreshToken: String?,
        request: HttpServletRequest,
        response: HttpServletResponse
    ) =
        BaseResponse(
            authenticateService.refreshToken(
                refreshToken ?: throw IllegalArgumentException("Không tìm thấy refresh token"), request, response
            )
        )


    @PostMapping("/change-password")
    fun changePassword(@RequestBody changePasswordRequest: ChangePasswordRequest) =
        BaseResponse(userService.changePassword(changePasswordRequest))

    @PostMapping("/change-password-other")
    fun changePasswordByOther(@RequestBody changePasswordRequest: ChangePasswordRequest) =
        BaseResponse(userService.changePasswordByOther(changePasswordRequest))

    @PostMapping("/set-department-storage")
    fun setDepartmentStorage(
        @RequestBody request: SetDepartmentStorageRequest,
        response: HttpServletResponse
    ) = BaseResponse(
        authenticateService.setDepartmentStorage(
            request.departmentId,
            request.storageId,
            response
        )
    )
}