package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.UserDeptService

@RestController
@RequestMapping("/api/v1/user-dept")
internal class UserDeptController(private val userDeptService: UserDeptService) {

//    @GetMapping("/dept/search")
//    fun search(searchRequest: DeptSearchRequest, pageable: Pageable) =
//        BaseResponse(userDeptService.search(searchRequest, pageable))

//    @GetMapping("/employee/search")
//    fun search(searchRequest: UserDept_EmployeeSearchRequest, pageable: Pageable) =
//        BaseResponse(userDeptService.search(searchRequest, pageable))

}
