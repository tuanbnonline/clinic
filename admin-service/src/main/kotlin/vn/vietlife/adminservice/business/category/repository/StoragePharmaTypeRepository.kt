package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.StoragePharmaType
import java.util.*

interface StoragePharmaTypeRepository : JpaRepository<StoragePharmaType, UUID> {
    fun findAllByStorageId(storageId: UUID): MutableList<StoragePharmaType>
    fun deleteAllByStorageId(storageId: UUID)
}