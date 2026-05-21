package vn.vietlife.outpatientservice.business.register.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSaleLineSearch
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import vn.vietlife.outpatientservice.business.register.service.RegisterService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/register")
class RegisterController(
    private val registerService: RegisterService
) {
    @PostMapping
    fun register(
        @Validated @ModelAttribute registerRequest: RegisterRequest,
    ) = BaseResponse(registerService.register(dto = registerRequest))

    @PutMapping("/{id}")
    fun updateRegister(@PathVariable id: UUID, @ModelAttribute registerRequest: RegisterRequest) =
        BaseResponse(registerService.updateRegister(id, registerRequest))

    @GetMapping("/search")
    fun search(searchModel: RegisterSearchModel, pageable: Pageable) =
        BaseResponse(registerService.searchAll(searchModel, pageable))

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(registerService.getByIdDetail(id))

    @GetMapping("/filter/code")
    fun findByCodeLike(code: String) = BaseResponse(registerService.findByCodeLike(code))

    @GetMapping("/code")
    fun findByCode(code: String) = BaseResponse(registerService.findByCode(code))

    @GetMapping("/by-patient")
    fun findByPatient(patientId: UUID) = BaseResponse(registerService.findByPatient(patientId))

    @GetMapping("/vital-sign")
    fun searchRegisterVitalSign(searchParam: RegisterVitalSignSearch, pageable: Pageable) =
        BaseResponse(registerService.searchRegisterVitalSign(searchParam, pageable))

    @GetMapping("/standalone-service")
    fun findRegisterStandaloneService(registerCode: String) =
        BaseResponse(registerService.findRegisterStandaloneService(registerCode))

    @GetMapping("/patient-histories")
    fun getRegisterByPatientId(@RequestParam patientId: UUID, pageable: Pageable) =
        BaseResponse(registerService.getAllRegisterByPatientId(patientId, pageable))

    @GetMapping("/patient-histories-summary")
    fun getSummaryByPatientId(@RequestParam patientId: UUID) =
        BaseResponse(registerService.getSummaryByPatientId(patientId))

    @GetMapping("/{registerId}/default-price-type")
    fun getDefaultPriceType(@PathVariable registerId: UUID) =
        BaseResponse(registerService.getDefaultPriceType(registerId))

    @PutMapping("/{registerId}/cancel")
    fun cancelRegister(@PathVariable registerId: UUID) = BaseResponse(registerService.cancelRegisterById(registerId))

    @PutMapping("/{registerId}/finish")
    fun finishRegister(@PathVariable registerId: UUID) = BaseResponse(registerService.finishRegister(registerId))

    @GetMapping("/vital-sign/export")
    fun export(searchParam: RegisterVitalSignSearch, response: HttpServletResponse) = registerService.exportJdbcStreamingVitalSign(searchParam, response)

    @GetMapping("/export")
    fun exportRegisters(searchModel: RegisterSearchModel, response: HttpServletResponse) =
        registerService.exportJdbcStreamingRegisters(searchModel, response)

    @PostMapping("/sale-line/search")
    fun searchForSaleLine(@RequestBody searchModel: RegisterSaleLineSearch, pageable: Pageable) =
        BaseResponse(registerService.searchForSaleLine(searchModel, pageable))

    @PostMapping("/sale-line/service/search")
    fun searchForSaleLineService(@RequestBody searchModel: RegisterSaleLineSearch, pageable: Pageable) =
        BaseResponse(registerService.searchForSaleLineService(searchModel, pageable))

}