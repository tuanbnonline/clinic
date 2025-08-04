package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.StorageDTO
import vn.vietlife.adminservice.business.category.entity.DepartmentStorage
import vn.vietlife.core.constant.DepartmentStorageType

interface DepartmentStorageRepository : JpaRepository<DepartmentStorage, Long> {
    fun findBySiteIdAndDepartmentIdAndType(
        siteId: Long,
        departmentId: Long,
        type: DepartmentStorageType
    ): List<DepartmentStorage>

    @Query(
        """
            SELECT new vn.vietlife.adminservice.business.category.dto.response.StorageDTO(s, '', '', '', ds.isDefault) FROM DepartmentStorage ds
                JOIN Storage s ON ds.storageId = s.id AND s.isDeleted = false AND s.isActive = true 
            WHERE ds.siteId = :siteId AND ds.departmentId = :departmentId AND ds.type = :type
    """
    )
    fun findBySiteAndDepartmentAndType(
        siteId: Long,
        departmentId: Long,
        type: DepartmentStorageType
    ): List<StorageDTO>
}