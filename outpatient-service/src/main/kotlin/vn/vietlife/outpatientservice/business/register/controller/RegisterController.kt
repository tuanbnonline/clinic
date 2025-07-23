package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.minio.services.FileService
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import vn.vietlife.outpatientservice.business.register.service.RegisterService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/register")
class RegisterController(
//    private val fileService: FileService,
    private val registerService: RegisterService
) {
    @PostMapping
    fun register(
        @Validated @ModelAttribute registerRequest: RegisterRequest,
    ): BaseResponse {
        return BaseResponse(registerService.register(dto = registerRequest))
    }

    @PutMapping("/{id}")
    fun updateRegister(@PathVariable id: Long, @ModelAttribute registerRequest: RegisterRequest): BaseResponse {
        return BaseResponse(registerService.updateRegister(id, registerRequest))
    }

    @GetMapping("/search")
    fun search(searchModel: RegisterSearchModel, pageable: Pageable): BaseResponse {
        return BaseResponse(registerService.searchAll(searchModel, pageable))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: Long): BaseResponse {
        return BaseResponse(registerService.getByIdDetail(id))
    }

    @GetMapping("/filter/code")
    fun findByCodeLike(code: String) = BaseResponse(registerService.findByCodeLike(code))

    @GetMapping("/code")
    fun findByCode(code: String) = BaseResponse(registerService.findByCode(code))

    @GetMapping("/by-patient")
    fun findByPatient(patientId: Long) = BaseResponse(registerService.findByPatient(patientId))

    @GetMapping("/vital-sign")
    fun searchRegisterVitalSign(searchParam: RegisterVitalSignSearch, pageable: Pageable) =
        BaseResponse(registerService.searchRegisterVitalSign(searchParam, pageable))

    @GetMapping("/standalone-service")
    fun findRegisterStandaloneService(registerCode: String) =
        BaseResponse(registerService.findRegisterStandaloneService(registerCode))

    @GetMapping("/patient-histories")
    fun getRegisterByPatientId(@RequestParam patientId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(registerService.getAllRegisterByPatientId(patientId, pageable))
    }

    @GetMapping("/patient-histories-summary")
    fun getSummaryByPatientId(@RequestParam patientId: Long): BaseResponse {
        return BaseResponse(registerService.getSummaryByPatientId(patientId))
    }
}