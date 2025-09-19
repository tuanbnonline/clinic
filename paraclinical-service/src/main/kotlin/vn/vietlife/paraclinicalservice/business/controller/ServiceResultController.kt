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

    @PostMapping("{serviceTypeCode}/{registerServiceId}")
    fun save(
        @PathVariable serviceTypeCode: String,
        @PathVariable registerServiceId: UUID,
        @RequestPart(value = "attachFile", required = false) attachFile: List<MultipartFile>?,
        @ModelAttribute metadata: ServiceResultRequest?
    ): BaseResponse {
//        val param = metadata?.let { objectMapper.readValue(metadata, ServiceResultRequest::class.java) }
        return BaseResponse(
            serviceResultService.save(
                serviceTypeCode, registerServiceId, metadata, attachFile
            )
        )
    }
}