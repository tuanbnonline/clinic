package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.lis.LAB_RESOURCE
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/specimen-test")
class SpecimenTestController(val labSpecimenTestService: SpecimenTestService) {
    @GetMapping("/status")
    fun findSpecimenTestStatus(): BaseResponse {
        return BaseResponse(labSpecimenTestService.findSpecimenTestStatus())
    }

}