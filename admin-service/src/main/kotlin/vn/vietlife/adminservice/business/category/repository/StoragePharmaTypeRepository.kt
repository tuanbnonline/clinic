package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.StoragePharmaType

interface StoragePharmaTypeRepository : JpaRepository<StoragePharmaType, Long> {
    fun findAllByStorageId(storageId: Long): MutableList<StoragePharmaType>
    fun deleteAllByStorageId(storageId: Long)
}