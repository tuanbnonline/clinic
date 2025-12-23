package vn.vietlife.authservice.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.UserLocaleEnumType
import vn.vietlife.core.config.enum.UserStatusEnumType
import vn.vietlife.core.config.enum.UserTypeEnumType
import vn.vietlife.core.constant.user.UserConstants
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "system", name = "sys_user")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    @Type(UserTypeEnumType::class)
    @Column(columnDefinition = "system.user_type")
    val userType: UserType = UserType.USER,
    val employeeId: UUID? = null,
    val userTitle: String? = null,
    val avatar: String? = null,
    @Type(UserStatusEnumType::class)
    @Column(columnDefinition = "system.user_status")
    val status: UserStatus? = UserStatus.PENDING,
    @Type(UserLocaleEnumType::class)
    @Column(columnDefinition = "system.user_locale")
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