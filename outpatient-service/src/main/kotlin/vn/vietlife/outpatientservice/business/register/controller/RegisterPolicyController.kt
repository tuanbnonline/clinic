package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterPoliciesInformation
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
    fun search(searchModel: SearchRegisterPoliciesRequest) = BaseResponse(registerPolicyService.search(searchModel))

    @GetMapping("/search-details")
    fun searchDetails(@Validated searchModel: SearchRegisterPoliciesRequest) =
        BaseResponse(registerPolicyService.searchDetails(searchModel))

    @PostMapping("")
    fun save(@RequestBody request: RegisterPolicyModel) = BaseResponse(registerPolicyService.create(request))

    @GetMapping("{patientId}/{registerId}/get-by-register-id")
    fun getLstRegisterPolicyByRegisterIdAndTypePolicy(
        @PathVariable patientId: UUID?,
        @PathVariable registerId: UUID?,
        @RequestParam typePolicy: RegisterTypePolicy?
    ) = BaseResponse(
        registerPolicyService.getLstRegisterPolicyByRegisterIdAndTypePolicy(
            patientId,
            registerId,
            typePolicy
        )
    )

    @PostMapping("/appointment/{appointmentId}")
    fun createRegisterPolicies(@RequestBody request: RegisterPoliciesInformation, @PathVariable appointmentId: UUID)
        = BaseResponse(registerPolicyService.saveRegisterPolicy(request, appointmentId))

    @GetMapping("/appointment/{appointmentId}")
    fun getAllByAppointmentId(@PathVariable appointmentId: UUID) = BaseResponse(registerPolicyService.getAllByAppointmentId(appointmentId))
}