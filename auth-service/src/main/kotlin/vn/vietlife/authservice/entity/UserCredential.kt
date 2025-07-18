package vn.vietlife.authservice.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

@Entity
@Table(name = "sys_user_credential")
data class UserCredential(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    var userId: Long,
    @Column(unique = true)
    var username: String,
    var password: String,
    val activateToken: String? = null,
    val resetToken: String? = null,
    var lastLoginAt: LocalDateTime? = null,
    var lastLogoutAt: LocalDateTime? = null,
) : BaseEntity() {
}