package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.DepartmentStorageRequest
import vn.vietlife.adminservice.business.category.service.DepartmentStorageService
import vn.vietlife.adminservice.business.category.service.impl.DepartmentService
import vn.vietlife.core.constant.DepartmentStorageType
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/department")
internal class DepartmentController(
    private val departmentService: DepartmentService,
    private val departmentStorageService: DepartmentStorageService
) {

    @GetMapping("/by-site")
    fun getBySite(siteId: UUID) = BaseResponse(departmentService.getBySite(siteId))

    @GetMapping("/by-active-sites")
    fun getBySites() = BaseResponse(departmentService.getByActiveSite())

    @GetMapping("/by-parent")
    fun getByParent(parentId: UUID) = BaseResponse(departmentService.getByParent(parentId))

    @PostMapping("/storage")
    fun saveDepartmentStorages(
        @RequestBody departmentStorage: DepartmentStorageRequest
    ) = BaseResponse(departmentStorageService.saveDepartmentStorages(departmentStorage))

    @GetMapping("/storage")
    fun getDepartmentStorages(
        siteId: UUID, departmentId: UUID, type: DepartmentStorageType
    ) = BaseResponse(departmentStorageService.getDepartmentStorages(siteId, departmentId, type))

    @GetMapping("/by-site-user")
    fun getSiteUserDepartment(siteId: UUID, userId: UUID) =
        BaseResponse(departmentService.getSiteUserDepartment(siteId, userId))
}
