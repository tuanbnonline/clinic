package vn.vietlife.adminservice.business.category.dto

import java.util.*

class SiteDepartmentsStoragesRoles(
    val siteId: UUID,
    val departmentIds: List<UUID>,
    val storageIds: List<UUID>,
    val roleIds: List<UUID>,
)