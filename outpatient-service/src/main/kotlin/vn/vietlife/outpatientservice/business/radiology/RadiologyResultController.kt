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
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyCompleteSearch
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyOrderResultSearch
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyServiceResultRequest
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyWaitingSearch
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/radiology-service-result/")
class RadiologyServiceResultController(
    val radiologyServiceResultService: RadiologyServiceResultService,
    val radiologyServiceResultRepository: RadiologyServiceResultRepository,
    val objectMapper: ObjectMapper
) {

    // serviceTypeCode IN CDHA, TDCN - Doi Thuc hien dich vu
    @GetMapping("/{serviceTypeCode}/waiting/search")
    fun searchWaiting(
        @PathVariable serviceTypeCode: String,
        searchModel: RadiologyWaitingSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(radiologyServiceResultRepository.searchWaiting(serviceTypeCode, searchModel, pageable))
    }

    //serviceTypeCode IN CDHA, TDCN -  dich vu hoan thanh
    @GetMapping("/{serviceTypeCode}/complete/search")
    fun searchComplete(
        @PathVariable serviceTypeCode: String,
        searchModel: RadiologyCompleteSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(radiologyServiceResultService.searchComplete(serviceTypeCode, searchModel, pageable))
    }


    // serviceTypeCode IN CDHA, TDCN - Ket Qua phieu Chi Dinh
    @GetMapping("/{serviceTypeCode}/order-result/search")
    fun searchOrderResult(
        @PathVariable serviceTypeCode: String,
        searchModel: RadiologyOrderResultSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(radiologyServiceResultRepository.searchOrderResult(serviceTypeCode, searchModel, pageable))
    }

    //  serviceTypeCode IN CDHA, TDCN - Chi Tiet Ket Qua phieu Chi Dinh
    @GetMapping("/{serviceTypeCode}/order-result/{serviceResultId}")
    fun findOrderResultByServiceResultId(
        @PathVariable serviceTypeCode: String,
        @PathVariable serviceResultId: UUID,
    ): BaseResponse {
        return BaseResponse(radiologyServiceResultService.findDTOByRadiologyServiceResultId(serviceResultId))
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
        @RequestPart(required = false) attachFile: List<MultipartFile>?,
        @RequestPart(required = false) metadata: String? //JSON String RadiologyServiceResultRequest
    ): BaseResponse {

        val param = metadata?.let { objectMapper.readValue(metadata, RadiologyServiceResultRequest::class.java) }
        return BaseResponse(
            radiologyServiceResultService.save(
                serviceResultId, param, attachFile
            )
        )
    }

    //Xac nhan thuc hien dich vu
    @PutMapping("/{serviceResultId}/confirm")
    fun confirm(
        @PathVariable serviceResultId: UUID
    ): BaseResponse {
        return BaseResponse(
            radiologyServiceResultService.confirm(serviceResultId)
        )
    }


}

