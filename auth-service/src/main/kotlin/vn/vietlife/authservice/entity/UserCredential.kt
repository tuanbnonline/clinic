package vn.vietlife.authservice.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "system", name = "sys_user_credential")
data class UserCredential(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    var userId: UUID,
    @Column(unique = true)
    var username: String,
    var password: String,
    val activateToken: String? = null,
    val resetToken: String? = null,
    var lastLoginAt: LocalDateTime? = null,
    var lastLogoutAt: LocalDateTime? = null,
) : BaseEntity()