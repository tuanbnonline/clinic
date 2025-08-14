package vn.vietlife.adminservice.business.category.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.StoragePharmaType
import vn.vietlife.adminservice.business.category.repository.StoragePharmaTypeRepository
import java.util.*

@Service
@Transactional
class StoragePharmaTypeService(
    private val storagePharmaTypeRepository: StoragePharmaTypeRepository,
) {
    fun saveAllStorageId(storageId: UUID, pharmaTypes: List<UUID>): List<StoragePharmaType> {
        storagePharmaTypeRepository.deleteAllByStorageId(storageId)
        return storagePharmaTypeRepository.saveAll(pharmaTypes.map {
            StoragePharmaType(
                storageId = storageId,
                pharmaTypeId = it
            )
        })
    }

    fun getByStorageId(storageId: UUID): List<StoragePharmaType> {
        return storagePharmaTypeRepository.findAllByStorageId(storageId)
    }
}