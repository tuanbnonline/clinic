package vn.vietlife.adminservice.business.category.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.DepartmentStorageRequest
import vn.vietlife.adminservice.business.category.repository.DepartmentStorageRepository
import vn.vietlife.core.constant.DepartmentStorageType
import java.util.*

@Service
class DepartmentStorageService(
    private val departmentStorageRepository: DepartmentStorageRepository
) {
    @Transactional
    fun saveDepartmentStorages(
        departmentStorage: DepartmentStorageRequest
    ) {
        val siteId = departmentStorage.siteId
        val type: DepartmentStorageType = departmentStorage.type
        val departmentId = departmentStorage.departmentId

        val savedDepartmentStorages =
            departmentStorageRepository.findBySiteIdAndDepartmentIdAndType(siteId, departmentId, type)
        departmentStorageRepository.deleteAll(savedDepartmentStorages)

        departmentStorageRepository.saveAll(departmentStorage.storages.map {
            it.apply {
                it.siteId = siteId
                it.departmentId = departmentId
                it.type = type
            }
        })
    }

    fun getDepartmentStorages(siteId: UUID, departmentId: UUID, type: DepartmentStorageType) =
        departmentStorageRepository.findBySiteIdAndDepartmentIdAndType(siteId, departmentId, type)
}