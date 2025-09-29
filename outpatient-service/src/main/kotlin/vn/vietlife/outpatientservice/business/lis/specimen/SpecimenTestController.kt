package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab-specimen-test")
class SpecimenTestController(val labSpecimenTestService: SpecimenTestService) {
    @GetMapping("/status")
    fun findSpecimenTestStatus(): BaseResponse {
        return BaseResponse(labSpecimenTestService.findSpecimenTestStatus())
    }

}