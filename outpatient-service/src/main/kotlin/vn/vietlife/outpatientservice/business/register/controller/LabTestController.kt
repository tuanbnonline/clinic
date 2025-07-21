package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.register.dto.request.WaitingTestSearch
import vn.vietlife.outpatientservice.business.register.service.LabTestService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab")
class WaitingTestController(
    private val labTestService: LabTestService
) {
    @GetMapping("/waiting-tests/search")
    fun waitingTestSearch(
        searchModel: WaitingTestSearch,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(labTestService.waitingTestSearch(searchModel, pageable))
    }
}
