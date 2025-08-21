package vn.vietlife.adminservice.business.category.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.StorageParent
import vn.vietlife.adminservice.business.category.repository.StorageParentRepository
import java.util.*

@Service
@Transactional
class StorageParentService(
    private val storageParentRepository: StorageParentRepository,
) {
    fun saveAllStorageId(storageId: UUID, parentIds: List<UUID>): List<StorageParent> {
        storageParentRepository.deleteAllByStorageChildId(storageId)

        return storageParentRepository.saveAll(parentIds.map {
            StorageParent(
                storageParentId = it,
                storageChildId = storageId
            )
        })
    }

    fun getByStorageId(storageId: UUID): List<StorageParent> {
        return storageParentRepository.findAllByStorageChildId(storageId)
    }
}