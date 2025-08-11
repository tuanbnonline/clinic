package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.service.RegisterPolicyService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/register-policies")
class RegisterPolicyController(
    private val registerPolicyService: RegisterPolicyService
) {

    @GetMapping
    fun search(searchModel: SearchRegisterPoliciesRequest): BaseResponse {
        return BaseResponse(registerPolicyService.search(searchModel))
    }

    @GetMapping("/search-details")
    fun searchDetails(@Validated searchModel: SearchRegisterPoliciesRequest): BaseResponse {
        return BaseResponse(registerPolicyService.searchDetails(searchModel))
    }
}