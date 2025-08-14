package vn.vietlife.adminservice.business.category.entity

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
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType
import java.util.*

@Entity
@Table(name = "sys_user")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Type(UserTypeEnumType::class)
    @Column(columnDefinition = "system.user_type")
    val userType: UserType = UserType.USER,
    val employeeId: UUID? = null,
    val userTitle: String? = null,
    val avatar: String? = null,
    @Type(UserStatusEnumType::class)
    @Column(columnDefinition = "system.user_status")
    var status: UserStatus? = UserStatus.PENDING,
    @Type(UserLocaleEnumType::class)
    @Column(columnDefinition = "system.user_locale")
    val locale: UserLocale? = UserLocale.VIETNAMESE
) {
}