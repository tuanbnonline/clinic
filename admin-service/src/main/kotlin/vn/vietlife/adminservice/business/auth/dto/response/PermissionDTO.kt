package vn.vietlife.adminservice.business.auth.dto.response

import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.auth.entity.Resource
import vn.vietlife.adminservice.business.category.entity.Action
import java.util.*

data class PermissionDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,

    var actionName: String? = null,
    var resourceName: String? = null,
) {
    constructor(permission: Permission, action: Action?, resource: Resource?) : this(
        id = permission.id,
        code = permission.code,
        name = permission.name,
        description = permission.description,
        isActive = permission.isActive,
        actionName = action?.name,
        resourceName = resource?.name
    )
}