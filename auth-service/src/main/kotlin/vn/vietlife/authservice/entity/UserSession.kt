package vn.vietlife.authservice.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.servlet.http.HttpServletRequest
import org.hibernate.annotations.Type
import vn.vietlife.authservice.payload.response.AuthenticatedUserDetails
import vn.vietlife.authservice.utils.WebUtils
import vn.vietlife.core.config.enum.PlatformEnumType
import vn.vietlife.core.constant.user.Platform
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.*

@Entity
@Table(schema = "system", name = "sys_user_session")
data class UserSession(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    val userId: UUID,
    @Column(unique = true, length = 512)
    val refreshToken: String,
    val ipAddress: String? = null,
    val userAgent: String? = null,
    val deviceId: String? = null,
    @Type(PlatformEnumType::class)
    @Column(columnDefinition = "system.platform")
    val platform: Platform? = null,
    val issuedAt: LocalDateTime = LocalDateTime.now(),
    val expiresAt: LocalDateTime,
    var revoked: Boolean = false
) : BaseEntity() {
    constructor(
        userDetails: AuthenticatedUserDetails,
        refreshToken: String,
        refreshExpirationMs: Long,
        request: HttpServletRequest
    ) : this(
        null,
        userDetails.userId!!,
        refreshToken,
        WebUtils.getClientIp(request),
        WebUtils.getUserAgent(request),
        null,
        Platform.WEB,
        LocalDateTime.now(),
        LocalDateTime.now().plus(refreshExpirationMs, ChronoUnit.MILLIS),
        false
    )

    constructor(userSession: UserSession, refreshToken: String, refreshExpirationMs: Long) : this(
        null,
        userSession.userId,
        refreshToken,
        userSession.ipAddress,
        userSession.userAgent,
        null,
        Platform.WEB,
        LocalDateTime.now(),
        LocalDateTime.now().plus(refreshExpirationMs, ChronoUnit.MILLIS),
        false
    )
}