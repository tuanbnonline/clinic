package vn.vietlife.paraclinicalservice.business.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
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

    @PostMapping("{serviceTypeCode}/{registerServiceId}", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun saveServiceResult(
        @PathVariable serviceTypeCode: String,
        @PathVariable registerServiceId: UUID,
        @ModelAttribute metadata: ServiceResultRequest?

    ): BaseResponse {
        return BaseResponse(
            serviceResultService.save(
                serviceTypeCode,
                registerServiceId, metadata
            )
        )
    }
}