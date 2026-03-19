package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.ServiceGroupDeptSearchRequest
import vn.vietlife.adminservice.business.category.entity.ServiceDept
import vn.vietlife.adminservice.business.category.service.impl.ServiceDeptService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-dept")
class ServiceDeptController(private val serviceDeptService: ServiceDeptService) {
    @GetMapping("/get-all")
    fun getAll() = BaseResponse(serviceDeptService.findAllDeletedFalse())

    @GetMapping("/service-group/search")
    fun searchServiceGroupDept(searchModel: ServiceGroupDeptSearchRequest) =
        BaseResponse(serviceDeptService.searchServiceGroupDept(searchModel))

    @PostMapping("/save")
    fun getBySite(deptId: UUID, @RequestBody serviceDepts: List<ServiceDept>) =
        BaseResponse(serviceDeptService.save(deptId, serviceDepts))

    @GetMapping("/department/by-service")
    fun getDepartmentByService(serviceId: UUID) = BaseResponse(serviceDeptService.getDepartmentByService(serviceId))

    @GetMapping("/department-type/by-service")
    fun getDepartmentTypeByService(serviceId: UUID) =
        BaseResponse(serviceDeptService.getDepartmentTypeByService(serviceId))

    @GetMapping("/department-and-descendants/by-service")
    fun getDepartmentAndDescendantsByService(serviceId: UUID) =
        BaseResponse(serviceDeptService.getDepartmentAndDescendantsByService(serviceId))


}
