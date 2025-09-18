package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.business.dto.request.SurgeryProcedureResultRequest
import vn.vietlife.paraclinicalservice.business.service.ServiceResultProcedureService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/surgery-procedure")
class SurgeryProcedureController(
    private val serviceResultProcedureService: ServiceResultProcedureService,
) {

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(
        serviceResultProcedureService.getByIdDetail(id)
    )

    @PostMapping
    fun createSurgeryProcedureResult(@ModelAttribute request: SurgeryProcedureResultRequest) = BaseResponse(
        serviceResultProcedureService.createSurgeryProcedureResult(request)
    )

    @PostMapping("/confirm")
    fun confirmAndSaveSurgeryProcedureResult(@ModelAttribute request: SurgeryProcedureResultRequest) = BaseResponse(
        serviceResultProcedureService.confirmAndSaveSurgeryProcedureResult(request)
    )

    @PostMapping("/{id}/confirm")
    fun confirmSurgeryProcedureResult(@PathVariable id: UUID, @ModelAttribute request: SurgeryProcedureResultRequest) =
        BaseResponse(serviceResultProcedureService.confirmSurgeryProcedureResult(id, request))

    @PutMapping("/{id}")
    fun updateSurgeryProcedureResult(@PathVariable id: UUID, @ModelAttribute request: SurgeryProcedureResultRequest) =
        BaseResponse(serviceResultProcedureService.updateSurgeryProcedureResult(id, request))
}