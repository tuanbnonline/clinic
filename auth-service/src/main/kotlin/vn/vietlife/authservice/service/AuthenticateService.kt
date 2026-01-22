package vn.vietlife.authservice.service

import io.jsonwebtoken.ExpiredJwtException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseCookie
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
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

    @Value("\${jwt.refreshExpirationMilliseconds}") private val refreshExpirationMs: Long,
    @Value("\${jwt.refreshGraceWindowSeconds}") private val refreshGraceSeconds: Long
) {
    fun validate(loginRequest: LoginRequest, request: HttpServletRequest): LoginValidateResponse? {
        val authentication = authenticationManager.authenticate(
            RestAuthenticationToken(loginRequest.username, loginRequest.password)
        )

        val userDetails = authentication.principal as AuthenticatedUserDetails
        val userId = userDetails.userId

        return userService.findUserSiteDepartmentStorage(userId)
    }

    @Transactional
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

    @Transactional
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

    @Transactional
    fun refreshToken(refreshToken: String, request: HttpServletRequest, response: HttpServletResponse): LoginResponse {
        val userSession = userSessionService.findByRefreshToken(refreshToken)
            ?: throw UserSessionValidateException("sessionInvalid", "Refresh token is invalid or revoked.")
        validateUserSession(userSession, request)

        if (userSession.revoked) {
            val replacedSessionId = userSession.sessionReplaced
                ?: throw UserSessionValidateException(
                    "invalidState",
                    "Replaced session not found"
                )

            val replacedSession = userSessionService.getById(replacedSessionId)

            return refreshTokenResponse(replacedSession, response)
        }

        val now = LocalDateTime.now()
        val userDetails = userService.findUserDetail(userSession.userId)
        val claimsRefreshToken = jwtService.parseToken(refreshToken)
        val userSiteId = (claimsRefreshToken["siteId"] as String?)?.toUuidOrNull()
        (userDetails as AuthenticatedUserDetails).apply {
            siteId = userSiteId
        }
        val newRefreshToken = jwtService.generateRefreshToken(userDetails)
        val newSession = UserSession(userSession, newRefreshToken, refreshExpirationMs)

        try {
            userSessionService.saveUserSession(newSession)
        } catch (e: DataIntegrityViolationException) {
            val refreshed = userSessionService.findByRefreshToken(refreshToken)
                ?: throw e

            if (refreshed.revoked && refreshed.sessionReplaced != null) {
                val replaced = userSessionService.getById(refreshed.sessionReplaced!!)
                return refreshTokenResponse(replaced, response)
            }
            throw e
        }

        userSession.apply {
            revoked = true
            revokedType = "ROTATED"
            graceUtil = now.plusSeconds(refreshGraceSeconds)
            sessionReplaced = newSession.id
        }
        userSessionService.saveUserSession(userSession)

        return refreshTokenResponse(newSession, response)
    }

    private fun validateUserSession(userSession: UserSession, request: HttpServletRequest) {
        val now = LocalDateTime.now()
        if (userSession.expiresAt.isBefore(now)) {
            throw UserSessionValidateException("userSessionExpired", "Session expired")
        }

        if (userSession.ipAddress != requestUtils.ipAddress || userSession.userAgent != requestUtils.userAgent) {
            throw UserSessionValidateException("userSessionIpAgentMismatch", "Refresh denied due to device or IP mismatch")
        }

        if (userSession.revoked) {
            if (userSession.graceUtil != null && now.isBefore(userSession.graceUtil)) {
                return
            }
            userSessionService.revokeByUserId(userSession.userId, "REUSE_DETECTED")

            throw UserSessionValidateException(
                "refreshReuseDetected",
                "Refresh token reuse detected. All sessions revoked."
            )
        }
    }

    fun refreshTokenResponse(
        session: UserSession,
        response: HttpServletResponse
    ): LoginResponse {

        val userDetails = userService.findUserDetail(session.userId)
        val claimsRefreshToken = jwtService.parseToken(session.refreshToken)
        val userSiteId = (claimsRefreshToken["siteId"] as String?)?.toUuidOrNull()
        (userDetails as AuthenticatedUserDetails).apply {
            siteId = userSiteId
        }
        val expireDate = jwtService.getExpirationDate()
        val accessToken = jwtService.generateAccessToken(expireDate, userDetails)

        val cookie = ResponseCookie.from("refreshToken", session.refreshToken)
            .httpOnly(true)
            .secure(false)
            .sameSite("Lax")
            .path("/")
            .maxAge(Duration.ofDays(1))
            .build()

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString())

        val userSiteMenus = adminClient.getUserMenu(session.userId, userSiteId!!).data

        return LoginResponse(
            accessToken,
            "",
            expireDate = expireDate,
            userDetails.toUserLoginResponse(userSiteMenus),
            userSiteMenus?.menus
        )
    }

}