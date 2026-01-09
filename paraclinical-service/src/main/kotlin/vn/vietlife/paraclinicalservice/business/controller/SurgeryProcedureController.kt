package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.http.MediaType
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.paraclinicalservice.business.dto.request.SurgeryProcedureResultRequest
import vn.vietlife.paraclinicalservice.business.service.ServiceResultProcedureService
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/surgery-procedure")
class SurgeryProcedureController(
    private val serviceResultProcedureService: ServiceResultProcedureService,
) {

    @GetMapping("/{id}")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(
        serviceResultProcedureService.getById(id)
    )

    @GetMapping("/by-register-id")
    fun getByRegisterServiceId(@RequestParam registerServiceId: UUID) = BaseResponse(
        serviceResultProcedureService.getByRegisterServiceId(registerServiceId)
    )

    @GetMapping("/details")
    fun getByRegisterServiceIdDetail(@RequestParam registerServiceId: UUID) = BaseResponse(
        serviceResultProcedureService.getByRegisterServiceIdDetail(registerServiceId)
    )

    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createSurgeryProcedureResult(@Validated @ModelAttribute request: SurgeryProcedureResultRequest) = BaseResponse(
        serviceResultProcedureService.createSurgeryProcedureResult(request)
    )

    @PostMapping("/confirm")
    fun confirmAndSaveSurgeryProcedureResult(@Validated @ModelAttribute request: SurgeryProcedureResultRequest) =
        BaseResponse(
            serviceResultProcedureService.confirmAndSaveSurgeryProcedureResult(request)
        )

    @PutMapping("/{id}")
    fun updateSurgeryProcedureResult(
        @PathVariable id: UUID,
        @Validated @ModelAttribute request: SurgeryProcedureResultRequest,
    ) =
        BaseResponse(serviceResultProcedureService.updateSurgeryProcedureResult(id, request))

    @PostMapping("/{id}/confirm")
    fun confirmSurgeryProcedureResult(@PathVariable id: UUID, @ModelAttribute request: SurgeryProcedureResultRequest) =
        BaseResponse(serviceResultProcedureService.confirmSurgeryProcedureResult(id, request))

    @PostMapping("/{id}/cancel-confirm")
    fun cancelConfirmSurgeryProcedureResult(
        @PathVariable id: UUID,
    ) = BaseResponse(serviceResultProcedureService.cancelConfirmSurgeryProcedureResult(id))

    @PostMapping("/temp")
    fun createTempSurgeryProcedureResult(@Validated @ModelAttribute request: SurgeryProcedureResultRequest) =
        BaseResponse(
            serviceResultProcedureService.createTempSurgeryProcedureResult(request)
        )

    @PutMapping("/{id}/temp")
    fun updateTempSurgeryProcedureResult(
        @PathVariable id: UUID,
        @Validated @ModelAttribute request: SurgeryProcedureResultRequest,
    ) = BaseResponse(
        serviceResultProcedureService.updateTempSurgeryProcedureResult(id, request)
    )

    @PatchMapping("/{id}/release-result")
    fun releaseResult(@PathVariable id: UUID) = BaseResponse(
        serviceResultProcedureService.releaseResult(id)
    )

    @PostMapping("/{registerServiceId}/cancel-confirm-execute")
    fun cancelConfirmExecute(@PathVariable registerServiceId: UUID) = BaseResponse(
        serviceResultProcedureService.cancelConfirmExecute(registerServiceId)
    )

    @PostMapping("/{registerServiceId}/confirm-execute")
    fun confirmExecute(@PathVariable registerServiceId: UUID) = BaseResponse(
        serviceResultProcedureService.confirmExecute(registerServiceId)
    )

    @PostMapping("/{registerServiceId}/primary-doctor")
    fun createPrimaryDoctor(@PathVariable registerServiceId: UUID, @RequestParam doctorId: UUID) = BaseResponse(
        serviceResultProcedureService.createPrimaryDoctor(registerServiceId, doctorId)
    )

}