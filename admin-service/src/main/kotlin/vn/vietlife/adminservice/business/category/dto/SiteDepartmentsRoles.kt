package vn.vietlife.adminservice.business.category.dto

class SiteDepartmentsRoles(
    val siteId: Long,
    val departmentIds: List<Long>,
    val roleIds: List<Long>,
) {
}