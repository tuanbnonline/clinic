package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.EmployeeSpecialtyService
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("/api/v1/category/employee-speciality")
class EmployeeSpecialityController(
    private val employeeSpecialityService: EmployeeSpecialtyService
) {
    @GetMapping("employeeId/{employeeId}")
    fun getEmployeeSpecialityByEmployeeId(@PathVariable employeeId: UUID)
        = BaseResponse(employeeSpecialityService.getEmployeeSpecialityByEmployeeId(employeeId))

}