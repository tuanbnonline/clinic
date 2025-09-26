package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
}
