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

        // ✅ Set cookie cho refreshToken (httpOnly=true, maxAge=1 ngày)
        setCookie(response, "refreshToken", refreshToken, maxAgeDays = 1, httpOnly = true)

        // ✅ Set cookie cho departmentId (httpOnly=true vì frontend không đọc từ cookie)
        setCookie(response, "departmentId", loginRequest.departmentId?.toString(), httpOnly = true)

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

        // ✅ Xóa cookie refreshToken bằng setCookie helper (value=null để xóa)
        setCookie(response, "refreshToken", null, httpOnly = true)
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

            return refreshTokenResponse(replacedSession, request, response)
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
                return refreshTokenResponse(replaced, request, response)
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

        return refreshTokenResponse(newSession, request, response)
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

    // ✅ Helper method để đọc cookie từ request
    private fun getCookieValue(request: HttpServletRequest, name: String): String? {
        return request.cookies?.find { it.name == name }?.value
    }

    // ✅ Helper method để set cookie
    // httpOnly: true cho refreshToken (bảo mật), false cho departmentId/storageId (nếu frontend cần đọc)
    private fun setCookie(response: HttpServletResponse, name: String, value: String?, maxAgeDays: Long = 365, httpOnly: Boolean = true) {
        if (value == null) {
            // ✅ Xóa cookie nếu value là null
            val cookie = ResponseCookie.from(name, "")
                .httpOnly(httpOnly)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build()
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString())
        } else {
            val cookie = ResponseCookie.from(name, value)
                .httpOnly(httpOnly)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(maxAgeDays))
                .build()
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString())
        }
    }

    /**
     * ✅ Set departmentId và storageId vào cookie
     * httpOnly=true vì frontend không đọc từ cookie, chỉ backend đọc để trả về trong response
     */
    fun setDepartmentStorage(
        departmentId: UUID?,
        storageId: UUID?,
        response: HttpServletResponse
    ): Map<String, Any> {
        setCookie(response, "departmentId", departmentId?.toString(), httpOnly = true)
        setCookie(response, "storageId", storageId?.toString(), httpOnly = true)
        return mapOf(
            "departmentId" to (departmentId?.toString() ?: ""),
            "storageId" to (storageId?.toString() ?: "")
        )
    }

    fun refreshTokenResponse(
        session: UserSession,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): LoginResponse {

        val userDetails = userService.findUserDetail(session.userId)
        val claimsRefreshToken = jwtService.parseToken(session.refreshToken)
        val userSiteId = (claimsRefreshToken["siteId"] as String?)?.toUuidOrNull()
        
        // ✅ Đọc departmentId và storageId từ cookie
        val departmentIdFromCookie = getCookieValue(request, "departmentId")?.toUuidOrNull()
        val storageIdFromCookie = getCookieValue(request, "storageId")?.toUuidOrNull()
        
        (userDetails as AuthenticatedUserDetails).apply {
            siteId = userSiteId
            departmentId = departmentIdFromCookie
        }
        val expireDate = jwtService.getExpirationDate()
        val accessToken = jwtService.generateAccessToken(expireDate, userDetails)

        // ✅ Set cookie cho refreshToken (httpOnly=true, maxAge=1 ngày)
        setCookie(response, "refreshToken", session.refreshToken, maxAgeDays = 1, httpOnly = true)

        val userSiteMenus = adminClient.getUserMenu(session.userId, userSiteId!!).data
        
        // ✅ Lấy thông tin site, department, storage từ database
        val userSiteDepartmentStorage = userService.findUserSiteDepartmentStorage(session.userId)
        val siteName = userSiteDepartmentStorage?.sites?.find { it.getId() == userSiteId }?.getName()
        val departmentName = userSiteDepartmentStorage?.departments?.find { it.getId() == departmentIdFromCookie }?.getName()
        val storageName = userSiteDepartmentStorage?.storages?.find { it.getId() == storageIdFromCookie }?.getName()

        // ✅ Set cookie cho departmentId và storageId (httpOnly=true vì frontend không đọc từ cookie)
        setCookie(response, "departmentId", departmentIdFromCookie?.toString(), httpOnly = true)
        setCookie(response, "storageId", storageIdFromCookie?.toString(), httpOnly = true)

        return LoginResponse(
            accessToken,
            "",
            expireDate = expireDate,
            userDetails.toUserLoginResponse(userSiteMenus, siteName, departmentName, storageIdFromCookie, storageName),
            userSiteMenus?.menus
        )
    }

}