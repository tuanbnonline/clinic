package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.DepartmentStorage
import vn.vietlife.core.constant.DepartmentStorageType
import java.util.*

data class DepartmentStorageRequest(
    val siteId: UUID,
    val departmentId: UUID,
    val type: DepartmentStorageType,
    val storages: List<DepartmentStorage>
) {
}