package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Action
import vn.vietlife.adminservice.business.category.entity.Permission
import vn.vietlife.adminservice.business.category.entity.Resource

data class PermissionDTO(
    var id: Long? = null,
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
        actionName = action?.action,
        resourceName = resource?.resource
    )
}