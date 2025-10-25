package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.adminservice.business.category.dto.request.*
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.entity.StoragePharma
import vn.vietlife.adminservice.business.category.service.StoragePharmaService
import vn.vietlife.adminservice.business.category.service.impl.StorageNormService
import vn.vietlife.adminservice.business.category.service.impl.StorageService
import vn.vietlife.adminservice.business.category.service.impl.StorageUserService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.core.constant.DepartmentStorageType
import vn.vietlife.importer.jxls.reader.ReadImportResponse
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/storages")
class StorageController(
    private val storageUserService: StorageUserService,
    private val storageNormService: StorageNormService,
    private val storageService: StorageService,
    private val storagePharmaService: StoragePharmaService,
) {

    @GetMapping("/storage-users")
    fun getStorageUser(search: SearchStorageUserRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(storageUserService.searchStorageUser(search, pageable))
    }

    @PostMapping("/{storageId}/storage-users")
    fun saveStorageUser(@RequestBody request: StorageUserData, @PathVariable storageId: UUID): BaseResponse {
        return BaseResponse(storageUserService.saveStorageUser(request, storageId))
    }

    @DeleteMapping("/{storageId}/storage-users/{id}")
    fun deleteStorageUser(@PathVariable id: UUID, @PathVariable storageId: String): BaseResponse {
        return BaseResponse(storageUserService.deleteById(id))
    }

    @GetMapping("/storage-norms")
    fun getStorageNorm(search: SearchStorageNormRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(storageNormService.searchStorageNorm(search, pageable))
    }

    @PostMapping("/{storageId}/storage-norms")
    fun saveStorageNorm(@RequestBody request: StorageNormData, @PathVariable storageId: UUID): BaseResponse {
        return BaseResponse(storageNormService.saveStorageNorm(request, storageId))
    }

    @DeleteMapping("/{storageId}/storage-norms/{id}")
    fun deleteStorageNorm(@PathVariable id: UUID, @PathVariable storageId: UUID): BaseResponse {
        return BaseResponse(storageNormService.deleteById(id))
    }

    @GetMapping("/storage-pharma")
    fun getStoragePharma(@Validated search: SearchStoragePharmaRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(storagePharmaService.search(search, pageable))
    }

    @PostMapping("/{storageId}/storage-pharma")
    fun saveStoragePharma(@RequestBody request: StoragePharma, @PathVariable storageId: UUID): BaseResponse {
        return BaseResponse(storagePharmaService.create(request, storageId))
    }

    @DeleteMapping("/{storageId}/storage-pharma/{id}")
    fun deleteStoragePharma(@PathVariable id: UUID, @PathVariable storageId: UUID): BaseResponse {
        return BaseResponse(storagePharmaService.delete(id))
    }


    @GetMapping("/storage-pharma/download-import-template")
    fun getStoragePharmaImportTemplate(): ByteArray? {
        return storagePharmaService.downloadImportTemplate()
    }

    @PostMapping("/{storageId}/storage-pharma/import-excel")
    fun importStoragePharmaImportTemplate(@RequestPart file: MultipartFile, @PathVariable storageId: UUID): BaseResponse {
        return BaseResponse(storagePharmaService.importExcel(file,storageId))
    }


    @PatchMapping("/{storageId}")
    fun patchStorage(@PathVariable storageId: UUID, @RequestBody body: StorageConfigRequest): BaseResponse {
        return BaseResponse(storageService.patchStorage(storageId, body))
    }

    @GetMapping("/{storageId}")
    fun getStorage(@PathVariable storageId: UUID): BaseResponse {
        return BaseResponse(storageService.findById(storageId))
    }

    @GetMapping("/{storageId}/general")
    fun getStorageGeneral(@PathVariable storageId: UUID): BaseResponse {
        return BaseResponse(storageService.findByIdGeneral(storageId))
    }

    @GetMapping("/by-site")
    fun getBySite(siteId: UUID) = BaseResponse(storageService.getBySite(siteId))

    @GetMapping("/by-site-department-type")
    fun getBySiteAndDepartmentAndType(siteId: UUID, departmentId: UUID, type: DepartmentStorageType) =
        BaseResponse(storageService.getBySiteAndDepartmentAndType(siteId, departmentId, type))

    @GetMapping("/default-department-storage")
    fun getDefaultDepartmentStorage(siteId: UUID, departmentId: UUID, type: DepartmentStorageType) =
        BaseResponse(storageService.getDefaultDepartmentStorage(siteId, departmentId, type))

    @GetMapping("/by-site-user")
    fun getBySiteUser(siteId: UUID, userId: UUID) = BaseResponse(storageService.getBySiteUser(siteId, userId))

    @GetMapping("/user/{id}")
    fun findUserStorages(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(storageService.findUserStorages(id))
    }
}