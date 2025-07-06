package vn.vietlife.authservice.entity

import jakarta.persistence.*
import jakarta.servlet.http.HttpServletRequest
import org.hibernate.annotations.Type
import vn.vietlife.authservice.config.PlatformEnumType
import vn.vietlife.authservice.config.UserStatusEnumType
import vn.vietlife.authservice.constants.Platform
import vn.vietlife.authservice.payload.response.AuthenticatedUserDetails
import vn.vietlife.authservice.utils.WebUtils
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Entity
@Table(name = "sys_user_session")
data class UserSession(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val userId: Long,
    @Column(unique = true)
    val refreshToken: String,
    val ipAddress: String? = null,
    val userAgent: String? = null,
    val deviceId: String? = null,
    @Type(PlatformEnumType::class)
    @Column(columnDefinition = "platform")
    val platform: Platform? = null,
    val issuedAt: LocalDateTime = LocalDateTime.now(),
    val expiresAt: LocalDateTime,
    var revoked: Boolean = false
) : BaseEntity() {
    constructor(userDetails: AuthenticatedUserDetails, refreshToken: String, request: HttpServletRequest) : this(
        null,
        userDetails.userId!!,
        refreshToken,
        WebUtils.getClientIp(request),
        WebUtils.getUserAgent(request),
        null,
        Platform.WEB,
        LocalDateTime.now(),
        LocalDateTime.now().plus(500, ChronoUnit.MILLIS),
        false
    )

    constructor(userSession: UserSession, refreshToken: String) : this(
        null,
        userSession.userId,
        refreshToken,
        userSession.ipAddress,
        userSession.userAgent,
        null,
        Platform.WEB,
        LocalDateTime.now(),
        LocalDateTime.now().plus(500, ChronoUnit.MILLIS),
        false
    )
}