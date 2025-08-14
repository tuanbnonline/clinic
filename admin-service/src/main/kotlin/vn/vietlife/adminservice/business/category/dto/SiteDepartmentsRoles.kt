package vn.vietlife.adminservice.business.category.dto

import java.util.*

class SiteDepartmentsRoles(
    val siteId: UUID,
    val departmentIds: List<UUID>,
    val roleIds: List<UUID>,
) {
}