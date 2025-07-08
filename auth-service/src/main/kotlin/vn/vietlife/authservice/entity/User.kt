package vn.vietlife.authservice.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.authservice.config.UserLocaleEnumType
import vn.vietlife.authservice.config.UserStatusEnumType
import vn.vietlife.authservice.config.UserTypeEnumType
import vn.vietlife.authservice.constants.UserConstants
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
    @Type(UserTypeEnumType::class)
    @Column(columnDefinition = "user_type")
    val userType: UserType = UserType.USER,
    val employeeId: Long? = null,
    val userTitle: String? = null,
    val avatar: String? = null,
    @Type(UserStatusEnumType::class)
    @Column(columnDefinition = "user_status")
    val status: UserStatus? = UserStatus.PENDING,
    @Type(UserLocaleEnumType::class)
    @Column(columnDefinition = "user_locale")
    val locale: UserLocale? = UserLocale.VIETNAMESE
) : BaseEntity() {
    fun initAdministrator(): User {
        return User(
            null,
            UserType.SYSTEM_ADMIN,
            null,
            UserConstants.ADMINISTRATOR_TITLE,
            "",
            UserStatus.ACTIVE,
            UserLocale.VIETNAMESE,
        )
    }
}