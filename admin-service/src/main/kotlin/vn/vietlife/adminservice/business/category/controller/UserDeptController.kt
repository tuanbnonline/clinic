package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.response.UserDeptSearchRequest
import vn.vietlife.adminservice.business.category.service.impl.UserDeptService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/user-dept")
internal class UserDeptController(private val userDeptService: UserDeptService) {

    @GetMapping("/search")
    fun search(searchRequest: UserDeptSearchRequest, pageable: Pageable) =
        BaseResponse(userDeptService.search(searchRequest, pageable))

}
