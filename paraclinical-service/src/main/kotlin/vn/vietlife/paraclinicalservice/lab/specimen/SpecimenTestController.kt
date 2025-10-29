package vn.vietlife.paraclinicalservice.lab.specimen

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/specimen-test")
class SpecimenTestController(val labSpecimenTestService: SpecimenTestService) {
    @GetMapping("/status")
    fun findSpecimenTestStatus() = BaseResponse(labSpecimenTestService.findSpecimenTestStatus())
}