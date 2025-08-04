package vn.vietlife.adminservice.business.category.service.impl

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageUserRequest
import vn.vietlife.adminservice.business.category.dto.request.StorageUserData
import vn.vietlife.adminservice.business.category.dto.response.StorageUserProjection
import vn.vietlife.adminservice.business.category.entity.StorageUser
import vn.vietlife.adminservice.business.category.exception.StorageUserExistsRoleException
import vn.vietlife.adminservice.business.category.exception.StorageUserManagerRoleException
import vn.vietlife.adminservice.business.category.exception.StorageUserNotFoundException
import vn.vietlife.adminservice.business.category.repository.StorageUserRepository
import vn.vietlife.adminservice.constant.StorageRole

@Service
@Transactional
class StorageUserService(
    private val storageUserRepository: StorageUserRepository
) {

    fun saveStorageUser(request: StorageUserData, storageId: Long): StorageUser {
//        deleteAllByIds(request.deletedIds)
        if (storageUserRepository.existsByUserIdAndStorageIdAndIsActive(request.userId, storageId)) {
            throw StorageUserExistsRoleException("userExistRole", "user role already exists")
        }

        if (request.storageRole == StorageRole.MANAGER &&
            storageUserRepository.existsByStorageIdAndStorageRoleAndIsActiveAndIsDeleted(storageId, StorageRole.MANAGER)
        ) {
            throw StorageUserManagerRoleException("duplicateManagerRole", "Manager role already exists")
        }
        //Ktra 1 code kho chi co 1 nguoi quan ly
        return storageUserRepository.save(
            StorageUser(
                storageUserData = request,
                storageId = storageId,
            )
        )
    }

    fun getById(id: Long): StorageUser {
        return storageUserRepository.findByIdAndIsActiveAndIsDeleted(id)
            ?: throw StorageUserNotFoundException("notFound", "Storage user not found")
    }

    fun getAllByIds(ids: List<Long>): List<StorageUser> {
        return storageUserRepository.findAllByIdInAndIsActiveAndIsDeleted(ids)
    }

    fun deleteById(id: Long): StorageUser {
        return getById(id).run {
            isDeleted = true
            storageUserRepository.save(this)
        }
    }

    fun deleteAllByIds(ids: List<Long>): MutableList<StorageUser> {
        return storageUserRepository.saveAll(
            getAllByIds(ids).map {
                it.isDeleted = true
                it
            }
        )
    }

    fun deleteAllByStorageId(storageId: Long) {
        return storageUserRepository.findAllByStorageId(storageId).map {
            it.isDeleted = true
            it
        }.run {
            storageUserRepository.saveAll(this)
        }
    }

    fun searchStorageUser(
        search: SearchStorageUserRequest,
        pageable: Pageable
    ): Page<StorageUserProjection> {
        return storageUserRepository.search(search, pageable)
    }
}