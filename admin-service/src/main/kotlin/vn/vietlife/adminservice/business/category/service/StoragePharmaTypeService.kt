package vn.vietlife.adminservice.business.category.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.StoragePharmaType
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.repository.StorageNormRepository
import vn.vietlife.adminservice.business.category.repository.StoragePharmaRepository
import vn.vietlife.adminservice.business.category.repository.StoragePharmaTypeRepository
import java.util.*

@Service
@Transactional
class StoragePharmaTypeService(
    private val storagePharmaTypeRepository: StoragePharmaTypeRepository,
    private val storageNormRepository: StorageNormRepository,
    private val storagePharmaRepository: StoragePharmaRepository,
) {
    fun saveAllStorageId(storageId: UUID, pharmaTypes: List<UUID>): List<StoragePharmaType> {
        //Ktra storage norm, and storage pharma xem loại đã sử dụng chưa
        if (storageNormRepository.existsByStorageIdAndPharmaTypesNot(storageId, pharmaTypes)) {
            throw CategoryValidateException(
                "existPharmaNorm",
                "Đã tồn tại định mức kho gắn với loại dược phẩm, không thể thay đổi"
            )
        }
        if (storagePharmaRepository.existsByStorageIdAndPharmaTypesNot(storageId, pharmaTypes)) {
            throw CategoryValidateException(
                "existPharmaNorm",
                "Đã tồn tại danh mục kho gắn với loại dược phẩm, không thể thay đổi"
            )
        }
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