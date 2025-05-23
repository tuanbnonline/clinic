package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.EmployeeService
import vn.vietlife.adminservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/employees")
class EmployeeController(
    private val employeeService: EmployeeService
) {

    @GetMapping
    fun searchEmployees(search: SearchEmployeeRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(employeeService.search(search, pageable))
    }
}