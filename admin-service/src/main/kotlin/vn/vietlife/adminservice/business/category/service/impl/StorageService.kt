package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.StorageConfigRequest
import vn.vietlife.adminservice.business.category.dto.response.StorageConfigResponse
import vn.vietlife.adminservice.business.category.dto.response.StorageDTO
import vn.vietlife.adminservice.business.category.dto.response.StorageProjection
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.exception.DepartmentStorageNotFoundException
import vn.vietlife.adminservice.business.category.repository.DepartmentStorageRepository
import vn.vietlife.adminservice.business.category.repository.StorageNormRepository
import vn.vietlife.adminservice.business.category.repository.StoragePharmaRepository
import vn.vietlife.adminservice.business.category.repository.StorageRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.StorageParentService
import vn.vietlife.adminservice.business.category.service.StoragePharmaTypeService
import vn.vietlife.core.constant.DepartmentStorageType
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class StorageService(
    override val repository: StorageRepository,
    objectMapper: ObjectMapper,
    private val storageParentService: StorageParentService,
    private val storagePharmaTypeService: StoragePharmaTypeService,
    private val requestUtils: RequestUtils,
    private val modelMapper: ModelMapper,
    private val departmentStorageRepository: DepartmentStorageRepository,
    private val storageNormRepository: StorageNormRepository,
    private val storagePharmaRepository: StoragePharmaRepository,
) : ACategoryService<Storage>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.STORAGE

    override fun validateCreate(entity: Storage): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Mã danh mục bị trùng")
        }
        return true
    }

    fun findByIdGeneral(storageId: UUID): StorageConfigResponse {
        val response = StorageConfigResponse()
        val entity = super.findById(storageId)
        modelMapper.map(entity, response)
        response.pharmaTypeIds = storagePharmaTypeService.getByStorageId(storageId).mapNotNull { it.pharmaTypeId }
        response.parentIds = storageParentService.getByStorageId(storageId).mapNotNull { it.storageParentId }
        return response
    }

    fun patchStorage(storageId: UUID, body: StorageConfigRequest): Storage {
        if (repository.existsByIdNotAndCodeAndIsDeleted(storageId, body.code!!)) {
            throw CategoryDuplicateCodeException("duplicateCode", "Mã kho đã tồn tại")
        }

        return findById(storageId).apply {
            code = body.code
            name = body.name
            departmentId = body.departmentId
            storageType = body.storageType
            areaId = body.areaId
            scope = body.scope
            description = body.description
            isActive = body.isActive
        }.run {
            storageParentService.saveAllStorageId(storageId, body.parentIds)
            storagePharmaTypeService.saveAllStorageId(storageId, body.pharmaTypeIds)

            repository.save(this)
        }
    }

    fun getBySite(siteId: UUID) = repository.findBySite(siteId)

    fun getBySiteAndDepartmentAndType(siteId: UUID, departmentId: UUID, type: DepartmentStorageType) =
        departmentStorageRepository.findBySiteAndDepartmentAndType(siteId, departmentId, type)

    fun getDefaultDepartmentStorage(siteId: UUID, departmentId: UUID, type: DepartmentStorageType) =
        departmentStorageRepository.findDefaultDepartmentStorage(siteId, departmentId, type)
            ?: throw DepartmentStorageNotFoundException(
                "defaultDepartmentStorageNotFound",
                "Chưa cấu hình kho/phòng mặc định"
            )

    fun getBySiteUser(siteId: UUID, uuid: UUID) = repository.findBySiteUser(siteId, uuid, UserStatus.ACTIVE)

    fun findUserStorages(userId: UUID): List<StorageProjection> {
        return repository.findUserStorages(userId)
    }

    fun getParentStorages(storageId: UUID): List<Storage> {
        return storageParentService.getByStorageId(storageId).mapNotNull { it.storageParentId }.run {
            repository.findAllByIdInAndIsDeletedFalseAndIsActiveTrue(this)
        }
    }

    fun getChildStorages(storageId: UUID): List<Storage> {
        return storageParentService.getChildrenByStorageId(storageId).mapNotNull { it.storageChildId }.run {
            repository.findAllByIdInAndIsDeletedFalseAndIsActiveTrue(this)
        }
    }

    fun searchAllStorages(search: SearchModel): List<Storage> {
        return repository.searchAllStorages(search.apply {
            if (siteId == null) siteId = requestUtils.getSiteId()
        })
    }

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<StorageDTO> {
        val siteId = requestUtils.getSiteId()
        //val isAdmin = userService.isCurrentUserAdmin()
        return repository.searchCommonCustom(siteId, searchModel, pageable)
    }
}
