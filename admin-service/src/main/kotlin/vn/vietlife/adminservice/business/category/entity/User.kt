package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.UserLocaleEnumType
import vn.vietlife.core.config.enum.UserStatusEnumType
import vn.vietlife.core.config.enum.UserTypeEnumType
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType

@Entity
@Table(name = "sys_user")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Type(UserTypeEnumType::class)
    @Column(columnDefinition = "user_type")
    val userType: UserType = UserType.USER,
    val employeeId: Long? = null,
    val userTitle: String? = null,
    val avatar: String? = null,
    @Type(UserStatusEnumType::class)
    @Column(columnDefinition = "user_status")
    var status: UserStatus? = UserStatus.PENDING,
    @Type(UserLocaleEnumType::class)
    @Column(columnDefinition = "user_locale")
    val locale: UserLocale? = UserLocale.VIETNAMESE
) {
}