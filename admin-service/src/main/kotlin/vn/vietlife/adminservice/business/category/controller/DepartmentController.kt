package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.DepartmentService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/department")
internal class DepartmentController(private val departmentService: DepartmentService) {

    @GetMapping("/by-site")
    fun getBySite(siteId: Long) = BaseResponse(departmentService.getBySite(siteId))

    @GetMapping("/by-parent")
    fun getByParent(parentId: Long) = BaseResponse(departmentService.getByParent(parentId))
}
