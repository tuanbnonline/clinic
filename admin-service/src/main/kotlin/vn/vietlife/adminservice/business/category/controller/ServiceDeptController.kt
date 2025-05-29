package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.entity.ServiceDept
import vn.vietlife.adminservice.business.category.service.impl.ServiceDeptService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-dept")
internal class ServiceDeptController(private val serviceDeptService: ServiceDeptService) {

    @GetMapping("/get-all")
    fun getAll() = BaseResponse(serviceDeptService.findAllDeletedFalse())

    @PostMapping("/save")
    fun getBySite(deptId: Long, @RequestBody serviceDepts: List<ServiceDept>) =
        BaseResponse(serviceDeptService.save(deptId, serviceDepts))
}
