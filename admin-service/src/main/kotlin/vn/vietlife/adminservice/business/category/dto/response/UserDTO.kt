package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.User}
 */
data class UserDTO(
    val id: UUID? = null,
    val userType: UserType? = null,
    val employeeId: UUID? = null,
    val userTitle: String? = null,
    val avatar: String? = null,
    val status: UserStatus? = null,
    val locale: UserLocale? = null,

    val employeeName: String? = null,
) : Serializable {
    constructor(user: User, employee: Employee?) : this(
        id = user.id,
        userType = user.userType,
        employeeId = user.employeeId,
        userTitle = user.userTitle,
        avatar = user.avatar,
        status = user.status,
        locale = user.locale,

        employeeName = employee?.fullName
    )
}