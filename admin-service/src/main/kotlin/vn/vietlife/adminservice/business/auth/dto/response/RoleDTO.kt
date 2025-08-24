package vn.vietlife.adminservice.business.auth.dto.response

import vn.vietlife.adminservice.business.auth.entity.Role
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.auth.entity.Role}
 */
data class RoleDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var siteId: UUID? = null,
    var siteName: String? = null
) : Serializable {
    constructor(c: Role, siteName: String?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
        siteId = c.siteId,
        siteName = siteName,
    )
}