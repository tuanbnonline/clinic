package vn.vietlife.authservice.entity

import jakarta.persistence.*
import vn.vietlife.authservice.constants.UserLocale
import vn.vietlife.authservice.constants.UserStatus
import vn.vietlife.authservice.constants.UserType
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_user")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "user_type")
    val userType: UserType = UserType.USER,
    val employeeId: Long? = null,
    val userTitle: String? = null,
    val avatar: String? = null,
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "user_status")
    val status: UserStatus? = UserStatus.PENDING,
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "user_locale")
    val locale: UserLocale = UserLocale.VIETNAMESE
) : BaseEntity() {

}