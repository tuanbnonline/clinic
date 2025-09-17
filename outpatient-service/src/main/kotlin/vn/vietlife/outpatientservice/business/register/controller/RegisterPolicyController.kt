package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.core.config.enum.RegisterTypePolicyEnumType
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterPolicyRequest
import vn.vietlife.outpatientservice.business.register.dto.request.SearchRegisterPoliciesRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerpolicy.RegisterPolicyModel
import vn.vietlife.outpatientservice.business.register.service.RegisterPolicyService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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

    @GetMapping("{patientId}/{registerId}/get-by-register-id")
    fun getLstRegisterPolicyByRegisterIdAndTypePolicy(@PathVariable patientId: UUID?, @PathVariable registerId: UUID?, @RequestParam typePolicy: RegisterTypePolicy?): BaseResponse {
        return BaseResponse(registerPolicyService.getLstRegisterPolicyByRegisterIdAndTypePolicy(patientId, registerId, typePolicy))
    }
}