package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.StorageParent
import java.util.*

interface StorageParentRepository : JpaRepository<StorageParent, UUID> {
    fun deleteAllByStorageChildId(storageChildId: UUID)

    fun findAllByStorageChildId(storageId: UUID): List<StorageParent>
    fun findAllByStorageParentId(storageParentId: UUID): MutableList<StorageParent>
}