package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageNormRequest
import vn.vietlife.adminservice.business.category.dto.request.StorageNormData
import vn.vietlife.adminservice.business.category.dto.response.StorageNormResponse
import vn.vietlife.adminservice.business.category.entity.StorageNorm
import vn.vietlife.adminservice.business.category.exception.StorageNormExistsRoleException
import vn.vietlife.adminservice.business.category.exception.StorageUserNotFoundException
import vn.vietlife.adminservice.business.category.repository.StorageNormRepository
import java.util.*

@Service
@Transactional
class StorageNormService(
    private val storageNormRepository: StorageNormRepository
) {
    fun saveStorageNorm(request: StorageNormData, storageId: UUID): StorageNorm {
        if (storageNormRepository.existsByPharmaIdAndStorageIdAndIsActive(request.pharmaId, storageId)) {
            throw StorageNormExistsRoleException("pharmaNormExists", "Định mức thuốc đã tồn tại")
        }

        return storageNormRepository.save(
            StorageNorm(
                storageId = storageId,
                storageNorm = request
            )
        )
    }

    fun getById(id: UUID): StorageNorm {
        return storageNormRepository.findByIdAndIsActiveAndIsDeleted(id)
            ?: throw StorageUserNotFoundException("notFound", "Không tìm thấy người dùng kho")
    }

    fun getAllByIds(ids: List<UUID>): List<StorageNorm> {
        return storageNormRepository.findAllByIdInAndIsActiveAndIsDeleted(ids)
    }

    fun deleteById(id: UUID): StorageNorm {
        return getById(id).run {
            isDeleted = true
            storageNormRepository.save(this)
        }
    }

    fun deleteAllByIds(ids: List<UUID>): MutableList<StorageNorm> {
        return storageNormRepository.saveAll(
            getAllByIds(ids).map {
                it.isDeleted = true
                it
            }
        )
    }

    fun deleteAllByStorageId(storageId: UUID) {
        return storageNormRepository.findAllByStorageId(storageId).map {
            it.isDeleted = true
            it
        }.run {
            storageNormRepository.saveAll(this)
        }
    }

    fun searchStorageNorm(
        search: SearchStorageNormRequest,
        pageable: Pageable
    ): Page<StorageNormResponse> {
        return storageNormRepository.search(search, pageable)
    }
}