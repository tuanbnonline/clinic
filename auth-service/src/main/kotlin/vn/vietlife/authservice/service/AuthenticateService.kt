package vn.vietlife.authservice.service

import io.jsonwebtoken.ExpiredJwtException
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import vn.vietlife.authservice.entity.UserSession
import vn.vietlife.authservice.exception.UserSessionValidateException
import vn.vietlife.authservice.payload.request.LoginRequest
import vn.vietlife.authservice.payload.request.LogoutRequest
import vn.vietlife.authservice.payload.request.RefreshTokenRequest
import vn.vietlife.authservice.payload.response.AuthenticatedUserDetails
import vn.vietlife.authservice.payload.response.LoginResponse
import vn.vietlife.authservice.payload.response.LoginValidateResponse
import vn.vietlife.authservice.security.JwtService
import vn.vietlife.authservice.security.RestAuthenticationToken
import vn.vietlife.authservice.utils.WebUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.string.toUuidOrNull
import java.time.LocalDateTime

@Service
class AuthenticateService(
    private val userService: UserService,
    private val userCredentialService: UserCredentialService,
    private val userSessionService: UserSessionService,
    private val authenticationManager: AuthenticationManager,
    private val jwtService: JwtService,
    private val adminClient: AdminClient,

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

    fun login(loginRequest: LoginRequest, request: HttpServletRequest): LoginResponse {
        val authentication = authenticationManager.authenticate(
            RestAuthenticationToken(loginRequest.username, loginRequest.password)
        )

        SecurityContextHolder.getContext().authentication = authentication
        val userDetails = (authentication.principal as AuthenticatedUserDetails).apply {
            siteId = loginRequest.siteId
            departmentId = loginRequest.departmentId
        }

        val accessToken = jwtService.generateAccessToken(userDetails)
        val refreshToken = jwtService.generateRefreshToken(userDetails)

        val userCredential = userCredentialService.findUserCredential(loginRequest.username)
        userCredential?.lastLoginAt = LocalDateTime.now()
        userCredentialService.saveUserCredential(userCredential!!)

        val userSession = UserSession(userDetails, refreshToken, refreshExpirationMs, request)
        userSessionService.saveUserSession(userSession)

        val userSiteMenus = adminClient.getUserMenu(userSession.userId, loginRequest.siteId!!).data
        return LoginResponse(
            accessToken,
            refreshToken,
            userDetails.toUserLoginResponse(userSiteMenus),
            userSiteMenus?.menus
        )
    }

    fun logout(logoutRequest: LogoutRequest, accessToken: String) {
        val username = try {
            jwtService.extractUsername(accessToken)
        } catch (e: ExpiredJwtException) {
            e.claims.subject
        }

        val userCredential = userCredentialService.findUserCredential(username)
        if (userCredential != null) {
            userCredential.lastLogoutAt = LocalDateTime.now()
            userCredentialService.saveUserCredential(userCredential)
        }

        userSessionService.revokedSession(logoutRequest.refreshToken)
    }

    fun refreshToken(refreshTokenRequest: RefreshTokenRequest, request: HttpServletRequest): LoginResponse {
        val userSession = userSessionService.findByRefreshToken(refreshTokenRequest.refreshToken)
            ?: throw UserSessionValidateException("sessionInvalid", "Invalid token")

        validateUserSession(userSession, request)

        userSession.revoked = true
        userSessionService.saveUserSession(userSession)

        val userDetails = userService.findUserDetail(userSession.userId)
        val claimsRefreshToken = jwtService.parseToken(refreshTokenRequest.refreshToken)
        val userSiteId = (claimsRefreshToken["siteId"] as String?)?.toUuidOrNull()
        (userDetails as AuthenticatedUserDetails).apply {
            siteId = userSiteId
            departmentId = (claimsRefreshToken["departmentId"] as String?)?.toUuidOrNull()
        }
        val newRefreshToken = jwtService.generateRefreshToken(userDetails)

        val newSession = UserSession(userSession, newRefreshToken, refreshExpirationMs)
        userSessionService.saveUserSession(newSession)

        val newAccessToken = jwtService.generateAccessToken(userDetails)

        val userSiteMenus = adminClient.getUserMenu(userSession.userId, userSiteId!!).data

        return LoginResponse(
            newAccessToken,
            newRefreshToken,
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

        val requestIp = WebUtils.getClientIp(request)
        val userAgent = WebUtils.getUserAgent(request)
        if (userSession.ipAddress != requestIp || userSession.userAgent != userAgent) {
            throw UserSessionValidateException("ipAgentMismatch", "Refresh denied due to device or IP mismatch")
        }
    }
}