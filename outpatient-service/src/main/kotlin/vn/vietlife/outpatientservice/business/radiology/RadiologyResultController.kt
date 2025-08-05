package vn.vietlife.outpatientservice.business.radiology

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/radiology-result/")
class RadiologyServiceResultController(
    val radiologyServiceResultRepository: RadiologyServiceResultRepository
) {
    @GetMapping("/waiting/search")
    fun searchTestHistory(
        searchModel: RadiologyWaitingSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(radiologyServiceResultRepository.searchWaiting(searchModel, pageable))
    }

}

