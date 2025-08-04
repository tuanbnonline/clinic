package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.DepartmentStorage
import vn.vietlife.core.constant.DepartmentStorageType

data class DepartmentStorageRequest(
    val siteId: Long,
    val departmentId: Long,
    val type: DepartmentStorageType,
    val storages: List<DepartmentStorage>
) {
}