package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.UserDept}
 */
data class UserDeptDTO(
    var id: Long? = null,
    var userId: Long? = null,
    var userName: Long? = null,
    var deptId: Long? = null,
    var deptName: Long? = null,
) : Serializable