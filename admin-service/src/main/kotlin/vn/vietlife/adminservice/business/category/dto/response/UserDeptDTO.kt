package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.UserDept
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.UserDept}
 */
data class UserDeptDTO(
    var id: Long? = null,
    var userId: Long? = null,
    var userName: String? = null,
    var deptId: Long? = null,
    var deptName: String? = null,
) : Serializable {
    constructor(c: UserDept, userName: String?, deptName: String?) : this(
        id = c.id,
        userId = c.userId,
        userName = userName,
        deptId = c.deptId,
        deptName = deptName,
    )
}