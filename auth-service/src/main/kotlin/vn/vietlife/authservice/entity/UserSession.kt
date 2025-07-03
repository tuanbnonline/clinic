package vn.vietlife.authservice.entity

import jakarta.persistence.*
import vn.vietlife.authservice.constants.Platform
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

@Entity
@Table(name = "sys_user_session")
data class UserSession(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val userId: Long,
    val refreshToken: String,
    val ipAddress: String? = null,
    val userAgent: String? = null,
    val deviceId: String? = null,
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "platform")
    val platform: Platform? = null,
    val issuedAt: LocalDateTime = LocalDateTime.now(),
    val expiresAt: LocalDateTime,
    val revoked: Boolean = false
) : BaseEntity() {

}