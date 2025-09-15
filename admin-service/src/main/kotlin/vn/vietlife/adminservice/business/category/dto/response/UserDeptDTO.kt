package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.UserDept
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.UserDept}
 */
data class UserDeptDTO(
    var id: UUID? = null,
    var userId: UUID? = null,
    var userName: String? = null,
    var deptId: UUID? = null,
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

class UserDeptSearchRequest {
    var siteId: UUID? = null
    var userId: UUID? = null
}

interface UserDeptSearchResponse {
    var id: UUID?
    var deptId: UUID?
    var deptName: String?
    var siteId: UUID?
}