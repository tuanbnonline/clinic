package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.response.StorageDTO
import vn.vietlife.adminservice.business.category.entity.DepartmentStorage
import vn.vietlife.core.constant.DepartmentStorageType
import java.util.*

interface DepartmentStorageRepository : JpaRepository<DepartmentStorage, UUID> {
    fun findBySiteIdAndDepartmentIdAndType(
        siteId: UUID,
        departmentId: UUID,
        type: DepartmentStorageType
    ): List<DepartmentStorage>

    @Query(
        """
            SELECT new vn.vietlife.adminservice.business.category.dto.response.StorageDTO(storage, '', '', '', ds.isDefault) FROM DepartmentStorage ds
                JOIN Storage storage ON ds.storageId = storage.id AND storage.isDeleted = false AND storage.isActive = true
                JOIN Site site ON ds.siteId = site.id AND site.isDeleted = false AND site.isActive = true
                JOIN Department department ON ds.departmentId = department.id AND department.isDeleted = false AND department.isActive = true
            WHERE ds.siteId = :siteId AND ds.departmentId = :departmentId AND ds.type = :type
    """
    )
    fun findBySiteAndDepartmentAndType(
        siteId: UUID,
        departmentId: UUID,
        type: DepartmentStorageType
    ): List<StorageDTO>

    @Query(
        """
            SELECT new vn.vietlife.adminservice.business.category.dto.response.StorageDTO(storage, '', '', '', ds.isDefault) FROM DepartmentStorage ds
                JOIN Storage storage ON ds.storageId = storage.id AND storage.isDeleted = false AND storage.isActive = true
                JOIN Site site ON ds.siteId = site.id AND site.isDeleted = false AND site.isActive = true
                JOIN Department department ON ds.departmentId = department.id AND department.isDeleted = false AND department.isActive = true
            WHERE ds.siteId = :siteId AND ds.departmentId = :departmentId AND ds.type = :type AND ds.isDefault = true
    """
    )
    fun findDefaultDepartmentStorage(
        siteId: UUID,
        departmentId: UUID,
        type: DepartmentStorageType
    ): StorageDTO?
}