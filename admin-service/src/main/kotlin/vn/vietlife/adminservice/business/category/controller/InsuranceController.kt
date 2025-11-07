package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.InsuranceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/insurance")
class InsuranceController(
    private val insuranceService: InsuranceService
) {

    @GetMapping("get-all")
    fun getAll() = BaseResponse(insuranceService.getAll())
}