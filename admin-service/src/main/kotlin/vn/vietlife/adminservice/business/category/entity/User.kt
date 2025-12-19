package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.UserLocaleEnumType
import vn.vietlife.core.config.enum.UserStatusEnumType
import vn.vietlife.core.config.enum.UserTypeEnumType
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType
import vn.vietlife.sercurity.resource.ResourceDef
import java.util.*

@ResourceDef(code = "USER", name = "Người dùng")
@Entity
@Table(schema = "system", name = "sys_user")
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
    val locale: UserLocale? = UserLocale.VIETNAMESE,
)