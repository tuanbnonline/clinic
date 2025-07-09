package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.config.UserLocaleConverter
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType

@Entity
@Table(name = "sys_user")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Enumerated(EnumType.STRING)
//    @Column(columnDefinition = "user_type")
    val userType: UserType = UserType.USER,
    val employeeId: Long? = null,
    val userTitle: String? = null,
    val avatar: String? = null,
    @Enumerated(EnumType.STRING)
//    @Column(columnDefinition = "user_status")
    var status: UserStatus? = UserStatus.PENDING,
    @Convert(converter = UserLocaleConverter::class)
    val locale: UserLocale? = UserLocale.VIETNAMESE
) {
}