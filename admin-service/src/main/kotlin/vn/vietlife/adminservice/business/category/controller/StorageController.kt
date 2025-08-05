package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageNormRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchStorageUserRequest
import vn.vietlife.adminservice.business.category.dto.request.StorageNormData
import vn.vietlife.adminservice.business.category.dto.request.StorageUserData
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.service.impl.StorageNormService
import vn.vietlife.adminservice.business.category.service.impl.StorageService
import vn.vietlife.adminservice.business.category.service.impl.StorageUserService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.core.constant.DepartmentStorageType
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/storages")
class StorageController(
    private val storageUserService: StorageUserService,
    private val storageNormService: StorageNormService,
    private val storageService: StorageService,
) {

    @GetMapping("/storage-users")
    fun getStorageUser(search: SearchStorageUserRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(storageUserService.searchStorageUser(search, pageable))
    }

    @PostMapping("/{storageId}/storage-users")
    fun saveStorageUser(@RequestBody request: StorageUserData, @PathVariable storageId: Long): BaseResponse {
        return BaseResponse(storageUserService.saveStorageUser(request, storageId))
    }

    @DeleteMapping("/{storageId}/storage-users/{id}")
    fun deleteStorageUser(@PathVariable id: Long, @PathVariable storageId: String): BaseResponse {
        return BaseResponse(storageUserService.deleteById(id))
    }

    @GetMapping("/storage-norms")
    fun getStorageNorm(search: SearchStorageNormRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(storageNormService.searchStorageNorm(search, pageable))
    }

    @PostMapping("/{storageId}/storage-norms")
    fun saveStorageNorm(@RequestBody request: StorageNormData, @PathVariable storageId: Long): BaseResponse {
        return BaseResponse(storageNormService.saveStorageNorm(request, storageId))
    }

    @DeleteMapping("/{storageId}/storage-norms/{id}")
    fun deleteStorageNorm(@PathVariable id: Long, @PathVariable storageId: Long): BaseResponse {
        return BaseResponse(storageNormService.deleteById(id))
    }

    @PatchMapping("/{storageId}")
    fun patchStorage(@PathVariable storageId: Long, @RequestBody body: Storage): BaseResponse {
        return BaseResponse(storageService.patchStorage(storageId, body))
    }

    @GetMapping("/{storageId}")
    fun getStorage(@PathVariable storageId: Long): BaseResponse {
        return BaseResponse(storageService.findById(storageId))
    }

    @GetMapping("/by-site")
    fun getBySite(siteId: Long) = BaseResponse(storageService.getBySite(siteId))

    @GetMapping("/by-site-department-type")
    fun getBySiteAndDepartmentAndType(siteId: Long, departmentId: Long, type: DepartmentStorageType) =
        BaseResponse(storageService.getBySiteAndDepartmentAndType(siteId, departmentId, type))

    @GetMapping("/default-department-storage")
    fun getDefaultDepartmentStorage(siteId: Long, departmentId: Long, type: DepartmentStorageType) =
        BaseResponse(storageService.getDefaultDepartmentStorage(siteId, departmentId, type))
}