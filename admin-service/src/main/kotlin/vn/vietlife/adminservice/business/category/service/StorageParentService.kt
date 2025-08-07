package vn.vietlife.adminservice.business.category.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.StorageParent
import vn.vietlife.adminservice.business.category.repository.StorageParentRepository

@Service
@Transactional
class StorageParentService(
    private val storageParentRepository: StorageParentRepository,
) {
    fun saveAllStorageId(storageId: Long, parentIds: List<Long>): List<StorageParent> {
        storageParentRepository.deleteAllByStorageChildId(storageId)

        return storageParentRepository.saveAll(parentIds.map {
            StorageParent(
                storageParentId = it,
                storageChildId = storageId
            )
        })
    }

    fun getByStorageId(storageId: Long): List<StorageParent> {
        return storageParentRepository.findAllByStorageChildId(storageId)
    }
}