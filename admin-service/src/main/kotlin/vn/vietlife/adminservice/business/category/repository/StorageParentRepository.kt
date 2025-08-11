package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.StorageParent

interface StorageParentRepository : JpaRepository<StorageParent, Long> {
    fun deleteAllByStorageChildId(storageChildId: Long)

    fun findAllByStorageChildId(storageId: Long): List<StorageParent>
}