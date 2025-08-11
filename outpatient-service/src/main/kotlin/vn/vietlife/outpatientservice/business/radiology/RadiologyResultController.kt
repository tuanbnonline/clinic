package vn.vietlife.outpatientservice.business.radiology

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/radiology-service-result/")
class RadiologyServiceResultController(
    val radiologyServiceResultService: RadiologyServiceResultService,
    val radiologyServiceResultRepository: RadiologyServiceResultRepository,
    val objectMapper: ObjectMapper
) {

    // serviceGroupTypeCode IN XDHA, TDCN
    @GetMapping("/{serviceGroupTypeCode}/waiting/search")
    fun searchWaiting(
        @PathVariable serviceGroupTypeCode: String,
        searchModel: RadiologyWaitingSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(radiologyServiceResultRepository.searchWaiting(serviceGroupTypeCode, searchModel, pageable))
    }

    //serviceGroupTypeCode IN XDHA, TDCN
    @GetMapping("/{serviceGroupTypeCode}/complete/search")
    fun searchComplete(
        @PathVariable serviceGroupTypeCode: String,
        searchModel: RadiologyCompleteSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(radiologyServiceResultService.searchComplete(serviceGroupTypeCode, searchModel, pageable))
    }


    //Lay KQ
    @GetMapping("/{serviceResultId}")
    fun findByServiceResultId(
        @PathVariable serviceResultId: UUID
    ): BaseResponse {
        return BaseResponse(
            radiologyServiceResultService.findDTOByRadiologyServiceResultId(serviceResultId)
        )
    }

    //Luu KQ
    @PutMapping("/{serviceResultId}")
    fun save(
        @PathVariable serviceResultId: UUID,
        @RequestPart attachFile: List<MultipartFile>,
        @RequestPart metadata: String //JSON String RadiologyServiceResultRequest
    ): BaseResponse {
        val param = objectMapper.readValue(metadata, RadiologyServiceResultRequest::class.java)
        return BaseResponse(
            radiologyServiceResultService.save(
                serviceResultId, param, attachFile
            )
        )
    }


}

