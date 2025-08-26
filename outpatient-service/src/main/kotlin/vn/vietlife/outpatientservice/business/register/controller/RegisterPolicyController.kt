package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterPolicyRequest
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerpolicy.RegisterPolicyModel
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

    @PostMapping("")
    fun save(@RequestBody request: RegisterPolicyModel): BaseResponse {
        return BaseResponse(registerPolicyService.create(request))
    }
}