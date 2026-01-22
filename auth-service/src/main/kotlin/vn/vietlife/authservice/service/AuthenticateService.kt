package vn.vietlife.authservice.service

import io.jsonwebtoken.ExpiredJwtException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseCookie
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import vn.vietlife.authservice.entity.UserSession
import vn.vietlife.authservice.exception.UserSessionValidateException
import vn.vietlife.authservice.payload.request.LoginRequest
import vn.vietlife.authservice.payload.response.AuthenticatedUserDetails
import vn.vietlife.authservice.payload.response.LoginResponse
import vn.vietlife.authservice.payload.response.LoginValidateResponse
import vn.vietlife.authservice.payload.response.UserLoginResponse
import vn.vietlife.authservice.security.JwtService
import vn.vietlife.authservice.security.RestAuthenticationToken
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.string.toUuidOrNull
import java.time.Duration
import java.time.LocalDateTime
import java.util.*

@Service
class AuthenticateService(
    private val userService: UserService,
    private val userCredentialService: UserCredentialService,
    private val userSessionService: UserSessionService,
    private val authenticationManager: AuthenticationManager,
    private val jwtService: JwtService,
    private val adminClient: AdminClient,
    private val requestUtils: RequestUtils,

    @Value("\${jwt.refreshExpirationMilliseconds}") private val refreshExpirationMs: Long
) {
    fun validate(loginRequest: LoginRequest, request: HttpServletRequest): LoginValidateResponse? {
        val authentication = authenticationManager.authenticate(
            RestAuthenticationToken(loginRequest.username, loginRequest.password)
        )

        val userDetails = authentication.principal as AuthenticatedUserDetails
        val userId = userDetails.userId

        return userService.findUserSiteDepartmentStorage(userId)
    }

    fun login(loginRequest: LoginRequest, request: HttpServletRequest, response: HttpServletResponse): LoginResponse {
        val authentication = authenticationManager.authenticate(
            RestAuthenticationToken(loginRequest.username, loginRequest.password)
        )

        SecurityContextHolder.getContext().authentication = authentication
        val userDetails = (authentication.principal as AuthenticatedUserDetails).apply {
            siteId = loginRequest.siteId
            departmentId = loginRequest.departmentId
        }

        val expireDate = jwtService.getExpirationDate()
        val accessToken = jwtService.generateAccessToken(expireDate, userDetails)
        val refreshToken = jwtService.generateRefreshToken(userDetails)

        val userCredential = userCredentialService.findUserCredential(loginRequest.username)
        userCredential?.lastLoginAt = LocalDateTime.now()
        userCredentialService.saveUserCredential(userCredential!!)

        val userSession = UserSession(userDetails, refreshToken, refreshExpirationMs, requestUtils)
        userSessionService.saveUserSession(userSession)

        val responseCookie = ResponseCookie.from("refreshToken", refreshToken)
            .httpOnly(true)
            .secure(false)        // BẮT BUỘC khi dùng HTTPS
            .sameSite("Lax")  // hoặc Lax
            .path("/")
            .maxAge(Duration.ofDays(1))
            .build()

        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString())

        val userSiteMenus = adminClient.getUserMenu(userSession.userId, loginRequest.siteId!!).data
        return LoginResponse(
            accessToken,
            "",
            expireDate = expireDate,
            userDetails.toUserLoginResponse(userSiteMenus),
            userSiteMenus?.menus
        )
    }

    fun internalLogin(loginRequest: LoginRequest, request: HttpServletRequest): LoginResponse {
        val authentication = authenticationManager.authenticate(
            RestAuthenticationToken(loginRequest.username, loginRequest.password)
        )

        SecurityContextHolder.getContext().authentication = authentication
        val userDetails = (authentication.principal as AuthenticatedUserDetails).apply {
            siteId = loginRequest.siteId
            departmentId = loginRequest.departmentId
        }

        val expireDate = jwtService.getExpirationDate()
        val accessToken = jwtService.generateAccessToken(expireDate, userDetails)
        val refreshToken = jwtService.generateRefreshToken(userDetails)

        val userCredential = userCredentialService.findUserCredential(loginRequest.username)
        userCredential?.lastLoginAt = LocalDateTime.now()
        userCredentialService.saveUserCredential(userCredential!!)

        val userSession = UserSession(userDetails, refreshToken, refreshExpirationMs, requestUtils)
        userSessionService.saveUserSession(userSession)

        return LoginResponse(
            accessToken,
            refreshToken,
            expireDate = expireDate,
            user = UserLoginResponse(
                userCredential.userId,
                username = userCredential.username,
            )

        )
    }


    fun logout(refreshToken: String, response: HttpServletResponse) {
        val userId = try {
            jwtService.extractUserId(refreshToken)
        } catch (e: ExpiredJwtException) {
            e.claims.subject
        } as UUID

        val userCredential = userCredentialService.findByUserId(userId)
        if (userCredential != null) {
            userCredential.lastLogoutAt = LocalDateTime.now()
            userCredentialService.saveUserCredential(userCredential)
        }

        userSessionService.revokedSession(refreshToken)

        val responseCookie = ResponseCookie.from("refreshToken", "")
            .httpOnly(true)
            .secure(false)
            .sameSite("Lax")
            .maxAge(0) // Xóa cookie
            .path("/")
            .build()

        response.addHeader("Set-Cookie", responseCookie.toString())
    }

    fun refreshToken(refreshToken: String, request: HttpServletRequest, response: HttpServletResponse): LoginResponse {
        val userSession = userSessionService.findByRefreshToken(refreshToken)
            ?: throw UserSessionValidateException("sessionInvalid", "Refresh token is invalid or revoked.")

        validateUserSession(userSession, request)

        val userDetails = userService.findUserDetail(userSession.userId)
        val claimsRefreshToken = jwtService.parseToken(refreshToken)
        val userSiteId = (claimsRefreshToken["siteId"] as String?)?.toUuidOrNull()
        (userDetails as AuthenticatedUserDetails).apply {
            siteId = userSiteId
            departmentId = (claimsRefreshToken["departmentId"] as String?)?.toUuidOrNull()
        }

        var finalRefreshToken = refreshToken
        if (jwtService.extractExpirationAt(refreshToken).before(Date())) {
            userSession.revoked = true
            userSession.revokedType = "REFRESH_TOKEN"
            userSessionService.saveUserSession(userSession)

            val newRefreshToken = jwtService.generateRefreshToken(userDetails)
            finalRefreshToken = newRefreshToken

            val newSession = UserSession(userSession, newRefreshToken, refreshExpirationMs)
            userSessionService.saveUserSession(newSession)
        }

        val expireDate = jwtService.getExpirationDate()

        val newAccessToken = jwtService.generateAccessToken(expireDate, userDetails)

        val userSiteMenus = adminClient.getUserMenu(userSession.userId, userSiteId!!).data

        val responseCookie = ResponseCookie.from("refreshToken", finalRefreshToken)
            .httpOnly(true)
            .secure(false)
            .sameSite("Lax")
            .path("/")
            .maxAge(Duration.ofDays(1))
            .build()

        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString())

        return LoginResponse(
            newAccessToken,
            "",
            expireDate = expireDate,
            userDetails.toUserLoginResponse(userSiteMenus),
            userSiteMenus?.menus
        )
    }

    private fun validateUserSession(userSession: UserSession, request: HttpServletRequest) {
        if (userSession.revoked) {
            throw UserSessionValidateException("revoked", "Session revoked")
        }

        if (userSession.expiresAt.isBefore(LocalDateTime.now())) {
            throw UserSessionValidateException("expired", "Session expired")
        }

        if (userSession.ipAddress != requestUtils.ipAddress || userSession.userAgent != requestUtils.userAgent) {
            throw UserSessionValidateException("ipAgentMismatch", "Refresh denied due to device or IP mismatch")
        }
    }
}