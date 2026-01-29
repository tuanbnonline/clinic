package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageUserRequest
import vn.vietlife.adminservice.business.category.dto.request.StorageUserData
import vn.vietlife.adminservice.business.category.dto.response.StorageUserProjection
import vn.vietlife.adminservice.business.category.entity.StorageUser
import vn.vietlife.adminservice.business.category.exception.StorageUserExistsRoleException
import vn.vietlife.adminservice.business.category.exception.StorageUserManagerRoleException
import vn.vietlife.adminservice.business.category.exception.StorageUserNotFoundException
import vn.vietlife.adminservice.business.category.repository.StorageUserRepository
import vn.vietlife.core.constant.admin.StorageRole
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
@Transactional
class StorageUserService(
    private val storageUserRepository: StorageUserRepository,
    private val requestUtils: RequestUtils,
) {

    fun saveStorageUser(request: StorageUserData, storageId: UUID): StorageUser {
//        deleteAllByIds(request.deletedIds)
        if (storageUserRepository.existsByUserIdAndStorageIdAndIsActiveAndIsDeleted(request.userId, storageId)) {
            throw StorageUserExistsRoleException("userExistRole", "Người dùng với vai trò này đã tồn tại")
        }

        //Ktra 1 code kho chi co 1 nguoi quan ly
        if (request.storageRole == StorageRole.MANAGER &&
            storageUserRepository.existsByStorageIdAndStorageRoleAndIsActiveAndIsDeleted(storageId, StorageRole.MANAGER)
        ) {
            throw StorageUserManagerRoleException("duplicateManagerRole", "Người dùng với vai trò quản lý đã tồn tại")
        }
        return storageUserRepository.save(
            StorageUser(
                storageUserData = request,
                storageId = storageId,
            )
        )
    }

    fun getById(id: UUID): StorageUser {
        return storageUserRepository.findByIdAndIsActiveAndIsDeleted(id)
            ?: throw StorageUserNotFoundException("notFound", "Không tìm thấy người dùng kho")
    }

    fun getAllByIds(ids: List<UUID>): List<StorageUser> {
        return storageUserRepository.findAllByIdInAndIsActiveAndIsDeleted(ids)
    }

    fun deleteById(id: UUID): StorageUser {
        return getById(id).run {
            isDeleted = true
            storageUserRepository.save(this)
        }
    }

    fun deleteAllByIds(ids: List<UUID>): MutableList<StorageUser> {
        return storageUserRepository.saveAll(
            getAllByIds(ids).map {
                it.isDeleted = true
                it
            }
        )
    }

    fun deleteAllByStorageId(storageId: UUID) {
        return storageUserRepository.findAllByStorageId(storageId).map {
            it.isDeleted = true
            it
        }.run {
            storageUserRepository.saveAll(this)
        }
    }

    fun searchStorageUser(
        search: SearchStorageUserRequest,
        pageable: Pageable,
    ): Page<StorageUserProjection> {
        if (search.includeParent) {
            return searchStorageUserNoParent(
                search,
                pageable,
            )
        }

        return storageUserRepository.search(search.apply {
            if (search.siteId == null) {
                siteId = requestUtils.getSiteId()
            }
        }, pageable)
    }

    fun searchStorageUserNoParent(
        search: SearchStorageUserRequest,
        pageable: Pageable,
    ): Page<StorageUserProjection> {
        return storageUserRepository.searchWithParentIds(search.apply {
            if (search.siteId == null) {
                siteId = requestUtils.getSiteId()
            }
        }, pageable)
    }
}