package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.DepartmentStorage
import vn.vietlife.core.constant.DepartmentStorageType

interface DepartmentStorageRepository : JpaRepository<DepartmentStorage, Long> {
    fun findBySiteIdAndDepartmentIdAndType(
        siteId: Long,
        departmentId: Long,
        type: DepartmentStorageType
    ): List<DepartmentStorage>
}