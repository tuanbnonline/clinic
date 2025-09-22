package vn.vietlife.adminservice.business.category.dto

import java.util.UUID

class ServiceGroupDeptSearchRequest {
    var deptId: UUID? = null
    var excludeServiceGroupCodes: List<UUID>? = emptyList()
}

interface ServiceGroupDeptSearchResponse {
    val serviceGroupId: UUID?
    var serviceGroupName: String?
    var serviceGroupCode: String?
    var deptId: UUID?
}
