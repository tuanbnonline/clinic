package vn.vietlife.paraclinicalservice.business.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRequest
import vn.vietlife.paraclinicalservice.business.service.ServiceResultService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-result")
class ServiceResultController(
    val objectMapper: ObjectMapper,
    val serviceResultService: ServiceResultService,
) {

    @PostMapping("{serviceTypeCode}/{registerServiceId}")
    fun save(
        @PathVariable serviceTypeCode: String,
        @PathVariable registerServiceId: UUID,
        @ModelAttribute metadata: ServiceResultRequest?
    ) = BaseResponse(
        serviceResultService.save(
            serviceTypeCode, registerServiceId, metadata, metadata?.attachFiles
        )
    )

    @PostMapping("{registerServiceId}/cancel")
    fun cancelExecutionOrCancelConfirm(@PathVariable registerServiceId: UUID, @RequestParam registerServiceStatus: RegisterServiceStatus) = BaseResponse(
        serviceResultService.cancelExecutionOrCancelConfirm(registerServiceId, registerServiceStatus)
    )
}